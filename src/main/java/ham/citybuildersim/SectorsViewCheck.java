package ham.citybuildersim;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import java.io.OutputStream;
import java.io.PrintStream;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.EnumMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Random;
import java.util.Set;

/**
 * The Sectors list's model, checked (UX21): SectorsView's rows are the getters' figures, its three orders are permutations
 * in their orders, the gate it says once is the one the most standing rows name, the cause it says once the word kind the
 * most sectors share, each sector with nothing standing is in one fold by the gate its best building meets, the shares of
 * what was kept sum to one, the strip's four figures are the rows' sums, and the folds' best buildings, held for the
 * month, are weighed afresh a month on and when a rezone or a buy moves the ground their gates read.
 *
 * WHY. SectorsView decides what the list says once and when - a gate held by two plants or by twenty, a cause shared by
 * two sectors or by four - and the screen only draws it, so the thresholds are held here from both sides, on rows made by
 * hand, and what it reads off a city is held to the model's own getters, on the playtest's young town and on the city of
 * millions (SankeyCheck's second city).
 */
public class SectorsViewCheck {

    static int fails = 0;
    static final PrintStream out = System.out;
    static final PrintStream QUIET = new PrintStream(OutputStream.nullOutputStream());

    /** The playtest's young town, as LongPlaytest.probeTodayCity founds it, is played this many months more before it is read. */
    static final int MONTHS = 3;

    /** Two figures that are one sum worked in two ways differ by a billionth at most. */
    static final double NEAR = 1e-9;

    /** The list folds losses and movements below half a founding dollar, in the model's thousands. */
    static final double HALF_FOUNDING_DOLLAR = .5 / 1000;

    static void check(String label, boolean ok, Object seen) {
        if (!ok) fails++;
        String s = seen == null ? "" : seen.toString();
        out.printf("%-100s %s%s%n", label, ok ? "OK" : "FAIL", s.isEmpty() ? "" : "  (" + (s.length() > 600 ? s.substring(0, 600) + "..." : s) + ")");
    }

    /** One city and its rows, as SectorsView reads them. */
    record City(String name, Game game, List<SectorsView.Row> rows) { }

    static boolean same(double a, double b) { return Double.compare(a, b) == 0; }

    /** Whether words hold no character a UTF-8 text read through Latin-1 leaves: a C1 control (U+0080 to U+009F), an Â or an â (its lead bytes). */
    static boolean readsWhole(String words) {
        return words.chars().noneMatch(ch -> ch >= 0x80 && ch <= 0x9F || ch == 'Â' || ch == 'â');
    }

    public static void main(String[] args) throws Exception {
        Locale.setDefault(Locale.CANADA);
        try {
            GameFiles files = GameFiles.scratch("sectorsView");
            PrintStream real = System.out;
            Game g;
            System.setOut(QUIET);
            try {
                g = LongPlaytest.probeTodayCity(files, null);
                LongPlaytest.probePlay(g, g.getMonth() + MONTHS);
            } finally {
                System.setOut(real);
            }
            sections(new City("the young town", g, SectorsView.rows(g)));
            // The city of millions (SankeyCheck's, MoneyPagesCheck's): the same town with every stack TIMES as many, and a month on.
            System.setOut(QUIET);
            try {
                BuildingManager bm = g.getBuildingManager();
                for (BuildingsStacks stack : List.copyOf(bm.getStacksView())) bm.addStack(stack.getBuilding(), stack.getQuantity() * (MoneyPagesCheck.TIMES - 1), true);
                LongPlaytest.probePlay(g, g.getMonth() + 1);
            } finally {
                System.setOut(real);
            }
            /*
             * THE JUMP'S MONTHS LEAVE A CITY OF NUMBERS (HF1, 2026-12-05). On HF1's path the families' tier fit (FamilyModel
             * .fitTiers()) drove fifteen family cells to 5.9e-315 households in the month the rents ran 227 times the income;
             * their savings and debt, divided by that, went NaN, then the care they paid, the deaths, and every cohort: this city
             * read NaN people and staffed none of its posts. Under FamilyModel.FIT_ZERO of its stage a fitted cell holds none.
             */
            double people = g.getCohorts().total();
            java.util.List<String> residue = new java.util.ArrayList<>();
            for (FamilyStructure shape : FamilyStructure.values()) {
                for (PayTier tier : PayTier.values()) {
                    double n = g.getFamilies().get(shape, tier);
                    if (!(n >= 0) || n > 0 && n < 1e-100) residue.add(shape + ":" + tier + " " + n);
                }
            }
            check("the city of millions: its people are a number a month after the jump (" + Math.round(people) + ")", Double.isFinite(people) && people > 0, null);
            check("the city of millions: no family cell holds a residue of households, a count under 1e-100 that is not none", residue.isEmpty(), residue);
            MoneyAudit.Result audit = g.getLastMoneyAudit();
            check("the city of millions: ...and its money audit closed on the month", audit != null
                    && Math.abs(audit.residual) <= MoneyAudit.tolerance(audit.moved()), audit == null ? null : audit.residual);
            sections(new City("the city of millions", g, SectorsView.rows(g)));
            held(g, real);
            moves(g, real);
            reformedMoves(g.getSectors().all().iterator().next());
        } catch (Throwable t) {
            t.printStackTrace(out);
            fails++;
        }
        out.println(fails == 0 ? "SectorsViewCheck: all OK" : "SectorsViewCheck: " + fails + " FAILED");
        System.exit(fails == 0 ? 0 : 1);
    }

