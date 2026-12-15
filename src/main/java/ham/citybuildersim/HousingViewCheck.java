package ham.citybuildersim;

import ham.citybuildersim.HousingInventory.Key;
import ham.citybuildersim.HousingInventory.Owner;
import ham.citybuildersim.HousingPicture.Part;
import ham.citybuildersim.HousingView.Form;
import ham.citybuildersim.HousingView.Home;
import ham.citybuildersim.HousingView.View;
import ham.citybuildersim.RefineryView.Place;

import java.io.PrintStream;
import java.lang.reflect.Method;
import java.lang.reflect.RecordComponent;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;

/**
 * The Real Estate page's homes as figures and as a picture (REU1): HousingView's every figure against the getter it reads, and
 * HousingPicture's boxes to scale and its words against those figures, each on a city built to cause the condition.
 *
 * WHY. HousingView sums the model's getters and HousingPicture lays the sums out; neither holds a formula of its own, so the ways
 * they go wrong are a figure read from the wrong place, a form's homes that do not add up, a bar not drawn to the one scale, a
 * pictogram or a box for each home (a hundred thousand of them in a big city), a parking pool that does not reconcile
 * (S = I + L + V), a figure that changes when the same city is saved and loaded, and a word that does not say the figure beside
 * it. Jerus asked for Industry-style "pictograms and stuff" (2026-11-20, study RES1, star 4): aggregate, proportional,
 * labelled with their counts.
 *
 * What this has to prove (docs/queue/REU1.md; every fixture CAUSES its condition before the view is read):
 *  1. an empty city draws nothing: no form, no box, mark or word, a height of nothing, and every count in the strip reads 0;
 *  2. in a mixed city every form's classes add to its homes and to the buildings' doors, the forms add to the inventory's and the
 *     building manager's homes, each class's four owners' titles, lived-in homes and listings are the inventory's own, and reading
 *     the page changes nothing (the mixed city, and the played village of HomeMarketCheck.costCity beside it);
 *  3. the market's figures per class are HousingMarket's and HomeMarket's rows, the owners' charge is HomeMarket.charge(), who
 *     the month left out is HousingMarket's result and the books are the landlords' statement;
 *  4. the picture is to scale: every part's box is its homes times the one scale, the parts of a form add to its homes, what is
 *     listed lies inside its part, what is on site follows them, the widest bar fills the room, the legend adds to the city, and
 *     a form is ONE mark, never a mark or a box for each home;
 *  5. a city of four times the buildings of the same forms draws the same marks and boxes at a smaller scale;
 *  6. a parking shortage: S = I + L + V in every pool and in the view's sums, the cars with no bay are counted, the bays' boxes
 *     are to their own scale and the parking cell's rows read the pools;
 *  7. homes listed for sale: the rows are Real Estate's ordinary lots, its exits and the cohorts, each row's ask and age a model
 *     row's, and they are the inventory's listings but for a household's own (no step of the model makes one: the fixture does,
 *     hatched in the owners' parts and counted in the cell, with no row, having no ask or age); they add no door, the page
 *     writes the first rows and sums the rest, and the legend's hatching and the For sale cell count the homes listed once;
 *  8. a form its households own whole: Real Estate holds none of it, its common account is whole and its due is the owners', the
 *     month's budget is conserved between the owners' part and Real Estate's, and the account's due is what commonDue() says;
 *  9. a city saved and loaded reads as the city that saved, but for the three things that are live;
 * 10. the words: the strip's rows and the table's lines carry the view's figures as HousingPicture writes them;
 * 11. (HO5) who owns their home is the cells': HousingView.owning() against HouseholdBalance's cells and the inventory's titles, on the
 *     played village and on the trading one (HomeMarketCheck's village of section 45 in a month its established retire);
 * 12. (HO5) the home market as the people meet it: the mean price, the month's sales, what stands listed, pay and mortgage rates, and
 *     the stage traders' flows with HO2's laws (bought + kept = seeking; the homes put up to trade = the homes bought);
 * 13. (HO5) the bank's card and mortgage books against the Bank's own getters, the mortgage book reconciled to what the owners and the
 *     cohorts owe, and a defaulted home sold. Reading the homes changes nothing, and a saved and loaded city reads the same.
 */
public class HousingViewCheck {

    static int fails = 0;
    static int checks = 0;

    /** The width every picture here is laid out at (the pane's own, wide enough that nothing is clamped). */
    static final double WIDTH = 1480;

    /** Structures of every form in the base mixed city, and the factor the larger one has (section 5). */
    static final int BASE = 10, SCALE_UP = 4;

    static void check(String label, boolean ok) {
        checks++;
        if (!ok) fails++;
        System.out.printf("%-110s %s%n", label, ok ? "OK" : "FAIL");
    }

    /** Fails with the first offender's words, or passes when there is none. */
    static void expect(String label, String firstBad) {
        check(firstBad == null ? label : label + " -- first off: " + firstBad, firstBad == null);
    }

    static void same(String label, double got, double want) {
        check(String.format("%s (%.9g, want %.9g)", label, got, want), Math.abs(got - want) <= 1e-12 * Math.max(1, Math.abs(want)));
    }

    static void close(String label, double got, double want, double rel) {
        check(String.format("%s (%.9g, want %.9g)", label, got, want), Math.abs(got - want) <= rel * Math.max(1, Math.abs(want)));
    }

    /** Two counts of homes, bays or households that are one count (HousingView's own dust). */
    static boolean near(double a, double b) { return Math.abs(a - b) <= HousingView.DUST * Math.max(1, Math.abs(b)); }

    /** Two pixel widths that are one width. */
    static boolean rel(double a, double b) { return Math.abs(a - b) <= 1e-6 * Math.max(1, Math.abs(b)); }

    static void section(String title) {
        System.out.println("\n--- " + title + " ---");
    }

    public static void main(String[] args) {
        long t0 = System.currentTimeMillis();
        section("1: an empty city draws nothing");
        run(HousingViewCheck::empty);

        // The two played cities every section reads beside its own fixtures: the mixed one (a month played, titles spread over every owner,
        // buildings on site) and the village of HomeMarketCheck.costCity (four months of households buying, rents, bills and cohorts of every kind).
        Game mixed = null, played = null;
        try { mixed = mixed("housing-view-mixed", 1, false); } catch (RuntimeException e) { thrown("the mixed city", e); }
        try { played = traded("housing-view-played"); } catch (RuntimeException e) { thrown("the played city", e); }
        final Game m = mixed, t = played;
        if (m != null) {
            section("2: the counts are the inventory's");
            run(() -> counts(m, true));
            if (t != null) run(() -> counts(t, false));
            section("3: the market's figures, who is left out and the books are the model's");
            run(() -> market(m, false));
            if (t != null) run(() -> market(t, true));
            section("4: the picture is to scale: a box a part, one mark a form");
            run(() -> toScale(m));
            if (t != null) run(() -> toScale(t));
        }

        section("5: more buildings of the same forms make no more shapes");
        run(() -> scaling(m));

        section("6: a parking shortage: S = I + L + V and the cars with no bay");
        run(() -> parking(m, t));

        Game unsold = null;
        try { unsold = mixed("housing-view-unsold", 1, true); } catch (RuntimeException e) { thrown("the unsold city", e); }
        final Game u = unsold;
        section("7: homes listed for sale are Real Estate's lots, its exits and the cohorts, and add no door");
        if (u != null) run(() -> listings(u));
        if (t != null) run(() -> listingRows(t, "the played city"));

        section("8: a form its households own whole");
        run(HousingViewCheck::owned);

        section("9: a city saved and loaded reads as the city that saved");
        if (m != null) run(() -> reload("the mixed city", m));
        if (u != null) run(() -> reload("the unsold city", u));
        if (t != null) run(() -> reload("the played city", t, true));

        section("10: the words carry the view's figures");
        if (m != null) run(() -> words(m));
        if (t != null) run(() -> words(t));

        // HO5: the households' homes, on the played village and on the village of HomeMarketCheck section 45 in a month its established retire
        // (stage movers, traders seeking another door).
        Game trading = null;
        try { trading = trading("housing-view-trading"); } catch (RuntimeException e) { thrown("the trading city", e); }
        final Game tr = trading;
        section("11: who owns their home is the cells' (HO5)");
        if (t != null) run(() -> pureHomes(t, "the played city"));
        if (t != null) run(() -> owning(t, "the played city"));
        if (tr != null) run(() -> owning(tr, "the trading city"));
        if (t != null) run(() -> lostArrears(t, "the played city"));

        section("12: the home market as the people meet it (HO5)");
        if (t != null) run(() -> meeting(t, "the played city", false));
        if (tr != null) run(() -> meeting(tr, "the trading city", true));
        run(HousingViewCheck::noSale);

        section("13: the bank's card and mortgage books (HO5)");
        if (t != null) run(() -> lending(t, "the played city", false));
        if (tr != null) run(() -> lending(tr, "the trading city", true));
        if (t != null) run(() -> defaultSold(t, "the played city"));

        System.out.printf("%n%d checks, %d failed, %.0f s%n", checks, fails, (System.currentTimeMillis() - t0) / 1000.0);
        System.exit(fails > 0 ? 1 : 0);
    }

    static void run(Runnable section) {
        try { section.run(); } catch (RuntimeException e) { thrown("this section", e); }
    }

    static void thrown(String what, RuntimeException e) {
        e.printStackTrace(System.out);
        check(what + " ran to its end, and threw " + e, false);
    }

    /* ================ the cities ================ */

    static HousingInventory inv(Game g) { return g.getBuildingManager().getHousingInventory(); }

    static HousingChoice.Demand planner(int k) { return new HousingChoice.Demand("planner-adults", 80.0 * k, 2, 0, true, 0, false, 1000); }

    /** A founded game on a scratch folder with every housing form taken down: no home stands and none is on site. */
    static Game emptyCity() {
        PrintStream was = System.out;
        System.setOut(ParkingCheck.QUIET);
        try {
            Game g = new Game(GameFiles.scratch("housing-view-empty"));
            g.run();
            BuildingManager bm = g.getBuildingManager();
            for (BuildingsTemplate t : bm.getTemplates())
                if (t.getHousingRecipe() != null && bm.getQuantity(t.getId()) > 0) bm.retire(t, bm.getQuantity(t.getId()));
            return g;
        } finally { System.setOut(was); }
    }

    /**
     * Every housing form standing, base x k structures of each, priced and pooled (HomeMarketCheck.homeCity), one month played so
     * that the landlords have a statement and the market has traded, the demand planner x k struck again so that Real Estate has
     * homes let, then the titles spread over every owner and some of every owner's homes listed; three forms with buildings on
     * site. With `unsold`, Real Estate's exits (ordinary and distressed, one marked down a month) and the cohorts of every kind
     * that must sell are put up as well, and listed.
     */
    static Game mixed(String label, int k, boolean unsold) {
        Game g = HomeMarketCheck.homeCity(label, BASE * k, gg -> List.of(planner(k)));
        ParkingCheck.hold(g);
        ParkingCheck.play(g, 0);
        PrintStream was = System.out;
        System.setOut(ParkingCheck.QUIET);
        try {
            var re = g.getSectors().realEstate();
            re.housingMarket().clear(g, List.of(planner(k)));
            re.parking().month(g, HouseholdBalance.HousingRoute.NONE);
            g.getEconomyManager().updateHousing();
        } finally { System.setOut(was); }
        HousingInventory inv = inv(g);
        BuildingManager bm = g.getBuildingManager();
        for (HousingInventory.Stock s : inv.stock()) {
            if (!(s.structures() > 0)) continue;
            Key key = s.key();
            double a = inv.vacant(key, Owner.REAL_ESTATE) / 8;
            if (!(a > 0)) continue;
            HomeMarketCheck.giveTitles(g, key, a / 2);                        // lived in by their owners
            inv.transfer(key, Owner.REAL_ESTATE, Owner.HOUSEHOLD, a / 2, 0);  // owned and empty
            inv.transfer(key, Owner.REAL_ESTATE, Owner.ESTATE, a, 0);
            inv.transfer(key, Owner.REAL_ESTATE, Owner.OUTBOUND, a, 0);
            inv.list(key, Owner.HOUSEHOLD, Math.min(inv.vacant(key, Owner.HOUSEHOLD), a / 8), Math.min(inv.occupied(key, Owner.HOUSEHOLD), a / 8));
            inv.list(key, Owner.ESTATE, a / 4, 0);
            inv.list(key, Owner.OUTBOUND, a / 4, 0);
            inv.list(key, Owner.REAL_ESTATE, inv.vacant(key, Owner.REAL_ESTATE) / 4, inv.occupied(key, Owner.REAL_ESTATE) / 2);
        }
        int i = 0;
        for (HousingForms.Form f : HousingForms.ALL) if (i++ % 5 == 2) bm.addStack(bm.getTemplate(f.id()), 3L * k, false);
        if (unsold) putUp(g);
        // Titles moved by hand carry no book value to deduct from Real Estate's books; the month's own push of the sectors' book values is run
        // now, as the month's end runs it, so that the city that saves and the city that loads read one balance sheet.
        g.getEconomyManager().pushBalanceSheetInputs();
        View now = HousingView.of(g);
        System.out.printf("   %s: %,d homes in %,d buildings, %,d more homes on site; Real Estate holds %.0f, households %.0f, estates and leavers %.0f%n",
                label, inv.homes(), now.buildings(), inv.pipelineHomes(), now.realEstate().owned(), now.household().owned(), now.mustSell().owned());
        return g;
    }

    /**
     * The played village of HomeMarketCheck.costCity (RES-HO1: households buying for four months, rents and bills, estates', leavers',
     * defaults' and spare homes' cohorts of two classes at ages), listed at the quotes and its books pushed as the month's end pushes them.
     */
    static Game traded(String label) {
        Game g = HomeMarketCheck.costCity(label);
        HomeMarket hm = HomeMarketCheck.marketOf(g);
        PrintStream was = System.out;
        System.setOut(ParkingCheck.QUIET);
        try {
            hm.list(g, hm.infos(g));
            g.getEconomyManager().pushBalanceSheetInputs();
        } finally { System.setOut(was); }
        View now = HousingView.of(g);
        System.out.printf("   %s: %,d homes in %,d buildings, %,d more on site; Real Estate holds %.0f, households %.0f, estates and leavers %.0f; %d listings%n",
                label, now.inventoryHomes(), now.buildings(), now.inventoryOnSite(), now.realEstate().owned(), now.household().owned(), now.mustSell().owned(), now.listings().size());
        return g;
    }

