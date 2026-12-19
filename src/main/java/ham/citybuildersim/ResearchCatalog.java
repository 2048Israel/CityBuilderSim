package ham.citybuildersim;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/**
 * The research catalogue (R2): every discovery the city's schools can make, read out of research.json: its code, the field that researches it,
 * what it unlocks (a building, a piece of equipment, a recipe, a drug), history's date, the discoveries it needs first and the work it takes.
 *
 * WHY. Before R2 a "since" code in buildings.json had nothing to resolve it: the tractor (PE14) and the oxygen converter's recipe (E1) were
 * data that never came, and Recipe and Equipment treated every code as never known. The dates and the needs are data, not code, so that the
 * next entry is a line in the file and not a change to Java. The date is history's month and not the year, because R3's harness wants "every
 * discovery arrives on history's date" to be a statement about months. The date rule: a month only where the study names one, else the month
 * the study's model put it in (monthKnown false); and the law rows carry exactly PolicyDates' dates, Canada's for each lever, so the
 * catalogue and the record never disagree (the Policy gate those dates were is gone since OP1: every lever is open from the founding).
 *
 * Like BuildingCatalog, nothing here can stop the game starting: a missing file, bad JSON or a bad entry is reported with println and costs
 * that entry (or the file), never the game. This class is only the catalogue. Recipe, Equipment and BuildingsTemplate read their codes through
 * knownFrom() in the next slice; the finding of a discovery (the schools, the grants, the work done) is later batches'.
 */
public final class ResearchCatalog {

    public static final String FILE_NAME = "research.json";

    /* =====================================================================
       THE WORK RULE (research-design.md 1.8; docs/studies/research-model/research_model.py: E1950, GROWTH)

       The tables print the work each discovery takes at its date, in researcher-years. The rows the tables do not print (the law levers
       PL1-PL12, and L5) take it from this rule, which is also how the tabled ones were computed: what a kind of discovery took in 1950,
       grown at the rate research costs more every year.
       ===================================================================== */

    /** The year the work rule is stated for: 1950, where the first study's catalogue begins. */
    public static final int WORK_RULE_YEAR = 1950;

    /** Researcher-years a building took at WORK_RULE_YEAR (est.; [BJVW]). */
    public static final int WORK_BUILDING = 400;

    /** Researcher-years a piece of equipment took at WORK_RULE_YEAR (est.; [BJVW]). */
    public static final int WORK_EQUIPMENT = 400;

    /** Researcher-years a recipe took at WORK_RULE_YEAR (est.; [BJVW]). */
    public static final int WORK_RECIPE = 200;

    /** Researcher-years a drug took at WORK_RULE_YEAR, clinical trials included (est.; [BJVW]). */
    public static final int WORK_DRUG = 500;

    /** How much more research costs each year, as a fraction, in every field but medicine: 5.3% (the US aggregate, [BJVW]). */
    public static final double WORK_GROWTH = 0.053;

    /** The same in medicine, where a drug's trials make the cost grow more slowly: 3.5% a year ([BJVW]). */
    public static final double MEDICINE_WORK_GROWTH = 0.035;

    /** What the four kinds of work are like; the kind of a discovery's work is its size, which is not always what it unlocks (a Walk-in Clinic is a recipe's work). */
    public enum Size { BUILDING, EQUIPMENT, RECIPE, DRUG }

    /** The four fields a school researches, each with the school that does it. */
    public enum Field {
        ENGINEERING("the Institute of technology"),
        MEDICINE("the Medical school"),
        BUSINESS("the Business school"),
        LAW("the Law school");

        private final String school;

        Field(String school) {
            this.school = school;
        }

        /** The school that researches this field, as the player reads it: "the Medical school". */
        public String school() { return school; }

        /** How much more a discovery of this field costs each year. */
        public double workGrowth() { return this == MEDICINE ? MEDICINE_WORK_GROWTH : WORK_GROWTH; }
    }

    /* =====================================================================
       THE NEAR FUTURE (R6b, 2026-11-16; docs/studies/research-near-future.md 2 rules 5 and 6, its 9's calls 1 and 2)

       A row history has not reached is a projection: its date is the builder's plus the study's allowance (its 4), and the file marks it
       "projected" with the window of years it may fall in, so that every screen that prints a row's date can say so (dateWords()). Which rows
       are projected is not a judgement made row by row: it is the month the catalogue was last read against the world, HISTORY_ENDS, and
       ResearchCheck holds every row to it. When a projected row's real date arrives a later batch corrects the row and moves HISTORY_ENDS;
       the code never changes.

       WHY A SECOND MONTH, NEAR_FUTURE (R6b's call 1). Before R6b every row was the past of buildings.json's figures, which are today's, and a
       city founded the default way knew every row from its first month (Game.knows(): research idles there). A row from 2025 on is no part of
       those figures - no Truck Depot of today's runs without drivers - so such a city never knows one: not on history's date, and not by its
       own research, which never runs. A city founded the 1900 way meets it on history's date, or earlier if its schools find it.
       ===================================================================== */

