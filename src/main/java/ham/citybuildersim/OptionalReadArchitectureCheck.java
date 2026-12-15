package ham.citybuildersim;

import com.sun.source.tree.ClassTree;
import com.sun.source.tree.BlockTree;
import com.sun.source.tree.CatchTree;
import com.sun.source.tree.CompilationUnitTree;
import com.sun.source.tree.ExpressionTree;
import com.sun.source.tree.EnhancedForLoopTree;
import com.sun.source.tree.ForLoopTree;
import com.sun.source.tree.IdentifierTree;
import com.sun.source.tree.LambdaExpressionTree;
import com.sun.source.tree.MemberReferenceTree;
import com.sun.source.tree.MemberSelectTree;
import com.sun.source.tree.MethodInvocationTree;
import com.sun.source.tree.MethodTree;
import com.sun.source.tree.NewClassTree;
import com.sun.source.tree.ParenthesizedTree;
import com.sun.source.tree.SwitchTree;
import com.sun.source.tree.SwitchExpressionTree;
import com.sun.source.tree.Tree;
import com.sun.source.tree.TryTree;
import com.sun.source.tree.TypeCastTree;
import com.sun.source.tree.VariableTree;
import com.sun.source.util.JavacTask;
import com.sun.source.util.SourcePositions;
import com.sun.source.util.TreeScanner;
import com.sun.source.util.Trees;
import java.io.IOException;
import java.net.URI;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.IdentityHashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import javax.tools.JavaFileObject;
import javax.tools.SimpleJavaFileObject;
import javax.tools.ToolProvider;

/** Parse-only check of SAVE1's finite optional-input boundary, without loading model classes. */
final class OptionalReadArchitectureCheck {
    private OptionalReadArchitectureCheck() { }
    private static final List<String> SOURCES = List.of("OptionalReads", "SavedHistory", "SaveConversions",
            "SavedTimeline", "SavedBackups", "GameFiles", "PendingHistories", "Recording",
            "SavedGenerations", "SaveWriter", "SavePaths", "Game", "CityMap");
    private static final Set<String> GAME_INPUTS = Set.of("Game.historyInput", "Game.loadHistory",
            "Game.loadEarlierHistory", "Game.readTheMap", "Game.captureSavedMap");
    // These are readers shared with required conservation. Optional incoming edges still need a boundary.
    private static final Set<String> READERS = Set.of(
            "GameFiles.fileHash", "SavePaths.canonical", "SavePaths.within", "SavePaths.bounded", "SavePaths.relative",
            "GameFiles.saveFile", "GameFiles.mapFile", "GameFiles.historyFile", "GameFiles.savesDirectory",
            "GameFiles.recordingsDirectory", "GameFiles.legacyFlatSave", "GameFiles.legacyFlatHistory",
            "SavedGenerations.canonical", "SavedGenerations.savesDirectory", "SavedGenerations.Publication.requiredInputs", "SavedTimeline.Origin.load",
            "SavedHistory.read", "SavedHistory.verifiedRead", "SavedHistory.Reference.capture",
            "SavedHistory.Reference.verify", "SavedHistory.Reference.resolve", "SavedHistory.Reference.load",
            "SavedHistory.Reference.pin", "SavedHistory.Reference.converted", "SavedHistory.Pins.<init>",
            "SavedHistory.Pins.keep", "SavedHistory.Pins.verified", "SavedHistory.Coverage.covers",
            "SaveConversions.Source.capture", "SaveConversions.Source.read", "SaveConversions.Source.verify",
            "SaveConversions.Source.preserved", "SaveConversions.Source.pin", "OptionalReads.Read.read",
            "Recording.generation", "OptionalReads.read", "OptionalReads.absent", "OptionalReads.missingDirectory");
    // Mutation roots classify their raw reads as required, not as optional-reader exemptions.
    private static final Set<String> REQUIRED = Set.of(
            "GameFiles.<init>", "GameFiles.scratch", "GameFiles.migrateLegacy", "GameFiles.copyIfAbsent",
            "GameFiles.readHeader", "GameFiles.slotIsEmpty", "GameFiles.slotIsUnreadable", "GameFiles.slotIsLoadable",
            "GameFiles.preserveFileOriginal", "GameFiles.preserveOrigin", "GameFiles.preserveInterpretedHistory",
            "GameFiles.preserveDisplacedHistory", "GameFiles.preserveBeforeWrite", "GameFiles.withRecordingRewind",
            "GameFiles.swapIn", "GameFiles.writeTemporaryLocked", "GameFiles.copy", "GameFiles.underWriteLock",
            "GameFiles.retainedConversionOriginal", "GameFiles.discoverHistoryProtection", "GameFiles.discoverConversionProtection",
            "GameFiles.preserveConversionOriginals", "GameFiles.verifyConversionInputs", "GameFiles.preserveUnreadableHistory",
            "GameFiles.verifyTrimInputs", "GameFiles.writeLocked", "GameFiles.writeLockFile",
            "GameFiles.requiredCityTarget",
            "SaveConversions.readHeader", "SaveConversions.convert", "SaveConversions.citySource", "SaveConversions.convertedMap",
            "SaveConversions.requiredCityRead", "SaveConversions.verifyRequiredSource",
            "SaveConversions.convertedReference",
            "SaveConversions.convertedHistory", "SaveConversions.Prepared.verifyAbsentConversionInputs",
            "SavedHistory.destinationNeedsPreservation", "SavedHistory.checkReplacement",
            "PendingHistories.protect", "PendingHistories.stage", "PendingHistories.prepare", "PendingHistories.settle",
            "PendingHistories.discardUnpublished", "SavedGenerations.Publication.requiredInputs", "SavedGenerations.store",
            "SavedGenerations.rememberLatest", "SavedGenerations.underWriterLock",
            "Recording.monthTask", "Recording.historyTask", "Recording.hasMonthsFrom", "Recording.dropMonthsFrom",
            "SavedBackups.install", "SavedBackups.cleanup", "SavedBackups.Plan.handles", "GameFiles.captureHistory",
            "GameFiles.captureCurrentHistory", "SavedHistory.Pins.Cleanup.run");
    private static final Set<String> FILE_READS = Set.of("newInputStream", "newBufferedReader", "newByteChannel",
            "readString", "readAllBytes", "readAllLines", "lines", "list", "walk", "find", "newDirectoryStream",
            "exists", "notExists", "isRegularFile", "isDirectory", "isReadable", "isWritable", "size",
            "getLastModifiedTime", "getAttribute", "readAttributes", "readSymbolicLink", "isSameFile", "copy");
    private static final Set<String> INPUT_CONSTRUCTORS = Set.of("FileInputStream", "FileReader", "RandomAccessFile");
    // One mixed publisher has an explicit required-city input edge; its other raw reads remain inventoried.
    private static boolean requiredInputEdge(Method caller, Method callee) {
        return caller.key.equals("SavedGenerations.Publication.prepare") && callee.key.equals("SavedGenerations.Publication.requiredInputs");
    }

