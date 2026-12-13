package ham.citybuildersim;

import ham.citybuildersim.IndustryPicture.Picture;
import ham.citybuildersim.IndustryView.Origin;
import ham.citybuildersim.IndustryView.Part;
import ham.citybuildersim.RefineryView.Box;
import ham.citybuildersim.RefineryView.Face;
import ham.citybuildersim.RefineryView.Place;
import ham.citybuildersim.RefineryView.Ribbon;
import ham.citybuildersim.RefineryView.Words;
import ham.citybuildersim.SectorView.Added;
import ham.citybuildersim.SectorView.Band;
import ham.citybuildersim.SectorView.Feed;
import ham.citybuildersim.SectorView.Form;
import ham.citybuildersim.SectorView.Product;
import ham.citybuildersim.SectorView.View;
import ham.citybuildersim.SectorView.Works;
import ham.citybuildersim.sectors.BusinessServices;
import ham.citybuildersim.sectors.Construction;
import ham.citybuildersim.sectors.Haulage;
import ham.citybuildersim.sectors.PortDivision;
import ham.citybuildersim.sectors.Refining;
import ham.citybuildersim.ui.ChainPaneCheck;
import ham.citybuildersim.ui.FollowBench;
import ham.citybuildersim.ui.KeptBench;
import ham.citybuildersim.ui.SankeyPane;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.Pane;
import javafx.scene.layout.VBox;

import java.io.OutputStream;
import java.io.PrintStream;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.Comparator;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

import static ham.citybuildersim.KeptCheck.fx;

/**
 * The picture every sector without one now gets (UX25: SectorView's figures and SectorPicture's layout of them), checked: its
 * figures held to the model's own reads in two played cities, every sector of Sectors.KEYS in each.
 *
 * WHY. Fourteen sectors drew a Sankey of money with no works in it, and now draw the steelworks' level of detail: each kind of
 * works with its run and the gate one more would fail, what it bought and from whom, what it made and who took it, what it holds,
 * and bands that close every works and every good so that the picture foots. A feed drawn from a seller that sold nothing, a good
 * that gains a tonne between a feed and a taker, a money ribbon that is not the books', a row with no counterpart drawn as if it
 * had one, or a gate in words the build card never says would each be a confident wrong picture. The screen is checked by eye on
 * the PC; this holds what it is drawn from, how it is laid out, what a load leaves of it, and the pane it is painted in.
 *
 * What this has to prove:
 *   1. EVERY SECTOR HAS A PICTURE: each of Sectors.KEYS is taken by exactly one of the refinery's, the ten industries' and
 *      SectorView's; SectorView.all() gives one view per covered sector, in goods exactly for GOODS_MAKERS, and on the young
 *      town (where every sector runs) every one is drawn.
 *   2. EVERY GOOD BALANCES: each drawn view's foot() is empty, and the lists added up again here: in goods, each built works'
 *      tonnes in and its recipe's gain equal its tonnes out and its loss, each good's units in (feed parts, what works make,
 *      bands in) equal its units out (taker parts, what works use, bands out); in money, each works' share of the inputs and
 *      its added value equal its share of the revenue.
 *   3. EVERY FIGURE IS THE MODEL'S: each feed's parts are the input row's (the city, the world, the sector's own works, the
 *      store), its money the books'; each product's takers the output row's; each part named for a party the trade record's fills
 *      for that seller, buyer and good; each kind's one-more the build card's own appraisal, its run the product of the plant's
 *      six ratios. HOME and WORLD money are held separately; a draw weighs only the built kinds it shows, and a buyer row
 *      deliberately below its sellers' record still gives a goods picture that foots.
 *   4. FROM WHERE: an import is a WORLD part, a draw on the store a STORE part, a row with no good has no party but Freight's own
 *      bills; and each row the study named is drawn as it says: no seller recorded, buyer not recorded, the households, and
 *      Haulage, Rail freight and Port handling paired between the shipper's row and Freight's. A separate freight fixture
 *      hands Mining prior-month ore shipments and carrier capacity, so those pairs include a sector with another picture.
 *   5. THE PICTURE IS TO SCALE: every drawn view laid out at the Operations card's 1,200 (IndustryViewCheck.FRAME_WIDTH) by
 *      IndustryPicture.HEIGHT, at SankeyPane.WIDE, and at 2,400 by twice the height (the pane's camera at 200%): each ribbon leaves
 *      its flow's place at the right edge and reaches the next at the left, is the flow's drawn() times the one scale (Sankey.MIN_PX
 *      at the least, its figure and its places' words untouched), each place's ribbons stack on each side to that side's height,
 *      and nothing, words in their slots included, is off the width or the picture's own height.
 *   6. THE MONEY FORM FOOTS TO THE BOOKS: the feeds' money is SectorFlow's inputs, the takers' its revenue, the added value's rows
 *      are the income statement's and sum to revenue less inputs, and booksGap() is the books' sales less the record's.
 *      Intermediate played months must include a shortfall; a returned home or foreign payment causes a negative money part with
 *      the input total held fixed. Those views balance by works and by books and are laid out at all three sizes.
 *   7. AFTER A LOAD (a twin of each city loaded from a save in its scratch folder, hasMonthRun() false): the money form is still
 *      drawn from the books and equal to the city's except the split by seller, the home parts carrying no party, the one line
 *      notice() in its foot; the goods form is not drawn and says a month must run.
 *   8. THE PANE (needs the JavaFX toolkit, so this class is in AllChecks.DISPLAY; it plays months on the cities): a
 *      goods maker's and a money sector's The month on KeptBench: the same SectorPane across the clock's redraw and nothing painted
 *      on a month its view did not move (KeptCheck.picturesKept), its card first under the page with the painted picture in it,
 *      the scroll held, the camera (a wheel's zoom and a pan) held across a month with the pane and its view's size, and Fit back to 1.
 *   9. THE WHOLE CHAIN'S PICTURE (UX26; ChainPictureCheck's own harness until SCT1, which put it here to share the big city): on
 *      its own young town, the big city after section 8 and a steel town built to make cars, every fill is exactly one edge with its
 *      units and price, every named output and input its SectorFlow row's money, every sector closes with one link a positive edge,
 *      the abroad bars and the purchases foot to the sale record, every sector stands once on its stage with its works its own
 *      View's, Through and Only abroad light exactly their edges, a sector with nothing draws no edge (ChainPicture's banner), the
 *      ribbons are dollar-wide down to MIN_PX at every zoom, a reload keeps the structures and no record; then ui.ChainPaneCheck.
 *  10. NO BUILDING OF ITS OWN (FRP1): a working sector with no buildings of its own draws that explanation and its model figures.
 *
 * THE CITIES, both run in every section (the second skipped with --young, which is the quick run):
 *   THE YOUNG TOWN, GIVEN EVERY SECTOR: LongPlaytest.probeTodayCity() and three months, which lacks most sectors; then, by fiat
 *   and as the SectorView probe gave them, PER_KIND each of the first KINDS kinds of every sector in FIAT, PLANTS Coal Power Plants
 *   and Water Treatment Plants, OIL_SITES oil sites on the ground, a hand to staff them (MaterialsCheck.handWorkers()) and wires
 *   sized to the load (SubstationCheck.peakWires()), and AFTER months played: this is what causes every sector to run, so each
 *   has a month's rows to draw.
 *   THE BIG CITY: LongPlaytest.probeCity() played to month BIG_MONTHS and one more, the playtest's own city at its oldest.
 *
 * KNOWN MODEL REALITY, restated in section 3 and not hidden: where the trade record holds more home units for a buyer than
 * the input row's fromCity (Construction's building materials: 216 to 219 units in the record against 82 to 88), the parts follow
 * the record. The buyer's row is cleared at the month's strike and draws made before it are put back for sellers only (Markets,
 * "SELLER SIDE ONLY, and on purpose"); the record stands, and the view draws it. The feeds it happens to are counted and named.
 *
 * Every fixture causes its condition.
 */
public class SectorPictureCheck {

    static int fails = 0;
    static PrintStream out = System.out;
    static PrintStream quiet = new PrintStream(OutputStream.nullOutputStream());

    /** The names the cities go by in every line of the log. */
    static final String YOUNG = "the young town", BIG = "the big city";

    /** The sectors the young town is given buildings of by fiat: the ones its founding does not have and the six months do not build. */
    static final String[] FIAT = { Sectors.MANUFACTURING, Sectors.AUTOMOTIVE, Sectors.FOOD_PROCESSING, Sectors.MATERIALS, Sectors.OIL,
            Sectors.LUXURY_RETAIL, Sectors.BUSINESS_SERVICES, Sectors.FREIGHT };

    /** The kinds of each FIAT sector the young town is given, the first of the sector's templates. */
    static final int KINDS = 3;

    /** The buildings of each kind it is given. */
    static final int PER_KIND = 2;

    /** The Coal Power Plants, and the Water Treatment Plants, it is given, for the power and the water the works draw. */
    static final int PLANTS = 2;

    /** The oil sites restored to its ground, for the wells it is given. */
    static final int OIL_SITES = 8;

    /** The months the young town plays after its founding's six before it is given its buildings, and after. */
    static final int BEFORE = 3, AFTER = 3;

    /** The month the big city is played to before the month it is read on. */
    static final int BIG_MONTHS = 2400;

    /** A City is a played game and the name its lines go by. */
    record City(String name, Game game) { }

    static final List<GameFiles> FILES = new ArrayList<>();
    static final Map<String, List<View>> VIEWS = new HashMap<>();

    /** Each section's passes and failures in each city, for the table at the end: "section city" to { ok, fail }. */
    static final Map<String, int[]> COUNTS = new LinkedHashMap<>();
    static int section = 0;
    static String cityNow = "";

    /** The freight fixture, built in section 4; section 9, the last, retires Freight's own buildings in it (SCW1, FRP1). */
    static City freightCity;

    /** Whether the run is --young: only the young town is played, so a row only the big city could show is named and not failed. */
    static boolean youngOnly = false;

    static void assertTrue(String label, boolean ok) {
        count(ok);
        out.printf("%-100s %s%n", label, ok ? "OK" : "FAIL");
    }

    static void report(String label, boolean ok, String detail) {
        count(ok);
        out.printf("%-100s %s  %s%n", label, ok ? "OK" : "FAIL", detail);
    }

    /** A line of the log that is a figure and not an assertion: it counts neither way. */
    static void note(String label, String detail) {
        out.printf("%-100s %s  %s%n", label, "..", detail);
    }

    private static void count(boolean ok) {
        if (!ok) fails++;
        COUNTS.computeIfAbsent(section + " " + cityNow, k -> new int[2])[ok ? 0 : 1]++;
    }

    static void section(int n, String title) {
        endSection();
        section = n;
        cityNow = "";
        sectionStarted = System.currentTimeMillis();
        out.println("\n--- " + n + ". " + title + " ---");
    }

    /** When the section now running began, and what each section took, seconds, for the table at the end. */
    static long sectionStarted = 0;
    static final Map<Integer, Double> TOOK = new java.util.TreeMap<>();

    /** The section now running is over: what it took is kept. */
    static void endSection() {
        if (section > 0 && !TOOK.containsKey(section)) TOOK.put(section, (System.currentTimeMillis() - sectionStarted) / 1000.0);
    }

    static void quietly(Runnable r) {
        PrintStream real = System.out, was = LongPlaytest.out;
        System.setOut(quiet);
        LongPlaytest.out = quiet;
        try { r.run(); } finally { System.setOut(real); LongPlaytest.out = was; }
    }

    public static void main(String[] args) throws Exception {
        Locale.setDefault(Locale.CANADA);
        long started = System.currentTimeMillis();
        youngOnly = Arrays.asList(args).contains("--young");

        List<City> cities = new ArrayList<>();
        cities.add(young());
        if (!youngOnly) cities.add(big());
        for (City c : cities) printCity(c);

        everySectorHasAPicture(cities);
        everyGoodBalances(cities);
        everyFigure(cities);
        fromWhere(cities);
        toScale(cities);
        moneyFootsToTheBooks(cities);
        afterALoad(cities);
        thePane(cities);
        ChainPicture.sections(youngOnly ? null : cities.get(1).game());
        noBuildingOfItsOwn();
        endSection();

        out.println("\n--- the counts, section by section and city by city ---");
        for (Map.Entry<String, int[]> e : COUNTS.entrySet()) {
            out.printf("section %-40s %3d OK %3d FAIL%n", e.getKey(), e.getValue()[0], e.getValue()[1]);
        }
        for (Map.Entry<Integer, Double> e : TOOK.entrySet()) out.printf("section %d took %.1f s%n", e.getKey(), e.getValue());
        for (GameFiles f : FILES) LongPlaytest.cleanUp(f.getDirectory().getParent());
        out.printf("%nran in %.1f s%s%n", (System.currentTimeMillis() - started) / 1000.0, youngOnly ? " (the young town only)" : "");
        if (fails == 0) {
            out.println("All checks passed.");
        } else {
            out.println(fails + " FAILED");
        }
        System.exit(fails == 0 ? 0 : 1);
    }

    /* ============================ the cities ============================ */

    /** The young town given every sector, as the class says. */
    static City young() {
        GameFiles files = GameFiles.scratch("sectorpicture-young");
        FILES.add(files);
        Game[] box = new Game[1];
        quietly(() -> {
            Game g = LongPlaytest.probeTodayCity(files, null);
            LongPlaytest.probePlay(g, g.getMonth() + BEFORE);
            BuildingManager bm = g.getBuildingManager();
            g.getLandManager().restoreSites(Resource.OIL, OIL_SITES, 5_000_000L * OIL_SITES);
            for (String key : FIAT) {
                int k = 0;
                for (BuildingsTemplate t : bm.getTemplatesBySector(key)) {
                    if (k++ >= KINDS) break;
                    bm.addStack(t, PER_KIND, true);
                }
            }
            bm.addStack(bm.getTemplateByName("Coal Power Plant"), PLANTS, true);
            bm.addStack(bm.getTemplateByName("Water Treatment Plant"), PLANTS, true);
            MaterialsCheck.handWorkers(g);
            SubstationCheck.peakWires(g);
            for (int m = 0; m < AFTER; m++) {
                MaterialsCheck.handWorkers(g);
                SubstationCheck.peakWires(g);
                LongPlaytest.probePlay(g, g.getMonth() + 1);
                readMonth(YOUNG, g);
            }
            box[0] = g;
        });
        return new City(YOUNG, box[0]);
    }

    /** The big city, as the class says. */
    static City big() {
        GameFiles files = GameFiles.scratch("sectorpicture-big");
        FILES.add(files);
        Game[] box = new Game[1];
        quietly(() -> {
            Game g = LongPlaytest.probeCity(files, null);
            LongPlaytest.probePlay(g, BIG_MONTHS);
            LongPlaytest.probePlay(g, g.getMonth() + 1);
            readMonth(BIG, g);
            box[0] = g;
        });
        return new City(BIG, box[0]);
    }

    /**
     * Cause all three freight bills outside SectorView, rather than requiring the oldest city's surviving industries to do it.
     * The handed prior-month ore exports exceed the railway and berths' monthly capacity together, leaving work for all modes.
     * Play exact months: probePlay can run past the requested month and lose the handed shipment's bills before they are read.
     */
    static City freightFixture() {
        GameFiles files = GameFiles.scratch("sectorpicture-freight");
        FILES.add(files);
        Game[] box = new Game[1];
        int[] played = { 0 };
        quietly(() -> {
            Game g = LongPlaytest.probeTodayCity(files, null);
            BuildingManager bm = g.getBuildingManager();
            BuildingsTemplate depot = bm.getTemplateByName("Rail Depot"), terminal = bm.getTemplateByName("Bulk Terminal");
            bm.addStack(bm.getTemplateByName("Truck Depot"), 2, true);
            bm.addStack(terminal, 2, true);
            bm.addStack(depot, 1, true);
            bm.addStack(bm.getTemplateByName("Rail Spur"), 1, true);
            double tonnes = 2 * (depot.getStationTonnes() + 2 * terminal.berthTonnesAYear() / 12);
            for (int m = 0; m < 3; m++) {
                g.getSectors().byKey(Sectors.MINING).output(Good.IRON).exported = tonnes / Good.IRON.tonnesPerUnit();
                MaterialsCheck.handWorkers(g);
                SubstationCheck.peakWires(g);
                played[0] += g.simulateMonths(1);
            }
            box[0] = g;
        });
        City c = new City("the freight fixture", box[0]);
        cityNow = c.name();
        report(c.name() + ": three exact months bill the handed prior-month ore shipments", played[0] == 3, played[0] + " months");
        View freight = SectorView.of(c.game(), c.game().getSectors().freight());
        SectorFlow.Flow flow = SectorFlow.of(c.game(), freight.sector());
        double fed = freight.feeds().stream().mapToDouble(Feed::money).sum();
        double sold = freight.products().stream().mapToDouble(Product::money).sum();
        report(c.name() + ": Freight's picture foots and its inputs and revenue remain the books'",
                freight.drawn() && freight.foot().isEmpty() && near(fed, flow.inputsMoney()) && near(sold, flow.revenueMoney()),
                "foot " + freight.foot());
        return c;
    }

