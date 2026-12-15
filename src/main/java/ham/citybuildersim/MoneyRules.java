package ham.citybuildersim;

import com.sun.source.tree.*;
import com.sun.source.util.JavacTask;
import com.sun.source.util.TreePath;
import com.sun.source.util.TreePathScanner;
import com.sun.source.util.Trees;
import java.io.IOException;
import java.net.URI;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.EnumSet;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.function.Predicate;
import java.util.regex.Pattern;
import javax.tools.Diagnostic;
import javax.tools.DiagnosticCollector;
import javax.tools.JavaFileObject;
import javax.tools.SimpleJavaFileObject;
import javax.tools.ToolProvider;

/** Source checks for MKT1: a fixed unit in a caption, dial or cash comparison outlived the reform. */
final class MoneyRules {
    enum Rule { FORMAT, STEP_OR_FLOOR, TOLERANCE }

    record Finding(Rule rule, String file, long line, String message) { }

    private static final Path ROOT = Path.of("src/main/java/ham/citybuildersim");
    private static final Pattern MONEY = Pattern.compile(
            "\\b(?:money|cash|dollars?|thousands|price|cost|amount|invoice|face|principal|proceeds|arrears|wages?|payroll|revenue|balance|receipt|fare|grant|prize|loan|offerable)\\b");
    private static final Pattern OTHER = Pattern.compile(
            "\\b(?:usd|us|foreign|abroad|world|real|share|ratio|scale|rate|pct|percent|fraction|multiple|spread|yield|count|units?|points?|months?|years?|per100|percentile|index|width|size|capacity|par|idle|all in|to income|call price)\\b");
    private static final Pattern DIAL = Pattern.compile("\\b(?:step|floor|preset|minimum|threshold)\\b");
    private static final Pattern DIAL_MONEY = Pattern.compile("\\b(?:issue|rollover|buyback|fund)\\b");
    private static final Pattern ANCHOR = Pattern.compile("[A-Z][A-Z0-9_]+");
    private static final Pattern LOCAL_MARK = Pattern.compile(
            "(?<![A-Za-z])(?:D?\\$|\\p{Sc}|kr\\b)\\s*(?=\\d|%\\S)|\\d\\s*(?:\\p{Sc}(?![a-zA-Z.])|\\bkr\\b)");
    private static final Pattern FIELDS = Pattern.compile("%(?:\\d+\\$)?[-#+ 0,(<]*\\d*(?:\\.\\d+)?([a-zA-Z%])"
            + "(%%|x\\b|\\s+(?:times|points|months?|years?|of par|for each 100)\\b)?");
    private static final Set<String> LOCAL_FORMATS = Set.of(
            "money", "moneyFull", "tightMoney", "unitPrice", "cash", "signed", "signedTight", "groundPrice", "input");
    private static final Set<String> ROUND = Set.of("round", "rint", "floor", "ceil");

    private MoneyRules() { }

    static List<Finding> production() throws IOException {
        try (var files = Files.walk(ROOT)) {
            List<Path> paths = files.filter(MoneyRules::productionFile).sorted().toList();
            if (!Files.isRegularFile(ROOT.resolve("MoneyText.java")) || !Files.isDirectory(ROOT.resolve("ui"))) {
                throw new IOException("Missing model or UI sources under " + ROOT);
            }
            var compiler = ToolProvider.getSystemJavaCompiler();
            try (var sources = compiler.getStandardFileManager(null, Locale.ROOT, java.nio.charset.StandardCharsets.UTF_8)) {
                return scan(sources.getJavaFileObjectsFromPaths(paths));
            }
        }
    }

    private static boolean productionFile(Path path) {
        String name = path.getFileName().toString();
        return name.endsWith(".java") && !name.matches(".*(?:Check|Bench|Probe|Playtest)\\.java")
                && !name.equals("ReformPayments.java") && !path.startsWith(ROOT.resolve("tools"));
    }

