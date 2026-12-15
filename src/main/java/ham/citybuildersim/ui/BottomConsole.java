package ham.citybuildersim.ui;

import ham.citybuildersim.*;
import ham.citybuildersim.GamePrefs.ConsoleFigure;
import ham.citybuildersim.GamePrefs.ConsoleWing;
import java.util.*;
import javafx.event.Event;
import javafx.event.EventDispatchChain;
import javafx.event.EventDispatcher;
import javafx.event.EventTarget;
import javafx.geometry.Bounds;
import javafx.geometry.Point2D;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.control.ButtonBase;
import javafx.scene.control.Control;
import javafx.scene.control.ScrollBar;
import javafx.scene.control.ScrollPane;
import javafx.scene.effect.DropShadow;
import javafx.scene.input.KeyEvent;
import javafx.scene.input.MouseEvent;
import javafx.scene.input.ScrollEvent;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Arc;
import javafx.scene.shape.ArcType;
import javafx.scene.shape.SVGPath;
import javafx.scene.text.Text;
import javafx.scene.text.TextAlignment;
import static ham.citybuildersim.ui.Pieces.*;
import static ham.citybuildersim.ui.FinancesScreen.words;
import static ham.citybuildersim.ui.FinancesScreen.figure;

/**
 * The map's crowned bottom console (UX14): two independent wings and one fold handle.
 * WHY. Building and the city's paper were journeys through a page. These are second doors to the same tiles,
 * orders of one, borrowing ticket and finance forms; the clock and Treasury already stand in the top strip.
 * UX27 drew it to UX14's mock-01 (Jerus, 2026-12-03: "needs a polish, and clean buttons"): as shipped its doors were
 * flat words cut off by the window's foot, its figures 8 px and packed into half a wing, its knob a bare glyph.
 */
final class BottomConsole {
    /** The shell's crown and ends, and its share of the window (Jerus's confirmed mock-03). */
    static final double CROWN = 110, END = 82, SHARE = .60, KNOB = 36;
    /** Folded, the shell is a small half-disc this wide and tall, holding the knob and the two wings' icons (UX14's mock-02). */
    static final double FOLD_WIDTH = 168, FOLD_TALL = 44;
    /** ...its two icons' row this far under the cap's top, and the icons this size, PAD under its shoulders (UX27). */
    static final double FOLD_DROP = 10, FOLD_ICON = 16;
    /** The wings stand this far in from the shell's ends, clear of its round shoulders (UX14's mock-01). */
    static final double INSET = 56;
    /** ...and this far either side of the seam under the knob. */
    static final double SEAM = 30;
    /**
     * No word or door stands nearer than this to the shell's outline, its foot or a card's edge (Jerus, 2026-12-03: "some words are
     * right on the edge, and sometimes outside, which is unprofessional"); pastInset() finds any that does.
     */
    static final double PAD = 8;
    /** The wings' top in the shell: the shoulders' edge is at about 21 px where a head starts, HEAD_EASE in, and PAD under it. */
    static final double WING_TOP = 30;
    /**
     * ...so the wings' height above PAD of foot: a 12 px head, then the tiles and their names, or the figures and the doors, in
     * 70-71 px with 1-2 to spare, for at 125% and 150% a screen rounds each line up to its pixels (a 22 px line is 22.4 at 125%).
     */
    static final double WING_TALL = CROWN - WING_TOP - PAD;
    /** A wing's head stands this far in from the wing's outer end, where the shoulder curves down to PAD over its words. */
    static final double HEAD_EASE = 30;
    /** Space beside the panel and zoom, and between the shell and a card. */
    static final double SIDE = 16, ABOVE = 12;
    /** Cards take their content's height, up to this much, leaving the map around a short list. */
    static final double CARD_HEIGHT = 474;
    /** A quick-build tile's square, and the width the tile takes with its name: one size for every tile (UX27). */
    static final double TILE = 32, TILE_WIDTH = 70;
    /** More ›'s tile, narrower than a pick's: its name is one short word. */
    static final double MORE_WIDTH = TILE_WIDTH - 16;
    /** The divider between the advice and YOUR LAST: a hairline with this much room either side, so the row gives it 1 + 2 x this. */
    static final double DIVIDER_SIDE = 8;
    /** A tile's name: two lines of 9.5 px, whole (twoLines drops a generic last word before it would cut one). */
    static final double NAME_TALL = 23;
    /** Every console button is this tall, and its icon this size: one size, one shape, one icon style (UX27). */
    static final double BUTTON_TALL = 20, BUTTON_ICON = 13;
    /** A wing's caption line, where the wing's chooser stands at CHOOSER square. */
    static final double CAPTION_TALL = 12, CHOOSER = 16;
    /**
     * A figure's block, and its lines' baselines in it: the caption, the figure, its note (UX27). Each line stands whole at its own
     * height, so a descender is never cut, as "city credit" lost its y in a 9 px box of its own.
     */
    static final double FIGURE_TALL = 34;
    static final double[] FIGURE_LINES = {7, 21, 31.5};
    /** ...and a gauge's: the caption, the gauge's foot, the figure, its note. */
    static final double GAUGE_TALL = 56;
    static final double[] GAUGE_LINES = {7, 31, 43.5, 54};
    /** A figure's cell: its words' width and this much padding and hairline beside them, the first only its right padding. */
    static final double CELL_PAD = 18, FIRST_PAD = 8;
    /** The buyback door appears when the money wing has this much width. */
    static final double BUYBACK_MIN_WIDTH = 240;
    /** The rollover door appears when the money wing has this much width. */
    static final double ROLLOVER_MIN_WIDTH = 340;
    /** The inflation gauge spans this many rate points on either side of the player's target. */
    static final double INFLATION_SPAN = .10;
    /** The unemployment gauge reaches its full arc at this share of the labour force. */
    static final double UNEMPLOYMENT_MAX = .30;
    /** The borrowing and policy-rate gauges reach their full arcs at this yearly rate. */
    static final double RATE_MAX = .15;
    /** A button's look: plain, or the money's filled one that the wing's first door (Borrow) wears. */
    enum Look { PLAIN, MONEY }
    static final String LOOK = "console.look";
    /** A button bare at rest (a fold icon): its icon, not its pointer's ground, is what must keep PAD clear. */
    static final String BARE = "console.bare";
    /** The border's opacity: the accent's line along the shell and around a card, a quiet one. */
    static final double LINE = .42;

    /** A colour at an opacity, as CSS reads it. */
    static String css(String colour, double opacity) {
        Color c = Color.web(colour);
        return String.format(Locale.ROOT, "rgba(%d,%d,%d,%.2f)", (int) Math.round(c.getRed() * 255), (int) Math.round(c.getGreen() * 255),
                (int) Math.round(c.getBlue() * 255), opacity);
    }
    private final UserInterface ui;
    private final Frame frame;
    final Pane box = new Pane() { @Override protected void layoutChildren() { lay(); } };
    final Pane shell = new Pane();
    private final SVGPath outline = new SVGPath();
    /** The border along the crowned edge, a faint band inside it, and the shell's own shape that keeps the band inside (UX27). */
    private final SVGPath edge = new SVGPath(), rim = new SVGPath(), rimClip = new SVGPath();
    private final Region seam = new Region();
    final HBox wings = inShell(SEAM * 2);
    /** Folded, the two wings' icons either side of the knob; a click on either unfolds the console, as the knob's does. */
    final HBox foldIcons = inShell(KNOB + 20);
    final StackPane knob = new StackPane();
    final VBox card = new VBox(8), body = new VBox(8);
    final ScrollPane scroll = new ScrollPane(body);
    final Kept.Pool pool = new Kept.Pool(), cardPool = new Kept.Pool();
    final CapChips rollover;
    boolean folded;
    private boolean on, panel;
    private double available, lastWidth = -1, lastLeftWidth = -1, lastRightWidth = -1, lastScale = -1;
    private String surface;
    /** The card laid out last: rebuilding its pool is not a new card's arrival. */
    private String cardSurface;
    private javafx.scene.Scene arrivalScene;
    private Runnable arrivalPulse;
    private long arrivalGeneration;
    private boolean arrivalTaken, arrivalWriting;
    private Kept.Places arrivalPlace;
    private double arrivalBarValue = Double.NaN;
    private List<CityNeeds.Need> needs = List.of();
    private List<BuildAdvice.Suggestion> advice = List.of();
    private double adviceInvoice;
    private boolean buildsRead;
    private final Map<String, BuildTiles.Page> tiles = new HashMap<>();
    /** DrawnEdgeCheck's fixture (UXE1, quickAs()): these kinds as the advice's picks and as YOUR LAST, in place of the city's (null: its own). */
    private List<BuildingsTemplate> adviceAs;
    private List<BuildingsTemplate> lastAs;
    /** What quick build's wing showed at its last draw: the advice's tiles and YOUR LAST's (quickShown(), for DrawnEdgeCheck). */
    private int shownAdvice, shownLast;

    BottomConsole(UserInterface ui, Frame frame) {
        this.ui = ui;
        this.frame = frame;
        rollover = new CapChips(() -> ui.game.getRolloverCap(), c -> ui.game.setRolloverCap(c), ui::redraw, ui::redrawSoon);
        box.setPickOnBounds(false);
        box.setMinSize(0, 0);
        shell.setManaged(false);
        outline.setFill(Color.web(Palette.PANEL, .965));
        outline.setEffect(new DropShadow(14, 0, -4, Color.rgb(0, 0, 0, .5)));
        outline.setMouseTransparent(true);
        // The border (Jerus, 2026-12-03: "a little border would suit it nicely, something minimalist"): one pixel of the accent along
        // the crowned edge, not the foot, and a faint light band just inside it, clipped to the shell so nothing falls on the map.
        edge.setFill(null);
        edge.setStroke(Color.web(Palette.ACCENT, LINE));
        edge.setStrokeWidth(1);
        edge.setMouseTransparent(true);
        rim.setFill(null);
        rim.setStroke(Color.web("#ffffff", .05));
        rim.setStrokeWidth(4);
        rim.setClip(rimClip);
        rim.setMouseTransparent(true);
        seam.setManaged(false);
        seam.setMouseTransparent(true);
        seam.setStyle("-fx-background-color: " + Palette.EDGE + ";");
        shell.getChildren().addAll(outline, rim, edge, seam, wings, foldIcons);
        shell.setPickOnBounds(false);
        wings.setManaged(false);
        wings.setAlignment(Pos.TOP_CENTER);
        foldIcons.setManaged(false);
        foldIcons.setAlignment(Pos.CENTER);
        knob.setMinSize(KNOB, KNOB);
        knob.setPrefSize(KNOB, KNOB);
        knob.setMaxSize(KNOB, KNOB);
        knob.setEffect(new DropShadow(10, 0, -3, Color.rgb(0, 0, 0, .5)));
        knob.setAccessibleText("Fold console");
        knob.setManaged(false);
        knob.setOnMouseClicked(e -> { fold(); e.consume(); });
        knob.hoverProperty().addListener((o, was, is) -> dressKnob());
        knob.pressedProperty().addListener((o, was, is) -> dressKnob());
        dressKnob();
        knobIcon();
        card.setManaged(false);
        card.setStyle("-fx-background-color: " + Palette.RAISED + "; -fx-background-radius: 12; -fx-border-radius: 12; -fx-border-color: "
                + css(Palette.ACCENT, LINE) + "; -fx-padding: 12 14 12 14;");
        card.setEffect(new DropShadow(30, 0, 10, Color.rgb(0, 0, 0, .6)));
        card.setMinSize(0, 0);
        scroll.setFitToWidth(true);
        scroll.setMinSize(0, 0);
        Kept.followEnd(scroll);
        EventDispatcher dispatcher = scroll.getEventDispatcher();
        scroll.setEventDispatcher((event, tail) -> arrivalInput(dispatcher, event, tail));
        scroll.sceneProperty().addListener((o, was, now) -> { cancelArrival(); awaitCardLayout(); });
        VBox.setVgrow(scroll, Priority.ALWAYS);
        card.getChildren().add(scroll);
        // The card is unmanaged: a body grown after the card opens (its words' CSS lands a pulse later) asks lay() again, else the
        // card stood 3.2 px short until the next month's redraw (UX27, UiSteadyCheck's console-debt page).
        body.heightProperty().addListener((o, was, is) -> { if (Math.abs(was.doubleValue() - is.doubleValue()) > .1) box.requestLayout(); });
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
        if (!on) { surface = null; cardSurface = null; resetArrival(); cancelArrival(); }
        if (on) draw();
        frame.ticket.standOver(on ? (folded ? FOLD_TALL : CROWN + KNOB / 2) : 0);
        if (!on) frame.ticket.consoleUnderToasts(0);
        box.requestLayout();
        // (UXM1) The map's free part for the traffic lens's key and The chain's call-outs: past the panel, over the console; and
        // the call-outs on while The chain is the page beside the map.
        MapView map = ui.landScreen == null ? null : ui.landScreen.mapView();
        if (map != null) map.lensRoom(inPanel ? Frame.PANEL_WIDTH : 0, on ? (folded ? FOLD_TALL : CROWN + KNOB / 2) : 0,
                inPanel && ui.sectorScreen != null && ui.sectorScreen.chainOnShow());
    }

