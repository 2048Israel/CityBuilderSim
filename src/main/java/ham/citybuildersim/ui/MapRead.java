package ham.citybuildersim.ui;

import java.util.Objects;
import java.util.concurrent.Executor;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicReference;
import java.util.function.Consumer;
import java.util.function.Supplier;

/**
 * One current map input's complete answer, handed from a worker to the screen (MWT2).
 *
 * WHY THIS EXISTS. A late hover must never replace a newer one, and a cold or failed read must never be retried every frame.
 * Only the screen touches the key and answer; the worker takes the latest request and publishes through the screen's queue.
 * At most one job waits behind an active reader. Forgetting interrupts nobody and waits for nothing. A different key,
 * forgetting, or a caller explicitly retrying a failure permits another read.
 */
final class MapRead<T> {
    private final Executor away;
    private final Consumer<Runnable> back;
    private final Runnable ready;
    private Object key;
    private volatile Object ticket;
    /** Only the latest preparation and an active reader can retain copied land. */
    private record Request<T>(Object ticket, Object key, Supplier<T> read) { }
    private final AtomicReference<Request<T>> request = new AtomicReference<>();
    private final AtomicBoolean queued = new AtomicBoolean();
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
        request.set(null);
        answer = pinned == null ? null : pinned.get(wanted);
        if (answer != null) {
            pending = false;
            return answer;
        }
        pending = true;
        request.set(new Request<>(now, wanted, prepare.get()));
        if (queued.compareAndSet(false, true)) away.execute(this::read);
        return null;
    }

    private void read() {
        // Release the queue slot before claiming the latest input: a concurrent replacement either reaches this job or
        // schedules one successor. Releasing it afterwards could strand an input whose producer saw the occupied slot.
        queued.set(false);
        Request<T> work = request.getAndSet(null);
        if (work == null || ticket != work.ticket()) return;
        T result = null;
        try {
            result = work.read().get();
        } catch (RuntimeException | Error e) {
            System.out.println("The map's ground could not be read aside: " + e);
        }
        T got = result;
        back.accept(() -> {
            if (ticket != work.ticket()) return;
            answer = got;
            if (pinned != null && got != null) pinned.put(work.key(), got);
            pending = false;
            ready.run();
        });
    }

    void forget() {
        ticket = null;
        request.set(null);
        key = null;
        answer = null;
        pending = false;
        if (pinned != null) pinned.clear();
    }

    boolean pending() { return pending; }

    boolean failed() { return ticket != null && !pending && answer == null; }

    /** Let the next get try again without discarding a pending read, an answer or any pinned answers. */
    void retryFailed() {
        if (failed()) ticket = null;
    }

    /** A replay's load keeps every complete answer it visits until the move ends, just as the picture caches do. */
    void pin(boolean on) {
        if (!on) pinned = null;
        else if (pinned == null) {
            pinned = new java.util.HashMap<>();
            if (answer != null) pinned.put(key, answer);
        }
    }
}
