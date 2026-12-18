package ham.citybuildersim;

import java.util.LinkedHashMap;
import java.util.Map;

/**
 * One sector, as a save carries it.
 *
 * KEYED BY NAME, EVERYWHERE. The sector by its key, the stocks by the good's
 * name, the purchases by the supplier's key, the extras by whatever the
 * sector called them. Gson matches by name, so a save from a build with a
 * sector or a good this one does not have loses that line and not the load,
 * and a build that adds a field reads zero from an older save - which is
 * what the older city had.
 *
 * This replaced five differently-shaped report arrays, three arrays indexed
 * by BuildingType.ordinal(), and a dozen loose fields (commercialCash,
 * industryFoodInventory, retailFillBasis...) that DataSave carried one by
 * one. Jerus: "clean break" - the save format moved, and nothing here reads
 * the old shape.
 */
public final class SectorState {

    public String key;
    public double cash;

    /** The three bills of the month and the rate it was taxed at, as set at the top of it. A flow, carried. */
    public double interest, propertyTax, maintenance, taxRate;

    /** The held full-staffing payroll per job type, in local money, before the next statement is struck. */
    public double[] payrollPerType;

    /**
     * ...and the four ratios its month was run at - power, water, the road
     * and the clinics - as the sector held them when the save was taken
     * (0.7.63). The month is struck at the top of the next (strikeSectors()),
     * its power and water bills on the first two, and the load path set
     * every sector's from the services, which have struck next month's by
     * then: a city short of power billed the month it was saved in at the
     * next month's ratio, city2400's bills 0.02% dearer and its treasury
     * 0.23 units adrift a month after a reload. Null in a save from before
     * them, or for a ratio that was not a number, which keeps the load's
     * derivation. See Sector.restoreBills().
     */
    public Double energyRatio, waterRatio, roadRatio, healthRatio;

    /**
     * The held utility draws the next statement will bill. Buildings can change between settlement and a save, so
     * the load's rebuild of their current draw can differ. Keep the actual grid draw and its basis before steam, which
     * a later change to the steam share still needs. Older saves have no held draw and keep the rebuild's.
     */
    public record UtilityDraw(double power, double plannedPower, double powerBeforeSteam,
                              double plannedPowerBeforeSteam, double powerSurplus,
                              double highVoltageShare, double water) { }

    public UtilityDraw utilityDraw;

    /**
     * Whether this sector's van fleet is a fact about the sector.
     *
     * Absent - and so false - in every save written before 2026-09-17, which
     * is exactly what the reader needs to know: that city was moving steel
     * with lorries the game had not invented yet, and Sector.runFleet() gives
     * it the fleet its plant implies rather than stopping it dead. See
     * Sector.vansKnown.
     */
    public boolean vansKnown;

    public Map<String, Double> stock = new LinkedHashMap<>();
    public Map<String, Double> pantry = new LinkedHashMap<>();
    public Map<String, Double> pantryUsed = new LinkedHashMap<>();

    public LedgerState ledger;
    public StatementState statement;

    /**
     * What its borrowing cost it up front and it is still to expense (0.7.102,
     * A16): the month's charge by how many months it has still to run (index
     * k, k months), to its last charge. Null in an older save, and in one
     * with nothing to expense: its borrowing's costs moved its equity the
     * month they were paid, outside the trading result, so there is nothing
     * left. See Sector, WHAT ITS BORROWING COST IT UP FRONT.
     */
    public double[] borrowingChargesLeft;

    /**
     * The month's trade in units by good name: what it shipped and what it
     * landed in the month the save was taken (A1, 0.7.46). The railway bills
     * it at the top of the next month, before the strike clears it, so a
     * loaded city carries it until then - see Sector, THE MONTH'S TRADE
     * ACROSS A SAVE. Absent in an older save, and so null, written empty
     * when nothing crossed (since 0.7.63, so the load can tell the two
     * apart): a save from before them has its units derived from the
     * ledger's money abroad - Sector.deriveCarriedTrade().
     */
    public Map<String, Double> exported, imported;

    /**
     * ...and the units of each good it bought at home in that month (FR2,
     * 2026-10-18): the third of a bulk tonne's city-leg tonnes, which
     * Freight's Haulage bills at the top of the next month with the two above
     * (Sector.unitsBoughtLocal()). Null in an older save, which carries none:
     * its first Haulage bill is short of its home purchases for one month.
     */
    public Map<String, Double> boughtLocal;

    /**
     * ...and the units of each good written off in that month (0.7.133, batch
     * I8): stock a yard sold back or demolished could not hold, which the
     * national accounts add back at the next strike - see Sector, WHAT A
     * MONTH WROTE OFF, PAST ITS STRIKE. Null in an older save, which wrote
     * nothing off its accounts' term either.
     */
    public Map<String, Double> writtenOff;

