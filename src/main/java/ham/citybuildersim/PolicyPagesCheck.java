package ham.citybuildersim;

import ham.citybuildersim.sectors.Retail;
import ham.citybuildersim.ui.FollowBench;
import ham.citybuildersim.ui.FrameBench;
import ham.citybuildersim.ui.MoneyBench;
import ham.citybuildersim.ui.Money;
import ham.citybuildersim.ui.Pieces;
import ham.citybuildersim.ui.PolicyBench;
import ham.citybuildersim.ui.PolicyBench.NeedView;
import ham.citybuildersim.ui.PolicyBench.TileView;

import java.io.OutputStream;
import java.io.PrintStream;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;

/**
 * The Policy tab holds in the window: every door lands where the thing is, every page fits, and the hub says what the model holds and
 * no other (ui/PolicyScreen, ui/PolicyBench).
 *
 * WHY (UX23, 2026-12-04). Policy's hub was four area cards and a list of flags, and Money and Zoning were two of six areas. UX23 draws it
 * again - what needs a decision, five areas as tiles, the latest three decisions - and moves what has moved (Money's Bank rules are
 * Credit's; the rest of Money and Zoning stay by their old doors until the batches that draw them elsewhere land). A door that lands on
 * the wrong page, a page wider than its sheet, a row whose figure is not the model's, a badge that counts the wrong needs: none of
 * them throws, and nothing else looks at them. Later slices of the batch redraw one Policy page each, and each adds a section here.
 *
 * WHAT THIS HAS TO PROVE, on the playtest's young town in the real window (ui.PolicyBench):
 *
 *   1. EVERY DOOR. Each of the five areas opens by its hub tile (pressed as a hand presses it) and by open(area, null), on its first
 *      page, with the path line Policy > the area (> the page) and its first crumb a way back to the hub; the hub's "Moved:" links
 *      open the old doors; every one of the (area, page) names Policy had before UX23 (TODAYS, the old doors' list) opened by
 *      open(area, page) lands on homeOf's area and page and draws: all where they were but Money's Bank rules, which land on Credit,
 *      and Money's three other pages and Zoning's two still draw by their old doors.
 *
 *   2. IT FITS. Every Policy page (the hub, each area's pages, each old door's) at 1920 x 1080 and at the laptop's 1536 x 864, in the
 *      young town and in the city of millions (MoneyPagesCheck's, once): nothing stands past the page's side, no label is cut short
 *      or lies over another (MoneyBench's own measure), and the page's scroll is at its top after a door, from a page scrolled down.
 *
 *   3. THE HUB. needs(): the crises before the rest, bad before amber; every row's figure is the getter's (the hunger rate for Food,
 *      the seniors for Pensions, the sectors shut out of borrowing for Credit's one row, the researchers at work for Research),
 *      CAUSED from both sides: the food row is a crisis with food help at nothing and the town hungry, amber as the town stands, and
 *      gone once the town is fed; one sector shut out of borrowing makes the row with figure 1, two make it 2, as ONE row, and none
 *      none. Each tile's badge is the number of needs naming its area, in the worst one's colour. tiles(): each headline figure is the
 *      getter's PolicyScreen's tile reads, and moves with it. The latest three decisions: after three are made through the tray's
 *      Apply, the hub's three are those, newest first, and the card's own three are the ones the log's policy kinds say; pressing
 *      one opens History with that month inside its chart's window.
 *
 * {@code -Dpolicy.only=1,3} runs the named sections alone.
 */
public class PolicyPagesCheck {

    static int fails = 0;
    static int asserted = 0;
    static PrintStream out = System.out;

    static void check(String label, boolean ok) { check(label, ok, ""); }

    static void check(String label, boolean ok, String detail) {
        asserted++;
        if (!ok) fails++;
        out.printf("  %-128s %s%s%n", label, ok ? "OK" : "FAIL", ok || detail.isEmpty() ? "" : "  " + detail);
    }

    /** The study's window and the laptop's (1920 x 1080 at Windows' 125%), in the toolkit's pixels. */
    static final double[][] WINDOWS = {{1920, 1080}, {1536, 864}};

    /** How many months the played town has had at the least, and at the most while a year of prices is still to come (PriceIndex.hasRate()). */
    static final int MONTHS = 14, MOST = 60;

    /** How many of a page's faults a failing line prints. */
    static final int SHOWN = 4;

