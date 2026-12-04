package ham.citybuildersim;

import ham.citybuildersim.sectors.ExtractionSector;
import ham.citybuildersim.sectors.ProcessingSector;

import java.io.OutputStream;
import java.io.PrintStream;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;

/**
 * The Sectors chain's model, checked (UX21): ChainView puts each sector in one stage by the one rule, each link's money is
 * the sums of its SectorFlow's rows, the chain's totals are the links' sums, the breaks are exactly the goods bought abroad
 * that a sector here makes, and the abroad share is a share.
 *
 * WHY. The chain says where the money leaves the town, and the stage a sector is drawn in and the goods called breaks are
 * decisions about the model's figures, so they are held here from the model's own getters and not from ChainView's code:
 * the sums are worked again from SectorFlow.of(), and the makers from the catalogue's templates, on the playtest's young
 * town and on the city of millions (SankeyCheck's second city).
 */
public class ChainViewCheck {

    static int fails = 0;
    static final PrintStream out = System.out;
    static final PrintStream QUIET = new PrintStream(OutputStream.nullOutputStream());

    /** The playtest's young town, as LongPlaytest.probeTodayCity founds it, is played this many months more before it is read. */
    static final int MONTHS = 3;

    /** Two figures that are one sum worked in two ways differ by a billionth at most, in relative terms. */
    static final double NEAR = 1e-9;

    static void check(String label, boolean ok, Object seen) {
        if (!ok) fails++;
        String s = seen == null ? "" : seen.toString();
        out.printf("%-100s %s%s%n", label, ok ? "OK" : "FAIL", s.isEmpty() ? "" : "  (" + (s.length() > 600 ? s.substring(0, 600) + "..." : s) + ")");
    }

    /** One city and its chain, as ChainView reads it. */
    record City(String name, Game game, ChainView.Chain chain) { }

    /** Whether two figures are one sum worked in two ways: equal, or within NEAR of the larger. */
    static boolean near(double a, double b) {
        return a == b || Math.abs(a - b) <= NEAR * Math.max(Math.abs(a), Math.abs(b));
    }

    public static void main(String[] args) throws Exception {
        Locale.setDefault(Locale.CANADA);
        try {
            GameFiles files = GameFiles.scratch("chainView");
            PrintStream real = System.out;
            Game g;
            System.setOut(QUIET);
            try {
                g = LongPlaytest.probeTodayCity(files, null);
                LongPlaytest.probePlay(g, g.getMonth() + MONTHS);
            } finally {
                System.setOut(real);
            }
            sections(new City("the young town", g, ChainView.of(g)));
            // The city of millions (SankeyCheck's, MoneyPagesCheck's): the same town with every stack TIMES as many, and a month on.
            System.setOut(QUIET);
            try {
                BuildingManager bm = g.getBuildingManager();
                for (BuildingsStacks stack : List.copyOf(bm.getStacksView())) bm.addStack(stack.getBuilding(), stack.getQuantity() * (MoneyPagesCheck.TIMES - 1), true);
                LongPlaytest.probePlay(g, g.getMonth() + 1);
            } finally {
                System.setOut(real);
            }
            sections(new City("the city of millions", g, ChainView.of(g)));
        } catch (Throwable t) {
            t.printStackTrace(out);
            fails++;
        }
        out.println(fails == 0 ? "ChainViewCheck: all OK" : "ChainViewCheck: " + fails + " FAILED");
        System.exit(fails == 0 ? 0 : 1);
    }

    /** Every section on the city as it stands now: the chain is a snapshot of the game, so a city is read before it is played on. */
    static void sections(City city) {
        List<City> cities = List.of(city);
        stages(cities);
        flows(cities);
        totals(cities);
        breaks(cities);
        shares(cities);
    }

    /** The headings already printed: a section runs once for each city and says its heading once. */
    static final Set<String> HEADED = new HashSet<>();

    static void head(String heading) {
        if (HEADED.add(heading)) out.println(heading);
    }

    static List<String> keys(List<ChainView.Link> links) {
        List<String> k = new ArrayList<>();
        for (ChainView.Link l : links) k.add(l.sector().key());
        return k;
    }

