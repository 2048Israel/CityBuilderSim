package ham.citybuildersim.ui;

import ham.citybuildersim.Alerts;
import ham.citybuildersim.AutoBuilder;
import ham.citybuildersim.FirstHour;

import javafx.event.EventHandler;
import javafx.geometry.BoundingBox;
import javafx.geometry.Bounds;
import javafx.geometry.Insets;
import javafx.geometry.Orientation;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.input.ContextMenuEvent;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.input.MouseButton;
import javafx.scene.input.MouseEvent;
import javafx.scene.input.ScrollEvent;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Rectangle;
import javafx.scene.shape.Shape;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.EnumSet;
import java.util.List;
import java.util.function.Consumer;

/**
 * The tutorial over the real window (TOUR1, Jerus 2026-12-10/11; eight cards since TOUR2, 2026-12-13): a layer above everything the
 * window draws - the header, the rail, the console, the toasts - that shades the window, cuts a hole at one control, rings it and stands
 * a card beside it. FirstHour is the one source of its cards and their words; this class only draws them, and holds the icons.
 *
 * WHY THE CARDS LOOK AS THEY DO. TOUR1's card was a counter, a sentence and two buttons, eighteen times. Jerus, 2026-12-13: "the tutorial
 * is worded in a way that makes the player not want to read it, fix it, perhaps adding icons reducing repitition so much or being more
 * creative". Each card is now drawn as his approved picture draws it: an icon in a tinted square and a short title, a sentence or two, a
 * row of chips with their icons (or the card's own piece: automatic building's switch, the rating's letters, the city's warnings, the
 * rail's entries, the clock's keys), the dots for how far along, and its buttons. The × in the corner and Esc are the quiet way out.
 *
 * AT A CARD. The card's page is opened at its home, as the rail opens it, Build on its Overview though the rail keeps Build's category
 * (UserInterface.openHome), unless the tour opened that page at the card before; a control below the page's view is found and scrolled to;
 * the page is laid out and scrolled so the control stands whole; the card goes beside it - below, right, above, left, the first that fits
 * the window and covers none of the control - and is placed again whenever the window or the control moves (a resize, a page laid late).
 * A card with no control (the investors'; the warnings' where the row has none) stands in the middle. A control the card names but the
 * window cannot show (an id nobody sets) leaves the card standing in the middle with its words, so a player is never stuck:
 * FirstHourCheck is what goes red.
 *
 * AUTOMATIC BUILDING'S SWITCH is the real one: the card's switch and its "Turn it on" go through AutoBuilder.setOn with the decision log,
 * as Build's own switch does (BuildScreen.autoStatusCard), and the page beneath is drawn again so its switch says so. Off by default
 * still: the card recommends it, the player turns it on.
 *
 * THE LAYER TAKES EVERYTHING. Every press, scroll and context click lands on it, so nothing beneath can be ordered or changed while it is
 * up; a press of the pointer's main button on the highlighted control does what the card's main button does, and the control is not
 * pressed (a right-click does nothing, as Build takes none). Keys: Enter is the card's main button, Right is Next (on the last card, its
 * main button), Esc is Skip tour, every other key is swallowed (UserInterface's key filter hands them here first: Space runs no clock),
 * typed characters and releases with them. F11 stays the window's own. A key held down acts once, and a double-click once: each card,
 * the offer and the tour's end raise the window's input fence (UserInterface.fence, InputFence), which holds back every press begun
 * before them; the tour keeps no guard of its own.
 *
 * THE CLOCK AND THE SCREEN. Paused while the offer or the tour is up. Skipped, the clock is put back as it was (running at the speed it
 * had, or paused); finished, the last card's button starts it at the speed it had. The first hour's seen steps are put back too, so a tour
 * changes nothing of what the advice box has in hand; and when a card has opened a page, the screen on show when it began is drawn again
 * (the way Continue goes back), with the selections its pages had (UserInterface.sectionsAgain). The screen comes back before the clock
 * starts, so a demo at its cap stands its closing screen over it. The offer's "I'll find my way", that has opened nothing, leaves the
 * screen alone. Nothing here is saved, but the switch the player turns.
 */
final class Tour {

    /** The ids of the tour's own nodes, for FirstHourCheck. */
    static final String LAYER_ID = "tour-layer", CARD_ID = "tour-card", RING_ID = "tour-ring", WORDS_ID = "tour-words", COUNT_ID = "tour-count",
            PRIMARY_ID = "tour-primary", QUIET_ID = "tour-quiet", SKIP_ID = "tour-skip", TITLE_ID = "tour-title", CHIPS_ID = "tour-chips",
            SWITCH_ID = "tour-switch";

    /** How wide a card stands (px): its title on a line, its chips two rows at most. */
    static final double CARD_WIDTH = 400;

    /** How wide the rail's card stands (px): its eleven entries in two columns, each name with its few words on one line. */
    static final double RAIL_WIDTH = 500;

    /** How wide the offer's card stands (px): its icon, its two lines and its two buttons on one row. */
    static final double OFFER_WIDTH = 640;

    /** The narrowest a card is let be, beside a control that leaves too little room at its full width (px): the switch's row whole. */
    static final double CARD_NARROWEST = 340;

    /** How much narrower each try is than the last, beside a control (px). */
    static final double NARROWER = 40;

    /** The least distance from the card to the window's edge (px). */
    static final double MARGIN = 12;

    /** The distance from the ring to the card standing beside it (px). */
    static final double GAP = 14;

    /** How far the ring stands outside its control, how round its corners are, and how thick its line is (px). */
    static final double RING_PAD = 5, RING_RADIUS = 9, RING_WIDTH = 2.5;

    /** The middle of a ring's opening that a card laid over the ring never covers, a square this wide, or the opening where it is smaller (px). */
    static final double PRESS_ROOM = 24;

    /** How dark the window is shaded round the hole (the founding screen's dimmer is .72 on its backdrop). */
    static final double SHADE = .66;

    /** The card's icon square and its icon, a chip's icon, and a rail entry's (px). */
    static final double ICON_BOX = 42, ICON = 22, CHIP_ICON = 16, RAIL_ICON = 16;

    /** A rating letter's chip height: the line between two letters stands at its middle (px). */
    static final double LETTER_HEIGHT = 30;

    private enum Mode { DOWN, OFFER, STOP }

    private final UserInterface ui;
    private Mode mode = Mode.DOWN;

    /** The layer over the window: the shade, the ring and the card, in that order; null while the tour is down. */
    private Pane layer;
    private Shape shade;
    private Rectangle ring;
    private VBox card;
    private Label words;
    private Button primary, quiet;

    private List<FirstHour.Card> cards = List.of();
    private int index;

    /** The rail page the tour opened last: a card for the same page leaves it as it stands (the scroll the last card gave it). */
    private String opened;

    /** The control the card points at, and the hole's and the ring's box in the scene (null: none found, the card stands in the middle). */
    private Node control;
    private Bounds ringBox;

    /** What the window looked like when the tour began, to put back: the clock, the first hour's seen steps and how the screen is drawn again. */
    private boolean startedRunning;
    private final EnumSet<FirstHour.Step> seenBefore = EnumSet.noneOf(FirstHour.Step.class);
    private Runnable again;

    /** Where the card was last placed for: the window's size and the control's box, so a pulse places it again only when one moved. */
    private double[] placedFor;

    /** The selections the window's pages had when the tour began, to put back with its screen (REV-TOUR2 8). */
    private Runnable sectionsBack;

