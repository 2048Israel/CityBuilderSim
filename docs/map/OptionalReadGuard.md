# OptionalReadGuard.java - 539 lines · 45 methods · 6 constants · model

`ham/citybuildersim/OptionalReadGuard.java` - generated 2026-12-15 by CodeMap; line numbers are as of that run.

> Compiled input inventory. WHY (SAVE1 R20): source lists missed the running program's readers.

**Uses:** [SaveInputs](SaveInputs.md) (51)

**Used by (2):** [SaveCompatibilityCheck](SaveCompatibilityCheck.md), [SaveInputsCheck](SaveInputsCheck.md)

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 26 | `OptionalReadGuard.PACKAGE` | `"ham/citybuildersim/"` |  |
| 27 | `OptionalReadGuard.ADAPTER` | `PACKAGE + "SaveInputs", PATHS = PACKAGE + "SavePaths"` |  |
| 28 | `OptionalReadGuard.PRIMITIVE` | `"L" + ADAPTER + "$Primitive;", FILES = "java/nio/file/Files"` |  |
| 29 | `OptionalReadGuard.FILE_INPUTS` | `Set.of("newInputStream", "newBufferedReader", "newByteChannel", "readString",...` |  |
| 34 | `OptionalReadGuard.PATH_COMPARISONS` | `Set.of("equals", "startsWith", "endsWith", "compareTo", "relativize", "normal...` |  |
| 36 | `OptionalReadGuard.FILE_STATS` | `Set.of("exists", "isFile", "isDirectory", "canRead", "canWrite", "canExecute"...` |  |

## Fields (state)

| line | field | says |
|---:|---|---|
| 350 | `final byte[] bytes` |  |
| 351 | `final Object[] pool` |  |
| 352 | `final int[] tags` |  |
| 353 | `final int poolEnd` |  |
| 354 | `final String name` |  |
| 355 | `final Set<String> parents` |  |
| 356 | `final List<Method> methods` |  |
| 357 | `final List<int[]> bootstraps` |  |
| 499 | `final byte[] bytes` |  |
| 499 | `int position` |  |

## Methods, in file order

