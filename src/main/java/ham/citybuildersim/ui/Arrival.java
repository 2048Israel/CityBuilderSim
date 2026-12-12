package ham.citybuildersim.ui;

import java.lang.reflect.Field;
import javafx.animation.Animation;
import javafx.animation.FadeTransition;
import javafx.animation.PauseTransition;
import javafx.animation.SequentialTransition;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.control.Labeled;
import javafx.scene.text.Text;
import javafx.stage.Stage;

/**
 * A bench's wait for a page to arrive after a press: until its work is back and nothing moves on it, or, once its work is back, the
 * bench's old fixed wait, whichever comes first; work not back by LIMIT_MS fails the bench, saying what is still out.
 *
 * WHY (SSP1, 2026-12-10). The benches slept a fixed time after every press and every page they opened (FrameBench.ARRIVE_MS, 600 ms;
 * SteadyBench.ARRIVE_MS, 1,500 ms): on the quiet gate box about 2,200 s of the gate's 9,784 s of harness time was a bench asleep,
 * while most pages are done in two pulses. A page's work is back when no job handed to the interface's workers is still to be done
 * (MapView.Worker.open(): the map's, its quotes' and drafts', the founding screen's, the rankings'), no planet's picture is being made
 * (GlobePicture.making()), and the map, if it is in sight, lacks nothing of its view (MapView.viewSettled()). The page has arrived
 * when, its work back, ARRIVED_LOOKS looks in a row, LOOK_MS apart, find no animation playing (the toolkit's pulse receivers: every
 * Timeline and Transition while it plays, less a toast's timer far from its fade: moving(), SCT1) and the window's nodes, their bounds and their words as they were. An animation that plays
 * on (a caret's blink) keeps the wait to the old length, as the fixed wait read it.
 * WHY the work is read, not the threads (REV-SSP1, 2026-12-10): the wait took a worker for idle unless its thread was RUNNABLE, so a
 * job waiting inside one (EarthData's read waits) counted as no work; and a map whose frame count stood still passed while its view
 * still lacked pictures. A page was read before its work came back, which the fixed wait could not see either; now it is waited
 * for, and a page whose work never comes back fails its bench, never hangs it.
 * WHY the work is read with the page, on the FX thread (REV-SSP1's re-check, 2026-12-10): read after it, a job that ended between
 * the two reads was gone from the count while its reply, and any further job the reply hands in, still waited on the FX thread, and
 * the old page was taken for arrived. A job now counts until its end has reached the FX thread (MapView.Worker.afterExecute()), and a
 * planet's picture until a look after it was made (GlobePicture.made(), counted in one locked step with its making's end, so no look
 * finds neither), so a look with no work out has every reply on its page.
 */
public final class Arrival {

    private Arrival() { }

    /** How far apart the looks are (ms): two or three of the toolkit's pulses. */
    static final int LOOK_MS = 40;

    /** The looks in a row that find the page still before it has arrived. */
    static final int ARRIVED_LOOKS = 2;

    /** The longest a page's work may take to come back after a press (ms) before the bench fails: over thirty times the longest any bench's work was out on the loaded laptop (904 ms, the map's view in BorrowScreenCheck; SSP1). */
    static final int LIMIT_MS = 30_000;

    /**
     * Waits for the page on the stage to arrive (above), at most mostMs once its work is back; returns the ms it waited. Throws when its
     * work is not back in LIMIT_MS. The caller's own settle (its layout pulses) follows, as it followed the fixed wait.
     */
    public static long await(UserInterface ui, Stage stage, int mostMs) throws Exception {
        return await(ui, stage, mostMs, LIMIT_MS);
    }

    /** ...with its own limit, for Arrival's check (FrameBench.workHeld()). */
    static long await(UserInterface ui, Stage stage, int mostMs, int limitMs) throws Exception {
        long t0 = System.nanoTime();
        long[] was = null;
        int still = 0;
        while (true) {
            long waited = (System.nanoTime() - t0) / 1_000_000;
            Thread.sleep(LOOK_MS);
            long[] now = FollowBench.fx(() -> new long[] { moving(mostMs), mapLacking(ui) ? 1 : 0, print(stage), MapView.Worker.open(),
                    ham.citybuildersim.GlobePicture.making() ? 1 : 0, ham.citybuildersim.GlobePicture.made() });
            String out = out(now[3], now[4] == 1 || was != null && now[5] != was[5], now[1] == 1);
            boolean quiet = out == null && now[0] == 0 && was != null && now[2] == was[2];
            still = quiet ? still + 1 : 0;
            was = now;
            if (still >= ARRIVED_LOOKS || out == null && waited >= mostMs) return (System.nanoTime() - t0) / 1_000_000;
            if (out != null && waited >= limitMs)
                throw new IllegalStateException("the page did not arrive in " + limitMs + " ms: " + out + " still out");
        }
    }

