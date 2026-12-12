package ham.citybuildersim;

import java.nio.file.Files;
import java.nio.file.Path;

/**
 * What the game does when something is already broken.
 *
 * Every other harness checks that the game works. This one checks that it fails
 * legibly - which matters more in a shipped build than in development, because
 * the developer has a console and the player has a window that either explains
 * itself or does not.
 *
 * THE BUG THIS WAS WRITTEN FOR
 *
 * A truncated save threw JsonSyntaxException out of loadGame(). That is a
 * RuntimeException, so it went straight through the catch (IOException) sitting
 * right there. readHeader() failed safely and the menu labelled the slot
 * "Empty" - but slotIsEmpty() asks whether the FILE exists, and it did, so the
 * Load button stayed enabled.
 *
 * The player clicked Load on a slot that said Empty, and the game did nothing.
 * No message, no error, no load: the exception reached the FX thread's default
 * handler and a stderr that does not exist in a packaged build.
 */
public class RobustnessCheck {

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

        Path root = TempDirs.create("robustness");
        GameFiles files = new GameFiles(root.resolve("data"), root.resolve("no-legacy"));

        Game game = new Game(files);
        game.run();
        game.buildStack(template(game, "House"), 30, false);
        game.buildStack(template(game, "Convenience Store"), 2, false);
        game.simulateMonths(20);
        assertTrue("a good save to work from", game.saveGame(1, "good").ok);

        String good = Files.readString(files.saveFile(1));

        /* ============ 1. a save cut in half ============ */
        System.out.println("\n--- a save that was cut in half ---");

        Files.createDirectories(files.savesDirectory());
        Files.writeString(files.saveFile(2), good.substring(0, good.length() / 2));

        assertTrue("the file is there", !files.slotIsEmpty(2));
        assertTrue("...and is NOT reported as empty", !files.slotIsEmpty(2));
        assertTrue("...it is reported as unreadable", files.slotIsUnreadable(2));
        assertTrue("...and therefore not loadable", !files.slotIsLoadable(2));

        Game victim = new Game(files);
        String failure = null;
        try {
            victim.loadGameSave(2);
            failure = victim.getLoadFailure();
        } catch (Throwable t) {
            fails++;
            System.out.println("loading a corrupt save THREW: " + t + "  FAIL");
        }

        assertTrue("loading it does not throw", failure != null || fails == 0);
        assertTrue("...it reports a failure instead", failure != null);
        assertEquals("...and nothing was applied", victim.getMonth(), 1);

        /* ============ 2. a file that is not JSON at all ============ */
        System.out.println("\n--- and one that is not a save at all ---");

        Files.writeString(files.saveFile(3), "this is not json, it is a shopping list");

        assertTrue("also unreadable", files.slotIsUnreadable(3));
        assertTrue("also not loadable", !files.slotIsLoadable(3));

        Game victim2 = new Game(files);
        victim2.loadGameSave(3);
        assertTrue("reports a failure", victim2.getLoadFailure() != null);
        assertEquals("nothing applied", victim2.getMonth(), 1);

        /* ============ 3. an empty file, and an empty slot ============ */
        System.out.println("\n--- the edges around empty ---");

        Files.writeString(files.saveFile(4), "");
        assertTrue("a zero-byte file is unreadable, not empty",
                files.slotIsUnreadable(4) && !files.slotIsEmpty(4));

        assertTrue("a slot with no file IS empty", files.slotIsEmpty(5));
        assertTrue("...and is not 'unreadable'", !files.slotIsUnreadable(5));
        assertTrue("...and is not loadable either", !files.slotIsLoadable(5));

        Game victim3 = new Game(files);
        victim3.loadGameSave(5);
        assertEquals("loading an empty slot changes nothing", victim3.getMonth(), 1);

        /* ============ 4. the good save still loads ============ */
        System.out.println("\n--- and none of that broke the good one ---");

        assertTrue("slot 1 is loadable", files.slotIsLoadable(1));

        Game recovered = new Game(files);
        recovered.loadGameSave(1);
        assertEquals("it loaded", recovered.getLoadFailure(), null);
        assertTrue("with the city in it", recovered.getMonth() > 1);
        assertTrue("...and its people", recovered.getPopulationManager().getPopulation() > 0);

        // The corrupt files are still on disk. Nothing deleted a player's file
        // just because it could not read it - it might be recoverable by hand,
        // and it is not the game's to throw away.
        assertTrue("the damaged files were not deleted",
                Files.exists(files.saveFile(2)) && Files.exists(files.saveFile(3)));

        /* ============ 5. a save from a newer build ============ */
        System.out.println("\n--- and one from the future ---");

