package ham.citybuildersim;

import ham.citybuildersim.sectors.RealEstate;
import ham.citybuildersim.sectors.Retail;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.function.IntFunction;
import java.util.function.IntToDoubleFunction;

/**
 * Aggregate shared parking pools, rights and leases over the housing stock. One pool per housing recipe (template id):
 * its supply S (standing structures x recipe.sharedParking), the included rights I (standing structures x the sum over
 * dwellings of count x includedParking, reserved whether used or not, whoever holds the title), the bays let L (the sum
 * of the saved leases) and the vacant V = S - I - L, so S = I + L + V with every term nonnegative. Private bays (homes x
 * privateParking) belong to their homes, outside the identity. No bay, car, lease object per space or building id:
 * quantities by pool and by household-lease cohort.
 *
 * WHY (RES4): the recipes carried bays since RES2 and RES3 priced rents net of the separately let parking, but nothing
 * let a bay, billed one or reported a car with nowhere to park (spec-real-estate section 5, decision star 3).
 *
 * The month in one line: a household lease brings cars (door()), the cars beyond its own bays need pool bays, the pool
 * lets what households can pay for to its incumbents first and shares the rest pro rata (allocate()), prices next month's
 * ask on the demand it saw (reprice()), and the facility's carry is recovered from its receipts (settleCommon()).
 */
public final class Parking {
    /** Households in one lease unit of a '#sharing' cell: Game.clearTypedHousing's groups of five. */
    public static final int SHARING_HOUSEHOLDS = 5;
    /** The most households one door may hold in door(): a guard against a runaway lease, far past the census line. */
    public static final double MAX_HOUSEHOLDS_PER_DOOR = 100_000;

    // ---------------------------------------------------------------- records

    /** The bays a (cell, home) cohort has let from its pool: the optional and the extra ones, and what it is billed. */
    public record Lease(String cell, HousingInventory.Key home, double optional, double extra, double bill) {
        public Lease {
            if (cell == null || cell.isBlank() || home == null || !quantity(optional) || !quantity(extra) || !quantity(bill))
                throw new IllegalArgumentException("Invalid parking lease");
        }
        public double bays() { return optional + extra; }
        public Lease scale(double f) { return new Lease(cell, home, optional * f, extra * f, bill * f); }
        public Lease plus(Lease o) {
            if (!cell.equals(o.cell) || !home.equals(o.home)) throw new IllegalArgumentException("Parking leases of different cohorts");
            return new Lease(cell, home, optional + o.optional, extra + o.extra, bill + o.bill);
        }
    }

    /**
     * What one housing lease's households bring: households (actual households, sharing units already multiplied), cars on
     * the lease, bays of their own used, the bays they need from the pool split optional (a home with no bay of its own)
     * and extra (cars past its own bays), and slack = housing budget per household less rent per household (NaN = no
     * budget known = unfunded).
     */
    public record Need(String cell, HousingInventory.Key home, double households, double cars, double privateUsed,
                       double includedUsed, double optional, double extra, double slack) {
        public Need {
            if (cell == null || cell.isBlank() || home == null || !quantity(households) || !quantity(cars)
                    || !quantity(privateUsed) || !quantity(includedUsed) || !quantity(optional) || !quantity(extra)
                    || Double.isInfinite(slack)) throw new IllegalArgumentException("Invalid parking need");
        }
        public double bays() { return optional + extra; }
    }

    /**
     * The capital of ONE structure of a form: homes (what its dwellings' shares carry, RES3's rental capital, which
     * excludes the separately let parking), the optional capital (structure and land the dwellings' shares do not
     * carry), phi (its share of the whole), lettable (the bays the structure lets: shared less included) and perBay.
     */
    public record Capital(double structure, double land, double homes, double optionalStructure, double optionalLand,
                          double optional, double phi, double lettable, double perBay) { }

    /** A pool's saved figures: public mutable fields so Gson saves them as they stand. */
    public static final class PoolState {
        public int recipe;
        public double structures, supply, included, privateBays, privateUsed, includedUsed, lettable, ask, anchor, carry,
                demand, unserved, receipts, commonShare, commonCash, callDue, commonReceived, recovered;
        /** The common share the month's bills were struck at: Real Estate's booking and the settlement split the same bills by it. */
        public double billedShare;
        /** RES4 (REV-RES4 3): the weight of the next car this pool would bay, summed over its leases (households without a car x
         *  the chance an added car needs a pool bay); newCarParking() is these times the asks over the weight, so a reprice
         *  refreshes the buyer's quote without reallocating. */
        public double addedNeed;
        /** REV-RES4 4: what the bank paid this pool's common account on its deposit this month (Parking.creditInterest()): a flow, set every month, 0 when none was paid. */
        public double commonInterest;
        /**
         * HO1 (REV-HO1 4, 5, 6): what the WHOLE facility costs a month where its owners hold it in common: the carry without the property
         * tax, which is assessed on their titles (HomeMarket.Charge), and with the sales tax on the manager's own service, which is
         * `service` of it (the rest is paid to others on their account); and the service in what they still owe (callDue).
         */
        public double commonCarry, service, callService;
        public PoolState() { }
        public PoolState copy() {
            PoolState c = new PoolState();
            c.recipe = recipe; c.structures = structures; c.supply = supply; c.included = included;
            c.privateBays = privateBays; c.privateUsed = privateUsed; c.includedUsed = includedUsed;
            c.lettable = lettable; c.ask = ask; c.anchor = anchor; c.carry = carry; c.demand = demand;
            c.unserved = unserved; c.receipts = receipts; c.commonShare = commonShare; c.commonCash = commonCash;
            c.callDue = callDue; c.commonReceived = commonReceived; c.recovered = recovered; c.billedShare = billedShare;
            c.addedNeed = addedNeed; c.commonInterest = commonInterest;
            c.commonCarry = commonCarry; c.service = service; c.callService = callService;
            return c;
        }
    }

    /** The saved snapshot: the pools, the leases and the month's counters; the three after noHome are the adapter's. */
    public static final class State {
        /** The month struck; Integer.MIN_VALUE until the first allocate. */
        public int month = Integer.MIN_VALUE;
        public List<PoolState> pools = new ArrayList<>();
        public List<Lease> leases = new ArrayList<>();
        public Map<String, Double> unservedByCell = new TreeMap<>();
        public double noSupply, fullPool, pricedOut, noHome, outside, newCarParking;
        /** The households without a car the adapter weighed the next car over (PoolState.addedNeed's denominator). */
        public double newCarWeight;
    }

    /** A read-only view of one pool: every PoolState figure, the bays let (leased), the vacant (supply - included - leased) and the common share the month's bills were struck at. */
    public record Pool(int recipe, double structures, double supply, double included, double privateBays, double privateUsed,
                       double includedUsed, double lettable, double ask, double anchor, double carry, double demand,
                       double unserved, double receipts, double commonShare, double commonCash, double callDue,
                       double commonReceived, double recovered, double leased, double vacant, double billedShare,
                       double commonInterest, double commonCarry, double service, double callService) { }

