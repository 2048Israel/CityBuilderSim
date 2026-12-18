package ham.citybuildersim.sectors;

import ham.citybuildersim.BuildingType;
import ham.citybuildersim.BuildingsTemplate;
import ham.citybuildersim.BusinessInvestment;
import ham.citybuildersim.BuildingsStacks;
import ham.citybuildersim.Deposit;
import ham.citybuildersim.Formats;
import ham.citybuildersim.Game;
import ham.citybuildersim.Good;
import ham.citybuildersim.NewUnit;
import ham.citybuildersim.GoodsMarket;
import ham.citybuildersim.LandManager;
import ham.citybuildersim.Resource;
import ham.citybuildersim.Sector;
import ham.citybuildersim.Sectors;
import ham.citybuildersim.World;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

/**
 * Oil wells. THE SIXTEENTH SECTOR (0.7.62, batch K; the project's
 * spec-land.md 2.7).
 *
 * MINING'S SHAPE, ON THE OTHER RESOURCE. The world laid oil in fields from
 * the start (Resource.OIL, batch J1a) and the land office has sold the
 * ground over it since J1b; this is what lifts it. A well stands on an
 * unworked oil site the city owns (Game.hasDepositFor(), by its good), lifts
 * 415 t of crude a month - a hundred barrels a day - and ships what it
 * lifts: CRUDE is a flow good, so what the refiners do not take at the
 * local price leaves at the export price the same month, which is why a
 * well is worth drilling before there is a refinery. The ground limits it
 * through the template's hook (groundLimit()), and the wells retire when
 * the oil runs out, as the mines do when the ore does.
 *
 * SINCE 0.7.84 (batch O7; docs/studies/spec-oil.md 2.6) A WELL DECLINES: it
 * lifts its 415 t the month it opens and 10% less each year after, and is
 * retired below ten barrels a day, after 263 months (THE WELLS DECLINE, below);
 * a land well stands only on a dry site - a field whose centre is on land -
 * and has one post, not three.
 *
 * SINCE 0.7.91 (batch O10; docs/studies/spec-oil.md 2.7, 2.11) THE SEA'S OIL IS
 * LIFTED TOO: an Offshore Platform stands on a sea field the city
 * owns (a fixed jacket to 150 m, since DW1 a floating platform past it, DEEP WATER below), its Platform Wells lift in its slots, shuttle tankers take their
 * crude ashore at the boundary's freight, and a Crude Pipeline replaces
 * them where the freight it saves over the field's life repays it (THE OIL
 * AT SEA, below). The planner weighs the three kinds after the land well.
 *
 * SINCE 0.7.93 (batch O10b; Jerus: "two pools, offshore oil and ground
 * oil") THE CITY'S CRUDE IS TWO POOLS (LandManager's THE TWO OIL POOLS): the
 * land wells lift the ground pool only, the platform wells the offshore pool
 * only, each sized from its own fields (groundLimit()).
 *
 * Everything else - the books, the credit, the market, the payroll, the
 * export - is the template's.
 */
public final class Oil extends Sector {

    public Oil() {
        super("Oil", "Oil", BuildingType.MINING);
        makes(Good.CRUDE);
        blurb("Lifts crude from the city's oil fields and sells it to the refinery, or ships "
                + "it abroad when the refinery does not want it. The oil the city owns is the "
                + "limit, and the city has to buy the ground it is under.");
    }

    /**
     * The ground, not the well, decides what comes up - since 0.7.93 each
     * kind's own pool (LandManager's THE TWO OIL POOLS): the platform wells'
     * part of the month's ask, their nameplate (getCapacityAtSea()) at the
     * month's rate, from the offshore pool, and the rest - the land wells' -
     * from the ground pool. With no platform well, all of it the ground's.
     */
    @Override
    protected double groundLimit(Good g, double asked) {
        if (game == null || g != Good.CRUDE) return asked;
        LandManager land = game.getLandManager();
        if (land == null) return asked;
        double atSea = Math.min(asked, getCapacityAtSea() * getOperatingRate());
        if (!(atSea > 0)) {
            liftedAtSea = 0;
            return liftedOnGround = land.extractOil(asked);
        }
        liftedOnGround = land.extractOil(asked - atSea);
        liftedAtSea = land.extractOilAtSea(atSea);
        return liftedOnGround + liftedAtSea;
    }

    /** The month's crude by pool, as groundLimit() lifted it (0.7.93): the land wells' from the ground pool and the platform wells' from the offshore pool. Not saved: the shuttle reads it the month it is lifted. */
    private double liftedOnGround, liftedAtSea;

    public double getLiftedOnGround() { return liftedOnGround; }
    public double getLiftedAtSea()    { return liftedAtSea; }

    /** What the wells could lift this month if the ground allowed it. */
    public double getPotentialOutput() {
        return getCapacity(Good.CRUDE) * getOperatingRate();
    }

    /* =====================================================================
       THE WELLS DECLINE (0.7.84, batch O7; docs/studies/spec-oil.md 2.6, the
       project's oil-and-ports-research.md 3)

       A well lifted its 415 t a month - a hundred barrels a day - for as
       long as its field had oil. A real one does not: an onshore well loses
       10-25% in its first year and a field 4.2% a year [W6]; a well on a
       shallow-water platform holds a plateau of two or three years and then
       loses 8.5% a year [W6][W16]. The research's proposal (3.2): each land
       well loses 10% a year (est.) and retires below ten barrels a day, and
       the sector's one-well-a-month rule refills its site.

       VINTAGES. The wells are kept as vintages - the month a batch of them
       opened, how many, and their kind (LAND, and since 0.7.91 PLATFORM) -
       saved in the sector's extras as vintages.<month>.<KIND>. A well lifts
       its template's nameplate times its kind's profile at its age in
       months (profile()), so the sector's nameplate is the sum over its
       vintages (getCapacity()), struck once a month and cached on it.

       ONE COUNT, MANY WAYS TO MOVE IT. Wells open (the month's completions,
       a fixture's stand, a load) and close (worn out, the shrinking rules, a
       demolition, a buy-out) by paths that know nothing of vintages. So the
       vintages are read against the wells standing (view()): wells they do
       not hold are new this month, and wells they hold that no longer stand
       were the oldest - the retirements below take the oldest first, and
       every other rule that sells a well is taken to sell its least
       productive one. The vintages are struck to that reading once a month,
       at its end (endOfMonth()), after the month's completions have lifted:
       a well lifts its whole nameplate the month it opens, and the month's
       retirements, at its top (Game.runRetirement()), read its age then.
       A read never moves them, so nothing a screen reads changes the month.

       A save from before 0.7.84 has no vintages: every well it stands is
       read as new, and struck as opened the first month the city plays.
       ===================================================================== */

    /** A well's kind: on land, on a dry site; or in an offshore platform's slot (0.7.91, THE OIL AT SEA). Saved by name. */
    public enum WellKind { LAND, PLATFORM }

    /** A batch of wells: the month they opened, how many, and their kind. */
    public record Vintage(int month, long count, WellKind kind) { }

    /** A land well keeps nine tenths of its lift a year: it loses 10% a year (the research's 3.2, est.; [W6]). */
    public static final double LAND_KEEPS_A_YEAR = .9;

    /** A platform well holds its lift for a plateau of three years (the research's 3.1: two or three [W6][W16]; spec-oil 2.6)... */
    public static final int PLATFORM_PLATEAU_MONTHS = 36;

    /** ...and then keeps 91.5% of it a year: it loses 8.5% a year, the IEA's shallow-offshore rate [W6][W16]. */
    public static final double PLATFORM_KEEPS_A_YEAR = .915;

    /** A platform well on a field in deep water keeps 89.7% of its lift a year past its plateau: it loses 10.3% a year, the IEA's observed post-peak decline of conventional deep and ultra-deep offshore fields, Table 1 [W6] (DW1; the plateau is the shallow platform's, the report gives none apart by depth). */
    public static final double DEEP_KEEPS_A_YEAR = .897;

    /** The depth from which a platform's wells decline at DEEP_KEEPS_A_YEAR: 450 m, the IEA's line between shallow water (under 450 m) and deepwater (450 to 1,500 m; ultra-deepwater below), its footnote 2 [W6] (DW1). */
    public static final double DEEP_DECLINE_FROM_M = 450;

    /** A well's nameplate is a hundred barrels a day (BuildingManager, FUEL: 415 t a month at 7.33 barrels a tonne). */
    public static final double NAMEPLATE_BARRELS_A_DAY = 100;

    /** A well lifting under ten barrels a day is worn out and retired (the research's 3.2): 41.5 t a month of a 415 t well's. */
    public static final double WORN_OUT_BARRELS_A_DAY = 10;

    /** ...the share of its nameplate a well is retired under: WORN_OUT_BARRELS_A_DAY over NAMEPLATE_BARRELS_A_DAY, a tenth. */
    public static final double WORN_OUT_SHARE = WORN_OUT_BARRELS_A_DAY / NAMEPLATE_BARRELS_A_DAY;

    /** The extras' key a vintage is saved under: vintages.<month opened>.<kind>, its count the value. */
    public static final String VINTAGE_KEY = "vintages.";

    /**
     * The share of its nameplate a well of `kind` lifts at `age` months (pure):
     * a land well LAND_KEEPS_A_YEAR to the power of its years; a platform well
     * 1 through its plateau and PLATFORM_KEEPS_A_YEAR to the power of its
     * years past it - DEEP_KEEPS_A_YEAR for a platform whose field declines
     * deep (DW1, declinesDeep()). StrictMath, as World's arithmetic, so a well
     * declines the same on every machine. An age under nothing is read as
     * nothing.
     */
    public static double profile(WellKind kind, int age, boolean deep) {
        int a = Math.max(0, age);
        if (kind == WellKind.PLATFORM) {
            return a < PLATFORM_PLATEAU_MONTHS ? 1
                    : StrictMath.pow(deep ? DEEP_KEEPS_A_YEAR : PLATFORM_KEEPS_A_YEAR, (a - PLATFORM_PLATEAU_MONTHS) / 12.0);
        }
        return StrictMath.pow(LAND_KEEPS_A_YEAR, a / 12.0);
    }

    /** ...a shallow platform's, or a land well's: profile(kind, age, false). */
    public static double profile(WellKind kind, int age) {
        return profile(kind, age, false);
    }

    /** The age, in months, from which a well of `kind` lifts under WORN_OUT_SHARE of its nameplate: 263 on land, 348 on a platform. */
    public static int lifeMonths(WellKind kind) {
        return lifeMonths(kind, false);
    }

    /** ...and a platform well on a field that declines deep (DW1): the first age at which DEEP_KEEPS_A_YEAR leaves it under WORN_OUT_SHARE, 291; a land well's as ever. */
    public static int lifeMonths(WellKind kind, boolean deep) {
        return kind != WellKind.PLATFORM ? LAND_LIFE : deep ? DEEP_LIFE : PLATFORM_LIFE;
    }

    /** Each kind's life in months, worked out once from its profile (firstWornOut()): a land well's, a shallow platform's, a deep one's. */
    private static final int LAND_LIFE = firstWornOut(WellKind.LAND, false), PLATFORM_LIFE = firstWornOut(WellKind.PLATFORM, false),
            DEEP_LIFE = firstWornOut(WellKind.PLATFORM, true);

    private static int firstWornOut(WellKind kind, boolean deep) {
        int age = 0;
        while (!(profile(kind, age, deep) < WORN_OUT_SHARE)) age++;
        return age;
    }

