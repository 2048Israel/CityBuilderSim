package ham.citybuildersim;

import java.io.File;
import java.io.IOException;
import java.io.OutputStream;
import java.io.PrintStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Set;
import java.util.concurrent.TimeUnit;
import java.util.zip.DataFormatException;
import java.util.zip.Deflater;
import java.util.zip.Inflater;

/**
 * The harness for AllChecks' known reds, time limit and resource admission.
 *
 * WHY (FW7): a second failing HealthCheck assertion hid behind its known-red
 * verdict. Fixtures exercise the real runner's line tagging and the shell's
 * judge. GF1 adds a child whose descendant never ends, reproducing CD9's hang.
 *
 * Proves harness-scoped parts, exact records, count guards and agreement
 * through the common judge and both shell callers, and (R2b-J) a harness's
 * own "<Name>: N FAILED of TOTAL" tally, live and in a kept run. The time limit fails and ends a hung process tree,
 * preserving an in-time child's exit and output; a child whose heap runs out
 * on a thread that would outlive it ends at once, a NEW red naming the error
 * (KTO1). Fixture output stays out of this harness's own log so its
 * intentional failures cannot be misread.
 */
public class KnownRedsCheck {

    static int fails = 0;

    /** This harness's own assertion line, the suite's. */
    static void check(String label, boolean ok) {
        if (!ok) fails++;
        System.out.printf("%-70s %s%n", label, ok ? "OK" : "FAIL");
    }

    /** What the fixture is called in the red lines: not its class name, which has a $ in it. */
    static final String NAME = "KnownRedsFixture";

    /** The fixture's first assertion, always false: the red a record holds. */
    static final String KNOWN_LABEL = "the fixture's known assertion holds";

    /** The fixture's second assertion, false only when asked: the NEW red. */
    static final String SECOND_LABEL = "the fixture's second assertion holds";

    /** The system property that makes the fixture fail its second assertion as well. */
    static final String SECOND_PROPERTY = "knownreds.second";

    /** The system property that makes the fixture print its tally as ResearchViewCheck does, "<Name>: N FAILED of TOTAL" (R2b-J). */
    static final String TALLY_PROPERTY = "knownreds.tally";

    /** The longest a child JVM or the shell may take. */
    static final int WAIT_SECONDS = 120;

    /** The short limit used to exercise the production wait without holding the suite for HARNESS_SECONDS. */
    static final int LIMIT_SECONDS = 2;

    /** What a child out of memory gets to end itself: seconds, a small part of HARNESS_SECONDS, with room for a loaded machine's JVM start (KTO1). */
    static final int MEMORY_SECONDS = 30;

    /** The out-of-memory fixture's heap, filled in moments without committing HEAP_MB on a busy machine (KTO1). */
    static final int SMALL_HEAP_MB = 64;

    /** What the out-of-memory fixture's thread prints when it outlives its error: the hang to come. */
    static final String OUTLIVED = "the thread outlived its error";

    /** The out-of-memory fixture's argument that keeps four threads in JNI critical regions while it leaks (GCL1). */
    static final String CRITICAL = "critical";

    /**
     * A miniature harness for a child JVM: one assertion that fails, a passing
     * one whose label says FAILS, and when -Dknownreds.second=true a second
     * that fails; its exit status is its count of failures, as any harness's.
     */
    public static class Fixture {
        public static void main(String[] args) {
            int n = 1;
            System.out.println("--- 1. the fixture's known red ---");
            System.out.printf("%-70s %s%n", KNOWN_LABEL, "FAIL");
            System.out.println("--- 2. a passing line ---");
            System.out.printf("%-70s %s%n", "a passing label that says FAILS in its words", "OK");
            if ("true".equals(System.getProperty(SECOND_PROPERTY))) {
                n++;
                System.out.println("--- 3. the second ---");
                System.out.printf("%-70s %s%n", SECOND_LABEL, "FAIL");
            }
            if ("true".equals(System.getProperty(TALLY_PROPERTY))) System.out.println(NAME + ": " + n + " FAILED of " + (n + 1));
            else System.out.println(n + " FAILED");
            System.exit(n);
        }
    }

    /** One run of the fixture: its exit status and the failing lines of its log, as AllChecks -f reads them. */
    private record Run(int exit, List<String> printed) { }

