package ham.citybuildersim;

import ham.citybuildersim.HousingInventory.Key;
import ham.citybuildersim.HousingInventory.Owner;
import ham.citybuildersim.Household.HomeKey;
import ham.citybuildersim.Household.HomePosition;
import ham.citybuildersim.HouseholdBalance.HomeFlow;
import ham.citybuildersim.sectors.RealEstate;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.TreeSet;

/**
 * The market for the homes households own (HO1): what Real Estate and the sellers who must sell (an estate, a leaver, a
 * defaulter) list each month, at what price, to whom it closes, and who is paid what when it does. Every figure is an
 * aggregate by class (a recipe and its dwelling), seller cohort or common account: no home, loan, building or person has a row
 * here, so a thousand times the homes is a thousand times the money and the same rows.
 *
 * WHY: Real Estate stops being the only owner. A home that changes hands moves a title (HousingInventory), a position
 * (HouseholdBalance), a loan (the bank), a tax (the treasury) and a debt (Real Estate's mortgages) at once, and written
 * as five places that each do part of it, one of them is skipped the month a sale is refused halfway. So every sale, by
 * Real Estate or by a cohort, to a household or back to Real Estate, goes through ONE closing (close()) that checks
 * everything first and then moves each thing once, and the month's totals of what crossed are kept for the audit.
 * The household buyers' SEARCH is here too (householdBuyers, slice 4b2): each renting cell's households that want to own, who they
 * are (tenants of a class, or with no home), what each can borrow and pay (HomeLoan's regions of the cell) and which of the listed
 * homes they would take, shared among the cells in rounds (HomeLoan.allocate); the closing is the same one.
 */
public final class HomeMarket {

    /* ===================== the dials ===================== */

    /** The share of a recipe's repairs that is the building's, paid through the common fee: the roof, the lifts and the halls (game policy, 70/30 with the units' own). */
    public static final double COMMON_REPAIR = .3;
    /** How much of the lender's rate move the landlords' cap rate passes into a home's value (estimated). */
    public static final double PASS = .4;
    /** The least cap rate the lender's value is struck at: no home is worth more than 50 years of its net rent (estimated). */
    public static final double MIN_CAP = .02;
    /** How far the quote leans toward demand when the funded matches sought and the homes offered are fully apart (estimated). */
    public static final double EPS = .5;
    /** The months the quote takes to close its gap to what it leans toward: it is sticky (estimated, resale clearing is slow). */
    public static final double QUOTE_LAG = 12;
    /** The share of its stock of a class Real Estate lists in a month, at the full gap (estimated). */
    public static final double SELL_PACE = .004;
    /** The quote's gap over the lender's value at which Real Estate lists at the full pace (estimated). */
    public static final double SELL_GAP = .1;
    /** What a cohort's asking price falls by a month it has been listed, of the quote (estimated). */
    public static final double COHORT_CUT = .01;
    /** The least a cohort asks, of the quote, however long it has waited (estimated). */
    public static final double COHORT_FLOOR = .8;
    /** The months of its operating outgoings Real Estate keeps before it spends its cash on a cohort's homes (estimated). */
    public static final double SPARE_MONTHS = 3;
    /** The share of the homes in arrears that default in a month: a ninth, three months to the lender's sale (estimated). */
    public static final double DEFAULT_RATE = 1.0 / 9;
    /** The share of each amount an owner owes on a home (the loan's arrears, fees, tax and upkeep) that the next month's bill adds to be paid down: 8% a month (estimated). */
    public static final double CURE = .08;
    /** The months the homes behind take to reach the share of the homes whose bill went unpaid: arrears are three consecutive months unpaid (the lender's definition, estimated). */
    public static final double ARREARS_MONTHS = 3;
    /** The most offers a group of buyers weighs in a month: a household looks at about a dozen homes (estimated). */
    public static final int MAX_CONSIDERED = 12;
    /** The share of a young working cell's households (18 to 34) that want to own their home, the brief's figure (estimated). */
    public static final double WANT_YOUNG = .36;
    /** The share of an established working cell's households (35 to 69) that want to own their home (estimated). */
    public static final double WANT_ESTABLISHED = .68;
    /** The share of a retired cell's households that want to own their home (estimated). */
    public static final double WANT_RETIRED = .80;
    /** The share of the gap between the homes a cell wants to own and the ones it owns that its households try to buy in a year: a third (estimated). */
    public static final double BUY_PACE = 1.0 / 3;

    /** The slack, relative to the figure, that a sum of products may differ from the stock before a closing calls it more than there is. */
    private static final double DUST = 1e-9;

    /* ===================== the names ===================== */

    /** Who is selling: the three cohorts that must sell (a home is Real Estate's to list by its own pace, so it is no cohort). */
    public enum Kind { ESTATE, OUTBOUND, DEFAULT }

    /** The month's flows by name: money lines unless the name starts with "homes" (a count). */
    public static final String CLOSING_TAX_PAID = "closing tax", PREMIUMS = "premiums", LOANS_ADVANCED = "loans advanced",
            DOWN_PAYMENTS = "down payments", PROCEEDS_REAL_ESTATE = "Real Estate's proceeds", DEBT_PREPAID = "debt prepaid",
            GAIN_REAL_ESTATE = "Real Estate's gain", GAIN_COHORTS = "cohorts' gain", CLAIM_TAX = "claim: tax",
            CLAIM_PRINCIPAL = "claim: principal", CLAIM_INTEREST = "claim: interest", CLAIM_FEES = "claim: fees",
            CLAIM_COSTS = "claim: costs", LOSS_INSURED = "loss insured", LOSS_UNINSURED = "loss uninsured",
            LOSS_OTHER = "loss other", NET_HEIRS = "net to heirs", NET_OUTBOUND = "net out of the city",
            NET_DEFAULTED = "net to the defaulted", BOUGHT_VALUE = "Real Estate's purchases", BOUGHT_HOMES = "homes bought";
    private static final String[] SELLERS = {"Real Estate", "estate", "outbound", "default"};

    /** One class's saved figures and the charges struck for it: public fields so Gson saves them as they stand. */
    public static final class ClassRow {
        public int recipe;
        public String dwelling;
        /** The ordinary price per home, last trade's price and the month's trade (a count and a value), and the months since a trade. */
        public double quote, lastTrade, tradeQuantity, tradeValue;
        public int stale;
        /** What Real Estate listed this month, vacant and with a tenant. */
        public double listedVacant, listedOccupied;
        /** The charges per home struck at the month's end for the next settlement. */
        public double tax, fee, ownerCost, heat;
        transient double monthHomes, monthValue, wanted, offered;
        public ClassRow() { }
        Key key() { return new Key(recipe, dwelling); }
        ClassRow copy() {
            ClassRow c = new ClassRow();
            c.recipe = recipe; c.dwelling = dwelling; c.quote = quote; c.lastTrade = lastTrade; c.tradeQuantity = tradeQuantity;
            c.tradeValue = tradeValue; c.stale = stale; c.listedVacant = listedVacant; c.listedOccupied = listedOccupied;
            c.tax = tax; c.fee = fee; c.ownerCost = ownerCost; c.heat = heat;
            return c;
        }
    }

    /** Homes that must be sold, summed by kind, source cell, class and whether the loan is insured: the position's fields as totals, and the months waited. */
    public static final class Cohort {
        public Kind kind;
        public String cell;
        public int recipe;
        public String dwelling;
        public boolean insured;
        public double homes, basis, balance, rateWeight, monthsWeight, owedLoan, owedFee, owedTax, owedCost;
        public int age;
        public Cohort() { }
        Key key() { return new Key(recipe, dwelling); }
        Owner owner() { return kind == Kind.ESTATE ? Owner.ESTATE : Owner.OUTBOUND; }
        Cohort copy() {
            Cohort c = new Cohort();
            c.kind = kind; c.cell = cell; c.recipe = recipe; c.dwelling = dwelling; c.insured = insured; c.age = age;
            c.homes = homes; c.basis = basis; c.balance = balance; c.rateWeight = rateWeight; c.monthsWeight = monthsWeight;
            c.owedLoan = owedLoan; c.owedFee = owedFee; c.owedTax = owedTax; c.owedCost = owedCost;
            return c;
        }
        /** Every total times f: the share of the row that a sale takes is f, what stays is 1 - f. */
        void scale(double f) {
            homes *= f; basis *= f; balance *= f; rateWeight *= f; monthsWeight *= f;
            owedLoan *= f; owedFee *= f; owedTax *= f; owedCost *= f;
        }
        void money(double s) {
            basis *= s; balance *= s; rateWeight *= s; monthsWeight *= s; owedLoan *= s; owedFee *= s; owedTax *= s; owedCost *= s;
        }
    }

    private record CohortKey(Kind kind, String cell, int recipe, String dwelling, boolean insured) { }

