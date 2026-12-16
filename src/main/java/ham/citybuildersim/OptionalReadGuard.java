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
import com.sun.source.tree.LiteralTree;
import com.sun.source.tree.MemberReferenceTree;
import com.sun.source.tree.MemberSelectTree;
import com.sun.source.tree.MethodInvocationTree;
import com.sun.source.tree.MethodTree;
import com.sun.source.tree.NewClassTree;
import com.sun.source.tree.NewArrayTree;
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
final class OptionalReadGuard {
    private OptionalReadGuard() { }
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
            "GameFiles.yearBookFile", "GameFiles.decadeBookFile", "GameFiles.yearBookCsv", "GameFiles.yearBookWithinCsv",
            "GameFiles.decadeBookCsv", "GameFiles.decadeBookWithinCsv", "GameFiles.ConversionOriginal.<init>",
            "GameFiles.requiredCityTarget", "GameFiles.rawSourceFormat", "GameFiles.permitsFutureTrim",
            "GameFiles.preserveConversionOriginal", "GameFiles.preserveTrimSources", "GameFiles.preserveTrimAuthority",
            "PendingHistories.referenced", "PendingHistories.preserveDiscarded", "PendingHistories.discard",
            "SavePaths.nearestExisting",
            "SavedTimeline.Session.requiredAuthority", "GameFiles.<init>", "SavedGenerations.<init>",
            "PendingHistories.<init>", "PendingHistories.directory", "PendingHistories.path",
            "SavedGenerations.withLock", "SaveWriter.Job.target", "SaveWriter.Job.requiredOutputs", "SaveWriter.requiredTarget",
            "Recording.monthFile", "Recording.requiredMonthTarget", "Recording.requiredHistoryTarget",
            "SavedGenerations.canonical", "SavedGenerations.savesDirectory", "SavedGenerations.Publication.requiredInputs", "SavedTimeline.Origin.load",
            "SavedHistory.read", "SavedHistory.verifiedRead", "SavedHistory.Reference.capture",
            "SavedHistory.Reference.verify", "SavedHistory.Reference.resolve", "SavedHistory.Reference.load",
            "SavedHistory.Reference.pin", "SavedHistory.Reference.converted", "SavedHistory.Pins.<init>",
            "SavedHistory.Pins.keep", "SavedHistory.Pins.verified", "SavedHistory.Coverage.covers", "SavedHistory.Coverage.coversRead",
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
            "GameFiles.acceptLoadProtection", "GameFiles.clearUnreadableHistory", "GameFiles.protectUnreadableHistory", "GameFiles.preflightHistory",
            "GameFiles.protectPendingHistory", "GameFiles.preserveBackupHistory",
            "GameFiles.installNativeHistory", "GameFiles.preserveNeededOrigin",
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
            "GameFiles.captureCurrentHistory", "SavedHistory.Pins.Cleanup.run", "SavedTimeline.Session.requiredAuthority", "SavedTimeline.Origin.write");
    private static final Set<String> FILE_READS = Set.of("newInputStream", "newBufferedReader", "newByteChannel",
            "readString", "readAllBytes", "readAllLines", "lines", "list", "walk", "find", "newDirectoryStream",
            "exists", "notExists", "isRegularFile", "isDirectory", "isReadable", "isWritable", "size",
            "getLastModifiedTime", "getAttribute", "readAttributes", "readSymbolicLink", "isSameFile", "copy");
    private static final Set<String> INPUT_CONSTRUCTORS = Set.of("FileInputStream", "FileReader", "RandomAccessFile");
    // Mixed publishers admit only these named current-output primitives; their other edges remain inventoried.
    private static boolean requiredInputEdge(Method caller, Method callee, Tree edge) {
        return caller.key.equals("SavedGenerations.Publication.prepare") && callee.key.equals("SavedGenerations.Publication.requiredInputs")
                || caller.key.equals("SavedGenerations.Publication.prepare") && callee.key.equals("PendingHistories.<init>")
                || caller.key.equals("SavedTimeline.Session.authority") && callee.key.equals("SavedTimeline.Session.requiredAuthority")
                || caller.key.equals("SaveWriter.submit") && callee.key.equals("SaveWriter.requiredTarget")
                || Set.of("GameFiles.acceptNativeLoadProtection", "GameFiles.withNativeBackups").contains(caller.key)
                        && callee.key.equals("GameFiles.requiredCityTarget")
                || caller.key.equals("SaveWriter.Job.write") && Set.of("SaveWriter.Job.requiredOutputs", "PendingHistories.<init>",
                        "SavedGenerations.<init>", "SavedGenerations.withLock").contains(callee.key)
                || caller.key.equals("SaveWriter.Job.write") && callee.key.equals("GameFiles.withWriteLock") && argument(edge, 0, "resolvedTarget")
                || caller.key.equals("SaveConversions.Prepared.acceptInputs") && callee.key.equals("GameFiles.ConversionOriginal.<init>")
                || caller.key.equals("GameFiles.writeCity") && (Set.of("GameFiles.saveFile", "GameFiles.historyFile").contains(callee.key) && argument(edge, 0, "slot")
                        || Set.of("SavePaths.canonical", "GameFiles.withWriteLock").contains(callee.key) && argument(edge, 0, "file"))
                || caller.writerTask && caller.owner.startsWith("Recording.") && caller.tree.getName().contentEquals("target")
                        && Set.of("Recording.requiredMonthTarget", "Recording.requiredHistoryTarget").contains(callee.key)
                || caller.writerTask && caller.owner.startsWith("Recording.") && caller.tree.getName().contentEquals("write")
                        && Set.of("SavedGenerations.<init>", "SavedGenerations.withLock").contains(callee.key);
    }
    private static boolean argument(Tree edge, int index, String identifier) {
        List<? extends ExpressionTree> arguments = edge instanceof MethodInvocationTree invocation ? invocation.getArguments()
                : edge instanceof NewClassTree constructor ? constructor.getArguments() : List.of();
        return index < arguments.size() && arguments.get(index) instanceof IdentifierTree name && name.getName().contentEquals(identifier);
    }
    /** The recording writer checks its required current metadata output, not an optional archive. */
    private static boolean requiredRawSite(Method method, Tree edge) {
        if (!method.writerTask || !method.owner.startsWith("Recording.") || !method.tree.getName().contentEquals("writeMonth")
                || !(edge instanceof MethodInvocationTree invocation) || !invocation.getMethodSelect().toString().equals("Files.isRegularFile")
                || invocation.getArguments().size() != 1 || !(invocation.getArguments().get(0) instanceof IdentifierTree name)) return false;
        Binding scope = method.bindings.get(edge);
        Binding metadata = scope == null ? null : scope.find(name.getName().toString());
        return metadata != null && metadata.initializer instanceof MethodInvocationTree resolved
                && resolved.getMethodSelect().toString().equals("folder.resolve") && resolved.getArguments().size() == 1
                && resolved.getArguments().get(0) instanceof IdentifierTree member && member.getName().contentEquals("META_FILE");
    }
    private static boolean reader(Method method) {
        return READERS.contains(method.key) && (!method.key.equals("SavedHistory.read")
                || !method.tree.getParameters().isEmpty() && simple(declared(method.tree.getParameters().get(0).getType())).equals("Path"));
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
        String realPath = start + "return java.nio.file.Path.of(\"x\").toRealPath();" + end;
        if (parse(Map.of("Probe", realPath)).inspectOptional().isEmpty()
                || !parse(Map.of("Probe", realPath.replace("return java.nio.file.Path.of(\"x\").toRealPath();",
                        "return OptionalReads.read(\"path\", null, () -> java.nio.file.Path.of(\"x\").toRealPath());"))).inspectOptional().isEmpty())
            throw new IOException("Optional guard lost a direct physical Path resolver read.");
        String delegated = "package ham.citybuildersim; class Probe { static class Member { Member() throws Exception { this(java.nio.file.Path.of(\"x\")); }"
                + " Member(java.nio.file.Path path) throws Exception { java.nio.file.Files.readString(path); } }"
                + " @OptionalReads.Entry Object probe() throws Exception { return new Member(); } }";
        if (parse(Map.of("Probe", delegated)).inspectOptional().isEmpty()
                || !parse(Map.of("Probe", delegated.replace("return new Member();", "return OptionalReads.read(\"constructor\", null, () -> new Member());"))).inspectOptional().isEmpty())
            throw new IOException("Optional guard lost a delegated constructor's physical read.");
        String localCallback = "java.util.function.Supplier<Object> input = () -> helper(); ";
        if (parse(Map.of("Probe", start + localCallback + "return input.get();" + end)).inspectOptional().isEmpty()
                || !parse(Map.of("Probe", start + localCallback + "return OptionalReads.read(\"callback\", null, () -> input.get());" + end)).inspectOptional().isEmpty())
            throw new IOException("Optional guard lost the body of a locally stored JDK callback.");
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
        String abstractCall = "package ham.citybuildersim; class Probe { interface Action { Object run(); }"
                + " @OptionalReads.Entry Object probe(Action action) { return action.run(); } }";
        if (parse(Map.of("Probe", abstractCall)).inspectOptional().isEmpty()
                || !parse(Map.of("Probe", abstractCall.replace("return action.run();", "return OptionalReads.read(\"callback\", null, () -> action.run());"))).inspectOptional().isEmpty())
            throw new IOException("Optional guard did not contain the conservative abstract callback effect.");
        String generated = "package ham.citybuildersim; class Probe { record Member(String value) { }"
                + " @OptionalReads.Entry Object probe(Member first, Member second) { return first.equals(second); } }";
        if (!parse(Map.of("Probe", generated)).inspectOptional().isEmpty())
            throw new IOException("Optional guard treated a generated record equality as a physical read.");
        String overridden = generated.replace("record Member(String value) { }", "record Member(String value) { public boolean equals(Object other) {"
                + " return java.nio.file.Files.isRegularFile(java.nio.file.Path.of(\"x\")); } }");
        if (parse(Map.of("Probe", overridden)).inspectOptional().isEmpty()
                || !parse(Map.of("Probe", overridden.replace("return first.equals(second);", "return OptionalReads.read(\"override\", null, () -> first.equals(second));"))).inspectOptional().isEmpty())
            throw new IOException("Optional guard exempted an explicit record override or rejected its boundary.");
        String sortedMembers = "package ham.citybuildersim; class Probe { record Holder(long key) { } record Member(Holder d) { }"
                + " @OptionalReads.Entry Object probe(java.util.List<Member> members) {"
                + " members.sort((p, q) -> Long.compare(p.d().key, q.d().key));"
                + " members.sort(java.util.Comparator.comparingLong(p -> p.d().key)); return null; } }";
        if (!parse(Map.of("Probe", sortedMembers)).inspectOptional().isEmpty())
            throw new IOException("Optional guard lost a known collection element through a comparator's local field receiver.");
        String readingComparator = sortedMembers.replace("record Member(Holder d) { }", "record Member(Holder d) { public Holder d() {"
                + " java.nio.file.Files.isRegularFile(java.nio.file.Path.of(\"x\")); return d; } }");
        String wrappedComparator = readingComparator.replace(" members.sort((p, q)", " return OptionalReads.read(\"sort\", null, () -> { members.sort((p, q)")
                .replace("return null; } }", "return null; }); } }");
        if (parse(Map.of("Probe", readingComparator)).inspectOptional().isEmpty()
                || !parse(Map.of("Probe", wrappedComparator)).inspectOptional().isEmpty())
            throw new IOException("Optional guard exempted a comparator receiver's explicit physical-read accessor or rejected its boundary.");
        String commonReturn = "package ham.citybuildersim; class Probe { record Member(int score) { }"
                + " Member choose(int a, int b) { return null; } Member choose(String a, Member b) { return null; }"
                + " @OptionalReads.Entry Object probe() { return choose(null, null).score(); } }";
        if (!parse(Map.of("Probe", commonReturn)).inspectOptional().isEmpty())
            throw new IOException("Optional guard lost the agreed result type of all candidate overloads.");
        String readingReturn = commonReturn.replace("record Member(int score) { }", "record Member(int score) { public int score() {"
                + " return java.nio.file.Files.isRegularFile(java.nio.file.Path.of(\"x\")) ? 1 : 0; } }");
        if (parse(Map.of("Probe", readingReturn)).inspectOptional().isEmpty()
                || !parse(Map.of("Probe", readingReturn.replace("return choose(null, null).score();",
                        "return OptionalReads.read(\"overloads\", null, () -> choose(null, null).score());"))).inspectOptional().isEmpty())
            throw new IOException("Optional guard lost a physical effect behind overloaded methods with one result type.");
        String readingOverload = commonReturn.replace("Member choose(int a, int b) { return null; }", "Member choose(int a, int b) {"
                + " java.nio.file.Files.isRegularFile(java.nio.file.Path.of(\"x\")); return null; }");
        if (parse(Map.of("Probe", readingOverload)).inspectOptional().isEmpty()
                || !parse(Map.of("Probe", readingOverload.replace("return choose(null, null).score();",
                        "return OptionalReads.read(\"overload body\", null, () -> choose(null, null).score());"))).inspectOptional().isEmpty())
            throw new IOException("Optional guard skipped a candidate overload body's physical effect while refining its return receiver.");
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
        Method writer = model.methods.values().stream().filter(method -> method.key.equals("SaveWriter.Job.write"))
                .findFirst().orElseThrow(() -> new IOException("Missing actual mixed-writer mutation control."));
        String writerSource = actual.get("SaveWriter");
        int writerBody = (int) model.positions.getStartPosition(writer.unit, writer.tree.getBody()) + 1;
        mutated = new LinkedHashMap<>(actual);
        mutated.put("SaveWriter", writerSource.substring(0, writerBody)
                + " java.nio.file.Files.readAllBytes(files.historyFile(slot)); " + writerSource.substring(writerBody));
        if (parse(mutated).inspect().stream().noneMatch(message -> message.contains("SaveWriter.Job.write") && message.contains("unclassified")))
            throw new IOException("Optional guard accepted a new optional read beside the mixed writer's required-output primitives.");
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
                "pins.verified(path, hash)", "((Reference) reference).load()", "new PendingHistories(path, path)",
                "new SavedGenerations(path)", "new GameFiles(path, path)", "SavePaths.canonical(path)");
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
        mixedInputControl(actual, model, "SaveConversions", "SaveConversions.Prepared.acceptInputs", 2,
                "java.nio.file.Files.readAllBytes(files.historyFile(slot));");
        mixedInputControl(actual, model, "GameFiles", "GameFiles.writeCity", 5,
                "java.nio.file.Files.readAllBytes(historyFile(slot));");
        Method recordingWriter = model.methods.values().stream().filter(method -> method.writerTask
                && method.owner.startsWith("Recording.") && method.tree.getName().contentEquals("writeMonth")).findFirst()
                .orElseThrow(() -> new IOException("Missing actual recording writer metadata control."));
        mixedInputControl(actual, model, "Recording", recordingWriter.key, 1,
                "java.nio.file.Files.readAllBytes(folder.resolve(HISTORY_FILE));");
        mixedInputControl(actual, model, "Game", "Game.loadHistory", 1,
                "java.nio.file.Files.readAllBytes(gameFiles.historyFile(slot));");
        strictIncomingControl(actual, "GameFiles", "r19ConservationInputControl", "java.nio.file.Path path, String hash",
                "preserveConversionOriginal(path, 0, hash);");
        strictIncomingControl(actual, "GameFiles", "r19TrimConservationInputControl", "TrimAuthority trim",
                "preserveTrimAuthority(trim);");
        strictIncomingControl(actual, "PendingHistories", "r19PendingPathInputControl", "Ledger state, java.nio.file.Path path",
                "referenced(state, path);");
        strictIncomingControl(actual, "SavePaths", "r19PhysicalAncestorInputControl", "java.nio.file.Path path",
                "nearestExisting(path);");
    }

    /** Actual mixed methods must reject new optional I/O even beside their admitted required edges. */
    private static void mixedInputControl(Map<String, String> actual, Model model, String sourceName, String key, int parameters,
                                          String statement) throws IOException {
        Method method = model.methods.values().stream().filter(candidate -> candidate.key.equals(key)
                && candidate.tree.getParameters().size() == parameters).findFirst()
                .orElseThrow(() -> new IOException("Missing actual mixed input control: " + key));
        String source = actual.get(sourceName);
        int body = (int) model.positions.getStartPosition(method.unit, method.tree.getBody()) + 1;
        Map<String, String> changed = new LinkedHashMap<>(actual);
        changed.put(sourceName, source.substring(0, body) + " OptionalReads.read(\"control\", null, () -> { " + statement
                + " return null; }); " + source.substring(body));
        if (!parse(changed).inspect().isEmpty()) throw new IOException("Optional guard rejected a wrapped raw-input control in " + key);
        changed.put(sourceName, source.substring(0, body) + " try { " + statement
                + " } catch (java.io.IOException | RuntimeException ignored) { } " + source.substring(body));
        if (parse(changed).inspect().stream().noneMatch(message -> message.contains(key) && message.contains("unclassified raw read")))
            throw new IOException("Optional guard accepted an ordinary-caught new optional read in " + key);
    }

    /** Required sinks remain guarded at every new optional incoming caller. */
    private static void strictIncomingControl(Map<String, String> actual, String sourceName, String name,
                                               String parameters, String statement) throws IOException {
        String source = actual.get(sourceName);
        int close = source.lastIndexOf('}');
        if (close < 0) throw new IOException("Missing source for strict incoming control: " + sourceName);
        String declaration = " private Object " + name + "(" + parameters + ") { ";
        Map<String, String> changed = new LinkedHashMap<>(actual);
        changed.put(sourceName, source.substring(0, close) + declaration
                + "return OptionalReads.read(\"control\", null, () -> { " + statement + " return null; }).value(); } " + source.substring(close));
        if (!parse(changed).inspect().isEmpty()) throw new IOException("Optional guard rejected a wrapped incoming strict primitive: " + name);
        changed.put(sourceName, source.substring(0, close) + declaration + "try { " + statement
                + " return null; } catch (java.io.IOException | RuntimeException ignored) { return null; } } " + source.substring(close));
        if (parse(changed).inspect().stream().noneMatch(message -> message.contains(name) && message.contains("unclassified raw read")))
            throw new IOException("Optional guard accepted an ordinary-caught incoming strict primitive: " + name);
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

    private record Binding(String name, String type, ExpressionTree initializer, boolean element, Binding previous) {
        Binding find(String wanted) {
            for (Binding binding = this; binding != null; binding = binding.previous)
                if (binding.name.equals(wanted)) return binding;
            return null;
        }
    }
    private record Method(String id, String key, String owner, MethodTree tree, CompilationUnitTree unit,
                          Map<Tree, Binding> bindings, boolean optional, boolean writerTask) { }
    private static String type(Tree tree) {
        if (tree == null) return "";
        return rawType(tree.toString());
    }
    private static String rawType(String value) { return value.replaceAll("<.*>", "").replace("[]", "").replace("...", "").trim(); }
    private static String declared(Tree tree) { return tree == null ? "" : tree.toString(); }
    private static String simple(String value) { String raw = rawType(value); return raw.substring(raw.lastIndexOf('.') + 1); }
    private static String elementType(String value) {
        if (value.endsWith("[]")) return value.substring(0, value.length() - 2).trim();
        List<String> arguments = typeArguments(value);
        return arguments.size() == 1 && !arguments.get(0).startsWith("?") ? arguments.get(0) : "?";
    }
    private static List<String> typeArguments(String value) {
        int begin = value.indexOf('<'), end = value.lastIndexOf('>');
        if (begin < 0 || end < begin) return List.of();
        String element = value.substring(begin + 1, end).trim();
        List<String> arguments = new ArrayList<>();
        int depth = 0, start = 0;
        for (int index = 0; index < element.length(); index++) {
            char character = element.charAt(index);
            if (character == '<') depth++; else if (character == '>') depth--;
            else if (character == ',' && depth == 0) { arguments.add(element.substring(start, index).trim()); start = index + 1; }
        }
        arguments.add(element.substring(start).trim());
        return List.copyOf(arguments);
    }

    private static final class Model {
        final SourcePositions positions;
        final Map<String, Method> methods = new LinkedHashMap<>();
        final Map<String, List<Method>> named = new HashMap<>();
        final Map<String, String> classes = new HashMap<>();
        final Map<String, String> parents = new HashMap<>();
        final Set<String> records = new HashSet<>();
        final Set<String> writerTasks = new HashSet<>();
        final Map<String, String> properties = new HashMap<>();
        final Set<String> optionalVisited = new HashSet<>();
        final List<String> errors = new ArrayList<>();
        Model(List<CompilationUnitTree> units, SourcePositions positions) {
            this.positions = positions;
            for (CompilationUnitTree unit : units) new TreeScanner<Void, String>() {
                final Map<String, String> fields = new HashMap<>();
                String anonymousBase;
                @Override public Void visitNewClass(NewClassTree tree, String outer) {
                    String enclosing = anonymousBase;
                    anonymousBase = declared(tree.getIdentifier());
                    super.visitNewClass(tree, outer); anonymousBase = enclosing; return null;
                }
                @Override public Void visitClass(ClassTree tree, String outer) {
                    Map<String, String> enclosing = new HashMap<>(fields);
                    String name = tree.getSimpleName().toString();
                    if (name.isEmpty()) name = "anonymous" + positions.getStartPosition(unit, tree);
                    String owner = outer == null ? name : outer + "." + name;
                    if (tree.getSimpleName().toString().isEmpty() && "SaveWriter.Task".equals(anonymousBase)
                            || tree.getImplementsClause().stream().anyMatch(base -> declared(base).equals("SaveWriter.Task")
                                    || owner.startsWith("SaveWriter.") && declared(base).equals("Task"))) writerTasks.add(owner);
                    if (tree.getKind() == Tree.Kind.RECORD) records.add(owner);
                    classes.put(owner, owner); classes.putIfAbsent(name, owner);
                    if (tree.getExtendsClause() != null) parents.put(owner, declared(tree.getExtendsClause()));
                    for (Tree member : tree.getMembers()) if (member instanceof VariableTree variable) {
                        fields.put(variable.getName().toString(), declared(variable.getType()));
                        properties.put(owner + "." + variable.getName(), declared(variable.getType()));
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
                    for (var field : fields.entrySet()) inherited = new Binding(field.getKey(), field.getValue(), null, false, inherited);
                    for (VariableTree parameter : tree.getParameters())
                        inherited = new Binding(parameter.getName().toString(), declared(parameter.getType()), null, false, inherited);
                    Binding initial = inherited;
                    Map<Tree, Binding> bindings = new IdentityHashMap<>();
                    new TreeScanner<Void, Void>() {
                        Binding scope = initial;
                        ExpressionTree lambdaSource;
                        boolean comparatorParameters;
                        boolean comparatorSource(ExpressionTree expression) {
                            if (expression instanceof IdentifierTree identifier) {
                                Binding local = scope == null ? null : scope.find(identifier.getName().toString());
                                String declared = local == null ? "" : local.type;
                                if (declared.equals("var") && local.initializer instanceof NewClassTree created) declared = created.getIdentifier().toString();
                                return Set.of("List", "ArrayList", "LinkedList", "Collection", "Stream").contains(simple(declared));
                            }
                            if (expression instanceof MethodInvocationTree invocation && invocation.getMethodSelect() instanceof MemberSelectTree select
                                    && Set.of("stream", "parallelStream").contains(select.getIdentifier().toString())) return comparatorSource(select.getExpression());
                            return false;
                        }
                        @Override public Void scan(Tree node, Void unused) {
                            if (node != null) bindings.put(node, scope);
                            return super.scan(node, unused);
                        }
                        @Override public Void visitVariable(VariableTree variable, Void unused) {
                            scope = new Binding(variable.getName().toString(), declared(variable.getType()), variable.getInitializer(), false, scope);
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
                            scan(loop.getExpression(), unused);
                            VariableTree variable = loop.getVariable();
                            scope = new Binding(variable.getName().toString(), declared(variable.getType()), loop.getExpression(), true, scope);
                            scan(loop.getStatement(), unused);
                            scope = enclosing; return null;
                        }
                        @Override public Void visitCatch(CatchTree caught, Void unused) {
                            Binding enclosing = scope; super.visitCatch(caught, unused); scope = enclosing; return null;
                        }
                        @Override public Void visitLambdaExpression(LambdaExpressionTree lambda, Void unused) {
                            Binding enclosing = scope;
                            for (VariableTree parameter : lambda.getParameters())
                                scope = new Binding(parameter.getName().toString(), declared(parameter.getType()),
                                        lambda.getParameters().size() == 1 || comparatorParameters && lambda.getParameters().size() == 2 ? lambdaSource : null, true, scope);
                            scan(lambda.getBody(), unused); scope = enclosing; return null;
                        }
                        @Override public Void visitMethodInvocation(MethodInvocationTree invocation, Void unused) {
                            scan(invocation.getMethodSelect(), unused);
                            for (ExpressionTree argument : invocation.getArguments()) {
                                ExpressionTree previous = lambdaSource;
                                boolean previousComparator = comparatorParameters;
                                if (invocation.getMethodSelect() instanceof MemberSelectTree select) {
                                    String receiver = select.getExpression().toString(), name = select.getIdentifier().toString();
                                    boolean factory = Set.of("Comparator", "java.util.Comparator").contains(receiver)
                                            && Set.of("comparing", "comparingInt", "comparingLong", "comparingDouble", "thenComparing",
                                                    "thenComparingInt", "thenComparingLong", "thenComparingDouble").contains(name);
                                    if (!factory) lambdaSource = select.getExpression();
                                    else if (!previousComparator) lambdaSource = null;
                                    comparatorParameters = Set.of("sort", "sorted").contains(name) && comparatorSource(select.getExpression()) || factory && previousComparator;
                                } else { lambdaSource = null; comparatorParameters = false; }
                                scan(argument, unused); lambdaSource = previous; comparatorParameters = previousComparator;
                            }
                            return null;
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
                    Method method = new Method(id, key, owner, tree, unit, bindings, optional, writerTasks.contains(owner));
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
                    if (!guarded && !requiredRawSite(method, edge) && !optionalVisited.contains(method.id) && !reader(method) && !REQUIRED.contains(method.key))
                        problem(method, method, edge, "unclassified raw read " + description);
                }
                @Override void call(Method callee, boolean guarded, Tree edge) {
                    if (requiredInputEdge(method, callee, edge)) return;
                    if (reader(callee)) raw(edge, callee.key, guarded);
                    else if (!guarded && optionalVisited.contains(callee.id) && effects.contains(callee.id)
                            && !optionalVisited.contains(method.id) && !REQUIRED.contains(method.key) && !reader(method))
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
                        if (reader(callee) || effects.contains(callee.id)) raw(edge, callee.key, guarded);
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
            return internal(local == null ? expression : bindingType(local, method), method);
        }
        String internal(String declared, Method method) {
            String name = rawType(declared);
            if (name.equals("?")) return name;
            if (name.contains(".") && classes.containsKey(name)) return classes.get(name);
            for (String enclosing = method.owner; !enclosing.isEmpty();) {
                if (classes.containsKey(enclosing + "." + name)) return classes.get(enclosing + "." + name);
                int dot = enclosing.lastIndexOf('.'); enclosing = dot < 0 ? "" : enclosing.substring(0, dot);
            }
            Set<String> matches = new HashSet<>();
            for (String candidate : classes.values()) if (candidate.equals(name) || candidate.endsWith("." + name)) matches.add(candidate);
            return matches.size() == 1 ? matches.iterator().next() : matches.isEmpty() ? name.matches("[A-Z]") ? "?" : "" : "?";
        }
        String bindingType(Binding local, Method method) {
            if (!local.type.isEmpty() && !local.type.equals("var")) return local.type;
            if (local.initializer == null || local.initializer instanceof LambdaExpressionTree) return "?";
            String inferred = expressionType(local.initializer, method);
            return local.element ? elementType(inferred) : inferred;
        }
        String expressionType(ExpressionTree expression, Method method) {
            if (expression instanceof ParenthesizedTree parentheses) return expressionType(parentheses.getExpression(), method);
            if (expression instanceof TypeCastTree cast) return declared(cast.getType());
            if (expression instanceof NewClassTree constructor) return declared(constructor.getIdentifier());
            if (expression instanceof NewArrayTree array) return declared(array.getType()) + "[]";
            if (expression instanceof IdentifierTree identifier) {
                if (identifier.getName().contentEquals("this") || identifier.getName().contentEquals("super")) return method.owner;
                Binding local = binding(method, expression, identifier.getName().toString());
                return local == null ? identifier.getName().toString() : bindingType(local, method);
            }
            if (expression instanceof LiteralTree literal) {
                Object value = literal.getValue();
                return value instanceof String ? "String" : value instanceof Boolean ? "boolean" : value instanceof Integer ? "int" : "";
            }
            if (expression instanceof MemberSelectTree select) {
                if (classes.containsKey(expression.toString())) return classes.get(expression.toString());
                String receiver = receiver(select.getExpression(), method);
                String property = properties.get(receiver + "." + select.getIdentifier());
                if (property != null) return property;
                if (!receiver.isEmpty()) return "?";
            }
            if (expression instanceof MethodInvocationTree invocation) {
                List<Method> targets = targets(invocation, method);
                if (targets.size() == 1) {
                    Method target = targets.get(0);
                    String returned = declared(target.tree.getReturnType());
                    String owned = internal(returned, target);
                    return owned.isEmpty() ? returned : owned;
                }
                if (targets.size() > 1) {
                    Set<String> returns = new HashSet<>();
                    for (Method target : targets) {
                        String returned = declared(target.tree.getReturnType()), owned = internal(returned, target);
                        returns.add(owned.isEmpty() ? returned : owned);
                    }
                    // All overload bodies are still followed by Calls; this refines only their common result receiver.
                    return returns.size() == 1 ? returns.iterator().next() : "?";
                }
                if (invocation.getMethodSelect() instanceof MemberSelectTree select) {
                    String receiver = receiver(select.getExpression(), method);
                    String property = properties.get(receiver + "." + select.getIdentifier());
                    if (property != null) {
                        String owned = internal(property, method);
                        return owned.isEmpty() ? property : owned;
                    }
                    // Only these JDK container operations preserve a known element type.
                    String source = expressionType(select.getExpression(), method), container = simple(source), name = select.getIdentifier().toString();
                    List<String> parameters = typeArguments(source);
                    if (Set.of("Map", "HashMap", "LinkedHashMap", "ConcurrentHashMap", "ConcurrentMap", "Entry").contains(container) && parameters.size() == 2) {
                        String key = parameters.get(0), value = parameters.get(1);
                        if (name.equals("entrySet")) return "java.util.Set<java.util.Map.Entry<" + key + "," + value + ">>";
                        if (name.equals("values")) return "java.util.Collection<" + value + ">";
                        if (name.equals("keySet")) return "java.util.Set<" + key + ">";
                        if (Set.of("get", "getOrDefault", "getValue").contains(name)) return value;
                        if (name.equals("getKey")) return key;
                    }
                    if (Set.of("List", "Set", "Collection", "Stream", "Iterable").contains(container) && source.contains("<")) {
                        String element = elementType(source);
                        if (name.equals("stream") || name.equals("parallelStream")) return "java.util.stream.Stream<" + element + ">";
                        if (Set.of("filter", "sorted", "distinct", "limit", "skip").contains(name)) return source;
                        if (name.equals("toList")) return "java.util.List<" + element + ">";
                        if (name.equals("get")) return element;
                        if (name.equals("iterator")) return "java.util.Iterator<" + element + ">";
                    }
                    if (container.equals("Iterator") && name.equals("next")) return elementType(source);
                    if (Set.of("AtomicReference", "Optional").contains(container) && name.equals("get")) return elementType(source);
                    if (!receiver.isEmpty()) return "?";
                }
            }
            return "";
        }
        String receiver(ExpressionTree expression, Method method) { return internal(expressionType(expression, method), method); }
        boolean generatedObject(String owner, String name, int arity) {
            return records.contains(owner) && (name.equals("equals") && arity == 1 || Set.of("hashCode", "toString").contains(name) && arity == 0)
                    && named.getOrDefault(owner + "." + name, List.of()).stream().noneMatch(method -> method.tree.getParameters().size() == arity);
        }
        List<Method> targets(MethodInvocationTree invocation, Method method) {
            String name, owner;
            if (invocation.getMethodSelect() instanceof IdentifierTree identifier) {
                name = identifier.getName().toString(); owner = method.owner;
                if (name.equals("this")) name = "<init>";
                else if (name.equals("super")) { name = "<init>"; owner = internal(parents.getOrDefault(owner, "Object"), method); }
                else while (!named.containsKey(owner + "." + name) && owner.contains(".")) owner = owner.substring(0, owner.lastIndexOf('.'));
            } else if (invocation.getMethodSelect() instanceof MemberSelectTree select) {
                name = select.getIdentifier().toString(); owner = receiver(select.getExpression(), method);
            } else return List.of();
            List<Method> candidates = named.getOrDefault(owner + "." + name, List.of()).stream()
                    .filter(candidate -> candidate.tree.getParameters().size() == invocation.getArguments().size()).toList();
            if (candidates.size() < 2) return candidates;
            List<Method> exact = candidates.stream().filter(candidate -> {
                for (int index = 0; index < invocation.getArguments().size(); index++) {
                    String argument = simple(expressionType(invocation.getArguments().get(index), method));
                    if (argument.isEmpty() || argument.equals("?") || !argument.equals(simple(declared(candidate.tree.getParameters().get(index).getType())))) return false;
                }
                return true;
            }).toList();
            return exact.isEmpty() ? candidates : exact;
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
                if (reader(callee)) { raw(edge, callee.key, guarded); return; }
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
                    if (name.equals("toRealPath")) raw(tree, selected, guarded);
                    if (qualifier.equals("FileChannel") && name.equals("open") && tree.getArguments().stream().noneMatch(a -> a.toString().contains("WRITE")))
                        raw(tree, selected, guarded);
                    Binding local = binding(method, tree, qualifier);
                    String declared = local == null ? null : rawType(bindingType(local, method));
                    if (declared != null && (declared.equals("OptionalReads.Read") || declared.equals("Read")) && name.equals("read"))
                        raw(tree, "OptionalReads.Read.read", guarded);
                    if (local != null && local.initializer instanceof LambdaExpressionTree lambda)
                        scan(lambda.getBody(), guarded);
                }
                List<Method> targets = targets(tree, method);
                for (Method target : targets) call(target, guarded, tree);
                if (tree.getMethodSelect() instanceof MemberSelectTree select && receiver(select.getExpression(), method).equals("?"))
                    raw(tree, "unresolved receiver " + selected, guarded);
                if (visited != null && targets.isEmpty() && tree.getMethodSelect() instanceof MemberSelectTree select
                        && !receiver(select.getExpression(), method).isEmpty()
                        && !(guarded && receiver(select.getExpression(), method).equals("?"))
                        && !properties.containsKey(receiver(select.getExpression(), method) + "." + select.getIdentifier())
                        && !generatedObject(receiver(select.getExpression(), method), select.getIdentifier().toString(), tree.getArguments().size())
                        && !select.getIdentifier().toString().equals("valueOf"))
                    raw(tree, "unresolved internal edge " + selected, guarded);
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
                        && !generatedObject(owner, tree.getName().toString(), tree.getName().contentEquals("equals") ? 1 : 0)
                        && !properties.containsKey(owner + "." + tree.getName()))
                    raw(tree, "unresolved internal reference " + tree, guarded);
                for (Method target : targets) call(target, guarded, tree);
                return null;
            }
        }
    }
}
