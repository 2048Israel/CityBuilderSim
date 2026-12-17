package ham.citybuildersim;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonNull;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.google.gson.JsonPrimitive;
import java.io.IOException;
import java.io.OutputStream;
import java.io.PrintStream;
import java.lang.reflect.Array;
import java.lang.reflect.Field;
import java.lang.reflect.Modifier;
import java.math.BigDecimal;
import java.math.BigInteger;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.atomic.AtomicLong;

/**
 * Verifies the slot system: ten saves plus an autosave, the version stamp, and
 * the labels the menu is drawn from.
 *
 * The thing this is really guarding is INDEPENDENCE. A save menu that shows ten
 * slots and quietly writes them all to the same file, or draws slot 3's label
 * from slot 7's city, is worse than a single save - it invites a player to
 * spread a hundred hours across ten slots that were never really there.
 *
 * AND THE AUTOSAVE HOLDS A WHOLE MONTH (0.7.52). Until 0.7.51 the twelfth
 * month's autosave was written near the top of Game.nextMonth(), after the
 * calendar had turned and before the month ran: the file said month N, its
 * history ended at N - 1, and a city loaded from it never ran N. Each of the
 * four autosaves - the twelfth month's, the one before a skip, the skip's end (UP6)
 * and the one on quit - is loaded here and played on: its month is its history's last, and
 * the history has no gap and no month twice.
 *
 * AND THE AUTOSAVE IS WRITTEN OFF THE CLOCK (UP1, 2026-10-22). The autosave
 * is filled on the FX thread and written on SaveWriter's, from a snapshot, and
 * section 7c holds each half of that on one grown city: 7c.1 that the two
 * snapshots taken of it share no object a month could change (and 7c.1b the
 * same of the states the city cannot reach by itself); 7c.2 that the month
 * which autosaves, on a history of MONTHLY_KEPT months, holds the clock at
 * most SaveWriter.CLOCK_MS - the one timing assertion in this file, through
 * Timing; 7c.3 that the files a snapshot writes behind three months are the
 * files the old way writes on this thread, field for field, and load at the
 * month asked; 7c.4 that two autosaves asked for back to back are each
 * written, one after the other, never at once, and the file is whole after
 * each; R16-Q1 that two autosaves and a Save As queued behind one another are
 * each written whole in the order asked and each told once, reopen with their
 * own exact figures, and, none being overtaken, share the one timeline, and
 * that the Save As, loaded once the city has moved on and saved as another
 * slot, owns a branch bounded at its month and keeps its complete native
 * origin after its own slot is saved over;
 * 7c.5 that a load, a
 * numbered save, a skip and Quit each wait for an autosave still held in the
 * writer; 7c.6 that a write which fails is reported on the calling thread,
 * leaves the earlier autosave whole, and is followed by one that writes; and
 * 7c.7 that the floor of real time (SaveWriter.FLOOR_SECONDS) holds the
 * autosaves to one in thirty seconds however fast the months come, on a clock
 * the check moves and on the real one. Section 7d (LB3) holds a file open while
 * a write swaps over it, as the Rankings board's read and an antivirus scan do on
 * Windows: the write waits for the handle (GameFiles.SWAP_RETRIES) and lands, one
 * held past every retry fails whole and says so, and the next lands.
 *
 * AND THE SKIP'S END, THE CLOSE AND THE PLAYER'S SAVE (UP6, 2026-11-06). Section 7e holds
 * what UP6 added, on a young city whose save clock stands still: 7e.1 that a skip inside
 * the floor ends with its own last month on disk, named for the skip, and the running
 * clock keeps its floor after it; 7e.2 that the window's close autosaves like Quit and
 * waits for the writer; 7e.3 that the player's Save returns with the writer held and its
 * files are whole when its result comes; 7e.3b that a second Save while the first is in
 * the writer waits for it, so both are written; 7e.3c that the writer touches no slot but
 * the one the player saved to, and refuses the autosave's slot and one past the last; and
 * 7e.4 that a history which could not be written is told beside the save's result - to the
     * player (the sync way too) and, for an autosave, in the inbox - with the .bak kept.
     * Section 7f (UP6b) causes a skip to throw inside a month before closing, delays an
     * autosave's report across a month, and writes newer history beside a failed save;
     * it also holds a numbered background result until the calling thread reports it.
 */
public class SaveSlotCheck {

    static int fails = 0;

    static void assertTrue(String label, boolean ok) {
        if (!ok) fails++;
        System.out.printf("%-58s %s%n", label, ok ? "OK" : "FAIL");
    }

    static void assertEquals(String label, Object actual, Object expected) {
        boolean ok = (actual == null) ? expected == null : actual.equals(expected);
        if (!ok) {
            fails++;
            System.out.printf("%-58s FAIL%n     got: %s%n     expected: %s%n",
                    label, actual, expected);
        } else {
            System.out.printf("%-58s OK%n", label);
        }
    }

    static BuildingsTemplate template(Game game, String name) {
        for (BuildingsTemplate t : game.getBuildingManager().getTemplates()) {
            if (t.getName().equals(name)) return t;
        }
        throw new IllegalStateException(name);
    }

    public static void main(String[] args) throws Exception {

        Path root = TempDirs.create("slotcheck");
        GameFiles files = new GameFiles(root.resolve("data"), root.resolve("no-legacy"));

        /* ==================== 1. eleven distinct files ==================== */
        System.out.println("--- eleven slots, eleven files ---");

        java.util.Set<String> paths = new java.util.HashSet<>();
        for (int slot = GameFiles.AUTOSAVE_SLOT; slot <= GameFiles.SLOT_COUNT; slot++) {
            paths.add(files.saveFile(slot).toString());
            paths.add(files.historyFile(slot).toString());
        }
        assertEquals("22 distinct paths, no two slots sharing", paths.size(), 22);

        assertTrue("the autosave is named for what it is",
                files.saveFile(GameFiles.AUTOSAVE_SLOT).getFileName()
                        .toString().equals("autosave.json"));

        // Zero padded, so the folder sorts the way a person reads it.
        assertTrue("slot 2 sorts before slot 10",
                files.saveFile(2).getFileName().toString()
                        .compareTo(files.saveFile(10).getFileName().toString()) < 0);

        assertTrue("slot 0 is valid", GameFiles.isValidSlot(0));
        assertTrue("slot 10 is valid", GameFiles.isValidSlot(10));
        assertTrue("slot 11 is not", !GameFiles.isValidSlot(11));
        assertTrue("slot -1 is not", !GameFiles.isValidSlot(-1));

        /* ==================== 2. empty means empty ==================== */
        System.out.println("\n--- before anything is saved ---");

        for (int slot = GameFiles.AUTOSAVE_SLOT; slot <= GameFiles.SLOT_COUNT; slot++) {
            if (!files.slotIsEmpty(slot)) {
                fails++;
                System.out.println("slot " + slot + " should be empty  FAIL");
            }
        }
        System.out.printf("%-58s %s%n", "all eleven read as empty", "OK");
        assertEquals("and an empty slot has no header", files.readHeader(3), null);

        /* ============ 3. three cities that do not touch ============ */
        System.out.println("\n--- three different cities in three slots ---");

        Game game = new Game(files);
        game.run();
        game.buildStack(template(game, "House"), 20, false);
        game.simulateMonths(30);

        assertTrue("saved to slot 1", game.saveGame(1, "early").ok);

        int monthAt1 = game.getMonth();
        long popAt1 = game.getPopulationManager().getPopulation();

        game.buildStack(template(game, "House"), 60, false);
        game.buildStack(template(game, "Convenience Store"), 2, false);
        game.simulateMonths(40);
        assertTrue("saved to slot 7", game.saveGame(7, "bigger").ok);

        int monthAt7 = game.getMonth();

        game.simulateMonths(20);
        assertTrue("saved to slot 10", game.saveGame(10, null).ok);

        assertTrue("slot 1 exists", !files.slotIsEmpty(1));
        assertTrue("slot 7 exists", !files.slotIsEmpty(7));
        assertTrue("slot 10 exists", !files.slotIsEmpty(10));
        assertTrue("slot 4 is still empty", files.slotIsEmpty(4));
        assertTrue("slot 2 is too, for now", files.slotIsEmpty(2));

        // The assertion that matters: writing slot 7 did not disturb slot 1.
        SaveHeader h1 = files.readHeader(1);
        SaveHeader h7 = files.readHeader(7);
        SaveHeader h10 = files.readHeader(10);

        assertEquals("slot 1 still holds the month it was saved at",
                h1.getMonth(), monthAt1);
        assertEquals("slot 7 holds its own", h7.getMonth(), monthAt7);
        assertTrue("and slot 10 is later still", h10.getMonth() > monthAt7);

        assertEquals("slot 1's population is its own", h1.getPopulation(), popAt1);

        /* ==================== 4. names ==================== */
        System.out.println("\n--- names ---");

        assertEquals("the name was kept", h1.getSlotName(), "early");
        assertTrue("...and reported as present", h1.hasName());
        assertTrue("an unnamed slot says so", !h10.hasName());

        // Saving again without a name keeps the one the slot had - overwriting a
        // save should not silently strip its label.
        //
        // Slot 2, not slot 1. Doing this to slot 1 is what the first draft did,
        // and it quietly re-saved the early city at the CURRENT month - so the
        // round-trip assertions further down were checking a slot this section
        // had already overwritten. The test was wrong, not the code, and it took
        // three failures that all looked like load bugs to see it.
        game.saveGame(2, "keep me");
        game.saveGame(2);
        assertEquals("re-saving keeps the existing name",
                files.readHeader(2).getSlotName(), "keep me");

        /* ==================== 5. the version stamp ==================== */
        System.out.println("\n--- the stamp ---");

        assertEquals("the build that wrote it", h1.getGameVersion(), GameVersion.VERSION);
        assertEquals("the save format", h1.getSaveFormat(), GameVersion.SAVE_FORMAT);
        assertTrue("and when", h1.getSavedAt() > 0);
        assertTrue("this build is not from the future", !h1.isFromNewerBuild());

        // The case the stamp exists for.
        assertTrue("a save from a newer build is recognised",
                GameVersion.isFromNewerBuild(GameVersion.SAVE_FORMAT + 1));
        assertTrue("an older one is not - those still load",
                !GameVersion.isFromNewerBuild(GameVersion.SAVE_FORMAT - 1));

        // And the loader must refuse it rather than half-read it.
        String tampered = Files.readString(files.saveFile(7))
                .replace("\"saveFormat\": " + GameVersion.SAVE_FORMAT,
                         "\"saveFormat\": " + (GameVersion.SAVE_FORMAT + 99));
        Files.writeString(files.saveFile(7), tampered);

        assertTrue("the header sees it", files.readHeader(7).isFromNewerBuild());

        Game refuses = new Game(files);
        refuses.loadGameSave(7);
        assertTrue("and the load path refuses it", refuses.getLoadFailure() != null);
        assertEquals("with nothing loaded", refuses.getMonth(), 1);

        /* ============ 6. each slot round-trips into its own city ============ */
        System.out.println("\n--- loading them back ---");

        Game fromSlot1 = new Game(files);
        fromSlot1.loadGameSave(1);
        assertEquals("slot 1 loads the early city", fromSlot1.getMonth(), monthAt1);
        assertEquals("...with its own population",
                fromSlot1.getPopulationManager().getPopulation(), popAt1);
        assertEquals("...and no failure", fromSlot1.getLoadFailure(), null);

        Game fromSlot10 = new Game(files);
        fromSlot10.loadGameSave(10);
        assertTrue("slot 10 loads a later city", fromSlot10.getMonth() > monthAt7);

        // Loading slot 1 must not have disturbed slot 10 on disk.
        assertTrue("loading one slot does not touch another",
                files.readHeader(10).getMonth() > monthAt7);

        /* ==================== 7. the autosave ==================== */
        System.out.println("\n--- the autosave ---");

        Path autoRoot = TempDirs.create("autocheck");
        GameFiles autoFiles = new GameFiles(autoRoot.resolve("data"),
                autoRoot.resolve("no-legacy"));

        Game auto = new Game(autoFiles);
        // The floor (UP1) has passed at every look, as 30 s of play would pass it: the city gets a
        // save clock that runs past it each time it is read, so the months that are due write (the
        // skip's periodic autosaves below, the twelfth month's in 7b), and each holds a whole month.
        long[] now = { System.nanoTime() };
        auto.useSaveClockForChecks(() -> now[0] += (long) (SaveWriter.FLOOR_SECONDS * 1e9) + 1);
        auto.run();
        auto.buildStack(template(auto, "House"), 10, false);

        assertTrue("nothing autosaved yet", autoFiles.slotIsEmpty(GameFiles.AUTOSAVE_SLOT));
        assertEquals("twelve months to go", auto.getMonthsUntilAutosave(),
                Game.AUTOSAVE_MONTHS);

        // Single steps, so nothing but the interval can trigger it.
        for (int i = 0; i < Game.AUTOSAVE_MONTHS - 1; i++) {
            auto.simulateMonths(1);
        }
        assertTrue("still nothing at month " + Game.AUTOSAVE_MONTHS,
                autoFiles.slotIsEmpty(GameFiles.AUTOSAVE_SLOT));
        assertEquals("one month to go", auto.getMonthsUntilAutosave(), 1);

        auto.simulateMonths(1);
        assertTrue("the twelfth month writes it",
                !autoFiles.slotIsEmpty(GameFiles.AUTOSAVE_SLOT));
        assertEquals("and the counter starts again",
                auto.getMonthsUntilAutosave(), Game.AUTOSAVE_MONTHS);

        SaveHeader autoHeader = autoFiles.readHeader(GameFiles.AUTOSAVE_SLOT);
        assertTrue("it says it is an autosave",
                autoHeader.hasName() && autoHeader.getSlotName().startsWith("Autosave"));
        assertTrue("...and holds the month it fired at",
                autoHeader.getMonth() >= Game.AUTOSAVE_MONTHS);

        // A skip is one click that can undo a century, so it saves first.
        int beforeSkip = autoFiles.readHeader(GameFiles.AUTOSAVE_SLOT).getMonth();
        auto.simulateMonths(30);
        auto.awaitSaves();      // UP6: the skip's end autosave is asked for, not waited for; the file is read once it has landed
        int afterSkip = autoFiles.readHeader(GameFiles.AUTOSAVE_SLOT).getMonth();
        assertTrue("a multi-month skip autosaves on the way in", afterSkip != beforeSkip);

        // And it never lands in a numbered slot.
        for (int slot = 1; slot <= GameFiles.SLOT_COUNT; slot++) {
            if (!autoFiles.slotIsEmpty(slot)) {
                fails++;
                System.out.println("autosave leaked into slot " + slot + "  FAIL");
            }
        }
        System.out.printf("%-58s %s%n", "the autosave never touches a numbered slot", "OK");

        /* ============ 7b. the autosave holds a whole month (0.7.52) ============ */
        System.out.println("\n--- the autosave holds a whole month, and plays on from it ---");

        // Single steps to the twelfth, so the interval is what writes it.
        while (auto.getMonthsUntilAutosave() > 1) auto.simulateMonths(1);
        auto.simulateMonths(1);
        wholeMonth("the twelfth month's", auto, autoFiles);
        // A skip writes it on the way in, before its first month, and (UP6) on the way out, where the city stands: the
        // end's replaces the one before it, which is then the autosave's .bak (GameFiles.swapIn copies the file it replaces).
        // No twelve-monthly autosave falls inside these five months: the twelfth month's, just above, started the counter
        // again, and a skip's own autosaves start it again at its first month.
        auto.simulateMonths(5);
        auto.awaitSaves();      // the end's is asked for, not waited for
        wholeMonth("the one at a skip's end", auto, autoFiles);
        GameFiles beforeFiles = GameFiles.scratch("saveslot-7b-before");
        try {
            Path autosaveFile = autoFiles.saveFile(GameFiles.AUTOSAVE_SLOT);
            Path[][] trio = {
                { autosaveFile, beforeFiles.saveFile(GameFiles.AUTOSAVE_SLOT) },
                { autoFiles.historyFile(GameFiles.AUTOSAVE_SLOT), beforeFiles.historyFile(GameFiles.AUTOSAVE_SLOT) },
                { autoFiles.mapFile(GameFiles.AUTOSAVE_SLOT), beforeFiles.mapFile(GameFiles.AUTOSAVE_SLOT) } };
            Files.createDirectories(beforeFiles.savesDirectory());
            for (Path[] pair : trio) {
                Path bak = pair[0].resolveSibling(pair[0].getFileName() + ".bak");
                if (Files.exists(bak)) Files.copy(bak, pair[1]);
            }
            assertEquals("fixture: the autosave's .bak is the one before the skip, named for it",
                    beforeFiles.readHeader(GameFiles.AUTOSAVE_SLOT) == null ? null
                            : beforeFiles.readHeader(GameFiles.AUTOSAVE_SLOT).getSlotName(),
                    "Autosave - before skipping 5 months");
            wholeMonth("the one before a skip (now the end's .bak)", auto, beforeFiles, auto.getMonth() - 5);
        } finally {
            cleanUp(beforeFiles.getDirectory().getParent());
        }
        // ...and quitting writes it where the city stands (toggleQuit() then exits).
        auto.saveForQuit();
        wholeMonth("the one on quit", auto, autoFiles);

        /* ============ 7c. the autosave off the clock (UP1, 2026-10-22) ============ */
        offTheClock();

        /* ============ 7d. a file held open while a write swaps over it (LB3) ============ */
        heldOpen();

        /* ============ 7e. the skip's end, the close and the player's Save (UP6, 2026-11-06) ============ */
        skipEndCloseAndSave();
        autosaveReviewFollowUps();
        targetResolutionFailures(game);

        /* ==================== 8. histories are per slot ==================== */
        System.out.println("\n--- and each city keeps its own past ---");

        assertTrue("slot 1 has a history", Files.exists(files.historyFile(1)));
        assertTrue("slot 10 has its own", Files.exists(files.historyFile(10)));
        assertTrue("...and they are different files",
                !files.historyFile(1).equals(files.historyFile(10)));
        assertTrue("...with different contents",
                !Files.readString(files.historyFile(1))
                        .equals(Files.readString(files.historyFile(10))));

        cleanUp(root);
        cleanUp(autoRoot);

        System.out.println(fails == 0 ? "\nAll checks passed." : "\n" + fails + " FAILED");
        System.exit(fails == 0 ? 0 : 1);
    }