    /**
     * One common recipe's account: the share of the recipe's weight the non-Real-Estate titles hold, the cash it holds, what it
     * still owes Real Estate (callDue), and the month's due, fees received, paid to Real Estate and drawn from the parking pool.
     */
    public static final class Account {
        public int recipe;
        public double share, cash, callDue, due, received, paid, drawn;
        public Account() { }
        Account copy() {
            Account a = new Account();
            a.recipe = recipe; a.share = share; a.cash = cash; a.callDue = callDue; a.due = due; a.received = received;
            a.paid = paid; a.drawn = drawn;
            return a;
        }
    }

    /** What a home of a class costs its owner a month: the tax, the common fee, the private costs and the heat counted in GDS. */
    public record Charge(double tax, double fee, double ownerCost, double heat) { }

    /** The saved state: every figure the model keeps, nothing per home, building, mortgage or person. */
    public static final class Snapshot {
        public List<ClassRow> classes = new ArrayList<>();
        public List<Cohort> cohorts = new ArrayList<>();
        public List<Account> accounts = new ArrayList<>();
        public Map<String, Double> flows = new TreeMap<>();
        public boolean struck;
    }

    /** A class's facts for the month, struck from the economy and the inventory: nothing here is saved. */
    static final class Info {
        Key key;
        BuildingsTemplate t;
        HousingInventory.Stock stock;
        EconomyManager.CarryParts p;
        double phi, w, capital, ask, full;
        boolean common;
        double opCarry() { return (1 - phi) * w * p.total(); }
        double book() { return (1 - phi) * w * full; }
        double capacityPerHome() { return stock.dwelling().capacity() * (double) t.getCapacity() / stock.recipe().capacity(); }
    }

    /** A home for sale this month: whose it is (null: Real Estate's), which class, with a tenant or vacant, how many are left and the price. */
    static final class Listing {
        final Cohort cohort;
        final Key key;
        final boolean occupied;
        double left;
        final double price;
        Listing(Cohort cohort, Key key, boolean occupied, double left, double price) {
            this.cohort = cohort; this.key = key; this.occupied = occupied; this.left = left; this.price = price;
        }
    }

    /** What the household buyers ask for: so many homes of a listing (an index into the month's listings) for a cell at a down payment tier. */
    record Purchase(int listing, String cell, int tier, double quantity) { }

    /** What one closing moved; homes 0 is a refusal that changed nothing. */
    public record Closed(double homes, double value, double loan, double premium, double tax, double down, double released, double prepaid) {
        static final Closed NONE = new Closed(0, 0, 0, 0, 0, 0, 0, 0);
    }

    /* ===================== the state ===================== */

    private final Map<Key, ClassRow> classes = new LinkedHashMap<>();
    private final Map<CohortKey, Cohort> cohorts = new LinkedHashMap<>();
    private final Map<Integer, Account> accounts = new TreeMap<>();
    private Map<String, Double> flows = new TreeMap<>();
    private boolean struck;
    /** Whether the households buy: off, the market still strikes its charges and runs its cohorts but no household closes (a fixture about something else, as ParkingCheck's; not saved). */
    private boolean householdBuying = startsBuying;
    /** Whether a market made now starts with the households buying: a harness whose village must see no owner in its first months sets it false while the village is built and restores it (the game never does; not saved). */
    static boolean startsBuying = true;

    /** Sets whether the households buy homes (default true). */
    void setHouseholdBuying(boolean on) { householdBuying = on; }

    /* ===================== the reads ===================== */

    public ClassRow classRow(Key key) { ClassRow r = classes.get(key); return r == null ? null : r.copy(); }
    public double quote(Key key) { ClassRow r = classes.get(key); return r == null ? 0 : r.quote; }
    public List<Cohort> cohorts() { List<Cohort> out = new ArrayList<>(); for (Cohort c : cohorts.values()) out.add(c.copy()); return out; }
    public Account account(int recipe) { Account a = accounts.get(recipe); return a == null ? null : a.copy(); }
    public List<Account> accounts() { List<Account> out = new ArrayList<>(); for (Account a : accounts.values()) out.add(a.copy()); return out; }
    /** What the common accounts hold: money on deposit that is nobody's till, for the audit's pools. */
    public double accountCash() { double s = 0; for (Account a : accounts.values()) s += a.cash; return s; }
    public Charge charge(Key key) { ClassRow r = classes.get(key); return r == null ? new Charge(0, 0, 0, 0) : new Charge(r.tax, r.fee, r.ownerCost, r.heat); }
    /** The month's flow by name (the constants above, "homes <seller>" and "value <seller>"): 0 for a line nothing crossed. */
    public double flow(String name) { return flows.getOrDefault(name, 0.0); }
    public Map<String, Double> flows() { return new TreeMap<>(flows); }
    /** Homes closed this month by a seller (0 Real Estate, 1 estate, 2 outbound, 3 default), and their value. */
    public double closedHomes(int seller) { return flow("homes " + SELLERS[seller]); }
    public double closedValue(int seller) { return flow("value " + SELLERS[seller]); }
    /** What crossed to the treasury this month: the closing tax, the premiums and a forced sale's tax. */
    public double paidToTreasury() { return flow(CLOSING_TAX_PAID) + flow(PREMIUMS) + flow(CLAIM_TAX); }
    /** What the treasury paid the bank for insured losses. */
    public double insuranceClaimed() { return flow(LOSS_INSURED); }
    /** What left the city with an outbound or abroad-defaulted seller. */
    public double leftTheCity() { return flow(NET_OUTBOUND); }

    /**
     * What the bank paid the common accounts on their deposits this month (HO1, as Parking.creditInterest() does the parking pools'): shared
     * pro rata to their cash, into their cash. Nothing for no interest or no cash; the caller's base includes the accounts' cash.
     */
    public void creditInterest(double interest) {
        double total = accountCash();
        if (!(interest > 0) || !(total > 0) || !Double.isFinite(interest)) return;
        for (Account a : accounts.values()) a.cash += interest * a.cash / total;
    }

    private void add(String name, double amount) {
        if (amount != 0) flows.merge(name, amount, Double::sum);
    }

    private static int sellerOf(Cohort c) { return c == null ? 0 : 1 + c.kind.ordinal(); }

    /* ===================== the class facts ===================== */

    /** The rate a closing is struck at: the bank's rate for a home mortgage at the policy rate, insured or not. */
    public double rate(Game game, boolean insured) {
        return game.getBank().homeMortgageRate(game.getDebtManager().getPolicyRate(), insured);
    }

    /** The move in the insured rate from its neutral value: what the cap rate passes (PASS) into a home's lender value. */
    private double rateMove(Game game) {
        Bank bank = game.getBank();
        return bank.homeMortgageRate(game.getDebtManager().getPolicyRate(), true)
                - bank.homeMortgageRate(game.getDebtManager().neutralRate(), true);
    }

    Map<Key, Info> infos(Game game) {
        BuildingManager bm = game.getBuildingManager();
        EconomyManager em = game.getEconomyManager();
        Map<Key, HousingMarket.ClassState> states = new HashMap<>();
        for (HousingMarket.ClassState c : game.getSectors().realEstate().housingMarket().classes()) states.put(c.key(), c);
        Map<Integer, EconomyManager.CarryParts> parts = new HashMap<>();
        Map<Integer, double[]> phis = new HashMap<>();       // phi, structure + land
        Map<Key, Info> out = new LinkedHashMap<>();
        for (HousingInventory.Stock s : bm.getHousingInventory().stock()) {
            int id = s.key().recipe();
            BuildingsTemplate t = bm.getTemplate(id);
            if (t == null || s.recipe().costWeight() <= 0) continue;
            EconomyManager.CarryParts p = parts.computeIfAbsent(id, k -> em.housingCarryParts(t));
            double[] ph = phis.computeIfAbsent(id, k -> {
                double structure = Math.max(0, em.housingStructureValue(t)), land = Math.max(0, em.housingLandValue(t));
                HousingForms.Form f = HousingForms.of(id);
                double phi = f == null || !(s.structures() > 0) ? 0 : Parking.capital(f, structure, land).phi();
                return new double[] {phi, structure + land};
            });
            Info i = new Info();
            i.key = s.key(); i.t = t; i.stock = s; i.p = p; i.phi = ph[0]; i.full = ph[1];
            i.w = s.dwelling().costWeight() / s.recipe().costWeight();
            i.common = s.recipe().mix().stream().mapToInt(HousingRecipe.Dwelling::count).sum() > 1;
            HousingMarket.ClassState st = states.get(s.key());
            i.capital = st != null ? st.capital : (1 - i.phi) * i.w * i.full;
            i.ask = st != null ? st.ask : i.capital * RealEstate.LANDLORD_YIELD / 12;
            out.put(s.key(), i);
        }
        return out;
    }

    private ClassRow row(Info i) {
        return classes.computeIfAbsent(i.key, k -> {
            ClassRow r = new ClassRow();
            r.recipe = k.recipe(); r.dwelling = k.dwelling(); r.quote = i.capital;
            return r;
        });
    }

    /* ===================== the unit charges ===================== */

    /** The base of a home's common fee, a month: its weight's share of the building's budget, the roof's share of the repairs and the staff, power and water. */
    private static double baseFee(Info i) {
        return (1 - i.phi) * i.w * (COMMON_REPAIR * i.p.repairs() + i.p.payroll() + i.p.power() + i.p.water());
    }

