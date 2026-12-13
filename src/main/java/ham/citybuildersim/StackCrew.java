package ham.citybuildersim;

import java.util.Map;
import java.util.Set;
import java.util.TreeMap;
import java.util.function.LongFunction;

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
    record Committed(long quantity, Map<String, Long> unfitted) {
        Map<String, Long> afterOpening(Map<String, Long> perBuilding, long count) {
            Map<String, Long> counts = new TreeMap<>(unfitted);
            perBuilding.forEach((piece, missing) -> counts.merge(piece, count * missing, Long::sum));
            return counts;
        }
    }

    static Committed committed(Game game, BuildingsTemplate t, Set<String> looseFitted, long completing) {
        BuildingsStacks stack = game.getBuildingManager().getStack(t);
        if (stack == null) return new Committed(0, Map.of());
        long standing = Math.max(0, stack.getQuantity() - completing);
        long remaining = Math.max(0, standing - game.getBuildingManager().getControl().closingOf(t.getId()));
        long queued = pending(game, t, stack);
        return new Committed(remaining + queued, equipmentAbsences(stack, looseFitted, standing, remaining, queued));
    }

    /** A fresh order after the committed site opens. Positive entries are added posts. */
    static long[] opening(Game game, NewUnit unit, long count) {
        if (count == 0) return new long[JOBS.length];
        if (!unit.proposed()) return linear(unit.template(), count);
        BuildingsTemplate t = unit.template();
        BuildingsStacks stack = game.getBuildingManager().getStack(t);
        long pending = pending(game, t, stack);
        return change(game, t, stack, unit, pending, pending + count);
    }

    /** A sequence of fresh quotes against the same standing and committed fleet. */
    static LongFunction<long[]> openingProjection(Game game, NewUnit unit) {
        BuildingsTemplate t = unit.template();
        if (!game.foundedUnfitted() || !t.hasRecipeChoice()) return count -> opening(game, unit, count);
        BuildingsStacks stack = game.getBuildingManager().getStack(t);
        long standing = stack == null ? 0 : stack.getQuantity();
        long remaining = Math.max(0, standing - game.getBuildingManager().getControl().closingOf(t.getId()));
        long pending = pending(game, t, stack);
        long[] before = project(game, t, stack, unit, pending, pending);
        Map<String, Long> committed = equipmentAbsences(stack, unit.fitted(), standing, remaining, pending);
        String[] ids = t.hasRunningRecipes() ? t.runningRecipeIds() : unit.recipeIds();
        return count -> {
            Map<String, Long> counts = new TreeMap<>(committed);
            countAbsences(t, unit.fitted(), count, counts);
            return subtract(RecipeChanges.crewAt(game, t, counts, remaining + pending + count, ids), before);
        };
    }

    /** The site's opening crew by itself, after closures already ordered. */
    static long[] onSite(Game game, BuildingsStacks stack) {
        BuildingsTemplate t = stack.getBuilding();
        long count = pending(game, t, stack);
        if (!game.foundedUnfitted() || !t.hasRecipeChoice()) return linear(t, count);
        NewUnit loose = count > 0 && (stack.getLooseOnSite() > 0 || !t.hasRunningRecipes()) ? NewUnit.of(game, t) : null;
        return change(game, t, stack, loose, 0, count);
    }

    /** A gate that asks for units on this site and any new units after them. */
    static long[] withOwnSites(Game game, NewUnit unit, long count) {
        if (!unit.proposed()) return linear(unit.template(), count);
        return staged(game, unit, 0, count);
    }

    /** Open a prefix of the queue, then any new units in the plan, or close units with a negative count. */
    static long[] staged(Game game, NewUnit unit, long before, long after) {
        BuildingsTemplate t = unit.template();
        if (before >= 0 && after >= 0 && (!game.foundedUnfitted() || !t.hasRecipeChoice())) return linear(t, after - before);
        return change(game, t, game.getBuildingManager().getStack(t), unit, before, after);
    }

    /** Raw crew of standing units after committed closures and an additional signed change. */
    static long[] standing(Game game, BuildingsTemplate t, long count) {
        BuildingsStacks stack = game.getBuildingManager().getStack(t);
        return project(game, t, stack, count > 0 ? NewUnit.of(game, t) : null, count, 0);
    }

    /** Difference from the standing crew after committed closures. Negative entries are removed posts. */
    static long[] standingChange(Game game, BuildingsTemplate t, long count) {
        BuildingsStacks stack = game.getBuildingManager().getStack(t);
        return subtract(project(game, t, stack, count > 0 ? NewUnit.of(game, t) : null, count, 0),
                project(game, t, stack, null, 0, 0));
    }

    private static long[] change(Game game, BuildingsTemplate t, BuildingsStacks stack, NewUnit unit, long before, long after) {
        if (before == after) return new long[JOBS.length];
        long pending = pending(game, t, stack);
        return subtract(project(game, t, stack, unit, after, pending), project(game, t, stack, unit, before, pending));
    }

    private static long[] project(Game game, BuildingsTemplate t, BuildingsStacks stack, NewUnit unit,
                                  long count, long pending) {
        long standing = stack == null ? 0 : stack.getQuantity();
        long closing = game.getBuildingManager().getControl().closingOf(t.getId());
        long remaining = Math.max(0, standing - closing + Math.min(0, count));
        long quantity = remaining + Math.max(0, count);
        if (quantity == 0) return new long[JOBS.length];
        if (quantity == standing && count <= 0 && closing == 0) {
            long[] posts = new long[JOBS.length];
            for (JobType job : JOBS) posts[job.ordinal()] = stack.getTotalJobs(job);
            return posts;
        }
        if (!game.foundedUnfitted() || !t.hasRecipeChoice()) return linear(t, quantity);

        long onSite = Math.max(0, Math.min(pending, count));
        Map<String, Long> counts = equipmentAbsences(stack, unit == null ? null : unit.fitted(), standing, remaining, onSite);
        countAbsences(t, unit == null ? null : unit.fitted(), Math.max(0, count - pending), counts);
        String[] ids = t.hasRunningRecipes() || unit == null || !unit.proposed() ? t.runningRecipeIds() : unit.recipeIds();
        return RecipeChanges.crewAt(game, t, counts, quantity, ids);
    }

    private static Map<String, Long> equipmentAbsences(BuildingsStacks stack, Set<String> looseFitted, long standing,
                                                        long remaining, long onSite) {
        Map<String, Long> counts = new TreeMap<>();
        if (remaining > 0) counts.putAll(stack.unfittedAfterScrapping(standing - remaining, remaining));
        if (onSite > 0) stack.countSiteAbsences(onSite, looseFitted, counts);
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

    private static long[] linear(BuildingsTemplate t, long count) {
        long[] posts = new long[JOBS.length];
        for (JobType job : JOBS) posts[job.ordinal()] = count * t.getJobs(job);
        return posts;
    }

    private static long[] subtract(long[] after, long[] before) {
        for (int i = 0; i < after.length; i++) after[i] -= before[i];
        return after;
    }
}
