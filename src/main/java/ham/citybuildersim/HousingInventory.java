package ham.citybuildersim;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.LongSupplier;
import java.util.function.Supplier;

/**
 * Aggregate housing titles, occupants and listings over the physical stacks.
 * WHY (RES2): listings and titles partition existing homes; neither creates
 * structures. One equivalent service cohort per recipe is sufficient until
 * HO1 introduces differing obligations. No row depends on represented count.
 */
public final class HousingInventory {
    /** The founding places are an endowment, without saleable front doors. */
    public static final int FOUNDING_PLACES = 100;
    public enum Owner { REAL_ESTATE, HOUSEHOLD, ESTATE, OUTBOUND }
    public record Key(int recipe, String dwelling) { }
    public record Stock(Key key, HousingRecipe recipe, HousingRecipe.Dwelling dwelling,
                        long structures, long pipelineStructures) {
        public double homes() { return (double) structures * dwelling.count(); }
        public double pipeline() { return (double) pipelineStructures * dwelling.count(); }
    }
    public record Allocation(double structure, double land, double collateral) { }

    /** A saved class/owner cohort. RE's ownership is the physical residual. */
    public static final class Holding {
        public int recipe;
        public String dwelling;
        public Owner owner;
        public double owned, occupied, listedVacant, listedOccupied;
        public Holding() { }
        Holding(Key key, Owner owner) { recipe = key.recipe(); dwelling = key.dwelling(); this.owner = owner; }
        Holding copy() {
            Holding h = new Holding(new Key(recipe, dwelling), owner);
            h.owned = owned; h.occupied = occupied;
            h.listedVacant = listedVacant; h.listedOccupied = listedOccupied;
            return h;
        }
    }

    private final Supplier<List<BuildingsStacks>> stacks;
    private final LongSupplier endowments;
    private final Map<Key, Map<Owner, Holding>> holdings = new LinkedHashMap<>();

    HousingInventory(Supplier<List<BuildingsStacks>> stacks, LongSupplier endowments) {
        this.stacks = stacks; this.endowments = endowments;
    }

    /** Physical recipe/service cohorts, including sites; a read never caches or trades. */
    public List<Stock> stock() {
        List<Stock> result = new ArrayList<>();
        for (BuildingsStacks s : stacks.get()) {
            HousingRecipe r = s.getBuilding().getHousingRecipe();
            if (r == null) continue;
            for (HousingRecipe.Dwelling d : r.mix()) result.add(new Stock(
                    new Key(s.getBuilding().getId(), d.id()), r, d, s.getQuantity(), s.getUnderConstruction()));
        }
        if (result.size() > HousingRecipe.MAX_CLASSES) throw new IllegalStateException("Housing class budget exceeded");
        return List.copyOf(result);
    }

    /** One class of stock(), the first of its key, without the list of the others. */
    private Stock stock(Key key) {
        if (key != null) {
            // where the building last stood in the list is looked at first, and the list is searched only if it is another there now
            List<BuildingsStacks> all = stacks.get();
            int id = key.recipe(), at = id >= 0 && id < place.length ? place[id] : -1;
            if (at < 0 || at >= all.size() || all.get(at).getBuilding().getId() != id) {
                at = -1;
                for (int i = 0; i < all.size() && at < 0; i++) if (all.get(i).getBuilding().getId() == id) at = i;
                if (at >= 0 && id >= 0 && id < PLACES) {
                    if (id >= place.length) place = java.util.Arrays.copyOf(place, id + 1);
                    place[id] = at;
                }
            }
            HousingRecipe r = at < 0 ? null : all.get(at).getBuilding().getHousingRecipe();
            if (r != null) for (HousingRecipe.Dwelling d : r.mix()) if (d.id().equals(key.dwelling()))
                return new Stock(key, r, d, all.get(at).getQuantity(), all.get(at).getUnderConstruction());
        }
        throw new IllegalArgumentException("Unknown housing class " + key);
    }
    /** Where each building stood in the list of stacks when it was last looked for (0 until then: checked at every use), for ids under PLACES. */
    private int[] place = new int[0];
    private static final int PLACES = 1 << 16;
    private Holding held(Key key, Owner owner) {
        Map<Owner, Holding> row = holdings.get(key);
        return row == null ? null : row.get(owner);
    }
    private Holding writable(Key key, Owner owner) {
        return holdings.computeIfAbsent(key, k -> new LinkedHashMap<>())
                .computeIfAbsent(owner, o -> new Holding(key, o));
    }
    private static void quantity(double n) {
        if (!Double.isFinite(n) || n < 0) throw new IllegalArgumentException("Invalid housing quantity");
    }
    private static double tolerance(double n) { return Math.max(1e-9, Math.ulp(n) * 16); }