    public static void main(String[] args) throws Exception {
        Path tmp = TempDirs.create("knownreds");
        Run first = run(tmp.resolve("first"), false, false);
        Run second = run(tmp.resolve("second"), true, false);
        List<String> red = AllChecks.redLines(NAME, first.exit(), first.printed());
        Set<String> exact = new java.util.LinkedHashSet<>(red);
        Set<String> parts = Set.of(NAME + " | " + KNOWN_LABEL + " | FIX | 2026-11-12 | fixture");
        check("the fixture exits with one failing assertion", first.exit() == 1 && red.size() == 3);
        check("passing FAILS labels and section titles stay out of reds", red.stream().noneMatch(r -> r.contains("FAILS") || r.contains("---")));
        check("exact main lines cover the fixture", AllChecks.newCount(red, exact) == 0);
        String pipes = NAME + " | a literal | pipe | inside | an assertion FAIL";
        check("exact red lines preserve literal pipe characters", KnownReds.fresh(List.of(pipes), Set.of(pipes)).isEmpty());
        check("a harness-scoped part covers its assertion and both counts", AllChecks.newCount(red, parts) == 0);
        check("another harness's part covers nothing", AllChecks.newCount(red, Set.of("OtherCheck | " + KNOWN_LABEL + " | FIX | 2026-11-12 | fixture")) == 3);
        check("counts alone never cover a red", AllChecks.newCount(red, Set.of(NAME + " | exit 1", NAME + " | 1 FAILED")) == 3);
        List<String> added = AllChecks.redLines(NAME, second.exit(), second.printed());
        check("a second assertion keeps its counts NEW too", AllChecks.newCount(added, parts) == 3);
        check("an exit with no assertion remains NEW", AllChecks.newCount(List.of(NAME + " | exit 1"), parts) == 1);
        check("one-time qualified crash parts retain their explicit approval", KnownReds.fresh(
                List.of("OtherCheck | exit -1073741819"), Set.of("@once OtherCheck | exit -10")).isEmpty());
        List<String> report = AllChecks.report(NAME, first.exit(), .5, first.printed(), true, parts);
        check("the runner tags covered assertion and count known", report.stream().filter(l -> l.contains("[known]")).count() == 2 && report.get(0).endsWith("known red"));
        check("the quiet report keeps the same verdict", AllChecks.report(NAME, first.exit(), .5, first.printed(), false, parts).equals(List.of(report.get(0))));
        check("without a record the report has no tags", AllChecks.report(NAME, first.exit(), .5, first.printed(), true, null).stream().noneMatch(l -> l.contains("[known]") || l.contains("[NEW]")));
        check("a missing record reads as null", AllChecks.knownReds(tmp.resolve("missing")) == null);
        Set<String> removed = new java.util.LinkedHashSet<>(exact);
        removed.add("! " + parts.iterator().next());
        check("a mending batch loses its exact-record cover too", AllChecks.newCount(red, removed) == 3);
        removed.add("@once " + NAME + " | " + KNOWN_LABEL);
        check("explicit one-time words can pass a retired line", AllChecks.newCount(red, removed) == 0);
        Path longLog = tmp.resolve("many.log");
        Files.write(longLog, java.util.stream.IntStream.range(0, 60).mapToObj(i -> "assertion " + i + " FAIL").toList());
        check("late failing assertions reach the judge", AllChecks.failingLines(longLog).contains("assertion 59 FAIL"));
        Path record = tmp.resolve("parts.txt");
        Files.write(record, parts);
        check("metadata and comment lines read back intact", AllChecks.knownReds(record).equals(parts));
        System.out.println("--- one judge through the runner, batch check and publisher entry point ---");
        for (Run fixture : List.of(first, second)) {
            Path folder = tmp.resolve("judge-" + fixture.exit());
            Files.createDirectories(folder);
            String log = suiteLog(fixture, parts);
            Path suite = folder.resolve("suite.txt");
            Files.writeString(suite, log);
            int expected = fixture.exit() == 1 ? 3 : 4;
            // The publisher uses this same saved-log entry point after merging its records.
            Judged shell = judge(folder.resolve("shell"), log, record);
            int common = quiet(() -> KnownReds.judge(suite, parts, folder.resolve("direct"), false));
            check("runner and both shell callers agree for fixture " + fixture.exit(), shell.exit() == expected && common == expected);
            if (fixture.exit() == 2) check("the shell names the extra assertion", shell.output().contains(SECOND_LABEL));
        }
        Judged old = judge(tmp.resolve("untagged"), suiteLog(first, null), record);
        check("an older untagged log gets the same verdict", old.exit() == 3);
        Judged wrong = judge(tmp.resolve("wrong"), suiteLog(second, parts).replace("NEW red: 3 of", "NEW red: 9 of"), record);
        check("inconsistent runner tags fail closed", wrong.exit() == 1 && wrong.output().contains("disagree"));
        check("a missing summary fails closed", judge(tmp.resolve("incomplete"), "unfinished", record).exit() == 1);
        check("a zero-harness summary fails closed", judge(tmp.resolve("empty"), "0 harnesses run in 1s: 0 passed, 0 failed\n", record).exit() == 1);
        limited(tmp);
        resourceAdmission();
        tallies(tmp, parts, record);
        outOfMemory(tmp, parts, record);
        if (fails > 0) System.out.println("\n" + fails + " FAILED");
        System.exit(fails);
    }