    /** The areas Policy ends with, in order: the hub's tiles and the head's chips. */
    static final List<String> FIVE = List.of("Taxes", "Wages", "Credit", "Promises", "Research");

    /** The areas that have no tile and are reachable only by their old doors until the batches that draw them elsewhere land. */
    static final List<String> OLD_DOORS = List.of("Money", "Zoning");

    /** TODAY's doors: every (area, page) name Policy had before UX23 (pagesOf on main), a row an area, its name first - the old doors' list, kept as it was. */
    static final List<String[]> TODAYS = List.of(
            new String[] {"Taxes", "Everything", "Profit", "Sales", "Wage", "Property", "Fuel", "Port dues"},
            new String[] {"Wages", "The floor", "The ladder"},
            new String[] {"Money", "The policy rate", "The currency", "Currency reform", "Bank rules"},
            new String[] {"Promises", "Pensions", "Out of work", "Food", "Health", "Schools", "Subsidies"},
            new String[] {"Zoning", "The ground", "The forest law"},
            new String[] {"Research", "Overview", "Funding", "Found"});

    /** The one name that has moved: Money's Bank rules page, which is Credit's now. */
    static final String[] MOVED_FROM = {"Money", "Bank rules"}, MOVED_TO = {"Credit", "Bank rules"};

    /** What a shelf's price is multiplied by to price the town out of a basket (HungerCheck's), and the most months the town is then played to be fed again. */
    static final double PRICE_UP = 20;
    static final int MOST_MONTHS_FED = 8;

    /** How many months a sector shut out of borrowing is shut for in the fixture (a default's ban). */
    static final int BAN_MONTHS = 12;

    static Game g;
    static PolicyBench b;

    /** Whether the town on show is the city of millions, and not the young town. */
    static boolean grown = false;

    public static void main(String[] args) throws Exception {
        String cannot = FrameBench.startJavaFx();
        if (cannot != null) {
            out.println("PolicyPagesCheck: skipped, JavaFX cannot start here (" + cannot + ")");
            System.exit(0);
        }
        ham.citybuildersim.ui.RendererBench renderer = ham.citybuildersim.ui.RendererBench.watch();
        try {
            run();
        } catch (Throwable t) {
            t.printStackTrace(out);
            fails++;
        } finally {
            renderer.close();
        }
        renderer.report(out);
        check("Prism reports no renderer faults", renderer.faults() == 0);
        out.println(fails == 0 ? "PolicyPagesCheck: all OK (" + asserted + " assertions)" : "PolicyPagesCheck: " + fails + " FAILED (of " + asserted + " assertions)");
        System.exit(fails == 0 ? 0 : 1);
    }

    static boolean runs(int section) {
        String only = System.getProperty("policy.only", "");
        return only.isEmpty() || List.of(only.split(",")).contains(String.valueOf(section));
    }

    static void run() throws Exception {
        if (runs(1)) {
            young();
            doors();
        }
        if (runs(2)) {
            young();
            fits();
        }
        if (runs(3)) {
            young();
            hub();
        }
        if (b != null) {
            b.frame.shut();
            // This static fixture is finished: keeping it here pins its closed UI.
            b = null;
        }
        check("closed policy-page fixture windows release after their callers return", ham.citybuildersim.ui.RendererBench.closedFixtures(out));
    }

    /** The playtest's young town, this many months on, in a window of its own. */
    static void found(int months) throws Exception {
        if (b != null) b.frame.shut();
        GameFiles files = GameFiles.scratch("policypagescheck");
        GamePrefs prefs = GamePrefs.load(files);
        prefs.setFullScreen(false);
        prefs.setConstructionOpen(false);
        prefs.save(files);
        quietly(() -> {
            g = FollowBench.fx(() -> LongPlaytest.probeTodayCity(files, null));
            FollowBench.fx(() -> {
                LongPlaytest.probePlay(g, months);
                while (months >= MONTHS && !g.getPriceIndex().hasRate() && g.getMonth() < MOST) LongPlaytest.probePlay(g, g.getMonth() + 1);
                return null;
            });
            b = new PolicyBench(g);
        });
        grown = false;
    }

    /** The young town, founded again where there is none or it has grown. */
    static void young() throws Exception {
        if (b == null || grown) found(MONTHS);
        out.printf("the playtest's young town at month %d, %d people%n", g.getMonth(), (long) g.getCohorts().total());
    }

