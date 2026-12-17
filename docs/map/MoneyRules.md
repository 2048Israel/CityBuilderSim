# MoneyRules.java - 878 lines · 70 methods · 19 constants · model

`ham/citybuildersim/MoneyRules.java` - generated 2026-12-17 by CodeMap; line numbers are as of that run.

> Source checks for MKT1: a fixed unit in a caption, dial or cash comparison outlived the reform.

**Used by (1):** [MoneyWordsCheck](MoneyWordsCheck.md)

## Enum constants

| line | constant | says |
|---:|---|---|
| 31 | `MoneyRules.Rule.FORMAT` |  |
| 31 | `MoneyRules.Rule.STEP_OR_FLOOR` |  |
| 31 | `MoneyRules.Rule.TOLERANCE` |  |
| 719 | `MoneyRules.Dimension.UNKNOWN` |  |
| 719 | `MoneyRules.Dimension.SCALAR` |  |
| 719 | `MoneyRules.Dimension.LOCAL` |  |
| 719 | `MoneyRules.Dimension.NONLOCAL` |  |
| 719 | `MoneyRules.Dimension.UNIT` |  |
| 719 | `MoneyRules.Dimension.TEXT` |  |
| 719 | `MoneyRules.Dimension.DISPLAY_SCALE` |  |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 35 | `MoneyRules.ROOT` | `Path.of("src/main/java/ham/citybuildersim")` |  |
| 36 | `MoneyRules.MONEY` | `Pattern.compile("\\b(?:money\|cash\|dollars?\|thousands\|price\|cost\|amount\|invoic...` |  |
| 38 | `MoneyRules.OTHER` | `Pattern.compile("\\b(?:usd\|us\|foreign\|abroad\|world\|real\|share\|ratio\|scale\|rat...` |  |
| 40 | `MoneyRules.DIAL` | `Pattern.compile("\\b(?:step\|floor\|preset\|minimum\|threshold)\\b")` |  |
| 41 | `MoneyRules.DIAL_MONEY` | `Pattern.compile("\\b(?:issue\|rollover\|buyback\|fund)\\b")` |  |
| 42 | `MoneyRules.ANCHOR` | `Pattern.compile("[A-Z][A-Z0-9_]+")` |  |
| 43 | `MoneyRules.LOCAL_MARK` | `Pattern.compile("(?<![A-Za-z])(?:D?\\$\|\\p{Sc}\|kr\\b)\\s*(?=\\d\|%\\S)\|\\d\\s*...` |  |
| 45 | `MoneyRules.FIELDS` | `Pattern.compile("%(?:\\d+\\$)?[-#+ 0,(<]*\\d*(?:\\.\\d+)?([a-zA-Z%])" + "(%%\|...` |  |
| 47 | `MoneyRules.LOCAL_FORMATS` | `Set.of("money", "moneyFull", "tightMoney", "unitPrice", "cash", "signed", "si...` |  |
| 49 | `MoneyRules.FOREIGN` | `Pattern.compile("\\b(?:usd\|us\|foreign\|abroad\|world\|real\|founding)\\b")` |  |
| 50 | `MoneyRules.DIMENSIONLESS` | `Pattern.compile("\\b(?:ratio\|scale\|rate\|pct\|percent\|fraction\|multiple\|spread\|...` |  |
| 52 | `MoneyRules.LOCAL` | `Pattern.compile("\\b(?:money\|cash\|dollars?\|thousands\|price\|costs?\|invoices?\|f...` |  |
| 55 | `MoneyRules.FIXED_ROUND` | `Set.of("cents", "round1", "round2", "round3", "round4", "roundCents", "roundT...` |  |
| 57 | `MoneyRules.NATIVE_MONEY` | `Set.of("amountInLocal", "acbHeld", "foldAt", "fromDollars", "getCash", "gover...` |  |
| 61 | `MoneyRules.RELATIVE_RESULTS` | `Set.of("cashCovers", "cashShareLeftOff", "costOfFunds", "goldShareOfTreasury"...` |  |
| 64 | `MoneyRules.VALUE` | `Pattern.compile("\\b(?:book\|market\|appraised\|assessed\|housing\|house\|home\|buil...` |  |
| 65 | `MoneyRules.ROUND` | `Set.of("round", "rint", "floor", "ceil")` |  |
| 548 | `MoneyRules.COMPARISONS` | `EnumSet.of(Tree.Kind.LESS_THAN, Tree.Kind.LESS_THAN_EQUAL, Tree.Kind.GREATER_...` |  |
| 723 | `MoneyRules.Numeric.UNKNOWN` | `new Numeric(Dimension.UNKNOWN, null)` |  |

## Fields (state)

