package ham.citybuildersim;

import ham.citybuildersim.sectors.Agriculture;
import ham.citybuildersim.sectors.Haulage;
import ham.citybuildersim.RecipeChanges.CrewRange;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.TreeMap;

/** The economics of changing one template's fleet, at today's prices. */
final class FleetEconomics {
    /** Equipment absences and the two recipes of an absolute fleet state. */
    record State(long quantity, Map<String, Long> unfitted, String[] recipes) {
        State {
            unfitted = Map.copyOf(unfitted);
            recipes = recipes.clone();
        }

        long missing(String piece) { return Math.min(quantity, unfitted.getOrDefault(piece, 0L)); }

        State withMissing(String piece, long count) {
            Map<String, Long> result = new TreeMap<>(unfitted);
            result.put(piece, count);
            return new State(quantity, result, recipes);
        }

        State withOpening(Map<String, Long> perBuilding, long count) {
            Map<String, Long> result = new TreeMap<>(unfitted);
            perBuilding.forEach((piece, missing) -> result.merge(piece, count * missing, Long::sum));
            return new State(Math.addExact(quantity, count), result, recipes);
        }
    }

    static State installed(BuildingsStacks stack, String[] recipes) {
        return new State(stack.getQuantity(), stack.getUnfittedView(), recipes);
    }

    private final Game game;
    private final BuildingsTemplate template;
    private final State before, after;
    private final long[] beforeCrew;
    private final Map<BuildingsTemplate, State> surroundings;
    private final double beforeTrucks, afterTrucks;
    private long[] addedCrew;
    private Projection oldSector, newSector;
    private double oldCropCapacity;

    FleetEconomics(Game game, BuildingsTemplate template, State before, State after) {
        this(game, template, before, after, null);
    }

    FleetEconomics(Game game, BuildingsTemplate template, State before, State after, long[] beforeCrew) {
        this(game, template, before, after, beforeCrew, null);
    }

    FleetEconomics(Game game, BuildingsTemplate template, State before, State after, long[] beforeCrew,
                   Map<BuildingsTemplate, State> surroundings) {
        this(game, template, before, after, beforeCrew, surroundings, currentTrucks(game, template), currentTrucks(game, template));
    }

    FleetEconomics(Game game, BuildingsTemplate template, State before, State after, long[] beforeCrew,
                   Map<BuildingsTemplate, State> surroundings, double beforeTrucks, double afterTrucks) {
        this.game = game;
        this.template = template;
        this.before = before;
        this.after = after;
        this.beforeCrew = beforeCrew;
        this.surroundings = surroundings;
        this.beforeTrucks = beforeTrucks;
        this.afterTrucks = afterTrucks;
    }

    static double currentTrucks(Game game, BuildingsTemplate t) {
        return Sectors.FREIGHT.equals(t.getOperator()) ? game.getSectors().freight().haulage().trucks() : 0;
    }

    State before() { return before; }
    State after() { return after; }
    double beforeTrucks() { return beforeTrucks; }
    double afterTrucks() { return afterTrucks; }
    Map<BuildingsTemplate, State> beforeFleets() { return fleetsWith(before); }
    Map<BuildingsTemplate, State> afterFleets() { return fleetsWith(after); }

    private Map<BuildingsTemplate, State> fleetsWith(State here) {
        Map<BuildingsTemplate, State> fleets = new LinkedHashMap<>(surroundings == null ? Map.of() : surroundings);
        fleets.put(template, here);
        return java.util.Collections.unmodifiableMap(fleets);
    }

    static double openingTrucks(BuildingsTemplate template, Map<String, Long> without, long count) {
        if (without == null || count <= 0 || !Sectors.FREIGHT.equals(template.getOperator())) return 0;
        double trucks = 0;
        for (Equipment piece : template.getEquipment())
            if (!without.containsKey(piece.getId())) trucks += FleetPlan.Delivery.trucksFor(piece, count);
        return trucks;
    }

    long[] crew() {
        if (addedCrew == null) {
            boolean sector = hasSectorForms(template);
            if (sector) projectSector();
            long[] previous = sector ? oldSector.posts() : beforeCrew == null ? crewAt(game, template, before) : beforeCrew;
            addedCrew = sector ? newSector.posts() : crewAt(game, template, after);
            for (int i = 0; i < previous.length; i++) addedCrew[i] = Math.subtractExact(addedCrew[i], previous[i]);
        }
        return addedCrew;
    }

    static boolean hasSectorForms(BuildingsTemplate t) {
        return hasSectorForms(t.getOperator());
    }