    interface Work { void run() throws Exception; }

    /** What the model prints while a month is played is kept out of the check's. */
    static void quietly(Work work) throws Exception {
        PrintStream real = System.out;
        System.setOut(new PrintStream(OutputStream.nullOutputStream()));
        try {
            work.run();
        } finally {
            System.setOut(real);
        }
    }

    static void month() throws Exception { quietly(() -> b.frame.month()); }

    /** The model changed by its own hand, and the page drawn. */
    static void change(Runnable r) throws Exception { b.frame.change(r); }

    /** Where Policy stands after a door is worked, or what the door threw. */
    static String land(Work door) throws Exception {
        try {
            door.run();
            return b.at();
        } catch (Exception e) {
            Throwable root = e;
            while (root.getCause() != null) root = root.getCause();
            return "threw " + root;
        }
    }

    static void section(int n, String title) {
        out.println("--- " + n + ". " + title + " ---");
    }

    /* ===== 1. every door ===== */

    static void doors() throws Exception {
        int was = asserted;
        section(1, "every door");
        check("the areas are " + FIVE + ", and Money and Zoning are the old doors with no tile",
                PolicyBench.areas().equals(FIVE) && PolicyBench.oldDoors().equals(OLD_DOORS), PolicyBench.areas() + " " + PolicyBench.oldDoors());
        b.openHub();
        check("the hub is on show", "hub".equals(b.at()), b.at());
        check("the hub has one tile for each of the five areas, in order, and none for Money or Zoning",
                b.tiles().stream().map(TileView::area).toList().equals(FIVE), b.tiles().stream().map(TileView::area).toList().toString());
        List<String> hubWords = b.words();
        check("...and each is drawn: its title is on the page", hubWords.containsAll(FIVE), hubWords.toString());

        for (String area : FIVE) {
            String first = PolicyBench.pagesOf(area).get(0);
            b.openHub();
            String byTile = land(() -> b.pressTile(area));
            check(area + ": its hub tile opens it on its first page (" + first + ")", (area + "/" + first).equals(byTile), byTile);
            List<String> crumbs = b.frame.crumbs();
            check(area + ": the path line is Policy > " + area + " (> the page where it is not the first of Taxes)", pathOk(crumbs, area, first), crumbs.toString());
            String back = land(() -> b.frame.crumb("Policy"));
            check(area + ": the path line's first crumb is the way back to the hub", "hub".equals(back) && b.frame.crumbs().equals(List.of("Policy")),
                    back + " " + b.frame.crumbs());
            String byOpen = land(() -> b.open(area, null));
            check(area + ": open(" + area + ", null) lands on the same first page", (area + "/" + first).equals(byOpen), byOpen);
            List<String> words = b.words();
            check(area + ": ...and its page is drawn", words.size() > 5, words.size() + " words");
        }

        b.openHub();
        String rate = land(() -> b.press("The dials ›"));
        check("the hub's \"Moved:\" link to the dials opens Money's first page by its old door", ("Money/" + TODAYS.get(2)[1]).equals(rate), rate);
        b.openHub();
        String zoning = land(() -> b.press("Zoning ›"));
        check("...and its link to zoning opens Zoning's first page by its old door", ("Zoning/" + TODAYS.get(4)[1]).equals(zoning), zoning);

        int doors = 0, old = 0;
        for (String[] row : TODAYS) {
            String area = row[0];
            for (int i = 1; i < row.length; i++) {
                String page = row[i];
                String[] home = PolicyBench.homeOf(area, page);
                boolean moved = area.equals(MOVED_FROM[0]) && page.equals(MOVED_FROM[1]);
                String expected = moved ? MOVED_TO[0] + "/" + MOVED_TO[1] : area + "/" + page;
                b.openHub();
                String landed = land(() -> b.open(area, page));
                List<String> words;
                try {
                    words = b.words();
                } catch (Exception e) {
                    words = List.of();
                }
                doors++;
                if (OLD_DOORS.contains(area) && !moved) old++;
                check(area + " > " + page + ": opens on " + expected + " (homeOf says " + home[0] + "/" + home[1] + ") and draws",
                        landed.equals(expected) && expected.equals(home[0] + "/" + home[1]) && words.size() > 5, landed + ", " + words.size() + " words");
            }
        }
        check("fixture: every name of today's doors was tried (" + doors + ") and Money's three other pages and Zoning's two are among them (" + old + ")",
                doors == 24 && old == 5, doors + " doors, " + old + " old");
        out.printf("  section 1: %d assertions%n", asserted - was);
    }

