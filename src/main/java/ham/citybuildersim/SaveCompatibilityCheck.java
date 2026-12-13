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

    private static void rawChainChecks() throws Exception {
        GameFiles files = GameFiles.scratch("SAVE1-chain");
        Game nativeCity = quiet(() -> LongPlaytest.probeCity(files, null));
        check("native source city writes through the real writer", quiet(() -> nativeCity.prepareSaveForChecks(10, "SAVE1 native").write().whole()));
        byte[] nativeSave = Files.readAllBytes(files.saveFile(10));
        byte[] nativeHistory = Files.readAllBytes(files.historyFile(10));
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
                    && Arrays.equals(nativeHistory, Files.readAllBytes(files.historyFile(10))) && originalCount(files) == 0);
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
                        && Arrays.equals(map, Files.readAllBytes(files.mapFile(10))) && originalCount(files) == 0
                        && !failureText.contains("Converted "));
                check("an unrestorable save reports one clear failure without announcing a successful load",
                        failureText.lines().filter(line -> line.contains("Corrupt save in " + GameFiles.slotLabel(10))).count() == 1
                        && !failureText.contains("Game loaded successfully."));
            }
        }
        check("failed conversions preserve all source files and create no original", Arrays.equals(legacySave, Files.readAllBytes(files.saveFile(10)))
                && Arrays.equals(legacyHistory, Files.readAllBytes(files.historyFile(10)))
                && Arrays.equals(map, Files.readAllBytes(files.mapFile(10))) && originalCount(files) == 0);
        conversionOverwriteChecks(legacySave, legacyHistory, map, restore, from, nativeCity);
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
                    sameSourceBytes(files, legacySave, legacyHistory, map) && originalCount(files) == 0);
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
            check("permanent save, history and map originals survive queued and direct repeated writes", originalCount(files) == 3
                    && Arrays.equals(legacySave, Files.readAllBytes(saveOriginal))
                    && Arrays.equals(legacyHistory, Files.readAllBytes(historyOriginal))
                    && Arrays.equals(map, Files.readAllBytes(mapOriginal)));
        }
        check("the temporary test registry is restored", SaveConversions.canRead(GameVersion.SAVE_FORMAT)
                && SaveConversions.isFromNewerBuild(GameVersion.SAVE_FORMAT + 1));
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
                                                && originalCount(files) == (blocked ? 1 : 0));
                                writeFiles = new GameFiles(files.getDirectory(), files.getDirectory().resolve("no-legacy"));
                                Game reopened = new Game(writeFiles);
                                quiet(() -> { reopened.loadGameSave(0); return null; });
                                check(label + " reopens the native Save As through fresh GameFiles",
                                        reopened.getLoadFailure() == null && figures(expected).equals(figures(reopened))
                                                && historyDigest(expected.getHistorySave()).equals(historyDigest(reopened.getHistorySave())));
                            } else writeFiles = files;
                            Path target = List.of(writeFiles.saveFile(10), writeFiles.historyFile(10), writeFiles.mapFile(10)).get(kind);
                            boolean[] entered = { false }, safeAtBody = { false };
                            GameFiles.Result result = body ? quiet(() -> writeFiles.write(target, out -> {
                                entered[0] = true;
                                safeAtBody[0] = conversionOriginalsMatch(writeFiles, from, save, history, map)
                                        && sameSourceBytes(writeFiles, save, history, map);
                                out.write("SAVE1 replacement");
                            })) : quiet(() -> writeFiles.write(target, "SAVE1 replacement".getBytes(StandardCharsets.UTF_8)));
                            if (blocked) {
                                check(label + " refuses before its Body, target, temporary or backup can change", !result.ok && !entered[0]
                                        && sameSourceBytes(files, save, history, map)
                                        && !Files.exists(target.resolveSibling(target.getFileName() + ".tmp"))
                                        && !Files.exists(target.resolveSibling(target.getFileName() + ".bak")));
                            } else {
                                check(label + " preserves all three exact originals before writing", result.ok
                                        && conversionOriginalsMatch(files, from, save, history, map)
                                        && (!body || entered[0] && safeAtBody[0]));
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
        boolean bought = quiet(() -> original.buyLandParcel(offer.getId()) && purchase.buyLandParcel(offer.getId()));
        CityMap expected = quiet(() -> original.getCityMap());
        CityMap actual = quiet(() -> purchase.getCityMap());
        expected.reconcile(original.getMapCounts(), original.getMonth());
        actual.reconcile(purchase.getMapCounts(), purchase.getMonth());
        check("manual parcel purchase before first map request retains the saved dated journal alongside the new holding",
                purchase.getLoadFailure() == null && bought && original.getCityLand().purchases().size() == holdings + 1
                        && purchase.getCityLand().same(original.getCityLand()) && actual.sameSources(expected)
                        && actual.districts().stream().anyMatch(d -> d.journalSize() >= 2));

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
        List<Path> paths = List.of(files.savesDirectory(), files.saveFile(10), files.historyFile(10), files.mapFile(10));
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
                check("native " + format + " " + age + " loads population, cash, debts, date and history exactly", loaded.getLoadFailure() == null
                        && figures(loaded).equals(expected.getAsJsonObject("figures")));
                if (format == GameVersion.SAVE_FORMAT && age.equals("young"))
                    unreadableOptionalMap(files, save, history, expected.getAsJsonObject("figures"), loaded);
                if (format == GameVersion.SAVE_FORMAT && age.equals("young")) {
                    Currency writing = Currency.writing();
                    try {
                        unreadableNativeHistory(files, save, history, expected.getAsJsonObject("figures"));
                        repairedNativeHistory(save, history, expected.getAsJsonObject("figures"));
                        optionalMapWork(files, save, history, expected.getAsJsonObject("figures"));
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
        JsonObject withoutRolling = object(save);
        withoutRolling.remove("gdpRolling");
        try {
            Game running = new Game(files);
            for (boolean damaged : List.of(false, true)) {
                String kind = damaged ? "damaged" : "missing";
                Files.write(files.saveFile(10), save);
                Files.write(files.historyFile(10), history);
                quiet(() -> { running.loadGameSave(10); return null; });
                check(kind + " history fixture begins with real grown graphs, partner years and rolling GDP",
                        !running.getHistorySave().getMonth().isEmpty() && !running.getHistorySave().getGdp().isEmpty()
                                && running.getPartnerTrade() != null && !running.getPartnerTrade().history().isEmpty()
                                && !running.getEconomyManager().getNationalAccounts().getHistory().isEmpty());
                Files.write(files.saveFile(10), bytes(withoutRolling));
                if (damaged) Files.writeString(files.historyFile(10), "{damaged native history");
                else Files.delete(files.historyFile(10));
                Object[] managers = activeManagers(running);
                quiet(() -> { running.loadGame(10); return null; });
                check("direct native load with " + kind + " history clears graphs, partner years and rolling GDP while restoring saved account state",
                        running.getLoadFailure() == null && sameManagers(managers, activeManagers(running))
                                && emptyHistory(running) && running.getEconomyManager().getNationalAccounts().getHistory().isEmpty()
                                && Arrays.equals(savedAccounts, running.getEconomyManager().getNationalAccountsState()));

                Files.write(files.saveFile(10), save);
                Files.write(files.historyFile(10), history);
                quiet(() -> { running.loadGameSave(10); return null; });
                double[] accountsBefore = running.getEconomyManager().getNationalAccountsState();
                if (damaged) Files.writeString(files.historyFile(10), "{damaged native history");
                else Files.delete(files.historyFile(10));
                quiet(() -> { running.loadHistory(10); return null; });
                check("public loadHistory with " + kind + " history clears graphs and partner years without changing account state",
                        emptyHistory(running) && Arrays.equals(accountsBefore, running.getEconomyManager().getNationalAccountsState()));
            }
        } finally {
            Files.write(files.saveFile(10), save);
            Files.write(files.historyFile(10), history);
            Currency.use(previous);
        }
    }

    private static boolean emptyHistory(Game city) {
        return city.getHistorySave().getMonth().isEmpty()
                && city.getHistorySave().seriesByName().values().stream().allMatch(List::isEmpty)
                && city.getHistorySave().getDebtSurveys().isEmpty()
                && city.getHistorySave().getTradeByPartner().isEmpty()
                && city.getPartnerTrade() != null && city.getPartnerTrade().history().isEmpty();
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
        check("damaged-history recovery opens the native city with empty graphs", recovered.getLoadFailure() == null
                && recovered.getMonth() == before.get("month").getAsInt() && emptyHistory(recovered));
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
        quiet(() -> { loaded.loadGameSave(10); return null; });
        boolean intact = loaded.getLoadFailure() == null && loaded.getMonth() == 6025
                && loaded.getPopulationManager().getPopulation() == 363
                && Double.compare(loaded.getCash(), 1025479660405.2803) == 0
                && loaded.getHistorySave().months() == 6003 && loaded.getHistorySave().yearlyPoints() == 2
                && !loaded.getHistorySave().getDebtSurveys().isEmpty();
        check("post-fold native month 6025 loads its exact population, cash, 6003 rows and two folded years", intact);
        check("post-fold load preserves the frozen native source bytes", originalSave.equals(fileHash(files.saveFile(10)))
                && originalHistory.equals(fileHash(files.historyFile(10))));
        if (!intact) return; // Do not erase the reproduction by resaving an incorrectly restored history.
        quiet(() -> { loaded.toggleNextMonth(); return null; });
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
        check("post-fold continuation never changes the frozen source archives",
                fixtureArchiveMatches(saveArchive, save) && fixtureArchiveMatches(historyArchive, history));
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
            new com.google.gson.Gson().toJson(history, out);
        }
        return HexFormat.of().formatHex(digest.digest());
    }

    /** The native city stays loadable when only its optional sidecar has a real OS read failure. */
    private static void unreadableOptionalMap(GameFiles files, byte[] save, byte[] history, JsonObject expected,
                                             Game running) throws Exception {
        Path path = files.mapFile(10);
        byte[] map = Files.readAllBytes(path);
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
            recovered.addProperty("historyRows", 0);
            check("OS-unreadable native history recovers the exact city with empty graphs and its source intact",
                    loaded.getLoadFailure() == null && figures(loaded).equals(recovered) && emptyHistory(loaded)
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
        check("unlocking native history proves all four refused writes left every source byte and directory entry unchanged",
                Arrays.equals(save, Files.readAllBytes(files.saveFile(10)))
                        && Arrays.equals(history, Files.readAllBytes(locked))
                        && (map == null || Arrays.equals(map, Files.readAllBytes(files.mapFile(10))))
                        && entries.equals(after) && originalCount(files) == 0);
    }

    /** A backup repaired before the first write must supersede the damaged history's old protection digest. */
    private static void repairedNativeHistory(byte[] save, byte[] history, JsonObject expected) throws Exception {
        byte[] damaged = "{SAVE1 malformed history before restoring its healthy backup".getBytes(StandardCharsets.UTF_8);
        String expectedHistory = historyDigest(new com.google.gson.Gson().fromJson(
                new String(history, StandardCharsets.UTF_8), HistorySave.class));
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
                    running.getLoadFailure() == null && emptyHistory(running)
                            && Arrays.equals(damaged, Files.readAllBytes(files.historyFile(10))) && originalCount(files) == 0);
            Files.copy(backup, files.historyFile(10), java.nio.file.StandardCopyOption.REPLACE_EXISTING);
            quiet(() -> {
                if (route.equals("menu")) running.loadGameSave(10);
                else if (route.equals("direct")) running.loadGame(10);
                else running.loadHistory(10);
                return null;
            });
            check(route + " reload restores the exact healthy backup's city and every history series before a write",
                    running.getLoadFailure() == null && figures(running).equals(expected)
                            && historyDigest(running.getHistorySave()).equals(expectedHistory)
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