    static boolean hasSectorForms(String sector) {
        return Sectors.AGRICULTURE.equals(sector) || Sectors.FREIGHT.equals(sector);
    }

    static boolean changesSectorForm(Equipment piece) {
        return switch (piece.getEnds()) {
            case null -> false;
            case FARM_HORSES, FIELD_OPERATORS, CART_HORSES, CAB_DRIVERS -> true;
            default -> false;
        };
    }

    /** Other physical fleets remain the same through a refit, or move to their saved sites before a new order. */
    static Map<BuildingsTemplate, State> surroundings(Game game, String sector, BuildingsTemplate excluded, boolean sites) {
        return surroundings(game, sector, excluded, sites, false);
    }

    static Map<BuildingsTemplate, State> surroundings(Game game, String sector, BuildingsTemplate excluded,
                                                      boolean sites, boolean frozenOnly) {
        Map<BuildingsTemplate, State> fleets = new LinkedHashMap<>();
        for (BuildingsStacks stack : game.getBuildingManager().getStacksView()) {
            BuildingsTemplate t = stack.getBuilding();
            if (t == excluded || !covers(t, sector)) continue;
            String[] ids = t.runningRecipeIds();
            // A legacy fitting can use the recorded lots, but cannot depend on another unresolved legacy fitting.
            fleets.put(t, sites ? StackCrew.committed(game, t, frozenOnly ? null : StackCrew.looseFit(game, stack), 0, ids, frozenOnly)
                    : installed(stack, ids));
        }
        return fleets;
    }

    static boolean covers(BuildingsTemplate t, String sector) {
        return t.getOperator().equals(sector) || sector.equals(Sectors.FREIGHT) && t.getTruckRoom() > 0;
    }

    private void projectSector() {
        if (oldSector != null) return;
        String sector = template.getOperator();
        Map<BuildingsTemplate, State> other = surroundings != null ? surroundings : surroundings(game, sector, template, false);
        SectorTotals oldTotals = new SectorTotals(game, sector, other);
        SectorTotals newTotals = new SectorTotals(game, sector, other);
        oldTotals.add(template, before);
        newTotals.add(template, after);
        oldCropCapacity = oldTotals.crops;
        oldSector = oldTotals.project(oldTotals, beforeTrucks);
        newSector = newTotals.project(oldTotals, afterTrucks);
    }

    static long[] sectorChange(Game game, String sector, Map<BuildingsTemplate, State> before,
                               Map<BuildingsTemplate, State> after) {
        SectorTotals oldTotals = new SectorTotals(game, sector, before);
        double held = Sectors.FREIGHT.equals(sector) ? game.getSectors().freight().haulage().trucks() : 0;
        long[] oldPosts = oldTotals.project(oldTotals, held).posts();
        long[] posts = new SectorTotals(game, sector, after).project(oldTotals, held).posts();
        for (int i = 0; i < posts.length; i++) posts[i] = Math.subtractExact(posts[i], oldPosts[i]);
        return posts;
    }