    /** Each old bypass is reintroduced alone, so another rule cannot make the fixture pass. */
    static List<Finding> mutation(String member, boolean ui) throws IOException {
        String name = ui ? "/ui/GuardFixture.java" : "/GuardFixture.java";
        return scan(List.of(new SimpleJavaFileObject(URI.create("string://" + name), JavaFileObject.Kind.SOURCE) {
            @Override public CharSequence getCharContent(boolean ignored) {
                return "class GuardFixture { " + member + " }";
            }
        }));
    }

    private static List<Finding> scan(Iterable<? extends JavaFileObject> sources) throws IOException {
        var diagnostics = new DiagnosticCollector<JavaFileObject>();
        JavacTask task = (JavacTask) ToolProvider.getSystemJavaCompiler().getTask(
                null, null, diagnostics, List.of("-proc:none"), null, sources);
        Trees trees = Trees.instance(task);
        List<Finding> findings = new ArrayList<>();
        for (CompilationUnitTree source : task.parse()) {
            new Audit(source, trees, findings).scan(source, null);
        }
        for (var diagnostic : diagnostics.getDiagnostics()) {
            if (diagnostic.getKind() == Diagnostic.Kind.ERROR) throw new IOException(diagnostic.toString());
        }
        return findings;
    }

    private static final class Audit extends TreePathScanner<Void, Void> {
        private final CompilationUnitTree source;
        private final Trees trees;
        private final List<Finding> findings;
        private final String file;
        private final boolean ui;
        private final Set<String> epsilonNames = new HashSet<>();

        Audit(CompilationUnitTree source, Trees trees, List<Finding> findings) {
            this.source = source;
            this.trees = trees;
            this.findings = findings;
            String path = source.getSourceFile().toUri().getPath();
            this.file = path.substring(path.lastIndexOf('/') + 1);
            this.ui = path.contains("/ui/");
        }

        @Override public Void visitClass(ClassTree type, Void unused) {
            if (!ui) for (Tree member : type.getMembers()) {
                if (member instanceof VariableTree field && field.getInitializer() instanceof LiteralTree l
                        && epsilonLiteral(l)) epsilonNames.add(field.getName().toString());
            }
            return super.visitClass(type, unused);
        }

        private void flag(Rule rule, Tree tree, String message) {
            long offset = trees.getSourcePositions().getStartPosition(source, tree);
            findings.add(new Finding(rule, file, source.getLineMap().getLineNumber(offset), message));
        }

        @Override public Void visitMethodInvocation(MethodInvocationTree call, Void unused) {
            String method = call.getMethodSelect().toString();
            String name = lastName(method);
            List<? extends ExpressionTree> args = call.getArguments();
            if (ui) {
                if (name.equals("write") && args.size() == 1 && !permittedWrite(method, args.getFirst())) {
                    flag(Rule.FORMAT, call, "write a local figure with MoneyText or its Money/Formats facade");
                }
                if (!foreignFigure() && rawNumericFormat(call, method, args)) {
                    flag(Rule.FORMAT, call, "format a local figure with MoneyText or its Money/Formats facade");
                }
                if (LOCAL_FORMATS.contains(name) && !isUnitConversion(method)
                        && args.stream().anyMatch(MoneyRules::rounded)) {
                    flag(Rule.FORMAT, call, "pass the unrounded amount to the local money formatter");
                }
                if (LOCAL_FORMATS.contains(name) && !isUnitConversion(method) && !name.equals("tightMoney")
                        && args.stream().anyMatch(MoneyRules::toDollars)) {
                    flag(Rule.FORMAT, call, "pass model thousands directly to the local money formatter");
                }
                if ((name.equals("count") && method.contains("MagnitudeSteps.")
                        || name.equals("dimensionless") && method.contains("Ladder."))
                        && (args.stream().anyMatch(MoneyRules::money)
                            || !name.equals("count") && moneyReading(getCurrentPath()))) {
                    flag(Rule.STEP_OR_FLOOR, call, "give a local money control its denomination-aware grid");
                }
                if ((name.equals("input") || name.toLowerCase(Locale.ROOT).contains("preset"))
                        && args.stream().anyMatch(MoneyRules::wholeDollars)) {
                    flag(Rule.STEP_OR_FLOOR, call, "keep the amount of a money preset at current-unit precision");
                }
            }
            if (factory(method, "Ladder.of") || factory(method, "MagnitudeSteps.of")
                    || factory(method, "Ladder.money") && args.size() != 4
                    || factory(method, "MagnitudeSteps.money") && args.size() != 3 && args.size() != 4) {
                flag(Rule.STEP_OR_FLOOR, call, "construct money steps with an explicit denomination");
            }
            return super.visitMethodInvocation(call, unused);
        }

