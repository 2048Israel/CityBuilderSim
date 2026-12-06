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

        /** The posts of one that are empty this month: the card's "23 posts empty". */
        public double empty() { return Math.max(0, posts - filled); }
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
     * The posts of one building of a kind that are filled this month: those it offers (offered()) at the city's fill rate for each
     * job type - what Sector.getWorkers() sums over a sector's buildings.
     */
    public static double filled(Game game, BuildingsTemplate t) {
        double[] fill = game.getPopulationManager().getJobFillRate(), offered = offered(game, t);
        double n = 0;
        for (int j = 0; j < offered.length; j++) n += offered[j] * fill[j];
        return n;
    }

    /** What one building of a kind costs to run this month: its upkeep, and its filled posts at today's wages (BuildCard.runningCost() for a kind whose employer offers every post). */
    public static double cost(Game game, BuildingsTemplate t) {
        double[] fill = game.getPopulationManager().getJobFillRate(), wages = game.getPopulationManager().getWagesPerType(), offered = offered(game, t);
        double bill = 0;
        for (int j = 0; j < offered.length; j++) if (wages != null && j < wages.length) bill += offered[j] * fill[j] * wages[j];
        return t.getUpkeep() + bill;
    }

    /**
     * The posts one building of a kind offers this month, by job type: its own, at the share of them its employer offers (the builders'
     * crews laid off, Freight's trucks; the grid units' by the wires' load). An employer's posts of a type are rounded to whole ones once, over all
     * its buildings (BuildingManager.getPostsOfferedBySector(), getGridPostsOffered()), and each building has its part of those: the kinds' posts
     * add up to the posts the books pay (REV-UX5 3; at the share alone they came to parts of a post more or fewer).
     */
    static double[] offered(Game game, BuildingsTemplate t) {
        BuildingManager bm = game.getBuildingManager();
        JobType[] types = JobType.values();
        double[] out = new double[types.length];
        for (int j = 0; j < out.length; j++) out[j] = t.getJobs(types[j]);
        // The city's own offer every post but the grid units', and so does a sea terminal's crew, whatever its operator's own are (BuildingManager.getPostsOfferedBySector()).
        boolean grid = Substations.isSubstation(t);
        if (!grid && !t.isOwnedBySector()) return out;
        long[] all = new long[out.length], said = new long[out.length];
        if (grid) {
            for (BuildingsTemplate s : bm.getTemplates()) if (Substations.isSubstation(s)) for (int j = 0; j < out.length; j++) all[j] += (long) s.getJobs(types[j]) * bm.getQuantity(s.getId());
            for (int j = 0; j < out.length; j++) if (all[j] > 0) said[j] = bm.getGridPostsOffered(types[j]);
        } else {
            all = bm.getJobArrayBySector(t.getSector());
            said = bm.getPostsOfferedBySector(t.getSector());
            long[] crews = bm.getCrewArrayBySector(t.getSector());
            for (int j = 0; j < out.length; j++) {
                all[j] -= crews[j];
                said[j] -= crews[j];
            }
        }
        for (int j = 0; j < out.length; j++) {
            if (out[j] == 0) continue;
            // With none of its kind standing the employer's share says it: there is no whole post to have a part of.
            if (all[j] > 0) out[j] *= (double) said[j] / all[j];
            else if (!grid) out[j] *= bm.offeredShareOf(t.getSector(), types[j]);
        }
        return out;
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
     *
     * <p>`tone` (UX22) is the colour a page lights its set in, a Palette colour, or null for the colours of the kinds' owners, which is every set
     * but the map by credit stage (BankScreen's Lending).
     */
    public record Lit(String key, String title, List<Kind> kinds, String tone) {

        /** A set in its owners' colours, as every set was before UX22. */
        public Lit(String key, String title, List<Kind> kinds) { this(key, title, kinds, null); }

        /** The same kinds in a tone of the page's. */
        public Lit toned(String tone) { return new Lit(key, title, kinds, tone); }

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

        /** A kind's share of what stands in the set, 0 to 1 (0 where none stands): the lit card's bar, which add to 1 over the set's kinds. */
        public double share(Kind k) {
            long all = standing();
            return all > 0 ? (double) k.standing() / all : 0;
        }

        /** The set of one of its kinds alone (UX23: a kind's box on the lit card); this set where the type is not in it. */
        public Lit only(int type) {
            List<Kind> one = kinds.stream().filter(k -> k.template().getId() == type).toList();
            return one.isEmpty() ? this : new Lit(key + "|only|" + type, title, one, tone);
        }
    }

    /**
     * The sidebar's circle for the need a building of the city's own answers (UX23: the card's "Schools, the need 100%"): the row BuildAdvice.rowOf() finds for the
     * measure BuildCard.cityMeasure() gives the kind, on the ring that reads it, so the card says what the needs sidebar says; null where no need is about it (no
     * measure, or no row that judges it) or nothing is asked of it yet.
     */
    public static CityNeeds.Ring served(Game game, BuildingsTemplate t, CityNeeds.Words words) {
        BuildAdvice.Measure m = BuildCard.cityMeasure(t);
        if (m == null) return null;
        List<CityNeeds.Need> all = CityNeeds.measure(game, words);
        CityNeeds.Need row = BuildAdvice.rowOf(all, m);
        if (row == null) return null;
        for (CityNeeds.Ring r : CityNeeds.rings(game, all, words)) if (r.need() != null && r.circle().reads(row)) return r;
        return null;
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

    /** The works of some sectors (as works() has each), lit in a tone of the page's (UX22: the map by credit stage lights the borrowers in stage 2 amber); null where none has a kind the map draws. */
    public static Lit inTone(Game game, String key, String title, String tone, java.util.Set<String> sectors) {
        Lit set = of(game, key, title, t -> {
            String owner = t.isOwnedBySector() ? t.getSector() : t.getOperator();
            return owner != null && sectors.contains(owner);
        });
        return set == null ? null : set.toned(tone);
    }

    /** A sector's works: the kinds it owns, and the city's it works (Freight's sea terminals). */
    public static Lit works(Game game, Sector sector) {
        return of(game, "sector|" + sector.key(), sector.label(),
                t -> t.isOwnedBySector() ? sector.key().equals(t.getSector()) : sector.key().equals(t.getOperator()));
    }

    /** One kind, the city's or the market's: what Build's selected kind lights (UX5). */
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
