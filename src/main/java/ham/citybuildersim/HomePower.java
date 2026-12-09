package ham.citybuildersim;

import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.function.DoubleUnaryOperator;
import java.util.function.ToDoubleFunction;

/**
 * What the households' homes pay the utility for their power (PW8): the kW the homes the households live in draw, cell by cell,
 * the bill struck on it at the month's end, and the bill the settlement charged.
 *
 * WHY: since RES3 the landlord paid every home's power out of a gross yield struck utilities-excluded, and the owners of a home paid it
 * on to Real Estate, so the households had no power line, and a home lit by lamp oil paid for the grid through its rent. Now each cell
 * pays its homes' draw, the electrified share only (spec-electricity Q4, Jerus: "yes, its own batch"), at the residential tariff a
 * yearly rate case sets on the offer of the dearest plant that ran and the wires (RateCase; the orchestrator's call (C), 2026-12-08), never
 * the month's struck price.
 *
 * The month goes in three steps: measure() reads the draw off the leases and the homes held (the economy asks it when it strikes the
 * sectors' draw, which leaves these homes' draw out of Real Estate's), strike() prices it at the month's end, and settle() makes the
 * struck bill the one the next settlement charges. Nothing here is a rate typed in: the draw is the building's own (Sector.powerBought()),
 * shared by the dwellings' cost weights, and the price is the rate case's (rateCase()).
 */
public final class HomePower {

    /** What the struck month's bills will be, cell by cell: struck at the month's end, paid at the next settlement. */
    private final Map<String, Double> pending = new TreeMap<>();
    /** What this month's settlement billed, cell by cell: the plan's restrike and the bill per household read it. */
    private final Map<String, Double> settled = new TreeMap<>();
    /** The last measure: the kW the homes of each cell draw, whatever their electrified share. */
    private Map<String, Double> measured = new TreeMap<>();
    private double measuredKw;
    /** The share of the measured homes the grid lights, as the last measure read it: what the households are billed for (REV-PW8 P1-1). */
    private double electrified = 1;
    /** The residential tariff the bills are struck at (PW8): kept here so it crosses a save with them. */
    private final RateCase rate = new RateCase();

    /** The residential tariff: what a kWh delivered costs a home, and the test year the next case is heard on. */
    public RateCase rateCase() { return rate; }

    /**
     * The kW one home of a dwelling draws: its building's draw, shared by the dwellings' cost weights (the doors of one building add to
     * its draw). 0 for a template with no housing recipe, a dwelling the recipe does not have, or a weight that is nothing.
     */
    public static double drawPerHome(BuildingsTemplate t, String dwelling, double buildingKw) {
        if (t == null || dwelling == null || !(buildingKw > 0)) return 0;
        HousingRecipe recipe = t.getHousingRecipe();
        if (recipe == null) return 0;
        double all = recipe.costWeight();
        if (!(all > 0)) return 0;
        for (HousingRecipe.Dwelling d : recipe.mix()) {
            if (!dwelling.equals(d.id())) continue;
            return d.costWeight() > 0 ? buildingKw * d.costWeight() / all : 0;
        }
        return 0;
    }

    /**
     * Reads the kW the households' homes draw, per cell: each lease at its count of homes, and each home a household holds and lives in
     * (HouseholdBalance.homesLivedIn(): never a lost one, which the estate or the lender holds and nobody lives in). A lease's cell is its
     * name up to the first '#': a "#sharing" suffix belongs to the base cell. Kept as the last measure; strike() prices it.
     *
     * @param kwPerHome the kW one home of a class draws (drawPerHome() at the building's draw)
     * @param share the share of the homes the grid lights (1 less the lamp's): kept for the strike; outside 0 to 1 the nearest end, not a number none
     */
    public Map<String, Double> measure(List<HousingChoice.Lease> leases, List<HouseholdBalance.HeldHome> held,
                                       ToDoubleFunction<HousingInventory.Key> kwPerHome, double share) {
        electrified = Double.isFinite(share) ? Math.max(0, Math.min(1, share)) : 0;
        Map<HousingInventory.Key, Double> perHome = new java.util.HashMap<>();
        Map<String, Double> out = new TreeMap<>();
        double total = 0;
        if (leases != null) for (HousingChoice.Lease l : leases) {
            double kw = l.count() * perHome.computeIfAbsent(l.home(), kwPerHome::applyAsDouble);
            if (!(kw > 0) || !Double.isFinite(kw)) continue;
            String cell = l.cell();
            int hash = cell.indexOf('#');
            if (hash >= 0) cell = cell.substring(0, hash);
            out.merge(cell, kw, Double::sum);
            total += kw;
        }
        if (held != null) for (HouseholdBalance.HeldHome h : held) {
            double kw = h.homes() * perHome.computeIfAbsent(h.home(), kwPerHome::applyAsDouble);
            if (!(kw > 0) || !Double.isFinite(kw)) continue;
            out.merge(h.cell(), kw, Double::sum);
            total += kw;
        }
        measured = out;
        measuredKw = total;
        return out;
    }

