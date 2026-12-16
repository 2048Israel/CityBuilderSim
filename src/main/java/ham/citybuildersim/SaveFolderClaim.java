package ham.citybuildersim;

import java.io.IOException;
import java.nio.channels.FileChannel;
import java.nio.channels.FileLock;
import java.nio.channels.OverlappingFileLockException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.util.HashMap;
import java.util.Map;

/**
 * The one game that may write a save folder: an operating-system lock on a small file in the game's folder, taken when the
 * window starts and held until the program ends, so a second copy of the game started on the same folder says so and opens
 * nothing for writing. No JavaFX.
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
 * The lock file sits beside saves/, not in it. The operating system lets go of the lock when the process ends, however it
 * ends, so a crash leaves nothing to clear and the next start claims the folder again. A folder that cannot be locked at all
 * (a filesystem without locks, a folder the game cannot write) is not refused: the game runs as it always has, and its saves
 * fail there as they would have, with their own messages.
 */
public final class SaveFolderClaim {

    /** The lock's file, in the game's folder beside saves/: empty, and never read. */
    public static final String LOCK_FILE = "in-use.lock";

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

    /** The folders this program holds, by their physical path; kept until it ends, so nothing lets go of a lock early. */
    private static final Map<Path, Held> HELD = new HashMap<>();

    private SaveFolderClaim() { }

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
        FileChannel channel = null;
        try {
            channel = FileChannel.open(folder.resolve(LOCK_FILE), StandardOpenOption.CREATE, StandardOpenOption.WRITE);
            FileLock lock = channel.tryLock();
            if (lock == null) {
                channel.close();
                return Outcome.IN_USE;
            }
            HELD.put(folder, new Held(channel, lock));
            return Outcome.CLAIMED;
        } catch (OverlappingFileLockException ours) {
            // Only this program can overlap its own lock: the folder reached by another spelling of its path.
            closeQuietly(channel);
            return Outcome.CLAIMED;
        } catch (IOException | RuntimeException failure) {
            closeQuietly(channel);
            System.out.println("The save folder could not be claimed (" + failure + "); the game runs without the claim.");
            return Outcome.UNAVAILABLE;
        }
    }

    /** For checks: lets go of a folder this program claimed, so a check's scratch folder can be claimed again or deleted. */
    static synchronized void releaseForChecks(Path directory) {
        Held held = HELD.remove(SavePaths.canonical(directory));
        if (held == null) return;
        try { held.lock().release(); } catch (IOException ignored) { /* closing the channel lets go too */ }
        closeQuietly(held.channel());
    }

    private static void closeQuietly(FileChannel channel) {
        if (channel == null) return;
        try { channel.close(); } catch (IOException ignored) { /* nothing more to let go of */ }
    }
}