    /** What one month's common settlement moved: the receipts the common account took in and the carry it paid out, `service` of it the manager's own (taxed), the rest paid to others for it. */
    public record Settlement(double received, double recovered, double service) { }

    /** What one structure's whole project costs a month where its owners hold it in common (PoolState.commonCarry): all of it, and the manager's own service in it. */
    public record CommonCost(double carry, double service) { }

    private static boolean quantity(double n) { return Double.isFinite(n) && n >= 0; }

    // ---------------------------------------------------------------- state

    private int month = Integer.MIN_VALUE;
    private final Map<Integer, PoolState> pools = new TreeMap<>();
    private List<Lease> leases = List.of();

    /** Each cell's bills in one list of leases, a '#sharing' cell's on its owner's too: what billFor() reads. Derived, never saved. */
    private record Bills(List<Lease> of, Map<String, Double> byCell) { }
    private Bills bills = new Bills(null, Map.of());
    private Map<String, Double> unservedByCell = new TreeMap<>();
    private double noSupply, fullPool, pricedOut, noHome, outside, newCarParking, newCarWeight;
    /** The needs the last month() struck from the game, for a measurement (ParkingCheck's fee sensitivity): not saved, empty after a load. */
    private List<Need> lastNeeds = List.of();

    /** The needs the last month() struck: what the households on each lease brought, with their slack. */
    List<Need> lastNeeds() { return lastNeeds; }

    // ---------------------------------------------------------------- pure functions

    /** The household cell a lease's cell belongs to: a sharing key carries its cell's before the '#', as rentFor() reads. */
    static String owner(String cell) {
        int i = cell.indexOf('#');
        return i < 0 ? cell : cell.substring(0, i);
    }

    /** The binomial weights of x cars on a door of k households of car probability p (exact at 0 and 1). */
    private static double[] weights(int k, double p) {
        double[] w = new double[k + 1];
        if (p <= 0) { w[0] = 1; return w; }
        if (p >= 1) { w[k] = 1; return w; }
        double lp = Math.log(p), lq = Math.log1p(-p), choose = 0;
        for (int x = 0; x <= k; x++) {
            if (x > 0) choose += Math.log(k - x + 1) - Math.log(x);
            w[x] = Math.exp(choose + x * lp + (k - x) * lq);
        }
        return w;
    }

    private static double clamp01(double p) { return !(p > 0) ? 0 : Math.min(p, 1); }

    private static void checkRights(double ePrivate, double eIncluded) {
        if (!quantity(ePrivate) || !quantity(eIncluded)) throw new IllegalArgumentException("Invalid parking rights");
    }

    /** The expectations at a whole number k of households on the door. */
    private static double[] doorExact(int k, double p, double ePrivate, double eIncluded) {
        double[] w = weights(k, p);
        double used = 0, included = 0, need = 0;
        for (int x = 0; x <= k; x++) {
            used += w[x] * Math.min(x, ePrivate);
            included += w[x] * Math.min(Math.max(x - ePrivate, 0), eIncluded);
            need += w[x] * Math.max(x - ePrivate - eIncluded, 0);
        }
        return new double[] {used, included, need};
    }

    /**
     * What one door's households do with its bays, per door: X ~ Binomial(k, p) cars on a door of k households;
     * privateUsed(x) = min(x, ePrivate); includedUsed(x) = min(max(x - ePrivate, 0), eIncluded); need(x) = max(x - ePrivate
     * - eIncluded, 0); the expectations over the binomial, returned as {privateUsed, includedUsed, need}. A fractional
     * m = k + f (k = floor) mixes (1 - f) x E_k + f x E_(k+1), so the figure is continuous in the households a door
     * carries. m below 1 is treated as 1 (a lease always has at least a household to a door); p is clamped to [0, 1].
     */
    static double[] door(double m, double p, double ePrivate, double eIncluded) {
        checkRights(ePrivate, eIncluded);
        if (Double.isNaN(m) || Double.isInfinite(m) || m > MAX_HOUSEHOLDS_PER_DOOR) throw new IllegalArgumentException("Invalid households per door");
        if (m < 1) m = 1;
        p = clamp01(p);
        int k = (int) Math.floor(m);
        double f = m - k;
        double[] a = doorExact(k, p, ePrivate, eIncluded);
        if (!(f > 0)) return a;
        double[] b = doorExact(k + 1, p, ePrivate, eIncluded);
        return new double[] {a[0] * (1 - f) + b[0] * f, a[1] * (1 - f) + b[1] * f, a[2] * (1 - f) + b[2] * f};
    }

    /**
     * The probability a car added to a door of m households needs a pool bay: E[need(X + 1)] - E[need(X)], X the cars of
     * the door's OTHER m - 1 households (the same fractional mixing, on m - 1), e = ePrivate + eIncluded the bays the
     * door has of its own. What the next car's parking costs is this times the pool's ask.
     */
    static double addedCarNeed(double m, double p, double e) {
        checkRights(e, 0);
        if (Double.isNaN(m) || Double.isInfinite(m) || m > MAX_HOUSEHOLDS_PER_DOOR) throw new IllegalArgumentException("Invalid households per door");
        double others = Math.max(m, 1) - 1;
        p = clamp01(p);
        int k = (int) Math.floor(others);
        double f = others - k;
        double a = addedExact(k, p, e);
        return f > 0 ? a * (1 - f) + addedExact(k + 1, p, e) * f : a;
    }

    private static double addedExact(int k, double p, double e) {
        double[] w = weights(k, p);
        double sum = 0;
        for (int x = 0; x <= k; x++) sum += w[x] * (Math.max(x + 1 - e, 0) - Math.max(x - e, 0));
        return sum;
    }

    /** The included rights a title carries: the homes held times each home's included bays, so a partial transfer moves them atomically. */
    public static double includedRights(HousingInventory inv, HousingInventory.Key key, HousingInventory.Owner owner,
                                        HousingRecipe.Dwelling d) {
        return inv.owned(key, owner) * d.includedParking();
    }

    /**
     * The capital of ONE structure of form f: its homes' shares of the structure and the land, and the optional rest, the
     * capital of the bays RES3's shares leave out. phi is the optional share of the whole, perBay the optional capital per
     * lettable bay (what the pool's anchor rent is struck on).
     */
    public static Capital capital(HousingForms.Form f, double structure, double land) {
        if (!quantity(structure) || !quantity(land)) throw new IllegalArgumentException("Invalid structure capital");
        HousingRecipe r = f.recipe();
        double homes = 0, structureShare = 0, landShare = 0, included = 0;
        for (int i = 0; i < r.mix().size(); i++) {
            HousingRecipe.Dwelling d = r.mix().get(i);
            homes += d.count() * f.homeCapital(d.id(), structure, land);
            structureShare += d.count() * structure * f.structureShares()[i];
            landShare += d.count() * land * f.landShares()[i];
            included += d.count() * d.includedParking();
        }
        double optionalStructure = Math.max(0, structure - structureShare);
        double optionalLand = Math.max(0, land - landShare);
        double optional = optionalStructure + optionalLand;
        double whole = structure + land;
        double lettable = Math.max(0, r.sharedParking() - included);
        return new Capital(structure, land, homes, optionalStructure, optionalLand, optional,
                whole > 0 ? optional / whole : 0, lettable, lettable > 0 ? optional / lettable : 0);
    }

