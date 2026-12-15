package ham.citybuildersim;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;

/** A saved line of prose with amounts that are formatted in the city's current money on read.
 * WHY (MKT1): currency reform changes the unit in which earlier decisions and reports are read.
 */
public final class MoneyText {
    private enum Style {
        SUM, AMOUNT, PRICE, RATE, CENTS, FOUR_PLACES, EXCHANGE_RATE, WHOLE_THOUSANDS, TENTH_THOUSANDS, CASH;

        String render(double value, Currency own) {
            Formats formats = Formats.INSTANCE;
            return switch (this) {
                case SUM, AMOUNT, WHOLE_THOUSANDS, TENTH_THOUSANDS, CASH -> formats.reported(value, own);
                case PRICE, CENTS -> formats.amount(value, own);
                case RATE, FOUR_PLACES -> own.write(formats.rate(value));
                case EXCHANGE_RATE -> formats.rate(value) + " " + own.symbol();
            };
        }

        /** The historical formatting of amounts in the bank and housing traces. */
        String renderForTrace(double value, Currency own) {
            Formats formats = Formats.INSTANCE;
            return switch (this) {
                case SUM -> formats.sum(value, own);
                case AMOUNT -> Math.abs(value) < 1 ? formats.amount(value, own) : formats.sum(value, own);
                case PRICE -> formats.amount(value, own);
                case RATE -> own.write(formats.rateForTrace(value));
                case CENTS -> own.write(String.format(Locale.ROOT, "%.2f", value * 1000));
                case FOUR_PLACES -> own.write(String.format(Locale.ROOT, "%.4f", value));
                case EXCHANGE_RATE -> String.format(Locale.ROOT, "%.4f %s", value, own.symbol());
                case WHOLE_THOUSANDS -> own.write(String.format("%,.0fk", value));
                case TENTH_THOUSANDS -> own.write(String.format("%,.1fk", value));
                case CASH -> formats.cash(value, own);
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
