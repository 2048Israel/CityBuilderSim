package ham.citybuildersim;

import ham.citybuildersim.HousingInventory.Key;
import ham.citybuildersim.HousingInventory.Owner;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

/**
 * Standing-home disposal and declining unsold asks (RES5): a landlord's ordinary or distressed exit lists its homes standing,
 * and an unsold row's ask falls a markdown a month, with nothing but a funded close moving a title, money or a price.
 *
 * WHY: HO1 stopped Real Estate demolishing homes for money, and then nothing took the place of the exit: the ordinary and
 * distressed rules refused ("its homes are held, not demolished for money") and the homes were held with their bills, listed
 * to nobody. The sellers who must sell asked 80% of the quote at the least, and an ask tied to the quote rose with it.
 *
 * What this has to prove (docs/queue/RES5.md, "Caused acceptance"; spec-real-estate 6.2):
 *  1. an ordinary exit lists Real Estate's homes standing: structure, land, material and money stay where they were;
 *  2. a distressed exit the same, its intent kept;
 *  3. an unsold row's ask falls a markdown a month with no inflow and no trade, and a rise in the quote does not lift it;
 *  4. a fresh, dearer inflow lifts a class's mean ask by composition only: the older row keeps falling, the markdown is its own flow;
 *  5. a seller's ask at the tick still sells nothing a buyer cannot fund: the homes are held, the row kept;
 *  6. a class Real Estate is selling lists its exit and no ordinary lot beside it: no home in two listings;
 *  7. tenants buy their own homes or refuse and stay tenants; a vacant home sold is lived in by its buyer;
 *  8. an exit sells under the lender's value to a household, and Real Estate buys no seller's lot in a class it is selling;
 *  9. a short sale: Real Estate's spare cash pays the gap, or the sale is refused; no insurance claim, no bank loss;
 * 10. a partial sale leaves the row and its ask; the last sale ends the row;
 * 11. a city saved mid-marketing and loaded asks and closes the next month as the city that saved;
 * 12. a redenomination scales the asks and the tick together;
 * 13. bounded rows: months of exits make no more rows than classes x intents x bands, and a thousand times the homes no more.
 * The stranger review's (REV-RES5, on 786f08f2c), each through the search or the month as a player's city reaches it:
 * 14. an exit's let homes of a class in several bands are several offers to its tenants: a fresh, dearer band hides no older, cheaper one;
 * 15. what tenants ask of their exit homes and do not get when the homes run out is not the class's demand: its quote stays its twin's;
 * 16. a fresh inflow a month or two after a markdown lifts no continuing row's ask: fresh homes keep a band of their own until first
 *     marked down, and rows that meet take the lower ask, the cut booked as markdown;
 * 17. a quote under the tick strikes no ask under it, and nothing closes under it.
 */
public class RES5Check {

    static int fails = 0;
    static int checks = 0;

    static void check(String label, boolean ok) {
        checks++;
        if (!ok) fails++;
        System.out.printf("%-110s %s%n", label, ok ? "OK" : "FAIL");
    }

    static void close(String label, double got, double want, double rel) {
        check(String.format("%s (%.6g, want %.6g)", label, got, want), Math.abs(got - want) <= rel * Math.max(1, Math.abs(want)));
    }

    static void section(String title) {
        System.out.println();
        System.out.println("--- " + title + " ---");
    }

    public static void main(String[] args) {
        section("1. an ordinary exit lists Real Estate's homes standing: structure, land, material and money stay");
        ordinaryExit();
        section("2. a distressed exit lists them too, its intent kept");
        distressedExit();
        section("3. an unsold row's ask falls a markdown a month with no inflow and no trade, and the quote does not lift it");
        declining();
        cohortsDecline();
        section("4. a dearer inflow moves a class's mean ask by composition only: the older row keeps falling");
        inflow();
        section("5. an ask at the tick sells nothing a buyer cannot fund: the homes are held and the row kept");
        unfunded();
        section("6. a class Real Estate is selling lists its exit and no ordinary lot beside it");
        noDuplicate();
        section("7. tenants buy their own homes or refuse and stay; a vacant home sold is its buyer's to live in");
        tenants();
        letQuote();
        tenantAsk();
        section("8. an exit sells under the lender's value, and Real Estate bids on no lot in a class it is selling");
        noSelfBid();
        section("9. a short sale: Real Estate's spare cash pays the gap or the sale is refused; no claim, no bank loss");
        shortSale();
        section("10. a partial sale leaves the row and its ask; the last sale ends it");
        partialAndLast();
        section("11. a city saved mid-marketing and loaded asks and closes the next month as the city that saved");
        reload();
        unbuilt();
        section("12. a redenomination scales the asks and the tick together");
        redenomination();
        section("13. bounded rows: months of exits, and a thousand times the homes, make no more rows than the bands");
        bounded();
        section("14. an exit's let homes in several bands are several offers to their tenants: a dearer band hides no cheaper one");
        tenantBands();
        section("15. what tenants ask of their exit homes and do not get is not the class's demand: the quote stays its twin's");
        tenantsLeft();
        section("16. a fresh inflow a month or two after a markdown lifts no continuing row's ask");
        freshApart();
        section("17. a quote under the tick strikes no ask under it, and nothing closes under it");
        subTick();
        System.out.println();
        System.out.println(checks + " checks, " + fails + " failed");
        System.exit(fails == 0 ? 0 : 1);
    }

    /* ================ fixtures ================ */

    /** Real Estate's titles of every class: owned, vacant and listed (vacant + occupied). */
    static double[] titles(Game g) {
        HousingInventory inv = g.getBuildingManager().getHousingInventory();
        double owned = 0, vacant = 0, listed = 0;
        for (HousingInventory.Stock s : inv.stock()) {
            Key k = s.key();
            owned += inv.owned(k, Owner.REAL_ESTATE);
            vacant += inv.vacant(k, Owner.REAL_ESTATE);
            listed += inv.listed(k, Owner.REAL_ESTATE, false) + inv.listed(k, Owner.REAL_ESTATE, true);
        }
        return new double[] {owned, vacant, listed};
    }

    /** What stands and where the money is: structures, land Real Estate uses, the city's old steel, and every money pool. */
    record Physical(long homes, long stack, double land, double metal, double[] pools) {
        static Physical of(Game g, BuildingsTemplate t) {
            return new Physical(g.getBuildingManager().getTotalHomes(), g.getBuildingManager().getQuantity(t.getId()),
                    g.getLandManager().usedBy(g.getSectors().realEstate().key()), g.getOldMetal().available(), MoneyAudit.pools(g));
        }
    }

    /** Every housing form standing, 40 structures each, all Real Estate's and nearly all vacant, its till full, the quotes struck; nobody buying. */
    static Game city(String label) {
        Game g = HomeMarketCheck.homeCity(label, 40);
        g.getEconomyManager().setSectorCash(g.getSectors().realEstate().key(), 1e8);
        HomeMarket hm = HomeMarketCheck.marketOf(g);
        hm.setHouseholdBuying(false);
        hm.list(g, hm.infos(g));
        return g;
    }

    /** A freehold class with twenty vacant homes or more (no common account), and its structure. */
    static HousingInventory.Stock freehold(Game g) { return HomeMarketCheck.pickClass(g, false, 20, -1); }

    static BuildingsTemplate templateOf(Game g, Key key) { return g.getBuildingManager().getTemplate(key.recipe()); }

    static HomeMarket.Exit exitOf(HomeMarket hm, Key key, HomeMarket.Intent intent, int band) {
        for (HomeMarket.Exit e : hm.exits()) if (e.recipe == key.recipe() && e.dwelling.equals(key.dwelling()) && e.intent == intent && e.band == band) return e;
        return null;
    }

    static List<HomeMarket.Listing> lotsOf(List<HomeMarket.Listing> ls, Key key) {
        List<HomeMarket.Listing> out = new ArrayList<>();
        for (HomeMarket.Listing l : ls) if (l.key.equals(key)) out.add(l);
        return out;
    }

    static HomeMarket.Listing exitLot(List<HomeMarket.Listing> ls, Key key, boolean occupied) {
        for (HomeMarket.Listing l : ls) if (l.key.equals(key) && l.exit != null && l.occupied == occupied) return l;
        return null;
    }

    /** Sets every exit row's ask, as a save would hold it. */
    static void setExitAsks(HomeMarket hm, double ask) {
        HomeMarket.Snapshot s = hm.snapshot();
        for (HomeMarket.Exit e : s.exits) e.ask = ask;
        hm.restore(s);
    }

    /* ================ 1, 2: the exits ================ */

