package ham.citybuildersim;

/**
 * Proves the shared readable percentage rule (SX1) and the one way a figure
 * of money is written (UX8), without the toolkit.
 * WHY: centuries of growth printed gains with sixteen digits; cost-basis
 * returns and ratios need multiples, while an observed price span can have a CAGR.
 * And the same money read "$14,155,161.0k" on a card, "16,765,275.6" in a
 * statement and "$1000000B" on an axis, the minus before the sign or after it.
 *
 * What it proves, a section each:
 *   1. to 3. the percentages, the yearly growth, the multiples (SX1).
 *   4. Every magnitude from $1 to $10^18 is written in one unit, k, M, B or T,
 *      with three significant figures (whole dollars under ten thousand), and
 *      reads as what it is to half of its last figure.
 *   5. A price keeps its cents under $100 and three figures under $1.
 *   6. A column of mixed magnitudes takes one unit, its largest's, said in its header.
 *   7. An axis takes the unit its largest tick needs: to $4T it reads "$4T".
 *   8. The minus is before the sign, for every writer and either side of the sign;
 *      and a figure that reads nothing has none.
 *   9. A factor prints three figures at most.
 *  10. A planner's sentence is read in the page's figures, and nothing else in it moves.
 */
public class FormatsCheck {
    static int fails;

    static void check(String label, boolean ok) {
        System.out.printf("%-85s %s%n", label, ok ? "OK" : "FAIL");
        if (!ok) fails++;
    }

    public static void main(String[] args) {
        Formats f = Formats.INSTANCE;
        System.out.println("--- 1. ordinary percentages keep their precision and sign ---");
        for (double v : new double[] {0, .0001, -.125, 1, Formats.LARGE_PERCENT}) {
            check("an ordinary percentage is unchanged: " + v,
                    f.percentage(v, "%,.1f%%").equals(String.format("%,.1f%%", v * 100)));
            check("an ordinary change is unchanged: " + v,
                    f.change(v, 7800, "%+,.1f%%").equals(String.format("%+,.1f%%", v * 100)));
        }
        check("a missing figure is a dash", f.percentage(Double.NaN, "%.1f%%").equals("—")
                && f.change(Double.POSITIVE_INFINITY, 12, "%+.1f%%").equals("—"));

        System.out.println("--- 2. yearly growth matches the closed form over the actual months ---");
        double gain = 4_548_682_160_882_199.0 / 100;
        int months = 7799;
        double annual = Math.pow(1 + gain, 12.0 / months) - 1;
        check("the centuries-long gain is its compound yearly rate",
                f.change(gain, months, "%+,.1f%%").equals(String.format("about %.1f%% a year", annual * 100)));
        check("an exact doubling every year reads as 100% a year",
                f.change(Math.pow(2, 20) - 1, 240, "%+.1f%%").equals("about 100.0% a year"));
        check("a short observation is a multiple, never extrapolated to a year",
                f.change(99, 1, "%+.1f%%").equals("×100"));

        System.out.println("--- 3. ratios and cost-basis returns are different multiples ---");
        check("a 12-fold ratio is twelve times its base", f.percentage(12, "%.1f%%").equals("×12"));
        check("a gain of eleven times the cost leaves twelve times the cost", f.change(11, 0, "%+.1f%%").equals("×12"));
        check("cost-basis gains have no invented investment date", !f.change(gain, 0, "%+.1f%%").contains("year"));
        check("trillions have a named scale", f.change(45e12 - 1, 0, "%+.1f%%").equals("×45 trillion"));
        check("a huge one-year gain is still bounded in length", f.change(1e200, 12, "%+.1f%%").length() < 30);
        check("a loss past the original cost keeps its negative meaning", f.change(-12, 0, "%+.1f%%").equals("×−12 of the base"));
        oneUnit(f);
        prices(f);
        columns();
        axes();
        minus(f);
        factors();
        sentences(f);
        System.out.println(fails == 0 ? "All checks passed." : fails + " FAILED");
        System.exit(fails == 0 ? 0 : 1);
    }

