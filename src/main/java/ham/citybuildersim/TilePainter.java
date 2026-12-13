package ham.citybuildersim;

import java.util.Arrays;

/**
 * Paints one tile of the city map: from the tile's ground, what the city owns of it, its district's street plan through it - each street's kind, width and role, and every building's box - the city's highways and railway through it and the resource sites under it, what each plot is - the same picture from the same inputs, on any machine.
 *
 * WHY THIS EXISTS (0.7.60, batch J3; the project's spec-land.md 2.6, a port
 * of the design's MapProto). Jerus's mockup (city-map.html) grew a whole city
 * step by step - roads from their ends, plots beside them - and stamped every
 * object with the step it appeared. A city of ten billion people cannot be
 * grown that way or stored plot by plot, so the map stores only counts by
 * district (CityMap), and this paints a 32 x 32-plot tile when the screen
 * needs it.
 *
 * ON THE DISTRICT'S PLAN SINCE 0.7.88 (batch RD2; the project's
 * spec-roads-and-ports.md 2.9). From 0.7.64 to 0.7.87 a tile was painted from
 * what CityMap's deal gave it - its share of its district's buildings and
 * road plots - and grew its roads itself: main streets to "ports" on its
 * edges, a grid, then lanes every two plots and a fill beside every road,
 * none of it on the tile's edge ring. Jerus's screenshot of his city showed
 * what that made: a tile of buildings with no road beside a tile that was a
 * maze of road with a shop in each hole, walls of buildings along every tile
 * edge, and a highway crossing itself (spec 1). Now the district is planned
 * whole (DistrictPlan: cells, one street network, the model's road drawn as
 * the streets' surface, a box for every building; CityMap's THE DRAWN PLANS),
 * and a tile only paints its share of the plan, in order:
 *
 *   SITES     a resource's sites are its fields on the ground; a mine or
 *             well stands on its own site, the whole of it;
 *   RUNS      the city's highways and railway track through it, plot for
 *             plot (since 0.7.89 the city's runs, CityRuns: elevated
 *             highways with their ramps, the track bridging them, a mine on
 *             its site beneath; THE NETWORK's plan's in CityMap until 0.7.88);
 *             since ET4 a run's plot on steep ground is a viaduct (a
 *             bridge) and on very steep ground a tunnel (Painted.tunnel);
 *   STREETS   the plan's: each plot's surface - gravel, paved (or, to
 *             0.7.88, an Elevated Highway's plots no run took), half or
 *             full width - or a TRACK where the city has bought no road;
 *             an arterial's, a boulevard's or a cell's street; a bridge
 *             over fresh water. A street crossing the track keeps the track
 *             and takes the street's surface (a level crossing); one
 *             beneath a highway passes under it (spec 2.7: elevated);
 *   BUILDINGS every box the plan placed on the tile, each on its type's own
 *             land, the Rail Terminals the runs set on their track as yards
 *             (since 0.7.89), the terminals and tank farms the city's shore
 *             holds (since 0.7.97, CityShore), and those the city had no
 *             room for, packed at its edge (R7; since MF1 beside a street);
 *   AT SEA    (since 0.7.97) a terminal's quay, a platform's jacket, its
 *             wells and its 500 m ring, a crude pipeline (AT SEA below).
 *
 * No deal, no road tiles, no lanes, no fill and no edge ring: a street
 * crosses a tile's edge wherever its line does (spec 8.5), so nothing is a
 * "port" any more (spec 8.3).
 *
 * Pure: no state between calls, nothing read from the game. MapCheck holds
 * what it draws, on the drawn plots themselves.
 */
public final class TilePainter {

    private TilePainter() { }

    /** Plots on a tile's side: World.TILE, 32. */
    public static final int TILE = World.TILE;

    /** Plots on a tile: 1,024. */
    public static final int PLOTS = TILE * TILE;

    /* --------------------------------------------------------- what a plot is */

    /** Nothing on it. */
    public static final byte EMPTY = 0;
    /** A road: a street of the plan, or a highway. */
    public static final byte ROAD = 1;
    /** A building. */
    public static final byte BUILDING = 2;
    /** A resource's site with nothing on it. */
    public static final byte FIELD = 4;
    /** A railway's track (0.7.72): its Painted.road is 0, or the kind of the street that crosses the track there. */
    public static final byte RAIL = 5;

    /** A plot of the runs where the railway bridges a highway (0.7.89, CityRuns.F_RAIL_OVER; spec 2.8): Input.fixed's code, the highway's plot with the track over it. */
    public static final byte RAIL_OVER = CityRuns.F_RAIL_OVER;

    /** A plot of the main line, from the rail gateway to the freight station: drawn as the main line, and an arterial or boulevard crossing it on a bridge (spec 4.3, D18). */
    public static final int M_MAIN = 32;
    /** A main-line plot drawn as double track: the city has a Freight Line (spec 4.3). */
    public static final int M_DOUBLE = 64;
    /** A plot of a siding laid inside a district's plan (Input.siding; batch FR7 slice 5, D14), and (SIDING_END) its first plot, beside the works' box, which carries the loading shed. */
    public static final byte SIDING_PLOT = 1, SIDING_END = 2;

    /** A siding's last plot, beside the works' box: drawn with the siding's loading shed, a small mark in TRANSPORT's colours (FR7 2026-10-18, CityRuns.SIDING; and a district plan's siding's SIDING_END, slice 5, set by CityMap). The marks' last bit, 128 (a mark byte is read with & 0xff). */
    public static final int M_SHED = 128;

    /** A road plot's kind past BuildingVisual's GRAVEL, PAVED and HIGHWAY (Painted.road, 0.7.88): a TRACK, a street the city has bought no road for (spec 2.5, R4). */
    public static final byte TRACK = 4;

    /* ------------------------------------------- the works at sea (0.7.97) */

    /** A plot's work at sea (Input.sea, Painted.sea's low two bits): a terminal's quay, out over the water from its box (CityShore)... */
    public static final byte QUAY = 1;
    /** ...an offshore platform's jacket... */
    public static final byte JACKET = 2;
    /** ...a platform well, on the middle of its sea site. */
    public static final byte WELL = 3;
    /** The low two bits of Painted.sea. */
    public static final int SEA_WORK = 3;
    /** Painted.sea's bit for a plot a platform's safety ring crosses... */
    public static final int SEA_RING = 4;
    /** ...and for one a crude pipeline crosses (buried: it takes no plot, and is drawn over what stands there). */
    public static final int SEA_PIPE = 8;

    /** A platform's safety zone, drawn as a faint ring about its jacket: 500 m (the research's 3.3 [W32]). */
    public static final double PLATFORM_ZONE_M = 500;

    /** ...its radius in plots: 16.7. */
    public static final double RING_PLOTS = PLATFORM_ZONE_M / World.PLOT_M;

    /** A jacket's side, in plots: 2, 60 m - mockup 3's platform, 12 px at 6 m a pixel (72 m), in whole plots (star O13-6). */
    public static final int JACKET_PLOTS = 2;

    /* ------------------------------------------------------ a site's state */

    /** A site on ground the city does not own. */
    public static final int UNOWNED = 0;
    /** ...on the city's ground, its holding not yet worked. */
    public static final int UNWORKED = 1;
    /** ...in the holding being worked: drawn half grey. */
    public static final int WORKING = 2;
    /** ...in a holding worked out: drawn grey (the mockup's star 7). */
    public static final int WORKED_OUT = 3;

    /* ------------------------------------------------- a street's code (0.7.88) */