    /* =====================================================================
       1. EVERY SECTOR IN ONE STAGE, BY THE RULE
       ===================================================================== */

    static void stages(List<City> cities) {
        head("--- 1. every sector is in exactly one stage, and the stage is the rule's ---");
        for (City c : cities) {
            Game g = c.game();
            List<ChainView.Link> links = c.chain().links();
            check(c.name() + ": a link for each of the " + Sectors.KEYS.length + " keys of Sectors.KEYS, each once, in the market order",
                    links.size() == Sectors.KEYS.length && new HashSet<>(keys(links)).equals(new HashSet<>(Arrays.asList(Sectors.KEYS)))
                            && keys(links).equals(marketKeys(g)), keys(links).size() + " links");

            Map<String, Integer> in = new LinkedHashMap<>();
            int sum = 0;
            for (ChainView.Stage st : ChainView.Stage.values()) {
                for (ChainView.Link l : ChainView.inStage(c.chain(), st)) in.merge(l.sector().key(), 1, Integer::sum);
                sum += ChainView.inStage(c.chain(), st).size();
            }
            check(c.name() + ": the " + ChainView.Stage.values().length + " stages' links are the " + links.size() + " links, each sector in exactly one",
                    sum == links.size() && in.size() == Sectors.KEYS.length && in.values().stream().allMatch(n -> n == 1), in.size() + " sectors in " + sum + " places");

            // what each sector is, as the model says it: its class and its Build category, and the stage the rule gives it
            StringBuilder seen = new StringBuilder();
            int off = 0;
            StringBuilder said = new StringBuilder();
            for (ChainView.Link l : links) {
                Sector s = l.sector();
                String category = BuildCard.categoryOf(g, s);
                if (ChainView.stage(g, s) != l.stage()) { off++; said.append(s.label()).append(' '); }
                seen.append(seen.length() == 0 ? "" : "; ").append(s.key()).append(' ').append(l.stage()).append(" [").append(category).append(']');
            }
            check(c.name() + ": each link stands in the stage stage() gives its sector",
                    off == 0, off == 0 ? seen : off + " off: " + said + " / " + seen);

            boolean extraction = true, processing = true, farms = true, shops = true, makers = true;
            for (ChainView.Link l : links) {
                Sector s = l.sector();
                String category = BuildCard.categoryOf(g, s);
                boolean service = category != null && ChainView.SERVICE_CATEGORIES.contains(category);
                if (s instanceof ExtractionSector || s instanceof ham.citybuildersim.sectors.Oil) extraction &= l.stage() == ChainView.Stage.GROUND;
                else if (BuildAdvice.FARMS.equals(category)) farms &= l.stage() == ChainView.Stage.GROUND;
                else if (s instanceof ProcessingSector || s instanceof ham.citybuildersim.sectors.Refining) processing &= l.stage() == ChainView.Stage.WORKS;
                else if (service) shops &= l.stage() == ChainView.Stage.SHOPS;
                else makers &= l.stage() == ChainView.Stage.MAKERS;
            }
            check(c.name() + ": every ExtractionSector and the oil wells are GROUND, as is a Farms sector; every ProcessingSector and the refinery WORKS; every service category SHOPS; the rest MAKERS",
                    extraction && farms && processing && shops && makers, "service categories " + new java.util.TreeSet<>(ChainView.SERVICE_CATEGORIES));
            StringBuilder cats = new StringBuilder();
            for (String name : new java.util.TreeSet<>(ChainView.SERVICE_CATEGORIES)) {
                boolean exists = false;
                for (BuildAdvice.Category k : BuildAdvice.categories()) exists |= k.name().equals(name);
                cats.append(name).append(exists ? "" : " (NOT A CATEGORY)").append(' ');
            }
            boolean allReal = !cats.toString().contains("NOT A CATEGORY");
            check(c.name() + ": every name in SERVICE_CATEGORIES is a Build category", allReal, cats);
            StringBuilder empty = new StringBuilder();
            for (ChainView.Stage st : ChainView.Stage.values()) if (ChainView.inStage(c.chain(), st).isEmpty()) empty.append(st).append(' ');
            check(c.name() + ": the fixture has a sector in each of the four stages", empty.length() == 0, empty.length() == 0 ? "" : "empty: " + empty);

            boolean bareOk = true, standingOk = true;
            StringBuilder bareSeen = new StringBuilder();
            for (ChainView.Stage st : ChainView.Stage.values()) {
                List<Sector> bare = ChainView.bare(c.chain(), st);
                List<Sector> expected = new ArrayList<>();
                for (ChainView.Link l : ChainView.inStage(c.chain(), st)) if (SectorFlow.plant(l.sector()).standing() <= 0) expected.add(l.sector());
                bareOk &= bare.equals(expected);
                for (ChainView.Link l : ChainView.inStage(c.chain(), st)) standingOk &= l.standing() == SectorFlow.plant(l.sector()).standing() > 0;
                bareSeen.append(st).append(' ').append(bare.size()).append(" of ").append(ChainView.inStage(c.chain(), st).size()).append("; ");
            }
            check(c.name() + ": a link stands where its plant has buildings finished, and bare() is the stage's sectors with none, in order", bareOk && standingOk, bareSeen);
            for (ChainView.Stage st : ChainView.Stage.values()) {
                StringBuilder names = new StringBuilder();
                for (ChainView.Link l : ChainView.inStage(c.chain(), st)) names.append(names.length() == 0 ? "" : ", ").append(l.sector().label()).append(l.standing() ? "" : " (bare)");
                out.println("   " + c.name() + ": " + st + " (" + st.label() + "): " + names);
            }
        }
    }

