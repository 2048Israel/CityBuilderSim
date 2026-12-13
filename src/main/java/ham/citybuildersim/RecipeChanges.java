package ham.citybuildersim;

import java.util.EnumMap;
import java.util.Map;
import java.util.TreeMap;

/**
 * Composes independent discovery changes on the selected process recipe.
 *
 * WHY (R2d): a second whole recipe erased the first piece's effect. Each undo
 * is summed from an immutable anchor, in code order, and rounded only once.
 * Recipe decisions are saved in the existing recipe ids after "~"; fitting
 * counts are read on application, including after a construction site opens.
 */
public final class RecipeChanges {
    private RecipeChanges() { }

    /** Coal tonnes replacing a modern litre of rail diesel: 36 MJ/L, 24 GJ/t,
     * and the study's 28% / 7.5% efficiencies (research-1900 PE21, estimate). */
    public static final double RAIL_COAL_TONNES_PER_DIESEL_LITRE = 36.0 / 24000 * 28 / 7.5;

    /** Saved recipe decisions only; equipment remains on the stack's own counts. */
    static String choose(BuildingsTemplate t, String base, int month, Research found, Recipes.Prices p) {
        StringBuilder id = new StringBuilder(base);
        Map<String, Long> absent = new TreeMap<>();
        for (RecipeChange c : t.getRecipeChanges()) absent.put(c.code(), c.knownAt(month, found) ? 0L : 1L);
        for (RecipeChange c : t.getRecipeChanges()) {
            if (c.piece() != null) continue;
            boolean known = c.knownAt(month, found);
            double gross = known ? gain(t, c, p, new Absences(1, absent), base(t, base)) : 0;
            if (!known || gross - LicenceFees.onGain(c.since(), month, found, gross) < 0) {
                id.append('~').append(c.code());
                absent.put(c.code(), 1L);
            }
        }
        return id.toString();
    }

    /** Resolves a saved composite recipe id without reading a new month's prices. */
    static Recipe decode(BuildingsTemplate t, String id) {
        String[] parts = id.split("~");
        Recipe base = t.getRecipe(parts[0]);
        if (base == null) return null;
        Map<String, Double> absent = new TreeMap<>();
        for (int i = 1; i < parts.length; i++) absent.put(parts[i], 1.0);
        Recipe composed = compose(t, base, absent, id);
        java.util.List<String> before = new java.util.ArrayList<>();
        for (RecipeChange c : t.getRecipeChanges()) {
            if (c.piece() != null || !absent.containsKey(c.code())) continue;
            ResearchCatalog.Entry entry = ResearchCatalog.get().entry(c.since());
            if (entry != null) before.add(entry.name());
        }
        if (before.isEmpty()) return composed;
        String label = base.getId().equals(Recipe.DEFAULT_ID) ? "Before " + String.join(", ", before)
                : base.getName() + " (before " + String.join(", ", before) + ")";
        return composed.withName(label);
    }

    /** A fresh recipe with the stated fractions of each undo. Order is immaterial. */
    public static Recipe compose(BuildingsTemplate t, Recipe base, Map<String, Double> absent, String id) {
        return compose(t, base, 1, base, 0, new Absences(1, absent), id);
    }

    /** Mixes the unrounded process contributions given the actual missing counts, before dependencies limit their overlap. */
    public static Recipe compose(BuildingsTemplate t, Recipe a, long na, Recipe b, long nb,
                                 Map<String, Long> absent, String id) {
        long quantity = Math.max(1, Math.max(0, na) + Math.max(0, nb));
        return compose(t, a, na, b, nb, new Absences(quantity, absent), id);
    }

    private static Recipe compose(BuildingsTemplate t, Recipe a, long na, Recipe b, long nb, Absences absent, String id) {
        na = Math.max(0, na);
        nb = Math.max(0, nb);
        if (na + nb == 0) na = 1;
        if (na == 0) { a = b; na = nb; nb = 0; }
        boolean same = nb == 0 || a.getId().equals(b.getId());
        long quantity = na + nb;
        double all = na + (double) nb;
        Map<Good, Double> made = new EnumMap<>(Good.class), used = new EnumMap<>(Good.class);
        if (same) {
            made.putAll(a.makes());
            used.putAll(a.uses());
        } else {
            for (Good g : Good.values()) {
                double m = (na * a.makes().getOrDefault(g, 0.0) + nb * b.makes().getOrDefault(g, 0.0)) / all;
                double u = (na * a.uses().getOrDefault(g, 0.0) + nb * b.uses().getOrDefault(g, 0.0)) / all;
                if (m > 0) made.put(g, m);
                if (u > 0) used.put(g, u);
            }
        }
        double draw = same ? a.getElectricity() : (na * (double) a.getElectricity() + nb * (double) b.getElectricity()) / all;
        double gen = same ? a.getGen() : (na * a.getGen() + nb * b.getGen()) / all;
        double water = same ? a.getWater() : (na * a.getWater() + nb * b.getWater()) / all;
        double consumables = same ? a.getConsumables() : (na * a.getConsumables() + nb * b.getConsumables()) / all;
        for (RecipeChange c : t.getRecipeChanges()) {
            double share = absent.share(c);
            if (!(share >= 0 && share <= 1)) throw new IllegalArgumentException("undo share " + share);
            if (share == 0) continue;
            for (var e : c.makes().entrySet()) made.merge(e.getKey(), share * e.getValue(), Double::sum);
            for (var e : c.uses().entrySet()) used.merge(e.getKey(), share * e.getValue(), Double::sum);
            draw += share * c.electricity();
            gen += share * c.gen();
            water += share * c.water();
            consumables += share * c.consumables();
        }
        Crew crew = crew(t, a, na, b, nb, absent);
        return new Recipe(id, a.getName(), a.getSince(), a.getNeedsEquipment(), false,
                made, used, crew.jobs(), (int) Math.round(draw), gen, water, consumables,
                crew.fleetJobs(), quantity, quantity == 1 ? crew.diplomaPosts() : Double.NaN);
    }

    /** The rounded one-building figures and the whole-stack qualification count. */
    private record Crew(int[] jobs, long[] fleetJobs, double diplomaPosts) {
        long[] posts(long quantity, double diplomaShare) {
            long[] total = fleetJobs == null ? new long[jobs.length] : fleetJobs;
            int transfer = JobQualifications.transferred(jobs[JobType.DIPLOMA.ordinal()], diplomaShare);
            for (JobType job : JobType.values()) {
                int i = job.ordinal();
                if (fleetJobs == null) total[i] = Math.multiplyExact(quantity, jobs[i]);
                total[i] = Math.addExact(total[i], Math.multiplyExact(quantity, JobQualifications.posts(job, 0, transfer)));
            }
            return total;
        }
    }

