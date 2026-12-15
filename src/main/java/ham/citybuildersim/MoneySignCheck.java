package ham.citybuildersim;

import ham.citybuildersim.ui.Money;
import ham.citybuildersim.ui.SignFont;
import java.io.OutputStream;
import java.io.PrintStream;
import java.util.ArrayList;
import java.util.List;

/**
 * The money's sign is the city's to choose and place (FM1).
 *
 * WHY THIS EXISTS. Jerus, 2026-11-02: his Rotterdam typed "fRotterdam Guilder"
 * for the sign, because the only sign a city had was the "$" with the money's
 * first letter in front of it. The sign is its own field now, before the figure
 * or after it ("2.6M kr"), and Currency.write() is the one writer of it. Two
 * promises, and a harness for each:
 *
 *   - THE DEFAULT SIGN STAYS IN THE SAME PLACE. Section 1 checks the screen
 *     formatters' precision and placement for the default "$" before.
 *     LongPlaytest compares the historical trace against main's.
 *   - A SIGN AFTER IS WRITTEN EVERYWHERE THE "$" WAS, and nowhere else: section
 *     4 puts a krona after the figure and reads every form back.
 *
 * What it proves, a section each, every one a fixture that causes the condition:
 *
 *   1. "$" before writes the golden table for totals, prices and movements.
 *   2. write() places the sign: before and after, with a space where a letter
 *      touches the figure, and a minus never moved.
 *   3. The qualified sign the save keeps: the initial and the sign where the sign
 *      is one the vault's moneys also use ("$", "¥", "€", "C$"), the sign alone
 *      where it is the city's own ("kr", "zł", "R$"). A page writes one sign
 *      (UX8): it is the foreign money that is marked, by its code where its mark
 *      is the city's sign (ForeignAccounts.markOf()).
 *   4. Every form with "kr" after: no "$", each ends in " kr", the foreign money
 *      is written the same whatever the city's sign is.
 *   5. signProblem() and typed().
 *   6. The save keeps the sign and its place, and a load sets what the static
 *      formatters write.
 *   7. The founding row offers only the signs the interface's font draws
 *      (ui/SignFont; the run says which candidates it dropped), a city founded
 *      with a typed "kr"-after money writes it, and Currency.using() puts back
 *      the money it found, also when its drawing throws.
 */
public class MoneySignCheck {

    private static int fails, checks;

    static void check(String label, boolean ok) { check(label, ok, null); }

    static void check(String label, boolean ok, String detail) {
        checks++;
        System.out.println((ok ? "  ok   " : "  FAIL ") + label + (detail == null || detail.isEmpty() ? "" : " - " + detail));
        if (!ok) fails++;
    }

    /** Model thousands: zero, a fractional loss, whole dollars, k to T and past it, and prices under a dollar. */
    static final double[] V = {0, -0.0004, 0.4, -5, 12.3456, 999.6, 2.6e3, -2.6e6, 1e12, 1.3e15,
        1e-7, 0.0000123, 0.002, -0.002, 0.00099, 9.5, -999.97, 12.34, 1.0, 5e4};

    /** Dollars, for tightMoney(): either side of each place it changes unit. */
    static final double[] D = {0, -0.4, 0.4, 9999, 10000, 99999.5, 999499, 999500, -999600, 1e9 - 1, 999.95e6,
        1e12, 999.95e9, 1.3e15, -2.6e15, 999.96e12};

    /** The old ui.Money.marked(), as it was written before FM1: the reference the "$" before must still equal. */
    static String oldMarked(String prefix, String amount) {
        int at = amount.indexOf('$');
        return at < 0 ? prefix + amount
                : amount.substring(0, at) + prefix + amount.substring(at + 1);
    }

    /** One form of the golden table at one input. */
    static String apply(String form, double x) {
        if (form.startsWith("markedFull ")) return Money.marked(form.substring(11), Money.moneyFull(x));
        if (form.startsWith("marked ")) return Money.marked(form.substring(7), Money.money(x));
        switch (form) {
            case "money":          return Money.money(x);
            case "moneyFull":      return Money.moneyFull(x);
            case "tight":          return Money.tightMoney(x);
            case "cash":           return Money.cash(x);
            case "unitPrice":      return Money.unitPrice(x);
            case "signed":         return Money.signed(x, false);
            case "signedNeg":      return Money.signed(x, true);
            case "signedTight":    return Money.signedTight(x, false);
            case "signedTightNeg": return Money.signedTight(x, true);
            case "usd":            return Money.usd(x);
            case "usdFull":        return Money.usdFull(x);
            case "groundPrice":    return Money.groundPrice(x);
            case "fcash":          return Formats.INSTANCE.cash(x);
            case "famount":        return Formats.INSTANCE.amount(x);
            default: throw new IllegalArgumentException(form);
        }
    }