    /** MG1 fixtures cause each hold through injected readings, independently of this PC's load. */
    static void resourceAdmission() {
        System.out.println("--- 7. another harness starts only with room for its memory and CPU ---");
        double full = (AllChecks.HEAP_MB + AllChecks.NON_HEAP_MB) / 1024.0;
        double ram = AllChecks.AVAILABLE_RAM_GB;
        double cpu = Math.nextDown(AllChecks.CPU_PCT);
        double[] growing = { full / 2, full / 4 };
        double need = full * 2.25;
        AllChecks.Resources room = new AllChecks.Resources(need, ram, cpu, growing);
        check("the free commit reserves both running harnesses' remaining growth", room.needed() == need);
        check("one more starts at the commit and RAM floors, below the CPU ceiling", AllChecks.startBlock(room) == 0);
        AllChecks.Resources shortCommit = new AllChecks.Resources(Math.nextDown(need), ram, cpu, growing);
        check("a byte-short commitment holds the next start", AllChecks.startBlock(shortCommit) == 1);
        check("room for only the new child still holds while the others can grow", AllChecks.startBlock(new AllChecks.Resources(full, ram, cpu, growing)) == 1);
        check("fully committed children need only one more harness's budget", AllChecks.startBlock(new AllChecks.Resources(full, ram, cpu, new double[] { full, full * 2 })) == 0);
        check("unknown child commitment reserves its full growth", AllChecks.startBlock(new AllChecks.Resources(Math.nextDown(full * 2), ram, cpu, new double[] { 0 })) == 1);
        AllChecks.Resources shortRam = new AllChecks.Resources(need, Math.nextDown(ram), cpu, growing);
        check("RAM just below its floor holds despite free commit", AllChecks.startBlock(shortRam) == 2);
        AllChecks.Resources busy = new AllChecks.Resources(need, ram, AllChecks.CPU_PCT, growing);
        check("CPU at its ceiling holds despite both memory figures", AllChecks.startBlock(busy) == 3);
        double[] currentCpu = { cpu };
        AllChecks.Resources afterProbe = AllChecks.readResources(() -> {
            currentCpu[0] = AllChecks.CPU_PCT;
            return room;
        }, () -> currentCpu[0]);
        check("CPU crossing its ceiling during a slow memory probe holds the next start", AllChecks.startBlock(afterProbe) == 3);
        check("unknown commit holds an extra start", AllChecks.startBlock(new AllChecks.Resources(Double.NaN, ram, cpu, growing)) == 1);
        check("unknown RAM holds an extra start", AllChecks.startBlock(new AllChecks.Resources(need, Double.NaN, cpu, growing)) == 2);
        check("unknown CPU holds an extra start", AllChecks.startBlock(new AllChecks.Resources(need, ram, Double.NaN, growing)) == 3);
        check("the first harness always starts even without resource readings", AllChecks.startBlock(new AllChecks.Resources(Double.NaN, Double.NaN, Double.NaN, new double[0])) == 0);
        check("commit holds name free GB and the growth budget", AllChecks.holdLine(shortCommit, 1).contains("GB including running growth"));
        check("RAM holds name available GB", AllChecks.holdLine(shortRam, 2).contains("RAM") && AllChecks.holdLine(shortRam, 2).contains("GB"));
        check("CPU holds name percent", AllChecks.holdLine(busy, 3).contains("%"));
        AllChecks.CpuWindow window = new AllChecks.CpuWindow();
        check("CPU warmup holds until a full window is collected", Double.isNaN(window.average()));
        for (int i = 0; i < AllChecks.CPU_SAMPLES; i++) window.add(AllChecks.CPU_PCT);
        check("the full CPU window keeps the ceiling", window.average() == AllChecks.CPU_PCT);
        window.add(0);
        check("a new CPU sample replaces the oldest", window.average() == AllChecks.CPU_PCT * (AllChecks.CPU_SAMPLES - 1) / AllChecks.CPU_SAMPLES);
        window.add(-1);
        check("an unavailable CPU sample holds until it ages out", Double.isNaN(window.average()));
    }

