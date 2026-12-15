package ham.citybuildersim;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.TreeMap;

/**
 * The whole crew of a projected stack and the signed change between two states.
 *
 * WHY (SCH1): opening or retiring a unit changes the physical mix and can put a
 * fractional qualification requirement on the other side of a whole post.
 */
final class StackCrew {
    private static final JobType[] JOBS = JobType.values();

    private StackCrew() {}

    /** The standing and saved on-site equipment to which either opening alternative is added. */
    static FleetEconomics.State committed(Game game, BuildingsTemplate t, Set<String> looseFitted, long completing, String[] ids) {
        return committed(game, t, looseFitted, completing, ids, false);
    }

    static FleetEconomics.State committed(Game game, BuildingsTemplate t, Set<String> looseFitted, long completing,
                                          String[] ids, boolean frozenOnly) {
        BuildingsStacks stack = game.getBuildingManager().getStack(t);
        if (stack == null) return new FleetEconomics.State(0, Map.of(), ids);
        long standing = Math.max(0, stack.getQuantity() - completing);
        long remaining = Math.max(0, standing - game.getBuildingManager().getControl().closingOf(t.getId()));
        long queued = pending(game, t, stack);
        long skipLoose = frozenOnly ? Math.min(queued, stack.getLooseOnSite()) : 0;
        queued -= skipLoose;
        return new FleetEconomics.State(Math.addExact(remaining, queued),
                equipmentAbsences(game, stack, looseFitted, standing, remaining, queued, skipLoose), ids);
    }

    static Set<String> looseFit(Game game, BuildingsStacks stack) {
        if (stack == null || !game.foundedUnfitted() || stack.getBuilding().getEquipment().isEmpty()
                || pending(game, stack.getBuilding(), stack) == 0) return null;
        long loose = stack.getLooseOnSite();
        return loose == 0 ? null : EquipmentFit.fittedOnSite(game, stack.getBuilding(), loose);
    }

    static FleetEconomics.State remaining(Game game, BuildingsTemplate t, String[] ids) {
        return committedStanding(game, t, 0, ids);
    }

    /** Everything already paid for, with an optional site left for the staffing request itself. */
    static FleetEconomics.State committed(Game game, BuildingsStacks stack, boolean includeSite, String[] ids) {
        BuildingsTemplate t = stack.getBuilding();
        return includeSite && pending(game, t, stack) > 0 ? committed(game, t, looseFit(game, stack), 0, ids)
                : remaining(game, t, ids);
    }

    static FleetEconomics.State committedStanding(Game game, BuildingsTemplate t, long completing, String[] ids) {
        BuildingsStacks stack = game.getBuildingManager().getStack(t);
        long standing = stack == null ? 0 : Math.max(0, stack.getQuantity() - completing);
        long remaining = Math.max(0, standing - game.getBuildingManager().getControl().closingOf(t.getId()));
        return new FleetEconomics.State(remaining, equipmentAbsences(game, stack, null, standing, remaining, 0), ids);
    }

    /** A fresh order after the committed site opens. Positive entries are added posts. */
    static long[] opening(Game game, NewUnit unit, long count) {
        if (count == 0) return new long[JOBS.length];
        if (!unit.proposed() && !FleetEconomics.hasSectorForms(unit.template())) return linear(unit.template(), count);
        return new Opening(game, unit).at(count);
    }

    /** Every fit the opening decision could select. Including infeasible combinations weakens the bound safely. */
    static List<Opening> openingAlternatives(Game game, NewUnit unit) {
        return openingUnits(game, unit).stream().map(alternative -> new Opening(game, alternative)).toList();
    }

    static List<NewUnit> openingUnits(Game game, NewUnit unit) {
        if (!unit.proposed() || !EquipmentFit.choosesForOrder(game, unit.template())) return List.of(unit);
        List<Set<String>> fits = new ArrayList<>();
        fits.add(Set.of());
        for (Equipment piece : unit.template().getEquipment()) {
            if (!piece.knownAt(game.getMonth(), game.getResearch())) continue;
            int known = fits.size();
            for (int added = 0; added < known; added++) {
                Set<String> fit = new HashSet<>(fits.get(added));
                fit.add(piece.getId());
                fits.add(fit);
            }
        }
        List<NewUnit> choices = new ArrayList<>(fits.size());
        for (Set<String> fit : fits) choices.add(NewUnit.withFit(game, Fitout.fromFitted(unit.template(), fit)));
        return choices;
    }

