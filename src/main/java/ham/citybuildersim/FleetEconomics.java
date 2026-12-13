package ham.citybuildersim;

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
    private long[] addedCrew;

    FleetEconomics(Game game, BuildingsTemplate template, State before, State after) {
        this(game, template, before, after, null);
    }

    FleetEconomics(Game game, BuildingsTemplate template, State before, State after, long[] beforeCrew) {
        this.game = game;
        this.template = template;
        this.before = before;
        this.after = after;
        this.beforeCrew = beforeCrew;
    }

    long[] crew() {
        if (addedCrew == null) {
            long[] previous = beforeCrew == null ? crewAt(game, template, before) : beforeCrew;
            addedCrew = crewAt(game, template, after);
            for (int i = 0; i < previous.length; i++) addedCrew[i] = Math.subtractExact(addedCrew[i], previous[i]);
        }
        return addedCrew;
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

    double gross(Recipes.Prices prices) {
        return gross(prices, before, after);
    }

    double gross(Recipes.Prices prices, State beforeAssets, State afterAssets) {
        double value = RecipeChanges.valueBeforePayroll(game, template, afterAssets, prices)
                - RecipeChanges.valueBeforePayroll(game, template, beforeAssets, prices);
        double horseCosts = RecipeChanges.horseCostAt(game, template, after, prices)
                - RecipeChanges.horseCostAt(game, template, before, prices);
        return value - horseCosts - payroll(prices.wages());
    }

    double royalty() {
        return RecipeChanges.feesAt(game, template, after) - RecipeChanges.feesAt(game, template, before);
    }

    double equipmentRoyalty(double rate, java.util.Set<String> charged) {
        return LicenceFees.fleetEquipmentBill(game, template, after, rate, charged, false)
                - LicenceFees.fleetEquipmentBill(game, template, before, rate, charged, false);
    }
}