        Files.writeString(files.saveFile(6), good.replace(
                "\"saveFormat\": " + GameVersion.SAVE_FORMAT,
                "\"saveFormat\": " + (GameVersion.SAVE_FORMAT + 5)));

        assertTrue("it reads as a file", !files.slotIsEmpty(6));
        assertTrue("...its header parses fine", files.readHeader(6) != null);
        assertTrue("...but it is not loadable", !files.slotIsLoadable(6));

        Game future = new Game(files);
        future.loadGameSave(6);
        assertTrue("and the loader says why", future.getLoadFailure() != null);
        assertEquals("nothing applied", future.getMonth(), 1);

        /* ============ 5b. a save from an OLDER build ============ */
        System.out.println("\n--- and one from the past, which is the common case ---");

        /*
         * The direction nothing was testing.
         *
         * Every pass adds fields to the save, and every one of them has to have
         * a sensible value when an older file simply doesn't contain it. That
         * is not automatic: Gson can construct an object without running its
         * field initializers, in which case a "-1 means absent" sentinel
         * silently arrives as 0 - and 0 is a legal workforce, so the city would
         * come back with nobody working and every fill rate at zero. It happens
         * to work here; this is what keeps it working.
         *
         * Built by stripping the newest fields out of a real save rather than
         * by checking in an old file, so it keeps testing the current loader
         * against the current save rather than against a fossil.
         */
        /*
         * ...AND SINCE THE SECTOR TEMPLATE (2026-09-11) "older" STOPS AT 21.
         * Jerus: "clean break." A save from before the sectors carries five
         * handlers' arrays and nothing this build can read a sector out of,
         * so it is refused with a sentence rather than loaded as a city with
         * seven empty businesses. That direction is tested first, below;
         * the older-but-readable case is a format-21 file with the optional
         * fields stripped, which is what a save from an earlier build of
         * this era looks like.
         */
        com.google.gson.JsonObject before =
                com.google.gson.JsonParser.parseString(good).getAsJsonObject();
        /*
         * ...SINCE 0.7.108 THE FLOOR, GameVersion.OLDEST_LOADABLE_FORMAT, 21
         * today: one check for the sectors' break and for any format a later
         * bump retires, its reason the build that saved the city
         * (GameVersion.noLongerReadable()). SaveFileCheck's last section holds
         * the refusal itself: the words, and the folder byte for byte.
         */
        before.addProperty("saveFormat", GameVersion.OLDEST_LOADABLE_FORMAT - 1);
        Files.writeString(files.saveFile(9), before.toString());

        assertTrue("a save older than this build loads reads as a file", !files.slotIsEmpty(9));
        assertTrue("...its header parses fine", files.readHeader(9) != null);
        assertTrue("...and it says so", files.readHeader(9).isNoLongerReadable());
        assertTrue("...but it is not loadable", !files.slotIsLoadable(9));
        Game fossil = new Game(files);
        fossil.loadGameSave(9);
        assertTrue("and the loader refuses it with a reason", fossil.getLoadFailure() != null
                && fossil.getLoadFailure().contains("can no longer read"));
        assertEquals("nothing applied", fossil.getMonth(), 1);

        com.google.gson.JsonObject old4 =
                com.google.gson.JsonParser.parseString(good).getAsJsonObject();

        for (String field : new String[] {
                "workforce", "subsidyPaid", "householdStatement", "restructureCounts",
                "blockedMonths", "landMarketPrices", "notices", "outwardInvestment" }) {
            old4.remove(field);
        }
        old4.addProperty("saveFormat", GameVersion.OLDEST_LOADABLE_FORMAT);

        Files.writeString(files.saveFile(7), old4.toString());

        assertTrue("an older save is loadable", files.slotIsLoadable(7));

        Game older = new Game(files);
        older.loadGameSave(7);

        assertEquals("it loads without complaint", older.getLoadFailure(), null);
        assertTrue("with its city", older.getMonth() > 1);
        assertTrue("...and its people", older.getPopulationManager().getPopulation() > 0);

        // The specific trap: a missing sentinel arriving as 0 rather than -1.
        assertTrue("a missing workforce is recomputed, not left at zero",
                older.getPopulationManager().getWorkforce() > 0);
        assertEquals("...to half the population, which is the documented fallback",
                older.getPopulationManager().getWorkforce(),
                (long) (older.getPopulationManager().getPopulation() * .5));

        // A statement rebuilt rather than restored is allowed to differ from
        // the one the old save was taken with - that is the bug those saves
        // already had. What is not allowed is for it to be empty or absurd.
        assertTrue("its income statement is rebuilt, not blank", older.getIncome() > 0);