| line | field | says |
|---:|---|---|
| 121 | `private final CompilationUnitTree source` |  |
| 122 | `private final Trees trees` |  |
| 123 | `private final List<Finding> findings` |  |
| 124 | `private final String file` |  |
| 125 | `private final boolean ui` |  |
| 126 | `private final NumericNames names` |  |
| 127 | `private final Deque<String> types` |  |
| 128 | `private final Deque<Map<String, Binding>> scope` |  |
| 770 | `private final Map<String, Dimension> dimensions` |  |
| 771 | `private final Map<String, Map<String, VariableTree>> constants` |  |
| 772 | `private final Map<String, Map<String, Dimension>> fields` |  |
| 773 | `private final Map<String, Map<String, Dimension>> methods` |  |
| 774 | `private final Map<String, Dimension> commonReturns` |  |

## Methods, in file order

| line | len | member | says |
|---:|---:|---|---|
| 30 | 849 | **type** `final class MoneyRules` | Source checks for MKT1: a fixed unit in a caption, dial or cash comparison outlived the reform. |
| 31 | 1 | **type** `enum Rule` |  |
| 33 | 1 | **type** `record Finding(Rule rule, String file, long line, String message)` |  |
| 67 | 1 | `private MoneyRules()` |  |
| 69 | 12 | `static List<Finding> production() throws IOException` |  |
| 82 | 8 | `private static boolean productionFile(Path path)` |  |
| 92 | 8 | `static List<Finding> mutation(String member, boolean ui) throws IOException` | Each old bypass is reintroduced alone, so another rule cannot make the fixture pass. |
| 101 | 18 | `private static List<Finding> scan(Iterable<? extends JavaFileObject> sources) throws IOException` |  |
| 120 | 427 | **type** `private static final class Audit extends TreePathScanner<Void, Void>` |  |
| 130 | 9 | `Audit(CompilationUnitTree source, Trees trees, List<Finding> findings, NumericNames names)` _(in MoneyRules.Audit)_ |  |
| 140 | 8 | `public Void visitClass(ClassTree type, Void unused)` _(in MoneyRules.Audit)_ |  |
| 149 | 6 | `public Void visitMethod(MethodTree method, Void unused)` _(in MoneyRules.Audit)_ |  |
| 156 | 6 | `public Void visitBlock(BlockTree block, Void unused)` _(in MoneyRules.Audit)_ |  |
| 163 | 26 | `public Void visitVariable(VariableTree variable, Void unused)` _(in MoneyRules.Audit)_ |  |
| 190 | 5 | `public Void visitAssignment(AssignmentTree assignment, Void unused)` _(in MoneyRules.Audit)_ |  |
| 196 | 14 | `private void reassign(IdentifierTree id, Numeric value)` _(in MoneyRules.Audit)_ |  |
| 211 | 7 | `private Binding binding(String name)` _(in MoneyRules.Audit)_ |  |
| 219 | 4 | `private String ownerType(String owner)` _(in MoneyRules.Audit)_ |  |
| 224 | 4 | `private void flag(Rule rule, Tree tree, String message)` _(in MoneyRules.Audit)_ |  |
| 229 | 51 | `public Void visitMethodInvocation(MethodInvocationTree call, Void unused)` _(in MoneyRules.Audit)_ |  |
| 281 | 8 | `public Void visitReturn(ReturnTree value, Void unused)` _(in MoneyRules.Audit)_ |  |
| 290 | 6 | `private String methodName()` _(in MoneyRules.Audit)_ |  |
| 297 | 11 | `public Void visitNewClass(NewClassTree call, Void unused)` _(in MoneyRules.Audit)_ |  |
| 309 | 11 | `private boolean permittedWrite(String method, ExpressionTree arg)` _(in MoneyRules.Audit)_ |  |
| 321 | 7 | `public Void visitMemberReference(MemberReferenceTree ref, Void unused)` _(in MoneyRules.Audit)_ |  |
| 329 | 11 | `private boolean foreignFigure()` _(in MoneyRules.Audit)_ |  |
| 341 | 8 | `public Void visitLiteral(LiteralTree literal, Void unused)` _(in MoneyRules.Audit)_ |  |
| 350 | 11 | `public Void visitBinary(BinaryTree binary, Void unused)` _(in MoneyRules.Audit)_ |  |
| 362 | 8 | `public Void visitCompoundAssignment(CompoundAssignmentTree assignment, Void unused)` _(in MoneyRules.Audit)_ |  |
| 371 | 6 | `private void fixedAgainstMoney(Tree site, Numeric left, Numeric right)` _(in MoneyRules.Audit)_ |  |
| 379 | 4 | `private boolean displayPrecision()` _(in MoneyRules.Audit)_ | These are the terminal formatters. |
| 384 | 25 | `private Dimension declaredDimension(String name)` _(in MoneyRules.Audit)_ |  |
| 410 | 21 | `private Numeric numeric(ExpressionTree tree)` _(in MoneyRules.Audit)_ |  |
| 432 | 15 | `private Numeric nameValue(String owner, String name)` _(in MoneyRules.Audit)_ |  |
| 448 | 60 | `private Numeric numericCall(MethodInvocationTree call)` _(in MoneyRules.Audit)_ |  |
| 509 | 10 | `private boolean fixedRound(MethodInvocationTree call, String name)` _(in MoneyRules.Audit)_ |  |
| 520 | 4 | `public Void visitIdentifier(IdentifierTree id, Void unused)` _(in MoneyRules.Audit)_ |  |
| 525 | 4 | `public Void visitMemberSelect(MemberSelectTree select, Void unused)` _(in MoneyRules.Audit)_ |  |
| 530 | 16 | `private void floor(ExpressionTree reference, String name)` _(in MoneyRules.Audit)_ |  |
| 551 | 3 | `private static String words(String name)` |  |
| 555 | 5 | `private static boolean dialName(String name)` |  |
| 561 | 3 | `private static String lastName(String select)` |  |
| 565 | 3 | `private static boolean factory(String select, String name)` |  |
| 569 | 3 | `private static boolean unit(ExpressionTree tree)` |  |
| 573 | 3 | `private static boolean isUnitConversion(String select)` |  |
| 577 | 7 | `private static boolean foundingArgument(MethodInvocationTree call, Tree child)` |  |
| 585 | 12 | `private static boolean money(ExpressionTree tree)` |  |
| 599 | 12 | `private static boolean any(ExpressionTree tree, Predicate<ExpressionTree> match)` | Inspect numeric expressions without interpreting all arguments of a nested call as its result. |
| 612 | 5 | `private static boolean rounded(ExpressionTree tree)` |  |
| 618 | 3 | `private static boolean wholeDollars(ExpressionTree tree)` |  |
| 622 | 6 | `private static boolean localSign(ExpressionTree tree)` |  |
| 629 | 5 | `private static boolean bareNumber(ExpressionTree tree)` |  |
| 635 | 22 | `private static boolean rawNumericFormat(MethodInvocationTree call, String select, List<? extends ExpressionTree> args)` |  |
| 658 | 8 | `private static boolean rawMoney(ExpressionTree tree)` |  |
| 667 | 4 | `private static boolean toDollars(ExpressionTree tree)` |  |
| 672 | 10 | `private static boolean moneyReading(TreePath grid)` |  |
| 683 | 6 | `private static boolean readsMoney(ExpressionTree arg)` |  |
| 690 | 4 | `private static boolean positiveLiteral(ExpressionTree tree)` |  |
| 695 | 4 | `private static String callName(MethodInvocationTree call)` |  |
| 700 | 5 | `private static boolean isMath(MethodInvocationTree call)` |  |
| 706 | 12 | `private static Dimension declaredType(Tree tree)` |  |
| 719 | 1 | **type** `private enum Dimension` |  |
| 720 | 1 | **type** `private record Binding(Numeric numeric, String type, boolean immutable)` |  |
| 722 | 45 | **type** `private record Numeric(Dimension dimension, Double fixed)` |  |
| 725 | 3 | `boolean nonzeroFixed()` _(in MoneyRules.Numeric)_ |  |
| 729 | 5 | `Numeric unary(Tree.Kind operation)` _(in MoneyRules.Numeric)_ |  |
| 735 | 5 | `Numeric merge(Numeric other)` _(in MoneyRules.Numeric)_ |  |
| 741 | 25 | `Numeric combine(Tree.Kind operation, Numeric other)` _(in MoneyRules.Numeric)_ |  |
| 769 | 98 | **type** `private static final class NumericNames` | Names and simple numeric constants from the parsed declarations. |
| 776 | 12 | `Dimension dimension(String name)` _(in MoneyRules.NumericNames)_ |  |
| 789 | 24 | `void index(ClassTree type)` _(in MoneyRules.NumericNames)_ |  |
| 814 | 3 | `private static Dimension sameType(Dimension left, Dimension right)` _(in MoneyRules.NumericNames)_ |  |
| 818 | 3 | `Dimension fieldType(String owner, String name)` _(in MoneyRules.NumericNames)_ |  |
| 822 | 10 | `Dimension methodType(String owner, String name, Deque<String> types)` _(in MoneyRules.NumericNames)_ |  |
| 833 | 8 | `Double constant(String owner, String name, Deque<String> types)` _(in MoneyRules.NumericNames)_ |  |
| 842 | 4 | `private Double constant(String type, String name, int depth)` _(in MoneyRules.NumericNames)_ |  |
| 847 | 19 | `private Double constantExpression(String type, ExpressionTree tree, int depth)` _(in MoneyRules.NumericNames)_ |  |
| 868 | 10 | `private static Double constantOperation(Tree.Kind operation, double left, double right)` |  |