    private static Crew crew(BuildingsTemplate t, Recipe a, long na, Recipe b, long nb, Absences absent) {
        long quantity = na + nb;
        boolean same = nb == 0 || a.getId().equals(b.getId());
        double all = na + (double) nb;
        double[] posts = new double[JobType.values().length];
        for (JobType job : JobType.values())
            posts[job.ordinal()] = same ? a.physicalJobs(job)
                    : (na * (double) a.physicalJobs(job) + nb * (double) b.physicalJobs(job)) / all;
        double diplomaPosts = same ? quantity * a.unroundedDiplomaPosts()
                : na * a.unroundedDiplomaPosts() + nb * b.unroundedDiplomaPosts();
        for (RecipeChange change : t.getRecipeChanges()) {
            double share = absent.share(change);
            if (share == 0) continue;
            for (var e : change.jobs().entrySet()) posts[e.getKey().ordinal()] += share * e.getValue();
            diplomaPosts += absent.affected(change, share)
                    * (change.jobs().getOrDefault(JobType.DIPLOMA, 0.0) - change.diplomaTransfer());
        }
        int[] jobs = new int[posts.length];
        for (int i = 0; i < jobs.length; i++) jobs[i] = (int) Math.round(posts[i]);

        // Keep the original rounded physical crew. Requirements follow the actual stage and fitting counts across the fleet.
        int hands = JobType.NO_DIPLOMA.ordinal(), diplomas = JobType.DIPLOMA.ordinal();
        int basicCrew = jobs[hands] + jobs[diplomas];
        long qualified = Math.round(diplomaPosts);
        long ordinary = Math.subtractExact(Math.multiplyExact(quantity, basicCrew), qualified);
        if (qualified < 0 || ordinary < 0) throw new IllegalArgumentException("invalid crew on " + t.getName());
        jobs[diplomas] = (int) Math.round(qualified / all);
        jobs[hands] = basicCrew - jobs[diplomas];
        long[] fleet = null;
        if (qualified != quantity * jobs[diplomas]) {
            fleet = new long[jobs.length];
            for (int i = 0; i < jobs.length; i++) fleet[i] = Math.multiplyExact(quantity, jobs[i]);
            fleet[diplomas] = qualified;
            fleet[hands] = ordinary;
        }
        return new Crew(jobs, fleet, diplomaPosts);
    }

    /** Outward-rounded intervals in the same operations as the fleet's crew calculation. */
    record CrewRange(double low, double high) {
        static CrewRange point(double value) { return new CrewRange(value, value); }

        CrewRange plus(CrewRange other) {
            return new CrewRange(Math.nextDown(low + other.low), Math.nextUp(high + other.high));
        }

        CrewRange minus(CrewRange other) {
            return new CrewRange(Math.nextDown(low - other.high), Math.nextUp(high - other.low));
        }

        CrewRange times(double factor) { return times(point(factor)); }

        CrewRange times(CrewRange other) {
            double a = low * other.low, b = low * other.high, c = high * other.low, d = high * other.high;
            return new CrewRange(Math.nextDown(Math.min(Math.min(a, b), Math.min(c, d))),
                    Math.nextUp(Math.max(Math.max(a, b), Math.max(c, d))));
        }

        CrewRange over(CrewRange positive) {
            return times(new CrewRange(Math.nextDown(1 / positive.high), Math.nextUp(1 / positive.low)));
        }

        CrewRange rounded() { return new CrewRange(Math.round(low), Math.round(high)); }
    }

    /** Bounds on each job over a sequence of openings against fixed saved equipment counts. */
    static CrewRange[] crewRange(Game game, BuildingsTemplate t, Map<String, Long> first, Map<String, Long> last,
                                 long lo, long hi, String[] ids) {
        CrewRange quantity = new CrewRange(lo, hi);
        String piece = t.recipePieceId();
        long oldLo = piece == null ? 0 : first.getOrDefault(piece, 0L);
        long oldHi = piece == null ? 0 : last.getOrDefault(piece, 0L);
        CrewRange fitted = new CrewRange(lo - oldLo, hi - oldHi);
        CrewRange unfitted = new CrewRange(oldLo, oldHi);
        Recipe a = base(t, ids[0]), b = base(t, ids[1]);
        boolean same = oldHi == 0 || lo == oldLo && hi == oldHi || a.getId().equals(b.getId());
        if (lo == oldLo && hi == oldHi) a = b;
        JobType[] types = JobType.values();
        CrewRange[] jobs = new CrewRange[types.length];
        for (JobType job : types) jobs[job.ordinal()] = same ? CrewRange.point(a.physicalJobs(job))
                : fitted.times(a.physicalJobs(job)).plus(unfitted.times(b.physicalJobs(job))).over(quantity);

        // Each missing fraction is (committed + either zero or the new count) / quantity.
        // Between the two endpoints this fraction is monotone. Dependencies multiply two such fractions.
        Absences start = absencesAt(game, t, first, lo, ids, false), end = absencesAt(game, t, last, hi, ids, false);
        CrewRange diploma = same ? quantity.times(a.unroundedDiplomaPosts())
                : fitted.times(a.unroundedDiplomaPosts()).plus(unfitted.times(b.unroundedDiplomaPosts()));
        for (RecipeChange change : t.getRecipeChanges()) {
            CrewRange share = fractions(start, end, change.code());
            CrewRange affected = new CrewRange(start.count(change.code()), end.count(change.code()));
            if (change.after() != null) {
                share = share.times(CrewRange.point(1).minus(fractions(start, end, change.after())));
                affected = share.times(quantity);
            }
            for (var e : change.jobs().entrySet())
                jobs[e.getKey().ordinal()] = jobs[e.getKey().ordinal()].plus(share.times(e.getValue()));
            diploma = diploma.plus(affected.times(change.jobs().getOrDefault(JobType.DIPLOMA, 0.0) - change.diplomaTransfer()));
        }
        int hands = JobType.NO_DIPLOMA.ordinal(), diplomas = JobType.DIPLOMA.ordinal();
        for (int i = 0; i < jobs.length; i++) jobs[i] = jobs[i].rounded();
        // The no-undo, homogeneous case uses the catalogue's whole crew, even if its recipe carries fractions.
        if (same && t.getRecipeChanges().isEmpty()) {
            int whole = a.getJobs(JobType.DIPLOMA);
            int transfer = t.qualificationsByYear() ? JobQualifications.transferred(whole, JobQualifications.share(game.getMonth())) : 0;
            for (JobType job : types) jobs[job.ordinal()] = quantity.times(JobQualifications.posts(job, a.getJobs(job), transfer));
            return jobs;
        }
        CrewRange basic = jobs[hands].plus(jobs[diplomas]).times(quantity);
        diploma = diploma.rounded();
        if (t.qualificationsByYear()) {
            CrewRange perUnit = diploma.over(quantity).rounded();
            double share = JobQualifications.share(game.getMonth());
            // transfer(x) = x - round(x * share) is nondecreasing for nonnegative whole x and 0 <= share <= 1.
            CrewRange transfer = new CrewRange(JobQualifications.transferred((int) Math.max(0, perUnit.low), share),
                    JobQualifications.transferred((int) Math.max(0, perUnit.high), share));
            diploma = diploma.minus(quantity.times(transfer));
        }
        for (int i = 0; i < jobs.length; i++) jobs[i] = jobs[i].times(quantity);
        jobs[hands] = basic.minus(diploma);
        jobs[diplomas] = diploma;
        return jobs;
    }