        older.simulateMonths(3);
        assertTrue("and it keeps running", older.getPopulationManager().getPopulation() > 0);

        /* ============ 5c. a city whose numbers have overflowed ============ */
        System.out.println("\n--- and a city that has run out of double ---");

        /*
         * Gson refuses to serialise NaN or Infinity - it throws rather than
         * writing them - and that throw used to escape Game.save() entirely.
         * One overflowed number anywhere in the city took the whole process
         * down, from the AUTOSAVE, in the middle of a skip, where the player is
         * not even looking. The city itself was still perfectly playable; it
         * just could not be written down.
         *
         * Found by the long playtest. An insolvent city rolls its emergency
         * T-Bills at 25% every four months, which is exponential, so a few
         * centuries of it leaves what a double can hold. The spiral is a
         * separate, open design question. This is not one: whatever state the
         * city reaches, failing to save is a message, not a crash.
         */
        Game overflowed = new Game(files);
        overflowed.run();
        overflowed.buildStack(template(overflowed, "House"), 30, false);
        overflowed.simulateMonths(6);

        assertTrue("a healthy city saves fine", overflowed.saveGame(8, "before").ok);

        overflowed.subtractCash(Double.MAX_VALUE);
        overflowed.subtractCash(Double.MAX_VALUE);

        GameFiles.Result overflowResult = null;
        try {
            overflowResult = overflowed.saveGame(9, "overflowed");
        } catch (Throwable t) {
            fails++;
            System.out.println("saving an overflowed city THREW: " + t + "  FAIL");
        }

        assertTrue("saving it does not throw", overflowResult != null);
        assertTrue("...it reports a failure instead",
                overflowResult != null && !overflowResult.ok);
        assertTrue("...and names the field, so the log is a bug report",
                overflowResult != null && overflowResult.error != null
                        && overflowResult.error.contains("cash"));

        // The two things that matter after a failed save: the game is still
        // running, and the last good save is still there.
        overflowed.simulateMonths(1);
        assertTrue("the game is still alive afterwards", overflowed.getMonth() > 1);
        assertTrue("...and the earlier good save is untouched", files.slotIsLoadable(8));

        Game beforeOverflow = new Game(files);
        beforeOverflow.loadGameSave(8);
        assertEquals("...and still loads", beforeOverflow.getLoadFailure(), null);

        /* ============ 5d. a parameter that used to do nothing ============ */
        System.out.println("\n--- buildStack's noConstruction flag (backlog item 24) ---");

        /*
         * buildStack() has always taken this flag and processBuildOrder() always
         * ignored it, hardcoding false. Nothing passed true, so nothing broke -
         * and that is what made it worth wiring rather than leaving: the first
         * caller to trust it would have got a queued building, no error, and no
         * way to tell.
         *
         * The two orders below are identical except for the flag, so anything
         * that differs is the flag doing its job.
         */
        Game flagged = new Game(files);
        flagged.run();
        flagged.getLandManager().setOwnedSqFt(4_000_000);

        BuildingsTemplate house = template(flagged, "House");
        ham.citybuildersim.sectors.Construction crew = flagged.getSectors().construction();

        long standingBefore = flagged.getBuildingManager().getQuantity(house.getId());
        double crewBacklogBefore = crew.getBacklogPoints();
        double crewUnearnedBefore = crew.getUnearnedRevenue();
        double cashBefore = flagged.getCash();

        flagged.buildStack(house, 10, true);

        assertTrue("an instant build is standing the same month",
                flagged.getBuildingManager().getQuantity(house.getId())
                        == standingBefore + 10);
        assertTrue("...and nothing was put in the construction queue",
                Math.abs(crew.getBacklogPoints() - crewBacklogBefore) < 1e-9);
        assertTrue("...and the crews were not paid for work they did not do",
                Math.abs(crew.getUnearnedRevenue() - crewUnearnedBefore) < 1e-9);
        assertTrue("...and it cost the cash price and no materials",
                Math.abs((cashBefore - flagged.getCash())
                        - house.getCashCost() * 10) < 1e-9);

        // The ordinary order, for contrast: queued, not standing.
        long standingNow = flagged.getBuildingManager().getQuantity(house.getId());
        flagged.buildStack(house, 10, false);

        assertTrue("an ordinary order is NOT standing yet",
                flagged.getBuildingManager().getQuantity(house.getId()) == standingNow);
        assertTrue("...and it did go into the queue",
                crew.getBacklogPoints() > crewBacklogBefore);