    /** The owners' weight on a recipe, in structures: the homes the others hold times each home's share of one structure, whoever the other is. */
    private double ownersWeight(HousingInventory inv, int recipe) {
        double weight = 0;
        for (HousingInventory.Stock s : inv.stock()) {
            if (s.key().recipe() != recipe || s.recipe().costWeight() <= 0) continue;
            double w = s.dwelling().costWeight() / s.recipe().costWeight();
            for (Owner o : Owner.values()) if (o != Owner.REAL_ESTATE) weight += inv.owned(s.key(), o) * w;
        }
        return weight;
    }

    /**
     * The share of a COMMON recipe (more than one home to a structure) the non-Real-Estate titles hold, by fixed weights, Real
     * Estate's unsold homes in the denominator: 0 for a freehold recipe, a recipe with no structure, or no owner.
     */
    public double commonShare(Game game, int recipe) {
        HousingInventory inv = game.getBuildingManager().getHousingInventory();
        double structures = 0;
        boolean common = false;
        for (HousingInventory.Stock s : inv.stock()) if (s.key().recipe() == recipe) {
            structures = s.structures();
            common = s.recipe().mix().stream().mapToInt(HousingRecipe.Dwelling::count).sum() > 1;
        }
        return common && structures > 0 ? Math.min(1, ownersWeight(inv, recipe) / structures) : 0;
    }

    /**
     * The share of a residential template's finished homes (their whole capital, structure and land) that Real Estate no longer owns:
     * (1 - phi) x the non-Real-Estate titles' weight over the structures' whole weight, read live off the inventory (the spec's "homes
     * held elsewhere"; EconomyManager.setHomesHeldElsewhere). The parking facility stays on Real Estate's roll, so phi stays with it.
     * 0 for a template that is no home, has no structure, or has no other owner.
     */
    public double heldElsewhere(Game game, BuildingsTemplate t) {
        if (t == null || t.getHousingRecipe() == null) return 0;
        BuildingManager bm = game.getBuildingManager();
        HousingInventory inv = bm.getHousingInventory();
        double structures = 0;
        for (HousingInventory.Stock s : inv.stock()) if (s.key().recipe() == t.getId()) { structures = s.structures(); break; }
        if (!(structures > 0)) return 0;
        double weight = ownersWeight(inv, t.getId());
        if (!(weight > 0)) return 0;
        EconomyManager em = game.getEconomyManager();
        double structure = Math.max(0, em.housingStructureValue(t)), land = Math.max(0, em.housingLandValue(t));
        HousingForms.Form f = HousingForms.of(t.getId());
        double phi = f == null ? 0 : Parking.capital(f, structure, land).phi();
        return Math.max(0, Math.min(1, (1 - phi) * weight / structures));
    }

    /** What the owners of a recipe owe the common account this month for the homes' common budget: s x the budget. */
    private double dueOf(Map<Key, Info> infos, HousingInventory inv, int recipe) {
        double due = 0;
        for (Info i : infos.values()) if (i.key.recipe() == recipe && i.common)
            for (Owner o : Owner.values()) if (o != Owner.REAL_ESTATE) due += inv.owned(i.key, o) * baseFee(i);
        return due;
    }

    /** What the account asks its owners for this month: its due and what it still owes, less its cash and the parking surplus, never less than nothing. */
    private double billed(Game game, int recipe, double due) {
        Account a = accounts.get(recipe);
        Parking.Pool pool = game.getSectors().realEstate().parking().pool(recipe);
        double cash = (a == null ? 0 : a.cash) + (pool == null ? 0 : pool.commonCash());
        return Math.max(0, due + (a == null ? 0 : a.callDue) - cash);
    }

    /**
     * The charges per home of each class for the next settlement. tax: the (1 - phi) w share of the template's property tax, which
     * the treasury is paid by the title itself. A freehold home pays no fee, all its other costs privately and its power as heat;
     * a common home's fee is the common budget's per-home part, moved by the call (billed()) shared by the owners' weights, its
     * private costs the units' own share of the repairs, and its heat nothing (it is inside the fee).
     */
    public Map<Key, Charge> unitCharges(Game game) {
        HousingInventory inv = game.getBuildingManager().getHousingInventory();
        Map<Key, Info> infos = infos(game);
        Map<Integer, Double> due = new HashMap<>(), weight = new HashMap<>();
        for (Info i : infos.values()) if (i.common && !due.containsKey(i.key.recipe())) {
            due.put(i.key.recipe(), dueOf(infos, inv, i.key.recipe()));
            weight.put(i.key.recipe(), ownersWeight(inv, i.key.recipe()));
        }
        Map<Key, Charge> out = new LinkedHashMap<>();
        for (Info i : infos.values()) {
            double tax = (1 - i.phi) * i.w * i.p.tax();
            if (!i.common) {
                double cost = (1 - i.phi) * i.w * (i.p.repairs() + i.p.payroll() + i.p.power() + i.p.water());
                out.put(i.key, new Charge(tax, 0, cost, (1 - i.phi) * i.w * i.p.power()));
                continue;
            }
            double fee = baseFee(i), w = weight.get(i.key.recipe());
            if (w > 0) fee += (billed(game, i.key.recipe(), due.get(i.key.recipe())) - due.get(i.key.recipe())) * i.w / w;
            out.put(i.key, new Charge(tax, fee, (1 - i.phi) * i.w * (1 - COMMON_REPAIR) * i.p.repairs(), 0));
        }
        return out;
    }

    /** Strikes the charges into the class rows: step h of the month. */
    void strikeCharges(Game game) {
        Map<Key, Info> infos = infos(game);
        for (Map.Entry<Key, Charge> e : unitCharges(game).entrySet()) {
            ClassRow r = row(infos.get(e.getKey()));
            r.tax = e.getValue().tax(); r.fee = e.getValue().fee(); r.ownerCost = e.getValue().ownerCost(); r.heat = e.getValue().heat();
        }
        struck = true;
    }

    /* ===================== the common accounts ===================== */

    private Account account(int recipe, boolean create) {
        Account a = accounts.get(recipe);
        if (a == null && create) { a = new Account(); a.recipe = recipe; accounts.put(recipe, a); }
        return a;
    }

    /**
     * Sets a common recipe's account share and the parking facility's common share to what the titles now hold, up or down. Called
     * at every closing of the recipe: with no owner and no account there is nothing to set (no account is made for none).
     */
    void refreshShare(Game game, int recipe) {
        double s = commonShare(game, recipe);
        Account a = account(recipe, s > 0);
        if (a != null) a.share = s;
        Parking par = game.getSectors().realEstate().parking();
        if (par.pool(recipe) != null && (s > 0 || a != null)) par.setCommonShare(recipe, s);
    }

    /**
     * The common accounts' settlement, once a month at the household settlement: each account takes the fees its owners paid
     * (fees, by recipe), owes Real Estate its due (s x the homes' common budget) and what it still owed, pays it at cost (markup
     * 0) from the parking pool's common cash FIRST (the pool's cash stays its own, only what pays the due is drawn) and then its own
     * cash, and what it cannot pay stays owed (callDue) and is billed to the owners with the next fees. Returns what Real Estate
     * was paid. The caller has taken the fees off the owners.
     */
    public double settleCommon(Game game, Map<Integer, Double> fees) {
        HousingInventory inv = game.getBuildingManager().getHousingInventory();
        RealEstate re = game.getSectors().realEstate();
        Map<Key, Info> infos = infos(game);
        TreeSet<Integer> recipes = new TreeSet<>(accounts.keySet());
        for (Info i : infos.values()) if (i.common && ownersWeight(inv, i.key.recipe()) > 0) recipes.add(i.key.recipe());
        if (fees != null) recipes.addAll(fees.keySet());
        double paidTotal = 0;
        for (int r : recipes) {
            boolean common = infos.values().stream().anyMatch(i -> i.key.recipe() == r && i.common);
            if (!common && !accounts.containsKey(r)) continue;
            Account a = account(r, true);
            a.received = fees == null ? 0 : fees.getOrDefault(r, 0.0);
            a.due = common ? dueOf(infos, inv, r) : 0;
            a.share = common ? commonShare(game, r) : 0;
            a.cash += a.received;
            double owe = a.due + a.callDue;
            a.drawn = re.parking().pool(r) == null ? 0 : re.parking().drawCommon(r, owe);
            owe -= a.drawn;
            double fromCash = Math.min(a.cash, owe);
            a.cash -= fromCash;
            owe -= fromCash;
            a.callDue = owe;
            a.paid = a.drawn + fromCash;
            re.parkingRecovered(a.paid);
            paidTotal += a.paid;
        }
        return paidTotal;
    }

    /* ===================== the lender's value, the quote and the listing pace ===================== */

    /** The rent a class asks when it is in balance: the landlords' yield on its capital, or what it must ask to carry itself and clear the builders' margin if that is more (HousingMarket's anchor and its unbuilt quote's floor). */
    static double normalAsk(Info i) {
        return Math.max(i.capital * RealEstate.LANDLORD_YIELD / 12, i.opCarry() * (1 + RealEstate.BUILD_MARGIN));
    }

