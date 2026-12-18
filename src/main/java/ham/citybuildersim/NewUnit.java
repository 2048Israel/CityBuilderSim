package ham.citybuildersim;

import java.util.Collections;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.Map;
import java.util.Set;
import java.util.function.Supplier;

/**
 * One new building of a template, as it would run (QN1): the recipe, posts, utility draw, output and input of a building
 * ordered now - the pieces it would be fitted with (EquipmentFit.fittedForNew()) on the process the month's production
 * applies (RecipeChanges.newChoices(): the saved choice once a recipe list has run, a fresh one before) - held as a value
 * beside the template it is of. The template stays the one every stack, site, order, map key and kept action holds.
 *
 * WHY (QN1, 2026-11-19; docs/queue/QN1.md, R2e's fifth review). The investors, the Build card, the advice, the
 * auto-builder, the staffing gate, the licences, the future posts and power ahead all valued a new building on the live
 * template, whose figures are the standing fleet's mix (Recipes.apply()); EquipmentFit.verdictForNew() could meanwhile
 * reject a piece the fleet has, so a robot-fitted Vehicle Works's 100 unskilled posts were quoted for a new plant that
 * would open without the robot and need 300. R2e's first repair handed every reader a COPIED template with the new
 * building's figures; the copies leaked into what is keyed by identity (BuildingManager.getStack(), WorksValue's pending
 * loads, the Build card's kept order callbacks, BuildAdvice's custom clinics looked up by id) and it was taken out. A
 * value cannot be ordered, stacked or used as a key: a reader resolves one where it reads a figure (of()) and keeps
 * passing the template.
 *
 * A city founded the default way fits every piece to every building and runs no recipe choice, so there the unit is the
 * template's own figures, read live (standing()): the same numbers, in the same arithmetic, as before.
 */
public final class NewUnit {

    private final BuildingsTemplate template;
    /** The new building's recipe; null when the unit is the template's own figures as they stand. */
    private final Recipe recipe;
    private final String[] recipeIds;
    /** The pieces it would be fitted with; null when the unit is the template as it stands. */
    private final Set<String> fitted;
    private final Map<Good, Double> made, used;
    /** RecipeChanges' extras (apply()'s runRecipeExtras()), only for a template whose changes carry them. */
    private final boolean extras;
    private final double production, steamRail, petrol, dig;
    private final OpeningQuote quote;
    /** Positive for a fit chosen by the planner at that count. A supplied physical fit can be quoted at any count. */
    private final long fitCount;

    interface OpeningQuote {
        long[] crew();
        double payrollPerUnit();

        /** The fleet change and number of buildings sharing its bill. */
        default FleetEconomics economics() { return null; }
        default long count() { return 1; }
    }

    private NewUnit(BuildingsTemplate template, Recipe recipe, Set<String> fitted, String[] recipeIds, boolean extras,
                    double production, double steamRail, double petrol, double dig) {
        this.template = template;
        this.recipe = recipe;
        this.recipeIds = recipeIds;
        this.fitted = fitted == null ? null : Set.copyOf(fitted);
        if (recipe == null) {
            made = null;
            used = null;
        } else {
            Map<Good, Double> m = new EnumMap<>(Good.class), u = new EnumMap<>(Good.class);
            m.putAll(recipe.makes());
            u.putAll(recipe.uses());
            made = Collections.unmodifiableMap(m);
            used = Collections.unmodifiableMap(u);
        }
        this.extras = extras;
        this.production = production;
        this.steamRail = steamRail;
        this.petrol = petrol;
        this.dig = dig;
        quote = null;
        fitCount = 0;
    }

    /** Give a per-building sector formula the crew of the whole order. */
    NewUnit(NewUnit unit, OpeningQuote quote) {
        this(unit, quote, unit.fitCount);
    }

    private NewUnit(NewUnit unit, OpeningQuote quote, long fitCount) {
        template = unit.template;
        recipe = unit.recipe;
        recipeIds = unit.recipeIds;
        fitted = unit.fitted;
        made = unit.made;
        used = unit.used;
        extras = unit.extras;
        production = unit.production;
        steamRail = unit.steamRail;
        petrol = unit.petrol;
        dig = unit.dig;
        this.quote = quote;
        this.fitCount = fitCount;
    }