    static void ordinaryExit() {
        Game g = HomeMarketCheck.homeCity("res5-ordinary", 4);
        var re = g.getSectors().realEstate();
        HomeMarket hm = re.homeMarket();
        BusinessInvestment bi = g.getBusinessInvestment();
        for (int i = 0; i < BusinessInvestment.RETIREMENT_LOSS_MONTHS; i++) bi.recordSectorResult(re.key(), -1);
        double[] measure = re.retirementDemandAndCapacity(g);
        double[] t0 = titles(g);
        BusinessInvestment.Decision d = bi.planRetirement(re, measure[0], measure[1], 0);
        System.out.printf("   %d loss months, Real Estate's own book: %,.0f people let against room for %,.0f; it holds %,.0f homes, %,.0f vacant, %,.0f listed%n",
                bi.getLossMonths(re.key()), measure[0], measure[1], t0[0], t0[1], t0[2]);
        System.out.printf("   the ordinary rule: build=%s, quantity %d of %s, \"%s\"%n", d.build, d.quantity, d.template == null ? "-" : d.template.getName(), d.reason);
        check("a landlord six months at a loss with its homes empty plans to sell some", d.build && d.quantity > 0 && d.template != null && d.template.getHousingRecipe() != null);
        if (!d.build || d.template == null) return;
        BuildingsTemplate t = d.template;
        Physical p0 = Physical.of(g, t);
        double cash0 = re.getCash(), owned0 = titles(g)[0];
        long held0 = re.standingHeld(t);
        long shed = g.retireForCheck(d, false);
        Physical p1 = Physical.of(g, t);
        double put = 0, want = 0;
        HousingInventory inv = HomeMarketCheck.invOf(g);
        for (HousingRecipe.Dwelling dw : t.getHousingRecipe().mix()) {
            Key k = new Key(t.getId(), dw.id());
            want += Math.min(d.quantity * (double) dw.count(), inv.owned(k, Owner.REAL_ESTATE));
            HomeMarket.Exit e = exitOf(hm, k, HomeMarket.Intent.ORDINARY, 0);
            put += e == null ? 0 : e.homes;
        }
        System.out.printf("   put up %,.0f homes of %d structures; Real Estate's line: \"%s\"%n", put, shed, g.getLastInvestment(re.key()));
        check("the funnel took the decision: its structures count as shed, so the distress rule waits", shed == d.quantity);
        close("...its homes are put up as ordinary exits, each class its share of the structures", put, want, 1e-12);
        check("...the structures stand: no home and no structure of the kind went", p1.homes() == p0.homes() && p1.stack() == p0.stack());
        check("...its ground is its own still and no steel came of it", p1.land() == p0.land() && p1.metal() == p0.metal());
        check("...no money moved: Real Estate's till and every money pool are as they were", re.getCash() == cash0 && Arrays.equals(p1.pools(), p0.pools()));
        check("...and every title is Real Estate's still", titles(g)[0] == owned0);
        check("its line says so", g.getLastInvestment(re.key()).startsWith("Put "));
        check("what it holds outside its sale fell by what it put up", re.standingHeld(t) == held0 - shed);
        double[] after = re.retirementDemandAndCapacity(g);
        check("...and its own book's room with it: the rule sees the exit (" + Math.round(after[1]) + " from " + Math.round(measure[1]) + ")", after[1] < measure[1]);
        List<HomeMarket.Listing> ls = hm.list(g, hm.infos(g));
        double listed = 0, ordinary = 0;
        for (HousingRecipe.Dwelling dw : t.getHousingRecipe().mix()) {
            Key k = new Key(t.getId(), dw.id());
            for (HomeMarket.Listing l : lotsOf(ls, k)) {
                if (l.exit != null) listed += l.left;
                else if (l.cohort == null) ordinary += l.left;
            }
        }
        close("the month lists them: the exit's lots hold every home put up", listed, put, 1e-12);
        check("...with no ordinary lot of Real Estate's beside them", ordinary == 0);
        check("...on the titles: Real Estate's listed homes are at least the exit's", titles(g)[2] >= put - 1e-9);
    }

    static void distressedExit() {
        Game g = HomeMarketCheck.homeCity("res5-distressed", 4);
        var re = g.getSectors().realEstate();
        HomeMarket hm = re.homeMarket();
        BusinessInvestment bi = g.getBusinessInvestment();
        bi.restoreLossMonths(Map.of(re.key(), BusinessInvestment.DISTRESS_LOSS_MONTHS));
        bi.restoreOperatingLossMonths(Map.of(re.key(), BusinessInvestment.DISTRESS_LOSS_MONTHS));
        g.getEconomyManager().setSectorCash(re.key(), -1e6);
        BusinessInvestment.Decision d = bi.planDistressRetirement(re, re.getCash(), 0);
        System.out.printf("   %d loss months, cash %,.0f: the distress rule: build=%s, quantity %d, \"%s\"%n",
                bi.getLossMonths(re.key()), re.getCash(), d.build, d.quantity, d.reason);
        check("a landlord overdrawn after two years of losses plans to sell some of its homes", d.build && d.quantity > 0 && d.template != null);
        if (!d.build || d.template == null) return;
        Physical p0 = Physical.of(g, d.template);
        long shed = g.retireForCheck(d, true);
        Physical p1 = Physical.of(g, d.template);
        double distressed = 0, ordinary = 0;
        for (HomeMarket.Exit e : hm.exits()) if (e.intent == HomeMarket.Intent.DISTRESSED) distressed += e.homes; else ordinary += e.homes;
        System.out.printf("   put up %,.0f homes of %d structures%n", distressed, shed);
        check("its homes are put up as distressed exits, and none as ordinary", shed == d.quantity && distressed > 0 && ordinary == 0);
        check("...the structures stand, the ground is its own, no steel, no money moved",
                p1.homes() == p0.homes() && p1.stack() == p0.stack() && p1.land() == p0.land() && p1.metal() == p0.metal() && Arrays.equals(p1.pools(), p0.pools()));
        HomeMarket.Snapshot s = hm.snapshot();
        hm.restore(s);
        boolean kept = true;
        for (HomeMarket.Exit e : hm.exits()) kept &= e.intent == HomeMarket.Intent.DISTRESSED;
        check("...and the intent is the row's until it is sold, a restore included", kept && !hm.exits().isEmpty());
    }

    /* ================ 3, 4: the asks ================ */

    static void declining() {
        Game g = city("res5-declining");
        HomeMarket hm = HomeMarketCheck.marketOf(g);
        HousingInventory.Stock s = freehold(g);
        check("fixture: a freehold class with vacant homes to sell", s != null);
        if (s == null) return;
        Key key = s.key();
        double quote = hm.quote(key);
        hm.exit(g, templateOf(g, key), 2, HomeMarket.Intent.ORDINARY);
        HomeMarket.Exit e0 = exitOf(hm, key, HomeMarket.Intent.ORDINARY, 0);
        check("fixture: the exit's row is struck at the class's quote (" + quote + ")", e0 != null && quote > 0 && Math.abs(e0.ask - quote) <= 1e-12 * quote);
        if (e0 == null) return;
        double homes = e0.homes, ask = e0.ask, owned0 = HomeMarketCheck.invOf(g).owned(key, Owner.REAL_ESTATE);
        boolean exact = true, flows = true, noTrade = true, held = true;
        double[] asks = new double[8];
        for (int month = 1; month <= 8; month++) {
            if (month == 4) {                                       // inflation: the class's quote up 10% in the middle of it
                HomeMarket.Snapshot snap = hm.snapshot();
                for (HomeMarket.ClassRow r : snap.classes) r.quote *= 1.1;
                hm.restore(snap);
            }
            hm.month(g);
            HomeMarket.Exit e = null;
            for (HomeMarket.Exit x : hm.exits()) if (x.key().equals(key)) e = x;
            if (e == null) { exact = false; break; }
            double want = ask * (1 - HomeMarket.MARKDOWN);
            exact &= Math.abs(e.ask - want) <= 1e-12 * want && e.age == month && e.homes == homes;
            flows &= Math.abs(hm.flow(HomeMarket.MARKDOWN_EXITS) - homes * (ask - e.ask)) <= 1e-9 * homes * ask;
            noTrade &= hm.flow(HomeMarket.EXIT_HOMES_SOLD) == 0 && hm.closedHomes(0) == 0;
            held &= HomeMarketCheck.invOf(g).owned(key, Owner.REAL_ESTATE) == owned0;
            asks[month - 1] = e.ask;
            ask = e.ask;
        }
        System.out.printf("   the ask from %,.4f: %s%n", e0.ask, Arrays.toString(Arrays.stream(asks).map(a -> Math.round(a * 1e4) / 1e4).toArray()));
        check("each month unsold the row asks MARKDOWN less, exactly, and counts the month listed", exact);
        check("...the quote's 10% rise in the fourth month did not lift it", exact && asks[3] < asks[2]);
        check("...what the month took off is the month's markdown flow, the homes x the cut", flows);
        check("...no sale was made or recorded, and Real Estate holds every title still", noTrade && held);
        check("the row has left the newest band after COHORT_AGE_STEP months", exitOf(hm, key, HomeMarket.Intent.ORDINARY, HomeMarket.band(8)) != null);
        // the tick: an ask a cent above it falls to it and stays, the homes held
        setExitAsks(hm, hm.tick() * 1.005);
        hm.month(g);
        double atTick = hm.exits().get(0).ask;
        hm.month(g);
        HomeMarket.Exit last = hm.exits().get(0);
        check("an ask falls no lower than the tick, and stays there with its homes held (" + last.ask + ")",
                atTick == hm.tick() && last.ask == hm.tick() && last.homes == homes && HomeMarketCheck.invOf(g).owned(key, Owner.REAL_ESTATE) == owned0);
        check("...the tick is a cent of today's money", hm.tick() == HomeMarket.ASK_TICK);
    }

