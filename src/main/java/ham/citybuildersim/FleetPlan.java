package ham.citybuildersim;

import java.util.Collections;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;

/** A paid opening's site, equipment and physical deliveries, or the delivery for a standing refit. */
public final class FleetPlan {
    private final Game game;
    private final BuildingsTemplate template;
    private final Fitout fit;
    private final Equipment refit;
    private final long count;
    private final int landmass;
    private final double landCost;
    private final Delivery delivery;
    private final ProjectedCity ahead;
    private StackCrew.Opening opening;
    private FleetEconomics economics;
    private FleetEconomics.PowerChange power;
    private boolean powerPriced;

    FleetPlan(Game game, Fitout fit, long count, int landmass, double landCost, ProjectedCity ahead) {
        this(game, fit.template(), fit, null, count, landmass, landCost, openingDelivery(game, fit, count, ahead), ahead);
    }

    private FleetPlan(Game game, BuildingsTemplate template, Fitout fit, Equipment refit, long count,
                      int landmass, double landCost, Delivery delivery, ProjectedCity ahead) {
        this.game = game;
        this.template = template;
        this.fit = fit;
        this.refit = refit;
        this.count = count;
        this.landmass = landmass;
        this.landCost = landCost;
        this.delivery = delivery;
        this.ahead = ahead;
    }

    static FleetPlan refit(Game game, BuildingsTemplate template, Equipment piece) {
        return new FleetPlan(game, template, null, piece, 1,
                Landmasses.NO_LANDMASS, 0, Delivery.quote(game, List.of(piece), 1), ProjectedCity.EMPTY);
    }

    public BuildingsTemplate template() { return template; }
    public Fitout fit() { return fit; }
    public long count() { return count; }
    public int landmass() { return landmass; }
    public double landCost() { return landCost; }
    public double equipmentCost() { return delivery.total(); }
    public double deliveredTrucks() { return delivery.trucks(); }

    public Map<Good, Markets.Draw> purchases() {
        Map<Good, Markets.Draw> purchases = new EnumMap<>(Good.class);
        delivery.goods().forEach((good, purchase) -> purchases.put(good, purchase.quote()));
        return Collections.unmodifiableMap(purchases);
    }

    Delivery delivery() { return delivery; }
    Equipment refitPiece() { return refit; }

    long earlierLicensedPosts(JobType licence) {
        long posts = 0;
        for (FleetPlan prior : ahead.openings.values()) {
            var unit = NewUnit.withFit(game, prior.fit());
            posts = Math.addExact(posts, prior.opening(unit).at(prior.count())[licence.ordinal()]);
        }
        return posts;
    }

    boolean matchesRefit(Game game, BuildingsTemplate template, Equipment piece) {
        return this.game == game && this.template == template && refit == piece;
    }

    boolean matchesOpening(Game game, BuildingsTemplate template, long count) {
        return this.game == game && this.template == template && this.count == count && refit == null;
    }

    boolean sameCommitment(FleetPlan other) {
        return other != null && game == other.game && template == other.template && count == other.count
                && java.util.Objects.equals(fit, other.fit) && refit == other.refit && landmass == other.landmass
                && landCost == other.landCost && delivery.sameDelivery(other.delivery);
    }

    FleetEconomics economics(NewUnit unit) {
        if (economics == null) {
            if (refit == null) economics = opening(unit).economics(count, deliveredTrucks());
            else {
                var stack = game.getBuildingManager().getStack(template);
                String[] recipes = template.hasRunningRecipes() ? template.runningRecipeIds()
                        : RecipeChanges.newChoices(game, template, Recipes.pricesOf(game, template));
                var standing = StackCrew.remaining(game, template, recipes);
                var before = StackCrew.committed(game, stack, true, recipes);
                boolean fits = standing.missing(refit.getId()) > 0;
                var after = fits ? before.withMissing(refit.getId(), before.missing(refit.getId()) - 1) : before;
                var surroundings = FleetEconomics.hasSectorForms(template)
                        ? ahead.surroundings(game, template.getOperator(), template, true, false) : null;
                // Earlier paid jobs already delivered their trucks into the freight fleet.
                double held = FleetEconomics.currentTrucks(game, template);
                economics = new FleetEconomics(game, template, before, after, null, surroundings,
                        held, held + (fits ? deliveredTrucks() : 0));
            }
        }
        return economics;
    }

    StackCrew.Opening opening(NewUnit unit) {
        if (opening == null) opening = new StackCrew.Opening(game, unit, ahead);
        return opening;
    }

    FleetEconomics.PowerChange power(NewUnit unit) {
        if (!powerPriced) {
            if (game.getEquipmentForms().canUseSteam(game, template)) {
                FleetEconomics projected = economics(unit);
                if (projected == null) {
                    var before = StackCrew.committed(game, template, null, 0, template.runningRecipeIds());
                    projected = new FleetEconomics(game, template, before, before.withOpening(Map.of(), count));
                }
                power = projected.openingPower(ahead);
            }
            powerPriced = true;
        }
        return power;
    }

    static Delivery openingDelivery(Game game, Fitout fit, long count, ProjectedCity ahead) {
        if (!fit.isChosen() || count <= 0) return Delivery.NONE;
        List<Equipment> carried = fit.template().getEquipment().stream()
                .filter(piece -> fit.comesWith(piece.getId()) && !Fitout.inThePrice(piece)).toList();
        return Delivery.quote(game, carried, count, ahead);
    }