    /** Whether the offer is drawn stacked, its buttons under its words: a window too narrow for its one row (REV-TOUR2 6). */
    private boolean offerStacked;

    private EventHandler<KeyEvent> keyGate;
    private Runnable pulse;
    private Scene scene;

    Tour(UserInterface ui) { this.ui = ui; }

    /* ----- what the window and the harness ask ----- */

    /** Whether the offer or a card is up: the window's keys are the tour's. */
    boolean up() { return layer != null; }

    /** Whether the offer is what is up. */
    boolean offering() { return mode == Mode.OFFER; }

    /** The layer, null while the tour is down. */
    Pane layer() { return layer; }

    /** The card drawn, null while the tour is down. */
    VBox card() { return card; }

    /** The ring on show (not visible where no control is found), null while the tour is down. */
    Rectangle ring() { return ring; }

    /** The control the card points at, null where none is found. */
    Node control() { return control; }

    /** The card on show (0 for the first), and how many there are. */
    int index() { return index; }

    /** What a key or a click means on the tutorial (UserInterface.inputMeaning()): the offer or the card up, its words, its buttons and the control its ring is on. */
    String inputMeaning() {
        if (layer == null) return "no tour";
        return mode + " " + index + " " + (words == null ? "" : words.getText()) + " " + (primary == null ? "" : primary.getText())
                + " " + (quiet == null ? "" : quiet.getText()) + " " + System.identityHashCode(control);
    }
    int count() { return cards.size(); }

    /** The card on show, null for the offer and while the tour is down. */
    FirstHour.Card onShow() { return mode == Mode.STOP ? cards.get(index) : null; }

    /** Whether the layer is the last of the window's layers: nothing is drawn over it. */
    boolean topmost() { return layer != null && !ui.windowStack.getChildren().isEmpty() && ui.windowStack.getChildren().get(ui.windowStack.getChildren().size() - 1) == layer; }

    /* ----- the ways in ----- */

    /** The offer, when a city is founded in a player's window (UserInterface.offerTour): its words and its two buttons, over the shaded city. */
    void offer() {
        if (up()) return;
        begin();
        mode = Mode.OFFER;
        buildOffer();
        place();
    }

    /** The tour from its first card: the menu's Tutorial, and the offer's. */
    void start() {
        if (up() && mode == Mode.STOP) return;
        if (!up()) begin();
        take();
    }

    /** The offer's Show me: the first card. */
    private void take() {
        cards = FirstHour.cards(ui.game);
        mode = Mode.STOP;
        show(0);
    }

    /** Next: the offer's Show me, a card's Next (automatic building's "I'll build it myself" with it), and past the last card its button. */
    void next() {
        switch (mode) {
            case OFFER -> take();
            case STOP -> { if (index + 1 < cards.size()) show(index + 1); else finish(); }
            default -> { }
        }
    }

    /** The main button of what is up: Show me, Next, Turn it on, or the last card's Start the city. */
    void press() {
        switch (mode) {
            case OFFER -> take();
            case STOP -> {
                FirstHour.Card c = cards.get(index);
                if (FirstHour.AUTO_CARD.equals(c.id()) && !ui.game.getAutoBuilder().isOn()) turnOn();
                next();
            }
            default -> { }
        }
    }

    /** Skip, one press: the offer's "I'll find my way", or a card's × (Skip tour). */
    void skip() {
        if (up()) end(false);
    }

    /**
     * A key pressed while the tour is up: Enter is the main button, Right at a card is Next, Esc is Skip tour, every other is swallowed
     * (the caller consumes it). Its repeats never come: the card it opened raised the window's fence (REV-TOUR2 4, delta 3).
     */
    void key(KeyCode code) {
        switch (code) {
            case ENTER -> press();
            case RIGHT -> { if (mode == Mode.STOP) next(); }
            case ESCAPE -> skip();
            default -> { }
        }
    }

    /**
     * The tour let go without putting anything back: another city is opening (UserInterface.leaveTheLastCity()), and the clock and the
     * screen are its own. A tour that has ended left its last card, page and clock in the fields too; none of it is the new city's, so
     * every field is a fresh window's (NewGameCheck 19), the layer taken down first where one is up.
     */
    void drop() {
        if (layer != null) takeDown();
        mode = Mode.DOWN;
        words = null;
        primary = null;
        quiet = null;
        cards = List.of();
        index = 0;
        opened = null;
        control = null;
        ringBox = null;
        startedRunning = false;
        seenBefore.clear();
        again = null;
        sectionsBack = null;
        offerStacked = false;
        placedFor = null;
        scene = null;
    }

    /* ----- the switch ----- */

    /** Automatic building on, as Build's switch turns it (AutoBuilder.setOn with the decision log). */
    private void turnOn() {
        AutoBuilder ab = ui.game.getAutoBuilder();
        if (!ab.isOn()) ab.setOn(true, ui.game.getDecisions());
    }

    /** The card's switch pressed: automatic building the other way, as Build's switch turns it, the page beneath and the card drawn again for it. */
    private void flip() {
        AutoBuilder ab = ui.game.getAutoBuilder();
        ab.setOn(!ab.isOn(), ui.game.getDecisions());
        ui.redraw();
        cards = FirstHour.cards(ui.game);
        layer.toFront();
        settle();
        control = null;
        buildCard(cards.get(index));
        placedFor = null;
        place();
    }

    /* ----- begin, a card, end ----- */

    private void begin() {
        UserInterface.hideTooltips();
        startedRunning = ui.clockRunning;
        if (startedRunning) {
            ui.setClockRunning(false);
            ui.redraw();        // the header's button says play now, as a press of Space leaves it
        }
        seenBefore.clear();
        seenBefore.addAll(ui.seenSteps);
        again = ui.screenAgain();
        sectionsBack = ui.sectionsAgain();
        offerStacked = false;
        opened = null;
        control = null;
        ringBox = null;
        placedFor = null;
        cards = List.of();
        index = 0;

        layer = new Pane();
        layer.setId(LAYER_ID);
        layer.setMinSize(0, 0);
        layer.setMaxSize(Double.MAX_VALUE, Double.MAX_VALUE);       // the stack fills it over the whole window
        layer.setFocusTraversable(true);
        shade = new Rectangle();
        ring = new Rectangle();
        ring.setId(RING_ID);
        ring.setFill(null);
        ring.setStroke(Color.web(Palette.ACCENT));
        ring.setStrokeWidth(RING_WIDTH);
        ring.setMouseTransparent(true);
        ring.setManaged(false);
        shade.setManaged(false);
        card = new VBox();
        card.setManaged(false);
        layer.getChildren().addAll(shade, ring, card);

        // Everything lands on the layer: the card's own buttons and switch are the only nodes that are let have a press, a scroll goes nowhere.
        // A press in the ring's opening is the card's button; one on its line or in the box's corners is the shade's, and does nothing (REV-TOUR2 delta 8).
        // The card's body, where a small window lays it over the opening, lets that press through (delta 9).
        layer.addEventFilter(MouseEvent.ANY, e -> {
            boolean opening = mode == Mode.STOP && ringBox != null && inOpening(ringBox, e.getSceneX(), e.getSceneY());
            if (inCard(e.getTarget()) && (!opening || onControl(e.getTarget()))) return;
            e.consume();
            if (e.getEventType() == MouseEvent.MOUSE_PRESSED && e.getButton() == MouseButton.PRIMARY && opening) press();
        });
        layer.addEventFilter(ScrollEvent.ANY, e -> e.consume());
        layer.addEventFilter(ContextMenuEvent.ANY, e -> e.consume());

        ui.windowStack.getChildren().add(layer);
        scene = ui.windowStack.getScene();
        if (scene != null) {
            // The keys' other halves: UserInterface's filter has the presses; what is typed and let go must reach no field and no shortcut either.
            keyGate = e -> {
                if (topmost() && e.getCode() != KeyCode.F11) e.consume();
            };
            scene.addEventFilter(KeyEvent.ANY, keyGate);
            pulse = this::follow;
            scene.addPostLayoutPulseListener(pulse);
        }
        layer.requestFocus();
    }