    /** Real Estate's exits and the cohorts of every kind, listed, in forms and classes of their own. */
    static void putUp(Game g) {
        HousingInventory inv = inv(g);
        BuildingManager bm = g.getBuildingManager();
        HomeMarket hm = HomeMarketCheck.marketOf(g);
        hm.setHouseholdBuying(false);                                          // listed to nobody: what is put up stays up
        List<HousingForms.Form> forms = HousingForms.ALL;
        Set<Integer> exitForms = new HashSet<>();
        for (int i = 0; i < 6; i++) {
            exitForms.add(forms.get(i).id());
            hm.exit(g, bm.getTemplate(forms.get(i).id()), 3, i < 4 ? HomeMarket.Intent.ORDINARY : HomeMarket.Intent.DISTRESSED);
        }
        PrintStream was = System.out;
        System.setOut(ParkingCheck.QUIET);
        try {
            hm.list(g, hm.infos(g));                                           // the asks struck at the quotes
            hm.markAsksDown();                                                 // a month unsold: a month older and a markdown cheaper
            hm.exit(g, bm.getTemplate(forms.get(0).id()), 2, HomeMarket.Intent.ORDINARY);   // fresh homes beside the older row
            HomeMarket.Snapshot sn = hm.snapshot();
            String cell = g.getHouseholdBalance().cells().get(0).key();
            HomeMarket.Kind[] kinds = HomeMarket.Kind.values();
            int[] ages = {3, 5, 8, 1};
            int n = 0;
            for (HousingInventory.Stock s : inv.stock()) {
                if (!(s.structures() > 0) || exitForms.contains(s.key().recipe()) || n >= 12) continue;
                HomeMarket.Kind kind = kinds[n % kinds.length];
                Owner owner = kind == HomeMarket.Kind.ESTATE ? Owner.ESTATE : Owner.OUTBOUND;
                double homes = inv.owned(s.key(), owner) / 2;
                if (!(homes > 0)) continue;
                HomeMarket.Cohort c = new HomeMarket.Cohort();
                c.kind = kind;
                c.cell = kind == HomeMarket.Kind.OUTBOUND ? null : cell;
                c.recipe = s.key().recipe();
                c.dwelling = s.key().dwelling();
                c.homes = homes;
                c.age = ages[n % ages.length];
                sn.cohorts.add(c);
                n++;
            }
            hm.restore(sn);
            hm.list(g, hm.infos(g));
        } finally { System.setOut(was); }
    }

    /** RES4's shortage: four C08 and no other housing, the migrants come, every household motorised, four months. */
    static Game parkingShort() {
        Game g = ParkingCheck.ownerFreeCity("housing-view-parking");
        ParkingCheck.keepOnly(g, "C08");
        check("fixture: 4 C08 stand and no other housing does", ParkingCheck.build(g, "C08", 4, true));
        g.getCohorts().migrate(450);
        for (int i = 0; i < 4; i++) ParkingCheck.play(g, ParkingCheck.ALL_CARS);
        return g;
    }

    /** The city saved to slot 10 of its own scratch folder and loaded into a new game, quietly. */
    static Game twin(Game g, String why) {
        PrintStream was = System.out;
        System.setOut(ParkingCheck.QUIET);
        Game back = null;
        boolean saved = false;
        try {
            saved = g.saveGame(10, why).ok;
            back = new Game(g.getGameFiles());
            back.loadGameSave(10);
        } finally { System.setOut(was); }
        check("the city saves (" + why + ") and loads at the month it was saved in", saved && back.getLoadFailure() == null && back.getMonth() == g.getMonth());
        return back;
    }

    /* ================ helpers over the picture ================ */

    static Map<String, Place> placesOf(IndustryPicture.Picture p) {
        Map<String, Place> out = new LinkedHashMap<>();
        for (Place pl : p.places()) out.put(pl.key(), pl);
        return out;
    }

    static String figure(List<IndustryPicture.Cell> cells, String cell, String label) {
        for (IndustryPicture.Cell c : cells) if (c.name().equals(cell))
            for (IndustryPicture.Row r : c.rows()) if (r.label().equals(label)) return r.figure();
        return null;
    }

    static Form formOf(View v, int recipe) {
        for (Form f : v.forms()) if (f.recipe() == recipe) return f;
        return null;
    }

    /* ================ 1 ================ */

    static void empty() {
        Game g = emptyCity();
        HousingInventory inv = inv(g);
        check("fixture: no home stands (" + inv.homes() + ") and none is on site (" + inv.pipelineHomes() + ")", inv.homes() == 0 && inv.pipelineHomes() == 0);
        View v = HousingView.of(g);
        check("a city with no home is not drawn: " + v.forms().size() + " forms", !v.drawn() && v.forms().isEmpty());
        check("...it counts no home standing (" + v.homes() + ", the inventory's " + v.inventoryHomes() + ") or on site ("
                + v.onSiteHomes() + ", " + v.inventoryOnSite() + ")", v.homes() == 0 && v.inventoryHomes() == 0 && v.onSiteHomes() == 0
                && v.inventoryOnSite() == 0 && v.buildings() == 0 && v.onSite() == 0);
        IndustryPicture.Picture p = HousingPicture.picture(v, WIDTH);
        check("its picture has no box, mark, word or place (" + p.boxes().size() + ", " + p.marks().size() + ", " + p.words().size() + ", "
                + p.places().size() + ") and a height of " + p.height(), p.boxes().isEmpty() && p.marks().isEmpty() && p.words().isEmpty()
                && p.places().isEmpty() && p.height() == 0 && p.empty());
        check("...no scale (" + p.scale() + ") and no scale in words (\"" + HousingPicture.scaleWords(p) + "\")", p.scale() == 0 && HousingPicture.scaleWords(p).isEmpty());
        check("...and the words under its heading say no home stands: \"" + HousingPicture.subWords(v) + "\"",
                HousingPicture.subWords(v).toLowerCase().contains("no home"));
        check("...and the card's reason says so: \"" + HousingPicture.emptyWords(v) + "\"", HousingPicture.emptyWords(v).toLowerCase().contains("no home"));
        int counted = 0;
        String bad = null;
        List<IndustryPicture.Cell> cells = HousingPicture.strip(v);
        for (IndustryPicture.Cell c : cells) for (IndustryPicture.Row r : c.rows())
            if (r.figure().matches("<?[0-9,.]+")) {
                counted++;
                if (!r.figure().equals(HousingPicture.count(0)) && bad == null) bad = c.name() + ", " + r.label() + " reads " + r.figure();
            }
        expect("every count in the strip's " + cells.size() + " cells reads " + HousingPicture.count(0) + " (" + counted + " counts read)", bad);
        check("...and there are counts to read, so the check is not vacuous (" + counted + ")", counted > 0);
        bad = null;
        for (IndustryPicture.Cell c : cells) if (!c.bar().isEmpty()) bad = c.name() + " draws a bar of " + c.bar().size() + " parts for nothing";
        expect("...and no cell draws a bar for nothing", bad);
    }

    /* ================ 2 ================ */

    /** What the page reads, in the saved forms of the four models it reads: the home market, the parking, the housing market and the titles. */
    static String stateOf(Game g) {
        var re = g.getSectors().realEstate();
        return HomeMarketCheck.jsonOf(new Object[] {re.homeMarket().snapshot(), re.parking().forSave(), re.housingMarket().forSave(), inv(g).forSave()});
    }

    /** Reading the page changes nothing (HousingView and HousingPicture are pure), and reads the same twice. */
    static void pure(Game g, String which) {
        String before = stateOf(g);
        View v = HousingView.of(g);
        IndustryPicture.Picture p = HousingPicture.picture(v, WIDTH);
        HousingPicture.strip(v);
        HousingPicture.table(v);
        HousingPicture.listingLines(v);
        check(which + ": reading the view and laying out its picture, strip and table changes no home market, parking, housing market or title", before.equals(stateOf(g)));
        check("...and the view of it again is the view, and its picture the picture (value by value)", v.equals(HousingView.of(g)) && p.equals(HousingPicture.picture(HousingView.of(g), WIDTH)));
        long t0 = System.nanoTime();
        for (int i = 0; i < 20; i++) HousingView.of(g);
        System.out.printf("   %s: the view takes %.1f ms to read (%d forms, %d accounts)%n", which, (System.nanoTime() - t0) / 20e6, v.forms().size(), g.getSectors().realEstate().homeMarket().accounts().size());
    }

    static void counts(Game g, boolean fixture) {
        HousingInventory inv = inv(g);
        View v = HousingView.of(g);
        Map<Key, HousingInventory.Stock> stock = new HashMap<>();
        for (HousingInventory.Stock s : inv.stock()) stock.put(s.key(), s);
        if (fixture) check("fixture: the mixed city draws " + v.forms().size() + " forms with " + HousingPicture.count(v.homes()) + " homes and "
                + HousingPicture.count(v.onSiteHomes()) + " on site", v.drawn() && v.forms().size() > 1 && v.homes() > 0 && v.onSiteHomes() > 0);
        if (fixture) for (Part p : Part.values())
            check("fixture: the city holds " + HousingPicture.count(p.of(v)) + " homes " + p.words + ", " + HousingPicture.count(p.listed(v)) + " of them listed",
                    p.of(v) > HousingView.DUST && p.listed(v) > HousingView.DUST);
        String bad = null;
        double sumForms = 0, sumSite = 0;
        long buildings = 0;
        int classes = 0;
        for (Form f : v.forms()) {
            double sum = 0, site = 0, doors = 0;
            for (Home h : f.classes()) {
                classes++;
                sum += h.homes();
                site += h.onSite();
                doors += h.perBuilding();
            }
            if (bad == null && !near(sum, f.homes())) bad = f.name() + "'s classes add to " + sum + ", its homes " + f.homes();
            if (bad == null && !near(f.buildings() * doors, f.homes())) bad = f.name() + ": " + f.buildings() + " buildings of " + doors + " doors, its homes " + f.homes();
            if (bad == null && !near(site, f.onSiteHomes())) bad = f.name() + "'s classes on site add to " + site + ", its " + f.onSiteHomes();
            if (bad == null && !near(f.onSite() * doors, f.onSiteHomes())) bad = f.name() + ": " + f.onSite() + " buildings on site of " + doors + " doors, its " + f.onSiteHomes();
            sumForms += f.homes();
            sumSite += f.onSiteHomes();
            buildings += f.buildings();
        }
        expect("each of " + v.forms().size() + " forms' classes (" + classes + ") add to its homes, and its buildings' doors to the same", bad);
        close("the forms' homes add to the view's homes", sumForms, v.homes(), HousingView.DUST);
        close("...which are the inventory's homes", v.homes(), inv.homes(), HousingView.DUST);
        check("...the view's own count of the inventory's homes is the inventory's (" + v.inventoryHomes() + " against " + inv.homes() + ")", v.inventoryHomes() == inv.homes());
        close("...and the building manager's total homes", v.homes(), g.getBuildingManager().getTotalHomes(), HousingView.DUST);
        close("the forms' homes on site add to the view's", sumSite, v.onSiteHomes(), HousingView.DUST);
        close("...which are the inventory's pipeline homes", v.onSiteHomes(), inv.pipelineHomes(), HousingView.DUST);
        check("...and the view's own count of them is the inventory's (" + v.inventoryOnSite() + " against " + inv.pipelineHomes() + ")", v.inventoryOnSite() == inv.pipelineHomes());
        check("the forms' buildings add to the view's (" + buildings + " against " + v.buildings() + ")", buildings == v.buildings());

        String owner = null, within = null, whole = null, site = null;
        double held = 0;
        for (Form f : v.forms()) for (Home h : f.classes()) {
            HousingInventory.Stock s = stock.get(h.key());
            Owner[] owners = Owner.values();
            HousingView.Tenure[] tenures = {h.realEstate(), h.household(), h.estate(), h.outbound()};
            double sum = 0;
            for (int i = 0; i < owners.length; i++) {
                Owner o = owners[i];
                HousingView.Tenure t = tenures[i];
                sum += t.owned();
                if (owner == null && (t.owned() != inv.owned(h.key(), o) || t.occupied() != inv.occupied(h.key(), o)
                        || t.listedVacant() != inv.listed(h.key(), o, false) || t.listedOccupied() != inv.listed(h.key(), o, true)))
                    owner = h.key() + " " + o + ": the view has " + t + ", the inventory owns " + inv.owned(h.key(), o) + " of which "
                            + inv.occupied(h.key(), o) + " lived in, " + inv.listed(h.key(), o, false) + " + " + inv.listed(h.key(), o, true) + " listed";
                if (within == null && (t.occupied() > t.owned() + HousingView.DUST || t.listed() > t.owned() + HousingView.DUST
                        || t.listedVacant() > t.vacant() + HousingView.DUST || t.listedOccupied() > t.occupied() + HousingView.DUST))
                    within = h.key() + " " + o + ": " + t;
                held += t.owned();
            }
            if (whole == null && (s == null || !near(sum, s.homes()))) whole = h.key() + ": the four owners hold " + sum + " of " + (s == null ? "no stock" : s.homes());
            if (site == null && (s == null || !near(h.onSite(), s.pipeline()))) site = h.key() + " on site: " + h.onSite();
        }
        expect("every class's four owners' titles, lived-in homes and listings are the inventory's own", owner);
        expect("...no owner's occupied or listed homes pass what it holds, and a listing stays inside the vacant or the lived-in homes", within);
        expect("...the four owners' titles of a class add to the stock's homes (" + HousingPicture.count(held) + " in all)", whole);
        expect("...and a class's homes on site are the stock's pipeline", site);
        pure(g, fixture ? "the mixed city" : "the played city");
        if (fixture) listedOnePage(v, "the mixed city");
    }

    /* ================ 3 ================ */