    OpeningQuote quote() { return quote; }

    /** The fleet this unit represents when a reader needs a per-building figure. */
    long openingCount() { return quote == null ? Math.max(1, fitCount) : quote.count(); }

    NewUnit atOpeningCount(Game game, long count) {
        if (fitCount > 0 && fitCount != count) return of(game, template, count);
        return quote != null && quote.count() != count ? new NewUnit(this, null) : this;
    }

    /** The template's own figures, read live: an installed building's, and every new one's where nothing is chosen. */
    public static NewUnit standing(BuildingsTemplate t) {
        return t == null ? null : new NewUnit(t, null, null, null, false, 0, 0, 0, 0);
    }

    /** A proposal on a recipe list with no changes of its own: the chosen recipe's figures, the template's extras. */
    static NewUnit proposed(BuildingsTemplate t, Recipe recipe, Set<String> fitted, String[] ids) {
        return new NewUnit(t, recipe, fitted, ids, false, 0, 0, 0, 0);
    }

    /** A proposal composed from RecipeChanges, with the extras its changes move. */
    static NewUnit proposed(BuildingsTemplate t, Recipe recipe, Set<String> fitted, String[] ids,
                            double production, double steamRail, double petrol, double dig) {
        return new NewUnit(t, recipe, fitted, ids, true, production, steamRail, petrol, dig);
    }

    /** Set while a proposal is being resolved: the pricing inside fittedForNew() reads the templates as they stand. */
    private static final ThreadLocal<Boolean> RESOLVING = ThreadLocal.withInitial(() -> false);

    /**
     * One new building of `t` in this city now, evaluated afresh from this call's inputs: the template as it stands in a
     * city founded the default way, for a building with one way to run, for no game, and inside another pricing (a
     * licence's or a proposal's own: they price the states they are given); otherwise the pieces fittedForNew() keeps on
     * the process newChoices() gives, by RecipeChanges.apply()'s own sum for a stack of one (RecipeChanges.newUnit()). While one
     * piece of advice or investment plan reads the city (hold()), each order size keeps its first fitted unit.
     */
    public static NewUnit of(Game game, BuildingsTemplate t, long quantity) {
        if (t == null) return null;
        if (quantity <= 0) throw new IllegalArgumentException("opening quantity must be positive");
        if (game == null || !game.foundedUnfitted() || !choosesPhysicalState(t) || RESOLVING.get() || LicenceFees.pricing())
            return standing(t);
        HeldFit held = heldFit(game, t, quantity);
        if (held == null) return fitted(game, t, quantity);
        if (held.unit == null) held.unit = fitted(game, t, quantity);
        // A fit that has no known equipment alternatives can share its figures across this reading.
        return held.unit.fitCount == quantity ? held.unit : new NewUnit(held.unit, null, quantity);
    }

    /** The fit itself: the pieces fittedForNew() keeps, on newChoices()' process, summed by RecipeChanges.newUnit(). */
    private static NewUnit fitted(Game game, BuildingsTemplate t, long quantity) {
        Set<String> pieces = EquipmentFit.fittedForNew(game, t, quantity);
        NewUnit unit = standingWhile(() -> RecipeChanges.newUnit(game, t, pieces));
        return new NewUnit(unit, null, quantity);
    }

    /** Evaluate the recipe of an order whose equipment has already been selected. */
    static NewUnit withFit(Game game, Fitout fit) {
        BuildingsTemplate t = fit.template();
        if (!fit.isChosen() || !choosesPhysicalState(t)) return standing(t);
        Set<String> pieces = new java.util.HashSet<>();
        for (Equipment piece : t.getEquipment()) if (fit.comesWith(piece.getId())) pieces.add(piece.getId());
        return standingWhile(() -> RecipeChanges.newUnit(game, t, pieces));
    }

    private static boolean choosesPhysicalState(BuildingsTemplate t) {
        return t.hasRecipeChoice() || !t.getEquipment().isEmpty();
    }

    /* ----- held while advice or an investment decision reads the city (R1g, AP9) ----- */

    private static final class HeldFit {
        Set<String> pieces;
        NewUnit unit;
    }