    /** Every section on the city as it stands now: the rows are a snapshot of the game, so a city is read before it is played on. */
    static void sections(City city) {
        List<City> cities = List.of(city);
        every(cities);
        orders(cities);
        gateHeldMost(cities);
        sharedCause(cities);
        folds(cities);
        shares(cities);
        figures(cities);
    }

    /** The headings already printed: a section runs once for each city and says its heading once. */
    static final Set<String> HEADED = new HashSet<>();

    static void head(String heading) {
        if (HEADED.add(heading)) out.println(heading);
    }

    static List<String> keys(List<SectorsView.Row> rows) {
        List<String> k = new ArrayList<>();
        for (SectorsView.Row r : rows) k.add(r.sector().key());
        return k;
    }

    /* =====================================================================
       1. EVERY SECTOR ONE ROW, ITS FIGURES THE GETTERS'
       ===================================================================== */

    static void every(List<City> cities) {
        head("--- 1. every sector is one row, once, and its figures are the model's getters' ---");
        for (City c : cities) {
            Game g = c.game();
            SectorBooks books = g.getSectorBooks();
            List<SectorsView.Row> rows = c.rows();
            check(c.name() + ": a row for each of the " + Sectors.KEYS.length + " keys of Sectors.KEYS, each once",
                    rows.size() == Sectors.KEYS.length && new HashSet<>(keys(rows)).equals(new HashSet<>(Arrays.asList(Sectors.KEYS))), keys(rows).size() + " rows");
            List<String> market = new ArrayList<>();
            for (Sector s : SectorsView.marketOrder(g)) market.add(s.key());
            check(c.name() + ": the rows come in the market order", keys(rows).equals(market), market);
            int off = 0;
            StringBuilder said = new StringBuilder();
            boolean someStanding = false, someNot = false;
            for (SectorsView.Row r : rows) {
                Sector s = r.sector();
                SectorFlow.Plant p = SectorFlow.plant(s);
                int low = p.lowest();
                int gate = low >= 0 && p.ratios()[low] < SectorsView.GATE_SAID ? low : -1;
                boolean ok = same(r.runsAt(), p.rate()) && same(r.let(), p.let()) && r.gate() == gate
                        && r.standing() == p.standing() && r.onSite() == p.onSite() && same(r.workers(), p.workers())
                        && same(r.kept(), books.get(s).netIncome()) && same(r.keptBefore(), books.previous(s).netIncome())
                        && r.compared() == books.hasComparatives()
                        && java.util.Objects.equals(r.family(), BuildCard.categoryOf(g, s)) && java.util.Objects.equals(r.group(), BuildCard.groupOf(g, s))
                        && (r.gate() < 0 || same(r.gateRatio(), p.ratios()[r.gate()]) && r.gateRatio() < SectorsView.GATE_SAID)
                        && (low < 0 ? Double.isNaN(r.gateRatio()) : same(r.gateRatio(), p.ratios()[low]))
                        && (r.news() == null || r.news().equals(SectorsView.LOSING) || r.news().equals(SectorsView.REFUSED))
                        && (r.kept() < 0) == SectorsView.LOSING.equals(r.news());
                if (!ok) { off++; said.append(s.label()).append(' '); }
                someStanding |= r.standing() > 0;
                someNot |= r.standing() == 0;
            }
            check(c.name() + ": each row's runsAt, let, gate, workers, standing, on site, kept, kept before, compared, family, group and news are the getters'",
                    off == 0, off == 0 ? "" : off + " off: " + said);
            double changeFloor = g.getDenomination().money(HALF_FOUNDING_DOLLAR);
            int moves = 0, offMove = 0;
            for (SectorsView.Row r : rows) {
                double move = books.get(r.sector()).netIncome() - books.previous(r.sector()).netIncome();
                boolean still = Math.abs(move) < changeFloor;
                boolean ok = !r.compared() ? r.moved().isEmpty() && SectorsView.TONE_MUTED.equals(r.moveTone())
                        : same(r.move(), move) && (still ? r.moved().equals("no change") && SectorsView.TONE_MUTED.equals(r.moveTone())
                        : r.moved().startsWith(move > 0 ? "+" : "−") && (move > 0 ? SectorsView.TONE_GOOD : SectorsView.TONE_BAD).equals(r.moveTone()));
                if (!ok || !same(r.changeFloor(), changeFloor)) offMove++;
                if (r.compared() && !still) moves++;
            }
            check(c.name() + ": each row's move on last month is its books' two months apart, its sign and tone the move's, no change and muted under half a dollar (" + moves + " moved)",
                    offMove == 0, offMove + " off");
            check(c.name() + ": the fixture has sectors with a plant standing and sectors without (" + rows.size() + " rows)", someStanding && someNot, "");
            int gates = 0;
            for (SectorsView.Row r : rows) if (r.gate() >= 0) gates++;
            out.println("   " + c.name() + ": " + gates + " of " + rows.size() + " rows name a gate under " + SectorsView.GATE_SAID);
        }
    }

    /* =====================================================================
       2. THE THREE ORDERS
       ===================================================================== */