    /** The month the catalogue was last read against the world, November 2026: a row dated after it is projected, one on or before it is history (research-near-future 2 rule 5). */
    public static final int HISTORY_ENDS = PolicyDates.monthOf(2026, 11);

    /** The first month of the near future, January 2025 (research-near-future 2 rule 6, "2025 and later only"): a row dated from it on is no part of today's figures, so a city founded the default way never knows it. */
    public static final int NEAR_FUTURE = PolicyDates.monthOf(2025, 1);

    /** What a discovery can unlock, as the file spells it; an entry names one or two. */
    public static final List<String> KINDS = List.of("building", "equipment", "recipe", "drug");

    /**
     * One discovery. The year and monthOfYear are history's date (monthKnown says whether the study names the month or the entry carries the
     * study's model's); needs are catalogue codes and requires is the rest of what it needs, in words; work is researcher-years at its date.
     */
    public record Entry(String code, String name, Field field, List<String> kinds, String kindNote, Size size, int year, int monthOfYear,
                        boolean monthKnown, String world, String touches, String effect, List<String> sources, List<String> needs,
                        String requires, boolean fee, String feeNote, int work, String study, boolean projected, String window) {

        public Entry {
            kinds = List.copyOf(kinds);
            sources = List.copyOf(sources);
            needs = List.copyOf(needs);
        }

        /** The game month history has it in: PolicyDates.monthOf(year, monthOfYear), the game's one formula (month 1 = January 1900). */
        public int worldMonth() {
            return PolicyDates.monthOf(year, monthOfYear);
        }

        /** Whether its date is from NEAR_FUTURE on: no part of today's figures, so a city founded the default way never knows it (R6b's call 1). */
        public boolean isNearFuture() {
            return worldMonth() >= NEAR_FUTURE;
        }

        /** The mark a projected row's date carries wherever it is printed: "" for a history row, "projected" for a projection with no window, else "projected, 2027-2030". */
        public String mark() {
            if (!projected) return "";
            return window.isBlank() ? "projected" : "projected, " + window;
        }

        /**
         * Its date as the screens print it: the world column as the file has it ("May 2025, Dallas to Houston"), and for a projected row the
         * mark after it ("2028, Boden, Sweden; projected, 2027-2030"), so that no screen prints a projection as history.
         */
        public String dateWords() {
            return projected ? world + "; " + mark() : world;
        }

        /** Whether it unlocks that kind ("building", "equipment", "recipe" or "drug"). */
        public boolean is(String kind) {
            return kinds.contains(kind);
        }
    }

    private final List<Entry> entries;
    private final Map<String, Entry> byCode = new HashMap<>();

    private ResearchCatalog(List<Entry> entries) {
        this.entries = Collections.unmodifiableList(new ArrayList<>(entries));
        for (Entry e : entries) byCode.put(e.code(), e);
    }

    /* ----- the catalogue ----- */

    private static final class Holder {
        static final ResearchCatalog INSTANCE = load();
    }

    /** The packaged file's catalogue, read once, on first use, whichever thread asks first. Never null: empty when the file is missing or unusable (reported). */
    public static ResearchCatalog get() {
        return Holder.INSTANCE;
    }

    /** Every discovery, in the file's order (the studies' order). Unmodifiable. */
    public List<Entry> entries() {
        return entries;
    }

    /** The discovery with that code, or null for none. */
    public Entry entry(String code) {
        return code == null ? null : byCode.get(code);
    }

    /** The game month history has a discovery in; Integer.MAX_VALUE for a code not in the catalogue, which is never known. */
    public int worldMonth(String code) {
        Entry e = entry(code);
        return e == null ? Integer.MAX_VALUE : e.worldMonth();
    }

    /**
     * The game month a "since" is known from: a whole number is a year, known from its January (PolicyDates.monthOf(year, 1)); a code is known
     * from its entry's worldMonth(); a blank "since" or a code not in the catalogue is never known (Integer.MAX_VALUE). The one reading that
     * Recipe, Equipment and BuildingsTemplate will share. Each "since" is read once (KNOWN_FROM): the catalogue is the packaged file's, read
     * once and never changed, so the month a given "since" is known from never changes either.
     */
    public static int knownFrom(String since) {
        if (since == null || since.isBlank()) return Integer.MAX_VALUE;
        Integer known = KNOWN_FROM.get(since);
        if (known == null) {
            known = readKnownFrom(since.trim());
            KNOWN_FROM.putIfAbsent(since, known);
        }
        return known;
    }

