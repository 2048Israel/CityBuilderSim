package ham.citybuildersim.ui;

import java.util.Objects;
import java.util.concurrent.Executor;
import java.util.function.Consumer;
import java.util.function.Supplier;

/**
 * One current map input's complete answer, handed from a worker to the screen (MWT2).
 *
 * WHY THIS EXISTS. A late hover must never replace a newer one, and a cold or failed read must never be retried every frame.
 * Only the screen touches the key and answer; the worker sees a volatile ticket, skips superseded jobs, and publishes through
 * the screen's queue. Forgetting interrupts nobody and waits for nothing. A different key, or forgetting, permits a retry.
 */
final class MapRead<T> {
    private final Executor away;
    private final Consumer<Runnable> back;
    private final Runnable ready;
    private Object key;
    private volatile Object ticket;
    /** Queued jobs keep a ticket alone; only the latest preparation and an active reader can retain copied land. */
    private record Request<T>(Object ticket, Object key, Supplier<T> read) { }
    private volatile Request<T> request;
    private T answer;
    private boolean pending;
    private java.util.Map<Object, T> pinned;

    MapRead(Executor away, Consumer<Runnable> back, Runnable ready) {
        this.away = away;
        this.back = back;
        this.ready = ready;
    }

    /** Prepare a copied input here, read it there, publish only for the ticket still current here. Null until complete. */
    T get(Object wanted, Supplier<Supplier<T>> prepare) {
        if (ticket != null && Objects.equals(key, wanted)) return answer;
        Object now = new Object();
        ticket = now;
        key = wanted;
        request = null;
        answer = pinned == null ? null : pinned.get(wanted);
        if (answer != null) {
            pending = false;
            return answer;
        }
        pending = true;
        request = new Request<>(now, wanted, prepare.get());
        away.execute(() -> {
            Request<T> work = request;
            if (work == null || work.ticket() != now || ticket != now) return;
            T result = null;
            try {
                result = work.read().get();
            } catch (RuntimeException | Error e) {
                System.out.println("The map's ground could not be read aside: " + e);
            }
            T got = result;
            Object readKey = work.key();
            back.accept(() -> {
                if (ticket != now) return;
                request = null;
                answer = got;
                if (pinned != null && got != null) pinned.put(readKey, got);
                pending = false;
                ready.run();
            });
        });
        return null;
    }

    void forget() {
        ticket = null;
        request = null;
        key = null;
        answer = null;
        pending = false;
        if (pinned != null) pinned.clear();
    }

    boolean pending() { return pending; }

    /** A replay's load keeps every complete answer it visits until the move ends, just as the picture caches do. */
    void pin(boolean on) {
        if (!on) pinned = null;
        else if (pinned == null) {
            pinned = new java.util.HashMap<>();
            if (answer != null) pinned.put(key, answer);
        }
    }
}