    /** ...and a seller who must sell (an estate's homes, as the month takes them in) the same: its own ask, marked down, not the quote's. */
    static void cohortsDecline() {
        Game g = city("res5-cohorts");
        HomeMarket hm = HomeMarketCheck.marketOf(g);
        HousingInventory.Stock s = freehold(g);
        if (s == null) { check("fixture: a freehold class", false); return; }
        Key key = s.key();
        double quote = hm.quote(key);
        Household cell = HomeMarketCheck.workingCell(g, 0, 1000, 0);
        HomeMarketCheck.giveTitles(g, key, 3);
        hm.takeIn(g, List.of(new HouseholdBalance.HomeFlow(cell.key(), new Household.HomeKey(key.recipe(), key.dwelling(), false),
                HomeMarketCheck.totalPosition(3, quote, 0, .05, 0, 0, 0, 0))), HomeMarket.Kind.ESTATE);
        HomeMarket.Cohort c0 = estateOf(hm, key);
        check("fixture: an estate's three homes taken in, asking the class's quote (" + quote + ")", c0 != null && Math.abs(c0.ask - quote) <= 1e-12 * quote);
        close("...what came in is its own flow: three homes at the quote", hm.flow(HomeMarket.COHORT_VALUE_IN), 3 * quote, 1e-12);
        if (c0 == null) return;
        double ask = c0.ask, value0 = hm.cohortValue();
        boolean exact = true, flows = true, identity = true;
        for (int month = 1; month <= 6; month++) {
            if (month == 3) {
                HomeMarket.Snapshot snap = hm.snapshot();
                for (HomeMarket.ClassRow r : snap.classes) r.quote *= 1.1;
                hm.restore(snap);
            }
            double before = hm.cohortValue();
            hm.month(g);
            HomeMarket.Cohort c = estateOf(hm, key);
            if (c == null) { exact = false; break; }
            double want = ask * (1 - HomeMarket.MARKDOWN);
            exact &= Math.abs(c.ask - want) <= 1e-12 * want && c.homes == 3;
            flows &= Math.abs(hm.flow(HomeMarket.MARKDOWN_COHORTS) - 3 * (ask - c.ask)) <= 1e-9 * value0;
            double sold = hm.closedValue(1) + hm.closedValue(2) + hm.closedValue(3) + hm.closedValue(4);
            identity &= Math.abs(hm.cohortValue() - (before + hm.flow(HomeMarket.COHORT_VALUE_IN) - sold - hm.flow(HomeMarket.MARKDOWN_COHORTS))) <= 1e-9 * value0;
            ask = c.ask;
        }
        System.out.printf("   the estate's ask from %,.4f to %,.4f in six months unsold, the quote up 10%% in the third%n", c0.ask, ask);
        check("an estate's homes unsold ask MARKDOWN less each month, and the quote's rise did not lift them", exact);
        check("...the cut is the cohorts' markdown flow, and what they ask is what they asked, plus what came in, less sales and markdown", flows && identity);
    }

    static HomeMarket.Cohort estateOf(HomeMarket hm, Key key) {
        for (HomeMarket.Cohort c : hm.cohorts()) if (c.kind == HomeMarket.Kind.ESTATE && c.key().equals(key)) return c;
        return null;
    }

    static void inflow() {
        Game g = city("res5-inflow");
        HomeMarket hm = HomeMarketCheck.marketOf(g);
        HousingInventory.Stock s = freehold(g);
        if (s == null) { check("fixture: a freehold class", false); return; }
        Key key = s.key();
        BuildingsTemplate t = templateOf(g, key);
        hm.exit(g, t, 1, HomeMarket.Intent.ORDINARY);
        double struck = hm.exits().get(0).ask;
        for (int month = 0; month < HomeMarket.COHORT_AGE_STEP; month++) hm.month(g);
        HomeMarket.Exit old0 = exitOf(hm, key, HomeMarket.Intent.ORDINARY, 1);
        check("fixture: the first row has aged into the second band, marked down from the ask it was struck at", old0 != null && old0.ask < struck);
        if (old0 == null) return;
        HomeMarket.Snapshot snap = hm.snapshot();
        for (HomeMarket.ClassRow r : snap.classes) r.quote *= 1.2;
        hm.restore(snap);
        double mean0 = hm.exitValue() / hm.exitHomes(), value0 = hm.exitValue();
        hm.month(g);
        double in = hm.exit(g, t, 1, HomeMarket.Intent.ORDINARY);
        double markdown = hm.flow(HomeMarket.MARKDOWN_EXITS), valueIn = hm.flow(HomeMarket.EXIT_VALUE_IN), sold = hm.flow(HomeMarket.EXIT_VALUE_SOLD);
        HomeMarket.Exit old1 = exitOf(hm, key, HomeMarket.Intent.ORDINARY, HomeMarket.band(old0.age + 1)), fresh = exitOf(hm, key, HomeMarket.Intent.ORDINARY, 0);
        double mean1 = hm.exitValue() / hm.exitHomes();
        System.out.printf("   the old row %,.4f -> %,.4f; the new homes ask %,.4f; the class's mean ask %,.4f -> %,.4f%n",
                old0.ask, old1 == null ? Double.NaN : old1.ask, fresh == null ? Double.NaN : fresh.ask, mean0, mean1);
        check("the new homes are a row of their own, in the newest band, at the quote", fresh != null && in > 0 && Math.abs(fresh.ask - hm.quote(key)) <= 1e-12 * fresh.ask);
        check("...the old row fell its markdown all the same, its homes apart", old1 != null && Math.abs(old1.ask - old0.ask * (1 - HomeMarket.MARKDOWN)) <= 1e-12 * old0.ask
                && old1.homes == old0.homes);
        check("...the class's mean ask rose, by composition", mean1 > mean0);
        check("...and the markdown is its own flow: the old row's cut, nothing of the inflow", old1 != null && Math.abs(markdown - old0.homes * (old0.ask - old1.ask)) <= 1e-9 * value0);
        close("what the exits ask is what they asked, plus the inflow, less the sales and the markdown", hm.exitValue(), value0 + valueIn - sold - markdown, 1e-12);
    }

    /* ================ 5 to 10: the closings ================ */

    static void unfunded() {
        Game g = city("res5-unfunded");
        HomeMarket hm = HomeMarketCheck.marketOf(g);
        HousingInventory.Stock s = freehold(g);
        if (s == null) { check("fixture: a freehold class", false); return; }
        Key key = s.key();
        hm.exit(g, templateOf(g, key), 2, HomeMarket.Intent.DISTRESSED);
        setExitAsks(hm, hm.tick());
        for (Household h : g.getHouseholdBalance().cells()) h.savings = 0;
        Household cell = HomeMarketCheck.workingCell(g, 0, 1000, 0);
        check("fixture: a working cell of a thousand households, and nobody in the city with savings", cell != null);
        if (cell == null) return;
        List<HomeMarket.Listing> ls = hm.list(g, hm.infos(g));
        HomeMarket.Listing l = exitLot(ls, key, false);
        check("fixture: the exit is listed at the tick", l != null && l.price == hm.tick());
        if (l == null) return;
        double owned0 = HomeMarketCheck.invOf(g).owned(key, Owner.REAL_ESTATE);
        HomeMarketCheck.Cash c0 = HomeMarketCheck.cashOf(g);
        HomeMarket.Closed c = hm.close(g, l, 1, cell.key(), 0);
        check("a buyer who cannot pay the down payment and the tax buys nothing, at a cent a home", c.homes() == 0);
        check("...nothing moved: the title is Real Estate's, the money where it was", HomeMarketCheck.invOf(g).owned(key, Owner.REAL_ESTATE) == owned0
                && HomeMarketCheck.cashOf(g).total() == c0.total());
        hm.setHouseholdBuying(true);
        hm.month(g);
        hm.month(g);
        HomeMarket.Exit e = exitOf(hm, key, HomeMarket.Intent.DISTRESSED, HomeMarket.band(2));     // two months listed: its band says so
        check("two months of a market where nobody can fund one: the row is there, every home unsold", e != null && hm.exitHomes(key) == 2 * countOf(g, key)
                && HomeMarketCheck.invOf(g).owned(key, Owner.REAL_ESTATE) == owned0);
        check("...held at the tick and maintained: no demolition, no salvage, no forced sale", e != null && e.ask == hm.tick() && g.getBuildingManager().getQuantity(key.recipe()) > 0);
        // the control: savings and the bank's room, and the same lot sells
        cell.savings = 50 * hm.quote(key);
        HomeMarketCheck.bankRoom(g, 100 * hm.quote(key));
        ls = hm.list(g, hm.infos(g));
        l = exitLot(ls, key, false);
        c = l == null ? HomeMarket.Closed.NONE : hm.close(g, l, 1, cell.key(), 0);
        check("the control: the same buyer with savings and the bank's room buys one at the ask", c.homes() == 1);
    }

    static double countOf(Game g, Key key) {
        for (HousingRecipe.Dwelling d : templateOf(g, key).getHousingRecipe().mix()) if (d.id().equals(key.dwelling())) return d.count();
        return 0;
    }