        // And the flag does not skip the checks - land is still land.
        flagged.getLandManager().setOwnedSqFt(flagged.getLandManager().getAllocatedSqFt());
        assertTrue("an instant build still needs somewhere to stand",
                flagged.buildStack(house, 10, true) == Game.BuildResult.NO_LAND);

        /* ============ 6. the log ============ */
        System.out.println("\n--- the log ---");

        Path logRoot = TempDirs.create("logcheck");
        GameFiles logFiles = new GameFiles(logRoot.resolve("data"),
                logRoot.resolve("no-legacy"));

        // Not started here - GameLog replaces System.out process-wide, and a
        // test that redirects the streams it is printing its own results to is
        // a test that cannot report a failure. What CAN be checked is the file
        // layout it will use and that its helpers never throw - and since
        // 0.7.50 the file past its cap, on a sink of the check's own (below).
        assertEquals("the log lives beside the saves",
                logFiles.getDirectory().resolve(GameLog.LOG_FILE).getParent(),
                logFiles.getDirectory());
        assertTrue("the previous run's log has its own name",
                !GameLog.LOG_FILE.equals(GameLog.PREVIOUS_LOG_FILE));

        // failure() with a null cause must not become a second crash inside the
        // crash handler, which is the worst possible place for one.
        GameLog.failure("a deliberate test entry, with no exception", null);
        GameLog.failure("a deliberate test entry, with one",
                new IllegalStateException("expected - this is the robustness check"));
        GameLog.note("if these three lines are the last thing in a log, "
                + "RobustnessCheck wrote them");
        System.out.printf("%-58s %s%n", "logging helpers survive a null cause", "OK");

        /*
         * PAST THE CAP (0.7.50). Jerus's game froze after its log had reached
         * the cap, throwing on every frame, and the file showed none of it. A
         * sink over memory behind a 100-byte cap: ordinary output stops there,
         * and a failure still goes in - once for its first lines - until
         * GameLog.FAILURE_BYTES more have gone in.
         */
        java.nio.charset.Charset utf8 = java.nio.charset.StandardCharsets.UTF_8;
        java.io.ByteArrayOutputStream file = new java.io.ByteArrayOutputStream();
        GameLog.Sink sink = new GameLog.Sink(file, GameLog.FAILURE_BYTES);
        java.io.PrintStream tee = new java.io.PrintStream(new GameLog.TeeStream(
                GameLog.Console.start(java.io.OutputStream.nullOutputStream(), "robustness-console", GameLog.CONSOLE_ROOM),
                sink, 100), true, utf8);
        tee.print("x".repeat(150));
        int atCap = file.size();
        tee.println("ordinary output past the cap");
        String said = file.toString(utf8);
        assertTrue("fixture: 150 bytes behind a 100-byte cap reach it", sink.capped() && atCap > 150);
        assertTrue("past the cap, ordinary output is not written", file.size() == atCap);
        assertTrue("...and the file says where it stopped, once", said.contains("log size limit reached")
                && said.indexOf("log size limit reached") == said.lastIndexOf("log size limit reached"));

        String context = "Uncaught exception on thread \"JavaFX Application Thread\"";
        RuntimeException[] frames = new RuntimeException[10_000];
        for (int k = 0; k < frames.length; k++) frames[k] = new IndexOutOfBoundsException("Index -1 out of bounds for length 2");
        int beforeFailures = file.size(), wentIn = 0;
        for (RuntimeException e : frames) {
            if (sink.failure(GameLog.firstLines(context, e), GameLog.entry("00:03:02", context, e))) wentIn++;
        }
        assertEquals("a failure thrown on each of 10,000 frames goes in once", wentIn, 1);
        assertEquals("...whole, as failure() prints it", file.size() - beforeFailures,
                GameLog.entry("00:03:02", context, frames[0]).getBytes(utf8).length);
        RuntimeException other = new IllegalStateException("a different failure");
        assertTrue("a different failure past the cap goes in as well",
                sink.failure(GameLog.firstLines(context, other), GameLog.entry("00:03:03", context, other)));

        int distinct = 0;
        while (distinct < 100_000 && sink.failure(GameLog.firstLines(context, new IllegalStateException("number " + distinct)),
                GameLog.entry("00:03:04", context, new IllegalStateException("number " + distinct)))) distinct++;
        String all = file.toString(utf8);
        int usedUp = all.indexOf("are used up");
        assertTrue("fixture: distinct failures fill the room: " + distinct + " of them", distinct > 10 && usedUp > 0);
        assertTrue("...and no more than GameLog.FAILURE_BYTES of failures go in past the cap",
                all.substring(atCap, all.lastIndexOf('\n', usedUp)).getBytes(utf8).length <= GameLog.FAILURE_BYTES);
        int closed = file.size();
        sink.failure(GameLog.firstLines(context, new IllegalStateException("after")), "after");
        tee.println("nor ordinary output");
        assertTrue("...after which the file takes nothing more", file.size() == closed);