    /**
     * What the households on one lease bring: count doors of the dwelling d hold households between them, each with a
     * car at probability p. The bays they use of their own (door()) and the bays they need from the pool: optional where
     * the dwelling has no bay of its own, extra where its cars pass the bays it has.
     */
    static Need needOf(String cell, HousingInventory.Key home, HousingRecipe.Dwelling d, double count, double households,
                       double p, double slack) {
        return needOf(cell, home, d, count, households, MAX_HOUSEHOLDS_PER_DOOR, p, slack);
    }

    /**
     * ...where a door of the lease holds at most perDoor of its households. The rest are guests riding on their hosts'
     * doors (RES3c's lodgers, who hold no door of their own), and the bays of a host's door are its hosts': a guest's car
     * needs a pool bay, so its need is p per guest household.
     */
    static Need needOf(String cell, HousingInventory.Key home, HousingRecipe.Dwelling d, double count, double households,
                       double perDoor, double p, double slack) {
        double riding = riding(count, households, perDoor);
        double[] use = door((households - riding) / count, p, d.privateParking(), d.includedParking());
        double need = use[2] * count + riding * clamp01(p);
        boolean noBay = d.privateParking() + d.includedParking() == 0;
        return new Need(cell, home, households, households * clamp01(p), use[0] * count, use[1] * count,
                noBay ? need : 0, noBay ? 0 : need, slack);
    }

    /** The households of a lease past perDoor to each of its count doors: the guests riding on their hosts' doors. */
    static double riding(double count, double households, double perDoor) {
        if (!(perDoor >= 1) || Double.isInfinite(perDoor)) throw new IllegalArgumentException("Invalid households per door");
        return Math.max(0, households - perDoor * count);
    }

    // ---------------------------------------------------------------- the month

    /**
     * Figures by (cell, home) cohort, given back in sorted order (the cell, then the recipe, then the dwelling): the order every sum runs
     * in, so no input order is a priority. HO1 (AP11): the owners' rows are some thousands in a late city, each carried to every cell its
     * own sends households to, and a sorted map compared their names a dozen times for each; here a name is found once and sorted once.
     */
    private static final class Grid<T> {
        private final Map<String, Integer> cellAt = new HashMap<>();
        private final Map<HousingInventory.Key, Integer> homeAt = new HashMap<>();
        private final List<String> cells = new ArrayList<>();
        private final List<HousingInventory.Key> homes = new ArrayList<>();
        private final List<Object[]> rows = new ArrayList<>();
        private final java.util.function.BiFunction<String, HousingInventory.Key, T> make;
        private String lastCell;
        private int last;

        Grid(java.util.function.BiFunction<String, HousingInventory.Key, T> make) { this.make = make; }

        /** The cohort's figures, or null where it has none. */
        @SuppressWarnings("unchecked") T find(String cell, HousingInventory.Key home) {
            Integer c = cellAt.get(cell), h = homeAt.get(home);
            if (c == null || h == null) return null;
            Object[] row = rows.get(c);
            return h < row.length ? (T) row[h] : null;
        }

        /** The cohort's figures, made where it has none yet. */
        @SuppressWarnings("unchecked") T at(String cell, HousingInventory.Key home) {
            if (lastCell == null || !lastCell.equals(cell)) {
                Integer c = cellAt.get(cell);
                if (c == null) { c = rows.size(); cellAt.put(cell, c); cells.add(cell); rows.add(new Object[8]); }
                lastCell = cell; last = c;
            }
            Integer h = homeAt.get(home);
            if (h == null) { h = homes.size(); homeAt.put(home, h); homes.add(home); }
            Object[] row = rows.get(last);
            if (h >= row.length) { row = java.util.Arrays.copyOf(row, Math.max(h + 1, 2 * row.length)); rows.set(last, row); }
            if (row[h] == null) row[h] = make.apply(cell, home);
            return (T) row[h];
        }

        /** Every cohort's figures, in sorted order. */
        @SuppressWarnings("unchecked") List<T> sorted() {
            Integer[] c = new Integer[cells.size()], h = new Integer[homes.size()];
            java.util.Arrays.setAll(c, i -> i);
            java.util.Arrays.setAll(h, i -> i);
            java.util.Arrays.sort(c, java.util.Comparator.comparing(cells::get));
            java.util.Arrays.sort(h, java.util.Comparator.comparingInt((Integer i) -> homes.get(i).recipe()).thenComparing(i -> homes.get(i).dwelling()));
            List<T> out = new ArrayList<>();
            for (int x : c) {
                Object[] row = rows.get(x);
                for (int y : h) if (y < row.length && row[y] != null) out.add((T) row[y]);
            }
            return out;
        }
    }

    /** One cohort's bays while its parts are added up. */
    private static final class Bays {
        final String cell;
        final HousingInventory.Key home;
        double optional, extra, bill;
        Bays(String cell, HousingInventory.Key home) { this.cell = cell; this.home = home; }
        void add(double optional, double extra, double bill) { this.optional += optional; this.extra += extra; this.bill += bill; }
    }

    /** One cohort's working figures inside allocate(). */
    private static final class Slot {
        final String cell;
        final HousingInventory.Key home;
        double fundedOptional, fundedExtra, noSupply, priced, privateUsed, includedUsed, held, retained, leased;
        Slot(String cell, HousingInventory.Key home) { this.cell = cell; this.home = home; }
        double funded() { return fundedOptional + fundedExtra; }
    }