    /** A plot's street as its district's plan gives it the painter (CityMap.Drawn, Input.street), a byte: its kind in the low three bits - DistrictPlan's NONE to UNDER... */
    public static final int S_KIND = 7;
    /** ...its surface's width in bits 3 and 4: 1 half (15 m), 2 full (30 m), 0 none... */
    public static final int S_WIDTH_SHIFT = 3;
    /** ...its role in bits 5 and 6: 0 a cell's street (or one along a cut, or the join's), S_ARTERIAL, S_BOULEVARD, S_ACCESS... */
    public static final int S_ROLE_SHIFT = 5;
    /** ...those roles' values, an arterial's 1 and a boulevard's 2 (DistrictPlan's ROLE_ARTERIAL and ROLE_BOULEVARD), and (batch FR7) an access road's 3 (ROLE_ACCESS)... */
    public static final int S_ARTERIAL = 1, S_BOULEVARD = 2, S_ACCESS = 3;
    /** ...and a bridge over fresh water in bit 7. */
    public static final int S_BRIDGE = 0x80;

    /** A painted street plot's role (Painted.role): a cell's street... */
    public static final byte STREET = 1;
    /** ...an arterial, on a cell's ring (every 32 plots, 960 m)... */
    public static final byte ARTERIAL = 2;
    /** ...a boulevard's, either row of a boulevard cell's arterials... */
    public static final byte BOULEVARD = 3;
    /** ...and (batch FR7, D17) an access road, the street from a port's, a yard's or a depot's gate to the highway's ramp or the arterial grid: an arterial for the junctions it makes. */
    public static final byte ACCESS = 4;

    /* =====================================================================
       THE NETWORK'S RULES, IN PLOTS (0.7.72, batch N3; the plan's since
       0.7.88, the runs' since 0.7.89)
       ===================================================================== */

    /**
     * The + junction floor: 8 plots - eight House footprints (a House's 8,000
     * sq ft is drawn on one whole plot, BuildingVisual.footprint()), Jerus's
     * "about 8 houses' length" from one + junction to the next (star N3-1).
     * The plan's lattice (DistrictPlan.LATTICE): its streets run on lines
     * this many plots apart, so every + junction is one of its nodes.
     */
    public static final int JUNCTION_APART = 8;

    /** A building is near a road when one lies within this many plots of it, across corners: 4, half the junction floor - a block between streets at the floor is 7 plots across, and its middle plot 4 from them (star N3-2). */
    public static final int REACH = JUNCTION_APART / 2;

    /**
     * A street's longest crossing of bridgeable water (fresh, and since ET6 the
     * shallow sea; World.bridgeable()), gravel or paved: 6 plots (180 m), the
     * mockup's paved bridge (its star 1); gravel's too since 0.7.77 (batch N5;
     * Jerus, 2026-10-08: "gravel road bridge rivers sure"). The plan's street
     * bridge (DistrictPlan.STREET_BRIDGE, spec 2.4); ET6 (D12) leaves it
     * where it was.
     */
    public static final int STREET_BRIDGE = 6;

    /**
     * The longest crossing of bridgeable water, in plots, by road kind: gravel
     * and paved STREET_BRIDGE, a highway 34 plots (1,020 m; est.,
     * spec-earth2-terrain 6.2 / D12, Jerus 2026-10-12 "all rec" - 14 plots,
     * 420 m, refused Halifax's Macdonald and MacKay bridges, about 805 to
     * 820 m of water on earth-2). An arterial's is not this: since ET6 it is
     * its own, DistrictPlan.ARTERIAL_BRIDGE, 14 plots.
     */
    static final int[] MAX_BRIDGE = { 0, STREET_BRIDGE, STREET_BRIDGE, 34 };

    /** The longest crossing of bridgeable water a railway's track makes: 34 plots (1,020 m; est., spec-earth2-terrain 6.2 / D12), as a highway's (star N3-6) - 14 until ET6, which Halifax's two bridges outspan. */
    public static final int RAIL_BRIDGE = 34;

    /** A building's box in Input.boxes with this bit set is the part, on the tile, of a building counted on another (FX5 Y2): a yard whose box spans tiles is counted on the tile holding its first plot, and on the others is only its part, drawn there (Painted.bpart). Above CityMap.PACKED_BIT. */
    public static final int PART_BIT = 1 << 21;

    /** Plots: the side of Input.curveRing, the tile and REACH plots about it on every side (FX5). */
    public static final int RING = TILE + 2 * REACH;

    /** Where plot (x, y) is in Input.curveRing, for x and y from -REACH to TILE + REACH - 1. */
    public static int ringIndex(int x, int y) {
        return (y + REACH) * RING + x + REACH;
    }

    /* ----- the crossings' ring (MF1, slice C) ----- */

    /**
     * How far past the tile the street ring and the avenue ring reach, in plots: 8 (MF1, 2026-10-28). A crossing is read whole
     * from every tile that draws a part of it, so its rectangle, the plots that prove it a junction and the roads that leave it
     * must all lie in the ring: a rectangle of seven plots with one column on the tile has its far plots 6 beyond the tile, the
     * road that leaves it 7 and the run that proves its last plot a junction 8. REACH (4) held a crossing of three plots or so;
     * a larger one on a tile's corner (on his slot 7's copy the avenues' origin, 7 x 4 plots; in FW4's playtest city one 3 x 5)
     * was read in a different size by each tile it lies on - two circles half a plot apart (Jerus, shot 11: "a half roundabout").
     * The building rule's REACH is not this: the plans read that, and it stays.
     */
    public static final int CROSS_REACH = 8;

    /** Plots: the side of Input.ring and Input.avenueRing, the tile and CROSS_REACH plots about it on every side. */
    public static final int CROSS_RING = TILE + 2 * CROSS_REACH;

    /** Where plot (x, y) is in Input.ring and Input.avenueRing, for x and y from -CROSS_REACH to TILE + CROSS_REACH - 1. */
    public static int crossIndex(int x, int y) {
        return (y + CROSS_REACH) * CROSS_RING + x + CROSS_REACH;
    }

    /** North, east, south, west. */
    static final int[] DX = { 0, 1, 0, -1 }, DY = { -1, 0, 1, 0 };

    /** The ints Input.reserve holds a reserve in: kind, stub, junction x and y, box x0, y0, w, h. */
    public static final int RESERVE_INTS = 8;

    /* =====================================================================
       THE INPUTS AND THE PICTURE
       ===================================================================== */