    /** The vintages as struck, oldest first (the month's reading is vintagesNow()). */
    private final List<Vintage> vintages = new ArrayList<>();

    /** Moves with every change to `vintages`, for the lift's cache. */
    private long vintagesStamp;

    /** The vintages as struck last, oldest first: what the save carries. */
    public List<Vintage> vintages() {
        return List.copyOf(vintages);
    }

    /** Whether a building is a land well: one of this sector's MINING templates that lifts crude, and not a platform's well (0.7.91). */
    public static boolean isLandWell(BuildingsTemplate t) {
        return t != null && t.getCategory() == BuildingType.MINING && t.makes(Good.CRUDE) > 0 && !t.isPlatformWell();
    }

    /** Whether a building is a well of either kind: a land well, or a platform's (0.7.91). */
    public static boolean isWell(BuildingsTemplate t) {
        return isLandWell(t) || (t != null && t.isPlatformWell() && t.makes(Good.CRUDE) > 0);
    }

    /** The land wells standing, finished. */
    public long landWellsStanding() {
        if (buildings == null) return 0;
        long n = 0;
        for (BuildingsTemplate t : buildings.getTemplatesBySector(key())) {
            if (isLandWell(t)) n += buildings.getQuantity(t.getId());
        }
        return n;
    }

    /** A land well's nameplate a month: the template's crude (415 t); 0 with no such template. */
    public double wellNameplate() {
        if (buildings == null) return 0;
        for (BuildingsTemplate t : buildings.getTemplatesBySector(key())) {
            if (isLandWell(t)) return t.makes(Good.CRUDE);
        }
        return 0;
    }

    /** The month the vintages are read at: the game's. */
    private int monthNow() {
        return game == null ? 0 : game.getMonth();
    }

    /**
     * Vintages read against the wells standing (pure): of `kind`, those it
     * holds past the wells standing are dropped oldest first, and wells
     * standing past those it holds are a new vintage opened in `month`;
     * vintages of the other kind are left as they are.
     */
    public static List<Vintage> view(List<Vintage> kept, WellKind kind, long standing, int month) {
        long held = 0;
        for (Vintage v : kept) if (v.kind() == kind) held += v.count();
        List<Vintage> out = new ArrayList<>(kept.size() + 1);
        long drop = Math.max(0, held - Math.max(0, standing));
        for (Vintage v : kept) {
            if (v.kind() != kind || drop == 0) {
                out.add(v);
                continue;
            }
            long gone = Math.min(drop, v.count());
            drop -= gone;
            if (v.count() > gone) out.add(new Vintage(v.month(), v.count() - gone, kind));
        }
        long added = Math.max(0, standing - held);
        if (added > 0) {
            Vintage last = out.isEmpty() ? null : out.get(out.size() - 1);
            if (last != null && last.month() == month && last.kind() == kind) {
                out.set(out.size() - 1, new Vintage(month, last.count() + added, kind));
            } else {
                out.add(new Vintage(month, added, kind));
            }
        }
        return out;
    }

    /**
     * The vintages this month, read against the wells standing (view()): what
     * the lift and the retirements read - the land wells, and since 0.7.91 the
     * platform wells in a platform's slots (THE OIL AT SEA). A city with no
     * platform reads exactly the land wells' view.
     */
    public List<Vintage> vintagesNow() {
        return vintagesFor(landWellsStanding(), platformWellsInSlots(), monthNow());
    }

    /** The vintages read against `land` land wells and `platform` platform wells in slots, in `month`: the land's view, then the platforms'. */
    private List<Vintage> vintagesFor(long land, long platform, int month) {
        return view(view(vintages, WellKind.LAND, land, month), WellKind.PLATFORM, platform, month);
    }

    /** Strikes the vintages to this month's reading (endOfMonth(): once a month, after it has lifted). */
    public void strikeVintages() {
        List<Vintage> now = vintagesNow();
        if (now.equals(vintages)) return;
        vintages.clear();
        vintages.addAll(now);
        vintagesStamp++;
    }

    /** A fixture's vintages, struck as given, oldest first (WellCheck, SaveFileCheck). */
    public void setVintagesForTest(List<Vintage> given) {
        vintages.clear();
        vintages.addAll(given);
        vintagesStamp++;
    }

    /** The lift's cache: the month, the wells standing (land, and platform in slots), the vintages' stamp and the platforms (platformsNow()) it was summed for. */
    private int liftMonth = Integer.MIN_VALUE;
    private long liftStanding = -1, liftAtSea = -1;
    private long liftStamp = -1;
    private List<Platform> liftPlatforms;
    private double liftCached, liftAtSeaCached;

    /**
     * The crude the wells can lift a month (0.7.84): over this month's
     * vintages, each vintage's wells times a well's nameplate times its kind's
     * profile at its age, oldest first - cached on the month, the wells
     * standing and the vintages. Every other good, and a sector with no city,
     * the template's nameplate. Since 0.7.91 the platform wells in slots too,
     * each at its own template's nameplate (THE OIL AT SEA); since DW1 those
     * dealt to a platform on a deep field at the deep rate (THE DEEP WELLS
     * DECLINE FASTER, under DEEP WATER).
     */
    @Override
    public double getCapacity(Good g) {
        if (g != Good.CRUDE || game == null || buildings == null) return super.getCapacity(g);
        strikeLift();
        return liftCached;
    }

    /** The part of getCapacity(CRUDE) the platform wells lift (0.7.91): what the shuttle tankers and the pipelines carry. */
    public double getCapacityAtSea() {
        if (game == null || buildings == null) return 0;
        strikeLift();
        return liftAtSeaCached;
    }

    /**
     * Sums the month's lift into the cache, if the month, the wells, the vintages or the platforms moved. With no
     * platform on a deep field it is the sum there has always been, vintage by vintage, to the bit; with one, the
     * platform vintages are dealt to the platforms and each piece lifts at its platform's decline (DW1).
     */
    private void strikeLift() {
        int month = monthNow();
        long standing = landWellsStanding(), atSea = platformWellsInSlots();
        List<Platform> ps = atSea > 0 ? platformsNow() : List.of();
        if (month == liftMonth && standing == liftStanding && atSea == liftAtSea && vintagesStamp == liftStamp && ps == liftPlatforms) return;
        double each = wellNameplate(), eachAtSea = platformWellNameplate(), lift = 0, sea = 0;
        List<Vintage> now = vintagesFor(standing, atSea, month);
        boolean[] deep = deepFlags(ps);
        if (deep == null) {
            for (Vintage v : now) {
                if (v.kind() == WellKind.PLATFORM) {
                    double part = v.count() * eachAtSea * profile(v.kind(), month - v.month());
                    lift += part;
                    sea += part;
                } else {
                    lift += v.count() * each * profile(v.kind(), month - v.month());
                }
            }
        } else {
            for (Vintage v : now) {
                if (v.kind() != WellKind.PLATFORM) lift += v.count() * each * profile(v.kind(), month - v.month());
            }
            List<List<Vintage>> dealt = deal(now, ps);
            for (int i = 0; i < dealt.size(); i++) {
                for (Vintage v : dealt.get(i)) {
                    double part = v.count() * eachAtSea * profile(WellKind.PLATFORM, month - v.month(), deep[i]);
                    lift += part;
                    sea += part;
                }
            }
        }
        liftMonth = month;
        liftStanding = standing;
        liftAtSea = atSea;
        liftStamp = vintagesStamp;
        liftPlatforms = ps;
        liftCached = lift;
        liftAtSeaCached = sea;
    }

    /** The wells' nameplate at the template's figure, as if every one were new: what the decline is measured against. */
    public double newWellsCapacity() {
        return super.getCapacity(Good.CRUDE);
    }

    /** The wells standing that are worn out this month: past their kind's life (lifeMonths()), under ten barrels a day. */
    public long wornOut() {
        return wornOutOf(null);
    }

    /** ...of one kind (0.7.91): the land wells at 263 months, the platform wells at 348 - or, on a platform whose field declines deep, at the deep life (DW1). */
    public long wornOut(WellKind kind) {
        return wornOutOf(kind);
    }

    /** The wells of `kind` (both, for null) past their life: the platform wells each at the life of the platform they are dealt to, when one stands on a deep field (DW1), else every vintage at its kind's. */
    private long wornOutOf(WellKind kind) {
        long n = 0;
        int month = monthNow();
        List<Vintage> now = vintagesNow();
        List<Platform> ps = platformsNow();
        boolean[] deep = deepFlags(ps);
        for (Vintage v : now) {
            if (kind != null && v.kind() != kind) continue;
            if (deep != null && v.kind() == WellKind.PLATFORM) continue;
            if (month - v.month() >= lifeMonths(v.kind())) n += v.count();
        }
        if (deep != null && kind != WellKind.LAND) {
            List<List<Vintage>> dealt = deal(now, ps);
            for (int i = 0; i < dealt.size(); i++) {
                for (Vintage v : dealt.get(i)) if (month - v.month() >= lifeMonths(WellKind.PLATFORM, deep[i])) n += v.count();
            }
        }
        return n;
    }

    /** The land well the sector drills, its own template: what a worn-out well's retirement sells. */
    public BuildingsTemplate landWell() {
        if (buildings == null) return null;
        for (BuildingsTemplate t : buildings.getTemplatesBySector(key())) if (isLandWell(t)) return t;
        return null;
    }

    /** The month's loose ends (Markets.clearMonth()'s last step): the shuttle tankers paid for the month's crude ashore (0.7.91), the floating platforms' deep-water upkeep (DW1), the platforms and pipelines struck to what stood, and the vintages struck to the wells that stood this month. */
    @Override
    public void endOfMonth(Game game) {
        if (game == null) return;
        payShuttle();
        payDeepWaterUpkeep();
        strikeOffshore();
        strikeVintages();
    }

    @Override
    protected void saveExtras(Map<String, Double> extras) {
        for (Vintage v : vintages) extras.put(VINTAGE_KEY + v.month() + "." + v.kind().name(), (double) v.count());
        for (int i = 0; i < platforms.size(); i++) {
            Platform p = platforms.get(i);
            extras.put(PLATFORM_KEY + i + "." + p.cell() + "." + p.index() + "." + p.month(), (double) p.wells());
        }
        for (int i = 0; i < pipelines.size(); i++) {
            Pipeline p = pipelines.get(i);
            extras.put(PIPELINE_KEY + i + "." + p.cell() + "." + p.index() + "." + p.month(), (double) p.km());
        }
    }

    /** A save from before 0.7.84 has none: its wells are read as new (view()). A key or count that does not read is skipped. */
    @Override
    protected void restoreExtras(Map<String, Double> extras) {
        vintages.clear();
        for (Map.Entry<String, Double> e : extras.entrySet()) {
            String k = e.getKey();
            Double c = e.getValue();
            if (k == null || !k.startsWith(VINTAGE_KEY) || c == null || !(c >= 1) || !Double.isFinite(c)) continue;
            String[] parts = k.substring(VINTAGE_KEY.length()).split("\\.");
            if (parts.length != 2) continue;
            try {
                vintages.add(new Vintage(Integer.parseInt(parts[0]), (int) Math.min(Integer.MAX_VALUE, Math.floor(c)),
                        WellKind.valueOf(parts[1])));
            } catch (IllegalArgumentException bad) {
                // not a vintage this build reads
            }
        }
        vintages.sort(java.util.Comparator.comparingInt(Vintage::month).thenComparing(Vintage::kind));
        vintagesStamp++;
        restoreOffshore(extras);
    }