    private static CrewRange fractions(Absences first, Absences last, String code) {
        double a = first.count(code) / first.quantity(), b = last.count(code) / last.quantity();
        // For long stacks each cast and the division can round in the same direction.
        double min = Math.min(a, b), max = Math.max(a, b);
        return new CrewRange(min - 4 * Math.ulp(min), max + 4 * Math.ulp(max));
    }

    private static boolean has(String id, String code) {
        return id != null && java.util.Arrays.asList(id.split("~")).contains(code);
    }

    /** Missing buildings are counted directly. A dependent process can have fractional overlap with its prerequisite. */
    private record Absences(long quantity, Map<String, ? extends Number> counts) {
        double count(String code) {
            Number missing = counts.get(code);
            return missing == null ? 0 : missing.doubleValue();
        }

        double share(RecipeChange change) {
            double share = count(change.code()) / quantity;
            return change.after() == null ? share : share * (1 - count(change.after()) / quantity);
        }

        double affected(RecipeChange change, double share) {
            return change.after() == null ? count(change.code()) : share * quantity;
        }

        Absences with(String code, long count) {
            Map<String, Number> copy = new TreeMap<>(counts);
            copy.put(code, count);
            return new Absences(quantity, copy);
        }
    }

    private static Recipe base(BuildingsTemplate t, String id) {
        Recipe r = id == null ? null : t.getRecipe(id.split("~")[0]);
        return r == null ? t.defaultRecipe() : r;
    }

    /** Applies the complete unrounded mix; false leaves an unchanged legacy template to its driver. */
    static boolean apply(Game game, BuildingsTemplate t, BuildingsStacks stack, String[] picked) {
        if (t.getRecipeChanges().isEmpty()) return false;
        long quantity = stack == null ? 0 : stack.getQuantity();
        String[] ids = picked == null ? new String[] {t.defaultRecipe().getId(), t.defaultRecipe().getId()} : picked;
        Map<String, Long> counts = stack == null ? Map.of() : stack.getUnfittedView();
        Absences absent = absencesAt(game, t, counts, quantity, ids, false);
        double production = t.recipeProduction(), land = t.recipeLand(), steamRail = 0, petrol = 0.55;
        double dig = t.recipeSite() == null ? 0 : t.recipeSite().dig();
        for (RecipeChange c : t.getRecipeChanges()) {
            double share = absent.share(c);
            production += share * c.production();
            land += share * c.land();
            steamRail += share * c.steamRail();
            petrol += share * c.crackerPetrol();
            dig += share * c.dig();
        }
        Recipe composed = recipeAt(t, counts, quantity, ids, absent);
        t.runRecipes(composed, 1, composed, 0);
        t.setRunningRecipeIds(ids);
        t.runRecipeExtras(production, land, steamRail, petrol, dig);
        return true;
    }

    /** Gross monthly contribution of one independent piece, before R2c's rent. */
    public static double gainOf(Game game, BuildingsTemplate t, Equipment piece) {
        return t.getRecipeChanges().stream().filter(c -> piece.getId().equals(c.piece()))
                .mapToDouble(c -> gainOf(game, t, c)).sum();
    }

    /** The actual process with this entry present minus the process without it. */
    static double gainOf(Game game, BuildingsTemplate t, RecipeChange entry) {
        Recipes.Prices prices = Recipes.pricesOf(game, t);
        BuildingsStacks stack = game.getBuildingManager().getStack(t);
        long quantity = stack == null ? 0 : stack.getQuantity();
        Map<String, Long> counts = stack == null ? Map.of() : stack.getUnfittedView();
        String[] ids = t.runningRecipeIds();
        Absences absent = absencesAt(game, t, counts, quantity, ids);
        return gain(t, entry, absent, missing -> recipeAt(t, counts, quantity, ids, missing),
                recipe -> Recipes.value(recipe, prices), c -> extraValue(t, c, prices, t.feedPerMonth()));
    }

    /** The next actual one-building refit, over the fleet's same rounded figures as payroll. */
    static double netGainForRefit(Game game, BuildingsTemplate t, Equipment piece) {
        return gainForRefit(game, t, piece, true);
    }

    /** The same actual one-building counterfactual before patent rent (R1d). */
    static double grossGainForRefit(Game game, BuildingsTemplate t, Equipment piece) {
        return gainForRefit(game, t, piece, false);
    }

    private static double gainForRefit(Game game, BuildingsTemplate t, Equipment piece, boolean net) {
        BuildingsStacks stack = game.getBuildingManager().getStack(t);
        if (stack == null || stack.getQuantity() <= 0 || stack.getUnfitted(piece.getId()) <= 0) return 0;
        Map<String, Long> before = new TreeMap<>(stack.getUnfittedView()), after = new TreeMap<>(before);
        after.put(piece.getId(), stack.getUnfitted(piece.getId()) - 1);
        Recipes.Prices prices = Recipes.pricesOf(game, t);
        String[] ids = t.hasRunningRecipes() ? t.runningRecipeIds() : newChoices(game, t, prices);
        return net ? netDifferenceAt(game, t, after, before, stack.getQuantity(), ids, prices)
                : differenceAt(game, t, after, before, stack.getQuantity(), ids, prices);
    }