    /** One card: its page opened as the rail opens it (once per page), laid out, the control brought whole into view, the card beside it. */
    private void show(int at) {
        index = at;
        FirstHour.Card c = cards.get(at);
        if (c.page() != null && !c.page().equals(opened)) {
            ui.openHome(c.page());
            opened = c.page();
        }
        // Over every layer the page's own draw may have laid since: the tour is the last of them.
        layer.toFront();
        settle();
        control = null;
        buildCard(c);
        placedFor = null;
        place();
    }

    /** Whether a point is in a ring's opening: inside its line, the line's inner edge rounded as the line is (RING_RADIUS less half of RING_WIDTH). */
    static boolean inOpening(javafx.geometry.Bounds box, double x, double y) {
        double in = RING_WIDTH / 2, r = RING_RADIUS - in;
        double x0 = box.getMinX() + in, y0 = box.getMinY() + in, x1 = box.getMaxX() - in, y1 = box.getMaxY() - in;
        if (!(x > x0 && x < x1 && y > y0 && y < y1)) return false;
        double dx = x - Math.max(x0 + r, Math.min(x, x1 - r)), dy = y - Math.max(y0 + r, Math.min(y, y1 - r));
        return dx * dx + dy * dy < r * r;
    }

    /** The last card's button: the tour over, and the clock started at the speed it had. */
    private void finish() { end(true); }

    /** The tour over: the layer gone, the first hour's steps and the screen as they were when it began, the clock as it was or started. */
    private void end(boolean run) {
        boolean openedAPage = opened != null;
        boolean running = run || startedRunning;
        takeDown();
        ui.seenSteps.clear();
        ui.seenSteps.addAll(seenBefore);
        // The screen first, with its pages' selections; then the clock, so a demo at its cap stands its closing screen over the screen
        // the tour began on, and Read the city goes back to it (REV-TOUR2 9); drawn again where the clock runs, the header's button says pause.
        if (openedAPage) {
            sectionsBack.run();
            again.run();
        }
        if (running) {
            ui.setClockRunning(true);
            if (ui.clockRunning) ui.redraw();
        }
        if (scene != null) scene.getRoot().requestFocus();
    }

    private void takeDown() {
        if (scene != null) {
            if (keyGate != null) scene.removeEventFilter(KeyEvent.ANY, keyGate);
            if (pulse != null) scene.removePostLayoutPulseListener(pulse);
        }
        keyGate = null;
        pulse = null;
        ui.windowStack.getChildren().remove(layer);
        layer = null;
        mode = Mode.DOWN;
        control = null;
        ringBox = null;
        card = null;
        ring = null;
        shade = null;
    }

    /** The window's styles and layout brought up to date, so the page just drawn has its sizes. */
    private void settle() {
        Parent root = ui.windowStack;
        root.applyCss();
        root.layout();
    }

    /* ----- the cards ----- */

    /** A card's icon and its tint, by its id (Jerus's picture: the building, the shop, the bolt, the coin, the scales, the warning, the list, the flag). */
    static String iconOf(String card) {
        return switch (card) {
            case FirstHour.BUILD_CARD -> Icons.BUILD;
            case FirstHour.INVESTORS_CARD -> Icons.SHOPS;
            case FirstHour.AUTO_CARD -> Icons.UTILITIES;
            case FirstHour.BORROW_CARD -> Icons.FINANCES;
            case FirstHour.RULES_CARD -> Icons.SCALES;
            case FirstHour.WARNINGS_CARD -> Icons.ALERT;
            case FirstHour.RAIL_CARD -> Icons.MENU;
            default -> Icons.FLAG;
        };
    }

    static String tintOf(String card) {
        return switch (card) {
            case FirstHour.BUILD_CARD -> Palette.BUILDING;
            case FirstHour.INVESTORS_CARD -> Palette.PEOPLE;
            case FirstHour.AUTO_CARD, FirstHour.GO_CARD -> Palette.GOOD;
            case FirstHour.BORROW_CARD -> Palette.MONEY;
            case FirstHour.RULES_CARD -> Palette.WARN;
            case FirstHour.WARNINGS_CARD -> Palette.BAD;
            default -> Palette.TEXT_LABEL;
        };
    }

    /** A chip's icon and its colour, by its key (FirstHour's chips: the city's five, the market's four, Policy's four). */
    static String chipIcon(String key) {
        return switch (key) {
            case "power" -> Icons.UTILITIES;
            case "water" -> Icons.DROP;
            case "roads" -> Icons.ROADS;
            case "schools" -> Icons.EDUCATION;
            case "care" -> Icons.HEALTH;
            case "police" -> Icons.SAFETY;
            case "homes" -> Icons.HOMES;
            case "shops" -> Icons.SHOPS;
            case "farms" -> Icons.FARMS;
            case "factories" -> Icons.INDUSTRY;
            case "taxes" -> Icons.PERCENT;
            case "wage" -> Icons.BANKNOTE;
            case "lending" -> Icons.SAFE;
            case "promises" -> Icons.LIFEBUOY;
            default -> null;
        };
    }

    static String chipColour(String key) {
        return switch (key) {
            case "power", "factories", "lending" -> Palette.WARN;
            case "water", "homes", "taxes" -> Palette.MONEY;
            case "schools", "farms", "wage" -> Palette.GOOD;
            case "care" -> Palette.BAD;
            case "police", "promises" -> Palette.PEOPLE;
            case "shops" -> Palette.BUILDING;
            default -> Palette.TEXT_LABEL;
        };
    }

    /** A rating letter's tone: the A's green, the B's that are still near investment grade amber, the rest red (Game.getCreditOutlook()'s words). */
    static String letterTone(String letter) {
        int at = FirstHour.LADDER.indexOf(letter);
        return at < 0 ? Palette.TEXT_LABEL : at <= 2 ? Palette.GOOD : at <= 4 ? Palette.WARN : Palette.BAD;
    }

