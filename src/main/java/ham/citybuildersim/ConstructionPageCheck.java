package ham.citybuildersim;

import ham.citybuildersim.ui.ConstructionBench;
import ham.citybuildersim.ui.ConstructionBench.AxisView;
import ham.citybuildersim.ui.ConstructionBench.GaugeView;
import ham.citybuildersim.ui.ConstructionBench.MarkView;
import ham.citybuildersim.ui.ConstructionBench.RowView;
import ham.citybuildersim.ui.FollowBench;
import ham.citybuildersim.ui.FrameBench;
import ham.citybuildersim.ui.RendererBench;

import java.io.OutputStream;
import java.io.PrintStream;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Objects;
import java.util.Set;
import java.util.concurrent.Callable;

/**
 * The construction page holds in the window: the builders in four figures, the queue on a gauge with its two ticks, every site once in one
 * list with its finish on one time line, whose a site is told by who pays for it, and Pull down (ui/ConstructionScreen, ui/ConstructionBench).
 *
 * WHY (UX23, 2026-12-04). Construction was a page of two tabs that drew the same sites twice - Sites, with a tag that said "City" for a site
 * the foreign crews alone were on while the Timeline drew it purple - and a Demolish tab; UX23 draws it again as one page in the panel (mockup
 * 10): the builders on top, the queue its own gauge, one list with each site's finish a bar on a time line they share, and Pull down a level
 * of its own. A tag that names the wrong payer, a bar drawn to the wrong month or on an axis of its own, a row in the group of the wrong
 * owner, a door that lands on the old tab: none of them throws, and nothing else looks at them.
 *
 * WHAT THIS HAS TO PROVE, in the playtest's young town and in the same town grown to a city of millions, in the real window:
 *
 *   1. THE DOORS. The page by its own show(), by showSite(key), and by the old tab names Sites, Timeline and Demolish - each by showTab() and
 *      each left in the screen's field as an old state is - lands on the list (Sites and Timeline) or on Pull down (Demolish) with the path
 *      line Build > Construction (> Pull down), in the panel; the head's Pull down button opens Pull down and the crumb comes back; Wide is
 *      the same page over the map.
 *
 *   2. IT FITS. The page, Pull down and Pull down with a pick staged, at 1920 x 1080 and 1536 x 864: nothing past the panel's side, no label cut
 *      short, no words over words (MoneyBench's measure), and the measure sees a cut label.
 *
 *   3. THE FOUR FIGURES AND THE QUEUE'S GAUGE. Each figure is the getter's (the builders' month, what is owed on site and the sites and
 *      buildings it is across, the queue in months, a point's premium and the foreign crews' share); the queue's figure is amber past the knee;
 *      the gauge's two ticks stand at KNEE_MONTHS and the foreign crews' threshold (the second absent without foreign trade) and the now marker
 *      at the queue, on a bar that runs past all three; the yard and the foreign crews' line say what the model holds.
 *
 *   4. THE LIST. Every key of siteKeysOnSite() once; the city's group first in the order the plan serves them; the others after; the shells
 *      last; each row's finish bar at its months (Game.sitePaceMonths()) on one axis that runs to the longest site, rounded up to a year,
 *      no further than TIMELINE_MAX; the years written over the bars are that axis'.
 *
 *   5. WHOSE IS A SITE (the study's CHECK 2). A site handed wholly to the foreign crews has no contract at home, so the tag, which read the
 *      home contracts alone, said "City" for a business's site. BuildingsStacks.payers() names every payer, home and abroad; the tag, the
 *      group and the colour all read it: a sector's site wholly abroad is its sector's, purple, in the others' group, with no arrows; the
 *      city's own with the foreign crews alone is the City's, blue, at the end of the city's group, with no arrows and no rank; a site the
 *      city and a landlord both pay for is theirs.
 *
 *   6. PULL DOWN. The city's own kinds by count, the businesses' and landlords' bought out first, as demolishable(), isCitysToDemolish() and
 *      isBuyOutable() say; the find box narrows them; a pick opens the staging card with its money and its buttons, and Discard puts the list back.
 *
 *   7. KEPT. A month played keeps the list's rows as the same nodes and the page's scroll, and Pull down's find box keeps its node and what was typed.
 *
 *   8. DOCKED BESIDE THE PANEL (UX23, slice 18; mockup 10). In the panel the list stays the page and Pull down docks beside it: its head "Construction ›
 *      Pull down" and a ×, the pick-it-on-the-map line, the find box and the kinds; a pick puts the staging card in the dock in the list's place and Discard
 *      brings the kinds back; the path line's button reads "× Pull down" while it is docked and puts it away; laid wide Pull down is the page as it was and
 *      nothing docks; the map card's Pull down (pullDownOn) lands docked with the kind picked.
 *
 * {@code -Dconstruction.only=1,3} runs the named sections alone.
 */
public class ConstructionPageCheck {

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

    /** The sites the city is put to ordering through the model for the list to have rows (the city's own, in the order they are ordered), and the kinds it orders. */
    static final int CITY_SITES = 4;
    static final String[] CITY_KINDS = {"Gravel Road", "Walk-in Clinic", "Paved Road", "Bus Network", "Elementary School", "Police Station",
            "Small Childcare Centre", "Water Treatment Plant"};

    /** The kinds the fixture puts other owners' sites on, one each: a sector's wholly abroad, a landlords' at home, one the city and a landlord both pay for, and the sector's at home. */
    static final String[] THEIR_KINDS = {"Convenience Store", "Duplex", "Diner", "Boutique", "Bakery", "House"};

    /** How near two months read from the page and from the model are the same: a mark is a pixel or two on a bar of some hundreds. */
    static final double MONTHS_NEAR = 0.6;

    /** How many pixels a bar may be off its months: it is cut to whole pixels, and a bar is never less than two. */
    static final double PIXELS_NEAR = 2;

    static Game g;
    static ConstructionBench b;
    static boolean grown = false;

    public static void main(String[] args) throws Exception {
        String cannot = FrameBench.startJavaFx();
        if (cannot != null) {
            out.println("ConstructionPageCheck: skipped, JavaFX cannot start here (" + cannot + ")");
            System.exit(0);
        }
        RendererBench renderer = RendererBench.watch();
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
        out.println(fails == 0 ? "ConstructionPageCheck: all OK (" + asserted + " assertions)" : "ConstructionPageCheck: " + fails + " FAILED (of " + asserted + " assertions)");
        System.exit(fails == 0 ? 0 : 1);
    }

    /** The builders' yards section 6 stands in the young town, so that the last is the one Pull down keeps (PT1-M4). */
    static final int YARDS = 4;

    static boolean runs(int section) {
        String only = System.getProperty("construction.only", "");
        return only.isEmpty() || List.of(only.split(",")).contains(String.valueOf(section));
    }

    static void run() throws Exception {
        found(MONTHS);
        everySection("the young town");
        found(MONTHS);
        grow();
        placeSites();
        quietly(() -> b.frame.redraw());
        everySection("a city of millions");
        if (b != null) {
            b.frame.shut();
            // This static fixture is finished: keeping it here pins its closed UI.
            b = null;
        }
        check("closed construction-page fixture windows release after their callers return", RendererBench.closedFixtures(out));
    }

    static void everySection(String city) throws Exception {
        if (runs(1)) doors(city);
        if (runs(2)) fits(city);
        if (runs(3)) figures(city);
        if (runs(4)) list(city);
        if (runs(5)) whose(city);
        if (runs(6)) pullDown(city);
        if (runs(7)) kept(city);
        if (runs(8)) docked(city);
    }