    /** The whole actual production fleet's benefit from the pieces it really has. */
    static double gainForStanding(Game game, BuildingsTemplate t, Equipment piece) {
        BuildingsStacks stack = game.getBuildingManager().getStack(t);
        if (stack == null || stack.getQuantity() <= 0) return 0;
        Map<String, Long> with = new TreeMap<>(stack.getUnfittedView()), without = new TreeMap<>(with);
        without.put(piece.getId(), stack.getQuantity());
        return differenceAt(game, t, with, without, stack.getQuantity(), t.runningRecipeIds(), Recipes.pricesOf(game, t));
    }

    /** One proposed building, with exactly the chosen pieces, compared with the same set lacking this piece. */
    static double gainForSet(Game game, BuildingsTemplate t, Equipment piece, java.util.Set<String> fitted) {
        Recipes.Prices prices = Recipes.pricesOf(game, t);
        return gainForOpening(game, t, piece, fitted, 1, newChoices(game, t, prices), prices);
    }

    static double netGainForSet(Game game, BuildingsTemplate t, Equipment piece, java.util.Set<String> fitted,
                                java.util.Set<String> looseFitted, long completing) {
        Recipes.Prices prices = Recipes.pricesOf(game, t);
        return gainForOpening(game, t, piece, fitted, Math.max(1, completing), newChoices(game, t, prices), prices,
                looseFitted, completing, true);
    }

    /** Gross gain across a fresh order, or the established per-building appraisal of a lot on site (count zero). */
    static double gainForOpening(Game game, BuildingsTemplate t, Equipment piece, java.util.Set<String> fitted,
                                 long count, String[] ids, Recipes.Prices prices) {
        return Math.max(1, count) * gainForOpening(game, t, piece, fitted, count, ids, prices, fitted, 0, false);
    }

    private static double gainForOpening(Game game, BuildingsTemplate t, Equipment piece, java.util.Set<String> fitted,
                                         long count, String[] ids, Recipes.Prices prices, java.util.Set<String> looseFitted,
                                         long completing, boolean net) {
        java.util.Set<String> with = new java.util.HashSet<>(fitted), without = new java.util.HashSet<>(fitted);
        with.add(piece.getId());
        without.remove(piece.getId());
        Map<String, Long> fittedCounts = counts(t, with), unfittedCounts = counts(t, without);
        OpeningPayroll payroll = null;
        if (count > 0 && t.isOwnedBySector()) {
            StackCrew.Committed existing = StackCrew.committed(game, t, looseFitted, completing);
            String[] fleetIds = t.hasRunningRecipes() ? t.runningRecipeIds() : ids;
            if (existing.quantity() > 0 || count > 1 || !java.util.Arrays.equals(ids, fleetIds))
                payroll = new OpeningPayroll(existing, count, fleetIds);
        }
        double gain = openingDifference(game, t, fittedCounts, unfittedCounts, ids, prices, payroll);
        if (net)
            gain += feesAt(game, t, unfittedCounts, 1, ids, true, payroll)
                    - feesAt(game, t, fittedCounts, 1, ids, true, payroll);
        return gain;
    }

    private record OpeningPayroll(StackCrew.Committed committed, long count, String[] recipeIds) {}

    /** A new machine uses the other pieces on its own building. Its wages change the fleet's rounded payroll. */
    private static double openingDifference(Game game, BuildingsTemplate t, Map<String, Long> with, Map<String, Long> without,
                                            String[] ids, Recipes.Prices prices, OpeningPayroll payroll) {
        double gain = differenceAt(game, t, with, without, 1, ids, prices, true);
        if (payroll == null) return gain;
        long count = payroll.count(), total = payroll.committed().quantity() + count;
        return gain - staffingSavings(game, t, with, without, 1, ids, prices, true)
                + staffingSavings(game, t, payroll.committed().afterOpening(with, count),
                payroll.committed().afterOpening(without, count), total, payroll.recipeIds(), prices, false) / count;
    }

    private static double staffingSavings(Game game, BuildingsTemplate t, Map<String, Long> with, Map<String, Long> without,
                                          long quantity, String[] ids, Recipes.Prices prices, boolean proposed) {
        long[] fitted = crewAt(game, t, with, quantity, ids), unfitted = crewAt(game, t, without, quantity, ids);
        double savings = 0;
        for (int i = 0; i < Math.min(fitted.length, prices.wages().length); i++)
            savings += (unfitted[i] - fitted[i]) * prices.wages()[i];
        if (t.getSector().equals(game.getSectors().agriculture().key())) {
            Recipe oldRecipe = recipeAt(t, without, quantity, ids, absencesAt(game, t, without, quantity, ids));
            Recipe fittedRecipe = recipeAt(t, with, quantity, ids, absencesAt(game, t, with, quantity, ids));
            savings += horseCostAt(game, t, without, quantity, oldRecipe, prices, proposed)
                    - horseCostAt(game, t, with, quantity, fittedRecipe, prices, proposed);
        }
        return savings;
    }

    private static double netDifferenceAt(Game game, BuildingsTemplate t, Map<String, Long> with, Map<String, Long> without,
                                          long quantity, String[] ids, Recipes.Prices prices) {
        return differenceAt(game, t, with, without, quantity, ids, prices)
                - feesAt(game, t, with, quantity, ids) + feesAt(game, t, without, quantity, ids);
    }

    private static double differenceAt(Game game, BuildingsTemplate t, Map<String, Long> with, Map<String, Long> without,
                                       long quantity, String[] ids, Recipes.Prices prices) {
        return differenceAt(game, t, with, without, quantity, ids, prices, false);
    }

    private static double differenceAt(Game game, BuildingsTemplate t, Map<String, Long> with, Map<String, Long> without,
                                       long quantity, String[] ids, Recipes.Prices prices, boolean proposed) {
        return valueAt(game, t, with, quantity, ids, prices, proposed) - valueAt(game, t, without, quantity, ids, prices, proposed);
    }

    static Recipe recipeForNew(Game game, BuildingsTemplate t, java.util.Set<String> fitted) {
        Recipes.Prices prices = Recipes.pricesOf(game, t);
        return recipeForNew(t, fitted, newChoices(game, t, prices));
    }

    static Recipe recipeForNew(BuildingsTemplate t, java.util.Set<String> fitted, String[] ids) {
        String selected = t.recipePieceId() == null || fitted.contains(t.recipePieceId()) ? ids[0] : ids[1];
        return decode(t, selected);
    }