    public double owned(Key key, Owner owner) {
        if (owner == null) throw new IllegalArgumentException("Missing owner");
        if (owner != Owner.REAL_ESTATE) {
            Holding h = held(key, owner);
            if (h == null) stock(key);                                        // ...which refuses a class that is none
            return h == null ? 0 : h.owned;
        }
        double homes = stock(key).homes();
        for (Owner o : Owner.values()) if (o != Owner.REAL_ESTATE) {
            Holding h = held(key, o);
            if (h != null) homes -= h.owned;
        }
        return Math.max(0, homes);
    }
    public double occupied(Key key, Owner owner) {
        Holding h = held(key, owner);
        return h == null ? 0 : h.occupied;
    }
    public double vacant(Key key, Owner owner) { return Math.max(0, owned(key, owner) - occupied(key, owner)); }
    public double listed(Key key, Owner owner, boolean occupied) {
        Holding h = held(key, owner);
        return h == null ? 0 : occupied ? h.listedOccupied : h.listedVacant;
    }
    public long foundingCapacity() { return Math.multiplyExact(FOUNDING_PLACES, endowments.getAsLong()); }
    public long homes() {
        long total = 0;
        for (Stock s : stock()) total += s.structures() * s.dwelling().count();
        return total;
    }
    public long pipelineHomes() {
        long total = 0;
        for (Stock s : stock()) total += s.pipelineStructures() * s.dwelling().count();
        return total;
    }
    public long capacity() {
        long total = foundingCapacity();
        // Legacy mod templates can have a rounded door size: keep their declared capacity.
        for (BuildingsStacks s : stacks.get()) if (s.getBuilding().getHousingRecipe() != null)
            total += s.getQuantity() * s.getBuilding().getCapacity();
        return total;
    }
    /** The RE portfolio includes its sites, but never the founding endowment. */
    public double ownedCapacity(Owner owner, boolean includePipeline) {
        double total = 0;
        for (BuildingsStacks stack : stacks.get()) {
            BuildingsTemplate t = stack.getBuilding();
            HousingRecipe r = t.getHousingRecipe();
            if (r == null) continue;
            if (owner == Owner.REAL_ESTATE) {
                total += (stack.getQuantity() + (includePipeline ? stack.getUnderConstruction() : 0)) * (double) t.getCapacity();
                for (HousingRecipe.Dwelling d : r.mix()) for (Owner o : Owner.values()) if (o != owner)
                    total -= owned(new Key(t.getId(), d.id()), o) * d.capacity() * t.getCapacity() / r.capacity();
            } else for (HousingRecipe.Dwelling d : r.mix())
                total += owned(new Key(t.getId(), d.id()), owner) * d.capacity() * t.getCapacity() / r.capacity();
        }
        return total;
    }
    public long[] homesBySize() {
        int widest = 1;
        List<Stock> rows = stock();
        for (Stock s : rows) widest = Math.max(widest, s.dwelling().capacity());
        long[] result = new long[widest + 1];
        for (Stock s : rows) result[s.dwelling().capacity()] += s.structures() * s.dwelling().count();
        return result;
    }

    /** Explicit occupancy input; listings cannot exceed either occupied or vacant stock. */
    public void occupy(Key key, Owner owner, double amount) {
        quantity(amount);
        double own = owned(key, owner);
        Holding h = held(key, owner);
        if (amount > own || (h != null && (h.listedOccupied > amount || h.listedVacant > own - amount)))
            throw new IllegalArgumentException("Occupancy conflicts with stock/listings");
        writable(key, owner).occupied = amount;
        coalesce(key);
    }
    public void list(Key key, Owner owner, double vacant, double occupied) {
        quantity(vacant); quantity(occupied);
        if (vacant > vacant(key, owner) || occupied > occupied(key, owner))
            throw new IllegalArgumentException("Listing exceeds existing stock");
        Holding h = writable(key, owner);
        h.listedVacant = vacant; h.listedOccupied = occupied;
        coalesce(key);
    }

    /** Atomic title transfer, retaining the stated occupied quantity; no money or physical work. */
    public void transfer(Key key, Owner from, Owner to, double amount, double occupied) {
        quantity(amount); quantity(occupied);
        if (from == null || to == null || occupied > amount
                || occupied > occupied(key, from) || amount - occupied > vacant(key, from))
            throw new IllegalArgumentException("Transfer exceeds source holding");
        if (from == to || amount == 0) return;
        double source = owned(key, from), target = owned(key, to);
        Holding a = writable(key, from), b = writable(key, to);
        a.owned = from == Owner.REAL_ESTATE ? 0 : source - amount;
        b.owned = to == Owner.REAL_ESTATE ? 0 : target + amount;
        a.occupied -= occupied; b.occupied += occupied;
        // Accepted quantities leave the seller's offered subset; a buyer does not inherit an offer.
        a.listedOccupied = Math.max(0, a.listedOccupied - occupied);
        a.listedVacant = Math.max(0, a.listedVacant - (amount - occupied));
        coalesce(key);
    }