    /** "$" before, at V (at D for tight): the form's name and one string per input. Formats.cash() keeps its historical trace precision. */
    static final String[][] GOLDEN = {
            {"money", "$0", "−$0.40", "$400", "−$5,000", "$12.3k", "$1.0M", "$2.6M", "−$2.6B", "$1,000T", "$1,300,000T", "$0.0001", "$0.0123", "$2", "−$2", "$0.99", "$9,500", "−$1.0M", "$12.3k", "$1,000", "$50.0M"},
            {"moneyFull", "$0", "−$0.40", "$400", "−$5,000", "$12.3k", "$1.0M", "$2.6M", "−$2.6B", "$1,000T", "$1,300,000T", "$0.0001", "$0.0123", "$2", "−$2", "$0.99", "$9,500", "−$1.0M", "$12.3k", "$1,000", "$50.0M"},
            {"cash", "$0", "−$0.40", "$400.00", "−$5,000.00", "$12,346", "$999,600", "$2.6M", "−$2.6B", "$1,000T", "$1,300,000T", "$0.0001", "$0.0123", "$2.00", "−$2.00", "$0.99", "$9,500.00", "−$999,970", "$12,340", "$1,000.00", "$50.0M"},
            {"unitPrice", "$0", "−$0.40", "$400.00", "−$5,000.00", "$12,346", "$999,600", "$2.6M", "−$2.6B", "$1,000T", "$1,300,000T", "$0.0001", "$0.0123", "$2.00", "−$2.00", "$0.99", "$9,500.00", "−$999,970", "$12,340", "$1,000.00", "$50.0M"},
            {"signed", "$0", "−$0.40", "+$400", "−$5,000", "+$12.3k", "+$1.0M", "+$2.6M", "−$2.6B", "+$1,000T", "+$1,300,000T", "+$0.0001", "+$0.0123", "+$2", "−$2", "+$0.99", "+$9,500", "−$1.0M", "+$12.3k", "+$1,000", "+$50.0M"},
            {"signedNeg", "$0", "+$0.40", "−$400", "+$5,000", "−$12.3k", "−$1.0M", "−$2.6M", "+$2.6B", "−$1,000T", "−$1,300,000T", "−$0.0001", "−$0.0123", "−$2", "+$2", "−$0.99", "−$9,500", "+$1.0M", "−$12.3k", "−$1,000", "−$50.0M"},
            {"signedTight", "$0", "−$0.40", "+$400", "−$5,000", "+$12.3k", "+$1.0M", "+$2.6M", "−$2.6B", "+$1,000T", "+$1,300,000T", "+$0.0001", "+$0.0123", "+$2", "−$2", "+$0.99", "+$9,500", "−$1.0M", "+$12.3k", "+$1,000", "+$50.0M"},
            {"signedTightNeg", "$0", "+$0.40", "−$400", "+$5,000", "−$12.3k", "−$1.0M", "−$2.6M", "+$2.6B", "−$1,000T", "−$1,300,000T", "−$0.0001", "−$0.0123", "−$2", "+$2", "−$0.99", "−$9,500", "+$1.0M", "−$12.3k", "−$1,000", "−$50.0M"},
            {"usd", "US$0", "−US$0.40", "US$400", "−US$5,000", "US$12.3k", "US$1.0M", "US$2.6M", "−US$2.6B", "US$1,000T", "US$1,300,000T", "US$0.0001", "US$0.0123", "US$2", "−US$2", "US$0.99", "US$9,500", "−US$1.0M", "US$12.3k", "US$1,000", "US$50.0M"},
            {"usdFull", "US$0", "−US$0.40", "US$400", "−US$5,000", "US$12.3k", "US$1.0M", "US$2.6M", "−US$2.6B", "US$1,000T", "US$1,300,000T", "US$0.0001", "US$0.0123", "US$2", "−US$2", "US$0.99", "US$9,500", "−US$1.0M", "US$12.3k", "US$1,000", "US$50.0M"},
            {"groundPrice", "$0", "−$4.31", "$4,305.56", "−$53,820", "$132,887", "$10.8M", "$28.0M", "−$28.0B", "$10,800T", "$14,000,000T", "$0.00108", "$0.132", "$21.53", "−$21.53", "$10.66", "$102,257", "−$10.8M", "$132,827", "$10,764", "$538M"},
            {"fcash", "$0.00", "$-0.40", "$400.00", "$-5,000.00", "$12,345.60", "$999,600.00", "$2,600,000", "$-2,600,000,000", "$1,000,000,000,000,000", "$1,300,000T", "$0.00", "$0.01", "$2.00", "$-2.00", "$0.99", "$9,500.00", "$-999,970.00", "$12,340.00", "$1,000.00", "$50,000,000"},
            {"famount", "$0", "−$0.40", "$400.00", "−$5,000.00", "$12,346", "$999,600", "$2.6M", "−$2.6B", "$1,000T", "$1,300,000T", "$0.0001", "$0.0123", "$2.00", "−$2.00", "$0.99", "$9,500.00", "−$999,970", "$12,340", "$1,000.00", "$50.0M"},
            {"tight", "$0", "−$0.40", "$0.40", "$9,999", "$10.0k", "$100k", "$999k", "$1.0M", "−$1.0M", "$1.0B", "$1.0B", "$1.0T", "$1.0T", "$1,300T", "−$2,600T", "$1,000T"},
            {"marked US$", "US$0", "−US$0.40", "US$400", "−US$5,000", "US$12.3k", "US$1.0M", "US$2.6M", "−US$2.6B", "US$1,000T", "US$1,300,000T", "US$0.0001", "US$0.0123", "US$2", "−US$2", "US$0.99", "US$9,500", "−US$1.0M", "US$12.3k", "US$1,000", "US$50.0M"},
            {"marked €", "€0", "−€0.40", "€400", "−€5,000", "€12.3k", "€1.0M", "€2.6M", "−€2.6B", "€1,000T", "€1,300,000T", "€0.0001", "€0.0123", "€2", "−€2", "€0.99", "€9,500", "−€1.0M", "€12.3k", "€1,000", "€50.0M"},
            {"marked ¥", "¥0", "−¥0.40", "¥400", "−¥5,000", "¥12.3k", "¥1.0M", "¥2.6M", "−¥2.6B", "¥1,000T", "¥1,300,000T", "¥0.0001", "¥0.0123", "¥2", "−¥2", "¥0.99", "¥9,500", "−¥1.0M", "¥12.3k", "¥1,000", "¥50.0M"},
            {"marked £", "£0", "−£0.40", "£400", "−£5,000", "£12.3k", "£1.0M", "£2.6M", "−£2.6B", "£1,000T", "£1,300,000T", "£0.0001", "£0.0123", "£2", "−£2", "£0.99", "£9,500", "−£1.0M", "£12.3k", "£1,000", "£50.0M"},
            {"marked CN¥", "CN¥0", "−CN¥0.40", "CN¥400", "−CN¥5,000", "CN¥12.3k", "CN¥1.0M", "CN¥2.6M", "−CN¥2.6B", "CN¥1,000T", "CN¥1,300,000T", "CN¥0.0001", "CN¥0.0123", "CN¥2", "−CN¥2", "CN¥0.99", "CN¥9,500", "−CN¥1.0M", "CN¥12.3k", "CN¥1,000", "CN¥50.0M"},
            {"marked C$", "C$0", "−C$0.40", "C$400", "−C$5,000", "C$12.3k", "C$1.0M", "C$2.6M", "−C$2.6B", "C$1,000T", "C$1,300,000T", "C$0.0001", "C$0.0123", "C$2", "−C$2", "C$0.99", "C$9,500", "−C$1.0M", "C$12.3k", "C$1,000", "C$50.0M"},
            {"marked A$", "A$0", "−A$0.40", "A$400", "−A$5,000", "A$12.3k", "A$1.0M", "A$2.6M", "−A$2.6B", "A$1,000T", "A$1,300,000T", "A$0.0001", "A$0.0123", "A$2", "−A$2", "A$0.99", "A$9,500", "−A$1.0M", "A$12.3k", "A$1,000", "A$50.0M"},
            {"marked CHF ", "CHF 0", "−CHF 0.40", "CHF 400", "−CHF 5,000", "CHF 12.3k", "CHF 1.0M", "CHF 2.6M", "−CHF 2.6B", "CHF 1,000T", "CHF 1,300,000T", "CHF 0.0001", "CHF 0.0123", "CHF 2", "−CHF 2", "CHF 0.99", "CHF 9,500", "−CHF 1.0M", "CHF 12.3k", "CHF 1,000", "CHF 50.0M"},
            {"marked XAU ", "XAU 0", "−XAU 0.40", "XAU 400", "−XAU 5,000", "XAU 12.3k", "XAU 1.0M", "XAU 2.6M", "−XAU 2.6B", "XAU 1,000T", "XAU 1,300,000T", "XAU 0.0001", "XAU 0.0123", "XAU 2", "−XAU 2", "XAU 0.99", "XAU 9,500", "−XAU 1.0M", "XAU 12.3k", "XAU 1,000", "XAU 50.0M"},
            {"markedFull US$", "US$0", "−US$0.40", "US$400", "−US$5,000", "US$12.3k", "US$1.0M", "US$2.6M", "−US$2.6B", "US$1,000T", "US$1,300,000T", "US$0.0001", "US$0.0123", "US$2", "−US$2", "US$0.99", "US$9,500", "−US$1.0M", "US$12.3k", "US$1,000", "US$50.0M"},
    };