    /** The path line of an area: Policy, the area and, past the first page of Taxes, the page. */
    static boolean pathOk(List<String> crumbs, String area, String page) {
        return crumbs.size() >= 2 && crumbs.size() <= 3 && "Policy".equals(crumbs.get(0)) && area.equals(crumbs.get(1)) && (crumbs.size() == 2 || page.equals(crumbs.get(2)));
    }

    /* ===== 2. it fits ===== */

    /** Every Policy page the screen has: the hub (null, null), then each area's pages and each old door's. */
    static List<String[]> pages() {
        List<String[]> out = new ArrayList<>();
        out.add(new String[] {null, null});
        List<String> areas = new ArrayList<>(PolicyBench.areas());
        areas.addAll(PolicyBench.oldDoors());
        for (String area : areas) for (String page : PolicyBench.pagesOf(area)) out.add(new String[] {area, page});
        return out;
    }

    static String name(String[] page) { return page[0] == null ? "the hub" : page[0] + " > " + page[1]; }

    static void fits() throws Exception {
        int was = asserted;
        section(2, "it fits");
        List<String[]> pages = pages();
        List<String> known = new ArrayList<>();
        for (String[] page : pages) known.add(page[0] + "/" + page[1]);
        boolean everyOld = true;
        for (String[] row : TODAYS) {
            for (int i = 1; i < row.length; i++) {
                String[] home = PolicyBench.homeOf(row[0], row[i]);
                everyOld &= known.contains(home[0] + "/" + home[1]);
            }
        }
        check("fixture: " + pages.size() + " pages (the hub and each page of the five areas and the old doors), and every old name lands on one of them", everyOld);
        passOver("the young town", pages);
        b.openHub();
        check("what the fit is worth: the hub's words held to a letter's width are seen as cut", b.faultsNarrowed().stream().anyMatch(f -> f.startsWith("cut")));
        quietly(() -> b.frame.change(() -> {
            BuildingManager bm = g.getBuildingManager();
            for (BuildingsStacks stack : List.copyOf(bm.getStacksView())) bm.addStack(stack.getBuilding(), stack.getQuantity() * (MoneyPagesCheck.TIMES - 1), true);
        }));
        grown = true;
        month();
        out.printf("the city of millions at month %d: %,d people%n", g.getMonth(), (long) g.getCohorts().total());
        passOver("a city of millions", pages);
        out.printf("  section 2: %d assertions%n", asserted - was);
    }

    /** Every page at both window sizes, each opened by a door from a page scrolled down: its fit, and its scroll at the top. */
    static void passOver(String city, List<String[]> pages) throws Exception {
        int scrolled = 0;
        for (double[] w : WINDOWS) {
            b.frame.size(w[0], w[1]);
            out.printf("--- 2. every page at %.0f x %.0f, %s ---%n", w[0], w[1], city);
            for (String[] page : pages) {
                boolean away = scrollAway();
                if (away) scrolled++;
                if (page[0] == null) b.openHub();
                else b.open(page[0], page[1]);
                String at = page[0] == null ? "hub" : page[0] + "/" + page[1];
                String mode = b.frame.mode();
                List<String> f = b.faults();
                check(city + ", " + name(page) + ": on show (" + mode + "), nothing past its side, cut short or over other words",
                        at.equals(b.at()) && ("wide".equals(mode) || "panel".equals(mode)) && f.isEmpty(), b.at() + " " + f.size() + ": " + f.subList(0, Math.min(SHOWN, f.size())));
                double[] s = b.pageScroll();
                check(city + ", " + name(page) + ": its scroll is at its top after the door" + (away ? " (the page before was scrolled down)" : ""), s == null || s[0] < 1,
                        s == null ? "" : "at " + s[0] + " of " + s[1] + "; scrollers " + b.scrollers());
            }
        }
        check(city + ": fixture: pages were scrolled down before a door (" + scrolled + "), so the top is a door's doing", scrolled > 0);
    }

    /** The page on show scrolled half way down its run, where it has one; whether it stands off its top. */
    static boolean scrollAway() throws Exception {
        double[] s = b.pageScroll();
        if (s == null || s[1] <= 2) return false;
        b.pageScrollTo(s[1] / 2);
        double[] t = b.pageScroll();
        return t != null && t[0] > 1;
    }