    /** Throws with the optional root and source edge; callers turn this into one normal harness assertion. */
    static void check(Path project) throws IOException {
        Path directory = project.resolve("src/main/java/ham/citybuildersim");
        Map<String, String> sources = new LinkedHashMap<>();
        for (String name : SOURCES) sources.put(name, Files.readString(directory.resolve(name + ".java")));
        Model model = parse(sources);
        List<String> failures = model.inspect();
        if (!failures.isEmpty()) throw new IOException("Optional read boundary: " + String.join("; ", failures));
        selfControls(sources, model);
    }

    private static void selfControls(Map<String, String> actual, Model model) throws IOException {
        String start = "package ham.citybuildersim; class Probe { @OptionalReads.Entry Object probe() throws Exception { ";
        String end = " } Object helper() throws Exception { return java.nio.file.Files.readString(java.nio.file.Path.of(\"x\")); } }";
        if (!parse(Map.of("Probe", start + "return OptionalReads.read(\"probe\", null, () -> helper());" + end)).inspectOptional().isEmpty())
            throw new IOException("Optional guard rejected its wrapped control.");
        if (parse(Map.of("Probe", start + "try { return helper(); } catch (Exception e) { return null; }" + end)).inspectOptional().isEmpty())
            throw new IOException("Optional guard accepted a caught helper bypass.");
        String scoped = "package ham.citybuildersim; class Probe { static class Member { Object raw() throws Exception {"
                + " return java.nio.file.Files.readString(java.nio.file.Path.of(\"x\")); } }"
                + " @OptionalReads.Entry Object probe() throws Exception { for (java.nio.file.Path member : java.util.List.<java.nio.file.Path>of())"
                + " member.resolveSibling(member.getFileName()); for (Member member : java.util.List.<Member>of()) member.raw(); return null; } }";
        if (parse(Map.of("Probe", scoped)).inspectOptional().stream().noneMatch(message -> message.contains("Probe.Member.raw") && message.contains("unguarded read")))
            throw new IOException("Optional guard lost a scoped internal reader behind an earlier external variable of the same name.");
        String wrappedScoped = scoped.replace("for (java.nio.file.Path member", "return OptionalReads.read(\"scoped\", null, () -> { for (java.nio.file.Path member")
                .replace("return null; } }", "return null; }); } }");
        if (!parse(Map.of("Probe", wrappedScoped)).inspectOptional().isEmpty())
            throw new IOException("Optional guard confused scoped Path and internal Member bindings inside a boundary.");
        try { parse(Map.of()).inspect(); throw new IOException("Optional guard accepted an empty scan."); }
        catch (IllegalArgumentException expected) { }
        Method node = model.methods.values().stream().filter(method -> method.key.equals("SavedHistory.optional")
                && method.tree.getParameters().size() == 2).findFirst().orElseThrow(() -> new IOException("Missing actual optional mutation control."));
        String source = actual.get("SavedHistory");
        int from = (int) model.positions.getStartPosition(node.unit, node.tree);
        int to = (int) model.positions.getEndPosition(node.unit, node.tree);
        String original = source.substring(from, to);
        String replaced = original.replace("OptionalReads.read(", "OptionalReads.bypassedRead(")
                .replace("OptionalReads.backup(", "OptionalReads.bypassedBackup(");
        if (original.equals(replaced)) throw new IOException("Actual optional mutation removed no boundary.");
        Map<String, String> mutated = new LinkedHashMap<>(actual);
        mutated.put("SavedHistory", source.substring(0, from) + replaced + source.substring(to));
        List<String> bypass = parse(mutated).inspectOptional();
        if (bypass.stream().noneMatch(message -> message.contains("SavedHistory.optional") && message.contains("unguarded")))
            throw new IOException("Optional guard missed the actual SavedHistory.optional wrapper mutation.");
        Method mixed = model.methods.values().stream().filter(method -> method.key.equals("SaveConversions.prepareInputs"))
                .findFirst().orElseThrow(() -> new IOException("Missing actual mixed-input mutation control."));
        String conversions = actual.get("SaveConversions");
        int body = (int) model.positions.getStartPosition(mixed.unit, mixed.tree.getBody()) + 1;
        mutated = new LinkedHashMap<>(actual);
        mutated.put("SaveConversions", conversions.substring(0, body)
                + " java.nio.file.Files.readAllBytes(files.historyFile(slot)); " + conversions.substring(body));
        if (parse(mutated).inspect().stream().noneMatch(message -> message.contains("SaveConversions.prepareInputs") && message.contains("unclassified")))
            throw new IOException("Optional guard accepted a new optional read in the actual mixed prepare method.");
        Method publisher = model.methods.values().stream().filter(method -> method.key.equals("SavedGenerations.Publication.prepare"))
                .findFirst().orElseThrow(() -> new IOException("Missing actual mixed-publication mutation control."));
        String generations = actual.get("SavedGenerations");
        int publicationBody = (int) model.positions.getStartPosition(publisher.unit, publisher.tree.getBody()) + 1;
        mutated = new LinkedHashMap<>(actual);
        mutated.put("SavedGenerations", generations.substring(0, publicationBody)
                + " java.nio.file.Files.readAllBytes(target.resolveSibling(\"autosave-history.json\")); " + generations.substring(publicationBody));
        if (parse(mutated).inspect().stream().noneMatch(message -> message.contains("SavedGenerations.Publication.prepare") && message.contains("unclassified")))
            throw new IOException("Optional guard accepted a new optional read in the actual mixed publication method.");
        int close = source.lastIndexOf('}');
        if (close < 0) throw new IOException("Missing actual SavedHistory class for the incoming-helper control.");
        String caller = " private static Object r19IncomingOriginalsControl(java.nio.file.Path folder) { ";
        String tail = " } ";
        mutated = new LinkedHashMap<>(actual);
        mutated.put("SavedHistory", source.substring(0, close) + caller
                + "return OptionalReads.read(\"control\", folder, () -> originals(folder, \"history.json\")).value();"
                + tail + source.substring(close));
        if (!parse(mutated).inspect().isEmpty())
            throw new IOException("Optional guard rejected a wrapped incoming call to the actual private originals helper.");
        mutated.put("SavedHistory", source.substring(0, close) + caller
                + "try { return originals(folder, \"history.json\"); } catch (java.io.IOException | RuntimeException failure) { return null; }"
                + tail + source.substring(close));
        if (parse(mutated).inspect().stream().noneMatch(message -> message.contains("r19IncomingOriginalsControl")
                && message.contains("needs optional boundary") && message.contains("SavedHistory.originals")))
            throw new IOException("Optional guard accepted an unguarded caught caller of the actual private optional originals helper.");
        String primitiveParameters = "java.nio.file.Path path, String hash, Reference reference, Pins pins";
        List<String> primitiveEdges = List.of("Reference.converted(path, hash, reference.metadata, null, null)", "pins.keep(path, hash)",
                "pins.verified(path, hash)", "((Reference) reference).load()");
        StringBuilder wrappedPrimitives = new StringBuilder(), caughtPrimitives = new StringBuilder();
        for (int index = 0; index < primitiveEdges.size(); index++) {
            String edge = primitiveEdges.get(index);
            String primitiveCaller = " private static Object r19IncomingPrimitiveControl" + index + "(" + primitiveParameters + ") { ";
            wrappedPrimitives.append(primitiveCaller).append("return OptionalReads.read(\"control\", path, () -> ").append(edge).append(").value(); }");
            caughtPrimitives.append(primitiveCaller).append("try { return ").append(edge)
                    .append("; } catch (java.io.IOException | RuntimeException failure) { return null; } }");
        }
        mutated = new LinkedHashMap<>(actual);
        mutated.put("SavedHistory", source.substring(0, close) + wrappedPrimitives + source.substring(close));
        if (!parse(mutated).inspect().isEmpty()) throw new IOException("Optional guard rejected the wrapped shared primitive controls.");
        mutated.put("SavedHistory", source.substring(0, close) + caughtPrimitives + source.substring(close));
        List<String> primitiveFailures = parse(mutated).inspect();
        for (int index = 0; index < primitiveEdges.size(); index++) {
            String callerName = "r19IncomingPrimitiveControl" + index;
            if (primitiveFailures.stream().noneMatch(message -> message.contains(callerName) && message.contains("unclassified raw read")))
                throw new IOException("Optional guard accepted an unguarded caught shared primitive control: " + primitiveEdges.get(index));
        }
        String fieldCaller = " private static class R19IncomingFieldControl { Reference reference; Object open() { ";
        mutated = new LinkedHashMap<>(actual);
        mutated.put("SavedHistory", source.substring(0, close) + fieldCaller
                + "return OptionalReads.read(\"control\", null, () -> this.reference.load()).value(); } }" + source.substring(close));
        if (!parse(mutated).inspect().isEmpty()) throw new IOException("Optional guard rejected a wrapped actual typed-field reader control.");
        mutated.put("SavedHistory", source.substring(0, close) + fieldCaller
                + "try { return this.reference.load(); } catch (java.io.IOException | RuntimeException failure) { return null; } } }" + source.substring(close));
        if (parse(mutated).inspect().stream().noneMatch(message -> message.contains("R19IncomingFieldControl.open") && message.contains("unclassified raw read")))
            throw new IOException("Optional guard accepted an unguarded caught actual typed-field reader control.");
        Method map = model.methods.values().stream().filter(method -> method.key.equals("Game.captureSavedMap"))
                .findFirst().orElseThrow(() -> new IOException("Missing actual optional map capture control."));
        String game = actual.get("Game");
        int mapFrom = (int) model.positions.getStartPosition(map.unit, map.tree.getBody());
        int mapTo = (int) model.positions.getEndPosition(map.unit, map.tree.getBody());
        String mapBody = game.substring(mapFrom + 1, mapTo - 1);
        String mapBypass = mapBody.replace("OptionalReads.read(", "OptionalReads.bypassedRead(");
        if (mapBody.equals(mapBypass)) throw new IOException("Actual map capture mutation removed no boundary.");
        mutated = new LinkedHashMap<>(actual);
        mutated.put("Game", game.substring(0, mapFrom) + "{ try { " + mapBypass
                + " } catch (java.io.IOException | RuntimeException failure) { return null; } }" + game.substring(mapTo));
        if (parse(mutated).inspectOptional().stream().noneMatch(message -> message.contains("Game.captureSavedMap")
                && message.contains("unguarded read") && (message.contains("Files.") || message.contains("GameFiles.mapFile"))))
            throw new IOException("Optional guard accepted the actual map capture outside its boundary under an ordinary catch.");
    }