    /** The playtest's young town, this many months on, in a window of its own. */
    static void found(int months) throws Exception {
        if (b != null) b.frame.shut();
        GameFiles files = GameFiles.scratch("constructionpagecheck");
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
            b = new ConstructionBench(g);
        });
        grown = false;
        placed = false;
    }

    /** The same town grown to a city of millions (MoneyPagesCheck's): every stack as many times over, and a month played. */
    static void grow() throws Exception {
        quietly(() -> b.frame.change(() -> {
            BuildingManager bm = g.getBuildingManager();
            for (BuildingsStacks stack : List.copyOf(bm.getStacksView())) bm.addStack(stack.getBuilding(), stack.getQuantity() * (MoneyPagesCheck.TIMES - 1), true);
        }));
        grown = true;
        quietly(() -> b.frame.month());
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

    static <T> T quiet(Callable<T> call) throws Exception {
        PrintStream real = System.out;
        System.setOut(new PrintStream(OutputStream.nullOutputStream()));
        try {
            return call.call();
        } finally {
            System.setOut(real);
        }
    }

    static void section(int n, String title, String city) {
        out.printf("--- %d. %s, in %s: month %d, %d people ---%n", n, title, city, g.getMonth(), (long) g.getCohorts().total());
    }

    static boolean near(double a, double c, double tol) { return Math.abs(a - c) <= tol; }

    static BuildingManager bm() { return g.getBuildingManager(); }

    /* ===== the fixtures: sites the city orders through the model, and other owners' put on by their contracts ===== */

    /** What this city has been put to ordering, so that it is done once. */
    static boolean placed = false;
    static String sectorAbroadKey, cityAbroadKey, landlordsKey, mixedKey, sectorHomeKey;
    static String abroadHow = "";

    /** Orders through the model's own hand until the city has CITY_SITES of its own on (borrowing and buying ground as the pages' own offers do), then puts other owners' sites on. */
    static void placeSites() throws Exception {
        placed = false;
        FollowBench.fx(() -> {
            BuildingManager bm = bm();
            for (String name : CITY_KINDS) {
                if (bm.cityOrder().size() >= CITY_SITES) break;
                BuildingsTemplate t = bm.getTemplateByName(name);
                if (t == null) continue;
                for (int q = 24; q >= 1; q /= 2) {
                    final int n = q;
                    Game.BuildResult r = quiet(() -> g.buildStack(t, n, false));
                    if (r == Game.BuildResult.NEEDS_FUNDING) {
                        final double gap = g.buildFundingGap(t, n);
                        quiet(() -> g.handleLongBondForCash(gap, Game.BUILD_BOND_YEARS, Game.BUILD_BOND_GRANULE));
                        r = quiet(() -> g.buildStack(t, n, false));
                    }
                    if (r == Game.BuildResult.NO_LAND && n == 1 && buyGround(t)) r = quiet(() -> g.buildStack(t, n, false));
                    if (r == Game.BuildResult.SUCCESS) break;
                }
            }
            return null;
        });
        // Where the cash or the ground would not do for as many as the list needs, the city's own are booked as an order books them (the contract its payer's, its points noted).
        FollowBench.fx(() -> {
            BuildingManager bm = bm();
            for (String name : CITY_KINDS) {
                if (bm.cityOrder().size() >= CITY_SITES) break;
                BuildingsTemplate t = bm.getTemplateByName(name);
                BuildingsStacks on = t == null ? null : bm.stackOfKey(ConstructionControl.keyOf(t));
                if (t == null || on != null && on.getUnderConstruction() > 0) continue;
                bm.addStack(t, 3, false);
                bm.bookContract(t, "City", 1, 3 * t.getCashCost(), 0, 0);
                bm.noteContractPoints(t, "City", 3 * t.getConstructionPoints());
            }
            return null;
        });
        // The last of the city's own handed to the foreign crews, by the model's own hand where the card is open, and the rest of it by the stack's where it is not.
        FollowBench.fx(() -> {
            BuildingManager bm = bm();
            List<String> city = bm.cityOrder();
            BuildingsStacks held = cityAbroadKey == null ? null : bm.stackOfKey(cityAbroadKey);
            if ((held == null || held.getUnderConstruction() <= 0 || !held.hasAbroad() || !held.getContracts().isEmpty()) && city.size() >= 2) {
                String key = city.get(city.size() - 1);
                Game.AbroadCard card = g.abroadPreview(key);
                String why = card.open() ? quiet(() -> g.handSiteAbroad(key)) : card.why();
                BuildingsStacks s = bm.stackOfKey(key);
                abroadHow = card.open() && why == null ? "handed by the city's own hand (Game.handSiteAbroad)" : "handed by the stack (" + (card.open() ? why : card.why()) + ")";
                if (s != null && !s.getContracts().isEmpty()) s.handAbroad("City", s.owedPoints());
                cityAbroadKey = key;
            }
            // Other owners' sites, one a role, each on a template nothing else is on site for, its contract booked by its payer as an order books it; a role whose site still stands is left as it is.
            sectorAbroadKey = role(bm, sectorAbroadKey, Sectors.RETAIL, null, 3, true, "Convenience Store", "Bakery");
            landlordsKey = role(bm, landlordsKey, Sectors.REAL_ESTATE, null, 4, false, "Duplex", "House");
            mixedKey = role(bm, mixedKey, "City", Sectors.REAL_ESTATE, 2, false, "Diner", "Bakery");
            sectorHomeKey = role(bm, sectorHomeKey, Sectors.RETAIL, null, 2, false, "Boutique", "House");
            return null;
        });
        quietly(() -> b.frame.redraw());
        placed = true;
    }

    /** Whether every site the fixture put on is still on: a month's work may have finished the small ones. */
    static boolean standing() throws Exception {
        return FollowBench.fx(() -> {
            for (String key : new String[] {sectorAbroadKey, cityAbroadKey, landlordsKey, mixedKey, sectorHomeKey}) {
                BuildingsStacks s = key == null ? null : bm().stackOfKey(key);
                if (s == null || s.getUnderConstruction() <= 0) return false;
                // The two that are wholly abroad are so still: a month's work by the foreign crews may have closed their part.
                if ((key.equals(sectorAbroadKey) || key.equals(cityAbroadKey)) && (!s.hasAbroad() || !s.getContracts().isEmpty())) return false;
            }
            return true;
        });
    }

    /** One role's site: the key it had where that site still stands, else a new one on the first of these kinds nothing is on site for (wholly abroad where `abroad`). */
    static String role(BuildingManager bm, String had, String payer, String also, long n, boolean abroad, String... kinds) {
        BuildingsStacks held = had == null ? null : bm.stackOfKey(had);
        if (held != null && held.getUnderConstruction() > 0 && (!abroad || held.hasAbroad() && held.getContracts().isEmpty())) return had;
        for (String kind : kinds) {
            BuildingsTemplate t = bm.getTemplateByName(kind);
            BuildingsStacks on = t == null ? null : bm.stackOfKey(ConstructionControl.keyOf(t));
            if (t == null || on != null && on.getUnderConstruction() > 0) continue;
            String key = theirSite(bm, kind, payer, also, n);
            if (abroad) {
                BuildingsStacks s = bm.stackOfKey(key);
                s.handAbroad(payer, s.owedPoints());
            }
            return key;
        }
        return null;
    }

    /** A site of one payer's (and a second's, where given) on a template: the stack put on site, its contract booked and its points noted, as an order does. */
    static String theirSite(BuildingManager bm, String kind, String payer, String also, long n) {
        BuildingsTemplate t = bm.getTemplateByName(kind);
        bm.addStack(t, n, false);
        bm.bookContract(t, payer, 1, n * t.getCashCost(), 0, 0);
        BuildingsStacks s = bm.getStack(t);
        bm.noteContractPoints(t, payer, s.owedPoints());
        if (also != null) {
            bm.addStack(t, n, false);
            bm.bookContract(t, also, 1, n * t.getCashCost(), 0, 0);
            bm.noteContractPoints(t, also, n * t.getConstructionPoints());
        }
        return ConstructionControl.keyOf(t);
    }

    /** The ground bought as the refusal page's Buy buys it, where a site has none: the cheapest parcel that covers the shortfall. */
    static boolean buyGround(BuildingsTemplate t) throws Exception {
        double lacking = Math.max(1, g.landNeededFor(t, 1) - g.getLandManager().getAvailableSqFt());
        LandParcel p = g.bestOffer(Game.LandNeed.shortfall(lacking));
        if (p == null) return false;
        List<Integer> ids = List.of(p.getId());
        if (g.landNeedsFunding(ids)) {
            final double gap = g.landCashGap(ids);
            quiet(() -> g.handleLongBondForCash(gap, Game.BUILD_BOND_YEARS, Game.BUILD_BOND_GRANULE));
            if (g.landNeedsFunding(ids)) return false;
        }
        return quiet(() -> g.buyLandParcels(ids)) == 1;
    }

    /** The first kind the city may pull down (buyOut false) or must buy out first (true) and has standing, by name; null when it has none. */
    static String pickable(boolean buyOut) throws Exception {
        return FollowBench.fx(() -> {
            for (BuildingsTemplate t : bm().getTemplates()) {
                if (t == null || g.demolishable(t) <= 0) continue;
                if (buyOut ? g.isBuyOutable(t) && !g.isCitysToDemolish(t) : g.isCitysToDemolish(t)) return t.getName();
            }
            return null;
        });
    }

    static String firstSite() throws Exception {
        List<String> keys = FollowBench.fx(() -> bm().siteKeysOnSite());
        return keys.isEmpty() ? null : keys.get(0);
    }

    static void open() throws Exception {
        b.fresh();
        b.size(1920, 1080);
        b.open();
    }

    /* ===== 1. the doors ===== */

    static void doors(String city) throws Exception {
        int was = fails;
        section(1, "the doors", city);
        open();
        check(city + ": the page opens in the panel on the list, the path line Build > Construction, the head's Pull down beside Wide",
                b.shown() && "panel".equals(b.mode()) && ConstructionBench.list().equals(b.tab()) && b.crumbs().equals(List.of("Build", "Construction"))
                        && b.pathWords().contains("Pull down") && b.pathWords().contains("Wide"),
                b.mode() + " " + b.tab() + " " + b.crumbs() + " " + b.pathWords());
        List<String> words = b.words();
        check(city + ": ...and it is the page: the builders' four figures, the queue and the sites are on it",
                words.containsAll(List.of("BUILDERS", "OWED ON SITE", "THE QUEUE", "A POINT COSTS")) && words.contains("THE QUEUE") && words.contains("SITES"), words.toString());

        String site = firstSite();
        if (site != null) {
            b.openTab("Pull down");
            b.openSite(site);
            check(city + ": showSite(" + site + ") opens the list with that site open, from Pull down too",
                    ConstructionBench.list().equals(b.tab()) && site.equals(b.focus()) && b.row(site) != null && b.crumbs().equals(List.of("Build", "Construction")),
                    b.tab() + " " + b.focus() + " " + b.crumbs());
        } else {
            check(city + ": nothing on site, so the list says so", b.words().stream().anyMatch(w -> w.startsWith("Nothing on site.")), b.words().toString());
        }

        // The old names: by showTab(), and left in the screen's field as an old state is.
        for (String old : List.of("Sites", "Timeline", "Demolish")) {
            String home = ConstructionBench.homeOf(old);
            boolean pulls = ConstructionBench.pullDown().equals(home);
            for (boolean byField : new boolean[] {false, true}) {
                open();
                if (byField) b.leftOn(old); else b.openTab(old);
                List<String> crumbs = b.crumbs(), page = b.words();
                boolean onList = page.contains("THE QUEUE"), onPull = b.find() != null && page.stream().anyMatch(w -> w.startsWith("Pick it on the map, or find it here"));
                boolean docked = ConstructionBench.PULL_DOCK.equals(b.docked()), dockSays = b.dockedWords().stream().anyMatch(w -> w.startsWith("Pick it on the map, or find it here"));
                if (pulls) {
                    // It held: Pull down is the page, the list gone from it. It holds in the panel: the list is the page under Pull down, which is docked beside it.
                    check(city + ": the old tab " + old + " " + (byField ? "left in the field" : "by showTab") + " lands on " + home + " in the panel, the path line Build > Construction > Pull down, Pull down docked beside the list",
                            home.equals(b.tab()) && crumbs.equals(List.of("Build", "Construction", "Pull down")) && onList && !onPull && docked && dockSays && b.find() != null,
                            b.tab() + " " + crumbs + " list " + onList + " docked " + b.docked() + " " + dockSays);
                    b.wide();
                    List<String> wide = b.words();
                    check(city + ": ...and laid wide it is the page as it was: Pull down alone, the list gone, nothing docked",
                            "wide".equals(b.mode()) && b.crumbs().equals(List.of("Build", "Construction", "Pull down")) && b.find() != null && wide.stream().anyMatch(w -> w.startsWith("Pick it on the map, or find it here"))
                                    && !wide.contains("THE QUEUE") && b.docked() == null && b.dockedWords().isEmpty(), b.mode() + " " + b.crumbs() + " " + b.docked());
                    b.fold();
                } else {
                    check(city + ": the old tab " + old + " " + (byField ? "left in the field" : "by showTab") + " lands on " + home + ", the path line Build > Construction",
                            home.equals(b.tab()) && crumbs.equals(List.of("Build", "Construction")) && onList && !onPull && b.docked() == null,
                            b.tab() + " " + crumbs + " list " + onList + " pull " + onPull);
                }
            }
        }
        check(city + ": homeOf says it: Timeline is the list, Demolish is Pull down, and the new names are themselves",
                ConstructionBench.homeOf("Timeline").equals(ConstructionBench.list()) && ConstructionBench.homeOf("Demolish").equals(ConstructionBench.pullDown())
                        && ConstructionBench.homeOf("Sites").equals(ConstructionBench.list()) && ConstructionBench.homeOf("Pull down").equals(ConstructionBench.pullDown()),
                ConstructionBench.homeOf("Timeline") + " " + ConstructionBench.homeOf("Demolish"));

        // The head's Pull down, the crumb back, and Wide.
        open();
        b.pathButton("Pull down");
        // It held: the head's Pull down opens Construction > Pull down as the page. It holds: it docks Pull down beside the list, and the path line's button reads "× Pull down".
        check(city + ": the head's Pull down opens Construction > Pull down, docked beside the list, and its button now reads \"" + ConstructionBench.away() + "\"",
                ConstructionBench.pullDown().equals(b.tab()) && b.crumbs().equals(List.of("Build", "Construction", "Pull down")) && ConstructionBench.PULL_DOCK.equals(b.docked())
                        && !b.buttons().contains("Pull down") && b.pathWords().contains(ConstructionBench.away()) && b.words().contains("THE QUEUE"), b.tab() + " " + b.crumbs() + " " + b.docked() + " " + b.pathWords());
        b.pathButton(ConstructionBench.away());
        check(city + ": the path line's \"" + ConstructionBench.away() + "\" puts it away: the list alone, nothing docked, the head's Pull down back",
                ConstructionBench.list().equals(b.tab()) && b.docked() == null && b.dockedWords().isEmpty() && b.pathWords().contains("Pull down") && !b.pathWords().contains(ConstructionBench.away()),
                b.tab() + " " + b.docked() + " " + b.pathWords());
        b.pathButton("Pull down");
        b.crumb("Construction");
        check(city + ": the Construction crumb comes back to the list", ConstructionBench.list().equals(b.tab()) && b.words().contains("THE QUEUE"), b.tab());
        b.pathButton("Pull down");
        b.pathButton(null);
        check(city + ": the path line's Back from Pull down is the list", ConstructionBench.list().equals(b.tab()), b.tab());
        List<String> keys = b.rows().stream().map(RowView::key).toList();
        b.pathButton("Wide");
        check(city + ": Wide is the same page over the map: the same sites, the same figures", "wide".equals(b.mode()) && b.rows().stream().map(RowView::key).toList().equals(keys)
                && b.words().contains("A POINT COSTS"), b.mode() + " " + b.rows().size());
        b.fold();
        check(city + ": Esc folds it back to the panel", "panel".equals(b.mode()), b.mode());
        out.printf("  section 1 in %s: %d red%n", city, fails - was);
    }

    /* ===== 2. it fits ===== */

    static void fits(String city) throws Exception {
        int was = fails, fitted = 0;
        section(2, "it fits", city);
        String city1 = pickable(false), theirs = pickable(true);
        for (double[] w : WINDOWS) {
            for (String state : List.of("the page", "Pull down", "Pull down with a pick of the city's staged", "Pull down with a buy-out staged")) {
                b.fresh();
                b.size(w[0], w[1]);
                b.open();
                String pick = state.contains("city's") ? city1 : state.contains("buy-out") ? theirs : null;
                if (!"the page".equals(state)) b.openTab("Pull down");
                if (pick != null) b.pick(pick, false, 1);
                else if (state.contains("staged")) continue;
                List<String> faults = b.faults();
                fitted++;
                check(String.format("%s at %.0f x %.0f, %s: in the panel, nothing past its side, cut short or over other words", city, w[0], w[1], state),
                        "panel".equals(b.mode()) && faults.isEmpty(), b.mode() + ", " + faults.size() + " faults: " + faults.subList(0, Math.min(SHOWN, faults.size())));
            }
        }
        open();
        check(city + ": what the fit is worth: the page's words held to a letter's width are seen as cut", b.faultsNarrowed().stream().anyMatch(f -> f.startsWith("cut")), "");
        out.printf("  section 2 in %s: %d windows fitted, %d red%n", city, fitted, fails - was);
    }

    /* ===== 3. the four figures and the queue's gauge ===== */

    static String figureOf(List<String[]> figures, String label, int at) {
        for (String[] f : figures) if (f.length > at && f[0].equals(label)) return f[at];
        return null;
    }

    static MarkView mark(GaugeView gauge, String name) {
        for (MarkView m : gauge.marks()) if (m.name().equals(name)) return m;
        return null;
    }

    static void figures(String city) throws Exception {
        int was = fails;
        section(3, "the four figures and the queue's gauge", city);
        open();
        BuildingManager bm = bm();
        // What the model says now, read once where the page is drawn from it.
        Object[] now = FollowBench.fx(() -> {
            int sites = 0;
            long buildings = 0;
            for (BuildingsStacks s : bm.getStacksUnderConstruction()) { sites++; buildings += s.getUnderConstruction(); }
            for (ConstructionControl.Demolition d : bm.getControl().demolitions()) { sites++; buildings += d.buildings; }
            double queue = queueOf(bm);
            BuildingManager.ForeignTerms terms = bm.foreignTerms();
            return new Object[] {g.getBuildingOutput(), bm.pointsOwedOnSite(), sites, buildings, queue, Math.round(bm.scarcityPremium() * 100), terms,
                    bm.getConstructionMaterials(), bm.getConstructionMaterialPrice()};
        });
        int output = (Integer) now[0];
        double owed = (Double) now[1], queue = (Double) now[4];
        int sites = (Integer) now[2];
        long buildings = (Long) now[3], premium = (Long) now[5];
        BuildingManager.ForeignTerms terms = (BuildingManager.ForeignTerms) now[6];
        List<String[]> figures = b.figures();
        out.printf("  %s: builders %,d, owed %,.0f on %d sites and %,d buildings, queue %.1f months, premium %d%%, foreign crews %s%n", city, output, owed, sites, buildings,
                queue, premium, terms == null ? "none" : String.format("+%.0f%% past %.1f months", terms.share() * 100, terms.thresholdMonths()));
        check(city + ": the strip has the four figures, in order", figures.stream().map(f -> f[0]).toList().equals(List.of("BUILDERS", "OWED ON SITE", "THE QUEUE", "A POINT COSTS")),
                figures.stream().map(f -> f[0]).toList().toString());
        check(city + ": BUILDERS is the builders' month after the repairs (Game.getBuildingOutput())", String.format("%,d", output).equals(figureOf(figures, "BUILDERS", 1))
                && "points a month, after the repairs".equals(figureOf(figures, "BUILDERS", 2)), figureOf(figures, "BUILDERS", 1));
        check(city + ": OWED ON SITE is BuildingManager.pointsOwedOnSite(), across the sites and buildings the model counts",
                String.format("%,.0f", owed).equals(figureOf(figures, "OWED ON SITE", 1))
                        && String.format("points, %d site%s, %,d building%s", sites, sites == 1 ? "" : "s", buildings, buildings == 1 ? "" : "s").equals(figureOf(figures, "OWED ON SITE", 2)),
                figureOf(figures, "OWED ON SITE", 1) + " / " + figureOf(figures, "OWED ON SITE", 2));
        String queueWords = Double.isNaN(queue) ? "stalled" : String.format("≈ %.1f mo", queue);
        String style = b.figureStyle("THE QUEUE");
        String tone = Double.isNaN(queue) ? ConstructionBench.toneBad() : queue > BuildersShort.KNEE_MONTHS ? ConstructionBench.toneWarn() : ConstructionBench.toneHead();
        check(city + ": THE QUEUE is the owed points over the crews with every post filled, " + queueWords + ", " + (queue > BuildersShort.KNEE_MONTHS ? "amber past the knee" : "plain under it"),
                queueWords.equals(figureOf(figures, "THE QUEUE", 1)) && "at today's crews".equals(figureOf(figures, "THE QUEUE", 2)) && style != null && style.contains(tone),
                figureOf(figures, "THE QUEUE", 1) + " " + style);
        check(city + ": A POINT COSTS is the model's premium, and its note the foreign crews' share",
                (premium > 0 ? "+" + premium + "%" : "no premium").equals(figureOf(figures, "A POINT COSTS", 1))
                        && (terms == null ? "no foreign crews on offer" : "foreign crews +" + Math.round(terms.share() * 100) + "%").equals(figureOf(figures, "A POINT COSTS", 2)),
                figureOf(figures, "A POINT COSTS", 1) + " / " + figureOf(figures, "A POINT COSTS", 2));

        // The gauge.
        GaugeView gauge = b.gauge();
        MarkView knee = mark(gauge, "knee"), foreign = mark(gauge, "foreign"), here = mark(gauge, "now");
        double end = knee == null ? Double.NaN : knee.end();
        double expectedEnd = ConstructionBench.gaugeEnd(queue, BuildersShort.KNEE_MONTHS, terms == null ? Double.NaN : terms.thresholdMonths());
        check(city + ": the gauge's first tick stands at the knee, " + BuildersShort.KNEE_MONTHS + " months, and says a point's price rises there",
                knee != null && near(knee.told(), BuildersShort.KNEE_MONTHS, 1e-9) && near(knee.read(), BuildersShort.KNEE_MONTHS, MONTHS_NEAR)
                        && gauge.words().contains(String.format("%.0f mo: a point's price rises", BuildersShort.KNEE_MONTHS)),
                String.valueOf(knee) + " " + gauge.words());
        if (terms == null) {
            check(city + ": with no foreign trade there is no second tick", foreign == null && gauge.words().stream().noneMatch(w -> w.endsWith("foreign crews")), String.valueOf(foreign));
        } else {
            check(city + ": the second tick stands at the foreign crews' threshold, " + String.format("%.1f", terms.thresholdMonths()) + " months, and says so",
                    foreign != null && near(foreign.told(), terms.thresholdMonths(), 1e-9) && near(foreign.read(), terms.thresholdMonths(), MONTHS_NEAR)
                            && gauge.words().contains(String.format("%.0f: foreign crews", terms.thresholdMonths())), String.valueOf(foreign) + " " + gauge.words());
        }
        if (Double.isNaN(queue)) {
            check(city + ": a stalled queue has no now marker", here == null, String.valueOf(here));
        } else {
            check(city + ": the now marker stands at the queue, " + String.format("%.1f", queue) + " months, and says so",
                    here != null && near(here.told(), queue, 1e-9) && near(here.read(), queue, MONTHS_NEAR) && gauge.words().contains(String.format("%.1f now", queue)),
                    String.valueOf(here) + " " + gauge.words());
        }
        double farthest = Math.max(BuildersShort.KNEE_MONTHS, Math.max(terms == null ? 0 : terms.thresholdMonths(), Double.isNaN(queue) ? 0 : queue));
        check(city + ": the bar runs from 0 to " + String.format("%.1f", expectedEnd) + " months, past both ticks and the queue",
                near(end, expectedEnd, 1e-9) && end > farthest && gauge.words().contains("0") && gauge.words().contains(String.format("%.0f", expectedEnd)),
                end + " vs " + expectedEnd + " " + gauge.words());
        List<String> page = b.words();
        check(city + ": under the bar the yard's material and the world's price a unit are the model's",
                page.stream().anyMatch(w -> w.startsWith(String.format("In the yard: %,d units of material", (Long) now[7])) && w.contains(ham.citybuildersim.ui.Money.money((Double) now[8]) + " a unit")),
                page.stream().filter(w -> w.startsWith("In the yard")).toList().toString());

        // The foreign crews' line and the line of what the builders sold abroad are on the page exactly when the model says so (they are the queue's captions).
        Object[] abroadSays = FollowBench.fx(() -> {
            var contractor = g.getSectors().construction();
            double exportPrice = terms == null ? 0 : BuildingManager.exportPriceOf(terms);
            return new Object[] {terms != null && terms.monthsQueued() > terms.thresholdMonths() || contractor.getForeignPointsThisMonth() > 0 || contractor.getForeignBook() > 0,
                    exportPrice > 0 || contractor.getExportPointsThisMonth() > 0};
        });
        check(city + ": the foreign crews' line is under the gauge exactly when the queue is past their threshold or they hold work of the city's (" + abroadSays[0] + ")",
                page.stream().anyMatch(w -> w.startsWith("FOREIGN CREWS:")) == (Boolean) abroadSays[0], page.stream().filter(w -> w.startsWith("FOREIGN")).toList().toString());
        check(city + ": ...and the line of the spare points sold abroad exactly when the model has any to say (" + abroadSays[1] + ")",
                page.stream().anyMatch(w -> w.startsWith("SOLD ABROAD:")) == (Boolean) abroadSays[1], page.stream().filter(w -> w.startsWith("SOLD")).toList().toString());

        // Caused from both sides: orders put on site push the queue past the knee, the figure goes amber, and the tick the queue crossed is behind the marker.
        if (queue <= BuildersShort.KNEE_MONTHS || terms == null) {
            Object[] pumped = pump(BuildersShort.KNEE_MONTHS + 1);
            double q2 = (Double) pumped[0];
            open();
            List<String[]> after = b.figures();
            String style2 = b.figureStyle("THE QUEUE");
            check(city + ": fixture: orders put the queue past the knee (" + String.format("%.1f", q2) + " months)", q2 > BuildersShort.KNEE_MONTHS, String.valueOf(q2));
            check(city + ": ...and THE QUEUE is amber, and the now marker is past the knee's tick on the gauge",
                    style2 != null && style2.contains(ConstructionBench.toneWarn()) && String.format("≈ %.1f mo", q2).equals(figureOf(after, "THE QUEUE", 1))
                            && mark(b.gauge(), "now") != null && mark(b.gauge(), "now").read() > mark(b.gauge(), "knee").read(),
                    style2 + " " + figureOf(after, "THE QUEUE", 1) + " " + b.gauge().marks());
        }
        // ...and past the foreign crews' threshold the foreign crews are taking the queue: the line under the gauge says so, and the marker is past their tick.
        BuildingManager.ForeignTerms terms2 = FollowBench.fx(() -> bm.foreignTerms());
        if (terms2 != null && !Double.isNaN(queue)) {
            Object[] pumped = pump(1.3 * terms2.thresholdMonths());
            open();
            Boolean taking = FollowBench.fx(() -> bm.foreignTerms() != null && bm.foreignTerms().monthsQueued() > bm.foreignTerms().thresholdMonths());
            check(city + ": fixture: orders put the queue past the foreign crews' threshold (" + String.format("%.1f", (Double) pumped[0]) + " months at home)", taking, String.valueOf(pumped[0]));
            GaugeView past = b.gauge();
            check(city + ": ...and the foreign crews' line says they are taking the queue past the threshold, and the now marker stands past their tick",
                    b.words().stream().anyMatch(w -> w.startsWith("FOREIGN CREWS:") && w.endsWith("taking the queue past the threshold")) && mark(past, "now") != null && mark(past, "foreign") != null
                            && mark(past, "now").read() > mark(past, "foreign").read(), past.marks().toString());
        }
        out.printf("  section 3 in %s: %d red%n", city, fails - was);
    }

    /**
     * The queue the page's QUEUE and the Building chip say (UX23): the model's months queued at home, BuildingManager.monthsQueued(), NaN
     * ("stalled") where the builders have no month or no crews (foreignTradeOn() false) or the getter is not finite. It was owed on site over the
     * output at every post, which counted the foreign crews' book and read apart from the months the price of a point is made by.
     */
    static double queueOf(BuildingManager bm) {
        double months = bm.foreignTradeOn() ? bm.monthsQueued() : Double.NaN;
        return Double.isFinite(months) ? months : Double.NaN;
    }

    /** Orders put on site by the model's own bookkeeping until the queue is past this many months: how far it got. */
    static Object[] pump(double months) throws Exception {
        return FollowBench.fx(() -> {
            BuildingManager bm = bm();
            BuildingsTemplate t = bm.getTemplateByName("Gravel Road");
            double atEveryPost = g.getBuildingOutputAtEveryPost();
            int rounds = 0;
            while (bm.foreignTradeOn() && queueOf(bm) <= months && rounds++ < 40) {
                long more = Math.max(1, (long) Math.ceil((months - queueOf(bm)) * atEveryPost / Math.max(1, t.getConstructionPoints())));
                bm.addStack(t, more, false);
                bm.bookContract(t, "City", 1, more * t.getCashCost(), 0, 0);
                bm.noteContractPoints(t, "City", more * t.getConstructionPoints());
            }
            return new Object[] {queueOf(bm), rounds};
        });
    }

    /* ===== 4. the list ===== */

    static void list(String city) throws Exception {
        int was = fails;
        section(4, "the list", city);
        open();
        BuildingManager bm = bm();
        List<String> keys = FollowBench.fx(() -> bm.siteKeysOnSite());
        List<RowView> rows = b.rows();
        if (keys.isEmpty()) {
            check(city + ": nothing on site: no row, no group, and the page says so", rows.isEmpty() && b.axis() == null && b.words().stream().anyMatch(w -> w.startsWith("Nothing on site.")), rows.toString());
            out.printf("  section 4 in %s: nothing on site, %d red%n", city, fails - was);
            return;
        }
        Set<String> seen = new LinkedHashSet<>();
        boolean once = true;
        for (RowView r : rows) once &= seen.add(r.key());
        check(city + ": every one of the " + keys.size() + " sites in siteKeysOnSite() is on the page once, and nothing else is", once && rows.stream().filter(r -> !"shells".equals(r.group())).map(RowView::key).sorted().toList().equals(keys.stream().sorted().toList()),
                rows.stream().map(RowView::key).toList() + " vs " + keys);

        List<List<String>> groups = ConstructionBench.groups(bm);
        List<String> expectedOrder = new ArrayList<>();
        if (!groups.get(0).isEmpty() || !groups.get(1).isEmpty()) expectedOrder.add("head:city");
        for (String k : groups.get(0)) expectedOrder.add("row:" + k);
        for (String k : groups.get(1)) expectedOrder.add("row:" + k);
        if (!groups.get(2).isEmpty()) expectedOrder.add("head:theirs");
        for (String k : groups.get(2)) expectedOrder.add("row:" + k);
        List<String> order = b.order().stream().filter(o -> !o.startsWith("row:shell:") && !o.equals("head:shells")).toList();
        check(city + ": the city's own come first, in the order the plan serves them (cityOrder()), then the city's with the foreign crews alone, then the others", order.equals(expectedOrder),
                order + " vs " + expectedOrder);
        check(city + ": the heads say whose order it is",
                (groups.get(0).isEmpty() && groups.get(1).isEmpty() || "THE CITY'S OWN · IN ORDER".equals(b.head("city")))
                        && (groups.get(2).isEmpty() || "INVESTORS' AND LANDLORDS' · THEIR ORDER".equals(b.head("theirs"))), b.head("city") + " / " + b.head("theirs"));
        List<String> cityOrder = FollowBench.fx(() -> bm.cityOrder());
        boolean ranks = true, arrows = true;
        for (RowView r : rows) {
            int at = cityOrder.indexOf(r.key());
            ranks &= at >= 0 ? ConstructionBench.ordinal(at + 1).equals(r.rank()) : r.rank() == null;
            arrows &= at >= 0 ? r.arrows() == 2 : r.arrows() == 0;
        }
        check(city + ": the arrows and the rank are on the city's ordered rows alone, the rank the row's place in the plan's order", ranks && arrows, rows.stream().map(r -> r.key() + ":" + r.rank() + ":" + r.arrows()).toList().toString());

        // The one time line.
        Game game = g;
        BuildingManager.Plan pace = FollowBench.fx(() -> game.sitesPlan());
        double longest = 0;
        boolean monthsAre = true, barsAre = true, axisAre = true;
        AxisView axis = b.axis();
        for (String k : keys) {
            double m = FollowBench.fx(() -> game.sitePaceMonths(k, pace));
            if (!Double.isNaN(m) && m < 1e6) longest = Math.max(longest, m);
        }
        double expectedAxis = Math.min(ConstructionBench.timelineMax(), Math.max(12, Math.ceil(longest / 12) * 12));
        check(city + ": the time line runs to the longest site, " + String.format("%.0f", longest) + " months, rounded up to a year: " + String.format("%.0f", expectedAxis) + " months, at most TIMELINE_MAX",
                axis != null && near(axis.end(), expectedAxis, 1e-9) && axis.end() <= ConstructionBench.timelineMax(), String.valueOf(axis));
        for (RowView r : rows) {
            if ("shells".equals(r.group())) continue;
            double m = FollowBench.fx(() -> game.sitePaceMonths(r.key(), pace));
            monthsAre &= Double.isNaN(m) ? Double.isNaN(r.months()) : near(r.months(), m, 1e-9);
            double want = Double.isNaN(m) ? 0 : Math.max(2, r.paneWidth() * Math.min(1, m / expectedAxis));
            barsAre &= near(r.barWidth(), want, PIXELS_NEAR);
            axisAre &= near(r.axis(), expectedAxis, 1e-9);
        }
        check(city + ": each row's finish is the model's months (Game.sitePaceMonths()), as the bar's own figure", monthsAre, rows.stream().map(r -> r.key() + ":" + r.months()).toList().toString());
        check(city + ": each bar is as long on the one axis as its months are of it, and every row is on the one axis", barsAre && axisAre,
                rows.stream().map(r -> r.key() + ":" + String.format("%.1f", r.barWidth()) + "/" + String.format("%.0f", r.paneWidth()) + " on " + r.axis()).toList().toString());
        List<String> years = new ArrayList<>();
        for (int y : ConstructionBench.marksOf(expectedAxis)) years.add(y == 0 ? "now" : "+" + y + " yr");
        check(city + ": the years over the bars are that axis': " + years, axis != null && axis.words().equals(years), String.valueOf(axis));

        // Caused: a move in the order moves the page.
        if (groups.get(0).size() >= 2) {
            String last = groups.get(0).get(groups.get(0).size() - 1);
            boolean moved = FollowBench.fx(() -> game.moveSite(last, -1));
            quietly(() -> b.frame.redraw());
            List<String> orderNow = FollowBench.fx(() -> new ArrayList<>(bm.cityOrder()));
            List<String> pageNow = b.rows().stream().filter(r -> "city".equals(r.group())).map(RowView::key).toList();
            List<String> expectNow = new ArrayList<>(orderNow);
            expectNow.addAll(groups.get(1));
            check(city + ": fixture: the last of the city's own moved up one by the hand (" + moved + ")", moved && !orderNow.equals(groups.get(0)), orderNow + " vs " + groups.get(0));
            check(city + ": ...and the page follows the order it is now in", pageNow.equals(expectNow), pageNow + " vs " + expectNow);
        }

        // The hand: only on the city's ordered rows; the others have none.
        boolean hand = true;
        for (RowView r : rows) {
            boolean ordered = cityOrder.contains(r.key());
            boolean cancels = r.buttons().contains("Cancel") || r.buttons().contains("Keep") || FollowBench.fx(() -> game.isPavingSite(r.key()));
            hand &= ordered ? cancels : r.buttons().isEmpty();
        }
        check(city + ": Cancel (or Keep, or the paving words) is on the city's ordered rows and no other row has a button", hand,
                rows.stream().map(r -> r.key() + ":" + r.buttons()).toList().toString());

        // Stopped shells come after the rest: stop a site of the city's and let the month stop it.
        String stop = null;
        for (String k : groups.get(0)) if (stop == null && !FollowBench.fx(() -> game.isPavingSite(k))) stop = k;
        if (stop != null && !grown) stop = null;
        if (stop != null) {
            final String key = stop;
            boolean stopped = FollowBench.fx(() -> game.cancelSite(key, true));
            quietly(() -> b.frame.month());
            List<String> afterOrder = b.order();
            int shellHead = afterOrder.indexOf("head:shells"), lastRow = -1;
            for (int i = 0; i < afterOrder.size(); i++) if (afterOrder.get(i).startsWith("row:") && !afterOrder.get(i).startsWith("row:shell:")) lastRow = i;
            check(city + ": fixture: a site stopped at the month's end leaves a shell (" + stopped + ")", stopped && shellHead >= 0, afterOrder.toString());
            check(city + ": ...the stopped shells are last, after every site, under their own head", shellHead > lastRow && afterOrder.subList(shellHead + 1, afterOrder.size()).stream().allMatch(o -> o.startsWith("row:shell:")),
                    afterOrder.toString());
        }
        out.printf("  section 4 in %s: %d sites, %d red%n", city, keys.size(), fails - was);
    }

    /* ===== 5. whose is a site (CHECK 2) ===== */

    static List<String> payersOld(BuildingsStacks s) {
        Set<String> out = new LinkedHashSet<>();
        for (BuildingsStacks.Contract c : s.getContracts()) out.add(c.payer);
        for (BuildingsStacks.Contract c : s.getAbroadContracts()) out.add(c.payer);
        return new ArrayList<>(out);
    }

    static List<String> payersOf(java.util.Collection<BuildingsStacks.Contract> contracts) {
        List<String> out = new ArrayList<>();
        for (BuildingsStacks.Contract c : contracts) out.add(c.payer);
        return out;
    }

    static void whose(String city) throws Exception {
        int was = fails;
        section(5, "whose is a site", city);
        if (!placed || !standing()) placeSites();
        if (sectorAbroadKey == null || cityAbroadKey == null) {
            check(city + ": fixture: the sites for CHECK 2 are on (a sector's wholly abroad, the city's own with the foreign crews alone)", false,
                    "sector " + sectorAbroadKey + ", city " + cityAbroadKey);
            return;
        }
        open();
        BuildingManager bm = bm();
        out.printf("  CHECK 2 fixture: the city's own %s%n", abroadHow);
        // The premise, printed: the sector's site handed wholly abroad, as the page read it before and as it is read now.
        for (String key : new String[] {sectorAbroadKey, cityAbroadKey, landlordsKey, mixedKey}) {
            if (key == null) continue;
            BuildingsStacks s = bm.stackOfKey(key);
            List<String> home = payersOf(s.getContracts()), abroad = payersOf(s.getAbroadContracts());
            List<String> old = home.isEmpty() ? List.of("City") : home;
            out.printf("  CHECK 2: %-24s contracts %s, abroad contracts %s, payers() %s; the old tag read %s; isCitySite %s, isCitysOwn %s%n", s.getName(), home, abroad, s.payers(), old,
                    bm.isCitySite(key), s.isCitysOwn());
        }
        BuildingsStacks sector = bm.stackOfKey(sectorAbroadKey), cityS = bm.stackOfKey(cityAbroadKey);
        check(city + ": fixture: a sector's site handed wholly abroad has no contract at home and its sector's abroad", sector.getContracts().isEmpty() && sector.hasAbroad()
                && payersOf(sector.getAbroadContracts()).equals(List.of(Sectors.RETAIL)), payersOf(sector.getContracts()) + " " + payersOf(sector.getAbroadContracts()));
        List<String> oldRead = payersOf(sector.getContracts());
        if (oldRead.isEmpty()) oldRead = List.of("City");
        check(city + ": the premise: the old read (the home contracts' payers, the City where none) said City for that business's site", oldRead.equals(List.of("City")), oldRead.toString());
        check(city + ": BuildingsStacks.payers() names its sector instead", sector.payers().equals(List.of(Sectors.RETAIL)), sector.payers().toString());
        check(city + ": fixture: the city's own site with the foreign crews alone has no contract at home, the City's abroad", cityS.getContracts().isEmpty() && cityS.hasAbroad()
                && payersOf(cityS.getAbroadContracts()).equals(List.of("City")) && cityS.payers().equals(List.of("City")), payersOf(cityS.getContracts()) + " " + payersOf(cityS.getAbroadContracts()));

        // payers() is the contracts it replaces, home then abroad, each payer once, on every stack on site.
        boolean same = true;
        String first = null;
        for (BuildingsStacks s : bm.getStacksUnderConstruction()) {
            if (!s.payers().equals(payersOld(s))) { same = false; first = s.getName() + " " + s.payers() + " vs " + payersOld(s); }
        }
        check(city + ": payers() on every site is getContracts() then getAbroadContracts(), each payer once, in order", same, String.valueOf(first));
        check(city + ": payers() changes nothing it reads: a read leaves the contracts as they were", sector.getContracts().isEmpty() && sector.getAbroadContracts().size() == 1 && sector.payers().equals(sector.payers()), "");

        // The page: the tag, the group and the colour read payers().
        RowView r = b.row(sectorAbroadKey);
        check(city + ": the sector's site is tagged with its sector, not City, drawn purple in the others' group, with no arrows and no rank, and is not a city site to reorder",
                r != null && r.tags().equals(List.of(payerLabel(sector.payers().get(0)))) && r.tagColours().equals(List.of("BUSINESS")) && "theirs".equals(r.group())
                        && "BUSINESS".equals(r.barColour()) && r.arrows() == 0 && r.rank() == null && !bm.isCitySite(sectorAbroadKey), String.valueOf(r));
        r = b.row(cityAbroadKey);
        List<String> pageOrder = b.order();
        List<String> cityRows = b.rows().stream().filter(x -> "city".equals(x.group())).map(RowView::key).toList();
        check(city + ": the city's own with the foreign crews alone is tagged City, blue, in the city's group, with no arrows and no rank",
                r != null && r.tags().equals(List.of("City")) && r.tagColours().equals(List.of("MONEY")) && "city".equals(r.group()) && "MONEY".equals(r.barColour())
                        && r.arrows() == 0 && r.rank() == null && !bm.isCitySite(cityAbroadKey), String.valueOf(r));
        check(city + ": ...at the end of the city's group, after every ordered row, before the others' head",
                cityRows.size() >= 2 && cityRows.get(cityRows.size() - 1).equals(cityAbroadKey) && pageOrder.indexOf("row:" + cityAbroadKey) < pageOrder.indexOf("head:theirs"),
                cityRows + " " + pageOrder);
        if (landlordsKey != null) {
            r = b.row(landlordsKey);
            check(city + ": a landlords' site is tagged Landlords, purple, in the others' group", r != null && r.tags().equals(List.of("Landlords")) && r.tagColours().equals(List.of("BUSINESS"))
                    && "theirs".equals(r.group()) && r.arrows() == 0, String.valueOf(r));
            r = b.row(mixedKey);
            check(city + ": a site the city and a landlord both pay for lists both, the City blue and Landlords purple, and is the others', its bar purple",
                    r != null && r.tags().equals(List.of("City", "Landlords")) && r.tagColours().equals(List.of("MONEY", "BUSINESS")) && "theirs".equals(r.group())
                            && "BUSINESS".equals(r.barColour()) && r.arrows() == 0, String.valueOf(r));
        }

        // "Their order" is the others' group alone: every row under it has a payer other than the City, and no row of the city's has one.
        boolean theirs = true, cityOnly = true;
        for (RowView x : b.rows()) {
            if ("shells".equals(x.group())) continue;
            BuildingsStacks s = bm.stackOfKey(x.key());
            boolean demolition = s == null;
            boolean otherPayer = !demolition && s.payers().stream().anyMatch(p -> !"City".equals(p));
            if ("theirs".equals(x.group())) theirs &= otherPayer;
            else cityOnly &= !otherPayer;
        }
        check(city + ": \"their order\" is only on sites with a payer other than the City, and the city's group has none", theirs && cityOnly, b.order().toString());
        check(city + ": the group, the tag and the colour agree on every row: purple exactly where the group is theirs", b.rows().stream().filter(x -> !"shells".equals(x.group()))
                .allMatch(x -> "theirs".equals(x.group()) == "BUSINESS".equals(x.barColour()) && x.tagColours().stream().anyMatch(c -> "theirs".equals(x.group()) ? c.equals("BUSINESS") : c.equals("MONEY"))),
                b.rows().stream().map(x -> x.key() + ":" + x.group() + ":" + x.barColour() + ":" + x.tagColours()).toList().toString());
        out.printf("  section 5 in %s: %d red%n", city, fails - was);
    }

    /** A payer in the player's words, as the page says it. */
    static String payerLabel(String payer) {
        if (payer == null || "City".equals(payer)) return "City";
        if (Sectors.REAL_ESTATE.equals(payer)) return "Landlords";
        Sector s = g.getSectors().byKey(payer);
        return s == null ? payer : s.label();
    }

    /* ===== 6. Pull down ===== */

    static void pullDown(String city) throws Exception {
        int was = fails;
        section(6, "Pull down", city);
        open();
        BuildingManager bm = bm();
        // UX23 (CHECK 3): the young town stands builders' yards and no other depot, so the last of them is kept (PT1-M4) and Pull down's row says so: its depots are scrapped, as the
        // model's own checks scrap buildings (BuildingsStacks.removeQuantity()), and yards stood to YARDS.
        BuildingsTemplate yard = bm.getTemplateByName("Builders' Yard"), depot = bm.getTemplateByName("Construction Depot");
        long stood = FollowBench.fx(() -> {
            if (city.contains("young")) {
                bm.getStack(depot).removeQuantity(bm.getQuantity(depot.getId()));
                if (g.standingToDemolish(yard) < YARDS) bm.addStack(yard, YARDS - g.standingToDemolish(yard), true);
            }
            return g.standingToDemolish(yard);
        });
        b.openTab("Pull down");
        // It held: the page says it. It holds: Pull down's dock says it (the page in the panel is the list), and the find box is the dock's.
        check(city + ": Pull down's dock says to pick it on the map or find it here, and has the find box", b.dockedWords().stream().anyMatch(w -> w.equals("Pick it on the map, or find it here")) && b.find() != null
                && b.find().getPromptText().startsWith("Find a building"), b.dockedWords().toString());

        // The model's lists: the city's own and the buy-outs, by count.
        List<String[]> mine = new ArrayList<>(), theirs = new ArrayList<>();
        FollowBench.fx(() -> {
            for (BuildingsTemplate t : bm.getTemplates()) {
                if (t == null) continue;
                long n = g.demolishable(t);
                if (n <= 0) continue;
                if (g.isCitysToDemolish(t)) mine.add(new String[] {t.getName(), String.format("%,d", n), String.valueOf(n)});
                else if (g.isBuyOutable(t)) theirs.add(new String[] {t.getName(), String.format("%,d", n), String.valueOf(n)});
            }
            return null;
        });
        Comparator<String[]> byCount = Comparator.<String[]>comparingLong(s -> Long.parseLong(s[2])).reversed().thenComparing(s -> s[0]);
        mine.sort(byCount);
        theirs.sort(byCount);
        List<String[]> shown = b.picker();
        List<String> pageMine = new ArrayList<>(), pageTheirs = new ArrayList<>();
        String head = null;
        String cityHead = null, theirHead = null;
        for (String[] s : shown) {
            if (s[0].equals("head")) { head = s[1]; if (head.equals("city")) cityHead = s[2]; if (head.equals("theirs")) theirHead = s[2]; continue; }
            if (!s[0].equals("building")) continue;
            ("city".equals(head) ? pageMine : pageTheirs).add(s[1] + " " + s[2]);
        }
        List<String> wantMine = mine.stream().map(s -> s[0] + " " + s[1]).toList(), wantTheirs = theirs.stream().map(s -> s[0] + " " + s[1]).toList();
        check(city + ": THE CITY'S OWN lists the " + mine.size() + " kinds the city may pull down, by count, as written by the model's demolishable() and isCitysToDemolish()", pageMine.equals(wantMine),
                pageMine + " vs " + wantMine);
        check(city + ": ...its head counts them: \"THE CITY'S OWN · " + mine.size() + " KIND" + (mine.size() == 1 ? "" : "S") + "\"",
                ("THE CITY'S OWN · " + mine.size() + " KIND" + (mine.size() == 1 ? "" : "S")).equals(cityHead), String.valueOf(cityHead));
        check(city + ": BUSINESSES' AND LANDLORDS' lists the " + theirs.size() + " kinds bought out first (isBuyOutable()), by count", pageTheirs.equals(wantTheirs)
                && "BUSINESSES' AND LANDLORDS' · BOUGHT OUT FIRST".equals(theirHead), pageTheirs + " vs " + wantTheirs + " " + theirHead);
        check(city + ": fixture: the city has kinds of both to pull down and to buy out", !mine.isEmpty() && !theirs.isEmpty(), mine.size() + " " + theirs.size());

        // UX23 (CHECK 3): fewer can go than stand where the model keeps some back (the builders' last depot, the port that links an island), and the row says why in the
        // model's words, while a row with none kept back says nothing.
        List<String[]> heldBack = new ArrayList<>();
        int[] keptBack = { 0, 0 };
        FollowBench.fx(() -> {
            List<String[]> both = new ArrayList<>(mine);
            both.addAll(theirs);
            for (String[] s : both) {
                BuildingsTemplate t = bm.getTemplateByName(s[0]);
                String why = g.demolishHeldBack(t);
                if (why != null) {
                    keptBack[0]++;
                    // The builders' last depot keeps one back: one fewer can go than stand.
                    if (Game.LAST_DEPOT_WORDS.equals(why) && g.demolishable(t) != g.standingToDemolish(t) - 1) keptBack[1]++;
                }
                heldBack.add(new String[] {s[0], why == null ? null : String.format("%,d of %,d can go: %s", g.demolishable(t), g.standingToDemolish(t), why)});
            }
            return null;
        });
        int sayingWrong = 0;
        StringBuilder wrongRows = new StringBuilder();
        for (String[] row : heldBack) {
            String said = b.heldLine(row[0]);
            if (!java.util.Objects.equals(said, row[1])) {
                sayingWrong++;
                wrongRows.append(" [").append(row[0]).append(": ").append(said).append(" for ").append(row[1]).append(']');
            }
        }
        check(city + ": a row says why fewer can go than stand, as the model does, and one with none kept back says nothing (" + keptBack[0] + " kept back of " + heldBack.size() + ")",
                sayingWrong == 0 && keptBack[1] == 0, sayingWrong + " wrong" + wrongRows);
        check(city + ": fixture: the young town's builders' last depot is kept back, so its yards say \"N of M can go: " + Game.LAST_DEPOT_WORDS + "\"",
                !city.contains("young") || Objects.equals(String.format("%,d of %,d can go: %s", stood - 1, stood, Game.LAST_DEPOT_WORDS), b.heldLine("Builders' Yard")), keptBack[0] + " kept back, said " + b.heldLine("Builders' Yard") + ", " + stood + " yards and "
                        + FollowBench.fx(() -> bm.getQuantity(bm.getTemplateByName("Construction Depot").getId())) + " depots stand");

        // The find box narrows both lists.
        String word = mine.isEmpty() ? "road" : mine.get(0)[0].substring(0, Math.min(4, mine.get(0)[0].length())).toLowerCase();
        b.type(word);
        List<String> narrowed = new ArrayList<>();
        for (String[] s : b.picker()) if (s[0].equals("building")) narrowed.add(s[1]);
        List<String> wantNarrow = new ArrayList<>();
        for (String[] s : mine) if (s[0].toLowerCase().contains(word)) wantNarrow.add(s[0]);
        for (String[] s : theirs) if (s[0].toLowerCase().contains(word)) wantNarrow.add(s[0]);
        check(city + ": the find box (\"" + word + "\") keeps the kinds whose name has it, in both lists", narrowed.equals(wantNarrow) && word.equals(b.found()), narrowed + " vs " + wantNarrow);
        b.type("");

        // A pick opens the staging card.
        String own = mine.isEmpty() ? null : mine.get(0)[0], buy = theirs.isEmpty() ? null : theirs.get(0)[0];
        for (String name : new String[] {own, buy}) {
            if (name == null) continue;
            boolean buyOut = name.equals(buy) && !name.equals(own);
            boolean picked = b.pickRow(name, false);
            List<String> card = b.dockedWords();
            check(city + ": picking " + name + " opens its staging card, in the dock, with what it would do, its cost and its buttons",
                    picked && name.equals(b.picked()) && card.contains((buyOut ? "Buy out and demolish " : "Demolish ") + name) && card.contains("WHAT IT WOULD DO")
                            && card.contains("Cost to clear the site") && card.contains("Takes") && (buyOut ? card.contains("The owner is paid") : !card.contains("The owner is paid"))
                            && b.buttons().contains("Discard") && b.buttons().stream().anyMatch(s -> s.startsWith(buyOut ? "Buy out and demolish " : "Demolish ")),
                    b.picked() + " " + card.subList(0, Math.min(14, card.size())));
            boolean back = b.pressButton("Discard");
            check(city + ": Discard puts the list back: nothing picked, the find box and the kinds on the page", back && b.picked() == null && b.find() != null && b.picker().size() > 2, String.valueOf(b.picked()));
        }
        out.printf("  section 6 in %s: %d red%n", city, fails - was);
    }

    /* ===== 8. Pull down docked beside the panel (UX23, slice 18) ===== */

    static void docked(String city) throws Exception {
        int was = fails;
        section(8, "Pull down docked beside the panel", city);
        b.fresh();
        b.size(1920, 1080);
        b.open();
        check(city + ": the list on its own docks nothing", b.docked() == null && b.dockedWords().isEmpty() && b.words().contains("THE QUEUE"), String.valueOf(b.docked()));
        b.openTab("Pull down");
        List<String> dock = b.dockedWords();
        check(city + ": Pull down in the panel docks beside the list under its head \"Construction › Pull down\", the list of sites still the page, the path line's button reading \"" + ConstructionBench.away() + "\"",
                "panel".equals(b.mode()) && ConstructionBench.PULL_DOCK.equals(b.docked()) && "Construction › Pull down".equals(b.dockHead()) && b.words().contains("THE QUEUE")
                        && b.pathWords().contains(ConstructionBench.away()), b.mode() + " " + b.docked() + " " + b.dockHead() + " " + b.pathWords());
        check(city + ": ...the dock holds the pick-it-on-the-map line, the find box and the kinds (THE CITY'S OWN), and the page under it none of them",
                dock.contains("Pick it on the map, or find it here") && b.find() != null && dock.stream().anyMatch(w -> w.startsWith("THE CITY'S OWN · ") && w.contains("KIND")) && b.picker().size() > 2
                        && b.words().stream().noneMatch(w -> (w.startsWith("THE CITY'S OWN · ") && w.contains("KIND")) || w.startsWith("Pick it on the map")), dock.toString());
        String own = pickable(false);
        if (own != null) {
            boolean picked = b.pickRow(own, false);
            List<String> card = b.dockedWords();
            check(city + ": a pick (" + own + ") puts its staging card in the dock in the kinds' place: Demolish and Discard in the dock, the kinds gone from it, the list of sites still the page",
                    picked && ConstructionBench.STAGED_DOCK.equals(b.docked()) && own.equals(b.picked()) && card.contains("Demolish " + own) && card.contains("WHAT IT WOULD DO")
                            && b.buttons().contains("Discard") && card.stream().noneMatch(w -> w.startsWith("THE CITY'S OWN · ") && w.contains("KIND")) && b.words().contains("THE QUEUE") && "Construction › Pull down".equals(b.dockHead()),
                    b.docked() + " " + b.picked() + " " + card.subList(0, Math.min(8, card.size())));
            boolean back = b.pressButton("Discard");
            check(city + ": Discard brings the kinds back in the dock: nothing picked, the picker's page, the find box and the kinds, no staging card",
                    back && b.picked() == null && ConstructionBench.PULL_DOCK.equals(b.docked()) && b.find() != null && b.picker().size() > 2 && b.dockedWords().stream().noneMatch(w -> w.equals("WHAT IT WOULD DO")),
                    b.docked() + " " + b.picked());
        }
        boolean closed = b.closeDock();
        check(city + ": the dock's × puts Pull down away: the list alone, nothing docked, the head's Pull down back on the path line",
                closed && ConstructionBench.list().equals(b.tab()) && b.docked() == null && b.dockedWords().isEmpty() && b.pathWords().contains("Pull down") && b.words().contains("THE QUEUE"),
                closed + " " + b.tab() + " " + b.docked());
        b.openTab("Pull down");
        b.wide();
        List<String> wide = b.words();
        check(city + ": laid wide Pull down is the page as it was: nothing docked, its line, find box and kinds on the page, the list of sites gone from it",
                "wide".equals(b.mode()) && b.docked() == null && b.dockedWords().isEmpty() && b.find() != null && wide.contains("Pick it on the map, or find it here") && !wide.contains("THE QUEUE") && b.picker().size() > 2,
                b.mode() + " " + b.docked());
        b.fold();
        check(city + ": ...and folded back to the panel it docks again", "panel".equals(b.mode()) && ConstructionBench.PULL_DOCK.equals(b.docked()) && b.words().contains("THE QUEUE"), b.mode() + " " + b.docked());
        if (own != null) {
            b.fresh();
            b.size(1920, 1080);
            b.open();
            b.pullDownOn(own);
            List<String> card = b.dockedWords();
            check(city + ": the map card's Pull down (pullDownOn " + own + ") lands docked with the kind picked and staged, nothing pulled down",
                    ConstructionBench.pullDown().equals(b.tab()) && ConstructionBench.STAGED_DOCK.equals(b.docked()) && own.equals(b.picked()) && card.contains("Demolish " + own) && b.words().contains("THE QUEUE")
                            && b.pathWords().contains(ConstructionBench.away()), b.tab() + " " + b.docked() + " " + b.picked());
        }
        out.printf("  section 8 in %s: %d red%n", city, fails - was);
    }

    /* ===== 7. kept ===== */

    static void kept(String city) throws Exception {
        int was = fails;
        section(7, "kept", city);
        open();
        List<String> keys = b.rows().stream().map(RowView::key).toList();
        Object[][] before = new Object[keys.size()][];
        for (int i = 0; i < keys.size(); i++) before[i] = new Object[] {keys.get(i), b.rowNode(keys.get(i))};
        double[] at = b.scroll();
        double put = at == null ? 0 : Math.min(at[1] / 2, 400);
        if (at != null && at[1] > 0) b.scrollTo(put);
        double[] stood = b.scroll();
        KeptScrollReading listWords = b.frame.scrollReading();
        quietly(() -> b.month());
        List<String> nowKeys = b.rows().stream().map(RowView::key).toList();
        int same = 0, stayed = 0;
        for (Object[] row : before) {
            if (!nowKeys.contains((String) row[0])) continue;
            stayed++;
            if (row[1] != null && row[1] == b.rowNode((String) row[0])) same++;
        }
        check(city + ": a month played keeps the list's rows as the same nodes (" + same + " of the " + stayed + " that stand)", stayed == same, same + " of " + stayed);
        double[] after = b.scroll();
        if (at != null && at[1] > 0 && stood != null && after != null && after[1] >= stood[0]) {
            var held = b.frame.wordsHeld(listWords, 2);
            check(city + ": ...and the list holds a surviving unique word after the month (" + held.witness() + ")",
                    held.witness() != null && held.lost() == null, held.lost());
        } else {
            out.println("  (the list does not reach where it was scrolled to after the month in this city: its sites finish within it; Pull down's scroll is held below)");
        }
        // A month may change the rows above the window; keep the words being read in the laptop's taller list.
        b.size(1536, 864);
        b.openTab("Pull down");
        double[] list = b.scroll();
        if (list != null && list[1] > 0) {
            double to = Math.min(list[1] / 2, 400);
            b.scrollTo(to);
            double[] left = b.scroll();
            KeptScrollReading pullWords = b.frame.scrollReading();
            quietly(() -> b.month());
            double[] now = b.scroll();
            var held = b.frame.wordsHeld(pullWords, 2);
            check(city + ": Pull down holds a surviving unique word after a month (" + held.witness() + "; "
                            + String.format("%.0f", left[0]) + " px before, " + (now == null ? "none" : String.format("%.0f", now[0])) + " after)",
                    now != null && held.witness() != null && held.lost() == null, held.lost());
        } else {
            out.println("  (Pull down does not scroll in this city at 1536 x 864: no scroll to keep)");
        }
        b.size(1920, 1080);
        // Pull down's find box.
        b.openTab("Pull down");
        b.type("road");
        Object box = b.find();
        quietly(() -> b.month());
        check(city + ": Pull down's find box is the node it was after a month, with what was typed in it, and the list still narrowed",
                box != null && box == b.find() && "road".equals(b.found()) && b.picker().stream().filter(s -> s[0].equals("building")).allMatch(s -> s[1].toLowerCase().contains("road")),
                b.found() + " " + (box == b.find()));
        b.type("");
        out.printf("  section 7 in %s: %d red%n", city, fails - was);
    }
}
