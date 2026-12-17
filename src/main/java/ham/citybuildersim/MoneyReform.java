package ham.citybuildersim;

import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.TreeMap;

/**
 * The moneys reforming themselves (CUR1): one shared date every 150 years from
 * the founding, when every money, the city's and each nation's, drops the
 * whole powers of ten its prices have gained, and the units each foreign money
 * is shown and typed in since.
 *
 * WHY THIS EXISTS. Jerus, 2026-12-13, desk chat: "whenever foreign currencies
 * are quite devauled due to time they should reform automatically", then
 * "Basically say every 150 years or something, if one keeps it enabled in
 * settings, all the currencies including yours adjust, thus not affecting any
 * charts too much". Until then a reform was the player's button alone
 * (Denomination), the city's money only: two centuries on, every nation's money
 * read in the hundreds or millions to the dollar and the in-game dollar's own
 * prices had gained two zeros, and a reform of the city's money alone moved the
 * exchange rate's whole chart by the factor.
 *
 * THE RULE. A money's prices, in today's unit, against the founding's: the
 * city's own price index (PriceIndex, 1 at the founding and divided by every
 * reform); a nation's money's, what it pays for the in-game dollar's basket,
 * its rate to the dollar over its founding rate times the dollar's price level
 * (WorldEconomy), the desk chat's probe's measure. At each date (January 2050,
 * 2200, ... for the city founded in January 1900, CityCalendar's month 1) a
 * money at DATE_AT or more drops the whole powers of ten in that figure, so it
 * stands between 1 and 10 times the founding's again; one under DATE_AT keeps
 * its unit. A nation's money that passes EARLY_AT drops its zeros at once,
 * without waiting (the call is in docs/queue/CUR1-notes.md: on Historical the
 * Zimbabwe dollar reaches 4.9e16 to the dollar in 2008 and Venezuela's bolivar
 * gains thirteen zeros in 2000-2025, and every real money that went past a
 * thousandfold reformed within years). Nothing happens while the switch is off.
 *
 * WHERE THE UNITS LIVE. The city's reform is Game.reformCurrency(), which
 * divides every figure in the city's money. A foreign money's is a unit kept
 * here: the model keeps every foreign figure in the money's founding unit - the
 * vault's yen, a debt's euros, a plot's US dollars, every rate to the dollar -
 * and a screen shows and reads them through shownUsd(), shownRate() and their
 * siblings. Not dividing the model's foreign figures is the call, and its
 * reason is the in-game US dollar: it is the unit every foreign price in the
 * game is struck in (WorldEconomy's level times a founding-dollar constant),
 * held by the vault, the land market, the households abroad, the world market
 * and two dozen US$ constants, so dividing it in the model would have turned
 * the world's constants into state as Denomination did the city's. Kept in
 * founding units, nothing real on the world's side can move by construction,
 * and a double carries the same fifteen figures at 4.9e16 as at 4.9.
 */
public final class MoneyReform {

    /** Years between the shared dates (Jerus: "every 150 years or something"). */
    public static final int EVERY_YEARS = 150;

    /** The months between the shared dates. */
    public static final int EVERY_MONTHS = EVERY_YEARS * 12;

    /** A money's prices in today's unit, against the founding's, at or past which it drops its zeros at a date: one up less than tenfold keeps its unit. */
    public static final double DATE_AT = 10;

    /** A nation's money's prices in today's unit, against the founding's, at or past which it drops its zeros at once (est.: a real money past a thousandfold reformed within years). */
    public static final double EARLY_AT = 1000;

    /** One reform: the month it took effect, whether it was a shared date, the zeros the city's money dropped, and each foreign money's. */
    public record Reform(int month, boolean date, int cityZeros, Map<String, Integer> zeros) {
        /** Whether anything dropped a zero. */
        public boolean any() { return cityZeros > 0 || !zeros.isEmpty(); }

        /**
         * Whether it moves a money the player's figures are typed in: the city's own, or one of the eight it borrows, trades and pegs
         * in (WorldMoneys.EIGHT). Another nation's early drop moves none (REV-CUR1 delta 3, A).
         */
        public boolean touchesTheCity() { return cityZeros > 0 || zeros.keySet().stream().anyMatch(WorldMoneys.EIGHT::contains); }
    }

    /** The zeros of the eight moneys the city deals in, of these: what a sum typed in one of them was typed against. */
    public static Map<String, Integer> dealtIn(Map<String, Integer> zeros) {
        Map<String, Integer> out = new java.util.TreeMap<>();
        for (String code : WorldMoneys.EIGHT) if (zeros.containsKey(code)) out.put(code, zeros.get(code));
        return out;
    }

    /** Whether the moneys reform themselves (Settings; on by default, saved with the city). */
    private boolean on = true;

    /** The zeros each foreign money has dropped since the founding: its unit is ten to that many founding units. Absent is none. */
    private final Map<String, Integer> zeros = new TreeMap<>();

    /** The last reform this session made, for the inbox's notice (the notice itself is kept with the inbox). */
    private transient Reform last;