    static void market(Game g, boolean played) {
        var re = g.getSectors().realEstate();
        HousingMarket market = re.housingMarket();
        HomeMarket homes = re.homeMarket();
        View v = HousingView.of(g);
        Map<Key, HousingMarket.ClassState> states = new HashMap<>();
        for (HousingMarket.ClassState c : market.classes()) states.put(c.key(), c);
        String rent = null, sale = null, charge = null;
        int traded = 0, quoted = 0, rented = 0;
        for (Form f : v.forms()) for (Home h : f.classes()) {
            HousingMarket.ClassState c = states.get(h.key());
            double lt = c == null ? 0 : c.lastTrade, ask = c == null ? 0 : c.ask, q = c == null ? 0 : c.tradeQuantity;
            int stale = c == null ? 0 : c.stale;
            if (rent == null && (h.rent() != lt || h.rentAsk() != ask || h.let() != q || h.rentStale() != stale))
                rent = h.key() + ": the view has rent " + h.rent() + ", ask " + h.rentAsk() + ", let " + h.let() + ", stale " + h.rentStale() + "; the market " + lt + ", " + ask + ", " + q + ", " + stale;
            HomeMarket.ClassRow row = homes.classRow(h.key());
            double quote = row == null ? 0 : row.quote, last = row == null ? 0 : row.lastTrade, sold = row == null ? 0 : row.tradeQuantity, value = row == null ? 0 : row.tradeValue;
            int sst = row == null ? 0 : row.stale;
            if (sale == null && (h.quote() != quote || h.lastSale() != last || h.sold() != sold || h.soldValue() != value || h.saleStale() != sst))
                sale = h.key() + ": the view has quote " + h.quote() + ", last " + h.lastSale() + ", sold " + h.sold() + " for " + h.soldValue() + ", stale " + h.saleStale()
                        + "; the market " + quote + ", " + last + ", " + sold + ", " + value + ", " + sst;
            if (charge == null && !h.charge().equals(homes.charge(h.key()))) charge = h.key() + ": " + h.charge() + " against " + homes.charge(h.key());
            if (c != null && c.tradeQuantity > 0) rented++;
            if (row != null && row.quote > 0) quoted++;
            if (row != null && row.tradeQuantity > 0) traded++;
        }
        System.out.printf("   %d classes let doors this month, %d have a sale quote, %d sold homes%n", rented, quoted, traded);
        expect("every class's rent, ask, doors let and months stale are HousingMarket's class state", rent);
        expect("...its quote, last sale, homes sold, their value and months stale are HomeMarket's class row", sale);
        expect("...and its owner's charge is HomeMarket.charge()", charge);
        check("fixture: some class has a quote and a rent ask, so the figures are not all nothing (" + quoted + " quoted)", quoted > 0);

        HousingView.Left l = v.left();
        HousingChoice.Result r = market.result();
        check("who the month left out is HousingMarket's result: kept " + l.kept() + ", suitable " + l.suitable() + ", crowded " + l.crowded()
                        + ", too dear " + l.unaffordable() + ", no layout " + l.noSuitable() + ", unplaced " + l.unplaced(),
                l.kept() == r.kept() && l.suitable() == r.suitable() && l.crowded() == r.crowded() && l.unaffordable() == r.unaffordable()
                        && l.noSuitable() == r.noSuitable() && l.unplaced() == r.unplaced());
        check("...and its hosted " + l.hosted() + ", overcrowded " + l.overcrowded() + " (" + l.overcrowdedPeople() + " people), boarders " + l.boarders()
                        + " and sharing groups " + l.sharingGroups() + " are the market's",
                l.hosted() == market.hosted() && l.overcrowded() == market.overcrowded() && l.overcrowdedPeople() == market.overcrowdedPeople()
                        && l.boarders() == market.boarders() && l.sharingGroups() == market.sharingGroups());
        check("...the month it was struck is the market's (" + v.clearedMonth() + ")", v.clearedMonth() == market.clearedMonth());

        books(g, v, played ? "the played city" : "the mixed city");
        HouseholdBalance hb = g.getHouseholdBalance();
        HousingView.Bills bl = v.bills();
        check("the owners' bills are the households' own: billed " + bl.billed() + ", paid " + bl.paid() + ", unpaid " + bl.unpaid(),
                bl.billed() == hb.homeBillsBilled() && bl.paid() == hb.homeBillsPaid() && bl.principal() == hb.homeBillsPrincipal()
                        && bl.interest() == hb.homeBillsInterest() && bl.tax() == hb.homeBillsTax() && bl.fees() == hb.homeBillsFeesTotal()
                        && bl.costs() == hb.homeBillsCosts() && bl.unpaid() == hb.homeBillsUnpaid());
        HousingView.Sales sa = v.sales();
        double n = 0, val = 0;
        for (int i = 0; i < HousingView.SELLERS; i++) { n += homes.closedHomes(i); val += homes.closedValue(i); }
        check("the month's sales are HomeMarket's closes by seller: " + sa.soldHomes() + " homes for " + sa.soldValue(),
                sa.soldHomes() == n && sa.soldValue() == val && sa.proceeds() == homes.homesSoldCash() && sa.bought() == homes.homesBoughtCash()
                        && sa.paidToTreasury() == homes.paidToTreasury());
        check("...there are as many seller words as sellers (" + HousingPicture.SELLER_WORDS.length + ")", HousingPicture.SELLER_WORDS.length == HousingView.SELLERS);
    }

    /** The landlords' books in the view are their statement and sector getters, as a city's month left them. */
    static void books(Game g, View v, String which) {
        var re = g.getSectors().realEstate();
        Sector.Statement s = re.statement();
        HousingView.Books b = v.books();
        check("fixture: " + which + "'s landlords have a statement of a month played (revenue " + (s == null ? "none" : s.revenue + ", upkeep " + s.maintenance + ", tax " + s.propertyTax) + ")",
                s != null && (s.revenue != 0 || s.maintenance != 0 || s.propertyTax != 0));
        System.out.printf("   %s: revenue %.2f, rents %.2f, homes sold %.2f for %.2f, owners billed %.2f%n", which, b.revenue(), b.rents(),
                v.sales().soldHomes(), v.sales().soldValue(), v.bills().billed());
        System.out.printf("   %s: rent income %.4f (the live match, which the view reads), billed %.4f (the month last sold), the statement's revenue %.4f, its other parts %s%n",
                which, re.getRentIncome(), re.getRentIncomeBilled(), s == null ? 0 : s.revenue, b.parts());
        if (s != null) System.out.printf("   %s: revenue %.6f = local sales %.6f + exports %.6f + other %.6f; sales to households %.6f; named parts add to %.6f; rent %.6f%n", which, s.revenue, s.localSales, s.exports,
                s.otherRevenue, s.salesToHouseholds, s.otherParts.values().stream().mapToDouble(Double::doubleValue).sum(), b.rents());
        if (s != null) {
            check("the books are the landlords' statement: revenue " + b.revenue() + ", staff " + b.payroll() + ", power " + b.electricity() + ", water " + b.water()
                            + ", upkeep " + b.maintenance() + ", tax " + b.propertyTax() + ", interest " + b.interest() + ", net " + b.netIncome(),
                    b.revenue() == s.revenue && b.payroll() == s.payroll && b.electricity() == s.electricity && b.water() == s.water
                            && b.maintenance() == s.maintenance && b.propertyTax() == s.propertyTax && b.interest() == s.interest
                            && b.netIncome() == s.netIncome && b.upkeepAsAgent() == s.upkeepAsAgent);
            check("...its other revenue by name, in its order (" + b.parts().keySet() + ")", new ArrayList<>(b.parts().entrySet()).equals(new ArrayList<>(s.otherParts.entrySet())));
        }
        check("...the rents, the buildings' and land's book value and the months on site are the sector's (" + b.rents() + ", " + b.buildingsValue() + ", " + b.landValue() + ")",
                b.rents() == re.getRentIncome() && b.buildingsValue() == re.getBuildingsValue() && b.landValue() == re.getLandValue()
                        && Double.compare(b.monthsOnSite(), re.monthsOfWorkOnSite()) == 0);
    }

    /* ================ 4 ================ */

    static void toScale(Game g) {
        View v = HousingView.of(g);
        IndustryPicture.Picture p = HousingPicture.picture(v, WIDTH);
        Map<String, Place> places = placesOf(p);
        double scale = p.scale();
        double room = Math.max(HousingPicture.LEAST_WIDTH, WIDTH) - HousingPicture.BAR_X - HousingPicture.COUNT_ROOM;
        check("the picture is drawn: a scale of " + scale + " px a home over " + v.forms().size() + " forms, " + p.boxes().size() + " boxes", scale > 0 && !p.empty());
        System.out.println("   " + HousingPicture.scaleWords(p));

        String bad = null;
        double widest = 0;
        for (Form f : v.forms()) widest = Math.max(widest, f.homes() + f.onSiteHomes());
        close("the widest form's bar, homes and on site, fills the room right of the names (" + widest + " homes at " + scale + " px)", widest * scale, room, 1e-6);

        String parts = null, contiguous = null, listedBad = null, listedIn = null, siteBad = null, sumBad = null, over = null, rows = null, holds = null;
        for (Form f : v.forms()) {
            double x = HousingPicture.BAR_X, sum = 0;
            for (Part part : Part.values()) {
                double n = part.of(f), listed = part.listed(f);
                Place pl = places.get(HousingPicture.partKey(f.recipe(), part));
                if (holds == null && listed > n + HousingView.DUST) holds = f.name() + " " + part + ": " + listed + " listed of " + n;
                if (n > HousingView.DUST) {
                    if (pl == null) { if (parts == null) parts = f.name() + " has " + n + " homes " + part.words + " and no box"; continue; }
                    if (parts == null && !rel(pl.w(), n * scale)) parts = f.name() + " " + part + ": " + n + " homes drawn " + pl.w() + " px, not " + n * scale;
                    if (contiguous == null && !rel(pl.x(), x)) contiguous = f.name() + " " + part + " starts at " + pl.x() + ", not " + x;
                    sum += pl.w();
                    x = pl.x() + pl.w();
                    Place li = places.get(HousingPicture.listedKey(f.recipe(), part));
                    if (listed > HousingView.DUST) {
                        if (li == null) { if (listedBad == null) listedBad = f.name() + " " + part + " lists " + listed + " and has no box for it"; }
                        else {
                            if (listedBad == null && !rel(li.w(), Math.min(n, listed) * scale)) listedBad = f.name() + " " + part + ": " + listed + " listed drawn " + li.w() + " px, not " + listed * scale;
                            if (listedIn == null && (li.x() < pl.x() - 1e-6 || li.right() > pl.right() + 1e-6)) listedIn = f.name() + " " + part + ": listed " + li.x() + ".." + li.right() + " outside " + pl.x() + ".." + pl.right();
                        }
                    } else if (listedBad == null && li != null) listedBad = f.name() + " " + part + " lists nothing and has a box for it";
                } else if (parts == null && pl != null) parts = f.name() + " has no homes " + part.words + " and a box of " + pl.w() + " px";
            }
            if (sumBad == null && !rel(sum, f.homes() * scale)) sumBad = f.name() + "'s parts add to " + sum + " px, its " + f.homes() + " homes to " + f.homes() * scale;
            Place site = places.get(HousingPicture.siteKey(f.recipe()));
            if (f.onSiteHomes() > HousingView.DUST) {
                if (site == null) { if (siteBad == null) siteBad = f.name() + " has " + f.onSiteHomes() + " homes on site and no box"; }
                else {
                    if (siteBad == null && !rel(site.w(), f.onSiteHomes() * scale)) siteBad = f.name() + " on site: " + site.w() + " px for " + f.onSiteHomes() + " homes";
                    if (siteBad == null && !rel(site.x(), x)) siteBad = f.name() + " on site starts at " + site.x() + ", the parts end at " + x;
                    x = site.right();
                }
            } else if (siteBad == null && site != null) siteBad = f.name() + " has nothing on site and a box for it";
            if (over == null && x > HousingPicture.BAR_X + room + 1e-6) over = f.name() + "'s bar ends at " + x + " past " + (HousingPicture.BAR_X + room);
        }
        expect("every part with homes has one box of its homes times the scale, and none without homes has any", parts);
        expect("...the parts of a form follow each other from the names' edge in the legend's order, with no gap", contiguous);
        expect("...no part lists more homes than it holds", holds);
        expect("...what is listed is a box of its homes times the scale, none where nothing is listed", listedBad);
        expect("...and it lies inside the box of its part", listedIn);
        expect("...the parts of a form add to its homes times the scale", sumBad);
        expect("...what is on site is a dashed box of its homes times the scale, right after the parts", siteBad);
        expect("...and no bar passes the room kept for it", over);

        List<HousingPicture.Legend> legend = HousingPicture.legend(v);
        double lp = 0, lsum = 0;
        for (int i = 0; i < Part.values().length; i++) {
            lp += legend.get(i).count();
            lsum += Part.values()[i].listed(v);
        }
        close("the legend's " + Part.values().length + " parts' counts add to the city's homes", lp, v.homes(), HousingView.DUST);
        double listedInventory = 0;
        HousingInventory inv = inv(g);
        for (HousingInventory.Stock s : inv.stock()) for (Owner o : Owner.values())
            listedInventory += inv.listed(s.key(), o, false) + inv.listed(s.key(), o, true);
        close("...its listed line is the parts' listed, which is every owner's listed homes in the inventory", legend.get(Part.values().length).count(), lsum, HousingView.DUST);
        close("...the inventory's listed homes, summed from the stock", legend.get(Part.values().length).count(), listedInventory, HousingView.DUST);
        close("...and its last line is what is on site", legend.get(Part.values().length + 1).count(), v.onSiteHomes(), HousingView.DUST);
        for (int i = 0; i < Part.values().length; i++)
            check("...the legend's " + Part.values()[i].words + " is the parts' sum over the forms (" + HousingPicture.count(legend.get(i).count()) + ")",
                    near(legend.get(i).count(), v.forms().stream().mapToDouble(Part.values()[i]::of).sum()));

        Set<String> markKeys = new HashSet<>();
        String dup = null;
        for (IndustryPicture.Mark m : p.marks()) if (!markKeys.add(m.key()) && dup == null) dup = m.key();
        expect("one mark a key: no pictogram is drawn twice", dup);
        int pk = p.marks().size() - v.forms().size();
        check("a form is ONE mark: " + p.marks().size() + " marks for " + v.forms().size() + " forms and " + (pk == 1 ? "the parking" : pk + " more"),
                pk >= 0 && pk <= 1 && markKeys.contains(HousingPicture.PARKING) == (pk == 1));
        String missing = null;
        for (Form f : v.forms()) if (!markKeys.contains(HousingPicture.formKey(f.recipe())) && missing == null) missing = f.name();
        expect("...each form's mark is under its own key", missing);
        int perForm = 1 + 2 * Part.values().length + 1, parkingBoxes = 7, legendBoxes = legend.size();
        int most = v.forms().size() * perForm + parkingBoxes + legendBoxes;
        check("never a box for each home: " + p.boxes().size() + " boxes for " + HousingPicture.count(v.homes()) + " homes, at most " + most + " by the form's own parts",
                p.boxes().size() <= most && p.boxes().size() < v.homes());
        Set<String> said = new HashSet<>(p.texts());
        String unsaid = null;
        for (Form f : v.forms()) if (unsaid == null && !said.contains(HousingPicture.count(f.homes()) + " homes" + (f.onSiteHomes() > HousingView.DUST ? " + " + HousingPicture.count(f.onSiteHomes()) + " on site" : "")))
            unsaid = f.name() + " does not write " + HousingPicture.count(f.homes()) + " homes";
        expect("every form writes its count of homes beside its bar, and its homes on site after it", unsaid);
        String dropped = null;
        for (Form f : v.forms()) if (dropped == null && !said.contains(f.name())) dropped = f.name();
        expect("...and its name", dropped);
        double right = 0;
        for (RefineryView.Box b : p.boxes()) right = Math.max(right, b.x() + b.w());
        check("no box passes the picture's width (" + right + " of " + p.width() + ")", right <= p.width() + 1e-6);
    }

