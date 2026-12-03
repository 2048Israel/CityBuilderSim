package ham.citybuildersim;

import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.BooleanSupplier;
import java.util.function.DoubleSupplier;
import java.util.function.ToDoubleFunction;

/**
 * The commercial bank's borrowers and connected groups, and the large-exposure
 * limit held against them (LE1): who in an industry owes the bank what, and
 * how much more of a new loan or bond each of them may take.
 *
 * WHY. Basel's limit is for one counterparty or a group tied by control (BCBS,
 * LEX20.1: "must not be higher than 25% of the bank's Tier 1 capital at all
 * times"; LEX10.9 and LEX10.12: a group "must be treated as a single
 * counterparty", control met where one "owns more than 50% of the voting
 * rights"). The bank's books name an industry, not a firm, and twice an
 * industry read as one borrower broke the city (Bank, NO LARGE-EXPOSURE LIMIT:
 * 99% of business credit sent abroad, the bank failing 101 times), because an
 * industry is many firms - the premise BusinessDebtManager's partial defaults
 * are built on. CBK3 found no firm-size measure in the model, and none may be
 * read from tickets or building counts (a construction order holds many
 * buildings, and one firm may hold many plants). So the measure is the real
 * economy's.
 *
 * THE PREMISE FOR WHAT AN INDUSTRY OWES. Each industry's debt to the bank is
 * owed by its firms as their sizes are measured: its four largest by the
 * Census's share of the four largest (CR4, the 2017 Economic Census,
 * EC1700SIZECONCEN, public domain), split among the four by Zipf's law (Axtell,
 * "Zipf distribution of U.S. firm sizes", Science 293, 2001: the k-th firm
 * 1/k of the first), and the rest of the industry's firms, none larger than a
 * fifth firm on the same law. A firm's credit demand is its size's share of
 * its industry's; what it owes is its own history (held()), which starts at
 * that share - the existing aggregate debt is allocated by size - and moves
 * only when the limit refuses one firm its part and the others take theirs.
 * Renewal, refinancing and a partial default (pro rata in the model) leave
 * every firm's share of its industry's book where it was.
 *
 * CONNECTED GROUPS. Where the largest firms of two linked industries are one
 * company by control, their exposures are added (LINKS, each with its source).
 *
 * WHAT COUNTS. The bank's loans, interim loans and uninsured mortgages to an
 * industry, and the bonds of it the bank holds at cost (Game.bankExposureOf()).
 * Insured mortgages are the treasury's guarantee, an exposure substituted to
 * the guarantor (LEX30.14), and the city's paper and the central bank are
 * exempt (LEX30.31); none of them is in an industry's exposure. There are no
 * undrawn commitments in the model (a project borrows its whole cost when it
 * is ordered), so nothing off the balance sheet is converted (LEX30.6).
 *
 * THE LIMIT is BankRules.Dial.LARGE_EXPOSURE, a share of Tier 1 capital: the
 * bank's equity with the city's preferred, its only additional Tier 1
 * (LEX20.2, CAP10.2). Off by default - the rule the model had (Bank, NO
 * LARGE-EXPOSURE LIMIT, AND THAT IS DECIDED) - with Basel's 25% its reference.
 */
public final class LargeExposures {

    /** Basel's large-exposure limit, the dial's reference (LEX20.1): 25% of Tier 1 capital in one counterparty or connected group. */
    public static final double BASEL_LIMIT = .25;

    /** An exposure is a large one at 10% of Tier 1 capital or more (LEX10.8). */
    public static final double LARGE_SHARE = .10;

    /** The four largest firms' parts of their industry's CR4, by Zipf's law within them: 1, 1/2, 1/3 and 1/4 over their sum, 25/12. */
    public static final double[] TOP_FOUR = {12 / 25.0, 6 / 25.0, 4 / 25.0, 3 / 25.0};

    /** The rest's largest firm, the fifth on the same law: (1/5) / (25/12) of the CR4, never more than the rest. */
    public static final double FIFTH = 12 / 125.0;

    /** How many borrowers an industry has in the ledger: its four largest firms, then the rest of its firms. */
    public static final int BORROWERS = 5;

    /** The slot the ledger keeps an industry's other firms in, after the four largest. */
    public static final int REST = 4;