    /** A figure as it would be read back: its digits, its letter; NaN for one that does not parse. */
    static double readBack(String figure) {
        String s = figure.replace("$", "").replace(",", "").replace("−", "-");
        double size = 1;
        for (Formats.Unit u : Formats.Unit.values()) {
            if (!u.letter.isEmpty() && s.endsWith(u.letter)) { size = u.size; s = s.substring(0, s.length() - u.letter.length()); break; }
        }
        try { return Double.parseDouble(s) * size; } catch (NumberFormatException e) { return Double.NaN; }
    }

    /** The significant digits a figure prints: its digits less the zeros that lead it. */
    static int digits(String figure) { return figure.replaceAll("[^0-9]", "").replaceFirst("^0+", "").length(); }

    static void oneUnit(Formats f) {
        System.out.println("--- 4. every magnitude from $1 to $10^18 in one unit, with three figures ---");
        StringBuilder shape = new StringBuilder(), wrong = new StringBuilder(), longer = new StringBuilder();
        int n = 0;
        for (int e = 0; e <= 18; e++) {
            for (double m : new double[] {1, 1.004, 1.2345, 2, 3.456, 5, 7.0707, 9.4, 9.949, 9.951, 9.9949, 9.9951, 9.99999}) {
                double dollars = m * Math.pow(10, e);
                if (dollars > 1e18) continue;
                n++;
                String text = f.dollars(dollars), figure = text.substring(1);
                boolean past = dollars >= 999.5e12;
                String pattern = dollars < Formats.WHOLE_UNTIL ? "\\d{1,3}(,\\d{3})*(\\.\\d{2})?"
                        : past ? "\\d{1,3}(,\\d{3})*T" : "\\d{1,3}(\\.\\d{1,2})?[kMBT]";
                if (!figure.matches(pattern)) shape.append(' ').append(text);
                double back = readBack(figure);
                double off = dollars < Formats.WHOLE_UNTIL ? Formats.HALF_A_CENT : Math.pow(10, Math.floor(Math.log10(dollars)) - 2) * .5;
                if (!(Math.abs(back - dollars) <= off * (1 + 1e-6))) wrong.append(' ').append(text).append(" for ").append(dollars);
                if (!past && dollars >= Formats.WHOLE_UNTIL && digits(figure) > 3) longer.append(' ').append(text);
            }
        }
        check("fixture: " + n + " figures of nineteen magnitudes were written", n > 200);
        check("each shows whole dollars or cents under ten thousand, then one to three digits and one of k, M, B, T" + shape, shape.length() == 0);
        check("each reads back to half a cent or half of its third figure at larger sizes" + wrong, wrong.length() == 0);
        check("no one prints more than three figures before its unit" + longer, longer.length() == 0);
        check("\"$412\", \"$8,736\", \"$98.4k\", \"$948M\", \"$1.02T\"", f.dollars(412).equals("$412") && f.dollars(8736).equals("$8,736")
                && f.dollars(98_432).equals("$98.4k") && f.dollars(947_800_000).equals("$948M") && f.dollars(1.0234e12).equals("$1.02T"));
        check("a third figure that says nothing is dropped, \"$2.0T\"; \"$25.0M\" keeps it", f.dollars(2e12).equals("$2.0T") && f.dollars(25e6).equals("$25.0M"));
        check("large figures round into the next unit; 9,999.70 stays in dollars and 10,000 takes a unit",
                f.dollars(999.97e9).equals("$1.0T") && f.dollars(9999.7).equals("$9,999.70") && f.dollars(10_000).equals("$10.0k"));
        check("a thousand trillion is \"$1,000T\", 10^18 \"$1,000,000T\", and nothing is a \"Q\"",
                f.dollars(1e15).equals("$1,000T") && f.dollars(1e18).equals("$1,000,000T"));
        check("zero is \"$0\", whole sums keep no cents, and a figure that is not a number is a dash",
                f.sum(0).equals("$0") && f.sum(-0.0).equals("$0") && f.sum(1.001).equals("$1,001") && f.sum(5).equals("$5,000")
                && f.sum(Double.NaN).equals("—") && f.sum(Double.NEGATIVE_INFINITY).equals("—"));
    }