    static void orders(List<City> cities) {
        head("--- 2. the three orders: each a permutation of the rows, each in its order ---");
        for (City c : cities) {
            List<SectorsView.Row> rows = c.rows();
            List<SectorsView.Row> shuffled = new ArrayList<>(rows);
            Collections.shuffle(shuffled, new Random(21));
            for (SectorsView.Order o : SectorsView.Order.values()) {
                for (List<SectorsView.Row> input : List.of(rows, shuffled)) {
                    List<SectorsView.Row> got = SectorsView.sorted(input, o);
                    check(c.name() + ": " + o + (input == rows ? "" : " of the rows shuffled") + " is a permutation of the " + rows.size() + " rows",
                            got.size() == rows.size() && new HashSet<>(keys(got)).equals(new HashSet<>(keys(rows))) && got.size() == new HashSet<>(got).size(), "");
                }
            }
            List<String> market = new ArrayList<>();
            for (Sector s : SectorsView.marketOrder(c.game())) market.add(s.key());
            check(c.name() + ": FAMILY is the market order, whatever order it is given", keys(SectorsView.sorted(rows, SectorsView.Order.FAMILY)).equals(market)
                    && keys(SectorsView.sorted(shuffled, SectorsView.Order.FAMILY)).equals(market), market);

            List<SectorsView.Row> kept = SectorsView.sorted(shuffled, SectorsView.Order.KEPT);
            boolean down = true, tiesInMarket = true;
            for (int i = 1; i < kept.size(); i++) {
                down &= kept.get(i - 1).kept() >= kept.get(i).kept();
                if (kept.get(i - 1).kept() == kept.get(i).kept()) tiesInMarket &= market.indexOf(kept.get(i - 1).sector().key()) < market.indexOf(kept.get(i).sector().key());
            }
            check(c.name() + ": KEPT is the biggest first, never rising, ties in the market order", down && tiesInMarket,
                    kept.stream().map(r -> r.sector().label() + " " + Math.round(r.kept())).toList());

            List<SectorsView.Row> runs = SectorsView.sorted(shuffled, SectorsView.Order.RUNS);
            boolean up = true, noneLast = true, seenNone = false;
            for (int i = 0; i < runs.size(); i++) {
                SectorsView.Row r = runs.get(i);
                if (r.standing() <= 0) seenNone = true;
                else noneLast &= !seenNone;
                if (i > 0 && runs.get(i - 1).standing() > 0 && r.standing() > 0) up &= runs.get(i - 1).runsAt() <= r.runsAt();
            }
            check(c.name() + ": RUNS is the lowest first, never falling, and what has nothing standing comes last", up && noneLast,
                    runs.stream().filter(r -> r.standing() > 0).map(r -> r.sector().label() + " " + Math.round(100 * r.runsAt()) + "%").toList());
        }
    }

    /* =====================================================================
       3. THE GATE HELD MOST
       ===================================================================== */

    /** A row made by hand: a sector, what stands, the gate it names and its ratio; nothing else is read by heldMost(). */
    static SectorsView.Row row(Sector s, long standing, int gate, double ratio) {
        return new SectorsView.Row(s, "Industry", "Food mills", standing > 0 ? .5 : Double.NaN, Double.NaN, gate, ratio, 0, standing, 0, 0, 0, false, HALF_FOUNDING_DOLLAR, Double.NaN, null);
    }

