package ham.citybuildersim;

import java.text.NumberFormat;
import java.util.Locale;

/**
 * The formats the game's figures are written in, without the toolkit: money,
 * a percentage, a count with its unit, an axis's tick, a factor.
 *
 * Sector.operations() hands the screens lines of text, and a sector class
 * must not import JavaFX to write them, so what both sides print is kept here
 * and ui.Money, the screens' names for it, calls this (UX8; until then it
 * held shapes of its own, and five more classes theirs).
 */
public final class Formats {

    public static final Formats INSTANCE = new Formats();

    /** Past this absolute proportion (1,000%), show a multiple or a compound yearly change (SX1). */
    public static final double LARGE_PERCENT = 10;

    private final NumberFormat whole = NumberFormat.getIntegerInstance(Locale.CANADA);
    private final NumberFormat money = NumberFormat.getNumberInstance(Locale.CANADA);

    private Formats() {
        money.setMinimumFractionDigits(2);
        money.setMaximumFractionDigits(2);
    }

    /* =====================================================================
       THE FIGURES READ ONE WAY (UX8)

       Jerus, on the pages: "i think its better to add the UI so that everyone
       shows whether its thousands or millions, so yes to it coherent". UX1's
       audit found the same money drawn five ways: "$14,155,161.0k" on a card,
       "16,765,275.6" in a statement, "$1000000B" on an axis, "$2.2Q" and
       "$16.8T" in text, the minus before the sign or after it.

       So a figure of money is written here and nowhere else, the model's and
       the screens' (ui.Money) alike, in the four shapes a page has:

         - IN TEXT, figure(): the dollar, whole, under ten thousand of them
           ("$412", "$8,736"); from there three significant figures in the
           unit they need, k, M, B or T ("$98.4k", "$948M", "$1.02T"), and
           past a thousand trillion still T, grouped ("$1,320T"). Two names
           for it, by what is counted: sum() is a total, whole dollars down
           to "$0"; amount() is a price, what somebody sets or pays for one
           of a thing, and what tells two of them apart is kept: the cents
           under ten thousand dollars, every dollar under a million
           ("$10,049"), three figures under one ("$0.0238"). paid() is what
           was paid for so many: one's is a price, several's a total.
         - IN A COLUMN, cell(): the column's one Unit, said once in its header,
           with separators and a tenth of the unit, so its figures line up;
           an entry under that is "<0.1", and a table with a sum says it is
           rounded (Unit.rounded()).
         - ON AN AXIS, tick(): the unit its largest tick needs.
         - A FACTOR, factor(): three figures, "×30.7k".

       The minus is a true one and always before the sign ("−$2.0T").
       cash() is not for a page: see there.
       ===================================================================== */

    /** The whole dollars a figure in text is written with before it takes a unit: under ten thousand, "$8,736" is as short as "$8.74k" and says more. */
    public static final double WHOLE_UNTIL = 10_000;

    /** A price under this many dollars is written to the cent, which tells two bids or two goods apart ("$100.04", "$100.05"); from here to PRICE_WHOLE_UNTIL it is written to the dollar. */
    public static final double CENTS_UNTIL = WHOLE_UNTIL;

    /** A price takes a unit from this many dollars and never under it: one share, bond, unit or building is sold for "$10,001" or "$10,049", and "$10.0k" would be both. Totals and axes alone scale under it. */
    public static final double PRICE_WHOLE_UNTIL = 1_000_000;

    /** Money under this many dollars is none: half a cent, the arithmetic's dust and not an entry. */
    public static final double HALF_A_CENT = .005;

    /** The most of its unit a column's largest figure may be, so that it and its tenth fit eight characters: "99,999.9". */
    public static final double COLUMN_MOST = 100_000;

    /** A unit a figure of money is read in, the trillion the largest: a figure past it is still in trillions. */
    public enum Unit {
        ONE(1, "", ""), THOUSAND(1e3, "k", "thousands"), MILLION(1e6, "M", "millions"),
        BILLION(1e9, "B", "billions"), TRILLION(1e12, "T", "trillions");

        /** Its size, its letter after a figure ("k"), and its word in a header ("thousands", nothing for the dollar itself). */
        public final double size;
        public final String letter, words;

        Unit(double size, String letter, String words) { this.size = size; this.letter = letter; this.words = words; }

        /** The unit a figure of this size is written in, the dollar until WHOLE_UNTIL. The figure is rounded first, so 999.97B is a trillion and not a thousand billion. */
        public static Unit of(double size) {
            double a = Math.abs(size);
            if (Math.round(a) < WHOLE_UNTIL) return ONE;
            a = threeFigures(a);
            return a >= TRILLION.size ? TRILLION : a >= BILLION.size ? BILLION : a >= MILLION.size ? MILLION : THOUSAND;
        }