    /** What strike() hands allocate(): the pools as the stock stands. */
    private Map<Integer, PoolState> strike(List<HousingInventory.Stock> stock, IntFunction<Capital> capitals,
                                           IntToDoubleFunction carryPerStructure, IntFunction<CommonCost> commonCost) {
        Map<HousingInventory.Key, Double> perKey = new HashMap<>();
        Map<Integer, HousingRecipe> recipes = new TreeMap<>();
        for (HousingInventory.Stock s : stock) {
            perKey.merge(s.key(), (double) s.structures(), Double::sum);
            recipes.putIfAbsent(s.key().recipe(), s.recipe());
        }
        Map<Integer, Double> structures = new HashMap<>();
        for (var e : perKey.entrySet()) structures.merge(e.getKey().recipe(), e.getValue(), Math::max);
        Map<Integer, PoolState> next = new TreeMap<>();
        for (var e : recipes.entrySet()) {
            int id = e.getKey();
            HousingRecipe r = e.getValue();
            double n = structures.get(id);
            double included = 0, privateBays = 0;
            for (HousingRecipe.Dwelling d : r.mix()) {
                included += n * d.count() * d.includedParking();
                privateBays += n * d.count() * d.privateParking();
            }
            double supply = n * r.sharedParking();
            PoolState old = pools.get(id);
            if (!(supply > 0) && !(privateBays > 0) && old == null) continue;
            Capital cap = capitals.apply(id);
            double lettable = cap == null ? 0 : n * cap.lettable();
            if (cap != null && Math.abs(lettable - (supply - included)) > Math.max(1e-9, FamilyModel.packingRounding(supply)))
                throw new IllegalStateException("Parking pool " + id + ": lettable " + lettable + " is not supply " + supply
                        + " less included " + included);
            PoolState p = old == null ? new PoolState() : old.copy();
            p.recipe = id;
            p.structures = n; p.supply = supply; p.included = included; p.privateBays = privateBays; p.lettable = lettable;
            p.anchor = cap == null ? 0 : cap.perBay() * RealEstate.LANDLORD_YIELD / 12;
            p.carry = cap == null ? 0 : carryPerStructure.applyAsDouble(id) * cap.phi() * n;
            CommonCost common = cap == null || commonCost == null ? null : commonCost.apply(id);
            p.commonCarry = common == null ? p.carry : common.carry() * cap.phi() * n;
            p.service = common == null ? 0 : common.service() * cap.phi() * n;
            if (old == null) p.ask = p.anchor;
            next.put(id, p);
        }
        // A pool whose structures fell to nothing keeps its ask and its common account, with no supply.
        for (var e : pools.entrySet()) if (!next.containsKey(e.getKey())) {
            PoolState p = e.getValue().copy();
            p.structures = 0; p.supply = 0; p.included = 0; p.privateBays = 0; p.lettable = 0; p.anchor = 0; p.carry = 0;
            p.commonCarry = 0; p.service = 0;
            next.put(e.getKey(), p);
        }
        return next;
    }

    /**
     * THE CORE. Strikes each pool from the stock, funds the needs the pool's ask is within the households' slack of, lets
     * the incumbents keep their bays first, shares the vacancy pro rata among the newcomers and bills every bay let at the
     * pool's ask. Everything is struck on locals and swapped in whole, so a refused month leaves the saved state as it was.
     * Needs are summed in (cell, home) order: equivalent needs share pro rata whatever order they came in.
     *
     * @param incumbents the leases the caller already carried along the household route (carry()); they keep their bays
     *                   up to what their need still funds, and up to what a shrunk pool still holds, pro rata
     */
    public void allocate(List<HousingInventory.Stock> stock, IntFunction<Capital> capitals,
                         IntToDoubleFunction carryPerStructure, List<Need> needs, List<Lease> incumbents, int month) {
        allocate(stock, capitals, carryPerStructure, null, needs, incumbents, month);
    }

    /** ...with what a whole project costs its owners in common (null: the same carry, all of it paid to others on their account). */
    public void allocate(List<HousingInventory.Stock> stock, IntFunction<Capital> capitals, IntToDoubleFunction carryPerStructure,
                         IntFunction<CommonCost> commonCost, List<Need> needs, List<Lease> incumbents, int month) {
        Map<Integer, PoolState> next = strike(stock, capitals, carryPerStructure, commonCost);
        // 2. Funded: the pool lets, and the households' slack covers its ask.
        Grid<Slot> slots = new Grid<>(Slot::new);
        for (Need n : needs) {
            Slot s = slots.at(n.cell(), n.home());
            s.privateUsed += n.privateUsed();
            s.includedUsed += n.includedUsed();
            if (!(n.bays() > 0)) continue;
            PoolState p = next.get(n.home().recipe());
            if (p == null || !(p.lettable > 0)) s.noSupply += n.bays();
            else if (!(n.slack() >= p.ask)) s.priced += n.bays();
            else { s.fundedOptional += n.optional(); s.fundedExtra += n.extra(); }
        }
        for (Lease l : incumbents) {
            Slot s = slots.find(l.cell(), l.home());
            if (s != null) s.held += l.bays();
        }
        Map<Integer, List<Slot>> byPool = new TreeMap<>();
        for (Slot s : slots.sorted()) byPool.computeIfAbsent(s.home.recipe(), k -> new ArrayList<>()).add(s);
        double noSupply = 0, fullPool = 0, pricedOut = 0;
        Map<String, Double> unserved = new HashMap<>();
        List<Lease> out = new ArrayList<>();
        for (var e : byPool.entrySet()) {
            PoolState p = next.get(e.getKey());
            List<Slot> list = e.getValue();
            double demand = 0, retained = 0, fresh = 0, privateUsed = 0, includedUsed = 0, poolUnserved = 0;
            for (Slot s : list) {
                s.retained = Math.min(s.held, s.funded());   // 3. incumbents first
                retained += s.retained;
            }
            if (p != null && retained > p.lettable) {                      // the pool shrank under its incumbents: pro rata
                double f = p.lettable / retained;
                retained = 0;
                for (Slot s : list) { s.retained *= f; retained += s.retained; }
            }
            for (Slot s : list) fresh += Math.max(0, s.funded() - s.retained);
            double vacancy = p == null ? 0 : Math.max(0, p.lettable - retained);
            double ratio = fresh > 0 ? Math.min(1, vacancy / fresh) : 0;   // 4. the rest, pro rata
            double leasedSum = 0;
            for (Slot s : list) {
                double extra = Math.max(0, s.funded() - s.retained);
                s.leased = s.retained + extra * ratio;
                double rationed = extra * (1 - ratio);
                fullPool += rationed;
                poolUnserved += rationed + s.priced + s.noSupply;
                noSupply += s.noSupply;
                pricedOut += s.priced;
                double lost = rationed + s.priced + s.noSupply;
                if (lost > 0) unserved.merge(owner(s.cell), lost, Double::sum);
                demand += s.funded();
                privateUsed += s.privateUsed;
                includedUsed += s.includedUsed;
                leasedSum += s.leased;
            }
            if (p == null) continue;
            // 6. Pro rata products may sum an ULP over the pool: round down within the model's bound, never past it.
            if (leasedSum > p.lettable) {
                if (leasedSum - p.lettable > FamilyModel.packingRounding(leasedSum))
                    throw new IllegalStateException("Parking allocation exceeds pool " + p.recipe);
                double f = Math.nextDown(p.lettable / leasedSum);
                for (Slot s : list) s.leased *= f;
            }
            double receipts = 0;
            for (Slot s : list) {                                          // 5. the bays are billed at the pool's ask
                if (!(s.leased > 0)) continue;
                double funded = s.funded();
                double optional = funded > 0 ? s.leased * (s.fundedOptional / funded) : 0;
                double extra = Math.max(0, s.leased - optional);
                double bill = (optional + extra) * p.ask;
                out.add(new Lease(s.cell, s.home, optional, extra, bill));
                receipts += bill;
            }
            p.demand = demand; p.unserved = poolUnserved; p.receipts = receipts;
            // The bills are split between Real Estate and the common account at the share they were struck at, so a facility
            // transferred before the settlement cannot be booked at one share and paid at another.
            p.billedShare = p.commonShare;
            p.privateUsed = privateUsed; p.includedUsed = includedUsed; p.addedNeed = 0;
        }
        for (PoolState p : next.values()) if (!byPool.containsKey(p.recipe)) {
            p.demand = 0; p.unserved = 0; p.receipts = 0; p.privateUsed = 0; p.includedUsed = 0; p.billedShare = p.commonShare;
            p.addedNeed = 0;
        }
        List<Lease> struck = List.copyOf(coalesce(out));
        // REV-RES4 5: each pool's receipts are the sum of its own leases' bills, exactly as the households are billed them
        // (billFor) and as a load checks them (validate()), so Real Estate and the common account share what was billed.
        Map<Integer, Double> billed = billedByPool(struck);
        for (PoolState p : next.values()) p.receipts = billed.getOrDefault(p.recipe, 0.0);
        this.pools.clear();
        this.pools.putAll(next);
        this.leases = struck;
        this.unservedByCell = new TreeMap<>(unserved);
        this.noSupply = noSupply; this.fullPool = fullPool; this.pricedOut = pricedOut;
        this.noHome = 0; this.outside = 0; this.newCarParking = 0; this.newCarWeight = 0;
        this.month = month;                                                // 7.
    }

