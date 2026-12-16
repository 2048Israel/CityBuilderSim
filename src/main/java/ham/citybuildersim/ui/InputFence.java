package ham.citybuildersim.ui;

import java.lang.ref.WeakReference;
import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.WeakHashMap;
import java.util.function.Supplier;
import javafx.application.Platform;
import javafx.collections.ListChangeListener;
import javafx.event.Event;
import javafx.event.EventDispatcher;
import javafx.event.EventType;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Labeled;
import javafx.scene.control.TextInputControl;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.input.MouseButton;
import javafx.scene.input.MouseEvent;
import javafx.scene.text.Text;
import javafx.stage.PopupWindow;
import javafx.stage.Stage;
import javafx.stage.Window;

/**
 * The window's input fence: a key held down acts once, and the second click of a double-click acts only on what the first press
 * found, as it was then.
 *
 * WHY: TOUR2's review found the same fault five rounds over: a key held down, or a double-click, began on one screen and acted on
 * the next. Rounds three and four fenced it by what a key or a click means: the screens told the fence of each change, then the
 * fence read a list of them (the screen, the dialog, the tour, the frame's popups...). Each round found a change the list missed -
 * "+ 13 more", Build's two levels, the buy box's quote, Random spot's measuring, a popover, a letter's fold - and would go on
 * finding them. So the fence now keeps two rules that name no screen:
 * - Keys: Enter, Esc and Space (Space not while typing) act on their first press only. A press of a key already down, its own
 *   release not heard between, is its repeat, and is held back - whatever the first press opened or closed. The other keys keep
 *   their repeats (the arrows' rungs, typing), unless what a key means changed since the first press.
 * - Clicks: a press begins a gesture; a press while another button is down, or a second click by the scene's count, belongs to it.
 *   Such a press acts only on a node the gesture's first press landed in, still shown in its scene, drawn as it was then (its own
 *   style and words along the chain), with what a key or a click means unchanged; else it, its release, its click and its drags
 *   are held back. A node shown after the first press - a list opened, a fold that went, the map under it, a popup - never takes
 *   that gesture's press, nor its click: a click the scene sends off the nodes the press landed in is held back too.
 * What a key or a click means (UserInterface.inputMeaning()) remains for one thing: a second click on the same node drawn the same,
 * or a held arrow, after the window changed round it - the tour's Next is one button from card to card, and Right steps the cards
 * and then the clock's speed. Nothing else reads it.
 *
 * Before any popup: the fence is the window's event dispatcher, wrapped round the one JavaFX made, so it hears a key before the
 * window hands it to a popup (Window's dispatcher sends a key to the popups first, and a popup takes its Esc), and a press before
 * the window's filters. Every window the stage owns (a popover, a menu) is wrapped as it opens. It keeps no filter on any node.
 */
final class InputFence {

    /** The window's reading of what a key or a click means (UserInterface.inputMeaning()). */
    private Supplier<Object> meaningOf = () -> "";

    /** A key down: the reading at its first press, and whether its repeats are held back from here on. */
    private static final class Hold {
        final Object meaning;
        boolean dead;
        Hold(Object meaning) { this.meaning = meaning; }
    }

    /** The keys down (modifiers aside), each from its first press to its own release. */
    private final EnumMap<KeyCode, Hold> keysDown = new EnumMap<>(KeyCode.class);

    /** The last key press was held back: its typed character goes too. */
    private boolean typedHeld;

    /** The gesture: the window its first press was in, the nodes it landed in (the target up to the scene and window), how they were drawn, and the reading. */
    private Window gestureWindow;
    private List<Object> gestureChain = List.of();
    private List<String> gestureLook = List.of();
    private Object gestureMeaning;

    /** The buttons whose press was held back, until their release; those whose click is to be held back; and those let go whose click is still to come (in the turn of their release, as the scene sends it). */
    private final EnumSet<MouseButton> pressesHeld = EnumSet.noneOf(MouseButton.class), clicksHeld = EnumSet.noneOf(MouseButton.class),
            clicksDue = EnumSet.noneOf(MouseButton.class);