    /* ================ 5 ================ */

    static void scaling(Game small) {
        if (small == null) { check("fixture: the base mixed city stands", false); return; }
        Game big = mixed("housing-view-mixed-big", SCALE_UP, false);
        View v1 = HousingView.of(small), v2 = HousingView.of(big);
        IndustryPicture.Picture p1 = HousingPicture.picture(v1, WIDTH), p2 = HousingPicture.picture(v2, WIDTH);
        check("fixture: the larger city holds more homes of the same forms (" + HousingPicture.count(v2.homes()) + " against " + HousingPicture.count(v1.homes()) + ", "
                + v2.forms().size() + " forms against " + v1.forms().size() + ")", v2.homes() > v1.homes() && v2.forms().size() == v1.forms().size());
        Set<String> k1 = placesOf(p1).keySet(), k2 = placesOf(p2).keySet();
        Set<String> only = new LinkedHashSet<>(k1);
        only.removeAll(k2);
        Set<String> more = new LinkedHashSet<>(k2);
        more.removeAll(k1);
        check("fixture: both draw the same parts, listings and parking (" + k1.size() + " places; only the small " + only + ", only the large " + more + ")", k1.equals(k2));
        check("the larger city draws the same marks (" + p2.marks().size() + " against " + p1.marks().size() + ")", p2.marks().size() == p1.marks().size());
        check("...the same boxes (" + p2.boxes().size() + " against " + p1.boxes().size() + ")", p2.boxes().size() == p1.boxes().size());
        check("...the same places and words (" + p2.places().size() + ", " + p2.words().size() + " against " + p1.places().size() + ", " + p1.words().size() + ")",
                p2.places().size() == p1.places().size() && p2.words().size() == p1.words().size());
        check("...at a smaller scale (" + p2.scale() + " against " + p1.scale() + " px a home)", p2.scale() < p1.scale());
        double w1 = 0, w2 = 0;
        for (Form f : v1.forms()) w1 = Math.max(w1, f.homes() + f.onSiteHomes());
        for (Form f : v2.forms()) w2 = Math.max(w2, f.homes() + f.onSiteHomes());
        close("...in proportion to its widest bar: the two scales' product with their widest forms is the one room", p2.scale() * w2, p1.scale() * w1, 1e-6);
        check("...and a box for fewer than every hundred homes of it (" + p2.boxes().size() + " boxes for " + HousingPicture.count(v2.homes()) + " homes)", p2.boxes().size() * 100L < v2.homes());
    }

    /* ================ 6 ================ */

    static void parking(Game mixed, Game played) {
        Game g = parkingShort();
        Parking par0 = g.getSectors().realEstate().parking();
        double short0 = 0, bays0 = 0;
        for (Parking.Pool q : par0.pools()) { short0 += q.unserved(); bays0 += q.supply(); }
        check("fixture: a pool has bays (" + bays0 + ") and cars were left with none (" + short0 + ")", bays0 > 0 && short0 > 0);
        pools(g, "the shortage", true);
        if (mixed != null) pools(mixed, "the mixed city", false);
        if (played != null) pools(played, "the played city", false);
    }

    /** The parking's pools and the picture's bays and cell for them in one city, `short` when its cars are known to be left with no bay. */
    static void pools(Game g, String which, boolean shortage) {
        Parking par = g.getSectors().realEstate().parking();
        View v = HousingView.of(g);
        HousingView.Parked pk = v.parking();
        double unserved = 0, supply = 0, included = 0, leased = 0, vacant = 0;
        for (Parking.Pool q : par.pools()) { unserved += q.unserved(); supply += q.supply(); included += q.included(); leased += q.leased(); vacant += q.vacant(); }
        System.out.printf("   %s: S %.2f = I %.2f + L %.2f + V %.2f; %.2f cars with none, %.2f private bays, %.2f in use; %d pools%n", which,
                pk.supply(), pk.included(), pk.leased(), pk.vacant(), pk.unserved(), pk.privateBays(), pk.privateUsed(), pk.pools());
        if (shortage) books(g, v, which);          // the shortage city's tenants and cars pay rents and leases: the books with revenue in them
        String bad = null;
        for (Parking.Pool q : par.pools())
            if (bad == null && Math.abs(q.supply() - (q.included() + q.leased() + q.vacant())) > HousingView.DUST * Math.max(1, q.supply()))
                bad = "recipe " + q.recipe() + ": S " + q.supply() + " against I + L + V " + (q.included() + q.leased() + q.vacant());
        expect(which + ": every pool holds S = I + L + V (" + par.pools().size() + " pools)", bad);
        close("the view's S is the pools' sum", pk.supply(), supply, HousingView.DUST);
        close("...its I", pk.included(), included, HousingView.DUST);
        close("...its L", pk.leased(), leased, HousingView.DUST);
        close("...its V", pk.vacant(), vacant, HousingView.DUST);
        check("...so the view's S = I + L + V too (gap " + pk.gap() + ")", Math.abs(pk.gap()) <= HousingView.DUST * Math.max(1, pk.supply()));
        close("the cars with no bay are the pools' unserved", pk.unserved(), unserved, HousingView.DUST);
        check("...and the pools counted are the parking's (" + pk.pools() + " against " + par.pools().size() + ")", pk.pools() == par.pools().size());
        check("...with the parking's own counts: demand " + pk.demand() + ", full pool " + pk.fullPool() + ", priced out " + pk.pricedOut() + ", no supply " + pk.noSupply(),
                pk.fullPool() == par.fullPool() && pk.pricedOut() == par.pricedOut() && pk.noSupply() == par.noSupply()
                        && pk.realEstateReceipts() == par.realEstateReceipts());
        String formPool = null;
        for (Form f : v.forms()) {
            Parking.Pool q = par.pool(f.recipe());
            if (formPool == null && (q == null ? f.parking() != null : !q.equals(f.parking()))) formPool = f.name() + "'s pool is not the parking's";
        }
        expect("each form carries the parking's pool of its own recipe", formPool);

        IndustryPicture.Picture p = HousingPicture.picture(v, WIDTH);
        Map<String, Place> places = placesOf(p);
        double room = Math.max(HousingPicture.LEAST_WIDTH, WIDTH) - HousingPicture.BAR_X - HousingPicture.COUNT_ROOM;
        String[][] bays = {{"I", String.valueOf(pk.included())}, {"L", String.valueOf(pk.leased())}, {"V", String.valueOf(pk.vacant())},
                {"unserved", String.valueOf(pk.unserved())}, {"private-used", String.valueOf(pk.privateUsed())},
                {"private-free", String.valueOf(Math.max(0, pk.privateBays() - pk.privateUsed()))}};
        double ps = 0;
        for (String[] b : bays) {
            Place pl = places.get(HousingPicture.baysKey(b[0]));
            if (pl != null && pl.w() > 0 && Double.parseDouble(b[1]) > 0) { ps = pl.w() / Double.parseDouble(b[1]); break; }
        }
        check("the parking is drawn with a scale of its own (" + ps + " px a bay)" + (shortage ? ", the cars with none among its boxes" : ""),
                ps > 0 && (!shortage || places.containsKey(HousingPicture.baysKey("unserved"))));
        String off = null;
        double widths = 0;
        for (String[] b : bays) {
            double n = Double.parseDouble(b[1]);
            Place pl = places.get(HousingPicture.baysKey(b[0]));
            if (n > HousingView.DUST) {
                if (pl == null) { if (off == null) off = b[0] + " holds " + n + " bays and has no box"; }
                else if (off == null && !rel(pl.w(), n * ps)) off = b[0] + ": " + n + " bays drawn " + pl.w() + " px, not " + n * ps;
            } else if (off == null && pl != null) off = b[0] + " holds no bay and has a box of " + pl.w() + " px";
        }
        expect("every bay part's box is its bays times the one parking scale (I, L, V, the cars with none, the private bays)", off);
        for (String key : new String[] {"I", "L", "V"}) { Place pl = places.get(HousingPicture.baysKey(key)); if (pl != null) widths += pl.w(); }
        close("the I, L and V boxes add to S times that scale", widths, pk.supply() * ps, 1e-6);
        close("the widest parking row, S and the cars with none or the private bays, fills the room", Math.max(pk.supply() + pk.unserved(), pk.privateBays()) * ps, room, 1e-6);
        Place bi = places.get(HousingPicture.baysKey("I")), bl = places.get(HousingPicture.baysKey("L")), bv = places.get(HousingPicture.baysKey("V")), bu = places.get(HousingPicture.baysKey("unserved"));
        double end = HousingPicture.BAR_X;
        boolean order = true;
        for (Place pl : new Place[] {bi, bl, bv, bu}) if (pl != null) { order &= rel(pl.x(), end); end = pl.right(); }
        check("...and they follow each other from the names' edge: I, L, V, then the cars with no bay", order);
        check("a mark of its own for the parking, and one mark a form (" + p.marks().size() + " marks, " + v.forms().size() + " forms)",
                p.marks().size() == v.forms().size() + 1 && p.marks().stream().anyMatch(m -> m.key().equals(HousingPicture.PARKING)));

        List<IndustryPicture.Cell> cells = HousingPicture.strip(v);
        check("the parking cell reads S " + HousingPicture.count(pk.supply()), HousingPicture.count(pk.supply()).equals(figure(cells, "Parking", "shared bays, S")));
        check("...I " + HousingPicture.count(pk.included()), HousingPicture.count(pk.included()).equals(figure(cells, "Parking", "...included with homes, I")));
        check("...L " + HousingPicture.count(pk.leased()), HousingPicture.count(pk.leased()).equals(figure(cells, "Parking", "...let separately, L")));
        check("...V " + HousingPicture.count(pk.vacant()), HousingPicture.count(pk.vacant()).equals(figure(cells, "Parking", "...free, V")));
        check("...and the cars with no bay " + HousingPicture.count(pk.unserved()), HousingPicture.count(pk.unserved()).equals(figure(cells, "Parking", "cars with no bay")));
        check("the heading's words say the shared bays as the pools' sums: \"" + HousingPicture.sharedWords(pk) + "\"",
                HousingPicture.sharedWords(pk).contains("S " + HousingPicture.count(pk.supply()) + " = I " + HousingPicture.count(pk.included()) + " + L " + HousingPicture.count(pk.leased()) + " + V " + HousingPicture.count(pk.vacant()))
                        && (pk.unserved() > HousingView.DUST ? HousingPicture.sharedWords(pk).contains(HousingPicture.count(pk.unserved()) + " cars with none") : !HousingPicture.sharedWords(pk).contains("cars with none")));
    }

    /* ================ 7 ================ */

    static String sellerWords(HomeMarket.Kind k) {
        return switch (k) {
            case ESTATE -> "an estate";
            case OUTBOUND -> "a leaver";
            case DEFAULT -> "a default";
            case SPARE -> "a spare home";
            case TRADE -> "an owner moving";
        };
    }

    static String rowKey(String seller, int recipe, String dwelling, double ask, int age) {
        return seller + "|" + recipe + "|" + dwelling + "|" + Double.doubleToLongBits(ask) + "|" + age;
    }

    static void listings(Game g) {
        HomeMarket hm = g.getSectors().realEstate().homeMarket();
        View v = HousingView.of(g);
        double exitHomes = 0, cohortHomes = 0;
        for (HomeMarket.Exit e : hm.exits()) exitHomes += e.homes;
        for (HomeMarket.Cohort c : hm.cohorts()) cohortHomes += c.homes;
        check("fixture: homes are put up: " + HousingPicture.count(exitHomes) + " in " + hm.exits().size() + " exits and " + HousingPicture.count(cohortHomes) + " in "
                + hm.cohorts().size() + " cohorts", exitHomes > 0 && cohortHomes > 0 && hm.exits().size() > 0 && hm.cohorts().size() > 0);
        Set<String> sellers = new LinkedHashSet<>();
        for (HousingView.Listing l : v.listings()) sellers.add(l.seller());
        Set<String> kinds = new LinkedHashSet<>();
        for (HomeMarket.Exit e : hm.exits()) kinds.add(HousingView.REAL_ESTATE);
        for (HomeMarket.Cohort c : hm.cohorts()) kinds.add(sellerWords(c.kind));
        check("fixture: Real Estate and every kind of seller that must sell are listed (" + sellers + ")", sellers.size() == kinds.size() && kinds.size() == 1 + HomeMarket.Kind.values().length);
        Set<Integer> ages = new LinkedHashSet<>();
        for (HousingView.Listing l : v.listings()) ages.add(l.age());
        check("fixture: the rows are of several ages (" + ages + ")", ages.size() > 1);
        listingRows(g, v, "the unsold city");

        List<String> lines = HousingPicture.listingLines(v);
        int rows = v.listings().size(), most = HousingPicture.LISTINGS_MOST;
        check("fixture: more rows are listed than the page writes (" + rows + " against " + most + ")", rows > most);
        check("the page writes " + most + " lines and one summing the rest (" + lines.size() + " lines)", lines.size() == Math.min(rows, most) + (rows > most ? 1 : 0));
        double rest = 0;
        for (int i = most; i < rows; i++) rest += v.listings().get(i).homes();
        String last = lines.get(lines.size() - 1);
        check("...the last says " + (rows - most) + " more rows and their " + HousingPicture.count(rest) + " homes: \"" + last + "\"",
                last.contains(String.format("%,d more rows", rows - most)) && last.contains(HousingPicture.count(rest)));
        String line = null;
        for (int i = 0; i < Math.min(rows, most); i++) {
            HousingView.Listing l = v.listings().get(i);
            String s = lines.get(i);
            if (line == null && !(s.contains(l.seller()) && s.contains(l.form()) && s.contains(HousingPicture.count(l.homes())) && s.contains(l.ordinary() ? "listed this month" : l.age() + " mo")))
                line = s + " does not say " + l;
        }
        expect("...and each of the first lines says its row's seller, form, homes and months", line);
        View few = new View(v.drawn(), v.forms(), v.homes(), v.onSiteHomes(), v.buildings(), v.onSite(), v.inventoryHomes(), v.inventoryOnSite(),
                v.listings().subList(0, 3), v.sales(), v.left(), v.bills(), v.books(), v.parking(), v.accountCash(), v.accountCall(),
                v.clearedMonth(), v.moneyUnit());
        check("a view of three rows has three lines and none summing the rest (" + HousingPicture.listingLines(few).size() + ")", HousingPicture.listingLines(few).size() == 3);

        List<IndustryPicture.Cell> cells = HousingPicture.strip(v);
        double lots = 0, exits = 0, theirs = 0;
        for (HousingView.Listing l : v.listings()) if (!HousingView.REAL_ESTATE.equals(l.seller())) theirs += l.homes(); else if (l.ordinary()) lots += l.homes(); else exits += l.homes();
        check("the strip says the rows' " + HousingPicture.count(lots) + " lots and " + HousingPicture.count(exits) + " exits of Real Estate's, and " + HousingPicture.count(theirs) + " listed by estates and leavers",
                HousingPicture.count(lots).equals(figure(cells, "For sale", "...its lots at the quote"))
                        && HousingPicture.count(exits).equals(figure(cells, "For sale", "...its exits, marked down unsold"))
                        && HousingPicture.count(theirs).equals(figure(cells, "For sale", "listed by estates and leavers")));
    }

