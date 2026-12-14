package ham.citybuildersim.ui;

import java.util.EnumSet;
import java.util.Objects;
import java.util.function.Supplier;
import javafx.event.Event;
import javafx.event.EventHandler;
import javafx.event.EventTarget;
import javafx.event.EventType;
import javafx.scene.Node;
import javafx.scene.control.ButtonBase;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.input.MouseButton;
import javafx.scene.input.MouseEvent;
import javafx.stage.Window;

/**
 * The window's input fence: when what a key or a click means in the window changes, no key or click that began before the change
 * acts on what came.
 *
 * WHY: TOUR2's review found the same fault four rounds over. A key held down, or a double-click, began on one screen and acted on
 * the next: Enter held to found a city skipped the tutorial's first card; a double-click on the start screen's tutorial button
 * landed its second click on the founding page's Insane preset; a held Enter at the last card submitted a pending Build order; the
 * opening policies' Enter answered the tour's offer. Round three mended them with one fence, told of each change by the screens
 * that made it and keeping its own account of what was down; round four found the fence told too little (a popup closed, a sheet
 * folded, a search turned Enter into Found, each without telling it) and its account wrong (a layer gone in its own press is sent
 * its release apart from the window, so a button stayed "down" for good). So the fence now asks rather than is told, and reads
 * rather than remembers:
 * - What a key or a click means is one reading, UserInterface.inputMeaning(): the screen, the dialog, the tutorial's card, the map's
 *   cards, the chart's full screen, the frame's sheet and popups, the founding search's picks, in the order the window's key filter
 *   routes a key. The fence takes it at every key and pointer event (a move aside) and rises when it reads differently from the
 *   last; no screen calls it, so none can forget to.
 * - A mouse button is down only while the last mouse event said so (its isPrimaryButtonDown() and the rest; a move without one
 *   clears them all), and the node a press landed on hears its own release too: JavaFX fixes a press's target after the press is
 *   dispatched (Scene.MouseHandler), so a node the press took out of the scene is sent its release apart from the window.
 * - A key is down from its press until its own release, or until the window loses the focus.
 *
 * On the stage, not the scene: the window's filters run before the scene's, and what one consumes no later dispatcher hears, where
 * a filter on the scene that consumes leaves the scene's other filters running (every handler on one node is called).
 *
 * The rule (REV-TOUR2 deltas 3 and 4): while up, a press that began before the change acts on nothing - a key's repeats, a key
 * pressed while another key or a mouse button is down, a press while another button is down, the second click of a double-click
 * (a click count above one), and the release-made click and the drags of a gesture begun before it. It falls at a fresh press
 * with no key and no button down, and that press acts. Releases always pass, so what tracks a key or a button held (the map's pan
 * keys, the clock's held press) hears them; a button a press armed before the change is disarmed instead. Modifiers do not count.
 */
final class InputFence {

    /** Up: what a key or a click means changed since the last fresh press. */
    private boolean up;

    /** The window's reading of what a key or a click means (UserInterface.inputMeaning()). */
    private Supplier<Object> meaningOf = () -> "";

    /** That reading at the last event the fence saw. */
    private Object meaning;

    /** The keys down (modifiers aside), each from its press to its own release. */
    private final EnumSet<KeyCode> keysDown = EnumSet.noneOf(KeyCode.class);

    /** The mouse buttons down, as the last mouse event said. */
    private final EnumSet<MouseButton> buttonsDown = EnumSet.noneOf(MouseButton.class);

    /** A press seen whose click may still come (the scene makes it at once after the release, or not at all). */
    private boolean pressOpen;

    /** The pointer's gesture under way (its release, click and drags) began before the change, or was held at its press. */
    private boolean staleGesture;

    /** The count of presses, each press's gesture by its number; and the last whose release the window heard. */
    private int gesture, heard;

    /** What the press of a button still down landed on, and what had the focus at the press of a key still down: a button either armed is disarmed when the meaning changes. */
    private EventTarget pressedOn, keyedOn;

    /** How many presses the fence has held back since it was made: what a harness reads to see it worked. */
    private int heldBack;

    /** On this window, before anything in it hears a key or the pointer, reading what they mean from the window itself. */
    void install(Window window, Supplier<Object> meaning) {
        meaningOf = meaning;
        window.addEventFilter(KeyEvent.ANY, this::key);
        window.addEventFilter(MouseEvent.ANY, this::mouse);
        window.focusedProperty().addListener((o, was, now) -> {
            if (now) return;
            keysDown.clear();
            buttonsDown.clear();
            pressOpen = false;
            pressedOn = keyedOn = null;
        });
    }

    /** The reading taken; where it differs from the last, the fence rises, judged on what was down before the event in hand. */
    private void look() {
        Object now = meaningOf.get();
        if (Objects.equals(now, meaning)) return;
        boolean first = meaning == null;
        meaning = now;
        if (!first) raise();
    }

