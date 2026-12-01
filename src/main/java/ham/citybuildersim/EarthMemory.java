package ham.citybuildersim;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * A memory of the Earth's that the threads reading it share: the last so many things made, by key, the least recently asked for let go past
 * them - and the ceiling that its lock, and each of the Earth's locks, is held at.
 *
 * WHY (MWT1, 2026-11-30). The month, the screen, the map's worker, the planet's picture and the land quotes' threads all ask these memories,
 * and some of them run at the least priority. A thread of least priority that holds a lock another waits for holds it up for as long as the
 * machine leaves it unrun: with the planet's picture made by threads of least priority the screen waited 110 s of 616 behind them
 * (EarthData's THREADS; docs/queue/MWT1-notes.md). So none of the Earth's locks is held under NORM_PRIORITY, whoever holds it, and none is
 * held over a read of the file: a look-up, or keeping what was made, is all this one is held for, and what is not kept is made outside it
 * (twice at worst, the same both times: all of it is the data's and the key's).
 */
final class EarthMemory<K, V> {

    private final LinkedHashMap<K, V> kept;

    /** A memory of the last `most` things asked for, its table sized for `first` of them. */
    EarthMemory(int first, int most) {
        kept = new LinkedHashMap<>(first, 0.75f, true) {
            @Override protected boolean removeEldestEntry(Map.Entry<K, V> eldest) {
                return size() > most;
            }
        };
    }

    /** What is kept under a key, null for nothing. */
    V get(K key) {
        int was = ceiling();
        try {
            synchronized (kept) { return kept.get(key); }
        } finally {
            backTo(was);
        }
    }

    /** Keeps a thing under a key, the least recently asked for let go past the most. */
    void put(K key, V value) {
        int was = ceiling();
        try {
            synchronized (kept) { kept.put(key, value); }
        } finally {
            backTo(was);
        }
    }

    /** Nothing kept, as at the game's start: a check's. */
    void forgetForTest() {
        synchronized (kept) { kept.clear(); }
    }

    /** Lifts this thread to NORM_PRIORITY if it is under it and returns what it was, for backTo(): while it reads the Earth's file, or holds one of the Earth's locks. */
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
