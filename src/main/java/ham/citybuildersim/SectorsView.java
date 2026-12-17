package ham.citybuildersim;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * The Sectors list as a pure model (UX21): a row for each sector with what a
 * screen draws of it, the three orders it is sorted in, the one gate that
 * holds most of the plants, the one word the investors share, and the
 * sectors with nothing standing folded by why - read from the model's public
 * getters, changing nothing, keeping nothing and working out no figure the
 * model already has.
 *
 * WHY. The list was fifteen cards of one shape, each saying its gate and its
 * investors' word again: "roads 43%" seven times, "the bank is short of
 * capital" four, and fifteen cards of $0 for the businesses with nothing
 * standing (study ux19 b, mockups 1 and 2). What the list says once, and
 * when, is a decision about the model's figures, so it lives here where a
 * harness (SectorsViewCheck) holds it, and the screen only draws it. It
 * imports nothing of the ui package: its tones are the names of Palette's
 * fields, as Sankey's are, and a screen turns them into colours.
 */
public final class SectorsView {

    private SectorsView() { }

    /** A plant's lowest throttle is a gate worth saying only when it is under this share, the figure the list's words and its RUNNING AT have always used. */
    public static final double GATE_SAID = .995;

    /** The fewest plants that one gate must hold for the list to say it once on top: one plant held is its own card's word. */
    public static final int HELD_LEAST = 2;

    /** The fewest sectors that one investors' word kind must hold for the list to say it once as a cause: one refusal is its own card's word. */
    public static final int CAUSE_LEAST = 2;

    /** The tone of a move on last month, by the name of the ui.Palette field it is coloured from (as Sankey's tones are): no move, a gain, a loss. */
    public static final String TONE_MUTED = "TEXT_MUTED", TONE_GOOD = "GOOD", TONE_BAD = "BAD";

    /** The gates' heads, in BuildCard.GateKind's order: the sixth, since 0.7.122, the interest on its whole cost, and the seventh (I13-L) the mortgage lender's test - a column only where a building of the sector is a landlord's home. */
    public static final String[] GATE_HEADS = { "ore", "licence", "staff", "land", "pays", "interest", "lender" };

    /** A fold's reason for a sector whose best building passes every gate, and for one with no building of its own. */
    public static final String NOTHING_STOPS = "nothing stops it", NO_BUILDING = "no building of its own";

    /** A row's news: the sector lost money this month, or its investors were refused. */
    public static final String LOSING = "losing", REFUSED = "refused";

    /** Half a founding dollar, in thousands, below which a loss or change is folded into the summary. */
    private static final double FOUNDING_CHANGE_FLOOR = .0005;

    /* ------------------------- the figures the strip says (moved from SectorScreen, UX21) ------------------------- */

    /** Money as the list says it, in thousands of the model's unit: the one shape of a sum (Formats.dollars()), SectorScreen.m()'s. */
    private static String m(double thousands) { return Formats.INSTANCE.dollars(toDollars(thousands)); }

    /** The model counts in thousands. */
    private static double toDollars(double thousands) { return thousands * 1000; }

    /** A share as a whole percent, BuildScreen.pct()'s. */
    private static String pct(double share) { return Formats.INSTANCE.percentage(share, "%.0f%%"); }

    /**
     * The list's four figures as words, off the books and the sectors' plants
     * - a pure read, for the strip and the probes: what they kept and their
     * move, the sectors losing and the words naming them, the workers and
     * posts, the range they run at, the city's throttles under 100% with
     * their ranges, and the Build category the strip's door opens (D13).
     */
    public record Figures(double kept, double before, boolean compared, String moved, String moveTone, String keptInfo,
                          List<Sector> losing, String losers, String losingInfo, double workers, long posts,
                          String range, String throttles, String door) { }

