package ham.citybuildersim;

import java.math.BigDecimal;
import java.math.MathContext;
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;

/** Formats figures in the city's current money, including amounts in saved prose.
 * WHY (MKT1): currency reform changes the unit in which earlier decisions and reports are read.
 */
public final class MoneyText {
    /** The most decimals a gridline prints: a dollar on an axis of trillions needs twelve. */
    private static final int MOST_TICK_PLACES = 15;

    private static final ThreadLocal<NumberFormat> QUOTE_AMOUNT = ThreadLocal.withInitial(() -> {
        NumberFormat amount = NumberFormat.getNumberInstance(Locale.CANADA);
        amount.setMaximumFractionDigits(2);
        return amount;
    });

    private static final ThreadLocal<NumberFormat> TRACE_CASH = ThreadLocal.withInitial(() -> {
        NumberFormat cash = NumberFormat.getNumberInstance(Locale.CANADA);
        cash.setMinimumFractionDigits(2);
        cash.setMaximumFractionDigits(2);
        return cash;
    });

    /** A total in model thousands. */
    static String sum(double thousands, Currency own) { return dollars(thousands * 1000, own); }

    /** A total in dollars, using price precision for fractional amounts below 10,000. */
    public static String dollars(double dollars, Currency own) {
        if (!Double.isFinite(dollars)) return "—";
        double whole = Math.rint(dollars);
        // A whole dollar amount may be one ulp off after converting from thousands.
        boolean fractional = dollars != 0 && (whole == 0 || Math.abs(dollars - whole) > Math.ulp(dollars));
        String figure = Math.abs(dollars) < Formats.CENTS_UNTIL && fractional
                ? Formats.priceFigure(dollars) : Formats.figure(dollars);
        return signedFigure(dollars, figure, own);
    }

    /** A unit price in model thousands. */
    static String price(double thousands, Currency own) {
        double dollars = thousands * 1000;
        return Double.isFinite(dollars) ? signedFigure(dollars, Formats.priceFigure(dollars), own) : "—";
    }

    static String paid(double thousands, long count, Currency own) {
        return count == 1 ? price(thousands, own) : sum(thousands, own);
    }

    /** A detailed quote in model thousands, grouped in dollars with up to two decimals and finer precision below a dollar. */
    static String quoteAmount(double thousands, Currency own) {
        double dollars = thousands * 1000;
        if (!Double.isFinite(dollars)) return "—";
        double magnitude = Math.abs(dollars);
        String figure = magnitude < 1 ? Formats.priceFigure(magnitude) : QUOTE_AMOUNT.get().format(magnitude);
        return signedFigure(dollars, figure, own);
    }

    /** A movement, with the direction optionally reversed. Exact zero has no direction. */
    public static String signed(double thousands, boolean negate) {
        double dollars = (negate ? -thousands : thousands) * 1000;
        if (!Double.isFinite(dollars)) return "—";
        return (dollars > 0 ? "+" : "") + dollars(dollars, Currency.writing());
    }

    /** Places the city's sign around an already formatted figure. */
    public static String write(String figure) { return Currency.writing().write(figure); }

    static String signedFigure(double value, String figure, Currency own) {
        return (value < 0 && Formats.says(figure) ? "−" : "") + own.write(figure);
    }

    /** Editable dollars for a value in model thousands, with every digit needed to read it back. */
    public static String input(double modelThousands) {
        return BigDecimal.valueOf(modelThousands).movePointRight(3).stripTrailingZeros().toPlainString();
    }

    /** Parses editable dollars into the model's thousands without rounding in dollars first. */
    public static double parseInput(String localDollars) {
        BigDecimal dollars = new BigDecimal(localDollars.trim());
        // A double spans exponents -324 to 308, plus three places when entered in dollars.
        long exponent = (long) dollars.precision() - dollars.scale() - 1;
        if (exponent >= -321 && exponent <= 311 && dollars.scale() <= Integer.MAX_VALUE - 3) {
            double thousands = dollars.movePointLeft(3).doubleValue();
            if (Double.isFinite(thousands) && (thousands != 0 || dollars.signum() == 0)) return thousands;
        }
        throw new NumberFormatException("Money amount is outside the model's range");
    }

    /** A bare figure rounded to the precision of a statement column. */
    static String cell(double thousands, Formats.Unit unit) {
        double dollars = Math.abs(thousands) * 1000;
        if (!Double.isFinite(dollars)) return "—";
        String shown = String.format(Locale.ROOT, unit == Formats.Unit.ONE ? "%,.0f" : "%,.1f", dollars / unit.size);
        if (thousands != 0 && !Formats.says(shown)) shown = unit == Formats.Unit.ONE ? "<1" : "<0.1";
        return (thousands < 0 ? "−" : "") + shown;
    }