    /**
     * The activity each of its buildings' draw was settled at that month, by
     * the template's id (PL1, 2026-11-30): the one the load, the bill and the
     * water works read until the next month settles it, and the one a forecast
     * plans for (Sector.settleActivity()). Null in a save from before them,
     * and no line for a template none stood of: either reads 1, the whole
     * draw, as that city drew.
     */
    public Map<String, Double> powerActivity, powerPlanned;

    /**
     * ...and the run its own generation was at, where a brownout held it under
     * the activity (Sector.powerRun()); a building with no line ran at it.
     */
    public Map<String, Double> powerRun;

    /**
     * A good's money in a save: what it sold or bought at home and abroad.
     *
     * A NEW FIELD IN AN OLD SAVE READS ZERO, which is what this class's header
     * promises and what an older city actually had - it kept no per-good money
     * at all. So the income statement's breakdown is blank for the one month a
     * pre-2026-09-16 save was taken in and correct from the next month on, and
     * SAVE_FORMAT did not have to move for it. See SectorFlow.of(), whose In and Out rows carry it to a sector's The books (UX21; the Income page before it).
     */
    public static final class SplitState {
        public double atHome, abroad;
    }

    static Map<String, SplitState> splitsOf(Map<Good, Sector.Split> from) {
        Map<String, SplitState> out = new LinkedHashMap<>();
        if (from != null) for (Map.Entry<Good, Sector.Split> e : from.entrySet()) {
            SplitState s = new SplitState();
            s.atHome = e.getValue().atHome;
            s.abroad = e.getValue().abroad;
            out.put(e.getKey().name(), s);
        }
        return out;
    }

    static Map<Good, Sector.Split> splitsTo(Map<String, SplitState> from) {
        Map<Good, Sector.Split> out = new java.util.EnumMap<>(Good.class);
        if (from != null) for (Map.Entry<String, SplitState> e : from.entrySet()) {
            Good g = Good.byName(e.getKey());
            if (g == null || e.getValue() == null) continue;
            Sector.Split x = new Sector.Split();
            x.atHome = e.getValue().atHome;
            x.abroad = e.getValue().abroad;
            out.put(g, x);
        }
        return out;
    }

    /** A sector's own state - a price it walks, an order book - by name. */
    public Map<String, Double> extras = new LinkedHashMap<>();

    /** The month in progress, unstruck. See Sector.Ledger. */
    public static final class LedgerState {
        public double localSales, exports, otherRevenue, imports, salesToHouseholds;
        public Map<String, Double> purchasesBySupplier = new LinkedHashMap<>();
        public Map<String, Double> unitsSold = new LinkedHashMap<>();
        public Map<String, Double> unitsBought = new LinkedHashMap<>();
        public Map<String, SplitState> sold = new LinkedHashMap<>();
        public Map<String, SplitState> bought = new LinkedHashMap<>();
        /** The named non-goods part of the month's purchases. See Sector.Ledger.otherInputs. */
        public Map<String, Double> otherInputs = new LinkedHashMap<>();
        /** Sector.Ledger.paidEarlier (0.7.8); an older save reads none. */
        public double paidEarlier;
        /** Sector.Ledger.capitalBySupplier (0.7.19): the builders' work on its premises this month, which the tax credit is struck on at the next strike. An older save reads none. */
        public Map<String, Double> capitalBySupplier = new LinkedHashMap<>();
        /** Sector.Ledger.oldMetalSold (0.7.123, batch I4): its old steel sold to the yards this month, named apart at the strike. An older save reads none, which is what it sold. */
        public double oldMetalSold;
        /** Sector.Ledger.upkeepSold (HL1): the upkeep sold to the city's services and the bank this month, in transit until the next strike. An older save reads none. */
        public double upkeepSold;
        /** ...and the part of it paid on as an agent (HO1; Sector.Ledger.upkeepAsAgent). A save without it reads none. */
        public double upkeepAsAgent;
        /** The pending household-service receipt, named and struck next month (HC1). */
        public double householdServices;
        /** Sector.Ledger.parkingLet (RES4): the bays let households this month, struck next month. A save without it reads none. */
        public double parkingLet;
        /** Sector.Ledger.unpaidSales (HL2): the sales the households' settlement found nobody paid for, given back at the next strike. A save without it reads none, which is what a city before HL2 had pending. */
        public double unpaidSales;
        /** Sector.Ledger.unpaidExempt (HL2, REV-HL2): the part of those exempt from the sales tax, the rent. A save without it reads none. */
        public double unpaidExempt;
        /** Sector.Ledger.paidToCity (FR3): the dues it pays the city this month, in its inputs. An older save reads none. */
        public double paidToCity;
        /** Sector.Ledger.servicesSold (FC2): the exports with no good behind them, by name (the builders' work sold abroad), in transit until the next strike. Unsaved until REV-FC2b, when a load struck the receipts into revenue with no line naming them. An older save reads none, which is what it had pending: no save before FC2 sold work abroad. */
        public Map<String, Double> servicesSold = new LinkedHashMap<>();