    /** The platforms and pipelines out of a save's extras (0.7.91): by their place in the list; a save from before them has none, and a key that does not read is skipped. */
    private void restoreOffshore(Map<String, Double> extras) {
        java.util.TreeMap<Integer, Platform> ps = new java.util.TreeMap<>();
        java.util.TreeMap<Integer, Pipeline> ls = new java.util.TreeMap<>();
        for (Map.Entry<String, Double> e : extras.entrySet()) {
            String k = e.getKey();
            Double v = e.getValue();
            if (k == null || v == null || !Double.isFinite(v) || !(v >= 0)) continue;
            boolean platform = k.startsWith(PLATFORM_KEY), pipe = k.startsWith(PIPELINE_KEY);
            if (!platform && !pipe) continue;
            String[] parts = k.substring((platform ? PLATFORM_KEY : PIPELINE_KEY).length()).split("\\.");
            if (parts.length != 4) continue;
            try {
                int at = Integer.parseInt(parts[0]), cell = Integer.parseInt(parts[1]), index = Integer.parseInt(parts[2]),
                        month = Integer.parseInt(parts[3]), n = (int) Math.min(Integer.MAX_VALUE, Math.floor(v));
                if (platform) ps.put(at, new Platform(cell, index, n, month));
                else ls.put(at, new Pipeline(cell, index, n, month));
            } catch (NumberFormatException bad) {
                // not a record this build reads
            }
        }
        platforms.clear();
        platforms.addAll(ps.values());
        pipelines.clear();
        pipelines.addAll(ls.values());
        offshoreStamp++;
    }

    @Override
    protected void resetExtras() {
        vintages.clear();
        vintagesStamp++;
        platforms.clear();
        pipelines.clear();
        offshoreStamp++;
    }

    @Override
    protected void redenominateExtras(double scale) {
        deepWaterBill *= scale;
        shuttleBill *= scale;
    }

    /**
     * Whether to drill another well: one a month while an owned oil site is
     * unworked and oil is left in the ground - Mining's rule, on oil
     * (spec-land 2.7). The deposit word says "deposit", which the Sectors
     * screen reads as ORE (BuildCard.wordKind()). Since 0.7.84 a land well's
     * site is a dry one (Game.sitesFor()): the sea's sites are a
     * platform's (since 0.7.91), and the land wells already on them are kept.
     *
     * THE THREE KINDS AT SEA (0.7.91, batch O10; spec-oil 2.7, 2.11): when
     * no land well is ordered, a platform well into a free slot, then a
     * field's crude pipeline where the rule says it pays, then a platform's
     * jacket on the field freeField() picks (planAtSea()).
     * When nothing at sea is ordered the land's decision stands, its words
     * and its "no land" with it (★: the sea's refusal is the Oil page's,
     * atSeaWord()).
     *
     * EACH KIND ON ITS WHOLE COST (0.7.113, batch I2b; Jerus's decisions A
     * and A13). Game.consider() asks every order to carry the interest on
     * its whole cost, whoever pays; the planner asks it first
     * (Game.carriesItsWholeCost()), so a land well that would not carry it
     * lets the sea be weighed - and a platform well that would not, the
     * pipe and the jacket - where until then a kind that earned anything
     * was ordered and stopped the walk. With nothing at sea to order the
     * land well goes to consider() as it did, which declines it in its own
     * words.
     */
    @Override
    public BusinessInvestment.Decision plan(BusinessInvestment plans, Game game) {

        // No order in flight is waited for (BA1, 2026-11-02; it was one, "already building"): each kind
        // counts its own on site below - the land wells and the platform wells committed, the jackets
        // on site in jacketCase(), the pipe held (planAtSea()).
        BusinessInvestment.Decision onLand = planOnLand(plans, game);
        if (onLand.build && carriesItsWholeCost(onLand, plans, game)) return onLand;
        BusinessInvestment.Decision atSea = planAtSea(plans, game);
        atSeaWord = atSea == null || atSea.build ? null : atSea.reason;
        return atSea != null && atSea.build ? atSea : onLand;
    }

    /** Whether the whole order's earnings carry the interest on its cost, as Game.consider() will ask it. */
    private boolean carriesItsWholeCost(BusinessInvestment.Decision d, BusinessInvestment plans, Game game) {
        return game.carriesItsWholeCost(key(), d.template, d.quantity,
                plans.order(this, plans.newUnit(d.template, 1), d.quantity).profit(),
                plans.getCostOf(d.template, d.quantity));
    }

    /** Why nothing at sea was ordered the last month the planner looked (null when it ordered, or had nothing at sea to weigh): the Oil page's line. Not saved: a screen's. */
    private String atSeaWord;

    public String atSeaWord() { return atSeaWord; }

    /** The land well's order, or why not: Mining's rule on the dry sites (until 0.7.91 the whole of plan(); WellCheck 5 reads it). */
    public BusinessInvestment.Decision planOnLand(BusinessInvestment plans, Game game) {

        String sector = key();
        LandManager land = game.getLandManager();
        int dry = land.getSites(Resource.OIL, true);
        long unworked = dry - game.landWellsCommitted();
        // ...the ground pool's (0.7.93, THE TWO OIL POOLS): a land well lifts no other.
        double reserve = land.getOilLeftOnGround();

        if (land.getOilSites() <= 0) return BusinessInvestment.Decision.no(sector, "no oil deposit to drill");
        if (unworked <= 0) {
            return BusinessInvestment.Decision.no(sector, dry < land.getOilSites()
                    ? "no oil deposit on dry ground to drill" : "no oil deposit to drill");
        }
        if (reserve <= 0)  return BusinessInvestment.Decision.no(sector, land.getOilOwnedAtSea() > 0
                ? "every oil deposit on dry ground is worked out" : "every oil deposit is worked out");

        BuildingsTemplate best = null;
        double bestScore = 0;
        Staffing staffingHold = null;
        for (BuildingsTemplate t : buildings.getTemplatesBySector(sector)) {
            // One new well as it would open (QN1, NewUnit): the crude it lifts is its own recipe's, not the fleet's mix.
            NewUnit unit = plans.newUnit(t, 1);
            if (unit.makes(Good.CRUDE) <= 0 || !isLandWell(t)) continue;
            // ...and one the city could staff (0.7.18; see Sector.staffing()).
            Staffing staffing = staffing(t, 1);
            if (!staffing.passes()) {
                staffingHold = Staffing.held(staffingHold, staffing);
                continue;
            }
            double cost = plans.getCostOf(t, 1);
            if (cost <= 0) continue;
            double score = plans.order(this, unit, 1).profit() / cost;
            if (score > bestScore) {
                bestScore = score;
                best = t;
            }
        }

        if (best == null) {
            if (staffingHold != null) {
                return BusinessInvestment.Decision.unstaffed(sector, staffingHold, staffingHold.why());
            }
            return BusinessInvestment.Decision.no(sector, "nothing worth sinking");
        }
        if (plans.plotsAvailableFor(best) < 1) {
            return BusinessInvestment.Decision.noLand(sector, plans.landReason(best));
        }
        return new BusinessInvestment.Decision(sector, best, 1,
                String.format("%d oil deposit site(s) undrilled, %,.0fk tonnes in the ground",
                        unworked, reserve / 1000), true);
    }

    /**
     * A price-taking exporter sells what it lifts and shrinks on distress -
     * while there is oil. A well over a worked-out field lifts nothing, and is
     * spare by any measure: Mining's rule, for Mining's reason. Since 0.7.93
     * each kind's pool apart (THE TWO OIL POOLS): with one pool worked out
     * and the other not, the wells over the worked-out one are the spare -
     * the land wells' part of the lift or the platforms' - and mayRetire()
     * keeps the others while they stand.
     */
    @Override
    public double[] retirementDemandAndCapacity(Game game) {
        if (game == null) return null;
        double capacity = getCapacity(Good.CRUDE);
        if (capacity <= 0) return null;
        LandManager land = game.getLandManager();
        boolean onGround = land.getOilLeftOnGround() > 0, atSea = land.getOilLeftAtSea() > 0;
        if (!onGround && !atSea) return new double[] { 0, capacity };
        double sea = getCapacityAtSea(), spare = (onGround ? 0 : capacity - sea) + (atSea ? 0 : sea);
        return spare > 0 ? new double[] { capacity - spare, capacity } : null;
    }

    /**
     * A well's part of the measure above (0.7.84): the average well's lift -
     * the template's nameplate times the wells' lift over what they would lift
     * new - so a field worked out sheds wells by the count, as it did before
     * the wells declined, not by their lift in new wells. A platform's well
     * the same (0.7.91).
     */
    @Override
    public double unitsOf(BuildingsTemplate t) {
        double each = super.unitsOf(t), asNew = newWellsCapacity();
        if (!isWell(t) || game == null || !(asNew > 0)) return each;
        return each * (getCapacity(Good.CRUDE) / asNew);
    }

    /**
     * Whether a holding may be sold back this month (0.7.91): a platform's
     * jacket and a pipeline are not plant the lift measures, so the
     * shrinking rules never pick them while they stand - they go when their
     * wells have (Game.retireWornOutWells(), THE OIL AT SEA's last
     * paragraph). Every well, as before - but since 0.7.93 a well whose pool
     * still has oil while the other kind's wells stand over a worked-out pool
     * (THE TWO OIL POOLS): those are the spare, and go first.
     */
    @Override
    public boolean mayRetire(BuildingsTemplate t) {
        if (t != null && (t.isPlatform() || t.isPipeline()) && buildings != null && buildings.getQuantity(t.getId()) > 0) return false;
        // ...and a well whose pool has oil left, while the other kind's stand over a worked-out pool (0.7.93): those go first.
        if (isWell(t) && game != null && game.getLandManager() != null) {
            LandManager land = game.getLandManager();
            boolean sea = t.isPlatformWell();
            double mine = sea ? land.getOilLeftAtSea() : land.getOilLeftOnGround();
            double theirs = sea ? land.getOilLeftOnGround() : land.getOilLeftAtSea();
            long others = sea ? landWellsStanding() : platformWellsStanding();
            if (mine > 0 && !(theirs > 0) && others > 0) return false;
        }
        return true;
    }