    /** Each pool's bills, summed over the leases in their order: the one sum allocate(), redenominate() and validate() strike. */
    private static Map<Integer, Double> billedByPool(List<Lease> leases) {
        Map<Integer, Double> sum = new HashMap<>();
        for (Lease l : leases) sum.merge(l.home().recipe(), l.bill(), Double::sum);
        return sum;
    }

    private static List<Lease> coalesce(List<Lease> in) {
        Grid<Bays> merged = new Grid<>(Bays::new);
        for (Lease l : in) merged.at(l.cell(), l.home()).add(l.optional(), l.extra(), l.bill());
        return leasesOf(merged);
    }

    private static List<Lease> leasesOf(Grid<Bays> merged) {
        List<Lease> out = new ArrayList<>();
        for (Bays b : merged.sorted()) if (b.optional + b.extra > 0) out.add(new Lease(b.cell, b.home, b.optional, b.extra, b.bill));
        return out;
    }

    /**
     * Who changes cell this month takes its bays and bill along, by HousingMarket.carry()'s own formula: each cell sends
     * the share of its households the route moves to each cell, and the unmoved stay. Totals are unchanged.
     */
    public static List<Lease> carry(List<Lease> leases, HouseholdBalance.HousingRoute route) {
        Grid<Bays> out = new Grid<>(Bays::new);
        // ...where a cell's go and what part of them: the same for every row of it, and its rows come together
        String of = null;
        List<String> names = new ArrayList<>();
        double[] parts = new double[0];
        double sent = 0;
        boolean stays = true;
        for (Lease l : leases) {
            if (!l.cell().equals(of)) {
                of = l.cell();
                // HO1: an owner cohort's row travels with its cell's households as a lease does, keeping its suffix.
                String suffix = of.endsWith(OWNED) ? OWNED : "";
                String base = suffix.isEmpty() ? of : of.substring(0, of.length() - OWNED.length());
                var to = route.moved().get(base);
                double b = route.before().getOrDefault(base, 0.0);
                names.clear();
                sent = 0;
                stays = to == null || !(b > 0);
                if (!stays) {
                    if (parts.length < to.size()) parts = new double[to.size()];
                    for (var e : to.entrySet()) {
                        double f = Math.min(1 - sent, e.getValue() / b);
                        if (!(f > 0)) continue;
                        sent += f;
                        parts[names.size()] = f;
                        names.add(suffix.isEmpty() ? e.getKey() : e.getKey() + suffix);
                    }
                }
            }
            if (stays) { out.at(of, l.home()).add(l.optional(), l.extra(), l.bill()); continue; }
            for (int k = 0; k < names.size(); k++) out.at(names.get(k), l.home()).add(l.optional() * parts[k], l.extra() * parts[k], l.bill() * parts[k]);
            if (sent < 1) { double f = 1 - sent; out.at(of, l.home()).add(l.optional() * f, l.extra() * f, l.bill() * f); }
        }
        return leasesOf(out);
    }

    /**
     * The housing rule, with its constants: a pool's ask walks (Retail.stickyPrice, at a lease's speed) toward its anchor
     * scaled by the pressure of the funded demand on its lettable bays (RealEstate.SCARCITY_ELASTICITY), and once demand
     * fills the pool (RealEstate.GLUT_PRESSURE) toward at least what its carry needs spread over the bays let. A pool with
     * nothing to let has no target and its ask runs down a lease's twelfth a month.
     */
    public void reprice(double expectedMonthly) {
        for (PoolState p : pools.values()) {
            double pressure = p.lettable > 0 ? p.demand / p.lettable : 1;
            double target = p.anchor * Math.pow(pressure, RealEstate.SCARCITY_ELASTICITY);
            double leased = leasedBays(p.recipe);
            double balanced = p.lettable * RealEstate.GLUT_PRESSURE;
            if (p.demand >= balanced - FamilyModel.packingRounding(balanced) && leased > 0) target = Math.max(target, p.carry / leased);
            p.ask = target > 0 ? Retail.stickyPrice(p.ask, target, expectedMonthly, 1.0 / RealEstate.LEASE_MONTHS)
                    : Math.max(0, p.ask * (1 - 1.0 / RealEstate.LEASE_MONTHS));
        }
        // REV-RES4 3: the next car's quote at the asks just struck, so next month's buyer weighs the fee the allocation will bill.
        if (newCarWeight > 0) newCarParking = newCarQuote();
    }

    /** The ask the next car would pay: each pool's added need at its ask (a pool with nothing to let asks nothing), over the weight. */
    private double newCarQuote() {
        if (!(newCarWeight > 0)) return 0;
        double weighted = 0;
        for (PoolState p : pools.values()) if (p.lettable > 0) weighted += p.addedNeed * p.ask;
        return weighted / newCarWeight;
    }

    // ---------------------------------------------------------------- bills, receipts, the common account

    /**
     * What a household cell pays a month per door: the bills of its leases (a '#sharing' cell's too) over its doors.
     *
     * Read from the cells' sums, struck once a list of leases (KT4, 2026-11-30): the list is never changed, only put in another's place, so the sums
     * are its own for as long as it is the list in force. WHY: every call scanned every lease, and a household statement calls it for each cell of its
     * row: Household money draws several hundred statements, and at month 2,229 the scans were 37 of its redraw's 39 ms.
     */
    public double billFor(String cell, double count) {
        if (!(count > 0)) return 0;
        Bills struck = bills;
        if (struck.of() != leases) bills = struck = new Bills(leases, billsByCell(leases));
        return struck.byCell().getOrDefault(cell, 0.0) / count;
    }

    /** Each cell's bills, summed over the leases in their order: a lease is billed to its own cell and, as "A#sharing" is to "A", to every cell its name opens with before a '#'. */
    private static Map<String, Double> billsByCell(List<Lease> leases) {
        Map<String, Double> sum = new HashMap<>();
        for (Lease l : leases) {
            String cell = l.cell();
            for (int at = cell.indexOf('#'); at >= 0; at = cell.indexOf('#', at + 1)) sum.merge(cell.substring(0, at), l.bill(), Double::sum);
            sum.merge(cell, l.bill(), Double::sum);
        }
        return sum;
    }