    static void noDuplicate() {
        Game g = city("res5-duplicate");
        HomeMarket hm = HomeMarketCheck.marketOf(g);
        HousingInventory inv = HomeMarketCheck.invOf(g);
        HousingInventory.Stock s = freehold(g);
        if (s == null) { check("fixture: a freehold class", false); return; }
        Key key = s.key();
        HomeMarket.Snapshot lifted = hm.snapshot();
        for (HomeMarket.ClassRow r : lifted.classes) r.quote *= 3;   // the quotes well over the reserve, so Real Estate lists at its pace (ownerVillage's lift)
        hm.restore(lifted);
        List<HomeMarket.Listing> before = hm.list(g, hm.infos(g));
        double ordinary0 = 0;
        for (HomeMarket.Listing l : lotsOf(before, key)) if (l.exit == null && l.cohort == null) ordinary0 += l.left;
        System.out.printf("   before the exit, Real Estate's ordinary lots of the class: %,.1f homes%n", ordinary0);
        check("fixture: before the exit, Real Estate lists homes of the class at its pace", ordinary0 > 0);
        hm.exit(g, templateOf(g, key), 1, HomeMarket.Intent.ORDINARY);
        List<HomeMarket.Listing> after = hm.list(g, hm.infos(g));
        double exitLots = 0, ordinary = 0;
        for (HomeMarket.Listing l : lotsOf(after, key)) {
            if (l.exit != null) exitLots += l.left;
            else if (l.cohort == null) ordinary += l.left;
        }
        double listed = inv.listed(key, Owner.REAL_ESTATE, false) + inv.listed(key, Owner.REAL_ESTATE, true);
        check("with the exit, the class lists the exit's homes and no ordinary lot", ordinary == 0 && Math.abs(exitLots - hm.exitHomes(key)) <= 1e-12);
        close("...the titles listed are those homes, once", listed, exitLots, 1e-12);
        check("...never more than Real Estate holds", listed <= inv.owned(key, Owner.REAL_ESTATE) + 1e-9);
        boolean others = false;
        for (HomeMarket.Listing l : after) others |= !l.key.equals(key) && l.exit == null && l.cohort == null && l.left > 0;
        check("...and its classes it is not selling list as they did", others);
    }

    static void tenants() {
        Game g = city("res5-tenants");
        HomeMarket hm = HomeMarketCheck.marketOf(g);
        HousingInventory inv = HomeMarketCheck.invOf(g);
        HousingInventory.Stock s = freehold(g);
        if (s == null) { check("fixture: a freehold class", false); return; }
        Key key = s.key();
        BuildingsTemplate t = templateOf(g, key);
        double owned = inv.owned(key, Owner.REAL_ESTATE), occupied = Math.max(4, Math.floor(owned / 2));
        inv.list(key, Owner.REAL_ESTATE, 0, 0);
        inv.occupy(key, Owner.REAL_ESTATE, occupied);
        double vacant = inv.vacant(key, Owner.REAL_ESTATE);
        long structures = (long) Math.ceil((vacant + 3) / countOf(g, key));
        hm.exit(g, t, structures, HomeMarket.Intent.ORDINARY);
        double out = hm.exitHomes(key);
        List<HomeMarket.Listing> ls = hm.list(g, hm.infos(g));
        HomeMarket.Listing lv = exitLot(ls, key, false), lo = exitLot(ls, key, true);
        System.out.printf("   %,.0f homes, %,.0f let; the exit %,.0f: %,.0f listed vacant, %,.0f with their tenants%n",
                owned, occupied, out, lv == null ? 0 : lv.left, lo == null ? 0 : lo.left);
        check("the exit lists its vacant homes first, and the rest with their tenants", lv != null && lo != null
                && Math.abs(lv.left - vacant) <= 1e-9 && Math.abs(lo.left - (out - vacant)) <= 1e-9);
        if (lv == null || lo == null) return;
        Household tenant = HomeMarketCheck.workingCell(g, 0, 1000, 50 * hm.quote(key));
        Household poor = HomeMarketCheck.workingCell(g, 1, 1000, 0);
        HomeMarketCheck.bankRoom(g, 100 * hm.quote(key));
        double reOcc0 = inv.occupied(key, Owner.REAL_ESTATE), hhOcc0 = inv.occupied(key, Owner.HOUSEHOLD);
        HomeMarket.Closed refused = hm.close(g, lo, 1, poor.key(), 0);
        check("a tenant who cannot fund it refuses, and is a tenant still: the home let as it was",
                refused.homes() == 0 && inv.occupied(key, Owner.REAL_ESTATE) == reOcc0);
        HomeMarket.Closed bought = hm.close(g, lo, 1, tenant.key(), 0);
        check("a tenant who can buys the home it lives in: let no more, lived in by its owner, the homes' count the same",
                bought.homes() == 1 && Math.abs(inv.occupied(key, Owner.REAL_ESTATE) - (reOcc0 - 1)) <= 1e-9
                        && Math.abs(inv.occupied(key, Owner.HOUSEHOLD) - (hhOcc0 + 1)) <= 1e-9);
        double reVac0 = inv.vacant(key, Owner.REAL_ESTATE);
        HomeMarket.Closed vac = hm.close(g, lv, 1, tenant.key(), 0);
        check("a vacant home sold is its buyer's to live in: one vacancy fewer, one owner more at home",
                vac.homes() == 1 && Math.abs(inv.vacant(key, Owner.REAL_ESTATE) - (reVac0 - 1)) <= 1e-9
                        && Math.abs(inv.occupied(key, Owner.HOUSEHOLD) - (hhOcc0 + 2)) <= 1e-9);
        close("...and both came off the exit's row", hm.exitHomes(key), out - 2, 1e-12);
    }

    /**
     * An exit's let homes are offered to their own tenants alone: not the class's supply, so a class all let and all up for sale keeps its
     * twin's quote, month by month; its vacant homes are the market's, and a class all empty and all up for sale leans its quote down (the
     * played city, notes 5: counted, 98,000 let homes held the pressure at -1 and the quote fell 4% a month).
     */
    static void letQuote() {
        double[] let = twinQuotes("let", true), empty = twinQuotes("empty", false);
        if (let == null || empty == null) return;
        System.out.printf("   six months, nobody buying: all let, the quote %.6f with the exit, %.6f without; all empty, %.6f and %.6f (%,.0f listed, the twin %,.0f at its pace)%n",
                let[0], let[1], empty[0], empty[1], empty[2], empty[3]);
        check("a class all let and all up for sale keeps its twin's quote, to the bit: its tenants are not the class's market", let[0] == let[1] && let[2] == 0);
        check("...a class all empty and all up for sale leans its quote under its twin's, listing at its pace: an empty home for sale is anyone's",
                empty[0] < empty[1] && empty[2] > empty[3]);
    }

    /**
     * ...and a tenant's ask of its own exit home is not the class's demand either (counted, the tenants buying theirs, a thousand a month
     * in a class of 100,000, would hold the pressure at +1 and lift the quote 4% a month); an ask of an empty one is.
     */
    static void tenantAsk() {
        Game g = city("res5-tenant-ask");
        HomeMarket hm = HomeMarketCheck.marketOf(g);
        HousingInventory inv = HomeMarketCheck.invOf(g);
        HousingInventory.Stock s = freehold(g);
        if (s == null) { check("fixture: a freehold class", false); return; }
        Key key = s.key();
        inv.list(key, Owner.REAL_ESTATE, 0, 0);
        inv.occupy(key, Owner.REAL_ESTATE, Math.floor(inv.owned(key, Owner.REAL_ESTATE) / 2));
        hm.exit(g, templateOf(g, key), 1_000_000, HomeMarket.Intent.ORDINARY);
        Household buyer = HomeMarketCheck.workingCell(g, 0, 1000, 50 * hm.quote(key));
        HomeMarketCheck.bankRoom(g, 100 * hm.quote(key));
        double[] wanted = new double[2];
        for (int let = 0; let < 2; let++) {
            HomeMarket.MonthContext m = new HomeMarket.MonthContext(g, hm.infos(g));
            List<HomeMarket.Listing> ls = hm.list(m);
            int at = -1;
            for (int i = 0; i < ls.size(); i++)
                if (ls.get(i).exit != null && ls.get(i).key.equals(key) && ls.get(i).occupied == (let == 1)) at = i;
            if (at < 0) { check("fixture: the exit lists its homes " + (let == 1 ? "with their tenants" : "vacant"), false); return; }
            hm.ration(m, ls, List.of(new HomeMarket.Purchase(at, buyer.key(), 0, 1)));
            wanted[let] = hm.classRow(key).wanted;
        }
        System.out.printf("   one home asked of the exit: the class's demand %.0f for an empty one, %.0f for a let one (its tenant's)%n", wanted[0], wanted[1]);
        check("a tenant's ask of its own exit home is not the class's demand; an ask of an empty one is", wanted[0] == 1 && wanted[1] == 0);
    }

    /** Two twin cities, a freehold class all let (or all empty), the first putting all of it up; six months of the market: {its quote, the twin's, the first's vacant homes listed, the twin's listed}. */
    static double[] twinQuotes(String label, boolean let) {
        Game a = city("res5-" + label + "-exit"), b = city("res5-" + label + "-twin");
        HousingInventory.Stock s = freehold(a);
        if (s == null) { check("fixture: a freehold class", false); return null; }
        Key key = s.key();
        for (Game g : new Game[] {a, b}) {
            HousingInventory inv = HomeMarketCheck.invOf(g);
            inv.list(key, Owner.REAL_ESTATE, 0, 0);
            inv.occupy(key, Owner.REAL_ESTATE, let ? inv.owned(key, Owner.REAL_ESTATE) : 0);
        }
        HomeMarket ha = HomeMarketCheck.marketOf(a), hb = HomeMarketCheck.marketOf(b);
        ha.exit(a, templateOf(a, key), 1_000_000, HomeMarket.Intent.ORDINARY);
        double twinListed = 0, offered = 0;
        for (int month = 0; month < 6; month++) {
            ha.month(a);
            hb.month(b);
            twinListed += hb.classRow(key).listedVacant + hb.classRow(key).listedOccupied;
            offered += ha.classRow(key).listedVacant;
        }
        check("fixture (" + label + "): the exit holds the class" + (let ? ", the twin lists none of it" : ""), ha.exitHomes(key) > 0 && (!let || twinListed == 0));
        return new double[] { ha.quote(key), hb.quote(key), offered, twinListed };
    }

