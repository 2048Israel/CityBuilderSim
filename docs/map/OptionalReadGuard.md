# OptionalReadGuard.java - 855 lines · 40 methods · 6 constants · model

`ham/citybuildersim/OptionalReadGuard.java` - generated 2026-12-19 by CodeMap; line numbers are as of that run.

> Parse-only check of SAVE1's finite optional-input boundary, without loading model classes.

**Used by (1):** [SaveCompatibilityCheck](SaveCompatibilityCheck.md)

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 49 | `OptionalReadGuard.SOURCES` | `List.of("OptionalReads", "SavedHistory", "SaveConversions", "SavedTimeline", ...` |  |
| 52 | `OptionalReadGuard.GAME_INPUTS` | `Set.of("Game.historyInput", "Game.loadHistory", "Game.loadEarlierHistory", "G...` |  |
| 55 | `OptionalReadGuard.READERS` | `Set.of("GameFiles.fileHash", "SavePaths.canonical", "SavePaths.within", "Save...` | These are readers shared with required conservation. |
| 78 | `OptionalReadGuard.REQUIRED` | `Set.of("GameFiles.<init>", "GameFiles.scratch", "GameFiles.migrateLegacy", "G...` | Mutation roots classify their raw reads as required, not as optional-reader exemptions. |
| 102 | `OptionalReadGuard.FILE_READS` | `Set.of("newInputStream", "newBufferedReader", "newByteChannel", "readString",...` |  |
| 106 | `OptionalReadGuard.INPUT_CONSTRUCTORS` | `Set.of("FileInputStream", "FileReader", "RandomAccessFile")` |  |

## Fields (state)

| line | field | says |
|---:|---|---|
| 450 | `final SourcePositions positions` |  |
| 451 | `final Map<String, Method> methods` |  |
| 452 | `final Map<String, List<Method>> named` |  |
| 453 | `final Map<String, String> classes` |  |
| 454 | `final Map<String, String> parents` |  |
| 455 | `final Set<String> records` |  |
| 456 | `final Set<String> writerTasks` |  |
| 457 | `final Map<String, String> properties` |  |
| 458 | `final Set<String> optionalVisited` |  |
| 459 | `final List<String> errors` |  |
| 774 | `final Method method, root` |  |
| 775 | `final Set<String> visiting, visited` |  |

## Methods, in file order