    /** An industry's measured concentration: the share of its sales its four largest firms make, and where that is from. */
    public record Industry(String sector, double cr4, String source) { }

    /** Two firms one company controls: an industry and its firm's rank (1 the largest), twice, and the source. */
    public record Link(String group, String sectorA, int rankA, String sectorB, int rankB, String source) { }

    /** One borrower: an industry and a rank, 1 to 4 for its four largest firms, 0 for the rest of its firms. */
    public record Borrower(String sector, int rank) {
        public String name() {
            return rank == 0 ? sector + "'s other firms" : sector + " #" + rank;
        }
    }

    /** A borrower or its group, what it owes the bank and that as a share of Tier 1 capital (largest()). */
    public record Holding(String name, double owed, double ofTierOne) { }

    private static final String CENSUS = "Census 2017 EC1700SIZECONCEN, NAICS ";

    /** Every industry the bank lends to, by its Census CR4 (agriculture and logging, outside the Economic Census, by their own measures). */
    public static final Map<String, Industry> INDUSTRIES = industries(
            new Industry(Sectors.RETAIL, .150, CENSUS + "44-45"),
            new Industry(Sectors.REAL_ESTATE, .048, CENSUS + "531"),
            new Industry(Sectors.INDUSTRY, .146, CENSUS + "311"),
            new Industry(Sectors.CONSTRUCTION, .022, CENSUS + "23"),
            new Industry(Sectors.HEAVY_INDUSTRY, .501, CENSUS + "331110"),
            new Industry(Sectors.MINING, .984, CENSUS + "212210"),
            new Industry(Sectors.MATERIALS, .079, CENSUS + "327"),
            new Industry(Sectors.BUSINESS_SERVICES, .034, CENSUS + "54"),
            new Industry(Sectors.MANUFACTURING, .039, CENSUS + "332"),
            new Industry(Sectors.AGRICULTURE, 0, "USDA 2022 Census of Agriculture: 1.9 million farms, none a measurable share"),
            new Industry(Sectors.FOOD_PROCESSING, .146, CENSUS + "311"),
            new Industry(Sectors.FREIGHT, .081, CENSUS + "484"),
            new Industry(Sectors.AUTOMOTIVE, .615, CENSUS + "3361"),
            new Industry(Sectors.LUXURY_RETAIL, .220, CENSUS + "448"),
            new Industry(Sectors.RESTAURANTS, .057, CENSUS + "722"),
            new Industry(Sectors.OIL, .269, CENSUS + "211120"),
            new Industry(Sectors.REFINING, .449, CENSUS + "324110"),
            new Industry(Sectors.COAL_MINING, .342, CENSUS + "2121"),
            new Industry(Sectors.QUARRYING, .287, CENSUS + "212312"),
            new Industry(Sectors.CEMENT_CONCRETE, .401, CENSUS + "327310"),
            new Industry(Sectors.COPPER_MINING, .813, CENSUS + "212230"),
            new Industry(Sectors.COPPER_REFINING, .543, CENSUS + "331410"),
            new Industry(Sectors.FORESTRY, .02 / TOP_FOUR[0],
                    "Weyerhaeuser, the largest owner, 10.4M of about 514M acres of US timberland (10-K 2024; CRS R46976): 2% the largest"),
            new Industry(Sectors.WOOD_PRODUCTS, .119, CENSUS + "321"),
            new Industry(Sectors.GOLD_MINING, .853, CENSUS + "212221"));

    /**
     * The connected groups: the largest firms of linked industries that one company controls. Industry and Food
     * Processing both read NAICS 311's CR4, so their four largest are the same four food manufacturers, the mills
     * and the plants of each: linked #k to #k (REV-LE1), not counted as eight counterparties.
     */
    public static final List<Link> LINKS = List.of(
            new Link("Cleveland-Cliffs", Sectors.MINING, 1, Sectors.HEAVY_INDUSTRY, 2,
                    "the largest US iron ore producer, \"vertically integrated from the mining of iron ore\"; second in 331110 by"
                    + " 2024 sales (10-K: Nucor $30.7B, Cliffs $19.2B), its steel bought in 2020 (AK Steel, ArcelorMittal USA),"
                    + " after the 2017 CR4"),
            new Link("Freeport-McMoRan", Sectors.COPPER_MINING, 1, Sectors.COPPER_REFINING, 1,
                    "10-K 2025: \"We refine our copper anode production from our Miami smelter at our El Paso refinery\""),
            new Link("Weyerhaeuser", Sectors.FORESTRY, 1, Sectors.WOOD_PRODUCTS, 1,
                    "the largest timberland owner, \"one of the largest manufacturers of wood products in North America\" (10-K 2024)"),
            new Link("ExxonMobil", Sectors.OIL, 1, Sectors.REFINING, 3,
                    "a largest US crude producer and the third refiner (EIA, Today in Energy 62624, 2024)"),
            food(1), food(2), food(3), food(4));

