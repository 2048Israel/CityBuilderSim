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
        try (var ignored = SaveConversions.testing(from, from + 1, Map.of(from, restore))) {
            SaveHeader header = files.readHeader(10);
            check("the converted legacyCash header displays its real cash and original format", header != null
                    && Double.compare(header.getCash(), cash) == 0 && header.getMonth() == month
                    && header.getSaveFormat() == from && files.slotIsLoadable(10));
        }
        JsonObject oldHeaderType = object(nativeSave);
        JsonObject amount = new JsonObject();
        amount.addProperty("amount", cash);
        oldHeaderType.add("cash", amount);
        byte[] objectCashSave = bytes(oldHeaderType);
        try (var ignored = SaveConversions.testing(from, from + 1, Map.of(from, (s, h) ->
                s.add("cash", s.getAsJsonObject("cash").get("amount"))))) {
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
        Path blockedOriginal = GameFiles.conversionOriginal(files.saveFile(10), from, legacySave);
        Files.createDirectory(blockedOriginal);
        try (var ignored = SaveConversions.testing(from, from + 1, Map.of(from, restore))) {
            quiet(() -> { running.loadGameSave(10); return null; });
            check("an original that cannot be preserved prevents the load and every overwrite", running.getLoadFailure() != null
                    && running.getBuildingManager() == managers && running.getHistorySave() == historyObject
                    && running.getMonth() == month && Double.compare(running.getCash(), cash) == 0
                    && Arrays.equals(legacySave, Files.readAllBytes(files.saveFile(10)))
                    && Arrays.equals(legacyHistory, Files.readAllBytes(files.historyFile(10))));
        } finally { Files.delete(blockedOriginal); }
        order.clear();
        try (var ignored = SaveConversions.testing(from, from + 1, Map.of(from, restore))) {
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

    /** The native city stays loadable when only its optional sidecar has a real OS read failure. */
    private static void unreadableOptionalMap(GameFiles files, byte[] save, byte[] history, JsonObject expected,
                                             Game running) throws Exception {
        Path path = files.mapFile(10);
        byte[] map = Files.readAllBytes(path);
        Object buildings = running.getBuildingManager(), historyObject = running.getHistorySave();
        Object world = running.getWorld(), economy = running.getEconomyManager();
        Object people = running.getPopulationManager(), debt = running.getDebtManager();
        withUnreadableMap(path, () -> {
            check("native optional map is still a regular file but the OS refuses its bytes",
                    Files.isRegularFile(path) && mapReadFails(path));
            Game loaded = new Game(files);
            quiet(() -> { loaded.loadGameSave(10); return null; });
            check("current native young save loads exact figures while its optional map remains unreadable",
                    loaded.getLoadFailure() == null && figures(loaded).equals(expected)
                            && !loaded.hasCityMap() && mapReadFails(path));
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
                                && Currency.writing() == previous && mapReadFails(path));
            }
        });
        check("unreadable optional map loads and refused conversion keep every native source byte and create no originals",
                Arrays.equals(save, Files.readAllBytes(files.saveFile(10)))
                        && Arrays.equals(history, Files.readAllBytes(files.historyFile(10)))
                        && Arrays.equals(map, Files.readAllBytes(path)) && originalCount(files) == 0);
    }

    /** Windows byte-range locks deny other read handles; POSIX permissions deny an ordinary user's reads. */
    private static void withUnreadableMap(Path path, Run action) throws Exception {
        if (Files.getFileStore(path).supportsFileAttributeView("posix")) {
            Set<PosixFilePermission> permissions = Files.getPosixFilePermissions(path);
            try {
                Files.setPosixFilePermissions(path, Set.of());
                requireMapReadFailure(path);
                action.run();
            } finally { Files.setPosixFilePermissions(path, permissions); }
        } else {
            try (var channel = FileChannel.open(path, StandardOpenOption.READ, StandardOpenOption.WRITE);
                 var ignored = channel.lock()) {
                requireMapReadFailure(path);
                action.run();
            }
        }
    }

    private static void requireMapReadFailure(Path path) throws IOException {
        if (!mapReadFails(path))
            throw new IOException("The native optional-map fixture could not deny OS reads; run without a permission bypass.");
    }

    private static boolean mapReadFails(Path path) {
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