    /**
     * The cap rate a class's lender value is struck at: the yield its NORMAL net rent makes on its capital (never under MIN_CAP), plus
     * PASS of the lender's rate move from neutral, and never under MIN_CAP in all. So V_L is the home's capital at the normal ask, full
     * occupancy and the neutral rate, however heavy its carry: a carry heavier than the yield does not make every home worth 50 years of
     * a rent that is not paid.
     */
    private double capRate(Game game, Info i) {
        double base = i.capital > 0 ? 12 * (normalAsk(i) - i.opCarry()) / i.capital : 0;
        return Math.max(MIN_CAP, Math.max(MIN_CAP, base) + PASS * rateMove(game));
    }

    private double vL(Game game, Info i) {
        HousingInventory inv = game.getBuildingManager().getHousingInventory();
        double owned = inv.owned(i.key, Owner.REAL_ESTATE);
        double occupancy = owned > 0 ? inv.occupied(i.key, Owner.REAL_ESTATE) / owned : 1;
        double noi = i.ask * occupancy - i.opCarry();
        return noi > 0 ? 12 * noi / capRate(game, i) : 0;
    }

    /** What a landlord who must borrow at the lender's rate would pay for one home of the class: 12 x NOI / cap rate, 0 where the home earns nothing. */
    public double vL(Game game, Key key) {
        Info i = infos(game).get(key);
        return i == null ? 0 : vL(game, i);
    }

    /** The cap rate (MIN_CAP at the least) V_L is struck at. */
    public double capRate(Game game, Key key) {
        Info i = infos(game).get(key);
        return i == null ? 0 : capRate(game, i);
    }

    /** The share of its stock of a class Real Estate lists in a month: nothing at or under V_L, the whole SELL_PACE at SELL_GAP over it. */
    static double pace(double quote, double vL) {
        if (!(quote > vL)) return 0;
        if (!(vL > 0)) return 1;
        return Math.min(1, (quote / vL - 1) / SELL_GAP);
    }

    /** Real Estate's cash above SPARE_MONTHS of what its own homes cost to operate. */
    double spareCash(Game game, Map<Key, Info> infos) {
        HousingInventory inv = game.getBuildingManager().getHousingInventory();
        double outgoings = 0;
        for (Info i : infos.values()) outgoings += inv.owned(i.key, Owner.REAL_ESTATE) * i.opCarry();
        RealEstate re = game.getSectors().realEstate();
        return Math.max(0, game.getEconomyManager().getSectorCash(re.key()) - SPARE_MONTHS * outgoings);
    }

    /** What the sale of homes releases of Real Estate's mortgages: the sold places' share of its debt by places, no more than its mortgages owe. */
    private double released(Game game, Info i, double homes) {
        RealEstate re = game.getSectors().realEstate();
        BusinessDebtManager lender = game.getEconomyManager().getBusinessDebtManager();
        double cap0 = re.getOwnedHousingCapacity();
        if (!(cap0 > 0)) return 0;
        return Math.min(lender.getMortgagePrincipal(re.key()), lender.getPrincipal(re.key()) * Math.min(1, homes * i.capacityPerHome() / cap0));
    }

    /**
     * The most homes of a class Real Estate can sell at a price: the sale must repay the mortgages it releases, from its proceeds
     * and its spare cash, so a home that releases more debt than it fetches costs the gap out of the spare cash.
     */
    double maxRealEstateSale(Game game, Map<Key, Info> infos, Key key, double price, double spare) {
        Info i = infos.get(key);
        if (i == null || !(price > 0)) return 0;
        double gap = released(game, i, 1) - price;
        return gap > 0 ? spare / gap : Double.POSITIVE_INFINITY;
    }

    /* ===================== the cohorts ===================== */

    /** Takes in the homes the month's estates, leavers and defaults left (HouseholdBalance's captures): step a. */
    void intake(Game game, HouseholdBalance balance) {
        takeIn(game, balance.takeHomesToEstate(), Kind.ESTATE);
        takeIn(game, balance.takeHomesOutbound(), Kind.OUTBOUND);
        takeIn(game, balance.takeDefaults(DEFAULT_RATE), Kind.DEFAULT);
    }

    /**
     * Makes the flows' homes a cohort of the kind (coalesced by kind, source cell, class and insurance: a row is never made for a
     * count) and moves their titles from the households to the estate or the outbound owner, vacated. A title the inventory does not
     * hold is not made up: the cohort takes the homes it can and the position's other fields in their share.
     */
    void takeIn(Game game, List<HomeFlow> in, Kind kind) {
        HousingInventory inv = game.getBuildingManager().getHousingInventory();
        for (HomeFlow f : in) {
            HomePosition p = f.total();
            if (p == null || !(p.homes > 0)) continue;
            Key key = new Key(f.key().recipe(), f.key().dwelling());
            double homes = Math.min(p.homes, inv.owned(key, Owner.HOUSEHOLD));
            if (!(homes > 0)) continue;
            double share = homes / p.homes;
            Owner to = kind == Kind.ESTATE ? Owner.ESTATE : Owner.OUTBOUND;
            inv.occupy(key, Owner.HOUSEHOLD, Math.max(0, inv.occupied(key, Owner.HOUSEHOLD) - homes));
            // ...and what the holding can give up vacant: a title is never moved past its own rounding (the transfer refuses it, and a month that threw here was lost whole)
            homes = Math.min(homes, inv.vacant(key, Owner.HOUSEHOLD));
            if (!(homes > 0)) continue;
            share = homes / p.homes;
            inv.transfer(key, Owner.HOUSEHOLD, to, homes, 0);
            String cell = kind == Kind.OUTBOUND ? null : f.cell();
            Cohort c = cohorts.computeIfAbsent(new CohortKey(kind, cell, key.recipe(), key.dwelling(), f.key().insured()), k -> {
                Cohort n = new Cohort();
                n.kind = kind; n.cell = cell; n.recipe = key.recipe(); n.dwelling = key.dwelling(); n.insured = f.key().insured();
                return n;
            });
            c.homes += homes; c.basis += p.basis * share; c.balance += p.balance * share; c.rateWeight += p.rateWeight * share;
            c.monthsWeight += p.monthsWeight * share; c.owedLoan += p.owedLoan * share; c.owedFee += p.owedFee * share;
            c.owedTax += p.owedTax * share; c.owedCost += p.owedCost * share;
            refreshShare(game, key.recipe());
        }
    }

    /** Each cohort owes a month more: the interest on its balance, and the charges on its homes, all of it owed to be paid from the sale; and is a month older. Step b. */
    void accrue() {
        for (Cohort c : cohorts.values()) {
            ClassRow r = classes.get(c.key());
            c.owedLoan += c.rateWeight / 12;
            if (r != null) {
                c.owedTax += r.tax * c.homes;
                c.owedFee += r.fee * c.homes;
                c.owedCost += r.ownerCost * c.homes;
            }
            c.age++;
        }
    }

    /* ===================== the closing ===================== */