    /** Food manufacturing's #k: one company's mills (Industry) and plants (Food Processing), both NAICS 311. */
    private static Link food(int rank) {
        return new Link("Food manufacturing #" + rank, Sectors.INDUSTRY, rank, Sectors.FOOD_PROCESSING, rank,
                "both industries read " + CENSUS + "311's CR4, so the two #" + rank + " are one firm");
    }

    private static Map<String, Industry> industries(Industry... all) {
        Map<String, Industry> out = new LinkedHashMap<>();
        for (Industry i : all) out.put(i.sector(), i);
        return java.util.Collections.unmodifiableMap(out);
    }

    /* ------------------------------- the ledger ------------------------------- */

    /** Each industry's book by borrower: the four largest firms' and the rest's shares of what the industry owes the bank. */
    private final Map<String, double[]> held = new LinkedHashMap<>();
    private final DoubleSupplier tierOne, limit;
    private final BooleanSupplier lends;
    private ToDoubleFunction<String> exposure;

    /** The bank's Tier 1 capital and its limit's share of it, read when asked; the exposures are wired by Game (setExposure()). A bank that always lends. */
    public LargeExposures(DoubleSupplier tierOne, DoubleSupplier limit) {
        this(tierOne, limit, () -> true);
    }

    /**
     * ...and whether the bank lends at all (REV-LE1): with no branches, business credit comes from outside lenders
     * and the capital rule exempts it (Bank.lendingGrowthLimit() is infinite), so the limit does too.
     */
    public LargeExposures(DoubleSupplier tierOne, DoubleSupplier limit, BooleanSupplier lends) {
        this.tierOne = tierOne;
        this.limit = limit;
        this.lends = lends;
    }

    /** What the bank is owed by an industry's firms across loans and the bonds it holds (Game.bankExposureOf()). */
    public void setExposure(ToDoubleFunction<String> exposure) { this.exposure = exposure; }

    /** Whether the ledger can read the bank's book: a bank no game has wired lends without the limit. */
    public boolean wired() { return exposure != null; }

    /** Each borrower's share of its industry's credit demand: its size (the premise above). */
    public static double[] demandShares(String sector) {
        Industry ind = INDUSTRIES.get(sector);
        double[] d = new double[BORROWERS];
        if (ind == null) return d;
        for (int k = 0; k < REST; k++) d[k] = TOP_FOUR[k] * ind.cr4();
        d[REST] = 1 - ind.cr4();
        return d;
    }

    /** The rest's largest firm's share of its industry's demand: Zipf's fifth, at most the rest itself; nothing for an industry without a measured four. */
    public static double restLargest(String sector) {
        Industry ind = INDUSTRIES.get(sector);
        return ind == null ? 0 : Math.min(FIFTH * ind.cr4(), 1 - ind.cr4());
    }

    /** Each borrower's share of what its industry owes the bank now. */
    public double[] held(String sector) {
        double[] h = held.get(sector);
        return h == null ? demandShares(sector) : h.clone();
    }

    /** The limit as a share of Tier 1 capital; nothing when the dial is off. */
    public double limitShare() { return Math.max(0, limit.getAsDouble()); }

    /** The limit in money: its share of Tier 1 capital, nothing for a bank with none. */
    public double limitAmount() { return limitShare() * Math.max(0, tierOne.getAsDouble()); }

    /** Tier 1 capital as the limit reads it. */
    public double tierOne() { return Math.max(0, tierOne.getAsDouble()); }