    static void gateHeldMost(List<City> cities) {
        head("--- 3. the gate held most: the throttle the most standing rows name, strictly, and at least HELD_LEAST of them ---");
        for (City c : cities) {
            List<SectorsView.Row> rows = c.rows();
            int[] held = new int[SectorFlow.THROTTLES.length];
            for (SectorsView.Row r : rows) if (r.standing() > 0 && r.gate() >= 0) held[r.gate()]++;
            int top = 0;
            for (int k = 1; k < held.length; k++) if (held[k] > held[top]) top = k;
            int others = 0;
            for (int k = 0; k < held.length; k++) if (k != top) others = Math.max(others, held[k]);
            boolean said = held[top] > others && held[top] >= SectorsView.HELD_LEAST;
            SectorsView.Gate got = SectorsView.heldMost(rows);
            String counts = "";
            for (int k = 0; k < held.length; k++) counts += (k == 0 ? "" : ", ") + SectorFlow.THROTTLES[k] + " " + held[k];
            if (said) {
                double lowest = Double.POSITIVE_INFINITY;
                List<Sector> mine = new ArrayList<>();
                for (SectorsView.Row r : rows) if (r.standing() > 0 && r.gate() == top) { lowest = Math.min(lowest, r.gateRatio()); mine.add(r.sector()); }
                check(c.name() + ": the gate held most is " + SectorFlow.THROTTLES[top] + ", the gate of " + held[top] + " plants",
                        got != null && got.throttle() == top && got.name().equals(SectorFlow.THROTTLES[top]) && same(got.ratio(), lowest) && got.sectors().equals(mine),
                        got == null ? "none said; gates: " + counts : got.name() + " " + Math.round(100 * got.ratio()) + "% over " + got.sectors().size() + " sectors; gates: " + counts);
            } else {
                check(c.name() + ": no gate is held by strictly more plants than any other, and at least " + SectorsView.HELD_LEAST + ": none is said",
                        got == null, (got == null ? "none said" : got.name()) + "; gates: " + counts);
            }
        }
        // each side of the thresholds, on rows made by hand
        if (!HEADED.add("hand-made rows, the gate")) return;   // the thresholds are the model's, not the city's: once
        List<Sector> all = cities.get(0).game().getSectors().all();
        int least = SectorsView.HELD_LEAST;
        if (all.size() < 2 * least + 2) { check("the city has sectors enough to make the hand-made rows", false, all.size()); return; }
        int a = 1, b = 3;   // two throttles of SectorFlow.THROTTLES
        List<SectorsView.Row> few = new ArrayList<>(), exact = new ArrayList<>(), tie = new ArrayList<>(), over = new ArrayList<>(), idle = new ArrayList<>(), noGate = new ArrayList<>();
        for (int i = 0; i < least - 1; i++) few.add(row(all.get(i), 1, a, .5));
        for (int i = 0; i < least; i++) exact.add(row(all.get(i), 1, a, .5 - .01 * i));
        tie.addAll(exact);
        for (int i = 0; i < least; i++) tie.add(row(all.get(least + i), 1, b, .4));
        over.addAll(tie);
        over.add(row(all.get(2 * least), 1, a, .3));
        for (int i = 0; i < least; i++) idle.add(row(all.get(i), 0, a, .5));
        for (int i = 0; i < least; i++) noGate.add(row(all.get(i), 1, -1, 1));
        check("HELD_LEAST - 1 (" + (least - 1) + ") plants held by a gate: none is said", SectorsView.heldMost(few) == null, "");
        SectorsView.Gate g = SectorsView.heldMost(exact);
        check("HELD_LEAST (" + least + ") plants held by a gate: it is said, its ratio the lowest of them",
                g != null && g.throttle() == a && g.sectors().size() == least && same(g.ratio(), .5 - .01 * (least - 1)), g == null ? "none" : g.name() + " " + g.ratio());
        check("two gates held by HELD_LEAST plants each: a tie, none is said", SectorsView.heldMost(tie) == null, "");
        g = SectorsView.heldMost(over);
        check("one more plant on one of the two: it is said, with the " + (least + 1) + " it holds", g != null && g.throttle() == a && g.sectors().size() == least + 1 && same(g.ratio(), .3), g == null ? "none" : g.name());
        check("HELD_LEAST rows with a gate and nothing standing: none is said", SectorsView.heldMost(idle) == null, "");
        check("HELD_LEAST rows standing with no gate (-1): none is said", SectorsView.heldMost(noGate) == null, "");
        check("no rows: none is said", SectorsView.heldMost(List.of()) == null, "");
    }

    /* =====================================================================
       4. THE SHARED CAUSE
       ===================================================================== */

    static BuildCard.SectorInvestors said(Sector s, BuildCard.WordKind kind, String word) {
        return new BuildCard.SectorInvestors(s, word, kind, false, false, 0, 0, false);
    }

    /** The kinds that are no cause to say once, as the list's alarm is defined: there is enough, no word yet, none of the kinds, a building going up, a sale. */
    static final Set<BuildCard.WordKind> NO_CAUSE = Set.of(BuildCard.WordKind.ENOUGH, BuildCard.WordKind.NONE, BuildCard.WordKind.OTHER,
            BuildCard.WordKind.BUILDING, BuildCard.WordKind.SELLING);