    /** A fixture with a never-ending descendant, or an immediate successful exit. */
    public static class LimitFixture {
        public static void main(String[] args) throws Exception {
            if (args[0].equals("done")) { System.out.println("finished in time"); return; }
            if (args[0].equals("ask")) {   // the machine's answers, one to each ask
                Path asked = Path.of(args[1]);
                int n = Files.exists(asked) ? (int) Files.size(asked) : 0;
                Files.writeString(asked, "x".repeat(n + 1));
                System.exit(args[2].charAt(n) - '0');
            }
            if (args[0].equals("parent")) {
                child("LimitFixture", List.of(), "leaf", args[1]).inheritIO().start();
            } else Files.writeString(Path.of(args[1]), Long.toString(ProcessHandle.current().pid()));
            Thread.sleep(Long.MAX_VALUE);
        }
    }

    /* =====================================================================
     * 6. A HARNESS AND ITS DESCENDANTS HAVE A LIMIT (GF1)
     * ===================================================================== */
    private static void limited(Path tmp) throws Exception {
        System.out.println("--- 6. a harness and its descendants have a limit ---");
        check("the fixture exercises the wait with a shorter limit than production", LIMIT_SECONDS < AllChecks.HARNESS_SECONDS);
        String named = System.getProperty(AllChecks.LIMIT_PROPERTY);
        System.setProperty(AllChecks.LIMIT_PROPERTY, Integer.toString(2 * AllChecks.HARNESS_SECONDS));
        check("a builder's longer limit is taken", AllChecks.harnessSeconds() == 2 * AllChecks.HARNESS_SECONDS);
        System.setProperty(AllChecks.LIMIT_PROPERTY, Integer.toString(LIMIT_SECONDS));
        check("a shorter one never is", AllChecks.harnessSeconds() == AllChecks.HARNESS_SECONDS);
        System.clearProperty(AllChecks.LIMIT_PROPERTY);
        check("with none named, the gate's", AllChecks.harnessSeconds() == AllChecks.HARNESS_SECONDS);
        if (named != null) System.setProperty(AllChecks.LIMIT_PROPERTY, named);
        for (String answers : List.of("0", "110", "17")) {
            Path asked = tmp.resolve("asked-" + answers);
            List<String> ask = new ArrayList<>(AllChecks.command(
                    System.getProperty("java.home") + File.separator + "bin" + File.separator + "java",
                    System.getProperty("java.class.path"), "KnownRedsCheck$LimitFixture", true));
            ask.addAll(List.of("ask", asked.toString(), answers));
            boolean admitted = true;
            try { AllChecks.admit("a fixture", ask, 1); } catch (IOException e) { admitted = false; }
            check("asked whether a start is taken, answered " + answers + ": " + (answers.endsWith("0") ? "started then" : "never started"),
                    admitted == answers.endsWith("0") && Files.size(asked) == answers.length());
        }
        Path pid = tmp.resolve("descendant.pid");
        for (String mode : List.of("parent", "done")) {
            Path log = tmp.resolve("limit-" + mode + ".log");
            Process process = child("LimitFixture", List.of(), mode, pid.toString()).redirectOutput(log.toFile()).start();
            try {
                if (mode.equals("parent")) {
                    long deadline = System.nanoTime() + TimeUnit.SECONDS.toNanos(WAIT_SECONDS);
                    while (!Files.exists(pid) && process.isAlive() && System.nanoTime() < deadline) Thread.sleep(20);
                    check("the fixture really started its never-ending descendant", Files.exists(pid));
                }
                int code = AllChecks.waitForHarness(process, LIMIT_SECONDS, log);
                String output = Files.readString(log);
                if (mode.equals("parent")) {
                    check("a harness over its limit is counted failed", code == 1 && !process.isAlive());
                    check("its failing line names the time limit", AllChecks.failingLines(log).contains("FAIL: timed out after " + LIMIT_SECONDS + " s"));
                    long child = Long.parseLong(Files.readString(pid));
                    check("the never-ending descendant was ended with its parent", !ProcessHandle.of(child).map(ProcessHandle::isAlive).orElse(false));
                } else {
                    check("a harness that finishes in time keeps its own exit and output", code == 0 && output.strip().equals("finished in time"));
                }
            } finally { if (process.isAlive()) AllChecks.endTree(process); }
        }
    }