    private void buildCard(FirstHour.Card c) {
        boolean last = index + 1 >= cards.size();
        boolean autoOff = FirstHour.AUTO_CARD.equals(c.id()) && !ui.game.getAutoBuilder().isOn();

        Label title = label(c.title(), Palette.strong(17, Palette.TEXT_HEAD));
        title.setId(TITLE_ID);
        Button close = closeButton();
        Region push = new Region();
        HBox.setHgrow(push, Priority.ALWAYS);
        HBox head = new HBox(12, square(iconOf(c.id()), tintOf(c.id())), title, push, close);
        head.setAlignment(Pos.CENTER_LEFT);
        HBox.setHgrow(title, Priority.SOMETIMES);

        words = label(c.words(), Palette.words(14, Palette.TEXT_LABEL));
        words.setId(WORDS_ID);

        List<Node> parts = new ArrayList<>(List.of(head, words));
        Node body = switch (c.id()) {
            case FirstHour.AUTO_CARD -> switchRow(ui.game.getAutoBuilder().isOn());
            case FirstHour.BORROW_CARD -> letters(c.chips());
            case FirstHour.WARNINGS_CARD -> warnings();
            case FirstHour.RAIL_CARD -> railList(c.chips());
            case FirstHour.GO_CARD -> keys(c.chips());
            default -> chips(c.chips());
        };
        if (body != null) parts.add(body);

        String main = last ? FirstHour.lastButton(ui.game) : autoOff ? FirstHour.TURN_ON : FirstHour.NEXT;
        primary = button(main, true);
        primary.setOnAction(e -> press());
        quiet = autoOff ? button(FirstHour.MYSELF, false) : null;
        if (quiet != null) quiet.setOnAction(e -> next());
        parts.add(foot(dots(index, cards.size()), quiet, primary));
        card = cardOf(widthOf(c), parts.toArray(Node[]::new));
    }

    private void buildOffer() {
        Label title = label(FirstHour.OFFER_TITLE, Palette.strong(17, Palette.TEXT_HEAD));
        title.setId(TITLE_ID);
        words = label(FirstHour.OFFER, Palette.words(14, Palette.TEXT_LABEL));
        words.setId(WORDS_ID);
        VBox lines = new VBox(3, title, words);
        HBox.setHgrow(lines, Priority.ALWAYS);
        quiet = button(FirstHour.SKIP, false);
        primary = button(FirstHour.TAKE, true);
        quiet.setOnAction(e -> skip());
        primary.setOnAction(e -> press());
        HBox head = new HBox(14, square(Icons.COMPASS, Palette.ACCENT), lines);
        head.setAlignment(Pos.CENTER_LEFT);
        if (!offerStacked) {
            head.getChildren().addAll(quiet, primary);
            card = cardOf(OFFER_WIDTH, head);
            return;
        }
        // A window narrower than the offer's row: its buttons go under its words, at the card's right (REV-TOUR2 6).
        Region push = new Region();
        HBox.setHgrow(push, Priority.ALWAYS);
        HBox foot = new HBox(10, push, quiet, primary);
        foot.setAlignment(Pos.CENTER_LEFT);
        card = cardOf(OFFER_WIDTH, head, foot);
    }

    /** The width a card is first tried at. */
    private double widthOf(FirstHour.Card c) { return FirstHour.RAIL_CARD.equals(c.id()) ? RAIL_WIDTH : CARD_WIDTH; }

    /** The card's icon in its tinted square. */
    private static Region square(String svg, String tint) {
        Region icon = Pieces.makeIcon(svg, tint, ICON, false);
        StackPane sq = new StackPane(icon);
        sq.setMinSize(ICON_BOX, ICON_BOX);
        sq.setPrefSize(ICON_BOX, ICON_BOX);
        sq.setMaxSize(ICON_BOX, ICON_BOX);
        sq.setStyle("-fx-background-color: " + tint + "26; -fx-background-radius: 10;");
        return sq;
    }

    /** The card's × in its corner: the quiet way out, Skip tour by its name. */
    private Button closeButton() {
        Button b = new Button();
        b.setGraphic(Pieces.makeIcon(Icons.CLOSE, Palette.TEXT_MUTED, 14, false));
        b.setId(SKIP_ID);
        b.setAccessibleText(FirstHour.SKIP_TOUR);
        b.setFocusTraversable(false);
        b.setMinSize(Region.USE_PREF_SIZE, Region.USE_PREF_SIZE);
        b.setStyle("-fx-background-color: transparent; -fx-padding: 4; -fx-cursor: hand;");
        b.setOnAction(e -> skip());
        return b;
    }

    /** A row of chips, each its icon and its name, wrapping at the card's width. */
    private static FlowPane chips(List<FirstHour.Chip> list) {
        FlowPane flow = new FlowPane(8, 8);
        flow.setId(CHIPS_ID);
        for (FirstHour.Chip ch : list) {
            String svg = chipIcon(ch.key());
            HBox chip = new HBox(7);
            if (svg != null) chip.getChildren().add(Pieces.makeIcon(svg, chipColour(ch.key()), CHIP_ICON, false));
            chip.getChildren().add(label(ch.name(), Palette.words(13, Palette.TEXT_HEAD), false));
            chip.setAlignment(Pos.CENTER_LEFT);
            chip.setStyle("-fx-background-color: " + Palette.RAISED + "; -fx-background-radius: 8; -fx-padding: 6 12 6 10;");
            flow.getChildren().add(chip);
        }
        return flow;
    }

    /** Automatic building's row: the switch as it stands (it switches, for real), its name, where it is in the game, and RECOMMENDED. */
    private HBox switchRow(boolean on) {
        Rectangle track = new Rectangle(44, 24);
        track.setArcWidth(24);
        track.setArcHeight(24);
        track.setFill(Color.web(on ? Palette.GOOD : Palette.CONTROL_EDGE));
        Circle knob = new Circle(9, Color.web(Palette.TEXT));
        StackPane toggle = new StackPane(track, knob);
        StackPane.setAlignment(knob, on ? Pos.CENTER_RIGHT : Pos.CENTER_LEFT);
        StackPane.setMargin(knob, new Insets(0, 3, 0, 3));
        toggle.setMinSize(44, 24);
        toggle.setMaxSize(44, 24);
        toggle.setId(SWITCH_ID);
        toggle.setAccessibleText(FirstHour.AUTO_SWITCH + (on ? ": on" : ": off"));
        toggle.setStyle("-fx-cursor: hand;");
        // The main button alone, as Build's switch (REV-TOUR2 3); a double-click's second click the fence holds back (flip raises it).
        toggle.setOnMouseClicked(e -> { if (e.getButton() == MouseButton.PRIMARY) flip(); });

        Label name = label(FirstHour.AUTO_SWITCH, Palette.strong(14, Palette.TEXT_HEAD), false);
        Label where = label(FirstHour.AUTO_WHERE, Palette.words(12, Palette.TEXT_MUTED), false);
        VBox lines = new VBox(2, name, where);
        Region push = new Region();
        HBox.setHgrow(push, Priority.ALWAYS);
        Label badge = label(FirstHour.RECOMMENDED, Palette.strong(11, Palette.GOOD), false);
        badge.setStyle(badge.getStyle() + " -fx-border-color: " + Palette.GOOD + "; -fx-border-radius: 10; -fx-padding: 2 8 2 8;");
        HBox row = new HBox(12, toggle, lines, push, badge);
        row.setAlignment(Pos.CENTER_LEFT);
        row.setStyle("-fx-background-color: " + Palette.RAISED + "; -fx-background-radius: 10; -fx-padding: 12 14 12 14;");
        return row;
    }