    static void sharedCause(List<City> cities) {
        head("--- 4. the shared cause: the word kind the most sectors share, at least CAUSE_LEAST ---");
        for (City c : cities) {
            Map<BuildCard.WordKind, List<Sector>> by = new EnumMap<>(BuildCard.WordKind.class);
            Map<BuildCard.WordKind, Integer> count = new EnumMap<>(BuildCard.WordKind.class);
            for (SectorsView.Row r : c.rows()) {
                BuildCard.WordKind k = BuildCard.sectorInvestors(c.game(), r.sector()).kind();
                count.merge(k, 1, Integer::sum);
                if (!NO_CAUSE.contains(k)) by.computeIfAbsent(k, x -> new ArrayList<>()).add(r.sector());
            }
            int most = 0;
            for (var e : by.entrySet()) most = Math.max(most, e.getValue().size());
            SectorsView.Cause got = SectorsView.sharedCause(c.game(), c.rows());
            if (most >= SectorsView.CAUSE_LEAST) {
                check(c.name() + ": the cause is the kind " + (got == null ? "?" : got.kind()) + ", said of the " + most + " sectors that share it",
                        got != null && by.get(got.kind()).equals(got.sectors()) && got.sectors().size() == most && !got.word().isEmpty(),
                        got == null ? "none said; kinds: " + count : got.kind() + ": \"" + got.word() + "\" of " + got.sectors().size() + "; kinds: " + count);
            } else {
                check(c.name() + ": no kind is shared by " + SectorsView.CAUSE_LEAST + " sectors that is a cause: none is said", got == null, "kinds: " + count);
            }
        }
        if (!HEADED.add("hand-made words, the cause")) return;
        List<Sector> all = cities.get(0).game().getSectors().all();
        int least = SectorsView.CAUSE_LEAST;
        if (all.size() < 2 * least + 3) { check("the city has sectors enough to make the hand-made words", false, all.size()); return; }
        BuildCard.WordKind credit = BuildCard.WordKind.CREDIT, money = BuildCard.WordKind.MONEY, land = BuildCard.WordKind.LAND;
        List<BuildCard.SectorInvestors> few = new ArrayList<>(), exact = new ArrayList<>(), unlike = new ArrayList<>(), tie = new ArrayList<>(), over = new ArrayList<>();
        for (int i = 0; i < least - 1; i++) few.add(said(all.get(i), credit, "the bank is short of capital"));
        for (int i = 0; i < least; i++) exact.add(said(all.get(i), credit, "the bank is short of capital"));
        for (int i = 0; i < least; i++) unlike.add(said(all.get(i), credit, "the bank is short of capital " + i));
        tie.addAll(exact);
        for (int i = 0; i < least; i++) tie.add(said(all.get(least + i), land, "no land"));
        over.addAll(tie);
        over.add(said(all.get(2 * least), land, "no land"));
        check("CAUSE_LEAST - 1 (" + (least - 1) + ") sectors with one kind of word: none is said", SectorsView.sharedCause(few) == null, "");
        SectorsView.Cause got = SectorsView.sharedCause(exact);
        check("CAUSE_LEAST (" + least + ") sectors with one kind and one word: it is said, in that word",
                got != null && got.kind() == credit && got.sectors().size() == least && got.word().equals("the bank is short of capital"), got == null ? "none" : got.word());
        got = SectorsView.sharedCause(unlike);
        check("...their words unlike: the kind's own word, SectorsView.kindWord()", got != null && got.word().equals(SectorsView.kindWord(credit)), got == null ? "none" : got.word());
        got = SectorsView.sharedCause(tie);
        check("two kinds shared by CAUSE_LEAST sectors each: the earlier kind of BuildCard.WordKind is said (" + land + " before " + credit + ")",
                got != null && got.kind() == land, got == null ? "none" : got.kind());
        got = SectorsView.sharedCause(over);
        check("one sector more on one of the two kinds: that kind is said", got != null && got.kind() == land && got.sectors().size() == least + 1, got == null ? "none" : got.kind());
        for (BuildCard.WordKind k : NO_CAUSE) {
            List<BuildCard.SectorInvestors> none = new ArrayList<>();
            for (int i = 0; i < 2 * least + 1; i++) none.add(said(all.get(i), k, "w"));
            check("a kind that is no cause (" + k + ") said of " + none.size() + " sectors: none is said", SectorsView.sharedCause(none) == null, "");
        }
        List<BuildCard.SectorInvestors> mixed = new ArrayList<>();
        mixed.add(said(all.get(0), credit, "a"));
        mixed.add(said(all.get(1), money, "b"));
        check("one of each of two kinds: none is said while CAUSE_LEAST is " + least, least > 1 ? SectorsView.sharedCause(mixed) == null : SectorsView.sharedCause(mixed) != null, "");
        check("no words: none is said", SectorsView.sharedCause(List.<BuildCard.SectorInvestors>of()) == null, "");
    }

    /* =====================================================================
       5. NOTHING STANDING, FOLDED BY WHY
       ===================================================================== */

    /** The sector's own market building the investors' estimate favours most (the first of equals), or null with none: the fold's best building, worked here from the catalogue. */
    static BuildCard.Investors best(Game g, Sector s) {
        BuildCard.Investors best = null;
        for (BuildingsTemplate t : g.getBuildingManager().getTemplates()) {
            if (BuildCard.ownerOf(g, t) != s || BuildCard.citys(t)) continue;
            BuildCard.Investors inv = BuildCard.investors(g, t);
            if (best == null || inv.estimate() > best.estimate() || Double.isNaN(best.estimate()) && !Double.isNaN(inv.estimate())) best = inv;
        }
        return best;
    }

    static void folds(List<City> cities) {
        head("--- 5. the sectors with nothing standing, folded by the gate their best building meets ---");
        for (City c : cities) {
            Game g = c.game();
            List<SectorsView.Fold> folds = SectorsView.folds(g, c.rows());
            Map<String, Integer> in = new LinkedHashMap<>();
            for (SectorsView.Fold f : folds) for (Sector s : f.sectors()) in.merge(s.key(), 1, Integer::sum);
            Set<String> bare = new HashSet<>(), planted = new HashSet<>();
            for (SectorsView.Row r : c.rows()) (r.standing() == 0 && r.onSite() == 0 ? bare : planted).add(r.sector().key());
            check(c.name() + ": each of the " + bare.size() + " sectors with nothing standing is in exactly one fold", in.keySet().equals(bare) && in.values().stream().allMatch(n -> n == 1), in);
            boolean none = true;
            for (String k : planted) none &= !in.containsKey(k);
            check(c.name() + ": none of the " + planted.size() + " with a plant standing or on site is in any", none, "");
            boolean kinds = true, ordered = true, distinct = true, market = true;
            Set<String> reasons = new HashSet<>();
            List<String> marketKeys = new ArrayList<>();
            for (Sector s : SectorsView.marketOrder(g)) marketKeys.add(s.key());
            StringBuilder seen = new StringBuilder();
            for (int i = 0; i < folds.size(); i++) {
                SectorsView.Fold f = folds.get(i);
                distinct &= reasons.add(f.reason());
                if (i > 0) ordered &= folds.get(i - 1).sectors().size() >= f.sectors().size();
                int last = -1;
                for (Sector s : f.sectors()) {
                    BuildCard.Investors b = best(g, s);
                    BuildCard.GateKind kind = b == null || b.own() == null ? null : b.own().kind();
                    String reason = b == null ? SectorsView.NO_BUILDING : kind == null ? SectorsView.NOTHING_STOPS : SectorsView.GATE_HEADS[kind.ordinal()];
                    kinds &= kind == f.kind() && reason.equals(f.reason());
                    int at = marketKeys.indexOf(s.key());
                    market &= at > last;
                    last = at;
                }
                seen.append(i == 0 ? "" : "; ").append(f.reason()).append(' ').append(f.sectors().size()).append(" (").append(f.kind()).append("): ")
                        .append(f.sectors().stream().map(Sector::label).toList());
            }
            check(c.name() + ": each fold's kind is the gate of its sectors' best building, and its reason that gate's head", kinds, seen);
            check(c.name() + ": one fold for each reason, the largest first, its sectors in the market order", distinct && ordered && market, folds.size() + " folds");
        }
    }

