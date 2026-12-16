package ham.citybuildersim.ui;

import ham.citybuildersim.BuildAdvice;
import ham.citybuildersim.BuildCard;
import ham.citybuildersim.BuildingsTemplate;
import ham.citybuildersim.CityNeeds;
import ham.citybuildersim.Game;
import ham.citybuildersim.HousingMarket;
import ham.citybuildersim.JobType;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Map;

/**
 * What a Build page lays out, worked out without drawing it: the category's families, their groups and a tile a building, each tile
 * with the city's count told from the market's, its marks, and which filter it passes; and the filters and the sorts (UX7).
 *
 * WHY THIS EXISTS
 *
 * Build was one tall card of words per building, 78 of them on Industry, fourteen screens of them. "you have N" counted the city's
 * and the market's as one, and the card that "adds the most per $" could be the one its owner would lose most on. UX1's P4 A draws a
 * tile a building instead, told apart by its icon, its colour and whose it is. The panel's page, the wide catalogue and the checks
 * read this one answer.
 *
 * WHERE THE FIGURES COME FROM
 *
 * Nothing is figured here: each is BuildCard's, asked once a draw - a kind's figures (of()), its investors' line (investors(), each
 * weighed once), its group's supply (supply()), what is on site by payer (onSite()) - and a family's counts are the sum of its
 * tiles'. The families are BuildingLook's and the groups BuildCard's.
 *
 * WHOSE
 *
 * A kind has one owner (MapBuildings.ownerOf()): the model keeps no owner per building, and what the city orders of a market kind is
 * its sector's once it stands. So a tile has the city's count or the market's for what stands, and both for what is on site.
 *
 * A pure read, with no toolkit in it: BuildCardCheck reads it.
 */
public final class BuildTiles {

    private BuildTiles() { }

    /** Which tiles a page shows. */
    public enum Show {
        ALL("All"),
        /** Those of which the city is short of what it makes (BuildCard.needed()). */
        NEEDED("Needed now"),
        /** BuildCard.staffed tests output for Kind.CITY and staffing for every other kind. */
        STAFF("Staffing");

        private final String label;
        Show(String label) { this.label = label; }
        public String label(BuildAdvice.Category category) {
            if (this != STAFF) return label;
            if (BuildAdvice.ROADS.equals(category.name())) return "Output or staffing";
            return category.cityBuilds() ? "Output" : label;
        }
    }

    /** Infrastructure contains both kinds of test, even though the city orders every building there. */
    public static String staffTip(BuildAdvice.Category category) {
        if (BuildAdvice.ROADS.equals(category.name())) {
            return String.format("Output must reach %1$.1f%% of capacity for streets, highways and transit. "
                    + "Staffing estimates include arrivals and must cover at least %1$.1f%% of port jobs. "
                    + "Bridges and the Strategic Reserve need no staff.", BuildCard.STAFFED * 100);
        }
        return String.format(category.cityBuilds()
                ? "Output must reach %.1f%% of capacity where capacity is positive. Staffing and site conditions can limit output."
                : "Staffing must reach %.1f%% of jobs including arrivals. Buildings without a staffing estimate also appear.", BuildCard.STAFFED * 100);
    }

    /** The order of a page's tiles in their groups, and of the groups in their families; the families keep their own. */
    public enum Sort {
        ORDER("default order"),
        /** Its price in months of what it adds (or per unit of what it gives), the least first. */
        PRICE("price"),
        /** The groups the city is shortest of first. */
        SHORTFALL("shortfall"),
        /** The kinds most of which stand first. */
        STANDING("building count"),
        /** The catalogue's other columns: by name, the dearest first, the one its owner would make most on first, the most posts first. */
        NAME("name"), COST("total price"), OWNER("monthly profit"), POSTS("staff required");

        private final String label;
        Sort(String label) { this.label = label; }
        public String label() { return label; }

        /** Those the panel's menu offers; the rest are the catalogue's columns. */
        public static final List<Sort> PANEL = List.of(ORDER, PRICE, SHORTFALL, STANDING);

