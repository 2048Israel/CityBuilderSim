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
 * Since HO5 it is also the study's HomeMarketView (homes()): who owns, the market the households buy in, the owners moving on,
 * and the bank's card and mortgage books, for Household money and the Bank's Lending.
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

    /** A housing statement amount too small to call out, in founding thousands. */
    private static final double MONEY_DUST = 1e-6;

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
     * @param moneyUnit    founding currency units per current currency unit
     */
    public record View(boolean drawn, List<Form> forms, double homes, double onSiteHomes, long buildings, long onSite,
                       long inventoryHomes, long inventoryOnSite, List<Listing> listings, Sales sales, Left left, Bills bills,
                       Books books, Parked parking, double accountCash, double accountCall, int clearedMonth, double moneyUnit) {
        public double moneyDust() { return MONEY_DUST / moneyUnit; }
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
                homes.accountCash(), callOf(homes), market.clearedMonth(), game.getDenomination().getUnit());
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

    /* ===== THE HOUSEHOLDS' HOMES (HO5; docs/studies/spec-credit-housing.md 7, HO3's row): who owns, the market they buy in, the
       owners who move on, and the bank's two books on them, for the Household money page and the Bank tab's Lending =====
       The study named a pure HomeMarketView for the two screens; REU1's view already read the listings, the sales by seller and the
       owners' bills, so HO5 extends it (docs/queue/HO2-notes.md 5): what these add is sums of public getters, never a price. */

    /**
     * Who owns the home they live in (HO5), from the cells (HouseholdBalance.cells()): households and owners (Household.owners())
     * by the stage the market's buyers want to own by (DebtStatistics.stage(): the young, the established, the retired whether
     * senior or elder, and the rest, who neither buy nor sell), and the owners' book from their positions (Household.homePositions(),
     * per household of a cell, times its households).
     *
     * @param insured    what the owners owe on insured loans (HouseholdBalance.homeMortgageBalance(true))
     * @param uninsured  ...on loans not insured, with what is still owed on homes that are gone (homeMortgageBalance(false))
     * @param lostOwed   ...of which on homes that are gone (lostHomeBalance()): a debt no home secures
     * @param rateWeight the positions' rate x balance, every loan: over the balance, the book's mean rate a year
     * @param payment    the loans' level payments a month
     * @param homesOwned the homes the owners hold (a count), and `homesBehind` of them in arrears
     * @param arrears    what the owners are behind on: the loan's interest, the common fees, the property tax and the upkeep, on the
     *                   homes standing and on those lost to a disaster that they still owe for
     * @param homeValue  what the homes owned are worth at their class's quote (HomeMarket.quote())
     */
    public record Owning(double households, double owners, double young, double youngOwners, double established, double establishedOwners,
                         double retired, double retiredOwners, double others, double othersOwners,
                         double insured, double uninsured, double lostOwed, double rateWeight, double payment,
                         double homesOwned, double homesBehind, double arrears, double homeValue) {
        public double renters() { return Math.max(0, households - owners); }
        /** The share of the households that own their home. */
        public double share() { return households > DUST ? owners / households : 0; }
        public double youngShare() { return young > DUST ? youngOwners / young : 0; }
        public double establishedShare() { return established > DUST ? establishedOwners / established : 0; }
        public double retiredShare() { return retired > DUST ? retiredOwners / retired : 0; }
        /** Everything the owners owe on their homes, the gone ones' too. */
        public double owed() { return insured + uninsured; }
        /** ...on the homes they still hold. */
        public double owedOnStanding() { return Math.max(0, insured + uninsured - lostOwed); }
        /** The book's mean rate a year, balance-weighted; 0 with nothing owed. */
        public double bookRate() { return owed() > 0 ? rateWeight / owed() : 0; }
        /** The share of the homes owned that are behind on their bills. */
        public double behindShare() { return homesOwned > DUST ? homesBehind / homesOwned : 0; }
        /** What the owners owe on the homes they hold over what those homes are worth: the book's loan to value. */
        public double loanToValue() { return homeValue > 0 ? owedOnStanding() / homeValue : 0; }
    }

    /**
     * The home market as the people meet it (HO5): what a home costs, against what a household earns, what the month sold and what
     * stands listed, and the owners whose stage moved them on (HO2's trades).
     *
     * @param price      the homes' mean quote, over the classes priced, weighted by the homes of each standing (Home.quote(), Home.homes())
     * @param priced     the homes standing in the classes priced
     * @param soldHomes  homes sold this month by every seller, and `soldValue` what they fetched (Sales, HomeMarket.closedHomes/Value)
     * @param listed     the homes listed for sale (View.listedHomes(): the exits, the cohorts and Real Estate's ordinary lots)
     * @param income     a household's gross pay a year: the month's wages and pensions (HouseholdAccounts.getWages(), getPensions())
     *                   x 12 over the households (Owning.households())
     * @param stageHomes the homes the month's stage movers carried into the cells that buy (HomeMarket.STAGE_HOMES), and of those the
     *                   traders sought another door for (TRADERS_SEEKING), bought one (TRADERS_BOUGHT) or found none and kept theirs
     *                   (TRADERS_KEPT); the homes put up to trade up and down (TRADED_UP, TRADED_DOWN); what their sales left the sellers
     *                   once their loans were paid (NET_TRADE)
     * @param rateInsured a new mortgage's rate a year today, insured (HomeMarket.rate()), and `rateUninsured` not
     */
    public record Market(double price, double priced, double soldHomes, double soldValue, double listed, double income,
                         double stageHomes, double seeking, double bought, double kept, double tradedUp, double tradedDown, double netTrade,
                         double rateInsured, double rateUninsured) {
        /** What a home sold for this month, on the mean; 0 with none sold. */
        public double soldAt() { return soldHomes > DUST ? soldValue / soldHomes : 0; }
        /** The mean home's price over a household's gross pay a year: the years of pay a home costs; 0 with no price or no pay. */
        public double priceOverIncome() { return price > 0 && income > 0 ? price / income : 0; }
        /** The months the homes listed would take to sell at this month's sales (months' supply); infinite with none sold. */
        public double monthsForSale() { return soldHomes > DUST ? listed / soldHomes : Double.POSITIVE_INFINITY; }
    }

    /**
     * The bank's two books on the households (HO5): the card (Bank's household book less its home mortgages) and the home mortgages
     * (Bank.getHomeMortgageBook(): the owners' loans and those still owed on the homes the sellers who must hold, HomeMarket.cohortLoans()).
     *
     * @param cardRate   the card's base rate a year today (Bank.cardRate() at the policy rate), under `cardCap`, the city's cap (CreditRules)
     * @param cardLate   the card debt of the families late on their minimums (Bank.getHouseholdWatchedDebt()), `cardAllowance` set aside
     * @param cardDrawn  drawn on the cards this month (Bank.getLentToHouseholds()), `cardRepaid` repaid, `chargedOff` discharged in
     *                   bankruptcy (HouseholdBalance.getWrittenOff())
     * @param cohortsOwe what is still owed on the homes the estates, leavers and defaulters hold until they are sold (cohortLoans(true + false))
     * @param lent       lent on homes this month (Bank.getHomeLent()), `repaid` repaid, `interest` paid, `writtenOff` the bank's loss on
     *                   homes not insured, `claimed` what the treasury paid the bank for insured losses (HomeMarket.insuranceClaimed())
     * @param defaultsSold the homes sold this month because their owners defaulted (HomeMarket.closedHomes() of Kind.DEFAULT)
     */
    public record Credit(double cardBook, double cardRate, double cardCap, double cardLate, double cardAllowance, double cardDrawn,
                         double cardRepaid, double chargedOff, int stage,
                         double mortgageBook, double insuredBook, double cohortsOwe, double lent, double repaid, double interest,
                         double writtenOff, double claimed, double defaultsSold) {
        public double uninsuredBook() { return Math.max(0, mortgageBook - insuredBook); }
        /** The share of the card book that is late. */
        public double lateShare() { return cardBook > 0 ? cardLate / cardBook : 0; }
    }

    /** The households' homes at once: the city's homes (the View), who owns, the market and the bank's books. */
    public record Homes(View view, Owning owning, Market market, Credit credit) { }

    /** The households' homes this month (pure): what Household money and the Bank's Lending draw. */
    public static Homes homes(Game game) {
        View v = of(game);
        Owning o = owning(game);
        return new Homes(v, o, market(game, v, o), credit(game));
    }

    /** Who owns, from the cells (pure). */
    public static Owning owning(Game game) {
        HouseholdBalance bal = game.getHouseholdBalance();
        HomeMarket market = game.getSectors().realEstate().homeMarket();
        double[] h = new double[4], own = new double[4];
        double rate = 0, payment = 0, homes = 0, behind = 0, arrears = 0, value = 0;
        for (Household c : bal.cells()) {
            double n = c.households();
            if (!(n > 0)) continue;
            int s = switch (DebtStatistics.stage(c)) {
                case YOUNG -> 0;
                case ESTABLISHED -> 1;
                case SENIOR, ELDER -> 2;
                case OTHER -> 3;
            };
            h[s] += n;
            own[s] += c.owners() * n;
            for (Map.Entry<Household.HomeKey, Household.HomePosition> e : c.homePositions().entrySet()) {
                Household.HomeKey k = e.getKey();
                Household.HomePosition p = e.getValue();
                rate += p.rateWeight * n;
                payment += p.payment * n;
                // A home lost to a disaster keeps what its owner was behind on (HomeMarket carries it to the lost key, the balance bills its
                // cure), as owed() keeps its loan: its arrears count; it is no home to count, to be behind on or to price.
                arrears += (p.owedLoan + p.owedFee + p.owedTax + p.owedCost) * n;
                if (k.lost()) continue;
                homes += p.homes * n;
                behind += p.behind * n;
                value += p.homes * n * market.quote(new Key(k.recipe(), k.dwelling()));
            }
        }
        return new Owning(h[0] + h[1] + h[2] + h[3], own[0] + own[1] + own[2] + own[3], h[0], own[0], h[1], own[1], h[2], own[2], h[3], own[3],
                bal.homeMortgageBalance(true), bal.homeMortgageBalance(false), bal.lostHomeBalance(), rate, payment, homes, behind, arrears, value);
    }

    /** The market as the people meet it (pure): the view's classes, listings and sales, the households' pay, HO2's flows. */
    public static Market market(Game game, View v, Owning o) {
        HomeMarket homes = game.getSectors().realEstate().homeMarket();
        HouseholdAccounts accounts = game.getHouseholds();
        double priced = 0, worth = 0;
        for (Form f : v.forms()) for (Home h : f.classes()) {
            if (!(h.quote() > 0) || !(h.homes() > 0)) continue;
            priced += h.homes();
            worth += h.homes() * h.quote();
        }
        double pay = accounts == null ? 0 : (accounts.getWages() + accounts.getPensions()) * 12;
        return new Market(priced > 0 ? worth / priced : 0, priced, v.sales().soldHomes(), v.sales().soldValue(), v.listedHomes(),
                o.households() > DUST ? pay / o.households() : 0,
                homes.flow(HomeMarket.STAGE_HOMES), homes.flow(HomeMarket.TRADERS_SEEKING), homes.flow(HomeMarket.TRADERS_BOUGHT),
                homes.flow(HomeMarket.TRADERS_KEPT), homes.flow(HomeMarket.TRADED_UP), homes.flow(HomeMarket.TRADED_DOWN),
                homes.flow(HomeMarket.NET_TRADE), homes.rate(game, true), homes.rate(game, false));
    }

    /** The bank's books on the households (pure). */
    public static Credit credit(Game game) {
        Bank bank = game.getBank();
        HomeMarket homes = game.getSectors().realEstate().homeMarket();
        HouseholdBalance bal = game.getHouseholdBalance();
        return new Credit(bank.getCardBook(), bank.cardRate(game.getDebtManager().getPolicyRate()), bank.credit().cardRateCap(),
                bank.getHouseholdWatchedDebt(), bank.getHouseholdAllowance(), bank.getLentToHouseholds(), bank.getRepaidByHouseholds(),
                bal.getWrittenOff(), bank.getHouseholdStage(),
                bank.getHomeMortgageBook(), bank.getInsuredHomeMortgageBook(), homes.cohortLoans(true) + homes.cohortLoans(false),
                bank.getHomeLent(), bank.getHomeRepaid(), bank.getHomeInterest(), bank.getHomeWrittenOff(), homes.insuranceClaimed(),
                homes.closedHomes(1 + HomeMarket.Kind.DEFAULT.ordinal()));
    }
}