    /* ===== 7c. THE AUTOSAVE OFF THE CLOCK (UP1, 2026-10-22) =====================
     *
     * The autosave is written on SaveWriter's thread from a snapshot, while the
     * next months run on the FX thread. This section holds that the snapshot is
     * one: nothing in it is an object the model, or the next snapshot, could
     * change (7c.1, 7c.1b). The rest holds the writer itself, on that one
     * city, its history padded to MONTHLY_KEPT months: what it costs the
     * clock (7c.2), that it writes the old way's files (7c.3), one at a time
     * and whole (7c.4), that a load, a numbered save, a skip and Quit wait for
     * it (7c.5), what a failed write does (7c.6) and the floor of real time
     * (7c.7). The subsections are numbered 7c.1, 7c.2... and each prints its
     * own heading.
     * ====================================================================== */

    /**
     * How many months 7c grows its city: long enough that the lists and books
     * a city reaches by itself hold something - the inbox is empty at month 124
     * of this fixture and has a notice by 183, the bonds' books have orders
     * from the first years - short enough to take seconds (about 3 s).
     * What a city does not reach by itself (a bank rescue, a site on
     * overtime) is 7c.1b's, on states built field by field.
     */
    static final int GROWN_MONTHS = 180;

    /** The refused try of the swap at which 7d lets go of the file it holds: the second of GameFiles.SWAP_RETRIES, well inside them; the swap's own count, no clock (SS2). */
    static final int RELEASE_ON_REFUSAL = 2;

    /**
     * 7d (LB3's gate review, 2026-10-31): a write's swap over a file another handle has open. On Windows the move is
     * refused while the handle is open - the Rankings board reading a slot, an antivirus scan - and the slot kept its
     * old history beside its new save. The fixture causes it: a reader holds the target open, and a plain move over it
     * is refused. Then a write whose handle is let go at the swap's refused try number RELEASE_ON_REFUSAL lands, having
     * waited. The release is made from GameFiles.onSwapRefused on the swap's own thread (SS2: it was a thread timed
     * against the wall clock, and slipped under load, RT1's gate); one whose handle outlasts every
     * retry fails, says so, and leaves the file whole; and the next write lands. Another filesystem lets a file be
     * replaced while it is open, and there is nothing to wait for: the section says so and asserts nothing.
     * The swap counter and the seam are the whole program's, so the counting runs with the shared save writer settled and
     * held, the seam answering only 7d's own thread (FB7, SS1: GR2 filed the counter as open to another writer's swap).
     */
    static void heldOpen() throws Exception {
        System.out.println("\n--- 7d. a file held open while a write swaps over it: the write waits for it ---");
        Path root = TempDirs.create("heldopen");
        GameFiles files = new GameFiles(root.resolve("data"), root.resolve("no-legacy"));
        Path target = files.historyFile(4);
        Path tmp = target.resolveSibling(target.getFileName() + ".tmp"), bak = target.resolveSibling(target.getFileName() + ".bak");
        Files.createDirectories(target.getParent());
        // (SVS1; GLB1-A found it red on main on Windows) Since SAVE1 a history file's swap first reads the generation it replaces
        // (SavedHistory.checkReplacement) and refuses bytes that are not a JSON object, before the first try: the plain words this
        // fixture wrote never reached the retries or the .bak. Each generation is now a JSON object, as a history file is one; with
        // no month axis and no city it is storage the check lets be replaced, so 7d proves the swap's waiting and its backup again.
        String old = "{\"generation\":\"old\"}", fresh = "{\"generation\":\"new\"}", newer = "{\"generation\":\"newer\"}",
                newest = "{\"generation\":\"newest\"}";
        Files.writeString(target, old);

        Path probe = target.resolveSibling("probe.json");
        Files.writeString(probe, "probe");
        boolean refused;
        try (java.io.Reader in = Files.newBufferedReader(target)) {
            try {
                Files.move(probe, target, java.nio.file.StandardCopyOption.REPLACE_EXISTING, java.nio.file.StandardCopyOption.ATOMIC_MOVE);
                refused = false;
            } catch (java.nio.file.FileSystemException e) {
                refused = true;
            }
        }
        if (!System.getProperty("os.name", "").startsWith("Windows")) {
            System.out.println("not Windows: a file " + (refused ? "is" : "is not") + " refused a move while it is open here; 7d asserts nothing");
            cleanUp(root);
            return;
        }
        assertTrue("fixture: on Windows a reader holding the file open makes a plain move over it fail", refused);
        Files.deleteIfExists(probe);

        // FB7 (SS1): swapsThatWaited() and the seam are the whole program's, so 7d counts in a program where nothing else
        // writes: the shared save writer settled and then held (a job handed to it meanwhile waits for 7d's end), and the
        // seam answering only this thread's swaps. The writer's count of writes says nothing slipped through.
        SaveWriter writer = SaveWriter.shared();
        writer.awaitIdle();
        writer.hold();
        try {
            int writesBefore = writer.writes();
            int waitedBefore = GameFiles.swapsThatWaited();
            Thread own = Thread.currentThread();

            java.io.Reader held = Files.newBufferedReader(target);
            int[] refusals = {0};
            GameFiles.onSwapRefused = tries -> {
                if (Thread.currentThread() != own) return;
                refusals[0] = tries;
                if (tries == RELEASE_ON_REFUSAL) {
                    try {
                        held.close();
                    } catch (java.io.IOException ignored) {
                        // The write's assertions below say what happened.
                    }
                }
            };
            GameFiles.Result waited;
            try {
                waited = files.write(target, out -> out.write(fresh));
            } finally {
                GameFiles.onSwapRefused = null;
            }
            assertTrue("a write over a file let go at its refused try " + RELEASE_ON_REFUSAL + " lands", waited.ok && Files.readString(target).equals(fresh));
            assertEquals("...having been refused exactly that many times first", refusals[0], RELEASE_ON_REFUSAL);
            assertTrue("...after waiting for it: its swap was refused and landed on a later try (GameFiles.swapsThatWaited)", GameFiles.swapsThatWaited() == waitedBefore + 1);
            assertTrue("...with the .tmp gone and the file before it in the .bak", !Files.exists(tmp) && Files.readString(bak).equals(old));

            GameFiles.Result refusedWrite;
            try (java.io.Reader stays = Files.newBufferedReader(target)) {
                refusedWrite = files.write(target, out -> out.write(newer));
            }
            assertTrue("a write over a file held past every retry fails, and says so (" + refusedWrite.error + ")", !refusedWrite.ok && refusedWrite.error != null);
            assertTrue("...leaving the file whole as it was, and no .tmp, and it is no swap that waited and landed",
                    Files.readString(target).equals(fresh) && !Files.exists(tmp) && GameFiles.swapsThatWaited() == waitedBefore + 1);
            assertTrue("fixture: the counts are 7d's own: the shared save writer, settled and held, wrote nothing while 7d counted ("
                    + (writer.writes() - writesBefore) + " writes)", writer.writes() == writesBefore);
        } finally {
            writer.release();
        }
        GameFiles.Result after = files.write(target, out -> out.write(newest));
        assertTrue("...and once it is let go the next write lands", after.ok && Files.readString(target).equals(newest));
        cleanUp(root);
    }

    /* ===== 7e. THE SKIP'S END, THE CLOSE AND THE PLAYER'S SAVE (UP6, 2026-11-06) =======
     *
     * What UP6 added to the autosave's writer, on a young city whose save clock stands
     * still (so no month is ever due by itself): a skip ends with its own last month
     * asked for and not waited for (7e.1), the window's close waits like Quit (7e.2),
     * the player's own Save is filled here and written on the writer's thread and a
     * second waits for the first (7e.3, 7e.3b), the writer touches only the slot it was
     * asked for (7e.3c), and a history that could not be written is told beside the
     * save's result, to the player and to the inbox (7e.4). Every hold of the writer is
     * let go in a finally, and a result is waited for 10 s: a failure is a FAIL line,
     * not a hang.
     * ====================================================================== */

    /** How long a Save's result is waited for before the check calls it lost. */
    static final long LANDS_WITHIN_SECONDS = 10;

    /** A Save's result, or null after a FAIL line when none came within LANDS_WITHIN_SECONDS. */
    static GameFiles.Result landed(String label, java.util.concurrent.CompletableFuture<GameFiles.Result> future) {
        try {
            return future.get(LANDS_WITHIN_SECONDS, java.util.concurrent.TimeUnit.SECONDS);
        } catch (java.util.concurrent.TimeoutException | java.util.concurrent.ExecutionException e) {
            assertTrue(label + ": its result landed within " + LANDS_WITHIN_SECONDS + " s (" + e.getClass().getSimpleName() + ")", false);
        } catch (InterruptedException e) {
            Thread.currentThread().interrupt();
            assertTrue(label + ": its result landed (interrupted)", false);
        }
        return null;
    }

    /** Runs {@code call} on a thread of its own and says whether it came back within five seconds: a Save that waits for a held writer never does. */
    static boolean returnsAtOnce(Runnable call) throws InterruptedException {
        Thread thread = new Thread(call, "7e-call");
        thread.setDaemon(true);
        thread.start();
        thread.join(5000);
        return !thread.isAlive();
    }

    /** A folder with a file in it where the write streams its .tmp: no write can open it (a read-only folder would not stop one on Windows), as 7c.6. */
    static void makeObstacle(Path tmp) throws IOException {
        Files.createDirectories(tmp);
        Files.writeString(tmp.resolve("in-the-way.txt"), "a folder with something in it cannot be replaced by a file");
    }

    /** Every regular file in a folder by name, with its bytes' SHA-256. */
    static Map<String, String> hashed(Path folder) throws Exception {
        Map<String, String> out = new java.util.TreeMap<>();
        try (var list = Files.list(folder)) {
            for (Path p : (Iterable<Path>) list::iterator) {
                if (!Files.isRegularFile(p)) continue;
                out.put(p.getFileName().toString(), java.util.HexFormat.of().formatHex(
                        java.security.MessageDigest.getInstance("SHA-256").digest(Files.readAllBytes(p))));
            }
        }
        return out;
    }

    /** True when {@code call} throws an IllegalArgumentException. */
    static boolean refuses(Runnable call) {
        try {
            call.run();
            return false;
        } catch (IllegalArgumentException e) {
            return true;
        }
    }

    /** The last month a history file's axis runs to, or -1 when it is not whole JSON. */
    static int lastMonthOf(Path historyFile) {
        JsonObject history = parsed(historyFile);
        if (history == null || !history.has("month") || history.getAsJsonArray("month").size() == 0) return -1;
        JsonArray months = history.getAsJsonArray("month");
        return months.get(months.size() - 1).getAsInt();
    }

    /** The result of {@code call} with the model's printing swallowed. */
    static GameFiles.Result quietlyResult(java.util.function.Supplier<GameFiles.Result> call) {
        GameFiles.Result[] out = new GameFiles.Result[1];
        quietly(() -> out[0] = call.get());
        return out[0];
    }

    /** A refused target must report without entering the queue; an unexpected worker failure uses its retained target. */
    static void targetFailureControls(Path target) throws Exception {
        SaveWriter writer = new SaveWriter();
        var refused = new java.util.concurrent.CompletableFuture<GameFiles.Result>();
        var refusedCalls = new java.util.concurrent.atomic.AtomicInteger();
        var bodies = new java.util.concurrent.atomic.AtomicInteger();
        quietly(() -> {
            writer.submit(new SaveWriter.Task() {
                @Override public Path target() { throw new IllegalStateException("target-sentinel"); }
                @Override public GameFiles.Result write() { bodies.incrementAndGet(); return GameFiles.Result.succeeded(target); }
            }, result -> { refusedCalls.incrementAndGet(); refused.complete(result); });
            writer.awaitIdle();
        });
        GameFiles.Result refusal = landed("target getter refusal", refused);
        assertTrue("a throwing target reports once immediately with no body, queue write or invented file",
                refusedCalls.get() == 1 && bodies.get() == 0 && writer.writes() == 0 && refusal != null
                        && !refusal.ok && refusal.unchanged && refusal.file == null && refusal.historyError == null
                        && refusal.message().contains("target-sentinel"));

        var failed = new java.util.concurrent.CompletableFuture<GameFiles.Result>();
        var targetCalls = new java.util.concurrent.atomic.AtomicInteger();
        var failedCalls = new java.util.concurrent.atomic.AtomicInteger();
        quietly(() -> {
            writer.submit(new SaveWriter.Task() {
                @Override public Path target() {
                    if (targetCalls.incrementAndGet() != 1) throw new IllegalStateException("target-was-read-again");
                    return target;
                }
                @Override public GameFiles.Result write() { bodies.incrementAndGet(); throw new IllegalStateException("body-sentinel"); }
            }, result -> { failedCalls.incrementAndGet(); failed.complete(result); });
            writer.awaitIdle();
        });
        GameFiles.Result failure = landed("worker body failure", failed);
        assertTrue("a failed worker reports once with the resolved target and original body error, without rereading its getter",
                failedCalls.get() == 1 && targetCalls.get() == 1 && failure != null && !failure.ok
                        && target.equals(failure.file) && "body-sentinel".equals(failure.error) && bodies.get() == 1);

        var next = new java.util.concurrent.CompletableFuture<GameFiles.Result>();
        var nextCalls = new java.util.concurrent.atomic.AtomicInteger();
        quietly(() -> {
            writer.submit(new SaveWriter.Task() {
                @Override public Path target() { return target; }
                @Override public GameFiles.Result write() { bodies.incrementAndGet(); return GameFiles.Result.succeeded(target); }
            }, result -> { nextCalls.incrementAndGet(); next.complete(result); });
            writer.awaitIdle();
        });
        GameFiles.Result sentinel = landed("next writer sentinel", next);
        assertTrue("the next accepted task runs and reports once after both failures, with one writer and no lost body",
                sentinel != null && sentinel.whole() && nextCalls.get() == 1 && bodies.get() == 2
                        && writer.writes() == 2 && writer.mostAtOnce() == 1);
    }

    static int pendingPlayerSaves(Game game) throws ReflectiveOperationException {
        Field field = Game.class.getDeclaredField("playerSavesInWriter");
        field.setAccessible(true);
        return ((java.util.concurrent.atomic.AtomicInteger) field.get(game)).get();
    }