    /** What a tile is painted from: filled by CityMap (tileInput()), or by hand in a harness. */
    public static final class Input {
        /** The world's seed. */
        public long seed;
        /** The tile's column and row: plots / TILE. */
        public long tx, ty;
        /** Its ground, a World class a plot, in rows. */
        public final byte[] terrain = new byte[PLOTS];
        /** Its relief, a World relief a plot (FLAT, FOOTHILL, STEEP, VERY_STEEP) in rows as terrain is (ET1 slice D; spec-earth2-terrain 9.3): the second plane the ground is coloured by (TileRaster.colour()). All FLAT on a generated world, and by hand in a harness. */
        public final byte[] relief = new byte[PLOTS];
        /** Whether the city owns each plot. */
        public final boolean[] owned = new boolean[PLOTS];
        /** Each plot's street from its district's plan, in the S_ codes (0.7.88): the district's own, and on its first column and row the street the district west or north of it lays there where it lays it (CityMap.tileInput()); 0 for none. */
        public final byte[] street = new byte[PLOTS];
        /** ...and the street on each plot just outside the tile, north, east, south and west (TILE each, along the edge): what a street at the edge joins to, as the plans have it. */
        public final byte[] beyond = new byte[4 * TILE];
        /** ...and the street on every plot within CROSS_REACH of the tile, corners too (FX5; CROSS_REACH since MF1, once REACH): CROSS_RING * CROSS_RING S_ codes row by row from plot (-CROSS_REACH, -CROSS_REACH), the tile's own plots among them; what a crossing on a tile's corner is read whole from (crossIndex()). */
        public final byte[] ring = new byte[CROSS_RING * CROSS_RING];
        /** Each plot of the city's runs (CityRuns.fill(); CityMap's network's until 0.7.88): a highway's (BuildingVisual.HIGHWAY), the railway's track (RAIL) or the track bridging a highway (RAIL_OVER), 0 for none... */
        public final byte[] fixed = new byte[PLOTS];
        /** ...and those just outside the tile, as beyond. */
        public final byte[] fixedBeyond = new byte[4 * TILE];
        /** Each plot's marks from the runs (0.7.89): a highway's ramp (CityRuns.M_RAMP), a 45-degree stretch's (M_DIAG and its heading), (0.8.1) the main line's and its double track's (M_MAIN, M_DOUBLE)... */
        public final byte[] marks = new byte[PLOTS];
        /** ...and those just outside the tile, as beyond. */
        public final byte[] marksBeyond = new byte[4 * TILE];
        /** Each plot's siding from its district's plan (batch FR7 slice 5, D14): SIDING_PLOT where a siding the plan laid runs, SIDING_END at its first plot, beside the works' box, which carries the loading shed; 0 for none. The plan's own track over the ground the runs left: drawn as track (RAIL) but counted apart from the runs' (Painted.sidingLaid); the siding just outside the tile is in fixedBeyond. */
        public final byte[] siding = new byte[PLOTS];
        /** Each plot's avenue mark from the district plans (batch CL4, DistrictPlan.avenue): CityRuns.M_DIAG, its arm's heading at M_DIAG_SHIFT and M_CORNER on a corner of the staircase, 0 for none - the plots of the four 45-degree avenues, which TileRaster draws as one smooth band along each arm's line, not as the staircase's bars. A plot two arms share carries the first arm's mark; the origin's neighbourhood is drawn from avenueOx/avenueOy as well. */
        public final byte[] avenue = new byte[PLOTS];
        /** ...and the mark on every plot within CROSS_REACH of the tile, corners too (CL4; MF1 widened it with the street ring): CROSS_RING * CROSS_RING bytes row by row from plot (-CROSS_REACH, -CROSS_REACH), the tile's own plots among them (as ring is for the streets) - what a step across the tile's edge, a crossing on its corner and the band beside the last plot are read from (avenueAt()). Both districts that lay a plot lay it alike, so either's mark is the mark. */
        public final byte[] avenueRing = new byte[CROSS_RING * CROSS_RING];
        /** How many plots of avenueRing hold a mark: 0 when no avenue lies about the tile (the raster's fast path). */
        public int avenueMarks;
        /** The avenues' origin, the lattice node nearest the founding site, in the tile's plots (it may lie off the tile); Integer.MIN_VALUE for none - a harness's input without one draws the avenues from the marks alone. */
        public int avenueOx = Integer.MIN_VALUE, avenueOy = Integer.MIN_VALUE;
        /** The freight station's yard, its box's first plot in the world: the yard nearest the rail gateway, spec 4.2; MIN_VALUE for none. */
        public long stationX = Long.MIN_VALUE, stationY = Long.MIN_VALUE;
        /** The railway carries goods, so the freight station is a container yard, spec 4.3. */
        public boolean goodsByRail;
        /** How many of a yard's tracks have wagons standing, 0 to YARD_TRACKS. */
        public int wagonTracks;
        /** The types, by id (BuildingVisual.table()). */
        public BuildingVisual.Type[] types = new BuildingVisual.Type[0];

        /** The plan's buildings on it (0.7.88): how many, and each one's box as CityMap.box() packs it (x, y, w - 1, h - 1 at five bits each, PACKED_BIT when packed at the city's edge, PART_BIT when it is the part of a building counted on another tile: a yard across a seam, FX5 Y2) and its type id, two ints a building. */
        public int buildings;
        public int[] boxes = new int[128];
        /** ...its buildings by type id (a mine or well standing on a site is the site's, not counted): what a hover and a harness read. */
        public int[] counts = new int[0];

        /** How many sites lie on it. */
        public int sites;
        /** Each site's square, in plots of the tile (clipped to it): its first column and row, its last. */
        public int[] siteX0 = new int[16], siteY0 = new int[16], siteX1 = new int[16], siteY1 = new int[16];
        /** ...its resource's ordinal, its state (UNOWNED to WORKED_OUT), and the type id of the mine or well on it, or -1. */
        public int[] siteKind = new int[16], siteState = new int[16], siteMine = new int[16];
        /** ...and the site itself, its square's first plot in the world packed (x << 32 | y), unclipped: one site seen from the tiles it spans (0.7.64). */
        public long[] siteKey = new long[16];
        /** ...and its whole square in plots of the tile, unclipped (0.8.0, batch I14): what a pit's benches step down to the middle of, whichever tiles it spans. */
        public int[] siteFX0 = new int[16], siteFY0 = new int[16], siteFX1 = new int[16], siteFY1 = new int[16];

        /** Each plot's work at sea (0.7.97): a terminal's QUAY, a platform's JACKET, a platform WELL; 0 for none. */
        public final byte[] sea = new byte[PLOTS];
        /** The platforms whose safety ring (RING_PLOTS about its jacket's middle) may cross the tile: how many, and each one's middle in the tile's plots (it may lie off the tile). */
        public int rings;
        public double[] ringX = new double[4], ringY = new double[4];
        /** The crude pipelines that may cross it: how many, and each one's ends in the tile's plots, {from, to}. */
        public int pipes;
        public double[] pipeAX = new double[4], pipeAY = new double[4], pipeBX = new double[4], pipeBY = new double[4];

        /** The interchanges' reserves whose box reaches the tile (batch FR7, InterchangeGround.Site, the ones that got their ground): how many, and each as RESERVE_INTS ints - its kind, its stub's side, its junction plot (x, y) and its box (x0, y0, w, h), all in the tile's plots (they may lie off the tile). The raster draws the loops within them. */
        public int reserves;
        public int[] reserve = new int[4 * RESERVE_INTS];

        /** The avenue mark on plot (x, y) of the tile or within CROSS_REACH of it: 0 for none or for a plot farther out. */
        public int avenueAt(int x, int y) {
            if (avenueMarks == 0 || x < -CROSS_REACH || y < -CROSS_REACH || x >= TILE + CROSS_REACH || y >= TILE + CROSS_REACH) return 0;
            return avenueRing[crossIndex(x, y)] & 0xff;
        }

        /** Clears the avenues (the marks, their count and the origin); the arrays are reused. */
        public void clearAvenues() {
            if (avenueMarks != 0) {
                Arrays.fill(avenue, (byte) 0);
                Arrays.fill(avenueRing, (byte) 0);
            }
            avenueMarks = 0;
            avenueOx = avenueOy = Integer.MIN_VALUE;
        }

        /** Sets the mark on plot (x, y) within CROSS_REACH of the tile (a harness's hand-built avenue, or CityMap's fill); the tile's own plots go to avenue too. */
        public void setAvenue(int x, int y, int mark) {
            if (x < -CROSS_REACH || y < -CROSS_REACH || x >= TILE + CROSS_REACH || y >= TILE + CROSS_REACH) return;
            int r = crossIndex(x, y);
            if (avenueRing[r] == 0 && mark != 0) avenueMarks++;
            else if (avenueRing[r] != 0 && mark == 0) avenueMarks--;
            avenueRing[r] = (byte) mark;
            if (x >= 0 && y >= 0 && x < TILE && y < TILE) avenue[y * TILE + x] = (byte) mark;
        }