    /**
     * ONE closing, for every sale: homes of a listing, sold to a household cell at a down payment tier (buyerCell, tier) or, for a
     * cohort's listing, bought by Real Estate (buyerCell null). Everything is checked first and a refusal (0 homes) has changed
     * nothing. Then, once each: the title (and occupancy: a tenant keeps the home it buys); for a household the position and the
     * cash from savings (down payment and closing tax), the loan with its premium financed (the bank lends it, the treasury is
     * paid the premium and the tax) and the seller paid the price; Real Estate as the seller prepays the sold homes' share of its
     * mortgages from the proceeds, tells its books (homesSold) and records the gain; a cohort as the seller pays its claims from
     * the proceeds in priority (tax, loan, fees, costs), a shortfall on the loan going to the treasury if insured and to the bank's
     * loss if not, and the net to the heirs, out of the city, or the defaulted cell.
     */
    Closed close(Game game, Listing l, double q, String buyerCell, int tier) {
        if (l == null || !(q > 0) || !Double.isFinite(q) || !(l.price > 0)) return Closed.NONE;
        boolean reBuys = buyerCell == null;
        if (reBuys && l.cohort == null) return Closed.NONE;                       // no bid on its own listing
        if (!reBuys && (tier < 0 || tier >= HomeLoan.DOWN_TIERS.length)) return Closed.NONE;
        EconomyManager em = game.getEconomyManager();
        HousingInventory inv = game.getBuildingManager().getHousingInventory();
        RealEstate re = game.getSectors().realEstate();
        Map<Key, Info> infos = infos(game);
        Info info = infos.get(l.key);
        if (info == null) return Closed.NONE;
        Owner from = l.cohort == null ? Owner.REAL_ESTATE : l.cohort.owner();
        double available = l.occupied ? inv.occupied(l.key, Owner.REAL_ESTATE) : inv.vacant(l.key, from);
        if (l.cohort != null) available = Math.min(available, l.cohort.homes);
        if (l.occupied && l.cohort != null) return Closed.NONE;
        if (q > available * (1 + DUST) + DUST || q > l.left * (1 + DUST) + DUST) return Closed.NONE;
        q = Math.min(q, available);
        double gross = l.price * q;
        double down = reBuys ? 0 : HomeLoan.DOWN_TIERS[tier];
        boolean insured = !reBuys && HomeLoan.insured(down);
        double base = gross * (1 - down), premium = reBuys ? 0 : HomeLoan.premiumRate(down, HomeLoan.AMORTIZATION_MONTHS) * base;
        double loan = base + premium, tax = reBuys ? 0 : HomeLoan.CLOSING_TAX * gross;
        double cash = reBuys ? 0 : down * gross + tax;
        double released = l.cohort == null ? released(game, info, q) : 0;
        Bank bank = game.getBank();
        HouseholdBalance balance = game.getHouseholdBalance();
        if (reBuys) {
            if (em.getSectorCash(re.key()) < gross) return Closed.NONE;
        } else {
            Household cell = balance.cellByKey(buyerCell);
            if (cell == null || !(cell.households() > 0)) return Closed.NONE;
            if (cash > cell.savings() * cell.households() * (1 + DUST)) return Closed.NONE;
            if (loan > bank.homeLendingRoom(insured) * (1 + DUST)) return Closed.NONE;
        }
        if (l.cohort == null && released > gross + spareCash(game, infos) + DUST * Math.max(1, gross)) return Closed.NONE;
        double rate = reBuys ? 0 : rate(game, insured);
        if (!reBuys) {
            HomePosition pos = new HomePosition();
            pos.homes = q; pos.basis = gross; pos.balance = loan; pos.rateWeight = rate * loan;
            pos.monthsWeight = HomeLoan.AMORTIZATION_MONTHS * loan;
            try {
                balance.addHomes(buyerCell, new HomeKey(l.key.recipe(), l.key.dwelling(), insured), pos, cash);
            } catch (IllegalArgumentException refused) {
                return Closed.NONE;
            }
        }
        double soldCapacity = inv.ownedCapacity(Owner.REAL_ESTATE, true);
        // the title, once
        if (reBuys) inv.transfer(l.key, from, Owner.REAL_ESTATE, q, 0);
        else if (l.occupied) inv.transfer(l.key, Owner.REAL_ESTATE, Owner.HOUSEHOLD, q, q);
        else {
            inv.transfer(l.key, from, Owner.HOUSEHOLD, q, 0);
            inv.occupy(l.key, Owner.HOUSEHOLD, inv.occupied(l.key, Owner.HOUSEHOLD) + q);
        }
        soldCapacity -= inv.ownedCapacity(Owner.REAL_ESTATE, true);
        // the money, once
        if (!reBuys) {
            bank.lendHomeMortgage(loan);
            game.receiveHomeMarketCash("Home closing tax", tax);
            game.receiveHomeMarketCash("Mortgage insurance premiums", premium);
            add(CLOSING_TAX_PAID, tax); add(PREMIUMS, premium); add(LOANS_ADVANCED, loan); add(DOWN_PAYMENTS, down * gross);
        } else {
            em.setSectorCash(re.key(), em.getSectorCash(re.key()) - gross);
            add(BOUGHT_VALUE, gross); add(BOUGHT_HOMES, q);
        }
        double prepaid = 0;
        if (l.cohort == null) {
            BusinessDebtManager lender = em.getBusinessDebtManager();
            double debtBefore = lender.getPrincipal(re.key());
            em.setSectorCash(re.key(), em.getSectorCash(re.key()) + gross);
            prepaid = em.prepayMortgagesFromCash(re.key(), released);
            re.homesSold(soldCapacity, debtBefore, lender.getPrincipal(re.key()));
            add(PROCEEDS_REAL_ESTATE, gross); add(DEBT_PREPAID, prepaid); add(GAIN_REAL_ESTATE, gross - q * info.book());
        } else {
            settleCohort(game, l.cohort, q, gross);
        }
        int seller = sellerOf(l.cohort);
        add("homes " + SELLERS[seller], q); add("value " + SELLERS[seller], gross);
        ClassRow r = row(info);
        r.monthHomes += q; r.monthValue += gross;
        l.left = Math.max(0, l.left - q);
        if (info.common) refreshShare(game, l.key.recipe());
        return new Closed(q, gross, reBuys ? 0 : loan, premium, tax, down * gross, released, prepaid);
    }

    /** A cohort's sale of q homes for gross: the claims on those homes' share of the row paid in priority from the proceeds, the shortfall on the loan, the net to its beneficiary. */
    private void settleCohort(Game game, Cohort c, double q, double gross) {
        double f = c.homes > 0 ? Math.min(1, q / c.homes) : 1;
        double tax = c.owedTax * f, interest = c.owedLoan * f, principal = c.balance * f, fees = c.owedFee * f, costs = c.owedCost * f;
        double left = gross;
        double payTax = Math.min(left, tax); left -= payTax;
        double payInterest = Math.min(left, interest); left -= payInterest;
        double payPrincipal = Math.min(left, principal); left -= payPrincipal;
        double payFees = Math.min(left, fees); left -= payFees;
        double payCosts = Math.min(left, costs); left -= payCosts;
        Bank bank = game.getBank();
        EconomyManager em = game.getEconomyManager();
        RealEstate re = game.getSectors().realEstate();
        game.receiveHomeMarketCash("Property tax on forced sales", payTax);
        bank.takeHomeMortgage(payPrincipal, payInterest);
        if (payFees > 0) account(c.recipe, true).cash += payFees;
        re.homeCostsRecovered(payCosts);                   // booked as upkeep sold, as the owners' own costs are (the audit counts it in transit)
        add(CLAIM_TAX, payTax); add(CLAIM_INTEREST, payInterest); add(CLAIM_PRINCIPAL, payPrincipal);
        add(CLAIM_FEES, payFees); add(CLAIM_COSTS, payCosts);
        double short1 = principal - payPrincipal;
        if (short1 > 0) {
            if (c.insured) {
                bank.receiveInsuranceClaim(game.treasuryPays(TreasuryLine.MORTGAGE_INSURANCE_CLAIMS, short1));
                add(LOSS_INSURED, short1);
            } else {
                bank.writeOffHomeMortgages(short1);
                add(LOSS_UNINSURED, short1);
            }
        }
        add(LOSS_OTHER, (interest - payInterest) + (tax - payTax) + (fees - payFees) + (costs - payCosts));
        add(GAIN_COHORTS, gross - c.basis * f);
        double net = left;
        HouseholdBalance balance = game.getHouseholdBalance();
        if (net > 0) {
            Household cell = c.cell == null ? null : balance.cellByKey(c.cell);
            if (c.kind == Kind.ESTATE && cell != null) { balance.receiveEstateCash(c.cell, net); add(NET_HEIRS, net); }
            else if (c.kind == Kind.DEFAULT && cell != null && cell.households() > 0) { balance.receiveCash(c.cell, net); add(NET_DEFAULTED, net); }
            else add(NET_OUTBOUND, net);
        }
        c.scale(1 - f);
        if (!(c.homes > DUST)) cohorts.values().removeIf(x -> x == c);
    }

    /* ===================== the month ===================== */

    /* ===================== the household buyers ===================== */

    /** A tenancy group of a searching cell: the class its households rent in (null: they have no home of their own) and how many of them look to buy this month. */
    record Group(Key tenancy, double seekers) { }

    /** A renting cell's search as the books read it: its demand row (the renters' own), its mean household, its cars per household and its groups. */
    record Search(String cell, HousingChoice.Demand demand, HomeLoan.Buyer buyer, double cars, List<Group> groups) { }

    /** The demand row of a cell's households as Game.clearTypedHousing builds it for the renters' clearing: the same size, children, stage and tier. */
    static HousingChoice.Demand demandOf(Household c, double count, double budget) {
        int size = c.shape() == null ? Math.max(1, (int) Math.ceil(c.headcount())) : c.shape().size();
        int children = c.shape() == null ? (int) Math.ceil(c.getDependants()) : c.isRetired() ? 0 : c.shape().dependants();
        return new HousingChoice.Demand(c.key(), count, size, children, c.isRetired(), c.tier() == null ? 0 : c.tier().ordinal(),
                c instanceof WorkingHousehold w && w.stage() == AdultStage.YOUNG, budget);
    }

