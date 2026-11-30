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
                if (!figure.matches(past ? "\\d{1,3}(,\\d{3})*T" : "\\d{1,3}(\\.\\d{1,2})?[kMBT]|\\d{1,3}|\\d,\\d{3}")) shape.append(' ').append(text);
                double back = readBack(figure);
                double off = dollars < Formats.WHOLE_UNTIL ? .5 : Math.pow(10, Math.floor(Math.log10(dollars)) - 2) * .5;
                if (!(Math.abs(back - dollars) <= off * (1 + 1e-6))) wrong.append(' ').append(text).append(" for ").append(dollars);
                if (!past && dollars >= Formats.WHOLE_UNTIL && digits(figure) > 3) longer.append(' ').append(text);
            }
        }
        check("fixture: " + n + " figures of nineteen magnitudes were written", n > 200);
        check("each is whole dollars under ten thousand, then one to three digits and one of k, M, B, T" + shape, shape.length() == 0);
        check("each reads back as what it is, to half of its third figure" + wrong, wrong.length() == 0);
        check("no one prints more than three figures before its unit" + longer, longer.length() == 0);
        check("\"$412\", \"$8,736\", \"$98.4k\", \"$948M\", \"$1.02T\"", f.dollars(412).equals("$412") && f.dollars(8736).equals("$8,736")
                && f.dollars(98_432).equals("$98.4k") && f.dollars(947_800_000).equals("$948M") && f.dollars(1.0234e12).equals("$1.02T"));
        check("a third figure that says nothing is dropped, \"$2.0T\"; \"$25.0M\" keeps it", f.dollars(2e12).equals("$2.0T") && f.dollars(25e6).equals("$25.0M"));
        check("a figure is rounded before its unit is chosen: 999.97B is \"$1.0T\" and 9,999.7 is \"$10.0k\"",
                f.dollars(999.97e9).equals("$1.0T") && f.dollars(9999.7).equals("$10.0k"));
        check("a thousand trillion is \"$1,000T\", 10^18 \"$1,000,000T\", and nothing is a \"Q\"",
                f.dollars(1e15).equals("$1,000T") && f.dollars(1e18).equals("$1,000,000T"));
        check("no sum is \"$0\", a figure that is not a number is a dash", f.sum(0).equals("$0") && f.sum(Double.NaN).equals("—") && f.sum(Double.NEGATIVE_INFINITY).equals("—"));
    }

    static void prices(Formats f) {
        System.out.println("--- 5. a price keeps its cents under $100 and three figures under $1 ---");
        check("\"$41.20\", \"$0.75\", \"$0.0238\", \"$0.000123\"",
                f.amount(.0412).equals("$41.20") && f.amount(.00075).equals("$0.75") && f.amount(.0000238).equals("$0.0238") && f.amount(.000000123).equals("$0.000123"));
        check("from a hundred dollars it is a sum: \"$297\", \"$11.5k\"", f.amount(.2967).equals("$297") && f.amount(11.45416).equals("$11.5k"));
        check("99.996 is \"$100\" and 0.9996 is \"$1.00\": rounded before the shape is chosen", f.amount(.099996).equals("$100") && f.amount(.0009996).equals("$1.00"));
        check("a share of $9.4382 reads \"$9.44\", where a sum reads \"$9\"", f.amount(.0094382).equals("$9.44") && f.sum(.0094382).equals("$9"));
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
        StringBuilder wide = new StringBuilder(), poor = new StringBuilder(), mixed = new StringBuilder();
        for (int e = 0; e <= 16; e++) for (double m : new double[] {1, 2.5, 9.99999}) {
            double top = m * Math.pow(10, e);
            Formats.Unit unit = Formats.Unit.ofColumn(top, -top / 3, Double.NaN);
            String shown = Formats.cell(top / 1000, unit);
            if (shown.length() > 8) wide.append(' ').append(shown);
            if (unit != Formats.Unit.ONE && digits(shown) < 3) poor.append(' ').append(shown);
            for (double part : new double[] {1, .5, .01, .00001}) if (Formats.cell(top * part / 1000, unit).matches(".*[kMBTQ$].*")) mixed.append(' ').append(top * part);
        }
        check("from $1 to $10^17 the largest fits eight characters" + wide, wide.length() == 0);
        check("...and prints three figures at least in every unit but the dollar" + poor, poor.length() == 0);
        check("...and no figure of a column carries a letter or a sign of its own" + mixed, mixed.length() == 0);
        check("past it the trillion is the last unit", Formats.Unit.ofColumn(1e18) == Formats.Unit.TRILLION);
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
        java.util.function.DoubleFunction<String> chart = v -> ham.citybuildersim.ui.KeptBench.moneyTick(v, 1e12, 4e12);
        check("the charts' money axis is it: \"$4T\", \"$0\", and \"−$2T\" with the minus before the sign",
                chart.apply(4e12).equals("$4T") && chart.apply(0).equals("$0") && chart.apply(-2e12).equals("−$2T"));
    }

    static void minus(Formats f) {
        System.out.println("--- 8. the minus is before the sign ---");
        check("\"−$2.0T\", \"−$412\", \"−$0.0238\", \"−US$5.0M\"", f.sum(-2e9).equals("−$2.0T") && f.sum(-.412).equals("−$412")
                && f.amount(-.0000238).equals("−$0.0238") && f.usd(-5e3).equals("−US$5.0M"));
        check("a figure that reads nothing has no minus: \"$0\", and \"0.0\" in a column", f.sum(-.0004).equals("$0") && Formats.cell(-.0004, Formats.Unit.THOUSAND).equals("0.0"));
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
        check("\"×30.7k\", \"×341k\", \"×36.5\", \"×1.25\", \"×0.025\"", Formats.factor(30_698.129).equals("×30.7k") && Formats.factor(341_158.3).equals("×341k")
                && Formats.factor(36.49).equals("×36.5") && Formats.factor(1.2499).equals("×1.25") && Formats.factor(.0251).equals("×0.025"));
        check("...as a sentence reads it: \"341k×\", \"12.0×\", \"1.00×\"", Formats.times(341_158.3).equals("341k×") && Formats.times(12).equals("12.0×") && Formats.times(1).equals("1.00×"));
        StringBuilder longer = new StringBuilder();
        for (int e = -3; e <= 14; e++) for (double m : new double[] {1, 1.2345, 9.994, 9.996, 9.99999}) {
            double x = m * Math.pow(10, e);
            String s = Formats.factor(x);
            // Its digits but for the zeros that only hold the place: "×1,230" is three figures.
            if (s.replaceAll("[^0-9]", "").replaceAll("^0+|0+$", "").length() > 3 || s.length() > 8) longer.append(' ').append(s);
        }
        check("from a thousandth to 10^15 none prints a fourth figure" + longer, longer.length() == 0);
        check("no factor is a dash", Formats.factor(Double.NaN).equals("—") && Formats.times(Double.POSITIVE_INFINITY).equals("—"));
    }

    static void sentences(Formats f) {
        System.out.println("--- 10. a planner's sentence is read in the page's figures ---");
        check("\"would lose $14,155,161.0k a month\" reads \"would lose $14.2B a month\"",
                f.read("would lose $14,155,161.0k a month").equals("would lose $14.2B a month"));
        check("\"($-14,106,717.7k this month)\" reads \"(−$14.1B this month)\"", f.read("($-14,106,717.7k this month)").equals("(−$14.1B this month)"));
        check("\"needs $1,922,909 of its own\" reads \"needs $1.92M of its own\"", f.read("needs $1,922,909 of its own").equals("needs $1.92M of its own"));
        String plain = "3 of 12 firms, 4.5% a year, in 1907; 12k tonnes; $9.50 a head";
        check("what is not money, and a price under a hundred dollars, stays as it was", f.read(plain).equals(plain));
        check("a foreign sum is not the city's and stays", f.read("US$12,345.0k of coal").equals("US$12,345.0k of coal"));
        check("read twice is read once, and no sentence is none", f.read(f.read("would lose $14,155,161.0k a month")).equals("would lose $14.2B a month") && f.read(null) == null);
    }
}