        /** The one unit of a column whose largest figure is this many dollars: the smallest that keeps it under COLUMN_MOST. Figures that are not numbers take no part. */
        public static Unit ofColumn(double... dollars) {
            double most = 0;
            for (double d : dollars) if (Double.isFinite(d)) most = Math.max(most, Math.abs(d));
            for (Unit u : values()) if (Math.round(most / u.size * 10) < COLUMN_MOST * 10) return u;
            return TRILLION;
        }

        /** ...whose rows are these, in thousands as the model counts. EVERY row of it and not its totals alone: a total nets what its rows do not. */
        public static Unit ofRows(double... thousands) {
            double most = 0;
            for (double t : thousands) if (Double.isFinite(t)) most = Math.max(most, Math.abs(t));
            return ofColumn(most * 1000);
        }

        /** A column's header in the city's money: "$", "$ millions". */
        public String header() { return header(Currency.writing().symbol()); }

        /** ...in a money with another mark: "US$ millions". */
        public String header(String mark) { return this == ONE ? mark.trim() : mark.trim() + " " + words; }

        /**
         * What a table with a sum in it says once, at its head: "in $ millions, rounded". Each entry is rounded by itself, as in any
         * published statement, so the last digit of a sum may be off by the rounding: 100.0 and 100.0 under a total of 200.1.
         */
        public String rounded() { return "in " + roundedHeader(); }

        /** ...as a column's head: "$ millions, rounded". */
        public String roundedHeader() { return header() + ", rounded"; }
    }

    /** A positive number to three significant figures. */
    private static double threeFigures(double a) {
        if (!(a > 0) || Double.isInfinite(a)) return a;
        return new java.math.BigDecimal(a).round(new java.math.MathContext(3, java.math.RoundingMode.HALF_UP)).doubleValue();
    }

    /** One to three digits and their decimals to three figures: "948", "98.4", "1.02", and "2.0" where the third says nothing. */
    private static String three(double v) {
        if (v >= 1000) return String.format(Locale.ROOT, "%,.0f", v);
        if (v >= 100) return String.format(Locale.ROOT, "%.0f", v);
        if (v >= 10)  return String.format(Locale.ROOT, "%.1f", v);
        String two = String.format(Locale.ROOT, "%.2f", v);
        return two.endsWith("0") ? two.substring(0, two.length() - 1) : two;
    }

    /** How big a number is, in text and with no sign of any kind: "412", "8,736", "98.4k", "1.02T", "1,320T". */
    public static String figure(double size) {
        double a = Math.abs(size);
        Unit u = Unit.of(a);
        return u == Unit.ONE ? String.format(Locale.ROOT, "%,d", Math.round(a)) : three(threeFigures(a) / u.size) + u.letter;
    }

    /** A price's figure, with no sign: figure() from PRICE_WHOLE_UNTIL, under it the dollars ("10,049"), under CENTS_UNTIL the cents ("41.20", "297.45"), and under one dollar three figures, down to the cent at least ("0.75", "0.0238"). */
    public static String priceFigure(double dollars) {
        double a = Math.abs(dollars);
        if (Math.round(a) >= PRICE_WHOLE_UNTIL) return figure(a);
        if (Math.round(a * 100) >= CENTS_UNTIL * 100) return String.format(Locale.ROOT, "%,d", Math.round(a));
        if (Math.round(a * 1000) >= 1000) return String.format(Locale.ROOT, "%,.2f", a);
        if (a == 0) return "0";
        java.math.BigDecimal shown = new java.math.BigDecimal(a).round(new java.math.MathContext(3, java.math.RoundingMode.HALF_UP)).stripTrailingZeros();
        return (shown.scale() < 2 ? shown.setScale(2) : shown).toPlainString();
    }

    /** Whether a figure as written says more than nothing. */
    private static boolean says(String figure) { return figure.codePoints().anyMatch(c -> c >= '1' && c <= '9'); }

    /** A figure with the city's sign around it and a minus before both, for one under nothing; a figure that reads nothing has no minus. */
    private static String signed(double value, String figure) { return signed(value, figure, Currency.writing()); }

    private static String signed(double value, String figure, Currency own) {
        return (value < 0 && says(figure) ? "−" : "") + own.write(figure);
    }