    /** The rating's letters with a line between each, the city's own filled in its tone and "yours" under it. */
    private static HBox letters(List<FirstHour.Chip> list) {
        HBox row = new HBox(0);
        row.setId(CHIPS_ID);
        row.setAlignment(Pos.TOP_LEFT);
        for (int i = 0; i < list.size(); i++) {
            FirstHour.Chip ch = list.get(i);
            if (i > 0) {
                Region line = new Region();
                line.setMinSize(22, 2);
                line.setMaxSize(22, 2);
                line.setStyle("-fx-background-color: " + Palette.CONTROL_EDGE + ";");
                StackPane between = new StackPane(line);
                between.setMinHeight(LETTER_HEIGHT);
                between.setMaxHeight(LETTER_HEIGHT);
                between.setPadding(new Insets(0, 6, 0, 6));
                row.getChildren().add(between);
            }
            boolean mine = ch.words() != null;
            String tone = letterTone(ch.name());
            Label letter = label(ch.name(), Palette.strong(14, mine ? Palette.ON_FILL : tone), false);
            letter.setAlignment(Pos.CENTER);
            letter.setMinHeight(LETTER_HEIGHT);
            letter.setPrefHeight(LETTER_HEIGHT);
            letter.setStyle(letter.getStyle() + " -fx-background-color: " + (mine ? tone : Palette.RAISED) + "; -fx-background-radius: 7; -fx-padding: 0 14 0 14;");
            VBox cell = new VBox(3, letter);
            cell.setAlignment(Pos.TOP_CENTER);
            if (mine) cell.getChildren().add(label(ch.words(), Palette.words(11, Palette.TEXT_MUTED), false));
            row.getChildren().add(cell);
        }
        return row;
    }

    /** The warnings: the city's own, the row's first (its icon, its figure and its chip's name, red or amber), or the examples, said to be. */
    private FlowPane warnings() {
        FlowPane flow = new FlowPane(8, 8);
        flow.setId(CHIPS_ID);
        flow.setAlignment(Pos.CENTER_LEFT);
        List<Alerts.Alert> own = FirstHour.warningsShown(ui.frame.alerts.view());
        if (own.isEmpty()) {
            flow.getChildren().add(label(FirstHour.FOR_EXAMPLE, Palette.words(12, Palette.TEXT_MUTED), false));
            for (FirstHour.Example x : FirstHour.EXAMPLES) flow.getChildren().add(warning(x.kind(), x.red(), x.words()));
        } else {
            for (Alerts.Alert a : own) flow.getChildren().add(warning(a.kind(), a.isBad(), warningWords(a)));
        }
        return flow;
    }

    /** A warning of the city's in the card's words: its figure where it has one, and the chip's short name for it. */
    static String warningWords(Alerts.Alert a) {
        String figure = a.reading().figure();
        return (figure == null || figure.isBlank() ? "" : figure + " ") + AlertRow.shortName(a);
    }

    private static HBox warning(Alerts.Kind kind, boolean red, String text) {
        String tone = red ? Palette.BAD : Palette.WARN;
        HBox chip = new HBox(7, Pieces.makeIcon(AlertRow.icon(kind), tone, CHIP_ICON, false), label(text, Palette.words(13, tone), false));
        chip.setAlignment(Pos.CENTER_LEFT);
        chip.setStyle("-fx-background-color: " + tone + "14; -fx-background-radius: 8; -fx-border-color: " + tone + "; -fx-border-radius: 8;"
                + " -fx-border-width: 1.2; -fx-padding: 5 11 5 9;");
        return chip;
    }

    /** The rail's other entries in two columns, the rail's order across: each its icon on the rail, its name and a few words. */
    private GridPane railList(List<FirstHour.Chip> list) {
        GridPane grid = new GridPane();
        grid.setId(CHIPS_ID);
        grid.setHgap(14);
        grid.setVgap(8);
        // Each column as wide as its widest entry, so no entry's words reach into the next column.
        for (int i = 0; i < list.size(); i++) {
            FirstHour.Chip ch = list.get(i);
            String svg = ui.railIcon(ch.key());
            HBox entry = new HBox(7);
            if (svg != null) entry.getChildren().add(Pieces.makeIcon(svg, Palette.TEXT_LABEL, RAIL_ICON, false));
            entry.getChildren().addAll(label(ch.name(), Palette.strong(13, Palette.TEXT_HEAD), false),
                    label(ch.words(), Palette.words(12, Palette.TEXT_MUTED), false));
            entry.setAlignment(Pos.CENTER_LEFT);
            grid.add(entry, i % 2, i / 2);
        }
        return grid;
    }

    /** The clock's keys: each key as a key cap, and what it does. */
    private static HBox keys(List<FirstHour.Chip> list) {
        HBox row = new HBox(8);
        row.setId(CHIPS_ID);
        row.setAlignment(Pos.CENTER_LEFT);
        for (int i = 0; i < list.size(); i++) {
            FirstHour.Chip ch = list.get(i);
            if (i > 0) {
                Region gap = new Region();
                gap.setMinWidth(10);
                row.getChildren().add(gap);
            }
            for (String cap : ch.name().split(" ")) {
                Label k = label(cap, Palette.strong(13, Palette.TEXT_HEAD), false);
                k.setStyle(k.getStyle() + " -fx-background-color: " + Palette.RAISED + "; -fx-background-radius: 6; -fx-border-color: " + Palette.CONTROL_EDGE
                        + "; -fx-border-radius: 6; -fx-padding: 3 10 3 10;");
                row.getChildren().add(k);
            }
            row.getChildren().add(label(ch.words(), Palette.words(13, Palette.TEXT_MUTED), false));
        }
        return row;
    }

    /** How far along: a dot a card, the one on show drawn long in the accent; its words for a reader, "3 of 8". */
    private static HBox dots(int at, int of) {
        HBox row = new HBox(5);
        row.setId(COUNT_ID);
        row.setAlignment(Pos.CENTER_LEFT);
        row.setAccessibleText((at + 1) + " of " + of);
        for (int i = 0; i < of; i++) {
            Region d = new Region();
            double w = i == at ? 18 : 6;
            d.setMinSize(w, 6);
            d.setPrefSize(w, 6);
            d.setMaxSize(w, 6);
            d.setStyle("-fx-background-radius: 3; -fx-background-color: " + (i == at ? Palette.ACCENT : Palette.CONTROL_EDGE) + ";");
            row.getChildren().add(d);
        }
        return row;
    }

    /** The card's foot: the dots at its left, its buttons at its right (the quiet one first, where it has one), reflowed as the card's width needs (Foot). */
    private static Foot foot(Node dots, Button quietOne, Button main) {
        return new Foot(dots, quietOne == null ? List.of(main) : List.of(quietOne, main));
    }

    /**
     * The card's foot laid for its width: the dots at the left and the buttons at the right on one row where they fit; where they do
     * not, the buttons on a row of their own under the dots, at the right; and where even the buttons do not fit side by side, each on
     * a row of its own. A card narrowed beside a control (CARD_NARROWEST) with both of automatic building's choices on it had its
     * main button past its edge and past the window's (REV-TOUR2 delta 10).
     */
    private static final class Foot extends Pane {
        /** The space between the dots and the buttons, and between two buttons or two rows (px): the HBox's it replaced. */
        private static final double SPACE = 10;
        private final Node dots;
        private final List<Button> buttons;

        Foot(Node dots, List<Button> buttons) {
            this.dots = dots;
            this.buttons = buttons;
            getChildren().add(dots);
            getChildren().addAll(buttons);
        }

        @Override public Orientation getContentBias() { return Orientation.HORIZONTAL; }

        private double buttonsWide() {
            double w = SPACE * (buttons.size() - 1);
            for (Button b : buttons) w += b.prefWidth(-1);
            return w;
        }

        private double tallest() {
            double h = 0;
            for (Button b : buttons) h = Math.max(h, b.prefHeight(-1));
            return h;
        }