    /** The homes listed are one figure on the page: the legend's hatching and the For sale cell count the same homes. */
    static void listedOnePage(View v, String which) {
        double hatched = HousingPicture.legend(v).get(Part.values().length).count();
        double ours = v.realEstate().listed(), theirs = v.mustSell().listed(), owners = v.household().listed();
        List<IndustryPicture.Cell> cells = HousingPicture.strip(v);
        check(which + ": the page says one figure for the homes listed: the legend's hatched " + HousingPicture.count(hatched) + " is the For sale cell's "
                + HousingPicture.count(ours) + " by Real Estate, " + HousingPicture.count(theirs) + " by estates and leavers and " + HousingPicture.count(owners) + " by owners",
                near(hatched, ours + theirs + owners) && HousingPicture.count(ours).equals(figure(cells, "For sale", "listed by Real Estate"))
                        && HousingPicture.count(theirs).equals(figure(cells, "For sale", "listed by estates and leavers")));
        double lots = 0, exits = 0;
        for (HousingView.Listing l : v.listings()) if (HousingView.REAL_ESTATE.equals(l.seller())) { if (l.ordinary()) lots += l.homes(); else exits += l.homes(); }
        check(which + ": ...and Real Estate's lots (" + HousingPicture.count(lots) + ") and exits (" + HousingPicture.count(exits) + ") are the cell's two lines under it",
                HousingPicture.count(lots).equals(figure(cells, "For sale", "...its lots at the quote")) && HousingPicture.count(exits).equals(figure(cells, "For sale", "...its exits, marked down unsold")));
    }

    static void listingRows(Game g, String which) { listingRows(g, HousingView.of(g), which); }

    /** The listings of any city against the model's exits and cohorts, the picture's doors and the inventory's own listings. */
    static void listingRows(Game g, View v, String which) {
        HousingInventory inv = inv(g);
        HomeMarket hm = g.getSectors().realEstate().homeMarket();
        double exitHomes = 0, cohortHomes = 0;
        for (HomeMarket.Exit e : hm.exits()) exitHomes += e.homes;
        for (HomeMarket.Cohort c : hm.cohorts()) cohortHomes += c.homes;
        check(which + ": homes are put up, " + HousingPicture.count(exitHomes) + " in " + hm.exits().size() + " exits and " + HousingPicture.count(cohortHomes) + " in "
                + hm.cohorts().size() + " cohorts, in " + v.listings().size() + " listings", exitHomes + cohortHomes > 0 && !v.listings().isEmpty());
        double lotHomes = 0, putUp = 0;
        for (HousingView.Listing l : v.listings()) if (l.ordinary()) lotHomes += l.homes(); else putUp += l.homes();
        close("the listings' homes past Real Estate's ordinary lots are the exits' and the cohorts' (" + HousingPicture.count(putUp) + ")", putUp, exitHomes + cohortHomes, HousingView.DUST);
        double classLots = 0;
        for (HousingInventory.Stock s : inv.stock()) if (!(hm.exitHomes(s.key()) > HousingView.DUST)) classLots += inv.listed(s.key(), Owner.REAL_ESTATE, false) + inv.listed(s.key(), Owner.REAL_ESTATE, true);
        close("...and its ordinary lots are Real Estate's listings in the inventory of the classes no exit is listed in (" + HousingPicture.count(lotHomes) + ")", lotHomes, classLots, HousingView.DUST);

        Map<String, Double> model = new TreeMap<>(), seen = new TreeMap<>();
        // HO2: an exit or a cohort of no more than the page's DUST is no row of the page (HousingView.listings, its own rule); on HO2's village, its
        // stage movers keeping their homes, the estates, leavers and defaults of the smallest cells are a few billionths of a home each
        for (HomeMarket.Exit e : hm.exits()) if (e.homes > HousingView.DUST) model.merge(rowKey(HousingView.REAL_ESTATE, e.recipe, e.dwelling, e.ask, e.age), e.homes, Double::sum);
        for (HomeMarket.Cohort c : hm.cohorts()) if (c.homes > HousingView.DUST) model.merge(rowKey(sellerWords(c.kind), c.recipe, c.dwelling, c.ask, c.age), c.homes, Double::sum);
        for (HousingInventory.Stock s : inv.stock()) {
            HomeMarket.ClassRow r = hm.classRow(s.key());
            double lot = hm.exitHomes(s.key()) > HousingView.DUST ? 0 : inv.listed(s.key(), Owner.REAL_ESTATE, false) + inv.listed(s.key(), Owner.REAL_ESTATE, true);
            if (r != null && lot > HousingView.DUST) model.merge(rowKey("lot:" + HousingView.REAL_ESTATE, r.recipe, r.dwelling, r.quote, 0), lot, Double::sum);
        }
        for (HousingView.Listing l : v.listings()) seen.merge(rowKey((l.ordinary() ? "lot:" : "") + l.seller(), l.key().recipe(), l.id(), l.ask(), l.age()), l.homes(), Double::sum);
        String bad = null;
        for (Map.Entry<String, Double> e : seen.entrySet()) {
            Double m = model.get(e.getKey());
            if (bad == null && (m == null || !near(m, e.getValue()))) bad = e.getKey() + " is listed " + e.getValue() + " homes, the model's rows hold " + m;
        }
        expect("every listing's seller, class, ask and age are a model row's, with the homes of the rows that share them", bad);
        check("...and every model row is listed, none twice (" + seen.size() + " listings, " + model.size() + " model rows, " + v.listings().size() + " in the view)",
                seen.keySet().equals(model.keySet()) && v.listings().size() == seen.size());
        String ask = null;
        for (HousingView.Listing l : v.listings()) if (ask == null && !(l.ask() > 0)) ask = l.seller() + " " + l.id() + " asks nothing: its first listing should have struck it";
        expect("...each ask is struck, as the month's listing strikes it at the quote", ask);

        String doors = null;
        double sumHomes = 0;
        for (Form f : v.forms()) {
            double sum = 0;
            for (Part part : Part.values()) sum += part.of(f);
            sumHomes += sum;
            if (doors == null && !near(sum, f.homes())) doors = f.name() + "'s parts add to " + sum + " with listings, its homes " + f.homes();
        }
        expect("listings add no door: every form's parts still add to its homes (" + HousingPicture.count(sumHomes) + " in all, " + HousingPicture.count(v.homes()) + " standing)", doors);
        IndustryPicture.Picture p = HousingPicture.picture(v, WIDTH);
        Map<String, Place> places = placesOf(p);
        double sumPx = 0;
        for (Form f : v.forms()) for (Part part : Part.values()) { Place pl = places.get(HousingPicture.partKey(f.recipe(), part)); if (pl != null) sumPx += pl.w(); }
        check("...and the bars add to the city's homes times the scale (" + sumPx + " px)", rel(sumPx, v.homes() * p.scale()));

        // What the inventory lists against what is put up: the list() step lists a class's exit and no ordinary lot beside it, and a cohort's homes vacant to the owner.
        Map<Key, Double> exits = new HashMap<>(), estates = new HashMap<>(), leavers = new HashMap<>();
        for (HomeMarket.Exit e : hm.exits()) exits.merge(new Key(e.recipe, e.dwelling), e.homes, Double::sum);
        for (HomeMarket.Cohort c : hm.cohorts()) (c.kind == HomeMarket.Kind.ESTATE ? estates : leavers).merge(new Key(c.recipe, c.dwelling), c.homes, Double::sum);
        String exitBad = null, cohortBad = null;
        for (Map.Entry<Key, Double> e : exits.entrySet()) {
            double listed = inv.listed(e.getKey(), Owner.REAL_ESTATE, false) + inv.listed(e.getKey(), Owner.REAL_ESTATE, true);
            double want = Math.min(e.getValue(), inv.owned(e.getKey(), Owner.REAL_ESTATE));
            if (exitBad == null && !near(listed, want)) exitBad = e.getKey() + ": Real Estate lists " + listed + " homes, its exits hold " + e.getValue() + " of " + inv.owned(e.getKey(), Owner.REAL_ESTATE);
        }
        for (Map.Entry<Key, Double> e : estates.entrySet()) {
            double listed = inv.listed(e.getKey(), Owner.ESTATE, false);
            if (cohortBad == null && !near(listed, Math.min(e.getValue(), inv.vacant(e.getKey(), Owner.ESTATE)))) cohortBad = e.getKey() + " estates list " + listed + " of " + e.getValue();
        }
        for (Map.Entry<Key, Double> e : leavers.entrySet()) {
            double listed = inv.listed(e.getKey(), Owner.OUTBOUND, false);
            if (cohortBad == null && !near(listed, Math.min(e.getValue(), inv.vacant(e.getKey(), Owner.OUTBOUND)))) cohortBad = e.getKey() + " leavers list " + listed + " of " + e.getValue();
        }
        expect("a class with an exit lists its exit's homes in the inventory and no ordinary lot beside it (list()'s own rule)", exitBad);
        expect("...and the estates' and the leavers' cohorts' homes are listed vacant to their owners, as far as they hold them", cohortBad);
        double inventoryListed = 0;
        String within = null;
        for (HousingInventory.Stock s : inv.stock()) for (Owner o : Owner.values()) {
            double l = inv.listed(s.key(), o, false) + inv.listed(s.key(), o, true);
            inventoryListed += l;
            if (within == null && l > inv.owned(s.key(), o) + HousingView.DUST) within = s.key() + " " + o + " lists " + l + " of " + inv.owned(s.key(), o);
        }
        {   // The breakdown, printed: the inventory's listed homes by owner against the page's listings by kind.
            double[] byOwner = new double[Owner.values().length];
            for (HousingInventory.Stock s : inv.stock()) for (Owner o : Owner.values()) byOwner[o.ordinal()] += inv.listed(s.key(), o, false) + inv.listed(s.key(), o, true);
            Map<String, Double> byKind = new TreeMap<>();
            for (HousingView.Listing l : v.listings()) byKind.merge((l.ordinary() ? "lot " : "") + l.seller(), l.homes(), Double::sum);
            System.out.println("   " + which + ": the inventory lists by owner " + java.util.Arrays.toString(byOwner) + " (" + java.util.Arrays.toString(Owner.values()) + "); the page by kind " + byKind);
        }
        // The model lists Real Estate's homes and the cohorts' alone (HomeMarket.list()); a household's own listing is no step of it (this
        // fixture makes some by hand, to be hatched in the owners' parts): it has no row, having no ask or age, and the cell counts it.
        double ownersListed = v.household().listed();
        close("the inventory's listings past the households' own (" + HousingPicture.count(ownersListed) + ") are exactly the page's rows, Real Estate's ordinary lots, its exits and the cohorts ("
                + HousingPicture.count(inventoryListed - ownersListed) + " against " + HousingPicture.count(v.listedHomes()) + ")", v.listedHomes(), inventoryListed - ownersListed, HousingView.DUST);
        check("...and the households' own listings are the For sale cell's \"listed by owners\" (" + HousingPicture.count(ownersListed) + ")",
                !(ownersListed > HousingView.DUST) || HousingPicture.count(ownersListed).equals(figure(HousingPicture.strip(v), "For sale", "listed by owners")));
        expect("...and no owner lists more of a class than it holds", within);
        listedOnePage(v, which);
    }

    /* ================ 8 ================ */

