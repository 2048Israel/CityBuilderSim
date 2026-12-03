package ham.citybuildersim.ui;

import java.io.ByteArrayOutputStream;
import java.io.OutputStream;
import java.io.PrintStream;
import java.lang.ref.WeakReference;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.atomic.AtomicInteger;
import java.util.concurrent.atomic.AtomicReference;
import javafx.scene.Node;
import javafx.scene.Scene;

/**
 * Harness boundary for retired windows and renderer faults; no graphics backend, cache flags or budgets change.
 *
 * <p>WHY. The earlier assertions could report all OK while Prism printed renderer-thread exceptions that never reached the
 * harness's FX calls. In particular, equal snapshots could be two failed pictures. Preserve the raw stderr diagnostics,
 * make renderer faults a finding, and prove that retired windows release their graphs before the next page is judged.
 */
public final class RendererBench implements AutoCloseable {
    private record Closed(String screen, WeakReference<FrameBench> bench,
            WeakReference<UserInterface> ui, WeakReference<Scene> scene, WeakReference<Node> root, int toastLives) { }
    private static final List<Closed> CLOSED = new ArrayList<>();
    private static int lastClosedToastLives;
    private static volatile boolean watching;
    private final PrintStream original, tapped;
    private final AtomicInteger faults = new AtomicInteger();
    private final AtomicReference<String> first = new AtomicReference<>();

    private RendererBench() {
        original = System.err;
        tapped = new PrintStream(new OutputStream() {
            private final ThreadLocal<ByteArrayOutputStream> lines = ThreadLocal.withInitial(ByteArrayOutputStream::new);
            private void observe(int value) {
                ByteArrayOutputStream line = lines.get();
                if (value != '\n') {
                    if (line.size() < 8192) line.write(value);
                    return;
                }
                String text = line.toString(StandardCharsets.UTF_8).trim();
                line.reset();
                boolean renderer = Thread.currentThread().getName().startsWith("QuantumRenderer");
                boolean header = text.startsWith("java.") || text.startsWith("Exception in thread");
                if (header && (text.contains("Exception") || text.contains("Error"))
                        && (renderer || text.contains("com.sun.prism."))) {
                    faults.incrementAndGet();
                    first.compareAndSet(null, Thread.currentThread().getName() + ": " + text);
                }
            }
            @Override public synchronized void write(int value) {
                original.write(value);
                observe(value);
            }
            @Override public synchronized void write(byte[] bytes, int offset, int length) {
                original.write(bytes, offset, length);
                for (int i = offset; i < offset + length; i++) observe(bytes[i] & 255);
            }
            @Override public void flush() { original.flush(); }
        }, true, StandardCharsets.UTF_8);
        System.setErr(tapped);
    }

    public static RendererBench watch() {
        if (watching) throw new IllegalStateException("renderer observation already active");
        synchronized (CLOSED) { CLOSED.clear(); }
        lastClosedToastLives = 0;
        watching = true;
        return new RendererBench();
    }

    static void closed(FrameBench bench, UserInterface ui, Scene scene) {
        if (!watching) return;
        synchronized (CLOSED) {
            if (CLOSED.stream().anyMatch(c -> c.bench().get() == bench)) return;
            CLOSED.add(new Closed(ui.currentScreen, new WeakReference<>(bench), new WeakReference<>(ui),
                    new WeakReference<>(scene), new WeakReference<>(scene == null ? null : scene.getRoot()), ui.toastLifeCount()));
        }
    }

    /** As KeptCheck's retired-fixture law: return caller frames, drain FX work, then collect twice. */
    public static boolean closedFixtures(PrintStream out) throws Exception {
        for (int i = 0; i < 3; i++) {
            Thread.sleep(40);
            FollowBench.fx(() -> null);
        }
        List<Closed> retired;
        synchronized (CLOSED) { retired = List.copyOf(CLOSED); CLOSED.clear(); }
        lastClosedToastLives = retired.isEmpty() ? 0 : retired.getLast().toastLives();
        System.gc();
        System.gc();
        out.println("  retired fixture windows " + retired.size());
        boolean released = !retired.isEmpty();
        for (Closed c : retired) {
            boolean bench = c.bench().get() != null, ui = c.ui().get() != null, scene = c.scene().get() != null, root = c.root().get() != null;
            out.println("  retired window " + c.screen() + ": bench alive " + bench + ", UI alive " + ui + ", Scene alive " + scene + ", drawing root alive " + root);
            out.println("    owned toast lifetimes at disposal " + c.toastLives());
            if (ui) out.println("    receipt pulse " + FollowBench.fx(() -> {
                UserInterface owner = c.ui().get();
                return owner == null ? "released" : owner.receiptPulse == null ? "none" : owner.receiptPulse.getStatus().name();
            }));
            released &= !bench && !ui && !scene && !root;
        }
        return released;
    }

    public static int lastClosedToastLives() { return lastClosedToastLives; }

    public int faults() { return faults.get(); }
    public void report(PrintStream out) { out.println("  Prism renderer faults " + faults() + "; first " + first.get()); }

    @Override public void close() throws Exception {
        FollowBench.fx(() -> null);
        tapped.flush();
        if (System.err != tapped) throw new IllegalStateException("renderer stderr observer was replaced");
        System.setErr(original);
        watching = false;
    }
}
