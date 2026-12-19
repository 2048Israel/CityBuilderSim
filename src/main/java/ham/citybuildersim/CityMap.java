package ham.citybuildersim;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.DataInputStream;
import java.io.DataOutputStream;
import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.IntBuffer;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.function.Function;
import java.util.zip.Deflater;
import java.util.zip.DeflaterOutputStream;
import java.util.zip.InflaterInputStream;

/**
 * The city map's data: the city's buildings counted by type in each 7.68 km district of its land, placed month by month so nothing placed ever moves, each district's street plan kept for the painter with what it cannot hold carried to the next, the city's highways and railway laid on corridors across it, one drawn building for each the model has, summed up a pyramid, each built district's picture drawn with its plan for the far view (0.7.128), and written beside the save as a sidecar - what the tile painter paints the city from.
 *
 * WHY THIS EXISTS (0.7.60, batch J3; the project's spec-land.md 2.5). The
 * model counts buildings by type and nothing else: a city of ten billion has
 * 279 million of them and no places. Jerus's mockup placed every building on
 * a 30 m plot as it grew; stored that way a 10B city is gigabytes. So the map
 * keeps counts by type in districts of 256 x 256 plots - 29,929 of them at
 * 10B, 10.8 MB - and paints a tile from its district's counts when the screen
 * needs it (TilePainter), so its cost follows the screen, never the
 * population. NOTHING IN THE MODEL READS IT.
 *
 * A DISTRICT holds its free plots - owned and buildable (World.buildable(),
 * since ET2: dry, flat or foothill), a resource's sites among
 * them (a mine or well takes its own site's; the painter builds on a site
 * last) - counted plot by plot on each of its tiles since 0.7.64 (32 x 32
 * samples before), recounted in every district a purchase touches; the
 * ground its buildings use (a type's land / 9,687.5 sq ft a plot) and the
 * whole plots they are drawn on (BuildingVisual.cells(), roads by their own
 * plots); its owned sites of each SITED resource's types of field (iron's
 * and oil's until 0.8.0: SLOTS); and its count of every type.
 *
 * EACH MONTH, ONCE CONSTRUCTION COMPLETES (reconcile(), star 12): each type's
 * change is placed - new buildings into the first district with room for
 * their whole plots,
 * districts tried nearest the founding site first, but farms, utilities,
 * mines and wells, the railway and the car plants farthest first; removals in
 * reverse - and nothing placed ever moves. Running totals and a cursor each
 * way keep a month's work to the districts it changes: measured 0.76 ms a
 * month at 10B in the design. Mines and wells are the exception the design
 * names: they stand on their resource's sites, the first in acquisition order
 * (the centre, then each purchase) not worked out, so they go to the
 * districts holding those sites - since 0.8.0 every works on a SITED
 * resource, by the type of its field and on as many sites as it takes
 * (THE WORKS ON THEIR SITES BY TYPE).
 *
 * CANONICALLY (canonical()), for a save with no sidecar, a lost one or one
 * that does not match: each type in proportion in every district, inner
 * first, the remainders by largest remainder - exact. The picture shifts
 * once.
 *
 * THE DRAWN PLANS (0.7.88, batch RD2; the deal of 0.7.64 to 0.7.87 before
 * them, which dealt a district's buildings and road plots onto its tiles
 * for each to grow its own roads): each district is painted from its
 * street plan (DistrictPlan) - its streets with the model's road as their
 * surface, a box for every building - kept for the last PLANS_KEPT districts
 * asked and made away from the screen's thread; what a district's plan
 * cannot hold goes to the next district in the map's order, and what none
 * can is packed at the city's edge, beside a street since MF1 (R7). A city is drawn
 * as what it has, not more, not less (Jerus, 2026-10-07). Since 0.7.89 the
 * order is cut into bands of CHAIN_BAND districts (THE CHAIN'S BANDS), so a
 * screen at the edge of a city of ten billion plans one band, not the city;
 * a city of CHAIN_BAND districts or fewer is one band, drawn as before. Since
 * MB1 the bands are cut of the chain's own order (chainOrder()), by the rank of
 * a district's first purchase, not of the map's order, so a district bought
 * nearer the site than some on the map joins the last band and moves no other.
 * Since 0.8.14 (batch CL3) a district's plan places its buildings in the
 * order its LOG has them (THE SIDECAR, below; DistrictPlan's THE ORDER OF
 * ARRIVAL), since 0.8.16 (batch FX6) on its ground as the city bought it
 * (DistrictPlan's THE GROUND BOUGHT), so what is placed never moves; and a
 * district is full at PLAN_FILL of its owned plots.
 *
 * THE RUNS (0.7.89, batch RD3; spec-roads-and-ports.md 2.7, 2.8): the
 * city's Elevated Highways and railway are laid city-wide, month by month,
 * on corridors from the founding site's lines (CityRuns) - never moved, the
 * newest end taken first - and each district's plan is drawn round them.
 * Since 0.8.24 (batch FX7, THE RUNS DATED) each district keeps a journal of
 * what the runs laid on its plots month by month, which its plan is handed.
 *
 * THE PYRAMID sums ten classes, used plots and owned plots two by two up to
 * one node, built when the map is, each district's ancestors updated as it
 * changes: batch J4's for the far view, which since 0.7.128 draws from the
 * district pictures instead (MapCheck holds the pyramid's sums).
 *
 * THE DISTRICT PICTURES (0.7.128, batch MM1; docs/studies/spec-globe.md
 * 8.2): each built district's 32 x 32 picture (DistrictPicture), drawn by
 * its plan's job and kept by a stamp of the plots it is drawn from, so a
 * month redraws only the districts whose plots it moved - what the far
 * nodes draw from (MapTiles.nodePixels()), the minimap's too (0.7.134).
 * Never saved: drawn again from the plans after a load.
 *
 * THE SIDECAR (slot-NN-map.bin, writeSidecar()/readSidecar()): one record a
 * district, deflated, its header the magic, the format, the world's seed (on
 * the real Earth since 0.7.121 its whole key folded, worldId()), the
 * month, a stamp of the content (also the save's mapStamp), the land it was
 * drawn on and the type count. A map saved and read back writes the same
 * bytes. Since FORMAT 9 (batch CL3) it carries each district's LOG after the
 * rest: the changes to its counts month by month, a record {month, type,
 * change} for each type a month moved, kept in the order they came so its plan
 * can place its buildings in that order and leave them where they stood. A
 * flow cannot be got back from the counts a month ended in, so it is saved;
 * a log that does not add up to the district's counts makes the sidecar
 * unread (the map is drawn again canonically). Unsupported sidecar formats
 * are refused and the map is rebuilt from the counts at the save's month.
 *
 * ON THE BLOCK GRID SINCE 0.7.67 (batch M3; the project's spec-grid.md 2.4).
 * The land's ownership reads are the grid's: whether a district or a tile is
 * owned is LandGrid.cover() at its level (8 or 5), a tile's plots are the
 * grid's leaves under it (tileFlags()), the land's reach is its owned
 * bounding box, a field's or a site's holding is the one owning its plot
 * (CityLand.siteHolding()), and a purchase recounts exactly the districts
 * under its rectangle. The sidecar's land stamp is the holdings' count and a
 * hash of their rectangles (CityLand.stamp()). FORMAT 16 carries the counts,
 * resource slots, runs, shore, gateway, arrival logs and dated ground histories.
 * Older sidecars are rebuilt canonically.
 *
 * AT SEA AND ON THE SHORE (0.7.97, batch O13; docs/studies/spec-oil.md 2.12,
 * spec-roads-and-ports.md 2.8 and 4): THE CAMPUS deals the refinery's units
 * to the district holding the most of them, THE SHORE lays the city's
 * terminals and tank farms at the water city-wide (CityShore), THE OIL AT
 * SEA draws the platforms and pipes the game hands it, and THE SEA ROUTES
 * finds each terminal's way out to the world (SeaRoutes) for the boats.
 * THE TRAINS' ROUTES (0.8.2, batch FR1; spec-freight 4.4) lay the trains'
 * way from the railway's world line onto each yard's sidings, and THE
 * TRUCKS' ROUTES (0.8.8, batch FR5; spec-freight 4.7) the trucks' along the
 * highways to their ramps and along each district's access roads to a gate.
 *
 * THE MATERIALS (0.8.0, batch I14; spec-materials 5's I14 row): THE WORKS
 * ON THEIR SITES BY TYPE stands every mine, quarry and leach plant on its
 * resource's sites of its type, a works on as many as it takes; EVERY
 * INDUSTRY'S CAMPUS gathers each processing industry's works as THE CAMPUS
 * does the refinery's; and ZONES BY DISTRICT picks the districts a zone's
 * tint covers.
 */
public final class CityMap {

    /* =====================================================================
       THE GEOMETRY
       ===================================================================== */

    /** Plots on a district's side: World.DISTRICT, 256 (7.68 km). */
    public static final int DISTRICT = World.DISTRICT;

    /**
     * The plots a journal record's plot field may number while the record stays a positive int: 1 << 23, an int's 31 value bits
     * less the 8 of a run record's kinds (`plot << 8 | before << 4 | after`, jRec and the plan's fixedLog), the tightest of the
     * journals' packings (a site record's `plot << 4` and a wall record's `plot << 1` are looser).
     */
    static final int RECORD_PLOTS = 1 << (Integer.SIZE - 1 - 8);

    /**
     * The longest side a district may have while the map's journals keep a plot in an int: 2,895 plots, worked out from the plan's
     * frame, not the district: fixedLogInto() packs the frame's plots, DISTRICT + 1 a side (DistrictPlan.FRAME), into run records
     * and drops a negative one, so the frame's last plot, (DISTRICT + 1)^2 - 1, must be below RECORD_PLOTS.
     * WHY (DM2-C): the site history's rectangle codec (MapSiteHistory) matched a row's spans by a key packing the column and the
     * width less one in 8 bits each, right for this DISTRICT of 256 and wrong past it, where a span 257 plots wide takes the next
     * column's key and two spans are written as one rectangle. The key is laid out from DISTRICT now and the codec's bounds are
     * DISTRICT's; past this side the class fails as it loads, rather than write records that wrap. REV-FB8-1: first set from the
     * district's own plots (2,896), where the frame's south-east plot packs negative and its dated change is silently dropped.
     */
    static final int DISTRICT_MOST = (int) Math.sqrt(RECORD_PLOTS) - 1;

    static {
        if (DISTRICT < 1 || DISTRICT > DISTRICT_MOST) throw new IllegalStateException("CityMap.DISTRICT " + DISTRICT + " is past DISTRICT_MOST");
    }

    /** Tiles on a district's side: 8. */
    public static final int TILES_A_SIDE = DISTRICT / World.TILE;

    /** Tiles in a district: 64. */
    public static final int TILES = TILES_A_SIDE * TILES_A_SIDE;

    /** Half square feet in a plot: 9,687.5 sq ft twice, so a district's room and use are whole numbers and a month's change is exact however it is added up. */
    static final long HALF_SQ_FT_PER_PLOT = Math.round(2 * BuildingVisual.SQ_FT_PER_PLOT);

    /** A district with less room than this many whole plots is passed by the cursors: one, the least a building is drawn on (0.7.64; half a plot of ground before). */
    static final int MIN_ROOM = 1;

    /** The share of a district's owned plots its buildings' boxes may take: 0.68 (CL3), a full plan's boxes over its ground on Jerus's densest districts (the CL1 study, section 5.3) - so a district is full where its plan is, and what spills is rare. */
    static final double PLAN_FILL = 0.68;

    /** A district's empty log: the one array every district without records shares. */
    private static final int[] NO_LOG = new int[0];

    /** How many types a district notes as changed between two logs (District.touch()) before the log compares them all: 8. */
    static final int TOUCHED_MAX = 8;

    /** The resources a district counts its owned sites of, and mines and wells stand on: iron and oil (spec-land 2.5); since 0.8.0 (batch I14) coal, stone and copper after them, every resource a works on dry ground stands on, including gold since GD4. */
    static final Resource[] SITED = { Resource.IRON, Resource.OIL, Resource.COAL, Resource.STONE, Resource.COPPER, Resource.GOLD };

    /** The site slots (0.8.0, batch I14): each SITED resource's types of field in Resource.typesOf()'s order - iron's hematite and magnetite, oil's one, coal's thermal and coking, stone's limestone and hard rock, copper's sulphide and oxide - what a district counts its sites by, and a works of a type stands on. */
    static final int SLOTS;

    /** ...each slot's resource... */
    static final Resource[] SLOT_RESOURCE;

    /** ...and its type of field. */
    static final Deposit.FieldType[] SLOT_TYPE;

    static {
        List<Resource> rs = new ArrayList<>();
        List<Deposit.FieldType> ts = new ArrayList<>();
        for (Resource r : SITED) for (Deposit.FieldType f : r.typesOf()) { rs.add(r); ts.add(f); }
        SLOTS = rs.size();
        SLOT_RESOURCE = rs.toArray(new Resource[0]);
        SLOT_TYPE = ts.toArray(new Deposit.FieldType[0]);
    }

    /** The sites a district the sidecar wrote before FORMAT 7: iron's and oil's, SITED's until 0.8.0. */
    static final int OLD_SITED = 2;

    /** How many districts' lists of sites are kept: 64. */
    static final int SITE_LISTS_KEPT = 64;

    /** Above this many districts under the land's box, a canonical build looks at the ground coarsely first and measures only districts with land in or beside them: 1,024 (a box 246 km across). */
    static final int COARSE_ABOVE = 1024;

    /** The coarse look's stride, in plots: 32, a sample a tile. */
    static final int COARSE_STRIDE = 32;

    /** The sidecar's magic: "CMAP". */
    static final int MAGIC = 0x434D4150;

    /**
     * The sidecar's current format: 16 (DM2), with district counts and arrival logs, runs, shore works and gateway,
     * dated run and wall journals, first-batch site/yard/shore exclusions, and compact site-mask histories.
     * Sidecars outside the supported format are refused; the caller rebuilds the map canonically at the save's month.
     */
    static final int FORMAT = 16;

    /** The oldest sidecar read: FORMAT 16 (DM2); earlier maps lack the source history needed to replay dated walls faithfully. */
    static final int OLDEST_READ = 16;

    /** Where the stamp sits in the sidecar's raw bytes: after the magic, the format, the seed and the month. */
    static final int STAMP_AT = 4 + 4 + 8 + 4;

    /* =====================================================================
       A DISTRICT
       ===================================================================== */

    /** One district: where it is, its free plots, the ground and the plots used, its owned sites, its counts by type. */
    public static final class District {
        /** Its column and row, in districts from the founding site's. */
        public final int dx, dy;
        final long key;
        final double order;
        /** Its free plots: owned and buildable (since ET2: dry, flat or foothill), counted plot by plot (0.7.64; from 32 x 32 samples before) - or, for a harness's square city, given. */
        int owned;
        /** The ground its buildings use, in half square feet: each type's count x its land, kept exactly. */
        long usedHalf;
        /** The whole plots its buildings and roads are drawn on (BuildingVisual.cells()), a mine or well on its site taking its own: what its room is kept in (0.7.64). */
        long usedCells;
        /** Its free plots inside its tiles' edge rings, where alone the painter laid a road until 0.7.87, and the road plots it holds: its room for roads, by which its counts are still placed (0.7.64). */
        int inner;
        long usedRoad;
        /** Its count of every type, by id. */
        final int[] counts;
        /** Its owned sites of each slot (SLOTS; of each SITED resource until 0.8.0). */
        final int[] sites = new int[SLOTS];
        /** Each tile's free plots, row by row: owned and buildable (World.buildable()); null until measured or asked for. */
        short[] tileFree;
        /** ...and those inside its edge ring, where alone the painter laid a road until 0.7.87 (the counts' room for roads still measures it). */
        short[] tileInner;
        /** Each tile's sites, by key (TilePainter.Input.siteKey), and their free plots on it, all and inside the edge ring: what a mine standing on one takes of the tile. */
        long[][] tileSiteKey;
        short[][] tileSiteFree, tileSiteInner;
        /** How many of each site-bound type stand on sites, each counted in the district of its first site (the rest of its count has none); null when none. */
        int[] sited;
        /** For painting (0.8.0, batch I14; pairs of {holding, mines} by resource before): per slot, the works on its sites here in the walk's order, triples of {holding, type, sites} - which type each holding's sites here carry, a works of twenty sites twenty of them. */
        int[][] siteRuns = new int[SLOTS][];
        /** Bumped whenever its counts change: what its sites' list is kept against (its deal's until 0.7.87). */
        long version;
        /** Its place in the map's order, nearest first. */
        int index;
        /** The district's place in the chain's own order (MB1): bands are cut of it, never of index. */
        int chainIndex;
        /** The smallest holding owning a plot of the square, once found (-1 until then); purchases only append, so it never changes after. */
        int groundFirst = -1;
        /** The smallest holding of a site tallied in it (tallySites), Integer.MAX_VALUE when none. */
        int siteFirst = Integer.MAX_VALUE;
        /** The rank the chain was last sorted by (rebuildChain). */
        int chainRank = Integer.MAX_VALUE;
        /** (CL5) What the map's pieces last credited it with: the pieces' build it was weighed in, its piece then, its built cells and the version they were read at (MapPieces.weigh()). */
        long weighedBuild = Long.MIN_VALUE, weighedAt = Long.MIN_VALUE, weighedCells;
        int weighedPiece = -1;
        /** (UP5) Its own stamp as last worked out (CityMap.ownStamp()) and the key of the inputs it was worked out from; ownHas false until the first. The map's thread. */
        long ownKept, ownKeyKept;
        boolean ownHas;
        /** (UP9-C) The part of the reserves' guard's digest its mined sites' boxes made (CityMap.digestOfBlockers()), the key of what those read when it was worked out, and whether there is one yet. The screen's thread, never saved. */
        long guardKey, guardPart;
        boolean guardKept;
        /** (UP9-C) Whether it is in the map's list of the districts that have site runs (CityMap.guardRunDistricts). The screen's thread, never saved. */
        boolean guardListed;

        /**
         * ITS LOG (batch CL3): the changes to its counts, month by month, in the order they came - a record {month, type,
         * change} (+ come, - gone) for each type a month moved, the types in id order, months never falling, one record
         * to a type and month. What its plan places its buildings by, so a building stays where it was put; saved in the
         * sidecar (FORMAT 9) because a flow cannot be got back from the counts a month ended in.
         */
        int[] logMonth = NO_LOG, logType = NO_LOG, logChange = NO_LOG;
        /** How many records the log holds. */
        int logN;
        /** How many of its first records are one batch, placed in today's order (a canonical map's deal; a sidecar's from before FORMAT 9). */
        int firstBatch;
        /** Its counts as last logged; null before the first (the same as none). */
        int[] logged;
        /** Whether its counts may have moved since they were logged: set wherever they change (a new district is dirty), cleared by logChanges(). */
        boolean logDirty = true;
        /** Whether it stands in the map's weighQueue: its version moved since the pieces last weighed it (moved()). */
        boolean weighQueued;
        /** The types add() has changed here since it was logged, first touchedN of them in the order they came; touchedN is -1 when more than TOUCHED_MAX came (every type is compared then). */
        int[] touched = NO_LOG;
        int touchedN;
        /** The map's builtEpoch when the month's new buildings first went into it: it stands in builtInAt when this is the epoch. */
        int builtAt;
        /** A hash of its log, kept with it: what its plan's stamp folds, so a plan is drawn again when its log moved and its counts did not. */
        long logHash;

        /**
         * ITS JOURNAL OF THE RUNS (batch FX7, THE RUNS DATED): a record {month, plot, before, after} for each plot of its own
         * DISTRICT x DISTRICT box whose kind of fixed ground a month changed - the plot's index in the box, row by row; the kinds 0,
         * FIXED_HIGHWAY, FIXED_RAIL, FIXED_YARD (runs' or the shore's) and, since UP5, FIXED_RESERVE (an interchange's reserve laid over what the runs leave at 0) - in months ascending, one record to a plot and month, in
         * plot order within a month. jRec holds `plot << 8 | before << 4 | after`. Saved in the sidecar (FORMAT 11).
         */
        int[] jMonth = NO_LOG, jRec = NO_LOG;
        /** The wall ways kept and released over its plan's frame, dated by month (DM2, FORMAT 16). */
        int[] wallMonth = NO_LOG, wallChange = NO_LOG;
        long wallHash;
        /** Dated changes in units drawn on sites or the shore instead of by the plan (DM2, MF2-S). */
        int[] excludeMonth = NO_LOG, excludeType = NO_LOG, excludeChange = NO_LOG;
        /** The exclusion records belonging to the canonical first batch, independently of their month. */
        int excludeBatch;
        int[] excluded;
        long excludeHash;

        /** How many records its journal holds. */
        int jN;
        /** Hashes of its journal, kept with it: of every record, of those on its first column, of those on its first row, and of the one on its first plot - what the plans of it and of its west, north and north-west neighbours (whose frames hold that column, row and plot of it) are stamped by. */
        long jHash, jHashCol, jHashRow, jHashCorner;

        District(int dx, int dy, int types, double order) {
            this.dx = dx;
            this.dy = dy;
            this.key = key(dx, dy);
            this.order = order;
            this.counts = new int[types];
        }

        /** Notes that type t was changed here (add()): what logChanges() reads of a district that was logged before. */
        void touch(int t) {
            int n = touchedN;
            if (n < 0) return;
            for (int j = 0; j < n; j++) if (touched[j] == t) return;
            if (n == TOUCHED_MAX) {
                touchedN = -1;
                return;
            }
            if (touched.length == 0) touched = new int[TOUCHED_MAX];
            touched[n] = t;
            touchedN = n + 1;
        }

        /** Its free plots (owned and buildable, its sites' plots among them). */
        public int owned()       { return owned; }
        /** The plots of ground its buildings use: each type's count x its land in plots. */
        public double used()     { return usedHalf / (double) HALF_SQ_FT_PER_PLOT; }
        /** The whole plots its buildings and roads are drawn on. */
        public long usedCells()  { return usedCells; }
        public int count(int t)  { return t < counts.length ? counts[t] : 0; }
        public int sites(Resource r) {
            int n = 0;
            for (int k = 0; k < SLOTS; k++) if (SLOT_RESOURCE[k] == r) n += sites[k];
            return n;
        }
        /** Its room in whole plots: PLAN_FILL of its owned plots, what its plan can draw (CL3; every owned plot before). */
        long room()              { return (long) Math.floor(owned * PLAN_FILL); }
        /** Its room left in whole plots, never below nothing (0.7.64; in ground, half square feet, before). */
        long freeCells()         { return Math.max(0, room() - usedCells); }
        /** ...and for roads: its whole room, no more than its plots inside the edge rings less its road. */
        long freeRoad()          { return Math.min(freeCells(), Math.max(0, inner - usedRoad)); }

        /** How many records its log holds. */
        public int logSize()     { return logN; }

        /** How many records its journal of the runs holds (batch FX7). */
        public int journalSize() { return jN; }

        /**
         * Adds a change of type t, made in a month, to its log: a record at the end, or - when the month's records after the
         * first batch already hold the type - into that one (one record to a type and month; gone when the two cancel). The
         * month never falls: one before the log's last is the last's.
         */
        void logAdd(int month, int t, int change) {
            if (change == 0) return;
            if (logN > 0 && month < logMonth[logN - 1]) month = logMonth[logN - 1];
            for (int k = logN - 1; k >= firstBatch && k >= 0 && logMonth[k] == month; k--) {
                if (logType[k] != t) continue;
                logChange[k] += change;
                if (logChange[k] == 0) {
                    int tail = logN - k - 1;
                    System.arraycopy(logMonth, k + 1, logMonth, k, tail);
                    System.arraycopy(logType, k + 1, logType, k, tail);
                    System.arraycopy(logChange, k + 1, logChange, k, tail);
                    logN--;
                }
                rehash();
                return;
            }
            if (logN == logMonth.length) {
                int n = Math.max(8, logN * 2);
                logMonth = Arrays.copyOf(logMonth, n);
                logType = Arrays.copyOf(logType, n);
                logChange = Arrays.copyOf(logChange, n);
            }
            logMonth[logN] = month;
            logType[logN] = t;
            logChange[logN] = change;
            logN++;
            logHash = fold(logHash, month, t, change);
        }

        /** Its log's hash worked out again from its records. */
        void rehash() {
            long h = 0;
            for (int k = 0; k < logN; k++) h = fold(h, logMonth[k], logType[k], logChange[k]);
            logHash = h;
        }

        private static long fold(long h, int month, int t, int change) {
            h = World.mix(h + month * 0x9E3779B97F4A7C15L);
            return World.mix(h ^ ((long) t << 32) ^ (change & 0xffffffffL));
        }

        /** Whether its log and b's are the same: the count of records, the first batch and every record. */
        boolean sameLog(District b) {
            if (logN != b.logN || firstBatch != b.firstBatch) return false;
            for (int k = 0; k < logN; k++) {
                if (logMonth[k] != b.logMonth[k] || logType[k] != b.logType[k] || logChange[k] != b.logChange[k]) return false;
            }
            return true;
        }

        /** Whether its journal of the runs and b's are the same: the count of records and every record. */
        boolean sameJournal(District b) {
            if (jN != b.jN) return false;
            for (int k = 0; k < jN; k++) if (jMonth[k] != b.jMonth[k] || jRec[k] != b.jRec[k]) return false;
            return true;
        }

        /**
         * Adds the change of a plot's kind from `before` to `after`, made in a month, to its journal (batch FX7): a record at the end -
         * the month never falls, one before the journal's last is the last's - or, when the plot has a record of the month already, into
         * that one (one record to a plot and month; gone when the two cancel).
         */
        void jAdd(int month, int plot, int before, int after) {
            if (before == after) return;
            if (jN > 0 && month < jMonth[jN - 1]) month = jMonth[jN - 1];
            for (int k = jN - 1; k >= 0 && jMonth[k] == month; k--) {
                if (jRec[k] >>> 8 != plot) continue;
                int was = (jRec[k] >> 4) & 15;
                if (was == after) {
                    int tail = jN - k - 1;
                    System.arraycopy(jMonth, k + 1, jMonth, k, tail);
                    System.arraycopy(jRec, k + 1, jRec, k, tail);
                    jN--;
                } else {
                    jRec[k] = plot << 8 | was << 4 | after;
                }
                jRehash();
                return;
            }
            jAppend(month, plot, before, after);
        }

        /** ...a record at the end, for a month later than the journal's last (a month's first records need no look for a plot's own). */
        void jAppend(int month, int plot, int before, int after) {
            if (jN == jMonth.length) {
                int n = Math.max(8, jN * 2);
                jMonth = Arrays.copyOf(jMonth, n);
                jRec = Arrays.copyOf(jRec, n);
            }
            jMonth[jN] = month;
            jRec[jN] = plot << 8 | before << 4 | after;
            jN++;
            jFold(month, plot << 8 | before << 4 | after);
        }

        /** Folds one record into its journal's hashes. */
        private void jFold(int month, int rec) {
            long step = World.mix((month * 0x9E3779B97F4A7C15L) ^ rec);
            int plot = rec >>> 8;
            jHash = World.mix(jHash + step);
            if ((plot & (DISTRICT - 1)) == 0) jHashCol = World.mix(jHashCol + step);
            if (plot < DISTRICT) jHashRow = World.mix(jHashRow + step);
            if (plot == 0) jHashCorner = World.mix(jHashCorner + step);
        }

        /** Its journal's hashes worked out again from its records. */
        void jRehash() {
            jHash = jHashCol = jHashRow = jHashCorner = 0;
            for (int k = 0; k < jN; k++) jFold(jMonth[k], jRec[k]);
        }
    }

    static long key(int dx, int dy) { return ((long) dx << 32) | (dy & 0xffffffffL); }

    /* =====================================================================
       THE STATE
       ===================================================================== */

    private final long seed;
    /** The world it is drawn on (0.7.115, batch E2): its land's key, whose ground every tile and plan reads. */
    private final World.Key worldKey;
    private final long siteX, siteY;
    private final long baseDX, baseDY;
    private final BuildingVisual.Type[] types;
    private CityLand land;
    private Function<Resource, double[]> remaining;

    private final List<District> districts = new ArrayList<>();
    /** The districts in the chain's own order (MB1): by the rank of their first purchase, each band's slice in the map's order; what the bands are cut of. */
    private List<District> chainOrder = new ArrayList<>();
    /**
     * The districts by key(dx, dy), stored under spread(key): a Long's hash is its halves xor-ed (dx ^ dy), which only a few hundred values of a city
     * round the origin share, so the HashMap's bins grew into trees and every lookup walked one. Only get, put and remove touch it (districtAt(),
     * indexDistrict(), unindexDistrict()), never iterated, so the spread is one-to-one and invisible.
     */
    private final Map<Long, District> byKey = new HashMap<>();

    /** A key() spread over all 64 bits: multiplied by an odd constant, which is one-to-one on 64 bits, so equal keys stay equal and different ones different. */
    private static long spread(long k) { return k * 0x9E3779B97F4A7C15L; }

    /** The district under a key() (null for none): byKey, through spread(). */
    private District districtAt(long k) { return byKey.get(spread(k)); }

    /** Files a district in byKey under its key. */
    private void indexDistrict(District d) { byKey.put(spread(d.key), d); }

    /** Takes a district out of byKey. */
    private void unindexDistrict(District d) { byKey.remove(spread(d.key)); }
    private final long[] have;
    private final int[] lo, hi;
    private int innerCursor, outerCursor;
    private int purchasesSeen;
    private long centreSeen;
    private boolean measured = true;
    private Pyramid pyramid;
    private SiteIndex siteIndex;
    private boolean sitedPlaced;
    /** The month of its last change (CL3): what its districts' logs date their records by; 0 for a map drawn canonically with no month given, a harness's square city. */
    private int month;
    /** Actual monthly site-mask changes; planning only reads this source history. */
    private final MapSiteHistory siteHistory = new MapSiteHistory();

    private CityMap(World.Key worldKey, long siteX, long siteY, BuildingVisual.Type[] types) {
        this.seed = worldKey.seed();
        this.worldKey = worldKey;
        this.siteX = siteX;
        this.siteY = siteY;
        this.baseDX = Math.floorDiv(siteX, DISTRICT);
        this.baseDY = Math.floorDiv(siteY, DISTRICT);
        this.types = types;
        this.have = new long[types.length];
        this.lo = new int[types.length];
        this.hi = new int[types.length];
    }

    /** The world's seed. */
    public long seed()                     { return seed; }

    /** The month of its last change (CL3): the month its districts' newest log records are dated. */
    public int month()                     { return month; }

    /** The world's key (0.7.115): World.of(worldKey()) is the ground it is drawn on. */
    public World.Key worldKey()            { return worldKey; }

    /** The types it counts, by id. */
    public BuildingVisual.Type[] types()   { return types; }

    /** Its districts, nearest the founding site first. */
    public List<District> districts()      { return java.util.Collections.unmodifiableList(districts); }

    /** Its districts in the chain's own order (MB1), the order its bands are cut of. */
    List<District> chainOrder()            { return java.util.Collections.unmodifiableList(chainOrder); }

    /** The district at (dx, dy) from the founding site's, or null. */
    public District district(int dx, int dy) { return districtAt(key(dx, dy)); }

    /** The pyramid. */
    public Pyramid pyramid()               { return pyramid; }

    /** Whether its districts were measured on the ground (false for a harness's square city, whose capacities were given). */
    public boolean measured()              { return measured; }

    /** Every type's count over all districts, a copy: kept against changes() (FR9: the screen reads it once a month), since a count never moves without one. */
    public long[] totals() {
        if (totalsCache == null || totalsAt != changes || totalsCache.length != types.length) {
            long[] out = new long[types.length];
            for (District d : districts) for (int t = 0; t < types.length; t++) out[t] += d.counts[t];
            totalsCache = out;
            totalsAt = changes;
        }
        return totalsCache.clone();
    }

    /** totals()'s last answer, kept against the map's changes. */
    private long[] totalsCache;
    private long totalsAt = Long.MIN_VALUE;

    /** The land it was drawn on. */
    public CityLand land() { return land; }

    /** The founding site's district's column, absolute. */
    long baseDX() { return baseDX; }

    /** ...and row. */
    long baseDY() { return baseDY; }

    /* =====================================================================
       BUILDING ONE: CANONICALLY, FROM A SIDECAR, OR A HARNESS'S SQUARE
       ===================================================================== */

    /**
     * A map drawn canonically (spec-land 2.5): the land's districts measured,
     * then each type in proportion in every district, inner first, the
     * remainders by largest remainder; mines and wells on their sites.
     *
     * @param land       the city's land
     * @param remaining  what remains of a resource in each holding, in acquisition order (LandManager.remainingByHolding)
     * @param types      the types by id (BuildingVisual.table())
     * @param counts     the model's count of every type, by id
     */
    public static CityMap canonical(CityLand land, Function<Resource, double[]> remaining,
                                    BuildingVisual.Type[] types, long[] counts) {
        return canonical(land, remaining, types, counts, 0);
    }

    /**
     * ...in a given month (CL3): the month its districts' logs date the deal by, each log one batch (firstBatch) of
     * its counts as the deal gave them.
     */
    public static CityMap canonical(CityLand land, Function<Resource, double[]> remaining,
                                    BuildingVisual.Type[] types, long[] counts, int month) {
        return canonical(land, remaining, types, counts, month, null);
    }

    /**
     * ...on the landmasses the game hands over (ET5): the districts are measured with the island rule's mask from the start, so
     * nothing is dealt to ground that is no room; null for a city on one landmass, and then the same map as the form above.
     */
    public static CityMap canonical(CityLand land, Function<Resource, double[]> remaining,
                                    BuildingVisual.Type[] types, long[] counts, int month, Landmasses.Picture landmasses) {
        return canonical(land, remaining, types, counts, month, landmasses, null);
    }

    /**
     * ...and the long bridges that stand (ET6, bridgePicture()), laid with the runs; null or empty for none, and then the same map as the form above.
     */
    public static CityMap canonical(CityLand land, Function<Resource, double[]> remaining,
                                    BuildingVisual.Type[] types, long[] counts, int month, Landmasses.Picture landmasses, List<BridgeRun> bridges) {
        CityMap m = new CityMap(land.key(), land.siteX(), land.siteY(), types);
        m.month = month;
        m.land = land;
        m.remaining = remaining;
        m.landmasses = landmasses;
        m.mask.reset(landmasses);
        m.bridgePicture(bridges);
        m.measureAll();
        m.allocate(counts);
        m.layRuns(counts);
        m.layShore(counts);
        m.syncPlanExclusions();
        m.logChanges();
        m.batchLogs();
        return m;
    }

    /**
     * A HARNESS'S SQUARE CITY (the design's scale case): side x side districts
     * round the founding site, every one owned and holding `capacity` plots
     * - a city of any size at one density without measuring its ground; a
     * district's tiles are counted plot by plot only when it is dealt. Its
     * land is a centre of one rectangle, the square of districts (whole
     * blocks of the grid: districts are level-8 blocks), its books given as
     * none, as a harness's record may give them; its sites are the world's
     * under it; nothing in it worked.
     */
    static CityMap square(long seed, long siteX, long siteY, BuildingVisual.Type[] types, int side, int capacity,
                          long[] counts) {
        return square(World.Key.generated(seed), siteX, siteY, types, side, capacity, counts);
    }

    /** ...on the world a key names (0.7.115): EarthTerrainCheck's screen on Earth. */
    static CityMap square(World.Key world, long siteX, long siteY, BuildingVisual.Type[] types, int side, int capacity,
                          long[] counts) {
        CityMap m = new CityMap(world, siteX, siteY, types);
        int h = side / 2;
        double[] centre = new double[CityLand.CENTRE_FIELDS];
        long x0 = (m.baseDX - h) * DISTRICT, x1 = (m.baseDX - h + side) * DISTRICT;
        long y0 = (m.baseDY - h) * DISTRICT, y1 = (m.baseDY - h + side) * DISTRICT;
        centre[CityLand.CENTRE_FIELDS - 5] = -1;
        centre[CityLand.CENTRE_FIELDS - 4] = -1;
        centre[CityLand.CENTRE_FIELDS - 2] = siteX;
        centre[CityLand.CENTRE_FIELDS - 1] = siteY;
        m.land = CityLand.restore(world, centre, new double[][] { { x0, y0, x1, y1 } }, null, null, null);
        m.remaining = r -> m.land.amountsInOrder(r);
        m.measured = false;
        for (int dy = -h; dy < side - h; dy++) {
            for (int dx = -h; dx < side - h; dx++) {
                District d = m.newDistrict(dx, dy);
                d.owned = capacity;
                d.inner = capacity;
            }
        }
        m.sortDistricts();
        m.purchasesSeen = 0;
        m.centreSeen = m.land.centreStamp();
        m.siteIndex();
        m.allocate(counts);
        m.layRuns(counts);
        m.layShore(counts);
        m.syncPlanExclusions();
        m.logChanges();
        m.batchLogs();
        return m;
    }

    private District newDistrict(int dx, int dy) {
        long cx = (baseDX + dx) * DISTRICT + DISTRICT / 2, cy = (baseDY + dy) * DISTRICT + DISTRICT / 2;
        double ox = cx - siteX, oy = cy - siteY;
        District d = new District(dx, dy, types.length, ox * ox + oy * oy);
        siteHistory.added(d);
        siteExclusionDirty.add(d);
        freeOf = freeRoadOf = freeTree = roadTree = null;
        districts.add(d);
        d.index = districts.size() - 1;
        indexDistrict(d);
        // A new district starts dirty and unweighed: the next log reads every district (logAll), the next weighing has it (weighQueue).
        logAll = true;
        d.weighQueued = true;
        weighQueue.add(d);
        return d;
    }

    /** The districts whose version moved since the pieces last weighed them, each once (District.weighQueued): what MapPieces.weigh() reads instead of every district (GT1). */
    private final List<District> weighQueue = new ArrayList<>();

    /** District d's counts or ground moved: its version bumped (what its sites' list, its plan and its weight are kept against), and it is queued for the pieces' next weighing. */
    private void moved(District d) {
        d.version++;
        if (!d.weighQueued) {
            d.weighQueued = true;
            weighQueue.add(d);
        }
        if (freeOf != null) {
            long free = d.freeCells(), road = d.freeRoad();
            freeOf[d.index] = free;
            freeRoadOf[d.index] = road;
            setLeaf(freeTree, d.index, free);
            setLeaf(roadTree, d.index, road);
        }
    }

    /**
     * Each district's free whole plots (District.freeCells()) and free plots for roads (District.freeRoad()), by its index, kept as its counts and ground
     * move (moved()): what the walks of place() and placeRoad() read first. A month's walk passes thousands of full districts in a city of billions,
     * and each step read a district's object, a cache miss; a step now reads a long in an array, and the district's object only where it has room (GT1).
     * Null when the districts were made or put in order (newDistrict(), sortDistricts()): worked out again by keepFree().
     */
    private long[] freeOf, freeRoadOf;

    /** freeOf and freeRoadOf, current. */
    private void keepFree() {
        if (freeOf != null) return;
        int n = districts.size();
        long[] free = new long[n], road = new long[n];
        for (int i = 0; i < n; i++) {
            District d = districts.get(i);
            free[i] = d.freeCells();
            road[i] = d.freeRoad();
        }
        freeOf = free;
        freeRoadOf = road;
        treeSize = 1;
        while (treeSize < n) treeSize <<= 1;
        freeTree = treeOver(free);
        roadTree = treeOver(road);
    }

    /* ----- THE ROOM TREE (UP8, 2026-11-08) ----- */
    /*
     * WHY: in a full city every type's overflow called roomiest(), a scan of all 29,255 districts' objects at 10 billion (12 to 32 ms a month), and
     * a month's walks stepped over long runs of full districts (place() 1.3 ms in the year's first and eighth months, 0.3 otherwise). A max tree over
     * freeOf and freeRoadOf finds the next district with room, and the roomiest, in about fifteen steps. MP1 tried a tree for roomiest() and took it
     * out because MapCheck's year never asked it; MapCheck section 5b asks it. Written in moved(), null where the arrays are.
     */

    /** A max tree over a keepFree() array: leaf i at treeSize + i, the leaves past the last district -1 so none ever has room; node k is the larger of 2k and 2k + 1. */
    private long[] freeTree, roadTree;
    private int treeSize;

    private long[] treeOver(long[] leaves) {
        long[] tree = new long[2 * treeSize];
        Arrays.fill(tree, -1);
        System.arraycopy(leaves, 0, tree, treeSize, leaves.length);
        for (int k = treeSize - 1; k >= 1; k--) tree[k] = Math.max(tree[2 * k], tree[2 * k + 1]);
        return tree;
    }

    /** Leaf i of a room tree to v, the nodes above it to the larger of their children (stopping where one does not change). */
    private void setLeaf(long[] tree, int i, long v) {
        int k = treeSize + i;
        tree[k] = v;
        for (k >>= 1; k >= 1; k >>= 1) {
            long m = Math.max(tree[2 * k], tree[2 * k + 1]);
            if (tree[k] == m) return;
            tree[k] = m;
        }
    }

    /** The least district index j >= from, below the districts' count, whose value in the room tree is at least x; the count when there is none. */
    private int firstAtLeast(long[] tree, int from, long x) {
        int n = districts.size();
        if (from < 0) from = 0;
        if (from >= n) return n;
        int k = treeSize + from;
        for (;;) {
            if (tree[k] >= x) {
                while (k < treeSize) k = tree[2 * k] >= x ? 2 * k : 2 * k + 1;
                return Math.min(k - treeSize, n);
            }
            // Not in this subtree: the next one to its right.
            while ((k & 1) == 1) {
                if (k == 1) return n;
                k >>= 1;
            }
            k++;
        }
    }

    /** The greatest district index j <= from, not below 0, whose value in the room tree is at least x; -1 when there is none. */
    private int lastAtLeast(long[] tree, int from, long x) {
        int n = districts.size();
        if (from >= n) from = n - 1;
        if (from < 0) return -1;
        int k = treeSize + from;
        for (;;) {
            if (tree[k] >= x) {
                while (k < treeSize) k = tree[2 * k + 1] >= x ? 2 * k + 1 : 2 * k;
                return k - treeSize;
            }
            // Not in this subtree: the next one to its left.
            while (k > 1 && (k & 1) == 0) k >>= 1;
            if (k == 1) return -1;
            k--;
        }
    }

    /** The least district index holding the room tree's maximum (the districts are not empty). */
    private int leftmostMax(long[] tree) {
        int k = 1;
        while (k < treeSize) k = tree[2 * k] >= tree[k] ? 2 * k : 2 * k + 1;
        return k - treeSize;
    }

    /** True when the room the walks read is each district's own: freeOf and freeRoadOf equal freeCells() and freeRoad() of every district and every tree node is the larger of its children (a harness's exactness check); true while they are not kept. */
    boolean freeKept() {
        if (freeOf == null) return true;
        int n = districts.size();
        if (freeOf.length != n || freeRoadOf.length != n) return false;
        for (int i = 0; i < n; i++) {
            District d = districts.get(i);
            if (freeOf[i] != d.freeCells() || freeRoadOf[i] != d.freeRoad()) return false;
        }
        return treeKept(freeTree, freeOf) && treeKept(roadTree, freeRoadOf);
    }

    private boolean treeKept(long[] tree, long[] leaves) {
        if (tree == null || tree.length != 2 * treeSize) return false;
        for (int i = 0; i < treeSize; i++) if (tree[treeSize + i] != (i < leaves.length ? leaves[i] : -1)) return false;
        for (int k = treeSize - 1; k >= 1; k--) if (tree[k] != Math.max(tree[2 * k], tree[2 * k + 1])) return false;
        return true;
    }

    /** How many place()s of the last reconcile() put buildings into roomiest(): the districts had no room for them (a harness reads it). */
    int lastOverflows() { return lastOverflows; }

    private int lastOverflows;

    private void sortDistricts() {
        freeOf = freeRoadOf = freeTree = roadTree = null;
        districts.sort(DISTRICT_ORDER);
        for (int i = 0; i < districts.size(); i++) districts.get(i).index = i;
        rangeTypes();
        innerCursor = 0;
        outerCursor = districts.size() - 1;
        advanceCursors();
        rebuildChain();
    }

    /**
     * The chain's own order (MB1), what the bands are cut of: the districts by the rank of their first purchase - the smaller of the first
     * holding to own a plot of the square and the first to have a site tallied in it - then the map's order, each band's slice put in the
     * map's order again. A district bought later has a larger rank and sorts last, joining the last band, so no band before it changes a
     * member or its root (a district bought nearer the founding site than some on the map shifted every later index of the map's order). A
     * city of one band is the map's order, chainIndex == index. Every band is to be checked again, as its members may have moved.
     */
    private void rebuildChain() {
        List<District> copy = new ArrayList<>(districts);
        for (District d : copy) d.chainRank = rankOf(d);
        int n = copy.size();
        if (!chainByOrder && n > chainBand) {
            copy.sort(Comparator.comparingInt((District d) -> d.chainRank).thenComparing(DISTRICT_ORDER));
            for (int s = 0; s < n; s += chainBand) copy.subList(s, Math.min(n, s + chainBand)).sort(DISTRICT_ORDER);
        }
        chainOrder = copy;
        for (int i = 0; i < n; i++) copy.get(i).chainIndex = i;
        bandsStale();
    }

    /** A district's rank in the chain (MB1): the smaller of the first holding owning a plot of its square - found once it is, as purchases only append - and the first to have a site tallied in it; Integer.MAX_VALUE for neither. */
    private int rankOf(District d) {
        if (d.groundFirst < 0 && land != null) {
            long x0 = (baseDX + d.dx) * DISTRICT, y0 = (baseDY + d.dy) * DISTRICT;
            d.groundFirst = land.grid().firstHolding(x0, y0, x0 + DISTRICT, y0 + DISTRICT);
        }
        return Math.min(d.groundFirst >= 0 ? d.groundFirst : Integer.MAX_VALUE, d.siteFirst);
    }

    /** Each type's lowest and highest district index holding it. */
    private void rangeTypes() {
        Arrays.fill(lo, Integer.MAX_VALUE);
        Arrays.fill(hi, -1);
        for (int i = 0; i < districts.size(); i++) {
            int[] c = districts.get(i).counts;
            for (int t = 0; t < types.length; t++) {
                if (c[t] > 0) {
                    if (i < lo[t]) lo[t] = i;
                    hi[t] = i;
                }
            }
        }
    }

    private void advanceCursors() {
        keepFree();
        if (innerCursor < districts.size() && freeOf[innerCursor] < MIN_ROOM) innerCursor = firstAtLeast(freeTree, innerCursor, MIN_ROOM);
        if (outerCursor >= 0 && freeOf[outerCursor] < MIN_ROOM) outerCursor = lastAtLeast(freeTree, outerCursor, MIN_ROOM);
    }

    /* =====================================================================
       MEASURING THE GROUND: OWNED DRY PLOTS
       ===================================================================== */

    /** Every district the land's owned box reaches, measured; the coarse look first when there are many. */
    private void measureAll() {
        LandGrid g = land.grid();
        boolean any = g.ownedPlots() > 0;
        long dx0 = (any ? Math.floorDiv(g.minX(), DISTRICT) : baseDX) - baseDX;
        long dx1 = (any ? Math.floorDiv(g.maxX() - 1, DISTRICT) : baseDX) - baseDX;
        long dy0 = (any ? Math.floorDiv(g.minY(), DISTRICT) : baseDY) - baseDY;
        long dy1 = (any ? Math.floorDiv(g.maxY() - 1, DISTRICT) : baseDY) - baseDY;
        int nx = (int) (dx1 - dx0 + 1), ny = (int) (dy1 - dy0 + 1);
        boolean[] maybe = null;
        if ((long) nx * ny > COARSE_ABOVE) maybe = coarseLand((int) dx0, (int) dy0, nx, ny);
        for (int j = 0; j < ny; j++) {
            for (int i = 0; i < nx; i++) {
                int dx = (int) (dx0 + i), dy = (int) (dy0 + j);
                int own = ownership(dx, dy);
                if (own == NONE || (maybe != null && !maybe[j * nx + i])) continue;
                measureNew(dx, dy, own);
            }
        }
        if (districtAt(key(0, 0)) == null) {
            District d = newDistrict(0, 0);
            measureRoom(d, ownership(0, 0));
        }
        sortDistricts();
        purchasesSeen = land.purchases().size();
        centreSeen = land.centreStamp();
        siteIndex();
    }

    /** Which districts have land in or beside them, by a sample a tile (COARSE_STRIDE): a district all sea there, with all-sea neighbours, is taken as sea and not measured. */
    private boolean[] coarseLand(int dx0, int dy0, int nx, int ny) {
        int per = DISTRICT / COARSE_STRIDE, block = 16;
        boolean[] land = new boolean[nx * ny];
        byte[] buf = new byte[block * per * block * per];
        World world = World.of(worldKey);
        for (int bj = 0; bj < ny; bj += block) {
            for (int bi = 0; bi < nx; bi += block) {
                int n = block * per;
                world.regionTerrain((baseDX + dx0 + bi) * DISTRICT, (baseDY + dy0 + bj) * DISTRICT, COARSE_STRIDE, n, buf);
                for (int p = 0; p < n * n; p++) {
                    if (World.salt(buf[p])) continue;
                    int i = bi + (p % n) / per, j = bj + (p / n) / per;
                    if (i < nx && j < ny) land[j * nx + i] = true;
                }
            }
        }
        boolean[] out = land.clone();
        for (int j = 0; j < ny; j++) {
            for (int i = 0; i < nx; i++) {
                if (!land[j * nx + i]) continue;
                for (int b = -1; b <= 1; b++) for (int a = -1; a <= 1; a++) {
                    int x = i + a, y = j + b;
                    if (x >= 0 && y >= 0 && x < nx && y < ny) out[y * nx + x] = true;
                }
            }
        }
        return out;
    }

    static final int NONE = 0, SOME = 1, ALL = 2;

    /** Whether the city owns none, some or all of a district: the grid's cover of it, a level-8 block (spec-grid 2.4; by its radii and lanes until 0.7.66). */
    int ownership(int dx, int dy) {
        return cover(land.grid().cover(8, baseDX + dx, baseDY + dy));
    }

    /** LandGrid's NONE, SOME or ALL as this class's. */
    private static int cover(int c) {
        return c == LandGrid.ALL ? ALL : c == LandGrid.SOME ? SOME : NONE;
    }

    /** The land's owned box from the site, in plots, inclusive {dx0, dy0, dx1, dy1}: its reach each way (an empty land, the site's plot). */
    double[] ownedBox() {
        LandGrid g = land.grid();
        if (g.ownedPlots() == 0) return new double[] { 0, 0, 0, 0 };
        return new double[] { g.minX() - siteX, g.minY() - siteY, g.maxX() - 1 - siteX, g.maxY() - 1 - siteY };
    }

    /**
     * Counts a district's free plots, tile by tile and plot by plot (0.7.64):
     * owned and buildable - the ground the model builds on, a resource's sites
     * with it (a mine stands on its site; another building takes a site's plot
     * only when its tile has no other) - and each site's plots on each tile,
     * which a mine standing on it takes. So a district's room is exactly the
     * ground its tiles can draw buildings and roads on. 64 tiles' ground read
     * from the world (World.tileTerrain()), about 8 ms a district (L2's scratch
     * L2Cap); J3's 32 x 32 samples could put more on a tile than it held.
     * Since ET2 buildable is World.buildable(), dry and flat or foothill (the
     * tile's relief read beside its cover, World.tileRelief()), so steep ground
     * is no room; a site's own plots stay World.dry() - a mine may stand on
     * steep ground (spec-earth2-terrain 3.2) - and on a generated world, all
     * flat, the two are one count.
     */
    private void measure(District d, int own) {
        d.tileFree = new short[TILES];
        d.tileInner = new short[TILES];
        d.tileSiteKey = new long[TILES][];
        d.tileSiteFree = new short[TILES][];
        d.tileSiteInner = new short[TILES][];
        d.owned = 0;
        if (own == NONE) return;
        long x0 = (baseDX + d.dx) * DISTRICT, y0 = (baseDY + d.dy) * DISTRICT;
        List<long[]> squares = siteSquares(x0, y0, x0 + DISTRICT - 1, y0 + DISTRICT - 1);
        byte[] ground = new byte[TilePainter.PLOTS], relief = new byte[TilePainter.PLOTS];
        boolean[] owns = new boolean[TilePainter.PLOTS], field = new boolean[TilePainter.PLOTS];
        World world = World.of(worldKey);
        int total = 0;
        for (int k = 0; k < TILES; k++) {
            long tx = (baseDX + d.dx) * TILES_A_SIDE + k % TILES_A_SIDE, ty = (baseDY + d.dy) * TILES_A_SIDE + k / TILES_A_SIDE;
            buildableOwnership(tx, ty, owns);   // ET5: ground the island rule masks is owned but no room (a plain tileOwnership() while the city is on one landmass)
            boolean any = false;
            for (boolean b : owns) if (b) { any = true; break; }
            if (!any) continue;
            world.tileGround(tx, ty, ground, relief);
            Arrays.fill(field, false);
            long px0 = tx * World.TILE, py0 = ty * World.TILE;
            List<long[]> here = new ArrayList<>();
            for (long[] q : squares) {
                if (q[2] < px0 || q[0] >= px0 + World.TILE || q[3] < py0 || q[1] >= py0 + World.TILE) continue;
                // A site's plots here, owned and dry, all and inside the edge ring; the first site holding a plot has it (the painter's rule).
                int all = 0, in = 0;
                for (long y = Math.max(q[1], py0); y <= Math.min(q[3], py0 + World.TILE - 1); y++) {
                    for (long x = Math.max(q[0], px0); x <= Math.min(q[2], px0 + World.TILE - 1); x++) {
                        int i = (int) ((y - py0) * World.TILE + (x - px0));
                        if (field[i]) continue;
                        field[i] = true;
                        if (!owns[i] || !World.dry(ground[i])) continue;
                        all++;
                        if (x - px0 >= 1 && y - py0 >= 1 && x - px0 < World.TILE - 1 && y - py0 < World.TILE - 1) in++;
                    }
                }
                if (all > 0) here.add(new long[] { (q[0] << 32) | (q[1] & 0xffffffffL), all, in });
            }
            int n = 0, inner = 0;
            for (int i = 0; i < TilePainter.PLOTS; i++) {
                if (!owns[i] || !World.buildable(ground[i], relief[i])) continue;
                n++;
                int x = i % World.TILE, y = i / World.TILE;
                if (x >= 1 && y >= 1 && x < World.TILE - 1 && y < World.TILE - 1) inner++;
            }
            d.tileFree[k] = (short) n;
            d.tileInner[k] = (short) inner;
            d.tileSiteKey[k] = new long[here.size()];
            d.tileSiteFree[k] = new short[here.size()];
            d.tileSiteInner[k] = new short[here.size()];
            for (int a = 0; a < here.size(); a++) {
                d.tileSiteKey[k][a] = here.get(a)[0];
                d.tileSiteFree[k][a] = (short) here.get(a)[1];
                d.tileSiteInner[k][a] = (short) here.get(a)[2];
            }
            total += n;
        }
        d.owned = total;
        int inner = 0;
        for (int k = 0; k < TILES; k++) inner += d.tileInner[k];
        d.inner = inner;
    }

    /**
     * (PLN2) A district's room alone, its free plots (owned) and those inside the tiles' edge rings (inner), exactly as
     * measure() counts them, its tiles' detail left to be measured on demand (tileFree(), as after a sidecar is read): a
     * tile the city owns wholly and the island rule masks none of is read from the tile's kept figures (TileGround), the
     * rest plot by plot as measure() reads them. WHY: the month after a purchase drew every tile the purchase reached
     * again, for detail nothing but a check reads - 61 s of PLN1's 62 s month at 159,488 km2, against a steady 0.1 s.
     */
    private void measureRoom(District d, int own) {
        if (own == NONE) {
            measure(d, own);
            return;
        }
        d.tileFree = null;
        d.tileInner = null;
        d.tileSiteKey = null;
        d.tileSiteFree = null;
        d.tileSiteInner = null;
        World world = World.of(worldKey);
        byte[] ground = null, relief = null;
        boolean[] owns = null;
        int total = 0, inner = 0;
        for (int k = 0; k < TILES; k++) {
            long tx = (baseDX + d.dx) * TILES_A_SIDE + k % TILES_A_SIDE, ty = (baseDY + d.dy) * TILES_A_SIDE + k / TILES_A_SIDE;
            int cov = cover(land.grid().cover(5, tx, ty));
            if (cov == NONE) continue;
            if (cov == ALL && (landmasses == null || mask.of(tx, ty) == null)) {
                total += TileGround.buildable(world, tx, ty);
                inner += TileGround.innerBuildable(world, tx, ty);
                continue;
            }
            if (owns == null) {
                ground = new byte[TilePainter.PLOTS];
                relief = new byte[TilePainter.PLOTS];
                owns = new boolean[TilePainter.PLOTS];
            }
            buildableOwnership(tx, ty, owns);
            boolean any = false;
            for (boolean b : owns) if (b) { any = true; break; }
            if (!any) continue;
            world.tileGround(tx, ty, ground, relief);
            for (int i = 0; i < TilePainter.PLOTS; i++) {
                if (!owns[i] || !World.buildable(ground[i], relief[i])) continue;
                total++;
                int x = i % World.TILE, y = i / World.TILE;
                if (x >= 1 && y >= 1 && x < World.TILE - 1 && y < World.TILE - 1) inner++;
            }
        }
        d.owned = total;
        d.inner = inner;
    }

    /** (PLN2) The first district whose room measureRoom() set differs from measure()'s plot-by-plot count, as "dx,dy owned/inner against owned/inner"; null for none: a harness's. */
    String roomAstray() {
        for (District d : districts) {
            if (d.tileFree != null && d.tileSiteKey == null) continue;   // a site's district, given no room of its own until its ground is measured
            int own = ownership(d.dx, d.dy);
            if (own == NONE) continue;   // measure() itself leaves such a district's inner as it was: nothing to compare
            District fresh = new District(d.dx, d.dy, types.length, d.order);
            measure(fresh, own);
            if (fresh.owned != d.owned || fresh.inner != d.inner)
                return d.dx + "," + d.dy + " " + d.owned + "/" + d.inner + " against " + fresh.owned + "/" + fresh.inner;
        }
        return null;
    }

    /** Every site's square, {x0, y0, x1, y1} in plots inclusive, of every resource in fields, owned or not, that reaches into a box of plots: the plots the painter keeps as fields. */
    private List<long[]> siteSquares(long bx0, long by0, long bx1, long by1) {
        List<long[]> out = new ArrayList<>();
        for (Resource r : Resource.values()) {
            if (!r.inFields()) continue;
            double w = Deposit.siteWidth(r);
            for (Deposit f : fieldsNear(r, bx0 - w, by0 - w, bx1 + w, by1 + w)) {
                for (int k = 0; k < f.sites(); k++) {
                    double[] at = f.siteAt(k);
                    double cx = f.x() + at[0], cy = f.y() + at[1];
                    long sx0 = Math.round(cx - w / 2), sy0 = Math.round(cy - w / 2);
                    long sx1 = Math.max(sx0, Math.round(cx + w / 2) - 1), sy1 = Math.max(sy0, Math.round(cy + w / 2) - 1);
                    if (sx1 < bx0 || sx0 > bx1 || sy1 < by0 || sy0 > by1) continue;
                    out.add(new long[] { sx0, sy0, sx1, sy1 });
                }
            }
        }
        return out;
    }

    /** A district not on the map yet, measured, and kept only when it holds free ground (or, since ET5, owned ground the island rule masks): a district of water joins the map only when a site in it needs one (tallySites()). */
    private District measureNew(int dx, int dy, int own) {
        District d = newDistrict(dx, dy);
        measureRoom(d, own);
        if (d.owned > 0) return d;
        // ET5: a district holding owned ground the island rule masks stays, with no room, so the shore reaches it (a terminal for the island stands there: CL5's case J, an island holding only its port, whose count is in a linked district).
        if (landmasses != null && holdsMasked(dx, dy)) return d;
        districts.remove(districts.size() - 1);
        unindexDistrict(d);
        return null;
    }

    /**
     * A district's tiles' free plots (a copy), counted if they were not: for a harness and a probe. None of a district a
     * purchase the map has not measured reaches (PLN2 review): its room is the ground before the purchase, and its tiles
     * counted now would be the ground after, or kept from before.
     */
    public short[] tileFreeOf(District d) {
        if (roomBehind(d))
            throw new IllegalStateException("district " + d.dx + "," + d.dy + "'s room predates a purchase the map has not measured:"
                    + " Game.cityMapCaughtUp() catches it up");
        return tileFree(d).clone();
    }

    /**
     * A district's tiles' free plots, counted if they were not (after a sidecar is read, for a harness's square city, or after
     * measureRoom()); its room stands as it was. The detail as it lies, behind the land or not, for a check of the map's own
     * workings (LandmassCheck's measurement twins); a reader of the figures asks tileFreeOf().
     */
    short[] tileFree(District d) {
        if (d.tileFree == null || d.tileInner == null || d.tileSiteKey == null) {
            int owned = d.owned, inner = d.inner;
            measure(d, ownership(d.dx, d.dy));
            d.owned = owned;
            d.inner = inner;
        }
        return d.tileFree;
    }

    /** (PLN2 review) Whether a district's room predates its ground: the land drawn again since the map measured it, or a purchase syncLand() has not yet measured reaching it (the districts it recounts). */
    private boolean roomBehind(District d) {
        if (!measured) return false;
        List<CityLand.Purchase> bought = land.purchases();
        if (land.centreStamp() != centreSeen || bought.size() < purchasesSeen) return true;
        return bought.size() > purchasesSeen && extendsInto(d, bought.subList(purchasesSeen, bought.size()));
    }

    /* =====================================================================
       THE LAND CHANGED: A PURCHASE, OR THE LAND DRAWN AGAIN
       ===================================================================== */

    /**
     * Catches the map up with its land: every district a new purchase
     * touches recounted (new ones added); true when the land was drawn
     * again (a restatement, a conversion), which the caller answers with a
     * canonical map.
     */
    boolean syncLand() {
        if (!measured) return false;
        List<CityLand.Purchase> bought = land.purchases();
        if (land.centreStamp() != centreSeen || bought.size() < purchasesSeen) return true;
        if (bought.size() == purchasesSeen) return false;
        // Every new purchase's rectangle: exactly the districts under it are recounted (spec-grid 2.4).
        java.util.Set<Long> touched = new java.util.LinkedHashSet<>();
        int firstNew = purchasesSeen + 1;
        double nbx0 = Double.MAX_VALUE, nby0 = Double.MAX_VALUE, nbx1 = -Double.MAX_VALUE, nby1 = -Double.MAX_VALUE;
        for (int k = purchasesSeen; k < bought.size(); k++) {
            LandParcel o = bought.get(k).offer();
            if (o.getX1() <= o.getX0() || o.getY1() <= o.getY0()) continue;
            long ax0 = Math.floorDiv(o.getX0(), DISTRICT) - baseDX, ax1 = Math.floorDiv(o.getX1() - 1, DISTRICT) - baseDX;
            long ay0 = Math.floorDiv(o.getY0(), DISTRICT) - baseDY, ay1 = Math.floorDiv(o.getY1() - 1, DISTRICT) - baseDY;
            for (long dy = ay0; dy <= ay1; dy++) for (long dx = ax0; dx <= ax1; dx++) touched.add(key((int) dx, (int) dy));
            nbx0 = Math.min(nbx0, o.getX0() - siteX); nbx1 = Math.max(nbx1, o.getX1() - 1 - siteX);
            nby0 = Math.min(nby0, o.getY0() - siteY); nby1 = Math.max(nby1, o.getY1() - 1 - siteY);
        }
        purchasesSeen = bought.size();
        landVersion++;
        changes++;
        for (long k : touched) {
            int dx = (int) (k >> 32), dy = (int) k;
            int own = ownership(dx, dy);
            District d = districtAt(k);
            if (d == null) {
                if (own != NONE) measureNew(dx, dy, own);
                continue;
            }
            measureRoom(d, own);
            moved(d);
        }
        sortDistricts();
        if (siteIndex != null && nbx0 <= nbx1) tallySites(siteIndex, firstNew, nbx0 - 1, nby0 - 1, nbx1 + 1, nby1 + 1);
        if (pyramid != null) pyramid = new Pyramid(this);
        return false;
    }

    /* =====================================================================
       PLACING: THE MONTH'S CHANGE, AND THE CANONICAL ALLOCATION
       ===================================================================== */

    /**
     * THE MONTH (spec-land 2.5, star 12): the land caught up, then each
     * type's change placed - new buildings into the first district with room
     * (nearest first; farms, utilities, mines and wells, the railway and the
     * car plants farthest first), removals in reverse - and the mines and
     * wells put on their sites. When the land was drawn again it answers
     * false and places nothing: the caller draws the map again canonically.
     * (How many district-types it touched is lastTouched.) Every district's
     * change is logged in the month given (logChanges(), CL3); this form
     * counts on from the last month, a harness's.
     */
    public boolean reconcile(long[] model) {
        return reconcile(model, month + 1);
    }

    /** ...in a given month, the game's: what the districts' logs date the month's changes by. */
    public boolean reconcile(long[] model, int month) {
        siteHistory.begin();
        if (syncLand()) {
            siteHistory.end(this::district, this::siteMask, month);
            return false;
        }
        if (siteIndex == null && measured) siteIndex();   // ET5: a stamp change dropped it (landmassPicture()); built once now, over the land as it stands
        this.month = month;
        nPassed = 0;
        lastOverflows = 0;
        int touched = 0;
        // The buildings first, then the roads, which follow them (0.7.72, ROADS FOLLOW THEIR BUILDINGS).
        roadShare = roadShareOf(model);
        builtInN = 0;
        builtEpoch++;
        for (int roads = 0; roads < 2; roads++) {
            for (int t = 0; t < types.length; t++) {
                // ...not the buildings at sea (0.7.91): on none of the city's dry ground, so in no district (BuildingVisual.of()'s sea flag).
                if (types[t] == null || types[t].sea() || onSites(t) || (types[t].road() != BuildingVisual.NOT_A_ROAD) != (roads == 1)) continue;
                long want = t < model.length ? model[t] : 0;
                long delta = want - have[t];
                if (delta > 0) touched += roads == 1 ? placeRoad(t, delta) : place(t, delta);
                else if (delta < 0) touched += remove(t, -delta);
            }
        }
        placeSited(model);
        advanceCursors();
        // The highways and railway to the month's counts (0.7.89): grown from their newest end, or taken back from it.
        // ...each district they change is read before the first change reaches it, so the month's changes to the plots' kinds are
        // journalled (THE RUNS DATED, batch FX7) once the shore has been laid too.
        beginJournal();
        try {
            long r0 = System.nanoTime();
            layRuns(model);
            lastRunsMs = (System.nanoTime() - r0) / 1e6;
            // ...and its works on the shore to the month's counts (0.7.97): laid at the water, or the newest taken.
            layShore(model);
        } finally {
            journalling = false;
            runs.setWitness(null);
        }
        endJournal();
        siteHistory.end(this::district, this::siteMask, month);
        syncPlanExclusions();
        // The month's changes to every district's counts, into their logs (CL3), now that everything that moves them has.
        logChanges();
        lastTouched = touched;
        // What is worked out moved: the sites drawn are drawn again (their states), the deals stand.
        int[][] states = new int[Resource.values().length][];
        for (Resource r : Resource.values()) if (r.inFields()) states[r.ordinal()] = holdingStates(r);
        if (!Arrays.deepEquals(states, lastStates)) {
            siteLists.clear();
            siteListVersion.clear();
            siteListConsulted.clear();
            siteGen++;
            lastStates = states;
            changes++;
        }
        return true;
    }

    /**
     * THE LOG (CL3): into the log of every district whose counts may have moved (logDirty), a record {month, type, change}
     * for each type whose count is not what was last logged, the types in id order, at the map's month; then what was
     * logged is its counts. A purchase's recount moves no count, so it logs none; the canonical deal, a placement or
     * removal, the campus gathered, the mines and wells put on their sites and the runs' and the shore's all do, and are
     * records here, in one place.
     */
    void logChanges() {
        logChanges(false);
    }

    /** ...of every district, dirty or not (all): what a sidecar is written after, so a count moved by hand (a harness's) is a record too and what is written always adds up. */
    void logChanges(boolean all) {
        // GT1: a month's change moves a few hundred of a city of billions' 29,000 districts, and the walk through all of them to read a flag was a
        // third of the month (10 billion people, MapCheck 5): add() queues each district it dirties, and only those are read, unless a bulk
        // change (a new district, the canonical deal) left every district dirty (logAll). The districts' logs are independent, so the order is not.
        if (all || logAll) {
            for (District d : districts) logOne(d, all, false);
            logAll = false;
        } else {
            for (int i = 0; i < logQueue.size(); i++) logOne(logQueue.get(i), false, true);
        }
        logQueue.clear();
    }

    /** The districts add() dirtied since logChanges() last ran, each once, in the order they first moved. */
    private final List<District> logQueue = new ArrayList<>();

    /** Whether the next logChanges() reads every district: a new district starts dirty and the canonical deal dirties all, and neither passes through add(). */
    private boolean logAll = true;

    /**
     * District d's change since it was logged, into its log (a district not dirty is passed unless `all`). `queued`: d came from the logQueue, so
     * only the types add() touched can differ from what was logged (District.touch()), and only those are read; else every type is compared.
     */
    private void logOne(District d, boolean all, boolean queued) {
        if (!all && !d.logDirty) return;
        d.logDirty = false;
        int[] counts = d.counts, was = d.logged;
        int touched = d.touchedN;
        d.touchedN = 0;
        if (was == null) {
            boolean any = false;
            for (int t = 0; t < counts.length; t++) {
                if (counts[t] == 0) continue;
                any = true;
                d.logAdd(month, t, counts[t]);
            }
            if (any) d.logged = counts.clone();
        } else if (queued && touched >= 0) {
            // ...a district a month changed in a type or two: those types, in id order, and not its two arrays of 200 compared.
            int[] tt = d.touched;
            for (int a = 1; a < touched; a++) {
                int v = tt[a], b = a - 1;
                while (b >= 0 && tt[b] > v) { tt[b + 1] = tt[b]; b--; }
                tt[b + 1] = v;
            }
            for (int a = 0; a < touched; a++) {
                int t = tt[a];
                if (counts[t] == was[t]) continue;
                d.logAdd(month, t, counts[t] - was[t]);
                was[t] = counts[t];
            }
        } else {
            // ...a few types of the 200 moved: found by the vectorised compare, not a pass over them all.
            for (int from = 0, i; (i = Arrays.mismatch(counts, from, counts.length, was, from, was.length)) >= 0; ) {
                int t = from + i;
                d.logAdd(month, t, counts[t] - was[t]);
                from = t + 1;
            }
            System.arraycopy(counts, 0, was, 0, counts.length);
        }
    }

    /** Every district's whole log becomes one batch in today's order after a canonical deal or a square city's construction. */
    private void batchLogs() {
        for (District d : districts) {
            d.firstBatch = d.logN;
            d.excludeBatch = d.excludeMonth.length;
        }
    }

    /** How many changes the map has taken since it was drawn - a district's count, a purchase measured, a site's state: what the view stamps its tiles again on (MapTiles). Only grows. */
    private long changes;

    /** How many changes the map has taken since it was drawn: when it moves, a view stamps the tiles it shows again (batch J4). */
    public long changes() { return changes; }

    /**
     * A map drawn away from the screen's thread, on a copy of the land
     * (Game.MapDraft, batch J4), bound to the city's own land and what
     * remains of its resources before it is kept: the copy was the land as
     * it stood, field for field, so every district, site and count drawn on
     * it stands; a purchase made since is the next reconcile()'s to measure.
     */
    void rebind(CityLand live, Function<Resource, double[]> liveRemaining) {
        this.land = live;
        this.remaining = liveRemaining;
        changes++;
    }

    /** Each resource's holdings' states at the last month: when they move, the sites are drawn again. */
    private int[][] lastStates;

    /** How many district-types the last month's change touched. */
    int lastTouched;

    /** How long the last month's runs took to lay, in ms (0.7.89): a harness's. */
    double lastRunsMs;

    /* ---------------------------------------------------------------------
       ROADS FOLLOW THEIR BUILDINGS (0.7.72, batch N3)

       Jerus: "every building is near a road". 0.7.64 placed a road as it
       placed a house, into the first district with room for it: a district
       a road's 46 plots no longer fitted went on taking houses, so the
       playtest's districts ran from 30% road to none at all (month 4,000:
       three districts, 34,000 plots of buildings, no road). Now a building
       goes only where its district keeps room for the road its buildings
       need at the city's share (roadShare: the model's road plots over its
       other plots this month), and the month's new roads go, one by one, to
       the district whose buildings lack road the most.
       --------------------------------------------------------------------- */

    /** The city's road plots for each plot of its other buildings, this month: its roads' whole plots over everything else's (0 with no road). */
    private double roadShare;

    /** The model's road plots over its other whole plots. */
    double roadShareOf(long[] model) {
        double road = 0, other = 0;
        for (int t = 0; t < types.length && t < model.length; t++) {
            if (types[t] == null || model[t] <= 0 || types[t].sea()) continue;
            double c = model[t] * (double) BuildingVisual.cells(types[t]);
            if (types[t].road() != BuildingVisual.NOT_A_ROAD) road += c; else other += c;
        }
        return other > 0 ? road / other : 0;
    }

    /** How many buildings of `each` whole plots district d has room for, keeping room for the road they and its buildings need at the city's share: k with k x each plus the road short of share(d's other plots + k x each) no more than its free plots. */
    long buildingRoom(District d, long each) {
        long free = d.freeCells();
        if (each <= 0) return Long.MAX_VALUE;
        // GT1: most of a walk's steps are districts too full for the size, and a district with fewer free plots than the size has room for none (free / each is under 1 by more than the 1e-9 below) - no divisions.
        if (free < each) return 0;
        double other = d.usedCells - d.usedRoad;
        double k = Math.min(free / (double) each, (free + d.usedRoad - roadShare * other) / (each * (1 + roadShare)));
        return Math.max(0, (long) Math.floor(k + 1e-9));
    }

    /** Whether district d has room for one more of type t, as the month places it (MapCheck 2 asks). */
    boolean hasRoomFor(District d, int t) {
        long each = BuildingVisual.cells(types[t]);
        return types[t].road() != BuildingVisual.NOT_A_ROAD ? d.freeRoad() >= each : buildingRoom(d, each) >= 1;
    }

    /** The road a district's buildings lack, in plots, at the city's share: share x its other plots less its road plots. */
    double roadLacking(District d) {
        return roadShare * (d.usedCells - d.usedRoad) - d.usedRoad;
    }

    /** The districts the month's new buildings went into, by index, the first change to each in order (ROADS FOLLOW THEIR BUILDINGS): where its new roads are looked for, so a month's work stays with the districts it changes. */
    private int[] builtInAt = new int[64];
    private int builtInN;

    /** The month builtInAt was started in (a count of reconcile()s): a district stands in it when its builtAt is this (GT1: a hash set of the month's districts made a month's first change a hash and a node for each). */
    private int builtEpoch = 1;

    /** Places n more roads of type t, one at a time: each into the district, of those the month's buildings went into, whose buildings lack road the most and that has room for it inside its tiles' edge rings, the nearer on a tie; the rest as a building is placed. */
    private int placeRoad(int t, long n) {
        long each = BuildingVisual.cells(types[t]);
        lackN = 0;
        keepFree();
        long[] fits = freeRoadOf;
        for (int q = 0; q < builtInN; q++) {
            int at = builtInAt[q];
            // ...most have no room for the road at all: read from the array, not the district (GT1).
            if (fits[at] < each) continue;
            District d = districts.get(at);
            double lack = roadLacking(d);
            if (lack > 0 && d.freeRoad() >= each) lackAdd(lack, d.index);
        }
        // Made a heap at once (each parent sifted down, the last first): the same first entry at every poll as entries
        // pushed one by one gave - the order is strict - in about a sixth of the steps for a month's two thousand.
        for (int k = (lackN >>> 1) - 1; k >= 0; k--) lackDown(k);
        int touched = 0;
        while (n > 0 && lackN > 0) {
            District d = districts.get(lackPoll());
            if (d.freeRoad() < each) continue;
            add(d, d.index, t, 1);
            n--;
            touched++;
            double lack = roadLacking(d);
            if (lack > 0 && d.freeRoad() >= each) lackPush(lack, d.index);
        }
        return n > 0 ? touched + place(t, n) : touched;
    }

    /*
     * THE LACKING HEAP (0.7.94, batch RD7): placeRoad()'s districts, the one
     * whose buildings lack road the most first, the lower index on a tie -
     * the order the PriorityQueue it replaces kept, entry for entry (no two
     * entries tie: a district is in it once). Its own heap of two arrays, so
     * a month makes no entry objects, and the JDK's queue code, which the
     * city's runs and others share with their own orders, is not compiled
     * for one order and given up for another in the middle of a month.
     */
    private double[] lackOf = new double[64];
    private int[] lackAt = new int[64];
    private int lackN;

    /** Whether heap entry i comes before entry j: more lacking, then the lower index. */
    private boolean lackFirst(int i, int j) {
        double a = lackOf[i], b = lackOf[j];
        return a != b ? Double.compare(b, a) < 0 : lackAt[i] < lackAt[j];
    }

    /** An entry added at the end, the heap not kept (placeRoad() makes it a heap after). */
    private void lackAdd(double lack, int index) {
        if (lackN == lackOf.length) { lackOf = Arrays.copyOf(lackOf, lackN * 2); lackAt = Arrays.copyOf(lackAt, lackN * 2); }
        lackOf[lackN] = lack;
        lackAt[lackN] = index;
        lackN++;
    }

    private void lackPush(double lack, int index) {
        lackAdd(lack, index);
        int k = lackN - 1;
        while (k > 0) {
            int up = (k - 1) >>> 1;
            if (!lackFirst(k, up)) break;
            lackSwap(k, up);
            k = up;
        }
    }

    /** The first entry's district index, taken off the heap. */
    private int lackPoll() {
        int top = lackAt[0];
        lackN--;
        if (lackN > 0) {
            lackOf[0] = lackOf[lackN];
            lackAt[0] = lackAt[lackN];
            lackDown(0);
        }
        return top;
    }

    /** Entry k sifted down to its place below. */
    private void lackDown(int k) {
        while (true) {
            int l = 2 * k + 1, r = l + 1, m = k;
            if (l < lackN && lackFirst(l, m)) m = l;
            if (r < lackN && lackFirst(r, m)) m = r;
            if (m == k) return;
            lackSwap(k, m);
            k = m;
        }
    }

    private void lackSwap(int i, int j) {
        double a = lackOf[i]; lackOf[i] = lackOf[j]; lackOf[j] = a;
        int b = lackAt[i]; lackAt[i] = lackAt[j]; lackAt[j] = b;
    }

    /** Places n more of type t: into the first districts with room for its whole plots in its direction (a road's inside its tiles' edge rings; since 0.7.72 a building's keeping room for its road, buildingRoom()), the rest into the district with the most room left (0.7.64; the outermost before, which can be a district of water holding only sites). */
    private int place(int t, long n) {
        boolean out = types[t].outer(), road = types[t].road() != BuildingVisual.NOT_A_ROAD;
        long each = BuildingVisual.cells(types[t]);
        int touched = 0;
        // THE CAMPUS (0.7.97): a refinery unit first into the district holding the most of the refinery's ground, while it has
        // room - and since 0.8.0 each processing industry's works into its own campus (BuildingVisual.Type.campusGroup()).
        if (types[t].campusGroup() > BuildingVisual.NO_GROUP) {
            District c = campusDistrict(types[t].campusGroup());
            long k = c == null ? 0 : Math.min(n, buildingRoom(c, each));
            if (k > 0) {
                add(c, c.index, t, k);
                n -= k;
                touched++;
            }
            if (n <= 0) return touched;
        }
        int i = out ? outerCursor : innerCursor, kind = (out ? 2 : 0) | (road ? 1 : 0), first = -2;
        if (each > 0) i = passed(kind, each, i);
        keepFree();
        long[] fits = road ? freeRoadOf : freeOf, tree = road ? roadTree : freeTree;
        while (n > 0 && i >= 0 && i < districts.size()) {
            // A district with fewer free plots than the building takes has room for none (GT1: read from the array, not the district):
            // the walk goes on to the next with room, in the room tree (UP8), the end of the districts when none has.
            if (each > 0 && fits[i] < each) {
                i = out ? lastAtLeast(tree, i, each) : firstAtLeast(tree, i, each);
                continue;
            }
            District d = districts.get(i);
            long room = each > 0 ? (road ? d.freeRoad() / each : buildingRoom(d, each)) : n;
            long k = Math.min(n, room);
            if (k > 0) {
                if (first == -2) first = i;
                add(d, i, t, k);
                n -= k;
                touched++;
            }
            if (n > 0) i += out ? -1 : 1;
        }
        if (each > 0) notePassed(kind, each, first != -2 ? first : i);
        // Small homes round up to a plot in the normal deal. Use the spare owned ground before putting them all on one band's carry.
        if (n > 0 && types[t].cls() == BuildingVisual.HOME && each == 1 && types[t].plots() < each) {
            for (int at = 0; at < districts.size() && n > 0; at++) {
                District d = districts.get(at);
                long room = (long) Math.floor(d.owned - Math.max(d.usedCells, d.used()) - Math.max(0, roadLacking(d)));
                long k = Math.min(n, Math.max(0, room));
                if (k == 0) continue;
                add(d, at, t, k);
                n -= k;
                touched++;
            }
        }
        if (n > 0) {
            District most = roomiest();
            add(most, most.index, t, n);
            touched++;
            lastOverflows++;
        }
        return touched;
    }

    /*
     * WALKS PASSED (0.7.94, batch RD7). Within a month's change a district's
     * room only shrinks while buildings are added (roadShare stands for the
     * month), and a district with no room for a size has none for a larger
     * one (buildingRoom() and freeRoad() / size fall as the size grows). So
     * the districts a walk of place() found no room in - from the cursor to
     * the first with room, or to the end - have none for a walk of the same
     * kind (inward or outward, a road or not) of that size or larger, from a
     * cursor that has not moved back: it starts past them. Forgotten at each
     * month and whenever anything is taken away (add() with k < 0, which
     * moves the cursors back too). The same districts take the same counts;
     * at 10 billion the month's first change walked about 38,000 districts.
     */
    private long[] passedSize = new long[32];
    private int[] passedTo = new int[32], passedKind = new int[32];
    private int nPassed;

    /** Where a walk of `kind` for buildings of `each` plots from cursor i may start (WALKS PASSED). */
    private int passed(int kind, long each, int i) {
        boolean out = (kind & 2) != 0;
        for (int k = 0; k < nPassed; k++) {
            if (passedKind[k] != kind || passedSize[k] > each) continue;
            i = out ? Math.min(i, passedTo[k]) : Math.max(i, passedTo[k]);
        }
        return i;
    }

    /** A walk of `kind` for `each` plots found no room before district index `to` (WALKS PASSED). */
    private void notePassed(int kind, long each, int to) {
        boolean out = (kind & 2) != 0;
        for (int k = 0; k < nPassed; k++) {
            if (passedKind[k] != kind || passedSize[k] != each) continue;
            passedTo[k] = out ? Math.min(passedTo[k], to) : Math.max(passedTo[k], to);
            return;
        }
        if (nPassed == passedSize.length) {
            passedSize = Arrays.copyOf(passedSize, nPassed * 2);
            passedTo = Arrays.copyOf(passedTo, nPassed * 2);
            passedKind = Arrays.copyOf(passedKind, nPassed * 2);
        }
        passedSize[nPassed] = each;
        passedTo[nPassed] = to;
        passedKind[nPassed] = kind;
        nPassed++;
    }

    /*
     * THE CAMPUS (0.7.97, batch O13; docs/studies/spec-oil.md 2.12, the
     * research's Q11: "the refinery is drawn as a campus"). The refinery's
     * units - its crude units and conversion units
     * (BuildingVisual.Type.campus()) - were placed as any industry, into the
     * first district with room, so Jerus's sixteen stood in five districts. Now
     * a unit goes first to the district already holding the most of the
     * refinery's ground, while it has room (place()), and the district's plan
     * packs them together, first of its industry (DistrictPlan's THE CAMPUS);
     * drawn canonically, the whole refinery goes to the first district with
     * room for all of it, before the rest is shared (allocate()). What no
     * campus district has room for goes as any industry. Nothing placed moves,
     * but once: a map read from a sidecar older than FORMAT 6 (0.7.96's and
     * before) has its refinery gathered into its campus district as it is read,
     * while it has room (gatherCampus(), star O13-1) - the picture shifts once,
     * as FORMAT 4's did.
     */

    /*
     * EVERY INDUSTRY'S CAMPUS (0.8.0, batch I14; spec-materials 5's I14 row:
     * "the works as O13's campus"). The refinery's rule, for each group of
     * BuildingVisual's - the refinery's units, then Iron & Steel's,
     * Cement & Concrete's, Copper Refining's and Wood Products' works: a
     * works first into the district holding the most of its group's ground
     * while it has room, the plan packing its group in touching cells; drawn
     * canonically, a group whole into the first district with room for all
     * of it - the refinery's into the roomiest when none has, as before, and
     * a works group shared as any industry, so a city of ten billion is not
     * poured into one district. Iron & Steel's arc furnaces and mini-mills,
     * on every map before, are drawn in its colours but not gathered
     * (BuildingVisual.NOT_GATHERED), and only the refinery is gathered from
     * an older sidecar (gatherCampus()): nothing else placed moves.
     */

    /** The most districts a works group's units may stand across, in the map's order, and still have a campus a new one goes to first: 64 (0.8.0) - past it, a city whose works of a group stand in every district (a city of billions) places them as any industry, and a month does not read every district for the one holding the most. The refinery's has no bound, as before. */
    static final int CAMPUS_REACH = 64;

    /** Each group's types, by id: worked out once a table. */
    private int[][] campusTypes;

    private int[] campusTypes(int g) {
        if (campusTypes == null) {
            int[][] all = new int[BuildingVisual.GROUPS][];
            for (int q = 0; q < BuildingVisual.GROUPS; q++) {
                int n = 0;
                for (BuildingVisual.Type ty : types) if (ty != null && ty.campusGroup() == q && q > BuildingVisual.NO_GROUP) n++;
                int[] out = new int[n];
                n = 0;
                for (int u = 0; u < types.length; u++) if (types[u] != null && types[u].campusGroup() == q && q > BuildingVisual.NO_GROUP) out[n++] = u;
                all[q] = out;
            }
            campusTypes = all;
        }
        return campusTypes[g];
    }

    /** The refinery's unit types, by id. */
    private int[] campusTypes() {
        return campusTypes(BuildingVisual.REFINERY);
    }

    /** The refinery's ground in district d, in the whole plots its units are drawn on. */
    long campusCells(District d) {
        return campusCells(d, BuildingVisual.REFINERY);
    }

    /** ...a group's (0.8.0). */
    long campusCells(District d, int g) {
        long c = 0;
        int[] cells = BuildingVisual.cellsById(types);
        for (int u : campusTypes(g)) c += (long) d.counts[u] * cells[u];
        return c;
    }

    /** The district holding the most of the refinery's ground, the nearer on a tie; null when it has none. Looks only between the districts holding a unit (lo, hi). */
    District campusDistrict() {
        return campusDistrict(BuildingVisual.REFINERY);
    }

    /** ...of a group's (0.8.0). */
    District campusDistrict(int g) {
        int from = Integer.MAX_VALUE, to = -1;
        for (int u : campusTypes(g)) {
            if (hi[u] < 0) continue;
            from = Math.min(from, lo[u]);
            to = Math.max(to, hi[u]);
        }
        // ...a works group spread over more than CAMPUS_REACH districts has no campus: it is placed as any industry (0.8.0).
        if (g != BuildingVisual.REFINERY && to - from + 1 > CAMPUS_REACH) return null;
        District best = null;
        long most = 0;
        for (int i = Math.max(0, from); i <= to && i < districts.size(); i++) {
            long c = campusCells(districts.get(i), g);
            if (c > most) { most = c; best = districts.get(i); }
        }
        return best;
    }

    /** The refinery's units in other districts moved into its campus district while it has room, the largest kinds first, then by district in the map's order (a sidecar older than FORMAT 6, read). How many moved. */
    int gatherCampus() {
        District c = campusDistrict();
        if (c == null) return 0;
        int moved = 0;
        int[] kinds = campusTypes().clone();
        Integer[] boxed = new Integer[kinds.length];
        for (int k = 0; k < kinds.length; k++) boxed[k] = kinds[k];
        Arrays.sort(boxed, (a, b) -> BuildingVisual.cells(types[a]) != BuildingVisual.cells(types[b])
                ? Integer.compare(BuildingVisual.cells(types[b]), BuildingVisual.cells(types[a])) : Integer.compare(a, b));
        for (int u : boxed) {
            long each = BuildingVisual.cells(types[u]);
            for (int i = 0; i < districts.size(); i++) {
                District d = districts.get(i);
                if (d == c || d.counts[u] <= 0) continue;
                long k = Math.min(d.counts[u], buildingRoom(c, each));
                if (k <= 0) break;
                add(d, i, u, -k);
                add(c, c.index, u, k);
                moved += (int) k;
            }
        }
        if (moved > 0) rangeTypes();
        return moved;
    }

    /** The district with the most room left, the nearer on a tie: where what no district has room for goes, to be drawn smaller there. */
    District roomiest() {
        if (districts.isEmpty()) return home();
        keepFree();
        return districts.get(leftmostMax(freeTree));
    }

    /** Takes n of type t away: an inner type from the outermost district holding it in, an outer type from the innermost out. */
    private int remove(int t, long n) {
        boolean out = types[t].outer();
        int touched = 0;
        if (hi[t] < 0) return 0;
        int i = out ? lo[t] : hi[t];
        while (n > 0 && i >= 0 && i < districts.size()) {
            District d = districts.get(i);
            int k = (int) Math.min(n, d.counts[t]);
            if (k > 0) {
                add(d, i, t, -k);
                n -= k;
                touched++;
            }
            if (n > 0) i += out ? 1 : -1;
        }
        // The range shrinks to the districts still holding it.
        while (lo[t] <= hi[t] && lo[t] < districts.size() && districts.get(lo[t]).counts[t] == 0) lo[t]++;
        while (hi[t] >= lo[t] && hi[t] >= 0 && districts.get(hi[t]).counts[t] == 0) hi[t]--;
        if (lo[t] > hi[t]) { lo[t] = Integer.MAX_VALUE; hi[t] = -1; }
        return touched;
    }

    /** Adds k (negative to take away) of type t to the district at index i, keeping its ground and plots used, the running total, the type's range, the cursors and the pyramid. */
    private void add(District d, int i, int t, long k) {
        add(d, i, t, k, false);
    }

    /** ...a mine or well on a site (sited) taking its whole plots too: its site is its ground, the land the model gives it. */
    private void add(District d, int i, int t, long k, boolean sited) {
        d.counts[t] += (int) k;
        have[t] += k;
        if (k > 0 && types[t].road() == BuildingVisual.NOT_A_ROAD && d.builtAt != builtEpoch) {
            d.builtAt = builtEpoch;
            if (builtInN == builtInAt.length) builtInAt = Arrays.copyOf(builtInAt, builtInN * 2);
            builtInAt[builtInN++] = d.index;
        }
        d.usedHalf += k * 2 * types[t].sqFt();
        d.usedCells += k * BuildingVisual.cells(types[t]);
        if (types[t].road() != BuildingVisual.NOT_A_ROAD) d.usedRoad += k * BuildingVisual.cells(types[t]);
        moved(d);
        d.touch(t);
        if (!d.logDirty) {
            d.logDirty = true;
            logQueue.add(d);
        }
        changes++;
        if (k > 0) {
            if (i < lo[t]) lo[t] = i;
            if (i > hi[t]) hi[t] = i;
        } else {
            if (i < innerCursor) innerCursor = i;
            if (i > outerCursor) outerCursor = i;
            // Room grew: what the month's walks passed is passed no longer (WALKS PASSED).
            nPassed = 0;
        }
        if (pyramid != null) pyramid.add(d, t, k);
    }

    /** The ground a district's buildings use, in half square feet: each type's count x its land, twice. */
    long usedOf(District d) {
        long u = 0;
        for (int t = 0; t < types.length; t++) if (d.counts[t] != 0 && types[t] != null) u += d.counts[t] * 2 * types[t].sqFt();
        return u;
    }

    /** The road plots a district holds. */
    long roadOf(District d) {
        long u = 0;
        for (int t = 0; t < types.length; t++) {
            if (d.counts[t] != 0 && types[t] != null && types[t].road() != BuildingVisual.NOT_A_ROAD) u += d.counts[t] * (long) BuildingVisual.cells(types[t]);
        }
        return u;
    }

    /** The whole plots a district's buildings and roads are drawn on, a mine or well on its site taking its own. */
    long cellsOf(District d) {
        long u = 0;
        for (int t = 0; t < types.length; t++) if (d.counts[t] != 0 && types[t] != null) u += d.counts[t] * (long) BuildingVisual.cells(types[t]);
        return u;
    }

    /**
     * THE CANONICAL ALLOCATION (spec-land 2.5): the mines and wells on their
     * sites first (0.7.64), then the city's footprint F, in the whole plots
     * it is drawn on, shared inner first - each district its share of F,
     * min(its room, what is left) / F - and each type in that proportion in
     * every district, rounded down, its remainder to the districts with the
     * largest remainders (the nearer on a tie) that have room for one - the
     * largest kinds first - and the rest to the district with the most room
     * left. Exact.
     */
    private void allocate(long[] counts) {
        int n = districts.size();
        // The mines and wells first, on their sites: their ground is theirs before the rest is shared (0.7.64).
        placeSited(counts);
        long[] used = new long[n];
        for (int i = 0; i < n; i++) used[i] = cellsOf(districts.get(i));
        // THE CAMPUS (0.7.97): the refinery whole, into the first district with room for all of it (the roomiest when none
        // has), before the rest is shared - as the mines' ground is theirs first; since 0.8.0 each works group too, shared as
        // any industry when no district has room for it whole (EVERY INDUSTRY'S CAMPUS).
        boolean[] gathered = new boolean[types.length];
        for (int g = BuildingVisual.REFINERY; g < BuildingVisual.GROUPS; g++) {
            long campus = 0;
            for (int u : campusTypes(g)) if (u < counts.length && counts[u] > 0) campus += counts[u] * (long) BuildingVisual.cells(types[u]);
            if (campus <= 0 || n <= 0) continue;
            int at = -1;
            for (int i = 0; i < n && at < 0; i++) if (districts.get(i).room() - used[i] >= campus) at = i;
            if (at < 0 && g != BuildingVisual.REFINERY) continue;
            if (at < 0) {
                at = 0;
                for (int i = 1; i < n; i++) if (districts.get(i).room() - used[i] > districts.get(at).room() - used[at]) at = i;
            }
            for (int u : campusTypes(g)) {
                gathered[u] = true;
                if (u >= counts.length || counts[u] <= 0) continue;
                districts.get(at).counts[u] += (int) counts[u];
                have[u] = counts[u];
            }
            used[at] += campus;
        }
        double total = 0;
        for (int t = 0; t < types.length; t++) {
            if (types[t] == null || onSites(t) || types[t].sea() || gathered[t] || t >= counts.length) continue;
            total += counts[t] * (double) BuildingVisual.cells(types[t]);
        }
        double[] share = new double[n];
        double left = total;
        for (int i = 0; i < n && left > 0; i++) {
            double take = Math.min(Math.max(0, districts.get(i).room() - used[i]), left);
            share[i] = total > 0 ? take / total : 0;
            left -= take;
        }
        if (n > 0 && total > 0 && left > 0) share[n - 1] += left / total;
        if (n > 0 && total <= 0) share[0] = 1;
        long[] keys = new long[n];
        // The roads, then the largest kinds first, so a district's room left for a kind's remainders is what those
        // before it left.
        int[] ranked = BuildingVisual.rankedTypes(types);
        int[] order = new int[types.length];
        int no = 0;
        for (int t = 0; t < types.length; t++) if (types[t] != null && types[t].road() != BuildingVisual.NOT_A_ROAD) order[no++] = t;
        // ...the railway's lines with them (0.7.72: drawn as track, not ranked as buildings).
        for (int t = 0; t < types.length; t++) if (types[t] != null && types[t].track()) order[no++] = t;
        for (int t : ranked) order[no++] = t;
        for (int oi = 0; oi < no; oi++) {
            int t = order[oi];
            if (types[t] == null || onSites(t) || gathered[t] || t >= counts.length || counts[t] <= 0) continue;
            long c = counts[t], given = 0, each = BuildingVisual.cells(types[t]);
            int m = 0;
            for (int i = 0; i < n; i++) {
                if (share[i] <= 0) continue;
                double q = c * share[i];
                long whole = (long) Math.floor(q);
                double rem = q - whole;
                if (whole > 0) districts.get(i).counts[t] += (int) whole;
                used[i] += whole * each;
                given += whole;
                // Largest remainder first, then the nearer district: the remainder in the high bits.
                keys[m++] = ((long) ((1 - rem) * (1L << 30)) << 32) | i;
            }
            long extra = c - given;
            if (extra > 0) {
                // ...to the districts with the largest remainders that have room for one (0.7.64: a district is never
                // given more than its plots by a remainder), the rest to the one with the most room left.
                Arrays.sort(keys, 0, m);
                for (int k = 0; k < m && extra > 0; k++) {
                    int i = (int) (keys[k] & 0xffffffffL);
                    if (used[i] + each > districts.get(i).room()) continue;
                    districts.get(i).counts[t]++;
                    used[i] += each;
                    extra--;
                }
                while (extra > 0) {
                    int best = 0;
                    for (int i = 1; i < n; i++) if (districts.get(i).room() - used[i] > districts.get(best).room() - used[best]) best = i;
                    districts.get(best).counts[t]++;
                    used[best] += each;
                    extra--;
                }
            }
            have[t] = c;
        }
        for (District d : districts) {
            d.usedHalf = usedOf(d);
            d.usedCells = cellsOf(d);
            d.usedRoad = roadOf(d);
            moved(d);
            // ...every district's counts were dealt here, directly: all are to be logged.
            d.logDirty = true;
            logAll = true;
        }
        rangeTypes();
        innerCursor = 0;
        outerCursor = districts.size() - 1;
        advanceCursors();
        pyramid = new Pyramid(this);
    }

    /* =====================================================================
       MINES AND WELLS ON THEIR SITES (spec-land 2.4, 2.5)

       Every owned site of a SITED resource, by holding - the centre, then
       each purchase - and by district. A site's holding is its field's: the
       one holding the field's centre, which owns the field whole wherever
       its sites lie (CityLand, THE FIELDS IN A PIECE OF GROUND; from 0.7.58
       to 0.7.63 the one holding the site's own centre). The mines and wells of a type go to
       the first sites in acquisition order whose holding is not worked out,
       then the worked-out ones in the same order; within a holding, the
       districts nearest first. More of them than sites are drawn in the
       founding site's district with no site under them.
       ===================================================================== */

    /** Every owned site of the SITED resources: per resource and holding, the districts holding them, nearest first, and how many in each. */
    static final class SiteIndex {
        /** [resource][holding]: the districts, and the sites in each. */
        District[][][] where;
        int[][][] how;
        /** The tallies they are read from: [resource] then holding, district to sites. */
        final List<List<Map<District, int[]>>> tally = new ArrayList<>();
    }

    /** The holding a plot (dx, dy) from the site lies in: 0 the centre, k the k-th purchase, -1 none - the grid's owner (spec-grid 2.4). */
    int holdingOf(long dx, long dy) {
        return land.holdingOf(siteX + dx, siteY + dy);
    }

    /** The fields of a resource that reach into a box of plots: the world's as the city sees them (CityLand.fieldsIn(): its old world's ground's own, 0.7.99), and a converted centre's legacy iron field. */
    private List<Deposit> fieldsNear(Resource r, double bx0, double by0, double bx1, double by1) {
        List<Deposit> out = new ArrayList<>();
        double reach = Deposit.mostReach(r);
        for (int cell : CityLand.cellsUnder(bx0 - reach, by0 - reach, bx1 + reach, by1 + reach)) {
            for (Deposit d : land.fieldsIn(cell, r)) {
                double o = d.reach();
                if (d.x() + o < bx0 || d.x() - o > bx1 || d.y() + o < by0 || d.y() - o > by1) continue;
                out.add(d);
            }
        }
        if (r == Resource.IRON && land.legacySites() > 0 && land.legacyX() >= 0) {
            Deposit legacy = legacyField();
            double o = legacy.reach();
            if (!(legacy.x() + o < bx0 || legacy.x() - o > bx1 || legacy.y() + o < by0 || legacy.y() - o > by1)) out.add(legacy);
        }
        return out;
    }

    /** A converted centre's legacy iron field, as a field of its sites at its plot (cell -1). */
    Deposit legacyField() {
        int n = Math.min(World.LEGACY_MAX_SITES, land.legacySites());
        return new Deposit(Resource.IRON, -1, 0, land.legacyX(), land.legacyY(), n, land.centreAmount(Resource.IRON));
    }

    /**
     * The site index: every owned site of the SITED resources by holding and
     * district, built with the map and extended by each purchase (a new
     * holding's sites are those of the fields centred on its ground, wherever
     * they lie). A district holding sites but no plot of dry ground is
     * added, wet.
     */
    SiteIndex siteIndex() {
        if (siteIndex == null) {
            siteIndex = new SiteIndex();
            double[] box = ownedBox();
            for (District d : districts) { Arrays.fill(d.sites, 0); d.siteFirst = Integer.MAX_VALUE; }
            tallySites(siteIndex, 0, box[0], box[1], box[2], box[3]);
        }
        return siteIndex;
    }

    /**
     * Adds to the index the sites of holdings `from` on that lie in a box of
     * plots from the site, and lays its lists out again: a new index object,
     * so the walks lay themselves out again too.
     */
    private void tallySites(SiteIndex ix, int from, double bx0, double by0, double bx1, double by1) {
        int holdings = 1 + land.purchases().size();
        boolean added = false;
        // A purchase's fields go whole (0.7.64), so their sites can lie past
        // the districts under its rectangle, which syncLand() recounted: the
        // others they lie in are drawn again too.
        java.util.Set<District> redraw = from > 0 ? new java.util.LinkedHashSet<>() : null;
        for (int k = 0; k < SLOTS; k++) {
            if (ix.tally.size() <= k) ix.tally.add(new ArrayList<>());
            List<Map<District, int[]>> m = ix.tally.get(k);
            while (m.size() < holdings) m.add(new HashMap<>());
        }
        for (Resource r : SITED) {
            if (!r.inFields()) continue;
            for (Deposit f : fieldsNear(r, siteX + bx0, siteY + by0, siteX + bx1, siteY + by1)) {
                // ...each field's sites in the slot of its type (0.8.0): a hematite field's for the hematite mines.
                int k = slotOf(r, f.type());
                if (k < 0) continue;
                List<Map<District, int[]>> m = ix.tally.get(k);
                double fx = f.x() - siteX, fy = f.y() - siteY;
                boolean legacy = f.cell() < 0;
                if (legacy && from > 0) continue;
                // ET5 (D9): a field centred on a plot of a landmass the city has not linked gives no site to a works - ground across the water is owned, but no works stands on it. The landmass is the model's one read of a field's (Landmasses.fieldLandmass(), the gate LandManager.freeSites() asks), so no field is drawn as a site that the model refuses, or the other way about.
                if (landmasses != null && !linkedLandmass(Landmasses.fieldLandmass(World.of(worldKey), f.x(), f.y()))) continue;
                for (int s = 0; s < f.sites(); s++) {
                    // The site's holding: its field's, whole - the one owning the field's centre plot (0.7.64) - or, for
                    // a field a converted city holds in part, the site's own (CityLand.siteHolding(), 0.7.67).
                    int h = land.siteHolding(f, s);
                    if (h < from) continue;
                    double[] at = f.siteAt(s);
                    double sx = fx + at[0], sy = fy + at[1];
                    int ddx = (int) (Math.floorDiv(siteX + (long) Math.floor(sx), DISTRICT) - baseDX);
                    int ddy = (int) (Math.floorDiv(siteY + (long) Math.floor(sy), DISTRICT) - baseDY);
                    District d = districtAt(key(ddx, ddy));
                    if (d == null) {
                        d = newDistrict(ddx, ddy);
                        d.tileFree = new short[TILES];
                        d.tileInner = new short[TILES];
                        added = true;
                    }
                    d.sites[k]++;
                    m.get(h).computeIfAbsent(d, x -> new int[1])[0]++;
                    if (h < d.siteFirst) d.siteFirst = h;
                    if (redraw != null) redraw.add(d);
                }
            }
        }
        if (redraw != null) for (District d : redraw) moved(d);
        if (added) {
            sortDistricts();
            if (pyramid != null) pyramid = new Pyramid(this);
        } else {
            // MB1: a site of an older holding than the ground a district was ranked by (a load, a first tally) moves its rank: the chain is cut again. A rank falls so only on those, never in a session.
            for (District d : districts) {
                if (rankOf(d) != d.chainRank) { rebuildChain(); break; }
            }
        }
        SiteIndex out = new SiteIndex();
        out.tally.addAll(ix.tally);
        out.where = new District[SLOTS][holdings][];
        out.how = new int[SLOTS][holdings][];
        for (int k = 0; k < SLOTS; k++) {
            for (int h = 0; h < holdings; h++) {
                Map<District, int[]> m = out.tally.get(k).get(h);
                List<District> where = new ArrayList<>(m.keySet());
                where.sort(DISTRICT_ORDER);
                out.where[k][h] = where.toArray(new District[0]);
                out.how[k][h] = new int[where.size()];
                for (int i = 0; i < where.size(); i++) out.how[k][h][i] = m.get(where.get(i))[0];
            }
        }
        siteIndex = out;
    }

    /** The owned sites of a SITED resource on the map. */
    public long ownedSites(Resource r) {
        return ownedSites(r, null);
    }

    /** ...of one type of its fields (0.8.0, batch I14), or of all of them (null): what a works of that type may stand on. */
    public long ownedSites(Resource r, Deposit.FieldType type) {
        siteIndex();
        long n = 0;
        for (int k = 0; k < SLOTS; k++) {
            if (SLOT_RESOURCE[k] != r || (type != null && SLOT_TYPE[k] != type)) continue;
            for (District d : districts) n += d.sites[k];
        }
        return n;
    }

    /** Whether type t stands on its resource's sites (placeSited()): a site of a SITED resource, and sites to take - any other building, a site on none, placed as any building is, so the districts always sum to the counts. */
    private boolean onSites(int t) {
        return types[t] != null && types[t].site() != null && types[t].sites() > 0 && siteSlot(types[t].site()) >= 0;
    }

    /** The slot of a resource's fields of a type, or -1 (not SITED, or a type not the resource's). */
    static int slotOf(Resource r, Deposit.FieldType type) {
        for (int k = 0; k < SLOTS; k++) if (SLOT_RESOURCE[k] == r && SLOT_TYPE[k] == type) return k;
        return -1;
    }

    /** Nearest the founding site first, then north to south, west to east. */
    static final Comparator<District> DISTRICT_ORDER =
            Comparator.comparingDouble((District d) -> d.order).thenComparingInt(d -> d.dy).thenComparingInt(d -> d.dx);

    /** A holding's state for a resource from what remains in it: UNWORKED, WORKING or WORKED_OUT (one that listed none, unworked). */
    static int holdingState(double listed, double left) {
        if (listed <= 0) return TilePainter.UNWORKED;
        if (left <= 0) return TilePainter.WORKED_OUT;
        return left < listed ? TilePainter.WORKING : TilePainter.UNWORKED;
    }

    /** Each holding's state for a resource, the centre first. */
    int[] holdingStates(Resource r) {
        double[] listed = land.amountsInOrder(r);
        double[] left = remaining != null ? remaining.apply(r) : listed;
        int[] out = new int[listed.length];
        for (int h = 0; h < listed.length; h++) out[h] = holdingState(listed[h], h < left.length ? left[h] : listed[h]);
        return out;
    }

    /*
     * THE WORKS ON THEIR SITES BY TYPE (0.8.0, batch I14; spec-materials 5's
     * I14 row: "pits by sites"). Until 0.7.143 one type stood on a resource's
     * sites - the first in the table with it as its site - and every other
     * (a Large Open-Pit Mine, the magnetite mines) stood in the founding
     * site's district on none, drawn as one plain mine; coal's, stone's and
     * copper's first types were placed nowhere (the latent "districts do not
     * sum" of fixI9-notes' star 10). Now each SITED resource's types are
     * claims on its slots (SLOTS: its fields by type), laid as LandManager.
     * fits() packs them - the typed before those on ANY of its fields, the
     * larger first, then by id; ANY onto the first type's sites first - each
     * works on as many sites as its template takes (a Large Open-Pit Mine on
     * twenty, counted once, in the district of its first), a works for which
     * its slots have no whole room left in the founding site's district on
     * none. A month that moves only the last claim on its slots fills or
     * empties it from where it stood; any other move, or the land or a
     * holding's state moving, lays the resource again.
     */

    /** One slot's sites in the order works take them (layWalk()), and how far its claims have filled them. */
    private static final class Walk {
        District[] at = new District[0];
        int[] holding = new int[0], sites = new int[0];
        int length, slot;
        /** The next free site: its entry, and the sites of that entry taken. */
        int pos, partial;
        /** Its sites, and those taken. */
        long total, taken;

        long free() { return total - taken; }
    }

    /** One SITED resource's works on its sites: its slots' walks, laid against an index and its holdings' states, and each claim's works on each slot and on none. */
    private static final class Lay {
        SiteIndex ix;
        int[] states;
        /** By the resource's own slots, in SLOTS' order. */
        Walk[] walks;
        /** By claim (claims()): its works on each of the resource's slots, on none, and its count at the last month. */
        long[][] on;
        long[] over, count;
    }

    private final Lay[] lays = new Lay[SITED.length];

    /** Each SITED resource's claims (the types standing on its sites) in the order they are laid: worked out once a table. */
    private int[][] claims;

    /** A SITED resource's claims: its typed works first, by their type's slot, then those on ANY of its fields; within each the larger first (BuildingVisual.Type.sites()), then by id - first fit decreasing, as LandManager.fits() packs them. */
    int[] claims(int k) {
        if (claims == null) {
            int[][] all = new int[SITED.length][];
            for (int q = 0; q < SITED.length; q++) {
                Resource r = SITED[q];
                List<Integer> ts = new ArrayList<>();
                for (int t = 0; t < types.length; t++) if (types[t] != null && types[t].site() == r && types[t].sites() > 0) ts.add(t);
                ts.sort((a, b) -> {
                    int sa = claimSlot(a), sb = claimSlot(b);
                    if (sa != sb) return Integer.compare(sa, sb);
                    if (types[a].sites() != types[b].sites()) return Integer.compare(types[b].sites(), types[a].sites());
                    return Integer.compare(a, b);
                });
                all[q] = ts.stream().mapToInt(Integer::intValue).toArray();
            }
            claims = all;
        }
        return claims[k];
    }

    /** A claim's slot to sort by: its type's, or past every slot for ANY (or a type not its resource's). */
    private int claimSlot(int t) {
        int s = types[t].field() == null ? -1 : slotOf(types[t].site(), types[t].field());
        return s < 0 ? SLOTS : s;
    }

    /** The resource's own slots (indexes into Lay.walks) a claim stands on, in order: its type's alone, or every one for ANY. */
    private int[] slotsOf(int k, int t) {
        Resource r = SITED[k];
        int first = slotOf(r, r.typesOf().get(0)), n = r.typesOf().size();
        int s = types[t].field() == null ? -1 : slotOf(r, types[t].field());
        if (s >= 0) return new int[] { s - first };
        int[] all = new int[n];
        for (int j = 0; j < n; j++) all[j] = j;
        return all;
    }

    /** Whether claim c is the last laid on each of its slots: no later claim stands on any of them. */
    private boolean lastOnItsSlots(int k, int c) {
        int[] cl = claims(k);
        int[] mine = slotsOf(k, cl[c]);
        for (int d = c + 1; d < cl.length; d++) {
            for (int s : slotsOf(k, cl[d])) for (int m : mine) if (s == m) return false;
        }
        return true;
    }

    /**
     * Puts each SITED resource's works on its sites (spec-land 2.4, 2.5;
     * since 0.8.0 every type of them, by the type of its field and on as
     * many sites as it takes): in each slot the first sites in acquisition
     * order whose holding is not worked out, then the worked-out ones, a
     * holding's districts nearest first; those with no room in the founding
     * site's district on none. Incremental where only the last claim on its
     * slots moved (THE WORKS ON THEIR SITES BY TYPE).
     */
    private void placeSited(long[] model) {
        for (int k = 0; k < SITED.length; k++) {
            int[] cl = claims(k);
            if (cl.length == 0) continue;
            Lay lay = lays[k];
            long[] want = new long[cl.length];
            boolean any = false;
            for (int c = 0; c < cl.length; c++) {
                want[c] = cl[c] < model.length ? Math.max(0, model[cl[c]]) : 0;
                any |= want[c] > 0 || have[cl[c]] != 0;
            }
            if (lay == null && !any) continue;
            SiteIndex ix = siteIndex();
            int[] states = holdingStates(SITED[k]);
            if (lay == null || lay.ix != ix || !Arrays.equals(lay.states, states)) {
                relay(k, ix, states, want);
                continue;
            }
            int moved = -1, how = 0;
            for (int c = 0; c < cl.length; c++) if (want[c] != lay.count[c]) { moved = c; how++; }
            if (how == 0) continue;
            if (how == 1 && lastOnItsSlots(k, moved)) restand(k, lay, moved, want[moved]);
            else relay(k, ix, states, want);
        }
        sitedPlaced = true;
    }

    /** Lays a resource's works on its sites again: every one of its types taken off the map, then each claim in order on its slots' walks from their first site. */
    private void relay(int k, SiteIndex ix, int[] states, long[] want) {
        int[] cl = claims(k);
        Resource r = SITED[k];
        int first = slotOf(r, r.typesOf().get(0)), n = r.typesOf().size();
        Lay old = lays[k];
        if (old != null) {
            for (Walk w : old.walks) {
                for (int e = 0; e < w.length; e++) {
                    siteHistory.changed(w.at[e]);
                    siteExclusionDirty.add(w.at[e]);
                    // DM2-B: a district whose runs are taken off moves its version, as markRun()'s writes do: its sites' list (siteList()) and
                    // every plan whose frame it is in (ownKey()) are kept against that version, and a district the new walks lay nothing on
                    // again was otherwise read from its old list - its mines still drawn, the month's site history written from them, the
                    // sidecar refused on its next load (MapCheck 4c; LX1's 4,000-month city at m3589).
                    if (w.at[e].siteRuns[w.slot] != null) {
                        w.at[e].siteRuns[w.slot] = null;
                        moved(w.at[e]);
                        changes++;
                    }
                    minedTouched.add((baseDX + w.at[e].dx) << 32 ^ ((baseDY + w.at[e].dy) & 0xffffffffL));
                }
            }
        }
        for (int t : cl) clearType(t);
        Lay lay = new Lay();
        lay.ix = ix;
        lay.states = states;
        lay.walks = new Walk[n];
        for (int j = 0; j < n; j++) lay.walks[j] = layWalk(ix, states, first + j);
        lay.on = new long[cl.length][n];
        lay.over = new long[cl.length];
        lay.count = new long[cl.length];
        lays[k] = lay;
        for (int c = 0; c < cl.length; c++) restand(k, lay, c, want[c]);
    }

    /** One claim to a new count: more filled onto its slots in order from where they stand, then on none; fewer taken off what stands on none first, then off its slots from the last back. */
    private void restand(int k, Lay lay, int c, long n) {
        int t = claims(k)[c];
        int each = Math.max(1, types[t].sites());
        int[] slots = slotsOf(k, t);
        long delta = n - lay.count[c];
        if (delta > 0) {
            for (int j : slots) {
                if (delta <= 0) break;
                long q = fill(lay.walks[j], t, each, delta);
                lay.on[c][j] += q;
                delta -= q;
            }
            if (delta > 0) {
                District h = home();
                add(h, indexOf(h), t, delta);
                lay.over[c] += delta;
            }
        } else if (delta < 0) {
            long off = -delta;
            long o = Math.min(off, lay.over[c]);
            if (o > 0) {
                District h = home();
                add(h, indexOf(h), t, -o);
                lay.over[c] -= o;
                off -= o;
            }
            for (int s = slots.length - 1; s >= 0 && off > 0; s--) {
                int j = slots[s];
                long q = Math.min(off, lay.on[c][j]);
                empty(lay.walks[j], t, each, q);
                lay.on[c][j] -= q;
                off -= q;
            }
        }
        lay.count[c] = n;
    }

    /** The walk's order: holdings not worked out in acquisition order, then the worked-out; within each, its districts nearest first. */
    private Walk layWalk(SiteIndex ix, int[] states, int k) {
        Walk w = new Walk();
        w.slot = k;
        int holdings = ix.where[k].length, size = 0;
        for (int h = 0; h < holdings; h++) size += ix.where[k][h].length;
        w.at = new District[size];
        w.holding = new int[size];
        w.sites = new int[size];
        for (int pass = 0; pass < 2; pass++) {
            for (int h = 0; h < holdings; h++) {
                boolean out = h < states.length && states[h] == TilePainter.WORKED_OUT;
                if (out != (pass == 1)) continue;
                for (int i = 0; i < ix.where[k][h].length; i++) {
                    w.at[w.length] = ix.where[k][h][i];
                    w.holding[w.length] = h;
                    w.sites[w.length] = ix.how[k][h][i];
                    w.total += w.sites[w.length];
                    w.length++;
                }
            }
        }
        return w;
    }

    /** Up to n works of type t, `each` sites apiece, onto a walk from its next free site - only while a whole one has room - each counted in the district of its first site. How many stood. */
    private long fill(Walk w, int t, int each, long n) {
        long k = Math.min(n, w.free() / each);
        long stood = k;
        int owed = 0;
        while (k > 0 || owed > 0) {
            if (w.partial >= w.sites[w.pos]) { w.pos++; w.partial = 0; continue; }
            District d = w.at[w.pos];
            int h = w.holding[w.pos], avail = w.sites[w.pos] - w.partial;
            if (owed > 0) {
                // ...the rest of a works begun in an entry before.
                int take = Math.min(owed, avail);
                markRun(d, w.slot, h, t, take);
                w.partial += take;
                w.taken += take;
                owed -= take;
                continue;
            }
            long whole = Math.min(k, avail / each);
            if (whole > 0) {
                markRun(d, w.slot, h, t, (int) (whole * each));
                count(d, t, whole);
                w.partial += (int) (whole * each);
                w.taken += whole * each;
                k -= whole;
                continue;
            }
            // ...one begun here, on what the entry has left, and owed the rest from the next.
            markRun(d, w.slot, h, t, avail);
            count(d, t, 1);
            w.partial += avail;
            w.taken += avail;
            owed = each - avail;
            k--;
        }
        return stood;
    }

    /** n works of type t, `each` sites apiece, taken back off a walk from its last taken site: the last claim on it, so they are the ones there. */
    private void empty(Walk w, int t, int each, long n) {
        while (n > 0) {
            int left = each;
            while (left > 0) {
                if (w.partial == 0) { w.pos--; w.partial = w.sites[w.pos]; }
                District d = w.at[w.pos];
                int h = w.holding[w.pos];
                if (left == each && w.partial >= each) {
                    // ...as many whole ones as end in this entry at once.
                    long whole = Math.min(n, w.partial / each);
                    markRun(d, w.slot, h, t, (int) -(whole * each));
                    count(d, t, -whole);
                    w.partial -= (int) (whole * each);
                    w.taken -= whole * each;
                    n -= whole;
                    left = 0;
                    break;
                }
                int take = Math.min(left, w.partial);
                markRun(d, w.slot, h, t, -take);
                w.partial -= take;
                w.taken -= take;
                left -= take;
                // ...a works is counted where its first site is: the last of its sites taken back.
                if (left == 0) { count(d, t, -1); n--; }
            }
        }
    }

    /** m more (or fewer) sites of a district's slot, of one holding, under a works of type t: its painting's runs. */
    private void markRun(District d, int slot, int holding, int t, int m) {
        if (m == 0) return;
        siteHistory.changed(d);
        siteExclusionDirty.add(d);
        int[] runs = d.siteRuns[slot];
        int at = -1;
        if (runs != null) for (int a = runs.length - 3; a >= 0 && at < 0; a -= 3) if (runs[a] == holding) at = a;
        if (at < 0 || runs[at + 1] != t) {
            runs = runs == null ? new int[3] : Arrays.copyOf(runs, runs.length + 3);
            at = runs.length - 3;
            runs[at] = holding;
            runs[at + 1] = t;
        }
        runs[at + 2] += m;
        if (runs[at + 2] <= 0) {
            int[] less = new int[runs.length - 3];
            System.arraycopy(runs, 0, less, 0, at);
            System.arraycopy(runs, at + 3, less, at, runs.length - at - 3);
            runs = less.length == 0 ? null : less;
        }
        d.siteRuns[slot] = runs;
        if (runs != null && !d.guardListed) {
            // UP9-C: the one writer that gives a district runs lists it for the reserves' guard's digest (relay() only takes them away).
            guardRunDistricts.add(d);
            d.guardListed = true;
        }
        moved(d);
        changes++;
        minedTouched.add((baseDX + d.dx) << 32 ^ ((baseDY + d.dy) & 0xffffffffL));
    }

    /** q more (or fewer) works of type t counted on sites in a district. */
    private void count(District d, int t, long q) {
        if (q == 0) return;
        if (d.sited == null) d.sited = new int[types.length];
        d.sited[t] += (int) q;
        add(d, indexOf(d), t, q, true);
    }

    /** The mines and wells stood on their sites (placeSited()), once, before anything reads a district's counts less them: a plan's inputs and its stamp (0.7.88), as the sites' lists do. */
    private void sitedNow() {
        if (!sitedPlaced && !districts.isEmpty()) placeSited(totals());
    }

    private District home() {
        District d = districtAt(key(0, 0));
        if (d == null) {
            d = newDistrict(0, 0);
            d.tileFree = new short[TILES];
            d.tileInner = new short[TILES];
            sortDistricts();
            if (pyramid != null) pyramid = new Pyramid(this);
        }
        return d;
    }

    private static int indexOf(District d) { return d.index; }

    /** Where a resource sits among SITED, or -1. */
    static int siteSlot(Resource r) {
        for (int k = 0; k < SITED.length; k++) if (SITED[k] == r) return k;
        return -1;
    }

    /** Takes every one of type t off the map (its sites' runs are its resource's lay's to clear: relay()). */
    private void clearType(int t) {
        if (hi[t] < 0) return;
        for (int i = Math.max(0, lo[t]); i <= hi[t] && i < districts.size(); i++) {
            District d = districts.get(i);
            int sited = d.sited == null ? 0 : d.sited[t];
            if (d.counts[t] - sited != 0) add(d, i, t, -(d.counts[t] - sited));
            if (sited != 0) add(d, i, t, -sited, true);
            if (d.sited != null) d.sited[t] = 0;
        }
        lo[t] = Integer.MAX_VALUE;
        hi[t] = -1;
    }

    /* =====================================================================
       THE DRAWN PLANS: EVERY DISTRICT FROM ITS STREET PLAN (0.7.88, batch
       RD2; the project's spec-roads-and-ports.md 2.6, 2.9 and R7)

       0.7.64 to 0.7.87 DEALT a district's buildings and road plots onto its
       64 tiles - its road onto a few ROAD TILES - and each tile grew its
       roads from what it was dealt, as lanes and a fill beside them inside
       an edge ring: the maze, the tiles with no road and the walls of
       buildings along every tile edge in Jerus's screenshot (spec 1). Since
       0.7.88 a district is painted from its PLAN (DistrictPlan): its
       streets - one network, + junctions on the lattice, the model's road
       as their surface - and a box for every building. A plan is packed as
       the painter reads it (Drawn: each tile's street codes, its buildings'
       boxes) and kept, PLANS_KEPT of them, against a stamp of everything it
       is drawn from (ownStamp()); made away from the screen's thread
       (planJobs(), Job.run() on any thread, adopt() back here) or, for a
       harness or a probe, here (drawnOf()).

       R7, WHAT A DISTRICT CANNOT HOLD. The buildings a plan finds no place
       for are CARRIED to the next district in the map's order
       (DISTRICT_ORDER: nearest the founding site first, the order the month
       fills districts in), which plans them with its own: a chain whose
       every link is kept (Link: its own stamp, what came in, what went on),
       so a month that changes a district plans again only it and those
       after it whose carry moved. What the last district cannot hold, the
       city has no room for anywhere: it is PACKED at the city's edge
       (PackJob) - into the free ground the plans of its EDGE districts
       leave (a district with a neighbour off the map), spread over their
       tiles, the farthest from the founding site first, since MF1 against a street -
       and counted in the map's legend. A district inside the edge is drawn
       from itself and the districts before it alone; an edge district
       waits for them all.

       THE EARLY EXIT (batch UP5). A month that moved one district planned
       again every district after it in its band, though most came out as
       they were: the carry on and the edges (margins) of the moved district
       were what they had been. Now a link keeps, of each plan it read, a
       hash of its margins - all a plan reads of another - so a plan made
       again whose margins did not move breaks no reader of it, and the band
       check (checkBand()) walks past a district planned again whose carry on
       did not move either. chainTo() hands the districts after the first
       that broke out with their links (PlanJob.old) when their own stamp is
       still their link's, and a job takes its link's work in place of
       planning if the carry in and the margins it reads are the link's. The
       first time at an epoch they are LAZY - no input is gathered on the
       screen's thread - and one that cannot take its link makes no plan (and
       so does every job that waits on it): adopt() keeps nothing and the
       band is handed out again at that epoch with the inputs gathered, still
       taking links where they can be taken, a round more than planning every
       one at most. A district's own stamp is kept against a key of its
       inputs (ownStamp(), ownKey()).
       ===================================================================== */

    /** How many districts' plans are kept, packed for the painter (Drawn): 64, as the deals and road tiles were (spec 2.9) - each tile's street rows once a pattern and four bytes a building (RD1's plan was 140 KB as DistrictPlan holds it); counted in the view's budget (MapTiles.budgetBytes()). */
    public static final int PLANS_KEPT = 64;

    /** A packed box's flag (Drawn.boxes): drawn dimmed, R7's packing at the city's edge (since MF1 beside a street). */
    public static final int PACKED_BIT = 1 << 20;

    /** A siding plot of a Drawn (Drawn.siding) whose bit this is: the siding's first, beside the works' box, where its loading shed stands (batch FR7 slice 5). The plot is below it: a frame has 66,049 of them. */
    static final int SIDING_END_BIT = 1 << 24;

    /** Where a Drawn avenue plot's mark starts (Drawn.avenue): above the frame's plot, which is under 2^17 (a frame has 66,049 of them). */
    static final int AVENUE_MARK_SHIFT = 17;

    /** A band plot of a DrawnCurve (DrawnCurve.plots) whose bit this is: a plot the curve's band reaches that is not its own. The plot is below it: a frame has 66,049 of them. */
    static final int CURVE_BAND_BIT = 1 << 20;

    /**
     * A district plan's curve as the painter reads it (batch CL4, slice D; DistrictPlan.Curve): kept small - the map keeps up to
     * PLANS_KEPT of these for a city - its geometry as numbers and the plots it is laid on and reaches as one list of ints, so a far
     * city's crescents, a third of its long-block homes cells, weigh a few hundred bytes each (Drawn.bytes()).
     */
    static final class DrawnCurve {
        /** Its kind (DistrictPlan.Curve.CRESCENT or SHORE), its radius and its geometry as DistrictPlan.Curve has them, in the frame's plots. */
        final byte kind;
        final double radius;
        final double[] geom;
        /** Its own plots, in the order DistrictPlan.Curve.plots() gives them (the first and the last are its ends), then the plots its band reaches, each with CURVE_BAND_BIT; all frame plots (y x FRAME + x). */
        final int[] plots;
        /** How many of those are its own. */
        final int own;
        /** The box of all its plots, in the frame's plots (inclusive). */
        final int x0, y0, x1, y1;

        DrawnCurve(DistrictPlan.Curve c) {
            kind = c.kind;
            radius = c.radius;
            geom = c.geom.clone();
            int[] mine = c.plots(), band = c.band();
            own = mine.length;
            plots = new int[mine.length + band.length];
            System.arraycopy(mine, 0, plots, 0, mine.length);
            for (int i = 0; i < band.length; i++) plots[mine.length + i] = band[i] | CURVE_BAND_BIT;
            int f = DistrictPlan.FRAME, ax = f, ay = f, bx = 0, by = 0;
            for (int e : plots) {
                int q = e & (CURVE_BAND_BIT - 1), x = q % f, y = q / f;
                ax = Math.min(ax, x);
                ay = Math.min(ay, y);
                bx = Math.max(bx, x);
                by = Math.max(by, y);
            }
            x0 = ax;
            y0 = ay;
            x1 = bx;
            y1 = by;
        }

        /** The bytes it holds, about. */
        long bytes() { return 56 + 16 + 8L * geom.length + 16 + 4L * plots.length; }
    }

    /**
     * The fewest plots a siding must have to be drawn: those of a unit train of hoppers (TrainSchedule.Kind.HOPPER.length(), 41.4, so 42), the only
     * train that runs to a works' siding. A shorter siding holds no train the map has (TrainSchedule.routesFor() keeps a route whose siding holds the
     * whole train), so none would ever stand on it: a stub (MF1, 2026-10-28; Jerus, 2026-10-23: the railway "has stubs that end nowhere"; his rule
     * of 2026-10-18, "no track is laid on no train's way"). A method, not a constant, so this class does not start TrainSchedule's with its own.
     */
    public static int sidingLeast() {
        return (int) Math.ceil(TrainSchedule.Kind.HOPPER.length() - 1e-9);
    }

    /** Where a Drawn box's type id starts: above the box's 20 bits and PACKED_BIT, eleven bits for ids under 2,048 (buildings.json's ids are under 128). */
    public static final int BOX_TYPE_SHIFT = 21;

    /** A district's plan as the painter reads it (0.7.88): each tile's street codes and its buildings' boxes, and the figures a harness reads. */
    public static final class Drawn {
        /** Its link's stamp: its own inputs (ownStamp()) and what was carried to it. */
        long stamp;
        /** A hash of everything the painter reads of the plan (batch UP5, tileKey()), worked out the first time it is asked: its tiles' street codes, the east column and south row, its buildings' boxes, sidings, avenues and curves. Not its stamp, which a plan drawn again because a neighbour's edge it read moved has kept (readHolds()) with other streets; and not its identity, which a plan drawn again to the same streets has lost. Not `laid` (taken from the packing: tileKey() folds that). */
        private long digest;
        private boolean digested;

        long digest() {
            if (digested) return digest;
            long h = World.mix(0x44494745L);
            for (byte[] t : tiles) h = World.mix(h ^ hashOf(t));
            h = World.mix(h ^ hashOf(east) * 3);
            h = World.mix(h ^ hashOf(south) * 5);
            for (int[] b : boxes) h = World.mix(h ^ hashOf(b));
            h = World.mix(h ^ hashOf(siding) * 7);
            h = World.mix(h ^ hashOf(avenue) * 11);
            if (curves != null) {
                for (DrawnCurve c : curves) {
                    h = World.mix(h ^ c.kind ^ Double.doubleToLongBits(c.radius) * 13 ^ ((long) c.own << 40));
                    h = World.mix(h ^ hashOf(c.geom));
                    h = World.mix(h ^ hashOf(c.plots));
                }
            }
            digest = h;
            digested = true;
            return h;
        }

        /** An array of bytes folded into one number, eight a word; a fixed number for none. */
        private static long hashOf(byte[] a) {
            if (a == null) return 0x4E554C4CL;
            long h = a.length;
            int i = 0;
            for (; i + 8 <= a.length; i += 8) {
                long w = (a[i] & 0xffL) | (a[i + 1] & 0xffL) << 8 | (a[i + 2] & 0xffL) << 16 | (a[i + 3] & 0xffL) << 24
                        | (a[i + 4] & 0xffL) << 32 | (a[i + 5] & 0xffL) << 40 | (a[i + 6] & 0xffL) << 48 | (a[i + 7] & 0xffL) << 56;
                h = World.mix(h ^ w);
            }
            long w = 0;
            for (int b = 0; i + b < a.length; b++) w |= (a[i + b] & 0xffL) << (8 * b);
            return World.mix(h ^ w);
        }

        /** ...ints, two a word. */
        private static long hashOf(int[] a) {
            if (a == null) return 0x4E554C4CL;
            long h = a.length;
            int i = 0;
            for (; i + 2 <= a.length; i += 2) h = World.mix(h ^ ((long) a[i] << 32 | (a[i + 1] & 0xffffffffL)));
            return i < a.length ? World.mix(h ^ a[i]) : h;
        }

        /** ...doubles. */
        private static long hashOf(double[] a) {
            if (a == null) return 0x4E554C4CL;
            long h = a.length;
            for (double d : a) h = World.mix(h ^ Double.doubleToLongBits(d));
            return h;
        }
        /** Each tile's street codes (TilePainter's S_ codes), null where it has none, packed by row (pack()): a byte for each of its 32 rows saying which of its patterns that row is, then the patterns, 32 codes each - a tile's streets run along its rows and columns, so a handful of patterns draw it, not a byte a plot. */
        final byte[][] tiles = new byte[TILES][];
        /** The frame's east column and south row: the first column and row of the districts east and south of it, where its edge cells' last arterials run (null where it lays none). */
        byte[] east, south;
        /** Each tile's buildings, an int each: the box - x, y, w - 1 and h - 1 in the tile's plots, five bits each, PACKED_BIT when packed at the city's edge - and the type id from BOX_TYPE_SHIFT. */
        final int[][] boxes = new int[TILES][];
        /** The plots its plan's sidings run over (batch FR7 slice 5, D14), each a plot of its frame (y x FRAME + x) with SIDING_END_BIT set on the first of a siding, the loading shed's; null for none. */
        int[] siding;
        /** Its plan's sidings' ways as corners (MF1; DistrictPlan.sidingWays), each {the railway plot it meets, then the frame plots of its first plot beside the railway, its corners and its shed}; null for none: what the trains' routes and the arcs are made from. */
        int[][] sidingWays;
        /** How many sidings its plan laid that are not drawn, as no unit train fits on them (MF1, sidingLeast()): the stubs. */
        int sidingsStub;
        /** The plots its plan's avenues run over (batch CL4, DistrictPlan.avenue), each a plot of its frame (y x FRAME + x) with the avenue's mark - CityRuns' M_DIAG, the arm's heading and M_CORNER - above it at AVENUE_MARK_SHIFT, in the order of the plots; null for none. A plot is under 2^17, a mark a byte. */
        int[] avenue;
        /** Its plan's curves (batch CL4, slice D; DistrictPlan.curves) as the painter reads them, in the order the plan has them; null for none. */
        DrawnCurve[] curves;
        /** The streets the city's packing has laid to the buildings packed in its ground (MF1; Pack.laid): each tile's codes, a byte a plot row by row, null for none - the packing's, shared, taken up from it when this plan is asked for (useLaid()) and the one it came from, so a plan kept past a new packing takes the new one. */
        byte[][] laid;
        Object laidFor;
        /** Its plan's access roads (batch FR7, D17) as the trucks drive them (FR5, slice B): each a way of plots of its frame (y x FRAME + x), the road's end first and its gate last, 4-connected over the plots the roads run over (DistrictPlan.accessAt); null for none. A road the plan laid but that cannot be traced, or that already stood on one (ACCESS_HAD), has none. */
        int[][] access;
        /** Buildings its plan placed, and what it could not hold (carried on, R7). */
        int placed, refused;
        /** Its streets' surface in half plots by kind, [0, gravel, paved, highway], the plots of street it lays and how many of them are tracks: what its own road is drawn as. */
        final long[] halves = new long[4];
        int streets, tracks;
        /** Its pieces joined to the streets of the districts before it, those no way over its ground joins, and its one-sided seams surfaced (DistrictPlan's figures). */
        int joinsOut, partedOut, seamsSurfaced;
        public int joinsOut() { return joinsOut; }
        public int partedOut() { return partedOut; }
        public int seamsSurfaced() { return seamsSurfaced; }

        /** Road it has no street for (the plan's surplus), in plots, and by kind [0, gravel, paved, highway]. */
        double surplus;
        final double[] leftover = new double[4];

        /** The bytes it holds, about: what the view's budget counts. */
        long bytes() {
            long b = 64 + 2L * DistrictPlan.FRAME;
            for (byte[] t : tiles) if (t != null) b += 16 + t.length;
            for (int[] x : boxes) if (x != null) b += 16 + 4L * x.length;
            if (siding != null) b += 16 + 4L * siding.length;
            if (sidingWays != null) {
                b += 16;
                for (int[] w : sidingWays) b += 16 + 4L * w.length;
            }
            if (avenue != null) b += 16 + 4L * avenue.length;
            if (curves != null) {
                b += 16 + 4L * curves.length;
                for (DrawnCurve c : curves) b += c.bytes();
            }
            if (access != null) {
                b += 16;
                for (int[] a : access) b += 16 + 4L * a.length;
            }
            return b;
        }

        /** Its plan's buildings, by type id: the boxes counted. */
        public long[] buildingsByType(int types) {
            long[] n = new long[types];
            for (int[] x : boxes) if (x != null) for (int b : x) n[b >>> BOX_TYPE_SHIFT]++;
            return n;
        }

        /** The street code its plan lays on plot (x, y) of its frame: the district's 256 x 256 and its east column and south row (x or y = DISTRICT); 0 for none. */
        public byte codeAt(int x, int y) {
            byte c = codeBase(x, y);
            if (c != 0 || laid == null || x == DISTRICT || y == DISTRICT) return c;
            byte[] l = laid[(y / World.TILE) * TILES_A_SIDE + x / World.TILE];
            return l == null ? 0 : l[(y % World.TILE) * World.TILE + x % World.TILE];
        }

        /** ...its plan's alone, the streets laid to the packed buildings (laid) left out: what the trucks' trips look for their way over (MF1). */
        byte codeBase(int x, int y) {
            if (x == DISTRICT) return east == null ? 0 : east[y];
            if (y == DISTRICT) return south == null ? 0 : south[x];
            byte[] t = tiles[(y / World.TILE) * TILES_A_SIDE + x / World.TILE];
            return t == null ? 0 : codeIn(t, x % World.TILE, y % World.TILE);
        }

        /** A packed tile's code at plot (x, y) of it. */
        static byte codeIn(byte[] t, int x, int y) { return t[World.TILE + (t[y] & 0xff) * World.TILE + x]; }

        /** A packed tile's codes, a byte a plot row by row, into out. */
        static void unpack(byte[] t, byte[] out) {
            for (int y = 0; y < World.TILE; y++) System.arraycopy(t, World.TILE + (t[y] & 0xff) * World.TILE, out, y * World.TILE, World.TILE);
        }

        /** A tile's codes (a byte a plot row by row) packed by row: each row's pattern once, in the order first met. */
        static byte[] pack(byte[] plots) {
            int n = World.TILE, rows = 0;
            int[] which = new int[n], first = new int[n];
            for (int y = 0; y < n; y++) {
                int r = 0;
                while (r < rows && !Arrays.equals(plots, y * n, y * n + n, plots, first[r] * n, first[r] * n + n)) r++;
                if (r == rows) first[rows++] = y;
                which[y] = r;
            }
            byte[] out = new byte[n + rows * n];
            for (int y = 0; y < n; y++) out[y] = (byte) which[y];
            for (int r = 0; r < rows; r++) System.arraycopy(plots, first[r] * n, out, n + r * n, n);
            return out;
        }

        /** Its surface in plots of kind (BuildingVisual's GRAVEL to HIGHWAY). */
        public double surface(int kind) { return halves[kind] / 2.0; }
        /** The plots of street it lays, and those of them tracks. */
        public int streets() { return streets; }
        public int tracks() { return tracks; }
        /** Buildings its plan placed, and refused (carried on). */
        public int placed() { return placed; }
        public int refused() { return refused; }
        /** Road it has no street for, in plots; of a kind. */
        public double surplus() { return surplus; }
        public double leftover(int kind) { return leftover[kind]; }
    }

    /** A plan's street code as the painter reads it (TilePainter's S_ codes): DistrictPlan's kind and width, its role - an arterial, a boulevard's, or a street (a cell's, along a cut, the join's) - and a bridge. */
    static byte paintCode(short code) {
        if (code == 0) return 0;
        int kind = code & DistrictPlan.KIND_MASK, width = (code >> DistrictPlan.WIDTH_SHIFT) & 3, role = (code >> DistrictPlan.ROLE_SHIFT) & 7;
        int r = role == DistrictPlan.ROLE_ARTERIAL ? TilePainter.S_ARTERIAL : role == DistrictPlan.ROLE_BOULEVARD ? TilePainter.S_BOULEVARD
                : role == DistrictPlan.ROLE_ACCESS ? TilePainter.S_ACCESS : 0;
        int b = kind | (width << TilePainter.S_WIDTH_SHIFT) | (r << TilePainter.S_ROLE_SHIFT);
        if ((code & DistrictPlan.BRIDGE) != 0) b |= TilePainter.S_BRIDGE;
        return (byte) b;
    }

    /** A plan packed for the painter, with its stamp. */
    static Drawn drawnOf(DistrictPlan p, long stamp) {
        Drawn out = new Drawn();
        out.stamp = stamp;
        int f = DistrictPlan.FRAME;
        byte[][] raw = new byte[TILES][];
        for (int y = 0; y < f; y++) {
            for (int x = 0; x < f; x++) {
                short code = p.street[y * f + x];
                if (code == 0) continue;
                int kind = code & DistrictPlan.KIND_MASK;
                byte b = paintCode(code);
                if (x == DISTRICT || y == DISTRICT) {
                    if (x == DISTRICT) {
                        if (out.east == null) out.east = new byte[f];
                        out.east[y] = b;
                    }
                    if (y == DISTRICT) {
                        if (out.south == null) out.south = new byte[f];
                        out.south[x] = b;
                    }
                } else {
                    int k = (y / World.TILE) * TILES_A_SIDE + x / World.TILE;
                    if (raw[k] == null) raw[k] = new byte[TilePainter.PLOTS];
                    raw[k][(y % World.TILE) * World.TILE + x % World.TILE] = b;
                }
                // Its own road as drawn: every street it lays, its surface by kind (a seam's and a street's beneath a highway are none).
                if (kind == DistrictPlan.UNDER || kind == DistrictPlan.SEAM) continue;
                out.streets++;
                int halves = ((code >> DistrictPlan.WIDTH_SHIFT) & 3);
                if (kind == DistrictPlan.TRACK) out.tracks++;
                else if (kind == DistrictPlan.GRAVEL) out.halves[BuildingVisual.GRAVEL] += halves;
                else if (kind == DistrictPlan.PAVED) out.halves[BuildingVisual.PAVED] += halves;
                else if (kind == DistrictPlan.HIGHWAY) out.halves[BuildingVisual.HIGHWAY] += halves;
            }
        }
        for (int k = 0; k < TILES; k++) if (raw[k] != null) out.tiles[k] = Drawn.pack(raw[k]);
        int[] n = new int[TILES];
        for (int b = 0; b < p.buildings; b++) n[(p.by[b] / World.TILE) * TILES_A_SIDE + p.bx[b] / World.TILE]++;
        for (int k = 0; k < TILES; k++) if (n[k] > 0) out.boxes[k] = new int[n[k]];
        Arrays.fill(n, 0);
        for (int b = 0; b < p.buildings; b++) {
            int k = (p.by[b] / World.TILE) * TILES_A_SIDE + p.bx[b] / World.TILE;
            out.boxes[k][n[k]++] = box(p.bx[b] % World.TILE, p.by[b] % World.TILE, p.bw[b], p.bh[b], false) | (p.btype[b] << BOX_TYPE_SHIFT);
        }
        if (p.siding != null) {
            // A siding is drawn only if a unit train fits on it (MF1, sidingLeast()): the plan lays every siding its spurs pay for, and one shorter than
            // the train is a stub no train will ever stand on - left undrawn ("no track is laid on no train's way", Jerus, 2026-10-18; a stub with
            // no traffic is not drawn, MF1). Nothing of the plan moves for it: its plots stay its own, only the map does not draw them.
            boolean[] stub = null;
            List<int[]> live = new ArrayList<>();
            for (int k = 0; k < p.sidings.size() && k < p.sidingWays.size(); k++) {
                if (p.sidings.get(k)[10] >= sidingLeast()) { live.add(p.sidingWays.get(k)); continue; }
                out.sidingsStub++;
                if (stub == null) stub = new boolean[p.siding.length];
                int[] way = p.sidingWays.get(k);
                for (int v = 1; v < way.length; v++) {
                    int ax = way[v - 1] % f, ay = way[v - 1] / f, cx = way[v] % f, cy = way[v] / f;
                    int steps = Math.abs(cx - ax) + Math.abs(cy - ay), sx = Integer.signum(cx - ax), sy = Integer.signum(cy - ay);
                    for (int s = 1; s <= steps; s++) stub[(ay + sy * s) * f + ax + sx * s] = true;
                }
            }
            int count = 0;
            for (int q = 0; q < p.siding.length; q++) if (p.siding[q] != 0 && (stub == null || !stub[q])) count++;
            if (count > 0) {
                out.siding = new int[count];
                count = 0;
                for (int q = 0; q < p.siding.length; q++) {
                    if (p.siding[q] != 0 && (stub == null || !stub[q])) out.siding[count++] = q | (p.siding[q] == DistrictPlan.SIDING_END ? SIDING_END_BIT : 0);
                }
            }
            if (!live.isEmpty()) out.sidingWays = live.toArray(new int[0][]);
        }
        // The avenues it laid (batch CL4): each plot with its mark above it, in the order of the plots.
        if (p.avenue != null) {
            int count = 0;
            for (byte a : p.avenue) if (a != 0) count++;
            if (count > 0) {
                out.avenue = new int[count];
                count = 0;
                for (int q = 0; q < p.avenue.length; q++) if (p.avenue[q] != 0) out.avenue[count++] = q | (p.avenue[q] & 0xff) << AVENUE_MARK_SHIFT;
            }
        }
        // The curves it laid (batch CL4, slice D): each with its geometry and the plots it is laid on and reaches.
        if (!p.curves.isEmpty()) {
            out.curves = new DrawnCurve[p.curves.size()];
            for (int c = 0; c < out.curves.length; c++) out.curves[c] = new DrawnCurve(p.curves.get(c));
        }
        out.access = accessWays(p);
        out.placed = p.buildings;
        out.refused = p.overflowCount();
        out.surplus = p.surplus;
        System.arraycopy(p.leftover, 0, out.leftover, 0, 4);
        out.joinsOut = p.joinsOut;
        out.partedOut = p.partedOut;
        out.seamsSurfaced = p.seamsSurfaced;
        return out;
    }

    /**
     * A plan's access roads as ways of plots (FR5, slice B; Drawn.access):
     * for each road the plan laid (DistrictPlan.accessRoads, those that have
     * a gate and an end - a work that already stood on one has neither) the
     * shortest 4-connected way over the plots the roads run over
     * (accessAt) from its end plot to its gate plot, as frame indices (y x
     * FRAME + x), the end first and the gate last. A road no way joins is
     * left out. Null when the plan laid none.
     */
    static int[][] accessWays(DistrictPlan p) {
        if (p.accessAt == null || p.accessRoads.isEmpty()) return null;
        int f = DistrictPlan.FRAME;
        List<int[]> out = new ArrayList<>();
        int[] prev = null, queue = null;
        for (int[] r : p.accessRoads) {
            if (r[4] < 0 || r[5] < 0 || r[6] < 0 || r[7] < 0) continue;
            int gate = r[5] * f + r[4], end = r[7] * f + r[6];
            if (gate < 0 || gate >= f * f || end < 0 || end >= f * f || !p.accessAt[gate] || !p.accessAt[end]) continue;
            if (prev == null) { prev = new int[f * f]; queue = new int[f * f]; }
            Arrays.fill(prev, -2);
            // Breadth first from the gate, each plot remembering the one it was reached from: read from the end, prev leads back to the gate.
            int head = 0, tail = 0;
            queue[tail++] = gate;
            prev[gate] = -1;
            while (head < tail && prev[end] == -2) {
                int a = queue[head++], x = a % f, y = a / f;
                for (int dir = 0; dir < 4; dir++) {
                    if (dir == 0 && y == 0 || dir == 1 && x == f - 1 || dir == 2 && y == f - 1 || dir == 3 && x == 0) continue;
                    int b = dir == 0 ? a - f : dir == 1 ? a + 1 : dir == 2 ? a + f : a - 1;
                    if (!p.accessAt[b] || prev[b] != -2) continue;
                    prev[b] = a;
                    queue[tail++] = b;
                }
            }
            if (prev[end] == -2) continue;
            int n = 0;
            for (int a = end; a >= 0; a = prev[a]) n++;
            int[] way = new int[n];
            int k = 0;
            for (int a = end; a >= 0; a = prev[a]) way[k++] = a;
            out.add(way);
        }
        return out.isEmpty() ? null : out.toArray(new int[0][]);
    }

    /** A box packed into an int: x, y, w - 1 and h - 1 at five bits each, PACKED_BIT when packed at the city's edge. */
    static int box(int x, int y, int w, int h, boolean packed) {
        return x | (y << 5) | ((w - 1) << 10) | ((h - 1) << 15) | (packed ? PACKED_BIT : 0);
    }

    /** A district's link in the chain (R7): the stamp of its own inputs, what was carried to it and what it carried on ({month, code} pairs in the order they came, since CL3 - the month each came in, so the spill keeps its time; code >= 0 an arrival of that type id, code < 0 a departure, ~k, of the building the k-th pair of the same list brought: the list only grows at its end; null for none); for an edge district, its plan's free ground (a bit a plot of the district), where the city's packed buildings may stand, and its streets (a bit a plot, the same way: where a packed building is beside one, MF1); its frame's edges' street codes (margins), which tell the districts after it which of their seams it leaves unlaid and where their streets join its; and the districts about it before it in the map's order, with a hash of the margins of each of their plans its plan read (read; readNeighbours() reads margins and nothing else of a plan, so a plan made again whose margins did not move breaks no reader of it, batch UP5). Kept for every district planned, never dropped. */
    static final class Link {
        final long own, serial;
        final int[] in, out;
        final long[] free, streets;
        final byte[][] margins;
        /** Its margins hashed (marginsHashOf()), worked out once: what the plans after it that read it keep of it. */
        final long marginsHash;
        final District[] earlier;
        final long[] read;
        /** Its plan's road with no street to carry it (DistrictPlan.surplus), in plots: what the legend counts (star RD2-4); by kind [0, gravel, paved, highway]. */
        final double surplus;
        double[] leftover;
        /** Its plan's picture's stamp (0.7.128, batch MM1; DistrictPicture.stampOf()): the picture kept for it is current when it bears this. */
        long picture;
        /** Its plan's stamp, worked out once (batch UP3): `own` and `in` are final and a carry is never written after it is made (a job's carry on is its overflow log's clone), so the stamp cannot move - where stampOf() folds every {month, code} pair of the carry, which lengthens with the months played, and planned() asked it for every tile a frame drew. */
        private final long stamp;
        Link(long own, int[] in, int[] out, long[] free, long[] streets, byte[][] margins, long marginsHash, District[] earlier, long[] read, double surplus, long serial) {
            this.own = own; this.in = in; this.out = out; this.free = free; this.streets = streets; this.margins = margins; this.marginsHash = marginsHash;
            this.earlier = earlier; this.read = read; this.surplus = surplus; this.serial = serial;
            this.stamp = stampOf(own, in);
        }
        /** Its plan's stamp: its own inputs and what came in. */
        long stamp() { return stamp; }
    }

    /** How many of the links kept bear a stamp other than stampOf()'s of their own inputs and carry worked out afresh, or a margins' hash other than marginsHashOf()'s of their margins: none (batch UP3, UP5; MapCheck 18's - Link.stamp() and Link.marginsHash are kept, not worked out each time they are asked). */
    int linksAstray() {
        int n = 0;
        for (Link l : links.values()) if (l.stamp() != stampOf(l.own, l.in) || l.marginsHash != marginsHashOf(l.margins)) n++;
        return n;
    }

    /** A plan's margins hashed, all five arrays (Link.marginsHash; batch UP5): everything the plans after it read of it (readNeighbours()), so a link's `read` holds these and a plan made again whose margins did not move leaves its readers' links standing. */
    static long marginsHashOf(byte[][] m) {
        if (m == null) return 0;
        long h = 0xCBF29CE484222325L;
        for (byte[] a : m) {
            h = (h ^ a.length) * 0x100000001B3L;
            for (byte b : a) h = (h ^ b) * 0x100000001B3L;
        }
        return World.mix(h);
    }

    /** A plan's stamp: its own inputs' and the carry in's, {month, code} pairs (CL3): the list's length and every entry folded, zeros included, in order - so two different lists never stamp alike, a list of none and no list neither. */
    static long stampOf(long own, int[] in) {
        long h = World.mix(own ^ 0x4C494E4BL);
        if (in != null) {
            h = World.mix(h ^ 0x4C454E00L ^ ((long) in.length << 32));
            for (int k = 0; k < in.length; k++) h = World.mix(h ^ ((long) k << 32) ^ (in[k] & 0xffffffffL));
        }
        return h;
    }

    /**
     * A carry's {month, code} pairs as counts by type (CL3): the arrivals (code >= 0, a type id) less the departures (code
     * < 0, ~k: the building the k-th pair brought, so the type of that pair) - what the packing at the edge and the legend
     * count by; null for none. A departure whose arrival is missing, comes later or has gone already is ignored.
     */
    static int[] countsOf(int[] pairs, int types) {
        if (pairs == null) return null;
        int[] out = new int[types];
        boolean[] gone = null;
        for (int k = 0; 2 * k + 1 < pairs.length; k++) {
            int code = pairs[2 * k + 1];
            if (code >= 0) {
                if (code < types) out[code]++;
                continue;
            }
            int a = ~code;
            if (a >= k) continue;
            int t = pairs[2 * a + 1];
            if (t < 0 || t >= types) continue;
            if (gone == null) gone = new boolean[pairs.length / 2];
            if (gone[a]) continue;
            gone[a] = true;
            out[t]--;
        }
        return out;
    }

    /** The carry's buildings still standing, in arrival order. A departure names its original entry. */
    static int[] arrivalsOf(int[] pairs, int types) {
        if (pairs == null) return null;
        int[] arrivals = new int[pairs.length / 2];
        Arrays.fill(arrivals, -1);
        for (int k = 0; k < arrivals.length; k++) {
            int code = pairs[2 * k + 1];
            if (code >= 0) {
                if (code < types) arrivals[k] = code;
            } else if (~code < k) arrivals[~code] = -1;
        }
        int n = 0;
        for (int t : arrivals) if (t >= 0) arrivals[n++] = t;
        return n == 0 ? null : Arrays.copyOf(arrivals, n);
    }


    /** A plan frame's edges' street codes (Link.margins): its west column (x 0) and north row (y 0), its east column (x 256, the next district's first) and south row (y 256), each 257 long; and M_PARTED, a byte along them with bit M_WEST to M_SOUTH set where that edge's street is parted from the network (DistrictPlan.parted). */
    static final int M_WEST = 0, M_NORTH = 1, M_EAST = 2, M_SOUTH = 3, M_PARTED = 4;

    /** A plan's frame edges' street codes (M_WEST to M_SOUTH) and which of them are parted (M_PARTED). */
    static byte[][] marginsOf(DistrictPlan p) {
        int f = DistrictPlan.FRAME;
        byte[][] m = new byte[5][f];
        int[] at = new int[4];
        for (int i = 0; i < f; i++) {
            at[M_WEST] = i * f;
            at[M_NORTH] = i;
            at[M_EAST] = i * f + DISTRICT;
            at[M_SOUTH] = DISTRICT * f + i;
            for (int k = 0; k < 4; k++) {
                m[k][i] = paintCode(p.street[at[k]]);
                if (p.parted[at[k]]) m[M_PARTED][i] |= (byte) (1 << k);
            }
        }
        return m;
    }

    /** The eight districts about one, by offset {dx, dy}: north, east, south, west, then north-west, north-east, south-east, south-west - the order of a frame's seam parts (DistrictPlan.Input.surfaces). */
    static final int[][] AROUND = { { 0, -1 }, { 1, 0 }, { 0, 1 }, { -1, 0 }, { -1, -1 }, { 1, -1 }, { 1, 1 }, { -1, 1 } };

    /** Each corner seam part's districts sharing it besides its own, as AROUND's directions: north-west, north-east, south-east, south-west. */
    static final int[][] CORNER_DIRS = { { 3, 0, 4 }, { 1, 0, 5 }, { 1, 2, 6 }, { 3, 2, 7 } };

    /** The districts about d (AROUND's order) that come before it in the map's order, in its band (0.7.89; CHAIN_BAND; the bands are of the chain's own order, MB1), null for the rest: whose plans its plan reads - which of its seams they leave unlaid, and where its streets join theirs. */
    District[] earlierOf(District d) {
        District[] out = new District[AROUND.length];
        for (int k = 0; k < AROUND.length; k++) {
            District od = districtAt(key(d.dx + AROUND[k][0], d.dy + AROUND[k][1]));
            if (od != null && DISTRICT_ORDER.compare(od, d) < 0 && band(od.chainIndex) == band(d.chainIndex)) out[k] = od;
        }
        return out;
    }

    /** Where district d's frame plot (x, y) lies in the frame of its neighbour at offset (ox, oy), read from that plan's margins - a plot of its frame's edge - or 0 when it is not on them. */
    static byte marginAt(byte[][] m, int x, int y, int ox, int oy) {
        int k = marginOf(x, y, ox, oy);
        return k < 0 ? 0 : m[k >> 16][k & 0xffff];
    }

    /** ...whether the street there is parted from the network (M_PARTED); false where it is not on them. */
    static boolean partedAt(byte[][] m, int x, int y, int ox, int oy) {
        int k = marginOf(x, y, ox, oy);
        return k >= 0 && (m[M_PARTED][k & 0xffff] & (1 << (k >> 16))) != 0;
    }

    /** ...which margin and place: the margin (M_WEST to M_SOUTH) << 16 | the index along it, or -1. */
    private static int marginOf(int x, int y, int ox, int oy) {
        int e = DISTRICT, sx = x - ox * e, sy = y - oy * e;
        if (sx < 0 || sy < 0 || sx > e || sy > e) return -1;
        if (sx == 0) return M_WEST << 16 | sy;
        if (sx == e) return M_EAST << 16 | sy;
        if (sy == 0) return M_NORTH << 16 | sx;
        if (sy == e) return M_SOUTH << 16 | sx;
        return -1;
    }

    /**
     * What district d's plan reads of the plans before it (0.7.88), from
     * their frames' edges (margins, AROUND's order; null for a district after
     * it or none): ONE-SIDED SEAMS, its seams no district before it sharing
     * them lays a street on (in.seamOpen) - an edge's the district beyond it,
     * which surfaces it; a corner's up to three - so the first district that
     * lays a seam the surfacing one leaves surfaces it, once; and ACROSS
     * DISTRICTS, every plot of its frame's edge a district before it lays a
     * street on the network on (in.anchor) - and PARTED, those it lays a
     * street on its own ground parted from the network (in.partedAnchor),
     * which this plan joins where its ground lets it.
     */
    static void readNeighbours(District d, District[] earlier, byte[][][] margins, DistrictPlan.Input in) {
        int e = DISTRICT;
        for (int k = 0; k < AROUND.length; k++) {
            if (earlier[k] == null || margins[k] == null) continue;
            byte[][] m = margins[k];
            int ox = AROUND[k][0], oy = AROUND[k][1];
            // The plots of d's frame this neighbour's frame shares: an edge's line, or a corner's plot.
            for (int i = 0; i <= e; i++) {
                int x, y;
                if (k == 0) { x = i; y = 0; } else if (k == 1) { x = e; y = i; } else if (k == 2) { x = i; y = e; } else if (k == 3) { x = 0; y = i; }
                else { if (i > 0) break; x = ox < 0 ? 0 : e; y = oy < 0 ? 0 : e; }
                byte code = marginAt(m, x, y, ox, oy);
                if ((code & TilePainter.S_KIND) == DistrictPlan.NONE) continue;
                if (partedAt(m, x, y, ox, oy)) in.partedAnchor[y * DistrictPlan.FRAME + x] = true;
                else in.anchor[y * DistrictPlan.FRAME + x] = true;
            }
        }
        // A plot one district before it has on the network is on it.
        for (int p = 0; p < DistrictPlan.AREA; p++) if (in.anchor[p]) in.partedAnchor[p] = false;
        // The seams it does not surface: open where every district before it sharing the plot leaves it without a street - an
        // edge's the one beyond it, which surfaces it; a corner's up to three, of which the first surfaces it and, where that one
        // leaves it, the first that lays it does (so a corner is surfaced once).
        for (int k = 0; k < AROUND.length; k++) {
            int[] dirs = k < 4 ? new int[] { k } : CORNER_DIRS[k - 4];
            boolean any = false;
            for (int c : dirs) any |= earlier[c] != null;
            if (!any) continue;
            if (k < 4) {
                if (margins[k] == null) continue;
                int ox = AROUND[k][0], oy = AROUND[k][1];
                for (int i = 1; i < e; i++) {
                    int x = k == 1 ? e : k == 3 ? 0 : i, y = k == 0 ? 0 : k == 2 ? e : i;
                    open(in, x, y, marginAt(margins[k], x, y, ox, oy));
                }
            } else {
                int x = k == 4 || k == 7 ? 0 : e, y = k == 4 || k == 5 ? 0 : e;
                boolean laid = false, read = true;
                for (int c : dirs) {
                    if (earlier[c] == null) continue;
                    if (margins[c] == null) { read = false; continue; }
                    laid |= (marginAt(margins[c], x, y, AROUND[c][0], AROUND[c][1]) & TilePainter.S_KIND) != DistrictPlan.NONE;
                }
                if (read && !laid) in.seamOpen[y * DistrictPlan.FRAME + x] = true;
            }
        }
    }

    private static void open(DistrictPlan.Input in, int x, int y, byte code) {
        if ((code & TilePainter.S_KIND) == DistrictPlan.NONE) in.seamOpen[y * DistrictPlan.FRAME + x] = true;
    }

    /** What the city has no room for, packed at its edge (R7): each edge district's packed boxes by tile, an int each as Drawn.boxes; how many were packed, how many drawn smaller than their own land, how many found no ground at all, and (since FB5) how many stand past the ground the city owns, beside its streets (`beyond`). Since MF1 each stands beside a street: the streets laid to those with none in reach are `laid` (by district, each tile's street codes, null for none), and `touching`, `reached`, `laidTo` and `field` say how many stand against a street, within REACH of one, at the end of a laid one, or (no street near) in the field; `laidStreets` and `laidPlots` how many were laid and how long. */
    static final class Pack {
        long stamp;
        final Map<District, int[][]> boxes = new HashMap<>();
        final Map<District, byte[][]> laid = new HashMap<>();
        private final Map<District, Long> digests = new HashMap<>();

        /** A hash of what the packing holds for district d (batch UP5, tileKey()): its packed buildings' boxes and the streets laid to them, by tile. Worked out the first time it is asked. */
        long digestOf(District d) {
            Long got = digests.get(d);
            if (got != null) return got;
            long h = World.mix(0x5041434BL);
            int[][] b = boxes.get(d);
            if (b != null) for (int[] t : b) h = World.mix(h ^ Drawn.hashOf(t));
            byte[][] l = laid.get(d);
            if (l != null) for (byte[] t : l) h = World.mix(h ^ Drawn.hashOf(t));
            digests.put(d, h);
            return h;
        }
        int packed, smaller, none, beyond;
        int touching, reached, laidTo, field, laidStreets, laidPlots, laidLongest;
    }

    private final Map<District, Drawn> drawn = new LinkedHashMap<>(PLANS_KEPT * 2, 0.75f, true) {
        @Override protected boolean removeEldestEntry(Map.Entry<District, Drawn> e) {
            boolean over = size() > PLANS_KEPT;
            if (over) drawnMoves++;
            return over;
        }
        @Override public Drawn put(District k, Drawn v) { drawnMoves++; return super.put(k, v); }
        @Override public Drawn remove(Object k) {
            Drawn gone = super.remove(k);
            if (gone != null) drawnMoves++;
            return gone;
        }
        @Override public void clear() { drawnMoves++; super.clear(); }
    };
    /** How many times the plans kept (the map above) were put, replaced, evicted, removed or cleared: what the trips (tripsDrawn()) are kept against besides changes(), since a plan is drawn in the background without the map taking a change. */
    private long drawnMoves;
    private final Map<District, Link> links = new HashMap<>();
    private final Map<District, PlanJob> pending = new HashMap<>();
    /** Each band's packing at its edge, and the job making it. */
    private final Map<Integer, Pack> packs = new HashMap<>();
    private final Map<Integer, PackJob> packings = new HashMap<>();

    /**
     * THE CHAIN'S BANDS (0.7.89, batch RD3). A district's plan reads the
     * plans before it - what they carry on, their frames' edges - and an edge
     * district's waits for the packing, so a screen at the edge of a city of
     * ten billion would plan every district (RD2's estimate: minutes on the
     * worker) and keep a link for each. The chain's own order (MB1: by the rank
     * of a district's first purchase, never the map's order) is cut into bands of
     * CHAIN_BAND districts, nearest the founding site first within a band: what a district
     * cannot hold is carried on within its band, its plan reads its
     * neighbours before it in its band, and what the band's last district
     * cannot hold is packed at the band's own edge districts (none: counted).
     * A city of CHAIN_BAND districts or fewer - Jerus's has 93 - is one band,
     * drawn as 0.7.88 drew it.
     */
    public static final int CHAIN_BAND = 128;

    /** The bands whose links are kept, the last used: 16 (2,048 districts' links, about 4 MB) - a band let go is planned again when a screen asks for it. */
    public static final int BANDS_KEPT = 16;

    /** The size of a band, CHAIN_BAND: a harness (MapCheck 2i) sets it small to cut a few districts in bands; the game never changes it. */
    static int chainBand = CHAIN_BAND;

    /** Whether the chain is the map's order, as before MB1 (MapCheck 2i's old rule); the game never sets it. */
    static boolean chainByOrder;

    /** The band of the district at index i in the chain's own order (MB1; its chainIndex). */
    static int band(int i) { return i / chainBand; }

    /** Bands in the chain's own order. */
    int bands() { return (districts.size() + chainBand - 1) / chainBand; }

    /** Each band's links checked at an epoch (bandEpoch): those of its districts up to bandValidTo (an index in the chain's own order) hold, and (when all do) the stamp of the packing they make. */
    private long[] bandEpoch = new long[0], bandPackWanted = new long[0];
    private int[] bandValidTo = new int[0];

    /** Each band's epoch (planEpoch()) at which a job that tried to take its district's link as it stood could not (PlanJob, lazy), Long.MIN_VALUE for none: the chain is handed out in full for the band at that epoch (batch UP5). */
    private long[] bandFull = new long[0];

    /* ----- UP9-A: the lazy try backs off (2026-11-09) ----- */

    /**
     * WHY (UP5-B; Jerus took the recommended way, 2026-10-31): at x 80 a grown month's carry nearly always moves, so the lazy try (a job that
     * takes its old link if the carry arriving is its link's, else fails) failed in 24 of 25 months - MapCheck 18 on main 092130f4 handed 250
     * jobs a month, 124 of them failed and were handed again with the input gathered, in a redo round. So a band whose lazy try failed gathers its
     * inputs at once (eager) and tries lazy again after a quiet month: one where an eager job took its link, none made a plan or failed, and none
     * was left unadopted. Eager and lazy never change the chain's results (MapCheck 18's chainEqualsWhole), only what a month costs, so a state gone
     * stale (an epoch it was not read at, a job adopted late) does no harm, and nothing here is saved.
     * Held one a band; the districts of x 80 grow most months, which sizes the bands again (sizeBands()), so it is grown and never reset
     * (band(i) of a district does not move; MB1: a new district joins the last band of the chain's own order). Written by chainTo() and adopt() alone (the screen's thread), never by a job's work().
     */
    static final class Backoff {
        /** Whether the band's jobs that could take their links are handed out with the input gathered. */
        boolean eager;
        /** Whether something at the epoch `seen` broke the quiet: a lazy try failed, or an eager job that could take its link made a plan or made none. */
        boolean moved;
        /** Whether an eager job of that epoch took its link as it stood. */
        boolean took;
        /** The epoch (planEpoch()) the rest is of, Long.MIN_VALUE for none. */
        long seen = Long.MIN_VALUE;
        /** The eager jobs that could take their links, handed out at `seen` and not adopted yet. */
        int out;
    }

    /** Each band's Backoff (UP9-A). */
    private Backoff[] backoff = new Backoff[0];

    /** How the chain's jobs came out since the map was drawn (batch UP5), counted as adopt() keeps them: plans made, links taken as they stood, jobs that could do neither (a lazy job whose carry in or edges had moved: its band was then handed out in full), and plans made that were not needed - made after the first that broke, from the inputs the district's link was made from (what a perfect early exit would have taken). A harness reads them (chainJobs()). */
    private long jobsPlanned, jobsReused, jobsFailed, jobsWasted;

    /** The chain's jobs handed out lazy since the map was drawn (UP9-A), however they came out: a harness reads it (chainJobs()). */
    private long jobsLazy;
    private int bandsSized = -1;

    /** The bands used, the last last: those past BANDS_KEPT are let go (forgetBand()). */
    private final LinkedHashMap<Integer, Boolean> bandsUsed = new LinkedHashMap<>(BANDS_KEPT * 2, 0.75f, true);

    /** Jobs handed out so far: each job's serial, which keeps a later job's link over an earlier one's adopted after it. */
    private long jobsHanded;

    /** What the plans hang on, cheaply: the map's changes, and the land's purchases (a purchase owns ground at once, before the month measures it; the land drawn again draws a new map). */
    private long planEpoch() {
        return World.mix(World.mix(changes ^ 0x91A7L) ^ land.purchases().size());
    }

    /** Whether district d is at the city's edge: a neighbour of its eight is not on the map - where what the city has no room for is packed (R7). */
    boolean isEdge(District d) {
        for (int b = -1; b <= 1; b++) for (int a = -1; a <= 1; a++) if ((a != 0 || b != 0) && districtAt(key(d.dx + a, d.dy + b)) == null) return true;
        return false;
    }

    /**
     * A stamp of everything district d's own plan is drawn from but what is
     * carried to it: its buildings and road by type (its mines and wells on
     * sites apart) and the log they came in (CL3), the ground the city owns over its frame (ownership only
     * grows, and a restatement draws the map again, so the count of owned
     * plots tells), the sites and mines about it, the city's highway and
     * railway runs through its frame (0.7.89) and its terminals they draw as
     * yards, and which neighbours are on the map (whose seams it surfaces).
     *
     * Kept since batch UP5 (the band check walks up to CHAIN_BAND links of the
     * chain's own order, MB1, each month, about 110 us a stamp at 5B, most of it the neighbours' site
     * lists and the runs' frame hash): a district's stamp is worked out again
     * only when ownKey(), a cheap key of the same inputs, has moved.
     */
    long ownStamp(District d) {
        sitedNow();
        long key = ownKey(d);
        if (d.ownHas && d.ownKeyKept == key) {
            ownServed++;
            return d.ownKept;
        }
        long h = ownStampFresh(d);
        d.ownKept = h;
        d.ownKeyKept = key;
        d.ownHas = true;
        ownMade++;
        return h;
    }

    /** How many own stamps were asked for since the map was drawn, and of those how many were worked out ({asked, worked out}): a harness's. */
    long[] ownStampCalls() { return new long[] { ownServed + ownMade, ownMade }; }

    private long ownServed, ownMade;

    /**
     * How the own stamps kept stand (batch UP5; a harness's): {districts with one kept, those of them whose key is unmoved so that ownStamp()
     * would hand the kept one out, and of those, how many differ from ownStampFresh() - none, or a key leaves out an input}.
     */
    int[] ownStampsKept() {
        sitedNow();
        int[] out = new int[3];
        for (District d : districts) {
            if (!d.ownHas) continue;
            out[0]++;
            if (d.ownKeyKept != ownKey(d)) continue;
            out[1]++;
            if (d.ownKept != ownStampFresh(d)) out[2]++;
        }
        return out;
    }

    /**
     * A key of everything district d's own stamp is worked out from (ownStampFresh(), line by line), itself worked out from the version
     * counters those inputs move and the few values that have none: equal keys, equal stamps (MapCheck 18 checks it after every month
     * on x 1, x 80 and 5B). Its inputs and how each is keyed:
     *  - the district's own counts and sited counts (read, the arrays), its log (logN, logHash, firstBatch), runs journal (jN, jHash) wall journal (wallHash) and dated site/yard/shore exclusions (excludeHash);
     *  - the nine districts about it and itself, whether each is on the map and its version (which every write to its counts or its sites'
     *    runs moves: the site lists are kept against it), and the east, south and south-east neighbours' journal hashes the stamp folds;
     *  - siteGen, the holdings' states: moved when the site lists are all let go;
     *  - the land: which land (rebind()), its purchases and the plots it owns (ownership only grows), and the linked landmasses' stamp;
     *  - the runs' frame hash: the runs' version, and while the highways reach a street, which puts the interchanges' reserves in the
     *    hash, the ground's version (RunGround); a reserve a mine on its site blocks (reserveBlocked()) lies within CLOVERLEAF_SIDE of the
     *    frame, so that mine's site is in one of the nine districts above, whose versions the key holds;
     *  - the district's yards, spur sidings and shore works as dealt (yardsOf(), sidingsOf(), shoreOf(): read, they are arrays kept
     *    against the runs and the map's changes), and the shore's version for the works over its frame.
     */
    private long ownKey(District d) {
        long h = World.mix(d.key ^ 0x4F574E4BL);
        h = World.mix(h ^ ownGlobalKey());
        long cs = 0;
        for (int c : d.counts) cs = (cs + c) * 0x9E3779B97F4A7C15L;
        if (d.sited != null) {
            cs = cs * 31 + 7;
            for (int s : d.sited) cs = (cs + s) * 0x9E3779B97F4A7C15L;
        }
        h = World.mix(h ^ cs);
        h = World.mix(h ^ d.logHash ^ ((long) d.firstBatch << 40) ^ d.logN ^ ((long) d.jN << 20));
        h = World.mix(h ^ d.jHash ^ d.wallHash ^ d.excludeHash ^ ((long) d.excludeBatch << 32) ^ siteHistoryFrameHash(d));
        for (int b = -1; b <= 1; b++) {
            for (int a = -1; a <= 1; a++) {
                District o = districtAt(key(d.dx + a, d.dy + b));
                int at = (b + 1) * 3 + a + 1;
                if (o == null) {
                    h = World.mix(h ^ 0xFFL ^ ((long) at << 8));
                    continue;
                }
                h = World.mix(h ^ o.version * 0x9E3779B97F4A7C15L ^ at);
                if (a == 1 && b == 0) h = World.mix(h ^ o.jHashCol ^ 0x45L);
                else if (a == 0 && b == 1) h = World.mix(h ^ o.jHashRow ^ 0x53L);
                else if (a == 1 && b == 1) h = World.mix(h ^ o.jHashCorner ^ 0x43L);
            }
        }
        h = World.mix(h ^ yardsOf(d) ^ ((long) sidingsOf(d) << 24));
        if (!shore.isEmpty()) for (int t : shoreTypes()) h = World.mix(h ^ ((long) t << 40) ^ shoreOf(d, t));
        return h;
    }

    /** The part of ownKey() that is the same for every district: the land, the landmasses, the site lists' generation, the runs and the shore. */
    private long ownGlobalKey() {
        long g = World.mix(System.identityHashCode(land) ^ ((long) land.purchases().size() << 32) ^ land.grid().ownedPlots() * 0x9E3779B97F4A7C15L);
        if (landmasses != null) g = World.mix(g ^ landmasses.stamp() * 0xBF58476D1CE4E5B9L);
        g = World.mix(g ^ siteGen ^ runs.version() * 0x9E3779B97F4A7C15L ^ ((long) System.identityHashCode(runs) << 32) ^ System.identityHashCode(shore));
        if (runs.highwaysReach()) g = World.mix(g ^ runGround.version());
        if (!shore.isEmpty()) g = World.mix(g ^ shore.version());
        return g;
    }

    /** ownStamp() worked out afresh, the kept one bypassed: what it is checked against. */
    long ownStampFresh(District d) {
        sitedNow();
        long h = World.mix(seed ^ d.key * 0x9E3779B97F4A7C15L);
        long x0 = (baseDX + d.dx) * DISTRICT, y0 = (baseDY + d.dy) * DISTRICT;
        h = World.mix(h ^ land.grid().owned(x0, y0, x0 + DistrictPlan.FRAME, y0 + DistrictPlan.FRAME));
        // ET5: ...and the linked set, which says which of that ground the plan may draw on (folded only while the city holds a picture of its landmasses).
        if (landmasses != null) h = World.mix(h ^ landmasses.stamp());
        for (int t = 0; t < types.length; t++) {
            int c = d.counts[t] - (d.sited == null ? 0 : d.sited[t]);
            if (c != 0) h = World.mix(h ^ ((long) t << 32) ^ c);
        }
        // ...and its log (CL3): the order its buildings came in places them, so a log that moved moves its plan, its counts moved or not.
        if (d.logN > 0) h = World.mix(h ^ d.logHash ^ ((long) d.firstBatch << 40) ^ d.logN);
        // ...and the journal of the runs over its frame (batch FX7): its own and the first column, row and plot of its east, south and south-east neighbours'; nothing with none.
        h = journalStamp(d, h);
        h = World.mix(h ^ siteHistoryFrameHash(d) ^ ((long) d.excludeBatch << 32));
        if (d.wallMonth.length > 0) h = World.mix(h ^ d.wallHash);
        if (d.excludeMonth.length > 0) h = World.mix(h ^ d.excludeHash);
        long fx1 = x0 + DistrictPlan.FRAME - 1, fy1 = y0 + DistrictPlan.FRAME - 1;
        for (int b = -1; b <= 1; b++) {
            for (int a = -1; a <= 1; a++) {
                boolean on = districtAt(key(d.dx + a, d.dy + b)) != null;
                h = World.mix(h ^ (on ? 0x0A + 3 * a + b : 0x0FF));
                if (!on) continue;
                for (DrawnSite s : siteList(d.dx + a, d.dy + b)) {
                    if (s.x1() < x0 || s.y1() < y0 || s.x0() > fx1 || s.y0() > fy1) continue;
                    h = World.mix(h ^ (s.x0() * 0x9E3779B97F4A7C15L) ^ (s.y0() << 20) ^ ((long) s.mine() << 50) ^ s.state());
                }
            }
        }
        // The city's runs over its frame (0.7.89), and its Rail Terminals (and since FR7 Rail Depots) the runs draw as yards.
        h = World.mix(h ^ runs.frameHash(x0, y0, DistrictPlan.FRAME, DistrictPlan.FRAME));
        h = World.mix(h ^ yardsOf(d));
        // ...and its share of the Rail Spurs the runs' sidings left (batch FR7 slice 5, D14); nothing with none.
        int sidings = sidingsOf(d);
        if (sidings != 0) h = World.mix(h ^ 0x53494449L ^ ((long) sidings << 40));
        // ...and the works on the shore over its frame and those of its own the shore holds (0.7.97); nothing with none.
        if (!shore.isEmpty()) {
            h = World.mix(h ^ shore.frameHash(x0, y0, DistrictPlan.FRAME, DistrictPlan.FRAME));
            for (int t : shoreTypes()) { int s = shoreOf(d, t); if (s != 0) h = World.mix(h ^ ((long) t << 40) ^ s); }
        }
        return h;
    }

    /** The bands' arrays sized to the districts, every band to be checked again. */
    private void sizeBands() {
        if (bandsSized == districts.size()) return;
        int n = bands();
        bandEpoch = new long[n];
        Arrays.fill(bandEpoch, Long.MIN_VALUE);
        bandPackWanted = new long[n];
        bandValidTo = new int[n];
        bandFull = new long[n];
        Arrays.fill(bandFull, Long.MIN_VALUE);
        // Grown, the bands it has as they are (UP9-A): a band's state outlives the districts added after it.
        if (backoff.length < n) {
            int had = backoff.length;
            backoff = Arrays.copyOf(backoff, n);
            for (int k = had; k < n; k++) backoff[k] = new Backoff();
        }
        bandsSized = districts.size();
    }

    /** Every band to be checked again (a plan adopted). */
    private void bandsStale() {
        sizeBands();
        Arrays.fill(bandEpoch, Long.MIN_VALUE);
    }

    /** Band b's links walked in the chain's own order (MB1) at the current epoch: its bandValidTo is the first whose own stamp moved, whose carry in is not the one before's carry on (none for the band's first), or (an edge district) that kept no free ground; and when all hold, the stamp of the packing they make. */
    private void checkBand(int b) {
        sitedNow();
        sizeBands();
        long e = planEpoch();
        if (b >= bandEpoch.length || e == bandEpoch[b]) return;
        bandEpoch[b] = e;
        int start = b * chainBand, end = Math.min(districts.size(), start + chainBand), valid = start;
        int[] carry = null;
        long ps = World.mix(0x5041434BL);
        for (int i = start; i < end; i++) {
            District d = chainOrder.get(i);
            Link l = links.get(d);
            if (l == null || !Arrays.equals(l.in, carry) || l.own != ownStamp(d) || !readHolds(l)) break;
            boolean edge = isEdge(d);
            if (edge && l.free == null) break;
            if (edge) ps = World.mix(ps ^ l.stamp());
            carry = l.out;
            valid = i + 1;
        }
        bandValidTo[b] = valid;
        bandPackWanted[b] = valid == end ? stampOf(ps, carry) : 0;
    }

    /** Marks band b used, letting go of the bands used longest ago past BANDS_KEPT. */
    private void useBand(int b) {
        bandsUsed.put(b, Boolean.TRUE);
        while (bandsUsed.size() > BANDS_KEPT) {
            int old = bandsUsed.keySet().iterator().next();
            bandsUsed.remove(old);
            forgetBand(old);
        }
    }

    /** Lets go of band b's links, plans and packing: drawn again when a screen asks for it. */
    private void forgetBand(int b) {
        int start = b * chainBand, end = Math.min(districts.size(), start + chainBand);
        for (int i = start; i < end; i++) {
            District d = chainOrder.get(i);
            links.remove(d);
            drawn.remove(d);
        }
        packs.remove(b);
        sizeBands();
        if (b < bandEpoch.length) bandEpoch[b] = Long.MIN_VALUE;
    }

    /** Whether every band's links hold and its packing is current: the whole city drawn. */
    private boolean allDrawn() {
        for (int b = 0; b < bands(); b++) {
            checkBand(b);
            Pack p = packs.get(b);
            if (bandValidTo[b] != Math.min(districts.size(), (b + 1) * chainBand) || p == null || p.stamp != bandPackWanted[b]) return false;
        }
        return true;
    }

    /** District d's band's packing of what the band cannot hold, by tile, when current; null for none. The playtest's ring reads it (LongPlaytest.layoutRingOf(), CL7). */
    int[][] packedIn(District d) {
        if (d == null) return null;
        int b = band(d.chainIndex);
        sizeBands();
        if (b >= bandPackWanted.length) return null;
        Pack p = packs.get(b);
        return p != null && p.stamp == bandPackWanted[b] ? p.boxes.get(d) : null;
    }

    /** Boxes drawn by this district's band, or -1 when its packing is out of date. */
    int packedDrawnInBand(District d) {
        int b = band(d.chainIndex);
        checkBand(b);
        Pack p = packs.get(b);
        if (bandValidTo[b] != Math.min(districts.size(), (b + 1) * chainBand)
                || p == null || p.stamp != bandPackWanted[b]) return -1;
        return p.packed - p.none;
    }

    /** Whether the edges of the plans a link read its neighbours' from are those standing: each such district's link bears the margins it read (they are before it in the map's order, walked first). Margins, not the plan: a plan made again whose carry out and margins did not move leaves this true for every reader of it (batch UP5). */
    private boolean readHolds(Link l) {
        if (l.earlier == null) return true;
        for (int k = 0; k < l.earlier.length; k++) {
            District s = l.earlier[k];
            if (s == null) continue;
            Link sl = links.get(s);
            if (sl == null || l.read == null || sl.marginsHash != l.read[k]) return false;
        }
        return true;
    }

    /** Whether district d's plan is drawn and current, and every link before it in its band holds; for an edge district, its band's packing too: its tiles paint without planning. The screen's thread. */
    public boolean planned(District d) {
        if (d == null) return true;
        int b = band(d.chainIndex);
        checkBand(b);
        if (d.chainIndex >= bandValidTo[b]) return false;
        Drawn got = drawn.get(d);
        if (got == null || got.stamp != links.get(d).stamp()) return false;
        if (!isEdge(d)) return true;
        Pack p = packs.get(b);
        return p != null && p.stamp == bandPackWanted[b];
    }

    /** A job to run away from the screen's thread (0.7.88): run() on any one thread, in the order handed out, then adopt() on the map's. */
    public abstract static class Job {
        final CityMap map;
        /** The epoch it was handed out at (planEpoch()), and its place among every job the map handed out: a later job's inputs are the newer. */
        final long epoch, serial;
        private boolean done;
        Job(CityMap map, long epoch) { this.map = map; this.epoch = epoch; this.serial = ++map.jobsHanded; }
        /** Does the work: any thread, the jobs handed out in their order on one; safe to call twice. */
        public final synchronized void run() {
            if (done) return;
            work();
            done = true;
        }
        abstract void work();
        /** Whether it has run. */
        public final synchronized boolean done() { return done; }
    }

    /**
     * One district's plan: its inputs gathered on the map's thread, its ground read and its plan drawn by run(), with what the job before it carried on (R7).
     *
     * A job handed out for a district after the first that broke, whose own stamp still is its link's, has that link (`old`, and `oldDrawn`, its
     * plan) as it stood when the job was made (batch UP5), and run() takes the link's work (plan, carry out, margins, free ground, streets) in
     * place of planning if what it would be planned from is what the link was planned from: the carry out of the job before it is the link's
     * carry in, and every plan it reads has the margins it read. Nothing here reads the map: the job holds the Link and Drawn it was made with,
     * neither written after it was made (Link's fields are final but for `leftover` and `picture`, set in adopt() before the link is kept;
     * Drawn's but for `laid` and `laidFor`, which only the screen's thread writes), and adopt() keeps its district's link and plan as they were.
     * It is LAZY (`in` null: no input was gathered on the screen's thread, which is the cost of a job) when handed out the first time at an
     * epoch; one whose link cannot be taken then makes no plan (`failed`, and so does every job that waits on it), adopt() keeps nothing and
     * chainTo() hands the band out again at that epoch with the input gathered, each job still taking its link where it can: at most one round
     * more than planning every one, and only in a month when a carry or an edge moved.
     */
    public static final class PlanJob extends Job {
        final District d;
        /** Its input, gathered on the map's thread; null for a lazy job (see above). */
        final DistrictPlan.Input in;
        final long own;
        final PlanJob after;
        final int[] given;
        final boolean edge;
        /** The districts about it before it in the map's order (earlierOf()), and each one's link or job: whose frames' edges it reads (readNeighbours()). */
        final District[] earlier;
        final Object[] sources;
        /** Its district's link and plan (null where the plan was let go) as they stood when the job was made, which it takes where it can; null for a job with none to take (the first that broke, a district whose own stamp moved). */
        final Link old;
        final Drawn oldDrawn;
        /** What was carried to it and what it carries on: {month, code} pairs in the order they came (CL3; an arrival, or the departure ~k of the k-th pair's, DistrictPlan.Input.carry), null for none. */
        int[] carryIn, carryOut;
        Drawn result;
        int[] wallMonth, wallChange;
        long[] free, streets, read;
        byte[][] margins;
        /** Its margins hashed (marginsHashOf()): what the plans that read it keep of it (Link.read). */
        long marginsHash;
        /** Whether it made no plan and took no link (see above): volatile, as chainTo() looks at a job that may still run. Set by run() alone. */
        volatile boolean failed;
        /** Whether it took its link's work (the inputs it would be planned from were its link's). */
        boolean reused;
        /** Whether it is an eager job that may take its link (UP9-A): adopt() tells its band's Backoff how it came out. Set by chainTo() before the job is handed out. */
        boolean watched;
        double ms;
        /** Its picture's (0.7.128, batch MM1): the boxes the runs and the shore stand on its ground (extrasIn()), the stamp of the picture kept for it when it was handed out (0 for none), its plan's plots' stamp (DistrictPicture.stampOf()), and what run() drew - null when the kept one is of the same plots. */
        final int[] extras;
        final long keptPicture;
        long pictureStamp;
        DistrictPicture picture;
        double pictureMs;

        PlanJob(CityMap map, District d, DistrictPlan.Input in, PlanJob after, int[] given, boolean edge,
                District[] earlier, Object[] sources, long epoch) {
            this(map, d, in, after, given, edge, earlier, sources, epoch, null, null);
        }

        /** A job with an input gathered, that takes its district's link (`old`, and its plan `oldDrawn`: both may be null) where it can. The screen's thread. */
        PlanJob(CityMap map, District d, DistrictPlan.Input in, PlanJob after, int[] given, boolean edge,
                District[] earlier, Object[] sources, long epoch, Link old, Drawn oldDrawn) {
            super(map, epoch);
            this.d = d; this.in = in; this.own = map.ownStamp(d); this.after = after; this.given = given; this.edge = edge;
            this.earlier = earlier; this.sources = sources;
            this.old = old; this.oldDrawn = oldDrawn;
            this.extras = map.extrasIn(d);
            DistrictPicture kept = map.pictures.get(d);
            this.keptPicture = kept == null ? 0 : kept.stamp;
        }

        /** A lazy job (see above): `old` is its district's link, `oldDrawn` its plan or null, `after` the job before it in the chain (never null: the first that broke is planned). The screen's thread. */
        PlanJob(CityMap map, District d, Link old, Drawn oldDrawn, long own, PlanJob after, boolean edge,
                District[] earlier, Object[] sources, long epoch) {
            super(map, epoch);
            this.d = d; this.in = null; this.own = own; this.after = after; this.given = null; this.edge = edge;
            this.earlier = earlier; this.sources = sources;
            this.old = old; this.oldDrawn = oldDrawn;
            this.extras = null;
            this.keptPicture = 0;
        }

        /** Runs the jobs it reads (any thread, in the chain's order) and gives a hash of each one's margins, and their margins into m unless that is null; null when one of them made no plan. */
        private long[] readSources(byte[][][] m) {
            long[] hashes = new long[AROUND.length];
            for (int k = 0; k < AROUND.length; k++) {
                Object src = sources[k];
                if (src instanceof PlanJob j) {
                    j.run();
                    if (j.failed) return null;
                    if (m != null) m[k] = j.margins;
                    hashes[k] = j.marginsHash;
                } else if (src instanceof Link l) {
                    if (m != null) m[k] = l.margins;
                    hashes[k] = l.marginsHash;
                }
            }
            return hashes;
        }

        /** Its link's work taken as the job's own, nothing planned. */
        private void takeOld() {
            carryIn = old.in;
            carryOut = old.out;
            result = oldDrawn;
            margins = old.margins;
            marginsHash = old.marginsHash;
            free = old.free;
            streets = old.streets;
            read = old.read;
            pictureStamp = old.picture;
            reused = true;
        }

        @Override void work() {
            long t0 = System.nanoTime();
            if (after != null) {
                after.run();
                // It made no plan and took no link, so there is no carry to plan from: neither does this.
                if (after.failed) { failed = true; return; }
            }
            int[] c = after != null ? after.carryOut : given;
            // What it reads of the districts before it about it (readNeighbours()), and a hash of each plan's margins it read.
            byte[][][] m = new byte[AROUND.length][][];
            long[] hashes = readSources(m);
            if (hashes == null) { failed = true; return; }
            // The early exit (batch UP5): planned from what its link was planned from - the same own inputs (the job was made for them), the same carry in and the margins it read - it would come out as the link: take that.
            if (old != null && Arrays.equals(c, old.in) && Arrays.equals(hashes, old.read)) {
                takeOld();
                ms = (System.nanoTime() - t0) / 1e6;
                return;
            }
            if (in == null) { failed = true; return; }
            readGround(in, map.worldKey);
            // What the district before it could not place, as {month, code} pairs, arrivals and departures: the plan merges it into its own events by month (CL3; counts added into its own before).
            in.carry = c;
            read = hashes;
            readNeighbours(d, earlier, m, in);
            DistrictPlan p = DistrictPlan.make(in);
            wallMonth = p.wallMonth;
            wallChange = p.wallChange;
            carryIn = c;
            carryOut = p.overflowLog != null && p.overflowLog.length > 0 ? p.overflowLog.clone() : null;
            result = drawnOf(p, stampOf(own, c));
            margins = marginsOf(p);
            marginsHash = marginsHashOf(margins);
            if (edge) {
                free = freeGround(in, p);
                streets = streetsOf(p);
            }
            ms = (System.nanoTime() - t0) / 1e6;
            // Its picture (0.7.128, batch MM1), from the plan and the ground just read - unless the one kept is of the same plots.
            long t1 = System.nanoTime();
            byte[] plots = DistrictPicture.plotCodes(in, p, map.types, extras);
            pictureStamp = DistrictPicture.stampOf(plots, map.seed, in.x0, in.y0);
            if (pictureStamp != keptPicture) picture = DistrictPicture.of(plots, pictureStamp, map.seed, in.x0, in.y0);
            pictureMs = (System.nanoTime() - t1) / 1e6;
        }

        /** How long it took, in ms: a harness's figure (its plan's; its picture's apart, pictureMs()). */
        public double ms() { return ms; }

        /** How long its picture took, in ms - its plots, and its pixels when it drew them: a harness's figure. */
        public double pictureMs() { return pictureMs; }

        /** Whether it drew a picture (the one kept was not of its plots): a harness's figure. */
        public boolean drewPicture() { return picture != null; }
    }

    /** A band's packing at its edge (R7; the city's, in a city of one band): what its last link carried on, into its edge districts' free ground - their links', or the jobs' that make them. */
    public static final class PackJob extends Job {
        long stamp;
        int band;
        final District[] edges;
        final Object[] from;
        final Object last;
        final BuildingVisual.Type[] types;
        final long[] tileOrder;
        Pack result;

        PackJob(CityMap map, District[] edges, Object[] from, Object last, long[] tileOrder, long epoch) {
            super(map, epoch);
            this.edges = edges; this.from = from; this.last = last; this.types = map.types; this.tileOrder = tileOrder;
        }

        @Override void work() {
            // Each edge district's free ground, copied (the packing takes plots of it), and the stamp its links make - as
            // checkBand() walks them, nearest first - with the carry the band's last district let go.
            int[] p;
            if (last instanceof PlanJob j) {
                j.run();
                // A plan job that made no plan (UP5: a lazy one whose link could not stand) leaves nothing to pack from: no result, and adopt() keeps none.
                if (j.failed) return;
                p = j.carryOut;
            }
            else p = last == null ? null : ((Link) last).out;
            int[] carry = arrivalsOf(p, types.length);
            // ...the plots copied only when there is something to pack (MF1: a second mask, the streets, a clone more a district).
            long[][] free = new long[edges.length][], streets = new long[edges.length][];
            long[] stamps = new long[edges.length];
            for (int i = 0; i < edges.length; i++) {
                if (from[i] instanceof PlanJob j) {
                    j.run();
                    if (j.failed) return;
                    if (carry != null) {
                        free[i] = j.free == null ? null : j.free.clone();
                        streets[i] = j.streets == null ? null : j.streets.clone();
                    }
                    stamps[i] = stampOf(j.own, j.carryIn);
                } else {
                    Link l = (Link) from[i];
                    if (carry != null) {
                        free[i] = l == null || l.free == null ? null : l.free.clone();
                        streets[i] = l == null || l.streets == null ? null : l.streets.clone();
                    }
                    stamps[i] = l == null ? 0 : l.stamp();
                }
            }
            long ps = World.mix(0x5041434BL);
            for (int i = edges.length - 1; i >= 0; i--) ps = World.mix(ps ^ stamps[i]);
            stamp = stampOf(ps, p);
            result = packAtEdge(carry, types, edges, free, streets, tileOrder);
            result.stamp = stamp;
        }
    }

    /**
     * The jobs that make district d's plan current (R7: every district before
     * it in the map's order whose link does not hold, each after the one
     * before it), and, for an edge district, the city's packing after them:
     * to run in this order on one thread, then adopt(). A job already handed
     * out at this epoch is not handed out again. Empty when it is current.
     * The screen's thread.
     */
    public List<Job> planJobs(District d) {
        List<Job> out = new ArrayList<>();
        if (d == null || planned(d)) return out;
        useBand(band(d.chainIndex));
        chainTo(d.chainIndex, out);
        if (isEdge(d)) packAfter(band(d.chainIndex), out);
        return out;
    }

    /** The plan jobs up to the district at chain index i from its band's first, into out; the last job of the chain to it (handed out now or before), or null when its link holds. */
    private PlanJob chainTo(int i, List<Job> out) {
        int b = band(i), start = b * chainBand;
        checkBand(b);
        long e = planEpoch();
        // UP9-A: the band's state is read at each new epoch: an eager band whose last epoch was quiet (an eager job took its link, none moved, none left out) tries lazy again.
        Backoff s = backoff[b];
        if (s.seen != e) { if (s.eager && !s.moved && s.out == 0 && s.took) s.eager = false; s.moved = false; s.took = false; s.out = 0; s.seen = e; }
        District di = chainOrder.get(i);
        if (i < bandValidTo[b]) {
            Drawn got = drawn.get(di);
            if (got != null && got.stamp == links.get(di).stamp()) return null;
            PlanJob p = pending.get(di);
            if (p != null && p.epoch == e) return p;
            // Its link holds: only its plan was let go - drawn again with the carry its link came in with.
            District[] near = earlierOf(di);
            PlanJob j = new PlanJob(this, di, planInputHere(di), null, links.get(di).in, isEdge(di), near, sources(near), e);
            pending.put(di, j);
            out.add(j);
            return j;
        }
        PlanJob prev = null;
        // THE EARLY EXIT (batch UP5): every district after the first that broke whose own stamp still is its link's is handed out with that link,
        // which its job takes in place of planning if the carry out of the job before it and the margins it reads are its link's (run() finds out;
        // most are, a month in one district moving neither). The first time at an epoch it is LAZY, with no input gathered here; one that cannot
        // fails with all that wait on it, and the band is handed out again at this epoch with the input gathered, each job still taking its link
        // where it can: at most one round more than planning every one.
        boolean lazyOk = !s.eager && bandFull[b] != e, redo = false;
        for (int k = bandValidTo[b]; k <= i; k++) {
            District dk = chainOrder.get(k);
            PlanJob p = pending.get(dk);
            if (p != null && p.epoch == e) {
                if (!redo && !p.failed) { prev = p; continue; }
                // ...one handed out at this epoch that made no plan (not yet kept): it and the jobs after it are handed out again, in full.
                redo = true;
                lazyOk = false;
                bandFull[b] = e;
                s.eager = true;
                s.moved = true;
            }
            int[] given = prev == null && k > start ? links.get(chainOrder.get(k - 1)).out : null;
            District[] near = earlierOf(dk);
            long own = ownStamp(dk);
            boolean edgeK = isEdge(dk);
            Link was = links.get(dk);
            PlanJob j;
            boolean keeps = prev != null && was != null && was.own == own && (!edgeK || was.free != null) && Arrays.equals(was.earlier, near);
            if (keeps && lazyOk) {
                j = new PlanJob(this, dk, was, drawn.get(dk), own, prev, edgeK, near, sources(near), e);
                jobsLazy++;
            } else if (keeps) {
                j = new PlanJob(this, dk, planInputHere(dk), prev, given, edgeK, near, sources(near), e, was, drawn.get(dk));
                j.watched = true;
                s.out++;
            } else j = new PlanJob(this, dk, planInputHere(dk), prev, given, edgeK, near, sources(near), e);
            pending.put(dk, j);
            out.add(j);
            prev = j;
        }
        return prev;
    }

    /** How the chain's jobs came out since the map was drawn, as adopt() kept them (batch UP5): {plans made, links taken as they stood, jobs that could do neither, plans made that were not needed, jobs handed out lazy (UP9-A, as handed out)}. A harness's. */
    long[] chainJobs() { return new long[] { jobsPlanned, jobsReused, jobsFailed, jobsWasted, jobsLazy }; }

    /** The links kept as a harness compares them month to month (batch UP5): each district's {own, carry in, carry out, read, margins' hash, the link}. The arrays are the links' own and never written. */
    java.util.Map<District, Object[]> linkSnapshot() {
        java.util.Map<District, Object[]> out = new HashMap<>();
        for (Map.Entry<District, Link> e : links.entrySet()) {
            Link l = e.getValue();
            out.put(e.getKey(), new Object[] { l.own, l.in, l.out, l.read, l.marginsHash, l });
        }
        return out;
    }

    /** District d's plan as kept, null where it was let go (the plans kept are a harness's to compare, never made here). */
    Drawn drawnKept(District d) { return drawn.get(d); }

    /** District d's link and plan let go, as a band's forgetting lets go all of its: a harness's, to see the chain plan one district and take the links of those after it (batch UP5, MapCheck 18). */
    void dropLink(District d) {
        links.remove(d);
        drawn.remove(d);
        bandsStale();
    }

    /** The map's epoch moved (planEpoch()) with nothing else: a harness's, for a chain handed out at a new epoch, the first time lazy. */
    void epochMoves() { changes++; }

    /** Whether district d's band hands its jobs out eager (the lazy try backing off, UP9-A) as of the last epoch its chain was asked at: for MapCheck 18 (UP9). */
    boolean backingOff(District d) {
        sizeBands();
        return backoff[band(d.chainIndex)].eager;
    }

    /** District d's link replaced by a copy whose carry in is a clone with its first entry one more, every other field as it was but the serial (a new one: it is a link made now), as a month that moved the carry arriving would leave it; none for a link with no carry in: for MapCheck 18 (UP9). */
    void carryMoves(District d) {
        Link l = links.get(d);
        if (l == null || l.in == null || l.in.length == 0) return;
        int[] in = l.in.clone();
        in[0]++;
        Link c = new Link(l.own, in, l.out, l.free, l.streets, l.margins, l.marginsHash, l.earlier, l.read, l.surplus, ++jobsHanded);
        c.leftover = l.leftover;
        c.picture = l.picture;
        links.put(d, c);
        bandsStale();
    }

    /** District d's link's margins hash, carry out and stamp as {stamp, margins' hash, hash of the carry out}, null for no link: a harness's. */
    long[] linkDigest(District d) {
        Link l = links.get(d);
        return l == null ? null : new long[] { l.stamp(), l.marginsHash, l.out == null ? 0 : Arrays.hashCode(l.out) + 1L, l.picture };
    }

    /** Each earlier district's plan as a job reads it: its job handed out at this epoch, else its link (it is before the job's district in the map's order, so one or the other holds). */
    private Object[] sources(District[] earlier) {
        Object[] out = new Object[earlier.length];
        for (int k = 0; k < earlier.length; k++) {
            District s = earlier[k];
            if (s == null) continue;
            PlanJob p = pending.get(s);
            out[k] = p != null && p.epoch == planEpoch() ? p : links.get(s);
        }
        return out;
    }

    /** Band b's packing at its edge, after the chain to its last district, into out - unless it is current or handed out at this epoch. */
    private void packAfter(int b, List<Job> out) {
        checkBand(b);
        long e = planEpoch();
        int start = b * chainBand, end = Math.min(districts.size(), start + chainBand);
        Pack cur = packs.get(b);
        if (bandValidTo[b] == end && cur != null && cur.stamp == bandPackWanted[b]) return;
        PackJob was = packings.get(b);
        if (was != null && was.epoch == e) return;
        PlanJob tail = end <= start ? null : chainTo(end - 1, out);
        // Every edge district of the band, the farthest from the founding site first: its link's free ground, or its job's.
        List<District> edges = new ArrayList<>();
        for (int i = end - 1; i >= start; i--) if (isEdge(chainOrder.get(i))) edges.add(chainOrder.get(i));
        Object[] from = new Object[edges.size()];
        for (int i = 0; i < edges.size(); i++) {
            District d = edges.get(i);
            PlanJob p = pending.get(d);
            from[i] = p != null && p.epoch == e ? p : links.get(d);
        }
        Object last = end <= start ? null : tail != null ? tail : links.get(chainOrder.get(end - 1));
        PackJob j = new PackJob(this, edges.toArray(new District[0]), from, last, tileOrder(edges), e);
        j.band = b;
        packings.put(b, j);
        out.add(j);
    }

    /** The edge districts' tiles in the order the packing spreads over them: each a district's index in `edges` and the tile, the farthest tile from the founding site first. */
    private long[] tileOrder(List<District> edges) {
        int n = edges.size() * TILES;
        long[] keys = new long[n];
        double[] dist = new double[n];
        Integer[] idx = new Integer[n];
        for (int i = 0; i < edges.size(); i++) {
            District d = edges.get(i);
            for (int k = 0; k < TILES; k++) {
                int at = i * TILES + k;
                double cx = ((baseDX + d.dx) * TILES_A_SIDE + k % TILES_A_SIDE) * World.TILE + World.TILE / 2.0 - siteX;
                double cy = ((baseDY + d.dy) * TILES_A_SIDE + k / TILES_A_SIDE) * World.TILE + World.TILE / 2.0 - siteY;
                dist[at] = cx * cx + cy * cy;
                keys[at] = ((long) i << 32) | k;
                idx[at] = at;
            }
        }
        Arrays.sort(idx, (a, b) -> dist[a] != dist[b] ? Double.compare(dist[b], dist[a]) : Long.compare(keys[a], keys[b]));
        long[] out = new long[n];
        for (int i = 0; i < n; i++) out[i] = keys[idx[i]];
        return out;
    }

    /** Keeps a job's work: a plan's link and its packed plan, the city's packing. False when it is another map's, or has not run. The screen's thread. */
    public boolean adopt(Job j) {
        if (j == null || j.map != this || !j.done()) return false;
        if (j instanceof PlanJob p) {
            if (pending.get(p.d) == p) pending.remove(p.d);
            if (p.watched) {
                // UP9-A: how an eager job that could take its link came out, told to its band's state if that still is of the epoch the job was made at (a late one changes nothing).
                sizeBands();
                int wb = band(p.d.chainIndex);
                if (wb < backoff.length && p.epoch == backoff[wb].seen) {
                    Backoff w = backoff[wb];
                    w.out--;
                    if (p.failed || !p.reused) w.moved = true;
                    else w.took = true;
                }
            }
            if (p.failed) {
                // A lazy job that could not take its link as it stood (UP5), or one that waited on it: nothing is kept, the band is checked again, and its chain handed out again at this epoch with the input gathered.
                jobsFailed++;
                sizeBands();
                int fb = band(p.d.chainIndex);
                if (fb < bandFull.length) {
                    bandFull[fb] = p.epoch;
                    backoff[fb].eager = true;
                    backoff[fb].moved = true;
                }
                bandsStale();
                return true;
            }
            Link was = links.get(p.d);
            if (p.reused) {
                // A job that took its link's work: its district's link, plan, picture and sidings stand as they were. Not if they moved since it was made (a newer job's link, the band let go): then nothing is kept and the walk finds what holds.
                if (was == p.old) jobsReused++;
                bandsStale();
                return true;
            }
            if (was != null && was.serial > p.serial) return true;
            jobsPlanned++;
            // After the first that broke (it has a job before it), from the very inputs its link was made from: the plan came out as it was, and could have been taken (a harness counts them).
            if (p.after != null && was != null && was.own == p.own && Arrays.equals(was.in, p.carryIn) && Arrays.equals(was.read, p.read)) jobsWasted++;
            long own = p.own;
            if (ownStamp(p.d) == p.own && keepWays(p.d, p.wallMonth, p.wallChange)) {
                own = ownStamp(p.d);
                p.result.stamp = stampOf(own, p.carryIn);
            }
            Link l = new Link(own, p.carryIn, p.carryOut, p.free, p.streets, p.margins, p.marginsHash, p.earlier, p.read, p.result.surplus, p.serial);
            l.leftover = p.result.leftover.clone();
            l.picture = p.pictureStamp;
            links.put(p.d, l);
            drawn.put(p.d, p.result);
            // Its plan's sidings' ways, for the trains' routes (MF1): kept against its link's stamp, the version moved when they change.
            PlanSidings had = planSidings.get(p.d.key);
            if (p.result.sidingWays != null) {
                if (had == null || had.stamp() != l.stamp()) planSidingsVersion++;
                planSidings.put(p.d.key, new PlanSidings(l.stamp(), p.result.sidingWays));
            } else if (had != null) {
                planSidings.remove(p.d.key);
                planSidingsVersion++;
            }
            if (p.picture != null) {
                pictures.put(p.d, p.picture);
                picturesKept++;
            }
            bandsStale();
            return true;
        }
        PackJob k = (PackJob) j;
        if (packings.get(k.band) == k) packings.remove(k.band);
        // A job it waited on made no plan (UP5): no packing, handed out again with the chain in full.
        if (k.result == null) return true;
        checkBand(k.band);
        // Kept when every link of its band holds and they are the ones it packed into.
        int end = Math.min(districts.size(), (k.band + 1) * chainBand);
        if (k.band < bandValidTo.length && bandValidTo[k.band] == end && k.stamp == bandPackWanted[k.band]) packs.put(k.band, k.result);
        return true;
    }

    /** District d's plan for the painter, made here when it is not current - every district before it in the map's order first where its link does not hold, and for an edge district the city's packing - on this thread: a harness's, a probe's, or the view's once its jobs have run. Null for no district. */
    Drawn drawnOf(District d) {
        if (d == null) return null;
        // Three times at most: a chain whose lazy jobs could not take their links is handed out again in full (UP5), and an edge district's packing plans every district, which may let its own plan go from the cache.
        for (int round = 0; round < 3; round++) {
            for (Job j : planJobs(d)) {
                j.run();
                adopt(j);
            }
            Drawn got = drawn.get(d);
            if (got != null && planned(d)) {
                useLaid(d, got);
                return got;
            }
        }
        return drawn.get(d);
    }

    /** Takes up, into the plan got, the streets its band's packing has laid in district d (MF1): a plan lives past a packing, so it keeps which packing it took them from and takes the new one's when that moves. */
    private void useLaid(District d, Drawn got) {
        Pack pk = packs.get(band(d.chainIndex));
        if (got.laidFor == pk) return;
        got.laid = pk == null ? null : pk.laid.get(d);
        got.laidFor = pk;
    }

    /** Every band's packing at its edge, made here when it is not current (a harness's): the whole city drawn. */
    void packed() {
        for (int b = 0; b < bands(); b++) {
            List<Job> out = new ArrayList<>();
            packAfter(b, out);
            for (Job j : out) { j.run(); adopt(j); }
        }
    }

    /** The bands' packings summed: {packed, smaller, none, beyond}; null when one is not current. */
    private int[] packSums() {
        if (!allDrawn()) return null;
        int[] out = new int[4];
        for (int b = 0; b < bands(); b++) {
            Pack p = packs.get(b);
            out[0] += p.packed;
            out[1] += p.smaller;
            out[2] += p.none;
            out[3] += p.beyond;
        }
        return out;
    }

    /** How many buildings the city has no room for in any district's plan, packed at its edge (R7; since 0.7.89 at its band's edge) - and how many of them drawn smaller than their own land, with no ground at all, or past the ground the city owns (FB5): {packed, smaller, none, beyond}. The legend's words read it. */
    public int[] packedCounts() {
        packed();
        int[] p = packSums();
        return p == null ? new int[4] : p;
    }

    /** ...the same, or null when the packing is not current: the screen's thread, which never plans. */
    public int[] packedCountsIfDrawn() {
        return packSums();
    }

    /** How the packed buildings stand (MF1), summed over the bands: {against a street, within REACH of one, at the end of a street laid to them, in the field (no street near), the streets laid, their plots, the longest}; every plan and the packing drawn here first: a harness's. */
    int[] packedWays() {
        packed();
        int[] out = new int[7];
        for (int b = 0; b < bands(); b++) {
            Pack p = packs.get(b);
            if (p == null) continue;
            out[0] += p.touching;
            out[1] += p.reached;
            out[2] += p.laidTo;
            out[3] += p.field;
            out[4] += p.laidStreets;
            out[5] += p.laidPlots;
            out[6] = Math.max(out[6], p.laidLongest);
        }
        return out;
    }

    /** The legend's figures once every plan and the packing are drawn (never planned here: the screen's thread): {buildings packed at the city's edge, plots of road its streets do not carry (star RD2-4) - since 0.7.89 with the highway plots the runs could not lay -, plots of track more than the line uses (FR7 slice 3: the model's track the main line, its sidings and its branches do not take; slice 5: less a dealt spur's plots each, dealtSpurTrack(), which the plans' sidings use)}; null until they are. */
    public long[] legendFiguresIfDrawn() {
        int[] p = packSums();
        if (p == null) return null;
        double surplus = runs.highwayUndrawn();
        for (District d : districts) surplus += links.get(d).surplus;
        return new long[] { p[0], Math.round(surplus), Math.max(0, runs.trackSurplus() - dealtSpurTrack()) };
    }

    /** The track plots of the Rail Spurs dealt to the plans' works (sidingsOf()), a spur's share of the model's spur track each: used by a siding the plans lay, so no longer the legend's "track more than the line uses" (batch FR7 slice 5). */
    long dealtSpurTrack() {
        long dealt = sidingsDealt();
        return spurCount <= 0 ? 0 : dealt * spurTrack / spurCount;
    }

    /** The road the plans have no street for, by kind [0, gravel, paved, highway], over every district (made now if need be), and (0.7.89) the Elevated Highway plots the runs could not lay: a harness's - with the surface drawn, the model's road kind by kind. */
    public double[] leftoverByKind() {
        packed();
        double[] out = new double[4];
        for (District d : districts) {
            Link l = links.get(d);
            if (l != null && l.leftover != null) for (int k = 0; k < 4; k++) out[k] += l.leftover[k];
        }
        out[BuildingVisual.HIGHWAY] += runs.highwayUndrawn();
        return out;
    }

    /** ...the same, made now if need be: a harness's. */
    public long[] legendFigures() {
        packed();
        return legendFiguresIfDrawn();
    }

    /** District d's plan as drawn (made now if need be): a harness's and a probe's. */
    public Drawn drawn(District d) { return drawnOf(d); }

    /** What was carried to district d and what it carried on (R7), counted by type id, null for none - its link's, once planned. (The link holds {month, code} pairs since CL3; countsOf() counts the arrivals less the departures.) */
    public int[][] carried(District d) {
        drawnOf(d);
        Link l = links.get(d);
        return l == null ? new int[2][] : new int[][] { countsOf(l.in, types.length), countsOf(l.out, types.length) };
    }

    /**
     * What was carried to district d as {month, code} pairs, in the order they came (CL3; Link.in), null for none - its link's, once
     * planned. A carry is never written after it is made: not to be written. The playtest's layout watch compares it pair by pair
     * (PT1-M4): carried() counts it by type, and a log changed in its middle (the squaring of an upstream district's log with its
     * plan's counts, DistrictPlan's OVERFLOW LOG) can leave the counts as they were. The link's own array, not a copy:
     * a link's logs are never written once it is made (carryMoves() makes a new link on a clone, a plan's carry out is a
     * clone of its overflow log), so the watch keeps it a month as it is; it is not to be written. Copied, the watch held
     * every district's whole history of carries twice over beside the map's (RES3c, 2026-11-26, the m2389 heap).
     */
    public int[] carriedLog(District d) {
        drawnOf(d);
        Link l = links.get(d);
        return l == null ? null : l.in;
    }

    /**
     * ...and what district d carried on as {month, code} pairs (Link.out: its plan's overflow log, DistrictPlan's OVERFLOW LOG - an
     * arrival that found no place at {its month, its type}, the departure of one at {the month, ~pair}), null for none - its link's,
     * once planned; the band's last district's goes to the packing at the city's edge. The playtest's layout watch reads it (RN1-H-M,
     * THE WORKS SENT ON): an old works the district sent on is not one of its boxes to stand. Nothing in the model reads it.
     */
    public int[] carriedOnLog(District d) {
        drawnOf(d);
        Link l = links.get(d);
        return l == null || l.out == null ? null : l.out.clone();
    }

    /** The links kept (0.7.89: a band's let go past BANDS_KEPT): a harness's. */
    int linksKept() { return links.size(); }

    /** The bytes the kept plans hold: what MapTiles' budget counts. */
    public long plansBytes() {
        long b = 0;
        for (Drawn x : drawn.values()) b += x.bytes();
        return b;
    }

    /**
     * A plan's free ground (R7), for an edge district: a bit a plot of the
     * district's 256 x 256, set where the city owns ground a building may
     * stand on (ET2: World.buildable(), dry and flat or foothill) no street,
     * building, highway or its verge (H5), track or mine's site takes - a
     * field's plots among it, built on last as the plan builds on them.
     * A second plane after it (from DISTRICT x DISTRICT / 64 on, the same
     * way): the dry ground the city does not own that none of those takes,
     * where what no plot of the first holds stands beside the city's streets
     * (FB5, packAtEdge()).
     */
    static long[] freeGround(DistrictPlan.Input in, DistrictPlan p) {
        int f = DistrictPlan.FRAME, words = DISTRICT / 64, past = DISTRICT * words;
        long[] out = new long[2 * past];
        boolean[] taken = new boolean[DistrictPlan.AREA];
        for (int b = 0; b < p.buildings; b++) {
            for (int y = p.by[b]; y < p.by[b] + p.bh[b]; y++) for (int x = p.bx[b]; x < p.bx[b] + p.bw[b]; x++) taken[y * f + x] = true;
        }
        for (int y = 0; y < DISTRICT; y++) {
            for (int x = 0; x < DISTRICT; x++) {
                int q = y * f + x;
                if (!World.buildable(in.terrain[q], in.relief[q])) continue;
                if (taken[q] || p.street[q] != 0 || in.fixed[q] != 0 || in.site[q] == DistrictPlan.SITE_MINED || p.siding != null && p.siding[q] != 0) continue;
                boolean verge = false;
                for (int dy = -1; dy <= 1 && !verge; dy++) {
                    for (int dx = -1; dx <= 1 && !verge; dx++) {
                        int ax = x + dx, ay = y + dy;
                        if (ax >= 0 && ay >= 0 && ax < f && ay < f && in.fixed[ay * f + ax] == DistrictPlan.FIXED_HIGHWAY) verge = true;
                    }
                }
                if (verge) continue;
                out[(in.owned[q] ? 0 : past) + y * words + (x >>> 6)] |= 1L << (x & 63);
            }
        }
        return out;
    }

    /*
     * ----- PACKED AT THE BUILT EDGE (MF1, 2026-10-28) -----
     *
     * Jerus (2026-10-23), of the far, empty land of his city dotted with small buildings on an even grid: "i understand
     * mines and wells, but these werent either". They were the buildings his legend counts as packed without a street (194,
     * 90 and 40 in his shots): R7 put each on the next tile's first free corner, the tiles in turn from the farthest from
     * the founding site, so one to a tile, a lattice of them over ground with no street for kilometres. His call: "an
     * overflow building stands at the built edge beside the streets it belongs to, with a street laid to it; no lone grid
     * in the fields." So each stands where its district's plan has a street: against it, else within REACH of it, else
     * with a street laid straight out to the first it meets (LAID_MOST plots at the most, an unmade street, a TRACK: the
     * city has bought no road for it, so the road the model paid for is drawn as it was). Only a building none of those
     * holds, in a district with no street near its free ground, still stands in the field, as R7 stood them. The tiles are
     * still taken from the farthest from the founding site, but each is filled before the next, so they stand together.
     */

    /** The longest street laid to a packed building, in plots: 8, one lattice width (MF1). */
    static final int LAID_MOST = TilePainter.JUNCTION_APART;

    /** The ways a packed building may stand, in the order they are tried: against a street (within a plot of one, across corners), within REACH of one, with a street laid to it, or - none of these held it, its district having no street near - in the field. */
    static final int AGAINST = 0, REACHED = 1, LAID = 2, FIELD = 3, WAYS = 4;

    /** A tile's interior holds a box no larger than this a side: 31 plots, off its arterial lines. */
    static final int INTERIOR_MOST = World.TILE - 1;

    /** The code a laid street is drawn with: an unmade street (TRACK), no width. */
    static final byte LAID_CODE = (byte) DistrictPlan.TRACK;

    /** The plots of a plan's streets (MF1), for an edge district: a bit a plot of the district as freeGround() has them, set where the plan lays a street of any kind but one beneath a highway - the streets a building is within REACH of (PlanCheck's). */
    static long[] streetsOf(DistrictPlan p) {
        int f = DistrictPlan.FRAME, words = DISTRICT / 64;
        long[] out = new long[DISTRICT * words];
        for (int y = 0; y < DISTRICT; y++) {
            for (int x = 0; x < DISTRICT; x++) {
                int kind = p.street[y * f + x] & DistrictPlan.KIND_MASK;
                if (kind != DistrictPlan.NONE && kind != DistrictPlan.UNDER) out[y * words + (x >>> 6)] |= 1L << (x & 63);
            }
        }
        return out;
    }

    /** A district's plot mask grown by `steps` plots every way, across corners (a plot within `steps` of a set one, as the plan's reach is). */
    static long[] dilate(long[] src, int steps) {
        int words = DISTRICT / 64;
        long[] a = src.clone(), b = new long[a.length];
        for (int s = 0; s < steps; s++) {
            for (int y = 0; y < DISTRICT; y++) {
                int o = y * words;
                for (int w = 0; w < words; w++) {
                    long v = a[o + w];
                    long up = v << 1 | (w > 0 ? a[o + w - 1] >>> 63 : 0);
                    long down = v >>> 1 | (w + 1 < words ? a[o + w + 1] << 63 : 0);
                    b[o + w] = v | up | down;
                }
            }
            for (int y = 0; y < DISTRICT; y++) {
                int o = y * words;
                for (int w = 0; w < words; w++) {
                    long v = b[o + w];
                    if (y > 0) v |= b[o - words + w];
                    if (y + 1 < DISTRICT) v |= b[o + words + w];
                    a[o + w] = v;
                }
            }
        }
        return a;
    }

    private static boolean bit(long[] m, int x, int y) {
        return x >= 0 && y >= 0 && x < DISTRICT && y < DISTRICT && (m[y * (DISTRICT / 64) + (x >>> 6)] & (1L << (x & 63))) != 0;
    }

    private static void set(long[] m, int x, int y, boolean on) {
        int i = y * (DISTRICT / 64) + (x >>> 6);
        if (on) m[i] |= 1L << (x & 63);
        else m[i] &= ~(1L << (x & 63));
    }

    /** Whether any plot of the w x h box at (x, y) is set in m. */
    private static boolean anySet(long[] m, int x, int y, int w, int h) {
        for (int yy = y; yy < y + h; yy++) {
            int row = yy * (DISTRICT / 64);
            for (int xx = x; xx < x + w; xx++) if ((m[row + (xx >>> 6)] & (1L << (xx & 63))) != 0) return true;
        }
        return false;
    }

    /** An edge district's ground as the packing works it: its free plots and its streets, the plots against a street and within REACH of one, and within LAID_MOST + 1 of one, where a street may be laid from (all as freeGround(): a bit a plot of the district), and the streets laid in it so far, each tile's codes. */
    private static final class Ground {
        final long[] free, street, against, reach, near;
        byte[][] laid;

        Ground(long[] free, long[] street) {
            this.free = free;
            this.street = street;
            this.against = dilate(street, 1);
            this.reach = dilate(against, TilePainter.REACH - 1);
            this.near = dilate(reach, LAID_MOST + 1 - TilePainter.REACH);
        }
    }

    /** The shapes each tile is known to hold no box of, at one way of standing: free ground only shrinks, so a shape that did not fit does not later (until a street is laid near the tile, which clear() answers). */
    private static final class Fails {
        final int[][] w, h;
        final int[] n;

        Fails(int tiles) {
            w = new int[tiles][];
            h = new int[tiles][];
            n = new int[tiles];
        }

        boolean holds(int ti, int ww, int hh) {
            for (int f = 0; f < n[ti]; f++) {
                int a = w[ti][f], b = h[ti][f];
                if ((ww >= a && hh >= b) || (ww >= b && hh >= a)) return true;
            }
            return false;
        }

        void add(int ti, int ww, int hh) {
            if (w[ti] == null) { w[ti] = new int[4]; h[ti] = new int[4]; }
            if (n[ti] == w[ti].length) { w[ti] = Arrays.copyOf(w[ti], n[ti] * 2); h[ti] = Arrays.copyOf(h[ti], n[ti] * 2); }
            w[ti][n[ti]] = ww;
            h[ti][n[ti]] = hh;
            n[ti]++;
        }

        void clear(int ti) { n[ti] = 0; }
    }

    /** Where a packed building stands: district (an index in the edges), tile, its box in the tile's plots, and the street laid to it (plots of the district, y x DISTRICT + x, from the box outward; null for none). */
    private record Spot(int di, int k, int x, int y, int w, int h, int[] laid) { }

    /**
     * PACKED AT THE CITY'S EDGE (R7; spec 2.6: "a city with no room anywhere
     * packs them at its edge, without a street, and the map's legend says how
     * many"; since MF1 beside a street, above). What the last district
     * carried on, in arrival order, each into the edge districts'
     * free ground - on a tile's interior, off its arterial lines, so it stands
     * on one tile and blocks no street the cells may yet lay - against a street
     * first, then within REACH of one, then with a street laid to it, in the
     * tiles from the farthest from the founding site, each tile filled before
     * the next; one none of these holds, in the field, on the first tile
     * that holds it. One no free box holds whole is drawn as the largest square
     * any tile still has (0.7.64's rule for a building no box held), at least a
     * plot; with none left at all it stands past the city's own ground, whole,
     * on the dry ground beside it the city does not own (freeGround()'s second
     * plane) - against a street, within REACH of one or with a street laid to
     * it, never in the field (FB5, below) - and only one none of those holds
     * is counted, not drawn.
     *
     * PAST THE CITY'S GROUND (FB5, 2026-11-17; DM3). The model's land is the
     * city's holdings, and a building takes its type's land of them (a house
     * 0.83 of a plot); the map draws it on whole plots (a house one), and the
     * plans' streets take a share besides. So a city the model has built to
     * its last plot has more buildings than its ground has plots: MapCheck 1's
     * city on AQ1's path, its land 99.3% built at month 121, had 3,251 plots of
     * buildings against 3,055 dry plots owned, and 133 to 135 buildings found no
     * ground and were not drawn (DM3; WG2's path, 27 at month 91). What the
     * city's ground cannot hold now stands at its edge past it, as a town's
     * last sheds stand past its line, and is counted apart (`beyond`); a city
     * whose own ground holds all it packs is drawn as before, plot for plot.
     */
    static Pack packAtEdge(int[] carry, BuildingVisual.Type[] types, District[] edges, long[][] free, long[][] streets, long[] tileOrder) {
        Pack out = new Pack();
        if (carry == null) return out;
        int nt = tileOrder.length, plane = DISTRICT * (DISTRICT / 64);
        Ground[] gr = new Ground[edges.length], past = new Ground[edges.length];
        for (int i = 0; i < edges.length; i++) {
            if (free[i] == null || streets[i] == null) continue;
            gr[i] = new Ground(free[i].length > plane ? Arrays.copyOf(free[i], plane) : free[i], streets[i]);
            // The ground past the city's: its own free plots and its own against, reach and near, dilated from the plan's streets and
            // grown only by the streets laid to its own boxes. The street mask alone is the same array, so a street laid to a box on
            // either plane is one the other's laidTo() walk can end at (where its near lets it look); its against and reach do not grow.
            if (free[i].length > plane) past[i] = new Ground(Arrays.copyOfRange(free[i], plane, 2 * plane), streets[i]);
        }
        int[][] tiOf = new int[edges.length][TILES];
        for (int m = 0; m < nt; m++) tiOf[(int) (tileOrder[m] >>> 32)][(int) tileOrder[m]] = m;
        Fails[] fails = new Fails[WAYS], pastFails = new Fails[WAYS];
        for (int w = 0; w < WAYS; w++) { fails[w] = new Fails(nt); pastFails[w] = new Fails(nt); }
        List<Integer>[][] boxes = new List[edges.length][TILES];
        // Keep the space earlier arrivals found. Share the searches within each uninterrupted run of a type.
        for (int next = 0; next < carry.length;) {
            int t = carry[next];
            int[] fp = BuildingVisual.footprint(types[t]);
            // Where this type's next building is looked for, by the size it is drawn at (the whole, then each smaller square): from the tile the last stood on.
            int[][] cursor = new int[INTERIOR_MOST + 1][];
            int top = Math.min(INTERIOR_MOST, Math.max(fp[0], fp[1]) - 1);
            int[] sqFrom = { top, top };
            int[] pastCursor = new int[WAYS];
            for (; next < carry.length && carry[next] == t; next++) {
                out.packed++;
                Spot s = null;
                boolean small = false;
                for (int pass = 0; pass < 2 && s == null; pass++) {
                    int lo = pass == 0 ? AGAINST : FIELD, hi = pass == 0 ? LAID : FIELD;
                    if (cursor[0] == null) cursor[0] = new int[WAYS];
                    s = place(gr, tileOrder, fails, cursor[0], lo, hi, fp[0], fp[1]);
                    for (int sq = sqFrom[pass]; sq >= 1 && s == null; sq--) {
                        if (cursor[sq] == null) cursor[sq] = new int[WAYS];
                        s = place(gr, tileOrder, fails, cursor[sq], lo, hi, Math.min(fp[0], sq), Math.min(fp[1], sq));
                        if (s != null) { small = true; sqFrom[pass] = sq; }
                    }
                }
                // None of the city's own ground holds it: whole, past it, beside a street.
                boolean beyond = false;
                if (s == null) {
                    s = place(past, tileOrder, pastFails, pastCursor, AGAINST, LAID, fp[0], fp[1]);
                    beyond = s != null;
                }
                if (s == null) { out.none++; continue; }
                if (small) out.smaller++;
                if (beyond) out.beyond++;
                Ground g = beyond ? past[s.di()] : gr[s.di()];
                int bx = (s.k() % TILES_A_SIDE) * World.TILE + s.x(), by = (s.k() / TILES_A_SIDE) * World.TILE + s.y();
                if (boxes[s.di()][s.k()] == null) boxes[s.di()][s.k()] = new ArrayList<>();
                boxes[s.di()][s.k()].add(box(s.x(), s.y(), s.w(), s.h(), true) | (t << BOX_TYPE_SHIFT));
                // How it stands, read off the masks before its plots are taken.
                if (s.laid() != null) out.laidTo++;
                else if (anySet(g.against, bx, by, s.w(), s.h())) out.touching++;
                else if (anySet(g.reach, bx, by, s.w(), s.h())) out.reached++;
                else out.field++;
                for (int y = by; y < by + s.h(); y++) for (int x = bx; x < bx + s.w(); x++) set(g.free, x, y, false);
                if (s.laid() == null) continue;
                out.laidStreets++;
                out.laidPlots += s.laid().length;
                out.laidLongest = Math.max(out.laidLongest, s.laid().length);
                if (g.laid == null) g.laid = new byte[TILES][];
                for (int q : s.laid()) {
                    int lx = q % DISTRICT, ly = q / DISTRICT, tk = (ly / World.TILE) * TILES_A_SIDE + lx / World.TILE;
                    set(g.free, lx, ly, false);
                    set(g.street, lx, ly, true);
                    for (int dy = -(LAID_MOST + 1); dy <= LAID_MOST + 1; dy++) {
                        for (int dx = -(LAID_MOST + 1); dx <= LAID_MOST + 1; dx++) {
                            int ax = lx + dx, ay = ly + dy;
                            if (ax < 0 || ay < 0 || ax >= DISTRICT || ay >= DISTRICT) continue;
                            set(g.near, ax, ay, true);
                            if (Math.abs(dx) <= TilePainter.REACH && Math.abs(dy) <= TilePainter.REACH) set(g.reach, ax, ay, true);
                            if (Math.abs(dx) <= 1 && Math.abs(dy) <= 1) set(g.against, ax, ay, true);
                        }
                    }
                    if (g.laid[tk] == null) g.laid[tk] = new byte[TilePainter.PLOTS];
                    g.laid[tk][(ly % World.TILE) * World.TILE + lx % World.TILE] = LAID_CODE;
                    // The tiles about it may now hold what they did not: asked again.
                    for (int dy = -1; dy <= 1; dy++) {
                        for (int dx = -1; dx <= 1; dx++) {
                            int ux = tk % TILES_A_SIDE + dx, uy = tk / TILES_A_SIDE + dy;
                            if (ux < 0 || uy < 0 || ux >= TILES_A_SIDE || uy >= TILES_A_SIDE) continue;
                            for (int w = 0; w < WAYS; w++) { fails[w].clear(tiOf[s.di()][uy * TILES_A_SIDE + ux]); pastFails[w].clear(tiOf[s.di()][uy * TILES_A_SIDE + ux]); }
                        }
                    }
                }
                // ...and the buildings of this type still to stand look again from the first tile, against the street just laid.
                for (int[] c : cursor) if (c != null) { c[AGAINST] = 0; c[REACHED] = 0; }
                pastCursor[AGAINST] = 0;
                pastCursor[REACHED] = 0;
            }
        }
        for (int i = 0; i < edges.length; i++) {
            int[][] per = null;
            for (int k = 0; k < TILES; k++) {
                if (boxes[i][k] == null) continue;
                if (per == null) per = new int[TILES][];
                per[k] = new int[boxes[i][k].size()];
                for (int b = 0; b < per[k].length; b++) per[k][b] = boxes[i][k].get(b);
            }
            if (per != null) out.boxes.put(edges[i], per);
            // The streets laid past the city's ground drawn with those on it: one tile's codes.
            if (past[i] != null && past[i].laid != null) {
                if (gr[i].laid == null) gr[i].laid = new byte[TILES][];
                for (int k = 0; k < TILES; k++) {
                    byte[] b = past[i].laid[k];
                    if (b == null) continue;
                    if (gr[i].laid[k] == null) gr[i].laid[k] = b;
                    else for (int q = 0; q < b.length; q++) if (b[q] != 0) gr[i].laid[k][q] = b[q];
                }
            }
            if (gr[i] != null && gr[i].laid != null) out.laid.put(edges[i], gr[i].laid);
        }
        return out;
    }

    /** The first spot for a w x h building (or h x w) in the ways lo to hi, each way over the tiles from the cursor's: the tile the last of its kind took first. Null when no tile holds it in any of them. */
    private static Spot place(Ground[] gr, long[] tileOrder, Fails[] fails, int[] cursor, int lo, int hi, int w, int h) {
        int nt = tileOrder.length;
        for (int way = lo; way <= hi; way++) {
            for (int m = cursor[way]; m < nt; m++) {
                Spot s = fitTile(gr, tileOrder[m], w, h, way, fails[way], m);
                if (s != null) {
                    cursor[way] = m;
                    return s;
                }
            }
            cursor[way] = nt;
        }
        return null;
    }

    /**
     * The first spot, in rows, on tile key (edge index << 32 | tile) of the free ground where a w x h box - or h x w - fits inside the tile's interior
     * and stands the way asked: against a street, within REACH of one (some plot of it in those masks), with a street that can be laid to it
     * (laidTo(): a plot of it within LAID_MOST + 1 of a street at the least), or - FIELD - anywhere. Null, and the shape remembered as not held
     * there, when there is none. The tile's rows are read as 32-bit words and a box's places found by shifts and ands, a row of them at a time
     * (MF1: the plot by plot search of R7 took ten times the time with four ways to stand to try).
     */
    private static Spot fitTile(Ground[] gr, long key, int w, int h, int way, Fails fails, int ti) {
        if (fails.holds(ti, w, h)) return null;
        int di = (int) (key >>> 32), k = (int) key, tile = World.TILE;
        Ground g = gr[di];
        if (g != null) {
            int bx = (k % TILES_A_SIDE) * tile, by = (k / TILES_A_SIDE) * tile;
            long[] mask = way == AGAINST ? g.against : way == REACHED ? g.reach : way == LAID ? g.near : null;
            int[] free = new int[tile], near = new int[tile];
            int any = 0;
            for (int y = 0; y < tile; y++) {
                free[y] = rowOf(g.free, bx, by + y);
                near[y] = mask == null ? -1 : rowOf(mask, bx, by + y);
                any |= free[y] & near[y];
            }
            // No free plot where the way asks for one: nothing of any shape fits here.
            if (any == 0) {
                fails.add(ti, 1, 1);
                return null;
            }
            for (int turn = 0; turn < 2; turn++) {
                int ww = turn == 0 ? w : h, hh = turn == 0 ? h : w;
                if (turn == 1 && w == h) break;
                if (ww > INTERIOR_MOST || hh > INTERIOR_MOST) continue;
                int[] fit = new int[tile], hit = new int[tile];
                for (int y = 0; y < tile; y++) {
                    fit[y] = runOf(free[y], ww, true);
                    hit[y] = mask == null ? -1 : runOf(near[y], ww, false);
                }
                down(fit, hh, true);
                if (mask != null) down(hit, hh, false);
                // The box's first plot in the interior: columns 1 to tile - ww.
                int columns = (int) (((1L << (tile + 1 - ww)) - 1) & ~1L);
                for (int y = 1; y + hh <= tile; y++) {
                    int cand = fit[y] & hit[y] & columns;
                    while (cand != 0) {
                        int x = Integer.numberOfTrailingZeros(cand);
                        cand &= cand - 1;
                        int[] laid = null;
                        if (way == LAID) {
                            laid = laidTo(g, bx + x, by + y, ww, hh);
                            if (laid == null) continue;
                        }
                        return new Spot(di, k, x, y, ww, hh, laid);
                    }
                }
            }
        }
        fails.add(ti, w, h);
        return null;
    }

    /** A tile's row y (a plot row of the district) of mask m, its 32 plots as the bits of an int: bit x the plot x from the tile's west edge bx. */
    private static int rowOf(long[] m, int bx, int y) {
        return (int) (m[y * (DISTRICT / 64) + (bx >>> 6)] >>> (bx & 63));
    }

    /** A row's w-wide runs: bit x set where all of plots x to x + w - 1 are set (`all`), or where any is. */
    private static int runOf(int row, int w, boolean all) {
        int a = row, len = 1;
        while (len * 2 <= w) {
            a = all ? a & (a >>> len) : a | (a >>> len);
            len *= 2;
        }
        if (len < w) a = all ? a & (a >>> (w - len)) : a | (a >>> (w - len));
        return a;
    }

    /** The rows of a tile in place as the and (`all`) or the or of themselves and the h - 1 rows below: row y holds what rows y to y + h - 1 do, and none where they run off the tile. */
    private static void down(int[] rows, int h, boolean all) {
        int n = rows.length, len = 1;
        while (len * 2 <= h) {
            for (int y = 0; y < n; y++) rows[y] = y + len >= n ? (all ? 0 : rows[y]) : all ? rows[y] & rows[y + len] : rows[y] | rows[y + len];
            len *= 2;
        }
        if (len < h) for (int y = 0; y < n; y++) rows[y] = y + h - len >= n ? (all ? 0 : rows[y]) : all ? rows[y] & rows[y + h - len] : rows[y] | rows[y + h - len];
    }

    /**
     * The street laid to the w x h box at (x, y) of a district (MF1): straight out from a side - west, east, north, south, from the middle of the side
     * and then the plots beside it - over free ground, to the first street it comes against, LAID_MOST plots at the most; the plots, the box's side first.
     * It ends against exactly one street plot, one that is no crossing of four ways already (so it makes a T, never a +), and no plot of it is against any
     * other: a branch, never a short cut. Null when no side has one.
     */
    private static int[] laidTo(Ground g, int x, int y, int w, int h) {
        for (int side = 0; side < 4; side++) {
            int len = side < 2 ? h : w;
            for (int s = 0; s < len; s++) {
                int p = len / 2 + ((s & 1) == 0 ? s / 2 : -(s + 1) / 2);
                if (p < 0 || p >= len) continue;
                int sx = side == 0 ? x - 1 : side == 1 ? x + w : x + p, sy = side == 2 ? y - 1 : side == 3 ? y + h : y + p;
                int dx = side == 0 ? -1 : side == 1 ? 1 : 0, dy = side == 2 ? -1 : side == 3 ? 1 : 0;
                int[] got = walkOut(g, sx, sy, dx, dy);
                if (got != null) return got;
            }
        }
        return null;
    }

    /** ...one walk of it: from (sx, sy) in direction (dx, dy). */
    private static int[] walkOut(Ground g, int sx, int sy, int dx, int dy) {
        int[] plots = new int[LAID_MOST];
        for (int j = 0; j < LAID_MOST; j++) {
            int cx = sx + dx * j, cy = sy + dy * j;
            if (cx < 1 || cy < 1 || cx >= DISTRICT - 1 || cy >= DISTRICT - 1 || !bit(g.free, cx, cy)) return null;
            plots[j] = cy * DISTRICT + cx;
            int n = 0, ax = 0, ay = 0;
            for (int d = 0; d < 4; d++) {
                int nx = cx + TilePainter.DX[d], ny = cy + TilePainter.DY[d];
                if (bit(g.street, nx, ny)) { n++; ax = nx; ay = ny; }
            }
            if (n == 0) continue;
            if (n > 1) return null;
            int ways = 0;
            for (int d = 0; d < 4; d++) if (bit(g.street, ax + TilePainter.DX[d], ay + TilePainter.DY[d])) ways++;
            return ways <= 2 ? Arrays.copyOf(plots, j + 1) : null;
        }
        return null;
    }

    /* =====================================================================
       THE DISTRICT PICTURES (0.7.128, batch MM1; docs/studies/spec-globe.md
       8.2)

       Each built district's 32 x 32 picture for the far views
       (DistrictPicture): drawn by its PlanJob from the plan it has just
       drawn - on the map view's worker, "city-map", or a harness's thread -
       and kept here by a stamp of the plots it is drawn from
       (DistrictPicture.stampOf(), star MM1-6), so a plan drawn again the
       same draws no picture and a month redraws only the districts whose
       plots it moved. Kept PICTURES_KEPT at most, the last
       used; never saved (star MM1-1): drawn again from the plans after a
       load. The far nodes read them (MapTiles.nodePixels()) and hand out
       the jobs that draw those they lack (pictureJobs()).
       ===================================================================== */

    /** How many districts' pictures are kept, the last used: 128 (star MM1-2) - a far view of up to 128 built districts (Jerus's city has 93) in DistrictPicture.BYTES each, 0.14 MB, within the view's 48 MB with the rest (MapTiles.budgetBytes(), 0.34 MB under it before them); a view of more asks for none (MapTiles.picturesFit()). */
    public static final int PICTURES_KEPT = 128;

    private final Map<District, DistrictPicture> pictures = new LinkedHashMap<>(PICTURES_KEPT * 2, 0.75f, true) {
        @Override protected boolean removeEldestEntry(Map.Entry<District, DistrictPicture> e) { return size() > PICTURES_KEPT; }
    };

    /** How many pictures have been kept since the map was drawn, each drawn for plots the one kept before it was not: what the far view repaints a waiting node on, and a harness counts a month's redraws by. */
    private long picturesKept;

    /** The boxes the runs and the shore stand on district d's ground, as the painter draws them over its plan (fillInput()): its yards as Rail Terminals and its terminals and tank farms, each {x, y, w, h, type id} in the district's plots, the box's first plot in it. The map's thread. */
    int[] extrasIn(District d) {
        long x0 = (baseDX + d.dx) * DISTRICT, y0 = (baseDY + d.dy) * DISTRICT;
        List<int[]> boxes = new ArrayList<>();
        List<long[]> laid = runs.yards();
        for (int yi = 0; yi < laid.size(); yi++) {
            long[] yd = laid.get(yi);
            int terminal = yardTypeOf(yi);
            if (terminal < 0 || yd[0] < x0 || yd[1] < y0 || yd[0] >= x0 + DISTRICT || yd[1] >= y0 + DISTRICT) continue;
            boxes.add(new int[] { (int) (yd[0] - x0), (int) (yd[1] - y0), (int) yd[2], (int) yd[3], terminal });
        }
        for (CityShore.Work wk : shore.works()) {
            if (wk.x0() < x0 || wk.y0() < y0 || wk.x0() >= x0 + DISTRICT || wk.y0() >= y0 + DISTRICT) continue;
            boxes.add(new int[] { (int) (wk.x0() - x0), (int) (wk.y0() - y0), wk.w(), wk.h(), wk.type() });
        }
        int[] out = new int[5 * boxes.size()];
        for (int i = 0; i < boxes.size(); i++) System.arraycopy(boxes.get(i), 0, out, 5 * i, 5);
        return out;
    }

    /** District d's picture when it is its plan's, the plan current - every link before it in its band holding - else null: the screen's thread, which never plans. */
    public DistrictPicture pictureIfCurrent(District d) {
        if (d == null) return null;
        DistrictPicture pic = pictures.get(d);
        if (pic == null) return null;
        int b = band(d.chainIndex);
        checkBand(b);
        if (d.chainIndex >= bandValidTo[b]) return null;
        Link l = links.get(d);
        return l != null && pic.stamp == l.picture ? pic : null;
    }

    /**
     * The jobs that draw district d's picture: its plan's chain, as
     * planJobs() hands it out but for its band's packing at the edge, which
     * a picture does not draw (star MM1-3); or, where its plan is current
     * and its picture is not kept (let go past PICTURES_KEPT), its plan
     * drawn again for it. To run in order on one thread, then adopt(). Empty
     * when its picture is current. The screen's thread.
     */
    public List<Job> pictureJobs(District d) {
        List<Job> out = new ArrayList<>();
        if (d == null || pictureIfCurrent(d) != null) return out;
        useBand(band(d.chainIndex));
        if (chainTo(d.chainIndex, out) != null) return out;
        PlanJob p = pending.get(d);
        long e = planEpoch();
        if (p != null && p.epoch == e) return out;
        Link l = links.get(d);
        if (l == null) return out;
        District[] near = earlierOf(d);
        PlanJob j = new PlanJob(this, d, planInputHere(d), null, l.in, isEdge(d), near, sources(near), e);
        pending.put(d, j);
        out.add(j);
        return out;
    }

    /** District d's picture, drawn here when it is not current (pictureJobs() run and kept on this thread): a harness's and a probe's. */
    public DistrictPicture picture(District d) {
        for (int round = 0; round < 3; round++) {
            DistrictPicture p = pictureIfCurrent(d);
            if (p != null) return p;
            for (Job j : pictureJobs(d)) {
                j.run();
                adopt(j);
            }
        }
        return pictureIfCurrent(d);
    }

    /** How many pictures have been kept since the map was drawn (picturesKept). */
    public long picturesKept() { return picturesKept; }

    /** The pictures kept now: what MapTiles' budget counts PICTURES_KEPT of, DistrictPicture.BYTES each. */
    public int picturesHeld() { return pictures.size(); }

    /** The band district d's links are kept in (CHAIN_BAND districts of the chain's own order, MB1, a band): what a far view counts the bands it would plan by (MapTiles.picturesFit()). */
    public static int bandOf(District d) { return band(d.chainIndex); }

    /* =====================================================================
       THE RUNS: THE CITY'S HIGHWAYS AND RAILWAY ON CORRIDORS (0.7.89, batch
       RD3; the project's spec-roads-and-ports.md 2.7 and 2.8)

       From 0.7.72 to 0.7.88 each district laid its own highways and track
       from its first road tile's hub (THE NETWORK, its road tiles, hubs and
       main streets worked out since 0.7.88 for that alone): a city's six
       highways were six stubs, each crossing itself, and at 0.7.88 a short
       highway floated inside a block of Jerus's city. Since 0.7.89 they are
       the city's RUNS (CityRuns): laid city-wide, month by month, on
       corridors from the founding site's lines - the railway's from the
       city's mine nearest the founding site - straight by preference, never
       moved, the newest end taken first; kept here and in the sidecar
       (FORMAT 5). Each district's plan is drawn round them (their plots
       fixed, a verge either side of a highway: H5) and the painter draws them
       plot for plot. A Rail Terminal is the railway's YARD, on its track in
       the cell nearest a mine; one the runs find no place for is its
       district's plan's to draw. What the runs cannot lay - no ground left
       for a corridor - is counted, and the legend says so. Since 0.8.1
       (batch FR0) each net's spine lies toward the city's GATEWAY
       (Gateways: found once, at the first highway, track or yard, and kept
       in the sidecar, FORMAT 8), and worldLines() carries each net on from
       the arm that meets the city's edge on dry ground toward the world.
       Since FR7 slice 3 (2026-10-18) the railway is laid only on a train's
       way: its main line (the gate arm), a siding into a bulk mined site for
       each Rail Spur, a branch to a further yard beside the largest group of
       mines - and the track plots the model has past those are not drawn but
       counted, "plots of track more than the line uses" (CityRuns, THE
       RAILWAY'S WAYS; Jerus: "why all the other rails they are dead ends").
       A Rail Depot is a small yard of its own size and sidings; trainRoutes()
       runs a bulk unit train straight to each siding. Works the district
       plans place are not served by the runs: the plans are drawn round the
       runs, and a siding laid after them would move the plans' own ground.
       Since FR7 slice 5 (2026-10-19) they are served inside the plans: the
       spurs the runs' sidings left are dealt (sidingsOf()) to the districts
       the main line crosses that hold bulk works, and each plan lays a
       siding to its largest, after its buildings stand (DistrictPlan
       sidings()). Their trains (MF1, 2026-10-28): a plan's sidings' ways are
       kept as its corners when it is adopted (Drawn.sidingWays, planSidings),
       and trainRoutes() runs a route to each (planSidingRoutes()), rounded
       with the rest, so the drawn arcs are the trains' way; only a siding a
       unit train fits on is drawn (sidingLeast()), the rest are stubs.
       ===================================================================== */

    /** Bumped whenever free ground is measured again (a purchase): what a run waiting on the ground is tried again on. */
    private long landVersion;

    /** The city's highways and railway (spec 2.7, 2.8). */
    private CityRuns runs = guarded(new CityRuns());

    /* ----- UP9-B: the reserves' guard moves with the mines and the works (2026-11-09) ----- */

    /*
     * WHY (MP1-C; Jerus took the recommended way, 2026-10-31): the guard's version was the map's `changes`, which moves with every district's count
     * (syncLand, reconcile, add), with dropLink in the plan chain and with the screen's picture setters, so at x 80 CityRuns.reservesIn()'s cache
     * was cleared every month, maybe in the middle of the chain, and every district that moved found its plan input's reserves again (some 25 ms a
     * month on the screen's thread). The guard blocks a reserve only by the shore's works and the mines on their sites (reserveBlocked()), so its
     * version is now a digest of exactly those (guardDigest()), kept against `changes` and worked out again only when that moved. MapCheck 18 counts
     * how often the reserves are found again and asserts the digest is never stale.
     */

    /** The guard's digest as last worked out, and the `changes` it was worked out at (Long.MIN_VALUE for never). */
    private long guardDigestKept;
    private long guardDigestAt = Long.MIN_VALUE;

    /** The runs given the works an interchange's reserve may not take (batch FR7, InterchangeGround.Guard): the mines on their sites and the shore's works. */
    private CityRuns guarded(CityRuns r) {
        r.setReserveGuard(new InterchangeGround.Guard() {
            @Override public boolean blocked(long x0, long y0, long x1, long y1) { return reserveBlocked(x0, y0, x1, y1); }

            // UP9-B: only a mine on its site or a work on the shore moves what blocked() says, and the digest moves with those alone.
            @Override public long version() { return guardDigest(); }
        });
        return r;
    }

    /** The guard's version: the digest of the blockers, kept against `changes`, which is read after sitedNow() as placeSited() may move it. */
    private long guardDigest() {
        sitedNow();
        long at = changes;
        if (at != guardDigestAt) {
            guardDigestKept = digestOfBlockers(false);
            guardDigestAt = at;
        }
        return guardDigestKept;
    }

    /** The guard's digest worked out afresh, every district's part built again and the kept ones ignored: for MapCheck 18 (UP9). */
    long guardDigestFresh() {
        sitedNow();
        return digestOfBlockers(true);
    }

    /* ----- UP9-C: the digest kept by district (2026-11-09) ----- */

    /*
     * WHY: the digest above is worked out again whenever `changes` moved, and every reconcile moves it with every district it touched; each such
     * district's `version` moved too, and siteList() is kept by that version, so every recompute built the lists of every district that has site runs
     * afresh: some 15 recomputes in the 13 months MapCheck 5 times (about one a month), each of some 2,000 lists at 5 billion (14,661 districts, 30-53
     * ms) and some 3,600 at 10 billion (29,255 districts, 64-101 ms), against the 5 ms it allows a month's change. Each district's part of the digest is
     * therefore kept against a key of exactly what its mined boxes read (guardKeyOf()), and a recompute builds only the districts whose runs or land
     * moved. It also walks only the districts with runs (guardRunDistricts, some 3,590 of 29,255 at 10 billion), not every district's slots: that walk
     * alone cost 2 to 6 ms a month at 10 billion.
     */

    /**
     * The districts that have site runs, as markRun() gives them (District.guardListed says one is in it), for the kept digest to walk. A district whose
     * slots are all null again is dropped from it by the walk that finds it so. Never saved: a map loaded places its mines afresh through markRun().
     */
    private final ArrayList<District> guardRunDistricts = new ArrayList<>();

    /** How many districts' parts of the digest were built (their mined sites' boxes folded) and how many were kept, cumulative: never saved. */
    private long guardPartsBuilt, guardPartsKept;

    /** {parts built, parts kept} of the digest so far (the fresh digest builds every part it meets): for MapCheck 5 and 18 (UP9). */
    long[] guardPartCounts() { return new long[] { guardPartsBuilt, guardPartsKept }; }

    /**
     * The land's part of every district's key, worked out once a recompute: what siteList() reads of the land beyond a district's own runs - the ground's
     * key as groundKey() folds it without the linked set (a purchase, a centre fill), the legacy field's sites and place, and the base the districts' dx
     * and dy are against. Each folded with its own odd multiplier so that no two swap unseen. Not holdingStates: a site's state plays no part in its box.
     */
    private long guardLandKey() {
        long g = World.mix(landVersion ^ ((long) land.purchases().size() << 32) ^ land.centreStamp());
        return World.mix(g ^ land.legacySites() * 0x9E3779B97F4A7C15L ^ land.legacyX() * 0xC2B2AE3D27D4EB4FL ^ land.legacyY() * 0x165667B19E3779F9L
                ^ baseDX * 0xD6E8FEB86659FD93L ^ baseDY * 0xFF51AFD7ED558CCDL);
    }

    /**
     * A district's key: the land's, its dx and dy, and each slot's run array element by element (a null slot has a marker of its own, and each array's
     * length is mixed in so that a run moved from one array to the next cannot read the same). Chained through World.mix(), never summed, so that the
     * order of the runs, which is the order the works are given the sites in, is in it.
     */
    private long guardKeyOf(District d, long landKey) {
        long h = World.mix(landKey ^ d.dx * 0x9E3779B97F4A7C15L ^ d.dy * 0xC2B2AE3D27D4EB4FL);
        for (int q = 0; q < d.siteRuns.length; q++) {
            int[] rs = d.siteRuns[q];
            if (rs == null) {
                h = World.mix(h ^ q * 0x9E3779B97F4A7C15L ^ 0x4E554C4CL);
                continue;
            }
            h = World.mix(h ^ q * 0x9E3779B97F4A7C15L ^ rs.length * 0x165667B19E3779F9L);
            for (int i = 0; i < rs.length; i++) h = World.mix(h ^ q * 0x9E3779B97F4A7C15L ^ i * 0xC2B2AE3D27D4EB4FL ^ rs[i]);
        }
        return h;
    }

    /**
     * A digest of what reserveBlocked() reads, through the same calls: the shore works' boxes, and the boxes of the mined sites of every district that
     * has any site runs (siteList()), each with its district's dx and dy. Order-free (a sum), each box's fields folded with distinct odd multipliers
     * before World.mix() so that a swap of two of them moves it, and mixed at the end with baseDX and baseDY, which the districts' dx and dy are against.
     * A district's part is kept against its key (guardKeyOf()) and added as it was while the key stands; `fresh` builds every part afresh and keeps none.
     */
    private long digestOfBlockers(boolean fresh) {
        long sum = 0;
        for (CityShore.Work w : shore.works()) {
            sum += World.mix(0x574F524BL ^ w.x0() * 0x9E3779B97F4A7C15L ^ w.y0() * 0xC2B2AE3D27D4EB4FL ^ w.w() * 0x165667B19E3779F9L ^ w.h() * 0xD6E8FEB86659FD93L);
        }
        long landKey = fresh ? 0 : guardLandKey();
        // The kept digest walks the districts with runs; the fresh one every district, so that a writer of runs that missed the list is seen.
        List<District> walk = fresh ? districts : guardRunDistricts;
        for (int i = 0; i < walk.size(); i++) {
            District d = walk.get(i);
            boolean any = false;
            for (int[] rs : d.siteRuns) any |= rs != null;
            if (!any) {
                if (!fresh) {
                    // Its runs are gone: out of the list (the last takes its place) and the flag cleared, to be listed again by markRun().
                    District last = guardRunDistricts.remove(guardRunDistricts.size() - 1);
                    if (last != d) guardRunDistricts.set(i, last);
                    d.guardListed = false;
                    i--;
                }
                continue;
            }
            long key = 0;
            if (!fresh) {
                key = guardKeyOf(d, landKey);
                if (d.guardKept && d.guardKey == key) {
                    sum += d.guardPart;
                    guardPartsKept++;
                    continue;
                }
            }
            long part = 0;
            for (DrawnSite s : siteList(d.dx, d.dy)) {
                if (s.mine() < 0) continue;
                part += World.mix(0x4D494E45L ^ d.dx * 0x9E3779B97F4A7C15L ^ d.dy * 0xC2B2AE3D27D4EB4FL ^ s.x0() * 0x165667B19E3779F9L
                        ^ s.y0() * 0xD6E8FEB86659FD93L ^ s.x1() * 0xFF51AFD7ED558CCDL ^ s.y1() * 0xC4CEB9FE1A85EC53L);
            }
            guardPartsBuilt++;
            if (!fresh) {
                d.guardKey = key;
                d.guardPart = part;
                d.guardKept = true;
            }
            sum += part;
        }
        return World.mix(sum ^ baseDX * 0x9E3779B97F4A7C15L ^ baseDY * 0xC2B2AE3D27D4EB4FL);
    }

    /**
     * Whether a mine on its site or a work on the shore stands in the box (x0, y0) to (x1, y1), inclusive: ground an interchange's reserve may not take.
     * The mines are asked of the districts the box lies in and a margin about it (a site stands in the district its centre lies in, and reaches half its
     * width, 17 plots at the most, beyond): every L0 tile's reserve region and every candidate reserve's fits() ask it after each month, and the whole
     * list of the mined sites, walked afresh each time the map moved (minedSites()), cost a city of billions tens of milliseconds a month - the journal of
     * the reserves (THE RESERVES DATED) asks it inside reconcile(). A district's sites are its siteList(), kept against its version.
     */
    boolean reserveBlocked(long x0, long y0, long x1, long y1) {
        for (CityShore.Work w : shore.works()) {
            if (w.x0() <= x1 && w.y0() <= y1 && w.x0() + w.w() > x0 && w.y0() + w.h() > y0) return true;
        }
        sitedNow();
        for (long wy = Math.floorDiv(y0 - SITE_MARGIN, DISTRICT); wy <= Math.floorDiv(y1 + SITE_MARGIN, DISTRICT); wy++) {
            for (long wx = Math.floorDiv(x0 - SITE_MARGIN, DISTRICT); wx <= Math.floorDiv(x1 + SITE_MARGIN, DISTRICT); wx++) {
                long dx = wx - baseDX, dy = wy - baseDY;
                if (dx != (int) dx || dy != (int) dy) continue;
                District d = districtAt(key((int) dx, (int) dy));
                if (d == null) continue;
                boolean any = false;
                for (int[] rs : d.siteRuns) any |= rs != null;
                if (!any) continue;
                for (DrawnSite s : siteList(d.dx, d.dy)) if (s.mine() >= 0 && s.x0() <= x1 && s.y0() <= y1 && s.x1() >= x0 && s.y1() >= y0) return true;
            }
        }
        return false;
    }

    /** The city's runs. */
    public CityRuns runs() { return runs; }

    /** The gateway's bearing, as CityRuns keeps it: GATEWAY_UNKNOWN until it is looked for, NO_GATEWAY where the land has none. */
    public int gateway() { return runs.gateway(); }

    /**
     * A net's line out to the world (spec-freight 4.1): the highway's or the
     * railway's run, from the first plot past the city's ground, faded to the
     * edge of the view and labelled "to the world".
     *
     * @param net     CityRuns.HIGHWAYS or CityRuns.RAILWAY
     * @param x       the point's x in plots where the line leaves the city's ground
     * @param y       the point's y in plots where the line leaves the city's ground
     * @param bearing the gateway's bearing in degrees
     * @param arm     the index in its net's arms of the arm the line leaves the city's ground from (FX2)
     * @param way     the degrees the line runs out along (x = cos, y = sin): the gateway's bearing, or the arm's heading times 45 - for the
     *                railway, failing both, that heading turned CityRuns.RAIL_CORNER 45-degree steps either side (TN1)
     * @param reach   the plots of dry ground along way from (x, y), at most WORLD_REACH
     */
    public record WorldLine(int net, double x, double y, int bearing, int arm, int way, double reach) { }

    /** How far ahead of a track's end the city's edge may lie for its line to the world to start there, in plots: 12, twice CityRuns.LOOK - an arm waits LOOK short of the edge, a 45-degree arm sooner (FX2). */
    public static final int WORLD_GAP = 2 * CityRuns.LOOK;

    /** How far the world line is drawn at most, in plots: 1,024 (30.7 km), four districts; it stops sooner at the first plot that is not dry ground (FX2). */
    public static final int WORLD_REACH = 4 * DISTRICT;

    /** How finely a way out is read, in plots: a quarter, as MapCheck reads the trains' routes (FX2). */
    public static final double WORLD_STEP = 0.25;

    /** worldLines()'s last answer, kept against the map's changes: recomputed when a purchase or a month's runs move changes(). */
    private List<WorldLine> worldLinesCache;
    private long worldLinesAt = Long.MIN_VALUE;

    /**
     * The world lines (spec-freight 4.1): for each net whose gateway is found
     * and which has started, the line to the world that worldLine() finds -
     * where an arm's track ends at the city's edge on dry ground, and the way
     * out over dry ground from there; none for a net with no such arm. FR0
     * walked the gate arm on to the first plot the city did not own, across
     * the city's own sea, and Jerus saw the line and a train over open sea
     * in a V (FX2). Each time it is found it sets the runs' main arm to the
     * railway line's arm (CityRuns.mainArm()): the main line, the freight
     * station and the trains' way run from there. Kept against changes().
     */
    public List<WorldLine> worldLines() {
        if (worldLinesCache != null && worldLinesAt == changes) return worldLinesCache;
        List<WorldLine> out = new ArrayList<>();
        int gateway = runs.gateway();
        WorldLine railLine = null;
        if (gateway >= 0) {
            worldLine(runs.highways(), gateway, out);
            railLine = worldLine(runs.rail(), gateway, out);
        }
        runs.setMainArm(railLine == null ? -1 : railLine.arm());
        worldLinesCache = out;
        worldLinesAt = changes;
        return out;
    }

    /** One way out of the city from an arm at its edge: the score it is tried by, the arm, 0 for the gateway's bearing, 1 for the arm's heading, 2 and 3 for that heading turned a railway corner one way and the other (TN1), the degrees, and the edge plot. */
    private record WayOut(double score, int arm, int which, int way, long ex, long ey) { }

    /**
     * Adds net n's line to the world to out and returns it; null (none added) for a net that has not started, for the
     * highways while they reach no street (CityRuns.highwaysReach(), FX2: they are not drawn), or that has no arm to
     * start it from. An arm with steps is read from its end along its heading up to WORLD_GAP plots: an owned
     * plot that is not dry ground ends the read (the arm is at the water, no edge), the first plot the city does not
     * own is the arm's edge plot where it is dry ground (else none), and no unowned plot in reach means the arm is not
     * at the edge. An arm at the edge offers up to two ways out over the land beyond - the gateway's bearing, when it
     * lies within 90 degrees of the arm's heading, scored 1, and the arm's own heading, scored by how near it lies to
     * the bearing - tried best score first (then the lower arm, then the bearing before the heading); the first that
     * runs TrainSchedule.WORLD_PLOTS plots over dry ground wins, and its line starts in the middle of the edge plot
     * and runs on over dry ground (dryRun()) up to WORLD_REACH. A railway's arm (TN1) offers too its heading turned
     * CityRuns.RAIL_CORNER 45-degree steps either side, tried after every way above.
     */
    private WorldLine worldLine(CityRuns.Net n, int gateway, List<WorldLine> out) {
        if (!n.started || (n.kind == CityRuns.HIGHWAYS && !runs.highwaysReach())) return null;
        World w = World.of(worldKey);
        List<WayOut> offers = new ArrayList<>();
        for (int i = 0; i < n.arms.size(); i++) {
            CityRuns.Arm a = n.arms.get(i);
            if (a.steps <= 0) continue;
            // The railway's branches and sidings end at a yard and a works, never at the world (FR7 slice 3): only its spine meets it.
            if (n.kind == CityRuns.RAILWAY && a.corridor >= CityRuns.BRANCH) continue;
            // The world line leaves from the home piece's net (CL5): another piece's arms reach no gateway of their own, and walking out from each of
            // a city of billions' hundreds of nets' ends every month tripled MapCheck 18's L0 screen.
            if (n.kind == CityRuns.HIGHWAYS && CityRuns.pieceOf(n, a) != 0) continue;
            int dx = CityRuns.DX[a.head], dy = CityRuns.DY[a.head];
            long ex = 0, ey = 0;
            boolean edge = false;
            for (int s = 1; s <= WORLD_GAP; s++) {
                long px = a.x + (long) dx * s, py = a.y + (long) dy * s;
                int g = runGround.at(px, py, -1);
                if (g == -1) {
                    edge = World.dry(w.terrainAt(px, py));
                    ex = px;
                    ey = py;
                    break;
                }
                if (!World.dry(g)) break;
            }
            if (!edge) continue;
            // The angle between the heading and the bearing, folded to 0 to 180 so that two arms' scores tie exactly.
            int heading = a.head * 45, apart = Math.floorMod(heading - gateway, 360);
            if (apart > 180) apart = 360 - apart;
            if (apart < 90) offers.add(new WayOut(1, i, 0, gateway, ex, ey));
            offers.add(new WayOut(Math.cos(Math.toRadians(apart)), i, 1, heading, ex, ey));
            // (TN1) The railway's arm also offers its heading turned a corner of its own (CityRuns.RAIL_CORNER 45-degree steps) either side, scored
            // by how near each lies to the bearing less 3 - below every offer above, whose scores are never under -1 - so a line found before is
            // found again, and these are tried only where no arm's bearing or heading runs over dry ground: a fjord city's arm at its edge, the
            // land beyond broken by water within WORLD_PLOTS straight on and toward the gateway, had no line and no train (Bergen, from its
            // first station to month 1,322: 37 plots dry straight on, 48 toward the gateway, 107 a corner to the side).
            if (n.kind == CityRuns.RAILWAY) {
                for (int turn = 1; turn <= CityRuns.RAIL_CORNER; turn++) {
                    for (int side = -1; side <= 1; side += 2) {
                        int way = Math.floorMod(heading + side * 45 * turn, 360), off = Math.floorMod(way - gateway, 360);
                        if (off > 180) off = 360 - off;
                        offers.add(new WayOut(Math.cos(Math.toRadians(off)) - 3, i, side < 0 ? 2 : 3, way, ex, ey));
                    }
                }
            }
        }
        offers.sort((p, q) -> p.score() != q.score() ? Double.compare(q.score(), p.score())
                : p.arm() != q.arm() ? Integer.compare(p.arm(), q.arm()) : Integer.compare(p.which(), q.which()));
        for (WayOut o : offers) {
            double x = o.ex() + 0.5, y = o.ey() + 0.5;
            if (dryRun(w, x, y, o.way(), TrainSchedule.WORLD_PLOTS, 0) < TrainSchedule.WORLD_PLOTS) continue;
            // ...the run on goes from the last step of that check (it is known dry up to there, and when the check ended on its last step's plot the run must meet it again), not from the start.
            WorldLine line = new WorldLine(n.kind, x, y, gateway, o.arm(), o.way(), dryRun(w, x, y, o.way(), WORLD_REACH, (int) Math.floor(TrainSchedule.WORLD_PLOTS / WORLD_STEP)));
            out.add(line);
            return line;
        }
        return null;
    }

    /**
     * How far from (x, y) the way out along deg degrees runs over dry ground, in plots: the distance to the first point, read every WORLD_STEP, that lies on a plot that is not World.dry(); `most` where none does.
     * The steps are counted from fromStep (a caller that knows the steps before it are dry starts there); a plot is read once, however many steps in a row land on it.
     */
    private static double dryRun(World w, double x, double y, int deg, double most, int fromStep) {
        double c = Math.cos(Math.toRadians(deg)), s = Math.sin(Math.toRadians(deg));
        long lastX = 0, lastY = 0;
        boolean read = false, dry = true;
        for (int i = fromStep; i * WORLD_STEP <= most; i++) {
            double t = i * WORLD_STEP;
            long px = (long) Math.floor(x + c * t), py = (long) Math.floor(y + s * t);
            if (!read || px != lastX || py != lastY) {
                dry = World.dry(w.terrainAt(px, py));
                lastX = px;
                lastY = py;
                read = true;
            }
            if (!dry) return t;
        }
        return most;
    }

    /* =====================================================================
       THE TRAINS' ROUTES (0.8.2, batch FR1; spec-freight 4.4, D16)
       ===================================================================== */

    /** trainRoutes()'s last answer, kept against the map's changes and the wagon tracks the railway's picture gave (FX5, slice T). */
    private List<TrainSchedule.Route> trainRoutesCache;
    private long trainRoutesAt = Long.MIN_VALUE;
    private int trainRoutesWagons = -1;
    private long trainRoutesSidings = -1;
    private long trainRoutesRoutable = -1;

    /** A district's plan's sidings' ways (Drawn.sidingWays) with the stamp of the link they came with (MF1): kept when its plan is adopted, so the trains' routes do not wait on a plan being kept drawn (PLANS_KEPT); valid while that link is. */
    private record PlanSidings(long stamp, int[][] ways) { }
    private final Map<Long, PlanSidings> planSidings = new HashMap<>();
    /** Moved whenever a plan adopted has other sidings than the ones kept: trainRoutes() is made again. */
    private long planSidingsVersion;

    /**
     * Which plans' sidings the trains' routes may run to now (RR1): a sum over the kept sidings whose district's link holds, with the
     * stamp they came with, and whose band holds up to it - what planSidingRoutes() reads - so trainRoutes() is made again when one
     * comes to hold or stops. WHY (RR1, Jerus 2026-11-20: "random 90 degree turns", his shot 5 at month 1,208): the routes were kept
     * against the sidings' version alone, which moves only when a plan comes out with other sidings. Right after a month a band's
     * links do not hold until its plans are drawn again; the screen asks for the routes first, they were made without the siding and
     * kept, and the plan drawn again with the same sidings moved nothing: no train to the siding and no arc at its corners all month,
     * its turns drawn as the plots' square L.
     */
    private long planSidingsRoutable() {
        if (planSidings.isEmpty()) return 0;
        long sum = 0;
        for (Map.Entry<Long, PlanSidings> e : planSidings.entrySet()) {
            District d = districtAt(e.getKey());
            Link l = d == null ? null : links.get(d);
            if (l == null || l.stamp() != e.getValue().stamp()) continue;
            int b = band(d.chainIndex);
            checkBand(b);
            if (d.chainIndex >= bandValidTo[b]) continue;
            sum += World.mix(e.getKey() ^ l.stamp());
        }
        return sum;
    }

    /** A bend of the routes the tiles draw (FX5), with whether it lies on double track (its corner plot's M_DOUBLE). */
    private record DrawnBend(TrackCurves.Bend bend, boolean doubled) { }

    /** The railway's bends the tiles draw, by the tiles they reach (bendKey()), made with the routes and kept with them. */
    private Map<Long, List<DrawnBend>> trainBends = new HashMap<>();

    /** A tile's key in trainBends. */
    private static long bendKey(long tx, long ty) { return tx * 2_000_003L + ty; }

    /**
     * The trains' routes (TrainSchedule.Route): for each yard the railway's
     * way reaches, from TrainSchedule.WORLD_PLOTS out along the railway's
     * world line (along line.way(), over dry ground: FX2), in to the main
     * arm's end (the arm the line leaves the city's ground from) and along the
     * main line and the corridors (CityRuns.wayTo()) to where the way enters the
     * yard's box,
     * then through its ladder onto each of its TileRaster.YARD_TRACKS sidings
     * to the fan's far end, as TileRaster.drawYard() lays the fan: one route a
     * yard and siding. Since FX3 (0.8.4) the fan is TileRaster.yardLayout()'s,
     * read from the box's track (yardRail()), so a way that crosses a yard
     * along another line than its fan's is brought along it to the fan's
     * throat, and no siding is laid across a drawn one. A yard the way enters
     * on a 45-degree stretch has one route, to its anchor. Since FR7 (slice 3)
     * a Rail Depot's yard has TileRaster.DEPOT_TRACKS sidings, not a Terminal's
     * YARD_TRACKS, and each of the works' sidings (CityRuns.sidings()) has one
     * more route, TrainSchedule.Route.toWorks(): the world line, the main line
     * and straight into the siding's end, no yard - a bulk unit train's alone.
     * Without the railway's world line (TN1) each route starts instead at the
     * portal where the main line ends (portal()), faded in over PORTAL_FADE
     * plots of its track; none with no main arm laid. Since FX5 (0.8.18) each route is
     * rounded at its turns (TrackCurves.round(), TrackCurves.RADIUS plots, the
     * world line's part ending where the rounded route leaves its first
     * straight) and each siding's ladder is TrackCurves.ladder()'s S, so no
     * train swings on the spot; the turns found, those on the railway's own
     * plots, are the bends the tiles draw (Input.bends), kept with the routes.
     * Since FX5 (slice T; FX3's star 6) no route is laid to a siding the yard's
     * wagons stand on - the first TileRaster.wagonTracksOn() sidings from the
     * shed's side, the very count the tiles draw them on, so a yard always keeps
     * one clear - and each route says what its siding holds (Route.holds(): from
     * the ladder's end to the siding's far end, a works' siding its own length
     * from the main line) for TrainSchedule to seat only the trains it takes.
     * The map's alone: nothing in the model reads it.
     * Kept against changes(), the wagon tracks the railway's picture gives and
     * (RR1) which plans' sidings it may run to now (planSidingsRoutable()).
     */
    public List<TrainSchedule.Route> trainRoutes() {
        int wagons = wagonTracksOf(railPicture.wagonShare());
        long routable = planSidingsRoutable();
        if (trainRoutesCache != null && trainRoutesAt == changes && trainRoutesWagons == wagons && trainRoutesSidings == planSidingsVersion
                && trainRoutesRoutable == routable) return trainRoutesCache;
        long sidingsNow = planSidingsVersion;
        List<TrainSchedule.Route> out = new ArrayList<>();
        List<TrackCurves.Bend> found = new ArrayList<>();
        java.util.Set<Long> sidingPlots = new java.util.HashSet<>();
        WorldLine line = null;
        for (WorldLine l : worldLines()) if (l.net() == CityRuns.RAILWAY) line = l;
        // (TN1) With no line to the world, the trains come out of the ground at the main line's end (portal()): every route starts there.
        long[] portal = line == null ? portal() : null;
        if (line != null || portal != null) {
            double fx, fy, wx, wy;
            if (line != null) {
                double r = Math.toRadians(line.way());
                fx = line.x() + Math.cos(r) * TrainSchedule.WORLD_PLOTS;
                fy = line.y() + Math.sin(r) * TrainSchedule.WORLD_PLOTS;
                wx = line.x();
                wy = line.y();
            } else {
                fx = wx = portal[0] + 0.5;
                fy = wy = portal[1] + 0.5;
            }
            long[] station = runs.freightStation();
            List<long[]> yards = runs.yards();
            // (MF1) A yard idle (its building gone, YARD_IDLE_MONTHS) gets no trains: the routes are the yards the model asks for.
            for (int i = 0; i < runs.yardsActive(); i++) {
                long[] yard = yards.get(i);
                double[][] way = runs.wayTo(yard);
                if (way == null) continue;
                boolean isStation = station != null && Arrays.equals(station, yard);
                int ty = yardTypeOf(i);
                int tracks = ty < 0 ? TileRaster.YARD_TRACKS : TileRaster.tracksOf(types[ty]);
                trainRoutesInto(out, i, isStation, yard, way, fx, fy, wx, wy, yardRail(runs, yard), tracks, found,
                        TileRaster.wagonTracksOn(wagons, tracks));
            }
            // A bulk unit train runs from the world line along the main line straight into a works' siding, no yard (FR7 slice 3).
            for (long[] siding : runs.sidings()) {
                double[][] way = runs.wayToPlot(siding[3], siding[4]);
                if (way == null) continue;
                List<double[]> pts = new ArrayList<>();
                pts.add(new double[] { fx, fy });
                addNew(pts, wx, wy);
                for (int k = 0; k < way[0].length; k++) addNew(pts, way[0][k], way[1][k]);
                // The siding holds what it is long, from where it leaves the main line to its end (siding[5] plots, FX5 slice T).
                out.add(routeToWorks(pts, found, siding[5]));
            }
            // ...and into each works' siding a district's plan laid (MF1): the same way, the main line to the railway plot the siding meets, then the
            // siding's corners to its shed, rounded as every route is, so a train rides the arcs the tiles draw.
            planSidingRoutes(out, found, sidingPlots, fx, fy, wx, wy);
            // ...a train fades in over PORTAL_FADE plots of track from the portal, not over the first straight of the way, as it does over a world line.
            if (portal != null) for (int k = 0; k < out.size(); k++) out.set(k, fromPortal(out.get(k)));
        }
        trainBends = drawnBends(found, sidingPlots);
        trainRoutesCache = out;
        trainRoutesAt = changes;
        trainRoutesWagons = wagons;
        trainRoutesSidings = sidingsNow;
        trainRoutesRoutable = routable;
        return out;
    }

    /** How far a train fades in from the portal at the main line's end, where the railway has no line to the world (TN1), in plots: 2, about 60 m - a locomotive and a wagon or two out of the tunnel's mouth. */
    public static final double PORTAL_FADE = 2;

    /**
     * The portal (TN1): the plot where the main line ends - the main arm's end
     * (CityRuns.mainArm(): the gate arm while no line leaves the city), where
     * that arm has steps - which the trains come out of and go back into when
     * the railway has no line to the world; null with no main arm, or none
     * laid. WHY. A line to the world needs an arm of the railway's spine at
     * the city's edge with dry ground beyond it, and a city that buys the land
     * round its line can lose it for good: on Jerus's city at month 1,204
     * (0.9.172, 14 km from Bergen) every heading from the railway's hub
     * crosses the city's own fjords before its edge, the gate arm and the next
     * wait at that water and the third joined the net, and a station and 29
     * trains of tonnes a month had no route, every train unfit, from the month
     * the line went. Bergen's own railway leaves the city it hems in through
     * tunnels; so do these trains, where the main line ends.
     */
    long[] portal() {
        int arm = runs.mainArm();
        if (arm < 0) return null;
        CityRuns.Arm a = runs.rail().arms.get(arm);
        return a.steps > 0 ? new long[] { a.x, a.y } : null;
    }

    /**
     * The highways' portal (HWW1), as the railway's (portal()): the plot where their gate arm ends
     * (CityRuns.gateArm(): of the home piece's arms, the one heading nearest the gateway), which the world's
     * trucks come out of and go back into, when the highways reach a street, have no line to the world, and
     * that arm ends at the city's own water - read ahead along its heading as worldLine() reads an arm, an
     * owned plot that is not dry ground before any plot the city does not own. {x, y, arm}; null otherwise:
     * an arm still on its dry way to the edge has its line to come, and no truck yet (TruckRouteCheck 1).
     * WHY. On Jerus's fjord city at month 1,204 (0.9.181, 421,561 people, gateway south) all 749 of the
     * highways' plots were laid and every arm ended at the city's own water or short of its edge - the gate
     * arm one plot from the fjord, the city's ground running on 336 plots south of the hub - so there was no
     * highway line, and no world truck route or trip: the trucks of a city of 421,561 never came or went.
     */
    long[] highwayPortal() {
        if (!runs.highwaysReach()) return null;
        for (WorldLine l : worldLines()) if (l.net() == CityRuns.HIGHWAYS) return null;
        CityRuns.Net n = runs.highways();
        int arm = CityRuns.gateArm(n, runs.gateway());
        if (arm < 0) return null;
        CityRuns.Arm a = n.arms.get(arm);
        if (a.steps <= 0 || CityRuns.pieceOf(n, a) != 0) return null;
        int dx = CityRuns.DX[a.head], dy = CityRuns.DY[a.head];
        for (int s = 1; s <= WORLD_GAP; s++) {
            int g = runGround.at(a.x + (long) dx * s, a.y + (long) dy * s, -1);
            if (g == -1) return null;
            if (!World.dry(g)) return new long[] { a.x, a.y, arm };
        }
        return null;
    }

    /**
     * Where the world's trucks come in (HWW1): the highways' arm they come in at, the points they run before
     * its end - the world line's far point, TruckSchedule.WORLD_PLOTS out along its way, and the point where
     * it leaves the city's ground; none at the portal (highwayPortal()), out of which they come at the arm's
     * end itself - and the plots they fade in over: the world part's length, or at the portal PORTAL_FADE.
     */
    private record TruckGate(int arm, List<double[]> in, double fade, boolean portal) {
        /** How far a truck on the way through pts fades in: at the portal PORTAL_FADE plots, no more than the way's length. */
        double fadeOver(List<double[]> pts) {
            if (!portal) return fade;
            double length = 0;
            for (int k = 1; k < pts.size(); k++) length += Math.hypot(pts.get(k)[0] - pts.get(k - 1)[0], pts.get(k)[1] - pts.get(k - 1)[1]);
            return Math.min(fade, length);
        }
    }

    /** The trucks' way in from the world: the highways' world line where they have one, their portal where they have none (HWW1), else null. */
    private TruckGate truckGate() {
        WorldLine line = null;
        for (WorldLine l : worldLines()) if (l.net() == CityRuns.HIGHWAYS) line = l;
        if (line != null) {
            double r = Math.toRadians(line.way());
            double fx = line.x() + Math.cos(r) * TruckSchedule.WORLD_PLOTS, fy = line.y() + Math.sin(r) * TruckSchedule.WORLD_PLOTS;
            return new TruckGate(line.arm(), List.of(new double[] { fx, fy }, new double[] { line.x(), line.y() }),
                    Math.hypot(line.x() - fx, line.y() - fy), false);
        }
        long[] p = highwayPortal();
        return p == null ? null : new TruckGate((int) p[2], List.of(), PORTAL_FADE, true);
    }

    /** A route from the portal (TN1): the route itself, faded in over PORTAL_FADE plots of its track (no more than its length) rather than over the first straight of its way. */
    private static TrainSchedule.Route fromPortal(TrainSchedule.Route r) {
        return new TrainSchedule.Route(r.yard(), r.station(), r.siding(), r.works(), r.xs(), r.ys(), r.along(), Math.min(PORTAL_FADE, r.length()),
                r.holds(), r.enters());
    }

    /**
     * The bends the routes make (TrackCurves.bends() of each route's points
     * before it is rounded) that the tiles draw (FX5), by the tiles they reach:
     * those whose corner and both tangent points lie on plots the runs lay
     * track on (a yard's box counts where its own track is: yardRail()), each
     * once however many routes make it, with whether its corner plot is double
     * track. The turn at the world line's join, out beyond the city's track,
     * is the routes' alone: no track is drawn there.
     */
    private Map<Long, List<DrawnBend>> drawnBends(List<TrackCurves.Bend> found, java.util.Set<Long> sidingPlots) {
        Map<Long, List<DrawnBend>> byTile = new HashMap<>();
        java.util.Set<List<Long>> seen = new java.util.HashSet<>();
        List<long[]> yards = runs.yards();
        boolean[][] yardRails = new boolean[yards.size()][];
        for (TrackCurves.Bend b : found) {
            if (!seen.add(java.util.Arrays.asList(Math.round(b.x() * 1e6), Math.round(b.y() * 1e6), Math.round(b.ux() * 1e6), Math.round(b.uy() * 1e6),
                    Math.round(b.vx() * 1e6), Math.round(b.vy() * 1e6), Math.round(b.r() * 1e6)))) continue;
            if (!railPlot(yards, yardRails, sidingPlots, (long) Math.floor(b.x()), (long) Math.floor(b.y()))
                    || !railPlot(yards, yardRails, sidingPlots, (long) Math.floor(b.startX()), (long) Math.floor(b.startY()))
                    || !railPlot(yards, yardRails, sidingPlots, (long) Math.floor(b.endX()), (long) Math.floor(b.endY()))) continue;
            byte[] f = new byte[1], mk = new byte[1];
            runs.fill((long) Math.floor(b.x()), (long) Math.floor(b.y()), 1, 1, f, mk, false);
            DrawnBend d = new DrawnBend(b, (mk[0] & TilePainter.M_DOUBLE) != 0);
            // The tiles its path and its bed may touch: its corner, its tangent points and the corner's plot, a plot beyond.
            double x0 = Math.min(b.x(), Math.min(b.startX(), b.endX())) - 1, x1 = Math.max(b.x(), Math.max(b.startX(), b.endX())) + 1;
            double y0 = Math.min(b.y(), Math.min(b.startY(), b.endY())) - 1, y1 = Math.max(b.y(), Math.max(b.startY(), b.endY())) + 1;
            for (long ty = Math.floorDiv((long) Math.floor(y0), World.TILE); ty <= Math.floorDiv((long) Math.floor(y1), World.TILE); ty++) {
                for (long tx = Math.floorDiv((long) Math.floor(x0), World.TILE); tx <= Math.floorDiv((long) Math.floor(x1), World.TILE); tx++) {
                    byTile.computeIfAbsent(bendKey(tx, ty), k -> new ArrayList<>()).add(d);
                }
            }
        }
        return byTile;
    }

    /** The highways' bends the tiles draw (FX5 slice D), by the tiles they reach (bendKey()), kept against changes() and whether the highways reach a street. */
    private Map<Long, List<TrackCurves.Bend>> highwayBends = new HashMap<>();
    private long highwayBendsAt = Long.MIN_VALUE;
    private boolean highwayBendsReach;

    /**
     * The highways' bends that reach tile (tx, ty) (FX5 slice D): the turns of
     * each arm's polyline (CityRuns.highwayPolylines()) rounded by
     * TrackCurves.bends() at TrackCurves.HIGHWAY_RADIUS, of net HIGHWAY - a
     * 45-degree stretch's joints at either end - those whose corner and both
     * tangent points lie on plots the runs lay highway on, each once however
     * many arms make it, held for each tile its path and its band may touch
     * (a plot and a half beyond). The tiles draw each as the carriageway along
     * the arc (TileRaster.highwayBends()), in place of the plots it replaces.
     * None while the highways reach no street. The map's alone.
     */
    private List<TrackCurves.Bend> highwayBendsIn(long tx, long ty) {
        boolean reach = runs.highwaysReach();
        if (highwayBendsAt != changes || highwayBendsReach != reach) {
            Map<Long, List<TrackCurves.Bend>> byTile = new HashMap<>();
            java.util.Set<List<Long>> seen = new java.util.HashSet<>();
            if (reach) {
                for (double[][] arm : runs.highwayPolylines()) {
                    for (TrackCurves.Bend b : TrackCurves.bends(arm[0], arm[1], TrackCurves.HIGHWAY_RADIUS, TrackCurves.HIGHWAY)) {
                        if (!seen.add(java.util.Arrays.asList(Math.round(b.x() * 1e6), Math.round(b.y() * 1e6), Math.round(b.ux() * 1e6), Math.round(b.uy() * 1e6),
                                Math.round(b.vx() * 1e6), Math.round(b.vy() * 1e6), Math.round(b.r() * 1e6)))) continue;
                        if (!highwayPlot((long) Math.floor(b.x()), (long) Math.floor(b.y()))
                                || !highwayPlot((long) Math.floor(b.startX()), (long) Math.floor(b.startY()))
                                || !highwayPlot((long) Math.floor(b.endX()), (long) Math.floor(b.endY()))) continue;
                        double x0 = Math.min(b.x(), Math.min(b.startX(), b.endX())) - 2, x1 = Math.max(b.x(), Math.max(b.startX(), b.endX())) + 2;
                        double y0 = Math.min(b.y(), Math.min(b.startY(), b.endY())) - 2, y1 = Math.max(b.y(), Math.max(b.startY(), b.endY())) + 2;
                        for (long ky = Math.floorDiv((long) Math.floor(y0), World.TILE); ky <= Math.floorDiv((long) Math.floor(y1), World.TILE); ky++) {
                            for (long kx = Math.floorDiv((long) Math.floor(x0), World.TILE); kx <= Math.floorDiv((long) Math.floor(x1), World.TILE); kx++) {
                                byTile.computeIfAbsent(bendKey(kx, ky), k -> new ArrayList<>()).add(b);
                            }
                        }
                    }
                }
            }
            highwayBends = byTile;
            highwayBendsAt = changes;
            highwayBendsReach = reach;
        }
        return highwayBends.get(bendKey(tx, ty));
    }

    /** Whether the runs lay highway on plot (x, y): a highway, or a highway under the railway's bridge. */
    private boolean highwayPlot(long x, long y) {
        byte f = runs.at(x, y);
        return f == CityRuns.F_HIGHWAY || f == CityRuns.F_RAIL_OVER;
    }

    /** Whether the runs lay track on plot (x, y): track, track bridging a highway, a plot of a district plan's siding (MF1; sidingPlots), or the track in a yard's box (yardRails caches each yard's, by index). */
    private boolean railPlot(List<long[]> yards, boolean[][] yardRails, java.util.Set<Long> sidingPlots, long x, long y) {
        byte f = runs.at(x, y);
        if (f == CityRuns.F_RAIL || f == CityRuns.F_RAIL_OVER) return true;
        if (sidingPlots.contains((x << 32) ^ (y & 0xffffffffL))) return true;
        if (f != CityRuns.F_YARD) return false;
        for (int i = 0; i < yards.size(); i++) {
            long[] yd = yards.get(i);
            if (x < yd[0] || y < yd[1] || x >= yd[0] + yd[2] || y >= yd[1] + yd[3]) continue;
            if (yardRails[i] == null) yardRails[i] = yardRail(runs, yd);
            return yardRails[i][(int) ((y - yd[1]) * yd[2] + (x - yd[0]))];
        }
        return false;
    }

    /** The yard layouts (TileRaster.yardLayout() of yardRail()) as the map's changes left them: valid at `at`, one per yard of the runs, made when first asked. */
    private record YardLayouts(long at, int[][] by) { }

    private volatile YardLayouts yardLayouts;

    /**
     * Where yard yi's fan lies in its box (FX5 Y2): TileRaster.yardLayout() of the box's track as the runs lay it (yardRail()), the layout
     * trainRoutesInto() lays the routes on and the tiles draw the yard from. Kept per yard against the map's changes, so a tile paints
     * without running the runs over the yard's box again.
     */
    int[] yardLayoutOf(int yi) {
        List<long[]> yards = runs.yards();
        YardLayouts c = yardLayouts;
        if (c == null || c.at() != changes || c.by().length != yards.size()) {
            c = new YardLayouts(changes, new int[yards.size()][]);
            yardLayouts = c;
        }
        int[] got = c.by()[yi];
        if (got == null) {
            long[] yd = yards.get(yi);
            got = TileRaster.yardLayout(yardRail(runs, yd), (int) yd[2], (int) yd[3]);
            c.by()[yi] = got;
        }
        return got;
    }

    /** The track in a yard's box, plot by plot (row by row, yard[2] across and yard[3] down): where the runs lay the railway, as the tile the yard is drawn on carries it (TileRaster.yardLayout()'s input; FX3, 0.8.4). */
    static boolean[] yardRail(CityRuns runs, long[] yard) {
        int w = (int) yard[2], h = (int) yard[3];
        byte[] fixed = new byte[w * h];
        runs.fill(yard[0], yard[1], w, h, fixed, null, false);
        boolean[] rail = new boolean[w * h];
        for (int k = 0; k < rail.length; k++) rail[k] = fixed[k] == CityRuns.F_RAIL;
        return rail;
    }

    /**
     * Adds one yard's routes to out: the world line's part (far end, then
     * where it leaves the city's ground), the way to the box's edge, and the
     * ladder onto each siding. Since FX3 (0.8.4) the fan is laid from
     * TileRaster.yardLayout() of the box's track (rail, as yardRail() reads
     * it), as drawYard() lays it: the way is followed from the box's edge to
     * where it first stands on the fan's line (the interchange, where another
     * line crosses the box; a way that ends short of it, its anchor on the
     * crossing track, is carried straight on over the track to it), along the
     * line to the nearer end of the fan's span, and up the ladder onto each
     * siding. Without rail (null) the fan lies along the leg the way enters
     * the box on, as before; a way that never reaches the line has one route,
     * to its anchor.
     */
    static void trainRoutesInto(List<TrainSchedule.Route> out, int yardAt, boolean station, long[] yard, double[][] way,
                                        double fx, double fy, double wx, double wy, boolean[] rail) {
        trainRoutesInto(out, yardAt, station, yard, way, fx, fy, wx, wy, rail, TileRaster.YARD_TRACKS);
    }

    /** ...with the yard's own number of sidings (TileRaster.tracksOf(): a Rail Depot's three, FR7 slice 3), one route to each. */
    static void trainRoutesInto(List<TrainSchedule.Route> out, int yardAt, boolean station, long[] yard, double[][] way,
                                        double fx, double fy, double wx, double wy, boolean[] rail, int tracks) {
        trainRoutesInto(out, yardAt, station, yard, way, fx, fy, wx, wy, rail, tracks, null);
    }

    /**
     * ...and (FX5) the bends of the routes' points before they are rounded
     * (TrackCurves.bends()) added to bendsOut, where it is not null: the
     * turns the tiles draw. Every route is rounded (rounded()), and each
     * siding's ladder is TrackCurves.ladder()'s S, as TileRaster.drawYard()
     * draws it.
     */
    static void trainRoutesInto(List<TrainSchedule.Route> out, int yardAt, boolean station, long[] yard, double[][] way,
                                        double fx, double fy, double wx, double wy, boolean[] rail, int tracks,
                                        List<TrackCurves.Bend> bendsOut) {
        trainRoutesInto(out, yardAt, station, yard, way, fx, fy, wx, wy, rail, tracks, bendsOut, 0);
    }

    /**
     * ...and (FX5, slice T) with the yard's first `standing` sidings from the shed's side left without a route, the wagons standing on
     * them (TileRaster.wagonTracksOn()): the routes are those of the sidings after, each with the plots of train its siding holds.
     */
    static void trainRoutesInto(List<TrainSchedule.Route> out, int yardAt, boolean station, long[] yard, double[][] way,
                                        double fx, double fy, double wx, double wy, boolean[] rail, int tracks,
                                        List<TrackCurves.Bend> bendsOut, int standing) {
        double[] xs = way[0], ys = way[1];
        int n = xs.length;
        double bx0 = yard[0], by0 = yard[1], bx1 = yard[0] + yard[2], by1 = yard[1] + yard[3];
        // The last point of the way outside the box: the way enters it on the stretch after.
        int j = n - 1;
        while (j >= 0 && xs[j] >= bx0 && xs[j] < bx1 && ys[j] >= by0 && ys[j] < by1) j--;
        if (j < 0 || j == n - 1) return;
        List<double[]> pts = new ArrayList<>();
        pts.add(new double[] { fx, fy });
        // addNew (TN1): a portal's route (trainRoutes()) starts at the way's first point itself, which a world line's two points never are.
        addNew(pts, wx, wy);
        for (int i = 0; i <= j; i++) addNew(pts, xs[i], ys[i]);
        double ux = Math.signum(xs[j + 1] - xs[j]), uy = Math.signum(ys[j + 1] - ys[j]);
        if (ux != 0 && uy != 0) {
            // A 45-degree way in: on to the anchor, no siding.
            for (int i = j + 1; i < n; i++) pts.add(new double[] { xs[i], ys[i] });
            out.add(route(yardAt, station, -1, pts, bendsOut));
            return;
        }
        // Where the way crosses the box's edge.
        double ex = ux != 0 ? (ux > 0 ? bx0 : bx1) : xs[j], ey = ux != 0 ? ys[j] : (uy > 0 ? by0 : by1);
        // The fan: the yard's layout from its track (FX3), else along the leg the way comes in on. Its line in world plots, and its span along the line.
        int[] layout = rail == null ? null : TileRaster.yardLayout(rail, (int) yard[2], (int) yard[3]);
        if (layout != null && layout[1] < 0) layout = null;
        boolean ew = layout != null ? layout[0] == 1 : ux != 0;
        double lineAt = layout != null ? (ew ? by0 : bx0) + layout[1] + 0.5 : ux != 0 ? ys[j] : xs[j];
        double s0 = ew ? bx0 : by0, s1 = ew ? bx1 : by1;
        if (layout != null) {
            s1 = s0 + layout[3];
            s0 += layout[2];
        }
        double across0 = ew ? by0 : bx0, across1 = ew ? by1 : bx1;
        // On from the box's edge along the way to where it first stands on the line: at a point of it, or where one of its legs crosses.
        pts.add(new double[] { ex, ey });
        double[] q = null;
        double[] prev = { ex, ey };
        List<double[]> inside = new ArrayList<>();
        for (int i = j + 1; i < n && q == null; i++) {
            double[] cur = { xs[i], ys[i] };
            double pa = (ew ? prev[1] : prev[0]) - lineAt, pb = (ew ? cur[1] : cur[0]) - lineAt;
            if (Math.abs(pa) < 1e-9) q = prev;
            else if (Math.abs(pb) < 1e-9) q = cur;
            else if (pa * pb < 0) {
                double t = pa / (pa - pb);
                q = new double[] { prev[0] + t * (cur[0] - prev[0]), prev[1] + t * (cur[1] - prev[1]) };
            } else {
                inside.add(cur);
                prev = cur;
            }
        }
        if (q == null && layout != null) {
            // The way ends short of the line (its anchor stands on the crossing track, beside the line): carried straight on over the box's track to the line, if the track reaches it.
            double[] last = { xs[n - 1], ys[n - 1] };
            double dx = Math.signum(last[0] - xs[n - 2]), dy = Math.signum(last[1] - ys[n - 2]);
            double gap = ew ? lineAt - last[1] : lineAt - last[0];
            if ((ew ? dx == 0 && dy != 0 : dy == 0 && dx != 0) && gap * (ew ? dy : dx) > 0) {
                long px = (long) Math.floor(last[0]), py = (long) Math.floor(last[1]);
                long toX = ew ? px : (long) Math.floor(lineAt), toY = ew ? (long) Math.floor(lineAt) : py;
                boolean track = true;
                while (track && (px != toX || py != toY)) {
                    px += (long) dx;
                    py += (long) dy;
                    long cx = px - (long) bx0, cy = py - (long) by0;
                    track = cx >= 0 && cy >= 0 && cx < yard[2] && cy < yard[3] && rail[(int) (cy * yard[2] + cx)];
                }
                if (track) q = ew ? new double[] { last[0], lineAt } : new double[] { lineAt, last[1] };
            }
        }
        if (q == null) {
            // The way never stands on the fan's line: on to the anchor, no siding.
            for (int i = j + 1; i < n; i++) pts.add(new double[] { xs[i], ys[i] });
            out.add(route(yardAt, station, -1, pts, bendsOut));
            return;
        }
        pts.addAll(inside);
        addNew(pts, q[0], q[1]);
        // Along the line to the nearer end of the span: the fan's apex, where the ladder begins.
        boolean fromStart = (ew ? q[0] : q[1]) <= (s0 + s1) / 2.0;
        double apex = fromStart ? s0 : s1, u = fromStart ? 1 : -1;
        addNew(pts, ew ? apex : lineAt, ew ? lineAt : apex);
        int k = tracks;
        double[] at = new double[k];
        for (int i = 0; i < k; i++) at[i] = lineAt + (i - (k - 1) / 2.0) * TileRaster.YARD_TRACK_APART;
        // The fan's whole bed inside the box, as the painter keeps it.
        double lo = at[0] - TileRaster.BED / 2, hi = at[k - 1] + TileRaster.BED / 2, shift = lo < across0 ? across0 - lo : hi > across1 ? across1 - hi : 0;
        double b = (fromStart ? s1 : s0) - u * TileRaster.YARD_LADDER;
        // The way up to the fan's apex is rounded once for all the sidings; each siding's ladder is TrackCurves.ladder()'s S, as the yard is drawn (FX5).
        Rounded base = rounded(pts, bendsOut);
        // How far along the routes the apex lies, where each siding's ladder begins (FX5, slice T).
        double apexAt = 0;
        for (int i = 1; i < base.xs().length; i++) apexAt += Math.hypot(base.xs()[i] - base.xs()[i - 1], base.ys()[i] - base.ys()[i - 1]);
        for (int s = Math.max(0, standing); s < k; s++) {
            double off = at[s] + shift - lineAt;
            double[][] lad = TrackCurves.ladder(ew ? apex : lineAt, ew ? lineAt : apex, ew ? u : 0, ew ? 0 : u, ew ? 0 : 1, ew ? 1 : 0, TileRaster.YARD_LADDER, off);
            int m = base.xs().length, l = lad[0].length;
            double[] rx = new double[m + l], ry = new double[m + l];
            System.arraycopy(base.xs(), 0, rx, 0, m);
            System.arraycopy(base.ys(), 0, ry, 0, m);
            // The apex is the base's last point and the ladder's first: the ladder follows, then the siding on to the fan's far end.
            int w = m;
            for (int qi = 1; qi < l; qi++) { rx[w] = lad[0][qi]; ry[w] = lad[1][qi]; w++; }
            rx = Arrays.copyOf(rx, w + 1);
            ry = Arrays.copyOf(ry, w + 1);
            rx[w] = ew ? b : lineAt + off;
            ry[w] = ew ? lineAt + off : b;
            // The siding holds what lies between its start, the ladder's end, and its far end.
            out.add(TrainSchedule.Route.through(yardAt, station, s, rx, ry, base.fadeTo(), Math.hypot(rx[w] - rx[w - 1], ry[w] - ry[w - 1]), apexAt));
        }
    }

    /** A polyline's points rounded by TrackCurves (RADIUS), with the world line's part: how far along the rounded polyline its first straight lasts. */
    private record Rounded(double[] xs, double[] ys, double fadeTo) { }

    /**
     * The route's points rounded (FX5): every turn replaced by its arc of
     * TrackCurves.RADIUS plots, less where the legs beside it are short; the
     * turns found are added to bendsOut where it is not null. fadeTo is the
     * world line's part, the along-distance of the point where the rounded
     * route leaves the first leg's straight: the leg's length, less the
     * tangent length of the turn at its far end, where there is one.
     */
    private static Rounded rounded(List<double[]> pts, List<TrackCurves.Bend> bendsOut) {
        double[] xs = new double[pts.size()], ys = new double[pts.size()];
        for (int i = 0; i < pts.size(); i++) { xs[i] = pts.get(i)[0]; ys[i] = pts.get(i)[1]; }
        double fade = Math.hypot(xs[1] - xs[0], ys[1] - ys[0]);
        List<TrackCurves.Bend> bends = TrackCurves.bends(xs, ys, TrackCurves.RADIUS);
        for (TrackCurves.Bend b : bends) if (b.x() == xs[1] && b.y() == ys[1]) fade -= b.t();
        if (bendsOut != null) bendsOut.addAll(bends);
        double[][] r = TrackCurves.round(xs, ys, TrackCurves.RADIUS);
        return new Rounded(r[0], r[1], fade);
    }

    /** Adds the point (x, y) to pts unless the last one is there (no leg of no length); the first point of a way from the highways' portal (HWW1) to an empty pts. */
    private static void addNew(List<double[]> pts, double x, double y) {
        double[] last = pts.isEmpty() ? null : pts.get(pts.size() - 1);
        if (last != null && Math.abs(last[0] - x) < 1e-9 && Math.abs(last[1] - y) < 1e-9) return;
        pts.add(new double[] { x, y });
    }

    /** A route through points, rounded at every turn (FX5), the world line's part its first leg's straight. */
    private static TrainSchedule.Route route(int yard, boolean station, int siding, List<double[]> pts, List<TrackCurves.Bend> bendsOut) {
        Rounded r = rounded(pts, bendsOut);
        return TrainSchedule.Route.through(yard, station, siding, r.xs(), r.ys(), r.fadeTo());
    }

    /** ...to a works' siding (FR7 slice 3): through the points, rounded, the world line's part its first leg's straight, no yard; a bulk unit train's alone. */
    private static TrainSchedule.Route routeToWorks(List<double[]> pts, List<TrackCurves.Bend> bendsOut, double holds) {
        Rounded r = rounded(pts, bendsOut);
        return TrainSchedule.Route.toWorks(r.xs(), r.ys(), r.fadeTo(), holds);
    }

    /* ----- the plans' sidings' trains (MF1, 2026-10-28) ----- */

    /**
     * Adds a route to every siding a district's plan laid (DistrictPlan.sidings(), kept at adopt() against its link): from the world line along the
     * main line to the railway plot the siding meets, then through its corners to its shed, each turn rounded by TrackCurves as the yards' and the
     * runs' sidings' routes are (rounded()), so the arcs the tiles draw (the bends go to `found`, the siding's plots to `sidingPlots`) are the
     * trains' own way. Until MF1 these sidings had no route - no train ever stood on them, "no track on no train's way" (Jerus, 2026-10-18) - and
     * their corners were the plots' square L (Jerus, 2026-10-23: "the railway still turns at right angles along the streets ... stubs that end
     * nowhere"). In the districts' order and each plan's ways in its own, so the routes keep their indices from the same plans; a district whose
     * link no longer holds (the runs moved, its plan was made again) has none until it is drawn again. Each holds the siding's plots, from the
     * railway plot to the shed: a unit train takes it only if it is as long as the train, which the plan lays no siding shorter than (sidingLeast()).
     */
    private void planSidingRoutes(List<TrainSchedule.Route> out, List<TrackCurves.Bend> found, java.util.Set<Long> sidingPlots, double fx, double fy, double lx, double ly) {
        if (planSidings.isEmpty()) return;
        int f = DistrictPlan.FRAME;
        for (District d : districts) {
            PlanSidings ps = planSidings.get(d.key);
            Link l = links.get(d);
            if (ps == null || l == null || l.stamp() != ps.stamp()) continue;
            int b = band(d.chainIndex);
            checkBand(b);
            if (d.chainIndex >= bandValidTo[b]) continue;
            long ox = (baseDX + d.dx) * DISTRICT, oy = (baseDY + d.dy) * DISTRICT;
            for (int[] way : ps.ways()) {
                if (way.length < 2) continue;
                double[][] to = runs.wayToPlot(ox + way[0] % f, oy + way[0] / f);
                if (to == null) continue;
                List<double[]> pts = new ArrayList<>();
                pts.add(new double[] { fx, fy });
                addNew(pts, lx, ly);
                for (int k = 0; k < to[0].length; k++) addNew(pts, to[0][k], to[1][k]);
                double holds = 0;
                for (int k = 1; k < way.length; k++) {
                    int ax = way[k - 1] % f, ay = way[k - 1] / f, cx = way[k] % f, cy = way[k] / f;
                    int n = Math.abs(cx - ax) + Math.abs(cy - ay), sx = Integer.signum(cx - ax), sy = Integer.signum(cy - ay);
                    holds += n;
                    addNew(pts, ox + cx + 0.5, oy + cy + 0.5);
                    // Its plots, for the bends the tiles draw (drawnBends(): a corner and its tangent points lie on track).
                    for (int s = 1; s <= n; s++) sidingPlots.add(((ox + ax + (long) sx * s) << 32) ^ ((oy + ay + (long) sy * s) & 0xffffffffL));
                }
                out.add(routeToWorks(pts, found, holds));
            }
        }
    }

    /* =====================================================================
       THE TRUCKS' ROUTES (0.8.8, batch FR5; spec-freight 4.7, D21)

       Marks run between the depots, yards, ports and works along the
       highway and the access roads. A truck is a schedule entry, as a train
       and a boat are (TruckSchedule): this finds the ways it drives and
       nothing else. Two kinds: the highways' (truckRoutes()), from the world
       line out at the city's edge in along the highways to each of their
       ramps, found as the trains' are (CityRuns.wayOn() on the highways net);
       and each drawn district's access roads (accessRoutesIn()), from the
       road's end on the street grid to the gate of the work it serves,
       traced when the plan is packed (accessWays(), Drawn.access) and never
       by drawing a plan here. Nothing in the model reads them.

       Since FR9 the screen draws neither of those alone but the
       TRIPS joined from them (tripsDrawn()): a truck's whole way from the
       world to a works' gate, so none stands and turns back at a ramp
       inside the city or comes out of the street grid from nowhere.
       truckRoutes() and accessRoutesIn() stay, as the pieces a trip is
       made of and what TruckRouteCheck 1 to 6 prove. Which tonnes a
       district's trips carry is the screen's to say, not this map's: its
       own works' and those of the districts about it that have no trips
       (TruckSchedule.sharesByTrips(), by CityMap.district()).
       ===================================================================== */


    /** The least a highway route runs along the highways, in plots, past the world line's own: shorter is the arm the line leaves from, where the trucks have no road to drive. */
    public static final double TRUCK_ROUTE_LEAST = 4;

    /** The most highway routes kept, 40: one to each ramp, the arms' order, a city of many arms is cut here (a route is a lane of trucks, and the legend would not read more). */
    public static final int TRUCK_ROUTES_MOST = 40;

    /** How far an access road's trucks fade in off the street grid, in plots: 3. */
    public static final double TRUCK_ACCESS_FADE = 3;

    /** truckRoutes()'s last answer, kept against the map's changes. */
    private List<TruckSchedule.Route> truckRoutesCache;
    private long truckRoutesAt = Long.MIN_VALUE;

    /**
     * The trucks' highway routes (TruckSchedule.Route, world true): for each
     * ramp the highways have (CityRuns.highwayRamps(): their arms' ends),
     * from TruckSchedule.WORLD_PLOTS out along the highways' world line (along
     * line.way(), over dry ground), in to where the line leaves the city's
     * ground, to the end of the arm it leaves from and along the highways to
     * the ramp (CityRuns.highwayWayTo(): wayOn() on the highways net, as the
     * railway's wayToPlot() is), points in plots, each a plot's middle; fadeTo
     * is the world part's length. A ramp the way does not reach, one that runs
     * under TRUCK_ROUTE_LEAST plots along the highways (the arm the line leaves
     * from) and a second route to the same plot are left out, and no more than
     * TRUCK_ROUTES_MOST are kept. Without the highways' world line (which
     * exists only while they reach a street, CityRuns.highwaysReach()) a route
     * starts at their portal instead, where their gate arm ends at the city's
     * own water (highwayPortal(), HWW1), faded in over PORTAL_FADE plots; with
     * neither, none. The map's alone: nothing in the model reads it. Kept
     * against changes().
     */
    public List<TruckSchedule.Route> truckRoutes() {
        if (truckRoutesCache != null && truckRoutesAt == changes) return truckRoutesCache;
        List<TruckSchedule.Route> out = new ArrayList<>();
        TruckGate gate = truckGate();
        if (gate != null) {
            java.util.Set<String> ends = new java.util.HashSet<>();
            for (long[] ramp : runs.highwayRamps()) {
                if (out.size() >= TRUCK_ROUTES_MOST) break;
                double[][] way = runs.highwayWayTo(gate.arm(), ramp[0], ramp[1]);
                if (way == null || way[0].length == 0) continue;
                double along = 0;
                for (int k = 1; k < way[0].length; k++) along += Math.hypot(way[0][k] - way[0][k - 1], way[1][k] - way[1][k - 1]);
                if (along < TRUCK_ROUTE_LEAST || !ends.add(ramp[0] + "," + ramp[1])) continue;
                List<double[]> pts = new ArrayList<>(gate.in());
                for (int k = 0; k < way[0].length; k++) addNew(pts, way[0][k], way[1][k]);
                out.add(truckRoute(true, pts, gate.fadeOver(pts)));
            }
        }
        truckRoutesCache = out;
        truckRoutesAt = changes;
        return out;
    }

    /** A truck route through points, fadeTo plots faded in. */
    private static TruckSchedule.Route truckRoute(boolean world, List<double[]> pts, double fadeTo) {
        double[] xs = new double[pts.size()], ys = new double[pts.size()];
        for (int i = 0; i < pts.size(); i++) { xs[i] = pts.get(i)[0]; ys[i] = pts.get(i)[1]; }
        return TruckSchedule.Route.through(world, xs, ys, fadeTo);
    }

    /** One district's access roads' routes, with the stable key it is told apart by: the district's own, the same every call. */
    public record DistrictRoutes(long key, List<TruckSchedule.Route> routes) { }

    /** A district's routes as last made, and what they were made against: its Drawn's stamp and its frame's origin in world plots. */
    private static final class AccessRoutes {
        long stamp, x0, y0;
        DistrictRoutes routes;
    }

    private final Map<Long, AccessRoutes> accessRoutesCache = new LinkedHashMap<>(PLANS_KEPT * 4, 0.75f, true) {
        @Override protected boolean removeEldestEntry(Map.Entry<Long, AccessRoutes> e) { return size() > 2 * PLANS_KEPT; }
    };

    /**
     * The access roads' routes (TruckSchedule.Route, world false) of the
     * districts already drawn whose frame meets the box (x0, y0) to (x1, y1),
     * in world plots, the corners inclusive: for each district its roads,
     * each from the road's end on the street grid through the corners of its
     * plots (a straight run kept to its ends) to the gate of the work it
     * serves, fadeTo TRUCK_ACCESS_FADE; a district with no road, or whose
     * plan is not drawn and current, is left out. A plan is never drawn here
     * (the screen's thread): the roads were traced when it was packed
     * (Drawn.access). Each district's routes are kept against its Drawn's
     * stamp, so a call with no change answers the same lists. The key is the
     * district's own, the same every call.
     */
    public List<DistrictRoutes> accessRoutesIn(long x0, long y0, long x1, long y1) {
        List<DistrictRoutes> out = new ArrayList<>();
        if (x1 < x0 || y1 < y0 || districts.isEmpty()) return out;
        // The frames reach DISTRICT plots past their origin (257 plots): a box meets the frame of every district from the one before its corner.
        long cx0 = Math.floorDiv(x0 - 1, DISTRICT) - baseDX, cx1 = Math.floorDiv(x1, DISTRICT) - baseDX;
        long cy0 = Math.floorDiv(y0 - 1, DISTRICT) - baseDY, cy1 = Math.floorDiv(y1, DISTRICT) - baseDY;
        if ((cx1 - cx0 + 1) * (cy1 - cy0 + 1) <= districts.size()) {
            for (long dy = cy0; dy <= cy1; dy++) {
                for (long dx = cx0; dx <= cx1; dx++) {
                    District d = districtAt(key((int) dx, (int) dy));
                    if (d != null) accessRoutesOf(d, out);
                }
            }
        } else {
            for (District d : districts) if (d.dx >= cx0 && d.dx <= cx1 && d.dy >= cy0 && d.dy <= cy1) accessRoutesOf(d, out);
        }
        return out;
    }

    /** Adds district d's access routes to out when its plan is drawn and current and it has any. */
    private void accessRoutesOf(District d, List<DistrictRoutes> out) {
        int b = band(d.chainIndex);
        checkBand(b);
        if (d.chainIndex >= bandValidTo[b]) return;
        Drawn got = drawn.get(d);
        Link l = links.get(d);
        if (got == null || l == null || got.stamp != l.stamp()) return;
        long ox = (baseDX + d.dx) * DISTRICT, oy = (baseDY + d.dy) * DISTRICT;
        AccessRoutes ar = accessRoutesCache.get(d.key);
        if (ar == null || ar.stamp != got.stamp || ar.x0 != ox || ar.y0 != oy) {
            ar = new AccessRoutes();
            ar.stamp = got.stamp;
            ar.x0 = ox;
            ar.y0 = oy;
            List<TruckSchedule.Route> routes = new ArrayList<>();
            if (got.access != null) for (int[] way : got.access) accessRouteInto(routes, way, ox, oy);
            ar.routes = routes.isEmpty() ? null : new DistrictRoutes(d.key, java.util.Collections.unmodifiableList(routes));
            accessRoutesCache.put(d.key, ar);
        }
        if (ar.routes != null) out.add(ar.routes);
    }

    /** Adds the route of one access road (Drawn.access: frame indices, the end first) to out: its plots' middles in world plots from the frame's origin (ox, oy), a straight run kept to its two ends. A way of one plot makes none. */
    private static void accessRouteInto(List<TruckSchedule.Route> out, int[] way, long ox, long oy) {
        if (way.length < 2) return;
        int f = DistrictPlan.FRAME;
        List<double[]> pts = new ArrayList<>();
        for (int i = 0; i < way.length; i++) {
            if (i > 0 && i < way.length - 1) {
                // Dropped when it lies on the straight line between its neighbours.
                int a = way[i - 1], b = way[i], c = way[i + 1];
                if ((b % f) - (a % f) == (c % f) - (b % f) && (b / f) - (a / f) == (c / f) - (b / f)) continue;
            }
            pts.add(new double[] { ox + way[i] % f + 0.5, oy + way[i] / f + 0.5 });
        }
        out.add(truckRoute(false, pts, TRUCK_ACCESS_FADE));
    }

    /**
     * How many works the city has that need an access road (batch FR7, D17):
     * the railway's yards the runs draw, the shore's berthed works (sea
     * terminals) and the Truck Depots among its buildings - read from what the
     * map holds, no plan drawn - and at least 1. The painter gives each drawn
     * district's roads their part of the city's trucks as its roads over this
     * count. A work whose plan finds it no road still counts; the count is
     * the works the plans are told of, not the roads laid.
     */
    public int accessRoadCount() {
        if (accessRoadCountAt == changes) return accessRoadCountCache;
        long n = runs.yards().size();
        for (CityShore.Work w : shore.works()) if (w.berthed()) n++;
        for (int t = 0; t < types.length; t++) {
            if (types[t] == null || types[t].category() != BuildingType.HAULAGE) continue;
            for (District d : districts) n += Math.max(0, d.counts[t]);
        }
        accessRoadCountCache = (int) Math.max(1, Math.min(Integer.MAX_VALUE, n));
        accessRoadCountAt = changes;
        return accessRoadCountCache;
    }

    /** accessRoadCount()'s last answer, kept against the map's changes. */
    private int accessRoadCountCache;
    private long accessRoadCountAt = Long.MIN_VALUE;

    /* ----- the trips (batch FR9) ----- */

    /*
       A truck's WHOLE TRIP (FR9; Jerus, 2026-10-28: the trucks "disappear into the void... but still inside the city"). FR5 drew the
       highways' trucks to each arm's end, a ramp, where they turned back, and the access roads' out of the street grid; a trip is the
       two joined: from the world line along the highways to a ramp, along the streets to an access road's end, down it to its works'
       gate - and, for the tonnes bought at home, from one works' gate to another's by the streets between them. The pieces are the
       ones above (the highways' way, CityRuns.highwayWayTo(); the access ways, Drawn.access), the street leg between them found here
       over the plans already drawn, and nothing is planned (the screen's thread: drawnOf() is never asked).
    */

    /** The plots about a district's frame, on every side, its trips look for a ramp over: DISTRICT (256), the three districts across about it. */
    public static final int TRIP_REACH = DISTRICT;

    /** What a truck pays to cross a street plot that is not an arterial's, boulevard's or access road's (those cost 1) in the trips' street search: 3, so a truck takes the arterials unless the other way is under a third as long. */
    public static final int TRIP_STREET_COST = 3;

    /** The side of the box a district's street search runs in, in plots: its frame grown by TRIP_REACH on every side. */
    static final int TRIP_BOX = DistrictPlan.FRAME + 2 * TRIP_REACH;

    /** A plot packed into a long (x high, y low), and none. */
    private static long plot(long x, long y) { return (x << 32) | (y & 0xffffffffL); }
    private static long plotX(long p) { return p >> 32; }
    private static long plotY(long p) { return (int) p; }
    private static final long NO_PLOT = Long.MIN_VALUE;

    /** One district's trips (TruckSchedule.Route: each road's world trip, then its home trip, road by road) with the stable key it is told apart by, the district's own, and the district: the tonnes its trips carry are its catchment's, its own works' and those of the districts about it that have no trips (TruckSchedule.sharesByTrips()). */
    public record DistrictTrips(long key, District district, List<TruckSchedule.Route> trips) { }

    /** One access road as the trips see it: its way (Drawn.access, in its frame's plots, the end first and the gate last), where that frame starts, and, once the search settled it, the ramp its street leg comes from and the leg's plots (ramp first, the road's end last; packed). */
    private static final class TripRoad {
        final int[] way;
        final long ox, oy, end, gate;
        long ramp = NO_PLOT;
        long[] leg;

        TripRoad(int[] way, long ox, long oy) {
            this.way = way;
            this.ox = ox;
            this.oy = oy;
            int f = DistrictPlan.FRAME;
            this.end = plot(ox + way[0] % f, oy + way[0] / f);
            this.gate = plot(ox + way[way.length - 1] % f, oy + way[way.length - 1] / f);
        }
    }

    /** A district's street legs as last made, and what they were made against: its plan's stamp, the stamps of the drawn plans its box meets, the runs over the box, and the arm the highways' line leaves from. */
    private static final class TripLegs {
        long stamp, met, hash;
        int arm;
        final List<TripRoad> roads = new ArrayList<>();
    }

    /** A drawn, current plan and where its frame starts, in world plots. */
    private record TripPlan(District d, Drawn dr, long ox, long oy) { }

    private final Map<Long, TripLegs> tripLegs = new HashMap<>();
    /** tripsDrawn()'s last answer, kept against the map's changes and the plans kept (drawnMoves). */
    private List<DistrictTrips> tripsCache;
    private long tripsAt = Long.MIN_VALUE, tripsMoved = Long.MIN_VALUE;
    /** Whether the highways have a way to a ramp plot, by the plot, for the pass being made. */
    private final Map<Long, Boolean> tripReach = new HashMap<>();

    /**
     * The trucks' trips (FR9; TruckSchedule.Route) of the districts whose
     * plan is drawn and current, by district key, those with a trip. Two
     * kinds. A WORLD trip (world true), for each access road of the district
     * the street search reached from a ramp: from TruckSchedule.WORLD_PLOTS
     * out along the highways' world line, the line's point, in along the
     * highways to the ramp (CityRuns.highwayWayTo()), along the streets to the
     * road's end, down the road to its work's gate; fadeTo the world part's
     * length. A HOME trip (Route.home()) for each of those roads that has a
     * partner, the nearest other road (end to end, ties by key and order)
     * whose street leg comes to the same ramp: out of the partner's gate,
     * along its road to its end, along its leg toward the ramp until it
     * meets this road's, down this road's leg, its end and its road to its
     * gate; fadeTo TRUCK_ACCESS_FADE.
     *
     * THE STREET LEG, one search a district: a multi-source Dial's search
     * (TRIP_STREET_COST) from the highways' ramps that carry a street and have
     * a way along the highways, over the street plots of the plans drawn (a
     * plot's code as streetAt() reads it; arterials, boulevards and access
     * roads cost 1, any other street TRIP_STREET_COST) in the district's frame
     * grown by TRIP_REACH, until every road end of the district is settled; a
     * road's leg is the tree's way from its ramp to its end, a road that ends
     * at a ramp having a leg of that plot alone. A road no ramp reached: no
     * world trip for it; where the highways have no world line but a portal
     * (highwayPortal(), HWW1: their gate arm ends at the city's own water),
     * the world trip comes out of the portal. NO WAY IN YET: while they have
     * neither (a city before its highways leave it) there is no trip to follow
     * whole, and each drawn road keeps FR5's access route instead (from its
     * end on the streets to its gate, every load: accessRouteInto()).
     *
     * A plan is NEVER drawn here (the screen's thread): the plans kept are
     * walked, not asked. Kept against changes() and the plans kept; when
     * either moves a district's legs are kept while its plan's stamp, the
     * stamps of the drawn plans its box meets and the runs over its box
     * (CityRuns.frameHash()) are what they were made against, and the
     * highways' parts and the home trips are made again (cheap). A district
     * not drawn takes no trip, and gets its trips once it is. The map's
     * alone: nothing in the model reads it.
     */
    public List<DistrictTrips> tripsDrawn() {
        if (tripsCache != null && tripsAt == changes && tripsMoved == drawnMoves) return tripsCache;
        // The plans drawn and current as accessRoutesOf() judges them, found by walking the kept plans (get() would put one
        // last in the order they are let go in, and drawnOf() would plan): by district key.
        List<TripPlan> plans = new ArrayList<>();
        for (Map.Entry<District, Drawn> e : new ArrayList<>(drawn.entrySet())) {
            District d = e.getKey();
            Drawn got = e.getValue();
            int b = band(d.chainIndex);
            checkBand(b);
            Link l = links.get(d);
            if (d.chainIndex >= bandValidTo[b] || l == null || got == null || got.stamp != l.stamp()) continue;
            plans.add(new TripPlan(d, got, (baseDX + d.dx) * DISTRICT, (baseDY + d.dy) * DISTRICT));
        }
        plans.sort(java.util.Comparator.comparingLong(p -> p.d().key));
        TruckGate gate = truckGate();
        List<DistrictTrips> out = new ArrayList<>();
        Map<Long, TripLegs> kept = new HashMap<>();
        if (gate != null) {
            tripReach.clear();
            for (TripPlan p : plans) {
                if (p.dr().access == null) continue;
                long hash = runs.frameHash(p.ox() - TRIP_REACH, p.oy() - TRIP_REACH, TRIP_BOX, TRIP_BOX), met = metStamps(plans, p);
                TripLegs legs = tripLegs.get(p.d().key);
                if (legs == null || legs.stamp != p.dr().stamp || legs.met != met || legs.hash != hash || legs.arm != gate.arm()) {
                    legs = new TripLegs();
                    legs.stamp = p.dr().stamp;
                    legs.met = met;
                    legs.hash = hash;
                    legs.arm = gate.arm();
                    for (int[] way : p.dr().access) if (way.length >= 2) legs.roads.add(new TripRoad(way, p.ox(), p.oy()));
                    if (!legs.roads.isEmpty()) tripSearch(p, plans, gate.arm(), legs);
                }
                kept.put(p.d().key, legs);
            }
            tripReach.clear();
            tripTrips(plans, kept, gate, out);
        } else {
            // No way in from the world yet (a city before its highways leave it): each drawn road keeps FR5's access route, from its
            // end on the streets to its gate, every load - what Jerus checked on such a city (FR5-C) - until a whole trip can be drawn.
            for (TripPlan p : plans) {
                if (p.dr().access == null) continue;
                List<TruckSchedule.Route> routes = new ArrayList<>();
                for (int[] way : p.dr().access) accessRouteInto(routes, way, p.ox(), p.oy());
                if (!routes.isEmpty()) out.add(new DistrictTrips(p.d().key, p.d(), java.util.Collections.unmodifiableList(routes)));
            }
        }
        tripLegs.clear();
        tripLegs.putAll(kept);
        tripsCache = java.util.Collections.unmodifiableList(out);
        tripsAt = changes;
        tripsMoved = drawnMoves;
        return tripsCache;
    }

    /** A fold of the keys and stamps of the drawn plans whose frame meets p's search box, in key order: what its street legs were read from. */
    private static long metStamps(List<TripPlan> plans, TripPlan p) {
        long x0 = p.ox() - TRIP_REACH, y0 = p.oy() - TRIP_REACH, h = World.mix(0x4D455421L);
        for (TripPlan q : plans) {
            if (!meetsBox(q, x0, y0)) continue;
            h = World.mix(h ^ q.d().key ^ q.dr().stamp * 0x9E3779B97F4A7C15L);
        }
        return h;
    }

    /** Whether plan q's frame meets the search box starting at world plot (x0, y0). */
    private static boolean meetsBox(TripPlan q, long x0, long y0) {
        return q.ox() < x0 + TRIP_BOX && q.ox() + DistrictPlan.FRAME > x0 && q.oy() < y0 + TRIP_BOX && q.oy() + DistrictPlan.FRAME > y0;
    }

    /* The street search's scratch, kept and stamped (as DistrictPlan's accSeen) so none is cleared or allocated per search: made on the first search, TRIP_BOX squared a plot. */
    private int[] tripSeen, tripDist, tripPrev;
    private byte[] tripCost, tripEnd, tripFixed, tripMarks;
    private int tripStamp;
    private final int[][] tripQ = new int[TRIP_STREET_COST + 1][];
    private final int[] tripN = new int[TRIP_STREET_COST + 1];
    /** The drawn plans the search box meets by district key, read by streetAt() without planning (its `plan` false): a district missing here has none. */
    private final Map<Long, Drawn> tripPlans = new HashMap<>();

    /** Forgets the street legs kept and the trips asked last, so the next tripsDrawn() makes them all again: a harness's, to time a warm remake. */
    void forgetTrips() {
        tripLegs.clear();
        tripsCache = null;
    }

    /** How many street searches were made: a harness's, to tell legs kept from legs made again. */
    private int tripSearches;

    int tripSearches() { return tripSearches; }

    /** The bytes the street search's scratch holds (0 before the first search). */
    long tripScratchBytes() {
        if (tripSeen == null) return 0;
        long b = 0;
        for (int[] a : new int[][] { tripSeen, tripDist, tripPrev }) b += 4L * a.length;
        for (byte[] a : new byte[][] { tripCost, tripEnd, tripFixed, tripMarks }) b += a.length;
        for (int[] q : tripQ) if (q != null) b += 4L * q.length;
        return b;
    }

    /**
     * The street legs of one district's roads (legs.roads), settled from the ramps in its search box by a Dial's search over the
     * drawn plans' streets; each road's ramp and leg are set when a ramp reached its end.
     */
    private void tripSearch(TripPlan p, List<TripPlan> plans, int arm, TripLegs legs) {
        tripSearches++;
        int area = TRIP_BOX * TRIP_BOX, bw = TRIP_BOX;
        if (tripSeen == null) {
            tripSeen = new int[area];
            tripDist = new int[area];
            tripPrev = new int[area];
            tripCost = new byte[area];
            tripEnd = new byte[area];
            tripFixed = new byte[area];
            tripMarks = new byte[area];
        }
        long bx0 = p.ox() - TRIP_REACH, by0 = p.oy() - TRIP_REACH;
        tripPlans.clear();
        for (TripPlan q : plans) if (meetsBox(q, bx0, by0)) tripPlans.put(q.d().key, q.dr());
        if (++tripStamp == Integer.MAX_VALUE) {
            Arrays.fill(tripSeen, 0);
            tripStamp = 1;
        }
        Arrays.fill(tripN, 0);
        // The road ends the search has to settle: a street plot each, flagged.
        int left = 0;
        for (TripRoad r : legs.roads) {
            int i = (int) ((plotY(r.end) - by0) * bw + (plotX(r.end) - bx0));
            if (tripCostOf(i, bx0, by0, bw) > 0 && tripEnd[i] == 0) { tripEnd[i] = 1; left++; }
        }
        // Its sources: the ramps in the box that carry a street and have a way along the highways.
        int pending = 0;
        if (left > 0) {
            runs.fill(bx0, by0, bw, bw, tripFixed, tripMarks, false);
            for (int i = 0; i < area; i++) {
                if ((tripMarks[i] & CityRuns.M_RAMP) == 0 || tripCostOf(i, bx0, by0, bw) == 0) continue;
                long rx = bx0 + i % bw, ry = by0 + i / bw, key = plot(rx, ry);
                Boolean reach = tripReach.get(key);
                if (reach == null) {
                    reach = runs.highwayWayTo(arm, rx, ry) != null;
                    tripReach.put(key, reach);
                }
                if (!reach) continue;
                tripDist[i] = 0;
                tripPrev[i] = -1;
                tripPush(0, i);
                pending++;
            }
        }
        for (int d = 0; pending > 0 && left > 0; d++) {
            int q = d % tripQ.length;
            for (int k = 0; k < tripN[q] && left > 0; k++) {
                int a = tripQ[q][k];
                pending--;
                if (tripDist[a] != d) continue;
                tripDist[a] = ~d;
                if (tripEnd[a] != 0 && --left == 0) break;
                int x = a % bw, y = a / bw;
                for (int dir = 0; dir < 4; dir++) {
                    if (dir == 0 && y == 0 || dir == 1 && x == bw - 1 || dir == 2 && y == bw - 1 || dir == 3 && x == 0) continue;
                    int b = dir == 0 ? a - bw : dir == 1 ? a + 1 : dir == 2 ? a + bw : a - 1;
                    int c = tripCostOf(b, bx0, by0, bw);
                    if (c == 0 || tripDist[b] < 0 || d + c >= tripDist[b]) continue;
                    tripDist[b] = d + c;
                    tripPrev[b] = a;
                    tripPush(d + c, b);
                    pending++;
                }
            }
            tripN[q] = 0;
        }
        // Each road's leg: the way back from its end along tripPrev to the ramp it came from, turned about.
        for (TripRoad r : legs.roads) {
            int i = (int) ((plotY(r.end) - by0) * bw + (plotX(r.end) - bx0));
            if (tripSeen[i] != tripStamp || tripDist[i] >= 0) continue;
            int n = 0;
            for (int a = i; a >= 0; a = tripPrev[a]) n++;
            long[] leg = new long[n];
            int k = n;
            for (int a = i; a >= 0; a = tripPrev[a]) leg[--k] = plot(bx0 + a % bw, by0 + a / bw);
            r.ramp = leg[0];
            r.leg = leg;
        }
        for (TripRoad r : legs.roads) tripEnd[(int) ((plotY(r.end) - by0) * bw + (plotX(r.end) - bx0))] = 0;
    }

    /**
     * What it costs a truck to drive box plot i (the world plot (bx0 + i % bw, by0 + i / bw)): 1 on an arterial, a boulevard or an
     * access road, TRIP_STREET_COST on any other street, 0 where no street is drawn. Read from the plans on the first touch of a search.
     */
    private int tripCostOf(int i, long bx0, long by0, int bw) {
        if (tripSeen[i] != tripStamp) {
            tripSeen[i] = tripStamp;
            tripDist[i] = Integer.MAX_VALUE;
            tripPrev[i] = -1;
            int code = streetAt(bx0 + i % bw, by0 + i / bw, tripPlans, false) & 0xff, role = (code >> TilePainter.S_ROLE_SHIFT) & 3;
            tripCost[i] = (byte) ((code & TilePainter.S_KIND) == DistrictPlan.NONE ? 0
                    : role == TilePainter.S_ARTERIAL || role == TilePainter.S_BOULEVARD || role == TilePainter.S_ACCESS ? 1 : TRIP_STREET_COST);
        }
        return tripCost[i];
    }

    /** Queues plot a at distance d in its bucket (d modulo the buckets: an edge costs at most TRIP_STREET_COST, one more buckets than that are Dial's whole circle). */
    private void tripPush(int d, int a) {
        int q = d % tripQ.length;
        if (tripQ[q] == null) tripQ[q] = new int[1024];
        else if (tripN[q] == tripQ[q].length) tripQ[q] = Arrays.copyOf(tripQ[q], tripN[q] * 2);
        tripQ[q][tripN[q]++] = a;
    }

    /**
     * The trips of every district in `plans` whose street legs are in `kept`, into out: the world trips, and the home trips among the roads
     * whose legs come to one ramp. Made whole each time (the highways' parts are cheap).
     */
    private void tripTrips(List<TripPlan> plans, Map<Long, TripLegs> kept, TruckGate gate, List<DistrictTrips> out) {
        // The roads by the ramp their leg comes from, in district and road order.
        Map<Long, List<TripRoad>> byRamp = new HashMap<>();
        for (TripPlan p : plans) {
            TripLegs legs = kept.get(p.d().key);
            if (legs != null) for (TripRoad r : legs.roads) if (r.leg != null) byRamp.computeIfAbsent(r.ramp, ramp -> new ArrayList<>()).add(r);
        }
        Map<Long, double[][]> highway = new HashMap<>();
        for (TripPlan p : plans) {
            TripLegs legs = kept.get(p.d().key);
            if (legs == null) continue;
            List<TruckSchedule.Route> trips = new ArrayList<>();
            for (TripRoad r : legs.roads) {
                if (r.leg == null) continue;
                // The world trip.
                double[][] way = highway.computeIfAbsent(r.ramp, ramp -> {
                    double[][] w = runs.highwayWayTo(gate.arm(), plotX(ramp), plotY(ramp));
                    return w == null || w[0].length == 0 ? new double[0][] : w;
                });
                if (way.length > 0) {
                    List<double[]> pts = new ArrayList<>(gate.in());
                    for (int k = 0; k < way[0].length; k++) addNew(pts, way[0][k], way[1][k]);
                    // ...the street leg and the access road each straightened by itself, so the road's end stays a point of the trip.
                    List<double[]> leg = new ArrayList<>(), road = new ArrayList<>();
                    addLeg(leg, r.leg, 0, r.leg.length - 1, 1);
                    addWay(road, r.way, r.ox, r.oy, false, 0);
                    appendStraight(pts, leg);
                    appendStraight(pts, road);
                    trips.add(truckRoute(true, pts, gate.fadeOver(pts)));
                }
                // The home trip: from the nearest other road's gate that comes to the same ramp.
                TripRoad partner = null;
                long best = Long.MAX_VALUE;
                for (TripRoad o : byRamp.get(r.ramp)) {
                    if (o == r) continue;
                    long dx = plotX(o.end) - plotX(r.end), dy = plotY(o.end) - plotY(r.end), d2 = dx * dx + dy * dy;
                    if (d2 < best) { best = d2; partner = o; }
                }
                if (partner == null) continue;
                // Where the partner's way out to the ramp - its access road from its gate to its end, then its leg - first meets this road's
                // way in from the ramp - its leg, then its access road: roads from one ramp share the street they leave it by, and a trip
                // never goes out along the shared part and back. The first plot of the partner's, from its gate, that this road's has.
                int legN = r.leg.length, f = DistrictPlan.FRAME, bw = partner.way.length, bl = partner.leg.length;
                Map<Long, Integer> mine = new HashMap<>();
                for (int j = 0; j < legN; j++) mine.put(r.leg[j], j);
                for (int j = 1; j < r.way.length; j++) mine.putIfAbsent(plot(r.ox + r.way[j] % f, r.oy + r.way[j] / f), legN - 1 + j);
                int meetAt = -1, mineAt = -1;
                for (int i = 0; i < bw + bl - 1 && meetAt < 0; i++) {
                    long at = i < bw ? plot(partner.ox + partner.way[bw - 1 - i] % f, partner.oy + partner.way[bw - 1 - i] / f) : partner.leg[bl - 2 - (i - bw)];
                    Integer j = mine.get(at);
                    if (j != null) { meetAt = i; mineAt = j; }
                }
                if (meetAt < 0) continue;
                // Out of the partner's gate along its road, back along its leg to where it meets this road's way, down that way to its gate:
                // each piece straightened by itself, so the roads' ends and the meeting stay points of the trip.
                List<double[]> pts = new ArrayList<>(), piece = new ArrayList<>();
                addWay(piece, partner.way, partner.ox, partner.oy, true, meetAt < bw ? bw - 1 - meetAt : 0);
                appendStraight(pts, piece);
                piece = new ArrayList<>();
                if (meetAt >= bw) addLeg(piece, partner.leg, bl - 1, bl - 2 - (meetAt - bw), -1);
                appendStraight(pts, piece);
                piece = new ArrayList<>();
                if (mineAt < legN) addLeg(piece, r.leg, mineAt, legN - 1, 1);
                appendStraight(pts, piece);
                piece = new ArrayList<>();
                addWay(piece, r.way, r.ox, r.oy, false, Math.max(0, mineAt - legN + 1));
                appendStraight(pts, piece);
                if (pts.size() >= 2) trips.add(homeRoute(pts));
            }
            if (!trips.isEmpty()) out.add(new DistrictTrips(p.d().key, p.d(), java.util.Collections.unmodifiableList(trips)));
        }
    }

    /** A home trip through points, TRUCK_ACCESS_FADE faded in. */
    private static TruckSchedule.Route homeRoute(List<double[]> pts) {
        double[] xs = new double[pts.size()], ys = new double[pts.size()];
        for (int i = 0; i < pts.size(); i++) { xs[i] = pts.get(i)[0]; ys[i] = pts.get(i)[1]; }
        return TruckSchedule.Route.home(xs, ys, TRUCK_ACCESS_FADE);
    }

    /** Adds the middles of leg plots from index `from` to `to` (inclusive) stepping `step`, no point twice running. */
    private static void addLeg(List<double[]> pts, long[] leg, int from, int to, int step) {
        for (int k = from; step > 0 ? k <= to : k >= to; k += step) addPoint(pts, plotX(leg[k]) + 0.5, plotY(leg[k]) + 0.5);
    }

    /** Adds the middles of an access way's plots (Drawn.access: frame indices, the end first) in the world from frame origin (ox, oy): from index `from` to the gate, or, when `reversed`, the gate to the end. */
    private static void addWay(List<double[]> pts, int[] way, long ox, long oy, boolean reversed, int from) {
        int f = DistrictPlan.FRAME;
        if (reversed) for (int k = way.length - 1; k >= from; k--) addPoint(pts, ox + way[k] % f + 0.5, oy + way[k] / f + 0.5);
        else for (int k = from; k < way.length; k++) addPoint(pts, ox + way[k] % f + 0.5, oy + way[k] / f + 0.5);
    }

    private static void addPoint(List<double[]> pts, double x, double y) {
        if (!pts.isEmpty()) {
            double[] last = pts.get(pts.size() - 1);
            if (Math.abs(last[0] - x) < 1e-9 && Math.abs(last[1] - y) < 1e-9) return;
        }
        pts.add(new double[] { x, y });
    }

    /** Adds the points of `piece` straightened (straight()) to out, none twice running. */
    private static void appendStraight(List<double[]> out, List<double[]> piece) {
        for (double[] q : straight(piece)) addPoint(out, q[0], q[1]);
    }

    /** The points with those dropped that lie on the straight line between their neighbours, going on: a run along a row or a column is kept to its two ends. */
    private static List<double[]> straight(List<double[]> pts) {
        List<double[]> out = new ArrayList<>();
        for (int i = 0; i < pts.size(); i++) {
            if (i > 0 && i < pts.size() - 1) {
                double[] a = out.get(out.size() - 1), b = pts.get(i), c = pts.get(i + 1);
                double ux = b[0] - a[0], uy = b[1] - a[1], vx = c[0] - b[0], vy = c[1] - b[1];
                if (Math.abs(ux * vy - uy * vx) < 1e-9 && ux * vx + uy * vy > 0) continue;
            }
            out.add(pts.get(i));
        }
        return out;
    }

    /**
     * What the trips made of the roads of the districts last asked (tripsDrawn()): {roads, roads whose leg is a ramp alone (the road
     * ends at one), roads with a street leg of more than a plot, roads no ramp reached}. For the harness and its figures.
     */
    int[] tripRoadCounts() {
        int[] out = new int[4];
        for (TripLegs legs : tripLegs.values()) {
            for (TripRoad r : legs.roads) {
                out[0]++;
                if (r.leg == null) out[3]++;
                else if (r.leg.length == 1) out[1]++;
                else out[2]++;
            }
        }
        return out;
    }

    /** Terrain lines (a tile's row or column, World.lineTerrain()) the runs' ground keeps: 4,096, about 460 KB - a corridor's way ahead and back, at any size. */
    static final int RUN_LINES_KEPT = 4096;

    /** ...whole tiles, for a 45-degree way: 256. */
    static final int RUN_TILES_KEPT = 256;

    /**
     * ...and while a link's search runs (CityRuns.linkWay(), AP2): 8,192 tiles, so a search of LINK_SEARCH plots, 2,048 tiles' worth and
     * the ground beside them, reads each tile once (slot 9 at 17 million people: two searches a month read 4,046 tiles, 89,679 times at 256).
     */
    static final int RUN_SEARCH_TILES_KEPT = 8192;

    /**
     * The ground the runs read (CityRuns.Ground): a plot's World class where
     * the city owns it, -1 where it does not - the terrain a tile's row or
     * column at a time (World.lineTerrain(), byte for byte the painter's
     * tileTerrain()), a 45-degree way a whole tile at a time, ownership a tile
     * at a time from the grid (tileOwnership()).
     */
    private final class RunGround implements CityRuns.Ground {
        private final Map<Long, byte[]> lines = new LinkedHashMap<>(RUN_LINES_KEPT * 2, 0.75f, true) {
            @Override protected boolean removeEldestEntry(Map.Entry<Long, byte[]> e) { return size() > RUN_LINES_KEPT; }
        };
        /** How many tiles the three maps below keep: RUN_TILES_KEPT, or RUN_SEARCH_TILES_KEPT while a link's search runs (searching(), AP2). */
        private int tilesKept = RUN_TILES_KEPT;
        /** The tiles whose terrain it has drawn (a miss of `tiles`): a harness's (GatewayCheck, AP2). */
        private long drawn;
        private final Map<Long, byte[]> tiles = new LinkedHashMap<>(RUN_TILES_KEPT * 2, 0.75f, true) {
            @Override protected boolean removeEldestEntry(Map.Entry<Long, byte[]> e) { return size() > tilesKept; }
        };
        private final Map<Long, boolean[]> owned = new LinkedHashMap<>(RUN_TILES_KEPT * 2, 0.75f, true) {
            @Override protected boolean removeEldestEntry(Map.Entry<Long, boolean[]> e) { return size() > tilesKept; }
        };
        /** ET5: ownership with no mask (atRaw()), kept only while the city holds a picture of its landmasses; the same size and the same version as `owned`. */
        private final Map<Long, boolean[]> rawOwned = new LinkedHashMap<>(RUN_TILES_KEPT * 2, 0.75f, true) {
            @Override protected boolean removeEldestEntry(Map.Entry<Long, boolean[]> e) { return size() > tilesKept; }
        };

        /**
         * (AP2) A link's search keeps every tile it reads, so its breadth-first ring, wider than RUN_TILES_KEPT tiles on a large
         * city, does not draw the same tile's terrain again at every step; once it ends the maps keep their usual size, the
         * tiles read least recently let go. What is kept changes, never what is read.
         */
        @Override public void searching(boolean on) {
            tilesKept = on ? RUN_SEARCH_TILES_KEPT : RUN_TILES_KEPT;
            if (!on) {
                trim(tiles);
                trim(owned);
                trim(rawOwned);
            }
        }

        /** Lets go the eldest tiles of an access-ordered map until it holds tilesKept. */
        private void trim(Map<Long, ?> m) {
            java.util.Iterator<Long> it = m.keySet().iterator();
            while (m.size() > tilesKept && it.hasNext()) {
                it.next();
                it.remove();
            }
        }
        private long rawAt = Long.MIN_VALUE, lastRawKey = Long.MIN_VALUE;
        private boolean[] lastRaw;
        private long ownedAt = Long.MIN_VALUE, lastLineKey = Long.MIN_VALUE, lastOwnKey = Long.MIN_VALUE;
        private byte[] lastLine;
        private boolean[] lastOwn;
        private int lastCover;
        private final boolean[] ALL_OWNED = new boolean[0], NONE_OWNED = new boolean[0];

        @Override public int at(long x, long y, int dir) {
            return read(x, y, dir, true);
        }

        /**
         * ...with the ownership unmasked (ET5): a plot the city owns whatever landmass it lies on, as at() reads it where the city
         * is on one landmass. What a sea terminal's work is laid on: the island's shore is owned ground the runs cannot use, and a
         * terminal is the one thing that stands there (shoreSpot(t, mines, L)). With no picture of the landmasses it is at().
         */
        int atRaw(long x, long y, int dir) {
            return read(x, y, dir, landmasses == null);
        }

        private int read(long x, long y, int dir, boolean masked) {
            if (x < 0 || y < 0 || x >= World.SIDE || y >= World.SIDE) return -1;
            long tx = x >> 5, ty = y >> 5;
            int ix = (int) (x & (World.TILE - 1)), iy = (int) (y & (World.TILE - 1));
            if (!(masked ? ownedAt(tx, ty, ix, iy) : rawOwnedAt(tx, ty, ix, iy))) return -1;
            // A work on the shore and the plot round it, and a quay, are not the runs' ground (0.7.97): no run crosses a terminal.
            if (!shore.isEmpty() && shore.blocks(x, y)) return -1;
            long tk = (tx << 20) | ty;
            if (dir < 0 || (dir & 1) == 1) {
                byte[] t = tiles.get(tk);
                if (t == null) {
                    t = new byte[TilePainter.PLOTS];
                    World.of(worldKey).tileTerrain(tx, ty, t);
                    drawn++;
                    tiles.put(tk, t);
                }
                return t[iy * World.TILE + ix];
            }
            boolean col = dir == 2 || dir == 6;
            int at = col ? ix : iy;
            long key = (tk << 6) | ((long) at << 1) | (col ? 1 : 0);
            if (key != lastLineKey) {
                byte[] t = tiles.get(tk);
                byte[] line = lines.get(key);
                if (line == null) {
                    line = new byte[World.TILE];
                    if (t != null) {
                        for (int i = 0; i < World.TILE; i++) line[i] = t[col ? i * World.TILE + at : at * World.TILE + i];
                    } else World.of(worldKey).lineTerrain(tx, ty, col, at, line);
                    lines.put(key, line);
                }
                lastLineKey = key;
                lastLine = line;
            }
            return lastLine[col ? iy : ix];
        }

        /** Whether the city owns plot (ix, iy) of tile (tx, ty): the grid's cover of the tile, its leaves where it owns some. */
        private boolean ownedAt(long tx, long ty, int ix, int iy) {
            long v = version();
            if (v != ownedAt) { owned.clear(); ownedAt = v; lastOwnKey = Long.MIN_VALUE; }
            long tk = (tx << 20) | ty;
            if (tk != lastOwnKey) {
                boolean[] o = owned.get(tk);
                if (o == null) {
                    int c = cover(land.grid().cover(5, tx, ty));
                    if (c == ALL) o = ALL_OWNED;
                    else if (c == NONE) o = NONE_OWNED;
                    else {
                        o = new boolean[TilePainter.PLOTS];
                        land.grid().tileFlags(tx, ty, o);
                    }
                    // ET5: ground the island rule masks is no ground to the runs (owned, but nothing is laid there): the runs stop at a landmass's edge, a neck the layer splits included (CL5's case I).
                    if (landmasses != null && o != NONE_OWNED) {
                        boolean[] m = mask.of(tx, ty);
                        if (m != null) {
                            boolean[] kept = new boolean[TilePainter.PLOTS];
                            for (int i = 0; i < TilePainter.PLOTS; i++) kept[i] = (o == ALL_OWNED || o[i]) && !m[i];
                            o = kept;
                        }
                    }
                    owned.put(tk, o);
                }
                lastOwnKey = tk;
                lastOwn = o;
            }
            if (lastOwn == ALL_OWNED) return true;
            if (lastOwn == NONE_OWNED) return false;
            return lastOwn[iy * World.TILE + ix];
        }

        /** Whether the city owns plot (ix, iy) of tile (tx, ty), whatever landmass it is on: ownedAt() without the island rule's mask (ET5; atRaw()). */
        private boolean rawOwnedAt(long tx, long ty, int ix, int iy) {
            long v = version();
            if (v != rawAt) { rawOwned.clear(); rawAt = v; lastRawKey = Long.MIN_VALUE; }
            long tk = (tx << 20) | ty;
            if (tk != lastRawKey) {
                boolean[] o = rawOwned.get(tk);
                if (o == null) {
                    int c = cover(land.grid().cover(5, tx, ty));
                    if (c == ALL) o = ALL_OWNED;
                    else if (c == NONE) o = NONE_OWNED;
                    else {
                        o = new boolean[TilePainter.PLOTS];
                        land.grid().tileFlags(tx, ty, o);
                    }
                    rawOwned.put(tk, o);
                }
                lastRawKey = tk;
                lastRaw = o;
            }
            if (lastRaw == ALL_OWNED) return true;
            if (lastRaw == NONE_OWNED) return false;
            return lastRaw[iy * World.TILE + ix];
        }

        @Override public long version() {
            long v = landVersion ^ ((long) land.purchases().size() << 32) ^ land.centreStamp() ^ shore.version() * 0x9E3779B97F4A7C15L;
            // ET5: the linked set is part of the ground (a landmass linked unmasks its plots); folded only while the city holds a picture.
            if (landmasses != null) v ^= landmasses.stamp() * 0xBF58476D1CE4E5B9L;
            return World.mix(v);
        }

        @Override public long[] box() {
            LandGrid g = land.grid();
            if (g.ownedPlots() == 0) return new long[] { siteX, siteY, siteX, siteY };
            return new long[] { g.minX(), g.minY(), g.maxX() - 1, g.maxY() - 1 };
        }

        /**
         * (SPD1-L, AP3) What at() reads besides the frozen terrain: the land's grid and the fills it has had (LandGrid.fills()),
         * the centre's stamp, the shore's works and the linked landmasses (the island mask).
         */
        private record Mark(LandGrid grid, int fills, long centre, long shore, long links) { }

        @Override public Object mark() {
            LandGrid g = land.grid();
            return new Mark(g, g.fills(), land.centreStamp(), shore.version(), linksStamp());
        }

        /** (SPD1-L, AP3) The same grid with no fill since meeting the box, and the centre, the shore and the linked set as they were. */
        @Override public boolean unchangedWithin(Object mark, long x0, long y0, long x1, long y1) {
            if (!(mark instanceof Mark m)) return false;
            LandGrid g = land.grid();
            return m.grid() == g && m.centre() == land.centreStamp() && m.shore() == shore.version() && m.links() == linksStamp()
                    && !g.filledWithin(m.fills(), x0, y0, x1, y1);
        }
    }

    private final RunGround runGround = new RunGround();

    /** The ground the runs read: a harness's, to lay runs of its own on the city's ground. */
    CityRuns.Ground runGround() { return runGround; }

    /** (AP2) The tiles the runs' ground keeps now, and the tiles' terrain it has drawn since the map was made: a harness's (GatewayCheck, AP2). */
    int runTilesHeld() { return runGround.tiles.size(); }
    long runTilesDrawn() { return runGround.drawn; }
    /** (AP2) The tiles each ownership keep holds now, the masked and the raw (ET5), which searching(false) trims as it trims the tiles: a harness's (GatewayCheck, AP2). */
    int[] runOwnedHeld() { return new int[] { runGround.owned.size(), runGround.rawOwned.size() }; }

    /* =====================================================================
       THE CITY'S GROUND IN PIECES (batch CL5, slice B)

       The runs lay a highway net on each piece of the city's owned dry
       ground that the water (or the city's own edge) parts and that holds
       buildings (CityRuns.Pieces, layHighways()); this is the map's answer to
       what the pieces are. The ground is read at TILES (World.TILE, 32
       plots): a tile is LAND when one of its four samples - the plots 8 and
       24 in, each way, the centres of its quarters - is owned, dry ground the
       works on the shore do not block (RunGround's rule; IslandProbe's, which
       measured Jerus's cities), and a piece is a set of land tiles joined
       eight ways. Piece 0 is the HOME piece, the founding site's tile's (else
       the nearest within PIECE_HOME_REACH tiles, ring by ring; a vacant slot
       when there is none); the others follow in the row-major order of their
       first tile, so the same ground always gives the same indices.

       WORKED OUT AGAIN WHEN THE GROUND MOVES, never every month: the runs'
       ground version (a purchase, the centre, a work on the shore) is what it
       is kept against. A purchase only ADDS owned ground, so the tiles of the
       new rectangles alone are read and joined to the pieces they touch
       (union-find; the first time, a restatement or a work on the shore reads
       the whole box the same way); a tile's terrain verdict, the only
       expensive thing, is kept for ever (the terrain does not change). A tile
       is a label in a chunk of 64 x 64 tiles, a chunk only where there is
       land, so a city of billions (14,000 districts, 900,000 tiles) keeps
       about 4 MB and a box that spans the world no more than its land.

       WEIGHT of a piece: the plots its districts' BUILDINGS stand on -
       District.usedCells less the cells of the types that are not buildings
       drawn on a district's ground (roads, highways, track and the works at
       sea) - each district credited whole to the piece holding most of its
       8 x 8 tiles' land. Taken at the month's first ask, so a city of one
       piece (which never asks) pays nothing for it. HUB of a piece: among its
       tiles the nearest the founding site's tile (ties: the northern, then
       the western) whose highway line crossing is owned dry ground, found on
       the first ask and kept until the ground moves.
       ===================================================================== */

    /** How many chunks of the pieces' tables are kept at hand (MapPieces.cacheChunk): 256 (a city of billions keeps about 250: its 4 MB of tables in chunks of 16 KB). */
    static final int CHUNK_CACHE = 256;

    /** Tiles a side of a chunk of the pieces' tables (CL5): 2^6 = 64, a table of 4,096 per chunk, and a district (8 tiles) is never split by one. */
    static final int PIECE_CHUNK_SHIFT = 6;

    private static final long PIECE_CHUNK_MASK = (1L << PIECE_CHUNK_SHIFT) - 1;

    /** Where in a tile its four samples lie (CL5; IslandProbe's tile rule): the first 8 plots in and each of the others 16 further, the centres of its four quarters. */
    static final int PIECE_SAMPLE_AT = 8, PIECE_SAMPLE_EVERY = 16;

    /** How many tiles from the founding site's tile the home piece is looked for, ring by ring, when its own tile is not land (CL5). */
    static final int PIECE_HOME_REACH = 8;

    /**
     * How many tiles round a sea terminal's box the piece it stands on is sought, ring by ring (RI1; ET5's "a linked island's hub at its port"): 2 - the
     * box is blocked from the pieces with its clear verge and quay, so the nearest labelled land lies just past them.
     */
    static final int PIECE_PORT_REACH = 2;

    /**
     * The city's ground in pieces (CL5): what CityRuns.layTo() is handed so that a net is laid on every piece of ground the city builds on.
     * RI1 (ET5's "a linked island's hub at its port"): a piece that holds a berthed sea terminal's shore has that terminal for its anchor() - where its
     * nets start from - and its hub() is the highway line crossing nearest it; the home piece, and a piece with no terminal, start from the founding
     * site. A net already opened keeps its hub (CityRuns saves them): only a piece opened from now on starts at its port.
     */
    final class MapPieces implements CityRuns.Pieces {
        private final Map<Long, byte[]> terrain = new HashMap<>();
        private final Map<Long, int[]> labels = new HashMap<>();
        private final HashSet<Long> blocked = new HashSet<>();
        private World world;
        private int[] lastChunk;
        private long lastKey = Long.MIN_VALUE;
        /**
         * The chunks looked up lately, by a hash of their column and row (GT1): pieceOf() is asked of every net's hub a few times a month, and the one chunk
         * remembered above holds for a run of neighbours only, so nearly every ask went to `labels`, whose keys (row << 32 | column) hash alike down a
         * diagonal and had grown trees in their bins.
         */
        private final long[] cacheKey = new long[CHUNK_CACHE];
        private final int[][] cacheChunk = new int[CHUNK_CACHE][];
        private int[] parent = new int[64], size = new int[64];
        private long[] first = new long[64];
        private int nLabels;

        private boolean built;
        private long builtVer;
        private CityLand seenLand;
        private CityShore seenShore;
        private long seenShoreVer, seenCentre;
        private int seenPurchases;
        /** The picture's stamp the labels were read under (ET5; 0 for none): a purchase adds ground the labels can be extended by only under the same linked set, else they are read from the start. */
        private long seenLinks;

        private int count;
        private int[] pieceOfLabel = new int[0];
        private long[] tilesOf = new long[0];
        private long[][] hubs = new long[0][];
        private boolean[] hubDone = new boolean[0];
        /** (RI1) Each piece's port anchor {x, y}, the middle of the box of the first berthed terminal on its shore (null for none: the home piece's, any piece's with no port), worked out at the first ask after the pieces were. */
        private long[][] anchors = new long[0][];
        private boolean anchorsDone;
        private long buildId;

        private long weighedBuild = Long.MIN_VALUE;
        private long[] weights = new long[0];
        private boolean weightsValid;
        private int[] undrawn, undrawnCells;

        /** How many times the whole ground was read (the first time, a restatement, a work on the shore), how many times only a purchase's was, and the last of either in ms: what a harness times. */
        int floods, updates;
        double lastMs;

        /** A month's runs are about to ask: the weights are worked out again at the first ask. */
        void begin() {
            weightsValid = false;
        }

        @Override public int count() {
            ensure();
            return count;
        }

        @Override public int pieceOf(long x, long y) {
            ensure();
            if (x < 0 || y < 0) return -1;
            int l = labAt(x >> 5, y >> 5);
            return l < 0 ? -1 : pieceOfLabel[l];
        }

        @Override public long weight(int p) {
            ensure();
            if (p < 0 || p >= count) return 0;
            if (!weightsValid) weigh();
            return weights[p];
        }

        /**
         * Piece p's hub: the highway line crossing on its dry ground nearest its anchor - since RI1 (ET5's "a linked island's hub at its port") the
         * piece's port when it has one, else the founding site (the home piece, and an island no terminal of the city stands on).
         */
        @Override public long[] hub(int p) {
            ensure();
            if (p < 0 || p >= count) return null;
            if (!hubDone[p]) {
                hubs[p] = findHub(p);
                hubDone[p] = true;
            }
            return hubs[p];
        }

        /**
         * (RI1) Where piece p's nets start from - ET5's "a linked island's hub at its port": the middle of the box of the first berthed sea terminal
         * (the oldest) on the piece's shore; the piece's hub() where it has none, and always for the home piece, which starts at the founding site.
         */
        @Override public long[] anchor(int p) {
            long[] a = portOf(p);
            return a != null ? a : hub(p);
        }

        /** The port anchor of piece p, null where it has none. */
        private long[] portOf(int p) {
            ensure();
            if (p < 1 || p >= count) return null;
            if (!anchorsDone) {
                anchorsDone = true;
                for (CityShore.Work w : shore.works()) {
                    if (!w.berthed()) continue;
                    int q = pieceOfWork(w);
                    if (q >= 1 && anchors[q] == null) anchors[q] = new long[] { w.x0() + w.w() / 2, w.y0() + w.h() / 2 };
                }
            }
            return anchors[p];
        }

        /**
         * The piece a work on the shore stands on: the piece of the nearest labelled land tile to its box, sought in rings of tiles round it out to
         * PIECE_PORT_REACH (the ring, then the northern, then the western); -1 where there is none. Its own tiles are blocked from the pieces
         * (indexShore()), so it takes its neighbour's.
         */
        private int pieceOfWork(CityShore.Work w) {
            long bx0 = Math.floorDiv(w.x0(), World.TILE), by0 = Math.floorDiv(w.y0(), World.TILE);
            long bx1 = Math.floorDiv(w.x0() + w.w() - 1, World.TILE), by1 = Math.floorDiv(w.y0() + w.h() - 1, World.TILE);
            for (int r = 0; r <= PIECE_PORT_REACH; r++) {
                for (long ty = by0 - r; ty <= by1 + r; ty++) {
                    for (long tx = bx0 - r; tx <= bx1 + r; tx++) {
                        if (r > 0 && tx > bx0 - r && tx < bx1 + r && ty > by0 - r && ty < by1 + r) continue;
                        int l = labAt(tx, ty);
                        if (l >= 0) return pieceOfLabel[l];
                    }
                }
            }
            return -1;
        }

        /** The land tiles piece p holds. */
        long tiles(int p) {
            ensure();
            return p >= 0 && p < count ? tilesOf[p] : 0;
        }

        /** The land tiles of every piece. */
        long landTiles() {
            ensure();
            long n = 0;
            for (long t : tilesOf) n += t;
            return n;
        }

        // ----- keeping it against the ground -----

        private void ensure() {
            long ver = runGround.version();
            if (built && ver == builtVer) return;
            long t0 = System.nanoTime();
            world = World.of(worldKey);
            List<CityLand.Purchase> bought = land.purchases();
            long centre = land.centreStamp();
            // A purchase only adds owned ground; anything else that moves the ground (the land drawn again, another land or shore, a work laid
            // or taken) is read from the start.
            // ET5 (F16): ...nor does a purchase only add ground when the linked set moved - a landmass linked unmasks plots no scan of a new rectangle reaches - so a moved stamp floods from the start (seenLinks).
            boolean more = built && seenLand == land && seenShore == shore && seenShoreVer == shore.version() && seenCentre == centre && bought.size() >= seenPurchases
                    && seenLinks == linksStamp();
            if (more) {
                for (int k = seenPurchases; k < bought.size(); k++) {
                    LandParcel o = bought.get(k).offer();
                    if (o.getX1() <= o.getX0() || o.getY1() <= o.getY0()) continue;
                    scan(Math.floorDiv(o.getX0(), World.TILE), Math.floorDiv(o.getY0(), World.TILE),
                            Math.floorDiv(o.getX1() - 1, World.TILE), Math.floorDiv(o.getY1() - 1, World.TILE));
                }
                updates++;
            } else {
                labels.clear();
                lastChunk = null;
                lastKey = Long.MIN_VALUE;
                Arrays.fill(cacheChunk, null);
                nLabels = 0;
                indexShore();
                long[] box = runGround.box();
                scan(Math.floorDiv(box[0], World.TILE), Math.floorDiv(box[1], World.TILE), Math.floorDiv(box[2], World.TILE), Math.floorDiv(box[3], World.TILE));
                floods++;
            }
            finish();
            seenLand = land;
            seenShore = shore;
            seenShoreVer = shore.version();
            seenCentre = centre;
            seenPurchases = bought.size();
            seenLinks = linksStamp();
            builtVer = ver;
            built = true;
            buildId++;
            lastMs = (System.nanoTime() - t0) / 1e6;
        }

        /** The tiles a work on the shore may block a sample of: its box and clear verge and its quay, tile by tile (a few; blocks() is asked of a sample in none of them never). */
        private void indexShore() {
            blocked.clear();
            for (CityShore.Work w : shore.works()) {
                long x0 = w.x0() - CityShore.CLEAR, y0 = w.y0() - CityShore.CLEAR, x1 = w.x0() + w.w() + CityShore.CLEAR, y1 = w.y0() + w.h() + CityShore.CLEAR;
                if (w.quay() > 0) {
                    long[] s = w.shorePlot(), e = w.quayPlot(w.quay());
                    x0 = Math.min(x0, Math.min(s[0], e[0]) - 1);
                    y0 = Math.min(y0, Math.min(s[1], e[1]) - 1);
                    x1 = Math.max(x1, Math.max(s[0], e[0]) + 1);
                    y1 = Math.max(y1, Math.max(s[1], e[1]) + 1);
                }
                for (long ty = Math.floorDiv(y0, World.TILE); ty <= Math.floorDiv(y1, World.TILE); ty++) {
                    for (long tx = Math.floorDiv(x0, World.TILE); tx <= Math.floorDiv(x1, World.TILE); tx++) blocked.add((ty << 32) | (tx & 0xffffffffL));
                }
            }
        }

        // ----- reading land tiles and joining them -----

        /** Reads the tiles tx0..tx1 by ty0..ty1 (inclusive) that are not yet land, a district's block of them at a time so ground the city owns none of is passed over whole. */
        private void scan(long tx0, long ty0, long tx1, long ty1) {
            LandGrid g = land.grid();
            tx0 = Math.max(0, tx0);
            ty0 = Math.max(0, ty0);
            for (long by = ty0 >> 3; by <= ty1 >> 3; by++) {
                for (long bx = tx0 >> 3; bx <= tx1 >> 3; bx++) {
                    int c8 = g.cover(8, bx, by);
                    if (c8 == LandGrid.NONE) continue;
                    long ya = Math.max(ty0, by << 3), yb = Math.min(ty1, (by << 3) + 7), xa = Math.max(tx0, bx << 3), xb = Math.min(tx1, (bx << 3) + 7);
                    for (long ty = ya; ty <= yb; ty++) {
                        for (long tx = xa; tx <= xb; tx++) {
                            if (labAt(tx, ty) >= 0 || !isLand(g, tx, ty, c8)) continue;
                            join(tx, ty);
                        }
                    }
                }
            }
        }

        /** Whether tile (tx, ty) is land: one of its four samples owned, dry (the terrain's verdict, kept) and not blocked by a work on the shore. `c8` is the cover of its district's block, ALL when the whole block is owned. */
        private boolean isLand(LandGrid g, long tx, long ty, int c8) {
            int c = c8 == LandGrid.ALL ? LandGrid.ALL : g.cover(5, tx, ty);
            if (c == LandGrid.NONE) return false;
            boolean mayBlock = !blocked.isEmpty() && blocked.contains((ty << 32) | (tx & 0xffffffffL));
            // ET5 (F4): a sample on ground the island rule masks (a landmass no port links) is not land, however it is owned - tested here and not in terrainChunk()'s kept bits, for the linked set moves and the terrain's verdict does not.
            // CL5's table (THE ISLAND RULE ON THE MAP): this is where cases D, E and H (water between two landmasses, deep or wide), I (a dry neck the layer splits - each plot has its own cell's id) and J (an island holding only its port) are answered: the unlinked side's samples are not land, so no piece holds it and no net or weight follows; A, B, C and F (one landmass, or two linked) are as CL5 has them.
            byte[] t = null;
            int ti = (int) (((ty & PIECE_CHUNK_MASK) << PIECE_CHUNK_SHIFT) | (tx & PIECE_CHUNK_MASK));
            for (int s = 0; s < 4; s++) {
                long x = (tx << 5) + PIECE_SAMPLE_AT + PIECE_SAMPLE_EVERY * (s & 1), y = (ty << 5) + PIECE_SAMPLE_AT + PIECE_SAMPLE_EVERY * (s >> 1);
                if (c != LandGrid.ALL && g.owner(x, y) < 0) continue;
                if (mayBlock && shore.blocks(x, y)) continue;
                if (t == null) t = terrainChunk(tx, ty);
                int b = t[ti], bit = 1 << s;
                if ((b & (bit << 4)) == 0) {
                    b |= (bit << 4) | (World.dry(world.sampleTerrain(x, y)) ? bit : 0);
                    t[ti] = (byte) b;
                }
                if ((b & bit) != 0 && !mask.masksDryPlot(world, x, y)) return true;
            }
            return false;
        }

        /** A chunk of the kept terrain verdicts: per tile a byte, the four samples' dryness in its low bits and, in its high bits, which of them have been read. */
        private byte[] terrainChunk(long tx, long ty) {
            long key = ((ty >> PIECE_CHUNK_SHIFT) << 32) | ((tx >> PIECE_CHUNK_SHIFT) & 0xffffffffL);
            byte[] c = terrain.get(key);
            if (c == null) {
                c = new byte[1 << (2 * PIECE_CHUNK_SHIFT)];
                terrain.put(key, c);
            }
            return c;
        }

        /** The label of tile (tx, ty), -1 where it is not land. */
        private int labAt(long tx, long ty) {
            if (tx < 0 || ty < 0) return -1;
            long key = ((ty >> PIECE_CHUNK_SHIFT) << 32) | ((tx >> PIECE_CHUNK_SHIFT) & 0xffffffffL);
            int[] c;
            if (key == lastKey) c = lastChunk;
            else {
                int slot = (((int) key * 73856093) ^ ((int) (key >>> 32) * 19349663)) & (CHUNK_CACHE - 1);
                c = cacheChunk[slot];
                if (c == null || cacheKey[slot] != key) {
                    c = labels.get(key);
                    if (c == null) return -1;
                    cacheKey[slot] = key;
                    cacheChunk[slot] = c;
                }
                lastKey = key;
                lastChunk = c;
            }
            return c[(int) (((ty & PIECE_CHUNK_MASK) << PIECE_CHUNK_SHIFT) | (tx & PIECE_CHUNK_MASK))];
        }

        private void setLab(long tx, long ty, int l) {
            long key = ((ty >> PIECE_CHUNK_SHIFT) << 32) | ((tx >> PIECE_CHUNK_SHIFT) & 0xffffffffL);
            int[] c = labels.get(key);
            if (c == null) {
                c = new int[1 << (2 * PIECE_CHUNK_SHIFT)];
                Arrays.fill(c, -1);
                labels.put(key, c);
            }
            lastKey = key;
            lastChunk = c;
            c[(int) (((ty & PIECE_CHUNK_MASK) << PIECE_CHUNK_SHIFT) | (tx & PIECE_CHUNK_MASK))] = l;
        }

        private int find(int l) {
            while (parent[l] != l) {
                parent[l] = parent[parent[l]];
                l = parent[l];
            }
            return l;
        }

        /** A land tile joins the pieces round it: the labels of its eight neighbours that are land, merged into one (the smaller joined to the larger), or a new label when it has none. */
        private void join(long tx, long ty) {
            int r = -1;
            for (int dj = -1; dj <= 1; dj++) {
                for (int di = -1; di <= 1; di++) {
                    if (di == 0 && dj == 0) continue;
                    int l = labAt(tx + di, ty + dj);
                    if (l < 0) continue;
                    int root = find(l);
                    if (r < 0) r = root;
                    else if (root != r) {
                        int big = size[r] >= size[root] ? r : root, small = big == r ? root : r;
                        parent[small] = big;
                        size[big] += size[small];
                        first[big] = Math.min(first[big], first[small]);
                        r = big;
                    }
                }
            }
            long key = (ty << 32) | tx;
            if (r < 0) {
                if (nLabels == parent.length) {
                    parent = Arrays.copyOf(parent, nLabels * 2);
                    size = Arrays.copyOf(size, nLabels * 2);
                    first = Arrays.copyOf(first, nLabels * 2);
                }
                r = nLabels++;
                parent[r] = r;
                size[r] = 0;
                first[r] = key;
            }
            size[r]++;
            first[r] = Math.min(first[r], key);
            setLab(tx, ty, r);
        }

        // ----- the pieces: their indices -----

        /** The pieces from the labels: the home piece 0, the others by their first tile (row by row); every label's piece. */
        private void finish() {
            int[] root = new int[nLabels];
            for (int l = 0; l < nLabels; l++) root[l] = find(l);
            long stx = Math.floorDiv(siteX, World.TILE), sty = Math.floorDiv(siteY, World.TILE);
            int home = -1;
            for (int r = 0; r <= PIECE_HOME_REACH && home < 0; r++) {
                for (int dj = -r; dj <= r && home < 0; dj++) {
                    for (int di = -r; di <= r && home < 0; di++) {
                        if (Math.max(Math.abs(di), Math.abs(dj)) != r) continue;
                        int l = labAt(stx + di, sty + dj);
                        if (l >= 0) home = root[l];
                    }
                }
            }
            int others = 0;
            for (int l = 0; l < nLabels; l++) if (root[l] == l && l != home) others++;
            long[] firsts = new long[others];
            int k = 0;
            for (int l = 0; l < nLabels; l++) if (root[l] == l && l != home) firsts[k++] = first[l];
            Arrays.sort(firsts);
            count = 1 + others;
            pieceOfLabel = new int[nLabels];
            tilesOf = new long[count];
            for (int l = 0; l < nLabels; l++) {
                int p = root[l] == home ? 0 : 1 + Arrays.binarySearch(firsts, first[root[l]]);
                pieceOfLabel[l] = p;
                if (root[l] == l) tilesOf[p] += size[l];
            }
            hubs = new long[count][];
            hubDone = new boolean[count];
            anchors = new long[count][];
            anchorsDone = false;
            nearestKey = null;
            refTx = refTy = null;
            weights = new long[count];
            weightsValid = false;
        }

        // ----- a piece's hub -----

        /**
         * The first tile of piece p, nearest the piece's reference tile (ties: the northern, then the western), whose highway line crossing is owned dry
         * ground by the runs' own ground; null when none is. The reference tile is the founding site's, except (RI1; ET5's "a linked island's hub at its
         * port") for a piece with a berthed terminal on its shore, whose is the terminal's (portOf()). Every piece's nearest tile is found in one pass
         * over the land (the first ask after the ground moves); only when a piece's nearest tile has a wet crossing are its tiles sorted.
         */
        private long[] findHub(int p) {
            if (tilesOf[p] <= 0 || tilesOf[p] > Integer.MAX_VALUE) return null;
            if (nearestKey == null) {
                // RI1: each piece's reference tile - its port's, else the founding site's.
                refTx = new long[count];
                refTy = new long[count];
                for (int q = 0; q < count; q++) {
                    long[] a = portOf(q);
                    refTx[q] = Math.floorDiv(a != null ? a[0] : siteX, World.TILE);
                    refTy[q] = Math.floorDiv(a != null ? a[1] : siteY, World.TILE);
                }
                nearestKey = new long[count];
                Arrays.fill(nearestKey, Long.MAX_VALUE);
                eachTile(-1, (k, q) -> { if (k < nearestKey[q]) nearestKey[q] = k; });
            }
            long[] h = hubAt(nearestKey[p]);
            if (h != null) return h;
            long[] keys = new long[(int) tilesOf[p]];
            int[] n = { 0 };
            eachTile(p, (k, q) -> { if (n[0] < keys.length) keys[n[0]++] = k; });
            Arrays.sort(keys, 0, n[0]);
            for (int i = 0; i < n[0]; i++) {
                h = hubAt(keys[i]);
                if (h != null) return h;
            }
            return null;
        }

        /** Each piece's nearest tile's key, once found: nearest its reference tile first, then the northern, then the western; Long.MAX_VALUE for a piece with no tile. */
        private long[] nearestKey;
        /** Each piece's reference tile (RI1), found with nearestKey: its port's tile, else the founding site's. */
        private long[] refTx, refTy;

        private interface TileSink { void at(long key, int piece); }

        /** Gives the sink each land tile's hub key (squared distance from its piece's reference tile << 30 | row << 15 | column: tile coordinates are under 2^15, the world being 23,552 tiles a side, the squared distance under 2^31) and piece; of piece `only`'s tiles alone unless it is -1. */
        private void eachTile(int only, TileSink sink) {
            for (Map.Entry<Long, int[]> e : labels.entrySet()) {
                long cx = e.getKey() & 0xffffffffL, cy = e.getKey() >>> 32;
                int[] c = e.getValue();
                for (int i = 0; i < c.length; i++) {
                    if (c[i] < 0) continue;
                    int q = pieceOfLabel[c[i]];
                    if (only >= 0 && q != only) continue;
                    long tx = (cx << PIECE_CHUNK_SHIFT) | (i & PIECE_CHUNK_MASK), ty = (cy << PIECE_CHUNK_SHIFT) | (i >> PIECE_CHUNK_SHIFT);
                    long dx = tx - refTx[q], dy = ty - refTy[q];
                    sink.at(((dx * dx + dy * dy) << 30) | (ty << 15) | tx, q);
                }
            }
        }

        /** The highway line crossing of the tile a hub key names if it is owned dry ground by the runs' own ground, else null. */
        private long[] hubAt(long key) {
            long tx = key & 0x7fff, ty = (key >> 15) & 0x7fff;
            long x = tx * World.TILE + CityRuns.HIGHWAY_AT, y = ty * World.TILE + CityRuns.HIGHWAY_AT;
            int c = runGround.at(x, y, -1);
            return c >= 0 && CityRuns.dry(c) ? new long[] { x, y } : null;
        }

        // ----- the weights -----

        /** Each piece's built ground this month: the plots its districts' buildings stand on, each district whole to the piece holding most of its 8 x 8 tiles' land. */
        private void weigh() {
            // Kept from month to month (a city of billions has 29,000 districts, and weighing every one cost MapCheck 5's month 1.5 ms): a
            // district is weighed again only when its counts moved (District.version) or the pieces were worked out again (buildId).
            // GT1: even the look at each district's version, to find the few that moved, was a seventh of the month at 10 billion people:
            // the districts whose version moved since the last weighing are queued as they move (CityMap.moved()), and only those are read -
            // all of them when the pieces were worked out again.
            boolean every = weighedBuild != buildId;
            if (every) {
                Arrays.fill(weights, 0);
                weighedBuild = buildId;
                for (District d : districts) weighOne(d);
            } else {
                for (int i = 0; i < weighQueue.size(); i++) weighOne(weighQueue.get(i));
            }
            for (int i = 0; i < weighQueue.size(); i++) weighQueue.get(i).weighQueued = false;
            weighQueue.clear();
            weightsValid = true;
        }

        /** District d weighed again if its counts moved or the pieces did. */
        private void weighOne(District d) {
            if (d.weighedBuild == buildId && d.weighedAt == d.version) return;
            if (d.weighedBuild != buildId) {
                d.weighedBuild = buildId;
                d.weighedPiece = pieceOfDistrict(d);
                d.weighedCells = 0;
            }
            long built = Math.max(0, builtCells(d));
            if (d.weighedPiece >= 0 && d.weighedPiece < weights.length) weights[d.weighedPiece] += built - d.weighedCells;
            d.weighedCells = built;
            d.weighedAt = d.version;
        }

        /** The plots a district's buildings stand on: its used cells less those of its roads, highways, track and works at sea (the types a district does not draw on its ground). */
        long builtCells(District d) {
            if (undrawn == null) {
                int n = 0;
                int[] u = new int[types.length];
                for (int t = 0; t < types.length; t++) if (types[t] != null && !types[t].drawn()) u[n++] = t;
                undrawn = Arrays.copyOf(u, n);
                undrawnCells = new int[n];
                for (int i = 0; i < n; i++) undrawnCells[i] = BuildingVisual.cells(types[undrawn[i]]);
            }
            long u = d.usedCells;
            for (int i = 0; i < undrawn.length; i++) u -= d.counts[undrawn[i]] * (long) undrawnCells[i];
            return u;
        }

        /** The piece holding most of the land tiles of a district's 8 x 8 (ties: the lower index), -1 for none. */
        int pieceOfDistrict(District d) {
            int side = DISTRICT / World.TILE;
            long tx0 = (baseDX + d.dx) * side, ty0 = (baseDY + d.dy) * side;
            int[] ps = new int[side * side], ns = new int[side * side];
            int m = 0;
            for (int j = 0; j < side; j++) {
                for (int i = 0; i < side; i++) {
                    int l = labAt(tx0 + i, ty0 + j);
                    if (l < 0) continue;
                    int p = pieceOfLabel[l], k = 0;
                    while (k < m && ps[k] != p) k++;
                    if (k == m) ps[m++] = p;
                    ns[k]++;
                }
            }
            int best = -1, bestN = 0;
            for (int k = 0; k < m; k++) if (ns[k] > bestN || (ns[k] == bestN && ps[k] < best)) { best = ps[k]; bestN = ns[k]; }
            return best;
        }
    }

    private final MapPieces pieces = new MapPieces();

    /** The city's ground in pieces (CL5): what the runs are laid on. */
    MapPieces pieces() { return pieces; }

    /** The founding site, {x, y} in plots. */
    long[] site() { return new long[] { siteX, siteY }; }

    /** Whether the counts have any Freight Line, whose track makes the main line double. */
    private boolean hasFreightLine(long[] counts) {
        for (int t = 0; t < types.length && t < counts.length; t++) {
            if (counts[t] > 0 && BuildingVisual.freightLine(types[t])) return true;
        }
        return false;
    }

    /** Up to this many districts the map weighs its mined sites each month for the railway's sidings and further yards: 1,000 (Jerus's city has 93). A city of billions has 14,000 districts and 200,000 mined sites, and its month's change must take 5 ms (MapCheck): past it the railway has its main line and its yards by the nearest-mine rule alone, as before FR7 slice 3 (CityRuns THE RAILWAY'S WAYS). */
    public static final int WAYS_WORKS_DISTRICTS = 1000;

    /**
     * Lays the runs to the model's counts (CityRuns.layTo()): its Elevated
     * Highways' plots, its track's, its Rail Terminals and Rail Depots as
     * yards, each asked for its type's footprint (FR7 slice 3: Terminals first, then Depots,
     * so a depot added never moves a terminal's yard) and laid as long as a unit
     * train along its line where the ground allows (FX5 Y1, CityRuns.YARD_LONG), its Rail Spurs as
     * sidings into the bulk mined sites - the highways from the founding
     * site, and (CL5) from the hub of every other piece of the city's ground
     * the water parts that holds buildings (MapPieces, which the runs are
     * handed), the railway from the city's mine nearest it (the founding site
     * with none). True, and the map's changes bumped, when they moved.
     */
    boolean layRuns(long[] model) {
        // ET6: the long bridges handed (bridgePicture()), laid whole before the nets grow, inside the month's journal; none, and this is a comparison of two zeros.
        boolean bridged = applyBridges();
        long highway = 0, track = 0, spurTrackNow = 0;
        int spurs = 0;
        for (int t = 0; t < types.length && t < model.length; t++) {
            if (types[t] == null || model[t] <= 0) continue;
            if (types[t].road() == BuildingVisual.HIGHWAY) highway += model[t] * BuildingVisual.cells(types[t]);
            else if (types[t].track()) {
                track += model[t] * BuildingVisual.cells(types[t]);
                if (types[t].siding()) {
                    spurs += (int) Math.min(Integer.MAX_VALUE - spurs, model[t]);
                    spurTrackNow += model[t] * BuildingVisual.cells(types[t]);
                }
            }
        }
        spurCount = spurs;
        spurTrack = spurTrackNow;
        int[] seq = yardSequenceOf(model);
        List<int[]> yardSizes = new java.util.AbstractList<>() {
            @Override public int[] get(int i) { return footprintOf(seq[i]); }
            @Override public int size() { return seq.length; }
        };
        int yards = seq.length;
        // The mined sites, each month while the city is small enough to weigh them for the railway's sidings and further yards;
        // past WAYS_WORKS_DISTRICTS only as before FR7, when the railway starts or its yards change.
        boolean ways = districts.size() <= WAYS_WORKS_DISTRICTS;
        boolean needMines = (track > 0 || yards > 0 || !runs.yards().isEmpty()) && (ways || !runs.rail().started || yards != runs.yards().size());
        List<long[]> mines, works = new ArrayList<>();
        if (needMines && ways) {
            refreshMines();
            mines = minesKept;
            works = worksKept;
        } else {
            mines = needMines ? minedSites() : new ArrayList<>();
        }
        long rx = siteX, ry = siteY;
        double best = Double.MAX_VALUE;
        for (long[] s : mines) {
            double cx = (s[0] + s[2] + 1) / 2.0, cy = (s[1] + s[3] + 1) / 2.0, d = (cx - siteX) * (cx - siteX) + (cy - siteY) * (cy - siteY);
            if (d < best) { best = d; rx = (long) Math.floor(cx); ry = (long) Math.floor(cy); }
        }
        if (runs.gateway() == CityRuns.GATEWAY_UNKNOWN && (highway > 0 || track > 0 || yards > 0)) {
            // Found from the founding site alone (a radius of none: the land must run GATEWAY_M from the site), so a map drawn
            // canonically at the city's size today finds the gateway the month-by-month map found at its first highway, track or yard.
            Gateways.Gateway g = Gateways.of(World.of(worldKey), siteX, siteY, 0);
            runs.setGateway(g == null ? CityRuns.NO_GATEWAY : g.bearing());
        }
        runs.setDoubleMain(hasFreightLine(model));
        // CL5: the city's ground in pieces, worked out again only when the ground has moved (MapPieces), and asked only when the highways have plots to lay.
        pieces.begin();
        runs.setMonth(month);   // MF1: what an idle yard's time is counted from
        runs.setQuayEnds(QuayRail.ends(shore));   // HB2: the harbour's quay lines, each to have a spur
        boolean moved = runs.layTo(highway, track, yardSizes, spurs, runGround, siteX, siteY, rx, ry, mines, works, pieces) | bridged;
        if (moved) {
            changes++;
            yardShare = null;
        }
        return moved;
    }

    /**
     * The type of each yard the model has, in the order the runs lay them
     * (FR7 slice 3): every Rail Terminal (by type index), then every Rail
     * Depot - each yard is asked for its type's footprint (laid YARD_LONG along its line where the ground
     * allows, FX5 Y1) and the painter draws it as that type. `counts` are the model's.
     */
    private int[] yardSequence(long[] counts) {
        long total = 0;
        for (int t = 0; t < types.length && t < counts.length; t++) if (types[t] != null && types[t].terminal()) total += Math.max(0, counts[t]);
        int[] seq = new int[(int) Math.min(Integer.MAX_VALUE - 8, total)];
        int at = 0;
        for (int pass = 0; pass < 2; pass++) {
            for (int t = 0; t < types.length && t < counts.length; t++) {
                if (types[t] == null || !types[t].terminal() || BuildingVisual.depot(types[t]) != (pass == 1)) continue;
                for (long k = 0; k < counts[t] && at < seq.length; k++) seq[at++] = t;
            }
        }
        return seq;
    }

    /** yardSequence() of a set of counts, the last kept against the terminal types' counts in it (a month and a tile ask for it again and again; a city of billions has thousands of yards). */
    private int[] yardSeqCache;
    private long yardSeqKey = Long.MIN_VALUE;

    private int[] yardSequenceOf(long[] counts) {
        long key = 0x59415244L;
        for (int t = 0; t < types.length; t++) if (types[t] != null && types[t].terminal()) key = World.mix(key ^ (t < counts.length ? counts[t] : 0) ^ ((long) t << 40));
        if (yardSeqCache == null || key != yardSeqKey) {
            yardSeqCache = yardSequence(counts);
            yardSeqKey = key;
        }
        return yardSeqCache;
    }

    private int[] haveSequence() {
        return yardSequenceOf(have);
    }

    /** A type's footprint, {across, down} in whole plots (BuildingVisual.footprint()), kept: the size a yard is asked for, every yard every month (FX5 Y1: laid so long along its line as the ground allows, CityRuns.YARD_LONG, it keeps this size as its ask). */
    private int[] footprintOf(int t) {
        if (footprints == null || footprints.length != types.length) footprints = new int[types.length][];
        if (footprints[t] == null) footprints[t] = BuildingVisual.footprint(types[t]);
        return footprints[t];
    }

    private int[][] footprints;

    /**
     * The type index of the runs' yard i: the model's sequence (yardSequence() of the map's counts); past it (MF1) the terminal type whose
     * footprint the yard was laid for, where the yard stands idle (CityRuns.yardIdleSince()), else the first terminal type; -1 with no terminal type.
     */
    int yardTypeOf(int i) {
        int[] seq = haveSequence();
        if (i >= 0 && i < seq.length) return seq[i];
        if (i >= seq.length && i < runs.yards().size()) {
            int[] asked = runs.yardAsked(i);
            for (int t : terminalTypes()) if (Arrays.equals(footprintOf(t), asked)) return t;
        }
        return seq.length > 0 ? seq[0] : firstTerminal();
    }

    /** The first Rail Terminal type's index, or -1. */
    private int firstTerminal() {
        for (int t = 0; t < types.length; t++) if (types[t] != null && types[t].terminal()) return t;
        return -1;
    }

    /** The city's mines and wells standing on their sites, each {x0, y0, x1, y1} inclusive: where the railway starts and its yards are drawn near. */
    List<long[]> minedSites() {
        List<long[]> all = new ArrayList<>();
        scanMinedSites(all, null);
        return all;
    }

    /** ...and (FR7 slice 3) of those, the BULK works' (BuildingVisual.Type.bulk(): a mine, a quarry - not a well): the works a siding is laid into and a further yard stands beside. */
    List<long[]> bulkSites() {
        List<long[]> bulk = new ArrayList<>();
        scanMinedSites(null, bulk);
        return bulk;
    }

    /** The mined sites into `all` and the bulk works' among them into `bulk` (either null to leave out): one pass over the districts' site lists. */
    private void scanMinedSites(List<long[]> all, List<long[]> bulk) {
        sitedNow();
        for (District d : districts) {
            boolean any = false;
            for (int[] rs : d.siteRuns) any |= rs != null;
            if (!any) continue;
            for (DrawnSite s : siteList(d.dx, d.dy)) {
                if (s.mine() < 0) continue;
                long[] box = { s.x0(), s.y0(), s.x1(), s.y1() };
                if (all != null) all.add(box);
                if (bulk != null && types[s.mine()] != null && types[s.mine()].bulk()) bulk.add(box);
            }
        }
    }

    /**
     * layRuns()'s mined sites and bulk works, kept against a digest of the
     * districts' mines (their site runs): a city of billions has some two
     * hundred thousand sites, and walking every district's site list costs
     * seconds the month's runs must not pay for the same sites twice.
     */
    private List<long[]> minesKept, worksKept;
    private long minesKey = Long.MIN_VALUE;

    private void refreshMines() {
        sitedNow();
        long key = World.mix(0x4D494E45L ^ districts.size());
        for (District d : districts) {
            for (int[] rs : d.siteRuns) if (rs != null) key = World.mix(key ^ Arrays.hashCode(rs) ^ d.key * 31);
        }
        if (minesKept != null && key == minesKey) return;
        minesKept = new ArrayList<>();
        worksKept = new ArrayList<>();
        scanMinedSites(minesKept, worksKept);
        minesKey = key;
    }

    /**
     * Each district's Rail Terminals and Depots the runs draw as yards, by its index and then the terminal type's place among the terminal types (terminalTypes()), so the rest are
     * their plans' (kept against the runs' version). MF2, 2026-11-08: each yard is dealt to the district whose frame holds its ground (yardFrame()) when that district counts a
     * building of the yard's type not yet dealt a yard; the yards left over, to the districts holding that type in the map's order.
     * WHY: until MF2 every yard went to the first district in the map's order that counted the type, so when a Rail Depot arrived in a district earlier in that order the one
     * yard's share jumped to it: the district that stood the yard on its ground drew its own depot as a box at its dated place in the log, the boxes after it moved (WN3-M(a),
     * Historical's city at m3995: district (-2,-3), 10 boxes), and the new depot vanished into a yard that stands in another district's frame (MapCheck 20).
     */
    private Map<District, int[]> yardShare;
    private long yardShareAt = Long.MIN_VALUE, yardShareRuns = Long.MIN_VALUE;

    /** The terminal types' indices (BuildingVisual.Type.terminal()), in type order; worked out once (the types are the map's for life). */
    private int[] terminalTypes() {
        if (terminalTypesKept != null) return terminalTypesKept;
        int n = 0;
        for (BuildingVisual.Type t : types) if (t != null && t.terminal()) n++;
        int[] out = new int[n];
        n = 0;
        for (int t = 0; t < types.length; t++) if (types[t] != null && types[t].terminal()) out[n++] = t;
        terminalTypesKept = out;
        return out;
    }

    private int[] terminalTypesKept;

    /** The district whose frame holds more of a yard's plots than any other frame does (workIn(): the plan the yard's ground is given to), or null where the map has none there. */
    private District yardFrame(long[] yard) {
        long fx = frameHolding(yard[0], yard[2]), fy = frameHolding(yard[1], yard[3]);
        if (fx == Long.MIN_VALUE || fy == Long.MIN_VALUE) return null;
        return districtAt(key((int) (fx / DISTRICT - baseDX), (int) (fy / DISTRICT - baseDY)));
    }

    /** How many of district d's buildings of terminal type t are the runs' yards. */
    int yardsOf(District d, int t) {
        long at = changes;
        int[] tt = terminalTypes();
        if (yardShare == null || yardShareAt != at || yardShareRuns != runs.version()) {
            yardShare = new HashMap<>();
            yardShareAt = at;
            yardShareRuns = runs.version();
            // The runs' yards of each type, from the sequence: the first of them laid (those the ground had no place for are the last).
            int[] seq = haveSequence();
            List<long[]> laidYards = runs.yards();
            int laid = laidYards.size();
            int[] left = new int[tt.length];
            for (int i = 0; i < seq.length && i < laid; i++) {
                for (int k = 0; k < tt.length; k++) {
                    if (tt[k] != seq[i]) continue;
                    // (MF2) A yard is the district's whose frame holds its ground, where that district counts a building of its type with no yard yet.
                    District f = yardFrame(laidYards.get(i));
                    int n = f == null || tt[k] >= f.counts.length ? 0 : f.counts[tt[k]];
                    int[] share = f == null ? null : yardShare.get(f);
                    if (f != null && (share == null ? 0 : share[k]) < n) {
                        if (share == null) { share = new int[tt.length]; yardShare.put(f, share); }
                        share[k]++;
                    } else left[k]++;
                }
            }
            // ...and those left over, in the map's order (as before MF2).
            for (int k = 0; k < tt.length; k++) {
                for (int i = 0; i < districts.size() && left[k] > 0; i++) {
                    District o = districts.get(i);
                    int n = tt[k] < o.counts.length ? o.counts[tt[k]] : 0;
                    int[] share = yardShare.get(o);
                    int take = Math.min(n - (share == null ? 0 : share[k]), left[k]);
                    if (take <= 0) continue;
                    if (share == null) { share = new int[tt.length]; yardShare.put(o, share); }
                    share[k] += take;
                    left[k] -= take;
                }
            }
        }
        int[] share = yardShare.get(d);
        if (share == null) return 0;
        for (int k = 0; k < tt.length; k++) if (tt[k] == t) return share[k];
        return 0;
    }

    /** How many of district d's Rail Terminals and Depots are the runs' yards. */
    int yardsOf(District d) {
        int n = 0;
        for (int t : terminalTypes()) n += yardsOf(d, t);
        return n;
    }

    /* ----- the Rail Spurs the runs' sidings left: dealt to the plans' works (batch FR7 slice 5, D14) ----- */

    /** The Rail Spurs the model has and the track plots they are, as layRuns() last saw them: the runs lay a siding into a mined site for each spur they can; the rest are dealt (sidingsOf()). */
    private int spurCount;
    private long spurTrack;

    /** Each district's share of the spurs, by its index, how many are dealt in all, and what they were kept against (the runs' version, the map's changes and the spurs). */
    private int[] sidingShare;
    private long sidingsDealt;
    private long sidingShareAt = Long.MIN_VALUE;

    /** The Rail Spurs the runs' sidings did not take: the model's less the sidings the runs laid into mined sites. */
    int spursLeft() {
        return Math.max(0, spurCount - runs.sidingsLaid());
    }

    /** How many Rail Spurs are dealt to the districts' plans in all (sidingsOf()). */
    long sidingsDealt() {
        sidingsOf(null);
        return sidingsDealt;
    }

    /**
     * How many sidings district d's plan lays (batch FR7 slice 5, D14): its
     * share of the Rail Spurs the runs' sidings left (spursLeft()). They are
     * dealt to the districts whose frames the main line crosses - a plan reads
     * its own frame alone, so a district the line only comes within a district
     * of could not draw one (CityRuns.mainLineCells()) - that hold bulk works
     * their plans place (BuildingVisual.Type.bulk(), a mine standing on its
     * site apart), the type of the largest footprint first (cells()), each in
     * the districts' order, as yardsOf() deals the yards: a district added
     * after never reorders the rest. A pure function of the counts and the runs,
     * kept against the runs' version and the map's changes; nothing is saved.
     * Past WAYS_WORKS_DISTRICTS districts none, as the runs lay none.
     */
    int sidingsOf(District d) {
        long at = World.mix(runs.version() ^ changes ^ ((long) spurCount << 20) ^ 0x53494449L);
        if (sidingShare == null || sidingShareAt != at || sidingShare.length != districts.size()) {
            sidingShare = new int[districts.size()];
            sidingsDealt = 0;
            sidingShareAt = at;
            dealSidings(sidingShare);
        }
        return d == null || d.index >= sidingShare.length ? 0 : sidingShare[d.index];
    }

    private void dealSidings(int[] share) {
        if (districts.size() > WAYS_WORKS_DISTRICTS || !runs.rail().started) return;
        int left = spursLeft();
        if (left == 0) return;
        java.util.Set<Long> line = runs.mainLineCells(DISTRICT);
        if (line.isEmpty()) return;
        List<Integer> bulk = new ArrayList<>();
        for (int t = 0; t < types.length; t++) {
            BuildingVisual.Type ty = types[t];
            if (ty != null && ty.bulk() && ty.drawn() && !ty.terminal() && !ty.shore()) bulk.add(t);
        }
        bulk.sort((a, b) -> BuildingVisual.cells(types[a]) != BuildingVisual.cells(types[b])
                ? Integer.compare(BuildingVisual.cells(types[b]), BuildingVisual.cells(types[a])) : Integer.compare(a, b));
        for (int t : bulk) {
            for (District d : districts) {
                if (left == 0) return;
                if (!line.contains(((long) (baseDX + d.dx) << 32) ^ ((baseDY + d.dy) & 0xffffffffL))) continue;
                int n = t < d.counts.length ? d.counts[t] - (d.sited == null ? 0 : d.sited[t]) : 0;
                if (n <= 0) continue;
                int take = Math.min(n, left);
                share[d.index] += take;
                sidingsDealt += take;
                left -= take;
            }
        }
    }

    /** The runs' frame for district d's plan: their plots over its 257 x 257 (DistrictPlan's codes), a hash of them returned. */
    long runsInto(District d, byte[] fixed) {
        return runsInto(d, fixed, null);
    }

    /** ...and (batch FR7) the frame's highway plots that carry a ramp into `ramp` (null to leave them): where an access road may end. */
    long runsInto(District d, byte[] fixed, boolean[] ramp) {
        return runsInto(d, fixed, ramp, null);
    }

    /** ...and (RR1) the end ramps of the highways' arms that wait at the city's own water into `join` (null to leave them): where the plan lays a street beneath (CityRuns.waitingEnds()). */
    long runsInto(District d, byte[] fixed, boolean[] ramp, boolean[] join) {
        long x0 = (baseDX + d.dx) * DISTRICT, y0 = (baseDY + d.dy) * DISTRICT;
        int f = DistrictPlan.FRAME;
        byte[] marks = ramp == null ? null : new byte[f * f];
        long h = runs.fill(x0, y0, f, f, fixed, marks, true);
        for (int i = 0; i < f * f; i++) {
            byte b = fixed[i];
            if (marks != null && (marks[i] & CityRuns.M_RAMP) != 0 && (b == CityRuns.F_HIGHWAY || b == CityRuns.F_RAIL_OVER)) ramp[i] = true;
            if (b == CityRuns.F_RAIL_OVER) fixed[i] = DistrictPlan.FIXED_HIGHWAY;
            else if (b == CityRuns.F_YARD) fixed[i] = DistrictPlan.FIXED_YARD;
            else if (b == CityRuns.F_RESERVE) fixed[i] = DistrictPlan.FIXED_RESERVE;
        }
        if (join != null && ramp != null) for (long[] e : runs.waitingEnds()) {
            if (e[0] < x0 || e[1] < y0 || e[0] >= x0 + f || e[1] >= y0 + f) continue;
            int i = (int) ((e[1] - y0) * f + e[0] - x0);
            if (ramp[i]) join[i] = true;
        }
        return h;
    }

    /**
     * The works of the city that need an access road and stand in district d's
     * frame (batch FR7, D17): each Rail Terminal and Rail Depot the runs draw as a yard, each
     * sea terminal on the shore (a tank farm has no berth and none), as {x, y,
     * w, h} in the frame's plots, off the edge row and column the districts
     * share. A sea terminal stands inside one cell's interior. (FX5 Y1) A yard
     * is laid up to YARD_LONG plots along its line and may run across a district's
     * edge: it is the work of the one district that holds more of its plots
     * (workIn()), cut at its frame, so it is given one access road, not two.
     */
    void worksInto(District d, DistrictPlan.Input in) {
        long x0 = (baseDX + d.dx) * DISTRICT, y0 = (baseDY + d.dy) * DISTRICT;
        for (long[] yd : runs.yards()) {
            int[] w = workIn(yd, x0, y0);
            if (w != null) in.works.add(w);
        }
        for (CityShore.Work wk : shore.works()) if (wk.berthed()) addWork(in, wk.x0() - x0, wk.y0() - y0, wk.w(), wk.h());
    }

    /**
     * A yard's box as the district frame whose first plot is (x0, y0) holds it, {x, y, w, h} in the frame's plots, or null when another
     * frame holds more of it. A frame's own plots are its first plot + 1 to + DISTRICT - 1 (the first and the last are the edge row and
     * column two frames share); the box is cut at them, so a yard across an edge is one frame's work, whole to its plan (the other
     * frame has it only as FIXED_YARD ground, from CityRuns.fill()). A yard inside one frame is that frame's, as it was.
     */
    static int[] workIn(long[] yard, long x0, long y0) {
        if (!holdsMost(yard[0], yard[2], x0) || !holdsMost(yard[1], yard[3], y0)) return null;
        long fx = Math.max(yard[0], x0 + 1), fy = Math.max(yard[1], y0 + 1);
        long lx = Math.min(yard[0] + yard[2], x0 + DISTRICT), ly = Math.min(yard[1] + yard[3], y0 + DISTRICT);
        return new int[] { (int) (fx - x0), (int) (fy - y0), (int) (lx - fx), (int) (ly - fy) };
    }

    /** Whether the frame whose first plot is f holds more of the n plots from p than any other frame does; a tie to the first. */
    private static boolean holdsMost(long p, long n, long f) {
        long bestFrame = frameHolding(p, n);
        return bestFrame != Long.MIN_VALUE && f == bestFrame;
    }

    /** The first plot of the frame that holds more of the n plots from p than any other frame does (a tie to the first), Long.MIN_VALUE for none. */
    private static long frameHolding(long p, long n) {
        long best = 0, bestFrame = Long.MIN_VALUE;
        for (long k = Math.floorDiv(p, DISTRICT); k <= Math.floorDiv(p + n - 1, DISTRICT); k++) {
            long held = Math.min(p + n, k * DISTRICT + DISTRICT) - Math.max(p, k * DISTRICT + 1);
            if (held > best) { best = held; bestFrame = k * DISTRICT; }
        }
        return bestFrame;
    }

    private static void addWork(DistrictPlan.Input in, long x, long y, long w, long h) {
        if (x >= 1 && y >= 1 && x + w <= DISTRICT && y + h <= DISTRICT) in.works.add(new int[] { (int) x, (int) y, (int) w, (int) h });
    }

    /* =====================================================================
       THE SHORE: TERMINALS AND TANK FARMS AT THE WATER (0.7.97, batch O13;
       spec-roads-and-ports.md 2.8, docs/studies/spec-oil.md 2.12)

       The city's sea terminals and tank farms (BuildingVisual.Type.shore())
       are laid city-wide on its shore, as its railway's yards are on its
       track: CityShore holds them and says the rule; this finds each one's
       place (shoreSpot()), lays them to the month's counts (layShore()) and
       writes them in the sidecar (FORMAT 6). Each district's plan is drawn
       round them - their boxes fixed as a yard's ground, the runs kept off
       them (RunGround) - and the ones its own counts stand for are taken out
       of its plan (shoreOf()), as its yards are. What no shore holds is its
       district's plan's to draw, counted (shoreShort()), and the search
       waits for the ground to change.

       SL1, 2026-10-28: the search grew with the works laid. Every plot it
       read asked every work on the shore whether it blocked it, and every
       search began again at the nearest tile and read the filled ones too;
       300 terminals took a canonical draw 183 s and a month's +1 1.6 s
       (10: 1.2 s and 74 ms). CityShore now keeps its works by cell (blocks()
       asks the plot's cell only), the sea's grid is kept between searches,
       and a search starts where the last one found room (DTrack, shoreSpot():
       the spot is the search from the nearest's, shoreSpotFull(), by the
       conditions listed there). A month's +1 takes the same with 10
       standing as with 300 (MapCheck 9, SHORE_GROWTH).

       MF1, 2026-10-28 (item 8; Jerus: "i dont think real life is like that",
       the berths "gathered into one or two harbours at the best shore ...
       the rest of the coast stays beach"): where a work goes is a HARBOUR's
       now (THE HARBOUR below, CityShore's HARBOUR_*): the first work on a
       coast opens one at the best shore of the nearest it weighs, every later
       one stands within its reach on the common quay, a second harbour opens
       only when the first has no room, and a work with no place is counted
       short as before. The search of the whole coast above is what the rule
       replaced; it stays for a fixture of the shore's machinery that needs
       many works on a coast (harbourReachDefault 0).
       ===================================================================== */

    /** The city's works on its shore. */
    private CityShore shore = new CityShore();

    /** The city's works on its shore (0.7.97). */
    public CityShore shore() { return shore; }

    /** The quay rail as it was worked out, and what it was worked out from: the shore and the runs, with their versions. */
    private record QuayRailKept(CityShore shore, long shoreVersion, CityRuns runs, long runsVersion, QuayRail rail) { }

    /** The quay rail last worked out: the screen's thread's alone, as trainRoutes()' cache is (the month that moves the shore and the runs is that thread's too). */
    private QuayRailKept quayRailKept;

    /** The terminals the railway reaches (HB2): QuayRail.of() the shore and the ends of the quay spurs laid, worked out again only when the shore or the runs move. */
    public QuayRail quayRail() {
        CityShore s = shore;
        CityRuns r = runs;
        long sv = s.version(), rv = r.version();
        QuayRailKept k = quayRailKept;
        if (k != null && k.shore() == s && k.shoreVersion() == sv && k.runs() == r && k.runsVersion() == rv) return k.rail();
        List<long[]> ends = new ArrayList<>();
        for (long[] q : r.quaySpurs()) ends.add(new long[] { q[3], q[4] });
        QuayRail made = QuayRail.of(s, ends);
        quayRailKept = new QuayRailKept(s, sv, r, rv, made);
        return made;
    }

    /** The shore's types, by id: worked out once a table. */
    private int[] shoreTypes;

    int[] shoreTypes() {
        if (shoreTypes == null) {
            int n = 0;
            for (BuildingVisual.Type ty : types) if (ty != null && ty.shore() && ty.drawn()) n++;
            int[] out = new int[n];
            n = 0;
            for (int u = 0; u < types.length; u++) if (types[u] != null && types[u].shore() && types[u].drawn()) out[n++] = u;
            shoreTypes = out;
        }
        return shoreTypes;
    }

    /** How many works the model has that the shore holds no place for (drawn by their districts' plans). */
    private int shoreShort;

    /** How many of the model's terminals and tank farms the shore has no place for: their districts' plans draw them. */
    public int shoreShort() { return shoreShort; }

    /** The ground's key, without the shore's own works: what a search that came up short waits on. */
    private long groundKey() {
        // ET5: ...and the linked set, which opens ground to a terminal's search (folded only while the city holds a picture).
        if (landmasses != null) return World.mix(landVersion ^ ((long) land.purchases().size() << 32) ^ land.centreStamp() ^ landmasses.stamp() * 0xBF58476D1CE4E5B9L);
        return World.mix(landVersion ^ ((long) land.purchases().size() << 32) ^ land.centreStamp());
    }

    /** The searches that came up short, by template and landmass (ET5) - or by template alone, with SHORT_ANY (MF1) - with the ground's key they came up short at: none is made again until the ground moves (a purchase) or a work is taken. */
    private final Map<Long, Long> shoreShortBy = new HashMap<>();

    /** The landmass half of the key of a search that asked for no landmass: not any landmass's id (an int). */
    private static final long SHORT_ANY = 0x7fff_fffeL;

    /**
     * Lays the shore to the model's counts: one fewer of a type takes its
     * newest work; one more is laid where shoreSpot() finds it, the first
     * types first. True, and the map's changes bumped, when a work moved.
     */
    boolean layShore(long[] model) {
        int[] st = shoreTypes();
        if (st.length == 0 || (shore.isEmpty() && !anyOf(model, st))) {
            shoreShort = 0;
            return false;
        }
        boolean moved = false;
        for (int t : st) {
            long want = t < model.length ? Math.max(0, model[t]) : 0;
            // ET5: while the city is on more than one landmass a terminal is taken from the landmass it is counted on (CityShore.removeNewest() with a predicate): the newest work of the type whose shore plot is on it.
            if (landmasses != null && types[t].berth() >= 0) {
                LinkedHashMap<Integer, Long> wants = portWants(t, want);
                for (int at : shoreLandmasses(t, wants)) {
                    long wantAt = wants.getOrDefault(at, 0L);
                    while (shoreOn(t, at) > wantAt) {
                        if (!takeNewest(t, at)) break;
                        moved = true;
                        shoreShortBy.clear();
                    }
                }
                continue;
            }
            while (shore.count(t) > want) {
                // (batch FX7) the districts the newest work of the type lies in are read before it goes.
                if (journalling) {
                    List<CityShore.Work> laid = shore.works();
                    for (int i = laid.size() - 1; i >= 0; i--) {
                        if (laid.get(i).type() != t) continue;
                        CityShore.Work w = laid.get(i);
                        CityRuns.sawBox(witness, w.x0(), w.y0(), w.w(), w.h());
                        break;
                    }
                }
                if (!shore.removeNewest(t)) break;
                moved = true;
                shoreShortBy.clear();
            }
        }
        int missing = 0;
        List<long[]> mines = null;
        for (int t : st) {
            long want = t < model.length ? Math.max(0, model[t]) : 0;
            // ET5: ...and laid on the landmass it is counted on, each landmass's share a search of its own (shoreSpot(t, mines, L)), the home landmass's first.
            if (landmasses != null && types[t].berth() >= 0) {
                for (Map.Entry<Integer, Long> e : portWants(t, want).entrySet()) {
                    int at = e.getKey();
                    long wantAt = e.getValue();
                    int haveAt = shoreOn(t, at);
                    if (haveAt >= wantAt) continue;
                    long shortKey = ((long) t << 32) ^ (at & 0xffffffffL);
                    if (Long.valueOf(groundKey()).equals(shoreShortBy.get(shortKey))) { missing += (int) (wantAt - haveAt); continue; }
                    if (mines == null) mines = minedSites();
                    while (haveAt < wantAt) {
                        CityShore.Work w = shoreSpot(t, mines, at);
                        if (w == null) {
                            missing += (int) (wantAt - haveAt);
                            shoreShortBy.put(shortKey, groundKey());
                            break;
                        }
                        if (journalling) CityRuns.sawBox(witness, w.x0(), w.y0(), w.w(), w.h());
                        shore.add(w);
                        haveAt++;
                        moved = true;
                    }
                }
                continue;
            }
            int have = shore.count(t);
            if (have >= want) continue;
            // MF1: a type's own mark. One mark for them all held the next type's search off at the ground a bigger one came up short at, which
            // the harbours make usual (a container terminal's box fits nowhere in a harbour where a general cargo terminal's still does), and a
            // map read back or drawn afresh does not hold it: GatewayCheck's "the map after a load is the map before it" differed from month 120.
            long shortKey = ((long) t << 32) ^ SHORT_ANY;
            if (Long.valueOf(groundKey()).equals(shoreShortBy.get(shortKey))) { missing += (int) (want - have); continue; }
            if (mines == null) mines = minedSites();
            while (have < want) {
                CityShore.Work w = shoreSpot(t, mines);
                if (w == null) {
                    missing += (int) (want - have);
                    shoreShortBy.put(shortKey, groundKey());
                    break;
                }
                if (journalling) CityRuns.sawBox(witness, w.x0(), w.y0(), w.w(), w.h());
                shore.add(w);
                have++;
                moved = true;
            }
        }
        shoreShort = missing;
        if (moved) {
            changes++;
            shoreShare = null;
        }
        return moved;
    }

    private static boolean anyOf(long[] model, int[] ids) {
        for (int t : ids) if (t < model.length && model[t] > 0) return true;
        return false;
    }

    /**
     * How many of a terminal's `total` the city has on each landmass (ET5), the home landmass first and then the others
     * ascending, only those with any: what the picture says stands off home (Landmasses.picture()'s triples of {template, landmass,
     * units}), and the home landmass the rest of the model's count. A unit being demolished is still in the model's count and no longer
     * among the picture's standing ones: the units the model counts beyond the standing ones (the slack) keep the works that stand
     * beyond a landmass's standing ones, landmass by landmass in ascending order, so that a work does not leave its landmass while
     * its demolition is on site - and what is not so kept reads as home's, so a work is taken only when the model's count falls.
     */
    private LinkedHashMap<Integer, Long> portWants(int t, long total) {
        int home = landmasses.home();
        TreeMap<Integer, Long> standing = new TreeMap<>();
        long[] tri = landmasses.portsByTypeAndLandmass();
        long all = 0;
        for (int i = 0; i + 2 < tri.length; i += 3) {
            if (tri[i] != t || tri[i + 2] <= 0) continue;
            standing.merge(tri[i + 1] == 0 ? home : (int) tri[i + 1], tri[i + 2], Long::sum);
            all += tri[i + 2];
        }
        long slack = Math.max(0, total - all);
        World world = World.of(worldKey);
        java.util.TreeSet<Integer> offHome = new java.util.TreeSet<>(standing.keySet());
        for (CityShore.Work w : shore.works()) if (w.type() == t) offHome.add(workLandmass(world, w));
        offHome.remove(home);
        TreeMap<Integer, Long> off = new TreeMap<>();
        long kept = 0;
        for (int at : offHome) {
            long keep = standing.getOrDefault(at, 0L);
            long extra = Math.min(slack, Math.max(0, shoreOn(t, at) - keep));
            slack -= extra;
            keep += extra;
            if (keep > 0) off.put(at, keep);
            kept += keep;
        }
        LinkedHashMap<Integer, Long> out = new LinkedHashMap<>();
        out.put(home, Math.max(0, total - kept));
        out.putAll(off);
        return out;
    }

    /** The landmasses a terminal type is to be taken from or laid on (ET5): those it is wanted on, and those its works stand on now, the home landmass first. */
    private List<Integer> shoreLandmasses(int t, LinkedHashMap<Integer, Long> wants) {
        World world = World.of(worldKey);
        TreeMap<Integer, Boolean> extra = new TreeMap<>();
        for (CityShore.Work w : shore.works()) {
            if (w.type() != t) continue;
            int at = workLandmass(world, w);
            if (!wants.containsKey(at)) extra.put(at, true);
        }
        List<Integer> out = new ArrayList<>(wants.keySet());
        out.addAll(extra.keySet());
        return out;
    }

    /** The landmass a work stands on (ET5): its shore plot's, a derived read - CityShore's sidecar carries none. */
    private int workLandmass(World world, CityShore.Work w) {
        long[] s = w.shorePlot();
        return landmassOfShorePlot(world, s[0], s[1]);
    }

    /** How many works of type t stand on a landmass. */
    private int shoreOn(int t, int at) {
        World world = World.of(worldKey);
        int n = 0;
        for (CityShore.Work w : shore.works()) if (w.type() == t && workLandmass(world, w) == at) n++;
        return n;
    }

    /** The newest work of type t on a landmass taken away (the districts it lies in read first, as layShore() reads them); false when there is none. */
    private boolean takeNewest(int t, int at) {
        World world = World.of(worldKey);
        java.util.function.Predicate<CityShore.Work> there = w -> workLandmass(world, w) == at;
        if (journalling) {
            List<CityShore.Work> laid = shore.works();
            for (int i = laid.size() - 1; i >= 0; i--) {
                CityShore.Work w = laid.get(i);
                if (w.type() != t || !there.test(w)) continue;
                CityRuns.sawBox(witness, w.x0(), w.y0(), w.w(), w.h());
                break;
            }
        }
        return shore.removeNewest(t, there);
    }

    /**
     * Where the next work of type t goes (CityShore's rule), or null: the
     * districts in the map's order, each one's tiles nearest the founding
     * site first; on each tile with owned salt water and owned dry ground,
     * its shore plots in rows, each side the sea lies on, the box either way
     * round with the plot at the middle of its sea side. A spot within REACH
     * of its cell's ring, off the sea side, is taken at once; else the
     * district's first spot, once its tiles are looked at.
     */
    CityShore.Work shoreSpot(int t, List<long[]> mines) {
        return shoreSpot(t, mines, ANY_LANDMASS);
    }

    /** ET5: no landmass asked for: the search runs as it always did, over the ground the runs can use. */
    static final int ANY_LANDMASS = Integer.MIN_VALUE;

    /**
     * ...for a terminal on a landmass (ET5, 2026-10-25): while the city holds a picture of its landmasses and asks for one, the ground is read
     * with the ownership unmasked (RunGround.atRaw(): an island no port links is owned ground the runs cannot use, and a
     * terminal is the one thing that stands on it) and a dry plot that is not on the landmass is no ground to the search - not
     * the shore plot, not the box, not the verge. A tank farm, a reserve and the rest of the shore's types ask for none, and
     * find the linked shore alone (the runs' own ground).
     */
    CityShore.Work shoreSpot(int t, List<long[]> mines, int landmass) {
        return shoreSpot(t, mines, landmass, true);
    }

    /** ...searched from the nearest tile every time, nothing kept or read of where the last search found room: the search as it was before SL1, which MapCheck 9 holds shoreSpot() equal to. */
    CityShore.Work shoreSpotFull(int t, List<long[]> mines) {
        return shoreSpotFull(t, mines, ANY_LANDMASS);
    }

    CityShore.Work shoreSpotFull(int t, List<long[]> mines, int landmass) {
        return shoreSpot(t, mines, landmass, false);
    }

    /**
     * WHERE THE LAST SEARCH FOUND ROOM (SL1, 2026-10-28). A search looked at every tile from the nearest, the filled ones too,
     * and a city that lays its terminals by the hundred paid for every filled tile again with each one more (a month's +1 took
     * 1.6 s with 300 standing, 74 ms with 10). A work laid only takes room, so a tile that held no spot stays so, and the next
     * search starts where the last one found room: for each type and landmass and each district, the first tile that may hold a
     * spot within reach of the ring ("near", which the search takes at once) and the first that may hold any. The spot found is
     * the one the search from the nearest finds (shoreSpotFull(); MapCheck 9 lays a coast full one terminal at a time and asks
     * both), because a tile is passed over only while all of this holds, and is looked at again when any of it fails:
     *  - the ground, the runs, the mined sites and the districts are as they were (shoreStamp()), the shore is the same and no
     *    work has been taken from it (CityShore.removals()): nothing has happened to the tile but works laid, which block plots;
     *  - the tile was not unsteady: it held no F_RESERVE plot inside it (an interchange's reserve is found again whenever the map
     *    changes, and may move off a plot that a work laid beside it has made unfit, which opens the plot), and none of its
     *    spots was asked of a water as wide as the flood's reach that had been found shut, or shut it (ShutSet.touched): the
     *    failed floods are shared within a search, so such a water is refused to the terminals after the first that fails in it,
     *    in the order they are looked at, and a work laid that takes the first away frees the rest. A search never passes such a
     *    tile over, so it asks the waters in the order the search from the nearest does;
     *  - the search stays within SEARCH_TILES_MOST tiles, counted as the search from the nearest counts them (the tiles passed
     *    over are counted from what was kept); else it is made again from the nearest, as the limit says.
     */
    private static final class DTrack {
        /** The tiles before these (positions in the district's order) hold no near spot, no spot at all. */
        int nearFrom, anyFrom;
        /** The tiles the search counts (SEARCH_TILES_MOST) before those positions; once the position is TILES, the district's all. */
        int countedNear, countedAny;
    }

    /** What the searches for one type on one landmass kept, and what it is kept against. */
    private static final class ShoreTrack {
        final CityShore shore;
        final long removals, stamp;
        final DTrack[] at;
        /** Whether a search has been through and left its marks. */
        boolean used;
        /** A harbour's search (MF1): the first of its tiles, in their order, that may hold a spot - the tiles before it held none and were not unsteady. */
        int from;
        /** A harbour's search with bundleHarbour (HB1): the positions, in harbourTiles()'s order, of the tiles found to hold no spot and not unsteady - every spot of them looked at, none passed over for being too far. */
        java.util.BitSet empty;

        ShoreTrack(CityShore shore, long removals, long stamp, int districts) {
            this.shore = shore;
            this.removals = removals;
            this.stamp = stamp;
            this.at = new DTrack[districts];
        }
    }

    /** The marks of the searches, by type and landmass. */
    private final Map<Long, ShoreTrack> shoreTracks = new HashMap<>();

    /** How many tiles the searches have looked at, ever (a tile with no salt water or no dry ground too): what the marks save, which MapCheck 9 counts. */
    private long shoreLooked;

    long shoreLooked() { return shoreLooked; }

    /** How many spots have been asked of a water as wide as the flood's reach that had been found shut, or shut it (ShutSet.touched): what the lagoons MapCheck 9 makes cause. */
    private long shoreTouched;

    long shoreTouched() { return shoreTouched; }

    /** What the kept marks are valid against besides the shore: the ground, the runs, the mined sites and the districts in their order. */
    private long shoreStamp(List<long[]> mines) {
        long h = groundKey() ^ runs.version() * 0x9E3779B97F4A7C15L ^ (landmasses != null ? 0xC13FA9A902A6328FL : 0);
        for (long[] s : mines) h = World.mix(h ^ s[0] * 31 ^ s[1] * 1_000_003L ^ s[2] * 0x9E3779B97F4A7C15L ^ s[3]);
        for (District d : districts) h = World.mix(h ^ ((long) d.dx << 32) ^ (d.dy & 0xffffffffL));
        return World.mix(h ^ districts.size());
    }

    /** The routes' grid of the sea as the searches read it, kept: the terrain's cells never change, and a grid made for each search read the same cells again (half of a search with 300 terminals standing). */
    private SeaRoutes.Grid shoreSea;

    private SeaRoutes.Grid shoreSea() {
        if (shoreSea == null) shoreSea = new SeaRoutes.Grid(World.of(worldKey));
        return shoreSea;
    }

    /** A harness's sea for the searches (a mask of the cells, SeaRoutes.grid(): a lagoon as wide as the flood's reach, say), in place of the world's; the marks of the searches are forgotten. */
    void shoreSeaIs(SeaRoutes.Grid grid) {
        shoreSea = grid;
        shoreTracks.clear();
    }

    /** The flood's reach in cells (SeaRoutes.opensToSea()): a water whose cells all lie within it of one another opens to nothing, whichever of them a flood starts from. */
    private static final double SHUT_REACH = SeaRoutes.OPEN_M / World.PLOT_M / SeaRoutes.CELL;

    /**
     * The water found shut (SeaRoutes.opensToSea()), noting when a flood touches a water as wide as the reach (hot): where a flood that
     * starts in another part of it may open, so that what a terminal's water is told depends on which was asked first.
     */
    private static final class ShutSet extends HashSet<Long> {
        final HashSet<Long> hot = new HashSet<>();
        /** Whether the flood in hand put a hot water in the set or met one there. */
        boolean touched;

        @Override public boolean addAll(java.util.Collection<? extends Long> cells) {
            long i0 = Long.MAX_VALUE, j0 = Long.MAX_VALUE, i1 = Long.MIN_VALUE, j1 = Long.MIN_VALUE;
            for (Long k : cells) {
                long i = k >> 32, j = (int) (long) k;
                i0 = Math.min(i0, i);
                i1 = Math.max(i1, i);
                j0 = Math.min(j0, j);
                j1 = Math.max(j1, j);
            }
            if (!cells.isEmpty() && Math.hypot(i1 - i0, j1 - j0) >= SHUT_REACH) {
                hot.addAll(cells);
                touched = true;
            }
            return super.addAll(cells);
        }

        @Override public boolean contains(Object k) {
            boolean in = super.contains(k);
            if (in && !hot.isEmpty() && hot.contains(k)) touched = true;
            return in;
        }
    }

    /** One search for a type's spot: the scratch its tiles are read into, and what the tile last looked at held. HB1: a harbour's search can be for the spot nearest the harbour's works (nearestTo()), weighing every spot of the tiles it looks at. */
    private final class ShoreScan {
        final int t, landmass, quay;
        /** MF1: a harbour's search: the quay is the common one, and no work may stand on a spine arm's walk to the world (worldWalks()). */
        final boolean harbour;
        final long[][] walks;
        final boolean island;
        final World world = World.of(worldKey);
        final int tile = World.TILE, m = World.TILE, ww = World.TILE + 2 * World.TILE;
        final int[] fp, tileLm, windowLm;
        final List<long[]> mines;
        final byte[] fixed = new byte[ww * ww], shoreRelief = new byte[World.TILE * World.TILE];
        final int[] ground = new int[ww * ww];
        // A terminal's water must open to the sea (SeaRoutes.opensToSea(), star O13-5): the routes' own grid, and the water found
        // shut, kept for the search.
        final SeaRoutes.Grid sea;
        ShutSet shut = new ShutSet();
        /** The tile last looked at: its first near spot, its first other spot, the first of either (stopAtAny), and whether an interchange's reserve lies inside it. */
        CityShore.Work near, far, first;
        boolean firstIsNear, unsteady;

        /** MF1: the harbour the search is for, as its first work's shore plot and the reach about it; reachSq is MAX_VALUE for a search of the whole coast. */
        long ax, ay, reachSq = Long.MAX_VALUE;

        /**
         * HB1: a harbour's search for the spot nearest its works (nearestTo()): their shore plots, flat {x, y, ...}; null for any other search. The spot
         * kept, and its squared distance from the nearest of them, over all the tiles looked at; `pruned`: the tile last looked at had a spot passed over
         * unasked for being no nearer than the one kept (so it is not known to hold none).
         */
        long[] nearTo;
        CityShore.Work pick;
        long pickSq = Long.MAX_VALUE;
        boolean pruned;

        ShoreScan(int t, List<long[]> mines, int landmass) {
            this(t, mines, landmass, false);
        }

        /** `harbour`: a terminal's quay is the harbour's common one (MF1), not its pier of its own. */
        ShoreScan(int t, List<long[]> mines, int landmass, boolean harbour) {
            this.t = t;
            this.mines = mines;
            this.landmass = landmass;
            this.harbour = harbour;
            this.walks = harbour && keepWorldWalks ? worldWalks().toArray(new long[0][]) : null;
            this.island = landmasses != null && landmass != ANY_LANDMASS;
            this.fp = BuildingVisual.footprint(types[t]);
            this.quay = types[t].berth() >= 0 ? (harbour ? CityShore.HARBOUR_QUAY_PLOTS : CityShore.QUAY_PLOTS[types[t].berth()]) : 0;
            this.tileLm = island ? new int[TilePainter.PLOTS] : null;
            this.windowLm = island ? new int[TilePainter.PLOTS] : null;
            this.sea = quay > 0 ? shoreSea() : null;
        }

        /** The search is for the harbour whose first work's shore plot is (x, y): no spot farther from it than `reach` plots is one (MF1). */
        ShoreScan within(long x, long y, int reach) {
            ax = x;
            ay = y;
            reachSq = (long) reach * reach;
            return this;
        }

        /**
         * HB1: the search is for the spot nearest the shore plots `plots` ({x, y, ...}): look() then tries every spot of a tile, weighing each by the
         * squared distance of its shore plot from the nearest of them before it asks whether the work fits or the water opens to the sea, and
         * passes one over that is no nearer than the spot kept (pick, pickSq): the first found of those equally near stays. nearRing() plays no part.
         */
        ShoreScan nearestTo(long[] plots) {
            nearTo = plots;
            return this;
        }

        /** The squared distance from plot (x, y) to the nearest of nearestTo()'s plots. */
        private long nearestSq(long x, long y) {
            long least = Long.MAX_VALUE;
            for (int k = 0; k < nearTo.length; k += 2) {
                long dx = x - nearTo[k], dy = y - nearTo[k + 1];
                least = Math.min(least, dx * dx + dy * dy);
            }
            return least;
        }

        /**
         * Looks at tile (tx, ty): false when it has no salt water or no dry ground (nothing to stand on: no window is read), else
         * its spots are tried in the order of the plots, the first near one ending the look (near) and the first other one kept
         * (far); with stopAtAny the first of either ends it (first). With nearestTo() all of them are tried, and the nearest to the works
         * is kept over the search (pick), `first` being the tile's last that was nearer than the one kept before it.
         */
        boolean look(long tx, long ty, boolean stopAtAny) {
            shoreLooked++;
            near = far = first = null;
            firstIsNear = unsteady = pruned = false;
            boolean wet = false, dry = false;
            if (island) world.tileLandmass(tx, ty, tileLm);
            for (int i = 0; i < World.TILE * World.TILE && !(wet && dry); i++) {
                int g = island ? runGround.atRaw(tx * tile + i % tile, ty * tile + i / tile, -1) : runGround.at(tx * tile + i % tile, ty * tile + i / tile, -1);
                if (World.salt(g)) wet = true;
                else if (CityRuns.dry(g) && (!island || onLandmass(tileLm[i], landmass))) dry = true;
            }
            if (!wet || !dry) return false;
            long wx0 = tx * tile - m, wy0 = ty * tile - m;
            runs.fill(wx0, wy0, ww, ww, fixed, null, true);
            for (int y = 1; y < tile && !unsteady; y++) {
                for (int x = 1; x < tile; x++) {
                    if (fixed[(y + m) * ww + x + m] == CityRuns.F_RESERVE) {
                        unsteady = true;
                        break;
                    }
                }
            }
            for (int j = 0; j < ww * ww; j++) ground[j] = island ? runGround.atRaw(wx0 + j % ww, wy0 + j / ww, -1) : runGround.at(wx0 + j % ww, wy0 + j / ww, -1);
            // A terminal or a tank farm is a building (ET2): it stands on flat and foothill only, so steep ground is read as a mine's site is, ground no work takes.
            for (int ry = 0; ry < 3; ry++) {
                for (int rx = 0; rx < 3; rx++) {
                    world.tileRelief(tx - 1 + rx, ty - 1 + ry, shoreRelief);
                    if (island) world.tileLandmass(tx - 1 + rx, ty - 1 + ry, windowLm);
                    for (int i = 0; i < tile * tile; i++) {
                        if (shoreRelief[i] <= World.FOOTHILL && !(island && !onLandmass(windowLm[i], landmass))) continue;
                        int j = (ry * tile + i / tile) * ww + rx * tile + i % tile;
                        if (CityRuns.dry(ground[j])) ground[j] = -2;
                    }
                }
            }
            for (long[] s : mines) {
                for (long y = Math.max(s[1], wy0); y <= Math.min(s[3], wy0 + ww - 1); y++) {
                    for (long x = Math.max(s[0], wx0); x <= Math.min(s[2], wx0 + ww - 1); x++) ground[(int) ((y - wy0) * ww + (x - wx0))] = -2;
                }
            }
            for (int iy = 0; iy < tile; iy++) {
                for (int ix = 0; ix < tile; ix++) {
                    int j = (iy + m) * ww + ix + m;
                    if (!CityRuns.dry(ground[j])) continue;
                    if (reachSq != Long.MAX_VALUE) {
                        long hx = tx * tile + ix - ax, hy = ty * tile + iy - ay;
                        if (hx * hx + hy * hy > reachSq) continue;   // MF1: the shore plot is the box's sea side's middle, whichever way round
                    }
                    long nearSq = -1;   // HB1: the plot's weight, asked when a side has a spot
                    sides:
                    for (int side = 0; side < 4; side++) {
                        if (!World.salt(ground[j + CityShore.DX[side] + CityShore.DY[side] * ww])) continue;
                        if (nearTo != null) {
                            if (nearSq < 0) nearSq = nearestSq(tx * tile + ix, ty * tile + iy);
                            if (nearSq >= pickSq) {
                                pruned = true;
                                break;
                            }
                        }
                        for (int turn = 0; turn < (fp[0] == fp[1] ? 1 : 2); turn++) {
                            int w = turn == 0 ? fp[0] : fp[1], h = turn == 0 ? fp[1] : fp[0];
                            long sx = tx * tile + ix, sy = ty * tile + iy;
                            long bx0 = side == 1 ? sx - (w - 1) : side == 3 ? sx : sx - w / 2;
                            long by0 = side == 2 ? sy - (h - 1) : side == 0 ? sy : sy - h / 2;
                            CityShore.Work c = new CityShore.Work(bx0, by0, w, h, t, side, quay);
                            if (!shoreFits(c, ground, fixed, wx0, wy0, ww)) continue;
                            if (walks != null && onAWalk(c, walks)) continue;
                            if (sea != null) {
                                long[] e = c.quayPlot(quay + 1);
                                shut.touched = false;
                                boolean opens = SeaRoutes.opensToSea(sea, e[0], e[1], shut);
                                if (shut.touched) {
                                    unsteady = true;
                                    shoreTouched++;
                                }
                                if (!opens) continue;
                            }
                            if (nearTo != null) {
                                pick = first = c;
                                pickSq = nearSq;
                                break sides;   // the plot's other sides and turns are no nearer
                            }
                            boolean ring = nearRing(c);
                            if (stopAtAny) {
                                first = c;
                                firstIsNear = ring;
                                return true;
                            }
                            if (ring) {
                                near = c;
                                return true;
                            }
                            if (far == null) far = c;
                        }
                    }
                }
            }
            return true;
        }
    }

    /**
     * Where the next work of type t goes, by the harbour rule (MF1): in the first harbour of its coast that has room, else in a
     * harbour opened at the best shore the search weighs - the first on a coast, or a second once the first is full, at most
     * CityShore.HARBOURS_MOST - else null. With the harbour rule off (harbourReach 0: a fixture of the shore's machinery) the
     * whole coast is searched, as before MF1. `kept`: as shoreSpotWholeCoast().
     */
    private CityShore.Work shoreSpot(int t, List<long[]> mines, int landmass, boolean kept) {
        if (harbourReach <= 0) return shoreSpotWholeCoast(t, mines, landmass, kept);
        if (landmasses == null) landmass = ANY_LANDMASS;   // a city that holds no picture of its landmasses has one coast
        List<CityShore.Harbour> all = harbours();
        // A tank farm or a reserve asks for no landmass (ET5): it finds any harbour's linked ground, and a harbour is opened on home's.
        int coast = landmass != ANY_LANDMASS ? landmass : landmasses != null ? landmasses.home() : ANY_LANDMASS;
        int onCoast = 0;
        for (CityShore.Harbour h : all) {
            if (landmass != ANY_LANDMASS && h.landmass() != landmass) continue;
            if (h.landmass() == coast) onCoast++;
            CityShore.Work w = harbourSpot(t, mines, landmass, kept, h, all);
            if (w != null) return w;
        }
        if (onCoast >= CityShore.HARBOURS_MOST) return null;
        return openHarbour(t, mines, landmass, all, coast);
    }

    /**
     * The districts in the map's order, each one's tiles nearest the site first: the first district with a spot gives its first
     * near spot, else its first spot. `kept`: from the marks the last search left (DTrack says when a tile is passed over);
     * else from the nearest, as before SL1.
     */
    private CityShore.Work shoreSpotWholeCoast(int t, List<long[]> mines, int landmass, boolean kept) {
        long ckey = ((long) t << 32) ^ (landmass & 0xffffffffL);
        ShoreTrack tr = null;
        if (kept) {
            long stamp = shoreStamp(mines);
            tr = shoreTracks.get(ckey);
            if (tr == null || tr.shore != shore || tr.removals != shore.removals() || tr.stamp != stamp || tr.at.length != districts.size()) {
                tr = new ShoreTrack(shore, shore.removals(), stamp, districts.size());
                shoreTracks.put(ckey, tr);
            }
        }
        boolean resumed = tr != null && tr.used;
        ShoreScan sc = new ShoreScan(t, mines, landmass);
        int tile = World.TILE, scanned = 0;
        Integer[] order = new Integer[TILES];
        CityShore.Work result = null;
        for (int di = 0; di < districts.size() && result == null; di++) {
            DTrack s = tr == null ? new DTrack() : tr.at[di];
            if (s == null) {
                s = new DTrack();
                if (tr != null) tr.at[di] = s;
            }
            if (s.anyFrom >= TILES) {
                scanned += s.countedAny;
                continue;
            }
            District d = districts.get(di);
            long tx0 = (baseDX + d.dx) * TILES_A_SIDE, ty0 = (baseDY + d.dy) * TILES_A_SIDE;
            for (int k = 0; k < TILES; k++) order[k] = k;
            final long fx0 = tx0, fy0 = ty0;
            Arrays.sort(order, Comparator.comparingDouble((Integer k) -> {
                double cx = ((fx0 + k % TILES_A_SIDE) + 0.5) * tile - siteX, cy = ((fy0 + k / TILES_A_SIDE) + 0.5) * tile - siteY;
                return cx * cx + cy * cy;
            }).thenComparingInt(k -> k));
            final int base = scanned, nearOld = s.nearFrom, anyOld = s.anyFrom;
            // Pass 1, from the first tile that may hold a near spot: every spot of a tile is tried until a near one is found, as the search from the nearest does.
            // v1: the first unsteady tile, a1: the first unsteady tile or tile with a spot; run: the tiles counted so far, v1run and a1run before those.
            int v1 = TILES, v1run = 0, a1 = TILES, a1run = 0, run = s.countedNear, winner = -1;
            CityShore.Work firstFar = null;
            for (int i = nearOld; i < TILES && winner < 0; i++) {
                long tx = tx0 + order[i] % TILES_A_SIDE, ty = ty0 + order[i] / TILES_A_SIDE;
                if (cover(land.grid().cover(5, tx, ty)) == NONE) continue;
                // ET5: a tile no plot of which can lie on another landmass than home's is passed over for an island's terminal, unlooked at (its window of cells holds none of its id).
                if (sc.island && landmass != landmasses.home() && Arrays.binarySearch(sc.world.idsNear(tx, ty), landmass) < 0) continue;
                run++;
                if (base + run > CityShore.SEARCH_TILES_MOST) {
                    if (tr != null) shoreTracks.remove(ckey);
                    return resumed ? shoreSpotWholeCoast(t, mines, landmass, kept) : firstFar;
                }
                if (!sc.look(tx, ty, false)) continue;
                if (sc.unsteady && v1 == TILES) {
                    v1 = i;
                    v1run = run - 1;
                }
                if ((sc.unsteady || sc.far != null || sc.near != null) && a1 == TILES) {
                    a1 = i;
                    a1run = run - 1;
                }
                if (firstFar == null) firstFar = sc.far;
                if (sc.near != null) {
                    winner = i;
                    result = sc.near;
                    if (v1 == TILES) {
                        v1 = i;
                        v1run = run - 1;
                    }
                }
            }
            s.nearFrom = v1;
            s.countedNear = v1 == TILES ? run : v1run;
            if (winner >= 0) {
                // The tiles between anyOld and nearOld were not looked at this time: their mark stands.
                if (anyOld == nearOld) {
                    s.anyFrom = a1;
                    s.countedAny = a1run;
                }
                break;
            }
            // No near spot in the district (none before nearOld, none after): its first spot of any kind is its first in the order, from the first tile that may hold one.
            // The tiles of this pass come before the ones of pass 1 in the order, and no water found shut by one of them was as wide as the reach (they are not unsteady): they are asked with the waters shut as they were before them, which is none that matters.
            ShutSet carried = sc.shut;
            sc.shut = new ShutSet();
            int a2 = TILES, a2run = 0, run2 = s.countedAny;
            CityShore.Work farHere = null;
            for (int i = anyOld; i < nearOld && farHere == null; i++) {
                long tx = tx0 + order[i] % TILES_A_SIDE, ty = ty0 + order[i] / TILES_A_SIDE;
                if (cover(land.grid().cover(5, tx, ty)) == NONE) continue;
                if (sc.island && landmass != landmasses.home() && Arrays.binarySearch(sc.world.idsNear(tx, ty), landmass) < 0) continue;
                run2++;
                if (base + run2 > CityShore.SEARCH_TILES_MOST) {
                    shoreTracks.remove(ckey);
                    return shoreSpotWholeCoast(t, mines, landmass, kept);
                }
                if (!sc.look(tx, ty, true)) continue;
                if ((sc.unsteady || sc.first != null) && a2 == TILES) {
                    a2 = i;
                    a2run = run2 - 1;
                }
                if (sc.first != null) {
                    if (sc.firstIsNear) {
                        // A near spot before the first tile that may hold one: what was kept is not so; look again from the nearest.
                        shoreTracks.remove(ckey);
                        return shoreSpotWholeCoast(t, mines, landmass, kept);
                    }
                    farHere = sc.first;
                }
            }
            sc.shut = carried;
            if (anyOld < nearOld && a2 < TILES) {
                s.anyFrom = a2;
                s.countedAny = a2run;
            } else {
                s.anyFrom = a1;
                s.countedAny = a1 == TILES ? run : a1run;
            }
            result = farHere != null ? farHere : firstFar;
            scanned = base + run;
        }
        if (tr != null) tr.used = true;
        return result;
    }

    /* ----- THE HARBOUR (MF1, 2026-10-28) ----- */

    /*
     * Item 8 of docs/queue/MF1.md; Jerus, 2026-10-23, shots 3, 9 and 10: every quay and sea terminal had its own pier, "the
     * whole shore is piers", "i dont think real life is like that"; his call: "the berths gathered into one or two harbours at
     * the best shore ... the rest of the coast stays beach". CityShore says the rule (HARBOUR_*); this finds each work's place
     * by it. A harbour is the first work laid within reach of no other's: openHarbour() weighs the shores nearest the founding
     * site (near, sheltered, deep) and lays the first work on the best; harbourSpot() lays every later one within
     * HARBOUR_REACH of it, its quay HARBOUR_QUAY_PLOTS so that the berths lie side by side on one line: the tile nearest the first
     * work first by MF1, which filled a harbour's disc tile by tile (Jerus's Bergen: 27 works over 3.7 x 4.9 km); since HB1
     * (2026-11-08) the spot nearest the harbour's works, so that the quay grows along the shore. The marks of SL1 (ShoreTrack) are kept for a harbour's tiles, one cursor, and held to the same exactness:
     * the spot is the one a search from the first tile finds (shoreSpotFull()).
     */

    /** The reach a new map starts with: CityShore.HARBOUR_REACH. A fixture whose premise is the shore as it was laid before MF1 - many works on one coast (SL1's cost of the shore), the gateways' and the routes' coast (MapCheck.coastal()) - sets it to 0 for the maps it draws, and back. */
    static int harbourReachDefault = CityShore.HARBOUR_REACH;

    /** The harbour rule's reach in plots, 0 for the rule off (the whole coast is searched, as before MF1). */
    private int harbourReach = harbourReachDefault;

    /** A harness's map read back from another's sidecar takes the other's harbour rule (its reach), so that both lay what they lay alike. */
    void harbourReachLike(CityMap o) {
        harbourReach = o.harbourReach;
        shoreTracks.clear();
        shoreShortBy.clear();
    }

    /** The shore's harbours in the order opened (CityShore.harbours()), each work on the landmass its shore plot is on - ANY_LANDMASS for all while the city holds no picture of its landmasses. */
    List<CityShore.Harbour> harbours() {
        World world = World.of(worldKey);
        return CityShore.harbours(shore.works(), Math.max(1, harbourReach), w -> landmasses == null ? ANY_LANDMASS : workLandmass(world, w));
    }

    /**
     * The spot in harbour h's reach for a work of type t, or null. By MF1's order (bundleHarbour false): the harbour's tiles (those
     * within its reach of its first work's shore plot, owned) nearest that plot first, the first spot of a tile in the order of its
     * plots. HB1 (2026-11-08): the spot nearest the harbour's works, so that its quay grows along the shore from its ends instead of
     * filling a disc tile by tile - harbourSpotBundled(). `kept`: from the first tile that may hold a spot, as the marks the last
     * search left say (the tiles before it held none and were steady, which works laid since cannot change; any other change forgets
     * them, shoreSpot()'s ShoreTrack); else from the first tile.
     */
    private CityShore.Work harbourSpot(int t, List<long[]> mines, int landmass, boolean kept, CityShore.Harbour h, List<CityShore.Harbour> all) {
        long ckey = World.mix(((long) t << 32) ^ (landmass & 0xffffffffL)) ^ World.mix(h.x() * 0x9E3779B97F4A7C15L ^ h.y() ^ 0x4841524DL);
        ShoreTrack tr = null;
        if (kept) {
            long stamp = shoreStamp(mines);
            tr = shoreTracks.get(ckey);
            if (tr == null || tr.shore != shore || tr.removals != shore.removals() || tr.stamp != stamp || tr.at.length != districts.size()) {
                tr = new ShoreTrack(shore, shore.removals(), stamp, districts.size());
                shoreTracks.put(ckey, tr);
            }
        }
        long[] order = harbourTiles(h);
        ShoreScan sc = new ShoreScan(t, mines, landmass, true).within(h.x(), h.y(), harbourReach);
        if (bundleHarbour) return harbourSpotBundled(sc, tr, order, h, all, landmass);
        int n = order.length / 2, first = tr == null ? 0 : tr.from, a1 = n;
        CityShore.Work result = null;
        for (int i = first; i < n; i++) {
            long tx = order[2 * i], ty = order[2 * i + 1];
            if (cover(land.grid().cover(5, tx, ty)) == NONE) continue;
            if (sc.island && landmass != landmasses.home() && Arrays.binarySearch(sc.world.idsNear(tx, ty), landmass) < 0) continue;
            if (!sc.look(tx, ty, true)) continue;
            if ((sc.unsteady || sc.first != null) && a1 == n) a1 = i;
            if (sc.first != null) {
                result = sc.first;
                break;
            }
        }
        if (tr != null) {
            tr.from = a1;
            tr.used = true;
        }
        return result;
    }

    /**
     * HB1 (2026-11-08; Jerus, 2026-10-31, of his Bergen's 27 works scattered over 3.7 x 4.9 km: "you still want ports.. just perhaps that they
     * bundle up? like side by side", "if on same island, they prefer to be connected, but you can still have mutliple ports disconnected"): of
     * every spot in harbour h's reach, the one whose shore plot is nearest (squared distance) the shore plot of one of the harbour's works
     * (harbourPlots()) - the first found among equals, in the visiting order and the order of a tile's plots, sides and turns. Best first: the
     * tiles by the least distance from any of those plots to the tile's square (0 inside it; equals in harbourTiles()'s order), each weighed
     * whole (ShoreScan.nearestTo()), and the search ends when the next tile is no nearer than the spot kept, as none of its spots can beat it.
     * `tr`: the tiles found to hold no spot and steady (ShoreTrack.empty, held valid as the rest of ShoreTrack is) are passed over; a tile
     * with a spot passed over for being too far is not known to hold none and is looked at again. A work laid takes room and brings the
     * harbour's works nearer, never farther, so the kept search finds the spot the full one does (MapCheck 9b (f) and 9c hold both).
     */
    private CityShore.Work harbourSpotBundled(ShoreScan sc, ShoreTrack tr, long[] order, CityShore.Harbour h, List<CityShore.Harbour> all, int landmass) {
        long[] works = harbourPlots(h, all);
        if (works.length == 0) works = new long[] { h.x(), h.y() };
        int n = order.length / 2, tile = World.TILE;
        long[][] bound = new long[n][];
        for (int i = 0; i < n; i++) {
            long x0 = order[2 * i] * tile, y0 = order[2 * i + 1] * tile, least = Long.MAX_VALUE;
            for (int k = 0; k < works.length; k += 2) {
                long dx = Math.max(0, Math.max(x0 - works[k], works[k] - (x0 + tile - 1))), dy = Math.max(0, Math.max(y0 - works[k + 1], works[k + 1] - (y0 + tile - 1)));
                least = Math.min(least, dx * dx + dy * dy);
            }
            bound[i] = new long[] { least, i };
        }
        Arrays.sort(bound, Comparator.<long[]>comparingLong(a -> a[0]).thenComparingLong(a -> a[1]));
        if (tr != null && tr.empty == null) tr.empty = new java.util.BitSet(n);
        sc.nearestTo(works);
        for (long[] b : bound) {
            if (b[0] >= sc.pickSq) break;   // no spot of this tile or a later one is nearer than the one kept
            int i = (int) b[1];
            if (tr != null && tr.empty.get(i)) continue;
            long tx = order[2 * i], ty = order[2 * i + 1];
            if (cover(land.grid().cover(5, tx, ty)) == NONE) continue;
            if (sc.island && landmass != landmasses.home() && Arrays.binarySearch(sc.world.idsNear(tx, ty), landmass) < 0) continue;
            boolean looked = sc.look(tx, ty, true);
            if (tr != null && (!looked || !(sc.unsteady || sc.pruned || sc.first != null))) tr.empty.set(i);
        }
        if (tr != null) tr.used = true;
        return sc.pick;
    }

    /**
     * The shore plots of harbour h's works, flat {x, y, ...} in the order laid: the works CityShore.harbours() counts to h - each on h's
     * landmass within the reach of h's first work's shore plot that no harbour opened before h (`all`: harbours()'s answer) has within its
     * own. That is harbours()'s rule asked of what it returned; MapCheck 9c holds the count to Harbour.works().
     */
    long[] harbourPlots(CityShore.Harbour h, List<CityShore.Harbour> all) {
        World world = World.of(worldKey);
        long r = Math.max(1, harbourReach), reachSq = r * r;
        List<CityShore.Harbour> before = all.subList(0, Math.max(0, all.indexOf(h)));
        List<long[]> in = new ArrayList<>();
        for (CityShore.Work w : shore.works()) {
            long[] s = w.shorePlot();
            long dx = s[0] - h.x(), dy = s[1] - h.y();
            if (dx * dx + dy * dy > reachSq) continue;
            int lm = landmasses == null ? ANY_LANDMASS : workLandmass(world, w);
            if (lm != h.landmass()) continue;
            boolean earlier = false;
            for (CityShore.Harbour g : before) {
                long gx = s[0] - g.x(), gy = s[1] - g.y();
                if (g.landmass() == lm && gx * gx + gy * gy <= reachSq) {
                    earlier = true;
                    break;
                }
            }
            if (!earlier) in.add(s);
        }
        long[] out = new long[2 * in.size()];
        for (int i = 0; i < in.size(); i++) {
            out[2 * i] = in.get(i)[0];
            out[2 * i + 1] = in.get(i)[1];
        }
        return out;
    }

    /** The tiles of harbour h's reach, as pairs (tx, ty) in a flat array: a tile whose square lies within HARBOUR_REACH of its first work's shore plot, the nearest that plot first (the tile's middle's distance, then its row and column). */
    private long[] harbourTiles(CityShore.Harbour h) {
        int tile = World.TILE;
        long r = harbourReach, tx0 = Math.floorDiv(h.x() - r, tile), tx1 = Math.floorDiv(h.x() + r, tile), ty0 = Math.floorDiv(h.y() - r, tile), ty1 = Math.floorDiv(h.y() + r, tile);
        List<long[]> in = new ArrayList<>();
        for (long ty = ty0; ty <= ty1; ty++) {
            for (long tx = tx0; tx <= tx1; tx++) {
                long dx = Math.max(0, Math.max(tx * tile - h.x(), h.x() - (tx * tile + tile - 1))), dy = Math.max(0, Math.max(ty * tile - h.y(), h.y() - (ty * tile + tile - 1)));
                if (dx * dx + dy * dy > r * r) continue;
                long mx = tx * tile + tile / 2 - h.x(), my = ty * tile + tile / 2 - h.y();
                in.add(new long[] { mx * mx + my * my, ty, tx });
            }
        }
        in.sort(Comparator.<long[]>comparingLong(a -> a[0]).thenComparingLong(a -> a[1]).thenComparingLong(a -> a[2]));
        long[] out = new long[2 * in.size()];
        for (int i = 0; i < in.size(); i++) {
            out[2 * i] = in.get(i)[2];
            out[2 * i + 1] = in.get(i)[1];
        }
        return out;
    }

    /**
     * A harbour opened: the first work on a coast, or a second once the first has none left in its reach. The owned tiles nearest
     * the founding site first (across the districts), each tile's first spot (the near-the-ring one when it has it) a candidate
     * for a shore, until CityShore.HARBOUR_CANDIDATES shores - each at least a reach from the one before - are weighed or the
     * tiles within three reaches of the nearest candidate's are; the best by harbourScore() is the work's place, the first
     * among equals the nearest. A second harbour's candidates lie at least HARBOUR_APART from the first's first work. The
     * search is whole every time (it is not asked more than twice a coast), and counts the tiles it looks at as the search of the
     * whole coast does (SEARCH_TILES_MOST). `coast`: the landmass whose harbours these are.
     */
    private CityShore.Work openHarbour(int t, List<long[]> mines, int landmass, List<CityShore.Harbour> all, int coast) {
        World world = World.of(worldKey);
        ShoreScan sc = new ShoreScan(t, mines, landmass, true);
        int tile = World.TILE;
        // The owned tiles of the districts nearest the site first, at most SEARCH_TILES_MOST of them.
        List<long[]> tiles = new ArrayList<>();
        for (District d : districts) {
            long tx0 = (baseDX + d.dx) * TILES_A_SIDE, ty0 = (baseDY + d.dy) * TILES_A_SIDE;
            for (int k = 0; k < TILES; k++) {
                long tx = tx0 + k % TILES_A_SIDE, ty = ty0 + k / TILES_A_SIDE;
                if (cover(land.grid().cover(5, tx, ty)) == NONE) continue;
                if (sc.island && landmass != landmasses.home() && Arrays.binarySearch(sc.world.idsNear(tx, ty), landmass) < 0) continue;
                double cx = tx * tile + tile / 2.0 - siteX, cy = ty * tile + tile / 2.0 - siteY;
                tiles.add(new long[] { Double.doubleToLongBits(cx * cx + cy * cy), ty, tx });
            }
            if (tiles.size() >= CityShore.SEARCH_TILES_MOST) break;
        }
        tiles.sort(Comparator.<long[]>comparingDouble(a -> Double.longBitsToDouble(a[0])).thenComparingLong(a -> a[1]).thenComparingLong(a -> a[2]));
        List<CityShore.Work> weighed = new ArrayList<>();
        CityShore.Work best = null;
        double bestScore = Double.MAX_VALUE, nearestAt = -1;
        long apartSq = (long) CityShore.HARBOUR_APART * CityShore.HARBOUR_APART, reachSq = (long) harbourReach * harbourReach;
        int looked = 0;
        for (long[] tl : tiles) {
            long tx = tl[2], ty = tl[1];
            double fromSite = Math.sqrt(Double.longBitsToDouble(tl[0]));
            if (nearestAt >= 0 && fromSite > nearestAt + 3.0 * harbourReach) break;
            if (++looked > CityShore.SEARCH_TILES_MOST) break;
            // A second harbour lies apart from the first: a tile whose farthest corner is within HARBOUR_APART of one is passed over, and so is a spot within it.
            boolean near = false;
            for (CityShore.Harbour h : all) {
                if (h.landmass() != coast) continue;
                long fx = Math.max(Math.abs(tx * tile - h.x()), Math.abs(tx * tile + tile - 1 - h.x())), fy = Math.max(Math.abs(ty * tile - h.y()), Math.abs(ty * tile + tile - 1 - h.y()));
                if (fx * fx + fy * fy < apartSq) near = true;
            }
            if (near) continue;
            if (!sc.look(tx, ty, false)) continue;
            CityShore.Work c = sc.near != null ? sc.near : sc.far;
            if (c == null) continue;
            long[] sp = c.shorePlot();
            boolean same = false;
            for (CityShore.Harbour h : all) {
                long dx = sp[0] - h.x(), dy = sp[1] - h.y();
                if (h.landmass() == coast && dx * dx + dy * dy < apartSq) same = true;
            }
            for (CityShore.Work o : weighed) {
                long[] os = o.shorePlot();
                long dx = sp[0] - os[0], dy = sp[1] - os[1];
                if (dx * dx + dy * dy < reachSq) same = true;
            }
            if (same) continue;
            if (nearestAt < 0) nearestAt = fromSite;
            weighed.add(c);
            double score = harbourScore(world, c);
            if (score < bestScore) {
                bestScore = score;
                best = c;
            }
            if (weighed.size() >= CityShore.HARBOUR_CANDIDATES) break;
        }
        return best;
    }

    /** MF1 test switch, true: a harbour's works keep off the spine arms' walks (worldWalks()). MapCheck 9b turns it off to show the fault. */
    static boolean keepWorldWalks = true;

    /** HB1 test switch (public for tools.HarbourRenders), true: a harbour's next work takes the spot nearest the harbour's works, so its quay grows along the shore; false: MF1's order (the tiles nearest its first work, the first spot of a tile). MapCheck 9c turns it off to show the fault. */
    public static boolean bundleHarbour = true;

    /**
     * The walks the world line reads (worldLine()), as {x, y, dx, dy}: from the end of each spine arm that has steps - the railway's
     * trunk and corridor arms (not its branches and sidings), the highways' of the home piece - along its heading, CityMap.WORLD_GAP
     * plots, while the city has a gateway. A work laid on one - its box, its verge or its quay, the plots CityShore.blocks() keeps
     * the runs off - reads as a plot the city does not own and ends the walk there: on a quay's water as "no edge", the line killed,
     * on a box's dry plot as an edge that is the work's. MF1 (2026-10-28): a harbour is not opened, and no work laid, on one.
     */
    List<long[]> worldWalks() {
        List<long[]> out = new ArrayList<>();
        if (runs.gateway() < 0) return out;
        for (CityRuns.Net n : new CityRuns.Net[] { runs.highways(), runs.rail() }) {
            if (!n.started) continue;
            for (CityRuns.Arm a : n.arms) {
                if (a.steps <= 0) continue;
                if (n.kind == CityRuns.RAILWAY && a.corridor >= CityRuns.BRANCH) continue;
                if (n.kind == CityRuns.HIGHWAYS && CityRuns.pieceOf(n, a) != 0) continue;
                out.add(new long[] { a.x, a.y, CityRuns.DX[a.head], CityRuns.DY[a.head] });
            }
        }
        return out;
    }

    /** Whether any plot of c's box, verge or quay lies on one of the walks (worldWalks(), as arrays). */
    private static boolean onAWalk(CityShore.Work c, long[][] walks) {
        long x0 = c.x0() - CityShore.CLEAR, y0 = c.y0() - CityShore.CLEAR, x1 = c.x0() + c.w() + CityShore.CLEAR, y1 = c.y0() + c.h() + CityShore.CLEAR;
        for (long[] w : walks) {
            for (int s = 1; s <= WORLD_GAP; s++) {
                long px = w[0] + w[2] * s, py = w[1] + w[3] * s;
                if ((px >= x0 && py >= y0 && px < x1 && py < y1) || c.quayAt(px, py)) return true;
            }
        }
        return false;
    }

    /**
     * What a shore costs as a harbour's, in plots of distance, the least the best: its distance from the founding site (the built
     * middle, where the freight yard stands), and a reach more for water open all round it (CityShore.HARBOUR_EXPOSED_PLOTS: the
     * share of the disc HARBOUR_SHELTER_PLOTS about its shore plot that is salt water, a cape above a half and a bay below), and
     * another for water less than HARBOUR_DEPTH_M deep HARBOUR_DEPTH_AT plots out.
     */
    double harbourScore(World world, CityShore.Work c) {
        long[] sp = c.shorePlot();
        double score = Math.hypot(sp[0] - siteX, sp[1] - siteY);
        int r = CityShore.HARBOUR_SHELTER_PLOTS, all = 0, water = 0;
        for (int dy = -r; dy <= r; dy += 4) {
            for (int dx = -r; dx <= r; dx += 4) {
                if (dx * dx + dy * dy > r * r) continue;
                all++;
                if (World.salt(world.terrainAt(sp[0] + dx, sp[1] + dy))) water++;
            }
        }
        score += CityShore.HARBOUR_EXPOSED_PLOTS * water / Math.max(1, all);
        long[] out = c.quayPlot(CityShore.HARBOUR_DEPTH_AT);
        if (world.depthAt(out[0], out[1]) < CityShore.HARBOUR_DEPTH_M) score += CityShore.HARBOUR_SHALLOW_PLOTS;
        return score;
    }

    /** Whether a work fits where c puts it, on the window's ground and runs from (wx0, wy0), ww a side: its box in one cell's interior on owned dry ground no run, mine or other work takes (and, since ET2, not steep: shoreSpot() reads steep ground as a mine's site), no highway beside it, and its quay all owned salt water. */
    private static boolean shoreFits(CityShore.Work c, int[] ground, byte[] fixed, long wx0, long wy0, int ww) {
        long cx = Math.floorDiv(c.x0(), World.TILE) * World.TILE, cy = Math.floorDiv(c.y0(), World.TILE) * World.TILE;
        if (c.x0() - cx < 1 || c.y0() - cy < 1 || c.x0() + c.w() > cx + World.TILE || c.y0() + c.h() > cy + World.TILE) return false;
        for (long y = c.y0() - CityShore.CLEAR; y < c.y0() + c.h() + CityShore.CLEAR; y++) {
            for (long x = c.x0() - CityShore.CLEAR; x < c.x0() + c.w() + CityShore.CLEAR; x++) {
                if (x < wx0 || y < wy0 || x >= wx0 + ww || y >= wy0 + ww) return false;
                int j = (int) ((y - wy0) * ww + (x - wx0));
                byte f = fixed[j];
                if (f == CityRuns.F_HIGHWAY || f == CityRuns.F_RAIL_OVER) return false;
                if (!c.holds(x, y)) continue;
                if (f != 0 || !CityRuns.dry(ground[j])) return false;
            }
        }
        for (int q = 1; q <= c.quay(); q++) {
            long[] at = c.quayPlot(q);
            if (at[0] < wx0 || at[1] < wy0 || at[0] >= wx0 + ww || at[1] >= wy0 + ww) return false;
            if (!World.salt(ground[(int) ((at[1] - wy0) * ww + (at[0] - wx0))])) return false;
        }
        return true;
    }

    /** Whether a work's box lies within TilePainter.REACH of its cell's ring on a side away from the sea: where an arterial runs when the cell is open. */
    static boolean nearRing(CityShore.Work c) {
        long cx = Math.floorDiv(c.x0(), World.TILE) * World.TILE, cy = Math.floorDiv(c.y0(), World.TILE) * World.TILE;
        int r = TilePainter.REACH;
        if (c.side() != 0 && c.y0() - cy <= r) return true;
        if (c.side() != 1 && cx + World.TILE - (c.x0() + c.w() - 1) <= r) return true;
        if (c.side() != 2 && cy + World.TILE - (c.y0() + c.h() - 1) <= r) return true;
        return c.side() != 3 && c.x0() - cx <= r;
    }

    /** Each district's works the shore holds, by its index and the shore's type: the works dealt to the districts holding their type in the map's order, so the rest are their plans' (kept against the shore and the counts). */
    private Map<District, int[]> shoreShare;
    private long shoreShareAt = Long.MIN_VALUE, shoreShareVersion = Long.MIN_VALUE;

    /** How many of district d's buildings of type t the shore holds. */
    int shoreOf(District d, int t) {
        int[] st = shoreTypes();
        long at = changes;
        if (shoreShare == null || shoreShareAt != at || shoreShareVersion != shore.version()) {
            shoreShare = new HashMap<>();
            shoreShareAt = at;
            shoreShareVersion = shore.version();
            for (int s = 0; s < st.length; s++) {
                int left = shore.count(st[s]);
                for (int i = 0; i < districts.size() && left > 0; i++) {
                    District owner = districts.get(i);
                    int take = Math.min(owner.counts[st[s]], left);
                    if (take > 0) shoreShare.computeIfAbsent(owner, key -> new int[st.length])[s] = take;
                    left -= take;
                }
            }
        }
        int[] share = shoreShare.get(d);
        if (share == null) return 0;
        for (int s = 0; s < st.length; s++) if (st[s] == t) return share[s];
        return 0;
    }

    /* =====================================================================
       THE OIL AT SEA (0.7.97, batch O13; docs/studies/spec-oil.md 2.12, the
       research's 3.3)

       The model's platforms and pipelines are on none of the city's dry
       ground (BuildingVisual.Type.sea()), so no district holds them: the game
       hands the map where they stand (Game's mapAtSea(), from sectors.Oil's
       records) and each tile draws what crosses it - a jacket on its field,
       its wells on their sea sites, its 500 m ring, a pipe from its field
       toward the founding site as far as its kilometres standing reach.
       ===================================================================== */

    /** A platform as the map draws it: its jacket's middle in plots, its wells, and the plots its wells stand on (each x << 32 | y). */
    public record Jacket(double x, double y, long wells, List<Long> wellPlots) { }

    /** A pipe as the map draws it: from its field's middle (x0, y0) toward the founding site, to (x1, y1), in plots - its kilometres standing. */
    public record Pipe(double x0, double y0, double x1, double y1) { }

    /** The railway as the map draws its yard: whether it carries goods, and the share of the track's wagon sets the fleet has standing. */
    public record RailPicture(boolean goodsByRail, double wagonShare) { }

    private RailPicture railPicture = new RailPicture(false, 0);

    /** The railway's picture, as the game last handed it. */
    public RailPicture railPicture() { return railPicture; }

    /** The whole wagon tracks a share of the fleet gives: its share of YARD_TRACKS, rounded to a whole track. */
    static int wagonTracksOf(double share) {
        return (int) Math.round(clamp(share, 0, 1) * TileRaster.YARD_TRACKS);
    }

    /** The railway's picture handed over by the game (Game.mapRail()); a change of goods or of the whole wagon tracks restamps the tiles. */
    public void railPicture(RailPicture r) {
        RailPicture now = r == null ? new RailPicture(false, 0) : r;
        if (now.equals(railPicture)) return;
        boolean goods = railPicture.goodsByRail();
        int tracks = wagonTracksOf(railPicture.wagonShare());
        railPicture = now;
        if (now.goodsByRail() != goods || wagonTracksOf(now.wagonShare()) != tracks) changes++;
    }

    private static double clamp(double v, double lo, double hi) {
        return Math.max(lo, Math.min(hi, v));
    }

    /* =====================================================================
       THE ISLAND RULE ON THE MAP (ET5, 2026-10-25)

       A city that owns ground on more than its home landmass is handed a
       picture of them by the game (Game.getLandmassPicture(), from
       Landmasses.picture()): its home, the landmasses it has linked, its
       sea terminals standing by template and landmass, and a stamp that moves
       with the linked set. It is null while the city owns nothing off home -
       every generated world, and every Earth city on one landmass - and then
       NOTHING IN THIS SECTION RUNS: each mask is skipped, and every stamp and
       version is what it was before ET5.

       WHY. The map knew no landmass. Ground the city had bought across a
       strait was owned dry ground to it, so its districts held room, place()
       dealt buildings there, the runs laid a net on it and the pieces joined
       it - though the model (LandManager's linked view) says no building
       stands on ground no port links, and a works stands on no field there.
       The map drew what the model had refused.

       THE MASK. A plot is MASKED when the world's landmass of it
       (World.tileLandmass()) is neither 0 (the sea, and a world with no
       landmasses), the home landmass, nor one the picture lists as linked: a
       plot of a landmass the picture does not list at all is masked, so a
       stale picture never unmasks ground that is new. Masked ground is still
       OWNED - the painter keeps tileOwnership(), and the view hatches it - but
       it is no room to anyone: not a district's free plot (measure()), not the
       plans' ground (planInputHere()), not the runs' (RunGround), not land to
       a piece (MapPieces.isLand()), and a field centred on it is no site to a
       works (tallySites(), by the one reader the model's gate shares,
       Landmasses.fieldLandmass()). The one exception is a sea terminal: its
       work stands on the shore of the landmass its count was placed for
       (shoreSpot(t, mines, L), laid per landmass by layShore()).

       WHEN THE PICTURE MOVES. A change of the linked set re-measures districts
       whose owned ground changes eligibility (landmassPicture()), builds the site index again, floods
       the pieces from the start and is folded into the sidecar's land stamp
       (writeSidecar()), so a sidecar written under another linked set is never
       read back. The terminals' counts move nothing but layShore().

       CL5's PIECES (docs/queue/CL5-notes.md; the ET5 design, 4): CL5's pieces
       stay CL5's, and ET5 only hides unlinked ground from them. Where the
       landmass and the pieces disagree, the case is answered where it is
       handled, as the design's table has it:
         A unowned land between two owned grounds, B fresh water up to 420 m,
           C fresh or shallow water up to 1,020 m, F a channel narrower than a
           cell: one landmass or two linked ones; unchanged (C a stuck net until
           ET6, as CL5 has it).
         D water of 1,020 to 1,440 m (Goeree), E deep water under 510 m, H water
           of 1,440 m or more: the unlinked side is masked, so it is never in
           a piece, and a piece never holds ground of a landmass that is not
           linked; where both sides are linked one piece may stand, and a net
           cannot cross salt (the arms stop at it: CityRuns.clear()) - ET5-C7.
         G a frayed islet in a sea cell: the model's rule for it (D2) gives it
           the nearest land cell's id through World.tileLandmass(); the map has
           no rule of its own.
         I a dry neck the layer splits: each plot takes its own cell's id, so
           the unlinked half is masked from the runs and the pieces and the
           runs stop at the edge.
         J an island holding only its port: masked - no piece, no weight, no
           net; its work stands on the island's shore and its count in a
           linked district (ET5-C3).
       ===================================================================== */

    /** The tiles whose masks are kept: 65,536 (a tile's mask is a reference, and a boolean array only for a tile holding masked ground). */
    static final int MASK_TILES_KEPT = 1 << 16;

    /** The landmasses as the game last handed them, or null while the city owns nothing off its home landmass. */
    private Landmasses.Picture landmasses;

    /** Which plots of a tile the island rule masks, for the picture held. */
    private final LinkedMask mask = new LinkedMask();

    /** The picture of the landmasses the game last handed over: null while the city is on one landmass. */
    public Landmasses.Picture landmassPicture() { return landmasses; }

    /** The picture's stamp, 0 for none: what a cache of anything the mask touches keys on. */
    private long linksStamp() { return landmasses == null ? 0 : landmasses.stamp(); }

    /**
     * The landmasses handed over by the game (Game.reconcileMap(), beside railPicture()). A new picture with the stamp the old
     * had changes nothing but the terminals it counts; one with another stamp - a landmass linked, the first ground bought off
     * home - measures the districts whose owned ground changes eligibility, drops the site index (the reconcile() that follows,
     * or the next ask for it, builds it again over the land as it then stands) and restamps the tiles.
     */
    public void landmassPicture(Landmasses.Picture p) {
        landmassPicture(p, false);
    }

    /** The same transition with the original full measurement pass available for an exactness check. */
    void landmassPicture(Landmasses.Picture p, boolean fullMeasure) {
        Landmasses.Picture before = landmasses;
        long was = linksStamp();
        landmasses = p;
        long now = linksStamp();
        if (was == now) return;
        mask.reset(p);
        if (!measured) return;
        List<CityLand.Purchase> bought = land.purchases();
        fullMeasure |= land.centreStamp() != centreSeen || bought.size() < purchasesSeen;
        List<CityLand.Purchase> pending = fullMeasure ? List.of() : bought.subList(purchasesSeen, bought.size());
        World world = fullMeasure ? null : World.of(worldKey);
        boolean checkLinks = world != null && world.hasLandmasses();
        int[] ids = checkLinks ? new int[TilePainter.PLOTS] : null;
        boolean[] owns = checkLinks ? new boolean[TilePainter.PLOTS] : null;
        for (District d : districts) {
            int own = ownership(d.dx, d.dy);
            // Match the old pass even before syncLand() sees a purchase or a site-only district first measures its ground.
            if (fullMeasure || extendsInto(d, pending) || own != NONE && (d.tileFree != null && d.tileSiteKey == null
                    || checkLinks && linkEligibilityChanged(d, own, world, before, ids, owns))) measureRoom(d, own);
            moved(d);
        }
        landVersion++;
        changes++;
        // ...the site index dropped and not built here: the game hands the picture over before reconcile(), whose syncLand() has yet to see the month's purchases and would tally them a second time over an index that already counted them; the next siteIndex() (reconcile()'s first thing after the land is caught up) counts every holding once.
        siteIndex = null;
        sortDistricts();
        if (pyramid != null) pyramid = new Pyramid(this);
    }

    /** A pending purchase reaches this existing district in the same half-open bounds syncLand() uses. */
    private boolean extendsInto(District d, List<CityLand.Purchase> pending) {
        long x0 = (baseDX + d.dx) * DISTRICT, y0 = (baseDY + d.dy) * DISTRICT;
        for (CityLand.Purchase purchase : pending) {
            LandParcel offer = purchase.offer();
            if (offer.getX1() > offer.getX0() && offer.getY1() > offer.getY0()
                    && offer.getX1() > x0 && offer.getX0() < x0 + DISTRICT
                    && offer.getY1() > y0 && offer.getY0() < y0 + DISTRICT) return true;
        }
        return false;
    }

    /** A tile's nearby ids include every nonzero plot id. Read exact ids and ownership only for tiles that could change. */
    private boolean linkEligibilityChanged(District d, int own, World world, Landmasses.Picture before, int[] ids, boolean[] owns) {
        long tx0 = (baseDX + d.dx) * TILES_A_SIDE, ty0 = (baseDY + d.dy) * TILES_A_SIDE;
        for (int k = 0; k < TILES; k++) {
            long tx = tx0 + k % TILES_A_SIDE, ty = ty0 + k / TILES_A_SIDE;
            int tile = own == ALL ? ALL : cover(land.grid().cover(5, tx, ty));
            if (tile == NONE) continue;
            boolean near = false;
            for (int id : world.idsNear(tx, ty)) {
                if (linkedLandmass(before, id) != linkedLandmass(id)) { near = true; break; }
            }
            if (!near) continue;
            world.tileLandmass(tx, ty, ids);
            if (tile == SOME) tileOwnership(tx, ty, owns);
            for (int i = 0; i < TilePainter.PLOTS; i++) {
                if ((tile == ALL || owns[i]) && linkedLandmass(before, ids[i]) != linkedLandmass(ids[i])) return true;
            }
        }
        return false;
    }

    /** Whether a landmass is one the picture lets the city's buildings stand on: 0 (the sea), home and the linked ids. */
    private boolean linkedLandmass(int id) {
        return linkedLandmass(landmasses, id);
    }

    private static boolean linkedLandmass(Landmasses.Picture picture, int id) {
        return picture == null || id == 0 || id == picture.home() || Arrays.binarySearch(picture.linked(), id) >= 0;
    }

    /** A plot's landmass as the map reads it, 0 (no landmass) as home: the id a terminal's shore plot is laid for. The map has no rule of its own for a frayed islet (CL5's case G): it is the world's, World.landmassAt(). */
    private int landmassOfShorePlot(World world, long x, long y) {
        int id = world.landmassAt(x, y);
        return id == 0 && landmasses != null ? landmasses.home() : id;
    }

    /** Whether a dry plot whose landmass is `id` (World.tileLandmass()) is on `landmass`, 0 read as home - the test a terminal's search puts to every plot. */
    private boolean onLandmass(int id, int landmass) {
        return (id == 0 && landmasses != null ? landmasses.home() : id) == landmass;
    }

    /**
     * Which plots of each tile are masked, kept for the picture held: the plots whose landmass the picture does not link. A
     * tile whose window of cells (World.idsNear()) holds no unlinked id has no mask and costs one read, once; a tile with
     * masked plots keeps a boolean a plot (true = masked). Cleared whenever the linked set moves.
     */
    private final class LinkedMask {
        private Landmasses.Picture p;
        private final Map<Long, boolean[]> tiles = new LinkedHashMap<>(1024, 0.75f, true) {
            @Override protected boolean removeEldestEntry(Map.Entry<Long, boolean[]> e) { return size() > MASK_TILES_KEPT; }
        };
        private final boolean[] NONE = new boolean[0];
        private final int[] ids = new int[TilePainter.PLOTS];

        void reset(Landmasses.Picture picture) {
            p = picture;
            tiles.clear();
        }

        private boolean unlinkedNear(World w, long tx, long ty) {
            for (int id : w.idsNear(tx, ty)) if (!linkedLandmass(id)) return true;
            return false;
        }

        /** A dry sample has its cell's id. Keep the tile window's veto at the projection rim. */
        boolean masksDryPlot(World w, long x, long y) {
            return p != null && !linkedLandmass(w.landmassOfPlot(x, y)) && unlinkedNear(w, x >> 5, y >> 5);
        }

        /** The mask of tile (tx, ty), a boolean a plot in rows (true = masked), or null when no plot of it is masked or there is no picture. */
        boolean[] of(long tx, long ty) {
            if (p == null) return null;
            long k = (tx << 20) | ty;
            boolean[] m = tiles.get(k);
            if (m == null) {
                m = NONE;
                World w = World.of(worldKey);
                if (unlinkedNear(w, tx, ty)) {
                    w.tileLandmass(tx, ty, ids);
                    boolean[] got = null;
                    for (int i = 0; i < TilePainter.PLOTS; i++) {
                        if (linkedLandmass(ids[i])) continue;
                        if (got == null) got = new boolean[TilePainter.PLOTS];
                        got[i] = true;
                    }
                    if (got != null) m = got;
                }
                tiles.put(k, m);
            }
            return m == NONE ? null : m;
        }
    }

    /** Which plots of tile (tx, ty) the city owns and may build on: tileOwnership() less the plots the island rule masks (ET5; all of it while the city is on one landmass). */
    public void buildableOwnership(long tx, long ty, boolean[] out) {
        tileOwnership(tx, ty, out);
        if (landmasses == null) return;
        boolean[] m = mask.of(tx, ty);
        if (m == null) return;
        for (int i = 0; i < TilePainter.PLOTS; i++) if (m[i]) out[i] = false;
    }

    /** Whether the city owns ground in district (dx, dy) that the island rule masks: such a district stays on the map with no room, so the shore reaches it. */
    private boolean holdsMasked(int dx, int dy) {
        boolean[] own = new boolean[TilePainter.PLOTS];
        for (int k = 0; k < TILES; k++) {
            long tx = (baseDX + dx) * TILES_A_SIDE + k % TILES_A_SIDE, ty = (baseDY + dy) * TILES_A_SIDE + k / TILES_A_SIDE;
            if (cover(land.grid().cover(5, tx, ty)) == NONE) continue;
            boolean[] m = mask.of(tx, ty);
            if (m == null) continue;
            tileOwnership(tx, ty, own);
            for (int i = 0; i < TilePainter.PLOTS; i++) if (m[i] && own[i]) return true;
        }
        return false;
    }

    /** The freight station's yard, {x0, y0, w, h} in world plots: the yard nearest the rail main arm's end (spec 4.2; CityRuns.freightStation()); null for none. */
    public long[] freightStation() {
        worldLines();   // the main arm the station is nearest to is found by the lines (FX2); cached, so it costs nothing twice
        return runs.freightStation();
    }

    /** The oil at sea: its jackets and pipes. */
    public record AtSea(List<Jacket> jackets, List<Pipe> pipes) {
        /** None. */
        public static final AtSea NONE = new AtSea(List.of(), List.of());
    }

    private AtSea atSea = AtSea.NONE;

    /** The oil at sea, as the game last handed it. */
    public AtSea atSea() { return atSea; }

    /** The oil at sea handed over by the game (Game.mapAtSea()); a change restamps the tiles it crosses. */
    public void atSea(AtSea a) {
        AtSea now = a == null ? AtSea.NONE : a;
        if (now.equals(atSea)) return;
        atSea = now;
        atSeaMoves++;
        changes++;
    }

    /** How many times the oil at sea was handed over changed (atSea()): what a tile's key (tileKey(), batch UP5) holds the sea's plots, rings and pipes against. */
    private long atSeaMoves;

    /** The oil at sea over tile (px0, py0)'s plots, into its inputs: the jackets' and wells' plots, the rings and pipes that may cross it. */
    private void atSeaInto(long px0, long py0, TilePainter.Input in) {
        if (atSea.jackets().isEmpty() && atSea.pipes().isEmpty()) return;
        int tile = World.TILE;
        double r = TilePainter.RING_PLOTS + 1;
        for (Jacket j : atSea.jackets()) {
            long jx0 = Math.round(j.x()) - TilePainter.JACKET_PLOTS / 2, jy0 = Math.round(j.y()) - TilePainter.JACKET_PLOTS / 2;
            for (long y = jy0; y < jy0 + TilePainter.JACKET_PLOTS; y++) {
                for (long x = jx0; x < jx0 + TilePainter.JACKET_PLOTS; x++) {
                    if (x >= px0 && y >= py0 && x < px0 + tile && y < py0 + tile) in.sea[(int) ((y - py0) * tile + (x - px0))] = TilePainter.JACKET;
                }
            }
            for (long w : j.wellPlots()) {
                long x = w >> 32, y = (int) w;
                if (x >= px0 && y >= py0 && x < px0 + tile && y < py0 + tile && in.sea[(int) ((y - py0) * tile + (x - px0))] == 0) {
                    in.sea[(int) ((y - py0) * tile + (x - px0))] = TilePainter.WELL;
                }
            }
            if (j.x() + r >= px0 && j.y() + r >= py0 && j.x() - r < px0 + tile && j.y() - r < py0 + tile) in.addRing(j.x() - px0, j.y() - py0);
        }
        for (Pipe p : atSea.pipes()) {
            if (Math.max(p.x0(), p.x1()) < px0 || Math.max(p.y0(), p.y1()) < py0 || Math.min(p.x0(), p.x1()) >= px0 + tile
                    || Math.min(p.y0(), p.y1()) >= py0 + tile) continue;
            in.addPipe(p.x0() - px0, p.y0() - py0, p.x1() - px0, p.y1() - py0);
        }
    }

    /* =====================================================================
       LONG BRIDGES ON THE MAP (ET6, 2026-10-26; docs/studies/spec-earth2-terrain.md 6.5 and 6.6)

       A long bridge is an order in the model (a Highway, Rail or Road Bridge of
       up to 36 km over fresh water or shallow sea, linking two landmasses). Once
       it STANDS the game hands the map the standing ones, as it hands the
       landmasses (Game.reconcileMap() beside landmassPicture()): each a
       BridgeRun, its kind and the plots of its path where the heading changes,
       the two landings (dry ground) first and last. The map reads the model;
       the model never reads the map. With NO bridge handed (null or empty: every
       generated world, and every Earth city that has bought none) NOTHING IN
       THIS SECTION RUNS - no runs line, no stamp, no sidecar byte is other than
       it was before ET6 (decision D19: the default playtest's trace holds).

       WHAT THE MAP DOES WITH ONE (CityRuns' LONG BRIDGES has the rest):
         - the runs lay it whole: a highway bridge's plots are the highways' and a
           rail bridge's the railway's, from landing to landing, never grown,
           taken back or moved, and not counted in the nets' plots;
         - the plans keep it clear: its plots are in the runs a plan is drawn
           from (CityRuns.fill(): a road bridge's as a reserve), so no building,
           field or yard is placed on its landings or its deck, and a plan whose
           frame it crosses is drawn again (frameHash()). What stood on a plot
           before the bridge came stays, as under a highway laid later (THE RUNS
           DATED, H4); what comes after goes round it;
         - the painter draws it as it draws any run over water: TilePainter's
           bridge flag from the water under the plot, TileRaster's deck; a road
           bridge as a paved street (streetAt(), fillInput()).

       WHEN. bridgePicture() only notes the list; the laying is the month's, in
       layRuns() (reconcile(), inside the journal of the runs: the districts a
       bridge touches are dated like any plot the runs lay), at canonical() and
       at readSidecar(). The list's stamp is folded into the sidecar's land
       stamp, so a sidecar written under another list - or none - is not read
       back; into the runs' version, so the plans and views kept against it
       are drawn again; and into the frame hash of every district a bridge
       lies in.
       ===================================================================== */

    /**
     * One long bridge that stands, as the model hands it to the map (ET6): its kind (ROAD, HIGHWAY or RAIL) and the plots of its path
     * where its heading changes, x0, y0, x1, y1, ... in world plot coordinates. The first and the last are the two landings (dry
     * ground); every step between them is one of the eight headings, a straight leg a run of equal steps from one corner to the
     * next; the plots between the landings are water (fresh, or shallow sea), mostly not the city's. Equal when the kind and the
     * corners are.
     */
    public record BridgeRun(int kind, long[] corners) {
        /** A street-sized deck that belongs to no net... */
        public static final int ROAD = 0;
        /** ...a highway's, which joins the highways... */
        public static final int HIGHWAY = 1;
        /** ...and the railway's. */
        public static final int RAIL = 2;

        @Override public boolean equals(Object o) {
            return o instanceof BridgeRun b && b.kind == kind && Arrays.equals(b.corners, corners);
        }

        @Override public int hashCode() {
            return 31 * kind + Arrays.hashCode(corners);
        }

        @Override public String toString() {
            return "BridgeRun[kind=" + kind + ", corners=" + Arrays.toString(corners) + "]";
        }
    }

    /** The bridges as the game last handed them, in any order; empty while the city has none. */
    private List<BridgeRun> bridgeRuns = List.of();

    /** Their stamp (CityRuns.stampOf()), 0 for none: what a cache of anything the bridges touch keys on. */
    private long bridgeStamp;

    /** A road bridge's plot as a plan's street code: paved, half a plot wide (a street's surface, so that its deck shows beside it), a cell's street, no bridge bit - the painter reads the water under it. */
    static final byte ROAD_BRIDGE_STREET = (byte) (DistrictPlan.PAVED | (1 << TilePainter.S_WIDTH_SHIFT));

    /** The long bridges as the game last handed them: empty while the city has none. */
    public List<BridgeRun> bridgePicture() { return bridgeRuns; }

    /** The bridges' stamp, 0 for none; the same bridges in another order are the same stamp. */
    public long bridgeStamp() { return bridgeStamp; }

    /**
     * The long bridges that stand, handed over by the game (Game.reconcileMap(), beside landmassPicture()); null or empty for none. A
     * list with the stamp of the one held (the same bridges, in any order) changes nothing. One that differs is noted here and laid at
     * the month's layRuns() - inside reconcile()'s journal, so the plans' history dates it like any plot the runs lay.
     */
    public void bridgePicture(List<BridgeRun> runs) {
        long now = CityRuns.stampOf(runs);
        if (now == bridgeStamp) return;
        bridgeRuns = runs == null ? List.of() : java.util.Collections.unmodifiableList(new ArrayList<>(runs));
        bridgeStamp = now;
    }

    /** The bridges noted laid on the runs, if they are not: true when they moved. */
    private boolean applyBridges() {
        return runs.bridgeStamp() != bridgeStamp && runs.setBridges(bridgeRuns);
    }

    /** A road bridge's plots on the tile whose first plot is (px0, py0), as the street the plan draws none on: paved and whole, the deck under it the painter's. */
    private void roadBridgesInto(long px0, long py0, TilePainter.Input in) {
        int tile = World.TILE;
        if (!runs.bridgeNear(CityRuns.BRIDGE_ROAD, px0, py0, tile, tile)) return;
        for (int y = 0; y < tile; y++) {
            for (int x = 0; x < tile; x++) {
                int i = y * tile + x;
                if ((in.street[i] & TilePainter.S_KIND) == DistrictPlan.NONE && runs.onBridge(CityRuns.BRIDGE_ROAD, px0 + x, py0 + y)) in.street[i] = ROAD_BRIDGE_STREET;
            }
        }
    }

    /* =====================================================================
       THE SEA ROUTES (0.7.97, batch O13; spec-roads-and-ports.md 4.1)

       Each terminal's route out to the world, found on the sea's grid and
       pulled straight (SeaRoutes) from its quay's end: kept, not saved, and
       found away from the screen's thread (RoutesJob), as a district's plan
       is.

       FOUND ONCE (SL1, 2026-10-28; Jerus: "late cities thats probably the
       thing that slows down stuff the most"). A terminal's route joins a lane
       of those before it (SeaRoutes' shared lanes), so the routes are found
       at the city's radius rounded up to a multiple of SeaRoutes.REFIND_M
       (SeaRoutes.band(): never below the radius) and kept while that band
       holds and the berths they were found for are still the shore's first
       ones: a terminal laid is routed alone, onto the routes kept
       (SeaRoutes.extend()), one taken drops its own and those after it, a new
       band finds them all again. Whether they are still the city's is a
       stamp - the shore, its version and the band - and no berth is read or
       hashed, so the screen's thread asks it every frame (seaRoutesIfFound())
       at no cost in them; the berths are compared once, by routesJob(). The
       lanes the screen draws (SeaLanes) are made with the routes and kept
       with them.
       ===================================================================== */

    /** The routes found, the lanes drawn of them, and the berths they were found for (the shore's, in the order laid). */
    private List<BoatSchedule.Route> routes;
    private SeaLanes lanes;
    private List<BoatSchedule.Berth> routesBerths;
    /** What they were found at: the world, the site and the radius's band (routesKeyNow()). */
    private long routesKey = Long.MIN_VALUE;
    /** The shore and its version the berths were read from: while both hold, the berths are the same. */
    private CityShore routesShore;
    private long routesShoreVersion;

    /** The city's radius for the offing, in plots: the farthest corner of its owned box from the founding site. */
    double cityRadius() {
        double[] b = ownedBox();
        double most = 0;
        for (double x : new double[] { b[0], b[2] + 1 }) for (double y : new double[] { b[1], b[3] + 1 }) most = Math.max(most, Math.hypot(x, y));
        return most;
    }

    /** What the routes are found at: the world, the founding site and the city's radius's band (SeaRoutes.band()). No berth is read. */
    private long routesKeyNow() {
        return World.mix(World.mix(seed ^ siteX * 31 ^ siteY) ^ Double.doubleToLongBits(SeaRoutes.band(cityRadius())));
    }

    /** Whether the routes kept are the city's: found, the shore and its version those they were read from, the band the same. O(1). */
    private boolean routesCurrent() {
        return routes != null && routesShore == shore && routesShoreVersion == shore.version() && routesKey == routesKeyNow();
    }

    /** The routes now, found here when they are not (a harness's way; the view hands a RoutesJob to its worker). */
    public List<BoatSchedule.Route> seaRoutes() {
        RoutesJob j = routesJob();
        if (j != null) {
            j.run();
            adoptRoutes(j);
        }
        return routes;
    }

    /** The routes when they are found and current, else null: the screen's thread, which never finds them itself. */
    public List<BoatSchedule.Route> seaRoutesIfFound() {
        return routesCurrent() ? routes : null;
    }

    /** The lanes of the routes now (SeaLanes), found here when they are not. */
    public SeaLanes seaLanes() {
        seaRoutes();
        return lanes;
    }

    /** The lanes when the routes are found and current, else null: the screen's thread. */
    public SeaLanes seaLanesIfFound() {
        return routesCurrent() ? lanes : null;
    }

    /** The berths' routes found away from the screen's thread: what they are found from, copied here, and the routes already found for the berths' first ones. */
    public static final class RoutesJob implements Runnable {
        final long key, seed, siteX, siteY;
        /** The world the routes are found on (0.7.115). */
        final World.Key world;
        /** The shore and its version the berths were read from: the routes are the city's only while they hold. */
        final CityShore shore;
        final long shoreVersion;
        final List<BoatSchedule.Berth> berths;
        /** The routes of the berths' first ones that are kept (SeaRoutes.extend()). */
        final List<BoatSchedule.Route> kept;
        final double radius;
        private volatile SeaRoutes.Found found;
        private volatile SeaLanes lanes;

        RoutesJob(long key, World.Key world, CityShore shore, long shoreVersion, List<BoatSchedule.Berth> berths,
                  List<BoatSchedule.Route> kept, long siteX, long siteY, double radius) {
            this.key = key;
            this.seed = world.seed();
            this.world = world;
            this.shore = shore;
            this.shoreVersion = shoreVersion;
            this.berths = List.copyOf(berths);
            this.kept = List.copyOf(kept);
            this.siteX = siteX;
            this.siteY = siteY;
            this.radius = radius;
        }

        @Override public void run() {
            if (found != null) return;
            SeaRoutes.Found f = SeaRoutes.extend(World.of(world), kept, berths, siteX, siteY, radius);
            lanes = SeaLanes.of(f.routes());
            found = f;
        }

        /** Whether it has run. */
        public boolean done() { return found != null; }

        /** What it found, with how many berths it searched and how many joined a lane; null before it has run. */
        public SeaRoutes.Found found() { return found; }

        /** How many routes it was handed, those kept. */
        public int kept() { return kept.size(); }
    }

    /**
     * The job that finds the routes now, or null when they are current. The berths now are read and compared with
     * those the routes were found for: the routes of their common prefix are kept for the job to route the rest onto.
     * When the berths are the same only the shore's other works moved (a tank farm), and the stamp is taken again.
     */
    public RoutesJob routesJob() {
        long k = routesKeyNow();
        List<BoatSchedule.Berth> now = shore.berths(types);
        int keep = 0;
        if (routes != null && routesKey == k) {
            int most = Math.min(routesBerths.size(), now.size());
            while (keep < most && routesBerths.get(keep).equals(now.get(keep))) keep++;
            if (keep == now.size() && keep == routesBerths.size()) {
                routesShore = shore;
                routesShoreVersion = shore.version();
                return null;
            }
        }
        return new RoutesJob(k, worldKey, shore, shore.version(), now, keep > 0 ? routes.subList(0, keep) : List.of(), siteX, siteY,
                SeaRoutes.band(cityRadius()));
    }

    /** A job run: its routes kept when they are still the city's. True when kept. */
    public boolean adoptRoutes(RoutesJob j) {
        if (j == null || !j.done() || j.key != routesKeyNow() || j.shore != shore || j.shoreVersion != shore.version()) return false;
        routes = j.found.routes();
        lanes = j.lanes;
        routesBerths = j.berths;
        routesKey = j.key;
        routesShore = shore;
        routesShoreVersion = j.shoreVersion;
        return true;
    }

    /* =====================================================================
       A TILE'S INPUTS FOR THE PAINTER
       ===================================================================== */

    /** The district holding tile (tx, ty), or null. */
    public District districtOfTile(long tx, long ty) {
        return districtAt(key((int) (Math.floorDiv(tx, TILES_A_SIDE) - baseDX), (int) (Math.floorDiv(ty, TILES_A_SIDE) - baseDY)));
    }

    /** The tile in district d at its column and row of tiles (tile = row x 8 + column), from world tile (tx, ty). */
    static int tileIn(long tx, long ty) {
        return (int) (Math.floorMod(ty, TILES_A_SIDE) * TILES_A_SIDE + Math.floorMod(tx, TILES_A_SIDE));
    }

    /** A tile's buildings by type id as its district's plan draws them (0.7.88; the deal's until 0.7.87), packed ones among them: into out, zeros where no district is. */
    public void tileCounts(long tx, long ty, int[] out) {
        Arrays.fill(out, 0);
        District d = districtOfTile(tx, ty);
        if (d == null) return;
        Drawn dr = drawnOf(d);
        int k = tileIn(tx, ty);
        if (dr != null && dr.boxes[k] != null) for (int b : dr.boxes[k]) if (b >>> BOX_TYPE_SHIFT < out.length) out[b >>> BOX_TYPE_SHIFT]++;
        int[][] pk = packedIn(d);
        if (pk != null && pk[k] != null) for (int b : pk[k]) if (b >>> BOX_TYPE_SHIFT < out.length) out[b >>> BOX_TYPE_SHIFT]++;
    }

    /* =====================================================================
       WHAT STANDS WHERE (UX5, 2026-11-30; docs/queue/UX5.md)

       The map's card and its lit sets ask which buildings the map draws and
       where. Each is read off what the painter draws from - the district's
       plan and its band's packing, the yards, the works on the shore, the
       mines and wells on their sites - and nothing is planned for it: a
       district whose plan is not drawn answers that it is not, and the asker
       reads it again once its tiles are. MapHooksCheck holds it against the
       painter's own buildings, plot for plot.

       BY THE TILE (REV-UX5, 2026-11-30). A frame and a pointer ask every few
       milliseconds, so neither may cost what the city is: a district's
       buildings are counted and handed out a tile at a time off its plan as it
       stands (standOf()), and what no district's plan holds - the yards, the
       shore's works, the mines and wells on their sites, the oil at sea - is
       indexed by the tiles it reaches over (Apart), once a change of what it
       is read from, counted there by its types and made into a Standing only
       when it is outlined. Until then every frame with a set lit and
       every move over a building walked every yard and every work of the
       city, the types' table with each, and gathered every building in view
       before it knew whether it could outline them.
       ===================================================================== */

    /** A building as the map draws it: its type's id and its box in plots, w x h from (x, y); one on a deposit's sites is a box a site, the site's square. */
    public record Standing(int type, long x, long y, int w, int h) {
        /** Whether a plot is in its box. */
        public boolean holds(long px, long py) { return px >= x && py >= y && px < x + w && py < y + h; }
    }

    /** What the readers below have read since the map was made: the boxes looked at, the buildings made of them, the times the yards and the shore's works were indexed, and the times a district's sites or the oil at sea were. */
    private long boxesRead, buildingsMade, apartBuilds, siteBuilds;

    /** {boxes looked at, buildings made of them, times the yards and the shore's works were indexed, times a district's sites or the oil at sea were} by the readers of what stands where, cumulative: for MapHooksCheck. */
    long[] standCounts() { return new long[] { boxesRead, buildingsMade, apartBuilds, siteBuilds }; }

    /** A district's square's first plot. */
    public long[] originOf(District d) { return new long[] { (baseDX + d.dx) * DISTRICT, (baseDY + d.dy) * DISTRICT }; }

    /** The districts that count any building of the types wanted, or have sites worked by one, in the map's order: what the far view tints. Not where their buildings are drawn: a plan carries what it cannot hold to the next, and a band packs the rest (standOf() reads that). The screen's thread. */
    public List<District> districtsWith(boolean[] wanted) {
        if (!sitedPlaced) placeSited(totals());
        int[] ids = new int[wanted.length];
        int n = 0;
        for (int t = 0; t < wanted.length; t++) if (wanted[t]) ids[n++] = t;
        List<District> out = new ArrayList<>();
        for (District d : districts) {
            boolean any = false;
            for (int i = 0; i < n && !any; i++) any = ids[i] < d.counts.length && d.counts[ids[i]] > 0;
            if (any || sitesOf(d, wanted) > 0) out.add(d);
        }
        return out;
    }

    /** How many buildings of the types wanted a district counts (a works on several sites once, in its first site's district). */
    public static long countOf(District d, boolean[] wanted) {
        long n = 0;
        for (int t = Math.min(wanted.length, d.counts.length) - 1; t >= 0; t--) if (wanted[t]) n += d.counts[t];
        return n;
    }

    /** How many of a district's sites a works of the types wanted is on: a works on several sites is on each, and is counted by its first one's district alone (countOf()). */
    public static long sitesOf(District d, boolean[] wanted) {
        long n = 0;
        for (int[] run : d.siteRuns) {
            if (run == null) continue;
            for (int a = 0; a + 2 < run.length; a += 3) if (run[a + 1] >= 0 && run[a + 1] < wanted.length && wanted[run[a + 1]]) n += run[a + 2];
        }
        return n;
    }

    /** A district's buildings as the map draws them, a tile at a time (row x 8 + column): its plan's boxes and its band's packing as they stood when it was handed out. standOf() hands out the same one while neither has moved. */
    public static final class Stand {
        private final CityMap map;
        private final int[][] boxes, packed;
        private final long x0, y0;

        private Stand(CityMap map, int[][] boxes, int[][] packed, long[] from) {
            this.map = map;
            this.boxes = boxes;
            this.packed = packed;
            x0 = from[0];
            y0 = from[1];
        }

        /** How many buildings of the types wanted stand on a tile. */
        public int count(int tile, boolean[] wanted) { return count(boxes, tile, wanted) + count(packed, tile, wanted); }

        private int count(int[][] from, int tile, boolean[] wanted) {
            if (from == null || from[tile] == null) return 0;
            map.boxesRead += from[tile].length;
            int n = 0;
            for (int b : from[tile]) {
                int type = b >>> BOX_TYPE_SHIFT;
                if (type < wanted.length && wanted[type]) n++;
            }
            return n;
        }

        /** Those buildings, into out. */
        public void into(int tile, boolean[] wanted, List<Standing> out) {
            into(boxes, tile, wanted, out);
            into(packed, tile, wanted, out);
        }

        private void into(int[][] from, int tile, boolean[] wanted, List<Standing> out) {
            if (from == null || from[tile] == null) return;
            map.boxesRead += from[tile].length;
            for (int b : from[tile]) {
                int type = b >>> BOX_TYPE_SHIFT;
                if (type < wanted.length && wanted[type]) out.add(made(tile, b));
            }
        }

        /** The building of a type on a plot of a tile, or null. */
        private Standing at(int tile, int type, long x, long y) {
            Standing s = at(boxes, tile, type, x, y);
            return s != null ? s : at(packed, tile, type, x, y);
        }

        private Standing at(int[][] from, int tile, int type, long x, long y) {
            if (from == null || from[tile] == null) return null;
            map.boxesRead += from[tile].length;
            long px = x - left(tile), py = y - top(tile);
            for (int b : from[tile]) {
                if (b >>> BOX_TYPE_SHIFT != type) continue;
                long dx = px - (b & 31), dy = py - ((b >> 5) & 31);
                if (dx >= 0 && dy >= 0 && dx <= ((b >> 10) & 31) && dy <= ((b >> 15) & 31)) return made(tile, b);
            }
            return null;
        }

        private long left(int tile) { return x0 + (tile % TILES_A_SIDE) * World.TILE; }
        private long top(int tile) { return y0 + (tile / TILES_A_SIDE) * World.TILE; }

        private Standing made(int tile, int b) {
            map.buildingsMade++;
            return new Standing(b >>> BOX_TYPE_SHIFT, left(tile) + (b & 31), top(tile) + ((b >> 5) & 31), ((b >> 10) & 31) + 1, ((b >> 15) & 31) + 1);
        }
    }

    /** District d's buildings by the tile, its sites' apart (sitesIn()): `was` itself while what it was read from stands, and null while d's plan is not drawn - what was read of it last is then the asker's to keep. The screen's thread. */
    public Stand standOf(District d, Stand was) {
        if (!planned(d)) return null;
        Drawn plan = drawn.get(d);
        int[][] boxes = plan == null ? null : plan.boxes, packed = packedIn(d);
        return was != null && was.boxes == boxes && was.packed == packed ? was : new Stand(this, boxes, packed, originOf(d));
    }

    /** The mines and wells of the types wanted on the sites of district d's ground, a box a site, into out. The screen's thread. */
    public void sitesIn(District d, boolean[] wanted, List<Standing> out) { sitesOn(d, null).all(wanted, out); }

    /** District d's buildings of the types wanted, its sites' too, into out: false, and nothing added, while its plan is not drawn. The screen's thread. */
    public boolean standingIn(District d, boolean[] wanted, List<Standing> out) {
        Stand s = standOf(d, null);
        if (s == null) return false;
        for (int tile = 0; tile < TILES; tile++) s.into(tile, wanted, out);
        sitesIn(d, wanted, out);
        return true;
    }

    /**
     * Buildings no district's plan holds, by the tiles each reaches over: a tile's are counted by their types with none of them made,
     * and each is made once, when it is asked for. Its boxes stand as they were read; its maker hands out another when they move.
     */
    public static final class Apart {
        private final CityMap map;
        /** What it was read from: another is made when that is no longer the one that stands. */
        private final Object from;
        /** A district's sites: the version of it and the sites' generation they were read at, so one held on to is known without its list. */
        private long version, gen = -1;
        private int n;
        private int[] types = new int[8], ws = new int[8], hs = new int[8];
        private long[] xs = new long[8], ys = new long[8];
        private Standing[] made = new Standing[8];
        /** How many of each type. */
        private int[] ofType = new int[0];
        /** A tile's boxes: how many, then each one's place in the lists above. */
        private final Map<Long, int[]> byTile = new HashMap<>();

        private Apart(CityMap map, Object from) {
            this.map = map;
            this.from = from;
        }

        private void add(int type, long x, long y, int w, int h) {
            if (type < 0) return;
            if (n == types.length) {
                types = Arrays.copyOf(types, 2 * n);
                ws = Arrays.copyOf(ws, 2 * n);
                hs = Arrays.copyOf(hs, 2 * n);
                xs = Arrays.copyOf(xs, 2 * n);
                ys = Arrays.copyOf(ys, 2 * n);
                made = Arrays.copyOf(made, 2 * n);
            }
            types[n] = type;
            xs[n] = x;
            ys[n] = y;
            ws[n] = w;
            hs[n] = h;
            if (type >= ofType.length) ofType = Arrays.copyOf(ofType, type + 1);
            ofType[type]++;
            for (long ty = tileOf(y); ty <= tileOf(y + h - 1); ty++) {
                for (long tx = tileOf(x); tx <= tileOf(x + w - 1); tx++) {
                    long k = key((int) tx, (int) ty);
                    int[] here = byTile.get(k);
                    if (here == null) byTile.put(k, here = new int[3]);
                    else if (here[0] + 1 == here.length) byTile.put(k, here = Arrays.copyOf(here, 2 * here.length));
                    here[++here[0]] = n;
                }
            }
            n++;
        }

        private static long tileOf(long plot) { return Math.floorDiv(plot, (long) World.TILE); }

        private static boolean wants(boolean[] wanted, int type) { return type < wanted.length && wanted[type]; }

        /** Whether it holds any of the types wanted. */
        public boolean any(boolean[] wanted) {
            for (int t = Math.min(wanted.length, ofType.length) - 1; t >= 0; t--) if (wanted[t] && ofType[t] > 0) return true;
            return false;
        }

        /**
         * Of the types wanted on a tile, how many: {that reach over it, whose first column is this tile's, whose first row is, whose
         * both are}. A view counts each once, on the first of its tiles the box reaches over: the last of the four, in the view's first
         * row the second, in its first column the third and in its corner the first. Null where no box of any type is.
         */
        public int[] count(long tx, long ty, boolean[] wanted) {
            int[] here = byTile.get(key((int) tx, (int) ty));
            if (here == null) return null;
            map.boxesRead += here[0];
            int[] out = new int[4];
            for (int i = 1; i <= here[0]; i++) {
                int b = here[i];
                if (!wants(wanted, types[b])) continue;
                boolean column = tileOf(xs[b]) == tx, row = tileOf(ys[b]) == ty;
                out[0]++;
                if (column) out[1]++;
                if (row) out[2]++;
                if (column && row) out[3]++;
            }
            return out;
        }

        /** Those of the types wanted that reach over a tile, into out. */
        public void into(long tx, long ty, boolean[] wanted, List<Standing> out) {
            int[] here = byTile.get(key((int) tx, (int) ty));
            if (here == null) return;
            map.boxesRead += here[0];
            for (int i = 1; i <= here[0]; i++) if (wants(wanted, types[here[i]])) out.add(made(here[i]));
        }

        /** All of the types wanted, into out. */
        private void all(boolean[] wanted, List<Standing> out) {
            map.boxesRead += n;
            for (int b = 0; b < n; b++) if (wants(wanted, types[b])) out.add(made(b));
        }

        /** The one of a type on a plot, or null. */
        private Standing at(int type, long x, long y) {
            int[] here = byTile.get(key((int) tileOf(x), (int) tileOf(y)));
            if (here == null) return null;
            map.boxesRead += here[0];
            for (int i = 1; i <= here[0]; i++) {
                int b = here[i];
                if (types[b] == type && x >= xs[b] && y >= ys[b] && x < xs[b] + ws[b] && y < ys[b] + hs[b]) return made(b);
            }
            return null;
        }

        private Standing made(int b) {
            if (made[b] == null) {
                map.buildingsMade++;
                made[b] = new Standing(types[b], xs[b], ys[b], ws[b], hs[b]);
            }
            return made[b];
        }
    }

    private Apart apart;
    private long apartAt = Long.MIN_VALUE;

    /** The railway's yards and the works on the shore, worked out again only when the map has changed (changes()). The screen's thread. */
    public Apart apart() {
        if (apart != null && apartAt == changes) return apart;
        Apart now = new Apart(this, null);
        List<long[]> yards = runs.yards();
        for (int i = 0; i < yards.size(); i++) {
            long[] y = yards.get(i);
            now.add(yardTypeOf(i), y[0], y[1], (int) y[2], (int) y[3]);
        }
        for (CityShore.Work w : shore.works()) now.add(w.type(), w.x0(), w.y0(), w.w(), w.h());
        apartBuilds++;
        apart = now;
        apartAt = changes;
        return now;
    }

    /** Each district's sites (sitesOn()) as they were last asked for, as many as the lists they are read from are kept. */
    private final Map<Long, Apart> siteBoxes = new LinkedHashMap<>(SITE_LISTS_KEPT * 2, 0.75f, true) {
        @Override protected boolean removeEldestEntry(Map.Entry<Long, Apart> e) { return size() > SITE_LISTS_KEPT; }
    };

    /** The mines and wells on the sites of district d's ground, a box a site: a site is under a tile across and is its middle's district's, so it may reach a tile past the district. The same one while the district's list of sites stands: `was`, the one handed out last, with the list not asked for. The screen's thread. */
    public Apart sitesOn(District d, Apart was) {
        if (was != null && was.version == d.version && was.gen == siteGen) return was;
        Apart now = sitesOn(d.dx, d.dy);
        now.version = d.version;
        now.gen = siteGen;
        return now;
    }

    private Apart sitesOn(int dx, int dy) {
        List<DrawnSite> list = siteList(dx, dy);
        Apart got = siteBoxes.get(key(dx, dy));
        if (got != null && got.from == list) return got;
        Apart now = new Apart(this, list);
        for (DrawnSite s : list) now.add(s.mine, s.x0, s.y0, (int) (s.x1 - s.x0 + 1), (int) (s.y1 - s.y0 + 1));
        siteBuilds++;
        siteBoxes.put(key(dx, dy), now);
        return now;
    }

    private Apart seaBoxes;
    private int seaJacket, seaWell;

    /** The platforms' jackets and their wells, which stand on the water and in no district, as the types given (-1 for none asked): the same one while the oil at sea stands. The screen's thread. */
    public Apart atSeaApart(int jacket, int well) {
        if (seaBoxes != null && seaBoxes.from == atSea && seaJacket == jacket && seaWell == well) return seaBoxes;
        Apart now = new Apart(this, atSea);
        for (Jacket j : atSea.jackets()) {
            now.add(jacket, (long) Math.floor(j.x()), (long) Math.floor(j.y()), 1, 1);
            if (well >= 0) for (long plot : j.wellPlots()) now.add(well, plot >> 32, (int) plot, 1, 1);
        }
        siteBuilds++;
        seaJacket = jacket;
        seaWell = well;
        seaBoxes = now;
        return now;
    }

    /** The yards and the shore's works of the types wanted, all of the city's, into out. The screen's thread. */
    public void standingApart(boolean[] wanted, List<Standing> out) { apart().all(wanted, out); }

    /** The building of a type that stands on a plot, as the map draws it, or null: no such building there, or the plans about it not drawn. Its own tile's boxes are looked at and no others. The screen's thread. */
    public Standing standingAt(int type, long x, long y) {
        if (type < 0) return null;
        long tx = Math.floorDiv(x, World.TILE), ty = Math.floorDiv(y, World.TILE);
        Standing apart = apart().at(type, x, y);
        if (apart != null) return apart;
        District d = districtOfTile(tx, ty);
        if (d == null) return null;
        Stand stand = standOf(d, null);
        Standing got = stand == null ? null : stand.at(tileIn(tx, ty), type, x, y);
        if (got != null) return got;
        if (type >= types.length || types[type] == null || types[type].site() == null) return null;
        // A site's square is listed with the district its middle lies in, and may reach over its edge: its neighbours' are asked too, its own only once its plan is drawn.
        for (int b = -1; b <= 1; b++) {
            for (int a = -1; a <= 1; a++) {
                if (a == 0 && b == 0 && stand == null) continue;
                Standing site = sitesOn(d.dx + a, d.dy + b).at(type, x, y);
                if (site != null) return site;
            }
        }
        return null;
    }

    /** Which of a tile's plots the city owns: a tile owned wholly or not at all in one test (the grid's cover at level 5), the rest from the grid's leaves under it (spec-grid 2.4). */
    public void tileOwnership(long tx, long ty, boolean[] out) {
        int own = cover(land.grid().cover(5, tx, ty));
        if (own != SOME) {
            Arrays.fill(out, 0, TilePainter.PLOTS, own == ALL);
            return;
        }
        land.grid().tileFlags(tx, ty, out);
    }

    /**
     * Everything the painter needs for tile (tx, ty), into in: its ground,
     * what the city owns of it, and from its district's plan (0.7.88; the
     * deal's counts and road plots until 0.7.87) the streets through it and
     * every building's box on it, the city's highways and railway through it,
     * and the sites on it with their states and the mines standing on them.
     * Its plan is made here when it is not current (drawnOf()): the view asks
     * only for a tile whose plans are (tileReady()). Since 0.7.64 nothing is
     * drawn that the model does not have.
     */
    public void tileInput(long tx, long ty, TilePainter.Input in) {
        World w = World.of(worldKey);
        w.tileTerrain(tx, ty, in.terrain);
        w.tileRelief(tx, ty, in.relief);
        fillInput(tx, ty, in);
    }

    /** ...with the tile's ground given (a view keeps it: MapTiles.terrain(), batch J4; its relief too since MWT1, null for FLAT) rather than read from the world. */
    public void tileInput(long tx, long ty, TilePainter.Input in, byte[] terrain, byte[] relief) {
        System.arraycopy(terrain, 0, in.terrain, 0, TilePainter.PLOTS);
        if (relief != null) System.arraycopy(relief, 0, in.relief, 0, TilePainter.PLOTS);
        else Arrays.fill(in.relief, 0, TilePainter.PLOTS, World.FLAT);
        fillInput(tx, ty, in);
    }

    /** The districts a tile's picture is drawn from (0.7.88): those of the tiles about it - its own, the ones whose plans lay the street on its first column or row (west, north, north-west) and those its edges look across to (the streets and runs just beyond it). */
    public List<District> tileDistricts(long tx, long ty) {
        List<District> out = new ArrayList<>(4);
        for (int b = -1; b <= 1; b++) {
            for (int a = -1; a <= 1; a++) {
                District d = districtOfTile(tx + a, ty + b);
                if (d != null && !out.contains(d)) out.add(d);
            }
        }
        return out;
    }

    /** Whether tile (tx, ty) paints without planning: every plan it is drawn from current (planned()). The screen's thread. */
    public boolean tileReady(long tx, long ty) {
        for (District d : tileDistricts(tx, ty)) if (!planned(d)) return false;
        return true;
    }

    /** tileKey()'s fixed mark for a district whose plan is not kept drawn. */
    private static final long NO_PLAN = 0x4E4F504C414EL;

    /** The scratch flags tileKey() reads a part-owned tile's ownership into. */
    private final boolean[] keyFlags = new boolean[TilePainter.PLOTS];

    /**
     * A key of everything tileInput() reads for tile (tx, ty) (batch UP5): equal keys, equal inputs, so equal MapTiles.stamp()s, and a view
     * that holds a picture against it asks fillInput() for nothing (ui/MapView.paint(): a tile whose picture's key held is not read again,
     * only to find its stamp unmoved). Worked out from what each input is read from, never from the inputs filled in, in a few lookups:
     * - what the city owns of the tile (the grid's cover at level 5; a part-owned tile's plots);
     * - its plans (the tile's district and those of the tiles about it, tileDistricts(): the streets of its ring, the avenues, the curves, its
     *   buildings' boxes and sidings come from them): each one's kept plan (Drawn.digest(): what the painter reads of it - not its link's stamp, which a plan drawn again for a neighbour's edge keeps with other streets, and not which plan it is, which one drawn again to the same streets has lost), its
     *   version, and where it has anything of its band's packing (Pack.digestOf(): an edge district's buildings packed in its ground, the streets laid to them);
     * - the railway's bends on it (trainBends: made of the runs, the yards' types, the wagons and every plan's sidings, which is why they
     *   are read, not their inputs);
     * - the whole map's, tileWorldKey(): the runs (CityRuns.version() - their stretches, hub, ramps, main line, yards, bridges and the
     *   highways' bends all come of it - and whether the highways reach a street), the ground their reserves are found over, the shore's
     *   works, the railway's picture, the oil at sea, the site lists' generation (siteGen) and the yards' types. This is the COARSE grain,
     *   by design: a month that lays a run, a work on the shore or a pipe at sea moves every tile's key, as the stamps were all read then.
     * Only a tile whose plans are drawn (tileReady()) has a key that means anything: a plan not kept is a fixed mark.
     */
    public long tileKey(long tx, long ty) {
        long[] p = tileKeyParts(tx, ty);
        long h = World.mix(seed ^ World.mix(tx * 0x9E3779B97F4A7C15L ^ ty));
        for (long part : p) h = World.mix(h ^ part);
        return h;
    }

    /** The four parts tileKey() folds, in order (a harness's: which of them moved when a key did): what the city owns of the tile, its plans', the railway's bends on it, and the whole map's (tileWorldKey()). */
    long[] tileKeyParts(long tx, long ty) {
        long owned = cover(land.grid().cover(5, tx, ty));
        if (owned == SOME) {
            land.grid().tileFlags(tx, ty, keyFlags);
            for (int i = 0; i < keyFlags.length; i += 64) {
                long w = 0;
                for (int b = 0; b < 64; b++) if (keyFlags[i + b]) w |= 1L << b;
                owned = World.mix(owned ^ w ^ i);
            }
        }
        // The plans of the districts the nine tiles about it lie in (tileDistricts(), a column and a row of districts at most two each), summed,
        // so the order they are met in does not matter.
        long dxA = Math.floorDiv(tx - 1, TILES_A_SIDE), dxB = Math.floorDiv(tx + 1, TILES_A_SIDE);
        long dyA = Math.floorDiv(ty - 1, TILES_A_SIDE), dyB = Math.floorDiv(ty + 1, TILES_A_SIDE);
        long plans = 0;
        for (long dy = dyA; dy <= dyB; dy++) {
            for (long dx = dxA; dx <= dxB; dx++) {
                District d = districtAt(key((int) (dx - baseDX), (int) (dy - baseDY)));
                if (d == null) continue;
                Drawn dr = drawn.get(d);
                long e = World.mix(d.key ^ (dr == null ? NO_PLAN : dr.digest()));
                e = World.mix(e ^ d.version);
                // ...and its band's packing where it has anything of it (an edge district's buildings packed in its ground, the streets laid to them).
                Pack pk = packs.get(band(d.chainIndex));
                if (pk != null && (pk.boxes.containsKey(d) || pk.laid.containsKey(d))) e = World.mix(e ^ pk.digestOf(d) ^ 0x45444745L);
                plans += e;
            }
        }
        // The railway's bends that reach it: kept with the routes, which are made first.
        trainRoutes();
        long bendsHere = 0;
        List<DrawnBend> bends = trainBends.get(bendKey(tx, ty));
        if (bends != null) for (DrawnBend db : bends) bendsHere = World.mix(bendsHere ^ db.hashCode());
        return new long[] { owned, plans, bendsHere, tileWorldKey() };
    }

    /** The part of tileKey() that is the whole map's and not a tile's: see tileKey(). */
    private long tileWorldKey() {
        long h = World.mix(0x54494C4557L ^ runs.version());
        h = World.mix(h ^ (runs.highwaysReach() ? 1L : 0L));
        h = World.mix(h ^ runs.groundVersion());
        h = World.mix(h ^ shore.version() * 0x9E3779B97F4A7C15L ^ shore.works().size());
        h = World.mix(h ^ (railPicture.goodsByRail() ? 1L : 0L) ^ ((long) wagonTracksOf(railPicture.wagonShare()) << 8));
        h = World.mix(h ^ atSeaMoves);
        h = World.mix(h ^ siteGen);
        // A yard's type is the model's sequence of terminal types by their counts (yardTypeOf()).
        for (int t : terminalTypes()) h = World.mix(h ^ have[t] ^ ((long) t << 40));
        return h;
    }

    /** The jobs that make tile (tx, ty)'s plans current (planJobs()), in order; empty when they are. The screen's thread. */
    public List<Job> tileJobs(long tx, long ty) {
        List<Job> out = new ArrayList<>();
        for (District d : tileDistricts(tx, ty)) out.addAll(planJobs(d));
        return out;
    }

    /**
     * The street a plan draws on world plot (x, y) (TilePainter's S_ codes):
     * the district's own; on its first column or row the district west or
     * north of it (or north-west, at its corner) lays the same plot as its
     * frame's margin - a SEAM (DistrictPlan.SEAMS) where the other surfaces
     * it - so the surfaced code wins; a seam laid by a district that does not
     * surface it, with no surfaced street under it, is a track (star RD1-1).
     */
    byte streetAt(long x, long y) {
        return streetAt(x, y, new HashMap<>());
    }

    /** ...the plans looked up through `seen`, by district key (null for none), which it fills. */
    private byte streetAt(long x, long y, Map<Long, Drawn> seen) {
        return streetAt(x, y, seen, true);
    }

    /**
     * ...and, `plan` false, from the plans in `seen` alone, a district missing there having none: the trips' way (FR9), which
     * plans nothing. One method and no lookup object made a call (FR9's first cut passed a lambda a plot, and the far node over
     * Rotterdam, which reads every plot of every tile through here, took twice main's time at the gate).
     */
    private byte streetAt(long x, long y, Map<Long, Drawn> seen, boolean plan) {
        long dxl = Math.floorDiv(x, DISTRICT), dyl = Math.floorDiv(y, DISTRICT);
        int lx = (int) (x - dxl * DISTRICT), ly = (int) (y - dyl * DISTRICT);
        int ddx = (int) (dxl - baseDX), ddy = (int) (dyl - baseDY);
        byte best = 0;
        boolean seam = false;
        for (int c = 0; c < 4; c++) {
            int ox = c == 1 || c == 3 ? -1 : 0, oy = c >= 2 ? -1 : 0;
            if ((ox < 0 && lx != 0) || (oy < 0 && ly != 0)) continue;
            long dk = key(ddx + ox, ddy + oy);
            Drawn dr = drawnAt(dk, seen, plan);
            if (dr == null) continue;
            byte b;
            if (ox == 0 && oy == 0) b = plan ? dr.codeAt(lx, ly) : dr.codeBase(lx, ly);
            else if (oy == 0) b = dr.east == null ? 0 : dr.east[ly];
            else if (ox == 0) b = dr.south == null ? 0 : dr.south[lx];
            else b = dr.east == null ? 0 : dr.east[DISTRICT];
            int kind = b & TilePainter.S_KIND;
            if (kind == DistrictPlan.NONE) continue;
            if (kind == DistrictPlan.SEAM) { seam = true; if (best == 0) best = b; continue; }
            if (kind == DistrictPlan.UNDER) { if (best == 0 || (best & TilePainter.S_KIND) == DistrictPlan.SEAM) best = b; continue; }
            return b;
        }
        if (seam && (best & TilePainter.S_KIND) == DistrictPlan.SEAM) return (byte) ((best & ~TilePainter.S_KIND & ~(3 << TilePainter.S_WIDTH_SHIFT)) | DistrictPlan.TRACK);
        // ET6: a road bridge's plot is a paved street where the plan draws none.
        if (best == 0 && runs.roadBridges() && runs.onBridge(CityRuns.BRIDGE_ROAD, x, y)) return ROAD_BRIDGE_STREET;
        return best;
    }

    /**
     * The plan drawn for the district keyed `dk`, looked up in `seen` once (a plan already seen is one lookup, a district with none is looked for
     * once) and, `plan` true, made and kept there when not seen: null for none.
     */
    private Drawn drawnAt(long dk, Map<Long, Drawn> seen, boolean plan) {
        Drawn dr = seen.get(dk);
        if (dr == null && !seen.containsKey(dk) && plan) {
            District d = districtAt(dk);
            dr = d == null ? null : drawnOf(d);
            seen.put(dk, dr);
        }
        return dr;
    }

    /**
     * What streetAt() answers for a plot inside its district's frame, off its first column and row (where no other district lays a code) and
     * with no road bridge to ask about (MF1: the ring of CROSS_REACH about a tile reads 1,152 plots a tile, which went to the map plot by plot;
     * a run of them in one district is read from its plan alone): the plan's code, a seam's as the track it is drawn as, none for no plan.
     * MapCheck's crossings section holds it to streetAt() on every plot of the ring.
     */
    private static byte interiorCode(Drawn dr, int lx, int ly) {
        if (dr == null) return 0;
        byte b = dr.codeAt(lx, ly);
        int kind = b & TilePainter.S_KIND;
        if (kind == DistrictPlan.NONE) return 0;
        if (kind == DistrictPlan.SEAM) return (byte) ((b & ~TilePainter.S_KIND & ~(3 << TilePainter.S_WIDTH_SHIFT)) | DistrictPlan.TRACK);
        return b;
    }

    /**
     * The avenues' marks on the tile at world plot (px0, py0) and the CROSS_REACH plots about it (batch CL4), into in.avenue and in.avenueRing,
     * and their origin when it lies near: each plan of the districts the ring reaches (seen, the plans looked up as streetAt() looks
     * them) lists the plots of its avenues (Drawn.avenue) and a plot is marked from any of them - both districts that share a plot
     * (a frame's east column and south row are the next district's first) lay it alike, so either's mark is the mark. A plan with
     * no avenue adds nothing, and a tile with none about it clears two arrays it did not fill.
     */
    private void fillAvenues(long px0, long py0, TilePainter.Input in, Map<Long, Drawn> seen) {
        in.clearAvenues();
        int reach = TilePainter.CROSS_REACH, tile = World.TILE, f = DistrictPlan.FRAME;
        long dxLo = Math.floorDiv(px0 - reach, DISTRICT), dxHi = Math.floorDiv(px0 + tile + reach - 1, DISTRICT);
        long dyLo = Math.floorDiv(py0 - reach, DISTRICT), dyHi = Math.floorDiv(py0 + tile + reach - 1, DISTRICT);
        for (long dyl = dyLo; dyl <= dyHi; dyl++) {
            for (long dxl = dxLo; dxl <= dxHi; dxl++) {
                long dk = key((int) (dxl - baseDX), (int) (dyl - baseDY));
                Drawn dr;
                if (seen.containsKey(dk)) dr = seen.get(dk);
                else {
                    District d = districtAt(dk);
                    dr = d == null ? null : drawnOf(d);
                    seen.put(dk, dr);
                }
                if (dr == null || dr.avenue == null) continue;
                long ox = dxl * DISTRICT - px0, oy = dyl * DISTRICT - py0;
                // The plots are listed in the frame's order, row by row: the rows the ring reaches are found by halving, the rest left unread.
                int rowLo = (int) Math.max(0, -reach - oy), rowHi = (int) Math.min(f - 1, tile + reach - 1 - oy);
                if (rowLo > rowHi) continue;
                int lo = 0, hi = dr.avenue.length, first = rowLo * f;
                while (lo < hi) {
                    int mid = (lo + hi) >>> 1;
                    if ((dr.avenue[mid] & ((1 << AVENUE_MARK_SHIFT) - 1)) < first) lo = mid + 1; else hi = mid;
                }
                for (int k = lo; k < dr.avenue.length; k++) {
                    int e = dr.avenue[k], q = e & ((1 << AVENUE_MARK_SHIFT) - 1);
                    if (q >= (rowHi + 1) * f) break;
                    long x = ox + q % f, y = oy + q / f;
                    if (x < -reach || x >= tile + reach) continue;
                    in.setAvenue((int) x, (int) y, e >>> AVENUE_MARK_SHIFT);
                }
            }
        }
        if (in.avenueMarks == 0) return;
        // ...and the origin the four arms run out from, the lattice node nearest the founding site (DistrictPlan's avSetup): given when it is about the tile.
        long gx = Math.floorDiv(siteX + DistrictPlan.LATTICE / 2, (long) DistrictPlan.LATTICE) * DistrictPlan.LATTICE - px0;
        long gy = Math.floorDiv(siteY + DistrictPlan.LATTICE / 2, (long) DistrictPlan.LATTICE) * DistrictPlan.LATTICE - py0;
        if (gx >= -reach - 1 && gy >= -reach - 1 && gx <= tile + reach && gy <= tile + reach) {
            in.avenueOx = (int) gx;
            in.avenueOy = (int) gy;
        }
    }

    /**
     * The curves that reach the tile at world plot (px0, py0) and the REACH plots about it (batch CL4, slice D), into the input's
     * curves: each plan of the districts the ring reaches (seen, looked up as fillAvenues() has them) lists its curves with the box
     * of their plots, and a curve whose box reaches the ring is handed over whole - its geometry moved to the tile's plots, so a
     * curve across a tile's edge or a district's seam is the same line on both sides - and its plots marked: CV_OWN on its own,
     * CV_END as well on its first and last, CV_BAND on those its band reaches. A plan with no curve adds nothing, and a tile with
     * none about it clears two arrays it did not fill.
     */
    private void fillCurves(long px0, long py0, TilePainter.Input in, Map<Long, Drawn> seen) {
        in.clearCurves();
        int reach = TilePainter.REACH, tile = World.TILE, f = DistrictPlan.FRAME;
        long dxLo = Math.floorDiv(px0 - reach, DISTRICT), dxHi = Math.floorDiv(px0 + tile + reach - 1, DISTRICT);
        long dyLo = Math.floorDiv(py0 - reach, DISTRICT), dyHi = Math.floorDiv(py0 + tile + reach - 1, DISTRICT);
        double[] moved = new double[0];
        for (long dyl = dyLo; dyl <= dyHi; dyl++) {
            for (long dxl = dxLo; dxl <= dxHi; dxl++) {
                long dk = key((int) (dxl - baseDX), (int) (dyl - baseDY));
                Drawn dr;
                if (seen.containsKey(dk)) dr = seen.get(dk);
                else {
                    District d = districtAt(dk);
                    dr = d == null ? null : drawnOf(d);
                    seen.put(dk, dr);
                }
                if (dr == null || dr.curves == null) continue;
                long ox = dxl * DISTRICT - px0, oy = dyl * DISTRICT - py0;
                for (DrawnCurve c : dr.curves) {
                    if (ox + c.x1 < -reach || ox + c.x0 >= tile + reach || oy + c.y1 < -reach || oy + c.y0 >= tile + reach) continue;
                    if (moved.length < c.geom.length) moved = new double[c.geom.length];
                    // A crescent's circle is moved by its centre alone; a shore's vertices, every one.
                    for (int g = 0; g < c.geom.length; g++) {
                        boolean xs = c.kind == DistrictPlan.Curve.CRESCENT ? g == 0 : (g & 1) == 0;
                        boolean ys = c.kind == DistrictPlan.Curve.CRESCENT ? g == 1 : (g & 1) == 1;
                        moved[g] = c.geom[g] + (xs ? ox : ys ? oy : 0);
                    }
                    in.addCurve(c.kind, c.radius, moved, c.geom.length);
                    for (int k = 0; k < c.plots.length; k++) {
                        int e = c.plots[k], q = e & (CURVE_BAND_BIT - 1);
                        long x = ox + q % f, y = oy + q / f;
                        if (x < -reach || x >= tile + reach || y < -reach || y >= tile + reach) continue;
                        int mark = k >= c.own ? TilePainter.Input.CV_BAND : TilePainter.Input.CV_OWN;
                        if (k == 0 || k == c.own - 1) mark |= TilePainter.Input.CV_END;
                        in.setCurvePlot((int) x, (int) y, mark);
                    }
                }
            }
        }
    }

    /** Everything tileInput() fills but the ground, which is in `in` already. */
    private void fillInput(long tx, long ty, TilePainter.Input in) {
        in.seed = seed;
        in.tx = tx;
        in.ty = ty;
        in.types = types;
        tileOwnership(tx, ty, in.owned);
        if (in.counts.length != types.length) in.counts = new int[types.length];
        in.clearBuildings();
        java.util.Arrays.fill(in.street, (byte) 0);
        java.util.Arrays.fill(in.fixed, (byte) 0);
        java.util.Arrays.fill(in.siding, (byte) 0);
        District d = districtOfTile(tx, ty);
        int k = tileIn(tx, ty);
        long px0 = tx * World.TILE, py0 = ty * World.TILE;
        // Its streets: its district's plan's, and on its first column and row its neighbours' where they lay them.
        Map<Long, Drawn> seen = new HashMap<>();
        Drawn own = d == null ? null : drawnOf(d);
        if (d != null) seen.put(d.key, own);
        boolean firstCol = Math.floorMod(tx, TILES_A_SIDE) == 0, firstRow = Math.floorMod(ty, TILES_A_SIDE) == 0;
        if (own != null && own.tiles[k] != null) Drawn.unpack(own.tiles[k], in.street);
        // ...and the streets laid to the buildings packed in its ground (MF1), where its plan lays none.
        if (own != null && own.laid != null && own.laid[k] != null) {
            byte[] l = own.laid[k];
            for (int i = 0; i < TilePainter.PLOTS; i++) if (in.street[i] == 0) in.street[i] = l[i];
        }
        if (firstCol || firstRow || own == null) {
            for (int y = 0; y < World.TILE; y++) {
                for (int x = 0; x < World.TILE; x++) {
                    if (!(firstCol && x == 0) && !(firstRow && y == 0) && own != null) continue;
                    in.street[y * World.TILE + x] = streetAt(px0 + x, py0 + y, seen);
                }
            }
        }
        // ET6: a road bridge's plots, a paved street where the plan draws none; the ring about the tile takes them from here and from streetAt().
        if (runs.roadBridges()) roadBridgesInto(px0, py0, in);
        // ...and just beyond its edges, north, east, south and west.
        for (int m = 0; m < World.TILE; m++) {
            in.beyond[m] = streetAt(px0 + m, py0 - 1, seen);
            in.beyond[World.TILE + m] = streetAt(px0 + World.TILE, py0 + m, seen);
            in.beyond[2 * World.TILE + m] = streetAt(px0 + m, py0 + World.TILE, seen);
            in.beyond[3 * World.TILE + m] = streetAt(px0 - 1, py0 + m, seen);
        }
        // ...and the ring about it (FX5): the street on every plot within CROSS_REACH of the tile, corners too, so a crossing on the tile's corner
        // is read whole. The tile's own plots are `street` and the plots just across its edges `beyond`; streetAt() gives the rest.
        int reach = TilePainter.CROSS_REACH, tile = World.TILE;
        boolean noBridges = !runs.roadBridges();
        long lastKey = Long.MIN_VALUE;
        Drawn lastDr = null;
        for (int y = -reach; y < tile + reach; y++) {
            boolean rowIn = y >= 0 && y < tile;
            for (int x = -reach; x < tile + reach; x++) {
                byte code;
                if (rowIn && x >= 0 && x < tile) code = in.street[y * tile + x];
                else if (y == -1 && x >= 0 && x < tile) code = in.beyond[x];
                else if (y == tile && x >= 0 && x < tile) code = in.beyond[2 * tile + x];
                else if (x == -1 && rowIn) code = in.beyond[3 * tile + y];
                else if (x == tile && rowIn) code = in.beyond[tile + y];
                else {
                    // Most of the ring lies in the interior of one district's frame, where the plan alone answers: its plan is looked up when the district changes.
                    long wx = px0 + x, wy = py0 + y, dxl = Math.floorDiv(wx, DISTRICT), dyl = Math.floorDiv(wy, DISTRICT);
                    int lx = (int) (wx - dxl * DISTRICT), ly = (int) (wy - dyl * DISTRICT);
                    if (lx == 0 || ly == 0 || !noBridges) code = streetAt(wx, wy, seen);
                    else {
                        long dk = key((int) (dxl - baseDX), (int) (dyl - baseDY));
                        if (dk != lastKey) {
                            lastKey = dk;
                            lastDr = drawnAt(dk, seen, true);
                        }
                        code = interiorCode(lastDr, lx, ly);
                    }
                }
                in.ring[TilePainter.crossIndex(x, y)] = code;
            }
        }
        // The avenues about it (batch CL4): the marks of the four 45-degree avenues the plans lay, on the tile and the ring about it.
        fillAvenues(px0, py0, in, seen);
        // ...and the curves (batch CL4, slice D): the crescents' arcs and the shore's streets that reach it, with the plots they are laid on and reach.
        fillCurves(px0, py0, in, seen);
        // The city's highways and track through it and the ring about it (0.7.89: the city's runs; THE NETWORK's plan's until
        // 0.7.88), their ramps and 45-degree stretches; its yards drawn over their track.
        int rw = World.TILE + 2;
        byte[] ringFixed = new byte[rw * rw], ringMarks = new byte[rw * rw];
        {
            // The main line's marks run from where the railway meets the world, so its arm is found first (FX2); cached.
            worldLines();
            runs.fill(px0 - 1, py0 - 1, rw, rw, ringFixed, ringMarks, false);
            for (int y = 0; y < World.TILE; y++) {
                for (int x = 0; x < World.TILE; x++) {
                    in.fixed[y * World.TILE + x] = ringFixed[(y + 1) * rw + x + 1];
                    in.marks[y * World.TILE + x] = ringMarks[(y + 1) * rw + x + 1];
                }
            }
            for (int m = 0; m < World.TILE; m++) {
                in.fixedBeyond[m] = ringFixed[m + 1];
                in.fixedBeyond[World.TILE + m] = ringFixed[(m + 1) * rw + rw - 1];
                in.fixedBeyond[2 * World.TILE + m] = ringFixed[(rw - 1) * rw + m + 1];
                in.fixedBeyond[3 * World.TILE + m] = ringFixed[(m + 1) * rw];
                in.marksBeyond[m] = ringMarks[m + 1];
                in.marksBeyond[World.TILE + m] = ringMarks[(m + 1) * rw + rw - 1];
                in.marksBeyond[2 * World.TILE + m] = ringMarks[(rw - 1) * rw + m + 1];
                in.marksBeyond[3 * World.TILE + m] = ringMarks[(m + 1) * rw];
            }
        }
        // The sidings its district's plan laid (batch FR7 slice 5, D14): on the tile, and as the runs' track is, just beyond its edges. A
        // siding keeps SIDING_EDGE plots from its frame's edge, so the tile's own district has every one the tile and its ring can see.
        if (own != null && own.siding != null) {
            int t = World.TILE, f = DistrictPlan.FRAME;
            int lx0 = (int) Math.floorMod(tx, TILES_A_SIDE) * t, ly0 = (int) Math.floorMod(ty, TILES_A_SIDE) * t;
            for (int e : own.siding) {
                int q = e & (SIDING_END_BIT - 1), x = q % f - lx0, y = q / f - ly0;
                boolean end = (e & SIDING_END_BIT) != 0;
                if (x >= 0 && y >= 0 && x < t && y < t) {
                    in.siding[y * t + x] = end ? TilePainter.SIDING_END : TilePainter.SIDING_PLOT;
                    if (end) in.marks[y * t + x] |= (byte) TilePainter.M_SHED;
                    continue;
                }
                int at = y == -1 && x >= 0 && x < t ? x : x == t && y >= 0 && y < t ? t + y : y == t && x >= 0 && x < t ? 2 * t + x : x == -1 && y >= 0 && y < t ? 3 * t + y : -1;
                if (at >= 0 && in.fixedBeyond[at] == 0) in.fixedBeyond[at] = TilePainter.RAIL;
            }
        }
        // The railway's bends that reach it (FX5), in the tile's plots, and the plots they replace: found with the trains' routes, which round the
        // same turns, so a car is on the rail it is drawn on.
        in.clearBends();
        trainRoutes();
        List<DrawnBend> bendsHere = trainBends.get(bendKey(tx, ty));
        if (bendsHere != null) {
            for (DrawnBend db : bendsHere) {
                TrackCurves.Bend b = db.bend();
                in.addBend(b.net(), b.x() - px0, b.y() - py0, b.ux(), b.uy(), b.vx(), b.vy(), b.r(), b.t(), db.doubled());
            }
        }
        // ...and the highways' (FX5 slice D): a 45-degree stretch's joints, which the tile draws as the carriageway along the arc.
        List<TrackCurves.Bend> highwayBendsHere = highwayBendsIn(tx, ty);
        if (highwayBendsHere != null) {
            for (TrackCurves.Bend b : highwayBendsHere) in.addBend(b.net(), b.x() - px0, b.y() - py0, b.ux(), b.uy(), b.vx(), b.vy(), b.r(), b.t(), false);
        }
        if (bendsHere != null || highwayBendsHere != null) in.markCurved();
        // The interchanges' reserves that reach it (batch FR7): the ground their loops are drawn on, once the highways are drawn at all.
        in.clearReserves();
        if (runs.highwaysReach()) {
            for (InterchangeGround.Site s : runs.reservesIn(px0, py0, World.TILE, World.TILE)) {
                if (!s.got()) continue;
                in.addReserve(s.kind(), s.stub(), (int) (s.x() - px0), (int) (s.y() - py0), (int) (s.x0() - px0), (int) (s.y0() - py0), s.w(), s.h());
            }
        }
        // The railway's picture over the tile: the freight station's yard, and whether its tracks have wagons standing.
        long[] station = freightStation();
        in.stationX = station == null ? Long.MIN_VALUE : station[0];
        in.stationY = station == null ? Long.MIN_VALUE : station[1];
        in.goodsByRail = railPicture.goodsByRail();
        in.wagonTracks = wagonTracksOf(railPicture.wagonShare());
        // Its buildings: its yards (0.7.89), its plan's boxes, and those packed at the city's edge (R7). (FX5 Y2) A yard is a building on
        // every tile its box reaches, its part there (the box clipped to the tile: a yard a unit train long spans two or three), counted
        // once, on the tile holding its first plot; and the tile is given the yard whole, its box in the tile's plots and the layout the
        // routes lay (yardLayoutOf()), which the raster draws clipped to the tile.
        int boxBits = (1 << BOX_TYPE_SHIFT) - 1;
        List<long[]> laidYards = runs.yards();
        in.clearYards();
        for (int yi = 0; yi < laidYards.size(); yi++) {
            long[] yd = laidYards.get(yi);
            if (yd[0] >= px0 + World.TILE || yd[1] >= py0 + World.TILE || yd[0] + yd[2] <= px0 || yd[1] + yd[3] <= py0) continue;
            int terminal = yardTypeOf(yi);
            if (terminal < 0) continue;
            int cx0 = (int) Math.max(0, yd[0] - px0), cy0 = (int) Math.max(0, yd[1] - py0);
            int cx1 = (int) Math.min(World.TILE, yd[0] + yd[2] - px0), cy1 = (int) Math.min(World.TILE, yd[1] + yd[3] - py0);
            int part = box(cx0, cy0, cx1 - cx0, cy1 - cy0, false);
            if (yd[0] >= px0 && yd[1] >= py0) in.addBuilding(part, terminal);
            else in.addBuildingPart(part, terminal);
            in.addYard((int) (yd[0] - px0), (int) (yd[1] - py0), (int) yd[2], (int) yd[3], terminal, yardLayoutOf(yi),
                    station != null && yd[0] == station[0] && yd[1] == station[1], yi >= runs.yardsActive());
        }
        if (own != null && own.boxes[k] != null) for (int b : own.boxes[k]) in.addBuilding(b & boxBits, b >>> BOX_TYPE_SHIFT);
        int[][] pk = packedIn(d);
        if (pk != null && pk[k] != null) for (int b : pk[k]) in.addBuilding(b & boxBits, b >>> BOX_TYPE_SHIFT);
        // The works on the shore (0.7.97): each box on the tile holding it (inside one cell's interior, as a yard), its quay's plots on the water.
        in.clearSea();
        for (CityShore.Work wk : shore.works()) {
            if (wk.x0() >= px0 && wk.y0() >= py0 && wk.x0() < px0 + World.TILE && wk.y0() < py0 + World.TILE) {
                in.addBuilding(box((int) (wk.x0() - px0), (int) (wk.y0() - py0), wk.w(), wk.h(), false), wk.type());
            }
            for (int q = 1; q <= wk.quay(); q++) {
                long[] at = wk.quayPlot(q);
                if (at[0] >= px0 && at[1] >= py0 && at[0] < px0 + World.TILE && at[1] < py0 + World.TILE) in.sea[(int) ((at[1] - py0) * World.TILE + (at[0] - px0))] = TilePainter.QUAY;
            }
        }
        atSeaInto(px0, py0, in);
        in.clearSites();
        int ddx = (int) (Math.floorDiv(tx, TILES_A_SIDE) - baseDX), ddy = (int) (Math.floorDiv(ty, TILES_A_SIDE) - baseDY);
        for (int b = -1; b <= 1; b++) {
            for (int a = -1; a <= 1; a++) {
                for (DrawnSite s : siteList(ddx + a, ddy + b)) {
                    if (s.x1 < px0 || s.x0 >= px0 + World.TILE || s.y1 < py0 || s.y0 >= py0 + World.TILE) continue;
                    in.addSite((int) (s.x0 - px0), (int) (s.y0 - py0), (int) (s.x1 - px0), (int) (s.y1 - py0),
                            s.kind, s.state, s.mine, (s.x0 << 32) | (s.y0 & 0xffffffffL));
                }
            }
        }
    }

    /** One site as the map draws it: its square of plots (inclusive), resource, state and the mine on it (-1 for none). */
    record DrawnSite(long x0, long y0, long x1, long y1, int kind, int state, int mine) { }

    private final Map<Long, List<DrawnSite>> siteLists = new LinkedHashMap<>(SITE_LISTS_KEPT * 2, 0.75f, true) {
        @Override protected boolean removeEldestEntry(Map.Entry<Long, List<DrawnSite>> e) { return size() > SITE_LISTS_KEPT; }
    };
    private final Map<Long, Long> siteListVersion = new HashMap<>();
    /** Beside siteListVersion (MSB1): for a kept list that asked other districts' runs to tell which of two sites on one box to keep, those districts' keys and the versions they had - the list is stale when one moved. */
    private final Map<Long, Map<Long, Long>> siteListConsulted = new HashMap<>();

    /** How many times the site lists were all let go because the holdings' states moved (reconcile(), forgetPainted()): a list is kept against its district's version and this, so is a stamp worked out from them (ownKey(), batch UP5). */
    private long siteGen;

    /**
     * The sites whose centres lie in district (dx, dy) - every resource's,
     * owned or not - each with its holding's state (its field's holding, the
     * one holding the field's centre, since 0.7.64) and, for the SITED
     * resources, the mine on it: in each holding, the first of its sites here
     * (in field order) carry the mines the district holds from that holding -
     * since 0.8.0 each slot's own, in the walk's order, each works on as many
     * sites as it takes (District.siteRuns). A box is listed once on the whole
     * map (MSB1, 2026-12-02): where two fields' sites round to one box, the
     * district of the one siteListWithRuns() keeps lists it, so a list that
     * asked a neighbour's runs to tell which to keep is kept against that
     * district's version too (siteListConsulted).
     */
    List<DrawnSite> siteList(int dx, int dy) {
        long k = key(dx, dy);
        District d = districtAt(k);
        long version = d == null ? -1 : d.version;
        List<DrawnSite> got = siteLists.get(k);
        Long seen = siteListVersion.get(k);
        if (got != null && seen != null && seen == version && consultedStand(k)) return got;
        if (d != null && !sitedPlaced) placeSited(totals());
        Map<Long, Long> consulted = new HashMap<>();
        List<DrawnSite> out = siteListWithRuns(dx, dy, f -> f.siteRuns, consulted);
        siteLists.put(k, out);
        siteListVersion.put(k, version);
        if (consulted.isEmpty()) siteListConsulted.remove(k); else siteListConsulted.put(k, consulted);
        siteListVersion.keySet().retainAll(siteLists.keySet());
        siteListConsulted.keySet().retainAll(siteLists.keySet());
        return out;
    }

    /**
     * Whether the districts a kept site list asked (siteListConsulted) are as they were: each still at the version the list saw, a district
     * that is not on the map at -1. True for a list that asked none. WHY (MSB1, 2026-12-02): the list tells which of two sites on one box to keep by
     * the works each carries, and a site centred in a neighbour carries the works that neighbour's runs give it.
     */
    private boolean consultedStand(long k) {
        Map<Long, Long> asked = siteListConsulted.get(k);
        if (asked == null) return true;
        for (Map.Entry<Long, Long> e : asked.entrySet()) {
            District d = districtAt(e.getKey());
            if ((d == null ? -1 : d.version) != e.getValue()) return false;
        }
        return true;
    }

    /**
     * One site the walk made (MSB1): the site as drawn, the district its centre lies in (dx, dy), the field site behind it - its field's cell and
     * index, its place k in the field - and its holding h (-1 for none). A site centred in another district (an edge) has no works here (mine -1).
     */
    private record Walked(DrawnSite site, int dx, int dy, int cell, int index, int k, int h) { }

    /** A box of plots, inclusive, as a key (MSB1). */
    private record SiteBox(long x0, long y0, long x1, long y1) { }

    /** The sites standing on one box, as the merge in siteListWithRuns() sees them (MSB1): the district's own, by their place in its walk, and those centred in another district. */
    private static final class SiteGroup {
        final List<Integer> own = new ArrayList<>();
        final List<Walked> edge = new ArrayList<>();
    }

    /** The order that picks the one site kept of those on a box (MSB1): a works first, then a holding, then the field site's own ids - an order of its own, never the walk's. */
    private static final Comparator<Walked> SITE_KEPT = Comparator.comparing((Walked w) -> w.site().mine() < 0)
            .thenComparing((Walked w) -> w.h() < 0).thenComparingInt((Walked w) -> w.site().kind())
            .thenComparingInt(Walked::cell).thenComparingInt(Walked::index).thenComparingInt(Walked::k);

    /** A box's first plot as one number: the key a site is told by in the painter (tileInput()) and, here, a hash's first look at a repeat. */
    private static long corner(long x0, long y0) { return (x0 << 32) | (y0 & 0xffffffffL); }

    /**
     * A district's sites before the merge (MSB1) - every site of the fields near it whose centre lies in it, with the district's own runs, as
     * siteList() listed them before MSB1: the harness's "before".
     */
    List<DrawnSite> sitesWalked(int dx, int dy) {
        District d = district(dx, dy);
        if (d != null && !sitedPlaced) placeSited(totals());
        List<DrawnSite> out = new ArrayList<>();
        for (Walked w : walkSites(dx, dy, d == null ? null : d.siteRuns, null)) out.add(w.site());
        return out;
    }

    /**
     * A district's sites from explicit runs (`runsOf` gives a district's, null for none), each box once on the whole map, bypassing the current-state
     * cache for the month's before-mask: the district's own walk (walkSites()) with, for each box that more than one site stands on, the one site
     * kept (SITE_KEPT) - in the place of the first of the district's own members of the box if it is the district's, none of the district's if it
     * is another's (that district lists the box). The district's runs are popped by every site of its walk, so every works covers the sites it
     * did. A district asked about a neighbour's site walks that neighbour (once a call) for the site's works, and notes it in `consulted`
     * (key and version; null to leave it). Without a repeat - the usual - the list is the walk's, in its order.
     *
     * WHY (MSB1, 2026-12-02): two fields' sites drawn on each other's ground, rounded to one box, were listed twice, so the map counted, tinted
     * and outlined one box twice. The kept one carries a works if either site has one, so the plans' site mask (siteMask(): mined wins) and the
     * reserves' guard (digestOfBlockers(), reserveBlocked(): mined boxes) read the same plots as before.
     */
    private List<DrawnSite> siteListWithRuns(int dx, int dy, Function<District, int[][]> runsOf, Map<Long, Long> consulted) {
        District own = district(dx, dy);
        List<Walked> edges = new ArrayList<>();
        List<Walked> walked = walkSites(dx, dy, own == null ? null : runsOf.apply(own), edges);
        List<DrawnSite> out = new ArrayList<>(walked.size());
        // A repeat is looked for by the corner alone, the whole box compared only on a hit.
        HashSet<Long> corners = new HashSet<>(walked.size() * 2), hits = new HashSet<>();
        for (Walked w : walked) if (!corners.add(corner(w.site().x0(), w.site().y0()))) hits.add(corner(w.site().x0(), w.site().y0()));
        for (Walked e : edges) if (corners.contains(corner(e.site().x0(), e.site().y0()))) hits.add(corner(e.site().x0(), e.site().y0()));
        if (hits.isEmpty()) {
            for (Walked w : walked) out.add(w.site());
            return out;
        }
        Map<SiteBox, SiteGroup> groups = new LinkedHashMap<>();
        for (int i = 0; i < walked.size(); i++) {
            DrawnSite s = walked.get(i).site();
            if (hits.contains(corner(s.x0(), s.y0()))) groups.computeIfAbsent(new SiteBox(s.x0(), s.y0(), s.x1(), s.y1()), b -> new SiteGroup()).own.add(i);
        }
        for (Walked e : edges) {
            DrawnSite s = e.site();
            if (!hits.contains(corner(s.x0(), s.y0()))) continue;
            SiteGroup g = groups.get(new SiteBox(s.x0(), s.y0(), s.x1(), s.y1()));
            if (g != null) g.edge.add(e);
        }
        boolean[] gone = new boolean[walked.size()];
        int[] take = new int[walked.size()];
        for (int i = 0; i < take.length; i++) take[i] = i;
        Map<Long, List<Walked>> walkedBy = new HashMap<>();
        for (SiteGroup g : groups.values()) {
            if (g.own.size() + g.edge.size() < 2) continue;
            Walked best = null;
            int bestAt = -1;
            for (int i : g.own) {
                Walked c = walked.get(i);
                if (best == null || SITE_KEPT.compare(c, best) < 0) { best = c; bestAt = i; }
            }
            for (Walked e : g.edge) {
                DrawnSite s = e.site();
                int works = worksOfEdge(e, runsOf, consulted, walkedBy);
                Walked c = new Walked(new DrawnSite(s.x0(), s.y0(), s.x1(), s.y1(), s.kind(), s.state(), works), e.dx(), e.dy(), e.cell(), e.index(), e.k(), e.h());
                if (best == null || SITE_KEPT.compare(c, best) < 0) { best = c; bestAt = -1; }
            }
            for (int i : g.own) gone[i] = true;
            if (bestAt >= 0) {
                int first = g.own.get(0);
                gone[first] = false;
                take[first] = bestAt;
            }
        }
        for (int i = 0; i < walked.size(); i++) if (!gone[i]) out.add(walked.get(take[i]).site());
        return out;
    }

    /**
     * The works on a site centred in another district (MSB1): what that district's runs (`runsOf`) give the same field site when that
     * district is walked - once a call, kept in `walkedBy` - or -1 where the district is not on the map; the district's key and version are
     * noted in `consulted` (when it is not null).
     */
    private int worksOfEdge(Walked e, Function<District, int[][]> runsOf, Map<Long, Long> consulted, Map<Long, List<Walked>> walkedBy) {
        long k = key(e.dx(), e.dy());
        District d = districtAt(k);
        if (consulted != null) consulted.put(k, d == null ? -1L : d.version);
        if (d == null) return -1;
        List<Walked> theirs = walkedBy.computeIfAbsent(k, x -> walkSites(e.dx(), e.dy(), runsOf.apply(d), null));
        for (Walked t : theirs) {
            if (t.site().kind() == e.site().kind() && t.cell() == e.cell() && t.index() == e.index() && t.k() == e.k()) return t.site().mine();
        }
        return -1;
    }

    /**
     * The walk of a district's sites (MSB1: siteListWithRuns() before its merge): every resource's fields near it, each field's sites whose
     * centres lie in it, in the field's order, each with its holding's state and, from `siteRuns`, its works - each slot's runs popped site by
     * site (0.8.0). With `edges` asked for (not null) it also takes, into it, the sites of the fields whose centres lie in another district and whose
     * boxes overlap this one's plots, with no works (the fields looked for one plot wider, as a box rounds half a plot out of its field's reach).
     */
    private List<Walked> walkSites(int dx, int dy, int[][] siteRuns, List<Walked> edges) {
        long x0 = (baseDX + dx) * DISTRICT, y0 = (baseDY + dy) * DISTRICT;
        List<Walked> out = new ArrayList<>();
        Map<Resource, int[]> states = new HashMap<>();
        // Each slot's works here, by holding, in the walk's order (0.8.0): {type, sites} pairs popped site by site.
        Map<Long, java.util.ArrayDeque<int[]>> runs = new HashMap<>();
        if (siteRuns != null) {
            for (int q = 0; q < SLOTS; q++) {
                int[] rs = siteRuns[q];
                if (rs == null) continue;
                for (int a = 0; a + 2 < rs.length; a += 3) {
                    runs.computeIfAbsent(((long) q << 32) | rs[a], x -> new java.util.ArrayDeque<>()).add(new int[] { rs[a + 1], rs[a + 2] });
                }
            }
        }
        int pad = edges == null ? 0 : 1;
        for (Resource r : Resource.values()) {
            if (!r.inFields()) continue;
            double w = Deposit.siteWidth(r);
            for (Deposit f : fieldsNear(r, x0 - pad, y0 - pad, x0 + DISTRICT - 1 + pad, y0 + DISTRICT - 1 + pad)) {
                int slot = slotOf(r, f.type());
                for (int s = 0; s < f.sites(); s++) {
                    double[] at = f.siteAt(s);
                    double cx = f.x() + at[0], cy = f.y() + at[1];
                    long cdx = Math.floorDiv((long) Math.floor(cx), DISTRICT), cdy = Math.floorDiv((long) Math.floor(cy), DISTRICT);
                    boolean here = cdx == baseDX + dx && cdy == baseDY + dy;
                    long sx0 = Math.round(cx - w / 2), sy0 = Math.round(cy - w / 2);
                    long sx1 = Math.max(sx0, Math.round(cx + w / 2) - 1), sy1 = Math.max(sy0, Math.round(cy + w / 2) - 1);
                    if (!here && (edges == null || sx1 < x0 || sx0 > x0 + DISTRICT - 1 || sy1 < y0 || sy0 > y0 + DISTRICT - 1)) continue;
                    int h = land.siteHolding(f, s);
                    int state = TilePainter.UNOWNED;
                    if (h >= 0) {
                        int[] st = states.computeIfAbsent(r, this::holdingStates);
                        state = h < st.length ? st[h] : TilePainter.UNWORKED;
                    }
                    int mine = -1;
                    java.util.ArrayDeque<int[]> q = here && h >= 0 && slot >= 0 ? runs.get(((long) slot << 32) | h) : null;
                    if (q != null && !q.isEmpty()) {
                        int[] head = q.peek();
                        mine = head[0];
                        if (--head[1] <= 0) q.poll();
                    }
                    Walked made = new Walked(new DrawnSite(sx0, sy0, sx1, sy1, r.ordinal(), state, mine), (int) (cdx - baseDX), (int) (cdy - baseDY), f.cell(), f.index(), s, h);
                    if (here) out.add(made); else edges.add(made);
                }
            }
        }
        return out;
    }

    /**
     * Whether a district's kept site list asked (siteListConsulted) a district whose runs `overrides` replace (MSB1): such a list is worked out
     * again from the overrides, as its pick of the one site on a box may differ - else the box could be listed by both districts or by neither.
     */
    private boolean askedOverridden(District source, Map<District, int[][]> overrides) {
        if (overrides.isEmpty()) return false;
        siteList(source.dx, source.dy);
        Map<Long, Long> asked = siteListConsulted.get(key(source.dx, source.dy));
        if (asked == null) return false;
        for (Long ck : asked.keySet()) {
            District c = districtAt(ck);
            if (c != null && overrides.containsKey(c)) return true;
        }
        return false;
    }

    /** A district's own site classes, including boxes centred in its neighbours and any claims captured before the month. */
    private byte[] siteMask(District d, Map<District, int[][]> overrides) {
        byte[] out = new byte[DISTRICT * DISTRICT];
        long x0 = (baseDX + d.dx) * DISTRICT, y0 = (baseDY + d.dy) * DISTRICT;
        // A district's runs as the mask has them (MSB1): the captured ones where it has them, else the current ones, for the box's other sites' works too.
        Function<District, int[][]> runsOf = f -> overrides.containsKey(f) ? overrides.get(f) : f.siteRuns;
        for (int dy = -1; dy <= 1; dy++) {
            for (int dx = -1; dx <= 1; dx++) {
                District source = district(d.dx + dx, d.dy + dy);
                if (source == null || overrides.containsKey(source) && overrides.get(source) == null) continue;
                List<DrawnSite> sites = overrides.containsKey(source) || askedOverridden(source, overrides)
                        ? siteListWithRuns(source.dx, source.dy, runsOf, null) : siteList(source.dx, source.dy);
                for (DrawnSite s : sites) {
                    byte mark = s.mine() >= 0 ? DistrictPlan.SITE_MINED : DistrictPlan.SITE_FIELD;
                    stampSite(out, s, x0, y0, mark);
                }
            }
        }
        return out;
    }

    private static void stampSite(byte[] out, DrawnSite site, long x0, long y0, byte mark) {
        long sx0 = Math.max(site.x0(), x0), sy0 = Math.max(site.y0(), y0);
        long sx1 = Math.min(site.x1(), x0 + DISTRICT - 1), sy1 = Math.min(site.y1(), y0 + DISTRICT - 1);
        for (long y = sy0; y <= sy1; y++) for (long x = sx0; x <= sx1; x++) {
            int p = (int) ((y - y0) * DISTRICT + x - x0);
            if (out[p] != DistrictPlan.SITE_MINED) out[p] = mark;
        }
    }

    /** Keeps the mined boxes needed for compact histories for one sidecar pass. */
    final class SidecarMasks implements MapSiteHistory.MaskReader {
        private final Map<District, List<DrawnSite>> minedBySource = new HashMap<>();
        private byte[] scratch;

        @Override
        public byte[] mask(District d, Map<District, int[][]> overrides) {
            return siteMask(d, overrides);
        }

        @Override
        public byte[] mined(District d) {
            if (scratch == null) {
                sitedNow();
                scratch = new byte[DISTRICT * DISTRICT];
            } else {
                Arrays.fill(scratch, (byte) 0);
            }
            long x0 = (baseDX + d.dx) * DISTRICT, y0 = (baseDY + d.dy) * DISTRICT;
            for (int dy = -1; dy <= 1; dy++) {
                for (int dx = -1; dx <= 1; dx++) {
                    District source = district(d.dx + dx, d.dy + dy);
                    if (source == null) continue;
                    for (DrawnSite site : minedBySource.computeIfAbsent(source, this::minedSites)) {
                        stampSite(scratch, site, x0, y0, DistrictPlan.SITE_MINED);
                    }
                }
            }
            return scratch;
        }

        private List<DrawnSite> minedSites(District source) {
            for (int[] runs : source.siteRuns) {
                if (runs == null) continue;
                // The merge still consults neighbouring claims to choose which box survives.
                List<DrawnSite> mined = new ArrayList<>();
                for (DrawnSite site : siteListWithRuns(source.dx, source.dy, d -> d.siteRuns, null)) {
                    if (site.mine() >= 0) mined.add(site);
                }
                return mined;
            }
            return List.of();
        }
    }

    /** Forgets the painted state of every district - the plans, their links, the packing and the site lists - after the ground's states moved (what is worked out). The runs stand: they are laid, not painted. */
    public void forgetPainted() {
        drawn.clear();
        links.clear();
        pending.clear();
        packs.clear();
        packings.clear();
        bandsUsed.clear();
        bandsStale();
        siteLists.clear();
        siteListVersion.clear();
        siteListConsulted.clear();
        siteGen++;
        pictures.clear();
    }

    /* =====================================================================
       THE RUNS DATED (batch FX7, 0.8.24)

       WHY THIS EXISTS. A district's plan keeps a building where it was put
       because it replays the arrivals in the order its log has them (CL3),
       on the ground the city had bought by each month (FX6). The ground of
       the runs it had whole, as it stands today: the frame's highway,
       railway, yard and reserve plots from CityRuns, with the shore's works
       laid over them. When the runs laid something new across built ground
       (a Rail Depot's yard at the railway's hub, a highway arm growing
       through, the highways first drawn once they reach a street) or took
       something away (a yard gone), the plan replayed every arrival around
       today's runs and most of the district's buildings moved: on the default
       playtest the founding district's yard came and went a dozen times
       between months 1,128 and 3,934, each time moving 100 to 260 of some 300
       boxes, and LongPlaytest's one red, "an old works moved", was this.

       Here the runs are dated as the land is. Each district keeps a JOURNAL
       of the plots of its own box whose kind of fixed ground a month changed
       - 0, a highway's, the railway's, a yard's (the runs' or the shore's) -
       a record {month, plot, before, after}; the map writes it in reconcile()
       and the sidecar keeps it (FORMAT 11), and planInputHere() hands each
       plan the records of its frame (Input.fixedLog) - its own district's and
       the first column, row and plot of its east, south and south-east
       neighbours', which its frame holds. A flow cannot be got back from the
       ground a month ended in, so it is saved. The plan's half (it replays
       its history on the fixed ground of each month) is the Builder's.

       HOW. The runs know which districts a month reaches before they reach
       them and the map cannot work that out afterwards (a stretch taken
       back, an arm dropped, a yard unlaid are gone when the month is over),
       so reconcile() sets a witness on the runs for the length of the
       month's layRuns() and layShore() (CityRuns, THE WITNESS): told that a
       district is about to change, it reads the district's kinds then, one
       fill of its whole box with the highways drawn as they were when the
       month began. When the month is done each district read is read again
       and a record made of every plot whose kind differs. The highways are
       drawn only once they reach a street (highwaysReach()): when that
       changes in a month every district they lie in changes, so those not
       read are read, with the highways as they were drawn at the month's
       start, before the records are made. A month in which the runs do not
       change reads nothing and costs nothing; a month that changes them
       costs two fills of a district's box for each district it reaches.

       THE RESERVES (batch UP5, FX7's star 2). An interchange's reserve
       (FIXED_RESERVE) is derived from the runs, the ground and the works about
       it and found when asked (CityRuns.reservesIn()), so the witness is not
       told when one appears: a mine on its box closing, a shore work taken
       up, the city buying the last of its ground and the highways first
       reaching a street move it and the runs not at all. FX7 left it undated,
       the frame's records read as if it were laid wherever the runs leave a
       plot at 0, so a reserve that appeared in a district already built dealt
       that district's plan again from its first batch. Now the map keeps the
       reserves that were laid as the last journalled month ended
       (reserveLaid, found from the runs when it is first asked) and finds the
       month's changes to them directly, in the regions the month could have
       moved them in: a margin about the plots the runs changed (the box about
       the plots of a witnessed district whose kind differs), the districts a
       mine came to or left (minedTouched), the districts under the land bought,
       and everywhere when the highways first reach a street or cease to. The
       reserves as the month ended are those found afresh in those regions and
       the rest as they were; the boxes that differ are the month's changes.
       The works a reserve may not take are asked of the districts about its
       box (reserveBlocked()), not of the list of every mined site, which a
       city of billions walks afresh in tens of milliseconds each month.
       Every held district a changed box overlaps is read as the witnessed
       are, and a record made of each plot of its own box whose kind differs
       with the reserves laid over what the runs leave at 0, as the month
       began and as it ended (a reserve is the kind FIXED_RESERVE in a record).
       A reserve that appears at month M is laid in a plan at M and, since MF1,
       the boxes it lies across move off it, as for a yard.

       WHAT IS NOT DATED. A reserve laid before a journal that did not know of
       them (a sidecar of FORMAT 14 or older read, a reserve laid outside
       reconcile()) has no record for its plots: a plot of today's reserve
       whose records do not end on the reserve is read as the plan always read
       it, laid wherever the runs leave 0 throughout (fixedLogInto(), rule
       (a)), so such a plan draws today's reserves from its first batch, as
       before. A district the map does not hold is not journalled: the runs
       lie on the city's ground. A journal that does not end on the runs as
       they stand (a month the runs changed outside reconcile(): the canonical
       deal, a sidecar older than FORMAT 11 read, a square city) gives its plan
       no record for that plot, and is counted in journalDropped(): MapCheck
       holds it at none.
       ===================================================================== */

    /** The kinds a journal's record holds: 0, a highway's, the railway's, a yard's and (since UP5, FORMAT 15) an interchange's reserve. */
    private static boolean journalKind(int k) {
        return k == 0 || k == DistrictPlan.FIXED_HIGHWAY || k == DistrictPlan.FIXED_RAIL || k == DistrictPlan.FIXED_YARD || k == DistrictPlan.FIXED_RESERVE;
    }

    /** Whether the month's runs are being journalled: only inside reconcile()'s layRuns() and layShore(), never the canonical deal, a square city, a sidecar's read or a harness's own laying. */
    private boolean journalling;

    /** highwaysReach() as the month began: the districts the month changes are read as the highways were drawn then. */
    private boolean reachAtStart;

    /** The districts the month has read so far, by key: each one's kinds as they were before the month's first change to it. */
    private final Map<Long, byte[]> journalWas = new HashMap<>();

    /** The key of the district the witness was told of last: a stretch is told of one district plot by plot. */
    private long lastWitnessed = Long.MIN_VALUE;

    /** The witness set on the runs for the length of a month's laying. */
    private final CityRuns.Witness witness = this::witnessed;

    /** How many plots' records a plan's input has left out because the journal did not end on the runs as they stand (rule (b) of fixedLogInto()): a journal that disagrees with today's runs is a bug, and MapCheck holds this at 0. */
    private long journalDropped;

    /** How many plots' records the plans' inputs have left out because the journal did not end on the runs as they stand: 0. */
    public long journalDropped() { return journalDropped; }

    /** Starts a month's journalling: the witness set on the runs, the highways' reach noted, the reserves as the month begins found if they are not known. */
    private void beginJournal() {
        journalWas.clear();
        journalTouched.clear();
        lastWitnessed = Long.MIN_VALUE;
        reachAtStart = runs.highwaysReach();
        if (reserveLaid == null || reserveRuns != runs || reserveRunsAt != runs.version) {
            // First asked (a map new or read from a sidecar), or the runs changed outside a journalled month: the reserves as they stand.
            reserveLaid = reachAtStart ? laidReserves() : new ArrayList<>();
            reservePurchasesSeen = land.purchases().size();
            minedTouched.clear();
        }
        journalling = true;
        runs.setWitness(witness);
    }

    /** The runs tell the map that world district (wx, wy) is about to change: its kinds are read, once a month, as they are now. */
    private void witnessed(long wx, long wy) {
        long dx = wx - baseDX, dy = wy - baseDY;
        if (dx != (int) dx || dy != (int) dy) return;
        long k = key((int) dx, (int) dy);
        if (k == lastWitnessed) return;
        lastWitnessed = k;
        if (journalWas.containsKey(k)) return;
        District d = districtAt(k);
        if (d == null) {
            // Not journalled, but it may lie beside a held district an interchange's reserve reaches into (THE RESERVES DATED).
            journalTouched.add(wx << 32 ^ (wy & 0xffffffffL));
            return;
        }
        journalWas.put(k, kindsOf(d, reachAtStart));
    }

    /**
     * The 64 KB arrays kindsOf() fills, kept from month to month (GT1): each month's journal made a pair for every district the runs changed, about
     * half a megabyte a month at 10 billion people and all the garbage the month made, so the collector ran inside a timed month now and then
     * (MapCheck 5 reads the wall clock). runs.fill() clears an array before it writes it, so a kept one is as good as a new.
     */
    private final java.util.ArrayDeque<byte[]> kindsPool = new java.util.ArrayDeque<>();

    /** A kinds array: one kept, or a new one. */
    private byte[] takeKinds() {
        byte[] b = kindsPool.pollLast();
        return b != null ? b : new byte[DISTRICT * DISTRICT];
    }

    /** An array kindsOf() gave and nothing holds any more, kept for the next month (no more than KINDS_KEPT). */
    private void giveKinds(byte[] b) {
        if (kindsPool.size() < KINDS_KEPT) kindsPool.addLast(b);
    }

    /** How many kinds arrays are kept: 16, eight districts' pair. */
    static final int KINDS_KEPT = 16;

    /**
     * What a district's own DISTRICT x DISTRICT plots carry in a plan's input, the interchanges' reserves left out: the runs as
     * runsInto() maps them (a railway over a highway is a highway's) with the shore's works over them as yards, the highways
     * drawn as if highwaysReach() were `reach`. Row by row; 0 or a FIXED_ code.
     */
    byte[] kindsOf(District d, boolean reach) {
        long x0 = (baseDX + d.dx) * DISTRICT, y0 = (baseDY + d.dy) * DISTRICT;
        byte[] fixed = takeKinds();
        runs.fill(x0, y0, DISTRICT, DISTRICT, fixed, null, true, false, reach);
        for (int i = 0; i < fixed.length; i++) if (fixed[i] == CityRuns.F_RAIL_OVER) fixed[i] = DistrictPlan.FIXED_HIGHWAY;
        if (!shore.isEmpty()) shore.fill(x0, y0, DISTRICT, DISTRICT, fixed, DistrictPlan.FIXED_YARD);
        return fixed;
    }

    /**
     * Ends a month's journalling, the runs and the shore laid: each district read is read again, and a record made of every plot whose kind differs, at
     * the map's month - the interchanges' reserves laid over what the runs leave at 0, as the month began and as it ended (THE RESERVES DATED): so a
     * district a reserve came or went in is read too, though the witness was not told of it.
     */
    private void endJournal() {
        boolean reach = runs.highwaysReach();
        if (reach != reachAtStart) for (long[] hd : runs.highwayDistricts()) witnessed(hd[0], hd[1]);
        // The districts the runs changed, as they are now, and the box about the plots that differ: where the month could have moved a reserve.
        Map<Long, byte[]> nowBase = new HashMap<>();
        List<long[]> changed = new ArrayList<>();
        for (Map.Entry<Long, byte[]> e : journalWas.entrySet()) {
            District d = districtAt(e.getKey());
            byte[] now = kindsOf(d, reach);
            nowBase.put(e.getKey(), now);
            long[] box = changedBox(e.getValue(), now, d);
            if (box != null) changed.add(box);
        }
        List<long[]> began = reserveLaid, ended = reservesEnded(reach, changed);
        reserveLaid = ended;
        java.util.Set<Long> read = new java.util.LinkedHashSet<>(journalWas.keySet());
        for (long[] box : reservesMovedNow != null ? reservesMovedNow : reservesMoved(began, ended)) {
            for (long wy = Math.floorDiv(box[1], DISTRICT); wy <= Math.floorDiv(box[1] + box[3] - 1, DISTRICT); wy++) {
                for (long wx = Math.floorDiv(box[0], DISTRICT); wx <= Math.floorDiv(box[0] + box[2] - 1, DISTRICT); wx++) {
                    long dx = wx - baseDX, dy = wy - baseDY;
                    if (dx != (int) dx || dy != (int) dy) continue;
                    long k = key((int) dx, (int) dy);
                    if (districtAt(k) != null) read.add(k);
                }
            }
        }
        for (long k : read) {
            District d = districtAt(k);
            byte[] now = nowBase.get(k), was = journalWas.get(k);
            boolean ownNow = now == null, ownWas = was == null;
            // A district only a reserve moved in: its runs are as they were.
            if (ownNow) now = kindsOf(d, reach);
            if (ownWas) {
                was = takeKinds();
                System.arraycopy(now, 0, was, 0, now.length);
            }
            laidOver(was, d, began);
            laidOver(now, d, ended);
            // A month's first records need no look for a plot's own among the month's.
            boolean fresh = d.jN == 0 || d.jMonth[d.jN - 1] < month;
            int from = 0, i;
            while ((i = Arrays.mismatch(was, from, was.length, now, from, now.length)) >= 0) {
                int p = from + i;
                if (fresh) d.jAppend(month, p, was[p], now[p]);
                else d.jAdd(month, p, was[p], now[p]);
                from = p + 1;
            }
            if (ownNow) giveKinds(now);
            if (ownWas) giveKinds(was);
        }
        for (byte[] b : journalWas.values()) giveKinds(b);
        for (byte[] b : nowBase.values()) giveKinds(b);
        journalWas.clear();
        journalTouched.clear();
    }

    /* ----- THE RESERVES DATED (batch UP5, FX7's star 2) ----- */

    /** The world districts the witness was told of this month that the map does not hold, as column << 32 ^ row: not journalled, but a reserve beside a district it holds may have moved. */
    private final java.util.Set<Long> journalTouched = new java.util.HashSet<>();

    /**
     * The interchanges' reserves that were laid (Site.got()) as the last journalled month ended, each {x0, y0, w, h} in world plots, over the districts
     * the highways lie in and the margin about them; null until first asked (a new map, one read from a sidecar), then kept a month at a time by endJournal().
     * Not saved: the runs, the ground and the works the map keeps are saved, and the reserves are found from them (CityRuns.reservesIn()).
     */
    private List<long[]> reserveLaid;

    /** The runs (and their version) the reserves were last found against, and the purchases then: what the next month's changes are found against. */
    private CityRuns reserveRuns;
    private long reserveRunsAt = Long.MIN_VALUE;
    private int reservePurchasesSeen;

    /**
     * The world districts a mine or well came to or left since the last journalled month, as column << 32 ^ row (markRun(), relay()): where a mined site's box
     * may have moved, which a reserve may not take (reserveBlocked()). Followed here rather than found by walking the districts' sites each month, which a city of
     * billions pays for in milliseconds.
     */
    private final java.util.Set<Long> minedTouched = new java.util.HashSet<>();

    /** How far a mine's site (a few plots across, centred in its district) can reach beyond its district's box: 32 plots. */
    private static final int SITE_MARGIN = 32;

    /** How far a reserve's box can be from a plot that moves it: the longest reach of a box from its junction plot, and one for the highway beside the junction. */
    private static final int RESERVE_PAD = InterchangeGround.REACH + 1;

    /** The key of a reserve's box, for comparing sets of them. */
    private static List<Long> boxKey(long[] b) {
        return List.of(b[0], b[1], b[2], b[3]);
    }

    /** Whether the world plot box b = {x0, y0, w, h} meets the box r. */
    private static boolean meets(long[] b, long[] r) {
        return b[0] < r[0] + r[2] && b[1] < r[1] + r[3] && b[0] + b[2] > r[0] && b[1] + b[3] > r[1];
    }

    /** The sites that got their reserve, as boxes, into out unless already in `have`. */
    private static void addLaid(List<InterchangeGround.Site> sites, List<long[]> out, java.util.Set<List<Long>> have) {
        for (InterchangeGround.Site s : sites) {
            if (!s.got()) continue;
            long[] box = { s.x0(), s.y0(), s.w(), s.h() };
            if (have.add(boxKey(box))) out.add(box);
        }
    }

    /** The box {x0, y0, w, h}, in world plots, about the plots of district d whose kind differs between `was` and `now` (kindsOf()); null where none does. */
    private long[] changedBox(byte[] was, byte[] now, District d) {
        int minX = Integer.MAX_VALUE, minY = Integer.MAX_VALUE, maxX = -1, maxY = -1, from = 0, i;
        while ((i = Arrays.mismatch(was, from, was.length, now, from, now.length)) >= 0) {
            int p = from + i, px = p & (DISTRICT - 1), py = p / DISTRICT;
            minX = Math.min(minX, px);
            maxX = Math.max(maxX, px);
            minY = Math.min(minY, py);
            maxY = Math.max(maxY, py);
            from = p + 1;
        }
        if (maxX < 0) return null;
        return new long[] { (baseDX + d.dx) * DISTRICT + minX, (baseDY + d.dy) * DISTRICT + minY, maxX - minX + 1, maxY - minY + 1 };
    }

    /** Whether a district the map holds lies beside world district (wx, wy). */
    private boolean heldBeside(long wx, long wy) {
        for (long dy = -1; dy <= 1; dy++) {
            for (long dx = -1; dx <= 1; dx++) {
                long ax = wx + dx - baseDX, ay = wy + dy - baseDY;
                if ((dx != 0 || dy != 0) && ax == (int) ax && ay == (int) ay && districtAt(key((int) ax, (int) ay)) != null) return true;
            }
        }
        return false;
    }

    /** The region of world district (wx, wy) and a margin about it, {x0, y0, w, h}: where a change in it can move a reserve. */
    private static long[] districtRegion(long wx, long wy) {
        return new long[] { wx * DISTRICT - RESERVE_PAD, wy * DISTRICT - RESERVE_PAD, DISTRICT + 2L * RESERVE_PAD, DISTRICT + 2L * RESERVE_PAD };
    }

    /** The reserves that are laid now, found over every district the highways lie in and the margin about it (while the highways reach a street: none before). */
    private List<long[]> laidReserves() {
        List<long[]> out = new ArrayList<>();
        if (!runs.highwaysReach()) return out;
        java.util.Set<List<Long>> have = new java.util.HashSet<>();
        for (long[] hd : runs.highwayDistricts()) {
            long[] r = districtRegion(hd[0], hd[1]);
            addLaid(runs.reservesIn(r[0], r[1], (int) r[2], (int) r[3]), out, have);
        }
        return out;
    }

    /**
     * The reserves as the month ended: those found afresh in the regions the month could have moved one in - a margin about the plots the runs
     * changed, the districts a mine came to or left, the districts under the land bought - and the rest as the month began; found
     * again whole when the highways first reach a street or cease to, or the land was drawn again. Where no region lies, nothing has moved one: no
     * run changed there, no mine, no purchase.
     */
    private List<long[]> reservesEnded(boolean reach, List<long[]> changed) {
        reservesMovedNow = null;
        List<long[]> began = reserveLaid, ended;
        List<CityLand.Purchase> bought = land.purchases();
        if (!reach) {
            ended = new ArrayList<>();
        } else if (!reachAtStart || bought.size() < reservePurchasesSeen) {
            ended = laidReserves();
        } else {
            List<long[]> regions = new ArrayList<>();
            // The plots the runs changed in the districts the map holds, and a margin about them.
            for (long[] c : changed) regions.add(new long[] { c[0] - RESERVE_PAD, c[1] - RESERVE_PAD, c[2] + 2L * RESERVE_PAD, c[3] + 2L * RESERVE_PAD });
            // The districts the witness was told of that the map does not hold, beside one it does, near a highway.
            for (long wd : journalTouched) if (heldBeside(wd >> 32, (int) wd) && runs.highwaysNear(wd >> 32, (int) wd)) regions.add(districtRegion(wd >> 32, (int) wd));
            // The districts a mine came to or left, near a highway: the site's box and a margin about it.
            for (long wd : minedTouched) {
                if (!runs.highwaysNear(wd >> 32, (int) wd)) continue;
                long[] r = districtRegion(wd >> 32, (int) wd);
                regions.add(new long[] { r[0] - SITE_MARGIN, r[1] - SITE_MARGIN, r[2] + 2L * SITE_MARGIN, r[3] + 2L * SITE_MARGIN });
            }
            // The districts the highways lie in that the land bought lies under.
            for (int k = reservePurchasesSeen; k < bought.size(); k++) {
                LandParcel o = bought.get(k).offer();
                for (long[] hd : runs.highwayDistricts()) {
                    long[] r = districtRegion(hd[0], hd[1]);
                    if (o.getX0() < r[0] + r[2] && o.getX1() > r[0] && o.getY0() < r[1] + r[3] && o.getY1() > r[1]) regions.add(r);
                }
            }
            if (regions.isEmpty()) {
                ended = began;
                reservesMovedNow = List.of();
            } else {
                // GT1: a city of billions lays thousands of reserves, and a key made and hashed for each of them, and again in reservesMoved(), twice a
                // month, was a seventh of the month (10 billion people, MapCheck 5). The reserves that meet no region stand as they were, and
                // the others are dropped and found again: only these are keyed. `began` holds no box twice (it is built through a set), so the kept
                // need no key unless a box found again lies clear of every region, which no kept box can equal if it meets one.
                ended = new ArrayList<>(began.size() + 8);
                List<long[]> dropped = new ArrayList<>(), added = new ArrayList<>();
                for (long[] b : began) {
                    if (meetsAny(b, regions)) dropped.add(b);
                    else ended.add(b);
                }
                int kept = ended.size();
                java.util.Set<List<Long>> found = new java.util.HashSet<>(), keptKeys = null;
                for (long[] r : regions) {
                    for (InterchangeGround.Site s : runs.reservesIn(r[0], r[1], (int) r[2], (int) r[3])) {
                        if (!s.got()) continue;
                        long[] box = { s.x0(), s.y0(), s.w(), s.h() };
                        List<Long> key = boxKey(box);
                        if (!found.add(key)) continue;
                        if (!meetsAny(box, regions)) {
                            if (keptKeys == null) {
                                keptKeys = new java.util.HashSet<>();
                                for (int i = 0; i < kept; i++) keptKeys.add(boxKey(ended.get(i)));
                            }
                            if (keptKeys.contains(key)) continue;
                        }
                        ended.add(box);
                        added.add(box);
                    }
                }
                // The reserves that came or went are those dropped and not found again, and found and not dropped: what reservesMoved(began, ended) finds, from these alone.
                reservesMovedNow = reservesMoved(dropped, added);
            }
        }
        reserveRuns = runs;
        reserveRunsAt = runs.version;
        reservePurchasesSeen = bought.size();
        minedTouched.clear();
        return ended;
    }

    /** The reserves that came or went as the last month ended, when reservesEnded() knew them without comparing the whole sets; null when it did not. */
    private List<long[]> reservesMovedNow;

    /** Whether the world plot box b meets any of the boxes r. */
    private static boolean meetsAny(long[] b, List<long[]> rs) {
        for (long[] r : rs) if (meets(b, r)) return true;
        return false;
    }

    /** The boxes in one of two sets of reserves and not the other: the reserves that came or went. */
    private static List<long[]> reservesMoved(List<long[]> a, List<long[]> b) {
        java.util.Set<List<Long>> ka = new java.util.HashSet<>(), kb = new java.util.HashSet<>();
        for (long[] x : a) ka.add(boxKey(x));
        for (long[] x : b) kb.add(boxKey(x));
        List<long[]> out = new ArrayList<>();
        for (long[] x : a) if (!kb.contains(boxKey(x))) out.add(x);
        for (long[] x : b) if (!ka.contains(boxKey(x))) out.add(x);
        return out;
    }

    /** `kinds` (district d's own plots, as kindsOf() has them) with every reserve of the set that meets d laid over the plots the runs leave at 0. */
    private void laidOver(byte[] kinds, District d, List<long[]> reserves) {
        long x0 = (baseDX + d.dx) * DISTRICT, y0 = (baseDY + d.dy) * DISTRICT;
        long[] box = { x0, y0, DISTRICT, DISTRICT };
        for (long[] r : reserves) {
            if (!meets(r, box)) continue;
            for (long py = Math.max(r[1], y0); py < Math.min(r[1] + r[3], y0 + DISTRICT); py++) {
                for (long px = Math.max(r[0], x0); px < Math.min(r[0] + r[2], x0 + DISTRICT); px++) {
                    int i = (int) ((py - y0) * DISTRICT + (px - x0));
                    if (kinds[i] == 0) kinds[i] = DistrictPlan.FIXED_RESERVE;
                }
            }
        }
    }

    /** `h` with district d's journal over its frame folded in (ownStamp()): its own, and its east neighbour's first column, its south neighbour's first row and its south-east neighbour's first plot - nothing where there is none. */
    private long journalStamp(District d, long h) {
        long j = d.jHash;
        District east = districtAt(key(d.dx + 1, d.dy)), south = districtAt(key(d.dx, d.dy + 1)), corner = districtAt(key(d.dx + 1, d.dy + 1));
        if (east != null && east.jHashCol != 0) j = World.mix(j ^ east.jHashCol ^ 0x45L);
        if (south != null && south.jHashRow != 0) j = World.mix(j ^ south.jHashRow ^ 0x53L);
        if (corner != null && corner.jHashCorner != 0) j = World.mix(j ^ corner.jHashCorner ^ 0x43L);
        return j == 0 ? h : World.mix(h ^ j ^ 0x4A524E4CL ^ ((long) d.jN << 40));
    }

    /**
     * District d's frame's records for its plan's input (Input.fixedLogMonth and fixedLog): its own journal's, and its east
     * neighbour's records on its first column (the frame's last), its south neighbour's on its first row and its south-east
     * neighbour's on its first plot, merged by month (a month's own district's first), each `framePlot << 8 | before << 4 | after`.
     * Two rules. (a) Where in.fixed holds an interchange's reserve and the plot's records do not end on it (a journal from before
     * the reserves were dated, FORMAT 14 or older, or a reserve laid outside reconcile()), they read 0 as FIXED_RESERVE (a reserve
     * is laid wherever the runs leave a plot at 0, throughout, as before UP5), and a record whose kinds are then the same is
     * dropped; a plot whose records end on the reserve is dated, and read as it is. (b) A plot whose records,
     * replayed forward from its first record's before, do not end on in.fixed (nor chain: each record's before the one before's
     * after) is left without any, and counted (journalDropped()). Left null for none. Called with in.fixed filled.
     */
    private void fixedLogInto(District d, DistrictPlan.Input in) {
        District[] src = { d, districtAt(key(d.dx + 1, d.dy)), districtAt(key(d.dx, d.dy + 1)), districtAt(key(d.dx + 1, d.dy + 1)) };
        int total = 0;
        for (District s : src) if (s != null) total += s.jN;
        if (total == 0) return;
        int f = DistrictPlan.FRAME, area = f * f;
        int[] month = new int[total], rec = new int[total];
        int[] at = new int[4];
        int n = 0;
        while (true) {
            int best = -1, bm = Integer.MAX_VALUE;
            for (int k = 0; k < 4; k++) {
                District s = src[k];
                if (s == null) continue;
                // Its records on the frame's part of it: all of its own, the first column, the first row, the first plot.
                while (at[k] < s.jN) {
                    int p = s.jRec[at[k]] >>> 8;
                    if (k == 0 || (k == 1 && (p & (DISTRICT - 1)) == 0) || (k == 2 && p < DISTRICT) || (k == 3 && p == 0)) break;
                    at[k]++;
                }
                if (at[k] < s.jN && s.jMonth[at[k]] < bm) { bm = s.jMonth[at[k]]; best = k; }
            }
            if (best < 0) break;
            int r = src[best].jRec[at[best]++];
            int p = r >>> 8, y = p / DISTRICT, x = p & (DISTRICT - 1);
            int fp = best == 0 ? y * f + x : best == 1 ? y * f + DISTRICT : best == 2 ? DISTRICT * f + x : area - 1;
            month[n] = bm;
            rec[n] = fp << 8 | (r & 255);
            n++;
        }
        byte[] fixed = in.fixed;
        // (a) a reserve the plot's records do not end on is laid where the runs leave 0, throughout.
        byte[] last = new byte[area];
        Arrays.fill(last, (byte) -1);
        for (int i = 0; i < n; i++) last[rec[i] >>> 8] = (byte) (rec[i] & 15);
        for (int i = 0; i < n; i++) {
            int fp = rec[i] >>> 8, b = (rec[i] >> 4) & 15, a = rec[i] & 15;
            if (fixed[fp] != DistrictPlan.FIXED_RESERVE || last[fp] == DistrictPlan.FIXED_RESERVE) continue;
            if (b == 0) b = DistrictPlan.FIXED_RESERVE;
            if (a == 0) a = DistrictPlan.FIXED_RESERVE;
            rec[i] = a == b ? -1 : fp << 8 | b << 4 | a;
        }
        // (b) a plot whose records do not chain and end on today's kind has none.
        byte[] state = new byte[area];
        Arrays.fill(state, (byte) 15);
        boolean[] bad = new boolean[area];
        for (int i = 0; i < n; i++) {
            if (rec[i] < 0) continue;
            int fp = rec[i] >>> 8, b = (rec[i] >> 4) & 15, a = rec[i] & 15;
            if (state[fp] != 15 && state[fp] != b) bad[fp] = true;
            state[fp] = (byte) a;
        }
        int dropped = 0;
        for (int p = 0; p < area; p++) {
            if (state[p] == 15 || (!bad[p] && state[p] == fixed[p])) continue;
            bad[p] = true;
            dropped++;
        }
        journalDropped += dropped;
        int kept = 0;
        for (int i = 0; i < n; i++) {
            if (rec[i] < 0 || bad[rec[i] >>> 8]) continue;
            month[kept] = month[i];
            rec[kept] = rec[i];
            kept++;
        }
        if (kept == 0) return;
        in.fixedLogMonth = Arrays.copyOf(month, kept);
        in.fixedLog = Arrays.copyOf(rec, kept);
    }

    /* =====================================================================
       THE DISTRICT PLAN'S INPUTS (0.7.87, batch RD1; the project's
       spec-roads-and-ports.md 2.9)

       What DistrictPlan draws a district from: the ground and what the city
       owns of it over the plan's frame (the district and the first column
       and row of its east and south neighbours), its buildings by type - its
       mines and wells on sites apart, which stand on them - and its road
       plots by kind, the resource sites, which seams it surfaces (the
       district first in the map's order does: DISTRICT_ORDER), and the
       city's highway and railway plots through it: since 0.7.89 the city's
       runs' (THE RUNS), every Elevated Highway plot theirs and none a
       street's surface - what they cannot lay is counted - where 0.7.88's
       NETWORK left the plots it did not lay to the streets' surface.
       Since 0.7.88 the painter draws from these plans (THE DRAWN PLANS),
       each with what the districts before it could not hold (R7).
       ===================================================================== */

    /** District d's own plan, drawn now from planInput(d) - its own buildings alone, none carried to it (R7): not kept (THE DRAWN PLANS keep the painter's). */
    DistrictPlan plan(District d) {
        DistrictPlan p = DistrictPlan.make(planInput(d));
        keepWays(d, p.wallMonth, p.wallChange);
        return p;
    }

    /* ----- THE WALL WAYS DATED (DM2) ----- */

    /** Keeps a plan's appended wall events on the map's thread. An older worker cannot overwrite a newer journal. */
    boolean keepWays(District d, int[] months, int[] changes) {
        if (months == null || changes == null || months.length <= d.wallMonth.length) return false;
        for (int k = 0; k < d.wallMonth.length; k++) {
            if (months[k] != d.wallMonth[k] || changes[k] != d.wallChange[k]) return false;
        }
        d.wallMonth = months.clone();
        d.wallChange = changes.clone();
        d.wallHash = wallHash(months, changes);
        return true;
    }

    /** A wall journal's stable stamp, also used when the sidecar is read. */
    private static long wallHash(int[] months, int[] changes) {
        long h = 0;
        for (int k = 0; k < months.length; k++) h = World.mix(h ^ ((long) months[k] << 32) ^ changes[k]);
        return h;
    }

    /** The source histories feeding a plan's own plots and its east/south seams. */
    private long siteHistoryFrameHash(District d) {
        long h = siteHistory.hash(d);
        for (int y = 0; y <= 1; y++) for (int x = 0; x <= 1; x++) {
            if (x == 0 && y == 0) continue;
            District neighbour = district(d.dx + x, d.dy + y);
            if (neighbour != null) h = World.mix(h ^ siteHistory.hash(neighbour) ^ (x + 2L * y));
        }
        return h;
    }

    /** The inputs of district d's plan (DistrictPlan.Input), its ground read from the world. */
    DistrictPlan.Input planInput(District d) {
        DistrictPlan.Input in = planInputHere(d);
        readGround(in, worldKey);
        return in;
    }

    /**
     * Sites, yards and shore works take units out of the plan at the month they do so, and return them as arrivals at the month they stop.
     * MF2-S, observed at m3004: reducing the shore's share returned an old Cargo Terminal at its original arrival and moved 660 boxes.
     * The adjustment journal keeps that flow, merged with the district log by month and type before the planner reads it.
     */
    private final java.util.Set<District> planAllocationOwners = new HashSet<>();
    private final java.util.Set<District> siteExclusionDirty = new HashSet<>();

    /** Updates source flows once the month's sites, yards and shore stand; no plan or view is needed. */
    private void syncPlanExclusions() {
        if (districts.isEmpty()) return;
        sitedNow();
        java.util.Set<District> touched = new HashSet<>(planAllocationOwners);
        touched.addAll(logAll ? districts : logQueue);
        touched.addAll(siteExclusionDirty);
        District first = districts.get(0);
        int[] terminals = terminalTypes(), shores = shoreTypes();
        if (terminals.length > 0) yardsOf(first, terminals[0]);
        if (shores.length > 0) shoreOf(first, shores[0]);
        planAllocationOwners.clear();
        if (yardShare != null) planAllocationOwners.addAll(yardShare.keySet());
        if (shoreShare != null) planAllocationOwners.addAll(shoreShare.keySet());
        touched.addAll(planAllocationOwners);
        for (District d : touched) {
            for (int t = 0; t < types.length; t++) {
                BuildingVisual.Type type = types[t];
                if (type == null || !type.drawn() || (type.site() == null && !type.shore() && !type.terminal())) continue;
                int plan = Math.max(0, d.counts[t] - (d.sited == null ? 0 : d.sited[t]));
                if (type.terminal()) plan -= Math.min(plan, yardsOf(d, t));
                if (type.shore()) plan = Math.max(0, plan - shoreOf(d, t));
                recordPlanExclusion(d, t, Math.max(0, d.counts[t] - plan));
            }
        }
        siteExclusionDirty.clear();
    }

    /** Records an actual change in units drawn elsewhere, at the map's month; harnesses may supply the source count directly. */
    void recordPlanExclusion(District d, int t, int now) {
        if (now < 0) throw new IllegalArgumentException("negative plan exclusion");
        int was = d.excluded == null ? 0 : d.excluded[t];
        if (now == was) return;
        int n = d.excludeMonth.length;
        if (n > 0 && d.excludeMonth[n - 1] > month) throw new IllegalStateException("plan exclusion month fell");
        if (d.excluded == null) d.excluded = new int[types.length];
        d.excludeMonth = Arrays.copyOf(d.excludeMonth, n + 1);
        d.excludeType = Arrays.copyOf(d.excludeType, n + 1);
        d.excludeChange = Arrays.copyOf(d.excludeChange, n + 1);
        d.excludeMonth[n] = month;
        d.excludeType[n] = t;
        d.excludeChange[n] = was - now;
        d.excludeHash = World.mix(d.excludeHash ^ ((long) month << 32) ^ ((long) t << 20) ^ (was - now));
        d.excluded[t] = now;
    }

    /** A pure merge: the initial prefix stays a prefix, and later departures and arrivals retain their separate records. */
    void planExclusionsInto(District d, DistrictPlan.Input in) {
        if (d.excludeMonth.length == 0) return;
        int rawN = in.logMonth.length, extra = d.excludeMonth.length;
        int[] months = new int[rawN + extra], tt = new int[rawN + extra], changes = new int[rawN + extra];
        int batch = Math.min(in.firstBatch, rawN), eb = Math.min(d.excludeBatch, extra), n = 0;
        for (int k = 0; k < batch; k++) {
            months[n] = in.logMonth[k]; tt[n] = in.logType[k]; changes[n++] = in.logChange[k];
        }
        for (int k = 0; k < eb; k++) {
            months[n] = d.excludeMonth[k]; tt[n] = d.excludeType[k]; changes[n++] = d.excludeChange[k];
        }
        in.firstBatch = n;
        int r = batch, e = eb;
        while (r < rawN || e < extra) {
            int at = r == rawN ? d.excludeMonth[e] : e == extra ? in.logMonth[r]
                    : Math.min(in.logMonth[r], d.excludeMonth[e]);
            int r2 = r, e2 = e;
            while (r2 < rawN && in.logMonth[r2] == at) r2++;
            while (e2 < extra && d.excludeMonth[e2] == at) e2++;
            int start = n;
            for (int k = r; k < r2; k++) {
                months[n] = at; tt[n] = in.logType[k]; changes[n++] = in.logChange[k];
            }
            for (int k = e; k < e2; k++) {
                int type = d.excludeType[k], adjustment = d.excludeChange[k];
                // A newly sited unit's +1 and -1 cancel; an old unit's departure and a new arrival never net each other.
                for (int q = n - 1; q >= start && adjustment != 0; q--) {
                    if (tt[q] != type || Integer.signum(changes[q]) != -Integer.signum(adjustment)) continue;
                    int cancel = (int) Math.min(Math.abs((long) changes[q]), Math.abs((long) adjustment));
                    int signed = Integer.signum(adjustment) * cancel;
                    changes[q] += signed;
                    adjustment -= signed;
                }
                if (adjustment != 0) {
                    months[n] = at; tt[n] = type; changes[n++] = adjustment;
                }
            }
            int kept = start;
            for (int q = start; q < n; q++) if (changes[q] != 0) {
                months[kept] = months[q]; tt[kept] = tt[q]; changes[kept++] = changes[q];
            }
            n = kept;
            r = r2;
            e = e2;
        }
        in.logMonth = Arrays.copyOf(months, n);
        in.logType = Arrays.copyOf(tt, n);
        in.logChange = Arrays.copyOf(changes, n);
    }

    /** The ground over a plan's frame, a World class a plot, read from the world the key names (0.7.115; the input's seed's until then), and its relief beside it (ET2: World.tileRelief(), a tile at a time as the cover is; FLAT on a generated world): any thread (World is safe), so a plan's job reads it away from the screen's (0.7.88). */
    static void readGround(DistrictPlan.Input in, World.Key world) {
        int f = DistrictPlan.FRAME;
        byte[] ter = new byte[TilePainter.PLOTS], rel = new byte[TilePainter.PLOTS];
        int tiles = (f + World.TILE - 1) / World.TILE;
        World w = World.of(world);
        for (int j = 0; j < tiles; j++) {
            for (int i = 0; i < tiles; i++) {
                long tx = Math.floorDiv(in.x0, World.TILE) + i, ty = Math.floorDiv(in.y0, World.TILE) + j;
                w.tileTerrain(tx, ty, ter);
                w.tileRelief(tx, ty, rel);
                for (int y = 0; y < World.TILE && j * World.TILE + y < f; y++) {
                    System.arraycopy(ter, y * World.TILE, in.terrain, (j * World.TILE + y) * f + i * World.TILE, Math.min(World.TILE, f - i * World.TILE));
                    System.arraycopy(rel, y * World.TILE, in.relief, (j * World.TILE + y) * f + i * World.TILE, Math.min(World.TILE, f - i * World.TILE));
                }
            }
        }
    }

    /** ...everything but the ground: what the map's own thread reads (the land, the counts, the sites, the runs). */
    DistrictPlan.Input planInputHere(District d) {
        DistrictPlan.Input in = new DistrictPlan.Input();
        int f = DistrictPlan.FRAME;
        long x0 = (baseDX + d.dx) * DISTRICT, y0 = (baseDY + d.dy) * DISTRICT;
        in.seed = seed;
        in.month = month;
        in.wallMonth = d.wallMonth.clone();
        in.wallChange = d.wallChange.clone();
        in.x0 = x0;
        in.y0 = y0;
        in.hubX = siteX - x0;
        in.hubY = siteY - y0;
        in.types = types;
        // What the city owns, tile by tile over the frame (its ground is readGround()'s).
        boolean[] own = new boolean[TilePainter.PLOTS];
        // ...and the month the city bought each plot (FX6, THE GROUND BOUGHT in DistrictPlan): from the grid's holdings, the
        // purchases dated; left null when the frame holds none of a purchase's ground.
        List<CityLand.Purchase> buys = land.purchases();
        int[] held = buys.isEmpty() ? null : new int[TilePainter.PLOTS];
        int tiles = (f + World.TILE - 1) / World.TILE;
        for (int j = 0; j < tiles; j++) {
            for (int i = 0; i < tiles; i++) {
                long tx = Math.floorDiv(x0, World.TILE) + i, ty = Math.floorDiv(y0, World.TILE) + j;
                buildableOwnership(tx, ty, own);   // ET5: the plan draws on the ground the island rule leaves (tileOwnership() while the city is on one landmass)
                for (int y = 0; y < World.TILE && j * World.TILE + y < f; y++) {
                    System.arraycopy(own, y * World.TILE, in.owned, (j * World.TILE + y) * f + i * World.TILE, Math.min(World.TILE, f - i * World.TILE));
                }
                if (held == null || land.grid().cover(5, tx, ty) == LandGrid.NONE) continue;
                land.grid().tileHoldings(tx, ty, held);
                for (int y = 0; y < World.TILE && j * World.TILE + y < f; y++) {
                    for (int x = 0; x < World.TILE && i * World.TILE + x < f; x++) {
                        int h = held[y * World.TILE + x];
                        if (h < 1 || h > buys.size()) continue;
                        if (in.boughtAt == null) in.boughtAt = new int[f * f];
                        in.boughtAt[(j * World.TILE + y) * f + i * World.TILE + x] = buys.get(h - 1).month();
                    }
                }
            }
        }
        // The log its buildings came in (CL3): its first logN records, copied, and how many of them are one batch.
        in.logMonth = Arrays.copyOf(d.logMonth, d.logN);
        in.logType = Arrays.copyOf(d.logType, d.logN);
        in.logChange = Arrays.copyOf(d.logChange, d.logN);
        in.firstBatch = d.firstBatch;
        // Its buildings, its mines and wells on sites apart; its road plots by kind.
        in.counts = new int[types.length];
        long[] kind = new long[4];
        for (int t = 0; t < types.length && t < d.counts.length; t++) {
            if (types[t] == null || d.counts[t] <= 0) continue;
            if (types[t].road() != BuildingVisual.NOT_A_ROAD) { kind[types[t].road()] += (long) d.counts[t] * BuildingVisual.cells(types[t]); continue; }
            if (!types[t].drawn()) continue;
            in.counts[t] = Math.max(0, d.counts[t] - (d.sited == null ? 0 : d.sited[t]));
        }
        // ...less its Rail Terminals and Rail Depots the runs draw as yards (0.7.89; since FR7 slice 3 each of its own type).
        for (int t = 0; t < types.length && t < in.counts.length; t++) {
            if (types[t] == null || !types[t].terminal()) continue;
            int yards = Math.min(yardsOf(d, t), in.counts[t]);
            in.counts[t] -= yards;
        }
        // ...and its terminals and tank farms the shore holds (0.7.97).
        if (!shore.isEmpty()) for (int t : shoreTypes()) if (t < in.counts.length) in.counts[t] = Math.max(0, in.counts[t] - shoreOf(d, t));
        planExclusionsInto(d, in);
        // The city's highways and railway through its frame (0.7.89: the city's runs; THE NETWORK's plan's until 0.7.88), its yards
        // among them. The model's Elevated Highways are the runs' plots, none a street's surface: what the runs could not lay the
        // map counts (THE RUNS).
        if (runs.highways().started) {
            in.ramp = new boolean[f * f];
            in.rampJoin = new boolean[f * f];
        }
        runsInto(d, in.fixed, in.ramp, in.rampJoin);
        // The works that need an access road (batch FR7): its yards and sea terminals.
        worksInto(d, in);
        // ...and its share of the Rail Spurs the runs' sidings left: a siding to each of that many of the bulk works its plan places (batch FR7 slice 5, D14).
        in.sidings = sidingsOf(d);
        if (spurCount > 0) in.sidingPlots = (int) Math.min(Integer.MAX_VALUE, spurTrack / spurCount);
        // The works on the shore over its frame (0.7.97): fixed as a yard's ground is - no street across, no building on it.
        if (!shore.isEmpty()) shore.fill(x0, y0, f, f, in.fixed, DistrictPlan.FIXED_YARD);
        // ...and what the runs and the shore laid on the frame's plots, month by month (batch FX7, THE RUNS DATED).
        fixedLogInto(d, in);
        in.gravel = kind[BuildingVisual.GRAVEL];
        in.paved = kind[BuildingVisual.PAVED];
        in.highway = 0;
        // The resource sites over the frame: a mine's or well's its own, the rest fields; the district's own mines reached.
        for (int b = -1; b <= 1; b++) {
            for (int a = -1; a <= 1; a++) {
                if (districtAt(key(d.dx + a, d.dy + b)) == null) continue;
                for (DrawnSite s : siteList(d.dx + a, d.dy + b)) {
                    long sx0 = Math.max(s.x0(), x0), sy0 = Math.max(s.y0(), y0), sx1 = Math.min(s.x1(), x0 + f - 1), sy1 = Math.min(s.y1(), y0 + f - 1);
                    if (sx0 > sx1 || sy0 > sy1) continue;
                    byte mark = s.mine() >= 0 ? DistrictPlan.SITE_MINED : DistrictPlan.SITE_FIELD;
                    for (long y = sy0; y <= sy1; y++) {
                        for (long x = sx0; x <= sx1; x++) {
                            int p = (int) ((y - y0) * f + (x - x0));
                            if (in.site[p] != DistrictPlan.SITE_MINED) in.site[p] = mark;
                        }
                    }
                    if (a == 0 && b == 0 && s.mine() >= 0) in.mines.add(new int[] { (int) (sx0 - x0), (int) (sy0 - y0), (int) (sx1 - x0), (int) (sy1 - y0) });
                }
            }
        }
        siteHistory.frameInto(d, in, this::district);
        // The seams it surfaces: north, east, south, west, then the corners north-west, north-east, south-east, south-west.
        // The first in the chain's order surfaces a seam (MB1): within a band that is DISTRICT_ORDER, and a district bought
        // ahead, last in the chain, takes no seam from a neighbour in another band, so that band's boxes stay where they were.
        int[][][] others = { { { 0, -1 } }, { { 1, 0 } }, { { 0, 1 } }, { { -1, 0 } },
                { { -1, 0 }, { 0, -1 }, { -1, -1 } }, { { 1, 0 }, { 0, -1 }, { 1, -1 } },
                { { 1, 0 }, { 0, 1 }, { 1, 1 } }, { { -1, 0 }, { 0, 1 }, { -1, 1 } } };
        for (int k = 0; k < others.length; k++) {
            boolean first = true;
            for (int[] o : others[k]) {
                District od = districtAt(key(d.dx + o[0], d.dy + o[1]));
                if (od != null && od.chainIndex < d.chainIndex) first = false;
            }
            in.surfaces[k] = first;
        }
        in.root = d.chainIndex % chainBand == 0;
        return in;
    }

    /* =====================================================================
       ZONES BY DISTRICT (0.8.0, batch I14; docs/studies/spec-zoning.md 4:
       "the map tints a zone's districts ... Zones are quantities, not places
       (star Z1), so the map picks where to draw them; the map draws from the
       model and never the other way")

       A zone is ground held for one sector, an amount with no place. The
       map picks its districts: the zones in Zoning's order, each taking
       first the districts holding its sector's buildings - the most of
       their ground first, the map's order on a tie - then, while what it
       has taken covers less than its ground, the rest of the districts with
       free ground in the map's order, from the outside in for a sector of
       outer buildings (a mine, a farm, Forestry's) and from the inside out
       for any other. A district one zone takes is no other's. Nothing in
       the model reads it.
       ===================================================================== */

    /** A zone as the map tints it: its sector and the ground it covers, in square feet - what it holds free and what its sector has built in it (LandManager.heldBy() and usedBy()). */
    public record ZoneArea(String sector, double sqFt) { }

    /** A district a zone's tint covers: its box's first plot, {x, y} in the world, a district (DISTRICT plots) a side, and the zone's index in the list given. */
    public record Tinted(long x0, long y0, int zone) { }

    /** Each zone's districts (ZONES BY DISTRICT), in the map's order: none with no zone. */
    public List<Tinted> zoneTint(List<ZoneArea> zones) {
        List<Tinted> out = new ArrayList<>();
        int n = districts.size();
        if (zones == null || zones.isEmpty() || n == 0) return out;
        int[] zoneOf = new int[n];
        Arrays.fill(zoneOf, -1);
        for (int z = 0; z < zones.size(); z++) {
            ZoneArea a = zones.get(z);
            if (a == null || a.sector() == null || !(a.sqFt() > 0)) continue;
            boolean outer = false;
            List<Integer> mine = new ArrayList<>();
            for (int t = 0; t < types.length; t++) {
                if (types[t] == null || !a.sector().equals(types[t].sector())) continue;
                mine.add(t);
                outer |= types[t].outer();
            }
            double want = a.sqFt() / BuildingVisual.SQ_FT_PER_PLOT, got = 0;
            // ...the districts holding its sector's buildings, the most of their ground first.
            double[] ground = new double[n];
            List<Integer> holding = new ArrayList<>();
            for (int i = 0; i < n; i++) {
                District d = districts.get(i);
                for (int t : mine) ground[i] += (double) d.counts[t] * types[t].sqFt();
                if (ground[i] > 0 && zoneOf[i] < 0 && d.owned > 0) holding.add(i);
            }
            holding.sort((x, y) -> ground[x] != ground[y] ? Double.compare(ground[y], ground[x]) : Integer.compare(x, y));
            for (int i : holding) {
                if (got >= want) break;
                zoneOf[i] = z;
                got += districts.get(i).owned;
            }
            // ...then the rest with free ground, in the map's order.
            for (int k = 0; k < n && got < want; k++) {
                int i = outer ? n - 1 - k : k;
                if (zoneOf[i] >= 0 || districts.get(i).owned <= 0) continue;
                zoneOf[i] = z;
                got += districts.get(i).owned;
            }
        }
        for (int i = 0; i < n; i++) {
            if (zoneOf[i] < 0) continue;
            District d = districts.get(i);
            out.add(new Tinted((baseDX + d.dx) * DISTRICT, (baseDY + d.dy) * DISTRICT, zoneOf[i]));
        }
        return out;
    }

    /* =====================================================================
       THE PYRAMID (spec-land 2.5): TEN CLASSES, USED AND OWNED, 2 x 2
       ===================================================================== */

    /** How many numbers a node sums: the ten classes, the ground used (in half square feet, exact) and the owned buildable plots. */
    public static final int NODE_WIDTH = BuildingVisual.CLASSES + 2;

    /** Where a node keeps the ground used, in half square feet. */
    public static final int NODE_USED = BuildingVisual.CLASSES;

    /** ...and its owned buildable plots. */
    public static final int NODE_OWNED = BuildingVisual.CLASSES + 1;

    /**
     * The districts summed two by two, level by level, to one node - level 0
     * is the districts themselves, each level above a grid of nodes over the
     * districts' box, a node NODE_WIDTH numbers. Built when the map is drawn
     * or its land changes; a district's change goes up its ancestors only.
     */
    public static final class Pyramid {
        private final CityMap map;
        private final int minX, minY;
        /** Each level's grid: its width, height and nodes (NODE_WIDTH numbers each, row by row). */
        private final int[] widths, heights;
        private final long[][] nodes;
        private final int count;

        Pyramid(CityMap map) {
            this.map = map;
            int mx = Integer.MAX_VALUE, my = Integer.MAX_VALUE, xx = Integer.MIN_VALUE, xy = Integer.MIN_VALUE;
            for (District d : map.districts) {
                mx = Math.min(mx, d.dx); my = Math.min(my, d.dy);
                xx = Math.max(xx, d.dx); xy = Math.max(xy, d.dy);
            }
            if (mx == Integer.MAX_VALUE) { mx = my = xx = xy = 0; }
            minX = mx;
            minY = my;
            int w = xx - mx + 1, h = xy - my + 1;
            List<int[]> sizes = new ArrayList<>();
            while (w > 1 || h > 1) {
                w = (w + 1) / 2;
                h = (h + 1) / 2;
                sizes.add(new int[] { w, h });
            }
            widths = new int[sizes.size()];
            heights = new int[sizes.size()];
            nodes = new long[sizes.size()][];
            for (int l = 0; l < sizes.size(); l++) {
                widths[l] = sizes.get(l)[0];
                heights[l] = sizes.get(l)[1];
                nodes[l] = new long[widths[l] * heights[l] * NODE_WIDTH];
            }
            for (District d : map.districts) {
                long[] v = vector(d);
                int x = d.dx - minX, y = d.dy - minY;
                for (int l = 0; l < nodes.length; l++) {
                    x >>= 1;
                    y >>= 1;
                    int at = (y * widths[l] + x) * NODE_WIDTH;
                    for (int c = 0; c < NODE_WIDTH; c++) nodes[l][at + c] += v[c];
                }
            }
            int n = 0;
            for (int l = 0; l < nodes.length; l++) {
                for (int at = 0; at < nodes[l].length; at += NODE_WIDTH) {
                    boolean any = false;
                    for (int c = 0; c < NODE_WIDTH && !any; c++) any = nodes[l][at + c] != 0;
                    if (any || l == nodes.length - 1) n++;
                }
            }
            count = n;
        }

        /** A district's numbers: its buildings by class, its ground used (half square feet) and its owned buildable plots. */
        long[] vector(District d) {
            long[] v = new long[NODE_WIDTH];
            for (int t = 0; t < map.types.length; t++) {
                BuildingVisual.Type ty = map.types[t];
                if (d.counts[t] == 0 || ty == null || !ty.drawn()) continue;
                v[ty.cls()] += d.counts[t];
            }
            v[NODE_USED] = d.usedHalf;
            v[NODE_OWNED] = d.owned;
            return v;
        }

        /** k more (or fewer) of type t in a district: its ancestors take them. */
        void add(District d, int t, long k) {
            BuildingVisual.Type ty = map.types[t];
            int cls = ty != null && ty.drawn() ? ty.cls() : -1;
            long used = ty == null ? 0 : k * 2 * ty.sqFt();
            int x = d.dx - minX, y = d.dy - minY;
            if (x < 0 || y < 0) return;
            for (int l = 0; l < nodes.length; l++) {
                x >>= 1;
                y >>= 1;
                if (x >= widths[l] || y >= heights[l]) return;
                int at = (y * widths[l] + x) * NODE_WIDTH;
                if (cls >= 0) nodes[l][at + cls] += k;
                nodes[l][at + NODE_USED] += used;
            }
        }

        /** How many levels above the districts. */
        public int levels() { return nodes.length; }

        /** How many nodes above the districts hold anything (and the top). */
        public int nodes() { return count; }

        /** The top node: the whole city's numbers. */
        public long[] root() {
            if (nodes.length == 0) {
                long[] v = new long[NODE_WIDTH];
                for (District d : map.districts) {
                    long[] w = vector(d);
                    for (int c = 0; c < NODE_WIDTH; c++) v[c] += w[c];
                }
                return v;
            }
            return Arrays.copyOf(nodes[nodes.length - 1], NODE_WIDTH);
        }

        /** The node at a level (1 up) covering district (dx, dy), or null. */
        public long[] node(int level, int dx, int dy) {
            if (level <= 0 || level > nodes.length) return null;
            int x = (dx - minX) >> level, y = (dy - minY) >> level, l = level - 1;
            if (x < 0 || y < 0 || x >= widths[l] || y >= heights[l]) return null;
            int at = (y * widths[l] + x) * NODE_WIDTH;
            return Arrays.copyOfRange(nodes[l], at, at + NODE_WIDTH);
        }
    }

    /* =====================================================================
       THE SIDECAR (spec-land 2.5)
       ===================================================================== */

    /**
     * The map as its sidecar's bytes, deflated: the header (magic, format,
     * the world - its seed, or since 0.7.121 an Earth world's key folded,
     * worldId() - month, stamp, the founding site, the stamp of the land's rectangles
     * it was drawn on (CityLand.stamp(), 0.7.67) and its purchases, the type count, the district count), then a
     * record a district in its order - dx and dy (int16), its free plots and
     * those inside its tiles' edge rings (int32), plots used (double), owned
     * iron and oil sites (since FORMAT 7, 0.8.0, its owned sites of each slot,
     * SLOTS) and a count a type (int32) - and since FORMAT 5 the
     * city's highway and railway runs (int32 their count: 0 until batch RD3
     * lays them, which adds their records), and since FORMAT 6 (0.7.97) its
     * works on the shore (CityShore.write()), and since FORMAT 8 (0.8.1) the
     * gateway's bearing (int32, CityRuns.gateway()), and since FORMAT 9
     * (batch CL3) each district's log in the map's order: its record count
     * and its first batch (int32 each), then each record as unsigned varints -
     * the month as its step from the record before (the first from 0), the
     * type, the change zig-zagged. A map's log is brought up to its counts
     * before it is written (logChanges()), so what is written adds up. Since
     * FORMAT 11 (batch FX7, THE RUNS DATED) each district's journal of the
     * runs follows the logs, in the same order: its record count, then each
     * record as unsigned varints - the month as its step from the record
     * before, the plot in the district's own box, the kinds before and after
     * as before << 4 | after.
     * Since FORMAT 13 (batch CC1-M) each arm's record in the runs ends with what last stopped it (CityRuns.Arm.stoppedBy, a byte).
     * Since FORMAT 16 (DM2) each district's wall-way journal follows the runs journals: a varint count, then each event's month delta
     * and frame plot/state (plot << 1 | kept) as varints. A release keeps the earlier reservation in the history. The dated site/yard/shore
     * unit adjustments follow, with a record count and first-batch prefix count, then month delta, type and zig-zagged change per record.
     * MapSiteHistory writes the compact dated resource-plot transitions last.
     * The stamp is a hash of every other byte, so the same map always writes
     * the same file.
     */
    public byte[] writeSidecar(int month) {
        return writeSidecar(month, FORMAT);
    }

    /** ...in a given format, FORMAT or OLDEST_READ (a harness writes the older one to read it back). */
    byte[] writeSidecar(int month, int format) {
        return writeSidecar(month, format, true);
    }

    /** ...and with its runs or (a harness's, as 0.7.88 wrote FORMAT 5) a count of none. */
    byte[] writeSidecar(int month, int format, boolean withRuns) {
        // The logs up to the counts first (CL3), every district's: a works put on its site since the month's reconcile moved a count, and a log that does not add up is not read back.
        if (format >= 9) logChanges(true);
        try {
            ByteArrayOutputStream raw = new ByteArrayOutputStream();
            DataOutputStream out = new DataOutputStream(raw);
            out.writeInt(MAGIC);
            out.writeInt(format);
            out.writeLong(worldId(worldKey));
            out.writeInt(month);
            out.writeLong(0);                       // the stamp, below
            out.writeLong(siteX);
            out.writeLong(siteY);
            out.writeLong(landStampOf(land, purchasesSeen, landmasses, bridgeStamp));   // ET5: with the linked set folded in while the city holds a picture of its landmasses; ET6: and the long bridges' stamp while it holds any
            out.writeInt(purchasesSeen);
            out.writeInt(types.length);
            out.writeInt(districts.size());
            // Reuse one big-endian block for the building counts in every district.
            byte[] countBytes = new byte[types.length * Integer.BYTES];
            IntBuffer counts = ByteBuffer.wrap(countBytes).asIntBuffer();
            for (District d : districts) {
                out.writeShort(d.dx);
                out.writeShort(d.dy);
                out.writeInt(d.owned);
                out.writeInt(d.inner);
                out.writeDouble(d.used());
                // ...its sites by slot (FORMAT 7, 0.8.0), or as an older sidecar wrote them, iron's and oil's.
                if (format >= 7) for (int k = 0; k < SLOTS; k++) out.writeInt(d.sites[k]);
                else { out.writeInt(d.sites(Resource.IRON)); out.writeInt(d.sites(Resource.OIL)); }
                counts.put(0, d.counts, 0, types.length);
                out.write(countBytes);
            }
            // The runs (FORMAT 5): their count - 0 for none - and since 0.7.89 (batch RD3) the highways' and the railway's.
            if (format >= 5) {
                int n = withRuns ? runs.runs() : 0;
                out.writeInt(n);
                if (n > 0) runs.write(out, format);
            }
            // The works on the shore (FORMAT 6, 0.7.97): their count, then each one's box, type, side and quay.
            if (format >= 6) shore.write(out);
            // The gateway's bearing (FORMAT 8, 0.8.1): after the shore, so an older reader stops at what it knows.
            if (format >= 8) out.writeInt(runs.gateway());
            // Each district's log (FORMAT 9, CL3), in the map's order: its record count and first batch, then the records as varints.
            if (format >= 9) {
                for (District d : districts) {
                    out.writeInt(d.logN);
                    out.writeInt(d.firstBatch);
                    int before = 0;
                    for (int k = 0; k < d.logN; k++) {
                        writeVarint(out, d.logMonth[k] - before);
                        before = d.logMonth[k];
                        writeVarint(out, d.logType[k]);
                        writeVarint(out, (d.logChange[k] << 1) ^ (d.logChange[k] >> 31));
                    }
                }
            }
            // Each district's journal of the runs (FORMAT 11, FX7), in the map's order: its record count, then each record as unsigned varints - the month as its step from the record before, the plot, the kinds (before << 4 | after).
            if (format >= 11) {
                for (District d : districts) {
                    writeVarint(out, d.jN);
                    int before = 0;
                    for (int k = 0; k < d.jN; k++) {
                        writeVarint(out, d.jMonth[k] - before);
                        before = d.jMonth[k];
                        writeVarint(out, d.jRec[k] >>> 8);
                        writeVarint(out, d.jRec[k] & 255);
                    }
                }
            }
            // The wall ways (DM2, FORMAT 16), including releases, over each district's full plan frame.
            if (format >= 16) {
                for (District d : districts) {
                    writeVarint(out, d.wallMonth.length);
                    int before = 0;
                    for (int k = 0; k < d.wallMonth.length; k++) {
                        writeVarint(out, d.wallMonth[k] - before);
                        before = d.wallMonth[k];
                        writeVarint(out, d.wallChange[k]);
                    }
                }
            }
            if (format >= 16) {
                for (District d : districts) {
                    writeVarint(out, d.excludeMonth.length);
                    writeVarint(out, d.excludeBatch);
                    int before = 0;
                    for (int k = 0; k < d.excludeMonth.length; k++) {
                        writeVarint(out, d.excludeMonth[k] - before);
                        before = d.excludeMonth[k];
                        writeVarint(out, d.excludeType[k]);
                        int change = d.excludeChange[k];
                        writeVarint(out, (change << 1) ^ (change >> 31));
                    }
                }
                SidecarMasks masks = new SidecarMasks();
                for (District d : districts) siteHistory.writeDistrict(out, d, masks);
            }
            out.flush();
            byte[] bytes = raw.toByteArray();
            long stamp = stampOf(bytes);
            lastStamp = stamp;
            for (int b = 0; b < 8; b++) bytes[STAMP_AT + b] = (byte) (stamp >>> (56 - 8 * b));
            ByteArrayOutputStream z = new ByteArrayOutputStream();
            Deflater deflater = new Deflater(Deflater.DEFAULT_COMPRESSION);
            try (DeflaterOutputStream d = new DeflaterOutputStream(z, deflater)) {
                d.write(bytes);
            } finally {
                deflater.end();
            }
            return z.toByteArray();
        } catch (IOException e) {
            throw new IllegalStateException("the map would not write", e);
        }
    }

    private long lastStamp;

    /** The land's stamp over its first `bought` purchases, with the picture's stamp folded in when the city holds one (ET5): the sidecar's land stamp. Exactly CityLand.stamp() for a city on one landmass. */
    private static long landStampOf(CityLand land, int bought, Landmasses.Picture landmasses, long bridges) {
        long s = land.stamp(bought);
        s = landmasses == null ? s : World.mix(s ^ landmasses.stamp());
        // ET6: ...and the long bridges' stamp (CityRuns.stampOf()) while the city holds any: a sidecar written under another list of them - or none - is not this city's.
        return bridges == 0 ? s : World.mix(s ^ bridges * 0x94D049BB133111EBL);
    }

    /** An unsigned varint (CL3): seven bits a byte, the low first, the high bit set where more follow. */
    static void writeVarint(DataOutputStream out, int v) throws IOException {
        while ((v & ~0x7F) != 0) {
            out.writeByte((v & 0x7F) | 0x80);
            v >>>= 7;
        }
        out.writeByte(v);
    }

    /** ...read back; an IOException for one more than five bytes long. */
    static int readVarint(DataInputStream in) throws IOException {
        int v = 0;
        for (int shift = 0; shift < 35; shift += 7) {
            int b = in.readUnsignedByte();
            v |= (b & 0x7F) << shift;
            if ((b & 0x80) == 0) return v;
        }
        throw new IOException("a varint of more than five bytes");
    }

    /**
     * The world a sidecar names in its header (0.7.121, batch E4): a generated
     * world's seed, as every sidecar has carried it, so theirs are the bytes
     * they were; an Earth world's whole key - its seed, spot and data -
     * folded into one long (SplitMix64, as the stamp is), so a map drawn on
     * one Earth is never read back onto another, nor onto the generated world
     * of the same seed (E2's section 7: the key was not kept).
     */
    static long worldId(World.Key key) {
        if (!key.earth()) return key.seed();
        long h = World.mix(key.seed() ^ 0xEA27L);
        h = World.mix(h ^ Double.doubleToLongBits(key.lat()));
        h = World.mix(h ^ Double.doubleToLongBits(key.lon()));
        return World.mix(h ^ key.data().hashCode());
    }

    /** The stamp of the sidecar last written: what the save carries as mapStamp. */
    public long lastStamp() { return lastStamp; }

    /** The stamp of a sidecar's raw bytes: SplitMix64 folded over them, the stamp's own eight bytes read as zero. */
    static long stampOf(byte[] raw) {
        long h = World.mix(MAGIC);
        for (int i = 0; i < raw.length; i += 8) {
            long w = 0;
            for (int b = 0; b < 8; b++) {
                int at = i + b;
                long v = at < raw.length && (at < STAMP_AT || at >= STAMP_AT + 8) ? raw[at] & 0xffL : 0;
                w = (w << 8) | v;
            }
            h = World.mix(h ^ w);
        }
        return h;
    }

    /** The stamp a sidecar carries, or 0 when it is not one. */
    public static long stampIn(byte[] deflated) {
        byte[] raw = inflate(deflated);
        if (raw == null || raw.length < STAMP_AT + 8) return 0;
        long s = 0;
        for (int b = 0; b < 8; b++) s = (s << 8) | (raw[STAMP_AT + b] & 0xffL);
        return s;
    }

    private static byte[] inflate(byte[] deflated) {
        try (InflaterInputStream in = new InflaterInputStream(new ByteArrayInputStream(deflated))) {
            return in.readAllBytes();
        } catch (IOException | RuntimeException e) {
            return null;
        }
    }

    /**
     * Reads the current sidecar, or returns null for an unsupported format, a different city, month, stamp or land,
     * or invalid counts and histories. District logs must sum to their counts. Mines are restored on their sites
     * before pending site masks are expanded and validated against those claims. On refusal the caller rebuilds
     * the map canonically at the save's month; this reader performs no legacy conversion.
     */
    public static CityMap readSidecar(byte[] deflated, CityLand land, Function<Resource, double[]> remaining,
                                      BuildingVisual.Type[] types, int month, long stamp) {
        return readSidecar(deflated, land, remaining, types, month, stamp, null);
    }

    /**
     * ...on the landmasses the game hands over (ET5): a sidecar written under another linked set - or under none - is not this city's, and the map is
     * drawn again; the picture is the map's own from the first district read, so the ground it measures later is masked as it was.
     */
    public static CityMap readSidecar(byte[] deflated, CityLand land, Function<Resource, double[]> remaining,
                                      BuildingVisual.Type[] types, int month, long stamp, Landmasses.Picture landmasses) {
        return readSidecar(deflated, land, remaining, types, month, stamp, landmasses, null);
    }

    /**
     * ...and the long bridges the game hands over (ET6): a sidecar written under another list of them - or none - is not this city's and the
     * map is drawn again; the bridges are laid on the runs read back, none in the file.
     */
    public static CityMap readSidecar(byte[] deflated, CityLand land, Function<Resource, double[]> remaining,
                                      BuildingVisual.Type[] types, int month, long stamp, Landmasses.Picture landmasses, List<BridgeRun> bridges) {
        byte[] raw = inflate(deflated);
        if (raw == null || raw.length < STAMP_AT + 8) return null;
        try {
            DataInputStream in = new DataInputStream(new ByteArrayInputStream(raw));
            if (in.readInt() != MAGIC) return null;
            int format = in.readInt();
            if (format < OLDEST_READ || format > FORMAT) return null;
            long world = in.readLong();
            int savedMonth = in.readInt();
            long savedStamp = in.readLong();
            if (world != worldId(land.key()) || savedMonth != month || savedStamp != stamp || stampOf(raw) != stamp) return null;
            long sx = in.readLong(), sy = in.readLong();
            long landStamp = in.readLong();
            int bought = in.readInt();
            if (sx != land.siteX() || sy != land.siteY() || bought != land.purchases().size() || landStamp != landStampOf(land, bought, landmasses, CityRuns.stampOf(bridges))) return null;
            // A negative saved type count has always consumed zero counts.
            int nTypes = Math.max(0, in.readInt()), n = in.readInt();
            if (nTypes > types.length || n < 0) return null;
            CityMap m = new CityMap(land.key(), sx, sy, types);
            m.month = savedMonth;
            m.land = land;
            m.remaining = remaining;
            m.landmasses = landmasses;
            m.mask.reset(landmasses);
            m.bridgePicture(bridges);
            byte[] countBytes = new byte[types.length * Integer.BYTES];
            IntBuffer counts = ByteBuffer.wrap(countBytes).asIntBuffer();
            for (int i = 0; i < n; i++) {
                int dx = in.readShort(), dy = in.readShort();
                District d = m.newDistrict(dx, dy);
                d.owned = in.readInt();
                d.inner = in.readInt();
                double used = in.readDouble();
                d.tileFree = null;
                for (int k = 0; k < SLOTS; k++) d.sites[k] = in.readInt();
                in.readFully(countBytes, 0, nTypes * Integer.BYTES);
                counts.get(0, d.counts, 0, nTypes);
                for (int t = 0; t < nTypes; t++) m.have[t] += d.counts[t];
                d.usedHalf = m.usedOf(d);
                d.usedCells = m.cellsOf(d);
                d.usedRoad = m.roadOf(d);
                if (used != d.used()) return null;
            }
            // Read the saved runs; a zero count is rebuilt from the model totals below.
            int nRuns = in.readInt();
            if (nRuns < 0) return null;
            if (nRuns > 0) {
                CityRuns r = CityRuns.read(in, format);
                if (r == null) return null;
                m.runs = m.guarded(r);
            }
            // The shore's works follow the runs.
            CityShore s = CityShore.read(in);
            if (s == null) return null;
            m.shore = s;
            // The gateway's bearing follows the shore, whether runs were saved or their count was zero.
            m.runs.setGateway(in.readInt());
            // Each district's log, in written order, must sum type by type to its counts before the districts are sorted.
            int[] sums = new int[types.length];
            for (District d : m.districts) {
                int logN = in.readInt(), firstBatch = in.readInt();
                if (logN < 0 || firstBatch < 0 || firstBatch > logN || logN > raw.length) return null;
                d.logMonth = logN == 0 ? NO_LOG : new int[logN];
                d.logType = logN == 0 ? NO_LOG : new int[logN];
                d.logChange = logN == 0 ? NO_LOG : new int[logN];
                Arrays.fill(sums, 0);
                int at = 0;
                for (int k = 0; k < logN; k++) {
                    int step = readVarint(in), t = readVarint(in), z = readVarint(in);
                    if (step < 0 || t < 0 || t >= types.length) return null;
                    at += step;
                    d.logMonth[k] = at;
                    d.logType[k] = t;
                    d.logChange[k] = (z >>> 1) ^ -(z & 1);
                    sums[t] += d.logChange[k];
                }
                if (!Arrays.equals(sums, d.counts)) return null;
                d.logN = logN;
                d.firstBatch = firstBatch;
                d.rehash();
                boolean any = false;
                for (int c : d.counts) if (c != 0) { any = true; break; }
                d.logged = any ? d.counts.clone() : null;
                d.logDirty = false;
            }
            // Each district's dated run journal: invalid plots or kinds reject the sidecar.
            for (District d : m.districts) {
                int jN = readVarint(in);
                if (jN < 0 || jN > raw.length) return null;
                d.jMonth = jN == 0 ? NO_LOG : new int[jN];
                d.jRec = jN == 0 ? NO_LOG : new int[jN];
                int at = 0;
                for (int k = 0; k < jN; k++) {
                    int step = readVarint(in), plot = readVarint(in), kinds = readVarint(in);
                    if (step < 0 || plot < 0 || plot >= DISTRICT * DISTRICT || kinds < 0 || kinds > 255) return null;
                    int before = kinds >> 4, after = kinds & 15;
                    if (before == after || !journalKind(before) || !journalKind(after)) return null;
                    at += step;
                    if (at < 0) return null;
                    d.jMonth[k] = at;
                    d.jRec[k] = plot << 8 | kinds;
                }
                d.jN = jN;
                d.jRehash();
            }
            // Wall-way records are transitions. Invalid dates, plots or repeated states reject the sidecar.
            boolean[] kept = null;
            for (District d : m.districts) {
                int count = readVarint(in);
                if (count < 0 || count > in.available() / 2) return null;
                d.wallMonth = new int[count];
                d.wallChange = new int[count];
                if (count > 0) {
                    if (kept == null) kept = new boolean[DistrictPlan.AREA];
                    else Arrays.fill(kept, false);
                }
                int at = 0;
                for (int k = 0; k < count; k++) {
                    int step = readVarint(in), change = readVarint(in), plot = change >>> 1;
                    if (step < 0 || step > savedMonth - at || change < 0 || plot >= DistrictPlan.AREA) return null;
                    boolean after = (change & 1) != 0;
                    if (kept[plot] == after) return null;
                    kept[plot] = after;
                    at += step;
                    d.wallMonth[k] = at;
                    d.wallChange[k] = change;
                }
                d.wallHash = wallHash(d.wallMonth, d.wallChange);
            }
            for (District d : m.districts) {
                int count = readVarint(in);
                d.excludeBatch = readVarint(in);
                if (count < 0 || count > in.available() / 3) return null;
                if (d.excludeBatch < 0 || d.excludeBatch > count) return null;
                d.excludeMonth = new int[count];
                d.excludeType = new int[count];
                d.excludeChange = new int[count];
                if (count > 0) d.excluded = new int[types.length];
                int at = 0;
                for (int k = 0; k < count; k++) {
                    int step = readVarint(in), type = readVarint(in), code = readVarint(in);
                    int change = (code >>> 1) ^ -(code & 1);
                    if (step < 0 || step > savedMonth - at || type < 0 || type >= types.length || types[type] == null || change == 0) return null;
                    if (!types[type].drawn() || (types[type].site() == null && !types[type].shore() && !types[type].terminal())) return null;
                    long excluded = (long) d.excluded[type] - change;
                    if (excluded < 0 || excluded > Integer.MAX_VALUE) return null;
                    d.excluded[type] = (int) excluded;
                    if (types[type].terminal() || types[type].shore()) m.planAllocationOwners.add(d);
                    at += step;
                    d.excludeMonth[k] = at;
                    d.excludeType[k] = type;
                    d.excludeChange[k] = change;
                    d.excludeHash = World.mix(d.excludeHash ^ ((long) at << 32) ^ ((long) type << 20) ^ change);
                }
            }
            for (District d : m.districts) m.siteHistory.readDistrict(in, d, savedMonth, in.available());
            m.runs.setDoubleMain(m.hasFreightLine(m.have));
            m.purchasesSeen = bought;
            m.centreSeen = land.centreStamp();
            m.sortDistricts();
            m.pyramid = new Pyramid(m);
            // ET6: the long bridges are not in the file (the list is the game's): laid on the runs read back, before the reserves that are found over them.
            m.applyBridges();
            // The interchanges' reserves are the runs and the ground's, found when asked and not saved (batch FR7).
            m.runs.layReserves(m.runGround);
            if (nRuns == 0) m.layRuns(m.have);
            m.sitedNow();
            if (!m.siteHistory.matchesCurrent(m.new SidecarMasks())) return null;
            return m;
        } catch (IOException | RuntimeException e) {
            return null;
        }
    }

    /** Whether two maps hold the same districts with the same figures, in the same order, and (0.7.89) the same runs, and (0.7.97) the same works on the shore. */
    public boolean same(CityMap o) {
        return sameDistricts(o) && runs.same(o.runs) && shore.same(o.shore);
    }

    /** Whether two maps hold the same districts with the same figures, in the same order, and (CL3) the same logs: the count of records, the first batch and every record. */
    public boolean sameDistricts(CityMap o) {
        return sameDistricts(o, true);
    }

    /** Compares district figures, optionally including their arrival logs and dated histories. */
    public boolean sameDistricts(CityMap o, boolean withLogs) {
        return sameDistricts(o, withLogs, true);
    }

    /**
     * Whether two maps hold the same districts, logs and dated source histories (the runs' journal, the sites', the units' exclusions)
     * and the same runs and shore, the wall ways' journals left out: what a city reconciled unseen holds before a first view appends
     * the walls its plans discover (DM2-A).
     */
    boolean sameSources(CityMap o) {
        return sameDistricts(o, true, false) && runs.same(o.runs) && shore.same(o.shore);
    }

    private boolean sameDistricts(CityMap o, boolean withLogs, boolean withWalls) {
        if (o == null || o.seed != seed || o.districts.size() != districts.size() || o.types.length != types.length) return false;
        for (int i = 0; i < districts.size(); i++) {
            District a = districts.get(i), b = o.districts.get(i);
            if (a.dx != b.dx || a.dy != b.dy || a.owned != b.owned || a.usedHalf != b.usedHalf || !Arrays.equals(a.counts, b.counts)) return false;
            if (withLogs && (!a.sameLog(b) || !a.sameJournal(b)
                    || withWalls && (!Arrays.equals(a.wallMonth, b.wallMonth) || !Arrays.equals(a.wallChange, b.wallChange))
                    || a.excludeBatch != b.excludeBatch || !Arrays.equals(a.excludeMonth, b.excludeMonth) || !Arrays.equals(a.excludeType, b.excludeType)
                    || !Arrays.equals(a.excludeChange, b.excludeChange) || !siteHistory.same(a, o.siteHistory, b))) return false;
        }
        return true;
    }
}