    static void noSelfBid() {
        Game g = city("res5-self-bid");
        HomeMarketCheck.lean(g);                                         // no utilities or wages: a home's lender's value is its rent's, and positive
        HomeMarket hm = HomeMarketCheck.marketOf(g);
        HousingInventory.Stock s = freehold(g);
        if (s == null) { check("fixture: a freehold class", false); return; }
        Key key = s.key();
        String cell = HomeMarketCheck.workingCell(g, 0, 1000, 0).key();
        double quote = hm.quote(key);
        // an estate's homes of the class at a fifth of the quote: under any lender's value Real Estate would buy them at
        HomeMarket.Snapshot snap = hm.snapshot();
        HomeMarket.Cohort c = new HomeMarket.Cohort();
        c.kind = HomeMarket.Kind.ESTATE; c.cell = cell; c.recipe = key.recipe(); c.dwelling = key.dwelling(); c.homes = 2; c.ask = .2 * quote;
        snap.cohorts.add(c);
        HomeMarket.Snapshot base = snap;
        hm.restore(base);
        HousingInventory inv = HomeMarketCheck.invOf(g);
        inv.transfer(key, Owner.REAL_ESTATE, Owner.ESTATE, 2, 0);
        HomeMarketCheck.fullOccupancy(inv, key);                         // its own homes let: V_L reads the rent they fetch
        var infos = hm.infos(g);
        double re0 = inv.owned(key, Owner.REAL_ESTATE);
        hm.realEstateBuys(g, hm.list(g, infos), infos);
        double boughtNoExit = inv.owned(key, Owner.REAL_ESTATE) - re0;
        check("the control: with no exit, Real Estate buys the estate's homes under its lender's value (" + boughtNoExit + ")", boughtNoExit > 0);
        // the same again with an exit of the class
        inv.transfer(key, Owner.REAL_ESTATE, Owner.ESTATE, boughtNoExit, 0);
        hm.restore(base);
        hm.exit(g, templateOf(g, key), 1, HomeMarket.Intent.DISTRESSED);
        infos = hm.infos(g);
        re0 = inv.owned(key, Owner.REAL_ESTATE);
        List<HomeMarket.Listing> ls = hm.list(g, infos);
        hm.realEstateBuys(g, ls, infos);
        check("selling the class, Real Estate bids on none of it: no round trip", inv.owned(key, Owner.REAL_ESTATE) == re0);
        inv.list(key, Owner.REAL_ESTATE, 0, 0);
        inv.occupy(key, Owner.REAL_ESTATE, 0);                           // its tenants gone: the exit's homes vacant to sell
        BuildingsTemplate t = templateOf(g, key);
        check("...the kind is one it is selling, which its build planner skips (RealEstate.plan(): no round trip)", hm.exiting(t.getId()));
        // ...and a household buys an exit home under the lender's value
        setExitAsks(hm, .2 * quote);
        ls = hm.list(g, hm.infos(g));
        HomeMarket.Listing l = exitLot(ls, key, false);
        Household buyer = HomeMarketCheck.workingCell(g, 1, 1000, 50 * quote);
        HomeMarketCheck.bankRoom(g, 100 * quote);
        HomeMarket.Closed sold = l == null ? HomeMarket.Closed.NONE : hm.close(g, l, 1, buyer.key(), 0);
        check("a household buys an exit's home at a fifth of the quote: an intentional exit accepts less", sold.homes() == 1 && Math.abs(sold.value() - .2 * quote) <= 1e-9 * quote);
    }

    static void shortSale() {
        Game g = city("res5-short-sale");
        HomeMarket hm = HomeMarketCheck.marketOf(g);
        EconomyManager em = g.getEconomyManager();
        var re = g.getSectors().realEstate();
        BusinessDebtManager lender = em.getBusinessDebtManager();
        HousingInventory.Stock s = freehold(g);
        if (s == null) { check("fixture: a freehold class", false); return; }
        Key key = s.key();
        lender.issueMortgage(re.key(), 1e9, g.getMonth());               // a landlord owing more than its homes fetch
        hm.exit(g, templateOf(g, key), 1, HomeMarket.Intent.DISTRESSED);
        setExitAsks(hm, hm.tick() * 100);
        Household buyer = HomeMarketCheck.workingCell(g, 0, 1000, 50 * hm.quote(key));
        HomeMarketCheck.bankRoom(g, 100 * hm.quote(key));
        // no spare cash: refused
        em.setSectorCash(re.key(), 0);
        List<HomeMarket.Listing> ls = hm.list(g, hm.infos(g));
        HomeMarket.Listing l = exitLot(ls, key, false);
        double debt0 = lender.getPrincipal(re.key()), owned0 = HomeMarketCheck.invOf(g).owned(key, Owner.REAL_ESTATE);
        HomeMarketCheck.Cash c0 = HomeMarketCheck.cashOf(g);
        HomeMarket.Closed refused = l == null ? HomeMarket.Closed.NONE : hm.close(g, l, 1, buyer.key(), 0);
        check("fixture: the exit is listed and its sale would release more debt than it fetches", l != null);
        check("a short sale Real Estate cannot fund the gap of is refused: nothing moved", refused.homes() == 0 && lender.getPrincipal(re.key()) == debt0
                && HomeMarketCheck.invOf(g).owned(key, Owner.REAL_ESTATE) == owned0 && HomeMarketCheck.cashOf(g).total() == c0.total());
        // spare cash: the gap paid from it
        em.setSectorCash(re.key(), 1e10);
        ls = hm.list(g, hm.infos(g));
        l = exitLot(ls, key, false);
        double till0 = em.getSectorCash(re.key()), claims0 = hm.insuranceClaimed(), lossU0 = hm.flow(HomeMarket.LOSS_UNINSURED), lossO0 = hm.flow(HomeMarket.LOSS_OTHER);
        HomeMarket.Closed sold = l == null ? HomeMarket.Closed.NONE : hm.close(g, l, 1, buyer.key(), 0);
        System.out.printf("   sold %,.0f for %,.4f; released %,.2f of debt, prepaid %,.2f; the till %,.2f -> %,.2f%n",
                sold.homes(), sold.value(), sold.released(), sold.prepaid(), till0, em.getSectorCash(re.key()));
        check("with spare cash the short sale closes, and the debt its homes secured is prepaid in full", sold.homes() == 1 && sold.released() > sold.value()
                && Math.abs(sold.prepaid() - sold.released()) <= 1e-9 * sold.released());
        close("...the gap from Real Estate's own till: it paid the debt less the price", till0 - em.getSectorCash(re.key()), sold.prepaid() - sold.value(), 1e-9);
        check("...no insurance claim and no loss for the bank: a landlord's markdown is not a default",
                hm.insuranceClaimed() == claims0 && hm.flow(HomeMarket.LOSS_UNINSURED) == lossU0 && hm.flow(HomeMarket.LOSS_OTHER) == lossO0);
    }

    static void partialAndLast() {
        Game g = city("res5-partial");
        HomeMarket hm = HomeMarketCheck.marketOf(g);
        HousingInventory.Stock s = freehold(g);
        if (s == null) { check("fixture: a freehold class", false); return; }
        Key key = s.key();
        hm.exit(g, templateOf(g, key), 1, HomeMarket.Intent.ORDINARY);
        double out = hm.exitHomes(key);
        Household buyer = HomeMarketCheck.workingCell(g, 0, 1000, 50 * hm.quote(key));
        HomeMarketCheck.bankRoom(g, 100 * out * hm.quote(key));
        hm.month(g);                                                    // a month unsold: its ask marked down once
        double ask = hm.exits().get(0).ask;
        List<HomeMarket.Listing> ls = hm.list(g, hm.infos(g));
        HomeMarket.Listing l = exitLot(ls, key, false);
        double part = Math.floor(out / 2);
        HomeMarket.Closed c1 = l == null ? HomeMarket.Closed.NONE : hm.close(g, l, part, buyer.key(), 0);
        HomeMarket.Exit e = exitOf(hm, key, HomeMarket.Intent.ORDINARY, HomeMarket.band(1));      // a month listed: its band says so
        check("a partial sale takes its homes off the row and leaves the rest at the ask", c1.homes() == part && e != null
                && Math.abs(e.homes - (out - part)) <= 1e-12 && e.ask == ask);
        close("...at the row's ask", c1.value(), part * ask, 1e-12);
        HomeMarket.Closed c2 = l == null ? HomeMarket.Closed.NONE : hm.close(g, l, out - part, buyer.key(), 0);
        check("the last sale takes the rest", c2.homes() == out - part && hm.exitHomes(key) <= 1e-9);
        hm.markAsksDown();
        check("...and the row is gone: nothing left to mark down", hm.exits().isEmpty());
        close("the month's exit sales: every home, at the ask", hm.flow(HomeMarket.EXIT_VALUE_SOLD), out * ask, 1e-12);
        close("...with their months listed", hm.flow(HomeMarket.EXIT_MONTHS_SOLD), out * 1, 1e-12);
    }