    static void prices(Formats f) {
        System.out.println("--- 5. a price keeps its cents to $10,000 and its dollars to $1M, and three figures under $1 ---");
        check("\"$41.20\", \"$0.75\", \"$0.0238\", \"$0.000123\"",
                f.amount(.0412).equals("$41.20") && f.amount(.00075).equals("$0.75") && f.amount(.0000238).equals("$0.0238") && f.amount(.000000123).equals("$0.000123"));
        // REV-UX8: a bid of $100.04 and an ask of $100.05 both read "$100".
        check("two prices a cent apart read apart: \"$100.04\" and \"$100.05\", \"$9,999.98\" and \"$9,999.99\"",
                f.amount(.10004).equals("$100.04") && f.amount(.10005).equals("$100.05") && f.amount(9.99998).equals("$9,999.98") && f.amount(9.99999).equals("$9,999.99"));
        StringBuilder alike = new StringBuilder();
        int pairs = 0;
        for (int e = 0; e <= 3; e++) for (double m : new double[] {1, 1.0004, 2.5, 4.567, 9.9998}) {
            double cents = Math.round(m * Math.pow(10, e) * 100);
            if ((cents + 1) / 100 >= Formats.CENTS_UNTIL) continue;
            pairs++;
            String one = f.amount(cents / 100_000), next = f.amount((cents + 1) / 100_000);
            if (one.equals(next)) alike.append(' ').append(one);
        }
        check("...and so does every pair of neighbouring cents from $1 to $10,000, " + pairs + " tried" + alike, pairs > 15 && alike.length() == 0);
        // REV-UX8 again: a share's limit of $10,001 and one of $10,049 both read "$10.0k". A price of one thing takes no unit under a million; totals and axes alone do.
        check("a price of one is never in a unit under $1M: \"$10,001\" and \"$10,049\", \"−$10,049\", \"$948,454\", \"$999,999\"; from there it is a sum, \"$1.0M\" and \"$1.23M\"",
                f.amount(10.001).equals("$10,001") && f.amount(10.049).equals("$10,049") && f.amount(-10.049).equals("−$10,049") && f.amount(948.454).equals("$948,454")
                && f.amount(999.999).equals("$999,999") && f.amount(1000).equals("$1.0M") && f.amount(1234.567).equals("$1.23M") && Formats.CENTS_UNTIL == Formats.WHOLE_UNTIL);
        StringBuilder same = new StringBuilder();
        int dollars = 0;
        for (int d = 10_000; d < 999_999; d += 997) {
            dollars++;
            String one = f.amount(d / 1000.0), next = f.amount((d + 1) / 1000.0);
            if (one.equals(next) || one.endsWith("k")) same.append(' ').append(one);
        }
        check("...and every pair of neighbouring dollars from there to $1M reads apart, " + dollars + " tried" + (same.length() > 60 ? same.substring(0, 60) : same), dollars > 900 && same.length() == 0);
        check("what was paid for one is its price, and for several a total: \"$10,049\" and \"$10.0k\"; a sum of $10,049 scales as ever",
                f.paid(10.049, 1).equals("$10,049") && f.paid(10.049, 2).equals("$10.0k") && f.sum(10.049).equals("$10.0k"));
        check("99.996 is \"$100.00\", 9,999.996 is \"$10,000\", 999,999.6 is \"$1.0M\" and 0.9996 is \"$1.00\": rounded before the shape is chosen",
                f.amount(.099996).equals("$100.00") && f.amount(9.999996).equals("$10,000") && f.amount(999.9996).equals("$1.0M") && f.amount(.0009996).equals("$1.00"));
        check("a share or sum of $9.4382 reads \"$9.44\"", f.amount(.0094382).equals("$9.44") && f.sum(.0094382).equals("$9.44"));
        Currency kr = Currency.typed("Krona", "KRO", "kr", true);
        check("a local receipt, payment and small quote use the current unit's price precision",
                f.reported(.2722, kr).equals("272.20 kr") && f.paid(.0004, 2, kr).equals("0.40 kr")
                        && f.sum(.000363, kr).equals("0.363 kr") && f.sum(-1.234e-20, kr).equals("−0.0000000000000000123 kr"));
        MoneyText.Writer writer = new MoneyText.Writer();
        MoneyText receipt = writer.keep(writer.sum(.2722) + ", " + writer.amount(.0004));
        check("a saved receipt uses current precision and keeps its historical trace text",
                receipt.render(kr).equals("272.20 kr, 0.40 kr") && receipt.renderForTrace(kr).equals("272 kr, 0.40 kr"));
        check("a quarter or half of 1.60 is an editable decimal that reads back as the requested face",
                MoneyText.input(.0016 / 4).equals("0.4") && MoneyText.input(.0016 / 2).equals("0.8")
                        && MoneyText.parseInput("0.4") == .0016 / 4 && MoneyText.parseInput("0.8") == .0016 / 2);
        boolean roundTrips = true;
        for (double thousands : new double[] {0, .2722, Math.nextUp(.2722), -1.234e-81, Double.MIN_VALUE, Double.MAX_VALUE}) {
            String input = MoneyText.input(thousands);
            roundTrips &= input.matches("-?[0-9]+(\\.[0-9]+)?") && MoneyText.parseInput(input) == thousands;
        }
        check("editable dollars keep the model's precision without grouping or an exponent", roundTrips);
        int outsideRange = 0;
        for (String input : new String[] {"1e2147483647", "1e-2147483647"}) {
            try {
                MoneyText.parseInput(input);
            } catch (NumberFormatException invalid) {
                outsideRange++;
            }
        }
        check("extreme decimal exponents are rejected as invalid money inputs", outsideRange == 2);
    }