    /** The recipes a new building of this template would run, the fitted part's and the unfitted part's (R2c-P, REV-R2c-P-1: the planners' licence prices the state they run in). */
    static String[] newChoices(Game game, BuildingsTemplate t, Recipes.Prices prices) {
        if (t.hasRunningRecipes()) {
            String[] saved = game.getRecipes().chosen(t.getId());
            return saved == null ? new String[] {t.defaultRecipe().getId(), t.defaultRecipe().getId()} : saved;
        }
        String first = Recipes.best(t, true, game.getMonth(), prices, game.getResearch()).getId();
        String second = Recipes.best(t, false, game.getMonth(), prices, game.getResearch()).getId();
        return new String[] {choose(t, first, game.getMonth(), game.getResearch(), prices),
                choose(t, second, game.getMonth(), game.getResearch(), prices)};
    }

    /**
     * One new building's figures (QN1, NewUnit.of()): apply()'s own sum for a stack of one with exactly the pieces
     * `fitted`, on the process newChoices() gives, the template untouched. A recipe list with no changes of its own is
     * Recipes.apply()'s runRecipes() for that one building: the fitted part's recipe, or the unfitted part's when the list's
     * piece is not among `fitted` (recipeForNew()'s choice).
     */
    static NewUnit newUnit(Game game, BuildingsTemplate t, java.util.Set<String> fitted) {
        Recipes.Prices prices = Recipes.pricesOf(game, t);
        return unitWithEquipment(game, t, fitted, newChoices(game, t, prices), true);
    }

    /** One queued building with its saved equipment, on the processes of the projected operating stack. */
    static NewUnit siteUnit(Game game, BuildingsTemplate t, java.util.Set<String> without, String[] ids) {
        java.util.Set<String> fitted = new java.util.HashSet<>();
        for (Equipment piece : t.getEquipment()) if (!without.contains(piece.getId())) fitted.add(piece.getId());
        return unitWithEquipment(game, t, fitted, ids, false);
    }

    private static NewUnit unitWithEquipment(Game game, BuildingsTemplate t, java.util.Set<String> fitted,
                                           String[] ids, boolean proposed) {
        if (t.getRecipeChanges().isEmpty()) {
            String selected = t.recipePieceId() == null || fitted.contains(t.recipePieceId()) ? ids[0] : ids[1];
            Recipe chosen = selected == null ? null : t.getRecipe(selected);
            return NewUnit.proposed(t, chosen != null ? chosen : t.defaultRecipe(), fitted, ids);
        }
        Map<String, Long> counts = counts(t, fitted);
        Absences absent = absencesAt(game, t, counts, 1, ids, proposed);
        Recipe composed = recipeAt(t, counts, 1, ids, absent);
        double production = t.recipeProduction(), steamRail = 0, petrol = 0.55;
        double dig = t.recipeSite() == null ? 0 : t.recipeSite().dig();
        for (RecipeChange c : t.getRecipeChanges()) {
            double share = absent.share(c);
            production += share * c.production();
            steamRail += share * c.steamRail();
            petrol += share * c.crackerPetrol();
            dig += share * c.dig();
        }
        return NewUnit.proposed(t, composed, fitted, ids, production, steamRail, petrol, dig);
    }

    static Map<String, Long> counts(BuildingsTemplate t, java.util.Set<String> fitted) {
        Map<String, Long> counts = new TreeMap<>();
        for (Equipment piece : t.getEquipment()) if (!fitted.contains(piece.getId())) counts.put(piece.getId(), 1L);
        return counts;
    }

    /**
     * The nameplate production of a building with these unfitted counts and these running recipes, by apply()'s own sum (R2c-P; package-private for
     * LicenceFees.billOf(), REV-R2c-P-1).
     * A template with no process improvements keeps its one figure.
     */
    static double productionAt(Game game, BuildingsTemplate t, Map<String, Long> counts, long quantity, String[] ids) {
        if (t.getRecipeChanges().isEmpty()) return t.getProduction1();
        String[] chosen = ids == null ? new String[] {t.defaultRecipe().getId(), t.defaultRecipe().getId()} : ids;
        Absences absent = absencesAt(game, t, counts, quantity, chosen);
        double production = t.recipeProduction();
        for (RecipeChange c : t.getRecipeChanges()) production += absent.share(c) * c.production();
        return production;
    }

    /**
     * The draw of a building with these unfitted counts and these running recipes, in kW, by compose()'s own sum (R6e-rest; package-private for
     * LicenceFees.entryGain(), whose public gain of a piece that saves power, E22's pressure exchanger, is the power it saves).
     * A template with no process improvements keeps its one figure.
     */
    static double electricityAt(Game game, BuildingsTemplate t, Map<String, Long> counts, long quantity, String[] ids) {
        if (t.getRecipeChanges().isEmpty()) return t.getElectricityConsumption();
        String[] chosen = ids == null ? new String[] {t.defaultRecipe().getId(), t.defaultRecipe().getId()} : ids;
        return recipeAt(t, counts, quantity, chosen, absencesAt(game, t, counts, quantity, chosen)).getElectricity();
    }

    private static double valueAt(Game game, BuildingsTemplate t, Map<String, Long> counts, long quantity,
                                  String[] ids, Recipes.Prices prices, boolean proposed) {
        Absences absent = absencesAt(game, t, counts, quantity, ids);
        Recipe recipe = recipeAt(t, counts, quantity, ids, absent);
        double value = Recipes.value(recipe, prices);
        for (RecipeChange change : t.getRecipeChanges())
            value += absent.share(change) * extraValue(t, change, prices, t.feedPerMonth());
        double total = value * quantity - horseCostAt(game, t, counts, quantity, recipe, prices, proposed);
        for (Equipment piece : t.getEquipment()) {
            if (piece.getEnds() != Equipment.Form.STEAM || !piece.knownAt(game.getMonth(), game.getResearch())) continue;
            long fitted = quantity - Math.min(quantity, counts.getOrDefault(piece.getId(), 0L));
            total += fitted * EquipmentFit.steamGainOf(game, t);
        }
        return total;
    }