    /* ================ 11 to 13: the save, the money, the rows ================ */

    static void reload() {
        Game g = HomeMarketCheck.ownerVillage("res5-reload", HomeMarketCheck.VACANT_BLOCKS);
        HomeMarket hm = HomeMarketCheck.marketOf(g);
        BuildingsTemplate t = null;
        for (HousingInventory.Stock s : HomeMarketCheck.invOf(g).stock())
            if (HomeMarketCheck.invOf(g).vacant(s.key(), Owner.REAL_ESTATE) >= 2) { t = templateOf(g, s.key()); break; }
        check("fixture: the live village has vacant homes of Real Estate's", t != null);
        if (t == null) return;
        hm.exit(g, t, 1, HomeMarket.Intent.ORDINARY);
        hm.setHouseholdBuying(true);
        for (int w = 0; w < 4; w++) ParkingCheck.play(g, 0);
        check("fixture: four months of marketing, an exit still listed", hm.exitHomes() > 0);
        Game back = HomeMarketCheck.reloaded(g, "res5 mid-marketing");
        HomeMarket bm = HomeMarketCheck.marketOf(back);
        check("the loaded city holds the exits as saved: rows, asks, months and bands", HomeMarketCheck.identical(hm.snapshot(), bm.snapshot())
                && rows(hm).equals(rows(bm)));
        ParkingCheck.play(g, 0);
        ParkingCheck.play(back, 0);
        System.out.printf("   the next month: %,.2f exit homes asking %,.4f, %,.2f sold; loaded: %,.2f asking %,.4f, %,.2f sold%n",
                hm.exitHomes(), hm.exitValue(), hm.flow(HomeMarket.EXIT_HOMES_SOLD), bm.exitHomes(), bm.exitValue(), bm.flow(HomeMarket.EXIT_HOMES_SOLD));
        check("...and the next month asks and closes the same, to the bit", HomeMarketCheck.identical(hm.snapshot(), bm.snapshot()));
    }

    /** A form Real Estate never built: none held, none put up, and the planner's questions of it answer without a fault (the played city, 12-06: the inventory refuses a class it does not know). */
    static void unbuilt() {
        Game g = HomeMarketCheck.ownerVillage("res5-unbuilt", HomeMarketCheck.VACANT_BLOCKS);
        ham.citybuildersim.sectors.RealEstate re = g.getSectors().realEstate();
        HomeMarket hm = HomeMarketCheck.marketOf(g);
        java.util.Set<Integer> built = new java.util.HashSet<>();
        for (HousingInventory.Stock s : HomeMarketCheck.invOf(g).stock()) built.add(s.key().recipe());
        int forms = 0;
        boolean none = true;
        String fault = null;
        try {
            for (BuildingsTemplate t : g.getBuildingManager().getTemplatesBySector(re.key())) {
                if (t.getHousingRecipe() == null || built.contains(t.getId())) continue;
                forms++;
                none &= re.sellsStanding(t) && re.standingHeld(t) == 0 && re.limitSpareRetirement(t, 5, 0) == 0
                        && hm.exit(g, t, 5, HomeMarket.Intent.ORDINARY) == 0;
            }
        } catch (RuntimeException e) { fault = e.toString(); }
        System.out.printf("   %d forms of Real Estate's never built in the village (%d built); fault: %s%n", forms, built.size(), fault);
        check("fixture: the village leaves forms of Real Estate's unbuilt", forms > 0);
        check("a form never built holds no standing homes and puts none up, without a fault", fault == null && none && hm.exits().isEmpty());
    }

    static List<String> rows(HomeMarket hm) {
        List<String> out = new ArrayList<>();
        for (HomeMarket.Exit e : hm.exits()) out.add(e.recipe + "/" + e.dwelling + "/" + e.intent + "/" + e.band + "/" + e.age + "/" + Double.doubleToLongBits(e.ask));
        for (HomeMarket.Cohort c : hm.cohorts()) out.add(c.kind + "/" + c.cell + "/" + c.band + "/" + c.age + "/" + Double.doubleToLongBits(c.ask));
        return out;
    }

    static void redenomination() {
        Game g = city("res5-redenomination");
        HomeMarket hm = HomeMarketCheck.marketOf(g);
        HousingInventory.Stock s = freehold(g);
        if (s == null) { check("fixture: a freehold class", false); return; }
        hm.exit(g, templateOf(g, s.key()), 1, HomeMarket.Intent.ORDINARY);
        hm.month(g);
        double ask = hm.exitValue(), tick = hm.tick(), scale = 1e-3;
        hm.redenominate(scale);
        close("a redenomination scales what the exits ask", hm.exitValue(), ask * scale, 1e-12);
        close("...and the tick with it: the least an ask falls to is the same money", hm.tick(), tick * scale, 1e-12);
        setExitAsks(hm, hm.tick() * 1.001);
        hm.month(g);
        check("...an ask falls to the new tick, not the old", hm.exits().get(0).ask == tick * scale);
    }

    static void bounded() {
        Game g = city("res5-bounded");
        HomeMarket hm = HomeMarketCheck.marketOf(g);
        HousingInventory inv = HomeMarketCheck.invOf(g);
        int classes = inv.stock().size();
        int most = 0;
        for (int month = 0; month < 36; month++) {
            for (HousingForms.Form f : HousingForms.ALL) {
                BuildingsTemplate t = g.getBuildingManager().getTemplate(f.id());
                if (t != null && t.getHousingRecipe() != null) hm.exit(g, t, 1, month % 2 == 0 ? HomeMarket.Intent.ORDINARY : HomeMarket.Intent.DISTRESSED);
            }
            hm.month(g);
            most = Math.max(most, hm.exits().size());
        }
        int bound = classes * HomeMarket.Intent.values().length * (HomeMarket.band(Integer.MAX_VALUE) + 1);
        System.out.printf("   36 months of exits of every form, of both intents: at most %d rows; the bound %d (%d classes x 2 intents x %d bands)%n",
                most, bound, classes, HomeMarket.band(Integer.MAX_VALUE) + 1);
        check("rows never pass classes x intents x bands", most > 0 && most <= bound);
        // a thousand times the homes put up makes no more rows
        Game a = city("res5-one"), b = city("res5-thousand");
        HousingInventory.Stock s = freehold(a);
        if (s == null) { check("fixture: a freehold class", false); return; }
        BuildingsTemplate t = templateOf(a, s.key());
        HomeMarketCheck.marketOf(a).exit(a, t, 1, HomeMarket.Intent.ORDINARY);
        HomeMarketCheck.marketOf(b).exit(b, templateOf(b, s.key()), 1000, HomeMarket.Intent.ORDINARY);
        int ra = HomeMarketCheck.marketOf(a).exits().size(), rb = HomeMarketCheck.marketOf(b).exits().size();
        check("a thousand structures' worth put up is as many rows as one's (" + ra + ", " + rb + ")", ra > 0 && ra == rb);
    }

    /* ================ 14 to 17: the stranger review's (REV-RES5) ================ */

    /** Sets the ask of a class's exit rows only, as a save would hold it. */
    static void setExitAsk(HomeMarket hm, Key key, double ask) {
        HomeMarket.Snapshot s = hm.snapshot();
        for (HomeMarket.Exit e : s.exits) if (e.recipe == key.recipe() && e.dwelling.equals(key.dwelling())) e.ask = ask;
        hm.restore(s);
    }

    /** The savings a household needs to put down the least it may on a home at this price, with the closing tax. */
    static double leastDown(Game g, double price) {
        return (HomeLoan.DOWN_TIERS[g.getBank().credit().firstTier()] + HomeLoan.CLOSING_TAX) * price;
    }

    /** A class every home of which is Real Estate's and let. */
    static void allLet(Game g, Key key) {
        HousingInventory inv = HomeMarketCheck.invOf(g);
        inv.list(key, Owner.REAL_ESTATE, 0, 0);
        inv.occupy(key, Owner.REAL_ESTATE, inv.owned(key, Owner.REAL_ESTATE));
    }