    /** Every bill of the month. */
    public double receipts() {
        double sum = 0;
        for (Lease l : leases) sum += l.bill();
        return sum;
    }

    /** One pool's bills of the month. */
    public double receipts(int recipe) {
        PoolState p = pools.get(recipe);
        return p == null ? 0 : p.receipts;
    }

    /** What Real Estate books: each pool's receipts less the share of the facility its common account holds. */
    public double realEstateReceipts() {
        double sum = 0;
        for (PoolState p : pools.values()) sum += (1 - p.billedShare) * p.receipts;
        return sum;
    }

    /**
     * Once a month, at the household settlement: each pool's common account takes its share of the receipts and pays its
     * share of the facility's carry (commonCarry) as far as its cash goes, and what it cannot pay it owes (callDue), which the
     * owners' fees pay with the homes' own (HomeMarket.settleCommon()). The caller pays the recovered total to Real Estate as
     * upkeep sold, the service in it as its own sale.
     */
    public Settlement settleCommon() {
        double received = 0, recovered = 0, service = 0;
        for (PoolState p : pools.values()) {
            p.commonReceived = 0; p.recovered = 0;
            if (!(p.billedShare > 0)) continue;
            double in = p.billedShare * p.receipts;
            p.commonCash += in;
            double due = p.billedShare * p.commonCarry, own = p.billedShare * p.service;
            double paid = Math.min(p.commonCash, due), ownPaid = due > 0 ? own * (paid / due) : 0;
            p.commonCash -= paid;
            p.callDue += due - paid;
            p.callService += own - ownPaid;
            p.commonReceived = in; p.recovered = paid;
            received += in; recovered += paid; service += ownPaid;
        }
        return new Settlement(received, recovered, service);
    }

    /** What a pool's common account still owes Real Estate, down by a payment its owners' account made (HO1: the facility's deficit is the owners' to pay); returns the service in what was paid. */
    public double payCall(int recipe, double amount) {
        PoolState p = pools.get(recipe);
        if (p == null || !(amount > 0) || !Double.isFinite(amount) || !(p.callDue > 0)) return 0;
        double share = Math.min(1, amount / p.callDue), service = p.callService * share;
        p.callDue = share == 1 ? 0 : Math.max(0, p.callDue - amount);
        p.callService = share == 1 ? 0 : p.callService - service;
        return service;
    }

    /** Moves a fraction of the WHOLE facility to its common account: 0 <= fraction <= 1 - commonShare, else refused with no change. */
    public void transferToCommon(int recipe, double fraction) {
        PoolState p = pools.get(recipe);
        if (p == null) throw new IllegalArgumentException("No parking pool " + recipe);
        if (!(fraction >= 0) || fraction > 1 - p.commonShare + FamilyModel.packingRounding(1))
            throw new IllegalArgumentException("Cannot transfer " + fraction + " of a facility held " + p.commonShare + " in common");
        p.commonShare = Math.min(1, p.commonShare + fraction);
    }

    /**
     * Sets the share of the WHOLE facility its common account holds, up or down (HO1: the owners' weight share changes with every
     * closing, in either direction): 0 to 1, else refused with no change. A recipe with no pool has no facility to share.
     */
    public void setCommonShare(int recipe, double share) {
        PoolState p = pools.get(recipe);
        if (p == null) throw new IllegalArgumentException("No parking pool " + recipe);
        if (!(share >= 0) || share > 1 + FamilyModel.packingRounding(1)) throw new IllegalArgumentException("Cannot hold " + share + " of a facility in common");
        p.commonShare = Math.min(1, share);
    }

    /**
     * Draws cash out of a pool's common account, no more than it holds (HO1: the parking surplus that pays the homes' common bill
     * before the owners are asked); returns what was drawn. The caller pays it on: the money stays counted, it only moves.
     */
    public double drawCommon(int recipe, double amount) {
        PoolState p = pools.get(recipe);
        if (p == null || !(amount > 0) || !Double.isFinite(amount)) return 0;
        double drawn = Math.min(amount, p.commonCash);
        p.commonCash -= drawn;
        return drawn;
    }

    /**
     * The expected monthly parking bill per household of a class at its pool's ask: the bays its doors need from the pool
     * (door()) over its households, times the ask; 0 where the pool has nothing to let. What an underwriter reads.
     */
    public double quote(HousingInventory.Key home, HousingRecipe.Dwelling d, double carsPerHousehold, double householdsPerDoor) {
        PoolState p = pools.get(home.recipe());
        if (p == null || !(p.lettable > 0)) return 0;
        double m = Math.max(1, householdsPerDoor);
        return p.ask * door(m, carsPerHousehold, d.privateParking(), d.includedParking())[2] / m;
    }

    // ---------------------------------------------------------------- reads

    private double leasedBays(int recipe) {
        double sum = 0;
        for (Lease l : leases) if (l.home().recipe() == recipe) sum += l.bays();
        return sum;
    }

    private Pool view(PoolState s) {
        double leased = leasedBays(s.recipe);
        return new Pool(s.recipe, s.structures, s.supply, s.included, s.privateBays, s.privateUsed, s.includedUsed,
                s.lettable, s.ask, s.anchor, s.carry, s.demand, s.unserved, s.receipts, s.commonShare, s.commonCash,
                s.callDue, s.commonReceived, s.recovered, leased, Math.max(0, s.supply - s.included - leased), s.billedShare,
                s.commonInterest, s.commonCarry, s.service, s.callService);
    }

    public List<Pool> pools() {
        List<Pool> out = new ArrayList<>();
        for (PoolState s : pools.values()) out.add(view(s));
        return out;
    }
    public Pool pool(int recipe) { PoolState s = pools.get(recipe); return s == null ? null : view(s); }
    public List<Lease> leases() { return leases; }
    public Map<String, Double> unservedByCell() { return new TreeMap<>(unservedByCell); }
    public double noSupply() { return noSupply; }
    public double fullPool() { return fullPool; }
    public double pricedOut() { return pricedOut; }
    public double noHome() { return noHome; }
    public double outside() { return outside; }
    public int month() { return month; }
    /** The cars-with-nowhere-to-park cost a new car would add: set by the adapter, saved. */
    public double newCarParking() { return newCarParking; }
    public void setNewCarParking(double v) {
        if (!quantity(v)) throw new IllegalArgumentException("Invalid parking figure");
        newCarParking = v;
    }
    public void setNoHome(double v) {
        if (!quantity(v)) throw new IllegalArgumentException("Invalid parking figure");
        noHome = v;
    }
    public void setOutside(double v) {
        if (!quantity(v)) throw new IllegalArgumentException("Invalid parking figure");
        outside = v;
    }
    /** What the common accounts hold, all of it on deposit with the bank: a trust account is a deposit, counted in M2 and in the bank's funding (Game.getSectorDeposits()), though it is not Real Estate's cash to spend. */
    public double commonCash() {
        double sum = 0;
        for (PoolState p : pools.values()) sum += p.commonCash;
        return sum;
    }