    /** Agriculture's actual form uses one land-weighted share on the whole sector's crops and rounded posts (R1d review). */
    private static double horseCostAt(Game game, BuildingsTemplate target, Map<String, Long> counts, long quantity,
                                      Recipe recipe, Recipes.Prices prices, boolean proposed) {
        if (!target.getSector().equals(game.getSectors().agriculture().key())) return 0;
        double land = quantity * (double) target.getLandSqFt();
        double offLand = missingHorses(target, counts, quantity) * (double) target.getLandSqFt();
        double crops = quantity * recipe.makes().getOrDefault(Good.CROPS, 0.0);
        long[] posts = new long[JobType.values().length];
        int transfer = JobQualifications.transferred(recipe.getJobs(JobType.DIPLOMA), prices.diplomaShare());
        for (JobType job : JobType.values())
            posts[job.ordinal()] = recipe.fleetJobs(job, quantity) + quantity * JobQualifications.posts(job, 0, transfer);
        for (BuildingsStacks stack : game.getBuildingManager().getStacksView()) {
            BuildingsTemplate other = stack.getBuilding();
            if (!other.getSector().equals(target.getSector()) || !proposed && other.getId() == target.getId()) continue;
            long n = stack.getQuantity();
            land += n * (double) other.getLandSqFt();
            offLand += missingHorses(other, stack.getUnfittedView(), n) * (double) other.getLandSqFt();
            crops += n * other.makes(Good.CROPS);
            for (JobType job : JobType.values()) posts[job.ordinal()] += stack.getTotalJobs(job);
        }
        double horses = land > 0 ? offLand / land : 0;
        double cost = horses * ham.citybuildersim.sectors.Agriculture.HORSE_FEED_SHARE * crops * prices.good().applyAsDouble(Good.CROPS);
        for (JobType job : JobType.values()) {
            long base = posts[job.ordinal()];
            long extra = Math.round(base * (1 + horses * (ham.citybuildersim.sectors.Agriculture.HORSE_POSTS_FACTOR - 1))) - base;
            cost += extra * prices.wages()[job.ordinal()];
        }
        return cost;
    }

    private static long missingHorses(BuildingsTemplate t, Map<String, Long> counts, long quantity) {
        long missing = 0;
        for (Equipment piece : t.getEquipment())
            if (piece.getEnds() == Equipment.Form.FARM_HORSES) missing += counts.getOrDefault(piece.getId(), 0L);
        return Math.min(quantity, missing);
    }

    private static Recipe recipeAt(BuildingsTemplate t, Map<String, Long> counts, long quantity, String[] ids, Absences absent) {
        long unfitted = t.recipePieceId() == null ? 0 : Math.min(quantity, counts.getOrDefault(t.recipePieceId(), 0L));
        Recipe a = base(t, ids[0]), b = base(t, ids[1]);
        if (t.getRecipeChanges().isEmpty()) {
            if (quantity > 0 && unfitted == quantity) return b;
            if (unfitted == 0 || a.getId().equals(b.getId())) return a;
        }
        return compose(t, a, quantity - unfitted, b, unfitted, absent, ids[0]);
    }

    /** The same crew as a running recipe, without composing its goods, draw or other figures. */
    static long[] crewAt(Game game, BuildingsTemplate t, Map<String, Long> counts, long quantity, String[] ids) {
        if (quantity == 0) return new long[JobType.values().length];
        String piece = t.recipePieceId();
        long unfitted = piece == null ? 0 : Math.min(quantity, counts.getOrDefault(piece, 0L));
        Recipe a = base(t, ids[0]), b = base(t, ids[1]);
        long fitted = quantity - unfitted;
        double share = t.qualificationsByYear() ? JobQualifications.share(game.getMonth()) : 1;
        if (fitted == 0 || unfitted == 0 || a.getId().equals(b.getId())) {
            a = fitted == 0 ? b : a;
            fitted = quantity;
            unfitted = 0;
            if (t.getRecipeChanges().isEmpty()) {
                long[] posts = new long[JobType.values().length];
                int transfer = JobQualifications.transferred(a.getJobs(JobType.DIPLOMA), share);
                for (JobType job : JobType.values())
                    posts[job.ordinal()] = Math.multiplyExact(quantity, JobQualifications.posts(job, a.getJobs(job), transfer));
                return posts;
            }
        }
        return crew(t, a, fitted, b, unfitted, absencesAt(game, t, counts, quantity, ids, false)).posts(quantity, share);
    }

    private static Absences absencesAt(Game game, BuildingsTemplate t, Map<String, Long> counts, long quantity, String[] ids) {
        return absencesAt(game, t, counts, quantity, ids, true);
    }

    private static Absences absencesAt(Game game, BuildingsTemplate t, Map<String, Long> counts,
                                      long quantity, String[] ids, boolean assumeUnknownProcessesMissing) {
        long unfitted = t.recipePieceId() == null ? 0 : Math.min(quantity, counts.getOrDefault(t.recipePieceId(), 0L));
        long all = Math.max(1, quantity);
        Map<String, Long> absent = new TreeMap<>();
        for (RecipeChange change : t.getRecipeChanges()) {
            long missing;
            if ((change.piece() != null || assumeUnknownProcessesMissing) && !change.knownAt(game.getMonth(), game.getResearch())) missing = all;
            else if (change.piece() != null) missing = Math.min(quantity, counts.getOrDefault(change.piece(), 0L));
            else missing = (has(ids[0], change.code()) ? all - unfitted : 0) + (has(ids[1], change.code()) ? unfitted : 0);
            if (missing > 0) absent.put(change.code(), missing);
        }
        return new Absences(all, absent);
    }

    /** Every royalty on the same rounded physical state used to judge a fitting. */
    static double feesAt(Game game, BuildingsTemplate t, Map<String, Long> counts, long quantity, String[] ids) {
        return feesAt(game, t, counts, quantity, ids, false, null);
    }