    static void owned() {
        Game g = HomeMarketCheck.homeCity("housing-view-owned", 8);
        HousingInventory inv = inv(g);
        HomeMarket hm = HomeMarketCheck.marketOf(g);
        int recipe = -1;
        for (HousingInventory.Stock s : inv.stock()) {
            if (!(s.structures() > 0) || !HomeMarketCheck.commonStock(s)) continue;
            boolean renters = false;
            for (HousingInventory.Stock t : inv.stock()) if (t.key().recipe() == s.key().recipe() && inv.occupied(t.key(), Owner.REAL_ESTATE) > 0) renters = true;
            if (!renters) { recipe = s.key().recipe(); break; }
        }
        check("fixture: a common form stands with no tenant of Real Estate's (recipe " + recipe + ")", recipe >= 0);
        if (recipe < 0) return;
        final int r = recipe;
        View before = HousingView.of(g);
        Form fb = formOf(before, r);
        double[] due0 = hm.commonDue(g, r);
        System.out.printf("   before: %s holds %.0f homes, Real Estate %.0f; the owners' due %.6g, Real Estate's unsold homes' %.6g%n", fb.name(), fb.all().owned(), fb.realEstate().owned(), due0[0], due0[1]);
        check("fixture: Real Estate holds the whole form and its households none (" + fb.realEstate().owned() + " of " + fb.homes() + ")",
                near(fb.realEstate().owned(), fb.homes()) && fb.household().owned() == 0 && fb.mustSell().owned() == 0);
        check("before the gift the owners' due is nothing and Real Estate's unsold homes carry the budget (" + due0[0] + ", " + due0[1] + ")", due0[0] == 0 && due0[1] > 0);
        check("...the view says the same of the form (" + (fb.common() == null ? "no account" : fb.common().ownersDue() + ", " + fb.common().realEstateDue()) + ")",
                fb.common() == null || (fb.common().ownersDue() == due0[0] && fb.common().realEstateDue() == due0[1]));

        for (HousingInventory.Stock s : inv.stock()) if (s.key().recipe() == r) {
            double n = inv.owned(s.key(), Owner.REAL_ESTATE);
            if (n > 0) HomeMarketCheck.giveTitles(g, s.key(), n);
        }
        double[] due1 = hm.commonDue(g, r);
        System.out.printf("   after the gift: the owners' due %.6g, Real Estate's %.6g%n", due1[0], due1[1]);
        check("after the gift Real Estate's unsold homes carry nothing and the owners carry the budget (" + due1[0] + ", " + due1[1] + ")", due1[1] == 0 && due1[0] > 0);
        close("...the month's budget is conserved between them: " + (due0[0] + due0[1]) + " before, " + (due1[0] + due1[1]) + " after", due1[0] + due1[1], due0[0] + due0[1], 1e-9);
        close("...and all of it is the owners' now: what Real Estate carried was " + due0[1], due1[0], due0[1], 1e-9);

        double paid = hm.settleCommon(g, new HashMap<>());
        HomeMarket.Account a = hm.account(r);
        check("the common account is settled: it exists and Real Estate was paid " + paid, a != null);
        if (a == null) return;
        double[] due2 = hm.commonDue(g, r);
        close("right after the settlement the owners' due is the account's due", due2[0], a.due, 1e-12);
        View v = HousingView.of(g);
        Form f = formOf(v, r);
        HousingView.Tenure re = f.realEstate();
        check("Real Estate holds none of " + f.name() + " (owned " + re.owned() + ", lived in " + re.occupied() + ", listed " + re.listed() + ")", re.owned() == 0 && re.occupied() == 0 && re.listed() == 0);
        check("...its households hold all " + HousingPicture.count(f.homes()) + " (" + HousingPicture.count(f.household().owned()) + ")", near(f.household().owned(), f.homes()));
        check("its common account is in the view", f.common() != null);
        if (f.common() == null) return;
        HousingView.Common c = f.common();
        close("...its share is the whole", c.share(), 1, 1e-9);
        check("...Real Estate's due is nothing (" + c.realEstateDue() + ") and the owners' is a figure (" + c.ownersDue() + ")", c.realEstateDue() == 0 && c.ownersDue() > 0);
        close("...and as struck now it is the due the account settled at", c.ownersDue(), c.due(), 1e-12);
        check("...the account's saved figures are the account's own (cash " + c.cash() + ", owed " + c.callDue() + ", due " + c.due() + ", paid " + c.paid() + ")",
                c.cash() == a.cash && c.callDue() == a.callDue && c.due() == a.due && c.received() == a.received && c.paid() == a.paid
                        && c.facility() == a.facility && c.drawn() == a.drawn && c.share() == a.share);

        IndustryPicture.Picture p = HousingPicture.picture(v, WIDTH);
        Map<String, Place> places = placesOf(p);
        check("the picture draws its bar as its owners' homes alone: no box for Real Estate's let or empty homes",
                !places.containsKey(HousingPicture.partKey(r, Part.LET)) && !places.containsKey(HousingPicture.partKey(r, Part.EMPTY)));
        Place lived = places.get(HousingPicture.partKey(r, Part.OWNER_LIVED)), empty = places.get(HousingPicture.partKey(r, Part.OWNER_EMPTY));
        double drawn = (lived == null ? 0 : lived.w()) + (empty == null ? 0 : empty.w());
        check("...the owners' boxes fill the form's whole bar (" + drawn + " px of " + f.homes() * p.scale() + ")", rel(drawn, f.homes() * p.scale()));
        String shown = null;
        for (IndustryPicture.Row row : HousingPicture.strip(v).get(5).rows()) if (row.label().startsWith(f.name())) shown = row.label();
        check("the strip's common accounts name the form with its owners' whole share: \"" + shown + "\"", shown != null && shown.endsWith("owners " + String.format("%.0f%%", 100 * c.share())));
    }

    /* ================ 9 ================ */

    /** Every place two figure trees differ by more than a rounding, as a path and the two figures. */
    static void diff(String path, Object a, Object b, List<String> out) {
        if (a == null || b == null) {
            if (a != b) out.add(path + " " + a + " -> " + b);
            return;
        }
        if (a instanceof Double x && b instanceof Double y) {
            if (!(Math.abs(x - y) <= 1e-9 * Math.max(1, Math.max(Math.abs(x), Math.abs(y))))) out.add(path + " " + x + " -> " + y);
            return;
        }
        if (a instanceof List<?> la && b instanceof List<?> lb) {
            if (la.size() != lb.size()) { out.add(path + " has " + la.size() + " rows -> " + lb.size()); return; }
            for (int i = 0; i < la.size(); i++) diff(path + "[" + i + "]", la.get(i), lb.get(i), out);
            return;
        }
        if (a instanceof Map<?, ?> ma && b instanceof Map<?, ?> mb) {
            if (!ma.keySet().equals(mb.keySet())) { out.add(path + " keys " + ma.keySet() + " -> " + mb.keySet()); return; }
            for (Object k : ma.keySet()) diff(path + "." + k, ma.get(k), mb.get(k), out);
            return;
        }
        if (a.getClass().isRecord()) {
            for (RecordComponent c : a.getClass().getRecordComponents()) {
                try {
                    Method m = c.getAccessor();
                    m.setAccessible(true);
                    diff(path + "." + c.getName(), m.invoke(a), m.invoke(b), out);
                } catch (ReflectiveOperationException e) { out.add(path + "." + c.getName() + " unreadable: " + e); }
            }
            return;
        }
        if (!a.equals(b)) out.add(path + " " + a + " -> " + b);
    }

    /** What a loaded city may read differently: its bills (the month's, live), the common accounts' due as struck now, and the landlords' months of work on site. */
    static boolean live(String path) {
        return path.startsWith("bills.") || path.endsWith(".common.ownersDue") || path.endsWith(".common.realEstateDue") || path.equals("books.monthsOnSite")
                // HO5: what the month's bankruptcies discharged is HouseholdBalance.lastWrittenOff, a month's flow no save keeps: a loaded city reads none until its next month
                || path.equals("ho5.credit.chargedOff");
    }

    static void reload(String which, Game g) { reload(which, g, false); }

    static void reload(String which, Game g, boolean homes) {
        View before = HousingView.of(g);
        HousingView.Homes homesBefore = homes ? HousingView.homes(g) : null;
        Game back = twin(g, "housing view of " + which);
        if (back == null || back.getLoadFailure() != null) return;
        if (homesBefore != null) reloadHomes(which, homesBefore, HousingView.homes(back));
        View after = HousingView.of(back);
        List<String> all = new ArrayList<>();
        diff("", before, after, all);
        List<String> unexpected = new ArrayList<>(), allowed = new ArrayList<>();
        for (String d : all) {
            String path = d.substring(1);
            (live(path.split(" ")[0]) ? allowed : unexpected).add(d);
        }
        System.out.printf("   %s: %d forms, %d listings, %d differences, %d of them live%n", which, before.forms().size(), before.listings().size(), all.size(), allowed.size());
        for (String d : allowed) System.out.println("   live: " + d);
        for (String d : unexpected) System.out.println("   DIFFERS: " + d);
        check("fixture: " + which + " has what the view reads (" + before.forms().size() + " forms, " + before.listings().size() + " listings, " + before.parking().pools() + " pools)",
                before.drawn() && before.parking().pools() > 0);
        check("the loaded city draws the same forms, counts, tenures, class markets, parking pools and common accounts' saved figures as the city that saved: "
                        + unexpected.size() + " differ", unexpected.stream().noneMatch(d -> d.startsWith(".forms") || d.startsWith(".homes") || d.startsWith(".onSiteHomes") || d.startsWith(".buildings")
                        || d.startsWith(".onSite") || d.startsWith(".inventory") || d.startsWith(".parking") || d.startsWith(".drawn")));
        check("...the same listings, sales and left-out households: " + unexpected.stream().filter(d -> d.startsWith(".listings") || d.startsWith(".sales") || d.startsWith(".left")).count() + " differ",
                unexpected.stream().noneMatch(d -> d.startsWith(".listings") || d.startsWith(".sales") || d.startsWith(".left")));
        check("...the same books, accounts' cash and arrears: " + unexpected.stream().filter(d -> d.startsWith(".books") || d.startsWith(".account") || d.startsWith(".cleared")).count() + " differ",
                unexpected.stream().noneMatch(d -> d.startsWith(".books") || d.startsWith(".account") || d.startsWith(".cleared")));
        check("...nothing differs but the live ones: the owners' bills, the common accounts' ownersDue and realEstateDue, and the books' monthsOnSite ("
                + allowed.size() + " of them, " + unexpected.size() + " other)", unexpected.isEmpty());
    }

    /** HO5: who owns, the market and the bank's books of the city that saved and of the city that loaded it (the view they sit beside is compared above). */
    static void reloadHomes(String which, HousingView.Homes before, HousingView.Homes after) {
        List<String> all = new ArrayList<>();
        diff("ho5.owning", before.owning(), after.owning(), all);
        diff("ho5.market", before.market(), after.market(), all);
        diff("ho5.credit", before.credit(), after.credit(), all);
        List<String> unexpected = new ArrayList<>(), allowed = new ArrayList<>();
        for (String d : all) (live(d.split(" ")[0]) ? allowed : unexpected).add(d);
        System.out.printf("   %s: who owns, the market and the bank's books: %d differences, %d of them live%n", which, all.size(), allowed.size());
        for (String d : allowed) System.out.println("   live: " + d);
        for (String d : unexpected) System.out.println("   DIFFERS: " + d);
        check("fixture: " + which + " reads owners (" + before.owning().owners() + "), a home market (" + before.market().priced() + " homes priced) and a mortgage book ("
                + before.credit().mortgageBook() + ")", before.owning().owners() > 0 && before.market().priced() > 0 && before.credit().mortgageBook() > 0);
        check("the loaded city reads the same owners (HousingView.owning()): " + unexpected.stream().filter(d -> d.startsWith("ho5.owning")).count() + " differ",
                unexpected.stream().noneMatch(d -> d.startsWith("ho5.owning")));
        check("...the same market (HousingView.market()): " + unexpected.stream().filter(d -> d.startsWith("ho5.market")).count() + " differ",
                unexpected.stream().noneMatch(d -> d.startsWith("ho5.market")));
        check("...the same bank's books (HousingView.credit()): " + unexpected.stream().filter(d -> d.startsWith("ho5.credit")).count() + " differ",
                unexpected.stream().noneMatch(d -> d.startsWith("ho5.credit")));
        check("...nothing of the households' homes differs but the live ones (" + allowed.size() + " of them, " + unexpected.size() + " other)", unexpected.isEmpty());
    }

    /* ================ 10 ================ */

    static void words(Game g) {
        View v = HousingView.of(g);
        List<IndustryPicture.Cell> cells = HousingPicture.strip(v);
        HousingView.Tenure re = v.realEstate();
        HousingView.Sales s = v.sales();
        HousingView.Bills b = v.bills();
        HousingView.Parked pk = v.parking();
        // The model trades and lists parts of a home: a part must never read as none (the young town's "0 for $522", REU1).
        check("a count keeps a tenth below ten: 0.4 reads \"" + HousingPicture.count(.4) + "\", 3 reads \"" + HousingPicture.count(3) + "\", 1,234.6 reads \""
                + HousingPicture.count(1234.6) + "\"", HousingPicture.count(.4).equals("0.4") && HousingPicture.count(3).equals("3")
                && HousingPicture.count(1234.6).equals("1,235"));
        check("...a part under a tenth reads \"" + HousingPicture.count(.02) + "\" and none reads \"" + HousingPicture.count(0) + "\"",
                HousingPicture.count(.02).equals("<0.1") && HousingPicture.count(0).equals("0"));
        check("...the strip's " + cells.size() + " cells fill rows of " + HousingPicture.STRIP_ACROSS + " on the wide page", cells.size() % HousingPicture.STRIP_ACROSS == 0);
        String sold = HousingPicture.count(s.soldHomes()) + " for " + HousingPicture.money(s.soldValue());
        check("the strip says S " + HousingPicture.count(pk.supply()) + " shared bays", HousingPicture.count(pk.supply()).equals(figure(cells, "Parking", "shared bays, S")));
        check("...homes on site " + HousingPicture.count(v.onSiteHomes()), HousingPicture.count(v.onSiteHomes()).equals(figure(cells, "On site", "homes on site")));
        check("...buildings on site " + v.onSite() + " and standing " + v.buildings(), String.format("%,d", v.onSite()).equals(figure(cells, "On site", "buildings on site"))
                && String.format("%,d", v.buildings()).equals(figure(cells, "On site", "buildings standing")));
        check("...Real Estate's homes let " + HousingPicture.count(re.occupied()) + " and empty " + HousingPicture.count(re.vacant()),
                HousingPicture.count(re.occupied()).equals(figure(cells, "Let and sold", "Real Estate's homes let"))
                        && HousingPicture.count(re.vacant()).equals(figure(cells, "Let and sold", "...empty")));
        check("...homes sold \"" + sold + "\"", sold.equals(figure(cells, "Let and sold", "homes sold")));
        check("...rent billed " + HousingPicture.money(v.books().rents()), HousingPicture.money(v.books().rents()).equals(figure(cells, "Let and sold", "rent billed")));
        check("...the owners' bills: billed " + HousingPicture.money(b.billed()) + ", paid " + HousingPicture.money(b.paid()) + ", unpaid " + HousingPicture.money(b.unpaid()),
                HousingPicture.money(b.billed()).equals(figure(cells, "What owners paid", "billed")) && HousingPicture.money(b.paid()).equals(figure(cells, "What owners paid", "paid"))
                        && HousingPicture.money(b.unpaid()).equals(figure(cells, "What owners paid", "unpaid")));
        check("...net income " + HousingPicture.money(v.books().netIncome()) + " and revenue " + HousingPicture.money(v.books().revenue()),
                HousingPicture.money(v.books().netIncome()).equals(figure(cells, "Real Estate's books", "net income"))
                        && HousingPicture.money(v.books().revenue()).equals(figure(cells, "Real Estate's books", "revenue")));
        check("...the accounts' cash " + HousingPicture.money(v.accountCash()) + " and owed " + HousingPicture.money(v.accountCall()),
                HousingPicture.money(v.accountCash()).equals(figure(cells, "Common accounts", "cash in the accounts"))
                        && HousingPicture.money(v.accountCall()).equals(figure(cells, "Common accounts", "owed by owners")));
        check("...those left out: kept " + HousingPicture.count(v.left().kept()) + ", hosted " + HousingPicture.count(v.left().hosted()),
                HousingPicture.count(v.left().kept()).equals(figure(cells, "Who the month left out", "kept their home"))
                        && HousingPicture.count(v.left().hosted()).equals(figure(cells, "Who the month left out", "hosted by another household")));

        List<HousingPicture.TableLine> table = HousingPicture.table(v);
        int classes = 0;
        for (Form f : v.forms()) classes += f.classes().size();
        check("the table has one line a form and one a class: " + table.size() + " lines for " + v.forms().size() + " forms and " + classes + " classes", table.size() == v.forms().size() + classes);
        String bad = null;
        int i = 0;
        for (Form f : v.forms()) {
            HousingPicture.TableLine fl = table.get(i++);
            if (bad == null && !(fl.form() && fl.key().equals(HousingPicture.formKey(f.recipe())) && fl.cells().get(0).equals(f.name())
                    && fl.cells().get(1).equals(HousingPicture.count(f.homes())) && fl.cells().get(2).equals(HousingPicture.count(f.onSiteHomes()))))
                bad = f.name() + "'s line reads " + fl.cells();
            for (Home h : f.classes()) {
                HousingPicture.TableLine cl = table.get(i++);
                if (bad == null && !(!cl.form() && cl.cells().size() == HousingPicture.TABLE_HEADS.size() && cl.cells().get(0).contains(HousingPicture.classWords(h))
                        && cl.cells().get(1).equals(HousingPicture.count(h.homes())) && cl.cells().get(2).equals(HousingPicture.count(h.onSite()))
                        && cl.cells().get(4).equals(HousingPicture.count(h.realEstate().occupied())) && cl.cells().get(5).equals(HousingPicture.count(h.realEstate().vacant()))
                        && cl.cells().get(6).equals(HousingPicture.count(h.all().listed()))))
                    bad = f.name() + " " + h.id() + "'s line reads " + cl.cells() + " for " + h.homes() + " homes";
            }
        }
        expect("each form's line, then each of its classes', says its homes, homes on site, let, empty and listed as the view counts them", bad);
    }