    /** One reading's equipment choices and fitted units, by template identity and order size. */
    static final class Held implements AutoCloseable {
        private final Game game;
        private final Map<BuildingsTemplate, Map<Long, HeldFit>> fits = new IdentityHashMap<>(4);

        private Held(Game game) { this.game = game; }

        @Override public void close() { HELD.remove(); }
    }

    /**
     * The new units of() has fitted in the reading under way on this thread (heldWhile()); null outside one. WHY (R1g, 2026-11-20): the
     * auto-builder's advice (BuildAdvice.suggestFor(), pure: it reads the city and quotes) asks of() for every building under construction
     * at every count it tries (WorksValue.pendingLoads() and pendingPowerLoad(), through BuildAdvice.count()'s doubling and halving), each a
     * whole fit (EquipmentFit.fittedForNew()) of a city that does not change while it is read; once a city founded the 1900 way grew, that
     * was most of its month (thread dumps of R1g's 1900 playtest at month 1757, five in six inside EquipmentFit.priced()). A unit is a value
     * (final fields, unmodifiable maps), so the one fitted first is the one every later ask in the reading would have built. AP9: the
     * investor's staffing, cost and profit reads share the equipment choice too, so Fitout.of() prices the pieces NewUnit.of() uses.
     */
    private static final ThreadLocal<Held> HELD = new ThreadLocal<>();

    /**
     * Holds fits through one reading that changes nothing in the city. A reading inside another uses the outer hold;
     * by game identity the fits only serve the game that opened it. The default city opens no hold.
     */
    static Held hold(Game game) {
        if (game == null || !game.foundedUnfitted() || HELD.get() != null) return null;
        Held held = new Held(game);
        HELD.set(held);
        return held;
    }

    static <T> T heldWhile(Game game, Supplier<T> reading) {
        try (var held = hold(game)) {
            return reading.get();
        }
    }

    private static HeldFit heldFit(Game game, BuildingsTemplate t, long quantity) {
        Held held = HELD.get();
        if (held == null || held.game != game) return null;
        long key = EquipmentFit.choosesForOrder(game, t) ? quantity : 1;
        return held.fits.computeIfAbsent(t, ignored -> new HashMap<>()).computeIfAbsent(key, ignored -> new HeldFit());
    }

    /** Shares the chosen pieces between quotes and proposals at the top level of a reading. */
    static Set<String> fittedPieces(Game game, BuildingsTemplate t, long quantity, Supplier<Set<String>> price) {
        HeldFit held = resolving() || LicenceFees.pricing() ? null : heldFit(game, t, quantity);
        if (held == null) return price.get();
        if (held.pieces == null) held.pieces = price.get();
        return held.pieces;
    }

    /**
     * Runs a pricing with every proposal it asks for read as the template stands: fittedForNew()'s verdicts and the
     * process choice price the states they are given, exactly as before QN1, wherever they are asked from.
     */
    static <T> T standingWhile(Supplier<T> pricing) {
        boolean nested = RESOLVING.get();
        RESOLVING.set(true);
        try {
            return pricing.get();
        } finally {
            RESOLVING.set(nested);
        }
    }

    /** Whether a proposal is being resolved on this thread (inside fittedForNew()'s pricing): Fitout.of() reads the whole template there, as of() reads it standing (R1e). */
    static boolean resolving() { return RESOLVING.get(); }

    /** The template it is of: what is ordered, stacked and looked up. */
    public BuildingsTemplate template() { return template; }

    /** Whether it carries a chosen recipe of its own (a city founded the 1900 way), rather than the template as it stands. */
    public boolean proposed() { return recipe != null; }

    /** Its selected recipe's name; null for the template as it stands. */
    String recipeId() { return recipe == null ? null : recipe.getId(); }

    /** The selected processes for either state of the recipe piece, before applying this unit's fittings. */
    String[] recipeIds() { return recipeIds; }

    /** The pieces it would be fitted with; null for the template as it stands (every piece, in a city founded the default way). */
    public Set<String> fitted() { return fitted; }

    public int getElectricityConsumption() { return recipe == null ? template.getElectricityConsumption() : recipe.getElectricity(); }