    public static Figures figures(SectorBooks books, List<Sector> order, Denomination denomination) {
        double changeFloor = denomination.money(FOUNDING_CHANGE_FLOOR);
        double total = 0, before = 0, workers = 0;
        long posts = 0;
        List<Sector> losing = new ArrayList<>();
        for (Sector s : order) {
            SectorBooks.SectorMonth now = books.get(s), then = books.previous(s);
            total += now.netIncome();
            before += then.netIncome();
            workers += s.getWorkers();
            posts += s.getPostsOffered();
            if (now.netIncome() <= -changeFloor) losing.add(s);
        }
        losing.sort((a, b) -> Double.compare(books.get(a).netIncome(), books.get(b).netIncome()));
        double move = total - before;
        boolean compared = books.hasComparatives();
        boolean unchanged = Math.abs(move) < changeFloor;
        String moved = !compared ? "after tax"
                : unchanged ? "no change on last month"
                : (move > 0 ? "+" : "−") + m(Math.abs(move)) + " on last month";
        String moveTone = !compared || unchanged ? TONE_MUTED : move > 0 ? TONE_GOOD : TONE_BAD;
        String keptInfo = compared ? String.format("Last month %s. Business tax is charged on each company's own profit and "
                + "never refunded on a loss, so a city where half the sectors lose money still collects "
                + "from the other half.", m(before)) : null;
        StringBuilder all = new StringBuilder();
        for (Sector s : losing) {
            if (all.length() > 0) all.append("\n");
            all.append(s.label()).append("  ").append(m(books.get(s).netIncome()));
        }
        String named = losing.isEmpty() ? "every business made money"
                : losing.size() == 1 ? losing.get(0).label() + " " + m(books.get(losing.get(0)).netIncome())
                : losing.get(0).label() + " " + m(books.get(losing.get(0)).netIncome()) + ", "
                  + losing.get(1).label() + " " + m(books.get(losing.get(1)).netIncome())
                  + (losing.size() > 2 ? " and " + (losing.size() - 2) + " more" : "");

        double lo = Double.NaN, hi = Double.NaN;
        double[] thin = { Double.NaN, Double.NaN, Double.NaN, Double.NaN, Double.NaN, Double.NaN };
        double[] thick = { Double.NaN, Double.NaN, Double.NaN, Double.NaN, Double.NaN, Double.NaN };
        for (Sector s : order) {
            SectorFlow.Plant p = SectorFlow.plant(s);
            if (p.none() || p.posts() <= 0) continue;
            lo = Double.isNaN(lo) ? p.rate() : Math.min(lo, p.rate());
            hi = Double.isNaN(hi) ? p.rate() : Math.max(hi, p.rate());
            for (int k = 1; k < thin.length; k++) {
                double r = p.ratios()[k];
                thin[k] = Double.isNaN(thin[k]) ? r : Math.min(thin[k], r);
                thick[k] = Double.isNaN(thick[k]) ? r : Math.max(thick[k], r);
            }
        }
        StringBuilder throttles = new StringBuilder();
        for (int k = 1; k < thin.length; k++) {
            if (!(thin[k] < GATE_SAID)) continue;
            if (throttles.length() > 0) throttles.append(" · ");
            String a = pct(thin[k]), b = pct(thick[k]);
            throttles.append(SectorFlow.THROTTLES[k]).append(' ').append(a.equals(b) ? a : a.replace("%", "") + "–" + b);
        }
        // D13: the door goes to the Build category that relieves the thinnest of power, the road and health.
        String go = null;
        double least = Double.POSITIVE_INFINITY;
        String[][] doors = { { "1", "Utilities" }, { "3", BuildAdvice.ROADS }, { "4", "Healthcare" } };
        for (String[] d : doors) {
            double r = thin[Integer.parseInt(d[0])];
            if (Double.isFinite(r) && r < least && r < GATE_SAID) { least = r; go = d[1]; }
        }
        String range = Double.isNaN(lo) ? "—" : pct(lo).equals(pct(hi)) ? pct(lo)
                : pct(lo).replace("%", "") + "–" + pct(hi);
        String says = Double.isNaN(lo) ? "no plant standing" : throttles.length() == 0 ? "nothing in the city cuts it" : throttles.toString();
        return new Figures(total, before, compared, moved, moveTone, keptInfo, losing, named,
                losing.isEmpty() ? null : "Losing money this month, after tax:\n" + all, workers, posts, range, says, go);
    }