    /** Each covered sector of a city: its form, its rate, whether it is drawn. */
    static void printCity(City c) {
        Game g = c.game();
        out.printf("%n== %s: month %d, %d views%n", c.name(), g.getMonth(), views(c).size());
        for (View v : views(c)) {
            out.printf("  %-20s %-5s rate %6.1f%%  standing %4d  on site %3d  counted %-5s drawn %s%n", v.sector().key(), v.form(),
                    100 * v.rate(), v.standing(), v.onSite(), v.counted(), v.drawn());
        }
    }

    /** A city's views, read once: nothing runs between the sections, and every read is pure. */
    static List<View> views(City c) {
        return VIEWS.computeIfAbsent(c.name(), k -> SectorView.all(c.game()));
    }

    /* ============================ the model's reads ============================ */

    /** A figure, or 0 where the month did not count it. */
    static double fin(double v) {
        return Double.isFinite(v) ? v : 0;
    }

    /** The row of the sector's flow a feed was made from: by good, by name for a service; null where the month bought none. */
    static SectorFlow.In inRow(SectorFlow.Flow flow, Feed f) {
        for (SectorFlow.In in : flow.inputs()) {
            if (f.good() != null ? in.good() == f.good() : (in.good() == null && in.name().equals(f.name()))) return in;
        }
        return null;
    }

    /** ...and a product's. */
    static SectorFlow.Out outRow(SectorFlow.Flow flow, Product p) {
        for (SectorFlow.Out o : flow.outputs()) {
            if (p.good() != null ? o.good() == p.good() : (o.good() == null && o.name().equals(p.name()))) return o;
        }
        return null;
    }

    /** The units the month's fills put in `buyer`'s hands of `good` from anyone in the city, read off the trade record. */
    static double homeBought(Game g, Good good, String buyer) {
        double t = 0;
        GoodsMarket m = g.getMarkets().get(good);
        if (m != null) for (Trade x : m.getTrades()) if (!x.isImport() && buyer.equals(x.buyer())) t += x.units();
        return t;
    }

    /** The units of `good` `seller` sold in the city, read off the trade record. */
    static double homeSold(Game g, Good good, String seller) {
        double t = 0;
        GoodsMarket m = g.getMarkets().get(good);
        if (m != null) for (Trade x : m.getTrades()) if (!x.isExport() && seller.equals(x.seller())) t += x.units();
        return t;
    }

    /** The units of `good` that changed hands from `seller` to `buyer`, read off the trade record. */
    static double fills(Game g, Good good, String seller, String buyer) {
        double t = 0;
        GoodsMarket m = g.getMarkets().get(good);
        if (m != null) for (Trade x : m.getTrades()) if (seller.equals(x.seller()) && buyer.equals(x.buyer())) t += x.units();
        return t;
    }

    /** What the parts of an origin hold, units. */
    static double of(List<Part> parts, Origin origin) {
        double t = 0;
        for (Part p : parts) if (p.origin() == origin) t += p.units();
        return t;
    }

    /** What every part not of the origins the picture knows (home, world, its own works', the store) holds. */
    static double strange(List<Part> parts) {
        double t = 0;
        for (Part p : parts) if (p.origin() != Origin.HOME && p.origin() != Origin.WORLD && p.origin() != Origin.CAPTIVE && p.origin() != Origin.STORE) t += p.units();
        return t;
    }

    /** A view's sector's key, for a line. */
    static String who(View v) {
        return v.sector().key();
    }

    /** A failing line's end: the sections list the sectors that fail, with their figures, and say none when none does. */
    static String why(StringBuilder b) {
        return b.length() == 0 ? "" : b.toString();
    }

    /* ============================ 1. every sector has a picture ============================ */

    static void everySectorHasAPicture(List<City> cities) {
        section(1, "every sector has a picture: exactly one of the refinery's, the ten industries' and SectorView's");
        for (City c : cities) {
            cityNow = c.name();
            Game g = c.game();
            StringBuilder taken = new StringBuilder(), forms = new StringBuilder(), undrawn = new StringBuilder(), order = new StringBuilder();
            int refinery = 0, industries = 0, covered = 0;
            List<String> coveredKeys = new ArrayList<>();
            for (String key : Sectors.KEYS) {
                Sector s = g.getSectors().byKey(key);
                if (s == null) {
                    taken.append(" ").append(key).append(" is no sector;");
                    continue;
                }
                boolean r = s instanceof Refining, i = IndustryView.covers(s), v = SectorView.covers(s);
                int takes = (r ? 1 : 0) + (i ? 1 : 0) + (v ? 1 : 0);
                if (r) refinery++;
                if (i) industries++;
                if (v) { covered++; coveredKeys.add(key); }
                if (takes != 1) taken.append(String.format(" %s: refinery %s, industry %s, SectorView %s;", key, r, i, v));
                if ((SectorView.of(g, s) != null) != v) taken.append(" ").append(key).append(": of() disagrees with covers();");
            }
            report(c.name() + ": each of the " + Sectors.KEYS.length + " sectors is taken by exactly one of the three pictures",
                    taken.length() == 0, why(taken));
            assertTrue(String.format("%s: the refinery's takes 1, the industries' %d, SectorView's the other %d", c.name(),
                    IndustryView.INDUSTRIES.size(), Sectors.KEYS.length - 1 - IndustryView.INDUSTRIES.size()),
                    refinery == 1 && industries == IndustryView.INDUSTRIES.size()
                            && covered == Sectors.KEYS.length - 1 - IndustryView.INDUSTRIES.size());

            List<View> all = views(c);
            List<String> got = new ArrayList<>();
            for (View v : all) got.add(who(v));
            assertTrue(c.name() + ": SectorView.all() gives one view for each covered sector, in Sectors.KEYS' order", got.equals(coveredKeys));
            for (View v : all) {
                boolean maker = SectorView.GOODS_MAKERS.contains(who(v));
                if ((v.form() == Form.GOODS) != maker) forms.append(" ").append(who(v)).append(" is drawn in ").append(v.form()).append(";");
            }
            for (String key : SectorView.GOODS_MAKERS) if (!coveredKeys.contains(key)) forms.append(" ").append(key).append(" is a goods maker no view covers;");
            report(c.name() + ": a view is in goods exactly for SectorView.GOODS_MAKERS, and in money for every other", forms.length() == 0, why(forms));

            for (View v : all) if (!v.drawn()) undrawn.append(String.format(" %s (rate %.3f, standing %d, counted %s);", who(v), v.rate(), v.standing(), v.counted()));
            if (c.name().equals(YOUNG)) {
                report(c.name() + ": every covered sector is drawn: the fixture causes each to run", undrawn.length() == 0,
                        undrawn.length() == 0 ? "" : "not drawn:" + undrawn);
            } else {
                note(c.name() + ": the covered sectors not drawn", undrawn.length() == 0 ? "none" : undrawn.toString());
            }
        }
    }

    /* ============================ 2. every good balances ============================ */

    static void everyGoodBalances(List<City> cities) {
        section(2, "every good balances: ins and the closing bands equal outs, by works and by good");
        for (City c : cities) {
            cityNow = c.name();
            int drawn = 0, works = 0, goods = 0, kinds = 0;
            StringBuilder foot = new StringBuilder(), tonnes = new StringBuilder(), units = new StringBuilder(), money = new StringBuilder();
            for (View v : views(c)) {
                if (!v.drawn()) continue;
                drawn++;
                String key = who(v);
                if (!v.foot().isEmpty()) foot.append(" ").append(key).append(" ").append(v.foot()).append(";");
                if (v.form() == Form.GOODS) {
                    for (Works w : v.works()) {
                        if (w.standing() <= 0) continue;
                        works++;
                        double in = 0, made = 0;
                        for (Map.Entry<Good, Double> e : w.uses().entrySet()) in += v.drawn(e.getKey(), e.getValue());
                        for (Map.Entry<Good, Double> e : w.makes().entrySet()) made += v.drawn(e.getKey(), e.getValue());
                        for (Band b : v.closing()) {
                            if (b.works() != w || b.kind() != Band.Kind.RECIPE) continue;
                            if (b.in()) in += b.amount(); else made += b.amount();
                        }
                        if (Math.abs(in - made) > SectorView.UNIT) {
                            tonnes.append(String.format(" %s, %s: %,.2f t in, %,.2f t out;", key, w.name(), in, made));
                        }
                    }
                    Set<Good> set = new LinkedHashSet<>();
                    for (Feed f : v.feeds()) if (f.good() != null) set.add(f.good());
                    for (Product p : v.products()) if (p.good() != null) set.add(p.good());
                    for (Works w : v.works()) {
                        set.addAll(w.uses().keySet());
                        set.addAll(w.makes().keySet());
                    }
                    for (Good g : set) {
                        double tpu = g.tonnesPerUnit();
                        if (!(tpu > 0)) continue;
                        goods++;
                        double in = 0, made = 0;
                        for (Feed f : v.feeds()) if (f.good() == g) for (Part p : f.parts()) in += p.units();
                        for (Product p : v.products()) if (p.good() == g) for (Part t : p.takers()) made += t.units();
                        for (Works w : v.works()) {
                            in += w.makes().getOrDefault(g, 0.0);
                            made += w.uses().getOrDefault(g, 0.0);
                        }
                        for (Band b : v.closing()) {
                            if (b.good() != g) continue;
                            if (b.in()) in += b.amount() / tpu; else made += b.amount() / tpu;
                        }
                        if (Math.abs(in - made) > SectorView.UNIT) {
                            units.append(String.format(" %s, %s: %,.2f in, %,.2f out;", key, g.label(), in, made));
                        }
                    }
                } else {
                    for (Works w : v.works()) {
                        kinds++;
                        double in = v.worksIn(w), made = v.worksOut(w);
                        for (Band b : v.closing()) {
                            if (b.works() != w || b.kind() != Band.Kind.ADDED) continue;
                            if (b.in()) in += b.amount(); else made += b.amount();
                        }
                        if (Math.abs(in - made) > SectorView.CENT) {
                            money.append(String.format(" %s, %s: %,.5f in, %,.5f out;", key, w.name().isEmpty() ? "its block" : w.name(), in, made));
                        }
                    }
                }
            }
            report(c.name() + ": foot() is empty for each of the " + drawn + " pictures drawn", foot.length() == 0, why(foot));
            report(String.format("%s: in goods, each of %d built works' tonnes in and recipe gain equal its tonnes out and loss", c.name(), works),
                    tonnes.length() == 0, why(tonnes));
            report(String.format("%s: ...each of %d goods' units in equal its units out, within a unit", c.name(), goods),
                    units.length() == 0, why(units));
            report(String.format("%s: in money, each of %d works' share of the inputs and its added value equal its share of the revenue", c.name(), kinds),
                    money.length() == 0, why(money));
        }
    }

    /* ============================ 3. every figure is the model's ============================ */

    static void everyFigure(List<City> cities) {
        section(3, "every figure is the model's: feeds, takers, fills, appraisals and runs");
        boolean storeGap = false;
        for (City c : cities) {
            cityNow = c.name();
            Game g = c.game();
            BuildingManager bm = g.getBuildingManager();
            long[] building = bm.getUnderConstructionById();
            int feeds = 0, takers = 0, kinds = 0, fills = 0, basket = 0, unbuilt = 0;
            StringBuilder feedUnits = new StringBuilder(), feedMoney = new StringBuilder(), needed = new StringBuilder(),
                    takerUnits = new StringBuilder(), takerMoney = new StringBuilder(), fillWhy = new StringBuilder(),
                    oneMore = new StringBuilder(), run = new StringBuilder(), counts = new StringBuilder(), weighed = new StringBuilder(),
                    feedOrigins = new StringBuilder(), takerOrigins = new StringBuilder();
            List<String> exceed = new ArrayList<>();
            for (View v : views(c)) {
                Sector s = v.sector();
                String key = s.key();
                SectorFlow.Flow flow = SectorFlow.of(g, s);

                long before = BuildCard.weighings;
                View fresh = SectorView.of(g, s);
                long shown = fresh.works().stream().filter(w -> w.template() != null).count();
                long asked = BuildCard.weighings - before;
                if (asked != shown || fresh.works().stream().anyMatch(w -> w.template() != null && !w.built())) {
                    weighed.append(String.format(" %s: %d appraisals for %d shown kinds, all built %s;", key, asked, shown,
                            fresh.works().stream().filter(w -> w.template() != null).allMatch(Works::built)));
                }
                if (v.form() == Form.GOODS) for (BuildingsTemplate t : bm.getTemplatesBySector(key)) {
                    if (bm.getQuantity(t.getId()) <= 0 && (t.getId() >= building.length || building[t.getId()] <= 0)) unbuilt++;
                }

                for (Feed f : v.feeds()) {
                    feeds++;
                    SectorFlow.In in = inRow(flow, f);
                    double home = of(f.parts(), Origin.HOME), world = of(f.parts(), Origin.WORLD), captive = of(f.parts(), Origin.CAPTIVE);
                    double other = strange(f.parts());
                    if (f.good() == null) {
                        double bill = in == null ? 0 : in.money(), sum = home + world + captive + of(f.parts(), Origin.STORE) + other;
                        if (in == null || Math.abs(sum - bill) > SectorView.CENT) {
                            feedUnits.append(String.format(" %s, %s: its part %,.5f against the bill %,.5f%s;", key, f.name(), sum, bill, in == null ? " (no row)" : ""));
                        }
                    } else {
                        double fromCity = in == null ? 0 : fin(in.fromCity()), imported = in == null ? 0 : fin(in.imported());
                        double record = homeBought(g, f.good(), key);
                        Sector.Output own = s.captive(f.good()) ? s.outputRow(f.good()) : null;
                        double ownCaptive = own == null ? 0 : fin(own.captive);
                        if (record > fromCity + SectorView.UNIT) {
                            exceed.add(String.format("%s, %s: fromCity %,.1f, the record %,.1f", key, f.good().label(), fromCity, record));
                        }
                        double wantHome = Math.max(fromCity, record);
                        if (Math.abs(home - wantHome) > SectorView.UNIT || Math.abs(world - imported) > SectorView.UNIT
                                || Math.abs(captive - ownCaptive) > SectorView.UNIT || other != 0) {
                            feedUnits.append(String.format(" %s, %s: home %,.2f (want %,.2f), world %,.2f (want %,.2f), own works' %,.2f (want %,.2f)%s;",
                                    key, f.good().label(), home, wantHome, world, imported, captive, ownCaptive, other != 0 ? ", and a part of another origin" : ""));
                        }
                        Sector.Input row = s.inputRow(f.good());
                        double need = row == null ? 0 : fin(row.needed);
                        if (f.needed() != need) needed.append(String.format(" %s, %s: %,.4f against the row's %,.4f;", key, f.good().label(), f.needed(), need));
                    }
                    double books = in == null ? 0 : in.moneyHome() + in.moneyAbroad(), parts = 0;
                    double homeMoney = 0, worldMoney = 0;
                    for (Part p : f.parts()) {
                        double money = f.moneyOf(p);
                        parts += money;
                        if (p.origin() == Origin.HOME) homeMoney += money;
                        if (p.origin() == Origin.WORLD) worldMoney += money;
                    }
                    if (Math.abs(homeMoney - (in == null ? 0 : in.moneyHome())) > SectorView.CENT
                            || Math.abs(worldMoney - (in == null ? 0 : in.moneyAbroad())) > SectorView.CENT) {
                        feedOrigins.append(String.format(" %s, %s: home %,.5f / %,.5f, world %,.5f / %,.5f;", key, f.name(),
                                homeMoney, in == null ? 0 : in.moneyHome(), worldMoney, in == null ? 0 : in.moneyAbroad()));
                    }
                    if (Math.abs(f.money() - books) > SectorView.CENT || Math.abs(parts - books) > SectorView.CENT) {
                        feedMoney.append(String.format(" %s, %s: money %,.5f, its parts' %,.5f, the books' %,.5f;", key, f.name(), f.money(), parts, books));
                    }
                    fills += fillsOf(g, key, f.good(), f.parts(), true, 0, fillWhy, null);
                }

                for (Product pr : v.products()) {
                    takers++;
                    SectorFlow.Out o = outRow(flow, pr);
                    double home = of(pr.takers(), Origin.HOME), world = of(pr.takers(), Origin.WORLD), captive = of(pr.takers(), Origin.CAPTIVE);
                    double other = strange(pr.takers()) + of(pr.takers(), Origin.STORE);
                    if (pr.good() == null) {
                        double bill = o == null ? 0 : o.money(), sum = home + world + captive + other;
                        if (o == null || Math.abs(sum - bill) > SectorView.CENT) {
                            takerUnits.append(String.format(" %s, %s: its takers %,.5f against the bill %,.5f%s;", key, pr.name(), sum, bill, o == null ? " (no row)" : ""));
                        }
                    } else {
                        Sector.Output row = s.outputRow(pr.good());
                        double ownCaptive = row != null && s.captive(pr.good()) ? fin(row.captive) : 0;
                        double sold = o == null ? 0 : fin(o.soldHome()), shipped = o == null ? 0 : fin(o.exported());
                        if (Math.abs(home - sold) > SectorView.UNIT || Math.abs(world - shipped) > SectorView.UNIT
                                || Math.abs(captive - ownCaptive) > SectorView.UNIT || other != 0) {
                            takerUnits.append(String.format(" %s, %s: home %,.2f (sold %,.2f), world %,.2f (shipped %,.2f), own works' %,.2f (want %,.2f)%s;",
                                    key, pr.good().label(), home, sold, world, shipped, captive, ownCaptive, other != 0 ? ", and a part of another origin" : ""));
                        }
                    }
                    double books = o == null ? 0 : o.moneyHome() + o.moneyAbroad(), parts = 0;
                    double homeMoney = 0, worldMoney = 0;
                    for (Part p : pr.takers()) {
                        double money = pr.moneyOf(p);
                        parts += money;
                        if (p.origin() == Origin.HOME) homeMoney += money;
                        if (p.origin() == Origin.WORLD) worldMoney += money;
                    }
                    if (Math.abs(homeMoney - (o == null ? 0 : o.moneyHome())) > SectorView.CENT
                            || Math.abs(worldMoney - (o == null ? 0 : o.moneyAbroad())) > SectorView.CENT) {
                        takerOrigins.append(String.format(" %s, %s: home %,.5f / %,.5f, world %,.5f / %,.5f;", key, pr.name(),
                                homeMoney, o == null ? 0 : o.moneyHome(), worldMoney, o == null ? 0 : o.moneyAbroad()));
                    }
                    if (Math.abs(pr.money() - books) > SectorView.CENT || Math.abs(parts - books) > SectorView.CENT) {
                        takerMoney.append(String.format(" %s, %s: money %,.5f, its parts' %,.5f, the books' %,.5f;", key, pr.name(), pr.money(), parts, books));
                    }
                    int[] households = new int[1];
                    fills += fillsOf(g, key, pr.good(), pr.takers(), false, pr.good() == null ? 0 : Math.max(0, (o == null ? 0 : fin(o.soldHome())) - homeSold(g, pr.good(), key)), fillWhy, households);
                    basket += households[0];
                }

                SectorFlow.Plant plant = flow.plant();
                double product = plant.ratios()[0];
                for (int i = 1; i < plant.ratios().length; i++) product *= plant.ratios()[i];
                double wantRun = plant.none() ? 0 : product;
                for (Works w : v.works()) {
                    kinds++;
                    BuildCard.Investors expect = w.template() == null ? null : BuildCard.investors(g, w.template());
                    if (!Objects.equals(w.oneMore(), expect)) {
                        oneMore.append(" ").append(key).append(", ").append(w.template() == null ? "its block" : w.name()).append(";");
                    }
                    if (Math.abs(w.run() - wantRun) > 1e-9) {
                        run.append(String.format(" %s, %s: run %.12f against the ratios' product %.12f;", key, w.name(), w.run(), wantRun));
                    }
                    long standing = plant.standing(), onSite = plant.onSite();
                    if (w.template() != null) {
                        int id = w.template().getId();
                        standing = bm.getQuantity(id);
                        onSite = id < building.length ? building[id] : 0;
                    }
                    if (w.standing() != standing || w.onSite() != onSite) {
                        counts.append(String.format(" %s, %s: %d standing and %d on site against %d and %d;", key, w.name(), w.standing(), w.onSite(), standing, onSite));
                    }
                }
            }
            report(String.format("%s: each of %d feeds' parts are the input row's: its own works', the city's, the world's", c.name(), feeds),
                    feedUnits.length() == 0, why(feedUnits));
            note(c.name() + ": feeds where the record holds more home units than fromCity (home parts follow the record; Markets, SELLER SIDE ONLY)",
                    exceed.size() + " of " + feeds);
            for (String line : exceed) out.println("      " + line);
            report(c.name() + ": ...each feed's needed is its input row's", needed.length() == 0, why(needed));
            report(c.name() + ": ...and each feed's money is the books' (their sum), in the feed and in its parts, within a cent",
                    feedMoney.length() == 0, why(feedMoney));
            report(c.name() + ": ...each feed's HOME and WORLD money separately equal moneyHome() and moneyAbroad(), within a cent",
                    feedOrigins.length() == 0, why(feedOrigins));
            report(String.format("%s: each of %d products' takers are the output row's: sold at home, shipped, kept by its own works", c.name(), takers),
                    takerUnits.length() == 0, why(takerUnits));
            report(c.name() + ": ...and each product's money is the books', in the product and in its takers, within a cent",
                    takerMoney.length() == 0, why(takerMoney));
            report(c.name() + ": ...each product's HOME and WORLD money separately equal moneyHome() and moneyAbroad(), within a cent",
                    takerOrigins.length() == 0, why(takerOrigins));
            report(String.format("%s: each of %d parts named for a party is the trade record's fills for that seller, buyer and good", c.name(), fills),
                    fillWhy.length() == 0, why(fillWhy));
            note(c.name() + ": household parts of goods with no market price, held to the record's and what the row sold past it", String.valueOf(basket));
            report(String.format("%s: each of %d kinds' one-more is BuildCard.investors()'s, a block with no template's null", c.name(), kinds),
                    oneMore.length() == 0, why(oneMore));
            report(c.name() + ": ...its run (0 with nothing standing) is the product of the plant's six ratios, within 1e-9",
                    run.length() == 0, why(run));
            report(c.name() + ": ...and its count standing and on site is the building manager's", counts.length() == 0, why(counts));
            report(c.name() + ": a fresh draw weighs exactly its shown kinds, each built (unbuilt goods kinds: " + unbuilt + ")",
                    unbuilt > 0 && weighed.length() == 0, why(weighed));
            storeGap |= storeRecordFixture(c);
        }
        report("the store-gap fixture was caused: a city had a drawn goods feed with named home sellers", storeGap, storeGap ? "" : "no city had one");
    }

