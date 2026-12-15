# MoneyRules.java - 452 lines · 43 methods · 11 constants · model

`ham/citybuildersim/MoneyRules.java` - generated 2026-12-15 by CodeMap; line numbers are as of that run.

> Source checks for MKT1: a fixed unit in a caption, dial or cash comparison outlived the reform.

**Used by (1):** [MoneyWordsCheck](MoneyWordsCheck.md)

## Enum constants

| line | constant | says |
|---:|---|---|
| 28 | `MoneyRules.Rule.FORMAT` |  |
| 28 | `MoneyRules.Rule.STEP_OR_FLOOR` |  |
| 28 | `MoneyRules.Rule.TOLERANCE` |  |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 32 | `MoneyRules.ROOT` | `Path.of("src/main/java/ham/citybuildersim")` |  |
| 33 | `MoneyRules.MONEY` | `Pattern.compile("\\b(?:money\|cash\|dollars?\|thousands\|price\|cost\|amount\|invoic...` |  |
| 35 | `MoneyRules.OTHER` | `Pattern.compile("\\b(?:usd\|us\|foreign\|abroad\|world\|real\|share\|ratio\|scale\|rat...` |  |
| 37 | `MoneyRules.DIAL` | `Pattern.compile("\\b(?:step\|floor\|preset\|minimum\|threshold)\\b")` |  |
| 38 | `MoneyRules.DIAL_MONEY` | `Pattern.compile("\\b(?:issue\|rollover\|buyback\|fund)\\b")` |  |
| 39 | `MoneyRules.ANCHOR` | `Pattern.compile("[A-Z][A-Z0-9_]+")` |  |
| 40 | `MoneyRules.LOCAL_MARK` | `Pattern.compile("(?<![A-Za-z])(?:D?\\$\|\\p{Sc}\|kr\\b)\\s*(?=\\d\|%\\S)\|\\d\\s*...` |  |
| 42 | `MoneyRules.FIELDS` | `Pattern.compile("%(?:\\d+\\$)?[-#+ 0,(<]*\\d*(?:\\.\\d+)?([a-zA-Z%])" + "(%%\|...` |  |
| 44 | `MoneyRules.LOCAL_FORMATS` | `Set.of("money", "moneyFull", "tightMoney", "unitPrice", "cash", "signed", "si...` |  |
| 46 | `MoneyRules.ROUND` | `Set.of("round", "rint", "floor", "ceil")` |  |
| 273 | `MoneyRules.COMPARISONS` | `EnumSet.of(Tree.Kind.LESS_THAN, Tree.Kind.LESS_THAN_EQUAL, Tree.Kind.GREATER_...` |  |

## Fields (state)

| line | field | says |
|---:|---|---|
| 95 | `private final CompilationUnitTree source` |  |
| 96 | `private final Trees trees` |  |
| 97 | `private final List<Finding> findings` |  |
| 98 | `private final String file` |  |
| 99 | `private final boolean ui` |  |
| 100 | `private final Set<String> epsilonNames` |  |

## Methods, in file order