    /* ------------------------- a row for each sector ------------------------- */

    /**
     * One sector on the list: its Build family and group, what its plant runs at and the gate that holds it (a throttle's
     * index in SectorFlow.THROTTLES, -1 where none is under GATE_SAID or nothing stands), its workers and what stands and is
     * on site, what it kept this month and last, its share of all that was kept, and its news - where it is news.
     *
     * @param runsAt     the plant's rate; NaN with nothing standing
     * @param let        the homes let, for a landlord; NaN for any other
     * @param gate       the plant's lowest throttle where its ratio is under GATE_SAID, else -1
     * @param gateRatio  the plant's lowest ratio, the gate's or not; NaN with nothing standing
     * @param kept       the month's net income, the list's KEPT as it reads it, in thousands
     * @param keptBefore last month's
     * @param compared   whether last month is known (SectorBooks.hasComparatives())
     * @param changeFloor half a founding dollar in the row unit, in thousands
     * @param share      kept over the sum of all positive kept (negative for a loser); NaN when that sum is not positive
     * @param news       LOSING when kept is under nothing, REFUSED when its investors' word is a credit or a money one, else null
     */
    public record Row(Sector sector, String family, String group, double runsAt, double let, int gate, double gateRatio,
                      double workers, long standing, long onSite, double kept, double keptBefore, boolean compared,
                      double changeFloor, double share, String news) {
        /** What it kept against last month's, in thousands; 0 before a month to compare. */
        public double move() { return compared ? kept - keptBefore : 0; }

        /** The move as the row says it: "+$1.8k", "−$630", "no change"; nothing before a month to compare. */
        public String moved() {
            double move = move();
            return !compared ? "" : Math.abs(move) < changeFloor ? "no change" : (move > 0 ? "+" : "−") + m(Math.abs(move));
        }

        /** ...its tone, by Palette field name: no move is no news ("+$0" read green, 0.7.21). */
        public String moveTone() {
            double move = move();
            return !compared || Math.abs(move) < changeFloor ? TONE_MUTED : move < 0 ? TONE_BAD : TONE_GOOD;
        }
    }

    /** The sectors in Build's market order: by the group their own buildings are under (BuildCard.groupRank()), then as Sectors lists them. */
    public static List<Sector> marketOrder(Game game) {
        List<Sector> all = new ArrayList<>(game.getSectors().all());
        Map<Sector, Integer> rank = new java.util.HashMap<>();
        for (Sector s : all) rank.put(s, BuildCard.groupRank(BuildCard.groupOf(game, s)));
        all.sort((a, b) -> Integer.compare(rank.get(a), rank.get(b)));
        return all;
    }

    /** Every sector of the game as a row, in market order. */
    public static List<Row> rows(Game game) {
        SectorBooks books = game.getSectorBooks();
        boolean compared = books.hasComparatives();
        List<Sector> order = marketOrder(game);
        double changeFloor = game.getDenomination().money(FOUNDING_CHANGE_FLOOR);
        double positive = 0;
        for (Sector s : order) positive += Math.max(0, books.get(s).netIncome());
        List<Row> rows = new ArrayList<>();
        for (Sector s : order) {
            SectorFlow.Plant plant = SectorFlow.plant(s);
            double kept = books.get(s).netIncome();
            int low = plant.lowest();
            boolean said = low >= 0 && plant.ratios()[low] < GATE_SAID;
            BuildCard.WordKind kind = BuildCard.sectorInvestors(game, s).kind();
            String news = kept < 0 ? LOSING : kind == BuildCard.WordKind.CREDIT || kind == BuildCard.WordKind.MONEY ? REFUSED : null;
            rows.add(new Row(s, BuildCard.categoryOf(game, s), BuildCard.groupOf(game, s), plant.rate(), plant.let(),
                    said ? low : -1, low >= 0 ? plant.ratios()[low] : Double.NaN, plant.workers(), plant.standing(), plant.onSite(),
                    kept, books.previous(s).netIncome(), compared, changeFloor, positive > 0 ? kept / positive : Double.NaN, news));
        }
        return rows;
    }