    /* ================ the trading city (HO5) ================ */

    /**
     * HomeMarketCheck section 45's village (lifeVillage: buying on, owners in the cells' positions, none of its own trades for sale), loaded
     * as tradingDown loads it, and the month its established retire played (setFlows, then one lifeMonth): stage movers carry their homes
     * into the cells that buy, and the traders seek another door.
     */
    static Game trading(String label) {
        Game base = HomeMarketCheck.lifeVillage(label);
        Game g = HomeMarketCheck.reloaded(base, "the established retiring");
        HomeMarketCheck.Premise p = HomeMarketCheck.premiseOf(g, false);
        check("fixture: an established cell owns homes with more bedrooms than the door its retired cells would choose" + (p == null ? "" : " (" + p.from().key() + ": "
                + p.homes() + " homes of " + p.has() + " bedrooms, the door " + p.wants() + ")"), p != null);
        g.getHouseholdBalance().setFlows(0, 0, 0, 0, 0, 0, 0, HomeMarketCheck.STAGE_SHARE, 0);
        HomeMarketCheck.lifeMonth(g, "the month the established retire");
        HomeMarket hm = HomeMarketCheck.marketOf(g);
        System.out.printf("   %s: the month moved %.2f homes of stage, %.2f sought another door, %.2f bought one; %.2f homes sold%n", label,
                hm.flow(HomeMarket.STAGE_HOMES), hm.flow(HomeMarket.TRADERS_SEEKING), hm.flow(HomeMarket.TRADERS_BOUGHT), soldHomes(hm));
        return g;
    }

    /** The homes the month's closings sold, by every seller (HomeMarket.closedHomes()). */
    static double soldHomes(HomeMarket hm) {
        double s = 0;
        for (int i = 0; i < HousingView.SELLERS; i++) s += hm.closedHomes(i);
        return s;
    }

    /* ================ 11 ================ */

    /** Reading the households' homes changes nothing and reads the same twice (HousingView.homes() is pure). */
    static void pureHomes(Game g, String which) {
        String before = stateOf(g) + HomeMarketCheck.ledger(g);
        HousingView.Homes a = HousingView.homes(g);
        HousingView.Homes b = HousingView.homes(g);
        check(which + ": reading the households' homes twice reads equal records (view, owners, market, bank's books)", a.equals(b));
        check("...and changes no home market, parking, housing market, title, position, contract, cash or bank figure of the ledger", before.equals(stateOf(g) + HomeMarketCheck.ledger(g)));
        check("...the parts alone read the same as the parts of the whole", a.owning().equals(HousingView.owning(g)) && a.credit().equals(HousingView.credit(g))
                && a.market().equals(HousingView.market(g, a.view(), a.owning())));
    }

    /** Who owns, against the cells, the debt statistics' stages, the loans' balances and the inventory's titles. */
    static void owning(Game g, String which) {
        HouseholdBalance bal = g.getHouseholdBalance();
        HomeMarket hm = HomeMarketCheck.marketOf(g);
        HousingInventory inv = inv(g);
        HousingView.Owning o = HousingView.owning(g);
        double owed = bal.homeMortgageBalance(true) + bal.homeMortgageBalance(false);
        check("fixture: " + which + " has owners (" + bal.ownerHouseholds() + " households) and a mortgage owed (" + owed + ")", bal.ownerHouseholds() > 0 && owed > 0);

        double hh = 0, rateWeight = 0, payment = 0, arrears = 0, lostArrears = 0;
        double[] n = new double[4], own = new double[4];
        for (Household c : bal.cells()) {
            double k = c.households();
            if (!(k > 0)) continue;
            int s = switch (DebtStatistics.stage(c)) { case YOUNG -> 0; case ESTABLISHED -> 1; case SENIOR, ELDER -> 2; case OTHER -> 3; };
            hh += k;
            n[s] += k;
            own[s] += c.owners() * k;
            for (Map.Entry<Household.HomeKey, Household.HomePosition> e : c.homePositions().entrySet()) {
                Household.HomePosition p = e.getValue();
                rateWeight += p.rateWeight * k;
                payment += p.payment * k;
                // The arrears by the position's own sum, everything owed less the balance, on the homes standing and the lost (REV-HO5 P3-1, P3-4).
                arrears += (p.owed() - p.balance) * k;
                if (e.getKey().lost()) lostArrears += (p.owed() - p.balance) * k;
            }
        }
        same(which + ": households are the cells' with households", o.households(), hh);
        same("...owners are HouseholdBalance.ownerHouseholds()", o.owners(), bal.ownerHouseholds());
        same("...the young", o.young(), n[0]);
        same("...the young who own", o.youngOwners(), own[0]);
        same("...the established", o.established(), n[1]);
        same("...the established who own", o.establishedOwners(), own[1]);
        same("...the retired (senior and elder)", o.retired(), n[2]);
        same("...the retired who own", o.retiredOwners(), own[2]);
        same("...the rest, who neither buy nor sell", o.others(), n[3]);
        same("...the rest who own", o.othersOwners(), own[3]);
        close("...the four stages add to the households", o.young() + o.established() + o.retired() + o.others(), o.households(), 1e-12);
        close("...and their owners to the owners", o.youngOwners() + o.establishedOwners() + o.retiredOwners() + o.othersOwners(), o.owners(), 1e-12);
        check("...no stage has more owners than households (young " + o.youngOwners() + " of " + o.young() + ", established " + o.establishedOwners() + " of "
                + o.established() + ", retired " + o.retiredOwners() + " of " + o.retired() + ", the rest " + o.othersOwners() + " of " + o.others() + ")",
                o.youngOwners() <= o.young() * (1 + 1e-9) && o.establishedOwners() <= o.established() * (1 + 1e-9)
                        && o.retiredOwners() <= o.retired() * (1 + 1e-9) && o.othersOwners() <= o.others() * (1 + 1e-9));
        same("...the insured loans owed are HouseholdBalance.homeMortgageBalance(true)", o.insured(), bal.homeMortgageBalance(true));
        same("...the uninsured loans owed are homeMortgageBalance(false)", o.uninsured(), bal.homeMortgageBalance(false));
        same("...of which on homes that are gone, lostHomeBalance()", o.lostOwed(), bal.lostHomeBalance());
        check("...what is owed on homes that are gone is part of the uninsured loans (" + o.lostOwed() + " of " + o.uninsured() + ")", o.lostOwed() <= o.uninsured() * (1 + 1e-9));
        close("...the positions' rate x balance, every loan", o.rateWeight(), rateWeight, 1e-9);
        close("...the loans' level payments a month", o.payment(), payment, 1e-9);

        double standing = 0, value = 0;
        for (HousingInventory.Stock s : inv.stock()) {
            double held = inv.owned(s.key(), Owner.HOUSEHOLD);
            standing += held;
            value += held * hm.quote(s.key());
        }
        check(String.format("...the homes owned are the inventory's household-owned homes (%.9g, the inventory's %.9g)", o.homesOwned(), standing), near(o.homesOwned(), standing));
        check(String.format("...what they are worth is those homes at the market's quotes (%.9g, the inventory's at HomeMarket.quote() %.9g)", o.homeValue(), value), near(o.homeValue(), value));
        check("...the households' homes are a share of the homes standing, behind a share of those (" + o.homesBehind() + " of " + o.homesOwned() + ")",
                o.homesOwned() > 0 && o.homesBehind() >= 0 && o.homesBehind() <= o.homesOwned() * (1 + 1e-9));
        close(String.format("...the arrears are what every position owes beyond its balance, HomePosition.owed() less the balance, the lost homes' too (%.9g of it lost)",
                lostArrears), o.arrears(), arrears, 1e-9);
        if (o.homesBehind() > 0)
            check(which + ": some homes are behind (" + o.homesBehind() + ") and their arrears are a debt (" + o.arrears() + "), together", o.arrears() > 0);
        else
            System.out.printf("   %s: no home is behind on its bills (%.3f of %.2f), so no arrears are asserted: no fixture here causes any (arrears %.2f)%n", which, o.homesBehind(), o.homesOwned(), o.arrears());

        // the accessors are the division of the figures they name, by the model's own getters
        same("the owned share is the owners over the households", o.share(), bal.ownerHouseholds() / hh);
        same("...renters are the households that own no home", o.renters(), Math.max(0, hh - bal.ownerHouseholds()));
        same("...the young's share", o.youngShare(), n[0] > HousingView.DUST ? own[0] / n[0] : 0);
        same("...the established's share", o.establishedShare(), n[1] > HousingView.DUST ? own[1] / n[1] : 0);
        same("...the retired's share", o.retiredShare(), n[2] > HousingView.DUST ? own[2] / n[2] : 0);
        same("...owed is the insured and the uninsured loans", o.owed(), owed);
        same("...owed on the homes they still hold is what is owed less what a gone home leaves", o.owedOnStanding(), Math.max(0, owed - bal.lostHomeBalance()));
        same("...the book's rate is the rate x balance over what is owed", o.bookRate(), owed > 0 ? o.rateWeight() / owed : 0);
        check("...and it is a rate a year (" + o.bookRate() + ")", o.bookRate() > 0 && o.bookRate() < 1);
        same("...the behind share is the homes behind over the homes owned", o.behindShare(), o.homesOwned() > HousingView.DUST ? o.homesBehind() / o.homesOwned() : 0);
        same("...loan to value is what is owed on the homes held over what they are worth", o.loanToValue(), o.homeValue() > 0 ? o.owedOnStanding() / o.homeValue() : 0);
        System.out.printf("   %s: %.1f households, %.1f own (%.1f%%), owing %.0f at %.2f%% on %.1f homes worth %.0f (loan to value %.0f%%), %.2f behind, arrears %.0f%n", which,
                o.households(), o.owners(), 100 * o.share(), o.owed(), 100 * o.bookRate(), o.homesOwned(), o.homeValue(), 100 * o.loanToValue(), o.homesBehind(), o.arrears());
    }

    /* ================ 12 ================ */

    /** The market as the people meet it, against HomeMarket's quotes, closings, flows and rates, and the households' pay. With `trades`, the month's stage traders and HO2's laws. */
    static void meeting(Game g, String which, boolean trades) {
        HomeMarket hm = HomeMarketCheck.marketOf(g);
        HouseholdAccounts accounts = g.getHouseholds();
        View v = HousingView.of(g);
        HousingView.Owning o = HousingView.owning(g);
        HousingView.Market m = HousingView.market(g, v, o);

        double priced = 0, worth = 0;
        for (HousingInventory.Stock s : inv(g).stock()) {
            double q = hm.quote(s.key());
            if (!(q > 0) || !(s.homes() > 0)) continue;
            priced += s.homes();
            worth += s.homes() * q;
        }
        double price = priced > 0 ? worth / priced : 0;
        double sold = soldHomes(hm), soldValue = 0;
        for (int i = 0; i < HousingView.SELLERS; i++) soldValue += hm.closedValue(i);
        double income = (accounts.getWages() + accounts.getPensions()) * 12 / o.households();
        check(String.format("fixture: %s sold homes this month (%.4f homes for %.0f), prices its homes (%.0f homes at a mean %.0f) and pays wages and pensions (%.0f a household a year)",
                which, sold, soldValue, priced, price, income), sold > 0 && price > 0 && income > 0);

        close(which + ": the price is the homes-weighted mean quote of the classes priced", m.price(), price, 1e-9);
        check(String.format("...over the homes in those classes (%.9g, the inventory's %.9g)", m.priced(), priced), near(m.priced(), priced));
        check(String.format("...homes sold are every seller's closed homes (%.9g, the market's %.9g)", m.soldHomes(), sold), near(m.soldHomes(), sold));
        close("...and what they fetched is every seller's closed value", m.soldValue(), soldValue, 1e-9);
        close("...what a home sold for is the value over the homes", m.soldAt(), soldValue / sold, 1e-9);
        close("...the homes listed are the view's listed homes", m.listed(), v.listedHomes(), 1e-12);
        close("...a household's pay a year is the month's wages and pensions x 12 over the households", m.income(), income, 1e-9);
        close("...the price over the pay is the years of pay a home costs", m.priceOverIncome(), price / income, 1e-9);
        check(String.format("...months' supply is the homes listed over the homes sold (%.4f listed, %.4f months)", m.listed(), m.monthsForSale()),
                near(m.monthsForSale(), m.listed() / sold) && !Double.isInfinite(m.monthsForSale()));
        same("...a new mortgage's rate, insured, is HomeMarket.rate()", m.rateInsured(), hm.rate(g, true));
        same("...and uninsured", m.rateUninsured(), hm.rate(g, false));

        same("the homes the movers carried into the cells that buy are HomeMarket.STAGE_HOMES", m.stageHomes(), hm.flow(HomeMarket.STAGE_HOMES));
        same("...the homes the traders sought, TRADERS_SEEKING", m.seeking(), hm.flow(HomeMarket.TRADERS_SEEKING));
        same("...bought, TRADERS_BOUGHT", m.bought(), hm.flow(HomeMarket.TRADERS_BOUGHT));
        same("...traders who kept their homes, TRADERS_KEPT", m.kept(), hm.flow(HomeMarket.TRADERS_KEPT));
        same("...homes put up to trade up, TRADED_UP", m.tradedUp(), hm.flow(HomeMarket.TRADED_UP));
        same("...to trade down, TRADED_DOWN", m.tradedDown(), hm.flow(HomeMarket.TRADED_DOWN));
        same("...and what their sales left the sellers, NET_TRADE", m.netTrade(), hm.flow(HomeMarket.NET_TRADE));
        System.out.printf("   %s: a home costs %.0f (%.2f years of pay of %.0f), %.2f listed against %.2f sold: %.2f months; mortgage %.2f%% insured, %.2f%% not%n", which, m.price(),
                m.priceOverIncome(), m.income(), m.listed(), m.soldHomes(), m.monthsForSale(), 100 * m.rateInsured(), 100 * m.rateUninsured());
        if (!trades) return;

        double seeking = hm.flow(HomeMarket.TRADERS_SEEKING), bought = hm.flow(HomeMarket.TRADERS_BOUGHT);
        check(String.format("fixture: the month had stage traders (%.4f homes of stage movers, %.4f sought another door, %.4f bought one)", hm.flow(HomeMarket.STAGE_HOMES), seeking, bought),
                seeking > 0 && bought > 0);
        check(String.format("HO2's law as the view reads it: the homes bought and the homes kept are the homes sought (%.9g + %.9g, %.9g)", m.bought(), m.kept(), m.seeking()),
                near(m.bought() + m.kept(), m.seeking()));
        check(String.format("...and the homes put up to trade up and down are the homes bought (%.9g + %.9g, %.9g)", m.tradedUp(), m.tradedDown(), m.bought()),
                near(m.tradedUp() + m.tradedDown(), m.bought()));
    }