    /**
     * The cells that look to buy this month, read from the books. Renting cells only: the working and the retired (not the students,
     * orphans, prisoners, owners of firms or the unemployed). A cell wants WANT_x of its households to own; the gap is what it wants less
     * the households that own (owners() of the cell); BUY_PACE / 12 of the gap seek a home this month, less the share shut out of credit
     * (a defaulter is one, and cannot borrow). They are split by where the cell's households live: by class of its current rental
     * leases (HousingMarket's), and the households with no lease apart (the unhoused), in the leases' shares of the cell (the leases may
     * be a month stale, and homes bought since still show in them: the groups are shares, not counts, of the renting households).
     *
     * ★ THE MEAN HOUSEHOLD (all per household of the cell, from this month's settlement): take-home is Household.disposable(); gross is that
     * grossed up by the row's own ratio of wages and pensions to its disposable (splitIncome shares both by the same weights; 1 when the
     * row has no books); ESSENTIALS are the food basket (subsistence) and every fixed bill the settlement took before the rent was paid
     * (fees, the account fee, the card's interest and minimum, the student loan: take-home less afterFixed less the rent, the renters' own
     * "actual fixed" of strikeHousingBudgets), so the cash test's own sum is what must be paid before housing; OTHER DEBT, which TDS
     * counts, is the card's minimum payment and the student loan's interest and instalment.
     */
    List<Search> searches(Game game) {
        HouseholdBalance balance = game.getHouseholdBalance();
        HousingMarket market = game.getSectors().realEstate().housingMarket();
        HouseholdAccounts accounts = game.getHouseholds();
        List<Search> out = new ArrayList<>();
        for (Household c : balance.cells()) {
            double want = c instanceof RetiredHousehold ? WANT_RETIRED
                    : c instanceof WorkingHousehold w ? (w.stage() == AdultStage.YOUNG ? WANT_YOUNG : WANT_ESTABLISHED) : -1;
            if (want < 0 || c.isEmpty()) continue;
            double h = c.households();
            double gap = Math.max(0, want * h - c.owners() * h);
            double seekers = BUY_PACE / 12 * gap * (1 - Math.min(1, Math.max(0, c.shutOut())));
            double takeHome = c.disposable();
            if (!(seekers > 0) || !(takeHome > 0) || !(c.savings() > 0)) continue;
            double net = accounts.getRowDisposable(c.row()), pay = accounts.getRowWages(c.row()) + accounts.getRowPensions(c.row());
            double gross = net > 0 && pay > net ? takeHome * pay / net : takeHome;
            double rent = market.active() ? market.rentFor(c.key(), h) : accounts.rentPerHousehold() * c.rentShare();
            double essentials = c.subsistence() + Math.max(0, takeHome - c.afterFixed() - rent);
            double otherDebt = c.minimumDue() + c.studentInterest() + c.studentRepaid();
            HomeLoan.Buyer buyer = new HomeLoan.Buyer(gross, takeHome, essentials, otherDebt, c.savings(), CellSpread.SAVINGS_SIGMA, HomeLoan.INCOME_SIGMA);
            Map<Key, Double> leased = new LinkedHashMap<>();
            double housed = 0;
            for (HousingChoice.Lease l : market.leases()) if (l.cell().equals(c.key()) || l.cell().startsWith(c.key() + "#")) {
                leased.merge(l.home(), l.households(), Double::sum);
                housed += l.households();
            }
            double total = Math.max(h, housed);
            List<Group> groups = new ArrayList<>();
            for (Map.Entry<Key, Double> e : leased.entrySet()) groups.add(new Group(e.getKey(), seekers * e.getValue() / total));
            if (total - housed > 0) groups.add(new Group(null, seekers * (total - housed) / total));
            out.add(new Search(c.key(), demandOf(c, h, Math.max(0, takeHome - essentials)), buyer, c.cars(), groups));
        }
        return out;
    }

    /** A class's door as a buyer weighs it: the dwelling's own figures, at the class's rental ask (the renters' own offer for it), `count` of them. */
    private static HousingChoice.Offer doorOf(Info i, double count) {
        HousingRecipe.Dwelling d = i.stock.dwelling();
        HousingForms.Form f = HousingForms.of(i.key.recipe());
        return new HousingChoice.Offer(i.key, count, d.capacity(), d.bedrooms(), d.area(), d.quality(),
                f == null ? 0 : f.garden(), f != null && f.stepFree(), i.ask, 0);
    }

    /** What a home of a class costs its owner a month: the struck charges, or the live ones before any were struck. */
    private Charge chargeOf(Key key, Map<Key, Charge> live) {
        ClassRow r = struck ? classes.get(key) : null;
        if (r != null) return new Charge(r.tax, r.fee, r.ownerCost, r.heat);
        Charge c = live.get(key);
        return c != null ? c : charge(key);
    }

    /** What a group can buy: per region of its cell, its share of the group and the offers it would take, best first, with the down payment tier each is bought at. */
    private static final class Plan {
        final List<Double> mass = new ArrayList<>();
        final List<int[]> choices = new ArrayList<>(), tiers = new ArrayList<>();
    }

    /**
     * What the kernel sees of the month's listings: listings of one class at one price and one occupancy are ONE offering (their carry is
     * the class's one), its supply their sum, so a month of many cohorts' listings is as few offers as it has prices. The allocation of an
     * offering is spread back over its listings pro rata (search()).
     */
    private static final class Offering {
        final Key key;
        final double price;
        final boolean occupied;
        boolean ownable;
        double supply;
        final List<Integer> listings = new ArrayList<>();
        HousingChoice.Offer door;
        Offering(Key key, double price, boolean occupied) { this.key = key; this.price = price; this.occupied = occupied; }
    }

    private record OfferingKey(Key key, double price, boolean occupied) { }

    private record Bought(int listing, String cell, int tier) { }

    /* The largest figures a search has met, for the harnesses to print (not saved, not part of the model): the requests of one search, and of one group the regions, the offers kept and the offers that were suitable. */
    int mostRequests, mostRegions, mostOffers, mostSuitable;

    /** The offers a group of a cell weighs: the suitable offerings it could ever afford, the best scored MAX_CONSIDERED of them and always the cheapest, each at its price and carry, and the regions of the cell's households that can afford them. */
    private Plan plan(Search s, int own, Offering[] offs, Map<Key, Info> infos, Map<Key, Charge> live, Parking parking, double rate) {
        List<Integer> eligible = new ArrayList<>();
        double[] score = new double[offs.length];
        HomeLoan.Offer[] priced = new HomeLoan.Offer[offs.length];
        int suitable = 0;
        for (int oi = 0; oi < offs.length; oi++) {
            Offering o = offs[oi];
            if (o.occupied && oi != own) continue;                            // a tenant's home is for its own tenants
            if (!HousingChoice.suitable(s.demand(), o.door, false)) continue;
            suitable++;
            Charge ch = chargeOf(o.key, live);
            double bays = parking.quote(o.key, infos.get(o.key).stock.dwelling(), s.cars(), 1);
            priced[oi] = new HomeLoan.Offer(o.price, new HomeLoan.Carry(ch.tax(), ch.fee(), ch.ownerCost(), ch.heat(), bays));
            if (!HomeLoan.reachable(s.buyer(), priced[oi], rate)) continue;   // no household of the group can afford it at any tier
            score[oi] = HousingChoice.score(s.demand(), o.door);
            eligible.add(oi);
        }
        // best score first; the same score (one class at two prices, or listed and tenanted): the cheaper, then the tenant's own home
        eligible.sort((a, b) -> {
            int c = Double.compare(score[b], score[a]);
            if (c == 0) c = Double.compare(offs[a].price, offs[b].price);
            if (c == 0) c = Boolean.compare(offs[b].occupied, offs[a].occupied);
            return c != 0 ? c : Integer.compare(a, b);
        });
        if (eligible.size() > MAX_CONSIDERED) {
            // the top MAX_CONSIDERED, the cheapest of all always among them: a household that refuses refuses because of its means, not because of the cap
            int cheapest = 0;
            for (int j = 1; j < eligible.size(); j++) if (offs[eligible.get(j)].price < offs[eligible.get(cheapest)].price) cheapest = j;
            List<Integer> kept = new ArrayList<>(eligible.subList(0, MAX_CONSIDERED));
            if (cheapest >= MAX_CONSIDERED) kept.set(MAX_CONSIDERED - 1, eligible.get(cheapest));
            eligible = kept;
        }
        List<HomeLoan.Offer> offers = new ArrayList<>();
        for (int oi : eligible) offers.add(priced[oi]);
        Plan plan = new Plan();
        for (HomeLoan.Region reg : HomeLoan.regions(s.buyer(), offers, rate)) {
            int k = 0;
            for (int t : reg.tier) if (t >= 0) k++;
            int[] choice = new int[k], tier = new int[k];
            int m = 0;
            for (int j = 0; j < eligible.size(); j++) if (reg.tier[j] >= 0) { choice[m] = eligible.get(j); tier[m++] = reg.tier[j]; }
            plan.mass.add(reg.mass); plan.choices.add(choice); plan.tiers.add(tier);
        }
        mostSuitable = Math.max(mostSuitable, suitable);
        mostOffers = Math.max(mostOffers, eligible.size());
        mostRegions = Math.max(mostRegions, plan.mass.size());
        return plan;
    }