    /** What a key or a click means changed: what is down now, and a gesture whose click is still to come, began before it. */
    private void raise() {
        up = true;
        staleGesture = !buttonsDown.isEmpty() || pressOpen;
        if (!buttonsDown.isEmpty()) disarm(pressedOn);
        if (!keysDown.isEmpty()) disarm(keyedOn);
        pressedOn = keyedOn = null;       // nothing of the window before is kept
    }

    /** The button this target is part of let go, where a press armed it: its release fires nothing. */
    private static void disarm(EventTarget target) {
        if (!(target instanceof Node n)) return;
        for (Node at = n; at != null; at = at.getParent())
            if (at instanceof ButtonBase b) { if (b.isArmed()) b.disarm(); return; }
    }

    /** Whether the fence is up, the window's reading taken first. */
    boolean isUp() {
        look();
        return up;
    }

    /** How many presses it has held back. */
    int heldBack() { return heldBack; }

    /** The fence down as a fresh press puts it down, the reading taken as it stands: the mutation a harness plays a pair under to show it red without the fence. */
    void downAsIfFresh() {
        meaning = meaningOf.get();
        up = false;
        staleGesture = false;
    }

    private void key(KeyEvent e) {
        EventType<KeyEvent> type = e.getEventType();
        KeyCode code = e.getCode();
        if (type != KeyEvent.KEY_TYPED && code.isModifierKey()) return;
        look();
        if (type == KeyEvent.KEY_RELEASED) {
            keysDown.remove(code);
            if (keysDown.isEmpty()) keyedOn = null;
        } else if (type == KeyEvent.KEY_TYPED) {
            if (up) e.consume();        // the character of a key held back, or of one held from before
        } else if (type == KeyEvent.KEY_PRESSED) {
            boolean repeat = !keysDown.add(code);
            if (!repeat) keyedOn = e.getTarget();
            if (!up) return;
            if (repeat || keysDown.size() > 1 || !buttonsDown.isEmpty()) hold(e);
            else up = false;        // a fresh press, nothing else down: the fence falls, and the press acts
        }
    }

    private void mouse(MouseEvent e) {
        EventType<? extends MouseEvent> type = e.getEventType();
        if (type == MouseEvent.MOUSE_MOVED) {
            readButtons(e);
            pressOpen = false;          // a move without a button: the last gesture is over, its click made or never to come
            return;
        }
        if (type != MouseEvent.MOUSE_PRESSED && type != MouseEvent.MOUSE_RELEASED && type != MouseEvent.MOUSE_CLICKED
                && type != MouseEvent.MOUSE_DRAGGED && type != MouseEvent.DRAG_DETECTED) return;
        look();
        readButtons(e);
        if (type == MouseEvent.MOUSE_PRESSED) pressed(e);
        else if (type == MouseEvent.MOUSE_RELEASED) {
            heard = gesture;
            if (buttonsDown.isEmpty()) pressedOn = null;
        } else if (type == MouseEvent.MOUSE_CLICKED) {
            boolean ofAPress = pressOpen;
            pressOpen = false;
            if (staleGesture || (up && !ofAPress)) hold(e);       // a gesture's from before, or a click no press was seen to begin
        } else if (staleGesture) hold(e);                       // its drags
    }

    private void pressed(MouseEvent e) {
        gesture++;
        hearRelease(e.getTarget(), gesture);
        pressOpen = true;
        pressedOn = e.getTarget();
        staleGesture = false;
        if (!up) return;
        boolean another = false;
        for (MouseButton b : buttonsDown) another |= b != e.getButton();
        if (another || e.getClickCount() > 1 || !keysDown.isEmpty()) {
            staleGesture = true;
            hold(e);
        } else up = false;          // a fresh press, nothing else down: the fence falls, and the press acts
    }

    /** The node this press landed on hears its release: where the press took it out of the scene, the window never does. */
    private void hearRelease(EventTarget target, int ofGesture) {
        if (!(target instanceof Node n)) return;
        EventHandler<MouseEvent>[] once = new EventHandler[1];
        once[0] = r -> {
            n.removeEventFilter(MouseEvent.MOUSE_RELEASED, once[0]);
            if (ofGesture != gesture || heard == ofGesture) return;       // the window heard it, or a later press is under way
            heard = ofGesture;
            look();
            readButtons(r);
            if (buttonsDown.isEmpty()) pressedOn = null;
        };
        n.addEventFilter(MouseEvent.MOUSE_RELEASED, once[0]);
    }

    /** The buttons down, as this event says. */
    private void readButtons(MouseEvent e) {
        buttonsDown.clear();
        if (e.isPrimaryButtonDown()) buttonsDown.add(MouseButton.PRIMARY);
        if (e.isSecondaryButtonDown()) buttonsDown.add(MouseButton.SECONDARY);
        if (e.isMiddleButtonDown()) buttonsDown.add(MouseButton.MIDDLE);
        if (e.isBackButtonDown()) buttonsDown.add(MouseButton.BACK);
        if (e.isForwardButtonDown()) buttonsDown.add(MouseButton.FORWARD);
    }

    private void hold(Event e) {
        e.consume();
        heldBack++;
    }
}