    /** A bare gridline in the unit of the highest tick and to the precision of the step. */
    static String tick(double size, double step, double top) {
        Formats.Unit unit = Formats.Unit.of(top);
        double a = Math.abs(size);
        // A gridline the arithmetic left a hair off zero is zero, and zero has no unit (0.7.20).
        if (a <= Math.abs(step) * 1e-6) return "0";
        double of = Math.abs(step) / unit.size;
        int places = of > 0 && of < 1 ? (int) Math.min(MOST_TICK_PLACES, Math.ceil(-Math.log10(of) - 1e-9)) : 0;
        String shown = String.format(Locale.ROOT, "%,." + places + "f", a / unit.size);
        if (Double.isFinite(a) && !Formats.says(shown)) {
            return BigDecimal.valueOf(a).divide(BigDecimal.valueOf(unit.size)).stripTrailingZeros().toPlainString() + unit.letter;
        }
        return (shown.indexOf('.') < 0 ? shown : shown.replaceAll("\\.?0+$", "")) + unit.letter;
    }

    /** A gridline in local dollars, labelled to the precision of the tick spacing. */
    public static String localTick(double size, double step, double top) {
        return signedFigure(size, tick(size, step, top), Currency.writing());
    }

    /** Dollars per unit of foreign money. The rate is already in dollars. */
    static String rate(double rate) { return rate(rate, .01); }

    /** An exchange rate or mint price with the sign of the current local currency. */
    public static String localRate(double rate) { return localRate(rate, Currency.writing()); }

    /** An exchange rate or mint price with the sign of the given local currency. */
    public static String localRate(double rate, Currency own) { return own.write(rate(rate)); }

    private static String rate(double rate, double preciseBelow) {
        if (!Double.isFinite(rate)) return "–";
        double a = Math.abs(rate);
        if (a >= 1e6) return String.format("%,.0f", rate);
        if (a >= 1e3) return String.format("%,.2f", rate);
        if (a >= preciseBelow || a == 0) return String.format("%.4f", rate);
        BigDecimal shown = new BigDecimal(rate).round(new MathContext(3));
        return (shown.scale() < 4 ? shown.setScale(4) : shown).toPlainString();
    }

    /** Historical planner diagnostic formatting used in the trace. */
    static String cashForTrace(double thousands, Currency own) {
        if (!Double.isFinite(thousands)) return "—";
        double dollars = thousands * 1000;
        if (Math.abs(dollars) >= Formats.WHOLE_DOLLARS_MOST) return signedFigure(dollars, Formats.priceFigure(dollars), own);
        if (Math.abs(dollars) >= 1_000_000) return own.write(String.format(Locale.CANADA, "%,d", Math.round(dollars)));
        return own.write(TRACE_CASH.get().format(dollars));
    }

    private enum Style {
        SUM, AMOUNT, PRICE, RATE, CENTS, FOUR_PLACES, EXCHANGE_RATE, WHOLE_THOUSANDS, TENTH_THOUSANDS, CASH;

        String render(double value, Currency own) {
            return switch (this) {
                case SUM, AMOUNT, WHOLE_THOUSANDS, TENTH_THOUSANDS, CASH -> MoneyText.sum(value, own);
                case PRICE, CENTS -> MoneyText.price(value, own);
                case RATE, FOUR_PLACES -> MoneyText.localRate(value, own);
                case EXCHANGE_RATE -> MoneyText.rate(value) + " " + own.symbol();
            };
        }

        /** The historical formatting of amounts in the bank and housing traces. */
        String renderForTrace(double value, Currency own) {
            double dollars = value * 1000;
            return switch (this) {
                case SUM -> signedFigure(value, Formats.figure(dollars), own);
                case AMOUNT -> signedFigure(value, Math.abs(value) < 1 ? Formats.priceFigure(dollars) : Formats.figure(dollars), own);
                case PRICE -> signedFigure(value, Formats.priceFigure(dollars), own);
                case RATE -> own.write(MoneyText.rate(value, .0001));
                case CENTS -> own.write(String.format(Locale.ROOT, "%.2f", value * 1000));
                case FOUR_PLACES -> own.write(String.format(Locale.ROOT, "%.4f", value));
                case EXCHANGE_RATE -> String.format(Locale.ROOT, "%.4f %s", value, own.symbol());
                case WHOLE_THOUSANDS -> own.write(String.format("%,.0fk", value));
                case TENTH_THOUSANDS -> own.write(String.format("%,.1fk", value));
                case CASH -> cashForTrace(value, own);
            };
        }
    }

    /** Each amount carries its preceding literal. The end of the line is kept once in {@code tail}. */
    private static final class Part {
        private final String before;
        private final Double value;
        private final Style style;

        private Part() { this("", null, null); }

        private Part(String before, Double value, Style style) {
            this.before = before;
            this.value = value;
            this.style = style;
        }

        @Override public boolean equals(Object other) {
            return other instanceof Part part && Objects.equals(before, part.before)
                    && Objects.equals(value, part.value) && style == part.style;
        }

        @Override public int hashCode() { return Objects.hash(before, value, style); }
    }

    private final Part[] parts;
    private final String tail;

    private MoneyText() { this(null, ""); }