        /** The rows at this inner width (-1: any): 1, the dots and the buttons; 2, the buttons under the dots; more, each button on its own. */
        private int rows(double w) {
            if (w < 0 || dots.prefWidth(-1) + SPACE + buttonsWide() <= w + .5) return 1;
            return buttonsWide() <= w + .5 ? 2 : 1 + buttons.size();
        }

        @Override protected double computeMinWidth(double h) {
            double m = dots.prefWidth(-1);
            for (Button b : buttons) m = Math.max(m, b.prefWidth(-1));
            return snappedLeftInset() + m + snappedRightInset();
        }

        @Override protected double computePrefWidth(double h) { return snappedLeftInset() + dots.prefWidth(-1) + SPACE + buttonsWide() + snappedRightInset(); }

        @Override protected double computeMinHeight(double w) { return computePrefHeight(w); }

        @Override protected double computePrefHeight(double w) {
            int rows = rows(w < 0 ? -1 : w - snappedLeftInset() - snappedRightInset());
            double dh = dots.prefHeight(-1), bh = tallest();
            double h = rows == 1 ? Math.max(dh, bh) : rows == 2 ? dh + SPACE + bh : dh + buttons.size() * (SPACE + bh);
            return snappedTopInset() + h + snappedBottomInset();
        }

        @Override protected void layoutChildren() {
            double x0 = snappedLeftInset(), y = snappedTopInset(), w = getWidth() - x0 - snappedRightInset();
            double dw = dots.prefWidth(-1), dh = dots.prefHeight(-1), bh = tallest();
            int rows = rows(w);
            double line = rows == 1 ? Math.max(dh, bh) : dh;
            dots.resizeRelocate(x0, y + (line - dh) / 2, dw, dh);
            if (rows > 2) {
                for (Button b : buttons) {
                    y += (b == buttons.get(0) ? line : bh) + SPACE;
                    double bw = Math.min(b.prefWidth(-1), w), h = b.prefHeight(-1);
                    b.resizeRelocate(x0 + w - bw, y + (bh - h) / 2, bw, h);
                }
                return;
            }
            if (rows == 2) {
                y += line + SPACE;
                line = bh;
            }
            double x = x0 + w - buttonsWide();
            for (Button b : buttons) {
                double bw = b.prefWidth(-1), h = b.prefHeight(-1);
                b.resizeRelocate(x, y + (line - h) / 2, bw, h);
                x += bw + SPACE;
            }
        }
    }

    /** The words as a label that wraps and is never cut short. */
    private static Label label(String text, String style) { return label(text, style, true); }

    /** ...or one on a line of its own, never cut short. */
    private static Label label(String text, String style, boolean wrap) {
        Label l = new Label(text);
        l.setWrapText(wrap);
        l.setStyle(style);
        if (wrap) l.setMaxWidth(Double.MAX_VALUE);
        else l.setMinWidth(Region.USE_PREF_SIZE);
        l.setMinHeight(Region.USE_PREF_SIZE);
        return l;
    }

    private static Button button(String text, boolean main) {
        Button b = new Button(text);
        b.setFocusTraversable(false);
        b.setMinWidth(Region.USE_PREF_SIZE);
        b.setId(main ? PRIMARY_ID : QUIET_ID);
        b.setStyle(main
                ? "-fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: " + Palette.ON_FILL + "; -fx-background-color: " + Palette.ACCENT + ";"
                        + " -fx-background-radius: 8; -fx-padding: 8 20 8 20; -fx-cursor: hand;"
                : "-fx-font-size: 14px; -fx-text-fill: " + Palette.TEXT_LABEL + "; -fx-background-color: transparent; -fx-background-radius: 8;"
                        + " -fx-border-color: " + Palette.EDGE + "; -fx-border-radius: 8; -fx-padding: 8 16 8 16; -fx-cursor: hand;");
        return b;
    }

    /** The card: its parts in a column at this width, on the panel's ground and a quiet edge. */
    private VBox cardOf(double width, Node... parts) {
        VBox c = new VBox(14, parts);
        c.setId(CARD_ID);
        c.setManaged(false);
        c.setPrefWidth(width);
        c.setMinWidth(Region.USE_PREF_SIZE);
        c.setMaxWidth(Region.USE_PREF_SIZE);
        c.setStyle("-fx-padding: 18 20 18 20; -fx-background-color: " + Palette.PANEL + "; -fx-background-radius: 14;"
                + " -fx-border-color: " + Palette.CONTROL_EDGE + "; -fx-border-radius: 14; -fx-border-width: 1.2;"
                + " -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.5), 18, 0, 0, 4);");
        layer.getChildren().set(2, c);
        cramped = null;
        return c;
    }

    /** The card's middle (its words and body) in a scroller, where a window too short for the whole card has put it (REV-TOUR2 delta 10); null while it is not. */
    private ScrollPane cramped;

    /** The card's middle put back in the card as it was built, so place() measures the whole card. */
    private void uncramp() {
        if (cramped == null) return;
        VBox middle = (VBox) cramped.getContent();
        List<Node> parts = new ArrayList<>(middle.getChildren());
        middle.getChildren().clear();
        int at = card.getChildren().indexOf(cramped);
        card.getChildren().remove(at);
        card.getChildren().addAll(at, parts);
        cramped = null;
    }

    /** The card's middle, between its head and its foot, in a scroller that takes what height the card is given less theirs: the head and the buttons stay whole. */
    private void cramp() {
        List<Node> kids = card.getChildren();
        if (cramped != null || kids.size() < 3) return;
        List<Node> parts = new ArrayList<>(kids.subList(1, kids.size() - 1));
        kids.removeAll(parts);
        ScrollPane sp = new ScrollPane(new VBox(card.getSpacing(), parts.toArray(Node[]::new)));
        sp.setFitToWidth(true);
        sp.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        sp.setVbarPolicy(ScrollPane.ScrollBarPolicy.AS_NEEDED);
        sp.setMinHeight(0);
        sp.setFocusTraversable(false);
        sp.setStyle("-fx-background: transparent; -fx-background-color: transparent; -fx-padding: 0;");
        VBox.setVgrow(sp, Priority.ALWAYS);
        kids.add(1, sp);
        cramped = sp;
    }

    /* ----- placing ----- */

