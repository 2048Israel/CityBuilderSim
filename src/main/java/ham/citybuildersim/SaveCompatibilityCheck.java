package ham.citybuildersim;

import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.OutputStream;
import java.io.PrintStream;
import java.nio.channels.FileChannel;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardOpenOption;
import java.nio.file.attribute.PosixFilePermission;
import java.security.MessageDigest;
import java.security.DigestOutputStream;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HexFormat;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ConcurrentMap;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicReference;
import java.util.concurrent.atomic.AtomicLong;
import java.util.concurrent.locks.ReentrantLock;
import java.util.zip.GZIPInputStream;
import java.util.zip.GZIPOutputStream;

/**
 * Native cities carried across save formats, and failures that must leave a running city alone.
 * WHY: a Gson round trip in today's classes cannot prove that yesterday's keys survive conversion.
 * --capture writes a release's unedited scratch bytes for the publisher.
 */
public final class SaveCompatibilityCheck {
    private static int fails;
    private static boolean oldHeadersAvoidFullConversion;
    /** Only the newest readable pair runs months; older pairs keep a constant-cost load check. */
    private static final int CONTINUATION_MONTHS = 3;
    /** A grown native fixture has ten years of real monthly history, without a long-playtest-sized payload. */
    private static final int GROWN_MONTH = 120;

    private SaveCompatibilityCheck() { }

    private static void check(String label, boolean passed) {
        System.out.println("SAVE1 " + label + (passed ? " OK" : " FAIL"));
        if (!passed) fails++;
    }

    public static void main(String[] args) throws Exception {
        if (args.length == 2 && args[0].equals("--capture")) {
            capture(Path.of(args[1]));
            return;
        }
        System.exit(checks() ? 0 : 1);
    }

    /** Registered by AllChecks; native capture is a separate publisher operation. */
    static boolean checks() {
        fails = 0;
        System.out.println("--- SAVE1 conversion chain and native release fixtures ---");
        try {
            SaveConversions.checkRegistry();
            check("every loadable format has its complete converter chain", true);
            r19Case("optional source boundary", () -> {
                OptionalReadGuard.check(Path.of("."));
                check("R20 compiled optional-read inventory and independent production mutation controls pass", true);
            });
            r19Case("optional read runtime boundary", SaveCompatibilityCheck::r19OptionalReadBoundary);
            r19Case("writer resource completion", SaveCompatibilityCheck::r19WriterResourceCompletion);
            r19Case("legacy ancestor origin content", () -> r20LegacyOriginIdentity(optionalInputSeed()));
            rawChainChecks();
            nativeFixtures();
            deferredMapGenerationChecks();
            oldTownRegression(); // Last: genuine heap exhaustion must not hide the smaller refusal regressions.
        } catch (Exception e) {
            e.printStackTrace();
            check("compatibility checks completed", false);
        }
        return fails == 0;
    }

    /** The optional-input matrix reuses the kept genuine city, rather than replaying the whole conversion harness. */
    static SaveWriter.Job optionalInputSeed() throws Exception {
        Path directory = Path.of("src/main/resources/save-fixtures/68");
        JsonObject manifest = JsonParser.parseString(Files.readString(directory.resolve("manifest.json"))).getAsJsonObject().getAsJsonObject("young");
        GameFiles files = GameFiles.scratch("SAVE1-R20-kept-native-control");
        Files.createDirectories(files.savesDirectory());
        for (String part : List.of("save", "history", "map")) {
            byte[] bytes = unzip(directory.resolve("young-" + part + (part.equals("map") ? ".bin.gz" : ".json.gz")));
            if (!hash(bytes).equals(manifest.get(part + "SHA256").getAsString())) throw new IOException("The kept native " + part + " checksum changed");
            Files.write(part.equals("save") ? files.saveFile(10) : part.equals("history") ? files.historyFile(10) : files.mapFile(10), bytes);
        }
        Game city = new Game(files);
        quiet(() -> { city.loadGameSave(10); city.resumeGame(); return null; });
        if (city.getLoadFailure() != null || city.getMonth() != 19
                || city.getPopulationManager().getPopulation() != manifest.getAsJsonObject("figures").get("population").getAsLong()
                || Double.compare(city.getCash(), manifest.getAsJsonObject("figures").get("cash").getAsDouble()) != 0
                || city.getHistorySave().months() != manifest.getAsJsonObject("figures").get("historyRows").getAsInt())
            throw new IOException("The kept native month19 control did not load: " + city.getLoadFailure());
        return city.prepareSaveForChecks(10, "R20 kept native month19");
    }

    static boolean optionalInputRegressions(SaveWriter.Job early) {
        int before = fails;
        r20OptionalInputCases(early);
        return before == fails;
    }

    /** The matrix calls the same public operations and money audits as the concrete regressions. */
    static boolean optionalInputLifecycle(Game city, String label) throws Exception {
        int before = fails;
        if (city.getLoadFailure() != null) {
            check("matrix " + label + " opens its intact city", false);
            return false;
        }
        var ui = new ham.citybuildersim.ui.UserInterface(city);
        var any = ui.getClass().getDeclaredMethod("anySaveFile"); any.setAccessible(true);
        var header = ui.getClass().getDeclaredMethod("headerOf", int.class); header.setAccessible(true);
        check("matrix " + label + " actual start menu reaches its intact city",
                Boolean.TRUE.equals(any.invoke(ui)) && header.invoke(ui, 0) != null);
        GameFiles.Result saved = quiet(() -> city.saveGame(0, "matrix ordinary Save"));
        check("matrix " + label + " ordinary Save publishes its city", saved.ok);
        JsonObject figures = r18CityFigures(city);
        String graphs = historyDigest(city.getHistorySave());
        GameFiles.Result saveAs = quiet(() -> city.saveGame(10, "matrix Save As10"));
        check("matrix " + label + " public Save As10 publishes its city", saveAs.ok);
        Game copied = optionalInputLoad(city.getGameFiles(), 10);
        check("matrix " + label + " Save As10 reopens exact city figures and accepted graphs", copied.getLoadFailure() == null
                && figures.equals(r18CityFigures(copied)) && (!saveAs.whole() || graphs.equals(historyDigest(copied.getHistorySave()))));
        city.useSaveClockForChecks(() -> 0L);
        boolean conserved = r16Months(city, city.getMonth() + 1);
        JsonObject after = r18CityFigures(city);
        String afterGraphs = historyDigest(city.getHistorySave());
        quiet(() -> { city.saveForQuit(); city.awaitSaves(); return null; });
        GameFiles.Result quit = city.getLastSaveResult();
        check("matrix " + label + " real month audits and public Quit publishes its city", conserved && quit != null && quit.ok);
        Game reopened = optionalInputLoad(city.getGameFiles(), 0);
        check("matrix " + label + " Quit reopens exact city figures without future history", reopened.getLoadFailure() == null
                && after.equals(r18CityFigures(reopened)) && !hasFutureHistory(reopened)
                && (quit == null || !quit.whole() || afterGraphs.equals(historyDigest(reopened.getHistorySave()))));
        return before == fails;
    }

    static Game optionalInputLoad(GameFiles files, int slot) throws Exception {
        Game city = new Game(files);
        quiet(() -> { city.loadGameSave(slot); city.resumeGame(); return null; });
        return city;
    }

    static void optionalInputOwnerReaders(Game city) throws Exception {
        GameFiles files = city.getGameFiles();
        GamePrefs.load(files); SavedCities.read(files);
        city.loadEarlierHistory(); files.migrateLegacy();
        for (int slot = 0; slot <= GameFiles.SLOT_COUNT; slot++) { files.readHeader(slot); files.slotIsEmpty(slot); }
        for (Recording recording : Recording.all(files.recordingsDirectory())) {
            recording.bytes(); recording.lastMonth(); InputTimeline.of(recording.folder());
            recording.history();
            for (int month : recording.months()) { recording.mapOf(month); recording.saveJsonOf(month); recording.quickCheckpoint(month); }
            int first = recording.firstMonth();
            if (first >= 0) {
                ReplayCity replay = new ReplayCity(recording);
                replay.loadWhole(first); replay.beginMove(); replay.stepQuick(first); replay.endMove();
                replay.graphHistory(); replay.nearest(first);
            }
            try (InputLog.Writer log = InputLog.open(recording.folder(), recording.id(), System.currentTimeMillis())) { }
            for (Path sitting : InputLog.sittings(recording.folder())) { InputLog.startOf(sitting); InputLog.read(sitting); }
        }
        city.setRecording(true);
    }

    /** A fresh intact native city for a generated input cell; it writes only scratch autosave and Slot 10. */
    static Game optionalInputControl(SaveWriter.Job seed, String label) throws Exception {
        return r20Native(GameFiles.scratch("SAVE1-matrix-" + label), seed, 0);
    }

    /** Real recordings, replay, slot discovery and legacy-copy reads supplement the seven causal regressions. */
    static void optionalInputCorpus(SaveWriter.Job seed) throws Exception {
        Game city = optionalInputControl(seed, "corpus");
        GameFiles files = city.getGameFiles();
        if (!new GamePrefs().save(files)) throw new IOException("The corpus could not write its genuine game preferences");
        GamePrefs.load(files); SavedCities.read(files);
        if (!quiet(() -> city.saveGame(0, "matrix corpus second native write")).whole()
                || !quiet(() -> city.saveGame(0, "matrix corpus third native write")).whole())
            throw new IOException("The optional input corpus could not create its genuine backup pair");
        city.setRecording(true);
        city.useSaveClockForChecks(() -> 0L);
        int next = city.getMonth() + 1;
        // Keep this close's native recording error visible: an empty Recording.all must never pass a corpus premise.
        city.toggleNextMonth(); city.awaitSaves();
        if (city.getMonth() != next || !audited(city)) throw new IOException("The optional input corpus month did not audit");
        city.setRecording(false);
        city.awaitSaves();
        Recording actual = city.recordingFolder() == null ? null : Recording.at(city.recordingFolder());
        if (actual == null || actual.meta() == null || !java.util.Arrays.stream(actual.months()).anyMatch(month -> month == next))
            throw new IOException("The recording's audited month has no complete native checkpoint and metadata: " + city.recordingFolder()
                    + "; retained files=" + ReplayCheck.hashes(files.recordingsDirectory()).keySet());
        List<Recording> recordings = Recording.all(files.recordingsDirectory());
        if (recordings.isEmpty()) throw new IOException("The genuine recording corpus has no readable metadata after its audited close: "
                + city.recordingFolder() + "; retained files=" + ReplayCheck.hashes(files.recordingsDirectory()).keySet());
        for (Recording recording : recordings) {
            recording.bytes(); recording.lastMonth(); InputTimeline.of(recording.folder());
            recording.history();
            for (int month : recording.months()) {
                recording.mapOf(month);
                recording.saveJsonOf(month);
                recording.quickCheckpoint(month);
            }
            int first = recording.firstMonth();
            if (first >= 0) {
                ReplayCity replay = new ReplayCity(recording);
                String failure = replay.loadWhole(first);
                if (failure != null) throw new IOException("The generated recording corpus could not replay: " + failure);
                replay.beginMove(); replay.stepQuick(first); replay.endMove();
                replay.graphHistory(); replay.nearest(first);
            }
            try (InputLog.Writer log = InputLog.open(recording.folder(), recording.id(), System.currentTimeMillis())) { }
            for (Path sitting : InputLog.sittings(recording.folder())) { InputLog.startOf(sitting); InputLog.read(sitting); }
        }
        city.loadEarlierHistory();
        files.migrateLegacy();
        for (int slot = 0; slot <= GameFiles.SLOT_COUNT; slot++) { files.readHeader(slot); files.slotIsEmpty(slot); }
        // Exercise the real import reader with a generated native operand while keeping numbered cities 1-9 untouched.
        SaveInputsCheck.corpusAction(SaveCompatibilityCheck::optionalInputNativeImport, files);
        if (!optionalInputLifecycle(city, "corpus")) throw new IOException("The healthy generated corpus lifecycle failed");
    }

    static void optionalInputNativeImport(GameFiles files) throws Exception {
        GameFiles imported = GameFiles.scratch("SAVE1-matrix-import-reader");
        var copy = GameFiles.class.getDeclaredMethod("copyIfAbsent", Path.class, Path.class, String.class, List.class);
        copy.setAccessible(true);
        var importedPaths = new ArrayList<String>();
        OptionalReads.read("legacy save import", files.getDirectory(), () -> {
            try { copy.invoke(imported, files.saveFile(0), imported.saveFile(10), "matrix native import", importedPaths); }
            catch (ReflectiveOperationException failure) { throw new IOException("The actual legacy import reader failed", failure); }
            return true;
        });
        if (importedPaths.isEmpty()) throw new IOException("The actual optional legacy reader copied no native operand");
    }

    private static void r19OptionalReadBoundary() throws Exception {
        GameFiles files = GameFiles.scratch("SAVE1-R19-optional-boundary");
        Path path = files.saveFile(10);
        Files.createDirectories(path.getParent());
        Files.writeString(path, "{\"fixture\":true}");
        try (OptionalReads.Scope scope = OptionalReads.scope()) {
            var absent = OptionalReads.read("absent graph", path, () -> OptionalReads.absent(path.resolveSibling("absent")) ? null : "present");
            check("R19 optional absence is an available null without a notice", absent.available() && absent.value() == null && scope.issues().isEmpty());
            var io = OptionalReads.read("graph IO", path, () -> { throw new IOException("actual operation failure"); });
            var parse = OptionalReads.read("graph parse", path, () -> { throw new IllegalStateException("parse failure"); });
            check("R19 optional IO and parser runtime failures return unavailable outcomes and plain issues",
                    !io.available() && !parse.available() && io.problem() != null && parse.problem() != null && scope.issues().size() == 2);
            for (int wrapping = 0; wrapping < 3; wrapping++) {
                OutOfMemoryError memory = new OutOfMemoryError("R19 optional resource boundary");
                boolean escaped = false;
                int kind = wrapping;
                try { OptionalReads.read("resource", path, () -> {
                    if (kind == 1) throw new IllegalStateException(memory);
                    if (kind == 2) throw new IOException(memory);
                    throw memory;
                }); }
                catch (OutOfMemoryError failure) { escaped = failure == memory; }
                check("R19 optional " + (kind == 0 ? "raw" : kind == 1 ? "runtime-wrapped" : "IO-wrapped")
                        + " OOME escapes as the identical fatal resource failure", escaped && scope.issues().size() == 2);
            }
            GameFiles.Result result = GameFiles.Result.succeeded(path).withOptionalIssues(scope.issues())
                    .withHistory(GameFiles.Result.succeeded(path));
            check("R19 optional issues survive whole successful city and history reporting without historyError",
                    result.whole() && result.historyError == null && result.optionalIssues.equals(scope.issues()));
        }
        withUnreadableFile(path, () -> {
            try (OptionalReads.Scope scope = OptionalReads.scope()) {
                var denied = OptionalReads.backup(path, () -> Files.readString(path));
                check("R19 shared optional boundary observes an actual OS-denied read and freezes the complete generation",
                        Files.isRegularFile(path) && fileReadFails(path) && !denied.available()
                                && OptionalReads.frozen(path) && OptionalReads.frozen(files.historyFile(10))
                                && OptionalReads.frozen(files.mapFile(10)) && scope.issues().size() == 1);
            }
        });
        try (OptionalReads.Scope scope = OptionalReads.scope()) {
            for (int i = 0; i < 40; i++) {
                int attempt = i;
                OptionalReads.read("bounded optional " + i, path, () -> { throw new IOException("omitted " + attempt); });
                OptionalReads.firstBackupProbe(path.resolveSibling("probe-" + i + ".json"));
            }
            check("R19 optional diagnostic admission is bounded and backup probe overflow freezes unknown generations",
                    scope.issues().size() == 16 && OptionalReads.frozen(path.resolveSibling("unseen.json")));
        }
    }

    private static void r19WriterResourceCompletion() throws Exception {
        GameFiles files = GameFiles.scratch("SAVE1-R19-writer-resource-completion");
        Path target = files.saveFile(10);
        Files.createDirectories(target.getParent());
        for (boolean wrapped : new boolean[] {false, true}) {
            boolean[] checks = quiet(() -> {
            SaveWriter writer = new SaveWriter();
            OutOfMemoryError resource = new OutOfMemoryError("R19 raw writer resource exhaustion");
            AtomicReference<GameFiles.Result> result = new AtomicReference<>();
            AtomicLong callbacks = new AtomicLong();
            CountDownLatch finished = new CountDownLatch(1);
            writer.submit(new SaveWriter.Task() {
                @Override public Path target() { return target; }
                @Override public GameFiles.Result write() {
                    if (wrapped) throw new IllegalStateException("R19 wrapped writer resource exhaustion", resource);
                    throw resource;
                }
            }, outcome -> {
                result.set(outcome);
                callbacks.incrementAndGet();
                finished.countDown();
            });
            boolean reported = finished.await(10, TimeUnit.SECONDS);
            writer.awaitIdle();
            GameFiles.Result outcome = result.get();
            boolean initial = reported && callbacks.get() == 1 && writer.writes() == 1 && outcome != null && !outcome.ok
                            && target.equals(outcome.file) && outcome.error.contains("resource exhaustion")
                            && outcome.historyError == null && outcome.optionalIssues.isEmpty();
            AtomicLong sentinelCallbacks = new AtomicLong();
            CountDownLatch sentinel = new CountDownLatch(1);
            writer.submit(new SaveWriter.Task() {
                @Override public Path target() { return target; }
                @Override public GameFiles.Result write() { return GameFiles.Result.succeeded(target); }
            }, landed -> {
                if (landed.ok) sentinelCallbacks.incrementAndGet();
                sentinel.countDown();
            });
            boolean continued = sentinel.await(10, TimeUnit.SECONDS);
            writer.awaitIdle();
            return new boolean[] { initial, continued && sentinelCallbacks.get() == 1 && callbacks.get() == 1 && writer.writes() == 2
                            && Files.notExists(target) };
            });
            check("R19 writer " + (wrapped ? "wrapped" : "raw") + " OOME produces exactly one failed result before idle", checks[0]);
            check("R19 writer continues after " + (wrapped ? "wrapped" : "raw") + " OOME with one successful sentinel callback", checks[1]);
        }
    }

    private static SaveWriter.Job rawChainChecks() throws Exception {
        GameFiles files = GameFiles.scratch("SAVE1-chain");
        Game nativeCity = quiet(() -> LongPlaytest.probeCity(files, null));
        check("native source city writes through the real writer", quiet(() -> nativeCity.prepareSaveForChecks(10, "SAVE1 native").write().whole()));
        byte[] nativeSave = Files.readAllBytes(files.saveFile(10));
        byte[] nativeHistory = Files.readAllBytes(files.historyFile(10));
        Map<Path, String> nativeOriginals = originalHashes(files);
        SaveWriter.Job earlyControls = r17IndependentPair(GameFiles.scratch("SAVE1-R17-early-control-seed"), 10,
                nativeCity.prepareSaveForChecks(10, "R17 actual native A19 controls"));
        check("R17 early controls reuse the actual audited native month19 and its complete observations",
                earlyControls.data().getMonth() == 19 && audited(nativeCity)
                        && historyDigest(nativeCity.getHistorySave()).equals(historyDigest(earlyControls.history())));
        r17ExactShortPair(earlyControls); // R18-3 needs the original native A19, before any legacy adoption.
        r18CopiedFolderRestore(earlyControls);
        r19Case("physical save aliases", () -> r19PhysicalAliases(earlyControls));
        r19Case("full same-path restore", () -> r19SamePathRestore(earlyControls));
        r19Case("moved sole native origin", () -> r19MovedOrigin(earlyControls));
        r17UnrelatedJournalFailure(earlyControls);
        r17UnreadableSourceHead(earlyControls);
        r17RootLockObstruction(earlyControls);
        r16InterruptedSameMonth(earlyControls); // Includes R17-PUB, reusing its two real A20/B20 closes.
        pairIdentityChecks(nativeCity, nativeSave, nativeHistory);
        Game running = new Game(files);
        quiet(() -> { running.loadGameSave(10); return null; });
        Object managers = running.getBuildingManager(), historyObject = running.getHistorySave();
        Object world = running.getWorld(), economy = running.getEconomyManager();
        Object people = running.getPopulationManager(), debt = running.getDebtManager();
        int month = running.getMonth();
        double cash = running.getCash();
        JsonObject legacy = object(nativeSave), history = object(nativeHistory);
        legacy.add("legacyCash", legacy.remove("cash"));
        history.add("legacyPopulation", history.remove("population"));
        byte[] legacySave = bytes(legacy), legacyHistory = bytes(history);
        Files.write(files.saveFile(10), legacySave);
        Files.write(files.historyFile(10), legacyHistory);
        if (!Files.exists(files.mapFile(10))) Files.write(files.mapFile(10), new byte[] { 83, 65, 86, 69, 49 });
        byte[] map = Files.readAllBytes(files.mapFile(10));
        int from = GameVersion.SAVE_FORMAT;
        List<Integer> order = new ArrayList<>();
        SaveConversions.Step restore = (s, h) -> {
            order.add(from);
            s.add("cash", s.remove("legacyCash"));
            if (h != null) h.add("population", h.remove("legacyPopulation"));
        };
        SaveConversions.HeaderStep restoreHeader = new SaveConversions.HeaderStep(Set.of("legacyCash"),
                metadata -> metadata.add("cash", metadata.remove("legacyCash")));
        try (var ignored = SaveConversions.testing(from, from + 2, Map.of(from, restore))) {
            check("a gap disables the menu and is found before any converter executes", !files.slotIsLoadable(10)
                    && rejects(() -> SaveConversions.prepare(files, 10)) && order.isEmpty());
            check("a format bump without its converter is red", rejects(SaveConversions::checkRegistry));
        }
        try (var ignored = SaveConversions.testing(from, from + 2, Map.of(from, restore, from + 1, (s, h) -> order.add(from + 1)))) {
            var prepared = SaveConversions.prepare(files, 10);
            check("steps run oldest first on raw keys, including the history", order.equals(List.of(from, from + 1))
                    && Double.compare(prepared.data().getCash(), cash) == 0
                    && prepared.history().getPopulation().equals(nativeCity.getHistorySave().getPopulation()));
        }
        order.clear();
        try (var ignored = SaveConversions.testing(from, from + 1, Map.of(from, restore), Map.of(from, restoreHeader))) {
            SaveHeader header = files.readHeader(10);
            check("the converted legacyCash header displays its real cash and original format", header != null
                    && Double.compare(header.getCash(), cash) == 0 && header.getMonth() == month
                    && header.getSaveFormat() == from && files.slotIsLoadable(10));
        }
        oldHeadersAvoidFullConversion = convertedHeaderChecks(files, restore, restoreHeader, from, month, cash,
                nativeCity.getPopulationManager().getPopulation());
        JsonObject oldHeaderType = object(nativeSave);
        JsonObject amount = new JsonObject();
        amount.addProperty("amount", cash);
        oldHeaderType.add("cash", amount);
        byte[] objectCashSave = bytes(oldHeaderType);
        try (var ignored = SaveConversions.testing(from, from + 1, Map.of(from, (s, h) ->
                s.add("cash", s.getAsJsonObject("cash").get("amount"))), Map.of(from,
                        new SaveConversions.HeaderStep(Set.of(), metadata ->
                                metadata.add("cash", metadata.getAsJsonObject("cash").get("amount")))))) {
            Files.write(files.saveFile(10), objectCashSave);
            Files.write(files.historyFile(10), nativeHistory);
            SaveHeader header = files.readHeader(10);
            check("an object-to-number header conversion enables Load with exact figures", header != null
                    && files.slotIsLoadable(10) && header.getMonth() == month
                    && header.getPopulation() == nativeCity.getPopulationManager().getPopulation()
                    && Double.compare(header.getCash(), cash) == 0);
            check("menu conversion preserves source bytes and creates no original", Arrays.equals(objectCashSave, Files.readAllBytes(files.saveFile(10)))
                    && Arrays.equals(nativeHistory, Files.readAllBytes(files.historyFile(10))) && nativeOriginals.equals(originalHashes(files)));
        } finally {
            Files.write(files.saveFile(10), legacySave);
            Files.write(files.historyFile(10), legacyHistory);
        }
        order.clear();
        try (var ignored = SaveConversions.testing(from, from + 1, Map.of(from, (s, h) -> { throw new IllegalStateException("broken step"); }))) {
            quiet(() -> { running.loadGameSave(10); return null; });
            check("a throwing converter leaves the active managers, date, cash and history alone", running.getLoadFailure() != null
                    && running.getBuildingManager() == managers && running.getHistorySave() == historyObject
                    && running.getMonth() == month && Double.compare(running.getCash(), cash) == 0);
        }
        try (var ignored = SaveConversions.testing(from, from + 1, Map.of(from, (s, h) -> {
            restore.convert(s, h); h.addProperty("population", "not an array");
        }))) {
            quiet(() -> { running.loadGameSave(10); return null; });
            check("malformed transformed history is refused before rebuilding the active city", running.getLoadFailure() != null
                    && running.getBuildingManager() == managers && running.getHistorySave() == historyObject
                    && running.getMonth() == month && Double.compare(running.getCash(), cash) == 0);
        }
        try (var ignored = SaveConversions.testing(from, from + 1, Map.of(from, (s, h) -> {
            restore.convert(s, h);
            s.add("buildings", com.google.gson.JsonNull.INSTANCE);
            s.addProperty("month", month + 7);
            s.addProperty("cash", cash + 12345);
        }))) {
            for (boolean direct : List.of(false, true)) {
                Currency previous = Currency.writing();
                ByteArrayOutputStream failureLog = new ByteArrayOutputStream();
                PrintStream old = System.out;
                try {
                    System.setOut(new PrintStream(failureLog, true, StandardCharsets.UTF_8));
                    if (direct) running.loadGame(10); else running.loadGameSave(10);
                } finally { System.setOut(old); }
                String failureText = failureLog.toString(StandardCharsets.UTF_8);
                check((direct ? "direct load" : "menu load") + " rejects unrestorable buildings before changing any active city state",
                        running.getLoadFailure() != null && !running.getLoadFailure().isBlank()
                        && running.getBuildingManager() == managers && running.getHistorySave() == historyObject
                        && running.getWorld() == world && running.getEconomyManager() == economy
                        && running.getPopulationManager() == people && running.getDebtManager() == debt
                        && running.getMonth() == month && Double.compare(running.getCash(), cash) == 0
                        && Currency.writing() == previous);
                check("failed full restore validation keeps all native source bytes and creates no originals or conversion success log",
                        Arrays.equals(legacySave, Files.readAllBytes(files.saveFile(10)))
                        && Arrays.equals(legacyHistory, Files.readAllBytes(files.historyFile(10)))
                        && Arrays.equals(map, Files.readAllBytes(files.mapFile(10))) && nativeOriginals.equals(originalHashes(files))
                        && !failureText.contains("Converted "));
                check("an unrestorable save reports one clear failure without announcing a successful load",
                        failureText.lines().filter(line -> line.contains("Corrupt save in " + GameFiles.slotLabel(10))).count() == 1
                        && !failureText.contains("Game loaded successfully."));
            }
        }
        check("failed conversions preserve all source files and create no original", Arrays.equals(legacySave, Files.readAllBytes(files.saveFile(10)))
                && Arrays.equals(legacyHistory, Files.readAllBytes(files.historyFile(10)))
                && Arrays.equals(map, Files.readAllBytes(files.mapFile(10))) && nativeOriginals.equals(originalHashes(files)));
        conversionOverwriteChecks(legacySave, legacyHistory, map, restore, from, nativeCity);
        replacementGenerationChecks(legacySave, legacyHistory, map, restore, from, nativeCity);
        absentSidecarArrivalChecks(legacySave, legacyHistory, map, restore, from);
        writerBoundaryChecks(legacySave, legacyHistory, map, restore, from);
        stalledWriterChecks();
        order.clear();
        try (var ignored = SaveConversions.testing(from, from + 1, Map.of(from, restore), Map.of(from, restoreHeader))) {
            check("the menu admits a complete conversion chain", files.slotIsLoadable(10));
            order.clear(); // A menu lookup converts its own header; the following actual load still runs its route once.
            ByteArrayOutputStream log = new ByteArrayOutputStream();
            PrintStream old = System.out;
            Game converted = new Game(files);
            try {
                System.setOut(new PrintStream(log, true, StandardCharsets.UTF_8));
                converted.loadGameSave(10);
            } finally { System.setOut(old); }
            check("actual native load recovers a raw key today's DataSave would discard", converted.getLoadFailure() == null
                    && Double.compare(converted.getCash(), cash) == 0 && converted.getMonth() == month && order.equals(List.of(from)));
            check("conversion log names source, target and steps", log.toString(StandardCharsets.UTF_8).contains("from save format " + from + " to " + (from + 1))
                    && log.toString(StandardCharsets.UTF_8).contains(from + "->" + (from + 1)));
            quiet(() -> { running.loadGame(10); return null; });
            check("initialized direct load uses the same prepared converter exactly once", running.getLoadFailure() == null
                    && Double.compare(running.getCash(), cash) == 0 && order.equals(List.of(from, from)));
            check("successful conversion loads leave all three source files untouched without creating originals",
                    sameSourceBytes(files, legacySave, legacyHistory, map) && nativeOriginals.equals(originalHashes(files)));
            Path saveOriginal = GameFiles.conversionOriginal(files.saveFile(10), from, legacySave);
            Path historyOriginal = GameFiles.conversionOriginal(files.historyFile(10), from, legacyHistory);
            Path mapOriginal = GameFiles.conversionOriginal(files.mapFile(10), from, map);
            SaveWriter writer = new SaveWriter();
            for (int write = 0; write < 3; write++) {
                SaveWriter.Job job = converted.prepareSaveForChecks(10, "SAVE1 converted");
                job.data().stamp(GameVersion.VERSION, from + 1, System.currentTimeMillis());
                GameFiles.Result[] result = new GameFiles.Result[1];
                writer.submit(job, r -> result[0] = r);
                writer.awaitIdle();
                check("queued converted overwrite " + write + " completes", result[0] != null && result[0].whole());
            }
            quiet(() -> converted.getHistorySave().saveHistory(files, 10));
            check("permanent save, history and map originals survive queued and direct repeated writes", rawOriginalCount(files) == 3
                    && nativeOriginalsExact(files, nativeOriginals, Map.of(10, converted.prepareSaveForChecks(10, "SAVE1 exact native origins").data()))
                    && Arrays.equals(legacySave, Files.readAllBytes(saveOriginal))
                    && Arrays.equals(legacyHistory, Files.readAllBytes(historyOriginal))
                    && Arrays.equals(map, Files.readAllBytes(mapOriginal)));
            convertedAutosaveOriginalChecks(legacySave, legacyHistory, map, from, converted);
        }
        check("the temporary test registry is restored", SaveConversions.canRead(GameVersion.SAVE_FORMAT)
                && SaveConversions.isFromNewerBuild(GameVersion.SAVE_FORMAT + 1));
        recordingLockChecks(nativeSave, nativeHistory, map);
        busyAutosaveChecks(nativeCity, files);
        return earlyControls;
    }

    /** Menu projection must neither run a full converter nor open optional history. */
    private static boolean convertedHeaderChecks(GameFiles files, SaveConversions.Step restore,
            SaveConversions.HeaderStep restoreHeader, int from,
            int month, double cash, long population) throws Exception {
        int[] fullConversions = { 0 }, historyReads = { 0 };
        SaveConversions.Step full = (s, h) -> { fullConversions[0]++; restore.convert(s, h); };
        try (var ignored = SaveConversions.testing(from, from + 1, Map.of(from, full), Map.of(from, restoreHeader))) {
            SaveHeader readable = quiet(() -> files.readHeader(10));
            boolean metadataOnly = projectedHeader(readable, from, month, cash, population) && fullConversions[0] == 0;
            check("a supported old menu header projects legacy cash without running the full city converter", metadataOnly);
            try (var unreadable = SaveConversions.testingHistoryRead(() -> {
                historyReads[0]++;
                throw new IllegalStateException("SAVE1 optional history must not be opened by the menu");
            })) {
                SaveHeader header = quiet(() -> files.readHeader(10));
                boolean independent = projectedHeader(header, from, month, cash, population)
                        && historyReads[0] == 0 && fullConversions[0] == 0;
                check("a supported old menu header keeps exact figures when optional history reading would throw", independent);
                return metadataOnly && independent;
            }
        }
    }

    private static boolean projectedHeader(SaveHeader header, int from, int month, double cash, long population) {
        return header != null && header.getSaveFormat() == from && header.getMonth() == month
                && header.getPopulation() == population && Double.compare(header.getCash(), cash) == 0;
    }

    /** A conversion becomes a write obligation only when one of its three source files is first overwritten. */
    private static void conversionOverwriteChecks(byte[] save, byte[] history, byte[] map,
            SaveConversions.Step restore, int from, Game expected) throws Exception {
        JsonObject nativeHistory = object(history);
        restore.convert(object(save), nativeHistory);
        String completeHistoryReplacement = new String(bytes(nativeHistory), StandardCharsets.UTF_8) + "\n";
        GameFiles readOnly = conversionSource("SAVE1-read-only-conversion", save, history, map);
        List<Path> before;
        try (var paths = Files.list(readOnly.savesDirectory())) { before = paths.sorted().toList(); }
        try (var ignored = SaveConversions.testing(from, from + 1, Map.of(from, restore))) {
            withReadOnlySource(readOnly, () -> {
                Game loaded = new Game(readOnly);
                quiet(() -> { loaded.loadGameSave(10); return null; });
                boolean exact = loaded.getLoadFailure() == null && figures(expected).equals(figures(loaded))
                        && stackState(expected).equals(stackState(loaded))
                        && historyDigest(expected.getHistorySave()).equals(historyDigest(loaded.getHistorySave()));
                check("a readable converted city in an OS read-only source directory loads its exact city and history", exact);
                boolean savedElsewhere = false;
                if (exact) {
                    GameFiles destination = GameFiles.scratch("SAVE1-converted-save-as");
                    SaveWriter.Job snapshot = loaded.prepareSaveForChecks(10, "converted Save As");
                    snapshot.data().stamp(GameVersion.VERSION, from + 1, System.currentTimeMillis());
                    savedElsewhere = quiet(() -> new SaveWriter.Job(destination, 0, snapshot.data(), snapshot.history(), snapshot.map()).write().whole());
                    Game copied = new Game(destination);
                    quiet(() -> { copied.loadGameSave(0); return null; });
                    savedElsewhere &= copied.getLoadFailure() == null && figures(expected).equals(figures(copied))
                            && historyDigest(expected.getHistorySave()).equals(historyDigest(copied.getHistorySave()));
                }
                check("the read-only converted city can Save As into another scratch directory and reload exactly", savedElsewhere);
                List<Path> after;
                try (var paths = Files.list(readOnly.savesDirectory())) { after = paths.sorted().toList(); }
                check("conversion load and Save As perform no source writes or original creation",
                        before.equals(after) && sameSourceBytes(readOnly, save, history, map) && originalCount(readOnly) == 0);
            });
        }

        for (boolean reopenedSaveAs : List.of(false, true)) {
            for (boolean blocked : List.of(true, false)) {
                for (boolean body : List.of(false, true)) {
                    for (int kind = 0; kind < 3; kind++) {
                        String label = (body ? "Body " : "byte ") + List.of("city", "history", "map").get(kind) + " first overwrite"
                                + (reopenedSaveAs ? " after reopened Save As" : "");
                        GameFiles files = conversionSource("SAVE1-" + (blocked ? "blocked-" : "preserved-") + kind + "-" + body, save, history, map);
                        Path blocker = GameFiles.conversionOriginal(files.saveFile(10), from, save);
                        if (blocked) Files.createDirectory(blocker);
                        try (var ignored = SaveConversions.testing(from, from + 1, Map.of(from, restore))) {
                            Game loaded = new Game(files);
                            quiet(() -> { loaded.loadGameSave(10); return null; });
                            check(label + " can load before originals are writable", loaded.getLoadFailure() == null
                                    && figures(expected).equals(figures(loaded)) && sameSourceBytes(files, save, history, map));
                            GameFiles writeFiles;
                            if (reopenedSaveAs) {
                                SaveWriter.Job saveAs = loaded.prepareSaveForChecks(0, "converted Save As before restart");
                                saveAs.data().stamp(GameVersion.VERSION, from + 1, System.currentTimeMillis());
                                check(label + " saves natively elsewhere without preserving or touching slot A",
                                        quiet(() -> saveAs.write().whole()) && sameSourceBytes(files, save, history, map)
                                                && rawOriginalCount(files) == (blocked ? 1 : 0)
                                                && nativeOriginalsExact(files, Map.of(0, saveAs.data())));
                                writeFiles = new GameFiles(files.getDirectory(), files.getDirectory().resolve("no-legacy"));
                                Game reopened = new Game(writeFiles);
                                quiet(() -> { reopened.loadGameSave(0); return null; });
                                check(label + " reopens the native Save As through fresh GameFiles",
                                        reopened.getLoadFailure() == null && figures(expected).equals(figures(reopened))
                                                && historyDigest(expected.getHistorySave()).equals(historyDigest(reopened.getHistorySave())));
                            } else writeFiles = files;
                            Path target = List.of(writeFiles.saveFile(10), writeFiles.historyFile(10), writeFiles.mapFile(10)).get(kind);
                            String replacementText = kind == 1 ? completeHistoryReplacement : "SAVE1 replacement";
                            byte[] replacementBytes = replacementText.getBytes(StandardCharsets.UTF_8);
                            boolean[] entered = { false }, safeAtBody = { false };
                            GameFiles.Result result = body ? quiet(() -> writeFiles.write(target, out -> {
                                entered[0] = true;
                                safeAtBody[0] = conversionOriginalsMatch(writeFiles, from, save, history, map)
                                        && sameSourceBytes(writeFiles, save, history, map);
                                out.write(replacementText);
                            })) : quiet(() -> writeFiles.write(target, replacementBytes));
                            if (blocked) {
                                check(label + " refuses before its Body, target, temporary or backup can change", !result.ok && !entered[0]
                                        && sameSourceBytes(files, save, history, map)
                                        && !Files.exists(target.resolveSibling(target.getFileName() + ".tmp"))
                                        && !Files.exists(target.resolveSibling(target.getFileName() + ".bak")));
                            } else {
                                check(label + " preserves all three exact originals before writing", result.ok
                                        && conversionOriginalsMatch(files, from, save, history, map)
                                        && (!body || entered[0] && safeAtBody[0])
                                        && Arrays.equals(replacementBytes, Files.readAllBytes(target)));
                            }
                        } finally { if (blocked) Files.delete(blocker); }
                    }
                }
            }
        }

        for (boolean blocked : List.of(true, false)) {
            GameFiles files = conversionSource("SAVE1-copy-map-" + blocked, save, history, map);
            Path blocker = GameFiles.conversionOriginal(files.saveFile(10), from, save);
            Path replacement = files.getDirectory().resolve("replacement-map.bin");
            byte[] replacementBytes = "SAVE1 copied map replacement".getBytes(StandardCharsets.UTF_8);
            Files.write(replacement, replacementBytes);
            if (blocked) Files.createDirectory(blocker);
            try (var ignored = SaveConversions.testing(from, from + 1, Map.of(from, restore))) {
                Game loaded = new Game(files);
                quiet(() -> { loaded.loadGameSave(10); return null; });
                boolean readable = loaded.getLoadFailure() == null && figures(expected).equals(figures(loaded))
                        && sameSourceBytes(files, save, history, map);
                Path target = files.mapFile(10);
                GameFiles.Result result = quiet(() -> files.copy(target, replacement));
                if (blocked) {
                    check("copy map first overwrite loads before originals are writable then refuses without target, temporary or backup changes",
                            readable && !result.ok && sameSourceBytes(files, save, history, map)
                                    && !Files.exists(target.resolveSibling(target.getFileName() + ".tmp"))
                                    && !Files.exists(target.resolveSibling(target.getFileName() + ".bak")));
                } else {
                    check("copy map first overwrite preserves all three exact originals before replacing the map",
                            readable && result.ok && conversionOriginalsMatch(files, from, save, history, map)
                                    && Arrays.equals(replacementBytes, Files.readAllBytes(target)));
                }
            } finally { if (blocked) Files.delete(blocker); }
        }
    }

    /** Converted autosave preserves the accepted bundle without creating an intermediate original generation. */
    private static void convertedAutosaveOriginalChecks(byte[] save, byte[] history, byte[] map, int from, Game converted) throws Exception {
        GameFiles files = GameFiles.scratch("SAVE1-converted-autosave-originals");
        Files.createDirectories(files.savesDirectory());
        List<Path> sources = List.of(files.saveFile(0), files.historyFile(0), files.mapFile(0));
        List<byte[]> sourceBytes = List.of(save, history, map);
        Map<Path, byte[]> accepted = new java.util.LinkedHashMap<>();
        for (int i = 0; i < sources.size(); i++) {
            Files.write(sources.get(i), sourceBytes.get(i));
            accepted.put(GameFiles.conversionOriginal(sources.get(i), from, sourceBytes.get(i)), sourceBytes.get(i));
        }
        SaveConversions.Prepared prepared = SaveConversions.prepare(files, 0);
        prepared.acceptProtection(files, 0);
        check("converted autosave accepts its exact old source before any original is written", originalCount(files) == 0);
        SaveWriter.Job snapshot = converted.prepareSaveForChecks(0, "SAVE1 converted autosave");
        snapshot.data().stamp(GameVersion.VERSION, from + 1, System.currentTimeMillis());
        SaveWriter.Job submitted = new SaveWriter.Job(files, 0, snapshot.data(), snapshot.history(), snapshot.map());
        HistorySave writtenHistory = submitted.history();
        String expectedObservations = historyDigest(writtenHistory);
        GameFiles.Result result = quiet(submitted::write);
        boolean originalsExact = true;
        for (var original : accepted.entrySet()) originalsExact &= Files.isRegularFile(original.getKey())
                && Arrays.equals(original.getValue(), Files.readAllBytes(original.getKey()));
        check("city-first converted autosave lands whole and keeps every accepted original and complete observation exactly", result.whole()
                && originalsExact && expectedObservations.equals(historyDigest(submitted.history()))
                && Arrays.equals(new com.google.gson.Gson().toJson(submitted.history()).getBytes(StandardCharsets.UTF_8), Files.readAllBytes(files.historyFile(0)))
                && SaveFileCheck.loadedChild(submitted.ticket().session().loaded, submitted.data())
                && r16OwnOrigin(files, submitted.data(), submitted.history()));
        boolean backupsExact = true;
        for (int i = 0; i < sources.size(); i++) if (i < 2 || snapshot.map() != null) {
            Path backup = sources.get(i).resolveSibling(sources.get(i).getFileName() + ".bak");
            backupsExact &= Files.isRegularFile(backup) && exactFile(backup, sourceBytes.get(i));
        }
        check("converted autosave rolling backups keep the exact overwritten old source files", backupsExact);
        List<Path> originals;
        try (var paths = Files.list(files.savesDirectory())) {
            originals = paths.filter(path -> path.getFileName().toString().endsWith(".original")
                    && !path.getFileName().toString().contains(".history-origin.")).toList();
        }
        boolean inventoryExact = originals.size() == accepted.size();
        for (Path original : originals) inventoryExact &= accepted.containsKey(original) && Files.isRegularFile(original)
                && Arrays.equals(accepted.get(original), Files.readAllBytes(original));
        check("converted autosave original inventory contains exactly its accepted raw byte images and required native interpretations ("
                + originals.size() + " raw originals)", inventoryExact && nativeOriginalsExact(files, Map.of(0, submitted.data())));
    }

    /** Keeping one converted city never grants permission to overwrite another old city arriving in that slot. */
    private static void replacementGenerationChecks(byte[] save, byte[] history, byte[] map,
            SaveConversions.Step restore, int from, Game firstCity) throws Exception {
        GameFiles otherFiles = GameFiles.scratch("SAVE1-other-old-city");
        SaveWriter.Job seed = firstCity.prepareSaveForChecks(10, "second old city's seed");
        check("second old city starts from a genuine native save", quiet(() ->
                new SaveWriter.Job(otherFiles, 10, seed.data(), seed.history(), seed.map()).write().whole()));
        Game other = new Game(otherFiles);
        quiet(() -> { other.loadGameSave(10); other.simulateMonths(1); return null; });
        other.setCashForTest(firstCity.getCash() + 12345);
        check("second old city writes a distinct real month and history", quiet(() ->
                other.prepareSaveForChecks(10, "different old city").write().whole()));
        byte[] nativeReplacement = Files.readAllBytes(otherFiles.saveFile(10));
        byte[] nativeReplacementHistory = Files.readAllBytes(otherFiles.historyFile(10));
        JsonObject otherSave = object(nativeReplacement), otherHistory = object(nativeReplacementHistory);
        otherSave.add("legacyCash", otherSave.remove("cash"));
        otherHistory.add("legacyPopulation", otherHistory.remove("population"));
        byte[] secondSave = bytes(otherSave), secondHistory = bytes(otherHistory), secondMap = Files.readAllBytes(otherFiles.mapFile(10));
        check("second old bundle differs in city and actual recorded history", !Arrays.equals(save, secondSave)
                && !Arrays.equals(history, secondHistory) && other.getMonth() != firstCity.getMonth());
        try (var ignored = SaveConversions.testing(from, from + 1, Map.of(from, restore))) {
            GameFiles verify = conversionSource("SAVE1-verify-second-old", secondSave, secondHistory, secondMap);
            Game restored = new Game(verify);
            quiet(() -> { restored.loadGameSave(10); return null; });
            check("the distinct incoming bundle is a loadable old city with its own figures and history",
                    restored.getLoadFailure() == null && figures(other).equals(figures(restored))
                            && historyDigest(other.getHistorySave()).equals(historyDigest(restored.getHistorySave())));
            for (boolean historyOnly : List.of(false, true)) {
                byte[] incomingSave = historyOnly ? save : secondSave, incomingMap = historyOnly ? map : secondMap;
                for (boolean blocked : List.of(false, true)) {
                    for (int writer = 0; writer < 3; writer++) {
                        for (int kind = 0; kind < (writer == 2 ? 1 : 3); kind++) {
                            String label = List.of("byte", "Body", "copy").get(writer) + " "
                                    + (writer == 2 ? "map" : List.of("city", "history", "map").get(kind))
                                    + " after " + (historyOnly ? "history-only" : "different old city") + " arrival";
                            GameFiles files = conversionSource("SAVE1-arrival-" + writer + "-" + kind, save, history, map);
                            check(label + " first keeps the original city bundle", files.write(files.saveFile(10), nativeReplacement).ok
                                    && conversionOriginalsMatch(files, from, save, history, map));
                            Files.write(files.saveFile(10), incomingSave);
                            Files.write(files.historyFile(10), secondHistory);
                            Files.write(files.mapFile(10), incomingMap);
                            Path blocker = GameFiles.conversionOriginal(historyOnly ? files.historyFile(10) : files.saveFile(10),
                                    from, historyOnly ? secondHistory : incomingSave);
                            if (blocked) Files.createDirectory(blocker);
                            Path replacement = files.getDirectory().resolve("copy-arrival.bin");
                            Files.writeString(replacement, "SAVE1 replacement after arrival");
                            Path target = writer == 2 ? files.mapFile(10)
                                    : List.of(files.saveFile(10), files.historyFile(10), files.mapFile(10)).get(kind);
                            String replacementText = writer != 2 && kind == 1
                                    ? new String(nativeReplacementHistory, StandardCharsets.UTF_8) + "\n" : "SAVE1 arrived replacement";
                            boolean[] entered = { false }, protectedAtBody = { false };
                            try {
                                GameFiles.Result result = writer == 0 ? files.write(target, replacementText)
                                        : writer == 2 ? files.copy(target, replacement) : files.write(target, out -> {
                                            entered[0] = true;
                                            protectedAtBody[0] = conversionOriginalsMatch(files, from, incomingSave, secondHistory, incomingMap);
                                            out.write(replacementText);
                                        });
                                boolean unchanged = sameSourceBytes(files, incomingSave, secondHistory, incomingMap);
                                check(label + (blocked ? " refuses a blocked new original before touching the bundle or Body"
                                                : " protects the exact second bundle or refuses with every source unchanged"),
                                        conversionOriginalsMatch(files, from, save, history, map)
                                                && (blocked ? !result.ok && !entered[0] && unchanged
                                                : result.ok ? conversionOriginalsMatch(files, from, incomingSave, secondHistory, incomingMap)
                                                        && (writer != 1 || entered[0] && protectedAtBody[0])
                                                        && (writer == 2 || Arrays.equals(replacementText.getBytes(StandardCharsets.UTF_8),
                                                                Files.readAllBytes(target))) : !entered[0] && unchanged));
                            } finally { if (blocked) Files.delete(blocker); }
                        }
                    }
                }
            }
            GameFiles accepted = conversionSource("SAVE1-accepted-unkept-arrival", save, history, map);
            SaveConversions.prepare(accepted, 10).acceptProtection(accepted, 10);
            Files.write(accepted.saveFile(10), secondSave);
            Files.write(accepted.historyFile(10), secondHistory);
            Files.write(accepted.mapFile(10), secondMap);
            boolean[] entered = { false };
            GameFiles.Result refused = accepted.write(accepted.saveFile(10), out -> { entered[0] = true; out.write("changed input"); });
            check("accepted but unkept conversion refuses a changed source rather than rediscovering it",
                    !refused.ok && !entered[0] && sameSourceBytes(accepted, secondSave, secondHistory, secondMap)
                            && originalCount(accepted) == 0);
        }
    }

    /** A missing sidecar is part of the accepted generation: a late file cannot silently become disposable. */
    private static void absentSidecarArrivalChecks(byte[] save, byte[] history, byte[] map,
            SaveConversions.Step restore, int from) throws Exception {
        try (var ignored = SaveConversions.testing(from, from + 1, Map.of(from, restore))) {
            for (boolean missingHistory : List.of(true, false)) {
                String sidecar = missingHistory ? "history" : "map";
                for (int writer = 0; writer < 3; writer++) {
                    for (int kind = 0; kind < 3; kind++) {
                        GameFiles files = conversionSource("SAVE1-late-" + sidecar + "-" + writer + "-" + kind, save, history, map);
                        Path absent = missingHistory ? files.historyFile(10) : files.mapFile(10);
                        Files.delete(absent);
                        Game loaded = new Game(files);
                        quiet(() -> { loaded.loadGameSave(10); return null; });
                        String label = List.of("byte", "Body", "copy").get(writer) + " "
                                + List.of("city", "history", "map").get(kind) + " after missing-at-load " + sidecar + " arrives";
                        check(label + " starts with a successful old city load and no originals",
                                loaded.getLoadFailure() == null && Files.notExists(absent) && originalCount(files) == 0);
                        Files.write(absent, missingHistory ? history : map);
                        Path target = List.of(files.saveFile(10), files.historyFile(10), files.mapFile(10)).get(kind);
                        Path replacement = files.getDirectory().resolve("late-sidecar-copy.bin");
                        byte[] copyBytes = "SAVE1 replacement after absent sidecar arrives".getBytes(StandardCharsets.UTF_8);
                        Files.write(replacement, copyBytes);
                        boolean[] entered = { false };
                        GameFiles.Result result = writer == 0 ? files.write(target, copyBytes)
                                : writer == 2 ? files.copy(target, replacement) : files.write(target, out -> {
                                    entered[0] = true; out.write("SAVE1 late sidecar replacement");
                                });
                        check(label + " refuses the changed bundle before Body, originals, temporary, backup or source changes",
                                !result.ok && !entered[0] && sameSourceBytes(files, save, history, map)
                                        && originalCount(files) == 0 && noBundleWriteArtifacts(files)
                                        && Arrays.equals(copyBytes, Files.readAllBytes(replacement)));
                    }
                }
                GameFiles files = conversionSource("SAVE1-before-accept-late-" + sidecar, save, history, map);
                Path absent = missingHistory ? files.historyFile(10) : files.mapFile(10);
                Files.delete(absent);
                SaveConversions.Prepared prepared = SaveConversions.prepare(files, 10);
                Files.write(absent, missingHistory ? history : map);
                boolean refused = false;
                try { prepared.acceptProtection(files, 10); }
                catch (IOException expected) { refused = true; }
                check("missing-at-preparation " + sidecar + " arriving before acceptance refuses the changed input without writes",
                        refused && sameSourceBytes(files, save, history, map)
                                && originalCount(files) == 0 && noBundleWriteArtifacts(files));
            }
        }
    }

    private static boolean noBundleWriteArtifacts(GameFiles files) {
        for (Path target : List.of(files.saveFile(10), files.historyFile(10), files.mapFile(10)))
            for (String suffix : List.of(".tmp", ".bak"))
                if (Files.exists(target.resolveSibling(target.getFileName() + suffix))) return false;
        return true;
    }

    /** Every instance and process shares the same slot boundary through preservation, Body and final replacement. */
    private static void writerBoundaryChecks(byte[] save, byte[] history, byte[] map,
            SaveConversions.Step restore, int from) throws Exception {
        try (var ignored = SaveConversions.testing(from, from + 1, Map.of(from, restore))) {
            GameFiles privateTemp = conversionSource("SAVE1-private-original-temp", save, history, map);
            Path decoy = GameFiles.conversionOriginal(privateTemp.saveFile(10), from, save);
            decoy = decoy.resolveSibling(decoy.getFileName() + ".tmp");
            byte[] partial = "a different preservation attempt's partial original".getBytes(StandardCharsets.UTF_8);
            Files.write(decoy, partial);
            check("preservation uses a private temporary file and leaves an existing shared-name partial untouched",
                    privateTemp.write(privateTemp.saveFile(10), "replacement").ok
                            && conversionOriginalsMatch(privateTemp, from, save, history, map)
                            && Files.isRegularFile(decoy) && Arrays.equals(partial, Files.readAllBytes(decoy)));

            GameFiles first = conversionSource("SAVE1-slot-write-boundary", save, history, map);
            GameFiles second = new GameFiles(first.getDirectory(), first.getDirectory().resolve("no-legacy"));
            Path lockPath = first.savesDirectory().resolve("slot-10.write.lock");
            JsonObject replacement = object(save), replacementHistory = object(history);
            restore.convert(replacement, replacementHistory);
            replacement.addProperty("saveFormat", from + 1);
            byte[] firstBytes = bytes(replacement);
            String secondHistory = new String(bytes(replacementHistory), StandardCharsets.UTF_8) + "\n";
            CountDownLatch firstBody = new CountDownLatch(1), releaseFirst = new CountDownLatch(1);
            CountDownLatch secondStarted = new CountDownLatch(1), secondBody = new CountDownLatch(1);
            AtomicReference<GameFiles.Result> firstResult = new AtomicReference<>(), secondResult = new AtomicReference<>();
            boolean[] sawFirstReplacement = { false };
            Thread one = new Thread(() -> firstResult.set(first.write(first.saveFile(10), out -> {
                firstBody.countDown();
                awaitWriterLatch(releaseFirst);
                out.write(new String(firstBytes, StandardCharsets.UTF_8));
            })), "SAVE1-first-slot-writer");
            Thread two = new Thread(() -> {
                secondStarted.countDown();
                secondResult.set(second.write(second.historyFile(10), out -> {
                    sawFirstReplacement[0] = Arrays.equals(firstBytes, Files.readAllBytes(first.saveFile(10)));
                    secondBody.countDown();
                    out.write(secondHistory);
                }));
            }, "SAVE1-second-slot-writer");
            // Open before the writer and close after it: another descriptor's close can release a process's lock on POSIX.
            try (FileChannel probe = FileChannel.open(lockPath, StandardOpenOption.CREATE, StandardOpenOption.WRITE)) {
                one.start();
                try {
                    check("first writer reaches its held Body only after keeping every original", firstBody.await(10, TimeUnit.SECONDS)
                            && conversionOriginalsMatch(first, from, save, history, map));
                    boolean locked;
                    try (var acquired = probe.tryLock()) { locked = acquired == null; }
                    catch (java.nio.channels.OverlappingFileLockException held) { locked = true; }
                    check("the held Body owns the stable slot OS file lock through its future replacement", locked);
                    two.start();
                    check("a fresh GameFiles cannot enter another target's Body while the first slot writer is held",
                            secondStarted.await(10, TimeUnit.SECONDS) && !secondBody.await(250, TimeUnit.MILLISECONDS));
                    releaseFirst.countDown();
                    joinWriter(one); joinWriter(two);
                } finally {
                    releaseFirst.countDown();
                    joinWriter(one);
                    if (two.getState() != Thread.State.NEW) joinWriter(two);
                }
            }
            check("the second writer enters only after the first city replacement completes and both writes land",
                    firstResult.get() != null && firstResult.get().ok && secondResult.get() != null && secondResult.get().ok
                            && sawFirstReplacement[0] && Arrays.equals(firstBytes, Files.readAllBytes(first.saveFile(10)))
                            && Arrays.equals(secondHistory.getBytes(StandardCharsets.UTF_8), Files.readAllBytes(second.historyFile(10))));

            GameFiles external = GameFiles.scratch("SAVE1-external-slot-lock");
            Files.createDirectories(external.savesDirectory());
            Path externalLock = external.savesDirectory().resolve("slot-10.write.lock");
            CountDownLatch started = new CountDownLatch(1), entered = new CountDownLatch(1);
            AtomicReference<GameFiles.Result> result = new AtomicReference<>();
            Thread writer = new Thread(() -> {
                started.countDown();
                result.set(external.write(external.mapFile(10), out -> { entered.countDown(); out.write("after external release"); }));
            }, "SAVE1-externally-locked-writer");
            try (FileChannel channel = FileChannel.open(externalLock, StandardOpenOption.CREATE, StandardOpenOption.WRITE)) {
                try (var held = channel.lock()) {
                    writer.start();
                    check("an independently held OS slot lock stops a writer before its Body",
                            started.await(10, TimeUnit.SECONDS) && !entered.await(250, TimeUnit.MILLISECONDS)
                                    && (result.get() == null || !result.get().ok) && !Files.exists(external.mapFile(10)));
                }
                joinWriter(writer);
            } finally { if (writer.getState() != Thread.State.NEW) joinWriter(writer); }
            if (result.get() != null && !result.get().ok)
                result.set(external.write(external.mapFile(10), out -> { entered.countDown(); out.write("after external release"); }));
            check("releasing the independent OS slot lock lets the waiting writer or its refused attempt's retry complete",
                    result.get() != null && result.get().ok && entered.getCount() == 0
                            && Files.readString(external.mapFile(10)).equals("after external release"));
        }
    }

    private static void awaitWriterLatch(CountDownLatch latch) throws IOException {
        try {
            if (!latch.await(10, TimeUnit.SECONDS)) throw new IOException("SAVE1 writer fixture timed out waiting for release");
        } catch (InterruptedException e) { Thread.currentThread().interrupt(); throw new IOException(e); }
    }

    private static void joinWriter(Thread thread) throws InterruptedException {
        thread.join(15000);
        if (thread.isAlive()) {
            thread.interrupt();
            thread.join();
            throw new IllegalStateException("SAVE1 writer fixture did not finish: " + thread.getName());
        }
    }

    /** A stopped writer must return a busy result promptly even if its slot's owner never makes progress. */
    private static void stalledWriterChecks() throws Exception {
        GameFiles files = GameFiles.scratch("SAVE1-stalled-JVM-slot-owner");
        Files.createDirectories(files.savesDirectory());
        byte[] original = "SAVE1 existing city".getBytes(StandardCharsets.UTF_8);
        Files.write(files.saveFile(10), original);
        CountDownLatch held = new CountDownLatch(1), release = new CountDownLatch(1), finished = new CountDownLatch(1);
        AtomicReference<GameFiles.Result> ownerResult = new AtomicReference<>(), result = new AtomicReference<>();
        AtomicLong elapsed = new AtomicLong();
        boolean[] entered = { false };
        Thread owner = new Thread(() -> ownerResult.set(files.write(files.mapFile(10), out -> {
            held.countDown(); awaitWriterLatch(release); out.write("owner's map");
        })), "SAVE1-stalled-JVM-owner");
        GameFiles fresh = new GameFiles(files.getDirectory(), files.getDirectory().resolve("no-legacy"));
        Thread contender = new Thread(() -> {
            long began = System.nanoTime();
            try { result.set(fresh.write(fresh.saveFile(10), out -> { entered[0] = true; out.write("contender city"); })); }
            finally { elapsed.set(System.nanoTime() - began); finished.countDown(); }
        }, "SAVE1-stalled-JVM-contender");
        owner.start();
        try {
            check("stalled JVM owner fixture reaches the map Body", held.await(10, TimeUnit.SECONDS));
            contender.start();
            boolean timely = finished.await(1900, TimeUnit.MILLISECONDS);
            check("stalled same-JVM slot owner returns a clear busy refusal in under two seconds before Body or city changes",
                    timely && busyWithinTwoSeconds(result.get(), elapsed.get()) && !entered[0]
                            && Arrays.equals(original, Files.readAllBytes(files.saveFile(10)))
                            && !Files.exists(files.saveFile(10).resolveSibling("slot-10.json.tmp"))
                            && !Files.exists(files.saveFile(10).resolveSibling("slot-10.json.bak")));
        } finally {
            release.countDown(); joinWriter(owner);
            if (contender.getState() != Thread.State.NEW) joinWriter(contender);
        }
        check("a slot becomes writable again after the stalled JVM owner releases it", ownerResult.get() != null
                && ownerResult.get().ok && files.write(files.saveFile(10), "retry after JVM owner release").ok);
        stalledOsWriterCheck();
        delayedFreeLockChecks();
    }

    /** Setup time may exhaust the contention budget without either lock ever having been busy. */
    private static void delayedFreeLockChecks() throws Exception {
        GameFiles files = GameFiles.scratch("SAVE1-slow-free-slot-lock");
        Files.createDirectories(files.savesDirectory());
        Path lockFile = files.savesDirectory().resolve("slot-10.write.lock").toAbsolutePath().normalize();
        ConcurrentMap<Path, ReentrantLock> locks = writeLocks();
        SetupDelayLock mutex = new SetupDelayLock(GameFiles.WRITE_LOCK_WAIT_MILLIS + 100);
        ReentrantLock previous = locks.putIfAbsent(lockFile, mutex);
        if (previous != null) throw new IllegalStateException("SAVE1 delayed lock fixture did not get a fresh slot");
        boolean[] entered = { false };
        try {
            try (FileChannel channel = FileChannel.open(lockFile, StandardOpenOption.CREATE, StandardOpenOption.WRITE);
                 var free = channel.tryLock()) {
                check("slow setup fixture starts with a free JVM mutex and a free OS slot lock", free != null && !mutex.isLocked());
            }
            GameFiles.Result result = files.write(files.saveFile(10), out -> { entered[0] = true; out.write("after slow setup"); });
            check("setup pause really consumes the shared budget after the free JVM mutex is acquired",
                    mutex.acquired == 1 && mutex.pausedNanos >= TimeUnit.MILLISECONDS.toNanos(GameFiles.WRITE_LOCK_WAIT_MILLIS));
            check("slow setup still tries the free OS slot lock once and writes instead of reporting busy",
                    result.ok && entered[0] && Files.readString(files.saveFile(10)).equals("after slow setup"));
        } finally { locks.remove(lockFile, mutex); }

        // Reserve an absent map entry while the writer looks it up: no JVM or OS lock is held.
        GameFiles lookupFiles = GameFiles.scratch("SAVE1-slow-free-mutex-lookup");
        Path lookupKey = lookupFiles.savesDirectory().resolve("slot-10.write.lock").toAbsolutePath().normalize();
        SetupDelayLock freeMutex = new SetupDelayLock(0);
        CountDownLatch reserved = new CountDownLatch(1), release = new CountDownLatch(1);
        AtomicReference<Throwable> fixtureFailure = new AtomicReference<>();
        AtomicReference<GameFiles.Result> lookupResult = new AtomicReference<>();
        Thread setup = new Thread(() -> {
            try {
                locks.compute(lookupKey, (key, old) -> {
                    if (old != null) throw new IllegalStateException("SAVE1 lookup fixture did not get a fresh slot");
                    reserved.countDown();
                    try { awaitWriterLatch(release); }
                    catch (IOException e) { throw new IllegalStateException(e); }
                    return freeMutex;
                });
            } catch (Throwable failure) { fixtureFailure.set(failure); }
        }, "SAVE1-slow-lock-map-setup");
        Thread writer = new Thread(() -> lookupResult.set(lookupFiles.write(lookupFiles.saveFile(10), "after slow mutex lookup")),
                "SAVE1-slow-lock-map-writer");
        setup.start();
        try {
            if (!reserved.await(10, TimeUnit.SECONDS)) throw new IllegalStateException("SAVE1 lookup fixture never reserved its map entry");
            writer.start();
            long began = System.nanoTime();
            boolean blocked = false;
            while (!blocked && writer.isAlive() && System.nanoTime() - began < TimeUnit.SECONDS.toNanos(5)) {
                blocked = writer.getState() == Thread.State.BLOCKED && Arrays.stream(writer.getStackTrace())
                        .anyMatch(frame -> frame.getClassName().equals("java.util.concurrent.ConcurrentHashMap")
                                && frame.getMethodName().equals("computeIfAbsent"));
                if (!blocked) Thread.sleep(10);
            }
            check("slow lookup fixture stalls inside mutex lookup before attempting either free lock", blocked
                    && freeMutex.attempts == 0 && !freeMutex.isLocked());
            if (blocked) Thread.sleep(GameFiles.WRITE_LOCK_WAIT_MILLIS + 100);
            release.countDown(); joinWriter(setup); joinWriter(writer);
            if (fixtureFailure.get() != null) throw new IllegalStateException("SAVE1 lookup fixture failed", fixtureFailure.get());
            check("expired setup budget still attempts the free JVM mutex once and writes",
                    blocked && freeMutex.attempts > 0 && lookupResult.get() != null && lookupResult.get().ok
                            && Files.readString(lookupFiles.saveFile(10)).equals("after slow mutex lookup"));
        } finally {
            release.countDown(); joinWriter(setup);
            if (writer.getState() != Thread.State.NEW) joinWriter(writer);
            locks.remove(lookupKey, freeMutex);
        }
    }

    /** Both acquisition forms pause after success, so an immediate-first implementation exercises the same setup delay. */
    private static final class SetupDelayLock extends ReentrantLock {
        private final long pauseMillis;
        private int attempts, acquired;
        private long pausedNanos;

        SetupDelayLock(long pauseMillis) { this.pauseMillis = pauseMillis; }

        @Override public boolean tryLock() { attempts++; return afterAcquire(super.tryLock()); }

        @Override public boolean tryLock(long timeout, TimeUnit unit) throws InterruptedException {
            attempts++;
            return afterAcquire(super.tryLock(timeout, unit));
        }

        private boolean afterAcquire(boolean locked) {
            if (locked && getHoldCount() == 1) {
                acquired++;
                long began = System.nanoTime();
                try { Thread.sleep(pauseMillis); }
                catch (InterruptedException interrupted) { Thread.currentThread().interrupt(); }
                pausedNanos += System.nanoTime() - began;
            }
            return locked;
        }
    }

    /** A refused outer Job never reaches any of its three writes; its actual autosave report must say so. */
    private static void busyAutosaveChecks(Game city, GameFiles files) throws Exception {
        quiet(city::getCityMap);
        List<Path> bundle = List.of(files.saveFile(0), files.historyFile(0), files.mapFile(0));
        Path lockFile = files.savesDirectory().resolve("autosave.write.lock");
        GameFiles firstFiles = GameFiles.scratch("SAVE1-first-busy");
        SaveWriter.Job snapshot = city.prepareSaveForChecks(10, "SAVE1 city before its first autosave");
        quiet(() -> r17IndependentPair(firstFiles, 10, snapshot).write());
        Game firstCity = new Game(firstFiles);
        quiet(() -> { firstCity.loadGameSave(10); return null; });
        List<Path> firstBundle = List.of(firstFiles.saveFile(0), firstFiles.historyFile(0), firstFiles.mapFile(0));
        check("first refused autosave fixture has no predecessor", firstCity.getLoadFailure() == null
                && firstBundle.stream().allMatch(Files::notExists));
        try (FileChannel channel = FileChannel.open(firstFiles.savesDirectory().resolve("autosave.write.lock"), StandardOpenOption.CREATE, StandardOpenOption.WRITE);
             var held = channel.lock()) {
            quiet(() -> { firstCity.autosave("SAVE1 first job refused"); firstCity.awaitSaves(); return null; });
        }
        GameFiles.Result firstRefused = firstCity.getLastSaveResult();
        String body = liveAutosaveWords(firstCity);
        check("first refused autosave changes no files and claims no intact predecessor", firstRefused != null
                && !firstRefused.ok && firstRefused.unchanged && firstBundle.stream().allMatch(Files::notExists)
                && body.contains("changed no files") && !body.contains("previous autosave") && !body.contains("intact"));
        quiet(() -> { city.autosave("SAVE1 previous whole autosave"); city.awaitSaves(); return null; });
        List<byte[]> original = new ArrayList<>();
        for (Path path : bundle) original.add(Files.readAllBytes(path));
        Map<Path, byte[]> artifacts = new java.util.HashMap<>();
        for (Path path : bundle) for (String suffix : List.of(".tmp", ".bak")) {
            Path artifact = path.resolveSibling(path.getFileName() + suffix);
            if (Files.exists(artifact)) artifacts.put(artifact, Files.readAllBytes(artifact));
        }
        check("busy autosave fixture begins with a whole city, history and real map", city.getLastSaveResult() != null
                && city.getLastSaveResult().whole() && CityMap.stampIn(original.get(2)) != 0);
        city.setCashForTest(city.getCash() + 12345);
        try (FileChannel channel = FileChannel.open(lockFile, StandardOpenOption.CREATE, StandardOpenOption.WRITE);
             var held = channel.lock()) {
            quiet(() -> { city.autosave("SAVE1 whole job refused"); city.awaitSaves(); return null; });
        }
        GameFiles.Result refused = city.getLastSaveResult();
        boolean intact = refused != null && !refused.ok && refused.historyError == null;
        for (int i = 0; i < bundle.size(); i++) {
            Path path = bundle.get(i);
            intact &= Arrays.equals(original.get(i), Files.readAllBytes(path));
            for (String suffix : List.of(".tmp", ".bak")) {
                Path artifact = path.resolveSibling(path.getFileName() + suffix);
                intact &= artifacts.containsKey(artifact) ? Files.exists(artifact)
                        && Arrays.equals(artifacts.get(artifact), Files.readAllBytes(artifact)) : Files.notExists(artifact);
            }
        }
        check("busy outer autosave Job leaves all previous bundle bytes and backup artifacts intact", intact);
        check("busy autosave refusal names Autosave instead of Slot 0", refused != null && refused.error != null
                && refused.error.startsWith(GameFiles.slotLabel(0) + " is busy") && !refused.error.contains("Slot 0"));
        body = liveAutosaveWords(city);
        check("busy autosave notice says this attempt changed no files without claiming history was written or mismatched",
                body.contains("changed no files") && !body.contains("previous autosave") && !body.contains("intact")
                        && !body.contains("different months") && !body.contains("history is written") && !body.contains("older history"));

        try (HistoryInstallFailureFixture failure = new HistoryInstallFailureFixture(files, 0)) {
            quiet(() -> { ReplayCheck.clockMonth(city);
                failure.queued(city, () -> city.autosave("SAVE1 history alone fails")); return null; });
            GameFiles.Result partial = city.getLastSaveResult();
            Notice notice = city.getInbox().live("autosave");
            body = liveAutosaveWords(city);
            check("real history-only autosave failure reports the failed history write beside the newly written city", partial != null
                    && partial.ok && !partial.whole() && partial.historyError != null && failure.attempts() == 1
                    && Arrays.equals(original.get(1), Files.readAllBytes(files.historyFile(0)))
                    && !Arrays.equals(original.get(0), Files.readAllBytes(files.saveFile(0)))
                    && notice != null && notice.getTitle().equals("The autosave's history could not be written")
                    && body.contains("history could not be") && !body.contains("previous autosave"));
        }
        refusedAfterPartialAutosave(city, files, "history-only", "history could not be");
        byte[] beforeHistoryRetry = Files.readAllBytes(files.historyFile(0));
        byte[] beforeCityRetry = Files.readAllBytes(files.saveFile(0));
        try (HistoryInstallFailureFixture failure = new HistoryInstallFailureFixture(files, 0)) {
            quiet(() -> { ReplayCheck.clockMonth(city);
                failure.queued(city, () -> city.autosave("SAVE1 history fails again after busy")); return null; });
            GameFiles.Result partial = city.getLastSaveResult();
            String savedWords = savedAutosaveWords(files, 0);
            check("history failure again after partial and busy really writes only the newer city", partial != null
                    && partial.ok && !partial.whole() && partial.historyError != null && failure.attempts() == 1
                    && Arrays.equals(beforeHistoryRetry, Files.readAllBytes(files.historyFile(0)))
                    && !Arrays.equals(beforeCityRetry, Files.readAllBytes(files.saveFile(0))));
            check("another partial autosave keeps the exact prior city in its backup",
                    exactFile(files.saveFile(0).resolveSibling(files.saveFile(0).getFileName() + ".bak"), beforeCityRetry));
            int savedMonth = object(Files.readAllBytes(files.saveFile(0))).get("month").getAsInt();
            int historyMonth = lastHistoryMonth(object(beforeHistoryRetry));
            int backupMonth = object(beforeCityRetry).get("month").getAsInt();
            check("two failed histories leave three actually different city, history and backup months",
                    historyMonth < backupMonth && backupMonth < savedMonth);
            check("another failed history makes no claim that its surviving history belongs to the rolling city backup",
                    noHistoryBackupClaim(liveAutosaveWords(city)) && noHistoryBackupClaim(savedWords));
            reopenMixedAutosave("two failed histories", files, savedMonth, historyMonth);
        }

        Path saveTmp = files.saveFile(0).resolveSibling(files.saveFile(0).getFileName() + ".tmp");
        Files.createDirectory(saveTmp);
        Path saveBlocker = saveTmp.resolve("SAVE1-write-obstacle");
        Files.writeString(saveBlocker, "a nonempty directory refuses only the real city write");
        byte[] savedCity = Files.readAllBytes(files.saveFile(0));
        try {
            quiet(() -> { ReplayCheck.clockMonth(city); city.autosave("SAVE1 city alone fails"); city.awaitSaves(); return null; });
            GameFiles.Result partial = city.getLastSaveResult();
            body = liveAutosaveWords(city);
            check("real city-only autosave failure still warns that its successfully written history may be from another month", partial != null
                    && !partial.ok && partial.historyError == null && Arrays.equals(savedCity, Files.readAllBytes(files.saveFile(0)))
                    && !Arrays.equals(original.get(1), Files.readAllBytes(files.historyFile(0)))
                    && body.contains("different months") && body.contains("history is written") && !body.contains("previous autosave"));
        } finally { Files.deleteIfExists(saveBlocker); Files.deleteIfExists(saveTmp); }
        reopenMixedAutosave("city-only failure", files,
                object(Files.readAllBytes(files.saveFile(0))).get("month").getAsInt(),
                lastHistoryMonth(object(Files.readAllBytes(files.historyFile(0)))));
        futureHistoryContinuationChecks(original.get(0), original.get(1), Files.readAllBytes(files.historyFile(0)), original.get(2));
        refusedAfterPartialAutosave(city, files, "city-only", "different months");
        String beforeSaveAs = liveAutosaveWords(city);
        GameFiles.Result numbered = quiet(() -> city.saveGame(10, "SAVE1 numbered copy while autosave is mismatched"));
        Game numberedCity = new Game(files);
        quiet(() -> { numberedCity.loadGameSave(10); return null; });
        check("numbered Save As and reopen retain the unresolved autosave mismatch and busy attempt", numbered.whole()
                && liveAutosaveWords(city).equals(beforeSaveAs) && savedAutosaveWords(files, 10).equals(beforeSaveAs)
                && numberedCity.getLoadFailure() == null && liveAutosaveWords(numberedCity).equals(beforeSaveAs));
        numberedPairReopenChecks(numberedCity, files, beforeSaveAs);
        wholeAutosaveReopenChecks(city, files);
        sameMonthDifferentCityChecks(city, snapshot);
        interruptedAutosaveChecks(city, original.get(0), original.get(1), original.get(2));
        firstAbsentHistoryChecks(city);
    }

    /** Continuing a city behind its graphs must never append a smaller month after their future. */
    private static void futureHistoryContinuationChecks(byte[] save, byte[] acceptedHistory, byte[] history, byte[] map) throws Exception {
        GameFiles files = GameFiles.scratch("SAVE1-future-history-continuation");
        Files.createDirectories(files.savesDirectory());
        List<Path> bundle = List.of(files.saveFile(0), files.historyFile(0), files.mapFile(0));
        List<byte[]> source = List.of(save, history, map);
        for (int i = 0; i < bundle.size(); i++) Files.write(bundle.get(i), source.get(i));
        // Retain the actual earlier complete native pair, rather than treating later same-ID observations as proof.
        Files.write(files.saveFile(10), save); Files.write(files.historyFile(10), acceptedHistory); Files.write(files.mapFile(10), map);
        check("future continuation retains an actual exact earlier native pair as independent prefix proof",
                savedPairTokenMatches(files, 10)
                        && lastHistoryMonth(object(acceptedHistory)) == object(save).get("month").getAsInt());
        int savedMonth = object(save).get("month").getAsInt();
        int futureMonth = lastHistoryMonth(object(history));
        check("future continuation fixture uses actual city month " + savedMonth + " and strictly ordered history month " + futureMonth,
                futureMonth > savedMonth + 1 && strictlyOrdered(object(history)));
        Game resumed = new Game(files);
        long originalsBefore = originalCount(files);
        withReadOnlySource(files, 0, () -> { quiet(() -> { resumed.loadGameSave(0); return null; }); });
        boolean untouched = true;
        for (int i = 0; i < bundle.size(); i++) untouched &= Arrays.equals(source.get(i), Files.readAllBytes(bundle.get(i)));
        check("future continuation load keeps every source byte and restores the saved city's real figures", untouched
                && resumed.getLoadFailure() == null && resumed.getMonth() == savedMonth
                && Double.compare(resumed.getCash(), object(save).get("cash").getAsDouble()) == 0);
        HistorySave rawHistory = new com.google.gson.Gson().fromJson(new String(history, StandardCharsets.UTF_8), HistorySave.class);
        check("owned future history is trimmed before model readers and read-only load creates no archive",
                !hasFutureHistory(resumed) && !resumed.getHistorySave().isUntrusted() && autosaveWarning(resumed)
                        && historyDigest(rawHistory.cutAt(savedMonth)).equals(historyDigest(resumed.getHistorySave()))
                        && originalCount(files) == originalsBefore);
        earlierHistoryChecks("owned future before overwrite", resumed, historyDigest(rawHistory));
        quiet(() -> { ReplayCheck.clockMonth(resumed); return null; });
        check("a real resumed month behind future history conserves money and advances exactly once",
                resumed.getMonth() == savedMonth + 1 && audited(resumed));
        HistorySave ownMonth = new HistorySave(); ownMonth.recordMonth(resumed);
        check("a real resumed month appends only its actual new figures after the trimmed prefix",
                strictlyOrdered(resumed.getHistorySave()) && !hasFutureHistory(resumed) && recordsOwnMonth(resumed, ownMonth));
        check("playing a month cannot resolve the source pair warning", autosaveWarning(resumed));
        JsonObject continuedFigures = figures(resumed);
        String continuedHistory = historyDigest(resumed.getHistorySave());
        quiet(() -> { resumed.saveForQuit(); return null; });
        check("Quit repairs the trimmed history only through its new complete matched pair",
                resumed.getLastSaveResult() != null && resumed.getLastSaveResult().whole()
                        && savedPairTokenMatches(files, 0) && liveAutosaveWords(resumed).isEmpty());
        earlierHistoryChecks("owned future after first overwrite", resumed, historyDigest(rawHistory));
        byte[] quitSave = Files.readAllBytes(files.saveFile(0)), quitHistory = Files.readAllBytes(files.historyFile(0));
        check("Quit retains strictly ordered own history and the exact raw future graphs without inventing a coherent prior backup",
                strictlyOrdered(object(quitHistory)) && rawHistoryKept(files, 0, history) && noBackupBundle(files, 0));
        Game reopened = new Game(files);
        quiet(() -> { reopened.loadGameSave(0); return null; });
        check("future continuation Quit and reopen keep every city figure and their actual history without rewriting inputs",
                reopened.getLoadFailure() == null && continuedFigures.equals(figures(reopened))
                        && continuedHistory.equals(historyDigest(reopened.getHistorySave()))
                        && Arrays.equals(quitSave, Files.readAllBytes(files.saveFile(0)))
                        && Arrays.equals(quitHistory, Files.readAllBytes(files.historyFile(0))));
        check("future continuation reopens its repaired complete pair with no hidden future or warning",
                strictlyOrdered(reopened.getHistorySave()) && !hasFutureHistory(reopened) && liveAutosaveWords(reopened).isEmpty());
        earlierHistoryChecks("owned future after restart", reopened, historyDigest(rawHistory));
        boolean conserved = true;
        while (reopened.getMonth() < futureMonth) {
            quiet(() -> { ReplayCheck.clockMonth(reopened); reopened.awaitSaves(); return null; });
            conserved &= audited(reopened);
            ownMonth.recordMonth(reopened);
            conserved &= recordsOwnMonth(reopened, ownMonth);
        }
        check("calendar catch-up records every real own month without resurrecting the abandoned future", conserved
                && reopened.getMonth() == futureMonth && !reopened.getHistorySave().isUntrusted()
                && strictlyOrdered(reopened.getHistorySave()) && !hasFutureHistory(reopened));
        quiet(() -> { reopened.autosave("SAVE1 caught-up city owns its newly played history"); reopened.awaitSaves(); return null; });
        check("caught-up city writes a whole matching pair and retains the exact raw ahead archive",
                reopened.getLastSaveResult() != null && reopened.getLastSaveResult().whole()
                        && savedPairTokenMatches(files, 0) && liveAutosaveWords(reopened).isEmpty()
                        && rawHistoryKept(files, 0, history));
        freshWriterHistoryChecks("ahead", save, history, map,
                reopened.prepareSaveForChecks(0, "SAVE1 clean ahead replacement"), files);
    }

    /** Alternate timelines of one founding retain ownership while still requiring a complete matching pair. */
    private static void sameMonthDifferentCityChecks(Game laterCity, SaveWriter.Job earlierCity) throws Exception {
        GameFiles files = GameFiles.scratch("SAVE1-same-month-different-city");
        GameFiles aFiles = GameFiles.scratch("SAVE1-same-month-city-A");
        SaveWriter.Job later = laterCity.prepareSaveForChecks(10, "SAVE1 city A");
        check("same-month city A seed writes its real played snapshot", quiet(() ->
                r17IndependentPair(aFiles, 10, later).write().whole()));
        Game cityA = new Game(aFiles);
        quiet(() -> { cityA.loadGameSave(10); cityA.autosave("SAVE1 city A owns the autosave"); cityA.awaitSaves(); return null; });
        byte[] historyA = Files.readAllBytes(aFiles.historyFile(0));
        String historyADigest = historyDigest(cityA.getHistorySave());
        check("same-month city B seed writes its actual earlier played fork", quiet(() ->
                r17IndependentPair(files, 10, earlierCity).write().whole()));
        check("alternate played snapshots of one founding retain its stable city identity",
                later.data().getCityId() != null && later.data().getCityId().equals(earlierCity.data().getCityId())
                        && later.data().getCityId().equals(later.history().getCityId()));
        Game cityB = new Game(files);
        quiet(() -> { cityB.loadGameSave(10); return null; });
        JsonObject earlierData = new GsonBuilder().create().toJsonTree(earlierCity.data()).getAsJsonObject();
        check("the earlier fork loads its genuine native month cash and complete history from a fresh slot",
                cityB.getLoadFailure() == null && cityB.getMonth() == earlierData.get("month").getAsInt()
                        && Double.compare(cityB.getCash(), earlierData.get("cash").getAsDouble()) == 0
                        && historyDigest(earlierCity.history()).equals(historyDigest(cityB.getHistorySave()))
                        && Arrays.equals(historyA, Files.readAllBytes(aFiles.historyFile(0))));
        boolean conserved = cityA.getLoadFailure() == null && cityB.getLoadFailure() == null && cityA.getLastSaveResult().whole();
        while (cityB.getMonth() < cityA.getMonth()) {
            quiet(() -> { ReplayCheck.clockMonth(cityB); return null; });
            conserved &= audited(cityB);
        }
        var cashA = object(historyA).getAsJsonArray("cash");
        var cashB = new GsonBuilder().create().toJsonTree(cityB.getHistorySave()).getAsJsonObject().getAsJsonArray("cash");
        check("alternate same-founding timelines reach the same month with different cash and recorded cash", conserved
                && cityA.getMonth() == cityB.getMonth() && cityB.getMonth() <= 22
                && Double.compare(cityA.getCash(), cityB.getCash()) != 0
                && !cashA.get(cashA.size() - 1).equals(cashB.get(cashB.size() - 1)));
        check("the completed city A pair occupies the autosave before the same-month city B failure", quiet(() ->
                r17IndependentPair(files, 0, later).write().whole()));
        byte[] saveA = Files.readAllBytes(files.saveFile(0));
        historyA = Files.readAllBytes(files.historyFile(0));
        JsonObject expected = figures(cityB);
        String historyBDigest = historyDigest(cityB.getHistorySave());
        byte[] firstSaveB;
        try (HistoryInstallFailureFixture failure = new HistoryInstallFailureFixture(files, 0)) {
            quiet(() -> { failure.queued(cityB, () -> cityB.autosave("SAVE1 city B history fails at the same month")); return null; });
            firstSaveB = Files.readAllBytes(files.saveFile(0));
            check("actual same-month autosave writes city B alone and backs up city A exactly", cityB.getLastSaveResult() != null
                    && cityB.getLastSaveResult().ok && cityB.getLastSaveResult().historyError != null
                    && !cityB.getLastSaveResult().whole() && autosaveWarning(cityB) && failure.attempts() == 1
                    && exactFile(backupOf(files.saveFile(0)), saveA)
                    && Arrays.equals(historyA, Files.readAllBytes(files.historyFile(0)))
                    && Double.compare(object(firstSaveB).get("cash").getAsDouble(), cityB.getCash()) == 0);
            quiet(() -> { failure.quit(cityB); return null; });
            check("Quit really fails history again at the same month and preserves every live city figure", cityB.getLastSaveResult() != null
                    && cityB.getLastSaveResult().ok && cityB.getLastSaveResult().historyError != null
                    && !cityB.getLastSaveResult().whole() && autosaveWarning(cityB) && failure.attempts() == 2 && expected.equals(figures(cityB))
                    && exactFile(backupOf(files.saveFile(0)), firstSaveB)
                    && Arrays.equals(historyA, Files.readAllBytes(files.historyFile(0))));
        }
        byte[] quitSaveB = Files.readAllBytes(files.saveFile(0));
        legacyPairControl("quiet", saveA, historyA, later.map(), false);
        legacyPairControl("known failure", quitSaveB, historyA, later.map(), true);
        Game mixed = new Game(files);
        quiet(() -> { mixed.loadGameSave(0); return null; });
        check("same-month reopen restores city B's exact figures and own graphs while retaining city A's different graphs separately",
                mixed.getLoadFailure() == null && expected.equals(figures(mixed))
                        && historyBDigest.equals(historyDigest(mixed.getHistorySave()))
                        && !historyADigest.equals(historyDigest(mixed.getHistorySave()))
                        && r15EarlierDigests(mixed).contains(historyADigest)
                        && Arrays.equals(quitSaveB, Files.readAllBytes(files.saveFile(0)))
                        && Arrays.equals(historyA, Files.readAllBytes(files.historyFile(0)))
                        && exactFile(backupOf(files.saveFile(0)), firstSaveB));
        check("same-month reopen retains the actual failed pair's warning and AUTOSAVE standing", autosaveWarning(mixed));
        quiet(() -> { mixed.autosave("SAVE1 complete same-owner fork pair"); mixed.awaitSaves(); return null; });
        byte[] beforeMatchingRetry = Files.readAllBytes(files.saveFile(0));
        byte[] beforeMatchingHistory = Files.readAllBytes(files.historyFile(0));
        check("a complete same-owner fork write repairs the pair with a coherent B backup while retaining displaced A graphs exactly",
                mixed.getLastSaveResult() != null && mixed.getLastSaveResult().whole()
                        && !mixed.getHistorySave().isUntrusted() && liveAutosaveWords(mixed).isEmpty()
                        && expected.equals(figures(mixed)) && coherentBackupHistory(files, 0, historyBDigest)
                        && exactRetainedHistory(files.historyFile(0), historyA)
                        && exactFile(backupOf(files.saveFile(0)), quitSaveB)
                        && savedPairTokenMatches(files, 0));
        Game stillForeign = new Game(files);
        quiet(() -> { stillForeign.loadGameSave(0); return null; });
        check("the repaired same-owner fork reopens with its own history and resolved pair warning",
                stillForeign.getLoadFailure() == null && !stillForeign.getHistorySave().isUntrusted()
                        && expected.equals(figures(stillForeign)) && liveAutosaveWords(stillForeign).isEmpty()
                        && historyBDigest.equals(historyDigest(stillForeign.getHistorySave()))
                        && r15EarlierDigests(stillForeign).contains(historyADigest)
                        && exactRetainedHistory(files.historyFile(0), historyA));
        quiet(() -> { cityB.autosave("SAVE1 matching city B retry"); cityB.awaitSaves(); return null; });
        check("a genuinely matching same-month retry writes city B's own graphs and settles the live warning",
                cityB.getLastSaveResult() != null && cityB.getLastSaveResult().whole() && liveAutosaveWords(cityB).isEmpty()
                        && historyBDigest.equals(historyDigest(cityB.getHistorySave()))
                        && !Arrays.equals(historyA, Files.readAllBytes(files.historyFile(0)))
                        && exactRetainedHistory(files.historyFile(0), beforeMatchingHistory)
                        && exactRetainedHistory(files.historyFile(0), historyA)
                        && exactFile(backupOf(files.saveFile(0)), beforeMatchingRetry)
                        && savedPairTokenMatches(files, 0));
        Game repaired = new Game(files);
        quiet(() -> { repaired.loadGameSave(0); return null; });
        check("matching same-month retry reopens city B's exact figures and graphs with its warning resolved",
                repaired.getLoadFailure() == null && expected.equals(figures(repaired))
                        && historyBDigest.equals(historyDigest(repaired.getHistorySave())) && liveAutosaveWords(repaired).isEmpty());
        foreignHistoryEconomyChecks();
        sameOwnerFutureYearChecks(earlierCity);
        directHistoryAfterPartialChecks(cityB);
    }

    /** Foreign graphs must never become the running city's permanent economic memory. */
    private static void foreignHistoryEconomyChecks() throws Exception {
        GameFiles aFiles = GameFiles.scratch("SAVE1-independent-A-surplus");
        Game a = quiet(() -> LongPlaytest.probeCity(aFiles, null));
        a.getAutoBuilder().setOn(false, a.getDecisions());
        a.getEconomyManager().getTaxPolicy().setIncomeTaxRate(TaxPolicy.MAX_INCOME_TAX);
        a.getEconomyManager().getTaxPolicy().setPropertyTaxRate(TaxPolicy.MAX_PROPERTY_TAX);
        a.setFundDial(0);
        boolean setupAudited = true;
        while (a.getMonth() < 22) {
            quiet(() -> { ReplayCheck.clockMonth(a); a.awaitSaves(); return null; });
            setupAudited &= audited(a);
        }
        SaveWriter.Job snapshotA = a.prepareSaveForChecks(10, "SAVE1 independently founded A month 22");
        check("independently founded A writes its genuine month 22 pair", setupAudited && quiet(() -> snapshotA.write().whole()));
        byte[] saveA = Files.readAllBytes(aFiles.saveFile(10)), historyA = Files.readAllBytes(aFiles.historyFile(10));
        byte[] mapA = Files.readAllBytes(aFiles.mapFile(10));
        Game measuredA = new Game(aFiles);
        withReadOnlySource(aFiles, () -> { quiet(() -> { measuredA.loadGameSave(10); return null; }); });
        double foreignSurplus = measuredA.operatingSurplusOverLastYear();
        double foreignBudget = measuredA.surplusOverLastYear();
        check("matching read-only A pair has a real positive operating year before any foreign load", foreignSurplus > 0
                && measuredA.getMonth() == 22 && sameSourceBytes(aFiles, saveA, historyA, mapA));

        GameFiles bFiles = GameFiles.scratch("SAVE1-independent-B-deficit");
        Game b = quiet(() -> LongPlaytest.probeCity(bFiles, null));
        TaxPolicy taxes = b.getEconomyManager().getTaxPolicy();
        taxes.setIncomeTaxRate(0); taxes.setPropertyTaxRate(0); taxes.setContributionRate(0);
        taxes.setEiPremiumRate(0); taxes.setHealthPremiumRate(0); taxes.setTuitionScale(0);
        taxes.setHealthFeeScale(0); taxes.setTransitFare(0); taxes.setFuelDuty(0);
        taxes.setEiBenefitRate(TaxPolicy.MAX_EI_BENEFIT); taxes.setPensionReplacement(TaxPolicy.MAX_REPLACEMENT);
        b.setFundDial(TreasuryFund.MAX_DIAL);
        quiet(b::getCityMap);
        b.setRecording(true); // Reuse these actual played months for recording recovery.
        while (b.getMonth() < 22) {
            quiet(() -> { ReplayCheck.clockMonth(b); b.awaitSaves(); return null; });
            setupAudited &= audited(b);
        }
        double borrowedBefore = b.getDebtManager().getAllPrincipal();
        quiet(() -> b.handleLongBondLogic(Math.max(100 * foreignSurplus, 20 * Game.FOUNDING_CASH), 30,
                Game.BUILD_BOND_GRANULE, Auction.Cap.FILL));
        check("independent B sells a real long bond whose recurring interest causes its deficit year",
                b.getDebtManager().getAllPrincipal() > borrowedBefore);
        JsonObject expectedB = figures(b);
        check("independently founded B reaches actual month 22 audited before A occupies its autosave", setupAudited && b.getMonth() == 22);
        quiet(() -> { b.autosave("SAVE1 complete recorded B month 22"); b.awaitSaves(); return null; });
        Path recordedFolder = b.recordingFolder();
        byte[] recordedB = Files.readAllBytes(recordedFolder.resolve(Recording.HISTORY_FILE));
        String recordedDigest = historyDigest(b.getHistorySave());
        check("recorded independent B keeps its complete native month 22 history before the actual failure",
                Recording.at(recordedFolder).lastMonth() == 22
                        && recordedDigest.equals(historyDigest(Recording.at(recordedFolder).history()))
                        && b.getHistorySave().months() > 2);
        check("actual A pair is written into B's autosave before the failed B history write", quiet(() ->
                new SaveWriter.Job(bFiles, 0, snapshotA.data(), snapshotA.history(), snapshotA.map()).write().whole()));
        byte[] autosaveA = Files.readAllBytes(bFiles.saveFile(0)), autosaveHistoryA = Files.readAllBytes(bFiles.historyFile(0));
        try (HistoryInstallFailureFixture failure = new HistoryInstallFailureFixture(bFiles, 0)) {
            quiet(() -> { failure.queued(b, () -> b.autosave("SAVE1 independent B city alone")); return null; });
            check("independent B fixture reaches the actual obstructed final history install", failure.attempts() == 1);
        }
        byte[] saveB = Files.readAllBytes(bFiles.saveFile(0)), map = Files.readAllBytes(bFiles.mapFile(0));
        check("independent B history really fails over A at the same month and keeps exact A backup bytes", b.getLastSaveResult() != null
                && b.getLastSaveResult().ok && b.getLastSaveResult().historyError != null && !b.getLastSaveResult().whole()
                && exactFile(backupOf(bFiles.saveFile(0)), autosaveA)
                && Arrays.equals(autosaveHistoryA, Files.readAllBytes(bFiles.historyFile(0)))
                && independentCityIds(object(saveA), object(saveB)));
        recordedB = Files.readAllBytes(recordedFolder.resolve(Recording.HISTORY_FILE));
        recordedHistoryRecoveryChecks(bFiles, b, snapshotA, recordedB, recordedDigest, expectedB);
        historyA = autosaveHistoryA;
        GameFiles files = conversionSource("SAVE1-foreign-history-economy", saveB, historyA, map);
        Game city = new Game(files);
        withReadOnlySource(files, () -> { quiet(() -> { city.loadGameSave(10); return null; }); });
        int loadedMonth = city.getMonth();
        JsonObject recoveredB = expectedB.deepCopy();
        recoveredB.addProperty("historyRows", 1);
        check("foreign economy loads actual independently founded B month 22 figures without changing source hashes",
                city.getLoadFailure() == null && loadedMonth == 22 && recoveredB.equals(figures(city))
                        && freshOwnPoint(city) && originalCount(files) == 0
                        && sameSourceBytes(files, saveB, historyA, map));
        HistorySave ownMonths = new HistorySave();
        boolean conserved = true, deficits = true, recorded = true;
        while (city.getMonth() < loadedMonth + Rollover.NETTING_MONTHS) {
            quiet(() -> { ReplayCheck.clockMonth(city); city.awaitSaves(); return null; });
            conserved &= audited(city);
            NationalAccounts accounts = city.getEconomyManager().getNationalAccounts();
            deficits &= accounts.getBalance() + accounts.getCapitalSpending() - accounts.getDebtExchangeGain() < 0;
            System.out.printf("SAVE1 B live deficit evidence: month %d, audited %s, operating %.9g, actual interest %.9g%n", city.getMonth(), audited(city),
                    accounts.getBalance() + accounts.getCapitalSpending() - accounts.getDebtExchangeGain(), accounts.getInterestExpense());
            ownMonths.recordMonth(city);
            recorded &= recordsOwnMonth(city, ownMonths);
        }
        check("foreign economy causes " + Rollover.NETTING_MONTHS + " real B operating deficits through month " + city.getMonth(),
                conserved && deficits && city.getMonth() == loadedMonth + Rollover.NETTING_MONTHS);
        check("every newly played B month has its own actual cash, surplus and GDP in live history", recorded);
        city.setCashForTest(Math.max(city.getCash(), 2 * foreignSurplus));
        double noteCash = Math.max(2 * foreignSurplus, 10 * city.fundingLot("Note"));
        quiet(() -> { city.handleTBillLogic(noteCash, 1, Game.BUILD_NOTE_GRANULE); return null; });
        Rollover.Plan plan = city.rolloverPlan();
        check("foreign economy fixture sells actual paper due after B's full deficit year", plan.due() > 0);
        int rolledAt = city.getMonth(); // The rollover books before Game.nextMonth increments the clock.
        quiet(() -> { ReplayCheck.clockMonth(city); city.awaitSaves(); return null; });
        double actualNetted = city.getRollover().getLastNetted();
        check("actual debt rollover uses B's deficit year and nets none of A's foreign surplus", audited(city)
                && city.getRollover().getLastMonth() == rolledAt && city.getMonth() == rolledAt + 1
                && Double.compare(city.getRollover().getLastDue(), plan.due()) == 0 && city.getRollover().getLastDue() > 0
                && plan.surplus() < 0 && city.getRollover().getLastNetted() == 0);
        System.out.printf("SAVE1 foreign economy evidence: B %d->%d, rollover booked %d, A budget %.9g operating %.9g, due %.9g, plan year %.9g, netted %.9g%n",
                loadedMonth, city.getMonth(), city.getRollover().getLastMonth(), foreignBudget, foreignSurplus, plan.due(), plan.surplus(), actualNetted);
        check("foreign economy leaves all original numbered source hashes exact", sameSourceBytes(files, saveB, historyA, map));
        freshWriterHistoryChecks("foreign", saveB, historyA, map, city.prepareSaveForChecks(0, "SAVE1 clean foreign replacement"));
    }

    /** Resume must recover B's own complete recording before a short fresh history can erase it. */
    private static void recordedHistoryRecoveryChecks(GameFiles files, Game b, SaveWriter.Job a,
            byte[] recordedB, String recordedDigest, JsonObject expectedB) throws Exception {
        Path folder = b.recordingFolder(), path = folder.resolve(Recording.HISTORY_FILE);
        HistorySave complete = b.getHistorySave().snapshot();
        recordedOverlayChecks(folder, a, 22);
        Game resumed = new Game(files);
        quiet(() -> { resumed.loadGameSave(0); resumed.resumeGame(); return null; });
        check("recorded B Resume recovers every owned row and exact model figure beside foreign A autosave history",
                resumed.getLoadFailure() == null && expectedB.equals(figures(resumed))
                        && recordedDigest.equals(historyDigest(resumed.getHistorySave()))
                        && complete.getMonth().equals(resumed.getHistorySave().getMonth())
                        && Arrays.equals(recordedB, Files.readAllBytes(path)));
        earlierHistoryChecks("foreign A before overwrite", resumed, historyDigest(a.history()));
        quiet(() -> { ReplayCheck.clockMonth(resumed); resumed.awaitSaves(); return null; });
        HistorySave expected = complete.snapshot();
        expected.recordMonth(resumed); // Native recorder supplies every last-month figure and its rounding.
        check("recorded B month 23 appends its own native point after every recovered row",
                resumed.getMonth() == 23 && audited(resumed) && expected.getMonth().equals(resumed.getHistorySave().getMonth())
                        && historyDigest(expected).equals(historyDigest(resumed.getHistorySave())));
        quiet(() -> { resumed.saveForQuit(); return null; });
        check("recorded B Quit retains every recovered graph after Resume and one played month",
                expected.getMonth().equals(Recording.at(folder).history().getMonth())
                        && historyDigest(expected).equals(historyDigest(Recording.at(folder).history())));
        boolean prefixKept = historyDigest(Recording.at(folder).history().cutAt(22)).equals(recordedDigest);
        check("recorded B month 23 and Quit preserve every original month 22 observation in a complete native checkpoint",
                prefixKept && recordedCheckpointKept(path, expected, 22, recordedDigest));
        earlierHistoryChecks("foreign A after first overwrite", resumed, historyDigest(a.history()));
        Game restarted = new Game(files);
        quiet(() -> { restarted.loadGameSave(0); return null; });
        earlierHistoryChecks("foreign A after restart", restarted, historyDigest(a.history()));
        HistorySave shorter = complete.cutAt(complete.getMonth().get(0));
        slotHistoryCoverageChecks(b.prepareSaveForChecks(10, "SAVE1 direct slot history guard"));
        for (boolean goodInBackup : List.of(false, true)) {
            GameFiles guard = GameFiles.scratch("SAVE1-recording-longer-" + goodInBackup);
            Path destination = guard.recordingsDirectory().resolve("longer-owned").resolve(Recording.HISTORY_FILE);
            Files.createDirectories(destination.getParent());
            Files.write(destination, recordedB);
            if (goodInBackup) {
                Files.delete(destination);
                gzip(destination, new GsonBuilder().create().toJson(shorter).getBytes(StandardCharsets.UTF_8));
                Files.write(backupOf(destination), recordedB);
            }
            byte[] before = Files.readAllBytes(destination);
            byte[] backup = Files.isRegularFile(backupOf(destination)) ? Files.readAllBytes(backupOf(destination)) : null;
            quiet(() -> Recording.historyTask(guard, destination.getParent(), shorter).write());
            check("shorter proven recording write preserves exact longer owned " + (goodInBackup ? "backup" : "current") + " bytes",
                    Arrays.equals(before, Files.readAllBytes(destination))
                            && (backup == null ? Files.notExists(backupOf(destination))
                                    : exactFile(backupOf(destination), backup))
                            && exactEitherGeneration(destination, recordedB));
        }
        System.out.printf("SAVE1 recorded B recovery evidence: month 22->%d, original rows %d, live rows %d, recording rows %d, every original observation retained %s%n",
                resumed.getMonth(), complete.months(), resumed.getHistorySave().months(), Recording.at(folder).history().months(), prefixKept);
        System.out.printf("SAVE1 recorded B raw evidence: good SHA256 %s, current SHA256 %s, backup SHA256 %s%n",
                hash(recordedB), fileHash(path), Files.exists(backupOf(path)) ? fileHash(backupOf(path)) : "absent");
    }

    private static boolean exactEitherGeneration(Path path, byte[] expected) throws IOException {
        return Files.exists(path) && Arrays.equals(expected, Files.readAllBytes(path))
                || Files.exists(backupOf(path)) && exactFile(backupOf(path), expected);
    }

    private static boolean exactRetainedHistory(Path path, byte[] expected) throws Exception {
        Path original = path.resolveSibling(path.getFileName() + ".unreadable-history." + hash(expected) + ".original");
        return exactEitherGeneration(path, expected)
                || Files.isRegularFile(original) && Arrays.equals(expected, Files.readAllBytes(original));
    }

    /** Either complete native checkpoint may carry the extra month; every original observation must remain exact. */
    private static boolean recordedCheckpointKept(Path path, HistorySave expected, int prefixMonth, String prefixDigest) throws Exception {
        String whole = historyDigest(expected);
        for (Path candidate : List.of(path, backupOf(path))) if (Files.isRegularFile(candidate)) {
            HistorySave checkpoint = new com.google.gson.Gson().fromJson(
                    new String(unzip(candidate), StandardCharsets.UTF_8), HistorySave.class);
            if (expected.getMonth().equals(checkpoint.getMonth()) && whole.equals(historyDigest(checkpoint))
                    && prefixDigest.equals(historyDigest(checkpoint.cutAt(prefixMonth)))) return true;
        }
        return false;
    }

    /** Opening the reachable separate graph source must preserve every observation without changing accepted model history. */
    private static void earlierHistoryChecks(String label, Game city, String expected) throws Exception {
        String accepted = historyDigest(city.getHistorySave());
        boolean found = r15EarlierDigests(city).contains(expected);
        check(label + " keeps the exact earlier graphs reachable separately from model history",
                city.hasEarlierHistory() && found
                        && accepted.equals(historyDigest(city.getHistorySave())));
    }

    /** Direct slot writes have no deliberate rewind authority and cannot destroy the only complete owned generation. */
    private static void slotHistoryCoverageChecks(SaveWriter.Job source) throws Exception {
        var gson = new GsonBuilder().create();
        for (int slot : List.of(0, 10)) for (String arrangement : List.of("current", "backup", "direct backup")) {
            GameFiles files = GameFiles.scratch("SAVE1-slot-history-coverage-" + slot + "-" + arrangement.replace(' ', '-'));
            SaveWriter.Job seed = new SaveWriter.Job(files, slot, source.data(), source.history(), source.map());
            check("slot " + slot + " " + arrangement + " guard begins with a real whole owned pair", quiet(seed::write).whole());
            Path current = files.historyFile(slot), backup = backupOf(current);
            byte[] good = Files.readAllBytes(current);
            HistorySave shortPoint = seed.history().cutAt(seed.history().getMonth().get(0));
            byte[] shortBytes = gson.toJson(shortPoint).getBytes(StandardCharsets.UTF_8);
            if (!arrangement.equals("current")) Files.write(backup, good);
            if (arrangement.equals("backup")) Files.write(current, shortBytes);
            byte[] beforeCurrent = Files.readAllBytes(current);
            byte[] beforeBackup = Files.isRegularFile(backup) ? Files.readAllBytes(backup) : null;
            Path target = arrangement.equals("direct backup") ? backup : current;
            GameFiles.Result result = quiet(() -> files.write(target, shortBytes));
            check("direct slot " + slot + " shorter history write preserves exact longer owned " + arrangement + " bytes",
                    !result.ok && Arrays.equals(beforeCurrent, Files.readAllBytes(current))
                            && (beforeBackup == null ? Files.notExists(backup) : exactFile(backup, beforeBackup))
                            && exactEitherGeneration(current, good));
        }
    }

    /** Exercise the actual G layer's model read: foreign raw master rows must stay outside its population and GDP lines. */
    private static void recordedOverlayChecks(Path sourceFolder, SaveWriter.Job a, int month) throws Exception {
        for (boolean legacy : List.of(false, true)) {
            GameFiles files = GameFiles.scratch("SAVE1-recording-G-foreign-" + legacy);
            Path folder = files.recordingsDirectory().resolve("foreign-overlay");
            Files.createDirectories(folder);
            Recording original = Recording.at(sourceFolder);
            Files.copy(original.monthFile(month), folder.resolve(original.monthFile(month).getFileName()));
            HistorySave foreign = a.history().snapshot();
            if (legacy) {
                JsonObject json = new GsonBuilder().create().toJsonTree(foreign).getAsJsonObject();
                json.remove("cityId"); json.remove("savePairToken");
                foreign = new com.google.gson.Gson().fromJson(json, HistorySave.class);
            }
            HistorySave raw = foreign;
            check("G overlay " + (legacy ? "legacy" : "owned") + " foreign fixture writes real A graphs beside a recorded B month",
                    quiet(() -> Recording.historyTask(files, folder, raw).write().ok));
            byte[] history = Files.readAllBytes(folder.resolve(Recording.HISTORY_FILE));
            byte[] city = Files.readAllBytes(Recording.at(folder).monthFile(month));
            ReplayCity replay = new ReplayCity(Recording.at(folder));
            check("G overlay foreign recorded B loads while keeping A's raw graphs outside its accepted model", quiet(() -> replay.loadWhole(month)) == null
                    && replay.game().getHistorySave().months() <= 1
                    && !historyDigest(raw).equals(historyDigest(replay.game().getHistorySave())));
            Class<?> type = Class.forName("ham.citybuildersim.ui.ReplayGraphLayer");
            var constructor = type.getDeclaredConstructors()[0]; constructor.setAccessible(true);
            Object layer = constructor.newInstance(null, null);
            var load = type.getDeclaredMethod("load", ReplayCity.class); load.setAccessible(true); load.invoke(layer, replay);
            boolean accepted = true;
            for (String field : List.of("people", "output")) {
                var member = type.getDeclaredField(field); member.setAccessible(true);
                ReplayGraphs.Line line = (ReplayGraphs.Line) member.get(layer);
                ReplayGraphs.Line own = ReplayGraphs.of(replay.game().getHistorySave(), line.key(), month, month, field.equals("output"));
                accepted &= Arrays.equals(line.months(), own.months()) && Arrays.equals(line.values(), own.values())
                        && Double.compare(line.max(), own.max()) == 0;
            }
            check("G overlay " + (legacy ? "legacy" : "owned") + " population and GDP read only the replay model's accepted history", accepted);
            check("G overlay rejects foreign graphs without changing exact recorded city or history bytes",
                    Arrays.equals(history, Files.readAllBytes(folder.resolve(Recording.HISTORY_FILE)))
                            && Arrays.equals(city, Files.readAllBytes(Recording.at(folder).monthFile(month)))
                            && Files.notExists(backupOf(folder.resolve(Recording.HISTORY_FILE))));
        }
    }

    /** Native foundings mint different stable identities without fixture stamping. */
    private static boolean independentCityIds(JsonObject a, JsonObject b) {
        var first = a.get("cityId");
        var second = b.get("cityId");
        return first != null && second != null && !first.isJsonNull() && !second.isJsonNull()
                && !first.getAsString().isBlank() && !second.getAsString().isBlank() && !first.equals(second);
    }

    /** A native recorder supplies the game's own rounding; the fixture never reconstructs a history formula. */
    private static boolean recordsOwnMonth(Game city, HistorySave own) {
        int at = city.getHistorySave().getMonth().indexOf(city.getMonth());
        if (at < 0) return false;
        for (String name : List.of("cash", "surplus", "gdp")) {
            double[] actual = city.getHistorySave().aligned(name), expected = own.aligned(name);
            if (at >= actual.length || expected.length == 0
                    || Double.compare(actual[at], expected[expected.length - 1]) != 0) return false;
        }
        return true;
    }

    /* SAVE1 R15: native observations are shared by the six regressions and the path table.
     * The only extra simulation is the three months of an actual divergent fork. */
    private static void r15Regressions(SaveWriter.Job early, SaveWriter.Job later) throws Exception {
        int earlierMonth = early.data().getMonth(), laterMonth = later.data().getMonth(), forkEnd = earlierMonth + 3;
        GameFiles files = GameFiles.scratch("SAVE1-R15-older-numbered-fork");
        r15Write(files, 10, early); r15Write(files, 0, later);
        byte[] numbered = Files.readAllBytes(files.saveFile(10));
        byte[] numberedHistory = Files.readAllBytes(files.historyFile(10));
        byte[] numberedMap = Files.readAllBytes(files.mapFile(10));
        byte[] oldAutosaveHistory = Files.readAllBytes(files.historyFile(0));
        Game fork = new Game(files);
        quiet(() -> { fork.loadGameSave(10); fork.resumeGame(); return null; });
        fork.getEconomyManager().getTaxPolicy().setPropertyTaxRate(TaxPolicy.MAX_PROPERTY_TAX);
        fork.getEconomyManager().getTaxPolicy().setIncomeTaxRate(0);
        HistorySave expected = early.history().snapshot();
        boolean conserved = true;
        for (int month = earlierMonth + 1; month <= forkEnd; month++) {
            quiet(() -> { ReplayCheck.clockMonth(fork); fork.awaitSaves(); return null; });
            expected.recordMonth(fork);
            conserved &= fork.getMonth() == month && audited(fork) && recordsOwnMonth(fork, expected);
        }
        SaveWriter.Job divergent = fork.prepareSaveForChecks(0, "SAVE1 R15 genuine divergent month " + forkEnd);
        String forkDigest = historyDigest(expected);
        check("R15-1 fixture really diverges at native months " + (earlierMonth + 1) + " to " + forkEnd + " with every money audit", conserved
                && forkEnd < laterMonth && !forkDigest.equals(historyDigest(later.history().cutAt(forkEnd))));
        quiet(() -> { fork.saveForQuit(); return null; });
        Game resumed = new Game(files);
        quiet(() -> { resumed.loadGameSave(0); resumed.resumeGame(); return null; });
        check("R15-1 numbered " + earlierMonth + " over owned autosave " + laterMonth
                        + " Quit and Resume retain every divergent month " + (earlierMonth + 1) + " to " + forkEnd,
                resumed.getLoadFailure() == null && resumed.getMonth() == forkEnd
                        && figures(fork).equals(figures(resumed))
                        && forkDigest.equals(historyDigest(resumed.getHistorySave()))
                        && expected.getMonth().equals(resumed.getHistorySave().getMonth())
                        && !hasFutureHistory(resumed) && strictlyOrdered(resumed.getHistorySave()));
        check("R15-1 Quit keeps exact numbered inputs and the abandoned autosave observations durably",
                Arrays.equals(numbered, Files.readAllBytes(files.saveFile(10)))
                        && Arrays.equals(numberedHistory, Files.readAllBytes(files.historyFile(10)))
                        && Arrays.equals(numberedMap, Files.readAllBytes(files.mapFile(10)))
                        && r15BytesReachable(files, oldAutosaveHistory));
        r15LegacyInterrupted(later);
        convertedFirstCityInterruptedChecks(early, later);
        r15UnrelatedAutosaveWarning(later);
        r15EarlierLegacyRecording(early, later);
        r15NumberedWarning(early, later);
        r15AllEarlier(early, later, divergent);
        r15PathMatrix(early, later);
        r16Regressions(early, files);
    }

    /** Real native writes exercise stale windows, lost sidecars and a selected rotating backup. */
    private static void r16Regressions(SaveWriter.Job early, GameFiles forkFiles) throws Exception {
        r17BackupBundle(early);
        r17ResumeQuit(early);
        r16ConcurrentWindows(early);
        GameFiles adoptedFiles = GameFiles.scratch("SAVE1-R16-first-adopted-city");
        r15Legacy(adoptedFiles, 10, early);
        Game adopted = new Game(adoptedFiles);
        quiet(() -> { adopted.loadGameSave(10); adopted.saveGame(10, "R16 first adopted save"); return null; });
        check("R16-2 adopted source is its actual first complete native save", adopted.getLastSaveResult() != null
                && adopted.getLastSaveResult().whole() && !r15OriginHashes(adoptedFiles).isEmpty());
        r16CityOnlyRestore("adopted", adoptedFiles, 10);
        r16CityOnlyRestore("forked", forkFiles, 0);
        r16SelectedBackupRotation(early);
    }

    private static void r16Diverge(Game city) {
        city.getEconomyManager().getTaxPolicy().setPropertyTaxRate(TaxPolicy.MAX_PROPERTY_TAX);
        city.getEconomyManager().getTaxPolicy().setIncomeTaxRate(0);
    }

    private static boolean r16Months(Game city, int through) throws Exception {
        boolean conserved = true;
        while (city.getMonth() < through) {
            quiet(() -> { ReplayCheck.clockMonth(city); city.awaitSaves(); return null; });
            conserved &= audited(city);
        }
        return conserved && city.getMonth() == through;
    }

    /** Observe the real skip's audit at every close, after the model has struck it. */
    private static final class R17AuditedGame extends Game {
        int auditedCloses;
        boolean everyClose = true;
        R17AuditedGame(GameFiles files) { super(files); }
        @Override public void recordMonth() {
            super.recordMonth();
            auditedCloses++;
            everyClose &= audited(this);
        }
    }

    /** Resume, three clock turns and one actual skip must rotate one complete return point. */
    private static void r17BackupBundle(SaveWriter.Job early) throws Exception {
        GameFiles files = GameFiles.scratch("SAVE1-R17-backup-bundle");
        r15Write(files, 0, early);
        byte[] city19 = Files.readAllBytes(files.saveFile(0));
        R17AuditedGame city = new R17AuditedGame(files);
        quiet(() -> { city.loadGameSave(0); city.resumeGame(); return null; });
        city.useSaveClockForChecks(() -> 0L);
        boolean clock = r16Months(city, early.data().getMonth() + 3);
        HistorySave history22 = city.getHistorySave().snapshot();
        JsonObject figures22 = figures(city);
        byte[] map22 = city.prepareSaveForChecks(0, "R17 pre-skip figures").map();
        check("R17-1 fixture resumes actual A19 and plays audited 20-22 without replacing its autosave",
                early.data().getMonth() == 19 && clock && city.getMonth() == 22
                        && Arrays.equals(city19, Files.readAllBytes(files.saveFile(0)))
                        && history22.getMonth().containsAll(List.of(20, 21, 22)));
        int skipped = quiet(() -> city.simulateMonths(5));
        city.awaitSaves();
        check("R17-1 the actual five-month skip writes a complete month 27 and audits all eight real closes",
                skipped == 5 && city.getMonth() == 27 && city.everyClose && city.auditedCloses == 8
                        && city.getLastSaveResult() != null && city.getLastSaveResult().whole()
                        && savedPairTokenMatches(files, 0));
        Path cityBak = backupOf(files.saveFile(0)), historyBak = backupOf(files.historyFile(0)), mapBak = backupOf(files.mapFile(0));
        check("R17-1 the backup actually moves to the pre-skip city 22, rather than keeping A19",
                Files.isRegularFile(cityBak) && object(Files.readAllBytes(cityBak)).get("month").getAsInt() == 22
                        && !Arrays.equals(city19, Files.readAllBytes(cityBak)));
        boolean whole = Files.isRegularFile(cityBak) && Files.isRegularFile(historyBak) && Files.isRegularFile(mapBak);
        if (whole) {
            JsonObject backedCity = object(Files.readAllBytes(cityBak)), backedHistory = object(Files.readAllBytes(historyBak));
            whole = backedCity.get("savePairToken").equals(backedHistory.get("savePairToken"))
                    && historyDigest(history22).equals(historyDigest(new com.google.gson.Gson().fromJson(backedHistory, HistorySave.class)))
                    && Arrays.equals(map22, Files.readAllBytes(mapBak));
        }
        check("R17-1 all three rolling backups form the same complete native month 22 bundle", whole);
        if (Files.isRegularFile(cityBak) && Files.isRegularFile(historyBak) && Files.isRegularFile(mapBak)) {
            GameFiles restored = GameFiles.scratch("SAVE1-R17-restored-three-backups");
            Files.createDirectories(restored.savesDirectory());
            Files.copy(cityBak, restored.saveFile(0)); Files.copy(historyBak, restored.historyFile(0)); Files.copy(mapBak, restored.mapFile(0));
            Game reopened = new Game(restored);
            quiet(() -> { reopened.loadGameSave(0); reopened.resumeGame(); return null; });
            check("R17-1 restoring all three actual backups restores city 22 and every observation including months 20-21",
                    reopened.getLoadFailure() == null && reopened.getMonth() == 22
                            && figures22.equals(figures(reopened)) && !hasFutureHistory(reopened)
                            && historyDigest(history22).equals(historyDigest(reopened.getHistorySave()))
                            && historyDigest(history22.cutAt(21)).equals(historyDigest(reopened.getHistorySave().cutAt(21)))
                            && reopened.getHistorySave().getMonth().containsAll(List.of(20, 21)));
        }
    }

    /** A complete short native pair outranks a longer ancestor brought in through another slot. */
    private static void r17ExactShortPair(SaveWriter.Job early) throws Exception {
        GameFiles ancestor = GameFiles.scratch("SAVE1-R17-intact-A19");
        r15Write(ancestor, 10, early);
        JsonObject native19 = object(Files.readAllBytes(ancestor.saveFile(10)));
        check("R18-3 the intact native A19 source has no historyOrigin and has its complete actual pair",
                early.data().getMonth() == 19 && (!native19.has("historyOrigin") || native19.get("historyOrigin").isJsonNull())
                        && savedPairTokenMatches(ancestor, 10) && r15OriginHashes(ancestor).isEmpty());
        Map<String, String> original19 = ReplayCheck.hashes(ancestor.getDirectory());
        GameFiles files = GameFiles.scratch("SAVE1-R17-city-map-only-B22");
        Files.createDirectories(files.savesDirectory());
        Files.copy(ancestor.saveFile(10), files.saveFile(0)); Files.copy(ancestor.mapFile(10), files.mapFile(0));
        Game b = new Game(files);
        quiet(() -> { b.loadGameSave(0); b.resumeGame(); return null; });
        check("R17-2 fixture restores only A19 city and map, without its graphs or native origin",
                b.getLoadFailure() == null && b.getMonth() == 19 && Files.notExists(files.historyFile(0))
                        && r15OriginHashes(files).isEmpty());
        check("R18-3 a native city/map-only restore starts with its own A19 point and a factual missing-history notice",
                b.getLoadFailure() == null && freshOwnPoint(b) && savedPairWords(liveAutosaveWords(b), 19, -1));
        r16Diverge(b);
        boolean conserved = r16Months(b, 22);
        HistorySave own = b.getHistorySave().snapshot();
        JsonObject expected = figures(b);
        quiet(() -> { b.saveForQuit(); return null; });
        check("R17-2 the city/map-only restore really plays audited B20-22 and writes a complete short native pair",
                conserved && b.getLastSaveResult() != null && b.getLastSaveResult().whole()
                        && savedPairTokenMatches(files, 0) && own.getMonth().containsAll(List.of(19, 20, 21, 22))
                        && own.months() < early.history().months());
        byte[] cityB = Files.readAllBytes(files.saveFile(0)), historyB = Files.readAllBytes(files.historyFile(0));
        for (Path path : List.of(ancestor.saveFile(10), ancestor.historyFile(10), ancestor.mapFile(10)))
            Files.copy(path, files.savesDirectory().resolve(path.getFileName()));
        Map<String, String> before = ReplayCheck.hashes(files.savesDirectory());
        Game reopened = new Game(files);
        quiet(() -> { reopened.loadGameSave(0); reopened.resumeGame(); return null; });
        check("R17-2 the exact B22 pair wins every graph row over the longer intact A19 pair in slot 10",
                reopened.getLoadFailure() == null && reopened.getMonth() == 22 && expected.equals(figures(reopened))
                        && own.getMonth().equals(reopened.getHistorySave().getMonth())
                        && historyDigest(own).equals(historyDigest(reopened.getHistorySave()))
                        && !hasFutureHistory(reopened) && strictlyOrdered(reopened.getHistorySave()));
        check("R17-2 selecting the exact pair leaves B22 and the intact A19 namespace byte for byte unchanged",
                Arrays.equals(cityB, Files.readAllBytes(files.saveFile(0)))
                        && Arrays.equals(historyB, Files.readAllBytes(files.historyFile(0)))
                        && before.equals(ReplayCheck.hashes(files.savesDirectory())));
        DataSave acceptedB = new com.google.gson.Gson().fromJson(Files.readString(files.saveFile(0)), DataSave.class);
        byte[] fullA19 = Files.readAllBytes(files.historyFile(10));
        check("R18-3 Save As destination really contains the restored full A19 pair before the short B22 overwrite",
                exactFile(files.saveFile(10), Files.readAllBytes(ancestor.saveFile(10)))
                        && exactFile(files.mapFile(10), Files.readAllBytes(ancestor.mapFile(10)))
                        && savedPairTokenMatches(files, 10) && Arrays.equals(fullA19, Files.readAllBytes(ancestor.historyFile(10)))
                        && own.months() < early.history().months());
        GameFiles.Result saved = quiet(() -> reopened.saveGame(10, "R18 short B22 over restored full A19"));
        check("R18-3 exact short B22 Save As over restored full A19 succeeds as a whole native pair", saved.whole());
        boolean ownFork = false, ancestorReachable = false;
        if (saved.whole()) {
            Game after = new Game(files);
            quiet(() -> { after.loadGameSave(10); after.resumeGame(); return null; });
            DataSave written = new com.google.gson.Gson().fromJson(Files.readString(files.saveFile(10)), DataSave.class);
            ownFork = after.getLoadFailure() == null && expected.equals(figures(after))
                    && own.getMonth().equals(after.getHistorySave().getMonth())
                    && historyDigest(own).equals(historyDigest(after.getHistorySave()))
                    && r16ForkedAt(acceptedB.getTimelineId(), 22, written)
                    && r16ForkedAt(native19.get("timelineId").getAsString(), 19, written)
                    && savedPairTokenMatches(files, 10) && strictlyOrdered(after.getHistorySave()) && !hasFutureHistory(after);
            ancestorReachable = r15EarlierDigests(after).contains(historyDigest(early.history()))
                    && r15BytesReachable(files, fullA19);
        }
        check("R18-3 Save As reopens every exact own B19-22 observation on a distinct timeline", ownFork);
        check("R18-3 the displaced full A19 remains byte-exact and independently reachable after Save As",
                ancestorReachable && original19.equals(ReplayCheck.hashes(ancestor.getDirectory()))
                        && Arrays.equals(cityB, Files.readAllBytes(files.saveFile(0)))
                        && Arrays.equals(historyB, Files.readAllBytes(files.historyFile(0))));
    }

    /** Two physical copies can independently advance one formerly latest generation without sharing their heads. */
    private static void r18CopiedFolderRestore(SaveWriter.Job early) throws Exception {
        GameFiles seed = GameFiles.scratch("SAVE1-R18-two-folder-native-A19");
        r15Write(seed, 0, early);
        DataSave seedCity = new com.google.gson.Gson().fromJson(Files.readString(seed.saveFile(0)), DataSave.class);
        GameFiles bFiles = GameFiles.scratch("SAVE1-R18-physical-folder-B");
        GameFiles cFiles = GameFiles.scratch("SAVE1-R18-physical-folder-C");
        r18CopyFolder(seed, bFiles); r18CopyFolder(seed, cFiles);
        Map<String, String> seedBytes = ReplayCheck.hashes(seed.getDirectory());
        check("R18-2 two real managed folders contain byte-exact copies of the latest complete native A19 folder",
                seedBytes.equals(ReplayCheck.hashes(bFiles.getDirectory()))
                        && seedBytes.equals(ReplayCheck.hashes(cFiles.getDirectory()))
                        && savedPairTokenMatches(bFiles, 0) && savedPairTokenMatches(cFiles, 0));
        Game b = new Game(bFiles), c = new Game(cFiles);
        quiet(() -> { b.loadGameSave(0); b.resumeGame(); c.loadGameSave(0); c.resumeGame(); return null; });
        b.useSaveClockForChecks(() -> 0L); c.useSaveClockForChecks(() -> 0L);
        r16Diverge(b);
        c.getEconomyManager().getTaxPolicy().setPropertyTaxRate(0);
        c.getEconomyManager().getTaxPolicy().setIncomeTaxRate(TaxPolicy.MAX_INCOME_TAX);
        boolean conserved = r16Months(b, 22) & r16Months(c, 24);
        HistorySave ownB = b.getHistorySave().snapshot(), ownC = c.getHistorySave().snapshot();
        JsonObject cityB = r18CityFigures(b);
        quiet(() -> { b.saveForQuit(); c.saveForQuit(); return null; });
        DataSave savedB = new com.google.gson.Gson().fromJson(Files.readString(bFiles.saveFile(0)), DataSave.class);
        DataSave savedC = new com.google.gson.Gson().fromJson(Files.readString(cFiles.saveFile(0)), DataSave.class);
        boolean diverged = true;
        for (int month = 20; month <= 22; month++) {
            int bi = ownB.getMonth().indexOf(month), ci = ownC.getMonth().indexOf(month);
            diverged &= bi >= 0 && ci >= 0 && Double.compare(ownB.aligned("cash")[bi], ownC.aligned("cash")[ci]) != 0;
        }
        check("R18-2 copied folders really play all eight audited B20-22 and C20-24 closes with different cash at every overlapping month",
                conserved && b.getLoadFailure() == null && c.getLoadFailure() == null && diverged
                        && b.getLastSaveResult() != null && b.getLastSaveResult().whole()
                        && c.getLastSaveResult() != null && c.getLastSaveResult().whole()
                        && savedPairTokenMatches(bFiles, 0) && savedPairTokenMatches(cFiles, 0));
        check("R18-2 each copied folder's first actual write owns a distinct branch of the copied A19 generation",
                !java.util.Objects.equals(savedB.getTimelineId(), savedC.getTimelineId())
                        && r16ForkedAt(seedCity.getTimelineId(), 19, savedB)
                        && r16ForkedAt(seedCity.getTimelineId(), 19, savedC));
        Map<String, String> bBefore = ReplayCheck.hashes(bFiles.getDirectory());
        byte[] cHistory = Files.readAllBytes(cFiles.historyFile(0));
        Files.copy(bFiles.saveFile(0), cFiles.saveFile(0), java.nio.file.StandardCopyOption.REPLACE_EXISTING);
        Files.copy(bFiles.mapFile(0), cFiles.mapFile(0), java.nio.file.StandardCopyOption.REPLACE_EXISTING);
        Map<String, String> restoredBytes = ReplayCheck.hashes(cFiles.getDirectory());
        check("R18-2 actual file restore replaces only C's city and map with B22 beside its unchanged C24 graphs",
                exactFile(cFiles.saveFile(0), Files.readAllBytes(bFiles.saveFile(0)))
                        && exactFile(cFiles.mapFile(0), Files.readAllBytes(bFiles.mapFile(0)))
                        && exactFile(cFiles.historyFile(0), cHistory)
                        && !savedB.getSavePairToken().equals(savedC.getSavePairToken()));
        Game restored = new Game(cFiles);
        withReadOnlySource(cFiles, 0, () -> { quiet(() -> { restored.loadGameSave(0); restored.resumeGame(); return null; }); });
        r18RestoredComponents("initial restore", restored, cityB, ownB);
        HistorySave available = ownB.cutAt(19);
        Notice availability = restored.getInbox().live("saved-history-unavailable");
        check("R18-2 recovery retains the exact proven A2-19 axis and every observation with a factual notice instead of inventing B22 flows",
                restored.getLoadFailure() == null && available.getMonth().equals(restored.getHistorySave().getMonth())
                        && !restored.getHistorySave().getMonth().contains(22)
                        && historyDigest(available).equals(historyDigest(restored.getHistorySave()))
                        && availability != null && Notice.SaveContext.of(cFiles.saveFile(0), savedB.getCityId()).equals(availability.saveContext())
                        && availability.getBody().stream().anyMatch(line -> line.contains("not available")));
        check("R18-2 restored B22 loads its exact city and never imports any different C20-22 graph observation into model history",
                restored.getLoadFailure() == null && cityB.equals(r18CityFigures(restored))
                        && r18OwnRowsAfter(restored.getHistorySave(), ownB, 19) && !hasFutureHistory(restored)
                        && strictlyOrdered(restored.getHistorySave()));
        check("R18-2 discovering the restored folder leaves B, C's retained observations and the original A19 folder byte-exact",
                restoredBytes.equals(ReplayCheck.hashes(cFiles.getDirectory()))
                        && bBefore.equals(ReplayCheck.hashes(bFiles.getDirectory()))
                        && seedBytes.equals(ReplayCheck.hashes(seed.getDirectory())));
        HistorySave accepted = restored.getHistorySave().snapshot();
        quiet(() -> { restored.saveForQuit(); return null; });
        boolean forked = restored.getLastSaveResult() != null && restored.getLastSaveResult().whole();
        if (forked) {
            DataSave written = new com.google.gson.Gson().fromJson(Files.readString(cFiles.saveFile(0)), DataSave.class);
            Game reopened = new Game(cFiles);
            quiet(() -> { reopened.loadGameSave(0); reopened.resumeGame(); return null; });
            r18RestoredComponents("Quit reopen", reopened, cityB, ownB);
            forked = !java.util.Objects.equals(savedB.getTimelineId(), written.getTimelineId())
                    && !java.util.Objects.equals(savedC.getTimelineId(), written.getTimelineId())
                    && reopened.getLoadFailure() == null && cityB.equals(r18CityFigures(reopened))
                    && historyDigest(accepted).equals(historyDigest(reopened.getHistorySave()))
                    && r18OwnRowsAfter(reopened.getHistorySave(), ownB, 19) && !hasFutureHistory(reopened)
                    && savedPairTokenMatches(cFiles, 0) && r15BytesReachable(cFiles, cHistory);
        }
        check("R18-2 the first real Quit forks a distinct folder timeline with only B's observations and preserves the complete C24 graphs", forked);
        if (forked) {
            JsonObject generation = object(Files.readAllBytes(cFiles.saveFile(0)));
            Map<String, String> origins = r15OriginHashes(cFiles);
            Map<Path, String> originals = originalHashes(cFiles);
            Map<String, String> recordings = ReplayCheck.hashes(cFiles.recordingsDirectory());
            String acceptedDigest = historyDigest(accepted), foreignDigest = historyDigest(ownC);
            List<Integer> acceptedAxis = List.copyOf(accepted.getMonth());
            Notice.SaveContext context = Notice.SaveContext.of(cFiles.saveFile(0), savedB.getCityId());
            SavedTimeline.Context previous = SavedTimeline.context(new com.google.gson.Gson().fromJson(generation, DataSave.class));
            for (int sitting = 1; sitting <= 2; sitting++) {
                String label = "R18-2 proven-prefix same-month Resume/Quit " + sitting;
                Game continued = new Game(cFiles);
                quiet(() -> { continued.loadGameSave(0); continued.resumeGame(); return null; });
                SavedTimeline.Loaded parent = continued.liveSaveForChecks().writeSession().loaded;
                quiet(() -> { continued.saveForQuit(); return null; });
                JsonObject saved = object(Files.readAllBytes(cFiles.saveFile(0)));
                HistorySave writtenHistory = new com.google.gson.Gson().fromJson(Files.readString(cFiles.historyFile(0)), HistorySave.class);
                check(label + " completes its actual matching native pair without playing another month",
                        continued.getLoadFailure() == null && continued.getMonth() == 22
                                && continued.getLastSaveResult() != null && continued.getLastSaveResult().whole()
                                && savedPairTokenMatches(cFiles, 0));
                Game verified = new Game(cFiles);
                quiet(() -> { verified.loadGameSave(0); verified.resumeGame(); return null; });
                check(label + " proves the exact loaded child cutoff and retains its existing native origin",
                        parent != null && previous.equals(parent.city())
                                && SaveFileCheck.loadedChild(parent, new com.google.gson.Gson().fromJson(saved, DataSave.class))
                                && java.util.Objects.equals(generation.get("historyOrigin"), saved.get("historyOrigin")));
                previous = SavedTimeline.context(new com.google.gson.Gson().fromJson(saved, DataSave.class));
                check(label + " reopens every exact city figure and accepted prefix observation with its original axis",
                        continued.getLoadFailure() == null && verified.getLoadFailure() == null && verified.getMonth() == 22
                                && cityB.equals(r18CityFigures(continued)) && cityB.equals(r18CityFigures(verified))
                                && acceptedAxis.equals(continued.getHistorySave().getMonth())
                                && acceptedAxis.equals(verified.getHistorySave().getMonth())
                                && acceptedAxis.equals(writtenHistory.getMonth())
                                && acceptedDigest.equals(historyDigest(continued.getHistorySave()))
                                && acceptedDigest.equals(historyDigest(verified.getHistorySave()))
                                && acceptedDigest.equals(historyDigest(writtenHistory))
                                && r18OwnRowsAfter(verified.getHistorySave(), ownB, 19)
                                && !hasFutureHistory(verified) && strictlyOrdered(verified.getHistorySave()));
                boolean standingNotice = true;
                for (Game observed : List.of(continued, verified)) {
                    Notice notice = observed.getInbox().live("saved-history-unavailable");
                    standingNotice &= notice != null && context.equals(notice.saveContext())
                            && notice.getBody().stream().anyMatch(line -> line.contains("not available"));
                }
                check(label + " retains the factual missing-history notice for this exact source context", standingNotice);
                check(label + " adds no permanent origin or archive and keeps C24 separately labelled and byte-exact",
                        origins.equals(r15OriginHashes(cFiles)) && originals.equals(originalHashes(cFiles))
                                && recordings.equals(ReplayCheck.hashes(cFiles.recordingsDirectory()))
                                && r15BytesReachable(cFiles, cHistory) && r15EarlierDigests(verified).contains(foreignDigest)
                                && bBefore.equals(ReplayCheck.hashes(bFiles.getDirectory()))
                                && seedBytes.equals(ReplayCheck.hashes(seed.getDirectory())));
            }
        }
        r19Case("calendar money after the actual R18 gap", () -> r19GapMoney(cFiles, savedB.getGdpRolling()));
    }

    /** An expected red in one real OS condition must not prevent the other conditions from running. */
    private static void r19Case(String label, Run action) {
        try { action.run(); }
        catch (Exception failure) {
            System.out.println("SAVE1 R19 " + label + " exception: " + failure);
            check("R19 " + label + " completes its fixture actions", false);
        }
    }

    /** Exercise an actual linked app-data parent, including a live save whose entire target suffix is missing. */
    private static void r19PhysicalAliases(SaveWriter.Job early) throws Exception {
        for (boolean missing : List.of(false, true)) {
            Path root = TempDirs.create("SAVE1-R19-real-save-alias"), real = Files.createDirectories(root.resolve("physical-parent/physical"));
            Path alias = root.resolve("alias");
            if (!r19DirectoryAlias(alias, real)) {
                System.out.println("SAVE1 R19 physical alias SKIP: this OS could not create a symbolic link or junction");
                return;
            }
            Path physicalRoot = real.toRealPath();
            Path nested = Path.of("missing-parent", "missing-child", "new.json");
            check("R19 missing nested target has the same physical spelling through its actual OS alias",
                    SavePaths.canonical(alias.resolve(nested)).equals(physicalRoot.resolve(nested))
                            && SavePaths.canonical(real.resolve(nested)).equals(physicalRoot.resolve(nested))
                            && Files.notExists(real.resolve("missing-parent")));
            Path physicalMarker = physicalRoot.getParent().resolve("parent-marker.txt"), lexicalMarker = root.resolve("parent-marker.txt");
            Files.writeString(physicalMarker, "physical parent");
            Files.writeString(lexicalMarker, "different lexical parent");
            check("R19 an existing alias followed by dotdot selects its physical parent even when both spellings exist",
                    !physicalMarker.toRealPath().equals(lexicalMarker.toRealPath())
                            && SavePaths.canonical(alias.resolve("../parent-marker.txt")).equals(physicalMarker.toRealPath()));
            check("R19 missing components and dotdot retain alias-before-parent order without creating the suffix",
                    SavePaths.canonical(alias.resolve("../missing-parent/one/../two/new.json"))
                            .equals(physicalRoot.getParent().resolve("missing-parent/two/new.json"))
                            && SavePaths.canonical(alias.resolve("missing-parent/../missing-child/new.json"))
                                    .equals(physicalRoot.resolve("missing-child/new.json"))
                            && Files.notExists(physicalRoot.getParent().resolve("missing-parent")));
            Path actual = GameFiles.resolveDirectory("Linux", null, real.toString(), root.resolve("unused-home").toString());
            Path linked = GameFiles.resolveDirectory("Linux", null, alias.toString(), root.resolve("unused-home").toString());
            GameFiles physical = new GameFiles(actual, root.resolve("no-legacy"));
            GameFiles files = new GameFiles(linked, root.resolve("no-legacy"));
            check("R19 alias is an actual OS directory alias outside every personal save path", Files.isSameFile(alias, real));
            r15Write(physical, 0, early);
            Game city = new Game(files);
            quiet(() -> { city.loadGameSave(0); city.resumeGame(); return null; });
            JsonObject expected = r18CityFigures(city);
            String history = historyDigest(city.getHistorySave());
            byte[] map = Files.readAllBytes(physical.mapFile(0));
            Path moved = TempDirs.create("SAVE1-R19-alias-original").resolve("whole-app-folder");
            Map<String, String> original = ReplayCheck.hashes(actual);
            if (missing) Files.move(actual, moved);
            check("R19 alias " + (missing ? "missing" : "existing") + " suffix has the intended real filesystem premise",
                    city.getLoadFailure() == null && city.getMonth() == 19
                            && (missing ? Files.notExists(linked) && original.equals(ReplayCheck.hashes(moved))
                            : Files.isSameFile(linked, actual) && savedPairTokenMatches(files, 0)));
            GameFiles.Result result = quiet(() -> city.saveGame(0, "R19 public save through actual OS alias"));
            boolean pair = Files.isRegularFile(files.saveFile(0)) && Files.isRegularFile(files.historyFile(0))
                    && savedPairTokenMatches(files, 0);
            check("R19 alias " + (missing ? "missing" : "existing") + " target saves a whole native pair without an orphan history",
                    result.whole() && pair && exactFile(files.mapFile(0), map));
            if (pair) {
                Game reopened = new Game(new GameFiles(actual, root.resolve("other-no-legacy")));
                quiet(() -> { reopened.loadGameSave(0); reopened.resumeGame(); return null; });
                check("R19 alias save reopens exact city and every graph observation through the physical spelling",
                        reopened.getLoadFailure() == null && expected.equals(r18CityFigures(reopened))
                                && history.equals(historyDigest(reopened.getHistorySave())) && !hasFutureHistory(reopened));
            }
            check("R19 alias missing-suffix publication leaves its moved original folder byte-exact",
                    !missing || original.equals(ReplayCheck.hashes(moved)));
        }
    }

    private static boolean r19DirectoryAlias(Path alias, Path real) throws Exception {
        try { Files.createSymbolicLink(alias, real); return Files.isSameFile(alias, real); }
        catch (IOException | UnsupportedOperationException | SecurityException unavailable) {
            if (!System.getProperty("os.name", "").toLowerCase(java.util.Locale.ROOT).contains("win")) return false;
            Process junction = new ProcessBuilder("cmd.exe", "/d", "/c", "mklink", "/J", alias.toString(), real.toString())
                    .redirectErrorStream(true).start();
            long junctionPid = junction.pid();
            String detail;
            try (var out = junction.getInputStream()) { detail = new String(out.readAllBytes(), StandardCharsets.UTF_8); }
            int exit = junction.waitFor();
            if (exit != 0) System.out.println("SAVE1 R19 junction process " + junctionPid + " exited " + exit + ": " + detail.strip());
            return exit == 0 && Files.isSameFile(alias, real);
        }
    }

    /** Restoring every local marker at the same pathname cannot certify continuation of a different played future. */
    private static void r19SamePathRestore(SaveWriter.Job early) throws Exception {
        GameFiles p = GameFiles.scratch("SAVE1-R19-exact-path-P"), old = GameFiles.scratch("SAVE1-R19-full-A19-backup");
        r15Write(p, 0, early);
        r18CopyFolder(p, old);
        Map<String, String> aBytes = ReplayCheck.hashes(old.getDirectory());
        DataSave a = new com.google.gson.Gson().fromJson(Files.readString(p.saveFile(0)), DataSave.class);
        check("R19 full A19 backup includes all actual native heads and every folder byte",
                aBytes.equals(ReplayCheck.hashes(p.getDirectory())) && !r17HeadFiles(old).isEmpty() && savedPairTokenMatches(old, 0));
        Game b = new Game(p);
        quiet(() -> { b.loadGameSave(0); b.resumeGame(); return null; });
        b.useSaveClockForChecks(() -> 0L);
        r16Diverge(b);
        boolean conserved = r16Months(b, 22);
        HistorySave ownB = b.getHistorySave().snapshot();
        quiet(() -> { b.saveForQuit(); return null; });
        DataSave firstB = new com.google.gson.Gson().fromJson(Files.readString(p.saveFile(0)), DataSave.class);
        Map<String, String> wholeB = ReplayCheck.hashes(p.getDirectory());
        GameFiles q = GameFiles.scratch("SAVE1-R19-moved-complete-B22");
        Files.move(p.getDirectory(), q.getDirectory());
        check("R19 complete B22 folder really moves away before the full A19 backup returns at exactly P",
                Files.notExists(p.getDirectory()) && wholeB.equals(ReplayCheck.hashes(q.getDirectory())));
        r18CopyFolder(old, p);
        check("R19 restored A19 at exactly P includes its old native heads and all original metadata",
                aBytes.equals(ReplayCheck.hashes(p.getDirectory())));
        Game c = new Game(p);
        quiet(() -> { c.loadGameSave(0); c.resumeGame(); return null; });
        c.useSaveClockForChecks(() -> 0L);
        c.getEconomyManager().getTaxPolicy().setPropertyTaxRate(0);
        c.getEconomyManager().getTaxPolicy().setIncomeTaxRate(TaxPolicy.MAX_INCOME_TAX);
        conserved &= r16Months(c, 24);
        HistorySave ownC = c.getHistorySave().snapshot();
        quiet(() -> { c.saveForQuit(); return null; });
        DataSave firstC = new com.google.gson.Gson().fromJson(Files.readString(p.saveFile(0)), DataSave.class);
        boolean different = true;
        for (int month = 20; month <= 22; month++) {
            int bi = ownB.getMonth().indexOf(month), ci = ownC.getMonth().indexOf(month);
            different &= bi >= 0 && ci >= 0 && Double.compare(ownB.aligned("cash")[bi], ownC.aligned("cash")[ci]) != 0;
        }
        check("R19 same-path restore plays all eight real audited B20-22 and C20-24 closes with different overlapping cash",
                conserved && different && b.getLastSaveResult().whole() && c.getLastSaveResult().whole()
                        && savedPairTokenMatches(q, 0) && savedPairTokenMatches(p, 0));
        check("R19 first B and restored C writes are distinct children of the exact loaded A19 generation",
                r16ForkedAt(a.getTimelineId(), 19, firstB) && r16ForkedAt(a.getTimelineId(), 19, firstC)
                        && !java.util.Objects.equals(firstB.getTimelineId(), firstC.getTimelineId()));
        Game movedB = new Game(q);
        quiet(() -> { movedB.loadGameSave(0); movedB.resumeGame(); movedB.saveForQuit(); return null; });
        check("R19 relocated whole B22 loads and completes an actual Quit with every exact B observation",
                movedB.getLoadFailure() == null && movedB.getLastSaveResult() != null && movedB.getLastSaveResult().whole()
                        && historyDigest(ownB).equals(historyDigest(movedB.getHistorySave())) && savedPairTokenMatches(q, 0));
        JsonObject bCity = r18CityFigures(movedB);
        Map<String, String> bBytes = ReplayCheck.hashes(q.getDirectory());
        byte[] cHistory = Files.readAllBytes(p.historyFile(0));
        Files.copy(q.saveFile(0), p.saveFile(0), java.nio.file.StandardCopyOption.REPLACE_EXISTING);
        Files.copy(q.mapFile(0), p.mapFile(0), java.nio.file.StandardCopyOption.REPLACE_EXISTING);
        Map<String, String> partial = ReplayCheck.hashes(p.getDirectory());
        Game restored = new Game(p);
        withReadOnlySource(p, 0, () -> { quiet(() -> { restored.loadGameSave(0); restored.resumeGame(); return null; }); });
        check("R19 partial restore really combines moved B22 city/map with unchanged distinct C24 graphs",
                exactFile(p.saveFile(0), Files.readAllBytes(q.saveFile(0))) && exactFile(p.mapFile(0), Files.readAllBytes(q.mapFile(0)))
                        && exactFile(p.historyFile(0), cHistory) && partial.equals(ReplayCheck.hashes(p.getDirectory())));
        r19RestoredPrefix("initial", restored, bCity, ownB.cutAt(19));
        quiet(() -> { restored.saveForQuit(); return null; });
        check("R19 partial same-path restore publishes its exact B city and honest proven prefix as a whole native result",
                restored.getLastSaveResult() != null && restored.getLastSaveResult().whole());
        Game reopened = new Game(new GameFiles(p.getDirectory(), p.getDirectory().resolveSibling("no-legacy-reopen")));
        quiet(() -> { reopened.loadGameSave(0); reopened.resumeGame(); return null; });
        r19RestoredPrefix("Quit reopen", reopened, bCity, ownB.cutAt(19));
        check("R19 C24 remains separately labelled and byte-reachable while moved B and full A19 backup stay exact",
                r15BytesReachable(p, cHistory) && r15EarlierDigests(reopened).contains(historyDigest(ownC))
                        && bBytes.equals(ReplayCheck.hashes(q.getDirectory())) && aBytes.equals(ReplayCheck.hashes(old.getDirectory())));
    }

    private static void r19RestoredPrefix(String phase, Game city, JsonObject expectedCity, HistorySave prefix) throws Exception {
        Notice notice = city.getInbox().live("saved-history-unavailable");
        check("R19 same-path " + phase + " keeps exact B22 figures, only proven A<=19 rows and no C20-22 observations",
                city.getLoadFailure() == null && city.getMonth() == 22 && expectedCity.equals(r18CityFigures(city))
                        && prefix.getMonth().equals(city.getHistorySave().getMonth())
                        && historyDigest(prefix).equals(historyDigest(city.getHistorySave()))
                        && !hasFutureHistory(city) && strictlyOrdered(city.getHistorySave()));
        check("R19 same-path " + phase + " explains the factual unavailable branch history",
                notice != null && notice.getBody().stream().anyMatch(line -> line.contains("not available")));
    }

    /** An exact owned live native pair survives loss of its one old origin file, for both public write actions. */
    private static void r19MovedOrigin(SaveWriter.Job early) throws Exception {
        GameFiles seed = GameFiles.scratch("SAVE1-R19-origin-adoption-seed");
        r15Legacy(seed, 0, early);
        byte[] legacyCity = Files.readAllBytes(seed.saveFile(0)), legacyHistory = Files.readAllBytes(seed.historyFile(0));
        Game fork = new Game(seed);
        quiet(() -> { fork.loadGameSave(0); fork.resumeGame(); return null; });
        String adoptedId = fork.getHistorySave().getCityId();
        String adoptedParent = SavedTimeline.effective(adoptedId, fork.getHistorySave().getTimelineId());
        JsonObject adoptedFigures = r18CityFigures(fork);
        HistorySave adoptedPrefix = fork.getHistorySave().snapshot();
        check("R19 origin adoption accepts the actual complete unmarked A19 pair without changing any source figure or observation",
                fork.getLoadFailure() == null && fork.getMonth() == early.data().getMonth() && adoptedId != null
                        && !object(legacyCity).has("cityId") && !object(legacyHistory).has("cityId")
                        && historyDigest(early.history()).equals(historyDigest(adoptedPrefix))
                        && Arrays.equals(legacyCity, Files.readAllBytes(seed.saveFile(0)))
                        && Arrays.equals(legacyHistory, Files.readAllBytes(seed.historyFile(0))));
        quiet(() -> fork.saveGame(0, "R19 first complete native legacy adoption"));
        DataSave nativeAdoption = new com.google.gson.Gson().fromJson(Files.readString(seed.saveFile(0)), DataSave.class);
        check("R19 origin fixture first completes a native adopted child with the exact loaded A19 identity cutoff and preserved origin",
                fork.getLastSaveResult() != null && fork.getLastSaveResult().whole() && savedPairTokenMatches(seed, 0)
                        && adoptedId.equals(nativeAdoption.getCityId())
                        && r16ForkedAt(adoptedParent, early.data().getMonth(), nativeAdoption)
                        && adoptedFigures.equals(r18CityFigures(fork))
                        && adoptedPrefix.getMonth().equals(fork.getHistorySave().getMonth())
                        && historyDigest(adoptedPrefix).equals(historyDigest(fork.getHistorySave()))
                        && r16OwnOrigin(seed, nativeAdoption, adoptedPrefix));
        SavedTimeline.Origin requiredOrigin = nativeAdoption.getHistoryOrigin();
        if (requiredOrigin == null) throw new IOException("R19 legacy adoption did not preserve its genuine native origin");
        Map<String, String> adoptionOrigins = r15OriginHashes(seed);
        List<Path> requiredCopies = adoptionOrigins.entrySet().stream()
                .filter(entry -> requiredOrigin.snapshotHash.equals(entry.getValue())).map(entry -> Path.of(entry.getKey())).toList();
        check("R19 native adopted descriptor names one actual preserved origin of its exact accepted A19 history", requiredCopies.size() == 1);
        if (requiredCopies.size() != 1) throw new IOException("R19 adopted origin is not physically unique: " + requiredCopies);
        Path requiredPath = requiredCopies.get(0);
        Path oldSeed = TempDirs.create("SAVE1-R19-origin-seed-outside-candidates");
        try (var paths = Files.list(seed.savesDirectory())) {
            for (Path path : paths.filter(path -> !path.equals(requiredPath)
                    && (path.getFileName().toString().endsWith(".original") || path.getFileName().toString().endsWith(".bak"))).toList())
                Files.move(path, oldSeed.resolve(path.getFileName()));
        }
        Map<String, String> seedBytes = ReplayCheck.hashes(oldSeed);
        boolean retainedCity = false, retainedHistory = false;
        try (var paths = Files.list(oldSeed)) {
            for (Path path : paths.filter(Files::isRegularFile).toList()) {
                byte[] bytes = Files.readAllBytes(path);
                retainedCity |= Arrays.equals(legacyCity, bytes);
                retainedHistory |= Arrays.equals(legacyHistory, bytes);
            }
        }
        check("R19 adoption originals and old backup copies move intact outside all native candidate namespaces before the complete pair reload",
                r15OriginHashes(seed).size() == 1 && !seedBytes.isEmpty()
                        && savedPairTokenMatches(seed, 0) && Files.notExists(seed.saveFile(10))
                        && retainedCity && retainedHistory);
        for (String action : List.of("Save As", "Quit")) {
            GameFiles files = GameFiles.scratch("SAVE1-R19-live-origin-" + action.replace(' ', '-'));
            r18CopyFolder(seed, files);
            Game city = new Game(files);
            quiet(() -> { city.loadGameSave(0); city.resumeGame(); return null; });
            HistorySave prefix = city.getHistorySave().snapshot();
            Map<String, String> origins = r15OriginHashes(files);
            DataSave nativeFork = new com.google.gson.Gson().fromJson(Files.readString(files.saveFile(0)), DataSave.class);
            check("R19 " + action + " loads a complete native pair with exactly one resolved physical origin",
                    city.getLoadFailure() == null && savedPairTokenMatches(files, 0)
                            && historyDigest(fork.getHistorySave()).equals(historyDigest(prefix)) && origins.size() == 1
                            && r16OwnOrigin(files, nativeFork, prefix));
            if (origins.size() != 1) throw new IOException("R19 needs exactly one physical native origin, found " + origins.keySet());
            Path origin = Path.of(origins.keySet().iterator().next());
            SavedTimeline.Origin physicalReference = nativeFork.getHistoryOrigin().resolved(SavedHistory.Reference.capture(origin, false), nativeFork);
            check("R19 " + action + " resolves the descriptor to that one actual physical origin before it moves",
                    historyDigest(prefix).equals(historyDigest(physicalReference.load())));
            Path moved = TempDirs.create("SAVE1-R19-sole-origin-moved-out").resolve(origin.getFileName());
            Files.move(origin, moved);
            String movedHash = fileHash(moved);
            boolean unresolved = false;
            try { physicalReference.load(); } catch (IOException unavailable) { unresolved = true; }
            boolean otherOrigin = false;
            for (Path candidate : SavedHistory.candidates(files, 0, nativeFork.getRecordingId()))
                otherOrigin |= Files.isRegularFile(candidate) && candidate.getFileName().toString()
                        .endsWith(".history-origin." + physicalReference.snapshotHash + ".original");
            check("R19 " + action + " actually moves its sole origin outside every candidate namespace during play",
                    Files.notExists(origin) && r15OriginHashes(files).isEmpty() && origins.get(origin.toString()).equals(movedHash)
                            && Files.notExists(files.saveFile(10)) && unresolved && !otherOrigin);
            Map<String, String> source = ReplayCheck.hashes(files.getDirectory());
            city.useSaveClockForChecks(() -> 0L);
            r16Diverge(city);
            boolean conserved = r16Months(city, 20);
            HistorySave expected = prefix.snapshot(); expected.recordMonth(city);
            JsonObject figures = r18CityFigures(city);
            if (action.equals("Save As")) quiet(() -> city.saveGame(10, "R19 live graphs with old origin moved away"));
            else quiet(() -> { city.saveForQuit(); return null; });
            int target = action.equals("Save As") ? 10 : 0;
            check("R19 " + action + " publishes a whole exact live pair despite the missing old physical origin",
                    conserved && city.getLastSaveResult() != null && city.getLastSaveResult().whole()
                            && Files.isRegularFile(files.saveFile(target)) && savedPairTokenMatches(files, target));
            if (Files.isRegularFile(files.saveFile(target))) {
                Game reopened = new Game(new GameFiles(files.getDirectory(), files.getDirectory().resolveSibling("other-no-legacy")));
                quiet(() -> { reopened.loadGameSave(target); reopened.resumeGame(); return null; });
                check("R19 " + action + " reopens every exact live graph and city figure without losing the owned prefix",
                        reopened.getLoadFailure() == null && figures.equals(r18CityFigures(reopened))
                                && expected.getMonth().equals(reopened.getHistorySave().getMonth())
                                && historyDigest(expected).equals(historyDigest(reopened.getHistorySave())) && !hasFutureHistory(reopened));
            }
            boolean originalSource = true;
            if (action.equals("Save As")) for (Path member : List.of(files.saveFile(0), files.historyFile(0), files.mapFile(0))) {
                String relative = files.getDirectory().relativize(member).toString().replace('\\', '/');
                originalSource &= java.util.Objects.equals(source.get(relative), Files.size(member) + ":" + fileHash(member));
            }
            check("R19 " + action + " retains moved origin, unused source and frozen seed bytes exactly",
                    movedHash.equals(fileHash(moved)) && seedBytes.equals(ReplayCheck.hashes(oldSeed)) && originalSource);
        }
    }

    /** Two independently adopted legacy futures share their founding identity, never their observations. */
    private static void r20LegacyOriginIdentity(SaveWriter.Job early) throws Exception {
        GameFiles bPlayed = GameFiles.scratch("SAVE1-R20-played-B22");
        GameFiles cPlayed = GameFiles.scratch("SAVE1-R20-played-C22");
        r15Write(bPlayed, 0, early);
        r18CopyFolder(bPlayed, cPlayed);
        Game b = new Game(bPlayed), c = new Game(cPlayed);
        quiet(() -> { b.loadGameSave(0); b.resumeGame(); c.loadGameSave(0); c.resumeGame(); return null; });
        b.useSaveClockForChecks(() -> 0L); c.useSaveClockForChecks(() -> 0L);
        r16Diverge(b);
        c.getEconomyManager().getTaxPolicy().setPropertyTaxRate(0);
        c.getEconomyManager().getTaxPolicy().setIncomeTaxRate(TaxPolicy.MAX_INCOME_TAX);
        boolean conserved = r16Months(b, 22) & r16Months(c, 22);
        HistorySave ownB = b.getHistorySave().snapshot(), ownC = c.getHistorySave().snapshot();
        boolean divergent = true;
        for (int month = 20; month <= 22; month++) {
            int bi = ownB.getMonth().indexOf(month), ci = ownC.getMonth().indexOf(month);
            divergent &= bi >= 0 && ci >= 0 && Double.compare(ownB.aligned("cash")[bi], ownC.aligned("cash")[ci]) != 0;
        }
        check("R20 same-founding B22 and C22 actually play six audited closes with different tax policies and cash at every overlapping new month",
                conserved && b.getLoadFailure() == null && c.getLoadFailure() == null && divergent);

        GameFiles bNative = GameFiles.scratch("SAVE1-R20-adopted-B22");
        GameFiles cNative = GameFiles.scratch("SAVE1-R20-adopted-C22");
        r15Legacy(bNative, 0, b.prepareSaveForChecks(0, "R20 genuine unmarked B22"));
        r15Legacy(cNative, 0, c.prepareSaveForChecks(0, "R20 genuine unmarked C22"));
        byte[] legacyB = Files.readAllBytes(bNative.saveFile(0)), legacyC = Files.readAllBytes(cNative.saveFile(0));
        var gson = new com.google.gson.Gson();
        DataSave unmarkedB = gson.fromJson(new String(legacyB, StandardCharsets.UTF_8), DataSave.class);
        DataSave unmarkedC = gson.fromJson(new String(legacyC, StandardCharsets.UTF_8), DataSave.class);
        Map<String, String> bUnmarked = ReplayCheck.hashes(bNative.getDirectory()), cUnmarked = ReplayCheck.hashes(cNative.getDirectory());
        Game adoptedB = new Game(bNative), adoptedC = new Game(cNative);
        quiet(() -> { adoptedB.loadGameSave(0); adoptedB.resumeGame(); adoptedC.loadGameSave(0); adoptedC.resumeGame(); return null; });
        check("R20 complete unmarked current-format B22 and C22 adopt the same immutable founding identity without changing their source bytes or actual observations",
                unmarkedB.getCityId() == null && unmarkedC.getCityId() == null
                        && unmarkedB.getTimelineId() == null && unmarkedC.getTimelineId() == null
                        && unmarkedB.getSaveFormat() == GameVersion.SAVE_FORMAT && unmarkedC.getSaveFormat() == GameVersion.SAVE_FORMAT
                        && unmarkedB.legacyCityId().equals(unmarkedC.legacyCityId())
                        && adoptedB.getLoadFailure() == null && adoptedC.getLoadFailure() == null
                        && unmarkedB.legacyCityId().equals(adoptedB.getHistorySave().getCityId())
                        && unmarkedC.legacyCityId().equals(adoptedC.getHistorySave().getCityId())
                        && historyDigest(ownB).equals(historyDigest(adoptedB.getHistorySave()))
                        && historyDigest(ownC).equals(historyDigest(adoptedC.getHistorySave()))
                        && bUnmarked.equals(ReplayCheck.hashes(bNative.getDirectory()))
                        && cUnmarked.equals(ReplayCheck.hashes(cNative.getDirectory())));
        SavedTimeline.Origin bFoundingOrigin = adoptedB.liveSaveForChecks().getHistoryOrigin();
        SavedTimeline.Origin cFoundingOrigin = adoptedC.liveSaveForChecks().getHistoryOrigin();
        check("R20 the two genuine accepted origins have equal legacy founding IDs, no timeline, and different complete observation hashes",
                bFoundingOrigin != null && cFoundingOrigin != null
                        && bFoundingOrigin.timelineId == null && cFoundingOrigin.timelineId == null
                        && bFoundingOrigin.cityId.equals(cFoundingOrigin.cityId)
                        && bFoundingOrigin.throughMonth == 22 && cFoundingOrigin.throughMonth == 22
                        && !bFoundingOrigin.snapshotHash.equals(cFoundingOrigin.snapshotHash));
        if (bFoundingOrigin == null || cFoundingOrigin == null) throw new IOException("R20 requires both genuine founding-only accepted origins");
        quiet(() -> { adoptedB.saveForQuit(); adoptedC.saveForQuit(); return null; });
        DataSave savedB = gson.fromJson(Files.readString(bNative.saveFile(0)), DataSave.class);
        DataSave savedC = gson.fromJson(Files.readString(cNative.saveFile(0)), DataSave.class);
        SavedTimeline.Origin bOrigin = savedB.getHistoryOrigin(), cOrigin = savedC.getHistoryOrigin();
        check("R20 each independent native adoption preserves its own distinct content hash and child timeline beneath the shared legacy founding identity",
                adoptedB.getLastSaveResult() != null && adoptedB.getLastSaveResult().whole()
                        && adoptedC.getLastSaveResult() != null && adoptedC.getLastSaveResult().whole()
                        && savedPairTokenMatches(bNative, 0) && savedPairTokenMatches(cNative, 0)
                        && savedB.getCityId().equals(savedC.getCityId())
                        && r16ForkedAt(savedB.getCityId(), 22, savedB) && r16ForkedAt(savedC.getCityId(), 22, savedC)
                        && !java.util.Objects.equals(savedB.getTimelineId(), savedC.getTimelineId())
                        && bOrigin != null && cOrigin != null && !bOrigin.snapshotHash.equals(cOrigin.snapshotHash)
                        && r16OwnOrigin(bNative, savedB, ownB) && r16OwnOrigin(cNative, savedC, ownC));
        if (bOrigin == null || cOrigin == null) throw new IOException("R20 requires both genuine native adoption origins");
        byte[] foreignHistory = Files.readAllBytes(bNative.historyFile(0));
        Path bOriginPath = bNative.historyFile(0).resolveSibling(bNative.historyFile(0).getFileName()
                + ".history-origin." + bFoundingOrigin.snapshotHash + ".original");
        byte[] foreignOrigin = Files.readAllBytes(bOriginPath);
        JsonObject expectedCity = r18CityFigures(adoptedC);
        Map<String, String> bSource = ReplayCheck.hashes(bNative.getDirectory()), cSource = ReplayCheck.hashes(cNative.getDirectory());
        for (String action : List.of("Quit", "Save As")) {
            GameFiles files = GameFiles.scratch("SAVE1-R20-restored-C22-in-B-" + action.replace(' ', '-'));
            r18CopyFolder(bNative, files);
            Files.copy(cNative.saveFile(0), files.saveFile(0), java.nio.file.StandardCopyOption.REPLACE_EXISTING);
            Files.copy(cNative.mapFile(0), files.mapFile(0), java.nio.file.StandardCopyOption.REPLACE_EXISTING);
            Map<String, String> restoredBytes = ReplayCheck.hashes(files.getDirectory());
            check("R20 " + action + " really restores only C22 city and map beside the unchanged B22 graphs and unmatched founding-only B origin",
                    exactFile(files.saveFile(0), Files.readAllBytes(cNative.saveFile(0)))
                            && exactFile(files.mapFile(0), Files.readAllBytes(cNative.mapFile(0)))
                            && exactFile(files.historyFile(0), foreignHistory)
                            && r15OriginHashes(files).containsValue(bFoundingOrigin.snapshotHash)
                            && !r15OriginHashes(files).containsValue(cFoundingOrigin.snapshotHash)
                            && !r15OriginHashes(files).containsValue(cOrigin.snapshotHash));
            Game restored = new Game(files);
            withReadOnlySource(files, 0, () -> { quiet(() -> { restored.loadGameSave(0); restored.resumeGame(); return null; }); });
            check("R20 " + action + " opens the healthy exact C22 city and excludes every divergent B20-22 observation from its model",
                    restored.getLoadFailure() == null && restored.getMonth() == 22 && expectedCity.equals(r18CityFigures(restored))
                            && r18OwnRowsAfter(restored.getHistorySave(), ownC, 19)
                            && strictlyOrdered(restored.getHistorySave()) && !hasFutureHistory(restored));
            check("R20 " + action + " live City History lines expose only C's genuine observations or missing dates", r20LiveGraphsOwn(restored, ownC));
            check("R20 " + action + " read-only discovery retains both complete foreign B graph generations separately and leaves every source byte exact",
                    restoredBytes.equals(ReplayCheck.hashes(files.getDirectory()))
                            && r15EarlierDigests(restored).contains(historyDigest(ownB))
                            && r15BytesReachable(files, foreignHistory) && r15BytesReachable(files, foreignOrigin));
            HistorySave accepted = restored.getHistorySave().snapshot();
            if (action.equals("Quit")) quiet(() -> { restored.saveForQuit(); return null; });
            else quiet(() -> restored.saveGame(10, "R20 restored C22 without B observations"));
            int target = action.equals("Quit") ? 0 : 10;
            check("R20 " + action + " publishes a whole exact native pair", restored.getLastSaveResult() != null
                    && restored.getLastSaveResult().whole() && savedPairTokenMatches(files, target));
            Game reopened = new Game(new GameFiles(files.getDirectory(), files.getDirectory().resolveSibling("other-no-legacy")));
            quiet(() -> { reopened.loadGameSave(target); reopened.resumeGame(); return null; });
            check("R20 " + action + " reopens C22 with exactly its accepted graph availability and no foreign B rows in model or live charts",
                    reopened.getLoadFailure() == null && reopened.getMonth() == 22 && expectedCity.equals(r18CityFigures(reopened))
                            && historyDigest(accepted).equals(historyDigest(reopened.getHistorySave()))
                            && r18OwnRowsAfter(reopened.getHistorySave(), ownC, 19) && r20LiveGraphsOwn(reopened, ownC)
                            && strictlyOrdered(reopened.getHistorySave()) && !hasFutureHistory(reopened));
            check("R20 " + action + " keeps B's complete native graphs and origin byte-exact and both independent adoption sources untouched",
                    r15BytesReachable(files, foreignHistory) && r15BytesReachable(files, foreignOrigin)
                            && r15EarlierDigests(reopened).contains(historyDigest(ownB))
                            && bSource.equals(ReplayCheck.hashes(bNative.getDirectory()))
                            && cSource.equals(ReplayCheck.hashes(cNative.getDirectory())));
        }
    }

    /** Read the actual live chart's pure series reader, without starting the JavaFX toolkit. */
    private static boolean r20LiveGraphsOwn(Game city, HistorySave expected) throws Exception {
        Class<?> type = Class.forName("ham.citybuildersim.ui.HistoryScreen");
        var constructor = type.getDeclaredConstructors()[0]; constructor.setAccessible(true);
        Object screen = constructor.newInstance(new Object[] { null });
        var values = type.getDeclaredMethod("historyValues", HistorySave.class, String.class); values.setAccessible(true);
        HistorySave actual = city.getHistorySave();
        for (String key : List.of("cash", "population", "gdpMonth")) {
            double[] drawn = (double[]) values.invoke(screen, actual, key);
            double[] own = (double[]) values.invoke(screen, expected, key);
            if (drawn.length != actual.getMonth().size()) return false;
            for (int i = 0; i < drawn.length; i++) {
                int month = actual.getMonth().get(i), at = expected.getMonth().indexOf(month);
                if (month > 19 && (at < 0 || Double.compare(drawn[i], own[at]) != 0)) return false;
            }
        }
        return true;
    }

    /** Each broken optional input starts beside an independently written, healthy native A19. */
    private static void r20OptionalInputCases(SaveWriter.Job early) {
        r20Case("malformed old backup observations", () -> r20MalformedBackup(early));
        r20Case("missing final Bank graph price", () -> r20NullBankPrice(early));
        r20Case("external physical saves authority", () -> r20ExternalSaves(early));
        r20Case("unrelated dangling slot alias", () -> r20UnrelatedSlot(early));
        for (boolean recording : List.of(false, true))
            r20Case("disconnected recordings " + recording, () -> r20DisconnectedRecordings(early, recording));
        r20Case("dangling legacy import directory", () -> r20DanglingLegacy(early));
    }

    private static void r20Case(String label, Run action) {
        try { action.run(); }
        catch (Exception failure) {
            System.out.println("SAVE1 R20 " + label + " exception: " + failure);
            check("R20 " + label + " completes its real fixture actions", false);
        }
    }

    private static Game r20Native(GameFiles files, SaveWriter.Job early, int slot) throws Exception {
        r15Write(files, slot, early);
        Game city = new Game(files);
        quiet(() -> { city.loadGameSave(slot); city.resumeGame(); return null; });
        check("R20 native control loads its exact real month19 pair in scratch slot " + slot,
                city.getLoadFailure() == null && city.getMonth() == early.data().getMonth()
                        && Double.compare(city.getCash(), early.data().getCash()) == 0
                        && historyDigest(early.history()).equals(historyDigest(city.getHistorySave())));
        return city;
    }

    private static com.google.gson.JsonArray r20Series(com.google.gson.JsonElement series) {
        return series.isJsonObject() ? series.getAsJsonObject().getAsJsonArray("todays") : series.getAsJsonArray();
    }

    private static void r20MalformedBackup(SaveWriter.Job early) throws Exception {
        GameFiles files = GameFiles.scratch("SAVE1-R20-bad-backup-revenue");
        Game control = r20Native(files, early, 0);
        check("R20 backup premise uses a second complete actual native write at month19",
                quiet(() -> control.saveGame(0, "R20 second actual A19")).whole());
        check("R20 backup and current generation are two actual writes in the same loaded sitting and branch",
                quiet(() -> control.saveGame(0, "R20 third actual A19")).whole());
        Path backup = backupOf(files.historyFile(0));
        JsonObject original = object(Files.readAllBytes(backup)), damaged = original.deepCopy();
        var revenue = r20Series(damaged.get("revenue"));
        revenue.set(revenue.size() - 1, new com.google.gson.JsonPrimitive("R20 nonnumeric revenue"));
        Files.write(backup, bytes(damaged));
        Map<String, String> retained = r19BackupInventory(files);
        byte[] current = Files.readAllBytes(files.historyFile(0));
        JsonObject expected = r18CityFigures(control);
        String graphs = historyDigest(control.getHistorySave());
        check("R20 only backup revenue is nonnumeric while its actual month axis and native pair identity remain intact",
                original.get("month").equals(damaged.get("month"))
                        && original.get("savePairToken").equals(damaged.get("savePairToken"))
                        && damaged.get("savePairToken").equals(object(Files.readAllBytes(backupOf(files.saveFile(0)))).get("savePairToken"))
                        && r20Series(object(current).get("revenue")).get(revenue.size() - 1).getAsJsonPrimitive().isNumber()
                        && savedPairTokenMatches(files, 0));
        try (OptionalReads.Scope scope = OptionalReads.scope()) {
            Game loaded = new Game(new GameFiles(files.getDirectory(), files.getDirectory().resolve("no-other-legacy")));
            quiet(() -> { loaded.loadGameSave(0); loaded.resumeGame(); return null; });
            check("R20 malformed old backup cannot refuse or change the healthy current native city or any current graph",
                    loaded.getLoadFailure() == null && expected.equals(r18CityFigures(loaded))
                            && graphs.equals(historyDigest(loaded.getHistorySave())) && exactFile(files.historyFile(0), current));
            r20Continue("malformed old backup", loaded);
            check("R20 malformed old backup has a visible optional-input notice", r20Notice(loaded, scope, "backup"));
        }
        check("R20 malformed old backup freezes every old backup member and journal after actual month and Quit",
                retained.equals(r19BackupInventory(files)));
    }

    private static void r20NullBankPrice(SaveWriter.Job early) throws Exception {
        GameFiles files = GameFiles.scratch("SAVE1-R20-null-bank-price");
        Game control = r20Native(files, early, 0);
        JsonObject expected = r18CityFigures(control);
        byte[] save = Files.readAllBytes(files.saveFile(0));
        JsonObject history = object(Files.readAllBytes(files.historyFile(0)));
        var axis = history.get("month").deepCopy();
        var prices = r20Series(history.getAsJsonObject("sharePrice").get(Equity.COMPANIES[Equity.BANK]));
        check("R20 nullable Bank tail premise starts with a genuinely recorded finite native share price",
                prices.size() > 0 && prices.get(prices.size() - 1).getAsJsonPrimitive().isNumber()
                        && Double.isFinite(prices.get(prices.size() - 1).getAsDouble()));
        prices.set(prices.size() - 1, com.google.gson.JsonNull.INSTANCE);
        byte[] damaged = bytes(history);
        Files.write(files.historyFile(0), damaged);
        check("R20 only the final Bank graph price is null, with the current native city, axis and pair identity intact",
                exactFile(files.saveFile(0), save) && savedPairTokenMatches(files, 0) && axis.equals(history.get("month")));
        try (OptionalReads.Scope scope = OptionalReads.scope()) {
            Game loaded = new Game(files);
            quiet(() -> { loaded.loadGameSave(0); loaded.resumeGame(); return null; });
            check("R20 a missing optional final Bank graph price leaves every saved native city figure exact and its source unchanged",
                    loaded.getLoadFailure() == null && expected.equals(r18CityFigures(loaded))
                            && exactFile(files.saveFile(0), save) && exactFile(files.historyFile(0), damaged));
            r20Continue("nullable Bank graph tail", loaded);
            check("R20 unavailable Bank graph data has a visible optional-input notice", r20Notice(loaded, scope, "graph"));
        }
    }

    private static void r20ExternalSaves(SaveWriter.Job early) throws Exception {
        GameFiles original = GameFiles.scratch("SAVE1-R20-external-saves-app");
        Game control = r20Native(original, early, 0);
        JsonObject expected = r18CityFigures(control);
        String graphs = historyDigest(control.getHistorySave());
        Path logical = original.getDirectory().resolve("saves");
        Path external = TempDirs.create("SAVE1-R20-external-saves-target").resolve("native-saves");
        Files.move(logical, external);
        if (!r19DirectoryAlias(logical, external)) throw new IOException("R20 needs a real saves-directory symlink or junction");
        check("R20 only saves is physically redirected outside its still-real app directory",
                Files.isSameFile(logical, external) && !external.toRealPath().startsWith(original.getDirectory().toRealPath())
                        && Files.isDirectory(original.getDirectory(), java.nio.file.LinkOption.NOFOLLOW_LINKS));
        GameFiles files = new GameFiles(original.getDirectory(), original.getDirectory().resolve("no-legacy"));
        Game city = new Game(files);
        quiet(() -> { city.loadGameSave(0); city.resumeGame(); return null; });
        check("R20 an independently redirected saves directory loads the exact native city and complete graphs",
                city.getLoadFailure() == null && expected.equals(r18CityFigures(city)) && graphs.equals(historyDigest(city.getHistorySave())));
        r20Continue("external physical saves authority", city);
        check("R20 external saves keeps native output, backup and pending authority in its real saves directory",
                Files.isSameFile(files.saveFile(0).getParent(), external) && savedPairTokenMatches(files, 0)
                        && savedPairTokenMatches(files, 10) && Files.isRegularFile(backupOf(files.historyFile(0))));
    }

    /** Make a real directory alias first, then remove its empty target: failure to create it is a red premise. */
    private static void r20DanglingDirectory(Path alias, Path target) throws Exception {
        Files.createDirectories(alias.getParent());
        Files.createDirectories(target);
        if (!r19DirectoryAlias(alias, target)) throw new IOException("R20 needs a real symbolic link or junction: " + alias);
        Files.delete(target);
        check("R20 actual OS alias is present without following links while its former directory target is absent",
                Files.exists(alias, java.nio.file.LinkOption.NOFOLLOW_LINKS) && Files.notExists(target)
                        && !Files.exists(alias));
    }

    private static void r20UnrelatedSlot(SaveWriter.Job early) throws Exception {
        GameFiles files = GameFiles.scratch("SAVE1-R20-unrelated-slot-alias");
        Game city = r20Native(files, early, 10);
        Path alias = files.requestedSaveFile(1);
        r20DanglingDirectory(alias, files.getDirectory().resolve("removed-unrelated-target"));
        check("R20 unrelated slot1 contains only a scratch directory alias and no city bytes; healthy slot10 is the only native save",
                Files.exists(alias, java.nio.file.LinkOption.NOFOLLOW_LINKS)
                        && Files.notExists(files.requestedSaveFile(0)) && savedPairTokenMatches(files, 10));
        r20Case("unrelated slot alias public Save As", () -> {
            try (OptionalReads.Scope scope = OptionalReads.scope()) {
                GameFiles.Result result = quiet(() -> city.saveGame(10, "R20 healthy Save As10 beside unrelated alias"));
                check("R20 a dangling unrelated slot cannot refuse a healthy public Save As10", result.whole() && savedPairTokenMatches(files, 10));
                check("R20 skipped unrelated save alias has a visible optional-input notice", r20Notice(city, scope, "save"));
            }
        });
        r20Case("unrelated slot alias real start-menu discovery", () -> {
            try (OptionalReads.Scope scope = OptionalReads.scope()) {
                var ui = new ham.citybuildersim.ui.UserInterface(city);
                var any = ui.getClass().getDeclaredMethod("anySaveFile"); any.setAccessible(true);
                var header = ui.getClass().getDeclaredMethod("headerOf", int.class); header.setAccessible(true);
                check("R20 real start-menu discovery reaches healthy slot10 beyond a dangling unrelated slot1",
                        Boolean.TRUE.equals(any.invoke(ui)) && header.invoke(ui, 10) != null);
                check("R20 real start-menu discovery reports the unavailable optional slot", r20Notice(city, scope, "save"));
            }
        });
        r20Case("unrelated slot alias native continuation", () -> r20Continue("unrelated slot alias", city));
    }

    private static void r20DisconnectedRecordings(SaveWriter.Job early, boolean recording) throws Exception {
        GameFiles files = GameFiles.scratch("SAVE1-R20-recordings-disconnected-" + recording);
        Game city = r20Native(files, early, 0);
        Path root = files.getDirectory().resolve("recordings");
        if (recording) {
            quiet(() -> { city.setRecording(true); return null; });
            check("R20 recording premise records an actual audited close before the external drive disconnects",
                    r16Months(city, city.getMonth() + 1));
            quiet(() -> { city.awaitSaves(); return null; });
        }
        Files.createDirectories(root);
        Path retained = files.getDirectory().resolve("recordings-retained");
        Files.move(root, retained);
        Map<String, String> original = ReplayCheck.hashes(retained);
        r20DanglingDirectory(root, files.getDirectory().resolve("removed-recordings-target"));
        check("R20 disconnected recordings premise retains actual prior bytes and the intended recording mode " + recording,
                city.isRecording() == recording && (!recording || !original.isEmpty()));
        try (OptionalReads.Scope scope = OptionalReads.scope()) {
            r20Continue("disconnected recordings " + recording, city);
            check("R20 disconnected optional recordings has a visible notice in mode " + recording,
                    r20Notice(city, scope, "record"));
        }
        check("R20 disconnected recordings never alter their preserved original bytes in mode " + recording,
                original.equals(ReplayCheck.hashes(retained)));
    }

    private static void r20DanglingLegacy(SaveWriter.Job early) throws Exception {
        GameFiles nativeFiles = GameFiles.scratch("SAVE1-R20-dangling-legacy");
        Game control = r20Native(nativeFiles, early, 0);
        JsonObject expected = r18CityFigures(control);
        String graphs = historyDigest(control.getHistorySave());
        Path legacy = nativeFiles.getDirectory().resolve("old-import-directory");
        r20DanglingDirectory(legacy, nativeFiles.getDirectory().resolve("removed-old-import-target"));
        try (OptionalReads.Scope scope = OptionalReads.scope()) {
            GameFiles files = new GameFiles(nativeFiles.getDirectory(), legacy);
            check("R20 a dangling optional legacy folder permits construction of native GameFiles", true);
            check("R20 dangling legacy discovery copies no legacy city bytes into any numbered slot", files.migrateLegacy().isEmpty());
            Game city = new Game(files);
            quiet(() -> { city.loadGameSave(0); city.resumeGame(); return null; });
            check("R20 dangling legacy import leaves the existing whole native city and every graph loadable and exact",
                    city.getLoadFailure() == null && expected.equals(r18CityFigures(city)) && graphs.equals(historyDigest(city.getHistorySave())));
            r20Continue("dangling optional legacy directory", city);
            check("R20 unavailable legacy import has a visible optional-input notice", r20Notice(city, scope, "legacy"));
        }
    }

    /** Public Save As, a real audited close and public Quit must all survive an independent optional-input fault. */
    private static void r20Continue(String label, Game city) throws Exception {
        if (city.getLoadFailure() != null) throw new IOException("R20 " + label + " cannot continue a refused native load: " + city.getLoadFailure());
        GameFiles files = city.getGameFiles();
        JsonObject before = r18CityFigures(city);
        String beforeGraphs = historyDigest(city.getHistorySave());
        GameFiles.Result saved = quiet(() -> city.saveGame(10, "R20 " + label + " Save As10"));
        check("R20 " + label + " public Save As10 completes a whole native pair", saved.whole() && savedPairTokenMatches(files, 10));
        Game savedAgain = new Game(new GameFiles(files.getDirectory(), files.getDirectory().resolve("reopen-no-legacy")));
        quiet(() -> { savedAgain.loadGameSave(10); savedAgain.resumeGame(); return null; });
        check("R20 " + label + " Save As10 reopens exact city figures and every accepted graph",
                savedAgain.getLoadFailure() == null && before.equals(r18CityFigures(savedAgain))
                        && beforeGraphs.equals(historyDigest(savedAgain.getHistorySave())));
        city.useSaveClockForChecks(() -> 0L);
        boolean conserved = r16Months(city, city.getMonth() + 1);
        JsonObject after = r18CityFigures(city);
        String afterGraphs = historyDigest(city.getHistorySave());
        quiet(() -> { city.saveForQuit(); city.awaitSaves(); return null; });
        check("R20 " + label + " real month remains audited and public Quit saves its whole current pair",
                conserved && city.getLastSaveResult() != null && city.getLastSaveResult().whole() && savedPairTokenMatches(files, 0));
        Game reopened = new Game(new GameFiles(files.getDirectory(), files.getDirectory().resolve("quit-reopen-no-legacy")));
        quiet(() -> { reopened.loadGameSave(0); reopened.resumeGame(); return null; });
        check("R20 " + label + " Quit reopens exact city figures and all actual observations without future rows",
                reopened.getLoadFailure() == null && after.equals(r18CityFigures(reopened))
                        && afterGraphs.equals(historyDigest(reopened.getHistorySave())) && !hasFutureHistory(reopened));
    }

    private static boolean r20Notice(Game city, OptionalReads.Scope scope, String subject) {
        var issues = new ArrayList<>(scope.issues());
        if (city.getLastSaveResult() != null) issues.addAll(city.getLastSaveResult().optionalIssues);
        if (issues.stream().anyMatch(issue -> issue.purpose().toLowerCase(java.util.Locale.ROOT).contains(subject)
                && issue.detail() != null && !issue.detail().isBlank())) return true;
        return city.getInbox().all().stream().filter(notice -> !notice.isResolved()).flatMap(notice -> notice.getBody().stream())
                .map(line -> line.toLowerCase(java.util.Locale.ROOT)).anyMatch(line -> line.contains(subject)
                        && (line.contains("unavailable") || line.contains("could not") || line.contains("not available") || line.contains("missing")));
    }

    /** Freeze all three optional backup members and every journal/bundle while the kernel denies history reads. */
    private static void r19UnreadableBackup(GameFiles healthy) throws Exception {
        GameFiles copy = GameFiles.scratch("SAVE1-R19-optional-backup-read-denied");
        r18CopyFolder(healthy, copy);
        Map<String, String> healthyBytes = ReplayCheck.hashes(healthy.getDirectory());
        Path backup = backupOf(copy.historyFile(0));
        Map<String, String> retained = r19BackupInventory(copy);
        check("R19 backup denial begins with a healthy latest native autosave and a genuinely different complete backup generation",
                savedPairTokenMatches(copy, 0) && Files.isRegularFile(backup)
                        && !fileHash(backup).equals(fileHash(copy.historyFile(0)))
                        && Files.isRegularFile(backupOf(copy.saveFile(0))) && Files.isRegularFile(backupOf(copy.mapFile(0))));
        for (int attempt = 1; attempt <= 2; attempt++) {
            GameFiles files = new GameFiles(copy.getDirectory(), copy.getDirectory().resolveSibling("fresh-no-legacy-" + attempt));
            Game city = new Game(files);
            DataSave current = new com.google.gson.Gson().fromJson(Files.readString(files.saveFile(0)), DataSave.class);
            String label = "R19 unreadable backup fresh instance " + attempt;
            try { withUnreadableFile(backup, () -> {
                check(label + " is a regular history backup whose bytes the OS actually refuses to read",
                        Files.isRegularFile(backup) && fileReadFails(backup));
                quiet(() -> { city.loadGameSave(0); city.resumeGame(); return null; });
                check(label + " resumes the exact healthy latest city while only the old history backup is denied",
                        city.getLoadFailure() == null && city.getMonth() == current.getMonth()
                                && Double.compare(city.getCash(), current.getCash()) == 0 && !hasFutureHistory(city));
                city.useSaveClockForChecks(() -> 0L);
                boolean conserved = r16Months(city, current.getMonth() + 1);
                JsonObject expected = r18CityFigures(city);
                HistorySave expectedHistory = city.getHistorySave().snapshot();
                quiet(() -> { city.saveForQuit(); return null; });
                check(label + " plays an audited month and public Quit writes the whole current native pair",
                        conserved && city.getLastSaveResult() != null && city.getLastSaveResult().whole() && savedPairTokenMatches(files, 0));
                Game reopened = new Game(new GameFiles(files.getDirectory(), files.getDirectory().resolveSibling("reopen-no-legacy")));
                quiet(() -> { reopened.loadGameSave(0); reopened.resumeGame(); return null; });
                check(label + " reopens exact current figures and every actual observation",
                        reopened.getLoadFailure() == null && expected.equals(r18CityFigures(reopened))
                                && expectedHistory.getMonth().equals(reopened.getHistorySave().getMonth())
                                && historyDigest(expectedHistory).equals(historyDigest(reopened.getHistorySave())) && !hasFutureHistory(reopened));
                check(label + " gives a plain notice that the unavailable backup was left unchanged",
                        city.getInbox().all().stream().flatMap(notice -> notice.getBody().stream())
                                .map(line -> line.toLowerCase(java.util.Locale.ROOT)).anyMatch(line -> line.contains("backup")
                                        && (line.contains("could not") || line.contains("unavailable") || line.contains("not available"))
                                        && (line.contains("unchanged") || line.contains("kept"))));
            }); } catch (Exception failure) {
                System.out.println("SAVE1 " + label + " exception: " + failure);
                check(label + " completes the actual denied-backup public actions", false);
            }
            check(label + " leaves all three backup members and every journal/bundle byte and directory unchanged after unlock",
                    retained.equals(r19BackupInventory(copy)) && healthyBytes.equals(ReplayCheck.hashes(healthy.getDirectory())));
        }
    }

    private static Map<String, String> r19BackupInventory(GameFiles files) throws Exception {
        Map<String, String> out = new java.util.TreeMap<>();
        try (var paths = Files.walk(files.savesDirectory())) {
            for (Path path : paths.toList()) {
                String name = files.savesDirectory().relativize(path).toString().replace('\\', '/');
                if (name.endsWith(".bak") || name.endsWith(".backup-pending.json") || name.contains(".backup-bundles"))
                    out.put(name, Files.isDirectory(path) ? "directory" : fileHash(path));
            }
        }
        return out;
    }

    /** The real R18 restored B22/H19 gap reaches December and January without inventing its missing closes. */
    private static void r19GapMoney(GameFiles source, List<Double> savedRing) throws Exception {
        GameFiles files = GameFiles.scratch("SAVE1-R19-real-R18-gap-money");
        r18CopyFolder(source, files);
        Map<String, String> sourceBytes = ReplayCheck.hashes(source.getDirectory());
        Game city = new Game(files);
        quiet(() -> { city.loadGameSave(0); city.resumeGame(); return null; });
        List<Integer> prefix = List.copyOf(city.getHistorySave().getMonth());
        List<Double> ring = savedRing == null ? new ArrayList<>() : new ArrayList<>(savedRing);
        check("R19 money starts at the actual restored city22 with its legitimate H19 prefix and exact saved GDP ring",
                city.getLoadFailure() == null && city.getMonth() == 22 && !prefix.isEmpty()
                        && prefix.get(prefix.size() - 1) == 19 && !prefix.contains(20) && !prefix.contains(21) && !prefix.contains(22)
                        && savedRing != null && ring.equals(city.getEconomyManager().getNationalAccounts().getHistory()));
        check("R19 idle city22 with H19 keeps its actual calendar anchor rather than the history endpoint",
                r19VolatilityAnchor(city) == 22);
        city.useSaveClockForChecks(() -> 0L);
        city.getAutoBuilder().setOn(false, city.getDecisions());
        city.setFundDial(.5);
        city.setRolloverMode(Rollover.Mode.TWELVE_MONTH_BILL);
        r19MoneyReaders(city);
        for (int through = 23; through <= 24; through++) {
            check("R19 gap actual month " + through + " closes with the unchanged money audit", r16Months(city, through));
            ring.add(city.getEconomyManager().getNationalAccounts().getGdp());
            r19MoneyReaders(city);
        }
        List<Integer> expectedAxis = new ArrayList<>(prefix); expectedAxis.add(23); expectedAxis.add(24);
        check("R19 gap December axis appends only the two actual B23/B24 observations and preserves every prefix row",
                expectedAxis.equals(city.getHistorySave().getMonth()) && strictlyOrdered(city.getHistorySave())
                        && ring.equals(city.getEconomyManager().getNationalAccounts().getHistory()));
        HistorySave history = city.getHistorySave();
        double year = r19CashSurplus(history, 24, Rollover.NETTING_MONTHS, false);
        double operating = r19CashSurplus(history, 24, Rollover.NETTING_MONTHS, true);
        double floor = r19Spending(history, 24);
        double issue = Math.max(10 * city.fundingLot("Note"), 4 * Math.max(0, operating) + 4 * floor);
        quiet(() -> city.handleTBillLogic(issue, 1, city.fundingLot("Note"), Auction.Cap.FILL));
        Rollover.Plan plan = city.rolloverPlan();
        double cash = city.getCash(), used = city.getRollover().usedInYear(24);
        double[] payment = TreasuryFund.payIn(city.getFundDial(), year, year - used, cash, floor);
        double afterPayCash = cash - payment[0] - payment[1];
        double actualNetting = Rollover.netting(operating, used + payment[0], afterPayCash, plan.due());
        System.out.printf("SAVE1 R19 December calendar evidence: budget %.9g reader %.9g, operating %.9g plan %.9g, spending %.9g reader %.9g, cash %.9g due %.9g, expected fund %.9g+%.9g netted %.9g%n",
                year, city.surplusOverLastYear(), operating, plan.surplus(), floor, city.monthOfSpending(), cash, plan.due(), payment[0], payment[1], actualNetting);
        check("R19 real native bill creates a positive operating rollover controlled by surplus rather than due or cash caps",
                operating > 0 && plan.due() > operating && cash > operating + floor
                        && actualNetting > 0 && actualNetting < plan.due() && actualNetting < afterPayCash);
        check("R19 actual pre-December rollover plan reads the calendar year and the fund's calendar reservation",
                r19Same(plan.surplus(), operating)
                        && r19Same(plan.used(), used + TreasuryFund.reservedFor(city.getFundDial(), year))
                        && r19Same(plan.netted(), Rollover.netting(operating,
                                used + TreasuryFund.reservedFor(city.getFundDial(), year), cash, plan.due())));
        check("R19 actual December-to-January press conserves every monetary account", r16Months(city, 25));
        ring.add(city.getEconomyManager().getNationalAccounts().getGdp());
        TreasuryFund fund = city.getFund();
        System.out.printf("SAVE1 R19 January actual evidence: fund booked %d year %.9g paid %.9g+%.9g; rollover booked %d due %.9g netted %.9g%n",
                fund.getLastPayInMonth(), fund.getLastPayInYearSurplus(), fund.getLastPayInFromSurplus(), fund.getLastPayInFromCash(),
                city.getRollover().getLastMonth(), city.getRollover().getLastDue(), city.getRollover().getLastNetted());
        check("R19 actual fund year-end records only available cash flows in calendar13-24, even when that year saves zero",
                fund.getLastPayInMonth() == 24 && r19Same(fund.getLastPayInYearSurplus(), year)
                        && r19Same(fund.getLastPayInFromSurplus(), payment[0]) && r19Same(fund.getLastPayInFromCash(), payment[1])
                        && (year > 0 ? payment[0] + payment[1] > 0 : payment[0] + payment[1] == 0));
        check("R19 actual rollover uses the same calendar operating flows after the fund takes its share exactly once",
                city.getRollover().getLastMonth() == 24 && r19Same(city.getRollover().getLastDue(), plan.due())
                        && r19Same(city.getRollover().getLastNetted(), actualNetting));
        r19MoneyReaders(city);
        double paidSurplus = fund.getPaidInFromSurplus(), paidCash = fund.getPaidInFromCash();
        check("R19 actual second January press remains audited", r16Months(city, 26));
        ring.add(city.getEconomyManager().getNationalAccounts().getGdp());
        r19MoneyReaders(city);
        check("R19 January does not repeat December's fund payment or erase the exact independent native GDP ring",
                fund.getLastPayInMonth() == 24 && r19Same(fund.getPaidInFromSurplus(), paidSurplus)
                        && r19Same(fund.getPaidInFromCash(), paidCash)
                        && ring.equals(city.getEconomyManager().getNationalAccounts().getHistory())
                        && sourceBytes.equals(ReplayCheck.hashes(source.getDirectory())));
    }

    /** Independent fixture oracle: actual axis intervals, never the last N stored rows or a new production API. */
    private static double[] r19Calendar(HistorySave history, String key, int through, int count) {
        double[] values = history.raw(key), out = new double[count];
        Arrays.fill(out, Double.NaN);
        int first = through - count + 1;
        for (int i = 0; i < history.getMonth().size(); i++) {
            int end = Math.min(through, history.getMonth().get(i));
            int width = history.monthsIn(i), start = Math.max(first, history.getMonth().get(i) - width + 1);
            double value = values[i];
            if (YearBook.kindOf(key) == YearBook.Kind.FLOW) value /= width;
            for (int month = start; month <= end; month++) out[month - first] = value;
        }
        return out;
    }

    private static boolean r19SameWindow(double[] actual, double[] expected) {
        if (actual.length != expected.length) return false;
        for (int i = 0; i < actual.length; i++) if (!r19Same(actual[i], expected[i])) return false;
        return true;
    }

    /** This year's graph requires twelve genuinely represented dates; an absent date is not zero GDP. */
    private static double r19OutputYear(HistorySave history, int through, boolean real) {
        double[] gdp = r19Calendar(history, "gdp", through, YearBook.MONTHS_A_YEAR);
        double[] price = r19Calendar(history, "priceIndex", through, YearBook.MONTHS_A_YEAR);
        double sum = 0;
        for (int i = 0; i < gdp.length; i++) {
            if (Double.isNaN(gdp[i]) || real && !(price[i] > 0)) return Double.NaN;
            sum += real ? gdp[i] / price[i] : gdp[i];
        }
        return sum;
    }

    /** The existing folded-year candidates, then actual twelve-calendar-month sums in the monthly tail. */
    private static double r19WorstProvisions(HistorySave history) {
        double[] values = history.raw("bankProvisions");
        double worst = -Double.MAX_VALUE;
        boolean found = false;
        int first = history.yearlyPoints();
        for (int i = 0; i < first; i++) if (!Double.isNaN(values[i])) {
            worst = Math.max(worst, values[i]); found = true;
        }
        while (first < values.length && Double.isNaN(values[first])) first++;
        for (int i = first; i < values.length; i++) {
            int end = history.getMonth().get(i);
            if (end - history.getMonth().get(first) + 1 < YearBook.MONTHS_A_YEAR && i + 1 < values.length) continue;
            int start = i;
            while (start > first && history.getMonth().get(start - 1) >= end - YearBook.MONTHS_A_YEAR + 1) start--;
            double sum = 0;
            for (int j = start; j <= i; j++) sum += r19Recorded(values[j]);
            worst = Math.max(worst, sum); found = true;
        }
        return found ? worst : 0;
    }

    private static double r19CashSurplus(HistorySave history, int through, int count, boolean operating) {
        double[] surplus = r19Calendar(history, "surplus", through, count);
        double[] exchange = r19Calendar(history, "debtExchange", through, count);
        double[] capital = r19Calendar(history, "cityCapital", through, count);
        double sum = 0;
        for (int i = 0; i < surplus.length; i++) if (!Double.isNaN(surplus[i]))
            sum += surplus[i] - r19Recorded(exchange[i]) + (operating ? r19Recorded(capital[i]) : 0);
        return sum;
    }

    private static double r19Spending(HistorySave history, int through) {
        double[] revenue = r19Calendar(history, "revenue", through, Rollover.NETTING_MONTHS);
        double[] surplus = r19Calendar(history, "surplus", through, Rollover.NETTING_MONTHS);
        double[] gain = r19Calendar(history, "retiredGain", through, Rollover.NETTING_MONTHS);
        double[] exchange = r19Calendar(history, "debtExchange", through, Rollover.NETTING_MONTHS);
        double sum = 0; int observed = 0;
        for (int i = 0; i < revenue.length; i++) if (!Double.isNaN(revenue[i]) && !Double.isNaN(surplus[i])) {
            sum += revenue[i] - surplus[i] + r19Recorded(gain[i]) + r19Recorded(exchange[i]); observed++;
        }
        return observed > 0 ? Math.max(0, sum / observed) : 0;
    }

    private static double r19Recorded(double value) { return Double.isNaN(value) ? 0 : value; }

    private static boolean r19Same(double actual, double expected) {
        return Double.isNaN(expected) ? Double.isNaN(actual) : Double.isFinite(actual)
                && Math.abs(actual - expected) <= 1e-9 * Math.max(1, Math.abs(expected));
    }

    private static void r19MoneyReaders(Game city) {
        HistorySave h = city.getHistorySave(); int month = city.getMonth(), ytd = CityCalendar.monthOfYear(month);
        double year = r19CashSurplus(h, month, Rollover.NETTING_MONTHS, false);
        double operating = r19CashSurplus(h, month, Rollover.NETTING_MONTHS, true);
        double[] s = r19Calendar(h, "surplus", month, ytd), x = r19Calendar(h, "debtExchange", month, ytd);
        double exchange = 0, revenue = 0;
        for (int i = 0; i < s.length; i++) if (!Double.isNaN(s[i])) exchange += r19Recorded(x[i]);
        for (double value : r19Calendar(h, "revenue", month, GovernmentView.REVENUE_MONTHS)) revenue += r19Recorded(value);
        check("R19 calendar money readers at actual month " + month + " select only exact available calendar months",
                r19Same(city.surplusOverLastYear(), year) && r19Same(city.operatingSurplusOverLastYear(), operating)
                        && r19Same(city.deficitOverLastYear(), Math.max(0, -operating))
                        && r19Same(city.monthOfSpending(), r19Spending(h, month))
                        && r19Same(city.surplusThisYearSoFar(), r19CashSurplus(h, month, ytd, false))
                        && r19Same(city.debtExchangeThisYearSoFar(), exchange)
                        && r19Same(city.fundReservation(), city.getFund().getLastPayInMonth() == month ? 0
                                : TreasuryFund.reservedFor(city.getFundDial(), r19CashSurplus(h, month, ytd, false)))
                        && r19Same(GovernmentView.of(city).annualRevenue(), revenue));
        int last = h.getMonth().get(h.getMonth().size() - 1);
        double total = 0;
        for (double value : r19Calendar(h, "revenue", last, Rollover.NETTING_MONTHS)) total += r19Recorded(value);
        check("R19 history recent-total and live financial volatilities respect calendar gaps at month " + month,
                r19Same(h.recentTotal("revenue", Rollover.NETTING_MONTHS), total)
                        && r19Same(city.bankVolatility(), TreasuryFund.annualVolatility(r19Calendar(h,
                                HistorySave.priceKey(Equity.COMPANIES[Equity.BANK]), month, TreasuryFund.VOLATILITY_MONTHS + 1)))
                        && r19Same(city.rateVolatility(), CallTree.volatility(r19Calendar(h, "interestRate", month, CallTree.VOL_MONTHS + 1))));
        r19MoneyDisplays(city);
    }

    private static void r19MoneyDisplays(Game city) {
        HistorySave h = city.getHistorySave();
        int last = h.getMonth().get(h.months() - 1);
        String bank = Equity.COMPANIES[Equity.BANK], priceKey = HistorySave.priceKey(bank);
        boolean endpoints = true;
        for (int months : new int[] {1, 2, FundView.MOVE_MONTHS}) {
            double[] values = r19Calendar(h, priceKey, last, months + 1);
            double then = values[0], now = values[months];
            double move = then >= FundView.MIN_RECORDED_PRICE && now >= FundView.MIN_RECORDED_PRICE ? now / then - 1 : Double.NaN;
            endpoints &= r19Same(FundView.move(h, bank, months), move)
                    && FundView.recordShort(h, bank, months) == (Double.isNaN(then) || Double.isNaN(now));
        }
        int count = Math.min(FundView.MOVE_MONTHS + 1, last - h.firstMonthOf(0) + 1);
        check("R19 fund returns use genuine calendar endpoints and sparklines retain missing dates at city month " + city.getMonth(),
                endpoints && r19SameWindow(FundView.spark(h, bank, FundView.MOVE_MONTHS), r19Calendar(h, priceKey, last, count)));
        boolean moves = true;
        for (VaultView.Row row : VaultView.of(city).rows()) {
            if (row.index() == ForeignAccounts.GOLD) continue;
            double[] values = r19Calendar(h, HistorySave.worldRateKey(row.code()), city.getMonth(), 2);
            double expected = Nations.DOLLAR.equals(row.code()) ? 0
                    : values[0] > 0 && values[1] > 0 ? values[0] / values[1] - 1 : Double.NaN;
            moves &= r19Same(row.move(), expected);
        }
        check("R19 vault monthly FX moves use the actual city calendar and leave unavailable endpoints blank at month " + city.getMonth(), moves);
        double[] nominal = YearBook.gdpYear(h), real = YearBook.realGdpYear(h), growth = YearBook.realGrowth(h);
        check("R19 rolling output and worst provisions respect the actual gap at city month " + city.getMonth(),
                r19Same(nominal[nominal.length - 1], r19OutputYear(h, last, false))
                        && r19Same(real[real.length - 1], r19OutputYear(h, last, true))
                        && r19SameWindow(YearBook.realGrowthTail(h, 1), Arrays.copyOfRange(growth, growth.length - 1, growth.length))
                        && r19Same(h.worstYear("bankProvisions"), r19WorstProvisions(h)));
        boolean windows = true;
        for (String key : List.of("gdp", "surplus", "revenue", "cityCapital", "interestRate", priceKey))
            windows &= r19SameWindow(h.monthlyWindow(key, city.getMonth(), Rollover.NETTING_MONTHS),
                    r19Calendar(h, key, city.getMonth(), Rollover.NETTING_MONTHS));
        check("R19 shared month windows retain exactly twelve slots and actual NaN holes at city month " + city.getMonth(), windows);
    }

    private static void r18CopyFolder(GameFiles source, GameFiles destination) throws IOException {
        try (var paths = Files.walk(source.getDirectory())) {
            for (Path path : paths.toList()) {
                Path target = destination.getDirectory().resolve(source.getDirectory().relativize(path));
                if (Files.isDirectory(path)) Files.createDirectories(target); else Files.copy(path, target);
            }
        }
    }

    /** Compare every monthly numeric series that recovery actually made available; absent observations stay absent. */
    private static boolean r18OwnRowsAfter(HistorySave actual, HistorySave expected, int after) {
        var gson = new com.google.gson.Gson();
        return r18OwnRows(gson.toJsonTree(actual).getAsJsonObject(), gson.toJsonTree(expected).getAsJsonObject(),
                actual.getMonth(), expected.getMonth(), after);
    }

    /** Print components of the unchanged exact-city and complete-series requirements when a restore differs. */
    private static void r18RestoredComponents(String phase, Game actual, JsonObject city, HistorySave history) {
        if (actual.getLoadFailure() != null) {
            System.out.println("SAVE1 R18-2 " + phase + " components: load=" + actual.getLoadFailure());
            return;
        }
        var cityDiff = new ArrayList<String>();
        SaveFileCheck.leavesOff("", city, r18CityFigures(actual), cityDiff);
        HistorySave got = actual.getHistorySave();
        boolean own = r18OwnRowsAfter(got, history, 19);
        if (actual.getLoadFailure() == null && cityDiff.isEmpty() && own && !hasFutureHistory(actual) && strictlyOrdered(got)) return;
        var rows = new ArrayList<String>();
        for (String key : got.seriesByName().keySet()) {
            double[] values = got.aligned(key), expected = history.aligned(key);
            for (int i = 0; i < got.getMonth().size(); i++) {
                int month = got.getMonth().get(i);
                if (month <= 19) continue;
                int at = history.getMonth().indexOf(month);
                if (at < 0 || Double.compare(values[i], expected[at]) != 0) {
                    if (rows.size() < 8) rows.add(key + " month " + month + ": " + values[i] + " vs " + (at < 0 ? "missing" : expected[at]));
                    break;
                }
            }
        }
        System.out.println("SAVE1 R18-2 " + phase + " components: load=" + actual.getLoadFailure() + ", city=" + cityDiff
                + ", axis=" + got.getMonth() + ", ownRows=" + own + ", future=" + hasFutureHistory(actual)
                + ", ordered=" + strictlyOrdered(got) + ", rows=" + rows);
    }

    private static boolean r18OwnRows(JsonObject actual, JsonObject expected, List<Integer> axis, List<Integer> ownAxis, int after) {
        for (var entry : actual.entrySet()) {
            String name = entry.getKey();
            if (Set.of("month", "foldedMonths", "tradeByPartner", "timelineAncestors").contains(name)) continue;
            var value = entry.getValue();
            var own = expected.get(name);
            if (value.isJsonObject()) {
                if (own == null || !own.isJsonObject()
                        || !r18OwnRows(value.getAsJsonObject(), own.getAsJsonObject(), axis, ownAxis, after)) return false;
            } else if (value.isJsonArray() && !value.getAsJsonArray().isEmpty()) {
                var rows = value.getAsJsonArray();
                if (!rows.get(0).isJsonPrimitive() || !rows.get(0).getAsJsonPrimitive().isNumber()) continue;
                if (own == null || !own.isJsonArray()) return false;
                var ownRows = own.getAsJsonArray();
                for (int i = Math.max(0, axis.size() - rows.size()); i < axis.size(); i++) {
                    if (axis.get(i) <= after) continue;
                    int oi = ownAxis.indexOf(axis.get(i)) - (ownAxis.size() - ownRows.size());
                    if (oi < 0 || oi >= ownRows.size()
                            || !rows.get(i - (axis.size() - rows.size())).equals(ownRows.get(oi))) return false;
                }
            }
        }
        return true;
    }

    /** Optional graph availability cannot change the city's saved figures, buildings, policy or accounts. */
    private static JsonObject r18CityFigures(Game city) {
        JsonObject result = figures(city);
        result.remove("historyRows");
        var gson = new com.google.gson.Gson();
        result.add("buildings", stackState(city));
        result.add("taxes", gson.toJsonTree(city.getEconomyManager().getTaxPolicy()));
        result.add("accounts", gson.toJsonTree(city.getEconomyManager().getNationalAccountsState()));
        result.addProperty("gdp", city.getEconomyManager().getMonthGdp());
        return result;
    }

    /** Reopening the latest whole city is a continuation even when Quit writes at that same month. */
    private static void r17ResumeQuit(SaveWriter.Job early) throws Exception {
        GameFiles files = GameFiles.scratch("SAVE1-R17-newest-resume-quit");
        SaveWriter.Job seed = r17IndependentPair(files, 0, early);
        List<Path> actualStages = new ArrayList<>();
        seed.stageForChecks = phase -> {
            if (!phase.equals("beforeOrigin")) return;
            try (var paths = Files.walk(files.getDirectory(), 5)) {
                actualStages.addAll(paths.filter(Files::isRegularFile).filter(path ->
                        path.getParent().getFileName().toString().equals(".pending-histories")
                                && path.getFileName().toString().startsWith(files.saveFile(0).getFileName() + ".history-")
                                && path.getFileName().toString().endsWith(".tmp")).toList());
            } catch (IOException failed) { throw new IllegalStateException(failed); }
        };
        boolean nativeSeed;
        try { nativeSeed = quiet(seed::write).whole(); }
        finally { seed.stageForChecks = null; }
        check("R17-8 native seed exposes the actual private full history prefix before its completed install",
                nativeSeed && actualStages.size() == 1);
        SavedTimeline.Context previous = SavedTimeline.context(new com.google.gson.Gson().fromJson(
                Files.readString(files.saveFile(0)), DataSave.class));
        String expected = historyDigest(early.history());
        Map<String, String> origins = r15OriginHashes(files);
        Map<Path, String> originals = originalHashes(files);
        int firstQuitFiles = -1;
        boolean completed = true, continued = true, exact = true, bounded = true, noArchives = true;
        for (int sitting = 0; sitting < 8; sitting++) {
            Game city = new Game(files);
            quiet(() -> { city.loadGameSave(0); city.resumeGame(); return null; });
            SavedTimeline.Loaded parent = city.liveSaveForChecks().writeSession().loaded;
            quiet(() -> { city.saveForQuit(); return null; });
            JsonObject saved = object(Files.readAllBytes(files.saveFile(0)));
            completed &= city.getLoadFailure() == null && city.getLastSaveResult() != null
                    && city.getLastSaveResult().whole() && savedPairTokenMatches(files, 0);
            DataSave child = new com.google.gson.Gson().fromJson(saved, DataSave.class);
            continued &= parent != null && previous.equals(parent.city()) && SaveFileCheck.loadedChild(parent, child);
            previous = SavedTimeline.context(child);
            exact &= city.getMonth() == early.data().getMonth() && !hasFutureHistory(city)
                    && expected.equals(historyDigest(city.getHistorySave()));
            noArchives &= origins.equals(r15OriginHashes(files)) && originals.equals(originalHashes(files));
            int currentFiles = ReplayCheck.hashes(files.savesDirectory()).size();
            if (sitting == 0) firstQuitFiles = currentFiles;
            bounded &= currentFiles <= firstQuitFiles;
        }
        check("R17-8 fixture completes eight newest same-month Resume and real Quit writes as matching native pairs", completed);
        check("R17-8 eight newest same-month Resume and real Quit sittings prove each loaded parent/cutoff and retain every graph observation", continued && exact);
        check("R17-8 pure Resume/Quit creates no full native origins or archives and keeps the save folder bounded", noArchives && bounded);
        List<Path> pendingFolders;
        try (var paths = Files.walk(files.getDirectory(), 5)) {
            pendingFolders = paths.filter(Files::isDirectory).filter(path ->
                    path.getFileName().toString().equals(".pending-histories")).toList();
        }
        boolean onlySmallMetadata = pendingFolders.size() == 1 && actualStages.size() == 1
                && pendingFolders.get(0).equals(actualStages.get(0).getParent());
        for (Path folder : pendingFolders) try (var paths = Files.list(folder)) {
            for (Path member : paths.toList()) {
                String name = member.getFileName().toString();
                boolean fullStage = name.startsWith(files.saveFile(0).getFileName() + ".history-") && name.endsWith(".tmp");
                onlySmallMetadata &= !fullStage && Files.isRegularFile(member) && name.equals(files.saveFile(0).getFileName() + ".json")
                        && Files.size(member) < Files.size(files.historyFile(0));
            }
        }
        check("R17-8 eight whole Quits leave an actual private history folder with only bounded small metadata and no full staged history",
                completed && onlySmallMetadata);
    }

    /** Find the registry files the real writer created, without reconstructing its private key. */
    private static List<Path> r17HeadFiles(GameFiles files) throws IOException {
        try (var paths = Files.walk(files.getDirectory(), 5)) {
            return paths.filter(Files::isRegularFile).filter(path ->
                    path.getParent().getFileName().toString().equals(".timeline-heads")
                            && path.getFileName().toString().endsWith(".json")).toList();
        }
    }

    /** Keep each deliberately damaged authority independent of the live A19 seed and the other IO controls. */
    private static SaveWriter.Job r17IndependentPair(GameFiles files, int slot, SaveWriter.Job source) {
        var gson = new com.google.gson.Gson();
        DataSave copy = gson.fromJson(gson.toJson(source.data()), DataSave.class);
        copy.setHistoryOrigin(source.data().getHistoryOrigin());
        return new SaveWriter.Job(files, slot, copy, source.history(), source.map());
    }

    /** A damaged unrelated backup journal is evidence uncertainty, never a reason to reject valid native source bytes. */
    private static void r17UnrelatedJournalFailure(SaveWriter.Job early) throws Exception {
        for (boolean directory : List.of(false, true)) {
            String label = "R17-journal-IO " + (directory ? "nonempty directory" : "malformed JSON");
            GameFiles source = GameFiles.scratch("SAVE1-" + label.replace(' ', '-'));
            check(label + " independent actual A19 seed writes whole", quiet(() -> r17IndependentPair(source, 0, early).write()).whole());
            if (!Files.isRegularFile(source.saveFile(0)) || !Files.isRegularFile(source.historyFile(0))) return;
            List<Path> heads = r17HeadFiles(source);
            for (Path head : heads) Files.move(head, head.resolveSibling(head.getFileName() + ".kept"));
            Path journal = source.saveFile(10).resolveSibling(source.saveFile(10).getFileName() + ".backup-pending.json");
            if (directory) { Files.createDirectory(journal); Files.writeString(journal.resolve("keep"), "unrelated journal cannot be opened"); }
            else Files.writeString(journal, "{ SAVE1 malformed unrelated backup journal");
            Map<String, String> before = ReplayCheck.hashes(source.getDirectory());
            byte[] cityBytes = Files.readAllBytes(source.saveFile(0));
            byte[] historyBytes = Files.readAllBytes(source.historyFile(0)), mapBytes = Files.readAllBytes(source.mapFile(0));
            String timeline = object(cityBytes).get("timelineId").getAsString();
            check(label + " fixture has valid A19, no active head and an actual unreadable unrelated slot10 journal",
                    !heads.isEmpty() && r17HeadFiles(source).isEmpty() && savedPairTokenMatches(source, 0)
                            && Files.notExists(source.saveFile(10)) && (directory ? Files.isRegularFile(journal.resolve("keep"))
                                    : Files.readString(journal).equals("{ SAVE1 malformed unrelated backup journal")));
            Game loaded = new Game(source);
            quiet(() -> { loaded.loadGameSave(0); return null; });
            Notice.SaveContext sourceContext = Notice.SaveContext.of(source.saveFile(0), early.data().getCityId());
            var loadedFigures = new ArrayList<String>();
            if (loaded.getLoadFailure() == null) SaveFileCheck.leavesOff("", withoutGraphAvailability(object(cityBytes), sourceContext),
                    withoutGraphAvailability(new com.google.gson.Gson().toJsonTree(loaded.prepareSaveForChecks(0, object(cityBytes).get("slotName").getAsString()).data()), sourceContext), loadedFigures);
            boolean graphNotice = loaded.getInbox().all().stream().anyMatch(n -> !n.isResolved()
                    && n.getKey().equals("saved-backup-unavailable") && sourceContext.equals(n.saveContext())
                    && String.join(" ", n.getBody()).contains("could not be read")
                    && String.join(" ", n.getBody()).contains("unchanged"));
            check(label + " optional journal scan has a distinct factual backup notice for only this loaded pair", graphNotice);
            boolean valid = loaded.getLoadFailure() == null && loaded.getMonth() == 19
                    && loadedFigures.isEmpty() && historyDigest(early.history()).equals(historyDigest(loaded.getHistorySave()));
            check(label + " Resume0 loads its exact full city and own graph pair despite the unrelated journal", valid);
            boolean whole = false, own = false;
            if (loaded.getLoadFailure() == null) {
                loaded.resumeGame();
                GameFiles destination = GameFiles.scratch("SAVE1-journal-IO-fresh-destination");
                SaveWriter.Job nativeSource = loaded.prepareSaveForChecks(0, label + " conservative Save As");
                GameFiles.Result result = quiet(() -> new SaveWriter.Job(destination, 0, nativeSource.data(), nativeSource.history(), nativeSource.map()).write());
                whole = result.whole();
                if (whole) {
                    Game reopened = new Game(destination);
                    quiet(() -> { reopened.loadGameSave(0); return null; });
                    var reopenedFigures = new ArrayList<String>();
                    if (reopened.getLoadFailure() == null) SaveFileCheck.leavesOff("", withoutGraphAvailability(new com.google.gson.Gson().toJsonTree(nativeSource.data()), sourceContext),
                            withoutGraphAvailability(new com.google.gson.Gson().toJsonTree(reopened.prepareSaveForChecks(0, nativeSource.data().getSlotName()).data()), sourceContext), reopenedFigures);
                    own = reopened.getLoadFailure() == null && figures(loaded).equals(figures(reopened))
                            && reopenedFigures.isEmpty()
                            && historyDigest(early.history()).equals(historyDigest(reopened.getHistorySave()))
                            && reopened.getInbox().all().stream().anyMatch(n -> !n.isResolved()
                                    && n.getKey().equals("saved-backup-unavailable") && sourceContext.equals(n.saveContext()))
                            && savedPairTokenMatches(destination, 0) && !hasFutureHistory(reopened)
                            && !timeline.equals(object(Files.readAllBytes(destination.saveFile(0))).get("timelineId").getAsString());
                }
            }
            check(label + " fresh writable Save As completes a whole native pair", whole);
            check(label + " uncertainty creates a safe new timeline retaining every A19 figure and history row", own);
            check(label + " load and fresh Save As preserve every source byte and the exact journal obstruction",
                    before.equals(ReplayCheck.hashes(source.getDirectory())));
            Map<String, String> beforeAffected = ReplayCheck.hashes(source.getDirectory());
            GameFiles.Result affected = quiet(() -> r17IndependentPair(source, 10, early).write());
            Map<String, String> afterAffected = ReplayCheck.hashes(source.getDirectory());
            boolean oldBytesKept = beforeAffected.entrySet().stream().allMatch(entry -> entry.getValue().equals(afterAffected.get(entry.getKey())));
            check(label + " writing the affected slot publishes its exact current pair with a notice and freezes every old journal, bundle and backup byte",
                    affected.whole() && savedPairTokenMatches(source, 10)
                            && historyDigest(early.history()).equals(historyDigest(new com.google.gson.Gson().fromJson(
                                    Files.readString(source.historyFile(10)), HistorySave.class)))
                            && affected.optionalIssues.stream().anyMatch(issue -> issue.purpose().contains("backup")) && oldBytesKept
                            && Arrays.equals(cityBytes, Files.readAllBytes(source.saveFile(0)))
                            && Arrays.equals(historyBytes, Files.readAllBytes(source.historyFile(0)))
                            && Arrays.equals(mapBytes, Files.readAllBytes(source.mapFile(0)))
                            && (directory ? Files.readString(journal.resolve("keep")).equals("unrelated journal cannot be opened")
                                    : Files.readString(journal).equals("{ SAVE1 malformed unrelated backup journal")));
        }
    }

    /** Only the separately asserted backup availability notice for this exact source can change. */
    private static JsonObject withoutGraphAvailability(com.google.gson.JsonElement city, Notice.SaveContext context) {
        JsonObject model = city.getAsJsonObject().deepCopy();
        if (model.has("notices") && model.get("notices").isJsonArray()) {
            var kept = new com.google.gson.JsonArray();
            var subject = new com.google.gson.Gson().toJsonTree(context);
            var key = new com.google.gson.JsonPrimitive("saved-backup-unavailable");
            for (var entry : model.getAsJsonArray("notices")) {
                boolean matching = entry.isJsonObject() && key.equals(entry.getAsJsonObject().get("key"))
                        && subject.equals(entry.getAsJsonObject().get("saveContext"));
                if (!matching) kept.add(entry);
            }
            model.add("notices", kept);
        }
        return model;
    }

    /** A source registry is optional evidence, even when its exact existing file cannot be read by the OS. */
    private static void r17UnreadableSourceHead(SaveWriter.Job early) throws Exception {
        GameFiles source = GameFiles.scratch("SAVE1-R17-source-head-OS-failure");
        check("R17-head-IO independent actual A19 seed writes whole", quiet(() -> r17IndependentPair(source, 0, early).write()).whole());
        if (!Files.isRegularFile(source.saveFile(0)) || !Files.isRegularFile(source.historyFile(0))) return;
        List<Path> heads = r17HeadFiles(source);
        check("R17-head-IO fixture discovers the single actual registry JSON created by its native A19 write", heads.size() == 1);
        if (heads.size() != 1) return;
        Path head = heads.get(0), kept = head.resolveSibling(head.getFileName() + ".kept");
        byte[] exactHead = Files.readAllBytes(head);
        byte[] exactCity = Files.readAllBytes(source.saveFile(0));
        String originalTimeline = object(exactCity).get("timelineId").getAsString();
        Files.move(head, kept);
        Files.createDirectory(head);
        Files.writeString(head.resolve("keep"), "the real source registry cannot be opened as a file");
        Map<String, String> before = ReplayCheck.hashes(source.getDirectory());
        Game loaded = new Game(source);
        quiet(() -> { loaded.loadGameSave(0); loaded.resumeGame(); return null; });
        check("R17-head-IO a valid A19 city and every own observation load despite the registry's actual OS read failure",
                loaded.getLoadFailure() == null && loaded.getMonth() == 19
                        && historyDigest(early.history()).equals(historyDigest(loaded.getHistorySave()))
                        && Files.isDirectory(head) && Arrays.equals(exactHead, Files.readAllBytes(kept)));
        GameFiles destination = GameFiles.scratch("SAVE1-R17-source-head-fresh-SaveAs");
        SaveWriter.Job nativeSource = loaded.prepareSaveForChecks(10, "R17 Save As with an unreadable source head");
        SaveWriter.Job saveAs = new SaveWriter.Job(destination, 10, nativeSource.data(), nativeSource.history(), nativeSource.map());
        GameFiles.Result result = quiet(saveAs::write);
        check("R17-head-IO unreadable source-head evidence permits a whole native Save As into a fresh writable destination", result.whole());
        boolean ownFork = false;
        if (result.whole()) {
            Game reopened = new Game(destination);
            quiet(() -> { reopened.loadGameSave(10); reopened.resumeGame(); return null; });
            DataSave written = new com.google.gson.Gson().fromJson(Files.readString(destination.saveFile(10)), DataSave.class);
            ownFork = reopened.getLoadFailure() == null && figures(loaded).equals(figures(reopened))
                    && historyDigest(early.history()).equals(historyDigest(reopened.getHistorySave()))
                    && savedPairTokenMatches(destination, 10) && !hasFutureHistory(reopened)
                    && !originalTimeline.equals(written.getTimelineId());
        }
        check("R17-head-IO fresh Save As reopens a safe new timeline with the exact own A19 city and complete graph pair", ownFork);
        check("R17-head-IO source city, graphs, map, kept registry and nonempty obstruction remain byte for byte unchanged",
                before.equals(ReplayCheck.hashes(source.getDirectory()))
                        && Arrays.equals(exactCity, Files.readAllBytes(source.saveFile(0)))
                        && Arrays.equals(exactHead, Files.readAllBytes(kept)) && Files.isDirectory(head));
    }

    /** Save storage needs the writable save folder, even if an obsolete root-level lock path is unusable. */
    private static void r17RootLockObstruction(SaveWriter.Job early) throws Exception {
        GameFiles files = GameFiles.scratch("SAVE1-R17-root-lock-OS-failure");
        check("R17-root-lock independent actual A19 seed writes whole", quiet(() -> r17IndependentPair(files, 0, early).write()).whole());
        if (!Files.isRegularFile(files.saveFile(0)) || !Files.isRegularFile(files.historyFile(0))) return;
        byte[] city = Files.readAllBytes(files.saveFile(0)), history = Files.readAllBytes(files.historyFile(0)), map = Files.readAllBytes(files.mapFile(0));
        Path oldLock = files.getDirectory().resolve(".timeline-write.lock"), kept = oldLock.resolveSibling(oldLock.getFileName() + ".kept");
        byte[] oldLockBytes = Files.isRegularFile(oldLock) ? Files.readAllBytes(oldLock) : null;
        if (oldLockBytes != null) Files.move(oldLock, kept);
        Files.createDirectory(oldLock);
        Files.writeString(oldLock.resolve("keep"), "the obsolete root lock target cannot be opened as a file");
        Path probe = files.savesDirectory().resolve("R17-writable-save-folder");
        Files.writeString(probe, "writable");
        boolean writable = Files.readString(probe).equals("writable");
        Files.delete(probe);
        Game loaded = new Game(files);
        quiet(() -> { loaded.loadGameSave(0); loaded.resumeGame(); return null; });
        check("R17-root-lock fixture has a writable saves folder and valid A19 while the old root lock is a nonempty directory",
                writable && loaded.getLoadFailure() == null && loaded.getMonth() == 19
                        && Files.isDirectory(oldLock) && Files.isRegularFile(oldLock.resolve("keep")));
        GameFiles.Result result = quiet(() -> loaded.saveGame(10, "R17 native Save As with blocked obsolete root lock"));
        check("R17-root-lock real same-folder Save As completes a whole native pair despite the obsolete root lock obstruction", result.whole());
        boolean own = false;
        if (result.whole()) {
            Game reopened = new Game(files);
            quiet(() -> { reopened.loadGameSave(10); reopened.resumeGame(); return null; });
            own = reopened.getLoadFailure() == null && figures(loaded).equals(figures(reopened))
                    && historyDigest(early.history()).equals(historyDigest(reopened.getHistorySave()))
                    && savedPairTokenMatches(files, 10) && !hasFutureHistory(reopened);
        }
        check("R17-root-lock that native Save As reopens every exact A19 city figure and own graph observation", own);
        check("R17-root-lock autosave0 and the old root lock obstruction remain exact after the actual Save As",
                Arrays.equals(city, Files.readAllBytes(files.saveFile(0)))
                        && Arrays.equals(history, Files.readAllBytes(files.historyFile(0)))
                        && Arrays.equals(map, Files.readAllBytes(files.mapFile(0)))
                        && Files.readString(oldLock.resolve("keep")).equals("the obsolete root lock target cannot be opened as a file")
                        && (oldLockBytes == null ? Files.notExists(kept) : Arrays.equals(oldLockBytes, Files.readAllBytes(kept))));
    }

    /** Reuse the live A20: a second same-month publication has new physical bytes and a genuinely pending head. */
    private static void r17AfterCitySwap(Game a, GameFiles files) throws Exception {
        byte[] prior = Files.readAllBytes(files.saveFile(0));
        SaveWriter.Job next = a.prepareSaveForChecks(0, "R17 physical A20 swap before head commit");
        r15Cut(next, "afterCitySwap");
        byte[] swapped = Files.readAllBytes(files.saveFile(0));
        String swappedHash = hash(swapped);
        DataSave city = new com.google.gson.Gson().fromJson(new String(swapped, StandardCharsets.UTF_8), DataSave.class);
        boolean pending = false;
        for (Path head : r17HeadFiles(files)) {
            JsonObject raw = object(Files.readAllBytes(head));
            pending |= raw.has("pending") && !raw.get("pending").isJsonNull();
        }
        check("R17-PUB afterCitySwap Error cuts after actual new A20 city bytes land and before their pending head commits",
                city.getMonth() == 20 && !hash(prior).equals(swappedHash) && pending
                        && !object(prior).get("savePairToken").getAsString().equals(city.getSavePairToken()));
        Map<String, String> before = ReplayCheck.hashes(files.getDirectory());
        SavedTimeline.Context context = SavedTimeline.context(city);
        SavedTimeline.Loaded physical = new SavedTimeline.Loaded(context, swappedHash);
        SavedGenerations.Generation recovered = new SavedGenerations(files.getDirectory(), true).current(context, physical, null);
        check("R17-PUB read-only pending recovery accepts the exact latest physical A20 generation", recovered != null && recovered.accepts(physical));
        check("R17-PUB read-only recovery leaves the durable pending head and every physical source byte unchanged",
                before.equals(ReplayCheck.hashes(files.getDirectory())));
        Game reopened = new Game(files);
        quiet(() -> { reopened.loadGameSave(0); reopened.resumeGame(); return null; });
        check("R17-PUB reopen recovers every actual A20 figure and full own history including month 20 from the pending publication",
                reopened.getLoadFailure() == null && figures(a).equals(figures(reopened))
                        && historyDigest(a.getHistorySave()).equals(historyDigest(reopened.getHistorySave()))
                        && reopened.getHistorySave().getMonth().contains(20)
                        && before.equals(ReplayCheck.hashes(files.getDirectory())));
        r17PendingRestore(files);
    }

    /** The first A20 publication has one exclusive full history; restore its real backup members in a managed clone. */
    private static void r17PendingRestore(GameFiles pubSource) throws Exception {
        Map<String, String> pubBefore = ReplayCheck.hashes(pubSource.getDirectory());
        List<Path> actual19 = List.of(backupOf(pubSource.saveFile(0)), backupOf(pubSource.historyFile(0)), backupOf(pubSource.mapFile(0)));
        boolean real19 = actual19.stream().allMatch(Files::isRegularFile)
                && object(Files.readAllBytes(actual19.get(0))).get("month").getAsInt() == 19;
        check("R17-pending-restore independent first-publication fixture starts from all three actual native A19 backup members", real19);
        if (!real19) return;
        List<byte[]> seed19 = new ArrayList<>();
        for (Path member : actual19) seed19.add(Files.readAllBytes(member));
        GameFiles source = GameFiles.scratch("SAVE1-R17-first-A20-publication");
        Files.createDirectories(source.savesDirectory());
        Files.write(source.saveFile(0), seed19.get(0)); Files.write(source.historyFile(0), seed19.get(1));
        Files.write(source.mapFile(0), seed19.get(2));
        var gson = new com.google.gson.Gson();
        SaveWriter.Job local19 = new SaveWriter.Job(source, 0,
                gson.fromJson(new String(seed19.get(0), StandardCharsets.UTF_8), DataSave.class),
                gson.fromJson(new String(seed19.get(1), StandardCharsets.UTF_8), HistorySave.class), seed19.get(2));
        check("R17-pending-restore publishes A19 whole in this physical folder before the sole interrupted A20 close",
                quiet(local19::write).whole());
        seed19 = new ArrayList<>(List.of(Files.readAllBytes(source.saveFile(0)), Files.readAllBytes(source.historyFile(0)),
                Files.readAllBytes(source.mapFile(0))));
        R17AuditedGame first = new R17AuditedGame(source);
        quiet(() -> { first.loadGameSave(0); first.resumeGame(); return null; });
        boolean loaded19 = first.getLoadFailure() == null && first.getMonth() == 19 && savedPairTokenMatches(source, 0)
                && historyDigest(new com.google.gson.Gson().fromJson(new String(seed19.get(1), StandardCharsets.UTF_8), HistorySave.class))
                        .equals(historyDigest(first.getHistorySave()));
        check("R17-pending-restore independent A19 Resume loads its complete real native pair before its sole new month", loaded19);
        if (!loaded19) return;
        first.useSaveClockForChecks(() -> 0L);
        boolean audited20 = r16Months(first, 20);
        boolean noEarlier20 = exactFile(source.saveFile(0), seed19.get(0))
                && exactFile(source.historyFile(0), seed19.get(1)) && exactFile(source.mapFile(0), seed19.get(2));
        HistorySave expected20 = first.getHistorySave().snapshot();
        SaveWriter.Job first20 = first.prepareSaveForChecks(0, "R17 first-ever A20 swap before head commit");
        r15Cut(first20, "afterCitySwap");
        DataSave city20 = new com.google.gson.Gson().fromJson(Files.readString(source.saveFile(0)), DataSave.class);
        check("R17-pending-restore first-ever A20 publication cuts after exactly one real audited close before any earlier A20 write",
                audited20 && first.everyClose && first.auditedCloses == 1 && noEarlier20 && city20.getMonth() == 20
                        && !Arrays.equals(seed19.get(0), Files.readAllBytes(source.saveFile(0)))
                        && exactFile(source.historyFile(0), seed19.get(1)) && exactFile(source.mapFile(0), seed19.get(2)));
        Map<String, String> sourceBefore = ReplayCheck.hashes(source.getDirectory());
        SavedGenerations.AcceptedHistory pending = new SavedGenerations(source.getDirectory(), true)
                .acceptedPendingHistory(source.saveFile(0), SavedTimeline.context(city20), fileHash(source.saveFile(0)));
        boolean premise = pending != null && Files.isRegularFile(pending.path())
                && Files.isRegularFile(backupOf(source.saveFile(0))) && Files.isRegularFile(backupOf(source.mapFile(0)))
                && Files.isRegularFile(source.historyFile(0)) && Files.isRegularFile(source.mapFile(0))
                && object(Files.readAllBytes(backupOf(source.saveFile(0)))).get("month").getAsInt() == 19
                && lastHistoryMonth(object(Files.readAllBytes(source.historyFile(0)))) == 19;
        byte[] full20 = premise ? Files.readAllBytes(pending.path()) : null;
        HistorySave actual20 = full20 == null ? null : new com.google.gson.Gson().fromJson(new String(full20, StandardCharsets.UTF_8), HistorySave.class);
        premise &= actual20 != null && actual20.endsAt(20) && actual20.writeProblem(20) == null
                && city20.getSavePairToken().equals(actual20.getSavePairToken())
                && java.util.Objects.equals(city20.getCityId(), actual20.getCityId())
                && java.util.Objects.equals(city20.getTimelineId(), actual20.getTimelineId())
                && city20.getTimelineAncestors().equals(actual20.getTimelineAncestors())
                && historyDigest(expected20).equals(historyDigest(actual20));
        check("R17-pending-restore fixture owns the actual private complete A20 paired proof and real A19 city/map backups", premise);
        if (!premise) return;
        List<Path> privateHistories = new ArrayList<>();
        int fullHistories20 = 0;
        boolean onlyOwnNativeGraphs = true;
        try (var paths = Files.walk(source.getDirectory())) {
            for (Path path : paths.filter(Files::isRegularFile).toList()) {
                String name = path.getFileName().toString();
                boolean privateHistory = path.getParent().getFileName().toString().equals(".pending-histories")
                        && name.startsWith(source.saveFile(0).getFileName() + ".history-") && name.endsWith(".tmp");
                if (privateHistory) privateHistories.add(path);
                if (!privateHistory && !name.contains("-history.json") && !name.equals(Recording.HISTORY_FILE)) continue;
                try {
                    SavedHistory.Metadata graphs = SavedHistory.read(path, true);
                    onlyOwnNativeGraphs &= graphs.axis && graphs.ordered && graphs.lastMonth != null && graphs.lastMonth <= 20
                            && java.util.Objects.equals(city20.getCityId(), graphs.cityId);
                    if (Integer.valueOf(20).equals(graphs.lastMonth)) fullHistories20++;
                } catch (IOException | RuntimeException damaged) {
                    SaveConversions.rethrowResourceFailure(damaged); onlyOwnNativeGraphs = false;
                }
            }
        }
        boolean noRecording = true;
        if (Files.exists(source.recordingsDirectory())) try (var paths = Files.walk(source.recordingsDirectory())) {
            noRecording = paths.noneMatch(Files::isRegularFile);
        }
        boolean exclusive20 = onlyOwnNativeGraphs && privateHistories.size() == 1 && privateHistories.get(0).equals(pending.path())
                && fullHistories20 == 1 && noRecording;
        for (int i = 0; i < actual19.size(); i++) {
            Path member = List.of(source.saveFile(0), source.historyFile(0), source.mapFile(0)).get(i);
            exclusive20 &= exactFile(backupOf(member), seed19.get(i));
        }
        check("R17-pending-restore first-only interruption has canonical and backup H19, one exclusive private H20, and no other H20 origin/archive/recording",
                exclusive20 && exactFile(source.historyFile(0), seed19.get(1)));
        if (!exclusive20) return;
        GameFiles files = GameFiles.scratch("SAVE1-R17-managed-pending-restore");
        try (var paths = Files.walk(source.savesDirectory())) {
            for (Path member : paths.toList()) {
                Path copy = files.savesDirectory().resolve(source.savesDirectory().relativize(member));
                if (Files.isDirectory(member)) Files.createDirectories(copy); else Files.copy(member, copy);
            }
        }
        Map<Path, String> oldHeads = new java.util.LinkedHashMap<>();
        for (Path head : r17HeadFiles(files)) oldHeads.put(head, fileHash(head));
        Files.copy(backupOf(files.saveFile(0)), files.saveFile(0), java.nio.file.StandardCopyOption.REPLACE_EXISTING);
        Files.copy(backupOf(files.mapFile(0)), files.mapFile(0), java.nio.file.StandardCopyOption.REPLACE_EXISTING);
        byte[] city19 = Files.readAllBytes(files.saveFile(0));
        DataSave restored19 = new com.google.gson.Gson().fromJson(new String(city19, StandardCharsets.UTF_8), DataSave.class);
        HistorySave own19 = new com.google.gson.Gson().fromJson(Files.readString(files.historyFile(0)), HistorySave.class);
        Map<String, String> beforeLoad = ReplayCheck.hashes(files.getDirectory());
        Game loaded = new Game(files);
        quiet(() -> { loaded.loadGameSave(0); loaded.resumeGame(); return null; });
        List<String> allFigures = new ArrayList<>();
        if (loaded.getLoadFailure() == null) SaveFileCheck.leavesOff("", object(city19), new com.google.gson.Gson().toJsonTree(
                loaded.prepareSaveForChecks(0, restored19.getSlotName()).data()), allFigures);
        check("R17-pending-restore loads the exact whole A19 city and own prefix without importing its retained A20 future",
                loaded.getLoadFailure() == null && loaded.getMonth() == 19 && allFigures.isEmpty()
                        && savedPairTokenMatches(files, 0) && !hasFutureHistory(loaded)
                        && historyDigest(own19).equals(historyDigest(loaded.getHistorySave())));
        List<Integer> offered20 = new ArrayList<>();
        List<String> labels = new ArrayList<>();
        String graphs20 = historyDigest(actual20);
        for (int i = 0; i < loaded.earlierHistoryCount(); i++) {
            HistorySave opened = loaded.loadEarlierHistory(i);
            if (opened != null && graphs20.equals(historyDigest(opened))) {
                offered20.add(i); labels.add(loaded.earlierHistoryLabel(i));
            }
        }
        boolean labelled20 = !offered20.isEmpty() && labels.stream().allMatch(label ->
                label.contains("months " + actual20.getMonth().get(0)) && label.endsWith("20"));
        check("R17-pending-restore advertises the exact full private A20 as a labelled independent graph generation", labelled20);
        check("R17-pending-restore read-only discovery preserves every managed byte and the uncertain old heads",
                beforeLoad.equals(ReplayCheck.hashes(files.getDirectory())) && r17ExactHeads(oldHeads));
        if (loaded.getLoadFailure() == null) quiet(() -> { loaded.saveForQuit(); return null; });
        boolean whole = loaded.getLastSaveResult() != null && loaded.getLastSaveResult().whole();
        DataSave written = whole ? new com.google.gson.Gson().fromJson(Files.readString(files.saveFile(0)), DataSave.class) : null;
        check("R17-pending-restore real same-month Quit forks at exactly A19 before publishing its complete pair",
                whole && written != null && written.getMonth() == 19 && savedPairTokenMatches(files, 0)
                        && r16ForkedAt(restored19.getTimelineId(), 19, written));
        boolean archive20 = false;
        try (var paths = Files.walk(files.savesDirectory())) {
            for (Path path : paths.filter(Files::isRegularFile).toList())
                if (path.getFileName().toString().endsWith(".original") && path.getFileName().toString().contains(hash(full20))
                        && Arrays.equals(full20, Files.readAllBytes(path))) archive20 = true;
        }
        check("R17-pending-restore Quit preserves the exact interrupted A20 proof as a permanent immutable content-named archive", archive20);
        boolean pinned20 = labelled20;
        for (int i = 0; i < offered20.size(); i++) {
            int index = offered20.get(i);
            HistorySave opened = index < loaded.earlierHistoryCount() ? loaded.loadEarlierHistory(index) : null;
            pinned20 &= opened != null && labels.get(i).equals(loaded.earlierHistoryLabel(index)) && graphs20.equals(historyDigest(opened));
        }
        check("R17-pending-restore every previously offered A20 selector still opens its exact full figures after Quit", pinned20);
        Game reopened = new Game(files);
        quiet(() -> { reopened.loadGameSave(0); reopened.resumeGame(); return null; });
        List<String> reopenedFigures = new ArrayList<>();
        if (reopened.getLoadFailure() == null) SaveFileCheck.leavesOff("", object(city19), new com.google.gson.Gson().toJsonTree(
                reopened.prepareSaveForChecks(0, restored19.getSlotName()).data()), reopenedFigures);
        check("R17-pending-restore restart loads every exact A19 city figure and its complete own prefix on the new timeline",
                whole && reopened.getLoadFailure() == null && reopened.getMonth() == 19 && reopenedFigures.isEmpty()
                        && historyDigest(own19).equals(historyDigest(reopened.getHistorySave())) && !hasFutureHistory(reopened)
                        && written != null && r16ForkedAt(restored19.getTimelineId(), 19, written) && java.util.Objects.equals(written.getTimelineId(),
                                reopened.prepareSaveForChecks(0, restored19.getSlotName()).data().getTimelineId()));
        boolean rediscovered20 = false;
        for (int i = 0; i < reopened.earlierHistoryCount(); i++) {
            HistorySave opened = reopened.loadEarlierHistory(i);
            rediscovered20 |= opened != null && graphs20.equals(historyDigest(opened)) && reopened.earlierHistoryLabel(i).endsWith("20");
        }
        check("R17-pending-restore a fresh post-Quit selector independently rediscovers every exact A20 graph after ledger cleanup", rediscovered20);
        boolean committedWitness = whole && written != null && new SavedGenerations(files.getDirectory(), true).committed(
                new SavedTimeline.Loaded(SavedTimeline.context(written), fileHash(files.saveFile(0))));
        check("R17-pending-restore Quit conserves every old uncertain head byte in an immutable hash archive and commits an exact new city witness; both source namespaces remain byte-exact",
                r17ConservedHeads(oldHeads) && committedWitness && sourceBefore.equals(ReplayCheck.hashes(source.getDirectory()))
                        && pubBefore.equals(ReplayCheck.hashes(pubSource.getDirectory())));
        r19PendingMetadataCopyFailure(source, local19, true);
        r19PendingMetadataCopyFailure(source, local19, false);
    }

    private static boolean r17ExactHeads(Map<Path, String> expected) throws IOException {
        if (expected.isEmpty()) return false;
        for (var head : expected.entrySet()) if (!Files.isRegularFile(head.getKey()) || !head.getValue().equals(GameFiles.fileHash(head.getKey()))) return false;
        return true;
    }

    private static boolean r17ConservedHeads(Map<Path, String> expected) throws IOException {
        if (expected.isEmpty()) return false;
        for (var head : expected.entrySet()) {
            Path kept = head.getKey().resolveSibling(head.getKey().getFileName() + ".pending." + head.getValue() + ".original");
            if (!Files.isRegularFile(kept) || !head.getValue().equals(GameFiles.fileHash(kept))) return false;
        }
        return true;
    }

    /** An actual directory obstruction refuses the optional metadata copy, not the independent native pair. */
    private static void r19PendingMetadataCopyFailure(GameFiles source, SaveWriter.Job early, boolean restored) throws Exception {
        String label = restored ? "restored-before" : "resolved-after";
        GameFiles files = GameFiles.scratch("SAVE1-R19-pending-metadata-" + label);
        Map<String, String> sourceBefore = ReplayCheck.hashes(source.getDirectory());
        try (var paths = Files.walk(source.savesDirectory())) {
            for (Path member : paths.toList()) {
                Path copy = files.savesDirectory().resolve(source.savesDirectory().relativize(member));
                if (Files.isDirectory(member)) Files.createDirectories(copy); else Files.copy(member, copy);
            }
        }
        Map<Path, String> heads = new java.util.LinkedHashMap<>();
        List<Path> blockers = new ArrayList<>();
        boolean pending = true;
        for (Path head : r17HeadFiles(files)) {
            heads.put(head, fileHash(head));
            pending &= object(Files.readAllBytes(head)).has("pending");
            Path kept = head.resolveSibling(head.getFileName() + ".pending." + fileHash(head) + ".original");
            Files.createDirectory(kept);
            Path marker = kept.resolve("keep"); Files.writeString(marker, "the old pending metadata cannot be copied here"); blockers.add(marker);
        }
        if (restored) {
            Files.copy(backupOf(files.saveFile(0)), files.saveFile(0), java.nio.file.StandardCopyOption.REPLACE_EXISTING);
            Files.copy(backupOf(files.mapFile(0)), files.mapFile(0), java.nio.file.StandardCopyOption.REPLACE_EXISTING);
        }
        boolean exactSelection = true;
        for (Path head : heads.keySet()) {
            JsonObject publication = object(Files.readAllBytes(head)).getAsJsonObject("pending");
            Path target = files.getDirectory().resolve(publication.get("target").getAsString());
            exactSelection &= fileHash(target).equals(publication.get(restored ? "oldHash" : "newHash").getAsString());
        }
        check("R19 " + label + " pending metadata fixture has its exact physical city hash and a nonempty archive obstruction",
                !heads.isEmpty() && pending && !blockers.isEmpty() && exactSelection);
        GameFiles.Result result = quiet(() -> r17IndependentPair(files, 0, early).write());
        boolean markersKept = true;
        for (Path marker : blockers) markersKept &= Files.readString(marker).equals("the old pending metadata cannot be copied here");
        DataSave written = new com.google.gson.Gson().fromJson(Files.readString(files.saveFile(0)), DataSave.class);
        boolean committed = new SavedGenerations(files.getDirectory(), true).committed(
                new SavedTimeline.Loaded(SavedTimeline.context(written), fileHash(files.saveFile(0))));
        boolean unavailable = result.optionalIssues.stream().anyMatch(issue -> issue.purpose().equals("saved timeline head"));
        check("R19 " + label + " pending metadata preserves its obstruction and publishes the exact current pair with the required conservation decision",
                result.whole() && savedPairTokenMatches(files, 0) && markersKept
                        && (restored ? r17ExactHeads(heads) && unavailable : !r17ExactHeads(heads) && committed && !unavailable)
                        && historyDigest(early.history()).equals(historyDigest(new com.google.gson.Gson().fromJson(Files.readString(files.historyFile(0)), HistorySave.class)))
                        && sourceBefore.equals(ReplayCheck.hashes(source.getDirectory())));
    }

    private static void r16InterruptedSameMonth(SaveWriter.Job early) throws Exception {
        GameFiles files = GameFiles.scratch("SAVE1-R16-interrupted-same-month");
        r15Write(files, 10, early); r15Write(files, 0, early);
        Game a = new Game(files), b = new Game(files);
        quiet(() -> { a.loadGameSave(10); b.loadGameSave(10); a.resumeGame(); b.resumeGame(); return null; });
        int month = early.data().getMonth() + 1;
        boolean auditedA = r16Months(a, month);
        SaveWriter.Job first = a.prepareSaveForChecks(0, "R16 A city-only interruption");
        r15Cut(first, "afterCity");
        r17AfterCitySwap(a, files);
        byte[] cityA = Files.readAllBytes(files.saveFile(0));
        GameFiles restored = GameFiles.scratch("SAVE1-R16-reopen-kept-A");
        Files.createDirectories(restored.savesDirectory());
        Files.copy(files.saveFile(0), restored.saveFile(10));
        Files.copy(files.mapFile(0), restored.mapFile(10));
        check("R16-1a A's actual city replacement leaves no graph past its saved predecessor", auditedA
                && object(cityA).get("month").getAsInt() == month
                && Arrays.equals(cityA, Files.readAllBytes(restored.saveFile(10)))
                && lastHistoryMonth(object(Files.readAllBytes(files.historyFile(0)))) == early.data().getMonth()
                && lastHistoryMonth(object(Files.readAllBytes(files.historyFile(10)))) == early.data().getMonth());
        r16Diverge(b);
        boolean auditedB = r16Months(b, month);
        String bHistory = historyDigest(b.getHistorySave());
        check("R16-1a both native month ends are audited and their complete observations actually diverge", auditedB
                && !historyDigest(a.getHistorySave()).equals(bHistory));
        quiet(() -> { b.saveForQuit(); return null; });
        boolean completed = b.getLastSaveResult() != null && b.getLastSaveResult().whole();
        check("R16-1a B Quit completes while the independently kept A city remains exact",
                completed && Arrays.equals(cityA, Files.readAllBytes(restored.saveFile(10))));
        if (completed && Files.isRegularFile(files.historyFile(0))) {
            Files.copy(files.historyFile(0), restored.historyFile(10));
            Game reopened = new Game(restored);
            quiet(() -> { reopened.loadGameSave(10); return null; });
            check("R16-1a reopening retained A never accepts B's different same-month graph observations",
                    reopened.getLoadFailure() == null && reopened.getMonth() == month
                            && Double.compare(reopened.getCash(), a.getCash()) == 0
                            && !bHistory.equals(historyDigest(reopened.getHistorySave())));
        }
    }

    private static void r16ConcurrentWindows(SaveWriter.Job early) throws Exception {
        GameFiles files = GameFiles.scratch("SAVE1-R16-two-native-windows");
        r15Write(files, 10, early); r15Write(files, 0, early);
        Game a = new Game(files), b = new Game(files);
        quiet(() -> { a.loadGameSave(10); b.loadGameSave(10); a.resumeGame(); b.resumeGame(); return null; });
        check("R16-1b both windows load the actual earlier native city before either advances",
                a.getLoadFailure() == null && b.getLoadFailure() == null
                        && a.getMonth() == early.data().getMonth() && b.getMonth() == early.data().getMonth());
        boolean conserved = r16Months(a, early.data().getMonth() + 5);
        quiet(() -> { a.saveForQuit(); return null; });
        byte[] cityA = Files.readAllBytes(files.saveFile(0));
        byte[] historyA = Files.readAllBytes(files.historyFile(0));
        DataSave savedA = new com.google.gson.Gson().fromJson(new String(cityA, StandardCharsets.UTF_8), DataSave.class);
        r16Diverge(b);
        conserved &= r16Months(b, early.data().getMonth() + 3);
        HistorySave ownB = b.getHistorySave().snapshot();
        JsonObject figuresB = figures(b);
        quiet(() -> { b.saveForQuit(); return null; });
        GameFiles.Result result = b.getLastSaveResult();
        boolean refusedBeforeCity = result != null && !result.ok
                && Arrays.equals(cityA, Files.readAllBytes(files.saveFile(0)))
                && Arrays.equals(historyA, Files.readAllBytes(files.historyFile(0)));
        boolean wholeFork = false;
        if (result != null && result.whole()) {
            Game reopened = new Game(files);
            quiet(() -> { reopened.loadGameSave(0); return null; });
            DataSave savedB = reopened.prepareSaveForChecks(0, "R16 reopened stale window").data();
            wholeFork = reopened.getLoadFailure() == null && figuresB.equals(figures(reopened))
                    && historyDigest(ownB).equals(historyDigest(reopened.getHistorySave()))
                    && !savedA.getTimelineId().equals(savedB.getTimelineId())
                    && r16ForkedAt(early.data().getTimelineId(), early.data().getMonth(), savedB)
                    && r15BytesReachable(files, historyA);
        }
        check("R16-1b stale B Quit forks completely or refuses before replacing A's city, never city-only then shorter-history refusal",
                conserved && a.getMonth() > b.getMonth() && (refusedBeforeCity || wholeFork));
    }

    private static boolean r16ForkedAt(String ancestor, int cutoff, DataSave written) {
        return ancestor != null && written.getTimelineId() != null && !ancestor.equals(written.getTimelineId())
                && Integer.valueOf(cutoff).equals(written.getTimelineAncestors().get(ancestor));
    }

    private static void r16CityOnlyRestore(String kind, GameFiles source, int sourceSlot) throws Exception {
        byte[] city = Files.readAllBytes(source.saveFile(sourceSlot));
        byte[] map = Files.readAllBytes(source.mapFile(sourceSlot));
        DataSave original = new com.google.gson.Gson().fromJson(new String(city, StandardCharsets.UTF_8), DataSave.class);
        for (String event : List.of("saveAs", "autosave", "quit")) {
            String label = "R16-2-" + kind + "-" + event;
            GameFiles files = GameFiles.scratch("SAVE1-" + label);
            Files.createDirectories(files.savesDirectory());
            Files.write(files.saveFile(10), city); Files.write(files.mapFile(10), map);
            Game restored = new Game(files);
            quiet(() -> { restored.loadGameSave(10); restored.resumeGame(); return null; });
            JsonObject expected = figures(restored);
            HistorySave own = restored.getHistorySave().snapshot();
            check(label + " loads only the copied native city and map with no history or origin archive",
                    restored.getLoadFailure() == null && restored.getMonth() == original.getMonth()
                            && !Files.exists(files.historyFile(10)) && r15OriginHashes(files).isEmpty());
            int target = 0;
            if (event.equals("saveAs")) quiet(() -> restored.saveGame(target, label));
            else if (event.equals("autosave")) quiet(() -> { restored.autosave(label); restored.awaitSaves(); return null; });
            else quiet(() -> { restored.saveForQuit(); return null; });
            boolean complete = restored.getLastSaveResult() != null && restored.getLastSaveResult().whole();
            check(label + " completes its actual player write despite the missing accepted origin", complete);
            if (complete) {
                Game reopened = new Game(files);
                quiet(() -> { reopened.loadGameSave(target); return null; });
                DataSave written = new com.google.gson.Gson().fromJson(Files.readString(files.saveFile(target)), DataSave.class);
                check(label + " reopens exact city and graph figures on a new timeline with this save's native origin",
                        reopened.getLoadFailure() == null && expected.equals(figures(reopened))
                                && historyDigest(own).equals(historyDigest(reopened.getHistorySave()))
                                && !java.util.Objects.equals(original.getTimelineId(), written.getTimelineId())
                                && r16OwnOrigin(files, written, own));
            }
        }
    }

    private static boolean r16OwnOrigin(GameFiles files, DataSave city, HistorySave expected) throws Exception {
        JsonObject saved = new GsonBuilder().create().toJsonTree(city).getAsJsonObject();
        if (!saved.has("historyOrigin") || !saved.get("historyOrigin").isJsonObject()) return false;
        JsonObject origin = saved.getAsJsonObject("historyOrigin");
        if (!origin.has("snapshotHash") || !origin.has("throughMonth")
                || origin.get("throughMonth").getAsInt() != city.getMonth()) return false;
        for (var archive : r15OriginHashes(files).entrySet())
            if (origin.get("snapshotHash").getAsString().equals(archive.getValue())) {
                HistorySave nativeOrigin = new com.google.gson.Gson().fromJson(Files.readString(Path.of(archive.getKey())), HistorySave.class);
                return java.util.Objects.equals(city.getCityId(), nativeOrigin.getCityId())
                        && java.util.Objects.equals(city.getTimelineId(), nativeOrigin.getTimelineId())
                        && historyDigest(expected).equals(historyDigest(nativeOrigin));
            }
        return false;
    }

    private static void r16SelectedBackupRotation(SaveWriter.Job early) throws Exception {
        GameFiles files = GameFiles.scratch("SAVE1-R17-selected-future-backup");
        r15Write(files, 10, early);
        Game city = new Game(files);
        quiet(() -> { city.loadGameSave(10); city.resumeGame(); return null; });
        city.useSaveClockForChecks(() -> 0L);
        check("R17-5 fixture resumes numbered A19 with no pre-existing autosave city, history or backup",
                city.getLoadFailure() == null && city.getMonth() == 19
                        && Files.notExists(files.saveFile(0)) && Files.notExists(files.historyFile(0))
                        && Files.notExists(backupOf(files.historyFile(0))));
        boolean conserved = r16Months(city, 20);
        quiet(() -> { city.autosave("R17 real A20 into empty autosave"); city.awaitSaves(); return null; });
        byte[] history20 = Files.readAllBytes(files.historyFile(0));
        check("R17-5 real audited A20 creates the first complete autosave without a historical backup",
                conserved && city.getLastSaveResult() != null && city.getLastSaveResult().whole()
                        && savedPairTokenMatches(files, 0) && Files.notExists(backupOf(files.historyFile(0))));
        conserved &= r16Months(city, 21);
        quiet(() -> { city.autosave("R17 real A21"); city.awaitSaves(); return null; });
        byte[] history21 = Files.readAllBytes(files.historyFile(0));
        String digest21 = historyDigest(city.getHistorySave());
        check("R17-5 real audited A21 completes its native pair and rotates exact A20 history to backup",
                conserved && city.getLastSaveResult() != null && city.getLastSaveResult().whole()
                        && savedPairTokenMatches(files, 0) && Files.isRegularFile(backupOf(files.historyFile(0)))
                        && exactFile(backupOf(files.historyFile(0)), history20));
        conserved &= r16Months(city, 22);
        quiet(() -> { city.autosave("R17 real A22"); city.awaitSaves(); return null; });
        byte[] history22 = Files.readAllBytes(files.historyFile(0));
        check("R17-5 real audited A22 completes its native pair and rotates exact A21 history to backup",
                conserved && city.getLastSaveResult() != null && city.getLastSaveResult().whole()
                        && savedPairTokenMatches(files, 0) && Files.isRegularFile(backupOf(files.historyFile(0)))
                        && exactFile(backupOf(files.historyFile(0)), history21));
        r19Case("OS-unreadable optional backup", () -> r19UnreadableBackup(files));
        r18OptionalGraphsWithoutTemp(files, early.history(), history22, history21);
        Game ordinary = new Game(files);
        quiet(() -> { ordinary.loadGameSave(0); ordinary.resumeGame(); return null; });
        boolean ordinaryBackupOffered = false, ordinaryAllOpen = true;
        for (int i = 0; i < ordinary.earlierHistoryCount(); i++) {
            HistorySave offered = ordinary.loadEarlierHistory(i);
            ordinaryAllOpen &= offered != null;
            ordinaryBackupOffered |= offered != null && digest21.equals(historyDigest(offered));
        }
        check("R16-5 ordinary same-timeline A21 rolling backup is not advertised beside its complete A22 continuation",
                ordinary.getLoadFailure() == null && ordinary.getMonth() == 22 && !ordinaryBackupOffered
                        && historyDigest(city.getHistorySave()).equals(historyDigest(ordinary.getHistorySave())));
        check("R16-5 every source actually offered by that latest ordinary continuation opens successfully", ordinaryAllOpen);
        Game selected = new Game(files);
        quiet(() -> { selected.loadGameSave(10); selected.resumeGame(); return null; });
        List<String> labels = new ArrayList<>(), digests = new ArrayList<>();
        for (int i = 0; i < selected.earlierHistoryCount(); i++) {
            labels.add(selected.earlierHistoryLabel(i));
            HistorySave offered = selected.loadEarlierHistory(i);
            digests.add(offered == null ? null : historyDigest(offered));
        }
        int selected21 = digests.indexOf(digest21);
        check("R17-5 B at A19 actually selects the other window's future A21 .bak beside A22",
                conserved && selected.getLoadFailure() == null && selected.getMonth() == 19 && selected21 >= 0
                        && Files.isRegularFile(backupOf(files.historyFile(0)))
                        && exactFile(backupOf(files.historyFile(0)), history21));
        conserved &= r16Months(city, 23);
        quiet(() -> { city.autosave("R17 A23 rotates A21 away"); city.awaitSaves(); return null; });
        check("R17-5 A's independent real month 23 actually rotates the selected A21 backup to A22",
                conserved && city.getLastSaveResult() != null && city.getLastSaveResult().whole()
                        && exactFile(backupOf(files.historyFile(0)), history22)
                        && !exactFile(backupOf(files.historyFile(0)), history21));
        boolean everyOffered = selected.earlierHistoryCount() == labels.size();
        for (int i = 0; i < labels.size(); i++) {
            HistorySave opened = i < selected.earlierHistoryCount() ? selected.loadEarlierHistory(i) : null;
            everyOffered &= opened != null && labels.get(i).equals(selected.earlierHistoryLabel(i))
                    && digests.get(i) != null && digests.get(i).equals(historyDigest(opened));
        }
        HistorySave retained21 = selected21 < 0 ? null : selected.loadEarlierHistory(selected21);
        check("R17-5 every already offered source, including selected future A21, opens its exact figures after another window rotates .bak",
                everyOffered && retained21 != null && digest21.equals(historyDigest(retained21))
                        && historyDigest(early.history()).equals(historyDigest(selected.getHistorySave())));
    }

    /** A real OS failure to allocate optional graph pins cannot make an intact native city unloadable. */
    private static void r18OptionalGraphsWithoutTemp(GameFiles files, HistorySave own19, byte[] history22, byte[] history21) throws Exception {
        Game healthy = new Game(files), blocked = new Game(files);
        quiet(() -> { healthy.loadGameSave(10); healthy.resumeGame(); return null; });
        JsonObject expected = r18CityFigures(healthy);
        check("R18-1 fixture has the intact numbered A19 with its exact own graphs beside actual A22 and the real A21 backup",
                healthy.getLoadFailure() == null && healthy.getMonth() == 19 && savedPairTokenMatches(files, 10)
                        && historyDigest(own19).equals(historyDigest(healthy.getHistorySave()))
                        && healthy.earlierHistoryCount() > 0 && exactFile(files.historyFile(0), history22)
                        && exactFile(backupOf(files.historyFile(0)), history21));
        Path blocker = TempDirs.create("SAVE1-R18-real-temp-obstruction").resolve("a-file-is-not-a-temp-folder");
        Files.writeString(blocker, "No directory can be allocated below this real OS file.");
        var rootField = TempDirs.class.getDeclaredField("runRoot");
        rootField.setAccessible(true);
        Object previousRoot = rootField.get(null);
        String previousProperty = System.getProperty("java.io.tmpdir");
        Map<String, String> before = ReplayCheck.hashes(files.getDirectory());
        withReadOnlySource(files, () -> {
            try {
                rootField.set(null, blocker);
                System.setProperty("java.io.tmpdir", blocker.toString());
                boolean unavailable = false;
                try { TempDirs.create("SAVE1-R18-this-real-creation-must-fail"); }
                catch (IOException expectedFailure) { unavailable = true; }
                check("R18-1 actual TempDirs creation is refused by the OS before the protected city load", unavailable);
                quiet(() -> { blocked.loadGameSave(10); blocked.resumeGame(); return null; });
                check("R18-1 optional graph-pin temp failure still loads every exact A19 city figure from the OS read-only source",
                        blocked.getLoadFailure() == null && expected.equals(r18CityFigures(blocked))
                                && historyDigest(own19).equals(historyDigest(blocked.getHistorySave())));
                String warning = blocked.getInbox().all().stream().filter(n -> !n.isResolved())
                        .flatMap(n -> java.util.stream.Stream.concat(java.util.stream.Stream.of(n.getTitle()), n.getBody().stream()))
                        .collect(java.util.stream.Collectors.joining(" ")).toLowerCase(java.util.Locale.ROOT);
                check("R18-1 omitted optional graphs have an explicit player notice when their private temp copy is unavailable",
                        blocked.getLoadFailure() == null && blocked.earlierHistoryCount() < healthy.earlierHistoryCount()
                                && (warning.contains("graph") || warning.contains("history"))
                                && (warning.contains("unavailable") || warning.contains("could not") || warning.contains("omitted")
                                        || warning.contains("not available")));
                check("R18-1 the failed optional temp allocation leaves every source byte and graph generation unchanged",
                        before.equals(ReplayCheck.hashes(files.getDirectory())));
            } finally {
                rootField.set(null, previousRoot);
                if (previousProperty == null) System.clearProperty("java.io.tmpdir");
                else System.setProperty("java.io.tmpdir", previousProperty);
            }
        });
    }

    private static void r15LegacyInterrupted(SaveWriter.Job source) throws Exception {
        GameFiles files = GameFiles.scratch("SAVE1-R15-first-legacy-adoption-cut");
        r15Legacy(files, 10, source);
        byte[] legacy = Files.readAllBytes(files.historyFile(10));
        Game accepted = new Game(files);
        quiet(() -> { accepted.loadGameSave(10); return null; });
        String digest = historyDigest(source.history());
        check("R15-2 first adoption fixture accepts every exact unmarked graph before writing",
                accepted.getLoadFailure() == null && digest.equals(historyDigest(accepted.getHistorySave())));
        r15Cut(accepted.prepareSaveForChecks(10, "SAVE1 R15 interrupted first adoption"), "afterCity");
        Game reopened = new Game(files);
        quiet(() -> { reopened.loadGameSave(10); return null; });
        check("R15-2 first adopted city replacement before history retains all accepted unmarked observations",
                reopened.getLoadFailure() == null && digest.equals(historyDigest(reopened.getHistorySave()))
                        && r15BytesReachable(files, legacy));
    }

    /** The city can be native while the first converted history replacement is still owed. */
    private static void convertedFirstCityInterruptedChecks(SaveWriter.Job early, SaveWriter.Job later) throws Exception {
        int from = GameVersion.SAVE_FORMAT;
        SaveConversions.Step restore = (save, history) -> {
            if (history != null && history.has("legacyPopulation"))
                history.add("population", history.remove("legacyPopulation"));
        };
        try (var ignored = SaveConversions.testing(from, from + 1, Map.of(from, restore))) {
            for (boolean longerNative : List.of(false, true)) {
                SaveWriter.Job source = longerNative ? later : early;
                GameFiles files = GameFiles.scratch("SAVE1-R15-converted-first-city-" + longerNative);
                JsonObject rawHistory = new com.google.gson.Gson().toJsonTree(early.history()).getAsJsonObject();
                rawHistory.add("legacyPopulation", rawHistory.remove("population"));
                byte[] rawBytes = bytes(rawHistory);
                Files.createDirectories(files.savesDirectory());
                Files.write(files.saveFile(10), bytes(new com.google.gson.Gson().toJsonTree(source.data()).getAsJsonObject()));
                Files.write(files.historyFile(10), rawBytes);
                if (source.map() != null) Files.write(files.mapFile(10), source.map());
                Game accepted = new Game(files);
                quiet(() -> { accepted.loadGameSave(10); return null; });
                check("converted first-write fixture accepts the renamed native observations " + longerNative,
                        accepted.getLoadFailure() == null
                                && historyDigest(early.history()).equals(historyDigest(accepted.getHistorySave().cutAt(early.data().getMonth()))));
                if (longerNative) {
                    GameFiles control = GameFiles.scratch("SAVE1-converted-longer-without-exact-pending");
                    Files.createDirectories(control.savesDirectory());
                    Files.copy(files.saveFile(10), control.saveFile(10));
                    Files.write(control.historyFile(10), rawBytes);
                    Files.copy(files.mapFile(10), control.mapFile(10));
                    Files.write(control.historyFile(0), bytes(new com.google.gson.Gson().toJsonTree(later.history()).getAsJsonObject()));
                    Map<String, String> untouched = ReplayCheck.hashes(control.getDirectory());
                    Game recoveredLonger = new Game(control);
                    quiet(() -> { recoveredLonger.loadGameSave(10); return null; });
                    check("conversion without an exact pending pair still recovers the longer independent native owned graph read-only",
                            recoveredLonger.getLoadFailure() == null
                                    && historyDigest(later.history()).equals(historyDigest(recoveredLonger.getHistorySave()))
                                    && untouched.equals(ReplayCheck.hashes(control.getDirectory())));
                }
                SaveWriter.Job firstWrite = accepted.prepareSaveForChecks(10, "SAVE1 converted first city");
                firstWrite.data().stamp(GameVersion.VERSION, from + 1, System.currentTimeMillis());
                r15Cut(firstWrite, "afterCity");
                check("conversion cut lands the native city before changing its raw old-schema history " + longerNative,
                        object(Files.readAllBytes(files.saveFile(10))).get("saveFormat").getAsInt() == from + 1
                                && Arrays.equals(rawBytes, Files.readAllBytes(files.historyFile(10))));
                if (longerNative) Files.write(files.historyFile(0), bytes(new com.google.gson.Gson().toJsonTree(later.history()).getAsJsonObject()));
                Map<Path, String> preservedOriginals = originalHashes(files);
                Map<Path, String> rawOriginals = new java.util.LinkedHashMap<>(preservedOriginals);
                rawOriginals.keySet().removeIf(path -> path.getFileName().toString().contains(".history-origin."));
                GameFiles fresh = new GameFiles(files.getDirectory(), files.getDirectory().resolveSibling("no-legacy"));
                Game resumed = new Game(fresh);
                quiet(() -> { resumed.loadGameSave(10); return null; });
                check(longerNative ? "interrupted conversion selects its exact published pending pair ahead of a longer ancestor without losing that source"
                                : "interrupted conversion uses its exact native origin instead of parsing old-schema population as current",
                        resumed.getLoadFailure() == null && historyDigest(firstWrite.history()).equals(historyDigest(resumed.getHistorySave()))
                                && (!longerNative || r15BytesReachable(files,
                                        bytes(new com.google.gson.Gson().toJsonTree(later.history()).getAsJsonObject()))));
                JsonObject expectedFigures = figures(resumed);
                String expectedGraphs = historyDigest(resumed.getHistorySave());
                SaveWriter.Job retry = resumed.prepareSaveForChecks(10, "SAVE1 converted first city after restart");
                retry.data().stamp(GameVersion.VERSION, from + 1, System.currentTimeMillis());
                boolean whole = quiet(retry::write).whole();
                Map<Path, String> retainedRaw = originalHashes(files);
                retainedRaw.keySet().removeIf(path -> path.getFileName().toString().contains(".history-origin."));
                Game reopened = new Game(new GameFiles(files.getDirectory(), files.getDirectory().resolveSibling("no-legacy")));
                quiet(() -> { reopened.loadGameSave(10); return null; });
                check("converted city-only restart completes its real retry without duplicating any raw original " + longerNative,
                        whole && savedPairTokenMatches(files, 10) && rawOriginals.equals(retainedRaw)
                                && nativeOriginalsExact(files, preservedOriginals, Map.of(10, retry.data()))
                                && reopened.getLoadFailure() == null && expectedFigures.equals(figures(reopened))
                                && expectedGraphs.equals(historyDigest(reopened.getHistorySave())));
            }
        }
    }

    private static void r15UnrelatedAutosaveWarning(SaveWriter.Job source) throws Exception {
        GameFiles files = GameFiles.scratch("SAVE1-R15-numbered-legacy-unrelated-autosave");
        r15Write(files, 10, source);
        Game city = new Game(files);
        quiet(() -> { city.loadGameSave(10); return null; });
        try (FileChannel channel = FileChannel.open(files.savesDirectory().resolve("autosave.write.lock"),
                StandardOpenOption.CREATE, StandardOpenOption.WRITE); var held = channel.lock()) {
            quiet(() -> { city.autosave("SAVE1 R15 unrelated busy autosave"); city.awaitSaves(); return null; });
        }
        check("R15-3 fixture causes a real unrelated slot zero refusal", city.getLastSaveResult() != null
                && !city.getLastSaveResult().ok && city.getLastSaveResult().unchanged && autosaveWarning(city));
        r15Legacy(files, 10, city.prepareSaveForChecks(10, "SAVE1 R15 honest numbered legacy pair"));
        byte[] before = Files.readAllBytes(files.historyFile(10));
        Game adopted = new Game(files);
        quiet(() -> { adopted.loadGameSave(10); return null; });
        check("R15-3 unrelated autosave refusal permits numbered legacy adoption without losing any graph",
                adopted.getLoadFailure() == null && historyDigest(source.history()).equals(historyDigest(adopted.getHistorySave()))
                        && autosaveWarning(adopted) && adopted.getInbox().live("saved-history") == null
                        && Arrays.equals(before, Files.readAllBytes(files.historyFile(10))));
        JsonObject oldBuild = object(Files.readAllBytes(files.saveFile(10)));
        for (var entry : oldBuild.getAsJsonArray("notices")) {
            JsonObject notice = entry.getAsJsonObject();
            if (notice.get("key").getAsString().startsWith("autosave")) notice.remove("saveContext");
        }
        Files.writeString(files.saveFile(10), oldBuild.toString(), StandardCharsets.UTF_8);
        Game adoptedOldBuild = new Game(files);
        quiet(() -> { adoptedOldBuild.loadGameSave(10); return null; });
        check("R15-3 old unscoped autosave refusal also permits honest numbered legacy adoption and remains visible",
                adoptedOldBuild.getLoadFailure() == null && autosaveWarning(adoptedOldBuild)
                        && adoptedOldBuild.getInbox().live("saved-history") == null
                        && historyDigest(source.history()).equals(historyDigest(adoptedOldBuild.getHistorySave()))
                        && Arrays.equals(before, Files.readAllBytes(files.historyFile(10))));
    }

    private static void r15EarlierLegacyRecording(SaveWriter.Job early, SaveWriter.Job later) throws Exception {
        GameFiles files = GameFiles.scratch("SAVE1-R15-earlier-legacy-recording-G");
        r15Legacy(files, 10, later);
        Game adopted = new Game(files);
        quiet(() -> { adopted.loadGameSave(10); adopted.autosave("SAVE1 R15 stamped legacy master"); adopted.awaitSaves(); return null; });
        SaveWriter.Job stamped = adopted.prepareSaveForChecks(0, "SAVE1 R15 native adopted master");
        Path folder = files.recordingsDirectory().resolve(Recording.newId("SAVE1 earlier legacy", 0));
        DataSave checkpoint = new com.google.gson.Gson().fromJson(r15Unmarked(early.data()), DataSave.class);
        check("R15-4 fixture writes the genuine earlier unmarked checkpoint and newly stamped master",
                quiet(() -> Recording.monthTask(files, folder, null, early.data().getMonth(), checkpoint, early.map(), false, () -> {}).write().ok)
                        && quiet(() -> Recording.monthTask(files, folder, null, later.data().getMonth(), stamped.data(), stamped.map(), false, () -> {}).write().ok)
                        && quiet(() -> Recording.historyTask(files, folder, stamped.history()).write().ok));
        Map<String, String> before = ReplayCheck.hashes(folder);
        ReplayCity replay = new ReplayCity(Recording.at(folder));
        check("R15-4 opaque legacy checkpoint still opens its intact city without importing an unproved master",
                quiet(() -> replay.loadWhole(early.data().getMonth())) == null
                        && replay.game().getMonth() == early.data().getMonth()
                        && Double.compare(replay.game().getCash(), early.data().getCash()) == 0
                        && replay.game().getHistorySave().getMonth().stream().noneMatch(month -> month < early.data().getMonth()));
        check("R15-4 actual G overlay labels earlier graphs which this unmarked checkpoint cannot prove",
                replay.graphHistory().getMonth().stream().noneMatch(month -> month < early.data().getMonth())
                        && r15GraphLayerMatches(replay, replay.graphHistory())
                        && r20GraphNoticeShown(replay, "Earlier graphs, not proven this city's")
                        && before.equals(ReplayCheck.hashes(folder)));
    }

    private static void r15NumberedWarning(SaveWriter.Job early, SaveWriter.Job later) throws Exception {
        GameFiles files = GameFiles.scratch("SAVE1-R15-verified-zero-broken-numbered");
        r15Write(files, 10, later);
        r15Write(files, 0, later);
        List<Path> numbered = List.of(files.saveFile(10), files.historyFile(10), files.mapFile(10));
        List<byte[]> complete = new ArrayList<>();
        for (Path member : numbered) {
            byte[] bytes = Files.readAllBytes(member);
            complete.add(bytes);
            Files.write(backupOf(member), bytes);
        }
        JsonObject retainedCity = object(Files.readAllBytes(backupOf(files.saveFile(10))));
        JsonObject retainedHistory = object(Files.readAllBytes(backupOf(files.historyFile(10))));
        check("R15-5 numbered backup retains all three exact native T10 members and its complete independently proven month24 history",
                exactFile(backupOf(files.saveFile(10)), complete.get(0))
                        && exactFile(backupOf(files.historyFile(10)), complete.get(1))
                        && exactFile(backupOf(files.mapFile(10)), complete.get(2))
                        && retainedCity.get("savePairToken").equals(retainedHistory.get("savePairToken"))
                        && retainedCity.get("month").getAsInt() == 24 && lastHistoryMonth(retainedHistory) == 24
                        && strictlyOrdered(retainedHistory)
                        && historyDigest(later.history()).equals(historyDigest(new com.google.gson.Gson().fromJson(retainedHistory, HistorySave.class)))
                        && SavedHistory.verifiesWrittenPair(files, 10, 24, retainedCity.get("cityId").getAsString(),
                                retainedCity.get("savePairToken").getAsString()));
        Files.write(files.historyFile(10), new GsonBuilder().create().toJson(early.history()).getBytes(StandardCharsets.UTF_8));
        byte[] broken = Files.readAllBytes(files.historyFile(10));
        Game city = new Game(files);
        quiet(() -> { city.loadGameSave(10); return null; });
        check("R15-5 fixture exposes the actual broken numbered pair", city.getInbox().live("saved-history") != null);
        quiet(() -> { city.autosave("SAVE1 R15 verified zero cannot repair ten"); city.awaitSaves(); return null; });
        JsonObject saved = object(Files.readAllBytes(files.saveFile(0)));
        check("R15-5 slot zero really verifies its current complete native pair", SavedHistory.verifiesWrittenPair(files, 0,
                later.data().getMonth(), saved.get("cityId").getAsString(), saved.get("savePairToken").getAsString()));
        Alerts.Reading alert = Alerts.measure(city).stream().filter(a -> a.kind() == Alerts.Kind.AUTOSAVE).findFirst().orElse(null);
        check("R15-5 verified autosave zero keeps the unresolved numbered ten warning and standing alert",
                city.getLastSaveResult() != null && city.getLastSaveResult().whole() && savedPairTokenMatches(files, 0)
                        && city.getInbox().live("saved-history") != null && alert != null && alert.bad() && alert.holds()
                        && Arrays.equals(broken, Files.readAllBytes(files.historyFile(10))));
        Notice firstWarning = city.getInbox().live("saved-history");
        String firstWords = String.join("\n", firstWarning.getBody());
        Notice.SaveContext firstContext = firstWarning.saveContext();
        Game differentFounding = new Game(files, LongPlaytest.founding());
        quiet(() -> { differentFounding.run(); return null; });
        differentFounding.getInbox().all().add(firstWarning.copy());
        quiet(() -> differentFounding.saveGame(10, "SAVE1 R15 another founding at the same target"));
        Files.writeString(files.historyFile(10), new GsonBuilder().create().toJson(early.history()), StandardCharsets.UTF_8);
        Game differentBroken = new Game(files);
        quiet(() -> { differentBroken.loadGameSave(10); return null; });
        Notice.SaveContext otherContext = Notice.SaveContext.of(files.saveFile(10), differentBroken.savedCityId());
        check("R15-5 distinct founding warnings at one actual target remain separate with their exact unresolved words",
                !firstContext.equals(otherContext) && r15StandingPair(differentBroken, firstContext, firstWords)
                        && r15StandingPair(differentBroken, otherContext, null));
        quiet(() -> { differentBroken.saveGame(10, "SAVE1 R15 repair only the second founding"); differentBroken.loadGameSave(10); return null; });
        check("R15-5 a full matching repair settles only its own founding at the same actual target",
                !r15StandingPair(differentBroken, otherContext, null)
                        && r15StandingPair(differentBroken, firstContext, firstWords));
    }

    /** Scoped failure words survive saves until a complete read proves that particular founding and target. */
    private static boolean r15StandingPair(Game city, Notice.SaveContext context, String exactWords) {
        return city.getInbox().all().stream().anyMatch(notice -> !notice.isResolved()
                && java.util.Set.of("autosave", "autosave-attempt", "saved-history").contains(notice.getKey())
                && java.util.Objects.equals(context, notice.saveContext())
                && (exactWords == null || exactWords.equals(String.join("\n", notice.getBody()))));
    }

    private static void r15AllEarlier(SaveWriter.Job early, SaveWriter.Job later, SaveWriter.Job fork) throws Exception {
        GameFiles files = GameFiles.scratch("SAVE1-R15-all-earlier-generations");
        r15Write(files, 10, early);
        HistorySave shortHistory = early.history().cutAt(early.history().getMonth().get(0));
        shortHistory.setCityId(null); shortHistory.setSavePairToken(null);
        List<HistorySave> generations = List.of(later.history(), fork.history(), shortHistory);
        for (HistorySave generation : generations) {
            Files.writeString(files.historyFile(10), new GsonBuilder().create().toJson(generation), StandardCharsets.UTF_8);
            Game accepted = new Game(files);
            quiet(() -> { accepted.loadGameSave(10); accepted.saveGame(10, "SAVE1 R15 preserve distinct earlier graphs"); return null; });
        }
        Game reopened = new Game(files);
        quiet(() -> { reopened.loadGameSave(10); return null; });
        Set<String> reachable = r15EarlierDigests(reopened);
        boolean all = true;
        for (HistorySave generation : generations) all &= reachable.contains(historyDigest(generation));
        check("R15-6 all distinct earlier generations remain reachable including the shorter graph", all
                && reachable.size() >= generations.size()
                && historyDigest(early.history()).equals(historyDigest(reopened.getHistorySave())));
    }

    private static Set<String> r15EarlierDigests(Game city) throws Exception {
        Set<String> result = new java.util.HashSet<>();
        for (int i = 0; i < city.earlierHistoryCount(); i++) {
            HistorySave history = city.loadEarlierHistory(i);
            if (history != null) result.add(historyDigest(history));
        }
        return result;
    }

    private static boolean r15GraphLayerMatches(ReplayCity replay, HistorySave expected) throws Exception {
        Class<?> type = Class.forName("ham.citybuildersim.ui.ReplayGraphLayer");
        var constructor = type.getDeclaredConstructors()[0]; constructor.setAccessible(true);
        Object layer = constructor.newInstance(null, null);
        var load = type.getDeclaredMethod("load", ReplayCity.class); load.setAccessible(true); load.invoke(layer, replay);
        boolean matches = true;
        for (String field : List.of("people", "output")) {
            var member = type.getDeclaredField(field); member.setAccessible(true);
            ReplayGraphs.Line actual = (ReplayGraphs.Line) member.get(layer);
            int[] months = replay.months();
            ReplayGraphs.Line own = ReplayGraphs.of(expected, actual.key(), months[0],
                    months[months.length - 1], field.equals("output"));
            matches &= Arrays.equals(actual.months(), own.months()) && Arrays.equals(actual.values(), own.values())
                    && Double.compare(actual.max(), own.max()) == 0;
        }
        return matches;
    }

    private static String r15Unmarked(Object source) {
        JsonObject json = new GsonBuilder().create().toJsonTree(source).getAsJsonObject();
        json.remove("cityId"); json.remove("savePairToken"); json.remove("historyOrigin");
        json.remove("timelineId"); json.remove("timelineAncestors");
        json.remove("historyOriginHashes");
        json.remove("historyWitnesses");
        return json.toString();
    }

    private static boolean r20GraphNoticeShown(ReplayCity replay, String expected) throws Exception {
        Class<?> type = Class.forName("ham.citybuildersim.ui.ReplayGraphLayer");
        var constructor = type.getDeclaredConstructors()[0]; constructor.setAccessible(true);
        Object layer = constructor.newInstance(null, null);
        var load = type.getDeclaredMethod("load", ReplayCity.class); load.setAccessible(true); load.invoke(layer, replay);
        var canvasField = type.getDeclaredField("canvas"); canvasField.setAccessible(true);
        var canvas = new javafx.scene.canvas.Canvas(1000, 700); canvasField.set(layer, canvas);
        var draw = type.getDeclaredMethod("draw", int.class, double.class, double.class); draw.setAccessible(true);
        draw.invoke(layer, replay.shown(), 1000d, 700d);
        return expected.equals(replay.graphNotice()) && expected.equals(canvas.getAccessibleText());
    }

    private static void r15Legacy(GameFiles files, int slot, SaveWriter.Job source) throws IOException {
        Files.createDirectories(files.savesDirectory());
        Files.writeString(files.saveFile(slot), r15Unmarked(source.data()), StandardCharsets.UTF_8);
        Files.writeString(files.historyFile(slot), r15Unmarked(source.history()), StandardCharsets.UTF_8);
        if (source.map() != null) Files.write(files.mapFile(slot), source.map());
    }

    private static void r15Write(GameFiles files, int slot, SaveWriter.Job source) throws Exception {
        GameFiles.Result result = quiet(() -> r17IndependentPair(files, slot, source).write());
        check("R15 native pair writes actual scratch slot " + slot, result.whole());
        if (!result.whole()) throw new IOException("Native scratch setup did not write a whole pair: "
                + result.error + "; history=" + result.historyError);
    }

    private static boolean r15BytesReachable(GameFiles files, byte[] bytes) throws Exception {
        try (var paths = Files.walk(files.savesDirectory())) {
            for (Path path : paths.filter(Files::isRegularFile).toList())
                if (Arrays.equals(bytes, Files.readAllBytes(path))) return true;
        }
        return false;
    }

    /** The existing Job's real file boundaries, with no forged disk outcome or completed report. */
    private static void r15Cut(SaveWriter.Job job, String phase) throws Exception {
        boolean[] reached = { false };
        job.stageForChecks = name -> {
            if (phase.equals(name)) { reached[0] = true; throw new InterruptedAutosave(); }
        };
        try { try { quiet(job::write); } catch (InterruptedAutosave expected) { /* Exact semantic boundary. */ } }
        finally { job.stageForChecks = null; }
        check("R15 real writer cut " + phase + " reaches its semantic boundary", reached[0]);
    }

    private record R15Successor(Path authority, Path physicalCity, Path recording, SavedTimeline.Loaded loaded) { }
    private record R15Path(GameFiles files, Game city, int slot, Path recording,
                           Map<String, String> recordingBytes, String label, R15Successor successor) { }

    /** Each cell starts from a real native source namespace, then takes exactly the named player/write path. */
    private static void r15PathMatrix(SaveWriter.Job early, SaveWriter.Job later) throws Exception {
        int earlierMonth = early.data().getMonth(), laterMonth = later.data().getMonth();
        List<String> events = List.of("save", "saveAs", "autosave", "loadOlder", "quit", "resume",
                "beforeOrigin", "afterOrigin", "afterPreserve", "afterCity", "afterMap", "afterHistory", "earlierReplay");
        int cells = 0;
        for (String source : List.of("N", "A", "B", "C", "R", "L")) for (String event : events) {
            String label = "R15-path-" + source + "-" + event;
            R15Path path = r15Path(source, event, early, later);
            Game city = path.city(); GameFiles files = path.files(); int slot = path.slot(), other = slot == 0 ? 10 : 0;
            Notice sourceWarning = city.getInbox().live("saved-history");
            Notice.SaveContext warningContext = sourceWarning == null ? null : sourceWarning.saveContext();
            String warningWords = sourceWarning == null ? null : String.join("\n", sourceWarning.getBody());
            String expected = historyDigest(later.history());
            check(label + " accepts every native source observation before its event", city.getLoadFailure() == null
                    && city.getMonth() == laterMonth && expected.equals(historyDigest(city.getHistorySave())));
            byte[] sourceSave = Files.readAllBytes(files.saveFile(slot));
            byte[] sourceHistory = ReplayCheck.bytesOrNull(files.historyFile(slot));
            byte[] sourceMap = Files.readAllBytes(files.mapFile(slot));
            List<Path> sourceMembers = List.of(files.saveFile(slot), files.historyFile(slot), files.mapFile(slot));
            List<byte[]> oldBackups = new ArrayList<>();
            for (Path member : sourceMembers) oldBackups.add(ReplayCheck.bytesOrNull(backupOf(member)));
            boolean coherentSource = sourceHistory != null && savedPairTokenMatches(files, slot);
            int reopen = slot;
            switch (event) {
                case "save" -> quiet(() -> city.saveGame(slot, label));
                case "saveAs" -> { quiet(() -> city.saveGame(other, label)); reopen = other; }
                case "autosave" -> { quiet(() -> { city.autosave(label); city.awaitSaves(); return null; }); reopen = 0; }
                case "loadOlder" -> {
                    quiet(() -> { city.loadGameSave(other); return null; });
                    reopen = other; expected = historyDigest(early.history());
                }
                case "quit" -> { quiet(() -> { city.saveForQuit(); return null; }); reopen = 0; }
                case "resume" -> quiet(() -> { city.resumeGame(); return null; });
                case "beforeOrigin", "afterOrigin", "afterPreserve", "afterCity", "afterMap", "afterHistory" -> {
                    SaveWriter.Job job = city.prepareSaveForChecks(slot, label);
                    Map<String, String> origins = r15OriginHashes(files);
                    r15Cut(job, event);
                    boolean cityLanded = event.equals("afterCity") || event.equals("afterMap") || event.equals("afterHistory");
                    boolean historyLanded = event.equals("afterHistory");
                    boolean mapLanded = event.equals("afterMap") || historyLanded;
                    List<byte[]> previous = Arrays.asList(sourceSave, sourceHistory, sourceMap);
                    boolean wholeBackup = true;
                    for (int i = 0; i < sourceMembers.size(); i++) {
                        byte[] expectedBackup = coherentSource && cityLanded ? previous.get(i) : oldBackups.get(i);
                        wholeBackup &= Arrays.equals(expectedBackup, ReplayCheck.bytesOrNull(backupOf(sourceMembers.get(i))));
                    }
                    var gson = new GsonBuilder().create();
                    check(label + " leaves precisely its completed native replacements on disk",
                            (cityLanded ? object(Files.readAllBytes(files.saveFile(slot))).equals(gson.toJsonTree(job.data()))
                                    : exactFile(files.saveFile(slot), sourceSave))
                                    && (historyLanded ? Files.isRegularFile(files.historyFile(slot))
                                            && object(Files.readAllBytes(files.historyFile(slot))).equals(gson.toJsonTree(job.history()))
                                            : Arrays.equals(sourceHistory, ReplayCheck.bytesOrNull(files.historyFile(slot))))
                                    && exactFile(files.mapFile(slot), mapLanded ? job.map() : sourceMap)
                                    && wholeBackup && (!historyLanded || savedPairTokenMatches(files, slot)));
                    if (event.equals("beforeOrigin")) check(label + " adds no native origin before its origin stage",
                            origins.equals(r15OriginHashes(files)));
                    if (source.equals("L") && !event.equals("beforeOrigin")) {
                        check(label + " binds the accepted legacy observations to a verified immutable native origin",
                                r15OriginProof(files, job, sourceHistory, later.history()));
                        if (!event.equals("afterOrigin")) check(label + " preserves every exact raw legacy source before city replacement",
                                r15ImmutableBundle(files, slot, sourceSave, sourceHistory, sourceMap));
                    }
                }
                case "earlierReplay" -> {
                    r15EarlierReplay(path, other, early, later, source.equals("L"));
                    quiet(() -> { city.loadGameSave(other); return null; });
                    reopen = other; expected = historyDigest(early.history());
                }
                default -> throw new AssertionError(event);
            }
            if (!event.equals("loadOlder") && !event.equals("earlierReplay") && !event.equals("resume")
                    && !event.equals("beforeOrigin") && !event.equals("afterOrigin") && !event.equals("afterPreserve")
                    && !event.equals("afterCity") && !event.equals("afterMap")
                    && !event.equals("afterHistory"))
                check(label + " finishes its actual destination as a complete matching pair", city.getLastSaveResult() != null
                        && city.getLastSaveResult().whole() && savedPairTokenMatches(files, reopen));
            int target = reopen;
            Game reopened;
            if (source.equals("R") && (event.equals("resume") || event.equals("beforeOrigin"))) {
                ReplayCity replay = new ReplayCity(Recording.at(path.recording()));
                check(label + " re-enters its original recording rather than an unsaved scratch projection",
                        quiet(() -> replay.loadWhole(laterMonth)) == null);
                reopened = replay.game();
            } else {
                reopened = new Game(files);
                Game actual = reopened;
                quiet(() -> { actual.loadGameSave(target); actual.resumeGame(); return null; });
            }
            check(label + " reopens all exact native graphs and city figures without a hidden future", reopened.getLoadFailure() == null
                    && reopened.getMonth() == (event.equals("loadOlder") || event.equals("earlierReplay") ? earlierMonth : laterMonth)
                    && expected.equals(historyDigest(reopened.getHistorySave())) && !hasFutureHistory(reopened)
                    && Double.compare(reopened.getCash(), (reopened.getMonth() == earlierMonth ? early : later).data().getCash()) == 0
                    && strictlyOrdered(reopened.getHistorySave()));
            Notice.SaveContext completedContext = Notice.SaveContext.of(files.saveFile(target), reopened.savedCityId());
            if (event.equals("afterCity") || event.equals("afterMap"))
                check(label + " keeps a factual mismatch warning after the city-only replacement",
                        r15StandingPair(reopened, completedContext, null));
            if (event.equals("afterHistory"))
                check(label + " settles its exact pair only after the complete history replacement",
                        !r15StandingPair(reopened, completedContext, null));
            if ((source.equals("B") || source.equals("C"))
                    && (event.equals("saveAs") || event.equals("autosave") || event.equals("quit")))
                check(label + " carries the exact unresolved numbered-source warning through the complete autosave destination",
                        warningContext != null && r15StandingPair(city, warningContext, warningWords)
                                && r15StandingPair(reopened, warningContext, warningWords));
            if (event.equals("saveAs") || event.equals("loadOlder") || event.equals("resume") || event.equals("earlierReplay"))
                check(label + " preserves every byte of its original source pair",
                        Arrays.equals(sourceSave, Files.readAllBytes(files.saveFile(slot)))
                                && Arrays.equals(sourceHistory, ReplayCheck.bytesOrNull(files.historyFile(slot))));
            if (path.recording() != null)
                check(label + " leaves the source recording byte for byte unchanged",
                        path.recordingBytes().equals(ReplayCheck.hashes(path.recording())));
            if (event.equals("loadOlder")) r16MatrixFork(source, path, other, early, later);
            cells++;
        }
        check("R15 path matrix exercises six source namespaces across thirteen actual events", cells == 78);
    }

    /** Prefix proof above is followed by the first real divergent month and a completed player write. */
    private static void r16MatrixFork(String source, R15Path path, int slot,
                                     SaveWriter.Job early, SaveWriter.Job later) throws Exception {
        String label = "R16-4-loadOlder-" + source;
        Game city = path.city(); GameFiles files = path.files();
        DataSave checkpoint = new com.google.gson.Gson().fromJson(Files.readString(files.saveFile(slot)), DataSave.class);
        SavedTimeline.Loaded old = new SavedTimeline.Loaded(SavedTimeline.context(checkpoint), fileHash(files.saveFile(slot)));
        R15Successor successor = path.successor();
        SavedTimeline.Loaded actual = successor.recording() != null && source.equals("L")
                ? r15RecordedLoaded(successor.physicalCity(), later.data().getMonth())
                : new SavedTimeline.Loaded(SavedTimeline.context(new com.google.gson.Gson().fromJson(
                        Files.readString(successor.physicalCity()), DataSave.class)), fileHash(successor.physicalCity()));
        SavedGenerations.Generation head = actual == null ? null : new SavedGenerations(successor.authority(), true)
                .current(actual.city(), null, successor.recording());
        Integer cutoff = actual == null ? null : actual.city().ancestors().get(checkpoint.getTimelineId());
        check(label + " really loads an older native generation while its published A24 successor remains the accepted head",
                actual != null && actual.equals(successor.loaded()) && head != null && !head.unresolved() && head.accepts(actual) && !head.accepts(old)
                        && head.city().month() == later.data().getMonth()
                        && java.util.Objects.equals(actual.city().cityId(), checkpoint.getCityId())
                        && java.util.Objects.equals(actual.city().timelineId(), later.data().getTimelineId())
                        && actual.city().ancestors().equals(later.data().getTimelineAncestors())
                        && cutoff != null && cutoff >= checkpoint.getMonth()
                        && cutoff.equals(later.data().getTimelineAncestors().get(checkpoint.getTimelineId())));
        HistorySave expected = city.getHistorySave().snapshot();
        check(label + " retains its initial complete native prefix before the first write",
                historyDigest(early.history()).equals(historyDigest(expected)));
        quiet(() -> { city.resumeGame(); return null; });
        r16Diverge(city);
        boolean conserved = r16Months(city, early.data().getMonth() + 1);
        expected.recordMonth(city);
        JsonObject ownFigures = figures(city);
        quiet(() -> city.saveGame(slot, label));
        boolean complete = city.getLastSaveResult() != null && city.getLastSaveResult().whole();
        check(label + " actually writes its audited divergent month and complete native pair", conserved && complete
                && !historyDigest(expected).equals(historyDigest(later.history().cutAt(city.getMonth()))));
        if (complete) {
            Game reopened = new Game(files);
            quiet(() -> { reopened.loadGameSave(slot); reopened.resumeGame(); return null; });
            DataSave written = reopened.prepareSaveForChecks(slot, label + " reopened").data();
            check(label + " first completed write reopens a new branch with the saved predecessor's exact ancestor cutoff",
                    reopened.getLoadFailure() == null && ownFigures.equals(figures(reopened))
                            && historyDigest(expected).equals(historyDigest(reopened.getHistorySave()))
                            && r16ForkedAt(checkpoint.getTimelineId(), early.data().getMonth(), written)
                            && SaveFileCheck.loadedChild(old, written)
                            && !hasFutureHistory(reopened));
        }
    }

    private static void r15EarlierReplay(R15Path path, int earlierSlot, SaveWriter.Job early,
                                         SaveWriter.Job later, boolean legacy) throws Exception {
        Game earlier = new Game(path.files());
        quiet(() -> { earlier.loadGameSave(earlierSlot); return null; });
        SaveWriter.Job ownEarly = earlier.prepareSaveForChecks(earlierSlot, path.label() + " native earlier checkpoint");
        SaveWriter.Job ownLater = path.city().prepareSaveForChecks(path.slot(), path.label() + " native full master");
        DataSave checkpoint = legacy ? new com.google.gson.Gson().fromJson(r15Unmarked(ownEarly.data()), DataSave.class) : ownEarly.data();
        Path folder = path.files().recordingsDirectory().resolve(Recording.newId(path.label() + " earlier replay", 0));
        check(path.label() + " records actual native months " + early.data().getMonth() + " and " + later.data().getMonth() + " and their complete accepted master",
                quiet(() -> Recording.monthTask(path.files(), folder, null, early.data().getMonth(), checkpoint, ownEarly.map(), false, () -> {}).write().ok)
                        && quiet(() -> Recording.monthTask(path.files(), folder, null, later.data().getMonth(), ownLater.data(), ownLater.map(), false, () -> {}).write().ok)
                        && quiet(() -> Recording.historyTask(path.files(), folder, ownLater.history()).write().ok));
        Map<String, String> before = ReplayCheck.hashes(folder);
        ReplayCity replay = new ReplayCity(Recording.at(folder));
        check(path.label() + " loads the actual earlier replay with its full exact accepted prefix",
                quiet(() -> replay.loadWhole(early.data().getMonth())) == null && replay.game().getMonth() == early.data().getMonth()
                        && historyDigest(early.history()).equals(historyDigest(replay.game().getHistorySave()))
                        && Double.compare(early.data().getCash(), replay.game().getCash()) == 0);
        check(path.label() + " draws the actual G overlay from its own complete master without changing recording bytes",
                r15GraphLayerMatches(replay, ownLater.history())
                        && historyDigest(later.history()).equals(historyDigest(replay.graphHistory()))
                        && before.equals(ReplayCheck.hashes(folder)));
    }

    private static Map<String, String> r15OriginHashes(GameFiles files) throws Exception {
        Map<String, String> result = new java.util.LinkedHashMap<>();
        try (var paths = Files.walk(files.savesDirectory())) {
            for (Path path : paths.filter(Files::isRegularFile).toList())
                if (path.getFileName().toString().contains(".history-origin.") && path.getFileName().toString().endsWith(".original"))
                    result.put(path.toString(), fileHash(path));
        }
        return result;
    }

    private static boolean r15OriginProof(GameFiles files, SaveWriter.Job job, byte[] rawHistory, HistorySave expected) throws Exception {
        JsonObject data = new GsonBuilder().create().toJsonTree(job.data()).getAsJsonObject();
        if (!data.has("historyOrigin") || !data.get("historyOrigin").isJsonObject()) return false;
        JsonObject proof = data.getAsJsonObject("historyOrigin");
        if (!proof.has("snapshotHash") || !proof.has("sourceHash") || !proof.has("throughMonth")
                || !hash(rawHistory).equals(proof.get("sourceHash").getAsString())
                || proof.get("throughMonth").getAsInt() != job.data().getMonth()) return false;
        String snapshot = proof.get("snapshotHash").getAsString();
        for (var archive : r15OriginHashes(files).entrySet()) if (snapshot.equals(archive.getValue())) {
            HistorySave history = new com.google.gson.Gson().fromJson(Files.readString(Path.of(archive.getKey()), StandardCharsets.UTF_8), HistorySave.class);
            return job.data().getCityId().equals(history.getCityId())
                    && historyDigest(expected).equals(historyDigest(history))
                    && snapshot.equals(fileHash(Path.of(archive.getKey())));
        }
        return false;
    }

    private static boolean r15ImmutableBundle(GameFiles files, int slot, byte[] save, byte[] history, byte[] map) throws Exception {
        boolean[] found = new boolean[3];
        try (var paths = Files.walk(files.savesDirectory())) {
            for (Path path : paths.filter(Files::isRegularFile).toList()) {
                if (!path.getFileName().toString().endsWith(".original")) continue;
                byte[] bytes = Files.readAllBytes(path);
                found[0] |= Arrays.equals(save, bytes); found[1] |= Arrays.equals(history, bytes); found[2] |= Arrays.equals(map, bytes);
            }
        }
        return found[0] && found[1] && found[2];
    }

    private static R15Path r15Path(String source, String event, SaveWriter.Job early, SaveWriter.Job later) throws Exception {
        String label = "R15-path-" + source + "-" + event;
        GameFiles files = GameFiles.scratch("SAVE1-" + label);
        int slot = source.equals("A") ? 0 : 10;
        int originalOther = slot == 0 ? 10 : 0;
        Path recording = null;
        // Publish the old checkpoint first. Republishing it after A24 would make A19 the latest generation.
        r15Write(files, originalOther, early);
        List<byte[]> earlierBytes = List.of(Files.readAllBytes(files.saveFile(originalOther)),
                Files.readAllBytes(files.historyFile(originalOther)), Files.readAllBytes(files.mapFile(originalOther)));
        r15Write(files, slot, later);
        R15Successor successor = null;
        if (source.equals("L") && event.equals("loadOlder")) {
            // Retain the actual published JSON and map before the legacy fixture deliberately unmarks its native target.
            recording = files.recordingsDirectory().resolve(Recording.newId(label + " published A24", 0));
            Recording held = Recording.at(recording);
            byte[] nativeCity = Files.readAllBytes(files.saveFile(slot)), nativeMap = Files.readAllBytes(files.mapFile(slot));
            Path physical = held.monthFile(later.data().getMonth());
            check(label + " retains one exact published A24 JSON/map checkpoint in a real managed recording",
                    files.write(physical, r15RecordedBytes(nativeCity, nativeMap, later.data().getMonth())).whole()
                            && Arrays.equals(nativeCity, held.saveJsonOf(later.data().getMonth()).getBytes(StandardCharsets.UTF_8))
                            && Arrays.equals(nativeMap, held.mapOf(later.data().getMonth())));
            SavedTimeline.Loaded retained = r15RecordedLoaded(physical, later.data().getMonth());
            check(label + " retained checkpoint proves its original native context and byte hash",
                    retained != null && retained.city().equals(SavedTimeline.context(new com.google.gson.Gson().fromJson(
                            new String(nativeCity, StandardCharsets.UTF_8), DataSave.class)))
                            && retained.cityHash().equals(hash(nativeCity)));
            successor = new R15Successor(files.getDirectory(), physical, recording, retained);
        }
        if (source.equals("L")) r15Legacy(files, slot, later);
        if (source.equals("B")) {
            Files.copy(files.historyFile(slot), backupOf(files.historyFile(slot)));
            Files.delete(files.historyFile(slot));
        }
        if (source.equals("C") || source.equals("R")) {
            recording = files.recordingsDirectory().resolve(Recording.newId(label, 0));
            Path folder = recording;
            GameFiles recordingFiles = files;
            var gson = new com.google.gson.Gson();
            DataSave nativeCity = gson.fromJson(Files.readString(files.saveFile(slot)), DataSave.class);
            HistorySave nativeHistory = gson.fromJson(Files.readString(files.historyFile(slot)), HistorySave.class);
            byte[] nativeMap = Files.readAllBytes(files.mapFile(slot));
            check(label + " writes the native recording checkpoint", quiet(() -> Recording.monthTask(recordingFiles, folder, null,
                    nativeCity.getMonth(), nativeCity, nativeMap, false, () -> {}).write().ok));
            check(label + " writes the native recording master", quiet(() -> Recording.historyTask(recordingFiles, folder, nativeHistory).write().ok));
            Files.delete(files.historyFile(slot));
        }
        if (event.equals("loadOlder") && successor == null) {
            Path physical = files.saveFile(slot);
            DataSave published = new com.google.gson.Gson().fromJson(Files.readString(physical), DataSave.class);
            successor = new R15Successor(files.getDirectory(), physical, recording,
                    new SavedTimeline.Loaded(SavedTimeline.context(published), fileHash(physical)));
        }
        Game city;
        if (source.equals("R")) {
            ReplayCity replay = new ReplayCity(Recording.at(recording));
            check(label + " enters the actual replay scratch load path", quiet(() -> replay.loadWhole(later.data().getMonth())) == null);
            files = replay.files(); city = replay.game(); slot = ReplayCity.SLOT;
            // Replay scratch has no native publication of its own; copy the genuinely older native bytes without advertising a new head.
            int earlierSlot = slot == 0 ? 10 : 0;
            Files.write(files.saveFile(earlierSlot), earlierBytes.get(0));
            Files.write(files.historyFile(earlierSlot), earlierBytes.get(1));
            Files.write(files.mapFile(earlierSlot), earlierBytes.get(2));
        } else {
            city = new Game(files);
            int sourceSlot = slot;
            quiet(() -> { city.loadGameSave(sourceSlot); return null; });
        }
        return new R15Path(files, city, slot, recording,
                recording == null ? Map.of() : ReplayCheck.hashes(recording), label, successor);
    }

    /** A fixture checkpoint keeps the actual native JSON bytes, rather than reserializing a different witness. */
    private static byte[] r15RecordedBytes(byte[] city, byte[] map, int month) throws IOException {
        var bytes = new java.io.ByteArrayOutputStream();
        var head = new java.io.DataOutputStream(bytes);
        head.writeInt(Recording.MAGIC); head.writeInt(Recording.FORMAT); head.writeInt(month);
        head.writeInt(map.length); head.write(map); head.flush();
        try (var body = new GZIPOutputStream(bytes)) { body.write(city); }
        return bytes.toByteArray();
    }

    private static SavedTimeline.Loaded r15RecordedLoaded(Path file, int month) throws IOException {
        SavedGenerations.Witness actual = Recording.generation(file, month);
        return actual == null ? null : new SavedTimeline.Loaded(actual.city(), actual.cityHash());
    }

    /** Native snapshots of one city on either side of January cause the annual partner row to be encountered twice. */
    private static void sameOwnerFutureYearChecks(SaveWriter.Job early) throws Exception {
        GameFiles source = GameFiles.scratch("SAVE1-same-folder-December-January");
        SaveWriter.Job localEarly = r17IndependentPair(source, 0, early);
        check("same-owner annual fixture first publishes its actual complete A19 in its one physical folder", quiet(localEarly::write).whole());
        Game owner = new Game(source);
        quiet(() -> { owner.loadGameSave(0); owner.resumeGame(); return null; });
        check("same-owner annual fixture resumes the locally committed exact A19 and every prefix observation",
                owner.getLoadFailure() == null && owner.getMonth() == early.data().getMonth()
                        && historyDigest(early.history()).equals(historyDigest(owner.getHistorySave())));
        // These two explicit native writes establish the generations; elapsed harness time must not add an incidental autosave.
        owner.useSaveClockForChecks(() -> 0L);
        boolean conserved = true;
        while (owner.getMonth() < 24) {
            quiet(() -> { ReplayCheck.clockMonth(owner); owner.awaitSaves(); return null; });
            conserved &= audited(owner);
        }
        SaveWriter.Job december = owner.prepareSaveForChecks(10, "SAVE1 same owner December");
        SaveWriter.Job decemberWrite = december;
        check("same owner December snapshot writes its actual month 24", owner.getMonth() == 24 && quiet(decemberWrite::write).whole());
        check("R15 reuses the same founding's genuine native months " + early.data().getMonth() + " and " + december.data().getMonth(),
                early.data().getMonth() < december.data().getMonth() && early.data().getCityId() != null
                        && early.data().getCityId().equals(december.data().getCityId()));
        byte[] city24 = Files.readAllBytes(source.saveFile(10)), map24 = Files.readAllBytes(source.mapFile(10));
        byte[] history24 = Files.readAllBytes(source.historyFile(10));
        quiet(() -> { ReplayCheck.clockMonth(owner); owner.awaitSaves(); return null; });
        SaveWriter.Job january = owner.prepareSaveForChecks(0, "SAVE1 same owner January");
        SaveWriter.Job januaryWrite = january;
        check("same owner January snapshot writes its actual month 25 and finished partner year", conserved && audited(owner)
                && owner.getMonth() == 25 && quiet(januaryWrite::write).whole()
                && january.history().getTradeByPartner().stream().anyMatch(t -> t.year() == CityCalendar.yearOf(24)));
        byte[] history25 = Files.readAllBytes(source.historyFile(0));
        check("actual December and January native snapshots keep one stable owner beside their separate pair tokens",
                decemberWrite.data().getCityId() != null && decemberWrite.data().getCityId().equals(januaryWrite.data().getCityId())
                        && java.util.Objects.equals(decemberWrite.data().getTimelineId(), januaryWrite.data().getTimelineId())
                        && decemberWrite.data().getTimelineAncestors().equals(januaryWrite.data().getTimelineAncestors())
                        && decemberWrite.data().getCityId().equals(decemberWrite.history().getCityId())
                        && januaryWrite.data().getCityId().equals(januaryWrite.history().getCityId())
                        && !decemberWrite.data().getSavePairToken().equals(januaryWrite.data().getSavePairToken())
                        && savedPairTokenMatches(source, 10) && savedPairTokenMatches(source, 0));
        // Retain the actual complete December generation in its normal rolling members before mixing the current pair.
        Files.write(backupOf(source.saveFile(10)), city24);
        Files.write(backupOf(source.historyFile(10)), history24);
        Files.write(backupOf(source.mapFile(10)), map24);
        String retainedToken = object(Files.readAllBytes(backupOf(source.historyFile(10)))).get("savePairToken").getAsString();
        check("same-owner annual fixture retains all three exact December backup bytes and its current city's exact history token",
                exactFile(backupOf(source.saveFile(10)), city24) && exactFile(backupOf(source.historyFile(10)), history24)
                        && exactFile(backupOf(source.mapFile(10)), map24)
                        && retainedToken.equals(object(Files.readAllBytes(backupOf(source.saveFile(10)))).get("savePairToken").getAsString())
                        && retainedToken.equals(object(Files.readAllBytes(source.saveFile(10))).get("savePairToken").getAsString()));
        Files.write(source.historyFile(10), history25);
        Map<Path, String> originalsBefore = originalHashes(source);
        Game resumed = new Game(source);
        withReadOnlySource(source, () -> { quiet(() -> { resumed.loadGameSave(10); return null; }); });
        check("same-owner future fixture reads exact native city 24/history 25 under OS read-only protection",
                resumed.getLoadFailure() == null && resumed.getMonth() == 24
                        && sameSourceBytes(source, city24, history25, map24) && originalsBefore.equals(originalHashes(source))
                        && historyDigest(january.history().cutAt(24)).equals(historyDigest(resumed.getHistorySave()))
                        && !hasFutureHistory(resumed) && !resumed.getHistorySave().hasTradeAtOrAfter(CityCalendar.yearOf(24)));
        resumed.getEconomyManager().getTaxPolicy().setIncomeTaxRate(0);
        resumed.getEconomyManager().getTaxPolicy().setPropertyTaxRate(0);
        quiet(() -> { ReplayCheck.clockMonth(resumed); resumed.awaitSaves(); return null; });
        HistorySave ownJanuary = new HistorySave();
        ownJanuary.recordMonth(resumed);
        List<PartnerTrade.Table> years = resumed.getHistorySave().getTradeByPartner();
        check("same-owner January continuation has one finished partner row per year and no future year", audited(resumed)
                && resumed.getMonth() == 25 && years.stream().map(PartnerTrade.Table::year).distinct().count() == years.size()
                && years.stream().allMatch(t -> t.year() < CityCalendar.yearOf(resumed.getMonth())));
        check("same-owner January continuation records only its own newly played monthly figures", recordsOwnMonth(resumed, ownJanuary));
        System.out.println("SAVE1 same owner evidence: native city 24/history 25, resumed " + resumed.getMonth()
                + ", finished partner years " + years.stream().map(PartnerTrade.Table::year).toList());
        check("same-owner continuation leaves original source hashes exact", sameSourceBytes(source, city24, history25, map24));
        r15Regressions(localEarly, decemberWrite);
    }

    /** Reloading a history alone cannot certify the city bytes left by a later partial write. */
    private static void directHistoryAfterPartialChecks(Game seed) throws Exception {
        GameFiles files = GameFiles.scratch("SAVE1-direct-history-after-partial");
        SaveWriter.Job pair = seed.prepareSaveForChecks(0, "SAVE1 direct history pair T");
        check("direct history fixture writes actual matching pair T", quiet(() ->
                new SaveWriter.Job(files, 0, pair.data(), pair.history(), pair.map()).write().whole()));
        byte[] saveT = Files.readAllBytes(files.saveFile(0)), historyT = Files.readAllBytes(files.historyFile(0));
        byte[] mapT = Files.readAllBytes(files.mapFile(0));
        Game city = new Game(files);
        withReadOnlySource(files, 0, () -> { quiet(() -> { city.loadGameSave(0); return null; }); });
        check("direct history pair T reads under OS protection without touching exact source hashes", city.getLoadFailure() == null
                && hash(saveT).equals(fileHash(files.saveFile(0))) && hash(historyT).equals(fileHash(files.historyFile(0)))
                && hash(mapT).equals(fileHash(files.mapFile(0))) && liveAutosaveWords(city).isEmpty());
        city.setCashForTest(city.getCash() + Game.FOUNDING_CASH);
        try (HistoryInstallFailureFixture failure = new HistoryInstallFailureFixture(files, 0)) {
            quiet(() -> { failure.queued(city, () -> city.autosave("SAVE1 actual same-month city U alone")); return null; });
            check("direct-history fixture reaches the actual obstructed final history install", failure.attempts() == 1);
        }
        byte[] saveU = Files.readAllBytes(files.saveFile(0));
        check("direct history fixture really writes same-month city U while history T fails", city.getLastSaveResult() != null
                && city.getLastSaveResult().ok && city.getLastSaveResult().historyError != null
                && !city.getLastSaveResult().whole() && autosaveWarning(city)
                && object(saveU).get("month").equals(object(saveT).get("month"))
                && !object(saveU).get("savePairToken").equals(object(historyT).get("savePairToken"))
                && !Arrays.equals(saveT, saveU) && Arrays.equals(historyT, Files.readAllBytes(files.historyFile(0))));
        String pendingWords = liveAutosaveWords(city);
        withReadOnlySource(files, 0, () -> { quiet(() -> { city.loadHistory(0); return null; }); });
        check("direct loadHistory retains the exact warning and AUTOSAVE alert while actual disk pair remains U/T", autosaveWarning(city)
                && pendingWords.equals(liveAutosaveWords(city))
                && hash(saveU).equals(fileHash(files.saveFile(0))) && hash(historyT).equals(fileHash(files.historyFile(0)))
                && hash(mapT).equals(fileHash(files.mapFile(0))));
        System.out.println("SAVE1 direct history evidence: same-month " + city.getMonth() + " disk U/T, warning="
                + autosaveWarning(city) + ", city=" + hash(saveU) + ", history=" + hash(historyT));
        quiet(() -> { city.autosave("SAVE1 direct history complete U/U retry"); city.awaitSaves(); return null; });
        byte[] healthySave = Files.readAllBytes(files.saveFile(0)), healthyHistory = Files.readAllBytes(files.historyFile(0));
        byte[] healthyMap = Files.readAllBytes(files.mapFile(0));
        String healthyDigest = historyDigest(city.getHistorySave());
        check("an actual whole retry replaces the U/T disk pair and resolves its warning", city.getLastSaveResult() != null
                && city.getLastSaveResult().whole() && savedPairTokenMatches(files, 0) && liveAutosaveWords(city).isEmpty()
                && !object(saveU).get("savePairToken").equals(object(healthySave).get("savePairToken")));
        withReadOnlySource(files, 0, () -> { quiet(() -> { city.loadHistory(0); return null; }); });
        check("public loadHistory of the actual healthy retry keeps exact own graphs and does not invent an autosave warning",
                healthyDigest.equals(historyDigest(city.getHistorySave())) && liveAutosaveWords(city).isEmpty()
                        && !autosaveWarning(city) && hash(healthySave).equals(fileHash(files.saveFile(0)))
                        && hash(healthyHistory).equals(fileHash(files.historyFile(0))) && hash(healthyMap).equals(fileHash(files.mapFile(0))));
    }

    /** No load-time state may be needed to protect unsafe destination bytes at the first actual write. */
    private static void freshWriterHistoryChecks(String label, byte[] save, byte[] history, byte[] map, SaveWriter.Job clean) throws Exception {
        freshWriterHistoryChecks(label, save, history, map, clean, null);
    }

    /** Only this explicit source witness permits an inherited origin to remain in its original authority. */
    private static void freshWriterHistoryChecks(String label, byte[] save, byte[] history, byte[] map,
                                                 SaveWriter.Job clean, GameFiles originSource) throws Exception {
        Map<String, OriginWitness> inherited = new java.util.LinkedHashMap<>();
        Map<Path, byte[]> sourceBytes = new java.util.LinkedHashMap<>();
        Map<Path, String> sourceOriginals = originSource == null ? Map.of() : originalHashes(originSource);
        SavedTimeline.Loaded loaded = clean.data().writeSession().loaded;
        if (originSource != null) {
            for (int slot : List.of(0, 10))
                for (Path path : List.of(originSource.saveFile(slot), originSource.historyFile(slot), originSource.mapFile(slot)))
                    sourceBytes.put(path, Files.readAllBytes(path));
            for (Path path : sourceOriginals.keySet()) sourceBytes.put(path, Files.readAllBytes(path));
            for (SavedTimeline.Origin origin : Arrays.asList(clean.data().writeSession().sourceOrigin(), clean.data().getHistoryOrigin())) {
                if (origin == null || origin.inMemory() || !origin.materialized()) continue;
                Path path = originSource.historyFile(0).resolveSibling(originSource.historyFile(0).getFileName()
                        + ".history-origin." + origin.snapshotHash + ".original");
                inherited.put(origin.snapshotHash, new OriginWitness(SavedHistory.Reference.capture(path, false), Files.readAllBytes(path)));
            }
            check(label + " inherited origin premise retains actual source originals and the exact loaded parent",
                    loaded != null && loaded.cityHash() != null && !inherited.isEmpty()
                            && originSourceUnchanged(originSource, sourceBytes, sourceOriginals));
        }
        GameFiles files = GameFiles.scratch("SAVE1-fresh-writer-" + label);
        Files.createDirectories(files.savesDirectory());
        Files.write(files.saveFile(0), save); Files.write(files.historyFile(0), history); Files.write(files.mapFile(0), map);
        GameFiles fresh = new GameFiles(files.getDirectory(), files.getDirectory().resolveSibling("no-legacy"));
        SaveWriter.Job first = new SaveWriter.Job(fresh, 0, clean.data(), clean.history(), clean.map());
        boolean firstWhole = quiet(first::write).whole();
        boolean firstRaw = rawHistoryKept(files, 0, history) && rawOriginalCount(files) == 1;
        boolean firstOrigins = nativeOriginalsExact(files, Map.of(), Map.of(0, first.data()),
                originSource == null ? Map.of() : Map.of(0, first), inherited);
        boolean firstBackup = noBackupBundle(files, 0), firstPair = savedPairTokenMatches(files, 0);
        if (!(firstWhole && firstRaw && firstOrigins && firstBackup && firstPair))
            System.out.println("     fresh writer first: whole=" + firstWhole + ", raw bytes/count=" + firstRaw
                    + ", origin duty=" + firstOrigins + ", no backup=" + firstBackup + ", pair=" + firstPair);
        check(label + " first write through a fresh GameFiles preserves the exact raw history beside the slot before replacement",
                firstWhole && firstRaw && firstOrigins && firstBackup && firstPair);
        if (originSource != null) {
            check(label + " first publication and actual reopen retain every submitted figure, full history, map and loaded cutoff",
                    freshWriterPair(files, first, loaded, inherited));
            check(label + " first publication and reopen leave every source pair and original byte unchanged",
                    originSourceUnchanged(originSource, sourceBytes, sourceOriginals));
        }
        Map<Path, String> firstOriginals = originalHashes(files);
        GameFiles another = new GameFiles(files.getDirectory(), files.getDirectory().resolveSibling("no-legacy"));
        SaveWriter.Job second = new SaveWriter.Job(another, 0, clean.data(), clean.history(), clean.map());
        boolean secondWhole = quiet(second::write).whole();
        boolean secondRaw = rawHistoryKept(files, 0, history) && rawOriginalCount(files) == 1;
        boolean immutableOriginals = firstOriginals.equals(originalHashes(files));
        boolean secondOrigins = nativeOriginalsExact(files, Map.of(), Map.of(0, second.data()),
                originSource == null ? Map.of() : Map.of(0, second), inherited);
        boolean secondPair = !first.data().getSavePairToken().equals(second.data().getSavePairToken()) && savedPairTokenMatches(files, 0);
        if (!(secondWhole && secondRaw && immutableOriginals && secondOrigins && secondPair))
            System.out.println("     fresh writer later: whole=" + secondWhole + ", raw bytes/count=" + secondRaw
                    + ", immutable originals=" + immutableOriginals + ", origin duty=" + secondOrigins + ", new pair=" + secondPair);
        check(label + " later writes through another fresh instance keep the one immutable raw history archive",
                secondWhole && secondRaw && immutableOriginals && secondOrigins && secondPair);
        if (originSource != null) {
            check(label + " later publication and actual reopen retain every submitted figure, full history, map and loaded cutoff",
                    freshWriterPair(files, second, loaded, inherited)
                            && first.data().getTimelineId().equals(second.data().getTimelineId())
                            && first.data().getTimelineAncestors().equals(second.data().getTimelineAncestors()));
            check(label + " later publication and reopen keep source bytes and the one destination raw archive immutable",
                    originSourceUnchanged(originSource, sourceBytes, sourceOriginals)
                            && firstOriginals.equals(originalHashes(files))
                            && rawHistoryKept(files, 0, history) && rawOriginalCount(files) == 1);
        }
    }

    private record OriginWitness(SavedHistory.Reference reference, byte[] bytes) {
        boolean covers(SavedTimeline.Origin origin, SaveWriter.Job incoming) throws Exception {
            if (origin == null || origin.inMemory() || !origin.materialized() || incoming.data().writeSession().loaded == null
                    || !origin.snapshotHash.equals(reference.hash) || !origin.snapshotHash.equals(hash(bytes))
                    || !exactFile(reference.path, bytes) || !reference.metadata.endsAt(origin.throughMonth)
                    || !java.util.Objects.equals(origin.cityId, reference.metadata.cityId)
                    || !java.util.Objects.equals(origin.timelineId, reference.metadata.timelineId)) return false;
            origin.resolved(reference, incoming.data());
            return origin.snapshotHash.equals(nativeHistoryHash(reference.load()))
                    && new SavedHistory.Coverage(SavedTimeline.context(incoming.data()), incoming.history(),
                            incoming.data().writeSession().loaded).covers(reference);
        }
    }

    private static boolean originSourceUnchanged(GameFiles source, Map<Path, byte[]> bytes, Map<Path, String> originals) throws Exception {
        if (!originals.equals(originalHashes(source))) return false;
        for (var entry : bytes.entrySet()) if (!exactFile(entry.getKey(), entry.getValue())) return false;
        return true;
    }

    /** Compare the complete payload; independently prove each write/load metadata adjustment. */
    private static boolean freshWriterPair(GameFiles files, SaveWriter.Job submitted, SavedTimeline.Loaded parent,
                                           Map<String, OriginWitness> inherited) throws Exception {
        var gson = new com.google.gson.Gson();
        byte[] cityBytes = Files.readAllBytes(files.saveFile(0)), historyBytes = Files.readAllBytes(files.historyFile(0));
        byte[] mapBytes = Files.readAllBytes(files.mapFile(0));
        DataSave city = gson.fromJson(new String(cityBytes, StandardCharsets.UTF_8), DataSave.class);
        HistorySave history = gson.fromJson(new String(historyBytes, StandardCharsets.UTF_8), HistorySave.class);
        boolean payload = object(cityBytes).equals(gson.toJsonTree(submitted.data()))
                && nativeHistoryHash(history).equals(nativeHistoryHash(submitted.history())) && Arrays.equals(mapBytes, submitted.map());
        boolean identity = parent != null && parent.equals(submitted.data().writeSession().loaded)
                && SaveFileCheck.loadedChild(parent, city) && SavedTimeline.context(city).equals(SavedTimeline.context(submitted.data()))
                && SavedHistory.owned(city, history) && city.getSavePairToken() != null
                && city.getSavePairToken().equals(history.getSavePairToken())
                && city.getTimelineAncestors().equals(history.getTimelineAncestors())
                && history.writeProblem(city.getMonth()) == null && history.endsAt(city.getMonth())
                && !SavedHistory.aheadOf(city.getMonth(), history);
        Game reopened = new Game(new GameFiles(files.getDirectory(), files.getDirectory().resolveSibling("no-legacy")));
        quiet(() -> { reopened.loadGameSave(0); return null; });
        DataSave read = reopened.prepareSaveForChecks(0, city.getSlotName()).data();
        SavedTimeline.Origin origin = city.getHistoryOrigin(), readOrigin = read.getHistoryOrigin();
        boolean retained = gson.toJson(origin).equals(gson.toJson(readOrigin))
                && (readOrigin == null || readOrigin.materialized() && readOrigin.snapshotHash.equals(nativeHistoryHash(readOrigin.load())));
        OriginWitness witness = origin == null ? null : inherited.get(origin.snapshotHash);
        boolean redundantCleared = origin != null && readOrigin == null && witness != null
                && witness.covers(submitted.data().getHistoryOrigin(), submitted);
        JsonObject readPayload = gson.toJsonTree(read).getAsJsonObject(), expected = object(cityBytes);
        // Snapshot creation gives the check's Job a new timestamp/token; the physical load context is proved below.
        readPayload.add("savedAt", expected.get("savedAt")); readPayload.add("savePairToken", expected.get("savePairToken"));
        if (redundantCleared) readPayload.add("historyOrigin", expected.get("historyOrigin"));
        SavedTimeline.Loaded loaded = read.writeSession().loaded;
        boolean reload = reopened.getLoadFailure() == null && expected.equals(readPayload) && (retained || redundantCleared)
                && SavedTimeline.context(city).equals(SavedTimeline.context(reopened.liveSaveForChecks()))
                && loaded != null && loaded.city().equals(SavedTimeline.context(city)) && loaded.cityHash().equals(hash(cityBytes))
                && nativeHistoryHash(history).equals(nativeHistoryHash(reopened.getHistorySave()))
                && Arrays.equals(mapBytes, quiet(() -> reopened.getCityMap().writeSidecar(reopened.getMonth())));
        boolean unchanged = exactFile(files.saveFile(0), cityBytes) && exactFile(files.historyFile(0), historyBytes)
                && exactFile(files.mapFile(0), mapBytes);
        if (!(payload && identity && reload && unchanged))
            System.out.println("     fresh writer pair: submitted payload=" + payload + ", loaded child/cutoff=" + identity
                    + ", actual reopen=" + reload + ", retained origin=" + retained + ", proved redundant origin=" + redundantCleared
                    + ", read-only bytes=" + unchanged + ", full city=" + expected.equals(readPayload)
                    + ", owner/token/context=" + SavedTimeline.context(city).equals(SavedTimeline.context(reopened.liveSaveForChecks()))
                    + ", full history=" + nativeHistoryHash(history).equals(nativeHistoryHash(reopened.getHistorySave()))
                    + ", load failure=" + reopened.getLoadFailure());
        return payload && identity && reload && unchanged;
    }

    private static boolean rawHistoryKept(GameFiles files, int slot, byte[] history) throws Exception {
        String expected = hash(history);
        Path path = files.historyFile(slot).resolveSibling(files.historyFile(slot).getFileName()
                + ".unreadable-history." + expected + ".original");
        Path converted = GameFiles.conversionOriginal(files.historyFile(slot), SaveConversions.currentFormat(), expected);
        for (Path original : List.of(path, converted))
            if (Files.isRegularFile(original, java.nio.file.LinkOption.NOFOLLOW_LINKS)
                    && expected.equals(fileHash(original)) && Arrays.equals(history, Files.readAllBytes(original))) return true;
        return false;
    }

    private static boolean freshOwnPoint(Game city) {
        HistorySave own = new HistorySave(); own.recordMonth(city);
        return city.getHistorySave().getMonth().equals(List.of(city.getMonth()))
                && !city.getHistorySave().isUntrusted() && city.getHistorySave().getTradeByPartner().isEmpty()
                && city.getHistorySave().getCityId() != null && recordsOwnMonth(city, own);
    }

    private static Path backupOf(Path path) { return path.resolveSibling(path.getFileName() + ".bak"); }

    /** A failed backup premise must fail its assertion, not hide every later regression behind a missing-file exception. */
    private static boolean exactFile(Path path, byte[] expected) {
        try { return Files.isRegularFile(path) && Arrays.equals(expected, Files.readAllBytes(path)); }
        catch (IOException unreadable) { return false; }
    }

    private static boolean backupJsonEquals(Path file, com.google.gson.JsonElement expected) {
        Path backup = backupOf(file);
        try { return Files.isRegularFile(backup) && object(Files.readAllBytes(backup)).equals(expected); }
        catch (IOException | RuntimeException unreadable) { return false; }
    }

    private static boolean noBackupBundle(GameFiles files, int slot) {
        return Files.notExists(backupOf(files.saveFile(slot))) && Files.notExists(backupOf(files.historyFile(slot)))
                && Files.notExists(backupOf(files.mapFile(slot)));
    }

    private static boolean coherentBackupHistory(GameFiles files, int slot, String expectedDigest) throws Exception {
        Path city = backupOf(files.saveFile(slot)), history = backupOf(files.historyFile(slot));
        if (!Files.isRegularFile(city) || !Files.isRegularFile(history)) return false;
        try {
            DataSave saved = new com.google.gson.Gson().fromJson(Files.readString(city), DataSave.class);
            HistorySave graphs = new com.google.gson.Gson().fromJson(Files.readString(history), HistorySave.class);
            return saved.getSavePairToken() != null && saved.getSavePairToken().equals(graphs.getSavePairToken())
                    && java.util.Objects.equals(saved.getCityId(), graphs.getCityId())
                    && java.util.Objects.equals(saved.getTimelineId(), graphs.getTimelineId())
                    && saved.getTimelineAncestors().equals(graphs.getTimelineAncestors())
                    && graphs.writeProblem(saved.getMonth()) == null && graphs.endsAt(saved.getMonth())
                    && expectedDigest.equals(historyDigest(graphs));
        } catch (IOException | RuntimeException unreadable) { return false; }
    }

    private static boolean hasFutureHistory(Game city) {
        return city.getHistorySave().getMonth().stream().anyMatch(m -> m > city.getMonth());
    }

    private static boolean strictlyOrdered(HistorySave history) {
        List<Integer> months = history.getMonth();
        for (int i = 1; i < months.size(); i++) if (months.get(i) <= months.get(i - 1)) return false;
        return true;
    }

    private static boolean strictlyOrdered(JsonObject history) {
        var months = history.getAsJsonArray("month");
        if (months == null) return false;
        for (int i = 1; i < months.size(); i++) if (months.get(i).getAsInt() <= months.get(i - 1).getAsInt()) return false;
        return true;
    }

    private static boolean autosaveWarning(Game city) {
        Alerts.Reading alert = Alerts.measure(city).stream().filter(r -> r.kind() == Alerts.Kind.AUTOSAVE).findFirst().orElse(null);
        return !liveAutosaveWords(city).isEmpty() && alert != null && alert.holds() && alert.bad();
    }

    /** Pair metadata belongs to each write, including two Jobs given the very same deferred snapshot. */
    private static void pairIdentityChecks(Game city, byte[] save, byte[] history) throws Exception {
        var gson = new GsonBuilder().create();
        GameFiles files = GameFiles.scratch("SAVE1-pair-identity");
        quiet(city::getCityMap);
        SaveWriter.Job source = city.prepareSaveForChecks(10, "SAVE1 pair source");
        String cityId = source.data().getCityId();
        check("native founding, eager snapshots, lazy snapshots and slim reads retain one nonempty stable city identity",
                cityId != null && !cityId.isBlank() && cityId.equals(source.history().getCityId())
                        && cityId.equals(source.history().snapshot().getCityId())
                        && cityId.equals(source.history().snapshotLater().get().getCityId())
                        && cityId.equals(source.history().slim(Set.of("cash")).getCityId())
                        && cityId.equals(HistorySave.readKept(new java.io.StringReader(gson.toJson(source.history())), Set.of("cash")).getCityId()));
        String sourceData = gson.toJson(source.data()), sourceHistory = gson.toJson(source.history());
        SaveWriter.Job first = new SaveWriter.Job(files, 10, source.data(), source.history(), source.map());
        String firstData = gson.toJson(first.data()), firstHistory = gson.toJson(first.history());
        SaveWriter.Job second = new SaveWriter.Job(files, 10, source.data(), source.history(), source.map());
        check("each eager Job owns a fresh nonempty token shared by only its own city and history",
                jobPairMatches(first) && jobPairMatches(second) && jobPairMatches(source)
                        && !first.data().getSavePairToken().equals(second.data().getSavePairToken())
                        && !first.data().getSavePairToken().equals(source.data().getSavePairToken()));
        check("separate eager and deferred Jobs preserve the founding identity independently of their pair UUIDs",
                cityId.equals(first.data().getCityId()) && cityId.equals(first.history().getCityId())
                        && cityId.equals(second.data().getCityId()) && cityId.equals(second.history().getCityId()));
        check("a second eager Job never mutates its input DTOs or the first submitted payload",
                sourceData.equals(gson.toJson(source.data())) && sourceHistory.equals(gson.toJson(source.history()))
                        && firstData.equals(gson.toJson(first.data())) && firstHistory.equals(gson.toJson(first.history())));
        source.data().stamp(GameVersion.VERSION, GameVersion.SAVE_FORMAT, 1234567);
        source.history().setSavePairToken("SAVE1 source restamped after the Jobs own their copies");
        check("later source stamping cannot alter either eager Job's city or history",
                firstData.equals(gson.toJson(first.data())) && firstHistory.equals(gson.toJson(first.history()))
                        && jobPairMatches(second));
        HistorySave liveHistory = city.getHistorySave().snapshot();
        String originalToken = liveHistory.getSavePairToken();
        HistorySave.Later shared = liveHistory.snapshotLater();
        SaveWriter.Job lazyFirst = new SaveWriter.Job(files, 10, source.data(), shared, source.map());
        String lazyData = gson.toJson(lazyFirst.data()), lazyHistory = gson.toJson(lazyFirst.history());
        String deferredInput = gson.toJson(shared.get());
        SaveWriter.Job lazySecond = new SaveWriter.Job(files, 10, source.data(), shared, source.map());
        check("two Jobs sharing one Later own independent paired histories without changing that Later's metadata",
                jobPairMatches(lazyFirst) && jobPairMatches(lazySecond)
                        && lazyFirst.history() != lazySecond.history() && lazyFirst.history() != shared.get()
                        && !lazyFirst.data().getSavePairToken().equals(lazySecond.data().getSavePairToken())
                        && deferredInput.equals(gson.toJson(shared.get()))
                        && java.util.Objects.equals(originalToken, shared.get().getSavePairToken())
                        && lazyData.equals(gson.toJson(lazyFirst.data())) && lazyHistory.equals(gson.toJson(lazyFirst.history())));
        HistorySave.Later beforeStamp = liveHistory.snapshotLater();
        SaveWriter.Job lazyBeforeStamp = new SaveWriter.Job(files, 10, source.data(), beforeStamp, source.map());
        liveHistory.setSavePairToken("SAVE1 live metadata changes after lazy capture");
        source.data().stamp(GameVersion.VERSION, GameVersion.SAVE_FORMAT, 7654321);
        check("history and city source stamping settles older lazy inputs and leaves every owned Job unchanged",
                java.util.Objects.equals(originalToken, beforeStamp.get().getSavePairToken()) && jobPairMatches(lazyBeforeStamp)
                        && deferredInput.equals(gson.toJson(shared.get())) && lazyData.equals(gson.toJson(lazyFirst.data()))
                        && lazyHistory.equals(gson.toJson(lazyFirst.history())) && jobPairMatches(lazySecond));
        check("a paired write persists its exact owned token into both real files", quiet(first::write).whole()
                && savedPairTokenMatches(files, 10)
                && first.data().getSavePairToken().equals(object(Files.readAllBytes(files.saveFile(10))).get("savePairToken").getAsString()));
        Map<Path, String> writtenOriginals = originalHashes(files);
        Game matched = new Game(files);
        withReadOnlySource(files, () -> { quiet(() -> { matched.loadGameSave(10); return null; }); });
        check("a complete native pair round-trips every city figure and owned history under read-only protection",
                matched.getLoadFailure() == null && figures(city).equals(figures(matched))
                        && cityId.equals(matched.getHistorySave().getCityId())
                        && historyDigest(first.history()).equals(historyDigest(matched.getHistorySave()))
                        && writtenOriginals.equals(originalHashes(files)) && rawOriginalCount(files) == 0
                        && nativeOriginalsExact(files, Map.of(10, first.data())));
        String firstToken = first.data().getSavePairToken();
        check("a second real write uses a different matched token and retains both exact prior file backups",
                quiet(second::write).whole() && savedPairTokenMatches(files, 10)
                        && !firstToken.equals(object(Files.readAllBytes(files.saveFile(10))).get("savePairToken").getAsString())
                        && backupJsonEquals(files.saveFile(10), gson.toJsonTree(first.data()))
                        && backupJsonEquals(files.historyFile(10), gson.toJsonTree(first.history())));
        byte[] map = source.map();
        for (String fault : List.of("different token", "missing city token", "missing history token", "duplicate axis", "decreasing axis")) {
            GameFiles control = GameFiles.scratch("SAVE1-pair-" + fault.replace(' ', '-'));
            Files.createDirectories(control.savesDirectory());
            JsonObject alteredSave = object(save), alteredHistory = object(history);
            if (fault.equals("different token")) alteredSave.addProperty("savePairToken", "SAVE1 unrelated real-write identity");
            if (fault.equals("missing city token")) alteredSave.remove("savePairToken");
            if (fault.equals("missing history token")) alteredHistory.remove("savePairToken");
            // These negative controls deliberately have neither an exact pair nor a separately bound native origin.
            alteredSave.remove("historyOrigin");
            var axis = alteredHistory.getAsJsonArray("month");
            if (fault.equals("duplicate axis")) axis.set(1, axis.get(0));
            if (fault.equals("decreasing axis")) { var older = axis.get(1); axis.set(1, axis.get(2)); axis.set(2, older); }
            byte[] cityBytes = bytes(alteredSave), historyBytes = bytes(alteredHistory);
            Files.write(control.saveFile(0), cityBytes); Files.write(control.historyFile(0), historyBytes); Files.write(control.mapFile(0), map);
            Game loaded = new Game(control);
            withReadOnlySource(control, 0, () -> { quiet(() -> { loaded.loadGameSave(0); return null; }); });
            boolean malformed = fault.equals("duplicate axis") || fault.equals("decreasing axis");
            check(fault + " retains its warning and own current point while unproven complete graphs stay separately reachable", loaded.getLoadFailure() == null
                    && lastHistoryMonth(alteredHistory) == loaded.getMonth() && !loaded.getHistorySave().isUntrusted() && autosaveWarning(loaded)
                    && freshOwnPoint(loaded) && loaded.getInbox().live("saved-history-unavailable") != null
                    && (malformed || r15EarlierDigests(loaded).contains(historyDigest(gson.fromJson(new String(historyBytes, StandardCharsets.UTF_8), HistorySave.class))))
                    && originalCount(control) == 0
                    && Arrays.equals(cityBytes, Files.readAllBytes(control.saveFile(0)))
                    && Arrays.equals(historyBytes, Files.readAllBytes(control.historyFile(0)))
                    && Arrays.equals(map, Files.readAllBytes(control.mapFile(0))));
            HistorySave accepted = loaded.getHistorySave().snapshot();
            quiet(() -> { loaded.saveForQuit(); return null; });
            check(fault + " repairs only by a whole Quit pair, without claiming an unmatched predecessor as a coherent backup", loaded.getLastSaveResult() != null
                    && loaded.getLastSaveResult().whole() && savedPairTokenMatches(control, 0) && liveAutosaveWords(loaded).isEmpty()
                    && Files.notExists(backupOf(control.saveFile(0))) && Files.notExists(backupOf(control.historyFile(0)))
                    && Files.notExists(backupOf(control.mapFile(0)))
                    && historyDigest(accepted).equals(historyDigest(loaded.getHistorySave()))
                    && historyDigest(accepted).equals(historyDigest(gson.fromJson(Files.readString(control.historyFile(0)), HistorySave.class)))
                    && (malformed ? rawHistoryKept(control, 0, historyBytes) : r15BytesReachable(control, historyBytes)));
            if (!malformed && loaded.getLastSaveResult() != null && loaded.getLastSaveResult().whole()) {
                Game reopened = new Game(control);
                quiet(() -> { reopened.loadGameSave(0); return null; });
                check(fault + " reopens every accepted own row and separately offers every original unproven observation",
                        reopened.getLoadFailure() == null && historyDigest(accepted).equals(historyDigest(reopened.getHistorySave()))
                                && r15EarlierDigests(reopened).contains(historyDigest(gson.fromJson(new String(historyBytes, StandardCharsets.UTF_8), HistorySave.class))));
            }
        }
        byte[] trailing = (new String(history, StandardCharsets.UTF_8) + "\nSAVE1 trailing garbage after a valid owned history").getBytes(StandardCharsets.UTF_8);
        GameFiles garbage = conversionSource("SAVE1-owned-history-trailing-garbage", save, trailing, source.map());
        Game recovered = new Game(garbage);
        withReadOnlySource(garbage, () -> { quiet(() -> { recovered.loadGameSave(10); return null; }); });
        check("owned history with trailing garbage is rejected intact under read-only load and seeds one actual own point",
                recovered.getLoadFailure() == null && freshOwnPoint(recovered) && sameSourceBytes(garbage, save, trailing, source.map())
                        && originalCount(garbage) == 0);
        freshWriterHistoryChecks("trailing-garbage", save, trailing, source.map(), recovered.prepareSaveForChecks(0, "SAVE1 trailing garbage repaired"));
        // The source above was intentionally restamped; only this actually completed Job is an exact repair pair.
        publicHistoryRepairChecks(second);
        Path recordingFolder = files.recordingsDirectory().resolve("SAVE1-history-trust");
        SaveWriter.Task healthyRecording = Recording.historyTask(files, recordingFolder, first.history());
        check("recording trust fixture begins with actual healthy written history", quiet(healthyRecording::write).ok);
        byte[] recorded = Files.readAllBytes(healthyRecording.target());
        HistorySave untrusted = first.history().snapshot();
        untrusted.trustLoadedPair(false);
        GameFiles.Result refused = quiet(() -> Recording.historyTask(files, recordingFolder, untrusted).write());
        check("recording history refuses an untrusted snapshot and retains exact existing bytes without a backup",
                !refused.ok && Arrays.equals(recorded, Files.readAllBytes(healthyRecording.target()))
                        && Files.notExists(backupOf(healthyRecording.target())));
    }

    private static boolean jobPairMatches(SaveWriter.Job job) {
        String token = job.data().getSavePairToken();
        return token != null && !token.isBlank() && token.equals(job.history().getSavePairToken());
    }

    /** A public repair drops only its superseded history digest; an accepted conversion still owes its old input. */
    private static void publicHistoryRepairChecks(SaveWriter.Job source) throws Exception {
        var gson = new GsonBuilder().create();
        byte[] save = gson.toJson(source.data()).getBytes(StandardCharsets.UTF_8);
        byte[] history = gson.toJson(source.history()).getBytes(StandardCharsets.UTF_8);
        byte[] damaged = "{SAVE1 public history repair before any write".getBytes(StandardCharsets.UTF_8);
        JsonObject unproven = object(history);
        unproven.remove("cityId"); unproven.remove("savePairToken");
        for (boolean converted : List.of(false, true)) {
            // Old-format conversion must parse its input; a valid unproven history is the accepted-conversion case.
            byte[] originalHistory = converted ? bytes(unproven) : damaged;
            GameFiles files = conversionSource("SAVE1-public-own-repair-" + converted, save, originalHistory, source.map());
            int from = GameVersion.SAVE_FORMAT;
            SaveConversions.HeaderStep header = new SaveConversions.HeaderStep(Set.of(), metadata -> { });
            try (var ignored = converted ? SaveConversions.testing(from, from + 1, Map.of(from, (s, h) -> { }), Map.of(from, header)) : null) {
                Game city = new Game(files);
                quiet(() -> { city.loadGameSave(10); return null; });
                check((converted ? "converted" : "native") + " public repair starts with one own point and an untouched unsafe source",
                        city.getLoadFailure() == null && freshOwnPoint(city) && originalCount(files) == 0
                                && sameSourceBytes(files, save, originalHistory, source.map()));
                Files.write(files.historyFile(10), history);
                quiet(() -> { city.loadHistory(10); return null; });
                check((converted ? "converted" : "native") + " public own-history repair restores every series but does not certify the whole pair",
                        historyDigest(source.history()).equals(historyDigest(city.getHistorySave()))
                                && city.getInbox().live("saved-history") != null && originalCount(files) == 0);
                GameFiles.Result result = quiet(() -> city.prepareSaveForChecks(10, "SAVE1 after public history repair").write());
                check(converted ? "public history repair retains the unpreserved conversion guard for its changed original input"
                                : "public own-history repair supersedes the damaged digest and permits the actual whole write",
                        converted ? !result.ok && result.error != null && result.error.contains("save input changed before preserving")
                                && Arrays.equals(save, Files.readAllBytes(files.saveFile(10)))
                                && Arrays.equals(history, Files.readAllBytes(files.historyFile(10)))
                                : result.whole() && savedPairTokenMatches(files, 10)
                                && exactFile(backupOf(files.saveFile(10)), save)
                                && exactFile(backupOf(files.historyFile(10)), history)
                                && exactFile(backupOf(files.mapFile(10)), source.map())
                                && object(Files.readAllBytes(backupOf(files.saveFile(10)))).get("savePairToken")
                                        .equals(object(Files.readAllBytes(backupOf(files.historyFile(10)))).get("savePairToken"))
                                && historyDigest(source.history()).equals(historyDigest(gson.fromJson(
                                        Files.readString(files.historyFile(10)), HistorySave.class))));
                if (!converted && result.whole()) {
                    Game reopened = new Game(files);
                    quiet(() -> { reopened.loadGameSave(10); return null; });
                    check("public own-history repair reopens every exact observation with its exact coherent repaired predecessor retained",
                            reopened.getLoadFailure() == null && figures(city).equals(figures(reopened))
                                    && historyDigest(source.history()).equals(historyDigest(reopened.getHistorySave())));
                }
            }
        }
    }

    private static boolean savedPairTokenMatches(GameFiles files, int slot) throws IOException {
        var city = object(Files.readAllBytes(files.saveFile(slot))).get("savePairToken");
        var history = object(Files.readAllBytes(files.historyFile(slot))).get("savePairToken");
        return city != null && !city.isJsonNull() && !city.getAsString().isBlank() && city.equals(history);
    }

    /** Ownership and proof of a whole write are separate, including in legacy byte shapes. */
    private static void legacyPairControl(String label, byte[] save, byte[] history, byte[] map, boolean failed) throws Exception {
        for (boolean ownerPresent : List.of(false, true)) {
        GameFiles files = GameFiles.scratch("SAVE1-legacy-pair-" + label.replace(' ', '-'));
        Files.createDirectories(files.savesDirectory());
        JsonObject oldSave = object(save), oldHistory = object(history);
        oldSave.remove("savePairToken"); oldHistory.remove("savePairToken");
        oldSave.remove("historyOrigin");
        // This legacy shape predates pair and branch proof; a retained modern ancestor would legitimately prove a prefix.
        for (JsonObject old : List.of(oldSave, oldHistory)) {
            old.remove("timelineId"); old.remove("timelineAncestors");
        }
        if (!ownerPresent) {
            for (JsonObject old : List.of(oldSave, oldHistory))
                for (String field : List.of("cityId", "timelineId", "timelineAncestors", "historyOrigin")) old.remove(field);
            // This control represents a pre-context build, which could not have recorded the stripped founding identity.
            if (oldSave.has("notices")) for (var entry : oldSave.getAsJsonArray("notices"))
                entry.getAsJsonObject().remove("saveContext");
        }
        check("legacy tokenless " + label + (ownerPresent ? " same-ID" : " unmarked") + " premise has no pair token, timeline or ancestor proof",
                List.of(oldSave, oldHistory).stream().allMatch(old -> !old.has("savePairToken") && !old.has("timelineId") && !old.has("timelineAncestors"))
                        && (ownerPresent ? oldSave.has("cityId") && oldSave.get("cityId").equals(oldHistory.get("cityId"))
                                : !oldSave.has("cityId") && !oldHistory.has("cityId")));
        byte[] cityBytes = bytes(oldSave), historyBytes = bytes(oldHistory);
        Files.write(files.saveFile(0), cityBytes); Files.write(files.historyFile(0), historyBytes); Files.write(files.mapFile(0), map);
        Game loaded = new Game(files);
        withReadOnlySource(files, 0, () -> { quiet(() -> { loaded.loadGameSave(0); return null; }); });
        boolean honestUnmarked = !ownerPresent && !failed;
        HistorySave sourceHistory = new com.google.gson.Gson().fromJson(new String(historyBytes, StandardCharsets.UTF_8), HistorySave.class);
        check("legacy tokenless " + label + (ownerPresent ? " same-ID unproven" : " unmarked")
                + (honestUnmarked ? " honest pair adopts all graphs without a false warning" : " failed or unproven pair retains its warning")
                + " without changing any input byte", loaded.getLoadFailure() == null
                && loaded.getHistorySave().getSavePairToken() == null && !loaded.getHistorySave().isUntrusted()
                && autosaveWarning(loaded) != honestUnmarked && originalCount(files) == 0
                && (honestUnmarked ? historyDigest(sourceHistory).equals(historyDigest(loaded.getHistorySave()))
                        : freshOwnPoint(loaded) && loaded.getInbox().live("saved-history-unavailable") != null
                                && r15EarlierDigests(loaded).contains(historyDigest(sourceHistory)))
                && loaded.getMonth() == oldSave.get("month").getAsInt()
                && Double.compare(loaded.getCash(), oldSave.get("cash").getAsDouble()) == 0
                && Arrays.equals(cityBytes, Files.readAllBytes(files.saveFile(0)))
                && Arrays.equals(historyBytes, Files.readAllBytes(files.historyFile(0)))
                && Arrays.equals(map, Files.readAllBytes(files.mapFile(0))));
        }
    }

    /** A numbered pair's own mismatch must coexist with the autosave warnings carried in its saved city. */
    private static void numberedPairReopenChecks(Game numberedCity, GameFiles files, String matchedAutosaveWords) throws Exception {
        byte[] numberedSave = Files.readAllBytes(files.saveFile(10));
        byte[] numberedHistory = Files.readAllBytes(files.historyFile(10));
        List<Path> autosaveBundle = List.of(files.saveFile(0), files.historyFile(0), files.mapFile(0));
        List<byte[]> autosaveBytes = new ArrayList<>();
        for (Path path : autosaveBundle) autosaveBytes.add(Files.readAllBytes(path));
        JsonObject copiedCity = object(autosaveBytes.get(0));
        int cityMonth = copiedCity.get("month").getAsInt();
        int historyMonth = lastHistoryMonth(object(numberedHistory));
        String copiedAutosaveWords = savedAutosaveWords(files, 0);
        check("numbered mixed-pair fixture copies an actual city month " + cityMonth + " beside history month " + historyMonth,
                cityMonth != historyMonth);
        try {
            Files.write(files.saveFile(10), autosaveBytes.get(0));
            quiet(() -> { numberedCity.loadGame(10); return null; });
            check("initialized numbered mixed-pair load restores its exact date and cash without changing either input",
                    numberedCity.getLoadFailure() == null && numberedCity.getMonth() == cityMonth
                            && Double.compare(numberedCity.getCash(), copiedCity.get("cash").getAsDouble()) == 0
                            && Arrays.equals(autosaveBytes.get(0), Files.readAllBytes(files.saveFile(10)))
                            && Arrays.equals(numberedHistory, Files.readAllBytes(files.historyFile(10))));
            check("numbered mismatch preserves the loaded city's autosave and refused-attempt bodies",
                    numberedCity.getInbox().live("autosave") != null && numberedCity.getInbox().live("autosave-attempt") != null
                            && liveAutosaveWords(numberedCity).equals(copiedAutosaveWords));
            Notice mismatch = numberedCity.getInbox().live("saved-history");
            String words = mismatch == null ? "" : String.join(" ", mismatch.getBody()).toLowerCase(java.util.Locale.ROOT);
            check("numbered mixed pair has one factual saved-history notice routed to Autosaves",
                    mismatch != null && numberedCity.getInbox().all().stream()
                            .filter(n -> !n.isResolved() && n.getKey().equals("saved-history")).count() == 1
                            && words.contains(GameFiles.slotLabel(10).toLowerCase(java.util.Locale.ROOT))
                            && savedPairWords(words, cityMonth, historyMonth) && noHistoryBackupClaim(words)
                            && Alerts.kindsOf("saved-history").contains(Alerts.Kind.AUTOSAVE));
            Alerts.Reading alert = Alerts.measure(numberedCity).stream().filter(r -> r.kind() == Alerts.Kind.AUTOSAVE).findFirst().orElse(null);
            String detail = alert == null ? "" : String.join(" ", alert.said()).toLowerCase(java.util.Locale.ROOT);
            check("numbered mixed-pair AUTOSAVE detail includes the actual loaded city and history months",
                    alert != null && alert.holds() && alert.bad() && savedPairWords(detail, cityMonth, historyMonth)
                            && detail.contains(GameFiles.slotLabel(10).toLowerCase(java.util.Locale.ROOT)));
            Files.write(files.saveFile(10), numberedSave);
            quiet(() -> { numberedCity.loadGame(10); return null; });
            check("initialized matched numbered reload clears saved-history while preserving its slot-zero warnings",
                    numberedCity.getLoadFailure() == null && numberedCity.getInbox().live("saved-history") == null
                            && liveAutosaveWords(numberedCity).equals(matchedAutosaveWords)
                            && Arrays.equals(numberedSave, Files.readAllBytes(files.saveFile(10)))
                            && Arrays.equals(numberedHistory, Files.readAllBytes(files.historyFile(10))));
        } finally { Files.write(files.saveFile(10), numberedSave); }
        boolean autosaveUnchanged = true;
        for (int i = 0; i < autosaveBundle.size(); i++) autosaveUnchanged &= Arrays.equals(autosaveBytes.get(i), Files.readAllBytes(autosaveBundle.get(i)));
        check("numbered mixed and matched initialized loads leave every source autosave byte unchanged", autosaveUnchanged);
    }

    /** A whole retry must stay repaired when Quit and Resume run before another monthly autosave. */
    private static void wholeAutosaveReopenChecks(Game city, GameFiles files) throws Exception {
        SaveWriter writer = SaveWriter.shared();
        SaveWriter.Job retry;
        var gson = new GsonBuilder().create();
        JsonObject queuedData;
        List<Path> bundle = List.of(files.saveFile(0), files.historyFile(0), files.mapFile(0));
        List<byte[]> before = new ArrayList<>();
        for (Path path : bundle) before.add(Files.readAllBytes(path));
        DataSave priorCity = gson.fromJson(new String(before.get(0), StandardCharsets.UTF_8), DataSave.class);
        SavedTimeline.Context priorContext = SavedTimeline.context(priorCity);
        SavedGenerations.AcceptedHistory pending = new SavedGenerations(files.getDirectory(), true)
                .acceptedPendingHistory(files.saveFile(0), priorContext, hash(before.get(0)));
        List<byte[]> priorBundle = new ArrayList<>(before);
        boolean priorProven = pending != null;
        if (pending != null) {
            priorBundle.set(1, Files.readAllBytes(pending.path()));
            HistorySave graphs = gson.fromJson(new String(priorBundle.get(1), StandardCharsets.UTF_8), HistorySave.class);
            priorProven = priorCity.getSavePairToken() != null && priorCity.getSavePairToken().equals(graphs.getSavePairToken())
                    && graphs.endsAt(priorCity.getMonth()) && graphs.writeProblem(priorCity.getMonth()) == null
                    && historyDigest(city.getHistorySave().cutAt(priorCity.getMonth())).equals(historyDigest(graphs));
        }
        check("whole retry fixture has the prior city's exact complete observations in its actual durable pending proof", priorProven);
        replacedBeforeResultDrainChecks(priorBundle);
        String outstanding = liveAutosaveWords(city);
        String queuedInbox = gson.toJson(city.getInbox().all());
        writer.hold();
        try {
            quiet(() -> { city.autosave("SAVE1 retry lands whole"); return null; });
            check("queued whole retry leaves its live mismatch and refused-attempt notices unresolved until the writer finishes",
                    outstanding.contains("different months") && outstanding.contains("changed no files")
                            && liveAutosaveWords(city).equals(outstanding));
            // Read the exact job submitted by public autosave, rather than a second fill at the same month.
            synchronized (writer) {
                var waitingField = SaveWriter.class.getDeclaredField("waiting");
                waitingField.setAccessible(true);
                Object waiting = ((Map<?, ?>) waitingField.get(writer)).get(files.saveFile(0));
                var jobField = waiting.getClass().getDeclaredField("job");
                jobField.setAccessible(true);
                retry = (SaveWriter.Job) jobField.get(waiting);
                queuedData = gson.toJsonTree(retry.data()).getAsJsonObject();
            }
        } finally { writer.release(); }
        quiet(() -> { writer.awaitIdle(); return null; });
        check("writer completion leaves its submitted snapshot and live inbox unchanged before the report is drained",
                queuedData.equals(gson.toJsonTree(retry.data())) && queuedInbox.equals(gson.toJson(city.getInbox().all())));
        quiet(() -> { city.awaitSaves(); return null; });
        check("the next whole autosave settles its real writer failure notice", city.getLastSaveResult() != null
                && city.getLastSaveResult().whole() && liveAutosaveWords(city).isEmpty());
        String expectedHistory = historyDigest(retry.history());
        check("whole retry writes its exact submitted Job city, history and map without projecting a future outcome",
                object(Files.readAllBytes(files.saveFile(0))).equals(queuedData)
                        && object(Files.readAllBytes(files.historyFile(0))).equals(gson.toJsonTree(retry.history()))
                        && Arrays.equals(retry.map(), Files.readAllBytes(files.mapFile(0))));
        boolean backups = priorProven;
        for (int i = 0; i < bundle.size(); i++) {
            Path path = bundle.get(i);
            backups &= exactFile(path.resolveSibling(path.getFileName() + ".bak"), priorBundle.get(i));
        }
        check("whole retry keeps the exact coherent prior city, pending history and map backup generation", backups);
        HistorySave displaced = gson.fromJson(new String(before.get(1), StandardCharsets.UTF_8), HistorySave.class);
        check("whole retry retains every displaced physical graph observation in its complete newly paired history",
                retry.history().containsRecordedPrefix(displaced, retry.data().getMonth()));
        Game resumed = new Game(files);
        Game retryReopened = resumed;
        quiet(() -> { retryReopened.loadGameSave(0); return null; });
        check("whole retry reopens its actual city and history without another simulated month", resumed.getLoadFailure() == null
                && resumed.getMonth() == retry.data().getMonth() && resumed.getCash() == retry.data().getCash()
                && historyDigest(resumed.getHistorySave()).equals(expectedHistory));
        check("reopened whole retry has no unresolved autosave failure or refused-attempt notice", liveAutosaveWords(resumed).isEmpty());
        Alerts.Reading alert = Alerts.measure(resumed).stream().filter(r -> r.kind() == Alerts.Kind.AUTOSAVE).findFirst().orElse(null);
        check("reopened whole retry does not raise AUTOSAVE", alert != null && !alert.holds());
        for (int cycle = 0; cycle < 2; cycle++) {
            Game quitting = resumed;
            quiet(() -> { quitting.saveForQuit(); return null; });
            check("quit after whole retry " + cycle + " lands whole and settles its live autosave notices", quitting.getLastSaveResult() != null
                    && quitting.getLastSaveResult().whole() && liveAutosaveWords(quitting).isEmpty());
            resumed = new Game(files);
            Game reopening = resumed;
            quiet(() -> { reopening.loadGameSave(0); return null; });
            check("quit and reopen after whole retry " + cycle + " keeps the same city and history", resumed.getLoadFailure() == null
                    && resumed.getMonth() == retry.data().getMonth() && resumed.getCash() == retry.data().getCash()
                    && historyDigest(resumed.getHistorySave()).equals(expectedHistory));
            check("quit and reopen after whole retry " + cycle + " keeps repaired autosave notices resolved", liveAutosaveWords(resumed).isEmpty());
            alert = Alerts.measure(resumed).stream().filter(r -> r.kind() == Alerts.Kind.AUTOSAVE).findFirst().orElse(null);
            check("quit and reopen after whole retry " + cycle + " does not raise AUTOSAVE", alert != null && !alert.holds());
        }
    }

    /** A successful queued U/U result cannot certify the externally replaced V/U disk pair. */
    private static void replacedBeforeResultDrainChecks(List<byte[]> seed) throws Exception {
        GameFiles files = GameFiles.scratch("SAVE1-replaced-before-result-drain");
        Files.createDirectories(files.savesDirectory());
        Files.write(files.saveFile(0), seed.get(0)); Files.write(files.historyFile(0), seed.get(1));
        Files.write(files.mapFile(0), seed.get(2));
        Game city = new Game(files);
        quiet(() -> { city.loadGameSave(0); return null; });
        String seedGraphs = historyDigest(city.getHistorySave());
        quiet(() -> city.saveGame(0, "SAVE1 coherent pre-drain native seed"));
        check("pre-drain fixture publishes a real coherent complete seed before obstructing its next history install",
                city.getLoadFailure() == null && city.getLastSaveResult() != null && city.getLastSaveResult().whole()
                        && savedPairTokenMatches(files, 0) && seedGraphs.equals(historyDigest(city.getHistorySave())));
        try (HistoryInstallFailureFixture failure = new HistoryInstallFailureFixture(files, 0)) {
            quiet(() -> { failure.queued(city, () -> city.autosave("SAVE1 establish real pre-drain history failure")); return null; });
            check("pre-drain fixture reaches the actual obstructed final history install", failure.attempts() == 1);
        }
        String warning = liveAutosaveWords(city);
        check("pre-drain replacement fixture causes a real history failure with a standing exact mismatch warning",
                city.getLastSaveResult() != null && city.getLastSaveResult().ok && city.getLastSaveResult().historyError != null
                        && autosaveWarning(city) && !warning.isEmpty());
        SaveWriter writer = SaveWriter.shared();
        SaveWriter.Job retry;
        writer.hold();
        try {
            quiet(() -> { city.autosave("SAVE1 queued U pair completes before replacement"); return null; });
            synchronized (writer) {
                var field = SaveWriter.class.getDeclaredField("waiting"); field.setAccessible(true);
                Object waiting = ((Map<?, ?>) field.get(writer)).get(files.saveFile(0));
                var job = waiting.getClass().getDeclaredField("job"); job.setAccessible(true);
                retry = (SaveWriter.Job) job.get(waiting);
            }
        } finally { writer.release(); }
        quiet(() -> { writer.awaitIdle(); return null; });
        byte[] writtenU = Files.readAllBytes(files.saveFile(0));
        byte[] historyU = Files.readAllBytes(files.historyFile(0));
        check("queued U/U job really completes on disk while its successful report remains undrained",
                savedPairTokenMatches(files, 0) && warning.equals(liveAutosaveWords(city))
                        && object(writtenU).get("savePairToken").getAsString().equals(retry.data().getSavePairToken()));
        SaveWriter.Job external = new SaveWriter.Job(files, 0, retry.data(), retry.history(), retry.map());
        GameFiles.Result replacement;
        try (HistoryInstallFailureFixture failure = new HistoryInstallFailureFixture(files, 0)) {
            replacement = quiet(() -> failure.write(external));
            check("external V fixture reaches the actual obstructed final history install", failure.attempts() == 1);
        }
        byte[] writtenV = Files.readAllBytes(files.saveFile(0));
        check("external real V job leaves a demonstrably mismatched V/U pair before U's result drains",
                replacement.ok && replacement.historyError != null && !replacement.whole()
                        && !savedPairTokenMatches(files, 0) && !Arrays.equals(writtenU, writtenV)
                        && Arrays.equals(historyU, Files.readAllBytes(files.historyFile(0))));
        quiet(() -> { city.awaitSaves(); return null; });
        check("draining successful queued U/U result preserves the exact warning for actual external V/U disk bytes",
                city.getLastSaveResult() != null && city.getLastSaveResult().whole()
                        && warning.equals(liveAutosaveWords(city)) && autosaveWarning(city)
                        && Arrays.equals(writtenV, Files.readAllBytes(files.saveFile(0)))
                        && Arrays.equals(historyU, Files.readAllBytes(files.historyFile(0))));
    }

    /** Stop the actual Job at its second file boundary, without killing a process or changing a source by hand. */
    private static void interruptedAutosaveChecks(Game city, byte[] save, byte[] history, byte[] map) throws Exception {
        interruptedAutosaveChecks("native", city, save, history, map, -1);
        int from = GameVersion.SAVE_FORMAT;
        JsonObject legacySave = object(save), legacyHistory = object(history);
        legacySave.add("legacyCash", legacySave.remove("cash"));
        legacyHistory.add("legacyPopulation", legacyHistory.remove("population"));
        boolean[] convertedFutureHistory = { false };
        SaveConversions.Step restore = (s, h) -> {
            if (h != null && lastHistoryMonth(h) > s.get("month").getAsInt()) convertedFutureHistory[0] = true;
            if (s.has("legacyCash")) s.add("cash", s.remove("legacyCash"));
            if (h != null && h.has("legacyPopulation")) h.add("population", h.remove("legacyPopulation"));
        };
        try (var ignored = SaveConversions.testing(from, from + 1, Map.of(from, restore))) {
            interruptedAutosaveChecks("converted", city, bytes(legacySave), bytes(legacyHistory), map, from);
            check("an interrupted autosave never sends a future history through the old city's converter", !convertedFutureHistory[0]);
        }
    }

    private static void interruptedAutosaveChecks(String label, Game city, byte[] save, byte[] history, byte[] map, int from) throws Exception {
        GameFiles files = GameFiles.scratch("SAVE1-interrupted-" + label + "-autosave");
        Files.createDirectories(files.savesDirectory());
        List<Path> bundle = List.of(files.saveFile(0), files.historyFile(0), files.mapFile(0));
        List<byte[]> before = List.of(save, history, map);
        for (int i = 0; i < bundle.size(); i++) Files.write(bundle.get(i), before.get(i));
        Game accepted = new Game(files);
        quiet(() -> { accepted.loadGameSave(0); return null; });
        check(label + " interrupted fixture accepts its exact predecessor without overwriting any source",
                accepted.getLoadFailure() == null && originalCount(files) == 0
                        && Arrays.equals(save, Files.readAllBytes(bundle.get(0)))
                        && Arrays.equals(history, Files.readAllBytes(bundle.get(1)))
                        && Arrays.equals(map, Files.readAllBytes(bundle.get(2))));
        // The submitted sitting really loads the newer accepted payload; the older destination
        // remains the exact predecessor whose city/history split the interruption must expose.
        GameFiles payloadFiles = GameFiles.scratch("SAVE1-interrupted-" + label + "-accepted-payload");
        SaveWriter.Job payload = city.prepareSaveForChecks(0, "SAVE1 interrupted " + label + " payload");
        check(label + " interrupted fixture publishes the actual newer payload without playing another month",
                quiet(() -> r17IndependentPair(payloadFiles, 0, payload).write()).whole());
        SavedHistory.Metadata payloadHistory = SavedHistory.read(payloadFiles.historyFile(0), true);
        Game submittedGame = new Game(payloadFiles);
        quiet(() -> { submittedGame.loadGameSave(0); return null; });
        check(label + " interrupted submitted sitting genuinely loads every accepted city figure and history observation",
                submittedGame.getLoadFailure() == null && figures(city).equals(figures(submittedGame))
                        && historyDigest(payload.history()).equals(historyDigest(submittedGame.getHistorySave())));
        SaveWriter.Job snapshot = submittedGame.prepareSaveForChecks(0, "SAVE1 interrupted " + label);
        if (from >= 0) snapshot.data().stamp(GameVersion.VERSION, from + 1, System.currentTimeMillis());
        SaveWriter.Job submitted = new SaveWriter.Job(files, 0, snapshot.data(), snapshot.history(), snapshot.map());
        var gson = new GsonBuilder().create();
        JsonObject sourceDto = gson.toJsonTree(snapshot.data()).getAsJsonObject();
        JsonObject queued = gson.toJsonTree(submitted.data()).getAsJsonObject();
        SavedTimeline.Context queuedContext = SavedTimeline.context(submitted.data());
        SavedTimeline.Loaded loaded = submitted.ticket().session().loaded;
        check(label + " interrupted Job retains the actual accepted source hash and exact loaded-month anchor",
                loaded != null && loaded.city().month() == submittedGame.getMonth()
                        && loaded.cityHash().equals(fileHash(payloadFiles.saveFile(0))));
        var authorityField = SavedTimeline.Session.class.getDeclaredField("authority");
        authorityField.setAccessible(true);
        Path activeSource = (Path) authorityField.get(submitted.ticket().session());
        Path sourceAuthorityRoot = activeSource == null ? submittedGame.getGameFiles().getDirectory() : activeSource;
        SavedGenerations.Generation sourceHead = new SavedGenerations(sourceAuthorityRoot, true)
                .current(queuedContext, loaded, submittedGame.recordingFolder());
        SavedGenerations.Generation destinationHead = new SavedGenerations(files.getDirectory(), true)
                .current(queuedContext, null, null);
        Map<String, String> sourceAuthority = ReplayCheck.hashes(sourceAuthorityRoot);
        JsonObject[] resolved = { null };
        submitted.stageForChecks = phase -> {
            if (phase.equals("beforeOrigin")) resolved[0] = gson.toJsonTree(submitted.data()).getAsJsonObject();
        };
        Path lockFile = files.savesDirectory().resolve("autosave.write.lock").toAbsolutePath().normalize();
        ConcurrentMap<Path, ReentrantLock> locks = writeLocks();
        boolean[] stopped = { false }, firstCity = { false }, oneReplacement = { false }, exactBackup = { false }, exactPayload = { false };
        ReentrantLock interceptor = new ReentrantLock() {
            private int fileWrites;
            @Override public boolean tryLock() {
                // Hold 1 is the outer Job; each actual file writer reenters once.
                if (getHoldCount() == 1 && ++fileWrites == 2) {
                    try {
                        boolean cityChanged = !Arrays.equals(save, Files.readAllBytes(bundle.get(0)));
                        boolean historyChanged = !Arrays.equals(history, Files.readAllBytes(bundle.get(1)));
                        firstCity[0] = cityChanged && !historyChanged;
                        oneReplacement[0] = cityChanged != historyChanged && Arrays.equals(map, Files.readAllBytes(bundle.get(2)));
                        int changed = cityChanged ? 0 : 1;
                        Path backup = bundle.get(changed).resolveSibling(bundle.get(changed).getFileName() + ".bak");
                        exactBackup[0] = Files.isRegularFile(backup) && exactFile(backup, before.get(changed));
                        exactPayload[0] = object(Files.readAllBytes(bundle.get(changed))).equals(cityChanged
                                ? resolved[0] : gson.toJsonTree(submitted.history()));
                    } catch (IOException failure) { throw new IllegalStateException(failure); }
                    stopped[0] = true;
                    throw new InterruptedAutosave();
                }
                return super.tryLock();
            }
        };
        ReentrantLock previous = locks.put(lockFile, interceptor);
        try {
            try { quiet(submitted::write); }
            catch (InterruptedAutosave expected) { /* One actual replacement landed; no report callback runs. */ }
        } finally {
            submitted.stageForChecks = null;
            if (previous == null) locks.remove(lockFile, interceptor);
            else locks.replace(lockFile, interceptor, previous);
        }
        check(label + " interruption really follows exactly one completed city or history replacement", stopped[0] && oneReplacement[0]);
        check(label + " first replacement keeps its exact overwritten predecessor in its own backup", exactBackup[0]);
        JsonObject immutableQueued = queued.deepCopy(), immutableResolved = gson.toJsonTree(submitted.data()).getAsJsonObject();
        for (String field : List.of("timelineId", "timelineAncestors", "historyOrigin")) {
            immutableQueued.remove(field); immutableResolved.remove(field);
        }
        check(label + " first replacement writes the full resolved Job payload exactly and leaves all immutable submitted city fields and source DTO unchanged",
                exactPayload[0] && resolved[0] != null && resolved[0].equals(gson.toJsonTree(submitted.data()))
                        && immutableQueued.equals(immutableResolved) && sourceDto.equals(gson.toJsonTree(snapshot.data()))
                        && sourceAuthority.equals(ReplayCheck.hashes(sourceAuthorityRoot)));
        JsonObject publishedData = gson.toJsonTree(submitted.data()).getAsJsonObject();
        boolean continued = SaveFileCheck.loadedChild(loaded, submitted.data());
        boolean requiredOrigin = from >= 0 || !object(Files.readAllBytes(payloadFiles.saveFile(0))).has("cityId") || loaded == null
                || !SavedHistory.nativePrefix(loaded.city(), payloadHistory);
        boolean originDuty = requiredOrigin ? r16OwnOrigin(files, submitted.data(), submitted.history())
                : java.util.Objects.equals(queued.get("historyOrigin"), publishedData.get("historyOrigin"));
        if (!continued) System.out.println("SAVE1 " + label + " writer identity evidence: source=" + gson.toJson(sourceHead)
                + ", destination=" + gson.toJson(destinationHead) + ", loaded=" + gson.toJson(loaded)
                + ", actual timeline=" + submitted.data().getTimelineId() + ", ancestors=" + submitted.data().getTimelineAncestors());
        SavedTimeline.Loaded published = new SavedTimeline.Loaded(SavedTimeline.context(submitted.data()), fileHash(files.saveFile(0)));
        SavedGenerations.Generation publishedHead = new SavedGenerations(files.getDirectory(), true).current(published.city(), published, null);
        check(label + " writer proves its exact loaded parent/cutoff and its independently required origin duty",
                continued && originDuty && publishedHead != null && publishedHead.accepts(published));
        check(label + " real autosave Job replaces the city before history", firstCity[0]);
        if (from >= 0) {
            boolean originals = rawOriginalCount(files) == before.size()
                    && nativeOriginalsExact(files, Map.of(0, submitted.data()));
            for (int i = 0; i < bundle.size(); i++) {
                Path original = GameFiles.conversionOriginal(bundle.get(i), from, before.get(i));
                originals &= Files.isRegularFile(original) && Arrays.equals(before.get(i), Files.readAllBytes(original));
            }
            check("interrupted converted autosave keeps only its three exact accepted originals", originals);
        }
        int savedMonth = object(Files.readAllBytes(bundle.get(0))).get("month").getAsInt();
        int historyMonth = lastHistoryMonth(object(Files.readAllBytes(bundle.get(1))));
        check(label + " interrupted writer fixture actually leaves different saved city and history months", savedMonth != historyMonth);
        reopenMixedAutosave(label + " interruption", files, savedMonth, historyMonth);
    }

    private static final class InterruptedAutosave extends Error { }

    /** A first-write history failure cannot promise an older graph or a city backup that never existed. */
    private static void firstAbsentHistoryChecks(Game city) throws Exception {
        GameFiles files = GameFiles.scratch("SAVE1-first-absent-autosave-history");
        SaveWriter.Job snapshot = city.prepareSaveForChecks(10, "SAVE1 before first history");
        check("first absent-history fixture copies a real city without an autosave predecessor",
                quiet(() -> new SaveWriter.Job(files, 10, snapshot.data(), snapshot.history(), snapshot.map()).write().whole())
                        && Files.notExists(files.saveFile(0)) && Files.notExists(files.historyFile(0)));
        Game first = new Game(files);
        quiet(() -> { first.loadGameSave(10); return null; });
        try (HistoryInstallFailureFixture failure = new HistoryInstallFailureFixture(files, 0)) {
            quiet(() -> { failure.queued(first, () -> first.autosave("SAVE1 first history fails")); return null; });
            GameFiles.Result partial = first.getLastSaveResult();
            String words = liveAutosaveWords(first);
            check("first failed history writes the city but creates neither a history nor an invented city backup",
                    partial != null && partial.ok && partial.historyError != null && failure.attempts() == 1
                            && Files.notExists(files.historyFile(0))
                            && Files.notExists(files.saveFile(0).resolveSibling(files.saveFile(0).getFileName() + ".bak")));
            check("first failed history notice makes no promise of older graphs or their supposed backup owner",
                    !words.contains("older history") && noHistoryBackupClaim(words)
                            && noHistoryBackupClaim(savedAutosaveWords(files, 0)));
            reopenMixedAutosave("first absent history", files, first.getMonth(), -1);
        }
    }

    /** Reopen the bytes as they stand; no writer report or extra month may manufacture the warning. */
    private static void reopenMixedAutosave(String label, GameFiles files, int cityMonth, int historyMonth) throws Exception {
        label += " (city month " + cityMonth + ", history " + (historyMonth < 0 ? "absent" : "month " + historyMonth) + ")";
        byte[] save = Files.readAllBytes(files.saveFile(0));
        byte[] history = Files.exists(files.historyFile(0)) ? Files.readAllBytes(files.historyFile(0)) : null;
        Game reopened = new Game(files);
        quiet(() -> { reopened.loadGameSave(0); return null; });
        JsonObject saved = object(save);
        double cash = saved.get(saved.has("cash") ? "cash" : "legacyCash").getAsDouble();
        check(label + " real reopen keeps the saved city date and cash without changing either input",
                reopened.getLoadFailure() == null && reopened.getMonth() == cityMonth
                        && Double.compare(reopened.getCash(), cash) == 0
                        && Arrays.equals(save, Files.readAllBytes(files.saveFile(0)))
                        && (history == null ? Files.notExists(files.historyFile(0))
                                : Arrays.equals(history, Files.readAllBytes(files.historyFile(0)))));
        String words = liveAutosaveWords(reopened);
        Alerts.Reading alert = Alerts.measure(reopened).stream().filter(r -> r.kind() == Alerts.Kind.AUTOSAVE).findFirst().orElse(null);
        String detail = alert == null ? "" : String.join(" ", alert.said()).toLowerCase(java.util.Locale.ROOT);
        check(label + " real reopen raises an autosave notice with the actual saved city and history months",
                savedPairWords(words, cityMonth, historyMonth) && noHistoryBackupClaim(words));
        check(label + " AUTOSAVE detail exposes those same saved months without a guessed backup relationship",
                alert != null && alert.holds() && alert.bad() && savedPairWords(detail, cityMonth, historyMonth)
                        && noHistoryBackupClaim(detail));
    }

    private static int lastHistoryMonth(JsonObject history) {
        var months = history.getAsJsonArray("month");
        return months == null || months.isEmpty() ? -1 : months.get(months.size() - 1).getAsInt();
    }

    private static boolean savedPairWords(String words, int cityMonth, int historyMonth) {
        return words.contains("city") && words.contains("history") && words.contains("month " + cityMonth)
                && (historyMonth < 0 ? words.contains("missing") || words.contains("absent") || words.contains("no history")
                        : words.contains("month " + historyMonth));
    }

    private static boolean noHistoryBackupClaim(String words) {
        return !words.contains("belongs to") && !words.contains(".bak") && !words.contains("backup");
    }

    /** Inspect the condition's words without prescribing whether refusal and partial failure share a notice key. */
    private static String liveAutosaveWords(Game city) {
        return autosaveWords(city.getInbox().all());
    }

    private static String savedAutosaveWords(GameFiles files, int slot) throws IOException {
        Notice[] notices = new GsonBuilder().create().fromJson(object(Files.readAllBytes(files.saveFile(slot))).get("notices"), Notice[].class);
        return autosaveWords(Arrays.asList(notices));
    }

    private static String autosaveWords(List<Notice> notices) {
        return notices.stream().filter(n -> !n.isResolved() && n.getKey().startsWith("autosave"))
                .flatMap(n -> n.getBody().stream()).collect(java.util.stream.Collectors.joining(" "))
                .toLowerCase(java.util.Locale.ROOT);
    }

    /** A refusal cannot repair an older partial bundle, nor erase its warning, even when repeated or restored. */
    private static void refusedAfterPartialAutosave(Game city, GameFiles files, String direction, String warning) throws Exception {
        List<Path> bundle = List.of(files.saveFile(0), files.historyFile(0), files.mapFile(0));
        List<byte[]> before = new ArrayList<>();
        for (Path path : bundle) before.add(Files.readAllBytes(path));
        JsonObject savedHistory = object(before.get(1));
        var months = savedHistory.getAsJsonArray("month");
        check(direction + " partial autosave fixture has different city and history months", months != null && !months.isEmpty()
                && object(before.get(0)).get("month").getAsInt() != months.get(months.size() - 1).getAsInt());
        Path lockFile = files.savesDirectory().resolve("autosave.write.lock");
        String firstBody = null;
        for (int attempt = 0; attempt < 2; attempt++) {
            if (attempt == 1) {
                // Gson round trip is the inbox's actual saved representation, including any old partial warning.
                var gson = new GsonBuilder().create();
                Notice[] restored = gson.fromJson(gson.toJson(city.getInbox().all()), Notice[].class);
                city.getInbox().restoreFrom(Arrays.asList(restored));
            }
            try (FileChannel channel = FileChannel.open(lockFile, StandardOpenOption.CREATE, StandardOpenOption.WRITE);
                 var held = channel.lock()) {
                quiet(() -> { city.autosave("SAVE1 refused after " + direction + " partial"); city.awaitSaves(); return null; });
            }
            GameFiles.Result refused = city.getLastSaveResult();
            boolean intact = refused != null && !refused.ok && refused.unchanged && refused.historyError == null;
            for (int i = 0; i < bundle.size(); i++) intact &= Arrays.equals(before.get(i), Files.readAllBytes(bundle.get(i)));
            check(direction + " partial then busy " + attempt + " leaves the mismatched bundle byte-for-byte unchanged", intact);
            String body = liveAutosaveWords(city);
            check(direction + " partial then busy " + attempt + " retains the unresolved mismatch and says this attempt changed no files",
                    body.contains(warning) && body.contains("changed no files")
                            && !body.contains("previous autosave") && !body.contains("intact"));
            if (attempt == 0) {
                firstBody = body;
                Alerts.Reading alert = Alerts.measure(city).stream().filter(r -> r.kind() == Alerts.Kind.AUTOSAVE).findFirst().orElse(null);
                String said = alert == null ? "" : String.join(" ", alert.said()).toLowerCase(java.util.Locale.ROOT);
                check(direction + " partial then busy alert retains both the mismatch and this attempt's no-files fact", alert != null
                        && alert.holds() && alert.bad() && said.contains(warning) && said.contains("changed no files"));
                city.getAlerts().seen(city, Alerts.Kind.AUTOSAVE);
                check(direction + " partial and busy notices route to Autosaves and are read together", city.getInbox().all().stream()
                        .filter(n -> !n.isResolved() && n.getKey().startsWith("autosave"))
                        .allMatch(n -> n.isRead() && Alerts.kindsOf(n.getKey()).contains(Alerts.Kind.AUTOSAVE)));
            } else check(direction + " repeated busy report does not grow duplicate warning text", body.equals(firstBody));
        }
    }

    private static boolean busyWithinTwoSeconds(GameFiles.Result result, long elapsed) {
        return result != null && !result.ok && result.error != null
                && result.error.toLowerCase(java.util.Locale.ROOT).contains("busy")
                && elapsed < TimeUnit.SECONDS.toNanos(2);
    }

    /** A non-JVM holder reaches the blocking OS-lock path that OverlappingFileLockException cannot exercise. */
    private static void stalledOsWriterCheck() throws Exception {
        GameFiles files = GameFiles.scratch("SAVE1-stalled-external-slot-owner");
        Files.createDirectories(files.savesDirectory());
        Path lock = files.savesDirectory().resolve("slot-10.write.lock");
        boolean windows = System.getProperty("os.name").toLowerCase(java.util.Locale.ROOT).contains("win");
        String powershell = "$f = [IO.File]::Open($env:CBS_SAVE1_LOCK, [IO.FileMode]::OpenOrCreate, [IO.FileAccess]::ReadWrite, [IO.FileShare]::ReadWrite); "
                + "try { $f.Lock(0, [long]::MaxValue); [Console]::WriteLine('LOCKED'); [Console]::Out.Flush(); "
                + "$null = [Console]::In.ReadLine(); $f.Unlock(0, [long]::MaxValue) } finally { $f.Dispose() }";
        String python = "import os,fcntl,sys\nf=open(os.environ['CBS_SAVE1_LOCK'],'a+b')\nfcntl.lockf(f,fcntl.LOCK_EX)\nprint('LOCKED',flush=True)\nsys.stdin.readline()";
        ProcessBuilder builder = windows
                ? new ProcessBuilder("powershell.exe", "-NoProfile", "-NonInteractive", "-Command", powershell)
                : new ProcessBuilder("python3", "-c", python);
        builder.environment().put("CBS_SAVE1_LOCK", lock.toAbsolutePath().toString());
        Process holder = builder.redirectErrorStream(true).start();
        long holderPid = holder.pid();
        System.out.println("SAVE1 external OS-lock holder PID " + holderPid);
        CountDownLatch ready = new CountDownLatch(1), finished = new CountDownLatch(1);
        AtomicReference<String> greeting = new AtomicReference<>();
        Thread reader = new Thread(() -> {
            try { greeting.set(new java.io.BufferedReader(new java.io.InputStreamReader(holder.getInputStream(), StandardCharsets.UTF_8)).readLine()); }
            catch (IOException e) { greeting.set(e.toString()); }
            finally { ready.countDown(); }
        }, "SAVE1-external-lock-ready");
        AtomicReference<GameFiles.Result> result = new AtomicReference<>();
        AtomicLong elapsed = new AtomicLong();
        boolean[] entered = { false };
        Thread writer = new Thread(() -> {
            long began = System.nanoTime();
            try { result.set(files.write(files.mapFile(10), out -> { entered[0] = true; out.write("external contender map"); })); }
            finally { elapsed.set(System.nanoTime() - began); finished.countDown(); }
        }, "SAVE1-external-lock-contender");
        reader.start();
        try {
            boolean locked = ready.await(10, TimeUnit.SECONDS) && "LOCKED".equals(greeting.get()) && holder.isAlive();
            check("non-JVM process holds the OS slot lock before the bounded-wait fixture", locked);
            if (locked) {
                writer.start();
                boolean timely = finished.await(1900, TimeUnit.MILLISECONDS);
                check("stalled external OS slot owner returns a clear busy refusal in under two seconds before Body or any bundle changes",
                        timely && busyWithinTwoSeconds(result.get(), elapsed.get()) && !entered[0]
                                && holder.isAlive() && Files.notExists(files.saveFile(10)) && Files.notExists(files.historyFile(10))
                                && Files.notExists(files.mapFile(10)) && noBundleWriteArtifacts(files) && originalCount(files) == 0);
            }
        } finally {
            try { holder.getOutputStream().write('\n'); holder.getOutputStream().flush(); }
            catch (IOException ignored) { }
            if (!holder.waitFor(5, TimeUnit.SECONDS)) {
                holder.destroy();
                if (!holder.waitFor(5, TimeUnit.SECONDS)) holder.destroyForcibly().waitFor(5, TimeUnit.SECONDS);
            }
            reader.join(5000);
            if (writer.getState() != Thread.State.NEW) joinWriter(writer);
            if (holder.isAlive() || reader.isAlive()) throw new IllegalStateException("SAVE1 fixture could not stop its OS-lock holder PID " + holderPid);
        }
        check("the slot is writable after its non-JVM OS lock holder exits", files.write(files.mapFile(10), "retry after external release").ok);
    }

    /** Recording's real begin/tick/rewind path must not leave a lock file and permanent mutex for every month. */
    private static void recordingLockChecks(byte[] save, byte[] history, byte[] map) throws Exception {
        GameFiles files = conversionSource("SAVE1-recording-lock-scope", save, history, map);
        Game city = new Game(files);
        quiet(() -> { city.loadGameSave(10); return null; });
        quiet(city::getCityMap);
        check("recording lock-scope fixture loads a native city with a real map", city.getLoadFailure() == null && city.hasCityMap());
        int start = city.getMonth();
        city.setRecording(true);
        Path folder = city.recordingFolder();
        if (folder == null) throw new IllegalStateException("SAVE1 recording fixture could not begin recording");
        long locksBefore = cachedWriteLocksUnder(folder);
        ReplayCheck.clockMonth(city); city.awaitSaves();
        check("recording lock-scope checkpoint writes through the real save writer", quiet(() ->
                city.prepareSaveForChecks(10, "SAVE1 recorded checkpoint").write().whole()));
        ReplayCheck.clockMonth(city); city.awaitSaves();
        ReplayCheck.clockMonth(city); city.awaitSaves();
        Recording recording = Recording.at(folder);
        Map<Integer, byte[]> before = ReplayCheck.monthBytes(recording);
        check("beginning a recording and three real ticks writes all three replayable month files",
                city.getMonth() == start + 3 && before.keySet().equals(Set.of(start + 1, start + 2, start + 3))
                        && recording.saveJsonOf(start + 1) != null && recording.history() != null
                        && recording.mapOf(start + 1) != null && CityMap.stampIn(recording.mapOf(start + 1)) != 0);
        check("recording ticks create no permanent per-file lock metadata or cached mutex entries",
                permanentWriteLockFiles(folder) == 0 && locksBefore == 0 && cachedWriteLocksUnder(folder) == locksBefore);
        quiet(() -> { city.loadGameSave(10); return null; });
        check("the recording checkpoint restores its original month and active recording id", city.getLoadFailure() == null
                && city.getMonth() == start + 1 && city.isRecording() && folder.equals(city.recordingFolder()));
        double changedRate = city.getEconomyManager().getTaxPolicy().getPropertyTaxRate() + 0.0123;
        city.getEconomyManager().getTaxPolicy().setPropertyTaxRate(changedRate);
        ReplayCheck.clockMonth(city); city.awaitSaves();
        JsonObject expected = figures(city);
        city.setRecording(false); city.awaitSaves();
        Map<Integer, byte[]> after = ReplayCheck.monthBytes(recording);
        check("recording rewind removes the abandoned future and keeps the unchanged prefix beside the rewritten month",
                after.keySet().equals(Set.of(start + 1, start + 2))
                        && Arrays.equals(before.get(start + 1), after.get(start + 1))
                        && !Arrays.equals(before.get(start + 2), after.get(start + 2))
                        && recording.saveJsonOf(start + 3) == null);
        check("recording rewind and stop create no permanent per-file locks or cached recording mutex entries",
                permanentWriteLockFiles(folder) == 0 && cachedWriteLocksUnder(folder) == locksBefore);
        ReplayCity replay = new ReplayCity(recording);
        boolean prefix = quiet(() -> replay.loadWhole(start + 1)) == null && replay.game().getMonth() == start + 1;
        boolean rewritten = quiet(() -> replay.loadWhole(start + 2)) == null && figures(replay.game()).equals(expected)
                && Double.compare(replay.game().getEconomyManager().getTaxPolicy().getPropertyTaxRate(), changedRate) == 0;
        check("the existing recording prefix and rewritten month both replay their original city state", prefix && rewritten);
        long genericBefore = cachedWriteLocksUnder(files.getDirectory());
        check("generic yearbook files write without permanent lock metadata or additional cached mutex entries",
                files.write(files.yearBookFile(), "SAVE1 scratch yearbook").ok
                        && files.write(files.decadeBookFile(), "SAVE1 scratch decadebook").ok
                        && Files.notExists(files.yearBookFile().resolveSibling(files.yearBookFile().getFileName() + ".write.lock"))
                        && Files.notExists(files.decadeBookFile().resolveSibling(files.decadeBookFile().getFileName() + ".write.lock"))
                        && cachedWriteLocksUnder(files.getDirectory()) == genericBefore);
    }

    private static long cachedWriteLocksUnder(Path folder) throws Exception {
        Map<?, ?> locks = writeLocks();
        Path root = folder.toAbsolutePath().normalize();
        return locks.keySet().stream().filter(key -> key instanceof Path path && path.startsWith(root)).count();
    }

    @SuppressWarnings("unchecked")
    private static ConcurrentMap<Path, ReentrantLock> writeLocks() throws Exception {
        var field = GameFiles.class.getDeclaredField("WRITE_LOCKS");
        field.setAccessible(true);
        return (ConcurrentMap<Path, ReentrantLock>) field.get(null);
    }

    private static long permanentWriteLockFiles(Path folder) throws IOException {
        try (var paths = Files.walk(folder)) {
            return paths.filter(path -> path.getFileName().toString().endsWith(".write.lock")).count();
        }
    }

    /** A loaded sidecar belongs to the captured generation, even when land or its source slot changes first. */
    private static void deferredMapGenerationChecks() throws Exception {
        GameFiles files = GameFiles.scratch("SAVE1-pinned-map-generation");
        Game original = quiet(() -> LongPlaytest.probeCity(files, null));
        original.setCashForTest(Founding.WEALTHY_CASH);
        byte[] oldMap = quiet(() -> SaveFileCheck.datedMapSidecar(original));
        CityMap oldRead = SaveFileCheck.readMapSidecar(original, oldMap);
        check("generation fixture has a valid dated journal that a canonical redraw cannot reconstruct",
                oldRead != null && oldRead.same(original.getCityMap())
                        && oldRead.districts().stream().anyMatch(d -> d.journalSize() >= 2));
        check("generation fixture saves slot A with its exact dated sidecar", quiet(() -> original.prepareSaveForChecks(10, "dated map A").write().whole())
                && Arrays.equals(oldMap, Files.readAllBytes(files.mapFile(10))));

        Game purchase = new Game(files);
        quiet(() -> { purchase.loadGameSave(10); return null; });
        LandParcel offer = original.getLandManager().getMarket().getListing().stream()
                .filter(original::canAffordParcel).findFirst().orElseThrow();
        int holdings = original.getCityLand().purchases().size();
        long[] purchaseNanos = new long[2];
        boolean bought = quiet(() -> {
            long began = System.nanoTime();
            boolean first = original.buyLandParcel(offer.getId());
            purchaseNanos[0] = System.nanoTime() - began;
            began = System.nanoTime();
            boolean second = purchase.buyLandParcel(offer.getId());
            purchaseNanos[1] = System.nanoTime() - began;
            return first && second;
        });
        CityMap expected = quiet(() -> original.getCityMap());
        CityMap actual = quiet(() -> purchase.getCityMap());
        check("manual parcel purchase before first map request retains the saved dated journal alongside the new holding",
                purchase.getLoadFailure() == null && bought && original.getCityLand().purchases().size() == holdings + 1
                        && purchase.getCityLand().same(original.getCityLand()) && actual.sameSources(expected)
                        && actual.districts().stream().anyMatch(d -> d.journalSize() >= 2));
        check("manual parcel purchase saves immediately without a month or a manual reconcile",
                quiet(() -> purchase.prepareSaveForChecks(0, "purchased before next month").write().whole()));
        byte[] purchasedMap = Files.readAllBytes(files.mapFile(0));
        Game reopenedPurchase = new Game(files);
        quiet(() -> { reopenedPurchase.loadGameSave(0); return null; });
        check("immediate purchase save has the current purchase count and a sidecar accepted by the real reader",
                SaveFileCheck.readMapSidecar(purchase, purchasedMap) != null && !Arrays.equals(oldMap, purchasedMap));
        check("immediate purchase save reopens with the exact dated journal and all current holdings",
                reopenedPurchase.getLoadFailure() == null && reopenedPurchase.getCityLand().same(purchase.getCityLand())
                        && reopenedPurchase.getCityLand().purchases().size() == holdings + 1
                        && quiet(() -> reopenedPurchase.getCityMap()).sameSources(expected));

        // Measure only after the immediate-save assertions: a harness reconcile must not repair their premise.
        var reconcile = Game.class.getDeclaredMethod("reconcileMap");
        reconcile.setAccessible(true);
        for (int i = 0; i < 5; i++) reconcile.invoke(purchase);
        long[] reconcileNanos = new long[21];
        for (int i = 0; i < reconcileNanos.length; i++) {
            long began = System.nanoTime();
            reconcile.invoke(purchase);
            reconcileNanos[i] = System.nanoTime() - began;
        }
        Arrays.sort(reconcileNanos);
        System.out.printf(java.util.Locale.ROOT,
                "SAVE1 measured drawn purchase fixture: %d districts, %d holdings; reconcileMap median %.3f ms p95 %.3f ms; actual buyLandParcel drawn %.3f ms restored %.3f ms (one fixture; full gate judges default yardstick)%n",
                actual.districts().size(), purchase.getCityLand().purchases().size(),
                reconcileNanos[10] / 1e6, reconcileNanos[19] / 1e6, purchaseNanos[0] / 1e6, purchaseNanos[1] / 1e6);

        Game loadedA = new Game(files);
        quiet(() -> { loadedA.loadGameSave(10); return null; });
        SaveWriter writer = new SaveWriter();
        List<Integer> completed = new ArrayList<>();
        List<GameFiles.Result> results = new ArrayList<>();
        writer.hold();
        SaveWriter.Job saveAs;
        String oldHistory;
        long capturedStamp;
        try {
            writer.submit(loadedA.prepareSaveForChecks(10, "older autosave A"), r -> completed.add(-10));
            saveAs = loadedA.prepareSaveForChecks(0, "captured Save As B");
            oldHistory = historyDigest(saveAs.history());
            capturedStamp = saveAs.data().getMapStamp();
            writer.submit(saveAs, r -> { completed.add(0); results.add(r); });
            quiet(() -> { loadedA.simulateMonths(1); return null; });
            writer.submit(loadedA.prepareSaveForChecks(10, "newer autosave A"), r -> { completed.add(10); results.add(r); });
        } finally {
            writer.release();
            writer.awaitIdle();
        }
        check("held writer coalesces newer A in front of the already captured Save As B",
                completed.equals(List.of(10, 0)) && results.size() == 2 && results.stream().allMatch(GameFiles.Result::whole)
                        && !Arrays.equals(oldMap, Files.readAllBytes(files.mapFile(10))));
        byte[] writtenB = Files.readAllBytes(files.mapFile(0));
        check("Save As B writes its captured map bytes and stamp after newer A replaces their source slot",
                capturedStamp == CityMap.stampIn(oldMap) && capturedStamp == CityMap.stampIn(writtenB)
                        && Arrays.equals(oldMap, writtenB)
                        && object(Files.readAllBytes(files.saveFile(0))).get("mapStamp").getAsLong() == capturedStamp);
        Game reopenedB = new Game(files);
        quiet(() -> { reopenedB.loadGameSave(0); return null; });
        byte[] restoredB = quiet(() -> reopenedB.getCityMap().writeSidecar(reopenedB.getMonth()));
        check("Save As B reopens with its captured old dated journal and history after coalesced A writes first",
                reopenedB.getLoadFailure() == null && historyDigest(reopenedB.getHistorySave()).equals(oldHistory)
                        && Arrays.equals(oldMap, restoredB));
    }

    private static GameFiles conversionSource(String label, byte[] save, byte[] history, byte[] map) throws IOException {
        GameFiles files = GameFiles.scratch(label);
        Files.createDirectories(files.savesDirectory());
        Files.write(files.saveFile(10), save);
        Files.write(files.historyFile(10), history);
        Files.write(files.mapFile(10), map);
        return files;
    }

    private static boolean sameSourceBytes(GameFiles files, byte[] save, byte[] history, byte[] map) throws IOException {
        return Arrays.equals(save, Files.readAllBytes(files.saveFile(10)))
                && Arrays.equals(history, Files.readAllBytes(files.historyFile(10)))
                && Arrays.equals(map, Files.readAllBytes(files.mapFile(10)));
    }

    private static boolean conversionOriginalsMatch(GameFiles files, int from, byte[] save, byte[] history, byte[] map) throws IOException {
        List<Path> sources = List.of(files.saveFile(10), files.historyFile(10), files.mapFile(10));
        List<byte[]> bytes = List.of(save, history, map);
        for (int i = 0; i < sources.size(); i++) {
            Path original = GameFiles.conversionOriginal(sources.get(i), from, bytes.get(i));
            if (!Files.isRegularFile(original) || !Arrays.equals(bytes.get(i), Files.readAllBytes(original))) return false;
        }
        return true;
    }

    /** Deny actual OS writes only inside this fixture's scratch source, and restore every permission in finally. */
    private static void withReadOnlySource(GameFiles files, Run action) throws Exception {
        withReadOnlySource(files, 10, action);
    }

    private static void withReadOnlySource(GameFiles files, int slot, Run action) throws Exception {
        List<Path> paths = List.of(files.savesDirectory(), files.saveFile(slot), files.historyFile(slot), files.mapFile(slot));
        Path probe = files.savesDirectory().resolve("SAVE1-create-must-fail");
        List<Set<PosixFilePermission>> modes = new ArrayList<>();
        List<List<java.nio.file.attribute.AclEntry>> acls = new ArrayList<>();
        boolean posix = Files.getFileStore(files.savesDirectory()).supportsFileAttributeView("posix");
        try {
            for (Path path : paths) {
                if (posix) {
                    modes.add(Files.getPosixFilePermissions(path));
                    Files.setPosixFilePermissions(path, Files.isDirectory(path)
                            ? java.nio.file.attribute.PosixFilePermissions.fromString("r-xr-xr-x")
                            : java.nio.file.attribute.PosixFilePermissions.fromString("r--r--r--"));
                } else {
                    var view = Files.getFileAttributeView(path, java.nio.file.attribute.AclFileAttributeView.class);
                    if (view == null) throw new IOException("SAVE1 read-only fixture needs POSIX permissions or Windows ACLs");
                    List<java.nio.file.attribute.AclEntry> previous = view.getAcl();
                    acls.add(previous);
                    var deny = java.nio.file.attribute.AclEntry.newBuilder()
                            .setType(java.nio.file.attribute.AclEntryType.DENY).setPrincipal(view.getOwner())
                            .setPermissions(java.nio.file.attribute.AclEntryPermission.WRITE_DATA,
                                    java.nio.file.attribute.AclEntryPermission.APPEND_DATA,
                                    java.nio.file.attribute.AclEntryPermission.WRITE_NAMED_ATTRS,
                                    java.nio.file.attribute.AclEntryPermission.WRITE_ATTRIBUTES,
                                    java.nio.file.attribute.AclEntryPermission.DELETE,
                                    java.nio.file.attribute.AclEntryPermission.DELETE_CHILD).build();
                    List<java.nio.file.attribute.AclEntry> denied = new ArrayList<>(previous);
                    denied.add(0, deny);
                    view.setAcl(denied);
                }
            }
            boolean createDenied = false;
            try { Files.write(probe, new byte[] { 0 }, StandardOpenOption.CREATE_NEW); }
            catch (IOException expected) { createDenied = true; }
            if (!createDenied) throw new IOException("SAVE1 read-only source still permits file creation");
            for (Path path : paths.subList(1, paths.size())) {
                boolean writeDenied = false;
                try { Files.write(path, new byte[] { 0 }, StandardOpenOption.WRITE, StandardOpenOption.APPEND); }
                catch (IOException expected) { writeDenied = true; }
                if (!writeDenied) throw new IOException("SAVE1 read-only source still permits file writes: " + path);
            }
            action.run();
        } finally {
            int changed = posix ? modes.size() : acls.size();
            for (int i = changed - 1; i >= 0; i--) {
                if (posix) Files.setPosixFilePermissions(paths.get(i), modes.get(i));
                else Files.getFileAttributeView(paths.get(i), java.nio.file.attribute.AclFileAttributeView.class).setAcl(acls.get(i));
            }
            Files.deleteIfExists(probe);
        }
    }

    private static long originalCount(GameFiles files) throws IOException {
        try (var paths = Files.list(files.savesDirectory())) {
            return paths.filter(p -> p.getFileName().toString().endsWith(".original")).count();
        }
    }

    /** Read-only operations must preserve the exact inventory already created by earlier real writes. */
    private static Map<Path, String> originalHashes(GameFiles files) throws Exception {
        Map<Path, String> hashes = new java.util.LinkedHashMap<>();
        if (!Files.exists(files.savesDirectory())) return hashes;
        try (var paths = Files.list(files.savesDirectory())) {
            for (Path path : paths.filter(p -> p.getFileName().toString().endsWith(".original")).toList())
                hashes.put(path, fileHash(path));
        }
        return hashes;
    }

    /** Raw source inventory is separate from the forced current-schema interpretations that also end in .original. */
    private static long rawOriginalCount(GameFiles files) throws IOException {
        try (var paths = Files.list(files.savesDirectory())) {
            return paths.filter(path -> path.getFileName().toString().endsWith(".original")
                    && !path.getFileName().toString().contains(".history-origin.")).count();
        }
    }

    /** Exact native archive names and hashes, including the accepted prefix and every full converted source. */
    private static boolean nativeOriginalsExact(GameFiles files, Map<Integer, DataSave> sources) throws Exception {
        return nativeOriginalsExact(files, Map.of(), sources);
    }

    private static boolean nativeOriginalsExact(GameFiles files, Map<Path, String> baseline, Map<Integer, DataSave> sources) throws Exception {
        return nativeOriginalsExact(files, baseline, sources, Map.of(), Map.of());
    }

    /** An explicit actual-history witness can discharge only an inherited origin's redundant local-copy duty. */
    private static boolean nativeOriginalsExact(GameFiles files, Map<Path, String> baseline, Map<Integer, DataSave> sources,
                                                Map<Integer, SaveWriter.Job> continuations, Map<String, OriginWitness> inherited) throws Exception {
        Map<Path, String> expected = new java.util.LinkedHashMap<>();
        baseline.forEach((path, hash) -> {
            if (path.getFileName().toString().contains(".history-origin.")) expected.put(path, hash);
        });
        for (var source : sources.entrySet()) {
            Path history = files.historyFile(source.getKey());
            for (SavedTimeline.Origin origin : Arrays.asList(source.getValue().writeSession().sourceOrigin(), source.getValue().getHistoryOrigin())) {
                if (origin == null) continue;
                if (!origin.snapshotHash.equals(nativeHistoryHash(origin.load()))) return false;
                SaveWriter.Job incoming = continuations.get(source.getKey());
                OriginWitness witness = inherited.get(origin.snapshotHash);
                if (incoming != null && incoming.data() == source.getValue() && witness != null && witness.covers(origin, incoming)) continue;
                expected.put(history.resolveSibling(history.getFileName() + ".history-origin." + origin.snapshotHash + ".original"), origin.snapshotHash);
            }
            for (SavedHistory.Reference interpreted : source.getValue().interpretedHistorySources()) {
                String hash = nativeHistoryHash(interpreted.load());
                expected.put(history.resolveSibling(history.getFileName() + ".history-origin." + hash + ".original"), hash);
            }
        }
        List<Path> actual;
        try (var paths = Files.list(files.savesDirectory())) {
            actual = paths.filter(path -> path.getFileName().toString().contains(".history-origin.")
                    && path.getFileName().toString().endsWith(".original")).toList();
        }
        if (actual.size() != expected.size()) return false;
        for (Path path : actual) if (!Files.isRegularFile(path) || !expected.containsKey(path)
                || !expected.get(path).equals(fileHash(path))) return false;
        return true;
    }

    /** The complete current-schema bytes, retaining every identifier and every figure. */
    private static String nativeHistoryHash(HistorySave history) throws Exception {
        MessageDigest digest = MessageDigest.getInstance("SHA-256");
        try (var out = new java.io.OutputStreamWriter(new DigestOutputStream(OutputStream.nullOutputStream(), digest), StandardCharsets.UTF_8)) {
            new com.google.gson.Gson().toJson(history, out);
        }
        return HexFormat.of().formatHex(digest.digest());
    }

    private static void nativeFixtures() throws Exception {
        Path root = Path.of("src/main/resources/save-fixtures");
        if (!Files.isDirectory(root)) root = Path.of("target/classes/save-fixtures");
        List<Path> formats;
        try (var paths = Files.list(root)) {
            formats = paths.filter(Files::isDirectory).filter(p -> p.getFileName().toString().matches("[0-9]+"))
                    .sorted(java.util.Comparator.comparingInt(p -> Integer.parseInt(p.getFileName().toString()))).toList();
        }
        check("native released-format fixtures are present", !formats.isEmpty());
        int newest = formats.stream().mapToInt(p -> Integer.parseInt(p.getFileName().toString()))
                .filter(SaveConversions::canRead).max().orElse(-1);
        for (Path directory : formats) {
            JsonObject manifest = JsonParser.parseString(Files.readString(directory.resolve("manifest.json"))).getAsJsonObject();
            int format = Integer.parseInt(directory.getFileName().toString());
            check("fixture directory matches its native format " + format, manifest.get("saveFormat").getAsInt() == format);
            for (String age : List.of("young", "grown")) {
                byte[] save = unzip(directory.resolve(age + "-save.json.gz"));
                byte[] history = unzip(directory.resolve(age + "-history.json.gz"));
                JsonObject expected = manifest.getAsJsonObject(age);
                check("native " + format + " " + age + " carries actual public and business debt",
                        expected.getAsJsonObject("figures").get("cityDebt").getAsDouble() > 0
                                && expected.getAsJsonObject("figures").get("businessDebt").getAsDouble() > 0);
                check("native " + format + " " + age + " bytes match the manifest", hash(save).equals(expected.get("saveSHA256").getAsString())
                        && hash(history).equals(expected.get("historySHA256").getAsString())
                        && object(save).get("saveFormat").getAsInt() == format);
                GameFiles files = GameFiles.scratch("SAVE1-native-" + format + "-" + age);
                Files.createDirectories(files.savesDirectory());
                Files.write(files.saveFile(10), save); Files.write(files.historyFile(10), history);
                if (expected.has("mapSHA256")) {
                    byte[] map = unzip(directory.resolve(age + "-map.bin.gz"));
                    check("native map bytes match their manifest", hash(map).equals(expected.get("mapSHA256").getAsString()));
                    Files.write(files.mapFile(10), map);
                }
                if (SaveConversions.isNoLongerReadable(format)) {
                    check("prelaunch format below the current floor is refused intact", !files.slotIsLoadable(10)
                            && rejects(() -> SaveConversions.prepare(files, 10)) && Arrays.equals(save, Files.readAllBytes(files.saveFile(10))));
                    continue;
                }
                Game loaded = new Game(files);
                quiet(() -> { loaded.loadGameSave(10); return null; });
                HistorySave raw = new com.google.gson.Gson().fromJson(new String(history, StandardCharsets.UTF_8), HistorySave.class);
                JsonObject expectedFigures = expected.getAsJsonObject("figures").deepCopy();
                boolean unproven = raw.getCityId() == null && raw.getSavePairToken() == null;
                check("native " + format + " " + age + " retains its exact frozen raw history axis",
                        raw.months() == expectedFigures.get("historyRows").getAsInt());
                check("native " + format + " " + age + " adopts every exact honest legacy city figure and graph", loaded.getLoadFailure() == null
                        && figures(loaded).equals(expectedFigures) && historyDigest(raw).equals(historyDigest(loaded.getHistorySave())));
                if (unproven) legacyIdentityChecks(files, loaded, save, history, "native " + format + " " + age);
                if (format == GameVersion.SAVE_FORMAT && age.equals("young"))
                    unreadableOptionalMap(files, save, history, expectedFigures, loaded);
                if (format == GameVersion.SAVE_FORMAT && age.equals("young")) {
                    Currency writing = Currency.writing();
                    try {
                        unreadableNativeHistory(files, save, history, expectedFigures);
                        repairedNativeHistory(save, history, expectedFigures);
                        optionalMapWork(files, save, history, expectedFigures);
                        nativeResourceRegressions(save, history);
                    }
                    finally { Currency.use(writing); }
                }
                if (format == GameVersion.SAVE_FORMAT) {
                    if (age.equals("young")) initializedNativeRestores(files, save, history, loaded);
                    else missingNativeHistory(files, save, history, loaded);
                }
                if (format == newest) {
                    for (int m = 0; m < CONTINUATION_MONTHS; m++) {
                        int before = loaded.getMonth();
                        quiet(() -> { loaded.toggleNextMonth(); return null; });
                        check("newest " + age + " continuation month " + (m + 1) + " completes with its money audit", loaded.getMonth() == before + 1 && audited(loaded));
                    }
                }
            }
        }
    }

    /** The same unmarked founding gets one identity before any source write, then retains it through Save As. */
    private static void legacyIdentityChecks(GameFiles files, Game loaded, byte[] save, byte[] history, String label) throws Exception {
        String identity = loaded.getHistorySave().getCityId();
        Game repeated = new Game(files);
        quiet(() -> { repeated.loadGameSave(10); return null; });
        check(label + " repeated unmarked load has the same stable adopted identity before any source write",
                identity != null && identity.equals(repeated.getHistorySave().getCityId())
                        && Arrays.equals(save, Files.readAllBytes(files.saveFile(10)))
                        && Arrays.equals(history, Files.readAllBytes(files.historyFile(10))));
        GameFiles saved = GameFiles.scratch("SAVE1-legacy-identity-" + label.replace(' ', '-'));
        SaveWriter.Job own = loaded.prepareSaveForChecks(10, "SAVE1 adopted identity persists");
        check(label + " native Save As persists its adopted city and history identity", quiet(() ->
                new SaveWriter.Job(saved, 10, own.data(), own.history(), own.map()).write().whole())
                        && identity != null && identity.equals(object(Files.readAllBytes(saved.saveFile(10))).get("cityId").getAsString())
                        && identity.equals(object(Files.readAllBytes(saved.historyFile(10))).get("cityId").getAsString()));
        Game reopening = new Game(saved);
        quiet(() -> { reopening.loadGameSave(10); return null; });
        check(label + " saved adopted identity and every graph survive reload", identity != null
                && identity.equals(reopening.getHistorySave().getCityId())
                && historyDigest(loaded.getHistorySave()).equals(historyDigest(reopening.getHistorySave())));
    }

    /** Native bytes loaded over a live city must replace its state and validate its actual catalogue. */
    private static void initializedNativeRestores(GameFiles files, byte[] save, byte[] history, Game fresh) throws Exception {
        Currency previous = Currency.writing();
        try {
            Game running = new Game(files);
            quiet(() -> { running.loadGameSave(10); return null; });
            BuildingManager buildings = running.getBuildingManager();
            BuildingsTemplate saved = buildings.getStacksView().stream().filter(s -> s.getQuantity() > 0)
                    .findFirst().orElseThrow().getBuilding();
            BuildingsTemplate extra = buildings.getTemplates().stream()
                    .filter(t -> t != null && t.getCategory() != BuildingType.RESIDENTIAL && buildings.getStack(t) == null)
                    .findFirst().orElseThrow();
            buildings.addStack(saved, 3, true);
            buildings.addStack(saved, 2, false);
            buildings.addStack(extra, 1, true);
            check("direct replacement fixture has extra saved quantities, an old site and a distinct unsaved stack",
                    buildings.getQuantity(saved.getId()) == fresh.getBuildingManager().getQuantity(saved.getId()) + 3
                            && buildings.getStack(saved).getUnderConstruction() >= 2
                            && Arrays.stream(fresh.getBuildingManager().stackOrder()).noneMatch(id -> id == extra.getId())
                            && buildings.getQuantity(extra.getId()) == 1);
            JsonObject expectedStacks = stackState(fresh);
            for (int pass = 1; pass <= 2; pass++) {
                quiet(() -> { running.loadGame(10); return null; });
                check("initialized direct native load " + pass + " replaces every stack, site and housing cohort in the same manager",
                        running.getLoadFailure() == null && running.getBuildingManager() == buildings
                                && stackState(running).equals(expectedStacks));
            }

            quiet(() -> { running.loadGameSave(10); return null; });
            double cash = running.getCash(), factor = 100;
            check("unit reset fixture starts in native unit one and really reforms the city's money",
                    running.getDenomination().getUnit() == 1 && quiet(() -> running.reformCurrencyForTest(factor))
                            && running.getDenomination().getUnit() == factor
                            && Math.abs(running.getCash() * factor - cash) <= Math.abs(cash) * 1e-12);
            Game floorControl = new Game(files);
            quiet(() -> { floorControl.loadGameSave(10); return null; });
            double freshFloor = floorStock(floorControl);
            check("real reform moves the capital-flow floor below the native half-floor probe",
                    freshFloor == 0 && floorStock(running) > 0);
            Object capital = running.getCapitalFlows(), denomination = running.getDenomination();
            quiet(() -> { running.loadGame(10); return null; });
            check("direct native unit-one load restores the capital-flow floor in the existing managers",
                    running.getLoadFailure() == null && running.getCapitalFlows() == capital
                            && running.getDenomination() == denomination && running.getDenomination().getUnit() == 1
                            && Double.compare(floorStock(running), freshFloor) == 0);

            quiet(() -> { running.loadGameSave(10); return null; });
            refuseChangedNativeCatalogue(files, save, history, running);
        } finally {
            Files.write(files.saveFile(10), save);
            Files.write(files.historyFile(10), history);
            Currency.use(previous);
        }
    }

    /** A floor must change a public capital-flow outcome, rather than merely a private field. */
    private static double floorStock(Game city) {
        CapitalFlows flows = city.getCapitalFlows();
        flows.reset();
        flows.setStockForTest(CapitalFlows.MIN_STOCK / 2);
        flows.takeMonth(0, 0, 0, 0, 0, Double.MAX_VALUE, 0, false, false, city.getMonth() + 1);
        return flows.getStock();
    }

    private static void refuseChangedNativeCatalogue(GameFiles files, byte[] save, byte[] history, Game running) throws Exception {
        HousingInventory.Holding held = running.getBuildingManager().getHousingInventory().forSave().stream()
                .filter(h -> h.occupied > 0 || h.owned > 0).findFirst().orElseThrow();
        BuildingsTemplate template = running.getBuildingManager().getTemplate(held.recipe);
        HousingRecipe recipe = template.getHousingRecipe();
        List<HousingRecipe.Dwelling> renamed = recipe.mix().stream().map(d -> d.id().equals(held.dwelling)
                ? new HousingRecipe.Dwelling(d.id() + "-changed", d.count(), d.capacity(), d.area(), d.bedrooms(),
                        d.quality(), d.privateParking(), d.includedParking(), d.costWeight()) : d).toList();
        template.setHousingRecipe(new HousingRecipe(recipe.form(), renamed, recipe.sharedParking()));
        boolean savedClass = false;
        for (var row : object(save).getAsJsonArray("housingInventory")) {
            JsonObject h = row.getAsJsonObject();
            if (h.get("recipe").getAsInt() == held.recipe && h.get("dwelling").getAsString().equals(held.dwelling)) savedClass = true;
        }
        check("catalogue refusal fixture changes a saved occupied dwelling id while retaining physical doors and capacity",
                savedClass && !template.getHousingRecipe().equals(recipe)
                        && template.getHousingRecipe().doors() == recipe.doors()
                        && template.getHousingRecipe().capacity() == recipe.capacity());
        JsonObject incoming = object(save);
        incoming.addProperty("month", running.getMonth() + 7);
        incoming.addProperty("cash", running.getCash() + 12345);
        incoming.addProperty("currencyName", "Restore fixture dollar");
        incoming.addProperty("currencyPlural", "Restore fixture dollars");
        incoming.addProperty("currencyCode", "RFS");
        incoming.addProperty("currencySymbol", "R$");
        incoming.addProperty("currencyQualified", "RF$");
        byte[] incomingBytes = bytes(incoming), map = Files.readAllBytes(files.mapFile(10));
        Files.write(files.saveFile(10), incomingBytes);
        Object[] managers = activeManagers(running);
        JsonObject before = figures(running), stacks = stackState(running);
        double unit = running.getDenomination().getUnit();
        var catalogueGson = new GsonBuilder().serializeSpecialFloatingPointValues().create();
        var catalogueBefore = catalogueGson.toJsonTree(running.getBuildingManager().getTemplates());
        Currency writing = Currency.writing(), money = running.getCurrency();
        ByteArrayOutputStream log = new ByteArrayOutputStream();
        PrintStream old = System.out;
        try (PrintStream capture = new PrintStream(log, true, StandardCharsets.UTF_8)) {
            System.setOut(capture);
            running.loadGame(10);
        } finally { System.setOut(old); }
        check("direct load refuses the active catalogue mismatch before changing managers, world, stacks, inventory, cash, month or currency",
                running.getLoadFailure() != null && !running.getLoadFailure().isBlank()
                        && sameManagers(managers, activeManagers(running)) && before.equals(figures(running))
                        && stacks.equals(stackState(running)) && running.getCurrency() == money && Currency.writing() == writing
                        && running.getDenomination().getUnit() == unit
                        && catalogueBefore.equals(catalogueGson.toJsonTree(running.getBuildingManager().getTemplates())));
        check("active catalogue refusal preserves every source byte and creates neither originals nor a success log",
                Arrays.equals(incomingBytes, Files.readAllBytes(files.saveFile(10)))
                        && Arrays.equals(history, Files.readAllBytes(files.historyFile(10)))
                        && Arrays.equals(map, Files.readAllBytes(files.mapFile(10))) && originalCount(files) == 0
                        && !log.toString(StandardCharsets.UTF_8).contains("loaded successfully")
                        && !log.toString(StandardCharsets.UTF_8).contains("Converted"));
        check("active catalogue refusal reports one clear preparation failure",
                log.toString(StandardCharsets.UTF_8).lines()
                        .filter(line -> line.contains("Corrupt save in " + GameFiles.slotLabel(10))).count() == 1);
    }

    private static Object[] activeManagers(Game city) {
        return new Object[] {city.getBuildingManager(), city.getHistorySave(), city.getWorld(), city.getWorldEconomy(),
                city.getEconomyManager(), city.getPopulationManager(), city.getDebtManager(), city.getSectors(), city.getMarkets(),
                city.getInfrastructureManager(), city.getLandManager(), city.getServicesManager(), city.getLabourMarket(),
                city.getCapitalFlows(), city.getDenomination(), city.getHouseholdBalance(), city.getHouseholds(), city.getBondMarket(),
                city.getBuildingManager().getHousingInventory(), city.getSectors().realEstate().housingMarket()};
    }

    private static boolean sameManagers(Object[] before, Object[] after) {
        for (int k = 0; k < before.length; k++) if (before[k] != after[k]) return false;
        return true;
    }

    private record StackRow(int id, long quantity, long construction, double progress, double materials, double contract) { }
    private static JsonObject stackState(Game city) {
        BuildingManager buildings = city.getBuildingManager();
        var gson = new GsonBuilder().create();
        JsonObject state = new JsonObject();
        state.add("rows", gson.toJsonTree(buildings.getStacksView().stream().map(s -> new StackRow(s.getBuilding().getId(),
                s.getQuantity(), s.getUnderConstruction(), s.getConstructionProgress(), s.getMaterialsOwed(), s.getContractValue())).toList()));
        state.add("order", gson.toJsonTree(buildings.stackOrder()));
        state.add("inventory", gson.toJsonTree(buildings.getHousingInventory().forSave()));
        state.add("lots", gson.toJsonTree(buildings.getLotsById()));
        state.add("unfitted", gson.toJsonTree(buildings.getUnfittedById()));
        return state;
    }

    /** Old graphs and old rolling GDP must not survive a load whose optional history cannot be read. */
    private static void missingNativeHistory(GameFiles files, byte[] save, byte[] history, Game fresh) throws Exception {
        Currency previous = Currency.writing();
        double[] savedAccounts = fresh.getEconomyManager().getNationalAccountsState();
        List<PartnerTrade.Table> savedPartners = List.copyOf(fresh.getPartnerTrade().history());
        JsonObject withoutRolling = object(save);
        withoutRolling.remove("gdpRolling");
        try {
            Game running = new Game(files);
            for (boolean damaged : List.of(false, true)) {
                String kind = damaged ? "damaged" : "missing";
                Files.write(files.saveFile(10), save);
                Files.write(files.historyFile(10), history);
                quiet(() -> { running.loadGameSave(10); return null; });
                check(kind + " history fixture begins with its exact native partner tables and its own graphs and rolling GDP",
                        !running.getHistorySave().getMonth().isEmpty() && !running.getHistorySave().getGdp().isEmpty()
                                && running.getPartnerTrade() != null && running.getPartnerTrade().history().equals(savedPartners)
                                && running.getHistorySave().getTradeByPartner().equals(savedPartners)
                                && !running.getEconomyManager().getNationalAccounts().getHistory().isEmpty());
                Files.write(files.saveFile(10), bytes(withoutRolling));
                if (damaged) Files.writeString(files.historyFile(10), "{damaged native history");
                else Files.delete(files.historyFile(10));
                Object[] managers = activeManagers(running);
                quiet(() -> { running.loadGame(10); return null; });
                check("direct native load with " + kind + " history seeds only its own point and current GDP while restoring saved account state",
                        running.getLoadFailure() == null && sameManagers(managers, activeManagers(running))
                                && freshOwnPoint(running) && running.getEconomyManager().getNationalAccounts().getHistory().size() == 1
                                && Double.compare(running.getEconomyManager().getNationalAccounts().getHistory().get(0),
                                        running.getEconomyManager().getMonthGdp()) == 0
                                && Arrays.equals(savedAccounts, running.getEconomyManager().getNationalAccountsState()));

                Files.write(files.saveFile(10), save);
                Files.write(files.historyFile(10), history);
                quiet(() -> { running.loadGameSave(10); return null; });
                double[] accountsBefore = running.getEconomyManager().getNationalAccountsState();
                if (damaged) Files.writeString(files.historyFile(10), "{damaged native history");
                else Files.delete(files.historyFile(10));
                quiet(() -> { running.loadHistory(10); return null; });
                check("public loadHistory with " + kind + " history seeds its own point without changing account state",
                        freshOwnPoint(running) && Arrays.equals(accountsBefore, running.getEconomyManager().getNationalAccountsState()));
            }
        } finally {
            Files.write(files.saveFile(10), save);
            Files.write(files.historyFile(10), history);
            Currency.use(previous);
        }
    }

    /** Resource refusal is tested before the large real-payload probe can exhaust the harness heap. */
    private static void nativeResourceRegressions(byte[] save, byte[] history) throws Exception {
        GameFiles files = GameFiles.scratch("SAVE1-resource-refusal");
        Files.createDirectories(files.savesDirectory());
        Files.write(files.saveFile(10), save);
        Files.write(files.historyFile(10), history);
        Game running = new Game(files);
        quiet(() -> { running.loadGameSave(10); return null; });
        Object[] managers = activeManagers(running);
        JsonObject before = figures(running);
        int from = GameVersion.SAVE_FORMAT;
        for (boolean caused : List.of(false, true)) {
            SaveConversions.Step exhausted = (s, h) -> {
                s.addProperty("cash", running.getCash() + 12345);
                OutOfMemoryError problem = new OutOfMemoryError("SAVE1 synthetic converter exhaustion");
                if (caused) throw new com.google.gson.JsonParseException("Gson wrapped resource exhaustion", problem);
                throw problem;
            };
            try (var ignored = SaveConversions.testing(from, from + 1, Map.of(from, exhausted))) {
                for (boolean direct : List.of(false, true)) {
                    Currency writing = Currency.writing();
                    boolean refused;
                    try {
                        quiet(() -> { if (direct) running.loadGame(10); else running.loadGameSave(10); return null; });
                        refused = running.getLoadFailure() != null;
                    } catch (OutOfMemoryError escaped) {
                        refused = false; // A production escape is a failed assertion, not the end of this fixture.
                    }
                    check((caused ? "caused" : "direct") + " OOM is refused by " + (direct ? "direct" : "menu")
                                    + " load before changing managers, money, date, currency or source files",
                            refused && sameManagers(managers, activeManagers(running)) && before.equals(figures(running))
                                    && Currency.writing() == writing && Arrays.equals(save, Files.readAllBytes(files.saveFile(10)))
                                    && Arrays.equals(history, Files.readAllBytes(files.historyFile(10))) && originalCount(files) == 0);
                }
            }
        }

        for (boolean caused : List.of(false, true)) {
            for (boolean direct : List.of(false, true)) {
                quiet(() -> { running.loadGameSave(10); return null; });
                Object[] nativeManagers = activeManagers(running);
                JsonObject nativeFigures = figures(running);
                Currency writing = Currency.writing();
                try (var ignored = SaveConversions.testingHistoryRead(() -> {
                    OutOfMemoryError failure = new OutOfMemoryError("SAVE1 native history parser exhaustion");
                    if (caused) throw new com.google.gson.JsonParseException("Gson wrapped native history exhaustion", failure);
                    throw failure;
                })) {
                    boolean refused;
                    try {
                        quiet(() -> { if (direct) running.loadGame(10); else running.loadGameSave(10); return null; });
                        refused = running.getLoadFailure() != null;
                    } catch (OutOfMemoryError escaped) { refused = false; }
                    check((caused ? "caused" : "direct") + " native history OOM refuses " + (direct ? "direct" : "menu")
                                    + " load instead of treating history as damaged",
                            refused && sameManagers(nativeManagers, activeManagers(running)) && nativeFigures.equals(figures(running))
                                    && Currency.writing() == writing && Arrays.equals(save, Files.readAllBytes(files.saveFile(10)))
                                    && Arrays.equals(history, Files.readAllBytes(files.historyFile(10))) && originalCount(files) == 0);
                }
            }
        }
        quiet(() -> { running.loadGameSave(10); return null; });

        r19LegacyHistoryResourceBoundary(running, files, save, history);

        // TempDirs caches its run root: changing java.io.tmpdir alone would not cause the failure.
        Path blocker = files.getDirectory().resolve("unavailable-temp-root");
        Files.writeString(blocker, "a file cannot contain a validation scratch directory");
        var rootField = TempDirs.class.getDeclaredField("runRoot");
        rootField.setAccessible(true);
        Object previousRoot = rootField.get(null);
        String previousProperty = System.getProperty("java.io.tmpdir");
        List<Path> entries;
        try (var paths = Files.walk(files.getDirectory())) { entries = paths.sorted().toList(); }
        try {
            rootField.set(null, blocker);
            System.setProperty("java.io.tmpdir", blocker.toString());
            boolean unavailable = false;
            try { TempDirs.create("SAVE1-must-fail"); } catch (IOException expected) { unavailable = true; }
            check("native no-temp fixture really refuses creation of a new TempDirs directory", unavailable);
            quiet(() -> { running.loadGameSave(10); return null; });
            List<Path> after;
            try (var paths = Files.walk(files.getDirectory())) { after = paths.sorted().toList(); }
            check("healthy native load needs no writable validation temp, new files or conversion originals",
                    running.getLoadFailure() == null && before.equals(figures(running)) && entries.equals(after)
                            && Arrays.equals(save, Files.readAllBytes(files.saveFile(10)))
                            && Arrays.equals(history, Files.readAllBytes(files.historyFile(10))) && originalCount(files) == 0);
        } finally {
            rootField.set(null, previousRoot);
            if (previousProperty == null) System.clearProperty("java.io.tmpdir");
            else System.setProperty("java.io.tmpdir", previousProperty);
        }

        GameFiles damagedFiles = GameFiles.scratch("SAVE1-retain-unreadable-history");
        Files.createDirectories(damagedFiles.savesDirectory());
        Files.write(damagedFiles.saveFile(10), save);
        byte[] damaged = "{SAVE1 native history that cannot be parsed".getBytes(StandardCharsets.UTF_8);
        Files.write(damagedFiles.historyFile(10), damaged);
        Game recovered = new Game(damagedFiles);
        quiet(() -> { recovered.loadGameSave(10); return null; });
        check("damaged-history recovery opens the native city with its own first point", recovered.getLoadFailure() == null
                && recovered.getMonth() == before.get("month").getAsInt() && freshOwnPoint(recovered));
        JsonObject recoveredBefore = figures(recovered);
        Object[] recoveredManagers = activeManagers(recovered);
        GameFiles.Result immediate = quiet(() -> recovered.prepareSaveForChecks(10, "recovered before any new history").write());
        boolean immediateOriginal = false;
        try (var paths = Files.list(damagedFiles.savesDirectory())) {
            for (Path path : paths.filter(p -> p.getFileName().toString().endsWith(".original")).toList())
                if (Files.isRegularFile(path) && Arrays.equals(damaged, Files.readAllBytes(path))) immediateOriginal = true;
        }
        check("fresh-point recovery immediately saves a whole owned pair while preserving exact unreadable history and its permanent original",
                immediate.whole() && immediateOriginal
                        && recoveredBefore.equals(figures(recovered)) && !recovered.getHistorySave().isUntrusted()
                        && rawHistoryKept(damagedFiles, 10, damaged) && noBackupBundle(damagedFiles, 10)
                        && savedPairTokenMatches(damagedFiles, 10));
        quiet(() -> { ReplayCheck.clockMonth(recovered); return null; });
        check("the recovered source city conserves money through one real month and records its own first fresh history point",
                recovered.getMonth() == recoveredBefore.get("month").getAsInt() + 1 && audited(recovered)
                        && sameManagers(recoveredManagers, activeManagers(recovered))
                        && recovered.getHistorySave().getMonth().equals(List.of(recovered.getMonth() - 1, recovered.getMonth()))
                        && recovered.getHistorySave().writeProblem(recovered.getMonth()) == null
                        && rawHistoryKept(damagedFiles, 10, damaged));
        boolean writes = quiet(() -> recovered.prepareSaveForChecks(10, "recovered once").write().whole());
        writes &= quiet(() -> recovered.prepareSaveForChecks(10, "recovered twice").write().whole());
        boolean kept = false;
        try (var paths = Files.list(damagedFiles.savesDirectory())) {
            for (Path path : paths.filter(p -> p.getFileName().toString().endsWith(".original")).toList())
                if (Files.isRegularFile(path) && Arrays.equals(damaged, Files.readAllBytes(path))) kept = true;
        }
        check("two saves after damaged-history recovery retain the exact unreadable original permanently", writes && kept);
    }

    /** Frozen native bytes replace thousands of repeated simulation months in this old-age regression. */
    private static void oldTownRegression() throws Exception {
        Path directory = Path.of("src/main/resources/save-regressions/68/oldtown-6025");
        if (!Files.isDirectory(directory)) directory = Path.of("target/classes/save-regressions/68/oldtown-6025");
        JsonObject manifest = JsonParser.parseString(Files.readString(directory.resolve("manifest.json"))).getAsJsonObject();
        GameFiles files = GameFiles.scratch("SAVE1-oldtown-6025");
        Files.createDirectories(files.savesDirectory());
        JsonObject save = manifest.getAsJsonObject("save"), history = manifest.getAsJsonObject("history");
        Path saveArchive = directory.resolve(save.get("file").getAsString());
        Path historyArchive = directory.resolve(history.get("file").getAsString());
        boolean archiveHashes = fixtureArchiveMatches(saveArchive, save) && fixtureArchiveMatches(historyArchive, history);
        check("post-fold native save and history archives match their frozen provenance", archiveHashes);
        if (!archiveHashes) return;
        inflateFixture(saveArchive, files.saveFile(10));
        inflateFixture(historyArchive, files.historyFile(10));
        String originalSave = fileHash(files.saveFile(10)), originalHistory = fileHash(files.historyFile(10));
        check("post-fold native source bytes match the uncompressed hashes and sizes",
                originalSave.equals(save.get("rawSHA256").getAsString())
                        && originalHistory.equals(history.get("rawSHA256").getAsString())
                        && Files.size(files.saveFile(10)) == save.get("rawBytes").getAsLong()
                        && Files.size(files.historyFile(10)) == history.get("rawBytes").getAsLong());
        Game loaded = new Game(files);
        if (!SaveConversions.canRead(68)) {
            quiet(() -> { loaded.loadGameSave(10); return null; });
            check("post-fold historical format outside the readable floor is refused with every source byte intact",
                    loaded.getLoadFailure() != null && !files.slotIsLoadable(10)
                            && originalSave.equals(fileHash(files.saveFile(10)))
                            && originalHistory.equals(fileHash(files.historyFile(10))) && originalCount(files) == 0);
            return;
        }
        largeHeaderPair(files);
        SavedHistory.Metadata rawCity = SavedHistory.read(files.saveFile(10), false);
        SavedHistory.Metadata rawHistory = SavedHistory.read(files.historyFile(10), true);
        HistorySave rawFolded = SaveConversions.prepare(files, 10).history();
        boolean rawShape = rawFolded.months() == 6003 && rawFolded.yearlyPoints() == 2 && !rawFolded.getDebtSurveys().isEmpty()
                && rawCity.cityId == null && rawCity.pairToken == null && rawHistory.cityId == null && rawHistory.pairToken == null
                && rawFolded.getCityId() != null && rawFolded.getSavePairToken() == null;
        String rawDigest = historyDigest(rawFolded);
        int rawSurveys = rawFolded.getDebtSurveys().size();
        foldedCoverageChecks(rawFolded);
        r19FoldedMoneyWindows(rawFolded, rawDigest);
        rawFolded = null;
        check("post-fold frozen payload still parses its exact 6003 rows, two folded years and debt surveys", rawShape);
        quiet(() -> { loaded.loadGameSave(10); return null; });
        boolean intact = loaded.getLoadFailure() == null && loaded.getMonth() == 6025
                && loaded.getPopulationManager().getPopulation() == 363
                && Double.compare(loaded.getCash(), 1025479660405.2803) == 0
                && rawShape && loaded.getHistorySave().months() == 6003 && loaded.getHistorySave().yearlyPoints() == 2
                && loaded.getHistorySave().getDebtSurveys().size() == rawSurveys
                && rawDigest.equals(historyDigest(loaded.getHistorySave()));
        check("post-fold honest native month 6025 retains all 6003 graph rows two folded years debt surveys and exact figures", intact);
        String adoptedIdentity = loaded.getHistorySave().getCityId();
        quiet(() -> { loaded.loadGameSave(10); return null; });
        check("post-fold repeated unmarked load retains its stable adopted identity without writing frozen source bytes",
                adoptedIdentity != null && adoptedIdentity.equals(loaded.getHistorySave().getCityId()));
        check("post-fold load preserves the frozen native source bytes", originalSave.equals(fileHash(files.saveFile(10)))
                && originalHistory.equals(fileHash(files.historyFile(10))));
        if (!intact) return; // Do not erase the reproduction by resaving an incorrectly restored history.
        r19VolatilityFailure(files);
        r19VolatilityClose(loaded);
        check("post-fold native continuation reaches month 6026 with its money audit", loaded.getMonth() == 6026 && audited(loaded));
        JsonObject expected = figures(loaded);
        int rows = loaded.getHistorySave().months(), years = loaded.getHistorySave().yearlyPoints();
        int surveys = loaded.getHistorySave().getDebtSurveys().size();
        String graphDigest = historyDigest(loaded.getHistorySave());
        boolean writes = quiet(() -> loaded.prepareSaveForChecks(10, "OldTown retained once").write().whole());
        writes &= quiet(() -> loaded.prepareSaveForChecks(10, "OldTown retained twice").write().whole());
        check("post-fold continuation saves its model and history twice through the real writer", writes);
        quiet(() -> { loaded.loadGame(10); return null; });
        check("post-fold save and reload preserve every graph, debt survey and exact city figure",
                loaded.getLoadFailure() == null && expected.equals(figures(loaded))
                        && loaded.getHistorySave().months() == rows && loaded.getHistorySave().yearlyPoints() == years
                        && loaded.getHistorySave().getDebtSurveys().size() == surveys
                        && graphDigest.equals(historyDigest(loaded.getHistorySave())));
        check("post-fold native save persists its stable adopted identity in both disk members and reload",
                adoptedIdentity.equals(object(Files.readAllBytes(files.saveFile(10))).get("cityId").getAsString())
                        && adoptedIdentity.equals(loaded.getHistorySave().getCityId()));
        check("post-fold continuation never changes the frozen source archives",
                fixtureArchiveMatches(saveArchive, save) && fixtureArchiveMatches(historyArchive, history));
    }

    private static int r19VolatilityAnchor(Game city) {
        try {
            var method = Game.class.getDeclaredMethod("volatilityThroughMonth");
            method.setAccessible(true);
            return (int) method.invoke(city);
        } catch (ReflectiveOperationException failure) {
            throw new AssertionError(failure);
        }
    }

    /** Counts actual adjacent observations by the estimators' existing admission rules. */
    private static int r19VolatilityChanges(double[] values, boolean positive) {
        int count = 0;
        for (int i = 1; i < values.length; i++)
            if (Double.isFinite(values[i - 1]) && Double.isFinite(values[i])
                    && (!positive || values[i - 1] > 0 && values[i] > 0)) count++;
        return count;
    }

    /** Observe the existing genuine 6025-to-6026 close; this adds no model month. */
    private static void r19VolatilityClose(Game city) throws Exception {
        int previous = city.getMonth();
        String digest = historyDigest(city.getHistorySave());
        String bankPrice = HistorySave.priceKey(Equity.COMPANIES[Equity.BANK]);
        int[] seen = new int[3];
        boolean[] exact = {true, true, true};
        city.historyRecordProbeForTest = stage -> {
            if (stage < 0 || stage >= seen.length) throw new AssertionError("unknown history-record stage " + stage);
            seen[stage]++;
            HistorySave history = city.getHistorySave();
            int through = stage == 0 ? previous : previous + 1;
            double[] prices = r19Calendar(history, bankPrice, through, TreasuryFund.VOLATILITY_MONTHS + 1);
            double[] rates = r19Calendar(history, "interestRate", through, CallTree.VOL_MONTHS + 1);
            exact[stage] &= city.getMonth() == previous + 1 && r19VolatilityAnchor(city) == through
                    && history.getMonth().get(history.months() - 1) == through
                    && r19VolatilityChanges(prices, true) == TreasuryFund.VOLATILITY_MONTHS
                    && r19VolatilityChanges(rates, false) == CallTree.VOL_MONTHS
                    && r19Same(city.bankVolatility(), TreasuryFund.annualVolatility(prices))
                    && r19Same(city.rateVolatility(), CallTree.volatility(rates));
            if (stage == 0) {
                try { exact[stage] &= digest.equals(historyDigest(history)); }
                catch (Exception failure) { throw new AssertionError(failure); }
            }
        };
        try {
            quiet(() -> { city.toggleNextMonth(); return null; });
        } finally {
            city.historyRecordProbeForTest = null;
        }
        check("R19 contiguous pre-record close retains all twelve bank returns and sixty rate changes through the previous completed month",
                seen[0] == 1 && exact[0]);
        check("R19 recording includes the genuine current interest and share-price samples before valuing the fund",
                seen[1] == 1 && exact[1]);
        check("R19 completed close keeps the current calendar anchor and the same genuine estimator observations",
                seen[2] == 1 && exact[2] && r19VolatilityAnchor(city) == city.getMonth());
    }

    /** One failed attempted close on a disposable native copy, with no additional completed month. */
    private static void r19VolatilityFailure(GameFiles source) throws Exception {
        Map<String, String> sourceBytes = ReplayCheck.hashes(source.getDirectory());
        GameFiles files = GameFiles.scratch("SAVE1-R19-volatility-failure");
        r18CopyFolder(source, files);
        Game city = new Game(files);
        quiet(() -> { city.loadGameSave(10); return null; });
        int previous = city.getMonth();
        String digest = historyDigest(city.getHistorySave());
        RuntimeException fault = new IllegalStateException("R19 pre-record phase fault");
        boolean[] pending = {false}, escaped = {false};
        city.historyRecordProbeForTest = stage -> {
            if (stage == 0) {
                pending[0] = r19VolatilityAnchor(city) == previous && city.getMonth() == previous + 1;
                throw fault;
            }
        };
        try {
            quiet(() -> {
                try { city.toggleNextMonth(); }
                catch (RuntimeException failure) { escaped[0] = failure == fault; }
                return null;
            });
        } finally {
            city.historyRecordProbeForTest = null;
        }
        check("R19 a failed attempted close clears the transient volatility phase without adding history or changing the frozen source",
                city.getLoadFailure() == null && previous == 6025 && pending[0] && escaped[0]
                        && city.getMonth() == previous + 1 && r19VolatilityAnchor(city) == city.getMonth()
                        && digest.equals(historyDigest(city.getHistorySave()))
                        && sourceBytes.equals(ReplayCheck.hashes(source.getDirectory())));
    }

    /** Independent calendar controls on the real frozen 6003-row history; no fixture observations are invented. */
    private static void r19FoldedMoneyWindows(HistorySave history, String digest) throws Exception {
        int firstEnd = history.getMonth().get(0), width = history.monthsIn(0);
        int lastFold = history.yearlyPoints() - 1, foldEnd = history.getMonth().get(lastFold), foldWidth = history.monthsIn(lastFold);
        int last = history.getMonth().get(history.months() - 1);
        check("R19 calendar controls use the genuine frozen 6003 rows at month6025 and its native eleven- and twelve-month folds",
                history.months() == 6003 && last == 6025 && history.yearlyPoints() == 2 && width == YearBook.MONTHS_A_YEAR - 1
                        && foldWidth == YearBook.MONTHS_A_YEAR);
        String bankPrice = HistorySave.priceKey(Equity.COMPANIES[Equity.BANK]);
        int[][] windows = {{firstEnd, width}, {firstEnd - 2, 5}, {foldEnd + 1, YearBook.MONTHS_A_YEAR},
                {last + 3, YearBook.MONTHS_A_YEAR}, {firstEnd - width, 3}, {last, 0}};
        for (int[] window : windows) {
            boolean exact = true;
            for (String key : List.of("gdp", "surplus", "revenue", "cityCapital", "priceIndex", "interestRate", bankPrice, "R19MissingSeries")) {
                exact &= r19SameWindow(history.monthlyWindow(key, window[0], window[1]), r19Calendar(history, key, window[0], window[1]));
                double sum = 0;
                for (double value : r19Calendar(history, key, window[0], window[1])) sum += r19Recorded(value);
                exact &= r19Same(history.recentTotal(key, window[1], window[0]), sum);
            }
            check("R19 frozen folded calendar window through " + window[0] + " over " + window[1] + " months clips FLOW weights and retains unavailable dates", exact);
        }
        double[] rawGdp = history.raw("gdp");
        check("R19 a clipped frozen FLOW contributes eleven represented monthly averages rather than an entire stored year",
                !Double.isNaN(rawGdp[lastFold]) && r19Same(history.recentTotal("gdp", foldWidth - 1, foldEnd),
                        rawGdp[lastFold] / foldWidth * (foldWidth - 1)));
        double[] nominal = YearBook.gdpYear(history), real = YearBook.realGdpYear(history);
        boolean years = true;
        for (int i : new int[] {0, lastFold, lastFold + 1, history.months() - 1}) {
            int through = history.getMonth().get(i);
            years &= r19Same(nominal[i], r19OutputYear(history, through, false))
                    && r19Same(real[i], r19OutputYear(history, through, true));
        }
        double[] growth = YearBook.realGrowth(history);
        for (int count : new int[] {1, 13, history.months()})
            years &= Arrays.equals(YearBook.realGrowthTail(history, count), Arrays.copyOfRange(growth, growth.length - count, growth.length));
        check("R19 frozen folded rolling years use represented intervals and growth tails equal the complete series exactly", years);
        check("R19 frozen folded financial windows keep native volatility samples and worst provisions without changing history",
                r19Same(TreasuryFund.annualVolatility(history.monthlyWindow(bankPrice, last, TreasuryFund.VOLATILITY_MONTHS + 1)),
                        TreasuryFund.annualVolatility(r19Calendar(history, bankPrice, last, TreasuryFund.VOLATILITY_MONTHS + 1)))
                        && r19Same(CallTree.volatility(history.monthlyWindow("interestRate", last, CallTree.VOL_MONTHS + 1)),
                                CallTree.volatility(r19Calendar(history, "interestRate", last, CallTree.VOL_MONTHS + 1)))
                        && r19Same(history.worstYear("bankProvisions"), r19WorstProvisions(history))
                        && digest.equals(historyDigest(history)));
    }

    /** Native folded width, expanded months and a real gap distinguish coverage from physical point count. */
    private static void foldedCoverageChecks(HistorySave nativeHistory) {
        int end = nativeHistory.getMonth().get(0), width = nativeHistory.monthsIn(0);
        SavedHistory.Metadata folded = SavedHistory.of(nativeHistory).through(end);
        SavedHistory.Metadata monthly = new SavedHistory.Metadata(); monthly.axis = true;
        for (int month = end - width + 1; month <= end; month++) monthly.months.add(month);
        monthly.lastMonth = end;
        check("native fold's " + width + " represented months contain and are contained by the same individual months",
                width > 1 && folded.contains(monthly) && monthly.contains(folded)
                        && !SavedHistory.better(folded, monthly) && !SavedHistory.better(monthly, folded));
        monthly.months.remove(monthly.months.size() / 2);
        check("a gap inside the native folded interval cannot replace its complete coverage despite the same final month",
                folded.contains(monthly) && !monthly.contains(folded) && SavedHistory.better(folded, monthly));
    }

    /** Compare the real native header against the old streaming DTO path on identical warmed input. */
    private static void largeHeaderPair(GameFiles files) throws Exception {
        try (var reader = Files.newBufferedReader(files.saveFile(10))) {
            new com.google.gson.Gson().fromJson(reader, SaveHeader.class);
        }
        files.readHeader(10);
        long baselineStart = System.nanoTime();
        SaveHeader baseline;
        try (var reader = Files.newBufferedReader(files.saveFile(10))) {
            baseline = new com.google.gson.Gson().fromJson(reader, SaveHeader.class);
        }
        double baselineMs = (System.nanoTime() - baselineStart) / 1e6;
        long candidateStart = System.nanoTime();
        SaveHeader actual = files.readHeader(10);
        double candidateMs = (System.nanoTime() - candidateStart) / 1e6;
        check("post-fold native header displays the exact streamed month, population, cash and source format", actual != null
                && baseline != null && actual.getMonth() == 6025 && actual.getMonth() == baseline.getMonth()
                && actual.getPopulation() == 363 && actual.getPopulation() == baseline.getPopulation()
                && Double.compare(actual.getCash(), baseline.getCash()) == 0 && actual.getSaveFormat() == 68);
        System.out.printf(java.util.Locale.ROOT, "SAVE1 post-fold header paired baseline %.1f ms, native %.1f ms, ratio %.3f%n",
                baselineMs, candidateMs, candidateMs / baselineMs);
        String label = "SAVE1 post-fold native header costs at most twice the paired streaming header";
        boolean timely = Timing.within(candidateMs, 2 * baselineMs);
        System.out.println(label + " " + Timing.verdict(timely, label));
        if (!timely) fails++;
        // The young native probe identifies the unsafe full-tree implementation without risking
        // a 125 MB city plus 66 MB history tree in the harness heap just to report the same red.
        check("post-fold supported old header has a metadata-only route before reading the large native payload",
                oldHeadersAvoidFullConversion);
        if (!oldHeadersAvoidFullConversion) return;
        java.lang.management.ThreadMXBean platform = java.lang.management.ManagementFactory.getThreadMXBean();
        if (!(platform instanceof com.sun.management.ThreadMXBean allocations)
                || !allocations.isThreadAllocatedMemorySupported()) {
            check("post-fold header pair has an exact current-thread allocation counter", false);
            return;
        }
        boolean wasEnabled = allocations.isThreadAllocatedMemoryEnabled();
        allocations.setThreadAllocatedMemoryEnabled(true);
        try {
            long thread = Thread.currentThread().threadId();
            long start = allocations.getThreadAllocatedBytes(thread);
            SaveHeader nativeHeader = files.readHeader(10);
            long nativeBytes = allocations.getThreadAllocatedBytes(thread) - start;
            int from = baseline.getSaveFormat();
            int[] fullConversions = { 0 }, historyReads = { 0 };
            try (var ignored = SaveConversions.testing(from, from + 1, Map.of(from, (s, h) -> fullConversions[0]++),
                    Map.of(from, new SaveConversions.HeaderStep(Set.of(), metadata -> { })));
                 var history = SaveConversions.testingHistoryRead(() -> {
                     historyReads[0]++;
                     throw new IllegalStateException("SAVE1 large menu header must not read optional history");
                 })) {
                files.readHeader(10); // Warm the supported-old route separately from the native route.
                start = allocations.getThreadAllocatedBytes(thread);
                SaveHeader old = files.readHeader(10);
                long oldBytes = allocations.getThreadAllocatedBytes(thread) - start;
                check("post-fold supported old header projects exact native figures without its full converter or history",
                        nativeHeader != null && projectedHeader(old, from, nativeHeader.getMonth(), nativeHeader.getCash(),
                                nativeHeader.getPopulation()) && fullConversions[0] == 0 && historyReads[0] == 0);
                check("post-fold supported old header allocation stays within twice native streaming plus 64 KiB",
                        oldBytes <= 2 * nativeBytes + 64 * 1024);
                System.out.printf(java.util.Locale.ROOT, "SAVE1 post-fold header allocated native %d, supported-old %d bytes%n",
                        nativeBytes, oldBytes);
            }
        } finally { allocations.setThreadAllocatedMemoryEnabled(wasEnabled); }
    }

    private static void inflateFixture(Path archive, Path target) throws IOException {
        try (var in = new GZIPInputStream(Files.newInputStream(archive))) { Files.copy(in, target); }
    }

    private static String fileHash(Path path) throws Exception {
        MessageDigest digest = MessageDigest.getInstance("SHA-256");
        try (var in = Files.newInputStream(path); var out = new DigestOutputStream(OutputStream.nullOutputStream(), digest)) {
            in.transferTo(out);
        }
        return HexFormat.of().formatHex(digest.digest());
    }

    private static boolean fixtureArchiveMatches(Path path, JsonObject expected) throws Exception {
        return Files.size(path) == expected.get("gzipBytes").getAsLong()
                && fileHash(path).equals(expected.get("gzipSHA256").getAsString());
    }

    private static String historyDigest(HistorySave history) throws Exception {
        MessageDigest digest = MessageDigest.getInstance("SHA-256");
        try (var out = new java.io.OutputStreamWriter(new DigestOutputStream(OutputStream.nullOutputStream(), digest), StandardCharsets.UTF_8)) {
            // Every figure remains in this digest; per-write identity is proved independently by pairIdentityChecks().
            new GsonBuilder().addSerializationExclusionStrategy(new com.google.gson.ExclusionStrategy() {
                @Override public boolean shouldSkipField(com.google.gson.FieldAttributes field) {
                    return field.getDeclaringClass() == HistorySave.class
                            && (field.getName().equals("savePairToken") || field.getName().equals("cityId")
                                    || field.getName().equals("timelineId") || field.getName().equals("timelineAncestors"));
                }
                @Override public boolean shouldSkipClass(Class<?> type) { return false; }
            }).create().toJson(history, out);
        }
        return HexFormat.of().formatHex(digest.digest());
    }

    /** The native city stays loadable when only its optional sidecar has a real OS read failure. */
    private static void unreadableOptionalMap(GameFiles files, byte[] save, byte[] history, JsonObject expected,
                                             Game running) throws Exception {
        Path path = files.mapFile(10);
        byte[] map = Files.readAllBytes(path);
        String graphs = historyDigest(running.getHistorySave());
        Object buildings = running.getBuildingManager(), historyObject = running.getHistorySave();
        Object world = running.getWorld(), economy = running.getEconomyManager();
        Object people = running.getPopulationManager(), debt = running.getDebtManager();
        withUnreadableFile(path, () -> {
            check("native optional map is still a regular file but the OS refuses its bytes",
                    Files.isRegularFile(path) && fileReadFails(path));
            Game loaded = new Game(files);
            quiet(() -> { loaded.loadGameSave(10); return null; });
            check("current native young save loads exact figures while its optional map remains unreadable",
                    loaded.getLoadFailure() == null && figures(loaded).equals(expected)
                            && !loaded.hasCityMap() && fileReadFails(path));
            check("R19 OS-denied map gives its own visible notice while retaining every saved graph",
                    r19MapUnavailableNotice(loaded, files.saveFile(10))
                            && graphs.equals(historyDigest(loaded.getHistorySave())));
            int from = GameVersion.SAVE_FORMAT;
            Currency previous = Currency.writing();
            try (var ignored = SaveConversions.testing(from, from + 1, Map.of(from, (s, h) -> {
                s.addProperty("month", expected.get("month").getAsInt() + 7);
                s.addProperty("cash", expected.get("cash").getAsDouble() + 12345);
            }))) {
                quiet(() -> { running.loadGameSave(10); return null; });
                check("conversion refuses an unreadable native map original before changing the active city",
                        running.getLoadFailure() != null && running.getBuildingManager() == buildings
                                && running.getHistorySave() == historyObject && running.getWorld() == world
                                && running.getEconomyManager() == economy && running.getPopulationManager() == people
                                && running.getDebtManager() == debt && figures(running).equals(expected)
                                && Currency.writing() == previous && fileReadFails(path));
            }
        });
        check("unreadable optional map loads and refused conversion keep every native source byte and create no originals",
                Arrays.equals(save, Files.readAllBytes(files.saveFile(10)))
                        && Arrays.equals(history, Files.readAllBytes(files.historyFile(10)))
                        && Arrays.equals(map, Files.readAllBytes(path)) && originalCount(files) == 0);
    }

    /** An unreadable optional history may recover graphs, but no writer may destroy its unpreserved source. */
    private static void unreadableNativeHistory(GameFiles source, byte[] save, byte[] history, JsonObject expected) throws Exception {
        GameFiles files = GameFiles.scratch("SAVE1-locked-native-history");
        Files.createDirectories(files.savesDirectory());
        Files.write(files.saveFile(10), save);
        Files.write(files.historyFile(10), history);
        byte[] map = Files.isRegularFile(source.mapFile(10)) ? Files.readAllBytes(source.mapFile(10)) : null;
        if (map != null) Files.write(files.mapFile(10), map);
        List<Path> entries;
        try (var paths = Files.list(files.savesDirectory())) { entries = paths.sorted().toList(); }
        Path locked = files.historyFile(10);
        withUnreadableFile(locked, () -> {
            check("native young history is still a regular file but the OS refuses its bytes",
                    Files.isRegularFile(locked) && fileReadFails(locked));
            Game loaded = new Game(files);
            quiet(() -> { loaded.loadGameSave(10); return null; });
            JsonObject recovered = expected.deepCopy();
            recovered.addProperty("historyRows", 1);
            check("OS-unreadable native history recovers the exact city with its own point and its source intact",
                    loaded.getLoadFailure() == null && figures(loaded).equals(recovered) && freshOwnPoint(loaded)
                            && Arrays.equals(save, Files.readAllBytes(files.saveFile(10))) && fileReadFails(locked));
            byte[] replacement = "{SAVE1 must never overwrite an unpreserved history source".getBytes(StandardCharsets.UTF_8);
            for (Path target : List.of(files.saveFile(10), locked)) {
                String kind = target.equals(locked) ? "history" : "city";
                GameFiles.Result bytes = quiet(() -> files.write(target, replacement));
                check("byte writer refuses " + kind + " overwrite while the exact native history cannot be preserved",
                        !bytes.whole() && Arrays.equals(save, Files.readAllBytes(files.saveFile(10)))
                                && fileReadFails(locked) && originalCount(files) == 0);
                boolean[] bodyCalled = {false};
                GameFiles.Result streamed = quiet(() -> files.write(target, out -> {
                    bodyCalled[0] = true;
                    out.write("{SAVE1 streamed overwrite must never begin");
                }));
                check("streamed writer refuses " + kind + " overwrite before invoking its body when native history cannot be preserved",
                        !streamed.whole() && !bodyCalled[0] && Arrays.equals(save, Files.readAllBytes(files.saveFile(10)))
                                && fileReadFails(locked) && originalCount(files) == 0);
            }
        });
        List<Path> after;
        try (var paths = Files.list(files.savesDirectory())) { after = paths.sorted().toList(); }
        Path slotLock = files.savesDirectory().resolve("slot-10.write.lock");
        List<Path> expectedEntries = new ArrayList<>(entries);
        if (!expectedEntries.contains(slotLock)) expectedEntries.add(slotLock);
        expectedEntries.sort(Path::compareTo);
        check("unlocking native history proves all four refused writes left every source byte unchanged and only the empty slot lock was added",
                Arrays.equals(save, Files.readAllBytes(files.saveFile(10)))
                        && Arrays.equals(history, Files.readAllBytes(locked))
                        && (map == null || Arrays.equals(map, Files.readAllBytes(files.mapFile(10))))
                        && expectedEntries.equals(after) && Files.isRegularFile(slotLock) && Files.size(slotLock) == 0
                        && originalCount(files) == 0);
    }

    /** A backup repaired before the first write must supersede the damaged history's old protection digest. */
    private static void repairedNativeHistory(byte[] save, byte[] history, JsonObject expected) throws Exception {
        byte[] damaged = "{SAVE1 malformed history before restoring its healthy backup".getBytes(StandardCharsets.UTF_8);
        for (String route : List.of("menu", "direct", "history")) {
            GameFiles files = GameFiles.scratch("SAVE1-repaired-history-" + route);
            Files.createDirectories(files.savesDirectory());
            Files.write(files.saveFile(10), save);
            Files.write(files.historyFile(10), damaged);
            Path backup = files.getDirectory().resolve("healthy-history.backup");
            Files.write(backup, history);
            Game running = new Game(files);
            quiet(() -> { running.loadGameSave(10); return null; });
            check(route + " repair starts with malformed native history recovered before any writer runs",
                    running.getLoadFailure() == null && freshOwnPoint(running)
                            && Arrays.equals(damaged, Files.readAllBytes(files.historyFile(10))) && originalCount(files) == 0);
            Files.copy(backup, files.historyFile(10), java.nio.file.StandardCopyOption.REPLACE_EXISTING);
            quiet(() -> {
                if (route.equals("menu")) running.loadGameSave(10);
                else if (route.equals("direct")) running.loadGame(10);
                else running.loadHistory(10);
                return null;
            });
            JsonObject restored = expected.deepCopy();
            if (route.equals("history")) restored.addProperty("historyRows", 1);
            check(route + (route.equals("history") ? " history-only legacy repair retains its own point and whole-pair warning"
                            : " full legacy backup reload adopts every honest graph and exact city figure"),
                    running.getLoadFailure() == null && figures(running).equals(restored)
                            && (route.equals("history") ? freshOwnPoint(running) && running.getInbox().live("saved-history") != null
                                    : historyDigest(new com.google.gson.Gson().fromJson(new String(history, StandardCharsets.UTF_8), HistorySave.class))
                                            .equals(historyDigest(running.getHistorySave())))
                            && Arrays.equals(history, Files.readAllBytes(files.historyFile(10))));
            for (boolean streamed : List.of(false, true)) {
                for (boolean historyTarget : List.of(false, true)) {
                    // A distinct, valid JSON byte sequence proves the writer actually replaced its target.
                    Files.write(files.saveFile(10), save);
                    Files.write(files.historyFile(10), history);
                    Path target = historyTarget ? files.historyFile(10) : files.saveFile(10);
                    byte[] nativeBytes = historyTarget ? history : save;
                    byte[] replacement = Arrays.copyOf(nativeBytes, nativeBytes.length + 1);
                    replacement[replacement.length - 1] = '\n';
                    boolean[] bodyCalled = {false};
                    GameFiles.Result result = quiet(() -> streamed ? files.write(target, out -> {
                        bodyCalled[0] = true;
                        out.write(new String(replacement, StandardCharsets.UTF_8));
                    }) : files.write(target, replacement));
                    check(route + " repaired history permits " + (streamed ? "streamed" : "byte") + " "
                                    + (historyTarget ? "history" : "city") + " writes with their exact replacement bytes",
                            result.whole() && (!streamed || bodyCalled[0])
                                    && Arrays.equals(replacement, Files.readAllBytes(target))
                                    && Arrays.equals(historyTarget ? save : history,
                                            Files.readAllBytes(historyTarget ? files.saveFile(10) : files.historyFile(10))));
                }
            }
        }
    }

    /** An optional compressed map must not allocate its expanded tail while a city is being restored. */
    private static void optionalMapWork(GameFiles source, byte[] save, byte[] history, JsonObject expected) throws Exception {
        GameFiles files = GameFiles.scratch("SAVE1-deferred-native-map");
        Files.createDirectories(files.savesDirectory());
        Files.write(files.saveFile(10), save);
        Files.write(files.historyFile(10), history);
        byte[] nativeMap = Files.readAllBytes(source.mapFile(10));
        // RECORD_PLOTS supplies a modest, model-derived fixture size, not a limit on legitimate map histories.
        int rawBytes = CityMap.RECORD_PLOTS;
        byte[] tiny = compressedMapExpansion(2 * Integer.BYTES);
        byte[] expanded = compressedMapExpansion(rawBytes);
        try (var in = new java.io.DataInputStream(new java.util.zip.InflaterInputStream(
                new java.io.ByteArrayInputStream(expanded)))) {
            check("optional-map fixture really compresses a bounded large tail behind an unsupported native map header",
                    in.readInt() == CityMap.MAGIC && in.readInt() == CityMap.OLDEST_READ - 1
                            && expanded.length < rawBytes && rawBytes > nativeMap.length);
        }
        java.lang.management.ThreadMXBean platform = java.lang.management.ManagementFactory.getThreadMXBean();
        if (!(platform instanceof com.sun.management.ThreadMXBean allocations)
                || !allocations.isThreadAllocatedMemorySupported()) {
            check("native-map resource fixture has an exact current-thread allocation counter", false);
            return;
        }
        boolean wasEnabled = allocations.isThreadAllocatedMemoryEnabled();
        allocations.setThreadAllocatedMemoryEnabled(true);
        try {
            Game running = new Game(files);
            long thread = Thread.currentThread().threadId();
            for (boolean direct : List.of(false, true)) {
                Files.write(files.mapFile(10), tiny);
                quiet(() -> { if (direct) running.loadGame(10); else running.loadGameSave(10); return null; });
                long before = allocations.getThreadAllocatedBytes(thread);
                quiet(() -> { if (direct) running.loadGame(10); else running.loadGameSave(10); return null; });
                long control = allocations.getThreadAllocatedBytes(thread) - before;
                Files.write(files.mapFile(10), expanded);
                before = allocations.getThreadAllocatedBytes(thread);
                quiet(() -> { if (direct) running.loadGame(10); else running.loadGameSave(10); return null; });
                long extra = allocations.getThreadAllocatedBytes(thread) - before - control;
                check((direct ? "direct" : "menu") + " native load defers the oversized optional map and restores exact city figures",
                        running.getLoadFailure() == null && figures(running).equals(expected) && !running.hasCityMap()
                                && Arrays.equals(save, Files.readAllBytes(files.saveFile(10)))
                                && Arrays.equals(history, Files.readAllBytes(files.historyFile(10)))
                                && Arrays.equals(expanded, Files.readAllBytes(files.mapFile(10))));
                // Inflating the tail alone requires at least rawBytes; half that leaves substantial warm-load noise room.
                check((direct ? "direct" : "menu") + " native load does not allocate the optional map's expanded payload (extra " + extra + ")",
                        extra < rawBytes / 2);
            }
        } finally {
            allocations.setThreadAllocatedMemoryEnabled(wasEnabled);
        }

        try (var oversized = FileChannel.open(files.mapFile(10), StandardOpenOption.WRITE,
                StandardOpenOption.CREATE, StandardOpenOption.TRUNCATE_EXISTING)) {
            oversized.position(Game.MAX_PENDING_MAP_BYTES);
            oversized.write(java.nio.ByteBuffer.wrap(new byte[] { 0 }));
        }
        String oversizedHash = fileHash(files.mapFile(10));
        Game bounded = new Game(files);
        quiet(() -> { bounded.loadGameSave(10); return null; });
        SaveWriter.Job boundedSave = quiet(() -> bounded.prepareSaveForChecks(0, "refused oversized map"));
        check("a compressed sidecar beyond the resource limit leaves the city exact and cannot carry a stale stamp into Save As",
                bounded.getLoadFailure() == null && figures(bounded).equals(expected) && !bounded.hasCityMap()
                        && boundedSave.map() == null && boundedSave.data().getMapStamp() == null
                        && Files.size(files.mapFile(10)) == (long) Game.MAX_PENDING_MAP_BYTES + 1
                        && oversizedHash.equals(fileHash(files.mapFile(10))) && originalCount(files) == 0);

        Files.write(files.mapFile(10), nativeMap);
        String graphs = historyDigest(new com.google.gson.Gson().fromJson(new String(history, StandardCharsets.UTF_8), HistorySave.class));
        for (boolean wrapped : new boolean[] {false, true}) {
            Game exhausted = new Game(files);
            OutOfMemoryError resource = new OutOfMemoryError("R19 bounded optional map exhaustion");
            AtomicLong attempts = new AtomicLong();
            try (var ignored = Game.testingMapRead(() -> {
                attempts.incrementAndGet();
                if (wrapped) throw new IllegalStateException("R19 wrapped map exhaustion", resource);
                throw resource;
            })) {
                quiet(() -> { exhausted.loadGameSave(10); return null; });
            }
            check("R19 " + (wrapped ? "wrapped" : "raw") + " optional map OOME drops only the picture after one active capture",
                    attempts.get() == 1 && exhausted.getLoadFailure() == null && figures(exhausted).equals(expected)
                            && !exhausted.hasCityMap() && graphs.equals(historyDigest(exhausted.getHistorySave()))
                            && r19MapUnavailableNotice(exhausted, files.saveFile(10))
                            && Arrays.equals(save, Files.readAllBytes(files.saveFile(10)))
                            && Arrays.equals(history, Files.readAllBytes(files.historyFile(10)))
                            && Arrays.equals(nativeMap, Files.readAllBytes(files.mapFile(10))) && originalCount(files) == 0);
        }
        Game healthy = new Game(files);
        quiet(() -> { healthy.loadGameSave(10); return null; });
        long stamp = CityMap.stampIn(nativeMap);
        check("healthy native map remains deferred until requested without losing the saved city's figures",
                healthy.getLoadFailure() == null && !healthy.hasCityMap() && figures(healthy).equals(expected));
        SaveWriter.Job pending = quiet(() -> healthy.prepareSaveForChecks(0, "saved before requesting native map"));
        boolean wrote = quiet(() -> pending.write().whole());
        check("saving a deferred native map into autosave preserves its original stamp and exact sidecar without drawing it",
                wrote && !healthy.hasCityMap() && Long.valueOf(stamp).equals(pending.data().getMapStamp())
                        && Files.isRegularFile(files.mapFile(0)) && Arrays.equals(nativeMap, Files.readAllBytes(files.mapFile(0))));
        Game reopened = new Game(files);
        quiet(() -> { reopened.loadGameSave(0); return null; });
        boolean deferred = !reopened.hasCityMap();
        byte[] requested = quiet(() -> reopened.getCityMap().writeSidecar(reopened.getMonth()));
        check("first map request after saving and reopening a deferred native map restores the exact native sidecar",
                reopened.getLoadFailure() == null && deferred && figures(reopened).equals(expected)
                        && Arrays.equals(nativeMap, requested));
    }

    private static boolean r19MapUnavailableNotice(Game city, Path save) {
        return city.getInbox().all().stream().anyMatch(notice -> !notice.isResolved()
                && notice.getKey().equals("saved-map-unavailable") && notice.saveContext() != null
                && notice.saveContext().target().equals(save.toString())
                && notice.getBody().stream().map(line -> line.toLowerCase(java.util.Locale.ROOT))
                        .anyMatch(line -> line.contains("saved map") && line.contains("could not") && line.contains("unchanged")));
    }

    private static byte[] compressedMapExpansion(int rawBytes) throws IOException {
        ByteArrayOutputStream compressed = new ByteArrayOutputStream();
        try (var out = new java.io.DataOutputStream(new java.util.zip.DeflaterOutputStream(compressed))) {
            out.writeInt(CityMap.MAGIC);
            out.writeInt(CityMap.OLDEST_READ - 1);
            byte[] zeros = new byte[CityMap.DISTRICT];
            for (int remaining = rawBytes - 2 * Integer.BYTES; remaining > 0;) {
                int count = Math.min(remaining, zeros.length);
                out.write(zeros, 0, count);
                remaining -= count;
            }
        }
        return compressed.toByteArray();
    }

    /** Windows byte-range locks deny other read handles; POSIX permissions deny an ordinary user's reads. */
    private static void withUnreadableFile(Path path, Run action) throws Exception {
        if (Files.getFileStore(path).supportsFileAttributeView("posix")) {
            Set<PosixFilePermission> permissions = Files.getPosixFilePermissions(path);
            try {
                Files.setPosixFilePermissions(path, Set.of());
                requireReadFailure(path);
                action.run();
            } finally { Files.setPosixFilePermissions(path, permissions); }
        } else {
            try (var channel = FileChannel.open(path, StandardOpenOption.READ, StandardOpenOption.WRITE);
                 var ignored = channel.lock()) {
                requireReadFailure(path);
                action.run();
            }
        }
    }

    private static void requireReadFailure(Path path) throws IOException {
        if (!fileReadFails(path))
            throw new IOException("The native optional-file fixture could not deny OS reads; run without a permission bypass: " + path);
    }

    private static void r19LegacyHistoryResourceBoundary(Game running, GameFiles files, byte[] save, byte[] history) throws Exception {
        JsonObject city = figures(running);
        Object[] managers = activeManagers(running);
        String graphs = historyDigest(running.getHistorySave());
        int notices = running.getInbox().all().size();
        for (boolean wrapped : new boolean[] {false, true}) {
            OutOfMemoryError resource = new OutOfMemoryError("R19 legacy optional-history caller exhaustion");
            boolean escaped = false;
            try (var ignored = SaveConversions.testingHistoryRead(() -> {
                if (wrapped) throw new com.google.gson.JsonParseException("R19 wrapped legacy history exhaustion", resource);
                throw resource;
            })) {
                try { quiet(() -> { running.loadHistory(10); return null; }); }
                catch (OutOfMemoryError failure) { escaped = failure == resource; }
            }
            check("R19 legacy history caller rethrows identical " + (wrapped ? "wrapped" : "raw")
                            + " OOME before changing the live city, graphs, notices or source bytes",
                    escaped && sameManagers(managers, activeManagers(running)) && city.equals(figures(running))
                            && graphs.equals(historyDigest(running.getHistorySave())) && running.getLoadFailure() == null
                            && notices == running.getInbox().all().size()
                            && Arrays.equals(save, Files.readAllBytes(files.saveFile(10)))
                            && Arrays.equals(history, Files.readAllBytes(files.historyFile(10))));
        }
    }

    private static boolean fileReadFails(Path path) {
        try { Files.readAllBytes(path); return false; }
        catch (IOException expected) { return true; }
    }

    private static boolean audited(Game city) {
        MoneyAudit.Result a = city.getLastMoneyAudit();
        return a.month == city.getMonth() && Double.isFinite(a.residual)
                && Math.abs(a.residual) <= MoneyAudit.tolerance(Math.max(Math.abs(a.before), Math.abs(a.after)))
                && Double.isFinite(city.getCash());
    }

    /** The game's own outstanding-principal getters supply both capture and load checks. */
    private static JsonObject figures(Game city) {
        JsonObject result = new JsonObject();
        result.addProperty("month", city.getMonth());
        result.addProperty("population", city.getPopulationManager().getPopulation());
        result.addProperty("cash", city.getCash());
        result.addProperty("cityDebt", city.getDebtManager().getDebt().stream().mapToDouble(Debt::getOustandingPrincipal).sum());
        result.addProperty("businessDebt", city.getEconomyManager().getBusinessDebtManager().getLoans().stream().mapToDouble(BusinessDebt::getOutstandingPrincipal).sum());
        result.addProperty("historyRows", city.getHistorySave().getMonth().size());
        return result;
    }

    /** The publisher passes a new numeric format directory; every file uses CREATE_NEW. */
    private static void capture(Path directory) throws Exception {
        Files.createDirectories(directory);
        try (var entries = Files.list(directory)) {
            if (entries.findAny().isPresent()) throw new IOException("Refusing to replace an existing fixture: " + directory);
        }
        GameFiles files = GameFiles.scratch("SAVE1-capture");
        Game city = quiet(() -> LongPlaytest.probeCity(files, null));
        // A native issue at the player's minimum lot makes public debt preservation
        // observable in both ages; its twenty-year term still exists at month 120.
        quiet(() -> city.handleLongBondLogic(city.issueLot("Term"), 20, city.issueLot("Term"), Auction.Cap.FILL, false));
        if (!(city.getDebtManager().getDebt().stream().mapToDouble(Debt::getOustandingPrincipal).sum() > 0))
            throw new AssertionError("The native fixture did not sell its city bond.");
        JsonObject manifest = new JsonObject();
        manifest.addProperty("saveFormat", GameVersion.SAVE_FORMAT);
        manifest.addProperty("gameVersion", GameVersion.VERSION);
        manifest.addProperty("producer", "SaveCompatibilityCheck --capture; native scratch slot 10; gzip mtime 0");
        manifest.add("young", captureCity(directory, "young", city));
        while (city.getMonth() < GROWN_MONTH) quiet(() -> { city.toggleNextMonth(); return null; });
        if (!audited(city)) throw new AssertionError("The native grown fixture's money audit failed.");
        manifest.add("grown", captureCity(directory, "grown", city));
        Files.writeString(directory.resolve("manifest.json"), new GsonBuilder().setPrettyPrinting().create().toJson(manifest) + "\n",
                StandardOpenOption.CREATE_NEW);
        System.out.println("Captured native save format " + GameVersion.SAVE_FORMAT + ": young month "
                + manifest.getAsJsonObject("young").getAsJsonObject("figures").get("month")
                + ", grown month " + city.getMonth() + ", " + directory);
    }

    private static JsonObject captureCity(Path directory, String age, Game city) throws Exception {
        GameFiles files = city.getGameFiles();
        if (!quiet(() -> city.prepareSaveForChecks(10, "SAVE1 native " + age).write().whole()))
            throw new IOException("The native fixture did not save completely.");
        byte[] save = Files.readAllBytes(files.saveFile(10)), history = Files.readAllBytes(files.historyFile(10));
        JsonObject metadata = new JsonObject();
        metadata.add("figures", figures(city));
        metadata.addProperty("saveSHA256", hash(save)); metadata.addProperty("historySHA256", hash(history));
        gzip(directory.resolve(age + "-save.json.gz"), save); gzip(directory.resolve(age + "-history.json.gz"), history);
        if (Files.isRegularFile(files.mapFile(10))) {
            byte[] map = Files.readAllBytes(files.mapFile(10));
            gzip(directory.resolve(age + "-map.bin.gz"), map); metadata.addProperty("mapSHA256", hash(map));
        }
        return metadata;
    }

    private static byte[] unzip(Path path) throws IOException {
        try (var in = new GZIPInputStream(Files.newInputStream(path))) { return in.readAllBytes(); }
    }
    private static void gzip(Path path, byte[] bytes) throws IOException {
        try (var out = new GZIPOutputStream(Files.newOutputStream(path, StandardOpenOption.CREATE_NEW))) { out.write(bytes); }
    }
    private static String hash(byte[] bytes) throws Exception {
        return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(bytes));
    }
    private static JsonObject object(byte[] bytes) {
        return JsonParser.parseString(new String(bytes, StandardCharsets.UTF_8)).getAsJsonObject();
    }
    private static byte[] bytes(JsonObject json) { return json.toString().getBytes(StandardCharsets.UTF_8); }
    @FunctionalInterface private interface Action<T> { T run() throws Exception; }
    private static <T> T quiet(Action<T> action) throws Exception {
        PrintStream previous = System.out;
        try (PrintStream sink = new PrintStream(OutputStream.nullOutputStream())) {
            System.setOut(sink); return action.run();
        } finally { System.setOut(previous); }
    }
    @FunctionalInterface private interface Run { void run() throws Exception; }
    private static boolean rejects(Run action) throws Exception {
        try { action.run(); return false; } catch (IllegalArgumentException | IllegalStateException expected) { return true; }
    }
}