    /** A real unresolved native alias exercises submit, the player's callback, draining/reporting and the next autosave-target Save. */
    static void targetResolutionFailures(Game source) throws Exception {
        System.out.println("\n--- a target that cannot be resolved still completes the player's Save ---");
        GameFiles files = GameFiles.scratch("saveslot-target-failure");
        Path alias = files.requestedSaveFile(GameFiles.SLOT_COUNT);
        try {
            targetFailureControls(files.getDirectory().resolve("task-sentinel.json"));
            source.awaitSaves();
            quietly(() -> source.getCityMap());
            var sourceBytes = ReplayCheck.hashes(source.getGameFiles().getDirectory());
            SaveWriter.Job snapshot = source.prepareSaveForChecks(0, "target failure seed");
            assertTrue("fixture: the actual city map is materialized before the exact three-member snapshot",
                    source.hasCityMap() && snapshot.map() != null);
            var gson = new com.google.gson.Gson();
            DataSave independent = gson.fromJson(gson.toJson(snapshot.data()), DataSave.class);
            independent.setHistoryOrigin(null);
            SaveWriter.Job seed = new SaveWriter.Job(files, 0, independent, snapshot.history(), snapshot.map());
            assertTrue("fixture: an independent exact current city/history/map seed needs no newly played month",
                    quietlyResult(seed::write).whole() && sourceBytes.equals(ReplayCheck.hashes(source.getGameFiles().getDirectory())));
            Game city = new Game(files);
            quietly(() -> city.loadGameSave(0));
            city.useSaveClockForChecks(() -> 0L);
            assertTrue("fixture: the native copy loads at the actual month and cash with every graph observation intact",
                    city.getLoadFailure() == null && city.getMonth() == source.getMonth()
                            && Double.compare(city.getCash(), source.getCash()) == 0
                            && queueHistory(snapshot.history()).equals(queueHistory(city.getHistorySave())));
            SaveFileCheck.rememberBranchSource(city, 0);
            JsonObject state = queueState(city), observations = queueHistory(city.getHistorySave());
            var originals = SaveFileCheck.immutableSaveArchives(files);
            byte[] seedCity = Files.readAllBytes(files.saveFile(0)), seedHistory = Files.readAllBytes(files.historyFile(0));
            byte[] seedMap = Files.readAllBytes(files.mapFile(0));
            Path real = files.getDirectory().resolve("alias-target"), held = files.getDirectory().resolve("alias-target-held");
            Files.createDirectories(real);
            byte[] marker = "unrelated target bytes must survive".getBytes(java.nio.charset.StandardCharsets.UTF_8);
            Files.write(real.resolve("sentinel.txt"), marker);
            boolean linked = nativeTargetAlias(alias, real);
            assertTrue("fixture: the native target really aliases an existing physical directory", linked);
            if (!linked) return;
            Files.move(real, held);
            boolean unresolved = false;
            try { SavePaths.canonical(alias); } catch (java.io.UncheckedIOException failure) { unresolved = true; }
            assertTrue("fixture: moving that target leaves an existing native alias whose canonical resolution fails",
                    unresolved && Files.exists(alias, java.nio.file.LinkOption.NOFOLLOW_LINKS));
            var before = ReplayCheck.hashes(files.getDirectory());
            int writes = SaveWriter.shared().writes();
            var failed = new java.util.concurrent.CompletableFuture<GameFiles.Result>();
            var callbacks = new java.util.concurrent.atomic.AtomicInteger();
            boolean returned = true;
            try { quietly(() -> city.saveInBackground(GameFiles.SLOT_COUNT, "unresolved native target", result -> {
                callbacks.incrementAndGet(); failed.complete(result);
            })); } catch (RuntimeException escaped) { returned = false; }
            GameFiles.Result result = returned ? landed("unresolved native target", failed) : null;
            boolean drained = true;
            try { city.awaitSaves(); } catch (RuntimeException escaped) { drained = false; }
            assertTrue("a real unresolved target returns one unchanged failed callback and clears the player's pending counter",
                    returned && drained && result != null && !result.ok && !result.whole() && result.unchanged
                            && result.historyError == null && alias.equals(result.file) && callbacks.get() == 1
                            && pendingPlayerSaves(city) == 0 && city.getLastSaveResult() == result
                            && SaveWriter.shared().writes() == writes);
            assertTrue("the refused background save and its report preserve every file, all figures and every graph observation",
                    before.equals(ReplayCheck.hashes(files.getDirectory())) && state.equals(queueState(city))
                            && observations.equals(queueHistory(city.getHistorySave())));
            GameFiles.Result sync = quietlyResult(() -> city.saveGame(GameFiles.SLOT_COUNT, "same unresolved target"));
            assertTrue("the synchronous Save also returns an unchanged refusal without a second throwing target read",
                    sync != null && !sync.ok && sync.unchanged && alias.equals(sync.file)
                            && sync.historyError == null && before.equals(ReplayCheck.hashes(files.getDirectory())));

            // A real read discovers the unrelated unavailable graphs before the next snapshot owns its inbox.
            // Keep that expected availability transition separate from the subsequent strict paired reopen.
            SavedTimeline.Loaded parentBeforeReload = city.liveSaveForChecks().writeSession().loaded;
            byte[] mapBeforeReload = city.getCityMap().writeSidecar(city.getMonth());
            JsonObject payloadBeforeReload = gson.toJsonTree(city.prepareSaveForChecks(0, "same physical autosave reload").data()).getAsJsonObject();
            JsonElement historyBeforeReload = gson.toJsonTree(city.getHistorySave());
            JsonArray noticesBeforeReload = payloadBeforeReload.getAsJsonArray("notices").deepCopy();
            Notice.SaveContext pairContext = Notice.SaveContext.of(files.saveFile(0), independent.getCityId());
            int optionalCount = 0;
            for (JsonElement item : noticesBeforeReload)
                if (java.util.Set.of("saved-backup-unavailable", "saved-optional-graphs-unavailable", "saved-map-unavailable")
                        .contains(item.getAsJsonObject().get("key").getAsString())) optionalCount++;
            assertTrue("fixture: availability upserts have room without culling any unrelated saved notice", optionalCount < 16);
            JsonArray expectedNotices = noticesBeforeReload.deepCopy();
            expectedAvailabilityUpsert(expectedNotices, new Notice("saved-history-unavailable", "History is not available",
                    List.of("Some saved graphs are not available."), city.getMonth(), pairContext));
            expectedAvailabilityUpsert(expectedNotices, new Notice("saved-backup-unavailable", "Backup is not available",
                    List.of("The backup could not be read and was left unchanged."), city.getMonth(), pairContext));
            quietly(() -> city.loadGameSave(0));
            byte[] mapAfterReload = city.getCityMap().writeSidecar(city.getMonth());
            DataSave reloaded = city.prepareSaveForChecks(0, "same physical autosave reload").data();
            JsonObject payloadAfterReload = gson.toJsonTree(reloaded).getAsJsonObject();
            JsonArray actualNotices = payloadAfterReload.getAsJsonArray("notices");
            if (!expectedNotices.equals(actualNotices)) noticeJsonDifferences(expectedNotices, actualNotices);
            assertTrue("the real autosave reload adds only the two exact availability upserts and preserves every unrelated notice",
                    expectedNotices.equals(actualNotices));
            JsonObject expectedReload = payloadBeforeReload.deepCopy();
            expectedReload.add("notices", expectedNotices);
            // Check Jobs reserve their own token and timestamp; the physical accepted context/hash stays exact below.
            payloadAfterReload.add("savedAt", expectedReload.get("savedAt"));
            payloadAfterReload.add("savePairToken", expectedReload.get("savePairToken"));
            SavedTimeline.Loaded parentAfterReload = reloaded.writeSession().loaded;
            boolean physicalReload = city.getLoadFailure() == null && parentBeforeReload != null
                    && parentBeforeReload.equals(parentAfterReload)
                    && parentAfterReload.cityHash().equals(GameFiles.fileHash(files.saveFile(0)))
                    && parentAfterReload.city().equals(SavedTimeline.context(city.liveSaveForChecks()));
            if (!expectedReload.equals(payloadAfterReload)) {
                var changed = new java.util.TreeSet<String>(expectedReload.keySet());
                changed.addAll(payloadAfterReload.keySet());
                changed.removeIf(key -> java.util.Objects.equals(expectedReload.get(key), payloadAfterReload.get(key)));
                System.out.println("     physical reload differing city fields: " + changed);
            }
            assertTrue("the dangling numbered alias permits a real autosave reload with every figure, full history, map and exact loaded parent intact",
                    physicalReload && expectedReload.equals(payloadAfterReload)
                            && historyBeforeReload.equals(gson.toJsonTree(city.getHistorySave()))
                            && Arrays.equals(seedMap, mapBeforeReload) && Arrays.equals(mapBeforeReload, mapAfterReload));
            assertTrue("the read-only reload keeps every source byte, archive, alias, callback and writer count unchanged",
                    before.equals(ReplayCheck.hashes(files.getDirectory()))
                            && sourceBytes.equals(ReplayCheck.hashes(source.getGameFiles().getDirectory()))
                            && originals.equals(SaveFileCheck.immutableSaveArchives(files))
                            && callbacks.get() == 1 && SaveWriter.shared().writes() == writes && pendingPlayerSaves(city) == 0
                            && Files.exists(alias, java.nio.file.LinkOption.NOFOLLOW_LINKS)
                            && Arrays.equals(marker, Files.readAllBytes(held.resolve("sentinel.txt"))));
            SaveFileCheck.rememberBranchSource(city, 0);

            int beforeValid = SaveWriter.shared().writes();
            quietly(() -> city.autosave("valid target after failure"));
            city.awaitSaves();
            GameFiles.Result good = city.getLastSaveResult();
            assertTrue("the next actual autosave publishes and reports once while the broken alias remains, proves its exact loaded child and reopens every figure",
                    good != null && good != sync && good.whole() && callbacks.get() == 1
                            && SaveWriter.shared().writes() == beforeValid + 1 && pendingPlayerSaves(city) == 0
                            && SaveFileCheck.writtenContinuationPair(city, GameFiles.AUTOSAVE_SLOT));
            Notice unavailable = city.getInbox().live("saved-optional-graphs-unavailable");
            assertTrue("unrelated head discovery stays explicitly unavailable beside the successfully committed exact target pair",
                    good != null && good.optionalIssues.stream().anyMatch(issue -> issue.purpose().equals("saved timeline heads")
                            || issue.purpose().equals("saved generation discovery"))
                            && unavailable != null && Notice.SaveContext.of(files.saveFile(0), independent.getCityId()).equals(unavailable.saveContext()));
            assertTrue("the next Save keeps the exact seed pair/map in its three backups, all observations, archives, alias and unrelated source bytes",
                    state.equals(queueState(city)) && observations.equals(queueHistory(city.getHistorySave()))
                            && Arrays.equals(seedCity, Files.readAllBytes(files.saveFile(0).resolveSibling(files.saveFile(0).getFileName() + ".bak")))
                            && Arrays.equals(seedHistory, Files.readAllBytes(files.historyFile(0).resolveSibling(files.historyFile(0).getFileName() + ".bak")))
                            && Arrays.equals(seedMap, Files.readAllBytes(files.mapFile(0).resolveSibling(files.mapFile(0).getFileName() + ".bak")))
                            && originals.equals(SaveFileCheck.immutableSaveArchives(files))
                            && sourceBytes.equals(ReplayCheck.hashes(source.getGameFiles().getDirectory()))
                            && Files.exists(alias, java.nio.file.LinkOption.NOFOLLOW_LINKS)
                            && Arrays.equals(marker, Files.readAllBytes(held.resolve("sentinel.txt"))));
        } finally {
            SaveWriter.shared().awaitIdle();
            Files.deleteIfExists(alias); // Delete the alias itself before walking the private scratch folder.
            cleanUp(files.getDirectory().getParent());
        }
    }

    /** Exact expected refresh/append; every unrelated JSON member and notice remains in its original order. */
    private static void expectedAvailabilityUpsert(JsonArray notices, Notice incoming) {
        JsonObject expected = new com.google.gson.Gson().toJsonTree(incoming).getAsJsonObject();
        for (int i = notices.size() - 1; i >= 0; i--) {
            JsonObject prior = notices.get(i).getAsJsonObject();
            if (prior.get("key").equals(expected.get("key")) && prior.get("resolved").getAsInt() <= 0
                    && java.util.Objects.equals(prior.get("saveContext"), expected.get("saveContext"))) {
                prior.add("title", expected.get("title")); prior.add("body", expected.get("body"));
                return;
            }
        }
        notices.add(expected);
    }

    private static void noticeJsonDifferences(JsonArray expected, JsonArray actual) {
        for (int i = 0; i < Math.max(expected.size(), actual.size()); i++) {
            JsonElement wanted = i < expected.size() ? expected.get(i) : JsonNull.INSTANCE;
            JsonElement found = i < actual.size() ? actual.get(i) : JsonNull.INSTANCE;
            if (!wanted.equals(found)) System.out.println("     availability notice[" + i + "]: expected=" + wanted + ", actual=" + found);
        }
    }

    static boolean nativeTargetAlias(Path alias, Path real) throws Exception {
        try { Files.createSymbolicLink(alias, real); return Files.isSameFile(alias, real); }
        catch (IOException | UnsupportedOperationException | SecurityException unavailable) {
            if (!System.getProperty("os.name", "").toLowerCase(java.util.Locale.ROOT).contains("win")) return false;
            Process junction = new ProcessBuilder("cmd.exe", "/d", "/c", "mklink", "/J", alias.toString(), real.toString())
                    .redirectErrorStream(true).start();
            long pid = junction.pid();
            String detail;
            try (var out = junction.getInputStream()) { detail = new String(out.readAllBytes(), java.nio.charset.StandardCharsets.UTF_8); }
            int exit = junction.waitFor();
            if (exit != 0) System.out.println("Native target junction process " + pid + " exited " + exit + ": " + detail.strip());
            return exit == 0 && Files.isSameFile(alias, real);
        }
    }

