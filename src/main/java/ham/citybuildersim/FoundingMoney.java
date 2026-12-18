package ham.citybuildersim;

import java.io.IOException;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * The historical quotes offered to a founder (CUR2).
 * The city's own path starts in 1900, so even a Random city's opening quote
 * comes from the last historical year. Only the initial scale is borrowed.
 */
public final class FoundingMoney {
    private FoundingMoney() { }

    /** A country's model for the city's own money. */
    public record Quote(String country, String iso3, String code, double rate) { }

    private static WorldData world() {
        Path path = WorldData.locate();
        if (path == null) return null;
        try {
            return WorldData.shared(path);
        } catch (IOException | IllegalArgumentException e) {
            System.out.println("Founding without country currencies: " + e.getMessage());
            return null;
        }
    }

    // Codes alone are needed by generated cities. No historical simulation on that path.
    private static final WorldData FILE = world();
    private static final Set<String> RESERVED = reservedCodes();

    private static Set<String> reservedCodes() {
        Set<String> codes = new HashSet<>(ForeignAccounts.CODES);
        if (FILE != null) {
            for (WorldData.Money m : FILE.moneys()) codes.add(m.code());
            for (WorldData.Nation n : FILE.nations()) if (n.money() != null) codes.add(n.money());
        }
        return Set.copyOf(codes);
    }

    static boolean reserved(String code) { return RESERVED.contains(code); }

    private static final class Table {
        static final Map<Integer, Quote> BY_NUMBER = read();
        static final List<Quote> COUNTRIES = BY_NUMBER.values().stream()
                .sorted(java.util.Comparator.comparing(Quote::country)).toList();

        private static Map<Integer, Quote> read() {
            Map<Integer, Quote> quotes = new HashMap<>();
            if (FILE == null) return quotes;
            try {
                Nations nations = new Nations(FILE, Nations.Path.HISTORICAL, Nations.DEFAULT_SEED);
                for (int n = 1; n <= nations.count(); n++) {
                    Nations.Year year = nations.year(n, Nations.HISTORY_LAST_YEAR);
                    if (year.money() != null && Founding.rateProblem(year.rateToUsd()) == null)
                        quotes.put(n, new Quote(nations.name(n), nations.iso3(n), year.money(), year.rateToUsd()));
                }
            } catch (IllegalArgumentException e) {
                System.out.println("Founding without country quotes: " + e.getMessage());
            }
            return Map.copyOf(quotes);
        }
    }

    public static List<Quote> countries() { return Table.COUNTRIES; }

    /** Prefer the place's named country near borders and coasts. A globe click has only coordinates. */
    public static Quote at(String country, double lat, double lon) {
        if (FILE == null || !Double.isFinite(lat) || !Double.isFinite(lon)) return null;
        if (country != null)
            for (Quote q : countries()) if (q.country().equalsIgnoreCase(country)) return q;
        return Table.BY_NUMBER.get(FILE.ownerAt(lat, lon));
    }
}