    /** A city that sold no home: months' supply is infinite, the mean sale price and the price over pay are none, with nothing priced. */
    static void noSale() {
        Game g = emptyCity();
        HomeMarket hm = HomeMarketCheck.marketOf(g);
        check("fixture: the empty city sold no home this month (" + soldHomes(hm) + ") and stands none (" + inv(g).homes() + ")", soldHomes(hm) == 0 && inv(g).homes() == 0);
        HousingView.Homes h = HousingView.homes(g);
        HousingView.Market m = h.market();
        check("an empty city's homes are read without a figure for what no home is: priced " + m.priced() + ", price " + m.price() + ", sold " + m.soldHomes(),
                m.priced() == 0 && m.price() == 0 && m.soldHomes() == 0 && m.soldValue() == 0 && m.soldAt() == 0);
        check("...no home sold: months' supply is infinite (" + m.monthsForSale() + ") with " + m.listed() + " listed", m.monthsForSale() == Double.POSITIVE_INFINITY);
        check("...no price over the pay either (" + m.priceOverIncome() + ")", m.priceOverIncome() == 0);
        check("...no stage trader (" + m.stageHomes() + " moved, " + m.seeking() + " seeking)", m.stageHomes() == 0 && m.seeking() == 0 && m.bought() == 0 && m.kept() == 0);
        check("...and no home owned (" + h.owning().homesOwned() + ", worth " + h.owning().homeValue() + "), so no loan to value (" + h.owning().loanToValue() + ")",
                h.owning().homesOwned() == 0 && h.owning().homeValue() == 0 && h.owning().loanToValue() == 0);
    }

    /* ================ 13 ================ */

    /**
     * What an owner was behind on when a disaster took the home stays owed: HomeMarket carries it to the lost key and the balance bills its
     * cure, so the owners' arrears count it (REV-HO5 P3-1), as their loans count the lost home's balance. Caused: one cell given a lost home
     * with arrears and no balance, read, and taken away again before anything else reads the city.
     */
    static void lostArrears(Game g, String which) {
        Household cell = null;
        Household.HomeKey key = null;
        for (Household c : g.getHouseholdBalance().cells()) {
            if (!(c.households() > 0)) continue;
            for (Household.HomeKey k : c.homePositions().keySet())
                if (!k.lost() && !c.homePositions().containsKey(k.destroyed())) { key = k.destroyed(); break; }
            if (key != null) { cell = c; break; }
        }
        check("fixture: " + which + " has a cell with a home standing and none of its kind lost", cell != null);
        if (cell == null) return;
        HousingView.Owning before = HousingView.owning(g);
        Household.HomePosition p = new Household.HomePosition();
        p.lost = 1;
        p.owedLoan = 1.5;
        p.owedFee = .25;
        p.owedTax = .125;
        p.owedCost = .0625;
        cell.homes.put(key, p);
        try {
            HousingView.Owning after = HousingView.owning(g);
            close(which + ": a lost home's arrears are in the owners' arrears, its four parts times the cell's households", after.arrears() - before.arrears(),
                    (p.owedLoan + p.owedFee + p.owedTax + p.owedCost) * cell.households(), 1e-9);
            same("...and it is no home owned", after.homesOwned(), before.homesOwned());
            same("...nor a home behind", after.homesBehind(), before.homesBehind());
            same("...nor a home worth anything", after.homeValue(), before.homeValue());
        } finally {
            cell.homes.remove(key);
        }
        same("...and taken away, the arrears are as they were", HousingView.owning(g).arrears(), before.arrears());
    }

    /** Every figure of the bank's books, against the getter it reads. */
    static void creditFigures(Game g, String which) {
        Bank bank = g.getBank();
        HomeMarket hm = HomeMarketCheck.marketOf(g);
        HousingView.Credit c = HousingView.credit(g);
        same(which + ": the card book is Bank.getCardBook()", c.cardBook(), bank.getCardBook());
        same("...the card's rate a year is Bank.cardRate() at the policy rate", c.cardRate(), bank.cardRate(g.getDebtManager().getPolicyRate()));
        same("...under the city's cap, CreditRules' cardRateCap()", c.cardCap(), bank.credit().cardRateCap());
        same("...the card debt of the families late, getHouseholdWatchedDebt()", c.cardLate(), bank.getHouseholdWatchedDebt());
        same("...set aside against it, getHouseholdAllowance()", c.cardAllowance(), bank.getHouseholdAllowance());
        same("...drawn this month, getLentToHouseholds()", c.cardDrawn(), bank.getLentToHouseholds());
        same("...repaid, getRepaidByHouseholds()", c.cardRepaid(), bank.getRepaidByHouseholds());
        same("...discharged in bankruptcy, HouseholdBalance.getWrittenOff()", c.chargedOff(), g.getHouseholdBalance().getWrittenOff());
        check("...the households' stage, getHouseholdStage() (" + c.stage() + ")", c.stage() == bank.getHouseholdStage());
        same("the home mortgage book is Bank.getHomeMortgageBook()", c.mortgageBook(), bank.getHomeMortgageBook());
        same("...of it insured, getInsuredHomeMortgageBook()", c.insuredBook(), bank.getInsuredHomeMortgageBook());
        same("...what the cohorts still owe is cohortLoans(true) and (false)", c.cohortsOwe(), hm.cohortLoans(true) + hm.cohortLoans(false));
        same("...lent on homes this month, getHomeLent()", c.lent(), bank.getHomeLent());
        same("...repaid, getHomeRepaid()", c.repaid(), bank.getHomeRepaid());
        same("...interest paid, getHomeInterest()", c.interest(), bank.getHomeInterest());
        same("...the bank's loss on homes not insured, getHomeWrittenOff()", c.writtenOff(), bank.getHomeWrittenOff());
        same("...what the treasury paid for insured losses, HomeMarket.insuranceClaimed()", c.claimed(), hm.insuranceClaimed());
        same("...the homes sold because their owners defaulted, closedHomes() of the default seller", c.defaultsSold(), hm.closedHomes(1 + HomeMarket.Kind.DEFAULT.ordinal()));
        same("...the book not insured is the book less the insured", c.uninsuredBook(), Math.max(0, bank.getHomeMortgageBook() - bank.getInsuredHomeMortgageBook()));
        same("...the late share of the card is the late debt over the book", c.lateShare(), bank.getCardBook() > 0 ? bank.getHouseholdWatchedDebt() / bank.getCardBook() : 0);
    }

    /**
     * The bank's books, the figures against the getters and the mortgage book against what is owed on the homes (the owners' and the cohorts').
     * `causes`: the city's month causes every flow of the two books and arrears, if only as a sliver, so each is asserted above nothing (REV-HO5 P3-4);
     * on the played city they are the path's, and reported.
     */
    static void lending(Game g, String which, boolean causes) {
        Bank bank = g.getBank();
        HousingView.Credit c = HousingView.credit(g);
        check(String.format("fixture: %s's bank holds home mortgages (%.2f) and a card book (%.2f)", which, bank.getHomeMortgageBook(), bank.getCardBook()),
                bank.getHomeMortgageBook() > 0 && bank.getCardBook() >= 0);
        creditFigures(g, which);
        // The month's own defaults sold are a sliver: defaultSold() causes one at a size.
        double defaulted = HomeMarketCheck.marketOf(g).closedHomes(1 + HomeMarket.Kind.DEFAULT.ordinal());
        System.out.printf("   %s: the month sold %.9g defaulted homes (the view %.9g)%n", which, defaulted, c.defaultsSold());
        double arrears = HousingView.owning(g).arrears();
        String flows = String.format("drawn %.3g, repaid %.3g, discharged %.3g on the cards; written off %.3g, claimed %.3g, defaulted homes sold %.3g; arrears %.3g",
                c.cardDrawn(), c.cardRepaid(), c.chargedOff(), c.writtenOff(), c.claimed(), c.defaultsSold(), arrears);
        if (causes)
            check(which + ": its month causes every flow of the two books, and arrears, each above nothing (" + flows + ")",
                    c.cardDrawn() > 0 && c.cardRepaid() > 0 && c.chargedOff() > 0 && c.writtenOff() > 0 && c.claimed() > 0 && c.defaultsSold() > 0 && arrears > 0);
        else
            System.out.printf("   %s: the month's flows, the path's: %s%n", which, flows);

        // The book Game strikes in refreshBank() is the owners' loans and the cohorts': as the month left it, and as the bank strikes it now.
        HousingView.Owning o = HousingView.owning(g);
        double off = c.mortgageBook() - (o.owed() + c.cohortsOwe());
        System.out.printf("   %s: the mortgage book as the month left it %.4f, the owners owe %.4f and the cohorts %.4f: off by %.6f%n", which, c.mortgageBook(), o.owed(), c.cohortsOwe(), off);
        AshbourneMendsCheck.refreshBank(g);
        HousingView.Credit s = HousingView.credit(g);
        o = HousingView.owning(g);
        check(String.format("%s: after the bank's strike, the mortgage book is what the owners owe and the cohorts (%.6f = %.6f + %.6f)", which, s.mortgageBook(), o.owed(), s.cohortsOwe()),
                Math.abs(s.mortgageBook() - (o.owed() + s.cohortsOwe())) <= 1e-9 * Math.max(1, s.mortgageBook()));
        check(String.format("...and its insured part is the owners' insured loans and the cohorts' (%.6f = %.6f + %.6f)", s.insuredBook(), o.insured(),
                g.getSectors().realEstate().homeMarket().cohortLoans(true)),
                Math.abs(s.insuredBook() - (o.insured() + g.getSectors().realEstate().homeMarket().cohortLoans(true))) <= 1e-9 * Math.max(1, s.insuredBook()));
        creditFigures(g, which + " after the strike");
        System.out.printf("   %s: card book %.0f at %.2f%% (cap %.2f%%), %.0f late, %.0f drawn and %.0f repaid; home mortgages %.0f (%.0f insured), %.0f lent, %.0f repaid, %.0f interest, %.0f written off%n",
                which, s.cardBook(), 100 * s.cardRate(), 100 * s.cardCap(), s.cardLate(), s.cardDrawn(), s.cardRepaid(), s.mortgageBook(), s.insuredBook(), s.lent(), s.repaid(), s.interest(), s.writtenOff());
    }

    /**
     * A defaulted home sold, at a size: the months of the fixtures sell a sliver of one (lending() asserts it), so one of the defaults' lots is
     * sold through the market's own close to the richest cell that can pay, and the bank's books are read again; that one sells is asserted (REV-HO5 P3-4).
     */
    static void defaultSold(Game g, String which) {
        HomeMarket hm = HomeMarketCheck.marketOf(g);
        HouseholdBalance bal = g.getHouseholdBalance();
        int seller = 1 + HomeMarket.Kind.DEFAULT.ordinal();
        double before = hm.closedHomes(seller);
        List<Household> buyers = new ArrayList<>();
        for (Household c : bal.cells()) if ((c instanceof WorkingHousehold || c instanceof RetiredHousehold) && c.households() > 0) buyers.add(c);
        buyers.sort((a, b) -> Double.compare(b.savings() * b.households(), a.savings() * a.households()));
        double sold = 0;
        for (HomeMarket.Listing l : hm.list(g, hm.infos(g))) {
            if (sold > 0 || l.cohort == null || l.cohort.kind != HomeMarket.Kind.DEFAULT || !(l.left > 0)) continue;
            for (Household b : buyers) {
                for (double q = l.left; q > 1e-3 && sold == 0; q /= 4) sold = hm.close(g, l, q, b.key(), 0).homes();
                if (sold > 0) break;
            }
        }
        double closed = hm.closedHomes(seller);
        check(String.format("fixture: %s sells a defaulted home (%d cohorts of the kind, %d buyers; defaultsSold %.4f)", which,
                hm.cohorts().stream().filter(c -> c.kind == HomeMarket.Kind.DEFAULT).count(), buyers.size(), closed), sold > 0);
        if (!(sold > 0)) return;
        check(String.format("fixture: a defaulted home sold through the market's close (%.6f homes, the month's defaults sold %.6f, %.6f before)", sold, closed, before), closed > before);
        check(String.format("the view counts the homes sold because their owners defaulted (%.6f)", HousingView.credit(g).defaultsSold()), HousingView.credit(g).defaultsSold() > 0);
        creditFigures(g, which + " with a defaulted home sold");
        check("...and the sale is in the month's sales as the market has it (sold " + HousingView.of(g).sales().soldHomes() + ")", HousingView.of(g).sales().soldHomes() >= sold - 1e-9);
    }
}
