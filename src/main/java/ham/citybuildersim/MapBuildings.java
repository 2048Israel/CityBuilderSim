package ham.citybuildersim;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.function.Predicate;

/**
 * What the map says of a building and which buildings a page lights on it (UX5): the card's figures and the lit sets, read
 * off the model's getters and holding nothing of their own.
 *
 * WHY. UX1's study (docs/queue/UX1-notes.md, mockups 2, 5 and 9) puts the city's map under every screen and asks it two
 * things: a click on a building opens a small card - its kind, whose it is, what it does, its staff and its cost - and a page
 * lights the buildings it is about. Until UX5 the map answered a pointer with a kind's name and a page knew nothing of it.
 *
 * A BUILDING'S OWNER IS ITS KIND'S. The model counts buildings by type and keeps none apart from its fellows, so it has no
 * owner, age or staff of one building: a kind is the city's (BuildCard.citys()), a sector's (Sectors.ownerOf()) or the bank's
 * branch, and the card's figures are one building of the kind's share of the kind's. What one was, "built 1906", has no model
 * behind it and is not said.
 *
 * WHAT IS ON SITE HAS NO PLACE. The map places a building the month it opens (CityMap.reconcile()), so a lit set outlines what
 * stands and says how many are on site.
 *
 * Reads the city; changes nothing. Nothing in the model reads it.
 */
public final class MapBuildings {

    private MapBuildings() { }

    /* =====================================================================
       WHOSE
       ===================================================================== */

    /** Who owns a kind: the city, a sector of the market, or the bank (its branches). */
    public enum Owner { CITY, SECTOR, BANK }

    /** Whose a kind is. */
    public static Owner ownerOf(Game game, BuildingsTemplate t) {
        if (BuildCard.citys(t)) return Owner.CITY;
        return game.getSectors().ownerOf(t) != null ? Owner.SECTOR : Owner.BANK;
    }

    /** Whether it is drawn on the map as a building of its own: not a street, a track or a pipe, which the map draws as lines. */
    public static boolean onMap(BuildingsTemplate t) {
        return BuildingVisual.of(t).drawn() || t.isPlatform() || t.isPlatformWell();
    }

    /* =====================================================================
       THE CARD
       ===================================================================== */

    /**
     * A building's card.
     *
     * @param template its kind
     * @param owner    whose it is, and `sector` the sector that owns it (null for the city's and the bank's)
     * @param does     what one that stands does (BuildCard.standing()): the verb, the figure and the words after it
     * @param posts    the posts one has
     * @param filled   ...and how many of them are filled this month, its share of its kind's
     * @param cost     what one costs to run this month: its upkeep and its filled posts at today's wages
     * @param standing how many of the kind stand
     * @param onSite   ...and how many are on site
     */
    public record Card(BuildingsTemplate template, Owner owner, Sector sector, BuildCard.Figures does,
                       int posts, double filled, double cost, long standing, long onSite) {

        /** The city's, and not the market's. */
        public boolean citys() { return owner == Owner.CITY; }

        /** The share of its posts that are filled; NaN with none. */
        public double staffed() { return posts > 0 ? filled / posts : Double.NaN; }
    }

    /** The card of a kind that stands. */
    public static Card card(Game game, BuildingsTemplate t) {
        BuildingManager bm = game.getBuildingManager();
        BuildingsStacks stack = bm.getStack(t);
        return new Card(t, ownerOf(game, t), game.getSectors().ownerOf(t), BuildCard.standing(game, t),
                t.getTotalJobs(), filled(game, t), cost(game, t), bm.getQuantity(t.getId()),
                stack == null ? 0 : stack.getUnderConstruction());
    }

    /**
     * The posts of one building of a kind that are filled this month: each type's posts, at the share its employer offers
     * (BuildingManager.offeredShareOf(): the builders' crews laid off, Freight's trucks; the grid units' by the wires' load) and
     * the city's fill rate for it - what Sector.getWorkers() sums over a sector's buildings.
     */
    public static double filled(Game game, BuildingsTemplate t) {
        double[] fill = game.getPopulationManager().getJobFillRate();
        double n = 0;
        for (JobType job : JobType.values()) n += offered(game, t, job) * fill[job.ordinal()];
        return n;
    }

    /** What one building of a kind costs to run this month: its upkeep, and its filled posts at today's wages (BuildCard.runningCost() for a kind whose employer offers every post). */
    public static double cost(Game game, BuildingsTemplate t) {
        double[] fill = game.getPopulationManager().getJobFillRate(), wages = game.getPopulationManager().getWagesPerType();
        double bill = 0;
        for (JobType job : JobType.values()) {
            int j = job.ordinal();
            if (wages != null && j < wages.length) bill += offered(game, t, job) * fill[j] * wages[j];
        }
        return t.getUpkeep() + bill;
    }