    /** Releases heard: a click still due lapses when the turn of the last release is over, as one that came by another road (a handler called by hand) never comes. */
    private int releases;

    /** How many presses the fence has held back since it was made: what a harness reads to see it worked. */
    private int heldBack;

    /** The windows wrapped. */
    private final Set<Window> guarded = Collections.newSetFromMap(new WeakHashMap<>());

    /** On this stage and every window it comes to own, before anything in them hears a key or the pointer. */
    void install(Window stage, Supplier<Object> meaning) {
        meaningOf = meaning;
        guard(stage);
        stage.focusedProperty().addListener((o, was, now) -> { if (!now) keysDown.clear(); });   // its keys' releases go elsewhere
        Window.getWindows().addListener(new Owned(this, stage));
    }

    /** The stage's popups wrapped as they open; held weakly, so a window gone does not keep its fence. */
    private static final class Owned implements ListChangeListener<Window> {
        private final WeakReference<InputFence> fence;
        private final WeakReference<Window> stage;
        Owned(InputFence fence, Window stage) { this.fence = new WeakReference<>(fence); this.stage = new WeakReference<>(stage); }
        @Override public void onChanged(Change<? extends Window> c) {
            InputFence f = fence.get();
            Window s = stage.get();
            if (f == null || s == null) { Window.getWindows().removeListener(this); return; }
            while (c.next()) for (Window w : c.getAddedSubList()) if (w != s && ownedBy(w, s)) f.guard(w);
        }
    }

    private static boolean ownedBy(Window w, Window stage) {
        for (Window at = w; at != null; at = at instanceof PopupWindow p ? p.getOwnerWindow() : at instanceof Stage st ? st.getOwner() : null)
            if (at == stage) return true;
        return false;
    }

    private void guard(Window w) {
        if (!guarded.add(w)) return;
        EventDispatcher inner = w.getEventDispatcher();
        // The money's epoch of each gesture is taken round all of it, what is held back too (Kept, THE GESTURE: REV-CUR1 delta 7).
        w.setEventDispatcher((event, tail) -> Kept.during(event, w, () -> {
            if (!holds(event, w)) return inner.dispatchEvent(event, tail);
            event.consume();
            return null;
        }));
    }

    /** How many presses it has held back. */
    int heldBack() { return heldBack; }

    /** Everything down and the gesture forgotten, as if the fence had seen none of it: the mutation a harness plays a pair under to show it red without the fence. */
    void forget() {
        keysDown.clear();
        gestureWindow = null;
        gestureChain = List.of();
        pressesHeld.clear();
        clicksHeld.clear();
        clicksDue.clear();
    }

    private boolean holds(Event e, Window w) {
        if (e instanceof KeyEvent k) return key(k);
        if (e instanceof MouseEvent m) return mouse(m, w);
        return false;
    }

    private boolean key(KeyEvent e) {
        EventType<KeyEvent> type = e.getEventType();
        if (type == KeyEvent.KEY_TYPED) {
            boolean held = typedHeld;
            typedHeld = false;
            return held;
        }
        KeyCode code = e.getCode();
        if (code.isModifierKey()) return false;
        if (type == KeyEvent.KEY_RELEASED) {
            keysDown.remove(code);
            return false;
        }
        Hold h = keysDown.get(code);
        if (h == null) {
            keysDown.put(code, new Hold(meaningOf.get()));
            typedHeld = false;
            return false;
        }
        boolean typing = e.getTarget() instanceof TextInputControl;
        boolean activates = code == KeyCode.ENTER || code == KeyCode.ESCAPE || code == KeyCode.SPACE && !typing;
        h.dead = h.dead || activates || !typing && !Objects.equals(h.meaning, meaningOf.get());
        typedHeld = h.dead;
        if (h.dead) heldBack++;
        return h.dead;
    }