        static LedgerState of(Sector.Ledger l) {
            LedgerState s = new LedgerState();
            s.localSales = l.localSales;
            s.exports = l.exports;
            s.otherRevenue = l.otherRevenue;
            s.imports = l.imports;
            s.salesToHouseholds = l.salesToHouseholds;
            s.purchasesBySupplier = new LinkedHashMap<>(l.purchasesBySupplier);
            for (Map.Entry<Good, Double> e : l.unitsSold.entrySet())   s.unitsSold.put(e.getKey().name(), e.getValue());
            for (Map.Entry<Good, Double> e : l.unitsBought.entrySet()) s.unitsBought.put(e.getKey().name(), e.getValue());
            s.sold = splitsOf(l.sold);
            s.bought = splitsOf(l.bought);
            s.otherInputs = new LinkedHashMap<>(l.otherInputs);
            s.paidEarlier = l.paidEarlier;
            s.capitalBySupplier = new LinkedHashMap<>(l.capitalBySupplier);
            s.oldMetalSold = l.oldMetalSold;
            s.upkeepSold = l.upkeepSold;
            s.upkeepAsAgent = l.upkeepAsAgent;
            s.householdServices = l.householdServices;
            s.parkingLet = l.parkingLet;
            s.unpaidSales = l.unpaidSales;
            s.unpaidExempt = l.unpaidExempt;
            s.paidToCity = l.paidToCity;
            s.servicesSold = new LinkedHashMap<>(l.servicesSold);
            return s;
        }

        Sector.Ledger toLedger() {
            Sector.Ledger l = new Sector.Ledger();
            l.localSales = localSales;
            l.exports = exports;
            l.otherRevenue = otherRevenue;
            l.imports = imports;
            l.salesToHouseholds = salesToHouseholds;
            if (purchasesBySupplier != null) l.purchasesBySupplier.putAll(purchasesBySupplier);
            if (unitsSold != null) for (Map.Entry<String, Double> e : unitsSold.entrySet()) {
                Good g = Good.byName(e.getKey());
                if (g != null && e.getValue() != null) l.unitsSold.put(g, e.getValue());
            }
            if (unitsBought != null) for (Map.Entry<String, Double> e : unitsBought.entrySet()) {
                Good g = Good.byName(e.getKey());
                if (g != null && e.getValue() != null) l.unitsBought.put(g, e.getValue());
            }
            l.sold.putAll(splitsTo(sold));
            l.bought.putAll(splitsTo(bought));
            if (otherInputs != null) l.otherInputs.putAll(otherInputs);
            l.paidEarlier = paidEarlier;
            if (capitalBySupplier != null) l.capitalBySupplier.putAll(capitalBySupplier);
            l.oldMetalSold = oldMetalSold;
            l.upkeepSold = upkeepSold;
            l.upkeepAsAgent = upkeepAsAgent;
            l.householdServices = householdServices;
            l.parkingLet = parkingLet;
            l.unpaidSales = unpaidSales;
            l.unpaidExempt = unpaidExempt;
            l.paidToCity = paidToCity;
            if (servicesSold != null) l.servicesSold.putAll(servicesSold);
            return l;
        }
    }

