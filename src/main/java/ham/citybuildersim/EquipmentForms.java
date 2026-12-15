package ham.citybuildersim;

import ham.citybuildersim.sectors.Agriculture;

import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.function.ToLongFunction;

/**
 * Sets R0c's 1900 forms from the buildings still without the equipment that ends them: the steam share of each sector, the farms' horse share
 * and the carts' horse share, each the unfitted part of what it scales, and (R6b) Haulage's driven share of the depots, the part of their truck room still without the driverless kit.
 *
 * WHY (R1, 2026-11-05; docs/queue/R1-notes.md calls 4 and 6). R0c built the forms as shares nobody set, off in every played city, and its
 * call 3 said "R1 fits equipment building by building and sets the sector's share from its count; the forms read one number". This is that
 * number's one writer. A stack keeps how many of its buildings lack each piece of equipment (BuildingsStacks.getUnfitted()), and a piece names the
 * form it ends (Equipment.Form), so a form's share is the unfitted part of the sector, weighted by what the form scales: the steam share by each
 * building's grid draw (its electricity), the farms' horses by their land, the carts by the depots' truck room. Fitting a piece (R1b) is then a
 * count going down and nothing else.
 *
 * SET ONLY WHERE A COUNT IS OR WAS (call 6). A share is written only while some stack has an unfitted building that ends its form, and once more
 * when the last is fitted (to 0): a sector with no count, and none last time, is not touched, so the shares a harness sets by hand
 * (Forms1900Check) stand and a played city's month calls nothing. Which shares this has driven is kept in memory and not saved: after a load the
 * counts, which are saved, drive them again (Game's load path).
 *
 * Called where the Policy hears the month (Game.policyHearsTheMonth(): the founding, the top of every month, a load), before anything is made,
 * and once more in every month right after its sites advance (R1b; SimulationEngine.simulateMonth()), the last statement of the month that changes
 * a stack's quantity or its counts and before everything the month derives from them, so that the shares a city rests in between two presses are
 * its counts' at rest and not the month's top's: a save written there and the load that reads it hold the same shares and the same derived
 * state. clear() forgets which shares were driven, where Game rebuilds its world (R1b), so a city founded or loaded into a Game that played
 * another starts as a fresh process does.
 */
public final class EquipmentForms {

    /** The shares driven by the last apply(), each as the form's name and the sector's key ("STEAM:Industry"; "FARM_HORSES:Agriculture"; "CART_HORSES:Freight"): the ones a count that is gone still has to set back to 0. */
    private final Set<String> driven = new HashSet<>();
    private Set<String> steamSectors;

    /** What a form scales over a set of stacks: the whole, and the part of it that lacks the equipment. */
    static final class Weight {
        double total, off;

        void add(double scale, long quantity, long unfitted) {
            total += scale * quantity;
            off += scale * unfitted;
        }

        double share(double empty) { return total > 0 ? Math.min(1, off / total) : empty; }
    }

    /** Physical weights shared by the live forms and the same city with a projected order. */
    static final class Weights {
        private final Weight farm = new Weight(), carts = new Weight(), drivers = new Weight(), operators = new Weight();

        void add(Game game, BuildingsTemplate t, long n, ToLongFunction<String> missing) {
            if (n == 0) return;
            if (Sectors.AGRICULTURE.equals(t.getSector())) {
                farm.add(t.getLandSqFt(), n, unfitted(t, n, missing, Equipment.Form.FARM_HORSES));
                int machines = Agriculture.machinesOf(t);
                if (game.foundedUnfitted() && machines > 0) operators.add(machines, n,
                        known(game, t, Equipment.Form.FIELD_OPERATORS) ? unfitted(t, n, missing, Equipment.Form.FIELD_OPERATORS) : n);
            }
            double room = t.getTruckRoom();
            if (room > 0) {
                carts.add(room, n, unfitted(t, n, missing, Equipment.Form.CART_HORSES));
                if (game.foundedUnfitted()) drivers.add(room, n, unfitted(t, n, missing, Equipment.Form.CAB_DRIVERS));
            }
        }

        double driverShare() { return drivers.share(1); }
        double operatedShare() { return operators.share(1); }
        double machines() { return operators.total; }
    }