    /** The shade with its hole, the ring and the card laid for the window and the control as they stand now. */
    private void place() {
        if (layer == null) return;
        double w = ui.windowStack.getWidth(), h = ui.windowStack.getHeight();
        if (w <= 0 || h <= 0) return;

        Bounds target = null;
        if (mode == Mode.STOP) {
            control = current();
            if (control != null) {
                if (scrollInto(control)) settle();
                target = ringed(control);
            }
        }
        ringBox = target == null ? null
                : new BoundingBox(target.getMinX() - RING_PAD, target.getMinY() - RING_PAD, target.getWidth() + 2 * RING_PAD, target.getHeight() + 2 * RING_PAD);
        // A sliver of a control at the window's edge: the middle of its opening not wholly in the window, so no ring, and the card moves on by its own button (REV-TOUR2 delta 10).
        if (ringBox != null && !within(pressRoom(ringBox), w, h)) ringBox = null;

        Rectangle all = new Rectangle(0, 0, w, h);
        Shape next = all;
        if (ringBox != null) {
            Rectangle hole = new Rectangle(ringBox.getMinX(), ringBox.getMinY(), ringBox.getWidth(), ringBox.getHeight());
            hole.setArcWidth(2 * RING_RADIUS);
            hole.setArcHeight(2 * RING_RADIUS);
            next = Shape.subtract(all, hole);
        }
        next.setFill(Color.rgb(0, 0, 0, SHADE));
        next.setStroke(null);
        next.setManaged(false);
        layer.getChildren().set(0, next);
        shade = next;

        ring.setVisible(ringBox != null);
        if (ringBox != null) {
            ring.setX(ringBox.getMinX());
            ring.setY(ringBox.getMinY());
            ring.setWidth(ringBox.getWidth());
            ring.setHeight(ringBox.getHeight());
            ring.setArcWidth(2 * RING_RADIUS);
            ring.setArcHeight(2 * RING_RADIUS);
        }

        // The room inside the window's margins: a card in the middle is never wider than it, the offer stacked where its row would not fit.
        double room = Math.max(0, w - 2 * MARGIN);
        if (mode == Mode.OFFER && offerStacked != room < OFFER_WIDTH) {
            offerStacked = room < OFFER_WIDTH;
            buildOffer();
        }
        uncramp();
        double first = mode == Mode.OFFER ? OFFER_WIDTH : widthOf(cards.get(index));
        double[] at = ringBox == null ? null : beside(w, h, ringBox, first);
        if (at == null && ringBox != null) at = docked(w, h, ringBox, Math.min(first, room));     // a small window: over the ring, off its opening's middle (REV-TOUR2 delta 9)
        if (at == null) {
            // No control, or a window too small to leave the middle of its opening free: the middle, as wide as the room lets it.
            double wide = Math.min(first, room);
            card.setPrefWidth(wide);
            card.applyCss();
            double tall = card.prefHeight(wide), most = Math.max(0, h - 2 * MARGIN);
            if (tall > most + .5 && mode == Mode.STOP) {
                // A window shorter than the card: its middle scrolls, its head and its buttons stay in the window (REV-TOUR2 delta 10).
                cramp();
                card.applyCss();
                tall = most;
            }
            at = new double[] {(w - wide) / 2, (h - tall) / 2, wide, tall};
        }
        card.setPrefWidth(at[2]);
        card.resizeRelocate(at[0], at[1], at[2], at[3]);
        card.layout();
        placedFor = keyNow();
    }

    /** The card beside the ring at its first width, or narrower by NARROWER twice down to CARD_NARROWEST; null where none stands clear. */
    private double[] beside(double w, double h, Bounds ring, double first) {
        for (double wide : widths(first)) {
            card.setPrefWidth(wide);
            card.applyCss();
            double[] at = beside(w, h, ring, wide, card.prefHeight(wide));
            if (at != null) return at;
        }
        return null;
    }

    /** The widths a card is tried at beside a control: its first, then narrower by NARROWER twice, down to CARD_NARROWEST. */
    private static double[] widths(double first) {
        return new double[] {first, Math.max(CARD_NARROWEST, first - NARROWER), Math.max(CARD_NARROWEST, first - 2 * NARROWER)};
    }

    /** The card over a ring nothing beside it has room for, at whichever of beside's widths covers least of the ring; null where none leaves pressRoom free. */
    private double[] docked(double w, double h, Bounds ring, double first) {
        double[] best = null;
        for (double wide : widths(first)) {
            card.setPrefWidth(wide);
            card.applyCss();
            double[] at = docked(w, h, ring, wide, card.prefHeight(wide));
            if (at != null && (best == null || at[4] < best[4] - 1e-6)) best = at;
        }
        return best;
    }

    /**
     * Where a card of this size goes in a window with no room beside the ring: at a corner of the window, or against a side across
     * the ring's middle, MARGIN inside, wherever it covers least of the ring's box and none of pressRoom(ring). {x, y, width, height,
     * the ring's area it covers}, or null where it does not fit the window or every place covers that middle.
     */
    static double[] docked(double winW, double winH, Bounds ring, double cardW, double cardH) {
        if (cardW > winW - 2 * MARGIN + 1e-6 || cardH > winH - 2 * MARGIN + 1e-6) return null;
        double left = MARGIN, top = MARGIN, right = winW - MARGIN - cardW, bottom = winH - MARGIN - cardH;
        double cx = clamp(ring.getMinX() + ring.getWidth() / 2 - cardW / 2, left, right), cy = clamp(ring.getMinY() + ring.getHeight() / 2 - cardH / 2, top, bottom);
        double[][] spots = {{left, top}, {right, top}, {left, bottom}, {right, bottom}, {cx, bottom}, {right, cy}, {cx, top}, {left, cy}};
        Bounds press = pressRoom(ring);
        double[] best = null;
        for (double[] s : spots) {
            if (covers(s[0], s[1], cardW, cardH, press) > 0) continue;
            double covered = covers(s[0], s[1], cardW, cardH, ring);
            if (best == null || covered < best[4] - 1e-6) best = new double[] {s[0], s[1], cardW, cardH, covered};
        }
        return best;
    }

    /** The middle of a ring's opening a card never covers where a place leaves it free: PRESS_ROOM square round its centre, or the opening where that is smaller. */
    static Bounds pressRoom(Bounds ring) {
        double w = Math.min(PRESS_ROOM, ring.getWidth() - RING_WIDTH), h = Math.min(PRESS_ROOM, ring.getHeight() - RING_WIDTH);
        return new BoundingBox(ring.getMinX() + (ring.getWidth() - w) / 2, ring.getMinY() + (ring.getHeight() - h) / 2, Math.max(0, w), Math.max(0, h));
    }

    /** Whether a box lies wholly in a window of this size. */
    static boolean within(Bounds b, double w, double h) {
        return b.getMinX() >= -1e-6 && b.getMinY() >= -1e-6 && b.getMaxX() <= w + 1e-6 && b.getMaxY() <= h + 1e-6;
    }

    /** How much of a box a card at (x, y) of this size covers (px squared). */
    private static double covers(double x, double y, double w, double h, Bounds b) {
        return Math.max(0, Math.min(x + w, b.getMaxX()) - Math.max(x, b.getMinX())) * Math.max(0, Math.min(y + h, b.getMaxY()) - Math.max(y, b.getMinY()));
    }

    /**
     * Where a card of this size goes beside a ring in a window: below it, to its right, above it, to its left, in that order, the first
     * place where the whole card stands MARGIN inside the window and GAP clear of the ring; across the control it is centred as far as
     * the window lets it. {x, y, width, height}, or null where no side has the room.
     */
    static double[] beside(double winW, double winH, Bounds ring, double cardW, double cardH) {
        double cx = clamp(ring.getMinX() + ring.getWidth() / 2 - cardW / 2, MARGIN, winW - MARGIN - cardW);
        double cy = clamp(ring.getMinY() + ring.getHeight() / 2 - cardH / 2, MARGIN, winH - MARGIN - cardH);
        double[][] sides = {
                {cx, ring.getMaxY() + GAP},                     // below
                {ring.getMaxX() + GAP, cy},                     // right
                {cx, ring.getMinY() - GAP - cardH},             // above
                {ring.getMinX() - GAP - cardW, cy}};            // left
        for (double[] s : sides) {
            boolean inside = s[0] >= MARGIN - 1e-6 && s[1] >= MARGIN - 1e-6 && s[0] + cardW <= winW - MARGIN + 1e-6 && s[1] + cardH <= winH - MARGIN + 1e-6;
            boolean clear = s[0] + cardW <= ring.getMinX() - GAP + 1e-6 || s[0] >= ring.getMaxX() + GAP - 1e-6
                    || s[1] + cardH <= ring.getMinY() - GAP + 1e-6 || s[1] >= ring.getMaxY() + GAP - 1e-6;
            if (inside && clear) return new double[] {s[0], s[1], cardW, cardH};
        }
        return null;
    }