    /** What the bank is owed by an industry's firms, across its instruments. */
    public double exposure(String sector) {
        return exposure == null ? 0 : Math.max(0, exposure.applyAsDouble(sector));
    }

    /** What one borrower owes the bank: its share of its industry's book. */
    public double owed(Borrower b) {
        return held(b.sector())[b.rank() == 0 ? REST : b.rank() - 1] * exposure(b.sector());
    }

    /** The group a borrower belongs to, or null for a firm no other industry's firm is tied to. */
    public static Link groupOf(Borrower b) {
        for (Link l : LINKS)
            if ((l.sectorA().equals(b.sector()) && l.rankA() == b.rank())
                    || (l.sectorB().equals(b.sector()) && l.rankB() == b.rank())) return l;
        return null;
    }

    /** What a borrower's connected group owes the bank: its own debt and its partner's (LEX10.9). */
    public double groupOwed(Borrower b) {
        Link l = groupOf(b);
        if (l == null) return owed(b);
        return owed(new Borrower(l.sectorA(), l.rankA())) + owed(new Borrower(l.sectorB(), l.rankB()));
    }

    /**
     * What more each borrower of this industry may take before it or its group
     * reaches the limit: for the four largest, the limit less what their groups
     * owe; for the rest, as much as keeps its largest firm under the limit.
     * Infinite where no limit applies.
     */
    double[] headroom(String sector) {
        double[] h = new double[BORROWERS];
        java.util.Arrays.fill(h, Double.POSITIVE_INFINITY);
        if (!applies(sector)) return h;
        double cap = limitAmount();
        for (int k = 0; k < REST; k++) h[k] = Math.max(0, cap - groupOwed(new Borrower(sector, k + 1)));
        double rest = demandShares(sector)[REST], largest = restLargest(sector);
        if (rest > 0 && largest > 0)
            h[REST] = Math.max(0, cap * rest / largest - held(sector)[REST] * exposure(sector));
        return h;
    }

    /** Whether the limit is on, the bank lends (it has branches), and this is an industry with borrowers in the ledger. */
    public boolean applies(String sector) {
        return limitShare() > 0 && exposure != null && INDUSTRIES.containsKey(sector) && lends.getAsBoolean();
    }

    /**
     * THE GATE: how much of a new loan or bond of this industry the bank may
     * take - each borrower its demand's part of it, the four largest no more
     * than their headroom, the rest no more than keeps its largest firm under
     * the limit. All of it when the limit is off or the borrower is not an
     * industry's (the city, households). Called before the money is lent, so a
     * door resizes or refuses before anybody spends it.
     */
    public double grant(String sector, double asked) {
        if (!(asked > 0) || !applies(sector)) return asked;
        double[] d = demandShares(sector), h = headroom(sector);
        double granted = 0;
        for (int i = 0; i < BORROWERS; i++) granted += Math.min(d[i] * asked, h[i]);
        return Math.min(asked, granted);
    }

    /**
     * The most a door may lend this industry whole: what its borrowers with
     * headroom can take together, each up to its headroom, as book()'s
     * water-filling splits it. One firm at its limit leaves the others theirs:
     * a project or an interim loan the rest can carry is theirs, and only
     * the industry's whole room caps it (REV-LE1; the demand-share test it
     * replaced, the least headroom over demand, made one firm's limit the
     * industry's). Infinite where no limit applies.
     */
    public double room(String sector) {
        if (!applies(sector)) return Double.POSITIVE_INFINITY;
        double[] d = demandShares(sector), h = headroom(sector);
        double room = 0;
        for (int i = 0; i < BORROWERS; i++) if (d[i] > 0) room += h[i];
        return room;
    }

    /**
     * BOOKS what the bank has just lent this industry or bought of its bonds:
     * the amount split as grant() split it (each borrower its demand's part up
     * to its headroom), so each borrower's share of the industry's book moves
     * by what it took. Called before the instrument enters the book, while the
     * exposure read is still what it was. Past every borrower's headroom - a
     * door that did not ask - the rest is split by demand: the ledger follows
     * the book, whatever the gate said.
     */
    public void book(String sector, double amount) {
        if (!(amount > 0) || !INDUSTRIES.containsKey(sector)) return;
        // Off, with the industry at its size shares: lent by demand, it stays at them exactly.
        if (!applies(sector) && !held.containsKey(sector)) return;
        double[] d = demandShares(sector), split = split(sector, amount, d);
        double before = exposure(sector), after = before + amount;
        double[] f = held(sector);
        for (int i = 0; i < BORROWERS; i++) f[i] = after > 0 ? (f[i] * before + split[i]) / after : d[i];
        held.put(sector, f);
    }

