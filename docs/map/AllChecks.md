# AllChecks.java - 653 lines · 32 methods · 32 constants · harnesses

`ham/citybuildersim/AllChecks.java` - generated 2026-12-18 by CodeMap; line numbers are as of that run.

> Runs every harness, one JVM each, and says which failed.
> 
> WHY: harnesses exit their JVMs. GF1 bounds children after CD9's 62-minute
> JavaFX hang, and MG1 gates extra starts on free commit, RAM and averaged CPU.
> Quiet modes keep logs and timings, forwarding Timing properties and tagging
> every failing assertion through the common judge (FW7, TM1).

**Uses:** [Timing](Timing.md) (8), [KnownReds](KnownReds.md) (6), [Observation](Observation.md) (3), [FollowBench](FollowBench.md) (1)

**Used by (8):** [CopperRefiningCheck](CopperRefiningCheck.md), [DeterminismCheck](DeterminismCheck.md), [KeptCheck](KeptCheck.md), [KnownRedsCheck](KnownRedsCheck.md), [ObservationCheck](ObservationCheck.md), [PriceLevelCheck](PriceLevelCheck.md), [RES5Check](RES5Check.md), [TimingCheck](TimingCheck.md)

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 40 | `AllChecks.HARNESSES` | `{ "CopperBufferCheck", "UndemandedFeedCheck", "GroundInputCheck", "MarketClea...` | Every harness: the gate and nightly selections together cover this registry. |
| 65 | `AllChecks.PARALLEL` | `3` | How many harnesses a soft, logged run runs at once (SP1); memory, not the cores, bounds it. |
| 68 | `AllChecks.PARALLEL_PROPERTY` | `"cbs.parallel"` | The property that sets it for one run: -Dcbs.parallel=1 runs them one at a time (given on the java command line or in JDK_JAVA_OPTIONS). |
| 71 | `AllChecks.BOX_PARALLEL` | `5` | How many a run on the gate box runs at once, wherever tools/gate-box.sh sets BOX_ENV (its gates, nightlies and builders' checks) (SSP1): at PARALLEL the quiet box stood 62% idle through main 0.9.310's whole suite, and... |
| 74 | `AllChecks.BOX_ENV` | `"CBS_GATE_ON_BOX"` | The environment variable tools/gate-box.sh sets on everything it runs on the box. |
| 77 | `AllChecks.HEAP_MB` | `Math.max(64, Math.min(2048, Integer.getInteger("cbs.check.heap", 2048)))` | The most heap a harness JVM may take, its -Xmx (SP1): measured 2026-10-27 under a 4 GB ceiling, no harness committed more than 1.5 GB (SaveSlotCheck) or kept more than 0.6 GB after a collection (MapCheck), so 2 GB cha... |
| 80 | `AllChecks.HEAP_START_MB` | `64` | The heap a harness JVM starts with, its -Xms (SP1): the JVM's default is a 64th of the RAM, 508 MB committed at once whether used or not (measured 2026-10-27: BooksCheck 616 MB of commit by default, 167 MB with 64). |
| 83 | `AllChecks.GCLOCKER_RETRIES` | `100` | How often a harness's allocation waits out other threads' JNI critical regions before G1 calls the heap full (GCL1): at JDK 21's 2 a probe under the suite's load gave up 24 times in three JVM-minutes, at 5 once, at 10... |
| 86 | `AllChecks.HARNESS_SECONDS` | `4 * 435` | A harness gets four times KeptCheck's usual 435 seconds before its process tree is ended (GF1, CD9's hung FX thread). |
| 89 | `AllChecks.LIMIT_PROPERTY` | `"cbs.harness.seconds"` | The property that gives a builder's check a longer limit in seconds, never a shorter one (GB7: CentralBankCheck takes 70 minutes on the laptop). |
| 92 | `AllChecks.ADMIT_PROPERTY` | `"cbs.admit"` | The property that names the shell to ask, before each start, whether the machine takes one (GB7: a builder's run that fell back to the laptop). |
| 95 | `AllChecks.ADMIT_SECONDS` | `10` | A start the machine does not take asks again after this many seconds (GB7). |
| 98 | `AllChecks.NON_HEAP_MB` | `512` | Non-heap room is 512 MB per harness, above SP1's measured 103 MB at startup and allowing compiler, classes and JavaFX growth (MG1). |
| 101 | `AllChecks.AVAILABLE_RAM_GB` | `4` | Keep 4 GB of RAM available, above the 2.9 GB left when two KeptChecks drove this 32 GB PC to 91% RAM (MG1). |
| 104 | `AllChecks.CPU_PCT` | `80` | Start beside another harness below 80% CPU, leaving room before MG1's measured 85Ã¢â‚¬â€œ94% contention. |
| 107 | `AllChecks.RESOURCE_SECONDS` | `2` | Sample every two seconds so held starts can resume without busy waiting (MG1). |
| 110 | `AllChecks.CPU_SAMPLES` | `3` | Average three CPU samples, covering six seconds between starts (MG1). |
| 113 | `AllChecks.DISPLAY` | `List.of("BooksPanelCheck", "BorrowScreenCheck", "AlertsCheck", "ChartFitCheck...` | GB5: the harnesses that start the JavaFX toolkit (ui.FollowBench.startJavaFx; TimingCheck 10 keeps the list whole). |
| 116 | `AllChecks.LONGEST_FIRST` | `List.of("KeptCheck", "KeptTimingCheck", "CentralBankCheck", "MapCheck", "Glob...` | Longest first when no previous run's seconds can be read (HA1, 2026-11-12 medians). |
| 119 | `AllChecks.NIGHTLY` | `List.of("KeptCheck", "GlobeCheck", "ShortSellingCheck", "LandmassCheck", "Edu...` | Runs nightly, and at the gate only when a direct pick names it (HA1). |
| 125 | `AllChecks.LOGS` | `Paths.get("target", "checks")` | Where -q and -f keep each harness's whole output. |
| 128 | `AllChecks.TIMES` | `LOGS.resolve("times.tsv")` | Where -q and -f write each harness's seconds and exit, a line each, longest first (GT1: no gate said where its forty minutes went). |
| 131 | `AllChecks.MEASURED_ON` | `LOGS.resolve("measured-on.txt")` | The machine that measured the run, written beside its seconds for tools/cost.sh, and kept with them when a run is reused (REV-SSP1's re-check: cost.sh named the machine that published, so a box run reused on the lapto... |
| 140 | `AllChecks.SECTION` | `Pattern.compile("^\\s*---\\s.*\\s---\\s*$")` | A harness's section title, "--- what it proves ---". |
| 143 | `AllChecks.SUMMARY` | `Pattern.compile("^\\s*\\d+ FAILED\\s*$")` | A harness's closing count, "N FAILED": printed, but not under the last section's title. |
| 146 | `AllChecks.FAILING` | `Pattern.compile("\\bFAIL(ED)?\\b\|Exception\|^\\S*Error\\b\|^Caused by\|Terminati...` | A line that says something failed: an assertion's FAIL, the "N FAILED" summary, an exception, the JVM's last words out of memory (KTO1: else a known red printed before them covers the exit). |
| 149 | `AllChecks.IN_ALL` | `Pattern.compile("^\\.\\.\\.[0-9]+ failing lines in all: ")` | The line failingLines prints when it left failing lines out: "... |
| 152 | `AllChecks.GATE` | `Paths.get("docs", "notes", "gate.txt")` | Main's recorded reds, one line each after the "#" lines: what ship.sh writes at every gate. |
| 155 | `AllChecks.KNOWN_PROPERTY` | `"cbs.knownReds"` | The system property that names the record when it is not GATE; batch-check.sh gives it the record it judges against. |
| 158 | `AllChecks.NO_FAIL_LINE` | `"(no FAIL line; its last lines:)"` | The line a log says before the last lines of a harness that died with no failing line of its own. |
| 161 | `AllChecks.KNOWN_TAG` | `"[known] "` | The tag -f puts before a failing line that is in the record; the same width as NEW_TAG. |
| 164 | `AllChecks.NEW_TAG` | `"[NEW] "` | The tag -f puts before a failing line that is not in the record. |

## Fields (state)

| line | field | says |
|---:|---|---|
| 419 | `final double[] samples` |  |
| 420 | `int count` |  |

## Methods, in file order

| line | len | member | says |
|---:|---:|---|---|
| 37 | 617 | **type** `public class AllChecks` | Runs every harness, one JVM each, and says which failed. |
| 134 | 4 | `static String machine()` | The machine a run measures on, as tools/cost.sh records it: CBS_COST_MACHINE, else box where gate-box.sh sets BOX_ENV, else laptop. |
| 166 | 143 | `public static void main(String[] args) throws Exception` |  |
| 311 | 6 | `static boolean selected(String name, boolean timing, boolean gate, boolean nightly, List<String> only)` | Gate defaults exclude the nightly tier; only exact direct picks add its members. |
| 319 | 18 | `static Comparator<String> longestFirst(Path local, Path gate)` | Previous local seconds, else the last gate's; malformed rows cannot stop a suite. |
| 339 | 1 | `static int harnessSeconds()` | A gate's limit, or the longer one LIMIT_PROPERTY names (GB7). |
| 342 | 8 | `static int waitForHarness(Process process, int seconds, Path log) throws InterruptedException, IOException` | Waits at most the harness's limit, recording a timeout as a failing assertion (GF1). |
| 352 | 7 | `static void endTree(Process process)` | Ends the descendants while their parent still owns them, then the harness itself (GF1, KD1 item 1). |
| 361 | 10 | `static void admit(String name, List<String> ask, long pause) throws IOException, InterruptedException` | Waits until the command says yes by exit 0; exit 1 is no, its output why, and any other end is an error, so a run that cannot ask starts nothing. |
| 378 | 11 | `static int parallel(boolean logged, boolean timingOnly)` | How many harnesses this run runs at once (SP1): one when its output is not logged (plain mode inherits it, and would interleave), for --timing, and when timing is hard; else the property, BOX_PARALLEL on the gate box ... |
| 391 | 8 | **type** `record Resources(double freeCommit, double availableRam, double cpu, double[] held)` | Injectable machine readings in GiB and percent, with each running child's private commitment. |
| 392 | 6 | `double needed()` _(in AllChecks.Resources)_ |  |
| 401 | 7 | `static int startBlock(Resources r)` | MG1's pure admission rule holds extra starts on unknown readings and always lets an empty run progress. |
| 409 | 7 | `static String holdLine(Resources r, int block)` |  |
| 418 | 14 | **type** `static class CpuWindow` | A rolling window holds extra starts until its first complete CPU window. |
| 421 | 1 | `synchronized void add(double value)` _(in AllChecks.CpuWindow)_ |  |
| 422 | 9 | `synchronized double average()` _(in AllChecks.CpuWindow)_ |  |
| 433 | 4 | `static double systemCpu()` |  |
| 439 | 4 | `static Resources readResources(Supplier<Resources> memory, DoubleSupplier cpu)` | Read CPU last so a slow memory probe cannot admit a child using an earlier CPU window (REV-KD1-1). |
| 445 | 43 | `static Resources resources(Set<Process> live)` | Windows exposes available commitment as swap space, Linux names its limit and charge in meminfo. |
| 490 | 3 | `static String header(String name, int code, double seconds)` | The first line of a harness's entry: its name, its verdict as a number or OK, and how long it took. |
| 495 | 4 | `static String summaryLine(int ran, int failed, double seconds)` | The line under the last harness: how many ran and how they ended. |
| 501 | 5 | `static String displayLine(String display, List<String> started)` | GB5: under the summary where -Dcbs.display names a display: the display harnesses the run started, none of which skips there. |
| 508 | 4 | `static Path recordFile()` | The named combined record, or the default gate and repository parts. |
| 514 | 11 | `static Set<String> knownReds(Path file) throws IOException` | Reads the record and adds repository parts when the default gate was requested. |
| 527 | 6 | `private static String trimBlanks(String s)` | How a red line is cut of its blanks: batch-check.sh's reds_of strips spaces and tabs from the front and spaces, tabs and returns from the back. |
| 535 | 14 | `private static String[] redOf(String name, List<String> printed)` | Maps printed lines to reds, preserving section and diagnostic-tail boundaries. |
| 551 | 6 | `static List<String> redLines(String name, int code, List<String> printed)` | The exit and failing lines of one harness, in public-log order. |
| 559 | 3 | `static int newCount(List<String> red, Set<String> known)` | How many of the red lines are not in the record. |
| 564 | 19 | `static List<String> report(String name, int code, double seconds, List<String> printed, boolean lines, Set<String> known)` | The quiet verdict and optional tagged lines, judged by KnownReds. |
| 585 | 9 | `static String againstLine(Path record, Set<String> known, List<String> knownOnly, List<String> newRed)` | Lists known and new reds without resembling the suite summary used by shell callers. |
| 596 | 15 | `static List<String> command(String java, String classpath, String name, boolean logged)` | Starts a heap-bounded harness with forwarded properties and UTF-8 logged output (SP1, TM3). |
| 613 | 8 | `static List<String> observationLines(Path log)` | PO1: legacy console bytes are replaced, as in softLines and failingLines. |
| 623 | 10 | `static int softLines(Path log)` | How many of a log's assertion lines went SOFT (Timing.SOFT_LINE); a log that cannot be read has none. |
| 635 | 18 | `static List<String> failingLines(Path log) throws IOException` | Keeps each failing section and assertion, or the last ten lines after an unlabelled death, replacing invalid UTF-8. |