        @Override public Void visitReturn(ReturnTree value, Void unused) {
            ExpressionTree expression = value.getExpression();
            if ((positiveLiteral(expression) || ui && expression != null && wholeDollars(expression))
                    && dialName(methodName())) {
                flag(Rule.STEP_OR_FLOOR, value, "derive the money floor or preset in the current unit");
            }
            return super.visitReturn(value, unused);
        }

        private String methodName() {
            for (TreePath path = getCurrentPath().getParentPath(); path != null; path = path.getParentPath()) {
                if (path.getLeaf() instanceof MethodTree method) return method.getName().toString();
            }
            return "";
        }

        @Override public Void visitNewClass(NewClassTree call, Void unused) {
            if (ui && lastName(call.getIdentifier().toString()).equals("Slider") && !file.equals("Ladder.java")) {
                String site = file + "/" + methodName();
                String bounds = call.getArguments().toString();
                // These two sliders pick a date index and an audio percentage.
                boolean date = site.equals("ReplayMode.java/buildBar") && bounds.equals("0,Math.max(1, months.length - 1),0");
                boolean volume = site.equals("UserInterface.java/volumeRow") && bounds.equals("0,100,value");
                if (!date && !volume) flag(Rule.STEP_OR_FLOOR, call, "build sliders with a typed Ladder grid");
            }
            return super.visitNewClass(call, unused);
        }

        private boolean permittedWrite(String method, ExpressionTree arg) {
            String text = arg.toString();
            if (file.equals("Money.java") && method.equals("MoneyText.write") && text.equals("number")) return true;
            if (file.equals("FoundingScreen.java") && method.startsWith("signedAs(") && text.equals("SIGN_EXAMPLE")) return true;
            if (file.equals("Pieces.java") && method.equals("Money.write") && text.matches("\"(?:1000(?:\\.0)?|1\\.0)[kMBT]\"")) return true;
            if (method.equals("Money.write") && text.startsWith("Formats.tick(") && foreignFigure()) return true;
            return (method.equals("Money.write") || method.equals("MoneyText.write") || method.equals("write"))
                    && arg instanceof MethodInvocationTree value
                    && (lastName(value.getMethodSelect().toString()).equals("fxRate")
                        || value.getMethodSelect().toString().equals("MoneyText.input"));
        }

        @Override public Void visitMemberReference(MemberReferenceTree ref, Void unused) {
            if (ui && ref.getName().contentEquals("write") && Set.of("Money", "MoneyText", "Currency")
                    .contains(ref.getQualifierExpression().toString())) {
                flag(Rule.FORMAT, ref, "write a local figure with MoneyText or its Money/Formats facade");
            }
            return super.visitMemberReference(ref, unused);
        }

        private boolean foreignFigure() {
            for (TreePath path = getCurrentPath().getParentPath(); path != null; path = path.getParentPath()) {
                if (path.getLeaf() instanceof BinaryTree b && b.getKind() == Tree.Kind.PLUS
                        && b.getLeftOperand().toString().matches(".*\\b(?:FOREIGN_SYMBOL|markOf\\([^)]*\\)\\))")) return true;
                if (path.getLeaf() instanceof MethodInvocationTree outer
                        && lastName(outer.getMethodSelect().toString()).equals("marked")
                        && outer.getArguments().getFirst().toString().equals("Currency.FOREIGN_SYMBOL")) return true;
                if (path.getLeaf() instanceof StatementTree) break;
            }
            return false;
        }

