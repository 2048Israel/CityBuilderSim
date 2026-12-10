package ham.citybuildersim.ui;

import java.lang.reflect.Field;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Labeled;
import javafx.scene.text.Text;
import javafx.stage.Stage;

/**
 * A bench's wait for a page to arrive after a press: until nothing is left to happen on it, or the bench's old fixed wait, whichever
 * comes first.
 *
 * WHY (SSP1, 2026-12-10). The benches slept a fixed time after every press and every page they opened (FrameBench.ARRIVE_MS, 600 ms;
 * SteadyBench.ARRIVE_MS, 1,500 ms): on the quiet gate box about 2,200 s of the gate's 9,784 s of harness time was a bench asleep,
 * while most pages are done in two pulses. A page has arrived when ARRIVED_LOOKS looks in a row, LOOK_MS apart, find all of:
 * no animation playing (the toolkit's pulse receivers, which every Timeline and Transition is while it plays: a dial's arc, a count,
 * a fade, a toast's life), none of the interface's own worker threads running (the map's, its quotes' and drafts', the founding
 * screen's, the globe's, the rankings'), the map lacking nothing of its view (or its frame count unmoved), and the window's nodes, their
 * bounds and their words as they were. Anything still to come keeps the wait to the old length, so a page reads no sooner than it settled, and never later than it
 * read before.
 */
public final class Arrival {

    private Arrival() { }

    /** How far apart the looks are (ms): two or three of the toolkit's pulses. */
    static final int LOOK_MS = 40;

    /** The looks in a row that find the page still before it has arrived. */
    static final int ARRIVED_LOOKS = 2;

    /** The interface's worker threads, by the start of their names: one running is work the page has still to show. */
    static final String[] WORKERS = { "city-map", "land-quote", "land-drafts", "founding-", "globe-", "rankings-" };

    /**
     * Waits, at most mostMs, for the page on the stage to arrive (above). Returns the ms it waited. The caller's own settle (its layout
     * pulses) follows, as it followed the fixed wait.
     */
    public static long await(UserInterface ui, Stage stage, int mostMs) throws Exception {
        long t0 = System.nanoTime();
        long[] was = null;
        int still = 0;
        while (true) {
            long waited = (System.nanoTime() - t0) / 1_000_000;
            if (waited >= mostMs) return waited;
            Thread.sleep(Math.min(LOOK_MS, mostMs - waited));
            long[] now = FollowBench.fx(() -> new long[] { playing(), frames(ui), print(stage) });
            boolean quiet = now[0] == 0 && !working() && was != null && now[1] == was[1] && now[2] == was[2];
            still = quiet ? still + 1 : 0;
            was = now;
            if (still >= ARRIVED_LOOKS) return (System.nanoTime() - t0) / 1_000_000;
        }
    }

    /** The animations playing: the primary timer's pulse receivers (javafx.graphics' AbstractPrimaryTimer.receiversLength); -1 unread, so never quiet. */
    static long playing() {
        try {
            Object timer = com.sun.javafx.tk.Toolkit.getToolkit().getPrimaryTimer();
            if (RECEIVERS == null) {
                Field f = com.sun.scenario.animation.AbstractPrimaryTimer.class.getDeclaredField("receiversLength");
                f.setAccessible(true);
                RECEIVERS = f;
            }
            return RECEIVERS.getInt(timer);
        } catch (ReflectiveOperationException | RuntimeException e) {
            return -1;
        }
    }

    private static Field RECEIVERS;

    /** Whether one of the interface's workers is running a task (RUNNABLE; an idle one waits on its queue). */
    static boolean working() {
        for (Thread t : Thread.getAllStackTraces().keySet()) {
            if (t.getState() != Thread.State.RUNNABLE) continue;
            String n = t.getName();
            for (String w : WORKERS) if (n.startsWith(w)) return true;
        }
        return false;
    }

    /** The map's frames drawn while its view lacks something (MapView.viewSettled(), as MapWaitBench and ReplayMoveProbe wait on it); SETTLED once it lacks nothing, its boats and trains moving on; -1 with no map. */
    static long frames(UserInterface ui) {
        MapView v = ui == null ? null : ui.landScreen.mapView();
        return v == null ? -1 : v.viewSettled() ? SETTLED : v.framesDrawn();
    }

    /** frames()'s word for a map whose view lacks nothing. */
    private static final long SETTLED = -2;

    /** The window's nodes as they stand: each node, its place and size, whether it shows, and its words, folded into one number. */
    static long print(Stage stage) {
        Scene sc = stage == null ? null : stage.getScene();
        if (sc == null || sc.getRoot() == null) return 0;
        long[] h = { 1 };
        fold(sc.getRoot(), h);
        return h[0];
    }

    private static void fold(Node n, long[] h) {
        h[0] = h[0] * 31 + System.identityHashCode(n);
        h[0] = h[0] * 31 + Double.hashCode(n.getLayoutX());
        h[0] = h[0] * 31 + Double.hashCode(n.getLayoutY());
        h[0] = h[0] * 31 + n.getLayoutBounds().hashCode();
        h[0] = h[0] * 31 + (n.isVisible() ? 1 : 0);
        if (n instanceof Labeled l) h[0] = h[0] * 31 + String.valueOf(l.getText()).hashCode();
        else if (n instanceof Text t) h[0] = h[0] * 31 + String.valueOf(t.getText()).hashCode();
        if (n instanceof Parent p) for (Node k : p.getChildrenUnmodifiable()) fold(k, h);
    }
}