    private static Model parse(Map<String, String> sources) throws IOException {
        if (sources.isEmpty()) throw new IllegalArgumentException("An empty optional source scan is not evidence.");
        var compiler = ToolProvider.getSystemJavaCompiler();
        if (compiler == null) throw new IOException("The optional source check needs a JDK compiler.");
        List<JavaFileObject> files = new ArrayList<>();
        sources.forEach((name, source) -> files.add(new SimpleJavaFileObject(URI.create("string:///" + name + ".java"), JavaFileObject.Kind.SOURCE) {
            @Override public CharSequence getCharContent(boolean ignoreEncodingErrors) { return source; }
        }));
        try (var manager = compiler.getStandardFileManager(null, null, null)) {
            var diagnostics = new javax.tools.DiagnosticCollector<JavaFileObject>();
            JavacTask task = (JavacTask) compiler.getTask(null, manager, diagnostics, List.of("-proc:none"), null, files);
            List<CompilationUnitTree> units = new ArrayList<>();
            task.parse().forEach(units::add); // Deliberately no analyze(), generation or model class loading.
            if (diagnostics.getDiagnostics().stream().anyMatch(d -> d.getKind() == javax.tools.Diagnostic.Kind.ERROR))
                throw new IOException("The optional source scan could not parse its inputs: " + diagnostics.getDiagnostics().get(0));
            return new Model(units, Trees.instance(task).getSourcePositions());
        }
    }