        /** A plot's curve mark (curve, curveRing; batch CL4, slice D): CV_OWN, a plot a curve is laid on (DistrictPlan.Curve.plots()); CV_BAND, a plot its band reaches that is not its own, kept free of buildings (Curve.band()); CV_END, with CV_OWN, a plot at either end of the curve's own plots - the dead end's last plot, the street it meets, a crescent's ring plot - which keeps its street's bars, the curve starting or ending at its middle. */
        public static final byte CV_OWN = 1, CV_BAND = 2, CV_END = 4;

        /** The curve marks of the tile's own plots (CL4, slice D), by plot: what CityMap's fill sets from the district plans' curves - the crescents' arcs and the shore's streets, which TileRaster draws as smooth bands along their lines, not as the staircases' bars. */
        public final byte[] curve = new byte[PLOTS];
        /** ...and on every plot within REACH of the tile, corners too: RING * RING bytes row by row from plot (-REACH, -REACH), the tile's own plots among them - what a bar's neighbour across the tile's edge is read from (curveAt()). */
        public final byte[] curveRing = new byte[RING * RING];
        /** How many plots of curveRing hold a mark: 0 when no curve lies about the tile (the raster's fast path). */
        public int curveMarks;
        /** The curves reaching the tile (CL4, slice D): how many, and each as CURVE_HEAD numbers - its kind (DistrictPlan.Curve.CRESCENT or SHORE), its radius, the count n of the numbers after - then its geometry as DistrictPlan.Curve.geom has it (a crescent's circle: centre x and y, radius, the angle to the arc's start, the signed sweep; a shore's simplified vertices x0, y0, x1, y1, ...), in the tile's plots (the curve may lie partly off the tile). curveLen numbers are held. */
        public int curves;
        public double[] curveGeom = new double[64];
        public int curveLen;
        /** The numbers before a curve's geometry in curveGeom: its kind, its radius and the count of numbers after. */
        public static final int CURVE_HEAD = 3;

        /** The curve mark on plot (x, y) of the tile or within REACH of it: 0 for none or for a plot farther out. */
        public int curveAt(int x, int y) {
            if (curveMarks == 0 || x < -REACH || y < -REACH || x >= TILE + REACH || y >= TILE + REACH) return 0;
            return curveRing[ringIndex(x, y)] & 0xff;
        }

        /** Clears the curves (the marks, the count and the geometry); the arrays are reused. */
        public void clearCurves() {
            if (curveMarks != 0) {
                Arrays.fill(curve, (byte) 0);
                Arrays.fill(curveRing, (byte) 0);
            }
            curveMarks = 0;
            curves = 0;
            curveLen = 0;
        }

        /** Adds `mark` to the curve marks of plot (x, y) within REACH of the tile (CityMap's fill, or a harness's hand-built curve); the tile's own plots go to curve too. */
        public void setCurvePlot(int x, int y, int mark) {
            if (mark == 0 || x < -REACH || y < -REACH || x >= TILE + REACH || y >= TILE + REACH) return;
            int r = ringIndex(x, y);
            if (curveRing[r] == 0) curveMarks++;
            curveRing[r] |= (byte) mark;
            if (x >= 0 && y >= 0 && x < TILE && y < TILE) curve[y * TILE + x] |= (byte) mark;
        }

        /** Adds a curve: its kind, its radius and its geometry (n numbers), in the tile's plots. */
        public void addCurve(int kind, double radius, double[] geom, int n) {
            if (curveLen + CURVE_HEAD + n > curveGeom.length) curveGeom = Arrays.copyOf(curveGeom, Math.max(curveGeom.length * 2, curveLen + CURVE_HEAD + n));
            curveGeom[curveLen] = kind;
            curveGeom[curveLen + 1] = radius;
            curveGeom[curveLen + 2] = n;
            System.arraycopy(geom, 0, curveGeom, curveLen + CURVE_HEAD, n);
            curveLen += CURVE_HEAD + n;
            curves++;
        }

        /** Copies the curves of `from` (marks, count and geometry), the arrays reused. */
        public void copyCurves(Input from) {
            clearCurves();
            if (from.curves == 0 && from.curveMarks == 0) return;
            System.arraycopy(from.curve, 0, curve, 0, PLOTS);
            System.arraycopy(from.curveRing, 0, curveRing, 0, from.curveRing.length);
            curveMarks = from.curveMarks;
            curves = from.curves;
            if (curveGeom.length < from.curveLen) curveGeom = new double[from.curveGeom.length];
            System.arraycopy(from.curveGeom, 0, curveGeom, 0, from.curveLen);
            curveLen = from.curveLen;
        }

        /** Clears the reserves; the array is reused. */
        public void clearReserves() { reserves = 0; }

        /** Adds a reserve: its kind (InterchangeGround.CLOVERLEAF or TRUMPET), its stub's side (-1 for none), its junction plot and its box, in the tile's plots. */
        public void addReserve(int kind, int stub, int x, int y, int x0, int y0, int w, int h) {
            if ((reserves + 1) * RESERVE_INTS > reserve.length) reserve = Arrays.copyOf(reserve, reserve.length * 2);
            int o = reserves * RESERVE_INTS;
            reserve[o] = kind; reserve[o + 1] = stub; reserve[o + 2] = x; reserve[o + 3] = y;
            reserve[o + 4] = x0; reserve[o + 5] = y0; reserve[o + 6] = w; reserve[o + 7] = h;
            reserves++;
        }

        /** The ints Input.yard holds a yard in (FX5 Y2): its box (x0, y0, w, h), its type id, its layout (TileRaster.yardLayout()'s east-west, line, span start and end), and 1 when it is the freight station. */
        public static final int YARD_INTS = 10;

        /** The yards whose box reaches the tile (FX5 Y2): how many, and each as YARD_INTS ints - its whole box in the tile's plots (it may lie off the tile, a yard a unit train long spanning two or three), its type, the layout of its fan as the trains' routes lay it, whether it is the freight station. The raster draws each whole, clipped to the tile, so a yard across a seam has one fan, two ladders and one shed. */
        public int yards;
        public int[] yard = new int[4 * YARD_INTS];

        /** Clears the yards; the array is reused. */
        public void clearYards() { yards = 0; }

        /** Adds a yard: its whole box in the tile's plots, its type id, its layout (TileRaster.yardLayout()'s four ints) and whether it is the freight station. */
        public void addYard(int x0, int y0, int w, int h, int type, int[] layout, boolean station) {
            addYard(x0, y0, w, h, type, layout, station, false);
        }

        /** ...and (MF1) whether it stands idle, its building gone (CityRuns.yardIdleSince()): the last int is 1 for the station, 2 for idle, 3 for both, and an idle yard is drawn with no wagons. */
        public void addYard(int x0, int y0, int w, int h, int type, int[] layout, boolean station, boolean idle) {
            if ((yards + 1) * YARD_INTS > yard.length) yard = Arrays.copyOf(yard, yard.length * 2);
            int o = yards * YARD_INTS;
            yard[o] = x0; yard[o + 1] = y0; yard[o + 2] = w; yard[o + 3] = h; yard[o + 4] = type;
            yard[o + 5] = layout[0]; yard[o + 6] = layout[1]; yard[o + 7] = layout[2]; yard[o + 8] = layout[3];
            yard[o + 9] = (station ? YARD_STATION : 0) | (idle ? YARD_IDLE : 0);
            yards++;
        }

        /** The bits of a yard's last int (YARD_INTS): the freight station, and (MF1) idle. */
        public static final int YARD_STATION = 1, YARD_IDLE = 2;

        /** Copies the yards of `from`, the array reused. */
        public void copyYards(Input from) {
            yards = from.yards;
            if (yard.length < from.yard.length) yard = new int[from.yard.length];
            System.arraycopy(from.yard, 0, yard, 0, from.yards * YARD_INTS);
        }