    /* ------------------------- the three orders ------------------------- */

    /** The orders the list is sorted in: by family (Build's market order), the biggest kept first, the lowest run first. */
    public enum Order { FAMILY, KEPT, RUNS }

    private static final List<String> KEYS = Arrays.asList(Sectors.KEYS);

    /** Build's market order on rows: the group's rank, then the registry's. */
    private static final Comparator<Row> MARKET = Comparator.<Row>comparingInt(r -> BuildCard.groupRank(r.group()))
            .thenComparingInt(r -> KEYS.indexOf(r.sector().key()));

    /** The rows in an order, a copy: FAMILY the market order; KEPT the biggest kept first; RUNS the lowest runsAt first, nothing standing last; ties in the market order. */
    public static List<Row> sorted(List<Row> rows, Order order) {
        List<Row> out = new ArrayList<>(rows);
        switch (order) {
            case KEPT -> out.sort(Comparator.comparingDouble(Row::kept).reversed().thenComparing(MARKET));
            case RUNS -> out.sort(Comparator.<Row>comparingInt(r -> r.standing() > 0 ? 0 : 1)
                    .thenComparingDouble(Row::runsAt).thenComparing(MARKET));
            default -> out.sort(MARKET);
        }
        return out;
    }

    /* ------------------------- what the list says once ------------------------- */

    /** The gate that holds the most plants: the throttle (an index of SectorFlow.THROTTLES), its name, the lowest ratio among its rows, and the sectors it holds, in the rows' order. */
    public record Gate(int throttle, String name, double ratio, List<Sector> sectors) { }

    /** Of the rows with a plant standing and a gate, the throttle that is the gate of most of them; null unless it holds strictly more rows than any other and at least HELD_LEAST. */
    public static Gate heldMost(List<Row> rows) {
        int[] held = new int[SectorFlow.THROTTLES.length];
        for (Row r : rows) if (r.standing() > 0 && r.gate() >= 0) held[r.gate()]++;
        int best = -1;
        boolean tied = false;
        for (int k = 0; k < held.length; k++) {
            if (held[k] == 0) continue;
            if (best < 0 || held[k] > held[best]) { best = k; tied = false; }
            else if (held[k] == held[best]) tied = true;
        }
        if (best < 0 || tied || held[best] < HELD_LEAST) return null;
        double ratio = Double.POSITIVE_INFINITY;
        List<Sector> sectors = new ArrayList<>();
        for (Row r : rows) {
            if (r.standing() <= 0 || r.gate() != best) continue;
            ratio = Math.min(ratio, r.gateRatio());
            sectors.add(r.sector());
        }
        return new Gate(best, SectorFlow.THROTTLES[best], ratio, sectors);
    }

    /** The investors' word kind most sectors share, its word, and the sectors it is said of, in the order given. */
    public record Cause(BuildCard.WordKind kind, String word, List<Sector> sectors) { }

    /** The kinds that are no cause to say once: there is enough, no word yet, none of the kinds, a building going up, a sale. */
    private static final java.util.Set<BuildCard.WordKind> NOT_CAUSES = java.util.EnumSet.of(BuildCard.WordKind.ENOUGH,
            BuildCard.WordKind.NONE, BuildCard.WordKind.OTHER, BuildCard.WordKind.BUILDING, BuildCard.WordKind.SELLING);