    static void skipEndCloseAndSave() throws Exception {
        System.out.println("\n--- 7e. the skip's end, the close and the player's Save (UP6) ---");

        GameFiles files = GameFiles.scratch("saveslot-7e");
        SaveWriter writer = SaveWriter.shared();
        try {
            Game city = new Game(files);
            city.useSaveClockForChecks(() -> 0L);      // still: no month is due by itself, so every write below is one asked for
            quietly(() -> {
                city.run();
                city.buildStack(template(city, "House"), 10, false);
            });

            /* ---- 7e.1 a skip inside the floor ends with its own last month on disk ---- */
            System.out.println("--- 7e.1 a skip inside the floor ends with its own last month on disk ---");
            quietly(() -> city.autosave("7e first"));
            city.awaitSaves();
            quietly(() -> city.simulateMonths(3));
            city.awaitSaves();
            assertEquals("the autosave is the skip's end, named for it", autosaveName(files), "Autosave - after skipping 3 months");
            wholeOnDisk("the skip's end", city, files);
            assertEquals("...and its counter is back at " + Game.AUTOSAVE_MONTHS, city.getMonthsUntilAutosave(), Game.AUTOSAVE_MONTHS);
            int writesBefore = writer.writes();
            for (int i = 0; i < Game.AUTOSAVE_MONTHS; i++) step(city);
            city.awaitSaves();
            assertEquals("...and " + Game.AUTOSAVE_MONTHS + " single months with the clock still write nothing: the running clock keeps its floor",
                    writer.writes() - writesBefore, 0);

            /* ---- 7e.2 a short skip and then the close leave the skip's last month on disk, and the close waits ---- */
            System.out.println("--- 7e.2 the close autosaves like Quit, and waits for it ---");
            quietly(() -> city.simulateMonths(2));
            quietly(city::saveForClose);
            assertEquals("a skip and at once the close: the autosave is the close's", autosaveName(files), "Autosave - on close");
            wholeOnDisk("the close", city, files);
            step(city);
            city.awaitSaves();
            int diskMonth = files.readHeader(GameFiles.AUTOSAVE_SLOT).getMonth();
            assertTrue("fixture: the autosave on disk (month " + diskMonth + ") is earlier than the city (month " + city.getMonth() + ")", diskMonth < city.getMonth());
            AtomicLong releasedAt = new AtomicLong();
            long returnedAt;
            writer.hold();
            try {
                quietly(() -> city.autosave("7e before close"));
                assertEquals("fixture: the held autosave is not on disk yet", files.readHeader(GameFiles.AUTOSAVE_SLOT).getMonth(), diskMonth);
                Thread letGo = releaseLater(300, releasedAt);
                quietly(city::saveForClose);
                returnedAt = System.nanoTime();
                letGo.join();
            } finally {
                writer.release();
            }
            assertTrue("held, the close returns after the writer was released", releasedAt.get() != 0 && returnedAt >= releasedAt.get());
            assertEquals("...with its autosave on disk, named for the close", autosaveName(files), "Autosave - on close");
            assertEquals("...at the city's month", files.readHeader(GameFiles.AUTOSAVE_SLOT).getMonth(), city.getMonth());

            /* ---- 7e.3 the player's Save returns at once and its files are whole when the line clears ---- */
            System.out.println("--- 7e.3 the player's Save returns at once, and its files are whole when its line clears ---");
            step(city);
            city.awaitSaves();
            assertTrue("fixture: slot 4 is empty", files.slotIsEmpty(4));
            java.util.concurrent.CompletableFuture<GameFiles.Result> asked = new java.util.concurrent.CompletableFuture<>();
            writer.hold();
            try {
                boolean returned = returnsAtOnce(() -> quietly(() -> city.saveInBackground(4, "7e", asked::complete)));
                assertTrue("with the writer held, the Save returns", returned);
                assertTrue("...slot 4 is still empty and its result has not come", files.slotIsEmpty(4) && !asked.isDone());
            } finally {
                writer.release();
            }
            GameFiles.Result result = landed("7e.3", asked);
            assertTrue("released, it lands ok and whole", result != null && result.ok && result.whole() && result.historyError == null);
            city.awaitSaves();
            SaveHeader header = files.readHeader(4);
            assertTrue("...slot 4 is named 7e, at the city's month " + city.getMonth(),
                    header != null && "7e".equals(header.getSlotName()) && header.getMonth() == city.getMonth());
            JsonObject history = parsed(files.historyFile(4));
            assertTrue("...with its history of all the city's " + city.getHistorySave().months() + " months",
                    history != null && history.has("month") && history.getAsJsonArray("month").size() == city.getHistorySave().months());
            assertTrue("...and the last save result is that one, for slot 4",
                    result != null && city.getLastSaveResult() == result && result.file.equals(files.saveFile(4)));

            /* ---- 7e.3b a second Save while the first is in the writer waits for it ---- */
            System.out.println("--- 7e.3b a second Save while the first is in the writer waits for it ---");
            java.util.concurrent.CompletableFuture<GameFiles.Result> first = new java.util.concurrent.CompletableFuture<>();
            java.util.concurrent.CompletableFuture<GameFiles.Result> second = new java.util.concurrent.CompletableFuture<>();
            releasedAt.set(0);
            writesBefore = writer.writes();
            writer.hold();
            try {
                assertTrue("with the writer held, the first of two Saves returns",
                        returnsAtOnce(() -> quietly(() -> city.saveInBackground(4, "7e first of two", first::complete))));
                Thread letGo = releaseLater(300, releasedAt);
                quietly(() -> city.saveInBackground(4, "7e second of two", second::complete));
                returnedAt = System.nanoTime();
                letGo.join();
            } finally {
                writer.release();
            }
            assertTrue("the second returns after the writer was released: it waited for the first", releasedAt.get() != 0 && returnedAt >= releasedAt.get());
            GameFiles.Result firstResult = first.isDone() ? landed("7e.3b first", first) : null;
            assertTrue("...and the first was written by then, not replaced unwritten", firstResult != null && firstResult.ok);
            GameFiles.Result secondResult = landed("7e.3b second", second);
            assertTrue("...the second lands ok", secondResult != null && secondResult.ok);
            city.awaitSaves();
            assertEquals("...slot 4 is named for the second", files.readHeader(4).getSlotName(), "7e second of two");
            assertEquals("...and the writer wrote both", writer.writes() - writesBefore, 2);

            /* ---- 7e.3c the writer touches only the slot the player saved to ---- */
            System.out.println("--- 7e.3c the writer touches only the slot the player saved to ---");
            city.awaitSaves();
            Map<String, String> before = hashed(files.savesDirectory());
            java.util.concurrent.CompletableFuture<GameFiles.Result> five = new java.util.concurrent.CompletableFuture<>();
            quietly(() -> city.saveInBackground(5, "7e slot five", five::complete));
            GameFiles.Result fiveResult = landed("7e.3c", five);
            city.awaitSaves();
            Map<String, String> after = hashed(files.savesDirectory());
            String stem = files.saveFile(5).getFileName().toString().replace(".json", "");
            List<String> changed = new ArrayList<>(), added = new ArrayList<>();
            for (Map.Entry<String, String> e : before.entrySet()) {
                if (!e.getKey().startsWith(stem) && !e.getValue().equals(after.get(e.getKey()))) changed.add(e.getKey());
            }
            for (String name : after.keySet()) {
                if (!before.containsKey(name) && !name.startsWith(stem)) added.add(name);
            }
            assertTrue("a Save to slot 5 lands, with its save and its history beside it",
                    fiveResult != null && fiveResult.ok && Files.exists(files.saveFile(5)) && Files.exists(files.historyFile(5)));
            assertTrue("...and no other file in the saves folder changed (" + changed + ")", !before.isEmpty() && changed.isEmpty());
            assertTrue("...and no file but slot 5's is new (" + added + ")", added.isEmpty());
            assertTrue("a player's Save to the autosave's slot is refused",
                    refuses(() -> city.saveInBackground(GameFiles.AUTOSAVE_SLOT, "7e no", r -> { })));
            assertTrue("...and so is one past the last slot",
                    refuses(() -> city.saveInBackground(GameFiles.SLOT_COUNT + 1, "7e no", r -> { })));

            /* ---- 7e.4 a history that could not be written is told beside the save's result ---- */
            System.out.println("--- 7e.4 a history that could not be written is told beside the save's result ---");
            assertTrue("slot 6 is saved whole first", quietlyResult(() -> city.saveGame(6, "7e before")).whole());
            int monthBefore = city.getMonth();
            step(city);
            byte[] oldHistory6 = Files.readAllBytes(files.historyFile(6));
            try (HistoryInstallFailure failure = new HistoryInstallFailure(files, 6)) {
                java.util.concurrent.CompletableFuture<GameFiles.Result> six = new java.util.concurrent.CompletableFuture<>();
                failure.queued(city, () -> quietly(() -> city.saveInBackground(6, "7e history fails", six::complete)));
                assertTrue("fixture: the actual final history install encountered a nonempty directory", failure.attempts() == 1);
                GameFiles.Result sixResult = landed("7e.4", six);
                city.awaitSaves();
                assertTrue("the Save's result is ok and not whole, and carries why the history failed",
                        sixResult != null && sixResult.ok && !sixResult.whole() && sixResult.historyError != null);
                String why = sixResult == null ? "?" : sixResult.historyError;
                assertTrue("...the player's headline says it: " + (sixResult == null ? "?" : sixResult.outcome()),
                        sixResult != null && sixResult.outcome().startsWith("Saved, but its history could not be written: ") && sixResult.outcome().endsWith(why));
                assertTrue("...and the log line says it",
                        sixResult != null && sixResult.message().contains("but its history could not be written: " + why));
                SaveHeader six6 = files.readHeader(6);
                assertTrue("the slot holds the new save, named, at the city's month " + city.getMonth(),
                        six6 != null && "7e history fails".equals(six6.getSlotName()) && six6.getMonth() == city.getMonth());
                assertEquals("...beside the old history, whose last month is the earlier one's", lastMonthOf(files.historyFile(6)), monthBefore);
                assertTrue("...and every old history byte survived the actual install failure", java.util.Arrays.equals(oldHistory6, Files.readAllBytes(files.historyFile(6))));
                JsonObject bak = parsed(files.saveFile(6).resolveSibling(files.saveFile(6).getFileName() + ".bak"));
                assertTrue("...and the save from before is kept beside it as the .bak",
                        bak != null && bak.has("slotName") && "7e before".equals(bak.get("slotName").getAsString()));
                GameFiles.Result sync = failure.sync(city, "7e sync");
                assertTrue("the synchronous native writer says it too: ok, not whole, and why", sync.ok && !sync.whole() && sync.historyError != null
                        && failure.attempts() == 2 && java.util.Arrays.equals(oldHistory6, Files.readAllBytes(files.historyFile(6))));
                SaveHeader syncHeader = files.readHeader(6);
                GameFiles.Result reportedSync = city.getLastSaveResult();
                assertTrue("R18-6 the public synchronous Save reports this exact partial result beside its current named city",
                        sync == reportedSync && syncHeader != null && "7e sync".equals(syncHeader.getSlotName())
                                && syncHeader.getMonth() == city.getMonth() && reportedSync.historyError != null
                                && reportedSync.outcome().endsWith(reportedSync.historyError)
                                && reportedSync.message().contains("but its history could not be written: " + reportedSync.historyError));
            }

            Path autosaveFile = files.saveFile(GameFiles.AUTOSAVE_SLOT);
            Path autosaveHistory = files.historyFile(GameFiles.AUTOSAVE_SLOT);
            Path autoSaveTmp = autosaveFile.resolveSibling(autosaveFile.getFileName() + ".tmp");
            city.awaitSaves();
            try {
                try (HistoryInstallFailure failure = new HistoryInstallFailure(files, GameFiles.AUTOSAVE_SLOT)) {
                    failure.queued(city, () -> quietly(() -> city.autosave("7e history fails")));
                    assertTrue("fixture: the autosave's actual final history install encountered a nonempty directory", failure.attempts() == 1);
                }
                GameFiles.Result told = city.getLastSaveResult();
                assertTrue("an autosave whose history failed is ok and not whole", told != null && told.ok && !told.whole() && told.historyError != null);
                Notice notice = city.getInbox().live("autosave");
                assertTrue("...the inbox holds a notice titled \"The autosave's history could not be written\"",
                        notice != null && "The autosave's history could not be written".equals(notice.getTitle()));
                assertTrue("...whose body gives the reason",
                        notice != null && told != null && String.join(" ", notice.getBody()).contains(told.historyError));

                makeObstacle(autoSaveTmp);
                quietly(() -> city.autosave("7e save fails"));
                city.awaitSaves();
                told = city.getLastSaveResult();
                notice = city.getInbox().live("autosave");
                assertTrue("an autosave that could not be written is not ok", told != null && !told.ok);
                assertTrue("...and the same standing notice is now titled \"The autosave could not be written\"",
                        notice != null && "The autosave could not be written".equals(notice.getTitle()));
                cleanUp(autoSaveTmp);

                quietly(() -> city.autosave("7e lands whole"));
                city.awaitSaves();
                assertTrue("with the obstacles gone, an autosave lands whole", city.getLastSaveResult() != null && city.getLastSaveResult().whole());
                assertTrue("...and settles the notice: none is standing", city.getInbox().live("autosave") == null);
            } finally {
                cleanUp(autoSaveTmp);
            }
        } finally {
            writer.release();
            cleanUp(files.getDirectory().getParent());
        }
    }

    /** UP6b: cause a broken skip, a late report and a failed save beside newer history, on scratch files. */
    static void autosaveReviewFollowUps() throws Exception {
        System.out.println("\n--- 7f. autosave review follow-ups (UP6b) ---");
        GameFiles files = GameFiles.scratch("saveslot-7f");
        SaveWriter writer = SaveWriter.shared();
        try {
            Game city = new Game(files);
            city.useSaveClockForChecks(() -> 0L);
            quietly(city::run);
            step(city);

            System.out.println("--- 7f.1 a skip throws inside its second month, then the window closes ---");
            int before = city.getMonth();
            city.settleProbeForTest = after -> {
                if (!after && city.getMonth() == before + 2) {
                    throw new IllegalStateException("7f injected failure before the month's settlement");
                }
            };
            int[] completed = { -1 };
            quietly(() -> completed[0] = city.simulateMonths(3));
            city.settleProbeForTest = null;
            assertTrue("fixture: one month completed and the next stopped before its history was recorded",
                    completed[0] == 1 && city.getMonth() == before + 2
                    && lastMonthOfHistory(city) == before + 1);
            String failure = city.takeSkipFailure();
            assertTrue("fixture: the skip reported its injected failure", failure != null);
            String pausedWords = "Autosaves are off until this city is loaded again.";
            assertTrue("the failure page says autosaves stay off until the city is loaded again",
                    failure != null && failure.contains(pausedWords));
            Notice paused = city.getInbox().live("autosave-paused");
            assertTrue("the inbox keeps the same warning while autosaves are off",
                    paused != null && String.join(" ", paused.getBody()).contains(pausedWords));
            Map<String, String> beforeClose = hashed(files.savesDirectory());
            quietly(city::saveForClose);
            assertEquals("the close after the broken skip preserves every autosave file", hashed(files.savesDirectory()), beforeClose);
            quietly(city::saveForQuit);
            assertEquals("Quit uses the same completed-skip guard", hashed(files.savesDirectory()), beforeClose);
            assertEquals("the return point is still the whole month before the skip",
                    files.readHeader(GameFiles.AUTOSAVE_SLOT).getMonth(), before);
            assertEquals("...with its own history beside it", lastMonthOf(files.historyFile(GameFiles.AUTOSAVE_SLOT)), before);

            quietly(() -> city.autosave("7f asked after the broken skip"));
            city.awaitSaves();
            assertEquals("an explicit autosave after the broken skip preserves every file",
                    hashed(files.savesDirectory()), beforeClose);
            int[] atNextMonth = { -1 }, moreCompleted = { -1 };
            city.autoBuildProbeForTest = after -> {
                if (!after && atNextMonth[0] == -1) {
                    city.awaitSaves();
                    atNextMonth[0] = files.readHeader(GameFiles.AUTOSAVE_SLOT).getMonth();
                }
            };
            quietly(() -> moreCompleted[0] = city.simulateMonths(2));
            city.autoBuildProbeForTest = null;
            assertEquals("Simulate more preserves the return point before its first month starts", atNextMonth[0], before);
            assertTrue("fixture: Simulate more completed both later months", moreCompleted[0] == 2);
            assertEquals("...its end still preserves every file from before the broken skip",
                    hashed(files.savesDirectory()), beforeClose);
            city.useSaveClockForChecks(() -> 2 * floorNanos());
            for (int i = 0; i < Game.AUTOSAVE_MONTHS; i++) step(city);
            city.awaitSaves();
            assertEquals("the periodic autosave also preserves the return point until a load",
                    hashed(files.savesDirectory()), beforeClose);
            city.useSaveClockForChecks(() -> 0L);

            quietly(() -> city.saveGame(GameFiles.SLOT_COUNT, "7f manual save while autosaves are off"));
            assertTrue("saving by hand succeeds and keeps the autosaves-off warning standing",
                    city.getLastSaveResult().whole() && city.getInbox().live("autosave-paused") != null);
            quietly(() -> city.loadGameSave(GameFiles.SLOT_COUNT));
            assertTrue("loading that manual save settles its saved autosaves-off warning",
                    city.getInbox().live("autosave-paused") == null);

            // A load rebuilds the city after the broken month and restores ordinary close saves.
            quietly(() -> city.loadGameSave(GameFiles.AUTOSAVE_SLOT));
            step(city);
            quietly(city::saveForClose);
            assertEquals("after reloading, the close saves the city's completed month",
                    files.readHeader(GameFiles.AUTOSAVE_SLOT).getMonth(), city.getMonth());

            Path save = files.saveFile(GameFiles.AUTOSAVE_SLOT);
            Path saveTmp = save.resolveSibling(save.getFileName() + ".tmp");
            System.out.println("--- 7f.2 a failed autosave is reported one month late ---");
            int askedMonth = city.getMonth();
            makeObstacle(saveTmp);
            writer.hold();
            try {
                quietly(() -> city.autosave("7f delayed failure"));
                step(city);
                assertTrue("fixture: the city advanced while its failed autosave was held",
                        city.getMonth() == askedMonth + 1 && city.getInbox().live("autosave") == null);
            } finally {
                writer.release();
            }
            city.awaitSaves();
            Notice notice = city.getInbox().live("autosave");
            assertTrue("the late notice names the autosave's month, not the reporting month's",
                    notice != null && String.join(" ", notice.getBody()).startsWith("Month " + askedMonth + "'s autosave"));

            System.out.println("--- 7f.3 the failed save is older than the history beside it ---");
            byte[] oldSave = Files.readAllBytes(save);
            int oldMonth = files.readHeader(GameFiles.AUTOSAVE_SLOT).getMonth();
            int newerMonth = city.getMonth();
            quietly(() -> city.autosave("7f newer history"));
            city.awaitSaves();
            assertTrue("fixture: the failed save kept its bytes while the newer history landed",
                    !city.getLastSaveResult().ok && Arrays.equals(oldSave, Files.readAllBytes(save))
                    && files.readHeader(GameFiles.AUTOSAVE_SLOT).getMonth() == oldMonth
                    && oldMonth < newerMonth && lastMonthOf(files.historyFile(GameFiles.AUTOSAVE_SLOT)) == newerMonth);
            notice = city.getInbox().live("autosave");
            assertTrue("the notice says the save and history may be from different months",
                    notice != null && String.join(" ", notice.getBody()).contains("may be from different months")
                    && !String.join(" ", notice.getBody()).contains("still on disk, whole"));
            cleanUp(saveTmp);

            System.out.println("--- 7f.4 a numbered background result reaches the model when reported ---");
            byte[] longerSave = Files.readAllBytes(files.saveFile(GameFiles.SLOT_COUNT));
            byte[] longerHistory = Files.readAllBytes(files.historyFile(GameFiles.SLOT_COUNT));
            GameFiles callbackFiles = GameFiles.scratch("saveslot-7f-callback");
            try {
                SaveWriter.Job snapshot = city.prepareSaveForChecks(GameFiles.AUTOSAVE_SLOT, "7f callback current city");
                Map<String, String> sourceBytes = hashed(files.savesDirectory());
                SaveWriter.Job seed = new SaveWriter.Job(callbackFiles, GameFiles.AUTOSAVE_SLOT, snapshot.data(), snapshot.history(), snapshot.map());
                assertTrue("fixture: the current native city and history seed the callback's scratch autosave", quietlyResult(seed::write).whole());
                assertTrue("fixture: the callback seed leaves every source save byte unchanged", sourceBytes.equals(hashed(files.savesDirectory())));
                Game callbackCity = new Game(callbackFiles);
                quietly(() -> callbackCity.loadGameSave(GameFiles.AUTOSAVE_SLOT));
                com.google.gson.Gson gson = new com.google.gson.GsonBuilder().create();
                JsonObject expectedHistory = gson.toJsonTree(seed.history()).getAsJsonObject();
                JsonObject copiedHistory = gson.toJsonTree(callbackCity.getHistorySave()).getAsJsonObject();
                assertTrue("fixture: the callback copy has the current native month cash and every graph without playing a month",
                        callbackCity.getLoadFailure() == null && callbackCity.getMonth() == city.getMonth()
                                && Double.compare(callbackCity.getCash(), city.getCash()) == 0 && expectedHistory.equals(copiedHistory));
                assertTrue("fixture: its numbered destination is fresh while the original slot 10 retains later played history",
                        Files.notExists(callbackFiles.saveFile(GameFiles.SLOT_COUNT))
                                && Files.notExists(callbackFiles.historyFile(GameFiles.SLOT_COUNT))
                                && Files.notExists(callbackFiles.mapFile(GameFiles.SLOT_COUNT))
                                && lastMonthOf(files.historyFile(GameFiles.SLOT_COUNT)) > lastMonthOfHistory(callbackCity));
                Path callbackSave = callbackFiles.saveFile(GameFiles.AUTOSAVE_SLOT);
                Path callbackTmp = callbackSave.resolveSibling(callbackSave.getFileName() + ".tmp");
                makeObstacle(callbackTmp);
                try {
                    quietly(() -> callbackCity.autosave("7f callback previous failure"));
                    callbackCity.awaitSaves();
                } finally { cleanUp(callbackTmp); }
                GameFiles.Result previous = callbackCity.getLastSaveResult();
                assertTrue("fixture: an actual failed autosave supplies the callback copy's previous report",
                        previous != null && !previous.ok && previous.historyError == null);
                java.util.concurrent.CompletableFuture<GameFiles.Result> done = new java.util.concurrent.CompletableFuture<>();
                writer.hold();
                try {
                    quietly(() -> callbackCity.saveInBackground(GameFiles.SLOT_COUNT, "7f player's save", done::complete));
                    assertTrue("the held background Save returns without changing the last reported result",
                            !done.isDone() && callbackCity.getLastSaveResult() == previous);
                } finally { writer.release(); }
                GameFiles.Result landed = landed("7f.4", done);
                assertTrue("its callback has a whole result while the model still holds the previous report",
                        landed != null && landed.whole() && callbackCity.getLastSaveResult() == previous);
                callbackCity.awaitSaves();
                assertTrue("after reporting, the numbered background result is the model's last result",
                        landed != null && callbackCity.getLastSaveResult() == landed);
                assertTrue("the background save and its report leave the original longer slot 10 city and history byte for byte intact",
                        Arrays.equals(longerSave, Files.readAllBytes(files.saveFile(GameFiles.SLOT_COUNT)))
                                && Arrays.equals(longerHistory, Files.readAllBytes(files.historyFile(GameFiles.SLOT_COUNT))));
            } finally {
                writer.release();
                writer.awaitIdle();
                cleanUp(callbackFiles.getDirectory().getParent());
            }
        } finally {
            writer.release();
            writer.awaitIdle();
            cleanUp(files.getDirectory().getParent());
        }
    }