    double horseShare(Weights current, Weights before, boolean farm, double manual) {
        Weight now = farm ? current.farm : current.carts;
        Weight was = farm ? before.farm : before.carts;
        String key = farm ? Equipment.Form.FARM_HORSES + ":" + Sectors.AGRICULTURE
                : Equipment.Form.CART_HORSES + ":" + Sectors.FREIGHT;
        return now.off > 0 || was.off > 0 || driven.contains(key) ? now.share(0) : manual;
    }

    static void weighSteam(Weight weight, BuildingsTemplate t, long quantity, double draw, ToLongFunction<String> missing) {
        weight.add(draw, quantity, unfitted(t, quantity, missing, Equipment.Form.STEAM));
    }

    double steamShare(String sector, Weight current, Weight before, double live) {
        return current.off > 0 || before.off > 0 || driven.contains(Equipment.Form.STEAM + ":" + sector)
                ? current.share(0) : live;
    }

    boolean canUseSteam(Game game, BuildingsTemplate t) {
        if (!BuildingsTemplate.isBilledForUtilities(t)) return false;
        Sector owner = game.getSectors().ownerOf(t);
        if (owner == null) return false;
        if (owner.getSteamShare() > 0) return true;
        if (!game.foundedUnfitted()) return false;
        if (steamSectors == null) {
            steamSectors = new HashSet<>();
            for (BuildingsTemplate template : game.getBuildingManager().getTemplates())
                for (Equipment piece : template.getEquipment())
                    if (piece.getEnds() == Equipment.Form.STEAM) steamSectors.add(template.getSector());
        }
        return steamSectors.contains(owner.key());
    }

    static double gridDraw(double draw, double steamShare) {
        return steamShare > 0 ? draw * (1 - steamShare) : draw;
    }

    static double steamCoal(double draw, double steamShare) {
        double tonnesPerKw = steamShare * HydroSites.KWH_PER_UNIT * Sector.STEAM_COAL_KG_A_KWH / 1000;
        return draw * tonnesPerKw;
    }

    /**
     * Sets every form's share from the counts, and Freight's driven share of the depots (R6b) from them whatever they are. Does nothing else, and
     * touches nothing else, in a city with no building unfitted that has never had one.
     */
    public void apply(Game game) {
        List<BuildingsStacks> stacks = game.getBuildingManager().getStacksView();
        Sectors sectors = game.getSectors();
        if (sectors == null) return;
        Weights weights = new Weights();
        for (BuildingsStacks stack : stacks) weights.add(game, stack.getBuilding(), stack.getQuantity(), stack::getUnfitted);
        sectors.freight().haulage().setDriverShare(weights.driverShare());
        sectors.agriculture().setOperatedShare(weights.operatedShare());
        setElectrolysers(game, stacks);
        boolean any = false;
        for (BuildingsStacks s : stacks) {
            if (s.hasUnfitted()) { any = true; break; }
        }
        if (!any && driven.isEmpty()) { tellTheGrid(game); return; }

        Agriculture agriculture = sectors.agriculture();
        String farmKey = agriculture.key();
        Map<String, Weight> steam = new LinkedHashMap<>();
        for (BuildingsStacks stack : stacks) {
            BuildingsTemplate t = stack.getBuilding();
            long quantity = stack.getQuantity();
            String owner = t.getSector();
            if (!owner.isEmpty()) {
                Weight w = steam.computeIfAbsent(owner, k -> new Weight());
                weighSteam(w, t, quantity, t.getElectricityConsumption(), stack::getUnfitted);
            }
        }

        for (Sector s : sectors.all()) {
            Weight w = steam.get(s.key());
            double share = drive(Equipment.Form.STEAM, s.key(), w);
            if (share >= 0) s.setSteamShare(share);
        }
        double horses = drive(Equipment.Form.FARM_HORSES, farmKey, weights.farm);
        if (horses >= 0) agriculture.setHorseShare(horses);
        double carted = drive(Equipment.Form.CART_HORSES, sectors.freight().key(), weights.carts);
        if (carted >= 0) sectors.freight().haulage().setHorseShare(carted);
        tellTheGrid(game);
    }