    /** A sum of money, in thousands as the model counts: "$412", "$8,736", "−$98.4k", "$1.02T"; "—" for one that is not a number. The sign is the city's, where the city puts it (Currency.writing()). */
    public String sum(double thousands) { return dollars(thousands * 1000); }

    /** ...of a figure that is in dollars already. */
    public String dollars(double dollars) {
        return Double.isFinite(dollars) ? signed(dollars, figure(dollars)) : "—";
    }

    /**
     * A price, in thousands: a sum()'s shape from PRICE_WHOLE_UNTIL, under it
     * every dollar, "$10,049", its cents under CENTS_UNTIL, "$41.20", and its
     * three figures under a dollar, "$0.0238" (a pump price of 1900).
     */
    public String amount(double thousands) { return amount(thousands, Currency.writing()); }

    /** An amount in prose, keeping cents under CENTS_UNTIL and compact units for larger totals. */
    public String reported(double thousands) { return reported(thousands, Currency.writing()); }

    /** What this many of a thing cost, in thousands: one's is its price, several's a total. */
    public String paid(double thousands, long n) { return n == 1 ? amount(thousands) : reported(thousands); }

    /** A sum in the world's money: "US$12.1M", "−US$5.0M" (Currency.marked()). */
    public String usd(double thousands) { return usd(thousands, Currency.writing()); }

    /* ---------------- in a city's own money, for what is kept ----------------
       A sentence a city KEEPS - a decision, a land receipt, its journal's line -
       is written in that city's money and not in the one the window shows: two
       cities can be in one program, and a recorded line outlives the drawing. */

    /** sum() in this money. */
    public String sum(double thousands, Currency own) {
        return Double.isFinite(thousands) ? signed(thousands, figure(thousands * 1000), own) : "—";
    }

    /** amount() in this money. */
    public String amount(double thousands, Currency own) {
        return Double.isFinite(thousands) ? signed(thousands, priceFigure(thousands * 1000), own) : "—";
    }

    /** reported() in this money. */
    public String reported(double thousands, Currency own) {
        return Math.abs(thousands) * 1000 < CENTS_UNTIL ? amount(thousands, own) : sum(thousands, own);
    }

    /** paid() in this money. */
    public String paid(double thousands, long n, Currency own) { return n == 1 ? amount(thousands, own) : reported(thousands, own); }

    /** A price in the world's money as a city of this money writes it: "US$948,454". */
    public String usdPrice(double thousands, Currency own) {
        return Double.isFinite(thousands) ? own.markedIn(Currency.FOREIGN_SYMBOL, amount(thousands, own)) : "—";
    }

    /** usd() as a city of this money writes it: the mark takes the place of the city's sign. */
    public String usd(double thousands, Currency own) {
        return Double.isFinite(thousands) ? own.markedIn(Currency.FOREIGN_SYMBOL, sum(thousands, own)) : "—";
    }

    /**
     * A column's figure in the column's unit, with no sign of a money (its
     * header has it): "16,765.3", "−52.0", "94,855" in the dollar itself. An
     * entry too small for the unit says so and is not a nothing: "<0.1", "<1"
     * in the dollar; nothing, and dust under HALF_A_CENT, is "0.0".
     */
    public static String cell(double thousands, Unit u) {
        if (!Double.isFinite(thousands)) return "—";
        double dollars = Math.abs(thousands) * 1000;
        String s = String.format(Locale.ROOT, u == Unit.ONE ? "%,.0f" : "%,.1f", dollars / u.size);
        if (!says(s) && dollars >= HALF_A_CENT) s = u == Unit.ONE ? "<1" : "<0.1";
        return (thousands < 0 && says(s) ? "−" : "") + s;
    }

    /** The most decimals a gridline prints: a dollar on an axis of trillions needs twelve. */
    private static final int MOST_PLACES = 15;

    /**
     * A gridline's figure, with no sign: in the unit `top`, the axis's largest
     * tick, is written in, to the places the step between two gridlines needs
     * and no more - "0", "0.5T", "1T"; "15k"; "1.24".
     */
    public static String tick(double size, double step, double top) {
        Unit u = Unit.of(top);
        double a = Math.abs(size);
        // A gridline the arithmetic left a hair off zero is zero, and zero has no unit (0.7.20).
        if (a <= Math.abs(step) * 1e-6) return "0";
        double of = Math.abs(step) / u.size;
        int places = of > 0 && of < 1 ? (int) Math.min(MOST_PLACES, Math.ceil(-Math.log10(of) - 1e-9)) : 0;
        String s = String.format(Locale.ROOT, "%,." + places + "f", a / u.size);
        return (s.indexOf('.') < 0 ? s : s.replaceAll("\\.?0+$", "")) + u.letter;
    }