    static void columns() {
        System.out.println("--- 6. a column of mixed magnitudes takes one unit ---");
        // UX1's picture 075, a young city's balance sheet: "$948,454", "$3,325" and "$38,433" in one column with "$1.0M".
        double[] thousands = {948.454, 3.325, 38.433, 1012.4, -52.6, 0};
        Formats.Unit u = Formats.Unit.ofColumn(1012.4 * 1000);
        StringBuilder col = new StringBuilder();
        for (double t : thousands) col.append(Formats.cell(t, u)).append(" | ");
        check("the young bank's sheet is in thousands: " + col, u == Formats.Unit.THOUSAND
                && col.toString().equals("948.5 | 3.3 | 38.4 | 1,012.4 | −52.6 | 0.0 | "));
        check("...and its header says the unit once: \"$ thousands\"; \"US$ billions\" in another money",
                u.header().equals("$ thousands") && Formats.Unit.BILLION.header("US$").equals("US$ billions") && Formats.Unit.ONE.header().equals("$"));
        check("the city's $16.8T is a column of billions, \"16,765.3\"",
                Formats.Unit.ofColumn(16.7652756e12) == Formats.Unit.BILLION && Formats.cell(16.7652756e9, Formats.Unit.BILLION).equals("16,765.3"));
        StringBuilder wide = new StringBuilder(), poor = new StringBuilder(), mixed = new StringBuilder(), values = new StringBuilder();
        int cells = 0, small = 0;
        for (int e = 0; e <= 16; e++) for (double m : new double[] {1, 2.5, 9.99999}) {
            double top = m * Math.pow(10, e);
            Formats.Unit unit = Formats.Unit.ofColumn(top, -top / 3, Double.NaN);
            String shown = Formats.cell(top / 1000, unit);
            if (shown.length() > 8) wide.append(' ').append(shown);
            if (unit != Formats.Unit.ONE && digits(shown) < 3) poor.append(' ').append(shown);
            for (double part : new double[] {1, .5, .01, .00001, .000000004}) for (double way : new double[] {1, -1}) {
                double dollars = way * top * part;
                String entry = Formats.cell(dollars / 1000, unit);
                cells++;
                if (entry.matches(".*[kMBTQ$].*")) mixed.append(' ').append(dollars);
                double tenth = unit == Formats.Unit.ONE ? 1 : .1;
                boolean nothing = dollars == 0;
                if (entry.startsWith("−") != (way < 0 && !nothing)) values.append(' ').append(entry).append(" for ").append(dollars);
                String size = entry.replace("−", "").replace(",", "");
                if (size.startsWith("<")) {
                    small++;
                    if (Double.parseDouble(size.substring(1)) != tenth || nothing || Math.abs(dollars) >= tenth * unit.size) values.append(' ').append(entry).append(" for ").append(dollars);
                } else if (Double.parseDouble(size) == 0 ? !nothing : Math.abs(Double.parseDouble(size) * unit.size - Math.abs(dollars)) > tenth * unit.size * .5 * (1 + 1e-9)) {
                    values.append(' ').append(entry).append(" for ").append(dollars);
                }
            }
        }
        check("from $1 to $10^17 the largest fits eight characters" + wide, wide.length() == 0);
        check("...and prints three figures at least in every unit but the dollar" + poor, poor.length() == 0);
        check("...and no figure of a column carries a letter or a sign of its own" + mixed, mixed.length() == 0);
        check("fixture: " + cells + " entries were read back, " + small + " of them under their unit's tenth", cells > 400 && small > 40);
        check("...and every one is its value to half its last digit, \"<0.1\" (\"<1\" of dollars) for one under that, and 0.0 for nothing alone" + values, values.length() == 0);
        check("past it the trillion is the last unit", Formats.Unit.ofColumn(1e18) == Formats.Unit.TRILLION);

        // REV-UX8: $1 beside $1B read "0.0".
        Formats.Unit wideUnit = Formats.Unit.ofRows(1e6, .001);
        check("$1 beside $1B is \"<0.1\" of a million, owed \"−<0.1\", and nothing \"0.0\"", wideUnit == Formats.Unit.MILLION && Formats.cell(1e6, wideUnit).equals("1,000.0")
                && Formats.cell(.001, wideUnit).equals("<0.1") && Formats.cell(-.001, wideUnit).equals("−<0.1") && Formats.cell(0, wideUnit).equals("0.0"));
        check("a tiny balance, including a million founding units after a trillion-to-one reform, keeps its direction in the column",
                Formats.cell(.0003, Formats.Unit.ONE).equals("<1") && Formats.cell(1e-9, Formats.Unit.ONE).equals("<1")
                        && Formats.cell(-1e-9, Formats.Unit.THOUSAND).equals("−<0.1")
                        && Formats.cell(-Double.MIN_VALUE, Formats.Unit.TRILLION).equals("−<0.1") && Formats.cell(-0.0, Formats.Unit.ONE).equals("0"));
        // ...and $100,049 + $100,049 read 100.0 + 100.0 = 200.1: each entry is rounded by itself, and the table says so.
        check("$100,049 and $100,049 are 100.0 and 100.0, their sum 200.1, and the table's head says \"in $ thousands, rounded\"",
                Formats.cell(100.049, Formats.Unit.THOUSAND).equals("100.0") && Formats.cell(200.098, Formats.Unit.THOUSAND).equals("200.1")
                && Formats.Unit.THOUSAND.rounded().equals("in $ thousands, rounded") && Formats.Unit.ONE.rounded().equals("in $, rounded"));

        // REV-UX8: the bank's sheet read its totals for its unit, and a failed bank's liabilities and negative equity cancel in theirs.
        check("a failed bank's sheet, $400M of deposits on $2M of assets, is in millions: " + ham.citybuildersim.ui.KeptBench.bankSheetUnit(failed(false)),
                failed(false).liabilitiesAndEquity() == 2_000 && ham.citybuildersim.ui.KeptBench.bankSheetUnit(failed(false)) == Formats.Unit.MILLION);
        check("...and one that had failed a year ago, sound now: its columns are read together",
                failed(true).liabilitiesAndEquity() == 2_000 && ham.citybuildersim.ui.KeptBench.bankSheetUnit(failed(true)) == Formats.Unit.MILLION);
    }

