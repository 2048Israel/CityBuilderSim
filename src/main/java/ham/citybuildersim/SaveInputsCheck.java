package ham.citybuildersim;

import com.google.gson.*;
import java.io.IOException;
import java.io.UncheckedIOException;
import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.lang.ref.WeakReference;
import java.nio.charset.StandardCharsets;
import java.nio.file.*;
import java.util.*;
import java.util.zip.GZIPInputStream;
import java.util.zip.GZIPOutputStream;

/** Generated save-input coverage and genuine player paths through unavailable optional files. */
public final class SaveInputsCheck {
    private SaveInputsCheck() { }
    private static int fails, cells;
    @FunctionalInterface interface OwnerAction { void run(GameFiles files) throws Exception; }
    private static final ThreadLocal<OwnerAction> CORPUS_ACTION = new ThreadLocal<>();
    static void corpusAction(OwnerAction action, GameFiles files) throws Exception {
        OwnerAction previous = CORPUS_ACTION.get(); CORPUS_ACTION.set(action);
        try { action.run(files); } finally { if (previous == null) CORPUS_ACTION.remove(); else CORPUS_ACTION.set(previous); }
    }
    private enum Fault { MISSING, DANGLING, EXTERNAL_ONEDRIVE, EXTERNAL_OTHER_DRIVE, DISCONNECTED, NONNUMERIC, NULL, TRUNCATED }
    private record Key(String address, String shape) { }
    private record Observation(SaveInputs.Site site, SaveInputs.Role role, String purpose, List<SaveInputs.Site> callers) { }
    private record Location(GameFiles owner, Path relative, boolean legacy) { }
    private static final class Operand {
        final SaveInputs.Input input;
        final Set<SaveInputs.Site> sites = new LinkedHashSet<>();
        final Set<SaveInputs.Site> callers = new LinkedHashSet<>();
        final Set<String> operations = new LinkedHashSet<>();
        final Set<String> purposes = new LinkedHashSet<>();
        final Set<OwnerAction> actions = new LinkedHashSet<>();
        final Location location;
        final int rank;
        byte[] bytes;
        boolean existed, requiredOverlap;
        Operand(SaveInputs.Input input, Location location, int rank) { this.input = input; this.location = location; this.rank = rank; }
    }

    public static void main(String[] args) throws Exception { System.exit(checks() ? 0 : 1); }