    /* =====================================================================
       8. THE FOLDS' WEIGHING, HELD FOR THE MONTH (KeptCheck: a draw of the list weighs no building)
       ===================================================================== */

    /** The month's best buildings are held: a second reading in the month is the first's, and a month on drops them for the bare reading. */
    static void held(Game g, PrintStream real) {
        head("--- 8. the folds' best buildings are weighed once a month: held within it, weighed afresh the next, each the bare reading ---");
        List<Sector> bare = new ArrayList<>();
        for (SectorsView.Row r : SectorsView.rows(g)) if (r.standing() == 0 && r.onSite() == 0) bare.add(r.sector());
        Map<Sector, BuildCard.Investors> first = new LinkedHashMap<>();
        boolean same = true, bareFirst = true;
        for (Sector s : bare) first.put(s, SectorsView.bestOfMonth(g, s));
        for (Sector s : bare) {
            same &= SectorsView.bestOfMonth(g, s) == first.get(s);
            bareFirst &= SectorsView.reasonOf(first.get(s)).equals(SectorsView.reasonOf(SectorsView.bestBuilding(g, s)));
        }
        check("a second reading in the month hands back the very building the first weighed, for each of the " + bare.size() + " bare sectors", same && !bare.isEmpty(), "");
        check("...and each held building says the reason the bare reading says", bareFirst, "");
        System.setOut(QUIET);
        try {
            LongPlaytest.probePlay(g, g.getMonth() + 1);
        } finally {
            System.setOut(real);
        }
        boolean afresh = true, bareAfter = true;
        int weighed = 0;
        for (Sector s : bare) {
            BuildCard.Investors now = SectorsView.bestOfMonth(g, s);
            if (first.get(s) != null) { afresh &= now != first.get(s); weighed++; }
            bareAfter &= SectorsView.reasonOf(now).equals(SectorsView.reasonOf(SectorsView.bestBuilding(g, s)));
        }
        check("a month on, each of the " + weighed + " with a building is weighed afresh, not the last month's", afresh && weighed > 0, "");
        check("...and says the reason the bare reading says that month", bareAfter, "");
    }

    /* =====================================================================
       9. A REZONE OR A BUY WITHIN THE MONTH (REV-UX21)
       ===================================================================== */

    /**
     * The held building is weighed afresh when the ground its gates read moves within the month: a rezone that takes its ground
     * makes it meet the land gate, and a buy that gives the ground back lifts that gate, both in the month the held reading was
     * taken (the buy first where the building already meets the land); each time the held reading says what the bare reading
     * (bestBuilding()) says. Any sector's: the held weighing is the list's folds' and The chain's, whose breaks name standing
     * makers too, and in the city of millions every bare sector's meets staff, ore or a licence first (its labour spread over many
     * times the stacks; Retail's Commercial Bank is the one found).
     * WHY (REV-UX21): held by the month alone, the folds kept the old word after a buy until the month turned, while The chain
     * and the Build card said the new one.
     */
    static void moves(Game g, PrintStream real) {
        head("--- 9. a rezone or a buy within the month: the held building is weighed afresh, and says what the bare reading says ---");
        String land = SectorsView.GATE_HEADS[BuildCard.GateKind.LAND.ordinal()];
        LandManager ground = g.getLandManager();
        Sector x = null, other = null;
        BuildingsTemplate t = null;
        StringBuilder seen = new StringBuilder();
        for (Sector s : g.getSectors().all()) {
            BuildCard.Investors b = SectorsView.bestBuilding(g, s);
            BuildingsTemplate bt = b == null ? null : g.getBuildingManager().getTemplateByName(b.building());
            BuildCard.GateKind k = SectorsView.gateOf(b);
            seen.append(seen.length() == 0 ? "" : "; ").append(s.label()).append(": ").append(b == null ? "-" : b.building()).append(' ').append(k);
            if (x == null && bt != null && bt.getLandSqFt() > 0 && !Ports.isPort(bt) && ground.reserveKeyOf(bt) == null
                    && g.getZoning().zone(ground.groundKeyOf(bt)) == null && (k == null || k.ordinal() >= BuildCard.GateKind.LAND.ordinal())) {
                x = s;
                t = bt;
            }
        }
        // ...and a sector with nothing standing, its ground not the building's, to zone for: a zone holds its size less what its sector uses.
        if (x != null) {
            for (SectorsView.Row r : SectorsView.rows(g)) {
                if (r.standing() == 0 && r.onSite() == 0 && r.sector() != x && !r.sector().key().equals(ground.groundKeyOf(t))
                        && g.getZoning().zone(r.sector().key()) == null) {
                    other = r.sector();
                    break;
                }
            }
        }
        check("fixture: a sector whose best building needs ground and meets no gate before the land's ("
                + (t == null ? "none" : x.label() + "'s " + t.getName()) + "), and a bare sector to zone for (" + (other == null ? "none" : other.label()) + ")",
                x != null && other != null, "");
        if (x == null) out.println("  each sector's best building and its first gate: " + seen);
        if (x == null || other == null) return;

        int month = g.getMonth();
        double need = t.getLandSqFt();
        SectorsView.bestOfMonth(g, x);
        boolean buyFirst = g.freeGroundFor(t) < need;
        if (buyFirst) buy(g, x, t, need, month, land, real);
        String heldBefore = SectorsView.reasonOf(SectorsView.bestOfMonth(g, x));
        double freeBefore = g.freeGroundFor(t), km2 = LandManager.km2(Math.max(0, freeBefore - need / 2));
        g.setZone(other.key(), Zoning.Size.KM2, km2, 1);
        double freeZoned = g.freeGroundFor(t);
        check(String.format(Locale.ROOT, "fixture: zoning %.4f km² for %s leaves %s %,.0f sq ft of the %,.0f it needs (%,.0f before), in the same month",
                km2, other.label(), t.getName(), freeZoned, need, freeBefore), freeZoned < need && g.getMonth() == month, "");
        String bareZoned = SectorsView.reasonOf(SectorsView.bestBuilding(g, x)), heldZoned = SectorsView.reasonOf(SectorsView.bestOfMonth(g, x));
        check("...where the bare reading says it meets the " + land + " (" + bareZoned + "; held before the rezone: " + heldBefore + ")",
                bareZoned.equals(land) && !heldBefore.equals(land), "");
        check("after the rezone the held reading is weighed afresh and says the same (" + heldZoned + ")", heldZoned.equals(bareZoned), "");
        if (!buyFirst) buy(g, x, t, need, month, land, real);
    }