    /**
     * A box the shell holds unmanaged, placed by lay(), whose request for layout asks the console's box as well (UXE1). WHY: an
     * unmanaged node's request climbs only while the parents above it are clean, and a window's resize leaves the stage's pane
     * asking for a pass no pulse reaches (JavaFX forces that request on it when its own children move, in its parent's pass; a
     * managed node's request climbs on regardless). So the wings stood unlaid after a resize, their words 0 x 0 and their icons
     * in the wing's corner, until something managed asked (DrawnEdgeCheck section 5). The box is managed: its request reaches the
     * window, and its pass lays the shell out.
     */
    private HBox inShell(double spacing) {
        return new HBox(spacing) {
            @Override public void requestLayout() {
                super.requestLayout();
                if (box != null) box.requestLayout();
            }
        };
    }

    private void lay() {
        if (!on) return;
        double left = panel ? Frame.PANEL_WIDTH : 0;
        double construction = ui.constructionPanel != null && ui.constructionPanel.isVisible() ? ui.constructionPanel.getPrefWidth() : 0;
        double free = Math.max(0, box.getWidth() - left - Frame.GUTTER - construction - SIDE * 2);
        double tall = folded ? FOLD_TALL : CROWN;
        double width = folded ? Math.min(FOLD_WIDTH, free) : Math.min(box.getWidth() * SHARE, free);
        double x = left + SIDE + (free - width) / 2, y = box.getHeight() - tall;
        shell.resizeRelocate(x, y, width, tall);
        String path = folded ? foldedPath(width) : crownPath(width);
        if (!path.equals(outline.getContent())) {
            outline.setContent(path);
            rimClip.setContent(path);
            String open = path.substring(0, path.length() - 2);   // the same edge without " Z": its foot is the window's, unlined
            edge.setContent(open);
            rim.setContent(open);
        }
        // The knob rides the crown unfolded, half above it; folded, it sits in the half-disc between the wings' icons.
        knob.resizeRelocate(x + (width - KNOB) / 2, folded ? y + (FOLD_TALL - KNOB) / 2 : y - KNOB / 2 + 2, KNOB, KNOB);
        wings.setVisible(!folded);
        seam.setVisible(!folded);
        foldIcons.setVisible(folded);
        seam.resizeRelocate(Math.round(width / 2), 34, 1, CROWN - 34 - 12);
        foldIcons.resizeRelocate(0, FOLD_DROP, width, 28);   // a little under the middle: the cap's shoulders fall to PAD over the icons
        available = Math.max(0, (width - INSET * 2 - SEAM * 2) / 2);
        wings.resizeRelocate(INSET, WING_TOP, Math.max(0, width - INSET * 2), WING_TALL);
        double leftWidth = wingWidth(true), rightWidth = wingWidth(false), scale = renderScale();
        // One device pixel can change hands while the shell moves less than .5 logical px (125%); repack that resize too.
        if (Math.abs(lastWidth - width) > .5 || lastLeftWidth != leftWidth || lastRightWidth != rightWidth || lastScale != scale) {
            lastWidth = width; lastLeftWidth = leftWidth; lastRightWidth = rightWidth; lastScale = scale;
            draw();
        }
        // The toasts' corner, at the stage's bottom right (UserInterface): they stand over the shell, and over an open card, that reaches it (UXE1).
        double corner = box.getWidth() - UserInterface.TOAST_RIGHT - UserInterface.TOAST_WIDTH;
        double under = x + width > corner ? tall : 0;
        if (surface != null) {
            double cw = Math.min(560, Math.max(220, free));
            double ch = Math.min(CARD_HEIGHT, Math.min(card.prefHeight(cw), Math.max(100, y - KNOB / 2 - ABOVE - 68)));
            boolean byZoom = surface.equals("lenses") || surface.equals("quick");
            double cx = byZoom ? box.getWidth() - Frame.GUTTER - construction - SIDE - cw
                    : surface.endsWith("left") ? x : Math.min(x + width - cw, box.getWidth() - Frame.GUTTER - SIDE - cw);
            double cardX = Math.max(left + SIDE, cx), cardY = Math.max(60, y - KNOB / 2 - ABOVE - ch);
            card.resizeRelocate(cardX, cardY, cw, ch);
            if (cardX + cw > corner) under = Math.max(under, box.getHeight() - cardY);
        }
        frame.ticket.consoleUnderToasts(under);
    }

    /** The band's outline (UX14's mock-01): straight sides, round shoulders END tall, and a shallow arc up to the crown. */
    static String crownPath(double w) {
        double h = CROWN, e = CROWN - END, r = 34, c = -8;
        return "M0," + h + " V" + (e + r) + " Q0," + e + " " + r + "," + (e - 2)
                + " C" + w * .3 + "," + c + " " + w * .7 + "," + c + " " + (w - r) + "," + (e - 2)
                + " Q" + w + "," + e + " " + w + "," + (e + r) + " V" + h + " Z";
    }

    /** Folded (UX14's mock-02): the same shoulders and arc on a half-disc FOLD_TALL high. */
    static String foldedPath(double w) {
        double h = FOLD_TALL;
        return "M0," + h + " V" + (h - 12) + " Q0," + (h - 34) + " " + w * .18 + "," + (h - 36)
                + " C" + w * .36 + "," + (h - 40) + " " + w * .64 + "," + (h - 40) + " " + w * .82 + "," + (h - 36)
                + " Q" + w + "," + (h - 34) + " " + w + "," + (h - 12) + " V" + h + " Z";
    }

    void fold() {
        folded = !folded;
        surface = null;
        resetArrival();
        knob.setAccessibleText(folded ? "Unfold console" : "Fold console");
        knobIcon();
        place(on, panel);
    }
    boolean escape() { if (surface == null) return false; open(null); return true; }
    boolean showingCard() { return on && surface != null; }

    /** The knob's look: a framed round button with a chevron, lit under the pointer and deeper pressed, as every console button. */
    private void dressKnob() {
        boolean over = knob.isHover(), down = knob.isPressed();
        knob.setStyle("-fx-background-color: " + (down ? Palette.FIELD : over ? Palette.HOVER : Palette.CONTROL) + "; -fx-background-radius: "
                + KNOB / 2 + "; -fx-border-radius: " + KNOB / 2 + "; -fx-border-color: " + (down || over ? Palette.ACCENT : Palette.CONTROL_EDGE)
                + "; -fx-cursor: hand;");
    }

    /** The knob's chevron: down to fold, up to unfold. */
    private void knobIcon() {
        knob.getChildren().setAll(icon(folded ? Icons.UP : Icons.DOWN, Palette.TEXT_HEAD, 18));
    }

    /** A new city forgets purchases and the old city's form; a replay redraw keeps the chosen surface. */
    void forget(boolean keep) {
        pool.forget();
        cardPool.forget();
        rollover.leaveCity();
        if (!keep) { surface = null; cardSurface = null; resetArrival(); cancelArrival(); }
    }