    static RecipeChanges.CrewRange[] openingRange(List<Opening> choices, long lo, long hi) {
        RecipeChanges.CrewRange[] result = null;
        for (Opening choice : choices) {
            RecipeChanges.CrewRange[] possible = choice.range(lo, hi);
            if (result == null) result = possible;
            else for (int i = 0; i < result.length; i++)
                result[i] = new RecipeChanges.CrewRange(Math.min(result[i].low(), possible[i].low()),
                        Math.max(result[i].high(), possible[i].high()));
        }
        return result;
    }

    /** Fixed inputs of a batch of quotes, with bounds from the same saved equipment and recipes. */
    static final class Opening {
        private final Game game;
        private final BuildingsTemplate template;
        private final long[] before;
        private final long committed;
        private final FleetEconomics.State fleet;
        private final Map<String, Long> offTheOrder;
        private final Map<BuildingsTemplate, FleetEconomics.State> surroundings;
        private final double trucksAhead;

        Opening(Game game, NewUnit unit) {
            this(game, unit, FleetPlan.ProjectedCity.EMPTY);
        }

        Opening(Game game, NewUnit unit, FleetPlan.ProjectedCity ahead) {
            this(game, unit.template(), unit.fitted(), unit.recipeIds(), ahead);
        }

        /** Also used by equipment-only templates, whose new units keep the template's operating figures. */
        Opening(Game game, BuildingsTemplate template, Set<String> fitted, String[] recipes) {
            this(game, template, fitted, recipes, FleetPlan.ProjectedCity.EMPTY);
        }

        private Opening(Game game, BuildingsTemplate template, Set<String> fitted, String[] recipes,
                        FleetPlan.ProjectedCity ahead) {
            this.game = game;
            this.template = template;
            BuildingsStacks stack = game.getBuildingManager().getStack(template);
            long standing = stack == null ? 0 : stack.getQuantity();
            long remaining = Math.max(0, standing - game.getBuildingManager().getControl().closingOf(template.getId()));
            long queued = pending(game, template, stack);
            committed = Math.addExact(remaining, queued);
            boolean sector = FleetEconomics.hasSectorForms(template);
            surroundings = sector ? ahead.surroundings(game, template.getOperator(), template, true, false) : null;
            trucksAhead = ahead.deliveredTrucks();
            if (sector || fitted != null && game.foundedUnfitted()) {
                String[] ids = template.hasRunningRecipes() || recipes == null ? template.runningRecipeIds() : recipes;
                Set<String> loose = looseFit(game, stack);
                fleet = new FleetEconomics.State(committed, equipmentAbsences(game, stack, loose, standing, remaining, queued), ids);
                before = standing > 0 && standing == remaining && queued == 0 && fleet.unfitted().equals(stack.getUnfittedView())
                        ? installedCrew(stack) : FleetEconomics.crewAt(game, template, fleet);
                offTheOrder = fitted == null ? Map.of() : RecipeChanges.counts(template, fitted);
            } else {
                before = null;
                fleet = null;
                offTheOrder = null;
            }
        }

        long room() { return Long.MAX_VALUE - committed; }

        long[] at(long count) {
            if (count > room()) throw new ArithmeticException("stack quantity overflow");
            if (before == null) return linear(template, count);
            return economics(count).crew();
        }

        FleetEconomics economics(long count) {
            return economics(count, FleetEconomics.openingTrucks(template, offTheOrder, count));
        }

        FleetEconomics economics(long count, double deliveredTrucks) {
            double held = FleetEconomics.currentTrucks(game, template) + trucksAhead;
            return fleet == null ? null : new FleetEconomics(game, template, fleet, fleet.withOpening(offTheOrder, count),
                    before, surroundings, held, held + deliveredTrucks);
        }

        double equipmentRoyaltyBefore(double rate) {
            return fleet == null ? 0 : economics(0).equipmentRoyaltyBefore(rate);
        }

        RecipeChanges.CrewRange[] range(long lo, long hi) {
            return range(lo, hi, true);
        }