    /**
     * A class's let homes put up in two bands, an older one marked down and a fresh one at the quote, are two offers to its tenants, its
     * tenants spread over them as the homes are: those who can pay only the older one's ask buy their homes in it (REV-RES5 1: the search
     * kept one tenants' offer a class, the last, and a fresh, dearer band hid the cheaper one from every tenant). Through the search.
     */
    static void tenantBands() {
        Game g = city("res5-bands");
        HomeMarket hm = HomeMarketCheck.marketOf(g);
        HousingInventory.Stock s = freehold(g);
        if (s == null) { check("fixture: a freehold class", false); return; }
        Key key = s.key();
        BuildingsTemplate t = templateOf(g, key);
        allLet(g, key);
        hm.exit(g, t, 1, HomeMarket.Intent.ORDINARY);
        for (int month = 0; month < HomeMarket.COHORT_AGE_STEP; month++) hm.month(g);
        setExitAsk(hm, key, .6 * hm.quote(key));                          // the old band as fifty months unsold leave it
        hm.exit(g, t, 1, HomeMarket.Intent.ORDINARY);                     // ...and as many homes more, fresh, at the quote
        List<HomeMarket.Listing> ls = new ArrayList<>();                  // the class's exit lots alone on the market, so its tenants weigh their own homes
        for (HomeMarket.Listing l : hm.list(g, hm.infos(g))) if (l.key.equals(key) && l.exit != null) ls.add(l);
        int cheap = -1, dear = -1, offers = 0;
        for (int i = 0; i < ls.size(); i++) {
            HomeMarket.Listing l = ls.get(i);
            if (!l.key.equals(key) || l.exit == null || !l.occupied) continue;
            offers++;
            if (cheap < 0 || l.price < ls.get(cheap).price) cheap = i;
            if (dear < 0 || l.price > ls.get(dear).price) dear = i;
        }
        check("fixture: the class's let homes for sale are two offers, an older band at .6 of the quote and a fresh one at it (" + offers + ")",
                offers == 2 && cheap >= 0 && dear >= 0 && ls.get(cheap).price < .7 * ls.get(dear).price);
        if (offers != 2) return;
        HomeMarket.Listing lc = ls.get(cheap), ld = ls.get(dear);
        double savings = Math.sqrt(leastDown(g, lc.price) * leastDown(g, ld.price)), seekers = 10 * (lc.left + ld.left);
        Household cell = HomeMarketCheck.workingCell(g, 0, seekers, savings);
        HomeMarketCheck.bankRoom(g, seekers * ld.price);
        List<HomeMarket.Purchase> ps = hm.search(g, ls, List.of(HomeMarketCheck.lone(cell.key(), HomeMarketCheck.fixed(1e12, 1e12, 0, 0, savings), key, seekers)));
        double ofCheap = 0, ofDear = 0;
        for (HomeMarket.Purchase p : ps) { if (p.listing() == cheap) ofCheap += p.quantity(); if (p.listing() == dear) ofDear += p.quantity(); }
        System.out.printf("   %,.0f tenants with %.4f each, enough down for %.4f and not %.4f: they buy %.4f of the older band's %.4f, %.4f of the fresh band's %.4f%n",
                seekers, savings, lc.price, ld.price, ofCheap, lc.left, ofDear, ld.left);
        check("tenants who can pay only the older band's ask buy their homes in it, all of them: it is an offer of theirs beside the fresh one",
                ofCheap > 0 && Math.abs(ofCheap - lc.left) <= 1e-9 * lc.left);
        check("...and ask nothing of the fresh band they cannot pay", ofDear == 0);
    }

    /**
     * Tenants who ask more of their exit homes than there are: what they are left wanting is not the class's demand (its let homes for sale
     * are not its supply, list()), so the month's quote is its twin's, whose tenants asked nothing (REV-RES5 2: the search told it to the
     * class, and the quote rose on homes it kept out of the supply). The month's steps: the listing, the search, the closings, the quote.
     */
    static void tenantsLeft() {
        double[] quote = new double[2], wanted = new double[2];
        double lot = 0, bought = 0, seekers = 0;
        for (int twin = 0; twin < 2; twin++) {
            Game g = city("res5-left-" + twin);
            HomeMarket hm = HomeMarketCheck.marketOf(g);
            HousingInventory.Stock s = freehold(g);
            if (s == null) { check("fixture: a freehold class", false); return; }
            Key key = s.key();
            allLet(g, key);
            hm.exit(g, templateOf(g, key), 1, HomeMarket.Intent.ORDINARY);
            double least = hm.quote(key);                                 // the cheapest home anyone may take: no class lists under its quote
            for (Key k : hm.infos(g).keySet()) least = Math.min(least, hm.quote(k));
            setExitAsk(hm, key, .4 * least);                              // ...and the tenants' own at less than half of it
            double ask = .4 * least, savings = 1.5 * leastDown(g, ask);   // so their own is the one home they can pay
            seekers = 1000;
            Household cell = HomeMarketCheck.workingCell(g, 0, seekers, savings);
            HomeMarketCheck.bankRoom(g, seekers * ask);
            HomeMarket.MonthContext m = new HomeMarket.MonthContext(g, hm.infos(g));
            List<HomeMarket.Listing> ls = hm.list(m);
            HomeMarket.Listing own = exitLot(ls, key, true);
            if (own == null) { check("fixture: the exit lists its let homes", false); return; }
            List<HomeMarket.Purchase> ps = twin == 1 ? List.of()
                    : hm.search(m, ls, List.of(HomeMarketCheck.lone(cell.key(), HomeMarketCheck.fixed(1e12, 1e12, 0, 0, savings), key, seekers)));
            if (twin == 0) { lot = own.left; for (HomeMarket.Purchase p : ps) bought += p.quantity(); }
            hm.closeMonth(m, ls, ps);
            wanted[twin] = hm.classRow(key).wanted;
            hm.strikeTrades(m);
            quote[twin] = hm.quote(key);
        }
        System.out.printf("   %,.0f tenants ask for their %,.0f homes for sale and get %,.4f; the class's demand %.4f (the twin's %.4f); the quote %.9f (the twin's %.9f)%n",
                seekers, lot, bought, wanted[0], wanted[1], quote[0], quote[1]);
        check("fixture: the tenants' own homes for sale run out, every one bought, most of them left wanting", lot > 0 && Math.abs(bought - lot) <= 1e-9 * lot && seekers > 2 * lot);
        check("what they are left wanting is not the class's demand", wanted[0] == 0 && wanted[1] == 0);
        check("...and the class's quote is its twin's, whose tenants asked nothing, to the bit", quote[0] == quote[1]);
    }

    /** The row of a class's exits, or its cohorts of a kind, that has stood longest (rows that meet keep the older months). */
    static double[] oldest(HomeMarket hm, Key key, HomeMarket.Kind kind) {
        double[] out = null;
        if (kind == null) {
            for (HomeMarket.Exit e : hm.exits()) if (e.key().equals(key) && (out == null || e.age > out[0])) out = new double[] {e.age, e.ask, e.homes};
        } else {
            for (HomeMarket.Cohort c : hm.cohorts()) if (c.kind == kind && c.key().equals(key) && (out == null || c.age > out[0])) out = new double[] {c.age, c.ask, c.homes};
        }
        return out;
    }

    /** The homes of a class a seller kind holds for sale, all its rows. */
    static double cohortHomes(HomeMarket hm, HomeMarket.Kind kind, Key key) {
        double homes = 0;
        for (HomeMarket.Cohort c : hm.cohorts()) if (c.kind == kind && c.key().equals(key)) homes += c.homes;
        return homes;
    }

    static double soldValue(HomeMarket hm) { return hm.closedValue(1) + hm.closedValue(2) + hm.closedValue(3) + hm.closedValue(4); }

    /**
     * Fresh homes one month and two after the first were marked down, at a quote 20% up each time: a leaver's through the month's intake,
     * and an exit's; the row that has stood longest asks its own ask less the markdown, no more, and what the asks hold is what they held,
     * plus what came in, less sales and markdown (REV-RES5 3: band 0 held rows a month or two marked down, and fresh homes at a dearer
     * quote averaged their ask up).
     */
    static void freshApart() {
        Game g = city("res5-fresh");
        HomeMarket hm = HomeMarketCheck.marketOf(g);
        HousingInventory.Stock s = freehold(g);
        if (s == null) { check("fixture: a freehold class", false); return; }
        Key key = s.key();
        HousingInventory.Stock s2 = HomeMarketCheck.pickClass(g, false, 20, key.recipe());
        if (s2 == null) { check("fixture: a second freehold class, of another form", false); return; }
        Key key2 = s2.key();
        BuildingsTemplate t2 = templateOf(g, key2);
        Household.HomeKey hk = new Household.HomeKey(key.recipe(), key.dwelling(), false);
        HomeMarketCheck.giveTitles(g, key, 9);
        boolean cohortsKept = true, exitsKept = true, cohortsIdentity = true, exitsIdentity = true, fixture = true;
        StringBuilder story = new StringBuilder();
        for (int month = 0; month < 3; month++) {
            if (month > 0) {                                              // the quotes 20% up, and fresh homes of both
                HomeMarket.Snapshot snap = hm.snapshot();
                for (HomeMarket.ClassRow r : snap.classes) r.quote *= 1.2;
                hm.restore(snap);
            }
            double[] c0 = oldest(hm, key, HomeMarket.Kind.OUTBOUND), e0 = oldest(hm, key2, null);
            g.getHouseholdBalance().captureOutboundHomes(hk, HomeMarketCheck.totalPosition(3, hm.quote(key), 0, 0, 0, 0, 0, 0), 1);
            hm.exit(g, t2, 1, HomeMarket.Intent.ORDINARY);
            double cohortsBefore = hm.cohortValue(), exitsBefore = hm.exitValue(), sold0 = soldValue(hm);
            hm.month(g);
            double[] c1 = oldest(hm, key, HomeMarket.Kind.OUTBOUND), e1 = oldest(hm, key2, null);
            fixture &= c1 != null && e1 != null && (month == 0 || (c0 != null && e0 != null && c1[2] > c0[2] && e1[2] > e0[2]));
            if (month > 0 && c0 != null && c1 != null) cohortsKept &= c1[1] <= c0[1] * (1 - HomeMarket.MARKDOWN) * (1 + 1e-12);
            if (month > 0 && e0 != null && e1 != null) exitsKept &= e1[1] <= e0[1] * (1 - HomeMarket.MARKDOWN) * (1 + 1e-12);
            double scale = Math.max(1, cohortsBefore + exitsBefore);
            cohortsIdentity &= Math.abs(hm.cohortValue() - (cohortsBefore + hm.flow(HomeMarket.COHORT_VALUE_IN) - (soldValue(hm) - sold0) - hm.flow(HomeMarket.MARKDOWN_COHORTS))) <= 1e-9 * scale;
            exitsIdentity &= Math.abs(hm.exitValue() - (exitsBefore - hm.flow(HomeMarket.EXIT_VALUE_SOLD) - hm.flow(HomeMarket.MARKDOWN_EXITS))) <= 1e-9 * scale;
            if (c1 != null && e1 != null)
                story.append(String.format("%n   month %d: the leavers' oldest row %.4f (%.0f homes), the exit's %.4f (%.0f homes), the quotes %.4f and %.4f",
                        month + 1, c1[1], c1[2], e1[1], e1[2], hm.quote(key), hm.quote(key2)));
        }
        System.out.println(story.toString().substring(1));
        check("fixture: three months of fresh homes, a leaver's through the month's intake and an exit's, each month at a quote 20% up", fixture);
        check("a leaver's row asks its own ask less the markdown, no more, when fresh, dearer homes come in a month and two after its first cut", cohortsKept);
        check("...and an exit's row the same", exitsKept);
        check("...what the rows ask is what they asked, plus what came in, less sales and markdown: a merge's cut is markdown", cohortsIdentity && exitsIdentity);
        boolean came = true, own = true;
        for (int months = 1; months <= 2; months++) {
            boolean[] f = freshLots(months);
            came &= f[0]; own &= f[1] && f[2];
        }
        check("fixture: a month and two months after the first homes were listed and marked down, fresh ones taken in by the month's intake", came);
        check("...are listed as a lot of their own at the quote they came in at, never a marked-down row's ask, a leaver's and an exit's alike", own);
    }