    /** A factor to three significant figures: "×0.0004", "×0.025", "×1.25", "×36.5", "×341k"; "—" for one that is not a number. */
    public static String factor(double ratio) {
        return Double.isFinite(ratio) ? "×" + ratio(ratio) : "—";
    }

    /** ...as a sentence that says how many times reads it: "1.25×", "341k×". */
    public static String times(double ratio) {
        return Double.isFinite(ratio) ? ratio(ratio) + "×" : "—";
    }

    private static String ratio(double ratio) {
        double a = threeFigures(Math.abs(ratio));
        String shown = a >= 1000 ? figure(a) : a >= 100 ? String.format(Locale.ROOT, "%.0f", a)
                : a >= 10 ? String.format(Locale.ROOT, "%.1f", a)
                : a >= .1 || a == 0 ? String.format(Locale.ROOT, "%.2f", a)
                : new java.math.BigDecimal(String.valueOf(a)).stripTrailingZeros().toPlainString();   // a is three figures already: 0.0004 is not "0.000"
        return (ratio < 0 && says(shown) ? "−" : "") + shown;
    }

    /**
     * A sentence the model wrote, as a page prints it: each figure of the
     * city's money in it of CENTS_UNTIL dollars or more rewritten as sum()
     * writes it, and a minus the model put after the sign moved before it.
     * "would lose $14,155,161.0k a month" reads "would lose $14.2B a month".
     *
     * WHY: pages also read literal planner sentences with amounts already in
     * them. MoneyText formats recorded numbers when the page reads them.
     */
    public String read(String sentence) {
        if (sentence == null) return null;
        Currency w = Currency.writing();
        if (w.symbol().isEmpty()) return sentence;
        java.util.regex.Matcher m = money(w).matcher(sentence);
        StringBuilder out = new StringBuilder();
        while (m.find()) {
            String letter = m.group(4);
            double size = letter.isEmpty() ? 1 : letter.equals("k") ? 1e3 : letter.equals("M") ? 1e6 : letter.equals("B") ? 1e9 : letter.equals("T") ? 1e12 : 1e15;
            double dollars = Double.parseDouble(m.group(3).replace(",", "")) * size;
            boolean minus = !m.group(1).isEmpty() || !m.group(2).isEmpty();
            String figure = w.write(dollars >= CENTS_UNTIL || !letter.isEmpty() ? figure(dollars) : m.group(3));
            m.appendReplacement(out, java.util.regex.Matcher.quoteReplacement((minus && dollars > 0 ? "−" : "") + figure));
        }
        return m.appendTail(out).toString();
    }

    /** read()'s pattern of a figure of this money, kept for the last sign it was asked for: the minus before, the minus after, the number, its letter. */
    private static java.util.regex.Pattern money(Currency w) {
        String of = w.symbol() + (w.signAfter() ? ">" : "<");
        Figures kept = figures;
        if (kept != null && kept.of().equals(of)) return kept.pattern();
        String sign = java.util.regex.Pattern.quote(w.symbol());
        String number = "([-−]?)([0-9][0-9,]*(?:\\.[0-9]+)?)([kMBTQ]?)(?![0-9A-Za-z])";
        java.util.regex.Pattern p = java.util.regex.Pattern.compile(w.signAfter()
                ? "([-−]?)(?<![0-9.,\\p{L}])" + number + " ?" + sign + "(?![\\p{L}\\p{N}])"
                : "([-−]?)(?<![\\p{L}\\p{N}])" + sign + " ?" + number);
        figures = new Figures(of, p);
        return p;
    }

    private record Figures(String of, java.util.regex.Pattern pattern) { }
    private static volatile Figures figures;

    /**
     * The most dollars cash() prints whole (0.7.54): 2^53, about nine
     * quadrillion, the last whole number a double holds exactly. Past it the
     * low digits are the double's rounding, and from 2^63 Math.round()
     * saturates and printed every larger sum as $9,223,372,036,854,775,807;
     * cash() hands those to amount().
     */
    public static final double WHOLE_DOLLARS_MOST = 0x1p53;

    /**
     * A field in thousands, every dollar of it and its cents under a million:
     * "$502,055.54". FOR A PLANNER'S REASON AND NOTHING ELSE: it is how the
     * reasons the playtest's trace carries are written (the landlords' "needs
     * $1,922,909 of its own for the down payment"), and a page reads them
     * through read(). A page's own figure is sum() or amount().
     */
    public String cash(double thousands) { return cash(thousands, Currency.writing()); }