    /**
     * What of the page's work is not back, or null: the workers' jobs, a planet's picture (being made, or made since the last look:
     * its end comes after the replies it told were queued, so the next look, queued after this one, runs behind them), the map's view.
     */
    static String out(long jobs, boolean picture, boolean mapLacking) {
        String out = jobs > 0 ? jobs + " job" + (jobs == 1 ? "" : "s") + " of the interface's workers" : null;
        if (picture) out = (out == null ? "" : out + ", ") + "a planet's picture";
        if (mapLacking) out = (out == null ? "" : out + ", ") + "the map's view";
        return out;
    }

    /** Whether the map is in sight and its view lacks something (MapView.viewSettled(), as MapWaitBench and ReplayMoveProbe wait on it). On the FX thread. */
    static boolean mapLacking(UserInterface ui) {
        MapView v = ui == null || ui.landScreen == null ? null : ui.landScreen.madeMap();
        return v != null && v.onShow() && !v.viewSettled();
    }

    /**
     * The animations playing that can still move the page before the wait would have ended: playing() less the toasts still in their
     * hold with more than mostMs of it left (toastsHolding()); -1 unread, so never quiet.
     * WHY (SCT1, 2026-12-12): a toast's timer (UserInterface.toastLives(): a pause of TOAST_SECONDS, then its fade) is an animation for
     * the whole of its stay, and a played city raises a letter's toast in most months, so a page with a toast up never read quiet and
     * every wait ran to its mostMs as the fixed wait had: in AlertsCheck on the box 64 s of its 111 s were benches asleep with nothing
     * out, nothing changing and only a toast's pause playing. A toast with more than mostMs of its hold left stands as it is at least
     * until the old wait would have ended, so the page read now is the page the old wait read; one nearer its fade counts as before.
     */
    static long moving(int mostMs) {
        long playing = playing();
        return playing <= 0 ? playing : playing - toastsHolding(mostMs);
    }

    /**
     * The toasts' timers among the animations playing that are still in their hold with more than marginMs of it left (holding()),
     * the toast on the stack or not: one pushed off it by a newer toast, or cleared from it, keeps its timer to the end. Each pulse
     * receiver is read for the animation it plays for (its enclosing instance, javafx.graphics' Animation's receiver); 0 where that
     * cannot be read, so every wait runs as it did. On the FX thread.
     */
    static int toastsHolding(int marginMs) {
        try {
            Object timer = com.sun.javafx.tk.Toolkit.getToolkit().getPrimaryTimer();
            if (RECEIVER_LIST == null) {
                Field f = com.sun.scenario.animation.AbstractPrimaryTimer.class.getDeclaredField("receivers");
                f.setAccessible(true);
                RECEIVER_LIST = f;
            }
            Object[] receivers = (Object[]) RECEIVER_LIST.get(timer);
            int length = (int) playing(), n = 0;
            for (int i = 0; i < length && i < receivers.length; i++)
                if (owner(receivers[i]) instanceof SequentialTransition life && holding(life, marginMs)) n++;
            return n;
        } catch (ReflectiveOperationException | RuntimeException e) {
            return 0;
        }
    }

    /** Whether `life` is a toast's timer (UserInterface.toastLives(): a pause, then the fade of a toast that carries it) playing in its pause with more than marginMs of it left. */
    static boolean holding(SequentialTransition life, int marginMs) {
        return life.getStatus() == Animation.Status.RUNNING && life.getChildren().size() == 2
                && life.getChildren().get(0) instanceof PauseTransition hold && life.getChildren().get(1) instanceof FadeTransition fade
                && fade.getNode() != null && fade.getNode().hasProperties() && fade.getNode().getProperties().get(UserInterface.TOAST_LIFE) == life
                && life.getCurrentTime().toMillis() < hold.getDuration().toMillis() - marginMs;
    }

    /** The object a pulse receiver works for (its enclosing instance), or null. */
    private static Object owner(Object receiver) throws IllegalAccessException {
        Field f = receiver == null ? null : OWNERS.computeIfAbsent(receiver.getClass(), Arrival::enclosing);
        return f == null ? null : f.get(receiver);
    }

    private static Field enclosing(Class<?> c) {
        for (Field f : c.getDeclaredFields())
            if (f.getName().startsWith("this$")) {
                f.setAccessible(true);
                return f;
            }
        return null;
    }

    private static Field RECEIVER_LIST;
    /** Each receiver class's enclosing-instance field; read on the FX thread alone, as RECEIVERS is (moving() runs inside FollowBench.fx). */
    private static final java.util.Map<Class<?>, Field> OWNERS = new java.util.HashMap<>();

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