    /**
     * knownFrom()'s answer by the "since" it was given (R1g, 2026-11-19). WHY: a code that is not a year was read through a thrown
     * NumberFormatException, and the exception's stack, some forty frames under the auto-builder's advice (BuildAdvice.count, WorksValue
     * .pendingLoads, NewUnit.of, EquipmentFit.fittedForNew, RecipeChanges.absencesAt), was most of a month in a city founded the 1900 way once it
     * grew: four thread dumps of R1g's 2,400-month 1900 playtest at month 1679 stood in fillInStackTrace in every one. The "since" codes are
     * the data files' few dozen, so the map stays that small.
     */
    private static final java.util.concurrent.ConcurrentHashMap<String, Integer> KNOWN_FROM = new java.util.concurrent.ConcurrentHashMap<>();

    /** The reading itself, of a trimmed, non-blank "since": a whole number is a year, anything else a code. */
    private static int readKnownFrom(String s) {
        try {
            return PolicyDates.monthOf(Integer.parseInt(s), 1);
        } catch (NumberFormatException notAYear) {
            return get().worldMonth(s);
        }
    }

    /**
     * Whether a "since" names a near-future row (Entry.isNearFuture()): a code in the catalogue dated from NEAR_FUTURE on. A year, a blank and a
     * code not in the catalogue are not; the one test Game.knows() and EquipmentForms share for a city founded the default way.
     */
    public static boolean nearFuture(String since) {
        if (since == null || since.isBlank()) return false;
        Entry e = get().entry(since.trim());
        return e != null && e.isNearFuture();
    }

    /** The researcher-years a kind of discovery took in WORK_RULE_YEAR. */
    public static int workAtRuleYear(Size size) {
        return switch (size) {
            case BUILDING -> WORK_BUILDING;
            case EQUIPMENT -> WORK_EQUIPMENT;
            case RECIPE -> WORK_RECIPE;
            case DRUG -> WORK_DRUG;
        };
    }

    /** The work rule: what a kind of discovery took in WORK_RULE_YEAR, grown at its field's rate to the year, in researcher-years. */
    public static double workByRule(Size size, Field field, int year) {
        return workAtRuleYear(size) * Math.pow(1 + field.workGrowth(), year - WORK_RULE_YEAR);
    }

    /* =====================================================================
       READING THE FILE
       ===================================================================== */

    private static ResearchCatalog load() {
        try (InputStream in = ResearchCatalog.class.getResourceAsStream("/" + FILE_NAME)) {
            if (in == null) {
                report("not found in the packaged resources; the research catalogue is empty.");
                return new ResearchCatalog(List.of());
            }
            return parse(new String(in.readAllBytes(), StandardCharsets.UTF_8));
        } catch (Exception e) {
            report("could not be read: " + e.getMessage());
            return new ResearchCatalog(List.of());
        }
    }

    /**
     * The catalogue a text of research.json makes. Package-private so that a harness can read a text of its own making. A bad entry is reported
     * and skipped and the rest read; a text that is not JSON or has no "entries" array gives an empty catalogue.
     */
    static ResearchCatalog parse(String json) {
        JsonObject root;
        try {
            root = JsonParser.parseString(json).getAsJsonObject();
        } catch (Exception e) {
            report("not valid JSON: " + e.getMessage());
            return new ResearchCatalog(List.of());
        }
        if (!root.has("entries") || !root.get("entries").isJsonArray()) {
            report("no \"entries\" array.");
            return new ResearchCatalog(List.of());
        }

        List<Entry> read = new ArrayList<>();
        Set<String> seen = new HashSet<>();
        for (JsonElement element : root.getAsJsonArray("entries")) {
            if (!element.isJsonObject()) {
                report("skipping a non-object entry.");
                continue;
            }
            Entry entry = readEntry(element.getAsJsonObject(), seen);
            if (entry != null) {
                seen.add(entry.code());
                read.add(entry);
            }
        }

        ResearchCatalog catalogue = new ResearchCatalog(read);
        catalogue.reportNeeds();
        return catalogue;
    }

