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
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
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
    private static final Pattern FOREIGN = Pattern.compile("\\b(?:usd|us|foreign|abroad|world|real|founding)\\b");
    private static final Pattern DIMENSIONLESS = Pattern.compile(
            "\\b(?:ratio|scale|rate|pct|percent|fraction|multiple|spread|yield|count|quantities|quantity|number|points?|months?|years?|per100|percentile|index|width|height|size|capacity|par|idle|factor|slots?|lines?|posts?|adjustment|level|burden|persistence|laxity|appetite|recover(y|ed)|margin|limit|top|length|relative|gain factor|posts|priced out|hungry|pixels?|taps?|padding|gap|span|column|kind|door|place|inclusion|parts?|digits?|spacings?|spacing|weight)\\b|\\bshares?$|\\b(?:share of|share for|share left|all in|to gdp|to income|to cost|to assets|demand at price|per face|living cost|cost of living|cost of funds)\\b");
    private static final Pattern LOCAL = Pattern.compile(
            "\\b(?:money|cash|dollars?|thousands|price|costs?|invoices?|face|principal|proceeds|arrears|wages?|payroll|revenue|balance|receipts?|fares?|grants?|prize|loans?|"
            + "offerable|sales?|tax|gains?|rents?|mortgages?|debt|income|pay|payments?|fees?|deposits?|spending|savings?|expenses?|payout|profit|treasury|gdp|amount|paid|due|upkeep|bills?|payable)\\b");
    private static final Set<String> FIXED_ROUND = Set.of(
            "cents", "round1", "round2", "round3", "round4", "roundCents", "roundToCent", "roundToCents", "roundToDollar");
    private static final Set<String> NATIVE_MONEY = Set.of(
            "amountInLocal", "acbHeld", "foldAt", "fromDollars", "getCash", "governmentSpending", "netExports",
            "taxRaised", "toDollars", "outlay", "spendable", "remittance", "valuationChange", "writtenOff",
            "getM0", "getM1", "getM2");
    private static final Set<String> RELATIVE_RESULTS = Set.of(
            "cashCovers", "cashShareLeftOff", "costOfFunds", "goldShareOfTreasury", "loanAllIn",
            "mortgageLoanToCost", "steamShareForInvoice", "toleranceInPrice");
    private static final Pattern VALUE = Pattern.compile("\\b(?:book|market|appraised|assessed|housing|house|home|building|asset|land|parcel|liquidation) value\\b");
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
                && !Set.of("ReformPayments.java", "ReformTwin.java", "ReformFlowTwin.java", "ReformPanelTwin.java",
                           "ReformDials.java", "FinancialOwnerFinding.java", "KeptPaperFixture.java",
                           "CpiCoverageFinding.java").contains(name)
                && !path.startsWith(ROOT.resolve("tools"));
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
        List<CompilationUnitTree> units = new ArrayList<>();
        var names = new NumericNames();
        for (CompilationUnitTree source : task.parse()) {
            units.add(source);
            for (Tree tree : source.getTypeDecls()) if (tree instanceof ClassTree type) names.index(type);
        }
        for (CompilationUnitTree source : units) new Audit(source, trees, findings, names).scan(source, null);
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
        private final NumericNames names;
        private final Deque<String> types = new ArrayDeque<>();
        private final Deque<Map<String, Binding>> scope = new ArrayDeque<>();

        Audit(CompilationUnitTree source, Trees trees, List<Finding> findings, NumericNames names) {
            this.source = source;
            this.trees = trees;
            this.findings = findings;
            this.names = names;
            String path = source.getSourceFile().toUri().getPath();
            this.file = path.substring(path.lastIndexOf('/') + 1);
            this.ui = path.contains("/ham/citybuildersim/ui/") || path.startsWith("/ui/");
        }

        @Override public Void visitClass(ClassTree type, Void unused) {
            types.push(type.getSimpleName().toString());
            scope.push(new HashMap<>());
            Void result = super.visitClass(type, unused);
            scope.pop();
            types.pop();
            return result;
        }

        @Override public Void visitMethod(MethodTree method, Void unused) {
            scope.push(new HashMap<>());
            Void result = super.visitMethod(method, unused);
            scope.pop();
            return result;
        }

        @Override public Void visitBlock(BlockTree block, Void unused) {
            scope.push(new HashMap<>());
            Void result = super.visitBlock(block, unused);
            scope.pop();
            return result;
        }

        @Override public Void visitVariable(VariableTree variable, Void unused) {
            Void result = super.visitVariable(variable, unused);
            if (!scope.isEmpty()) {
                String name = variable.getName().toString();
                Numeric value = numeric(variable.getInitializer());
                Dimension named = declaredDimension(name);
                if (named == Dimension.SCALAR || named == Dimension.NONLOCAL || value.dimension == Dimension.UNKNOWN) {
                    value = new Numeric(named, value.fixed);
                }
                Dimension typed = declaredType(variable.getType());
                if (typed != Dimension.UNKNOWN) value = new Numeric(typed, value.fixed);
                if (getCurrentPath().getParentPath().getLeaf() instanceof ClassTree) {
                    boolean immutable = variable.getModifiers().getFlags().contains(javax.lang.model.element.Modifier.FINAL);
                    if (immutable && value.fixed != null && value.dimension != Dimension.NONLOCAL) {
                        value = new Numeric(Dimension.UNKNOWN, value.fixed);
                    }
                    if (!immutable) value = new Numeric(value.dimension, null);
                } else if (value.dimension == Dimension.LOCAL) {
                    value = new Numeric(Dimension.LOCAL, null);
                }
                Tree type = variable.getType();
                scope.peek().put(name, new Binding(value, type == null ? "" : lastName(type.toString()),
                        variable.getModifiers().getFlags().contains(javax.lang.model.element.Modifier.FINAL)));
            }
            return result;
        }

        @Override public Void visitAssignment(AssignmentTree assignment, Void unused) {
            Void result = super.visitAssignment(assignment, unused);
            if (assignment.getVariable() instanceof IdentifierTree id) reassign(id, numeric(assignment.getExpression()));
            return result;
        }

        private void reassign(IdentifierTree id, Numeric value) {
            String name = id.getName().toString();
            for (var bindings : scope) {
                Binding found = bindings.get(name);
                if (found == null) continue;
                Dimension prior = found.numeric.dimension;
                Dimension next = value.dimension;
                if (prior == Dimension.SCALAR || prior == Dimension.NONLOCAL || prior == Dimension.TEXT
                        || next == Dimension.UNKNOWN) next = prior;
                bindings.put(name, new Binding(new Numeric(next, found.immutable ? value.fixed : null),
                        found.type, found.immutable));
                break;
            }
        }

        private Binding binding(String name) {
            for (var bindings : scope) {
                Binding value = bindings.get(name);
                if (value != null) return value;
            }
            return null;
        }

        private String ownerType(String owner) {
            Binding value = binding(owner);
            return value == null || value.type.isEmpty() ? lastName(owner) : value.type;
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
            if (isMath(call)) {
                if ((name.equals("max") || name.equals("min")) && args.size() == 2) {
                    fixedAgainstMoney(call, numeric(args.get(0)), numeric(args.get(1)));
                }
                if (name.equals("clamp") && args.size() == 3) {
                    Numeric value = numeric(args.getFirst());
                    fixedAgainstMoney(call, value, numeric(args.get(1)));
                    fixedAgainstMoney(call, value, numeric(args.get(2)));
                }
            }
            if (args.size() == 1 && (isMath(call) && ROUND.contains(name) || fixedRound(call, name))
                    && numeric(args.getFirst()).dimension == Dimension.LOCAL && !displayPrecision()) {
                flag(Rule.STEP_OR_FLOOR, call, "round money on a grid derived from the denomination");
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
            if (COMPARISONS.contains(binary.getKind()) || binary.getKind() == Tree.Kind.PLUS || binary.getKind() == Tree.Kind.MINUS) {
                fixedAgainstMoney(binary, numeric(left), numeric(right));
            }
            return super.visitBinary(binary, unused);
        }

        @Override public Void visitCompoundAssignment(CompoundAssignmentTree assignment, Void unused) {
            if (assignment.getKind() == Tree.Kind.PLUS_ASSIGNMENT || assignment.getKind() == Tree.Kind.MINUS_ASSIGNMENT) {
                fixedAgainstMoney(assignment, numeric(assignment.getVariable()), numeric(assignment.getExpression()));
            }
            Void result = super.visitCompoundAssignment(assignment, unused);
            if (assignment.getVariable() instanceof IdentifierTree id) reassign(id, Numeric.UNKNOWN);
            return result;
        }

        private void fixedAgainstMoney(Tree site, Numeric left, Numeric right) {
            if ((left.dimension == Dimension.LOCAL && right.nonzeroFixed()
                    || right.dimension == Dimension.LOCAL && left.nonzeroFixed()) && !displayPrecision()) {
                flag(Rule.TOLERANCE, site, "derive the money threshold or offset from the denomination");
            }
        }

        // These are the terminal formatters. Their precision is defined in displayed currency units.
        private boolean displayPrecision() {
            return (file.equals("Formats.java") && methodName().equals("priceFigure"))
                    || file.equals("MoneyText.java") && Set.of("dollars", "quoteAmount", "cashForTrace").contains(methodName());
        }

        private Dimension declaredDimension(String name) {
            if (name.equals("scale") && file.equals("Sankey.java") && methodName().equals("thickness")) {
                return Dimension.DISPLAY_SCALE;
            }
            Dimension specific = names.dimension(name);
            if (specific != Dimension.LOCAL) return specific;
            // Per-face quotes, price-chart coordinates, growth rates and route costs have no currency dimension.
            if (name.equals("price") && (file.equals("BondMarket.java") && methodName().equals("submit")
                    || types.contains("PathChart"))
                    || name.equals("deposit") && file.equals("BondMarket.java") && types.contains("Demand")
                    || name.equals("income") && file.equals("HomeLoan.java") && types.contains("Walk")
                    || name.equals("CALL_PRICE") && file.equals("CallTree.java")
                    || name.equals("principal") && file.equals("DebtManager.java") && methodName().equals("fairRealCoupon")
                    || file.equals("LoanPackage.java") && (name.equals("priceFund")
                       || methodName().equals("cashFlows") && Set.of("balance", "cash", "principal").contains(name))
                    || name.equals("gain") && (file.equals("Formats.java") && methodName().equals("change")
                       || file.equals("SchoolingLadder.java"))
                    || name.equals("cost") && types.contains("Router")
                    || name.equals("SPHERE_GAIN") && file.equals("EarthTerrain.java")
                    || name.equals("amount") && file.equals("Deposit.java")
                    || name.equals("carePaid") && file.equals("HouseholdAccounts.java")
                    || name.equals("pay") && file.equals("WantedPosts.java")) return Dimension.SCALAR;
            if (name.equals("PRICE_FLOOR") && file.equals("WorldMarket.java")) return Dimension.NONLOCAL;
            return specific;
        }

        private Numeric numeric(ExpressionTree tree) {
            return switch (tree) {
                case null -> Numeric.UNKNOWN;
                case LiteralTree literal -> switch (literal.getValue()) {
                    case Number n -> new Numeric(Dimension.UNKNOWN, n.doubleValue());
                    case String ignored -> new Numeric(Dimension.TEXT, null);
                    case null -> Numeric.UNKNOWN;
                    default -> Numeric.UNKNOWN;
                };
                case IdentifierTree id -> nameValue("", id.getName().toString());
                case MemberSelectTree field -> nameValue(field.getExpression().toString(), field.getIdentifier().toString());
                case ParenthesizedTree group -> numeric(group.getExpression());
                case TypeCastTree cast -> numeric(cast.getExpression());
                case UnaryTree unary -> numeric(unary.getExpression()).unary(unary.getKind());
                case BinaryTree binary -> numeric(binary.getLeftOperand()).combine(binary.getKind(), numeric(binary.getRightOperand()));
                case ConditionalExpressionTree conditional -> numeric(conditional.getTrueExpression()).merge(numeric(conditional.getFalseExpression()));
                case ArrayAccessTree access -> numeric(access.getExpression());
                case MethodInvocationTree call -> numericCall(call);
                default -> Numeric.UNKNOWN;
            };
        }

        private Numeric nameValue(String owner, String name) {
            Binding value = owner.isEmpty() ? binding(name) : null;
            if (value != null) return value.numeric;
            Dimension dimension = declaredDimension(name);
            Double fixed = names.constant(ownerType(owner), name, types);
            if (fixed != null) return new Numeric(dimension == Dimension.NONLOCAL ? dimension : Dimension.UNKNOWN, fixed);
            if (!owner.isEmpty()) {
                Dimension known = names.fieldType(ownerType(owner), name);
                if (known != Dimension.UNKNOWN) dimension = known;
                if (names.dimension(lastName(owner)) == Dimension.NONLOCAL && dimension == Dimension.LOCAL) {
                    dimension = Dimension.NONLOCAL;
                }
            }
            return new Numeric(dimension, null);
        }

        private Numeric numericCall(MethodInvocationTree call) {
            String name = callName(call);
            String owner = call.getMethodSelect() instanceof MemberSelectTree select ? select.getExpression().toString() : "";
            var args = call.getArguments();
            if (isMath(call)) {
                if (args.size() == 1 && (Set.of("abs", "ulp", "nextUp", "nextDown", "round", "rint", "floor", "ceil").contains(name))) {
                    Numeric value = numeric(args.getFirst());
                    Double fixed = value.fixed;
                    if (fixed != null) {
                        fixed = switch (name) {
                            case "abs" -> Math.abs(fixed);
                            case "ulp" -> Math.ulp(fixed);
                            case "nextUp" -> Math.nextUp(fixed);
                            case "nextDown" -> Math.nextDown(fixed);
                            case "round" -> (double) Math.round(fixed);
                            case "rint" -> Math.rint(fixed);
                            case "floor" -> Math.floor(fixed);
                            case "ceil" -> Math.ceil(fixed);
                            default -> fixed;
                        };
                    }
                    return new Numeric(value.dimension, fixed);
                }
                if (args.size() == 2 && (name.equals("max") || name.equals("min"))) {
                    Numeric a = numeric(args.get(0)), b = numeric(args.get(1));
                    Double fixed = a.fixed == null || b.fixed == null ? null
                            : name.equals("min") ? Math.min(a.fixed, b.fixed) : Math.max(a.fixed, b.fixed);
                    return new Numeric(a.merge(b).dimension, fixed);
                }
                return Numeric.UNKNOWN;
            }
            if (name.equals("getUnit") && (owner.isEmpty() || ownerType(owner).equals("Denomination")
                    || owner.toLowerCase(Locale.ROOT).contains("denom"))) {
                return new Numeric(Dimension.UNIT, null);
            }
            if (isUnitConversion(call.getMethodSelect().toString())) return new Numeric(Dimension.LOCAL, null);
            if (args.size() == 1 && fixedRound(call, name)) return numeric(args.getFirst());
            Dimension known = names.methodType(ownerType(owner), name, types);
            if (known != Dimension.UNKNOWN) return new Numeric(known, null);
            if (name.equals("amount")) return Numeric.UNKNOWN; // Goods bands also have amount().
            if ((name.equals("thisMonth") || name.equals("lastMonth")) && args.size() == 1
                    && (ownerType(owner).equals("Bank") || owner.equals("bank") || owner.endsWith(".getBank()")
                       || args.getFirst().toString().startsWith("Bank.Line."))) {
                return new Numeric(Dimension.LOCAL, null);
            }
            if (name.equals("stickyPrice") && owner.equals("Retail") && args.size() == 4) {
                return numeric(args.get(0)).merge(numeric(args.get(1)));
            }
            if (names.dimension(lastName(owner)) == Dimension.NONLOCAL) return new Numeric(Dimension.NONLOCAL, null);
            if (name.equals("priceAt") && file.equals("Auction.java") || name.equals("price") && file.equals("CallTree.java")
                    || RELATIVE_RESULTS.contains(name)) {
                return new Numeric(Dimension.SCALAR, null);
            }
            if (name.equals("issueCostIn") && args.size() == 2) return new Numeric(Dimension.NONLOCAL, null);
            if (name.equals("getPricedOut") || name.equals("paidTotal") || name.equals("amountPerSite")) {
                return new Numeric(Dimension.SCALAR, null);
            }
            if (Set.of("m0", "m1", "m2").contains(name)) return new Numeric(Dimension.LOCAL, null);
            return new Numeric(declaredDimension(name), null);
        }

        private boolean fixedRound(MethodInvocationTree call, String name) {
            if (!FIXED_ROUND.contains(name)) return false;
            if (call.getMethodSelect() instanceof IdentifierTree) return true;
            if (call.getMethodSelect() instanceof MemberSelectTree select) {
                String owner = select.getExpression().toString();
                return names.methodType(ownerType(owner), name, types) != Dimension.TEXT
                        && (name.startsWith("round") || owner.equals("this") || owner.equals("Game"));
            }
            return false;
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
        return any(tree, e -> {
            String id = switch (e) {
                case IdentifierTree name -> name.getName().toString();
                case MemberSelectTree select -> select.getIdentifier().toString();
                case MethodInvocationTree call -> lastName(call.getMethodSelect().toString());
                default -> "";
            };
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

    private static boolean positiveLiteral(ExpressionTree tree) {
        if (tree instanceof ParenthesizedTree p) return positiveLiteral(p.getExpression());
        return tree instanceof LiteralTree l && l.getValue() instanceof Number n && n.doubleValue() > 0;
    }

    private static String callName(MethodInvocationTree call) {
        return call.getMethodSelect() instanceof MemberSelectTree select ? select.getIdentifier().toString()
                : call.getMethodSelect().toString();
    }

    private static boolean isMath(MethodInvocationTree call) {
        return call.getMethodSelect() instanceof MemberSelectTree select
                && select.getExpression() instanceof IdentifierTree id
                && (id.getName().contentEquals("Math") || id.getName().contentEquals("StrictMath"));
    }

    private static Dimension declaredType(Tree tree) {
        return switch (tree) {
            case null -> Dimension.UNKNOWN;
            case PrimitiveTypeTree primitive -> switch (primitive.getPrimitiveTypeKind()) {
                case INT, LONG, SHORT, BYTE, BOOLEAN, CHAR -> Dimension.SCALAR;
                default -> Dimension.UNKNOWN;
            };
            case ArrayTypeTree array -> declaredType(array.getType());
            case IdentifierTree id when id.getName().contentEquals("String") -> Dimension.TEXT;
            default -> Dimension.UNKNOWN;
        };
    }

    private enum Dimension { UNKNOWN, SCALAR, LOCAL, NONLOCAL, UNIT, TEXT, DISPLAY_SCALE }
    private record Binding(Numeric numeric, String type, boolean immutable) { }

    private record Numeric(Dimension dimension, Double fixed) {
        static final Numeric UNKNOWN = new Numeric(Dimension.UNKNOWN, null);

        boolean nonzeroFixed() {
            return dimension != Dimension.NONLOCAL && fixed != null && fixed != 0 && Double.isFinite(fixed);
        }

        Numeric unary(Tree.Kind operation) {
            Double number = fixed;
            if (fixed != null && operation == Tree.Kind.UNARY_MINUS) number = -fixed;
            return new Numeric(dimension, number);
        }

        Numeric merge(Numeric other) {
            Dimension combined = dimension == Dimension.UNKNOWN ? other.dimension
                    : other.dimension == Dimension.UNKNOWN || dimension == other.dimension ? dimension : Dimension.UNKNOWN;
            return new Numeric(combined, null);
        }

        Numeric combine(Tree.Kind operation, Numeric other) {
            Dimension combined = switch (operation) {
                case PLUS, MINUS -> dimension == Dimension.TEXT || other.dimension == Dimension.TEXT
                        ? Dimension.TEXT : merge(other).dimension;
                case MULTIPLY -> {
                    if (dimension == Dimension.DISPLAY_SCALE || other.dimension == Dimension.DISPLAY_SCALE) yield Dimension.SCALAR;
                    if (dimension == Dimension.UNIT && other.dimension == Dimension.LOCAL
                            || dimension == Dimension.LOCAL && other.dimension == Dimension.UNIT) yield Dimension.NONLOCAL;
                    if (dimension == Dimension.LOCAL && other.dimension == Dimension.LOCAL) yield Dimension.UNKNOWN;
                    if (dimension == Dimension.LOCAL || other.dimension == Dimension.LOCAL) yield Dimension.LOCAL;
                    if (dimension == Dimension.NONLOCAL || other.dimension == Dimension.NONLOCAL) yield Dimension.NONLOCAL;
                    yield merge(other).dimension;
                }
                case DIVIDE -> {
                    if (other.dimension == Dimension.LOCAL || other.dimension == Dimension.NONLOCAL) yield Dimension.SCALAR;
                    if (other.dimension == Dimension.UNIT && (dimension == Dimension.NONLOCAL || fixed != null)) yield Dimension.LOCAL;
                    if (other.fixed != null) yield dimension;
                    if (dimension == Dimension.TEXT) yield Dimension.TEXT;
                    yield Dimension.SCALAR;
                }
                default -> Dimension.UNKNOWN;
            };
            Double number = fixed == null || other.fixed == null ? null : constantOperation(operation, fixed, other.fixed);
            return new Numeric(combined, number);
        }
    }

    /** Names and simple numeric constants from the parsed declarations. No attribution or class loading. */
    private static final class NumericNames {
        private final Map<String, Dimension> dimensions = new HashMap<>();
        private final Map<String, Map<String, VariableTree>> constants = new HashMap<>();
        private final Map<String, Map<String, Dimension>> fields = new HashMap<>();
        private final Map<String, Map<String, Dimension>> methods = new HashMap<>();
        private final Map<String, Dimension> commonReturns = new HashMap<>();

        Dimension dimension(String name) {
            return dimensions.computeIfAbsent(name, key -> {
                if (Set.of("moneyUnit", "denomUnit", "denominationUnit").contains(key)) return Dimension.UNIT;
                if (key.equals("id") || key.equals("length") || key.equals("len") || key.equals("paidTotal")) return Dimension.SCALAR;
                if (NATIVE_MONEY.contains(key)) return Dimension.LOCAL;
                String words = words(key);
                if (DIMENSIONLESS.matcher(words).find() || words.matches(".*\\b(?:price|carried) [xy]\\b")) return Dimension.SCALAR;
                if (FOREIGN.matcher(words).find()) return Dimension.NONLOCAL;
                if (LOCAL.matcher(words).find() || VALUE.matcher(words).find()) return Dimension.LOCAL;
                return Dimension.UNKNOWN;
            });
        }

        void index(ClassTree type) {
            String name = type.getSimpleName().toString();
            var fixedFields = new HashMap<String, VariableTree>();
            var fieldTypes = new HashMap<String, Dimension>();
            var methodTypes = new HashMap<String, Dimension>();
            for (Tree member : type.getMembers()) {
                if (member instanceof ClassTree nested) index(nested);
                if (member instanceof VariableTree var) {
                    String field = var.getName().toString();
                    if (var.getModifiers().getFlags().contains(javax.lang.model.element.Modifier.FINAL)
                            && var.getInitializer() != null) fixedFields.put(field, var);
                    fieldTypes.put(field, declaredType(var.getType()));
                }
                if (member instanceof MethodTree method) {
                    String called = method.getName().toString();
                    Dimension value = declaredType(method.getReturnType());
                    methodTypes.merge(called, value, NumericNames::sameType);
                    commonReturns.merge(called, value, NumericNames::sameType);
                }
            }
            if (!fixedFields.isEmpty()) constants.putIfAbsent(name, fixedFields);
            if (!fieldTypes.isEmpty()) fields.putIfAbsent(name, fieldTypes);
            if (!methodTypes.isEmpty()) methods.putIfAbsent(name, methodTypes);
        }

        private static Dimension sameType(Dimension left, Dimension right) {
            return left == right ? left : Dimension.UNKNOWN;
        }

        Dimension fieldType(String owner, String name) {
            return fields.getOrDefault(owner, Map.of()).getOrDefault(name, Dimension.UNKNOWN);
        }

        Dimension methodType(String owner, String name, Deque<String> types) {
            if (owner.isEmpty() || owner.equals("this")) {
                for (String type : types) {
                    var members = methods.getOrDefault(type, Map.of());
                    if (members.containsKey(name)) return members.get(name);
                }
            }
            return methods.getOrDefault(owner, Map.of()).getOrDefault(name,
                    fields.getOrDefault(owner, Map.of()).getOrDefault(name, commonReturns.getOrDefault(name, Dimension.UNKNOWN)));
        }

        Double constant(String owner, String name, Deque<String> types) {
            if (!owner.isEmpty() && !owner.equals("this")) return constant(lastName(owner), name, 0);
            for (String type : types) {
                Double result = constant(type, name, 0);
                if (result != null) return result;
            }
            return null;
        }

        private Double constant(String type, String name, int depth) {
            var field = constants.getOrDefault(type, Map.of()).get(name);
            return field == null || depth > 8 ? null : constantExpression(type, field.getInitializer(), depth + 1);
        }

        private Double constantExpression(String type, ExpressionTree tree, int depth) {
            return switch (tree) {
                case LiteralTree l when l.getValue() instanceof Number n -> n.doubleValue();
                case IdentifierTree id -> constant(type, id.getName().toString(), depth);
                case MemberSelectTree field -> constant(lastName(field.getExpression().toString()), field.getIdentifier().toString(), depth);
                case ParenthesizedTree p -> constantExpression(type, p.getExpression(), depth);
                case TypeCastTree c -> constantExpression(type, c.getExpression(), depth);
                case UnaryTree u -> {
                    Double child = constantExpression(type, u.getExpression(), depth);
                    yield child == null || u.getKind() != Tree.Kind.UNARY_MINUS ? child : Double.valueOf(-child);
                }
                case BinaryTree b -> {
                    Double left = constantExpression(type, b.getLeftOperand(), depth);
                    Double right = constantExpression(type, b.getRightOperand(), depth);
                    yield left == null || right == null ? null : constantOperation(b.getKind(), left, right);
                }
                default -> null;
            };
        }
    }

    private static Double constantOperation(Tree.Kind operation, double left, double right) {
        return switch (operation) {
            case PLUS -> left + right;
            case MINUS -> left - right;
            case MULTIPLY -> left * right;
            case DIVIDE -> left / right;
            case REMAINDER -> left % right;
            default -> null;
        };
    }
}