    /* =====================================================================
     * 8. A HARNESS'S OWN TALLY FOLLOWS ITS ASSERTIONS (R2b-J)
     * ===================================================================== */
    private static void tallies(Path tmp, Set<String> parts, Path record) throws Exception {
        System.out.println("--- 8. a harness's own \"<Name>: N FAILED of TOTAL\" tally follows its assertions, live and in a kept run ---");
        Run first = run(tmp.resolve("tally-first"), false, true), second = run(tmp.resolve("tally-second"), true, true);
        String tally = NAME + " | " + NAME + ": 1 FAILED of 2";
        List<String> red = AllChecks.redLines(NAME, first.exit(), first.printed());
        check("fixture: the tally headed by the harness's name is one of its three red lines", first.exit() == 1 && red.size() == 3 && red.contains(tally));
        check("live: a covered assertion covers its exit and its own tally", AllChecks.newCount(red, parts) == 0);
        List<String> report = AllChecks.report(NAME, first.exit(), .5, first.printed(), true, parts);
        check("live: the runner tags the tally known with the assertion", report.get(0).endsWith("known red")
                && report.stream().anyMatch(l -> l.contains("[known]") && l.endsWith(NAME + ": 1 FAILED of 2")));
        check("live: the tally without its total, as YoungBankCheck prints it, follows too",
                AllChecks.newCount(red.stream().map(l -> l.replace(" FAILED of 2", " FAILED")).toList(), parts) == 0);
        List<String> added = AllChecks.redLines(NAME, second.exit(), second.printed());
        check("live: an uncovered assertion keeps itself, the exit and the tally NEW", AllChecks.newCount(added, parts) == 3
                && KnownReds.fresh(added, parts).contains(NAME + " | " + NAME + ": 2 FAILED of 3"));
        List<String> foreign = new ArrayList<>(red);
        foreign.add(NAME + " | OtherCheck: 1 FAILED of 2");
        check("a tally headed by another name is an assertion and stays NEW", KnownReds.fresh(foreign, parts).contains(NAME + " | OtherCheck: 1 FAILED of 2"));
        check("counts and tallies alone never cover a red", AllChecks.newCount(red, Set.of(NAME + " | exit 1", tally)) == 3);
        for (Run fixture : List.of(first, second)) {
            int expected = fixture.exit() == 1 ? 3 : 4;
            String log = suiteLog(fixture, parts);
            Path suite = tmp.resolve("tally-judge-" + fixture.exit()).resolve("suite.txt");
            Files.createDirectories(suite.getParent());
            Files.writeString(suite, log);
            Judged shell = judge(suite.getParent().resolve("shell"), log, record);
            check("kept: the shell and the common judge read fixture " + fixture.exit() + "'s tagged log alike (" + expected + ")",
                    shell.exit() == expected && quiet(() -> KnownReds.judge(suite, parts, suite.getParent().resolve("direct"), false)) == expected);
        }
        check("kept: an untagged log of the tally is known red only", judge(tmp.resolve("tally-untagged"), suiteLog(first, null), record).exit() == 3);
        // A run kept before the mend: its runner tagged the exit and the tally NEW; a rejudgment re-reads the kept log.
        String before = suiteLog(first, parts).replace("  known red", "  NEW red: 2 of 3 red lines");
        Path kept = tmp.resolve("tally-kept").resolve("suite.txt");
        Files.createDirectories(kept.getParent());
        Files.writeString(kept, before);
        check("kept: a run the unmended runner tagged NEW is rejudged known red only", before.contains("NEW red: 2 of 3")
                && quiet(() -> KnownReds.judge(kept, parts, kept.getParent().resolve("rejudged"), true)) == 3);
    }