        /**
         * The order this one puts a page in: the catalogue's own columns order the catalogue alone, since the panel's menu has none of them
         * to show or undo, and its owner's month a market page, a city one having no such column; else the game's.
         */
        public Sort on(boolean narrow, boolean market) {
            return narrow && !PANEL.contains(this) || !market && this == OWNER ? ORDER : this;
        }

        /** A group's tiles in its order; null where it leaves them as they are. */
        Comparator<Tile> tiles() {
            switch (this) {
                case PRICE:    return Comparator.comparingDouble(BuildTiles::price);
                case STANDING: return Comparator.comparingLong(t -> -t.figures().owned());
                case NAME:     return Comparator.comparing(Tile::name);
                case COST:     return Comparator.comparingDouble(t -> -t.figures().price());
                case OWNER:    return Comparator.comparingDouble(t -> t.buysByEstimate() ? -t.investors().estimate() : Double.POSITIVE_INFINITY);
                case POSTS:    return Comparator.comparingLong(t -> -t.posts());
                default:       return null;
            }
        }
    }

    /**
     * One building's tile.
     *
     * @param figures   its card's figures
     * @param investors its investors' line; null for a kind only the city builds
     * @param citys     whether the kind is the city's
     * @param onSite    what is on site of it, the city's and the market's
     * @param loses     its owner would lose on it
     * @param staffed   the city can staff one
     * @param needed    the city is short of what it makes
     * @param best      the most per dollar of its group, of those that pay
     */
    public record Tile(BuildCard.Figures figures, BuildCard.Investors investors, boolean citys, BuildCard.OnSite onSite,
                       boolean loses, boolean staffed, boolean needed, boolean best) {

        public BuildingsTemplate template() { return figures.template(); }
        public String name() { return figures.template().getName(); }

        /** How many of the city's stand, and how many of the market's: one of the two is none. */
        public long citysStanding() { return citys ? figures.owned() : 0; }
        public long marketsStanding() { return citys ? 0 : figures.owned(); }

        /** None stands, whatever is on site: drawn dashed. */
        public boolean none() { return figures.owned() == 0; }

        /** Whether the investors' estimate is what its owner buys it by (BuildCard.buysByEstimate()). */
        public boolean buysByEstimate() { return BuildCard.buysByEstimate(figures.template(), investors); }

        /** The posts one opens with. */
        public long posts() {
            long n = 0;
            for (JobType j : JobType.values()) n += figures.newUnit().getJobs(j);
            return n;
        }

        /** The city has something of its own in it: the kind is its own, or it has an order on its site. */
        public boolean mine() { return citys || onSite.citys() > 0; }

        /** The individual test on the mixed Infrastructure page, including the tiles that pass. */
        public String infrastructureTest() {
            if (figures.kind() == BuildCard.Kind.CITY) {
                if (!(figures.built() > 0)) return "The Output filter has no capacity to test.";
                return String.format(staffed ? "Output reaches at least %.1f%% of capacity."
                        : "Output is below %.1f%% of capacity.", BuildCard.STAFFED * 100);
            }
            if (posts() == 0) return "Staffing is not required.";
            if (Double.isNaN(figures.staffableWithArrivals())) return "No staffing estimate is available.";
            return String.format(staffed ? "Staffing covers at least %.1f%% of jobs, including arrivals."
                    : "Staffing covers less than %.1f%% of jobs, including arrivals.", BuildCard.STAFFED * 100);
        }

        boolean shown(Show show, boolean mine) {
            return (!mine || mine()) && (show == Show.ALL || (show == Show.NEEDED ? needed : staffed));
        }
    }

    /**
     * A group of tiles under one heading.
     *
     * @param group   BuildCard's, every card of it whatever is filtered out
     * @param measure a city category's ring; null for a market group and for the city's that serve none
     * @param level   the ring's verdict: 0 enough, 1 near its line, 2 past it, -1 none or no ring
     * @param supply  what the city used and what is made here; null where there is no such pair
     * @param tiles   the tiles on show
     */
    public record Cluster(BuildCard.Group group, BuildAdvice.Measure measure, int level, BuildCard.Supply supply, List<Tile> tiles) {
        public String title() { return group.title(); }