    /* =====================================================================
       THE OIL AT SEA (0.7.91, batch O10; docs/studies/spec-oil.md 2.7 and 2.11,
       the project's oil-and-ports-research.md 3.2 and 4.5; Jerus's answer B)

       Since 0.7.84 a land well stood only on a dry site, and a field whose
       centre is in the sea waited. The research's platform - 18,000 b/d,
       D$500M - would drain the largest shallow field near a generated city
       in nineteen months (spec-oil 2.7: 16 sites, 1.42 Mt), so the platform
       is built from the research's per-well figures (Jerus: "yes").

       THE JACKET. An Offshore Platform stands on a field the city owns whose
       centre lies in the sea no deeper than FLOATING_MAX_DEPTH_M (since DW1,
       DEEP WATER below; a fixed jacket to PLATFORM_MAX_DEPTH_M, a floating
       platform past it) (LandManager.seaFields(), World.depthAt()), with slots for its
       template's wells - min(12, the field's sea sites its other platforms
       have not slotted). The record (platforms) keeps each standing jacket's
       field by its world cell and index, the wells in its slots and the
       month it opened, read against the jackets standing like the vintages:
       a new one stands on the fixed field (or, with none, the shallowest
       floating one) with the most sea sites free, the nearest the founding
       site on a tie (freeField()), one gone is the newest. Wells are dealt to the slots oldest platform first; a well
       past every slot stands idle.

       THE WELLS. A Platform Well lifts its template's 415 t a month on the
       platform profile (THE WELLS DECLINE), in a free slot on a free sea
       site; the land wells keep the dry sites and the legacy wells standing
       on the sea's are counted against the sea's first.

       THE SHUTTLE TANKERS. Platform crude sold at home pays CRUDE's band
       freight a tonne - the lorries' freight as the boundary carries it,
       baseFreight x freightFactor x the rate (★ ashore costs what the
       boundary costs) - booked as a service bought from the world
       (Sector.bookImportedService(), "Shuttle tankers"). Crude shipped
       abroad pays none: the export price is the boundary's. The platform
       crude is its share of the month's lift, and its home part the share
       of the lift sold at home (payShuttle()).

       THE PIPELINE, counted in kilometres, a straight line from the field to
       the founding site, the template's cash a kilometre at sea and its
       "onshore" one on land. Built for a field when (shuttle freight less the
       pipe's repairs and property tax, a tonne) x its crude ashore a month x
       min(the oil left / the lift, PIPE_LIFE_MONTHS) is PIPE_PAYBACK times
       its cost, while the refiners are not losing money and the field's
       wells are on their plateau (pipelinePays()). A field whose whole pipe
       stands pays no shuttle on its crude. On land no pipe passes: the model
       has no domestic freight, so it saves nothing (the rule is written for
       both).

       THE PLANNER, after the land well: a platform well into a free slot,
       then a field's pipe that pays, then a jacket on freeField(), judged as a package with min(12, those sites) wells by
       the investors' interest test (estimatedMonthlyProfit(): the jacket's
       share of the package's earnings by cost, as a crude unit's is). Since
       0.7.113 each kind is asked that test on its whole cost before the
       planner settles on it (Game.carriesItsWholeCost(); plan()'s EACH KIND
       ON ITS WHOLE COST) - the well and the jacket earned anything until
       then, and the pipe's own rule was on its whole cost already.

       DECOMMISSIONED: a jacket holding no well and the pipelines are not the
       lift's plant (mayRetire()); once the city's oil is worked out they are
       retired at the top of the month with the worn-out wells.

       THE OFFSHORE POOL (0.7.93, batch O10b): the platform wells lift the
       city's oil under the sea, and only it (LandManager's THE TWO OIL
       POOLS) - every sea field's, the deep ones' too, a field keeping none of
       its own. So the sea's planner weighs, the pipe's months count and the
       decommissioning waits on that pool alone, and the shuttle tankers
       carry the month's crude the offshore pool gave.
       ===================================================================== */

    /** The deepest sea a fixed steel jacket stands in, in metres: 150, the fixed platform's limit (the research's 3.2; spec-oil 2.7) - since DW1 where the jacket ends and the floating platform begins (isFloating()). */
    public static final double PLATFORM_MAX_DEPTH_M = 150;

    /** A pipe's working life, in months: 480, 40 years (the research's 4.5, est.) - what the pipeline rule counts the field's months to at most. */
    public static final int PIPE_LIFE_MONTHS = 480;

    /** The pipeline rule's margin: the freight a pipe saves over the field's life must repay its cost 1.25 times (the research's 4.5; spec-oil 2.11). */
    public static final double PIPE_PAYBACK = 1.25;

    /** The shuttle tankers' name on the Oil sector's input line. */
    public static final String SHUTTLE_TANKERS = "Shuttle tankers";

    /** The extras' key a platform is saved under: platforms.<place>.<cell>.<index>.<month opened>, the wells in its slots the value. */
    public static final String PLATFORM_KEY = "platforms.";

    /** ...and a pipeline: pipelines.<place>.<cell>.<index>.<month ordered>, its kilometres the value. */
    public static final String PIPELINE_KEY = "pipelines.";

    /** A platform's jacket as it stands: its field (the world cell and index; -1 when it stands on none), the wells in its slots, and the month it opened. */
    public record Platform(int cell, int index, long wells, int month) { }

    /** A field's crude pipeline: its field, the kilometres ordered for it, and the month the first was ordered. */
    public record Pipeline(int cell, int index, long km, int month) { }

    /** The platforms as struck last, in the order they opened. */
    private final List<Platform> platforms = new ArrayList<>();

    /** The pipelines as struck last, in the order they were ordered. */
    private final List<Pipeline> pipelines = new ArrayList<>();

    /** Moves with every change to the two lists, for the reads' caches. */
    private long offshoreStamp;

    /** The field this month's planner ordered a pipe for: where the kilometres ordered this month go (pipelinesNow()); cleared at the strike. */
    private Platform pipeFor;

    /** The platforms as struck last (what the save carries). */
    public List<Platform> platforms() { return List.copyOf(platforms); }

    /** The pipelines as struck last. */
    public List<Pipeline> pipelines() { return List.copyOf(pipelines); }

    /** A fixture's platforms and pipelines, struck as given (WellCheck). */
    public void setOffshoreForTest(List<Platform> given, List<Pipeline> pipes) {
        platforms.clear();
        platforms.addAll(given);
        pipelines.clear();
        pipelines.addAll(pipes);
        offshoreStamp++;
    }

    /** The first of this sector's templates that `which` picks, or null. */
    private BuildingsTemplate templateWhere(java.util.function.Predicate<BuildingsTemplate> which) {
        if (buildings == null) return null;
        for (BuildingsTemplate t : buildings.getTemplatesBySector(key())) if (which.test(t)) return t;
        return null;
    }

    /** The Offshore Platform's jacket, the Platform Well and the Crude Pipeline: this sector's templates at sea, or null. */
    public BuildingsTemplate platformTemplate()   { return templateWhere(BuildingsTemplate::isPlatform); }
    public BuildingsTemplate platformWell()       { return templateWhere(t -> t.isPlatformWell() && t.makes(Good.CRUDE) > 0); }
    public BuildingsTemplate pipelineTemplate()   { return templateWhere(BuildingsTemplate::isPipeline); }

    private long standing(BuildingsTemplate t) { return t == null || buildings == null ? 0 : buildings.getQuantity(t.getId()); }

    private long onSite(BuildingsTemplate t) {
        BuildingsStacks s = t == null || buildings == null ? null : buildings.getStack(t);
        return s == null ? 0 : s.getUnderConstruction();
    }

    /** The jackets standing, finished. */
    public long jacketsStanding() { return standing(platformTemplate()); }

    /** The platform wells standing, finished - in a slot or not. */
    public long platformWellsStanding() { return standing(platformWell()); }

    /** A platform well's nameplate a month: its template's crude (415 t); 0 with none. */
    public double platformWellNameplate() {
        BuildingsTemplate t = platformWell();
        return t == null ? 0 : t.makes(Good.CRUDE);
    }

    /** The wells a jacket holds: its template's slots (12); 0 with none. */
    public int slotsEach() {
        BuildingsTemplate t = platformTemplate();
        return t == null ? 0 : t.platformSlots();
    }

    /** The city's founding site, {x, y} in plots: where every pipe runs to. */
    private long[] site() {
        return game == null ? new long[] { 0, 0 } : new long[] { game.getCityLand().siteX(), game.getCityLand().siteY() };
    }

    /** The oil fields the city owns in the sea no deeper than FLOATING_MAX_DEPTH_M at their centre, in LandManager.seaFields()'s order: what a platform stands on (a fixed jacket to PLATFORM_MAX_DEPTH_M, a floating platform past it; was shallowFields() until DW1). */
    public List<LandManager.SeaField> platformFields() {
        if (game == null) return List.of();
        List<LandManager.SeaField> out = new ArrayList<>();
        for (LandManager.SeaField f : platformFieldsForTest != null ? platformFieldsForTest : game.getLandManager().seaFields(Resource.OIL)) {
            if (canTakePlatform(f)) out.add(f);
        }
        return out;
    }

    /** A fixture's sea fields, read in place of the land office's (WellCheck 14, DW1: a field moved deep); null reads the ground again. Not saved. */
    private List<LandManager.SeaField> platformFieldsForTest;

    /** Hands platformFields() the fields to filter instead of LandManager.seaFields() (a fixture's deep field); null clears it. */
    public void setPlatformFieldsForTest(List<LandManager.SeaField> given) {
        platformFieldsForTest = given == null ? null : List.copyOf(given);
        offshoreStamp++;
    }

    /**
     * Whether a platform may stand on a sea field (pure): in the sea,
     * FLOATING_MAX_DEPTH_M deep or less at its centre (the sea's real depth
     * on Earth, World.depthAt()), with a site the city owns - a fixed jacket
     * to PLATFORM_MAX_DEPTH_M, a floating platform past it (isFloating(); the
     * limit was PLATFORM_MAX_DEPTH_M until DW1). Not the shallow sea:
     * World.SHALLOW is sea no deeper than 30 m, a ground class that a bridge
     * may cross, and this is the depth a platform stands in - named
     * isShallow() until ET1, when the two names would have been confused.
     */
    public static boolean canTakePlatform(LandManager.SeaField f) {
        return f != null && f.depth() > 0 && f.depth() <= FLOATING_MAX_DEPTH_M && f.sites() > 0;
    }

    /** A field's sites in the list, by its cell and index; 0 when the city owns none of it (or it is not a platform's sea field). */
    static int sitesOf(List<LandManager.SeaField> fields, int cell, int index) {
        for (LandManager.SeaField f : fields) if (f.field().cell() == cell && f.field().index() == index) return f.sites();
        return 0;
    }

    /** The field in the list by its cell and index, or null. */
    static Deposit fieldOf(List<LandManager.SeaField> fields, int cell, int index) {
        for (LandManager.SeaField f : fields) if (f.field().cell() == cell && f.field().index() == index) return f.field();
        return null;
    }

    /**
     * Each platform's slots, in the list's order (pure): min(slotsEach, its
     * field's sites less the slots of the platforms before it on the same
     * field), never under none - none for a platform on no field, or on one
     * the city no longer owns.
     */
    public static int[] slotsOf(List<Platform> ps, List<LandManager.SeaField> fields, int slotsEach) {
        int[] out = new int[ps.size()];
        Map<Long, Integer> used = new java.util.HashMap<>();
        for (int i = 0; i < ps.size(); i++) {
            Platform p = ps.get(i);
            if (p.cell() < 0) continue;
            long id = ((long) p.cell() << 32) | (p.index() & 0xffffffffL);
            int taken = used.getOrDefault(id, 0);
            int s = Math.max(0, Math.min(slotsEach, sitesOf(fields, p.cell(), p.index()) - taken));
            out[i] = s;
            used.put(id, taken + s);
        }
        return out;
    }

    /** Each field's sea sites no platform in the list has slotted, in the list of fields' order (pure). */
    public static int[] freeSites(List<Platform> ps, List<LandManager.SeaField> fields, int slotsEach) {
        int[] slots = slotsOf(ps, fields, slotsEach), free = new int[fields.size()];
        for (int f = 0; f < fields.size(); f++) {
            Deposit d = fields.get(f).field();
            int used = 0;
            for (int i = 0; i < ps.size(); i++) if (ps.get(i).cell() == d.cell() && ps.get(i).index() == d.index()) used += slots[i];
            free[f] = Math.max(0, fields.get(f).sites() - used);
        }
        return free;
    }