        /** The ints Input.bend holds a bend in (FX5): its net, corner x and y, incoming and outgoing headings (4), radius, tangent length, and 1 on double track. */
        public static final int BEND_DOUBLES = 10;

        /** The bends of the routes that reach the tile (FX5, TrackCurves): how many, and each as BEND_DOUBLES numbers in the tile's plots (the corner may lie off the tile). The raster draws each as an arc between its tangent points. */
        public int bends;
        public double[] bend = new double[4 * BEND_DOUBLES];

        /** The plots of the tile the bends replace (FX5): the plot's middle on a bend's path strictly inside its tangent points, the corner's included, with the bend's two legs its only track (a highway bend's, FX5 slice D: the highway's plots within its tangent length of the corner on its legs' lines, a 45-degree stretch's steps and corners among them). The raster draws such a plot as the arc, not as its cell. */
        public final boolean[] curved = new boolean[PLOTS];

        /** Clears the bends and the plots they replace; the arrays are reused. */
        public void clearBends() {
            bends = 0;
            Arrays.fill(curved, false);
        }

        /** Adds a bend: its net (TrackCurves.RAILWAY or HIGHWAY), its corner, the unit headings in and out of it, its radius and tangent length, all in the tile's plots, and whether it lies on double track. */
        public void addBend(int net, double x, double y, double ux, double uy, double vx, double vy, double r, double t, boolean doubled) {
            if ((bends + 1) * BEND_DOUBLES > bend.length) bend = Arrays.copyOf(bend, bend.length * 2);
            int o = bends * BEND_DOUBLES;
            bend[o] = net; bend[o + 1] = x; bend[o + 2] = y; bend[o + 3] = ux; bend[o + 4] = uy;
            bend[o + 5] = vx; bend[o + 6] = vy; bend[o + 7] = r; bend[o + 8] = t; bend[o + 9] = doubled ? 1 : 0;
            bends++;
        }

        /** Bend k as TrackCurves works it (its circle worked out). */
        public TrackCurves.Bend bendAt(int k) {
            int o = k * BEND_DOUBLES;
            return TrackCurves.Bend.of((int) bend[o], bend[o + 1], bend[o + 2], bend[o + 3], bend[o + 4], bend[o + 5], bend[o + 6], bend[o + 7], bend[o + 8]);
        }

        /** Whether bend k lies on double track. */
        public boolean bendDoubled(int k) { return bend[k * BEND_DOUBLES + 9] != 0; }

        /** Copies the bends and the curved plots of `from`, the arrays reused. */
        public void copyBends(Input from) {
            bends = from.bends;
            if (bend.length < from.bend.length) bend = new double[from.bend.length];
            System.arraycopy(from.bend, 0, bend, 0, from.bends * BEND_DOUBLES);
            System.arraycopy(from.curved, 0, curved, 0, PLOTS);
        }

        /**
         * Marks the plots the bends replace (curved), from the track the
         * input holds (fixed, fixedBeyond, and the plan's sidings): TrackCurves
         * names the plots of each bend (TrackCurves.replaced(); for a highway bend, FX5 slice D, TrackCurves.replacedHighway(), the highway's plots in fixed), and those
         * of the tile are kept, so a plot with a third arm - a T, a crossing -
         * keeps its straights, and the arc is drawn over it. Call it once the
         * bends and the track are in.
         */
        public void markCurved() {
            Arrays.fill(curved, false);
            TrackCurves.Rail rail = (x, y) -> {
                if (x >= 0 && y >= 0 && x < TILE && y < TILE) {
                    int i = y * TILE + x;
                    return fixed[i] == RAIL || fixed[i] == RAIL_OVER || siding[i] != 0;
                }
                byte f;
                if (y == -1 && x >= 0 && x < TILE) f = fixedBeyond[x];
                else if (x == TILE && y >= 0 && y < TILE) f = fixedBeyond[TILE + y];
                else if (y == TILE && x >= 0 && x < TILE) f = fixedBeyond[2 * TILE + x];
                else if (x == -1 && y >= 0 && y < TILE) f = fixedBeyond[3 * TILE + y];
                else return false;
                return f == RAIL || f == RAIL_OVER;
            };
            // The highway's, for a highway bend (FX5 slice D): a plot of the highway, as the raster reads them (highwayAt()).
            TrackCurves.Rail highway = (x, y) -> {
                if (x >= 0 && y >= 0 && x < TILE && y < TILE) return fixed[y * TILE + x] == BuildingVisual.HIGHWAY;
                byte f;
                if (y == -1 && x >= 0 && x < TILE) f = fixedBeyond[x];
                else if (x == TILE && y >= 0 && y < TILE) f = fixedBeyond[TILE + y];
                else if (y == TILE && x >= 0 && x < TILE) f = fixedBeyond[2 * TILE + x];
                else if (x == -1 && y >= 0 && y < TILE) f = fixedBeyond[3 * TILE + y];
                else return false;
                return f == BuildingVisual.HIGHWAY || f == RAIL_OVER;
            };
            for (int k = 0; k < bends; k++) {
                TrackCurves.Bend b = bendAt(k);
                boolean hw = b.net() == TrackCurves.HIGHWAY;
                for (int[] at : hw ? TrackCurves.replacedHighway(b, highway) : TrackCurves.replaced(b, rail)) {
                    if (at[0] < 0 || at[1] < 0 || at[0] >= TILE || at[1] >= TILE) continue;
                    int i = at[1] * TILE + at[0];
                    // The railway's plots, and (MF1) the plans' sidings' (a siding plot is track the runs did not lay: fixed 0).
                    if (fixed[i] == (hw ? BuildingVisual.HIGHWAY : RAIL) || !hw && fixed[i] == 0 && siding[i] != 0) curved[i] = true;
                }
            }
        }

        /** Clears the works at sea; the arrays are reused. */
        public void clearSea() {
            Arrays.fill(sea, (byte) 0);
            rings = 0;
            pipes = 0;
        }

        /** Adds a platform's ring about (x, y), in the tile's plots. */
        public void addRing(double x, double y) {
            if (rings == ringX.length) { ringX = Arrays.copyOf(ringX, rings * 2); ringY = Arrays.copyOf(ringY, rings * 2); }
            ringX[rings] = x;
            ringY[rings] = y;
            rings++;
        }

        /** Adds a pipe from (ax, ay) to (bx, by), in the tile's plots. */
        public void addPipe(double ax, double ay, double bx, double by) {
            if (pipes == pipeAX.length) {
                int n = pipes * 2;
                pipeAX = Arrays.copyOf(pipeAX, n); pipeAY = Arrays.copyOf(pipeAY, n); pipeBX = Arrays.copyOf(pipeBX, n); pipeBY = Arrays.copyOf(pipeBY, n);
            }
            pipeAX[pipes] = ax; pipeAY[pipes] = ay; pipeBX[pipes] = bx; pipeBY[pipes] = by;
            pipes++;
        }

        /** Clears the buildings; the arrays are reused. */
        public void clearBuildings() {
            buildings = 0;
            Arrays.fill(counts, 0);
        }

        /** Adds a building: its packed box and type id. */
        public void addBuilding(int box, int type) {
            if (2 * buildings + 2 > boxes.length) boxes = Arrays.copyOf(boxes, boxes.length * 2);
            boxes[2 * buildings] = box;
            boxes[2 * buildings + 1] = type;
            buildings++;
            if (type >= 0 && type < counts.length) counts[type]++;
        }