    /** A bank with $2M of assets that owes its depositors $400M, now or a year ago; $1.5M otherwise. */
    static Bank failed(boolean aYearAgo) {
        return new Bank() {
            private double row(Sheet line, boolean past) {
                double owed = past ? 400_000 : 1_500;
                return switch (line) {
                    case RESERVES, ASSETS -> 2_000;
                    case DEPOSIT_FUNDING, LIABILITIES, HOUSEHOLD_DEPOSITS -> owed;
                    case EQUITY, RETAINED -> 2_000 - owed;
                    default -> 0;
                };
            }
            @Override public double sheet(Sheet line) { return row(line, !aYearAgo); }
            @Override public boolean knowsYearAgo() { return aYearAgo; }
            @Override public double yearAgo(Sheet line) { return row(line, true); }
        };
    }

    /** The ticks of an axis from 0 to its top, as the chart would write them. */
    static String axis(double step, double top) {
        StringBuilder b = new StringBuilder();
        for (double t = 0; t <= top * (1 + 1e-9); t += step) b.append(b.length() == 0 ? "" : " · ").append("$").append(Formats.tick(t, step, top));
        return b.toString();
    }

    static void axes() {
        System.out.println("--- 7. an axis takes the unit its largest tick needs ---");
        check("to $4T: " + axis(1e12, 4e12), axis(1e12, 4e12).equals("$0 · $1T · $2T · $3T · $4T"));
        check("to $2T by a half: " + axis(.5e12, 2e12), axis(.5e12, 2e12).equals("$0 · $0.5T · $1T · $1.5T · $2T"));
        check("past a thousand trillion: " + axis(5e14, 1e15), axis(2e14, 4e14).equals("$0 · $200T · $400T") && axis(5e14, 1e15).equals("$0 · $500T · $1,000T"));
        check("to $25: " + axis(5, 25), axis(5, 25).equals("$0 · $5 · $10 · $15 · $20 · $25"));
        check("to 15,000 of an index: \"15k\", where it read \"15000.000\"", Formats.tick(15_000, 5_000, 15_000).equals("15k"));
        check("a gridline a hair off zero is \"0\"", Formats.tick(-1e-12, .5, 1.5).equals("0"));
        check("tiny gridlines keep nonzero labels at the precision of the step, including on a trillion axis",
                Formats.tick(1e-18, 5e-19, 2e-18).equals("0.000000000000000001")
                        && Formats.tick(2e-18, 5e-19, 2e-18).equals("0.000000000000000002")
                        && Formats.tick(1e-26, 5e-19, 2e-18).equals("0")
                        && Formats.tick(1e-5, 1e-5, 1e12).equals("0.00000000000000001T"));
        StringBuilder off = new StringBuilder(), units = new StringBuilder(), same = new StringBuilder();
        for (int e = 0; e <= 17; e++) for (double m : new double[] {1, 2, 5}) for (int k = 2; k <= 8; k++) {
            double step = m * Math.pow(10, e), top = step * k;
            java.util.Set<String> letters = new java.util.HashSet<>(), seen = new java.util.HashSet<>();
            for (int i = 1; i <= k; i++) {
                String t = Formats.tick(step * i, step, top);
                double back = readBack(t);
                if (!(Math.abs(back - step * i) <= step * 1e-6)) off.append(' ').append(t).append(" for ").append(step * i);
                letters.add(t.replaceAll("[0-9.,]", ""));
                if (!seen.add(t)) same.append(' ').append(t);
            }
            if (letters.size() != 1) units.append(' ').append(top).append(letters);
        }
        check("every gridline says its own value" + off, off.length() == 0);
        check("...one unit down the whole axis" + units, units.length() == 0);
        check("...and no two say the same" + same, same.length() == 0);
        logAxes();
        // REV-UX8: a rate or an index from a thousand up was cut to three figures, and two months of it read alike.
        check("a reading of a rate, an index or a ratio keeps its decimals at any size, so two months' read apart: \"1234.5678\" and \"1234.5679\", \"1234.567\" and \"1234.568\", \"1234.56x\" and \"1234.57x\"",
                ham.citybuildersim.ui.KeptBench.historyFigure("rate", 1234.5678).equals("1234.5678") && ham.citybuildersim.ui.KeptBench.historyFigure("rate", 1234.5679).equals("1234.5679")
                && ham.citybuildersim.ui.KeptBench.historyFigure("index", 1234.567).equals("1234.567") && ham.citybuildersim.ui.KeptBench.historyFigure("index", 1234.568).equals("1234.568")
                && ham.citybuildersim.ui.KeptBench.historyFigure("ratio", 1234.56).equals("1234.56x") && ham.citybuildersim.ui.KeptBench.historyFigure("ratio", 1234.57).equals("1234.57x")
                && ham.citybuildersim.ui.KeptBench.historyFigure("rate", 1.25).equals("1.2500"));
        java.util.function.DoubleFunction<String> chart = v -> ham.citybuildersim.ui.KeptBench.moneyTick(v, 1e12, 4e12);
        check("the charts' money axis is it: \"$4T\", \"$0\", and \"−$2T\" with the minus before the sign",
                chart.apply(4e12).equals("$4T") && chart.apply(0).equals("$0") && chart.apply(-2e12).equals("−$2T"));
    }