    /** The posts of a type one building of a kind offers this month. */
    private static double offered(Game game, BuildingsTemplate t, JobType job) {
        int posts = t.getJobs(job);
        if (posts == 0) return 0;
        BuildingManager bm = game.getBuildingManager();
        if (Substations.isSubstation(t)) {
            long all = 0;
            for (BuildingsTemplate s : bm.getTemplates()) if (Substations.isSubstation(s)) all += (long) s.getJobs(job) * bm.getQuantity(s.getId());
            return all == 0 ? posts : posts * ((double) bm.getGridPostsOffered(job) / all);
        }
        // A sea terminal's crew is the city's works' and is offered whole, whatever its operator's own are (BuildingManager.getPostsOfferedBySector()).
        return Ports.isPort(t) ? posts : posts * bm.offeredShareOf(t.getSector(), job);
    }

    /* =====================================================================
       THE LIT SETS
       ===================================================================== */

    /** One kind of a lit set: its template, whose it is, how many stand and how many are on site. */
    public record Kind(BuildingsTemplate template, Owner owner, long standing, long onSite) {
        /** The city's, and not the market's. */
        public boolean citys() { return owner == Owner.CITY; }
    }

    /**
     * A set of buildings a page asks the map to light: what it is of, and its kinds, the most standing first - every kind the
     * map draws, the ones with none standing too, so that a count that moves from nothing lights without the set asked again.
     */
    public record Lit(String key, String title, List<Kind> kinds) {

        /** The types lit, by id. */
        public boolean[] types() {
            int most = 0;
            for (Kind k : kinds) most = Math.max(most, k.template().getId());
            boolean[] out = new boolean[most + 1];
            for (Kind k : kinds) out[k.template().getId()] = true;
            return out;
        }

        /** How many buildings stand in it. */
        public long standing() { return kinds.stream().mapToLong(Kind::standing).sum(); }

        /** ...and how many are on site, which have no place on the map yet. */
        public long onSite() { return kinds.stream().mapToLong(Kind::onSite).sum(); }

        /** Whether a type is lit. */
        public boolean has(int type) {
            for (Kind k : kinds) if (k.template().getId() == type) return true;
            return false;
        }

        /** The kinds with any standing or on site: the legend's rows. */
        public List<Kind> present() { return kinds.stream().filter(k -> k.standing() > 0 || k.onSite() > 0).toList(); }
    }

    /** A set of the kinds a test takes, of those the map draws; null where it takes none. */
    public static Lit of(Game game, String key, String title, Predicate<BuildingsTemplate> takes) {
        BuildingManager bm = game.getBuildingManager();
        List<Kind> kinds = new ArrayList<>();
        for (BuildingsTemplate t : bm.getTemplates()) {
            if (!takes.test(t) || !onMap(t)) continue;
            BuildingsStacks stack = bm.getStack(t);
            kinds.add(new Kind(t, ownerOf(game, t), bm.getQuantity(t.getId()), stack == null ? 0 : stack.getUnderConstruction()));
        }
        if (kinds.isEmpty()) return null;
        kinds.sort(Comparator.comparingLong(Kind::standing).reversed().thenComparingInt(k -> k.template().getId()));
        return new Lit(key, title, List.copyOf(kinds));
    }

    /** A sector's works: the kinds it owns, and the city's it works (Freight's sea terminals). */
    public static Lit works(Game game, Sector sector) {
        return of(game, "sector|" + sector.key(), sector.label(),
                t -> t.isOwnedBySector() ? sector.key().equals(t.getSector()) : sector.key().equals(t.getOperator()));
    }

    /** One kind, the city's or the market's: what Build's selected kind lights (UX7's placing ghost stands beside it). */
    public static Lit kind(Game game, BuildingsTemplate t) {
        return of(game, "kind|" + t.getId(), t.getName(), other -> other.getId() == t.getId());
    }

    /** The kinds that serve any of some measures: a system's page, or a need's. */
    public static Lit serving(Game game, String key, String title, List<BuildAdvice.Measure> measures) {
        return of(game, key, title, t -> {
            for (BuildAdvice.Measure m : measures) if (m.serves(t)) return true;
            return false;
        });
    }

    /**
     * What a need lights: the kinds that would answer it - the city's own for a measure of the city's job, the builders', the
     * homes' and the grocers' works for theirs - or null for one no building answers (the treasury's, the ground's).
     *
     * NO DISTRICT IS TINTED. UX5's brief tints the districts where a need is short wherever the model has the figure by
     * district, and it has none: every need of CityNeeds.Kind is measured over the whole city (the road's load, a school's
     * seats, the homes), and what a district holds is the map's own counts of buildings, which nothing in the model reads.
     */
    public static Lit need(Game game, CityNeeds.Need need) {
        BuildAdvice.Measure m = BuildAdvice.measureOf(need);
        String key = "need|" + need.kind() + "|" + need.label();
        if (m != null) return serving(game, key, need.label(), List.of(m));
        Sector answers = switch (need.kind()) {
            case HOMES -> game.getSectors().byKey(Sectors.REAL_ESTATE);
            case BUILDERS -> game.getSectors().byKey(Sectors.CONSTRUCTION);
            case FOOD -> game.getSectors().retail();
            default -> null;
        };
        return answers == null ? null : of(game, key, need.label(), t -> t.isOwnedBySector() && answers.key().equals(t.getSector()));
    }
}