    /**
     * The bank's interest on the common accounts' deposits (REV-RES4 4): credited to each pool in proportion to its cash, never
     * to Real Estate's, and recorded per pool as the month's commonInterest. Every month calls it, with 0 when the bank paid
     * nothing, so a month with none leaves no figure of the last; returns what was credited (0 when no account holds cash).
     */
    public double creditInterest(double interest) {
        double total = commonCash(), credited = 0;
        boolean pay = interest > 0 && total > 0;
        for (PoolState p : pools.values()) {
            p.commonInterest = pay ? interest * p.commonCash / total : 0;
            p.commonCash += p.commonInterest;
            credited += p.commonInterest;
        }
        return credited;
    }

    /** The interest the common accounts were credited this month. */
    public double commonInterest() {
        double sum = 0;
        for (PoolState p : pools.values()) sum += p.commonInterest;
        return sum;
    }
    public double callDue() {
        double sum = 0;
        for (PoolState p : pools.values()) sum += p.callDue;
        return sum;
    }

    // ---------------------------------------------------------------- save

    public State forSave() {
        State s = new State();
        s.month = month;
        for (PoolState p : pools.values()) s.pools.add(p.copy());
        s.leases = new ArrayList<>(leases);
        s.unservedByCell = new TreeMap<>(unservedByCell);
        s.noSupply = noSupply; s.fullPool = fullPool; s.pricedOut = pricedOut;
        s.noHome = noHome; s.outside = outside; s.newCarParking = newCarParking; s.newCarWeight = newCarWeight;
        return s;
    }

    private static boolean finiteQuantities(double... v) {
        for (double n : v) if (!quantity(n)) return false;
        return true;
    }

    /** Refuses the whole snapshot on the first thing wrong with it: a load never half-applies. */
    private static void validate(State s) {
        Map<Integer, PoolState> seen = new TreeMap<>();
        if (s.pools != null) for (PoolState p : s.pools) {
            if (p == null || seen.put(p.recipe, p) != null || !finiteQuantities(p.structures, p.supply, p.included,
                    p.privateBays, p.privateUsed, p.includedUsed, p.lettable, p.ask, p.anchor, p.carry, p.demand,
                    p.unserved, p.receipts, p.commonShare, p.commonCash, p.callDue, p.commonReceived, p.recovered, p.addedNeed, p.commonInterest,
                    p.commonCarry, p.service, p.callService)
                    || p.commonShare > 1 || !(p.billedShare >= 0) || p.billedShare > 1) throw new IllegalArgumentException("Invalid parking pool in snapshot");
            // REV-RES4 5: the bays let are the supply less the included rights, as allocate() strikes them (a form Parking has no
            // capital for lets none and asks nothing).
            double lettable = Math.max(0, p.supply - p.included), tolerance = Math.max(1e-9, FamilyModel.packingRounding(p.supply));
            // ...and never more rights than bays, before the clamp, or an all-included pool would hold I > S with nothing to let
            // and S = I + L + V could not hold (REV-RES4's second look; a recipe refuses it too, HousingRecipe).
            if (p.included > p.supply + tolerance)
                throw new IllegalArgumentException("Parking pool " + p.recipe + ": included rights exceed its supply");
            if (Math.abs(p.lettable - lettable) > tolerance && !(p.lettable == 0 && p.anchor == 0))
                throw new IllegalArgumentException("Parking pool " + p.recipe + ": lettable is not supply less included");
        }
        Map<Integer, Double> leased = new HashMap<>();
        if (s.leases != null) for (Lease l : s.leases) {
            if (l == null || !seen.containsKey(l.home().recipe())) throw new IllegalArgumentException("Parking lease without a pool");
            leased.merge(l.home().recipe(), l.bays(), Double::sum);
        }
        // REV-RES4 5: a pool's receipts are exactly its leases' bills (allocate() strikes them so), or Real Estate and the common
        // account would share another sum than the households were billed.
        Map<Integer, Double> billed = billedByPool(s.leases == null ? List.of() : s.leases);
        for (PoolState p : seen.values()) if (p.receipts != billed.getOrDefault(p.recipe, 0.0))
            throw new IllegalArgumentException("Parking pool " + p.recipe + ": receipts are not its leases' bills");
        for (var e : leased.entrySet()) {
            double lettable = seen.get(e.getKey()).lettable;
            if (e.getValue() > lettable + Math.max(1e-9, FamilyModel.packingRounding(lettable)))
                throw new IllegalArgumentException("Parking leases exceed pool " + e.getKey());
        }
        if (s.unservedByCell != null) for (var e : s.unservedByCell.entrySet())
            if (e.getKey() == null || e.getValue() == null || !quantity(e.getValue())) throw new IllegalArgumentException("Invalid unserved parking");
        if (!finiteQuantities(s.noSupply, s.fullPool, s.pricedOut, s.noHome, s.outside, s.newCarParking, s.newCarWeight))
            throw new IllegalArgumentException("Invalid parking counters");
    }

    /** Replaces the state with a snapshot, validated whole first; null resets. */
    public void restore(State s) {
        if (s == null) { reset(); return; }
        validate(s);
        pools.clear();
        lastNeeds = List.of();
        if (s.pools != null) for (PoolState p : s.pools) pools.put(p.recipe, p.copy());
        leases = s.leases == null ? List.of() : List.copyOf(s.leases);
        unservedByCell = s.unservedByCell == null ? new TreeMap<>() : new TreeMap<>(s.unservedByCell);
        month = s.month;
        noSupply = s.noSupply; fullPool = s.fullPool; pricedOut = s.pricedOut;
        noHome = s.noHome; outside = s.outside; newCarParking = s.newCarParking; newCarWeight = s.newCarWeight;
    }

    public void reset() {
        pools.clear();
        leases = List.of();
        lastNeeds = List.of();
        unservedByCell = new TreeMap<>();
        month = Integer.MIN_VALUE;
        noSupply = 0; fullPool = 0; pricedOut = 0; noHome = 0; outside = 0; newCarParking = 0; newCarWeight = 0;
    }

    /** A redenomination: every money figure moves by the scale and no quantity does. */
    public void redenominate(double scale) {
        if (!(scale > 0) || !Double.isFinite(scale)) throw new IllegalArgumentException("Invalid redenomination");
        for (PoolState p : pools.values()) {
            p.ask *= scale; p.anchor *= scale; p.carry *= scale; p.receipts *= scale; p.commonCash *= scale;
            p.callDue *= scale; p.commonReceived *= scale; p.recovered *= scale; p.commonInterest *= scale;
            p.commonCarry *= scale; p.service *= scale; p.callService *= scale;
        }
        List<Lease> next = new ArrayList<>();
        for (Lease l : leases) next.add(new Lease(l.cell(), l.home(), l.optional(), l.extra(), l.bill() * scale));
        leases = List.copyOf(next);
        // REV-RES4 5: the receipts stay the sum of the scaled bills, the figure a load checks them against.
        Map<Integer, Double> billed = billedByPool(leases);
        for (PoolState p : pools.values()) p.receipts = billed.getOrDefault(p.recipe, 0.0);
        newCarParking *= scale;
    }