    /* ===== 3. the hub ===== */

    /** What a tone sorts by in the hub's list: bad first, then amber, then the rest. */
    static int rank(String tone) {
        return MoneyBench.BAD.equals(tone) ? 0 : MoneyBench.WARN.equals(tone) ? 1 : 2;
    }

    static NeedView find(List<NeedView> needs, String area, String sentenceStarts) {
        for (NeedView n : needs) if (n.area().equals(area) && n.sentence().startsWith(sentenceStarts)) return n;
        return null;
    }

    /** How many of the sectors cannot borrow, as BusinessDebtManager says it. */
    static int shutOut() {
        BusinessDebtManager credit = g.getEconomyManager().getBusinessDebtManager();
        int n = 0;
        for (String sector : Sectors.KEYS) if (credit.isBorrowingBlocked(sector)) n++;
        return n;
    }

    static void hub() throws Exception {
        int was = asserted;
        section(3, "the hub");
        b.openHub();
        out.println("  as the town stands:");
        List<NeedView> needs = b.needs();
        for (NeedView n : needs) out.printf("    %s%s %s %s | %s -> %s%n", n.row() ? "ROW " : "line", n.tone(), n.figure(), n.sentence(), n.dial(), n.doorArea() + "/" + n.doorPage());
        order("as the town stands", needs);
        figures("as the town stands");
        tileFigures("as the town stands");
        badges("as the town stands");

        food();
        shutOutOfBorrowing();
        tilesMove();
        decisions();
        out.printf("  section 3: %d assertions%n", asserted - was);
    }

    /** The rows before the quiet line's, bad before amber before the rest: the screen's own sort, and bad rows before amber. */
    static void order(String state, List<NeedView> needs) {
        boolean sorted = true;
        for (int i = 1; i < needs.size(); i++) {
            NeedView a = needs.get(i - 1), c = needs.get(i);
            if (a.row() != c.row()) sorted &= a.row();
            else sorted &= rank(a.tone()) <= rank(c.tone());
        }
        boolean badFirst = true;
        for (int i = 0; i < needs.size(); i++) {
            for (int j = i + 1; j < needs.size(); j++) {
                boolean amberAbove = MoneyBench.WARN.equals(needs.get(i).tone());
                boolean badRowBelow = needs.get(j).row() && MoneyBench.BAD.equals(needs.get(j).tone());
                badFirst &= !(amberAbove && badRowBelow);
            }
        }
        check(state + ": the crises come before the quiet line's, each bad before amber before the rest, and no amber need stands above a bad row (" + needs.size() + " needs)",
                sorted && badFirst, needs.stream().map(n -> (n.row() ? "row " : "line ") + n.tone()).toList().toString());
    }

    /** Every figure the hub's rows say is what the getter says, called here; and the rows that the getters call for are there and no others. */
    static void figures(String state) throws Exception {
        List<NeedView> needs = b.needs();
        EconomyManager em = g.getEconomyManager();
        CityNeeds.Need food = CityNeeds.food(g);
        NeedView f = find(needs, "Promises", "ate less than a basket");
        check(state + ": the food row is there when CityNeeds.food says some go short (level " + food.level() + "), a crisis row from level 2, and not else",
                (f != null) == food.level() > 0 && (f == null || f.row() == food.level() >= 2), f == null ? "no row" : f.row() + " " + f.tone());
        if (f != null) {
            check(state + ": ...its figure is the hunger rate's, " + Pieces.smallShare(g.getHouseholdBalance().getHungerRate()),
                    f.figure().equals(Pieces.smallShare(g.getHouseholdBalance().getHungerRate())), f.figure());
        }
        NeedView p = find(needs, "Promises", "seniors");
        if (p != null) check(state + ": the pensions row's figure is the seniors, " + Money.people(em.getSeniors()), p.figure().equals(Money.people(em.getSeniors())), p.figure());
        else out.println("  (" + state + ": no pensions row)");
        ResearchView.Overview ov = ResearchView.overview(g);
        NeedView r = find(needs, "Research", "researchers, in any field");
        check(state + ": the research row is there when nobody is at work (" + Money.people(ov.working()) + " are), and not else", (r != null) == ov.working() < .5);
        if (r != null) check(state + ": ...its figure is the researchers at work, " + Money.people(ov.working()), r.figure().equals(Money.people(ov.working())), r.figure());
        List<NeedView> credit = needs.stream().filter(n -> n.area().equals("Credit")).toList();
        int shut = shutOut();
        check(state + ": the sectors that cannot borrow are ONE row with their count (" + shut + ") as its figure when any cannot, and no row else",
                credit.size() == (shut > 0 ? 1 : 0) && (shut == 0 || credit.get(0).figure().equals(String.valueOf(shut))), credit.toString());
        List<String> words = b.words();
        boolean drawn = true;
        for (NeedView n : needs) if (n.row()) drawn &= words.contains(n.sentence()) && words.contains(n.figure());
        check(state + ": every crisis row is drawn, its figure and its sentence on the page", drawn);
    }