    /** Buys the largest plots on offer, in the month, until the building has the ground it needs, then holds the held reading to the bare one. */
    static void buy(Game g, Sector x, BuildingsTemplate t, double need, int month, String land, PrintStream real) {
        LandManager ground = g.getLandManager();
        String heldBefore = SectorsView.reasonOf(SectorsView.bestOfMonth(g, x));
        double freeBefore = g.freeGroundFor(t);
        int bought = 0;
        System.setOut(QUIET);
        try {
            for (int i = 0; i < 40 && g.freeGroundFor(t) < need; i++) {
                LandParcel biggest = null;
                for (LandParcel p : ground.getMarket().getListing()) if (biggest == null || p.getSizeSqFt() > biggest.getSizeSqFt()) biggest = p;
                if (biggest == null || !(ground.buyParcel(biggest.getId(), 1e12, g.getPopulationManager().getPopulation()) > 0)) break;
                bought++;
            }
        } finally {
            System.setOut(real);
        }
        double freeBought = g.freeGroundFor(t);
        check(String.format(Locale.ROOT, "fixture: buying %d plots gives %s %,.0f sq ft of the %,.0f it needs (%,.0f before), in the same month",
                bought, t.getName(), freeBought, need, freeBefore), bought > 0 && freeBought >= need && g.getMonth() == month, "");
        String bareBought = SectorsView.reasonOf(SectorsView.bestBuilding(g, x)), heldBought = SectorsView.reasonOf(SectorsView.bestOfMonth(g, x));
        check("...where the bare reading no longer says the " + land + " (" + bareBought + "; held before the buy: " + heldBefore + ")",
                !bareBought.equals(land) && heldBefore.equals(land), "");
        check("after the buy the held reading is weighed afresh and says the same (" + heldBought + ")", heldBought.equals(bareBought), "");
    }

    /* =====================================================================
       6. THE SHARES
       ===================================================================== */

    static void shares(List<City> cities) {
        head("--- 6. the shares of the positive kept sum to one ---");
        for (City c : cities) {
            double positive = 0, sum = 0;
            boolean each = true;
            for (SectorsView.Row r : c.rows()) if (r.kept() > 0) positive += r.kept();
            for (SectorsView.Row r : c.rows()) {
                if (positive > 0) each &= same(r.share(), r.kept() / positive);
                else each &= Double.isNaN(r.share());
                if (r.kept() > 0 && positive > 0) sum += r.share();
            }
            if (positive > 0) {
                check(c.name() + ": the shares of the positive kept sum to 1 (within " + NEAR + ")", Math.abs(sum - 1) <= NEAR && each, "sum " + sum);
            } else {
                check(c.name() + ": nothing kept is positive, so every share is NaN", each, "");
            }
            // the fixture must cause the positive side: rows() reads a game, so a city where nothing was kept cannot be made here
            check(c.name() + ": the fixture kept something positive, so its shares are numbers", positive > 0, "positive kept " + positive);
        }
    }

    /* =====================================================================
       7. THE STRIP'S FOUR FIGURES
       ===================================================================== */