    /**
     * The households' asks for the month's listings, from the searches given: listings of one class, price and occupancy are one offer
     * (Offering); per group of a cell (the groups that look at the same homes are one: a tenant group only differs by its own occupied
     * listing), the offers it weighs (plan(): at most MAX_CONSIDERED, none that no household of it can afford, always its cheapest) go to
     * HomeLoan.regions (the savings and income thresholds of every offer at its price and carry, struck at the uninsured contract rate:
     * the kernel takes one rate, and a household that qualifies at the dearer one qualifies at the insured rate its smaller down payment
     * gets) which cuts it into regions, each a request of the group's seekers x its mass for its offers in HousingChoice.score order,
     * shared among every cell's requests by HomeLoan.allocate over what each offer has left. A region buys an offer at the down payment
     * tier its savings reach, and what an offer gives is spread back over its listings by what each has left. Rows are merged by
     * listing, cell and tier, so the rows are the same for any number of households. What a request wanted and every offer it would take
     * ran out of is added to its first choice's class (ClassRow.wanted), so the quote can rise on funded demand that found no home; what
     * it got is added by closePurchases, as asked.
     */
    List<Purchase> search(Game game, List<Listing> listings, List<Search> searches) {
        int n = listings.size();
        if (n == 0 || searches.isEmpty()) return List.of();
        Map<Key, Info> infos = infos(game);
        Map<Key, Charge> live = struck ? Map.of() : unitCharges(game);
        double rate = rate(game, false);
        Parking parking = game.getSectors().realEstate().parking();
        List<Offering> offered = new ArrayList<>();
        Map<OfferingKey, Offering> byKey = new HashMap<>();
        for (int li = 0; li < n; li++) {
            Listing l = listings.get(li);
            Info i = infos.get(l.key);
            if (i == null || !(l.left > DUST) || !(l.price > 0)) continue;
            Offering o = byKey.computeIfAbsent(new OfferingKey(l.key, l.price, l.occupied), k -> {
                Offering made = new Offering(l.key, l.price, l.occupied);
                offered.add(made);
                return made;
            });
            o.listings.add(li);
            o.supply += l.left;
            o.ownable |= l.cohort == null && l.occupied;
        }
        Offering[] offs = offered.toArray(new Offering[0]);
        double[] supply = new double[offs.length];
        for (int oi = 0; oi < offs.length; oi++) {
            offs[oi].door = doorOf(infos.get(offs[oi].key), offs[oi].supply);
            supply[oi] = offs[oi].supply;
        }
        List<HomeLoan.Request> requests = new ArrayList<>();
        List<Plan> plans = new ArrayList<>();
        List<Integer> region = new ArrayList<>();
        List<String> cells = new ArrayList<>();
        for (Search s : searches) {
            // groups with the same own listing weigh the same homes: their seekers are one request per region
            Map<Integer, Double> seekers = new LinkedHashMap<>();
            for (Group g : s.groups()) {
                if (!(g.seekers() > 0)) continue;
                int own = -1;
                if (g.tenancy() != null) for (int oi = 0; oi < offs.length; oi++) if (offs[oi].ownable && offs[oi].key.equals(g.tenancy())) own = oi;
                seekers.merge(own, g.seekers(), Double::sum);
            }
            for (Map.Entry<Integer, Double> e : seekers.entrySet()) {
                Plan p = plan(s, e.getKey(), offs, infos, live, parking, rate);
                for (int m = 0; m < p.mass.size(); m++) {
                    requests.add(new HomeLoan.Request(e.getValue() * p.mass.get(m), p.choices.get(m)));
                    plans.add(p); region.add(m); cells.add(s.cell());
                }
            }
        }
        mostRequests = Math.max(mostRequests, requests.size());
        double[][] got = HomeLoan.allocate(requests, supply);
        Map<Bought, Double> bought = new LinkedHashMap<>();
        for (int r = 0; r < requests.size(); r++) {
            int[] choice = plans.get(r).choices.get(region.get(r)), tier = plans.get(r).tiers.get(region.get(r));
            double filled = 0;
            for (int j = 0; j < choice.length; j++) {
                double q = got[r][j];
                filled += q;
                if (!(q > 1e-12 * supply[choice[j]])) continue;
                Offering o = offs[choice[j]];
                if (o.listings.size() == 1) bought.merge(new Bought(o.listings.get(0), cells.get(r), tier[j]), q, Double::sum);
                else for (int li : o.listings) bought.merge(new Bought(li, cells.get(r), tier[j]), q * listings.get(li).left / o.supply, Double::sum);
            }
            // funded households that every home they would take ran out of: demand the quote leans on (strikeTrades), told to the class of their first choice
            double unmet = requests.get(r).quantity() - filled;
            if (choice.length > 0 && unmet > 1e-12 * requests.get(r).quantity()) {
                Info first = infos.get(offs[choice[0]].key);
                if (first != null) row(first).wanted += unmet;
            }
        }
        List<Purchase> out = new ArrayList<>();
        for (Map.Entry<Bought, Double> e : bought.entrySet()) out.add(new Purchase(e.getKey().listing(), e.getKey().cell(), e.getKey().tier(), e.getValue()));
        return out;
    }

    /**
     * Step d's households: what the renting cells ask to buy of the month's listings (an index into them, the cell, the down payment
     * tier, how many homes), as search() of searches() works it out. A tenant group may buy its own class's occupied listing (the title
     * moves to it with its occupancy, no vacancy consumed) and any group a vacant listing of a suitable class; a group with no eligible
     * listing, or whose households cannot qualify, asks nothing and keeps renting.
     *
     * WHAT 4c MUST EXCLUDE: the households a closing makes owners stay in their cell's census and in the housing market's leases until the
     * next clearing, and nothing here releases a lease (a tenant who buys a vacant home of another class leaves its rental, anonymously:
     * the cell's lease in the class it left is not found and cut). So the renters' clearing (Game.clearTypedHousing) must take each
     * cell's OWNER households, owners() x households(), out of its demand count (HousingResources already carries it as owners()), out
     * of the budgets' sums, and its incumbent leases must shrink with the count (HousingChoice's retained demand shrinks with its cell,
     * pro rata over the cell's classes): then the demand of a household that bought is gone, and the doors it left are let again.
     */
    List<Purchase> householdBuyers(Game game, List<Listing> listings) {
        return householdBuying ? search(game, listings, searches(game)) : List.of();
    }

    /** One month of the market, steps a to h of the notes' "The month" 2 in order. Not called from Game's month yet: slice 4c wires it. */
    public void month(Game game) {
        flows = new TreeMap<>();
        intake(game, game.getHouseholdBalance());                                  // a
        if (!struck) strikeCharges(game);
        accrue();                                                                  // b
        Map<Key, Info> infos = infos(game);
        List<Listing> listings = list(game, infos);                                // c
        closePurchases(game, listings, infos, householdBuyers(game, listings));    // d, e
        realEstateBuys(game, listings, infos);                                     // f
        strikeTrades(game, infos);                                                 // g
        strikeCharges(game);                                                       // h
    }

    /** Step c: lists Real Estate's homes above V_L at the pace and every cohort's at its asking price. */
    List<Listing> list(Game game, Map<Key, Info> infos) {
        HousingInventory inv = game.getBuildingManager().getHousingInventory();
        List<Listing> out = new ArrayList<>();
        for (Info i : infos.values()) {
            ClassRow r = row(i);
            r.listedVacant = r.listedOccupied = 0; r.wanted = 0; r.offered = 0;
            r.monthHomes = 0; r.monthValue = 0;
            double owned = inv.owned(i.key, Owner.REAL_ESTATE);
            double f = i.stock.structures() > 0 ? pace(r.quote, vL(game, i)) : 0;
            double lv = Math.min(inv.vacant(i.key, Owner.REAL_ESTATE), SELL_PACE * owned * f);
            double lo = Math.min(inv.occupied(i.key, Owner.REAL_ESTATE), SELL_PACE * owned * f);
            inv.list(i.key, Owner.REAL_ESTATE, lv, lo);
            r.listedVacant = lv; r.listedOccupied = lo;
            if (lv > 0) out.add(new Listing(null, i.key, false, lv, r.quote));
            if (lo > 0) out.add(new Listing(null, i.key, true, lo, r.quote));
            r.offered += lv + lo;
        }
        for (Owner o : new Owner[] {Owner.ESTATE, Owner.OUTBOUND}) {
            Map<Key, Double> held = new LinkedHashMap<>();
            for (Cohort c : cohorts.values()) if (c.owner() == o) held.merge(c.key(), c.homes, Double::sum);
            for (Info i : infos.values()) {
                double v = Math.min(held.getOrDefault(i.key, 0.0), inv.vacant(i.key, o));
                inv.list(i.key, o, v, 0);
            }
        }
        for (Cohort c : cohorts.values()) {
            Info i = infos.get(c.key());
            if (i == null || !(c.homes > 0)) continue;
            ClassRow r = row(i);
            double price = r.quote * Math.max(COHORT_FLOOR, 1 - COHORT_CUT * c.age);
            out.add(new Listing(c, c.key(), false, c.homes, price));
            r.offered += c.homes;
        }
        return out;
    }