    /** A known red, then a heap run out on a thread that outlives its error, main already gone: 2026-11-30's FX thread. Given CRITICAL, four threads hold JNI critical regions all the while, as the renderer does (GCL1). */
    public static class MemoryFixture {
        public static void main(String[] args) {
            System.out.printf("%-70s %s%n", KNOWN_LABEL, "FAIL");
            for (int t = 0; args.length > 0 && args[0].equals(CRITICAL) && t < 4; t++)
                Thread.ofPlatform().daemon().start(() -> {   // Inflater holds its arrays through GetPrimitiveArrayCritical, as Pisces holds the frame
                    byte[] out = new byte[256 << 10], packed = new byte[1 << 10];
                    Deflater zeros = new Deflater(1);
                    zeros.setInput(out);
                    zeros.finish();
                    for (int length = zeros.deflate(packed); ; ) {
                        Inflater in = new Inflater();
                        in.setInput(packed, 0, length);
                        try { in.inflate(out); } catch (DataFormatException e) { return; }
                        in.end();
                    }
                });
            new Thread(() -> {
                List<byte[]> held = new ArrayList<>();
                try { while (true) held.add(new byte[1 << 20]); }
                catch (OutOfMemoryError e) { held.clear(); System.out.println(OUTLIVED); }
                while (true) java.util.concurrent.locks.LockSupport.park();
            }).start();
        }
    }

    /* =====================================================================
     * 9. A HARNESS OUT OF MEMORY ENDS AT ONCE (KTO1)
     * ===================================================================== */
    private static void outOfMemory(Path tmp, Set<String> parts, Path record) throws Exception {
        System.out.println("--- 9. a harness out of memory on a thread not its main ends at once, its own red ---");
        String heap = "-Xmx" + SMALL_HEAP_MB + "m";
        Path left = tmp.resolve("memory-left.log"), ended = tmp.resolve("memory-ended.log");
        Process hung = child("MemoryFixture", List.of(heap, "-XX:-ExitOnOutOfMemoryError")).redirectOutput(left.toFile()).start();
        try {
            long deadline = System.nanoTime() + TimeUnit.SECONDS.toNanos(WAIT_SECONDS);
            while (!Files.readString(left).contains(OUTLIVED) && hung.isAlive() && System.nanoTime() < deadline) Thread.sleep(20);
            check("fixture: without AllChecks' option the thread outlives its error", Files.readString(left).contains(OUTLIVED));
            check("...and the child hangs until its limit ends it", AllChecks.waitForHarness(hung, LIMIT_SECONDS, left) == 1
                    && AllChecks.failingLines(left).contains("FAIL: timed out after " + LIMIT_SECONDS + " s"));
        } finally { if (hung.isAlive()) AllChecks.endTree(hung); }
        Process process = child("MemoryFixture", List.of(heap)).redirectOutput(ended.toFile()).start();
        int code = AllChecks.waitForHarness(process, MEMORY_SECONDS, ended);
        List<String> printed = AllChecks.failingLines(ended);
        check("the fixture's known assertion came before its end", printed.stream().anyMatch(l -> l.contains(KNOWN_LABEL)));
        check("as AllChecks starts it the child ends itself within " + MEMORY_SECONDS + " s, with the JVM's own exit",
                code == 3 && !Files.readString(ended).contains(OUTLIVED));
        check("its failing lines name the error", printed.stream().anyMatch(l -> l.contains("java.lang.OutOfMemoryError: Java heap space")));
        check("the known assertion covers neither the error nor the exit", AllChecks.newCount(AllChecks.redLines(NAME, code, printed), parts) == 2);
        Judged shell = judge(tmp.resolve("memory"), suiteLog(new Run(code, printed), parts), record);
        check("the shell's judge names it NEW, the error in its lines", shell.exit() == 4 && shell.output().contains("OutOfMemoryError"));
        String retries = "-XX:GCLockerRetryAllocationCount=" + AllChecks.GCLOCKER_RETRIES;
        check("on JDK 21 a harness waits out JNI critical regions " + AllChecks.GCLOCKER_RETRIES + " times, the option unlocked before it (GCL1)",
                Runtime.version().feature() >= 22 || List.of("MapHooksCheck", "BuildingDataCheck").stream().map(n -> AllChecks.command("java", "cp", n, true))
                        .allMatch(c -> c.contains(retries) && c.indexOf("-XX:+UnlockDiagnosticVMOptions") >= 0 && c.indexOf("-XX:+UnlockDiagnosticVMOptions") < c.indexOf(retries)));
        Path critical = tmp.resolve("memory-critical.log");
        int busy = AllChecks.waitForHarness(child("MemoryFixture", List.of(heap, "-Xlog:gc+alloc=trace"), CRITICAL).redirectOutput(critical.toFile()).start(), MEMORY_SECONDS, critical);
        System.out.println("    the leak waited on those regions " + Files.readAllLines(critical).stream().filter(l -> l.contains("Stall until clear")).count()
                + " times (G1's trace; 29 runs in 30 stalled, GCL1)");
        check("...and a heap that really runs out, four threads in JNI critical regions all the while, still ends the child within " + MEMORY_SECONDS + " s",
                busy == 3 && !Files.readString(critical).contains(OUTLIVED)
                        && AllChecks.failingLines(critical).stream().anyMatch(l -> l.contains("java.lang.OutOfMemoryError: Java heap space")));
    }