    /**
     * The field a new platform stands on (pure): a fixed field (isFloating() false) before a floating one, among the
     * floating the shallowest (DW1: the cheaper platform first), then the one with the most sea sites free, the nearest
     * (x, y) on a tie, then the first listed; -1 for none free. A list with no floating field picks as it always did.
     */
    public static int freeField(List<Platform> ps, List<LandManager.SeaField> fields, int slotsEach, long x, long y) {
        int[] free = freeSites(ps, fields, slotsEach);
        int best = -1;
        double bestFar = Double.MAX_VALUE;
        for (int f = 0; f < fields.size(); f++) {
            if (free[f] <= 0) continue;
            Deposit d = fields.get(f).field();
            double far = Math.hypot(d.x() - x, d.y() - y);
            if (best >= 0) {
                boolean floats = isFloating(fields.get(f).depth()), bestFloats = isFloating(fields.get(best).depth());
                if (floats != bestFloats) {
                    if (floats) continue;
                } else if (floats && fields.get(f).depth() != fields.get(best).depth()) {
                    if (fields.get(f).depth() > fields.get(best).depth()) continue;
                } else if (!(free[f] > free[best] || (free[f] == free[best] && far < bestFar))) {
                    continue;
                }
            }
            best = f;
            bestFar = far;
        }
        return best;
    }

    /**
     * The platforms read against `jackets` standing and `wells` platform
     * wells (pure): those past the jackets dropped newest first, jackets past
     * them opened in `month` on freeField() (or on none), then the wells in
     * slots dealt oldest platform first - at most every slot's.
     */
    public static List<Platform> platformView(List<Platform> kept, long jackets, long wells, int month,
                                              List<LandManager.SeaField> fields, int slotsEach, long x, long y) {
        List<Platform> ps = new ArrayList<>(kept.subList(0, (int) Math.min(kept.size(), Math.max(0, jackets))));
        while (ps.size() < jackets) {
            int f = freeField(ps, fields, slotsEach, x, y);
            Deposit d = f < 0 ? null : fields.get(f).field();
            ps.add(new Platform(d == null ? -1 : d.cell(), d == null ? -1 : d.index(), 0, month));
        }
        int[] slots = slotsOf(ps, fields, slotsEach);
        long left = Math.max(0, wells);
        List<Platform> out = new ArrayList<>(ps.size());
        for (int i = 0; i < ps.size(); i++) {
            long in = Math.min(left, slots[i]);
            left -= in;
            Platform p = ps.get(i);
            out.add(new Platform(p.cell(), p.index(), in, p.month()));
        }
        return out;
    }

    /** The platforms' cache: the month, the jackets and wells standing, the record's stamp and the fields it was read against. */
    private int pvMonth = Integer.MIN_VALUE;
    private long pvJackets = -1, pvWells = -1;
    private long pvStamp = -1;
    private Object pvFields;
    private List<Platform> pvCached = List.of();

    /** The platforms this month, read against the jackets and platform wells standing (platformView()): what the slots, the lift and the shuttle read. None with no jacket, without reading the ground. */
    public List<Platform> platformsNow() {
        long jackets = jacketsStanding();
        if (jackets <= 0 && platforms.isEmpty()) return List.of();
        int month = monthNow();
        long wells = platformWellsStanding();
        List<LandManager.SeaField> fields = platformFields();
        if (month == pvMonth && jackets == pvJackets && wells == pvWells && offshoreStamp == pvStamp && sameFields(fields)) return pvCached;
        long[] at = site();
        pvCached = List.copyOf(platformView(platforms, jackets, wells, month, fields, slotsEach(), at[0], at[1]));
        pvMonth = month;
        pvJackets = jackets;
        pvWells = wells;
        pvStamp = offshoreStamp;
        pvFields = fields;
        return pvCached;
    }

    private boolean sameFields(List<LandManager.SeaField> fields) { return fields.equals(pvFields); }

    /** The slots of the platforms standing, all of them. */
    public long slotsStanding() {
        List<Platform> ps = platformsNow();
        if (ps.isEmpty()) return 0;
        long n = 0;
        for (int s : slotsOf(ps, platformFields(), slotsEach())) n += s;
        return n;
    }

    /** The platform wells in a slot: those that lift. */
    public long platformWellsInSlots() {
        if (jacketsStanding() <= 0 && platforms.isEmpty()) return 0;
        long n = 0;
        for (Platform p : platformsNow()) n += p.wells();
        return n;
    }

    /** How many more platforms the fields the city owns could take (platformFields()): each field's sea sites no standing platform has slotted, a jacket to every slotsEach of them or part. */
    public int platformRoom() {
        int each = slotsEach();
        if (each <= 0) return 0;
        List<LandManager.SeaField> fields = platformFields();
        if (fields.isEmpty()) return 0;
        int n = 0;
        for (int free : freeSites(platformsNow(), fields, each)) n += (free + each - 1) / each;
        return n;
    }

    /** The jackets ordered and on site, not yet standing: what an order for another counts against platformRoom(). */
    public long jacketsOnSite() { return onSite(platformTemplate()); }

    /** The platform wells standing and on site: what an order for another counts against the slots. */
    public long platformWellsCommitted() {
        BuildingsTemplate t = platformWell();
        return standing(t) + onSite(t);
    }

    /** Strikes the platforms and pipelines to this month's reading (endOfMonth(): once a month, after the month's crude is paid ashore). */
    public void strikeOffshore() {
        List<Platform> ps = platformsNow();
        List<Pipeline> ls = pipelinesNow();
        if (!ps.equals(platforms) || !ls.equals(pipelines)) {
            platforms.clear();
            platforms.addAll(ps);
            pipelines.clear();
            pipelines.addAll(ls);
            offshoreStamp++;
        }
        pipeFor = null;
    }

    /* =====================================================================
       DEEP WATER (DW1, 2026-10-31; Jerus: "offshore oil platforms cant build
       on deep oceans... so uh" - his pick, "Allow deep, costlier")

       Until DW1 an Offshore Platform stood only on a sea field whose centre
       is PLATFORM_MAX_DEPTH_M deep or less, the limit of the fixed steel
       jacket, and the deep fields of the real Earth were left in the ground.
       Past it the platform is FLOATING: an FPSO, a floating production,
       storage and offloading ship, moored over the field, which reaches the
       deepest production there is (FLOATING_MAX_DEPTH_M) and offloads to
       shuttle tankers - how the game carries platform crude ashore already.

       ONE TEMPLATE, NUMBERS THAT FOLLOW THE DEPTH. No second building: the
       Offshore Platform and the Platform Well of buildings.json stand at any
       depth a field allows, and what they cost follows the depth of the field
       each would stand in - the jacket's price (platformCostFactor()), the
       wells' (wellCostFactor()) and the platform's upkeep a month
       (upkeepFactor()), each exactly 1 at PLATFORM_MAX_DEPTH_M or less, so the
       shallow game is the old one to the bit.

       THE CURVE is the US Energy Information Administration's own: the NEMS
       Oil and Gas Supply Module's Offshore Supply Submodule [W13], public
       domain, whose equations take the water depth in FEET and give 2003
       dollars. The game uses only RATIOS of them, so the dollar year and
       NEMS's later uniform multipliers cancel. The platform is eq 3-7 (fixed)
       against eq 3-10 (a floating production system, a semi-submersible or
       converted tanker); a well is the rig's well, eq 3-4 (jack-up) for the
       fixed platform against eqs 3-5 and 3-6 (semi-submersible and drillship,
       the cheaper of the two) past it - the rig equations carry the rigs' day
       rates by water depth; the upkeep is eq 3-15. The game has no drilling
       depth, so every well is priced at WELL_DRILLING_DEPTH_FT below the sea
       floor. The deepest sea is the Turritella FPSO at Shell's Stones field,
       9,560 ft, the world's water-depth record for a production facility
       (BOEM, OCS Report BOEM 2021-005, Deepwater Gulf of Mexico 2019 [W34]).

       WHAT IT COSTS IN THE GAME. A floating platform's price and its wells'
       premium over the jacket's is built as a works on the order, as a
       bridge's span is (Game.deepWater(), ET6's way): construction points owed
       on the order's site, billed with the order, in the quote and in the
       investors' reckoning (BusinessInvestment.getCostOf()), at the depth the
       next one of its kind would stand in (depthOfNext()); every unit of an
       order is priced at the first's depth. The upkeep is a service bought
       from the world's offshore fleet as the shuttle tankers are (supply
       boats, helicopters, the moorings' and risers' upkeep): a month, each
       standing floating platform pays (upkeepFactor() - 1) times the jacket's
       own running cost, booked as "Deep-water upkeep" (payDeepWaterUpkeep()).
       ===================================================================== */

    /** The deepest sea a platform stands in, in metres: 2,914, the Turritella FPSO at Shell's Stones field, 9,560 ft, the world's water-depth record for a production facility (BOEM, OCS Report BOEM 2021-005, Deepwater Gulf of Mexico 2019 [W34]). */
    public static final double FLOATING_MAX_DEPTH_M = 2914;

    /** The drilling depth below the sea floor every well is priced at, in feet: 10,000 (the game has no drilling depth; at it NEMS's development-well equation gives about the Platform Well's price at PLATFORM_MAX_DEPTH_M). */
    public static final double WELL_DRILLING_DEPTH_FT = 10_000;

    /** The metre in feet's terms: NEMS takes water depth in feet [W13]. */
    private static final double METRES_PER_FOOT = 0.3048;

    /** The Oil sector's input line for the supply boats, helicopters and moorings' upkeep of the floating platforms, bought from the world. */
    public static final String DEEP_WATER_UPKEEP = "Deep-water upkeep";

    /** Whether a platform in this sea is a floating one (pure): past PLATFORM_MAX_DEPTH_M, where the fixed jacket ends. */
    public static boolean isFloating(double depthM) { return depthM > PLATFORM_MAX_DEPTH_M; }

    /* ----- the deep wells decline faster (DW1) -----

       A platform in deep water costs more, and its wells run down faster. The
       IEA's observed post-peak decline of conventional oil fields, the source
       of the shallow platform well's [W6], is 8.5% a year for shallow offshore
       and 10.3% a year for deep and ultra-deep offshore (Table 1; "The
       Implications of Oil and Gas Field Decline Rates", 2025, CC BY 4.0); its
       footnote 2 puts shallow water under 450 m, deepwater at 450 to 1,500 m
       and ultra-deepwater below. So a platform well dealt to a platform on a
       field DEEP_DECLINE_FROM_M deep or more (declinesDeep()) keeps
       DEEP_KEEPS_A_YEAR a year past its plateau, not PLATFORM_KEEPS_A_YEAR,
       and is worn out at its own life (lifeMonths(PLATFORM, true)). The report
       gives no plateau apart by depth, so the plateau is the shallow one's.

       WELLS ARE DEALT, NOT BOUND. A well is not tied to a platform in this
       model: the platform vintages are dealt to the platforms each month,
       oldest vintages to the oldest platform, each platform its wells in
       slots (deal(); the Oil page deals them so too), so a platform well
       lifts and ages at the decline of the platform it is dealt to. With no
       platform on a deep field the lift and the retirements are read as they
       always were, to the bit (deepFlags() is null). The known approximation:
       a retirement (Game.retireWornOutWells(), wornOut(PLATFORM)) drops the
       oldest wells, which sit on the oldest platform, whichever platform's
       wells wore out, and the rest are dealt again. */

    /** Whether a platform in this sea declines at the deep rate (pure): DEEP_DECLINE_FROM_M deep or more. */
    public static boolean declinesDeep(double depthM) { return depthM >= DEEP_DECLINE_FROM_M; }

    /** Each platform's decline, in the list's order (pure): true where its field, in `fields`, declines deep; false for a platform on no field the city owns. */
    public static boolean[] deepPlatforms(List<Platform> ps, List<LandManager.SeaField> fields) {
        boolean[] out = new boolean[ps.size()];
        for (int i = 0; i < out.length; i++) out[i] = declinesDeep(depthOf(fields, ps.get(i).cell(), ps.get(i).index()));
        return out;
    }