    /** The word kind (not one of NOT_CAUSES) said of the most sectors, at least CAUSE_LEAST, the earlier kind of BuildCard.WordKind on a tie; null else. Its word is the shared one where all its sectors' words are equal, else the kind's own. */
    public static Cause sharedCause(List<BuildCard.SectorInvestors> words) {
        Map<BuildCard.WordKind, List<BuildCard.SectorInvestors>> by = new EnumMap<>(BuildCard.WordKind.class);
        for (BuildCard.SectorInvestors si : words) {
            if (!NOT_CAUSES.contains(si.kind())) by.computeIfAbsent(si.kind(), k -> new ArrayList<>()).add(si);
        }
        BuildCard.WordKind best = null;
        for (var e : by.entrySet()) if (best == null || e.getValue().size() > by.get(best).size()) best = e.getKey();
        if (best == null || by.get(best).size() < CAUSE_LEAST) return null;
        List<Sector> sectors = new ArrayList<>();
        String word = null;
        boolean same = true;
        for (BuildCard.SectorInvestors si : by.get(best)) {
            sectors.add(si.owner());
            if (word == null) word = si.word();
            else if (!word.equals(si.word())) same = false;
        }
        return new Cause(best, same && word != null && !word.isEmpty() ? word : kindWord(best), sectors);
    }

    /** ...on the rows' sectors' own words this month (BuildCard.sectorInvestors()). */
    public static Cause sharedCause(Game game, List<Row> rows) {
        List<BuildCard.SectorInvestors> words = new ArrayList<>();
        for (Row r : rows) words.add(BuildCard.sectorInvestors(game, r.sector()));
        return sharedCause(words);
    }

    /** A word kind's word, before the sector's (SectorScreen's card and its Investors page say it). */
    public static String kindWord(BuildCard.WordKind k) {
        switch (k) {
            case BUILDING: return "building";
            case SELLING:  return "selling";
            case LAND:     return "land";
            case STAFF:    return "staff";
            case LICENCE:  return "licence";
            case ORE:      return "ore";
            case SUPPLY:   return "supply";
            case CREDIT:   return "credit";
            case MONEY:    return "money";
            case ENOUGH:   return "enough";
            case NONE:     return "no word yet";
            default:       return "holding";
        }
    }

    /* ------------------------- nothing standing, folded by why ------------------------- */

    /** The sectors with nothing standing for one reason: the first gate their best building meets (null kind where none does, or none is theirs), its head in the investors' words. */
    public record Fold(String reason, BuildCard.GateKind kind, List<Sector> sectors) { }

    /** The sectors with nothing standing and nothing on site, folded by the gate their best building (the highest investors' estimate among their own market buildings) meets first, the largest fold first and each one's sectors in market order. */
    public static List<Fold> folds(Game game, List<Row> rows) {
        Map<String, List<Sector>> by = new LinkedHashMap<>();
        Map<String, BuildCard.GateKind> kinds = new LinkedHashMap<>();
        for (Row r : sorted(rows, Order.FAMILY)) {
            if (r.standing() != 0 || r.onSite() != 0) continue;
            BuildCard.Investors best = bestOfMonth(game, r.sector());
            BuildCard.GateKind kind = gateOf(best);
            String reason = reasonOf(best);
            by.computeIfAbsent(reason, k -> new ArrayList<>()).add(r.sector());
            kinds.put(reason, kind);
        }
        List<Fold> folds = new ArrayList<>();
        for (var e : by.entrySet()) folds.add(new Fold(e.getKey(), kinds.get(e.getKey()), e.getValue()));
        folds.sort((a, b) -> Integer.compare(b.sectors().size(), a.sectors().size()));
        return folds;
    }

    /** The first gate a best building meets; null where it meets none or there is no building (ChainView's breaks say it too). */
    static BuildCard.GateKind gateOf(BuildCard.Investors best) {
        return best == null || best.own() == null ? null : best.own().kind();
    }