    /** A fixture of this class as AllChecks starts a harness; the options come after AllChecks' own, where the last one wins. */
    private static ProcessBuilder child(String fixture, List<String> options, String... args) {
        List<String> command = new ArrayList<>(AllChecks.command(System.getProperty("java.home") + File.separator + "bin" + File.separator + "java",
                System.getProperty("java.class.path"), "KnownRedsCheck$" + fixture, true));
        command.addAll(command.indexOf("-cp"), options);
        command.addAll(List.of(args));
        ProcessBuilder builder = new ProcessBuilder(command).redirectErrorStream(true);
        builder.environment().remove("JDK_JAVA_OPTIONS");
        return builder;
    }

    /** The common judge's exit, its console line kept out of this harness's log. */
    private static int quiet(java.util.concurrent.Callable<Integer> judged) throws Exception {
        PrintStream console = System.out;
        try (PrintStream discarded = new PrintStream(OutputStream.nullOutputStream())) {
            System.setOut(discarded);
            return judged.call();
        } finally {
            System.setOut(console);
        }
    }

    /** Starts the fixture as AllChecks starts a harness and returns its exit status and failing lines. */
    private static Run run(Path folder, boolean second, boolean tally) throws Exception {
        Files.createDirectories(folder);
        Path log = folder.resolve("fixture.log");
        Process p = child("Fixture", List.of("-D" + SECOND_PROPERTY + "=" + second, "-D" + TALLY_PROPERTY + "=" + tally)).redirectOutput(log.toFile()).start();
        int exit = -1;
        if (p.waitFor(WAIT_SECONDS, TimeUnit.SECONDS)) exit = p.exitValue();
        else p.destroyForcibly();
        return new Run(exit, AllChecks.failingLines(log));
    }

    /** What batch-check.sh --judge said and exited with. */
    private record Judged(int exit, String output) { }

    /** Runs the script on a saved suite log against a record, from the repository root, which is where the suite runs. */
    private static Judged judge(Path folder, String suiteText, Path record) throws Exception {
        Files.createDirectories(folder);
        Path suite = folder.resolve("suite.txt");
        Files.write(suite, suiteText.getBytes(StandardCharsets.UTF_8));
        Path out = folder.resolve("judged.txt");
        ProcessBuilder pb = new ProcessBuilder("sh", "batch-check.sh", "--judge", slashes(suite));
        pb.environment().put("CBS_KNOWN_REDS", slashes(record));
        pb.redirectErrorStream(true);
        pb.redirectOutput(out.toFile());
        Process p = pb.start();
        int exit = -1;
        if (p.waitFor(60, TimeUnit.SECONDS)) exit = p.exitValue();
        else p.destroyForcibly();
        return new Judged(exit, new String(Files.readAllBytes(out), StandardCharsets.UTF_8));
    }

    /** A path as a POSIX shell takes it on every system: forward slashes. */
    private static String slashes(Path p) {
        return p.toAbsolutePath().toString().replace('\\', '/');
    }

    /** A suite log as AllChecks -f would print it for this one failed harness: its report, a blank line, the summary. */
    private static String suiteLog(Run run, Set<String> known) {
        List<String> lines = new ArrayList<>(AllChecks.report(NAME, run.exit(), 0.5, run.printed(), true, known));
        lines.add("");
        lines.add(AllChecks.summaryLine(1, 1, 0));
        return String.join("\n", lines) + "\n";
    }

}