    private boolean mouse(MouseEvent e, Window w) {
        EventType<? extends MouseEvent> type = e.getEventType();
        MouseButton button = e.getButton();
        if (type == MouseEvent.MOUSE_PRESSED) return pressed(e, w);
        if (type == MouseEvent.MOUSE_RELEASED) {
            if (pressesHeld.remove(button)) {
                clicksHeld.add(button);
                return true;
            }
            if (w == gestureWindow) {
                clicksDue.add(button);
                int at = ++releases;
                Platform.runLater(() -> { if (releases == at) clicksDue.clear(); });
            }
            return false;
        }
        if (type == MouseEvent.MOUSE_CLICKED) {
            if (clicksHeld.remove(button)) return true;
            return clicksDue.remove(button) && w == gestureWindow && !gestureChain.contains(e.getTarget());
        }
        if (type == MouseEvent.MOUSE_DRAGGED || type == MouseEvent.DRAG_DETECTED) return !pressesHeld.isEmpty();
        if (type == MouseEvent.MOUSE_MOVED) {           // no button down: whatever was held went unheard
            pressesHeld.clear();
            clicksHeld.clear();
            clicksDue.clear();
        }
        return false;
    }

    private boolean pressed(MouseEvent e, Window w) {
        MouseButton button = e.getButton();
        clicksHeld.remove(button);
        clicksDue.remove(button);
        boolean another = false;
        for (MouseButton b : MouseButton.values()) another |= b != button && down(e, b);
        boolean counted = e.getClickCount() > 1 && w == gestureWindow;
        if (gestureWindow == null || !(another || counted)) {
            pressesHeld.clear();
            clicksHeld.clear();
            clicksDue.clear();
            gestureWindow = w;
            gestureChain = chain(e.getTarget(), w);
            gestureLook = look(gestureChain);
            gestureMeaning = meaningOf.get();
            return false;       // a fresh press acts
        }
        boolean held = !gestureChain.contains(e.getTarget()) || !shown(gestureChain) || !gestureLook.equals(look(gestureChain))
                || !Objects.equals(gestureMeaning, meaningOf.get());
        if (held) {
            pressesHeld.add(button);
            heldBack++;
        }
        return held;
    }

    private static boolean down(MouseEvent e, MouseButton b) {
        return switch (b) {
            case PRIMARY -> e.isPrimaryButtonDown();
            case SECONDARY -> e.isSecondaryButtonDown();
            case MIDDLE -> e.isMiddleButtonDown();
            case BACK -> e.isBackButtonDown();
            case FORWARD -> e.isForwardButtonDown();
            default -> false;
        };
    }

    /** The target, the nodes it hangs from, its scene and window. */
    private static List<Object> chain(Object target, Window w) {
        List<Object> chain = new ArrayList<>();
        Scene scene = w.getScene();
        if (target instanceof Node n) {
            scene = n.getScene() != null ? n.getScene() : scene;
            for (Node at = n; at != null; at = at.getParent()) chain.add(at);
        }
        if (scene != null) chain.add(scene);
        chain.add(w);
        return chain;
    }

    /** Every node of the chain still in the scene it was in, and shown. */
    private static boolean shown(List<Object> chain) {
        Scene scene = null;
        for (Object o : chain) if (o instanceof Scene s) scene = s;
        for (Object o : chain) if (o instanceof Node n && (n.getScene() != scene || !n.isVisible())) return false;
        return true;
    }

    /** How the chain's nodes are drawn: each one's own style and words. */
    private static List<String> look(List<Object> chain) {
        List<String> look = new ArrayList<>();
        for (Object o : chain) {
            if (!(o instanceof Node n)) continue;
            String words = n instanceof Labeled l ? l.getText() : n instanceof Text t ? t.getText() : "";
            look.add(n.getStyle() + "|" + words);
        }
        return look;
    }
}