        /*
         * THE CONSOLE NEVER STOPS THE GAME (FRZ2). 0.9.317 froze run from
         * NetBeans with its JavaFX thread in println, writing through the
         * console half into an Output window that had stopped reading. Here
         * a console whose write never returns, behind a 1,000-byte room: the
         * game's thread prints far past it and goes on, the file has every
         * line and says once that the console lost some. Then a console that
         * reads again: what it held, in order, and once where the gap is.
         */
        System.out.println("\n--- the console never stops the game (FRZ2) ---");
        java.util.concurrent.CountDownLatch entered = new java.util.concurrent.CountDownLatch(1);
        java.util.concurrent.CountDownLatch never = new java.util.concurrent.CountDownLatch(1);
        Thread[] stuckIn = new Thread[1];
        java.io.OutputStream stuck = new java.io.OutputStream() {
            @Override public void write(int b) { write(new byte[] { (byte) b }, 0, 1); }
            @Override public void write(byte[] b, int off, int len) {
                stuckIn[0] = Thread.currentThread();
                entered.countDown();
                waitFor(never);
            }
        };
        java.io.ByteArrayOutputStream stuckFile = new java.io.ByteArrayOutputStream();
        GameLog.Console stuckConsole = GameLog.Console.start(stuck, "robustness-console-stuck", 1_000);
        java.io.PrintStream gamePrints = new java.io.PrintStream(new GameLog.TeeStream(stuckConsole,
                new GameLog.Sink(stuckFile, GameLog.FAILURE_BYTES), 1_000_000), true, utf8);
        int lines = 5_000;
        Thread gameThread = new Thread(() -> {
            for (int k = 0; k < lines; k++) gamePrints.println("month " + k + " of the report");
        }, "robustness-game");
        gameThread.start();
        gameThread.join(60_000);    // a guard against a hang, not a measure: the thread either finished or is stuck
        boolean ranOn = !gameThread.isAlive();
        assertTrue("fixture: the console's write is entered and never returns",
                entered.await(30, java.util.concurrent.TimeUnit.SECONDS) && never.getCount() == 1);
        assertTrue("the game's thread prints 5,000 lines past the console's room and goes on", ranOn);
        assertTrue("...the stuck write is on the console's own thread, not the game's",
                stuckIn[0] == stuckConsole.thread() && stuckIn[0] != gameThread);
        assertTrue("...a daemon, so it never holds the game open at its exit", stuckConsole.thread().isDaemon());
        assertTrue("...and holds no more than its room meanwhile", stuckConsole.held() <= 1_000);
        String stuckSaid = stuckFile.toString(utf8);
        assertEquals("the file has every line, written on the game's thread",
                stuckSaid.split("of the report", -1).length - 1, lines);
        assertEquals("...and says once that the console lost lines",
                stuckSaid.split(java.util.regex.Pattern.quote(GameLog.TeeStream.DROPPING), -1).length - 1, 1);
        never.countDown();

        java.util.concurrent.CountDownLatch open = new java.util.concurrent.CountDownLatch(1);
        java.io.ByteArrayOutputStream heard = new java.io.ByteArrayOutputStream();
        java.io.OutputStream slow = new java.io.OutputStream() {
            @Override public void write(int b) { write(new byte[] { (byte) b }, 0, 1); }
            @Override public void write(byte[] b, int off, int len) {
                waitFor(open);
                heard.write(b, off, len);
            }
        };
        GameLog.Console slowConsole = GameLog.Console.start(slow, "robustness-console-slow", 4_000);
        java.io.PrintStream back = new java.io.PrintStream(new GameLog.TeeStream(slowConsole,
                new GameLog.Sink(new java.io.ByteArrayOutputStream(), GameLog.FAILURE_BYTES), 1_000_000), true, utf8);
        int sent = 500;
        boolean idle = false;
        if (ranOn) {    // on this thread only once the game's thread is known not to wait
            for (int k = 0; k < sent; k++) back.println("line " + k);
            open.countDown();
            idle = slowConsole.awaitIdle(30_000);
            back.println("after the gap");
            idle &= slowConsole.awaitIdle(30_000);
        }
        String[] got = heard.toString(utf8).split("\\R");
        int held = 0;
        while (held < got.length && got[held].equals("line " + held)) held++;
        assertTrue("fixture: the console reads again and prints all it holds", idle && held > 10 && held < sent);
        assertTrue("a console that reads again is sent what it held, in order, from the first line", held > 10);
        assertEquals("...then, once, on a line of its own where the gap is, how many lines it lost there",
                held < got.length ? got[held] : "(nothing)", GameLog.Console.DROPPED + (sent - held));
        assertEquals("...then the lines after the gap, and nothing else",
                java.util.Arrays.asList(got).subList(Math.min(held + 1, got.length), got.length), java.util.List.of("after the gap"));