    /** Conservative grade bounds for the whole sector, including signed layoffs at partial hiring. */
    static CrewRange[] sectorRange(Game game, BuildingsTemplate t, Map<BuildingsTemplate, State> otherFleets,
                                   State before, State first, State last, double firstDelivery, double lastDelivery) {
        String sector = t.getOperator();
        SectorTotals other = new SectorTotals(game, sector, otherFleets);
        SectorTotals base = new SectorTotals(game, sector, otherFleets);
        SectorTotals low = new SectorTotals(game, sector, otherFleets), high = new SectorTotals(game, sector, otherFleets);
        base.add(t, before);
        low.add(t, first);
        high.add(t, last);
        double held = Sectors.FREIGHT.equals(sector) ? game.getSectors().freight().haulage().trucks() : 0;
        Projection old = base.project(base, held), left = low.project(base, held + firstDelivery),
                right = high.project(base, held + lastDelivery);
        CrewRange[] raw;
        if (game.foundedUnfitted() && t.hasRecipeChoice()) {
            raw = RecipeChanges.crewRange(game, t, first.unfitted(), last.unfitted(), first.quantity(), last.quantity(), first.recipes());
        } else {
            raw = new CrewRange[JobType.values().length];
            for (JobType job : JobType.values()) raw[job.ordinal()] = new CrewRange(first.quantity(), last.quantity()).times(t.getJobs(job));
        }
        for (int i = 0; i < raw.length; i++) raw[i] = raw[i].plus(CrewRange.point(other.crew[i]));
        CrewRange horse = between(left.horseShare(), right.horseShare());
        int hands = JobType.NO_DIPLOMA.ordinal(), diploma = JobType.DIPLOMA.ordinal();
        if (sector.equals(Sectors.AGRICULTURE)) {
            CrewRange scale = CrewRange.point(1).plus(horse.times(Agriculture.HORSE_POSTS_FACTOR - 1));
            for (int i = 0; i < raw.length; i++) raw[i] = raw[i].times(scale).rounded();
            CrewRange operated = between(left.operated(), right.operated());
            CrewRange machines = between(left.machines(), right.machines());
            CrewRange autonomous = between(
                    Agriculture.autonomousMachines(horse.high(), operated.high(), machines.low()),
                    Agriculture.autonomousMachines(horse.low(), operated.low(), machines.high()));
            CrewRange ordinary = raw[hands].minus(autonomous.times(Agriculture.OPERATORS_A_MACHINE).rounded());
            raw[hands] = new CrewRange(Math.max(0, ordinary.low()), Math.max(0, ordinary.high()));
            raw[diploma] = raw[diploma].plus(autonomous.times(Agriculture.WATCH_A_MACHINE).rounded());
        } else {
            Haulage haulage = game.getSectors().freight().haulage();
            raw[hands] = raw[hands].plus(new CrewRange(Haulage.carters(horse.low(), haulage.getNeed()),
                    Haulage.carters(horse.high(), haulage.getNeed())));
            CrewRange publicPosts = t.isOwnedBySector() ? CrewRange.point(other.crew[diploma] - other.ownedDiploma)
                    : raw[diploma].minus(CrewRange.point(other.ownedDiploma));
            CrewRange owned = t.isOwnedBySector() ? raw[diploma].minus(publicPosts) : CrewRange.point(other.ownedDiploma);
            long lo = Math.max(0, (long) Math.floor(owned.low())), hi = Math.max(0, (long) Math.ceil(owned.high()));
            CrewRange room = between(left.depotRoom(), right.depotRoom());
            CrewRange drivers = between(left.drivers(), right.drivers());
            long offeredLo = BuildingManager.postsOffered(lo, Haulage.driverPostsShare(lo, room.high(), left.trucks(), drivers.low()));
            long offeredHi = BuildingManager.postsOffered(hi, Haulage.driverPostsShare(hi, room.low(), right.trucks(), drivers.high()));
            raw[diploma] = publicPosts.plus(new CrewRange(offeredLo, offeredHi));
        }
        for (int i = 0; i < raw.length; i++) raw[i] = raw[i].minus(CrewRange.point(old.posts()[i]));
        return raw;
    }

    private static CrewRange between(double a, double b) {
        return new CrewRange(Math.nextDown(Math.min(a, b)), Math.nextUp(Math.max(a, b)));
    }

    private record Projection(long[] posts, double horseShare, double operated, double machines,
                              double drivers, double depotRoom, double feed, double trucks) {}

    private static final class SectorTotals {
        private final Game game;
        private final String sector;
        private final EquipmentForms.Weights forms = new EquipmentForms.Weights();
        private final long[] crew = new long[JobType.values().length];
        private long ownedDiploma;
        private double crops, room;

        SectorTotals(Game game, String sector, Map<BuildingsTemplate, State> fleets) {
            this.game = game;
            this.sector = sector;
            fleets.forEach(this::add);
        }

        void add(BuildingsTemplate t, State fleet) {
            long n = fleet.quantity();
            if (n == 0) return;
            forms.add(game, t, n, fleet::missing);
            if (!sector.equals(t.getOperator())) return;
            long[] posts = crewAt(game, t, fleet);
            for (int i = 0; i < posts.length; i++) crew[i] = Math.addExact(crew[i], posts[i]);
            if (sector.equals(Sectors.AGRICULTURE)) crops += outputAt(game, t, fleet, Good.CROPS);
            if (sector.equals(t.getSector())) {
                room += n * t.getTruckRoom();
                ownedDiploma += posts[JobType.DIPLOMA.ordinal()];
            }
        }