    /** Each tile's headline figure is the getter's, called here, and drawn. */
    static void tileFigures(String state) throws Exception {
        List<TileView> tiles = b.tiles();
        String[] want = {
                Money.money(CityNeeds.taxRaised(g)),
                Money.moneyFull(g.getLabourMarket().cashMinimumWage()),
                Money.pct2(g.getBank().bindingMinimum()),
                Money.money(PolicyPreview.promises(g).total()),
                Money.people(ResearchView.overview(g).working())};
        String[] from = {"the tax the city raised", "the floor", "the binding minimum", "what the promises cost", "the researchers at work"};
        List<String> words = b.words();
        for (int i = 0; i < FIVE.size(); i++) {
            TileView t = tiles.get(i);
            check(state + ": the " + FIVE.get(i) + " tile's figure is " + from[i] + " as its getter says (" + want[i] + "), and drawn",
                    t.area().equals(FIVE.get(i)) && t.figure().equals(want[i]) && words.contains(want[i]), t.figure());
        }
    }

    /** Each tile's badge counts the needs that name its area, in the worst one's colour, and the page draws it. */
    static void badges(String state) throws Exception {
        List<NeedView> needs = b.needs();
        for (TileView t : b.tiles()) {
            List<NeedView> about = needs.stream().filter(n -> n.area().equals(t.area())).toList();
            String worst = about.stream().map(NeedView::tone).min(Comparator.comparingInt(PolicyPagesCheck::rank)).orElse(null);
            long rows = about.stream().filter(NeedView::row).count();
            check(state + ": the " + t.area() + " tile's badge is the number of needs naming it (" + about.size() + ", " + rows + " of them rows), in the worst one's colour",
                    t.badge() == about.size() && t.badge() >= rows && Objects.equals(t.badgeTone(), worst), t.badge() + " " + t.badgeTone() + " against " + about.size() + " " + worst);
            List<String> said = b.tileWords(t.area());
            check(state + ": ...and the tile says it", t.badge() == 0 || said.contains(String.valueOf(t.badge())), said.toString());
        }
    }

    /** FOOD, caused from both sides: the shelf's price multiplied and no food help (hungry), and the price back with all the help (fed). */
    static void food() throws Exception {
        out.println("  food:");
        Retail shop = g.getSectors().retail();
        TaxPolicy policy = g.getEconomyManager().getTaxPolicy();
        double price = shop.getStoreSellPrice();
        NeedView as = find(b.needs(), "Promises", "ate less than a basket");
        out.println("    as the town stands: " + (as == null ? "no food row" : (as.row() ? "a row " : "a line ") + as.figure()));
        change(() -> {
            policy.setFoodAssistance(0);
            shop.setStoreSellPrice(price * PRICE_UP);
        });
        month();
        month();
        CityNeeds.Need level = CityNeeds.food(g);
        check("fixture: food help is " + policy.getFoodAssistance() + " and the town goes hungry (" + Pieces.smallShare(g.getHouseholdBalance().getHungerRate()) + "), FOOD at level 2",
                policy.getFoodAssistance() == 0 && level.level() >= 2, level.level() + " " + level.reading());
        List<NeedView> needs = b.needs();
        NeedView hungry = find(needs, "Promises", "ate less than a basket");
        check("hungry with no food help: a food row, a crisis in red, on the hub", hungry != null && hungry.row() && MoneyBench.BAD.equals(hungry.tone()), String.valueOf(hungry));
        check("...its dial says the food help in force and opens Promises > Food", hungry != null && hungry.dial().equals("Food help 0%")
                && hungry.doorArea().equals("Promises") && "Food".equals(hungry.doorPage()), String.valueOf(hungry));
        order("hungry", needs);
        boolean bad = needs.stream().anyMatch(n -> MoneyBench.BAD.equals(n.tone())), amber = needs.stream().anyMatch(n -> MoneyBench.WARN.equals(n.tone()));
        check("fixture: a bad row and an amber need are both on the hub, so the order has something to order", bad && amber, needs.size() + " needs");
        figures("hungry");
        tileFigures("hungry");
        badges("hungry");
        String land = land(() -> b.press(hungry == null ? "Food help 0%" : hungry.dial()));
        check("...pressing the dial's button lands on Promises > Food", "Promises/Food".equals(land), land);
        b.openHub();

        change(() -> {
            shop.setStoreSellPrice(price);
            policy.setFoodAssistance(1);
        });
        int months = 0;
        while (months < MOST_MONTHS_FED && CityNeeds.food(g).level() > 0) {
            month();
            months++;
        }
        check("fixture: the shelf's price is back, food help is " + policy.getFoodAssistance() + " and nobody goes short (" + months + " months on): FOOD at level 0",
                policy.getFoodAssistance() == 1 && CityNeeds.food(g).level() == 0, String.valueOf(CityNeeds.food(g).level()));
        check("fed: the food row is gone from the hub", find(b.needs(), "Promises", "ate less than a basket") == null);
        figures("fed");
        badges("fed");
    }