    public String cash(double thousands, Currency own) {
        if (!Double.isFinite(thousands)) return "—";
        double dollars = thousands * 1000;
        if (Math.abs(dollars) >= WHOLE_DOLLARS_MOST) return amount(thousands, own);
        if (Math.abs(dollars) >= 1_000_000) return own.write(whole.format(Math.round(dollars)));
        return own.write(money.format(dollars));
    }

    /**
     * An exchange rate - local money per US dollar, a ratio and not money,
     * so it is never read as thousands - written as every screen writes one
     * (Money.fxRate() is this since 0.7.26, so the land office's receipt,
     * written in the model, reads as the screens do): four decimals where
     * every rate has lived, grouped two past a thousand, whole past a
     * million, and at least three significant figures under one hundredth.
     */
    public String rate(double rate) { return rate(rate, .01); }

    /** The exchange-rate precision used by the existing LongPlaytest trace. */
    String rateForTrace(double rate) { return rate(rate, .0001); }

    private String rate(double rate, double preciseBelow) {
        if (!Double.isFinite(rate)) return "–";
        double a = Math.abs(rate);
        if (a >= 1e6) return String.format("%,.0f", rate);
        if (a >= 1e3) return String.format("%,.2f", rate);
        if (a >= preciseBelow || a == 0) return String.format("%.4f", rate);
        java.math.BigDecimal shown = new java.math.BigDecimal(rate).round(new java.math.MathContext(3));
        return (shown.scale() < 4 ? shown.setScale(4) : shown).toPlainString();
    }

    public String pct(double share) {
        return percentage(share, "%.0f%%");
    }

    /* ---------------- readable percentages and changes (SX1) ---------------- */

    /** A proportion, with the caller's ordinary precision; large ratios are multiples of the base. */
    public String percentage(double share, String pattern) {
        if (!Double.isFinite(share)) return "—";
        return Math.abs(share) > LARGE_PERCENT ? multiple(share) : String.format(pattern, share * 100);
    }

    /**
     * A relative change: a multiple includes the starting value (a 1,100% gain is ×12).
     * With at least a year's actual observations, use its compound yearly rate when
     * that rate fits the percentage dial. Cost-basis returns with purchases along
     * the way have no single investment span: callers pass zero and get a multiple.
     */
    public String change(double gain, int months, String pattern) {
        if (!Double.isFinite(gain)) return "—";
        if (Math.abs(gain) <= LARGE_PERCENT) return String.format(pattern, gain * 100);
        if (gain > 0 && months >= 12) {
            double annual = Math.expm1(Math.log1p(gain) * 12.0 / months);
            if (Double.isFinite(annual) && annual <= LARGE_PERCENT)
                return String.format("about %.1f%% a year", annual * 100);
        }
        return gain >= -1 ? multiple(1 + gain) : multiple(gain) + " of the base";
    }

    /** A dimensionless multiple with three significant figures and a named scale, never a wall of digits. */
    private String multiple(double ratio) {
        double a = Math.abs(ratio);
        double scale = a >= 1e15 ? 1e15 : a >= 1e12 ? 1e12 : a >= 1e9 ? 1e9 : a >= 1e6 ? 1e6 : a >= 1e3 ? 1e3 : 1;
        String unit = scale == 1e15 ? " quadrillion" : scale == 1e12 ? " trillion" : scale == 1e9 ? " billion"
                : scale == 1e6 ? " million" : scale == 1e3 ? " thousand" : "";
        if (a >= 1e18) return "×" + String.format("%.3g", ratio).replace('-', '−');
        double shown = ratio / scale;
        int places = Math.abs(shown) >= 100 ? 0 : Math.abs(shown) >= 10 ? 1 : 2;
        String number = String.format("%." + places + "f", shown).replaceAll("\\.?0+$", "");
        // Whole multiples such as 100 must keep their significant zeroes.
        if (places == 0) number = String.format("%.0f", shown);
        return "×" + number.replace('-', '−') + unit;
    }

    public String count(double n) {
        if (!Double.isFinite(n)) return "—";
        return whole.format(Math.round(n));
    }

    /** "1,200 tonnes", "1 unit". */
    public String units(double n, Good g) {
        String unit = g == null ? "unit" : g.unit();
        long r = Math.round(n);
        return count(n) + " " + (r == 1 ? unit : plural(unit));
    }

    /** "tonnes", "units" - and "kg", which is its own plural (0.7.20). */
    public static String plural(String unit) {
        if (unit.endsWith("s") || unit.equals("kg")) return unit;
        return unit + "s";
    }
}