    /** Fixed title weights partition actual project books/collateral for a later funded sale. */
    public Allocation allocate(Key key, Owner owner, double amount,
                               double structure, double land, double collateral) {
        quantity(amount); quantity(structure); quantity(land); quantity(collateral);
        Stock s = stock(key);
        if (amount > owned(key, owner)) throw new IllegalArgumentException("Allocation exceeds title");
        double weight = s.structures() * s.recipe().costWeight();
        double fraction = weight > 0 ? amount * s.dwelling().costWeight() / weight : 0;
        return new Allocation(structure * fraction, land * fraction, collateral * fraction);
    }

    /** Legacy match input by size, distributed evenly across equivalent class doors.
     * BO1-H/RES3 replace the match, including the owner-family seeker group, at this seam.
     */
    public void match(double[] occupiedBySize) {
        long[] doors = homesBySize();
        List<Stock> rows = stock();
        double[] retained = new double[doors.length], available = new double[doors.length];
        for (double wanted : occupiedBySize) quantity(wanted);
        // Existing occupants consume demand before the remaining RE doors share it.
        // Subtracting them after each class's share overbooks equal-size classes.
        for (Stock s : rows) {
            int size = s.dwelling().capacity();
            for (Owner o : Owner.values()) if (o != Owner.REAL_ESTATE) retained[size] += occupied(s.key(), o);
            available[size] += owned(s.key(), Owner.REAL_ESTATE);
        }
        for (Stock s : rows) {
            int size = s.dwelling().capacity();
            double wanted = size < occupiedBySize.length ? occupiedBySize[size] : 0;
            double remaining = Math.max(0, wanted - retained[size]);
            double own = owned(s.key(), Owner.REAL_ESTATE);
            double amount = available[size] > 0 ? remaining * own / available[size] : 0;
            Holding h = writable(s.key(), Owner.REAL_ESTATE);
            h.occupied = Math.min(own, Math.max(0, amount));
            h.listedOccupied = Math.min(h.listedOccupied, h.occupied);
            h.listedVacant = Math.min(h.listedVacant, vacant(s.key(), Owner.REAL_ESTATE));
        }
        coalesce();
    }

    /** Typed version of the monthly match, preserving conveyed occupants and listing subsets. */
    public void matchClasses(Map<Key,Double> occupied) {
        List<Stock> rows=stock();
        for(var e:occupied.entrySet()) {
            quantity(e.getValue());stock(e.getKey());
            if(e.getValue()>owned(e.getKey(),Owner.REAL_ESTATE))
                throw new IllegalArgumentException("Typed occupancy exceeds owned homes: "+e.getKey()+" matched="+e.getValue()+" owned="+owned(e.getKey(),Owner.REAL_ESTATE));
        }
        for(Stock s:rows){Holding h=writable(s.key(),Owner.REAL_ESTATE);
            h.occupied=occupied.getOrDefault(s.key(),0.0);
            h.listedOccupied=Math.min(h.listedOccupied,h.occupied);
            h.listedVacant=Math.min(h.listedVacant,vacant(s.key(),Owner.REAL_ESTATE));
        }
        coalesce();
    }

