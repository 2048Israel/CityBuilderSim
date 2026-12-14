package ham.citybuildersim;

import java.util.Collections;
import java.util.EnumMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;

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
    private StackCrew.Opening opening;
    private FleetEconomics economics;

    FleetPlan(Game game, Fitout fit, long count, int landmass, double landCost, Map<Good, Double> carriedAhead) {
        this(game, fit.template(), fit, null, count, landmass, landCost, openingDelivery(game, fit, count, carriedAhead));
    }

    private FleetPlan(Game game, BuildingsTemplate template, Fitout fit, Equipment refit, long count,
                      int landmass, double landCost, Delivery delivery) {
        this.game = game;
        this.template = template;
        this.fit = fit;
        this.refit = refit;
        this.count = count;
        this.landmass = landmass;
        this.landCost = landCost;
        this.delivery = delivery;
    }

    static FleetPlan refit(Game game, BuildingsTemplate template, Equipment piece) {
        return new FleetPlan(game, template, null, piece, 1,
                Landmasses.NO_LANDMASS, 0, Delivery.quote(game, List.of(piece), 1));
    }

    public BuildingsTemplate template() { return template; }
    public Fitout fit() { return fit; }
    public long count() { return count; }
    public int landmass() { return landmass; }
    public double landCost() { return landCost; }
    public double equipmentCost() { return delivery.total(); }
    public double deliveredTrucks() { return delivery.trucks(); }

    Delivery delivery() { return delivery; }
    Equipment refitPiece() { return refit; }

    boolean matchesRefit(Game game, BuildingsTemplate template, Equipment piece) {
        return this.game == game && this.template == template && refit == piece;
    }

    FleetEconomics economics(NewUnit unit) {
        if (economics == null) {
            if (refit == null) economics = opening(unit).economics(count, deliveredTrucks());
            else {
                var stack = game.getBuildingManager().getStack(template);
                String[] recipes = template.hasRunningRecipes() ? template.runningRecipeIds()
                        : RecipeChanges.newChoices(game, template, Recipes.pricesOf(game, template));
                Map<String, Long> absences = new TreeMap<>(stack.getUnfittedView());
                Fittings pending = game.getFittings();
                absences.replaceAll((id, missing) -> Math.max(0, missing - pending.onSite(template.getId(), id)));
                var before = new FleetEconomics.State(stack.getQuantity(), absences, recipes);
                long missing = before.missing(refit.getId());
                var after = missing > 0 ? before.withMissing(refit.getId(), missing - 1) : before;
                // Earlier paid jobs already delivered their trucks into the freight fleet.
                economics = new FleetEconomics(game, template, before, after, null, null, 0, missing > 0 ? deliveredTrucks() : 0);
            }
        }
        return economics;
    }

    StackCrew.Opening opening(NewUnit unit) {
        if (opening == null) opening = new StackCrew.Opening(game, unit);
        return opening;
    }

    private static Delivery openingDelivery(Game game, Fitout fit, long count, Map<Good, Double> carriedAhead) {
        if (!fit.isChosen() || count <= 0) return Delivery.NONE;
        List<Equipment> carried = fit.template().getEquipment().stream()
                .filter(piece -> fit.comesWith(piece.getId()) && !Fitout.inThePrice(piece)).toList();
        return Delivery.quote(game, carried, count, carriedAhead);
    }

    /** Every good is quoted once at the combined quantity the buyers will draw. */
    record Delivery(Map<Good, Markets.Purchase> goods, double total, double salesTax, double trucks) {
        private static final Delivery NONE = new Delivery(Map.of(), 0, 0, 0);

        static Delivery quote(Game game, List<Equipment> pieces, long count) {
            return quote(game, pieces, count, Map.of());
        }

        static Delivery quote(Game game, List<Equipment> pieces, long count, Map<Good, Double> carriedAhead) {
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
                Markets.Purchase purchase = game.getMarkets().planPurchase(good, need.getValue(), game.getSectors(), carriedAhead.getOrDefault(good, 0.0));
                goods.put(good, purchase);
                Markets.Draw quote = purchase.quote();
                net += quote.cost() - quote.localCost() * game.fittingSupplierRate(good);
                grossGoods += quote.cost();
            }
            double total = net / (1 - game.buildersSalesRate());
            return new Delivery(Collections.unmodifiableMap(goods), total, total - work - grossGoods, trucks);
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