    /**
     * Cause the seller-only record to exceed the buyer's row: the store bands must count the units the home parts carry. True when this
     * city had a drawn goods feed with named home sellers to cause it on; everyFigure() asserts that one city did.
     */
    static boolean storeRecordFixture(City c) {
        Game g = c.game();
        int goodsViews = 0, goodsFeeds = 0, noRow = 0;
        double mostNamed = 0;
        String mostAt = "none";
        for (View v : views(c)) {
            if (!v.drawn() || v.form() != Form.GOODS) continue;
            goodsViews++;
            for (Feed f : v.feeds()) {
                if (f.good() == null) continue;
                goodsFeeds++;
                double named = homeBought(g, f.good(), v.sector().key());
                Sector.Input row = v.sector().inputRow(f.good());
                if (row == null) noRow++;
                if (named > mostNamed) { mostNamed = named; mostAt = who(v) + ", " + f.name(); }
                if (row == null || named <= 2 * SectorView.UNIT) continue;
                double kept = row.boughtLocal;
                View changed;
                try {
                    row.boughtLocal = named / 2;
                    changed = SectorView.of(g, v.sector());
                } finally {
                    row.boughtLocal = kept;
                }
                Feed changedFeed = changed.feeds().stream().filter(x -> x.good() == f.good()).findFirst().orElseThrow();
                double home = of(changedFeed.parts(), Origin.HOME);
                report(c.name() + ": with boughtLocal half the named sellers, the goods picture still foots and its home parts hold the record",
                        changed.foot().isEmpty() && Math.abs(home - named) <= SectorView.UNIT,
                        String.format("%s, %s: boughtLocal %,.3f, record %,.3f, home %,.3f, foot %s", who(v), f.name(), named / 2, named, home, changed.foot()));
                return true;
            }
        }
        // PW8's fold: the big city's path can buy every drawn feed abroad (the 1900 playtest's city at m2400, 2 drawn goods views and 9
        // feeds, nothing bought at home from a named seller), which a real city's works do; one city causing the gap proves the bands.
        note(c.name() + ": no drawn goods feed with named home sellers to cause the store gap on (the other city's decides)",
                String.format("%d drawn goods views, %d goods feeds (%d with no input row), the most bought at home from named sellers %,.3f (%s)",
                        goodsViews, goodsFeeds, noRow, mostNamed, mostAt));
        return false;
    }

    /**
     * Holds each HOME part with a party to the trade record, grouped by party (a good's sellers to the feed's buyer, a product's buyers
     * from its seller): returns how many groups it held, appends the ones that differ by more than a unit to `bad`. A good with
     * no market price that the households' basket buys has, past the record, a part with no fill behind it (SectorView.goodProduct()'s
     * `rest`: what the books sold at home past the record, which the row's own soldHome less the record's sales is): that one is held to
     * at least what the record holds and at most that and `rest`, and counted in basket[0]. A row with no good has no fills to hold a
     * part to.
     */
    static int fillsOf(Game g, String key, Good good, List<Part> parts, boolean feed, double rest, StringBuilder bad, int[] basket) {
        if (good == null) return 0;
        Map<String, Double> by = new LinkedHashMap<>();
        for (Part p : parts) if (p.origin() == Origin.HOME && p.party() != null) by.merge(p.party(), p.units(), Double::sum);
        for (Map.Entry<String, Double> e : by.entrySet()) {
            String party = e.getKey();
            double want = feed ? fills(g, good, party, key) : fills(g, good, key, party);
            boolean basketBuys = !feed && Trade.HOUSEHOLDS.equals(party) && !good.traded();
            if (basketBuys) {
                if (basket != null) basket[0]++;
                if (e.getValue() < want - SectorView.UNIT || e.getValue() > want + rest + SectorView.UNIT) {
                    bad.append(String.format(" %s, %s to %s: %,.2f against the record's %,.2f and %,.2f past it;", key, good.label(), party, e.getValue(), want, rest));
                }
            } else if (Math.abs(e.getValue() - want) > SectorView.UNIT) {
                bad.append(String.format(" %s, %s %s %s: %,.2f against the record's %,.2f;", key, good.label(), feed ? "from" : "to", party, e.getValue(), want));
            }
        }
        return by.size();
    }

    /* ============================ 4. from where ============================ */

    /** Freight's three bills, each as the shipper's input row is named and as Freight's product is: Haulage, Rail freight, Port handling. */
    static final String[][] BILLS = {
            { Haulage.BILLED_AS, Haulage.BILLED_AS + " billed" },
            { FreightView.RAIL_BILLED_AS, FreightView.RAIL_BILLED_AS + " billed" },
            { PortDivision.BILLED_AS, PortDivision.REVENUE_NAME } };

    /** A row the study named, and how the picture draws it. */
    record Named(String what, boolean feed, String sector, String name, String party, String place, String says, boolean optional) { }

    /** The rows of the study's first finding that have a place of their own: no seller, no buyer recorded, the households. */
    static final List<Named> NAMED = List.of(
            new Named("Construction's foreign crews", true, Sectors.CONSTRUCTION, Construction.FOREIGN_CREWS, null, "source:" + SectorPicture.NONE, "No seller recorded", false),
            new Named("Business Services' upkeep supplies", true, Sectors.BUSINESS_SERVICES, BusinessServices.UPKEEP_SUPPLIES, null, "source:" + SectorPicture.NONE, "No seller recorded", false),
            new Named("Business Services' bank upkeep supplies", true, Sectors.BUSINESS_SERVICES, BusinessServices.BANK_UPKEEP_SUPPLIES, null, "source:" + SectorPicture.NONE, "No seller recorded", true),
            new Named("household emergency services", false, null, Sector.HOUSEHOLD_SERVICES, Trade.HOUSEHOLDS, "taker:" + Trade.HOUSEHOLDS, "The households", false),
            new Named("upkeep work sold", false, null, Sector.UPKEEP_SOLD, null, "taker:" + SectorPicture.NONE, "Buyer not recorded", false),
            new Named("Construction's repairs billed", false, Sectors.CONSTRUCTION, "Repairs billed", null, "taker:" + SectorPicture.NONE, "Buyer not recorded", false),
            new Named("parking let", false, null, Sector.PARKING_LET, null, "taker:" + SectorPicture.NONE, "Buyer not recorded", false));

