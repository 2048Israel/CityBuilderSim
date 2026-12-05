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
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Label;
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
 * <p>THE LIT SET is the page's on show: in the panel it lights while the page is open. Every page opens wide today (Frame), over
 * the map, so a page with a set has "On the map" on its path line: the map comes forward with the set lit and the legend leads
 * back to the page. Esc, the legend's × or another page puts it away.
 */
final class MapCards {

    /** The card's width, and the lit legend's. */
    static final double CARD_WIDTH = 264, LEGEND_WIDTH = 224;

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
        if (map != null) map.light(lit);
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

    /** Whose it is, as the card says it: the city's, a sector's by its name, or the bank's. */
    static String ownerWords(MapBuildings.Card c) {
        return switch (c.owner()) {
            case CITY -> "The city's";
            case BANK -> "The market's · the bank";
            default -> "The market's · " + c.sector().label();
        };
    }

    /** The figure the card gives for what it does, in the words Build's card gives it in (BuildScreen.heroRow()). */
    static String figureWords(BuildCard.Figures f) {
        return BuildCard.KILOWATTS.equals(f.words()) ? Money.power(f.figure()) : BuildScreen.shortOrWhole(f.figure());
    }

    private List<Node> cardKids(BuildingsTemplate t) {
        MapBuildings.Card c = MapBuildings.card(ui.game, t);
        List<Node> kids = new ArrayList<>();

        StackPane tile = Kept.stack(Pieces.icon(BuildingLook.icon(t), BuildingLook.colour(t), 18));
        tile.setMinSize(30, 30);
        Pieces.prefSize(tile, 30, 30);
        tile.setMaxSize(30, 30);
        tile.setStyle("-fx-background-color: " + Palette.PANEL + "; -fx-background-radius: 6; -fx-border-color: " + Palette.EDGE + "; -fx-border-radius: 6;");
        Label name = Kept.label(t.getName());
        name.setStyle(Palette.strong(Palette.SIZE_SECTION, Palette.TEXT));
        name.setWrapText(true);
        name.setMinWidth(0);
        Label whose = Kept.label(ownerWords(c));
        whose.setStyle(Palette.strong(Palette.SIZE_LABEL, ownerColour(c.owner())));
        whose.setMinWidth(0);
        VBox words = Kept.column(1, name, whose);
        words.setMinWidth(0);
        HBox.setHgrow(words, Priority.ALWAYS);
        Label shut = Kept.scope("shut", () -> cross("Close  (Esc)", this::close));
        HBox head = Kept.row(9, tile, words, shut);
        head.setAlignment(Pos.TOP_LEFT);
        kids.add(head);

        BuildCard.Figures does = c.does();
        boolean kw = BuildCard.KILOWATTS.equals(does.words());
        kids.add(Kept.scope("does", () -> {
            Label verb = Kept.label(does.verb().trim());
            verb.setStyle(Palette.words(Palette.SIZE_BODY, Palette.TEXT_MUTED));
            verb.setMinWidth(Region.USE_PREF_SIZE);
            Label figure = Kept.label(figureWords(does));
            figure.setStyle(Palette.figure(Palette.SIZE_SECTION, Palette.TEXT_HEAD));
            figure.setMinWidth(Region.USE_PREF_SIZE);
            Label unit = Kept.label(kw ? "" : does.words().trim());
            unit.setStyle(Palette.words(Palette.SIZE_BODY, Palette.TEXT_MUTED));
            unit.setMinWidth(0);
            HBox line = Kept.row(5, verb, figure, unit);
            line.setAlignment(Pos.BASELINE_LEFT);
            return line;
        }));

        if (c.posts() > 0) kids.add(Kept.scope("staff", () -> {
            Label of = Kept.label("Staff");
            of.setStyle(Palette.words(Palette.SIZE_LABEL, Palette.TEXT_LABEL));
            Label n = Kept.label(Money.people(c.filled()) + " of " + Money.people(c.posts()));
            n.setStyle(Palette.figure(Palette.SIZE_LABEL, Palette.TEXT));
            HBox line = Kept.row(6, of, spacer(), n);
            Region bar = Pieces.bar(c.staffed(), Palette.PEOPLE, CARD_WIDTH - 26, 5);
            return Kept.column(3, line, bar);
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

        kids.add(Kept.scope("count", () -> {
            Label n = Kept.label((c.standing() == 1 ? "The only one" : "One of " + Money.people(c.standing()))
                    + (c.onSite() > 0 ? " · " + Money.people(c.onSite()) + " on site" : ""));
            n.setStyle(Palette.words(Palette.SIZE_LABEL, Palette.TEXT_MUTED));
            return n;
        }));

        Door door = doorOf(c);
        kids.add(Kept.scope("door", () -> Pieces.door(door.words(), ownerColour(c.owner()), () -> {
            open = null;
            door.go().run();
        })));
        return kids;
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
            return new Door(s.label() + "'s books", () -> ui.sectorScreen.openSectorBooks(s, SectorScreen.SECTOR_HOME));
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
        Label title = Kept.label(set.title());
        title.setStyle(Palette.strong(Palette.SIZE_HEADING, Palette.TEXT));
        title.setMinWidth(0);
        List<Node> head = new ArrayList<>(List.of(title, spacer()));
        if (held != null) head.add(Kept.scope("out", () -> cross("Put it out  (Esc)", this::putOut)));
        HBox top = Kept.row(6);
        top.getChildren().setAll(head);
        top.setAlignment(Pos.CENTER_LEFT);
        kids.add(top);

        List<MapBuildings.Kind> rows = set.present();
        int shown = Math.min(rows.size(), LEGEND_ROWS);
        for (int i = 0; i < shown; i++) {
            MapBuildings.Kind k = rows.get(i);
            kids.add(Kept.scope("kind" + k.template().getId(), () -> kindRow(k)));
        }
        if (rows.size() > shown) {
            long more = rows.stream().skip(shown).mapToLong(MapBuildings.Kind::standing).sum();
            int kinds = rows.size() - shown;
            kids.add(Kept.scope("more", () -> muted("and " + Money.people(more) + " of " + kinds + (kinds == 1 ? " more kind" : " more kinds"))));
        }
        if (rows.isEmpty()) kids.add(Kept.scope("none", () -> muted("None stands yet")));
        if (set.tone() != null) kids.addAll(toneLines(set));
        long onSite = set.onSite();
        if (onSite > 0) kids.add(Kept.scope("site", () -> {
            Label l = muted(Money.people(onSite) + " on site");
            Kept.tip(l, "What is on site has no place on the map until it opens.", 300);
            return l;
        }));
        if (set.standing() > 0) kids.add(Kept.scope("hint", () -> muted("Up close, click one for its card")));
        if (back != null && held != null) kids.add(Kept.scope("back", () -> {
            Runnable go = back;
            return Pieces.door("Back to " + (backWords == null ? "the page" : backWords), Palette.TEXT_LABEL, go);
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

    /** A kind's row: its owner's colour, its name and how many stand. */
    private static HBox kindRow(MapBuildings.Kind k) {
        String colour = ownerColour(k.owner());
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
        HBox row = Kept.row(6, swatch, name, spacer(), n);
        row.setAlignment(Pos.CENTER_LEFT);
        return row;
    }

    private static Label muted(String words) {
        Label l = Kept.label(words);
        l.setStyle(Palette.words(Palette.SIZE_LABEL, Palette.TEXT_MUTED));
        return l;
    }
}