    static final PrintStream REAL_OUT = System.out;
    static final PrintStream QUIET = new PrintStream(OutputStream.nullOutputStream());

    /** Runs a piece of the city with the game's own narration off. */
    static <T> T quietly(java.util.function.Supplier<T> work) {
        System.setOut(QUIET);
        try { return work.get(); } finally { System.setOut(REAL_OUT); }
    }

    /** A krona after the figure, the fixture of sections 4 and 6. */
    static Currency krona() { return Currency.typed("Krona", "KRO", "kr", true); }

    /** The forms of one input that write the city's money, for the signs to be read off. */
    static List<String> forms(double x) {
        List<String> out = new ArrayList<>();
        out.add(Money.money(x));
        out.add(Money.moneyFull(x));
        out.add(Money.cash(x));
        out.add(Money.unitPrice(x));
        out.add(Money.signed(x, false));
        out.add(Money.signed(x, true));
        out.add(Money.signedTight(x, false));
        out.add(Formats.INSTANCE.cash(x));
        out.add(Formats.INSTANCE.amount(x));
        return out;
    }

    /** 3, since UX8: the one sign a page writes, and the foreign money's mark where the city's sign is that mark. */
    static void oneSign(Currency yen, Currency eur) {
        try {
            Currency.use(Currency.DANZIK);
            StringBuilder moved = new StringBuilder();
            for (int k = 0; k < ForeignAccounts.MONEYS; k++) if (!ForeignAccounts.markOf(k).equals(ForeignAccounts.MONEY_MARK[k])) moved.append(" ").append(k);
            check("in a \"$\" city each foreign money has its own mark, and no one's is the city's", moved.length() == 0, moved.toString());
            check("...and the sign a page says in its prose is the one its figures carry: Money.ours() and Money.sign()", Money.ours().equals(Money.sign()) && Money.money(5).equals(Money.sign() + "5,000"));
            int euro = ForeignAccounts.moneyIndex("EUR"), jpy = ForeignAccounts.moneyIndex("JPY"), cny = ForeignAccounts.moneyIndex("CNY"), swiss = ForeignAccounts.moneyIndex("CHF");
            Currency.use(eur);
            check("fixture: a city that signs its money \"€\", after", Money.money(5).equals("5,000€") && Money.ours().equals("€"));
            check("...writes the euro of the vault by its code, \"EUR 2.6M\", and the others by their marks",
                    Money.marked(ForeignAccounts.markOf(euro), "2.6M€").equals("EUR 2.6M") && ForeignAccounts.markOf(jpy).equals("¥") && Money.usd(5).equals("US$5,000"));
            Currency.use(yen);
            check("a \"¥\" city writes the yen \"JPY \", the yuan \"CN¥\" as ever", ForeignAccounts.markOf(jpy).equals("JPY ") && ForeignAccounts.markOf(cny).equals("CN¥"));
            Currency.use(new Currency("Crown", "Crowns", "CRO", "CHF", "CHF", false));
            check("a city that signs its money \"CHF\" writes the franc by name, \"Swiss franc 2.6M\"", Money.marked(ForeignAccounts.markOf(swiss), "CHF 2.6M").equals("Swiss franc 2.6M"));
        } finally {
            Currency.use(Currency.DANZIK);
        }
    }