        RecipeChanges.CrewRange[] range(long lo, long hi, boolean delivery) {
            if (before == null) {
                RecipeChanges.CrewRange[] jobs = new RecipeChanges.CrewRange[JOBS.length];
                RecipeChanges.CrewRange quantity = new RecipeChanges.CrewRange(lo, hi);
                for (JobType job : JOBS) jobs[job.ordinal()] = quantity.times(template.getJobs(job));
                return jobs;
            }
            FleetEconomics.State first = fleet.withOpening(offTheOrder, lo), last = fleet.withOpening(offTheOrder, hi);
            if (surroundings != null) return FleetEconomics.sectorRange(game, template, surroundings, fleet, first, last,
                    delivery ? FleetEconomics.openingTrucks(template, offTheOrder, lo) : 0,
                    delivery ? FleetEconomics.openingTrucks(template, offTheOrder, hi) : 0);
            RecipeChanges.CrewRange[] jobs = RecipeChanges.crewRange(game, template, first.unfitted(),
                    last.unfitted(), committed + lo, committed + hi, fleet.recipes());
            for (int j = 0; j < jobs.length; j++) jobs[j] = jobs[j].minus(RecipeChanges.CrewRange.point(before[j]));
            return jobs;
        }

    }

    private static long[] installedCrew(BuildingsStacks stack) {
        long[] posts = new long[JOBS.length];
        for (JobType job : JOBS) posts[job.ordinal()] = stack.getTotalJobs(job);
        return posts;
    }

    /** The site's opening crew by itself, after closures already ordered. */
    static long[] onSite(Game game, BuildingsStacks stack) {
        BuildingsTemplate t = stack.getBuilding();
        long count = pending(game, t, stack);
        if (!FleetEconomics.hasSectorForms(t) && (!game.foundedUnfitted() || !t.hasRecipeChoice())) return linear(t, count);
        if (FleetEconomics.hasSectorForms(t)) return change(game, t, stack, null, 0, count);
        return change(game, t, stack, null, 0, count);
    }

    /** The standing fleet and the same fleet after the frozen lots on its site open. */
    static FleetEconomics siteEconomics(Game game, BuildingsStacks stack, NewUnit loose, String[] ids) {
        BuildingsTemplate t = stack.getBuilding();
        long standing = stack.getQuantity();
        long remaining = Math.max(0, standing - game.getBuildingManager().getControl().closingOf(t.getId()));
        long count = pending(game, t, stack);
        Set<String> fitted = loose == null ? null : loose.fitted();
        FleetEconomics.State before = new FleetEconomics.State(remaining, equipmentAbsences(game, stack, fitted, standing, remaining, 0), ids);
        FleetEconomics.State after = new FleetEconomics.State(Math.addExact(remaining, count),
                equipmentAbsences(game, stack, fitted, standing, remaining, count), ids);
        return new FleetEconomics(game, t, before, after, project(game, t, stack, loose, 0, count));
    }

    /** A gate that asks for units on this site and any new units after them. */
    static long[] withOwnSites(Game game, NewUnit unit, long count) {
        if (!unit.proposed() && !FleetEconomics.hasSectorForms(unit.template())) return linear(unit.template(), count);
        return staged(game, unit, 0, count);
    }

    /** Open a prefix of the queue, then any new units in the plan, or close units with a negative count. */
    static long[] staged(Game game, NewUnit unit, long before, long after) {
        BuildingsTemplate t = unit.template();
        if (before >= 0 && after >= 0 && !FleetEconomics.hasSectorForms(t) && (!game.foundedUnfitted() || !t.hasRecipeChoice())) return linear(t, after - before);
        return change(game, t, game.getBuildingManager().getStack(t), unit, before, after);
    }

    /** Raw crew of standing units after committed closures and an additional signed change. */
    static long[] standing(Game game, BuildingsTemplate t, long count) {
        BuildingsStacks stack = game.getBuildingManager().getStack(t);
        return project(game, t, stack, count > 0 ? NewUnit.of(game, t, count) : null, count, 0);
    }

    /** Difference from the standing crew after committed closures. Negative entries are removed posts. */
    static long[] standingChange(Game game, BuildingsTemplate t, long count) {
        BuildingsStacks stack = game.getBuildingManager().getStack(t);
        if (FleetEconomics.hasSectorForms(t)) return change(game, t, stack, count > 0 ? NewUnit.of(game, t, count) : null, 0, count);
        return subtract(project(game, t, stack, count > 0 ? NewUnit.of(game, t, count) : null, count, 0),
                project(game, t, stack, null, 0, 0));
    }

