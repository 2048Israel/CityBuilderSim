# SaveInputsCheck.java - 435 lines · 20 methods · 1 constants · harnesses

`ham/citybuildersim/SaveInputsCheck.java` - generated 2026-12-15 by CodeMap; line numbers are as of that run.

> Generated save-input coverage and genuine player paths through unavailable optional files.

**Uses:** [SaveInputs](SaveInputs.md) (40), [SaveCompatibilityCheck](SaveCompatibilityCheck.md) (7), [GameFiles](GameFiles.md) (6), [OptionalReadGuard](OptionalReadGuard.md) (4), [TempDirs](TempDirs.md) (4), [Observation](Observation.md) (3), [Game](Game.md) (3), [SaveWriter](SaveWriter.md) (2), [OptionalReads](OptionalReads.md) (2)

**Used by (1):** [SaveCompatibilityCheck](SaveCompatibilityCheck.md)

## Enum constants

| line | constant | says |
|---:|---|---|
| 25 | `SaveInputsCheck.Fault.MISSING` |  |
| 25 | `SaveInputsCheck.Fault.DANGLING` |  |
| 25 | `SaveInputsCheck.Fault.EXTERNAL_ONEDRIVE` |  |
| 25 | `SaveInputsCheck.Fault.EXTERNAL_OTHER_DRIVE` |  |
| 25 | `SaveInputsCheck.Fault.DISCONNECTED` |  |
| 25 | `SaveInputsCheck.Fault.NONNUMERIC` |  |
| 25 | `SaveInputsCheck.Fault.NULL` |  |
| 25 | `SaveInputsCheck.Fault.TRUNCATED` |  |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 20 | `SaveInputsCheck.CORPUS_ACTION` | `new ThreadLocal<>()` |  |

## Fields (state)

| line | field | says |
|---:|---|---|
| 18 | `private static int fails, cells` |  |
| 30 | `final SaveInputs.Input input` |  |
| 31 | `final Set<SaveInputs.Site> sites` |  |
| 32 | `final Set<SaveInputs.Site> callers` |  |
| 33 | `final Set<String> operations` |  |
| 34 | `final Set<String> purposes` |  |
| 35 | `final Set<OwnerAction> actions` |  |
| 36 | `final Location location` |  |
| 37 | `final int rank` |  |
| 38 | `byte[] bytes` |  |
| 39 | `boolean existed, requiredOverlap` |  |
| 295 | `final Path path, held` |  |
| 296 | `final boolean existed` |  |
| 297 | `Path external` |  |
| 298 | `String drive` |  |
| 299 | `boolean closed` |  |

## Methods, in file order

| line | len | member | says |
|---:|---:|---|---|
| 16 | 420 | **type** `public final class SaveInputsCheck` | Generated save-input coverage and genuine player paths through unavailable optional files. |
| 17 | 1 | `private SaveInputsCheck()` |  |
| 19 | 1 | **type** `interface OwnerAction` |  |
| 19 | 1 | `void run(GameFiles files) throws Exception` _(in SaveInputsCheck.OwnerAction)_ |  |
| 21 | 4 | `static void corpusAction(OwnerAction action, GameFiles files) throws Exception` |  |
| 25 | 1 | **type** `private enum Fault` |  |
| 26 | 1 | **type** `private record Key(String address, String shape)` |  |
| 27 | 1 | **type** `private record Observation(SaveInputs.Site site, SaveInputs.Role role, String purpose, List<SaveInputs.Site...` |  |
| 28 | 1 | **type** `private record Location(GameFiles owner, Path relative, boolean legacy)` |  |
| 29 | 13 | **type** `private static final class Operand` |  |
| 40 | 1 | `Operand(SaveInputs.Input input, Location location, int rank)` _(in SaveInputsCheck.Operand)_ |  |
| 43 | 1 | `public static void main(String[] args) throws Exception` |  |
| 45 | 123 | `static boolean checks()` |  |
| 168 | 4 | `private static void check(String label, boolean passed)` |  |
| 172 | 10 | `private static void requiredScopeControls() throws IOException` |  |
| 182 | 10 | `private static void coverageControl(List<SaveInputs.Input> observed, OptionalReadGuard.Coverage coverage) throws IOException` |  |
| 192 | 23 | `private static Location locate(Path path) throws IOException` |  |
| 215 | 78 | `private static void cell(SaveWriter.Job seed, Key key, Operand operand, Fault fault, Path runRoot, List<String> table) throws E...` |  |
| 294 | 77 | **type** `private static final class Obstruction implements AutoCloseable` | Move the real entry aside, install the OS condition, restore that identical entry after parsing. |
| 300 | 62 | `Obstruction(Path path, Fault fault, Path runRoot) throws IOException` _(in SaveInputsCheck.Obstruction)_ |  |
| 362 | 8 | `public void close() throws IOException` _(in SaveInputsCheck.Obstruction)_ |  |
| 371 | 16 | `private static byte[] damaged(byte[] original, Fault fault) throws IOException` |  |
| 387 | 11 | `private static boolean replaceNumber(JsonElement json, JsonElement replacement)` |  |
| 398 | 1 | `private static boolean windows()` |  |
| 399 | 7 | `private static void alias(Path path, Path target, boolean directory) throws IOException` |  |
| 406 | 13 | `private static void command(String...arguments) throws IOException` |  |
| 419 | 10 | `private static void copyTree(Path source, Path target) throws IOException` |  |
| 429 | 6 | `private static void deleteTree(Path target) throws IOException` |  |