        /** Adds the part of a building that lies on this tile when the building is counted on another (FX5 Y2: a yard across a seam, counted in the tile holding its first plot): its packed box (marked PART_BIT) and type id, not counted. */
        public void addBuildingPart(int box, int type) {
            if (2 * buildings + 2 > boxes.length) boxes = Arrays.copyOf(boxes, boxes.length * 2);
            boxes[2 * buildings] = box | PART_BIT;
            boxes[2 * buildings + 1] = type;
            buildings++;
        }

        /** Copies the buildings of `from` as they stand, parts and counts included, the arrays reused. */
        public void copyBuildings(Input from) {
            buildings = from.buildings;
            if (boxes.length < from.boxes.length) boxes = new int[from.boxes.length];
            System.arraycopy(from.boxes, 0, boxes, 0, 2 * from.buildings);
            if (counts.length != from.counts.length) counts = new int[from.counts.length];
            System.arraycopy(from.counts, 0, counts, 0, from.counts.length);
        }

        /** Clears the sites; the arrays are reused. */
        public void clearSites() { sites = 0; }

        /** Adds a site: its square (clipped to the tile, and since 0.8.0 kept unclipped too), resource, state and the mine on it (-1 for none). */
        public void addSite(int x0, int y0, int x1, int y1, int kind, int state, int mine) {
            addSite(x0, y0, x1, y1, kind, state, mine, ((long) (x0 + tx * TILE) << 32) | ((y0 + ty * TILE) & 0xffffffffL));
        }

        /** ...with the site's own key (siteKey). */
        public void addSite(int x0, int y0, int x1, int y1, int kind, int state, int mine, long key) {
            if (sites == siteX0.length) {
                int n = sites * 2;
                siteX0 = Arrays.copyOf(siteX0, n); siteY0 = Arrays.copyOf(siteY0, n);
                siteX1 = Arrays.copyOf(siteX1, n); siteY1 = Arrays.copyOf(siteY1, n);
                siteKind = Arrays.copyOf(siteKind, n); siteState = Arrays.copyOf(siteState, n);
                siteMine = Arrays.copyOf(siteMine, n); siteKey = Arrays.copyOf(siteKey, n);
                siteFX0 = Arrays.copyOf(siteFX0, n); siteFY0 = Arrays.copyOf(siteFY0, n);
                siteFX1 = Arrays.copyOf(siteFX1, n); siteFY1 = Arrays.copyOf(siteFY1, n);
            }
            siteFX0[sites] = x0; siteFY0[sites] = y0; siteFX1[sites] = x1; siteFY1[sites] = y1;
            siteX0[sites] = Math.max(0, x0); siteY0[sites] = Math.max(0, y0);
            siteX1[sites] = Math.min(TILE - 1, x1); siteY1[sites] = Math.min(TILE - 1, y1);
            siteKind[sites] = kind; siteState[sites] = state; siteMine[sites] = mine; siteKey[sites] = key;
            sites++;
        }

        /** Whether any of its plots is owned. */
        public boolean anyOwned() {
            for (boolean b : owned) if (b) return true;
            return false;
        }
    }

    /** A painted tile: what each plot is, and every building on it. Reused between calls. */
    public static final class Painted {
        /** Each plot's use: EMPTY, ROAD, BUILDING, FIELD or RAIL. */
        public final byte[] use = new byte[PLOTS];
        /** A road plot's kind: BuildingVisual's GRAVEL, PAVED or HIGHWAY, or TRACK (0.7.88); on a RAIL plot the kind of the street crossing the track there, or 0. */
        public final byte[] road = new byte[PLOTS];
        /** A street plot's surface (0.7.88): 1 half width (15 m), 2 full (30 m), 0 for a track, a highway's own plot or none. */
        public final byte[] width = new byte[PLOTS];
        /** A street plot's role (0.7.88): STREET, ARTERIAL or BOULEVARD; 0 for a highway's own plot or none. */
        public final byte[] role = new byte[PLOTS];
        /** A highway's plot a street passes beneath (0.7.88; spec 2.7: elevated). */
        public final boolean[] beneath = new boolean[PLOTS];
        /** What the city's runs lay on each plot, as Input.fixed (0.7.89): their track and highways under a building too - a yard over its track, a mine on its site beneath a highway or across a track. */
        public final byte[] run = new byte[PLOTS];
        /** A road plot (or the track) that bridges fresh water - and, since ET4, a run's plot on STEEP ground: a viaduct, drawn as the bridge it is. */
        public final boolean[] bridge = new boolean[PLOTS];
        /** A run's plot (a highway's, the track, the track over a highway) on VERY_STEEP dry ground (ET4; spec-earth2-terrain 4.3): a tunnel, drawn as its ground with a dashed line and a portal at each end (TileRaster's THE WAYS AS LINES). */
        public final boolean[] tunnel = new boolean[PLOTS];
        /** The building on a plot, its index + 1; 0 for none. */
        public final short[] bld = new short[PLOTS];
        /** The site a plot lies in, its index + 1; 0 for none. */
        public final short[] site = new short[PLOTS];
        /** The buildings: each one's box in plots and type id. */
        public int[] bx = new int[256], by = new int[256], bw = new int[256], bh = new int[256], btype = new int[256];
        /** The site a mine or well stands on, or -1. */
        public int[] bsite = new int[256];
        /** Whether it was packed at the city's edge, the city having no room for it in any district's plan (R7). */
        public boolean[] bpacked = new boolean[256];
        /** Whether it is the part of a building counted on another tile (PART_BIT, FX5 Y2): a yard's, on a tile its first plot is not on. */
        public boolean[] bpart = new boolean[256];
        /** How many buildings were drawn, and how many of them packed (R7). */
        public int buildings, packed;
        /** Street plots laid by kind [0, gravel, paved, highway, track] - a crossing of the track among them - and their surface in half plots by kind [0, gravel, paved, highway]. */
        public final int[] streets = new int[5], halves = new int[4];
        /** A highway's own plots laid, the railway's track laid (since 0.7.89 under a building too: a yard, a mine), and the plots where a street crosses the track. */
        public int highwayPlots, railLaid, crossings;
        /** The plots of siding the district plans lay on the tile (Input.siding; batch FR7 slice 5): track drawn beside the runs', and not among them. */
        public int sidingLaid;
        /** What each plot carries at sea (0.7.97): its work (SEA_WORK's QUAY, JACKET or WELL), and SEA_RING and SEA_PIPE where a platform's ring or a pipe crosses it. */
        public final byte[] sea = new byte[PLOTS];
        /** The plots of quay, of jacket and of platform well drawn, and those a ring or a pipe crosses: what MapCheck sums over the tiles to see each drawn once. */
        public int quayPlots, jacketPlots, wellPlots, ringPlots, pipePlots;

        void reset() {
            Arrays.fill(use, EMPTY);
            Arrays.fill(road, (byte) 0);
            Arrays.fill(width, (byte) 0);
            Arrays.fill(role, (byte) 0);
            Arrays.fill(beneath, false);
            Arrays.fill(run, (byte) 0);
            Arrays.fill(bridge, false);
            Arrays.fill(tunnel, false);
            Arrays.fill(bld, (short) 0);
            Arrays.fill(site, (short) 0);
            Arrays.fill(streets, 0);
            Arrays.fill(halves, 0);
            Arrays.fill(sea, (byte) 0);
            buildings = packed = highwayPlots = railLaid = crossings = sidingLaid = 0;
            quayPlots = jacketPlots = wellPlots = ringPlots = pipePlots = 0;
        }