    /**
     * Hands the utility the power the works with FE10's electrolysers no longer draw (R6d, REV-R6d P1): ServicesManager sizes and rations the grid on
     * the draw of the buildings, so a saving the sector's bill takes off has to come off the city's demand too, or the grid is rationed against power
     * nobody draws. Said after the steam shares are set (the saving is net of the sector's), at every pass, 0 where no works is fitted.
     */
    private static void tellTheGrid(Game game) {
        if (game.getSectors() == null || game.getServicesManager() == null) return;
        game.getServicesManager().setElectrolyserSaving(game.getSectors().heavyIndustry().getGridUnitsSaved(), game.getSectors().heavyIndustry().getGridUnitsPlanned());
    }

    /**
     * THE ELECTROLYSERS (R6d, FE10: the Hydrogen Steel Works' piece ends ELECTROLYSERS). Sets how many works carry the 46 kWh a kilogram system, which
     * HeavyIndustry takes off its draw: in a city founded the 1900 way, the works standing less those lacking the piece (never below 0), where the piece is known; in a
     * city founded today's way, 0. Set at every call and not saved: the counts are.
     */
    private static void setElectrolysers(Game game, List<BuildingsStacks> stacks) {
        Sectors sectors = game.getSectors();
        if (sectors == null) return;
        long fitted = 0;
        if (game.foundedUnfitted()) {
            for (BuildingsStacks stack : stacks) {
                BuildingsTemplate t = stack.getBuilding();
                if (!known(game, t, Equipment.Form.ELECTROLYSERS)) continue;
                fitted += Math.max(0, stack.getQuantity() - unfitted(stack, Equipment.Form.ELECTROLYSERS));
            }
        }
        sectors.heavyIndustry().setElectrolyserWorks(fitted);
    }

    /**
     * Whether a template carries a piece that ends this form and the city knows it this month (Equipment.knownAt(), by history's month or the city's own find):
     * a works with no count of a piece nobody knows yet is not one that has it, so a building placed by hand, with no count at all, saves nothing before the
     * piece's month. A building that opens in a city founded the 1900 way gets its counts (Game.fitWhatFinished()), so a real one is never in this case.
     */
    private static boolean known(Game game, BuildingsTemplate t, Equipment.Form form) {
        for (Equipment e : t.getEquipment()) if (e.getEnds() == form && e.knownAt(game.getMonth(), game.getResearch())) return true;
        return false;
    }

    /**
     * The share to set for one form of one sector, or -1 for none to set: set when some of it is unfitted or was last time (then to what the
     * counts say, 0 when they are gone), and remembered as driven only while some is.
     */
    private double drive(Equipment.Form form, String sectorKey, Weight w) {
        String key = form + ":" + sectorKey;
        double off = w == null ? 0 : w.off;
        boolean was = driven.contains(key);
        if (off > 0) driven.add(key);
        else driven.remove(key);
        if (off <= 0 && !was) return -1;
        return w != null && w.total > 0 ? Math.min(1, off / w.total) : 0;
    }

    /** How many of a stack's buildings lack a piece that ends this form: the pieces' counts added, never more than stand (a building lacking two such pieces is counted once). */
    private static long unfitted(BuildingsStacks stack, Equipment.Form form) {
        if (!stack.hasUnfitted()) return 0;
        return unfitted(stack.getBuilding(), stack.getQuantity(), stack::getUnfitted, form);
    }

    private static long unfitted(BuildingsTemplate t, long quantity, ToLongFunction<String> missing, Equipment.Form form) {
        long n = 0;
        for (Equipment e : t.getEquipment()) {
            if (e.getEnds() == form) n += missing.applyAsLong(e.getId());
        }
        return Math.min(n, quantity);
    }

    /** Forgets which shares were driven: for a harness. A city founded or loaded has forms of its own (Game.forgetTheCity(), NGR1). */
    public void clear() {
        driven.clear();
        steamSectors = null;
    }

    /** The shares this has set and not yet set back to 0, as "FORM:sector key", sorted: for the harnesses. */
    public Set<String> driven() {
        return new java.util.TreeSet<>(driven);
    }
}
