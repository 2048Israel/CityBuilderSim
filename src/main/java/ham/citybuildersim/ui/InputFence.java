package ham.citybuildersim.ui;

import java.util.EnumSet;
import javafx.event.EventTarget;
import javafx.scene.Node;
import javafx.scene.control.ButtonBase;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.input.MouseEvent;
import javafx.stage.Window;

/**
 * The window's input fence: when what the window shows changes, no key or click that began before the change acts on what came.
 *
 * WHY: TOUR2's review found the same fault five times over in three rounds. A key held down, or a double-click, began on one
 * screen and acted on the next: Enter held to found a city skipped the tutorial's first card; a double-click on the start
 * screen's tutorial button landed its second click on the founding page's Insane preset; a held Enter at the last card
 * submitted a pending Build order; a held Right raised the clock's speed; the opening policies' Enter answered the tour's
 * offer. Each round mended its finds with a guard in the one control (the tour's held keys, the popup's held Enter, the
 * switch's click count), and each round found more. This is the guard once, at the source: the window, which every key and
 * pointer press crosses before any control sees it (an event filter on the stage runs before the scene's, so what it consumes
 * no control hears). No control keeps a guard of its own.
 *
 * The rule (Jerus's orchestrator, REV-TOUR2 delta 3): the fence rises whenever a screen, a card, the offer, a popup or the
 * founding page appears or changes (raise(): UserInterface.clearMenu() on a new screen, the tour's cards, offer and end, the
 * quit dialog). While it is up, a press that began before the change acts on nothing: a key's repeats, a key pressed while
 * another is still down, a click whose press came before, and the second click of a double-click (a click count above one),
 * with what follows each. It falls at a fresh press once every key is up and no mouse button is down, and that press acts.
 * Releases always pass, so what tracks a key or a button held (the map's pan keys, the clock's held press) hears them; a button
 * armed by a press before the change (a click's, or Enter's or Space's on the focused button) is disarmed instead. Modifier keys do not count: none acts alone. A window that loses the
 * focus forgets what was down, as it never hears those releases.
 */
final class InputFence {

    /** Up: the window changed since the last fresh press. */
    private boolean up;

    /** The keys down now (modifiers aside), as the window heard their presses and releases. */
    private final EnumSet<KeyCode> keysDown = EnumSet.noneOf(KeyCode.class);

    /** A mouse button down now. */
    private boolean buttonDown;

    /** A release heard whose click the scene has still to make (it makes it at once, in the same pass: until then it is pending). */
    private boolean clickPending;

    /** The pointer's gesture under way (its press, release, click and drags) began before the change, or was fenced at its press. */
    private boolean staleGesture;

    /** What the press of a mouse button still down landed on: a button it armed is disarmed when the window changes under it. */
    private EventTarget pressedOn;

    /** What had the focus at the press of a key still down: a button Enter or Space armed there is disarmed when the window changes under it. */
    private EventTarget keyedOn;

    /** How many presses the fence has held back since it was made: what a harness reads to see it worked. */
    private int heldBack;

    /** On this window, before anything in it hears a key or the pointer. */
    void install(Window window) {
        window.addEventFilter(KeyEvent.KEY_PRESSED, this::keyPressed);
        window.addEventFilter(KeyEvent.KEY_RELEASED, e -> { keysDown.remove(e.getCode()); if (keysDown.isEmpty()) keyedOn = null; });
        window.addEventFilter(KeyEvent.KEY_TYPED, e -> { if (up) e.consume(); });
        window.addEventFilter(MouseEvent.MOUSE_PRESSED, this::mousePressed);
        window.addEventFilter(MouseEvent.MOUSE_RELEASED, this::mouseReleased);
        window.addEventFilter(MouseEvent.MOUSE_CLICKED, this::mouseClicked);
        window.addEventFilter(MouseEvent.MOUSE_DRAGGED, e -> { if (staleGesture) e.consume(); });
        window.focusedProperty().addListener((o, was, now) -> {
            if (now) return;
            keysDown.clear();
            buttonDown = false;
            clickPending = false;
            pressedOn = keyedOn = null;
        });
    }

    /**
     * The window changed: a screen, a card, the offer, a popup or the founding page appeared or changed. What is down now, and the
     * click a release just made, began before it; a button a held press armed lets it go.
     */
    void raise() {
        up = true;
        staleGesture = buttonDown || clickPending;
        if (buttonDown) disarm(pressedOn);
        if (!keysDown.isEmpty()) disarm(keyedOn);
        pressedOn = keyedOn = null;       // nothing of the screen before is kept
    }

    /** The button this target is part of let go, where a press armed it: its release fires nothing. */
    private static void disarm(EventTarget target) {
        if (!(target instanceof Node n)) return;
        for (Node at = n; at != null; at = at.getParent())
            if (at instanceof ButtonBase b) { if (b.isArmed()) b.disarm(); return; }
    }

    /** Whether the fence is up: the window changed since the last fresh press. */
    boolean isUp() { return up; }

    /** How many presses it has held back. */
    int heldBack() { return heldBack; }

    private void keyPressed(KeyEvent e) {
        KeyCode code = e.getCode();
        if (code.isModifierKey()) return;
        boolean repeat = !keysDown.add(code);
        if (!repeat) keyedOn = e.getTarget();
        if (!up) return;
        if (repeat || keysDown.size() > 1 || buttonDown) hold(e);
        else up = false;        // a fresh press, everything else up: the fence falls, and the press acts
    }

    private void mousePressed(MouseEvent e) {
        buttonDown = true;
        clickPending = false;
        pressedOn = e.getTarget();
        staleGesture = false;
        if (!up) return;
        if (e.getClickCount() > 1 || !keysDown.isEmpty()) {
            staleGesture = true;
            hold(e);
        } else up = false;
    }

    private void mouseReleased(MouseEvent e) {
        buttonDown = e.isPrimaryButtonDown() || e.isSecondaryButtonDown() || e.isMiddleButtonDown();
        if (!buttonDown) pressedOn = null;
        clickPending = true;
        javafx.application.Platform.runLater(() -> clickPending = false);
    }

    private void mouseClicked(MouseEvent e) {
        boolean ofThisGesture = clickPending;
        clickPending = false;
        if (ofThisGesture) {
            if (staleGesture) hold(e);
            return;
        }
        // A click with no press heard before it (a harness's, or a press the window missed): judged as a press is.
        if (!up) return;
        if (e.getClickCount() > 1 || !keysDown.isEmpty()) hold(e);
        else up = false;
    }

    private void hold(javafx.event.Event e) {
        e.consume();
        heldBack++;
    }
}