    /** One sector shut out of borrowing makes the row with figure 1, two make it 2 as ONE row, none no row. */
    static void shutOutOfBorrowing() throws Exception {
        out.println("  the sectors that cannot borrow:");
        BusinessDebtManager credit = g.getEconomyManager().getBusinessDebtManager();
        Map<String, Integer> record = credit.getBlockedMonthsAll();
        Map<String, Integer> counts = credit.getRestructureCounts();
        check("fixture: no sector is shut out of borrowing, and the hub has no row for it", shutOut() == 0 && b.needs().stream().noneMatch(n -> n.area().equals("Credit")), String.valueOf(shutOut()));
        try {
            for (int shut = 1; shut <= 2; shut++) {
                Map<String, Integer> banned = new LinkedHashMap<>(record);
                for (int i = 0; i < shut; i++) banned.put(Sectors.KEYS[i], BAN_MONTHS);
                change(() -> credit.restoreCreditRecord(counts, banned));
                List<NeedView> needs = b.needs();
                List<NeedView> rows = needs.stream().filter(n -> n.area().equals("Credit")).toList();
                String state = shut + (shut == 1 ? " sector" : " sectors") + " shut out";
                check(state + ": the hub has ONE row for them, a crisis in red, with figure " + shut + " (the count BusinessDebtManager gives)",
                        shutOut() == shut && rows.size() == 1 && rows.get(0).row() && MoneyBench.BAD.equals(rows.get(0).tone()) && rows.get(0).figure().equals(String.valueOf(shutOut())),
                        shutOut() + " shut; " + rows);
                check(state + ": ...it says \"" + (shut == 1 ? "sector" : "sectors") + " cannot borrow\" and names each in its line",
                        rows.size() == 1 && rows.get(0).sentence().equals(shut == 1 ? "sector cannot borrow" : "sectors cannot borrow")
                                && rows.get(0).line().contains(Sectors.KEYS[shut - 1]), rows.toString());
                order(state, needs);
                figures(state);
                badges(state);
            }
        } finally {
            change(() -> credit.restoreCreditRecord(counts, record));
        }
        check("none shut out again: the row is gone and the Credit tile's badge with it", shutOut() == 0 && b.needs().stream().noneMatch(n -> n.area().equals("Credit"))
                && b.tiles().get(2).badge() == 0, String.valueOf(shutOut()));
        badges("none shut out");
    }

    /** The tiles' figures move with the getters: the floor moved by its setter and a promise by its, a month played. */
    static void tilesMove() throws Exception {
        out.println("  the tiles move with the model:");
        LabourMarket labour = g.getLabourMarket();
        TaxPolicy policy = g.getEconomyManager().getTaxPolicy();
        List<TileView> before = b.tiles();
        double floor = labour.cashMinimumWage();
        change(() -> {
            labour.setMinimumWage(labour.getMinimumWage() * 1.5);
            policy.setPensionReplacement(Math.min(1, policy.getPensionReplacement() + .1));
        });
        month();
        check("fixture: the floor moved (" + floor + " to " + labour.cashMinimumWage() + ")", labour.cashMinimumWage() != floor);
        tileFigures("after the floor and the pension moved");
        List<TileView> after = b.tiles();
        check("...and the Wages tile's figure is not the figure it had", !after.get(1).figure().equals(before.get(1).figure()), before.get(1).figure() + " to " + after.get(1).figure());
        badges("after the floor and the pension moved");
    }