        int add(int x0, int y0, int w, int h, int type, int siteIndex, boolean packedOne) {
            if (buildings == bx.length) {
                int n = buildings + buildings / 2;
                bx = Arrays.copyOf(bx, n); by = Arrays.copyOf(by, n); bw = Arrays.copyOf(bw, n); bh = Arrays.copyOf(bh, n);
                btype = Arrays.copyOf(btype, n); bsite = Arrays.copyOf(bsite, n); bpacked = Arrays.copyOf(bpacked, n);
                bpart = Arrays.copyOf(bpart, n);
            }
            bx[buildings] = x0; by[buildings] = y0; bw[buildings] = w; bh[buildings] = h;
            btype[buildings] = type; bsite[buildings] = siteIndex; bpacked[buildings] = packedOne; bpart[buildings] = false;
            if (packedOne) packed++;
            return buildings++;
        }

        /** Whether plot i holds a street or a highway: a road plot, or the track where a street crosses it. */
        public boolean isRoad(int i) {
            return use[i] == ROAD || (use[i] == RAIL && road[i] != 0);
        }
    }

    /** A street code's painted kind: GRAVEL, PAVED, HIGHWAY (a highway's plots laid as a street) or TRACK - a seam no district surfaced is a track - and 0 for none or a street beneath a highway. */
    public static int kindOf(int code) {
        switch (code & S_KIND) {
            case DistrictPlan.GRAVEL:  return BuildingVisual.GRAVEL;
            case DistrictPlan.PAVED:   return BuildingVisual.PAVED;
            case DistrictPlan.HIGHWAY: return BuildingVisual.HIGHWAY;
            case DistrictPlan.TRACK:
            case DistrictPlan.SEAM:    return TRACK;
            default:                   return 0;
        }
    }

    /** A street code's role as painted: STREET, ARTERIAL or BOULEVARD. */
    public static byte roleOf(int code) {
        int r = (code >> S_ROLE_SHIFT) & 3;
        return r == S_BOULEVARD ? BOULEVARD : r == S_ARTERIAL ? ARTERIAL : r == S_ACCESS ? ACCESS : STREET;
    }

    /* =====================================================================
       THE PAINT
       ===================================================================== */

    /** Paints a tile from its inputs into p. */
    public static void paint(Input in, Painted p) {
        p.reset();
        // The sites first: their plots are fields.
        for (int k = 0; k < in.sites; k++) {
            for (int y = in.siteY0[k]; y <= in.siteY1[k]; y++) {
                for (int x = in.siteX0[k]; x <= in.siteX1[k]; x++) {
                    int i = y * TILE + x;
                    if (p.site[i] == 0) {
                        p.site[i] = (short) (k + 1);
                        p.use[i] = FIELD;
                    }
                }
            }
        }
        standMines(in, p);
        // The city's highways and track, plot for plot (0.7.89, its runs): every plot counted, a mine on its site standing under a
        // highway (elevated, drawn over it) or across the track; the railway over a highway is the highway's plot with its track on
        // a bridge (RAIL_OVER).
        // ET4 (2026-10-25; spec-earth2-terrain 4.3, D10): the runs cross any relief (CityRuns lays on dry ground and reads none),
        // and this is where the map says what they cross. A run's plot on STEEP ground is a viaduct, a bridge as one over fresh
        // water is (p.bridge: its deck, and a straight plot in every pass that treats a bridge's so); on VERY_STEEP dry ground a
        // tunnel (p.tunnel: the raster draws the ground, a dashed line and a portal at each end). The model prices the works at
        // the city's mix of ground (RunWorks); the map draws where the run actually lies. A plan's streets never stand on steep
        // ground (ET2's unfit[]), so the streets' loop below keeps its bridge rule: fresh water and the plan's own bridges.
        for (int i = 0; i < PLOTS; i++) {
            byte f = in.fixed[i];
            if (f == 0) continue;
            p.run[i] = f;
            if (f == RAIL || f == RAIL_OVER) p.railLaid++;
            if (f != RAIL) p.highwayPlots++;
            if (p.use[i] == BUILDING && f != RAIL) continue;
            boolean wet = World.bridgeable(in.terrain[i]);
            if (f == RAIL) {
                // A mine keeps its box, with the main line visible across the site.
                p.use[i] = RAIL;
                p.bld[i] = 0;
            } else {
                p.use[i] = ROAD;
                p.road[i] = (byte) BuildingVisual.HIGHWAY;
            }
            p.bridge[i] = wet || in.relief[i] == World.STEEP;
            p.tunnel[i] = !wet && World.dry(in.terrain[i]) && in.relief[i] == World.VERY_STEEP;
        }
        // The sidings the district's plan laid (batch FR7 slice 5, D14): track over the open ground it chose, and under a street a level
        // crossing (the street loop below); the runs' own plots and a building keep theirs.
        for (int i = 0; i < PLOTS; i++) {
            if (in.siding[i] == 0 || in.fixed[i] != 0 || p.use[i] == BUILDING) continue;
            p.use[i] = RAIL;
            p.sidingLaid++;
        }
        // The plan's streets: each plot's surface, width and role; across the track a level crossing, beneath a highway a street passing under;
        // across a mine born on it, the street (a street on a mine's site, a run's plot left as it was: FB9's THE STREET ACROSS A MINE).
        for (int i = 0; i < PLOTS; i++) {
            int code = in.street[i] & 0xff;
            if ((code & S_KIND) == DistrictPlan.NONE) continue;
            if (p.use[i] == BUILDING && acrossMine(in, p, i, code)) {
                p.use[i] = EMPTY;
                p.bld[i] = 0;
            }
            if (p.use[i] == BUILDING) continue;
            if (p.use[i] == ROAD && p.road[i] == BuildingVisual.HIGHWAY && in.fixed[i] != 0 || (code & S_KIND) == DistrictPlan.UNDER) {
                if (p.use[i] == ROAD && p.road[i] == BuildingVisual.HIGHWAY) {
                    p.beneath[i] = true;
                    continue;
                }
                // A street beneath a highway the tile has no run of (the plan's, at the frame's edge): drawn as a track.
                code = DistrictPlan.TRACK | (code & ~S_KIND);
            }
            int kind = kindOf(code);
            if (kind == 0) continue;
            int w = (code >> S_WIDTH_SHIFT) & 3;
            if (kind == TRACK) w = 0;
            if (p.use[i] == RAIL) p.crossings++;
            else p.use[i] = ROAD;
            p.road[i] = (byte) kind;
            p.width[i] = (byte) w;
            p.role[i] = roleOf(code);
            p.bridge[i] = (code & S_BRIDGE) != 0 || World.bridgeable(in.terrain[i]);
            p.tunnel[i] = false;
            p.streets[kind]++;
            if (kind != TRACK) p.halves[kind] += w;
        }
        // The buildings, each on its box.
        for (int b = 0; b < in.buildings; b++) {
            int box = in.boxes[2 * b], type = in.boxes[2 * b + 1];
            int x0 = box & 31, y0 = (box >> 5) & 31, w = ((box >> 10) & 31) + 1, h = ((box >> 15) & 31) + 1;
            boolean packed = (box & CityMap.PACKED_BIT) != 0;
            int k = p.add(x0, y0, w, h, type, -1, packed);
            p.bpart[k] = (box & PART_BIT) != 0;
            for (int y = y0; y < Math.min(TILE, y0 + h); y++) {
                for (int x = x0; x < Math.min(TILE, x0 + w); x++) {
                    int i = y * TILE + x;
                    p.use[i] = BUILDING;
                    p.bld[i] = (short) (k + 1);
                }
            }
        }
        atSea(in, p);
    }