    /** The last completed month in the live history, before any attempted save can obscure it. */
    static int lastMonthOfHistory(Game city) {
        List<Integer> months = city.getHistorySave().getMonth();
        return months.isEmpty() ? -1 : months.get(months.size() - 1);
    }

    /**
     * 7c: grows the city and runs the subsections on it. 7c.1 is the walk:
     * two snapshots taken back to back on one grown city share no mutable
     * object (DataSave, and separately HistorySave), and no class in them is
     * one the walk cannot see into. 7c.1b follows it and 7c.2 to 7c.7 after,
     * each below; they share the city, and 7c.2 pads its history, so they run
     * in this order.
     */
    static void offTheClock() throws Exception {

        Path root = TempDirs.create("offclock");
        try {
            GameFiles files = new GameFiles(root.resolve("data"), root.resolve("no-legacy"));
            long grownAt = System.nanoTime();
            Game city = grownCity(files, GROWN_MONTHS);
            System.out.printf("      fixture: a city grown to month %d in %.1f s, %,d people%n", city.getMonth(),
                    (System.nanoTime() - grownAt) / 1e9, city.getPopulationManager().getPopulation());

            /* ---- 7c.1 two snapshots share nothing ---- */
            System.out.println("--- the autosave off the clock: two snapshots share nothing a month could change ---");

            assertTrue("fixture: the grown city has a map (the save carries its stamp)", city.hasCityMap());

            // Back to back, no month between: both are filled from the one live model, so a setter that
            // kept a live object in the first kept the same object in the second.
            SaveWriter.Job a = city.prepareSaveForChecks(GameFiles.AUTOSAVE_SLOT, "7c A");
            SaveWriter.Job b = city.prepareSaveForChecks(GameFiles.AUTOSAVE_SLOT, "7c B");
            assertTrue("fixture: both jobs carry the city map's bytes", a.map() != null && b.map() != null);

            Walk dataA = Walk.of(a.data(), "save"), dataB = Walk.of(b.data(), "save");
            Walk historyA = Walk.of(a.history(), "history"), historyB = Walk.of(b.history(), "history");
            System.out.printf("      the walk: save A %,d mutable objects, B %,d; history A %,d, B %,d%n",
                    dataA.mutable.size(), dataB.mutable.size(), historyA.mutable.size(), historyB.mutable.size());

            assertTrue("fixture: the walk reaches the save's lists and books, and the history's series",
                    dataA.mutable.size() > 100 && historyA.mutable.size() > 100);
            assertNoneUnseen("every class in the save is one the walk can see into", dataA, dataB);
            assertNoneUnseen("...and in the history", historyA, historyB);
            assertNoneShared("the save: no mutable object is in both snapshots", dataA, dataB);
            assertNoneShared("the history: no mutable object is in both snapshots", historyA, historyB);

            // The walk has to be able to find sharing, or a green result means nothing.
            Walk live = Walk.of(city.liveSaveForChecks(), "save");
            int withLive = Walk.shared(dataB, live).size();
            assertTrue("the walk sees sharing: a snapshot shares " + withLive
                    + " objects with the live save, as a shallow clone must", withLive > 0);

            List<String> sameSave = Walk.shared(dataA, Walk.of(a.data().snapshot(), "save"));
            assertTrue("...a snapshot of a snapshot shares all but the two objects it makes: itself and its buildings array ("
                    + sameSave.size() + " of " + dataA.mutable.size() + ")",
                    sameSave.size() == dataA.mutable.size() - 2
                    && sameSave.stream().noneMatch(s -> s.startsWith("save.buildings ") || s.equals("save : DataSave")));

            assertTrue("...and the history walked twice shares every one of its " + historyA.mutable.size() + " objects",
                    Walk.shared(historyA, Walk.of(a.history(), "history")).size() == historyA.mutable.size());

            // A deliberate leak, as a setter that kept the model's list would make: one list in two saves.
            DataSave leakyA = a.data().snapshot(), leakyB = b.data().snapshot();
            Field notices = DataSave.class.getDeclaredField("notices");
            notices.setAccessible(true);
            List<Notice> theModelsInbox = new ArrayList<>();
            notices.set(leakyA, theModelsInbox);
            notices.set(leakyB, theModelsInbox);
            assertTrue("...and one list held by both saves is named by its field",
                    Walk.shared(Walk.of(leakyA, "save"), Walk.of(leakyB, "save")).stream()
                            .anyMatch(s -> s.startsWith("save.notices ")));

            // The copies lose nothing: the state the model hands the setter and the state the save holds write the same JSON.
            com.google.gson.Gson gson = new com.google.gson.Gson();
            assertTrue("the save holds what the bond market writes",
                    gson.toJson(city.getBondMarket().toState()).equals(gson.toJson(b.data().getBondMarket())));
            assertTrue("...what the exchange writes",
                    gson.toJson(city.getExchange().toState()).equals(gson.toJson(b.data().getExchangeState())));
            assertTrue("...what the construction control writes",
                    gson.toJson(city.getBuildingManager().getControl().toState()).equals(gson.toJson(b.data().getConstructionControl())));
            assertTrue("...what the fund writes",
                    gson.toJson(city.getFund().toState()).equals(gson.toJson(b.data().getFund())));
            assertTrue("...what the inbox holds (" + b.data().getNotices().size() + " notices)",
                    !b.data().getNotices().isEmpty()
                    && gson.toJson(city.getInbox().all()).equals(gson.toJson(b.data().getNotices())));
            assertTrue("...what the build log holds (" + b.data().getBuilds().size() + " entries)",
                    !b.data().getBuilds().isEmpty()
                    && gson.toJson(city.getBuildLog().all()).equals(gson.toJson(b.data().getBuilds())));

            copiesOnFilledStates();

            /* ---- 7c.2 to 7c.7: the writer itself, on a city whose history is as long as a kept one ---- */
            // The city's floor clock, from here on this check's: the real one runs at 1x, and a floor
            // of 30 s of real time is not something a check waits for. Each subsection says how it moves it.
            long[] now = { System.nanoTime() };
            city.useSaveClockForChecks(() -> now[0]);

            clockCost(city, files, now);
            writtenBehind(city, files);
            oneAtATimeAlwaysWhole(city, files);
            queuedSaveAs(city, files);
            theWaits(city, files);
            aWriteThatFails(city, files);
            theFloor(city, files, now);
        } finally {
            // A check that threw halfway must not leave the shared writer held for whatever runs next.
            SaveWriter.shared().release();
            cleanUp(root);
        }
    }

    /**
     * 7c.1b: the setters that copy, on states the grown city cannot reach (a
     * bank rescue's preferred, the fund's resolutions and orders, a site on
     * overtime): each is given an object with every field filled, and what the
     * save holds afterwards shares nothing with it and writes the same JSON. A
     * field added to one of these classes is filled by the same reflection, so
     * a copy() that forgets it, or a setter that stops copying, fails here.
     */
    static void copiesOnFilledStates() {
        System.out.println("\n--- the setters that copy, on states filled in every field ---");

        Filler filler = new Filler();
        DataSave save = new DataSave();

        ConstructionControl.State control = filler.make(ConstructionControl.State.class);
        save.setConstructionControl(control);
        copiesOf("the construction control's state (setConstructionControl)", control, save.getConstructionControl());

        BondMarket.State bonds = filler.make(BondMarket.State.class);
        save.setBondMarket(bonds);
        copiesOf("the bond market's state, its bonds and books (setBondMarket)", bonds, save.getBondMarket());

        Exchange.State exchange = filler.make(Exchange.State.class);
        save.setExchangeState(exchange);
        copiesOf("the exchange's state, its books (setExchangeState)", exchange, save.getExchangeState());

        TreasuryFund.State fund = filler.make(TreasuryFund.State.class);
        save.setFund(fund);
        copiesOf("the fund's state, its resolutions, orders and ledger (setFund)", fund, save.getFund());

        List<Bank.Preferred> preferred = new ArrayList<>(List.of(filler.make(Bank.Preferred.class), filler.make(Bank.Preferred.class)));
        save.setBankPreferred(preferred, new double[] { 1, 2, 3 });
        copiesOf("the bank's preferred blocks (setBankPreferred)", preferred, save.getBankPreferred());

        List<Notice> notices = new ArrayList<>(List.of(filler.make(Notice.class), filler.make(Notice.class)));
        save.setNotices(notices);
        copiesOf("the inbox's notices (setNotices)", notices, save.getNotices());

        List<Alerts.Standing> standings = new ArrayList<>(List.of(filler.make(Alerts.Standing.class), filler.make(Alerts.Standing.class)));
        save.setAlerts(standings, 5);
        copiesOf("the alerts' standings (setAlerts)", standings, save.getAlerts());

        List<Inbox.AlertStory> stories = new ArrayList<>(List.of(filler.make(Inbox.AlertStory.class), filler.make(Inbox.AlertStory.class)));
        save.setAlertStories(stories);
        copiesOf("the alerts' stories (setAlertStories)", stories, save.getAlertStories());

        List<BuildLog.Entry> builds = new ArrayList<>(List.of(new BuildLog.Entry("Farm", 3, 12), new BuildLog.Entry("Mine", 1, 13)));
        save.setBuilds(builds);
        copiesOf("the build log's entries (setBuilds)", builds, save.getBuilds());

        double[] heads = { 1.5, 2.5 };
        save.setLicences(heads);
        save.setSkilledWorkforce(heads);
        copiesOf("the licensed heads (setLicences)", heads, save.getLicences());
        copiesOf("the skilled heads (setSkilledWorkforce)", heads, save.getSkilledWorkforce());

        List<AutoBuilder.Entry> log = new ArrayList<>(List.of(filler.make(AutoBuilder.Entry.class), filler.make(AutoBuilder.Entry.class)));
        copiesOf("the automatic builder's log, as its toState() copies it", log, SaveCopy.list(log, AutoBuilder.Entry::copy));

        // The landmasses' placements (ET5) are built fresh by toState() on every save, as the zoning's are: a state filled in every field, put into the
        // table and written out again, shares no object with the one it came from and writes the same JSON.
        Landmasses.State placed = filler.make(Landmasses.State.class);
        Landmasses table = new Landmasses();
        table.restore(placed);
        copiesOf("the landmasses' placements, built fresh by toState() (DataSave.setLandmasses)", placed, table.toState());
        assertTrue("...and two states of one table share nothing: each save is its own", Walk.shared(Walk.of(table.toState(), "first"), Walk.of(table.toState(), "second")).isEmpty());

        // The long bridges (ET6) are built fresh by toState() on every save too: a state filled in every field (its kind and state made into a bridge's
        // own, which restore() passes over else), put into the list and written out again, shares no object with the one it came from and writes the same JSON.
        Bridges.State built = filler.make(Bridges.State.class);
        for (Bridges.Row row : built.bridges) {
            row.kind = BridgeWorks.Kind.RAIL.name();
            row.state = Bridges.ON_SITE;
        }
        Bridges list = new Bridges();
        list.restore(built);
        copiesOf("the long bridges, built fresh by toState() (DataSave.setBridges)", built, list.toState());
        assertTrue("...and two states of one list share nothing: each save is its own", Walk.shared(Walk.of(list.toState(), "first"), Walk.of(list.toState(), "second")).isEmpty());

        // ...and the check can tell: the same state held without a copy shares every one of its objects.
        Walk whole = Walk.of(control, "source");
        assertTrue("a state held uncopied is caught: all " + whole.mutable.size() + " of its objects are shared",
                whole.mutable.size() > 0 && Walk.shared(whole, Walk.of(control, "held")).size() == whole.mutable.size());

        assertTrue("every field of every class above was given a value (" + filler.unfilled.size() + " it could not fill)",
                filler.unfilled.isEmpty());
        for (String u : filler.unfilled) System.out.println("         unfilled: " + u);
    }

    /** `held` writes the JSON `source` does and shares no mutable object with it; `source` has something in it to share. */
    static void copiesOf(String label, Object source, Object held) {
        Walk theSource = Walk.of(source, "source"), theCopy = Walk.of(held, "held");
        List<String> shared = Walk.shared(theSource, theCopy);
        com.google.gson.Gson gson = new com.google.gson.Gson();
        assertTrue(label + ": holds a copy (" + shared.size() + " shared of " + theSource.mutable.size() + ")",
                theSource.mutable.size() > 0 && shared.isEmpty() && theCopy.opaque.isEmpty());
        for (int i = 0; i < Math.min(10, shared.size()); i++) System.out.println("         shared: " + shared.get(i));
        assertTrue("...and writes what the source writes", gson.toJson(source).equals(gson.toJson(held)));
    }

    /**
     * An instance of a model class with every Gson-visible field set to a
     * value that is not its default: a number, a string, the last constant of
     * an enum, two elements in each array, list and map, a nested model
     * object filled the same way. Ordinary classes use their no-argument
     * constructor; records use their canonical constructor with every component filled. A field of a type it
     * does not know is left alone and named in {@link #unfilled}.
     */
    static final class Filler {

        final List<String> unfilled = new ArrayList<>();
        private int next = 1;
        private int depth;

        <T> T make(Class<T> type) {
            try {
                java.lang.reflect.Constructor<T> constructor = type.getDeclaredConstructor();
                constructor.setAccessible(true);
                T object = constructor.newInstance();
                if (++depth > 8) {
                    depth--;
                    return object;
                }
                for (Field f : Walk.fieldsOf(type)) {
                    Object value = value(f.getGenericType());
                    if (value == null) {
                        unfilled.add(type.getSimpleName() + "." + f.getName() + " : " + f.getGenericType());
                    } else {
                        f.set(object, value);
                    }
                }
                depth--;
                return object;
            } catch (ReflectiveOperationException e) {
                throw new IllegalStateException(type.getName(), e);
            }
        }

        private Object value(java.lang.reflect.Type type) {
            if (type instanceof Class<?> c) {
                if (c == int.class || c == Integer.class) return next++;
                if (c == long.class || c == Long.class) return (long) next++;
                if (c == double.class || c == Double.class) return next++ + 0.5;
                if (c == boolean.class || c == Boolean.class) return true;
                if (c == String.class) return "s" + next++;
                if (c.isEnum()) {
                    Object[] constants = c.getEnumConstants();
                    return constants[constants.length - 1];
                }
                if (c.isArray()) {
                    Object array = Array.newInstance(c.getComponentType(), 2);
                    for (int i = 0; i < 2; i++) Array.set(array, i, value(c.getComponentType()));
                    return array;
                }
                if (Walk.isModel(c) && c.isRecord()) return recordValue(c);
                if (Walk.isModel(c) && !c.isRecord() && !c.isInterface() && !Modifier.isAbstract(c.getModifiers())) return make(c);
                return null;
            }
            if (type instanceof java.lang.reflect.ParameterizedType p) {
                Class<?> raw = (Class<?>) p.getRawType();
                java.lang.reflect.Type[] arguments = p.getActualTypeArguments();
                if (raw == List.class || raw == ArrayList.class) {
                    List<Object> list = new ArrayList<>();
                    for (int i = 0; i < 2; i++) list.add(value(arguments[0]));
                    return list;
                }
                if (raw == Map.class || raw == java.util.LinkedHashMap.class || raw == java.util.HashMap.class) {
                    Map<Object, Object> map = new java.util.LinkedHashMap<>();
                    for (int i = 0; i < 2; i++) map.put(value(arguments[0]), value(arguments[1]));
                    return map;
                }
            }
            return null;
        }

        /** A saved record has no mutable setters; construct all its persistent components rather than skipping its fields. */
        private Object recordValue(Class<?> type) {
            if (++depth > 8) { depth--; return null; }
            try {
                var components = type.getRecordComponents();
                Class<?>[] signature = new Class<?>[components.length];
                Object[] arguments = new Object[components.length];
                for (int i = 0; i < components.length; i++) {
                    signature[i] = components[i].getType();
                    arguments[i] = value(components[i].getGenericType());
                    if (arguments[i] == null) unfilled.add(type.getSimpleName() + "." + components[i].getName()
                            + " : " + components[i].getGenericType());
                }
                var constructor = type.getDeclaredConstructor(signature);
                constructor.setAccessible(true);
                return constructor.newInstance(arguments);
            } catch (ReflectiveOperationException failure) {
                throw new IllegalStateException(type.getName(), failure);
            } finally { depth--; }
        }
    }

    static void assertNoneShared(String label, Walk first, Walk second) {
        List<String> shared = Walk.shared(first, second);
        assertTrue(label + " (" + shared.size() + " shared)", shared.isEmpty());
        for (int i = 0; i < Math.min(30, shared.size()); i++) System.out.println("         shared: " + shared.get(i));
        if (shared.size() > 30) System.out.println("         ... and " + (shared.size() - 30) + " more");
    }

    static void assertNoneUnseen(String label, Walk first, Walk second) {
        java.util.Set<String> unseen = new java.util.TreeSet<>(first.opaque);
        unseen.addAll(second.opaque);
        assertTrue(label + " (" + unseen.size() + " it cannot see into)", unseen.isEmpty());
        int n = 0;
        for (String u : unseen) {
            if (n++ == 30) { System.out.println("         ... and " + (unseen.size() - 30) + " more"); break; }
            System.out.println("         opaque: " + u);
        }
    }