    private static double feesAt(Game game, BuildingsTemplate t, Map<String, Long> counts, long quantity, String[] ids,
                                 boolean proposed, OpeningPayroll payroll) {
        // R2c-P: the city's own works pay their licences too, so the public fitting verdict nets exactly the bill the capture would strike in the
        // same state (REV-R2c-P-1: LicenceFees.billOf(), not the nameplate gain the verdict's own difference counts); the bank's branch pays none.
        if (!t.isOwnedBySector()) {
            if (!game.isCitysToDemolish(t)) return 0;
            LicenceFees.Fitting state = proposed ? LicenceFees.Fitting.added(counts, 1, ids) : LicenceFees.Fitting.standing(counts, quantity, ids);
            return LicenceFees.billOf(game, t, state, BuildAdvice.rawRunningCostAt(game, t, 0), game.getMonth(), false);
        }
        java.util.Set<String> charged = new java.util.HashSet<>();
        double bill = 0;
        Recipes.Prices prices = Recipes.pricesOf(game, t);
        long unfitted = t.recipePieceId() == null ? 0 : Math.min(quantity, counts.getOrDefault(t.recipePieceId(), 0L));
        for (int part = 0; part < 2; part++) {
            Recipe recipe = base(t, ids[part]);
            long n = part == 0 ? quantity - unfitted : unfitted;
            // Both parts can bear the same process patent, each on its own count.
            if (n > 0)
                bill += LicenceFees.recipeFee(t, recipe, game.getMonth(), prices, game.getResearch()) * n;
            if (n > 0) charged.add(recipe.getSince());
        }
        Absences absent = absencesAt(game, t, counts, quantity, ids);
        for (RecipeChange change : t.getRecipeChanges()) {
            if (change.piece() != null || absent.count(change.code()) >= quantity
                    || !change.knownAt(game.getMonth(), game.getResearch()) || !charged.add(change.since())
                    || !LicenceFees.payable(change.since(), game.getMonth(), game.getResearch())) continue;
            double benefit = gain(t, change, absent,
                    missing -> compose(t, base(t, ids[0]), quantity - unfitted, base(t, ids[1]), unfitted, missing, ids[0]),
                    recipe -> Recipes.value(recipe, prices), c -> extraValue(t, c, prices, t.feedPerMonth())) * quantity;
            bill += LicenceFees.onGain(change.since(), game.getMonth(), game.getResearch(), benefit);
        }
        for (Equipment piece : t.getEquipment()) {
            if (counts.getOrDefault(piece.getId(), 0L) >= quantity || !piece.knownAt(game.getMonth(), game.getResearch())
                    || !charged.add(piece.getSince())
                    || !LicenceFees.payable(piece.getSince(), game.getMonth(), game.getResearch())) continue;
            Map<String, Long> without = new TreeMap<>(counts);
            without.put(piece.getId(), quantity);
            double benefit;
            if (t.changeNeeds(piece.getId()) || piece.getId().equals(t.recipePieceId())) {
                benefit = proposed ? openingDifference(game, t, counts, without, ids, prices, payroll)
                        : differenceAt(game, t, counts, without, quantity, ids, prices);
            } else {
                benefit = EquipmentFit.grossGainOf(game, t, piece) * (quantity - counts.getOrDefault(piece.getId(), 0L));
            }
            bill += LicenceFees.onGain(piece.getSince(), game.getMonth(), game.getResearch(), benefit);
        }
        return bill;
    }

    /** The benefit of removing this undo at the stated prices, without mutating a template. */
    public static double gain(BuildingsTemplate t, RecipeChange c, Recipes.Prices p) {
        return gain(t, c, p, new Absences(1, Map.of()), t.defaultRecipe());
    }

    private static double gain(BuildingsTemplate t, RecipeChange c, Recipes.Prices p, Absences absent, Recipe base) {
        return gain(t, c, absent, missing -> compose(t, base, 1, base, 0, missing, base.getId()),
                recipe -> Recipes.value(recipe, p), change -> extraValue(t, change, p, t.feedPerMonth()));
    }

    /** One counterfactual for choices, fitting, appraisal and captured rent, including every scoped dependent. */
    private static double gain(BuildingsTemplate t, RecipeChange entry, Absences absent,
                               java.util.function.Function<Absences, Recipe> recipes,
                               java.util.function.ToDoubleFunction<Recipe> value,
                               java.util.function.ToDoubleFunction<RecipeChange> extras) {
        Absences without = absent.with(entry.code(), absent.quantity()), with = absent.with(entry.code(), 0);
        double result = value.applyAsDouble(recipes.apply(with)) - value.applyAsDouble(recipes.apply(without));
        for (RecipeChange change : t.getRecipeChanges())
            result += (with.share(change) - without.share(change)) * extras.applyAsDouble(change);
        return result;
    }

    private static double extraValue(BuildingsTemplate t, RecipeChange c, Recipes.Prices p, double crackerFeed) {
        double litres = t.getRailCapacity() * ham.citybuildersim.sectors.Freight.FUEL_LITRES_PER_TONNE;
        return c.production() * (t.getCategory() == BuildingType.WATER ? p.pricePerWaterUnit() : p.pricePerWatt())
                - c.steamRail() * litres * (RAIL_COAL_TONNES_PER_DIESEL_LITRE * p.good().applyAsDouble(Good.THERMAL_COAL)
                        - p.good().applyAsDouble(Good.DIESEL))
                + c.crackerPetrol() * crackerFeed * (p.good().applyAsDouble(Good.PETROL) - p.good().applyAsDouble(Good.FUEL_OIL));
    }

    /** Imported rent on independent recipe changes actually used by this part of a stack. */
    static double recipeFee(Game game, BuildingsTemplate t, Sector owner, Recipe recipe,
                            boolean standing, double rate, java.util.Set<String> charged) {
        return recipeFee(game, t, owner, recipe, standing, rate, charged, null);
    }