        /** How short the city is of it, 0 to 1: what the sort by the shortfall orders the groups by. */
        double lack() {
            if (measure != null) return level <= 0 ? 0 : level;
            return supply == null ? 0 : supply.lack();
        }

        private Cluster with(List<Tile> now) { return new Cluster(group, measure, level, supply, now); }
    }

    /** A family of groups: Industry's five, and on every other page the one the category is. */
    public record Fold(BuildingLook.Family family, List<Cluster> clusters) {
        public int kinds() { return clusters.stream().mapToInt(c -> c.tiles().size()).sum(); }
        public long citys() { return tiles().stream().mapToLong(Tile::citysStanding).sum(); }
        public long markets() { return tiles().stream().mapToLong(Tile::marketsStanding).sum(); }
        public BuildCard.OnSite onSite() {
            long ours = 0, theirs = 0;
            for (Tile t : tiles()) { ours += t.onSite().citys(); theirs += t.onSite().markets(); }
            return new BuildCard.OnSite(ours, theirs);
        }
        public List<Tile> tiles() {
            List<Tile> out = new ArrayList<>();
            for (Cluster c : clusters) out.addAll(c.tiles());
            return out;
        }

        /** The group it is shortest of, for its line while it is folded: the least made here of what was used; null where none is short. */
        public Cluster shortest() {
            Cluster worst = null;
            for (Cluster c : clusters) if (c.supply() != null && c.supply().isShort() && (worst == null || c.lack() > worst.lack())) worst = c;
            return worst;
        }
    }

    /** A category's page. */
    public record Page(BuildAdvice.Category category, List<Fold> folds) {
        public List<Tile> tiles() {
            List<Tile> out = new ArrayList<>();
            for (Fold f : folds) out.addAll(f.tiles());
            return out;
        }

        /** A kind's tile, and the group it is in; null for a name that is not on the page. */
        public Tile tile(String name) {
            for (Tile t : tiles()) if (t.name().equals(name)) return t;
            return null;
        }
        public Cluster clusterOf(Tile tile) {
            for (Fold f : folds) for (Cluster c : f.clusters()) for (Tile t : c.tiles()) if (t == tile) return c;
            return null;
        }

        /** How many tiles a filter shows. */
        public long count(Show show, boolean mine) { return tiles().stream().filter(t -> t.shown(show, mine)).count(); }

        /** Whether its families are folds of their own: more than the one the category is. */
        public boolean inFolds() { return folds.size() > 1; }

        /** The page as it is shown: the tiles a filter passes - and whose names hold the words looked for - in the sort's order, an emptied group and family left out. */
        public Page shown(Show show, boolean mine, Sort sort, String find) {
            String words = find == null ? "" : find.trim().toLowerCase();
            List<Fold> out = new ArrayList<>();
            for (Fold f : folds) {
                List<Cluster> groups = new ArrayList<>();
                for (Cluster c : f.clusters()) {
                    List<Tile> kept = new ArrayList<>();
                    for (Tile t : c.tiles()) if (t.shown(show, mine) && (words.isEmpty() || t.name().toLowerCase().contains(words))) kept.add(t);
                    if (kept.isEmpty()) continue;
                    if (sort.tiles() != null) kept.sort(sort.tiles());
                    groups.add(c.with(kept));
                }
                if (groups.isEmpty()) continue;
                if (sort == Sort.SHORTFALL) groups.sort(Comparator.comparingDouble(c -> -c.lack()));
                if (sort == Sort.STANDING) groups.sort(Comparator.comparingLong(c -> -c.tiles().stream().mapToLong(t -> t.figures().owned()).sum()));
                out.add(new Fold(f.family(), groups));
            }
            return new Page(category, out);
        }
    }