        // REV-FRZ2 1: empty and tiny writes to a console that never reads hold no more than its room, in lines as in bytes.
        java.util.concurrent.CountDownLatch shut = new java.util.concurrent.CountDownLatch(1);
        java.io.OutputStream deaf = new java.io.OutputStream() {
            @Override public void write(int b) { waitFor(shut); }
            @Override public void write(byte[] b, int off, int len) { waitFor(shut); }
        };
        long tinyRoom = 1_000;
        GameLog.Console tinyConsole = GameLog.Console.start(deaf, "robustness-console-tiny", tinyRoom);
        GameLog.TeeStream tiny = new GameLog.TeeStream(tinyConsole,
                new GameLog.Sink(new java.io.ByteArrayOutputStream(), GameLog.FAILURE_BYTES), 1_000_000);
        int writes = 100_000;
        Thread tinyGame = new Thread(() -> {
            byte[] none = new byte[0], x = { 'x' }, end = { '\n' };
            for (int k = 0; k < writes; k++) tiny.write(none, 0, 0);
            for (int k = 0; k < writes; k++) tiny.write(x, 0, 1);
            for (int k = 0; k < writes; k++) tiny.write(end, 0, 1);
        }, "robustness-game-tiny");
        tinyGame.start();
        tinyGame.join(60_000);    // a guard against a hang, not a measure
        assertTrue("fixture: 100,000 empty writes, 100,000 of one byte and no line's end, then 100,000 line ends, to a console that never reads",
                !tinyGame.isAlive());
        assertTrue("...it holds no more lines than its room has for (REV-FRZ2): " + tinyConsole.queued() + " queued, at most "
                + tinyRoom / GameLog.CONSOLE_LINE_COST, tinyConsole.queued() <= tinyRoom / GameLog.CONSOLE_LINE_COST);
        assertTrue("...and no more than its room in all", tinyConsole.held() <= tinyRoom);
        shut.countDown();