    /** The month last struck. See Sector.Statement. */
    public static final class StatementState {
        public double revenue, inputs, payroll, electricity, water, maintenance;
        public double operatingIncome, interest, propertyTax, salesTax, preTaxIncome, profitTax, netIncome;
        public double localSales, exports, otherRevenue, salesToHouseholds, localPurchases, imports;
        public Map<String, Double> purchasesBySupplier = new LinkedHashMap<>();
        public Map<String, SplitState> sold = new LinkedHashMap<>();
        public Map<String, SplitState> bought = new LinkedHashMap<>();
        public Map<String, Double> otherParts = new LinkedHashMap<>();
        /** Sector.Statement.upkeepAsAgent (HO1); a save without it reads none. */
        public double upkeepAsAgent;
        /** Sector.Statement.unpaidExempt (HL2, REV-HL2); a save without it reads none. */
        public double unpaidExempt;
        /** The named non-goods part of the input line. Absent in a save from before rail: empty is right. */
        public Map<String, Double> otherInputs = new LinkedHashMap<>();
        /** Sector.Statement.paidEarlier (0.7.8); an older save reads none. */
        public double paidEarlier;
        /** Sector.Statement.capitalBySupplier and capitalTaxCredit (0.7.19); an older save reads none. */
        public Map<String, Double> capitalBySupplier = new LinkedHashMap<>();
        public double capitalTaxCredit;
        /** Sector.Statement.borrowingCosts (0.7.102, A16); an older save reads none, which is what it expensed. */
        public double borrowingCosts;
        /** Sector.Statement.powerSold (0.7.112, batch I2); an older save reads none, which is what it sold. */
        public double powerSold;
        /** Sector.Statement.foreignIncome (HD1, 2026-10-29): the coupon on its dollars abroad, paid home and inside the profit; an older save reads none, which is what it earned. */
        public double foreignIncome;
        /** Sector.Statement.servicesSold (FC2): the struck month's exports with no good behind them, by name, inside its exports and revenue. Unsaved until REV-FC2b; an older save reads none, which is what it sold. */
        public Map<String, Double> servicesSold = new LinkedHashMap<>();

        static StatementState of(Sector.Statement t) {
            StatementState s = new StatementState();
            s.revenue = t.revenue; s.inputs = t.inputs; s.payroll = t.payroll;
            s.electricity = t.electricity; s.water = t.water; s.maintenance = t.maintenance;
            s.operatingIncome = t.operatingIncome; s.interest = t.interest; s.propertyTax = t.propertyTax;
            s.salesTax = t.salesTax; s.preTaxIncome = t.preTaxIncome; s.profitTax = t.profitTax;
            s.netIncome = t.netIncome;
            s.localSales = t.localSales; s.exports = t.exports; s.otherRevenue = t.otherRevenue;
            s.salesToHouseholds = t.salesToHouseholds; s.localPurchases = t.localPurchases; s.imports = t.imports;
            s.purchasesBySupplier = new LinkedHashMap<>(t.purchasesBySupplier);
            s.sold = splitsOf(t.sold);
            s.bought = splitsOf(t.bought);
            s.otherParts = new LinkedHashMap<>(t.otherParts);
            s.upkeepAsAgent = t.upkeepAsAgent;
            s.unpaidExempt = t.unpaidExempt;
            s.otherInputs = new LinkedHashMap<>(t.otherInputs);
            s.paidEarlier = t.paidEarlier;
            s.capitalBySupplier = new LinkedHashMap<>(t.capitalBySupplier);
            s.capitalTaxCredit = t.capitalTaxCredit;
            s.borrowingCosts = t.borrowingCosts;
            s.powerSold = t.powerSold;
            s.foreignIncome = t.foreignIncome;
            s.servicesSold = new LinkedHashMap<>(t.servicesSold);
            return s;
        }

        Sector.Statement toStatement() {
            Sector.Statement t = new Sector.Statement();
            t.revenue = revenue; t.inputs = inputs; t.payroll = payroll;
            t.electricity = electricity; t.water = water; t.maintenance = maintenance;
            t.operatingIncome = operatingIncome; t.interest = interest; t.propertyTax = propertyTax;
            t.salesTax = salesTax; t.preTaxIncome = preTaxIncome; t.profitTax = profitTax;
            t.netIncome = netIncome;
            t.localSales = localSales; t.exports = exports; t.otherRevenue = otherRevenue;
            t.salesToHouseholds = salesToHouseholds; t.localPurchases = localPurchases; t.imports = imports;
            t.purchasesBySupplier = purchasesBySupplier == null
                    ? new LinkedHashMap<>() : new LinkedHashMap<>(purchasesBySupplier);
            t.sold = splitsTo(sold);
            t.bought = splitsTo(bought);
            t.otherParts = otherParts == null ? new LinkedHashMap<>() : new LinkedHashMap<>(otherParts);
            t.upkeepAsAgent = upkeepAsAgent;
            t.unpaidExempt = unpaidExempt;
            t.otherInputs = otherInputs == null ? new LinkedHashMap<>() : new LinkedHashMap<>(otherInputs);
            t.paidEarlier = paidEarlier;
            t.capitalBySupplier = capitalBySupplier == null ? new LinkedHashMap<>() : new LinkedHashMap<>(capitalBySupplier);
            t.capitalTaxCredit = capitalTaxCredit;
            t.borrowingCosts = borrowingCosts;
            t.powerSold = powerSold;
            t.foreignIncome = foreignIncome;
            t.servicesSold = servicesSold == null ? new LinkedHashMap<>() : new LinkedHashMap<>(servicesSold);
            return t;
        }
    }
}