    /** The platforms standing on a field that declines deep (declinesDeep()): what the retirements' words name the deep life for. */
    public long deepPlatformsStanding() {
        boolean[] flags = deepFlags(platformsNow());
        if (flags == null) return 0;
        long n = 0;
        for (boolean f : flags) if (f) n++;
        return n;
    }

    /** The platforms standing's decline (deepPlatforms()), or null when none declines deep: the lift and the retirements then read as they always did. */
    private boolean[] deepFlags(List<Platform> ps) {
        if (ps.isEmpty()) return null;
        boolean[] flags = deepPlatforms(ps, platformFields());
        for (boolean f : flags) if (f) return flags;
        return null;
    }

    /** The platform vintages dealt to the platforms, oldest to the oldest, each platform its wells in slots (pure); the land vintages are none of theirs. */
    public static List<List<Vintage>> deal(List<Vintage> vintages, List<Platform> platforms) {
        List<List<Vintage>> out = new ArrayList<>();
        List<long[]> left = new ArrayList<>();
        List<Vintage> sea = new ArrayList<>();
        for (Vintage v : vintages) {
            if (v.kind() != WellKind.PLATFORM) continue;
            sea.add(v);
            left.add(new long[] { v.count() });
        }
        int at = 0;
        for (Platform p : platforms) {
            List<Vintage> mine = new ArrayList<>();
            long want = Math.max(0, p.wells());
            while (want > 0 && at < sea.size()) {
                long take = Math.min(want, left.get(at)[0]);
                if (take > 0) mine.add(new Vintage(sea.get(at).month(), take, WellKind.PLATFORM));
                want -= take;
                left.get(at)[0] -= take;
                if (left.get(at)[0] == 0) at++;
            }
            out.add(mine);
        }
        return out;
    }

    private static double feet(double metres) { return metres / METRES_PER_FOOT; }

    /** A fixed platform's cost, 2003 dollars (pure): slots SLT, water depth WD feet, NEMS eq 3-7 [W13] - 2,000,000 + 9,000 SLT + 1,500 WD SLT + 40 WD^2. */
    public static double nemsFixedPlatform(int slots, double wdFt) {
        return 2_000_000 + 9_000.0 * slots + 1_500.0 * wdFt * slots + 40.0 * wdFt * wdFt;
    }

    /** A floating production system's cost, 2003 dollars (pure): a semi-submersible or converted tanker, NEMS eq 3-10 [W13] - (SLT + 20) (7,500,000 + 250 (WD - 1,000)). */
    public static double nemsFloatingSystem(int slots, double wdFt) {
        return (slots + 20) * (7_500_000 + 250.0 * (wdFt - 1_000));
    }

    /** A well drilled from a jack-up rig, 2003 dollars (pure): NEMS eq 3-4 [W13] - 2,000,000 + 5.0e-9 WD DD^3, DD the drilling depth in feet. */
    public static double nemsJackUpWell(double wdFt, double ddFt) {
        return 2_000_000 + 5.0e-9 * wdFt * ddFt * ddFt * ddFt;
    }

    /** A well drilled from a semi-submersible rig, 2003 dollars (pure): NEMS eq 3-5 [W13] - 2,500,000 + 400 WD + 200 (WD + DD) + 2.0e-5 WD DD^2. */
    public static double nemsSemiWell(double wdFt, double ddFt) {
        return 2_500_000 + 400.0 * wdFt + 200.0 * (wdFt + ddFt) + 2.0e-5 * wdFt * ddFt * ddFt;
    }

    /** A well drilled from a drillship, 2003 dollars (pure): NEMS eq 3-6 [W13] - 7,500,000 + 1.0e-5 WD DD^2. */
    public static double nemsDrillshipWell(double wdFt, double ddFt) {
        return 7_500_000 + 1.0e-5 * wdFt * ddFt * ddFt;
    }

    /** A floater's well (pure): the cheaper of the semi-submersible's and the drillship's (eqs 3-5, 3-6; they cross near 571 m, so the curve is continuous and rises). */
    public static double nemsFloaterWell(double wdFt, double ddFt) {
        return Math.min(nemsSemiWell(wdFt, ddFt), nemsDrillshipWell(wdFt, ddFt));
    }

    /** A platform's operating cost a year, 2003 dollars (pure): NEMS eq 3-15 [W13] - 1,265,000 + 135,000 SLT + 0.0588 SLT WD^2. */
    public static double nemsPlatformOpex(int slots, double wdFt) {
        return 1_265_000 + 135_000.0 * slots + 0.0588 * slots * wdFt * wdFt;
    }

    /** What a platform of `slots` slots costs in this sea against a jacket's price (pure): 1 at PLATFORM_MAX_DEPTH_M or less, else the floating production system's (eq 3-10) over the fixed platform's (eq 3-7) at PLATFORM_MAX_DEPTH_M. */
    public static double platformCostFactor(double depthM, int slots) {
        if (!isFloating(depthM)) return 1;
        return nemsFloatingSystem(slots, feet(depthM)) / nemsFixedPlatform(slots, feet(PLATFORM_MAX_DEPTH_M));
    }

    /** What a platform's well costs in this sea against a well at PLATFORM_MAX_DEPTH_M (pure): 1 at PLATFORM_MAX_DEPTH_M or less, else the floater's well (eqs 3-5, 3-6) over the jack-up's (eq 3-4) at PLATFORM_MAX_DEPTH_M, both at WELL_DRILLING_DEPTH_FT. */
    public static double wellCostFactor(double depthM) {
        if (!isFloating(depthM)) return 1;
        return nemsFloaterWell(feet(depthM), WELL_DRILLING_DEPTH_FT) / nemsJackUpWell(feet(PLATFORM_MAX_DEPTH_M), WELL_DRILLING_DEPTH_FT);
    }

    /** What a platform of `slots` slots costs to run in this sea against the jacket's (pure): 1 at PLATFORM_MAX_DEPTH_M or less, else NEMS eq 3-15 at the depth over the same at PLATFORM_MAX_DEPTH_M. */
    public static double upkeepFactor(double depthM, int slots) {
        if (!isFloating(depthM)) return 1;
        return nemsPlatformOpex(slots, feet(depthM)) / nemsPlatformOpex(slots, feet(PLATFORM_MAX_DEPTH_M));
    }

    /** A field's depth in the list, by its cell and index; 0 when the city owns none of it (or it is not a platform's sea field). */
    static double depthOf(List<LandManager.SeaField> fields, int cell, int index) {
        for (LandManager.SeaField f : fields) if (f.field().cell() == cell && f.field().index() == index) return f.depth();
        return 0;
    }

    /**
     * The depth, in metres, the next unit of an order of this template would stand in (DW1): the jacket the depth of
     * the field the next jacket stands on (freeField(), read against the jackets standing and on site as
     * platformView() reads them); a platform well the depth of the field of the standing platform whose slot the next
     * committed well fills (slots dealt oldest platform first, as the wells are). 0 for anything else, and for none
     * (no field free, no slot free).
     */
    public double depthOfNext(BuildingsTemplate t) {
        if (t == null || game == null || !(t.isPlatform() || t.isPlatformWell())) return 0;
        List<LandManager.SeaField> fields = platformFields();
        if (fields.isEmpty()) return 0;
        int each = slotsEach();
        if (t.isPlatform()) {
            long[] at = site();
            List<Platform> ps = platformView(platforms, jacketsStanding() + jacketsOnSite(), 0, monthNow(), fields, each, at[0], at[1]);
            int f = freeField(ps, fields, each, at[0], at[1]);
            return f < 0 ? 0 : fields.get(f).depth();
        }
        List<Platform> ps = platformsNow();
        int[] slots = slotsOf(ps, fields, each);
        long next = platformWellsCommitted();
        for (int i = 0; i < ps.size(); i++) {
            if (next < slots[i]) return depthOf(fields, ps.get(i).cell(), ps.get(i).index());
            next -= slots[i];
        }
        return 0;
    }

    /** How many times a jacket's price (or a well at PLATFORM_MAX_DEPTH_M) the next unit of an order of this template costs (DW1): the jacket's platformCostFactor(), the platform well's wellCostFactor(), both at depthOfNext(); 1 for anything else. */
    public double deepWaterFactor(BuildingsTemplate t) {
        if (t == null || !(t.isPlatform() || t.isPlatformWell())) return 1;
        double depth = depthOfNext(t);
        return t.isPlatform() ? platformCostFactor(depth, slotsEach()) : wellCostFactor(depth);
    }

    /** The platforms standing on a floating field (isFloating()): those whose field is deeper than PLATFORM_MAX_DEPTH_M and the city still owns. */
    public int floatingPlatforms() {
        List<Platform> ps = platformsNow();
        if (ps.isEmpty()) return 0;
        List<LandManager.SeaField> fields = platformFields();
        int n = 0;
        for (Platform p : ps) if (p.cell() >= 0 && isFloating(depthOf(fields, p.cell(), p.index()))) n++;
        return n;
    }

    /**
     * What the floating platforms standing cost a month over a jacket's running cost (DW1): for each standing platform
     * on a floating field, (upkeepFactor(its field's depth, slotsEach()) - 1) times the jacket's running cost a month
     * (BusinessInvestment.runningCostOf(): wages, power and water off its template). 0 with none, or no jacket template.
     */
    public double deepWaterUpkeepNow() {
        BuildingsTemplate jacket = platformTemplate();
        if (jacket == null || game == null) return 0;
        List<Platform> ps = platformsNow();
        if (ps.isEmpty()) return 0;
        List<LandManager.SeaField> fields = platformFields();
        double running = 0, sum = 0;
        for (Platform p : ps) {
            if (p.cell() < 0) continue;
            double depth = depthOf(fields, p.cell(), p.index());
            if (!isFloating(depth)) continue;
            if (running == 0) running = game.getBusinessInvestment().order(jacket, 1).runningCosts();
            sum += (upkeepFactor(depth, slotsEach()) - 1) * running;
        }
        return sum;
    }

    /** The month's deep-water upkeep bill (payDeepWaterUpkeep()); not saved - the statement carries the bill, as the shuttle's does. */
    private double deepWaterBill;

    public double getDeepWaterBill() { return deepWaterBill; }

    /**
     * Pays the floating platforms' upkeep for the month (endOfMonth(), after payShuttle()): deepWaterUpkeepNow(), booked
     * as a service bought from the world (Sector.bookImportedService(), DEEP_WATER_UPKEEP) - the supply boats,
     * helicopters, and the moorings' and risers' upkeep, from the world's offshore fleet as the shuttle tankers are.
     * Nothing with no floating platform.
     */
    public void payDeepWaterUpkeep() {
        deepWaterBill = 0;
        double bill = deepWaterUpkeepNow();
        if (!(bill > 0)) return;
        deepWaterBill = bill;
        bookImportedService(DEEP_WATER_UPKEEP, bill);
    }

    /* ----- the pipelines ----- */

    /** A field's pipe, in whole kilometres: the straight line from its centre to (x, y), rounded up - at least one. */
    public static int lengthKm(Deposit field, long x, long y) {
        double km = Math.hypot(field.x() - x, field.y() - y) * World.PLOT_M / 1000;
        return (int) Math.max(1, Math.ceil(km));
    }

    /** The kilometres of pipe standing, finished. */
    public long pipeKmStanding() { return standing(pipelineTemplate()); }

    /** ...and standing and on site: what the records hold. */
    public long pipeKmCommitted() {
        BuildingsTemplate t = pipelineTemplate();
        return standing(t) + onSite(t);
    }