    void open(String next) {
        if (next != null) frame.ticket.close();
        if ("buyback".equals(next)) {
            Debt d = ui.financesScreen.soonest();
            if (d != null) ui.financesScreen.prepareClose(d); else next = "debt";
        }
        if (!Objects.equals(surface, next)) {
            cancelArrival(); cardSurface = null;
            resetArrival();
            cardPool.forget(); arrivalHeading();
        }
        surface = next;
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
            cancelArrival(); cardSurface = null;
            resetArrival();
        }
        buildsRead = false;
        Kept.draw(pool, () -> {
            List<Node> drawn = List.of(Kept.scope("left", () -> wing(true)), Kept.scope("right", () -> wing(false)));
            if (!wings.getChildren().equals(drawn)) wings.getChildren().setAll(drawn);
            List<Node> icons = List.of(Kept.scope("fold-left", () -> foldIcon(true)), Kept.scope("fold-right", () -> foldIcon(false)));
            if (!foldIcons.getChildren().equals(icons)) foldIcons.getChildren().setAll(icons);
        });
        card.setVisible(surface != null);
        if (surface != null) {
            if (Objects.equals(cardSurface, surface) || arrivalTaken && arrivalTravel())
                Kept.Places.across(scroll, () -> Kept.draw(cardPool, this::drawCard));
            else if (arrivalTaken) Kept.draw(cardPool, this::drawCard);
            else {
                // A different card arrives at its heading even if the old fitting card was at its foot.
                Kept.Places.release(scroll);
                Kept.draw(cardPool, this::drawCard);
                arrivalHeading();
            }
            awaitCardLayout();
        } else {
            cardSurface = null;
            resetArrival();
            cancelArrival();
        }
    }

    /**
     * Player intent moves or asks to move this pane while it has scroll travel: a vertical wheel, scrolling key
     * (including Home or End), scrollbar movement or panning drag. A plain press that cannot move it is not intent.
     * Read the position after native dispatch, so child-owned navigation counts only when this pane actually moves.
     */
    private Event arrivalInput(EventDispatcher dispatcher, Event event, EventDispatchChain tail) {
        String arriving = surface;
        javafx.scene.Scene scene = scroll.getScene();
        long generation = arrivalGeneration;
        boolean pending = !arrivalWriting && on && arriving != null && !Objects.equals(cardSurface, arriving);
        if (!pending && arrivalPlace == null) return dispatcher.dispatchEvent(event, tail);
        boolean usable = pending && arrivalTravel();
        double before = scroll.getVvalue();
        boolean key = event instanceof KeyEvent e && e.getEventType() == KeyEvent.KEY_PRESSED
                && !e.isShiftDown() && !e.isControlDown() && !e.isAltDown() && !e.isMetaDown() && switch (e.getCode()) {
            case HOME, END, PAGE_UP, PAGE_DOWN, UP, DOWN -> true;
            default -> false;
        };
        boolean wheel = event instanceof ScrollEvent e && e.getEventType() == ScrollEvent.SCROLL
                && (e.getDeltaY() != 0 || e.getTextDeltaY() != 0);
        boolean bar = verticalBar(event.getTarget());
        boolean mouse = event instanceof MouseEvent e && (bar
                && (e.getEventType() == MouseEvent.MOUSE_PRESSED || e.getEventType() == MouseEvent.MOUSE_DRAGGED
                    || e.getEventType() == MouseEvent.MOUSE_RELEASED)
                || scroll.isPannable() && e.getEventType() == MouseEvent.MOUSE_DRAGGED);
        boolean release = event instanceof MouseEvent e && e.getEventType() == MouseEvent.MOUSE_RELEASED;
        if (event instanceof MouseEvent e && e.getEventType() == MouseEvent.MOUSE_PRESSED)
            arrivalBarValue = usable && bar ? before : Double.NaN;
        double barStart = arrivalBarValue;
        Event result = dispatcher.dispatchEvent(event, tail);
        if (usable && !arrivalWriting && generation == arrivalGeneration && scroll.getScene() == scene && Objects.equals(arriving, surface)
                && !Objects.equals(cardSurface, surface) && arrivalTravel()) {
            boolean moved = scroll.getVvalue() != before;
            boolean asked = (key || wheel) && (paneNavigation(event) || moved);
            if (asked || mouse && moved || release && !Double.isNaN(barStart) && scroll.getVvalue() != barStart) {
                arrivalTaken = true;
                Kept.Places.release(scroll);
                arrivalPlace = Kept.Places.capture(scroll);
                armArrivalPlace();
            }
        }
        if (release) {
            arrivalBarValue = Double.NaN;
            // A thumb or panning drag cannot be held until the native dispatch has released it.
            if (arrivalPlace != null) {
                if (arrivalTravel()) arrivalPlace = Kept.Places.capture(scroll);
                armArrivalPlace();
            }
        }
        return result;
    }

    /** A fitting card supplies no scroll intent, including the old card's still-fitting geometry. */
    private boolean arrivalTravel() {
        return scroll.getViewportBounds().getWidth() > 0 && scroll.getViewportBounds().getHeight() > 0 && Frame.run(scroll) > 0;
    }

    /** Controls with their own navigation keep an unmoving key or wheel; plain content can ask this pane to move. */
    private boolean paneNavigation(Event event) {
        boolean pageKey = event instanceof KeyEvent e && switch (e.getCode()) {
            case HOME, END, PAGE_UP, PAGE_DOWN -> true;
            default -> false;
        };
        for (Node n = event.getTarget() instanceof Node node ? node : null; n != null && n != scroll; n = n.getParent())
            if (n instanceof Control && !(n instanceof Label)
                    && !(n instanceof ButtonBase && (pageKey || event instanceof ScrollEvent))) return false;
        return true;
    }

    private boolean verticalBar(EventTarget target) {
        for (Node n = target instanceof Node node ? node : null; n != null && n != scroll; n = n.getParent())
            if (n instanceof ScrollBar bar && bar.getParent() == scroll
                    && bar.getOrientation() == javafx.geometry.Orientation.VERTICAL) return true;
        return false;
    }

    private void armArrivalPlace() {
        if (arrivalPlace != null && arrivalPlace.hold(scroll.getScene())) arrivalPlace = null;
    }

    /** Only a new card or a closed console retires the player's arrival and its pane-scoped hold. */
    private void resetArrival() {
        arrivalTaken = false;
        arrivalPlace = null;
        arrivalBarValue = Double.NaN;
        Kept.Places.release(scroll);
    }

    /** Own heading writes cannot take an arrival, and yield once the player has taken it. */
    private void arrivalHeading() {
        if (arrivalTaken) return;
        arrivalWriting = true;
        try { scroll.setVvalue(scroll.getVmin()); }
        finally { arrivalWriting = false; }
    }

    /** Repacking can draw twice before layout: old card geometry never supplies the new card's intent. */
    private void awaitCardLayout() {
        javafx.scene.Scene scene = scroll.getScene();
        if (!on || surface == null || Objects.equals(cardSurface, surface) || scene == null) return;
        if (arrivalScene == scene && arrivalPulse != null) return;
        cancelArrival();
        arrivalScene = scene;
        long generation = arrivalGeneration;
        String arriving = surface;
        arrivalPulse = () -> {
            if (generation != arrivalGeneration || scroll.getScene() != scene || !on || !Objects.equals(arriving, surface)) return;
            if (card.isNeedsLayout() || scroll.isNeedsLayout() || body.isNeedsLayout()
                    || scroll.getViewportBounds().getWidth() <= 0 || scroll.getViewportBounds().getHeight() <= 0) return;
            cardSurface = arriving;
            if (!arrivalTaken) {
                Kept.Places.release(scroll);
                arrivalHeading();
            }
            cancelArrival();
        };
        scene.addPostLayoutPulseListener(arrivalPulse);
    }

    /** Retire a listener outside the Scene's current walk; stale callbacks are inert immediately. */
    private void cancelArrival() {
        arrivalGeneration++;
        javafx.scene.Scene scene = arrivalScene;
        Runnable pulse = arrivalPulse;
        arrivalScene = null; arrivalPulse = null;
        if (scene != null && pulse != null) javafx.application.Platform.runLater(() -> scene.removePostLayoutPulseListener(pulse));
    }

    /* ----- the wings ----- */

    private VBox wing(boolean left) {
        ConsoleWing kind = ui.prefs.getConsoleWing(left);
        VBox column = Kept.column(2);
        column.setMinWidth(0);
        column.setPrefWidth(available);
        column.setMaxWidth(available);
        // On the left the wing's outer end is under the shoulder: a head and the rows under it stand HEAD_EASE in, the same line.
        // (Quick build eases only its first caption: its tiles' squares already stand in from their cells.)
        boolean eased = left && kind != ConsoleWing.QUICK_BUILD;
        column.setPadding(eased ? new javafx.geometry.Insets(0, 0, 0, HEAD_EASE) : javafx.geometry.Insets.EMPTY);
        double room = wingWidth(left) - (eased ? shell.snapSpaceX(HEAD_EASE) : 0);
        if (kind == ConsoleWing.QUICK_BUILD) {
            column.getChildren().add(Kept.scope("build", () -> quick(true, left)));
            return column;
        }
        // The chooser stands at the wing's inner end, beside the knob, where the crown is high; the outer end keeps off the shoulder.
        Label name = caption(title(kind), Palette.TEXT_LABEL);
        HBox head = Kept.row(8);
        head.setAlignment(Pos.CENTER_LEFT);
        head.setMinHeight(CAPTION_TALL);
        head.setMaxHeight(CAPTION_TALL);
        Region push = Kept.region(); HBox.setHgrow(push, Priority.ALWAYS);
        Node book = kind == ConsoleWing.DEBT ? Kept.scope("book", () -> link(bookWords(ui.game), "Open the city's paper over the map", () -> open("debt"))) : null;
        Node choose = Kept.scope("choose", () -> chooser(left));
        if (left) {
            head.getChildren().addAll(name, push);
            if (book != null) head.getChildren().add(book);
            head.getChildren().add(choose);
        } else {
            head.getChildren().addAll(choose, name, push);
            if (book != null) head.getChildren().add(book);
            head.setPadding(new javafx.geometry.Insets(0, HEAD_EASE, 0, 0));
        }
        column.getChildren().add(head);
        if (kind == ConsoleWing.LENSES) column.getChildren().add(Kept.scope("lenses", () -> lensButtons(false)));
        else column.getChildren().add(Kept.scope(kind, () -> figures(left, kind == ConsoleWing.GAUGES, room)));
        if (kind == ConsoleWing.DEBT) {
            HBox actions = Kept.row(6, Kept.scope("borrow", () -> borrowButton("Borrow over the map")));
            if (room >= BUYBACK_MIN_WIDTH) actions.getChildren().add(Kept.scope("buyback", () -> button(Icons.BACK, "Buy back", null, Look.PLAIN,
                    "Buy back a piece", () -> open("buyback"))));
            if (room >= ROLLOVER_MIN_WIDTH) actions.getChildren().add(Kept.scope("rollover", () -> button(Icons.EXCHANGE, "Rollover",
                    ": " + rollsWords(ui.game) + " ›", Look.PLAIN, "Choose how what falls due rolls", () -> open("rollover"))));
            column.getChildren().add(actions);
            Kept.give(column.onMouseClickedProperty(), e -> { open("debt"); e.consume(); });
        }
        return column;
    }

    /** The two equal columns' actual HBox allocation: snapped preferences, left-first shrink, then bounded resize/snap. */
    private double wingWidth(boolean left) {
        double preferred = shell.snapSizeX(available);
        double pixel = 1 / renderScale();
        double shortfall = Math.max(0, preferred + preferred + shell.snapSpaceX(wings.getSpacing()) - wings.getWidth());
        // For positive available width, the shortfall is below 2.5 pixels: at most one off each, left first.
        boolean shrink = left ? shortfall >= pixel : shortfall - pixel >= pixel;
        return shell.snapSizeX(Math.max(0, Math.min(available, preferred - (shrink ? pixel : 0))));
    }

    private double renderScale() {
        javafx.stage.Window window = shell.getScene() == null ? null : shell.getScene().getWindow();
        return window == null ? 1 : window.getRenderScaleX();
    }

    static String title(ConsoleWing wing) { return switch (wing) { case QUICK_BUILD -> "QUICK BUILD"; case DEBT -> "MONEY AND DEBT"; case GAUGES -> "THE CITY'S GAUGES"; case LENSES -> "MAP LENSES"; }; }

    /** A wing's icon, as the folded console shows it beside the knob. */
    static String wingIcon(ConsoleWing wing) { return switch (wing) { case QUICK_BUILD -> Icons.BUILD; case DEBT -> Icons.FINANCES; case GAUGES -> Icons.OVERVIEW; case LENSES -> Icons.LAYERS; }; }

    /** ...and its colour: the area each wing's doors lead to. */
    static String wingColour(ConsoleWing wing) { return switch (wing) { case QUICK_BUILD -> Palette.BUILDING_LIGHT; case DEBT, GAUGES -> Palette.MONEY_LIGHT; case LENSES -> Palette.TEXT_LABEL; }; }

    /** What the console's debt link says ahead of how many the city owes (TOUR1: it said "the book: 2 pieces"): "debts: 2". */
    static final String DEBTS = "debts: ";

    /** ...and what it says while the city owes none (TOUR1: it said "no city paper"). */
    static final String NO_DEBTS = "no debts";

    /** What the OWED figure's note says under the sum (TOUR1: "at face"; the full pages keep theirs): the sum is what is to be repaid. */
    static final String OWED_NOTE = "to repay";

    /** "debts: 2 ›", from the city's own list of its paper; "no debts ›" while it owes none. */
    static String bookWords(Game g) {
        int n = g.getDebtManager().getDebt().size();
        return (n == 0 ? NO_DEBTS : DEBTS + n) + " ›";
    }

    /** How what falls due rolls now, in the rollover chips' own words: "like for like". */
    static String rollsWords(Game g) {
        return FinancesScreen.ROLLOVER_CHIPS[g.getRolloverMode().ordinal()].toLowerCase(Locale.ROOT);
    }

    /** Folded, one wing's icon: a click unfolds the console. */
    private StackPane foldIcon(boolean left) {
        ConsoleWing kind = ui.prefs.getConsoleWing(left);
        StackPane mark = Kept.stack(icon(wingIcon(kind), wingColour(kind), FOLD_ICON));
        Pieces.prefSize(mark, 28, 28);
        mark.setMinSize(28, 28);
        mark.setMaxSize(28, 28);
        mark.setAccessibleText("Unfold console: " + title(kind).toLowerCase(Locale.ROOT));
        mark.getProperties().put(LOOK, Look.PLAIN);
        mark.getProperties().put(BARE, true);
        dressIcon(mark, false);
        if (Kept.isNew(mark)) {
            mark.hoverProperty().addListener((o, was, is) -> dressIcon(mark, false));
            mark.pressedProperty().addListener((o, was, is) -> dressIcon(mark, false));
        }
        Kept.tip(mark, "Unfold the console", 300);
        Kept.give(mark.onMouseClickedProperty(), e -> { e.consume(); if (folded) fold(); });
        return mark;
    }

    private void readBuilds() {
        Game g = ui.game;
        if (buildsRead) return;
        buildsRead = true;
        needs = CityNeeds.measure(g, SummaryScreen.WORDS);
        advice = adviceAs != null ? List.of() : BuildAdvice.builds(BuildAdvice.suggest(g, needs));
        // What placing the advice's picks shown charges, as Build's Overview reads it (BuildScreen.adviceTotal).
        List<BuildAdvice.Suggestion> shown = advice.subList(0, Math.min(3, advice.size()));
        adviceInvoice = adviceAs != null ? invoiceOf(adviceAs.subList(0, Math.min(3, adviceAs.size()))) : shown.isEmpty() ? 0 : g.buildRunInvoice(BuildAdvice.run(shown));
        tiles.clear();
    }

    /**
     * One pick of quick build: its template, its count (the advice's, or what is on site), what the count means, and where one of
     * YOUR LAST comes from ("ordered", "on site", "built most"; null for the advice's).
     */
    private record Pick(BuildingsTemplate template, long count, String why, String from) {
        boolean last() { return from != null; }
    }

    /** DrawnEdgeCheck's fixture (UXE1): `advice` as the advice's picks, one each, and `last` as YOUR LAST (null: the city's own), drawn again. */
    void quickAs(List<BuildingsTemplate> advice, List<BuildingsTemplate> last) {
        adviceAs = advice;
        lastAs = last;
        draw();
    }

    /** What quick build's wing showed at its last draw: {the advice's tiles, YOUR LAST's tiles}. */
    int[] quickShown() { return new int[] {shownAdvice, shownLast}; }

    /** What placing one of each of these kinds charges as one run (Game.buildRunInvoice()): the fixture's advice priced as the city's is. */
    private double invoiceOf(List<BuildingsTemplate> kinds) {
        if (kinds.isEmpty()) return 0;
        LinkedHashMap<BuildingsTemplate, Long> run = new LinkedHashMap<>();
        for (BuildingsTemplate t : kinds) run.merge(t, 1L, Long::sum);
        return ui.game.buildRunInvoice(run);
    }

    /**
     * Quick build (UX14's mock-01): THE ADVICE's picks, a divider and YOUR LAST, then More: the player's last orders this
     * session, else the city's own orders on site and then, where the wing still has room (the young town has few sites),
     * the kinds the city has built most: a click orders one more, so the wing is never left half empty.
     */
    private HBox quick(boolean inWing, boolean left) {
        readBuilds();
        Game g = ui.game;
        HBox row = Kept.row(0);
        row.setAlignment(Pos.TOP_LEFT);
        double room = inWing ? wingWidth(left) : Math.min(536, Math.max(0, box.getWidth() - Frame.GUTTER - SIDE * 2));
        // A first count by the tiles alone (the row fits its words to its room below).
        int limit = Math.max(1, (int) ((room - shell.snapSizeX(MORE_WIDTH)) / shell.snapSizeX(TILE_WIDTH)));
        LinkedHashMap<String, Pick> picked = new LinkedHashMap<>();
        for (BuildAdvice.Suggestion s : advice) if (picked.size() < Math.min(3, limit)) picked.put(s.template().getName(),
                new Pick(s.template(), s.count(), "The advice: " + s.count() + " × " + s.template().getName() + " · " + Money.money(s.price()) + " all in", null));
        if (adviceAs != null) for (BuildingsTemplate t : adviceAs) if (picked.size() < Math.min(3, limit) && !picked.containsKey(t.getName()))
            picked.put(t.getName(), new Pick(t, 1, "The advice: 1 × " + t.getName(), null));
        if (lastAs != null) {
            for (BuildingsTemplate t : lastAs) if (picked.size() < limit && !picked.containsKey(t.getName()))
                picked.put(t.getName(), new Pick(t, 1, "Your last order: 1 × " + t.getName(), "ordered"));
        }
        // The session already keeps the last player orders. Before there are any, show the city's own sites, then what it has built most.
        else for (BuildScreen.Receipt r : ui.buildScreen.receipts) if (picked.size() < limit && !picked.containsKey(r.name())) {
            BuildingsTemplate t = g.getBuildingManager().getTemplateByName(r.name());
            if (t != null) picked.put(r.name(), new Pick(t, r.quantity(), "Your last order: " + r.quantity() + " × " + r.name(), "ordered"));
        }
        if (lastAs == null && ui.buildScreen.receipts.isEmpty()) {
            for (BuildingsTemplate t : g.getBuildingManager().getTemplates()) {
                if (picked.size() >= limit) break;
                long site = BuildCard.onSite(g, t).citys();
                if (site > 0 && !picked.containsKey(t.getName())) picked.put(t.getName(), new Pick(t, site, "Your orders on site: " + site + " × " + t.getName(), "on site"));
            }
            // The young town has few sites: what is left of the wing shows the kinds the city has built most.
            if (picked.size() < limit) {
                // One walk over the stacks (BuildingManager.countByName's sum, by name), then the templates' order breaks ties.
                Map<String, Long> standing = new HashMap<>();
                for (BuildingsStacks stack : g.getBuildingManager().getStacksView()) standing.merge(stack.getBuilding().getName(), stack.getQuantity(), Long::sum);
                Map<BuildingsTemplate, Long> built = new LinkedHashMap<>();
                for (BuildingsTemplate t : g.getBuildingManager().getTemplates()) if (!t.isOwnedBySector()) {
                    long n = standing.getOrDefault(t.getName(), 0L);
                    if (n > 0) built.put(t, n);
                }
                built.entrySet().stream().sorted(Map.Entry.comparingByValue(Comparator.reverseOrder())).forEach(e -> {
                    if (picked.size() < limit && !picked.containsKey(e.getKey().getName()))
                        picked.put(e.getKey().getName(), new Pick(e.getKey(), 0, "The city's own: " + e.getValue() + " standing", "built most"));
                });
            }
        }
        List<Pick> advised = new ArrayList<>(), last = new ArrayList<>();
        Map<Pick, BuildTiles.Tile> tileOf = new HashMap<>();
        for (Pick p : picked.values()) {
            BuildAdvice.Category c = BuildAdvice.categoryOf(p.template());
            BuildTiles.Page page = tiles.computeIfAbsent(c.name(), ignored -> BuildTiles.of(g, c, needs));
            BuildTiles.Tile tile = page.tile(p.template().getName());
            if (tile == null) continue;
            tileOf.put(p, tile);
            (p.last() ? last : advised).add(p);
        }
        // The chooser stands at the wing's inner end: over More on the left, before the first group on the right.
        boolean leads = inWing && !left;
        double from = inWing && left ? HEAD_EASE : (TILE_WIDTH - TILE) / 2;   // the left wing's outer end is under the shoulder
        // The row fitted to its room (UXE1; Jerus's 1928 city: the advice empty and three of YOUR LAST put More and its chooser over
        // the money wing's figures). A group is as wide as the wider of its caption and its tiles. The advice first, as it is
        // picked first: as many of its tiles as fit, with its words where they fit too; then YOUR LAST in what is left, a tile
        // before its words.
        int a = advised.size(), l = last.size();
        double[] invoices = new double[a + 1];
        Arrays.fill(invoices, Double.NaN);
        while (a > 0 && quickWidth(leads, from, adviceWords(advised, a, invoices), a, null, 0) > room
                && quickWidth(leads, from, null, a, null, 0) > room) a--;
        // Where the advice has no tile at all, the city's next step stands under its caption in its place, in lines NEXT_WIDTH wide or
        // as wide as the row's room leaves (TOUR1): YOUR LAST and More keep their places, and the words keep every word whole.
        FirstHour.Next step = advised.isEmpty() ? FirstHour.next(g, frame.alerts.view(), ui.clockRunning, ui.seenSteps) : null;
        String said = step == null ? adviceWords(advised, a, invoices) : step.words() + NEXT_ARROW;
        double under = captionWidth(ADVICE_HEAD);
        if (step == null) {
            if (quickWidth(leads, from, said, a, null, 0) > room) said = null;
            while (l > 0 && quickWidth(leads, from, said, a, lastWords(last, l), l) > room && quickWidth(leads, from, said, a, null, l) > room) l--;
        } else {
            double floor = nextFloor(said), lead = shell.snapSpaceX(from + (leads ? CHOOSER + 4 + 4 : 0));
            while (l > 0 && quickWidth(leads, from, said, a, null, l, floor) > room) l--;
            under = Math.max(floor, Math.min(NEXT_WIDTH, room - lastWidth(null, l) - lead));
        }
        String lastSaid = l > 0 && quickWidth(leads, from, said, a, lastWords(last, l), l, under) <= room ? lastWords(last, l) : null;
        if (inWing) { shownAdvice = a; shownLast = l; }
        List<Node> adviceTiles = new ArrayList<>(), lastTiles = new ArrayList<>();
        for (Pick p : advised.subList(0, a)) adviceTiles.add(quickTile(p, tileOf.get(p)));
        for (Pick p : last.subList(0, l)) lastTiles.add(quickTile(p, tileOf.get(p)));
        Node lead = leads ? Kept.scope("choose", () -> chooser(false)) : null;
        String adviceSub = said;
        double adviceUnder = under;
        row.getChildren().add(Kept.scope("advice", () -> group(lead, from, ADVICE_HEAD, adviceSub, Palette.BUILDING_LIGHT, adviceTiles, adviceUnder, step)));
        if (!lastTiles.isEmpty()) {
            row.getChildren().add(Kept.scope("divider", BottomConsole::divider));
            row.getChildren().add(Kept.scope("last", () -> group(null, (TILE_WIDTH - TILE) / 2, LAST_HEAD, lastSaid, Palette.TEXT_LABEL, lastTiles)));
        }
        Region push = Kept.region(); HBox.setHgrow(push, Priority.ALWAYS);
        row.getChildren().add(push);
        row.getChildren().add(Kept.scope("more", () -> {
            VBox more = Kept.column(2);
            more.setAlignment(Pos.TOP_CENTER);
            HBox head = Kept.row(0);
            head.setAlignment(Pos.CENTER_RIGHT);
            head.setMinHeight(CAPTION_TALL);
            head.setMaxHeight(CAPTION_TALL);
            if (inWing && left) head.getChildren().add(Kept.scope("choose", () -> chooser(true)));
            more.getChildren().addAll(head, Kept.scope("tile", () -> moreTile(() -> ui.buildScreen.openCategory("Overview"))));
            return more;
        }));
        return row;
    }

    /** What the pointer says of the next step's link: where its click goes, in the game's own words for it. */
    private static String nextTip(FirstHour.Next next) {
        return switch (next.step()) {
            case PLAY -> "Run the clock  (Space)";
            case WARNING -> "Open " + next.page().label();
            case BUILD -> "Open Build";
            case DEBT -> "Open Borrow";
            case POLICIES -> "Open Policy";
            case QUIET -> "Open City History";
        };
    }

    /** The two groups' captions. */
    static final String ADVICE_HEAD = "THE ADVICE", LAST_HEAD = "YOUR LAST";

    /** The advice's next step (FirstHour.next) is broken into lines this wide under its caption, about three tiles, less where the row's room is short (nextFloor() is the least). */
    static final double NEXT_WIDTH = 3 * TILE_WIDTH;

    /** The most lines the next step takes under the caption: what the wing holds at 9.5 px (WING_TALL less the caption's line and its gap), so the words stand whole in the console. */
    static final int NEXT_LINES = 4;

    /** What ends the next step's words, the link's arrow, held to the word before it so a line never begins with it. */
    static final String NEXT_ARROW = "\u00A0›";

    /** A pick's tile, kept by its name: a click orders one, the map choosing its site. */
    private Node quickTile(Pick p, BuildTiles.Tile tile) {
        BuildingsTemplate t = p.template();
        Game.BuildRun offer = ui.game.quoteBuildRun(Map.of(t, 1L));
        return Kept.scope(t.getName(), () -> tile(tile, p, offer));
    }

    /**
     * The advice's words for its first `a` picks: "· all three ≈ $3.4M", priced as placing those shown (the first three's invoice
     * is readBuilds()'s; fewer are priced here, once each in `invoices`, NaN until then); null where the row shows none of its
     * picks, and where it has none the city's next step stands in its place (quick(): FirstHour.next, never "nothing to suggest").
     */
    private String adviceWords(List<Pick> advised, int a, double[] invoices) {
        if (a == 0) return null;
        if (a == Math.min(3, adviceAs != null ? adviceAs.size() : advice.size())) invoices[a] = adviceInvoice;
        else if (Double.isNaN(invoices[a])) {
            LinkedHashMap<BuildingsTemplate, Long> run = new LinkedHashMap<>();
            for (Pick p : advised.subList(0, a)) run.merge(p.template(), p.count(), Long::sum);
            invoices[a] = ui.game.buildRunInvoice(run);
        }
        return "· " + (a == 3 ? "all three" : a == 2 ? "both" : "it") + " ≈ " + Money.money(invoices[a]);
    }

    /** YOUR LAST's words for its first `l` picks: where they come from, in order ("· ordered", "· on site, built most"). */
    private static String lastWords(List<Pick> last, int l) {
        LinkedHashSet<String> from = new LinkedHashSet<>();
        for (Pick p : last.subList(0, l)) from.add(p.from());
        return "· " + String.join(", ", from);
    }

    /** The quick row's width as quick() lays it: the advice's group, the divider and YOUR LAST's group where it has tiles, and More. */
    private double quickWidth(boolean leads, double from, String adviceSub, int advised, String lastSub, int last) {
        return quickWidth(leads, from, adviceSub, advised, lastSub, last, captionWidth(ADVICE_HEAD));
    }

    /** ...with the advice's words, where it has no tiles, in lines no wider than `under` (the caption's, or the next step's). */
    private double quickWidth(boolean leads, double from, String adviceSub, int advised, String lastSub, int last, double under) {
        return groupWidth(leads, from, ADVICE_HEAD, adviceSub, advised, under) + lastWidth(lastSub, last);
    }

    /** What the row takes past the advice's group: the divider and YOUR LAST's group where it has tiles, and More. */
    private double lastWidth(String lastSub, int last) {
        double w = last > 0 ? shell.snapSizeX(1) + 2 * shell.snapSpaceX(DIVIDER_SIDE)
                + groupWidth(false, (TILE_WIDTH - TILE) / 2, LAST_HEAD, lastSub, last) : 0;
        return w + shell.snapSizeX(MORE_WIDTH);
    }

    /**
     * The least width the next step's words (with their arrow) are broken at: each word whole, and in no more than NEXT_LINES lines
     * so they stand whole in the wing's height. Found by halving, since a width gives no more lines than a narrower one.
     */
    static double nextFloor(String words) {
        double lo = 0;
        for (String word : words.split(" ")) lo = Math.max(lo, wordsWidth(word));
        double hi = Math.max(lo, wordsWidth(words));
        if (underCaption(words, lo).split("\n").length <= NEXT_LINES) return lo;
        while (hi - lo > 1) {
            double mid = Math.floor((lo + hi) / 2);
            if (underCaption(words, mid).split("\n").length <= NEXT_LINES) hi = mid; else lo = mid;
        }
        return hi;
    }

    /**
     * A group's width as group() lays it: the widest of its tiles, its caption line, which stands `from` in, after the chooser
     * and its 4 px margin where it leads, with 4 px between its pieces: the caption (9 px semibold) and its words (9.5 px), and,
     * with no tiles, its words' lines under the caption (underCaption()).
     */
    double groupWidth(boolean leads, double from, String name, String sub, int tiles) {
        return groupWidth(leads, from, name, sub, tiles, captionWidth(name));
    }

    /** ...with the words of a group that has no tiles broken at `under` (the caption's width, or the advice's next step's). */
    double groupWidth(boolean leads, double from, String name, String sub, int tiles, double under) {
        // Region snaps each child's preferred width and each margin/spacing separately, before the group's USE_PREF_SIZE minimum.
        double lead = shell.snapSpaceX(from) + (leads ? shell.snapSizeX(CHOOSER) + 2 * shell.snapSpaceX(4) : 0);
        double head = lead + shell.snapSizeX(TimeChart.textWidth(name, Palette.Fonts.sansStrongFont(9)))
                + (sub == null || tiles == 0 ? 0 : shell.snapSpaceX(4) + shell.snapSizeX(TimeChart.textWidth(sub, Palette.Fonts.sansFont(9.5))));
        double lines = sub == null || tiles > 0 ? 0 : shell.snapSpaceX(from + (leads ? CHOOSER + 4 + 4 : 0))
                + shell.snapSizeX(linesWidth(underCaption(sub, under)));
        return shell.snapSizeX(Math.max(Math.max(head, lines), tiles * shell.snapSizeX(TILE_WIDTH)));
    }

    /** A caption's width as caption() draws it (9 px semibold). */
    static double captionWidth(String name) { return Math.ceil(TimeChart.textWidth(name, Palette.Fonts.sansStrongFont(9))); }

    /** Words' width as a group's words draw them (9.5 px). */
    static double wordsWidth(String words) { return Math.ceil(TimeChart.textWidth(words, Palette.Fonts.sansFont(9.5))); }

    /** The widest of these lines (9.5 px). */
    static double linesWidth(String lines) {
        double w = 0;
        for (String line : lines.split("\n")) w = Math.max(w, TimeChart.textWidth(line, Palette.Fonts.sansFont(9.5)));
        return w;
    }

    /** A group's words where it has no tiles, without their "· ", broken into lines no wider than this (a word wider stands alone). */
    static String underCaption(String sub, double width) {
        String words = sub.startsWith("· ") ? sub.substring(2) : sub;
        StringBuilder out = new StringBuilder();
        String line = "";
        for (String word : words.split(" ")) {
            String tried = line.isEmpty() ? word : line + " " + word;
            if (!line.isEmpty() && wordsWidth(tried) > width) {
                out.append(out.isEmpty() ? "" : "\n").append(line);
                line = word;
            } else {
                line = tried;
            }
        }
        return out.append(out.isEmpty() ? "" : "\n").append(line).toString();
    }

    /**
     * A group of tiles under its caption: "THE ADVICE · all three ≈ $3.4T", the caption from in from the group's start (over its
     * first square's edge, or HEAD_EASE under the left wing's shoulder), and on the right wing the chooser before it (lead, or null);
     * its words (sub) left off where null. A group with no tiles says its words under its caption, where its tiles would stand,
     * broken into lines as wide as the caption (UXE1: on one line "THE ADVICE · nothing to suggest" took the room of two of YOUR LAST's).
     */
    private VBox group(Node lead, double from, String name, String sub, String tone, List<Node> members) {
        return group(lead, from, name, sub, tone, members, captionWidth(name), null);
    }

    /**
     * ...where a group with no tiles breaks its words at `width` instead, and as a link where it names the city's next step
     * (`step`, or null): hand under the pointer, lit and underlined as a door is, a click doing the step's own action.
     */
    private VBox group(Node lead, double from, String name, String sub, String tone, List<Node> members, double width, FirstHour.Next step) {
        boolean under = members.isEmpty() && sub != null;
        HBox head = sub == null || under ? Kept.row(4, caption(name, tone)) : Kept.row(4, caption(name, tone), words(sub, 9.5, Palette.TEXT_MUTED));
        if (lead != null) { head.getChildren().addFirst(lead); HBox.setMargin(lead, new javafx.geometry.Insets(0, 4, 0, 0)); }
        head.setAlignment(Pos.CENTER_LEFT);
        head.setMinHeight(CAPTION_TALL);
        head.setMaxHeight(CAPTION_TALL);
        Pieces.vMargin(head, new javafx.geometry.Insets(0, 0, 0, from));
        Node body;
        if (under) {
            // Its lines broken here, not by a width set on the label: a kept label keeps a width into its next draw's role (UXE1).
            String lines = underCaption(sub, width);
            Label said = step == null ? words(lines, 9.5, Palette.TEXT_MUTED) : link(lines, 9.5, nextTip(step), () -> ui.doNextStep(step));
            Pieces.vMargin(said, new javafx.geometry.Insets(0, 0, 0, from + (lead != null ? CHOOSER + 4 + 4 : 0)));
            body = said;
        } else {
            HBox row = Kept.row(0);
            row.getChildren().setAll(members);
            body = row;
        }
        VBox g = Kept.column(2, head, body);
        g.setMinWidth(Region.USE_PREF_SIZE);
        return g;
    }

    private static Region divider() {
        Region line = Kept.region();
        line.setMinWidth(1);
        line.setPrefWidth(1);
        line.setMaxWidth(1);
        line.setStyle("-fx-background-color: " + Palette.EDGE + ";");
        HBox.setMargin(line, new javafx.geometry.Insets(8, DIVIDER_SIDE, 6, DIVIDER_SIDE));
        return line;
    }

    /**
     * One pick as a tile (UX7's, at the console's one size): the kind's icon in a square of its colour, the count in
     * the corner - the advice's in the building colour, what is on site in a plain one - and its name, whole on two lines.
     * Under the pointer the square is ringed and its name lit; pressed, its tint deepens. A click orders one (placeRun).
     */
    private VBox tile(BuildTiles.Tile t, Pick p, Game.BuildRun offer) {
        BuildingLook.Look look = BuildingLook.of(t.template());
        StackPane square = Kept.stack(icon(look.icon(), look.colour(), 20));
        square.setMinSize(TILE, TILE);
        Pieces.prefSize(square, TILE, TILE);
        square.setMaxSize(TILE, TILE);
        square.getProperties().put(LOOK, look.colour());
        if (t.loses() || t.best()) square.getChildren().add(Kept.scope("mark", () -> {
            Region m = t.loses() ? BuildPanel.mark(BuildPanel.TRIANGLE, Palette.WARN, 8, 7) : BuildPanel.mark(BuildPanel.STAR, Palette.GOOD, 9, 9);
            StackPane.setAlignment(m, Pos.TOP_RIGHT);
            StackPane.setMargin(m, new javafx.geometry.Insets(3));
            return m;
        }));
        if (p.count() > 0) square.getChildren().add(Kept.scope("count", () -> {
            Label n = Kept.label(BuildPanel.shortCount(p.count()));
            n.setMinWidth(Region.USE_PREF_SIZE);
            n.setStyle(Palette.Fonts.monoSemiBold() + " -fx-font-size: 10px; -fx-text-fill: " + (p.last() ? Palette.TEXT_HEAD : "white")
                    + "; -fx-padding: 0 4 0 4; -fx-background-radius: 4; -fx-background-color: "
                    + (p.last() ? Palette.CONTROL_EDGE : "#c94f86") + ";");
            StackPane.setAlignment(n, Pos.BOTTOM_LEFT);
            StackPane.setMargin(n, new javafx.geometry.Insets(0, 0, -5, -5));
            return n;
        }));
        Label name = Kept.label(twoLines(t.name(), TILE_WIDTH - 6));
        name.setTextAlignment(TextAlignment.CENTER);
        name.setAlignment(Pos.TOP_CENTER);
        name.setMaxWidth(TILE_WIDTH - 4);
        name.setMinHeight(NAME_TALL);
        name.setMaxHeight(NAME_TALL);
        VBox tile = Kept.column(2, square, name);
        tile.setAlignment(Pos.TOP_CENTER);
        tile.setMinWidth(TILE_WIDTH); tile.setPrefWidth(TILE_WIDTH); tile.setMaxWidth(TILE_WIDTH);
        tile.setAccessibleText(t.name());
        dressTile(tile, square, name);
        if (Kept.isNew(tile)) {
            tile.hoverProperty().addListener((o, was, is) -> dressTile(tile, square, name));
            tile.pressedProperty().addListener((o, was, is) -> dressTile(tile, square, name));
        }
        String bill = Money.paid(offer.total(), 1);
        Kept.tip(tile, p.why() + "\n" + ui.buildScreen.panel.tipWords(t) + "\nBuild one · " + bill, 300);
        Kept.give(tile.onMouseClickedProperty(), e -> {
            e.consume();
            if (e.getClickCount() == 1) ui.buildScreen.placeRun(offer,
                    new BuildScreen.RunFrom(BuildAdvice.OVERVIEW, EnumSet.noneOf(BuildingType.class), false), ui::redraw);
        });
        return tile;
    }

    /** More ›: the same tile, plain, opening Build's Overview in the panel. */
    private VBox moreTile(Runnable go) {
        StackPane square = Kept.stack(icon(Icons.BUILD, Palette.TEXT_HEAD, 19));
        square.setMinSize(TILE, TILE);
        Pieces.prefSize(square, TILE, TILE);
        square.setMaxSize(TILE, TILE);
        square.getProperties().put(LOOK, null);
        Label name = Kept.label("More ›");
        name.setAlignment(Pos.TOP_CENTER);
        name.setMinHeight(NAME_TALL);
        name.setMaxHeight(NAME_TALL);
        VBox tile = Kept.column(2, square, name);
        tile.setAlignment(Pos.TOP_CENTER);
        tile.setMinWidth(MORE_WIDTH); tile.setPrefWidth(MORE_WIDTH); tile.setMaxWidth(MORE_WIDTH);
        tile.setAccessibleText("More: open Build");
        dressTile(tile, square, name);
        if (Kept.isNew(tile)) {
            tile.hoverProperty().addListener((o, was, is) -> dressTile(tile, square, name));
            tile.pressedProperty().addListener((o, was, is) -> dressTile(tile, square, name));
        }
        Kept.tip(tile, "Open Build", 300);
        Kept.give(tile.onMouseClickedProperty(), e -> { e.consume(); if (e.getClickCount() == 1) go.run(); });
        return tile;
    }

    /**
     * A tile's name on two lines at most, broken between words, measured at the pointer's semibold so it keeps its lines under the
     * pointer. A name too long for them is shortened on purpose: its last generic word dropped ("Small Childcare Centre" is "Small
     * Childcare"), then its last words with a dangling "&" ("Magnetite Mine & Concentrator" is "Magnetite Mine"); only a single
     * word wider than the tile is cut with an ellipsis. The tile's tip says the whole name. WHY: a wrapped label with the tight line
     * spacing let a third line show half cut, and an ellipsis read as a name the edge had cut (Jerus, 2026-12-03).
     */
    static String twoLines(String name, double room) {
        javafx.scene.text.Font f = Palette.Fonts.sansStrongFont(9.5);
        List<String> words = new ArrayList<>(List.of(name.trim().split("\\s+")));
        while (true) {
            String[] lines = lines(words, room, f);
            if (lines != null) return lines[1].isEmpty() ? lines[0] : lines[0] + "\n" + lines[1];
            if (words.size() == 1) break;
            int drop = words.size() - 1;
            for (int i = words.size() - 1; i > 0; i--) if (GENERIC.contains(words.get(i))) { drop = i; break; }
            words.remove(drop);
            while (words.size() > 1 && JOINS.contains(words.getLast())) words.removeLast();
        }
        return TimeChart.fit(words.getFirst(), room, f);
    }

    /** The words a shortened name does not end on. */
    static final Set<String> JOINS = Set.of("&", "and", "of", "for", "with", "-", "+", "/");

    /** The words in at most two lines within room, or null when they need more or a word is wider than room. */
    private static String[] lines(List<String> words, double room, javafx.scene.text.Font f) {
        String[] out = {"", ""};
        int line = 0;
        for (String w : words) {
            if (TimeChart.textWidth(w, f) > room) return null;
            String with = out[line].isEmpty() ? w : out[line] + " " + w;
            if (TimeChart.textWidth(with, f) <= room) out[line] = with;
            else if (line == 0) { line = 1; out[1] = w; }
            else return null;
        }
        return out;
    }

    /** The words a building's name can lose and still be read as the same kind: what it is, not what sort of building it is. */
    static final Set<String> GENERIC = Set.of("Centre", "Center", "Station", "Plant", "Service", "Services", "Office", "Facility",
            "Network", "Terminal", "Building", "Complex", "Depot", "Works", "Hall", "Site", "Yard");

    /** Whether twoLines keeps the whole name, or shortens it by whole words: never cut with an ellipsis. */
    static boolean nameWhole(String name, double room) {
        return !twoLines(name, room).contains("…");
    }

    /** A tile's look at rest, under the pointer (ringed, its name lit) and pressed (its tint deeper). */
    static void dressTile(VBox tile, StackPane square, Label name) {
        boolean over = tile.isHover(), down = tile.isPressed();
        String colour = (String) square.getProperties().get(LOOK);
        String ground = colour == null ? (down ? Palette.FIELD : over ? Palette.HOVER : Palette.CONTROL) : tint(colour, down ? .30 : over ? .22 : .16);
        String edge = over || down ? Palette.TEXT_HEAD : colour == null ? Palette.CONTROL_EDGE : tint(colour, .7);
        square.setStyle("-fx-background-radius: 8; -fx-border-radius: 8; -fx-border-width: " + (over || down ? 2 : 1.5)
                + "; -fx-background-color: " + ground + "; -fx-border-color: " + edge + ";");
        name.setStyle((over ? Palette.Fonts.sansSemiBold() + " -fx-text-fill: " + Palette.TEXT_HEAD + ";" : "-fx-text-fill: "
                + (colour == null ? Palette.TEXT_HEAD : Palette.TEXT_LABEL) + ";") + " -fx-font-size: 9.5px; -fx-line-spacing: -3;");
        tile.setStyle("-fx-cursor: hand;");
    }

    private HBox figures(boolean left, boolean gauges, double room) {
        HBox row = Kept.row(0);
        // As many of the player's figures as stand whole in the wing, in their order, by their words' widths (all five at 1536).
        List<ConsoleFigure> chosen = new ArrayList<>();
        double scale = renderScale();
        long roomPixels = devicePixels(room, scale), usedPixels = 0;
        for (ConsoleFigure key : ui.prefs.getConsoleFigures(left)) {
            // VBox snaps the block's preferred width up, and each inset separately. With USE_PREF_SIZE minima the row
            // cannot recover even two pixels that a raw text-width sum admitted (UXE3).
            long cellPixels = devicePixels(cellWidth(reading(ui.game, key, ui.financesScreen.soonest()), key == ConsoleFigure.RATING, gauges)
                    + shell.snapSpaceX(chosen.isEmpty() ? 0 : CELL_PAD - FIRST_PAD) + shell.snapSpaceX(FIRST_PAD), scale);
            if (usedPixels + cellPixels > roomPixels && !chosen.isEmpty()) break;
            chosen.add(key);
            usedPixels += cellPixels;
        }
        for (int i = 0; i < chosen.size(); i++) {
            ConsoleFigure key = chosen.get(i);
            boolean first = i == 0;
            row.getChildren().add(Kept.scope(key, () -> {
                Reading r = reading(ui.game, key, ui.financesScreen.soonest());
                List<Node> lines = new ArrayList<>(List.of(caption(r.label(), Palette.MONEY)));
                if (gauges) {
                    Gauge gauge = Kept.of(Gauge.class, Gauge::new); gauge.set(r.raw(), r.low(), r.high()); lines.add(gauge);
                }
                lines.add(key == ConsoleFigure.RATING ? Kept.scope("chip", () -> ratingChip(r.value())) : figure(r.value(), 15, Palette.TEXT_HEAD));
                lines.add(words(r.note(), 9.5, Palette.TEXT_LABEL));
                Lines block = Kept.of(Lines.class, Lines::new);
                block.set(gauges ? GAUGE_TALL : FIGURE_TALL, gauges ? GAUGE_LINES : FIGURE_LINES, lines);
                VBox f = Kept.column(0, block);
                f.setMinWidth(Region.USE_PREF_SIZE);
                f.setMaxWidth(Double.MAX_VALUE);
                HBox.setHgrow(f, Priority.ALWAYS);
                // Evenly across the wing, each after the first behind a hairline (UX14's mock-01).
                f.setStyle(first ? "-fx-padding: 0 8 0 0;" : "-fx-padding: 0 8 0 9; -fx-border-color: transparent transparent transparent "
                        + Palette.EDGE + "; -fx-border-width: 0 0 0 1;");
                Kept.tip(f, r.label() + ": " + r.value() + " · " + r.note(), 300);
                Kept.give(f.onMouseClickedProperty(), e -> { open("debt"); e.consume(); });
                return f;
            }));
        }
        return row;
    }

    /** JavaFX 21 ScaledMath.ceil's numerator, in whole device pixels. */
    private static long devicePixels(double width, double scale) {
        // Normalize the complete minimum once before adding cells; logical thirds need not sum exactly (150%).
        double scaled = width * scale;
        return (long) Math.ceil(scaled - Math.ulp(scaled));
    }

    /**
     * A figure cell's snapped minimum before its outer padding: the widest of its caption (9 px semibold), its figure (15 px
     * mono semibold, or the rating's 12 px chip with separately snapped insets) and its note (9.5 px), and a gauge's 64.
     */
    private double cellWidth(Reading r, boolean rating, boolean gauges) {
        double w = Math.max(TimeChart.textWidth(r.label(), Palette.Fonts.sansStrongFont(9)), TimeChart.textWidth(r.note(), Palette.Fonts.sansFont(9.5)));
        w = Math.max(w, rating ? TimeChart.textWidth(r.value(), Palette.Fonts.monoStrongFont(12)) + 2 * shell.snapSpaceX(6)
                : TimeChart.textWidth(r.value(), Palette.Fonts.monoStrongFont(15)));
        return shell.snapSizeX(gauges ? Math.max(w, 64) : w);
    }

    /** The rating as the strip's chip says it, in its colour. */
    private static Label ratingChip(String rating) {
        Label chip = Kept.label(rating);
        chip.setMinWidth(Region.USE_PREF_SIZE);
        chip.setStyle(Palette.Fonts.monoSemiBold() + " -fx-font-size: 12px; -fx-text-fill: " + Palette.ON_FILL + "; -fx-background-color: "
                + UserInterface.ratingColour(rating) + "; -fx-background-radius: 4; -fx-padding: 0 6 0 6;");
        chip.setMinHeight(15);
        chip.setMaxHeight(15);
        return chip;
    }

    record Reading(String label, double raw, String value, String note, double low, double high) { }

    /** Only public model readings: the ratio is Game's getter, with the same annual output as the strip. */
    static Reading reading(Game g, ConsoleFigure key, Debt due) {
        return switch (key) {
            case DEBT_TO_GDP -> new Reading("DEBT / GDP", g.getDebtToGdp(), FinancesScreen.pc1(g.getDebtToGdp()), "of annual GDP", 0, 1);
            case OWED -> new Reading("OWED", g.getCityDebt(), Money.money(g.getCityDebt()), OWED_NOTE, 0, g.getCityDebt());
            case RATING -> new Reading("RATED", Double.NaN, "" + g.getCreditRating(), "city credit", 0, 1);
            case NEXT_DUE -> new Reading("NEXT DUE", due == null ? 0 : due.getOustandingPrincipal(), due == null ? "nothing" : Money.money(due.getOustandingPrincipal()), due == null ? "no city debt" : CityCalendar.formatShort(due.getMaturityMonth()), 0, 1);
            case YOUR_RATE -> new Reading(FinanceFigures.YOUR_RATE, g.getInterestRate(), Money.pct2(g.getInterestRate()), "rated " + g.getCreditRating(), 0, RATE_MAX);
            case INFLATION -> new Reading("INFLATION", g.getPriceIndex().hasRate() ? g.getPriceIndex().inflation() : Double.NaN, g.getPriceIndex().hasRate() ? Money.pct2(g.getPriceIndex().inflation()) : "—", "target " + Money.pct2(g.getDebtManager().getInflationTarget()), g.getDebtManager().getInflationTarget() - INFLATION_SPAN, g.getDebtManager().getInflationTarget() + INFLATION_SPAN);
            case UNEMPLOYMENT -> new Reading("OUT OF WORK", g.getPopulationManager().getUnemploymentRate(), Money.pct2(g.getPopulationManager().getUnemploymentRate()), "of the labour force", 0, UNEMPLOYMENT_MAX);
            case BUDGET -> new Reading("BUDGET", g.getEconomyManager().getNationalAccounts().getBalance(), Money.signed(g.getEconomyManager().getNationalAccounts().getBalance(), false), "last month's balance", -g.getEconomyManager().getNationalAccounts().getTotalRevenue(), g.getEconomyManager().getNationalAccounts().getTotalRevenue());
            case POLICY_RATE -> new Reading(FinanceFigures.POLICY_RATE, g.getDebtManager().getPolicyRate(), Money.pct2(g.getDebtManager().getPolicyRate()), "the central bank's dial", 0, RATE_MAX);
        };
    }

    /* ----- the cards over the map ----- */

    private void drawCard() {
        VBox content = Kept.column(10);
        String name = surface.startsWith("settings") ? "Choose this wing" : surface.equals("lenses") ? "Map lenses"
                : surface.equals("quick") ? "Quick build" : surface.equals("rollover") ? "Rolling what falls due" : "The city's paper";
        HBox head = Kept.row(8, words(name, 15, Palette.TEXT_HEAD));
        head.getChildren().getFirst().setStyle(Palette.strong(15, Palette.TEXT_HEAD));
        head.setAlignment(Pos.CENTER_LEFT);
        Region push = Kept.region(); HBox.setHgrow(push, Priority.ALWAYS);
        head.getChildren().add(push);
        if (!surface.startsWith("settings") && !surface.equals("lenses") && !surface.equals("quick"))
            head.getChildren().add(Kept.scope("whole", () -> link("Open in Finances › The book", "Open the whole book",
                    () -> { open(null); ui.financesScreen.open("The book", null, null); })));
        head.getChildren().add(Kept.scope("close", () -> iconButton(Icons.CLOSE, CLOSE, () -> open(null))));
        content.getChildren().add(head);
        if (surface.startsWith("settings")) settings(content, surface.endsWith("left"));
        else if (surface.equals("lenses")) content.getChildren().add(lensButtons(true));
        else if (surface.equals("quick")) content.getChildren().add(quick(false, true));
        else if (surface.equals("rollover")) content.getChildren().add(ui.financesScreen.rolloverCard(rollover, ui::redraw, true));
        else if (surface.equals("close") || surface.equals("buyback")) ui.financesScreen.closePage(content, ui::redraw, () -> { open("debt"); ui.redraw(); }, true);
        else debt(content);
        if (!body.getChildren().equals(List.of(content))) body.getChildren().setAll(content);
    }

    private void debt(VBox content) {
        BookDesk desk = BookDesk.of(ui.game.getDebtManager());
        for (BookDesk.Line line : desk.lines()) content.getChildren().add(Kept.scope(line.debt(), () -> {
            Debt d = line.debt();
            HBox top = Kept.row(8, words(FinancesScreen.kindNoun(d) + " · " + CityCalendar.formatShort(d.getMaturityMonth()), 13, Palette.TEXT_HEAD));
            top.getChildren().getFirst().setStyle(Palette.strong(13, Palette.TEXT_HEAD));
            top.setAlignment(Pos.CENTER_LEFT);
            Region push = Kept.region(); HBox.setHgrow(push, Priority.ALWAYS);
            top.getChildren().addAll(push, Kept.scope("buy", () -> button(Icons.BACK, "Buy back", null, Look.PLAIN, "Open this piece's buyback card", () -> buyback(d))));
            HBox figs = Kept.row(0,
                    Kept.scope("coupon", () -> cell("COUPON", FinanceSheets.coupon(line), "issue yield " + Money.pct2(line.bookedRate()) + (d instanceof InflationLinkedBond ? " real" : ""), true, null)),
                    Kept.scope("left", () -> cell("LEFT", Money.money(line.face()), CityCalendar.until(ui.game.getMonth(), d.getMaturityMonth()), false, d)),
                    Kept.scope("month", () -> cell("A MONTH", Money.money(line.coupon()), "its coupon", false, null)),
                    Kept.scope("closed", () -> cell("IF CLOSED NOW", Money.signed(line.ifClosedNow(), false), "booked against the cash", false, null)));
            VBox piece = Kept.column(6, top, figs);
            piece.setStyle("-fx-background-color: " + Palette.PANEL + "; -fx-background-radius: 9; -fx-border-radius: 9; -fx-border-color: "
                    + Palette.EDGE + "; -fx-padding: 8 10 8 10;");
            return piece;
        }));
        if (desk.lines().isEmpty()) content.getChildren().add(words("No city paper outstanding.", 12, Palette.TEXT_MUTED));
        content.getChildren().add(ui.financesScreen.rolloverCard(rollover, ui::redraw, true));
        content.getChildren().add(Kept.row(8, Kept.scope("borrow", () -> borrowButton("Open the borrow ticket"))));
    }

    /**
     * The console's Borrow button, in a wing or on the debt card (the one on show carries the id): the control the tour's debt stop
     * points at (FirstHour.DEBT_CONTROL, TOUR1). The id is given at every draw, so a kept node never holds one it was not given.
     */
    private HBox borrowButton(String tip) {
        HBox b = button(Icons.BANKNOTE, "Borrow", null, Look.MONEY, tip, () -> { open(null); ui.openBorrowTicket(); });
        Kept.give(b.idProperty(), FirstHour.DEBT_CONTROL);
        return b;
    }

    /** One figure of a piece: its caption, the figure and its line, behind a hairline after the first. */
    private static VBox cell(String label, String value, String note, boolean first, Object noteKey) {
        Label cap = caption(label, Palette.MONEY), amount = figure(value, 13, Palette.TEXT_HEAD);
        Label foot = words(note, 10, Palette.TEXT_LABEL);
        if (noteKey != null) Kept.anchor(foot, noteKey);
        VBox c = Kept.column(1, cap, amount, foot);
        c.setMinWidth(Region.USE_PREF_SIZE);
        c.setMaxWidth(Double.MAX_VALUE);
        HBox.setHgrow(c, Priority.ALWAYS);
        c.setStyle(first ? "-fx-padding: 0 8 0 0;" : "-fx-padding: 0 8 0 9; -fx-border-color: transparent transparent transparent "
                + Palette.EDGE + "; -fx-border-width: 0 0 0 1;");
        return c;
    }

    private void settings(VBox content, boolean left) {
        content.getChildren().add(caption("THE WING", Palette.TEXT_LABEL));
        FlowPane kinds = Kept.flow(6, 6);
        for (ConsoleWing wing : ConsoleWing.values()) kinds.getChildren().add(Kept.scope(wing, () -> choice(wingIcon(wing), title(wing),
                ui.prefs.getConsoleWing(left) == wing, "Show this wing", () -> {
                    ui.prefs.setConsoleWing(left, wing); ui.prefs.save(ui.game.getGameFiles()); ui.redraw();
                })));
        content.getChildren().add(kinds);
        if (ui.prefs.getConsoleWing(left) == ConsoleWing.DEBT || ui.prefs.getConsoleWing(left) == ConsoleWing.GAUGES) {
            content.getChildren().add(caption("ITS FIGURES · click to keep or remove", Palette.TEXT_LABEL));
            List<ConsoleFigure> chosen = ui.prefs.getConsoleFigures(left);
            FlowPane figures = Kept.flow(6, 6);
            for (ConsoleFigure key : ConsoleFigure.values()) figures.getChildren().add(Kept.scope(key, () -> choice(null,
                    reading(ui.game, key, ui.financesScreen.soonest()).label(), chosen.contains(key), "Choose this figure", () -> {
                        List<ConsoleFigure> next = new ArrayList<>(ui.prefs.getConsoleFigures(left));
                        if (!next.remove(key)) next.add(key);
                        ui.prefs.setConsoleFigures(left, next); ui.prefs.save(ui.game.getGameFiles()); ui.redraw();
                    })));
            content.getChildren().add(figures);
        }
    }

    /** Whether the map's traffic lens is on (MapLenses). */
    boolean trafficOn() {
        MapView map = ui.landScreen == null ? null : ui.landScreen.mapView();
        return map != null && map.lenses().traffic();
    }

    /** The map's traffic lens put on or out: the console's Traffic and None, and Roads' "Traffic on the map"; the page redrawn where it moved, so Roads' switch says so. */
    void traffic(boolean on) {
        MapView map = ui.landScreen == null ? null : ui.landScreen.mapView();
        if (map == null || map.lenses().traffic() == on) return;
        map.traffic(on);
        ui.redraw();
    }

    private FlowPane lensButtons(boolean all) {
        FlowPane list = Kept.flow(6, 6);
        list.getChildren().add(Kept.scope("None", () -> button(Icons.CLOSE, "None", null, Look.PLAIN, "Put out the map's lit set and the traffic lens", () -> {
            frame.cards.putOut();
            traffic(false);
        })));
        // (UXM1) The traffic lens, in the card of all the lenses (the wing keeps its five, in its one height): every street tinted by the
        // streets' one flow, the key at the map's foot; pressed again, put out.
        if (all) list.getChildren().add(Kept.scope("Traffic", () -> button(Icons.ROADS, "Traffic", null, Look.PLAIN,
                "Tint the streets by their flow on the map; pressed again, put it out", () -> {
            boolean on = !trafficOn();
            if (on) frame.showGround();
            traffic(on);
        })));
        for (String name : List.of("Power and wires", "Water", "Freight")) list.getChildren().add(Kept.scope(name, () -> button(
                name.equals("Water") ? Icons.DROP : name.equals("Freight") ? Icons.LORRY : Icons.UTILITIES, name, null, Look.PLAIN,
                "Light its buildings on the map", () -> {
            if (name.equals("Freight")) frame.cards.light(() -> MapBuildings.works(ui.game, ui.game.getSectors().freight()), "Map lenses", () -> open("lenses"));
            else {
                List<BuildAdvice.Measure> measures = name.equals("Water") ? List.of(BuildAdvice.Measure.of(BuildAdvice.Kind.WATER))
                        : List.of(BuildAdvice.Measure.of(BuildAdvice.Kind.POWER), BuildAdvice.Measure.of(BuildAdvice.Kind.GRID));
                frame.cards.light(() -> MapBuildings.serving(ui.game, "console-" + name, name, measures), "Map lenses", () -> open("lenses"));
            }
        })));
        if (all) {
            list.getChildren().add(Kept.scope("Land", () -> button(Icons.ZONING, "Land and zoning", null, Look.PLAIN, "The land office's map and zones",
                    () -> ui.landScreen.mapView().expand())));
            list.getChildren().add(Kept.scope("Districts", () -> button(Icons.MAP, "Districts", null, Look.PLAIN, "The city's districts on its ground",
                    () -> frame.cards.light(() -> MapBuildings.of(ui.game, "console-districts", "Districts", t -> true), "Map lenses", () -> open("lenses")))));
            readBuilds();
            for (CityNeeds.Need need : needs) if (MapBuildings.need(ui.game, need) != null) list.getChildren().add(Kept.scope(need.label(), () -> button(Icons.LAYERS,
                    need.label(), null, Look.PLAIN, "Buildings that answer this need", () -> frame.cards.lightNeed(need))));
        } else list.getChildren().add(Kept.scope("All", () -> button(Icons.LAYERS, "All lenses ›", null, Look.PLAIN, "All the map's lenses", () -> open("lenses"))));
        return list;
    }

    /* ----- the console's one button: one height, one radius, one icon size, lit under the pointer and deeper pressed ----- */

    /** A caption in the strip's style: small capitals in semibold. */
    static Label caption(String text, String tone) {
        Label l = Kept.label(text);
        l.setMinWidth(Region.USE_PREF_SIZE);
        l.setStyle(Palette.strong(9, tone));
        return l;
    }

    /**
     * The console's button (UX27): BUTTON_TALL high and radius 6, its icon BUTTON_ICON and its words 11 px, with an
     * optional quieter tail ("Rollover" + ": like for like ›"). Plain on the control ground, or MONEY filled (Borrow).
     */
    static HBox button(String svg, String text, String tail, Look look, String tip, Runnable run) {
        Label main = Kept.label(text);
        main.setMinWidth(Region.USE_PREF_SIZE);
        HBox b = Kept.row(5);
        b.getChildren().add(icon(svg, look == Look.MONEY ? "white" : Palette.TEXT_LABEL, BUTTON_ICON));
        b.getChildren().add(main);
        Label rest = null;
        if (tail != null) {
            rest = Kept.label(tail);
            rest.setMinWidth(Region.USE_PREF_SIZE);
            HBox.setMargin(rest, new javafx.geometry.Insets(0, 0, 0, -5));
            b.getChildren().add(rest);
        }
        b.setAlignment(Pos.CENTER);
        b.setMinHeight(BUTTON_TALL);
        b.setPrefHeight(BUTTON_TALL);
        b.setMaxHeight(BUTTON_TALL);
        b.setMinWidth(Region.USE_PREF_SIZE);
        b.setMaxWidth(Region.USE_PREF_SIZE);
        b.getProperties().put(LOOK, look);
        Label tailLabel = rest;
        dressButton(b, main, tailLabel);
        if (Kept.isNew(b)) {
            b.hoverProperty().addListener((o, was, is) -> dressButton(b, (Label) b.getChildren().get(1), b.getChildren().size() > 2 ? (Label) b.getChildren().get(2) : null));
            b.pressedProperty().addListener((o, was, is) -> dressButton(b, (Label) b.getChildren().get(1), b.getChildren().size() > 2 ? (Label) b.getChildren().get(2) : null));
        }
        b.setAccessibleText(text + (tail == null ? "" : tail));
        Kept.tip(b, tip, 300);
        Kept.give(b.onMouseClickedProperty(), e -> {
            e.consume();
            if (e.getButton() == javafx.scene.input.MouseButton.PRIMARY && e.getClickCount() == 1) run.run();
        });
        return b;
    }

    /** A button's look at rest, under the pointer and pressed: plain ground lit to the hover's then sunk, or the money's fill lightened then darkened. */
    static void dressButton(HBox b, Label main, Label tail) {
        boolean over = b.isHover(), down = b.isPressed();
        boolean money = b.getProperties().get(LOOK) == Look.MONEY;
        String ground, edge;
        if (money) {
            ground = down ? mix("#1d5799", "#000000", .2) : over ? mix("#1d5799", Palette.MONEY, .3) : "#1d5799";
            edge = down ? Palette.MONEY_LIGHT : "#3b82d6";
        } else {
            ground = down ? Palette.FIELD : over ? Palette.HOVER : Palette.CONTROL;
            edge = down ? Palette.ACCENT : over ? "#4a6280" : Palette.CONTROL_EDGE;
        }
        b.setStyle("-fx-padding: 0 9 0 8; -fx-background-radius: 6; -fx-border-radius: 6; -fx-border-width: 1; -fx-background-color: "
                + ground + "; -fx-border-color: " + edge + "; -fx-cursor: hand;");
        main.setStyle((money ? Palette.strong(11, "white") : Palette.words(11, Palette.TEXT_HEAD)));
        if (tail != null) tail.setStyle(Palette.words(11, money ? Palette.MONEY_LIGHT : Palette.TEXT_LABEL));
    }

    /** The same button with its icon alone, square (the wing's chooser, a card's close). */
    StackPane iconButton(String svg, String tip, Runnable run) {
        StackPane b = Kept.stack(icon(svg, Palette.TEXT_LABEL, BUTTON_ICON));
        double size = BUTTON_TALL - 2;
        b.setMinSize(size, size);
        Pieces.prefSize(b, size, size);
        b.setMaxSize(size, size);
        b.getProperties().put(LOOK, Look.PLAIN);
        dressIcon(b, true);
        if (Kept.isNew(b)) {
            b.hoverProperty().addListener((o, was, is) -> dressIcon(b, true));
            b.pressedProperty().addListener((o, was, is) -> dressIcon(b, true));
        }
        b.setAccessibleText(tip);
        Kept.tip(b, tip, 300);
        Kept.give(b.onMouseClickedProperty(), e -> {
            e.consume();
            if (e.getButton() == javafx.scene.input.MouseButton.PRIMARY && e.getClickCount() == 1) run.run();
        });
        return b;
    }

    /** An icon button's look: framed (a chooser, a close) or bare until the pointer comes (the folded console's wing icons). */
    static void dressIcon(StackPane b, boolean framed) {
        boolean over = b.isHover(), down = b.isPressed();
        String ground = down ? Palette.FIELD : over ? Palette.HOVER : framed ? Palette.CONTROL : "transparent";
        String edge = down ? Palette.ACCENT : over ? "#4a6280" : framed ? Palette.CONTROL_EDGE : "transparent";
        b.setStyle("-fx-background-radius: 6; -fx-border-radius: 6; -fx-border-width: 1; -fx-background-color: " + ground
                + "; -fx-border-color: " + edge + "; -fx-cursor: hand;");
    }

    /** The wing's chooser: its figures and which wing it is. */
    private StackPane chooser(boolean left) {
        StackPane b = iconButton(Icons.SLIDERS, CHOOSE, () -> open(left ? "settings-left" : "settings-right"));
        b.setMinSize(CHOOSER, CHOOSER);
        Pieces.prefSize(b, CHOOSER, CHOOSER);
        b.setMaxSize(CHOOSER, CHOOSER);
        return b;
    }

    /** The chooser's words, which its tip and its accessible text say. */
    static final String CHOOSE = "Choose this wing and its figures";

    /** A card's close, which its tip and its accessible text say. */
    static final String CLOSE = "Close onto the map";

    /** A door in words, the accent's ("debts: 1 ›"), underlined under the pointer. */
    static Label link(String text, String tip, Runnable run) {
        return link(text, 10.5, tip, run);
    }

    /** ...at a size: the advice's next step is a door at the words' own 9.5 px. */
    static Label link(String text, double size, String tip, Runnable run) {
        Label l = Kept.label(text);
        l.setWrapText(false);
        l.setMinWidth(Region.USE_PREF_SIZE);
        Runnable dress = () -> l.setStyle("-fx-font-size: " + size + "px; -fx-text-fill: " + (l.isHover() ? Palette.ACCENT_LIGHT : Palette.ACCENT)
                + "; -fx-underline: " + l.isHover() + "; -fx-cursor: hand;");
        dress.run();
        if (Kept.isNew(l)) l.hoverProperty().addListener((o, was, is) -> dress.run());
        Kept.tip(l, tip, 300);
        Kept.give(l.onMouseClickedProperty(), e -> { e.consume(); if (e.getClickCount() == 1) run.run(); });
        return l;
    }

    /** A choice among several (a wing, a figure): the button, ringed in the accent with a tick while it is the one chosen. */
    private static HBox choice(String svg, String text, boolean chosen, String tip, Runnable run) {
        HBox b = button(chosen ? Icons.TICK : svg == null ? Icons.PLUS : svg, text, null, Look.PLAIN, tip, run);
        if (chosen) b.setStyle(b.getStyle() + " -fx-border-color: " + Palette.ACCENT + "; -fx-background-color: " + tint(Palette.ACCENT, .14) + ";");
        return b;
    }

    /* ----- UX27: nothing on or past an edge ----- */

    /**
     * Every word and door on show that stands nearer than PAD to the shell's outline or its foot, or to the open card's edge, each
     * as its words and its box in the scene: empty when the console is clean (Jerus, 2026-12-03: "some words are right on the edge,
     * and sometimes outside, which is unprofessional"). A word is its Text; a door, a tile, a chooser its box; a bare fold icon its
     * icon. A box is held PAD clear all round: points PAD out from its corners, on their quarter circles, and from its sides' middles
     * must fall inside the shell. In a card, the edge is the card's, and a word its own scroll has moved out of view is not counted.
     * ConsoleBench asserts it on the young town; PagePictures prints it under every console picture of any city.
     */
    List<String> pastInset() {
        List<String> past = new ArrayList<>();
        for (Node n : marks(shell)) {
            Bounds b = n.localToScene(n.getLayoutBounds());
            if (!clearOfShell(b, PAD - .5)) past.add(described(n, b));
        }
        if (card.isVisible()) {
            Bounds c = card.localToScene(card.getLayoutBounds()), view = scroll.localToScene(scroll.getLayoutBounds());
            double in = PAD - .5;
            for (Node n : marks(card)) {
                Bounds b = n.localToScene(n.getLayoutBounds());
                boolean scrolled = within(n, scroll);
                if (scrolled && (b.getMaxY() <= view.getMinY() || b.getMinY() >= view.getMaxY())) continue;
                boolean across = b.getMinX() >= c.getMinX() + in && b.getMaxX() <= c.getMaxX() - in;
                boolean down = scrolled || (b.getMinY() >= c.getMinY() + in && b.getMaxY() <= c.getMaxY() - in);
                if (!across || !down) past.add(described(n, b));
            }
        }
        return past;
    }

    /** The words and doors on show under root, the knob's own glyph aside: what pastInset() holds clear. */
    private static List<Node> marks(Node root) {
        List<Node> out = new ArrayList<>();
        walk(root, out);
        return out;
    }

    private static void walk(Node n, List<Node> out) {
        if (!n.isVisible()) return;
        if (n instanceof Text t && t.getText() != null && !t.getText().isBlank()) out.add(n);
        boolean bare = n.getProperties().containsKey(BARE);
        if (n.getProperties().containsKey(LOOK) && !bare) out.add(n);
        if (n instanceof javafx.scene.Parent p) for (Node c : p.getChildrenUnmodifiable()) {
            if (bare && c instanceof javafx.scene.Parent) out.add(c);   // a bare icon's own glyph
            walk(c, out);
        }
    }

    private boolean clearOfShell(Bounds b, double d) {
        double[][] corners = {{b.getMinX(), b.getMinY(), -1, -1}, {b.getMaxX(), b.getMinY(), 1, -1},
                {b.getMinX(), b.getMaxY(), -1, 1}, {b.getMaxX(), b.getMaxY(), 1, 1}};
        for (double[] k : corners) for (int step = 0; step <= 4; step++) {
            double a = Math.PI / 8 * step;
            if (!inShell(k[0] + k[2] * d * Math.cos(a), k[1] + k[3] * d * Math.sin(a))) return false;
        }
        return inShell(b.getCenterX(), b.getMinY() - d) && inShell(b.getCenterX(), b.getMaxY() + d);
    }

    private boolean inShell(double x, double y) {
        Point2D p = outline.sceneToLocal(x, y);
        return p != null && outline.contains(p);
    }

    private static boolean within(Node n, Node ancestor) {
        for (Node at = n.getParent(); at != null; at = at.getParent()) if (at == ancestor) return true;
        return false;
    }

    private static String described(Node n, Bounds b) {
        String what = n instanceof Text t ? "\"" + t.getText().replace('\n', ' ') + "\""
                : n.getAccessibleText() != null ? n.getAccessibleText() : n.getClass().getSimpleName();
        return what + String.format(Locale.ROOT, " at %.0f,%.0f %.0f x %.0f", b.getMinX(), b.getMinY(), b.getWidth(), b.getHeight());
    }

    /**
     * Lines set on their baselines, each at its own height, the block held to its height (UX27): a figure's caption, figure and note,
     * and a gauge between them. A line in a box shorter than its words is clipped, and one tall enough for its words overflows the wing.
     */
    static final class Lines extends Region {
        private double[] baselines = {0};

        void set(double tall, double[] at, List<Node> lines) {
            baselines = at;
            if (!getChildren().equals(lines)) getChildren().setAll(lines);
            setMinHeight(tall); setPrefHeight(tall); setMaxHeight(tall);
            requestLayout();
        }

        @Override protected double computePrefWidth(double height) {
            double w = 0;
            for (Node c : getManagedChildren()) w = Math.max(w, c.prefWidth(-1));
            return snappedLeftInset() + w + snappedRightInset();
        }

        @Override protected double computeMinWidth(double height) { return computePrefWidth(height); }

        @Override protected void layoutChildren() {
            List<Node> kids = getManagedChildren();
            for (int i = 0; i < kids.size(); i++) {
                Node c = kids.get(i);
                double w = c.prefWidth(-1), h = c.prefHeight(w);
                c.resizeRelocate(snappedLeftInset(), snappedTopInset() + baselines[Math.min(i, baselines.length - 1)] - c.getBaselineOffset(), w, h);
            }
        }
    }

    /** A semicircle picture: its two arcs are made once, its readings set by the kept draw. */
    static final class Gauge extends Region {
        private final Arc track = new Arc(32, 19, 28, 15, 0, 180), value = new Arc(32, 19, 28, 15, 180, 0);
        Gauge() {
            for (Arc arc : List.of(track, value)) { arc.setType(ArcType.OPEN); arc.setFill(null); arc.setStrokeWidth(4); }
            track.setStroke(Color.web(Palette.EDGE)); value.setStroke(Color.web(Palette.MONEY));
            getChildren().addAll(track, value); setMinSize(64, 22); setPrefSize(64, 22); setMaxSize(64, 22);
        }
        void set(double raw, double low, double high) { value.setLength(Double.isFinite(raw) && high > low ? -180 * Math.max(0, Math.min(1, (raw - low) / (high - low))) : 0); }
    }
}