    public boolean isOn()           { return on; }
    public void setOn(boolean on)   { this.on = on; }
    public Reform getLast()         { return last; }

    /* ----- the dates and the count ----- */

    /** Whether a month (CityCalendar's) is a shared date: 150 years, 300, ... after the founding's month 1. */
    public static boolean isDate(int month) {
        return month > 1 && (month - 1) % EVERY_MONTHS == 0;
    }

    /** The first shared date after a month. */
    public static int nextDate(int month) {
        int past = Math.max(0, month - 1);
        return (past / EVERY_MONTHS + 1) * EVERY_MONTHS + 1;
    }

    /** The whole powers of ten in a money's prices against its founding's, if they stand at `at` or more; else none (and none for a figure that is not one). */
    public static int zerosIn(double level, double at) {
        if (!Double.isFinite(level) || !(level >= at) || level < 1) return 0;
        return (int) Math.floor(Math.log10(level));
    }

    /* ----- the units ----- */

    /** The zeros a foreign money has dropped since the founding. */
    public int zerosOf(String code) {
        Integer z = code == null ? null : zeros.get(code);   // no money (a code not known, ounces): no unit to drop
        return z == null ? 0 : z;
    }

    /** How many founding units of a foreign money one of today's is: 1 until it reforms. */
    public double unit(String code) {
        int z = zerosOf(code);
        return z == 0 ? 1 : Math.pow(10, z);
    }

    /** The in-game US dollar's unit. */
    public double usdUnit() { return unit(Nations.DOLLAR); }

    /** Every foreign money that has reformed, and its zeros. */
    public Map<String, Integer> zeros() { return Collections.unmodifiableMap(zeros); }

    /**
     * The month's step for the foreign moneys, and the record of it.
     *
     * levels holds each money's prices against its founding in FOUNDING units
     * (what the model keeps); in today's unit that is level / unit(code). At a
     * date every money at DATE_AT or more drops its zeros, between the dates a
     * money at EARLY_AT or more. cityZeros is what the city's money drops this
     * month, counted by the caller from its own index (Game.reformTheMoneys),
     * and is only recorded here. Returns the record, or null when nothing
     * dropped.
     */
    public Reform step(int month, boolean date, int cityZeros, Map<String, Double> levels) {
        if (!on) return null;
        Map<String, Integer> dropped = new LinkedHashMap<>();
        double at = date ? DATE_AT : EARLY_AT;
        for (Map.Entry<String, Double> e : levels.entrySet()) {
            String code = e.getKey();
            int z = zerosIn(e.getValue() / unit(code), at);
            if (z <= 0) continue;
            zeros.put(code, zerosOf(code) + z);
            dropped.put(code, z);
        }
        Reform r = new Reform(month, date, Math.max(0, cityZeros), Collections.unmodifiableMap(dropped));
        if (!r.any()) return null;
        last = r;
        return r;
    }

    /* ----- what a screen shows, and what the player types ----- */

    /** A figure in founding US dollars, in today's. */
    public double shownUsd(double usd)                         { return usd / usdUnit(); }

    /** A figure in a foreign money's founding units, in today's. */
    public double shownIn(String code, double amount)          { return amount / unit(code); }

    /** A money's rate, founding units to the founding dollar, in today's units to today's dollar. */
    public double shownRate(String code, double perUsd)        { return perUsd * usdUnit() / unit(code); }

    /** US dollars for one unit of a money, founding to founding, in today's. */
    public double shownUsdPer(String code, double usdPerUnit)  { return usdPerUnit * unit(code) / usdUnit(); }

    /** The city's money for one founding US dollar, for one of today's. */
    public double shownLocalPerUsd(double localPerUsd)         { return localPerUsd * usdUnit(); }

    /** The city's money for one founding unit of a money, for one of today's. */
    public double shownLocalPer(String code, double localPer)  { return localPer * unit(code); }

    /** A figure the player typed in today's US dollars, in founding ones. */
    public double typedUsd(double usd)                         { return usd * usdUnit(); }

    /** A figure the player typed in today's units of a money, in founding ones. */
    public double typedIn(String code, double amount)          { return amount * unit(code); }

    /** A rate the player typed, the city's money for one of today's US dollars, for one founding dollar. */
    public double typedLocalPerUsd(double localPerUsd)         { return localPerUsd / usdUnit(); }

    /** A rate the player typed, the city's money for one of today's units of a money, for one founding unit. */
    public double typedLocalPer(String code, double localPer)  { return localPer / unit(code); }

    /* ----- carrying ----- */

    /** The zeros by money, for the save (a copy). */
    public Map<String, Integer> toSave() { return new TreeMap<>(zeros); }

    /** Puts back what the save kept; null (a save from before CUR1) is a world in founding units. */
    public void restore(Boolean savedOn, Map<String, Integer> saved) {
        on = savedOn == null || savedOn;
        zeros.clear();
        if (saved != null) saved.forEach((code, z) -> { if (code != null && z != null && z > 0) zeros.put(code, z); });
        last = null;
    }
}