    private record Binding(String name, String type, ExpressionTree initializer, Binding previous) {
        Binding find(String wanted) {
            for (Binding binding = this; binding != null; binding = binding.previous)
                if (binding.name.equals(wanted)) return binding;
            return null;
        }
    }
    private record Method(String id, String key, String owner, MethodTree tree, CompilationUnitTree unit,
                          Map<Tree, Binding> bindings, boolean optional) { }
    private static String type(Tree tree) {
        if (tree == null) return "";
        return tree.toString().replaceAll("<.*>", "").replace("[]", "").replace("...", "").trim();
    }

    private static final class Model {
        final SourcePositions positions;
        final Map<String, Method> methods = new LinkedHashMap<>();
        final Map<String, List<Method>> named = new HashMap<>();
        final Map<String, String> classes = new HashMap<>();
        final Map<String, String> properties = new HashMap<>();
        final Set<String> optionalVisited = new HashSet<>();
        final List<String> errors = new ArrayList<>();
        Model(List<CompilationUnitTree> units, SourcePositions positions) {
            this.positions = positions;
            for (CompilationUnitTree unit : units) new TreeScanner<Void, String>() {
                final Map<String, String> fields = new HashMap<>();
                @Override public Void visitClass(ClassTree tree, String outer) {
                    Map<String, String> enclosing = new HashMap<>(fields);
                    String name = tree.getSimpleName().toString();
                    if (name.isEmpty()) name = "anonymous" + positions.getStartPosition(unit, tree);
                    String owner = outer == null ? name : outer + "." + name;
                    classes.put(owner, owner); classes.putIfAbsent(name, owner);
                    for (Tree member : tree.getMembers()) if (member instanceof VariableTree variable) {
                        fields.put(variable.getName().toString(), type(variable.getType()));
                        properties.put(owner + "." + variable.getName(), type(variable.getType()));
                    }
                    super.visitClass(tree, owner);
                    fields.clear(); fields.putAll(enclosing);
                    return null;
                }
                @Override public Void visitMethod(MethodTree tree, String owner) {
                    if (owner == null || tree.getBody() == null) return null;
                    String key = owner + "." + tree.getName();
                    String id = key + "/" + tree.getParameters().size() + "@" + positions.getStartPosition(unit, tree);
                    Binding inherited = null;
                    for (var field : fields.entrySet()) inherited = new Binding(field.getKey(), field.getValue(), null, inherited);
                    for (VariableTree parameter : tree.getParameters())
                        inherited = new Binding(parameter.getName().toString(), type(parameter.getType()), null, inherited);
                    Binding initial = inherited;
                    Map<Tree, Binding> bindings = new IdentityHashMap<>();
                    new TreeScanner<Void, Void>() {
                        Binding scope = initial;
                        @Override public Void scan(Tree node, Void unused) {
                            if (node != null) bindings.put(node, scope);
                            return super.scan(node, unused);
                        }
                        @Override public Void visitVariable(VariableTree variable, Void unused) {
                            scope = new Binding(variable.getName().toString(), type(variable.getType()), variable.getInitializer(), scope);
                            return super.visitVariable(variable, unused);
                        }
                        @Override public Void visitBlock(BlockTree block, Void unused) {
                            Binding enclosing = scope; super.visitBlock(block, unused); scope = enclosing; return null;
                        }
                        @Override public Void visitForLoop(ForLoopTree loop, Void unused) {
                            Binding enclosing = scope; super.visitForLoop(loop, unused); scope = enclosing; return null;
                        }
                        @Override public Void visitEnhancedForLoop(EnhancedForLoopTree loop, Void unused) {
                            Binding enclosing = scope;
                            scan(loop.getExpression(), unused); scan(loop.getVariable(), unused); scan(loop.getStatement(), unused);
                            scope = enclosing; return null;
                        }
                        @Override public Void visitCatch(CatchTree caught, Void unused) {
                            Binding enclosing = scope; super.visitCatch(caught, unused); scope = enclosing; return null;
                        }
                        @Override public Void visitLambdaExpression(LambdaExpressionTree lambda, Void unused) {
                            Binding enclosing = scope; super.visitLambdaExpression(lambda, unused); scope = enclosing; return null;
                        }
                        @Override public Void visitTry(TryTree attempt, Void unused) {
                            Binding enclosing = scope;
                            scan(attempt.getResources(), unused); scan(attempt.getBlock(), unused);
                            scope = enclosing; scan(attempt.getCatches(), unused); scan(attempt.getFinallyBlock(), unused);
                            scope = enclosing; return null;
                        }
                        @Override public Void visitSwitch(SwitchTree selection, Void unused) {
                            Binding enclosing = scope; super.visitSwitch(selection, unused); scope = enclosing; return null;
                        }
                        @Override public Void visitSwitchExpression(SwitchExpressionTree selection, Void unused) {
                            Binding enclosing = scope; super.visitSwitchExpression(selection, unused); scope = enclosing; return null;
                        }
                        @Override public Void visitClass(ClassTree nested, Void unused) { return null; }
                    }.scan(tree.getBody(), null);
                    boolean optional = tree.getModifiers().getAnnotations().stream().anyMatch(a -> a.getAnnotationType().toString().equals("OptionalReads.Entry")
                            || owner.equals("OptionalReads") && a.getAnnotationType().toString().equals("Entry"));
                    Method method = new Method(id, key, owner, tree, unit, bindings, optional);
                    methods.put(id, method); named.computeIfAbsent(key, ignored -> new ArrayList<>()).add(method);
                    return super.visitMethod(tree, owner);
                }
            }.scan(unit, null);
        }