    static void fromWhere(List<City> cities) {
        section(4, "from where: imports, the store, rows with no good, and the rows the study named");
        for (City c : cities) {
            cityNow = c.name();
            Game g = c.game();
            int imports = 0, draws = 0, services = 0, bills = 0;
            StringBuilder importWhy = new StringBuilder(), worldWhy = new StringBuilder(), storeWhy = new StringBuilder(),
                    drawWhy = new StringBuilder(), serviceWhy = new StringBuilder(), workWhy = new StringBuilder();
            for (View v : views(c)) {
                Sector s = v.sector();
                String key = s.key();
                SectorFlow.Flow flow = SectorFlow.of(g, s);
                for (SectorFlow.In in : flow.inputs()) {
                    if (in.service() || !(fin(in.imported()) > 0)) continue;
                    imports++;
                    Feed f = null;
                    for (Feed x : v.feeds()) if (x.good() == in.good()) f = x;
                    boolean has = false;
                    if (f != null) for (Part p : f.parts()) has |= p.origin() == Origin.WORLD;
                    if (f == null || !has || Math.abs(of(f.parts(), Origin.WORLD) - in.imported()) > SectorView.UNIT) {
                        importWhy.append(String.format(" %s, %s: imported %,.2f, its WORLD part %s;", key, in.good().label(), in.imported(),
                                f == null ? "none (no feed)" : has ? String.format("%,.2f", of(f.parts(), Origin.WORLD)) : "none"));
                    }
                }
                for (Feed f : v.feeds()) {
                    if (f.good() == null) continue;
                    SectorFlow.In in = inRow(flow, f);
                    double world = of(f.parts(), Origin.WORLD);
                    if (world > SectorView.UNIT && (in == null || !(fin(in.imported()) > 0))) {
                        worldWhy.append(String.format(" %s, %s: a WORLD part of %,.2f and nothing imported;", key, f.good().label(), world));
                    }
                    double store = of(f.parts(), Origin.STORE);
                    if (v.form() == Form.MONEY) {
                        if (store != 0) storeWhy.append(" ").append(key).append(", ").append(f.good().label()).append(" has a STORE part in the money form;");
                        continue;
                    }
                    double tpu = f.good().tonnesPerUnit();
                    if (!(tpu > 0) || !v.counted()) continue;
                    draws++;
                    double used = 0, fleet = 0;
                    for (Works w : v.works()) used += w.uses().getOrDefault(f.good(), 0.0);
                    for (Band b : v.closing()) if (b.good() == f.good() && b.kind() == Band.Kind.FLEET) fleet += b.amount() / tpu;
                    double bought = of(f.parts(), Origin.CAPTIVE) + of(f.parts(), Origin.HOME) + world;
                    double want = Math.max(0, used + fleet - bought);
                    for (Part p : f.parts()) if (p.origin() == Origin.STORE && p.party() != null) storeWhy.append(" ").append(key).append(" has a STORE part named for ").append(p.party()).append(";");
                    if (Math.abs(store - want) > SectorView.UNIT) {
                        drawWhy.append(String.format(" %s, %s: STORE part %,.2f, the recipe and fleet took %,.2f of %,.2f bought, so %,.2f;", key, f.good().label(), store, used + fleet, bought, want));
                    }
                }
                for (Product pr : v.products()) {
                    if (of(pr.takers(), Origin.STORE) != 0) storeWhy.append(" ").append(key).append(", ").append(pr.name()).append(" has a taker that is a STORE part;");
                }
                for (Feed f : v.feeds()) {
                    if (f.good() != null) continue;
                    services++;
                    boolean billed = false;
                    for (String[] bill : BILLS) billed |= bill[0].equals(f.name());
                    if (billed) bills++;
                    for (Part p : f.parts()) {
                        String want = billed ? Sectors.FREIGHT : null;
                        if (!Objects.equals(p.party(), want)) {
                            serviceWhy.append(String.format(" %s, %s: party %s, want %s;", key, f.name(), p.party(), want));
                        }
                    }
                }
                for (Product pr : v.products()) {
                    if (pr.good() != null) continue;
                    boolean freightBill = key.equals(Sectors.FREIGHT);
                    boolean bill = false;
                    for (String[] b : BILLS) bill |= b[1].equals(pr.name());
                    for (Part p : pr.takers()) {
                        String party = p.party();
                        boolean ok;
                        if (p.origin() == Origin.WORLD) ok = party == null;
                        else if (pr.name().equals(Sector.HOUSEHOLD_SERVICES)) ok = Trade.HOUSEHOLDS.equals(party);
                        else if (pr.name().equals(SectorFlow.POWER_SOLD)) ok = Trade.CITY.equals(party);
                        else if (freightBill && bill) ok = party == null || g.getSectors().byKey(party) != null;
                        else ok = party == null;
                        if (!ok) workWhy.append(String.format(" %s, %s: a %s part for %s;", key, pr.name(), p.origin(), party));
                    }
                }
            }
            report(String.format("%s: each of %d imports is a WORLD part, its units the imported", c.name(), imports), importWhy.length() == 0, why(importWhy));
            report(c.name() + ": ...and a WORLD part of more than a unit is an import", worldWhy.length() == 0, why(worldWhy));
            report(c.name() + ": a STORE part is in the goods form's feeds only, and no taker is one", storeWhy.length() == 0, why(storeWhy));
            report(String.format("%s: each of %d feeds' STORE part is what the recipe and the fleet took past what was bought", c.name(), draws),
                    drawWhy.length() == 0, why(drawWhy));
            report(String.format("%s: each of %d services taken in has no party, but Freight's own %d bills (Freight's key)", c.name(), services, bills),
                    serviceWhy.length() == 0, why(serviceWhy));
            report(c.name() + ": a product with no good has no party, but the households', the city's power, and Freight's bills' payers",
                    workWhy.length() == 0, why(workWhy));
        }

        /* ----- the rows the study named ----- */
        out.println();
        Map<Named, List<String>> where = new LinkedHashMap<>();
        for (Named n : NAMED) where.put(n, new ArrayList<>());
        for (City c : cities) {
            cityNow = c.name();
            Game g = c.game();
            for (Named n : NAMED) {
                int found = 0;
                StringBuilder bad = new StringBuilder();
                for (View v : views(c)) {
                    if (!v.drawn() || (n.sector() != null && !n.sector().equals(who(v)))) continue;
                    List<Part> parts = null;
                    double money = 0;
                    Feed fd = null;
                    Product pd = null;
                    if (n.feed()) {
                        for (Feed f : v.feeds()) if (f.good() == null && f.name().equals(n.name())) fd = f;
                        if (fd != null) { parts = fd.parts(); money = fd.money(); }
                    } else {
                        for (Product p : v.products()) if (p.good() == null && p.name().equals(n.name())) pd = p;
                        if (pd != null) { parts = pd.takers(); money = pd.money(); }
                    }
                    if (parts == null) continue;
                    found++;
                    where.get(n).add(c.name() + ": " + who(v));
                    Part hit = null;
                    for (Part p : parts) if (p.origin() == Origin.HOME && Objects.equals(p.party(), n.party())) hit = p;
                    String says = hit == null ? "no such part" : SectorPicture.nodeName(g, v, n.place());
                    boolean ribbon = true;
                    double drawn = hit == null ? 0 : n.feed() ? v.feedDrawn(fd, hit) : v.takerDrawn(pd, hit);
                    if (hit != null && Math.abs(drawn) > SectorView.CENT) {
                        ribbon = false;
                        String side = n.place().substring(n.place().indexOf(':') + 1);
                        for (SectorPicture.Flow f : SectorPicture.flows(v)) {
                            ribbon |= f.from().equals("source:" + side) || f.to().equals("taker:" + side);
                        }
                    }
                    if (hit == null || !says.equals(n.says()) || !ribbon) {
                        bad.append(String.format(" %s: %s%s;", who(v), says, ribbon ? "" : ", and no ribbon at its place"));
                    }
                }
                if (found > 0) {
                    report(String.format("%s: %s (%d) is drawn \"%s\", at %s", c.name(), n.what(), found, n.says(), n.place()), bad.length() == 0, why(bad));
                }
            }
        }
        for (Named n : NAMED) {
            List<String> at = where.get(n);
            String detail = at.isEmpty() ? "NOT IN " + (youngOnly ? "THE YOUNG TOWN" : "EITHER CITY") : String.join(", ", at);
            if (n.optional() || (youngOnly && at.isEmpty())) {
                note("the row occurs: " + n.what() + (n.optional() ? " (where present)" : " (the big city decides)"), detail);
            } else {
                report("the row occurs in a drawn view of a city: " + n.what(), !at.isEmpty(), detail);
            }
        }

        /* ----- Haulage, Rail freight and Port handling: the shipper's row and Freight's pair up by name ----- */
        Map<String, List<String>> pairs = new LinkedHashMap<>();
        City freight = freightFixture();
        freightCity = freight;   // section 9 retires its own buildings, last (SCW1, FRP1)
        List<City> pairingCities = new ArrayList<>(cities);
        pairingCities.add(freight);
        for (City c : pairingCities) {
            cityNow = c.name();
            for (String[] bill : BILLS) {
                Map<String, Double> bought = new LinkedHashMap<>(), billed = new LinkedHashMap<>(), modelBought = new LinkedHashMap<>();
                Set<String> drawnBuyers = new LinkedHashSet<>();
                int otherPictures = 0;
                double unnamed = 0;
                boolean billRow = false, freightDrawn = true;
                StringBuilder bad = new StringBuilder();
                for (View v : views(c)) {
                    String key = who(v);
                    // Freight's billed rows are read from its view drawn or not (LP1): a city whose Freight crews the city's berths and bills the
                    // shippers with no building of its own has no picture of it, and its rows must still be the shippers' to the cent
                    if (!v.drawn() && !key.equals(Sectors.FREIGHT)) continue;
                    if (!v.drawn()) freightDrawn = false;
                    else drawnBuyers.add(key);
                    for (Feed f : v.drawn() ? v.feeds() : List.<Feed>of()) {
                        if (f.good() != null || !f.name().equals(bill[0])) continue;
                        for (Part p : f.parts()) {
                            if (!Objects.equals(p.party(), Sectors.FREIGHT)) bad.append(" ").append(key).append("'s row has party ").append(p.party()).append(";");
                            bought.merge(key, p.units(), Double::sum);
                        }
                    }
                    if (!key.equals(Sectors.FREIGHT)) continue;
                    for (Product pr : v.products()) {
                        if (pr.good() != null || !pr.name().equals(bill[1])) continue;
                        billRow = true;
                        for (Part p : pr.takers()) {
                            if (p.origin() != Origin.HOME) continue;
                            if (p.party() == null) unnamed += p.units(); else billed.merge(p.party(), p.units(), Double::sum);
                        }
                    }
                }
                // Freight serves all sectors, including the refinery and industries with their own pictures.
                // Keep the drawn feeds held to their input rows, then pair every model input with Freight's taker.
                for (String key : Sectors.KEYS) {
                    Sector shipper = c.game().getSectors().byKey(key);
                    for (SectorFlow.In input : SectorFlow.of(c.game(), shipper).inputs()) {
                        if (!input.service() || !input.name().equals(bill[0])) continue;
                        modelBought.merge(key, input.money(), Double::sum);
                    }
                    if (!modelBought.containsKey(key)) continue;
                    if (!SectorView.covers(shipper)) otherPictures++;
                    if (drawnBuyers.contains(key) && !bought.containsKey(key)) bad.append(" ").append(key).append("'s drawn view omits its input row;");
                }
                for (Map.Entry<String, Double> e : bought.entrySet()) {
                    Double model = modelBought.get(e.getKey());
                    if (model == null || Math.abs(model - e.getValue()) > SectorView.CENT)
                        bad.append(" ").append(e.getKey()).append("'s drawn feed differs from its model input;");
                }
                if (c == freight) report(c.name() + ": " + bill[0] + " pairing includes shippers with another kind of picture",
                        otherPictures > 0, otherPictures + " model input rows outside SectorView");
                if (modelBought.isEmpty() && !billRow) {
                    note(c.name() + ": " + bill[0] + " is billed by Freight and taken in by its shippers", "NOT IN THIS CITY");
                    continue;
                }
                pairs.computeIfAbsent(bill[0], k -> new ArrayList<>()).add(c.name() + ": " + modelBought.size() + " shippers' rows, Freight's \"" + bill[1] + "\" to "
                        + billed.size() + " named, " + String.format("%,.3f", unnamed) + " unnamed" + (freightDrawn ? "" : " (Freight not drawn: no building of its own)"));
                if (!billRow) bad.append(" Freight has no \"").append(bill[1]).append("\" row;");
                for (Map.Entry<String, Double> e : modelBought.entrySet()) {
                    Double there = billed.get(e.getKey());
                    if (there == null || Math.abs(there - e.getValue()) > SectorView.CENT) {
                        bad.append(String.format(" %s's row %,.5f against Freight's %s;", e.getKey(), e.getValue(), there == null ? "none" : String.format("%,.5f", there)));
                    }
                }
                for (String key : billed.keySet()) if (!modelBought.containsKey(key)) bad.append(" Freight bills ").append(key).append(" and its row is not there;");
                report(String.format("%s: %s: each shipper's billed row is Freight's \"%s\" taker of that sector, to the cent", c.name(), bill[0], bill[1]),
                        bad.length() == 0, why(bad));
            }
        }
        for (String[] bill : BILLS) {
            List<String> at = pairs.get(bill[0]);
            cityNow = "";
            String detail = at == null ? "NOT IN " + (youngOnly ? "THE YOUNG TOWN" : "EITHER CITY") : String.join("; ", at);
            if (youngOnly && at == null) note("the rows pair: " + bill[0] + " and \"" + bill[1] + "\" (the big city decides)", detail);
            else report("the rows pair in a drawn view of a city: " + bill[0] + " and \"" + bill[1] + "\"", at != null, detail);
        }
    }

    /* ============================ 9. a sector that works with no building of its own ============================ */

    /**
     * SCW1 (FRP1): a sector with crews and takings but no building of its own has no works to draw (SectorPicture.blocks()
     * draws works standing or on site), and its card says so with the model's figures - it read "has nothing standing"
     * while the shippers' pictures showed it billing (LP1's big city: Freight crewing the berths, 98 workers, $36.08M a
     * month, no building in 2,411 months). The fixture causes it: the freight fixture's own Freight buildings retired, its
     * planner held, the city's two Bulk Terminals and ore across them kept, one month run. Run last: it changes the fixture.
     */
    static void noBuildingOfItsOwn() {
        long start = System.nanoTime();
        section(10, "a sector that works with no building of its own says so on its card, with the model's figures");
        City c = freightCity;
        cityNow = c.name();
        Game g = c.game();
        BuildingManager bm = g.getBuildingManager();
        Sector freight = g.getSectors().freight();
        long[] retired = { 0 };
        quietly(() -> {
            for (BuildingsTemplate t : bm.getTemplatesBySector(Sectors.FREIGHT)) retired[0] += bm.retire(t, bm.getQuantity(t.getId()));
            g.getBusinessInvestment().holdSector(Sectors.FREIGHT);
            BuildingsTemplate terminal = bm.getTemplateByName("Bulk Terminal");
            g.getSectors().byKey(Sectors.MINING).output(Good.IRON).exported = 2 * terminal.berthTonnesAYear() / 12 / Good.IRON.tonnesPerUnit();
            MaterialsCheck.handWorkers(g);
            SubstationCheck.peakWires(g);
            g.simulateMonths(1);
            g.getBusinessInvestment().releaseSector(Sectors.FREIGHT);
        });
        View v = SectorView.of(g, freight);
        double workers = freight.getWorkers(), took = freight.statement().revenue;
        String says = SectorPicture.emptyWords(v);
        out.printf("   %d of Freight's own buildings retired; a month on: standing %d, on site %d, %.1f workers, took in %s; the card says \"%s\"%n",
                retired[0], v.standing(), v.onSite(), workers, IndustryView.money(took), says);
        report("fixture: Freight has no building of its own standing or on site, and still works the berths: workers and takings this month",
                retired[0] > 0 && v.standing() == 0 && v.onSite() == 0 && workers >= .5 && took > 0, retired[0] + " retired, " + workers + " workers, " + took);
        report("...so it has no works to draw: no picture", !v.drawn() && SectorPicture.picture(g, v, 1200, 600).empty(), "drawn " + v.drawn());
        report("...and its card says it works with no building of its own, with its workers and the month's takings, not that nothing stands",
                says.contains("no building of its own") && says.contains(String.format("%,.0f", workers)) && says.contains(IndustryView.money(took))
                        && !says.endsWith("has nothing standing."), says);
        out.printf("   The retirement and its next month took %.3f s%n", (System.nanoTime() - start) / 1e9);
    }

    /* ============================ 6. the money form foots to the books ============================ */

    /** Money pictures observed between the fixture's months, including losses while new shops stock up. */
    static final class MoneyReads {
        int views, shortfalls, negative;
        final StringBuilder bad = new StringBuilder();
        final Scale scale = new Scale();
    }

    static final Map<String, MoneyReads> MONEY_READS = new HashMap<>();

    static void readMonth(String city, Game g) {
        for (View v : SectorView.all(g)) if (v.drawn() && v.form() == Form.MONEY) readMoneyView(city, g, v);
    }

    /** Recheck the money arms of sections 2 and 6 on the actual month, not just the fixture's final state. */
    static void readMoneyView(String city, Game g, View v) {
        MoneyReads r = MONEY_READS.computeIfAbsent(city, k -> new MoneyReads());
        r.views++;
        SectorFlow.Flow flow = SectorFlow.of(g, v.sector());
        boolean shortfall = flow.inputsMoney() > flow.revenueMoney() + SectorView.CENT, negative = false;
        if (shortfall) r.shortfalls++;
        double fed = 0, took = 0, added = 0;
        for (Feed f : v.feeds()) for (Part p : f.parts()) {
            fed += f.moneyOf(p);
            negative |= v.feedDrawn(f, p) < 0;
        }
        for (Product p : v.products()) for (Part t : p.takers()) {
            took += p.moneyOf(t);
            negative |= v.takerDrawn(p, t) < 0;
        }
        if (negative) r.negative++;
        String at = who(v) + " m" + g.getMonth();
        if (Math.abs(fed - flow.inputsMoney()) > SectorView.CENT || Math.abs(took - flow.revenueMoney()) > SectorView.CENT)
            r.bad.append(" ").append(at).append(": parts differ from the flow;");
        for (Added a : v.added()) added += a.amount();
        if (Math.abs(added - (flow.revenueMoney() - flow.inputsMoney())) > SectorView.CENT)
            r.bad.append(" ").append(at).append(": added rows differ from revenue less inputs;");
        for (Works w : v.works()) {
            double in = v.worksIn(w), out = v.worksOut(w);
            for (Band b : v.closing()) if (b.works() == w && b.kind() == Band.Kind.ADDED) {
                if (b.in()) in += b.amount(); else out += b.amount();
            }
            if (Math.abs(in - out) > SectorView.CENT)
                r.bad.append(String.format(" %s, %s: %,.5f in, %,.5f out;", at, w.name(), in, out));
        }
        if (!v.foot().isEmpty()) r.bad.append(" ").append(at).append(": ").append(v.foot()).append(';');
        if (shortfall || negative) for (int i = 0; i < LAYOUTS.length; i++)
            scaleOf(g, v, LAYOUTS[i][0], LAYOUTS[i][1], i, r.scale);
    }

    /** A returned payment on a side with units, offset on the other side: total inputs and income rows stay fixed. */
    static void negativePartFixture(City c) {
        Game g = c.game();
        for (Origin returnedFrom : List.of(Origin.HOME, Origin.WORLD)) {
            for (View v : views(c)) {
                if (!v.drawn() || v.form() != Form.MONEY) continue;
                for (Feed f : v.feeds()) {
                    boolean homePart = returnedFrom == Origin.HOME;
                    if (f.good() == null || of(f.parts(), returnedFrom) <= SectorView.UNIT) continue;
                    Sector.Split split = v.sector().statement().bought.get(f.good());
                    if (split == null || split.total() <= SectorView.CENT) continue;
                    double home = split.atHome, world = split.abroad, total = split.total();
                    if ((homePart ? home : world) < 0) continue;
                    double inputs = SectorFlow.of(g, v.sector()).inputsMoney();
                    try {
                        if (homePart) {
                            split.atHome = -Math.max(1, 2 * SectorView.CENT);
                            split.abroad = total - split.atHome;
                        } else {
                            split.abroad = -Math.max(1, 2 * SectorView.CENT);
                            split.atHome = total - split.abroad;
                        }
                        View changed = SectorView.of(g, v.sector());
                        Feed returned = changed.feed(f.good());
                        boolean negative = returned != null && returned.parts().stream()
                                .anyMatch(p -> p.origin() == returnedFrom && changed.feedDrawn(returned, p) < 0);
                        report(c.name() + ": a returned " + (homePart ? "home" : "foreign") + " payment causes a negative part with the input total unchanged", negative
                                && Math.abs(split.total() - total) <= SectorView.CENT
                                && Math.abs(SectorFlow.of(g, v.sector()).inputsMoney() - inputs) <= SectorView.CENT, who(v) + ", " + f.name());
                        readMoneyView(c.name(), g, changed);
                    } finally {
                        split.atHome = home;
                        split.abroad = world;
                    }
                    return;
                }
            }
        }
        report(c.name() + ": the negative-part fixture has an input with home or world units", false, "none");
    }