    static void figures(List<City> cities) {
        head("--- 7. SectorsView.figures is the old listFigures: its sums are the rows', its words in their own characters ---");
        for (City c : cities) {
            Game g = c.game();
            SectorBooks books = g.getSectorBooks();
            List<Sector> order = SectorsView.marketOrder(g);
            Denomination denomination = g.getDenomination();
            SectorsView.Figures f = SectorsView.figures(books, order, denomination);
            double changeFloor = denomination.money(HALF_FOUNDING_DOLLAR);
            double kept = 0, before = 0, workers = 0;
            long posts = 0;
            List<SectorsView.Row> losing = new ArrayList<>();
            boolean standingWithPosts = false;
            for (SectorsView.Row r : c.rows()) {
                kept += r.kept();
                before += r.keptBefore();
                workers += r.workers();
                posts += SectorFlow.plant(r.sector()).posts();
                if (r.kept() <= -changeFloor) losing.add(r);
                standingWithPosts |= r.standing() > 0 && SectorFlow.plant(r.sector()).posts() > 0;
            }
            losing.sort((a, b) -> Double.compare(a.kept(), b.kept()));
            List<Sector> losers = new ArrayList<>();
            for (SectorsView.Row r : losing) losers.add(r.sector());
            check(c.name() + ": kept is the sum of the rows' kept, and last month's the sum of theirs", Math.abs(f.kept() - kept) <= NEAR * Math.max(1, Math.abs(kept))
                    && Math.abs(f.before() - before) <= NEAR * Math.max(1, Math.abs(before)) && f.compared() == c.rows().get(0).compared(),
                    "kept " + f.kept() + ", before " + f.before());
            check(c.name() + ": the workers and the posts are the sums of the rows'", Math.abs(f.workers() - workers) <= NEAR * Math.max(1, workers) && f.posts() == posts,
                    f.workers() + " of " + f.posts() + " posts");
            check(c.name() + ": the sectors losing are the rows that lost, the worst first", f.losing().equals(losers), losers.stream().map(Sector::label).toList());
            check(c.name() + ": the range runs where a plant with posts stands, and is said empty where none does",
                    standingWithPosts == !f.throttles().equals("no plant standing") && standingWithPosts == !f.range().equals("—"), f.range() + " / " + f.throttles());
            // The words carry their own characters: S4a wrote the dashes, the minus and the dot as UTF-8 read back through Latin-1
            // ("82â\u0080\u009390%" on the list's RUNNING AT, " Â· " between throttles), and every check above compared them with themselves.
            check(c.name() + ": the range reads lo–hi% (an en dash), one share, or — where none stands; the throttles a · between them and the move a minus;"
                            + " no character read through another code page",
                    f.range().matches("\\d+–\\d+%|\\d+%|—") && f.throttles().matches("no plant standing|[^·]+( · [^·]+)*")
                            && f.moved().matches("after tax|no change on last month|[+−].+ on last month") && readsWhole(f.range() + f.throttles() + f.moved()),
                    f.range() + " / " + f.throttles() + " / " + f.moved());
            double move = f.kept() - f.before();
            String tone = !f.compared() || Math.abs(move) < changeFloor ? SectorsView.TONE_MUTED : move > 0 ? SectorsView.TONE_GOOD : SectorsView.TONE_BAD;
            check(c.name() + ": the move's tone is its sign's (muted, good or bad)", f.moveTone().equals(tone), f.moved() + " " + f.moveTone());
        }
    }

    /** A loss or gain that cleared the founding cutoff still shows its sign after a reform. */
    static void reformedMoves(Sector sector) {
        head("--- 10. the sector row and strip keep the sign of a material change after reform ---");
        Denomination denomination = new Denomination();
        denomination.lop(1000);
        double changeFloor = denomination.money(HALF_FOUNDING_DOLLAR);
        Gson gson = new Gson();
        JsonObject entry = new JsonObject();
        entry.addProperty("sector", sector.key());
        entry.addProperty("month", 1);
        SectorBooks.SectorMonth before = gson.fromJson(entry, SectorBooks.SectorMonth.class);
        entry.addProperty("month", 2);
        SectorBooks books = new SectorBooks();

        for (double move : new double[] { -2 * changeFloor, -changeFloor / 2, 2 * changeFloor }) {
            entry.addProperty("netIncome", move);
            books.restoreFrom(List.of(gson.fromJson(entry, SectorBooks.SectorMonth.class)), List.of(before));
            SectorsView.Figures strip = SectorsView.figures(books, List.of(sector), denomination);
            SectorsView.Row row = new SectorsView.Row(sector, null, null, Double.NaN, Double.NaN, -1, Double.NaN,
                    0, 0, 0, move, 0, true, changeFloor, Double.NaN, null);
            boolean muted = Math.abs(move) < changeFloor;
            String sign = move < 0 ? "\u2212" : "+";
            String tone = muted ? SectorsView.TONE_MUTED : move < 0 ? SectorsView.TONE_BAD : SectorsView.TONE_GOOD;
            check("after reform the row and strip agree on the movement and the strip counts material losses",
                    strip.compared() && row.moveTone().equals(tone) && strip.moveTone().equals(tone)
                            && (muted ? row.moved().equals("no change") && strip.moved().equals("no change on last month")
                                    : row.moved().startsWith(sign) && strip.moved().startsWith(sign))
                            && strip.losing().equals(!muted && move < 0 ? List.of(sector) : List.of()),
                    move + " through " + row.moved() + " / " + strip.moved());
        }
    }
}