    /** The entry an object makes, or null (reported) for one that is not usable. Codes are permanent, so a second entry with a code is the one dropped. */
    private static Entry readEntry(JsonObject o, Set<String> seen) {
        String code = string(o, "code").trim();
        if (code.isEmpty()) {
            report("an entry has no code; skipped.");
            return null;
        }
        if (seen.contains(code)) {
            report("\"" + code + "\" is a second entry with that code; skipped. Codes are unique and permanent.");
            return null;
        }

        Field field;
        try {
            field = Field.valueOf(string(o, "field"));
        } catch (IllegalArgumentException e) {
            report("\"" + code + "\" has unknown field \"" + string(o, "field") + "\"; skipped.");
            return null;
        }
        Size size;
        try {
            size = Size.valueOf(string(o, "size").toUpperCase(Locale.ROOT));
        } catch (IllegalArgumentException e) {
            report("\"" + code + "\" has unknown size \"" + string(o, "size") + "\"; skipped.");
            return null;
        }
        List<String> kinds = strings(o, "kind");
        if (kinds.isEmpty() || kinds.size() > 2 || new HashSet<>(kinds).size() != kinds.size() || !KINDS.containsAll(kinds)) {
            report("\"" + code + "\" has kind " + kinds + ", not one or two of " + KINDS + "; skipped.");
            return null;
        }

        int year = integer(o, "year");
        if (year < CityCalendar.EPOCH_YEAR) {
            report("\"" + code + "\" has year " + year + ", before " + CityCalendar.EPOCH_YEAR + "; skipped.");
            return null;
        }
        int month = integer(o, "month");
        if (month < 1 || month > 12) {
            report("\"" + code + "\" has month " + month + ", not 1 to 12; skipped.");
            return null;
        }
        int work = integer(o, "work");
        if (work < 0) {
            report("\"" + code + "\" has negative work " + work + "; skipped.");
            return null;
        }

        return new Entry(code, string(o, "name"), field, kinds, string(o, "kindNote"), size, year, month, flag(o, "monthKnown"),
                string(o, "world"), string(o, "touches"), string(o, "effect"), strings(o, "sources"), strings(o, "needs"),
                string(o, "requires"), flag(o, "fee"), string(o, "feeNote"), work, string(o, "study"), flag(o, "projected"), string(o, "window"));
    }

    /** Reports each need that is not a code in the catalogue, each that history dates after its entry, and each loop of needs (reportLoops()); the entry stays. */
    private void reportNeeds() {
        for (Entry e : entries) {
            for (String need : e.needs()) {
                Entry n = byCode.get(need);
                if (n == null) {
                    report("\"" + e.code() + "\" needs \"" + need + "\", which is not a code in the catalogue.");
                } else if (n == e) {
                    report("\"" + e.code() + "\" needs itself.");
                } else if (n.worldMonth() > e.worldMonth()) {
                    report("\"" + e.code() + "\" needs \"" + need + "\", which history dates later (game month " + n.worldMonth()
                            + " against " + e.worldMonth() + ").");
                }
            }
        }
        Set<String> done = new HashSet<>();
        for (Entry e : entries) reportLoops(e, done, new ArrayList<>());
    }

    /**
     * Reports each loop of needs once (RW2; RW1.md: "Check that ordering and acyclicity on catalogue load"): a code that needs, through other codes,
     * itself can never be open, and the city's dates release a parent before what needs it (Research.arrivalsOf()); the entries stay. `path` is
     * the codes being followed, in order; `done` those whose needs are all followed.
     */
    private void reportLoops(Entry e, Set<String> done, List<String> path) {
        if (done.contains(e.code())) return;
        int at = path.indexOf(e.code());
        if (at >= 0) {
            report("\"" + e.code() + "\" is in a loop of needs: " + String.join(" needs ", path.subList(at, path.size())) + " needs " + e.code() + ".");
            return;
        }
        path.add(e.code());
        for (String need : e.needs()) {
            Entry n = byCode.get(need);
            if (n != null && n != e) reportLoops(n, done, path);
        }
        path.remove(path.size() - 1);
        done.add(e.code());
    }

    /** Every report is a println, like the rest of the game's log. */
    private static void report(String message) {
        System.out.println(FILE_NAME + ": " + message);
    }

    /* ----- the readers ----- */

    private static String string(JsonObject o, String key) {
        JsonElement e = o.get(key);
        return e != null && e.isJsonPrimitive() ? e.getAsString() : "";
    }

    private static int integer(JsonObject o, String key) {
        JsonElement e = o.get(key);
        return e != null && e.isJsonPrimitive() && e.getAsJsonPrimitive().isNumber() ? e.getAsInt() : 0;
    }

    private static boolean flag(JsonObject o, String key) {
        JsonElement e = o.get(key);
        return e != null && e.isJsonPrimitive() && e.getAsBoolean();
    }

    /** A list of strings, blanks left out; an absent key or a value that is not an array is the empty list. */
    private static List<String> strings(JsonObject o, String key) {
        List<String> out = new ArrayList<>();
        JsonElement e = o.get(key);
        if (e == null || !e.isJsonArray()) return out;
        JsonArray array = e.getAsJsonArray();
        for (JsonElement item : array) {
            if (item.isJsonPrimitive() && !item.getAsString().isBlank()) out.add(item.getAsString().trim());
        }
        return out;
    }
}