    /* ----- 7c.2 to 7c.7: the writer, on a city whose history is as long as a kept one ----- */

    /** The floor in nanoseconds, as Game.nextMonth() reads it. */
    static long floorNanos() {
        return (long) (SaveWriter.FLOOR_SECONDS * 1e9);
    }

    /** A timing assertion's line: Timing.verdict says OK, FAIL, or SOFT with the figure and its budget. */
    static void assertTimed(String label, boolean ok) {
        if (!ok) fails++;
        System.out.printf("%-58s %s%n", label, Timing.verdict(ok, label));
    }

    /** The slot name the autosave file carries, or null when there is no readable autosave. */
    static String autosaveName(GameFiles files) {
        SaveHeader header = files.readHeader(GameFiles.AUTOSAVE_SLOT);
        return header == null ? null : header.getSlotName();
    }

    /** A file parsed as one JSON object, or null when it is missing or is not whole JSON. */
    static JsonObject parsed(Path file) {
        try {
            JsonElement tree = JsonParser.parseString(Files.readString(file));
            return tree.isJsonObject() ? tree.getAsJsonObject() : null;
        } catch (IOException | RuntimeException e) {
            return null;
        }
    }

    /** The stream the model's per-month printing goes to while 7c steps months: each month prints some forty lines, and nobody reads them here. */
    private static final PrintStream SILENT = new PrintStream(OutputStream.nullOutputStream());

    /** Runs {@code work} with System.out swallowed, and restores it. The figure 7c.2 times is the month's, not the console's. */
    static void quietly(Runnable work) {
        PrintStream real = System.out;
        System.setOut(SILENT);
        try {
            work.run();
        } finally {
            System.setOut(real);
        }
    }

    /** One month on the clock, as the window's clock steps it (toggleNextMonth(), no wait), the model's printing swallowed. */
    static void step(Game city) {
        quietly(city::toggleNextMonth);
    }

    /** The median of a set of figures. */
    static double median(double[] figures) {
        double[] sorted = figures.clone();
        Arrays.sort(sorted);
        return sorted[sorted.length / 2];
    }

    /**
     * Grows a history to MONTHLY_KEPT months through its own recording path
     * (HistorySave.appendMonth(), which ends in the fold recordMonth() ends
     * in), each series given its own last recorded value, or 0 for an empty
     * one. The months added sit after the city's real ones on the axis: they
     * are length, not play. The caller aligns the fixture's clock with that
     * endpoint before saving: native loads bound observations by the saved
     * city's month, and the held-writer comparisons must capture one date.
     */
    static void padHistory(HistorySave history) {
        Map<String, Double> last = new HashMap<>();
        for (Map.Entry<String, List<? extends Number>> series : history.seriesByName().entrySet()) {
            List<? extends Number> values = series.getValue();
            double v = values == null || values.isEmpty() ? 0 : values.get(values.size() - 1).doubleValue();
            last.put(series.getKey(), Double.isFinite(v) ? v : 0.0);
        }
        List<Integer> axis = history.getMonth();
        int next = axis.get(axis.size() - 1) + 1;
        int first = next, surveys = history.getDebtSurveys().size();
        while (history.months() < HistorySave.MONTHLY_KEPT) {
            history.appendMonth(next++, name -> last.getOrDefault(name, 0.0));
        }
        if (surveys > 0) {
            assertEquals("fixture: padded years carry the yearly debt surveys as well as monthly series",
                    history.getDebtSurveys().size(), surveys + (next - 1) / 12 - (first - 1) / 12);
        }
    }

    /**
     * The autosave on disk, read back: its save and its history both whole
     * JSON, the save at the city's month, the history as long as the city's
     * (no month has run since it was asked for).
     */
    static void wholeOnDisk(String which, Game city, GameFiles files) {
        JsonObject save = parsed(files.saveFile(GameFiles.AUTOSAVE_SLOT));
        JsonObject history = parsed(files.historyFile(GameFiles.AUTOSAVE_SLOT));
        assertTrue(which + ": the save reads back as whole JSON", save != null);
        assertTrue(which + ": the history reads back as whole JSON", history != null);
        assertTrue(which + ": the save holds the city's month " + city.getMonth(),
                save != null && save.has("month") && save.get("month").getAsInt() == city.getMonth());
        assertTrue(which + ": the history holds all the city's " + city.getHistorySave().months() + " months",
                history != null && history.has("month") && history.getAsJsonArray("month").size() == city.getHistorySave().months());
    }

    /** Lets the held writer go after {@code ms}, on a thread of its own; {@code releasedAt} reads 0 until it has (nanoTime, set just before the release). */
    static Thread releaseLater(long ms, AtomicLong releasedAt) {
        Thread thread = new Thread(() -> {
            try {
                Thread.sleep(ms);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
            }
            releasedAt.set(System.nanoTime());
            SaveWriter.shared().release();
        }, "7c-release");
        thread.setDaemon(true);
        thread.start();
        return thread;
    }

    /**
     * 7c.2: the clock. A grown city's history is padded to MONTHLY_KEPT
     * months - the length at which the autosave held the clock longest before
     * UP1 - and the month that autosaves is timed, the whole
     * toggleNextMonth() the window's clock calls, five times after two
     * warm-ups: its median holds the clock at most SaveWriter.CLOCK_MS. Each
     * measured month is shown to have autosaved, or the figure is the cost of
     * a month that did not. The clock the floor reads is moved past the floor
     * before each, so the due month is the one that writes.
     */
    static void clockCost(Game city, GameFiles files, long[] now) throws Exception {
        System.out.println("\n--- the autosave off the clock: the month that autosaves holds the clock at most CLOCK_MS ---");

        SaveWriter writer = SaveWriter.shared();
        HistorySave history = city.getHistorySave();
        city.awaitSaves();

        int own = history.months();
        assertTrue("fixture: the city's own history (" + own + " months) is shorter than a kept one", own < HistorySave.MONTHLY_KEPT);
        assertEquals("fixture: ...and has folded no year", history.yearlyPoints(), 0);
        history.saveHistory(files, 9);
        long ownBytes = Files.size(files.historyFile(9));

        padHistory(history);
        ResearchCheck.atMonth(city, history.getMonth().get(history.months() - 1));
        assertEquals("fixture: the history holds MONTHLY_KEPT months", history.months(), HistorySave.MONTHLY_KEPT);

        // The old way, for the figure that is the condition: the whole save written on this thread.
        long start = System.nanoTime();
        GameFiles.Result oldWay = city.saveGame(3, "7c old way");
        double oldMs = (System.nanoTime() - start) / 1e6;
        long bytes = Files.size(files.historyFile(3));
        System.out.printf("      the old way, written on this thread: %.0f ms, the history file %.1f MB (informational: this is what the clock held)%n",
                oldMs, bytes / 1e6);
        assertTrue("fixture: the old way saved", oldWay.ok);
        double grewBy = (double) bytes / ownBytes, monthsGrewBy = (double) HistorySave.MONTHLY_KEPT / own;
        assertTrue(String.format("fixture: the history file is %.1f MB, %.0fx the city's own %.2f MB (its months grew %.0fx)",
                bytes / 1e6, grewBy, ownBytes / 1e6, monthsGrewBy), grewBy >= monthsGrewBy / 2);

        final int warmUps = 2, measured = 5;
        double[] dueMs = new double[measured];
        List<Double> plainMs = new ArrayList<>();
        boolean eachWrote = true;
        for (int round = 0; round < warmUps + measured; round++) {
            city.awaitSaves();
            // Past the floor, so the month that is due is the month that writes.
            now[0] += floorNanos() + 1_000_000_000L;
            while (city.getMonthsUntilAutosave() > 1) {
                long began = System.nanoTime();
                step(city);
                plainMs.add((System.nanoTime() - began) / 1e6);
            }
            int writesBefore = writer.writes();
            long began = System.nanoTime();
            step(city);
            double took = (System.nanoTime() - began) / 1e6;
            city.awaitSaves();
            eachWrote &= writer.writes() - writesBefore == 1 && ("Autosave - month " + city.getMonth()).equals(autosaveName(files));
            if (round >= warmUps) dueMs[round - warmUps] = took;
        }

        double median = median(dueMs);
        double[] plain = plainMs.stream().mapToDouble(Double::doubleValue).toArray();
        System.out.printf("      the %d due months, ms: %s; median %.1f ms%n", measured,
                Arrays.stream(dueMs).mapToObj(v -> String.format("%.1f", v)).collect(java.util.stream.Collectors.joining(", ")), median);
        System.out.printf("      for comparison, the %d months between them (no autosave): median %.1f ms%n", plain.length, median(plain));

        assertTrue("every due month, warm-ups too, wrote one autosave named for its month", eachWrote);
        assertTimed(String.format("the median due month, %.1f ms, holds the clock at most CLOCK_MS (%d ms)", median, SaveWriter.CLOCK_MS),
                Timing.within(median, SaveWriter.CLOCK_MS));
    }

    /**
     * 7c.3: what the writer writes is what the old way writes. Slot 3 is the
     * city saved on this thread from its live objects; the autosave is a
     * snapshot of the same state taken straight after and held in the writer
     * while three months change the city. Released, the two sets of files
     * match - the save apart from its name and write metadata, the history
     * as text and as a tree apart from its job token, the map byte for byte -
     * and the autosave loads at the month it was asked at. The save clock stands still, so the floor
     * binds and no month of the three writes anything of its own.
     */
    static void writtenBehind(Game city, GameFiles files) throws Exception {
        System.out.println("\n--- the autosave off the clock: written behind the months, the same files as the old way ---");

        SaveWriter writer = SaveWriter.shared();
        city.awaitSaves();
        int writesBefore = writer.writes();

        GameFiles.Result oldWay = city.saveGame(3, "7c.3");
        assertTrue("the old way saved slot 3 from the live objects", oldWay.ok);

        int monthAsked = city.getMonth();
        double cashAsked = city.getCash();
        int historyAsked = city.getHistorySave().months();
        String nameBefore = autosaveName(files);

        writer.hold();
        city.autosave("7c.3");
        for (int i = 0; i < 3; i++) step(city);

        assertEquals("fixture: three months ran while the snapshot waited", city.getMonth(), monthAsked + 3);
        assertTrue("fixture: and they changed the city (cash " + (long) cashAsked + " to " + (long) city.getCash() + ")", city.getCash() != cashAsked);
        assertEquals("fixture: the writer was held: the autosave on disk is still the one before", autosaveName(files), nameBefore);
        assertEquals("fixture: ...and nothing was written meanwhile", writer.writes(), writesBefore);

        writer.release();
        city.awaitSaves();
        assertEquals("released, the writer wrote the one snapshot", writer.writes() - writesBefore, 1);
        assertEquals("...named as it was asked", autosaveName(files), "Autosave - 7c.3");

        JsonObject slot = parsed(files.saveFile(3)), auto = parsed(files.saveFile(GameFiles.AUTOSAVE_SLOT));
        assertTrue("both saves read back as whole JSON", slot != null && auto != null);
        if (slot != null && auto != null) {
            for (String stamp : new String[] { "slotName", "savedAt", "savePairToken" }) {
                slot.remove(stamp);
                auto.remove(stamp);
            }
            java.util.Set<String> keys = new java.util.TreeSet<>(slot.keySet());
            keys.addAll(auto.keySet());
            List<String> differ = new ArrayList<>();
            for (String key : keys) {
                if (!java.util.Objects.equals(slot.get(key), auto.get(key))) differ.add(key);
            }
            assertTrue("the save: all " + keys.size() + " fields match the old way's but its name, time and pair token"
                    + (differ.isEmpty() ? "" : " - differ: " + differ.subList(0, Math.min(8, differ.size()))), differ.isEmpty());
            assertTrue("...and the two trees are equal", slot.equals(auto));
        }

        String slotHistory = Files.readString(files.historyFile(3));
        String autoHistory = Files.readString(files.historyFile(GameFiles.AUTOSAVE_SLOT));
        boolean[] historyMatches = historyWithoutJobToken(slotHistory, autoHistory);
        assertTrue(String.format("the history is the same text apart from its job token, %.1f MB written compact by the same code", slotHistory.length() / 1e6),
                historyMatches[0]);
        assertTrue("...and the same tree apart from its root job token", historyMatches[1]);

        assertTrue("the city map exists beside both", Files.isRegularFile(files.mapFile(3)) && Files.isRegularFile(files.mapFile(GameFiles.AUTOSAVE_SLOT)));
        assertTrue("...and is the same bytes",
                Arrays.equals(Files.readAllBytes(files.mapFile(3)), Files.readAllBytes(files.mapFile(GameFiles.AUTOSAVE_SLOT))));

        Game back = new Game(files);
        back.loadGameSave(GameFiles.AUTOSAVE_SLOT);
        assertEquals("the autosave loads with no failure", back.getLoadFailure(), null);
        assertEquals("...at the month it was asked at, not three on", back.getMonth(), monthAsked);
        assertEquals("...with the cash it was asked at", back.getCash(), cashAsked);
        assertEquals("...and the history it was asked at", back.getHistorySave().months(), historyAsked);
    }

    /** The existing two trees identify only root job metadata; all other native characters and tree values stay exact. */
    static boolean[] historyWithoutJobToken(String one, String two) {
        JsonObject first = JsonParser.parseString(one).getAsJsonObject(), second = JsonParser.parseString(two).getAsJsonObject();
        JsonElement firstToken = first.remove("savePairToken"), secondToken = second.remove("savePairToken");
        if (firstToken == null || secondToken == null || !firstToken.isJsonPrimitive() || !secondToken.isJsonPrimitive()
                || !firstToken.getAsJsonPrimitive().isString() || !secondToken.getAsJsonPrimitive().isString())
            return new boolean[] { false, false };
        String firstField = "\"savePairToken\":" + firstToken, secondField = "\"savePairToken\":" + secondToken;
        int a = one.indexOf(firstField), b = two.indexOf(secondField);
        int endA = a + firstField.length(), endB = b + secondField.length();
        // A unique compact field matched against the parsed root cannot normalize a nested field or any observation.
        boolean text = a >= 0 && b >= 0 && a == b && one.lastIndexOf(firstField) == a && two.lastIndexOf(secondField) == b
                && one.regionMatches(0, two, 0, a) && one.length() - endA == two.length() - endB
                && one.regionMatches(endA, two, endB, one.length() - endA);
        return new boolean[] { text, first.equals(second) };
    }

    /**
     * 7c.4: two autosaves asked for back to back. Held, both wait whole and
     * are written one after the other, the second last (SVS1: the writer
     * keeps every job, never replaced by path): two writes. Not held, the
     * writer may have begun the first before the second is asked for, and
     * the answer is the same - two writes, never two at once, and the file is
     * the second in both. After each the save and the history are read back
     * whole.
     */
    static void oneAtATimeAlwaysWhole(Game city, GameFiles files) {
        System.out.println("\n--- the autosave off the clock: back to back, one at a time, always whole ---");

        SaveWriter writer = SaveWriter.shared();
        city.awaitSaves();

        int writesBefore = writer.writes();
        writer.hold();
        city.autosave("a");
        city.autosave("b");
        writer.release();
        city.awaitSaves();
        assertEquals("held, two autosaves asked for are written twice, one after the other", writer.writes() - writesBefore, 2);
        assertEquals("...and the file holds the second", autosaveName(files), "Autosave - b");
        wholeOnDisk("held", city, files);

        writesBefore = writer.writes();
        city.autosave("c");
        city.autosave("d");
        city.awaitSaves();
        int wrote = writer.writes() - writesBefore;
        assertEquals("not held, two autosaves asked for are written twice as well", wrote, 2);
        assertEquals("...and the file holds the second", autosaveName(files), "Autosave - d");
        assertEquals("...and the writer never wrote two at once, in the whole run", writer.mostAtOnce(), 1);
        wholeOnDisk("not held", city, files);
    }

    /** The numbered slot R16-Q1 saves the older generation as: one no other off-clock section writes. */
    static final int STALE_SLOT = 8;