        List<String> inspectOptional() {
            errors.clear(); optionalVisited.clear();
            for (Method root : methods.values()) if (root.optional) follow(root, false, root, new HashSet<>(), optionalVisited);
            return List.copyOf(errors);
        }
        List<String> inspect() {
            if (methods.isEmpty() || methods.values().stream().noneMatch(method -> method.optional))
                throw new IllegalArgumentException("No optional entry methods were scanned.");
            inspectOptional();
            Set<String> effects = unguardedReadEffects();
            // Inventory each raw read, including ones newly added outside a labelled optional helper.
            for (Method method : methods.values()) {
              if (method.owner.equals("Game") && !GAME_INPUTS.contains(method.key)) continue;
              new Calls(method, false, method, new HashSet<>(), null) {
                @Override void raw(Tree edge, String description, boolean guarded) {
                    if (!guarded && !optionalVisited.contains(method.id) && !READERS.contains(method.key) && !REQUIRED.contains(method.key))
                        problem(method, method, edge, "unclassified raw read " + description);
                }
                @Override void call(Method callee, boolean guarded, Tree edge) {
                    if (READERS.contains(callee.key)) { if (!requiredInputEdge(method, callee)) raw(edge, callee.key, guarded); }
                    else if (!guarded && optionalVisited.contains(callee.id) && effects.contains(callee.id)
                            && !optionalVisited.contains(method.id) && !REQUIRED.contains(method.key) && !READERS.contains(method.key))
                        problem(method, method, edge, "needs optional boundary before " + callee.key);
                }
            }.scan(method.tree.getBody(), false);
            }
            return List.copyOf(errors);
        }