| line | len | member | says |
|---:|---:|---|---|
| 24 | 516 | **type** `final class OptionalReadGuard` | Compiled input inventory. |
| 25 | 1 | `private OptionalReadGuard()` |  |
| 39 | 2 | **type** `record InputSite(SaveInputs.Site site, String operation, String targetDescriptor, boolean methodHandle, Set...` |  |
| 41 | 1 | **type** `record MatrixRow(SaveInputs.Site site, String operation, Path path, SaveInputs.Role role, String purpose)` |  |
| 42 | 1 | **type** `record Coverage(List<InputSite> sites, Set<SaveInputs.Site> optionalCallers, List<String> gaps)` |  |
| 43 | 1 | **type** `private record Ref(String owner, String name, String descriptor)` |  |
| 44 | 1 | **type** `private record Method(String name, String descriptor, int codeOffset, byte[] code, int handlers, Set<String...` |  |
| 45 | 3 | **type** `private record Edge(Unit unit, Method method, int bci, int opcode, Ref target, boolean handle)` |  |
| 46 | 1 | `SaveInputs.Site site()` _(in OptionalReadGuard.Edge)_ |  |
| 48 | 1 | **type** `private record Inventory(List<Edge> edges, List<InputSite> sites, List<String> violations)` |  |
| 49 | 6 | `static void check(Path ignoredProject) throws IOException` |  |
| 55 | 1 | `static List<InputSite> catalog() throws IOException` |  |
| 57 | 7 | `static List<MatrixRow> matrix(Collection<SaveInputs.Input> observed) throws IOException` | Exact paths come from actual operations, never a second list of fixture filenames. |
| 64 | 27 | `static Coverage coverage(Collection<SaveInputs.Input> observed) throws IOException` |  |
| 91 | 4 | `static void requireCoverage(Collection<SaveInputs.Input> observed) throws IOException` |  |
| 95 | 3 | `private static void requireClean(Inventory inventory) throws IOException` |  |
| 98 | 4 | `private static String limited(Collection<?> values)` |  |
| 102 | 26 | `private static Map<String, byte[]> runtimeClasses() throws IOException` |  |
| 129 | 7 | `private static boolean production(String name)` | Harness naming follows the packaging convention; no game reader is exempt by save affinity. |
| 136 | 1 | `private static boolean boundary(String name, String owner)` |  |
| 137 | 23 | `private static Inventory inspect(Map<String, byte[]> bytes) throws IOException` |  |
| 161 | 29 | `private static void capabilityFactories(List<Edge> edges, List<String> violations)` | These mint exact required operands; this list grants no reader or optional-input exemption. |
| 191 | 95 | `private static Coverage classified(Inventory inventory) throws IOException` | Roles flow from the compiled callback supplied to a boundary, including otherwise unexecuted readers. |
| 286 | 7 | `private static boolean subtype(String candidate, String owner, Map<String, Unit> units, Set<String> seen)` |  |
| 293 | 13 | `private static SaveInputs.Role boundaryRole(Edge edge) throws IOException` |  |
| 306 | 20 | `private static String forbidden(Ref target, String caller, Method method, boolean primitive)` |  |
| 327 | 8 | `private static void mutationControls(Map<String, byte[]> original, Inventory inventory) throws IOException` | Redirect three independent real invokestatic sites; descriptors preserve the verifier's stack shape. |
| 335 | 6 | `private static Edge controlEdge(Inventory inventory, Set<String> names, boolean containment) throws IOException` |  |
| 341 | 7 | `private static void mutation(Map<String, byte[]> original, Edge edge, Ref replacement, String label) throws IOException` |  |
| 349 | 149 | **type** `private static final class Unit` | Small class-file reader retaining code offsets and BootstrapMethods, without a compiler or ASM. |
| 358 | 51 | `Unit(byte[] bytes) throws IOException` _(in OptionalReadGuard.Unit)_ |  |
| 409 | 5 | `private static String modifiedUtf(byte[] bytes, int start, int length) throws IOException` _(in OptionalReadGuard.Unit)_ |  |
| 414 | 1 | `private String utf(int index)` _(in OptionalReadGuard.Unit)_ |  |
| 416 | 13 | `private boolean observedPrimitive(Method method) throws IOException` _(in OptionalReadGuard.Unit)_ | A primitive's first call must be its observer, with no branch or exception-handler bypass. |
| 429 | 1 | `private String className(int index)` _(in OptionalReadGuard.Unit)_ |  |
| 430 | 4 | `private Ref ref(int index)` _(in OptionalReadGuard.Unit)_ |  |
| 434 | 3 | `private void skipAttributes(Cursor in) throws IOException` _(in OptionalReadGuard.Unit)_ |  |
| 437 | 4 | `private void annotation(Cursor in, Set<String> annotations) throws IOException` _(in OptionalReadGuard.Unit)_ |  |
| 441 | 9 | `private void element(Cursor in) throws IOException` _(in OptionalReadGuard.Unit)_ |  |
| 450 | 18 | `List<Edge> edges(Method method) throws IOException` _(in OptionalReadGuard.Unit)_ |  |
| 468 | 4 | `private void handles(int bootstrap, Method method, int bci, int opcode, List<Edge> result, Set<Integer> seen) throws IOException` _(in OptionalReadGuard.Unit)_ |  |
| 472 | 7 | `private void constantHandle(int constant, Method method, int bci, int opcode, List<Edge> result, Set<Integer> seen) throws IOEx...` _(in OptionalReadGuard.Unit)_ |  |
| 479 | 18 | `byte[] redirect(Edge edge, Ref target) throws IOException` _(in OptionalReadGuard.Unit)_ |  |
| 498 | 11 | **type** `private static final class Cursor` |  |
| 500 | 1 | `Cursor(byte[] bytes)` _(in OptionalReadGuard.Cursor)_ |  |
| 501 | 1 | `int u1() throws IOException` _(in OptionalReadGuard.Cursor)_ |  |
| 502 | 1 | `int u2() throws IOException` _(in OptionalReadGuard.Cursor)_ |  |
| 503 | 1 | `int i4() throws IOException` _(in OptionalReadGuard.Cursor)_ |  |
| 504 | 1 | `void check(int length) throws IOException` _(in OptionalReadGuard.Cursor)_ |  |
| 505 | 1 | `void skip(int length) throws IOException` _(in OptionalReadGuard.Cursor)_ |  |
| 506 | 1 | `int end(int length) throws IOException` _(in OptionalReadGuard.Cursor)_ |  |
| 507 | 1 | `byte[] bytes(int length) throws IOException` _(in OptionalReadGuard.Cursor)_ |  |
| 509 | 1 | `private static int u2(byte[] code, int index)` |  |
| 510 | 1 | `private static int i4(byte[] code, int index)` |  |
| 511 | 28 | `private static int instructionLength(byte[] code, int bci) throws IOException` |  |

