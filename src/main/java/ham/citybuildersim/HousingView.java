package ham.citybuildersim;

import ham.citybuildersim.HousingInventory.Key;
import ham.citybuildersim.HousingInventory.Owner;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * The city's homes as the Real Estate page draws them (REU1; docs/queue/REU1.md, docs/studies/spec-real-estate.md sections 8, 10
 * and 14): every residential form standing or on site with its dwelling classes, each class's homes split by who holds them and
 * whether anyone lives there, what is listed for sale and at what ask and age, the rents and sales the month cleared, the
 * charges an owner is struck, the common accounts and their arrears, the parking pools' S = I + L + V, who the month left out,
 * and the landlord's books.
 *
 * WHY. Until REU1 the landlords' page drew SectorView's money picture and one ring, "of the homes it owns are let": no form,
 * no class, no owner, no listing, no parking. Jerus asked for Real Estate to have Industry-style "pictograms and stuff"
 * (2026-11-20, study RES1, ★4) once the model behind them had shipped: RES2's inventory, RES3's classes and rents, RES4's
 * parking, HO1's owners and common costs, RES5's listings. This is that model's month as figures, read and never recomputed:
 * every figure is a public getter's (HousingInventory, HousingMarket, HomeMarket, Parking, the landlords' Sector statement,
 * HouseholdBalance's owner bills); what this adds is sums of them, never a formula of its own. HousingPicture lays it out.
 *
 * WHAT THE MODEL DOES NOT HOLD, and this therefore does not show (the notes, docs/queue/REU1-notes.md): months to completion
 * by form (only the landlords' months of work on site, RealEstate.monthsOfWorkOnSite()); the households left out for a layout
 * apart from those left out for want of a free door (HousingChoice's noSuitable holds both); the manager's own expense for
 * its service apart from the landlords' other costs.
 *
 * Pure: it reads the city and changes nothing. A record compares by value, so a pane told the same view paints nothing.
 */
public final class HousingView {

    private HousingView() { }

    /** A difference in homes, bays or households below which two counts are the same count (the inventory's own tolerance is finer). */
    public static final double DUST = 1e-6;

    /** Who holds a share of one class's homes, and how much of it is lived in and listed for sale (HousingInventory's own figures). */
    public record Tenure(double owned, double occupied, double listedVacant, double listedOccupied) {
        public static final Tenure NONE = new Tenure(0, 0, 0, 0);

        /** What of it stands empty (HousingInventory.vacant()). */
        public double vacant() { return Math.max(0, owned - occupied); }

        public double listed() { return listedVacant + listedOccupied; }

        Tenure plus(Tenure t) {
            return new Tenure(owned + t.owned, occupied + t.occupied, listedVacant + t.listedVacant, listedOccupied + t.listedOccupied);
        }
    }

    /**
     * One dwelling class of a form (a HousingInventory.Key): what the catalogue builds of it, how many stand and are on site, who
     * holds them, and the month's market for it.
     *
     * @param perBuilding   doors of this class in one building (HousingRecipe.Dwelling.count())
     * @param rent          the mean rent billed per door let this month (HousingMarket's ClassState.lastTrade), model money a month
     * @param rentAsk       the landlords' asking rent per door (ClassState.ask)
     * @param let           doors let at the month's clearing (ClassState.tradeQuantity)
     * @param rentStale     months since a door of the class was let (ClassState.stale)
     * @param quote         the ordinary sale price per home (HomeMarket's ClassRow.quote), model money
     * @param lastSale      the last cleared sale price per home (ClassRow.lastTrade)
     * @param sold          homes sold this month (ClassRow.tradeQuantity), and `soldValue` what they fetched (ClassRow.tradeValue)
     * @param saleStale     months since a home of the class was sold (ClassRow.stale)
     * @param lotVacant     Real Estate's ordinary lot, vacant, and `lotOccupied` with a tenant: the inventory's listing of its homes of a class
     *                      with no exit listed (HomeMarket.list() lists an exit and no ordinary lot beside it), at the quote
     * @param charge        what an owner of one home is struck for the next settlement (HomeMarket.charge())
     */
    public record Home(Key key, String id, int bedrooms, double area, double quality, int perBuilding, int capacity,
                       double homes, double onSite, Tenure realEstate, Tenure household, Tenure estate, Tenure outbound,
                       double rent, double rentAsk, double let, int rentStale,
                       double quote, double lastSale, double sold, double soldValue, int saleStale, double lotVacant, double lotOccupied,
                       HomeMarket.Charge charge) {
        /** Every holder's share at once: the homes standing (the inventory's owned() add up to its stock). */
        public Tenure all() { return realEstate.plus(household).plus(estate).plus(outbound); }

        /** The estates' and the leavers' together: homes that must be sold (HomeMarket's cohorts sit under these two owners). */
        public Tenure mustSell() { return estate.plus(outbound); }
    }

    /**
     * A form's common account (HomeMarket.Account), copied as figures, and what the landlords' own unsold homes carry of the same
     * month's budget (HomeMarket.commonDue()).
     *
     * @param share     the owners' (not the landlords') weight of the form's structures
     * @param callDue   what the owners still owe the account: its arrears
     * @param due       the owners' due of the month's common budget, as settled
     * @param ownersDue ...and as struck now, at the month's prices, beside `realEstateDue`, the landlords' unsold homes' part
     */
    public record Common(double share, double cash, double callDue, double due, double received, double paid, double facility,
                         double drawn, double ownersDue, double realEstateDue) { }

    /**
     * One residential form standing or on site: its catalogue (HousingForms.Form), its buildings, its classes, its parking pool
     * (null when it has none) and its common account (null when it has none).
     *
     * @param cash      what one building costs to put up, model money (the catalogue's; actual, not a quote)
     * @param points    ...the construction work it takes, points
     * @param materials ...the materials, units
     * @param staff     the staff one building keeps, power (kW) and water it uses a month
     */
    public record Form(int recipe, String code, String name, int floors, long buildings, long onSite, double homes, double onSiteHomes,
                       double cash, int points, int materials, int staff, int power, double water,
                       List<Home> classes, Parking.Pool parking, Common common) {
        public Tenure realEstate() { Tenure t = Tenure.NONE; for (Home h : classes) t = t.plus(h.realEstate()); return t; }
        public Tenure household() { Tenure t = Tenure.NONE; for (Home h : classes) t = t.plus(h.household()); return t; }
        public Tenure mustSell() { Tenure t = Tenure.NONE; for (Home h : classes) t = t.plus(h.mustSell()); return t; }
        public Tenure all() { Tenure t = Tenure.NONE; for (Home h : classes) t = t.plus(h.all()); return t; }
    }

    /**
     * A row of homes listed for sale at one ask (HomeMarket's Exit for the landlords, Cohort for those who must sell), summed over
     * the cells that hold the same seller, class, ask and age.
     *
     * @param seller "Real Estate", or a cohort's kind in words ("an estate", "a leaver", "a default", "a spare home", "an owner moving")
     * @param ask    per home, model money; 0 is not struck yet (its first listing strikes it at the quote)
     * @param age    months listed
     * @param ordinary Real Estate's ordinary lot (Home.lotVacant() and lotOccupied(), at the class's quote, struck afresh each month:
     *                 no age); false for an exit or a cohort. Households' own listings have no row: no model step makes one, and there
     *                 is no ask or age to write (the inventory's figure is hatched and counted in the cell all the same)
     */
    public record Listing(String seller, Key key, String form, String id, double homes, double ask, int age, boolean ordinary) { }

    /** The month's sales (HomeMarket's flows): homes and money by seller, in HomeMarket's SELLERS order, and RES5's exits. */
    public record Sales(List<Double> homes, List<Double> value, double proceeds, double bought, double boughtHomes,
                        double paidToTreasury, double exitHomesIn, double exitHomesSold, double exitMonthsSold,
                        double cohortHomesIn, double cohortMonthsSold, double markdownExits, double markdownCohorts, double markdown) {
        public double soldHomes() { double s = 0; for (double h : homes) s += h; return s; }
        public double soldValue() { double s = 0; for (double v : value) s += v; return s; }
    }

    /** Who the month's housing clearing left out and who shares (HousingMarket.result() and its crowding counts), households. */
    public record Left(double kept, double suitable, double crowded, double unaffordable, double noSuitable, double unplaced,
                       double hosted, double overcrowded, double overcrowdedPeople, double boarders, double sharingGroups) { }

    /** What the city's owners paid and owe on their homes this month (HouseholdBalance's owner bills), model money. */
    public record Bills(double billed, double paid, double principal, double interest, double tax, double fees, double costs,
                        double unpaid, double unpaidFees, double unpaidCosts, double unpaidTax) { }

    /**
     * The landlords' books for the month (their Sector statement, as SectorView reads it) and their homes' rents.
     *
     * @param parts the statement's other revenue by name ("Parking let", "Upkeep work": the manager's service sold), in its order
     */
    public record Books(double revenue, double rents, Map<String, Double> parts, double upkeepAsAgent, double payroll,
                        double electricity, double water, double maintenance, double propertyTax, double interest,
                        double netIncome, double buildingsValue, double landValue, double monthsOnSite) { }

    /**
     * The city's homes as figures.
     *
     * @param homes        every home standing (the forms' sum) against `inventoryHomes`, the inventory's own count
     * @param parking      the pools' sums: S, I, L, V, private bays and their use, demand, unserved, receipts, common cash and call
     */
    public record View(boolean drawn, List<Form> forms, double homes, double onSiteHomes, long buildings, long onSite,
                       long inventoryHomes, long inventoryOnSite, List<Listing> listings, Sales sales, Left left, Bills bills,
                       Books books, Parked parking, double accountCash, double accountCall, int clearedMonth) {
        public Tenure realEstate() { Tenure t = Tenure.NONE; for (Form f : forms) t = t.plus(f.realEstate()); return t; }
        public Tenure household() { Tenure t = Tenure.NONE; for (Form f : forms) t = t.plus(f.household()); return t; }
        public Tenure mustSell() { Tenure t = Tenure.NONE; for (Form f : forms) t = t.plus(f.mustSell()); return t; }
        public Tenure all() { Tenure t = Tenure.NONE; for (Form f : forms) t = t.plus(f.all()); return t; }
        public double listedHomes() { double s = 0; for (Listing l : listings) s += l.homes(); return s; }
    }

    /** The parking pools summed: S = I + L + V over the shared bays, the private bays beside them, and the month's demand and bills. */
    public record Parked(int pools, double supply, double included, double leased, double vacant, double privateBays, double privateUsed,
                         double includedUsed, double demand, double unserved, double receipts, double commonCash, double callDue,
                         double realEstateReceipts, double noSupply, double fullPool, double pricedOut) {
        /** S - (I + L + V): 0 when the pools reconcile (Parking keeps V = max(0, S - I - L)). */
        public double gap() { return supply - (included + leased + vacant); }
    }

    /** The words for a cohort's kind, as a seller. */
    static String sellerOf(HomeMarket.Kind k) {
        return switch (k) {
            case ESTATE -> "an estate";
            case OUTBOUND -> "a leaver";
            case DEFAULT -> "a default";
            case SPARE -> "a spare home";
            case TRADE -> "an owner moving";
        };
    }

    /** The landlords' word for themselves as a seller. */
    public static final String REAL_ESTATE = "Real Estate";

    /** The city's homes this month (pure). */
    public static View of(Game game) {
        BuildingManager bm = game.getBuildingManager();
        HousingInventory inv = bm.getHousingInventory();
        ham.citybuildersim.sectors.RealEstate re = game.getSectors().realEstate();
        HousingMarket market = re.housingMarket();
        HomeMarket homes = re.homeMarket();
        Parking parking = re.parking();

        Map<Key, HousingMarket.ClassState> states = new LinkedHashMap<>();
        for (HousingMarket.ClassState c : market.classes()) states.put(new Key(c.recipe, c.dwelling), c);
        Map<Integer, HomeMarket.Account> accounts = new LinkedHashMap<>();
        for (HomeMarket.Account a : homes.accounts()) accounts.put(a.recipe, a);

        // The forms in the inventory's own order, each with its classes; a form with nothing standing or on site is not drawn.
        Map<Integer, List<HousingInventory.Stock>> byRecipe = new LinkedHashMap<>();
        for (HousingInventory.Stock s : inv.stock()) byRecipe.computeIfAbsent(s.key().recipe(), r -> new ArrayList<>()).add(s);
        List<Form> forms = new ArrayList<>();
        double allHomes = 0, allOnSite = 0;
        long buildings = 0, onSite = 0;
        for (Map.Entry<Integer, List<HousingInventory.Stock>> e : byRecipe.entrySet()) {
            List<HousingInventory.Stock> rows = e.getValue();
            long standing = rows.get(0).structures(), site = rows.get(0).pipelineStructures();
            if (standing <= 0 && site <= 0) continue;
            int recipe = e.getKey();
            HousingForms.Form f = HousingForms.of(recipe);
            List<Home> classes = new ArrayList<>();
            double formHomes = 0, formSite = 0;
            for (HousingInventory.Stock s : rows) {
                Key k = s.key();
                HousingRecipe.Dwelling d = s.dwelling();
                HousingMarket.ClassState st = states.get(k);
                HomeMarket.ClassRow row = homes.classRow(k);
                // Real Estate's ordinary lot: its listing of a class no exit is listed in (beside an exit no ordinary listing, HomeMarket.list()).
                boolean exiting = homes.exitHomes(k) > DUST;
                double lotV = exiting ? 0 : inv.listed(k, Owner.REAL_ESTATE, false), lotO = exiting ? 0 : inv.listed(k, Owner.REAL_ESTATE, true);
                classes.add(new Home(k, d.id(), d.bedrooms(), d.area(), d.quality(), d.count(), d.capacity(), s.homes(), s.pipeline(),
                        tenure(inv, k, Owner.REAL_ESTATE), tenure(inv, k, Owner.HOUSEHOLD), tenure(inv, k, Owner.ESTATE),
                        tenure(inv, k, Owner.OUTBOUND),
                        st == null ? 0 : st.lastTrade, st == null ? 0 : st.ask, st == null ? 0 : st.tradeQuantity, st == null ? 0 : st.stale,
                        row == null ? 0 : row.quote, row == null ? 0 : row.lastTrade, row == null ? 0 : row.tradeQuantity,
                        row == null ? 0 : row.tradeValue, row == null ? 0 : row.stale, lotV, lotO, homes.charge(k)));
                formHomes += s.homes();
                formSite += s.pipeline();
            }
            HomeMarket.Account a = accounts.get(recipe);
            Common common = null;
            if (a != null) {
                double[] now = homes.commonDue(game, recipe);
                common = new Common(a.share, a.cash, a.callDue, a.due, a.received, a.paid, a.facility, a.drawn, now[0], now[1]);
            }
            forms.add(new Form(recipe, f == null ? rows.get(0).recipe().form() : f.code(), f == null ? rows.get(0).recipe().form() : f.name(),
                    f == null ? 0 : f.floors(), standing, site, formHomes, formSite,
                    f == null ? 0 : f.cash(), f == null ? 0 : f.points(), f == null ? 0 : f.materials(),
                    f == null ? 0 : f.staff(), f == null ? 0 : f.power(), f == null ? 0 : f.water(),
                    List.copyOf(classes), parking.pool(recipe), common));
            allHomes += formHomes;
            allOnSite += formSite;
            buildings += standing;
            onSite += site;
        }

        return new View(!forms.isEmpty(), List.copyOf(forms), allHomes, allOnSite, buildings, onSite, inv.homes(), inv.pipelineHomes(),
                listings(homes, forms), sales(homes), left(market), bills(game.getHouseholdBalance()), books(re), parked(parking),
                homes.accountCash(), callOf(homes), market.clearedMonth());
    }

    static Tenure tenure(HousingInventory inv, Key k, Owner o) {
        return new Tenure(inv.owned(k, o), inv.occupied(k, o), inv.listed(k, o, false), inv.listed(k, o, true));
    }

    static double callOf(HomeMarket homes) {
        double s = 0;
        for (HomeMarket.Account a : homes.accounts()) s += a.callDue;
        return s;
    }

    /** The homes listed for sale: the landlords' exits and the cohorts that must sell, each summed over its cells by seller, class, ask and age. */
    static List<Listing> listings(HomeMarket homes, List<Form> forms) {
        Map<Integer, String> names = new LinkedHashMap<>();
        for (Form f : forms) names.put(f.recipe(), f.name());
        record At(String seller, int recipe, String dwelling, double ask, int age) { }
        Map<At, Double> rows = new LinkedHashMap<>();
        for (HomeMarket.Exit e : homes.exits()) if (e.homes > DUST) rows.merge(new At(REAL_ESTATE, e.recipe, e.dwelling, e.ask, e.age), e.homes, Double::sum);
        for (HomeMarket.Cohort c : homes.cohorts()) if (c.homes > DUST) rows.merge(new At(sellerOf(c.kind), c.recipe, c.dwelling, c.ask, c.age), c.homes, Double::sum);
        List<Listing> out = new ArrayList<>();
        for (Map.Entry<At, Double> e : rows.entrySet()) {
            At a = e.getKey();
            HousingForms.Form f = HousingForms.of(a.recipe());
            String form = names.getOrDefault(a.recipe(), f == null ? String.valueOf(a.recipe()) : f.name());
            out.add(new Listing(a.seller(), new Key(a.recipe(), a.dwelling()), form, a.dwelling(), e.getValue(), a.ask(), a.age(), false));
        }
        // ...and Real Estate's ordinary lots, a class's at its quote (the inventory lists them beside the exits and the cohorts).
        for (Form f : forms) for (Home h : f.classes()) {
            double lot = h.lotVacant() + h.lotOccupied();
            if (lot > DUST) out.add(new Listing(REAL_ESTATE, h.key(), f.name(), h.id(), lot, h.quote(), 0, true));
        }
        // ...by form, class, seller (the landlords first) and the dearest ask first: an order of the rows' own fields, no other.
        out.sort(java.util.Comparator.comparingInt((Listing l) -> l.key().recipe()).thenComparing(l -> l.key().dwelling())
                .thenComparing(l -> !REAL_ESTATE.equals(l.seller())).thenComparing(l -> !l.ordinary()).thenComparing(Listing::seller)
                .thenComparing(Listing::ask, java.util.Comparator.reverseOrder()).thenComparingInt(Listing::age));
        return List.copyOf(out);
    }

    /** The sellers HomeMarket counts its closes by (its SELLERS), in its order: Real Estate, then a cohort of each kind (HO2 added the traders). */
    public static final int SELLERS = 1 + HomeMarket.Kind.values().length;

    static Sales sales(HomeMarket homes) {
        List<Double> n = new ArrayList<>(), v = new ArrayList<>();
        for (int i = 0; i < SELLERS; i++) {
            n.add(homes.closedHomes(i));
            v.add(homes.closedValue(i));
        }
        return new Sales(List.copyOf(n), List.copyOf(v), homes.homesSoldCash(), homes.homesBoughtCash(), homes.flow(HomeMarket.BOUGHT_HOMES),
                homes.paidToTreasury(), homes.flow(HomeMarket.EXIT_HOMES_IN), homes.flow(HomeMarket.EXIT_HOMES_SOLD),
                homes.flow(HomeMarket.EXIT_MONTHS_SOLD), homes.flow(HomeMarket.COHORT_HOMES_IN), homes.flow(HomeMarket.COHORT_MONTHS_SOLD),
                homes.flow(HomeMarket.MARKDOWN_EXITS), homes.flow(HomeMarket.MARKDOWN_COHORTS), homes.markdown());
    }

    static Left left(HousingMarket m) {
        HousingChoice.Result r = m.result();
        return new Left(r.kept(), r.suitable(), r.crowded(), r.unaffordable(), r.noSuitable(), r.unplaced(), m.hosted(), m.overcrowded(),
                m.overcrowdedPeople(), m.boarders(), m.sharingGroups());
    }

    static Bills bills(HouseholdBalance hb) {
        return new Bills(hb.homeBillsBilled(), hb.homeBillsPaid(), hb.homeBillsPrincipal(), hb.homeBillsInterest(), hb.homeBillsTax(),
                hb.homeBillsFeesTotal(), hb.homeBillsCosts(), hb.homeBillsUnpaid(), hb.homeBillsUnpaidFees(), hb.homeBillsUnpaidCosts(),
                hb.homeBillsUnpaidTax());
    }

    static Books books(ham.citybuildersim.sectors.RealEstate re) {
        Sector.Statement s = re.statement();
        Map<String, Double> ordered = new LinkedHashMap<>();
        if (s != null) ordered.putAll(s.otherParts);
        return s == null
                ? new Books(0, re.getRentIncome(), Map.of(), 0, 0, 0, 0, 0, 0, 0, 0, re.getBuildingsValue(), re.getLandValue(), re.monthsOfWorkOnSite())
                : new Books(s.revenue, re.getRentIncome(), java.util.Collections.unmodifiableMap(ordered), s.upkeepAsAgent, s.payroll,
                s.electricity, s.water, s.maintenance, s.propertyTax, s.interest, s.netIncome, re.getBuildingsValue(), re.getLandValue(),
                re.monthsOfWorkOnSite());
    }

    static Parked parked(Parking p) {
        double s = 0, i = 0, l = 0, v = 0, pb = 0, pu = 0, iu = 0, d = 0, u = 0, r = 0, cash = 0, call = 0;
        int n = 0;
        for (Parking.Pool q : p.pools()) {
            n++;
            s += q.supply(); i += q.included(); l += q.leased(); v += q.vacant(); pb += q.privateBays(); pu += q.privateUsed();
            iu += q.includedUsed(); d += q.demand(); u += q.unserved(); r += q.receipts(); cash += q.commonCash(); call += q.callDue();
        }
        return new Parked(n, s, i, l, v, pb, pu, iu, d, u, r, cash, call, p.realEstateReceipts(), p.noSupply(), p.fullPool(), p.pricedOut());
    }
}