    /** Physical removal cannot destroy a title already conveyed to another owner. */
    boolean mayRemove(BuildingsStacks stack, long amount) {
        HousingRecipe r = stack.getBuilding().getHousingRecipe();
        if (r == null) return true;
        for (HousingRecipe.Dwelling d : r.mix()) {
            Key key = new Key(stack.getBuilding().getId(), d.id());
            if (amount * (double) d.count() > owned(key, Owner.REAL_ESTATE)) return false;
        }
        return true;
    }
    /** How many of a stack's structures may physically go: those Real Estate's own titles still make whole, all of them where it holds no homes. */
    long removable(BuildingsStacks stack) {
        long n = stack.getQuantity();
        HousingRecipe r = stack.getBuilding().getHousingRecipe();
        if (r != null) for (HousingRecipe.Dwelling d : r.mix()) n = Math.min(n, (long) Math.floor(
                owned(new Key(stack.getBuilding().getId(), d.id()), Owner.REAL_ESTATE) / d.count()));
        while (n > 0 && !mayRemove(stack, n)) n--;
        return Math.max(0, n);
    }
    /**
     * The titles of structures about to be lost, whoever holds them (HO1; Game.homesDestroyed()): every holder's homes of the template
     * fall in the share that goes of the `exposed` structures (those no demolition is ordered for), the occupied and the listed with
     * them, and Real Estate's are what is left over.
     */
    void destroy(BuildingsStacks stack, long structures, long exposed) {
        HousingRecipe r = stack.getBuilding().getHousingRecipe();
        long left = Math.max(0, exposed - Math.max(0, structures));
        if (r == null || left >= exposed) return;
        double keep = (double) left / exposed;
        for (HousingRecipe.Dwelling d : r.mix()) {
            Map<Owner, Holding> row = holdings.get(new Key(stack.getBuilding().getId(), d.id()));
            if (row == null) continue;
            double room = left * (double) d.count();          // the titles left are never more than the homes left, to the last bit
            for (Holding h : row.values()) if (h.owner != Owner.REAL_ESTATE) {
                h.owned = Math.min(room, h.owned * keep);
                room -= h.owned;
                h.occupied = Math.min(h.owned, h.occupied * keep);
                h.listedOccupied = Math.min(h.occupied, h.listedOccupied * keep);
                h.listedVacant = Math.min(h.owned - h.occupied, h.listedVacant * keep);
            }
        }
        coalesce();
    }
    void physicalChanged(BuildingsStacks stack) {
        if (stack.getBuilding().getHousingRecipe() == null) return;
        for (HousingRecipe.Dwelling d : stack.getBuilding().getHousingRecipe().mix()) {
            Key key = new Key(stack.getBuilding().getId(), d.id());
            Holding h = held(key, Owner.REAL_ESTATE);
            if (h == null) continue;
            // The next match reassigns anonymous tenants after the existing retirement policy acts.
            h.occupied = Math.min(h.occupied, owned(key, Owner.REAL_ESTATE));
            h.listedOccupied = Math.min(h.listedOccupied, h.occupied);
            h.listedVacant = Math.min(h.listedVacant, vacant(key, Owner.REAL_ESTATE));
        }
        coalesce();
        onPhysicalChange.accept(stack.getBuilding().getId());
    }

    /** Told the recipe whose standing structures have just changed (HO1): what is common to them is shared by the titles over what stands now (HomeMarket.physicalChanged()). */
    private java.util.function.IntConsumer onPhysicalChange = recipe -> { };
    void onPhysicalChange(java.util.function.IntConsumer told) { onPhysicalChange = told == null ? recipe -> { } : told; }

    private static boolean nothing(Holding h) { return h.owned == 0 && h.occupied == 0 && h.listedVacant == 0 && h.listedOccupied == 0; }
    private void coalesce() {
        for (Map<Owner, Holding> row : holdings.values()) row.values().removeIf(HousingInventory::nothing);
        holdings.values().removeIf(Map::isEmpty);
    }
    /** ...the class that was written: every other is as its own last write left it. */
    private void coalesce(Key key) {
        Map<Owner, Holding> row = holdings.get(key);
        if (row == null) return;
        row.values().removeIf(HousingInventory::nothing);
        if (row.isEmpty()) holdings.remove(key);
    }
    /** A new city clears assignments together with the physical stacks. */
    void clear() { holdings.clear(); }
    public List<Holding> forSave() {
        List<Holding> result = new ArrayList<>();
        for (Map<Owner, Holding> row : holdings.values()) for (Holding h : row.values()) result.add(h.copy());
        return result;
    }
    /** Validates the whole saved matrix before replacing it; no reconstruction of economic flows. */
    public void restore(List<Holding> saved) {
        HousingInventory candidate = new HousingInventory(stacks, endowments);
        if (saved == null) throw new IllegalArgumentException("Missing housing inventory");
        for (Holding h : saved) {
            Key key = new Key(h.recipe, h.dwelling);
            candidate.stock(key);
            quantity(h.owned); quantity(h.occupied); quantity(h.listedVacant); quantity(h.listedOccupied);
            if (h.owner == null || candidate.held(key, h.owner) != null
                    || (h.owner == Owner.REAL_ESTATE && h.owned != 0))
                throw new IllegalArgumentException("Invalid housing cohort");
            candidate.holdings.computeIfAbsent(key, k -> new LinkedHashMap<>()).put(h.owner, h.copy());
        }
        for (Stock s : stock()) {
            double sum = 0;
            for (Owner o : Owner.values()) {
                Holding h = candidate.held(s.key(), o);
                if (h == null) continue;
                double own = candidate.owned(s.key(), o);
                if (o != Owner.REAL_ESTATE) sum += own;
                if (h.occupied > own + tolerance(own) || h.listedOccupied > h.occupied
                        || h.listedVacant > own - h.occupied + tolerance(own))
                    throw new IllegalArgumentException("Invalid housing subsets");
            }
            if (sum > s.homes() + tolerance(s.homes())) throw new IllegalArgumentException("Titles exceed stock");
        }
        holdings.clear(); holdings.putAll(candidate.holdings); coalesce();
    }
}