| line | len | member | says |
|---:|---:|---|---|
| 47 | 809 | **type** `final class OptionalReadGuard` | Parse-only check of SAVE1's finite optional-input boundary, without loading model classes. |
| 48 | 1 | `private OptionalReadGuard()` |  |
| 108 | 18 | `private static boolean requiredInputEdge(Method caller, Method callee, Tree edge)` | Mixed publishers admit only these named current-output primitives; their other edges remain inventoried. |
| 126 | 5 | `private static boolean argument(Tree edge, int index, String identifier)` |  |
| 132 | 10 | `private static boolean requiredRawSite(Method method, Tree edge)` | The recording writer checks its required current metadata output, not an optional archive. |
| 142 | 4 | `private static boolean reader(Method method)` |  |
| 148 | 9 | `static void check(Path project) throws IOException` | Throws with the optional root and source edge; callers turn this into one normal harness assertion. |
| 158 | 200 | `private static void selfControls(Map<String, String> actual, Model model) throws IOException` |  |
| 360 | 16 | `private static void mixedInputControl(Map<String, String> actual, Model model, String sourceName, String key, int parameters, S...` | Actual mixed methods must reject new optional I/O even beside their admitted required edges. |
| 378 | 15 | `private static void strictIncomingControl(Map<String, String> actual, String sourceName, String name, String parameters, String...` | Required sinks remain guarded at every new optional incoming caller. |
| 394 | 18 | `private static Model parse(Map<String, String> sources) throws IOException` |  |
| 413 | 7 | **type** `private record Binding(String name, String type, ExpressionTree initializer, boolean element, Binding previ...` |  |
| 414 | 5 | `Binding find(String wanted)` _(in OptionalReadGuard.Binding)_ |  |
| 420 | 2 | **type** `private record Method(String id, String key, String owner, MethodTree tree, CompilationUnitTree unit, Map<T...` |  |
| 422 | 4 | `private static String type(Tree tree)` |  |
| 426 | 1 | `private static String rawType(String value)` |  |
| 427 | 1 | `private static String declared(Tree tree)` |  |
| 428 | 1 | `private static String simple(String value)` |  |
| 429 | 5 | `private static String elementType(String value)` |  |
| 434 | 14 | `private static List<String> typeArguments(String value)` |  |
| 449 | 406 | **type** `private static final class Model` |  |
| 460 | 126 | `Model(List<CompilationUnitTree> units, SourcePositions positions)` _(in OptionalReadGuard.Model)_ |  |
| 587 | 5 | `List<String> inspectOptional()` _(in OptionalReadGuard.Model)_ |  |
| 592 | 24 | `List<String> inspect()` _(in OptionalReadGuard.Model)_ |  |
| 618 | 19 | `Set<String> unguardedReadEffects()` _(in OptionalReadGuard.Model)_ | Finite monotone summaries: reads performed before a method establishes its own boundary. |
| 637 | 5 | `void follow(Method method, boolean guarded, Method root, Set<String> visiting, Set<String> visited)` _(in OptionalReadGuard.Model)_ |  |
| 642 | 6 | `void problem(Method root, Method at, Tree tree, String description)` _(in OptionalReadGuard.Model)_ |  |
| 648 | 4 | `Binding binding(Method method, Tree site, String name)` _(in OptionalReadGuard.Model)_ |  |
| 652 | 5 | `String owner(String expression, Method method, Tree site)` _(in OptionalReadGuard.Model)_ |  |
| 657 | 12 | `String internal(String declared, Method method)` _(in OptionalReadGuard.Model)_ |  |
| 669 | 6 | `String bindingType(Binding local, Method method)` _(in OptionalReadGuard.Model)_ |  |
| 675 | 71 | `String expressionType(ExpressionTree expression, Method method)` _(in OptionalReadGuard.Model)_ |  |
| 746 | 1 | `String receiver(ExpressionTree expression, Method method)` _(in OptionalReadGuard.Model)_ |  |
| 747 | 4 | `boolean generatedObject(String owner, String name, int arity)` _(in OptionalReadGuard.Model)_ |  |
| 751 | 22 | `List<Method> targets(MethodInvocationTree invocation, Method method)` _(in OptionalReadGuard.Model)_ |  |
| 773 | 81 | **type** `class Calls extends TreeScanner<Void, Boolean>` _(in OptionalReadGuard.Model)_ |  |
| 776 | 3 | `Calls(Method method, boolean guarded, Method root, Set<String> visiting, Set<String> visited)` _(in OptionalReadGuard.Model.Calls)_ |  |
| 779 | 3 | `void raw(Tree edge, String description, boolean guarded)` _(in OptionalReadGuard.Model.Calls)_ |  |
| 782 | 4 | `void call(Method callee, boolean guarded, Tree edge)` _(in OptionalReadGuard.Model.Calls)_ |  |
| 786 | 1 | `public Void visitClass(ClassTree tree, Boolean guarded)` _(in OptionalReadGuard.Model.Calls)_ |  |
| 787 | 4 | `public Void visitVariable(VariableTree tree, Boolean guarded)` _(in OptionalReadGuard.Model.Calls)_ |  |
| 791 | 6 | `void argument(ExpressionTree expression, boolean guarded)` _(in OptionalReadGuard.Model.Calls)_ |  |
| 797 | 37 | `public Void visitMethodInvocation(MethodInvocationTree tree, Boolean guarded)` _(in OptionalReadGuard.Model.Calls)_ |  |
| 834 | 8 | `public Void visitNewClass(NewClassTree tree, Boolean guarded)` _(in OptionalReadGuard.Model.Calls)_ |  |
| 842 | 11 | `public Void visitMemberReference(MemberReferenceTree tree, Boolean guarded)` _(in OptionalReadGuard.Model.Calls)_ |  |