    static void moneyFootsToTheBooks(List<City> cities) {
        section(6, "the money form foots to the books: feeds, takers, added value, and the books' gap to the record");
        for (City c : cities) {
            cityNow = c.name();
            negativePartFixture(c);
            MoneyReads read = MONEY_READS.get(c.name());
            report(c.name() + ": observed money views balance their works, parts, added rows and foot() (" + read.views
                    + " views, " + read.shortfalls + " shortfalls, " + read.negative + " negative-part views)",
                    read.views > 0 && read.negative > 0 && (!YOUNG.equals(c.name()) || read.shortfalls > 0) && read.bad.length() == 0, why(read.bad));
            Scale laid = read.scale;
            report(c.name() + ": shortfall and negative-part pictures keep their scale, endpoints, stacks, figures and frame at all three sizes",
                    laid.ribbons > 0 && laid.empty.length() + laid.size.length() + laid.loose.length() + laid.scaled.length()
                            + laid.stacked.length() + laid.nodes.length() + laid.hair.length() + laid.label.length() + laid.off.length() + laid.slot.length() == 0,
                    laid.empty + " " + laid.size + laid.loose + laid.scaled + laid.stacked + laid.nodes + laid.hair + laid.label + laid.off + laid.slot);
            Game g = c.game();
            SectorBooks books = g.getSectorBooks();
            int moneyViews = 0, rows = 0, gaps = 0;
            StringBuilder feedWhy = new StringBuilder(), takerWhy = new StringBuilder(), addedWhy = new StringBuilder(),
                    sumWhy = new StringBuilder(), gapWhy = new StringBuilder();
            List<String> gapLines = new ArrayList<>();
            for (View v : views(c)) {
                Sector s = v.sector();
                String key = s.key();
                SectorFlow.Flow flow = SectorFlow.of(g, s);

                // THE BOOKS' GAP: the books' sales less the record's, by good, recomputed from the trades (every view, goods or money).
                Map<Good, Double> sales = new EnumMap<>(Good.class);
                for (GoodsMarket m : g.getMarkets().all()) for (Trade t : m.getTrades()) if (key.equals(t.seller())) sales.merge(t.good(), t.value(), Double::sum);
                Map<Good, Double> gap = new EnumMap<>(Good.class);
                if (flow.counted()) {
                    Set<Good> sold = new LinkedHashSet<>();
                    for (SectorFlow.Out o : flow.outputs()) {
                        if (o.good() == null) continue;
                        sold.add(o.good());
                        if (!o.good().traded()) continue;
                        double d = o.money() - sales.getOrDefault(o.good(), 0.0);
                        if (Math.abs(d) > SectorView.CENT) gap.put(o.good(), d);
                    }
                    for (Map.Entry<Good, Double> e : sales.entrySet()) {
                        if (!sold.contains(e.getKey()) && e.getValue() > SectorView.CENT) gap.put(e.getKey(), -e.getValue());
                    }
                }
                Map<Good, Double> shown = v.booksGap();
                boolean same = shown.keySet().equals(gap.keySet());
                if (same) for (Map.Entry<Good, Double> e : gap.entrySet()) same &= Math.abs(e.getValue() - shown.get(e.getKey())) <= SectorView.CENT;
                if (!same) gapWhy.append(String.format(" %s: booksGap() %s, the books less the record %s;", key, shown, gap));
                gaps += gap.size();
                for (Map.Entry<Good, Double> e : gap.entrySet()) gapLines.add(String.format("%s, %s: %,.3f", key, e.getKey().label(), e.getValue()));

                if (v.form() != Form.MONEY) continue;
                moneyViews++;

                double fed = 0, took = 0;
                for (Feed f : v.feeds()) for (Part p : f.parts()) fed += f.moneyOf(p);
                for (Product pr : v.products()) for (Part p : pr.takers()) took += pr.moneyOf(p);
                if (Math.abs(fed - flow.inputsMoney()) > SectorView.CENT) feedWhy.append(String.format(" %s: %,.5f in the parts, %,.5f in the books;", key, fed, flow.inputsMoney()));
                if (Math.abs(took - flow.revenueMoney()) > SectorView.CENT) takerWhy.append(String.format(" %s: %,.5f in the parts, %,.5f in the books;", key, took, flow.revenueMoney()));

                SectorBooks.SectorMonth now = books.get(s), then = books.previous(s);
                if (now.isEmpty()) {
                    if (!v.added().isEmpty()) addedWhy.append(" ").append(key).append(" has added rows and no month struck;");
                    continue;
                }
                SectorStatements.Table income = SectorStatements.income(s.statementFormat(), now, then, books.debt(key));
                double sum = 0;
                if (v.added().isEmpty()) addedWhy.append(" ").append(key).append(" has a month struck and no added rows;");
                for (Added a : v.added()) {
                    rows++;
                    SectorStatements.Row r = income.row(a.id());
                    if (r == null) {
                        addedWhy.append(" ").append(key).append(": row ").append(a.id()).append(" is not in the income statement;");
                        continue;
                    }
                    // ...a cost is positive and the profit as it stands: the statement's rows are revenue less costs, so a line is negated.
                    double want = SectorStatements.PROFIT.equals(a.id()) ? r.now() : -r.now();
                    if (Math.abs(a.amount() - want) > SectorView.CENT) {
                        addedWhy.append(String.format(" %s, %s: %,.5f against the statement's %,.5f;", key, a.id(), a.amount(), want));
                    }
                    sum += a.amount();
                }
                double lessInputs = flow.revenueMoney() - flow.inputsMoney();
                if (!v.added().isEmpty() && Math.abs(sum - lessInputs) > SectorView.CENT) {
                    sumWhy.append(String.format(" %s: rows %,.5f, revenue less inputs %,.5f;", key, sum, lessInputs));
                }
            }
            report(String.format("%s: each of %d money views' feeds, in their parts' money, sum to SectorFlow's inputsMoney(), within a cent", c.name(), moneyViews),
                    feedWhy.length() == 0, why(feedWhy));
            report(c.name() + ": ...and the takers' to its revenueMoney()", takerWhy.length() == 0, why(takerWhy));
            report(String.format("%s: each of %d added value rows is the income statement's row of its id, a cost negated", c.name(), rows),
                    addedWhy.length() == 0, why(addedWhy));
            report(c.name() + ": ...and the rows sum to the revenue less the inputs, within a cent", sumWhy.length() == 0, why(sumWhy));
            report(c.name() + ": booksGap() is the books' sales less the trade record's, good by good, where a month is counted", gapWhy.length() == 0, why(gapWhy));
            note(c.name() + ": goods the books and the record disagree on (named, not mended)", gaps + "");
            for (int i = 0; i < Math.min(gapLines.size(), 12); i++) out.println("      " + gapLines.get(i));
        }
    }

    /* ============================ 5. the picture is to scale ============================ */

    /** The slack a laid-out pixel is held to (IndustryViewCheck's). */
    static final double TOL = IndustryViewCheck.PX;

    /** The layouts each drawn view is laid out at, { width, height }: the card at the 1,389 x 868 window, Wide's, and the pane's camera at 200% (its width and its height times the zoom). */
    static final double[][] LAYOUTS = {
            { IndustryViewCheck.FRAME_WIDTH, IndustryPicture.HEIGHT },
            { SankeyPane.WIDE, IndustryPicture.HEIGHT },
            { 2 * IndustryViewCheck.FRAME_WIDTH, 2 * IndustryPicture.HEIGHT } };

    /** What section 5 found on one city: counts, and for each law the faults it broke. */
    static final class Scale {
        final int[] pictures = new int[LAYOUTS.length];
        int views, ribbons, places, thin, labels, thinLabels, hairlines;
        final StringBuilder empty = new StringBuilder(), size = new StringBuilder(), loose = new StringBuilder(), scaled = new StringBuilder(),
                stacked = new StringBuilder(), nodes = new StringBuilder(), hair = new StringBuilder(), label = new StringBuilder(),
                off = new StringBuilder(), slot = new StringBuilder();
    }

    static void toScale(List<City> cities) {
        section(5, "the picture is to scale: ribbons leave and reach places' edges, each is its flow times the scale (MIN_PX at the least), sides stack, nothing off the frame");
        for (City c : cities) {
            cityNow = c.name();
            Game g = c.game();
            Scale s = new Scale();
            for (View v : views(c)) {
                if (!v.drawn()) continue;
                s.views++;
                for (int i = 0; i < LAYOUTS.length; i++) scaleOf(g, v, LAYOUTS[i][0], LAYOUTS[i][1], i, s);
            }
            StringBuilder counts = new StringBuilder();
            for (int i = 0; i < LAYOUTS.length; i++) {
                counts.append(String.format("%s%d at %.0f x %.0f", i == 0 ? "" : ", ", s.pictures[i], LAYOUTS[i][0], LAYOUTS[i][1]));
            }
            note(c.name() + ": drawn views, and the pictures laid out", s.views + " views; " + counts);
            note(c.name() + ": ribbons, places, and ribbons drawn at Sankey.MIN_PX (all layouts)", s.ribbons + " ribbons, " + s.places + " places, " + s.thin + " at MIN_PX");
            boolean laidOut = s.views > 0;
            for (int n : s.pictures) laidOut &= n == s.views;
            report(c.name() + ": every drawn view draws a picture at each of the three layouts", laidOut && s.empty.length() == 0, s.empty.toString());
            report(c.name() + ": ...each at the width asked, and the height asked or taller (the picture may be taller, never shorter)", s.size.length() == 0, s.size.toString());
            report(c.name() + ": every ribbon leaves its flow's place at the place's right edge and reaches the next's left, inside the place's height, to a px",
                    s.loose.length() == 0 && s.ribbons > 0, s.loose.toString());
            report(c.name() + ": ...each ribbon is its flow's drawn() times the scale, a flow under Sankey.MIN_PX at that scale drawn at MIN_PX, as thick at both ends",
                    s.scaled.length() == 0, s.scaled.toString());
            report(c.name() + ": each place's ribbons on each side stack from its top to that side's height at the scale, to a px", s.stacked.length() == 0 && s.places > 0, s.stacked.toString());
            report(c.name() + ": ...and the place is as tall as its taller side, or its least (IndustryPicture.LEAST_NODE, ON_SITE_NODE)", s.nodes.length() == 0, s.nodes.toString());
            report(c.name() + ": a ribbon drawn at MIN_PX keeps its figure: the foot's hairlines are the flows' own, and the places' words their flows' sum (" + s.hairlines
                    + " hairlines, " + s.thinLabels + " of " + s.labels + " labels on a place with one)", s.hair.length() == 0 && s.label.length() == 0 && s.thin > 0 && s.thinLabels > 0,
                    s.hair + " " + s.label);
            report(c.name() + ": nothing off the frame: places, ribbons, boxes, lines, marks, roofs and words inside the width and the picture's own height", s.off.length() == 0, s.off.toString());
            report(c.name() + ": ...and every line of words is no wider than its slot", s.slot.length() == 0, s.slot.toString());
        }
    }

    /** One view laid out at a width and a height, held to the picture's scale and its frame (the faults go in `s`). */
    static void scaleOf(Game g, View v, double w, double h, int layout, Scale s) {
        String at = String.format("%s at %.0f x %.0f", who(v), w, h);
        Picture p = SectorPicture.picture(g, v, w, h);
        List<SectorPicture.Flow> flows = SectorPicture.flows(v);
        if (p.empty() || !(p.scale() > 0)) {
            s.empty.append(" ").append(at).append(" (scale ").append(p.scale()).append(");");
            return;
        }
        s.pictures[layout]++;
        double k = p.scale();
        if (Math.abs(p.width() - w) > TOL || p.height() < h - TOL) s.size.append(String.format(" %s: %.1f x %.1f;", at, p.width(), p.height()));
        if (p.ribbons().size() != flows.size()) {
            s.loose.append(String.format(" %s: %d ribbons for %d flows;", at, p.ribbons().size(), flows.size()));
            return;
        }

        // The ribbons, one for each flow in the flow's order (the layout's own): each at its two places.
        Map<String, List<Ribbon>> leaving = new HashMap<>(), arriving = new HashMap<>();
        Map<String, double[]> sides = new HashMap<>();
        List<Double> thinAmounts = new ArrayList<>();
        List<String> thinFigures = new ArrayList<>();
        Set<String> thinPlaces = new LinkedHashSet<>();
        for (int i = 0; i < flows.size(); i++) {
            SectorPicture.Flow f = flows.get(i);
            Ribbon r = p.ribbons().get(i);
            Place from = p.place(f.from()), to = p.place(f.to());
            if (from == null || to == null) {
                s.loose.append(String.format(" %s: %s to %s has no place;", at, f.from(), f.to()));
                continue;
            }
            s.ribbons++;
            boolean ends = Math.abs(r.x1() - from.right()) <= TOL && r.a0() >= from.y() - TOL && r.a1() <= from.y() + from.h() + TOL
                    && Math.abs(r.x2() - to.x()) <= TOL && r.b0() >= to.y() - TOL && r.b1() <= to.y() + to.h() + TOL && r.x2() > r.x1();
            if (!ends) {
                s.loose.append(String.format(" %s: %s to %s, %.2f,%.2f-%.2f to %.2f,%.2f-%.2f, places at %.2f,%.2f+%.2f and %.2f,%.2f+%.2f;", at, f.from(), f.to(),
                        r.x1(), r.a0(), r.a1(), r.x2(), r.b0(), r.b1(), from.right(), from.y(), from.h(), to.x(), to.y(), to.h()));
            }
            double want = Math.max(f.drawn() * k, Sankey.MIN_PX);
            boolean thin = f.drawn() * k < Sankey.MIN_PX;
            if (Math.abs(r.height() - want) > TOL * Math.max(1, want) || Math.abs((r.b1() - r.b0()) - r.height()) > TOL) {
                s.scaled.append(String.format(" %s: %s to %s is %.4f px (%.4f at the far end), %.6f x %.6g is %.4f;", at, f.from(), f.to(), r.height(), r.b1() - r.b0(),
                        f.drawn(), k, want));
            }
            if (thin) {
                s.thin++;
                thinPlaces.add(f.from());
                thinPlaces.add(f.to());
                thinAmounts.add(f.drawn());
                thinFigures.add(thinFigure(v, f));
            }
            leaving.computeIfAbsent(f.from(), x -> new ArrayList<>()).add(r);
            arriving.computeIfAbsent(f.to(), x -> new ArrayList<>()).add(r);
            sides.computeIfAbsent(f.to(), x -> new double[2])[0] += want;
            sides.computeIfAbsent(f.from(), x -> new double[2])[1] += want;
        }

        // Each place: its ribbons stacked from its top on each side, to that side's height, and the place as tall as the taller.
        for (Place q : p.places()) {
            s.places++;
            double[] side = sides.getOrDefault(q.key(), new double[2]);
            stacked(at, q, leaving.getOrDefault(q.key(), List.of()), true, side[1], s.stacked);
            stacked(at, q, arriving.getOrDefault(q.key(), List.of()), false, side[0], s.stacked);
            double most = Math.max(side[0], side[1]);
            boolean least = Math.abs(q.h() - IndustryPicture.LEAST_NODE) <= TOL || Math.abs(q.h() - IndustryPicture.ON_SITE_NODE) <= TOL;
            if (!(Math.abs(q.h() - most) <= TOL || (q.h() > most && least))) {
                s.nodes.append(String.format(" %s: %s is %.4f px tall, its sides %.4f in and %.4f out;", at, q.key(), q.h(), side[0], side[1]));
            }
        }

        // The figure of a ribbon drawn at MIN_PX is the flow's, not its pixels': the foot's hairlines, and the words of the places it joins.
        List<SectorPicture.Hairline> hairs = SectorPicture.hairlines(v, p);
        s.hairlines += hairs.size();
        List<Double> had = new ArrayList<>();
        List<String> figures = new ArrayList<>();
        for (SectorPicture.Hairline hl : hairs) {
            had.add(hl.amount());
            figures.add(hl.figure());
        }
        Collections.sort(had);
        Collections.sort(thinAmounts);
        Collections.sort(figures);
        Collections.sort(thinFigures);
        boolean same = had.size() == thinAmounts.size() && figures.equals(thinFigures);
        for (int i = 0; same && i < had.size(); i++) same = Math.abs(had.get(i) - thinAmounts.get(i)) <= 1e-9 * Math.max(1, thinAmounts.get(i));
        if (!same) s.hair.append(String.format(" %s: %d hairlines %s %s, the %d flows under MIN_PX %s %s;", at, had.size(), had, figures, thinAmounts.size(), thinAmounts, thinFigures));
        List<String> texts = p.texts();
        for (Place q : p.places()) {
            boolean taker = q.key().startsWith("taker:"), source = q.key().startsWith("source:");
            if (!taker && !source) continue;
            double drawn = 0, money = 0;
            for (SectorPicture.Flow f : flows) {
                if (taker ? f.to().equals(q.key()) : f.from().equals(q.key())) {
                    drawn += f.drawn();
                    money += f.money();
                }
            }
            boolean closing = q.key().equals("source:" + SectorPicture.GAIN) || q.key().equals("source:" + SectorPicture.ADDED) || q.key().equals("taker:" + SectorPicture.SHORT);
            boolean has = thinPlaces.contains(q.key());
            s.labels++;
            if (has) s.thinLabels++;
            String fig = SectorPicture.fit(SectorPicture.measure(v, drawn), Face.MONO, 11, SectorPicture.FIGURE_SLOT);
            if (taker && !texts.contains(fig)) s.label.append(String.format(" %s: %s says no \"%s\";", at, q.key(), fig));
            String dollars = IndustryView.money(money);
            if (!closing && money > 0 && texts.stream().noneMatch(t -> t.endsWith(" \u00b7 " + dollars))) {
                s.label.append(String.format(" %s: %s says no \"%s\";", at, q.key(), dollars));
            }
        }

        // Nothing off the frame, and every line of words in the room it is given.
        double fw = p.width(), fh = p.height();
        for (Place q : p.places()) if (!IndustryViewCheck.inside(q.x(), q.y(), q.right(), q.y() + q.h(), fw, fh)) s.off.append(String.format(" %s: place %s at %.1f,%.1f %.1f x %.1f;", at, q.key(), q.x(), q.y(), q.w(), q.h()));
        for (Ribbon r : p.ribbons()) {
            if (!IndustryViewCheck.inside(Math.min(r.x1(), r.x2()), Math.min(r.a0(), r.b0()), Math.max(r.x1(), r.x2()), Math.max(r.a1(), r.b1()), fw, fh)) s.off.append(" ").append(at).append(": a ribbon;");
        }
        for (Box b : p.boxes()) {
            if (!IndustryViewCheck.inside(b.x(), b.y(), b.x() + b.w(), b.y() + b.h(), fw, fh)) s.off.append(String.format(" %s: a box at %.1f,%.1f %.1f x %.1f;", at, b.x(), b.y(), b.w(), b.h()));
        }
        for (RefineryView.Line l : p.lines()) {
            if (!IndustryViewCheck.inside(Math.min(l.x1(), l.x2()), Math.min(l.y1(), l.y2()), Math.max(l.x1(), l.x2()), Math.max(l.y1(), l.y2()), fw, fh)) s.off.append(" ").append(at).append(": a line;");
        }
        for (IndustryPicture.Mark m : p.marks()) {
            if (!IndustryViewCheck.inside(m.x(), m.y(), m.x() + m.size(), m.y() + m.size(), fw, fh)) s.off.append(" ").append(at).append(": an icon;");
        }
        for (RefineryView.Outline o : p.outlines()) {
            String[] n = o.path().replaceAll("[MLQCZ]", " ").trim().split("\\s+");
            for (int i = 0; i + 1 < n.length; i += 2) {
                double x = Double.parseDouble(n[i]), y = Double.parseDouble(n[i + 1]);
                if (!IndustryViewCheck.inside(x, y, x, y, fw, fh)) {
                    s.off.append(" ").append(at).append(": its roof;");
                    break;
                }
            }
        }
        for (Words x : p.words()) {
            double left = x.align() == RefineryView.Align.START ? x.x() : x.align() == RefineryView.Align.END ? x.x() - x.slot() : x.x() - x.slot() / 2;
            if (!(x.slot() > 0) || !IndustryViewCheck.inside(left, x.y() - x.size(), left + x.slot(), x.y() + 3, fw, fh)) {
                s.off.append(String.format(" %s: \"%s\" at %.1f,%.1f in %.1f;", at, x.line(), x.x(), x.y(), x.slot()));
            }
            if (IndustryPicture.widthOf(x) > x.slot() + TOL) s.slot.append(String.format(" %s: \"%s\" %.1f px wide in %.1f;", at, x.line(), IndustryPicture.widthOf(x), x.slot()));
        }
    }