    private static long[] change(Game game, BuildingsTemplate t, BuildingsStacks stack, NewUnit unit, long before, long after) {
        if (before == after) return new long[JOBS.length];
        long pending = pending(game, t, stack);
        if (FleetEconomics.hasSectorForms(t)) {
            long standing = stack == null ? 0 : stack.getQuantity();
            long closing = game.getBuildingManager().getControl().closingOf(t.getId());
            Set<String> loose = looseFit(game, stack);
            FleetEconomics.State old = stateFor(game, t, stack, unit, loose, standing, Math.max(0, standing - closing + Math.min(0, before)), before, pending);
            FleetEconomics.State next = stateFor(game, t, stack, unit, loose, standing, Math.max(0, standing - closing + Math.min(0, after)), after, pending);
            Map<String, Long> off = unit == null || unit.fitted() == null ? null : RecipeChanges.counts(t, unit.fitted());
            double held = FleetEconomics.currentTrucks(game, t);
            return new FleetEconomics(game, t, old, next, null, null,
                    held + FleetEconomics.openingTrucks(t, off, Math.max(0, before - pending)),
                    held + FleetEconomics.openingTrucks(t, off, Math.max(0, after - pending))).crew();
        }
        return subtract(project(game, t, stack, unit, after, pending), project(game, t, stack, unit, before, pending));
    }

    private static long[] project(Game game, BuildingsTemplate t, BuildingsStacks stack, NewUnit unit,
                                  long count, long pending) {
        long standing = stack == null ? 0 : stack.getQuantity();
        long closing = game.getBuildingManager().getControl().closingOf(t.getId());
        long remaining = Math.max(0, standing - closing + Math.min(0, count));
        long quantity = Math.addExact(remaining, Math.max(0, count));
        if (quantity == 0) return new long[JOBS.length];
        if (quantity == standing && count <= 0 && closing == 0 && game.getFittings().isEmpty()) return installedCrew(stack);
        if (!game.foundedUnfitted() || !t.hasRecipeChoice()) return linear(t, quantity);

        return FleetEconomics.crewAt(game, t, stateFor(game, t, stack, unit, looseFit(game, stack), standing, remaining, count, pending));
    }

    private static FleetEconomics.State stateFor(Game game, BuildingsTemplate t, BuildingsStacks stack, NewUnit unit, Set<String> loose,
                                                  long standing, long remaining, long count, long pending) {
        long onSite = Math.max(0, Math.min(pending, count));
        Map<String, Long> counts = equipmentAbsences(game, stack, loose, standing, remaining, onSite);
        countAbsences(t, unit == null ? null : unit.fitted(), Math.max(0, count - pending), counts);
        String[] ids = t.hasRunningRecipes() || unit == null || !unit.proposed() ? t.runningRecipeIds() : unit.recipeIds();
        return new FleetEconomics.State(Math.addExact(remaining, Math.max(0, count)), counts, ids);
    }

    private static Map<String, Long> equipmentAbsences(Game game, BuildingsStacks stack, Set<String> looseFitted, long standing,
                                                        long remaining, long onSite) {
        return equipmentAbsences(game, stack, looseFitted, standing, remaining, onSite, 0);
    }

    private static Map<String, Long> equipmentAbsences(Game game, BuildingsStacks stack, Set<String> looseFitted, long standing,
                                                        long remaining, long onSite, long skipLoose) {
        Map<String, Long> counts = new TreeMap<>();
        if (remaining > 0) counts.putAll(stack.unfittedAfterScrapping(standing - remaining, remaining));
        if (!game.getFittings().isEmpty())
            counts.replaceAll((id, absent) -> Math.max(0, absent - game.getFittings().onSite(stack.getBuilding().getId(), id)));
        if (onSite > 0) stack.countSiteAbsences(onSite, skipLoose, looseFitted, counts);
        return counts;
    }

    static void countAbsences(BuildingsTemplate t, Set<String> fitted, long count, Map<String, Long> counts) {
        if (count <= 0 || fitted == null) return;
        for (Equipment piece : t.getEquipment())
            if (!fitted.contains(piece.getId())) counts.merge(piece.getId(), count, Long::sum);
    }

    private static long pending(Game game, BuildingsTemplate t, BuildingsStacks stack) {
        return stack == null || game.getBuildingManager().getControl().isCancelling(ConstructionControl.keyOf(t))
                ? 0 : stack.getUnderConstruction();
    }

    static long[] linear(BuildingsTemplate t, long count) {
        long[] posts = new long[JOBS.length];
        for (JobType job : JOBS) posts[job.ordinal()] = Math.multiplyExact(count, t.getJobs(job));
        return posts;
    }

    private static long[] subtract(long[] after, long[] before) {
        for (int i = 0; i < after.length; i++) after[i] = Math.subtractExact(after[i], before[i]);
        return after;
    }
}
