package ham.citybuildersim;

import java.io.IOException;
import java.nio.channels.FileChannel;
import java.nio.channels.FileLock;
import java.nio.channels.OverlappingFileLockException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * The one game that may write a save folder: an operating-system lock on small files in the game's folder, taken by the
 * launcher before anything else opens a file there (CityBuilderSim.main, SVS1 REV #20) and held until the program ends, so a
 * second copy of the game started on the same folder says so and opens nothing for writing, its log included. No JavaFX.
 *
 * WHY (SVS1, 2026-12-16; DS-SAVE finding 2, REV-SAVE1-r3's three two-writer findings)
 *
 * Two copies of the game on one folder each had a writer of their own. SAVE1's slot locks let one write in at a time, but
 * not one game: each copy still played and saved from its own city, so a copy that had loaded a slot before the other saved
 * it wrote its older city over the newer one, twice, and the slot and its backup both held it (SaveSafetyCheck 2a on 0.9.345:
 * the other copy's month 6 lost to month 5 in both files). The recording's temporary files and rewinds, and the graphs one
 * window offered from another's backups, had only a JVM mutex between them. One owner a folder closes the class where it
 * starts.
 *
 * The lock files sit beside saves/, not in it, so a sync client that carries the saves never carries them. The operating
 * system lets go of the locks when the process ends, however it ends, so a crash leaves nothing to clear and the next start
 * claims the folder again. A folder that cannot be locked at all (a filesystem without locks, a folder the game cannot write)
 * is not refused: the game runs as it always has, and its saves fail there as they would have, with their own messages.
 *
 * TWO FILES (SVS1 REV #5, 2026-12-17). One lock file the game could not open (restored read-only from a backup, copied from a
 * read-only medium, owned by another account) made every copy's claim UNAVAILABLE, and two copies ran on writable saves. Each
 * claim now locks every file of LOCK_FILES it can open, in the one order: IN_USE at the first another program holds, CLAIMED
 * when it locked one or more, UNAVAILABLE only when it could open none. A copy that cannot open in-use.lock still meets the
 * other copy's lock on in-use-2.lock, and with the same order two claims never each hold the file the other wants.
 */
public final class SaveFolderClaim {

    /** The lock's first file, in the game's folder beside saves/: empty, and never read. */
    public static final String LOCK_FILE = "in-use.lock";

    /** The lock's second file beside the first, locked as well, so a copy that cannot open one still meets the other's lock here (SVS1 REV #5). */
    public static final String FALLBACK_LOCK_FILE = "in-use-2.lock";

    /** Every lock file, in the one order each copy takes them (SVS1 REV #5). */
    public static final List<String> LOCK_FILES = List.of(LOCK_FILE, FALLBACK_LOCK_FILE);

    /** What a claim found. */
    public enum Outcome {
        /** This program holds the folder: now, or since an earlier claim. */
        CLAIMED,
        /** Another program holds it: a copy of the game is already running on this folder. */
        IN_USE,
        /** The folder could not be locked at all; the game runs without the claim (see the class's last paragraph). */
        UNAVAILABLE
    }

    private record Held(FileChannel channel, FileLock lock) { }

    /** The folders this program holds, by their physical path, with the locks it took; kept until it ends, so nothing lets go early. */
    private static final Map<Path, List<Held>> HELD = new HashMap<>();

    /** What the launcher's claim found, for the window to take (SVS1 REV #20); null when no launcher claimed (a bench, a check). */
    private static volatile Outcome atLaunch;

    private SaveFolderClaim() { }

    /**
     * The launcher's claim (SVS1 REV #20): CityBuilderSim.main's first act, before the log or anything else opens a file of the
     * folder. Claims {@code directory} and keeps what it found, so the window takes this result rather than claiming again.
     */
    public static Outcome claimAtLaunch(Path directory) {
        Outcome found = claim(directory);
        atLaunch = found;
        return found;
    }

    /** What the launcher's claim found, or null when this program was not started by the launcher (SVS1 REV #20). */
    public static Outcome atLaunch() {
        return atLaunch;
    }

    /**
     * Claims {@code directory} (the game's folder, GameFiles.getDirectory()) for this program, for as long as it runs. A second
     * claim of a folder it already holds is CLAIMED again; a folder another program holds is IN_USE.
     */
    public static synchronized Outcome claim(Path directory) {
        Path folder;
        try {
            Files.createDirectories(directory);
            folder = SavePaths.canonical(directory);
        } catch (IOException | RuntimeException failure) {
            System.out.println("The save folder could not be claimed (" + failure + "); the game runs without the claim.");
            return Outcome.UNAVAILABLE;
        }
        if (HELD.containsKey(folder)) return Outcome.CLAIMED;
        // (SVS1 REV #5) Every lock file it can open, in the one order: IN_USE at the first held elsewhere, UNAVAILABLE only on none.
        List<Held> locked = new ArrayList<>();
        List<String> unopened = new ArrayList<>();
        for (String name : LOCK_FILES) {
            FileChannel channel = null;
            try {
                channel = FileChannel.open(folder.resolve(name), StandardOpenOption.CREATE, StandardOpenOption.WRITE);
                FileLock lock = channel.tryLock();
                if (lock == null) {
                    closeQuietly(channel);
                    letGo(locked);
                    return Outcome.IN_USE;
                }
                locked.add(new Held(channel, lock));
            } catch (OverlappingFileLockException ours) {
                // Only this program can overlap its own lock: the folder reached by another spelling of its path.
                closeQuietly(channel);
                letGo(locked);
                return Outcome.CLAIMED;
            } catch (IOException | RuntimeException failure) {
                closeQuietly(channel);
                unopened.add(name + " (" + failure + ")");
            }
        }
        if (locked.isEmpty()) {
            System.out.println("The save folder could not be claimed (" + String.join(", ", unopened) + "); the game runs without the claim.");
            return Outcome.UNAVAILABLE;
        }
        if (!unopened.isEmpty())
            System.out.println("The save folder is claimed, though " + String.join(", ", unopened) + " could not be locked.");
        HELD.put(folder, List.copyOf(locked));
        return Outcome.CLAIMED;
    }

    /** For checks: lets go of a folder this program claimed, so a check's scratch folder can be claimed again or deleted. */
    static synchronized void releaseForChecks(Path directory) {
        List<Held> held = HELD.remove(SavePaths.canonical(directory));
        if (held != null) letGo(held);
    }

    /** Lets go of locks this program took, the last first. */
    private static void letGo(List<Held> locks) {
        for (int i = locks.size() - 1; i >= 0; i--) {
            Held held = locks.get(i);
            try { held.lock().release(); } catch (IOException ignored) { /* closing the channel lets go too */ }
            closeQuietly(held.channel());
        }
    }

    private static void closeQuietly(FileChannel channel) {
        if (channel == null) return;
        try { channel.close(); } catch (IOException ignored) { /* nothing more to let go of */ }
    }
}