    /** The water-filling split: the T at which each borrower takes min(demand x T, headroom), the parts summing to the amount. */
    private double[] split(String sector, double amount, double[] d) {
        double[] out = new double[BORROWERS];
        double[] h = applies(sector) ? headroom(sector) : null;
        if (h == null) {
            for (int i = 0; i < BORROWERS; i++) out[i] = d[i] * amount;
            return out;
        }
        double full = 0, open = 0;
        for (int i = 0; i < BORROWERS; i++) if (d[i] > 0) { full += h[i]; open += d[i]; }
        if (!(amount < full)) {
            // Past everyone's headroom (a door that did not ask): the headroom, then the excess by demand.
            for (int i = 0; i < BORROWERS; i++) if (d[i] > 0) out[i] = h[i] + d[i] * (amount - full);
            return out;
        }
        // Raise T past each borrower's breakpoint, headroom over demand, the lowest first.
        Integer[] order = new Integer[BORROWERS];
        for (int i = 0; i < BORROWERS; i++) order[i] = i;
        java.util.Arrays.sort(order, (a, b) -> Double.compare(breakpoint(h, d, a), breakpoint(h, d, b)));
        boolean[] capped = new boolean[BORROWERS];
        double fixed = 0;
        for (int i : order) {
            if (!(d[i] > 0) || fixed + open * breakpoint(h, d, i) >= amount) break;
            capped[i] = true;
            fixed += h[i];
            open -= d[i];
        }
        double t = open > 0 ? (amount - fixed) / open : 0;
        for (int i = 0; i < BORROWERS; i++) out[i] = capped[i] ? h[i] : d[i] * t;
        return out;
    }

    private static double breakpoint(double[] h, double[] d, int i) {
        return d[i] > 0 ? h[i] / d[i] : Double.POSITIVE_INFINITY;
    }

    /** The largest borrowers and groups the bank is exposed to, most first, each with its share of Tier 1 capital: a later screen's figure. */
    public List<Holding> largest(int n) {
        java.util.List<Holding> all = new java.util.ArrayList<>();
        java.util.Set<String> seen = new java.util.HashSet<>();
        double t1 = tierOne();
        for (String s : INDUSTRIES.keySet()) {
            for (int r = 1; r <= REST; r++) {
                Borrower b = new Borrower(s, r);
                Link l = groupOf(b);
                String name = l == null ? b.name() : l.group();
                if (!seen.add(name)) continue;
                double owed = groupOwed(b);
                all.add(new Holding(name, owed, t1 > 0 ? owed / t1 : Double.POSITIVE_INFINITY));
            }
        }
        all.sort((a, b) -> Double.compare(b.owed(), a.owed()));
        return all.subList(0, Math.min(n, all.size()));
    }

    /* ------------------------------- the save ------------------------------- */

    /** Each industry's borrowers' shares, for DataSave: what a month's end cannot give back once the limit has moved them. */
    public Map<String, double[]> toSave() {
        Map<String, double[]> out = new LinkedHashMap<>();
        for (Map.Entry<String, double[]> e : held.entrySet()) out.put(e.getKey(), e.getValue().clone());
        return out;
    }

    /** Back from a save; a missing or malformed industry starts at its size shares, the premise. */
    public void restore(Map<String, double[]> saved) {
        held.clear();
        if (saved == null) return;
        for (Map.Entry<String, double[]> e : saved.entrySet()) {
            double[] f = e.getValue();
            if (!INDUSTRIES.containsKey(e.getKey()) || f == null || f.length != BORROWERS) continue;
            double sum = 0;
            boolean ok = true;
            for (double x : f) { ok &= Double.isFinite(x) && x >= 0; sum += x; }
            if (ok && Math.abs(sum - 1) < 1e-6) held.put(e.getKey(), f.clone());
        }
    }

    /** A new city: every industry back at its size shares. */
    public void reset() { held.clear(); }
}