        /** Finite monotone summaries: reads performed before a method establishes its own boundary. */
        Set<String> unguardedReadEffects() {
            Set<String> effects = new HashSet<>();
            for (int pass = 0; pass <= optionalVisited.size(); pass++) {
                int before = effects.size();
                for (Method method : methods.values()) {
                  if (!optionalVisited.contains(method.id)) continue;
                  new Calls(method, false, method, new HashSet<>(), null) {
                    @Override void raw(Tree edge, String description, boolean guarded) {
                        if (!guarded) effects.add(method.id);
                    }
                    @Override void call(Method callee, boolean guarded, Tree edge) {
                        if (READERS.contains(callee.key) || effects.contains(callee.id)) raw(edge, callee.key, guarded);
                    }
                }.scan(method.tree.getBody(), false);
                }
                if (before == effects.size()) return Set.copyOf(effects);
            }
            throw new IllegalStateException("The finite optional read effect summary did not converge.");
        }
        void follow(Method method, boolean guarded, Method root, Set<String> visiting, Set<String> visited) {
            if (!visiting.add(method.id + guarded)) return;
            visited.add(method.id);
            new Calls(method, guarded, root, visiting, visited).scan(method.tree.getBody(), guarded);
        }
        void problem(Method root, Method at, Tree tree, String description) {
            if (errors.size() >= 30) return;
            long position = positions.getStartPosition(at.unit, tree);
            String message = root.key + " -> " + at.key + ":" + at.unit.getLineMap().getLineNumber(position) + " " + description;
            if (!errors.contains(message)) errors.add(message);
        }
        Binding binding(Method method, Tree site, String name) {
            Binding scope = method.bindings.get(site);
            return scope == null ? null : scope.find(name);
        }
        String owner(String expression, Method method, Tree site) {
            if (expression.equals("this") || expression.equals("super")) return method.owner;
            Binding local = binding(method, site, expression);
            if (local != null) {
                String declared = local.type;
                if (!declared.isEmpty() && !declared.equals("var"))
                    return classes.getOrDefault(declared, classes.getOrDefault(declared.substring(declared.lastIndexOf('.') + 1), ""));
                if (local.initializer != null && !(local.initializer instanceof LambdaExpressionTree))
                    return receiver(local.initializer, method);
                // An unresolved local may hide an internal reader: never classify it as external.
                return "?";
            }
            if (classes.containsKey(expression)) return classes.get(expression);
            for (String name : classes.keySet()) if (name.endsWith("." + expression)) return classes.get(name);
            return "";
        }
        String receiver(ExpressionTree expression, Method method) {
            if (expression instanceof ParenthesizedTree parentheses) return receiver(parentheses.getExpression(), method);
            if (expression instanceof TypeCastTree cast) return owner(type(cast.getType()), method, expression);
            if (expression instanceof NewClassTree constructor) return owner(type(constructor.getIdentifier()), method, expression);
            if (expression instanceof MemberSelectTree select) {
                if (classes.containsKey(expression.toString())) return classes.get(expression.toString());
                String receiver = receiver(select.getExpression(), method);
                String property = properties.get(receiver + "." + select.getIdentifier());
                if (property != null) return owner(property, method, expression);
                if (!receiver.isEmpty()) return "?";
            }
            if (expression instanceof MethodInvocationTree invocation) {
                List<Method> targets = targets(invocation, method);
                if (targets.size() == 1) return owner(type(targets.get(0).tree.getReturnType()), method, expression);
                if (targets.size() > 1) return "?";
                if (invocation.getMethodSelect() instanceof MemberSelectTree select) {
                    String receiver = receiver(select.getExpression(), method);
                    String property = properties.get(receiver + "." + select.getIdentifier());
                    if (property != null) return owner(property, method, expression);
                    if (!receiver.isEmpty()) return "?";
                }
            }
            return owner(expression.toString(), method, expression);
        }
        List<Method> targets(MethodInvocationTree invocation, Method method) {
            String name, owner;
            if (invocation.getMethodSelect() instanceof IdentifierTree identifier) {
                name = identifier.getName().toString(); owner = method.owner;
                while (!named.containsKey(owner + "." + name) && owner.contains(".")) owner = owner.substring(0, owner.lastIndexOf('.'));
            } else if (invocation.getMethodSelect() instanceof MemberSelectTree select) {
                name = select.getIdentifier().toString(); owner = receiver(select.getExpression(), method);
            } else return List.of();
            return named.getOrDefault(owner + "." + name, List.of()).stream()
                    .filter(candidate -> candidate.tree.getParameters().size() == invocation.getArguments().size()).toList();
        }
        class Calls extends TreeScanner<Void, Boolean> {
            final Method method, root;
            final Set<String> visiting, visited;
            Calls(Method method, boolean guarded, Method root, Set<String> visiting, Set<String> visited) {
                this.method = method; this.root = root; this.visiting = visiting; this.visited = visited;
            }
            void raw(Tree edge, String description, boolean guarded) {
                if (!guarded) problem(root, method, edge, "unguarded read " + description);
            }
            void call(Method callee, boolean guarded, Tree edge) {
                if (READERS.contains(callee.key)) { raw(edge, callee.key, guarded); return; }
                follow(callee, guarded, root, visiting, visited);
            }
            @Override public Void visitClass(ClassTree tree, Boolean guarded) { return null; }
            @Override public Void visitVariable(VariableTree tree, Boolean guarded) {
                // A deferred lambda is visited when passed/invoked, with the caller's boundary state.
                return tree.getInitializer() instanceof LambdaExpressionTree ? null : super.visitVariable(tree, guarded);
            }
            void argument(ExpressionTree expression, boolean guarded) {
                Binding local = expression instanceof IdentifierTree identifier ? binding(method, expression, identifier.getName().toString()) : null;
                if (local != null && local.initializer instanceof LambdaExpressionTree lambda)
                    scan(lambda.getBody(), guarded);
                else scan(expression, guarded);
            }
            @Override public Void visitMethodInvocation(MethodInvocationTree tree, Boolean guarded) {
                String selected = tree.getMethodSelect().toString();
                if (selected.equals("OptionalReads.read") || selected.equals("OptionalReads.backup")
                        || method.owner.equals("OptionalReads") && (selected.equals("read") || selected.equals("backup"))) {
                    for (int index = 0; index < tree.getArguments().size(); index++)
                        argument(tree.getArguments().get(index), index == tree.getArguments().size() - 1 || guarded);
                    return null;
                }
                if (tree.getMethodSelect() instanceof MemberSelectTree select) {
                    String qualifier = select.getExpression().toString(), name = select.getIdentifier().toString();
                    if ((qualifier.equals("Files") || qualifier.equals("java.nio.file.Files")) && FILE_READS.contains(name)) raw(tree, selected, guarded);
                    if (qualifier.equals("FileChannel") && name.equals("open") && tree.getArguments().stream().noneMatch(a -> a.toString().contains("WRITE")))
                        raw(tree, selected, guarded);
                    Binding local = binding(method, tree, qualifier);
                    String declared = local == null ? null : local.type;
                    if (declared != null && (declared.equals("OptionalReads.Read") || declared.equals("Read")) && name.equals("read"))
                        raw(tree, "OptionalReads.Read.read", guarded);
                }
                List<Method> targets = targets(tree, method);
                for (Method target : targets) call(target, guarded, tree);
                if (tree.getMethodSelect() instanceof MemberSelectTree select && receiver(select.getExpression(), method).equals("?"))
                    raw(tree, "unresolved receiver " + selected, guarded);
                if (visited != null && targets.isEmpty() && tree.getMethodSelect() instanceof MemberSelectTree select
                        && !receiver(select.getExpression(), method).isEmpty()
                        && !(guarded && receiver(select.getExpression(), method).equals("?"))
                        && !properties.containsKey(receiver(select.getExpression(), method) + "." + select.getIdentifier())
                        && !select.getIdentifier().toString().equals("valueOf"))
                    problem(root, method, tree, "unresolved internal edge " + selected);
                // Lambdas outside the exact wrapper remain unguarded, even inside a local try/catch.
                for (ExpressionTree argument : tree.getArguments()) argument(argument, guarded);
                if (tree.getMethodSelect() instanceof MemberSelectTree select) scan(select.getExpression(), guarded);
                return null;
            }
            @Override public Void visitNewClass(NewClassTree tree, Boolean guarded) {
                if (INPUT_CONSTRUCTORS.contains(type(tree.getIdentifier()))) raw(tree, tree.getIdentifier().toString(), guarded);
                String owner = owner(type(tree.getIdentifier()), method, tree);
                for (Method constructor : named.getOrDefault(owner + ".<init>", List.of()))
                    if (constructor.tree.getParameters().size() == tree.getArguments().size()) call(constructor, guarded, tree);
                for (ExpressionTree argument : tree.getArguments()) argument(argument, guarded);
                return null;
            }
            @Override public Void visitMemberReference(MemberReferenceTree tree, Boolean guarded) {
                String owner = receiver(tree.getQualifierExpression(), method);
                List<Method> targets = named.getOrDefault(owner + "." + tree.getName(), List.of());
                if (owner.equals("?")) raw(tree, "unresolved receiver " + tree, guarded);
                if (visited != null && targets.isEmpty() && !owner.isEmpty() && !(guarded && owner.equals("?"))
                        && !properties.containsKey(owner + "." + tree.getName()))
                    problem(root, method, tree, "unresolved internal reference " + tree);
                for (Method target : targets) call(target, guarded, tree);
                return null;
            }
        }
    }
}