        Projection project(SectorTotals before, double trucks) {
            EquipmentForms equipment = game.getEquipmentForms();
            boolean farm = sector.equals(Sectors.AGRICULTURE);
            if (farm) {
                Agriculture fields = game.getSectors().agriculture();
                double horse = equipment.horseShare(forms, before.forms, true, fields.getHorseShare());
                double operated = forms.operatedShare(), machines = forms.machines();
                return new Projection(Agriculture.formPosts(crew, horse, Agriculture.autonomousMachines(horse, operated, machines)),
                        horse, operated, machines, 1, 0, Agriculture.horseFeed(horse, crops), 0);
            }
            Haulage haulage = game.getSectors().freight().haulage();
            double horse = equipment.horseShare(forms, before.forms, false, haulage.getHorseShare());
            double drivers = forms.driverShare();
            int diploma = JobType.DIPLOMA.ordinal();
            double share = Haulage.driverPostsShare(ownedDiploma, room, trucks, drivers);
            crew[diploma] += BuildingManager.postsOffered(ownedDiploma, share) - ownedDiploma;
            crew[JobType.NO_DIPLOMA.ordinal()] += Haulage.carters(horse, haulage.getNeed());
            return new Projection(crew, horse, 1, 0, drivers, room, 0, trucks);
        }
    }

    private static double outputAt(Game game, BuildingsTemplate t, State state, Good good) {
        if (!game.foundedUnfitted() || !t.hasRecipeChoice()) return state.quantity() * t.makes(good);
        return RecipeChanges.outputAt(game, t, state, good);
    }

    double marketable(Good good) {
        double output = outputAt(game, template, after, good) - outputAt(game, template, before, good);
        if (good == Good.CROPS && Sectors.AGRICULTURE.equals(template.getSector())) {
            projectSector();
            output -= newSector.feed() - oldSector.feed();
        }
        return output;
    }

    static long[] crewAt(Game game, BuildingsTemplate template, State state) {
        if (!game.foundedUnfitted() || !template.hasRecipeChoice()) return StackCrew.linear(template, state.quantity());
        return RecipeChanges.crewAt(game, template, state.unfitted(), state.quantity(), state.recipes());
    }

    double payroll(double[] wages) {
        return payroll(crew(), wages, null);
    }

    static double payroll(long[] posts, double[] wages, double[] fill) {
        if (wages == null) return 0;
        double total = 0;
        for (int i = 0; i < Math.min(posts.length, wages.length); i++)
            total += posts[i] * wages[i] * (fill != null && i < fill.length ? fill[i] : 1);
        return total;
    }

    double gross(Recipes.Prices prices, State beforeAssets, State afterAssets) {
        return gross(prices, beforeAssets, afterAssets, 1);
    }

    double gross(Recipes.Prices prices, State beforeAssets, State afterAssets, double rate) {
        double value = RecipeChanges.valueBeforePayroll(game, template, afterAssets, prices, rate)
                - RecipeChanges.valueBeforePayroll(game, template, beforeAssets, prices, rate);
        if (Sectors.AGRICULTURE.equals(template.getSector())) {
            projectSector();
            value -= (newSector.feed() - oldSector.feed()) * prices.good().applyAsDouble(Good.CROPS);
        } else if (Sectors.FREIGHT.equals(template.getOperator())) {
            projectSector();
            value += freightValue(prices, newSector) - freightValue(prices, oldSector);
        }
        return value - payroll(prices.wages());
    }

    private double freightValue(Recipes.Prices prices, Projection fleet) {
        Haulage haulage = game.getSectors().freight().haulage();
        Haulage.Service service = haulage.projectedService(fleet.horseShare(), fleet.drivers(), fleet.depotRoom(), fleet.trucks());
        return service.carried() * haulage.getQuote()
                - service.dieselLitres() * prices.good().applyAsDouble(Good.DIESEL)
                - service.feedTonnes() * prices.good().applyAsDouble(Good.CROPS)
                - service.teams() * haulage.teamHirePerMonth()
                - service.wear() * prices.good().applyAsDouble(Good.TRUCKS);
    }

    double haulageContribution() {
        if (!Sectors.FREIGHT.equals(template.getOperator())) return 0;
        projectSector();
        Recipes.Prices prices = Recipes.pricesOf(game, template);
        return freightValue(prices, newSector) - freightValue(prices, oldSector);
    }

    double marketableCropsBefore() {
        projectSector();
        return oldCropCapacity - oldSector.feed();
    }

    double horseFeedBefore() {
        if (!Sectors.AGRICULTURE.equals(template.getOperator())) return 0;
        projectSector();
        return oldSector.feed();
    }

    /** The order's grid and steam cost change, with the share its new plant will run under. */
    record PowerChange(double gridCost, double steamCoal, double steamShare) {
        double cost(double coalPrice) { return gridCost + steamCoal * coalPrice; }
    }