    static List<String> marketKeys(Game g) {
        List<String> k = new ArrayList<>();
        for (Sector s : SectorsView.marketOrder(g)) k.add(s.key());
        return k;
    }

    /* =====================================================================
       2. EACH LINK'S SIDES ARE ITS FLOW'S ROWS' SUMS
       ===================================================================== */

    static void flows(List<City> cities) {
        head("--- 2. each link's bought and sold are the sums of its flow's rows, summed here from SectorFlow.of() ---");
        for (City c : cities) {
            Game g = c.game();
            int off = 0, offTotals = 0;
            StringBuilder said = new StringBuilder(), totals = new StringBuilder();
            for (ChainView.Link l : c.chain().links()) {
                SectorFlow.Flow f = SectorFlow.of(g, l.sector());
                double inHome = 0, inAbroad = 0, outHome = 0, outAbroad = 0;
                for (SectorFlow.In i : f.inputs()) { inHome += i.moneyHome(); inAbroad += i.moneyAbroad(); }
                for (SectorFlow.Out o : f.outputs()) { outHome += o.moneyHome(); outAbroad += o.moneyAbroad(); }
                if (!(near(l.bought().city(), inHome) && near(l.bought().abroad(), inAbroad)
                        && near(l.sold().city(), outHome) && near(l.sold().abroad(), outAbroad))) {
                    off++;
                    said.append(l.sector().label()).append(' ');
                }
                if (!(near(l.bought().total(), f.inputsMoney()) && near(l.sold().total(), f.revenueMoney()))) {
                    offTotals++;
                    totals.append(l.sector().label()).append(" bought ").append(l.bought().total()).append(" vs ").append(f.inputsMoney())
                            .append(", sold ").append(l.sold().total()).append(" vs ").append(f.revenueMoney()).append("; ");
                }
            }
            check(c.name() + ": each link's bought and sold, city and abroad, are its In rows' and Out rows' moneyHome and moneyAbroad summed (within " + NEAR + ")",
                    off == 0, off == 0 ? "" : off + " off: " + said);
            check(c.name() + ": each link's bought.total() is Flow.inputsMoney() and its sold.total() Flow.revenueMoney()", offTotals == 0, offTotals == 0 ? "" : totals);
        }
    }

    /* =====================================================================
       3. THE CHAIN'S TOTALS
       ===================================================================== */