    /**
     * Steps d and e: what the households ask, rationed pro rata first to what each listing has, then to what the bank can lend
     * (insured and uninsured apart), then to what Real Estate can fund of the debt a sale releases; then each closes.
     */
    void closePurchases(Game game, List<Listing> listings, Map<Key, Info> infos, List<Purchase> asks) {
        int n = asks.size();
        double[] q = new double[n];
        double[] want = new double[listings.size()];
        for (int k = 0; k < n; k++) {
            Purchase p = asks.get(k);
            if (p.listing() < 0 || p.listing() >= listings.size() || !(p.quantity() > 0) || p.tier() < 0 || p.tier() >= HomeLoan.DOWN_TIERS.length) continue;
            q[k] = p.quantity();
            want[p.listing()] += q[k];
            Info i = infos.get(listings.get(p.listing()).key);
            if (i != null) row(i).wanted += q[k];
        }
        for (int k = 0; k < n; k++) {
            if (!(q[k] > 0)) continue;
            Listing l = listings.get(asks.get(k).listing());
            if (want[asks.get(k).listing()] > l.left) q[k] *= l.left / want[asks.get(k).listing()];
        }
        Bank bank = game.getBank();
        for (boolean insured : new boolean[] {true, false}) {
            double need = 0;
            for (int k = 0; k < n; k++) if (q[k] > 0 && HomeLoan.insured(HomeLoan.DOWN_TIERS[asks.get(k).tier()]) == insured)
                need += loanOf(listings.get(asks.get(k).listing()), asks.get(k).tier(), q[k]);
            double room = bank.homeLendingRoom(insured);
            if (need > room) for (int k = 0; k < n; k++)
                if (q[k] > 0 && HomeLoan.insured(HomeLoan.DOWN_TIERS[asks.get(k).tier()]) == insured) q[k] *= room / need;
        }
        double spare = spareCash(game, infos);
        for (int li = 0; li < listings.size(); li++) {
            Listing l = listings.get(li);
            if (l.cohort != null) continue;
            double total = 0;
            for (int k = 0; k < n; k++) if (asks.get(k).listing() == li) total += q[k];
            if (!(total > 0)) continue;
            double gap = released(game, infos.get(l.key), 1) - l.price;
            if (gap <= 0) continue;
            double allowed = Math.min(total, spare / gap);
            for (int k = 0; k < n; k++) if (asks.get(k).listing() == li) q[k] *= allowed / total;
            spare = Math.max(0, spare - gap * allowed);
        }
        for (int k = 0; k < n; k++) if (q[k] > 0) close(game, listings.get(asks.get(k).listing()), q[k], asks.get(k).cell(), asks.get(k).tier());
    }

    private static double loanOf(Listing l, int tier, double q) {
        double down = HomeLoan.DOWN_TIERS[tier], base = l.price * q * (1 - down);
        return base * (1 + HomeLoan.premiumRate(down, HomeLoan.AMORTIZATION_MONTHS));
    }

    /** Step f: Real Estate buys, cheapest first, the cohorts' listings priced under V_L, with the cash it can spare, and none of its own. */
    void realEstateBuys(Game game, List<Listing> listings, Map<Key, Info> infos) {
        double spare = spareCash(game, infos);
        List<Listing> sorted = new ArrayList<>();
        for (Listing l : listings) if (l.cohort != null && l.left > DUST) sorted.add(l);
        sorted.sort((a, b) -> Double.compare(a.price, b.price));
        for (Listing l : sorted) {
            if (!(l.price < vL(game, infos.get(l.key)))) continue;
            double q = Math.min(l.left, spare / l.price);
            if (!(q > DUST)) continue;
            Closed c = close(game, l, q, null, 0);
            spare -= c.value();
        }
    }

    /** Step g: each class's trade (the price, count and value of the month's closings, or a stale month with its last price kept), then its quote leans toward demand, a lag at a time. */
    void strikeTrades(Game game, Map<Key, Info> infos) {
        HousingInventory inv = game.getBuildingManager().getHousingInventory();
        for (ClassRow r : classes.values()) {
            if (r.monthHomes > 0) {
                r.lastTrade = r.monthValue / r.monthHomes; r.tradeQuantity = r.monthHomes; r.tradeValue = r.monthValue; r.stale = 0;
            } else {
                r.tradeQuantity = 0; r.tradeValue = 0; r.stale++;
            }
            double offered = r.offered > 0 ? r.offered : SELL_PACE * inv.owned(r.key(), Owner.REAL_ESTATE);
            double top = Math.max(Math.max(r.wanted, offered), 1e-9);
            double x = Math.max(-1, Math.min(1, (r.wanted - offered) / top));
            r.quote += (r.quote * (1 + EPS * x) - r.quote) / QUOTE_LAG;
            r.monthHomes = 0; r.monthValue = 0;
        }
    }

    /* ===================== the save ===================== */

    public Snapshot snapshot() {
        Snapshot s = new Snapshot();
        for (ClassRow r : classes.values()) s.classes.add(r.copy());
        for (Cohort c : cohorts.values()) s.cohorts.add(c.copy());
        for (Account a : accounts.values()) s.accounts.add(a.copy());
        s.flows = new TreeMap<>(flows);
        s.struck = struck;
        return s;
    }

    private static void finite(double v, String what) {
        if (!Double.isFinite(v) || v < 0) throw new IllegalArgumentException("Invalid home market figure: " + what + " " + v);
    }

    /** Validates the whole snapshot before replacing anything: a figure not finite or negative, a repeated key, a share past 1 or a row of nothing is refused. Null is an empty market. */
    public void restore(Snapshot s) {
        Map<Key, ClassRow> rows = new LinkedHashMap<>();
        Map<CohortKey, Cohort> held = new LinkedHashMap<>();
        Map<Integer, Account> accts = new TreeMap<>();
        Map<String, Double> fl = new TreeMap<>();
        boolean struck0 = false;
        if (s != null) {
            for (ClassRow r : s.classes == null ? List.<ClassRow>of() : s.classes) {
                if (r == null || r.dwelling == null || rows.containsKey(r.key())) throw new IllegalArgumentException("Invalid home market class");
                finite(r.quote, "quote"); finite(r.lastTrade, "last trade"); finite(r.tradeQuantity, "trade quantity");
                finite(r.tradeValue, "trade value"); finite(r.listedVacant, "listed vacant"); finite(r.listedOccupied, "listed occupied");
                finite(r.tax, "tax"); finite(r.fee, "fee"); finite(r.ownerCost, "owner cost"); finite(r.heat, "heat");
                if (r.stale < 0) throw new IllegalArgumentException("Invalid home market stale months");
                rows.put(r.key(), r.copy());
            }
            for (Cohort c : s.cohorts == null ? List.<Cohort>of() : s.cohorts) {
                if (c == null || c.kind == null || c.dwelling == null || c.age < 0) throw new IllegalArgumentException("Invalid home market cohort");
                finite(c.homes, "homes"); finite(c.basis, "basis"); finite(c.balance, "balance"); finite(c.rateWeight, "rate weight");
                finite(c.monthsWeight, "months weight"); finite(c.owedLoan, "owed loan"); finite(c.owedFee, "owed fee");
                finite(c.owedTax, "owed tax"); finite(c.owedCost, "owed cost");
                if (!(c.homes > 0) || (c.kind == Kind.OUTBOUND) != (c.cell == null)) throw new IllegalArgumentException("Invalid home market cohort");
                if (held.put(new CohortKey(c.kind, c.cell, c.recipe, c.dwelling, c.insured), c.copy()) != null)
                    throw new IllegalArgumentException("A cohort is repeated");
            }
            for (Account a : s.accounts == null ? List.<Account>of() : s.accounts) {
                if (a == null || accts.containsKey(a.recipe)) throw new IllegalArgumentException("Invalid home market account");
                finite(a.share, "share"); finite(a.cash, "cash"); finite(a.callDue, "call due"); finite(a.due, "due");
                finite(a.received, "received"); finite(a.paid, "paid"); finite(a.drawn, "drawn");
                if (a.share > 1 + DUST) throw new IllegalArgumentException("A common share is past the whole");
                accts.put(a.recipe, a.copy());
            }
            if (s.flows != null) for (Map.Entry<String, Double> e : s.flows.entrySet()) {
                if (e.getKey() == null || e.getValue() == null || !Double.isFinite(e.getValue())) throw new IllegalArgumentException("Invalid home market flow");
                fl.put(e.getKey(), e.getValue());
            }
            struck0 = s.struck;
        }
        classes.clear(); classes.putAll(rows);
        cohorts.clear(); cohorts.putAll(held);
        accounts.clear(); accounts.putAll(accts);
        flows = fl;
        struck = struck0;
    }

    /** A new city has sold no home. */
    public void reset() {
        restore(null);
    }

    /** The quotes, charges, cohorts' money, accounts and the month's flows are money; the counts are not. */
    public void redenominate(double scale) {
        for (ClassRow r : classes.values()) {
            r.quote *= scale; r.lastTrade *= scale; r.tradeValue *= scale;
            r.tax *= scale; r.fee *= scale; r.ownerCost *= scale; r.heat *= scale;
        }
        for (Cohort c : cohorts.values()) c.money(scale);
        for (Account a : accounts.values()) { a.cash *= scale; a.callDue *= scale; a.due *= scale; a.received *= scale; a.paid *= scale; a.drawn *= scale; }
        for (Map.Entry<String, Double> e : flows.entrySet()) if (!e.getKey().startsWith("homes") && !e.getKey().equals(BOUGHT_HOMES)) e.setValue(e.getValue() * scale);
    }
}