    PowerChange openingPower(FleetPlan.ProjectedCity ahead) {
        if (!game.getEquipmentForms().canUseSteam(game, template)) return null;
        String sector = template.getSector();
        Sector owner = game.getSectors().byKey(sector);
        double live = owner.getSteamShare();
        if (live == 0 && (!hasSteam(template, before) && !hasSteam(template, after)
                && !ahead.hasOpenings() && game.getBuildingManager().getUnderConstructionBySector(sector) == 0)) return null;

        var peers = ahead.surroundings(game, sector, template, true, false);
        SteamTotals old = new SteamTotals(), next = new SteamTotals();
        peers.forEach(old::add);
        next.weight.total = old.weight.total;
        next.weight.off = old.weight.off;
        next.bought = old.bought;
        next.bill = old.bill;
        old.add(template, before);
        next.add(template, after);
        EquipmentForms forms = game.getEquipmentForms();
        double from = forms.steamShare(sector, old.weight, old.weight, live);
        double to = forms.steamShare(sector, next.weight, old.weight, live);
        if (from == 0 && to == 0) return null;
        return new PowerChange(EquipmentForms.gridDraw(next.bill, to) - EquipmentForms.gridDraw(old.bill, from),
                EquipmentForms.steamCoal(next.bought, to) - EquipmentForms.steamCoal(old.bought, from), to);
    }

    private static boolean hasSteam(BuildingsTemplate t, State state) {
        for (Equipment piece : t.getEquipment()) {
            if (piece.getEnds() == Equipment.Form.STEAM && state.missing(piece.getId()) > 0) return true;
        }
        return false;
    }

    private final class SteamTotals {
        private final EquipmentForms.Weight weight = new EquipmentForms.Weight();
        private double bought, bill;

        void add(BuildingsTemplate t, State state) {
            if (state.quantity() <= 0 || !t.getSector().equals(template.getSector())) return;
            double draw = t.getElectricityConsumption(), power = t.powerBought();
            if (game.foundedUnfitted() && t.hasRecipeChoice()) {
                Recipe recipe = RecipeChanges.physicalRecipe(game, t, state);
                draw = recipe.getElectricity();
                power = Math.max(0, draw - recipe.getGen());
            }
            EquipmentForms.weighSteam(weight, t, state.quantity(), draw, state::missing);
            if (!BuildingsTemplate.isBilledForUtilities(t)) return;
            double raw = power * state.quantity();
            bought += raw;
            bill += raw * game.getEconomyManager().getPowerPriceFor(t);
        }
    }

    double royalty() {
        return RecipeChanges.feesAt(game, template, after, surroundings, afterTrucks)
                - RecipeChanges.feesAt(game, template, before, surroundings, beforeTrucks) + sharedFormRoyalty(1, true);
    }

    double equipmentRoyalty(double rate, java.util.Set<String> charged) {
        return LicenceFees.fleetEquipmentBill(game, template, after, rate, charged, false, surroundings, afterTrucks)
                - LicenceFees.fleetEquipmentBill(game, template, before, rate, charged, false, surroundings, beforeTrucks)
                + sharedFormRoyalty(rate, true);
    }

    double equipmentRoyaltyBefore(double rate) {
        return LicenceFees.fleetEquipmentBill(game, template, before, rate, null, false, surroundings, beforeTrucks)
                + sharedFormRoyalty(rate, false);
    }

    /** Price incumbent fitted cohorts in the same absolute before and after states as the added crew. */
    private double sharedFormRoyalty(double rate, boolean change) {
        if (!(rate > 0) || !hasSectorForms(template)) return 0;
        String sector = template.getOperator();
        Map<BuildingsTemplate, State> peers = surroundings != null
                ? surroundings : surroundings(game, sector, template, false);
        double bill = 0;
        Map<BuildingsTemplate, State> context = null;
        for (var entry : peers.entrySet()) {
            BuildingsTemplate incumbent = entry.getKey();
            State fleet = entry.getValue();
            if (!sector.equals(incumbent.getSector()) || !LicenceFees.revaluesEquipment(game, incumbent, fleet)) continue;
            if (context == null) context = new LinkedHashMap<>(peers);
            context.remove(incumbent);
            context.put(template, before);
            double old = LicenceFees.sharedFormEquipmentBill(game, incumbent, fleet, rate, context, beforeTrucks);
            if (change) {
                context.put(template, after);
                bill += LicenceFees.sharedFormEquipmentBill(game, incumbent, fleet, rate, context, afterTrucks) - old;
            } else {
                bill += old;
            }
            context.put(incumbent, fleet);
        }
        return bill;
    }
}