    /**
     * A leaver's homes and an exit listed and marked down for so many months, then fresh ones of each at a quote 20% up, taken in as the month
     * takes them in and listed as it lists them: {the leaver's fresh homes came in, they are a lot at their own quote, the exit's are}. Under
     * the first law (band 0 = up to COHORT_AGE_STEP months held) they joined the row listed a month or two and asked its ask, or above it.
     */
    static boolean[] freshLots(int months) {
        Game g = city("res5-freshlots-" + months);
        HomeMarket hm = HomeMarketCheck.marketOf(g);
        HousingInventory.Stock s = freehold(g);
        HousingInventory.Stock s2 = s == null ? null : HomeMarketCheck.pickClass(g, false, 20, s.key().recipe());
        if (s2 == null) return new boolean[3];
        Key key = s.key(), key2 = s2.key();
        BuildingsTemplate t2 = templateOf(g, key2);
        Household.HomeKey hk = new Household.HomeKey(key.recipe(), key.dwelling(), false);
        HomeMarketCheck.giveTitles(g, key, 6);
        g.getHouseholdBalance().captureOutboundHomes(hk, HomeMarketCheck.totalPosition(3, hm.quote(key), 0, 0, 0, 0, 0, 0), 1);
        hm.exit(g, t2, 1, HomeMarket.Intent.ORDINARY);
        for (int m = 0; m < months; m++) hm.month(g);
        HomeMarket.Snapshot snap = hm.snapshot();
        for (HomeMarket.ClassRow r : snap.classes) r.quote *= 1.2;
        hm.restore(snap);
        g.getHouseholdBalance().captureOutboundHomes(hk, HomeMarketCheck.totalPosition(3, hm.quote(key), 0, 0, 0, 0, 0, 0), 1);
        hm.exit(g, t2, 1, HomeMarket.Intent.ORDINARY);
        double leavers0 = cohortHomes(hm, HomeMarket.Kind.OUTBOUND, key);
        hm.intakeFlows(g, g.getHouseholdBalance());
        boolean came = cohortHomes(hm, HomeMarket.Kind.OUTBOUND, key) > leavers0 + 2.5;
        double freshC = Math.max(hm.tick(), hm.quote(key)), freshE = Math.max(hm.tick(), hm.quote(key2));
        boolean cohortLot = false, exitLot = false;
        StringBuilder lots = new StringBuilder();
        for (HomeMarket.Listing l : hm.list(new HomeMarket.MonthContext(g, hm.infos(g)))) {
            boolean leaver = l.key.equals(key) && l.kind == HomeMarket.Kind.OUTBOUND, exit = l.key.equals(key2) && l.exit != null;
            if (leaver || exit) lots.append(String.format(" %s %.4f", leaver ? "leavers" : "exit", l.price));
            cohortLot |= leaver && Math.abs(l.price - freshC) <= 1e-12 * freshC;
            exitLot |= exit && Math.abs(l.price - freshE) <= 1e-12 * freshE;
        }
        System.out.printf("   %d month(s) listed, then fresh homes at the quotes %.4f and %.4f; the lots:%s%n", months, freshC, freshE, lots);
        return new boolean[] {came, cohortLot, exitLot};
    }

    /**
     * A class quoted under the tick: an exit put up and a leaver's homes taken in by the month ask the tick, are marked down no further, and
     * close at it (REV-RES5 4: the intake took a positive quote as it stood, and a row under the tick was never marked, nor repaired).
     */
    static void subTick() {
        Game g = city("res5-subtick");
        HomeMarket hm = HomeMarketCheck.marketOf(g);
        HousingInventory.Stock s = freehold(g);
        if (s == null) { check("fixture: a freehold class", false); return; }
        Key key = s.key();
        double tick = hm.tick();
        HomeMarket.Snapshot snap = hm.snapshot();
        for (HomeMarket.ClassRow r : snap.classes) if (r.key().equals(key)) r.quote = .4 * tick;
        hm.restore(snap);
        check("fixture: the class is quoted under the tick (" + hm.quote(key) + ")", hm.quote(key) > 0 && hm.quote(key) < tick);
        hm.exit(g, templateOf(g, key), 1, HomeMarket.Intent.ORDINARY);
        HomeMarket.Exit e = exitOf(hm, key, HomeMarket.Intent.ORDINARY, 0);
        check("an exit put up there asks the tick, not the quote under it", e != null && e.ask == tick);
        HomeMarketCheck.giveTitles(g, key, 3);
        g.getHouseholdBalance().captureOutboundHomes(new Household.HomeKey(key.recipe(), key.dwelling(), false), HomeMarketCheck.totalPosition(3, 1, 0, 0, 0, 0, 0, 0), 1);
        double soldHomes0 = hm.closedHomes(2), soldValue0 = hm.closedValue(2);
        hm.month(g);
        HomeMarket.Cohort c = null;
        for (HomeMarket.Cohort x : hm.cohorts()) if (x.kind == HomeMarket.Kind.OUTBOUND && x.key().equals(key)) c = x;
        double soldHomes = hm.closedHomes(2) - soldHomes0, soldValue = hm.closedValue(2) - soldValue0;
        System.out.printf("   a leaver's homes taken in at the quote %.4f: %s; %.4f of them sold, for %.6f%n", .4 * tick,
                c == null ? "no row left" : "the row asks " + c.ask, soldHomes, soldValue);
        check("a leaver's homes taken in by the month ask the tick, and whatever of them sold, sold at it or above",
                (c != null || soldHomes > 0) && (c == null || c.ask >= tick) && (!(soldHomes > 0) || soldValue >= tick * soldHomes * (1 - 1e-12)));
        HomeMarket.Exit e1 = null;
        for (HomeMarket.Exit x : hm.exits()) if (x.key().equals(key)) e1 = x;
        check("...and the exit asks the tick still, a month listed", e1 != null && e1.ask == tick);
        // a household buys the exit's empty homes: the month's steps, the exit's listings alone on the market; at the tick the sale is
        // short of the debt the homes secured, so Real Estate funds the rest from spare cash (section 9)
        g.getEconomyManager().setSectorCash(g.getSectors().realEstate().key(), 1e10);
        HomeMarket.MonthContext m = new HomeMarket.MonthContext(g, hm.infos(g));
        List<HomeMarket.Listing> mine = new ArrayList<>();
        for (HomeMarket.Listing l : hm.list(m)) if (l.key.equals(key) && l.exit != null) mine.add(l);
        Household cell = HomeMarketCheck.workingCell(g, 0, 1000, 1e6);
        HomeMarketCheck.bankRoom(g, 1e6);
        double homes0 = hm.flow(HomeMarket.EXIT_HOMES_SOLD), value0 = hm.flow(HomeMarket.EXIT_VALUE_SOLD);
        double savings = 1.5 * leastDown(g, tick);                        // the least down payment and no more: an insured loan, in the room bankRoom gave
        hm.closeMonth(m, mine, hm.search(m, mine, List.of(HomeMarketCheck.lone(cell.key(), HomeMarketCheck.fixed(1e12, 1e12, 0, 0, savings), null, 1000))));
        double homes = hm.flow(HomeMarket.EXIT_HOMES_SOLD) - homes0, value = hm.flow(HomeMarket.EXIT_VALUE_SOLD) - value0;
        System.out.printf("   a household buys %.4f of the exit's homes for %.6f%n", homes, value);
        check("the exit's homes close at the tick, never under it", homes > 0 && value >= tick * homes * (1 - 1e-12));
    }
}