    public static void main(String[] args) throws Exception {
        System.out.println("=== MoneySignCheck: the money's sign, before or after the figure, with the same precision (FM1) ===");
        Currency.use(Currency.DANZIK);
        try {
            sections();
        } finally {
            Currency.use(Currency.DANZIK);
        }
        System.out.println("\n" + checks + " assertions, " + fails + " failed");
        System.exit(fails);
    }

    static void sections() {
        /* ---------------------------------------------------------------- 1 */
        System.out.println("\n--- 1. the \"$\" before writes the golden table ---");
        check("fixture: the static formatters write the Danzik dollar, \"$\" before", Currency.writing().equals(Currency.DANZIK)
                && !Currency.writing().signAfter() && Currency.writing().symbol().equals("$"));
        for (String[] row : GOLDEN) {
            String form = row[0];
            double[] in = form.equals("tight") ? D : V;
            StringBuilder wrong = new StringBuilder();
            for (int i = 0; i < in.length; i++) {
                String got = apply(form, in[i]);
                if (!got.equals(row[i + 1])) wrong.append(" at ").append(in[i]).append(": ").append(got).append(" (was ").append(row[i + 1]).append(")");
            }
            check(form + " writes its " + in.length + " strings", row.length == in.length + 1 && wrong.length() == 0, wrong.toString());
        }
        String[] odd = {"$5", "-$5", "$-5", "$2.6M a month", "+$5", "−$5", "—", "", "US$5", "$5 and $6", "about $5", "$", "5"};
        StringBuilder drift = new StringBuilder();
        for (String mark : ForeignAccounts.MONEY_MARK) {
            for (String text : odd) {
                if (!Money.marked(mark, text).equals(oldMarked(mark, text))) drift.append(" [").append(mark).append("|").append(text).append("]");
            }
        }
        check("marked() with the \"$\" before is the old code's text for every mark and every shape of text", drift.length() == 0, drift.toString());
        check("...the foreign mark placed in the sign's place, a minus staying outside it: \"-$5\" is \"-US$5\", \"$-5\" is \"US$-5\"",
                Money.marked("US$", "-$5").equals("-US$5") && Money.marked("US$", "$-5").equals("US$-5"));

        /* ---------------------------------------------------------------- 2 */
        System.out.println("\n--- 2. write() places the sign ---");
        Currency chf = new Currency("Swiss franc", "Swiss francs", "CHF", "CHF", "CHF", false);
        Currency real = new Currency("Real", "Reais", "BRL", "R$", "R$", false);
        Currency eur = new Currency("Euro", "Euros", "EUR", "€", "A€", true);
        Currency yen = Currency.typed("Tokyo", "TKY", "¥", true);
        Currency tyen = Currency.typed("Tokyo", "TKY", "T¥", true);
        check("a \"$\" before is \"$2.6M\"", Currency.DANZIK.write("2.6M").equals("$2.6M"));
        check("a letter before gets a space: \"CHF 2.6M\"", chf.write("2.6M").equals("CHF 2.6M"));
        check("a sign ending in a symbol does not: \"R$2.6M\"", real.write("2.6M").equals("R$2.6M"));
        check("a letter after gets a space: \"2.6M kr\"", krona().write("2.6M").equals("2.6M kr"));
        check("a symbol after does not: \"2.6M€\"", eur.write("2.6M").equals("2.6M€"));
        check("a sign that starts with a letter, after, does: \"2.6M T¥\"; the yen alone does not",
                tyen != null && tyen.write("2.6M").equals("2.6M T¥") && yen.write("2.6M").equals("2.6M¥"));
        check("write() never moves a minus: \"$\" before writes \"-5\" as \"$-5\", as String.format(\"$%,.0f\", -5.0) printed",
                Currency.DANZIK.write("-5").equals("$-5") && Currency.DANZIK.write("-5").equals(String.format("$%,.0f", -5.0)));
        check("...a sign after leaves it in front of the figure: \"-5 kr\"; a caller's \"-\" + write(\"5\") is \"-$5\"",
                krona().write("-5").equals("-5 kr") && ("-" + Currency.DANZIK.write("5")).equals("-$5"));

        /* ---------------------------------------------------------------- 3 */
        System.out.println("\n--- 3. the qualified sign ---");
        String[] needs = {"$", "¥", "€", "£", "C$", "A$", "S$"};
        String[] alone = {"kr", "zł", "R$", "Kč", "Fr", "₹"};
        StringBuilder bad = new StringBuilder();
        for (String s : needs) if (!Currency.needsLetter(s) || !Currency.qualifiedFor("Tokyo", s).equals("T" + s)) bad.append(" ").append(s);
        check("a sign the vault's moneys use takes the money's initial: $ ¥ € £ C$ A$ S$", bad.length() == 0, bad.toString());
        bad.setLength(0);
        for (String s : alone) if (Currency.needsLetter(s) || !Currency.qualifiedFor("Tokyo", s).equals(s)) bad.append(" ").append(s);
        check("a sign of the city's own stands alone: kr zł R$ Kč Fr ₹", bad.length() == 0, bad.toString());
        check("the Danzik dollar's is \"D$\", a derived money's the city's initial and \"$\": \"A$\" for Arden",
                Currency.DANZIK.qualifiedSymbol().equals("D$") && Currency.fromCityName("Arden").qualifiedSymbol().equals("A$"));
        check("a typed money with the old two arguments keeps the initial and \"$\", the sign before",
                Currency.typed("Krona", "KRO").qualifiedSymbol().equals("K$") && !Currency.typed("Krona", "KRO").signAfter());
        oneSign(yen, eur);

        /* ---------------------------------------------------------------- 4 */
        System.out.println("\n--- 4. every form with \"kr\" after ---");
        Currency kr = krona();
        check("fixture: a krona, \"kr\" after, which stands alone when qualified",
                kr != null && kr.signAfter() && kr.symbol().equals("kr") && kr.qualifiedSymbol().equals("kr"));
        try {
            List<String> dollarUsd = new ArrayList<>();
            for (double x : V) dollarUsd.add(Money.usd(x) + "|" + Money.usdFull(x));
            Currency.use(kr);
            check("the formatters write the krona", Currency.writing().equals(kr) && Money.money(5).equals("5,000 kr"));
            StringBuilder dollars = new StringBuilder(), notKr = new StringBuilder(), usdDiffers = new StringBuilder();
            for (int i = 0; i < V.length; i++) {
                double x = V[i];
                for (String s : forms(x)) {
                    if (s.indexOf('$') >= 0) dollars.append(" ").append(s);
                    String bare = s.replaceFirst("^[+\\-−]", "");
                    if (!bare.endsWith(" kr")) notKr.append(" ").append(s);
                }
                if (!(Money.usd(x) + "|" + Money.usdFull(x)).equals(dollarUsd.get(i))) usdDiffers.append(" usd(").append(x).append(")");
                for (String mark : ForeignAccounts.MONEY_MARK) {
                    String here = Money.marked(mark, Money.money(x));
                    Currency.use(Currency.DANZIK);
                    String there = Money.marked(mark, Money.money(x));
                    Currency.use(kr);
                    if (!here.equals(there)) usdDiffers.append(" marked(").append(mark).append(", ").append(x).append("): ").append(here).append(" against ").append(there);
                }
            }
            check("no \"$\" in money, moneyFull, cash, unitPrice, signed, signedTight, Formats.cash and amount, at all " + V.length + " values", dollars.length() == 0, dollars.toString());
            check("...each ends in \" kr\" (a \"+\", \"-\" or \"−\" in front of it)", notKr.length() == 0, notKr.toString());
            check("usd() and usdFull() are what a \"$\" city writes, and marked(mark, money(x)) for each of the nine marks", usdDiffers.length() == 0, usdDiffers.toString());
            check("a minus stays in front: \"−5,000 kr\", \"−5,000 kr\" and \"+5,000 kr\"",
                    Money.money(-5).equals("−5,000 kr") && Money.signed(-5, false).equals("−5,000 kr") && Money.signed(5, false).equals("+5,000 kr"));
            check("a fractional movement keeps its direction, and exact zero has none",
                    Money.money(-0.0004).equals("−0.40 kr") && Money.signed(-0.0004, true).equals("+0.40 kr")
                            && Money.signed(1e-18, true).equals("−0.000000000000001 kr") && Money.signed(-0.0, true).equals("0 kr")
                            && Money.signed(Double.NaN, true).equals("—"));
            check("the foreign mark takes the sign's place: \"-5 kr\" is \"-US$5\", \"2.6M kr a month\" is \"US$2.6M a month\"",
                    Money.marked("US$", "-5 kr").equals("-US$5") && Money.marked("US$", "2.6M kr a month").equals("US$2.6M a month"));
            check("...a mark that carries its own space keeps it: \"CHF 2.6M\"; no sign found, the mark and the text",
                    Money.marked("CHF ", "2.6M kr").equals("CHF 2.6M") && Money.marked("US$", "—").equals("US$—"));
            check("the city's own sign as the mark (the screens' marked(sym(), shown)) keeps its place: \"2.6M kr\", not \"kr2.6M\"",
                    Money.marked("kr", "2.6M kr").equals("2.6M kr") && Money.marked("kr", "-5 kr").equals("-5 kr"));
            Currency yenAfter = Currency.typed("Tokyo yen", "TOK", "¥", true);
            Currency.use(yenAfter);
            check("...and a symbol's: a yen after, \"2.6M¥\" marked \"¥\" is \"2.6M¥\"; \"US$\" still goes in front",
                    yenAfter != null && Money.marked("¥", "2.6M¥").equals("2.6M¥") && Money.marked("US$", "2.6M¥").equals("US$2.6M"));
            Currency.use(chf);
            check("...and a letter's before keeps its space: \"CHF 2.6M\", not \"CHF2.6M\"", Money.marked("CHF", "CHF 2.6M").equals("CHF 2.6M"));
            Currency.use(kr);
            check("isZero(money(0)) is true and isZero(money(5)) false", Money.isZero(Money.money(0)) && !Money.isZero(Money.money(5)));
            check("write(), ours() and sign() speak for the city: \"12 kr\", \"kr\", \"kr\"",
                    Money.write("12").equals("12 kr") && Money.ours().equals("kr") && Money.sign().equals("kr"));
            Currency.use(Currency.DANZIK);
            check("...and with the \"$\" before: isZero(money(0)) true, isZero(money(5)) false, \"$12\", \"$\", \"$\"",
                    Money.isZero(Money.money(0)) && !Money.isZero(Money.money(5)) && Money.write("12").equals("$12")
                            && Money.ours().equals("$") && Money.sign().equals("$"));
            Currency.use(chf);
            check("a letter before, \"CHF\": \"CHF 2.6M\" marked is \"US$2.6M\", \"-CHF 5\" is \"-US$5\"",
                    Money.marked("US$", "CHF 2.6M").equals("US$2.6M") && Money.marked("US$", "-CHF 5").equals("-US$5"));
            Currency.use(eur);
            check("a symbol after: \"2.6M€\" marked is \"US$2.6M\"", Money.marked("US$", "2.6M€").equals("US$2.6M"));
            Currency.use(tyen);
            check("a letter-first sign after: \"2.6M T¥ a month\" marked is \"US$2.6M a month\"", Money.marked("US$", "2.6M T¥ a month").equals("US$2.6M a month"));
        } finally {
            Currency.use(Currency.DANZIK);
        }
        check("the Danzik dollar is back for what comes after", Currency.writing() == Currency.DANZIK);

        /* ---------------------------------------------------------------- 5 */
        System.out.println("\n--- 5. signProblem() and typed() ---");
        String astral = "𝔸𝔹𝔺";   // three letters outside the BMP: three characters, six chars
        String[] fine = {"$", "kr", "zł", "CHF", "T¥", "€", "R$", "₹", " kr ", astral};
        StringBuilder rejected = new StringBuilder();
        for (String s : fine) if (Currency.signProblem(s) != null) rejected.append(" [").append(s).append("]");
        check("a sign of one to three characters passes ($ kr zł CHF T¥ € R$ ₹, trimmed, three letters outside the BMP)", rejected.length() == 0, rejected.toString());
        String[] refused = {null, "", "   ", "ABCD", astral + "𝔻", "1", "k1", "k r", "+", "-", "−", ".", ",", "k,r", "US$", " 1"};
        StringBuilder let = new StringBuilder();
        for (String s : refused) if (Currency.signProblem(s) == null) let.append(" [").append(s).append("]");
        check("empty, longer than " + Currency.MAX_SIGN_LENGTH + ", a digit, a space, + - − . , and the foreign US$ are refused", let.length() == 0, let.toString());
        check("MAX_SIGN_LENGTH is three", Currency.MAX_SIGN_LENGTH == 3);
        check("a refusal says why in a sentence", Currency.signProblem("").endsWith(".") && Currency.signProblem("ABCD").contains(String.valueOf(Currency.MAX_SIGN_LENGTH))
                && Currency.signProblem("US$").contains("US$"));
        Currency typedKr = Currency.typed("Krona", "kro", " kr ", true);
        check("typed(name, code, sign, after) takes the sign trimmed and its place, the code upper-cased",
                typedKr != null && typedKr.symbol().equals("kr") && typedKr.qualifiedSymbol().equals("kr") && typedKr.signAfter() && typedKr.code().equals("KRO")
                        && typedKr.name().equals("Krona") && typedKr.plural().equals("Kronas"));
        check("...with a sign that needs the letter, the initial in front of it: \"T¥\"", yen != null && yen.symbol().equals("¥") && yen.qualifiedSymbol().equals("T¥") && yen.signAfter());
        check("...null when the sign, the name or the code does not pass",
                Currency.typed("Krona", "KRO", "k1", true) == null && Currency.typed("Krona", "KRO", "", false) == null
                        && Currency.typed("", "KRO", "kr", true) == null && Currency.typed("Krona", "KR", "kr", true) == null
                        && Currency.typed("Krona", "KRO", "US$", false) == null);
        check("the old typed(name, code) is the \"$\" before", Currency.typed("Krona", "KRO").equals(Currency.typed("Krona", "KRO", "$", false)));
        check("a money's place is part of what it is: kr after is not kr before",
                !Currency.typed("Krona", "KRO", "kr", true).equals(Currency.typed("Krona", "KRO", "kr", false))
                        && Currency.typed("Krona", "KRO", "kr", true).equals(Currency.typed("Krona", "KRO", "kr", true))
                        && Currency.typed("Krona", "KRO", "kr", true).hashCode() == Currency.typed("Krona", "KRO", "kr", true).hashCode());
        check("a currency with no place given is before", !Currency.DANZIK.signAfter() && !new Currency("a", "as", "AAA", "$", "A$").signAfter());

        /* ---------------------------------------------------------------- 6 */
        System.out.println("\n--- 6. the save keeps the sign and its place ---");
        GameFiles files = GameFiles.scratch("moneysigncheck");
        Founding nordby = Founding.custom("Nordby", 62_500, 12_500, .02).withCurrency(krona());
        Game saved = quietly(() -> { Game g = new Game(files, nordby); g.run(); return g; });
        check("fixture: a city founded with the krona; the formatters write it", saved.getCurrency().equals(krona()) && Currency.writing().equals(krona()));
        check("saved", quietly(() -> saved.saveGame(10, "Nordby")).ok);
        Currency.use(Currency.DANZIK);
        Game back = quietly(() -> { Game g = new Game(files); g.loadGameSave(10); return g; });
        Currency c = back.getCurrency();
        check("the load reads the place back: kr, after, qualified \"kr\"", back.getLoadFailure() == null && c.signAfter() && c.symbol().equals("kr") && c.qualifiedSymbol().equals("kr"), String.valueOf(back.getLoadFailure()));
        check("...the whole money, as it was founded", c.equals(saved.getCurrency()));
        check("...and Currency.writing() after the load is that money", Currency.writing().equals(c) && Money.money(5).equals("5,000 kr"));
        Currency.use(Currency.DANZIK);
        Game danzik = quietly(() -> { Game g = new Game(files, Founding.defaults()); g.run(); return g; });
        check("a city on the default founding writes \"$\" before, and founding it sets the formatters to it",
                !danzik.getCurrency().signAfter() && Currency.writing().equals(danzik.getCurrency()) && danzik.getCurrency().symbol().equals("$") && Money.money(5).equals("$5,000"));
        check("saved", quietly(() -> danzik.saveGame(10, "Danzik")).ok);
        Game again = quietly(() -> { Game g = new Game(files); g.loadGameSave(10); return g; });
        check("...and loaded, the default comes back with its \"$\" before the figure",
                !again.getCurrency().signAfter() && again.getCurrency().symbol().equals("$") && Currency.writing().equals(again.getCurrency()));
        DataSave older = new com.google.gson.Gson().fromJson("{\"currencyName\":\"Krona\",\"currencyPlural\":\"Kronas\",\"currencyCode\":\"KRO\","
                + "\"currencySymbol\":\"$\",\"currencyQualified\":\"K$\"}", DataSave.class);
        check("a save from before FM1 has no place on file and reads before", !older.getFounding(.02).getCurrency().signAfter() && older.getFounding(.02).getCurrency().symbol().equals("$"));

        /* ---------------------------------------------------------------- 7 */
        System.out.println("\n--- 7. the founding row offers the signs the font draws; a founded city writes its sign; using() puts the money back ---");
        List<String> offered = SignFont.offered();
        List<String> dropped = new ArrayList<>(SignFont.CANDIDATES);
        dropped.removeAll(offered);
        System.out.println("  the font drops " + (dropped.isEmpty() ? "none" : dropped + "") + " of its " + SignFont.CANDIDATES.size() + " candidates");
        check("fixture: the font can refuse a sign - a Chinese character and a money bag are not in Plex",
                !SignFont.draws("中") && !SignFont.draws("💰") && SignFont.draws("kr"));
        check("every sign the founding row offers is one the font draws", !offered.isEmpty() && offered.stream().allMatch(SignFont::draws), offered.toString());
        check("every candidate it dropped is one the font refuses", dropped.stream().noneMatch(SignFont::draws), dropped.toString());
        List<String> kept = new ArrayList<>(SignFont.CANDIDATES);
        kept.retainAll(offered);
        check("...the offered ones are the candidates in their own order", kept.equals(offered));
        check("\"$\", \"€\", \"£\", \"¥\" and \"kr\" are offered", offered.containsAll(List.of("$", "€", "£", "¥", "kr")), offered.toString());

        Currency krFounded = krona();
        GameFiles founded = GameFiles.scratch("moneysigncheck-founded");
        try {
            Currency.use(Currency.DANZIK);
            Founding withKr = Founding.custom("Nordby", 62_500, 12_500, .02).withCurrency(krFounded);
            Game city = quietly(() -> { Game g = new Game(founded, withKr); g.run(); return g; });
            check("a city founded with a typed \"kr\"-after money has its place", city.getCurrency().signAfter() && city.getCurrency().symbol().equals("kr"));
            check("...and the static formatters write that money once it is founded", Currency.writing().equals(city.getCurrency()) && Money.money(5).equals("5,000 kr"));
        } finally {
            Currency.use(Currency.DANZIK);
        }

        Currency inside = Currency.using(krFounded, Currency::writing);
        check("using() draws in the money it is given", inside.equals(krFounded));
        check("...and restores the one it found", Currency.writing().equals(Currency.DANZIK));
        Currency.use(krFounded);
        String drawn = Currency.using(Currency.DANZIK, () -> Money.money(5));
        check("...whichever that was: a drawing of the \"$\" inside a krona's window", drawn.equals("$5,000") && Currency.writing().equals(krFounded));
        boolean thrown = false;
        try {
            Currency.using(Currency.DANZIK, () -> { throw new IllegalStateException("the drawing failed"); });
        } catch (IllegalStateException e) {
            thrown = true;
        }
        check("...also when the drawing throws, and the throw is the caller's", thrown && Currency.writing().equals(krFounded));
        Currency.use(Currency.DANZIK);
    }
}