        @Override public Void visitLiteral(LiteralTree literal, Void unused) {
            if (ui && literal.getValue() instanceof String text && LOCAL_MARK.matcher(text).find()
                    && !(text.matches("\\$\\d+") && getCurrentPath().getParentPath().getLeaf() instanceof MethodInvocationTree call
                         && Set.of("replaceAll", "replaceFirst").contains(lastName(call.getMethodSelect().toString())))) {
                flag(Rule.FORMAT, literal, "write figures with the currency's live sign");
            }
            return super.visitLiteral(literal, unused);
        }

        @Override public Void visitBinary(BinaryTree binary, Void unused) {
            ExpressionTree left = binary.getLeftOperand(), right = binary.getRightOperand();
            if (ui && binary.getKind() == Tree.Kind.PLUS && (localSign(left) && bareNumber(right)
                    || localSign(right) && bareNumber(left))) {
                flag(Rule.FORMAT, binary, "keep the number and sign together in MoneyText");
            }
            if (!ui && COMPARISONS.contains(binary.getKind())
                    && (absoluteEpsilon(left, epsilonNames) || absoluteEpsilon(right, epsilonNames))
                    && (money(left, true) || money(right, true))) {
                flag(Rule.TOLERANCE, binary, "scale the cash comparison tolerance to the denomination");
            }
            return super.visitBinary(binary, unused);
        }

        @Override public Void visitIdentifier(IdentifierTree id, Void unused) {
            floor(id, id.getName().toString());
            return super.visitIdentifier(id, unused);
        }

        @Override public Void visitMemberSelect(MemberSelectTree select, Void unused) {
            floor(select, select.getIdentifier().toString());
            return super.visitMemberSelect(select, unused);
        }

        private void floor(ExpressionTree reference, String name) {
            if (!ANCHOR.matcher(name).matches() || !dialName(name)) return;
            // A save key, a founding default or a world price ratio has no live local unit.
            if (name.equals("DEFAULT_MINIMUM_WAGE") || file.equals("PolicySaveInventory.java")
                    || file.equals("WorldMarket.java") && name.equals("PRICE_FLOOR")) return;
            Tree child = reference;
            for (TreePath path = getCurrentPath().getParentPath(); path != null; path = path.getParentPath()) {
                Tree parent = path.getLeaf();
                if (parent instanceof BinaryTree binary && binary.getKind() == Tree.Kind.DIVIDE
                        && binary.getLeftOperand() == child && unit(binary.getRightOperand())) return;
                if (parent instanceof MethodInvocationTree call && foundingArgument(call, child)) return;
                if (parent instanceof StatementTree || parent instanceof MethodTree) break;
                child = parent;
            }
            flag(Rule.STEP_OR_FLOOR, reference, "convert the founding-money dial or floor before using it");
        }
    }

    private static final Set<Tree.Kind> COMPARISONS = EnumSet.of(Tree.Kind.LESS_THAN, Tree.Kind.LESS_THAN_EQUAL,
            Tree.Kind.GREATER_THAN, Tree.Kind.GREATER_THAN_EQUAL, Tree.Kind.EQUAL_TO, Tree.Kind.NOT_EQUAL_TO);

    private static String words(String name) {
        return name.replaceAll("([a-z0-9])([A-Z])", "$1 $2").replace('_', ' ').toLowerCase(Locale.ROOT);
    }

    private static boolean dialName(String name) {
        String words = words(name);
        return DIAL.matcher(words).find() && !OTHER.matcher(words).find()
                && (MONEY.matcher(words).find() || DIAL_MONEY.matcher(words).find());
    }

    private static String lastName(String select) {
        return select.substring(select.lastIndexOf('.') + 1);
    }

    private static boolean factory(String select, String name) {
        return select.equals(name) || select.endsWith("." + name);
    }

    private static boolean unit(ExpressionTree tree) {
        return tree.toString().matches("(?:[\\w.()]+\\.)?getUnit\\(\\)|(?:\\w+\\.)?unit");
    }

    private static boolean isUnitConversion(String select) {
        return select.endsWith(".money") && select.matches(".*(?:[dD]enom|unit|[sS]cale).*");
    }

