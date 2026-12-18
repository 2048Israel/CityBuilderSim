package ham.citybuildersim;

import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumMap;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * One business in the city, and the template every sector extends.
 *
 * WHY (2026-09-11). Jerus: "we should make a single template, and every
 * single sector just extends it, and adds or overrides, right? cause in the
 * future there will be over a thousand or near a thousand sectors." Until
 * this class the six sectors were five handlers in five shapes, named by hand
 * in a hundred places; a seventh would have been a week of finding them. See
 * claude/the-sector-template.md for the design and the decisions.
 *
 * WHAT EVERY SECTOR HAS, written once here:
 *
 *   identity      a key (its saved name), a label, the build-menu group its
 *                 buildings sit under
 *   buildings     every template in buildings.json names its owner; the
 *                 sector reads capacity, jobs, land, book value, power, water
 *                 and road load off its own stacks
 *   production    the goods it makes and the goods it uses, in units per
 *                 building per month from the templates; the operating rate
 *                 (staffing x power x water x roads x sickness) that scales
 *                 output, and payroll that scales with staffing alone; what
 *                 its plant makes of a stockable good this month,
 *                 madeAtRate() (0.7.126), a hook a sector whose ground
 *                 limits that good overrides (Coal Mining's coals, Copper
 *                 Mining's cathode)
 *   stock         a warehouse per stockable output, a pantry per input it
 *                 buys ahead of using
 *   books         one income statement in one order for everyone; the cash
 *                 it keeps; the balance-sheet inputs the city pushes in
 *   the ledger    every sale and every purchase of the month, by counterparty,
 *                 which is what the statement, the VAT and the accounts read
 *   credit, listing, savings abroad - all keyed by the sector's name in
 *                 BusinessDebtManager, Equity, Exchange and OutwardInvestment,
 *                 none of which know or care what the sector makes
 *   planning      the generic expansion decision, and the shrinking rules
 *
 * A SECTOR CLASS IS A DECLARATION. Twenty lines, in ham.citybuildersim.sectors,
 * one file each: what it makes, what it uses, what it stocks, and any hook it
 * overrides. The quantities come from the buildings and the prices from the
 * goods, so a sector that is nothing but a factory needs no code of its own
 * at all - see sectors.CementConcrete for the smallest one (0.7.131; a works
 * on ProcessingSector), sectors.Mining for the smallest mine and
 * sectors.Refining for the largest.
 *
 * THE MONTH, in the order Sectors runs it (the same order the handlers ran
 * in, so nothing about when money moves has changed):
 *
 *   top of the month   bill(): interest, property tax and maintenance are
 *                      set for the month; strike(): the statement is struck
 *                      from LAST month's trades and THIS month's bills, the
 *                      VAT is settled from the same figures, and the month
 *                      is banked to cash. That is what the handlers did -
 *                      they struck at the top, off the month before.
 *   middle             the simulation refreshes wages, ratios, capacities.
 *   bottom             Markets.clearMonth(): the seller-priced goods are sold
 *                      (the shops to the households, the landlords' doors),
 *                      then every traded good is priced, offered, bid for,
 *                      allocated, imported and exported, and the makers
 *                      produce for next month. Every fill lands in a ledger.
 *
 * MONEY MOVES AT THE STRIKE AND NOWHERE ELSE in this class. A trade is a
 * fact about units and a price; the cash follows when the statement is
 * banked, buyer and seller in the same pass, so a local sale is always a
 * pool-to-pool move inside one MoneyAudit window. The "cheque in the post"
 * pool the food trade needed is gone with the lag that needed it.
 */
public abstract class Sector implements Shipper {

    /* ===================================================================
       IDENTITY AND DECLARATION
       =================================================================== */

    private final String key;
    private final String label;
    private final BuildingType group;
    private String blurb = "";

    private final Set<Good> makes = new LinkedHashSet<>();
    private final Set<Good> uses = new LinkedHashSet<>();

    /** Inputs it buys ahead of using, and how many months of use it keeps. */
    private final Map<Good, Double> pantryMonths = new EnumMap<>(Good.class);

    /**
     * @param key   the saved name. "Retail", "Real Estate", "Industry",
     *              "Construction", "Heavy Industry", "Mining" are what every
     *              save already calls the six; a new sector picks a name and
     *              keeps it for ever.
     * @param label what the screens call it
     * @param group the build-menu group its buildings sit under, and the band
     *              the city assesses its property tax on
     */
    protected Sector(String key, String label, BuildingType group) {
        this.key = key;
        this.label = label;
        this.group = group;
        /*
         * EVERY SECTOR KEEPS A FLEET, on the base class rather than in thirteen
         * constructors, because every sector that moves a tonne needs vehicles
         * and the ones that move none ask for zero of them. Cover of zero
         * months: the pantry rule sizes a shelf by recent USE and is right for
         * a mill's crop bill and wrong for capital - bid() below decides this
         * one, the way sectors.Freight decides its locomotives.
         */
        pantry(Good.VANS, 0);
    }

    protected final void makes(Good good)  { makes.add(good); }
    protected final void uses(Good good)   { uses.add(good); }

    /**
     * Declares every good a recipe makes and uses that the constructor did not (R1c; Recipes.apply() calls it where a template of this sector first
     * runs the recipe): the sector then sells what it makes and buys what it uses. Once, and not undone, as Agriculture.setHorseShare() declares
     * CROPS only once a share is set, so that a city that never runs a recipe off its top level (every city founded the default way) has this
     * sector as it always was. Nothing for a null recipe.
     */
    public final void declareRecipeGoods(Recipe recipe) {
        if (recipe == null) return;
        for (Good good : recipe.makes().keySet()) makes(good);
        for (Good good : recipe.uses().keySet()) uses(good);
    }

    /** It keeps this many months of use of an input on hand, buying the difference each month. */
    protected final void pantry(Good good, double coverMonths) {
        uses.add(good);
        pantryMonths.put(good, Math.max(0, coverMonths));
    }

    protected final void blurb(String text) { this.blurb = text == null ? "" : text; }

    public final String key()         { return key; }
    public final String label()       { return label; }
    public final BuildingType group() { return group; }
    public final String blurb()       { return blurb; }
    public final Set<Good> goodsMade() { return Collections.unmodifiableSet(makes); }
    public final Set<Good> goodsUsed() { return Collections.unmodifiableSet(uses); }
    public final boolean isMaker(Good g) { return makes.contains(g); }
    public final boolean isUser(Good g)  { return uses.contains(g); }
    /** True for a good it keeps on hand and restocks - a shelf, a larder, a fleet - and so, since 0.7.12 round 6, what a budget can cut (BUY ONLY WHAT IT CAN PAY FOR); false for a maker's input, consumed as it makes. */
    public final boolean hasPantry(Good g) { return pantryMonths.containsKey(g); }

    /**
     * Whether its order of a good is for stock it keeps - cut, with the rest
     * of its stock, to what it can pay for (BUY ONLY WHAT IT CAN PAY FOR) -
     * rather than a maker's input bought whole (0.7.85): its pantry goods
     * (hasPantry()), and an input a sector keeps in store, for as long as it
     * keeps one - the refiners' crude in a Tank Farm (sectors.Refining, THE
     * TANK FARM), whose run is held to what it has and what it bought.
     */
    public boolean buysAhead(Good g) { return hasPantry(g); }

    /* ===================================================================
       WIRING - set once by Sectors, through attach()
       =================================================================== */

    protected BuildingManager buildings;
    protected Markets markets;

    /** The city, for the few hooks that need more than the buildings and the markets. Null in a bare fixture. */
    protected Game game;

    void attach(BuildingManager buildings, Markets markets) {
        this.buildings = buildings;
        this.markets = markets;
    }

    void attachGame(Game game) { this.game = game; }

    public BuildingManager buildings() { return buildings; }
    public Markets markets()           { return markets; }

    /* ===================================================================
       LABOUR
       =================================================================== */

    /** Payroll per tier at full staffing: wage x posts. */
    protected final double[] wages = new double[11];
    protected final long[] jobs = new long[11];
    protected final double[] fill = new double[11];

    /** Share of its posts that are filled. 1 with no posts, so an empty sector idles rather than dies. */
    protected double averageFill = 1;

    /** The fill rate per tier, as PopulationManager last set it. */
    public void updateJobFillRate(double[] fillRate) {
        if (fillRate == null) return;
        System.arraycopy(fillRate, 0, fill, 0, Math.min(fillRate.length, fill.length));
    }

    /**
     * The wage bill, from the schedule and this sector's own posts.
     *
     * @param wagePerType what one post of each tier costs a month
     * @param posts       this sector's posts per tier - its buildings' jobs
     */
    public void updateWages(double[] wagePerType, long[] posts) {
        if (wagePerType == null || posts == null) return;
        int n = Math.min(Math.min(wagePerType.length, posts.length), wages.length);
        for (int i = 0; i < n; i++) {
            jobs[i] = posts[i];
            wages[i] = wagePerType[i] * posts[i];
        }
        averageFill = fillOf(posts, n);
    }

    /**
     * The share of `posts` (per tier, the first n) the city's fill rates
     * staff: the sector's staffing over its own posts (updateWages()), and
     * since OE1 over a first building's (firstPlantRate()); 1 with no posts.
     */
    private double fillOf(long[] posts, int n) {
        double filled = 0;
        long total = 0;
        for (int i = 0; i < n; i++) {
            filled += fill[i] * posts[i];
            total += posts[i];
        }
        return total == 0 ? 1 : filled / total;
    }

    /**
     * Whether it had no posts at the last wage bill (updateWages()): nothing
     * running, its staffing read 1 for want of anyone to staff and its
     * operating rate the city's around it (OE1; plannedRate()).
     */
    public boolean runsNothing() {
        for (long p : jobs) if (p != 0) return false;
        return true;
    }

    /** Posts per tier, off the buildings it operates: its own and, for Freight, the city's sea terminals (BuildingsTemplate.getOperator(), FR3). */
    public long[] postsPerTier() {
        return buildings == null ? new long[11] : buildings.getJobArrayBySector(key);
    }

    /** The posts per tier it runs past what postsPerTier() counts off its buildings' - for the city's own count of posts (BuildingManager.setPostsPast()); null for none, which is every sector but a farm run on horses (R0c). */
    public long[] postsPastBuildings() { return null; }

    /* =======================================================================
       A FIRM DOES NOT OPEN A BUILDING IT CANNOT STAFF (2026-09-12, moved
       here from sectors.BusinessServices 2026-09-13 when the ninth sector
       turned out to need the same two things for the same reason)

       staffableShare() as a WEIGHT was not enough. A weight only decides which
       rung wins; with nothing else competing, a building the city could half
       staff still got ordered. And these are the biggest investor-built job
       steps in the game - three hundred posts for a contact centre, three
       hundred and thirty for a fabrication works, where the next largest is
       the materials plant's two hundred and fifty - so the first one landed in
       month 120, in a town of about twelve hundred people with five hundred
       jobs. Three hundred seats is a SIXTY PERCENT rise in the city's
       employment in one month.

       The migration model cannot absorb that, and said so: two households with
       nowhere to live for eight months in every seed of eight, the first
       playtest finding this project has shipped in a while. The audit was
       right and the building was wrong.

       Eighty percent, because that is roughly what a real firm needs to see
       before it signs a lease - it recruits the core locally and imports the
       rest - and because it puts the first one in a city of three or four
       thousand rather than a village. Nova Scotia's contact centres landed in
       Halifax and Sydney for the same reason, and so did its shipyard.

       ON Sector RATHER THAN ON ONE SECTOR, because the rule is not about
       seats. It is about any building whose posts are a large step against
       the city that would fill them, which is every building the two export
       sectors own and will be true of the tenth as well. A sector that wants
       it says so in its own plan(); nothing here applies it by itself.
       ======================================================================= */
    public static final double MIN_STAFFABLE_TO_ORDER = .80;

    /** The months of arrivals the staffing gate counts beside the spare workers: the longest window in which none of the study's 16 seeds shrank (GW0; 24 months shrank two by a third). */
    public static final int GATE_DRAW_MONTHS = 12;


    /* =======================================================================
       EVERY PLANNER THAT BUILDS POSTS ASKS, AND THE FIFTH IT LEAVES IS FRICTION
       (0.7.18)

       Jerus: "Construction, Retail, Restaurants, Luxury and the makers check
       whether they can staff a building before building it (the check four
       sectors already use), and the 20% it allows can't be jobs nobody can
       fill."

       WHY. Only Manufacturing, Automotive, Freight and Business Services asked
       (and Construction since 0.7.17); the shops, the kitchens, the luxury
       counters and every maker built posts without looking. And the question
       the four asked let a fifth of a building be posts NO band could fill:
       in Jerus's year-149 city a Machine Works with 30 unskilled posts of 173
       passed at 82.7% while the unskilled rung stood 8.5% filled, and its 30
       posts joined the 185,132 empty ones.

       THE RULE. A building passes at MIN_STAFFABLE_TO_ORDER of its posts
       fillable from the city's spare workers, as before - AND none of the
       rest may be posts nobody can fill. "Spare" is the one definition
       PopulationManager.fillByBand() gives: a band's workers, and everyone
       above them the fill would put in its posts, less the posts already
       there - so a graduate counts toward a lower band's posts exactly as far
       as workers taking the best-paid job would send them there, and a band
       joined in a shortage with the band above it has nothing spare.

       WHAT "NOBODY CAN FILL" MEANS - JERUS'S ANSWER, "Truly unfillable only":
       "A band counts as 'nobody can fill' only when it has no spare workers,
       nobody above who can step down into it, and no migrants who come for
       it... The rule stays in the code for any band that ever has no way
       in." All three, not the first alone. The first reading - any band with
       no spare - failed every building with a college post in every city
       without a college, because college workers are always short there and
       nearly every shop, bakery and plant has two or three college posts: the
       default city ended at a twelfth of its size (the round's notes). A band
       short this month but with graduates above who can step down, or
       migrants who come for its wage, is friction the fifth is there for.
       Since NONE's arrival ceiling is the world's share of migrants with no
       diploma, every band has migrants who come for it, so in play the rule
       does not bind; it stands for a band that ever has no way in
       (InvestCheck causes one).
       ======================================================================= */

    /** Whether the city could staff one of a building, and if not, why not (0.7.18). */
    public static final class Staffing {
        /**
         * The share of its posts the city's spare workers, and the workers its posts would draw within GATE_DRAW_MONTHS
         * (Migration.drawFor()), could fill: the one passes() reads.
         */
        public final double share;
        /** The share of its posts the spare workers alone could fill: today's count, before GW1. */
        public final double shareNow;
        /** A band it has posts in that nobody can fill (see passes()), or null. */
        public final WageBand unfillable;

        // Who asked and for what, kept so a planner's hold can say which building it was for
        // and a refusal for want of workers can be priced (LD1, WantedPosts): the owner, the
        // template, how many of it, and the posts and the spare workers per band.
        private final Sector owner;
        private final BuildingsTemplate template;
        private final long count;
        private final double[] wantedCopy, spareCopy, drawnCopy;
        // The refusals tied with this one at its share, in the order the planner met them (TQ1; held()); empty for none.
        private final List<Staffing> tiedWith;

        /** Always staffable: a building with no posts, or nobody to ask. */
        static final Staffing ANY = new Staffing(1, 1, new double[0], new double[0], new double[0], new boolean[0],
                new double[0], null, null, 0);

        static final Staffing OVERFLOW = new Staffing(0, 0, new double[0], new double[0], new double[0], new boolean[0],
                new double[0], null, null, 0);

        /**
         * @param wanted   the building's posts per band
         * @param spare    each band's supply less its posts, from the fill
         * @param above    the workers of every band above each band
         * @param comeFor  whether any migrant comes for each band (Migration.admits())
         */
        Staffing(double share, double[] wanted, double[] spare, double[] above, boolean[] comeFor) {
            this(share, share, wanted, spare, above, comeFor, new double[wanted.length], null, null, 0);
        }

        /**
         * @param shareNow the share the spare workers alone could fill
         * @param drawn    the workers per band migration would bring for the order within GATE_DRAW_MONTHS
         */
        Staffing(double share, double shareNow, double[] wanted, double[] spare, double[] above, boolean[] comeFor,
                 double[] drawn, Sector owner, BuildingsTemplate template, long count) {
            this.owner = owner;
            this.template = template;
            this.count = count;
            this.wantedCopy = wanted.clone();
            this.spareCopy = spare.clone();
            this.drawnCopy = drawn.clone();
            this.share = share;
            this.shareNow = shareNow;
            WageBand none = null;
            for (int b = 0; b < wanted.length && none == null; b++) {
                if (wanted[b] > 0 && nobodyCanFill(spare[b], above[b], comeFor[b])) none = WageBand.values()[b];
            }
            this.unfillable = none;
            this.tiedWith = List.of();
        }

        /** This refusal again, with {@code tied} met at the same share added to the refusals tied with it (TQ1; held()). */
        private Staffing(Staffing kept, Staffing tied) {
            this.owner = kept.owner;
            this.template = kept.template;
            this.count = kept.count;
            this.wantedCopy = kept.wantedCopy;
            this.spareCopy = kept.spareCopy;
            this.drawnCopy = kept.drawnCopy;
            this.share = kept.share;
            this.shareNow = kept.shareNow;
            this.unfillable = kept.unfillable;
            List<Staffing> all = new ArrayList<>(kept.tiedWith);
            all.addAll(tied.alike());
            this.tiedWith = List.copyOf(all);
        }

        /** The sector that asked, or null for the always-staffable answer. */
        public Sector owner() { return owner; }

        /** The building asked about, or null for the always-staffable answer. */
        public BuildingsTemplate template() { return template; }

        /** How many of it were asked about at once (0 for the always-staffable answer). */
        public long count() { return count; }

        /** The posts the order has per band (a copy). */
        public double[] wanted() { return wantedCopy.clone(); }

        /** Each band's supply less its posts, from the fill (a copy). */
        public double[] spare() { return spareCopy.clone(); }

        /** The workers per band migration would bring for the order within GATE_DRAW_MONTHS, Migration.drawFor() (a copy). */
        public double[] drawn() { return drawnCopy.clone(); }

        /**
         * THE ONE DEFINITION OF "NOBODY CAN FILL" (Jerus, "Truly unfillable
         * only"): "A band counts as 'nobody can fill' only when it has no spare
         * workers, nobody above who can step down into it, and no migrants who
         * come for it." No spare after the cascade; no worker in any band above
         * it (any of them may take its posts - a worker may hold any post at or
         * below their band - so one above is somebody who can step down); and
         * no migrant who comes for it. All three.
         */
        static boolean nobodyCanFill(double spare, double workersAbove, boolean migrantsComeForIt) {
            return spare <= 0 && workersAbove <= 0 && !migrantsComeForIt;
        }

        /**
         * Staffable enough to order: MIN_STAFFABLE_TO_ORDER of its posts
         * fillable from spare workers and a GATE_DRAW_MONTHS draw, and none of
         * the rest in a band nobody can fill. "The 20% it allows can't be jobs
         * nobody can fill."
         */
        public boolean passes() {
            return unfillable == null && share >= MIN_STAFFABLE_TO_ORDER;
        }

        /** Why not, as the advisor's hold reason, for a building of this name. */
        public String why(String building) {
            String a = building != null && !building.isEmpty()
                    && "AEIOUaeiou".indexOf(building.charAt(0)) >= 0 ? "an" : "a";
            if (unfillable != null) {
                return String.format("no one could staff %s %s's %s posts", a, building, postsWord(unfillable));
            }
            // Both counts are named (GW1): what the spare workers could fill now, and what they and the draw could.
            return Math.round(shareNow * 100) < Math.round(share * 100)
                    ? String.format("the city could staff %.0f%% of %s %s now and %.0f%% with %s; it wants %.0f%%",
                            shareNow * 100, a, building, share * 100, arrivalsWords(), MIN_STAFFABLE_TO_ORDER * 100)
                    : String.format("the city could staff %.0f%% of %s %s, now or with %s; it wants %.0f%%",
                            share * 100, a, building, arrivalsWords(), MIN_STAFFABLE_TO_ORDER * 100);
        }

        /** Why not, for the building it was asked about (TQ1: a hold names its own template). */
        public String why() {
            return why(template == null ? null : template.getName());
        }

        /* ----- A TIE AT THE GATE IS SHARED (TQ1, 2026-11-16) -----
         * A planner whose buildings the gate refused all hands one hold to WantedPosts (LD1), the refusal nearest to
         * passing: the larger share. Refusals at the same share are tied, and the tie is shared: the hold keeps every
         * one of them (alike()), Game.noteStaffingHold() notes each, and each asks for its part of its posts, one of
         * as many as tied (WantedPosts.Ask.part()). The words name the first the planner met; nothing priced does.
         *
         * WHY. In a city with no spare, every template at or below the diploma band shares drawn/posts, snapped to
         * DRAWN_SHARE_GRID (GW1), so the refused templates tie exactly, and the strict > the thirteen planners each
         * wrote gave every hold to the template listed first. Measured on main 0.9.129's default playtest: a tie
         * decided 638 of its 3,502 holds, 278 of Construction's 305 (a Builders' Yard's 20 posts priced, never the
         * Construction Depot's 50), 226 of Restaurants' 467, 103 of Manufacturing's 522, and in 636 of the 638 the
         * first listed was the smallest, so the founding's wage was bid on the smallest building of each tie. Before
         * the snap, float noise broke the tie as it fell, and GW1's run that way (c3ca14fb) had none of the costs its
         * snapped run had: H2 vacuous, a deflating founding, A2's longer spells (docs/queue/GW1-notes.md, 5).
         * Shared is that noise's expectation, every month, and the order a sector lists its buildings in decides
         * nothing. docs/queue/TQ1-notes.md has the other ways (the fewest posts, the most, the planner's own score).
         */

        /**
         * Of the refusals a planner has met so far and the one it meets now, the one it keeps as its hold: the
         * larger share, and at the same share both, tied (above). The thirteen planners that hand a hold to
         * WantedPosts (LD1) all keep it here. Null for none so far.
         */
        public static Staffing held(Staffing kept, Staffing refused) {
            if (kept == null) return refused;
            if (refused == null) return kept;
            if (refused.share > kept.share) return refused;
            return refused.share == kept.share ? new Staffing(kept, refused) : kept;
        }

        /** This refusal and those tied with it at its share (held()), this one first: a list of one for no tie. */
        public List<Staffing> alike() {
            if (tiedWith.isEmpty()) return List.of(this);
            List<Staffing> all = new ArrayList<>(tiedWith.size() + 1);
            all.add(this);
            all.addAll(tiedWith);
            return Collections.unmodifiableList(all);
        }

        /** The window the gate counts, in words: "a year's arrivals" at GATE_DRAW_MONTHS of 12 (GW1). */
        public static String arrivalsWords() {
            return GATE_DRAW_MONTHS == 12 ? "a year's arrivals" : GATE_DRAW_MONTHS + " months' arrivals";
        }
    }

    /** What the advisor calls a band's posts. */
    static String postsWord(WageBand band) {
        return switch (band) {
            case NONE -> "unskilled";
            case DIPLOMA -> "diploma";
            case COLLEGE -> "college";
            case UNIVERSITY -> "university";
        };
    }

    /**
     * Whether this sector's orders and the investors' build card hold a building to staffing()
     * (HD1, 2026-10-29): true for every sector but the landlords, whose homes come before the
     * workers - population is min(housing, jobs x 2.25), so a block that waited for spare
     * workers to staff it would wait for the people only it can house (RealEstate overrides).
     */
    public boolean ordersOnlyWhatItCanStaff() { return true; }

    /* ----- AN IDLE BUILDER'S CREWS ARE SPARE (IC1, {next}, 2026-11-01) -----
     * While the builders stand idle at their core crew (Construction.isIdleAtCoreCrew()), the posts they have
     * laid off are spare for this test, not spoken for. A working builder's are still spoken for, and so are the
     * posts any other sector withholds (Freight's undriven depot places).
     *
     * WHY. 0.7.17 counted every laid-off post as spoken for (Jerus: the crews "are hired back when work
     * returns"): a builder that let crews go in a lull wants them back for the work already coming, and a plant
     * ordered on those workers would find them gone. A builder at its core crew has no work coming. Its crews
     * come back only when something is ordered, and this test held every order on their account. XS1
     * (2026-10-31) found the trap in all sixteen AUTO2 seeds: after a boom the builders lay off most of their
     * posts, the unemployed are fewer than the crews, 8-11 sectors read "the city could staff 33%", nothing is
     * ordered, and the crews stay laid off. Seed 11 was held 1,300 months at 20,000 people by 3,187 such posts.
     * Jerus's own answer said the crews "can take other jobs"; now the gate lets them. A grace of 12 or 24
     * months before they are spare was measured and not taken (docs/queue/IC1-notes.md).
     */

    /* ----- THE GATE COUNTS THE DRAW (GW1, {next}, 2026-11-10) -----
     * Beside each band's spare workers, the gate counts the workers Migration would bring for the order's own
     * posts within GATE_DRAW_MONTHS of its opening (Migration.drawFor()). A drawn worker may take a post at or below
     * their band, so what is left of a band's draw steps down to the bands below it. The band test (a band nobody can
     * fill) is untouched: it reads the spare workers, the workers above and the migrants who come, as before.
     *
     * WHY. GW0 (docs/studies/spec-staffing-gate.md) found about 15 orders a month refused in a young city while a
     * fifth of its workers were jobless: the workers a works would attract had not arrived yet, and the gate asked
     * only for those already there. Counting a year's draw took the young city's out of work from 12.0% to 6.3%
     * over 16 AUTO2 seeds, and the city was 58% bigger at month 240.
     *
     * THE SHARE STAYS AT 80%. Lowering it without asking where the workers come from built what the city could not
     * keep: at 40% three seeds of 16 shrank by a third. Counting the draw asks it.
     */

    /* ----- A BUILDING THE TOWN GOES WITHOUT IS STAFFED AT THE FILL (HG1, 2026-11-28) -----
     * For an order of a building its sector says so of, no larger than the units that close the town's gap
     * (unitsAtTheFill(): shops, while the shops at their nameplate serve fewer baskets than the households need, as
     * many as close that gap), the gate also reads the share of the order's posts the city's fill would staff once
     * they join the posts already offered (shareAtTheFill(): PopulationManager.fillByBand() over the posts with
     * the order's added, each band's placed workers over its posts), and passes on the larger of the two shares.
     * An order past the gap is read the ordinary way, whole (REV-HG1: a bulk order sized at the operating rate would
     * otherwise take three shops at the fill where one closes the gap). The band test (a band nobody can fill) is
     * untouched, and so is the 80%.
     *
     * WHY. Jerus's city (0.9.219, founded the 1900 way, docs/queue/HG1-notes.md) had no shop in 79 months and went
     * 97.5% hungry. Its posts outran its people from the founding (47 for 15 at month 2), the 1900 arrival mix
     * holds few diplomas, and the diploma band had 144 posts for 129 workers: its spare was -14.7 every month, and
     * every shop format has diploma posts, so no shop ever passed (62% for a Convenience Store with a year's draw).
     * But the fill is one rate a tier for the whole city (updateJobFillRate()): a shop built there is staffed as
     * every post of its tiers is, at about 94%, its workers taken from the other employers' share of the band. The
     * spare-worker test treats the posts already standing as owning the band, and for the one seller of the
     * households' food that left the town with no shop for ever. A new firm in a tight market hires from other
     * firms (job-to-job moves are about two US hires in five, more when unemployment is low; the notes' sources),
     * and a grocer with hundreds of customers and no rival is among the first businesses a settlement keeps.
     */

    /**
     * How many units of `t` an order may hold and still be read at the share the city's fill would staff them at
     * (HG1; above): none for every sector but the shops, and for them the units that close the town's gap (Retail
     * overrides). A larger order is read the ordinary way.
     */
    protected long unitsAtTheFill(BuildingsTemplate t) { return 0; }

    /* ----- ...AND IS READ BY THE SHARE OF ITS JOB IT WOULD DO (ASH3, HG2, 2026-11-28) -----
     * For such an order the share at the fill is the share of its posts the fill staffs. What the town goes without
     * is the order's job, not its posts: a shop's job is the gap it is ordered to close, never more than its
     * nameplate. So the gate reads, beside the two shares above, the share of that job the order staffed at the fill
     * would do (jobShareAtTheFill(); Retail: the fill's share of the order's nameplate over the baskets the town is
     * short, up to all of them), and the 80% is the share of the job. A shop whose nameplate is the gap or less reads
     * as before (its job is its nameplate); only the order that closes the gap with room to spare reads higher, and
     * that is unitsAtTheFill()'s count alone: fewer leave the gap open and more are read whole. So the closing count
     * can pass where one fails, and staffableCount() and Retail.plan() ask it on its own (REV-ASH3).
     *
     * WHY. HungerCheck's default-founded city went hungry from month 3 and had its first shop at month 12 (HG1's
     * left-over, HG2; docs/queue/ASH3-notes.md has the trace). Its founding offers 44 posts to its first 7 workers,
     * so every post fills at about a sixth, the Convenience Store's with them: 20% of its posts at month 2, 65% at
     * month 10, and the gate refused it until month 11. But at a fifth of its 480 baskets it hands over 96, and the
     * town needed 12: one shop staffed at the fill feeds the whole town, and the 80% kept every one of them hungry
     * for a year. A settlement's store opens with the settlement, staffed by its keeper (the notes' sources).
     */

    /**
     * The share of an order's job its posts would do staffed at the fill (ASH3; above), given `atTheFill`, the share
     * of its posts the fill staffs (shareAtTheFill()). For every sector but the shops the job is the posts, and this
     * is `atTheFill`; Retail overrides.
     */
    protected double jobShareAtTheFill(BuildingsTemplate t, long count, double atTheFill) { return atTheFill; }

    /**
     * The share of an order's posts the city's fill would staff once they join the posts offered (HG1): each band's
     * workers placed by PopulationManager.fillByBand() over the posts with the order's added, the band's fill, times
     * the order's posts in the band, over all its posts.
     */
    static double shareAtTheFill(PopulationManager people, double[] posts, double[] wanted, double total) {
        if (people == null || posts == null || !(total > 0)) return 0;
        double[] with = posts.clone();
        for (int b = 0; b < with.length && b < wanted.length; b++) with[b] += wanted[b];
        PopulationManager.BandFill fill = people.fillByBand(with);
        double filled = 0;
        for (int b = 0; b < wanted.length && b < with.length; b++) {
            if (!(wanted[b] > 0) || !(with[b] > 0)) continue;
            filled += wanted[b] * Math.min(1, Math.max(0, fill.placed[b]) / with[b]);
        }
        return filled / total;
    }


    /**
     * The largest order of up to {@code wanted} of these that still passes,
     * or zero when none does. The test reads the crew added at that count.
     */
    public int staffableCount(BuildingsTemplate t, int wanted) {
        // never more than wanted, so it fits the int it came in as
        return (int) staffableCount(t, (long) wanted);
    }

    /** The exact largest passing count, even when rounding or the migration draw opens a later passing window. */
    public long staffableCount(BuildingsTemplate t, long wanted) {
        if (wanted <= 0) return 0;
        NewUnit u = newUnit(t);
        if (u == null || game == null) return wanted;
        BusinessInvestment.OrderWatch watch = game.getBusinessInvestment().orderWatch();
        long start = watch == null ? 0 : System.nanoTime();
        StaffingSearch search = new StaffingSearch(u);
        long most = Math.min(wanted, search.crew.room());
        if (most < wanted) search.exclude(most + 1, wanted);
        long found = search.largest(most);
        if (watch != null) watch.staffingSearched(this, t, new StaffingWork(wanted, found, search.candidates,
                search.excludedRanges, search.excludedQuantities, System.nanoTime() - start));
        return found;
    }

    public record StaffingWork(long requested, long found, long candidates, long excludedRanges,
                               long excludedQuantities, long nanos) {}

    StaffingSearch staffingSearch(BuildingsTemplate template) {
        NewUnit unit = newUnit(template);
        return unit == null || game == null ? null : new StaffingSearch(unit);
    }

    final class StaffingSearch {
        private long findBelow(long most) {
            // Only the close can receive the extra lift for doing its whole job. A failure there
            // says nothing about the orders above or below it (REV-ASH3, SCH1).
            if (closes > 0 && closes <= most) {
                long above = below(closes + 1, most);
                if (above > 0) return above;
                if (passes(closes)) return closes;
                most = closes - 1;
            }
            return below(1, most);
        }
        private final NewUnit unit;
        private final StackCrew.Opening crew;
        private final boolean quantityFit;
        private java.util.List<StackCrew.Opening> fitAlternatives;
        private final PopulationManager people;
        private final double[] posts;
        private final double[] supply;
        private final double[] spare;
        private final boolean[] nobody;
        private final boolean[] nobodyAfterReleases;
        private final double workers;
        private final double existing;
        private final long closes;
        private final Migration migration;
        private final boolean arrivals;
        private long candidates, excludedRanges, excludedQuantities;

        StaffingSearch(NewUnit unit) {
            this.unit = unit;
            crew = new StackCrew.Opening(game, unit);
            quantityFit = unit.proposed() && EquipmentFit.choosesForOrder(game, unit.template());
            people = game.getPopulationManager();
            posts = staffingPosts(people, unit.template(), true, false);
            supply = posts == null ? null : people.supplyByBand(posts);
            spare = supply == null ? null : supply.clone();
            closes = unitsAtTheFill(unit.template());
            migration = game.getMigration();
            WageBand[] bands = WageBand.values();
            double[] own = people.workforceByBand();
            nobody = new boolean[bands.length];
            nobodyAfterReleases = new boolean[bands.length];
            boolean admitsAnyone = false;
            double above = 0, offers = 0;
            if (spare != null) {
                for (int b = bands.length - 1; b >= 0; b--) {
                    boolean admits = migration != null ? migration.admits(bands[b]) : bands[b].arrivalCeiling() > 0;
                    admitsAnyone |= admits;
                    spare[b] = Math.max(0, spare[b] - posts[b]);
                    nobody[b] = Staffing.nobodyCanFill(spare[b], above, admits);
                    nobodyAfterReleases[b] = Staffing.nobodyCanFill(own[b], above, admits);
                    above += Math.max(0, own[b]);
                    offers += Math.max(0, posts[b]);
                }
            }
            workers = above;
            existing = offers;
            arrivals = migration != null && admitsAnyone;
        }

        boolean passes(long count) {
            try {
                long[] offered = quantityFit ? StackCrew.opening(game, NewUnit.of(game, unit.template(), count), count) : crew.at(count);
                return passes(count, offered);
            } catch (ArithmeticException overflow) {
                candidates++;
                return false;
            }
        }

        boolean passes(long count, long[] offered) {
            candidates++;
            return staffing(unit.template(), count, people, posts, offered, closes, supply).passes();
        }

        long largest(long hi) {
            if (hi <= 0) return 0;
            if (passes(hi)) return hi;
            return findBelow(hi - 1);
        }

        private long below(long lo, long hi) {
            if (lo > hi) return 0;
            if (hi - lo < 8) {
                for (long count = hi; count >= lo; count--) if (passes(count)) return count;
                return 0;
            }
            if (!mayPass(lo, hi)) return exclude(lo, hi);
            long mid = lo + (hi - lo) / 2;
            long high = below(mid + 1, hi);
            return high > 0 ? high : below(lo, mid);
        }

        private long exclude(long lo, long hi) {
            excludedRanges++;
            excludedQuantities += hi - lo + 1;
            return 0;
        }

        boolean mayPass(long lo, long hi) {
            hi = Math.min(hi, crew.room());
            if (lo > hi) return false;
            if (spare == null) return true;
            if (lo <= closes && closes <= hi) return true;
            RecipeChanges.CrewRange[] bands = new RecipeChanges.CrewRange[WageBand.values().length];
            java.util.Arrays.fill(bands, RecipeChanges.CrewRange.point(0));
            RecipeChanges.CrewRange[] jobs = crewRange(lo, hi);
            for (JobType job : JobType.values()) {
                int b = WageBand.of(job).ordinal();
                bands[b] = bands[b].plus(jobs[job.ordinal()]);
            }
            double lower = 0, upper = 0;
            boolean releases = false;
            for (RecipeChanges.CrewRange band : bands) {
                releases |= band.low() < -0.5;
                lower = Math.nextDown(lower + Math.max(0, band.low()));
                upper = Math.nextUp(upper + Math.max(0, band.high()));
            }
            // A release can change spares, but it cannot create a worker in this band or above.
            boolean[] cannotFill = releases ? nobodyAfterReleases : nobody;
            for (int b = 0; b < bands.length; b++) if (cannotFill[b] && bands[b].low() > 0) return false;
            if (releases) return true;
            if (hi < closes) {
                double orderShare = 0;
                for (int b = 0; b < bands.length; b++) {
                    double added = Math.max(0, bands[b].high());
                    if (added > 0) orderShare = Math.max(orderShare, added / (posts[b] + added));
                }
                double atFill = orderShare * people.fillCeiling(existing + upper, workers);
                if (!(atFill < (MIN_STAFFABLE_TO_ORDER - DRAWN_SHARE_GRID) * lower)) return true;
            }
            double drawn = arrivals ? migration.workersDrawn(upper, people, GATE_DRAW_MONTHS) : 0;
            double required = 0, available = 0;
            for (int b = bands.length - 1; b >= 0; b--) {
                required = Math.nextDown(required + Math.max(0, bands[b].low()));
                // Existing posts have already used the cascade. Only this band's new posts can
                // take its remaining spare workers. Unused arrivals may still step down.
                double wanted = Math.max(0, bands[b].high());
                available = Math.nextUp(available + Math.min(spare[b], wanted));
                // These posts can take spare workers of their own bands and no more than the whole draw.
                // A shortfall beyond the permitted share of even the largest crew excludes the whole range.
                if (required - available - drawn > (1 - MIN_STAFFABLE_TO_ORDER + DRAWN_SHARE_GRID) * upper) return false;
            }
            return true;
        }

        private RecipeChanges.CrewRange[] crewRange(long lo, long hi) {
            if (!quantityFit) return crew.range(lo, hi);
            if (fitAlternatives == null) fitAlternatives = StackCrew.openingAlternatives(game, unit);
            return StackCrew.openingRange(fitAlternatives, lo, hi);
        }
    }

    /** A finance or lender cut must pass the planner's staffing gate at the trimmed count. */
    protected BusinessInvestment.Decision staffedOrder(BusinessInvestment.Decision order) {
        BuildingsTemplate t = order.template;
        long closes = unitsAtTheFill(t);
        return order.staffedBy(this, closes > 1 && closes <= order.quantity ? closes : 0);
    }

    /**
     * The share of a building's posts the city could staff at or under which staffing() reads none: the subtraction's
     * rounding, not a worker (BA1, 2026-11-04). With every band it wants all spoken for, supply less posts left a hair, a
     * share of 1.3e-18, at today's prices and exactly nothing at the factor. A planner that keeps the template with the
     * largest share of a held order (Manufacturing.plan()) then kept a Machine Works at one price level and a Fabrication
     * Shop at the other, and the twin parted (PriceLevelCheck 8, month 23). Only the share is snapped: the bands' spares are
     * read by their sign elsewhere, and snapping them moved SlopeCheck's and LongPlaytest's cities onto other paths.
     */
    static final double SHARE_ROUNDING = 1e-12;

    /**
     * The grid a share the drawn workers filled is snapped to (GW1, 2026-11-10): where every band's chance is whole
     * (Migration.opportunity() at 1) the draw grows with the posts, so two templates whose posts only the draw fills share
     * alike but for the last bit, and the bit is the price level's. Construction keeps the held template with the larger
     * share, and DenominationCheck's twins asked for a Construction Depot in one and a Builders' Yard in the other (month
     * 123, the unskilled wage 3e-4 apart the month after). A share the spare alone filled is the ratio of counts, unsnapped.
     */
    static final double DRAWN_SHARE_GRID = 1e-9;

    /** The same test for {@code count} of these at once. */
    public Staffing staffing(BuildingsTemplate t, long count) {
        return game == null || t == null || count <= 0 ? Staffing.ANY : game.getBusinessInvestment().order(this, t, count).staffing();
    }

    /** ...for one new building already resolved (QN1): its own posts, the template it is of in the answer. */
    public Staffing staffing(NewUnit u, long count) {
        return game == null || u == null || count <= 0 ? Staffing.ANY : game.getBusinessInvestment().order(this, u, count).staffing();
    }

    /** The ordinary staffing gate on an already selected order's signed offer. */
    Staffing staffing(BusinessInvestment.OpeningOrder order) {
        if (game == null) return Staffing.ANY;
        BuildingsTemplate t = order.template();
        PopulationManager people = game.getPopulationManager();
        double[] posts = staffingPosts(people, t, true, false);
        try {
            return staffing(t, order.count(), people, posts, order.crew(), unitsAtTheFill(t), null);
        } catch (ArithmeticException overflow) {
            return Staffing.OVERFLOW;
        }
    }

    /**
     * The same test for {@code count} of these of which the ones on site are among them (BA1, 2026-11-05): their own posts
     * are what is asked, so they are not also spoken for (THE POSTS OF ITS OWN SITES ARE SPOKEN FOR, which counts every
     * other building of the sector on site). BuildingManager.goesFirst() asks it of the builders' depots on site and the
     * one more: asked as staffing(), each depot on site was counted twice, taken and wanted, its share read nothing (0.00
     * in months 8 to 10 of FoundingYardCheck's village, 0.46 to 0.76 before BA1), the builders-first rule stayed off and
     * the village's depot opened in month 49 against main's 22.
     */
    public Staffing staffingWithOwnSites(BuildingsTemplate t, long count) {
        return staffing(newUnit(t), count, true, true);
    }

    /**
     * The same test with the builders' laid-off crews counted spare (LD1): as
     * staffing(t, count) is asked, without the posts
     * BuildingManager.getPostsWithheld() adds. WantedPosts asks it of a refusal:
     * a building the test passes once the crews are free was held for the crews
     * (XS1's trap, IC1's), not for want of workers a higher wage would bring, so
     * it is no ask on the wage. Since IC1 an idle builder's crews are already
     * spare in staffing() (AN IDLE BUILDER'S CREWS ARE SPARE), so a hold this
     * test passes is one a working builder's crews, or another sector's
     * withheld posts, caused.
     */
    public Staffing staffingWithCrewsSpare(BuildingsTemplate t, long count) {
        return staffing(NewUnit.of(game, t, Math.max(1, count)), count, false, false);
    }

    /** One new building of `t` as it would open now (QN1, NewUnit.of()): what this sector's estimates and gates read of it. */
    protected NewUnit newUnit(BuildingsTemplate t) { return NewUnit.of(game, t, 1); }

    private Staffing staffing(NewUnit u, long count, boolean crewsSpokenFor, boolean ownSitesInCount) {
        BuildingsTemplate t = u == null ? null : u.template();
        if (t == null || game == null || count <= 0) return Staffing.ANY;
        PopulationManager people = game.getPopulationManager();
        double[] posts = staffingPosts(people, t, crewsSpokenFor, ownSitesInCount);
        try {
            long[] crew = ownSitesInCount ? StackCrew.withOwnSites(game, u, count) : StackCrew.opening(game, u, count);
            return staffing(t, count, people, posts, crew, unitsAtTheFill(t), null);
        } catch (ArithmeticException overflow) {
            return Staffing.OVERFLOW;
        }
    }

    private double[] staffingPosts(PopulationManager people, BuildingsTemplate t, boolean crewsSpokenFor,
                                   boolean ownSitesInCount) {
        double[] posts  = people.staffablePostsByBand();
        if (posts == null) return null;
        // ...every post, the laid-off posts included (0.7.17), but an idle
        // builder's (IC1, above): the people laid off for want of work go back
        // to those posts when the work comes, so they are not spare for a new
        // building. See BuildingManager.getPostsWithheld().
        BuildingManager bm = game.getBuildingManager();
        if (crewsSpokenFor && bm != null) {
            JobType[] jobs = JobType.values();
            long[] withheldByJob = new long[jobs.length];
            if (bm.getPostsWithheld(jobs, withheldByJob) > 0) {
                posts = posts.clone();
                ham.citybuildersim.sectors.Construction builders = game.getSectors() != null ? game.getSectors().construction() : null;
                String idleBuilders = builders != null && builders.isIdleAtCoreCrew() ? builders.key() : null;
                for (JobType job : jobs) {
                    long withheld = withheldByJob[job.ordinal()];
                    if (idleBuilders != null) withheld -= bm.getPostsWithheld(idleBuilders, job);
                    posts[WageBand.of(job).ordinal()] += withheld;
                }
            }
        }
        /*
         * THE POSTS OF ITS OWN SITES AND FITTINGS ARE SPOKEN FOR (BA1, SCH1). With one order on
         * site at a time a sector asked for workers for a building when
         * nothing of its own was waiting for the same workers; with no cap on
         * orders (BusinessInvestment, EVERY BUSINESS MAY BUILD AHEAD) it may
         * have a plant on site and ask for a second, and the second must not
         * be staffed from the spare workers the first is already counting on.
         * So the posts of this sector's own buildings under construction are
         * added to the posts the city offers, band by band, before the
         * supply is read: fittings and construction both change the posts when the builders
         * reach them, and the workers they need are not spare. Nothing on
         * site, nothing added.
         */
        if (bm != null && (bm.getUnderConstructionBySector(key()) > 0 || !game.getFittings().isEmpty())) {
            double[] withSites = posts.clone();
            // ...less t's own on site where they are among the count asked (staffingWithOwnSites()).
            double[] sitePosts = bm.siteJobArray(key(), ownSitesInCount ? t : null);
            for (JobType job : JobType.values()) {
                withSites[WageBand.of(job).ordinal()] += sitePosts[job.ordinal()];
            }
            for (int i = 0; i < withSites.length; i++) withSites[i] = Math.max(0, withSites[i]);
            posts = withSites;
        }
        return posts;
    }

    private Staffing staffing(BuildingsTemplate t, long count, PopulationManager people, double[] posts, long[] crew,
                              long closes, double[] baseSupply) {
        if (posts == null) return Staffing.ANY;
        double[] wanted = new double[WageBand.values().length];
        for (JobType job : JobType.values()) wanted[WageBand.of(job).ordinal()] += crew[job.ordinal()];
        double total = 0;
        boolean released = false;
        for (int b = 0; b < wanted.length; b++) {
            if (wanted[b] < 0) {
                if (!released) posts = posts.clone();
                released = true;
                posts[b] = Math.max(0, posts[b] + wanted[b]);
                wanted[b] = 0;
            }
            total += wanted[b];
        }
        if (total <= 0) return Staffing.ANY;
        double[] supply = released || baseSupply == null ? people.supplyByBand(posts) : baseSupply;
        if (supply == null) return Staffing.ANY;

        int bands = WageBand.values().length;
        double[] own = people.workforceByBand();
        double[] spare = new double[bands], above = new double[bands];
        boolean[] comeFor = new boolean[bands];
        Migration migration = game.getMigration();
        double fillableNow = 0, higher = 0;
        for (int b = bands - 1; b >= 0; b--) {
            WageBand band = WageBand.values()[b];
            spare[b] = supply[b] - posts[b];
            above[b] = higher;
            higher += Math.max(0, own[b]);
            comeFor[b] = migration != null ? migration.admits(band) : band.arrivalCeiling() > 0;
            if (wanted[b] > 0) fillableNow += Math.min(wanted[b], Math.max(0, spare[b]));
        }
        // THE GATE COUNTS THE DRAW (GW1): beside the spare workers, those migration would bring for this order's posts within
        // GATE_DRAW_MONTHS of its opening, each band's drawn workers taking its own posts first and what is left of them stepping
        // down to the bands below. The year's mix is passed in: Migration's own is pushed only at the month's migration step.
        double[] drawn = new double[bands];
        if (migration != null) {
            drawn = migration.drawFor(wanted, game.getLabourMarket(), people, GATE_DRAW_MONTHS,
                    game.foundedUnfitted() ? ArrivalMix.at(game.getMonth()) : null);
        }
        double fillable = 0, carry = 0, fromDrawn = 0;
        for (int b = bands - 1; b >= 0; b--) {
            double fromSpare = Math.min(wanted[b], Math.max(0, spare[b]));
            carry += drawn[b];
            double fromDraw = Math.max(0, Math.min(wanted[b] - fromSpare, carry));
            carry -= fromDraw;
            fromDrawn += fromDraw;
            fillable += fromSpare + fromDraw;
        }
        // The lowest band nobody can fill is the one named: it is the one the fill runs out of first.
        // ...a share the draw filled part of on DRAWN_SHARE_GRID, so a tie is a tie at every price level...
        // ...and a share within rounding of nothing is nothing (SHARE_ROUNDING).
        double share = fillable / total;
        if (fromDrawn > 0) share = Math.round(share / DRAWN_SHARE_GRID) * DRAWN_SHARE_GRID;
        // ...or, for an order of a building the town goes without no larger than its gap (HG1, unitsAtTheFill()), the share
        // the city's fill would staff it at, or the share of its job that staffing would do (ASH3, jobShareAtTheFill()).
        if (count <= closes) {
            double atTheFill = shareAtTheFill(people, posts, wanted, total);
            share = Math.max(share, Math.max(atTheFill, jobShareAtTheFill(t, Math.max(1, count), atTheFill)));
        }
        if (share <= SHARE_ROUNDING) share = 0;
        double shareNow = fillableNow / total;
        if (shareNow <= SHARE_ROUNDING) shareNow = 0;
        return new Staffing(share, shareNow, wanted, spare, above, comeFor, drawn, this, t, Math.max(1, count));
    }

    /**
     * What the staffed posts cost this month: each job type's wage for the
     * posts of that type actually filled. Staffing, not sickness - the sick
     * are paid: a post is filled whether or not the one in it is off sick this
     * month, and sickness cuts OUTPUT (the health ratio in getOperatingRate()),
     * never this.
     *
     * JOB TYPE BY JOB TYPE since 0.7.17 (Jerus: "businesses pay each job
     * type's wage for the jobs actually filled, which is what households
     * receive"). It was the whole schedule times the sector's AVERAGE fill,
     * which charged an empty post at the average of the posts beside it: a
     * depot whose unskilled posts were 8.5% filled and its skilled ones full
     * paid the dearest wage in the city on posts nobody held. The households
     * are paid per type (PopulationManager.getStaffedWagePerType()), so the
     * difference left the sectors as payroll and reached nobody - $1,273M a
     * month in Jerus's year-149 city, Construction's $269M of it. Measured by
     * the tracer (the project's trace0714 notes); LabourCheck now asserts
     * that every employer's bill is what its workers are paid.
     */
    public double getPayroll() {
        double total = 0;
        for (double tier : getStaffedPayrollPerType()) total += tier;
        return total;
    }

    /**
     * The same bill with every post it offers filled - what the unfilled
     * posts would cost as well, for the operations page's note (0.7.17); the
     * builders' laid-off posts are not offered and not in it. Not the
     * payroll: nobody is paid for a post nobody holds.
     */
    public double getPayrollAtFullStaffing() {
        double total = 0;
        for (double tier : wages) total += tier;
        return total;
    }

    /*
     * NO SECTOR PAYS LESS THAN ITS FILLED POSTS (0.7.17). There was a
     * payrollScale() here, which only the builders overrode: an idle builder
     * kept every post filled and paid a quarter of its wages. Once the
     * payroll became what the workers receive, that quarter was what they
     * were paid, and Jerus chose instead that the builders lay the idle
     * crews off (sectors.Construction, THE CREWS THE WORK NEEDS). A post a
     * sector does not want is a post it does not offer; every post it
     * offers and fills it pays in full.
     */

    /**
     * The staffed payroll by tier, for the banded wage tax: each tier's wage
     * bill at that tier's own fill (0.7.17 - it was the average fill, see
     * getPayroll()).
     */
    public double[] getStaffedPayrollPerType() {
        double[] out = new double[wages.length];
        for (int i = 0; i < wages.length; i++) out[i] = wages[i] * fill[i];
        return out;
    }

    public double getAverageFill() { return averageFill; }

    /**
     * The posts its buildings offer, as the month's wage pass last counted
     * them (0.7.4, for the sector list): the total the "Staffed" share on the
     * operations page is a share of.
     */
    public long getPostsOffered() {
        long total = 0;
        for (long posts : jobs) total += posts;
        return total;
    }

    /**
     * ...per job type: its buildings' posts (postsPerTier()) less any it has
     * laid off this month - only the builders do (0.7.17; sectors
     * .Construction, THE CREWS THE WORK NEEDS). The posts the payroll is
     * struck on.
     */
    public long[] postsOfferedPerTier() { return jobs.clone(); }

    /**
     * The posts filled - its workers (0.7.4, for the sector list): the posts
     * at the operations page's "Staffed" share, getAverageFill(), which is
     * the filled posts over the posts, so the two cannot disagree. None with
     * no posts, where the share reads 1.
     */
    public double getWorkers() {
        return getPostsOffered() * averageFill;
    }

    /* ===================================================================
       UTILISATION

       FIVE throttles that multiply: a gridlocked city in a brownout is worse
       off than either alone. Sickness cuts output only and never payroll -
       the staff are on the books whether they came in or not (see Health).

       FOUR OF THEM ARRIVE AND ONE IS BOUGHT. Energy, water, road and health
       are handed to a sector by the city around it; the fifth is its freight:
       its own vans for its goods, Freight's trucks for its bulk, whichever
       binds (FR2), and it is the only one a business can do something about
       with its own money. See THE FLEET below.
       =================================================================== */

    protected double energyRatio = 1, waterRatio = 1, roadRatio = 1, healthRatio = 1;
    protected double electricity, water;
    /** The draw a unit's cost is struck on, and what it was before the steam share took its part off (setElectricityAtRun(), PL1). */
    private double electricityAtRun, electricityAtRunBeforeSteam;
    protected double pricePerWatt, pricePerWaterUnit;
    /** The struck book's other two prices a kW a month (PW1, the merit order): Heavy Industry and Mining (the energy and the long wires), and what a works' surplus is paid. */
    protected double pricePerWattIndustry, pricePerWattWorks;
    /** The share, 0..1, of its billed draw that its Heavy Industry and Mining buildings take: billed at the industry price, the rest at the commerce price. Set by EconomyManager with the draw. */
    protected double highVoltageShare;
    /** The struck book's season, the month's load over the year's mean (PW1-R): the bill is the kWh served, draw x ratio x season x the price a kW a month. Set by EconomyManager with the prices; 1 until a book is struck. */
    protected double powerSeason = 1;

    public void setEnergyRatio(double r)  { energyRatio = r; }
    public void setWaterRatio(double r)   { waterRatio = r; }
    public void setRoadRatio(double r)    { roadRatio = r; }
    public void setHealthRatio(double r)  { healthRatio = r; }
    /** One price for all three (a fixture's, and the founding tariff): commerce, industry and the works' surplus. */
    public void setPricePerWatt(double p)       { pricePerWatt = pricePerWattIndustry = pricePerWattWorks = p; }
    /** The struck book's three prices a kW a month: commerce and light industry, Heavy Industry and Mining, and what a works' surplus is paid. */
    public void setPowerPrices(double commerce, double industry, double works) {
        pricePerWatt = commerce; pricePerWattIndustry = industry; pricePerWattWorks = works;
    }
    public void setPowerSeason(double season) { powerSeason = Double.isFinite(season) ? Math.max(0, season) : 1; }
    public double getPowerSeason() { return powerSeason; }
    public void setHighVoltageShare(double share) { highVoltageShare = Double.isNaN(share) ? 0 : Math.max(0, Math.min(1, share)); }
    public double getHighVoltageShare() { return highVoltageShare; }
    /** What a planner values a building's power draw at: the industry price for a high-voltage class, the commerce price for the rest. */
    public double powerPriceFor(BuildingsTemplate t) {
        return BuildingsTemplate.isHighVoltage(t) ? pricePerWattIndustry : pricePerWatt;
    }
    /** What its works' surplus is paid: the struck book's price of a kW the works sold the grid (Sector.getPowerSoldValue()). */
    public double worksTariff() {
        return pricePerWattWorks;
    }
    public void setPricePerWaterUnit(double p)  { pricePerWaterUnit = p; }
    /** Its draw, off its own buildings at the activity the month settled (PL1). Set by EconomyManager each month; the draw its line is costed at is the same one until setElectricityAtRun(). */
    public void setElectricityConsumption(double kw)  {
        electricityBeforeSteam = kw;
        electricity = EquipmentForms.gridDraw(kw, steamShare);
        setElectricityAtRun(kw);
    }

    /** What its buildings would draw at the run a unit is costed at, no order cutting it (PL1, THE POWER IT DRAWS FOLLOWS WHAT IT DOES): set by EconomyManager beside the draw. */
    public void setElectricityAtRun(double kw) {
        electricityAtRunBeforeSteam = kw;
        electricityAtRun = EquipmentForms.gridDraw(kw, steamShare);
    }
    public void setWaterConsumption(double units)     { water = units; }

    public double getEnergyRatio()  { return energyRatio; }
    public double getWaterRatio()   { return waterRatio; }
    public double getRoadRatio()    { return roadRatio; }
    public double getHealthRatio()  { return healthRatio; }

    /** How many of its buildings stand, finished (0.7.30): none is "no plant standing" on its pages, not a rate. */
    public long buildingsStanding() {
        return buildings == null ? 0 : Math.round(buildings.totalBySector(key, t -> 1));
    }

    /** ...and how many are on site, for anyone's order (0.7.30). */
    public long buildingsOnSite() {
        return buildings == null ? 0 : buildings.getUnderConstructionBySector(key);
    }

    /** How much of nameplate actually runs: staffing times the five ratios, the fifth being its freight (getFreightRatio()). */
    public double getOperatingRate() {
        return rateOf(averageFill, roadRatio, getFreightRatio());
    }

    /** The operating rate at a staffing, a roads' ratio and a freight ratio, with the sector's power, water and the city's health: getOperatingRate()'s product, and firstPlantRate()'s. */
    private double rateOf(double staffing, double roads, double freight) {
        return staffing * getPowerRatio() * waterRatio * roads * healthRatio * freight;
    }

    /* -----------------------------------------------------------------------
       A FIRST PLANT IS WEIGHED AT THE RATE IT WILL RUN AT (OE1, 2026-11-20)

       A sector with no posts reads a staffing of 1 (updateWages()), and no
       traffic, vans or bulk of its own, so its getOperatingRate() is the
       city's health and power alone, and BusinessInvestment.operatingRateOf()
       weighed every first plant at it, "a plant that does not exist runs at
       nameplate on paper". BankCheck 19's young town ordered a Lime Kiln
       weighed at 0.97 that ran at 0.52-0.61 (staff 0.80-0.89 x health 0.86 x
       freight 0.68-0.80), sold six months open for the bank's largest
       write-off (DQ1's notes, section 7); on 0.9.162 its Fabrication Works
       was weighed at 0.92 and opened at 0.75, its Vehicle Works at 0.89 and
       opened at 0.41. A first plant is now weighed at what the month reads
       for it: the same staffing and five ratios, each read for its own posts,
       traffic and legs.
       ----------------------------------------------------------------------- */

    /**
     * The operating rate an order weighs one more building of `u` at (OE1):
     * the sector's own, getOperatingRate(), while it runs anything; with
     * nothing running (runsNothing()), the rate the building would run at
     * as the first of its sector, firstPlantRate(). Either through
     * BusinessInvestment.operatingRateOf(); the sector's own for no unit.
     */
    public double plannedRate(NewUnit u) {
        return plannedRate(u, getOperatingRate());
    }

    /** ...with the sector's own rate as the reader takes it: the refiners' planner weighs theirs without the run (Refining.plantRate()). */
    public double plannedRate(NewUnit u, double running) {
        return BusinessInvestment.operatingRateOf(u != null && runsNothing() ? firstPlantRate(u) : running);
    }

    /**
     * What one building of `u` would run at as the first of its sector:
     * getOperatingRate()'s product (rateOf()), its staffing and its roads
     * read for the building, the city's fill over its own posts (fillOf())
     * and the roads' throughput for its own traffic (the month's read,
     * InfrastructureManager.throughputFor()), with the sector's power and
     * water and the city's health as they stand, and its freight
     * (firstPlantFreight()).
     */
    public double firstPlantRate(NewUnit u) {
        double crewFill = 1;
        if (!weighStaffed) {
            long[] posts = u.quote() == null ? StackCrew.opening(game, u, 1) : u.quote().crew();
            crewFill = fillOf(posts, Math.min(posts.length, fill.length));
        }
        return rateOf(crewFill, roadsFor(u.template()), firstPlantFreight(u));
    }

    /** Set only inside staffed(): a first plant's staffing read whole. */
    private boolean weighStaffed;

    /**
     * `estimate` read with a first plant weighed staffed (OE1): its staffing
     * read whole, the other five ratios as firstPlantRate() reads them. The
     * staffing hold's margin (Game.noteStaffingHold()) is what a raise that
     * staffs the building is worth, so the building it weighs has the hands
     * the raise is for; read at the fill of the bands it is short in, a
     * first plant short of a band never carried its interest and never
     * asked (WantedPostsCheck 3). A sector that runs anything reads its own
     * rate either way.
     */
    public double staffed(java.util.function.DoubleSupplier estimate) {
        boolean was = weighStaffed;
        weighStaffed = true;
        try {
            return estimate.getAsDouble();
        } finally {
            weighStaffed = was;
        }
    }

    /** The roads' ratio for one building of `t`'s traffic: what EconomyManager.setRoadRatio() reads for a sector's own buildings, here for this one; the sector's ratio with no roads to ask. */
    private double roadsFor(BuildingsTemplate t) {
        InfrastructureManager roads = game == null ? null : game.getInfrastructureManager();
        if (roads == null || t == null) return roadRatio;
        double[] mix = new double[Traffic.values().length];
        for (Traffic stream : Traffic.values()) mix[stream.ordinal()] = t.loadOf(stream);
        return roads.throughputFor(mix);
    }

    /**
     * The share of the plant its power lets run (R1d, R0c star 8): the grid's ratio on the electric share, and the steam share whole, since a
     * boiler burning its own coal does not wait on the grid. getEnergyRatio() with no steam, to the bit.
     */
    public double getPowerRatio() {
        return steamShare > 0 ? steamShare + (1 - steamShare) * energyRatio : energyRatio;
    }

    /** The share of the plant on the grid, 1 - getSteamShare(): what a point more of the grid's ratio adds to getPowerRatio() (R1d; WorksValue's power). */
    public double getElectricShare() { return steamShare > 0 ? 1 - steamShare : 1; }

    /**
     * What the plant's value added would be at a whole grid, per point of the grid's ratio (R1d): value added over the power ratio, times the
     * electric share; valueAdded / getEnergyRatio() with no steam, to the bit. 0 when the plant runs on no power at all.
     */
    public double perPointOfGrid(double valueAdded) {
        double power = getPowerRatio();
        if (!(power > 0)) return 0;
        return steamShare > 0 ? valueAdded * (1 - steamShare) / power : valueAdded / power;
    }

    /** Charged for what was DELIVERED, not asked for - the utility books the same slice - and on the kWh the season served it, not the year's mean (PW1-R). */
    public double getElectricityCost() {
        return electricityCostOf(electricity, highVoltageShare);
    }

    /** What a month's power costs at the run a unit is costed at (PL1; setElectricityAtRun()): getElectricityCost(), to the bit, where the month ran all it could. */
    public double getElectricityCostAtRun() {
        return electricityCostOf(electricityAtRun, highVoltageShare);
    }

    /** A draw's bill at the month's ratio, season and prices, a share of it at the industry price. */
    private double electricityCostOf(double kw, double hvShare) {
        double served = kw * energyRatio * powerSeason;
        if (hvShare <= 0) return served * pricePerWatt;
        if (hvShare >= 1) return served * pricePerWattIndustry;
        return served * (pricePerWatt * (1 - hvShare) + pricePerWattIndustry * hvShare);
    }
    public double getWaterCost()       { return water * waterRatio * pricePerWaterUnit; }

    /* -------------------------------------------------------------------
       THE POWER ITS WORKS MAKE THEMSELVES (0.7.112, batch I2; runs/spec-
       materials.md 2.8, the study's 1.6)

       A building may make power (BuildingsTemplate.getGen()). Each buys from
       the grid only what it draws past what it makes, and sells the grid
       what it makes past its draw. So the draw EconomyManager sets each month
       (setElectricityConsumption()) is the buildings' net draws since 0.7.112
       - every building's whole draw, to the bit, while none makes power -
       and beside it the surplus (setPowerSurplus()), which the strike sells
       the city's utility at the tariff, undimmed by a brownout: the works
       made it (Statement.powerSold). The utility pays it out of its own
       takings (UtilitiesHandler, the power it buys from the works), so the
       money goes pool to pool, the treasury's to the sector's, in the
       month's window.
       ------------------------------------------------------------------- */

    /** kW its buildings make past their own draws, at the activity the month settled (PL1) - what it sells the grid. Set by EconomyManager with the draw. */
    protected double powerSurplus;

    public void setPowerSurplus(double kw) { powerSurplus = Double.isFinite(kw) ? Math.max(0, kw) : 0; }

    /** kW its buildings make past their own draws (0 for every sector until a works makes power). */
    public double getPowerSurplus() { return powerSurplus; }

    /** What the surplus sells for a month, at the works' price (the struck book's): nothing with none. */
    public double getPowerSoldValue() { return powerSurplus > 0 ? powerSurplus * pricePerWattWorks : 0; }

    /* ===== THE STEAM FORM (R0c, 2026-11-05; research-1900 section 4, [P2.26], [P2.27])
     *
     * A 1900 factory turned its shafts with a steam engine burning coal on site, not with
     * power drawn from a grid. Any sector can be given the form: a share of what it draws,
     * 0..1, that it makes itself (setSteamShare()). At 0, the default and every played
     * city in R0c, nothing in this block runs and the month is today's, to the bit.
     *
     * At share s: its grid draw is (1 - s) of what EconomyManager.setElectricityConsumption()
     * gives it (already net of any power its own works make), so its power bill falls with
     * it; the city's own demand falls by the same draw (ServicesManager.gridDraw(), so the
     * grid is not sized and rationed for power nobody draws); and its THERMAL_COAL need
     * a month rises by the coal the engine burns for the power it would have drawn
     * (getSteamCoalAtCapacity()), bought through the ordinary input path, from the city's
     * mines or the dock (Markets.clear()).
     *
     * WHY A SHARE: research-1900 section 3 says electric drive spread "when it paid", and
     * nothing in the game needs to schedule that; R1 fits it from each building's recipe and
     * sets the share, so the form is built here and off. Only a harness sets it in R0c, and
     * it is not saved (nothing sets it in a played city yet).
     * =================================================================== */

    /** Coal a 1900 factory's steam engine burned for a kWh at the shaft: 1.8 kg (research-1900 section 4, [P2.26], [P2.27], est.). */
    public static final double STEAM_COAL_KG_A_KWH = 1.8;

    /** The share of its draw it turns with steam on site (the steam form): 0 until a harness or R1 sets it; not saved. */
    private double steamShare;

    /** The draw EconomyManager gave it last, before the steam share took its part off: electricity is this when no share is set. */
    private double electricityBeforeSteam;

    /** Sets the steam share, clamped to [0, 1] (not a number reads 0); above 0 it registers THERMAL_COAL as an input, once, and the grid draw it is billed on follows at once. */
    public void setSteamShare(double s) {
        double was = steamShare;
        steamShare = Double.isFinite(s) ? Math.min(1, Math.max(0, s)) : 0;
        if (steamShare > 0) uses(Good.THERMAL_COAL);
        if (was > 0 || steamShare > 0) {
            electricity = EquipmentForms.gridDraw(electricityBeforeSteam, steamShare);
            electricityAtRun = EquipmentForms.gridDraw(electricityAtRunBeforeSteam, steamShare);
        }
    }

    public double getSteamShare() { return steamShare; }

    /**
     * The tonnes of THERMAL_COAL its steam engines burn a month at nameplate: the steam share of what its buildings draw
     * (the units of electricity, HydroSites.KWH_PER_UNIT kWh a month each) in kWh, at STEAM_COAL_KG_A_KWH, in tonnes. 0 with
     * no share set.
     */
    public double getSteamCoalAtCapacity() {
        return steamShare > 0 ? steamCoal(null) : 0;
    }

    /** The steam coal of its buildings, each at the share its inputs are ordered for when `order` says (THE ORDER), else at nameplate. */
    private double steamCoal(java.util.function.ToDoubleFunction<BuildingsTemplate> order) {
        if (buildings == null) return 0;
        return buildings.totalBySector(key, t -> {
            if (!BuildingsTemplate.isBilledForUtilities(t)) return 0;
            double coal = EquipmentForms.steamCoal(t.powerBought(), steamShare);
            return order == null ? coal : coal * order.applyAsDouble(t);
        });
    }

    /**
     * Units of an input a form of the sector (the steam engines' coal here; the farm's horses' feed in sectors.Agriculture) uses past what its
     * buildings use, a month at nameplate - or, when `ordered`, what the month orders for (THE ORDER). 0 unless a share is set, which is every
     * sector's month in R0c but a harness's.
     */
    protected double formInput(Good g, boolean ordered) {
        if (g != Good.THERMAL_COAL || !(steamShare > 0)) return 0;
        return steamCoal(ordered ? this::buildingOrder : null);
    }

    /* ===== THE POWER IT DRAWS FOLLOWS WHAT IT DOES (PL1, 2026-11-30; PowerDraw)
     *
     * Each building's draw is its standing share and the rest in proportion to its activity (BuildingsTemplate.powerBought(activity)). The
     * activity is settled once a month (settleActivity()), in the market pass after every good is made and while the month's orders still
     * stand (Markets.clearMonth()), and held: the sector's draw and the one its bill is struck on (EconomyManager.setElectricityConsumption()),
     * the grid's load, the water works' and the draw invoiced (ServicesManager) all read the one held figure, so the bill is the load's.
     *
     *   - A works that makes a traded good: what the month made of it over its nameplate - its staffing, water, roads, health and freight
     *     (rateLessPower()), what its ground gave of the ask (runLimit()) and the share of its inputs it ordered (runCut()).
     *   - A building with no such output: its staffing, the posts filled over all its posts (staffingOf()) - a shop, a kitchen, a builders'
     *     yard, a depot, a laboratory; whole where it has no posts either.
     *
     * THE POWER RATIO IS NOT IN IT: it is what the works ask the grid for, and the ratio is what the grid gave them. With it in, a brownout
     * would lower the load it is struck on and hide itself, and the bill - the draw times the ratio - would be discounted twice. Nor is what the
     * ratio does to the rest of it: a works that makes for a home demand under its nameplate, or on a feed short of it, made as much at half its
     * power and all of it was a whole month's part, so it would ask for more the less it was given. In a brownout the order and the limit are
     * read as they are with the power whole (withWholePower()). What a works' own furnaces and ovens generate is the other way about: it comes
     * out of what was made, and a brownout cuts that. So beside the activity its run is settled, what the month made of its nameplate with the
     * ratio in (powerRun()), and its generation, what it nets off its draw and what it sells are the run's.
     *
     * Beside it, what a forecast plans for (plannedActivity()): the same with no order cut, so a plant built ahead counts a works the month's
     * prices idled as the running works it may be again, and one that has no hands, or no ground, as idle. It is also the run a unit is costed
     * at (getElectricityCostAtRun()): the bill of a month the works stood idle, over a full month's output, would make the next unit look
     * nearly free, and the works start and stop by turns.
     *
     * A building with no figure - built since the month settled, or in a save from before PL1 - draws whole. Both cross a save (SectorState).
     * =================================================================== */

    /** The activity each template's draw was settled at, by its id; none reads 1. */
    private final Map<Integer, Double> powerActivity = new HashMap<>();

    /** ...and the activity a forecast plans for. */
    private final Map<Integer, Double> powerPlanned = new HashMap<>();

    /** ...and the activity its own generation ran at: what the month made, the power's ratio in it. Kept where a brownout held it under the activity. */
    private final Map<Integer, Double> powerRun = new HashMap<>();

    /** The activity, 0 to 1, a building's draw is at until the next month settles it: 1 for one that has none settled. */
    public double powerActivity(BuildingsTemplate t) {
        return t == null ? 1 : powerActivity.getOrDefault(t.getId(), 1.0);
    }

    /** ...and the activity a forecast plans for it (THE POWER IT DRAWS FOLLOWS WHAT IT DOES): never under what it was settled at. */
    public double plannedActivity(BuildingsTemplate t) {
        return t == null ? 1 : powerPlanned.getOrDefault(t.getId(), 1.0);
    }

    /** The activity a building's own generation ran at (THE POWER IT DRAWS FOLLOWS WHAT IT DOES): its activity, less what a brownout cut of its run. */
    public double powerRun(BuildingsTemplate t) {
        return t == null ? 1 : powerRun.getOrDefault(t.getId(), powerActivity(t));
    }

    /**
     * The share of a building's own draw the year lets it draw, 0 to 1: 1 here, and for a home in a city founded the 1900 way the year's
     * (RealEstate.drawScale(), PW8). The one seam every reader of a home's draw takes, powerBought() and plannedPowerBought() and the
     * readers of its draw at full (the carry's power, the market's bill, the unbilled homes' load); a home proposed, pending or being
     * built takes the year's at the month it will stand (NewUnit.drawIn(), RealEstate.drawScaleAt()): the grid's, the wires' and the
     * works' forecasts and the build card.
     */
    public double drawScale(BuildingsTemplate t) {
        return 1;
    }

    /** kW one of its buildings buys from the grid at its settled activity, past what it made itself, at the year's draw (drawScale()). */
    public double powerBought(BuildingsTemplate t) {
        return t.powerBought(powerActivity(t), powerRun(t)) * drawScale(t);
    }

    /** kW one of its buildings sells the grid: what it made itself past its draw at its settled activity. */
    public double powerSold(BuildingsTemplate t) {
        return t.powerSold(powerActivity(t), powerRun(t));
    }

    /** kW one of its buildings buys from the grid at the activity a forecast plans for, at the year's draw (drawScale()). */
    public double plannedPowerBought(BuildingsTemplate t) {
        return t.powerBought(plannedActivity(t)) * drawScale(t);
    }

    /** A settled activity as a save carries it, by the template's id as text, in the ids' order. */
    private static Map<String, Double> activityToSave(Map<Integer, Double> from) {
        Map<String, Double> out = new LinkedHashMap<>();
        for (Map.Entry<Integer, Double> e : new java.util.TreeMap<>(from).entrySet()) out.put(String.valueOf(e.getKey()), e.getValue());
        return out;
    }

    /** ...and read back: a line that is not a template's id or not a number is dropped, and its building draws whole. */
    private static void activityFromSave(Map<String, Double> from, Map<Integer, Double> to) {
        to.clear();
        if (from == null) return;
        for (Map.Entry<String, Double> e : from.entrySet()) {
            if (e.getValue() == null || !Double.isFinite(e.getValue())) continue;
            try {
                to.put(Integer.valueOf(e.getKey()), PowerDraw.activity(e.getValue()));
            } catch (NumberFormatException notAnId) {
                // a hand-edited save's line: no building of that name
            }
        }
    }

    /** Settles the month's activity for every building of it that stands: called once, after every good is made and before the orders end (Markets.clearMonth()). */
    public void settleActivity() {
        forgetActivity();
        if (buildings == null) return;
        double rate = rateLessPower(), power = PowerDraw.activity(getPowerRatio());
        for (BuildingsTemplate t : buildings.getTemplatesBySector(key)) {
            if (buildings.getQuantity(t.getId()) <= 0) continue;
            double planned, asked, run;
            if (runsALine(t)) {
                double limit = runLimit(t), cut = runCut(t);
                planned = PowerDraw.activity(rate * limit);
                asked = Math.min(PowerDraw.activity(rate * limit * cut), planned);
                run = asked * power;
                if (power < 1) {
                    limit = withWholePower(() -> runLimit(t));
                    cut = withWholePower(() -> runCut(t));
                    asked = PowerDraw.activity(rate * limit * cut);
                    planned = Math.max(asked, PowerDraw.activity(rate * limit));
                }
            } else {
                planned = asked = PowerDraw.activity(staffingOf(t));
                run = asked * power;
            }
            powerActivity.put(t.getId(), asked);
            powerPlanned.put(t.getId(), planned);
            if (t.getGen() > 0 && run != asked) powerRun.put(t.getId(), run);
        }
    }

    /** Whether the sector is being read as it would be with its power whole (withWholePower()). */
    private boolean wholePower;

    /** ...for a sector that keeps a feed of its own: its ground (ExtractionSector), its old copper, its crude. */
    protected final boolean readWhole() { return wholePower; }

    /** Whether the month's power is short, so what it would be with it whole is kept beside what it is. */
    protected final boolean powerShort() { return PowerDraw.activity(getPowerRatio()) < 1; }

    /**
     * What a figure of the sector's would be this month with its power whole (THE POWER IT DRAWS FOLLOWS WHAT IT DOES): its ratio 1, its
     * order the one planned at that (planOrders()), and its feed and its ground what there was before the month took any (wouldCome()).
     */
    protected final double withWholePower(java.util.function.DoubleSupplier figure) {
        double held = energyRatio;
        boolean was = wholePower;
        wholePower = true;
        energyRatio = 1;
        try {
            return figure.getAsDouble();
        } finally {
            energyRatio = held;
            wholePower = was;
        }
    }

    /** Forgets what was settled: every building draws whole until the next month settles it (a new city's, and a harness's). */
    public void forgetActivity() {
        powerActivity.clear();
        powerPlanned.clear();
        powerRun.clear();
    }

    /** Whether a building's activity is what it makes and not its staffing: one that makes a traded good. A sector whose buildings make a good together says so of the rest. */
    protected boolean runsALine(BuildingsTemplate t) {
        for (Map.Entry<Good, Double> e : t.goodsMade().entrySet()) {
            if (e.getValue() > 0 && e.getKey().traded()) return true;
        }
        return false;
    }

    /** The operating rate with the power's ratio left out (THE POWER IT DRAWS FOLLOWS WHAT IT DOES): staffing, water, roads, health and freight. */
    protected double rateLessPower() {
        return averageFill * waterRatio * roadRatio * healthRatio * getFreightRatio();
    }

    /** What its ground or its feed let a building make of its run this month: groundShare(), and of a flow good the share of the ask that came. */
    protected double runLimit(BuildingsTemplate t) {
        return Math.min(groundShare(t), flowShare(t));
    }

    /** What the month's order left of a building's run: the share of its nameplate its inputs were ordered for, which the month made (THE ORDER). */
    protected double runCut(BuildingsTemplate t) {
        return buildingOrder(t);
    }

    /** The share of a flow good's ask its ground or its feed gave this month, where it was short (produceFlow()); emptied as the next month's orders are planned, never saved. */
    private final Map<Good, Double> flowShares = new EnumMap<>(Good.class);

    /** ...and the share of the ask it would have made with its power whole that the same ground or feed would have given, as it stood before the month took any: empty in a month its power was. */
    private final Map<Good, Double> wholeFlowShares = new EnumMap<>(Good.class);

    /** Keeps what came of a flow good's ask (produceFlow(), and a sector that makes its own): only a shortfall is kept. */
    protected final void noteFlow(Good g, double asked, double came) {
        if (asked > 0 && came < asked) flowShares.put(g, Math.max(0, came / asked));
        else flowShares.remove(g);
    }

    /** ...and what would have come of the ask with the power whole (produceFlow(), before the month takes any): a brownout's smaller ask, filled whole, says nothing of it. */
    private void noteWholeFlow(Good g, double capacity) {
        double asked = withWholePower(() -> capacity * getOperatingRate() * (ordering && g.traded() ? flowRunShare(g) : 1));
        double came = withWholePower(() -> wouldCome(g, asked));
        if (asked > 0 && came < asked) wholeFlowShares.put(g, Math.max(0, came / asked));
    }

    /** What groundLimit() would give of an ask, and nothing taken: the ask, but for a sector whose ground or feed limits it. */
    protected double wouldCome(Good g, double asked) { return asked; }

    /** The greatest share of its ask any traded good of a building's came to this month: 1 where none fell short. */
    protected double flowShare(BuildingsTemplate t) {
        Map<Good, Double> shares = wholePower ? wholeFlowShares : flowShares;
        if (shares.isEmpty()) return 1;
        double most = 0;
        boolean traded = false;
        for (Map.Entry<Good, Double> e : t.goodsMade().entrySet()) {
            if (!(e.getValue() > 0) || !e.getKey().traded()) continue;
            traded = true;
            most = Math.max(most, shares.getOrDefault(e.getKey(), 1.0));
        }
        return traded ? most : 1;
    }

    /** The share of a building's posts that are filled: each tier's fill on the posts its sector offers of it, over every post it has; 1 for one with none. */
    protected double staffingOf(BuildingsTemplate t) {
        double filled = 0;
        double posts = 0;
        for (JobType type : JobType.values()) {
            double n = t.averageJobs(type);
            if (n <= 0) continue;
            posts += n;
            filled += n * buildings.offeredShareOf(key, type) * fill[type.ordinal()];
        }
        return posts == 0 ? 1 : filled / posts;
    }

    /* -------------------------------------------------------------------
       WHAT ITS WORKS BUY ABROAD THAT IS NOT A GOOD (0.7.112, batch I2;
       docs/studies/spec-materials.md 2.5)

       A works' consumables (BuildingsTemplate.getConsumables(): refractories,
       reagents, explosives, rolls and spares, in the world's money a month at
       nameplate) are bought from the world each month at the share of
       nameplate it runs, at the exchange factor every world price is
       converted at: a service with no good behind it, booked as the shuttle
       tankers' freight is (bookImportedService()) - an import, named on the
       input line, in the money audit's TRADE scope. Markets calls it once a
       month for every sector, beside the fleet at the top of the market pass,
       so it is at the rate the month's inputs are bought at. Nothing for a
       sector whose buildings have none, as every building has today.
       ------------------------------------------------------------------- */

    /** The consumables' name on a sector's input line. */
    public static final String CONSUMABLES = "Consumables";

    /** Its buildings' consumables a month at nameplate, thousands of the world's money: nothing with none standing. */
    public double getConsumablesAtNameplate() {
        return buildings == null ? 0 : buildings.totalBySector(key, BuildingsTemplate::getConsumables);
    }

    /** What the month's consumables cost it, in the city's money: their nameplate at the operating rate and the exchange factor; nothing with none, or no markets to read the factor off. */
    public double consumablesBill() {
        double world = getConsumablesAtNameplate();
        if (!(world > 0) || markets == null) return 0;
        double bill = world * getOperatingRate() * markets.getExchangeRate();
        return Double.isFinite(bill) ? Math.max(0, bill) : 0;
    }

    /** The month's consumables, bought from the world (above): an import named CONSUMABLES on the input line. Called by Markets each month, once. */
    public void buyConsumables() {
        double bill = consumablesBill();
        if (bill > 0) bookImportedService(CONSUMABLES, bill);
    }


    /* ===================================================================
       THE FLEET (2026-09-17)

       Jerus, asked what vans and trucks should be: "a constraint - a sector
       with too few vans can't move what it makes; its operating rate falls."

       THE FIFTH THROTTLE, and the first one a business BUYS rather than is
       handed. Energy, water, road and health all arrive from outside: the city
       builds the plants, lays the streets and staffs the clinics, and a sector
       takes whatever it is given. A lorry is the sector's own capital. It
       decides how many it needs, it pays for them, it replaces them when they
       wear out, and if it cannot get them its output falls - which is the
       whole of what makes this a decision rather than a fourth utility.

       AND IT IS WHAT MAKES THE VAN PLANT A BUSINESS. A Commercial Vehicle
       Plant had no customer until today: vans are deliberately not exportable
       (see Good.VANS - an unbounded export market at a fixed floor built two
       hundred and forty of them and shipped thirty-six thousand vans a month
       to nobody). The city's own industry is the market, and now it exists.

       SIZED FROM A MEASUREMENT. A six-hundred-month city of 106,612 people
       moves 1,169,640 tonnes a month across its sectors - 83% of it
       Manufacturing, 13% Heavy Industry, and all of it at nameplate:

           Manufacturing    972,141 t     Automotive      35,532 t
           Heavy Industry   148,680 t     Retail           5,312 t
           Mining             5,000 t     Food Processing  2,011 t

       At TONNES_PER_VAN that is a fleet of about ten thousand - one commercial
       vehicle per eleven people, which is roughly what a heavy-industrial city
       runs - and a replacement flow of eighty a month for ever, half a plant,
       with the other half coming from growth. A city that doubles its mills
       has to buy the lorries to serve them.

       WHERE IT BITES IS GROWTH, NOT THE STANDING BILL. Eighty vans a month at
       the local price is a rounding error against a $494M GDP. Eight thousand
       of them, bought at the IMPORT ceiling by a city with no plant of its own,
       is not - and neither is a sector that builds its factory this year and
       cannot buy vehicles for it until next.

       AND SINCE FR2 (2026-10-18) THE VANS CARRY GOODS ONLY. The measurement
       above is history: 96% of that tonnage was steel, ore and fabrication in
       artics, and a van is not an artic. A sector's BULK tonnes now go by
       Freight's trucks (sectors.Haulage), the city leg of each billed once, to
       the buyer or the exporter, and its vans keep the GOODS stream
       (Good.traffic()): the shelf, the loaf, the crate. tonnesMoved() counts
       those and no more, and the fifth throttle is the lesser of the vans'
       ratio and Haulage's (getFreightRatio()).
       =================================================================== */

    /**
     * What one vehicle in a sector's fleet moves in a month.
     *
     * A MIXED FLEET NUMBER and it should be read as one. The good is "vans and
     * trucks"; 96% of the tonnage above is steel, ore and fabrication moving in
     * artics, and the rest is a shop's bread in a van. A hundred and twenty
     * tonnes is forty loads at the three tonnes Good.tonnesPerUnit() gives a
     * vehicle - two a working day - and it is the figure that makes the fleet
     * come out at a believable size for the city rather than a statement about
     * any one lorry.
     *
     * SINCE FR2 the fleet is vans for the GOODS stream alone - the bulk's
     * trucks are Good.TRUCKS, Haulage's - and the figure was kept. TODO(docs):
     * whether 120 t still stands for a goods-only van, or was left for now.
     */
    public static final double TONNES_PER_VAN = 120;

    /**
     * How long a working vehicle lasts. Ten years, against a car's fifteen,
     * and the asymmetry is the point: a lorry is worked and a car is parked.
     */
    public static final double VAN_LIFE_MONTHS = 120;

    /* -------------------------------------------------------------------
       AND THE TWO THAT MAKE IT A CONSTRAINT RATHER THAN A BILL

       Built without these it was measured and it was NOT what Jerus asked
       for. Vans are importable, and Markets.clear() fills any user's
       shortfall from the world at the ceiling - so a sector asking for a
       whole fleet got a whole fleet, in one month, every time. Every ratio
       in the measured city read 100.0%. That is a capital COST, which is
       real and worth having, and it is not "a sector with too few vans
       can't move what it makes".

       What was missing is the obvious thing: you cannot put a thousand
       lorries on the road in a month. Nobody can deliver them, nobody has
       hired the drivers. So a fleet is BUILT UP, and a sector that expands
       faster than it can mobilise runs its new plant below nameplate until
       the vehicles arrive.
       ------------------------------------------------------------------- */

    /**
     * The fastest a sector can put vehicles on the road: this much of the
     * fleet it needs, a month.
     *
     * Eight months from nothing to fully mobile. An established sector adding
     * a fifth to its plant covers it in a month and a half and barely notices;
     * one that doubles overnight runs at two thirds for a quarter. That is the
     * shape wanted - growth is what this touches, not the standing bill.
     */
    public static final double FLEET_DELIVERY_MONTHS = 8;

    /**
     * What a sector with no lorries of its own still gets done.
     *
     * THE SAME SHAPE AS THE ROAD'S OWN FLOOR and for the same reason: a
     * gridlocked city still moves, because people walk and deliveries arrive
     * late rather than never (see InfrastructureManager.MIN_THROUGHPUT). A
     * firm short of its own fleet hires haulage, sends fewer and fuller loads,
     * and asks its customers to collect. It is slower and it is not stopped.
     *
     * Higher than the road's 0.35, deliberately: being short of your own
     * lorries is a much less bad place to be than a city at a standstill.
     */
    public static final double MIN_VAN_RATE = .6;

    /* -------------------------------------------------------------------
       AND THE DIESEL THEY BURN (0.7.83, batch O6; docs/studies/spec-oil.md 2.5)

       A van cost a sector its price and its wear and nothing to run. Since
       0.7.83 every van-month burns diesel, drawn as the railway draws its own
       (Markets.draw(): the refiners' tanks first, the world for the rest) at
       the litre's wholesale price - a fleet buys at commercial cardlock
       prices near wholesale, not at a filling station's pump (the brief's O6
       note; sectors.Retail, THE FORECOURTS, sells the drivers' petrol only).
       ------------------------------------------------------------------- */

    /** The loads a van-month carries: TONNES_PER_VAN at a van's own weight, three tonnes (Good.VANS.tonnesPerUnit()) - forty. */
    public static final double LOADS_A_VAN_MONTH = TONNES_PER_VAN / Good.VANS.tonnesPerUnit();

    /** How far a load goes, there and back: fifty kilometres (docs/studies/spec-oil.md 2.5, est.; to confirm). */
    public static final double KM_A_LOAD = 50;

    /** What a laden van or truck burns: twelve litres of diesel a hundred kilometres (docs/studies/spec-oil.md 2.5, est.; to confirm). */
    public static final double DIESEL_LITRES_PER_100_KM = 12;

    /** ...so a van-month burns LOADS_A_VAN_MONTH x KM_A_LOAD x DIESEL_LITRES_PER_100_KM / 100 litres: 240. */
    public static final double DIESEL_LITRES_A_VAN_MONTH = LOADS_A_VAN_MONTH * KM_A_LOAD * DIESEL_LITRES_PER_100_KM / 100;

    /** The month's diesel for the fleet (0.7.83): the litres drawn, what they cost, and the part bought abroad. Struck at the top of the market pass; not saved - the statement carries the bill. */
    private double fleetDieselLitres, fleetDieselCost, fleetDieselImported;

    public double getFleetDieselLitres()   { return fleetDieselLitres; }
    public double getFleetDieselCost()     { return fleetDieselCost; }
    public double getFleetDieselImported() { return fleetDieselImported; }

    /**
     * Whether this sector's fleet is a fact about the sector rather than a fact
     * about the version it was saved from.
     *
     * FALSE IN A SAVE FROM BEFORE VANS EXISTED, and the same flag sectors.Freight
     * carries for its locomotives, for the same reason and with the same
     * answer: a city saved this morning has mills and no lorries - not because
     * it scrapped them but because the game had none - and a ratio of zero
     * would stop every factory in it dead on the first tick after a load. It
     * WAS moving steel, so it HAD lorries. Seeded once, saved, and never
     * seeded again, so a sector that genuinely runs its fleet down is never
     * handed a new one.
     */
    protected boolean vansKnown;

    public boolean isFleetKnown() { return vansKnown; }

    /**
     * Tonnes a month of GOODS this sector's standing plant moves, in and out: what its vans carry
     * (FR2: since then a sector's BULK goes by Freight's trucks, its city leg billed by Haulage).
     *
     * AT NAMEPLATE, NOT AT THE OPERATING RATE, and that is not laziness: the
     * rate is what this figure is about to decide, so reading it here would be
     * a circle. It is also the truer statement - a firm buys lorries for the
     * factory it has, not for the month it is having.
     *
     * THE GOODS STREAM ONLY (FR2, 2026-10-18; spec-freight-and-infrastructure
     * 3.5). Until then it counted every tonne, so an ore mill kept a van for
     * every 120 t of ore and the city leg of a bulk tonne was paid in vans on
     * both sides of every door; see THE FLEET's banner for what replaced it.
     */
    public double tonnesMoved() {
        double t = 0;
        for (Good g : makes) if (g.traffic() == Traffic.GOODS) t += getCapacity(g) * g.tonnesPerUnit();
        // The fleet does not haul itself: not the vans, and not the trucks.
        for (Good g : uses) {
            if (g == Good.VANS || g == Good.TRUCKS || g.traffic() != Traffic.GOODS) continue;
            t += getInputAtCapacity(g) * g.tonnesPerUnit();
        }
        /*
         * ...NOR WHAT A WORKS HANDS ITSELF (0.7.123, batch I4; CAPTIVE USE): the
         * coke from its ovens to its furnaces, the pig iron from its furnaces to
         * its oxygen shop, moved on the works' own rails and ladles, not by
         * lorry - counted neither out nor in, at nameplate, as far as what it
         * makes covers what it uses. Nothing for a sector with no captive good,
         * which is every sector but Iron & Steel, and since FR2 nothing for a
         * captive good that is not GOODS either: its tonnes are not counted
         * above, so there is nothing to take off.
         */
        for (Good g : makes) {
            if (!captive(g) || g.traffic() != Traffic.GOODS) continue;
            double inside = Math.min(getCapacity(g), getInputAtCapacity(g));
            if (inside > 0) t -= 2 * inside * g.tonnesPerUnit();
        }
        return t;
    }

    public double vansNeeded() { return tonnesMoved() / TONNES_PER_VAN; }

    /**
     * What the city leg of a bulk tonne costs one more works of this sector, at Haulage's
     * quote in force and the city's trade (FR2; sectors.Haulage.legPrice()). A works's
     * planner weighs it with this and its vans, in place of its lorries (ProcessingSector,
     * ExtractionSector); LegPrice.NONE with no city to ask.
     */
    public ham.citybuildersim.sectors.Haulage.LegPrice legPrice() {
        return game == null || game.getSectors() == null ? ham.citybuildersim.sectors.Haulage.LegPrice.NONE
                : game.getSectors().freight().haulage().legPrice();
    }

    /** The vehicles it owns. A pantry good, so it accumulates instead of being consumed. */
    public double vanFleet() { return getPantry(Good.VANS); }

    /**
     * The fifth ratio.
     *
     * ONE EXACTLY in the two cases that matter, and both are early returns
     * rather than arithmetic: a sector with nothing to move needs no vehicles
     * (every service sector in the game), and a sector with vehicles enough
     * multiplies its rate by a literal 1 rather than by have/need, which is 1
     * to within an ulp and not 1. An ulp in an operating rate is a different
     * city - see InfrastructureManager.streamsDiffer() for the twenty minutes
     * that cost.
     */
    public double getVanRatio() {
        if (!vansKnown) return 1;
        double need = vansNeeded();
        if (!(need > 0)) return 1;
        double have = vanFleet();
        if (have >= need) return 1;
        return MIN_VAN_RATE + (1 - MIN_VAN_RATE) * Math.max(0, have / need);
    }

    /**
     * Whether any good this sector makes or uses at its standing plant travels
     * in the BULK stream (FR2): the test for whether Haulage's trucks are part
     * of its freight at all. The vans and the trucks are left out of its uses,
     * as tonnesMoved() leaves them out - the fleet does not haul itself.
     */
    public boolean hasBulkLegs() {
        return bulkLegs(this::getCapacity, this::getInputAtCapacity);
    }

    /** ...the same test for a plant that makes `made` and uses `used` of each good a month: its standing plant's (hasBulkLegs()) or one new building's (firstPlantFreight(), OE1). */
    private boolean bulkLegs(java.util.function.ToDoubleFunction<Good> made, java.util.function.ToDoubleFunction<Good> used) {
        for (Good g : makes) {
            if (g.traffic() == Traffic.BULK && made.applyAsDouble(g) > 0) return true;
        }
        for (Good g : uses) {
            if (g == Good.VANS || g == Good.TRUCKS || g.traffic() != Traffic.BULK) continue;
            if (used.applyAsDouble(g) > 0) return true;
        }
        return false;
    }

    /**
     * The haulage half of the fifth ratio (FR2, 2026-10-18; spec-freight-and-
     * infrastructure 3.2): the van rule moved across to the trucks. A sector
     * with bulk to move and a city whose trucks carry only a share of the
     * city's city-leg tonnes runs at MIN_VAN_RATE + (1 - MIN_VAN_RATE) x that
     * share: slower, since it collects what Haulage could not carry, and not
     * stopped. Since FR8 the share is the one its own industry was dealt, not
     * the city's: the trucks serve what each was carried the month before
     * first, and the newest demand, a works just opened, runs slower for the
     * rest (Haulage.deal()).
     *
     * ONE EXACTLY, as getVanRatio() is, and by the same early returns: Freight
     * itself (it is the carrier), no game to ask, no bulk to move, or a share
     * of a literal 1 (Haulage sets exactly 1 when its trucks suffice). The share
     * is asked first because it is almost always 1 and hasBulkLegs() walks the
     * buildings; the answer is the same in either order.
     */
    public double getHaulageRatio() {
        ham.citybuildersim.sectors.Haulage haulage = haulage();
        if (haulage == null) return 1;
        double share = haulage.getShare(this);
        if (!(share < 1)) return 1;
        if (!hasBulkLegs()) return 1;
        return haulageAt(share);
    }

    /** The city's trucks this sector's bulk would ride (sectors.Freight's Haulage): none for Freight itself, the carrier, or with no game to ask. */
    private ham.citybuildersim.sectors.Haulage haulage() {
        if (game == null || this instanceof ham.citybuildersim.sectors.Freight) return null;
        Sectors all = game.getSectors();
        ham.citybuildersim.sectors.Freight freight = all == null ? null : all.freight();
        return freight == null ? null : freight.haulage();
    }

    /** The haulage half at a share of its legs carried: MIN_VAN_RATE, and the rest of the way by the share. */
    private static double haulageAt(double share) {
        return MIN_VAN_RATE + (1 - MIN_VAN_RATE) * Math.max(0, share);
    }

    /**
     * The freight ratio of one building of `u` as the first of its sector
     * (OE1; firstPlantRate()): the lesser of its two halves, as
     * getFreightRatio() takes them. Its vans read whole: they are bought
     * with it, their price in the order's cost (fleetCapital()), and the
     * first months' fleet bought short is not the rate it runs at. Its bulk
     * legs, if it has any (bulkLegs()), are carried at the share the city's
     * trucks serve a works just opened (Haulage.openingShare(): the newest
     * demand's, the room left after the standing demand).
     */
    double firstPlantFreight(NewUnit u) {
        ham.citybuildersim.sectors.Haulage haulage = haulage();
        if (haulage == null) return 1;
        double share = haulage.openingShare();
        if (!(share < 1)) return 1;
        if (!bulkLegs(u::makes, u::uses)) return 1;
        return haulageAt(share);
    }

    /**
     * The fifth throttle (FR2): its freight, the lesser of the vans' ratio (its
     * own vans for its goods) and Haulage's (Freight's trucks for its bulk),
     * whichever binds. Each is a literal 1 when nothing binds, so a sector
     * with neither short runs at exactly what it ran at.
     */
    public double getFreightRatio() {
        return Math.min(getVanRatio(), getHaulageRatio());
    }

    /**
     * A month of wear, and the seeding.
     *
     * Called once a month for every sector, at the top of the market pass and
     * before anything is produced. The wear is why a Commercial Vehicle Plant
     * has a customer next year as well as this one. With no markets to draw
     * on - a bare fixture's month of wear - no diesel is drawn; see
     * runFleet(Sectors).
     */
    public void runFleet() {
        runFleet(null);
    }

    /**
     * ...and the month's diesel (0.7.83, batch O6; spec-oil 2.5): the van-months
     * the sector works this month - what its standing plant moves at the
     * operating rate, over TONNES_PER_VAN, the same measure its fleet is sized
     * by - at DIESEL_LITRES_A_VAN_MONTH, drawn as a buyer off the refiners'
     * tanks and the rest from the world (Markets.draw()). A sector with
     * nothing to move draws nothing, and the month a fleet is seeded is a
     * month it drives.
     */
    public void runFleet(Sectors sectors) {
        fleetDieselLitres = fleetDieselCost = fleetDieselImported = 0;
        if (!vansKnown) {
            pantry.put(Good.VANS, vansNeeded());   // see vansKnown
            vansKnown = true;
            // a fleet bought this month is not worn yet - but it drives
        } else {
            double have = vanFleet();
            if (have > 0) usePantry(Good.VANS, have / VAN_LIFE_MONTHS);
        }
        if (sectors == null || markets == null) return;
        double litres = vansNeeded() * getOperatingRate() * DIESEL_LITRES_A_VAN_MONTH;
        if (!(litres > 0) || !Double.isFinite(litres)) return;
        Markets.Draw took = markets.draw(Good.DIESEL, this, key(), litres, sectors);
        fleetDieselLitres = took.units();
        fleetDieselCost = took.cost();
        fleetDieselImported = took.importCost();
    }

    /* ===================================================================
       MONEY AND THE BILLS
       =================================================================== */

    private double cash;
    /** This month's floating-point excess from funding and paying the same invoice. The cash stays in the till. */
    private double spendingResidue;

    /** Set for the month at the top of it, before the statement runs. No money moves on setting. */
    private double interestExpense;
    private double propertyTaxExpense;
    private double maintenanceExpense;
    /** The coupon on its dollars abroad this month, local money (HD1, HD2). Set at the top of the month by OutwardInvestment.payCoupons(); a line of the statement, inside the profit, and kept abroad: bank() puts none of it in the till. */
    private double foreignIncome;

    /** The profit rate in force this month. Set before the statement runs. */
    private double taxRate;

    private double landValue, buildingsValue, bondsPayable;

    public final double getCash()            { return cash; }
    public final void setCash(double cash) {
        this.cash = cash;
        spendingResidue = 0;
    }
    public final void addCash(double amount) { this.cash += amount; }

    /** The residue's share of interest stays with it. The till receives the full credit. */
    final void creditDepositInterest(double amount) {
        double residue = spendingResidue();
        if (residue > 0) spendingResidue = residue + amount * (residue / cash);
        addCash(amount);
    }

    final void spendAfterFundingShortfall(double amount) {
        setCash(cash - amount);
        if (cash > 0 && cash <= 8 * Math.ulp(amount)) spendingResidue = cash;
    }

    final double spendingResidue() { return Math.min(Math.max(0, cash), spendingResidue); }
    final void clearSpendingResidue() { spendingResidue = 0; }

    public void setInterestExpense(double v)    { interestExpense = Math.max(0, v); }
    public void setPropertyTaxExpense(double v) { propertyTaxExpense = Math.max(0, v); }
    public void setMaintenanceExpense(double v) { maintenanceExpense = Math.max(0, v); }
    public void setForeignIncome(double v)      { foreignIncome = Math.max(0, v); }
    public void setTaxRate(double rate)         { taxRate = Math.max(0, rate); }

    public double getInterestExpense()    { return interestExpense; }
    public double getPropertyTaxExpense() { return propertyTaxExpense; }
    public double getMaintenanceExpense() { return maintenanceExpense; }
    public double getForeignIncome()      { return foreignIncome; }
    public double getTaxRate()            { return taxRate; }

    public void setBalanceSheetInputs(double land, double buildingsWorth, double bonds) {
        this.landValue = land;
        this.buildingsValue = buildingsWorth;
        this.bondsPayable = bonds;
    }

    public double getLandValue()      { return landValue; }
    public double getBuildingsValue() { return buildingsValue; }
    public double getBondsPayable()   { return bondsPayable; }

    /* -------------------------------------------------------------------
       WHAT ITS BORROWING COST IT UP FRONT, EXPENSED AND DEDUCTED (0.7.102)

       Jerus's A16: the fee the bank keeps out of a loan (0.7.7), a
       mortgage's insurance premium paid out of its principal (0.7.11) and a
       bond's issuing costs (0.7.12) are "deductible expenses" for the profit
       tax. Until now each moved its equity the month it borrowed - it owed
       the whole principal and its cash had the rest - on no statement but
       "outside the trading result" (0.7.75, F2), and was neither taxed as a
       cost nor in what its dividend is struck on.

       HOW EACH IS BOOKED, AND WHY. Each is a cost of the debt it raised,
       and is expensed over that debt's life, a month's share at a time,
       beside the interest and before the profit tax: IFRS 9 deducts the
       transaction costs of a liability held at amortised cost from what it
       first owes (5.1.1) and spreads them over its expected life inside its
       effective rate (Appendix A; B5.4.1 to B5.4.3) - here in equal months,
       carried until then as an asset, its borrowing's costs still to expense.
       A mortgage's premium and fee over its amortization
       (Mortgage.MORTGAGE_AMORTIZATION_MONTHS, forty years: the insurance
       covers the loan for all of it, renewals and all), a loan's fee over its
       term (BusinessDebtManager.LOAN_TERM_MONTHS), a bond's issuing costs
       over its term (CorporateBond.TERM_MONTHS). The book is the tax's, so no
       deferred tax: Canada's Income Tax Act deducts the same expenses faster,
       a fifth a year over five years (s.20(1)(e)), and that spread was tried
       first and measured: a landlord's 5.75% premium against its rent turned
       the test player's founding landlords to a loss for their first year
       and a half, and AutoBuildCheck's city of decades ended with 3,022
       people against 13,483 (runs/fixP3-notes.md). Expensed whole it would
       have been months of rent in a month.

       THE CLOCK. borrowingChargesLeft[k] is the month's charge that has k
       months still to run. What it pays in a month is handed it at the
       month's close (Game.deferBorrowingCosts()), its cost over its life L
       put at L; each strike expenses every charge with a month still to run
       (the statement's borrowingCosts) and moves them all down a month. Its
       cash paid them when it borrowed, so bank() adds the charge back: the
       cash moves only by the tax it saved. Saved; an older save carries
       none - what its last months' borrowing cost moved its equity already,
       outside the trading result, so there is nothing to expense.
       ------------------------------------------------------------------- */

    /** The longest life a cost of borrowing is expensed over, in months: a mortgage's amortization, forty years (0.7.102, A16) - the clock's length. */
    public static final int BORROWING_COST_MOST_MONTHS = Mortgage.MORTGAGE_AMORTIZATION_MONTHS;

    /** The month's charge by how many months it has still to run: index k, k months; nothing at 0. */
    private final double[] borrowingChargesLeft = new double[BORROWING_COST_MOST_MONTHS + 1];

    /** What its borrowing cost it up front this month on debts of this life, in months: expensed in equal months from the next strike. */
    public void deferBorrowingCosts(double cost, int lifeMonths) {
        if (!(cost > 0) || !Double.isFinite(cost)) return;
        int life = Math.max(1, Math.min(BORROWING_COST_MOST_MONTHS, lifeMonths));
        borrowingChargesLeft[life] += cost / life;
    }

    /** What its borrowing cost it up front and is still to expense: the sheet's asset (SectorBooks), as of now. */
    public double getBorrowingCostsToExpense() {
        double left = 0;
        for (int k = 1; k <= BORROWING_COST_MOST_MONTHS; k++) {
            if (borrowingChargesLeft[k] != 0) left += borrowingChargesLeft[k] * k;
        }
        return left;
    }

    /** The strike's charge: every charge with a month to run, then each a month nearer its end. */
    private double expenseBorrowingCosts() {
        double charge = 0;
        for (int k = 1; k <= BORROWING_COST_MOST_MONTHS; k++) {
            if (borrowingChargesLeft[k] != 0) charge += borrowingChargesLeft[k];
        }
        System.arraycopy(borrowingChargesLeft, 1, borrowingChargesLeft, 0, BORROWING_COST_MOST_MONTHS);
        borrowingChargesLeft[BORROWING_COST_MOST_MONTHS] = 0;
        borrowingChargesLeft[0] = 0;
        return charge;
    }

    /** Stock on hand at the price it would fetch today, every good together. */
    public double getInventoryValue() {
        double total = 0;
        for (Map.Entry<Good, Double> e : stock.entrySet()) {
            total += e.getValue() * priceOf(e.getKey());
        }
        for (Map.Entry<Good, Double> e : pantry.entrySet()) {
            total += e.getValue() * priceOf(e.getKey());
        }
        return total;
    }

    /**
     * Its stock and its pantry by good: the units, and the price each is
     * valued at today - the two getInventoryValue() multiplies (0.7.75, the
     * sector statements' R6, where the books price last month's stock at
     * this month's prices). A read.
     */
    public Map<Good, double[]> stockAtPrices() {
        Map<Good, double[]> out = new EnumMap<>(Good.class);
        for (Map.Entry<Good, Double> e : stock.entrySet()) {
            out.computeIfAbsent(e.getKey(), g -> new double[] { 0, priceOf(g) })[0] += e.getValue();
        }
        for (Map.Entry<Good, Double> e : pantry.entrySet()) {
            out.computeIfAbsent(e.getKey(), g -> new double[] { 0, priceOf(g) })[0] += e.getValue();
        }
        return out;
    }

    /** The price a good of its stock is valued at today (priceOf()): for last month's stock at this month's prices (R6). */
    public double stockPrice(Good g) { return priceOf(g); }

    /** Today's price of a good, for valuing stock: the market's, or nothing for a seller-priced good. */
    protected double priceOf(Good g) {
        if (markets == null) return 0;
        GoodsMarket m = markets.get(g);
        return m == null ? 0 : m.getLocalPrice();
    }

    /**
     * What a unit of an input costs it to bring in when the month's inputs are costed (inputCostAtRate()): the local price where somebody here
     * offers it, the import price where nobody does (GoodsMarket.currentLandedPrice()) - not the price struck on a month nobody bid (WN3, THE ORDER: a
     * works that stopped ordering an input would find it cheap, ordering again would make it dear, and the works would run every other month on a
     * price its own order set). GDP1: price that last clearing's supply and demand on the current band, so FL1 and the stockable forecast do not
     * make their run decision on last month's world, exchange or freight prices. The recorded clearing price is left alone.
     */
    protected double inputPrice(Good g) {
        if (markets == null) return 0;
        GoodsMarket m = markets.get(g);
        return m == null ? 0 : m.currentLandedPrice();
    }

    /**
     * Position as of right now - a balance sheet is an instant, an income
     * statement a period. Cash after the strike, stock at today's price.
     */
    public BalanceSheet getBalanceSheet() {
        BalanceSheet sheet = new BalanceSheet(label)
                .setCash(cash)
                .setLand(landValue)
                .setBuildings(buildingsValue)
                .setBondsPayable(bondsPayable)
                // ...and its trade credit (0.7.44): owed by its buyers, owed to its suppliers.
                .setTradeReceivables(getTradeReceivable())
                .setTradePayables(getTradePayable());
        sheet.setInventoryValue(getInventoryValue());
        return sheet;
    }

    /* ===================================================================
       STOCK
       =================================================================== */

    /** Output on hand, per stockable good it makes. */
    protected final Map<Good, Double> stock = new EnumMap<>(Good.class);

    /** Input on hand, per good it keeps a pantry of. */
    protected final Map<Good, Double> pantry = new EnumMap<>(Good.class);

    public double getStock(Good g)   { return stock.getOrDefault(g, 0.0); }
    public double getPantry(Good g)  { return pantry.getOrDefault(g, 0.0); }

    public void setStock(Good g, double units)  { stock.put(g, Math.max(0, units)); }
    public void setPantry(Good g, double units) { pantry.put(g, Math.max(0, units)); }

    /** Warehouse room for a good, off its buildings' `stock` field. */
    public double getStockCapacity(Good g) {
        return buildings == null ? 0 : buildings.totalBySector(key, t -> t.stocks(g));
    }

    /* ===================================================================
       CAPACITY, off the buildings
       =================================================================== */

    /** Nameplate output of a good a month, finished buildings only. */
    public double getCapacity(Good g) {
        return buildings == null ? 0 : buildings.totalBySector(key, t -> t.makes(g));
    }

    /** ...and what is on site, which counts as supply for the planner. */
    public double getPipeline(Good g) {
        // ...each on its new buildings' own output (QN1): a site opens on the recipe a new building would run.
        return buildings == null ? 0 : buildings.underConstructionOfNew(key, u -> u.makes(g));
    }

    /** Input a good needs a month at nameplate, across its buildings. */
    public double getInputAtCapacity(Good g) {
        if (buildings == null) return 0;
        double base = buildings.totalBySector(key, t -> t.uses(g));
        // ...and what a form of it (steam, horses) uses past its buildings (R0c): nothing at a share of 0, so the sum is the old one to the bit.
        double form = formInput(g, false);
        return form > 0 ? base + form : base;
    }

    /* ===================================================================
       THE MONTH'S PRODUCTION FIGURES, per output good
       =================================================================== */

    /** What the month did with each good it makes. For the screens and the checks. */
    public static final class Output {
        public double capacity;      // nameplate a month
        public double planned;       // what it decided to make for home
        public double produced;      // what went into stock or to market
        public double idled;         // nameplate neither the city nor the world would take
        public double exportBound;   // made straight for the ship
        public double offered;       // released to the market at the price
        public double withheld;      // kept back below cost
        public double soldLocal;     // units taken by local buyers
        public double exported;      // units shipped, from the line or the shed
        public double writtenOff;    // stock lost to a demolished warehouse
        public double costPerUnit;   // the month's break-even, for the screen
        public double captive;       // made and used by the sector itself, never on the market (0.7.112; captive())
    }

    /** What the month did with each good it uses. */
    public static final class Input {
        public double needed;        // at this month's operating rate
        public double bid;           // what it asked the market for
        public double boughtLocal;   // filled at home
        public double imported;      // filled from the world
    }

    protected final Map<Good, Output> outputs = new EnumMap<>(Good.class);
    protected final Map<Good, Input> inputs = new EnumMap<>(Good.class);

    public Output output(Good g) { return outputs.computeIfAbsent(g, k -> new Output()); }
    public Input input(Good g)   { return inputs.computeIfAbsent(g, k -> new Input()); }

    /** The same rows read-only (0.7.30, for SectorFlow): null when the month has none for the good, and asking makes none. */
    public Output outputRow(Good g) { return outputs.get(g); }
    public Input inputRow(Good g)   { return inputs.get(g); }

    /**
     * What CROSSED THE CITY BOUNDARY this month, in units, by good - read-only,
     * so asking does not create a row.
     *
     * The pair above would answer the same question and quietly put an empty
     * Output on every sector for every good in the game the first time anything
     * walked the list. The railway walks it twice a month over twelve sectors;
     * these two do not touch the maps. Cleared with everything else in bank(),
     * so they are the month the statement is about right up to the strike.
     *
     * ...AND IN A CITY JUST LOADED, THE MONTH THE SAVE WAS TAKEN IN (A1,
     * 0.7.46): the rows are not saved, so each adds what the save carried
     * until the first strike clears it - see THE MONTH'S TRADE ACROSS A SAVE.
     * A city that was never loaded carries nothing and reads its row alone.
     */
    public double unitsExported(Good g) {
        Output o = outputs.get(g);
        double row = o == null ? 0 : o.exported;
        Double carried = carriedExports.get(g);
        return carried == null ? row : row + carried;
    }

    public double unitsImported(Good g) {
        Input i = inputs.get(g);
        double row = i == null ? 0 : i.imported;
        Double carried = carriedImports.get(g);
        return carried == null ? row : row + carried;
    }

    /**
     * ...and what it bought AT HOME in the month, in units, by good (FR2,
     * 2026-10-18): the Input row's boughtLocal, and in a city just loaded what
     * the save carried, as the two above are. The third of a bulk tonne's
     * city-leg tonnes (sectors.Haulage.legTonnes()): the buyer pays the leg of
     * what it receives from a works in the city, and the seller of it pays none.
     */
    public double unitsBoughtLocal(Good g) {
        Input i = inputs.get(g);
        double row = i == null ? 0 : i.boughtLocal;
        Double carried = carriedBoughtLocal.get(g);
        return carried == null ? row : row + carried;
    }

    /* ===================================================================
       THE MONTH'S TRADE ACROSS A SAVE (A1, 2026-10-05)

       What crossed the boundary in the month a save was taken, in units by
       good, carried into the loaded city until its first strike. The railway
       bills a month's trade at the top of the next one (Freight.haul(), from
       Game.chargeFreight()), before strikeSectors() banks the month and
       clears the rows; the rows were never saved, so the first haul after
       any load read nothing, billed almost nothing, carried nothing the
       month after and repriced on it (M1, M6 in the triage).

       THE UNITS, NOT THE RAILWAY'S STREAMS: the railway bills each shipper
       by its own units, so per-stream tonnes could not reproduce the bills.
       And CARRIED BESIDE THE ROWS, NOT INTO THEM: the rows are what every
       screen and SectorFlow reads as the month in progress, and a loaded
       city has not traded yet - only the two getters above add these.
       =================================================================== */

    /** Units shipped in the month a save was taken, by good: read by unitsExported() until the first strike after the load. */
    private final Map<Good, Double> carriedExports = new EnumMap<>(Good.class);

    /** ...and units landed, read by unitsImported(). */
    private final Map<Good, Double> carriedImports = new EnumMap<>(Good.class);

    /** ...and units bought at home (FR2), read by unitsBoughtLocal(): the city-leg tonnes Haulage bills at the top of the next month. */
    private final Map<Good, Double> carriedBoughtLocal = new EnumMap<>(Good.class);

    /** A save's units by good name into a carried map; a good this build does not know, or nothing, is left out. */
    private static void carry(Map<String, Double> saved, Map<Good, Double> into) {
        into.clear();
        if (saved == null) return;
        for (Map.Entry<String, Double> e : saved.entrySet()) {
            Good g = Good.byName(e.getKey());
            if (g != null && e.getValue() != null && e.getValue() > 0) into.put(g, e.getValue());
        }
    }

    /* ===================================================================
       WHAT A MONTH WROTE OFF, PAST ITS STRIKE (0.7.133, batch I8)

       The national accounts are struck after strikeSectors() has banked the
       month and cleared the rows (Game.startOfMonthUpdate(): strikeSectors(),
       then updateNationalAccounts()), so a row's writtenOff - the stock a
       yard sold back or demolished could not hold, produceStock() - had
       always read zero by the time they asked. bank() keeps the month's
       write-offs here before it clears the rows, for the accounts
       (NationalAccounts, A YARD SOLD BACK FULL IS WRITTEN OFF, NOT
       UNPRODUCED - HELD's goods, and since 0.7.136 food, materials and
       luxuries too: EVERY TERM ADDS ITS WRITE-OFF BACK); and the rows are not
       saved, so the month a save was taken in carries its write-offs to the
       first strike, as the trade above does.
       =================================================================== */

    /** Units written off in the month a save was taken, by good: read by unitsWrittenOff() until the first strike after the load. */
    private final Map<Good, Double> carriedWrittenOff = new EnumMap<>(Good.class);

    /** ...and the units written off in the month the last strike banked, by good: what the accounts add back. */
    private final Map<Good, Double> struckWrittenOff = new EnumMap<>(Good.class);

    /** Units of a good written off in the month in progress: its row, and in a city just loaded what the save carried. Read-only. */
    public double unitsWrittenOff(Good g) {
        Output o = outputs.get(g);
        double row = o == null ? 0 : o.writtenOff;
        Double carried = carriedWrittenOff.get(g);
        return carried == null ? row : row + carried;
    }

    /** ...and in the month the last strike banked (0.7.133): what NationalAccounts' fifth term adds back, and since 0.7.136 the food, materials and luxuries terms too. */
    public double writtenOffStruck(Good g) {
        Double v = struckWrittenOff.get(g);
        return v == null ? 0 : v;
    }

    /** True from the load of a save that carried the month's trade in money alone until deriveCarriedTrade() has read it. */
    private boolean tradeToDerive;

    /**
     * ...AND FROM A SAVE BEFORE THE UNITS (0.7.63): the units out of the
     * money. A save from before 0.7.46 carries the month's trade only as the
     * ledger's money, each good's split home and abroad (Ledger.sold,
     * Ledger.bought), so its first haul read nothing: city2400's railway
     * hauled 2,515 t the month after its load, against 153,161 the month it
     * was saved in and 171,575 the month after. What crossed the border
     * crossed at the boundary price (GoodsMarket.exportPrice() and
     * importPrice() - every trade settles there), and by the end of the load
     * that price is back: the markets' exchange rate and the band the month
     * quoted. So the units are the money over the price, to the rounding of
     * one division: read against the units every later save carries - Jerus's
     * city as 0.7.49 saved it, and all three research cities a month on -
     * the two agree to two ulps, every good. Game's load path calls it last;
     * nothing reads the carried maps before Freight.haul() at the top of the
     * first month.
     */
    public void deriveCarriedTrade() {
        if (!tradeToDerive) return;
        tradeToDerive = false;
        if (markets == null) return;
        for (Map.Entry<Good, Split> e : pending.sold.entrySet()) {
            GoodsMarket m = markets.get(e.getKey());
            double price = m == null ? Double.NaN : m.exportPrice();
            if (e.getValue().abroad > 0 && price > 0) carriedExports.put(e.getKey(), e.getValue().abroad / price);
        }
        for (Map.Entry<Good, Split> e : pending.bought.entrySet()) {
            GoodsMarket m = markets.get(e.getKey());
            double price = m == null ? Double.NaN : m.importPrice();
            if (e.getValue().abroad > 0 && price > 0) carriedImports.put(e.getKey(), e.getValue().abroad / price);
        }
    }

    /* ===================================================================
       THE LEDGER

       Every sale and every purchase of the month in progress, by
       counterparty. Struck into the statement at the top of the next month
       and then cleared. SAVED, because a save is taken at the bottom of the
       month with a full ledger nobody has struck yet - the same reason the
       old handlers carried "month flows" in the save.
       =================================================================== */

    /**
     * One good's side of the month, in money, split by which side of the
     * border it cleared on.
     *
     * WHY MONEY PER GOOD AND NOT UNITS TIMES A PRICE. The ledger already keeps
     * unitsSold and unitsBought, and for a while the income statement's
     * breakdown could have been reconstructed from those against the market's
     * price. It would have been wrong twice over: a local sale and an export
     * clear at DIFFERENT prices in the same month, and the price on the market
     * is restruck before anybody draws a screen. What changed hands is on the
     * trade (Trade.value()), so it is booked from the trade.
     *
     * `abroad` reads as EXPORTED on the sold side and IMPORTED on the bought
     * side. One type rather than two because it is the same question - how
     * much of this line is the world - and the two sides of a statement should
     * answer it the same way.
     */
    public static final class Split {
        public double atHome;
        public double abroad;
        public double total() { return atHome + abroad; }
    }

    public static final class Ledger {
        /** Sold to local buyers - sectors, households, the city - in money. */
        public double localSales;
        /** Sold to the world. Zero-rated for the VAT. */
        public double exports;
        /** Revenue that is not a sale of a good: recognised building work, repairs billed. */
        public double otherRevenue;
        /** Bought from each local supplier, by the supplier's key: the input tax credit is at THEIR rate. */
        public final Map<String, Double> purchasesBySupplier = new LinkedHashMap<>();
        /** Bought from the world. Charged at the buyer's own rate. */
        public double imports;
        /** Units sold and bought, per good, for the accounts and the screens. */
        public final Map<Good, Double> unitsSold = new EnumMap<>(Good.class);
        public final Map<Good, Double> unitsBought = new EnumMap<>(Good.class);
        /**
         * And the same two in MONEY, split home and abroad. This is what the
         * income statement's Revenue and cost lines open into: which good the
         * money came from or went to, and how much of it crossed the border.
         * Jerus, 2026-09-16: "when you click on revenue or cogs, it expands and
         * shows the individual items".
         */
        public final Map<Good, Split> sold   = new EnumMap<>(Good.class);
        public final Map<Good, Split> bought = new EnumMap<>(Good.class);

        /**
         * ...and the part of the input line that is NOT a good, by name.
         *
         * A SERVICE HAS NO UNITS AND NO MARKET, so it can never appear in the
         * per-good breakdown above - and the moment anything in this game
         * billed one, the opened cost line stopped adding up to the closed
         * one. That is exactly the disclosure-that-discloses-nothing the
         * income statement refuses to draw: a total with parts under it that
         * do not come to the total.
         *
         * NAMED WHERE IT IS CHARGED rather than worked out later, which is the
         * lesson otherRevenue taught the hard way (see nameOtherRevenue): a
         * figure reconstructed by subtraction is a figure nobody can label, and
         * the label is the whole point of opening the line. Freight's rail
         * charge names itself "Rail freight" on the shipper's ledger as it is
         * raised. See billForService().
         */
        public final Map<String, Double> otherInputs = new LinkedHashMap<>();

        /**
         * ...and the parts of the EXPORTS that are not a good (FC2): the builders' spare points worked abroad, by name, as
         * they are sold (bookExportedService()). In exports, so in revenue, and in no good's split - so the opened revenue
         * line names them, or it would not add up to its own figure.
         */
        public final Map<String, Double> servicesSold = new LinkedHashMap<>();

        /**
         * ...AND STOCK IT PAID FOR EARLIER (0.7.8): an input drawn this month
         * out of stock the sector bought in an earlier month and paid cash for
         * then - the builders' material from scrapped plant, booked at what
         * they paid for it as they build with it (Construction.takeSalvage()).
         * A cost on the income statement, named in otherInputs like any input
         * that is not a market purchase, and NOT cash: the money left when the
         * stock was bought, so bank() adds it back and the cash moves by the
         * month's net income less nothing twice. See drawPaidStock().
         */
        public double paidEarlier;

        /**
         * ...AND BUILDINGS IT BOUGHT FROM ANOTHER BUSINESS, by the supplier's
         * key (0.7.19): the builders' contract work on its own premises and
         * the material escalation on it, as the builders bill them. Not an
         * input - it was paid for as a building (spentOnBuildings) - so not in
         * purchases(); held only so the sales tax on it is credited at the
         * SUPPLIER's rate, as real VAT credits capital property (see
         * EconomyManager.settleSalesTax()). A landlord's rebate on a new
         * rental home (revised) is held here too, as the share of the work
         * the rebate reaches (Game.settleSiteContracts()).
         */
        public final Map<String, Double> capitalBySupplier = new LinkedHashMap<>();

        public Split soldOf(Good g)   { return sold.computeIfAbsent(g, k -> new Split()); }
        public Split boughtOf(Good g) { return bought.computeIfAbsent(g, k -> new Split()); }
        /** Sold to households in particular - consumption, in the national accounts. */
        public double salesToHouseholds;
        /** The part of otherRevenue that is its old steel sold to the Scrap Yards (0.7.123, batch I4; sellOldMetal()), named apart at the strike. */
        public double oldMetalSold;
        /**
         * The part of otherRevenue that is upkeep sold to the city's services and the bank (HL1; sellUpkeep()), named apart at the strike;
         * its cash left the buyer's pool when it was booked and reaches this till at bank(), and MoneyAudit.pools() counts it in between.
         */
        public double upkeepSold;
        /** ...and the part of it paid on as an agent for others (HO1; bookUpkeepSold()), no sale of its own. */
        public double upkeepAsAgent;
        /** Household emergency-service receipts inside otherRevenue and salesToHouseholds (HC1). */
        public double householdServices;
        /** The bays Real Estate lets households, inside otherRevenue and salesToHouseholds (RES4; bookParkingLet()). */
        public double parkingLet;
        /**
         * What the households' settlement found nobody paid for of what this sector sold them (HL2, call 1; bookUnpaidSales()): a
         * positive amount, taken OFF otherRevenue as a credit note, named apart at the strike as UNPAID_SALES. The till banked the sale
         * at the strike before the settlement; it gives it back at the next bank(), and MoneyAudit.householdsInTransit() carries it
         * between.
         */
        public double unpaidSales;
        /**
         * ...the part of it on goods the sales tax never touches (HL2, REV-HL2: the landlords' rent; bookUnpaidSales(amount, true)): taken
         * off otherRevenue with the rest, so settleSalesTax() adds it back, a credit note reversing no tax that was never charged.
         */
        public double unpaidExempt;
        /**
         * What it pays the city this month for a service the city sells and
         * no business does (FR3, payTheCity()): the port dues. In inputs and
         * named in otherInputs, so the opened cost line adds up; in no
         * purchasesBySupplier, because the city is no supplier whose rate the
         * input credit is taken at.
         */
        public double paidToCity;

        public double purchases() {
            double total = imports;
            for (double v : purchasesBySupplier.values()) total += v;
            return total;
        }

        public double revenue() { return localSales + exports + otherRevenue; }

        void clear() {
            localSales = exports = otherRevenue = imports = salesToHouseholds = paidEarlier = 0;
            oldMetalSold = 0;
            upkeepSold = 0;
            upkeepAsAgent = 0;
            householdServices = 0;
            parkingLet = 0;
            unpaidSales = 0;
            unpaidExempt = 0;
            paidToCity = 0;
            purchasesBySupplier.clear();
            capitalBySupplier.clear();
            unitsSold.clear();
            unitsBought.clear();
            sold.clear();
            bought.clear();
            otherInputs.clear();
            servicesSold.clear();
        }

        /*
         * AND THE PER-GOOD MONEY SCALES WITH EVERYTHING ELSE. A figure in money
         * that a reform does not move is the twenty-third of its family in this
         * project; the units maps are deliberately NOT scaled, because a
         * kilogram is a kilogram through a redenomination and a dollar is not.
         */
        void scale(double s) {
            localSales *= s; exports *= s; otherRevenue *= s; imports *= s; salesToHouseholds *= s;
            paidEarlier *= s;
            oldMetalSold *= s;
            upkeepSold *= s;
            upkeepAsAgent *= s;
            householdServices *= s;
            parkingLet *= s;
            unpaidSales *= s;
            unpaidExempt *= s;
            paidToCity *= s;
            purchasesBySupplier.replaceAll((k, v) -> v * s);
            capitalBySupplier.replaceAll((k, v) -> v * s);
            for (Split x : sold.values())   { x.atHome *= s; x.abroad *= s; }
            for (Split x : bought.values()) { x.atHome *= s; x.abroad *= s; }
            otherInputs.replaceAll((k, v) -> v * s);
            servicesSold.replaceAll((k, v) -> v * s);
        }
    }

    /** A deep copy, because a Split is mutable and the ledger is cleared under it. */
    public static Map<Good, Split> copyOf(Map<Good, Split> from) {
        Map<Good, Split> out = new EnumMap<>(Good.class);
        if (from != null) for (Map.Entry<Good, Split> e : from.entrySet()) {
            Split x = new Split();
            x.atHome = e.getValue().atHome;
            x.abroad = e.getValue().abroad;
            out.put(e.getKey(), x);
        }
        return out;
    }

    private Ledger pending = new Ledger();

    public Ledger pending() { return pending; }

    /** A sale of this sector's, booked. Called by Markets for every fill. */
    protected void bookSale(Trade t) {
        if (t == null) return;
        if (t.isExport()) pending.exports += t.value();
        else {
            pending.localSales += t.value();
            if (Trade.HOUSEHOLDS.equals(t.buyer())) pending.salesToHouseholds += t.value();
        }
        pending.unitsSold.merge(t.good(), t.units(), Double::sum);
        Split line = pending.soldOf(t.good());
        if (t.isExport()) line.abroad += t.value(); else line.atHome += t.value();
        output(t.good());
        if (t.isExport()) outputs.get(t.good()).exported += t.units();
        else              outputs.get(t.good()).soldLocal += t.units();
    }

    /** A purchase of this sector's, booked. */
    protected void bookPurchase(Trade t) {
        if (t == null) return;
        // ...stock out of what the clearing lets it pay for (0.7.12 round 6).
        if (purchasesLeft != Double.POSITIVE_INFINITY && buysAhead(t.good())) {
            purchasesLeft = Math.max(0, purchasesLeft - t.value());
        }
        // ...and against the supplier that filled it, for its credit (0.7.44; see SupplierCredit).
        SupplierCredit credit = supplierCredit();
        if (credit != null && hasPantry(t.good())) credit.note(t.isImport() ? Trade.WORLD : t.seller(), t.good(), t.value());
        if (t.isImport()) pending.imports += t.value();
        else pending.purchasesBySupplier.merge(t.seller(), t.value(), Double::sum);
        pending.unitsBought.merge(t.good(), t.units(), Double::sum);
        Split line = pending.boughtOf(t.good());
        if (t.isImport()) line.abroad += t.value(); else line.atHome += t.value();
        Input in = input(t.good());
        if (t.isImport()) in.imported += t.units();
        else              in.boughtLocal += t.units();
    }

    /* =====================================================================
       BUY ONLY WHAT IT CAN PAY FOR (0.7.12, round 6)

       Jerus, 2026-09-25: "A firm short of credit cuts its inventory, as firms
       did in 1981-82: bank-dependent firms shed inventories much faster than
       those that were not (Kashyap, Lamont & Stein, 'Credit Conditions and
       the Cyclical Behavior of Inventories', QJE 109(3), 1994). A firm
       restocks only as far as its cash and the credit it can get reach.
       Default is kept for bills it cannot avoid: wages, interest, principal
       that fell due, and tax."

       WHAT IT CAN PAY FOR is handed to each buyer as the markets clear
       (Markets.clearMonth(), off EconomyManager.purchaseBudget()): its till
       as the next strike will find it before anything bought now - the cash,
       and what the month has booked in and out so far - less every bill the
       strike and the settle take first, plus what the settle could raise:
       its dollars abroad, the other sectors' bonds it holds, and the
       working-capital line up to MAX_LOAN_TO_ASSETS, inside the default
       point on its quarter, as round 5 left it.

       WHAT IT CAN AVOID is its STOCK - what it keeps on hand and restocks,
       its pantry goods (hasPantry()): a retailer's shelves, a kitchen's larder, the
       boutiques' cases, and every sector's fleet of vans and trains. When
       those orders will not all fit, each is cut in the same proportion
       (purchaseShare()), and none is filled past what is left at what a unit
       will actually cost it (purchasesLeft()).

       A MAKER'S INPUTS ARE NOT, IN THIS MODEL, and that is a finding rather
       than a preference. They are consumed as the month's output is made, and
       the output is the plant's capacity at its operating rate whatever it
       bought (getPlannedOutput(), produceStock()): nothing reads what came
       in. A maker that bought less would make just as much, out of nothing.
       So a maker's inputs are paid with what it cannot avoid - left out of
       its budget first, and bought in full - until output reads the inputs
       bought, which is a rule the model does not have (the project's
       the-firms-sell-bonds.md, section 4; "output needs its inputs" on the
       todo). The builders' material is not in the budget
       either: it is drawn as the sites' work is done, outside the clearing,
       and billed to whoever ordered the building inside the price that same
       work earns.

       WHAT IT CANNOT AVOID is untouched. Nothing here pays a bill: the strike
       still takes every one, and the settle's cash-flow test still reads the
       till, so a sector whose wages, interest, principal and tax outrun its
       cash and credit still defaults, on those.

       AND ITS SUPPLIERS' CREDIT, SINCE 0.7.44 (SupplierCredit): the grocers'
       suppliers let them have the month's stock on credit, up to a month of
       the sales they expect, repaid at the strike after out of that sale.
       It is added on top of the cash and the lender's credit and funds the
       orders it covers and nothing else (openPurchases(), purchaseShare(Good)):
       credit the shop can get, so the rule above still reads true.

       NOTHING ELSE IS NEW. A smaller purchase is simply less on the shelf,
       and every consequence is the model's existing rule's: a retailer's
       shorter shelf sells less when it runs short (serve(), sellOwnPriced()),
       and a smaller fleet lowers the van ratio and so the operating rate -
       less made, fewer served. Round 6 measured both (the project's
       the-firms-sell-bonds.md, section 4).
       ===================================================================== */

    /** What the clearing lets it spend, what is left of it, and the share of each order it funds - and of each order its suppliers' credit covers (0.7.44). Month-scoped: opened and closed inside the clearing, so never saved. */
    private double purchasesLeft = Double.POSITIVE_INFINITY;
    private double purchaseShare = 1, coveredShare = 1;
    /** The clearing's reading, for the screens and the playtest. */
    private double rPurchaseBudget = Double.POSITIVE_INFINITY, rOrderValue, rForgone;
    private final Map<Good, Double> rForgoneUnits = new EnumMap<>(Good.class);
    private final Map<Good, Double> rForgoneValue = new EnumMap<>(Good.class);

    /**
     * Opens the clearing's purchases: what it can pay for, against what its
     * orders would come to at what a unit costs to bring in
     * (GoodsMarket.landedPrice()). Infinite, as outside the clearing, when
     * nobody is asking.
     */
    public void openPurchases(double budget, double orderValue) {
        openPurchases(budget, orderValue, 0);
    }

    /**
     * ...and with what the orders its suppliers' credit covers would come to
     * (0.7.44; SupplierCredit), when it has one. The credit buys those and
     * nothing else: every order is funded the share of it that the till and
     * the lender cover, as before, and the covered orders the credit's room
     * on top - so the fleet is still bought only with the cash and the
     * lender's credit, and all of it together is never more than the budget.
     */
    public void openPurchases(double budget, double orderValue, double coveredValue) {
        rPurchaseBudget = budget;
        rOrderValue = Math.max(0, orderValue);
        rForgone = 0;
        rForgoneUnits.clear();
        rForgoneValue.clear();
        purchasesLeft = Double.isNaN(budget) ? Double.POSITIVE_INFINITY : Math.max(0, budget);
        purchaseShare = rOrderValue > purchasesLeft ? purchasesLeft / rOrderValue : 1;
        coveredShare = purchaseShare;
        SupplierCredit credit = supplierCredit();
        double room = credit == null ? 0 : Math.min(credit.openLimit(), purchasesLeft);
        if (room > 0 && rOrderValue > purchasesLeft - room) {
            purchaseShare = (purchasesLeft - room) / rOrderValue;
            coveredShare = coveredValue > 0 ? Math.min(1, purchaseShare + room / coveredValue) : purchaseShare;
        }
    }

    /** What it could pay for its stock with its power whole, and the share of each order that funds (PL1): struck as openPurchases() strikes its own, in a month its power is short. */
    private double wholePurse = Double.POSITIVE_INFINITY, wholePurchaseShare = 1;

    void openWholePurchases(double budget, double orderValue) {
        wholePurse = Double.isNaN(budget) ? Double.POSITIVE_INFINITY : Math.max(0, budget);
        wholePurchaseShare = orderValue > wholePurse ? wholePurse / orderValue : 1;
    }

    /** What it would have bought of a stock good with its power whole, of `order` units, as that good has cleared at `unit` each: the order's share, no further than what its other stock would have left of the purse. */
    protected final double wholePurchase(Good g, double order, double unit) {
        if (wholePurse == Double.POSITIVE_INFINITY || !(unit > 0)) return order;
        Input in = input(g);
        double others = Math.max(0, Math.max(0, rPurchaseBudget) - purchasesLeft - (in.boughtLocal + in.imported) * unit);
        if (purchaseShare > 0) others *= wholePurchaseShare / purchaseShare;
        return Math.min(order * wholePurchaseShare, Math.max(0, wholePurse - others) / unit);
    }

    /** ...and closes it: a purchase outside the clearing is not read against it. What it bought on its suppliers' credit is struck here (SupplierCredit.close()). */
    public void closePurchases() {
        purchasesLeft = Double.POSITIVE_INFINITY;
        purchaseShare = coveredShare = 1;
        SupplierCredit credit = supplierCredit();
        if (credit != null) credit.close();
    }

    /* =====================================================================
       ITS SUPPLIERS' CREDIT (0.7.44)

       A buyer whose suppliers wait a month for their money for its stock -
       the grocers, today (Retail.supplierCredit()) - keeps the ledger of it
       (SupplierCredit); every other sector has none, and is a supplier on
       somebody's. What it owes is a current liability on its balance sheet,
       what it is owed by its customers a current asset, and the strike's net
       a line of its cash flow. The money moves at the strike, both sides at
       once (EconomyManager.settleSupplierCredit()).
       ===================================================================== */

    /** The ledger of what this sector owes its suppliers for stock they let it have on credit, or null for a sector whose suppliers are paid at the strike. */
    public SupplierCredit supplierCredit() { return null; }

    /** What it owes its suppliers now: the next strike repays it. */
    public double getTradePayable() {
        SupplierCredit credit = supplierCredit();
        return credit == null ? 0 : credit.owedTotal();
    }

    /** What the buyers it supplied owe it now, for stock it let them have on credit: the next strike collects it. Nothing in a bare fixture. */
    public double getTradeReceivable() {
        if (game == null || game.getSectors() == null) return 0;
        double owed = 0;
        for (Sector s : game.getSectors().all()) {
            SupplierCredit credit = s.supplierCredit();
            if (credit != null) owed += credit.owedTo(key);
        }
        return owed;
    }

    /** What its suppliers' credit added to its till at the last strike: the stock it took on credit (what it repaid there is getTradeCreditRepaid()). */
    public double getTradeCreditTaken() {
        SupplierCredit credit = supplierCredit();
        return credit == null ? 0 : credit.takenTotal();
    }

    /** ...what it repaid there. */
    public double getTradeCreditRepaid() {
        SupplierCredit credit = supplierCredit();
        return credit == null ? 0 : credit.repaidTotal();
    }

    /**
     * What trade credit moved its till by at the last strike, net, in: the
     * credit it took less what it repaid, as a buyer; what it was repaid less
     * what it let its buyers have, as a supplier. The cash-flow statement's
     * line (SectorBooks.SectorMonth's tradeCredit).
     */
    public double getTradeCreditCash() {
        double moved = getTradeCreditTaken() - getTradeCreditRepaid();
        if (game == null || game.getSectors() == null) return moved;
        for (Sector s : game.getSectors().all()) {
            SupplierCredit credit = s.supplierCredit();
            if (credit != null) moved += credit.repaidTo(key) - credit.owedTo(key);
        }
        return moved;
    }

    /** The share of every order for stock the budget funds this clearing: 1 when they all fit. */
    public double purchaseShare() { return purchaseShare; }
    /** ...of an order for this good: more, for one its suppliers' credit covers (0.7.44). */
    public double purchaseShare(Good g) {
        SupplierCredit credit = supplierCredit();
        return credit != null && credit.covers(g) ? coveredShare : purchaseShare;
    }
    /** What is left of what it can pay for, in money. Infinite outside the clearing. */
    public double purchasesLeft() { return purchasesLeft; }

    /** Units of an order it did not place because it could not pay for them, and what they would have cost. */
    void noteForgone(Good g, double units, double value) {
        if (!(units > 0)) return;
        rForgoneUnits.merge(g, units, Double::sum);
        if (value > 0 && Double.isFinite(value)) {
            rForgone += value;
            rForgoneValue.merge(g, value, Double::sum);
        }
    }

    /** What the last clearing said it could pay for (infinite with nobody asking). */
    public double getPurchaseBudget() { return rPurchaseBudget; }
    /** ...what its orders came to, before the budget. */
    public double getOrderValue() { return rOrderValue; }
    /** ...and what it did not buy for want of cash and credit, in money. */
    public double getPurchasesForgone() { return rForgone; }
    /** ...of one good, in units. */
    public double getUnitsForgone(Good g) { return rForgoneUnits.getOrDefault(g, 0.0); }
    /** ...and in money. */
    public double getPurchasesForgone(Good g) { return rForgoneValue.getOrDefault(g, 0.0); }
    /** True when the last clearing's budget cut an order. */
    public boolean wasPurchaseLimited() { return rForgone > 0; }

    /**
     * What the shelf could not sell this month (0.7.12 round 6): customers the
     * counter and the staff could have served and the stock could not, in
     * what the sector sells, and their value at its price. A MEASUREMENT of
     * what a smaller purchase cost - the shops, the kitchens and the
     * boutiques note it as they sell, and nothing reads it back.
     */
    private double rShelfShort, rShelfShortValue;

    protected final void noteShelfShort(double units, double price) {
        rShelfShort = Math.max(0, units);
        rShelfShortValue = price > 0 && Double.isFinite(price) ? rShelfShort * price : 0;
    }

    public double getShelfShort()      { return rShelfShort; }
    public double getShelfShortValue() { return rShelfShortValue; }

    /** Revenue that is not a sale of a good, booked into the month. */
    protected final void bookOtherRevenue(double amount) {
        if (amount > 0 && Double.isFinite(amount)) pending.otherRevenue += amount;
    }

    /**
     * ...and its old steel, sold to the Scrap Yards (0.7.123, batch I4;
     * OldMetal): other revenue like any, the yards' input from it at the
     * same strike (they bill it to themselves - billForService() - so the
     * sales tax nets across the pair), and named apart on the income
     * statement as OldMetal.SOLD whatever the sector calls the rest of its
     * other revenue (strike()).
     */
    public final void sellOldMetal(double amount) {
        if (!(amount > 0) || !Double.isFinite(amount)) return;
        pending.otherRevenue += amount;
        pending.oldMetalSold += amount;
    }

    /** The name of the upkeep sold, in a statement's otherParts (HL1). */
    public static final String UPKEEP_SOLD = "Upkeep work";

    /** The name of the sales no household paid for, in a statement's otherParts, a negative part (HL2, call 1; bookUnpaidSales()). */
    public static final String UNPAID_SALES = "Sales nobody paid for";

    /** Named household service receipts, with no physical seat-service good sold (HC1). */
    public static final String HOUSEHOLD_SERVICES = "Household emergency services";

    /** Non-good household receipts: one revenue entry, tagged as consumption and named at the strike. */
    protected final void bookHouseholdServices(double amount) {
        if (!(amount > 0) || !Double.isFinite(amount)) return;
        pending.otherRevenue += amount;
        pending.salesToHouseholds += amount;
        pending.householdServices += amount;
    }

    /** The name of the bays Real Estate lets households, in a statement's otherParts (RES4). */
    public static final String PARKING_LET = "Parking let";

    /** RES4: the bays let households, booked like household services: other revenue tagged as consumption, named at the strike. */
    protected final void bookParkingLet(double amount) {
        if (!(amount > 0) || !Double.isFinite(amount)) return;
        pending.otherRevenue += amount;
        pending.salesToHouseholds += amount;
        pending.parkingLet += amount;
    }

    /**
     * ...and upkeep sold (HL1; BusinessServices.sellUpkeep()): other revenue
     * like any, named apart on the income statement as UPKEEP_SOLD whatever
     * the sector calls the rest of its other revenue (strike()). The buyer's
     * cash has already left its pool; this till gets it at bank(), and the
     * audit counts it in between (MoneyAudit.pools()).
     */
    protected final void bookUpkeepSold(double amount) { bookUpkeepSold(amount, 0); }

    /**
     * ...of which `asAgent` is a bill of somebody else's it paid on the buyer's account and is paid back, at cost (HO1; Real Estate for its
     * owners): that supplier's sale, taxed where that supplier sold it, and no sale of this sector's (EconomyManager.settleSalesTax()).
     */
    protected final void bookUpkeepSold(double amount, double asAgent) {
        if (!(amount > 0) || !Double.isFinite(amount)) return;
        pending.otherRevenue += amount;
        pending.upkeepSold += amount;
        pending.upkeepAsAgent += Math.max(0, Math.min(amount, asAgent));
    }

    /**
     * ...and a price given back (0.7.19): the builders' refund of material
     * escalation to an owner whose material cost less when it was drawn than
     * its quote allowed. Less revenue in the month it is given, as a price
     * reduction is - see Game, MATERIAL AT THE PRICE WHEN IT IS USED.
     */
    protected final void bookRevenueRefund(double amount) {
        if (amount > 0 && Double.isFinite(amount)) pending.otherRevenue -= amount;
    }

    /**
     * ...AND A SALE NOBODY PAID FOR (HL2, call 1, 2026-12-10): a credit note. The strike banks the month's sales to households
     * before the households settle them, and what the settlement finds no household could fund (or no household was there to
     * pay) was never paid: until HL2 it stayed in the till as money no savings had held, the households' "Unfunded" line, about
     * 1% of the 1900 city's GDP over months 240-900. Less revenue on the next statement, so less VAT and profit tax on it, and the
     * cash goes back out of the till at that bank(); MoneyAudit carries it until then (householdsInTransit()) and strikes it
     * ("- sectors SalesUnpaid"). Game.syncHouseholdAccounts() books each bill's share on its own seller (REV-HL2): the shopping and
     * the fuel on Retail, the rent and the bays on Real Estate.
     */
    public final void bookUnpaidSales(double amount) {
        bookUnpaidSales(amount, false);
    }

    /**
     * ...of goods the sales tax never touches when `exempt` (REV-HL2: the landlords' rent, Good.taxExempt()): the same credit note,
     * and the part named apart (Ledger.unpaidExempt) so the tax adds it back, as it never charged it.
     */
    public final void bookUnpaidSales(double amount, boolean exempt) {
        if (!(amount > 0) || !Double.isFinite(amount)) return;
        pending.otherRevenue -= amount;
        pending.unpaidSales += amount;
        if (exempt) pending.unpaidExempt += amount;
    }

    /**
     * A SERVICE BOUGHT FROM ANOTHER BUSINESS IN THE CITY, billed by the
     * business that performed it. Today: Freight's rail freight, haulage and
     * port handling (sectors.Freight, sectors.Haulage, sectors.PortDivision),
     * old metal (OldMetal.LINE) and the builders' salvage cut (sectors.Forestry).
     *
     * PUBLIC, AND ON THE PAYER, because the biller raises it: the railway walks
     * the shippers whose goods it moved and puts a line on each of their
     * ledgers, exactly as the builders put a repair bill on every owner of a
     * standing building. The one difference from a repair is that this one is
     * an INPUT rather than an expense of its own, and it belongs there: freight
     * on what a business buys and ships is cost of sales in every set of books
     * there has ever been.
     *
     * INTO purchasesBySupplier AS WELL, and that is not bookkeeping tidiness -
     * it is what makes the VAT come out right for free. The input credit is
     * taken at THE SUPPLIER's rate, the supplier remits on the same figure as
     * output tax, and a service invoice between two registered businesses nets
     * to nothing across the pair. Nothing had to be written for that; the
     * ledger already worked that way for goods.
     *
     * AND NO CASH MOVES HERE. Nothing in this class moves cash until bank(),
     * which settles the whole month at net income - so the payer's cash falls
     * by this and the biller's rises by it, in the same strike, and the money
     * audit sees a domestic transfer that nets to zero. See bank().
     */
    public final void billForService(String supplier, String what, double amount) {
        if (!(amount > 0) || !Double.isFinite(amount)) return;
        if (supplier != null) pending.purchasesBySupplier.merge(supplier, amount, Double::sum);
        pending.otherInputs.merge(what == null ? "Services" : what, amount, Double::sum);
    }

    /**
     * A DUE PAID TO THE CITY (FR3, docs/queue/FR3.md 3; the port dues): an
     * operating cost on the input line, named, whose cash goes to the treasury
     * and not to a business. No cash moves here: bank() settles the month at
     * net income, so this sector's cash falls by it at the strike and the
     * treasury takes it in the same month's tax income
     * (EconomyManager.getPortDues()) - a pool paying a pool, and the money
     * audit sees both. NOT billForService(): the city is no supplier in
     * purchasesBySupplier, so no input credit is taken at its rate; NOT the
     * property tax: that is struck below the operating line and is the
     * sector's whole assessed roll.
     */
    protected final void payTheCity(String what, double amount) {
        if (!(amount > 0) || !Double.isFinite(amount)) return;
        pending.paidToCity += amount;
        pending.otherInputs.merge(what == null ? "Dues" : what, amount, Double::sum);
    }

    /**
     * A building bought from another business in the city (0.7.19): the
     * builders' work on this sector's own premises, billed as they do it, and
     * any escalation on it - negative for a refund. Recorded only so the
     * sales tax on it is credited back (Ledger.capitalBySupplier); the money
     * moved when it was paid for, as a building.
     */
    public final void recordCapitalPurchase(String supplier, double amount) {
        if (supplier == null || !Double.isFinite(amount) || amount == 0) return;
        pending.capitalBySupplier.merge(supplier, amount, Double::sum);
    }

    /**
     * An input drawn from stock the sector paid for in an earlier month, at
     * what it paid (0.7.8): a cost this month, named, and no cash - see
     * Ledger.paidEarlier.
     */
    protected final void drawPaidStock(String what, double cost) {
        if (!(cost > 0) || !Double.isFinite(cost)) return;
        pending.paidEarlier += cost;
        pending.otherInputs.merge(what == null ? "Stock" : what, cost, Double::sum);
    }

    /*
     * ...AND ONE BOUGHT FROM THE WORLD WITH NO GOOD BEHIND IT was the
     * railway's fuel, through a method of its own (bookImportedService),
     * from the day the railway ran
     * until oil was a good. Jerus: "for now, its just a cost item, so make the
     * basic structure for oil cost even tho its not currently in place." Its
     * comment said the day OIL existed the same number would become a good
     * bought on an ordinary market and the call would go away; it went in
     * 0.7.62 (batch K), when the railway began drawing FUEL (Freight.haul()).
     */

    /** Imported patent rent, banked with this month's other service inputs (R2c). */
    public final void bookLicenceFee(double amount) {
        bookImportedService(LicenceFees.IP_CHARGES, amount);
    }

    /**
     * ...AND ONE AGAIN SINCE 0.7.91 (batch O10; spec-oil 2.7): the shuttle
     * tankers that take a platform's crude ashore, a service the world's
     * ships sell with no good behind it. Bought from the world, so an
     * import (Ledger.imports) - the money audit's "- <sector> Imports", the
     * sales tax charged on imports and credited back as on any - and named
     * on the input line as it is charged (Ledger.otherInputs). No cash moves
     * here: bank() settles the month at net income, as for every input.
     */
    protected final void bookImportedService(String what, double amount) {
        if (!(amount > 0) || !Double.isFinite(amount)) return;
        pending.imports += amount;
        pending.otherInputs.merge(what == null ? "Services" : what, amount, Double::sum);
    }

    /**
     * ...and one SOLD to the world with no good behind it (FC2): the builders' spare points worked abroad
     * (sectors.Construction.sellPointsAbroad()). An export (Ledger.exports): revenue, the money audit's "+ <sector>
     * Exports" and the national accounts' exports, as any sale abroad, with no good's line beside it: named instead
     * (`what`, Ledger.servicesSold), so the opened revenue line adds up. No cash moves here: bank() settles the month at
     * net income, as for every sale.
     */
    protected final void bookExportedService(String what, double amount) {
        if (!(amount > 0) || !Double.isFinite(amount)) return;
        pending.exports += amount;
        pending.servicesSold.merge(what == null ? "Services" : what, amount, Double::sum);
    }

    /* ===================================================================
       THE STATEMENT
       =================================================================== */

    /**
     * The month's figures, as the statement was struck. Read by SectorBooks,
     * the screens and the checks; written by strike() and bank() only.
     */
    public static final class Statement {
        public double revenue, inputs, payroll, electricity, water, maintenance;
        public double operatingIncome, interest, propertyTax, salesTax, preTaxIncome, profitTax, netIncome;
        /** The two halves of revenue, for the accounts. */
        public double localSales, exports, otherRevenue, salesToHouseholds;
        /** The two halves of inputs, for the accounts and the audit. */
        public double localPurchases, imports;
        public Map<String, Double> purchasesBySupplier = new LinkedHashMap<>();
        /**
         * Revenue and the cost of sales BY GOOD, each split home and abroad -
         * what the income statement's two biggest lines open into. Copied from
         * the ledger at strike() and, like every other figure here, written by
         * strike() and bank() only.
         */
        public Map<Good, Split> sold   = new EnumMap<>(Good.class);
        public Map<Good, Split> bought = new EnumMap<>(Good.class);
        /**
         * And the parts of otherRevenue that have names - the builders' work
         * recognised and repairs billed. Frozen here at strike() for the same
         * reason everything else on this class is: it describes the month that
         * closed, not the one running. See Sector.nameOtherRevenue().
         */
        public Map<String, Double> otherParts = new LinkedHashMap<>();
        /** The part of the upkeep sold it paid on as an agent (HO1; Ledger.upkeepAsAgent): no sale of its own, so no sales tax of its own. */
        public double upkeepAsAgent;
        /** The part of the sales nobody paid for (UNPAID_SALES) that was exempt from the sales tax (HL2, REV-HL2; Ledger.unpaidExempt): settleSalesTax() adds it back. */
        public double unpaidExempt;
        /**
         * ...and the parts of the INPUT line that are not a good: haulage on
         * the shippers' books, fuel on the railway's. Copied from the ledger
         * at strike() like everything else here. See Ledger.otherInputs.
         */
        public Map<String, Double> otherInputs = new LinkedHashMap<>();
        /** ...and the parts of the exports that are not a good, by name (FC2; Ledger.servicesSold): in exports and revenue, beside the goods sold. */
        public Map<String, Double> servicesSold = new LinkedHashMap<>();
        /** The part of inputs drawn from stock paid for in an earlier month - see Ledger.paidEarlier. In inputs, and added back to the cash at bank(). */
        public double paidEarlier;
        /** What its borrowing cost it up front, the month's share of each over its debt's life (0.7.102, A16): a cost before the profit tax, paid when it borrowed, so added back to the cash at bank(). See Sector, WHAT ITS BORROWING COST IT UP FRONT. */
        public double borrowingCosts;
        /** Buildings bought from other businesses this month, by supplier (0.7.19) - see Ledger.capitalBySupplier. */
        public Map<String, Double> capitalBySupplier = new LinkedHashMap<>();
        /**
         * The sales tax credited back on them (0.7.19): inside the net the
         * ledger settled, and NOT in salesTax - it was capitalised with the
         * building, not expensed, so crediting it through the tax line would
         * have made it profit, taxed. bank() hands it to the cash apart, and
         * the month's building spending is net of it (Game, after the strike).
         */
        public double capitalTaxCredit;
        /**
         * What it sold the grid of the power its works make past their own
         * draws (0.7.112, batch I2; spec-materials 2.8): the surplus at the
         * tariff, IN REVENUE - so every line the books strike from revenue
         * adds up with it - and outside the sales (localSales, exports,
         * otherRevenue), so the sales tax and the sales by good never see it:
         * the utility buys it as the sectors buy their power from it, untaxed.
         * Nothing for every sector until a works makes power.
         */
        public double powerSold;
        /** The coupon on its dollars abroad (HD1, HD2): a line of finance income BELOW the operating line and inside preTaxIncome, so the profit tax and the dividend see it. It is inside netIncome but NOT cash: it is kept abroad, so bank() takes it out of what it puts in the till, and the till pays the tax on it and receives none of it. Not revenue, not otherRevenue, not in the sales-tax base. */
        public double foreignIncome;

        void scale(double s) {
            revenue *= s; inputs *= s; payroll *= s; electricity *= s; water *= s; maintenance *= s;
            paidEarlier *= s;
            borrowingCosts *= s;
            powerSold *= s;
            foreignIncome *= s;
            operatingIncome *= s; interest *= s; propertyTax *= s; salesTax *= s;
            preTaxIncome *= s; profitTax *= s; netIncome *= s;
            localSales *= s; exports *= s; otherRevenue *= s; salesToHouseholds *= s;
            localPurchases *= s; imports *= s; capitalTaxCredit *= s;
            purchasesBySupplier.replaceAll((k, v) -> v * s);
            capitalBySupplier.replaceAll((k, v) -> v * s);
            for (Split x : sold.values())   { x.atHome *= s; x.abroad *= s; }
            for (Split x : bought.values()) { x.atHome *= s; x.abroad *= s; }
            otherParts.replaceAll((k, v) -> v * s);
            upkeepAsAgent *= s;
            unpaidExempt *= s;
            otherInputs.replaceAll((k, v) -> v * s);
            servicesSold.replaceAll((k, v) -> v * s);
        }
    }

    private final Statement statement = new Statement();

    public Statement statement() { return statement; }

    /** Pre-tax, before the profit tax. What the loss counter and the subsidy judge. */
    public double getNetIncome() { return statement.preTaxIncome; }

    /** What the city collects from it this month. Floored at zero: a loss earns no refund. */
    public double getProfitTax() { return statement.profitTax; }

    /**
     * Strikes the month WITHOUT the sales tax and without banking: the ledger
     * is read into the statement, and the VAT is struck from these figures
     * next, by SalesTaxLedger, and cannot be known while they are written.
     */
    public void strike() {
        Statement s = statement;
        s.localSales = pending.localSales;
        s.exports = pending.exports;
        s.otherRevenue = pending.otherRevenue;
        s.salesToHouseholds = pending.salesToHouseholds;
        s.revenue = pending.revenue();
        // ...and the power its works sold the grid (0.7.112): added only when there is some, as a zero added is not always nothing (bank()).
        s.powerSold = getPowerSoldValue();
        if (s.powerSold != 0) s.revenue += s.powerSold;
        s.imports = pending.imports;
        s.localPurchases = pending.purchases() - pending.imports;
        s.purchasesBySupplier = new LinkedHashMap<>(pending.purchasesBySupplier);
        s.capitalBySupplier = new LinkedHashMap<>(pending.capitalBySupplier);
        s.capitalTaxCredit = 0;
        s.sold = copyOf(pending.sold);
        s.bought = copyOf(pending.bought);
        s.otherInputs = new LinkedHashMap<>(pending.otherInputs);
        s.servicesSold = new LinkedHashMap<>(pending.servicesSold);
        s.paidEarlier = pending.paidEarlier;
        s.inputs = pending.purchases() + pending.paidEarlier;
        // ...and what it paid the city (FR3), added only when there is some: a zero added is not always nothing.
        if (pending.paidToCity != 0) s.inputs += pending.paidToCity;
        // LAST, because nameOtherRevenue() reads s.otherRevenue above it.
        if (pending.oldMetalSold != 0 || pending.upkeepSold != 0 || pending.householdServices != 0 || pending.parkingLet != 0
                || pending.unpaidSales != 0) {
            // ...its old steel sold named apart (0.7.123, sellOldMetal()) and its upkeep sold (HL1,
            // sellUpkeep()): the sector names the rest, then the whole is put back. The sales nobody paid for (HL2) were taken off.
            s.otherRevenue = pending.otherRevenue - pending.oldMetalSold - pending.upkeepSold - pending.householdServices - pending.parkingLet
                    + pending.unpaidSales;
            s.otherParts = nameOtherRevenue();
            s.otherRevenue = pending.otherRevenue;
            if (pending.oldMetalSold != 0) s.otherParts.merge(OldMetal.SOLD, pending.oldMetalSold, Double::sum);
            if (pending.upkeepSold != 0) s.otherParts.merge(UPKEEP_SOLD, pending.upkeepSold, Double::sum);
            s.upkeepAsAgent = pending.upkeepAsAgent;
            if (pending.householdServices != 0) s.otherParts.merge(HOUSEHOLD_SERVICES, pending.householdServices, Double::sum);
            // RES4: the bays let, named apart as the household services are.
            if (pending.parkingLet != 0) s.otherParts.merge(PARKING_LET, pending.parkingLet, Double::sum);
            // HL2: ...and the sales nobody paid for, a negative part, and of them the exempt (REV-HL2), which the sales tax adds back.
            if (pending.unpaidSales != 0) s.otherParts.merge(UNPAID_SALES, -pending.unpaidSales, Double::sum);
            s.unpaidExempt = pending.unpaidExempt;
        } else {
            s.otherParts = nameOtherRevenue();
        }
        s.payroll = getPayroll();
        s.electricity = getElectricityCost();
        s.water = getWaterCost();
        s.maintenance = maintenanceExpense;
        s.operatingIncome = s.revenue - s.inputs - s.payroll - s.electricity - s.water - s.maintenance;
        s.interest = interestExpense;
        // ...and what its borrowing cost it up front, each over its debt's life (0.7.102, A16).
        s.borrowingCosts = expenseBorrowingCosts();
        s.propertyTax = propertyTaxExpense;
        s.salesTax = 0;
        // ...and the coupon on its dollars abroad, kept there (HD1, HD2): added only when there is one, as a zero added is not always nothing.
        s.foreignIncome = foreignIncome;
        double earned = s.foreignIncome != 0 ? s.operatingIncome + s.foreignIncome : s.operatingIncome;
        s.preTaxIncome = earned - s.interest - s.borrowingCosts - s.propertyTax;
        s.profitTax = Math.max(s.preTaxIncome * taxRate, 0);
        s.netIncome = s.preTaxIncome - s.profitTax;
    }

    /**
     * ...and banks it, once the sales tax is known.
     *
     * The profit tax is struck AFTER the VAT, which is what real accounting
     * does: revenue is booked net of VAT, so the tax authority never taxes
     * a remittance as profit. What lands in cash is net of both. The ledger
     * is then cleared for the month that is starting.
     */
    public void bank(double salesTaxRemitted) {
        bank(salesTaxRemitted, 0);
    }

    /**
     * ...with the part of that net which is the tax credited back on
     * buildings it bought (0.7.19): remitted net of it, but charged on the
     * statement without it, and handed to the cash apart - see
     * Statement.capitalTaxCredit.
     */
    public void bank(double salesTaxRemitted, double capitalTaxCredit) {
        beforeBank();
        Statement s = statement;
        s.capitalTaxCredit = capitalTaxCredit;
        // ...added only when there is one: a zero added is not always nothing
        // in floating point (-0.0 + 0.0 is 0.0), and a month with no credit
        // is struck exactly as it was before there were any.
        s.salesTax = capitalTaxCredit != 0 ? salesTaxRemitted + capitalTaxCredit : salesTaxRemitted;
        double earned = s.foreignIncome != 0 ? s.operatingIncome + s.foreignIncome : s.operatingIncome;
        s.preTaxIncome = earned - s.interest - s.borrowingCosts - s.propertyTax - s.salesTax;
        // HC1's broker reserves the receipt's VAT and imports the rest: its
        // margin is zero. Cancelling those doubles can leave a few ulps that
        // would issue an entire company in one price unit and none in another.
        // Normalize only arithmetic dust, never a real tax change or margin;
        // the money audit's tolerance and every cash-flow check stay unchanged.
        if (pending.householdServices > 0 && pending.oldMetalSold == 0
                && s.localSales == 0 && s.exports == 0 && s.payroll == 0
                && s.electricity == 0 && s.water == 0 && s.maintenance == 0
                && s.interest == 0 && s.borrowingCosts == 0 && s.propertyTax == 0 && s.foreignIncome == 0) {
            double scale = Math.max(Math.abs(s.revenue), Math.max(Math.abs(s.inputs), Math.abs(s.salesTax)));
            if (Double.isFinite(scale) && Math.abs(s.preTaxIncome) <= 8 * Math.ulp(scale)) s.preTaxIncome = 0;
        }
        s.profitTax = Math.max(s.preTaxIncome * taxRate, 0);
        s.netIncome = s.preTaxIncome - s.profitTax;
        // ...less nothing twice: stock paid for when it was bought is a cost
        // this month and no cash this month (Ledger.paidEarlier); and the tax
        // credited back on a building is cash back on the building.
        cash += s.netIncome + s.paidEarlier;
        // ...the coupon on its dollars abroad is in the profit and stays abroad (HD2): payCoupons() grew the dollars by it, so the till pays its tax and receives none of it.
        if (s.foreignIncome != 0) cash -= s.foreignIncome;
        if (s.capitalTaxCredit != 0) cash += s.capitalTaxCredit;
        // ...and what its borrowing cost it up front was paid when it borrowed (0.7.102): a cost now, no cash now.
        if (s.borrowingCosts != 0) cash += s.borrowingCosts;
        pending.clear();
        rShelfShort = rShelfShortValue = 0;
        // ...the month's write-offs kept past the rows, for the accounts (0.7.133): WHAT A MONTH WROTE OFF, PAST ITS STRIKE.
        struckWrittenOff.clear();
        for (Good g : Good.values()) {
            double lost = unitsWrittenOff(g);
            if (lost > 0) struckWrittenOff.put(g, lost);
        }
        carriedWrittenOff.clear();
        // The rows cleared here lose the draws made before the strike; Markets.rowDrawsBeforeStrike() puts the sellers' back (FW5, 2026-10-25).
        for (Output o : outputs.values()) {
            o.soldLocal = 0; o.exported = 0; o.writtenOff = 0; o.offered = 0; o.withheld = 0;
        }
        for (Input in : inputs.values()) {
            in.bid = 0; in.boughtLocal = 0; in.imported = 0;
        }
        carriedExports.clear();
        carriedImports.clear();
        carriedBoughtLocal.clear();
        afterBank();
    }

    /** A sector with something to clear when its month is banked says so here. */
    protected void afterBank() { }

    /**
     * ...and one with something to keep of the month's rows before they are
     * cleared (A5, 0.7.46): called first in bank(), while every row is still
     * the month being struck. The mirror of afterBank().
     */
    protected void beforeBank() { }

    /**
     * The struck month, put back on load, so the first month back reads the
     * same as the one before it and the loss counter sees what it saw.
     */
    public void restoreStatement(Statement saved) {
        if (saved == null) return;
        Statement s = statement;
        s.revenue = saved.revenue; s.inputs = saved.inputs; s.payroll = saved.payroll;
        s.electricity = saved.electricity; s.water = saved.water; s.maintenance = saved.maintenance;
        s.operatingIncome = saved.operatingIncome; s.interest = saved.interest;
        s.propertyTax = saved.propertyTax; s.salesTax = saved.salesTax;
        s.preTaxIncome = saved.preTaxIncome; s.profitTax = saved.profitTax; s.netIncome = saved.netIncome;
        s.localSales = saved.localSales; s.exports = saved.exports; s.otherRevenue = saved.otherRevenue;
        s.salesToHouseholds = saved.salesToHouseholds;
        s.localPurchases = saved.localPurchases; s.imports = saved.imports;
        s.purchasesBySupplier = saved.purchasesBySupplier == null
                ? new LinkedHashMap<>() : new LinkedHashMap<>(saved.purchasesBySupplier);
        s.sold = copyOf(saved.sold);
        s.bought = copyOf(saved.bought);
        s.otherParts = saved.otherParts == null
                ? new LinkedHashMap<>() : new LinkedHashMap<>(saved.otherParts);
        s.upkeepAsAgent = saved.upkeepAsAgent;
        s.unpaidExempt = saved.unpaidExempt;
        s.otherInputs = saved.otherInputs == null
                ? new LinkedHashMap<>() : new LinkedHashMap<>(saved.otherInputs);
        // ...a statement saved before FC2 named none (null): it sold none.
        s.servicesSold = saved.servicesSold == null
                ? new LinkedHashMap<>() : new LinkedHashMap<>(saved.servicesSold);
        s.paidEarlier = saved.paidEarlier;
        s.borrowingCosts = saved.borrowingCosts;
        s.capitalBySupplier = saved.capitalBySupplier == null
                ? new LinkedHashMap<>() : new LinkedHashMap<>(saved.capitalBySupplier);
        s.capitalTaxCredit = saved.capitalTaxCredit;
        s.powerSold = saved.powerSold;
        s.foreignIncome = saved.foreignIncome;
    }

    /* ===================================================================
       THE MONTH AT THE BOTTOM - HOOKS Markets CALLS

       Defaults make a factory: it makes what it can sell, stocks what keeps,
       exports what the city will not take, and buys its inputs for what it
       will make, at the operating rate (THE ORDER). A sector that is not a
       factory overrides.
       =================================================================== */

    /**
     * How many months of local demand a maker holds in stock before it
     * idles. Two: enough to ride a bad month without a shortage, not enough
     * to set the price by flooding. IndustrialHandler's figure.
     */
    public static final double STOCK_MONTHS = 2;

    /** Above this share of warehouse room a maker clears stock even at a loss. */
    public static final double DUMP_THRESHOLD = .8;

    /**
     * What the city will want of a good this month, for planning output.
     *
     * The market's last strike: what buyers intended to take. A maker plans
     * against demand that does not depend on what it did last month, or a
     * throttle driven off its own sales deadlocks - zero output makes zero
     * purchases makes zero output. Nobody has told a new market anything, so
     * a maker with no signal fills its shed to the dump line only when its
     * output can sell for at least the inputs it costs, then stops (CPB1).
     */
    protected double plannedDemand(Good g) {
        GoodsMarket m = markets == null ? null : markets.get(g);
        return m == null ? 0 : m.getDemand();
    }

    /**
     * What it will make of a stockable good this month for the home market:
     * nameplate at today's rate, or what brings the stock to STOCK_MONTHS of
     * demand, whichever is less. THE FIGURE THE MARKET IS PRICED ON - a
     * market is priced on what comes to it, not on what could.
     */
    public double getPlannedOutput(Good g) {
        double nameplate = madeAtRate(g);
        // ...less what it uses of it itself (0.7.112, CAPTIVE USE): the market sees the rest.
        if (captive(g)) nameplate = Math.max(0, nameplate - captiveUnits(g));
        if (!g.stockable()) return nameplate;
        double demand = plannedDemand(g);
        // CPB1: an undemanded buffer must cover its feed at the price it can
        // sell for. Use the recipe's current input cost, including captive
        // inputs and co-products; actual home and captive demand keep running.
        // CPB2: a NaN price never authorises the feed (bufferSalePrice()).
        if (!(demand > 0) && markets != null) {
            GoodsMarket market = markets.get(g);
            if (market != null && bufferSalePrice(market) < flowCostPerUnit(g)) return 0;
        }
        double target = demand > 0
                ? demand * STOCK_MONTHS
                : getStockCapacity(g) * DUMP_THRESHOLD;
        return Math.max(0, Math.min(nameplate, target - getStock(g)));
    }

    /**
     * What a unit of an undemanded buffer can sell for, for the buffer gate in
     * getPlannedOutput() (CPB2): its net export price where the world buys the
     * good, and nothing where it does not. WHY: VANS, TRUCKS, ROLLING_STOCK and
     * LUXURIES have no world buyer, so their net export price is NaN, and
     * `NaN < cost` is false: the gate never refused, and a van plant nobody had
     * asked for filled its shed toward the dump line on imported machinery, for
     * a good whose only outlet is a home demand the market had not shown. A city
     * that does ask for vans is served by the demand branch, at STOCK_MONTHS of
     * cover, from the next strike (★ CPB2: nothing, not the local price, which
     * with no demand is a price nobody paid).
     */
    static double bufferSalePrice(GoodsMarket market) {
        double net = market.netExportPrice();
        return Double.isFinite(net) ? net : 0;
    }

    /**
     * What its plant could make of a stockable good this month: its nameplate
     * at today's rate - the figure getPlannedOutput(), getExportBoundOutput()
     * and produceStock() start from. A sector whose stockable good the ground
     * limits says so here (0.7.126, batch I6: Coal Mining's coals, which are
     * stockable, so the flow goods' groundLimit() never reaches them - its
     * month's coal is what its mines can dig, sectors.CoalMining.lift(); and
     * since 0.7.133 Copper Mining's cathode, its leach plants' lift).
     */
    protected double madeAtRate(Good g) {
        return getCapacity(g) * getOperatingRate();
    }

    /**
     * Nameplate the city cannot eat, made for export instead - if the export
     * price clears the marginal cost of running the line, which is the
     * energy and water and nothing else: the staff are paid either way.
     */
    public double getExportBoundOutput(Good g) {
        if (!g.exportable() || markets == null) return 0;
        double nameplate = madeAtRate(g);
        if (captive(g)) nameplate = Math.max(0, nameplate - captiveUnits(g));
        double spare = Math.max(0, nameplate - getPlannedOutput(g));
        if (spare <= 0) return 0;
        double net = markets.get(g).netExportPrice();
        /*
         * CPB2: WHILE THE MONTH'S FEED IS ORDERED (planOrders()), the ship's
         * line must also cover its recipe's inputs - flowCostPerUnit(), the
         * cost the buffer gate in getPlannedOutput() reads - and not only its
         * share of the joint bill by sales value (costShareOf()). That share
         * charged cathode beside a rod mill less than its own anode, so the
         * buffer the gate refused came back here as export spare, forecastOrder()
         * saw a full run, and the anode was imported to ship cathode below its
         * cost. Once the feed is in (committed, or bought for a forecast that
         * ran high) it is sunk, and the line ships at the marginal cost as
         * before; a sector that does not order for what it makes (the refiners'
         * crude is the run's) never reaches this.
         */
        if (deciding && !(net >= flowCostPerUnit(g))) return 0;
        return net >= getMarginalCostPerUnit(g) ? spare : 0;
    }

    /**
     * Break-even per unit this month: everything the line costs over what it
     * makes. The decision to BUILD is judged against this.
     */
    public double getCostPerUnit(Good g) {
        double output = getCapacity(g) * getOperatingRate();
        if (output <= 0) return Double.MAX_VALUE;
        return (getPayroll() + getElectricityCostAtRun() + getWaterCost() + maintenanceExpense
                + inputCostAtRate()) * costShareOf(g) / output;
    }

    /* =====================================================================
       WHOSE COST IS IT, WHEN ONE LINE MAKES TWO THINGS

       A sector's payroll, power, water and input bill are JOINT: one crew,
       one meter, one delivery of crops, and whatever comes off the end of the
       line. Both methods here used to divide that whole bill by ONE good's
       output - which is right, and only right, while a sector makes one good.

       IT WAS FOUND BY A BAKERY AND IT WAS NEVER ONLY THE BAKERY'S. An oven
       drafted making BREAD and BAKERY was charged its entire cost twice over,
       once against each, so neither output cleared its own marginal cost and
       NOTHING WAS MADE: 858,000kg of nameplate capacity and zero produced,
       while the city imported bread beside it. No exception, no harness, no
       log line.

       AND THEN THE GUARD WRITTEN FOR IT PRINTED THE REAL SCOPE. Every BUILDING
       in this game makes one good, which is what made the bakery look like a
       new path - but these are SECTOR methods, and three sectors have made
       more than one good for some time: Business Services makes THREE,
       Manufacturing TWO, Industry two again now. Every one of them has been
       charging each of its goods the whole line's payroll, power, water and
       inputs since the day it shipped. The bakery was the first line where
       that was fatal rather than merely wrong.

       THE SPLIT IS BY RELATIVE SALES VALUE, which is what an accountant does
       with a joint product and is the only split that cannot make one output
       look profitable by making the other look absurd. Each good's share is
       its nameplate revenue over the line's.

       A SECTOR WITH ONE OUTPUT RETURNS EXACTLY 1.0 AND MULTIPLYING BY IT IS
       EXACT, so all ten of today's sectors are bit-identical to what they
       were. That is the property worth asserting, and ManufacturingCheck does.
       ===================================================================== */
    protected double costShareOf(Good g) {
        if (makes.size() <= 1) return 1;
        double mine = 0, all = 0;
        for (Good o : makes) {
            double value = getCapacity(o) * priceOf(o);
            if (!(value > 0)) continue;
            all += value;
            if (o == g) mine = value;
        }
        /*
         * A LINE WHOSE OUTPUTS ARE NOT PRICED YET SHARES ITS COST EVENLY. A
         * founding month can reach here before any market has traded, and a
         * share of zero would hand one output the whole bill and the other
         * none - which is the bug this method exists to stop, wearing a
         * different hat.
         */
        if (all <= 0) return 1.0 / makes.size();
        return mine / all;
    }

    /**
     * What it costs to SELL a unit already made: the energy and water, and
     * the inputs, and not the payroll, which is paid whether or not a unit
     * leaves the shed. Judging a sale against average cost refused revenue
     * to avoid a cost already incurred - a hog cycle with a fixed cost
     * mistaken for a variable one at the centre of it (IndustrialHandler).
     */
    public double getMarginalCostPerUnit(Good g) {
        double output = getCapacity(g) * getOperatingRate();
        if (output <= 0) return Double.MAX_VALUE;
        return (getElectricityCostAtRun() + getWaterCost() + inputCostAtRate())
                * costShareOf(g) / output;
    }

    /** What the month's inputs cost at the operating rate, at today's prices. */
    protected double inputCostAtRate() {
        double total = 0;
        for (Good g : uses) {
            if (!g.traded()) continue;
            // ...what it makes of it itself costs it nothing past its own inputs (0.7.112, CAPTIVE USE).
            if (captive(g)) {
                total += Math.max(0, getInputAtCapacity(g) * getOperatingRate() - captiveAtFullRun(g)) * inputPrice(g);
                continue;
            }
            total += getInputAtCapacity(g) * getOperatingRate() * inputPrice(g);
        }
        return total;
    }

    /**
     * What it wants of an input this month.
     *
     * At the operating rate, because a mill at half rate does not buy a full
     * month of raw material and throw half away - and for what the month will
     * make of it, because one that will make nothing does not buy the
     * material either (THE ORDER). A pantry good is bid for to bring the shelf
     * to its cover, off what left it last month.
     */
    public double bid(Good g) {
        /*
         * THE FLEET IS NOT A SHELF. It asks for exactly the gap between the
         * vehicles its plant needs and the vehicles it has - so a sector that
         * has enough asks for nothing, one that has just built a factory asks
         * for a fleet, and the wear in runFleet() turns the difference into a
         * standing order rather than a single purchase. Same shape as
         * sectors.Freight's rolling stock and for the same reason.
         */
        if (g == Good.VANS) {
            double need = vansNeeded();
            return Math.max(0, Math.min(need - vanFleet(), need / FLEET_DELIVERY_MONTHS));
        }
        if (pantryMonths.containsKey(g)) {
            double target = pantryTarget(g);
            return Math.max(0, target - getPantry(g));
        }
        // ...and what it makes of it itself it does not ask the market for (0.7.112, CAPTIVE USE).
        if (captive(g)) return Math.max(0, inputToMake(g) * getOperatingRate() - captiveUnits(g));
        return inputToMake(g) * getOperatingRate();
    }

    /** Units of a pantry good the sector aims to hold: months of recent use. */
    protected double pantryTarget(Good g) {
        double cover = pantryMonths.getOrDefault(g, 0.0);
        double recent = recentUse(g);
        return Math.min(Math.ceil(recent * cover), getStockCapacity(g) > 0 ? getStockCapacity(g) : Double.MAX_VALUE);
    }

    /** What it used of a pantry good last month. The default is the sector's own record. */
    protected double recentUse(Good g) { return pantryUsedLastMonth.getOrDefault(g, 0.0); }

    protected final Map<Good, Double> pantryUsedLastMonth = new EnumMap<>(Good.class);

    /**
     * Units it will release to the market at the price.
     *
     * At or above marginal cost it offers everything it holds. Below, it
     * withholds and lets stock build - except above DUMP_THRESHOLD of its
     * room, where stock would otherwise be lost to the cap. A flow good is
     * offered whole: a mine ships what it lifts.
     */
    public double offer(Good g, double price) {
        Output o = output(g);
        o.costPerUnit = getCostPerUnit(g);
        if (!g.stockable()) {
            o.offered = o.produced;
            o.withheld = 0;
            return o.offered;
        }
        double held = getStock(g);
        if (price >= getMarginalCostPerUnit(g)) {
            o.offered = held;
            o.withheld = 0;
        } else {
            double threshold = getStockCapacity(g) * DUMP_THRESHOLD;
            o.offered = Math.max(held - threshold, 0);
            o.withheld = held - o.offered;
        }
        return o.offered;
    }

    /**
     * Lifts, brews or smelts a flow good for the month - what the makers
     * bring to a market that has no stock behind it. Before the market
     * clears. Limited by the ground where there is ground to limit it.
     */
    public void produceFlow(Good g) {
        if (g.stockable()) return;
        Output o = output(g);
        o.capacity = getCapacity(g);
        double full = o.capacity * getOperatingRate();
        // ...no more than its inputs were ordered for (THE ORDER, FL1): the whole rate while nothing is cut, to the bit; a by-product at the run it
        // comes out of (flowRunShare()).
        double asked = ordering && g.traded() ? full * flowRunShare(g) : full;
        o.planned = asked;
        if (powerShort()) noteWholeFlow(g, o.capacity);
        o.produced = groundLimit(g, asked);
        noteFlow(g, asked, o.produced);
        o.idled = full - asked;
        o.exportBound = 0;
        if (o.idled > 0) flowCut.put(g, o.idled);
        else flowCut.remove(g);
        // ...its own need of it first, the rest to the market (0.7.112, CAPTIVE USE).
        if (captive(g)) {
            o.captive = Math.max(0, Math.min(o.produced, inputToMake(g) * getOperatingRate()));
            o.produced -= o.captive;
        } else o.captive = 0;   // ...and none once it is not (A GOOD THAT STOPS BEING CAPTIVE KEEPS NO FIGURE)
    }

    /**
     * The share of its nameplate a good is made at this month (THE ORDER, FL1; stock too since CPB1): the share of the run of the buildings that make it, nameplate-weighted -
     * what buildingOrder() orders their inputs for - and not the good's own share, because a by-product comes out of the run whatever it fetches. WHY: the
     * Copper Smelter orders its concentrate for the whole run when its acid has a home buyer, but made 17% of its anode when the anode sold under its
     * inputs, and the rest of the concentrate was lost. Exactly 1 where every building's order is 1 (x * 1.0 is x, so the two sums are one sum); the good's own
     * share where no standing building makes it.
     */
    private double flowRunShare(Good g) {
        double made = buildings == null ? 0 : buildings.totalBySector(key, t -> t.makes(g));
        if (!(made > 0)) return orderShares.getOrDefault(g, 1.0);
        return buildings.totalBySector(key, t -> t.makes(g) * buildingOrder(t)) / made;
    }

    /** This template's native joint-run weight relative to its good's fleet average; read during capture, before endOrders(). */
    double productionWeight(BuildingsTemplate t, Good g) {
        double average = flowRunShare(g);
        return average > 0 ? buildingOrder(t) / average : 0;
    }

    /** A sector whose output is limited by what is in the ground says so here. */
    protected double groundLimit(Good g, double asked) { return asked; }

    /* ===================================================================
       CAPTIVE USE (0.7.112, batch I2; docs/studies/spec-materials.md 2.7)

       A good a sector both makes and uses - coke, pig iron and scrap in
       Iron & Steel, anode and cathode in Copper Refining, residues and pulp
       in Wood Products - goes first to its own need at the rate:
       min(made, needed) a month, captiveUnits(). The market sees the net:
       bid() asks for the need past it, and produceFlow() and produceStock()
       bring the market what is made past it (getPlannedOutput(),
       getExportBoundOutput()). No sale or purchase is booked for it - its
       cost is already in the inputs it was made of - so neither revenue nor
       inputs are swollen by a sector trading with itself, and the input
       cost the line is judged on counts only what it buys
       (inputCostAtRate()). Output.captive records it, for SectorFlow and
       the pictograms.

       A GOOD THAT STOPS BEING CAPTIVE KEEPS NO FIGURE (R1g, 2026-11-21).
       produceFlow() and produceStock() write Output.captive only while
       captive() holds, and produceStock() takes it off what the order
       covers (THE ORDER) whatever captive() says. A 1900 farm's crop is
       captive while any farm runs on horses (Agriculture.captive()): when
       its horse share fell to 0 the row kept the feed of the last horse
       month, 4.4 t at the 1900 Danzik's month 363, and every month after
       made that much less, while the same city loaded from its save built
       a fresh row and did not (ReloadCheck: 4.128 t of CROPS apart a month
       after every reload). Both now set it to 0 when the good is not
       captive, as a fresh row reads; a good captive every month is as it
       was, to the bit.

       A sector says which goods are captive (captive()); none does here.
       sectors.ProcessingSector makes every good it both makes and uses
       captive, and since 0.7.123 (batch I4) one sector keeps any - Iron &
       Steel, its scrap, coke and pig iron - so every other sector's month is
       what it was, to the bit.
       =================================================================== */

    /** Whether it uses what it makes of a good first, itself (CAPTIVE USE): false here; sectors.ProcessingSector says yes for every good it both makes and uses. */
    public boolean captive(Good g) { return false; }

    /**
     * The units of a captive good it makes and uses itself this month: its
     * need at the operating rate, for the works that will run (THE ORDER:
     * inputToMake()), as far as what it makes at the rate covers it - for a
     * flow good what it lifted, after the ground (produceFlow() strikes it
     * first in the month); nothing for a good that is not captive.
     */
    public double captiveUnits(Good g) {
        if (!captive(g)) return 0;
        double need = inputToMake(g) * getOperatingRate();
        if (!g.stockable()) {
            Output o = outputs.get(g);
            return o == null ? 0 : Math.max(0, Math.min(o.captive, need));
        }
        return Math.max(0, Math.min(getCapacity(g) * getOperatingRate(), need));
    }

    /* ===================================================================
       THE ORDER (WN3, 2026-10-29; the ensemble's negative GDP in months
       425-459 of six seeds)

       A works orders its inputs for what its month will make, not for its
       nameplate: bid() asks inputToMake() - each building's use times its
       ORDER SHARE - at the rate. WHY: the ensemble's Copper Refining stood an
       Electrolytic Refinery on imported anode; by 2035 its cathode sold under
       what a unit costs to make and to ship, so the shed stood at the dump
       line and produceStock() made nothing - while bid() still ordered the
       anode at the whole rate, a flow good that cannot be held and was
       consumed on the spot: 114,000 to 242,000 a month left the city as
       imports with no output booked against it, and GDP read -30,000 to
       -155,000 (LongPlaytest's "negative monthly GDP"). A smelter's anode,
       captive to the refineries' need at the rate, was swallowed the same way.

       A stockable good's order share is what the month will make of it for the
       home market and the ship (getPlannedOutput() + getExportBoundOutput(),
       asked at the stock it expects to hold once the shed has sold what the
       market will take of it), plus its own works' captive need, over its
       whole nameplate (CPB1: the captive part must still order its feed);
       a building's is the greatest of its traded goods', flow or stockable
       (1 when it makes nothing traded; a flow good's is FL1's, below).
       planOrders() fixes the shares once, at the top of the market
       pass: the orders come before the market clears, and the stock moves in
       it. produceStock() then makes no more than was ordered for, and a
       forecast that missed high is held (written off past the room, as ever),
       so no input bought is lost. A month that makes its whole rate has
       share 1 everywhere and is what it was, to the bit; outside the pass
       nothing is planned and every share reads 1.

       FL1 (2026-10-30): THE ORDER FOR A FLOW GOOD. WN3 left a flow good out:
       a works that makes one makes it at the whole rate whatever it fetches,
       and ships what the city does not take. WHY that was a fault:
       LandmassCheck's Rotterdam city, in the January of month 961 when the
       world market re-solved, had fourteen Rod Mills on imported cathode;
       cathode's import price went from 79.7 to 120.1 and rod's net export
       price from 95.5 to 68.8, and the mills still made 84,000 t a month,
       shipped 75,000 t of it at 68.8 and imported the cathode at 120.1: GDP
       -997,331 at month 962, and negative until the planner retired mills at
       968. SlopeCheck's Medellin city, months 962 to 969: twenty-three mills
       shipped 153,600 t of rod a month and rod's net export price fell to 3.33
       with cathode at 442.6 (GDP -60.7M at 962), because the world's band has
       a SLOPE: a month's band is set at its top from LAST month's exports of
       the good, so a big export this month sinks next month's price.

       A traded flow good's order share is now the share of its nameplate at
       the rate that is made whatever it fetches, plus what of the rest can be
       exported at no loss. The sector's own works' need of it (captive) and
       the home market's demand at the last strike (plannedDemand(), as the
       stockable rule's plan for home is) are made at any price, because the
       city would otherwise import them at the ceiling; only the spare, which
       can only be exported, is gated (forecastFlow()). A unit of it is worth
       exporting while what it nets abroad is over what the inputs of a unit
       cost the works (flowCostPerUnit()): the building's own traded inputs at
       what they cost here, less the worth of any other good the same building
       makes. That is the building's inputs and NOT getMarginalCostPerUnit(),
       which splits the joint bill by sales value (costShareOf()) and in
       Medellin read 214 a tonne of rod while the cathode in it cost 443;
       power, water and consumables are left out on purpose, as their bills did
       not move with the order, so inputs were all an order could save (the
       power's part that follows the run moves with it since PL1, and is left
       out still: a small share of these works' cost, its own batch). The
       volume is judged on the slope too (GoodsMarket.netExportPriceAt()): it
       is not enough that this month's price pays, since exporting the whole
       spare would sink next month's, so the spare exported is the most whose
       next month's band still nets the cost plus FLOW_EXPORT_HEADROOM, or
       failing that the cost itself - else the line would run every other
       month. A by-product comes out of the run it is made in: a flow good is
       made at the share of the run of the buildings that make it
       (flowRunShare()), not at its own, so the Copper Smelter's anode comes
       out of the concentrate it bought for its acid. An input the sector makes
       itself and enough of is costed at what the sector saves by not using
       it (inputCost()), not at the import price its own works' appetite
       leaves it - a rod mill on its own refinery's cathode. A month where
       nothing is cut has share exactly 1 and is what it was, to the bit; with
       no world market the literals have no slope and the rule is a stockable
       good's export bound.
       =================================================================== */

    /** The margin over its inputs' cost a works aims next month's export price at on the world's slope (FL1): a month's drift in the band then leaves this month's price over the cost, so the line does not stop every other month. */
    public static final double FLOW_EXPORT_HEADROOM = .02;

    /** The share of each traded good's nameplate this month's inputs are ordered for (THE ORDER; a flow good's since FL1): empty outside the market pass, never saved - it is decided afresh each month. */
    private final Map<Good, Double> orderShares = new EnumMap<>(Good.class);

    /** ...and the share it would have been with the sector's power whole (PL1; withWholePower()): empty in a month its power was. */
    private final Map<Good, Double> wholeShares = new EnumMap<>(Good.class);

    /** The units of a flow good this month's order cut from its nameplate at the rate (FL1): only a cut over 0 is here, empty outside the market pass and never saved. */
    private final Map<Good, Double> flowCut = new EnumMap<>(Good.class);

    /** Whether the market pass is on and its shares apply (THE ORDER). */
    private boolean ordering;

    /** The goods whose share is being worked out, so a chain that loops back to one reads 1 for it (THE ORDER). */
    private final Set<Good> planning = EnumSet.noneOf(Good.class);

    /** Whether planOrders() is at work: only then is a share worked out, so a screen reading the month never touches the shed (THE ORDER). */
    private boolean deciding;

    /** Whether the sector orders its inputs for what it will make (THE ORDER): yes here; sectors.Refining says no, its crude is the run's (THE RUN, 0.7.105). */
    protected boolean ordersForWhatItMakes() { return true; }

    /** Decides the month's order shares, before the flow goods are made (Markets.clearMonth(), after the fleets): nothing to decide for a sector that makes no traded good (THE ORDER; a flow good's since FL1). */
    public void planOrders() {
        orderShares.clear();
        wholeShares.clear();
        flowCut.clear();
        flowShares.clear();
        wholeFlowShares.clear();
        ordering = false;
        if (buildings == null || markets == null || !ordersForWhatItMakes()) return;
        boolean any = false;
        for (Good g : makes) any |= g.traded();
        if (!any) return;
        ordering = true;
        deciding = true;
        try {
            if (powerShort()) {
                withWholePower(() -> {
                    for (Good g : makes) orderShare(g);
                    return 0;
                });
            }
            for (Good g : makes) orderShare(g);
        } finally {
            deciding = false;
        }
    }

    /** The market pass is over: nothing is planned, every share reads 1 again (THE ORDER). */
    public void endOrders() {
        orderShares.clear();
        wholeShares.clear();
        flowCut.clear();
        ordering = false;
    }

    /** What share of a traded good's nameplate this month's inputs are ordered for (THE ORDER; a flow good's is FL1's): 1 for a good that is not traded and outside the market pass. */
    public double orderShare(Good g) {
        if (!ordering || !g.traded()) return 1;
        Map<Good, Double> shares = wholePower ? wholeShares : orderShares;
        Double known = shares.get(g);
        if (known != null) return known;
        if (!deciding || !planning.add(g)) return 1;
        double share;
        try {
            share = g.stockable() ? forecastOrder(g) : forecastFlow(g);
        } finally {
            planning.remove(g);
        }
        shares.put(g, share);
        return share;
    }

    /**
     * What the month will make of a stockable good over its nameplate past what the sector keeps for its own works (THE ORDER): the plan for the
     * home market and the ship's line, asked at the stock it expects to hold after the market - the shed sells what offer() would release at last
     * month's price, to no more than last month's demand, an upper bound on its sales, so a forecast errs toward ordering. 1 when there is nothing
     * to make for the market.
     */
    private double forecastOrder(Good g) {
        double nameplate = madeAtRate(g);
        double own = captive(g) ? captiveUnits(g) : 0;
        double market = nameplate - own;
        GoodsMarket m = markets.get(g);
        if (!(market > 0) || m == null) return 1;
        double held = getStock(g);
        double offered = m.getLocalPrice() >= getMarginalCostPerUnit(g) ? held : Math.max(0, held - getStockCapacity(g) * DUMP_THRESHOLD);
        double made = whenHolding(g, held - Math.min(offered, plannedDemand(g)), () -> getPlannedOutput(g) + getExportBoundOutput(g));
        return made >= 0 ? (made >= market ? 1 : shareAboveFloors(g, (own + made) / nameplate)) : 1;
    }

    /**
     * The order share at which the buildings that make a stockable good, each at the greater of the share and its committed floor
     * (buildingOrder(), committedFloor()), make `fraction` of the good's nameplate (CPB2): exactly `fraction` where no building of it has a floor.
     * WHY: forecastOrder() divided what the month will make by the whole nameplate, as if every building ran at that share; but a scrap refinery
     * whose recovered copper is committed runs at its floor whatever the share, so beside a rod mill the anode refinery was still ordered for its
     * nameplate's part of the rod mill's cathode, and the cathode the committed scrap made past it shipped on imported anode below its cost.
     */
    private double shareAboveFloors(Good g, double fraction) {
        if (buildings == null) return fraction;
        // ...and nothing to solve for a sector with no committed feed this month, which is every sector but Copper Refining with recovered copper.
        boolean committed = false;
        for (Good u : uses) committed |= committedInput(u) > 0;
        if (!committed) return fraction;
        java.util.TreeSet<Double> floors = new java.util.TreeSet<>();
        double all = buildings.totalBySector(key, t -> {
            if (!(t.makes(g) > 0)) return 0;
            floors.add(committedFloor(t));
            return t.makes(g);
        });
        if (!(all > 0) || !(floors.last() > 0)) return fraction;
        // The share's curve, Σ weight * max(share, floor), is flat to the lowest floor, then each group joins the share at its own floor.
        double fixed = 0;
        double[] f = new double[floors.size()], w = new double[floors.size()];
        int i = 0;
        for (double floor : floors) {
            f[i] = floor;
            w[i] = buildings.totalBySector(key, t -> t.makes(g) > 0 && committedFloor(t) == floor ? t.makes(g) : 0) / all;
            fixed += w[i] * f[i];
            i++;
        }
        if (fraction <= fixed) return 0;
        double running = 0;
        for (i = 0; i < f.length; i++) {
            running += w[i];
            fixed -= w[i] * f[i];
            if (!(running > 0)) continue;
            double share = (fraction - fixed) / running;
            if (i + 1 == f.length || share <= f[i + 1]) return Math.max(f[i], Math.min(1, share));
        }
        return 1;
    }

    /**
     * The share of a traded flow good's nameplate at the rate this month's inputs are ordered for (THE ORDER, FL1): what its own works need of it and
     * what the home market demanded at the last strike are made at any price; of the spare, which can only be exported, what exportsAtNoLoss() says
     * sells over its inputs' cost. Exactly 1 when none of the spare is cut, and for a good the world will not buy.
     */
    private double forecastFlow(Good g) {
        double n = madeAtRate(g);
        GoodsMarket m = markets.get(g);
        if (!(n > 0) || m == null || !g.exportable()) return 1;
        double own = captive(g) ? Math.min(n, inputToMake(g) * getOperatingRate()) : 0;
        double home = Math.min(n - own, Math.max(0, plannedDemand(g)));
        double spare = n - own - home;
        if (!(spare > 0)) return 1;
        double exported = exportsAtNoLoss(g, spare);
        return exported >= spare ? 1 : 1 - (spare - exported) / n;
    }

    /**
     * Of `spare` units of a flow good that can only be exported, the most that sells at no loss on the world's band (THE ORDER, FL1): all of it when
     * its cost a unit is none (nothing bought makes it and its run draws no power past the standing draw, PWF1), or when the whole of it nets over the inputs' cost plus FLOW_EXPORT_HEADROOM next month; none when this month's net
     * export price is under the cost; otherwise the most whose next month's band (netExportPriceAt()) still nets the cost plus the headroom, found by
     * bisection - or, where even none exported would net under the headroom, the most that nets the cost itself.
     */
    private double exportsAtNoLoss(Good g, double spare) {
        double cost = flowCostPerUnit(g);
        if (!(cost > 0)) return spare;
        GoodsMarket m = markets.get(g);
        if (!(m.netExportPrice() >= cost)) return 0;
        double target = cost * (1 + FLOW_EXPORT_HEADROOM);
        if (m.netExportPriceAt(spare) >= target) return spare;
        double goal = m.netExportPriceAt(0) >= target ? target : cost;
        if (!(m.netExportPriceAt(0) >= goal)) return 0;
        if (m.netExportPriceAt(spare) >= goal) return spare;
        double low = 0, high = spare;
        for (int i = 0; i < 60; i++) {
            double mid = (low + high) / 2;
            if (m.netExportPriceAt(mid) >= goal) low = mid;
            else high = mid;
        }
        return low;
    }

    /**
     * What the inputs of a unit of a flow good cost the sector, and the run's power (THE ORDER, FL1; PWF1): over its standing buildings that make it, nameplate-weighted, each
     * one's traded inputs at inputCost() and the power its run takes past its standing draw (runPowerCost()), less what its other traded goods are worth (their export price, else their price here), to no less than
     * nothing. Water and consumables are left out (THE ORDER; they do not move with the order), and so is the joint bill's split by sales value that
     * getMarginalCostPerUnit() makes. 0 for a good no building of it makes, or one whose making buys nothing and whose run draws no power past
     * the standing draw (PWF1: a works that buys nothing but draws power has a floor above 0).
     */
    public double flowCostPerUnit(Good g) {
        return unitCost(g, EnumSet.noneOf(Good.class));
    }

    /** What the inputs of a unit of any good cost the sector, flow or stockable (flowCostPerUnit()'s body); `costing` holds the goods being costed up the chain, so one that loops back is priced as an input is. */
    private double unitCost(Good g, Set<Good> costing) {
        if (buildings == null) return 0;
        double made = buildings.totalBySector(key, t -> t.makes(g));
        if (!(made > 0)) return 0;
        costing.add(g);
        try {
            double cost = buildings.totalBySector(key, t -> t.makes(g) > 0 ? inputsLessCoProducts(t, g, costing) : 0);
            return cost / made;
        } finally {
            costing.remove(g);
        }
    }

    /**
     * What a month of one building's run costs in power past its standing draw (PWF1): 0 for one not billed for utilities; else the draw it takes from the grid
     * running whole rather than not at all, at the price its class pays, less the power it makes past its draw, credited at the works' price (as SpreadPlanner.ownCosts()
     * credits it); 0 if not a number. WHY: since PL1 the bill follows what a works makes, so the running part of its power is a cost a month not run saves, as its
     * inputs are - and the two rules that stop a run at its cost (flowCostPerUnit(), Refining's run rule) left it out. The prices are the struck book's, the month's last settled ones.
     */
    public double runPowerCost(BuildingsTemplate t) {
        if (!BuildingsTemplate.isBilledForUtilities(t)) return 0;
        double cost = (t.powerBought(1) - t.powerBought(0)) * getElectricShare() * powerPriceFor(t) - (t.powerSold(1) - t.powerSold(0)) * worksTariff();
        return Double.isFinite(cost) ? cost : 0;
    }

    /** What a month of one building's traded inputs and its run's power costs here (runPowerCost()), less its other traded goods at their worth, to no less than nothing (flowCostPerUnit()). */
    private double inputsLessCoProducts(BuildingsTemplate t, Good made, Set<Good> costing) {
        double inputs = 0;
        for (Map.Entry<Good, Double> e : t.goodsUsed().entrySet()) {
            if (!(e.getValue() > 0) || !e.getKey().traded()) continue;
            double price = inputCost(e.getKey(), costing);
            if (Double.isFinite(price)) inputs += e.getValue() * price;
        }
        inputs += runPowerCost(t);
        double credit = 0;
        for (Map.Entry<Good, Double> e : t.goodsMade().entrySet()) {
            if (e.getKey() == made || !(e.getValue() > 0) || !e.getKey().traded()) continue;
            credit += e.getValue() * coProductValue(e.getKey());
        }
        return Math.max(0, inputs - credit);
    }

    /**
     * What a unit of an input costs the works that use it, for flowCostPerUnit() (THE ORDER, FL1): inputPrice() for one the sector buys; for one it
     * makes itself (captive) and makes enough of to cover its own works' need, what the sector saves by not using it - what an unused unit would net
     * abroad, or what its own works' inputs cost a unit of it, whichever is more, to no more than it would cost to buy. WHY: inputPrice() is the IMPORT
     * price whenever nobody offers the good here, and a sector whose own works take all of it offers none, so a rod mill fed by its own refinery was
     * costed at the world's ceiling and cut while it paid. A sector that makes less than its works need buys the marginal unit, at inputPrice().
     * What it makes is its nameplate at the rate (madeAtRate()), which a save holds - not last month's lift off the output rows, which a save does
     * not keep, so a reloaded city costed it otherwise and played a different month (SaveFileCheck, TradeBandCheck): a scrap yard short of old
     * steel is taken at its nameplate.
     */
    private double inputCost(Good i, Set<Good> costing) {
        double price = inputPrice(i);
        if (!captive(i) || costing.contains(i)) return price;
        double need = getInputAtCapacity(i) * getOperatingRate();
        if (!(madeAtRate(i) >= need)) return price;
        GoodsMarket m = markets == null ? null : markets.get(i);
        double sale = i.exportable() && m != null && Double.isFinite(m.netExportPrice()) ? m.netExportPrice() : 0;
        return Math.min(price, Math.max(sale, unitCost(i, costing)));
    }

    /** What a unit of a good a building makes beside the one asked about is worth: its net export price where the world will buy it, else its price here; 0 if neither is a number. */
    private double coProductValue(Good o) {
        GoodsMarket m = markets == null ? null : markets.get(o);
        if (m == null) return 0;
        double v = o.exportable() ? m.netExportPrice() : Double.NaN;
        if (!Double.isFinite(v)) v = m.getLocalPrice();
        return Double.isFinite(v) ? v : 0;
    }

    /** Asks what the sector's own rules say with some units of a good in the shed instead of what is there, and puts the shed back (THE ORDER). */
    private double whenHolding(Good g, double units, java.util.function.DoubleSupplier ask) {
        Double had = stock.get(g);
        stock.put(g, Math.max(0, units));
        try {
            return ask.getAsDouble();
        } finally {
            if (had == null) stock.remove(g);
            else stock.put(g, had);
        }
    }

    /** The share of its nameplate a building's inputs are ordered for: the greatest of its traded goods' order shares, flow or stockable; 1 for one that makes an untraded good, or nothing (THE ORDER, FL1). */
    private double buildingOrder(BuildingsTemplate t) {
        if (!ordering) return 1;
        double most = 0;
        boolean traded = false;
        for (Map.Entry<Good, Double> e : t.goodsMade().entrySet()) {
            if (!(e.getValue() > 0)) continue;
            if (!e.getKey().traded()) return 1;
            traded = true;
            most = Math.max(most, orderShare(e.getKey()));
        }
        // CPB1: a feed already committed outside the goods market must be
        // transformed too. Apply its floor only to buildings that use it.
        most = Math.max(most, committedFloor(t));
        return traded ? most : 1;
    }

    /** The least share of its nameplate a building runs at whatever is ordered (CPB1): what its part of a feed committed outside the goods market needs, to no more than 1; 0 for one that uses none. */
    private double committedFloor(BuildingsTemplate t) {
        double most = 0;
        for (Good g : t.goodsUsed().keySet()) {
            double committed = committedInput(g);
            if (!(committed > 0)) continue;
            double need = getInputAtCapacity(g) * getOperatingRate();
            if (need > 0) most = Math.max(most, Math.min(1, committed / need));
        }
        return most;
    }

    /** Feed committed before the goods orders, which the month's run must use (CPB1); none unless a sector buys outside the market. */
    protected double committedInput(Good g) { return 0; }

    /* ----- THE GROUND'S SHARE OF THE ORDER (NG1, 2026-11-20) -----
       A works the ground limits orders its inputs for what the ground gives
       it this month, not for its plant. WHY: an Iron Mine on a worked-out
       field still bid the diesel of a whole month's ore after groundLimit()
       had dug it none, and a Surface Coal Mine's diesel, a leach plant's acid
       and a gold mill's acid and diesel went the same way, their lift the
       nameplate the order was struck on (an empty lift reads order share 1)
       while inputToMake() asked the whole plant's recipe. What nothing made
       was bought, landed in the imports and became nothing: no output, no
       stock, a fall in GDP of its value with nothing on the other side. The
       ground is known before the inputs clear (a flow good's dig comes out
       of produceFlow(), ahead of the market; a stockable good's lift is
       madeAtRate()), so the order follows it, and no input is bought that
       the month's run does not use (★ NG1: not held as stock: acid is a flow
       good nothing holds, and diesel kept by a worked-out mine would never
       be burned). Consumables and the fleet's diesel are not in it: they are
       the plant's standing bills at its rate, as an idle plant's are (THE
       ORDER leaves them out for the same reason). */

    /**
     * The share of a building's run at the rate that its ground lets it make this month (NG1): exactly 1 for a building no ground
     * limits and wherever the ground holds its whole ask, so the order is what it was to the bit; under 1 only where the ground ran short.
     * The ground-limited sectors say it (ExtractionSector's dig, Coal Mining's lift, Copper Mining's leach, Gold Mining's ore).
     */
    protected double groundShare(BuildingsTemplate t) { return 1; }

    /**
     * Units of an input its buildings use a month at the shares they run at (THE ORDER), each held to what its ground gives it
     * (groundShare(), NG1): getInputAtCapacity(), to the bit, while every share is 1 and outside the market pass.
     */
    protected double inputToMake(Good g) {
        if (!ordering) return getInputAtCapacity(g);
        if (buildings == null) return 0;
        double base = buildings.totalBySector(key, t -> t.uses(g) * buildingOrder(t) * groundShare(t));
        // ...and a form's use of it past its buildings (R0c): this branch does not go through getInputAtCapacity(), so it adds the form itself.
        double form = formInput(g, true);
        return form > 0 ? base + form : base;
    }

    /**
     * Units of a captive good its own works would take at their full rate (THE ORDER): captiveUnits() outside the market pass. What a unit costs
     * to make (inputCostAtRate()) is read from it, so a works that orders nothing does not make its own cost dearer by not taking the anode it
     * would have run on, and so order nothing for good.
     */
    private double captiveAtFullRun(Good g) {
        if (!ordering || !captive(g)) return captiveUnits(g);
        double need = getInputAtCapacity(g) * getOperatingRate();
        if (!g.stockable()) {
            Output o = outputs.get(g);
            return o == null ? 0 : Math.max(0, Math.min(o.produced + o.captive + flowCut.getOrDefault(g, 0.0), need));
        }
        return Math.max(0, Math.min(getCapacity(g) * getOperatingRate(), need));
    }

    /** What of a flow good's output may go unsold as rounding, a share of what was made: under it the remainder is idled, not exported (EM2). */
    static final double UNSOLD_DUST = 1e-9;

    /**
     * A flow good's unsold units, once the market has taken what it wants:
     * shipped abroad at the export price, or lost.
     */
    public void shipUnsoldFlow(Good g, GoodsMarket market) {
        if (g.stockable()) return;
        Output o = output(g);
        double unsold = Math.max(0, o.produced - o.soldLocal);
        if (unsold <= 0) return;
        // ...past a dust floor (EM2): a plant that sold all it made can be a unit in the last place short of it - produced
        // 52,809.95316199247 against 52,809.95316199246 sold, HaulageCheck's Iron Mine with the world file named - and that
        // remainder is rounding, not a cargo for the world: it is idled, so made = sold + exported + idled still holds.
        if (g.exportable() && unsold > UNSOLD_DUST * o.produced) {
            Trade t = market.record(key, Trade.WORLD, unsold, market.exportPrice());
            bookSale(t);
        } else {
            o.idled += unsold;
        }
    }

    /** A processor's wholesale shed can ship after local fills (BF1); other sectors keep their own selling rules. */
    public void shipUnsoldStock(Good g, GoodsMarket market) { }

    /**
     * Losing a warehouse loses the stock it cannot hold before any sale or
     * credit reading can use it (BF1). Keep the existing write-off flow for
     * the next accounts strike; subsequent production may lose more.
     */
    public void writeOffUnhousedStock() {
        for (Good g : makes) {
            if (!g.stockable()) continue;
            double held = getStock(g), room = getStockCapacity(g);
            if (held > room) {
                output(g).writtenOff += held - room;
                stock.put(g, room);
            }
        }
    }

    /** Liquid stock carried after the last plant closes: a recovery floor at realizable proceeds, otherwise zero. */
    public double retirementRecovery() { return 0; }

    /**
     * Runs the month's production of a stockable good into the warehouse,
     * after the market has taken what it wanted from last month's stock.
     *
     * THE PLANT IDLES RATHER THAN FLOOD ITS OWN WAREHOUSE. A firm does not
     * make what it cannot sell: output stops at what brings the stock to
     * STOCK_MONTHS of demand; the staff are still paid, so idling costs it
     * nothing it was not already paying. The export-bound share leaves from
     * the line, never through the shed, so it moves neither the stock nor
     * the price at home.
     *
     * Stock above what the sector can now hold is destroyed, and REPORTED:
     * a demolished warehouse is a loss of assets, not negative output.
     */
    public void produceStock(Good g, GoodsMarket market) {
        if (!g.stockable()) return;
        Output o = output(g);
        o.capacity = getCapacity(g);
        double nameplate = madeAtRate(g);
        // ...its own need of it first, the rest to the market (0.7.112, CAPTIVE USE).
        if (captive(g)) {
            o.captive = captiveUnits(g);
            nameplate = Math.max(0, nameplate - o.captive);
        } else o.captive = 0;   // ...and none once it is not, or the order below takes the last one off (A GOOD THAT STOPS BEING CAPTIVE KEEPS NO FIGURE)
        double planned = getPlannedOutput(g);
        double direct = getExportBoundOutput(g);
        // ...and no more than its inputs were ordered for (THE ORDER): the home plan and the ship's line as they stand, held to it, and what
        // the order covered past them (a forecast that missed high) into the shed, written off past its room as below - never lost.
        double rest = 0;
        Double share = ordering ? orderShares.get(g) : null;
        if (share != null) {
            // The order covers the whole run, including the captive output
            // already counted above (CPB1); only the rest can enter the shed.
            // A building using committed feed runs even if the buffer is cut.
            double ordered = Math.max(0, madeAtRate(g) * flowRunShare(g) - o.captive);
            planned = Math.min(planned, ordered);
            direct = Math.min(direct, ordered - planned);
            rest = ordered - planned - direct;
        }
        o.planned = planned;
        o.exportBound = direct;
        o.idled = Math.max(0, nameplate - planned - direct - rest);
        o.produced = planned + rest;

        double held = getStock(g) + planned + rest;
        double room = getStockCapacity(g);
        double capped = Math.min(held, room);
        o.writtenOff += Math.max(0, held - capped);
        stock.put(g, capped);

        if (direct > 0 && g.exportable() && market != null) {
            sellDirectOutput(g, market, direct);
        }
    }

    /** Sells the line's surplus. Gold Mining offers it to the mint under Gold (GD4). */
    protected void sellDirectOutput(Good g, GoodsMarket market, double units) {
        bookSale(market.record(key, Trade.WORLD, units, market.exportPrice()));
    }

    /** Units of a good taken out of stock by a local sale or an export from the shed. */
    protected void takeFromStock(Good g, double units) {
        if (!g.stockable()) return;
        stock.put(g, Math.max(0, getStock(g) - units));
    }

    /** Units of an input received into the pantry, or consumed on the spot. */
    void receiveInput(Good g, double units) {
        if (pantryMonths.containsKey(g)) {
            pantry.put(g, getPantry(g) + units);
        }
    }

    /** A pantry good used up this month, recorded for next month's cover. */
    protected final void usePantry(Good g, double units) {
        double have = getPantry(g);
        double used = Math.max(0, Math.min(have, units));
        pantry.put(g, have - used);
        pantryUsedLastMonth.put(g, used);
    }

    /**
     * The seller-priced goods, sold: the shops to the households, the
     * landlords' doors to the families. Before the traded goods clear, so a
     * shelf that emptied this month is restocked this month. Nothing by
     * default - a factory sells on the market.
     */
    public void sellOwnPriced(Markets markets, Game game) { }

    /** After every market has cleared and every good is made: anything the month still needs. */
    public void endOfMonth(Game game) { }

    /**
     * One good's market has cleared this month and its fills are booked
     * (0.7.85; Markets.clear()), told to each of its buyers: a sector whose
     * month reads what it bought says so here - the refiners' run, held to
     * their crude on hand and the month's fill (sectors.Refining, THE TANK
     * FARM). Nothing by default.
     */
    protected void afterClearing(Good g) { }

    /* ===================================================================
       PLANNING - the decision to grow, and to shrink

       The generic rule is IndustrialHandler's, which was the most-argued
       one: demand for the good against capacity and pipeline; the price
       against cost; the best template by income over cost; the order sized
       to the gap. A sector that plans off something other than its market
       overrides plan(); the landlords plan off jobs, the builders off their
       order book, the mines off the ground.
       =================================================================== */

    /**
     * What this sector would like to build this month, or why not.
     *
     * @param plans the engine, for the shared arithmetic - lead times, order
     *              sizing, land, the trend
     */
    public BusinessInvestment.Decision plan(BusinessInvestment plans, Game game) {
        return plans.planMaker(this, game);
    }

    /**
     * The good the generic planner sizes the sector by: its first stockable
     * output, else its first output. A sector making two things overrides.
     */
    public Good planningGood() {
        for (Good g : makes) if (g.stockable()) return g;
        for (Good g : makes) return g;
        return null;
    }

    /**
     * The share of a plant's nameplate the city has to be taking, a month,
     * before this sector sinks its FIRST plant. Nothing by default - the
     * food industry has always built its first mill against any demand and
     * grown into it. A sector whose plant is large against a young city's
     * needs says otherwise; see BusinessInvestment.planMaker().
     */
    public double firstPlantUtilisation() { return 0; }

    /**
     * What the sector can SEE it will sell a month over the next `months`,
     * when its customers' orders are on a book - a ceiling on the demand
     * the maker's rule reads off the trend, since a trend read off a boom
     * runs on after the boom's orders are delivered. Unbounded by default:
     * a shop's customers keep no order book. See BusinessInvestment.forecast().
     */
    public double visibleDemandOver(double months, EconomyManager economy) { return Double.MAX_VALUE; }

    /**
     * ...and that book in the investors' words, for the word a first plant is refused in when the book held the forecast
     * (MTI1, BusinessInvestment.Forecast.book()): what the figure counted, since a book over `months` is not a month's purchases.
     * Null by default, where there is no book.
     */
    public String visibleDemandWords(double months) { return null; }

    /** Return the total operating profit of this physical order. */
    protected double openingProfit(NewUnit t, BusinessInvestment plans, BusinessInvestment.OpeningOrder order) {
        double maker = order.makerProfit();
        /*
         * ...WEIGHED WITH ITS FREIGHT (FR2, 2026-10-19): its BULK legs at the
         * steady quote, every maker that weighs on this estimate - a farm, a
         * food works, a vehicle plant - as ProcessingSector and ExtractionSector
         * weigh theirs (which subtract theirs in their own estimates and do not
         * come through here). FR2 took a bulk works' vans off its books and its
         * legs onto Haulage's bill; weighed without them, a farm looked as if its
         * crops moved for nothing, and AutoBuildCheck's village spent its last
         * ground on a third Mixed Farm and stopped at 1,571 people (13,608 on
         * main).
         */
        double rate = plannedRate(t);
        return maker - order.count() * ham.citybuildersim.sectors.ProcessingSector.cityLegs(t, rate, legPrice());
    }

    /** Tighten the sector's opening margin bound for the candidate range, if possible. */
    public BusinessInvestment.OperatingCeiling refineOpeningEarningsCeiling(NewUnit unit, BusinessInvestment plans,
            long lo, long hi, BusinessInvestment.OperatingCeiling ceiling) {
        return ceiling;
    }

    /** A sector may supply proved bounds for its earnings expression at varying opening quantities. */
    public BusinessInvestment.OperatingCeiling openingEarningsCeiling(NewUnit unit, BusinessInvestment plans) {
        return null;
    }

    /** The basic maker's estimate with its own resolved recipe and ordinary city freight legs. */
    protected final BusinessInvestment.OperatingCeiling makerEarningsCeiling(NewUnit u, BusinessInvestment plans) {
        double margin = makerMarginAtMost(u, plans);
        // The city's freight legs are proportional to the rate. A new sector's rate lies in [0,1].
        double freight = runsNothing() ? Math.min(0, ham.citybuildersim.sectors.ProcessingSector.cityLegs(u, 1, legPrice()))
                : ham.citybuildersim.sectors.ProcessingSector.cityLegs(u, plannedRate(u), legPrice());
        return new BusinessInvestment.OperatingCeiling(margin, plans.standingCostOf(this, u.template()), freight, 0);
    }

    protected final double makerMarginAtMost(NewUnit unit, BusinessInvestment plans) {
        return plans.makerMarginAtMost(this, unit);
    }

    protected final double makerMarginPerBuilding(NewUnit unit, BusinessInvestment plans, long count) {
        return plans.makerMarginPerBuilding(this, unit, count);
    }

    /**
     * The demand the spare-capacity rule measures the sector against, and
     * the capacity it measures. Null means the rule does not apply - a
     * price-taking exporter always sells what it makes and shrinks only on
     * distress. The default is the planning good's market against nameplate.
     *
     * THE LARGER OF THIS MONTH AND THE TREND. The planner builds on the
     * smaller of the two (BusinessInvestment.planMaker: high AND been
     * high); a sector sells plant on the same evidence read the other way,
     * when demand is low AND has been low. Measured on the month alone,
     * the first materials plant ever built read "160 capacity against 0
     * used" in a month between orders and was scrapped six months after it
     * opened, against a year's average that would have kept it.
     */
    public double[] retirementDemandAndCapacity(Game game) {
        Good g = planningGood();
        if (g == null || !g.stockable()) return null;
        GoodsMarket m = markets == null ? null : markets.get(g);
        double trend = m == null ? 0 : m.getDemandTrend();
        return new double[] { Math.max(plannedDemand(g), trend), getCapacity(g) };
    }

    /** What one of these contributes to the measure the sector is judged on. Nameplate of the planning good. */
    public double unitsOf(BuildingsTemplate t) {
        Good g = planningGood();
        return g == null || t == null ? 0 : t.makes(g);
    }

    /** Whether a holding of this template may be sold back this month. The landlords say no to a door somebody wants. */
    public boolean mayRetire(BuildingsTemplate t) { return true; }

    /**
     * Whether a holding of this template is SOLD STANDING when a retirement rule decides to shed it (RES5): its titles are put up for sale
     * and the structures stay, as the landlords' homes are (Game.retire() sends the decision to the home market). False: it is scrapped.
     */
    public boolean sellsStanding(BuildingsTemplate t) { return false; }

    /** How many structures' worth of a template sold standing this sector still holds outside its sale: what its rules may put up. */
    public long standingHeld(BuildingsTemplate t) { return 0; }

    /**
     * Whether this sector sells plant it is using while a lender still covers its losses (AQ1): a price taker with no
     * demand reading, whose only shrink is the distress rule (BusinessInvestment.BLEED_MONTHS). Its own override says why.
     */
    public boolean bleedsWhileLent() { return false; }

    /** Limit a spare-capacity sale to what still leaves keepAtLeast units usable; additive sectors need no further limit. */
    public long limitSpareRetirement(BuildingsTemplate t, long quantity, double keepAtLeast) { return quantity; }

    /** Why nothing could be sold, when mayRetire() refused everything. */
    public String noRetirementReason(boolean distress) {
        return distress ? "overdrawn, and nothing left to sell" : "nothing left to sell";
    }

    /* ===================================================================
       THE SCREENS

       What the sector did, in lines the operations page draws. Data, not
       JavaFX: a sector class must not import the toolkit. The default page
       is the factory's - what it made, sold, held and bought.
       =================================================================== */

    /** One line of the operations page. */
    public record Line(Kind kind, String label, String value, Tone tone) {
        public enum Kind { HEAD, LINE, NOTE }
        public enum Tone { NONE, GOOD, WARN, BAD, MUTED, HEAD }

        public static Line head(String text)  { return new Line(Kind.HEAD, text, "", Tone.NONE); }
        public static Line note(String text)  { return new Line(Kind.NOTE, text, "", Tone.NONE); }
        /** A note in two layers (0.7.21): `shown` on the page, and `whole` one click away, behind an (i). */
        public static Line note(String shown, String whole) { return new Line(Kind.NOTE, shown, whole, Tone.NONE); }
        public static Line of(String label, String value) { return new Line(Kind.LINE, label, value, Tone.NONE); }
        public static Line of(String label, String value, Tone tone) { return new Line(Kind.LINE, label, value, tone); }
    }

    /**
     * What kind of business its formal statements read as (0.7.74; the
     * project's spec-sector-statements.md, 4.6): the words of its revenue,
     * its cost of sales and its middle line - the bottom three are the
     * model's in every format. A maker unless the sector says otherwise.
     */
    public SectorStatements.Format statementFormat() { return SectorStatements.Format.MAKERS; }

    /** What the sector's direct-cost line is called on its income statement. */
    public String inputLabel() {
        if (uses.isEmpty()) return "Inputs";
        StringBuilder sb = new StringBuilder();
        for (Good g : uses) {
            if (sb.length() > 0) sb.append(", ");
            sb.append(g.label().toLowerCase());
        }
        return sb.substring(0, 1).toUpperCase() + sb.substring(1) + " bought";
    }

    /**
     * The parts of this sector's revenue that are not the sale of a good,
     * named, for the lines inside an opened Revenue.
     *
     * A LIST AND NOT A LABEL, which is what the first draft had and what
     * Jerus's question found. Work does not clear on a goods market, so it
     * never appears in the per-good breakdown - and the ONE sector that has
     * any books two different things into the same figure: the building work
     * it recognised as it finished it, and the repair bills it sent to every
     * owner of a standing building. Under a single label the builders' Revenue
     * opened into one row that repeated the total, which is exactly the
     * disclosure-that-discloses-nothing this screen refuses to draw elsewhere.
     *
     * The parts MUST add up to Statement.otherRevenue - SectorBooksCheck says
     * so every month - so a sector that splits this figure splits all of it.
     */
    public Map<String, Double> otherRevenueParts() { return statement.otherParts; }

    /** ...and the exports that are not a good, by name (FC2; Statement.servicesSold): the builders' work sold abroad. In revenue beside the goods sold and otherRevenue. */
    public Map<String, Double> servicesSoldParts() { return statement.servicesSold; }

    /**
     * ...and the same for the cost line: what is in Inputs that is not a good.
     *
     * Named where it was charged rather than derived here, so it is exact by
     * construction and cannot drift from the total the way a reconstructed
     * figure can. The goods in statement.bought plus these parts come to
     * statement.inputs to the cent, and SectorBooksCheck says so every month.
     */
    public Map<String, Double> otherInputParts() { return statement.otherInputs; }

    /**
     * ...and where those names come from, read off the sector's LIVE fields at
     * the moment the month is struck.
     *
     * IT HAS TO BE FROZEN AND NOT READ LATE, which is what the first version
     * got wrong and what SectorBooksCheck caught the same afternoon. The
     * builders' recognisedThisMonth and repairsThisMonth are working fields:
     * they are zeroed and refilled as the next month runs, so a screen reading
     * them is reading a month the statement above it is not about. The check
     * said so in the plainest possible way - the named parts for month 3 added
     * up to month 4's figure:
     *
     *     FAIL Construction other revenue named month 3: 715.90, expected 7.90
     *     FAIL Construction other revenue named month 4: 3,011.77, expected 716.90
     *
     * So strike() takes a copy, exactly as it does for the per-good money, and
     * everything the income statement draws comes off the struck month.
     */
    protected Map<String, Double> nameOtherRevenue() {
        Map<String, Double> parts = new LinkedHashMap<>();
        if (Math.abs(statement.otherRevenue) > 0) parts.put("Work billed", statement.otherRevenue);
        return parts;
    }

    /**
     * The operations page, as data: the factory's block (plantLines()) when
     * the sector keeps it, then the sector's own lines (ownLines()).
     *
     * SPLIT IN TWO (0.7.30), with nothing about what it returns changed: the
     * Sectors screen draws the factory's block as a picture - what goes in,
     * what the plant makes of it and what comes out (SectorFlow) - and the
     * sector's own lines under it, so it has to be able to tell the two apart.
     * The five sectors that added to the block (Agriculture, Business
     * Services, Food Processing, Manufacturing, Mining) add in ownLines() now;
     * the seven that replaced it (Automotive, Construction, Freight, Luxury
     * Retail, Real Estate, Restaurants, Retail) say so in hasPlantBlock() and
     * return their whole page from ownLines(). This is still the one list the
     * console prints and SectorBooksCheck audits.
     */
    public List<Line> operations(Game game) {
        List<Line> lines = hasPlantBlock() ? plantLines(game) : new ArrayList<>();
        lines.addAll(ownLines(game));
        return lines;
    }

    /** Whether its operations page opens on the factory's block (0.7.30): false for the seven sectors whose page is all their own. */
    public boolean hasPlantBlock() { return true; }

    /** The sector's own lines, after the factory's block (0.7.30): none unless it says more. */
    public List<Line> ownLines(Game game) { return new ArrayList<>(); }

    /**
     * The factory's block (0.7.30; operations() itself until then): the
     * plant - staffed, running at, and the five ratios - then a block per
     * good it makes and per good it buys. SectorFlow is the same figures as
     * numbers.
     */
    public List<Line> plantLines(Game game) {
        List<Line> lines = new ArrayList<>();
        Formats f = Formats.INSTANCE;
        lines.add(Line.head("The plant"));
        /*
         * NOTHING STANDING IS SAID IN WORDS (0.7.30). With no building there
         * are no posts, so the fill read its empty default, "Staffed 100%",
         * and the four ratios the city hands every sector still multiplied to
         * a rate - "Running at 43%" in red over Mining, Materials and Business
         * Services with nothing to run (the project's spec-sectors-0730.md,
         * B4). Construction's own page says "no depot yet" for the same thing.
         */
        if (buildingsStanding() <= 0) {
            lines.add(Line.of("Staffed", "no plant standing", Line.Tone.MUTED));
            lines.add(Line.of("Running at", "no plant standing", Line.Tone.MUTED));
        } else {
            lines.add(Line.of("Staffed", f.pct(averageFill), averageFill < .9 ? Line.Tone.WARN : Line.Tone.NONE));
            double rate = getOperatingRate();
            lines.add(Line.of("Running at", f.pct(rate),
                    rate < .5 ? Line.Tone.BAD : rate < .9 ? Line.Tone.WARN : Line.Tone.GOOD));
            // The six MULTIPLY (getOperatingRate()): it said "cut by whichever is
            // thinnest" and left the vans out, beside a rate well under the
            // thinnest of them (B3). The sixth is its freight since FR2: the
            // lesser of its vans' ratio and Haulage's (getFreightRatio()).
            lines.add(Line.note(String.format(
                    "Staffed %s \u00d7 power %s \u00d7 water %s \u00d7 roads %s \u00d7 well %s \u00d7 freight %s"
                    + " (its vans for its goods, Freight's trucks for its bulk)"
                    + " \u2014 all six multiply, so every thin one cuts the output, not only the thinnest.",
                    f.pct(averageFill), f.pct(energyRatio), f.pct(waterRatio), f.pct(roadRatio), f.pct(healthRatio),
                    f.pct(getFreightRatio()))));
        }
        for (Good g : makes) {
            if (!g.traded()) continue;
            Output o = output(g);
            /*
             * A GOOD THIS SECTOR HAS NO PLANT FOR IS NOT A LINE ON ITS SCREEN
             * (2026-09-16).
             *
             * `makes` is the SECTOR's list, not the city's buildings, so a city
             * with a Grain Farm and no Livestock Farm still declares MEAT,
             * DAIRY_EGGS, VEGETABLES and FRUIT - and drew four blocks of zeroes,
             * each of them printing "Cost to make one:
             * $9,223,372,036,854,775,807". That figure is getCostPerUnit()'s
             * SENTINEL for "there is no line to cost", which is the right answer
             * for the investor comparing projects and is not a price. Found by
             * playing the game rather than by any harness; SectorBooksCheck walks
             * every sector's page every month now and refuses a value that is not
             * a figure.
             *
             * A warehouse outlives its plant, so stock alone still earns a block
             * - and that block is where "no plant" belongs, said in words.
             */
            if (o.capacity <= 0 && o.produced <= 0 && o.exportBound <= 0
                    && o.soldLocal <= 0 && o.exported <= 0 && getStock(g) <= 0) continue;
            GoodsMarket m = markets == null ? null : markets.get(g);
            lines.add(Line.head(g.label()));
            lines.add(Line.of("Could make", f.units(o.capacity, g)));
            lines.add(Line.of("Made", f.units(o.produced + o.exportBound, g)));
            if (o.idled > 0) lines.add(Line.of("Idled", f.units(o.idled, g), Line.Tone.MUTED));
            lines.add(Line.of("Sold at home", f.units(o.soldLocal, g)));
            if (o.exported > 0) lines.add(Line.of("Exported", f.units(o.exported, g), Line.Tone.GOOD));
            if (m != null) {
                lines.add(Line.of("Price", f.amount(m.getLocalPrice())));
                boolean costed = Double.isFinite(o.costPerUnit) && o.costPerUnit < Double.MAX_VALUE;
                lines.add(Line.of("Cost to make one", costed ? f.amount(o.costPerUnit) : "no plant",
                        costed && o.costPerUnit > m.getLocalPrice() ? Line.Tone.BAD
                                : costed ? Line.Tone.NONE : Line.Tone.MUTED));
            }
            if (g.stockable()) {
                lines.add(Line.of("In the warehouse", f.units(getStock(g), g)));
                if (o.withheld > 0) {
                    lines.add(Line.of("Held back", f.units(o.withheld, g), Line.Tone.WARN));
                    lines.add(Line.note("It will not sell below what a unit costs to ship. Stock it refuses to move at today's price sits in the warehouse instead."));
                }
                if (o.writtenOff > 0) lines.add(Line.of("Spoiled", f.units(o.writtenOff, g), Line.Tone.BAD));
            }
        }
        for (Good g : uses) {
            if (!g.traded()) continue;
            Input in = input(g);
            GoodsMarket m = markets == null ? null : markets.get(g);
            lines.add(Line.head(g.label() + ", bought"));
            lines.add(Line.of("Wanted", f.units(in.bid, g)));
            lines.add(Line.of("From the city", f.units(in.boughtLocal, g),
                    in.boughtLocal > 0 ? Line.Tone.GOOD : Line.Tone.WARN));
            if (in.imported > 0) lines.add(Line.of("Imported instead", f.units(in.imported, g), Line.Tone.WARN));
            if (m != null && m.good().importable()) {
                lines.add(Line.note(String.format("Local %s is %s a %s and imported %s. Both work; one keeps the margin here.",
                        g.label().toLowerCase(), f.amount(m.getLocalPrice()), g.unit(), f.amount(m.netImportPrice()))));
            }
            if (hasPantry(g)) lines.add(Line.of("On hand", f.units(getPantry(g), g)));
        }
        return lines;
    }

    /* ===================================================================
       SAVE AND RESTORE
       =================================================================== */

    /** Everything about this sector that a save has to carry. See SectorState. */
    public SectorState toState() {
        SectorState s = new SectorState();
        s.key = key;
        s.cash = cash;
        s.interest = interestExpense;
        s.propertyTax = propertyTaxExpense;
        s.maintenance = maintenanceExpense;
        s.taxRate = taxRate;
        s.payrollPerType = wages.clone();
        // ...and the ratios its month was run at (0.7.63; SectorState.energyRatio).
        s.energyRatio = ratioToSave(energyRatio);
        s.waterRatio = ratioToSave(waterRatio);
        s.roadRatio = ratioToSave(roadRatio);
        s.healthRatio = ratioToSave(healthRatio);
        s.utilityDraw = new SectorState.UtilityDraw(electricity, electricityAtRun, electricityBeforeSteam, electricityAtRunBeforeSteam,
                powerSurplus, highVoltageShare, water);
        for (Map.Entry<Good, Double> e : stock.entrySet())  s.stock.put(e.getKey().name(), e.getValue());
        for (Map.Entry<Good, Double> e : pantry.entrySet()) s.pantry.put(e.getKey().name(), e.getValue());
        for (Map.Entry<Good, Double> e : pantryUsedLastMonth.entrySet()) s.pantryUsed.put(e.getKey().name(), e.getValue());
        s.ledger = SectorState.LedgerState.of(pending);
        s.statement = SectorState.StatementState.of(statement);
        // ...and what its borrowing cost it up front, still to expense (0.7.102, A16): to its last charge.
        int last = BORROWING_COST_MOST_MONTHS;
        while (last > 0 && borrowingChargesLeft[last] == 0) last--;
        s.borrowingChargesLeft = last > 0 ? java.util.Arrays.copyOf(borrowingChargesLeft, last + 1) : null;
        s.vansKnown = vansKnown;
        // ...and the activity its draw was settled at (PL1), and the one a forecast plans for.
        s.powerActivity = activityToSave(powerActivity);
        s.powerPlanned = activityToSave(powerPlanned);
        s.powerRun = activityToSave(powerRun);
        // The month's trade in units (A1): through the getters, so a city
        // loaded and saved again before its first press carries it again -
        // written even when empty, which a save from before it is not (0.7.63).
        s.exported = new LinkedHashMap<>();
        s.imported = new LinkedHashMap<>();
        s.boughtLocal = new LinkedHashMap<>();
        s.writtenOff = new LinkedHashMap<>();
        // Only a good the sector has a row or a carried figure for can have one to write (GT1): every good asked eight
        // questions, for every sector, was most of what the sectors cost the month that autosaves; a sector holds a handful.
        Good[] goods = Good.values();
        boolean[] touched = new boolean[goods.length];
        for (Good g : outputs.keySet()) touched[g.ordinal()] = true;
        for (Good g : inputs.keySet()) touched[g.ordinal()] = true;
        for (Good g : carriedExports.keySet()) touched[g.ordinal()] = true;
        for (Good g : carriedImports.keySet()) touched[g.ordinal()] = true;
        for (Good g : carriedBoughtLocal.keySet()) touched[g.ordinal()] = true;
        for (Good g : carriedWrittenOff.keySet()) touched[g.ordinal()] = true;
        for (Good g : goods) {
            if (!touched[g.ordinal()]) continue;
            double shipped = unitsExported(g), landed = unitsImported(g);
            if (shipped > 0) s.exported.put(g.name(), shipped);
            if (landed > 0) s.imported.put(g.name(), landed);
            // ...and what it bought at home (FR2): Haulage bills the city leg of it.
            double home = unitsBoughtLocal(g);
            if (home > 0) s.boughtLocal.put(g.name(), home);
            // ...and what the month wrote off (0.7.133), through its getter: WHAT A MONTH WROTE OFF, PAST ITS STRIKE.
            double lost = unitsWrittenOff(g);
            if (lost > 0) s.writtenOff.put(g.name(), lost);
        }
        s.extras = new LinkedHashMap<>();
        saveExtras(s.extras);
        return s;
    }

    public void restore(SectorState s) {
        if (s == null) return;
        cash = s.cash;
        restoreBills(s);
        stock.clear();
        pantry.clear();
        pantryUsedLastMonth.clear();
        /*
         * A GOOD THIS BUILD DOES NOT KNOW IS DROPPED, NOT SHIFTED - the same
         * answer the age bands take, and for the same reason: there is nowhere
         * honest to put it. The first case was FOOD, retired 2026-09-15, so a
         * city saved before that day opens with its mills' food warehouse empty
         * and its ovens' bread warehouse filling from the next month. It is
         * said out loud rather than done quietly, because a warehouse emptying
         * on load is the kind of thing a player notices and cannot explain.
         */
        if (s.stock != null) for (Map.Entry<String, Double> e : s.stock.entrySet()) {
            Good g = Good.byName(e.getKey());
            if (g == null) {
                if (e.getValue() != null && e.getValue() > 0) {
                    System.out.println(key + ": this save holds " + String.format("%,.0f", e.getValue())
                            + " of \"" + e.getKey() + "\", which this version no longer trades; dropped.");
                }
                continue;
            }
            if (e.getValue() != null) stock.put(g, Math.max(0, e.getValue()));
        }
        if (s.pantry != null) for (Map.Entry<String, Double> e : s.pantry.entrySet()) {
            Good g = Good.byName(e.getKey());
            if (g != null && e.getValue() != null) pantry.put(g, Math.max(0, e.getValue()));
        }
        if (s.pantryUsed != null) for (Map.Entry<String, Double> e : s.pantryUsed.entrySet()) {
            Good g = Good.byName(e.getKey());
            if (g != null && e.getValue() != null) pantryUsedLastMonth.put(g, Math.max(0, e.getValue()));
        }
        pending = s.ledger == null ? new Ledger() : s.ledger.toLedger();
        if (s.statement != null) restoreStatement(s.statement.toStatement());
        // ...and its borrowing's costs still to expense (0.7.102): an older save has none - what its borrowing
        // cost it moved its equity the month it was paid, outside the trading result - which is nothing to expense.
        java.util.Arrays.fill(borrowingChargesLeft, 0);
        if (s.borrowingChargesLeft != null) {
            for (int k = 1; k < Math.min(BORROWING_COST_MOST_MONTHS + 1, s.borrowingChargesLeft.length); k++) {
                double v = s.borrowingChargesLeft[k];
                borrowingChargesLeft[k] = Double.isFinite(v) ? v : 0;
            }
        }
        /*
         * FALSE IN A SAVE FROM BEFORE VANS, which is what the flag is for -
         * see vansKnown. It is a field on SectorState rather than an extra
         * because extras are a SUBCLASS hook and this is the base class's own
         * state; writing it through saveExtras() would have depended on every
         * override remembering to call super, and two of them do not.
         */
        vansKnown = s.vansKnown;
        // ...and the activity its draw was settled at (PL1); a save from before it has none, and every building draws whole.
        activityFromSave(s.powerActivity, powerActivity);
        activityFromSave(s.powerPlanned, powerPlanned);
        activityFromSave(s.powerRun, powerRun);
        // ...and the month's trade, carried to the first strike (A1); a save
        // from before it has no map, which is the zero it always read.
        carry(s.exported, carriedExports);
        carry(s.imported, carriedImports);
        // ...and what it bought at home (FR2); a save without the map carries none.
        carry(s.boughtLocal, carriedBoughtLocal);
        // ...and its write-offs (0.7.133); an older save has none, which is what its accounts added back.
        carry(s.writtenOff, carriedWrittenOff);
        struckWrittenOff.clear();
        // ...and a save from before the units carries neither map: derived once the prices are back.
        tradeToDerive = s.exported == null && s.imported == null;
        restoreExtras(s.extras == null ? new LinkedHashMap<>() : s.extras);
    }

    /** The bills of the month back, over whatever a rebuild re-derived. See Game.loadGame(). */
    public void restoreBills(SectorState s) {
        if (s == null) return;
        interestExpense = Math.max(0, s.interest);
        propertyTaxExpense = Math.max(0, s.propertyTax);
        maintenanceExpense = Math.max(0, s.maintenance);
        taxRate = Math.max(0, s.taxRate);
        // Restore the held bill after the rebuild: scaling wage-times-posts and
        // multiplying a scaled wage by posts need not round to the same bit.
        if (s.payrollPerType != null && s.payrollPerType.length == wages.length)
            System.arraycopy(s.payrollPerType, 0, wages, 0, wages.length);
        // ...and the ratios the month was run at, over the services' next-month
        // figures the rebuild set (0.7.63; SectorState.energyRatio). An older save
        // has none and keeps the rebuild's.
        if (s.energyRatio != null) energyRatio = s.energyRatio;
        if (s.waterRatio != null)  waterRatio = s.waterRatio;
        if (s.roadRatio != null)   roadRatio = s.roadRatio;
        if (s.healthRatio != null) healthRatio = s.healthRatio;
        SectorState.UtilityDraw draw = s.utilityDraw;
        if (draw != null) {
            electricity = draw.power();
            electricityAtRun = draw.plannedPower();
            electricityBeforeSteam = draw.powerBeforeSteam();
            electricityAtRunBeforeSteam = draw.plannedPowerBeforeSteam();
            powerSurplus = draw.powerSurplus();
            highVoltageShare = draw.highVoltageShare();
            water = draw.water();
        }
    }

    /** A ratio for the save: itself, or null when it is not a number - Gson writes no NaN, and the load then derives it. */
    private static Double ratioToSave(double r) { return Double.isFinite(r) ? r : null; }

    /** A sector with state of its own - a price it walks, an order book - writes it here by name. */
    protected void saveExtras(Map<String, Double> extras) { }

    /** ...and reads it back. A missing name is a save from before the field; leave the default. */
    protected void restoreExtras(Map<String, Double> extras) { }

    /** Everything back to a founding sector. */
    public void reset() {
        cash = 0;
        stock.clear();
        pantry.clear();
        pantryUsedLastMonth.clear();
        pending = new Ledger();
        outputs.clear();
        inputs.clear();
        orderShares.clear();
        wholeShares.clear();
        ordering = false;
        carriedExports.clear();
        carriedImports.clear();
        carriedBoughtLocal.clear();
        carriedWrittenOff.clear();
        struckWrittenOff.clear();
        restoreStatement(new Statement());
        interestExpense = propertyTaxExpense = maintenanceExpense = foreignIncome = 0;
        landValue = buildingsValue = bondsPayable = 0;
        java.util.Arrays.fill(borrowingChargesLeft, 0);
        averageFill = 1;
        java.util.Arrays.fill(wages, 0);
        java.util.Arrays.fill(jobs, 0);
        energyRatio = waterRatio = roadRatio = healthRatio = 1;
        powerSeason = 1;
        forgetActivity();
        vansKnown = false;
        tradeToDerive = false;
        resetExtras();
    }

    protected void resetExtras() { }

    /**
     * Its money in the new unit. Units of stock, posts and ratios are not
     * money and do not move; every price and every dollar does.
     */
    public void redenominate(double scale) {
        cash *= scale;
        spendingResidue *= scale;
        interestExpense *= scale;
        propertyTaxExpense *= scale;
        maintenanceExpense *= scale;
        foreignIncome *= scale;
        landValue *= scale;
        buildingsValue *= scale;
        bondsPayable *= scale;
        for (int k = 0; k <= BORROWING_COST_MOST_MONTHS; k++) borrowingChargesLeft[k] *= scale;
        pricePerWatt *= scale;
        pricePerWattIndustry *= scale;
        pricePerWattWorks *= scale;
        pricePerWaterUnit *= scale;
        fleetDieselCost *= scale;
        fleetDieselImported *= scale;
        rPurchaseBudget *= scale;
        rOrderValue *= scale;
        rForgone *= scale;
        rForgoneValue.replaceAll((g, v) -> v * scale);
        rShelfShortValue *= scale;
        for (int i = 0; i < wages.length; i++) wages[i] *= scale;
        pending.scale(scale);
        statement.scale(scale);
        // A line with nothing to cost holds Double.MAX_VALUE, which the screens read as "no plant": a sentinel, not a price (CUR1).
        for (Output o : outputs.values()) if (o.costPerUnit < Double.MAX_VALUE) o.costPerUnit *= scale;
        redenominateExtras(scale);
    }

    protected void redenominateExtras(double scale) { }

    @Override
    public String toString() { return key; }

    /* =====================================================================
       THE POWER, FOR THE PICTOGRAMS (0.7.141, batch I11; IndustryView)

       THE POWER ITS WORKS MAKE THEMSELVES nets each building's power against
       its draw (EconomyManager.setElectricityConsumption()) and keeps the
       two sides: what it buys from the grid and what it sells. The picture
       draws all four - made, drawn, bought and sold - so the two it nets are
       read here off the same buildings, by the same test; for each building
       what it makes less what it draws is what it sells less what it buys.
       Reads only.
       ===================================================================== */

    /** kW its buildings make themselves, at the run the month settled (PL1; powerRun()): every billed building's gen (BuildingsTemplate.genAt()) - nothing until a works makes power. */
    public double getPowerMade() {
        return buildings == null ? 0 : buildings.totalBySector(key,
                t -> BuildingsTemplate.isBilledForUtilities(t) ? t.genAt(powerRun(t)) : 0);
    }

    /** ...and kW they draw, at the activity it settled, before what they make: every billed building's (BuildingsTemplate.drawAt()). */
    public double getPowerDrawn() {
        return buildings == null ? 0 : buildings.totalBySector(key,
                t -> BuildingsTemplate.isBilledForUtilities(t) ? t.drawAt(powerActivity(t)) : 0);
    }

    /** ...and kW they draw from the grid past what they make: the net draw its bill is struck on (setElectricityConsumption()), beside the surplus it sells (getPowerSurplus()). */
    public double getGridDraw() {
        return electricity;
    }
}