    /** What a page with every tile hidden says: what hides them, the one filter in its own words, and more than one by their names. */
    public static String noneShown(Show show, boolean mine, String find, BuildAdvice.Category category) {
        String words = find == null ? "" : find.trim();
        List<String> by = new ArrayList<>();
        if (show != Show.ALL) by.add(show.label(category));
        if (mine) by.add(OWN);
        if (!words.isEmpty()) by.add("\u201c" + words + "\u201d");
        if (by.size() > 1) return "No buildings match these filters · " + String.join(", ", by) + ".";
        if (mine) return "The city has no orders in this category.";
        if (!words.isEmpty()) return "No building name contains " + by.get(0) + ".";
        switch (show) {
            case NEEDED: return "No buildings in this category are listed under Needed now.";
            case STAFF:  return "No buildings in this category pass the " + show.label(category) + " filter.";
            default:     return "No buildings are available in this category.";
        }
    }

    /** "City orders", the toggle's name. */
    public static final String OWN = "City orders";

    /** A tile's first bar, for the sort: nothing that cannot be priced comes before what can. */
    private static double price(Tile t) {
        double v = t.figures().bar1();
        return Double.isNaN(v) ? Double.POSITIVE_INFINITY : v;
    }

    /** A category's page, whole: every kind known, in the game's order. */
    public static Page of(Game game, BuildAdvice.Category c, List<CityNeeds.Need> all) {
        List<Cluster> clusters = new ArrayList<>();
        if (c.cityBuilds()) {
            for (Map.Entry<BuildAdvice.Measure, BuildCard.Group> e : BuildCard.cityGroups(game, c).entrySet()) {
                if (e.getValue().cards().isEmpty()) continue;
                CityNeeds.Served s = BuildAdvice.shown(game, e.getKey(), all);
                clusters.add(cluster(game, e.getValue(), e.getKey(), s == null ? -1 : s.level(), null, all));
            }
            for (BuildCard.Group g : BuildCard.ringless(game, c)) clusters.add(cluster(game, g, null, -1, null, all));
            return new Page(c, List.of(new Fold(BuildingLook.Family.CITY, clusters)));
        }
        List<BuildCard.Group> groups = BuildCard.groups(game, c.name(), null);
        HousingMarket.Forecast homes = BuildCard.homes(game, groups);
        for (BuildCard.Group g : groups) clusters.add(cluster(game, g, null, -1, homes, all));
        // By family, in the families' own order, and in each the groups' order of BuildingLook's line (the game's, for the market's).
        List<Fold> folds = new ArrayList<>();
        for (BuildingLook.Family f : BuildingLook.Family.values()) {
            List<Cluster> in = new ArrayList<>();
            for (Cluster k : clusters) if (BuildingLook.family(k.group().cards().get(0).template()) == f) in.add(k);
            if (f.groups().size() > 1) in.sort(Comparator.comparingInt(k -> f.groups().indexOf(k.title())));
            if (!in.isEmpty()) folds.add(new Fold(f, in));
        }
        return new Page(c, folds);
    }

    private static Cluster cluster(Game game, BuildCard.Group group, BuildAdvice.Measure m, int level, HousingMarket.Forecast homes,
                                   List<CityNeeds.Need> all) {
        int n = group.cards().size();
        BuildCard.Investors[] inv = new BuildCard.Investors[n];
        boolean[] losing = new boolean[n], notPaying = new boolean[n];
        for (int i = 0; i < n; i++) {
            BuildCard.Figures f = group.cards().get(i);
            // ...weighed once (KT3), for its mark and its figures here and for the line and the estimate on its card.
            inv[i] = f.market() ? BuildCard.investors(game, f.template(), homes) : null;
            losing[i] = BuildCard.loses(f.template(), inv[i]);
            notPaying[i] = losing[i] || f.market() && !BuildCard.buysByEstimate(f.template(), inv[i]);
        }
        int best = BuildCard.bestThatPays(group, notPaying);
        BuildCard.Supply supply = m != null ? null : BuildCard.supply(game, group);
        List<Tile> tiles = new ArrayList<>(n);
        for (int i = 0; i < n; i++) {
            BuildCard.Figures f = group.cards().get(i);
            tiles.add(new Tile(f, inv[i], BuildCard.citys(f.template()), BuildCard.onSite(game, f.template()), losing[i], BuildCard.staffed(f),
                    BuildCard.needed(game, f, group, level, supply, all), i == best));
        }
        return new Cluster(group, m, level, supply, tiles);
    }
}