        // REV-FRZ2 2: a line reaches the console whole or not at all, however the writes cut it and wherever the room runs out.
        java.util.concurrent.CountDownLatch let = new java.util.concurrent.CountDownLatch(1);
        java.io.ByteArrayOutputStream printed = new java.io.ByteArrayOutputStream();
        java.io.OutputStream behind = new java.io.OutputStream() {
            @Override public void write(int b) { write(new byte[] { (byte) b }, 0, 1); }
            @Override public void write(byte[] b, int off, int len) {
                waitFor(let);
                printed.write(b, off, len);
            }
        };
        java.io.ByteArrayOutputStream cutFile = new java.io.ByteArrayOutputStream();
        GameLog.Console cutConsole = GameLog.Console.start(behind, "robustness-console-cut", 30_000);
        GameLog.TeeStream cutTee = new GameLog.TeeStream(cutConsole, new GameLog.Sink(cutFile, GameLog.FAILURE_BYTES), 1_000_000);
        java.util.List<Long> writeEnds = new java.util.ArrayList<>();
        long[] at = { 0 };
        java.io.OutputStream counted = new java.io.OutputStream() {    // the writes as the PrintStream cuts them, passed on as they come
            @Override public void write(int b) { write(new byte[] { (byte) b }, 0, 1); }
            @Override public void write(byte[] b, int off, int len) {
                cutTee.write(b, off, len);
                at[0] += len;
                writeEnds.add(at[0]);
            }
        };
        java.io.PrintStream cut = new java.io.PrintStream(counted, true, utf8);
        String xs = "x".repeat(50), ys = "y".repeat(20_000), zs = "z".repeat(2_500);
        int manyLines = 600, manyWidth = 30;    // "many 000: " and 19 w's, and the line's end
        String[] manyAt = new String[manyLines];
        for (int j = 0; j < manyLines; j++) manyAt[j] = String.format("many %03d: %s", j, "w".repeat(19));
        long manyFrom = -1, firstCut = -1;
        boolean cutIdle = false;
        if (ranOn) {
            for (int k = 0; k < 10; k++) cut.println("row " + k + ": " + xs);
            manyFrom = at[0];
            cut.println(String.join("\n", manyAt));
            for (long e : writeEnds) if (e > manyFrom) { firstCut = e - manyFrom; break; }
            cut.println(ys);
            cut.println(zs);
            for (int k = 10; k < 200; k++) cut.println("row " + k + ": " + xs);
            let.countDown();
            cutIdle = cutConsole.awaitIdle(30_000);
            cut.println("after the gap");
            cutIdle &= cutConsole.awaitIdle(30_000);
        }
        java.util.Set<String> whole = new java.util.HashSet<>(java.util.Arrays.asList(manyAt));
        for (int k = 0; k < 200; k++) whole.add("row " + k + ": " + xs);
        whole.addAll(java.util.List.of(ys, zs, "after the gap"));
        int sentBefore = 200 + manyLines + 2;
        java.util.List<String> cutLines = java.util.Arrays.asList(printed.toString(utf8).split("\\R"));
        java.util.List<String> cutShort = cutLines.stream().filter(l -> !whole.contains(l) && !l.startsWith(GameLog.Console.DROPPED)).toList();
        java.util.List<String> manyGot = cutLines.stream().filter(l -> l.startsWith("many ")).toList();
        long wholeBefore = cutLines.stream().filter(l -> whole.contains(l) && !l.equals("after the gap")).count();
        assertTrue("fixture: the console reads again and prints all it holds", cutIdle);
        assertTrue("fixture: the 600-line println reached the console in more than one write, the first ending inside a line, at byte " + firstCut,
                firstCut > 0 && firstCut < (long) manyLines * manyWidth && firstCut % manyWidth != 0);
        assertTrue("every line the console printed is whole: none cut where a write ended or the room ran out (REV-FRZ2): "
                + cutShort.size() + " cut" + (cutShort.isEmpty() ? "" : ", the first " + cutShort.get(0).length() + " characters long"), cutShort.isEmpty());
        assertTrue("...the 600 lines arrive in order, each whole, past the write's cut, until the room ran out: " + manyGot.size(),
                manyGot.equals(java.util.Arrays.asList(manyAt).subList(0, manyGot.size()))
                && (long) manyGot.size() * manyWidth > firstCut && manyGot.size() < manyLines);
        assertEquals("...then, once, on a line of its own, how many lines it lost, and the line after the gap",
                cutLines.size() >= 2 ? cutLines.subList(cutLines.size() - 2, cutLines.size()) : cutLines,
                java.util.List.of(GameLog.Console.DROPPED + (sentBefore - wholeBefore), "after the gap"));
        java.util.List<String> fileLines = java.util.Arrays.asList(cutFile.toString(utf8).split("\\R"));
        assertTrue("the file has every line, each whole, and nothing else but its notice",
                fileLines.stream().filter(whole::contains).count() == sentBefore + 1
                && fileLines.stream().allMatch(l -> whole.contains(l) || l.equals(GameLog.TeeStream.DROPPING)));
        assertEquals("...which is a line of its own, said once", fileLines.stream().filter(l -> l.equals(GameLog.TeeStream.DROPPING)).count(), 1L);

        // REV-FRZ2-r2 1: a write far past the room with no line end is measured before it is copied, and a part waiting counts.
        GameLog.Console bigConsole = GameLog.Console.start(java.io.OutputStream.nullOutputStream(), "robustness-console-big", 1_000);
        byte[] big = new byte[10_000_000];
        java.util.Arrays.fill(big, (byte) 'b');
        com.sun.management.ThreadMXBean threads = (com.sun.management.ThreadMXBean) java.lang.management.ManagementFactory.getThreadMXBean();
        long me = Thread.currentThread().threadId();
        long takenBefore = threads.getThreadAllocatedBytes(me);
        bigConsole.offer(big, 0, big.length);
        long taken = threads.getThreadAllocatedBytes(me) - takenBefore;
        assertTrue("one write of 10,000,000 bytes and no line end, to a console with room for 1,000, takes no memory past its room (REV-FRZ2-r2): "
                + taken + " bytes", taken >= 0 && taken < 100_000);
        bigConsole.offer(new byte[] { '\n' }, 0, 1);
        byte[] part = "p".repeat(900).getBytes(utf8);
        bigConsole.offer(part, 0, part.length);
        assertTrue("...and the next line's first 900 bytes, waiting for its end, count in what it holds: " + bigConsole.held(),
                bigConsole.held() >= 900 && bigConsole.held() <= 1_000);

