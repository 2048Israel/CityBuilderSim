# KnownRedsCheck.java - 417 lines · 15 methods · 10 constants · harnesses

`ham/citybuildersim/KnownRedsCheck.java` - generated 2026-12-03 by CodeMap; line numbers are as of that run.

> The harness for AllChecks' known reds, time limit and resource admission.
> 
> WHY (FW7): a second failing HealthCheck assertion hid behind its known-red
> verdict. Fixtures exercise the real runner's line tagging and the shell's
> judge. GF1 adds a child whose descendant never ends, reproducing CD9's hang.
> 
> Proves harness-scoped parts, exact records, count guards and agreement
> through the common judge and both shell callers, and (R2b-J) a harness's
> own "<Name>: N FAILED of TOTAL" tally, live and in a kept run. The time limit fails and ends a hung process tree,
> preserving an in-time child's exit and output; a child whose heap runs out
> on a thread that would outlive it ends at once, a NEW red naming the error
> (KTO1). Fixture output stays out of this harness's own log so its
> intentional failures cannot be misread.

**Uses:** [AllChecks](AllChecks.md) (99), [KnownReds](KnownReds.md) (7), [TempDirs](TempDirs.md) (1)

## Sections

| line | section |
|---:|---|
| 220 | 6. A HARNESS AND ITS DESCENDANTS HAVE A LIMIT (GF1) |
| 269 | 8. A HARNESS'S OWN TALLY FOLLOWS ITS ASSERTIONS (R2b-J) |
| 324 | 9. A HARNESS OUT OF MEMORY ENDS AT ONCE (KTO1) |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 41 | `KnownRedsCheck.NAME` | `"KnownRedsFixture"` | What the fixture is called in the red lines: not its class name, which has a $ in it. |
| 44 | `KnownRedsCheck.KNOWN_LABEL` | `"the fixture's known assertion holds"` | The fixture's first assertion, always false: the red a record holds. |
| 47 | `KnownRedsCheck.SECOND_LABEL` | `"the fixture's second assertion holds"` | The fixture's second assertion, false only when asked: the NEW red. |
| 50 | `KnownRedsCheck.SECOND_PROPERTY` | `"knownreds.second"` | The system property that makes the fixture fail its second assertion as well. |
| 53 | `KnownRedsCheck.TALLY_PROPERTY` | `"knownreds.tally"` | The system property that makes the fixture print its tally as ResearchViewCheck does, "<Name>: N FAILED of TOTAL" (R2b-J). |
| 56 | `KnownRedsCheck.WAIT_SECONDS` | `120` | The longest a child JVM or the shell may take. |
| 59 | `KnownRedsCheck.LIMIT_SECONDS` | `2` | The short limit used to exercise the production wait without holding the suite for HARNESS_SECONDS. |
| 62 | `KnownRedsCheck.MEMORY_SECONDS` | `30` | What a child out of memory gets to end itself: seconds, a small part of HARNESS_SECONDS, with room for a loaded machine's JVM start (KTO1). |
| 65 | `KnownRedsCheck.SMALL_HEAP_MB` | `64` | The out-of-memory fixture's heap, filled in moments without committing HEAP_MB on a busy machine (KTO1). |
| 68 | `KnownRedsCheck.OUTLIVED` | `"the thread outlived its error"` | What the out-of-memory fixture's thread prints when it outlives its error: the hang to come. |

## Fields (state)

| line | field | says |
|---:|---|---|
| 32 | `static int fails` |  |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 30 | 388 | **type** `public class KnownRedsCheck` | The harness for AllChecks' known reds, time limit and resource admission. |
| 35 | 4 | `static void check(String label, boolean ok)` | This harness's own assertion line, the suite's. |
| 75 | 17 | **type** `public static class Fixture` | A miniature harness for a child JVM: one assertion that fails, a passing one whose label says FAILS, and when -Dknownreds.second=true a second that fails; its exit status is its count of failures, as any harness's. |
| 76 | 15 | `public static void main(String[] args)` _(in KnownRedsCheck.Fixture)_ |  |
| 94 | 1 | **type** `private record Run(int exit, List<String> printed)` | One run of the fixture: its exit status and the failing lines of its log, as AllChecks -f reads them. |
| 96 | 63 | `public static void main(String[] args) throws Exception` |  |
| 161 | 41 | `static void resourceAdmission()` | MG1 fixtures cause each hold through injected readings, independently of this PC's load. |
| 204 | 15 | **type** `public static class LimitFixture` | A fixture with a never-ending descendant, or an immediate successful exit. |
| 205 | 13 | `public static void main(String[] args) throws Exception` _(in KnownRedsCheck.LimitFixture)_ |  |

### 6. A HARNESS AND ITS DESCENDANTS HAVE A LIMIT (GF1) (lines 220-268)

| line | len | member | says |
|---:|---:|---|---|
| 223 | 45 | `private static void limited(Path tmp) throws Exception` |  |

### 8. A HARNESS'S OWN TALLY FOLLOWS ITS ASSERTIONS (R2b-J) (lines 269-323)

| line | len | member | says |
|---:|---:|---|---|
| 272 | 38 | `private static void tallies(Path tmp, Set<String> parts, Path record) throws Exception` |  |
| 312 | 11 | **type** `public static class MemoryFixture` | A known red, then a heap run out on a thread that outlives its error, main already gone: 2026-11-30's FX thread. |
| 313 | 9 | `public static void main(String[] args)` _(in KnownRedsCheck.MemoryFixture)_ |  |

### 9. A HARNESS OUT OF MEMORY ENDS AT ONCE (KTO1) (lines 324-417)

| line | len | member | says |
|---:|---:|---|---|
| 327 | 23 | `private static void outOfMemory(Path tmp, Set<String> parts, Path record) throws Exception` |  |
| 352 | 9 | `private static ProcessBuilder child(String fixture, List<String> options, String...args)` | A fixture of this class as AllChecks starts a harness; the options come after AllChecks' own, where the last one wins. |
| 363 | 9 | `private static int quiet(java.util.concurrent.Callable<Integer> judged) throws Exception` | The common judge's exit, its console line kept out of this harness's log. |
| 374 | 9 | `private static Run run(Path folder, boolean second, boolean tally) throws Exception` | Starts the fixture as AllChecks starts a harness and returns its exit status and failing lines. |
| 385 | 1 | **type** `private record Judged(int exit, String output)` | What batch-check.sh --judge said and exited with. |
| 388 | 15 | `private static Judged judge(Path folder, String suiteText, Path record) throws Exception` | Runs the script on a saved suite log against a record, from the repository root, which is where the suite runs. |
| 405 | 3 | `private static String slashes(Path p)` | A path as a POSIX shell takes it on every system: forward slashes. |
| 410 | 6 | `private static String suiteLog(Run run, Set<String> known)` | A suite log as AllChecks -f would print it for this one failed harness: its report, a blank line, the summary. |