    /* =====================================================================
       AT SEA (0.7.97, batch O13; docs/studies/spec-oil.md 2.12, the research's
       3.3 and 4.4; spec-roads-and-ports.md 2.8)

       What the city has on the water, drawn over it: a terminal's quay, out
       from its box on the shore (CityShore); an offshore platform's jacket on
       its field, its wells on their sea sites, and the faint ring of its
       500 m safety zone; and a crude pipeline from its field toward the
       founding site, buried, so it takes no plot and is drawn over whatever
       stands there. A ring or a pipe is a line, not plots: the plots it
       crosses are marked - each the same from whichever tile it is seen, so
       across a screen's tiles every one is drawn once (MapCheck 9) - and the
       raster draws the line itself through them (TileRaster's AT SEA).
       ===================================================================== */

    /** The works at sea on the tile, into p.sea and its counts. */
    static void atSea(Input in, Painted p) {
        for (int i = 0; i < PLOTS; i++) {
            byte s = in.sea[i];
            if (s == 0) continue;
            p.sea[i] = s;
            if (s == QUAY) p.quayPlots++;
            else if (s == JACKET) p.jacketPlots++;
            else if (s == WELL) p.wellPlots++;
        }
        for (int r = 0; r < in.rings; r++) {
            double cx = in.ringX[r], cy = in.ringY[r];
            int x0 = (int) Math.max(0, Math.floor(cx - RING_PLOTS - 1)), x1 = (int) Math.min(TILE - 1, Math.ceil(cx + RING_PLOTS + 1));
            int y0 = (int) Math.max(0, Math.floor(cy - RING_PLOTS - 1)), y1 = (int) Math.min(TILE - 1, Math.ceil(cy + RING_PLOTS + 1));
            for (int y = y0; y <= y1; y++) {
                for (int x = x0; x <= x1; x++) {
                    if (!ringCrosses(cx, cy, x, y)) continue;
                    p.sea[y * TILE + x] |= SEA_RING;
                    p.ringPlots++;
                }
            }
        }
        for (int q = 0; q < in.pipes; q++) {
            double ax = in.pipeAX[q], ay = in.pipeAY[q], bx = in.pipeBX[q], by = in.pipeBY[q];
            int x0 = (int) Math.max(0, Math.floor(Math.min(ax, bx))), x1 = (int) Math.min(TILE - 1, Math.floor(Math.max(ax, bx)));
            int y0 = (int) Math.max(0, Math.floor(Math.min(ay, by))), y1 = (int) Math.min(TILE - 1, Math.floor(Math.max(ay, by)));
            for (int y = y0; y <= y1; y++) {
                for (int x = x0; x <= x1; x++) {
                    if (!segmentCrosses(ax, ay, bx, by, x, y)) continue;
                    p.sea[y * TILE + x] |= SEA_PIPE;
                    p.pipePlots++;
                }
            }
        }
    }

    /** Whether a ring of RING_PLOTS about (cx, cy) crosses the plot whose corner is (x, y): it passes between the plot's nearest point and its farthest corner. */
    public static boolean ringCrosses(double cx, double cy, double x, double y) {
        double nx = Math.max(x, Math.min(cx, x + 1)) - cx, ny = Math.max(y, Math.min(cy, y + 1)) - cy;
        double fx = Math.max(Math.abs(x - cx), Math.abs(x + 1 - cx)), fy = Math.max(Math.abs(y - cy), Math.abs(y + 1 - cy));
        return nx * nx + ny * ny < RING_PLOTS * RING_PLOTS && fx * fx + fy * fy > RING_PLOTS * RING_PLOTS;
    }

    /** Whether the segment from (ax, ay) to (bx, by) runs through the plot whose corner is (x, y): some length of it inside the plot (Liang-Barsky). */
    public static boolean segmentCrosses(double ax, double ay, double bx, double by, double x, double y) {
        double dx = bx - ax, dy = by - ay, t0 = 0, t1 = 1;
        double[] p = { -dx, dx, -dy, dy }, q = { ax - x, x + 1 - ax, ay - y, y + 1 - ay };
        for (int k = 0; k < 4; k++) {
            if (p[k] == 0) {
                if (q[k] < 0) return false;
                continue;
            }
            double r = q[k] / p[k];
            if (p[k] < 0) t0 = Math.max(t0, r); else t1 = Math.min(t1, r);
        }
        return t1 - t0 > 1e-9 && (t1 - t0) * Math.hypot(dx, dy) > 1e-9;
    }

    /* --------------------------------------------- the mines on their sites */

    /*
     * THE STREET ACROSS A MINE (batch FB9, 2026-11-18; BF1-M, DM3-R). A plan lays no street on a mine's site (SITE_MINED bars a
     * cell's lines, the join, the wall's way and the avenues), but a mine born on a site after a cell's street was laid across it
     * - a site record the plan replays at its month (DM2) - leaves that street in the plan, as FX7 leaves a street under a run laid
     * later and MF2 the cells' streets under a reserve: the buildings beside it stand by it, and it is the network's. standMines()
     * stands the mine on the whole of its site first, and the streets' loop skipped every plot a building stood on, so the street's
     * plots were drawn as the mine: their surface counted by the plan and drawn by nobody, the street beyond the mine a piece the
     * city's own ground joins, and the buildings it served beyond REACH of any drawn street.
     * WHY: MapCheck's played city on 0.9.148 had a mine born at m66 on six plots of a cell's arterial: 3 paved plots of 156 not
     * drawn and its 12-plot stub beyond the mine a piece apart (MapCheck 1 and 8). BF1-M's 67-plot piece on BF1's path and
     * DM3-R's 1.5 plots and six buildings beyond REACH on HW1's were the same arterial, mine and stub. Taking the street up in the
     * plan instead (tried first) left the boxes beside a mine out of reach of every street (PlanCheck 14 (g): 12 of 402 rim
     * districts of the dense city), MF2's finding for a reserve.
     * HOW: a plan street on a plot a mine stands on, with no run of the city's on it (a highway over a mine still stands over it
     * and its street beneath it is the mine's, as before), is drawn as the street, the mine on the rest of its site; TileRaster
     * keeps the street's pixels inside the mine's box (THE STREET ACROSS A MINE there).
     */

    /** Whether plot i, a mine's, carries the plan's street `code` across it: a mine stands there (Painted.bsite), no run lies on it, and the street is one the loop paints (kindOf()), not one passing under a highway. */
    static boolean acrossMine(Input in, Painted p, int i, int code) {
        int b = p.bld[i] - 1;
        return b >= 0 && p.bsite[b] >= 0 && in.fixed[i] == 0 && (code & S_KIND) != DistrictPlan.UNDER && kindOf(code) != 0;
    }

    /** Each site with a mine or well on it: the mine on the whole of the site's plots here, whoever owns the ground and whatever it is - the field is the city's (0.7.64: an offshore well stands on its water, and a site of a field whose centre the city bought, lying past its ground, still carries its mine). */
    private static void standMines(Input in, Painted p) {
        for (int k = 0; k < in.sites; k++) {
            int type = in.siteMine[k];
            if (type < 0) continue;
            int x0 = TILE, y0 = TILE, x1 = -1, y1 = -1;
            int b = -1;
            for (int y = in.siteY0[k]; y <= in.siteY1[k]; y++) {
                for (int x = in.siteX0[k]; x <= in.siteX1[k]; x++) {
                    int i = y * TILE + x;
                    if (p.use[i] != FIELD || p.site[i] != k + 1) continue;
                    if (b < 0) b = p.add(0, 0, 0, 0, type, k, false);
                    p.use[i] = BUILDING;
                    p.bld[i] = (short) (b + 1);
                    x0 = Math.min(x0, x); y0 = Math.min(y0, y); x1 = Math.max(x1, x); y1 = Math.max(y1, y);
                }
            }
            if (b < 0) continue;
            p.bx[b] = x0; p.by[b] = y0; p.bw[b] = x1 - x0 + 1; p.bh[b] = y1 - y0 + 1;
        }
    }
}