    /**
     * PW8: the kW this unit will draw when it stands `months` from now: its draw, a home's at the year's (RealEstate.drawScaleAt() at
     * standsIn()), the draw it is billed when it stands. What a forecast of the grid, the wires or a works takes for a home proposed,
     * pending or being built.
     * WHY (REV-PW8 on 30e2a6531): the standing homes drew the year's and the forecasts took a new one at its nameplate, so a 1900
     * House added 1 kW to the plan and drew 22/720 of it once it stood.
     */
    public double drawIn(Game game, double months) {
        return getElectricityConsumption() * drawScaleIn(game, template, months);
    }

    /** ...the share of its draw a building of `t` draws when it stands `months` from now (RealEstate.drawScaleAt()): 1 where no game holds the year. */
    public static double drawScaleIn(Game game, BuildingsTemplate t, double months) {
        if (game == null || game.getSectors() == null || game.getSectors().realEstate() == null) return 1;
        return game.getSectors().realEstate().drawScaleAt(t, standsIn(game, months));
    }

    /** The game month a unit `months` from now stands in: this month at no lead, else the month its last part reaches (the forecasts' completedAt() counts it by then). */
    public static int standsIn(Game game, double months) {
        return game.getMonth() + (months > 0 ? (int) Math.ceil(months - 1e-9) : 0);
    }

    public double getWaterConsumption() { return recipe == null ? template.getWaterConsumption() : recipe.getWater(); }

    public double getGen() { return recipe == null ? template.getGen() : recipe.getGen(); }

    public double getConsumables() { return recipe == null ? template.getConsumables() : recipe.getConsumables(); }

    /** kW it buys from the grid, as BuildingsTemplate.powerBought() reads it. */
    public double powerBought() {
        if (recipe == null) return template.powerBought();
        double gen = getGen();
        int draw = getElectricityConsumption();
        return gen > 0 ? Math.max(0, draw - gen) : draw;
    }

    /** kW it sells the grid, as BuildingsTemplate.powerSold() reads it. */
    public double powerSold() {
        if (recipe == null) return template.powerSold();
        double gen = getGen();
        return gen > 0 ? Math.max(0, gen - getElectricityConsumption()) : 0;
    }

    /** kW it draws at an activity (PL1), as BuildingsTemplate.drawAt() reads it: its template's standing share of its own draw. */
    private double drawAt(double activity) { return getElectricityConsumption() * PowerDraw.factor(template, activity); }

    /** kW it buys from the grid at an activity, as BuildingsTemplate.powerBought(activity) reads it. */
    public double powerBought(double activity) {
        if (recipe == null) return template.powerBought(activity);
        if (PowerDraw.activity(activity) >= 1) return powerBought();
        double gen = getGen();
        return gen > 0 ? Math.max(0, drawAt(activity) - gen * PowerDraw.activity(activity)) : drawAt(activity);
    }

    /** kW it sells the grid at an activity, as BuildingsTemplate.powerSold(activity) reads it. */
    public double powerSold(double activity) {
        if (recipe == null) return template.powerSold(activity);
        if (PowerDraw.activity(activity) >= 1) return powerSold();
        double gen = getGen();
        return gen > 0 ? Math.max(0, gen * PowerDraw.activity(activity) - drawAt(activity)) : 0;
    }

    public Map<Good, Double> goodsMade() { return recipe == null ? template.goodsMade() : made; }

    public Map<Good, Double> goodsUsed() { return recipe == null ? template.goodsUsed() : used; }

    public double makes(Good good) { return recipe == null ? template.makes(good) : made.getOrDefault(good, 0.0); }

    public double uses(Good good) { return recipe == null ? template.uses(good) : used.getOrDefault(good, 0.0); }

    public double getProduction1() { return extras ? production : template.getProduction1(); }

    public double steamRailShare() { return extras ? steamRail : template.steamRailShare(); }

    public double crackerPetrol() { return extras ? petrol : template.crackerPetrol(); }

    /** The dig of the site it stands on (BuildingsTemplate.Site.dig()); 0 for a building on no resource's sites. */
    public double dig() {
        if (extras && template.recipeSite() != null) return dig;
        return template.site() == null ? 0 : template.site().dig();
    }

    @Override
    public String toString() {
        return "NewUnit[" + template.getName() + (recipe == null ? ", as it stands" : ", " + recipe.getId() + " " + fitted) + "]";
    }
}