    // ---------------------------------------------------------------- the game adapter

    /**
     * Strikes the month from the game: every housing lease's households bring cars (door()), the pool lets them bays
     * (allocate()), and the cars no bay and no home holds are counted: noHome (cars of cells with no lease to park on),
     * outside (cars of the cells that never lease: owners, orphans, prisoners) and newCarParking (the pool ask a new car
     * would pay, weighed by the households without a car yet). The households' budget is the demand a sharing cell's own
     * key names per unit of five, else its owner cell's per household.
     */
    public void month(Game game, HouseholdBalance.HousingRoute route) {
        month(game, route, Map.of());
    }

    /** The suffix of a cell's OWNER cohort in the leases: the households that live in the homes they own, whose cars lease bays as renters' do (HO1). */
    public static final String OWNED = "#own";

    /**
     * ...with every household cell's housing budget (HouseholdBalance.strikeHousingBudgets(), per household before any housing cost), so that
     * a cell whose households all own, which brings no renting demand, has a budget for its owners' rows. HO1: each owner cohort (a cell's
     * households that own homes of one class, one household to a home) is a row of its own, "cell#own", with no rent: its cars use the
     * home's private and included bays (door()) and lease the rest from the pool at the ask like a renter's, and its slack is the budget less
     * what its home costs its owner a month (HouseholdBalance.ownerCohorts()). Owners hold the home's rights; they lease no door.
     */
    public void month(Game game, HouseholdBalance.HousingRoute route, Map<String, Double> housingBudgets) {
        var bm = game.getBuildingManager();
        var em = game.getEconomyManager();
        var market = game.getSectors().realEstate().housingMarket();
        var balance = game.getHouseholdBalance();
        List<HousingInventory.Stock> stock = bm.getHousingInventory().stock();
        Map<Integer, BuildingsTemplate> templates = new HashMap<>();
        for (BuildingsTemplate t : bm.getTemplates()) templates.putIfAbsent(t.getId(), t);
        IntFunction<Capital> capitals = id -> {
            HousingForms.Form f = HousingForms.of(id);
            BuildingsTemplate t = templates.get(id);
            if (f == null || t == null) return null;
            // HousingMarket.quote()'s own bases: the structure at market value and the plot at its zone's price.
            return capital(f, Math.max(0, em.housingStructureValue(t)), Math.max(0, em.housingLandValue(t)));
        };
        IntToDoubleFunction carryPer = id -> templates.get(id) == null ? 0 : em.housingCarry(templates.get(id));
        IntFunction<CommonCost> commonPer = id -> {
            if (templates.get(id) == null) return null;
            EconomyManager.CarryParts p = em.housingCarryParts(templates.get(id));
            double service = em.managementBill(p.payroll());
            // PW8: no power in it: the households pay their homes' draw to the utility (HomePower), the garage's with it, and Real Estate the lamp-lit share.
            return new CommonCost(p.repairs() + p.water() + service, service);
        };
        Map<String, Double> budgets = new HashMap<>();
        for (HousingChoice.Demand d : market.demands()) budgets.put(d.key(), d.budget());
        Map<HousingInventory.Key, HousingRecipe.Dwelling> dwellings = new HashMap<>();
        for (HousingInventory.Stock s : stock) dwellings.put(s.key(), s.dwelling());

        List<Need> needs = new ArrayList<>();
        List<double[]> added = new ArrayList<>();                      // per need: households, p, m, e
        Map<String, Double> carsOn = new HashMap<>();
        for (HousingChoice.Lease l : market.leases()) {
            HousingRecipe.Dwelling d = dwellings.get(l.home());
            if (d == null || !(l.count() > 0)) continue;
            String owner = owner(l.cell());
            Household h = balance.cellByKey(owner);
            double p = h == null ? 0 : clamp01(h.cars());
            int unit = l.cell().endsWith("#sharing") ? SHARING_HOUSEHOLDS : 1;
            double households = l.households() * unit;
            if (!(households > 0)) continue;
            // Two to a share (HousingChoice.Lease): the households past it are guests on their hosts' doors (needOf).
            double perDoor = 2.0 * unit, riding = riding(l.count(), households, perDoor), m = (households - riding) / l.count();
            Double budget = budgets.get(l.cell());
            double perHousehold = budget != null ? budget / unit : budgets.containsKey(owner) ? budgets.get(owner) : Double.NaN;
            double slack = Double.isNaN(perHousehold) ? Double.NaN : perHousehold - l.bill() / households;
            needs.add(needOf(l.cell(), l.home(), d, l.count(), households, perDoor, p, slack));
            added.add(new double[] {households, p, m, d.privateParking() + d.includedParking(), riding / households});
            carsOn.merge(owner, households * p, Double::sum);
        }
        // HO1: the owners' rows, no rent and the home's own bays first, the budget what is left after the owner's bills.
        String of = null, own = null;
        double cars = 0;
        Double budget = null;
        for (HouseholdBalance.OwnerCohort o : balance.ownerCohorts()) {
            HousingRecipe.Dwelling d = dwellings.get(o.home());
            if (d == null) continue;
            if (!o.cell().equals(of)) {                                // a cell's cohorts come together
                of = o.cell(); own = of + OWNED;
                Household h = balance.cellByKey(of);
                cars = h == null ? 0 : clamp01(h.cars());
                budget = housingBudgets.get(of);
                if (budget == null) budget = budgets.get(of);
            }
            double slack = budget == null ? Double.NaN : budget - o.billPerHome();
            needs.add(needOf(own, o.home(), d, o.homes(), o.homes(), 2.0, cars, slack));
            added.add(new double[] {o.homes(), cars, 1, d.privateParking() + d.includedParking(), 0});
            carsOn.merge(of, o.homes() * cars, Double::sum);
        }
        allocate(stock, capitals, carryPer, commonPer, needs, carry(leases, route), game.getMonth());
        lastNeeds = List.copyOf(needs);

        // REV-RES4 3: the next car's need is kept by pool (addedNeed) and priced at the asks in newCarQuote(), so reprice() can
        // refresh the quote at the asks it strikes, without reallocating.
        double weight = 0;
        for (int i = 0; i < needs.size(); i++) {
            double[] a = added.get(i);
            PoolState p = pools.get(needs.get(i).home().recipe());
            double w = a[0] * (1 - a[1]);
            weight += w;
            if (p != null) p.addedNeed += w * ((1 - a[4]) * addedCarNeed(a[2], a[1], a[3]) + a[4]);
        }
        newCarWeight = weight;
        newCarParking = newCarQuote();
        double homeless = 0, away = 0;
        for (Household h : balance.cells()) {
            if (h instanceof OwnerHousehold || h instanceof OrphanHousehold || h instanceof PrisonerHousehold) away += h.totalCars();
            else homeless += Math.max(0, h.totalCars() - carsOn.getOrDefault(h.key(), 0.0));
        }
        noHome = homeless;
        outside = away;
    }
}