    static boolean checks() {
        fails = 0; cells = 0;
        System.out.println("--- SAVE1 optional save inputs ---");
        try {
            OptionalReadGuard.check(Path.of("."));
            requiredScopeControls();
            Path runRoot = TempDirs.create("SAVE1-matrix-ownership").getParent().toAbsolutePath().normalize();
            Map<Observation, SaveInputs.Input> observations = Collections.synchronizedMap(new LinkedHashMap<>());
            Map<Key, Operand> operands = Collections.synchronizedMap(new LinkedHashMap<>());
            Map<Path, WeakReference<Location>> locations = Collections.synchronizedMap(new HashMap<>());
            Set<Path> requiredPaths = Collections.synchronizedSet(new LinkedHashSet<>());
            int[] corpusPhase = { 0 };
            SaveInputs.Observer capture = input -> {
                // Parser closures own complete cities and would keep every weak authority alive.
                SaveInputs.Input retained = new SaveInputs.Input(input.site(), input.operation(), input.path(), input.role(),
                        input.purpose(), input.callers(), null);
                observations.putIfAbsent(new Observation(input.site(), input.role(), input.purpose(), input.callers()), retained);
                if (input.path() != null && (input.role() == SaveInputs.Role.REQUIRED_CITY || input.role() == SaveInputs.Role.REQUIRED_MAP
                        || input.role() == SaveInputs.Role.REQUIRED_CURRENT_OUTPUT))
                    requiredPaths.add(input.path().toAbsolutePath().normalize());
                if (input.role() != SaveInputs.Role.OPTIONAL || input.path() == null) return;
                Path path = input.path().toAbsolutePath().normalize();
                // OS ancestors are inventoried, but only this JVM's scratch operands may be altered.
                if (!path.startsWith(runRoot) || path.equals(runRoot)) return;
                WeakReference<Location> cached = locations.get(path);
                Location location = cached == null ? null : cached.get();
                if (location == null) { location = locate(path); if (location != null) locations.put(path, new WeakReference<>(location)); }
                String address = location == null ? path.toString() : (location.legacy() ? "legacy/" : "app/") + location.relative();
                address = address.replaceAll("[0-9a-fA-F]{8}-[0-9a-fA-F-]{27,}", "ID")
                        .replaceAll("[0-9a-fA-F]{16,}", "HASH").replaceAll("[0-9]+", "#");
                Key key = new Key(address, Files.isDirectory(path) ? "directory" : "file");
                synchronized (operands) {
                    Operand operand = operands.get(key);
                    if (operand == null || operand.rank < corpusPhase[0]) {
                        Operand preferred = new Operand(retained, location, corpusPhase[0]);
                        if (operand != null) { preferred.sites.addAll(operand.sites); preferred.callers.addAll(operand.callers); preferred.operations.addAll(operand.operations); preferred.actions.addAll(operand.actions); preferred.purposes.addAll(operand.purposes); }
                        operands.put(key, preferred); operand = preferred;
                    }
                    operand.sites.add(input.site());
                    operand.callers.addAll(input.callers());
                    operand.operations.add(input.operation());
                    operand.purposes.add(input.purpose());
                    if (CORPUS_ACTION.get() != null) operand.actions.add(CORPUS_ACTION.get());
                    operand.existed |= Files.exists(path, LinkOption.NOFOLLOW_LINKS);
                    if (operand.bytes == null && input.operation().matches("newInputStream|newBufferedReader|readString|readAllBytes|readAllLines|lines|copy")
                            && Files.isRegularFile(path)) {
                        // A metadata observation never authorizes a second payload read (a live write lock may forbid it).
                        try { operand.bytes = Files.readAllBytes(path); } catch (IOException unavailableSnapshot) { /* Actual parser owns its outcome. */ }
                    }
                }
            };
            SaveWriter.Job seed = SaveCompatibilityCheck.optionalInputSeed();
            check("the genuine optional-input regressions pass", SaveCompatibilityCheck.optionalInputRegressions(seed));
            try (SaveInputs.Scope inputs = SaveInputs.observe(capture)) {
                corpusPhase[0] = 2;
                SaveCompatibilityCheck.optionalInputCorpus(seed);
            } catch (Exception failure) {
                failure.printStackTrace();
                check("the generated native corpus completes every genuine fixture premise", false);
            }
            List<SaveInputs.Input> observed = List.copyOf(observations.values());
            for (Operand operand : operands.values()) operand.requiredOverlap = requiredPaths.stream()
                    .anyMatch(path -> path.startsWith(operand.input.path().toAbsolutePath().normalize()));
            var coverage = OptionalReadGuard.coverage(observed);
            Path report = Path.of("target/checks/SaveInputs-coverage.txt");
            Files.createDirectories(report.getParent());
            var lines = new ArrayList<String>();
            for (var site : coverage.sites()) lines.add(site.roles() + " " + site.site() + " -> " + site.operation());
            lines.addAll(coverage.gaps());
            Files.write(report, lines);
            var generated = new ArrayList<String>();
            generated.add("purpose\taddress\tshape\tsites\tcallers\tpresent\towner\texemplar");
            for (var entry : operands.entrySet()) {
                Operand operand = entry.getValue();
                generated.add(operand.purposes + "\t" + entry.getKey().address() + "\t" + entry.getKey().shape()
                        + "\t" + operand.sites + "\t" + operand.callers + "\t" + operand.existed + "\t"
                        + (operand.location == null ? "UNMAPPED" : operand.location.owner().getDirectory()) + "\t" + operand.input.path());
            }
            Files.write(Path.of("target/checks/SaveInputs-operands.tsv"), generated);
            long optional = coverage.sites().stream().filter(site -> site.roles().contains(SaveInputs.Role.OPTIONAL)).count();
            System.out.println("Compiled inputs: " + coverage.sites().size() + "; OPTIONAL sites: " + optional
                    + "; OPTIONAL caller edges: " + coverage.optionalCallers().size() + "; observed operations: " + observed.size()
                    + "; generated operands: " + operands.size() + "; coverage gaps: " + coverage.gaps().size());
            check("every compiled optional reader and incoming caller has an executed operand", coverage.gaps().isEmpty());
            coverageControl(observed, coverage);
            if (!coverage.gaps().isEmpty() || seed == null) {
                coverage.gaps().stream().limit(24).forEach(gap -> System.out.println("SAVE1 coverage gap: " + gap));
                System.out.println("Complete compiled input coverage: " + report);
                return false;
            }
            List<String> table = new ArrayList<>();
            table.add("input\tpurpose\tsites\tfault\treached\tnotice\tlifecycle\tresult");
            for (var entry : operands.entrySet()) {
                Operand operand = entry.getValue();
                if (!operand.existed) {
                    table.add(operand.input.path() + "\t" + operand.purposes + "\t" + operand.sites.size()
                            + "\tORDINARY_ABSENCE\ttrue\tfalse\ttrue\tOK");
                    continue;
                }
                if (operand.location == null) {
                    check("generated input has a genuine present operand and actual owner: " + entry.getKey(), false);
                    table.add(operand.input.path() + "\t" + operand.purposes + "\t" + operand.sites.size()
                            + "\tCORPUS_GAP\tfalse\tfalse\tfalse\tFAIL");
                    continue;
                }
                for (Fault fault : Fault.values()) {
                    try { cell(seed, entry.getKey(), operand, fault, runRoot, table); }
                    catch (Exception failure) {
                        check("matrix " + fault + " genuine owner and OS premise: " + failure, false);
                        table.add(operand.input.path() + "\t" + operand.purposes + "\t" + operand.sites.size()
                                + "\t" + fault + "\tfalse\tfalse\tfalse\tPREMISE_FAIL");
                    }
                }
            }
            Files.write(Path.of("target/checks/SaveInputs-matrix.tsv"), table);
            System.out.println("Generated optional input matrix: " + operands.size() + " operands, " + cells + " independent cells, " + fails + " failures");
            return fails == 0;
        } catch (Exception failure) {
            failure.printStackTrace();
            System.out.println("SAVE1 optional input checks completed FAIL");
            return false;
        }
    }
    private static void check(String label, boolean passed) {
        if (!passed) fails++;
        System.out.println("SAVE1 " + label + (passed ? " OK" : " FAIL"));
    }
    private static void requiredScopeControls() throws IOException {
        Path root = TempDirs.create("SAVE1-required-capability-control"), city = root.resolve("city"), backup = root.resolve("backup");
        Files.writeString(city, "required city"); Files.writeString(backup, "optional backup");
        for (SaveInputs.Role role : List.of(SaveInputs.Role.REQUIRED_CITY, SaveInputs.Role.REQUIRED_CURRENT_OUTPUT)) {
            boolean rejected = false;
            try { SaveInputs.required(role, "actual required scope mutation", city, () -> SaveInputs.readString(backup)); }
            catch (IOException expected) { rejected = expected.getMessage().contains("capability does not permit"); }
            check("adapter backup read beneath " + role + " is refused before bytes", rejected);
        }
    }
    private static void coverageControl(List<SaveInputs.Input> observed, OptionalReadGuard.Coverage coverage) throws IOException {
        var target = coverage.sites().stream().filter(site -> site.roles().contains(SaveInputs.Role.OPTIONAL))
                .filter(site -> observed.stream().anyMatch(input -> input.role() == SaveInputs.Role.OPTIONAL && input.site().equals(site.site())))
                .findFirst().orElse(null);
        if (target == null) { check("coverage mutation has a genuinely observed optional site", false); return; }
        List<SaveInputs.Input> missing = observed.stream().filter(input -> input.role() != SaveInputs.Role.OPTIONAL
                || !input.site().equals(target.site())).toList();
        boolean rejected = OptionalReadGuard.coverage(missing).gaps().stream().anyMatch(gap -> gap.contains(target.site().toString()));
        check("withholding a genuine optional-site observation fails compiled coverage", rejected);
    }
    private static Location locate(Path path) throws IOException {
        Location best = null;
        int length = -1;
        List<SaveInputs.Authority> authorities = SaveInputs.authorities();
        // Almost every operand is lexical; resolving every authority on every stat is quadratic.
        for (int pass = 0; pass < 2 && best == null; pass++)
        for (SaveInputs.Authority authority : authorities) {
            if (!(authority.owner() instanceof GameFiles owner)) continue;
            for (int i = 0; i < authority.roots().size(); i++) {
                Path logical = authority.roots().get(i).toAbsolutePath().normalize();
                Path physical;
                try { physical = pass == 0 ? logical : logical.toRealPath(); } catch (IOException unavailable) { physical = logical; }
                Path root = path.startsWith(logical) ? logical : path.startsWith(physical) ? physical : null;
                if (root == null || root.getNameCount() <= length) continue;
                boolean legacy = i >= 3;
                Path relative = root.relativize(path);
                if (!legacy) relative = owner.getDirectory().toAbsolutePath().normalize().relativize(logical).resolve(relative);
                best = new Location(owner, relative, legacy);
                length = root.getNameCount();
            }
        }
        return best;
    }
    private static void cell(SaveWriter.Job seed, Key key, Operand operand, Fault fault, Path runRoot, List<String> table) throws Exception {
        int cell = ++cells;
        String label = cell + " " + fault + " " + operand.purposes;
        Path root = TempDirs.create("SAVE1-matrix-owner-" + cell), app = root.resolve("data"), legacy = root.resolve("legacy");
        copyTree(operand.location.owner().getDirectory(), app);
        for (SaveInputs.Authority authority : SaveInputs.authorities()) if (authority.owner() == operand.location.owner() && authority.roots().size() > 3) {
            Path source = authority.roots().get(3);
            if (Files.isDirectory(source)) copyTree(source, legacy);
        }
        GameFiles files = new GameFiles(app, legacy);
        Path target = (operand.location.legacy() ? legacy : app).resolve(operand.location.relative()).toAbsolutePath().normalize();
        if (!Files.exists(target, LinkOption.NOFOLLOW_LINKS) && operand.bytes != null) {
            Files.createDirectories(target.getParent()); Files.write(target, operand.bytes);
        }
        int slot = Files.isRegularFile(files.saveFile(0)) ? 0 : 10;
        Game baseline = SaveCompatibilityCheck.optionalInputLoad(files, slot);
        if (baseline.getLoadFailure() != null) throw new IOException("The generated owner's healthy load failed: " + baseline.getLoadFailure());
        int month = baseline.getMonth(); double cash = baseline.getCash();
        long population = baseline.getPopulationManager().getPopulation();
        boolean protectedInput = operand.requiredOverlap || files.saveFile(slot).startsWith(target) || files.mapFile(slot).startsWith(target)
                || files.saveFile(0).startsWith(target) || files.saveFile(10).startsWith(target);
        boolean[] reached = { false }, notice = { false };
        Set<SaveInputs.Site> faulted = new LinkedHashSet<>();
        Map<Object, Obstruction> boundaries = new IdentityHashMap<>();
        Obstruction persistent = protectedInput ? null : new Obstruction(target, fault, runRoot);
        Game[] loaded = { null };
        boolean lifecycle = false, passed = false;
        try (OptionalReads.Scope issues = OptionalReads.scope();
             SaveInputs.Scope inputs = SaveInputs.observe(input -> {
                 if (input.role() != SaveInputs.Role.OPTIONAL || !operand.sites.contains(input.site())
                         || !input.path().toAbsolutePath().normalize().equals(target)) return;
                 if (protectedInput) {
                     Object identity = SaveInputs.optionalBoundaryIdentity();
                     if (!boundaries.containsKey(identity)) {
                         Obstruction obstruction = new Obstruction(target, fault, runRoot);
                         boundaries.put(identity, obstruction);
                         SaveInputs.onOptionalExit(() -> {
                             try { obstruction.close(); boundaries.remove(identity); }
                             catch (IOException failure) { throw new UncheckedIOException(failure); }
                         });
                     }
                 }
                 faulted.add(input.site());
                 reached[0] = true;
             })) {
            loaded[0] = SaveCompatibilityCheck.optionalInputLoad(files, slot);
            Game city = loaded[0];
            boolean intact = city.getLoadFailure() == null && city.getMonth() == month
                    && Double.compare(city.getCash(), cash) == 0 && city.getPopulationManager().getPopulation() == population;
            check("matrix " + label + " actually loads its owner with exact required city figures", intact);
            if (intact) {
                for (OwnerAction action : operand.actions) action.run(files);
                SaveCompatibilityCheck.optionalInputOwnerReaders(city);
                lifecycle = SaveCompatibilityCheck.optionalInputLifecycle(city, label);
            }
            notice[0] = city.getInbox().all().stream().filter(item -> !item.isResolved()).flatMap(item -> item.getBody().stream())
                    .map(line -> line.toLowerCase(Locale.ROOT))
                    .anyMatch(line -> line.contains("could not") || line.contains("unavailable") || line.contains("not available") || line.contains("missing"))
                    || city.getLastSaveResult() != null && city.getLastSaveResult().historyError != null
                    && city.getLastSaveResult().outcome().contains("history could not be written");
            boolean external = fault == Fault.EXTERNAL_ONEDRIVE || fault == Fault.EXTERNAL_OTHER_DRIVE;
            boolean absence = fault == Fault.MISSING && operand.operations.stream()
                    .allMatch(operation -> operation.matches("exists|notExists|isRegularFile|isDirectory|readAttributes|realPath"));
            boolean complete = !faulted.isEmpty();
            check("matrix " + label + " reaches its actual optional input before safely handling the obstruction", reached[0] && complete);
            check("matrix " + label + " has a plain issue for lost observations", external || absence || notice[0]);
            passed = reached[0] && complete && intact && lifecycle && (external || absence || notice[0]);
        } catch (Exception failure) {
            System.out.println("SAVE1 matrix " + label + " actual operation failed: " + failure);
            check("matrix " + label + " completes its actual fixture actions", false);
        } finally {
            for (Obstruction obstruction : List.copyOf(boundaries.values())) obstruction.close();
            if (persistent != null) persistent.close();
            if (loaded[0] != null) loaded[0].awaitSaves();
        }
        table.add(target + "\t" + operand.purposes + "\t" + operand.sites.size() + "\t" + fault
                + "\t" + reached[0] + "\t" + notice[0] + "\t" + lifecycle + "\t" + (passed ? "OK" : "FAIL"));
    }
    /** Move the real entry aside, install the OS condition, restore that identical entry after parsing. */
    private static final class Obstruction implements AutoCloseable {
        final Path path, held;
        final boolean existed;
        Path external;
        String drive;
        boolean closed;
        Obstruction(Path path, Fault fault, Path runRoot) throws IOException {
            this.path = path;
            if (!path.toAbsolutePath().normalize().startsWith(runRoot) || path.equals(runRoot))
                throw new IOException("The matrix may alter only its own scratch operands: " + path);
            held = path.resolveSibling(".matrix-held-" + UUID.randomUUID());
            existed = Files.exists(path, LinkOption.NOFOLLOW_LINKS);
            if (!existed) throw new IOException("No genuine operand remains at the generated path: " + path);
            boolean directory = Files.isDirectory(path);
            byte[] original = directory ? new byte[0] : Files.isRegularFile(path) ? Files.readAllBytes(path) : new byte[0];
            Files.move(path, held);
            try {
                switch (fault) {
                    case MISSING -> { if (Files.exists(path, LinkOption.NOFOLLOW_LINKS)) throw new IOException("The missing-file premise failed"); }
                    case DANGLING, DISCONNECTED -> {
                        Path gone = path.resolveSibling(".matrix-disconnected-" + UUID.randomUUID());
                        Files.createDirectories(gone);
                        alias(path, gone, true);
                        Files.delete(gone);
                        if (!Files.exists(path, LinkOption.NOFOLLOW_LINKS) || Files.exists(path)) throw new IOException("The real dangling-link premise failed");
                    }
                    case EXTERNAL_ONEDRIVE, EXTERNAL_OTHER_DRIVE -> {
                        external = TempDirs.create("SAVE1-matrix-" + (fault == Fault.EXTERNAL_ONEDRIVE ? "OneDrive-" : "other-drive-"));
                        if (fault == Fault.EXTERNAL_OTHER_DRIVE && !windows()) {
                            Path second = Path.of("/dev/shm");
                            if (!Files.isDirectory(second) || !Files.isWritable(second)
                                    || Files.getFileStore(second).equals(Files.getFileStore(path.getParent())))
                                throw new IOException("No actual second filesystem is available for the external-drive premise");
                            external = Files.createDirectory(second.resolve("cbs-SAVE1-" + ProcessHandle.current().pid() + "-" + UUID.randomUUID()));
                        }
                        if (fault == Fault.EXTERNAL_ONEDRIVE && windows()) {
                            for (String name : List.of("OneDrive", "OneDriveConsumer", "OneDriveCommercial")) {
                                String value = System.getenv(name);
                                if (value != null && Files.isDirectory(Path.of(value))) {
                                    external = Files.createDirectory(Path.of(value).resolve("cbs-SAVE1-" + ProcessHandle.current().pid() + "-" + UUID.randomUUID()));
                                    break;
                                }
                            }
                        }
                        Path target = external.resolve("input");
                        copyTree(held, target);
                        if (fault == Fault.EXTERNAL_OTHER_DRIVE && windows()) {
                            for (char letter = 'Z'; letter >= 'D'; letter--) if (!Files.exists(Path.of(letter + ":\\"))) {
                                drive = letter + ":";
                                command("subst", drive, external.toString());
                                target = Path.of(drive + "\\input");
                                break;
                            }
                            if (drive == null) throw new IOException("No unused drive address is available for the external-drive premise");
                        }
                        alias(path, target, directory);
                        if (!Files.isSameFile(path, target)) throw new IOException("The external-link premise failed");
                        System.out.println("SAVE1 external premise: " + path + " -> " + target + "; original store="
                                + Files.getFileStore(held) + "; redirected store=" + Files.getFileStore(target)
                                + (windows() && drive != null ? "; independent SUBST drive address, physical volume may be shared" : ""));
                    }
                    case NONNUMERIC, NULL, TRUNCATED -> Files.write(path, damaged(original, fault));
                }
            } catch (IOException | RuntimeException failure) {
                try { close(); } catch (IOException cleanup) { failure.addSuppressed(cleanup); }
                throw failure;
            }
        }
        public void close() throws IOException {
            if (closed) return;
            closed = true;
            Files.deleteIfExists(path);
            if (existed) Files.move(held, path);
            if (drive != null) command("subst", drive, "/d");
            if (external != null) deleteTree(external);
        }
    }
    private static byte[] damaged(byte[] original, Fault fault) throws IOException {
        if (fault == Fault.TRUNCATED) return Arrays.copyOf(original, original.length / 2);
        boolean gzip = original.length > 2 && (original[0] & 255) == 0x1f && (original[1] & 255) == 0x8b;
        if (gzip) try (var input = new GZIPInputStream(new ByteArrayInputStream(original))) { original = input.readAllBytes(); }
        JsonElement replacement = fault == Fault.NULL ? JsonNull.INSTANCE : new JsonPrimitive("SAVE1 nonnumeric input");
        byte[] changed;
        try {
            JsonElement json = JsonParser.parseString(new String(original, StandardCharsets.UTF_8));
            if (!replaceNumber(json, replacement)) json = replacement;
            changed = json.toString().getBytes(StandardCharsets.UTF_8);
        } catch (RuntimeException binary) { changed = replacement.toString().getBytes(StandardCharsets.UTF_8); }
        if (!gzip) return changed;
        var encoded = new ByteArrayOutputStream();
        try (var output = new GZIPOutputStream(encoded)) { output.write(changed); }
        return encoded.toByteArray();
    }
    private static boolean replaceNumber(JsonElement json, JsonElement replacement) {
        if (json instanceof JsonObject object) for (var entry : object.entrySet()) {
            if (entry.getValue().isJsonPrimitive() && entry.getValue().getAsJsonPrimitive().isNumber()) { entry.setValue(replacement); return true; }
            if (replaceNumber(entry.getValue(), replacement)) return true;
        }
        if (json instanceof JsonArray array) for (int i = 0; i < array.size(); i++) {
            if (array.get(i).isJsonPrimitive() && array.get(i).getAsJsonPrimitive().isNumber()) { array.set(i, replacement); return true; }
            if (replaceNumber(array.get(i), replacement)) return true;
        }
        return false;
    }
    private static boolean windows() { return System.getProperty("os.name", "").toLowerCase(Locale.ROOT).contains("win"); }
    private static void alias(Path path, Path target, boolean directory) throws IOException {
        try { Files.createSymbolicLink(path, target); }
        catch (IOException | UnsupportedOperationException | SecurityException failure) {
            if (!windows() || !directory) throw new IOException("An actual symbolic link is required: " + path, failure);
            command("cmd.exe", "/d", "/c", "mklink", "/J", path.toString(), target.toString());
        }
    }
    private static void command(String... arguments) throws IOException {
        Process process = new ProcessBuilder(arguments).redirectErrorStream(true).start();
        long pid = process.pid();
        try {
            String detail;
            try (var input = process.getInputStream()) { detail = new String(input.readAllBytes(), StandardCharsets.UTF_8); }
            if (process.waitFor() != 0) throw new IOException("Matrix helper PID " + pid + " failed: " + detail.strip());
        } catch (InterruptedException failure) {
            Thread.currentThread().interrupt();
            process.descendants().forEach(ProcessHandle::destroy); process.destroy();
            throw new IOException("Matrix helper PID " + pid + " was interrupted", failure);
        }
    }
    private static void copyTree(Path source, Path target) throws IOException {
        if (!Files.isDirectory(source)) { Files.copy(source, target); return; }
        try (var paths = Files.walk(source, FileVisitOption.FOLLOW_LINKS)) {
            for (Path path : paths.toList()) {
                Path to = target.resolve(source.relativize(path));
                if (Files.isDirectory(path)) Files.createDirectories(to);
                else Files.copy(path, to);
            }
        }
    }
    private static void deleteTree(Path target) throws IOException {
        // Exactly this cell's TempDirs.create result; walk never follows aliases.
        try (var paths = Files.walk(target)) {
            for (Path path : paths.sorted(Comparator.reverseOrder()).toList()) Files.delete(path);
        }
    }
}