    /**
     * The pipelines read against `km` kilometres committed (pure): those past
     * them taken from the newest record; kilometres past the records go to
     * `wanted`'s field (this month's order), else to the first platform field
     * in `ps` with no pipe, else to the last record, else to none, opened in
     * `month`.
     */
    public static List<Pipeline> pipelineView(List<Pipeline> kept, long km, Platform wanted, List<Platform> ps, int month) {
        List<Pipeline> out = new ArrayList<>(kept);
        long held = 0;
        for (Pipeline p : out) held += p.km();
        long drop = Math.max(0, held - Math.max(0, km));
        for (int i = out.size() - 1; i >= 0 && drop > 0; i--) {
            Pipeline p = out.get(i);
            long gone = Math.min(drop, p.km());
            drop -= gone;
            if (p.km() > gone) out.set(i, new Pipeline(p.cell(), p.index(), p.km() - gone, p.month()));
            else out.remove(i);
        }
        long added = Math.max(0, km - held);
        if (added <= 0) return out;
        int cell = -1, index = -1;
        if (wanted != null) {
            cell = wanted.cell();
            index = wanted.index();
        } else {
            for (Platform p : ps) {
                if (p.cell() < 0) continue;
                boolean piped = false;
                for (Pipeline l : out) piped |= l.cell() == p.cell() && l.index() == p.index();
                if (!piped) { cell = p.cell(); index = p.index(); break; }
            }
            if (cell < 0 && !out.isEmpty()) {
                Pipeline last = out.get(out.size() - 1);
                cell = last.cell();
                index = last.index();
            }
        }
        for (int i = 0; i < out.size(); i++) {
            Pipeline p = out.get(i);
            if (p.cell() == cell && p.index() == index) {
                out.set(i, new Pipeline(cell, index, p.km() + added, p.month()));
                return out;
            }
        }
        out.add(new Pipeline(cell, index, added, month));
        return out;
    }

    /** The pipelines this month, read against the kilometres committed (pipelineView()). None with no pipe, without reading anything else. */
    public List<Pipeline> pipelinesNow() {
        long km = pipeKmCommitted();
        if (km <= 0 && pipelines.isEmpty()) return List.of();
        return pipelineView(pipelines, km, pipeFor, platformsNow(), monthNow());
    }

    /**
     * The fields whose whole pipe stands (pure): the kilometres standing dealt
     * to the records oldest first, each field's pipe whole when its
     * kilometres reach its length (lengthKm()). Keyed cell << 32 | index.
     */
    public static java.util.Set<Long> pipedFields(List<Pipeline> ls, long kmStanding, List<LandManager.SeaField> fields, long x, long y) {
        java.util.Set<Long> out = new java.util.HashSet<>();
        long left = Math.max(0, kmStanding);
        for (Pipeline p : ls) {
            long in = Math.min(left, p.km());
            left -= in;
            Deposit d = p.cell() < 0 ? null : fieldOf(fields, p.cell(), p.index());
            if (d != null && in >= lengthKm(d, x, y)) out.add(((long) p.cell() << 32) | (p.index() & 0xffffffffL));
        }
        return out;
    }

    /** The share of the platform wells in slots whose field's whole pipe stands: the share of the crude at sea the shuttle tankers do not carry. */
    public double pipedShare() {
        long inSlots = platformWellsInSlots();
        if (inSlots <= 0 || pipeKmStanding() <= 0) return 0;
        long[] at = site();
        java.util.Set<Long> piped = pipedFields(pipelinesNow(), pipeKmStanding(), platformFields(), at[0], at[1]);
        long n = 0;
        for (Platform p : platformsNow()) if (piped.contains(((long) p.cell() << 32) | (p.index() & 0xffffffffL))) n += p.wells();
        return n / (double) inSlots;
    }

    /* ----- the shuttle tankers ----- */

    /** What a tonne of crude costs to bring ashore by shuttle tanker this month: CRUDE's band freight, baseFreight x freightFactor x the rate (spec-oil 2.7). */
    public double shuttleFreightPerTonne() {
        GoodsMarket m = markets == null ? null : markets.get(Good.CRUDE);
        return m == null ? 0 : Good.CRUDE.baseFreight() * m.getFreightFactor() * m.getExchangeRate();
    }

    /** The month's shuttle tankers: tonnes brought ashore and what they cost (payShuttle()); not saved - the statement carries the bill. */
    private double shuttleTonnes, shuttleBill;

    public double getShuttleTonnes() { return shuttleTonnes; }
    public double getShuttleBill()   { return shuttleBill; }

    /**
     * Pays the shuttle tankers for the month's crude brought ashore
     * (endOfMonth(), after the crude's market cleared): the sea's share of
     * what was sold at home - since 0.7.93 the offshore pool's part of the
     * month's lift (getLiftedAtSea() over the two pools' lifts), until then
     * the platforms' part of the nameplate - less the share a whole pipe
     * carries, at shuttleFreightPerTonne(), booked as a service bought from
     * the world. Nothing with no platform crude, or none sold at home.
     */
    public void payShuttle() {
        shuttleTonnes = shuttleBill = 0;
        double sea = liftedAtSea, all = liftedOnGround + liftedAtSea;
        if (!(sea > 0) || !(all > 0)) return;
        Output o = output(Good.CRUDE);
        double home = Math.max(0, Math.min(o.soldLocal, o.produced));
        if (!(home > 0)) return;
        double tonnes = home * (sea / all) * (1 - pipedShare());
        double bill = tonnes * shuttleFreightPerTonne();
        if (!(bill > 0)) return;
        shuttleTonnes = tonnes;
        shuttleBill = bill;
        bookImportedService(SHUTTLE_TANKERS, bill);
    }

    /** Last month's share of the wells' crude sold at home, by its money at home and abroad (the statement's): 0 with none sold. */
    public double homeShareLastMonth() {
        Sector.Split s = statement() == null ? null : statement().sold.get(Good.CRUDE);
        if (s == null || !(s.total() > 0)) return 0;
        return s.atHome / s.total();
    }

    /* ----- the pipeline rule ----- */

    /**
     * The pipeline rule (pure; spec-oil 2.11): (the freight a tonne the pipe
     * saves less its repairs and property tax a tonne) x the tonnes a month
     * it carries x min(the months the oil lasts, PIPE_LIFE_MONTHS) is at
     * least PIPE_PAYBACK times its cost.
     */
    public static boolean pipelinePays(double freightPerTonne, double standingPerMonth, double tonnesPerMonth,
                                       double monthsLeft, double cost) {
        if (!(tonnesPerMonth > 0) || !(cost > 0)) return false;
        double months = Math.min(Double.isFinite(monthsLeft) ? Math.max(0, monthsLeft) : PIPE_LIFE_MONTHS, PIPE_LIFE_MONTHS);
        return (freightPerTonne - standingPerMonth / tonnesPerMonth) * tonnesPerMonth * months >= cost * PIPE_PAYBACK;
    }

    /**
     * A field's pipe weighed (spec-oil 2.11): its kilometres still to order,
     * their cost, the freight a tonne it saves (the shuttle's at sea; none on
     * land), its repairs and tax a month, the tonnes a month it would carry
     * (the field's wells' share of the lift at sea, at last month's share
     * sold at home), the months the city's oil lasts at the lift - since
     * 0.7.93 the offshore pool at the platforms' lift - and the two provisos
     * - the refiners not losing money, the field's first platform on its
     * plateau.
     */
    public record PipeCase(Deposit field, long km, double cost, double freight, double standing, double tonnes,
                           double months, boolean refinersPay, boolean onPlateau, boolean pays) { }

    /** ...for a field the city owns a platform on; null with no pipeline template, or the field's whole pipe ordered. */
    public PipeCase pipeCase(LandManager.SeaField f, BusinessInvestment plans) {
        BuildingsTemplate pipe = pipelineTemplate();
        if (pipe == null || game == null || plans == null) return null;
        long[] at = site();
        Deposit d = f.field();
        long ordered = 0;
        for (Pipeline p : pipelinesNow()) if (p.cell() == d.cell() && p.index() == d.index()) ordered += p.km();
        long km = lengthKm(d, at[0], at[1]) - ordered;
        if (km <= 0) return null;
        boolean atSea = f.depth() > 0;
        double scale = atSea || !(pipe.getCashCost() > 0) ? 1 : pipe.onshoreCashPerKm() / pipe.getCashCost();
        double cost = plans.getCostOf(pipe, km) * scale;
        double standing = plans.standingCostOf(this, pipe) * km * scale;
        double freight = atSea ? shuttleFreightPerTonne() : 0;
        long wells = 0;
        int first = Integer.MAX_VALUE;
        for (Platform p : platformsNow()) {
            if (p.cell() != d.cell() || p.index() != d.index()) continue;
            wells += p.wells();
            first = Math.min(first, p.month());
        }
        long inSlots = platformWellsInSlots();
        double tonnes = inSlots > 0 ? getCapacityAtSea() * wells / inSlots * homeShareLastMonth() : 0;
        double lift = getCapacityAtSea(), left = game.getLandManager().getOilLeftAtSea();
        double months = lift > 0 ? left / lift : PIPE_LIFE_MONTHS;
        boolean refiners = plans.getLossMonths(Sectors.REFINING) == 0;
        boolean plateau = first != Integer.MAX_VALUE && monthNow() - first < PLATFORM_PLATEAU_MONTHS;
        boolean pays = refiners && plateau && pipelinePays(freight, standing, tonnes, months, cost);
        return new PipeCase(d, km, cost, freight, standing, tonnes, months, refiners, plateau, pays);
    }

    /** The field whose pipe pays best, by its life's saving over its cost; null for none. */
    public PipeCase bestPipe(BusinessInvestment plans) {
        PipeCase best = null;
        double bestRatio = 0;
        for (LandManager.SeaField f : platformFields()) {
            boolean platformed = false;
            for (Platform p : platformsNow()) platformed |= p.cell() == f.field().cell() && p.index() == f.field().index();
            if (!platformed) continue;
            PipeCase c = pipeCase(f, plans);
            if (c == null || !c.pays()) continue;
            double ratio = (c.freight() * c.tonnes() - c.standing()) * Math.min(c.months(), PIPE_LIFE_MONTHS) / c.cost();
            if (best == null || ratio > bestRatio) {
                best = c;
                bestRatio = ratio;
            }
        }
        return best;
    }

    /* ----- the planner's three kinds at sea ----- */

    /** A platform's jacket weighed with its wells (spec-oil 2.7): its field, the wells it is judged with, the package's earnings a month and its cost. */
    public record JacketCase(LandManager.SeaField field, int wells, double earns, double cost) { }