    /** A thin flow's figure as the foot says it: the flow's own, never its pixels'. */
    static String thinFigure(View v, SectorPicture.Flow f) {
        return v.form() == Form.GOODS ? (f.good() != null ? SectorPicture.qty(f.good(), f.units()) : SectorPicture.tonnesWords(f.drawn())) : IndustryView.money(f.drawn());
    }

    /** A place's ribbons on one side, in the order they stack: each starts where the last ended, the first at the place's top, the whole as tall as `height`. */
    static void stacked(String at, Place q, List<Ribbon> side, boolean leaving, double height, StringBuilder why) {
        List<Ribbon> sorted = new ArrayList<>(side);
        sorted.sort(Comparator.comparingDouble(r -> leaving ? r.a0() : r.b0()));
        double next = q.y();
        for (Ribbon r : sorted) {
            double a = leaving ? r.a0() : r.b0(), b = leaving ? r.a1() : r.b1();
            if (Math.abs(a - next) > TOL) {
                why.append(String.format(" %s: %s's ribbons %s start at %.4f where the last ended at %.4f;", at, q.key(), leaving ? "out" : "in", a, next));
                return;
            }
            next = b;
        }
        if (Math.abs(next - q.y() - height) > TOL) {
            why.append(String.format(" %s: %s's ribbons %s stack %.4f px, its flows' %.4f;", at, q.key(), leaving ? "out" : "in", next - q.y(), height));
        }
    }

    /* ============================ 7. after a load ============================ */

    /** The slot each city is saved to, in the scratch folder of its own GameFiles (never one of the player's). */
    static final int SLOT = 7;

    /** The one line the money form says after a load (SectorView.View.notice()), as the brief's words have it. */
    static final String NOTICE = "Who sold and who bought shows once a month has run: these are the books' figures.";

    /** What section 7 found on one city. */
    static final class Loaded {
        int covered, money, goods, drawn, homeParts, split, serviceRows, works, added, held, pictures;
        final StringBuilder state = new StringBuilder(), notice = new StringBuilder(), feeds = new StringBuilder(), products = new StringBuilder(),
                kinds = new StringBuilder(), rows = new StringBuilder(), tank = new StringBuilder(), party = new StringBuilder(), empty = new StringBuilder(),
                picture = new StringBuilder(), totals = new StringBuilder(), words = new StringBuilder(), foot = new StringBuilder();
    }

    static void afterALoad(List<City> cities) {
        section(7, "after a load: the money form is drawn from the books with one line saying so, the goods form says a month must run");
        for (City c : cities) {
            cityNow = c.name();
            Game g = c.game();
            boolean ran = g.hasMonthRun();
            quietly(() -> g.saveGame(SLOT));
            Game twin = new Game(g.getGameFiles());
            quietly(() -> twin.loadGameSave(SLOT));
            String failure = twin.getLoadFailure();
            report(c.name() + ": the fixture: the city has run a month, its loaded twin has not (hasMonthRun()), and the load did not fail",
                    ran && !twin.hasMonthRun() && (failure == null || failure.isEmpty()), "original " + ran + ", twin " + twin.hasMonthRun() + ", load failure " + failure);
            Map<String, View> loaded = new LinkedHashMap<>();
            for (View t : SectorView.all(twin)) loaded.put(who(t), t);
            Loaded s = new Loaded();
            for (View v : views(c)) {
                View t = loaded.get(who(v));
                if (t == null) {
                    s.state.append(" ").append(who(v)).append(" is not covered in the twin;");
                    continue;
                }
                s.covered++;
                if (v.form() == Form.MONEY) s.money++; else s.goods++;
                if (v.drawn()) s.drawn++;
                loadedSector(g, twin, v, t, s);
            }
            if (loaded.size() != views(c).size()) s.state.append(" the twin covers ").append(loaded.size()).append(" sectors, the city ").append(views(c).size()).append(";");
            note(c.name() + ": sectors covered; money views, goods views, drawn", s.covered + "; " + s.money + ", " + s.goods + ", " + s.drawn);
            note(c.name() + ": compared in the money form: works, added rows, tank rows, a good's home parts, rows with no good, pictures",
                    s.works + ", " + s.added + ", " + s.held + ", " + s.homeParts + ", " + s.serviceRows + ", " + s.pictures);
            report(c.name() + ": the twin covers the same sectors, in the same form, with the same standing and on site, and not counted", s.state.length() == 0 && s.covered > 0, s.state.toString());
            report(c.name() + ": a money view is drawn after a load, its notice() the one line, and the original's none", s.notice.length() == 0 && s.money > 0, s.notice.toString());
            report(c.name() + ": ...with the same feeds, by good and name, with the same money and money abroad, within a cent", s.feeds.length() == 0, s.feeds.toString());
            report(c.name() + ": ...the same products, by good and name, with the same money and money abroad, within a cent", s.products.length() == 0, s.products.toString());
            report(c.name() + ": ...the same works, the same added rows and the same tank", s.kinds.length() == 0 && s.rows.length() == 0 && s.tank.length() == 0, s.kinds + " " + s.rows + " " + s.tank);
            report(c.name() + ": ...and the twin's home parts of a good, feeds and takers, carry no party (the split by seller is the record's, not saved); a row with no good keeps its parties (its own name's)",
                    s.party.length() == 0 && s.homeParts > 0 && s.split > 0, s.party.toString() + " (the city has " + s.split + " parts with a seller or a buyer)");
            report(c.name() + ": a goods view is not drawn after a load, its picture empty and its words say a month must run", s.empty.length() == 0 && s.goods > 0, s.empty.toString());
            report(c.name() + ": the twin's money picture has the original's works places", s.picture.length() == 0 && s.pictures > 0, s.picture.toString());
            report(c.name() + ": ...and the same total on each side of each works (in the picture's measure)", s.totals.length() == 0, s.totals.toString());
            report(c.name() + ": ...the same head and sub words, and its foot's lines carry the notice (the original's do not)", s.words.length() == 0 && s.foot.length() == 0, s.words + " " + s.foot);
        }
    }

    /** One covered sector, the original's view and the loaded twin's. */
    static void loadedSector(Game g, Game twin, View v, View t, Loaded s) {
        String key = who(v);
        if (v.form() != t.form() || v.standing() != t.standing() || v.onSite() != t.onSite() || t.counted()) {
            s.state.append(String.format(" %s: form %s/%s, standing %d/%d, on site %d/%d, twin counted %s;", key, v.form(), t.form(), v.standing(), t.standing(),
                    v.onSite(), t.onSite(), t.counted()));
        }
        if (v.form() == Form.GOODS) {
            // In goods nothing is drawn (the month's rows are not saved) and the card says a month must run; a sector with nothing standing says so, as it did.
            if (t.standing() <= 0) return;
            Picture none = SectorPicture.picture(twin, t, IndustryViewCheck.FRAME_WIDTH, IndustryPicture.HEIGHT);
            if (t.drawn() || !none.empty() || !SectorPicture.emptyWords(t).contains("once a month has run")) {
                s.empty.append(String.format(" %s: drawn %s, picture empty %s, says \"%s\";", key, t.drawn(), none.empty(), SectorPicture.emptyWords(t)));
            }
            return;
        }
        if (!v.drawn()) {
            // Nothing standing in the city: nothing to draw in the twin either, and no notice.
            if (t.drawn() || t.notice() != null) s.notice.append(" ").append(key).append(" is not drawn in the city and is in the twin;");
            return;
        }
        if (!t.drawn() || !NOTICE.equals(t.notice()) || v.notice() != null) {
            s.notice.append(String.format(" %s: twin drawn %s, notice \"%s\", the city's \"%s\";", key, t.drawn(), t.notice(), v.notice()));
        }
        // The feeds and the products, by good and name.
        sameRows(key, "feed", v.feeds(), t.feeds(), s.feeds, f -> (f.good() == null ? "service" : f.good().name()) + "|" + f.name(),
                (a, b) -> near(a.money(), b.money()) && near(a.moneyAbroad(), b.moneyAbroad()), f -> String.format("%.5f, %.5f abroad", f.money(), f.moneyAbroad()));
        sameRows(key, "product", v.products(), t.products(), s.products, p -> (p.good() == null ? "work" : p.good().name()) + "|" + p.name(),
                (a, b) -> near(a.money(), b.money()) && near(a.moneyAbroad(), b.moneyAbroad()), p -> String.format("%.5f, %.5f abroad", p.money(), p.moneyAbroad()));
        // ...the fixture: the city has the split by seller the twin lacks.
        for (Feed f : v.feeds()) if (f.good() != null) for (Part q : f.parts()) if (q.origin() == Origin.HOME && q.party() != null) s.split++;
        for (Product p : v.products()) if (p.good() != null) for (Part q : p.takers()) if (q.origin() == Origin.HOME && q.party() != null) s.split++;
        // A good's home parts carry no party in the twin (the split by seller is the trade record's, which is not saved); a row with no good
        // takes its party from its own name (Freight's bills, the households, the city), so its parts are the city's.
        for (Feed f : t.feeds()) {
            if (f.good() == null) continue;
            for (Part q : f.parts()) {
                if (q.origin() != Origin.HOME) continue;
                s.homeParts++;
                if (q.party() != null) s.party.append(" ").append(key).append(" feed ").append(f.name()).append(" has a part from ").append(q.party()).append(";");
            }
        }
        for (Product p : t.products()) {
            if (p.good() == null) continue;
            for (Part q : p.takers()) {
                if (q.origin() != Origin.HOME) continue;
                s.homeParts++;
                if (q.party() != null) s.party.append(" ").append(key).append(" product ").append(p.name()).append(" has a part to ").append(q.party()).append(";");
            }
        }
        List<Feed> serviceFeeds = v.feeds().stream().filter(f -> f.good() == null).toList(), twinFeeds = t.feeds().stream().filter(f -> f.good() == null).toList();
        List<Product> serviceProducts = v.products().stream().filter(p -> p.good() == null).toList(), twinProducts = t.products().stream().filter(p -> p.good() == null).toList();
        s.serviceRows += serviceFeeds.size() + serviceProducts.size();
        sameRows(key, "service feed's parts", serviceFeeds, twinFeeds, s.party, f -> f.name(), (a, b) -> partsWords(a.parts()).equals(partsWords(b.parts())), f -> partsWords(f.parts()).toString());
        sameRows(key, "service product's parts", serviceProducts, twinProducts, s.party, p -> p.name(), (a, b) -> partsWords(a.takers()).equals(partsWords(b.takers())), p -> partsWords(p.takers()).toString());
        // The works, the added value's rows, the tank.
        if (v.works().size() != t.works().size()) s.kinds.append(String.format(" %s: %d kinds, the twin's %d;", key, v.works().size(), t.works().size()));
        for (int i = 0; i < Math.min(v.works().size(), t.works().size()); i++) {
            Works a = v.works().get(i), b = t.works().get(i);
            s.works++;
            boolean same = Objects.equals(a.template() == null ? null : a.template().getId(), b.template() == null ? null : b.template().getId()) && a.standing() == b.standing()
                    && a.onSite() == b.onSite() && Math.abs(a.run() - b.run()) <= 1e-9 && Objects.equals(a.binds(), b.binds()) && a.uses().equals(b.uses()) && a.makes().equals(b.makes());
            if (!same) s.kinds.append(String.format(" %s: %s run %.6f standing %d on site %d binds %s uses %s makes %s, the twin's run %.6f standing %d on site %d binds %s uses %s makes %s;", key,
                    a.name(), a.run(), a.standing(), a.onSite(), a.binds(), a.uses(), a.makes(), b.run(), b.standing(), b.onSite(), b.binds(), b.uses(), b.makes()));
        }
        if (v.added().size() != t.added().size()) s.rows.append(String.format(" %s: %d added rows, the twin's %d;", key, v.added().size(), t.added().size()));
        for (int i = 0; i < Math.min(v.added().size(), t.added().size()); i++) {
            Added a = v.added().get(i), b = t.added().get(i);
            s.added++;
            if (!a.id().equals(b.id()) || !a.label().equals(b.label()) || !near(a.amount(), b.amount())) {
                s.rows.append(String.format(" %s: row %s %s %.5f, the twin's %s %s %.5f;", key, a.id(), a.label(), a.amount(), b.id(), b.label(), b.amount()));
            }
        }
        if (v.tank().held().size() != t.tank().held().size()) s.tank.append(String.format(" %s: %d goods held, the twin's %d;", key, v.tank().held().size(), t.tank().held().size()));
        for (int i = 0; i < Math.min(v.tank().held().size(), t.tank().held().size()); i++) {
            SectorView.Held a = v.tank().held().get(i), b = t.tank().held().get(i);
            s.held++;
            if (a.good() != b.good() || Math.abs(a.units() - b.units()) > 1e-6 * Math.max(1, Math.abs(a.units())) || !near(a.money(), b.money())) {
                s.tank.append(String.format(" %s: holds %s %.6f ($%.5f), the twin's %s %.6f ($%.5f);", key, a.good(), a.units(), a.money(), b.good(), b.units(), b.money()));
            }
        }

        // The pictures: the same works places, the same total on each side of each works, the same words over them, and the notice in the foot.
        Picture po = SectorPicture.picture(g, v, IndustryViewCheck.FRAME_WIDTH, IndustryPicture.HEIGHT), pt = SectorPicture.picture(twin, t, IndustryViewCheck.FRAME_WIDTH, IndustryPicture.HEIGHT);
        s.pictures++;
        if (po.empty() || pt.empty()) {
            s.picture.append(" ").append(key).append(": picture empty, the city's ").append(po.empty()).append(", the twin's ").append(pt.empty()).append(";");
        } else {
            Set<String> a = worksPlaces(po), b = worksPlaces(pt);
            if (!a.equals(b)) s.picture.append(" ").append(key).append(": works places ").append(a).append(", the twin's ").append(b).append(";");
            Map<String, double[]> x = worksTotals(v), y = worksTotals(t);
            for (String place : x.keySet()) {
                double[] u = x.get(place), w = y.getOrDefault(place, new double[2]);
                if (!near(u[0], w[0]) || !near(u[1], w[1])) s.totals.append(String.format(" %s: %s takes %.5f and gives %.5f, the twin's %.5f and %.5f;", key, place, u[0], u[1], w[0], w[1]));
            }
        }
        if (!SectorPicture.headWords(v).equals(SectorPicture.headWords(t)) || !SectorPicture.subWords(v).equals(SectorPicture.subWords(t))) {
            s.words.append(String.format(" %s: \"%s\" and \"%s\", the twin's \"%s\" and \"%s\";", key, SectorPicture.headWords(v), SectorPicture.subWords(v),
                    SectorPicture.headWords(t), SectorPicture.subWords(t)));
        }
        List<String> footT = SectorPicture.footWords(t, pt), footV = SectorPicture.footWords(v, po);
        if (!footT.contains(NOTICE) || footV.contains(NOTICE)) s.foot.append(String.format(" %s: the twin's foot %s, the city's %s;", key, footT, footV));
    }