        // REV-FRZ2-r2 2: the other stream's write waits while the notice goes in, so no part of a line of its own shares the notice's line.
        java.io.ByteArrayOutputStream bothFile = new java.io.ByteArrayOutputStream();
        GameLog.Sink both = new GameLog.Sink(bothFile, GameLog.FAILURE_BYTES);
        GameLog.TeeStream outHalf = new GameLog.TeeStream(
                GameLog.Console.start(java.io.OutputStream.nullOutputStream(), "robustness-console-both-out", 100), both, 1_000_000);
        GameLog.TeeStream errHalf = new GameLog.TeeStream(
                GameLog.Console.start(java.io.OutputStream.nullOutputStream(), "robustness-console-both-err", 1_000), both, 1_000_000);
        byte[] fragment = "a part of a line".getBytes(utf8);
        Thread[] otherStream = new Thread[1];
        outHalf.beforeDropping = () -> {
            otherStream[0] = new Thread(() -> errHalf.write(fragment, 0, fragment.length), "robustness-other-stream");
            otherStream[0].start();
            long until = System.nanoTime() + 30_000_000_000L;    // a guard against a hang: it either waits on the lock or has written
            while (otherStream[0].getState() != Thread.State.BLOCKED && otherStream[0].getState() != Thread.State.TERMINATED
                    && System.nanoTime() < until) java.util.concurrent.locks.LockSupport.parkNanos(1_000_000);
        };
        String wide = "t".repeat(200);
        byte[] wideLine = (wide + "\n").getBytes(utf8);
        outHalf.write(wideLine, 0, wideLine.length);
        if (otherStream[0] != null) otherStream[0].join(30_000);
        assertTrue("fixture: the other stream writes a part of a line while the notice is going in", otherStream[0] != null && !otherStream[0].isAlive());
        assertEquals("the notice is a line of its own though the other stream wrote meanwhile: its part waited for the notice (REV-FRZ2-r2)",
                java.util.Arrays.asList(bothFile.toString(utf8).split("\\R", -1)),
                java.util.List.of(wide, GameLog.TeeStream.DROPPING, "a part of a line"));

        // REV-FRZ2-r2 4: at the exit, a gap still unsaid is said before the last part of a line.
        java.util.concurrent.CountDownLatch release = new java.util.concurrent.CountDownLatch(1);
        java.io.ByteArrayOutputStream tailHeard = new java.io.ByteArrayOutputStream();
        java.io.OutputStream holding = new java.io.OutputStream() {
            @Override public void write(int b) { write(new byte[] { (byte) b }, 0, 1); }
            @Override public void write(byte[] b, int off, int len) {
                waitFor(release);
                tailHeard.write(b, off, len);
            }
        };
        GameLog.Console tailConsole = GameLog.Console.start(holding, "robustness-console-tail", 1_000);
        int rows = 30;
        for (int k = 0; k < rows; k++) {
            byte[] row = ("tail row " + k + "\n").getBytes(utf8);
            tailConsole.offer(row, 0, row.length);
        }
        release.countDown();
        boolean tailIdle = tailConsole.awaitIdle(30_000);
        byte[] lastWords = "the last words".getBytes(utf8);
        tailConsole.offer(lastWords, 0, lastWords.length);
        tailConsole.finish();
        tailIdle &= tailConsole.awaitIdle(30_000);
        String[] tailGot = tailHeard.toString(utf8).split("\\R");
        int tailKept = 0;
        while (tailKept < tailGot.length && tailGot[tailKept].equals("tail row " + tailKept)) tailKept++;
        assertTrue("fixture: the console lost lines and prints all it holds", tailIdle && tailKept > 0 && tailKept < rows);
        assertEquals("at the exit the console is told of its gap, then sent the last part of a line, which no line end queued (REV-FRZ2-r2)",
                java.util.Arrays.asList(tailGot).subList(Math.min(tailKept, tailGot.length), tailGot.length),
                java.util.List.of(GameLog.Console.DROPPED + (rows - tailKept), "the last words"));

        cleanUp(root);
        cleanUp(logRoot);

        System.out.println(fails == 0 ? "\nAll checks passed." : "\n" + fails + " FAILED");
        System.exit(fails == 0 ? 0 : 1);
    }

    /** Waits on the latch however often it is interrupted: a fake console's write, returning only when the check lets it (FRZ2). */
    static void waitFor(java.util.concurrent.CountDownLatch latch) {
        while (true) {
            try {
                latch.await();
                return;
            } catch (InterruptedException ignored) {
                // a fake console's write does not end early
            }
        }
    }

    static void cleanUp(Path root) {
        try (var walk = Files.walk(root)) {
            walk.sorted(java.util.Comparator.reverseOrder()).forEach(p -> {
                try { Files.deleteIfExists(p); } catch (java.io.IOException ignored) { }
            });
        } catch (java.io.IOException ignored) { }
    }
}