    /** REV-UX8: a log axis passed each gridline as its own axis's top, so "$10k", "$1M" and "$1B" stood on one axis. */
    static void logAxes() {
        java.util.List<String> four = ham.citybuildersim.ui.KeptBench.logMoneyTicks(java.util.List.of(9.0, 10.0, 11.0, 12.0));
        check("a log axis to $1T is in trillions all the way: " + four, four.equals(java.util.List.of("$0.001T", "$0.01T", "$0.1T", "$1T")));
        StringBuilder units = new StringBuilder(), off = new StringBuilder(), wide = new StringBuilder();
        int n = 0;
        for (int low = 0; low <= 14; low++) for (int span = 1; span <= 10; span++) {
            java.util.List<Double> powers = new java.util.ArrayList<>();
            for (int p = low; p <= Math.min(17, low + span); p++) powers.add((double) p);
            java.util.List<String> said = ham.citybuildersim.ui.KeptBench.logMoneyTicks(powers);
            n++;
            java.util.Set<String> letters = new java.util.HashSet<>();
            for (int i = 0; i < said.size(); i++) {
                String t = said.get(i);
                letters.add(t.replaceAll("[0-9.,]", ""));
                double back = readBack(t), is = Math.pow(10, powers.get(i));
                if (!(Math.abs(back - is) <= is * 1e-6)) off.append(' ').append(t).append(" for ").append(is);
                if (t.length() > 9 && span <= 6) wide.append(' ').append(t);
            }
            if (letters.size() != 1) units.append(' ').append(said);
        }
        check("fixture: " + n + " log axes, from one power of ten to ten of them", n == 150);
        check("every gridline of a log axis says its own value" + off, off.length() == 0);
        check("...in one unit down the whole axis" + units, units.length() == 0);
        check("...and fits beside the plot, nine characters, where the axis spans a million or less" + wide, wide.length() == 0);
    }