    /** Commitments made by earlier rows, added to the city's standing and queued fleet. */
    static final class ProjectedCity {
        static final ProjectedCity EMPTY = new ProjectedCity(Map.of(), Map.of(), 0);
        private final Map<BuildingsTemplate, FleetPlan> openings;
        private final Map<Good, Map<Sector, Double>> reserved;
        private final double deliveredTrucks;

        private ProjectedCity(Map<BuildingsTemplate, FleetPlan> openings, Map<Good, Map<Sector, Double>> reserved,
                              double deliveredTrucks) {
            this.openings = openings;
            this.reserved = reserved;
            this.deliveredTrucks = deliveredTrucks;
        }

        ProjectedCity withOpening(FleetPlan plan, Markets.Purchase materialsAllowance, Markets.Purchase paving) {
            var next = new java.util.LinkedHashMap<>(openings);
            next.put(plan.template(), plan);
            Map<Good, Map<Sector, Double>> goods = new EnumMap<>(Good.class);
            goods.putAll(reserved);
            plan.delivery().goods().values().forEach(purchase -> addPurchase(goods, purchase));
            if (materialsAllowance != null) addPurchase(goods, materialsAllowance);
            if (paving != null) addPurchase(goods, paving);
            return new ProjectedCity(next, goods, deliveredTrucks + plan.deliveredTrucks());
        }

        private static void addPurchase(Map<Good, Map<Sector, Double>> goods, Markets.Purchase purchase) {
            var next = new java.util.HashMap<>(goods.getOrDefault(purchase.good(), Map.of()));
            Markets.reserve(purchase, next);
            if (!next.isEmpty()) goods.put(purchase.good(), next);
        }

        Map<Sector, Double> remaining(Good good) { return reserved.getOrDefault(good, Map.of()); }
        double deliveredTrucks() { return deliveredTrucks; }
        boolean hasOpenings() { return !openings.isEmpty(); }

        Map<BuildingsTemplate, FleetEconomics.State> surroundings(Game game, String sector,
                BuildingsTemplate excluded, boolean sites, boolean frozenOnly) {
            var fleets = FleetEconomics.surroundings(game, sector, excluded, sites, frozenOnly);
            openings.forEach((template, order) -> {
                if (template == excluded || !FleetEconomics.covers(template, sector)) return;
                var live = fleets.get(template);
                if (live == null) {
                    var unit = NewUnit.withFit(game, order.fit());
                    String[] recipes = unit.recipeIds();
                    live = new FleetEconomics.State(0, Map.of(), recipes == null ? template.runningRecipeIds() : recipes);
                }
                fleets.put(template, add(live, order));
            });
            return fleets;
        }

        private static FleetEconomics.State add(FleetEconomics.State base, FleetPlan order) {
            return base.withOpening(order.fit().without().stream().collect(
                    java.util.stream.Collectors.toMap(id -> id, id -> 1L)), order.count());
        }
    }

    /** Every good is quoted once at the combined quantity the buyers will draw. */
    record Delivery(Map<Good, Markets.Purchase> goods, double total, double salesTax, double trucks) {
        private static final Delivery NONE = new Delivery(Map.of(), 0, 0, 0);

        static Delivery quote(Game game, List<Equipment> pieces, long count) {
            return quote(game, pieces, count, ProjectedCity.EMPTY);
        }

        static Delivery quote(Game game, List<Equipment> pieces, long count, ProjectedCity ahead) {
            if (pieces.isEmpty()) return NONE;
            Map<Good, Double> needs = new EnumMap<>(Good.class);
            double work = 0, trucks = 0;
            for (Equipment piece : pieces) {
                work += piece.getWork() * count;
                trucks += trucksFor(piece, count);
                piece.getBuys().forEach((good, units) -> needs.merge(good, units * count, Double::sum));
            }
            Map<Good, Markets.Purchase> goods = new EnumMap<>(Good.class);
            work *= game.getBuildingManager().nonMaterialPricePerPoint();
            double net = work, grossGoods = 0;
            for (var need : needs.entrySet()) {
                Good good = need.getKey();
                Markets.Purchase purchase = game.getMarkets().planPurchase(good, need.getValue(), game.getSectors(), ahead.remaining(good));
                goods.put(good, purchase);
                Markets.Draw quote = purchase.quote();
                net += quote.cost() - quote.localCost() * game.fittingSupplierRate(good);
                grossGoods += quote.cost();
            }
            double total = net / (1 - game.buildersSalesRate());
            return new Delivery(Collections.unmodifiableMap(goods), total, total - work - grossGoods, trucks);
        }

        boolean sameDelivery(Delivery other) {
            if (total != other.total || salesTax != other.salesTax || trucks != other.trucks
                    || !goods.keySet().equals(other.goods.keySet())) return false;
            return goods.entrySet().stream().allMatch(entry -> entry.getValue().samePurchase(other.goods.get(entry.getKey())));
        }

        static double trucksFor(Equipment piece, long count) {
            return piece.getEnds() == Equipment.Form.CART_HORSES ? piece.getBuys().getOrDefault(Good.TRUCKS, 0.0) * count : 0;
        }

        void draw(Game game) {
            draw(game, total);
        }

        void draw(Game game, double paid) {
            var builders = game.getSectors().construction();
            goods.values().forEach(purchase -> game.getMarkets().draw(purchase, builders));
            if (trucks > 0) game.getSectors().freight().deliverTrucks(trucks);
            builders.earnFitting(paid);
        }

    }
}