    private static double clamp(double v, double lo, double hi) { return Math.max(lo, Math.min(hi, v)); }

    /** A pulse's look: the card is placed again when the window or the control moved since it was. */
    private void follow() {
        if (layer == null || mode == Mode.DOWN) return;
        if (!Arrays.equals(placedFor, keyNow())) place();
    }

    /** The window's size and the control's box as they stand (NaN for no control), what place() was made for. */
    private double[] keyNow() {
        double w = ui.windowStack.getWidth(), h = ui.windowStack.getHeight();
        Bounds b = null;
        if (mode == Mode.STOP) {
            Node c = current();
            b = c == null ? null : ringed(c);
        }
        return b == null ? new double[] {w, h, Double.NaN, Double.NaN, Double.NaN, Double.NaN}
                : new double[] {w, h, b.getMinX(), b.getMinY(), b.getMaxX(), b.getMaxY()};
    }

    /* ----- finding the control, and bringing it into view ----- */

    /**
     * The control the card names, where the window lays it: its own, the one held while it is still laid, else the first laid with the
     * id; only where it has none, its fallback's (the goal card back on show takes the ring back from the clock's play, REV-TOUR2 7);
     * null for a card with none.
     */
    private Node current() {
        FirstHour.Card c = cards.get(index);
        if (c.control() != null) {
            Node own = control != null && c.control().equals(control.getId()) && laid(control) ? control : find(c.control());
            if (own != null) return own;
        }
        if (c.fallback() == null) return null;
        return control != null && c.fallback().equals(control.getId()) && laid(control) ? control : find(c.fallback());
    }

    /**
     * The first node under the window's own layers (not this one) with this id that is laid, or null: below the page's view too, so
     * place() can scroll it in (a short window, or a long list above automatic building's card, REV-TOUR2 2).
     */
    private Node find(String id) {
        List<Node> layers = ui.windowStack.getChildren();
        if (layers.isEmpty()) return null;
        Node[] hit = {null};
        walk(layers.get(0), n -> { if (hit[0] == null && id.equals(n.getId()) && laid(n)) hit[0] = n; });
        return hit[0];
    }

    /** Whether a node is laid in the window: in the scene, it and every ancestor visible, with a size. Shown or scrolled out of view alike. */
    static boolean laid(Node n) {
        if (n.getScene() == null) return false;
        for (Node p = n; p != null; p = p.getParent()) if (!p.isVisible()) return false;
        Bounds b = n.getLayoutBounds();
        return b.getWidth() >= .5 && b.getHeight() >= .5;
    }

    private static void walk(Node n, Consumer<Node> each) {
        each.accept(n);
        if (n instanceof Parent p) for (Node k : p.getChildrenUnmodifiable()) walk(k, each);
    }

    /** Whether a node is on show: in the scene, every ancestor visible, and some of it inside every scroller it stands in. */
    static boolean shown(Node n) {
        if (n.getScene() == null) return false;
        for (Node p = n; p != null; p = p.getParent()) if (!p.isVisible()) return false;
        return visibleBounds(n) != null;
    }

    /**
     * What the ring goes round: the control as the window shows it, or, for a row that takes the pointer on its children alone
     * (a Region whose pickOnBounds is off: the alert row, laid as wide as the strip it may fill), the children it shows.
     */
    static Bounds ringed(Node n) {
        Bounds all = visibleBounds(n);
        if (all == null || !(n instanceof Region r) || r.isPickOnBounds()) return all;
        double minX = Double.MAX_VALUE, minY = Double.MAX_VALUE, maxX = -Double.MAX_VALUE, maxY = -Double.MAX_VALUE;
        for (Node k : r.getChildrenUnmodifiable()) {
            Bounds b = k.isVisible() ? visibleBounds(k) : null;
            if (b == null) continue;
            minX = Math.min(minX, b.getMinX());
            minY = Math.min(minY, b.getMinY());
            maxX = Math.max(maxX, b.getMaxX());
            maxY = Math.max(maxY, b.getMaxY());
        }
        return maxX <= minX ? all : new BoundingBox(minX, minY, maxX - minX, maxY - minY);
    }

    /**
     * A node's box in the scene as far as the window and the scrollers it stands in show it; null where they show none of it. A window
     * narrower than the page lays the page wider and centred, its sides out of the window (REV-TOUR2 delta 9).
     */
    static Bounds visibleBounds(Node n) {
        Bounds b = n.localToScene(n.getLayoutBounds());
        double minX = b.getMinX(), minY = b.getMinY(), maxX = b.getMaxX(), maxY = b.getMaxY();
        if (n.getScene() != null) {
            minX = Math.max(minX, 0);
            minY = Math.max(minY, 0);
            maxX = Math.min(maxX, n.getScene().getWidth());
            maxY = Math.min(maxY, n.getScene().getHeight());
        }
        for (Node p = n.getParent(); p != null; p = p.getParent()) {
            if (!(p instanceof ScrollPane sp)) continue;
            Bounds v = sp.localToScene(sp.getLayoutBounds());
            minX = Math.max(minX, v.getMinX());
            minY = Math.max(minY, v.getMinY());
            maxX = Math.min(maxX, v.getMaxX());
            maxY = Math.min(maxY, v.getMaxY());
        }
        return maxX - minX < .5 || maxY - minY < .5 ? null : new BoundingBox(minX, minY, maxX - minX, maxY - minY);
    }

    /**
     * Every scroller the control stands in scrolled so it stands whole in its viewport, centred where it can be; the ones it already
     * stands whole in are left where they are. Whether any moved.
     */
    private static boolean scrollInto(Node n) {
        boolean moved = false;
        for (Node p = n.getParent(); p != null; p = p.getParent()) {
            if (!(p instanceof ScrollPane sp) || sp.getContent() == null) continue;
            Bounds b = sp.getContent().sceneToLocal(n.localToScene(n.getLayoutBounds()));
            double view = sp.getViewportBounds().getHeight(), run = sp.getContent().getLayoutBounds().getHeight() - view, span = sp.getVmax() - sp.getVmin();
            if (b == null || view <= 0 || run <= 0 || span <= 0) continue;
            double now = (sp.getVvalue() - sp.getVmin()) / span * run;
            if (b.getMinY() >= now - .5 && b.getMaxY() <= now + view + .5) continue;
            double want = clamp(b.getHeight() >= view ? b.getMinY() : b.getMinY() - (view - b.getHeight()) / 2, 0, run);
            sp.setVvalue(sp.getVmin() + want / run * span);
            moved = true;
        }
        return moved;
    }

    private boolean inCard(Object target) {
        for (Node p = target instanceof Node at ? at : null; p != null; p = p.getParent()) if (p == card) return true;
        return false;
    }

    /** Whether a node of the card is, or stands in, one of its controls: a button, or automatic building's switch. */
    private boolean onControl(Object target) {
        for (Node p = target instanceof Node at ? at : null; p != null && p != card; p = p.getParent())
            if (p instanceof javafx.scene.control.ButtonBase || SWITCH_ID.equals(p.getId())) return true;
        return false;
    }
}