    private static boolean foundingArgument(MethodInvocationTree call, Tree child) {
        String method = call.getMethodSelect().toString();
        int arg = call.getArguments().indexOf(child);
        return arg >= 0 && (isUnitConversion(method) && arg == 0
                || factory(method, "Ladder.money") && arg < 3
                || factory(method, "MagnitudeSteps.money") && arg == 1);
    }

    private static boolean money(ExpressionTree tree) {
        return money(tree, false);
    }

    private static boolean money(ExpressionTree tree, boolean comparison) {
        return any(tree, e -> {
            String id = switch (e) {
                case IdentifierTree name -> name.getName().toString();
                case MemberSelectTree select -> select.getIdentifier().toString();
                case MethodInvocationTree call -> lastName(call.getMethodSelect().toString());
                default -> "";
            };
            // An unspecified amount() is also used for the tonnes in a goods band.
            if (comparison && e instanceof MethodInvocationTree && id.equals("amount")) return false;
            String words = words(id);
            return MONEY.matcher(words).find() && !OTHER.matcher(words).find();
        });
    }

    /** Inspect numeric expressions without interpreting all arguments of a nested call as its result. */
    private static boolean any(ExpressionTree tree, Predicate<ExpressionTree> match) {
        return match.test(tree) || switch (tree) {
            case ParenthesizedTree p -> any(p.getExpression(), match);
            case TypeCastTree c -> any(c.getExpression(), match);
            case UnaryTree u -> any(u.getExpression(), match);
            case BinaryTree b -> any(b.getLeftOperand(), match) || any(b.getRightOperand(), match);
            case ConditionalExpressionTree c -> any(c.getTrueExpression(), match) || any(c.getFalseExpression(), match);
            case MethodInvocationTree call when call.getMethodSelect().toString().startsWith("Math.") ->
                    call.getArguments().stream().anyMatch(arg -> any(arg, match));
            default -> false;
        };
    }

    private static boolean rounded(ExpressionTree tree) {
        return any(tree, e -> e instanceof MethodInvocationTree c
                && c.getMethodSelect().toString().startsWith("Math.")
                && ROUND.contains(lastName(c.getMethodSelect().toString())));
    }

    private static boolean wholeDollars(ExpressionTree tree) {
        return rounded(tree) && tree.toString().matches("(?s).*\\b(?:1000(?:\\.0)?|1_000(?:\\.0)?|toDollars\\().*");
    }

    private static boolean localSign(ExpressionTree tree) {
        if (tree instanceof LiteralTree l && l.getValue() instanceof String s) {
            return s.strip().matches("(?:.*\\s)?(?:D?\\$|\\p{Sc}|kr)");
        }
        return tree.toString().matches("(?:Money\\.(?:ours|sign)|Currency\\.writing\\(\\)\\.symbol)\\(\\)");
    }

    private static boolean bareNumber(ExpressionTree tree) {
        return tree instanceof LiteralTree l && l.getValue() instanceof Number
                || tree.getKind() != Tree.Kind.PLUS && rawMoney(tree)
                || tree instanceof MethodInvocationTree c && c.getMethodSelect().toString().endsWith(".format");
    }

    private static boolean rawNumericFormat(MethodInvocationTree call, String select, List<? extends ExpressionTree> args) {
        ExpressionTree format = null;
        int first = 0;
        if (select.equals("String.format") && !args.isEmpty()) {
            first = args.getFirst().toString().startsWith("Locale.") ? 2 : 1;
            if (args.size() >= first) format = args.get(first - 1);
        } else if (select.endsWith(".formatted") && call.getMethodSelect() instanceof MemberSelectTree member) {
            format = member.getExpression();
        } else if (select.matches("(?:\\w+\\.)*(?:\\w*[fF]ormat\\w*|fmt|nf)\\.format|(?:Double|Long)\\.toString|String\\.valueOf")) {
            return args.stream().anyMatch(MoneyRules::rawMoney);
        }
        if (!(format instanceof LiteralTree literal) || !(literal.getValue() instanceof String template)) return false;
        var field = FIELDS.matcher(template);
        while (field.find() && first < args.size()) {
            String conversion = field.group(1);
            if (conversion.equals("%") || conversion.equals("n")) continue;
            ExpressionTree value = args.get(first++);
            if (field.group(2) == null && (conversion.matches("[doxefgaDEFGAX]") && rawMoney(value)
                    || conversion.equalsIgnoreCase("s") && (rounded(value) || toDollars(value)))) return true;
        }
        return false;
    }