    static void totals(List<City> cities) {
        head("--- 3. the chain's bought and sold are the links' sums ---");
        for (City c : cities) {
            double bc = 0, ba = 0, sc = 0, sa = 0;
            for (ChainView.Link l : c.chain().links()) {
                bc += l.bought().city();
                ba += l.bought().abroad();
                sc += l.sold().city();
                sa += l.sold().abroad();
            }
            ChainView.Side b = c.chain().bought(), s = c.chain().sold();
            check(c.name() + ": Chain.bought is the links' bought, city and abroad", near(b.city(), bc) && near(b.abroad(), ba),
                    "bought " + Math.round(b.city() * 1000) + " in the city, " + Math.round(b.abroad() * 1000) + " abroad");
            check(c.name() + ": Chain.sold is the links' sold, city and abroad", near(s.city(), sc) && near(s.abroad(), sa),
                    "sold " + Math.round(s.city() * 1000) + " in the city, " + Math.round(s.abroad() * 1000) + " abroad");
            out.println("   " + c.name() + ": bought abroad " + pct(b.abroadShare()) + " of $" + Math.round(b.total() * 1000)
                    + "; sold abroad " + pct(s.abroadShare()) + " of $" + Math.round(s.total() * 1000));
        }
    }

    static String pct(double share) { return Double.isNaN(share) ? "n/a" : String.format("%.1f%%", 100 * share); }

    /* =====================================================================
       4. THE BREAKS, BOTH WAYS
       ===================================================================== */

    /** Each good a sector's own market buildings put out, and the first sector of Sectors.KEYS that makes it, worked here from the catalogue's templates a good at a time. */
    static Map<Good, Sector> makers(Game g) {
        Map<Good, Sector> made = new LinkedHashMap<>();
        for (String key : Sectors.KEYS) {
            Sector s = g.getSectors().byKey(key);
            for (BuildingsTemplate t : g.getBuildingManager().getTemplates()) {
                if (!t.isOwnedBySector() || !t.getSector().equals(key) || BuildCard.citys(t)) continue;
                for (Good good : Good.values()) if (t.makes(good) > 0) made.putIfAbsent(good, s);
            }
        }
        return made;
    }

    static void breaks(List<City> cities) {
        head("--- 4. the breaks: every good bought abroad that a sector here makes, and no other, each once ---");
        for (City c : cities) {
            Game g = c.game();
            Map<Good, double[]> paid = new LinkedHashMap<>();   // abroad, total: every sector's In rows of a good, summed here
            for (Sector s : g.getSectors().all()) {
                for (SectorFlow.In i : SectorFlow.of(g, s).inputs()) {
                    if (i.service()) continue;
                    double[] p = paid.computeIfAbsent(i.good(), k -> new double[2]);
                    p[0] += i.moneyAbroad();
                    p[1] += i.money();
                }
            }
            Map<Good, Sector> makers = makers(g);
            Set<Good> expected = new HashSet<>();
            StringBuilder unmade = new StringBuilder();
            int abroadGoods = 0;
            for (var e : paid.entrySet()) {
                if (!(e.getValue()[0] > 0)) continue;
                abroadGoods++;
                if (makers.containsKey(e.getKey())) expected.add(e.getKey());
                else unmade.append(e.getKey().label()).append(' ');
            }
            List<ChainView.Break> breaks = c.chain().breaks();
            check(c.name() + ": the fixture buys goods abroad, and a sector here makes some of them (" + abroadGoods + " bought abroad, " + expected.size() + " made here)",
                    abroadGoods > 0 && !expected.isEmpty(), "bought abroad that no sector here makes: " + unmade);

            Set<Good> got = new HashSet<>();
            boolean once = true, figures = true, maker = true, gates = true, word = true, abroadPlus = true;
            StringBuilder said = new StringBuilder(), seen = new StringBuilder();
            for (ChainView.Break b : breaks) {
                once &= got.add(b.good());
                double[] p = paid.get(b.good());
                abroadPlus &= p != null && p[0] > 0;
                figures &= p != null && near(b.abroad(), p[0]) && near(b.total(), p[1]) && b.name().equals(b.good().label());
                Sector m = makers.get(b.good());
                maker &= m != null && b.maker() == m;
                BuildCard.Investors best = SectorsViewCheck.best(g, b.maker());
                BuildCard.GateKind kind = best == null || best.own() == null ? null : best.own().kind();
                String gateWord = best == null ? SectorsView.NO_BUILDING : kind == null ? SectorsView.NOTHING_STOPS : SectorsView.GATE_HEADS[kind.ordinal()];
                gates &= b.gate() == kind && b.gateWord().equals(gateWord);
                word &= b.word().equals(BuildCard.sectorInvestors(g, b.maker()).word());
                if (!(p != null && near(b.abroad(), p[0]) && m == b.maker() && b.gate() == kind)) said.append(b.name()).append(' ');
                seen.append(seen.length() == 0 ? "" : "; ").append(b.name()).append(' ').append(Math.round(b.abroad() * 1000)).append(" of ").append(Math.round(b.total() * 1000))
                        .append(" abroad, ").append(b.maker().label()).append(", ").append(b.gateWord()).append(", \"").append(b.word()).append('"');
            }
            check(c.name() + ": every break's good is bought abroad (its abroad above nothing, summed here), its abroad and total those sums", abroadPlus && figures, said);
            check(c.name() + ": every break's maker is the first sector in Sectors.KEYS order whose own template puts the good out", maker, said);
            check(c.name() + ": every break's gate is the first the maker's best building meets, its gateWord that gate's head, its word the maker's investors' word", gates && word, said);
            check(c.name() + ": every good bought abroad that some sector makes is a break, none twice (" + expected.size() + " expected, " + breaks.size() + " breaks)",
                    once && got.equals(expected) && breaks.size() == expected.size(), "missing " + diff(expected, got) + ", extra " + diff(got, expected));
            boolean down = true;
            for (int i = 1; i < breaks.size(); i++) down &= breaks.get(i - 1).abroad() >= breaks.get(i).abroad();
            check(c.name() + ": the breaks come the largest abroad first", down, "");
            out.println("   " + c.name() + ": " + breaks.size() + " breaks: " + seen);
        }
    }