    /** Two lists of rows matched by a key, each of one's has its pair in the other, and the pair agrees. */
    static <T> void sameRows(String sector, String what, List<T> a, List<T> b, StringBuilder why, java.util.function.Function<T, String> key,
                             java.util.function.BiPredicate<T, T> same, java.util.function.Function<T, String> show) {
        Map<String, T> by = new LinkedHashMap<>();
        for (T t : b) if (by.put(key.apply(t), t) != null) why.append(" ").append(sector).append(": two ").append(what).append("s of the twin are ").append(key.apply(t)).append(";");
        Set<String> seen = new LinkedHashSet<>();
        for (T t : a) {
            String k = key.apply(t);
            if (!seen.add(k)) why.append(" ").append(sector).append(": two ").append(what).append("s are ").append(k).append(";");
            T other = by.get(k);
            if (other == null) why.append(" ").append(sector).append(": ").append(what).append(" ").append(k).append(" is not in the twin;");
            else if (!same.test(t, other)) why.append(" ").append(sector).append(": ").append(what).append(" ").append(k).append(" ").append(show.apply(t)).append(", the twin's ").append(show.apply(other)).append(";");
        }
        for (String k : by.keySet()) if (!seen.contains(k)) why.append(" ").append(sector).append(": ").append(what).append(" ").append(k).append(" is only in the twin;");
    }

    /** A list of parts in words, in an order that does not matter: "HOME|Freight|1.20000". */
    static List<String> partsWords(List<Part> parts) {
        List<String> out = new ArrayList<>();
        for (Part p : parts) out.add(String.format("%s|%s|%.4f", p.origin(), p.party(), p.units()));
        Collections.sort(out);
        return out;
    }

    /** Within a cent, thousands. */
    static boolean near(double a, double b) {
        return Math.abs(fin(a) - fin(b)) <= SectorView.CENT;
    }

    /** The keys of the works a picture stands. */
    static Set<String> worksPlaces(Picture p) {
        Set<String> out = new java.util.TreeSet<>();
        for (Place q : p.places()) if (q.key().startsWith("works:")) out.add(q.key());
        return out;
    }

    /** What the flows drawn put into and take out of each works: key to { in, out }, in the picture's measure. */
    static Map<String, double[]> worksTotals(View v) {
        Map<String, double[]> out = new java.util.TreeMap<>();
        for (SectorPicture.Flow f : SectorPicture.flows(v)) {
            if (f.to().startsWith("works:")) out.computeIfAbsent(f.to(), k -> new double[2])[0] += f.drawn();
            if (f.from().startsWith("works:")) out.computeIfAbsent(f.from(), k -> new double[2])[1] += f.drawn();
        }
        return out;
    }

    /* ============================ 8. the pane ============================ */

    /** The page a business's picture is first on: SectorScreen.SECTOR_PAGES is { "The month", "The books", "Investors" } and monthPage() puts the "picture" scope on it (first, but under the homes card on Real Estate's, REU1), so it is the first of KeptBench.sectorPages(). */
    static final int MONTH_PAGE = 0;

    /** The factor the wheel zooms the pane by in section 8, and the pixels the camera is then panned by. */
    static final double WHEEL = 2.5, PAN_X = 37, PAN_Y = 21;

    static void thePane(List<City> cities) throws Exception {
        section(8, "the pane: the same SectorPane across the clock's redraw, first on The month, its scroll and its camera held, Fit back to 100%");
        String down = KeptCheck.startJavaFx();
        if (down != null) {
            note("section 8 skipped: the JavaFX toolkit cannot start here (" + down + "); the pane needs it to be laid out", "");
            return;
        }
        String month = KeptBench.sectorPages().get(MONTH_PAGE);
        assertTrue("the first of KeptBench.sectorPages() is The month (" + month + ")", "The month".equals(month));
        for (City c : cities) {
            cityNow = c.name();
            Game g = c.game();
            KeptBench bench = fx(() -> new KeptBench(g));
            if (c.name().equals(YOUNG)) {
                // The fiat sectors need their hands and their wires every month the pane plays, as young() gave them.
                MaterialsCheck.handWorkers(g);
                SubstationCheck.peakWires(g);
                KeptCheck.afterMonth = () -> {
                    MaterialsCheck.handWorkers(g);
                    SubstationCheck.peakWires(g);
                };
            }
            try {
                for (Form form : Form.values()) {
                    View v = busiest(g, views(c), form);
                    assertTrue(c.name() + ": a " + form.name().toLowerCase(Locale.ROOT) + " sector is drawn with a month struck (the fixture)", v != null);
                    if (v == null) continue;
                    onePane(c, g, bench, v, month);
                }
            } finally {
                KeptCheck.afterMonth = null;
            }
        }
    }

    /** The drawn sector of a form with the most to show, by what its takers took in the view's measure; one whose books have a month struck, so its page draws the picture. */
    static View busiest(Game g, List<View> views, Form form) {
        View best = null;
        double most = -1;
        for (View v : views) {
            if (v.form() != form || !v.drawn() || g.getSectorBooks().get(v.sector()).isEmpty()) continue;
            double total = 0;
            for (Product p : v.products()) for (Part q : p.takers()) total += v.takerDrawn(p, q);
            if (total > most) {
                most = total;
                best = v;
            }
        }
        return best;
    }

    /** The pane of the first SectorPane on the page, or null. */
    static Pane firstPane(KeptBench bench) {
        List<Pane> on = bench.sectorPanes();
        return on.isEmpty() ? null : on.get(0);
    }

    /** One business's The month page on the bench, the pane held to what the screen promises. */
    static void onePane(City c, Game g, KeptBench bench, View v, String monthPage) throws Exception {
        String key = who(v), name = v.sector().label();
        String what = c.name() + ": " + name + " (" + v.form().name().toLowerCase(Locale.ROOT) + ")";
        KeptBench.Page page = fx(() -> bench.sectors(name + "'s " + monthPage, key, monthPage, false));
        double total = 0;
        for (Product p : v.products()) for (Part q : p.takers()) total += v.takerDrawn(p, q);
        note(what + ": drawn, with a total of", String.format("%.3f %s, %d feeds, %d products, %d works", total, v.form() == Form.GOODS ? "t" : "thousand", v.feeds().size(), v.products().size(), v.works().size()));

        // The same pane across the clock's redraw, nothing painted on a month its view did not move.
        int was = KeptCheck.fails, ran = KeptCheck.checks;
        KeptCheck.picturesKept(g, bench, page, what + ", " + monthPage + ": the picture", KeptBench::sectorPanes, true);
        absorb(KeptCheck.checks - ran, KeptCheck.fails - was);

        // R3b-R: the native money choice can be Real Estate, whose homes lead the picture (REU1).
        boolean homesBefore = Sectors.REAL_ESTATE.equals(key) && v.form() == Form.MONEY;
        KeptCheck.arrive(bench, page);
        Object[] first = fx(() -> {
            bench.settle();
            List<Pane> panes = bench.sectorPanes();
            Pane pane = panes.isEmpty() ? null : panes.get(0);
            if (pane == null) return new Object[] { panes.size(), false, null, null, false };
            javafx.scene.Parent card = pane.getParent();
            javafx.scene.Parent pageBox = card == null ? null : card.getParent();
            int at = homesBefore ? 1 : 0;
            boolean pictureInPlace = pageBox instanceof VBox box && box.getChildren().size() > at && box.getChildren().get(at) == card;
            boolean homesFirst = pageBox instanceof VBox box && !box.getChildren().isEmpty()
                    && KeptBench.nodesUnder(box.getChildren().get(0)).stream()
                            .anyMatch(node -> node instanceof javafx.scene.control.Labeled label && "THE HOMES".equals(label.getText()));
            return new Object[] { panes.size(), pictureInPlace, KeptBench.sectorPainted(pane), KeptBench.sectorView(pane), homesFirst };
        });
        IndustryPicture.Picture painted = (IndustryPicture.Picture) first[2];
        double[] view = (double[]) first[3];
        assertTrue(what + ": one pane on the page (" + first[0] + ")", (int) first[0] == 1);
        if (homesBefore) {
            assertTrue(what + ": ...its homes card the first child under the page", (boolean) first[4]);
            assertTrue(what + ": ...its money picture the second child, after the homes", (boolean) first[1]);
        } else {
            assertTrue(what + ": ...its card the first child under the page", (boolean) first[1]);
        }
        report(what + ": ...and the pane holds the painted picture, not empty, as wide as its view", painted != null && !painted.empty() && view != null && Math.abs(painted.width() - view[0]) <= .5,
                painted == null ? "nothing painted" : String.format("%d ribbons, %.1f wide in a view %s", painted.ribbons().size(), painted.width(), view == null ? "?" : view[0] + " x " + view[1]));

        // The scroll is held across a month's redraw.
        Object[] scroll = fx(() -> {
            bench.home(page);
            bench.drawKept(page);
            bench.passes();
            bench.settle();
            ScrollPane sp = bench.pageScroller();
            if (sp == null) return null;
            double room = sp.getContent().getLayoutBounds().getHeight() - sp.getViewportBounds().getHeight();
            sp.setVvalue(.6);
            bench.passes();
            double put = sp.getVvalue();
            Pane before = firstPane(bench);
            KeptCheck.month(g);
            bench.drawKept(page);
            bench.passes();
            // The scroller keeps the pixel it is at when the content grows or shrinks, so its fraction may move: a reset would be 0.
            return new Object[] { room, put, bench.pageScroller() == sp && sp.getVvalue() > 0, sp.getVvalue(), before != null && firstPane(bench) == before };
        });
        assertTrue(what + ": the page has its scroller", scroll != null);
        if (scroll != null) {
            note(what + ": scroll", String.format("%.0f px to scroll, put at %.2f, at %.2f after a month", (double) scroll[0], (double) scroll[1], (double) scroll[3]));
            report(what + ": the scroll stays where it was put across a month's redraw", (boolean) scroll[2] && (double) scroll[0] > 0 && (double) scroll[1] > .1,
                    String.format("%.0f px to scroll, put %.2f, then %.2f", (double) scroll[0], (double) scroll[1], (double) scroll[3]));
            assertTrue(what + ": ...and the same SectorPane is handed back", (boolean) scroll[4]);
        }

        // The camera does not move: zoomed at the wheel and panned, a month's redraw leaves it, the pane, and the view's size as they were.
        KeptCheck.arrive(bench, page);
        Object[] cam = fx(() -> {
            Pane pane = firstPane(bench);
            double[] at = KeptBench.sectorView(pane);
            KeptBench.sectorWheel(pane, at[0] * .3, at[1] * .5, WHEEL);
            SankeyPane.Camera camera = bench.sectorCamera();
            camera.set(camera.zoom(), camera.x() + PAN_X, camera.y() + PAN_Y);
            bench.drawKept(page);
            bench.passes();
            String put = camera.toString();
            double zoom = camera.zoom();
            double[] viewPut = KeptBench.sectorView(pane);
            IndustryPicture.Picture zoomed = KeptBench.sectorPainted(pane);
            KeptCheck.month(g);
            bench.drawKept(page);
            bench.passes();
            String after = camera.toString();
            double[] viewAfter = KeptBench.sectorView(pane);
            boolean same = firstPane(bench) == pane;
            IndustryPicture.Picture later = KeptBench.sectorPainted(firstPane(bench));
            camera.fit();
            bench.drawKept(page);
            bench.passes();
            IndustryPicture.Picture fit = KeptBench.sectorPainted(firstPane(bench));
            double[] viewFit = KeptBench.sectorView(firstPane(bench));
            return new Object[] { put, after, same, viewPut, viewAfter, zoom, zoomed, later, camera.toString(), fit, viewFit, camera.zoom() };
        });
        double[] viewPut = (double[]) cam[3], viewAfter = (double[]) cam[4], viewFit = (double[]) cam[10];
        IndustryPicture.Picture zoomed = (IndustryPicture.Picture) cam[6], later = (IndustryPicture.Picture) cam[7], fit = (IndustryPicture.Picture) cam[9];
        note(what + ": camera", "put " + cam[0] + ", " + cam[1] + " after a month, " + cam[8] + " after Fit");
        report(what + ": a wheel turn zooms the pane (" + WHEEL + "x) and its picture is laid out at the view's width times the zoom",
                Math.abs((double) cam[5] - WHEEL) <= 1e-9 && zoomed != null && Math.abs(zoomed.width() - viewPut[0] * WHEEL) <= .5 && zoomed.height() >= viewPut[1] * WHEEL - TOL,
                String.format("zoom %.3f, %.1f x %.1f painted in a view %.1f x %.1f", (double) cam[5], zoomed == null ? 0 : zoomed.width(), zoomed == null ? 0 : zoomed.height(), viewPut[0], viewPut[1]));
        assertTrue(what + ": the camera does not move across the clock's redraw", cam[0].equals(cam[1]));
        assertTrue(what + ": ...the same pane node is handed back", (boolean) cam[2]);
        report(what + ": ...and the view is the size it was, {width, height}", Arrays.equals(viewPut, viewAfter), Arrays.toString(viewPut) + " then " + Arrays.toString(viewAfter));
        report(what + ": ...and what it holds after the month is the zoomed picture, laid out at the view's width times the zoom",
                later != null && Math.abs(later.width() - viewAfter[0] * (double) cam[5]) <= .5,
                later == null ? "nothing painted" : String.format("%.1f wide in a view %.1f at %.2fx", later.width(), viewAfter[0], (double) cam[5]));
        report(what + ": Fit returns the camera to 100% at the top left, the picture painted at the view's width", (double) cam[11] == 1 && cam[8].toString().startsWith("100% at (0.0, 0.0)")
                && fit != null && viewFit != null && Math.abs(fit.width() - viewFit[0]) <= .5, cam[8] + ", " + (fit == null ? "nothing painted" : fit.width() + " wide in " + Arrays.toString(viewFit)));
    }

    /** The assertions a section borrowed from KeptCheck made: they count in this one's table and its failures in this run's. */
    static void absorb(int ran, int failed) {
        int[] n = COUNTS.computeIfAbsent(section + " " + cityNow, k -> new int[2]);
        n[0] += ran - failed;
        n[1] += failed;
        fails += failed;
    }

    /* ===== THE WHOLE CHAIN'S PICTURE (UX26; ChainPictureCheck's until SCT1, 2026-12-12) =====
       The whole chain's picture held to the sale record and every sector's own View: a plausible diagram can omit a trade,
       inflate a hairline or carry books' money as a sale record. Its towns are played, the big city this harness's own; an
       explicitly built chain causes the positive path's trades.
       WHY here (SCT1): ChainPictureCheck founded the 1900 city and played it to month 2406 in a JVM of its own, as this harness
       plays its big city to BIG_MONTHS and one more, about 150 s of the gate box's time each. Its sections read this harness's
       big city now, every assertion as it was but its section 5's premise (idleSectorsDrawNothing()); its young town and its
       steel town are its own, as they were. */

    /** The whole chain's picture, section 9 (above); ui.ChainPaneCheck reports through its check(). */
    public static final class ChainPicture {
        private ChainPicture() { }

        static final List<ChainView.Chain> loadedPictures = new ArrayList<>();

        /** One of the chain picture's assertions, in its own words and counted with this harness's. */
        public static void check(String label, boolean ok, Object detail) {
            out.println(label + " " + (ok ? "OK" : "FAIL") + (detail == null ? "" : " (" + detail + ")"));
            count(ok);
        }

        static boolean cent(double a, double b) { return Math.abs(a - b) <= Sankey.Unit.MONEY.tolerance; }
        static void silently(Runnable action) { PrintStream before = System.out; System.setOut(quiet); try { action.run(); } finally { System.setOut(before); } }

        /** Section 9: the young town and the steel town its own, and `big`, the big city this harness played (null under --young). */
        static void sections(Game big) {
            section(9, "the whole chain's picture: every fill one edge, every sector closing, every works its own View's (UX26)");
            try {
                Game young;
                System.setOut(quiet);
                try {
                    resetProbe();
                    GameFiles files = GameFiles.scratch("chain-picture-young");
                    FILES.add(files);
                    young = LongPlaytest.probeTodayCity(files, null);
                    LongPlaytest.probePlay(young, young.getMonth() + 3);
                }
                finally { System.setOut(out); }
                refineryFixture(young);
                int idle = run("young town", young);
                check("5. fixture: the young town has sectors with nothing, no works, capacity, stock, trade or named money", idle > 0, idle + " sectors");
                if (big != null) run("big city", big);
                Game steel = steelCity();
                run("active steel and cars", steel);
                String fx = FollowBench.startJavaFx();
                check("6–7. JavaFX starts", fx == null, fx);
                if (fx == null) {
                    ChainPaneCheck.run(young);
                    if (big != null) ChainPaneCheck.run(big);
                    ChainPaneCheck.run(steel);
                    if (big != null) ChainPaneCheck.stocksWithoutWorks(big);
                    for (ChainView.Chain c : loadedPictures) ChainPaneCheck.afterLoad(c);
                }
                returns();
            } catch (Throwable error) { error.printStackTrace(out); count(false); }
        }

