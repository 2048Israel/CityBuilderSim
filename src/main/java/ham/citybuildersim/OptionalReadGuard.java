package ham.citybuildersim;

import java.io.ByteArrayOutputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.URISyntaxException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Collection;
import java.util.Comparator;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.EnumSet;
import java.util.ArrayDeque;
import java.util.jar.JarFile;

/** Compiled input inventory. WHY (SAVE1 R20): source lists missed the running program's readers. */
final class OptionalReadGuard {
    private OptionalReadGuard() { }
    private static final String PACKAGE = "ham/citybuildersim/";
    private static final String ADAPTER = PACKAGE + "SaveInputs", PATHS = PACKAGE + "SavePaths";
    private static final String PRIMITIVE = "L" + ADAPTER + "$Primitive;", FILES = "java/nio/file/Files";
    private static final Set<String> FILE_INPUTS = Set.of("newInputStream", "newBufferedReader", "newByteChannel",
            "readString", "readAllBytes", "readAllLines", "lines", "list", "walk", "find", "walkFileTree",
            "newDirectoryStream", "exists", "notExists", "isRegularFile", "isDirectory", "isReadable", "isWritable",
            "isExecutable", "isHidden", "size", "getLastModifiedTime", "getAttribute", "readAttributes",
            "readSymbolicLink", "isSameFile", "getOwner", "getPosixFilePermissions", "getFileStore", "mismatch");
    private static final Set<String> PATH_COMPARISONS = Set.of("equals", "startsWith", "endsWith", "compareTo",
            "relativize", "normalize", "toAbsolutePath", "toRealPath");
    private static final Set<String> FILE_STATS = Set.of("exists", "isFile", "isDirectory", "canRead", "canWrite",
            "canExecute", "isHidden", "length", "lastModified", "list", "listFiles", "getCanonicalFile",
            "getCanonicalPath", "getAbsoluteFile", "getAbsolutePath", "compareTo", "equals");
    record InputSite(SaveInputs.Site site, String operation, String targetDescriptor, boolean methodHandle,
                     Set<SaveInputs.Role> roles) { }
    record MatrixRow(SaveInputs.Site site, String operation, Path path, SaveInputs.Role role, String purpose) { }
    record Coverage(List<InputSite> sites, Set<SaveInputs.Site> optionalCallers, List<String> gaps) { }
    private record Ref(String owner, String name, String descriptor) { }
    private record Method(String name, String descriptor, int codeOffset, byte[] code, int handlers, Set<String> annotations) { }
    private record Edge(Unit unit, Method method, int bci, int opcode, Ref target, boolean handle) {
        SaveInputs.Site site() { return new SaveInputs.Site(unit.name, method.name, method.descriptor, bci); }
    }
    private record Inventory(List<Edge> edges, List<InputSite> sites, List<String> violations) { }
    static void check(Path ignoredProject) throws IOException {
        Map<String, byte[]> classes = runtimeClasses(); Inventory inventory = inspect(classes);
        mutationControls(classes, inventory);
        System.out.println("SAVE1 compiled stream/stat/containment mutations independently rejected OK");
        requireClean(inventory);
    }
    static List<InputSite> catalog() throws IOException { return classified(inspect(runtimeClasses())).sites(); }
    /** Exact paths come from actual operations, never a second list of fixture filenames. */
    static List<MatrixRow> matrix(Collection<SaveInputs.Input> observed) throws IOException {
        requireCoverage(observed); var rows = new LinkedHashSet<MatrixRow>();
        for (SaveInputs.Input input : observed)
            if (input.role() == SaveInputs.Role.OPTIONAL)
                rows.add(new MatrixRow(input.site(), input.operation(), input.path(), input.role(), input.purpose()));
        return List.copyOf(rows);
    }
    static Coverage coverage(Collection<SaveInputs.Input> observed) throws IOException {
        Inventory inventory = inspect(runtimeClasses()); requireClean(inventory);
        Coverage classified = classified(inventory);
        Map<SaveInputs.Site, InputSite> all = new LinkedHashMap<>();
        Set<SaveInputs.Site> expected = new LinkedHashSet<>(), callers = new LinkedHashSet<>(classified.optionalCallers());
        var gaps = new ArrayList<>(classified.gaps());
        for (InputSite site : classified.sites()) {
            all.put(site.site(), site);
            if (site.roles().contains(SaveInputs.Role.OPTIONAL)) expected.add(site.site());
        }
        if (expected.isEmpty()) gaps.add("The compiled optional input catalog is empty");
        for (SaveInputs.Input input : observed) {
            if (input.path() == null || input.role() == null || input.purpose() == null || input.purpose().isBlank())
                throw new IOException("An observed input has no exact path, role or purpose: " + input);
            InputSite declared = all.get(input.site());
            if (declared == null) { gaps.add("An observed input has no compiled primitive site: " + input.site()); continue; }
            if (!declared.roles().contains(input.role()))
                gaps.add("The compiled role set " + declared.roles() + " did not admit " + input.role() + " at " + input.site());
            if (input.role() == SaveInputs.Role.OPTIONAL) {
                expected.remove(input.site());
                callers.removeAll(input.callers());
            }
        }
        for (SaveInputs.Site site : expected) gaps.add("Unexercised compiled OPTIONAL input: " + site);
        for (SaveInputs.Site site : callers) gaps.add("Unexercised compiled OPTIONAL caller: " + site);
        return new Coverage(classified.sites(), classified.optionalCallers(), List.copyOf(new LinkedHashSet<>(gaps)));
    }
    static void requireCoverage(Collection<SaveInputs.Input> observed) throws IOException {
        Coverage report = coverage(observed);
        if (!report.gaps().isEmpty()) throw new IOException("Compiled input coverage gaps: " + limited(report.gaps()));
    }
    private static void requireClean(Inventory inventory) throws IOException {
        if (!inventory.violations.isEmpty()) throw new IOException("Compiled input boundary violations: " + limited(inventory.violations));
    }
    private static String limited(Collection<?> values) {
        return values.stream().limit(24).map(Object::toString).collect(java.util.stream.Collectors.joining("; "))
                + (values.size() > 24 ? "; ... " + values.size() + " total" : "");
    }
    private static Map<String, byte[]> runtimeClasses() throws IOException {
        final Path location;
        try { location = Path.of(OptionalReadGuard.class.getProtectionDomain().getCodeSource().getLocation().toURI()); }
        catch (URISyntaxException | RuntimeException failure) { throw new IOException("Cannot locate the running class files", failure); }
        Map<String, byte[]> classes = new LinkedHashMap<>();
        if (Files.isDirectory(location)) {
            Path root = location.resolve(PACKAGE);
            if (!Files.isDirectory(root)) throw new IOException("The runtime class directory is missing: " + root);
            try (var files = Files.walk(root)) {
                for (Path file : files.filter(path -> path.toString().endsWith(".class")).sorted().toList()) {
                    String name = location.relativize(file).toString().replace('\\', '/');
                    classes.put(name.substring(0, name.length() - 6), Files.readAllBytes(file));
                }
            }
        } else {
            try (JarFile jar = new JarFile(location.toFile())) {
                var entries = jar.stream().filter(entry -> !entry.isDirectory() && entry.getName().startsWith(PACKAGE)
                        && entry.getName().endsWith(".class")).sorted(Comparator.comparing(java.util.jar.JarEntry::getName)).toList();
                for (var entry : entries) try (InputStream bytes = jar.getInputStream(entry)) {
                    classes.put(entry.getName().substring(0, entry.getName().length() - 6), bytes.readAllBytes());
                }
            }
        }
        if (!classes.containsKey(ADAPTER) || !classes.containsKey(PATHS)) throw new IOException("The runtime input boundary classes are missing");
        return classes;
    }
    /** Harness naming follows the packaging convention; no game reader is exempt by save affinity. */
    private static boolean production(String name) {
        String outer = name.substring(name.lastIndexOf('/') + 1).split("\\$", 2)[0];
        return !name.startsWith(PACKAGE + "tools/") && !outer.endsWith("Check") && !outer.endsWith("Bench")
                && !outer.endsWith("Probe") && !outer.endsWith("Fixture") && !outer.endsWith("Harness") && !outer.endsWith("Finding")
                && !Set.of("AllChecks", "OptionalReadGuard", "LongPlaytest", "Timing", "KnownReds", "TempDirs",
                        "PagePictures", "ScreenPictures").contains(outer);
    }
    private static boolean boundary(String name, String owner) { return name.equals(owner) || name.startsWith(owner + "$"); }
    private static Inventory inspect(Map<String, byte[]> bytes) throws IOException {
        Map<String, Unit> units = new LinkedHashMap<>(); Set<Ref> primitives = new HashSet<>();
        for (var entry : bytes.entrySet()) {
            Unit unit = new Unit(entry.getValue()); units.put(unit.name, unit);
            if (unit.name.equals(ADAPTER)) for (Method method : unit.methods)
                if (method.annotations.contains(PRIMITIVE)) primitives.add(new Ref(unit.name, method.name, method.descriptor));
        }
        if (primitives.isEmpty()) throw new IOException("The running adapter has no retained primitive annotations");
        var edges = new ArrayList<Edge>(); var sites = new ArrayList<InputSite>(); var violations = new ArrayList<String>();
        for (Unit unit : units.values()) {
            if (!production(unit.name)) continue;
            for (Method method : unit.methods) for (Edge edge : unit.edges(method)) {
                edges.add(edge);
                if (primitives.contains(edge.target) && !boundary(unit.name, ADAPTER))
                    sites.add(new InputSite(edge.site(), edge.target.name, edge.target.descriptor, edge.handle, Set.of()));
                String forbidden = forbidden(edge.target, unit.name, method, unit.observedPrimitive(method));
                if (forbidden != null) violations.add(edge.site() + " -> " + edge.target.owner + "." + edge.target.name
                        + edge.target.descriptor + " (" + forbidden + (edge.handle ? ", method handle" : "") + ")");
            }
        }
        capabilityFactories(edges, violations);
        return new Inventory(List.copyOf(edges), List.copyOf(sites), List.copyOf(violations));
    }
    /** These mint exact required operands; this list grants no reader or optional-input exemption. */
    private static void capabilityFactories(List<Edge> edges, List<String> violations) {
        Map<String, Integer> required = Map.ofEntries(
                Map.entry("GameLog.rotate", 1), Map.entry("GameFiles.installNativeHistory", 1),
                Map.entry("GameFiles.withWriteLock", 1), Map.entry("GameFiles.swapIn", 1),
                Map.entry("PendingHistories.retainReplacement", 1), Map.entry("SavedHistory.checkReplacement", 1),
                Map.entry("SavedGenerations.withLock", 1), Map.entry("SavedGenerations$Publication.requiredInputs", 1),
                Map.entry("SaveConversions.convert", 1), Map.entry("SaveConversions.prepareInputs", 1),
                Map.entry("SaveConversions.requiredCityRead", 1), Map.entry("SaveConversions.verifyRequiredSource", 1),
                Map.entry("SaveConversions.convertedMap", 1), Map.entry("SaveConversions$Prepared.acceptProtection", 1),
                Map.entry("SaveConversions$Prepared.acceptInputs", 1), Map.entry("SaveWriter$Job.writeObserved", 1));
        Map<String, Integer> resolution = Map.of("SavePaths.currentOutput", 1, "SavePaths.canonical", 1,
                "SavePaths.nearestExisting", 1, "SaveInputs.required", 1);
        Map<String, Integer> actualRequired = new LinkedHashMap<>(), actualResolution = new LinkedHashMap<>();
        for (Edge edge : edges) if (edge.target.owner.equals(ADAPTER)
                && Set.of("required", "resolution").contains(edge.target.name)) {
            String method = edge.method.name;
            if (method.startsWith("lambda$")) method = method.substring(7, method.lastIndexOf('$'));
            String key = edge.unit.name.substring(PACKAGE.length()) + "." + method;
            Map<String, Integer> expected = edge.target.name.equals("required") ? required : resolution;
            Map<String, Integer> actual = edge.target.name.equals("required") ? actualRequired : actualResolution;
            actual.merge(key, 1, Integer::sum);
            if (!expected.containsKey(key) || edge.handle)
                violations.add(edge.site() + " -> " + edge.target.name + " (undeclared required capability factory)");
        }
        for (var entry : required.entrySet()) if (!entry.getValue().equals(actualRequired.get(entry.getKey())))
            violations.add("Required capability factory count " + entry.getKey() + ": expected " + entry.getValue() + ", actual " + actualRequired.getOrDefault(entry.getKey(), 0));
        for (var entry : resolution.entrySet()) if (!entry.getValue().equals(actualResolution.get(entry.getKey())))
            violations.add("Address capability factory count " + entry.getKey() + ": expected " + entry.getValue() + ", actual " + actualResolution.getOrDefault(entry.getKey(), 0));
    }
    /** Roles flow from the compiled callback supplied to a boundary, including otherwise unexecuted readers. */
    private static Coverage classified(Inventory inventory) throws IOException {
        Map<Ref, List<Edge>> methods = new LinkedHashMap<>();
        for (Edge edge : inventory.edges) methods.computeIfAbsent(new Ref(edge.unit.name, edge.method.name, edge.method.descriptor),
                ignored -> new ArrayList<>()).add(edge);
        Map<Ref, EnumSet<SaveInputs.Role>> roles = new LinkedHashMap<>();
        Map<Edge, SaveInputs.Role> boundaryRoles = new LinkedHashMap<>();
        Map<Edge, Set<Ref>> callbacks = new LinkedHashMap<>();
        Set<Edge> callbackEdges = new HashSet<>();
        Set<SaveInputs.Site> boundaries = new LinkedHashSet<>();
        for (List<Edge> edges : methods.values()) for (Edge boundary : edges) {
            SaveInputs.Role role = boundaryRole(boundary);
            if (role == null) continue;
            boundaryRoles.put(boundary, role);
            int latest = -1;
            for (Edge candidate : edges) if (candidate.handle && candidate.bci < boundary.bci
                    && methods.containsKey(candidate.target)) latest = Math.max(latest, candidate.bci);
            if (latest >= 0) for (Edge callback : edges) if (callback.handle && callback.bci == latest && methods.containsKey(callback.target)) {
                callbackEdges.add(callback);
                callbacks.computeIfAbsent(boundary, ignored -> new LinkedHashSet<>()).add(callback.target);
                roles.computeIfAbsent(callback.target, ignored -> EnumSet.noneOf(SaveInputs.Role.class)).add(role);
            }
            if (role == SaveInputs.Role.OPTIONAL) boundaries.add(boundary.site());
        }
        // Interfaces and inherited virtual methods keep every production implementation in the conservative graph.
        Map<Ref, List<Ref>> targets = new LinkedHashMap<>();
        Map<String, List<Ref>> signatures = new LinkedHashMap<>();
        for (Ref method : methods.keySet()) signatures.computeIfAbsent(method.name + method.descriptor, ignored -> new ArrayList<>()).add(method);
        Map<String, Unit> units = new LinkedHashMap<>();
        for (Edge edge : inventory.edges) units.put(edge.unit.name, edge.unit);
        for (Edge edge : inventory.edges) {
            if (targets.containsKey(edge.target)) continue;
            var found = new LinkedHashSet<Ref>();
            if (methods.containsKey(edge.target)) found.add(edge.target);
            if (edge.opcode == 0xb6 || edge.opcode == 0xb9)
                for (Ref candidate : signatures.getOrDefault(edge.target.name + edge.target.descriptor, List.of()))
                    if (subtype(candidate.owner, edge.target.owner, units, new HashSet<>())) found.add(candidate);
            targets.putIfAbsent(edge.target, List.copyOf(found));
        }
        boolean changed;
        do {
            changed = false;
            for (var entry : methods.entrySet()) {
                Set<SaveInputs.Role> incoming = roles.get(entry.getKey());
                if (incoming == null || incoming.isEmpty()) continue;
                for (Edge edge : entry.getValue()) if (edge.target.owner.equals(ADAPTER) && edge.target.name.equals("resolution"))
                    for (Ref callback : callbacks.getOrDefault(edge, Set.of()))
                        for (SaveInputs.Role role : incoming) if (role == SaveInputs.Role.OPTIONAL || role == SaveInputs.Role.RESOURCE || role == SaveInputs.Role.EXPORT)
                            if (roles.computeIfAbsent(callback, ignored -> EnumSet.noneOf(SaveInputs.Role.class)).add(role)) changed = true;
                for (Edge edge : entry.getValue()) if (!callbackEdges.contains(edge) && !boundaryRoles.containsKey(edge))
                    for (Ref target : targets.getOrDefault(edge.target, List.of()))
                        if (roles.computeIfAbsent(target, ignored -> EnumSet.noneOf(SaveInputs.Role.class)).addAll(incoming)) changed = true;
            }
        } while (changed);
        Set<Ref> reads = new LinkedHashSet<>();
        Set<SaveInputs.Site> primitiveSites = new HashSet<>();
        for (InputSite input : inventory.sites) primitiveSites.add(input.site());
        for (Edge edge : inventory.edges) if (primitiveSites.contains(edge.site())) {
            Ref owner = new Ref(edge.unit.name, edge.method.name, edge.method.descriptor);
            if (roles.getOrDefault(owner, EnumSet.noneOf(SaveInputs.Role.class)).contains(SaveInputs.Role.OPTIONAL)) reads.add(owner);
        }
        Set<Ref> physicalReaders = Set.copyOf(reads);
        do {
            changed = false;
            for (var entry : methods.entrySet()) if (!reads.contains(entry.getKey())
                    && roles.getOrDefault(entry.getKey(), EnumSet.noneOf(SaveInputs.Role.class)).contains(SaveInputs.Role.OPTIONAL))
                for (Edge edge : entry.getValue()) if (!callbackEdges.contains(edge) && !boundaryRoles.containsKey(edge)
                        && targets.getOrDefault(edge.target, List.of()).stream().anyMatch(reads::contains)) {
                    changed |= reads.add(entry.getKey()); break;
                }
        } while (changed);
        var sites = new ArrayList<InputSite>(); var gaps = new ArrayList<String>();
        for (InputSite input : inventory.sites) {
            Ref owner = new Ref(input.site().owner(), input.site().method(), input.site().descriptor());
            Set<SaveInputs.Role> possible = roles.containsKey(owner) ? Set.copyOf(roles.get(owner)) : Set.of();
            sites.add(new InputSite(input.site(), input.operation(), input.targetDescriptor(), input.methodHandle(), possible));
            if (possible.isEmpty()) gaps.add("An input has no compiled boundary role: " + input.site());
            if (input.methodHandle()) gaps.add("A primitive method reference needs a normal observable adapter call: " + input.site());
        }
        Set<SaveInputs.Site> callers = new LinkedHashSet<>();
        Set<Ref> optionalEntries = new LinkedHashSet<>();
        for (Edge boundary : callbacks.keySet()) if (boundaryRoles.get(boundary) == SaveInputs.Role.OPTIONAL
                && callbacks.get(boundary).stream().anyMatch(reads::contains)) {
            if (!boundary(boundary.unit.name, ADAPTER)) callers.add(boundary.site());
            optionalEntries.add(new Ref(boundary.unit.name, boundary.method.name, boundary.method.descriptor));
        }
        // Incoming calls to physical readers and complete optional entry parsers are obligations.
        // Transitive simulation/resource methods do not acquire an input obligation of their own.
        for (var entry : methods.entrySet()) for (Edge edge : entry.getValue())
            if (!edge.handle && !boundary(edge.unit.name, ADAPTER) && !boundaryRoles.containsKey(edge)) {
                boolean optionalCaller = roles.getOrDefault(entry.getKey(), EnumSet.noneOf(SaveInputs.Role.class)).contains(SaveInputs.Role.OPTIONAL);
                if (targets.getOrDefault(edge.target, List.of()).stream().anyMatch(target -> optionalEntries.contains(target)
                        || optionalCaller && physicalReaders.contains(target))) callers.add(edge.site());
            }
        return new Coverage(List.copyOf(sites), Set.copyOf(callers), List.copyOf(gaps));
    }
    private static boolean subtype(String candidate, String owner, Map<String, Unit> units, Set<String> seen) {
        if (candidate.equals(owner)) return true;
        Unit unit = units.get(candidate);
        if (unit == null || !seen.add(candidate)) return false;
        for (String parent : unit.parents) if (subtype(parent, owner, units, seen)) return true;
        return false;
    }
    private static SaveInputs.Role boundaryRole(Edge edge) throws IOException {
        if (edge.target.owner.equals(PACKAGE + "OptionalReads") && Set.of("read", "backup").contains(edge.target.name)
                || edge.target.owner.equals(ADAPTER) && edge.target.name.equals("optional")) return SaveInputs.Role.OPTIONAL;
        if (edge.target.owner.equals(ADAPTER) && edge.target.name.equals("resolution")) return SaveInputs.Role.REQUIRED_CURRENT_OUTPUT;
        if (!edge.target.owner.equals(ADAPTER) || !Set.of("required", "nonSave").contains(edge.target.name)) return null;
        SaveInputs.Role role = edge.target.name.equals("required") ? SaveInputs.Role.REQUIRED_CURRENT_OUTPUT : SaveInputs.Role.RESOURCE;
        for (int bci = 0; bci < edge.bci; bci += instructionLength(edge.method.code, bci)) if ((edge.method.code[bci] & 255) == 0xb2) {
            Ref field = edge.unit.ref(u2(edge.method.code, bci + 1));
            if (field.owner.equals(ADAPTER + "$Role")) role = SaveInputs.Role.valueOf(field.name);
            if (field.owner.equals(ADAPTER + "$External")) role = SaveInputs.Role.valueOf(field.name);
        }
        return role;
    }
    private static String forbidden(Ref target, String caller, Method method, boolean primitive) {
        if (target.owner.equals("java/nio/file/Path") && PATH_COMPARISONS.contains(target.name))
            return boundary(caller, PATHS) || caller.equals(ADAPTER) && primitive && target.name.equals("toRealPath")
                    ? null : "path comparison/resolution outside SavePaths";
        if (caller.equals(ADAPTER) && primitive) return null;
        if (target.owner.equals(FILES) && (FILE_INPUTS.contains(target.name)
                || target.name.equals("copy") && target.descriptor.startsWith("(Ljava/nio/file/Path;"))) return "raw physical input outside SaveInputs";
        if ((target.owner.equals("java/nio/channels/FileChannel") || target.owner.equals("java/nio/channels/AsynchronousFileChannel"))
                && target.name.equals("open")) {
            if (caller.equals(ADAPTER) && method.name.equals("outputChannel") && target.owner.equals("java/nio/channels/FileChannel")
                    && method.descriptor.equals("(Ljava/nio/file/Path;[Ljava/nio/file/OpenOption;)Ljava/nio/channels/FileChannel;")) return null;
            return "raw channel open outside SaveInputs";
        }
        if (Set.of("java/io/FileInputStream", "java/io/FileReader", "java/io/RandomAccessFile").contains(target.owner)
                && target.name.equals("<init>")) return "raw file reader outside SaveInputs";
        if (target.owner.equals("java/io/File") && FILE_STATS.contains(target.name)) return "raw File stat/comparison outside SaveInputs";
        if (target.owner.equals("java/nio/file/spi/FileSystemProvider") && (FILE_INPUTS.contains(target.name)
                || Set.of("checkAccess", "newFileChannel", "newAsynchronousFileChannel").contains(target.name))) return "raw provider input outside SaveInputs";
        return null;
    }
    /** Redirect three independent real invokestatic sites; descriptors preserve the verifier's stack shape. */
    private static void mutationControls(Map<String, byte[]> original, Inventory inventory) throws IOException {
        Edge stream = controlEdge(inventory, Set.of("newInputStream", "readAllBytes", "readString"), false);
        Edge stat = controlEdge(inventory, Set.of("exists", "notExists", "isRegularFile", "isDirectory", "readAttributes"), false);
        Edge containment = controlEdge(inventory, Set.of("contains", "same"), true);
        mutation(original, stream, new Ref(FILES, stream.target.name, stream.target.descriptor), "stream bypass");
        mutation(original, stat, new Ref(FILES, stat.target.name, stat.target.descriptor), "stat bypass");
        mutation(original, containment, new Ref(FILES, "isSameFile", containment.target.descriptor), "containment bypass");
    }
    private static Edge controlEdge(Inventory inventory, Set<String> names, boolean containment) throws IOException {
        for (Edge edge : inventory.edges) if (!boundary(edge.unit.name, ADAPTER) && !edge.handle && edge.opcode == 0xb8 && names.contains(edge.target.name)
                && (edge.target.owner.equals(ADAPTER) || containment && edge.target.owner.equals(PATHS))
                && (!containment || edge.target.descriptor.equals("(Ljava/nio/file/Path;Ljava/nio/file/Path;)Z"))) return edge;
        throw new IOException("No actual compiled " + (containment ? "containment" : names) + " input callsite is available for a mutation control");
    }
    private static void mutation(Map<String, byte[]> original, Edge edge, Ref replacement, String label) throws IOException {
        Map<String, byte[]> changed = new LinkedHashMap<>(original);
        changed.put(edge.unit.name, edge.unit.redirect(edge, replacement));
        Inventory mutated = inspect(changed); String site = edge.site().toString();
        if (mutated.violations.stream().noneMatch(problem -> problem.startsWith(site + " -> ") && problem.contains(replacement.owner + "." + replacement.name)))
            throw new IOException("The compiled " + label + " mutation was not rejected at " + site);
    }
    /** Small class-file reader retaining code offsets and BootstrapMethods, without a compiler or ASM. */
    private static final class Unit {
        final byte[] bytes;
        final Object[] pool;
        final int[] tags;
        final int poolEnd;
        final String name;
        final Set<String> parents = new LinkedHashSet<>();
        final List<Method> methods = new ArrayList<>();
        final List<int[]> bootstraps = new ArrayList<>();
        Unit(byte[] bytes) throws IOException {
            this.bytes = bytes; Cursor in = new Cursor(bytes);
            if (in.i4() != 0xcafebabe) throw new IOException("Invalid class-file magic");
            in.skip(4); int count = in.u2(); pool = new Object[count]; tags = new int[count];
            for (int index = 1; index < count; index++) {
                int tag = tags[index] = in.u1();
                switch (tag) {
                    case 1 -> { int length = in.u2(); pool[index] = modifiedUtf(bytes, in.position, length); in.skip(length); }
                    case 3, 4 -> in.skip(4);
                    case 5, 6 -> { in.skip(8); index++; }
                    case 7, 8, 16, 19, 20 -> pool[index] = in.u2();
                    case 9, 10, 11, 12, 17, 18 -> pool[index] = new int[]{in.u2(), in.u2()};
                    case 15 -> pool[index] = new int[]{in.u1(), in.u2()};
                    default -> throw new IOException("Unsupported constant-pool tag " + tag);
                }
            }
            poolEnd = in.position; in.skip(2); name = className(in.u2()); int parent = in.u2();
            if (parent != 0) parents.add(className(parent));
            int interfaces = in.u2(); for (int i = 0; i < interfaces; i++) parents.add(className(in.u2()));
            int fields = in.u2();
            for (int index = 0; index < fields; index++) { in.skip(6); skipAttributes(in); }
            int methodCount = in.u2();
            for (int index = 0; index < methodCount; index++) {
                in.skip(2); String method = utf(in.u2()), descriptor = utf(in.u2());
                int codeOffset = -1, handlers = 0; byte[] code = new byte[0]; Set<String> annotations = new HashSet<>();
                int attributes = in.u2();
                for (int attr = 0; attr < attributes; attr++) {
                    String attribute = utf(in.u2()); int end = in.end(in.i4());
                    if (attribute.equals("Code")) {
                        in.skip(4); int length = in.i4(); codeOffset = in.position; code = in.bytes(length); handlers = in.u2();
                    } else if (attribute.equals("RuntimeVisibleAnnotations") || attribute.equals("RuntimeInvisibleAnnotations")) {
                        int total = in.u2(); for (int a = 0; a < total; a++) annotation(in, annotations);
                    }
                    in.position = end;
                }
                methods.add(new Method(method, descriptor, codeOffset, code, handlers, Set.copyOf(annotations)));
            }
            int attributes = in.u2();
            for (int index = 0; index < attributes; index++) {
                String attribute = utf(in.u2()); int end = in.end(in.i4());
                if (attribute.equals("BootstrapMethods")) {
                    int total = in.u2();
                    for (int b = 0; b < total; b++) {
                        int handle = in.u2(), size = in.u2(); int[] refs = new int[size + 1]; refs[0] = handle;
                        for (int arg = 1; arg <= size; arg++) refs[arg] = in.u2(); bootstraps.add(refs);
                    }
                }
                in.position = end;
            }
            if (in.position != bytes.length) throw new IOException("Class-file length mismatch: " + name);
        }
        private static String modifiedUtf(byte[] bytes, int start, int length) throws IOException {
            byte[] encoded = new byte[length + 2]; encoded[0] = (byte)(length >>> 8); encoded[1] = (byte)length;
            System.arraycopy(bytes, start, encoded, 2, length);
            try (var input = new java.io.DataInputStream(new java.io.ByteArrayInputStream(encoded))) { return input.readUTF(); }
        }
        private String utf(int index) { return (String)pool[index]; }
        /** A primitive's first call must be its observer, with no branch or exception-handler bypass. */
        private boolean observedPrimitive(Method method) throws IOException {
            if (!name.equals(ADAPTER) || !method.annotations.contains(PRIMITIVE) || method.handlers != 0) return false;
            for (int bci = 0; bci < method.code.length; bci += instructionLength(method.code, bci)) {
                int opcode = method.code[bci] & 255;
                if (opcode >= 0xb6 && opcode <= 0xba) {
                    if (opcode != 0xb8) return false;
                    return ref(u2(method.code, bci + 1)).equals(new Ref(ADAPTER, "before", "(Ljava/lang/String;Ljava/nio/file/Path;)V"));
                }
                if (opcode >= 0x99 && opcode <= 0xab || opcode >= 0xac && opcode <= 0xb1
                        || opcode == 0xbf || opcode >= 0xc6 && opcode <= 0xc9) return false;
            }
            return false;
        }
        private String className(int index) { return utf((Integer)pool[index]); }
        private Ref ref(int index) {
            int[] member = (int[])pool[index], descriptor = (int[])pool[member[1]];
            return new Ref(className(member[0]), utf(descriptor[0]), utf(descriptor[1]));
        }
        private void skipAttributes(Cursor in) throws IOException {
            int count = in.u2(); for (int index = 0; index < count; index++) { in.skip(2); in.skip(in.i4()); }
        }
        private void annotation(Cursor in, Set<String> annotations) throws IOException {
            annotations.add(utf(in.u2())); int count = in.u2();
            for (int index = 0; index < count; index++) { in.skip(2); element(in); }
        }
        private void element(Cursor in) throws IOException {
            switch (in.u1()) {
                case 'B', 'C', 'D', 'F', 'I', 'J', 'S', 'Z', 's', 'c' -> in.skip(2);
                case 'e' -> in.skip(4);
                case '@' -> annotation(in, new HashSet<>());
                case '[' -> { int length = in.u2(); for (int index = 0; index < length; index++) element(in); }
                default -> throw new IOException("Invalid annotation element");
            }
        }
        List<Edge> edges(Method method) throws IOException {
            var result = new ArrayList<Edge>();
            for (int bci = 0; bci < method.code.length;) {
                int opcode = method.code[bci] & 255;
                if (opcode >= 0xb6 && opcode <= 0xb9) result.add(new Edge(this, method, bci, opcode, ref(u2(method.code, bci + 1)), false));
                else if (opcode == 0xba) {
                    int[] dynamic = (int[])pool[u2(method.code, bci + 1)];
                    handles(dynamic[0], method, bci, opcode, result, new HashSet<>());
                } else if (opcode == 0x12 || opcode == 0x13 || opcode == 0x14) {
                    int constant = opcode == 0x12 ? method.code[bci + 1] & 255 : u2(method.code, bci + 1);
                    constantHandle(constant, method, bci, opcode, result, new HashSet<>());
                }
                int length = instructionLength(method.code, bci);
                if (length <= 0 || bci + length > method.code.length) throw new IOException("Invalid instruction at " + name + "." + method.name + "@" + bci);
                bci += length;
            }
            return result;
        }
        private void handles(int bootstrap, Method method, int bci, int opcode, List<Edge> result, Set<Integer> seen) throws IOException {
            if (bootstrap < 0 || bootstrap >= bootstraps.size()) throw new IOException("Invalid bootstrap index in " + name);
            for (int constant : bootstraps.get(bootstrap)) constantHandle(constant, method, bci, opcode, result, seen);
        }
        private void constantHandle(int constant, Method method, int bci, int opcode, List<Edge> result, Set<Integer> seen) throws IOException {
            if (!seen.add(constant)) return;
            if (tags[constant] == 15) {
                int[] handle = (int[])pool[constant];
                if (tags[handle[1]] == 10 || tags[handle[1]] == 11) result.add(new Edge(this, method, bci, opcode, ref(handle[1]), true));
            } else if (tags[constant] == 17) handles(((int[])pool[constant])[0], method, bci, opcode, result, seen);
        }
        byte[] redirect(Edge edge, Ref target) throws IOException {
            if (edge.opcode != 0xb8 || edge.handle) throw new IOException("Only an actual invokestatic can be redirected");
            if (pool.length + 6 > 65535) throw new IOException("Mutation constant pool would overflow");
            ByteArrayOutputStream appended = new ByteArrayOutputStream();
            try (DataOutputStream out = new DataOutputStream(appended)) {
                out.writeByte(1); out.writeUTF(target.owner);
                out.writeByte(7); out.writeShort(pool.length);
                out.writeByte(1); out.writeUTF(target.name);
                out.writeByte(1); out.writeUTF(target.descriptor);
                out.writeByte(12); out.writeShort(pool.length + 2); out.writeShort(pool.length + 3);
                out.writeByte(10); out.writeShort(pool.length + 1); out.writeShort(pool.length + 4);
            }
            byte[] extra = appended.toByteArray(); ByteArrayOutputStream changed = new ByteArrayOutputStream(bytes.length + extra.length);
            changed.write(bytes, 0, 8); changed.write((pool.length + 6) >>> 8); changed.write(pool.length + 6);
            changed.write(bytes, 10, poolEnd - 10); changed.write(extra); changed.write(bytes, poolEnd, bytes.length - poolEnd);
            byte[] result = changed.toByteArray(); int operand = edge.method.codeOffset + edge.bci + 1 + extra.length;
            result[operand] = (byte)((pool.length + 5) >>> 8); result[operand + 1] = (byte)(pool.length + 5); return result;
        }
    }
    private static final class Cursor {
        final byte[] bytes; int position;
        Cursor(byte[] bytes) { this.bytes = bytes; }
        int u1() throws IOException { check(1); return bytes[position++] & 255; }
        int u2() throws IOException { return u1() << 8 | u1(); }
        int i4() throws IOException { return u2() << 16 | u2(); }
        void check(int length) throws IOException { if (length < 0 || length > bytes.length - position) throw new IOException("Truncated class file"); }
        void skip(int length) throws IOException { check(length); position += length; }
        int end(int length) throws IOException { check(length); return position + length; }
        byte[] bytes(int length) throws IOException { check(length); byte[] result = java.util.Arrays.copyOfRange(bytes, position, position + length); position += length; return result; }
    }
    private static int u2(byte[] code, int index) { return (code[index] & 255) << 8 | code[index + 1] & 255; }
    private static int i4(byte[] code, int index) { return u2(code, index) << 16 | u2(code, index + 2); }
    private static int instructionLength(byte[] code, int bci) throws IOException {
        int opcode = code[bci] & 255;
        return switch (opcode) {
            case 0x10, 0x12, 0x15, 0x16, 0x17, 0x18, 0x19, 0x36, 0x37, 0x38, 0x39, 0x3a, 0xa9, 0xbc -> 2;
            case 0x11, 0x13, 0x14, 0x84, 0x99, 0x9a, 0x9b, 0x9c, 0x9d, 0x9e, 0x9f, 0xa0, 0xa1, 0xa2,
                    0xa3, 0xa4, 0xa5, 0xa6, 0xa7, 0xa8, 0xb2, 0xb3, 0xb4, 0xb5, 0xb6, 0xb7, 0xb8,
                    0xbb, 0xbd, 0xc0, 0xc1, 0xc6, 0xc7 -> 3;
            case 0xc5 -> 4;
            case 0xb9, 0xba, 0xc8, 0xc9 -> 5;
            case 0xc4 -> (code[bci + 1] & 255) == 0x84 ? 6 : 4;
            case 0xaa -> {
                int aligned = (bci + 4) & ~3;
                if (aligned + 12 > code.length) throw new IOException("Truncated tableswitch");
                long entries = (long)i4(code, aligned + 8) - i4(code, aligned + 4) + 1;
                long length = aligned - bci + 12L + 4L * entries;
                if (entries < 0 || length > Integer.MAX_VALUE) throw new IOException("Invalid tableswitch"); yield (int)length;
            }
            case 0xab -> {
                int aligned = (bci + 4) & ~3;
                if (aligned + 8 > code.length) throw new IOException("Truncated lookupswitch");
                int entries = i4(code, aligned + 4); long length = aligned - bci + 8L + 8L * entries;
                if (entries < 0 || length > Integer.MAX_VALUE) throw new IOException("Invalid lookupswitch"); yield (int)length;
            }
            default -> {
                if (opcode > 0xc9) throw new IOException("Unsupported bytecode opcode " + opcode); yield 1;
            }
        };
    }
}