    static String diff(Set<Good> a, Set<Good> b) {
        StringBuilder s = new StringBuilder();
        for (Good good : a) if (!b.contains(good)) s.append(good.label()).append(' ');
        return s.toString();
    }

    /* =====================================================================
       5. THE ABROAD SHARE
       ===================================================================== */

    static void shares(List<City> cities) {
        head("--- 5. the abroad share is in [0,1] where there is money, and NaN where there is none ---");
        for (City c : cities) {
            List<ChainView.Side> sides = new ArrayList<>();
            for (ChainView.Link l : c.chain().links()) { sides.add(l.bought()); sides.add(l.sold()); }
            sides.add(c.chain().bought());
            sides.add(c.chain().sold());
            int money = 0, none = 0;
            boolean ok = true;
            StringBuilder bad = new StringBuilder();
            for (ChainView.Side s : sides) {
                double share = s.abroadShare();
                if (s.total() > 0) {
                    money++;
                    boolean in = share >= 0 && share <= 1;
                    ok &= in;
                    if (!in) bad.append(s).append(' ');
                } else if (s.total() == 0) {
                    none++;
                    boolean nan = Double.isNaN(share);
                    ok &= nan;
                    if (!nan) bad.append(s).append(' ');
                } else {
                    ok = false;
                    bad.append(s).append(" (a negative total) ");
                }
            }
            check(c.name() + ": each of the " + sides.size() + " sides' abroadShare is in [0,1] with a total above nothing (" + money + ") and NaN with none (" + none + ")", ok, bad);
        }
        if (!HEADED.add("hand-made sides, the share")) return;   // the share is arithmetic, not the city's: once
        check("a side of 3 in the city and 1 abroad is a quarter abroad", near(new ChainView.Side(3, 1).abroadShare(), .25), "");
        check("a side of nothing in the city and 5 abroad is all abroad", new ChainView.Side(0, 5).abroadShare() == 1, "");
        check("a side of 5 in the city and nothing abroad is none abroad", new ChainView.Side(5, 0).abroadShare() == 0, "");
        check("a side of nothing and nothing has a total of 0 and its share is NaN", new ChainView.Side(0, 0).total() == 0 && Double.isNaN(new ChainView.Side(0, 0).abroadShare()), "");
    }
}