    static double recipeFee(Game game, BuildingsTemplate t, Sector owner, Recipe recipe,
                            boolean standing, double rate, java.util.Set<String> charged, java.util.Set<String> proposed) {
        if (recipe == null || !(rate > 0) || t.getRecipeChanges().isEmpty()) return 0;
        Recipes.Prices prices = Recipes.pricesOf(game, t);
        BuildingsStacks stack = standing ? game.getBuildingManager().getStack(t) : null;
        long quantity = stack == null ? 1 : Math.max(1, stack.getQuantity());
        Map<String, Long> counts = stack != null ? stack.getUnfittedView() : proposed == null ? Map.of() : counts(t, proposed);
        Map<String, Long> absentCounts = new TreeMap<>();
        for (RecipeChange c : t.getRecipeChanges()) {
            long missing = c.piece() == null ? (has(recipe.getId(), c.code()) ? quantity : 0)
                    : !c.knownAt(game.getMonth(), game.getResearch()) ? quantity : counts.getOrDefault(c.piece(), 0L);
            if (missing > 0) absentCounts.put(c.code(), missing);
        }
        Absences absent = new Absences(quantity, absentCounts);
        Recipe process = base(t, recipe.getId());
        var values = ham.citybuildersim.sectors.SpreadPlanner.values(game.getMarkets());
        double feed = t.feedPerMonth();
        Recipes.Prices extraPrices = prices;
        if (standing && owner instanceof ham.citybuildersim.sectors.Refining ref) {
            var kind = ham.citybuildersim.sectors.RefineryFlow.Kind.CRACKER;
            double capacity = ref.unitFeed(false)[kind.ordinal()];
            feed = capacity > 0 ? ref.flow().run(kind) * t.feedPerMonth() / capacity : 0;
            double[] city = ref.cityValues();
            extraPrices = prices.withGoods(good -> city[good.ordinal()]);
        }
        final double actualFeed = feed;
        final Recipes.Prices extra = extraPrices;
        double bill = 0;
        for (RecipeChange c : t.getRecipeChanges()) {
            if (c.piece() != null || has(recipe.getId(), c.code())
                    || c.after() != null && has(recipe.getId(), c.after())
                    || !c.knownAt(game.getMonth(), game.getResearch())
                    || !LicenceFees.payable(c.since(), game.getMonth(), game.getResearch()) || !charged.add(c.since())) continue;
            double benefit = gain(t, c, absent, missing -> compose(t, process, quantity, process, 0, missing, process.getId()),
                    r -> standing ? standingValue(t, owner, r, prices, values, rate) : Recipes.value(r, prices) * rate,
                    change -> extraValue(t, change, extra, actualFeed) * rate);
            bill += LicenceFees.onGain(c.since(), game.getMonth(), game.getResearch(), benefit);
        }
        return bill;
    }

    /** R2c's standing price roles: dispatched goods and consumables, fixed posts and utilities. */
    private static double standingValue(BuildingsTemplate t, Sector owner, Recipe r, Recipes.Prices p,
                                       ham.citybuildersim.sectors.SpreadPlanner.Values values, double rate) {
        double value = 0;
        for (var e : r.makes().entrySet()) value += values.in(e.getKey(), e.getValue() * LicenceFees.creditedOutputRate(t, owner, e.getKey(), rate));
        for (var e : r.uses().entrySet()) value -= values.out(e.getKey(), e.getValue() * rate);
        value = Recipes.lessPayroll(value, r, p);
        return value - Recipes.powerCost(r, p)
                - r.getWater() * p.pricePerWaterUnit() - r.getConsumables() * p.exchange() * rate;
    }

    /**
     * Capture PE21 where the private railway invoices its real service, before
     * the common monthly strike. Capacity shares match railSteamShare(): the
     * actual boundary and city-leg fuel replaces the nameplate appraisal.
     */
    public static void railService(Game game, ham.citybuildersim.sectors.Freight rail, double fuelEquivalent, double steamShare, boolean patentPayable) {
        if (game == null || !game.foundedUnfitted()) return;
        Map<Integer, Double> memo = game.licenceFeesForSave();
        for (BuildingsTemplate t : game.getBuildingManager().getTemplates())
            if (t.getRailCapacity() > 0) memo.remove(t.getId());
        // Use the invoice's exact fuel snapshot, even when the last depot
        // closed before its final service was invoiced. Allocation is only
        // a standing-cost memo, never the condition for owing the service.
        double dieselEquivalent = fuelEquivalent * (1 - steamShare);
        Recipes.Prices prices = Recipes.pricesOf(game);
        double saving = RAIL_COAL_TONNES_PER_DIESEL_LITRE * prices.good().applyAsDouble(Good.THERMAL_COAL)
                - prices.good().applyAsDouble(Good.DIESEL);
        double gain = dieselEquivalent * saving;
        double bill = patentPayable && Double.isFinite(gain) && gain > 0 ? LicenceFees.SHARE * gain : 0;
        if (bill > 0) {
            rail.bookLicenceFee(bill);
            double dieselCapacity = 0;
            for (BuildingsStacks stack : game.getBuildingManager().getStacksView())
                dieselCapacity += stack.getQuantity() * stack.getBuilding().getRailCapacity()
                        * (1 - stack.getBuilding().steamRailShare());
            if (dieselCapacity > 0) for (BuildingsStacks stack : game.getBuildingManager().getStacksView()) {
                BuildingsTemplate t = stack.getBuilding();
                double modern = stack.getQuantity() * t.getRailCapacity() * (1 - t.steamRailShare());
                if (modern > 0 && stack.getQuantity() > 0)
                    memo.put(t.getId(), bill * modern / dieselCapacity / stack.getQuantity());
            }
        }
        game.restoreLicenceFees(memo);
    }

    /** The earlier rail invoice's saved cost survives the later goods-production capture. */
    static Map<Integer, Double> serviceFeeMemo(Game game) {
        Map<Integer, Double> memo = new TreeMap<>();
        for (BuildingsTemplate t : game.getBuildingManager().getTemplates()) {
            double fee = t.getRailCapacity() > 0 ? game.getLicenceFee(t.getId()) : 0;
            if (fee > 0) memo.put(t.getId(), fee);
        }
        return memo;
    }

    /** Capacity-weighted steam engines on the railway; default cities read no stacks. */
    public static double railSteamShare(Game game) {
        if (game == null || !game.foundedUnfitted()) return 0;
        double steam = 0, all = 0;
        for (BuildingsStacks stack : game.getBuildingManager().getStacksView()) {
            BuildingsTemplate t = stack.getBuilding();
            double capacity = t.getRailCapacity() * stack.getQuantity();
            steam += capacity * t.steamRailShare();
            all += capacity;
        }
        return all > 0 ? steam / all : 0;
    }

    /** Each possible old recipe's goods, for the owner's declaration and reload parity. */
    static void declareGoods(Game game, BuildingsTemplate t) {
        if (!t.isOwnedBySector()) return;
        Sector owner = game.getSectors().byKey(t.getSector());
        if (owner == null) return;
        for (RecipeChange c : t.getRecipeChanges()) {
            owner.declareRecipeGoods(compose(t, t.defaultRecipe(), Map.of(c.code(), 1.0), c.code()));
            if (c.steamRail() > 0) {
                Recipe r = t.defaultRecipe();
                owner.declareRecipeGoods(new Recipe(c.code(), c.code(), "1900", null, false, r.makes(),
                        Map.of(Good.THERMAL_COAL, t.getRailCapacity() * ham.citybuildersim.sectors.Freight.FUEL_LITRES_PER_TONNE
                                * RAIL_COAL_TONNES_PER_DIESEL_LITRE),
                        new int[JobType.values().length], 0, 0, 0, 0));
            }
        }
    }
}