    /**
     * Two autosaves and a Save As between them queue whole (SVS1: inside one JVM, writes to one slot queue whole, callbacks kept, never
     * replaced by path): the autosave asked for first, the Save As at another target, and a second autosave of a changed policy are each
     * written, in the order asked, and each caller is told once. It used to be that the second autosave replaced the first in its place
     * and overtook the Save As, which then forked a bounded branch of its own with a native origin (R16-Q1); written in order, nothing is
     * overtaken, so all three are one timeline. The stale Save As is then made as a player makes one in one game (REV-SVS1 #12): the
     * city plays on and saves, the Save As B is loaded as an older generation and saved as another slot, and that slot must reopen
     * exactly, own a branch bounded at B's month and keep B's complete native origin after B's slot is saved over, while the city's
     * own line reopens as it wrote it.
     */
    static void queuedSaveAs(Game city, GameFiles files) throws Exception {
        System.out.println("\n--- R16-Q1 two autosaves and a Save As queue whole, each written in the order asked and told once ---");
        SaveWriter writer = SaveWriter.shared();
        long sectionBegan = System.nanoTime();
        city.awaitSaves();
        int before = writer.writes(), month = city.getMonth();
        double oldRate = city.getEconomyManager().getTaxPolicy().getPropertyTaxRate();
        JsonObject oldState = queueState(city);
        java.util.concurrent.atomic.AtomicReference<GameFiles.Result> savedAs = new java.util.concurrent.atomic.AtomicReference<>();
        List<String> completed = java.util.Collections.synchronizedList(new ArrayList<>());
        SaveWriter.Job older, current;
        try {
            writer.hold();
            SaveWriter.Job first = city.prepareSaveForChecks(GameFiles.AUTOSAVE_SLOT, "R16 queue A");
            writer.submit(first, result -> completed.add(result.whole() ? "A" : "A failed"));
            older = city.prepareSaveForChecks(10, "R16 queue B Save As");
            writer.submit(older, result -> { savedAs.set(result); completed.add("B"); });
            city.getEconomyManager().getTaxPolicy().setPropertyTaxRate(oldRate == 0 ? TaxPolicy.MAX_PROPERTY_TAX : 0);
            current = city.prepareSaveForChecks(GameFiles.AUTOSAVE_SLOT, "R16 queue C");
            JsonObject currentState = queueState(city);
            assertTrue("R16-Q1 fixture: distinct policy snapshots of the same real month", month == city.getMonth()
                    && older.data().getMonth() == current.data().getMonth() && !oldState.equals(currentState));
            writer.submit(current, result -> completed.add(result.whole() ? "C" : "C failed"));
            assertEquals("R16-Q1 fixture: no queued snapshot wrote while held", writer.writes(), before);
            writer.release();
            city.awaitSaves();
            assertTrue("R16-Q1 the three queued saves are each written whole and each told once, A then B then C, as asked",
                    completed.equals(List.of("A", "B", "C")) && writer.writes() - before == 3
                            && savedAs.get() != null && savedAs.get().whole());
            assertTrue("R16-Q1 the last autosave asked for, C, is the autosave on disk: it reopens with its exact figures, policy, history and map",
                    queueReopens(files, GameFiles.AUTOSAVE_SLOT, current, currentState));
            assertTrue("R16-Q1 the Save As written between the two autosaves reopens with its own exact figures, policy, history and map",
                    queueReopens(files, 10, older, oldState));
            // Written in the order asked, no job is overtaken (SavedTimeline: a ticket is stale only when a later one was written
            // first), so none forks: A, B and C are one timeline with no ancestors and no origin. The stale Save As of R16-Q1's first
            // form is made below as a player makes one in one game: an older generation loaded and saved as another slot.
            DataSave dataA = first.data(), dataB = older.data(), dataC = current.data();
            for (var named : List.of(java.util.Map.entry("A", dataA), java.util.Map.entry("B", dataB), java.util.Map.entry("C", dataC))) {
                SavedTimeline.Origin o = named.getValue().getHistoryOrigin();
                System.out.println("      R16-Q1 " + named.getKey() + ": timeline " + named.getValue().getTimelineId() + ", ancestors "
                        + named.getValue().getTimelineAncestors() + ", origin " + (o == null ? "none" : "through month " + o.throughMonth + " of " + o.timelineId));
            }
            assertTrue("R16-Q1 the Save As, overtaken by neither autosave, makes no branch: it is the autosaves' one timeline, with no ancestors and no origin of its own",
                    java.util.Objects.equals(dataA.getTimelineId(), dataB.getTimelineId())
                            && java.util.Objects.equals(dataB.getTimelineId(), dataC.getTimelineId())
                            && dataB.getTimelineAncestors().isEmpty() && dataC.getTimelineAncestors().isEmpty()
                            && dataB.getHistoryOrigin() == null && dataC.getHistoryOrigin() == null);
            // REV-SVS1 #12: the staleness a player reaches in one game. The city plays a month past B and saves (D); the player loads
            // B, now an older generation of the city, and saves it as slot 8 (E). E must own a branch bounded at B's month, with B's
            // whole history kept with it however B's slot changes later, while the city's own line goes on from D untouched.
            long staleBegan = System.nanoTime();
            quietly(() -> city.simulateMonths(1));
            city.awaitSaves();
            SaveWriter.Job next = city.prepareSaveForChecks(GameFiles.AUTOSAVE_SLOT, "R16 queue D current");
            JsonObject nextState = queueState(city);
            String line = current.data().getTimelineId();
            assertTrue("R16-Q1 the next current save, a month on, continues C's timeline after B's write",
                    next.write().whole() && next.data().getMonth() == month + 1 && java.util.Objects.equals(next.data().getTimelineId(), line));
            Game back = new Game(files);
            quietly(() -> back.loadGameSave(10));
            SaveWriter.Job stale = back.prepareSaveForChecks(STALE_SLOT, "R16 older generation Save As");
            assertTrue("R16-Q1 fixture: the player loads B, a month older than the city's last save, and saves it as slot " + STALE_SLOT,
                    back.getLoadFailure() == null && back.getMonth() == month && stale.write().whole());
            DataSave dataE = stale.data();
            SavedTimeline.Origin origin = dataE.getHistoryOrigin();
            System.out.println("      R16-Q1 E: timeline " + dataE.getTimelineId() + ", ancestors " + dataE.getTimelineAncestors() + ", origin "
                    + (origin == null ? "none" : "through month " + origin.throughMonth + " of " + origin.timelineId));
            assertTrue("R16-Q1 the older generation's Save As owns a separate branch bounded at B's month, the city's line its one ancestor",
                    !java.util.Objects.equals(dataE.getTimelineId(), line)
                            && java.util.Map.of(line, month).equals(dataE.getTimelineAncestors()));
            // B's slot is then saved over by the city a month on: E's native history must not have lived there.
            assertTrue("R16-Q1 fixture: the city saves over B's slot 10 a month on", city.prepareSaveForChecks(10, "R16 current over B").write().whole());
            Path nativeOrigin = origin == null ? files.historyFile(STALE_SLOT).resolveSibling("missing-origin")
                    : files.historyFile(STALE_SLOT).resolveSibling(files.historyFile(STALE_SLOT).getFileName()
                            + ".history-origin." + origin.snapshotHash + ".original");
            boolean ownOrigin = origin != null && origin.throughMonth == month && Files.isRegularFile(nativeOrigin)
                    && origin.snapshotHash.equals(GameFiles.fileHash(nativeOrigin))
                    && java.util.Objects.equals(origin.timelineId, dataE.getTimelineId())
                    && queueHistory(older.history()).equals(queueHistory(new com.google.gson.Gson().fromJson(
                            Files.readString(nativeOrigin), HistorySave.class)));
            assertTrue("R16-Q1 the older generation's Save As, its source slot replaced, reopens with B's exact figures, policy, history and map",
                    queueReopens(files, STALE_SLOT, stale, oldState) && queueHistory(older.history()).equals(queueHistory(stale.history())));
            assertTrue("R16-Q1 ...and keeps its durable complete native origin through B's month, of its own branch, beside its history",
                    ownOrigin);
            assertTrue("R16-Q1 ...and the city's current autosave still reopens as D wrote it",
                    queueReopens(files, GameFiles.AUTOSAVE_SLOT, next, nextState));
            System.out.printf(java.util.Locale.ROOT, "      R16-Q1 section took %.1f s, the older generation's Save As %.1f s of it%n",
                    (System.nanoTime() - sectionBegan) / 1e9, (System.nanoTime() - staleBegan) / 1e9);
        } finally {
            writer.release();
            city.awaitSaves();
            city.getEconomyManager().getTaxPolicy().setPropertyTaxRate(oldRate);
        }
    }

    /** Model readers capture the stock figures, debts and changed policy independently of writer metadata. */
    static JsonObject queueState(Game city) {
        JsonObject state = new com.google.gson.Gson().toJsonTree(ReplayCheck.figuresOf(city)).getAsJsonObject();
        state.addProperty("month", city.getMonth());
        state.addProperty("cityDebt", city.getDebtManager().getDebt().stream().mapToDouble(Debt::getOustandingPrincipal).sum());
        state.addProperty("businessDebt", city.getEconomyManager().getBusinessDebtManager().getLoans().stream()
                .mapToDouble(BusinessDebt::getOutstandingPrincipal).sum());
        state.addProperty("propertyTax", city.getEconomyManager().getTaxPolicy().getPropertyTaxRate());
        return state;
    }

    static JsonObject queueHistory(HistorySave history) {
        JsonObject state = new com.google.gson.Gson().toJsonTree(history).getAsJsonObject();
        for (String metadata : List.of("cityId", "savePairToken", "timelineId", "timelineAncestors")) state.remove(metadata);
        return state;
    }

    static boolean queueReopens(GameFiles files, int slot, SaveWriter.Job snapshot, JsonObject state) throws Exception {
        JsonObject written = parsed(files.saveFile(slot));
        boolean exactFiles = new com.google.gson.Gson().toJsonTree(snapshot.data()).equals(written)
                && Files.isRegularFile(files.mapFile(slot)) && Arrays.equals(snapshot.map(), Files.readAllBytes(files.mapFile(slot)));
        Game reopened = new Game(files);
        quietly(() -> reopened.loadGameSave(slot));
        return exactFiles && reopened.getLoadFailure() == null && state.equals(queueState(reopened))
                && queueHistory(snapshot.history()).equals(queueHistory(reopened.getHistorySave()));
    }

    /**
     * 7c.5: a load, a numbered save, a skip and Quit each wait for an
     * autosave still in the writer. Each case holds the writer, asks for an
     * autosave, and starts a thread that lets it go 300 ms later; the case
     * then runs on this thread. One that did not wait would see the slot
     * before the held autosave, or return before the release. The skip case counts
     * the writes: the held autosave, the skip's before and, since UP6, its end (asked for, not waited
     * for, so the case waits for it); since SVS1 the writer keeps every job, so a skip that did not wait would write all three as well,
     * and its last wait would still return after the release: what shows the wait before its first month is the skip's own "before"
     * autosave, which takes its picture only after the release, with the held autosave on disk.
     */
    static void theWaits(Game city, GameFiles files) throws Exception {
        System.out.println("\n--- the autosave off the clock: a load, a numbered save, a skip and Quit each wait for it ---");

        SaveWriter writer = SaveWriter.shared();
        final long letGoAfterMs = 300;
        AtomicLong releasedAt = new AtomicLong();
        city.awaitSaves();

        // The autosave on disk holds an earlier month than the held one, so the two are told apart by month as well as by name.
        int diskMonth = files.readHeader(GameFiles.AUTOSAVE_SLOT).getMonth();
        quietly(() -> {
            for (int i = 0; i < 3; i++) city.simulateMonths(1);
        });
        assertTrue("fixture: the autosave on disk (month " + diskMonth + ") is earlier than the city (month " + city.getMonth() + ")", diskMonth < city.getMonth());

        /* ---- a load ---- */
        Game fresh = new Game(files);      // built first: its construction is not what is waited on
        releasedAt.set(0);
        writer.hold();
        city.autosave("7c.5 load");
        assertEquals("fixture: the held autosave is not on disk yet", files.readHeader(GameFiles.AUTOSAVE_SLOT).getMonth(), diskMonth);
        Thread letGo = releaseLater(letGoAfterMs, releasedAt);
        fresh.loadGameSave(GameFiles.AUTOSAVE_SLOT);
        long returnedAt = System.nanoTime();
        letGo.join();
        assertTrue("a load straight after an autosave returns after the writer was released", releasedAt.get() != 0 && returnedAt >= releasedAt.get());
        assertEquals("...and loads that autosave: its month", fresh.getMonth(), city.getMonth());
        assertEquals("...its name", files.readHeader(GameFiles.AUTOSAVE_SLOT).getSlotName(), "Autosave - 7c.5 load");
        assertEquals("...with no failure", fresh.getLoadFailure(), null);

        /* ---- a numbered save ---- */
        releasedAt.set(0);
        writer.hold();
        city.autosave("7c.5 numbered");
        assertEquals("fixture: the held autosave is not on disk yet", autosaveName(files), "Autosave - 7c.5 load");
        letGo = releaseLater(letGoAfterMs, releasedAt);
        GameFiles.Result numbered = city.saveGame(4, "7c.5");
        returnedAt = System.nanoTime();
        letGo.join();
        assertTrue("a numbered save returns after the writer was released", releasedAt.get() != 0 && returnedAt >= releasedAt.get());
        assertTrue("...slot 4 is saved", numbered.ok && "7c.5".equals(files.readHeader(4).getSlotName()));
        assertEquals("...and the held autosave is on disk", autosaveName(files), "Autosave - 7c.5 numbered");

        /* ---- a skip ---- */
        // The save clock stands still and a skip's counter starts at its own autosave: no month of the
        // three is due, so the only writes are the held autosave and the skip's own two (UP6: before and at its end).
        // (REV-SVS1 #14) Since SVS1 the skip's last wait alone gives the return after the release and the three writes, so the wait
        // before its first month is seen where it stands: the skip's own autosave, asked for before that month, takes its picture
        // only once the writer was released and the held autosave is on disk.
        long skipBegan = System.nanoTime();
        releasedAt.set(0);
        int writesBefore = writer.writes();
        writer.hold();
        city.autosave("7c.5 skip");
        long[] releasedAtBefore = {-1};
        String[] diskAtBefore = {null};
        city.setSavePicture((slot, token, map) -> {
            if (diskAtBefore[0] == null) {
                releasedAtBefore[0] = releasedAt.get();
                diskAtBefore[0] = autosaveName(files);
            }
            return () -> { };
        });
        letGo = releaseLater(letGoAfterMs, releasedAt);
        try {
            quietly(() -> city.simulateMonths(3));
        } finally {
            city.setSavePicture(null);
        }
        returnedAt = System.nanoTime();
        letGo.join();
        assertTrue("a skip's autosave before its first month is asked for after the writer was released, the held autosave on disk ("
                        + diskAtBefore[0] + ")",
                releasedAtBefore[0] > 0 && "Autosave - 7c.5 skip".equals(diskAtBefore[0]));
        assertTrue("a skip returns after the writer was released", releasedAt.get() != 0 && returnedAt >= releasedAt.get());
        city.awaitSaves();      // the skip's end autosave is asked for, not waited for (UP6)
        assertEquals("...the held autosave and the skip's before and end were all written, each one",
                writer.writes() - writesBefore, 3);
        assertEquals("...and the file holds the skip's end", autosaveName(files), "Autosave - after skipping 3 months");
        System.out.printf(java.util.Locale.ROOT, "      the skip's case took %.1f s%n", (System.nanoTime() - skipBegan) / 1e9);

        /* ---- Quit ---- */
        releasedAt.set(0);
        writer.hold();
        city.autosave("7c.5 before quit");
        letGo = releaseLater(letGoAfterMs, releasedAt);
        city.saveForQuit();
        returnedAt = System.nanoTime();
        letGo.join();
        assertTrue("Quit returns after the writer was released", releasedAt.get() != 0 && returnedAt >= releasedAt.get());
        assertEquals("...and its autosave is on disk", autosaveName(files), "Autosave - on quit");
        assertEquals("...at the city's month", files.readHeader(GameFiles.AUTOSAVE_SLOT).getMonth(), city.getMonth());
    }

    /**
     * 7c.6: a write that fails. The autosave's .tmp - the file GameFiles.write
     * streams into - is a folder with a file in it, which no write can open
     * (a read-only folder would not stop one on Windows). The failure is
     * reported on this thread, the autosave on disk is still the one before,
     * whole, and the next autosave, with the obstacle gone, writes.
     */
    static void aWriteThatFails(Game city, GameFiles files) throws Exception {
        System.out.println("\n--- the autosave off the clock: a write that fails is reported, and the next one writes ---");

        city.awaitSaves();
        Path target = files.saveFile(GameFiles.AUTOSAVE_SLOT);
        Path obstacle = target.resolveSibling(target.getFileName() + ".tmp");
        Files.createDirectories(obstacle);
        Files.writeString(obstacle.resolve("in-the-way.txt"), "a folder with something in it cannot be replaced by a file");
        assertTrue("fixture: the autosave's .tmp is a folder with a file in it", Files.isDirectory(obstacle) && Files.exists(obstacle.resolve("in-the-way.txt")));
        String nameBefore = autosaveName(files);

        java.io.ByteArrayOutputStream captured = new java.io.ByteArrayOutputStream();
        PrintStream real = System.out;
        try {
            System.setOut(new PrintStream(captured, true, java.nio.charset.StandardCharsets.UTF_8));
            city.autosave("7c.6 fails");
            city.awaitSaves();
        } finally {
            System.setOut(real);
        }
        String said = captured.toString(java.nio.charset.StandardCharsets.UTF_8);

        GameFiles.Result result = city.getLastSaveResult();
        assertTrue("the failed write is the last save result, not ok", result != null && !result.ok);
        assertTrue("...naming the autosave file", result != null && target.equals(result.file));
        assertTrue("...and the calling thread said \"Autosave failed:\"", said.contains("Autosave failed:"));
        assertEquals("the autosave on disk is still the one before", autosaveName(files), nameBefore);
        wholeOnDisk("after the failure", city, files);

        try (var walk = Files.walk(obstacle)) {
            walk.sorted(java.util.Comparator.reverseOrder()).forEach(p -> {
                try { Files.deleteIfExists(p); } catch (java.io.IOException ignored) { }
            });
        }
        assertTrue("fixture: the obstacle is gone", !Files.exists(obstacle));

        city.autosave("7c.6 writes");
        city.awaitSaves();
        assertTrue("with the obstacle gone, the next autosave writes", city.getLastSaveResult() != null && city.getLastSaveResult().ok);
        assertEquals("...and the file holds it", autosaveName(files), "Autosave - 7c.6 writes");
        wholeOnDisk("after the next", city, files);
    }