    /** The decision kinds the hub's card lists: the kinds Policy's own dials make. */
    static final Set<String> POLICY_KINDS = Set.of(DecisionLog.TAX, DecisionLog.PROMISE, DecisionLog.CENTRAL_BANK, DecisionLog.CURRENCY, DecisionLog.ZONING);

    /** The latest decisions: three made through the tray's Apply, a month apart, and one that is not Policy's after them. */
    static void decisions() throws Exception {
        out.println("  the latest decisions:");
        DecisionLog log = g.getDecisions();
        String[][] made = {{"Profit", "The profit rate"}, {"Sales", "The sales rate"}, {"Wage", "The wage rate"}};
        for (String[] m : made) {
            b.open("Taxes", m[0]);
            int before = log.size();
            boolean staged = b.stage(m[1], 1);
            check("Taxes > " + m[0] + ": " + m[1] + " staged one step, and the tray is on the page", staged && b.words().contains("Apply it"), b.words().toString());
            b.apply(1);
            check("...the tray's Apply made one decision of the tax's kind (" + log.size() + " in the log)", log.size() == before + 1 && DecisionLog.TAX.equals(log.last().kind()),
                    log.last() == null ? "" : log.last().kind() + " " + log.last().label());
            month();
        }
        change(() -> log.record(DecisionLog.BORROWING, "A loan the check took, not a decision of Policy's"));
        month();
        List<DecisionLog.Entry> expected = new ArrayList<>();
        List<DecisionLog.Entry> all = log.entries();
        for (int i = all.size() - 1; i >= 0 && expected.size() < 3; i--) if (POLICY_KINDS.contains(all.get(i).kind())) expected.add(all.get(i));
        check("fixture: the log's newest decision is not Policy's, and the newest three of Policy's kinds are the three the tray made",
                !POLICY_KINDS.contains(log.last().kind()) && expected.size() == 3 && expected.get(0).label().startsWith("Wage tax") && expected.get(1).label().startsWith("Sales tax")
                        && expected.get(2).label().startsWith("Profit tax"), expected.stream().map(DecisionLog.Entry::label).toList().toString());
        b.openHub();
        List<String> on = b.decisionsOnPage();
        boolean same = on.size() == 3;
        for (int i = 0; same && i < 3; i++) {
            String[] parts = on.get(i).split(" ", 2);
            same = Integer.parseInt(parts[0].substring(1).replace(",", "")) == expected.get(i).month() && parts[1].equals(expected.get(i).label());
        }
        check("the hub's three decisions are those, newest first (" + on + ")", same, expected.stream().map(e -> e.month() + " " + e.label()).toList().toString());
        check("...and the one that is not Policy's is not among them", on.stream().noneMatch(s -> s.contains("A loan the check took")), on.toString());
        List<Integer> axis = g.getHistorySave().getMonth();
        int first = axis.get(0), last = axis.get(axis.size() - 1);
        out.printf("  history runs from month %d to %d%n", first, last);
        for (DecisionLog.Entry e : expected) {
            // The chart is first put away from the month (the history's first year), so that the door has a window to move.
            b.historyWindowTo(first, first + HISTORY_AWAY - 1);
            int[] away = b.historyWindow();
            check("fixture: History's chart shows months " + away[0] + " to " + away[1] + ", not month " + e.month(), e.month() > away[1], away[0] + " to " + away[1]);
            b.openHub();
            String at = land(() -> b.press(e.label()));
            boolean showing = b.historyShowing();
            int[] window = b.historyWindow();
            check("pressing \"" + e.label() + "\" (month " + e.month() + ") opens History with that month inside its chart's window (" + window[0] + " to " + window[1] + ")",
                    showing && window[0] <= e.month() && e.month() <= window[1] && window[1] > away[1], at + " " + showing);
        }
    }

    /** How many months of the history's first year the chart is put to show before a decision's door is pressed. */
    static final int HISTORY_AWAY = 12;
}