    private MoneyText(Part[] parts, String tail) {
        this.parts = parts;
        this.tail = tail;
    }

    public static MoneyText text(String line) { return new MoneyText(null, literal(line)); }

    boolean hasAmounts() { return parts != null && parts.length > 0; }

    public boolean isEmpty() { return (parts == null || parts.length == 0) && literal(tail).isEmpty(); }

    public String render() { return render(Currency.writing()); }

    public String render(Currency own) { return render(own, false); }

    String renderForTrace(Currency own) { return render(own, true); }

    private String render(Currency own, boolean trace) {
        if (parts == null || parts.length == 0) return literal(tail);
        StringBuilder line = new StringBuilder();
        for (Part part : parts) {
            if (part == null) continue;
            line.append(literal(part.before));
            if (part.value == null || part.style == null) {
                line.append("—");
            } else {
                line.append(trace ? part.style.renderForTrace(part.value, own) : part.style.render(part.value, own));
            }
        }
        return line.append(literal(tail)).toString();
    }

    public MoneyText scaled(double scale) { return duplicate(scale); }

    public MoneyText copy() { return duplicate(null); }

    private MoneyText duplicate(Double scale) {
        Part[] result = parts == null ? null : new Part[parts.length];
        if (parts != null) {
            for (int i = 0; i < parts.length; i++) {
                Part part = parts[i];
                if (part == null) continue;
                Double value = part.value;
                if (scale != null && value != null) value = finite(value * scale);
                result[i] = new Part(part.before, value, part.style);
            }
        }
        return new MoneyText(result, tail);
    }

    @Override public boolean equals(Object other) {
        return other instanceof MoneyText line && Objects.equals(tail, line.tail) && Arrays.equals(parts, line.parts);
    }

    @Override public int hashCode() { return 31 * Arrays.hashCode(parts) + Objects.hashCode(tail); }

    private static String literal(String fragment) { return fragment == null ? "" : fragment; }

    private static Double finite(double value) { return Double.isFinite(value) ? value : null; }

    /** Composes lines using ordinary string operations before keeping their numeric amounts. */
    public static final class Writer {
        // Private-use characters survive String.trim() when the amount ends a line.
        private static final char END = '\uE001';
        private String prefix;
        private Map<String, MoneyText> tokens;

        public String sum(double value) { return number(value, Style.SUM); }
        public String amount(double value) { return number(value, Style.AMOUNT); }
        public String price(double value) { return number(value, Style.PRICE); }
        public String paid(double value, long count) { return count == 1 ? price(value) : amount(value); }
        public String rate(double value) { return number(value, Style.RATE); }
        public String cents(double value) { return number(value, Style.CENTS); }
        public String fourPlaces(double value) { return number(value, Style.FOUR_PLACES); }
        public String exchangeRate(double value) { return number(value, Style.EXCHANGE_RATE); }
        public String wholeThousands(double value) { return number(value, Style.WHOLE_THOUSANDS); }
        public String tenthThousands(double value) { return number(value, Style.TENTH_THOUSANDS); }
        public String cash(double value) { return number(value, Style.CASH); }

        public String embed(MoneyText line) {
            if (line == null) return "";
            return line.parts == null || line.parts.length == 0 ? literal(line.tail) : token(line);
        }

        private String number(double value, Style style) {
            return token(new MoneyText(new Part[] { new Part("", finite(value), style) }, ""));
        }

        private String token(MoneyText line) {
            if (tokens == null) {
                prefix = "\uE000" + UUID.randomUUID() + ":";
                tokens = new HashMap<>();
            }
            String marker = prefix + tokens.size() + END;
            tokens.put(marker, line);
            return marker;
        }

        /** Resolves this writer's markers and flattens embedded lines into the saved amounts. */
        public MoneyText keep(String line) {
            if (tokens == null || line == null) return text(line);
            int at = line.indexOf(prefix);
            if (at < 0) return text(line);

            List<Part> parts = new ArrayList<>();
            StringBuilder before = new StringBuilder();
            int from = 0;
            while (at >= 0) {
                int afterPrefix = at + prefix.length();
                int end = line.indexOf(END, afterPrefix);
                MoneyText piece = end < 0 ? null : tokens.get(line.substring(at, end + 1));
                if (piece != null) {
                    before.append(line, from, at);
                    append(piece, before, parts);
                    from = end + 1;
                    afterPrefix = from;
                }
                at = line.indexOf(prefix, afterPrefix);
            }
            before.append(line, from, line.length());
            return new MoneyText(parts.isEmpty() ? null : parts.toArray(Part[]::new), before.toString());
        }

        private static void append(MoneyText piece, StringBuilder before, List<Part> parts) {
            if (piece.parts != null) {
                for (Part part : piece.parts) {
                    if (part == null) continue;
                    before.append(literal(part.before));
                    parts.add(new Part(before.toString(), part.value, part.style));
                    before.setLength(0);
                }
            }
            before.append(literal(piece.tail));
        }
    }
}