    /**
     * 7c.7: the floor of real time. On the 7c city, with a clock this check
     * moves: after an autosave, 4 * AUTOSAVE_MONTHS months with the clock
     * still write nothing, each due month starting the counter again; with
     * the clock just short of the floor the next due month writes nothing;
     * past it, the next writes exactly one, at its month. Then the real
     * clock, on a young city whose months are fast: five due months in far
     * less than the floor write the first and none after it.
     */
    static void theFloor(Game city, GameFiles files, long[] now) throws Exception {
        System.out.println("\n--- the autosave off the clock: the floor of real time ---");

        SaveWriter writer = SaveWriter.shared();
        city.awaitSaves();
        city.autosave("7c.7 first");
        city.awaitSaves();
        final long base = now[0];      // the clock as the autosave read it: the floor counts from here
        int writesBefore = writer.writes();

        // GLB1-A: a reset of the months counter is not a save. Count captures and successful jobs separately.
        List<String> taken = new java.util.ArrayList<>();
        java.util.Queue<String> released = new java.util.concurrent.ConcurrentLinkedQueue<>();
        city.setSavePicture((slot, token, map) -> {
            taken.add(token);
            return () -> released.add(token);
        });
        boolean eachDueCounted = true, eachStartedAgain = true;
        for (int due = 0; due < 4; due++) {
            for (int i = 0; i < Game.AUTOSAVE_MONTHS; i++) {
                if (i == Game.AUTOSAVE_MONTHS - 1) eachDueCounted &= city.getMonthsUntilAutosave() == 1;
                step(city);
            }
            eachStartedAgain &= city.getMonthsUntilAutosave() == Game.AUTOSAVE_MONTHS;
        }
        city.awaitSaves();
        assertTrue("fixture: each of the " + 4 * Game.AUTOSAVE_MONTHS + " months was counted, the last of each twelve due", eachDueCounted);
        assertEquals("with the clock still, " + 4 * Game.AUTOSAVE_MONTHS + " months write no autosave", writer.writes() - writesBefore, 0);
        assertTrue("...each due month started its counter again, at " + Game.AUTOSAVE_MONTHS, eachStartedAgain);

        now[0] = base + floorNanos() - 1_000_000_000L;
        for (int i = 0; i < Game.AUTOSAVE_MONTHS; i++) step(city);
        city.awaitSaves();
        assertEquals("one second short of the floor, the next due month writes nothing", writer.writes() - writesBefore, 0);
        assertEquals("...and its counter starts again", city.getMonthsUntilAutosave(), Game.AUTOSAVE_MONTHS);

        assertTrue("none of the five skipped autosaves took or released a picture", taken.isEmpty() && released.isEmpty());
        now[0] = base + floorNanos() + 1_000_000_000L;
        for (int i = 0; i < Game.AUTOSAVE_MONTHS; i++) step(city);
        city.awaitSaves();
        city.setSavePicture(null);
        assertEquals("one second past the floor, the next due month writes exactly one", writer.writes() - writesBefore, 1);
        String token = files.readHeader(GameFiles.AUTOSAVE_SLOT).getSavePairToken();
        assertTrue("the only capture and release belong to the written autosave",
                token != null && taken.equals(java.util.List.of(token)) && java.util.List.copyOf(released).equals(taken));
        assertEquals("...at its month", files.readHeader(GameFiles.AUTOSAVE_SLOT).getMonth(), city.getMonth());
        assertEquals("...named for it", autosaveName(files), "Autosave - month " + city.getMonth());

        /* ---- the real clock ---- */
        Path root = TempDirs.create("floorclock");
        try {
            GameFiles youngFiles = new GameFiles(root.resolve("data"), root.resolve("no-legacy"));
            Game young = new Game(youngFiles);
            young.run();
            young.buildStack(template(young, "House"), 10, false);
            int startMonth = young.getMonth();
            int before = writer.writes();

            long began = System.nanoTime();
            for (int i = 0; i < 5 * Game.AUTOSAVE_MONTHS; i++) step(young);
            double seconds = (System.nanoTime() - began) / 1e9;
            young.awaitSaves();

            boolean premise = seconds < SaveWriter.FLOOR_SECONDS;
            System.out.printf("      %d months on the real clock took %.2f s of real time (the floor is %.0f s)%n",
                    5 * Game.AUTOSAVE_MONTHS, seconds, SaveWriter.FLOOR_SECONDS);
            assertTrue("fixture: the five due months came inside one floor of real time"
                    + (premise ? "" : " - they did not, so the count below proves nothing"), premise);
            assertEquals("on the real clock, " + 5 * Game.AUTOSAVE_MONTHS + " months wrote exactly one autosave",
                    writer.writes() - before, premise ? 1 : -1);
            SaveHeader header = youngFiles.readHeader(GameFiles.AUTOSAVE_SLOT);
            assertTrue("...the first due month's, month " + (startMonth + Game.AUTOSAVE_MONTHS) + ", none of the four after it",
                    header != null && header.getMonth() == startMonth + Game.AUTOSAVE_MONTHS);
        } finally {
            cleanUp(root);
        }
    }

    /**
     * The playtest's city, founded and played to `months`, on `files` (a scratch
     * folder): the founding, the first builds, the schools and the advice, as
     * LongPlaytest plays them, with its map made so the save carries one.
     * 7c's fixture, and the one the rest of 7c grows its city with. The
     * playtest's printing is silenced while it plays and restored after.
     */
    static Game grownCity(GameFiles files, int months) {
        PrintStream real = System.out, wasOut = LongPlaytest.out;
        PrintStream quiet = new PrintStream(OutputStream.nullOutputStream());
        LongPlaytest.out = quiet;
        System.setOut(quiet);
        try {
            LongPlaytest.resetTheFloat();
            Game g = new Game(files, LongPlaytest.founding());
            g.run();
            LongPlaytest.childcareWhenNeeded(g);
            g.getDebtManager().setAutopilot(LongPlaytest.AUTOPILOT);
            g.setRolloverMode(LongPlaytest.ROLLOVER);
            g.getCityMap();
            g.setRescueMode(LongPlaytest.RESCUE_AUTO ? TreasuryFund.RescueMode.AUTOMATIC : TreasuryFund.RescueMode.BUTTON);
            g.setFundDial(LongPlaytest.FUND_DIAL);
            LongPlaytest.seedMarket(g, 0);
            LongPlaytest.villageBuild(g, "House", 40);
            LongPlaytest.villageBuild(g, "Convenience Store", 3);
            LongPlaytest.villageBuild(g, "Mixed Farm", 2);
            LongPlaytest.run(g, 3);
            LongPlaytest.villageBuild(g, "House", 20);
            LongPlaytest.run(g, 4);
            LongPlaytest.villageBuild(g, "Convenience Store", 2);
            LongPlaytest.villageBuild(g, "Construction Depot", 1);
            LongPlaytest.run(g, 5);
            LongPlaytest.advise(g);
            LongPlaytest.run(g, 6);
            LongPlaytest.ensureSchools(g);
            // Then the playtest's rhythm: a stretch, the schools seen to, the moves one a month, two months after.
            while (g.getMonth() < months) {
                LongPlaytest.run(g, Math.min(12, Math.max(1, months - g.getMonth())));
                LongPlaytest.ensureSchools(g);
                LongPlaytest.childcareWhenNeeded(g);
                for (int move = 0; move < LongPlaytest.movesPerLook(); move++) {
                    if (LongPlaytest.advise(g) == null) break;
                    LongPlaytest.run(g, 1);
                }
                LongPlaytest.run(g, 2);
            }
            return g;
        } finally {
            LongPlaytest.out = wasOut;
            System.setOut(real);
        }
    }

    /**
     * What Gson would write of an object, as sets of identities: every object
     * in it that someone could still change (a list, a map, an array that is
     * not empty, a model object with a non-final field), each with the path it
     * was first reached by, and every object of a class the walk cannot see
     * into. Two snapshots whose walks share no identity share nothing a month
     * could change.
     *
     * <p>Gson's view of a ham.citybuildersim object is its declared fields up
     * the superclass chain, except static, transient and synthetic ones (a
     * record's are its components: java.lang.Record holds nothing). Not
     * recorded, not descended: null, strings, boxed numbers, enums, classes,
     * empty arrays, Gson's JsonPrimitive and JsonNull, and a model object
     * whose every field is final and holds only such things (a record of
     * numbers). Recorded and descended: arrays (a primitive array recorded and
     * not descended), the JDK's ordinary lists, queues, maps and sets, and
     * Gson's JsonArray and JsonObject. Not recorded but descended: the JDK's
     * immutable collections (List.of, Collections.emptyList). Anything else - an
     * unmodifiable view, Arrays.asList, a subList, a type from outside the
     * model - goes to {@link #opaque}: a view of a live list is exactly the
     * race this hunts, and the fix for it is a copy at the setter.
     */
    static final class Walk {

        /** Every mutable object reached, by identity, with the path it was first reached by. */
        final IdentityHashMap<Object, String> mutable = new IdentityHashMap<>();

        /** Each object of a class the walk cannot see into: its path and its class. */
        final List<String> opaque = new ArrayList<>();

        /** The containers already walked (mutable or not): a cycle, or a shared one, is walked once. */
        private final IdentityHashMap<Object, Boolean> walked = new IdentityHashMap<>();

        /** What isImmutable() has settled for a model object: true while it is being settled, which is how a cycle ends. */
        private final IdentityHashMap<Object, Boolean> settled = new IdentityHashMap<>();

        static Walk of(Object root, String name) {
            Walk walk = new Walk();
            walk.visit(root, name);
            return walk;
        }

        /** The paths, in the first walk, of every mutable object in both: "path (and where the second reached it): class". */
        static List<String> shared(Walk first, Walk second) {
            List<String> paths = new ArrayList<>();
            for (Map.Entry<Object, String> e : first.mutable.entrySet()) {
                String other = second.mutable.get(e.getKey());
                if (other != null) {
                    paths.add(e.getValue() + (other.equals(e.getValue()) ? "" : "  (also " + other + ")")
                            + " : " + e.getKey().getClass().getSimpleName());
                }
            }
            java.util.Collections.sort(paths);
            return paths;
        }

        private static boolean isLeaf(Object o) {
            return o == null || o instanceof String || o instanceof Integer || o instanceof Long
                    || o instanceof Double || o instanceof Float || o instanceof Short || o instanceof Byte
                    || o instanceof Boolean || o instanceof Character || o instanceof BigInteger
                    || o instanceof BigDecimal || o instanceof Enum || o instanceof Class
                    || o instanceof JsonPrimitive || o instanceof JsonNull;
        }

        private static boolean isModel(Class<?> c) {
            return c.getName().startsWith("ham.citybuildersim.");
        }

        /** The JDK's collections that Gson writes and anyone can still change. */
        private static boolean isMutableJdk(Class<?> c) {
            return c == ArrayList.class || c == java.util.LinkedList.class || c == java.util.ArrayDeque.class
                    || c == java.util.HashMap.class || c == java.util.LinkedHashMap.class
                    || c == java.util.TreeMap.class || c == java.util.EnumMap.class
                    || c == java.util.HashSet.class || c == java.util.LinkedHashSet.class
                    || c == java.util.TreeSet.class;
        }

        /** List.of and its kin, and Collections' empty and singleton collections: nobody can change them. */
        private static boolean isImmutableJdk(Class<?> c) {
            String n = c.getName();
            return n.startsWith("java.util.ImmutableCollections$")
                    || n.equals("java.util.Collections$EmptyList") || n.equals("java.util.Collections$EmptyMap")
                    || n.equals("java.util.Collections$EmptySet") || n.equals("java.util.Collections$SingletonList")
                    || n.equals("java.util.Collections$SingletonMap") || n.equals("java.util.Collections$SingletonSet");
        }

        /** Gson's fields of a model object: declared, up the chain, not static, transient or synthetic. */
        private static List<Field> fieldsOf(Class<?> c) {
            List<Field> fields = new ArrayList<>();
            for (Class<?> k = c; k != null && k != Object.class && isModel(k); k = k.getSuperclass()) {
                for (Field f : k.getDeclaredFields()) {
                    int m = f.getModifiers();
                    if (Modifier.isStatic(m) || Modifier.isTransient(m) || f.isSynthetic()) continue;
                    f.setAccessible(true);
                    fields.add(f);
                }
            }
            return fields;
        }

        private static Object get(Field f, Object o) {
            try {
                return f.get(o);
            } catch (IllegalAccessException e) {
                throw new IllegalStateException(f.toString(), e);
            }
        }

        /** True when nobody can change this value: the same test as the walk's, without recording anything. */
        private boolean isImmutable(Object o) {
            if (isLeaf(o)) return true;
            Class<?> c = o.getClass();
            if (c.isArray()) return Array.getLength(o) == 0;
            if (isImmutableJdk(c)) {
                if (o instanceof Map<?, ?> map) {
                    for (Map.Entry<?, ?> e : map.entrySet()) if (!isImmutable(e.getKey()) || !isImmutable(e.getValue())) return false;
                } else {
                    for (Object element : (Iterable<?>) o) if (!isImmutable(element)) return false;
                }
                return true;
            }
            if (!isModel(c)) return false;
            Boolean known = settled.get(o);
            if (known != null) return known;
            settled.put(o, true);
            boolean immutable = true;
            for (Field f : fieldsOf(c)) {
                if (!Modifier.isFinal(f.getModifiers()) || !isImmutable(get(f, o))) { immutable = false; break; }
            }
            settled.put(o, immutable);
            return immutable;
        }

        /** Records `o` under `path`; false when it was reached before (its first path stands, and it is not walked again). */
        private boolean record(Object o, String path) {
            if (walked.put(o, true) != null) return false;
            mutable.put(o, path);
            return true;
        }

        private void visit(Object o, String path) {
            if (isLeaf(o)) return;
            Class<?> c = o.getClass();

            if (c.isArray()) {
                if (Array.getLength(o) == 0 || !record(o, path)) return;
                if (!c.getComponentType().isPrimitive()) {
                    Object[] elements = (Object[]) o;
                    for (int i = 0; i < elements.length; i++) {
                        if (!isLeaf(elements[i])) visit(elements[i], path + "[" + i + "]");
                    }
                }
            } else if (o instanceof JsonArray array) {
                if (!record(o, path)) return;
                int i = 0;
                for (JsonElement element : array) {
                    if (!isLeaf(element)) visit(element, path + "[" + i + "]");
                    i++;
                }
            } else if (o instanceof JsonObject object) {
                if (!record(o, path)) return;
                for (Map.Entry<String, JsonElement> e : object.entrySet()) {
                    if (!isLeaf(e.getValue())) visit(e.getValue(), path + "." + e.getKey());
                }
            } else if (isMutableJdk(c) || isImmutableJdk(c)) {
                if (isMutableJdk(c) ? !record(o, path) : walked.put(o, true) != null) return;
                if (o instanceof Map<?, ?> map) {
                    for (Map.Entry<?, ?> e : map.entrySet()) {
                        if (!isLeaf(e.getKey())) visit(e.getKey(), path + ".key");
                        if (!isLeaf(e.getValue())) visit(e.getValue(), path + "{" + e.getKey() + "}");
                    }
                } else {
                    int i = 0;
                    for (Object element : (Iterable<?>) o) {
                        if (!isLeaf(element)) visit(element, path + "[" + i + "]");
                        i++;
                    }
                }
            } else if (isModel(c)) {
                if (isImmutable(o) || !record(o, path)) return;
                for (Class<?> k = c.getSuperclass(); k != null && k != Object.class; k = k.getSuperclass()) {
                    // java.lang.Record declares no instance field: a record is all in its own components.
                    if (!isModel(k) && k != Record.class) opaque.add(path + " : " + c.getName() + " extends " + k.getName());
                }
                for (Field f : fieldsOf(c)) {
                    Object value = get(f, o);
                    if (!isLeaf(value)) visit(value, path + "." + f.getName());
                }
            } else {
                opaque.add(path + " : " + c.getName());
            }
        }
    }

    /** The autosave as `city` stands now: wholeMonth(which, city, files, city.getMonth()). */
    static void wholeMonth(String which, Game city, GameFiles files) {
        wholeMonth(which, city, files, city.getMonth());
    }

    /**
     * Loads the autosave and plays two single months on (single, so neither
     * writes it again): it carries `month`, its history ends at that month,
     * and after the two its history runs one month at a time to the city's.
     */
    static void wholeMonth(String which, Game city, GameFiles files, int month) {
        Game back = new Game(files);
        back.loadGameSave(GameFiles.AUTOSAVE_SLOT);
        java.util.List<Integer> axis = back.getHistorySave().getMonth();
        assertEquals(which + ": it holds month " + month, back.getMonth(), month);
        assertEquals("...and its history ends at it", axis.isEmpty() ? null : axis.get(axis.size() - 1), month);
        back.simulateMonths(1);
        back.simulateMonths(1);
        axis = back.getHistorySave().getMonth();
        int gaps = 0, twice = 0;
        for (int i = 1; i < axis.size(); i++) {
            int step = axis.get(i) - axis.get(i - 1);
            if (step > 1) gaps++;
            if (step < 1) twice++;
        }
        assertEquals("...two months on, its history ends at the city's", axis.get(axis.size() - 1), back.getMonth());
        assertTrue("...with no month missing (" + gaps + ") and none twice (" + twice + ")", gaps == 0 && twice == 0);
    }

    static void cleanUp(Path root) {
        try (var walk = Files.walk(root)) {
            walk.sorted(java.util.Comparator.reverseOrder()).forEach(p -> {
                try { Files.deleteIfExists(p); } catch (java.io.IOException ignored) { }
            });
        } catch (java.io.IOException ignored) { }
    }
}