    static void minus(Formats f) {
        System.out.println("--- 8. the minus is before the sign ---");
        check("\"−$2.0T\", \"−$412\", \"−$0.0238\", \"−US$5.0M\"", f.sum(-2e9).equals("−$2.0T") && f.sum(-.412).equals("−$412")
                && f.amount(-.0000238).equals("−$0.0238") && f.usd(-5e3).equals("−US$5.0M"));
        check("forty cents owed read \"−$0.40\" in prose, and even subcent debts keep their direction in a column",
                f.sum(-.0004).equals("−$0.40") && Formats.cell(-.000001, Formats.Unit.THOUSAND).equals("−<0.1")
                        && Formats.cell(-.0004, Formats.Unit.THOUSAND).equals("−<0.1"));
        Currency was = Currency.writing();
        try {
            Currency.use(Currency.typed("Krona", "KRO", "kr", true));
            check("a sign after the figure: \"−2.0T kr\", \"2.6M kr\"", f.sum(-2e9).equals("−2.0T kr") && f.sum(2.6e3).equals("2.6M kr"));
            check("...and its column's header: \"kr millions\"", Formats.Unit.MILLION.header().equals("kr millions"));
        } finally {
            Currency.use(was);
        }
    }

    static void factors() {
        System.out.println("--- 9. a factor prints three figures at most ---");
        check("\"×30.7k\", \"×341k\", \"×36.5\", \"×1.25\", \"×0.0251\"", Formats.factor(30_698.129).equals("×30.7k") && Formats.factor(341_158.3).equals("×341k")
                && Formats.factor(36.49).equals("×36.5") && Formats.factor(1.2499).equals("×1.25") && Formats.factor(.0251).equals("×0.0251"));
        // REV-UX8: three decimals are not three figures; four ten-thousandths read "×0.000".
        check("a small one keeps its three figures: \"×0.0004\", \"×0.000123\", \"0.0999×\", and \"×0.10\" from a tenth",
                Formats.factor(.0004).equals("×0.0004") && Formats.factor(.00012345).equals("×0.000123") && Formats.times(.0999).equals("0.0999×") && Formats.factor(.09996).equals("×0.10"));
        check("...as a sentence reads it: \"341k×\", \"12.0×\", \"1.00×\"", Formats.times(341_158.3).equals("341k×") && Formats.times(12).equals("12.0×") && Formats.times(1).equals("1.00×"));
        StringBuilder longer = new StringBuilder();
        StringBuilder lost = new StringBuilder();
        for (int e = -6; e <= 14; e++) for (double m : new double[] {1, 1.2345, 9.994, 9.996, 9.99999}) {
            double x = m * Math.pow(10, e);
            String s = Formats.factor(x);
            // Past a tenth a factor is two decimals at most, "×0.12"; under it and over one, what it says is it to half its third figure.
            double back = readBack(s.replace("×", ""));
            if (!(Math.abs(back - x) <= Math.max(x >= .0999 && x < 1 ? .005 : 0, Math.pow(10, Math.floor(Math.log10(x)) - 2) * .5) * (1 + 1e-6))) lost.append(' ').append(s).append(" for ").append(x);
            // Its digits but for the zeros that only hold the place: "×1,230" is three figures.
            if (s.replaceAll("[^0-9]", "").replaceAll("^0+|0+$", "").length() > 3 || s.length() > (x < .001 ? 11 : 8)) longer.append(' ').append(s);
        }
        check("from a millionth to 10^15 none prints a fourth figure" + longer, longer.length() == 0);
        check("...and each reads back as what it is" + lost, lost.length() == 0);
        check("no factor is a dash", Formats.factor(Double.NaN).equals("—") && Formats.times(Double.POSITIVE_INFINITY).equals("—"));
    }