        /** Each city must start the fixture player's advisor cadence at the same place as its standalone PagePictures run. */
        static void resetProbe() throws ReflectiveOperationException {
            java.lang.reflect.Field stop = LongPlaytest.class.getDeclaredField("probeStop");
            stop.setAccessible(true);
            stop.setInt(null, 0);
        }

        /** CarCheck's staffed town, then an explicit shop and works: imported steel feeds fabrication, its spare and the cars ship. */
        static Game steelCity() {
            GameFiles files = GameFiles.scratch("chain-picture-steel");
            FILES.add(files);
            Game g = new Game(files);
            silently(() -> {
                Founding defaults = Founding.defaults();
                g.newGame(Founding.custom(defaults.getCityName(), Founding.WEALTHY_CASH, defaults.getReserveUsd(), defaults.getMeanInflation()));
                g.getLandManager().setOwnedSqFt(400_000_000L);
                g.getBusinessInvestment().holdSector(Sectors.MANUFACTURING);
                g.getBusinessInvestment().holdSector(Sectors.AUTOMOTIVE);
                BuildingManager b = g.getBuildingManager();
                String[] town = {"House", "Convenience Store", "Small Grocery Store", "Paved Road", "Coal Power Plant", "Water Treatment Plant", "Construction Depot"};
                long[] counts = {900, 20, 6, 60, 1, 1, 4};
                for (int i = 0; i < town.length; i++)
                    check("positive chain fixture builds " + town[i], g.buildStack(b.getTemplateByName(town[i]), counts[i], true) == Game.BuildResult.SUCCESS, null);
                for (int i = 0; i < 24; i++) g.toggleNextMonth();
                for (String name : List.of("Fabrication Shop", "Vehicle Works"))
                    check("positive chain fixture stands " + name, g.buildStack(b.getTemplateByName(name), 1, true) == Game.BuildResult.SUCCESS, null);
                for (int i = 0; i < 4; i++) g.toggleNextMonth();
            });
            Sector.Output cars = g.getSectors().automotive().outputRow(Good.CARS);
            check("positive chain fixture's works actually make cars", cars != null && cars.produced + cars.exportBound > 0, null);
            return g;
        }

        /**
         * A sector with nothing - no works standing or building, no capacity or stock of any good, no trade, no named row of money
         * in or out (SectorFlow's; Business Services sells its services with no works of its own) - draws no edge; the sectors with
         * nothing, counted. WHY (SCT1): ChainPictureCheck 5 held one sector of one city to it, the played m2406 city's
         * retired Automotive, a premise of the played path that was red on main from 12-07 (the long fixture's works came back; its
         * fix CKP2 parked until after the launch). The law is every city's: each city's sectors with nothing are held to it, and the
         * young town, which lacks most sectors, has them (sections()).
         */
        static int idleSectorsDrawNothing(String name, Game g, ChainView.Chain c) {
            int idle = 0;
            boolean none = true;
            List<String> drawn = new ArrayList<>();
            for (Sector s : g.getSectors().all()) {
                String key = s.key();
                boolean nothing = g.getBuildingManager().getTemplates().stream().filter(t -> key.equals(t.getSector()))
                        .allMatch(t -> g.getBuildingManager().getQuantity(t.getId()) == 0)
                        && g.getBuildingManager().getUnderConstructionBySector(key) == 0;
                for (Good good : Good.values()) nothing &= s.getCapacity(good) == 0 && s.getStock(good) == 0;
                for (GoodsMarket market : g.getMarkets().all()) for (Trade t : market.getTrades())
                    nothing &= !key.equals(t.seller()) && !key.equals(t.buyer());
                var flow = SectorFlow.of(g, s);
                for (SectorFlow.Out row : flow.outputs()) nothing &= row.money() == 0;
                for (SectorFlow.In row : flow.inputs()) nothing &= row.money() == 0;
                if (!nothing) continue;
                idle++;
                boolean blank = c.edges().stream().noneMatch(e -> key.equals(e.from()) || key.equals(e.to()));
                if (!blank) drawn.add(key);
                none &= blank;
            }
            check("5. in the " + name + " every sector with nothing (no works, capacity, stock, trade or named money) draws no edge", none,
                    idle + " such sectors" + (drawn.isEmpty() ? "" : ", drawn: " + drawn));
            return idle;
        }

        record Pair(String from, String to, Good good) { }
        static String party(String raw, boolean seller) {
            if (Trade.WORLD.equals(raw)) return seller ? ChainView.BOUGHT : ChainView.SOLD;
            if (Trade.CITY.equals(raw)) return seller ? "city-supply" : Trade.CITY;
            if (Trade.HOUSEHOLDS.equals(raw)) return raw;
            if (Arrays.asList(Sectors.KEYS).contains(raw)) return raw;
            return seller ? ChainView.SOURCE : ChainView.UNKNOWN;
        }

        static int run(String name, Game game) {
            out.println("--- " + name + ", month " + game.getMonth() + " ---");
            long start = System.nanoTime();
            ChainView.Chain c = ChainView.picture(game);
            out.printf(Locale.ROOT, "picture model: %.3f ms; %d edges%n", (System.nanoTime() - start) / 1e6, c.edges().size());
            Map<Pair, double[]> expected = new LinkedHashMap<>();
            double imported = 0, exported = 0;
            int fills = 0;
            for (GoodsMarket market : game.getMarkets().all()) for (Trade trade : market.getTrades()) {
                double[] sum = expected.computeIfAbsent(new Pair(party(trade.seller(), true), party(trade.buyer(), false), trade.good()), key -> new double[2]);
                sum[0] += trade.units(); sum[1] += trade.value(); fills++;
                if (trade.isImport()) imported += trade.value();
                if (trade.isExport()) exported += trade.value();
            }
            Map<Pair, List<ChainView.Edge>> actual = new LinkedHashMap<>();
            for (ChainView.Edge edge : c.edges()) if (edge.kind() == ChainView.Kind.HOME || edge.kind() == ChainView.Kind.IMPORT || edge.kind() == ChainView.Kind.EXPORT)
                actual.computeIfAbsent(new Pair(edge.from(), edge.to(), edge.good()), key -> new ArrayList<>()).add(edge);
            boolean exact = expected.keySet().equals(actual.keySet());
            for (Map.Entry<Pair, double[]> e : expected.entrySet()) {
                List<ChainView.Edge> found = actual.getOrDefault(e.getKey(), List.of());
                exact &= found.size() == 1 && Math.abs(found.get(0).units() - e.getValue()[0]) <= 1 && cent(found.get(0).value(), e.getValue()[1]);
            }
            check("1. every fill belongs to exactly one edge, with its own units and price", exact && fills > 0, fills + " fills / " + expected.size() + " edges");
            named(game, c);
            Sankey sankey = ChainView.sankey(c);
            check("2. every sector closes and no link is refused", sankey.foot().isEmpty() && sankey.refused().isEmpty(), sankey.foot() + " " + sankey.refused());
            check("2. one link for every positive edge", sankey.links().size() == c.edges().stream().filter(e -> e.value() > 0).count(), sankey.links().size());
            double bought = c.edges().stream().filter(e -> ChainView.sectorNode(e.to()) && e.kind() != ChainView.Kind.ADDED).mapToDouble(ChainView.Edge::value).sum();
            check("3. imported, exported, balance and businesses' purchases foot to the record", cent(imported, c.figures().imported()) && cent(exported, c.figures().exported())
                    && cent(exported - imported, c.figures().balance()) && cent(bought, c.figures().bought()), imported + " / " + exported);
            check("3. abroad bars are the goods sale record's sums", cent(imported, sankey.out(ChainView.BOUGHT)) && cent(exported, sankey.in(ChainView.SOLD)), sankey.in(ChainView.SOLD));
            String measure = c.figures().measure();
            check("3. the two measures are named with their public getters", measure.contains("the sale record's measure") && measure.contains("Not the balance of payments")
                    && measure.contains(Formats.INSTANCE.sum(game.getForeignAccounts().getExports())) && measure.contains(Formats.INSTANCE.sum(game.getForeignAccounts().tradeImports())), measure.replace('\n', ' '));
            Set<String> keys = new HashSet<>(); boolean stages = true, structures = true;
            for (ChainView.Node node : c.nodes()) if (ChainView.sectorNode(node.key())) {
                keys.add(node.door()); Sector sector = game.getSectors().byKey(node.door());
                stages &= node.stage() == ChainView.stage(game, sector);
                SectorView.Structure structure = SectorView.structure(game, sector);
                structures &= node.tank().equals(structure.tank()) && node.works().size() == structure.works().stream().filter(SectorView.Works::built).count();
                int at = 0;
                for (SectorView.Works w : structure.works()) if (w.built()) {
                    ChainView.Block block = node.works().get(at++);
                    structures &= block.standing() == w.standing() && Double.compare(block.run(), w.run()) == 0 && block.binds() == (w.binds() != null);
                }
            }
            check("4. every sector stands exactly once on By stage's stage", stages && keys.size() == Sectors.KEYS.length, keys.size());
            check("4. every works' count, run, gate and tank is its own View's", structures, null);
            check("4. abroad stands before the ground; exports among final buyers", sankey.node(ChainView.BOUGHT).column() == 0 && sankey.node(ChainView.SOLD).column() == 5, null);
            for (ChainView.Node node : c.nodes()) {
                List<ChainView.Edge> own = c.edges().stream().filter(e -> e.from().equals(node.key()) || e.to().equals(node.key())).toList();
                check("5. through " + node.label() + " lights exactly its edges", own.equals(ChainView.through(c, node.key())), own.size());
            }
            check("5. Only abroad lights exactly import and export edges", ChainView.abroad(c).equals(c.edges().stream().filter(e -> e.kind() == ChainView.Kind.IMPORT || e.kind() == ChainView.Kind.EXPORT).toList()), null);
            int idle = idleSectorsDrawNothing(name, game, c);
            if (name.equals("active steel and cars")) {
                List<ChainView.Edge> path = ChainView.path(c, Good.STEEL);
                for (Pair pair : List.of(new Pair(ChainView.BOUGHT, Sectors.MANUFACTURING, Good.STEEL),
                        new Pair(Sectors.MANUFACTURING, Sectors.AUTOMOTIVE, Good.FABRICATED_STEEL),
                        new Pair(Sectors.MANUFACTURING, ChainView.SOLD, Good.FABRICATED_STEEL),
                        new Pair(Sectors.AUTOMOTIVE, Trade.HOUSEHOLDS, Good.CARS),
                        new Pair(Sectors.AUTOMOTIVE, ChainView.SOLD, Good.CARS))) {
                    boolean present = c.edges().stream().anyMatch(e -> e.from().equals(pair.from()) && e.to().equals(pair.to()) && e.good() == pair.good());
                    boolean lit = path.stream().anyMatch(e -> e.from().equals(pair.from()) && e.to().equals(pair.to()) && e.good() == pair.good());
                    check("5. steel's path lights this real fixture edge: " + pair, present && lit, null);
                }
            }
            widths(c, sankey);
            refinery(game);
            silently(() -> game.saveGame(10));
            Game loaded = new Game(game.getGameFiles()); silently(() -> loaded.loadGameSave(10));
            ChainView.Chain empty = ChainView.picture(loaded);
            loadedPictures.add(empty);
            check("8. a real scratch reload keeps structure but no record or ribbons", !loaded.hasMonthRun() && !empty.recorded() && empty.edges().isEmpty() && ChainView.sankey(empty).links().isEmpty()
                    && empty.nodes().stream().filter(n -> ChainView.sectorNode(n.key())).count() == Sectors.KEYS.length, loaded.getLoadFailure());
            silently(loaded::toggleNextMonth);
            check("8. one month after reload draws the record", ChainView.picture(loaded).recorded(), null);
            return idle;
        }

        static void named(Game g, ChainView.Chain c) {
            boolean exact = true; int named = 0;
            for (Sector s : g.getSectors().all()) for (SectorFlow.Out row : SectorFlow.of(g, s).outputs()) if (row.work()) {
                double value = c.edges().stream().filter(e -> e.good() == null && (e.from().equals(s.key()) || e.to().equals(s.key()))
                        && (e.name().equals(row.name()) || e.name().equals(row.name() + " (refund)")))
                        .mapToDouble(e -> e.from().equals(s.key()) ? e.value() : -e.value()).sum();
                exact &= cent(row.money(), value); named++;
            }
            check("1. every named output is its SectorFlow row's money", exact, named + " rows");
            boolean inputs = true; int bills = 0;
            for (Sector s : g.getSectors().all()) for (SectorFlow.In row : SectorFlow.of(g, s).inputs()) if (row.service()) {
                String name = row.name().equals(ham.citybuildersim.sectors.PortDivision.BILLED_AS) ? ham.citybuildersim.sectors.PortDivision.REVENUE_NAME
                        : row.name().equals(ham.citybuildersim.sectors.Haulage.BILLED_AS) || row.name().equals(FreightView.RAIL_BILLED_AS) ? row.name() + " billed"
                        : row.name() + " — no seller recorded";
                double value = c.edges().stream().filter(e -> e.good() == null && (e.name().equals(name) || e.name().equals(name + " (refund)")))
                        .mapToDouble(e -> e.to().equals(s.key()) ? e.value() : e.from().equals(s.key()) ? -e.value() : 0).sum();
                inputs &= cent(value, row.money()); bills++;
            }
            check("1. every named input is its buyer's bill, including unrecorded sellers", inputs, bills + " bills");
        }

        static void widths(ChainView.Chain c, Sankey s) {
            int last = Integer.MAX_VALUE;
            for (double zoom : new double[] {1, 2, 4}) {
                Sankey.Layout layout = s.layout(1300 * zoom, 650 * zoom);
                boolean widths = layout.ribbons().size() == s.links().size();
                for (Sankey.Ribbon ribbon : layout.ribbons()) {
                    double trueWidth = ribbon.link().amount() * layout.scale();
                    widths &= Math.abs(ribbon.thickness() - Math.max(Sankey.MIN_PX, trueWidth)) < 1e-6;
                    if (!ribbon.hairline()) widths &= cent(ribbon.thickness() / layout.scale(), ribbon.link().amount());
                }
                check("2,6. dollar widths, MIN_PX and falling hairline count at " + zoom, widths && layout.hairline().count() <= last, layout.hairline());
                check("6. foot uses this zoom's layout", ChainView.foot(layout, c).contains(layout.hairline().count() + " of the") && ChainView.foot(layout, c).contains(Formats.INSTANCE.sum(layout.hairline().sum())), null);
                last = layout.hairline().count();
            }
        }

        static void refinery(Game g) {
            RefineryView.View v = RefineryView.of(g); boolean exact = true; int conversion = 0;
            for (BuildingsTemplate t : g.getBuildingManager().getTemplatesBySector(Sectors.REFINING)) {
                if (ham.citybuildersim.sectors.Refining.isCrudeUnit(t)) exact &= Double.compare(RefineryView.runOf(v, t), v.rate()) == 0;
                else if (ham.citybuildersim.sectors.Refining.isConversionUnit(t)) for (RefineryView.Unit u : v.units()) if (u.kind() == t.refineryUnit()) {
                    conversion++; exact &= Double.compare(RefineryView.runOf(v, t), v.rate() * u.share()) == 0;
                }
            }
            check("4. refinery template run fractions are the View's rate and feed share", exact, conversion + " conversion templates");
        }

        /** A partial run is supplied explicitly: returning a raw rate or litres must fail even on a city with idle units. */
        static void refineryFixture(Game g) {
            int checked = 0;
            for (BuildingsTemplate t : g.getBuildingManager().getTemplatesBySector(Sectors.REFINING)) {
                if (!ham.citybuildersim.sectors.Refining.isConversionUnit(t)) continue;
                RefineryView.Unit unit = new RefineryView.Unit(t.refineryUnit(), 1, 0, 100, 30, .3, 0, 0, null);
                RefineryView.View v = new RefineryView.View(true, true, 1, .625, null, new double[0], List.of(), List.of(unit), List.of(), List.of(), List.of(), 0, 1, null);
                check("4. partial refinery fixture: template run is 18.75%, not litres or the crude rate", RefineryView.runOf(v, t) == .1875, t.getName());
                checked++;
            }
            check("4. partial refinery fixture contains conversion templates", checked > 0, checked);
        }

        static void returns() {
            Sankey.Builder ordinary = Sankey.builder(Sankey.Unit.MONEY).node(new Sankey.Node("a", "a", 1, "BUSINESS", Sankey.Icon.NONE, null, false))
                    .node(new Sankey.Node("b", "b", 0, "BUSINESS", Sankey.Icon.NONE, null, false));
            check("2. default builder still refuses a backward link", ordinary.flow("a", "b", 1).build().refused().size() == 1, null);
            check("2. returns are opt-in and retain the full value", ordinary.returns().flow("a", "b", 3).build().links().stream().anyMatch(l -> l.amount() == 3), null);
        }
    }
}