    /**
     * ...on freeField(), read against the jackets standing AND on site (BA1, 2026-11-02): min(slotsEach, its free sea
     * sites) wells at a platform well's earnings, less the jacket's running (times upkeepFactor() at the field's depth,
     * DW1) and standing costs; null with no field free or no templates. It read the jackets standing only while a
     * sector could have one order on site, and with no cap on orders the platform after the one on site would have
     * been judged on the same field and the same free sites, month after month, until the first opened (depthOfNext()
     * reads the same two counts). Its cost is the jacket's and the n wells' priced at that field's depth (BusinessInvestment.getCostOfAt():
     * the deep-water premium of a floating platform, DW1), not at the slot the next standing well fills.
     */
    public JacketCase jacketCase(BusinessInvestment plans) {
        BuildingsTemplate jacket = platformTemplate(), well = platformWell();
        if (jacket == null || well == null || plans == null || game == null) return null;
        List<LandManager.SeaField> fields = platformFields();
        if (fields.isEmpty()) return null;
        long[] at = site();
        // The jackets standing and on site, none of their wells (the slots and the free sites do not read them): as depthOfNext().
        List<Platform> ps = platformView(platforms, jacketsStanding() + jacketsOnSite(), 0, monthNow(), fields, slotsEach(), at[0], at[1]);
        int f = freeField(ps, fields, slotsEach(), at[0], at[1]);
        if (f < 0) return null;
        int n = Math.min(slotsEach(), freeSites(ps, fields, slotsEach())[f]);
        double depth = fields.get(f).depth();
        double earns = plans.order(this, plans.newUnit(well, n), n).profit()
                - plans.order(jacket, 1).runningCosts() * upkeepFactor(depth, slotsEach())
                - plans.standingCostOf(this, jacket);
        double cost = plans.getCostOfAt(jacket, 1, platformCostFactor(depth, slotsEach())) + plans.getCostOfAt(well, n, wellCostFactor(depth));
        return new JacketCase(fields.get(f), n, earns, cost);
    }

    /** The platform crude's shuttle freight a month on one more well's crude sold at home: its nameplate at the plants' rate, as much of it as the house forecast leaves room for at home (BusinessInvestment.estimatedMakerProfit()'s split), at the shuttle's freight, less a whole pipe's share. For one new building already resolved (QN1): its own crude. */
    private double shuttleOnOneMore(NewUnit well, BusinessInvestment plans) {
        GoodsMarket m = markets == null ? null : markets.get(Good.CRUDE);
        if (m == null) return 0;
        double units = well.makes(Good.CRUDE);
        double room = Math.max(0, plans.forecast(this, m) - getCapacity(Good.CRUDE) - getPipeline(Good.CRUDE));
        double atHome = Math.min(units, room);
        return atHome * shuttleFreightPerTonne() * (1 - pipedShare()) * plannedRate(well);
    }

    /**
     * What one more building of the wells' would clear a month (0.7.91): a
     * platform well the house's maker estimate less the shuttle tankers on
     * its crude sold at home; a jacket its share by cost of its package's
     * (jacketCase()), so the investors' interest test on the jacket's own
     * cost is the package's on its; a kilometre of pipe its share of this
     * month's pipe's saving less its repairs and tax. A land well as ever.
     * ...for one new building already resolved (QN1; NewUnit): a platform well's own makes and crude; the jacket's and the pipe's cases are of their templates.
     */
    @Override
    protected double openingProfit(NewUnit u, BusinessInvestment plans, BusinessInvestment.OpeningOrder order) {
        long n = order.count();
        BuildingsTemplate t = u == null ? null : u.template();
        if (t == null || plans == null || !t.standsAtSea()) return super.openingProfit(u, plans, order);
        if (t.isPlatformWell()) return super.openingProfit(u, plans, order) - n * shuttleOnOneMore(u, plans);
        if (t.isPlatform()) {
            JacketCase c = jacketCase(plans);
            if (c == null || !(c.cost() > 0)) return super.openingProfit(u, plans, order);
            return c.earns() * plans.getCostOfAt(t, n, platformCostFactor(c.field().depth(), slotsEach())) / c.cost();
        }
        PipeCase c = pipeFor != null ? pipeCaseOf(pipeFor, plans) : bestPipe(plans);
        if (c == null || c.km() <= 0) return super.openingProfit(u, plans, order);
        return (c.freight() * c.tonnes() - c.standing()) * Math.min(n, c.km()) / c.km();
    }

    /** The pipe case of the field a record names, or null when the city holds it no longer. */
    private PipeCase pipeCaseOf(Platform at, BusinessInvestment plans) {
        for (LandManager.SeaField f : platformFields()) {
            if (f.field().cell() == at.cell() && f.field().index() == at.index()) return pipeCase(f, plans);
        }
        return null;
    }

    /** The order at sea, or null when there is nothing at sea to weigh (THE OIL AT SEA, the planner). */
    private BusinessInvestment.Decision planAtSea(BusinessInvestment plans, Game game) {
        String sector = key();
        LandManager land = game.getLandManager();
        // ...the offshore pool's (0.7.93, THE TWO OIL POOLS): all a platform lifts.
        double reserve = land.getOilLeftAtSea();
        if (!(reserve > 0) || (land.getSites(Resource.OIL, false) <= 0 && jacketsStanding() <= 0)) return null;

        // 1. A platform well into a free slot - one that carries the interest on its whole cost (0.7.113; it earned anything until then).
        BuildingsTemplate well = platformWell();
        long free = well == null ? 0 : game.sitesFor(well) - platformWellsCommitted();
        BusinessInvestment.Decision held = null;
        if (free > 0) {
            Staffing staffing = staffing(well, 1);
            double cost = plans.getCostOf(well, 1), earns = plans.order(this, well, 1).profit();
            if (!staffing.passes()) {
                held = BusinessInvestment.Decision.unstaffed(sector, staffing, staffing.why(well.getName()));
            } else if (cost > 0 && game.carriesItsWholeCost(sector, well, 1, earns, cost)) {
                return new BusinessInvestment.Decision(sector, well, 1,
                        String.format("%d platform slot(s) free at sea, %,.0fk tonnes under the sea", free, reserve / 1000), true);
            } else if (cost > 0 && earns > 0) {
                held = BusinessInvestment.Decision.no(sector, "a " + well.getName() + " would not carry the interest on its whole cost");
            }
        }

        // 2. A field's pipe, where it pays - ONE PIPE ON SITE AT A TIME (BA1, 2026-11-02). That is Oil's own rule,
        // a physical one as the refiners' crude units' count is, and not the cap on orders that went: pipeFor is one
        // field, and the kilometres ordered this month are dealt to it (pipelineView()) until the strike writes them to
        // the records, so a second pipe ordered with the first on site would be dealt to whichever field pipeFor named
        // last. The pipe is held while one is on site; the jacket below is weighed all the same, and the field the
        // pipe is held for is not ordered twice (pipeCase() takes the kilometres committed off its length).
        PipeCase pipe = onSite(pipelineTemplate()) > 0 ? null : bestPipe(plans);
        BuildingsTemplate pipeT = pipelineTemplate();
        if (pipe != null && pipeT != null) {
            pipeFor = new Platform(pipe.field().cell(), pipe.field().index(), 0, monthNow());
            return new BusinessInvestment.Decision(sector, pipeT, pipe.km(),
                    String.format("a %d km pipe ashore saves the shuttle tankers' freight on %,.0f t a month", pipe.km(), pipe.tonnes()), true);
        }

        // 3. A platform on freeField() (fixed before floating, DW1), judged with its wells - on the package's whole cost (0.7.113), at that field's depth.
        BuildingsTemplate jacket = platformTemplate();
        JacketCase c = jacketCase(plans);
        if (jacket != null && c != null && game.hasDepositFor(jacket, 1)) {
            Staffing staffing = staffing(jacket, 1);
            if (!staffing.passes()) return BusinessInvestment.Decision.unstaffed(sector, staffing, staffing.why(jacket.getName()));
            if (game.carriesItsWholeCost(sector, jacket, 1, c.earns(), c.cost())) {
                return new BusinessInvestment.Decision(sector, jacket, 1,
                        String.format("a sea field with %d site(s) free, %.0f m deep: a %splatform and %d well(s)",
                                c.field().sites(), c.field().depth(), isFloating(c.field().depth()) ? "floating " : "", c.wells()), true);
            }
            return BusinessInvestment.Decision.no(sector, c.earns() > 0
                    ? "a platform and its wells would not carry the interest on their whole cost"
                    : "a platform and its wells would not pay");
        }
        return held;
    }

    @Override
    public List<Line> ownLines(Game game) {
        List<Line> lines = new java.util.ArrayList<>();
        if (game == null) return lines;
        Formats f = Formats.INSTANCE;
        LandManager land = game.getLandManager();
        int dry = land.getSites(Resource.OIL, true);
        lines.add(Line.head("What is under the ground"));
        long landWells = game.landWellsCommitted();
        lines.add(Line.of("Oil sites owned", f.count(land.getOilSites())));
        lines.add(Line.of("On dry ground", f.count(dry)));
        lines.add(Line.of("Being worked", f.count(landWells),
                landWells < dry ? Line.Tone.WARN : Line.Tone.GOOD));
        // ...the ground pool, the land wells' (0.7.93); the offshore pool is the At sea lines'.
        lines.add(Line.of("Crude in the ground", f.count(land.getOilLeftOnGround()) + " t"));
        double asNew = newWellsCapacity();
        if (asNew > 0) {
            lines.add(Line.of("Lifting a month", f.count(getCapacity(Good.CRUDE)) + " t, "
                    + Math.round(getCapacity(Good.CRUDE) / asNew * 100) + "% of new"));
        }
        if (landWells < dry && land.getOilLeftOnGround() > 0) {
            lines.add(Line.note("There is oil under this city that no well is lifting."));
        }
        List<LandManager.SeaField> shallow = platformFields();
        if (dry < land.getOilSites()) {
            lines.add(Line.note(shallow.isEmpty() ? "A land well stands only on dry ground, not on the sites at sea."
                    : "A land well stands only on dry ground; the sites at sea take a platform's wells."));
        }
        // The oil at sea (0.7.91): only where the city owns a sea field a platform stands in or stands a platform - or, since 0.7.93,
        // owns oil under the sea, the offshore pool.
        double underSea = land.getOilOwnedAtSea() > 0 ? land.getOilLeftAtSea() : -1;
        if (shallow.isEmpty() && jacketsStanding() <= 0 && pipeKmStanding() <= 0 && underSea < 0) return lines;
        int sites = 0;
        for (LandManager.SeaField s : shallow) sites += s.sites();
        lines.add(Line.head("At sea"));
        lines.add(Line.of("Sea sites a platform takes", f.count(sites)));
        lines.add(Line.of("Crude under the sea", f.count(Math.max(0, underSea)) + " t"));
        lines.add(Line.of("Platforms", f.count(jacketsStanding()) + ", " + f.count(slotsStanding()) + " slots"));
        if (floatingPlatforms() > 0) lines.add(Line.of("Floating platforms", f.count(floatingPlatforms())));
        lines.add(Line.of("Platform wells", f.count(platformWellsInSlots()) + " in slots",
                platformWellsInSlots() < slotsStanding() ? Line.Tone.WARN : Line.Tone.GOOD));
        if (platformWellsInSlots() > 0) lines.add(Line.of("Lifting at sea a month", f.count(getCapacityAtSea()) + " t"));
        Double shuttle = statement() == null ? null : statement().otherInputs.get(SHUTTLE_TANKERS);
        lines.add(Line.of("Shuttle tankers last month", f.sum(shuttle == null ? 0 : shuttle)));
        if (floatingPlatforms() > 0) {
            Double upkeep = statement() == null ? null : statement().otherInputs.get(DEEP_WATER_UPKEEP);
            lines.add(Line.of("Deep-water upkeep last month", f.sum(upkeep == null ? 0 : upkeep)));
        }
        if (pipeKmStanding() > 0) {
            long[] at = site();
            int whole = pipedFields(pipelinesNow(), pipeKmStanding(), shallow, at[0], at[1]).size();
            lines.add(Line.of("Pipelines", f.count(pipeKmStanding()) + " km, " + f.count(whole) + " whole"));
        }
        if (atSeaWord != null) lines.add(Line.note("At sea: " + atSeaWord + "."));
        return lines;
    }
}
