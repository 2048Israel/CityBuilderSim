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
 * 13. rows meet where their asks agree, on the ask grid: months of exits never hold two rows of a class and intent at one ask, every ask
 *     is a grid point, a class and intent holds no more rows than the months it put homes up in nor than the grid's points from the tick
 *     to its dearest ask, every row reaching the tick is one row there, and a thousand times the homes make no more rows.
 * The stranger review's (REV-RES5, on 786f08f2c), each through the search or the month as a player's city reaches it:
 * 14. an exit's let homes of a class at several asks are several offers to its tenants: a fresh, dearer ask hides no older, cheaper one;
 * 15. what tenants ask of their exit homes and do not get when the homes run out is not the class's demand: its quote stays its twin's;
 * 16. a fresh inflow a month or two after a markdown lifts no continuing row's ask: fresh homes are a row and a lot of their own;
 * 17. a quote under the tick strikes no ask under it, and nothing closes under it.
 * Its delta look (on 1553f908f, where rows listed about as long met at the lower ask):
 * 18. no row's ask falls faster than its own schedule: homes taken in at a quote and a month later at 20% over it ask their own grid
 *     points less a step a month on, and homes entering beside an ancient row at the tick keep their own markdown, month after month.
 * Its second (on 80cfab01a, where a seller past twelve asks met its two nearest at the lower, again and again, and the reform keyed the
 * rows with that cap before it scaled the flows):
 * 19. each home's ask, put up beside a seller's rows month after month for ten years at a quote steady, rising, falling and wandering,
 *     stays under its own schedule by less than JOIN_STEPS + 1 markdowns (1 - .99^3 = 2.9701% at 1%) and never rises; at a steady quote a seller adds a row at most
 *     every JOIN_STEPS + 1 months, and never more rows than the grid's points;
 * 20. a redenomination with a thirteenth exit row put up since the month's keying changes no row: every ask, the tick and every flow
 *     scaled once, no markdown, and what the rows ask foots before and after.
 * The ALL dry run on d801fa34f (PriceLevelCheck's twins parted: the tick was today's cent in a city founded at 1900's prices):
 * 21. money is neutral to the grid: the same city founded in a JVM of its own at today's prices and at 25 times them, its homes put up
 *     month after month at a quote steady, rising, falling and wandering, strikes every ask on the same point of the grid, as many rows
 *     the same months listed, every ask and the tick its level times the founding's, within PriceLevelCheck's tolerances.
 * Its look at b7577c7bf (an old save's missing tick read as the founding's cent, whatever the city's money):
 * 22. a city reformed 1,000:1, saved, and the same save without its tick, as a save from before RES5 holds none, load to one tick, the
 *     founding's cent in the city's money, to the bit, and ask and close the next month the same.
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
        if (args.length > 0 && args[0].equals(LEVEL_CHILD)) {
            for (String r : levelRows()) System.out.println("ROW\t" + r);
            System.exit(0);
        }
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
        section("13. rows meet where their asks agree, on the ask grid: at one ask, at the tick, and never more rows for more homes");
        bounded();
        section("14. an exit's let homes at several asks are several offers to their tenants: a dearer ask hides no cheaper one");
        tenantBands();
        section("15. what tenants ask of their exit homes and do not get is not the class's demand: the quote stays its twin's");
        tenantsLeft();
        section("16. a fresh inflow a month or two after a markdown lifts no continuing row's ask");
        freshApart();
        section("17. a quote under the tick strikes no ask under it, and nothing closes under it");
        subTick();
        section("18. no row's ask falls faster than its own schedule: not beside a cheaper row, not beside one at the tick");
        ownSchedule();
        section(String.format("19. each home's ask against its own schedule, for years of homes put up beside a seller's rows: never over it, nor"
                + " JOIN_STEPS + 1 markdowns under (1 - %.2f^%d = %.4f%%)", 1 - HomeMarket.MARKDOWN, HomeMarket.JOIN_STEPS + 1,
                100 * (1 - Math.pow(1 - HomeMarket.MARKDOWN, HomeMarket.JOIN_STEPS + 1))));
        eachHome();
        joinedMonths();
        section("20. a currency reform changes no market: a thirteenth row put up since the month's keying, then a redenomination");
        reform();
        section("21. a city at another price level asks on the same points of the grid, every ask its level times its twin's");
        levels();
        section("22. a save from before RES5 of a reformed city loads the tick its money gives: the twin's that kept it, to the bit");
        oldReformed();
        section("23. a seller keeps at most SELLER_ROWS rows of a class: past them its row of the fewest homes meets the row asking nearest it,"
                + " at that ask, booked, every home, loan and cent kept (SSP1)");
        sellerBound();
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

    /** A class's exit row of an intent listed so many months (RES5: rows are keyed by their asks, and only rows at one ask are one). */
    static HomeMarket.Exit exitOf(HomeMarket hm, Key key, HomeMarket.Intent intent, int age) {
        for (HomeMarket.Exit e : hm.exits()) if (e.recipe == key.recipe() && e.dwelling.equals(key.dwelling()) && e.intent == intent && e.age == age) return e;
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
        check("fixture: the exit's row is struck at the class's quote (" + quote + ") read down to the ask grid", e0 != null && quote > 0 && Math.abs(e0.ask - hm.gridFloor(quote)) <= 1e-12 * quote
                && e0.ask <= quote && e0.ask > quote * (1 - HomeMarket.MARKDOWN));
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
        check("...one row still, its eight months listed counted", exitOf(hm, key, HomeMarket.Intent.ORDINARY, 8) != null && hm.exits().size() == 1);
        // the tick: an ask a cent above it falls to it and stays, the homes held
        setExitAsks(hm, hm.tick() * 1.005);
        hm.month(g);
        double atTick = hm.exits().get(0).ask;
        hm.month(g);
        HomeMarket.Exit last = hm.exits().get(0);
        check("an ask falls no lower than the tick, and stays there with its homes held (" + last.ask + ")",
                atTick == hm.tick() && last.ask == hm.tick() && last.homes == homes && HomeMarketCheck.invOf(g).owned(key, Owner.REAL_ESTATE) == owned0);
        check("...the tick is today's cent at the founding's level (ASK_TICK)", hm.tick() == HomeMarket.ASK_TICK);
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
        check("fixture: an estate's three homes taken in, asking the class's quote (" + quote + ") read down to the ask grid", c0 != null && Math.abs(c0.ask - hm.gridFloor(quote)) <= 1e-12 * quote);
        close("...what came in is its own flow: three homes at that ask", hm.flow(HomeMarket.COHORT_VALUE_IN), 3 * hm.gridFloor(quote), 1e-12);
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
        for (int month = 0; month < 3; month++) hm.month(g);
        HomeMarket.Exit old0 = exitOf(hm, key, HomeMarket.Intent.ORDINARY, 3);
        check("fixture: the first row has been listed three months, marked down from the ask it was struck at", old0 != null && old0.ask < struck);
        if (old0 == null) return;
        HomeMarket.Snapshot snap = hm.snapshot();
        for (HomeMarket.ClassRow r : snap.classes) r.quote *= 1.2;
        hm.restore(snap);
        double mean0 = hm.exitValue() / hm.exitHomes(), value0 = hm.exitValue();
        hm.month(g);
        double in = hm.exit(g, t, 1, HomeMarket.Intent.ORDINARY);
        double markdown = hm.flow(HomeMarket.MARKDOWN_EXITS), valueIn = hm.flow(HomeMarket.EXIT_VALUE_IN), sold = hm.flow(HomeMarket.EXIT_VALUE_SOLD);
        HomeMarket.Exit old1 = exitOf(hm, key, HomeMarket.Intent.ORDINARY, old0.age + 1), fresh = exitOf(hm, key, HomeMarket.Intent.ORDINARY, 0);
        double mean1 = hm.exitValue() / hm.exitHomes();
        System.out.printf("   the old row %,.4f -> %,.4f; the new homes ask %,.4f; the class's mean ask %,.4f -> %,.4f%n",
                old0.ask, old1 == null ? Double.NaN : old1.ask, fresh == null ? Double.NaN : fresh.ask, mean0, mean1);
        check("the new homes are a row of their own, at the quote read down to the ask grid", fresh != null && in > 0 && Math.abs(fresh.ask - hm.gridFloor(hm.quote(key))) <= 1e-12 * fresh.ask);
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
        HomeMarket.Exit e = exitOf(hm, key, HomeMarket.Intent.DISTRESSED, 2);                     // two months listed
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
        HomeMarket.Exit e = exitOf(hm, key, HomeMarket.Intent.ORDINARY, 1);                       // a month listed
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
        check("the loaded city holds the exits as saved: rows, asks and months", HomeMarketCheck.identical(hm.snapshot(), bm.snapshot())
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
        for (HomeMarket.Exit e : hm.exits()) out.add(e.recipe + "/" + e.dwelling + "/" + e.intent + "/" + e.age + "/" + Double.doubleToLongBits(e.ask));
        for (HomeMarket.Cohort c : hm.cohorts()) out.add(c.kind + "/" + c.cell + "/" + c.age + "/" + Double.doubleToLongBits(c.ask));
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
        int most = 0, months = 36;
        boolean apart = true;
        for (int month = 0; month < months; month++) {
            for (HousingForms.Form f : HousingForms.ALL) {
                BuildingsTemplate t = g.getBuildingManager().getTemplate(f.id());
                if (t != null && t.getHousingRecipe() != null) hm.exit(g, t, 1, month % 2 == 0 ? HomeMarket.Intent.ORDINARY : HomeMarket.Intent.DISTRESSED);
            }
            hm.month(g);
            most = Math.max(most, hm.exits().size());
            java.util.Set<String> asks = new java.util.HashSet<>();
            for (HomeMarket.Exit e : hm.exits()) apart &= asks.add(e.key() + "/" + e.intent + "/" + Double.doubleToLongBits(e.ask));
        }
        int fullest = 0, points = 0;
        boolean onGrid = true;
        Map<String, Integer> perSeller = new java.util.HashMap<>();
        for (HomeMarket.Exit e : hm.exits()) {
            fullest = Math.max(fullest, perSeller.merge(e.key() + "/" + e.intent, 1, Integer::sum));
            onGrid &= e.ask == hm.askAt(hm.stepOf(e.ask));
            points = Math.max(points, hm.stepOf(e.ask) + 1);
        }
        System.out.printf("   %d months of exits of every form, of both intents: at most %d rows (%d classes); a class and intent's most %d, in %d months"
                + " of putting homes up, of %d grid points from the tick to the dearest ask%n", months, most, classes, fullest, months / 2, points);
        check("no two rows of a class and intent ever ask the same: rows at one ask are one", apart);
        check("...every ask a point of the grid, and a class and intent no more rows than the months it put homes up in, nor than the grid's points"
                + " from the tick to its dearest ask (a quote falling faster than the markdown strikes each month's homes under every row before)",
                most > 0 && onGrid && fullest <= months / 2 && fullest <= points);
        // every row within a markdown of the tick, each at an ask of its own: a month on, a class and intent is one row there
        HomeMarket.Snapshot near = hm.snapshot();
        java.util.Set<String> pairs = new java.util.HashSet<>();
        for (int i = 0; i < near.exits.size(); i++) {
            HomeMarket.Exit e = near.exits.get(i);
            e.ask = hm.tick() * (1 + HomeMarket.MARKDOWN * (i + 1) / (near.exits.size() + 1));
            pairs.add(e.key() + "/" + e.intent);
        }
        hm.restore(near);
        int rows0 = hm.exits().size();
        hm.month(g);
        boolean atTick = true;
        for (HomeMarket.Exit e : hm.exits()) atTick &= e.ask == hm.tick();
        System.out.printf("   %d rows within a markdown of the tick, of %d classes and intents: a month on, %d rows%n", rows0, pairs.size(), hm.exits().size());
        check("fixture: more rows than classes and intents, each just above the tick", rows0 > pairs.size());
        check("...a month on, every row at the tick and a class and intent one row there: the rows meet where every unsold ask ends",
                atTick && hm.exits().size() == pairs.size());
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
     * A class's let homes put up at two asks, an older one marked down and a fresh one at the quote, are two offers to its tenants, its
     * tenants spread over them as the homes are: those who can pay only the older one's ask buy their homes in it (REV-RES5 1: the search
     * kept one tenants' offer a class, the last, and a fresh, dearer ask hid the cheaper one from every tenant). Through the search.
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
        for (int month = 0; month < 3; month++) hm.month(g);
        setExitAsk(hm, key, .6 * hm.quote(key));                          // the old row as fifty months unsold leave it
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
        check("fixture: the class's let homes for sale are two offers, an older row at .6 of the quote and a fresh one at it (" + offers + ")",
                offers == 2 && cheap >= 0 && dear >= 0 && ls.get(cheap).price < .7 * ls.get(dear).price);
        if (offers != 2) return;
        HomeMarket.Listing lc = ls.get(cheap), ld = ls.get(dear);
        double savings = Math.sqrt(leastDown(g, lc.price) * leastDown(g, ld.price)), seekers = 10 * (lc.left + ld.left);
        Household cell = HomeMarketCheck.workingCell(g, 0, seekers, savings);
        HomeMarketCheck.bankRoom(g, seekers * ld.price);
        List<HomeMarket.Purchase> ps = hm.search(g, ls, List.of(HomeMarketCheck.lone(cell.key(), HomeMarketCheck.fixed(1e12, 1e12, 0, 0, savings), key, seekers)));
        double ofCheap = 0, ofDear = 0;
        for (HomeMarket.Purchase p : ps) { if (p.listing() == cheap) ofCheap += p.quantity(); if (p.listing() == dear) ofDear += p.quantity(); }
        System.out.printf("   %,.0f tenants with %.4f each, enough down for %.4f and not %.4f: they buy %.4f of the older row's %.4f, %.4f of the fresh row's %.4f%n",
                seekers, savings, lc.price, ld.price, ofCheap, lc.left, ofDear, ld.left);
        check("tenants who can pay only the older row's ask buy their homes in it, all of them: it is an offer of theirs beside the fresh one",
                ofCheap > 0 && Math.abs(ofCheap - lc.left) <= 1e-9 * lc.left);
        check("...and ask nothing of the fresh row they cannot pay", ofDear == 0);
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

    static double soldHomes(HomeMarket hm) { return hm.closedHomes(1) + hm.closedHomes(2) + hm.closedHomes(3) + hm.closedHomes(4); }
    static double soldValue(HomeMarket hm) { return hm.closedValue(1) + hm.closedValue(2) + hm.closedValue(3) + hm.closedValue(4); }

    /**
     * Fresh homes one month and two after the first were marked down, at a quote 20% up each time: a leaver's through the month's intake,
     * and an exit's; the row that has stood longest asks its own ask less the markdown, exactly, and what the asks hold is what they held,
     * plus what came in, less sales and markdown (REV-RES5 3: band 0 held rows a month or two marked down, and fresh homes at a dearer
     * quote averaged their ask up; its delta look: rows that met at the lower ask cut it, which section 18 proves of the younger row).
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
            double leavers0 = cohortHomes(hm, HomeMarket.Kind.OUTBOUND, key), exits0 = hm.exitHomes(key2);
            g.getHouseholdBalance().captureOutboundHomes(hk, HomeMarketCheck.totalPosition(3, hm.quote(key), 0, 0, 0, 0, 0, 0), 1);
            hm.exit(g, t2, 1, HomeMarket.Intent.ORDINARY);
            double cohortsBefore = hm.cohortValue(), exitsBefore = hm.exitValue(), sold0 = soldValue(hm);
            hm.month(g);
            double[] c1 = oldest(hm, key, HomeMarket.Kind.OUTBOUND), e1 = oldest(hm, key2, null);
            fixture &= c1 != null && e1 != null && (month == 0 || (c0 != null && e0 != null))     // RES5: the fresh homes a row of their own
                    && cohortHomes(hm, HomeMarket.Kind.OUTBOUND, key) > leavers0 + 2.5 && hm.exitHomes(key2) > exits0;
            if (month > 0 && c0 != null && c1 != null) cohortsKept &= Math.abs(c1[1] - c0[1] * (1 - HomeMarket.MARKDOWN)) <= 1e-12 * c0[1];
            if (month > 0 && e0 != null && e1 != null) exitsKept &= Math.abs(e1[1] - e0[1] * (1 - HomeMarket.MARKDOWN)) <= 1e-12 * e0[1];
            double scale = Math.max(1, cohortsBefore + exitsBefore);
            cohortsIdentity &= Math.abs(hm.cohortValue() - (cohortsBefore + hm.flow(HomeMarket.COHORT_VALUE_IN) - (soldValue(hm) - sold0) - hm.flow(HomeMarket.MARKDOWN_COHORTS))) <= 1e-9 * scale;
            exitsIdentity &= Math.abs(hm.exitValue() - (exitsBefore - hm.flow(HomeMarket.EXIT_VALUE_SOLD) - hm.flow(HomeMarket.MARKDOWN_EXITS))) <= 1e-9 * scale;
            if (c1 != null && e1 != null)
                story.append(String.format("%n   month %d: the leavers' oldest row %.4f (%.0f homes), the exit's %.4f (%.0f homes), the quotes %.4f and %.4f",
                        month + 1, c1[1], c1[2], e1[1], e1[2], hm.quote(key), hm.quote(key2)));
        }
        System.out.println(story.toString().substring(1));
        check("fixture: three months of fresh homes, a leaver's through the month's intake and an exit's, each month at a quote 20% up", fixture);
        check("a leaver's row asks its own ask less the markdown, exactly, when fresh, dearer homes come in a month and two after its first cut", cohortsKept);
        check("...and an exit's row the same", exitsKept);
        check("...what the rows ask is what they asked, plus what came in, less sales and markdown", cohortsIdentity && exitsIdentity);
        boolean came = true, own = true;
        for (int months = 1; months <= 2; months++) {
            boolean[] f = freshLots(months);
            came &= f[0]; own &= f[1] && f[2];
        }
        check("fixture: a month and two months after the first homes were listed and marked down, fresh ones taken in by the month's intake", came);
        check("...are listed as a lot of their own at the quote they came in at (read down to the ask grid), never a marked-down row's ask, a leaver's and an exit's alike", own);
    }

    /**
     * A leaver's homes and an exit listed and marked down for so many months, then fresh ones of each at a quote 20% up, taken in as the month
     * takes them in and listed as it lists them: {the leaver's fresh homes came in, they are a lot at their own quote, the exit's are}. Under
     * the first law (band 0 = up to three months held) they joined the row listed a month or two and asked its ask, or above it.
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
        double freshC = hm.gridFloor(hm.quote(key)), freshE = hm.gridFloor(hm.quote(key2));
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

    /* ================ 18: its delta look's (REV-RES5 on 1553f908f) ================ */

    /** A class's quote set, as a save would hold it, then a leaver's three homes (the month's intake takes them in) and an exit's, put up. */
    static void putUp(Game g, HomeMarket hm, BuildingsTemplate t, Household.HomeKey hk, Key key, double quote) { putUp(g, hm, t, hk, key, quote, 3); }

    /** ...the leaver's homes so many. */
    static void putUp(Game g, HomeMarket hm, BuildingsTemplate t, Household.HomeKey hk, Key key, double quote, double homes) {
        HomeMarket.Snapshot s = hm.snapshot();
        for (HomeMarket.ClassRow r : s.classes) if (r.key().equals(key)) r.quote = quote;
        hm.restore(s);
        g.getHouseholdBalance().captureOutboundHomes(hk, HomeMarketCheck.totalPosition(homes, quote, 0, 0, 0, 0, 0, 0), 1);
        hm.exit(g, t, 1, HomeMarket.Intent.ORDINARY);
    }

    /** {a class's leavers' row listed so many months asks this, its exit row the same}. */
    static boolean[] onSchedule(HomeMarket hm, Key key, int age, double ask) {
        boolean c = false, e = false;
        for (HomeMarket.Cohort r : hm.cohorts())
            c |= r.kind == HomeMarket.Kind.OUTBOUND && r.key().equals(key) && r.age == age && Math.abs(r.ask - ask) <= 1e-12 * ask;
        for (HomeMarket.Exit r : hm.exits())
            e |= r.key().equals(key) && r.intent == HomeMarket.Intent.ORDINARY && r.age == age && Math.abs(r.ask - ask) <= 1e-12 * ask;
        return new boolean[] {c, e};
    }

    /** A class's leavers' and exit rows, each "kind ask (months listed)", the asks per hundred of a quote. */
    static String asksOf(HomeMarket hm, Key key, double per) {
        StringBuilder out = new StringBuilder();
        for (HomeMarket.Cohort r : hm.cohorts())
            if (r.kind == HomeMarket.Kind.OUTBOUND && r.key().equals(key)) out.append(String.format(" leavers %.2f (%d)", 100 * r.ask / per, r.age));
        for (HomeMarket.Exit r : hm.exits()) if (r.key().equals(key)) out.append(String.format(" exit %.2f (%d)", 100 * r.ask / per, r.age));
        return out.toString();
    }

    /**
     * No row's ask falls faster than its own schedule, the quote it came in at less MARKDOWN for each month listed (REV-RES5's delta look on
     * 1553f908f: rows listed about as long met at the lower ask, so homes taken in at 100 and a month later at 120 both asked 98.01 a month on,
     * the younger cut after one month listed; and past the cap every entering row met an ancient one at the tick and asked the tick). Asks
     * are points of the grid (HomeMarket.askAt()), so a fresh ask is the quote's point, under it by less than a step, and a month's markdown
     * is a step. Through the month: a leaver's homes, taken in by the month's intake, and an exit's, in one class (Real Estate bids for no
     * leaver's homes in a class it is selling out of), nobody buying.
     */
    static void ownSchedule() {
        double cut = 1 - HomeMarket.MARKDOWN;
        Game g = city("res5-schedule");
        HomeMarket hm = HomeMarketCheck.marketOf(g);
        HousingInventory.Stock s = freehold(g);
        if (s == null) { check("fixture: a freehold class", false); return; }
        Key key = s.key();
        BuildingsTemplate t = templateOf(g, key);
        Household.HomeKey hk = new Household.HomeKey(key.recipe(), key.dwelling(), false);
        HomeMarketCheck.giveTitles(g, key, 6);
        double q = hm.quote(key);
        putUp(g, hm, t, hk, key, q);                                      // 100
        hm.month(g);
        putUp(g, hm, t, hk, key, 1.2 * q);                                // ...a month later, 120
        hm.month(g);
        double older = hm.askAt(hm.stepOf(hm.gridFloor(q)) - 2), younger = hm.askAt(hm.stepOf(hm.gridFloor(1.2 * q)) - 1);
        boolean[] o = onSchedule(hm, key, 2, older), y = onSchedule(hm, key, 1, younger);
        System.out.printf("   homes taken in at 100, then 120 a month later; a month on, as many months listed:%s%n", asksOf(hm, key, q));
        check("fixture: the homes taken in at 100 ask their point two steps down, a leaver's and an exit's (98.01 less under a step)", o[0] && o[1]
                && older <= q * cut * cut * (1 + 1e-12) && older > q * cut * cut * cut);
        check("homes taken in at 120 ask their own point a step down after their first month listed (118.80 less under a step): a leaver's",
                y[0] && younger <= 1.2 * q * cut * (1 + 1e-12) && younger > 1.2 * q * cut * cut);
        check("...and an exit's", y[1]);

        // ---- an ancient row at the tick, and homes entering beside it
        Game g2 = city("res5-ancient");
        HomeMarket hm2 = HomeMarketCheck.marketOf(g2);
        HousingInventory.Stock s2 = freehold(g2);
        if (s2 == null) { check("fixture: a freehold class", false); return; }
        Key key2 = s2.key();
        BuildingsTemplate t2 = templateOf(g2, key2);
        Household.HomeKey hk2 = new Household.HomeKey(key2.recipe(), key2.dwelling(), false);
        HomeMarketCheck.giveTitles(g2, key2, 6);
        putUp(g2, hm2, t2, hk2, key2, hm2.quote(key2));
        hm2.month(g2);
        HomeMarket.Snapshot snap = hm2.snapshot();                        // ...as a hundred months unsold leave them: at the tick
        for (HomeMarket.Exit e : snap.exits) if (e.key().equals(key2)) { e.ask = hm2.tick(); e.age = 100; }
        for (HomeMarket.Cohort c : snap.cohorts) if (c.kind == HomeMarket.Kind.OUTBOUND && c.key().equals(key2)) { c.ask = hm2.tick(); c.age = 100; }
        hm2.restore(snap);
        double fresh = hm2.gridFloor(hm2.quote(key2));
        int step = hm2.stepOf(fresh);
        putUp(g2, hm2, t2, hk2, key2, hm2.quote(key2));
        int months = 30, keptC = 0, keptE = 0;
        boolean ancient = true;
        for (int n = 1; n <= months; n++) {
            hm2.month(g2);
            double want = hm2.askAt(step - n);
            boolean[] a = onSchedule(hm2, key2, 100 + n, hm2.tick()), f = onSchedule(hm2, key2, n, want);
            ancient &= a[0] && a[1];
            if (f[0] && keptC == n - 1) keptC = n;
            if (f[1] && keptE == n - 1) keptE = n;
        }
        System.out.printf("   an ancient row at the tick; homes entering beside it at %.4f keep their own schedule %d months (a leaver's), %d (an exit's) of %d:%s%n",
                fresh, keptC, keptE, months, asksOf(hm2, key2, fresh));
        check("fixture: the ancient rows ask the tick still, a leaver's and an exit's, listed " + (100 + months) + " months", ancient);
        check("homes entering beside an ancient row at the tick ask their own point less a step a month, every month of " + months
                + " (past the old cap's 21): a leaver's", keptC == months);
        check("...and an exit's", keptE == months);
    }

    /* ================ 19 and 20: its delta look's (REV-RES5 on 80cfab01a) ================ */

    /** A seller's rows of a class, the leavers' (uninsured) or the exit's (ordinary), as their points of the grid and the homes at each; null if a row asks off the grid. */
    static Map<Integer, Double> points(HomeMarket hm, Key key, boolean leavers) {
        Map<Integer, Double> out = new java.util.TreeMap<>();
        if (leavers) {
            for (HomeMarket.Cohort r : hm.cohorts()) if (r.kind == HomeMarket.Kind.OUTBOUND && r.key().equals(key) && !r.insured) {
                int p = hm.stepOf(r.ask);
                if (r.ask != hm.askAt(p) || out.containsKey(p)) return null;
                out.put(p, r.homes);
            }
        } else {
            for (HomeMarket.Exit r : hm.exits()) if (r.key().equals(key) && r.intent == HomeMarket.Intent.ORDINARY) {
                int p = hm.stepOf(r.ask);
                if (r.ask != hm.askAt(p) || out.containsKey(p)) return null;
                out.put(p, r.homes);
            }
        }
        return out;
    }

    /** What a seller's homes put up so far ask after month `now`, by the model: each intake {month, quote, entry point, homes} its entry less a point a month listed. */
    static Map<Integer, Double> model(List<double[]> intakes, int now) {
        Map<Integer, Double> out = new java.util.TreeMap<>();
        for (double[] in : intakes) out.merge(Math.max(0, (int) in[2] - (now - (int) in[0] + 1)), in[3], Double::sum);
        return out;
    }

    /** The one point at which `after` holds `homes` more than `before`, the rest the same; -1 if not so. */
    static int added(Map<Integer, Double> before, Map<Integer, Double> after, double homes) {
        if (after == null) return -1;
        int at = -1;
        java.util.Set<Integer> all = new java.util.TreeSet<>(after.keySet());
        all.addAll(before.keySet());
        for (int p : all) {
            double d = after.getOrDefault(p, 0.0) - before.getOrDefault(p, 0.0);
            if (Math.abs(d - homes) <= 1e-9) { if (at >= 0) return -1; at = p; }
            else if (Math.abs(d) > 1e-9) return -1;
        }
        return at;
    }

    /**
     * Each home's ask against its own schedule, for years: a seller's homes of a class put up every month, a leaver's (the month's intake) and
     * an exit's while Real Estate has titles to put up, at a quote held two years, then rising 5% a month for one, falling 4% a month for one,
     * then a walk of steps up to 6% either way, the asks far over what anyone can pay, nobody buying. Each month every intake's homes are
     * found where the rule puts them (the point it entered at, joining a row of the seller's at most JOIN_STEPS under its own, less a point a
     * month listed), the seller's rows are those points and no others, and each intake's ask is its own schedule, the quote it came in at less
     * MARKDOWN a month listed, less under JOIN_STEPS + 1 steps and never over it, every month. Past SELLER_ROWS rows (SSP1) a leaver's row of
     * its own meets as the bound says (HomeMarket.boundRows(), section 23): the intakes in the met row are followed at their meeting's ask
     * from then, and every intake never met keeps its schedule. WHY (REV-RES5's delta look on 80cfab01a): the
     * cap that met a seller's two nearest asks at the lower bounded its rows but not a home's cut: a met row could be the dearer again, and
     * thirteen asks far apart cut far more than 1%; section 19's old check stopped at the first meeting.
     */
    static void eachHome() {
        double cut = 1 - HomeMarket.MARKDOWN;
        int join = HomeMarket.JOIN_STEPS, months = 120, steady = 24;
        Game g = city("res5-each-home");
        HomeMarket hm = HomeMarketCheck.marketOf(g);
        HousingInventory.Stock s = freehold(g);
        if (s == null) { check("fixture: a freehold class", false); return; }
        Key key = s.key();
        BuildingsTemplate t = templateOf(g, key);
        Household.HomeKey hk = new Household.HomeKey(key.recipe(), key.dwelling(), false);
        double each = .1;
        HomeMarketCheck.giveTitles(g, key, each * months + 1);
        double q = 50 * hm.quote(key);
        java.util.Random walk = new java.util.Random(19);
        List<double[]> leavers = new ArrayList<>(), exits = new ArrayList<>();
        boolean found = true, onlyThese = true, within = true, never = true, nobody = true;
        double worst = 1, best = 0;
        int mostL = 0, mostE = 0, steadyL = 0, steadyE = 0, exitMonths = 0;
        int meetings = 0, dearestL = 0;                      // SSP1: the bound's meetings of the leaver's rows (HomeMarket.boundRows(), section 23)
        boolean bounded = true;
        Map<Integer, Double> lastL = new java.util.TreeMap<>(), lastE = new java.util.TreeMap<>();
        for (int month = 1; month <= months; month++) {
            if (month > steady && month <= steady + 12) q *= 1.05;
            else if (month > steady + 12 && month <= steady + 24) q *= .96;
            else if (month > steady + 24) q *= 1 + .06 * (2 * walk.nextDouble() - 1);
            HomeMarket.Snapshot sn = hm.snapshot();
            for (HomeMarket.ClassRow r : sn.classes) if (r.key().equals(key)) r.quote = q;
            hm.restore(sn);
            g.getHouseholdBalance().captureOutboundHomes(hk, HomeMarketCheck.totalPosition(each, q, 0, 0, 0, 0, 0, 0), 1);
            Map<Integer, Double> e0 = points(hm, key, false);
            double put = hm.exit(g, t, 1, HomeMarket.Intent.ORDINARY);
            if (put > 0) {
                int at = e0 == null ? -1 : added(e0, points(hm, key, false), put);
                found &= at >= 0;
                exits.add(new double[] {month, q, at, put});
                exitMonths++;
            }
            hm.month(g);
            nobody &= !(hm.flow(HomeMarket.EXIT_HOMES_SOLD) > 0) && !(soldHomes(hm) > 0);
            Map<Integer, Double> pl = points(hm, key, true), pe = points(hm, key, false);
            // the leaver's month: its homes at one point of their own schedule, joining a row or a row of their own; or (SSP1) a row of their
            // own past SELLER_ROWS, and the bound met the seller's row of the fewest homes with the row asking nearest it, the intakes in it
            // moved there and followed from then as met (their asks the meeting's, booked; section 23)
            int freshAt = hm.stepOf(hm.gridFloor(q));
            Map<Integer, Double> was = model(leavers, month);
            int at = pl != null ? added(was, pl, each) : -1;
            double entered = at < 0 ? 0 : hm.askAt(at);
            if (at == 0 || at > 0 && entered <= q * cut * (1 + 1e-12) && entered > q * cut * Math.pow(cut, join + 1) * (1 - 1e-12)) {
                leavers.add(new double[] {month, q, at + 1, each, 0});
                dearestL = Math.max(dearestL, at + 1);
            } else {
                int[] met = boundMet(hm, was, pl, each, Math.max(0, freshAt - 1));
                found &= met != null;
                if (met != null) {
                    leavers.add(new double[] {month, q, freshAt, each, 0});
                    dearestL = Math.max(dearestL, freshAt);
                    for (double[] in : leavers) if (Math.max(0, (int) in[2] - (month - (int) in[0] + 1)) == met[0]) { in[2] = met[1] + (month - (int) in[0] + 1); in[4] = 1; }
                    meetings++;
                }
            }
            bounded &= pl != null && pl.size() <= HomeMarket.SELLER_ROWS;
            onlyThese &= pe != null && close(model(exits, month), pe) && pl != null && close(model(leavers, month), pl);
            // no row's ask rose: every point the seller holds a month on is at most its dearest a month before, less a point
            never &= noRise(lastL, pl, freshAt) && noRise(lastE, pe, freshAt);
            if (pl != null) lastL = pl;
            if (pe != null) lastE = pe;
            for (List<double[]> side : List.of(leavers, exits)) for (double[] in : side) {
                if (in.length > 4 && in[4] == 1) continue;                // met by the bound: its ask the meeting's (section 23)
                int p = Math.max(0, (int) in[2] - (month - (int) in[0] + 1));
                double ask = hm.askAt(p), own = in[1] * Math.pow(cut, month - in[0] + 1);
                if (p == 0) continue;                                     // held at the tick: above its schedule, never under
                within &= ask <= own * (1 + 1e-12) && ask > own * Math.pow(cut, join + 1) * (1 - 1e-12);
                worst = Math.min(worst, ask / own);
                best = Math.max(best, ask / own);
            }
            mostL = Math.max(mostL, pl == null ? 0 : pl.size());
            mostE = Math.max(mostE, pe == null ? 0 : pe.size());
            if (month == steady) { steadyL = pl == null ? -1 : pl.size(); steadyE = pe == null ? -1 : pe.size(); }
        }
        int dearest = dearestL, unmet = 0;
        for (double[] in : exits) dearest = Math.max(dearest, (int) in[2]);
        for (double[] in : leavers) if (in[4] == 0) unmet++;
        System.out.printf("   %d months of a leaver's homes and %d of an exit's at a quote that held %d months, rose, fell and walked; each intake's ask over its own schedule %.6f to %.6f (the bound %.6f, exclusive); a seller's rows at most %d (leavers), %d (exits), %d and %d after the steady %d months; the dearest entry point %d%n",
                months, exitMonths, steady, worst, best, Math.pow(cut, join + 1), mostL, mostE, steadyL, steadyE, steady, dearest);
        check("fixture: nobody bought, and the exit put homes up " + exitMonths + " months", nobody && exitMonths >= steady);
        check("fixture: the leaver's rows outgrew SELLER_ROWS (" + HomeMarket.SELLER_ROWS + ") and the bound met them " + meetings + " times in " + months
                + " months, " + unmet + " of its intakes never met", meetings > 0 && unmet >= steady);
        check("each month's homes entered at one point of the grid, joining a row or a row of their own; a leaver's past SELLER_ROWS a row of their"
                + " own at their fresh ask, then the bound met its row of the fewest homes with the row asking nearest it, and no other", found);
        check("...and every month the seller's rows are where the rule and the bound put its homes, each intake its entry less a point a month listed,"
                + " a met one its meeting's, and no other", onlyThese);
        check(String.format("...no ask ever over its own schedule, nor JOIN_STEPS + 1 markdowns under it, a cut of %.4f%% (%d months of an exit's homes, %d"
                + " intakes of a leaver's never met, every month)", 100 * (1 - Math.pow(cut, join + 1)), exitMonths, unmet), within);
        check("...the leaver's rows SELLER_ROWS at most every month (SSP1, section 23)", bounded);
        check("...no row's ask rose: the seller's dearest point a month on is under its dearest before, or the month's fresh ask", never);
        int bound = (steady + join) / (join + 1);
        check("at a steady quote a seller adds a row at most every JOIN_STEPS + 1 months: at most " + bound + " in " + steady
                + " (" + steadyL + " a leaver's, " + steadyE + " an exit's)", steadyL > 0 && steadyL <= bound && steadyE > 0 && steadyE <= bound);
        check("...and never more rows than points of the grid from the tick to its dearest entry (" + mostL + ", " + mostE + ", the grid " + (dearest + 1) + ")",
                mostL <= dearest + 1 && mostE <= dearest + 1);
    }

    /**
     * Homes joining a row bring their months in: a leaver's tenth of a home listed a month, then three tenths more at the same quote, which
     * join its row a step under their own point, are one row whose months listed are its homes' mean (a month and a quarter a month on, one
     * as the month counts them), not the older homes' (two). WHY (the delta look on 80cfab01a): rows met only at one ask before; a join
     * meets fresh homes with a row listed a month or two, and the months a sale reports (COHORT_MONTHS_SOLD) are its homes', not its oldest's.
     */
    static void joinedMonths() {
        Game g = city("res5-joined-months");
        HomeMarket hm = HomeMarketCheck.marketOf(g);
        HousingInventory.Stock s = freehold(g);
        if (s == null) { check("fixture: a freehold class", false); return; }
        Key key = s.key();
        Household.HomeKey hk = new Household.HomeKey(key.recipe(), key.dwelling(), false);
        HomeMarketCheck.giveTitles(g, key, 2);
        double q = 50 * hm.quote(key);
        int[] ages = new int[2];
        double[] homes = new double[2];
        for (int month = 0; month < 2; month++) {
            HomeMarket.Snapshot sn = hm.snapshot();
            for (HomeMarket.ClassRow r : sn.classes) if (r.key().equals(key)) r.quote = q;
            hm.restore(sn);
            g.getHouseholdBalance().captureOutboundHomes(hk, HomeMarketCheck.totalPosition(month == 0 ? .1 : .3, q, 0, 0, 0, 0, 0, 0), 1);
            hm.month(g);
        }
        int rows = 0;
        for (HomeMarket.Cohort c : hm.cohorts())
            if (c.kind == HomeMarket.Kind.OUTBOUND && c.key().equals(key)) { rows++; ages[0] = c.age; homes[0] = c.homes; }
        System.out.printf("   a tenth of a home listed a month, then three tenths: %d row(s), %.2f homes, %d months listed%n", rows, homes[0], ages[0]);
        check("homes joining a row bring their months in: one row of four tenths, listed its homes' mean months (1.25, counted 1), not its oldest's (2)",
                rows == 1 && Math.abs(homes[0] - .4) <= 1e-9 && ages[0] == 1);
    }

    /** A seller's dearest point a month on is under its dearest before, or at most the month's fresh ask's point: no row's ask rose. */
    /**
     * Section 23 (SSP1). An estate's homes of one cell and class taken in SELLER_ROWS + 1 times, at a quote 5% dearer each time (five points of
     * the grid: each its own row), the first the fewest, with a mortgage behind them; a second cell's estate in three rows beside. The market's
     * markdown run alone then marks nothing down (no row was offered) and only the bound moves a row: the cheapest meets the one over it, a
     * value put up. Then a tenth intake, dearest and fewest, meets the one under it: a value cut.
     */
    static void sellerBound() {
        Game g = city("res5-seller-bound");
        HomeMarket hm = HomeMarketCheck.marketOf(g);
        HousingInventory.Stock s = freehold(g);
        if (s == null) { check("fixture: a freehold class", false); return; }
        Key key = s.key();
        Household a = HomeMarketCheck.workingCell(g, 0, 1000, 0), b = HomeMarketCheck.workingCell(g, 1, 1000, 0);
        if (a == null || b == null || a.key().equals(b.key())) { check("fixture: two working cells", false); return; }
        int n = HomeMarket.SELLER_ROWS + 1;
        HomeMarketCheck.giveTitles(g, key, 40);
        double q0 = hm.quote(key);
        for (int k = 0; k < n; k++) estateIn(g, hm, key, a, q0 * Math.pow(1.05, k), k == 0 ? .01 : .1 * (k + 1));
        for (int k = 0; k < 3; k++) estateIn(g, hm, key, b, q0 * Math.pow(1.05, 2 * k), .2);
        List<HomeMarket.Cohort> rowsA = rowsOf(hm, key, a), rowsB = rowsOf(hm, key, b);
        check("fixture: " + n + " rows of the first cell's estate, one an intake, each at its own point of the grid, and 3 of the second's",
                rowsA.size() == n && rowsB.size() == 3 && onGrid(hm));
        if (rowsA.size() != n) return;
        HomeMarket.Cohort least = rowsA.get(0), over = rowsA.get(1);
        double[] t0 = totals(hm);
        double value0 = hm.cohortValue(), in0 = hm.flow(HomeMarket.COHORT_VALUE_IN), cut0 = hm.flow(HomeMarket.MARKDOWN_COHORTS);
        hm.markAsksDown();
        List<HomeMarket.Cohort> afterA = rowsOf(hm, key, a);
        HomeMarket.Cohort met = rowAt(afterA, over.ask);
        double gain = hm.flow(HomeMarket.COHORT_VALUE_IN) - in0, lost = hm.flow(HomeMarket.MARKDOWN_COHORTS) - cut0;
        check("past SELLER_ROWS (" + HomeMarket.SELLER_ROWS + ") the seller holds SELLER_ROWS rows: its cheapest, the fewest homes, is gone (" + afterA.size() + ")",
                afterA.size() == HomeMarket.SELLER_ROWS && rowAt(afterA, least.ask) == null);
        check("...its homes and every total of them in the row asking nearest it, the one over it, at that row's ask to the bit",
                met != null && met.ask == over.ask && Math.abs(met.homes - (over.homes + least.homes)) <= 1e-12 * met.homes
                        && Math.abs(met.balance - (over.balance + least.balance)) <= 1e-12 * met.balance
                        && Math.abs(met.basis - (over.basis + least.basis)) <= 1e-12 * met.basis);
        close("...the value its homes gained at that ask is booked as value put up, and nothing as a markdown", gain, least.homes * (over.ask - least.ask), 1e-12);
        check("......no markdown booked", lost == 0);
        check("the market's homes, loans and their totals are what they were (" + t0[0] + " homes)", sameTotals(t0, totals(hm)));
        check("its value is what it was and what the meeting booked: before + put up - marked down", Math.abs(hm.cohortValue() - (value0 + gain - lost)) <= 1e-9 * value0);
        check("every ask a point of the grid", onGrid(hm));
        List<HomeMarket.Cohort> afterB = rowsOf(hm, key, b);
        boolean same = afterB.size() == 3;
        for (int k = 0; same && k < 3; k++) same = afterB.get(k).ask == rowsB.get(k).ask && afterB.get(k).homes == rowsB.get(k).homes;
        check("another seller of the class under the bound, its 3 rows, is untouched", same);
        // the tenth: dearest and fewest, so it meets the row under it
        estateIn(g, hm, key, a, q0 * Math.pow(1.05, n), .005);
        List<HomeMarket.Cohort> tenA = rowsOf(hm, key, a);
        HomeMarket.Cohort top = tenA.get(tenA.size() - 1), under = tenA.get(tenA.size() - 2);
        check("fixture: one more intake, the dearest and the fewest homes, its own row: " + tenA.size(), tenA.size() == n && top.homes == .005);
        t0 = totals(hm);
        value0 = hm.cohortValue();
        in0 = hm.flow(HomeMarket.COHORT_VALUE_IN);
        cut0 = hm.flow(HomeMarket.MARKDOWN_COHORTS);
        hm.markAsksDown();
        List<HomeMarket.Cohort> afterTen = rowsOf(hm, key, a);
        HomeMarket.Cohort down = rowAt(afterTen, under.ask);
        gain = hm.flow(HomeMarket.COHORT_VALUE_IN) - in0;
        lost = hm.flow(HomeMarket.MARKDOWN_COHORTS) - cut0;
        check("...it meets the row under it, at its ask: SELLER_ROWS rows again", afterTen.size() == HomeMarket.SELLER_ROWS && rowAt(afterTen, top.ask) == null
                && down != null && Math.abs(down.homes - (under.homes + top.homes)) <= 1e-12 * down.homes);
        close("...the value its homes lost is booked as the month's markdown", lost, top.homes * (top.ask - under.ask), 1e-12);
        check("......nothing as value put up", gain == 0);
        check("...homes, loans and value kept as before", sameTotals(t0, totals(hm)) && Math.abs(hm.cohortValue() - (value0 + gain - lost)) <= 1e-9 * value0 && onGrid(hm));
    }

    /** An estate's homes of a cell and class taken in at quote q (the class's quote set to it first), with a mortgage of .6 q a home at 5%. */
    static void estateIn(Game g, HomeMarket hm, Key key, Household cell, double q, double homes) {
        HomeMarket.Snapshot sn = hm.snapshot();
        for (HomeMarket.ClassRow r : sn.classes) if (r.key().equals(key)) r.quote = q;
        hm.restore(sn);
        hm.takeIn(g, List.of(new HouseholdBalance.HomeFlow(cell.key(), new Household.HomeKey(key.recipe(), key.dwelling(), false),
                HomeMarketCheck.totalPosition(homes, q, .6 * q, .05, 0, 0, 0, 0))), HomeMarket.Kind.ESTATE);
    }

    /** A cell's estate rows of a class, cheapest first. */
    static List<HomeMarket.Cohort> rowsOf(HomeMarket hm, Key key, Household cell) {
        List<HomeMarket.Cohort> out = new ArrayList<>();
        for (HomeMarket.Cohort c : hm.cohorts()) if (c.kind == HomeMarket.Kind.ESTATE && c.key().equals(key) && cell.key().equals(c.cell)) out.add(c);
        out.sort(java.util.Comparator.comparingDouble(c -> c.ask));
        return out;
    }

    static HomeMarket.Cohort rowAt(List<HomeMarket.Cohort> rows, double ask) {
        for (HomeMarket.Cohort c : rows) if (c.ask == ask) return c;
        return null;
    }

    /** Every row's ask a point of the grid (or not struck). */
    static boolean onGrid(HomeMarket hm) {
        for (HomeMarket.Cohort c : hm.cohorts()) if (c.ask > 0 && c.ask != hm.askAt(hm.stepOf(c.ask))) return false;
        return true;
    }

    /** The market's rows summed: homes, basis, balance, rate weight, owed loan, fee, tax, cost, late loan, late rate, late interest. */
    static double[] totals(HomeMarket hm) {
        double[] t = new double[11];
        for (HomeMarket.Cohort c : hm.cohorts()) {
            double[] v = {c.homes, c.basis, c.balance, c.rateWeight, c.owedLoan, c.owedFee, c.owedTax, c.owedCost, c.lateLoan, c.lateRate, c.lateInterest};
            for (int i = 0; i < t.length; i++) t[i] += v[i];
        }
        return t;
    }

    static boolean sameTotals(double[] a, double[] b) {
        for (int i = 0; i < a.length; i++) if (Math.abs(a[i] - b[i]) > 1e-12 * Math.max(1, Math.abs(a[i]))) return false;
        return true;
    }

    /**
     * SSP1: the month's intake of `homes` made a row of its own at point `fresh`, one past SELLER_ROWS, and the bound met the row of the fewest
     * homes (any of equal homes) with the row asking nearest it (any as near): the points {met, to} whose meeting makes `after` from `before`
     * and the intake, or null if none does.
     */
    static int[] boundMet(HomeMarket hm, Map<Integer, Double> before, Map<Integer, Double> after, double homes, int fresh) {
        if (after == null || before.size() != HomeMarket.SELLER_ROWS || before.containsKey(fresh)) return null;
        Map<Integer, Double> rows = new java.util.TreeMap<>(before);
        rows.put(fresh, homes);
        double fewest = Double.MAX_VALUE;
        for (double h : rows.values()) fewest = Math.min(fewest, h);
        for (int l : rows.keySet()) {
            if (rows.get(l) > fewest * (1 + 1e-12)) continue;
            double near = Double.MAX_VALUE;
            for (int n : rows.keySet()) if (n != l) near = Math.min(near, Math.abs(hm.askAt(n) - hm.askAt(l)));
            for (int n : rows.keySet()) {
                if (n == l || Math.abs(hm.askAt(n) - hm.askAt(l)) > near * (1 + 1e-12)) continue;
                Map<Integer, Double> met = new java.util.TreeMap<>(rows);
                met.merge(n, met.remove(l), Double::sum);
                if (close(met, after)) return new int[] {l, n};
            }
        }
        return null;
    }

    static boolean noRise(Map<Integer, Double> before, Map<Integer, Double> after, int fresh) {
        if (after == null || after.isEmpty() || before.isEmpty()) return true;
        int now = java.util.Collections.max(after.keySet()), was = java.util.Collections.max(before.keySet());
        return now <= Math.max(was - 1, fresh);
    }

    /** Two maps of points to homes alike, to a rounding. */
    static boolean close(Map<Integer, Double> a, Map<Integer, Double> b) {
        if (!a.keySet().equals(b.keySet())) return false;
        for (Map.Entry<Integer, Double> e : a.entrySet()) if (Math.abs(e.getValue() - b.get(e.getKey())) > 1e-9) return false;
        return true;
    }

    /**
     * A currency reform changes no market: a seller's twelve exit rows of a class, keyed by the month, and a thirteenth put up since, then
     * a redenomination: the rows and their homes are what they were, every ask and the tick scaled once and each ask on the new tick's grid,
     * every flow scaled once and no markdown booked, and what the rows ask foots, before the reform and after. WHY (REV-RES5's delta look on
     * 80cfab01a): the reform keyed the rows again with the cap after scaling the asks and before the flows, so a thirteenth row put up
     * since the month's keying was cut at the reform, in the new money, and its cut scaled again with the flows.
     */
    static void reform() {
        Game g = city("res5-reform");
        HomeMarket hm = HomeMarketCheck.marketOf(g);
        HousingInventory.Stock s = freehold(g);
        if (s == null) { check("fixture: a freehold class", false); return; }
        Key key = s.key();
        BuildingsTemplate t = templateOf(g, key);
        double q = hm.quote(key);
        for (int i = 0; i < 12; i++) {                                     // twelve asks 10% apart
            HomeMarket.Snapshot sn = hm.snapshot();
            for (HomeMarket.ClassRow r : sn.classes) if (r.key().equals(key)) r.quote = q * Math.pow(1.1, i);
            hm.restore(sn);
            hm.exit(g, t, 1, HomeMarket.Intent.ORDINARY);
        }
        hm.month(g);
        HomeMarket.Snapshot sn = hm.snapshot();
        for (HomeMarket.ClassRow r : sn.classes) if (r.key().equals(key)) r.quote = q * Math.pow(1.1, 12.5);
        hm.restore(sn);
        double v0 = hm.exitValue(), in0 = hm.flow(HomeMarket.EXIT_VALUE_IN), md0 = hm.flow(HomeMarket.MARKDOWN_EXITS);
        hm.exit(g, t, 1, HomeMarket.Intent.ORDINARY);                      // ...and a thirteenth, put up after the month's keying
        List<HomeMarket.Exit> rows0 = hm.exits();
        double v1 = hm.exitValue(), in1 = hm.flow(HomeMarket.EXIT_VALUE_IN), md1 = hm.flow(HomeMarket.MARKDOWN_EXITS), tick = hm.tick();
        Map<String, Double> flows0 = new java.util.TreeMap<>();
        for (String f : new String[] {HomeMarket.EXIT_VALUE_IN, HomeMarket.MARKDOWN_EXITS, HomeMarket.COHORT_VALUE_IN, HomeMarket.MARKDOWN_COHORTS})
            flows0.put(f, hm.flow(f));
        int mine = 0;
        for (HomeMarket.Exit e : rows0) if (e.key().equals(key) && e.intent == HomeMarket.Intent.ORDINARY) mine++;
        check("fixture: a seller's thirteen exit rows of a class at thirteen asks, the thirteenth put up since the month (" + mine + ")", mine == 13);
        check("fixture: what the rows ask foots before the reform: the month's last, plus what came in since, less no markdown",
                Math.abs(v1 - (v0 + (in1 - in0) - (md1 - md0))) <= 1e-9 * v1 && md1 == md0);
        double scale = 1e-3;
        hm.redenominate(scale);
        List<HomeMarket.Exit> rows1 = hm.exits();
        boolean same = rows1.size() == rows0.size(), scaled = same, onGrid = true;
        for (int i = 0; same && i < rows0.size(); i++) {
            HomeMarket.Exit a = rows0.get(i), b = rows1.get(i);
            same &= a.recipe == b.recipe && a.dwelling.equals(b.dwelling) && a.intent == b.intent && a.homes == b.homes && a.age == b.age;
            scaled &= Math.abs(b.ask - a.ask * scale) <= 1e-12 * a.ask * scale;
            onGrid &= b.ask == hm.askAt(hm.stepOf(b.ask));
        }
        boolean flowsOnce = true;
        for (Map.Entry<String, Double> f : flows0.entrySet()) flowsOnce &= Math.abs(hm.flow(f.getKey()) - f.getValue() * scale) <= 1e-12 * Math.max(1, Math.abs(f.getValue()));
        System.out.printf("   %d rows before the reform, %d after; asked %.6g, then %.6g (x %.0e)%n", rows0.size(), rows1.size(), v1, hm.exitValue(), scale);
        check("a redenomination keeps every row and its homes: no two meet, none is cut", same);
        check("...every ask scaled once, on the grid of the tick scaled with it", scaled && onGrid && Math.abs(hm.tick() - tick * scale) <= 1e-15 * tick);
        check("...every flow scaled once, and no markdown booked at the reform", flowsOnce);
        check("...what the rows ask foots after the reform: the same sum in the new money",
                Math.abs(hm.exitValue() - v1 * scale) <= 1e-12 * v1 * scale
                && Math.abs(hm.exitValue() - (v0 + (in1 - in0) - (md1 - md0)) * scale) <= 1e-9 * v1 * scale);
    }

    /* ----- 21. the grid at another price level ----- */

    /** The flag a child JVM is started with to print section 21's rows for the city at its own price level. */
    static final String LEVEL_CHILD = "--level-rows";

    /** The price levels, as multiples of today's, the twins of section 21 are founded at in JVMs of their own: today's, and dearer than any. */
    static final double[] LEVELS = {1, 25};

    /** The months section 21's city puts homes up. */
    static final int LEVEL_MONTHS = 36;

    /**
     * Section 21's class quote at the start, in today's money, priced at the founding's level: set, not read from the fixture city, whose
     * wages, land and utilities are literals (HomeMarketCheck.homeCity) and whose quotes are therefore no twin's.
     */
    static final double LEVEL_QUOTE = 50_000;

    /** The minutes a child of section 21 may take before it is killed and fails. */
    static final int LEVEL_CHILD_MINUTES = 5;

    /**
     * Section 21's city at the level its JVM is founded at (PriceLevel.FACTOR): a leaver's homes put up each month and an exit's every third, for
     * LEVEL_MONTHS months at a quote from LEVEL_QUOTE steady, rising, falling and wandering (the walk seeded), nobody buying. First the tick and
     * the class, then, each month, every row of the class as "month kind months-listed point ask homes", the tick and the asks in today's
     * money (over the level).
     */
    static List<String> levelRows() {
        List<String> rows = new ArrayList<>();
        Game g = city("res5-level");
        HomeMarket hm = HomeMarketCheck.marketOf(g);
        HousingInventory.Stock s = freehold(g);
        if (s == null) return rows;
        Key key = s.key();
        BuildingsTemplate t = templateOf(g, key);
        Household.HomeKey hk = new Household.HomeKey(key.recipe(), key.dwelling(), false);
        double each = .1, level = PriceLevel.FACTOR;
        HomeMarketCheck.giveTitles(g, key, LEVEL_MONTHS + 1);
        double q = PriceLevel.atFounding(LEVEL_QUOTE);
        java.util.Random walk = new java.util.Random(21);
        rows.add("tick " + hm.tick() / level);
        rows.add("class " + key.recipe() + "/" + key.dwelling());
        for (int month = 1; month <= LEVEL_MONTHS; month++) {
            if (month > 6 && month <= 12) q *= 1.05;
            else if (month > 12 && month <= 18) q *= .96;
            else if (month > 18) q *= 1 + .06 * (2 * walk.nextDouble() - 1);
            HomeMarket.Snapshot sn = hm.snapshot();
            for (HomeMarket.ClassRow r : sn.classes) if (r.key().equals(key)) r.quote = q;
            hm.restore(sn);
            g.getHouseholdBalance().captureOutboundHomes(hk, HomeMarketCheck.totalPosition(each, q, 0, 0, 0, 0, 0, 0), 1);
            if (month % 3 == 1) hm.exit(g, t, 1, HomeMarket.Intent.ORDINARY);
            hm.month(g);
            for (HomeMarket.Cohort r : hm.cohorts()) if (r.kind == HomeMarket.Kind.OUTBOUND && r.key().equals(key))
                rows.add(month + " leavers " + r.age + " " + hm.stepOf(r.ask) + " " + r.ask / level + " " + r.homes);
            for (HomeMarket.Exit r : hm.exits()) if (r.key().equals(key))
                rows.add(month + " exit " + r.age + " " + hm.stepOf(r.ask) + " " + r.ask / level + " " + r.homes);
        }
        return rows;
    }

    /** Section 21's rows from a JVM founded at `level` times today's prices, or null when it failed (and said so). */
    static List<String> levelChild(double level) {
        try {
            String javaExe = System.getProperty("java.home") + java.io.File.separator + "bin" + java.io.File.separator + "java";
            List<String> cmd = new ArrayList<>(AllChecks.command(javaExe, System.getProperty("java.class.path"), "RES5Check", true));
            int at = cmd.indexOf("-cp");
            cmd.add(at, "-D" + PriceLevelCheck.DOOR + "=" + level);
            for (String k : new String[] {"cbs.earth", WorldData.PROPERTY}) {
                String v = System.getProperty(k);
                if (v != null) cmd.add(at, "-D" + k + "=" + v);
            }
            cmd.add(LEVEL_CHILD);
            ProcessBuilder pb = new ProcessBuilder(cmd);
            pb.redirectErrorStream(true);
            // to a file, so the wait below can time out on a child that hangs (PriceLevelCheck's reason)
            java.nio.file.Path log = TempDirs.create("res5-level").resolve("level-" + level + ".txt");
            pb.redirectOutput(log.toFile());
            Process p = pb.start();
            if (!p.waitFor(LEVEL_CHILD_MINUTES, java.util.concurrent.TimeUnit.MINUTES)) {
                p.destroyForcibly();
                p.waitFor(1, java.util.concurrent.TimeUnit.MINUTES);
                check("the child at " + level + " times today's prices finished in " + LEVEL_CHILD_MINUTES + " minutes (" + log + ")", false);
                return null;
            }
            List<String> rows = new ArrayList<>();
            for (String line : java.nio.file.Files.readAllLines(log, java.nio.charset.StandardCharsets.UTF_8))
                if (line.startsWith("ROW\t")) rows.add(line.substring(4));
            if (p.exitValue() != 0) { check("the child at " + level + " times today's prices exited 0 (" + p.exitValue() + ", " + log + ")", false); return null; }
            return rows;
        } catch (Exception e) {
            check("the child at " + level + " times today's prices ran (" + e + ")", false);
            return null;
        }
    }

    /**
     * Money is neutral to the grid (the ALL dry run on d801fa34f: PriceLevelCheck's four twins parted, worst 4.78e-05 of Real Estate's cash at
     * month 9, as the tick was today's cent in a city founded at 1900's prices and its grid lay .58 of a step off its twin's). The city of
     * levelRows() here, at the founding's level, and in a JVM of its own at each of LEVELS times today's: every row on the same point of the
     * grid, as many rows the same months listed, the tick and every ask in today's money within PriceLevelCheck.TWIN_NOMINAL_TOLERANCE and the
     * homes within TWIN_REAL_TOLERANCE: the rounding the twins already allow, nothing widened.
     */
    static void levels() {
        List<String> here = levelRows();
        check(String.format("fixture: the city at the founding's level (%.5f of today's) put homes up and kept rows (%d lines)", PriceLevel.FACTOR, here.size()),
                here.size() > LEVEL_MONTHS + 2);
        for (double level : LEVELS) {
            List<String> there = levelChild(level);
            if (there == null) continue;
            boolean shape = there.size() == here.size(), points = shape;
            double worstAsk = 0, worstHomes = 0;
            int differ = 0;
            String first = null;
            for (int i = 0; shape && i < here.size(); i++) {
                String[] a = here.get(i).split(" "), b = there.get(i).split(" ");
                if (i == 0) {
                    worstAsk = Math.max(worstAsk, Math.abs(Double.parseDouble(a[1]) / Double.parseDouble(b[1]) - 1));
                    continue;
                }
                if (i == 1) {
                    if (!here.get(i).equals(there.get(i))) { points = false; differ++; first = here.get(i) + " | " + there.get(i); }
                    continue;
                }
                boolean same = a.length == 6 && b.length == 6 && a[0].equals(b[0]) && a[1].equals(b[1]) && a[2].equals(b[2]) && a[3].equals(b[3]);
                if (!same) { points = false; differ++; if (first == null) first = here.get(i) + " | " + there.get(i); continue; }
                worstAsk = Math.max(worstAsk, Math.abs(Double.parseDouble(a[4]) / Double.parseDouble(b[4]) - 1));
                double ha = Double.parseDouble(a[5]), hb = Double.parseDouble(b[5]);
                worstHomes = Math.max(worstHomes, Math.abs(ha - hb) / Math.max(ha, hb));
            }
            String at = "at " + (level == 1 ? "today's prices" : level + " times today's");
            check(String.format("%s: as many rows as here, month by month (%d lines, here %d)", at, there.size(), here.size()), shape);
            check(String.format("%s: every row on the same point of the grid, the same months listed (%s)", at, !shape ? "not compared: the rows differ in number"
                    : differ + " apart" + (first == null ? "" : "; first: " + first)), shape && points);
            check(String.format("%s: the tick and every ask its level times here's, within %.0e (worst %.2e)", at,
                    PriceLevelCheck.TWIN_NOMINAL_TOLERANCE, worstAsk), shape && points && worstAsk <= PriceLevelCheck.TWIN_NOMINAL_TOLERANCE);
            check(String.format("%s: the homes of every row the same, within %.0e (worst %.2e)", at,
                    PriceLevelCheck.TWIN_REAL_TOLERANCE, worstHomes), shape && points && worstHomes <= PriceLevelCheck.TWIN_REAL_TOLERANCE);
        }
    }

    /* ----- 22. an old save of a reformed city ----- */

    /** The reform section 22's city goes through before it saves: the dearest a player may choose (Denomination.FACTORS). */
    static final double OLD_REFORM = 1000;

    /**
     * A save from before RES5 holds no tick, and the load reads it as the founding's cent in the city's own money (HomeMarket.restore(s, unit),
     * the unit restored first). REV-RES5's look at b7577c7bf: the founding's cent as it stood put a city reformed 1,000:1 on a floor and a grid
     * a thousand times its money's. The village of section 11, an exit marketed two months, a reform of OLD_REFORM, a month in the new money,
     * saved: the city that kept its tick loads from it, and the same save with the market's tick taken out loads beside it.
     */
    static void oldReformed() {
        Game g = HomeMarketCheck.ownerVillage("res5-old-reform", HomeMarketCheck.VACANT_BLOCKS);
        HomeMarket hm = HomeMarketCheck.marketOf(g);
        BuildingsTemplate t = null;
        for (HousingInventory.Stock s : HomeMarketCheck.invOf(g).stock())
            if (HomeMarketCheck.invOf(g).vacant(s.key(), Owner.REAL_ESTATE) >= 2) { t = templateOf(g, s.key()); break; }
        check("fixture: the live village has vacant homes of Real Estate's", t != null);
        if (t == null) return;
        hm.exit(g, t, 1, HomeMarket.Intent.ORDINARY);
        hm.setHouseholdBuying(true);
        for (int w = 0; w < 2; w++) ParkingCheck.play(g, 0);
        double tick0 = hm.tick();
        check("fixture: the city reforms its money " + (long) OLD_REFORM + ":1", g.reformCurrencyForTest(OLD_REFORM)
                && g.getDenomination().getUnit() == OLD_REFORM);
        ParkingCheck.play(g, 0);
        check("fixture: a month on in the new money, an exit still listed on the new grid", hm.exitHomes() > 0 && hm.tick() == tick0 * (1.0 / OLD_REFORM));
        Game kept = HomeMarketCheck.reloaded(g, "res5 reformed, its tick kept");
        HomeMarket km = HomeMarketCheck.marketOf(kept);
        Game old = null;
        boolean stripped = false;
        java.io.PrintStream was = System.out;
        System.setOut(ParkingCheck.QUIET);
        try {
            GameFiles files = g.getGameFiles();
            com.google.gson.JsonObject save = com.google.gson.JsonParser.parseString(java.nio.file.Files.readString(files.saveFile(10))).getAsJsonObject();
            com.google.gson.JsonObject market = save.getAsJsonObject("homeMarket");
            stripped = market != null && market.remove("tick") != null;
            java.nio.file.Files.writeString(files.saveFile(11), new com.google.gson.Gson().toJson(save));
            java.nio.file.Files.copy(files.historyFile(10), files.historyFile(11), java.nio.file.StandardCopyOption.REPLACE_EXISTING);
            if (java.nio.file.Files.isRegularFile(files.mapFile(10)))
                java.nio.file.Files.copy(files.mapFile(10), files.mapFile(11), java.nio.file.StandardCopyOption.REPLACE_EXISTING);
            old = new Game(files);
            old.loadGameSave(11);
            ParkingCheck.hold(old);
        } catch (java.io.IOException e) {
            stripped = false;
        } finally { System.setOut(was); }
        check("fixture: the same save with its market's tick taken out, as a save from before RES5 has none, loads at its month", stripped
                && old != null && old.getLoadFailure() == null && old.getMonth() == g.getMonth());
        if (old == null) return;
        HomeMarket om = HomeMarketCheck.marketOf(old);
        System.out.printf("   tick: the founding's %.6g, the city's %.6g, kept %.6g, the old save's %.6g%n", HomeMarket.ASK_TICK, hm.tick(), km.tick(), om.tick());
        check("the old save's tick is the founding's cent in the city's money, the twin's that kept it, to the bit", om.tick() == km.tick()
                && km.tick() == hm.tick() && om.tick() == HomeMarket.ASK_TICK * (1.0 / OLD_REFORM));
        check("...so the two hold one market: every row, ask and month the same", HomeMarketCheck.identical(km.snapshot(), om.snapshot()));
        ParkingCheck.play(kept, 0);
        ParkingCheck.play(old, 0);
        check("...and the next month asks and closes the same, to the bit", HomeMarketCheck.identical(km.snapshot(), om.snapshot())
                && rows(km).equals(rows(om)));
    }
}