    /** The word a best building's gate is said in: its head in the investors' words, NOTHING_STOPS where it meets none, NO_BUILDING with no building. */
    static String reasonOf(BuildCard.Investors best) {
        BuildCard.GateKind kind = gateOf(best);
        return best == null ? NO_BUILDING : kind == null ? NOTHING_STOPS : GATE_HEADS[kind.ordinal()];
    }

    /**
     * A sector's best building as it was weighed, with the free ground and the deposit its gates read then. The player can move
     * either within the month (a plot bought, ground rezoned, an order that takes ground, a parcel with ore), and when one moves the
     * held weighing is no longer its building's (REV-UX21). Null template and investors for a sector with no building of its own.
     */
    private record Held(BuildingsTemplate template, BuildCard.Investors best, double ground, boolean deposit) {

        /** Whether the ground and the deposit its building's gates read are still what they were when it was weighed. */
        boolean stands(Game game) {
            return template == null || Double.compare(ground, game.freeGroundFor(template)) == 0 && deposit == depositFor(game, template);
        }
    }

    /** Whether the building's deposit gate would pass today: false for a building with no deposit to dig (its gate is Mark.NONE). */
    private static boolean depositFor(Game game, BuildingsTemplate t) {
        return Game.siteOf(t) != null && game.hasDepositFor(t, 1);
    }

    /**
     * The best buildings weighed for one city in one month (KT2: a redraw of the list weighs none). Keyed on the city's Sectors,
     * which a load makes new (buildWorld() builds a fresh EconomyManager) where the Game is loaded in place. Held strongly: the one
     * city last drawn, let go at the next read of another city, sectors or month.
     */
    private static final class MonthsBest {
        final Sectors sectors;
        final int month;
        final Map<Sector, Held> by = new java.util.HashMap<>();

        MonthsBest(Game game) {
            this.sectors = game.getSectors();
            this.month = game.getMonth();
        }

        boolean isFor(Game game) {
            return sectors == game.getSectors() && month == game.getMonth();
        }
    }

    private static MonthsBest monthsBest;

    /**
     * The sector's best building (bestBuilding()) as the month first weighed it. It is held for the city, its sectors and the month,
     * and weighed afresh when its own free ground or deposit moves (Held.stands()). The list draws its folds on every redraw, and each
     * weighing is a building's whole investors' line: 91 of them for the sectors with nothing standing. Any other move in the month
     * (a policy put in place, say) shows in the folds from the next month, as the list's other figures do; a sector's own Investors
     * page weighs live.
     */
    static synchronized BuildCard.Investors bestOfMonth(Game game, Sector sector) {
        if (monthsBest == null || !monthsBest.isFor(game)) monthsBest = new MonthsBest(game);
        Held held = monthsBest.by.get(sector);
        if (held == null || !held.stands(game)) {
            Best b = best(game, sector);
            held = b == null ? new Held(null, null, Double.NaN, false)
                    : new Held(b.template(), b.investors(), game.freeGroundFor(b.template()), depositFor(game, b.template()));
            monthsBest.by.put(sector, held);
        }
        return held.best();
    }

    /** The sector's own market building the investors' estimate favours most, with its line; null with none. */
    static BuildCard.Investors bestBuilding(Game game, Sector sector) {
        Best b = best(game, sector);
        return b == null ? null : b.investors();
    }

    /** A best building's template and its investors' line. */
    private record Best(BuildingsTemplate template, BuildCard.Investors investors) { }

    /** ...the first of the highest estimate in the catalogue's order, a number over NaN, each building weighed once; null with none. */
    private static Best best(Game game, Sector sector) {
        Best best = null;
        for (BuildingsTemplate t : game.getBuildingManager().getTemplates()) {
            if (BuildCard.ownerOf(game, t) != sector || BuildCard.citys(t)) continue;
            BuildCard.Investors inv = BuildCard.investors(game, t);
            double was = best == null ? Double.NaN : best.investors().estimate();
            if (best == null || inv.estimate() > was || Double.isNaN(was) && !Double.isNaN(inv.estimate())) best = new Best(t, inv);
        }
        return best;
    }
}