    /** The kW the homes of each cell drew at the last measure. */
    public Map<String, Double> measured() { return Collections.unmodifiableMap(measured); }

    /** The whole of the last measure, kW, whatever the homes' lamp. */
    public double measuredKw() { return measuredKw; }

    /** The share of the homes the grid lit at the last measure. */
    public double electrifiedShare() { return electrified; }

    /**
     * The kW the households are billed for: the measure at the share the grid lights. What the economy leaves out of Real Estate's draw
     * (REV-PW8 P1-1): the lamp-lit share stays Real Estate's, billed to it as on main, so no kW the grid serves is billed to nobody.
     */
    public double electrifiedKw() { return measuredKw * electrified; }

    /**
     * Strikes the month's bills off the last measure: each cell's kW, at the share of the homes the grid lit when it was measured (the
     * share Real Estate was relieved of), priced by the rule handed in. A bill of nothing is no bill.
     */
    public void strike(DoubleUnaryOperator billOfKw) {
        pending.clear();
        for (Map.Entry<String, Double> e : measured.entrySet()) {
            double bill = billOfKw.applyAsDouble(e.getValue() * electrified);
            if (Double.isFinite(bill) && bill > 0) pending.put(e.getKey(), bill);
        }
    }

    /** The settlement takes the struck bills as its own: what it billed is read until the next one, and nothing is left struck. */
    public void settle() {
        settled.clear();
        settled.putAll(pending);
        pending.clear();
    }

    /** One household's share of a cell's settled bill, over the cell's households; 0 for none, or none to share it. */
    public double billFor(String cell, double count) {
        if (!(count > 0)) return 0;
        Double bill = settled.get(cell);
        return bill == null ? 0 : bill / count;
    }

    /** The bills struck for the next settlement, by cell (an unmodifiable view). */
    public Map<String, Double> pending() { return Collections.unmodifiableMap(pending); }

    /** The bills the last settlement billed, by cell (an unmodifiable view). */
    public Map<String, Double> settled() { return Collections.unmodifiableMap(settled); }

    /** The whole of what the last settlement billed. */
    public double settledTotal() { return sum(settled); }

    /** The whole of what is struck for the next settlement. */
    public double pendingTotal() { return sum(pending); }

    private static double sum(Map<String, Double> m) {
        double t = 0;
        for (double v : m.values()) t += v;
        return t;
    }

    /** What a save carries: the struck bills and the settled ones, as keys and figures side by side (the measure is not saved: the next month reads it again). */
    public static final class State {
        String[] pendingCells, settledCells;
        double[] pendingBills, settledBills;
        /** The rate case; absent in a save from before the tariff. */
        RateCase.State rate;
        public State copy() {
            State c = new State();
            c.rate = rate == null ? null : rate.copy();
            c.pendingCells = pendingCells == null ? null : pendingCells.clone();
            c.settledCells = settledCells == null ? null : settledCells.clone();
            c.pendingBills = pendingBills == null ? null : pendingBills.clone();
            c.settledBills = settledBills == null ? null : settledBills.clone();
            return c;
        }
    }

    public State forSave() {
        State s = new State();
        s.pendingCells = pending.keySet().toArray(new String[0]);
        s.pendingBills = values(pending);
        s.settledCells = settled.keySet().toArray(new String[0]);
        s.settledBills = values(settled);
        s.rate = rate.forSave();
        return s;
    }

    private static double[] values(Map<String, Double> m) {
        double[] out = new double[m.size()];
        int i = 0;
        for (double v : m.values()) out[i++] = v;
        return out;
    }

    /** Puts a save's bills back; null (a save from before PW8) reads empty, so the first month after bills no power and nobody is charged twice. */
    public void restore(State saved) {
        pending.clear();
        settled.clear();
        rate.restore(saved == null ? null : saved.rate);
        if (saved == null) return;
        fill(pending, saved.pendingCells, saved.pendingBills);
        fill(settled, saved.settledCells, saved.settledBills);
    }

    private static void fill(Map<String, Double> into, String[] cells, double[] bills) {
        if (cells == null || bills == null) return;
        for (int i = 0; i < Math.min(cells.length, bills.length); i++)
            if (cells[i] != null && Double.isFinite(bills[i]) && bills[i] > 0) into.put(cells[i], bills[i]);
    }

    /** A currency reform: the bills and the tariff are money, the kW are not. */
    public void redenominate(double scale) {
        pending.replaceAll((cell, bill) -> bill * scale);
        settled.replaceAll((cell, bill) -> bill * scale);
        rate.redenominate(scale);
    }
}
