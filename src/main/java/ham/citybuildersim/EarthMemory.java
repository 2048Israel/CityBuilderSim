package ham.citybuildersim;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicLong;

/**
 * A memory of the Earth's that the threads reading it share: the last so many things made, by key, the least recently asked for let go past
 * them - and the ceiling that each of the Earth's locks is held at.
 *
 * WHY (MWT1, 2026-11-30). The month, the screen, the map's worker, the planet's picture and the land quotes' threads all ask these memories,
 * and some of them run at the least priority. A thread of least priority that holds a lock another waits for holds it up for as long as the
 * machine leaves it unrun: with the planet's picture made by threads of least priority the screen waited 110 s of 616 behind them
 * (EarthData's THREADS; docs/queue/MWT1-notes.md). So none of the Earth's locks is held under NORM_PRIORITY, whoever holds it, and none is
 * held over a read of the file. A memory is looked up with no lock at all - a land quote's rows look up tens of thousands of tiles, and stay at
 * the least priority while they do (WN5d) - and what is not kept is made outside it (twice at worst, the same both times: all of it is the
 * data's and the key's).
 */
final class EarthMemory<K, V> {

    /** A thing kept, and when it was last asked for, by the memory's count of askings. */
    private static final class Kept<V> {
        final V value;
        volatile long asked;

        Kept(V value, long asked) {
            this.value = value;
            this.asked = asked;
        }
    }

    private record Aged<K>(K key, long asked) { }

    private final int most;
    private final ConcurrentHashMap<K, Kept<V>> kept;
    private final AtomicLong askings = new AtomicLong();
    private final AtomicBoolean lettingGo = new AtomicBoolean();

    /** A memory of the last `most` things asked for, its table sized for `first` of them. */
    EarthMemory(int first, int most) {
        this.most = most;
        kept = new ConcurrentHashMap<>(first);
    }

    /** What is kept under a key, null for nothing: no lock. */
    V get(K key) {
        Kept<V> k = kept.get(key);
        if (k == null) return null;
        k.asked = askings.incrementAndGet();
        return k.value;
    }

    /** Keeps a thing under a key; past the most, the least recently asked for are let go, a sixteenth of the most at a time. */
    void put(K key, V value) {
        int was = ceiling();
        try {
            kept.put(key, new Kept<>(value, askings.incrementAndGet()));
            if (kept.size() > most && lettingGo.compareAndSet(false, true)) {
                try {
                    letGo();
                } finally {
                    lettingGo.set(false);
                }
            }
        } finally {
            backTo(was);
        }
    }

    private void letGo() {
        List<Aged<K>> all = new ArrayList<>(most + 16);
        kept.forEach((key, k) -> all.add(new Aged<>(key, k.asked)));
        if (all.size() <= most) return;
        all.sort((a, b) -> Long.compare(a.asked, b.asked));
        for (Aged<K> a : all.subList(0, all.size() - most + (most >> 4))) kept.remove(a.key);
    }

    /** Nothing kept, as at the game's start: a check's. */
    void forgetForTest() { kept.clear(); }

    /** Lifts this thread to NORM_PRIORITY if it is under it and returns what it was, for backTo(): while it holds one of the Earth's locks, or another waits for what it reads. */
    static int ceiling() {
        Thread t = Thread.currentThread();
        int was = t.getPriority();
        if (was < Thread.NORM_PRIORITY) t.setPriority(Thread.NORM_PRIORITY);
        return was;
    }

    /** This thread back at the priority ceiling() found it at. */
    static void backTo(int was) {
        if (was < Thread.NORM_PRIORITY) Thread.currentThread().setPriority(was);
    }
}