| line | len | member | says |
|---:|---:|---|---|
| 27 | 426 | **type** `final class MoneyRules` | Source checks for MKT1: a fixed unit in a caption, dial or cash comparison outlived the reform. |
| 28 | 1 | **type** `enum Rule` |  |
| 30 | 1 | **type** `record Finding(Rule rule, String file, long line, String message)` |  |
| 48 | 1 | `private MoneyRules()` |  |
| 50 | 12 | `static List<Finding> production() throws IOException` |  |
| 63 | 5 | `private static boolean productionFile(Path path)` |  |
| 70 | 8 | `static List<Finding> mutation(String member, boolean ui) throws IOException` | Each old bypass is reintroduced alone, so another rule cannot make the fixture pass. |
| 79 | 14 | `private static List<Finding> scan(Iterable<? extends JavaFileObject> sources) throws IOException` |  |
| 94 | 178 | **type** `private static final class Audit extends TreePathScanner<Void, Void>` |  |
| 102 | 8 | `Audit(CompilationUnitTree source, Trees trees, List<Finding> findings)` _(in MoneyRules.Audit)_ |  |
| 111 | 7 | `public Void visitClass(ClassTree type, Void unused)` _(in MoneyRules.Audit)_ |  |
| 119 | 4 | `private void flag(Rule rule, Tree tree, String message)` _(in MoneyRules.Audit)_ |  |
| 124 | 37 | `public Void visitMethodInvocation(MethodInvocationTree call, Void unused)` _(in MoneyRules.Audit)_ |  |
| 162 | 8 | `public Void visitReturn(ReturnTree value, Void unused)` _(in MoneyRules.Audit)_ |  |
| 171 | 6 | `private String methodName()` _(in MoneyRules.Audit)_ |  |
| 178 | 11 | `public Void visitNewClass(NewClassTree call, Void unused)` _(in MoneyRules.Audit)_ |  |
| 190 | 11 | `private boolean permittedWrite(String method, ExpressionTree arg)` _(in MoneyRules.Audit)_ |  |
| 202 | 7 | `public Void visitMemberReference(MemberReferenceTree ref, Void unused)` _(in MoneyRules.Audit)_ |  |
| 210 | 11 | `private boolean foreignFigure()` _(in MoneyRules.Audit)_ |  |
| 222 | 8 | `public Void visitLiteral(LiteralTree literal, Void unused)` _(in MoneyRules.Audit)_ |  |
| 231 | 13 | `public Void visitBinary(BinaryTree binary, Void unused)` _(in MoneyRules.Audit)_ |  |
| 245 | 4 | `public Void visitIdentifier(IdentifierTree id, Void unused)` _(in MoneyRules.Audit)_ |  |
| 250 | 4 | `public Void visitMemberSelect(MemberSelectTree select, Void unused)` _(in MoneyRules.Audit)_ |  |
| 255 | 16 | `private void floor(ExpressionTree reference, String name)` _(in MoneyRules.Audit)_ |  |
| 276 | 3 | `private static String words(String name)` |  |
| 280 | 5 | `private static boolean dialName(String name)` |  |
| 286 | 3 | `private static String lastName(String select)` |  |
| 290 | 3 | `private static boolean factory(String select, String name)` |  |
| 294 | 3 | `private static boolean unit(ExpressionTree tree)` |  |
| 298 | 3 | `private static boolean isUnitConversion(String select)` |  |
| 302 | 7 | `private static boolean foundingArgument(MethodInvocationTree call, Tree child)` |  |
| 310 | 3 | `private static boolean money(ExpressionTree tree)` |  |
| 314 | 14 | `private static boolean money(ExpressionTree tree, boolean comparison)` |  |
| 330 | 12 | `private static boolean any(ExpressionTree tree, Predicate<ExpressionTree> match)` | Inspect numeric expressions without interpreting all arguments of a nested call as its result. |
| 343 | 5 | `private static boolean rounded(ExpressionTree tree)` |  |
| 349 | 3 | `private static boolean wholeDollars(ExpressionTree tree)` |  |
| 353 | 6 | `private static boolean localSign(ExpressionTree tree)` |  |
| 360 | 5 | `private static boolean bareNumber(ExpressionTree tree)` |  |
| 366 | 22 | `private static boolean rawNumericFormat(MethodInvocationTree call, String select, List<? extends ExpressionTree> args)` |  |
| 389 | 8 | `private static boolean rawMoney(ExpressionTree tree)` |  |
| 398 | 4 | `private static boolean toDollars(ExpressionTree tree)` |  |
| 403 | 10 | `private static boolean moneyReading(TreePath grid)` |  |
| 414 | 6 | `private static boolean readsMoney(ExpressionTree arg)` |  |
| 421 | 3 | `private static boolean epsilonLiteral(LiteralTree l)` |  |
| 425 | 4 | `private static boolean positiveLiteral(ExpressionTree tree)` |  |
| 430 | 5 | `private static boolean fixedFloor(ExpressionTree scale)` |  |
| 436 | 16 | `private static boolean absoluteEpsilon(ExpressionTree tree, Set<String> constants)` |  |