    static void sentences(Formats f) {
        System.out.println("--- 10. a planner's sentence is read in the page's figures ---");
        check("\"would lose $14,155,161.0k a month\" reads \"would lose $14.2B a month\"",
                f.read("would lose $14,155,161.0k a month").equals("would lose $14.2B a month"));
        check("\"($-14,106,717.7k this month)\" reads \"(−$14.1B this month)\"", f.read("($-14,106,717.7k this month)").equals("(−$14.1B this month)"));
        check("\"needs $1,922,909 of its own\" reads \"needs $1.92M of its own\"", f.read("needs $1,922,909 of its own").equals("needs $1.92M of its own"));
        String plain = "3 of 12 firms, 4.5% a year, in 1907; 12k tonnes; $9.50 a head";
        check("what is not money, and a price under ten thousand dollars, stays as it was", f.read(plain).equals(plain)
                && f.read("at $297.45 a tonne, $9,999.50 in all").equals("at $297.45 a tonne, $9,999.50 in all"));
        check("a foreign sum is not the city's and stays", f.read("US$12,345.0k of coal").equals("US$12,345.0k of coal"));
        check("read twice is read once, and no sentence is none", f.read(f.read("would lose $14,155,161.0k a month")).equals("would lose $14.2B a month") && f.read(null) == null);
    }
}