    private static boolean rawMoney(ExpressionTree tree) {
        if (tree instanceof MethodInvocationTree call) {
            String name = lastName(call.getMethodSelect().toString());
            if (LOCAL_FORMATS.contains(name) || name.startsWith("usd")) return false;
        }
        if (tree instanceof BinaryTree b && b.getKind() == Tree.Kind.DIVIDE) return false;
        return toDollars(tree) || money(tree);
    }

    private static boolean toDollars(ExpressionTree tree) {
        return any(tree, e -> e instanceof MethodInvocationTree call
                && lastName(call.getMethodSelect().toString()).equals("toDollars"));
    }

    private static boolean moneyReading(TreePath grid) {
        TreePath outer = grid.getParentPath();
        while (outer != null && outer.getLeaf() instanceof MemberSelectTree) outer = outer.getParentPath();
        if (outer == null) return false;
        return switch (outer.getLeaf()) {
            case MethodInvocationTree call -> call.getArguments().stream().anyMatch(MoneyRules::readsMoney);
            case NewClassTree ctor -> ctor.getArguments().stream().anyMatch(MoneyRules::readsMoney);
            default -> false;
        };
    }

    private static boolean readsMoney(ExpressionTree arg) {
        return arg instanceof MemberReferenceTree ref && Set.of("Money", "MoneyText").contains(ref.getQualifierExpression().toString())
                && LOCAL_FORMATS.contains(ref.getName().toString())
                || arg instanceof LambdaExpressionTree lambda && lambda.getBody() instanceof MethodInvocationTree call
                && LOCAL_FORMATS.contains(lastName(call.getMethodSelect().toString()));
    }

    private static boolean epsilonLiteral(LiteralTree l) {
        return l.getValue() instanceof Number n && n.doubleValue() == 1e-9;
    }

    private static boolean positiveLiteral(ExpressionTree tree) {
        if (tree instanceof ParenthesizedTree p) return positiveLiteral(p.getExpression());
        return tree instanceof LiteralTree l && l.getValue() instanceof Number n && n.doubleValue() > 0;
    }

    private static boolean fixedFloor(ExpressionTree scale) {
        if (scale instanceof ParenthesizedTree p) return fixedFloor(p.getExpression());
        return scale instanceof MethodInvocationTree call && call.getMethodSelect().toString().equals("Math.max")
                && call.getArguments().stream().anyMatch(MoneyRules::positiveLiteral);
    }

    private static boolean absoluteEpsilon(ExpressionTree tree, Set<String> constants) {
        return switch (tree) {
            case LiteralTree l -> epsilonLiteral(l);
            case IdentifierTree name -> constants.contains(name.getName().toString());
            case ParenthesizedTree p -> absoluteEpsilon(p.getExpression(), constants);
            case UnaryTree u -> absoluteEpsilon(u.getExpression(), constants);
            case MethodInvocationTree call when call.getMethodSelect().toString().matches("Math\\.(?:min|max|abs)") ->
                    call.getArguments().stream().anyMatch(e -> absoluteEpsilon(e, constants));
            case BinaryTree b when b.getKind() == Tree.Kind.PLUS || b.getKind() == Tree.Kind.MINUS ->
                    absoluteEpsilon(b.getLeftOperand(), constants) || absoluteEpsilon(b.getRightOperand(), constants);
            case BinaryTree b when b.getKind() == Tree.Kind.MULTIPLY ->
                    fixedFloor(b.getLeftOperand()) && absoluteEpsilon(b.getRightOperand(), constants)
                    || fixedFloor(b.getRightOperand()) && absoluteEpsilon(b.getLeftOperand(), constants);
            default -> false;
        };
    }
}
