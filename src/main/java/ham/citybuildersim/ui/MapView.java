package ham.citybuildersim.ui;

import ham.citybuildersim.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.CompletableFuture;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.LinkedBlockingQueue;
import java.util.concurrent.ThreadPoolExecutor;
import java.util.concurrent.TimeUnit;
import javafx.animation.AnimationTimer;
import javafx.application.Platform;
import javafx.geometry.HPos;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.geometry.VPos;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.Label;
import javafx.scene.image.PixelFormat;
import javafx.scene.image.WritableImage;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.paint.ImagePattern;
import javafx.scene.shape.FillRule;
import javafx.scene.text.TextAlignment;
import static ham.citybuildersim.ui.Pieces.*;

/**
 * The city map on screen: one Canvas the land office shows small, 600 x 400, and Expand lays over the window to pan and zoom, drawn from the model's map by levels of detail - painted tiles a few at a time each frame, the far nodes from the world's ground and the district pictures (0.7.128), and expanded on the real Earth a globe (0.7.135) - with the city's block lines, its edge, its offers hatched and numbered by place, and its deposits over it, a scale bar, and what is under the pointer.
 *
 * WHY THIS EXISTS (0.7.61, batch J4; the project's spec-land.md 2.6 and
 * 2.8). Jerus: click a side to see its ten offers (six since 0.7.67), the
 * map always in view in the land office, an Expand that fills the window
 * and pans and zooms.
 * The model's map (CityMap, J3 and J3b) counts the city's buildings by
 * district and paints any tile from them; this draws it. What it draws by -
 * the transform, the level of detail, the tiles a screen asks for, what a
 * click picks, a tile's stamp - is arithmetic in the model's package
 * (MapFrame, LandMap, MapTiles), which MapCheck holds; this class is the
 * toolkit's half, checked by eye on the PC.
 *
 * TWO VIEWS, ONE CANVAS AND ONE SET OF CACHES (spec-land 2.6): the small map
 * opens on the city's ground with MapFrame.OPENING_MARGIN round it and stays
 * there (star: the page scrolls under the wheel, so the small map neither
 * pans nor zooms; a click selects a side or an offer, a hover names what is
 * under the pointer and lights an offer). Expand moves the canvas
 * into UserInterface's pane over the window (City History's, 0.7.23; since
 * MS1 under the window's own header, which stays in view - the clock, the
 * money block, the five tiles - rather than over it): a drag from anywhere
 * but ground that may be picked pans (an offer's free ground, a block that
 * may be picked or is, BL1; and a right or middle drag from
 * anywhere), the wheel zooms by MapFrame.ZOOM_STEP a notch at the pointer,
 * + and - zoom, 0 fits, Esc closes, and since 0.7.135 W, A, S and D pan
 * (the arrows stay the clock's speed, as on City History's full screen);
 * a legend and a hover
 * card (the ground, whose it is - the centre, a purchase, an offer and its
 * price - the fields and their tonnes, and at L0 the building or road; on
 * Earth, since 0.7.119, how far and which way from the nearest place, and
 * the geologic province: LandMap.earthWords()).
 *
 * PAINTING IN THE BACKGROUND ON THE FX THREAD (spec-land 2.6): each frame
 * paints the tiles in view that have no picture, or whose stamp moved, from
 * the middle out, for at most FRAME_MS; a tile not painted yet shows another
 * level's picture of it meanwhile, the coarser first. A month, or a
 * purchase, changes the map's version (MapTiles.version()); the view then
 * stamps the tiles it shows again, and repaints only those whose stamp moved;
 * the far nodes, since batch UP3, only those whose key moved
 * (MapTiles.nodeKey()), and the minimap's stamp at most every
 * MiniMap.STAMP_EVERY_MS, from its kept layers.
 *
 * OFF THE FX THREAD, ONLY ARITHMETIC (the orchestrator's brief): CityMap is
 * not thread-safe, so the first draw of a city's map is a draft - the land
 * copied, the counts as they stood (Game.mapDraft()) - drawn on WORKER and
 * kept back on the FX thread (Game.adoptMap()); the far nodes' ground is
 * read from the world (MapTiles.nodeTerrain(), World is safe) on WORKER and
 * coloured on the FX thread; and since 0.7.88 (batch RD2) the district plans
 * the tiles are painted from: a tile whose plans are not drawn
 * (MapTiles.ready()) hands out their jobs (MapTiles.jobs(): the inputs read
 * here, the ground read and the plan drawn on WORKER, in order) and shows
 * another level's picture until they come back and are kept here
 * (CityMap.adopt()); and since 0.7.128 (batch MM1) the far nodes' district
 * pictures, drawn with those plans: a node drawn without a picture it would
 * sample (MapTiles.nodePixels()) hands out its district's plan jobs
 * (CityMap.pictureJobs()) while the view's districts fit what the map keeps
 * (MapTiles.picturesFit()), the frame's in one task on WORKER, and is drawn
 * again once they are kept. Nothing on WORKER touches a node of the scene.
 *
 * THE OVERLAY ON THE BLOCK GRID (0.7.69, batch M5; the project's
 * spec-grid.md 2.4): the offers are rectangles of whole blocks, hatched on
 * their free ground and numbered by place as the office's rows are; the
 * city's edge is runs along block lines, drawn crisp and stepped on the
 * pixels just inside it; and the city's block grid is drawn faint where a
 * block is big enough to see. Where each falls on the screen's pixels is
 * MapFrame's arithmetic (onScreen(), runOnScreen(), blockLines()), so
 * MapCheck holds it; the edge and each offer's cut-outs are found once a
 * purchase or a listing, not every frame.
 *
 * THE BOATS (0.7.97, batch O13; docs/studies/spec-oil.md 2.10,
 * spec-roads-and-ports.md 4): over the tiles, each terminal's lane out to sea -
 * its route (CityMap's
 * THE SEA ROUTES, found on WORKER and kept here) - from L2 in, and from L1 in
 * the boats on it: the month's calls (BoatSchedule) where the game's clock
 * puts them, a boat-month BOAT_GAME_MONTHS of the game's, so a month of
 * ships plays as BoatSchedule.MONTH_SECONDS at 1x and stands while the clock
 * is paused; each boat's shape and colours ShipShapes'. While any is in view
 * the frame goes on and draws again whenever the clock moves them.
 *
 * THE WORLD LINE (0.8.1, batch FR0; spec-freight 4.1, D13): on the plane,
 * over the tiles, the city's highway and main line run on from where they
 * leave its ground along their way out over dry ground, as far as the land
 * runs (at most CityMap.WORLD_REACH; CityMap.worldLines()), faded
 * (WORLD_LINE_ALPHA) and labelled LandMap.WORLD_WORDS, the label kept inside
 * the view and, where two lines leave together, apart from the other's or
 * shared with it (LandMap.worldLabels(), FX5).
 *
 * THE TRAINS (0.8.2, batch FR1; spec-freight 4.4): the boats' way, on land -
 * the month's trains (TrainSchedule, from the railway's tonnes by kind) on
 * the map's routes from the world line to each yard's sidings
 * (CityMap.trainRoutes()), on the boats' clock, from L1 in: a dash of the
 * train's colour at the middle view, each vehicle's body and mark
 * (TrainShapes) at the near view.
 *
 * THE TRUCKS (0.8.8, batch FR5; spec-freight 4.7): the same on the roads, at
 * the near view alone and while the player's setting is on (Settings,
 * "Trucks on the map", on by default) - the month's trucks
 * (TruckSchedule, from Haulage's loads) on the TRIPS of the districts drawn
 * (CityMap.tripsDrawn(), FR9): a truck's whole way from the world line along
 * the highways and the streets to a works' gate and back, each district's
 * schedule taking its catchment's part of the city's loads, each truck standing
 * for the schedule's N loads, which the legend gives (TRUCK_WORDS); the body
 * and colour are TruckShapes'.
 *
 * THE GLOBE (0.7.135, batch E9; docs/studies/spec-globe.md 3, Jerus's
 * answers of 2026-10-11, "yes"): on an Earth world the expanded map is a
 * view of the planet (GlobeFrame) drawn in one of three tiers by its scale
 * - PICTURE, the planet's picture (GlobePicture, made once on a thread of
 * its own, 12' then 4'), each pixel through the camera to its texel;
 * GROUND, within GlobeFrame.planeDrawsKm() of the city the plane's own far
 * nodes reprojected through the camera (GlobeFrame.ground(), ★E9), and
 * past it the far rule through the camera (GlobeFrame.groundPiece()) in
 * pieces on WORKER once the view holds still, the last whole picture
 * carried pixel by pixel and the planet's picture under it meanwhile - and
 * since MS1 at every scale where the view's centre is past the city's reach
 * (GlobeFrame.tier()), closer than the handoff too, where since MS2 (Jerus
 * 2026-10-26, "look at the wierd resolution by just panning a few more
 * kms") the plane's own far nodes are drawn through the camera at the
 * scale's own stride - 8, 4, 2 or 1 plots a pixel - wherever the world's
 * square holds the ground within GlobeFrame.handoverKm() of the city
 * (GlobeFrame.planeDrawnPastReach()), the ground as the plane draws it
 * inside the reach, its block lines and its legend with it; and since MS3
 * (Jerus 2026-10-27, Goose Bay from a Singapore city drawn in streaks:
 * the plane's shape distortion) past the hand-over, off the square too,
 * the view's chart (GlobeFrame.chart()) - a north-up orthographic piece of
 * the planet about the anchor nearest the view's centre, true in shape,
 * cut into nodes at the same stride and kept as the plane's far nodes are
 * (chartNodes(): asked of WORKER from the middle out, a node asked for a
 * view that has moved on dropped unread, MapTiles.chartTerrain()) - so
 * no far-rule pieces are asked at those scales, and the hover there
 * reads the chart node under the pointer (drawnAt());
 * PLANE, the map as before, its MapFrame following the globe's view while
 * its centre is within the reach. A
 * view on the move is drawn at half its resolution and a still one at its
 * own, in bands on the frames' pool (GlobePicture.bands()); the swap
 * crossfades over a notch inside the handoff (GlobeFrame.crossfade()).
 * Drag, the wheel, + and - and the keys move the globe's view; Fit shows
 * the whole planet facing the city, north up, and the map still opens on
 * the city. Over it the city's ring at every scale, its edge through the
 * camera in the PICTURE tier once it is EDGE_FROM_PX across (the plane's
 * nodes draw it in the GROUND tier), and its offers and centre where the
 * plane draws; the hover is LandMap.globeHoverWords(), the legend
 * LandMap.legend() by tier, the scale bar true at the centre and saying so
 * (GlobeFrame.scaleBar()). A generated world keeps the flat map at every
 * scale (Q8), and the small map never leaves the plane.
 *
 * THE KEYS (0.7.135; spec-globe 3.11): W, A, S and D held pan the expanded
 * map, on the plane and the globe, at every scale - UserInterface's key
 * filter hands them here while the map is over the window and nobody is
 * typing - each frame of the pump by MapFrame.keyVelocity() over the time
 * since the last (MapFrame.keyPan(), GlobeFrame.keyPan()). Not on the small
 * map, which never pans.
 *
 * BUYING FROM THE MAP (0.7.137, batch M6; docs/studies/spec-earth.md 3):
 * on the expanded map, wherever the offers are drawn, a click on one opens
 * its card beside it - the land office's (LandScreen.mapCardNode()), its
 * figures LandMap.card()'s - shift adds one or drops it, a drag that starts
 * on an offer's free ground (since MS1, no modifier: LandMap.pressBoxes()),
 * or Shift and a drag from anywhere, draws a box that takes every offer
 * whose free ground it meets, and
 * Ctrl+A or the head's "Select every offer" takes them all; Buy or Enter
 * buys them, short the card issues the funding page's bond, the funding
 * page comes back to the map, and the head shows the cash and the pay
 * toggle the header does not. The picks and the box drawn stand through a
 * month (MS1; LandMap.Picks), the head saying in the warning colour what a
 * month or a purchase took off them (Picks.dropNote()). The small map
 * clicks as before.
 *
 * THE EXACT GROUND (BL1, 2026-10-26; docs/queue/BL1-notes.md 1; Jerus: "those
 * blocks are wierd and sometimes overlap with land already bought like
 * uiwise, on map view. perhaps more freedom on the exact selection?"). An
 * offer is drawn as the ground it is - its free ground filled and edged along
 * its own outline (LandMap.freeOutline()), on the plane and through the
 * globe's camera alike, nothing of it over the city's ground - and the
 * player picks blocks of the city's grid: a click on a free block that may be
 * picked (Picks.pickable()) picks it, a drag from one - or from an offer's
 * free ground, a picked block, or with Shift from anywhere - boxes the blocks
 * the box covers that join the city (Picks.addBox(), the preview tinted
 * under the box as it is drawn), and the picked ground is one shape, tinted
 * and edged in the offers' pink, on its free ground only. The card names the
 * picked ground as "Your ground - N blocks" beside the offers.
 *
 * THE NATIONS AND THEIR BORDERS (WN2; docs/studies/spec-nations.md 6.1 and 8,
 * board 1; Jerus: "a toggle on the map ui", "a map button to ... toggle
 * borders", "dot ... each nation stats on their land", "clicking would show
 * more stats", "legend should be collapsable"). On an Earth world whose world
 * file is here, the head's Nations and Borders chips (GamePrefs, kept beside
 * the saves) draw what NationsMap works out and nothing here recomputes: on
 * the globe the borders dashed white at the level of detail the view takes and
 * a dot at each nation's largest place, by its output, its name and figures
 * written where they fit; on the city's plane (the land office's small map
 * too) the borders only where one crosses the city's ground and its offers. A
 * dot's hover says its figures, a click on a dot or on a nation's land opens
 * its card beside the point, and the legend folds to its head line. The map is
 * built once on WORKER and nothing is drawn or read of it while a chip is off.
 * The trade routes are WN3's: its chip comes with its lanes.
 *
 * THE DEPOSITS (LM1; Jerus, 2026-11-02: "that makes it super hard to find resources"). At FAR - the zoom a player scouts round his city at - one
 * icon a deposit in view, at its centre plot: a disc in the resource's colour with its mark (DepositMarks), found for a box twice the view and
 * kept until the view leaves it, thinned to one an icon's square each frame, none past DepositMarks.ICON_CELLS_MOST cells across. L1 and L2 keep
 * their dots about the city's ground; L0 its tiles' shading. The head's Resources chip (GamePrefs.resourcesOnMap, on by default, on every world)
 * turns the icons and the dots off together.
 */
final class MapView {

    /** The land office's small map, in pixels (spec-land 2.8). */
    static final double SMALL_W = 600, SMALL_H = 400;

    /** The most a frame spends painting tiles, in ms (spec-land 2.6): about 40 tiles at the design's 0.19 ms each. */
    static final double FRAME_MS = 8;

    /** A press that moves less than this many pixels is a click, not a drag: 5 (the mockup's). */
    static final double CLICK_SLOP = 5;

    /** The most deposits marked in the far views: 4,000 - far more than a city's land and offers hold (Jerus's: a few dozen fields)... */
    static final int FIELDS_MOST = 4000;

    /** ...and none once its land and offers span more than this many world cells (star): 64, a box about 490 km across - a city of billions spans a continent, where a dot a field would be the world's iron, not the city's. */
    static final int FIELD_CELLS_MOST = 64;

    /** The expanded pane's padding, as City History's full screen lays it (top, right, bottom, left)... */
    static final double PANE_TOP = 14, PANE_SIDE = 22, PANE_BOTTOM = 12;

    /** ...and its head line's height with the gap under it. */
    static final double PANE_HEAD = 36;

    /** Drafts a city may fail to keep before its map is drawn on the FX thread instead: 3. */
    static final int DRAFTS_MOST = 3;

    /** The draft of the city's map on WORKER, this view's or the minimap's (0.7.134), until it comes back: the other waits for it rather than draw the same map aside twice. The screen's thread's. */
    static Game.MapDraft drafting;

    /** Game months a boat-month spans (0.7.97): BoatSchedule.MONTH_SECONDS over UserInterface.SECONDS_PER_MONTH, 12 - so at 1x a month of ships plays as the research's 60 s (Q8), at every speed in step with the game's clock, and stands while it is paused (star O13-7). */
    static final double BOAT_GAME_MONTHS = BoatSchedule.MONTH_SECONDS / UserInterface.SECONDS_PER_MONTH;

    /** A lane's band: the import blue at 10%, 8 px wide (mockup 3's trade lanes, quieter: the playtest's 23 lanes overlap)... */
    static final double LANE_BAND_ALPHA = 0.10, LANE_BAND_PX = 8;

    /** ...and its dashes, the blue at 45%, 5 px on and 6 off (mockup 3's). */
    static final double LANE_DASH_ALPHA = 0.45;

    /** How near the pointer must be to a boat's hull or a train's vehicle, in pixels, for its label to show (WN7): 4. */
    static final double HIT_PX = 4;

    /** A boat or a vehicle fainter than this, out in the abyss or past the world line's far end, is not named (WN7): 0.3. */
    static final double HIT_ALPHA = 0.3;

    /** A boat's or a train's label stands this many pixels off it, up and to the right, or the other way where the view's edge is in the road (WN7): 10. */
    static final double LABEL_OFF_PX = 10;

    /** Who hears a click: a side, and an offer's place on it or -1. */
    interface Picker { void picked(int side, int place); }

    /** The one thread the view's arithmetic runs on away from the screen: the first draw of a map, the far nodes' ground, the district plans (0.7.88) and their pictures (0.7.128) - and since 0.7.134 the minimap's (MiniMap), so the map's jobs run on one thread in the order handed out. It dies with the window. At NORM_PRIORITY since MWT1 (the least until then): it reads the Earth's ground, and what it holds of the Earth's while it does the screen and the month wait for (EarthMemory). Built as Executors.newSingleThreadExecutor() builds its own, but a Worker (CM1, FB7): its asked() is the camera tally's count of asks (MoveTally) and the load's. */
    static final Worker WORKER = new Worker(new LinkedBlockingQueue<>(), r -> {
        Thread t = new Thread(r, "city-map");
        t.setDaemon(true);
        t.setPriority(Thread.NORM_PRIORITY);
        return t;
    });

    /**
     * The map's one worker thread, counting each job as it is handed in (FB7, 2026-11-17).
     * WHY: the camera tally and the load counted asks by getTaskCount(), which the JDK calls an approximation: a job the
     * thread has taken off its queue and not yet begun is counted nowhere, one just finished is counted twice for a moment.
     * Under load a loaded glide that asked nothing tallied asks -1 (CM1b's known red, GR2-R); ReplayCheck 5d causes that moment.
     * Every worker of the interface is one since SSP1 (named()), and all of them count the jobs handed in and not yet done
     * (open()), which a bench's wait for a page reads (Arrival). WHY (REV-SSP1, 2026-12-10): the wait took a worker for idle unless
     * its thread was RUNNABLE, so a job waiting inside (EarthData's read, a lock) counted as no work, and a page could be read
     * before its work came back.
     */
    static final class Worker extends ThreadPoolExecutor {
        private final java.util.concurrent.atomic.AtomicLong asked = new java.util.concurrent.atomic.AtomicLong();
        /** The jobs handed to any Worker and not yet done: one comes in at execute(), and goes once its end has reached the FX thread (afterExecute()) or when shutdownNow() drops it unbegun. */
        private static final java.util.concurrent.atomic.AtomicLong OPEN = new java.util.concurrent.atomic.AtomicLong();

        Worker(java.util.concurrent.BlockingQueue<Runnable> queue, java.util.concurrent.ThreadFactory threads) {
            super(1, 1, 0L, TimeUnit.MILLISECONDS, queue, threads);
        }

        /** Every job comes through here, submit()'s too: counted before it is queued, so a count read after a hand-in has it. */
        @Override
        public void execute(Runnable job) {
            asked.incrementAndGet();
            OPEN.incrementAndGet();
            try {
                super.execute(job);
            } catch (RuntimeException refused) {
                OPEN.decrementAndGet();
                throw refused;
            }
        }

        /**
         * A job is done once the replies it handed the toolkit have run: its count goes on the FX thread, queued behind them (runLater
         * keeps its order), so a reply that hands in a further job (RankingsScreen.arrived()'s read asked again) counts it
         * before this one goes. WHY (REV-SSP1's re-check, 2026-12-10): counted down here on the worker, a job went between a bench's
         * look at the page and its read of the count, its reply still queued, and the wait could read the old page as arrived.
         */
        @Override
        protected void afterExecute(Runnable job, Throwable thrown) {
            try {
                javafx.application.Platform.runLater(OPEN::decrementAndGet);
            } catch (IllegalStateException noToolkit) {
                OPEN.decrementAndGet();   // no toolkit: no reply to wait for
            }
        }

        @Override
        public List<Runnable> shutdownNow() {
            List<Runnable> unbegun = super.shutdownNow();
            OPEN.addAndGet(-unbegun.size());
            return unbegun;
        }

        /** The jobs handed to the interface's workers and not yet done, all of them together (Arrival). */
        static long open() {
            return OPEN.get();
        }

        /**
         * A worker of one daemon thread of that name and priority, as Executors.newSingleThreadExecutor() builds one; with idleEnds
         * its thread ends when it has had no job for IDLE_S, for a worker made with a page and dropped with it (the founding globe's).
         */
        static Worker named(String name, int priority, boolean idleEnds) {
            Worker w = new Worker(new LinkedBlockingQueue<>(), r -> {
                Thread t = new Thread(r, name);
                t.setDaemon(true);
                t.setPriority(priority);
                return t;
            });
            if (idleEnds) {
                w.setKeepAliveTime(IDLE_S, TimeUnit.SECONDS);
                w.allowCoreThreadTimeOut(true);
            }
            return w;
        }

        /** How long a page's own worker's thread outlives its last job (s): newSingleThreadExecutor() ended it with its page. */
        static final int IDLE_S = 10;

        /** The jobs handed in since the worker was made; it never goes down, so a difference of two readings is the asks between them. */
        long asked() {
            return asked.get();
        }
    }

    /** The thread a hover's block is quoted on (WN5b): its own, not WORKER's, because one quote can take seconds at a big level near a foreign coast and would hold the map's own jobs (plans, nodes, the minimap) behind it. Low priority; it dies with the window. */
    static final ExecutorService QUOTES = Worker.named("land-quote", Thread.MIN_PRIORITY, false);
    /** Dedicated worker for Earth "Pick it for me" searches so a full frontier scan never stalls hover quotes on QUOTES (REV-LND1-B #14). */
    static final ExecutorService QUICK_PICKS = Worker.named("land-quick-picks", Thread.MIN_PRIORITY, false);

    private final UserInterface ui;
    private final Picker picker;
    private final Runnable onClose;
    private final Canvas canvas = new Canvas(SMALL_W, SMALL_H);
    private final StackPane smallBox = new StackPane();
    private final Label readout = new Label(), note = new Label();
    private final MapFrame small = new MapFrame(SMALL_W, SMALL_H);
    private MapFrame big;
    /** The canvas is in the big pane and the big pane is on the frame's ground (UX2): grounded(), with the land office's tools (landTools) or plain. */
    private boolean expanded;
    /** The land office's tools are on the grounded map: its head, the card, the buy box, the picks and the canvas's focus - what Expand opened until UX2. */
    private boolean landTools;
    /** The big view has been opened on the city (openBig()) since the last forget(): the ground keeps its centre and zoom from one page to the next. */
    private boolean bigOpen;
    /** The legend out (Frame's legend button): hidden on the ground until it is asked for. */
    private boolean legendOut;
    /** The wide sheet is over the map (Frame.place(), cover()): the pump draws nothing from time alone. */
    private boolean covered;
    /** The ground's size listeners are in (watchGround(), once). */
    private boolean groundWatched;

    private VBox bigPane;
    private StackPane bigBox;
    private VBox legendBox;
    private String plainStyle;
    private VBox card;

    /* ----------------------------- what it draws from ----------------------------- */

    private CityMap shownMap;
    private volatile MapTiles tiles;     // (TR1) volatile: WORKER's queue skips the plans of a map a replay has stepped past (ask())
    private Game.MapDraft draft;
    private int draftsFailed;
    private long version = Long.MIN_VALUE;
    private long fittedFor = Long.MIN_VALUE;
    /** How many far nodes have been coloured (batch UP3): a node whose version moved but whose key did not (MapTiles.nodeKey()) is not counted. */
    private long farRecoloured;
    private final TilePainter.Input in = new TilePainter.Input();
    private int[] buffer = new int[0];

    /** A picture: its image, the stamp it was painted at, the map's version it is current against, and a far node's ground - and (0.7.128) whether it was drawn without a district picture it would sample, and the map's count of pictures kept then (CityMap.picturesKept()): drawn again when that moves. */
    private static final class Img {
        WritableImage image;
        long stamp, version = Long.MIN_VALUE;
        /** A tile's key (MapTiles.tileKey(), batch UP5) at the moment `stamp` was taken, and whether it was: while the key holds the stamp does, and the tile's inputs are not read again. */
        long key;
        boolean keyed;
        byte[] ground;
        /** The node's relief beside its ground (ET1 slice D): null on a generated world, whose ground is all flat. */
        byte[] relief;
        boolean partial;
        long pictures;
        /** A far node's colours as drawn (0.7.135): what the globe reprojects near the city. */
        int[] pixels;
    }

    /** A level's pictures, the most recently drawn kept: `most` of them. */
    private static final class Pictures extends LinkedHashMap<Long, Img> {
        long most = 1;
        /** How many pictures this level has let go for want of room, since it was made (CM1: the camera tally's evictions). */
        long evicted;
        /** Whether a replay's loaded move holds this level whole (CM1): nothing is let go for room until it is taken off (MapView.pin()). */
        boolean pinned;
        Pictures() { super(256, 0.75f, true); }
        @Override protected boolean removeEldestEntry(Map.Entry<Long, Img> e) {
            if (pinned) return false;
            boolean over = size() > most;
            if (over) evicted++;
            return over;
        }
        /** The pictures over `most` let go, the eldest first (what a pin that is taken off leaves to do). */
        void trim() {
            java.util.Iterator<Img> it = values().iterator();
            while (size() > most && it.hasNext()) {
                it.next();
                it.remove();
                evicted++;
            }
        }
    }

    private final Pictures l0small = new Pictures(), l0big = new Pictures(), l1 = new Pictures(), l2 = new Pictures(),
            nodes = new Pictures();
    private final Set<Long> nodesAsked = new HashSet<>();
    /**
     * The globe's chart nodes (MS3; GlobeFrame.chart()) kept as the plane's far nodes are - their colours (Img.pixels), classes and relief
     * (for the hover) - and those asked of WORKER and not back. Keyed by chartKey(), kept across views, and cleared with the globe
     * (resetGlobe()): a chart node reads nothing of the city, so a new map of the same world keeps them.
     */
    private final Pictures charts = new Pictures();
    private final Set<Long> chartsAsked = new HashSet<>();
    /** The districts whose pictures' jobs are on WORKER (0.7.128), and those the far nodes drawn this frame lacked. */
    private final Set<CityMap.District> picturesAsked = new HashSet<>(), picturesWanted = new java.util.LinkedHashSet<>();

    /** The deposits the middle views dot, and the land they were found for (DepositMarks.Near). */
    private final DepositMarks.Near nearFields = new DepositMarks.Near();

    /** ...and (LM1) those the FAR view's icons are drawn from: found for a box twice the view and kept until the view leaves it (DepositMarks.Search), thinned each frame. */
    private final DepositMarks.Search farFields = new DepositMarks.Search();

    /* ----------------------------- what the player is doing ----------------------------- */

    private int side = -1, place = -1;           // the side the office shows, and the offer picked
    private int litSide = -1, litPlace = -1;     // a row hovered in the office
    private int overSide = -1, overPlace = -1;   // the offer under the pointer
    private double pressX, pressY, lastX, lastY, moved;
    private boolean pressed;
    /** The button the press was made with (MS1): only the primary clicks or draws a box; the others pan. */
    private javafx.scene.input.MouseButton pressButton;

    private double[] hoverAt;

    /* ----- MWT2: complete Earth reads handed back for the current input ----- */

    private LandReads landReads;
    private World.Key readsWorld;
    private final LandReads.Purchase purchaseReads = new LandReads.Purchase();
    private final MapRead<LandReads.Point> pointerRead = new MapRead<>(WORKER, Platform::runLater, this::pointerReady);
    private final MapRead<List<String>> globeRead = new MapRead<>(WORKER, Platform::runLater, this::pointerReady);
    private final MapRead<LandReads.Offers> offerRead = new MapRead<>(WORKER, Platform::runLater, this::offersReady);
    private final MapRead<LandMap.Islands> islandRead = new MapRead<>(WORKER, Platform::runLater, this::requestDraw);
    /** The land office's rows: their answer draws the office again while it is the page on show. */
    private final MapRead<List<java.util.Map<Resource, long[]>>> rowRead = new MapRead<>(WORKER, Platform::runLater, this::rowsReady);
    /** (LND1-B) The land office's "Pick it for me" candidate pool on Earth, measured off FX on QUICK_PICKS and repriced live on FX (REV-LND1-B #14, r2 #1). */
    private final MapRead<LandQuickPicks.Plan> quickPickRead = new MapRead<>(QUICK_PICKS, Platform::runLater, this::quickPicksReady);
    private QuickPickKey genQuickKey;
    private LandQuickPicks.Plan genQuickPlan;
    private LandQuickPicks.Plan resolvedQuickPlan;
    private List<LandQuickPicks.Pick> resolvedQuickPicks = List.of();
    private int resolvedQuickMonth = -1;
    private long resolvedQuickGroundBits;
    private long resolvedQuickUsBits;
    /**
     * Key for quick-pick geometry caching (REV-LND1-B #14, r2 #1): excludes month and draft ground price
     * so quiet month turns never discard slow Earth searches, while {@link LandQuickPicks#select} reprices
     * every cached candidate and re-ranks against frozen standing offers live on FX with zero Earth I/O.
     */
    private record QuickPickKey(Game game, World.Key world, long stamp, int level, Set<Integer> linked,
                                int nextOfferId, long offersHash, Object sellers) { }
    /** (LND1-B) The pickable or picked block currently under the pointer (-1 for none), and its cached free shape. */
    private long hoveredBlock = -1;
    private long hoveredShapeKey = Long.MIN_VALUE;
    private long hoveredShapesFor = Long.MIN_VALUE;
    private List<double[]> hoveredCells = List.of();
    private double[][] hoveredEdge = new double[4][0];
    /** (REV-LND1-B #9) Reason a single-connected-shape edit was refused or trimmed, shown in Your pick until next edit. */
    private String shapeDropNote;
    /** (REV-LND1-B #22) Canvas bounding box {x, y, w, h} of the last drawn pick price tag, or null when none drawn. */
    private double[] lastPickTagBox;
    /** (LND1-B) The panel's right edge on the canvas (Frame.place()): floating pick tag and hover cards stay clear of it. */
    private double besideLeft;
    /** (LND1-B) Last pick key synced to the Land office panel, so syncCard() refreshes the panel on month/cash/pick changes. */
    private String panelSyncFor;
    private PurchaseShelf officeShelf, warmedShelf;

    private void rowsReady() {
        if (!rowRead.failed() && "showLandMenu".equals(ui.currentScreen)) ui.landScreen.showLandMenu();
    }

    private record ReadKey(Game game, CityLand land, long stamp, int month, Object at) { }
    private record Plot(long x, long y) { }
    private record GlobePoint(double lat, double lon, byte drawn) { }
    private record OfferRead(int listing, List<Integer> ids) { }
    private record RowRead(int listing, List<Integer> ids) { }
    /** The worker warms the whole shelf, independent of the month and the rows on display. */
    private record PurchaseShelf(CityLand land, long stamp, int listing) { }
    private record IslandRead(Game game, World.Key world, long stamp, Set<Integer> unlinked) { }

    private ReadKey readKey(Object at) {
        Game g = ui.game;
        CityLand land = g.getCityLand();
        return new ReadKey(g, land, land.stamp(), g.getMonth(), at);
    }

    private LandReads landReads(CityLand land) {
        if (!land.key().equals(readsWorld)) {
            readsWorld = land.key();
            landReads = new LandReads(readsWorld); // opens nothing: its private world is made on WORKER
        }
        return landReads;
    }

    private LandReads.Point point(CityLand land, long x, long y) {
        if (!land.key().earth()) return landReads(land).point(land, x, y);
        return pointerRead.get(readKey(new Plot(x, y)), () -> {
            CityLand copy = land.copy();
            LandReads reader = landReads(land);
            return () -> reader.point(copy, x, y);
        });
    }

    private void pointerReady() {
        if (pointerAt != null) {
            hoverAt = pointerAt;
            requestDraw();
        }
    }

    private void forgetPointer() {
        pointerRead.forget();
        globeRead.forget();
    }

    private void waitingPointer() {
        showIf(readout, false);
        if (card != null) Kept.give(card.visibleProperty(), false);
    }
    /** Whether Shift was held when the pointer last moved over the map: the cursor says a press would box from anywhere (MS1). */
    private boolean hoverShift;

    /* ----------------------------- buying from the map (0.7.137, batch M6) ----------------------------- */

    /** Pick measurements have their own queue: a slow hover cannot hold the clicked block behind it (WN5c). */
    private static final ExecutorService DRAFTS = Worker.named("land-drafts", Thread.MIN_PRIORITY, false);
    /** The picks belong to this view; only the FX dispatcher installs measured ground and updates the panel (WN5c, LND1-B). */
    private final LandMap.Picks picks = new LandMap.Picks(DRAFTS, Platform::runLater, () -> {
        onPickChanged();
        requestDraw();
    });
    /** Unused popup container kept empty/hidden (LND1-B moved Your pick into the Land office panel). */
    private VBox buyBox;
    private String cardFor;
    /** The sites of the fields the active pick holds, each its square of plots and its resource's colour, {x0, y0, x1, y1, argb}: ringed wherever they lie (board 7). */
    private List<double[]> rings = List.of();
    /** The box of plots of the active pick or purchase. */
    private double[] cardAt;
    /** A purchase from the map and its outline while its receipt stands. */
    private Bought bought;
    private boolean receiptShown;
    /** Kept while the panel is on its funding view so the pick stays until funding finishes or cancels. */
    private boolean backFromFunding;
    /** A drag that boxes (B7; since MS1 a plain drag from a pickable or picked block, or Shift and a drag from anywhere): a box drawn from the press to (boxX, boxY), in the screen's pixels. A month leaves it be. */
    private boolean boxing;
    private double boxX, boxY;

    private boolean running, dirty;

    /* ----------------------------- the boats (0.7.97) ----------------------------- */

    /** The routes being found on WORKER, or null. */
    private CityMap.RoutesJob routesAsked;
    /** The schedule drawn from: its boat-month, the routes and the game month it was made on. */
    private BoatSchedule schedule;
    private int scheduleMonth = Integer.MIN_VALUE, scheduleGameMonth = Integer.MIN_VALUE;
    private List<BoatSchedule.Route> scheduleRoutes;
    /** The trains' schedule drawn from (0.8.2, batch FR1): its boat-month, the routes and the game month it was made on. */
    private TrainSchedule trainSchedule;
    private int trainMonth = Integer.MIN_VALUE, trainGameMonth = Integer.MIN_VALUE;
    private List<TrainSchedule.Route> trainRoutes;
    /** The partners the month's boats and trains go to (WN7; partnersNow()), and those each schedule was made with: a schedule is made again when they change. */
    private CallPartners callPartners = CallPartners.NONE, schedulePartners, trainPartners;
    /** The pointer over the canvas in pixels, or null when it is off the map or pressed: the boat or train it is on is named (partnerLabel()). */
    private double[] pointerAt;
    /**
     * The call (a BoatSchedule.Call or a TrainSchedule.Call) of the boat or vehicle nearest the pointer in the frame being drawn, within HIT_PX, how
     * near (labelScore: its distance from the pointer in plots to its hull or body, with its middle's distance a little), and where it stands on the
     * canvas; null for none. hitX, hitY and hitTol are the pointer in plots and HIT_PX in plots for this frame, hitTol -1 when there is no pointer.
     */
    private Object labelCall;
    private double labelScore, labelX, labelY, hitX, hitY, hitTol = -1;
    private final Map<String, Double> callWidths = widths();
    /** Whether boats - or since 0.8.2 trains, and since 0.8.8 trucks - are in view (the frame goes on), and the clock they were last drawn at. */
    private boolean boatsLive;
    private double drawnClock = Double.NaN;

    /** The most yard pictures kept at once (HB2): each is one box of pixels, so the cap bounds what a pan over a big harbour holds. */
    private static final int YARD_IMAGES_KEPT = 256;
    /** The most new yard pictures painted in one frame (HB2): a first frame over a big harbour paints them over several, the rest left as the tile drew them. */
    private static final int YARDS_A_FRAME = 12;
    /** What a yard picture is made from (HB2): the box, its side and type, and the kind, stock level and rail bits it is drawn at. */
    private record YardKey(long x0, long y0, int w, int h, int type, int side, HarbourYard.Kind kind, int level, int rail) { }
    /** The yard pictures, the latest used kept (YARD_IMAGES_KEPT): the screen's thread's. */
    private final Map<YardKey, WritableImage> yardImages = new LinkedHashMap<>(64, 0.75f, true) {
        @Override protected boolean removeEldestEntry(Map.Entry<YardKey, WritableImage> e) { return size() > YARD_IMAGES_KEPT; }
    };
    /** The one-plot pictures of the quay track between two boxes, by sea side, and of a lead behind a box, by sea side and end (side * 2, one more for the high end); made when first drawn. */
    private final WritableImage[] gapImages = new WritableImage[4], leadImages = new WritableImage[8];
    /** The tonnes a month the terminals standing handle by kind (Ports.berths()), the game month and the shore (and its version) they were found for: found once a month, not once a work. */
    private double[] yardBerths;
    private int yardBerthsMonth = Integer.MIN_VALUE;
    private CityShore yardBerthsShore;
    private long yardBerthsVersion;
    /** The works by their berth (QuayCrane.worksByBerth()), and the shore (and its version) they were found for: found again only when the shore moves. */
    private Map<Long, CityShore.Work> craneWorks = Map.of();
    private CityShore craneShore;
    private long craneVersion;
    private final AnimationTimer pump = new AnimationTimer() {
        @Override public void handle(long now) { tick(); }
    };

    private final ImagePattern hatch;

    /** The amber hatch over the city's ground that no port links (ET5): the offers' hatch drawn in the warning colour. */
    private final ImagePattern islandHatch;

    /* ----------------------------- the globe (0.7.135, batch E9) ----------------------------- */

    /** The expanded map's view on an Earth world, and the world and data it is of; null on a generated world. */
    private GlobeFrame globe;
    private World.Key globeKey;
    private EarthData globeData;
    /** The land and offers its reach was found for. */
    private long reachFor = Long.MIN_VALUE;

    /** The globe's picture of the view: its pixels, the view it was drawn for (a copy, its size the picture's), how, and what moved since. */
    private WritableImage globeImg;
    private int[] globePx = new int[0];
    private GlobeFrame globeDrawn;
    private int globeMode = -1;
    private long globeInputs = Long.MIN_VALUE;
    /** Bumped when a far node is coloured or the planet's picture kept: a still view is drawn again from them. */
    private long inputs;
    /** The screen's box a still picture is to be drawn again over (a piece in, a node coloured), or null. */
    private double[] patch;

    /** The GROUND tier's pieces past the plane, for one view at rest: its codes - class and relief (GlobePicture.code()) - a pixel (-1 not in yet), the view and its number. */
    private byte[] pieceCls;
    private GlobeFrame pieceView;
    private volatile int pieceGen;
    /** The last whole picture at rest, carried pixel by pixel while the next is drawn. */
    private int[] carryPx;
    private GlobeFrame carryView;

    /** How the globe's picture was drawn: the planet's picture, the GROUND tier, or the plane's nodes alone for the crossfade. */
    private static final int MODE_PICTURE = 0, MODE_GROUND = 1, MODE_FADE = 2;

    /** W, A, S and D held, and when the keys last moved the view (0 when none is held). */
    private boolean keyW, keyA, keyS, keyD;
    private long keyNanos;

    /** The tier the legend was laid out for, and whether with the relief's entries (LandMap.reliefDrawn()). */
    private int legendTier = Integer.MIN_VALUE;
    private boolean legendRelief;

    MapView(UserInterface ui, Picker picker, Runnable onClose) {
        this.ui = ui;
        hoverQuotes = new LandMap.Quotes(() -> ui.game, QUOTES, Platform::runLater, () -> {
            if (pointerAt != null) hoverAt = pointerAt;
            requestDraw();
        });
        this.picker = picker;
        this.onClose = onClose;
        hatch = hatchPattern();
        islandHatch = islandHatchPattern();
        canvas.setFocusTraversable(true);
        readout.setStyle(Palette.words(Palette.SIZE_LABEL, Palette.TEXT) + " -fx-background-color: #0b1118cc;"
                + " -fx-background-radius: 4; -fx-padding: 2 7 3 7;");
        Kept.give(readout.mouseTransparentProperty(), true);
        readout.setMaxSize(Region.USE_PREF_SIZE, Region.USE_PREF_SIZE);
        // Within the small map (0.7.88): a street's words after whose it is may run past it, so it wraps there.
        readout.setWrapText(true);
        readout.setMaxWidth(SMALL_W - 2 * Palette.GAP);
        showIf(readout, false);
        note.setStyle(Palette.words(Palette.SIZE_BODY, Palette.TEXT_MUTED) + " -fx-background-color: #0b1118cc;"
                + " -fx-background-radius: 6; -fx-padding: 6 12 6 12;");
        Kept.give(note.mouseTransparentProperty(), true);
        note.setMaxSize(Region.USE_PREF_SIZE, Region.USE_PREF_SIZE);
        note.setText(DRAWING);
        showIf(note, false);
        Label expand = new Label("Expand", icon(Icons.EXPAND, Palette.TEXT, 13));
        expand.setGraphicTextGap(6);
        expand.setStyle(Palette.words(Palette.SIZE_LABEL, Palette.TEXT) + " -fx-background-color: #0b1118cc;"
                + " -fx-background-radius: 4; -fx-padding: 3 9 3 7; -fx-cursor: hand;");
        expand.setMaxSize(Region.USE_PREF_SIZE, Region.USE_PREF_SIZE);
        Kept.give(expand.onMouseClickedProperty(), e -> { expand(); e.consume(); });
        HistoryScreen.tip(expand, EXPAND_TIP);
        StackPane.setAlignment(expand, Pos.TOP_RIGHT);
        StackPane.setAlignment(readout, Pos.TOP_LEFT);
        StackPane.setMargin(expand, new Insets(Palette.GAP));
        StackPane.setMargin(readout, new Insets(Palette.GAP));
        smallBox.getChildren().addAll(canvas, note, readout, expand);
        smallBox.setMinSize(SMALL_W, SMALL_H);
        Pieces.prefSize(smallBox, SMALL_W, SMALL_H);
        smallBox.setMaxSize(SMALL_W, SMALL_H);
        smallBox.setStyle("-fx-background-color: " + Palette.STAGE + "; -fx-background-radius: 8;");
        clip(smallBox);
        canvas.sceneProperty().addListener((o, was, now) -> { if (now != null) requestDraw(); });
        handlers();
    }

    /** The note while the map is drawn away from the screen. */
    static final String DRAWING = "Drawing the city's map…";

    /** The Expand button's tooltip (since MS1 it says the drag picks; since BL1 the ground it picks is the player's own: a drag along the city's edge picks the exact ground, one from elsewhere pans). */
    static final String EXPAND_TIP = "The map under the window's header: drag along the city's edge to pick the exact ground, drag from elsewhere or with"
            + " the right button (or W, A, S and D) to pan, scroll to zoom, Esc to come back.";

    /** The expanded map's hint, at the right of its head: since 0.7.137 how to buy (spec-earth 3.1, "its hint becomes"), since MS1 by a click or a drag, since BL1 of the exact ground - blocks of the city's grid, the offers its suggestions - every key in its tooltip (KEYS_TIP). */
    static final String HINT = "drag along the city's edge to pick the exact ground · drag elsewhere to pan";

    /** ...the hint's tooltip: every key and gesture the expanded map takes - the panning and zooming the hint said until 0.7.137, and the buying since. */
    static final String KEYS_TIP = "Click an offer to open its card beside it, or a free block along the city's edge to pick just that block;"
            + " shift-click adds an offer or a block to the card or drops it. Drag along the city's edge - from an offer's free ground,"
            + " a block that may be picked or one picked, no key needed, or Shift and a drag from anywhere - to pick the exact ground:"
            + " every block the box covers that joins the city, tinted under the box before you let go; an offer whose whole free"
            + " ground you cover is bought as the offer, at its price. Ctrl+A picks every offer. Enter buys the card;"
            + " Esc closes the card, then the map."
            + "\nDrag from elsewhere, or with the right or middle button from anywhere, or W, A, S and D to pan"
            + " · scroll, + or - to zoom · 0 fits. The picks stand through a month.";

    /** The small map, its Expand button and its readout: kept for collapse() and legacy callers. */
    Region smallNode() { return smallBox; }

    /** The map's frame on screen now: the expanded one while expanded. */
    private MapFrame frame() { return expanded && big != null ? big : small; }

    /** A new city or a load: everything drawn is another city's. */
    void forget() {
        endMove();      // CM2: a detached canvas cannot tick again to release its prepared replay contexts
        backFromFunding = false;
        if (expanded) collapse(false);
        // (UX2) Off the ground too, and the view not set up: the next Frame.place() grounds it afresh for the new city.
        if (bigPane != null) ui.frame.liftGround(bigPane);
        bigOpen = false;
        picks.clear();
        quickPickRead.forget();
        genQuickKey = null;
        genQuickPlan = null;
        resolvedQuickPlan = null;
        resolvedQuickPicks = List.of();
        resolvedQuickMonth = -1;
        resolvedQuickGroundBits = 0;
        resolvedQuickUsBits = 0;
        hoveredBlock = -1;
        hoveredShapeKey = Long.MIN_VALUE;
        hoveredShapesFor = Long.MIN_VALUE;
        hoveredCells = List.of();
        hoveredEdge = new double[4][0];
        shapeDropNote = null;
        lastPickTagBox = null;
        panelSyncFor = null;
        bought = null;
        hideBuyCard();
        hideNationCard();
        forgetNations();
        reset();
        resetGlobe();
        side = place = litSide = litPlace = overSide = overPlace = -1;
        lenses.forget();        // (UXM1) the traffic lens and the call-outs are the last city's
        layer = swapLayer = streetsLayer = 0;
        fittedFor = Long.MIN_VALUE;
        // The island hatch is keyed on the books' version, which restarts at every load (ET5): another city's key can equal this one's.
        // ...and so are the globe's numbers, the picked ground's shapes and the box's preview on the land's, which the same ground founded again reads (NGR1).
        globeLabelsFor = groundShapesFor = Long.MIN_VALUE;
        previewFor = "";
        draftsFailed = 0;
    }

    private void reset() {
        resetGlobePicture();
        forgetPointer();
        offerRead.forget();
        if (!keepPictures) islandRead.forget();
        islandRuns = List.of();
        islandChips = List.of();
        hoverQuotes.redraw();
        shownMap = null;
        tiles = null;
        draft = null;
        version = Long.MIN_VALUE;
        if (keepPictures) staleAll(); else for (Pictures p : List.of(l0small, l0big, l1, l2, nodes)) p.clear();     // (TR1) a replay's quick step keeps the pictures, stale
        nodesAsked.clear();
        picturesAsked.clear();
        picturesWanted.clear();
        nearFields.forget();
        farFields.forget();
        edge = new double[4][0];
        ownedIn.clear();
        labelAt.clear();
        shapesFor = labelsFor = Long.MIN_VALUE;
        routesAsked = null;
        schedule = null;
        scheduleRoutes = null;
        scheduleMonth = scheduleGameMonth = Integer.MIN_VALUE;
        trainSchedule = null;
        trainRoutes = null;
        trainMonth = trainGameMonth = Integer.MIN_VALUE;
        truckTrips = null;
        truckMonth = truckGameMonth = Integer.MIN_VALUE;
        districtTrucks.clear();
        trucksStand = 0;
        boatsLive = false;
    }

    /** The office drawn again: the side it shows and the offer picked, and whatever moved since - a month, a purchase. */
    void refresh(int side, int place) {
        this.side = side;
        this.place = place;
        requestDraw();
    }

    /** The offer lit from its row as it is drawn now, {side, place}; -1 and -1 with none, and wherever the office is not on show. */
    int[] litOffer() { return landTools || officeShown() ? new int[] { litSide, litPlace } : new int[] { -1, -1 }; }

    /** An offer lit from its row in the office (-1 for none). */
    void light(int side, int place) {
        if (side == litSide && place == litPlace) return;
        litSide = side;
        litPlace = place;
        requestDraw();
    }

    private void requestDraw() {
        dirty = true;
        if (!running && canvas.getScene() != null) {
            running = true;
            pump.start();
        }
    }

    /* =====================================================================
       A FRAME OF THE CLOCK (tick())
       ===================================================================== */

    private void tick() {
        if (canvas.getScene() == null || ui.game == null) {
            hoverQuotes.leave();
            pump.stop();
            running = false;
            return;
        }
        long deadline = System.nanoTime() + (long) ((ui.replayOn() ? REPLAY_FRAME_MS : FRAME_MS) * 1e6);      // (TR1) a replay computes no month
        boolean more = keepUp();
        more |= hoverQuotes.tick();
        more |= keys();
        boolean camera = replayCamera();     // (TR1) the replay's glide, fly and smooth hand
        pictureUp();        // after everything that moves the view
        // Keep the active land pick and any open nation card caught up with the city (month, purchase, cash, toggle).
        if (expanded) {
            if (landTools) syncCard();
            syncNationCard();
        }
        if (tiles != null) more |= paint(deadline);
        if (hoverAt != null) {
            hover(hoverAt[0], hoverAt[1]);
            hoverAt = null;
        }
        // The boats (0.7.97), and the trains and trucks: while any is in view the frame goes on, and draws again whenever the clock moves them -
        // but not under the wide sheet (UX2, cover()): nothing is drawn from time alone while the map cannot be seen; uncovering draws once.
        if (boatsLive && !covered) {
            more = true;
            if (boatClock() != drawnClock) dirty = true;
        }
        if (dirty) {
            dirty = false;
            draw();
            framesDrawn++;
            if (expanded) {
                legendNote();
                legendFor(shownTier());
                legendTrucks();
            }
        }
        // A globe drawn on the move at half resolution is drawn again at its own the frame after it holds still; a piece or a
        // node come in is laid over the still picture the next frame.
        if (globeShown() && (globeHalf || patch != null) && globeImg != null) {
            dirty = true;
            more = true;
        }
        if (tallyThisFrame) {       // (CM1) a frame of a replay's glide or fly: what it showed unpainted (MoveTally)
            tallyThisFrame = false;
            tallyMove();
        }
        // Idle: nothing to paint, nothing to draw. A draft or a far node coming back from WORKER asks again.
        if (!more && !dirty && hoverAt == null && !camera) {
            pump.stop();
            running = false;
        }
    }

    /**
     * The map caught up with the city: drawn away from the screen the first
     * time (a draft, kept when drawn), a new map (a load, the land drawn
     * again) thrown out with its pictures, the small map fitted again when
     * the land grows, and the pictures' version moved when the map or the
     * land did. Never more to do this frame - a draft back from WORKER asks -
     * but while the minimap's draft is there (0.7.134: MiniMap, drafting),
     * which keeps the frames coming until it is kept.
     */
    private boolean keepUp() {
        Game g = ui.game;
        CityLand land = g.getCityLand();
        boolean waiting = false;
        if (!g.hasCityMap()) {
            if (shownMap != null) reset();
            if (draft == null || draft.game() != g) {
                if (drafting != null && drafting.game() == g && drafting != draft) {
                    // The minimap's draft on WORKER (0.7.134): this frame and the next look again until it is kept.
                    waiting = true;
                } else if (draftsFailed >= DRAFTS_MOST) {
                    g.getCityMap();
                } else {
                    Game.MapDraft d = g.mapDraft();
                    draft = d;
                    drafting = d;
                    if (d != null) WORKER.submit(() -> {
                        try {
                            d.draw();
                        } catch (RuntimeException e) {
                            System.out.println("The city map could not be drawn aside: " + e);
                        }
                        Platform.runLater(() -> kept(d));
                    });
                }
            }
        }
        if (g.hasCityMap() && g.getCityMap() != shownMap) {
            MapTiles was = takingSameLand(g.getCityMap()) ? tiles : null;     // (TR1) a replay's quick step: the pictures stay, stale, until checked
            keepPictures = was != null;
            reset();
            keepPictures = false;
            shownMap = g.getCityMap();
            tiles = was == null ? new MapTiles(shownMap) : new MapTiles(shownMap, was);
        }
        showIf(note, tiles == null && !expanded);
        // Fitted again when the land moves: a purchase, or the land drawn again.
        // ...and when the listing's smallest offer changes, which the opening zoom is drawn close enough to number (0.7.79).
        LandMarket market = g.getLandManager().getMarket();
        long landKey = land.purchases().size() * 0x9E3779B97F4A7C15L ^ land.stamp() ^ LandMap.smallestOfferSide(market) * 0xC2B2AE3D27D4EB4FL;
        if (landKey != fittedFor) {
            fittedFor = landKey;
            LandMap.open(small, land, market);
            dirty = true;
        }
        globeUp(land, market, landKey);
        nationsUp(land);
        if (tiles != null) {
            long v = MapTiles.version(shownMap, land);
            if (v != version) {
                version = v;
                dirty = true;
                tiles.groundAgain();
            }
        }
        size();
        return waiting;
    }

    /** A draft drawn on WORKER, back on the FX thread: kept as the city's map when it still is the city's. */
    private void kept(Game.MapDraft d) {
        if (drafting == d) drafting = null;
        if (d != draft) return;
        draft = null;
        Game g = ui.game;
        if (g == d.game() && d.drawn() && !g.hasCityMap() && !g.adoptMap(d)) draftsFailed++;
        if (!d.drawn()) draftsFailed++;
        requestDraw();
    }

    /** Each level's pictures sized to a screen of the larger view (MapTiles.tilesKept()): the small map's and the expanded one's share them. */
    private void size() {
        MapFrame f = big != null && big.width() * big.height() > small.width() * small.height() ? big : small;
        l0small.most = MapTiles.tilesKept(f, MapFrame.L0, MapFrame.SMALL_TILE_PX);
        l0big.most = MapTiles.tilesKept(f, MapFrame.L0, MapFrame.BIG_TILE_PX);
        l1.most = MapTiles.tilesKept(f, MapFrame.L1, MapFrame.MIDDLE_TILE_PX);
        l2.most = MapTiles.tilesKept(f, MapFrame.L2, MapFrame.FAR_TILE_PX);
        nodes.most = f.nodesAtMost();
        charts.most = f.nodesAtMost();
    }

    private Pictures picturesFor(int level, int px) {
        switch (level) {
            case MapFrame.L0: return px >= MapFrame.BIG_TILE_PX ? l0big : l0small;
            case MapFrame.L1: return l1;
            default:          return l2;
        }
    }

    /**
     * The frame's painting, until the deadline: the tiles in view with no
     * picture at this level, or one from an older version - keyed
     * (MapTiles.tileKey(), batch UP5), stamped again only if the key moved,
     * and painted only when the stamp moved - from the middle of the view out;
     * at FAR the far nodes, their ground asked of WORKER and coloured here.
     * True when there is more to do.
     */
    private boolean paint(long deadline) {
        if (onGlobe()) return paintGlobe(deadline);
        MapFrame f = frame();
        int level = f.level();
        if (level == MapFrame.FAR) return paintNodes(f, deadline);
        int px = MapFrame.tilePx(level, f.scale());
        Pictures pictures = picturesFor(level, px);
        int w = World.TILE * px;
        if (buffer.length < w * w) buffer = new int[w * w];
        for (long[] t : tilesInView(f)) {
            long tx = t[0], ty = t[1], key = MapTiles.key(tx, ty);
            if (move != null && move.stuckTiles.contains(((long) cacheIndex(pictures) << 58) ^ key)) continue;
            Img img = pictures.get(key);
            if (img != null && img.version == version) continue;
            if (img != null && moveRunning()) {     // (CM1) a loaded move's month, taken from what the load kept of it
                if (takeTile(img, cacheIndex(pictures), key)) continue;
                pictures.remove(key);       // its image may be the store's: painted anew, not over it
                img = null;
            }
            if (System.nanoTime() > deadline) return true;
            // Its district plans drawn away from the screen first (0.7.88): it waits, another level's picture standing in.
            if (!tiles.ready(tx, ty)) {
                ask(tx, ty);
                continue;
            }
            // The version moved: its inputs are read again only if the key they are worked out from did (MapTiles.tileKey(), batch UP5: equal
            // keys, equal inputs, so the stamp the picture holds), a few lookups where reading them is the streets of a ring and the runs over a box.
            long tileKey = tiles.tileKey(tx, ty);
            if (img != null && img.keyed && img.key == tileKey) {
                img.version = version;
                continue;
            }
            // (MWT1) On Earth its ground is read by WORKER first: it waits as it does for its plans.
            if (tiles.groundAway(tx, ty)) {
                askGround(tx, ty);
                continue;
            }
            long stamp = tiles.input(tx, ty, in);
            if (img != null && img.stamp == stamp) {
                img.key = tileKey;
                img.keyed = true;
                img.version = version;
                continue;
            }
            TilePainter.Painted p = tiles.painted(tx, ty, in, stamp);
            TilePainter.Input painted = tiles.paintedInput(tx, ty);
            MapTiles.raster(painted == null ? in : painted, p, level, px, buffer);
            if (img == null) {
                img = new Img();
                img.image = new WritableImage(w, w);
                pictures.put(key, img);
            }
            img.image.getPixelWriter().setPixels(0, 0, w, w, PixelFormat.getIntArgbInstance(), buffer, 0, w);
            img.stamp = stamp;
            img.key = tileKey;
            img.keyed = true;
            img.version = version;
            dirty = true;
        }
        return false;
    }

    /** A tile's plans' jobs handed to WORKER, each kept on the FX thread when it has run, and the view drawn again. */
    private void ask(long tx, long ty) {
        final MapTiles askedFor = tiles;
        final CityMap map = shownMap;
        final int moveSerial = move == null ? 0 : move.serial;
        final Pictures pictures = move == null ? null : picturesFor(frame().level(), MapFrame.tilePx(frame().level(), frame().scale()));
        for (CityMap.Job j : tiles.jobs(tx, ty)) {
            WORKER.submit(() -> {
                if (tiles != askedFor) return;      // (TR1) a map a replay has stepped past: its plans are not drawn
                try {
                    j.run();
                } catch (RuntimeException e) {
                    System.out.println("A district's plan could not be drawn: " + e);
                    if (moveSerial != 0) {
                        Platform.runLater(() -> {
                            if (move != null && move.serial == moveSerial) move.stuckTiles.add(((long) cacheIndex(pictures) << 58) ^ MapTiles.key(tx, ty));
                            requestDraw();
                        });
                        return;
                    }
                }
                Platform.runLater(() -> {
                    if (tiles == askedFor) map.adopt(j);
                    requestDraw();
                });
            });
        }
    }

    /** An Earth tile's ground read on WORKER (MapTiles' groundAway(), MWT1), kept on the FX thread when it is, and the view drawn again. */
    private void askGround(long tx, long ty) {
        if (!tiles.askGround(tx, ty)) return;
        final MapTiles askedFor = tiles;
        final World.Key world = shownMap.worldKey();
        final int moveSerial = move == null ? 0 : move.serial;
        final long slot = move == null ? 0 : ((long) cacheIndex(picturesFor(frame().level(), MapFrame.tilePx(frame().level(), frame().scale()))) << 58) ^ MapTiles.key(tx, ty);
        WORKER.submit(() -> {
            if (tiles != askedFor) return;      // a map a replay has stepped past
            MapTiles.Ground ground = null;
            try {
                ground = MapTiles.ground(world, tx, ty);
            } catch (RuntimeException | Error e) {        // an Error too: the tile would be asked for, and come back, never
                System.out.println("A tile's ground could not be read: " + e);
            }
            final MapTiles.Ground got = ground;
            Platform.runLater(() -> {
                if (got == null && moveSerial != 0 && move != null && move.serial == moveSerial) move.stuckTiles.add(slot);
                // A replay's step has swapped the map for another of the same world, whose ground is the same.
                MapTiles now = tiles != null && shownMap.worldKey().equals(world) ? tiles : askedFor;
                now.keepGround(tx, ty, got);
                requestDraw();
            });
        });
    }

    /** The tiles in view, nearest the view's middle first. */
    private static List<long[]> tilesInView(MapFrame f) {
        List<long[]> out = new ArrayList<>();
        double mx = f.plotX(f.width() / 2) / World.TILE, my = f.plotY(f.height() / 2) / World.TILE;
        for (long ty = f.tileY0(); ty <= f.tileY1(); ty++) {
            for (long tx = f.tileX0(); tx <= f.tileX1(); tx++) out.add(new long[] { tx, ty });
        }
        out.sort((a, b) -> Double.compare(dist(a, mx, my), dist(b, mx, my)));
        return out;
    }

    private static double dist(long[] t, double mx, double my) {
        double dx = t[0] + 0.5 - mx, dy = t[1] + 0.5 - my;
        return dx * dx + dy * dy;
    }

    private static long nodeKey(long plots, long nx, long ny) {
        return ((long) Long.numberOfTrailingZeros(plots) << 48) ^ (nx << 24) ^ ny;
    }

    private boolean paintNodes(MapFrame f, long deadline) {
        picturesWanted.clear();
        try {
            return paintNodes(f.nodePlots(), f.nodeX0(), f.nodeX1(), f.nodeY0(), f.nodeY1(), deadline, shownMap.picturesKept(), f);
        } finally {
            askPictures(f);
        }
    }

    /**
     * The district pictures the far nodes drawn this frame lacked (0.7.128,
     * batch MM1; MapTiles.wanted()): their plans' jobs (CityMap.pictureJobs())
     * handed to WORKER as one task, in order, while the view's districts fit
     * what the map keeps (MapTiles.picturesFit()) - each district once until
     * they come back, kept here (CityMap.adopt()), and the nodes that waited
     * drawn again (their count of pictures kept moved), which ask for the
     * rest: a frame hands out jobs for FRAME_MS at most, their inputs read
     * here.
     */
    private void askPictures(MapFrame f) {
        if (picturesWanted.isEmpty() || !tiles.picturesFit(f)) return;
        final MapTiles askedFor = tiles;
        final CityMap map = shownMap;
        final int moveSerial = move == null ? 0 : move.serial;
        final List<CityMap.District> asked = new ArrayList<>();
        final List<CityMap.Job> jobs = new ArrayList<>();
        long until = System.nanoTime() + (long) (FRAME_MS * 1e6);
        for (CityMap.District d : picturesWanted) {
            if (System.nanoTime() > until) break;
            if (move != null && move.stuckPictures.contains(d)) continue;
            if (!picturesAsked.add(d)) continue;
            asked.add(d);
            jobs.addAll(map.pictureJobs(d));
        }
        if (asked.isEmpty()) return;
        WORKER.submit(() -> {
            if (tiles != askedFor) return;      // (TR1) a map a replay has stepped past: its pictures are not drawn
            boolean failed = false;
            for (CityMap.Job j : jobs) {
                try {
                    j.run();
                } catch (RuntimeException e) {
                    System.out.println("A district's picture could not be drawn: " + e);
                    failed = true;
                }
            }
            final boolean gaveUp = failed;
            Platform.runLater(() -> {
                if (tiles != askedFor) return;
                if (gaveUp && move != null && move.serial == moveSerial) move.stuckPictures.addAll(asked);
                for (CityMap.Job j : jobs) map.adopt(j);
                picturesAsked.removeAll(asked);
                requestDraw();
            });
        });
    }

    /**
     * The far nodes nx0 to nx1 across and ny0 to ny1 down at `plots` plots a pixel: their ground asked of WORKER, coloured here until the deadline (0.7.135: the plane's view's, or the globe's near the city). True when there is more to do.
     *
     * Since batch UP3 a node whose map version has moved is coloured again only if the key it is drawn from moved
     * (MapTiles.nodeKey(), kept in Img.stamp: equal keys, equal pixels), so a month that places in one district
     * colours the nodes over it and no more; a node drawn short of a picture is coloured on every version move, as
     * that is what asks again for the pictures it lacks - while the view asks for pictures at all (MapTiles.picturesFit()
     * of `asker`, the frame askPictures() is handed): past that, a city of thousands of districts seen wide, it would ask
     * nothing, and is held with the rest. farRecoloured() counts the nodes coloured.
     */
    private boolean paintNodes(long plots, long nx0, long nx1, long ny0, long ny1, long deadline, long picturesKept, MapFrame asker) {
        long span = MapFrame.NODE_PX * plots;
        World.Key world = shownMap.worldKey();
        int n = MapFrame.NODE_PX;
        if (buffer.length < n * n) buffer = new int[n * n];
        // The nodes this view wants (MS2): WORKER's queue skips a node asked for in a view that has moved on, and the nodes this call
        // asks for go in from the middle of the view out - a pan at the near strides, 128 to 2,048 px a node, asks a few at a time.
        final long[] wanted = { plots, nx0, nx1, ny0, ny1 };
        nodesWanted = wanted;
        List<long[]> asking = new ArrayList<>();
        // Whether the view asks for the pictures its nodes lack (MapTiles.picturesFit()): found once a call, when a partial node's key held.
        Boolean fits = null;
        for (long ny = ny0; ny <= ny1; ny++) {
            for (long nx = nx0; nx <= nx1; nx++) {
                long key = nodeKey(plots, nx, ny);
                if (move != null && move.stuckNodes.contains(key)) continue;
                Img img = nodes.get(key);
                if (img == null) {
                    // Its ground asked of WORKER once; the answer asks for a frame.
                    if (nodesAsked.add(key)) asking.add(new long[] { nx, ny, key });
                    continue;
                }
                if (img.version == version && !(img.partial && img.pictures != picturesKept)) continue;
                if (moveRunning() && takeNode(img, key, picturesKept)) {      // (CM1) a loaded move's month, taken from what the load kept of it
                    nodeColoured(nx * span, ny * span, span);
                    continue;
                }
                if (System.nanoTime() > deadline) {
                    askNodes(asking, plots, span, world, wanted);
                    return true;
                }
                // The version moved: coloured again only if what the node is drawn from did (MapTiles.nodeKey()). A node drawn short of
                // a picture always is - colouring is what asks again for the pictures it lacks.
                long drawnFrom = tiles.nodeKey(nx * span, ny * span, plots, true);
                if (img.image != null && img.stamp == drawnFrom) {
                    boolean hold = !img.partial;
                    if (!hold) {
                        if (fits == null) fits = tiles.picturesFit(asker);
                        hold = !fits;
                    }
                    if (hold) {
                        img.version = version;
                        continue;
                    }
                }
                img.stamp = drawnFrom;
                farRecoloured++;
                img.partial = tiles.nodePixels(nx * span, ny * span, plots, img.ground, img.relief, true, buffer) > 0;
                img.pictures = picturesKept;
                picturesWanted.addAll(tiles.wanted());
                if (img.image == null) img.image = new WritableImage(n, n);
                img.image.getPixelWriter().setPixels(0, 0, n, n, PixelFormat.getIntArgbInstance(), buffer, 0, n);
                if (img.pixels == null) img.pixels = new int[n * n];
                System.arraycopy(buffer, 0, img.pixels, 0, n * n);
                img.version = version;
                dirty = true;
                nodeColoured(nx * span, ny * span, span);
            }
        }
        askNodes(asking, plots, span, world, wanted);
        return false;
    }

    /** The far nodes the view being painted wants - {plots a pixel, nx0, nx1, ny0, ny1} - which WORKER's queue reads from its own thread (MS2). */
    private volatile long[] nodesWanted;

    /**
     * The far nodes a call of paintNodes() found it lacked, each {nx, ny, key}, their ground asked of WORKER from the middle of `wanted`
     * out (MS2). A node still queued when the view has moved on - a pan or a wheel notch since it was asked - is dropped unread rather than
     * read in its turn (nodesAsked forgets it and a frame is asked, so a view that comes back asks for it again): at the near strides a
     * node is 128 to 2,048 px across, a drag of a screen asks for a dozen and a fast one for a hundred, and each is 5 to 10 ms of
     * the one worker, so the queue would hold the view's own nodes behind a screen of them it left.
     */
    private void askNodes(List<long[]> asking, long plots, long span, World.Key world, long[] wanted) {
        if (asking.isEmpty()) return;
        final double cx = (wanted[1] + wanted[2]) / 2.0, cy = (wanted[3] + wanted[4]) / 2.0;
        asking.sort((a, b) -> Double.compare(Math.hypot(a[0] - cx, a[1] - cy), Math.hypot(b[0] - cx, b[1] - cy)));
        final int n = MapFrame.NODE_PX;
        for (long[] a : asking) {
            final long nx = a[0], ny = a[1], key = a[2], x0 = nx * span, y0 = ny * span;
            final MapTiles askedFor = tiles;
            final int moveSerial = move == null ? 0 : move.serial;
            WORKER.submit(() -> {
                long[] w = nodesWanted;
                if (w == null || w[0] != plots || nx < w[1] || nx > w[2] || ny < w[3] || ny > w[4]) {
                    Platform.runLater(() -> {
                        nodesAsked.remove(key);
                        requestDraw();
                    });
                    return;
                }
                byte[] relief, ground;
                try {
                    relief = world.earth() ? new byte[n * n] : null;
                    ground = MapTiles.nodeTerrain(world, x0, y0, plots, relief);
                } catch (RuntimeException e) {
                    if (moveSerial == 0) throw e;
                    System.out.println("A node's ground could not be drawn: " + e);
                    Platform.runLater(() -> {
                        if (tiles != askedFor) return;
                        nodesAsked.remove(key);
                        if (move != null && move.serial == moveSerial) move.stuckNodes.add(key);
                        requestDraw();
                    });
                    return;
                }
                Platform.runLater(() -> {
                    nodesAsked.remove(key);
                    if (tiles != askedFor) return;
                    Img got = new Img();
                    got.ground = ground;
                    got.relief = relief;
                    nodes.put(key, got);
                    requestDraw();
                });
            });
        }
    }

    /** How many far nodes this view has coloured (batch UP3): the figure a probe reads against the nodes in view. */
    long farRecoloured() { return farRecoloured; }

    /* =====================================================================
       THE DRAWING
       ===================================================================== */

    private void draw() {
        drawView();
        // (UX5) whatever the view drew: what is laid over the plane's buildings leaves with the plane (REV-UX5 6: the globe and a loading move returned before it).
        if (onDrawn != null) onDrawn.run();
    }

    private void drawView() {
        labelCall = null;
        hitTol = -1;
        layer = swapLayer = streetsLayer = 0;      // (UXM1) the layers this frame lays, in their order
        if (drawLoading()) return;      // (CM1) a replay's move being loaded: the words alone
        if (onGlobe()) {
            drawGlobe();
            drawReady();
            return;
        }
        MapFrame f = frame();
        GraphicsContext gc = canvas.getGraphicsContext2D();
        double w = f.width(), h = f.height();
        gc.setFill(colour(TileRaster.VOID));
        gc.fillRect(0, 0, w, h);
        boatsLive = false;
        trucksStand = 0;
        aimLabel(f);
        // (UXM1) Where the globe's picture is laid over the plane (the swap below), the lens's streets go over it, or it hides them.
        boolean swapOver = expanded && globe != null && tiles != null && globe.crossfade() > 0;
        if (tiles != null) {
            int level = f.level();
            if (level == MapFrame.FAR) {
                drawNodes(gc, f);
                if (!swapOver) lensStreets(gc, f);
            } else {
                drawTiles(gc, f, level);
                if (!swapOver) lensStreets(gc, f);     // (UXM1) the traffic lens's streets, over the ground and under what moves on it
                harbourYards(gc, f);
                harbourQuay(gc, f);
                boats(gc, f, level);
                trains(gc, f, level);
                trucks(gc, f, level);
            }
        }
        // The swap (0.7.135): a notch inside the handoff the globe's picture of the plane's own nodes is laid over them, whole at
        // the handoff and gone a notch in (GlobeFrame.crossfade(), the view's: this is the plane's tier, so the scale's).
        if (expanded && globe != null && tiles != null) {
            double a = globe.crossfade();
            if (a > 0) {
                composeGlobe(MODE_FADE);
                gc.setGlobalAlpha(a);
                drawGlobeImage(gc);
                gc.setGlobalAlpha(1);
                swapLayer = ++layer;
            }
        }
        if (swapOver) lensStreets(gc, f);
        planeBorders(gc, f);
        worldLines(gc, f);
        overlays(gc, f);
        if (expanded && !landTools) lit.draw(gc, f, shownMap);      // (UX5) what a page lit, over the map's own picture
        if (expanded && !landTools) lenses.over(gc, f, ui.game, edge);      // (UXM1) the traffic lens's key and The chain's call-outs
        tradeArrows(gc);
        drawRings(gc);
        partnerLabel(gc, f);
        drawBox(gc);
        placeBuyCard();
        placeNationCard();
        drawReady();
    }

    /* =====================================================================
       THE BUILDINGS (UX5, 2026-11-30; docs/queue/UX5.md)

       The plain ground's two hooks for the pages: a click on it reports the
       building under it (cardsOn()), and a page lights a set of them
       (light(), drawn by MapLit). Both are the plain ground's: the land
       office's clicks are its offers', and its map lights nothing. How the
       map draws its ground is not touched by either.
       ===================================================================== */

    private final MapLit lit = new MapLit();

    /** Told the building a click on the plain ground found, null for none (MapCards). */
    private java.util.function.Consumer<CityMap.Standing> onBuilding;

    /** Run when a frame has been drawn: what stands beside a building follows it (MapCards). */
    private Runnable onDrawn;

    /** Takes Esc on the plain ground before the frame does, true when it had something to close (MapCards). */
    private java.util.function.BooleanSupplier onEscape;

    /** The map's cards (MapCards): what a click reports to, what a frame drawn runs, and what Esc closes first. */
    void cardsOn(java.util.function.Consumer<CityMap.Standing> clicked, Runnable drawn, java.util.function.BooleanSupplier escape) {
        onBuilding = clicked;
        onDrawn = drawn;
        onEscape = escape;
    }

    /** Lights a set of buildings on the plain ground, or none (null). */
    void light(MapBuildings.Lit set) {
        if (lit.set(set)) requestDraw();
    }

    /** The view on a plot of the plane at a scale, on the globe too. */
    void lookAt(double x, double y, double scale) {
        if (!expanded || big == null) return;
        big.set(x, y, scale);
        if (globe != null) {
            globe.fromPlane(big.centreX(), big.centreY(), big.scale());
            follow();
        }
        requestDraw();
    }

    /** The key's head, which folds it (the checks press it). */
    javafx.scene.Node legendHead() { return legendHead; }

    /** The building whose card is open, outlined; null for none. */
    void markBuilding(CityMap.Standing s) {
        if (lit.mark(s)) requestDraw();
    }

    /** What is lit and what the last frame drew of it (MapCards, the checks). */
    MapLit lit() { return lit; }

    /* ----- UXM1: the traffic lens and The chain's call-outs (MapLenses), beside what a page lights ----- */

    private final MapLenses lenses = new MapLenses();

    /** The traffic lens and the call-outs, and what the last frame drew of them (the console, Roads, the checks). */
    MapLenses lenses() { return lenses; }

    /** The layers the last frame laid, counted in their order: the swap's globe picture, the lens's streets (0 for not laid). */
    private int layer, swapLayer, streetsLayer;

    /** Whether the last frame laid the swap's globe picture and the traffic lens's streets after it, over it (the checks'). */
    boolean streetsOverSwap() { return swapLayer > 0 && streetsLayer > swapLayer; }

    /** The traffic lens on or off (the console's Traffic, Roads' "Traffic on the map"). */
    void traffic(boolean on) {
        if (lenses.traffic(on)) requestDraw();
    }

    /** The free part of the map at the frame's place (BottomConsole.place()): past the panel, over the console; and The chain's call-outs, on while The chain is the page beside the map. */
    void lensRoom(double left, double foot, boolean chainBeside) {
        boolean moved = lenses.room(left, foot);
        if (lenses.chain(ui.game, chainBeside) || moved && (lenses.traffic() || chainBeside)) requestDraw();
    }

    /** The traffic lens's streets in the frame's scale, with another frame asked while pictures of them are owed. */
    private void lensStreets(GraphicsContext gc, MapFrame f) {
        if (!expanded || landTools) return;
        lenses.streets(gc, f, shownMap, ui.game);
        if (lenses.traffic()) streetsLayer = ++layer;
        if (lenses.owed()) requestDraw();
    }

    /** The view's frame where the plane is drawn - where a building has a place on the screen - or null on the globe and behind a loading move's words. */
    MapFrame planeFrame() { return onGlobe() || loading() ? null : frame(); }

    /**
     * The building under a point of the plain ground as the map draws it - off the painter's own plots, so it is the one the
     * hover names - or null: none there, a scale its buildings are not drawn one by one at (L0 alone draws them so: from L1 out a
     * block of plots is the colour most of them have, REV-UX5 5), or its tile not painted yet.
     */
    CityMap.Standing buildingAt(double sx, double sy) {
        if (!expanded || tiles == null || shownMap == null || onGlobe()) return null;
        MapFrame f = frame();
        if (f.level() != MapFrame.L0) return null;
        long x = (long) Math.floor(f.plotX(sx)), y = (long) Math.floor(f.plotY(sy));
        long tx = Math.floorDiv(x, World.TILE), ty = Math.floorDiv(y, World.TILE);
        if (!tiles.ready(tx, ty)) return null;
        long stamp = tiles.input(tx, ty, in);
        TilePainter.Painted painted = tiles.painted(tx, ty, in, stamp);
        TilePainter.Input pin = tiles.paintedInput(tx, ty);
        int plot = (int) ((y - ty * World.TILE) * World.TILE + (x - tx * World.TILE));
        int type = LandMap.buildingAt(pin == null ? in : pin, painted, plot);
        if (type < 0) type = atSeaAt(painted.sea[plot] & TilePainter.SEA_WORK);
        if (type < 0) return null;
        CityMap.Standing s = shownMap.standingAt(type, x, y);
        return s != null ? s : new CityMap.Standing(type, x, y, 1, 1);
    }

    /** The kind that a plot's work at sea is: a platform's jacket, or one of its wells; -1 for the rest. */
    private int atSeaAt(int work) {
        if (work != TilePainter.JACKET && work != TilePainter.WELL) return -1;
        for (BuildingsTemplate t : ui.game.getBuildingManager().getTemplates()) {
            if (work == TilePainter.JACKET ? t.isPlatform() : t.isPlatformWell()) return t.getId();
        }
        return -1;
    }

    /** Whether a building the map drew still stands where it was: true while the map, or the plans about it, are being drawn. */
    boolean stillStands(CityMap.Standing s) {
        if (shownMap == null || tiles == null) return true;
        if (!tiles.ready(Math.floorDiv(s.x(), World.TILE), Math.floorDiv(s.y(), World.TILE))) return true;
        BuildingVisual.Type[] types = shownMap.types();
        if (s.type() >= types.length || types[s.type()] == null || !types[s.type()].drawn()) return ui.game.getBuildingManager().getQuantity(s.type()) > 0;
        return shownMap.standingAt(s.type(), s.x(), s.y()) != null;
    }

    /* =====================================================================
       THE WORLD LINE (0.8.1, batch FR0; spec-freight 4.1, D13)
       ===================================================================== */

    /** The world line's label as measured: its font, its width (and the shared label's) and its height above the baseline, kept until the font changes (FX2, FX5). */
    private javafx.scene.text.Font worldLabelFont;
    private double worldLabelW, worldLabelBothW, worldLabelH;

    /**
     * The highway's and the main line's faded runs past the city's ground
     * (CityMap.worldLines()): each from its point along its way out over dry
     * ground, as far as the land runs (CityMap.WorldLine.reach(), at most
     * CityMap.WORLD_REACH) and no farther, clipped to the canvas, the highway
     * in its road colour at WORLD_LINE_ALPHA, the railway dashed in RAIL_DARK;
     * labelled once near the far end of the part in view, the label kept
     * inside the view (LandMap.worldLabelAt, FX2); the lines' labels are placed
     * together (LandMap.worldLabels(), FX5), so two lines leaving side by side
     * do not print over each other: one slides back along its line, or the
     * two share a label.
     */
    private void worldLines(GraphicsContext gc, MapFrame f) {
        if (shownMap == null) return;
        List<CityMap.WorldLine> lines = shownMap.worldLines();
        if (lines.isEmpty()) return;
        double scale = f.scale(), w = f.width(), h = f.height();
        javafx.scene.text.Font labelFont = Palette.Fonts.monoFont(Palette.SIZE_BODY);
        if (!labelFont.equals(worldLabelFont)) {
            javafx.scene.text.Text probe = new javafx.scene.text.Text(LandMap.WORLD_WORDS);
            probe.setFont(labelFont);
            worldLabelW = probe.getLayoutBounds().getWidth();
            worldLabelH = probe.getBaselineOffset();
            probe.setText(LandMap.WORLD_BOTH_WORDS);
            worldLabelBothW = probe.getLayoutBounds().getWidth();
            worldLabelFont = labelFont;
        }
        double[][] parts = new double[lines.size()][];
        for (int i = 0; i < lines.size(); i++) {
            CityMap.WorldLine line = lines.get(i);
            boolean highway = line.net() == CityRuns.HIGHWAYS;
            double sx = f.screenX(line.x()), sy = f.screenY(line.y());
            double r = Math.toRadians(line.way());
            double dx = Math.cos(r), dy = Math.sin(r);
            double[] cut = rayRect(sx, sy, dx, dy, line.reach() * scale, w, h);
            if (cut == null) continue;
            parts[i] = cut;
            gc.setStroke(colour(highway ? TileRaster.ROAD[BuildingVisual.HIGHWAY] : TileRaster.RAIL_DARK, WORLD_LINE_ALPHA));
            gc.setLineWidth(highway ? Math.max(2, 0.86 * scale) : Math.max(1.5, 0.52 * scale));
            if (highway) gc.setLineDashes((double[]) null);
            else gc.setLineDashes(6, 5);
            gc.strokeLine(cut[0], cut[1], cut[2], cut[3]);
            gc.setLineDashes((double[]) null);
        }
        // The labels once every line is cut, so that they are placed apart (FX5).
        LandMap.WorldLabel[] labels = LandMap.worldLabels(parts, worldLabelW, worldLabelBothW, worldLabelH, w, h);
        gc.setFont(labelFont);
        gc.setFill(Color.rgb(255, 255, 255, WORLD_LINE_ALPHA));
        for (LandMap.WorldLabel at : labels) {
            if (at != null) gc.fillText(at.words(), at.x(), at.y());
        }
    }

    /** The part of the segment (x, y) + t (dx, dy), 0 <= t <= tMax, that lies on the canvas, {x0, y0, x1, y1}; null when it misses it. */
    private static double[] rayRect(double x, double y, double dx, double dy, double tMax, double w, double h) {
        double t0 = 0, t1 = tMax;
        if (Math.abs(dx) < 1e-12) {
            if (x < 0 || x > w) return null;
        } else {
            double a = (0 - x) / dx, b = (w - x) / dx;
            if (a > b) { double q = a; a = b; b = q; }
            t0 = Math.max(t0, a);
            t1 = Math.min(t1, b);
        }
        if (Math.abs(dy) < 1e-12) {
            if (y < 0 || y > h) return null;
        } else {
            double a = (0 - y) / dy, b = (h - y) / dy;
            if (a > b) { double q = a; a = b; b = q; }
            t0 = Math.max(t0, a);
            t1 = Math.min(t1, b);
        }
        if (t0 > t1 || t1 < 0) return null;
        double from = Math.max(0, t0);
        return new double[] { x + dx * from, y + dy * from, x + dx * t1, y + dy * t1 };
    }

    /* =====================================================================
       THE BOATS (0.7.97, batch O13)
       ===================================================================== */

    /** The boats' clock, in boat-months: the game's clock (UserInterface.clockMonths()) over BOAT_GAME_MONTHS. */
    private double boatClock() {
        return ui.clockMonths() / BOAT_GAME_MONTHS;
    }

    /**
     * The lanes and the boats over the tiles: the lanes on screen as a band
     * and dashes (from L2 in), and from L1 in the boats the month's
     * schedule puts on them at the clock - each one's hull, deck and bridge
     * (ShipShapes), a dart of its colour when it is small, fading in the
     * abyss. The routes are found on WORKER the first time, and again as
     * terminals are laid, only the new ones; nothing is drawn until they are.
     * Since SL1 (2026-10-28) the lanes are SeaLanes', each leg of all the
     * routes once - terminals share a lane (SeaRoutes) - and only the legs
     * on screen are asked for and stroked, as one path: a lane many routes
     * ride is one band, not many laid over one another. The boats are the
     * schedule's, one route a berth, riding the lane's legs.
     */
    private void boats(GraphicsContext gc, MapFrame f, int level) {
        if (shownMap == null || shownMap.shore().isEmpty()) return;
        List<BoatSchedule.Route> routes = shownMap.seaRoutesIfFound();
        SeaLanes lanes = shownMap.seaLanesIfFound();
        if (routes == null || lanes == null) {
            askRoutes();
            return;
        }
        if (routes.isEmpty()) return;
        double clock = boatClock();
        int m = (int) Math.floor(clock);
        double t = clock - m;
        Game g = ui.game;
        CallPartners partners = partnersNow();
        if (schedule == null || scheduleMonth != m || scheduleRoutes != routes || scheduleGameMonth != g.getMonth() || schedulePartners != partners) {
            schedule = BoatSchedule.of(m, g.getPorts(), routes, Ports.bulkShipsStanding(g.getBuildingManager()), partners);
            scheduleMonth = m;
            scheduleRoutes = routes;
            scheduleGameMonth = g.getMonth();
            schedulePartners = partners;
        }
        double margin = ShipShapes.lengthM(Ports.Ship.VLCC) / World.PLOT_M * ShipShapes.BOOST;
        long x0 = (long) Math.floor(f.plotX(0) - margin), y0 = (long) Math.floor(f.plotY(0) - margin);
        long x1 = (long) Math.ceil(f.plotX(f.width()) + margin), y1 = (long) Math.ceil(f.plotY(f.height()) + margin);
        // The legs of the lanes on screen, once each, stroked as one path: the band, then the dashes - and (WN7) where the lane forks at the
        // offing, the exits this month's partners take, each offing's once, in the same path.
        double[] legs = lanes.crossing(x0, y0, x1, y1), forks = schedule.forks(x0, y0, x1, y1);
        int crossing = legs.length / 4, forking = forks.length / 4;
        if (crossing > 0 || forking > 0) {
            gc.setLineCap(javafx.scene.shape.StrokeLineCap.ROUND);
            gc.setLineJoin(javafx.scene.shape.StrokeLineJoin.ROUND);
            gc.beginPath();
            for (int i = 0; i < legs.length; i += 4) {
                gc.moveTo(f.screenX(legs[i]), f.screenY(legs[i + 1]));
                gc.lineTo(f.screenX(legs[i + 2]), f.screenY(legs[i + 3]));
            }
            for (int i = 0; i < forks.length; i += 4) {
                gc.moveTo(f.screenX(forks[i]), f.screenY(forks[i + 1]));
                gc.lineTo(f.screenX(forks[i + 2]), f.screenY(forks[i + 3]));
            }
            gc.setStroke(colour(ShipShapes.IMPORT, LANE_BAND_ALPHA));
            gc.setLineWidth(LANE_BAND_PX);
            gc.setLineDashes((double[]) null);
            gc.stroke();
            gc.setStroke(colour(ShipShapes.IMPORT, LANE_DASH_ALPHA));
            gc.setLineWidth(1);
            gc.setLineDashes(5, 6);
            gc.stroke();
            gc.beginPath();
        }
        gc.setLineDashes((double[]) null);
        gc.setLineCap(javafx.scene.shape.StrokeLineCap.SQUARE);
        gc.setLineJoin(javafx.scene.shape.StrokeLineJoin.MITER);
        drawnClock = clock;
        if (level == MapFrame.L2 || (crossing == 0 && forking == 0) || schedule.callCount() == 0) return;
        boatsLive = true;
        double s = f.scale();
        // From MapFrame.DETAIL_FROM in a docked boat lies alongside its quay where it fits (BoatSchedule.berthed()), weighed against every boat docked
        // at t, not the frame's, so panning never turns a boat; the lookup is a binary search a route, and only a frame that holds a docked boat asks.
        List<BoatSchedule.Boat> shown = schedule.drawn(schedule.frame(x0, y0, x1, y1, t), t, s, shownMap.shore());
        for (BoatSchedule.Boat b : shown) {
            double bx = f.screenX(b.x()), by = f.screenY(b.y());
            if (bx < -margin * s || by < -margin * s || bx > f.width() + margin * s || by > f.height() + margin * s) continue;
            int c = ShipShapes.colour(b);
            double[][] hull = ShipShapes.hull(b, s);
            double drawn = ShipShapes.drawnLength(b, s);
            if (hitTol >= 0 && b.alpha() >= HIT_ALPHA && Math.abs(b.x() - hitX) <= drawn / 2 + hitTol && Math.abs(b.y() - hitY) <= drawn / 2 + hitTol) {
                nameable(b.call(), polygonGap(hitX, hitY, hull[0], hull[1]), Math.hypot(b.x() - hitX, b.y() - hitY), bx, by);
            }
            if (drawn * s <= ShipShapes.LEAST_PX + 1e-9) {
                fillShape(gc, f, hull, colour(c, b.alpha()));
                continue;
            }
            fillShape(gc, f, hull, colour(b.loaded() ? ShipShapes.HULL_LADEN : ShipShapes.HULL_EMPTY, b.alpha()));
            double[][][] deck = ShipShapes.deck(b, s);
            boolean boxes = b.call().cargo() == Ports.Cargo.CONTAINER;
            for (int k = 0; k < deck.length; k++) {
                fillShape(gc, f, deck[k], boxes ? colour(ShipShapes.boxColour(b, k), b.alpha()) : colour(c, 0.6 * b.alpha()));
            }
            fillShape(gc, f, ShipShapes.bridge(b, s), colour(ShipShapes.BRIDGE, 0.85 * b.alpha()));
            gc.setStroke(colour(c, b.alpha()));
            gc.setLineWidth(1.2);
            gc.strokePolygon(screenXs(f, hull[0]), screenYs(f, hull[1]), hull[0].length);
        }
        if (s > MapFrame.DETAIL_FROM) cranes(gc, f, shown, routes, t);
    }

    /* ----- the harbour's quay and its boats alongside (HB1, 2026-11-08) ----- */

    /**
     * The harbour's quays as walls (CityShore.walls()) over the tiles and under the boats, from MapFrame.DETAIL_FROM in and not below it
     * (HB1; Jerus, 2026-10-31, HB2's "at 500m is where the detail would be"): in the colour the tiles paint a quay plot, TileRaster.QUAY_DECK,
     * and its edge from TileRaster.EDGE_FROM px a plot. Only the walls that meet the frame are asked for (CityShore.wallsIn(), from the set
     * cached on the shore's version) - a few rectangles filled a frame, outside the tiles' FRAME_MS.
     */
    private void harbourQuay(GraphicsContext gc, MapFrame f) {
        if (shownMap == null || !(f.scale() > MapFrame.DETAIL_FROM)) return;
        CityShore shore = shownMap.shore();
        if (shore.isEmpty()) return;
        List<CityShore.Wall> walls = shore.wallsIn((long) Math.floor(f.plotX(0)), (long) Math.floor(f.plotY(0)),
                (long) Math.ceil(f.plotX(f.width())), (long) Math.ceil(f.plotY(f.height())));
        if (walls.isEmpty()) return;
        gc.setFill(colour(TileRaster.QUAY_DECK));
        for (CityShore.Wall w : walls) {
            double sx = f.screenX(w.x0()), sy = f.screenY(w.y0());
            gc.fillRect(sx, sy, f.screenX(w.x0() + w.w()) - sx, f.screenY(w.y0() + w.h()) - sy);
        }
        if (f.scale() < TileRaster.EDGE_FROM) return;
        gc.setStroke(colour(TileRaster.QUAY_EDGE));
        gc.setLineWidth(1);
        for (CityShore.Wall w : walls) {
            double sx = f.screenX(w.x0()), sy = f.screenY(w.y0());
            gc.strokeRect(sx + 0.5, sy + 0.5, f.screenX(w.x0() + w.w()) - sx - 1, f.screenY(w.y0() + w.h()) - sy - 1);
        }
    }

    /* ----- the harbour's yards, their stock and the quay's rail (HB2, 2026-11-09) ----- */

    /**
     * The terminals' yards and the quay's rail as pictures over the tiles' flat boxes and under the walls and the boats, from
     * MapFrame.DETAIL_FROM in and not below it: each work of the shore that meets the frame as HarbourYard.picture() paints it - its kind
     * (HarbourYard.kindOf()), its stock at the step its kind's terminals were busy this month (Ports.busy() of the berths found once a game
     * month, HarbourYard.step()), its rail bits from the map's QuayRail and a train standing on a railed yard that moved cargo - then the
     * plots of track between the boxes (QuayRail.cells()). It is a picture over the box and not tile paint because the tiles draw from
     * 3.2 px a plot and the detail starts at DETAIL_FROM, and a stock that steps with the month would make every tile dirty every month.
     * The pictures are kept (YARD_IMAGES_KEPT) by what they are made from, so a pan or a zoom paints none; a frame paints at most
     * YARDS_A_FRAME new ones, a work past that is left as the tile drew it and the canvas asked to draw again. Every figure is the model's.
     */
    private void harbourYards(GraphicsContext gc, MapFrame f) {
        if (shownMap == null || ui.game == null || !(f.scale() > MapFrame.DETAIL_FROM)) return;
        CityShore shore = shownMap.shore();
        if (shore.isEmpty()) return;
        Game g = ui.game;
        if (yardBerths == null || yardBerthsMonth != g.getMonth() || yardBerthsShore != shore || yardBerthsVersion != shore.version()) {
            yardBerths = Ports.berths(g.getBuildingManager());
            yardBerthsMonth = g.getMonth();
            yardBerthsShore = shore;
            yardBerthsVersion = shore.version();
        }
        Ports ports = g.getPorts();
        QuayRail railed = shownMap.quayRail();
        BuildingVisual.Type[] types = shownMap.types();
        Ports.Cargo[] cargos = Ports.Cargo.values();
        double fx0 = f.plotX(0), fy0 = f.plotY(0), fx1 = f.plotX(f.width()), fy1 = f.plotY(f.height());
        int fresh = 0;
        boolean later = false;
        gc.setImageSmoothing(f.scale() < HarbourYard.PX);
        for (CityShore.Work w : shore.works()) {
            if (w.x0() + w.w() <= fx0 || w.x0() >= fx1 || w.y0() + w.h() <= fy0 || w.y0() >= fy1) continue;
            BuildingVisual.Type type = w.type() >= 0 && w.type() < types.length ? types[w.type()] : null;
            HarbourYard.Kind kind = HarbourYard.kindOf(type);
            if (kind == null) continue;
            int level = 0;
            if (kind != HarbourYard.Kind.TANKS && type.berth() >= 0 && type.berth() < cargos.length) {
                level = HarbourYard.step(ports.busy(cargos[type.berth()], yardBerths));
            }
            int rail = railed.bits(w);
            if (rail != 0 && level > 0) rail |= HarbourYard.TRAIN;
            YardKey key = new YardKey(w.x0(), w.y0(), w.w(), w.h(), w.type(), w.side(), kind, level, rail);
            WritableImage img = yardImages.get(key);
            if (img == null) {
                if (fresh >= YARDS_A_FRAME) {
                    later = true;
                    continue;
                }
                fresh++;
                img = imageOf(HarbourYard.picture(w, kind, level, rail), w.w() * HarbourYard.PX, w.h() * HarbourYard.PX);
                yardImages.put(key, img);
            }
            double sx0 = Math.floor(f.screenX(w.x0())), sy0 = Math.floor(f.screenY(w.y0()));
            double sx1 = Math.floor(f.screenX(w.x0() + w.w())), sy1 = Math.floor(f.screenY(w.y0() + w.h()));
            gc.drawImage(img, sx0, sy0, sx1 - sx0, sy1 - sy0);
        }
        for (long[] c : railed.cells()) {
            int side = (int) c[3];
            if (side < 0 || side >= gapImages.length || c[0] + 1 <= fx0 || c[0] >= fx1 || c[1] + 1 <= fy0 || c[1] >= fy1) continue;
            WritableImage img;
            if (c[2] == QuayRail.GAP) {
                img = gapImages[side];
                if (img == null) img = gapImages[side] = imageOf(HarbourYard.gapCell(side), HarbourYard.PX, HarbourYard.PX);
            } else {
                boolean high = c[2] == QuayRail.LEAD_AT_HIGH;
                int i = side * 2 + (high ? 1 : 0);
                img = leadImages[i];
                if (img == null) img = leadImages[i] = imageOf(HarbourYard.leadCell(side, high), HarbourYard.PX, HarbourYard.PX);
            }
            double sx0 = Math.floor(f.screenX(c[0])), sy0 = Math.floor(f.screenY(c[1]));
            gc.drawImage(img, sx0, sy0, Math.floor(f.screenX(c[0] + 1)) - sx0, Math.floor(f.screenY(c[1] + 1)) - sy0);
        }
        gc.setImageSmoothing(true);
        if (later) requestDraw();
    }

    /** An image of w by h ARGB pixels (non-premultiplied, row by row) for the canvas to draw: a yard's picture or a plot of the quay's rail. */
    private static WritableImage imageOf(int[] argb, int w, int h) {
        WritableImage img = new WritableImage(w, h);
        img.getPixelWriter().setPixels(0, 0, w, h, PixelFormat.getIntArgbInstance(), argb, 0, w);
        return img;
    }

    /* ----- the quay's crane (HB2, 2026-11-09) ----- */

    /**
     * The cranes over the boats docked in the frame (the caller's test is MapView's DETAIL_FROM: not below it), over their ships: for each
     * docked boat the terminal at the berth its route ends in (QuayCrane.worksByBerth(), found again only when the shore's version moves)
     * and each of QuayCrane.reaches() at the share of its time at the quay (BoatSchedule.atQuay()), snapped to whole pixels - a line from
     * the ship to the apron a line-width thick (s / HarbourYard.PX px, at least one) and capped at both ends; on it a box (a grab of ore
     * for dry bulk) at the hook, or for the hook back bare a bar across the line; a tanker's arm is the line and a block at the apron end.
     * Where the line, hook and load stand is the model's; this only turns plots into pixels.
     */
    private void cranes(GraphicsContext gc, MapFrame f, List<BoatSchedule.Boat> boats, List<BoatSchedule.Route> routes, double t) {
        CityShore shore = shownMap.shore();
        if (craneShore != shore || craneVersion != shore.version()) {
            craneWorks = QuayCrane.worksByBerth(shore);
            craneShore = shore;
            craneVersion = shore.version();
        }
        if (craneWorks.isEmpty()) return;
        double s = f.scale();
        long lw = Math.max(1, Math.round(s / HarbourYard.PX)), box = Math.max(3, Math.round(0.625 * s)), fill = Math.max(1, Math.round(0.375 * s));
        for (BoatSchedule.Boat b : boats) {
            int ri = b.call().route();
            if (!b.docked() || ri < 0 || ri >= routes.size()) continue;
            BoatSchedule.Berth berth = routes.get(ri).berth();
            CityShore.Work work = craneWorks.get(QuayCrane.berthKey(berth.x(), berth.y()));
            double share = BoatSchedule.atQuay(b.call(), t);
            if (work == null || share < 0) continue;
            for (QuayCrane.Reach r : QuayCrane.reaches(work, b.call().cargo(), b.x(), b.y(), share)) {
                // The line is at a right angle to the shore: vertical on the screen (along its y) or horizontal (along its x).
                boolean vertical = Math.abs(r.y1() - r.y0()) >= Math.abs(r.x1() - r.x0());
                double sx0 = f.screenX(r.x0()), sy0 = f.screenY(r.y0()), sx1 = f.screenX(r.x1()), sy1 = f.screenY(r.y1());
                double a0 = Math.round(vertical ? sy0 : sx0), a1 = Math.round(vertical ? sy1 : sx1), dir = a1 >= a0 ? 1 : -1;
                double left = Math.round((vertical ? sx0 : sy0) - lw / 2.0);
                gc.setFill(colour(QuayCrane.LINE));
                fillSpan(gc, vertical, left, left + lw, a0, a1);
                if (r.load() == QuayCrane.ARM) {
                    double end = Math.round((vertical ? sy1 : sx1) - 1.5 * lw);
                    gc.setFill(colour(QuayCrane.BOX_EDGE));
                    fillSpan(gc, vertical, left - lw, left + 2 * lw, end, end + 3 * lw);
                    continue;
                }
                gc.setFill(colour(QuayCrane.HOOK));
                fillSpan(gc, vertical, left - lw, left + 2 * lw, a0 - dir * lw, a0);
                fillSpan(gc, vertical, left - lw, left + 2 * lw, a1, a1 + dir * lw);
                double hx = f.screenX(r.hx()), hy = f.screenY(r.hy());
                if (r.load() == QuayCrane.BARE) {
                    long bar = Math.max(3, fill);
                    double across = Math.round((vertical ? hx : hy) - bar / 2.0), along = Math.round((vertical ? hy : hx) - lw / 2.0);
                    fillSpan(gc, vertical, across, across + bar, along, along + lw);
                    continue;
                }
                double bx = Math.round(hx - box / 2.0), by = Math.round(hy - box / 2.0), inset = (box - fill) / 2;
                gc.setFill(colour(QuayCrane.BOX_EDGE));
                gc.fillRect(bx, by, box, box);
                gc.setFill(colour(r.load() == QuayCrane.GRAB ? TileRaster.ORE_HEAP : QuayCrane.BOX_FILL));
                gc.fillRect(bx + inset, by + inset, fill, fill);
            }
        }
    }

    /** Fills, in the colour set, the rectangle from across0 to across1 and along0 to along1 (the along pair either way round): x is across for a vertical line and y along it, the other way for a horizontal one. */
    private static void fillSpan(GraphicsContext gc, boolean vertical, double across0, double across1, double along0, double along1) {
        double lo = Math.min(along0, along1), len = Math.abs(along1 - along0), wide = across1 - across0;
        if (vertical) gc.fillRect(across0, lo, wide, len);
        else gc.fillRect(lo, across0, len, wide);
    }

    /* =====================================================================
       THE TRAINS (0.8.2, batch FR1; spec-freight 4.4, D16)
       ===================================================================== */

    /**
     * The trains over the tiles, from L1 in, as the boats: the month's
     * schedule (TrainSchedule, from the railway's tonnes by kind) on the
     * map's routes (CityMap.trainRoutes()) at the boats' clock. At the near
     * view each vehicle's body and from TrainShapes.MARKS_FROM its kind's
     * mark (TrainShapes); at the middle view a dash of the train's colour
     * along the line. Each vehicle fades in along the world line. While a
     * route crosses the view the frame goes on.
     */
    private void trains(GraphicsContext gc, MapFrame f, int level) {
        if (shownMap == null || (level != MapFrame.L0 && level != MapFrame.L1)) return;
        List<TrainSchedule.Route> routes = shownMap.trainRoutes();
        if (routes.isEmpty()) return;
        double clock = boatClock();
        int m = (int) Math.floor(clock);
        double t = clock - m;
        Game g = ui.game;
        CallPartners partners = partnersNow();
        if (trainSchedule == null || trainMonth != m || trainRoutes != routes || trainGameMonth != g.getMonth() || trainPartners != partners) {
            trainSchedule = TrainSchedule.of(m, g.getSectors().freight(), routes, partners);
            trainMonth = m;
            trainRoutes = routes;
            trainGameMonth = g.getMonth();
            trainPartners = partners;
        }
        if (trainSchedule.callCount() == 0) return;
        double margin = TrainSchedule.Kind.HOPPER.length();
        long x0 = (long) Math.floor(f.plotX(0) - margin), y0 = (long) Math.floor(f.plotY(0) - margin);
        long x1 = (long) Math.ceil(f.plotX(f.width()) + margin), y1 = (long) Math.ceil(f.plotY(f.height()) + margin);
        if (!trainSchedule.crosses(x0, y0, x1, y1)) return;
        drawnClock = clock;
        boatsLive = true;
        double s = f.scale();
        for (TrainSchedule.Train tr : trainSchedule.frame(x0, y0, x1, y1, t)) {
            List<TrainSchedule.Car> cars = TrainSchedule.cars(tr, routes.get(tr.call().route()));
            int c = TrainShapes.colour(tr);
            if (s < TrainShapes.CARS_FROM) {
                // The middle view: a dash along the line, each vehicle's step at its own fade.
                gc.setLineCap(javafx.scene.shape.StrokeLineCap.ROUND);
                gc.setLineWidth(Math.max(2, TrainShapes.WIDTH * s));
                for (int i = 0; i + 1 < cars.size(); i++) {
                    TrainSchedule.Car a = cars.get(i), b = cars.get(i + 1);
                    gc.setStroke(colour(c, Math.min(a.alpha(), b.alpha())));
                    gc.strokeLine(f.screenX(a.x()), f.screenY(a.y()), f.screenX(b.x()), f.screenY(b.y()));
                    if (hitTol >= 0 && Math.min(a.alpha(), b.alpha()) >= HIT_ALPHA) {
                        double gap = segmentGap(hitX, hitY, a.x(), a.y(), b.x(), b.y()), half = Math.max(2, TrainShapes.WIDTH * s) / 2 / s;
                        nameable(tr.call(), Math.max(0, gap - half), gap, f.screenX(a.x()), f.screenY(a.y()));
                    }
                }
                gc.setLineCap(javafx.scene.shape.StrokeLineCap.SQUARE);
                continue;
            }
            int mc = TrainShapes.markColour(tr);
            for (TrainSchedule.Car car : cars) {
                double[][] body = TrainShapes.body(car);
                if (hitTol >= 0 && car.alpha() >= HIT_ALPHA && Math.abs(car.x() - hitX) <= TrainSchedule.LOCO_PLOTS + hitTol && Math.abs(car.y() - hitY) <= TrainSchedule.LOCO_PLOTS + hitTol) {
                    nameable(tr.call(), polygonGap(hitX, hitY, body[0], body[1]), Math.hypot(car.x() - hitX, car.y() - hitY), f.screenX(car.x()), f.screenY(car.y()));
                }
                fillShape(gc, f, body, colour(car.loco() ? TrainShapes.LOCO : c, car.alpha()));
                if (s < TrainShapes.MARKS_FROM) continue;
                double[][] mark = TrainShapes.mark(car, tr);
                if (mark != null) fillShape(gc, f, mark, colour(mc, car.alpha()));
            }
        }
    }

    /* ----- a boat or a train names its partner (WN7) ----- */

    /**
     * The pointer and the reach of it in plots for the frame about to be drawn, and nothing named yet: boats() and trains() offer the boats and
     * vehicles they draw to nameable() as they draw them, so no second walk of the schedule, and no pointer (off the map, pressed) means none offered.
     */
    private void aimLabel(MapFrame f) {
        labelCall = null;
        double[] p = pointerAt;
        if (p == null || f.scale() <= 0) {
            hitTol = -1;
            return;
        }
        hitX = f.plotX(p[0]);
        hitY = f.plotY(p[1]);
        hitTol = HIT_PX / f.scale();
        labelScore = Double.MAX_VALUE;
    }

    /**
     * A boat or a vehicle the pointer may be on, `gap` plots from its hull or body (0 inside), its middle `middle` plots off, drawn at (sx, sy) on
     * the canvas: kept if it is within the reach and nearer than the one kept, the hull's gap first and the middle's after it.
     */
    private void nameable(Object call, double gap, double middle, double sx, double sy) {
        if (gap > hitTol) return;
        double score = gap + 1e-4 * middle;
        if (score >= labelScore) return;
        labelScore = score;
        labelCall = call;
        labelX = sx;
        labelY = sy;
    }

    /** How far a point is from a polygon's outline in plots: 0 inside it. */
    private static double polygonGap(double px, double py, double[] xs, double[] ys) {
        boolean inside = false;
        double best = Double.MAX_VALUE;
        for (int i = 0, j = xs.length - 1; i < xs.length; j = i++) {
            if ((ys[i] > py) != (ys[j] > py) && px < (xs[j] - xs[i]) * (py - ys[i]) / (ys[j] - ys[i]) + xs[i]) inside = !inside;
            best = Math.min(best, segmentGap(px, py, xs[j], ys[j], xs[i], ys[i]));
        }
        return inside ? 0 : best;
    }

    /** How far a point is from the segment (ax, ay) to (bx, by). */
    private static double segmentGap(double px, double py, double ax, double ay, double bx, double by) {
        double dx = bx - ax, dy = by - ay, len2 = dx * dx + dy * dy;
        double t = len2 > 0 ? Math.max(0, Math.min(1, ((px - ax) * dx + (py - ay) * dy) / len2)) : 0;
        return Math.hypot(px - (ax + t * dx), py - (ay + t * dy));
    }

    /**
     * The label of the boat or train under the pointer, in the world lines' style (the mono font at Palette.SIZE_BODY, white at WORLD_LINE_ALPHA, a
     * halo under it to read on the tiles): CallPartners.words() of its call, up and to the right of it by LABEL_OFF_PX and kept inside the view, drawn
     * again every frame the vehicle moves. Nothing where no boat or train was within HIT_PX of the pointer in this frame.
     */
    private void partnerLabel(GraphicsContext gc, MapFrame f) {
        Object call = labelCall;
        if (call == null) return;
        String words = call instanceof BoatSchedule.Call b ? callPartners.words(b) : callPartners.words((TrainSchedule.Call) call);
        if (words.isEmpty()) return;
        javafx.scene.text.Font font = Palette.Fonts.monoFont(Palette.SIZE_BODY);
        double w = widthOf(words, font, callWidths), h = Palette.SIZE_BODY, edge = 4;
        double x = labelX + LABEL_OFF_PX, y = labelY - LABEL_OFF_PX;
        if (x + w > f.width() - edge) x = labelX - LABEL_OFF_PX - w;
        x = Math.max(edge, x);
        if (y - h < edge) y = labelY + LABEL_OFF_PX + h;
        double width = gc.getLineWidth();
        javafx.scene.shape.StrokeLineJoin join = gc.getLineJoin();
        gc.setFont(font);
        gc.setLineJoin(javafx.scene.shape.StrokeLineJoin.ROUND);
        gc.setLineWidth(HALO_PX);
        gc.setStroke(colour(NationsMap.DOT_EDGE_ARGB, HALO_ALPHA));
        gc.strokeText(words, x, y);
        gc.setFill(Color.rgb(255, 255, 255, WORLD_LINE_ALPHA));
        gc.fillText(words, x, y);
        gc.setLineJoin(join);
        gc.setLineWidth(width);
    }

    /* ----- the trucks (0.8.8, batch FR5; spec-freight 4.7, D21; whole trips since FR9) ----- */

    /** A district's trucks' schedule, with the trips it was made on: made again when its district's trips are another list. */
    private record DistrictTrucks(List<TruckSchedule.Route> trips, TruckSchedule schedule) { }

    /** The districts' schedules by CityMap.DistrictTrips.key(): thrown out with the shares when the month, the game month or the trips turn. */
    private final Map<Long, DistrictTrucks> districtTrucks = new HashMap<>();

    /** The boat-month and the game month the schedules were made on, and the trips (CityMap.tripsDrawn()) they were made against. */
    private int truckMonth = Integer.MIN_VALUE, truckGameMonth = Integer.MIN_VALUE;
    private List<CityMap.DistrictTrips> truckTrips;

    /** What one building of each type carries in the month billed and the city's truck tonnes by load (TruckSchedule.perBuilding(), Freight.truckedIn() and the others): what a district's share is made of, kept with the schedules. */
    private double[][] truckPerBuilding;
    private double[] truckCityTonnes;
    /** ...and each district with trips' catchment's shares of them by CityMap.DistrictTrips.key() (TruckSchedule.sharesByTrips()): its own works' tonnes and those of the districts about it that have no trips. */
    private Map<Long, double[]> truckShares = new HashMap<>();

    /** Loads each truck drawn this frame stands for (the legend's N), or 0 when none is drawn: the largest of the districts' drawn, which is the city's N. */
    private int trucksStand;

    /**
     * The trucks over the tiles, at the near view alone and while the setting
     * is on (TruckSchedule.drawnAt()): each district's trips (CityMap.tripsDrawn(),
     * a truck's whole way from the world line to a works' gate and back, FR9)
     * with the month's schedule on them, taking its catchment's part of the
     * city's loads by the works' tonnes (TruckSchedule.sharesByTrips()). Each truck
     * is one body of TruckShapes in its colour; while any trip crosses the
     * view the frame goes on, as the trains'. Each schedule is made once a
     * month and kept.
     */
    private void trucks(GraphicsContext gc, MapFrame f, int level) {
        if (shownMap == null || !TruckSchedule.drawnAt(level, ui.prefs.isTrucksOnMap())) return;
        double clock = boatClock();
        int m = (int) Math.floor(clock);
        double t = clock - m;
        Game g = ui.game;
        List<CityMap.DistrictTrips> trips = shownMap.tripsDrawn();
        if (truckMonth != m || truckGameMonth != g.getMonth() || truckTrips != trips) {
            districtTrucks.clear();
            var freight = g.getSectors().freight();
            truckPerBuilding = TruckSchedule.perBuilding(s -> TruckSchedule.truckedBy(freight, s), shownMap.types(), shownMap.totals());
            truckCityTonnes = new double[] { freight.truckedIn(), freight.truckedOut(), freight.truckedHome() };
            truckShares = TruckSchedule.sharesByTrips(trips, shownMap::district, truckPerBuilding, truckCityTonnes);
            truckMonth = m;
            truckGameMonth = g.getMonth();
            truckTrips = trips;
        }
        // A truck's length past the view's edge, as it is drawn (TruckShapes.MIN_PX), so none pops in at the edge.
        double margin = Math.max(TruckShapes.LENGTH, TruckShapes.MIN_PX / f.scale());
        long x0 = (long) Math.floor(f.plotX(0) - margin), y0 = (long) Math.floor(f.plotY(0) - margin);
        long x1 = (long) Math.ceil(f.plotX(f.width()) + margin), y1 = (long) Math.ceil(f.plotY(f.height()) + margin);
        int stands = 0;
        for (CityMap.DistrictTrips dt : trips) {
            DistrictTrucks kept = districtTrucks.get(dt.key());
            if (kept == null || kept.trips() != dt.trips()) {
                double[] shares = truckShares.getOrDefault(dt.key(), new double[TruckSchedule.Load.values().length]);
                kept = new DistrictTrucks(dt.trips(), TruckSchedule.of(m, g.getSectors().freight(), dt.trips(), shares, dt.key()));
                districtTrucks.put(dt.key(), kept);
            }
            stands = Math.max(stands, fillTrucks(gc, f, kept.schedule(), x0, y0, x1, y1, t));
        }
        trucksStand = stands;
        if (trucksStand > 0) {
            drawnClock = clock;
            boatsLive = true;
        }
    }

    /** One schedule's trucks in the box filled in their colours, or nothing when it has none or no route of it crosses the view; the loads a truck of it stands for, or 0 when none was drawn. */
    private int fillTrucks(GraphicsContext gc, MapFrame f, TruckSchedule schedule, long x0, long y0, long x1, long y1, double t) {
        if (schedule.callCount() == 0 || !schedule.crosses(x0, y0, x1, y1)) return 0;
        for (TruckSchedule.Truck tk : schedule.frame(x0, y0, x1, y1, t)) {
            fillShape(gc, f, TruckShapes.body(tk, f.scale()), colour(TruckShapes.colour(tk), tk.alpha()));
        }
        return Math.max(1, schedule.stands());
    }

    /** A shape in plots filled on the screen. */
    private static void fillShape(GraphicsContext gc, MapFrame f, double[][] pts, Color c) {
        gc.setFill(c);
        gc.fillPolygon(screenXs(f, pts[0]), screenYs(f, pts[1]), pts[0].length);
    }

    private static double[] screenXs(MapFrame f, double[] xs) {
        double[] out = new double[xs.length];
        for (int i = 0; i < xs.length; i++) out[i] = f.screenX(xs[i]);
        return out;
    }

    private static double[] screenYs(MapFrame f, double[] ys) {
        double[] out = new double[ys.length];
        for (int i = 0; i < ys.length; i++) out[i] = f.screenY(ys[i]);
        return out;
    }

    /** A colour from the model's 0xAARRGGBB at an opacity. */
    static Color colour(int argb, double alpha) {
        return Color.rgb((argb >> 16) & 255, (argb >> 8) & 255, argb & 255, Math.max(0, Math.min(1, alpha)));
    }

    /** The sea routes found on WORKER (CityMap.routesJob()), kept on the FX thread when they are still the city's, and the view drawn again. */
    private void askRoutes() {
        if (routesAsked != null || shownMap == null) return;
        CityMap.RoutesJob j = shownMap.routesJob();
        if (j == null) {
            // The berths are the ones the routes were found for (only a tank farm moved the shore): they stand, and the view is drawn with them.
            if (shownMap.seaRoutesIfFound() != null) requestDraw();
            return;
        }
        routesAsked = j;
        final CityMap map = shownMap;
        WORKER.submit(() -> {
            try {
                j.run();
            } catch (RuntimeException e) {
                System.out.println("The sea routes could not be found: " + e);
            }
            Platform.runLater(() -> {
                if (routesAsked == j) routesAsked = null;
                if (shownMap == map) map.adoptRoutes(j);
                requestDraw();
            });
        });
    }

    private void drawTiles(GraphicsContext gc, MapFrame f, int level) {
        int px = MapFrame.tilePx(level, f.scale());
        Pictures here = picturesFor(level, px);
        // The next coarser picture first while a tile waits for its own (spec-land 2.6).
        List<Pictures> standIns = new ArrayList<>();
        for (Pictures p : List.of(l2, l1, l0small, l0big)) if (p != here) standIns.add(p);
        if (level == MapFrame.L0 && px >= MapFrame.BIG_TILE_PX) {
            standIns.remove(l0small);
            standIns.add(0, l0small);
        }
        for (long ty = f.tileY0(); ty <= f.tileY1(); ty++) {
            for (long tx = f.tileX0(); tx <= f.tileX1(); tx++) {
                long key = MapTiles.key(tx, ty);
                Img img = here.get(key);
                if (img == null) {
                    for (Pictures p : standIns) {
                        img = p.get(key);
                        if (img != null) break;
                    }
                }
                if (img == null || img.image == null) continue;
                double x0 = Math.floor(f.screenX(tx * World.TILE)), y0 = Math.floor(f.screenY(ty * World.TILE));
                double x1 = Math.floor(f.screenX((tx + 1) * World.TILE)), y1 = Math.floor(f.screenY((ty + 1) * World.TILE));
                gc.setImageSmoothing(x1 - x0 < img.image.getWidth());
                gc.drawImage(img.image, x0, y0, x1 - x0, y1 - y0);
            }
        }
        gc.setImageSmoothing(true);
    }

    private void drawNodes(GraphicsContext gc, MapFrame f) {
        long plots = f.nodePlots(), span = f.nodeSpan();
        gc.setImageSmoothing(false);
        for (long ny = f.nodeY0(); ny <= f.nodeY1(); ny++) {
            for (long nx = f.nodeX0(); nx <= f.nodeX1(); nx++) {
                Img img = nodes.get(nodeKey(plots, nx, ny));
                if (img == null || img.image == null) continue;
                double x0 = Math.floor(f.screenX(nx * span)), y0 = Math.floor(f.screenY(ny * span));
                double x1 = Math.floor(f.screenX((nx + 1) * span)), y1 = Math.floor(f.screenY((ny + 1) * span));
                gc.drawImage(img.image, x0, y0, x1 - x0, y1 - y0);
            }
        }
        gc.setImageSmoothing(true);
    }

    /** The offers' pink: the mockup's band edge (rgba(246, 166, 201)). */
    static final String OFFER_EDGE = "#f6a6c9";

    /** The block lines' white, its alpha: 0.08 (0.7.69, star) - faint, so the ground under them reads first; at 0.08 a line shows on the dimmed world and on the city's own ground alike (the M5 renders). */
    static final double BLOCK_LINE_ALPHA = 0.08;

    /** The city's edge's white, its alpha: 0.55, as since 0.7.61 - the far nodes' too (MapTiles.EDGE_ALPHA, 0.7.128). */
    static final double EDGE_ALPHA = MapTiles.EDGE_ALPHA;

    /** The world line's opacity (spec-freight 4.1: "faded, to the edge of the view"): the model's dial, LandMap.WORLD_ALPHA, so the line and its legend swatch are one. */
    static final double WORLD_LINE_ALPHA = LandMap.WORLD_ALPHA;

    /**
     * Over the ground (spec-grid 2.4, since 0.7.69): the city's block lines,
     * faint, where a block is at least MapFrame.BLOCK_LINES_FROM px; the
     * offers as hatched shapes - each its free ground only, the city's
     * own ground in its rectangle left clear (LandMap.ownedIn()) - edged
     * along that ground's own outline (LandMap.freeOutline(), BL1: the edge
     * the rectangle's border clipped to it was before, with none against the
     * city) in pink on whole pixels, dashed, the office's side bright, the
     * others faint, the one under the pointer or a hovered row lit, the
     * picked one solid and two px; the picked blocks (BL1) as one shape, tinted
     * and edged the same, and the blocks a box being drawn would take; the
     * city's edge in white, crisp and stepped, on the pixels just
     * inside it (MapFrame.runOnScreen()); the centre's box dashed, the
     * deposits at L1 and L2 (spec-land 2.6; at L0 the tiles draw the sites,
     * and past L2 a dot a field would bury the city); each offer numbered by
     * its place on its free ground (LandMap.labelBlock()), or its whole box
     * where only that holds a number (MapFrame.labelFits()), over the dots;
     * and the scale bar.
     * Every line lies on whole pixels (MapFrame.onScreen()).
     */
    private void overlays(GraphicsContext gc, MapFrame f) {
        Game g = ui.game;
        CityLand land = g.getCityLand();
        LandMarket market = g.getLandManager().getMarket();
        shapes(land, market);
        zoneTints(gc, f, g);
        islandHatch(gc, f, g, land);
        if (landTools) {
            blockLines(gc, f, market.getLevel());
            hoveredBlockOutline(gc, f, land, market.getLevel());
            pickedGround(gc, f);
            boxPreview(gc, f);
        }
        // The city's edge: its runs as one shape, so no pixel is drawn twice where they meet (0.7.69; LandMap.outline()). At the
        // far nodes they draw it themselves since 0.7.128, a pixel wide at every scale (MapTiles.nodePixels()), where a run under
        // a pixel long would drop here.
        if (f.level() != MapFrame.FAR) {
            gc.beginPath();
            for (int i = 0; i < edge[0].length; i++) {
                double[] r = f.runOnScreen(edge[0][i], edge[1][i], edge[2][i], edge[3][i]);
                if (r != null) gc.rect(r[0], r[1], r[2], r[3]);
            }
            gc.setFill(Color.rgb(255, 255, 255, EDGE_ALPHA));
            gc.fill();
        }
        // The ground just bought, outlined while its receipt stands (BL1): the picked ground's own edge, now the city's.
        if (landTools && receiptShown && bought != null && bought.edge() != null) {
            edgeRuns(gc, f, bought.edge(), 2, false, Color.web(OFFER_EDGE, 0.95));
        }
        double[] c = LandMap.centre(land);
        double[] cb = f.onScreen(c[0], c[1], c[2], c[3]);
        if (cb != null) {
            gc.setStroke(Color.rgb(255, 255, 255, 0.3));
            gc.setLineWidth(1);
            gc.setLineDashes(3, 4);
            gc.strokeRect(cb[0] + 0.5, cb[1] + 0.5, cb[2] - cb[0] - 1, cb[3] - cb[1] - 1);
            gc.setLineDashes((double[]) null);
        }
        int level = f.level();
        // (LM1) The deposits, with the Resources layer on: the dots about the city at the middle views, an icon a deposit in view at FAR.
        if (ui.prefs.isResourcesOnMap()) {
            if (level == MapFrame.L1 || level == MapFrame.L2) deposits(gc, f, land, market);
            else if (level == MapFrame.FAR) depositIcons(gc, f, land, market);
        }
        if (landTools) drawPickTag(gc);
        else lastPickTagBox = null;
        scaleBar(gc, f);
    }

    /** The city's edge and each offer's own ground cut out of its rectangle (by offer id), for the land and listing below: found once each time either moves, not every frame... */
    private double[][] edge = new double[4][0];
    private final Map<Integer, List<double[]>> ownedIn = new HashMap<>();
    private long shapesFor = Long.MIN_VALUE;

    /** ...and the square each offer's number stands on, for those and the view's scale. */
    private final Map<Integer, double[]> labelAt = new HashMap<>();
    private long labelsFor = Long.MIN_VALUE;
    private double labelsAtScale = Double.NaN;

    /* ----- the zones by district (0.8.0, batch I14; spec-zoning 4: "the map tints a zone's districts") ----- */

    /** The zones' districts as last worked out (CityMap.zoneTint()), and what from: the map, its changes and the zones. */
    private List<CityMap.Tinted> tints = List.of();
    private CityMap tintsMap;
    private long tintsAt = -1;
    private String tintsKey = "";

    /** The city's zones over the ground, under the offers and the city's edge: each zone's districts in its sector's colour at LandMap.ZONE_ALPHA, the districts the map picks for it (CityMap's ZONES BY DISTRICT); nothing with no zone set. */
    private void zoneTints(GraphicsContext gc, MapFrame f, Game g) {
        List<CityMap.ZoneArea> zones = LandMap.zoneAreas(g.getLandManager());
        if (shownMap == null || zones.isEmpty()) return;
        String key = zones.toString();
        if (tintsMap != shownMap || tintsAt != shownMap.changes() || !key.equals(tintsKey)) {
            tints = shownMap.zoneTint(zones);
            tintsMap = shownMap;
            tintsAt = shownMap.changes();
            tintsKey = key;
        }
        for (CityMap.Tinted t : tints) {
            double[] box = f.onScreen(t.x0(), t.y0(), t.x0() + World.DISTRICT, t.y0() + World.DISTRICT);
            if (box == null || t.zone() >= zones.size()) continue;
            gc.setFill(colour(LandMap.zoneColour(zones.get(t.zone()).sector()), LandMap.ZONE_ALPHA));
            gc.fillRect(box[0], box[1], box[2] - box[0], box[3] - box[1]);
        }
    }

    /* ----- the ground no port links (ET5, slice D; the ET5 design, section 5) ----- */

    /** The runs of owned dry ground on landmasses no port links, as LandMap.unlinkedRuns() gave them, the chips beside them, and what they were worked out for: the linked set's version and the land's stamp. Fetched again only when either moves. */
    private List<long[]> islandRuns = List.of();
    private List<LandMap.Chip> islandChips = List.of();

    /**
     * The city's ground that no port links, hatched in amber over the ground (under the offers and the city's edge) and
     * named on a chip at the middle of each landmass: "Island 2 · 12.0 km² · not linked: needs a port here (home has one)".
     * Drawn from the model's runs (LandMap.unlinkedRuns(), plot-exact) and nothing with the city on one landmass: it returns
     * before it reads anything, and the map draws what it always drew.
     */
    private void islandHatch(GraphicsContext gc, MapFrame f, Game g, CityLand land) {
        Landmasses lms = g.getLandManager().getLandmasses();
        if (!lms.anyUnlinked()) {
            islandRuns = List.of();
            islandChips = List.of();
            return;
        }
        LandMap.Islands islands = islands(g, land);
        if (islands == null) return;
        islandRuns = islands.runs();
        islandChips = islands.chips();
        if (islandRuns.isEmpty()) return;
        double ax = Math.floorMod((long) Math.floor(f.screenX(0)), 8), ay = Math.floorMod((long) Math.floor(f.screenY(0)), 8);
        ImagePattern pattern = new ImagePattern(islandHatch.getImage(), ax, ay, 8, 8, false);
        gc.setFillRule(FillRule.NON_ZERO);
        gc.beginPath();
        boolean any = false;
        for (long[] r : islandRuns) {
            double[] box = f.onScreen(r[1], r[0], r[2], r[0] + 1);
            if (box == null) continue;
            gc.rect(box[0], box[1], box[2] - box[0], box[3] - box[1]);
            any = true;
        }
        if (any) {
            gc.setFill(Color.web(Palette.WARN, 0.12));
            gc.fill();
            gc.setFill(pattern);
            gc.fill();
        }
        islandChips(gc, f, g, lms);
    }

    /** Hatch geometry depends on owned ground and unlinked ids, not the month or a replay's replacement land object. */
    private LandMap.Islands islands(Game g, CityLand land) {
        Set<Integer> bad = Set.copyOf(g.getLandManager().getLandmasses().unlinkedIds());
        return islandRead.get(new IslandRead(g, land.key(), land.stamp(), bad), () -> {
            CityLand copy = land.copy();
            LandReads reader = landReads(land);
            return () -> reader.islands(copy, bad);
        });
    }

    /** The chip lines' widths kept by string, as nameW keeps the names' (the plate is IslandChip's). */
    private final Map<String, Double> chipWidths = widths();

    /**
     * Each such landmass's chip (LandmassView.chipLines()): two lines of amber mono caption on a dark rounded plate the width of
     * the longer, centred on the middle of its owned tiles, kept inside the view (MT1, BK1-L). WHY a plate and two lines: the
     * chip was one line of some 70 characters whose only ground was a 3 px dark stroke, drawn over the landmass's own amber
     * hatch and tint, so over busy ground it was hard to read.
     */
    private void islandChips(GraphicsContext gc, MapFrame f, Game g, Landmasses lms) {
        javafx.scene.text.Font font = Palette.Fonts.monoFont(Palette.SIZE_CAPTION);
        gc.setFont(font);
        gc.setTextAlign(TextAlignment.CENTER);
        gc.setTextBaseline(VPos.CENTER);
        gc.setLineWidth(1);
        for (LandMap.Chip chip : islandChips) {
            double x = f.screenX(chip.x()), y = f.screenY(chip.y());
            if (x < 0 || y < 0 || x > f.width() || y > f.height()) continue;
            IslandChip.draw(gc, font, LandmassView.chipLines(lms, chip, BuildAdvice.islandLink(g, chip.id())), x, y, f.width(), s -> widthOf(s, font, chipWidths));
        }
        gc.setTextAlign(TextAlignment.LEFT);
        gc.setTextBaseline(VPos.BASELINE);
        gc.setFont(Palette.Fonts.monoFont(Palette.SIZE_BODY));
    }

    /** The amber legend entry for that hatch (LandMap.unlinkedLegend()) while any landmass is unlinked, as the zones' entries are given: {css colour, words}. */
    private List<String[]> islandEntries() {
        Game g = ui.game;
        List<String[]> out = new ArrayList<>();
        if (g == null) return out;
        for (LandMap.Entry e : LandMap.unlinkedLegend(g.getLandManager().getLandmasses())) out.add(new String[] { css(e.colour()), e.words() });
        return out;
    }

    /** The zones' legend entries on the plane (0.8.0): each zone set, by its sector's label. */
    private List<String[]> zoneEntries() {
        Game g = ui.game;
        List<String[]> out = new ArrayList<>();
        if (g == null) return out;
        for (LandMap.Entry e : LandMap.zoneLegend(LandMap.zoneAreas(g.getLandManager()), k -> {
            Sector sec = g.getSectors().byKey(k);
            return sec == null ? k : sec.label();
        })) out.add(new String[] { css(e.colour()), e.words() });
        return out;
    }

    private void shapes(CityLand land, LandMarket market) {
        long key = land.stamp() * 31L + land.purchases().size() * 1_000_003L + market.getNextOfferId();
        if (key == shapesFor) return;
        shapesFor = key;
        edge = LandMap.outline(land);
        ownedIn.clear();
        freeCells.clear();
        freeEdge.clear();
        for (LandParcel p : market.getListing()) {
            List<double[]> own = LandMap.ownedIn(land, p);
            if (!own.isEmpty()) ownedIn.put(p.getId(), own);
            // The offer's free ground as cells and its edge as runs (BL1), with the holes: what the globe fills and edges through
            // the camera and the plane edges on whole pixels.
            freeCells.put(p.getId(), LandMap.freeCells(land, p));
            freeEdge.put(p.getId(), LandMap.freeOutline(land, p));
        }
    }

    /** Each offer's free ground as rectangles of plots (LandMap.freeCells()) and its edge as runs (LandMap.freeOutline()), by offer id, for the land and listing above: found with the holes, not every frame. */
    private final Map<Integer, List<double[]>> freeCells = new HashMap<>();
    private final Map<Integer, double[][]> freeEdge = new HashMap<>();

    /** The picked blocks' free ground as cells and its edge as runs (LandMap.freeCells(), freeOutline() of the blocks): worked out again only when the pick's blocks (the set picks.blocks() hands out is a new one at every change) or the land they lie on change. */
    private java.util.Set<Long> groundFor = java.util.Set.of();
    private long groundShapesFor = Long.MIN_VALUE;
    private List<double[]> groundCells = List.of();
    private double[][] groundEdge = new double[4][0];

    /** ...and the blocks a box being drawn would take: its cells and edge, for the box of plots, the pick and the land it was found for. */
    private String previewFor = "";
    private List<double[]> previewCells = List.of();
    private double[][] previewEdge = new double[4][0];

    /** The picked ground's shapes (both free blocks and any standing offer wholeOffers() absorbed), kept as one solid shape. */
    private void groundShapes(CityLand land) {
        Set<Long> all = pickedBlocks();
        if (all.equals(groundFor) && groundShapesFor == shapesFor) return;
        groundFor = Set.copyOf(all);
        groundShapesFor = shapesFor;
        if (all.isEmpty()) {
            groundCells = List.of();
            groundEdge = new double[4][0];
            return;
        }
        int level = picks.blocksLevel() >= 0 ? picks.blocksLevel() : ui.game.getLandManager().getMarket().getLevel();
        groundCells = LandMap.freeCells(land, all, level);
        groundEdge = LandMap.freeOutline(land, all, level);
    }

    /** (LND1-B) Hover outline on the plane: crisp white outline and faint tint around the pickable or picked block under the pointer. */
    private void hoveredBlockOutline(GraphicsContext gc, MapFrame f, CityLand land, int level) {
        if (hoveredBlock < 0 || boxing || !canPick()) return;
        hoverBlockShape(land, level);
        if (hoveredCells.isEmpty()) return;
        gc.beginPath();
        for (double[] c : hoveredCells) {
            double[] b = f.onScreen(c[0], c[1], c[2], c[3]);
            if (b != null) gc.rect(b[0], b[1], b[2] - b[0], b[3] - b[1]);
        }
        gc.setFill(Color.rgb(255, 255, 255, 0.12));
        gc.fill();
        edgeRuns(gc, f, hoveredEdge, 2, false, Color.rgb(255, 255, 255, 0.88));
    }

    /** (LND1-B) Hover outline on the globe, matching the plane's white square highlight. */
    private void hoveredBlockOnGlobe(GraphicsContext gc, CityLand land, int level) {
        if (hoveredBlock < 0 || boxing || !canPick()) return;
        hoverBlockShape(land, level);
        if (hoveredCells.isEmpty()) return;
        if (cellsPath(gc, hoveredCells)) {
            gc.setFill(Color.rgb(255, 255, 255, 0.12));
            gc.fill();
            runsOnGlobe(gc, hoveredEdge, 2, false, Color.rgb(255, 255, 255, 0.88));
        }
    }

    private void hoverBlockShape(CityLand land, int level) {
        if (hoveredShapeKey == hoveredBlock && hoveredShapesFor == shapesFor) return;
        hoveredShapeKey = hoveredBlock;
        hoveredShapesFor = shapesFor;
        Set<Long> one = Set.of(hoveredBlock);
        hoveredCells = LandMap.freeCells(land, one, level);
        hoveredEdge = LandMap.freeOutline(land, one, level);
    }

    /** (LND1-B) Dark rounded price-and-area tag centered on the picked solid shape, clamped clear of the panel and right sidebar. */
    private void drawPickTag(GraphicsContext gc) {
        lastPickTagBox = null;
        if (cinematic || !landTools || groundCells.isEmpty()) return;
        Game g = ui.game;
        if (g == null) return;
        boolean pricing = picks.pricing();
        List<Integer> ids = picks.live(g);
        if (!pricing && ids.isEmpty()) return;

        String line1, line2;
        if (pricing) {
            int n = Math.max(1, groundFor.size());
            line1 = "Pricing…";
            line2 = n == 1 ? "1 square" : n + " squares";
        } else {
            LandMap.Card c = LandMap.card(g, ids);
            if (c == null) return;
            line1 = ui.landScreen.inToggle(c.usd());
            line2 = LandScreen.pickTagWords(c);
        }

        // Compute both the weighted centre and screen bounding box of the picked cells.
        double wx = 0, wy = 0, wa = 0;
        double minSX = Double.MAX_VALUE, minSY = Double.MAX_VALUE, maxSX = -Double.MAX_VALUE, maxSY = -Double.MAX_VALUE;
        LandMap.ToScreen ts = toScreen();
        for (double[] cell : groundCells) {
            double area = Math.max(1.0, (cell[2] - cell[0]) * (cell[3] - cell[1]));
            wx += ((cell[0] + cell[2]) * 0.5) * area;
            wy += ((cell[1] + cell[3]) * 0.5) * area;
            wa += area;
            double[] sb = screenBox(cell);
            if (sb != null) {
                minSX = Math.min(minSX, sb[0]);
                minSY = Math.min(minSY, sb[1]);
                maxSX = Math.max(maxSX, sb[2]);
                maxSY = Math.max(maxSY, sb[3]);
            }
        }
        if (wa <= 0 || minSX > maxSX) return;
        double[] pt = ts.at(wx / wa, wy / wa);
        if (pt == null) return;

        javafx.scene.text.Font f1 = Palette.Fonts.monoStrongFont(12);
        javafx.scene.text.Font f2 = Palette.Fonts.sansFont(10.5);
        double w1 = widthOf(line1, f1, chipWidths);
        double w2 = widthOf(line2, f2, chipWidths);
        double padX = 11, padY = 6, gapY = 2;
        double tagW = Math.ceil(Math.max(w1, w2) + padX * 2);
        double tagH = 38;

        double minX = besideLeft + 12;
        double maxX = Math.max(minX, cardsWidth() - tagW - 12);
        double minY = 52;
        double maxY = Math.max(minY, canvas.getHeight() - tagH - 12);

        // Centre inside large patches; sit cleanly above (or below) compact patches so the pink shape stays fully visible.
        double shapeW = maxSX - minSX, shapeH = maxSY - minSY;
        double wantX = (minSX + maxSX) * 0.5 - tagW * 0.5;
        double wantY;
        if (shapeW >= tagW + 20 && shapeH >= tagH + 16) {
            wantX = pt[0] - tagW * 0.5;
            wantY = pt[1] - tagH * 0.5;
        } else if (minSY - tagH - 10 >= minY) {
            wantY = minSY - tagH - 10;
        } else {
            wantY = maxSY + 10;
        }
        double left = Math.rint(Math.max(minX, Math.min(wantX, maxX)));
        double top = Math.rint(Math.max(minY, Math.min(wantY, maxY)));
        lastPickTagBox = new double[] { left, top, tagW, tagH };

        gc.setFill(Color.rgb(11, 17, 24, 0.90));
        gc.fillRoundRect(left, top, tagW, tagH, 8, 8);
        gc.setStroke(Color.web(OFFER_EDGE, 0.95));
        gc.setLineWidth(1.5);
        gc.strokeRoundRect(left + 0.5, top + 0.5, tagW - 1, tagH - 1, 8, 8);

        gc.setTextAlign(TextAlignment.CENTER);
        gc.setTextBaseline(VPos.TOP);
        gc.setFont(f1);
        gc.setFill(Color.web(Palette.TEXT));
        gc.fillText(line1, left + tagW / 2, top + padY);
        gc.setFont(f2);
        gc.setFill(Color.web(Palette.TEXT_LABEL));
        gc.fillText(line2, left + tagW / 2, top + padY + 14 + gapY);
        gc.setTextAlign(TextAlignment.LEFT);
        gc.setTextBaseline(VPos.BASELINE);
    }

    /** Canvas coordinates {x, y, w, h} of the drawn pick price tag, or null when none is drawn (REV-LND1-B #22). */
    double[] pickTagBox() { return lastPickTagBox == null ? null : lastPickTagBox.clone(); }

    /**
     * The blocks the box being drawn would take, as cells and an edge (previewCells, previewEdge): worked out when the plots
     * it covers, the pick or the land change, not every frame. False when no box is being drawn, or it covers no plot.
     */
    private boolean previewShapes(CityLand land) {
        if (!boxing || moved < CLICK_SLOP || !canPick()) return false;
        long[] pb = boxPlots(pressX, pressY, boxX, boxY);
        if (pb == null) return false;
        double[] startPlot = plotXY(pressX, pressY);
        String key = pb[0] + "," + pb[1] + "," + pb[2] + "," + pb[3] + "|" + System.identityHashCode(picks.blocks()) + "|" + shapesFor;
        if (key.equals(previewFor)) return !previewCells.isEmpty();
        previewFor = key;
        List<Long> took = connectedBoxBlocks(ui.game, pb, startPlot);
        if (took.isEmpty()) {
            previewCells = List.of();
            previewEdge = new double[4][0];
            return false;
        }
        java.util.Set<Long> set = new java.util.LinkedHashSet<>(took);
        int level = ui.game.getLandManager().getMarket().getLevel();
        previewCells = LandMap.freeCells(land, set, level);
        previewEdge = LandMap.freeOutline(land, set, level);
        return true;
    }

    /** A run's dashes: 5 px on and 4 off, as the offers' edge has been drawn since 0.7.61. */
    private static final double DASH_ON = 5, DASH_PERIOD = 9;

    /**
     * Runs of an outline on whole pixels as one shape (BL1), `width` px deep inside the ground they bound - one the city's
     * edge's, two the picked ground's - solid or dashed (DASH_ON on and the rest off, from each run's own start so the dashes
     * stand still as the view pans), filled in one colour, so no pixel is drawn twice where runs meet.
     */
    private static void edgeRuns(GraphicsContext gc, MapFrame f, double[][] runs, int width, boolean dashed, Color colour) {
        gc.beginPath();
        for (int i = 0; i < runs[0].length; i++) runRects(gc, f, runs[0][i], runs[1][i], runs[2][i], runs[3][i], width, dashed);
        gc.setFill(colour);
        gc.fill();
    }

    /** One run of an outline added to the path as its pixels' boxes (MapFrame.runOnScreen()), `width` deep inside the ground it bounds and cut into dashes when asked. */
    private static void runRects(GraphicsContext gc, MapFrame f, double x0, double y0, double x1, double y1, int width, boolean dashed) {
        double[] r = f.runOnScreen(x0, y0, x1, y1);
        if (r == null) return;
        boolean flat = y0 == y1;
        double bx = r[0], by = r[1], bw = r[2], bh = r[3];
        // The ground lies on the run's right as it runs: south of a run east and west of one south (the run's pixel is the first
        // inside it, the second beyond that), north of one west and east of one north.
        if (width > 1) {
            if (flat) {
                if (x1 < x0) by -= width - 1;
                bh = width;
            } else {
                if (y1 > y0) bx -= width - 1;
                bw = width;
            }
        }
        if (!dashed) {
            gc.rect(bx, by, bw, bh);
            return;
        }
        double from = flat ? bx : by, to = from + (flat ? bw : bh);
        double origin = flat ? f.pixelX(Math.min(x0, x1)) : f.pixelY(Math.min(y0, y1));
        for (double s = origin + Math.floor((from - origin) / DASH_PERIOD) * DASH_PERIOD; s < to; s += DASH_PERIOD) {
            double a = Math.max(s, from), b = Math.min(s + DASH_ON, to);
            if (b <= a) continue;
            if (flat) gc.rect(a, by, b - a, bh);
            else gc.rect(bx, a, bw, b - a);
        }
    }

    /** The picked blocks (BL1): their free ground tinted as a picked offer's is and its edge solid in the offers' pink, two px deep, as one shape - the city's ground inside a block it owns part of left clear. No hatch at any scale, so the far views draw it as they draw it near. */
    private void pickedGround(GraphicsContext gc, MapFrame f) {
        CityLand land = ui.game.getCityLand();
        groundShapes(land);
        if (groundCells.isEmpty()) return;
        gc.beginPath();
        for (double[] c : groundCells) {
            double[] b = f.onScreen(c[0], c[1], c[2], c[3]);
            if (b != null) gc.rect(b[0], b[1], b[2] - b[0], b[3] - b[1]);
        }
        gc.setFill(Color.web(Palette.BUILDING, PICKED_ALPHA));
        gc.fill();
        edgeRuns(gc, f, groundEdge, 2, false, Color.web(OFFER_EDGE, 0.95));
    }

    /** The tint of a picked offer's ground and of picked blocks: the building pink at 0.22 (the picked offer's since 0.7.137). */
    static final double PICKED_ALPHA = 0.22;

    /** The blocks a box being drawn would take, tinted under it and edged a pixel wide (BL1), so the snap to the block grid is seen before the release. */
    private void boxPreview(GraphicsContext gc, MapFrame f) {
        if (!previewShapes(ui.game.getCityLand())) return;
        gc.beginPath();
        for (double[] c : previewCells) {
            double[] b = f.onScreen(c[0], c[1], c[2], c[3]);
            if (b != null) gc.rect(b[0], b[1], b[2] - b[0], b[3] - b[1]);
        }
        gc.setFill(Color.web(Palette.BUILDING, PICKED_ALPHA));
        gc.fill();
        edgeRuns(gc, f, previewEdge, 1, false, Color.web(OFFER_EDGE, 0.8));
    }

    /** The city's block lines in view, one shape: a pixel wide, faint, none where a block is under MapFrame.BLOCK_LINES_FROM px. */
    private void blockLines(GraphicsContext gc, MapFrame f, int level) {
        if (level < LandGrid.MIN_LEVEL) return;
        double[] xs = f.blockLines(level, true), ys = f.blockLines(level, false);
        if (xs.length == 0 && ys.length == 0) return;
        gc.beginPath();
        for (double x : xs) gc.rect(x, 0, 1, f.height());
        for (double y : ys) gc.rect(0, y, f.width(), 1);
        gc.setFill(Color.rgb(255, 255, 255, BLOCK_LINE_ALPHA));
        gc.fill();
    }

    /** Each offer's place, 1 to 6, at the middle of its free ground on screen - its whole box, or its freest square where it takes in the city's own (LandMap.labelBlock()) - or of its whole box where that square is too small to hold it and the box is not (MapFrame.labelFits()): white on a dark halo, the office's side's bright. */
    private void placeLabels(GraphicsContext gc, MapFrame f, CityLand land, List<LandParcel> listing) {
        if (labelsFor != shapesFor || labelsAtScale != f.scale()) {
            labelsFor = shapesFor;
            labelsAtScale = f.scale();
            labelAt.clear();
            for (LandParcel p : listing) labelAt.put(p.getId(), LandMap.labelBlock(land, p, MapFrame.PLACE_LABEL_FROM / f.scale()));
        }
        gc.setFont(Palette.Fonts.monoFont(Palette.SIZE_BODY));
        gc.setTextAlign(TextAlignment.CENTER);
        gc.setTextBaseline(VPos.CENTER);
        gc.setLineWidth(3);
        for (LandParcel p : listing) {
            double[] at = labelAt.get(p.getId());
            double[] b = at == null ? null : f.onScreen(at[0], at[1], at[2], at[3]);
            if (!MapFrame.labelFits(b)) b = f.onScreen(p.getX0(), p.getY0(), p.getX1(), p.getY1());
            if (!MapFrame.labelFits(b)) continue;
            String words = LandMap.placeLabel(p);
            double x = Math.rint((b[0] + b[2]) / 2), y = Math.rint((b[1] + b[3]) / 2);
            gc.setStroke(Color.rgb(11, 17, 24, 0.85));
            gc.strokeText(words, x, y);
            gc.setFill(Color.rgb(255, 255, 255, p.getSide() == side ? 0.95 : 0.6));
            gc.fillText(words, x, y);
            newTag(gc, p, x, y, b[3] - b[1]);
        }
        gc.setTextAlign(TextAlignment.LEFT);
        gc.setTextBaseline(VPos.BASELINE);
    }

    /** The words under an offer's number on the expanded map while it is NEW (0.7.137, board 6): the office's tag (LandScreen.isNew()), in the building pink. */
    static final String NEW_TAG = "NEW";

    /** ...under the number at (x, y), where the offer's box on the screen is at least two numbers tall (MapFrame.PLACE_LABEL_FROM each). */
    private void newTag(GraphicsContext gc, LandParcel p, double x, double y, double boxH) {
        if (!expanded || boxH < 2 * MapFrame.PLACE_LABEL_FROM || !ui.landScreen.isNew(p)) return;
        double below = Math.rint(y + MapFrame.PLACE_LABEL_FROM);
        gc.setFont(Palette.Fonts.monoFont(Palette.SIZE_CAPTION));
        gc.setStroke(Color.rgb(11, 17, 24, 0.85));
        gc.strokeText(NEW_TAG, x, below);
        gc.setFill(Color.web(Palette.BUILDING));
        gc.fillText(NEW_TAG, x, below);
        gc.setFont(Palette.Fonts.monoFont(Palette.SIZE_BODY));
    }

    /** The dots' deposits found, if they are not in hand, or asked for (DepositMarks.Near): whether those in hand are this city's as it stands. */
    private boolean dotsFound(CityLand land, LandMarket market) {
        long key = landKey(land, market);
        if (nearFields.holds(land, key)) return true;
        double r = LandMap.offersReach(land, market) + 1;
        double ox = land.siteX() + 0.5, oy = land.siteY() + 0.5;
        double cells = Math.pow(Math.ceil(2 * r / World.CELL) + 1, 2);
        if (cells > FIELD_CELLS_MOST) nearFields.none(land, key);
        else nearFields.find(land, key, ox - r, oy - r, ox + r, oy + r, FIELDS_MOST, this::readAway);
        return nearFields.holds(land, key);
    }

    /** The fields in and about the city's land and offers, each a dot in its resource's colour, sized by its sites - the far views' deposits (spec-land 2.6). */
    private void deposits(GraphicsContext gc, MapFrame f, CityLand land, LandMarket market) {
        dotsFound(land, market);
        for (Deposit d : nearFields.found()) {
            double x = f.screenX(d.x() + 0.5), y = f.screenY(d.y() + 0.5);
            if (x < -10 || y < -10 || x > f.width() + 10 || y > f.height() + 10) continue;
            double r = Math.max(2.5, Math.min(6, 1.2 * Math.sqrt(d.sites())));
            gc.setFill(colour(0xff000000 | d.kind().colour()));
            gc.fillOval(x - r, y - r, 2 * r, 2 * r);
            gc.setStroke(Color.rgb(11, 17, 24, 0.85));
            gc.setLineWidth(1);
            gc.strokeOval(x - r, y - r, 2 * r, 2 * r);
        }
    }

    /** The world's part of a search for deposits (DepositMarks.Away) read on WORKER, then kept on the FX thread and the view drawn again (MWT1): the drawing waits for no disk. */
    private void readAway(Runnable world, Runnable back) {
        WORKER.submit(() -> {
            try {
                world.run();
            } catch (RuntimeException | Error e) {        // an Error too: the cells are in hand, or given up
                System.out.println("The deposits could not be read: " + e);
            }
            Platform.runLater(() -> {
                back.run();
                requestDraw();
            });
        });
    }

    /** What the land's deposits are found again by (deposits(), depositIcons()): its purchases, its stamp and the next offer's number - any of which moving makes the fields in and about it a new list. */
    private static long landKey(CityLand land, LandMarket market) {
        return land.purchases().size() * 31L + land.stamp() + market.getNextOfferId();
    }

    /** An icon's edge, the dots' dark (11, 17, 24) at 0.85, and the mark written dark on a light colour: the same, whole. */
    private static final Color ICON_EDGE = Color.rgb(11, 17, 24, 0.85), ICON_DARK_INK = Color.rgb(11, 17, 24);

    /**
     * (LM1) The far view's deposits: an icon DepositMarks.ICON_PX across at each deposit in view's centre plot, in its resource's colour, edged dark like the
     * dots, with its mark in the caption font - dark on a light colour, white on a dark one (DepositMarks.darkInk()). The deposits are found for a
     * box twice the view's (farFields), the world read for it on WORKER (readAway(): the last found are drawn until it is), and thinned to one an ICON_PX square, the one with the most sites, here every frame; none past
     * DepositMarks.ICON_CELLS_MOST cells across.
     */
    private void depositIcons(GraphicsContext gc, MapFrame f, CityLand land, LandMarket market) {
        List<Deposit> shown = DepositMarks.thin(farFields.forView(land, landKey(land, market), f, this::readAway), f);
        if (shown.isEmpty()) return;
        double r = DepositMarks.ICON_PX / 2.0;
        gc.setFont(Palette.Fonts.monoFont(Palette.SIZE_CAPTION));
        gc.setTextAlign(TextAlignment.CENTER);
        gc.setTextBaseline(VPos.CENTER);
        gc.setLineWidth(1);
        for (Deposit d : shown) {
            Resource kind = d.kind();
            double x = f.screenX(d.x() + 0.5), y = f.screenY(d.y() + 0.5);
            gc.setFill(colour(0xff000000 | kind.colour()));
            gc.fillOval(x - r, y - r, 2 * r, 2 * r);
            gc.setStroke(ICON_EDGE);
            gc.strokeOval(x - r, y - r, 2 * r, 2 * r);
            gc.setFill(DepositMarks.darkInk(kind) ? ICON_DARK_INK : Color.WHITE);
            gc.fillText(DepositMarks.mark(kind), x, y);
        }
        gc.setFont(Palette.Fonts.monoFont(Palette.SIZE_BODY));
        gc.setTextAlign(TextAlignment.LEFT);
        gc.setTextBaseline(VPos.BASELINE);
    }

    /** The scale bar at the bottom left: the longest of 1, 2 or 5 times a power of ten metres in MapFrame.SCALE_BAR_PX, its length in words. */
    private void scaleBar(GraphicsContext gc, MapFrame f) {
        if (cinematic && expanded) return;      // (TR1) not drawn in a replay's cinematic mode
        double[] bar = f.scaleBar(MapFrame.SCALE_BAR_PX);
        scaleBar(gc, f.height(), bar[1], MapFrame.scaleWords(bar[0]));
    }

    /** ...drawn: `px` long at the bottom left of a view `h` high, and its words. */
    private static void scaleBar(GraphicsContext gc, double h, double px, String words) {
        double x = Palette.GAP + 2, y = h - Palette.GAP - 4;
        gc.setStroke(Color.rgb(11, 17, 24, 0.8));
        gc.setLineWidth(4);
        gc.strokeLine(x, y, x + px, y);
        gc.setStroke(Color.rgb(255, 255, 255, 0.9));
        gc.setLineWidth(1.5);
        gc.strokeLine(x, y, x + px, y);
        gc.strokeLine(x, y - 4, x, y + 1);
        gc.strokeLine(x + px, y - 4, x + px, y + 1);
        gc.setFont(Palette.Fonts.monoFont(Palette.SIZE_LABEL));
        gc.setLineWidth(3);
        gc.setStroke(Color.rgb(11, 17, 24, 0.85));
        gc.strokeText(words, x + px + 6, y + 4);
        gc.setFill(Color.rgb(255, 255, 255, 0.95));
        gc.fillText(words, x + px + 6, y + 4);
    }

    /** A colour from the model's 0xAARRGGBB. */
    static Color colour(int argb) {
        return Color.rgb((argb >> 16) & 255, (argb >> 8) & 255, argb & 255, ((argb >>> 24) & 255) / 255.0);
    }

    /** ...as CSS. */
    static String css(int argb) {
        return String.format("#%06x", argb & 0xffffff);
    }

    /** The offers' hatch: white diagonals at 34%, eight pixels apart (the mockup's). */
    private static ImagePattern hatchPattern() {
        WritableImage img = new WritableImage(8, 8);
        int line = 0x57ffffff;
        for (int i = 0; i < 8; i++) {
            img.getPixelWriter().setArgb(i, 7 - i, line);
            if (i < 7) img.getPixelWriter().setArgb(i + 1, 7 - i, 0x2bffffff);
        }
        return new ImagePattern(img, 0, 0, 8, 8, false);
    }

    /** The hatch over the ground no port links (ET5): the offers' diagonals drawn in the warning amber (Palette.WARN, #e3b341) at the same weights. */
    private static ImagePattern islandHatchPattern() {
        WritableImage img = new WritableImage(8, 8);
        int line = 0xa0e3b341, shoulder = 0x50e3b341;
        for (int i = 0; i < 8; i++) {
            img.getPixelWriter().setArgb(i, 7 - i, line);
            if (i < 7) img.getPixelWriter().setArgb(i + 1, 7 - i, shoulder);
        }
        return new ImagePattern(img, 0, 0, 8, 8, false);
    }

    /* =====================================================================
       THE GLOBE (0.7.135, batch E9; docs/studies/spec-globe.md 3)
       ===================================================================== */

    /** The ground's colours on the globe, by code - a class and its relief (ET1 slice D): the world off the city's land dimmed, as the far nodes dim it (GlobePicture.colours()). */
    private static final int[] DIMMED = GlobePicture.colours(true);

    /** A GROUND-tier piece past the plane, in pixels a side: 128, a far node's (MapFrame.NODE_PX) - 9 to 50 ms on the worker from 0.48 to 7.3 km a pixel (E9's probe on the full file). */
    static final int PIECE_PX = MapFrame.NODE_PX;

    /** The city's ring on the globe, its radius in pixels: 6, the founding globe's site mark's arms (FoundingScreen, 6 px each way). */
    static final double RING_PX = 6;

    /** The screen is sampled every this many pixels for the part of it the plane draws (globeNodes()): 16, an eighth of a node - the part's edge found to 16 px, and padded by as much. */
    static final int NODE_SAMPLE_PX = 16;

    /** The globe drawn while it was half its resolution (the view on the move). */
    private boolean globeHalf;

    /** Whether the expanded map draws the globe: on an Earth world, wider than the handoff - or, since MS1, closer than it with the view's centre past the city's reach, where the plane is not drawn (GlobeFrame.tier()). */
    private boolean onGlobe() { return expanded && globe != null && globe.tier() != GlobeFrame.PLANE; }

    /** ...or lays its picture over the plane's in the crossfade's notch (GlobeFrame.crossfade(), the view's: whole where there is no plane under it). */
    private boolean globeShown() { return onGlobe() || (expanded && globe != null && globe.crossfade() > 0); }

    /** A new city, or another world: no globe until the map is over the window on Earth again - and no chart nodes (MS3): those in flight come back to another generation and are dropped. */
    private void resetGlobe() {
        resetGlobePicture();
        globe = null;
        globeKey = null;
        globeData = null;
        pictureAsked = false;
        openedKm = 0;
        reachFor = Long.MIN_VALUE;
        charts.clear();
        chartsAsked.clear();
        chartsWanted = null;
        chartGen++;
        marksView = null;
        marks = List.of();
    }

    /** What the globe drew from and drew: another map, or another view of the world. */
    private void resetGlobePicture() {
        globeImg = null;
        globeDrawn = null;
        globeMode = -1;
        globeHalf = false;
        patch = null;
        pieceCls = null;
        pieceView = null;
        pieceGen++;
        carryPx = null;
        carryView = null;
        globeNodesFor = null;
        chartNodesFor = null;
    }

    /** The planet's picture is asked for this many notches of the wheel before the plane hands over to the globe: 4, about two and a half times closer in than the handoff. */
    static final int PICTURE_NOTCHES = 4;

    /** The plane's scale, km a pixel, from which the picture is asked for: PICTURE_NOTCHES notches under GlobeFrame.HANDOFF_KM. */
    static final double PICTURE_KM = GlobeFrame.HANDOFF_KM / Math.pow(GlobeFrame.ZOOM_STEP, PICTURE_NOTCHES);

    /**
     * The planet's picture asked for, once a globe, when the view comes near needing it (MWT1): on the globe, or within PICTURE_NOTCHES
     * notches of it and further out than the map opened. WHY NOT AS THE CITY OPENS, as globeUp() did: the map is the main view (UX2), so
     * every city opened with the whole planet being read on every core for a picture most sessions never look at, and the clock running
     * over it - and a city that has grown large opens within the notches. A view that gets to the globe before the picture is made draws
     * DRAWING_EARTH, as it always did.
     */
    private void pictureUp() {
        if (pictureAsked || globe == null || globeData == null || !expanded) return;
        if (globe.tier() == GlobeFrame.PLANE && globe.kmPx() < Math.max(PICTURE_KM, openedKm * ZOOMED_OUT)) return;
        pictureAsked = true;
        GlobePicture.prepare(globeData, () -> Platform.runLater(() -> {
            inputs++;
            requestDraw();
        }));
    }

    /** How much over the scale the map opened at is zoomed out (pictureUp()): 1.01, a rounding's worth and under the least notch. */
    private static final double ZOOMED_OUT = 1.01;

    /** Km a pixel where the plane's view was last opened (globeOpens()). */
    private double openedKm;

    /** The globe's view the plane's, as the map opens; where the player has not zoomed out from, the planet's picture is not asked for (pictureUp()). */
    private void globeOpens() {
        globe.fromPlane(big.centreX(), big.centreY(), big.scale());
        openedKm = globe.kmPx();
    }

    /** Whether this globe's picture has been asked for (pictureUp()). */
    private boolean pictureAsked;

    /** The globe made for the city's world while the map is over the window on Earth (none on a generated world), and its reach found again when the land or the offers move. */
    private void globeUp(CityLand land, LandMarket market, long landKey) {
        GlobePicture.inPlay();
        World.Key key = land.key();
        if (!key.earth()) {
            if (globe != null) resetGlobe();
            return;
        }
        if (!expanded || big == null) return;
        if (globe == null || !key.equals(globeKey)) {
            resetGlobe();
            globe = new GlobeFrame(big.width(), big.height(), key.lat(), key.lon());
            globeKey = key;
            globeData = GlobePicture.dataOf(key);
            globeOpens();
        }
        if (landKey != reachFor) {
            reachFor = landKey;
            globe.setReach(GlobeFrame.reachKm(land, market));
            follow();
        }
    }

    /** The view moved on the globe: where it draws the plane (the plane's scales, its centre within the reach) the plane's frame follows it - past the reach, closer than the handoff, there is no plane to follow (MS1); the view drawn again. */
    private void follow() {
        if (globe != null && big != null && globe.tier() == GlobeFrame.PLANE) big.set(globe.planeX(), globe.planeY(), globe.planeScale());
        requestDraw();
    }

    /** The far nodes the globe reprojects for a view - {plots a pixel, nx0, nx1, ny0, ny1} - over the part of it the plane draws (GlobeFrame.drawsHold(): since MS2 at the plane's scales the part of it the world's square holds within GlobeFrame.handoverKm() of the city, MS3: the charts draw the rest, chartNodes()); null where it draws none. Kept for the view. */
    private long[] globeNodes(GlobeFrame v) {
        if (globeNodesFor != null && globeNodesFor.sameView(v)) return globeNodesAt;
        globeNodesFor = v.copy(v.width(), v.height(), v.kmPx());
        long plots = MapFrame.nodePlotsAt(v.planeScale());
        double span = MapFrame.NODE_PX * (double) plots, x0 = Double.MAX_VALUE, y0 = Double.MAX_VALUE, x1 = -Double.MAX_VALUE, y1 = -Double.MAX_VALUE;
        double[] xy = new double[2];
        double w = v.width(), h = v.height();
        for (double sy = 0.5; sy < h + NODE_SAMPLE_PX; sy += NODE_SAMPLE_PX) {
            for (double sx = 0.5; sx < w + NODE_SAMPLE_PX; sx += NODE_SAMPLE_PX) {
                double px = Math.min(sx, w - 0.5), py = Math.min(sy, h - 0.5);
                if (!v.drawsHold(px, py) || !v.planeAt(px, py, xy)) continue;
                x0 = Math.min(x0, xy[0]);
                y0 = Math.min(y0, xy[1]);
                x1 = Math.max(x1, xy[0]);
                y1 = Math.max(y1, xy[1]);
            }
        }
        if (x0 > x1) return globeNodesAt = null;
        double pad = NODE_SAMPLE_PX / v.planeScale();
        long most = (World.SIDE - 1) / (long) span;
        globeNodesAt = new long[] { plots,
                Math.max(0, (long) Math.floor((x0 - pad) / span)), Math.min(most, (long) Math.floor((x1 + pad) / span)),
                Math.max(0, (long) Math.floor((y0 - pad) / span)), Math.min(most, (long) Math.floor((y1 + pad) / span)) };
        return globeNodesAt;
    }

    private GlobeFrame globeNodesFor;
    private long[] globeNodesAt;

    /**
     * The chart nodes the globe draws for a view (MS3) - {plots a pixel, the chart's id, nx0, nx1, ny0, ny1} - over the part of it the
     * view's chart draws (GlobeFrame.chartHolds(): at the plane's scales the ground past GlobeFrame.handoverKm() of the city and off
     * the world's square), sampled every NODE_SAMPLE_PX as globeNodes() is, each sample's place on the chart (GlobeFrame.chartAt(), in
     * chart pixels at the view's stride) cut into nodes of MapFrame.NODE_PX and padded by a sample's step; null where the chart draws
     * none. A loaded replay move (CM2) widens this to the whole visible disc in GROUND; ordinary play keeps its range.
     * Kept for the view and that coverage, as globeNodes()'s is.
     */
    private long[] chartNodes(GlobeFrame v) {
        boolean wholeDisc = move != null && v.tier() == GlobeFrame.GROUND;
        if (chartNodesFor != null && chartNodesFor.sameView(v) && chartWholeDisc == wholeDisc) return chartNodesAt;
        chartWholeDisc = wholeDisc;
        chartNodesFor = v.copy(v.width(), v.height(), v.kmPx());
        long plots = MapFrame.nodePlotsAt(v.planeScale());
        double x0 = Double.MAX_VALUE, y0 = Double.MAX_VALUE, x1 = -Double.MAX_VALUE, y1 = -Double.MAX_VALUE;
        double[] xy = new double[2];
        double w = v.width(), h = v.height();
        for (double sy = 0.5; sy < h + NODE_SAMPLE_PX; sy += NODE_SAMPLE_PX) {
            for (double sx = 0.5; sx < w + NODE_SAMPLE_PX; sx += NODE_SAMPLE_PX) {
                double px = Math.min(sx, w - 0.5), py = Math.min(sy, h - 0.5);
                if (!v.chartHolds(px, py, wholeDisc) || !v.chartAt(px, py, xy)) continue;
                x0 = Math.min(x0, xy[0]);
                y0 = Math.min(y0, xy[1]);
                x1 = Math.max(x1, xy[0]);
                y1 = Math.max(y1, xy[1]);
            }
        }
        if (x0 > x1) return chartNodesAt = null;
        // A sample's step in chart pixels (a screen pixel is 1 / (planeScale x plots) of one), and one more for the orthographic chart's squeeze.
        double pad = NODE_SAMPLE_PX / (v.planeScale() * plots) + 1, n = MapFrame.NODE_PX;
        chartNodesAt = new long[] { plots, v.chart().id(),
                (long) Math.floor((x0 - pad) / n), (long) Math.floor((x1 + pad) / n), (long) Math.floor((y0 - pad) / n), (long) Math.floor((y1 + pad) / n) };
        return chartNodesAt;
    }

    private GlobeFrame chartNodesFor;
    private long[] chartNodesAt;
    private boolean chartWholeDisc;

    /** A chart node's indexes run negative west and north of the chart's anchor: this many are added to each to key it. */
    private static final long CHART_NODE_OFFSET = 1L << 19;

    /** A chart node's key (MS3): the chart's id (GlobeFrame.chartFor()'s row and column, 13 bits) in the top 20 bits, the stride's power of two in 4, and the node's two indexes in 20 bits each (a chart reaches some 400 nodes from its anchor at a plot a pixel). */
    private static long chartKey(long id, long plots, long nx, long ny) {
        return (id << 44) ^ ((long) Long.numberOfTrailingZeros(plots) << 40) ^ (((nx + CHART_NODE_OFFSET) & 0xfffff) << 20) ^ ((ny + CHART_NODE_OFFSET) & 0xfffff);
    }

    /** The chart nodes WORKER's queue reads from its own thread (chartNodes()'s range for the view being painted): a node asked for a view that has moved on is dropped unread. */
    private volatile long[] chartsWanted;

    /** The globe's generation as far as chart nodes go: moved by resetGlobe(), so a node that comes back from WORKER after it is dropped. */
    private int chartGen;

    /**
     * A frame's work on the globe: in the GROUND tier the plane's far nodes near the city, their ground asked of WORKER and coloured here
     * until the deadline, and the district pictures they lack; and the chart nodes past the hand-over (MS3), asked beside them. True while
     * there is more.
     */
    private boolean paintGlobe(long deadline) {
        if (globe.tier() != GlobeFrame.GROUND || shownMap == null) return false;
        boolean more = false;
        long[] r = globeNodes(globe);
        if (r != null) {
            nodes.most = Math.max(nodes.most, (r[2] - r[1] + 1) * (r[4] - r[3] + 1));
            MapFrame pf = new MapFrame(globe.width(), globe.height());
            pf.set(globe.planeX(), globe.planeY(), globe.planeScale());
            picturesWanted.clear();
            try {
                more = paintNodes(r[0], r[1], r[2], r[3], r[4], deadline, shownMap.picturesKept(), pf);
            } finally {
                askPictures(pf);
            }
        }
        askCharts(chartNodes(globe));
        return more;
    }

    /**
     * The chart nodes `r` (chartNodes()) the cache lacks asked of WORKER, each once, from the middle of the range out (MS3; askNodes()'s
     * rule for the plane's far nodes): WORKER makes the node's classes and relief (MapTiles.chartTerrain()) and its colours
     * (MapTiles.chartPixels()) - nothing in a chart node reads the city - and the FX thread keeps it and asks a frame. A node still
     * queued when the view has moved on is dropped unread (chartsAsked forgets it, so a view that comes back asks for it again); one that
     * fails logs a line and is not asked again, as a piece is not.
     */
    private void askCharts(long[] r) {
        chartsWanted = r;
        if (r == null) return;
        charts.most = Math.max(charts.most, (r[3] - r[2] + 1) * (r[5] - r[4] + 1));
        final long plots = r[0], id = r[1];
        List<long[]> asking = new ArrayList<>();
        for (long ny = r[4]; ny <= r[5]; ny++) {
            for (long nx = r[2]; nx <= r[3]; nx++) {
                long key = chartKey(id, plots, nx, ny);
                if (move != null && move.stuckCharts.contains(key)) continue;
                if (charts.get(key) == null && chartsAsked.add(key)) asking.add(new long[] { nx, ny, key });
            }
        }
        if (asking.isEmpty()) return;
        final double cx = (r[2] + r[3]) / 2.0, cy = (r[4] + r[5]) / 2.0;
        asking.sort((a, b) -> Double.compare(Math.hypot(a[0] - cx, a[1] - cy), Math.hypot(b[0] - cx, b[1] - cy)));
        final World.Key world = globeKey;
        final GlobeFrame.Chart chart = globe.chart();
        final int gen = chartGen, n = MapFrame.NODE_PX;
        for (long[] a : asking) {
            final long nx = a[0], ny = a[1], key = a[2];
            final int moveSerial = move == null ? 0 : move.serial;
            WORKER.submit(() -> {
                long[] w = chartsWanted;
                if (w == null || w[0] != plots || w[1] != id || nx < w[2] || nx > w[3] || ny < w[4] || ny > w[5]) {
                    Platform.runLater(() -> {
                        chartsAsked.remove(key);
                        requestDraw();
                    });
                    return;
                }
                byte[] relief = new byte[n * n], ground;
                int[] pixels = new int[n * n];
                try {
                    ground = MapTiles.chartTerrain(world, chart, plots, nx, ny, relief);
                    MapTiles.chartPixels(ground, relief, pixels);
                } catch (RuntimeException e) {
                    System.out.println("A chart's ground could not be drawn: " + e);
                    if (moveSerial != 0) Platform.runLater(() -> {
                        if (gen != chartGen) return;
                        chartsAsked.remove(key);
                        if (move != null && move.serial == moveSerial) move.stuckCharts.add(key);
                        requestDraw();
                    });
                    return;
                }
                Platform.runLater(() -> {
                    chartsAsked.remove(key);
                    if (gen != chartGen) return;
                    Img got = new Img();
                    got.ground = ground;
                    got.relief = relief;
                    got.pixels = pixels;
                    charts.put(key, got);
                    chartColoured(chart.id(), plots, nx, ny);
                    requestDraw();
                });
            });
        }
    }

    /** A chart node come in: where the globe's still picture shows it, laid over again next frame - nodeColoured()'s rule for the plane's, the node's corners and mid-points from its chart (east and south of the anchor on its orthographic plane) to the screen. */
    private void chartColoured(int id, long plots, long nx, long ny) {
        if (globe == null || !expanded || globeDrawn == null || globeHalf) return;
        GlobeFrame.Chart chart = globe.chart();
        if (chart.id() != id || MapFrame.nodePlotsAt(globe.planeScale()) != plots) return;
        EarthProj.Ortho o = chart.ortho();
        double n = MapFrame.NODE_PX, m = plots * World.PLOT_M;
        double[] ll = new double[2], box = null;
        for (int k = 0; k < 9; k++) {
            double[] p = o.inverse((nx * n + (k % 3) * n / 2) * m, -(ny * n + (k / 3) * n / 2) * m, ll) ? globe.at(ll[0], ll[1]) : null;
            if (p == null) {
                box = new double[] { 0, 0, globe.width(), globe.height() };
                break;
            }
            box = box == null ? new double[] { p[0], p[1], p[0], p[1] }
                    : new double[] { Math.min(box[0], p[0]), Math.min(box[1], p[1]), Math.max(box[2], p[0]), Math.max(box[3], p[1]) };
        }
        addPatch(box[0] - 2, box[1] - 2, box[2] + 2, box[3] + 2);
    }

    /** A far node coloured (the plane's or the globe's): where the globe's still picture shows it, laid over again next frame. */
    private void nodeColoured(long x0, long y0, long span) {
        if (globe == null || !expanded || globeDrawn == null || globeHalf) return;
        double[] box = null;
        for (int k = 0; k < 9; k++) {
            double[] p = globe.screenOfPlot(x0 + (k % 3) * span / 2.0, y0 + (k / 3) * span / 2.0);
            if (p == null) {
                box = new double[] { 0, 0, globe.width(), globe.height() };
                break;
            }
            box = box == null ? new double[] { p[0], p[1], p[0], p[1] }
                    : new double[] { Math.min(box[0], p[0]), Math.min(box[1], p[1]), Math.max(box[2], p[0]), Math.max(box[3], p[1]) };
        }
        addPatch(box[0] - 2, box[1] - 2, box[2] + 2, box[3] + 2);
    }

    /** The still picture's box to be drawn again, grown to take in another. */
    private void addPatch(double x0, double y0, double x1, double y1) {
        x0 = Math.max(0, Math.floor(x0));
        y0 = Math.max(0, Math.floor(y0));
        x1 = Math.min(globe.width(), Math.ceil(x1));
        y1 = Math.min(globe.height(), Math.ceil(y1));
        if (x1 <= x0 || y1 <= y0) return;
        patch = patch == null ? new double[] { x0, y0, x1, y1 }
                : new double[] { Math.min(patch[0], x0), Math.min(patch[1], y0), Math.max(patch[2], x1), Math.max(patch[3], y1) };
    }

    /**
     * The globe's picture of the view, drawn again when the view, the way it
     * is drawn or what it is drawn from moved: at half resolution while the
     * view moves (its frame a copy of half the size at twice the km a
     * pixel), at its own once it holds still - in the GROUND tier then the
     * pieces past the plane asked for, and the last whole picture kept to
     * carry. A piece or a node come in is laid over the still picture alone.
     */
    private void composeGlobe(int mode) {
        GlobeFrame v = globe;
        int w = (int) v.width(), h = (int) v.height();
        boolean moved = globeDrawn == null || globeMode != mode || !globeDrawn.sameView(v);
        if (moved) {
            if (globeDrawn != null && globeMode == MODE_GROUND && !globeHalf && globeImg != null) {
                carryPx = globePx.clone();
                carryView = globeDrawn;
            }
            globeDrawn = v.copy(w, h, v.kmPx());
            globeMode = mode;
            globeHalf = true;
            patch = null;
            globeInputs = inputs;
            int hw = (w + 1) / 2, hh = (h + 1) / 2;
            drawGlobePart(v.copy(hw, hh, v.kmPx() * 2), mode, 0, hw, 0, hh);
            return;
        }
        if (globeHalf || globeInputs != inputs) {
            globeHalf = false;
            patch = null;
            globeInputs = inputs;
            drawGlobePart(globeDrawn, mode, 0, w, 0, h);
            if (mode == MODE_GROUND) askPieces(globeDrawn);
            return;
        }
        if (patch != null) {
            double[] b = patch;
            patch = null;
            drawGlobePart(globeDrawn, mode, (int) b[0], (int) b[2], (int) b[1], (int) b[3]);
        }
    }

    /** The picture of frame t (the view, or its half) over its pixels [i0, i1) x [j0, j1), in bands on the frames' pool, into the image: the plane's nodes and, past the hand-over at the plane's scales, the view's chart nodes (MS3) laid by GlobeFrame.ground(). */
    private void drawGlobePart(GlobeFrame t, int mode, int i0, int i1, int j0, int j1) {
        int w = (int) t.width(), h = (int) t.height();
        boolean whole = i0 == 0 && j0 == 0 && i1 == w && j1 == h;
        if (globePx.length != w * h) globePx = new int[w * h];
        if (globeImg == null || (int) globeImg.getWidth() != w || (int) globeImg.getHeight() != h) {
            globeImg = new WritableImage(w, h);
            if (!whole) {
                i0 = 0; j0 = 0; i1 = w; j1 = h;
            }
        }
        final int[] px = globePx;
        GlobePicture pic = globeData == null ? null : GlobePicture.best(globeData);
        if (mode == MODE_PICTURE) {
            if (pic == null) java.util.Arrays.fill(px, GlobePicture.SPACE);
            else pic.frame(t, DIMMED, GlobePicture.SPACE, px, GlobePicture.cores());
            i0 = 0; j0 = 0; i1 = w; j1 = h;
        } else {
            long[] r = globeNodes(globe);
            long plots = MapFrame.nodePlotsAt(globe.planeScale());
            Map<Long, int[]> snap = new HashMap<>();
            if (r != null) {
                for (long ny = r[3]; ny <= r[4]; ny++) {
                    for (long nx = r[1]; nx <= r[2]; nx++) {
                        Img img = nodes.get(nodeKey(plots, nx, ny));
                        if (img != null && img.pixels != null) snap.put(nodeKey(plots, nx, ny), img.pixels);
                    }
                }
            }
            GlobeFrame.NodePixels np = (nx, ny) -> snap.get(nodeKey(plots, nx, ny));
            // The view's chart nodes (MS3), snapped the same way: past the hand-over the chart draws what the plane's nodes do not.
            long[] cr = mode == MODE_FADE ? null : chartNodes(globe);
            Map<Long, int[]> chartSnap = new HashMap<>();
            if (cr != null) {
                for (long ny = cr[4]; ny <= cr[5]; ny++) {
                    for (long nx = cr[2]; nx <= cr[3]; nx++) {
                        Img img = charts.get(chartKey(cr[1], plots, nx, ny));
                        if (img != null && img.pixels != null) chartSnap.put(chartKey(cr[1], plots, nx, ny), img.pixels);
                    }
                }
            }
            final long chartId = cr == null ? 0 : cr[1];
            GlobeFrame.NodePixels cp = cr == null ? null : (nx, ny) -> chartSnap.get(chartKey(chartId, plots, nx, ny));
            GlobeFrame.Beyond beyond = mode == MODE_FADE ? (i, j, vx, vy, vz) -> 0 : beyond(t, pic);
            final int a0 = i0, a1 = i1, b0 = j0;
            boolean wholeDisc = move != null && globe.tier() == GlobeFrame.GROUND;
            GlobePicture.bands(j1 - j0, GlobePicture.cores(), (k0, k1) -> t.ground(plots, np, cp, wholeDisc, beyond, GlobePicture.SPACE, px, w, a0, a1, b0 + k0, b0 + k1));
        }
        globeImg.getPixelWriter().setPixels(i0, j0, i1 - i0, j1 - j0, PixelFormat.getIntArgbInstance(), px, j0 * w + i0, w);
    }

    /** Past the plane and the charts, in the GROUND tier: the piece drawn for this view where it is in, else the last whole picture carried, else the planet's picture; space where there is none yet. At the plane's scales (MS3) no piece is asked where the plane or a chart draws, so the carried picture and the planet's are what show where a chart node is not in yet. */
    private GlobeFrame.Beyond beyond(GlobeFrame t, GlobePicture pic) {
        final int w = (int) t.width();
        final byte[] pcs = pieceView != null && pieceView.sameView(t) ? pieceCls : null;
        final int[] cpx = carryPx;
        final GlobeFrame.Carry carry = cpx != null && carryView != null ? t.carryFrom(carryView) : null;
        return (i, j, vx, vy, vz) -> {
            if (pcs != null) {
                byte c = pcs[j * w + i];
                if (c >= 0) return DIMMED[c];
            }
            if (carry != null) {
                int k = carry.pixel(vx, vy, vz);
                if (k >= 0 && cpx[k] != 0) return cpx[k];
            }
            if (pic == null) return GlobePicture.SPACE;
            return DIMMED[pic.codeAt(GlobeFrame.latOf(vx, vy, vz), t.lonOf(vx, vy))];
        };
    }

    /** The globe's picture on the canvas: at its own size, or doubled while it was drawn at half (no smoothing - the far nodes' way). */
    private void drawGlobeImage(GraphicsContext gc) {
        if (globeImg == null) return;
        gc.setImageSmoothing(false);
        double f = globeHalf ? 2 : 1;
        gc.drawImage(globeImg, 0, 0, globeImg.getWidth() * f, globeImg.getHeight() * f);
        gc.setImageSmoothing(true);
    }

    /**
     * The GROUND tier's pieces past the plane for a view come to rest: the
     * far rule through the camera (GlobeFrame.groundCodes()) a PIECE_PX
     * square at a time on WORKER, from the middle out, each one with some
     * of its pixels on the planet and past where the plane draws - and only
     * while the view is still that one. Since MS2 the plane draws wherever
     * the world's square holds the ground at the plane's scales, and since
     * MS3 the view's chart draws the rest past the hand-over (off the
     * square too, GlobeFrame.chartHolds()), so a pixel the chart draws is
     * treated as one the plane draws and there is no piece at the plane's
     * scales; at the handoff and wider the pieces are asked as before.
     */
    private void askPieces(GlobeFrame view) {
        if (pieceView != null && pieceView.sameView(view)) return;
        int w = (int) view.width(), h = (int) view.height();
        final GlobeFrame pv = view.copy(w, h, view.kmPx());
        pieceView = pv;
        pieceCls = new byte[w * h];
        java.util.Arrays.fill(pieceCls, (byte) -1);
        final int gen = ++pieceGen;
        final World.Key key = globeKey;
        List<int[]> asked = new ArrayList<>();
        for (int y0 = 0; y0 < h; y0 += PIECE_PX) {
            for (int x0 = 0; x0 < w; x0 += PIECE_PX) {
                int pw = Math.min(PIECE_PX, w - x0), ph = Math.min(PIECE_PX, h - y0);
                boolean plane = true, planet = false;
                for (int k = 0; k < 9; k++) {
                    double sx = x0 + 0.5 + (k % 3) * (pw - 1) / 2.0, sy = y0 + 0.5 + (k / 3) * (ph - 1) / 2.0;
                    plane &= pv.drawsHold(sx, sy) || pv.chartHolds(sx, sy);
                    planet |= pv.onPlanet(sx, sy);
                }
                if (planet && !plane) asked.add(new int[] { x0, y0, pw, ph });
            }
        }
        double cx = w / 2.0, cy = h / 2.0;
        asked.sort((a, b) -> Double.compare(Math.hypot(a[0] + a[2] / 2.0 - cx, a[1] + a[3] / 2.0 - cy),
                Math.hypot(b[0] + b[2] / 2.0 - cx, b[1] + b[3] / 2.0 - cy)));
        for (int[] q : asked) {
            WORKER.submit(() -> {
                if (gen != pieceGen) return;
                byte[] b;
                try {
                    b = pv.groundCodes(key, q[0], q[1], q[2], q[3]);
                } catch (RuntimeException e) {
                    System.out.println("The globe's ground could not be drawn: " + e);
                    return;
                }
                Platform.runLater(() -> pieceIn(gen, q, b));
            });
        }
    }

    /** A piece back from WORKER: kept while its view is the one shown, and laid over the still picture. */
    private void pieceIn(int gen, int[] q, byte[] b) {
        if (gen != pieceGen || pieceCls == null || globe == null) return;
        int w = (int) pieceView.width();
        for (int r = 0; r < q[3]; r++) System.arraycopy(b, r * q[2], pieceCls, (q[1] + r) * w + q[0], q[2]);
        if (globeDrawn != null && !globeHalf && globeDrawn.sameView(pieceView)) addPatch(q[0], q[1], q[0] + q[2], q[1] + q[3]);
        requestDraw();
    }

    /** The globe on the canvas: its picture, then over it the city - its offers and centre where the plane draws in the GROUND tier, its block lines past the reach at the plane's scales, its edge through the camera in the PICTURE tier (the GROUND tier's nodes draw it) once it is EDGE_FROM_PX across, its ring - and the scale bar. */
    private void drawGlobe() {
        GraphicsContext gc = canvas.getGraphicsContext2D();
        double w = globe.width(), h = globe.height();
        gc.setFill(colour(TileRaster.VOID));
        gc.fillRect(0, 0, w, h);
        boatsLive = false;
        trucksStand = 0;
        int tier = globe.tier();
        composeGlobe(tier == GlobeFrame.PICTURE ? MODE_PICTURE : MODE_GROUND);
        drawGlobeImage(gc);
        globeNations(gc);
        Game g = ui.game;
        CityLand land = g.getCityLand();
        LandMarket market = g.getLandManager().getMarket();
        shapes(land, market);
        if (tier == GlobeFrame.GROUND) {
            if (landTools) globeBlockLines(gc, market.getLevel());
            globeOffers(gc, land, market);
        } else globeEdge(gc, land);
        ring(gc, land);
        if (globeData != null && GlobePicture.best(globeData) == null) {
            gc.setFont(Palette.Fonts.monoFont(Palette.SIZE_BODY));
            gc.setFill(Color.web(Palette.TEXT_MUTED));
            gc.fillText(DRAWING_EARTH, Palette.GAP + 2, Palette.GAP + 14);
        }
        globeScaleBar(gc);
        drawRings(gc);
        drawBox(gc);
        placeBuyCard();
        placeNationCard();
    }

    /** The note while the planet's picture is made, the first time an Earth map is expanded. */
    static final String DRAWING_EARTH = "Drawing the Earth…";

    /** A shape of plots through the camera: its corners on the screen, or null where one is not seen. */
    private double[][] onGlobe(double[] xs, double[] ys) {
        double[][] out = new double[2][xs.length];
        for (int k = 0; k < xs.length; k++) {
            double[] p = globe.screenOfPlot(xs[k], ys[k]);
            if (p == null) return null;
            out[0][k] = p[0];
            out[1][k] = p[1];
        }
        return out;
    }

    /**
     * Picked ground, hover square, drag preview and centre box through the globe camera (LND1-B: standing offers stay in
     * the model and are not drawn on the map).
     */
    private void globeOffers(GraphicsContext gc, CityLand land, LandMarket market) {
        gc.setFillRule(FillRule.NON_ZERO);
        if (landTools) {
            hoveredBlockOnGlobe(gc, land, market.getLevel());
            groundShapes(land);
            if (cellsPath(gc, groundCells)) {
                gc.setFill(Color.web(Palette.BUILDING, PICKED_ALPHA));
                gc.fill();
                runsOnGlobe(gc, groundEdge, 2, false, Color.web(OFFER_EDGE, 0.95));
            }
            if (previewShapes(land) && cellsPath(gc, previewCells)) {
                gc.setFill(Color.web(Palette.BUILDING, PICKED_ALPHA));
                gc.fill();
                runsOnGlobe(gc, previewEdge, 1, false, Color.web(OFFER_EDGE, 0.8));
            }
            if (receiptShown && bought != null && bought.edge() != null) runsOnGlobe(gc, bought.edge(), 2, false, Color.web(OFFER_EDGE, 0.95));
            drawPickTag(gc);
        }
        double[] c = LandMap.centre(land);
        double[][] q = onGlobe(new double[] { c[0], c[2], c[2], c[0] }, new double[] { c[1], c[1], c[3], c[3] });
        if (q != null) {
            gc.setStroke(Color.rgb(255, 255, 255, 0.3));
            gc.setLineWidth(1);
            gc.setLineDashes(3, 4);
            gc.strokePolygon(q[0], q[1], 4);
            gc.setLineDashes((double[]) null);
        }
    }

    /** Pixels a plot spans on the globe where the plane's plot (x, y) is: the camera's step over `span` plots east of it over the span, 0 where either end is not seen. */
    private double plotPx(double x, double y, long span) {
        double[] a = globe.screenOfPlot(x, y), b = globe.screenOfPlot(x + span, y);
        return a == null || b == null ? 0 : Math.hypot(b[0] - a[0], b[1] - a[1]) / span;
    }

    /** Cells of plots (rectangles {x0, y0, x1, y1}) as one path through the camera, each a quadrilateral of its four corners - a cell with a corner not seen left out, as boxPicks() does; false when none is in the path. */
    private boolean cellsPath(GraphicsContext gc, List<double[]> cells) {
        boolean any = false;
        gc.beginPath();
        for (double[] c : cells) {
            double[] a = globe.screenOfPlot(c[0], c[1]), b = globe.screenOfPlot(c[2], c[1]), d = globe.screenOfPlot(c[2], c[3]), e = globe.screenOfPlot(c[0], c[3]);
            if (a == null || b == null || d == null || e == null) continue;
            gc.moveTo(a[0], a[1]);
            gc.lineTo(b[0], b[1]);
            gc.lineTo(d[0], d[1]);
            gc.lineTo(e[0], e[1]);
            gc.closePath();
            any = true;
        }
        return any;
    }

    /** The runs of an outline through the camera, a line each between its ends where both are seen: `width` px, solid or dashed as the plane's offers' edges are. */
    private void runsOnGlobe(GraphicsContext gc, double[][] runs, int width, boolean dashed, Color colour) {
        gc.setStroke(colour);
        gc.setLineWidth(width);
        if (dashed) gc.setLineDashes(DASH_ON, DASH_PERIOD - DASH_ON);
        for (int i = 0; i < runs[0].length; i++) {
            double[] a = globe.screenOfPlot(runs[0][i], runs[1][i]), b = globe.screenOfPlot(runs[2][i], runs[3][i]);
            if (a != null && b != null) gc.strokeLine(a[0], a[1], b[0], b[1]);
        }
        gc.setLineDashes((double[]) null);
    }

    /** Where an offer's number stands on the globe, the square of plots (LandMap.labelBlock()) found for the camera's scale - a number's PLACE_LABEL_FROM px in plots, to a power of two - and kept until the land moves; null where no scale is seen. */
    private double[] labelSquare(CityLand land, LandParcel p, double plotPx) {
        if (!(plotPx > 0)) return null;
        double least = MapFrame.PLACE_LABEL_FROM / plotPx;
        int bits = least <= 1 ? 0 : 64 - Long.numberOfLeadingZeros((long) Math.ceil(least) - 1);
        double[] kept = globeLabelAt.get(p.getId());
        if (kept == null || kept[4] != bits) {
            double[] sq = LandMap.labelBlock(land, p, 1L << bits);
            kept = new double[] { sq[0], sq[1], sq[2], sq[3], bits };
            globeLabelAt.put(p.getId(), kept);
        }
        return kept;
    }

    /** The squares the globe's numbers stand on, by offer id, for the land they were found for and the scale (their last element). */
    private final Map<Integer, double[]> globeLabelAt = new HashMap<>();
    private long globeLabelsFor = Long.MIN_VALUE;

    /**
     * The city's block lines through the camera past the reach at the plane's scales (MS2): the plane draws them faint over its whole
     * ground where a block is at least MapFrame.BLOCK_LINES_FROM px across (blockLines()), and they must not vanish as the camera
     * crosses the reach. Each multiple of a block's plots across the part of the world's square the view shows is a line of the plane's
     * plots with its ends through GlobeFrame.screenOfPlot(), split where the camera bends it by more than BLOCK_LINE_SAG_PX (at Jerus's
     * scale a line the length of the view stays within 0.2 px of its chord to 1,000 km from the city, 0.4 at 2,500 and 0.8 at 4,500; at
     * 4 and 8 plots a pixel, where a view is longer, the bend is 1 to 2.5 px at 2,500 km), all one shape in the plane's white at
     * BLOCK_LINE_ALPHA, a pixel wide.
     */
    private void globeBlockLines(GraphicsContext gc, int level) {
        if (!globe.planeDrawnPastReach() || level < LandGrid.MIN_LEVEL) return;
        long b = 1L << level;
        if (b * globe.planeScale() < MapFrame.BLOCK_LINES_FROM) return;
        long[] r = globeNodes(globe);
        if (r == null) return;
        double span = MapFrame.NODE_PX * (double) r[0];
        double x0 = r[1] * span, x1 = (r[2] + 1) * span, y0 = r[3] * span, y1 = (r[4] + 1) * span;
        gc.beginPath();
        boolean any = false;
        for (long k = (long) Math.ceil(x0 / b); k * b <= x1; k++) any |= blockLine(gc, k * b, y0, k * b, y1, 0);
        for (long k = (long) Math.ceil(y0 / b); k * b <= y1; k++) any |= blockLine(gc, x0, k * b, x1, k * b, 0);
        if (!any) return;
        gc.setStroke(Color.rgb(255, 255, 255, BLOCK_LINE_ALPHA));
        gc.setLineWidth(1);
        gc.stroke();
    }

    /** The most the camera may bend a block line from its chord before the line is split in two, in pixels: a quarter (the line is drawn a pixel wide, so a quarter is not seen). */
    static final double BLOCK_LINE_SAG_PX = 0.25;

    /** ...and how many times a line is split at most: 6 (64 pieces - far more than the 64 px a line bends by at the widest near scale 12,000 km from the city needs). */
    static final int BLOCK_LINE_SPLITS = 6;

    /** One block line from plot (ax, ay) to (bx, by) through the camera onto the path: its ends, and its middle's plot against the chord, in two where it strays more than BLOCK_LINE_SAG_PX. False where an end is not seen. */
    private boolean blockLine(GraphicsContext gc, double ax, double ay, double bx, double by, int depth) {
        double[] a = globe.screenOfPlot(ax, ay), b = globe.screenOfPlot(bx, by);
        if (a == null || b == null) return false;
        if (depth < BLOCK_LINE_SPLITS) {
            double mx = (ax + bx) / 2, my = (ay + by) / 2;
            double[] m = globe.screenOfPlot(mx, my);
            if (m != null && distanceFromChord(m, a, b) > BLOCK_LINE_SAG_PX) {
                boolean left = blockLine(gc, ax, ay, mx, my, depth + 1), right = blockLine(gc, mx, my, bx, by, depth + 1);
                return left || right;
            }
        }
        // A line wholly off the screen is no line.
        if ((a[0] < 0 && b[0] < 0) || (a[1] < 0 && b[1] < 0) || (a[0] > globe.width() && b[0] > globe.width()) || (a[1] > globe.height() && b[1] > globe.height())) return false;
        gc.moveTo(a[0], a[1]);
        gc.lineTo(b[0], b[1]);
        return true;
    }

    /** How far a point is from the chord a to b, in pixels. */
    static double distanceFromChord(double[] m, double[] a, double[] b) {
        double dx = b[0] - a[0], dy = b[1] - a[1], len = Math.hypot(dx, dy);
        return len == 0 ? Math.hypot(m[0] - a[0], m[1] - a[1]) : Math.abs(dx * (m[1] - a[1]) - dy * (m[0] - a[0])) / len;
    }

    /** The city's edge through the camera in the PICTURE tier (spec-globe 3.7), once the city's ground is EDGE_FROM_PX across on the screen: each run of LandMap.outline() a line, white at the edge's alpha. */
    private void globeEdge(GraphicsContext gc, CityLand land) {
        LandGrid grid = land.grid();
        if (grid.ownedPlots() == 0 || edge[0].length == 0) return;
        double[] a = globe.screenOfPlot(grid.minX(), grid.minY()), b = globe.screenOfPlot(grid.maxX(), grid.maxY());
        if (a == null || b == null || Math.hypot(b[0] - a[0], b[1] - a[1]) < GlobeFrame.EDGE_FROM_PX) return;
        gc.setStroke(Color.rgb(255, 255, 255, EDGE_ALPHA));
        gc.setLineWidth(1);
        for (int i = 0; i < edge[0].length; i++) {
            double[] p = globe.screenOfPlot(edge[0][i], edge[1][i]), q = globe.screenOfPlot(edge[2][i], edge[3][i]);
            if (p != null && q != null) gc.strokeLine(p[0], p[1], q[0], q[1]);
        }
    }

    /** The city's ring at its centre, at every scale on the globe (spec-globe 3.7): RING_PX round, the founding globe's light blue on a dark halo. */
    private void ring(GraphicsContext gc, CityLand land) {
        double[] c = LandMap.centre(land);
        double[] p = globe.screenOfPlot((c[0] + c[2]) / 2, (c[1] + c[3]) / 2);
        if (p == null) return;
        gc.setStroke(Color.rgb(11, 17, 24, 0.85));
        gc.setLineWidth(3.5);
        gc.strokeOval(p[0] - RING_PX, p[1] - RING_PX, 2 * RING_PX, 2 * RING_PX);
        gc.setStroke(colour(LandMap.RING));
        gc.setLineWidth(1.5);
        gc.strokeOval(p[0] - RING_PX, p[1] - RING_PX, 2 * RING_PX, 2 * RING_PX);
    }

    /** The scale bar on the globe: GlobeFrame.scaleBar() at the view's centre, its words saying so. */
    private void globeScaleBar(GraphicsContext gc) {
        if (cinematic && expanded) return;      // (TR1) not drawn in a replay's cinematic mode
        double[] bar = globe.scaleBar(MapFrame.SCALE_BAR_PX);
        scaleBar(gc, globe.height(), bar[1], GlobeFrame.scaleWords(bar[0]));
    }

    /** The hover on the globe (spec-globe 3.7): never names undrawn standing offers (LND1-B); lights pickable squares when land tools are on. */
    private void globeHover(double sx, double sy) {
        Game g = ui.game;
        CityLand land = g.getCityLand();
        LandMarket market = g.getLandManager().getMarket();
        boolean boxes = false;
        long hoverKey = -1;
        List<String> ground = null;
        double[] xy = new double[2];
        if (globe.planeHolds(sx, sy) && globe.plotAt(sx, sy, xy)) {
            long x = (long) Math.floor(xy[0]), y = (long) Math.floor(xy[1]);
            if (canPick()) {
                long k = LandMap.blockAt(market.getLevel(), x, y);
                if (k >= 0 && !land.ownsPlot(x, y) && (isBlockPicked(g, k) || isPickableForShape(g, k))) {
                    hoverKey = k;
                    boxes = true;
                    ground = groundLines(x, y);
                }
            }
        }
        // The nations (WN2): over a dot, its figures alone; over a nation's or an area's land, whose it is, first.
        List<String> dotWords = nationHoverWords(sx, sy);
        String owner = dotWords == null ? ownerWords(sx, sy) : null;
        if (dotWords != null) {
            hoverKey = -1;
            boxes = false;
            ground = null;
        }
        if (hoverKey != hoveredBlock) {
            hoveredBlock = hoverKey;
            dirty = true;
        }
        cursorFor(boxes);
        if (dotWords != null) {
            if (!pressed) Kept.give(canvas.cursorProperty(), javafx.scene.Cursor.HAND);
            showCard(dotWords, sx, sy, globe.width(), globe.height());
            return;
        }
        List<String> words;
        if (globe.planeHolds(sx, sy) && globe.plotAt(sx, sy, xy)) {
            long x = (long) Math.floor(xy[0]), y = (long) Math.floor(xy[1]);
            LandReads.Point point = point(land, x, y);
            words = point == null ? null : point.words(land, null, null, x, y, CARD_FIELDS, ui.game.getMoneyReform());
        } else {
            double[] ll = globe.latLonAt(sx, sy);
            if (ll == null) {
                waitingPointer();
                return;
            }
            byte drawn = drawnAt(sx, sy);
            words = globeRead.get(readKey(new GlobePoint(ll[0], ll[1], drawn)), () -> {
                LandReads reader = landReads(land);
                return () -> reader.globe(ll[0], ll[1], drawn);
            });
        }
        if (words == null) {
            waitingPointer();
            return;
        }
        List<String> lines = new ArrayList<>(words);
        if (ground != null) groundInto(lines, ground);
        if (owner != null) lines.add(0, owner);
        showCard(lines, sx, sy, globe.width(), globe.height());
    }

    /** The hover card's last line over a block that is picked already (LND1-B), in blue: click drops it, Enter buys. */
    static final String CLICK_TO_DROP = "Click to drop · Enter buys";
    static final String CLICK_TO_DROP_PRICING = "Click to drop";
    static final String CLICK_TO_ADD = "Click to add · drag to pick more";

    /**
     * What the hover card says over a pickable or picked square while the Land office is open (LND1-B, REV-LND1-B #4, #9, #19):
     * over a picked square, the exact square count, terrain summary, price, split-repricing warning (if inside a multi-square
     * standing offer), or bridge-drop refusal; over a pickable square, follows the ONE frozen-offer rule (quotes the frozen
     * listed price for a single-square standing offer or the completing square of a multi-square standing offer, otherwise
     * quotes today's draft rate via QUOTES).
     */
    private List<String> groundLines(long x, long y) {
        Game g = ui.game;
        CityLand land = g.getCityLand();
        LandMarket market = g.getLandManager().getMarket();
        int level = market.getLevel();
        long key = LandMap.blockAt(level, x, y);
        if (key < 0 || land.ownsPlot(x, y)) return null;
        List<String> out = new ArrayList<>();
        if (isBlockPicked(g, key)) {
            Set<Long> cur = pickedBlocks();
            int n = Math.max(1, cur.size());
            String sq = n == 1 ? "1 square" : n + " squares";
            if (picks.pricing()) {
                out.add("Your pick · " + sq);
                out.add("Pricing…");
                out.add(CLICK_TO_DROP_PRICING);
                return out;
            }
            List<Integer> ids = picks.live(g);
            if (!ids.isEmpty()) {
                LandMap.Card c = LandMap.card(g, ids);
                out.add("Your pick · " + sq + " · " + ui.landScreen.inToggle(c.usd()));
                out.add(LandScreen.pickSizeWords(c));
            } else {
                out.add("Your pick · " + sq);
            }
            if (!canDropBlock(g, key)) {
                Set<Long> rem = new LinkedHashSet<>(cur);
                rem.remove(key);
                out.add(LandQuickPicks.isSingleConnected(rem)
                        ? "Cannot drop: detaches your pick from the city"
                        : "Cannot drop: connects two parts of your pick");
                return out;
            }
            LandParcel heldO = heldOfferContaining(g, key);
            if (heldO != null && LandQuickPicks.parcelBlocks(land, heldO, level).size() > 1) {
                out.add("Listed lot — dropping a square reprices the rest");
            }
            out.add(CLICK_TO_DROP);
            return out;
        }
        if (!isPickableForShape(g, key)) return null;
        // ONE price rule (REV-LND1-B #4): if picking this square completes a standing offer, quote its exact frozen price.
        LandParcel comp = completingOffer(g, key);
        if (comp != null) {
            int lotBlocks = LandQuickPicks.parcelBlocks(land, comp, level).size();
            if (lotBlocks <= 1) {
                out.add("Pickable square · " + ui.landScreen.inToggle(comp.getPriceUsd()) + " (listed lot)");
                out.add(LandScreen.parcelSizeWords(comp));
            } else {
                out.add("Completes listed lot (" + lotBlocks + " squares) · " + ui.landScreen.inToggle(comp.getPriceUsd()));
                out.add("Lot: " + LandScreen.parcelSizeWords(comp));
            }
            out.add(CLICK_TO_ADD);
            return out;
        }
        quoteUsed = true;
        List<String> raw = hoverQuotes.words(key, ui.landScreen::priceInToggle);
        if (raw == null || raw.isEmpty()) return null;
        for (int i = 0; i < raw.size() - 1; i++) {
            String s = raw.get(i);
            if (LandMap.ONE_BLOCK.equals(s)) out.add("Pickable square");
            else out.add(s);
        }
        out.add(CLICK_TO_ADD);
        return out;
    }

    /** Returns a standing offer that adding {@code addKey} would complete under wholeOffers(), or null (O(24), zero Earth I/O). */
    private LandParcel completingOffer(Game g, long addKey) {
        CityLand land = g.getCityLand();
        LandMarket market = g.getLandManager().getMarket();
        int level = market.getLevel();
        LandGrid grid = land.grid();
        Set<Long> after = new LinkedHashSet<>(pickedBlocks());
        after.add(addKey);
        Set<Integer> alreadyHeld = new HashSet<>(picks.live(g));
        for (LandParcel o : market.getListing()) {
            if (alreadyHeld.contains(o.getId())) continue;
            Set<Long> met = LandQuickPicks.parcelBlocks(land, o, level);
            if (met.isEmpty() || !met.contains(addKey) || !after.containsAll(met)) continue;
            boolean whole = true;
            for (long k : met) {
                long[] r = LandMap.blockRect(level, k);
                long x0 = Math.max(r[0], o.getX0()), y0 = Math.max(r[1], o.getY0());
                long x1 = Math.min(r[2], o.getX1()), y1 = Math.min(r[3], o.getY1());
                long inside = x0 < x1 && y0 < y1 ? grid.unowned(x0, y0, x1, y1) : 0;
                if (grid.unowned(r[0], r[1], r[2], r[3]) != inside) { whole = false; break; }
            }
            if (whole) return o;
        }
        return null;
    }

    /** Returns the currently held standing offer (id > 0) containing block {@code key}, or null. */
    private LandParcel heldOfferContaining(Game g, long key) {
        CityLand land = g.getCityLand();
        LandMarket market = g.getLandManager().getMarket();
        int level = picks.blocksLevel() >= 0 ? picks.blocksLevel() : market.getLevel();
        for (int id : picks.live(g)) {
            if (id <= 0) continue;
            LandParcel o = market.find(id);
            if (o != null && LandQuickPicks.parcelBlocks(land, o, level).contains(key)) return o;
        }
        return null;
    }

    /* ----- the hover's quote lifecycle (WN5d) ----- */

    private final LandMap.Quotes hoverQuotes;
    private boolean quoteUsed;

    /** The ground lines in the hover card where "Not the city's" stood (after its first line when the card has not that line), their last line, the blue one, at the card's foot. */
    private static void groundInto(List<String> lines, List<String> ground) {
        int at = lines.indexOf(LandMap.NOT_THE_CITYS);
        if (at < 0) at = Math.min(1, lines.size());
        else lines.remove(at);
        lines.addAll(at, ground.subList(0, ground.size() - 1));
        lines.add(ground.get(ground.size() - 1));
    }

    /**
     * The ground drawn at a screen point on the globe, past the plane, as a code - its class and relief (GlobePicture.code()): where the
     * view's chart draws it (GlobeFrame.chartHolds(), MS3: at the plane's scales the ground past the hand-over) the chart node's class and
     * relief under the pixel, once the node is in; else the GROUND tier's piece where one is in, else the planet's picture's texel.
     */
    private byte drawnAt(double sx, double sy) {
        if (globe.chartHolds(sx, sy)) {
            byte code = chartCode(sx, sy);
            if (code >= 0) return code;
        }
        int i = (int) sx, j = (int) sy, w = (int) globe.width(), h = (int) globe.height();
        if (pieceCls != null && pieceView != null && pieceView.sameView(globe) && i >= 0 && j >= 0 && i < w && j < h) {
            byte c = pieceCls[j * w + i];
            if (c >= 0) return c;
        }
        GlobePicture pic = globeData == null ? null : GlobePicture.best(globeData);
        double[] ll = globe.latLonAt(sx, sy);
        return pic != null && ll != null ? pic.codeAt(ll[0], ll[1]) : World.SALT;
    }

    /** The code (GlobePicture.code()) of the pixel of the view's chart node under a screen point - the node ground() lays there (GlobeFrame.chartAt()) - or -1 where the node is not in yet. */
    private byte chartCode(double sx, double sy) {
        double[] xy = new double[2];
        if (!globe.chartAt(sx, sy, xy)) return -1;
        int n = MapFrame.NODE_PX;
        long nx = (long) Math.floor(xy[0] / n), ny = (long) Math.floor(xy[1] / n);
        Img img = charts.get(chartKey(globe.chart().id(), MapFrame.nodePlotsAt(globe.planeScale()), nx, ny));
        if (img == null || img.ground == null || img.relief == null) return -1;
        int u = Math.min(n - 1, (int) (xy[0] - nx * n)), v = Math.min(n - 1, (int) (xy[1] - ny * n));
        return GlobePicture.code(img.ground[v * n + u], img.relief[v * n + u]);
    }

    /* ----- the keys (0.7.135; spec-globe 3.11) ----- */

    /** A frame of the keys held: the expanded map panned by their velocity over the time since the last frame (MapFrame.keyPan(), GlobeFrame.keyPan()); all let go when the window loses the focus, whose key-ups it would not hear. True while one is held. */
    private boolean keys() {
        if (ui.replayOn()) return false;        // (TR1) a replay's W, A, S and D go to its smooth hand (replayCamera())
        if (!expanded || big == null || !(keyW || keyA || keyS || keyD)) {
            keyNanos = 0;
            return false;
        }
        javafx.stage.Window win = canvas.getScene() == null ? null : canvas.getScene().getWindow();
        if (win != null && !win.isFocused()) {
            keyW = keyA = keyS = keyD = false;
            keyNanos = 0;
            return false;
        }
        long now = System.nanoTime();
        double dt = keyNanos == 0 ? 0 : (now - keyNanos) / 1e9;
        keyNanos = now;
        double[] v = MapFrame.keyVelocity(keyW, keyA, keyS, keyD);
        if (globe != null) {
            globe.keyPan(v, dt);
            follow();
        } else big.keyPan(v, dt);
        if (card != null) Kept.give(card.visibleProperty(), false);
        dirty = true;
        return true;
    }

    /** W, A, S or D pressed (`down`) or let go while the map is over the window: from UserInterface's key filter. True when it was one of them. */
    boolean panKey(KeyCode k, boolean down) {
        switch (k) {
            case W: keyW = down; break;
            case A: keyA = down; break;
            case S: keyS = down; break;
            case D: keyD = down; break;
            default: return false;
        }
        if (down && keyNanos == 0) keyNanos = System.nanoTime();
        requestDraw();
        return true;
    }

    /* =====================================================================
       THE POINTER AND THE KEYS
       ===================================================================== */

    private void handlers() {
        Kept.give(canvas.onMouseMovedProperty(), e -> {
            waitingPointer();
            hoverAt = new double[] { e.getX(), e.getY() };
            pointerAt = hoverAt;
            hoverShift = e.isShiftDown();
            requestDraw();
        });
        Kept.give(canvas.onMouseExitedProperty(), e -> {
            forgetPointer();
            hoverAt = null;
            pointerAt = null;
            hoverQuotes.leave();
            showIf(readout, false);
            if (card != null) Kept.give(card.visibleProperty(), false);
            if (overSide >= 0 || hoveredBlock >= 0) {
                overSide = overPlace = -1;
                hoveredBlock = -1;
                requestDraw();
            }
        });
        Kept.give(canvas.onMousePressedProperty(), e -> {
            if (replayRunsOnClick()) {      // (CM1) a replay's loaded move waits for this click
                e.consume();
                return;
            }
            // A second button pressed over the first starts the press again as its own: only its release ends it.
            pressed = true;
            hoverQuotes.leave();
            pointerAt = null;       // a press pans or boxes: no boat is named under it (WN7)
            pressButton = e.getButton();
            pressX = lastX = boxX = e.getX();
            pressY = lastY = boxY = e.getY();
            moved = 0;
            // A left drag that starts on an offer's free ground draws a box (MS1, Jerus: "drag and select"), as does Shift and
            // a drag from anywhere (0.7.137, B7); a left drag from anywhere else pans, and a right or middle drag always does -
            // even from an offer - where the offers are drawn to be picked (LandMap.pressBoxes()).
            boxing = pressButton == javafx.scene.input.MouseButton.PRIMARY && pressBoxes(e.getX(), e.getY(), e.isShiftDown());
            if (expanded) {
                canvas.requestFocus();
                Kept.give(canvas.cursorProperty(), boxing ? javafx.scene.Cursor.CROSSHAIR : javafx.scene.Cursor.OPEN_HAND);
            }
        });
        Kept.give(canvas.onMouseDraggedProperty(), e -> {
            if (!pressed) return;
            moved = Math.max(moved, Math.hypot(e.getX() - pressX, e.getY() - pressY));
            if (boxing) {
                boxX = e.getX();
                boxY = e.getY();
                if (card != null && moved >= CLICK_SLOP) Kept.give(card.visibleProperty(), false);
                requestDraw();
            } else if (expanded) {
                Kept.give(canvas.cursorProperty(), javafx.scene.Cursor.CLOSED_HAND);
                if (globe != null) {
                    globe.drag(lastX, lastY, e.getX(), e.getY());
                    follow();
                } else big.pan(e.getX() - lastX, e.getY() - lastY);
                requestDraw();
            }
            lastX = e.getX();
            lastY = e.getY();
        });
        Kept.give(canvas.onMouseReleasedProperty(), e -> {
            // Only the press's own button lets it go; and a right or middle press never clicks (MS1).
            if (!pressed || e.getButton() != pressButton) return;
            boolean primary = pressButton == javafx.scene.input.MouseButton.PRIMARY;
            boolean click = primary && moved < CLICK_SLOP, box = boxing && !click;
            pressed = false;
            boxing = false;
            // The cursor is read again for where the pointer is now.
            hoverAt = new double[] { e.getX(), e.getY() };
            pointerAt = hoverAt;
            hoverShift = e.isShiftDown();
            if (box) boxed(pressX, pressY, e.getX(), e.getY());
            else if (click) click(e.getX(), e.getY(), e.isShiftDown());
            else requestDraw();
        });
        Kept.give(canvas.onScrollProperty(), e -> {
            if (!expanded) return;
            double notches = e.getDeltaY() / 40.0;
            if (notches == 0) return;
            if (replayWheel(e.getX(), e.getY(), notches)) { e.consume(); return; }      // (TR1) a replay's wheel eases in
            if (globe != null) {
                globe.zoomNotches(e.getX(), e.getY(), notches);
                follow();
            } else big.zoomNotches(e.getX(), e.getY(), notches);
            if (card != null) Kept.give(card.visibleProperty(), false);
            requestDraw();
            e.consume();
        });
        canvas.setOnKeyPressed(e -> {
            if (!expanded) return;
            KeyCode k = e.getCode();
            double cx = big.width() / 2, cy = big.height() / 2;
            if (k == KeyCode.PLUS || k == KeyCode.EQUALS || k == KeyCode.ADD) zoomBig(cx, cy, 1);
            else if (k == KeyCode.MINUS || k == KeyCode.SUBTRACT) zoomBig(cx, cy, -1);
            else if (k == KeyCode.DIGIT0 || k == KeyCode.NUMPAD0) fitBig();
            else return;
            requestDraw();
            e.consume();
        });
    }

    /** The wheel's or + and -'s notches at a point of the expanded map: the globe's view on Earth, the plane's elsewhere. */
    private void zoomBig(double sx, double sy, double notches) {
        if (replayWheel(sx, sy, notches)) return;       // (TR1) a replay's + and - ease in
        if (globe != null) {
            globe.zoomNotches(sx, sy, notches);
            follow();
        } else big.zoomNotches(sx, sy, notches);
    }

    /**
     * The plot of the city's plane under a screen point as the map draws it - the plane's own frame, or on the globe the
     * camera's, where the plane is drawn (GlobeFrame.planeHolds()) - or null where there is none (the globe's ground
     * the plane does not draw, off the planet): what a click and a press read the ground under the pointer by.
     */
    private long[] plotAt(double sx, double sy) {
        double[] xy = plotXY(sx, sy);
        return xy == null ? null : new long[] { (long) Math.floor(xy[0]), (long) Math.floor(xy[1]) };
    }

    /** ...as the plane's own fractions of plots {x, y} (what a box's corners are read by: LandMap.plotBox()), or null where there is none. */
    private double[] plotXY(double sx, double sy) {
        if (onGlobe()) {
            double[] xy = new double[2];
            if (!globe.planeHolds(sx, sy) || !globe.plotAt(sx, sy, xy)) return null;
            return xy;
        }
        MapFrame f = frame();
        return new double[] { f.plotX(sx), f.plotY(sy) };
    }

    /**
     * The plots a box between two screen points covers (LandMap.plotBox()), its four corners read through plotXY() - the
     * plane's frame, or on the globe the camera where the plane is drawn, a corner it does not hold left out - or null where no
     * corner has a plot: what a release takes (Picks.addBox()) and the preview shows (Picks.boxBlocks()).
     */
    private long[] boxPlots(double sx0, double sy0, double sx1, double sy1) {
        double[] xs = new double[4], ys = new double[4];
        int n = 0;
        for (double[] c : new double[][] { { sx0, sy0 }, { sx1, sy0 }, { sx1, sy1 }, { sx0, sy1 } }) {
            double[] xy = plotXY(c[0], c[1]);
            if (xy == null) continue;
            xs[n] = xy[0];
            ys[n] = xy[1];
            n++;
        }
        return n == 0 ? null : LandMap.plotBox(java.util.Arrays.copyOf(xs, n), java.util.Arrays.copyOf(ys, n));
    }

    /**
     * Whether a left press at a screen point draws a box rather than pans (LND1-B): when buying tools are on,
     * over a pickable or picked block (never invisible standing offers), or Shift anywhere.
     */
    private boolean pressBoxes(double sx, double sy, boolean shift) {
        if (!expanded || !canPick()) return false;
        long[] at = plotAt(sx, sy);
        if (at == null) return shift;
        if (shift) return true;
        Game g = ui.game;
        CityLand land = g.getCityLand();
        if (land.ownsPlot(at[0], at[1])) return false;
        long key = LandMap.blockAt(g.getLandManager().getMarket().getLevel(), at[0], at[1]);
        return key >= 0 && (isBlockPicked(g, key) || isPickableForShape(g, key));
    }

    /**
     * A click on the main map (LND1-B): nation dots open their card on every page; plain ground reports buildings;
     * with Land office buying tools on, clicking a pickable square adds it and clicking a picked square drops it.
     */
    private void click(double sx, double sy, boolean shift) {
        // A nation's dot, or its land where the city's plane is not drawn (WN2): its card on every page.
        if (!shift && nationClick(sx, sy)) return;
        if (expanded && !landTools) {
            if (onBuilding != null) onBuilding.accept(buildingAt(sx, sy));
            return;
        }
        long[] at = plotAt(sx, sy);
        if (at == null) return;
        if (expanded && canPick()) {
            if (blockClick(at[0], at[1])) {
                requestDraw();
                return;
            }
        }
    }

    /**
     * A click on a free square while the Land office is open (LND1-B, REV-LND1-B #9): adds a pickable square
     * adjacent to the current shape (or on the city frontier when empty), or drops an already-picked square
     * only if the remaining squares stay a single connected shape touching the city.
     */
    private boolean blockClick(long x, long y) {
        Game g = ui.game;
        CityLand land = g.getCityLand();
        LandMarket market = g.getLandManager().getMarket();
        int level = market.getLevel();
        long key = LandMap.blockAt(level, x, y);
        if (key < 0 || land.ownsPlot(x, y)) return false;
        if (isBlockPicked(g, key)) {
            bought = null;
            if (!canDropBlock(g, key)) {
                shapeDropNote = "Drop an outer square first — removing that square would split your pick.";
                syncLandPanel();
                refreshHover();
                requestDraw();
                return true;
            }
            shapeDropNote = null;
            ui.landScreen.clearPickFunding();
            if (picks.blocks().contains(key)) {
                picks.toggleBlock(g, key);
            } else {
                // Square lies inside a standing offer absorbed by wholeOffers(): expand and drop just this square.
                Set<Long> remaining = new LinkedHashSet<>(pickedBlocks());
                remaining.remove(key);
                setPickedBlocks(g, remaining);
                return true;
            }
            onPickChanged();
            return true;
        }
        if (!isPickableForShape(g, key)) return false;
        shapeDropNote = null;
        bought = null;
        ui.landScreen.clearPickFunding();
        picks.toggleBlock(g, key);
        onPickChanged();
        return true;
    }

    /** True when adding {@code key} keeps the pick as a single 4-connected shape joined to the city (REV-LND1-B #9). */
    private boolean isPickableForShape(Game g, long key) {
        if (g == null || g.getCityLand() == null || key < 0) return false;
        if (!picks.pickable(g, key)) return false;
        Set<Long> cur = pickedBlocks();
        if (cur.isEmpty()) return true;
        long bx = LandMap.blockX(key), by = LandMap.blockY(key);
        return cur.contains(LandMap.blockKey(bx, by - 1))
                || cur.contains(LandMap.blockKey(bx, by + 1))
                || cur.contains(LandMap.blockKey(bx - 1, by))
                || cur.contains(LandMap.blockKey(bx + 1, by));
    }

    /** True when removing {@code key} leaves either an empty pick or one 4-connected component touching the city frontier. */
    private boolean canDropBlock(Game g, long key) {
        Set<Long> cur = pickedBlocks();
        if (!cur.contains(key)) return false;
        if (cur.size() <= 1) return true;
        Set<Long> rem = new LinkedHashSet<>(cur);
        rem.remove(key);
        if (!LandQuickPicks.isSingleConnected(rem)) return false;
        CityLand land = g.getCityLand();
        int level = picks.blocksLevel() >= 0 ? picks.blocksLevel() : g.getLandManager().getMarket().getLevel();
        for (long k : rem) {
            if (GridOffers.onFrontier(land.grid(), level, LandMap.blockX(k), LandMap.blockY(k))) return true;
        }
        return false;
    }

    /**
     * Collects the blocks inside {@code pb} that form ONE 4-connected shape with the current pick (or from the
     * frontier block nearest drag start when empty), preventing disconnected patches on drag (REV-LND1-B #9).
     */
    private List<Long> connectedBoxBlocks(Game g, long[] pb, double[] startPlot) {
        if (g == null || g.getCityLand() == null || pb == null) return List.of();
        CityLand land = g.getCityLand();
        LandGrid grid = land.grid();
        int level = g.getLandManager().getMarket().getLevel();
        long b = 1L << level, maxIdx = (World.SIDE >> level) - 1;
        long bx0 = Math.max(0, Math.floorDiv(pb[0], b)), bx1 = Math.min(maxIdx, Math.floorDiv(pb[2] - 1, b));
        long by0 = Math.max(0, Math.floorDiv(pb[1], b)), by1 = Math.min(maxIdx, Math.floorDiv(pb[3] - 1, b));
        Set<Long> cur = pickedBlocks();
        Set<Long> inBox = new LinkedHashSet<>();
        for (long by = by0; by <= by1 && inBox.size() < LandMap.BOX_BLOCKS_MOST; by++) {
            for (long bx = bx0; bx <= bx1 && inBox.size() < LandMap.BOX_BLOCKS_MOST; bx++) {
                if (grid.cover(level, bx, by) == LandGrid.ALL) continue;
                long k = LandMap.blockKey(bx, by);
                if (!cur.contains(k)) inBox.add(k);
            }
        }
        if (inBox.isEmpty()) return List.of();

        Set<Long> seen = new HashSet<>();
        java.util.ArrayDeque<Long> q = new java.util.ArrayDeque<>();
        if (!cur.isEmpty()) {
            for (long k : inBox) {
                long bx = LandMap.blockX(k), by = LandMap.blockY(k);
                if (cur.contains(LandMap.blockKey(bx, by - 1)) || cur.contains(LandMap.blockKey(bx, by + 1))
                        || cur.contains(LandMap.blockKey(bx - 1, by)) || cur.contains(LandMap.blockKey(bx + 1, by))) {
                    if (seen.add(k)) q.add(k);
                }
            }
        } else {
            long bestSeed = -1;
            double bestDist = Double.POSITIVE_INFINITY;
            double sx = startPlot != null ? startPlot[0] / b : (bx0 + bx1) * 0.5;
            double sy = startPlot != null ? startPlot[1] / b : (by0 + by1) * 0.5;
            for (long k : inBox) {
                long bx = LandMap.blockX(k), by = LandMap.blockY(k);
                if (!GridOffers.onFrontier(grid, level, bx, by)) continue;
                double d = Math.hypot((bx + 0.5) - sx, (by + 0.5) - sy);
                if (bestSeed < 0 || d < bestDist - 1e-9 || (Math.abs(d - bestDist) <= 1e-9 && k < bestSeed)) {
                    bestSeed = k;
                    bestDist = d;
                }
            }
            if (bestSeed >= 0 && seen.add(bestSeed)) q.add(bestSeed);
        }

        List<Long> out = new ArrayList<>();
        while (!q.isEmpty() && cur.size() + out.size() < LandMap.BOX_BLOCKS_MOST) {
            long k = q.poll();
            out.add(k);
            long bx = LandMap.blockX(k), by = LandMap.blockY(k);
            for (long n : new long[] {
                    LandMap.blockKey(bx, by - 1), LandMap.blockKey(bx + 1, by),
                    LandMap.blockKey(bx, by + 1), LandMap.blockKey(bx - 1, by) }) {
                if (inBox.contains(n) && seen.add(n)) q.add(n);
            }
        }
        return out;
    }

    /** What the pointer is over: the hovered pickable square and the hover card. */
    private void hover(double sx, double sy) {
        quoteUsed = false;
        try { hoverHere(sx, sy); }
        finally { if (!quoteUsed) hoverQuotes.leave(); }
    }

    private void hoverHere(double sx, double sy) {
        if (onGlobe()) {
            globeHover(sx, sy);
            return;
        }
        MapFrame f = frame();
        Game g = ui.game;
        CityLand land = g.getCityLand();
        LandMarket market = g.getLandManager().getMarket();
        long x = (long) Math.floor(f.plotX(sx)), y = (long) Math.floor(f.plotY(sy));
        long hoverKey = -1;
        boolean canBox = false;
        if (canPick()) {
            long k = LandMap.blockAt(market.getLevel(), x, y);
            if (k >= 0 && !land.ownsPlot(x, y) && (isBlockPicked(g, k) || isPickableForShape(g, k))) {
                hoverKey = k;
                canBox = true;
            }
        }
        if (hoverKey != hoveredBlock) {
            hoveredBlock = hoverKey;
            dirty = true;
        }
        cursorFor(canBox);
        LandReads.Point ground = point(land, x, y);
        if (ground == null) {
            waitingPointer();
            return;
        }
        LandMap.Pick p = LandMap.pick(land, null, x, y, ground.ground());
        String what = null;
        long tx = Math.floorDiv(x, World.TILE), ty = Math.floorDiv(y, World.TILE);
        if (tiles != null && f.level() == MapFrame.L0 && tiles.ready(tx, ty) && !tiles.groundAway(tx, ty)) {
            long stamp = tiles.input(tx, ty, in);
            TilePainter.Painted painted = tiles.painted(tx, ty, in, stamp);
            TilePainter.Input pin = tiles.paintedInput(tx, ty);
            int plot = (int) ((y - ty * World.TILE) * World.TILE + (x - tx * World.TILE));
            what = LandMap.plotWords(pin == null ? in : pin, painted, plot, this::nameOf);
        }
        if (!expanded) {
            String island = ground.islandWords(ui.game.getLandManager().getLandmasses(), p);
            readout.setText(LandMap.ownerWords(land, p) + " · " + (what != null ? what : ground.groundWords())
                    + (island == null ? "" : " · " + island));
            showIf(readout, true);
            return;
        }
        List<String> lines = new ArrayList<>();
        if (what != null) lines.add(what);
        lines.addAll(ground.words(land, null, ui.game.getLandManager().getLandmasses(), x, y, CARD_FIELDS, ui.game.getMoneyReform()));
        if (!landTools && what != null && buildingAt(sx, sy) != null) lines.add(NationsMap.CLICK_FOR_CARD);
        if (canPick()) {
            List<String> pickedGround = groundLines(x, y);
            if (pickedGround != null) groundInto(lines, pickedGround);
        }
        showCard(lines, sx, sy, f.width(), f.height());
    }

    /**
     * The cursor says what a left press would do (MS1, BL1): the crosshair over a pickable or picked square
     * (or anywhere with Shift held while buying tools are on), open hand where it would pan.
     */
    private void cursorFor(boolean boxHere) {
        if (pressed) return;
        Kept.give(canvas.cursorProperty(), !expanded ? javafx.scene.Cursor.DEFAULT
                : canPick() && (boxHere || hoverShift) ? javafx.scene.Cursor.CROSSHAIR : javafx.scene.Cursor.OPEN_HAND);
    }

    /** The hover card's last line over an offer on the expanded map (kept for hint styling). */
    static final String CLICK_TO_BUY = "Click to buy it here";

    /** Whether a hover card's line is the blue last line telling the player what a click does. */
    private static boolean isHint(String line) {
        return CLICK_TO_BUY.equals(line) || LandMap.CLICK_TO_PICK.equals(line) || CLICK_TO_DROP.equals(line)
                || CLICK_TO_DROP_PRICING.equals(line) || CLICK_TO_ADD.equals(line) || NationsMap.CLICK_FOR_CARD.equals(line);
    }

    /** The expanded map's hover card: clamped clear of both the left panel and the right needs sidebar. */
    private void showCard(List<String> lines, double sx, double sy, double vw, double vh) {
        vw = Math.min(vw, cardsWidth());
        if (lines.isEmpty()) {
            Kept.give(card.visibleProperty(), false);
            return;
        }
        card.getChildren().clear();
        for (int i = 0; i < lines.size(); i++) {
            Label l = new Label(lines.get(i));
            l.setStyle(i == 0 ? Palette.strong(Palette.SIZE_BODY, Palette.TEXT)
                    : isHint(lines.get(i)) ? Palette.strong(Palette.SIZE_LABEL, Palette.ACCENT_LIGHT)
                    : Palette.words(Palette.SIZE_LABEL, Palette.TEXT_LABEL));
            card.getChildren().add(l);
        }
        card.applyCss();
        card.autosize();
        double cw = card.prefWidth(-1), ch = card.prefHeight(-1);
        double minLeft = besideLeft + 10;
        double left = sx + 14, top = sy + 14;
        if (left + cw > vw - 10) left = Math.max(minLeft, Math.min(sx - cw - 14, vw - cw - 10));
        if (left < minLeft) left = minLeft;
        if (top + ch > vh - 10) top = Math.max(10, vh - ch - 10);
        card.setTranslateX(left);
        card.setTranslateY(top);
        Kept.give(card.visibleProperty(), true);
    }

    /** The most fields a hover card lists: 3 (LandMap.CARD_FIELDS since 0.7.135). */
    static final int CARD_FIELDS = LandMap.CARD_FIELDS;

    /** A model building's name, by its type id: the catalogue's. */
    private String nameOf(int id) {
        BuildingsTemplate t = ui.game.getBuildingManager().getTemplate(id);
        return t == null ? null : t.getName();
    }

    /* =====================================================================
       BUYING FROM THE MAP (0.7.137, batch M6; docs/studies/spec-earth.md 3)

       Jerus (2026-10-08): "click brings up menu, and to issue bond if
       doesnt have cash"; "you should be able to drag and select in the map
       to buy all the land parcel or specific ones". On the expanded map,
       where the offers are drawn to be picked - the plane at every scale,
       and on Earth the globe's GROUND tier, not its PICTURE tier, which
       draws none (canPick()) - a click on an offer opens its card beside it
       (B1), shift adds one or drops it (B3), Shift and a drag draws a box
       that takes every offer whose free ground it meets (B7:
       LandMap.boxPicks(), through the plane's frame or the globe's camera),
       and "Select every offer" or Ctrl+A takes them all. Only listed offers
       (B4). The card is the land office's (LandScreen.mapCardNode()), its
       figures LandMap.card()'s, which MapCheck 14 holds against the office's
       rows. Buy, or Enter (B2), buys them as the office's Buy does
       (LandScreen.buyOrFund()): the office drawn again under the map, which
       stays. Short, the card's bond is the funding page's first offer
       (LandScreen.offers()), issued, then bought on; "All the ways to pay"
       opens the funding page, which comes back to the map at the view it
       left (B5, back()). Bought, the card becomes the receipt by the ground,
       the place's next offer drawn NEW and the head's cash moved. The picks
       are the view's (LandMap.Picks): a month, a load and a collapse drop
       them. Esc closes the card, a second Esc the map. The small map in the
       office stays as it was (B6).
       ===================================================================== */

    /**
     * A purchase from the card: the offers and drafts found listed when it was asked for, their places ({side, place, 1 for a
     * draft or 0} each - a draft's place is where its middle lies, which no "next ground" line is about), the card's title for
     * them (LandMap.pickTitle()), the ground they stand on, in plots, and that ground's edge as runs (LandMap.freeOutline(),
     * worked out before the purchase made it the city's): outlined while the receipt stands (BL1).
     */
    record Bought(List<Integer> ids, List<int[]> places, String title, double[] at, double[][] edge) { }

    /** The card stands off its offer's box by this many pixels: 14, as the hover card stands off the pointer (showCard()). */
    static final double CARD_GAP = 14;

    /** ...and at least this far inside the view: 10, the hover card's (showCard()). */
    static final double CARD_MARGIN = 10;

    /** The box's fill (B7), the offers' pink at this alpha: 0.12 (star M6) - under the lit offer's 0.34 and the picked one's 0.22 (overlays()), so the offers under the box read through it. */
    static final double BOX_FILL_ALPHA = 0.12;

    /** Whether the offers are drawn to be picked where the expanded map looks (star M6; with the land office's tools only, UX2: the plain ground picks nothing): on the plane at every scale, and on Earth in the globe's GROUND tier, where globeOffers() draws them - not its PICTURE tier, which draws none. */
    private boolean canPick() { return expanded && landTools && offersDrawn(); }

    /** Whether the offers are drawn where the map is now: not on the globe's picture, whose plots are under a pixel. */
    boolean offersDrawn() { return globe == null || globe.tier() != GlobeFrame.PICTURE; }

    /** The buy card over the map, shown or not, and the offers it is for (UX18: MapHooksCheck 14 reads them, buying from the map staying where placing on it went). */
    javafx.scene.Node buyCard() { return buyBox; }
    List<Integer> buyCardOffers() { return picks.live(ui.game); }

    /** A plot of the city's plane on the screen, as the expanded map draws it now: through the globe's camera, or the plane's frame. */
    private LandMap.ToScreen toScreen() {
        if (onGlobe()) {
            GlobeFrame view = globe;
            return view::screenOfPlot;
        }
        return LandMap.onScreen(frame());
    }

    /** An offer's box in plots, {x0, y0, x1, y1}. */
    private static double[] box(LandParcel p) {
        return new double[] { p.getX0(), p.getY0(), p.getX1(), p.getY1() };
    }

    /** ...and the bounds of several, or null with none. */
    private static double[] bounds(List<LandParcel> ps) {
        if (ps.isEmpty()) return null;
        double[] b = box(ps.get(0));
        for (LandParcel p : ps) {
            b[0] = Math.min(b[0], p.getX0());
            b[1] = Math.min(b[1], p.getY0());
            b[2] = Math.max(b[2], p.getX1());
            b[3] = Math.max(b[3], p.getY1());
        }
        return b;
    }

    /** The listed offers among these ids, in their order. */
    private List<LandParcel> listed(List<Integer> ids) {
        LandMarket market = ui.game.getLandManager().getMarket();
        List<LandParcel> out = new ArrayList<>();
        for (int id : ids) {
            LandParcel p = market.find(id);
            if (p != null) out.add(p);
        }
        return out;
    }

    /** A drag let go (B7, MS1, BL1, LND1-B, REV-LND1-B #9): adds one connected component of blocks covered by the box. */
    private void boxed(double x0, double y0, double x1, double y1) {
        Game g = ui.game;
        long[] pb = boxPlots(x0, y0, x1, y1);
        List<Long> added = connectedBoxBlocks(g, pb, plotXY(x0, y0));
        if (!added.isEmpty()) {
            shapeDropNote = null;
            bought = null;
            ui.landScreen.clearPickFunding();
            Set<Long> union = new LinkedHashSet<>(pickedBlocks());
            union.addAll(added);
            setPickedBlocks(g, union);
            return;
        }
        requestDraw();
    }

    /* ----- (LND1-B) Quick picks, unified block set, and Land office panel sync ----- */

    /** All currently picked block keys at the market's block level, including any standing offer absorbed by wholeOffers(). */
    Set<Long> pickedBlocks() {
        Game g = ui.game;
        if (g == null || g.getCityLand() == null) return Set.of();
        LinkedHashSet<Long> out = new LinkedHashSet<>(picks.blocks());
        List<Integer> ids = picks.live(g);
        if (!ids.isEmpty()) {
            CityLand land = g.getCityLand();
            LandMarket market = g.getLandManager().getMarket();
            int level = picks.blocksLevel() >= 0 ? picks.blocksLevel() : market.getLevel();
            for (int id : ids) {
                if (id <= 0) continue;
                LandParcel o = market.find(id);
                if (o != null) out.addAll(LandQuickPicks.parcelBlocks(land, o, level));
            }
        }
        return out;
    }

    private boolean isBlockPicked(Game g, long key) {
        if (picks.blocks().contains(key)) return true;
        List<Integer> ids = picks.live(g);
        if (ids.isEmpty()) return false;
        CityLand land = g.getCityLand();
        LandMarket market = g.getLandManager().getMarket();
        int level = picks.blocksLevel() >= 0 ? picks.blocksLevel() : market.getLevel();
        for (int id : ids) {
            if (id <= 0) continue;
            LandParcel o = market.find(id);
            if (o != null && LandQuickPicks.parcelBlocks(land, o, level).contains(key)) return true;
        }
        return false;
    }

    /** Replaces the current pick with the connected blocks in {@code wanted}, using merged rectangles so Earth queues one draft. */
    private void setPickedBlocks(Game g, java.util.Collection<Long> wanted) {
        picks.clear();
        bought = null;
        if (wanted != null && !wanted.isEmpty() && g != null && g.getCityLand() != null) {
            int level = g.getLandManager().getMarket().getLevel();
            List<long[]> remaining = new ArrayList<>(LandMap.rectangles(new LinkedHashSet<>(wanted), level));
            while (!remaining.isEmpty()) {
                boolean progressed = false;
                for (java.util.Iterator<long[]> it = remaining.iterator(); it.hasNext(); ) {
                    long[] r = it.next();
                    if (picks.addBox(g, r[0], r[1], r[2], r[3]) > 0) {
                        it.remove();
                        progressed = true;
                    }
                }
                if (!progressed) break;
            }
        }
        onPickChanged();
        requestDraw();
    }

    /** Lays a "Pick it for me" patch onto the main map and frames/zooms onto it if hidden, offscreen, or on globe PICTURE tier (REV-LND1-B #10, #11). */
    void applyQuickPick(LandQuickPicks.Pick pick) {
        Game g = ui.game;
        if (!landTools() || g == null || pick == null || pick.blocks().isEmpty()) return;
        shapeDropNote = null;
        ui.landScreen.clearPickFunding();
        setPickedBlocks(g, pick.blocks());
        framePickOnMap();
    }

    /** Frames the active pick inside the visible map area beside the panel, zooming in from globe PICTURE tier or far side when needed (REV-LND1-B #11). */
    void framePickOnMap() {
        Game g = ui.game;
        if (g == null || g.getCityLand() == null || !expanded || big == null) return;
        CityLand land = g.getCityLand();
        int level = picks.blocksLevel() >= 0 ? picks.blocksLevel() : g.getLandManager().getMarket().getLevel();
        Set<Long> cur = pickedBlocks();
        double x0 = Double.MAX_VALUE, y0 = Double.MAX_VALUE, x1 = -Double.MAX_VALUE, y1 = -Double.MAX_VALUE;
        for (long k : cur) {
            long[] r = LandMap.blockRect(level, k);
            x0 = Math.min(x0, r[0]); y0 = Math.min(y0, r[1]);
            x1 = Math.max(x1, r[2]); y1 = Math.max(y1, r[3]);
        }
        if (x0 > x1) return;
        double cx = (x0 + x1) * 0.5, cy = (y0 + y1) * 0.5;
        double bw = Math.max(1.0, x1 - x0), bh = Math.max(1.0, y1 - y0);

        double visLeft = besideLeft + 48;
        double visRight = Math.max(visLeft + 120, cardsWidth() - 48);
        double visTop = 64;
        double visBot = Math.max(visTop + 120, canvas.getHeight() - 48);
        double visW = visRight - visLeft, visH = visBot - visTop;
        double targetX = (visLeft + visRight) * 0.5, targetY = (visTop + visBot) * 0.5;

        boolean editable = offersDrawn();
        double[] pt = editable ? toScreen().at(cx, cy) : null;
        double[] sb = editable ? screenBox(new double[] { x0, y0, x1, y1 }) : null;
        boolean wellFramed = editable && pt != null && sb != null
                && sb[0] >= visLeft && sb[2] <= visRight && sb[1] >= visTop && sb[3] <= visBot
                && (sb[2] - sb[0] >= 24 || sb[3] - sb[1] >= 24);
        if (wellFramed) return;

        // Minimum scale guarantees editable PLANE tier (never PICTURE) and legible shape; fit scale keeps shape within ~45% of open map.
        double minEditScale = Math.max(36.0 / Math.max(bw, bh), 1.5 / GlobeFrame.HANDOFF_PLOTS);
        double fitScale = Math.min(visW * 0.45 / bw, visH * 0.45 / bh);
        double curScale = big.scale();
        double targetScale = editable && curScale >= minEditScale * 0.7 && curScale <= fitScale * 1.6
                ? curScale
                : Math.max(minEditScale, Math.min(fitScale, 4.0));
        double shiftX = (targetX - canvas.getWidth() * 0.5) / targetScale;
        double shiftY = (targetY - canvas.getHeight() * 0.5) / targetScale;
        lookAt(cx - shiftX, cy - shiftY, targetScale);
        syncLandPanel();
    }

    /** Up to three compact dry-land quick picks (geometry measured off FX on Earth via QUICK_PICKS, then repriced & re-ranked live on FX with zero Earth I/O; REV-LND1-B r2 #1). Null while pending or failed on Earth. */
    List<LandQuickPicks.Pick> quickPicks() {
        Game g = ui.game;
        if (g == null || g.getCityLand() == null) return List.of();
        LandManager lm = g.getLandManager();
        LandMarket market = lm.getMarket();
        CityLand land = g.getCityLand();
        Landmasses lms = lm.getLandmasses();
        int home = lms == null ? 0 : lms.home();
        Set<Integer> linked = LandQuickPicks.linkedIdsOf(lm);
        long oHash = standingOffersHash(market.getListing());
        QuickPickKey key = new QuickPickKey(g, land.key(), land.stamp(), market.getLevel(), linked,
                market.getNextOfferId(), oHash, market.getSellers());
        LandQuickPicks.Plan plan;
        if (!land.key().earth()) {
            if (!key.equals(genQuickKey) || genQuickPlan == null) {
                genQuickKey = key;
                genQuickPlan = LandQuickPicks.search(lm);
            }
            plan = genQuickPlan;
        } else {
            plan = quickPickRead.get(key, () -> {
                CityLand copy = land.copy();
                LandMarket.Quoter quoter = market.quoter();
                int level = market.getLevel();
                double linkedBuildable = lm.getLinkedBuildableDrySqFt();
                // REV-LND1-B #12: immutable OfferSnap snapshot on FX so worker never touches live LandParcel fields.
                List<LandQuickPicks.OfferSnap> offers = LandQuickPicks.OfferSnap.snapshot(market.getListing());
                return () -> LandQuickPicks.search(copy, quoter, level, linkedBuildable, home, linked, offers);
            });
        }
        if (plan == null) return null;
        int curMonth = g.getMonth();
        long groundBits = Double.doubleToLongBits(market.getGroundUsdPerSqFt());
        long usBits = Double.doubleToLongBits(market.getUsPriceLevel());
        if (plan != resolvedQuickPlan || curMonth != resolvedQuickMonth
                || groundBits != resolvedQuickGroundBits || usBits != resolvedQuickUsBits) {
            resolvedQuickPicks = LandQuickPicks.select(plan, market);
            resolvedQuickPlan = plan;
            resolvedQuickMonth = curMonth;
            resolvedQuickGroundBits = groundBits;
            resolvedQuickUsBits = usBits;
        }
        return resolvedQuickPicks;
    }

    private static long standingOffersHash(List<LandParcel> listing) {
        long h = 1125899906842597L;
        if (listing != null) {
            for (LandParcel p : listing) {
                if (p == null) continue;
                h = h * 31 + p.getId();
                h = h * 31 + p.getX0();
                h = h * 31 + p.getY0();
                h = h * 31 + p.getX1();
                h = h * 31 + p.getY1();
                h = h * 31 + Double.doubleToLongBits(p.getPriceUsd());
            }
        }
        return h;
    }

    boolean quickPicksPending() { return quickPickRead.pending(); }
    boolean quickPicksFailed() { return quickPickRead.failed(); }
    boolean pickFieldsFailed() { return offerRead.failed(); }

    void retryQuickPicks() {
        quickPickRead.retryFailed();
        syncLandPanel();
        requestDraw();
    }

    void retryOfferRead() {
        offerRead.retryFailed();
        showBuyCard();
        syncLandPanel();
        requestDraw();
    }

    private void quickPicksReady() {
        // REV-LND1-B #15: sync panel even on failure so "Finding dry land…" switches to failure + Retry without auto-retrying.
        syncLandPanel();
        requestDraw();
    }

    private void offersReady() {
        // REV-LND1-B #15: sync panel even on failure so "Reading ground…" switches to failure + Retry without auto-retrying.
        if (!offerRead.failed()) showBuyCard();
        syncLandPanel();
        requestDraw();
    }

    List<Integer> pickIds() { return ui.game == null ? List.of() : picks.live(ui.game); }
    boolean pickPricing() { return picks.pricing(); }
    boolean hasPick() { return ui.game != null && (picks.pricing() || !picks.blocks().isEmpty() || !picks.live(ui.game).isEmpty()); }
    String pickDropNote() { return shapeDropNote != null ? shapeDropNote : picks.dropNote(); }
    LandReads.Offers pickFields(List<Integer> ids) { return ids == null || ids.isEmpty() ? null : offerFields(ids); }

    /** Refreshes the stationary pointer's hover card after pick state changes (REV-LND1-B #13). */
    private void refreshHover() {
        if (pointerAt != null && expanded) {
            hoverAt = pointerAt;
            wake();
        }
    }

    void clearPick() {
        picks.clear();
        bought = null;
        shapeDropNote = null;
        lastPickTagBox = null;
        if (ui.landScreen != null) ui.landScreen.clearPickFunding();
        hideBuyCard();
        refreshHover();
        syncLandPanel();
        requestDraw();
    }

    void afterPurchase() {
        picks.clear();
        bought = null;
        shapeDropNote = null;
        lastPickTagBox = null;
        rings = List.of();
        receiptShown = false;
        hoveredBlock = -1;
        hideBuyCard();
        refreshHover();
        requestDraw();
    }

    /** After a partial purchase, keeps the unbought squares selected rather than wiping the pick (REV-LND1-B #2). */
    void afterPartialPurchase() {
        bought = null;
        shapeDropNote = null;
        receiptShown = false;
        hoveredBlock = -1;
        showBuyCard();
        refreshHover();
        requestDraw();
    }

    /** Updates deposit rings, warms Earth purchase ground, refreshes stationary hover, and syncs the panel (LND1-B, REV-LND1-B #3, #13). */
    private void onPickChanged() {
        if (ui.landScreen != null) ui.landScreen.clearPickFundingIfMismatch();
        showBuyCard();
        syncLandPanel();
        refreshHover();
    }

    private void syncLandPanel() {
        if (ui.game != null && officeShown() && !ui.landScreen.zoningTab) ui.landScreen.syncPick();
    }

    /** Updates deposit rings and warms Earth purchase data for the active pick (no floating buyBox popup since LND1-B). */
    private void showBuyCard() {
        if (ui.game == null) return;
        List<Integer> ids = picks.live(ui.game);
        if (picks.pricing()) {
            receiptShown = false;
            cardFor = cardKey(ids);
            hideNationCard();
            rings = List.of();
            if (buyBox != null) {
                buyBox.getChildren().clear();
                Kept.give(buyBox.visibleProperty(), false);
            }
            return;
        }
        if (ids.isEmpty()) {
            hideBuyCard();
            return;
        }
        LandReads.Offers fields = offerFields(ids);
        receiptShown = false;
        cardFor = cardKey(ids);
        hideNationCard();
        rings = fields == null ? List.of() : fields.rings();
        if (buyBox != null) {
            buyBox.getChildren().clear();
            Kept.give(buyBox.visibleProperty(), false);
        }
    }

    /** Drawing and Enter must use the same complete answer for the current selection (MWT2). */
    private LandReads.Offers offerFields(List<Integer> ids) {
        CityLand land = ui.game.getCityLand();
        return !land.key().earth() ? landReads(land).offers(land, listed(ids))
                : offerRead.get(readKey(new OfferRead(ui.game.getLandManager().getMarket().getNextOfferId(), List.copyOf(ids))), () -> {
            CityLand copy = land.copy();
            List<LandParcel> parcels = List.copyOf(listed(ids));
            List<LandReads.Purchase.Ground> ground = purchaseGround();
            LandReads reader = landReads(land);
            return () -> reader.preparePurchase(copy, ground, purchaseReads, () -> reader.offers(copy, parcels));
        });
    }

    /** The whole shelf for Best N, and every current draft for the offer card and its funding. */
    private List<LandReads.Purchase.Ground> purchaseGround() {
        LandMarket market = ui.game.getLandManager().getMarket();
        return java.util.stream.Stream.concat(market.getListing().stream(), market.getDrafts().stream())
                .map(LandReads.Purchase.Ground::new).toList();
    }

    int buyParcels(List<Integer> ids) {
        Game game = ui.game;
        int in = Kept.gesture();   // the money of the gesture that bought (REV-CUR1 delta 7, Game.Gated)
        return purchaseReads.buy(game.getCityLand().key(), () -> game.buyLandParcels(in, ids));
    }

    boolean officePurchaseReady() {
        return officeShelf == null || officeShelf.equals(warmedShelf);
    }

    /** A clock month can land between the last office draw and a press. */
    boolean liveOfficePurchaseReady() {
        CityLand land = ui.game.getCityLand();
        return !land.key().earth() || warmedShelf != null && warmedShelf.land() == land
                && warmedShelf.stamp() == land.stamp()
                && warmedShelf.listing() == ui.game.getLandManager().getMarket().getNextOfferId();
    }

    /**
     * The office's rows' sites by type, one map per offer in their order, or null while the worker reads them (MWT2): every
     * redraw that draws an offer row - a click on the map, the panel's, the wide page's, the one after a purchase - takes them
     * here, so none reads the Earth's file on the screen's thread. A generated world reads no file and answers at once.
     */
    List<java.util.Map<Resource, long[]>> rowTypes(List<LandParcel> offers) {
        CityLand land = ui.game.getCityLand();
        List<LandParcel> parcels = List.copyOf(offers);
        if (!land.key().earth()) {
            officeShelf = null;
            return landReads(land).types(land, parcels);
        }
        LandMarket market = ui.game.getLandManager().getMarket();
        if (parcels.isEmpty() && market.getListing().isEmpty() && market.getDrafts().isEmpty()) {
            officeShelf = null;
            return List.of();
        }
        List<Integer> ids = new ArrayList<>();
        for (LandParcel p : parcels) ids.add(p.getId());
        int listing = market.getNextOfferId();
        ReadKey key = readKey(new RowRead(listing, List.copyOf(ids)));
        officeShelf = new PurchaseShelf(land, key.stamp(), listing);
        rowRead.retryFailed();
        List<java.util.Map<Resource, long[]>> types = rowRead.get(key, () -> {
            CityLand copy = land.copy();
            List<LandReads.Purchase.Ground> ground = purchaseGround();
            LandReads reader = landReads(land);
            return () -> reader.preparePurchase(copy, ground, purchaseReads, () -> reader.types(copy, parcels));
        });
        if (types != null) warmedShelf = officeShelf;
        return types;
    }

    /** The card put away. */
    private void hideBuyCard() {
        offerRead.forget();
        cardFor = null;
        rings = List.of();
        receiptShown = false;
        if (buyBox == null) return;
        buyBox.getChildren().clear();
        Kept.give(buyBox.visibleProperty(), false);
    }

    /** What the card was drawn from: the picks, the toggle, the cash and the vault, the month, the listing, tier and async read state. */
    private String cardKey(List<Integer> ids) {
        Game g = ui.game;
        return ids + "|" + picks.pricing() + "|" + offersDrawn() + "|" + g.isLandPaidFromVault() + "|" + g.getCash() + "|" + g.getForeignAccounts().getReservesUsd() + "|"
                + g.getMonth() + "|" + g.getLandManager().getMarket().getNextOfferId() + "|" + offerRead.pending() + "|" + offerRead.failed();
    }

    /** Keeps the active pick, single-connected shape invariant, deposit rings, hover card, and Land office panel in sync. */
    private void syncCard() {
        Game g = ui.game;
        if (g == null) return;
        if (landTools && !picks.pricing()) {
            Set<Long> cur = pickedBlocks();
            if (cur.size() > 1 && !LandQuickPicks.isSingleConnected(cur)) {
                Set<Long> kept = largestConnectedComponent(g, cur);
                shapeDropNote = "Some squares were dropped to keep one connected shape.";
                setPickedBlocks(g, kept);
                return;
            }
        }
        List<Integer> ids = picks.live(g);
        String key = cardKey(ids) + "|" + pickDropNote();
        if (!key.equals(panelSyncFor)) {
            panelSyncFor = key;
            showBuyCard();
            syncLandPanel();
            refreshHover();
            dirty = true;
        }
    }

    private Set<Long> largestConnectedComponent(Game g, Set<Long> blocks) {
        CityLand land = g.getCityLand();
        int level = picks.blocksLevel() >= 0 ? picks.blocksLevel() : g.getLandManager().getMarket().getLevel();
        Set<Long> visited = new HashSet<>();
        Set<Long> best = Set.of();
        for (long start : blocks) {
            if (!visited.add(start)) continue;
            Set<Long> comp = new LinkedHashSet<>();
            java.util.ArrayDeque<Long> q = new java.util.ArrayDeque<>();
            q.add(start);
            boolean touchesCity = false;
            while (!q.isEmpty()) {
                long k = q.poll();
                comp.add(k);
                long bx = LandMap.blockX(k), by = LandMap.blockY(k);
                if (GridOffers.onFrontier(land.grid(), level, bx, by)) touchesCity = true;
                for (long n : new long[] {
                        LandMap.blockKey(bx, by - 1), LandMap.blockKey(bx + 1, by),
                        LandMap.blockKey(bx, by + 1), LandMap.blockKey(bx - 1, by) }) {
                    if (blocks.contains(n) && visited.add(n)) q.add(n);
                }
            }
            if (touchesCity && comp.size() > best.size()) best = comp;
        }
        return best;
    }

    /** The card sized to what it says, then placed (kept empty since LND1-B). */
    private void layoutBuyCard() { }

    /** Kept as no-op since LND1-B moved Your pick into the Land office panel. */
    private void placeBuyCard() { }

    /** A box of plots on the screen, {x0, y0, x1, y1} round its corners as drawn now, or null when none is seen. */
    private double[] screenBox(double[] b) {
        LandMap.ToScreen at = toScreen();
        double x0 = Double.MAX_VALUE, y0 = Double.MAX_VALUE, x1 = -Double.MAX_VALUE, y1 = -Double.MAX_VALUE;
        boolean any = false;
        for (double[] c : new double[][] { { b[0], b[1] }, { b[2], b[1] }, { b[2], b[3] }, { b[0], b[3] } }) {
            double[] p = at.at(c[0], c[1]);
            if (p == null) continue;
            any = true;
            x0 = Math.min(x0, p[0]);
            y0 = Math.min(y0, p[1]);
            x1 = Math.max(x1, p[0]);
            y1 = Math.max(y1, p[1]);
        }
        return any ? new double[] { x0, y0, x1, y1 } : null;
    }

    /** The active pick's deposit sites, ringed wherever they lie (board 7): each a ring in its resource's colour on a dark halo. */
    private void drawRings(GraphicsContext gc) {
        if (rings.isEmpty() || !landTools || !hasPick()) return;
        for (double[] q : rings) {
            double[] s = screenBox(q);
            if (s == null) continue;
            double cx = (s[0] + s[2]) / 2, cy = (s[1] + s[3]) / 2;
            double r = Math.max(RING_PX, Math.hypot(s[2] - s[0], s[3] - s[1]) / 2);
            if (cx + r < 0 || cy + r < 0 || cx - r > canvas.getWidth() || cy - r > canvas.getHeight()) continue;
            gc.setStroke(Color.rgb(11, 17, 24, 0.85));
            gc.setLineWidth(3.5);
            gc.strokeOval(cx - r, cy - r, 2 * r, 2 * r);
            gc.setStroke(colour((int) (long) q[4]));
            gc.setLineWidth(1.5);
            gc.strokeOval(cx - r, cy - r, 2 * r, 2 * r);
        }
    }

    /** The box Shift and a drag draws (B7): the offers' pink, faint inside, dashed round. */
    private void drawBox(GraphicsContext gc) {
        if (!boxing || moved < CLICK_SLOP) return;
        double x = Math.min(pressX, boxX), y = Math.min(pressY, boxY), w = Math.abs(boxX - pressX), h = Math.abs(boxY - pressY);
        gc.setFill(Color.web(OFFER_EDGE, BOX_FILL_ALPHA));
        gc.fillRect(x, y, w, h);
        gc.setStroke(Color.web(OFFER_EDGE, 0.95));
        gc.setLineWidth(1);
        gc.setLineDashes(5, 4);
        gc.strokeRect(Math.floor(x) + 0.5, Math.floor(y) + 0.5, Math.floor(w), Math.floor(h));
        gc.setLineDashes((double[]) null);
    }

    /** The card's ×, Esc, a click off the offers: no picks, no card. */
    void closeCard() {
        picks.clear();
        bought = null;
        hideBuyCard();
        hideNationCard();
        requestDraw();
    }

    /** A chip's × on a card of several: that one dropped. */
    void dropPick(int id) {
        picks.drop(id);
        showBuyCard();
        requestDraw();
    }

    /** The "Your ground" chip's ×: every draft of the picked blocks dropped, which drops the blocks they were cut from - one chip for all of them, as the card names them as one (blocks that joined through them go too, said in the head). */
    void dropGround(List<Integer> drafts) {
        for (int id : drafts) picks.drop(id);
        showBuyCard();
        requestDraw();
    }

    /** The toggle moved on the panel: redraw the pick tag in the other currency. */
    void paidOtherwise() {
        requestDraw();
    }

    /** What a purchase from the card is of, asked for now. */
    private Bought boughtOf(List<Integer> ids) {
        List<LandParcel> ps = listed(ids);
        List<Integer> found = new ArrayList<>();
        List<int[]> places = new ArrayList<>();
        for (LandParcel p : ps) {
            found.add(p.getId());
            places.add(new int[] { p.getSide(), p.getPlace(), p.getId() < 0 ? 1 : 0 });
        }
        Game g = ui.game;
        return new Bought(found, places, LandMap.pickTitle(ps, g.getLandManager().getMarket().getLevel()), bounds(ps),
                ps.isEmpty() ? null : LandMap.freeOutline(g.getCityLand(), ps));
    }

    /** The card's Buy, or Enter (B2): the offers bought as the office's Buy buys them (LandScreen.buyOrFund()) - the office drawn again under the map, which stays - and the receipt by the ground; short after all, the funding page, which comes back here. */
    void buy(List<Integer> ids) {
        bought = boughtOf(ids);
        backFromFunding = true;
        ui.landScreen.buyOrFund(ids);
        if (landTools && officeShown()) {
            backFromFunding = false;
            showBought();
        } else if (landTools) {
            toPage();
        }
    }

    /** The card's bond or note (B1): issued as the funding page issues it, the offers bought on it (LandScreen.offers()' own action), and the receipt; what falls short shows the office's page, which comes back here. */
    void buyOnLoan(List<Integer> ids, Runnable issue) {
        bought = boughtOf(ids);
        backFromFunding = true;
        issue.run();
        if (landTools && officeShown()) {
            backFromFunding = false;
            showBought();
        } else if (landTools) {
            toPage();
        }
    }

    /** "All the ways to pay" (B5): the funding page for the picks, the map put away until the page is done and brought back at the view it left (back()). */
    void toFunding(List<Integer> ids) {
        bought = boughtOf(ids);
        backFromFunding = true;
        ui.landScreen.showLandFunding(ids);
        if (landTools && officeShown()) {
            // Nothing to fund after all: the office stayed under the map.
            backFromFunding = false;
            bought = null;
        } else if (landTools) {
            toPage();
        }
    }

    /**
     * (UX9) An offer picked from the plain ground while the land office is drawn in the panel: the side and the place its row lights,
     * the office told. False where the plot is no offer's - a building of the city's, or bare ground - which is the ground's own click;
     * the offers lie outside the city's land, so LandMap.pick() saying OFFER is all there is to ask.
     */
    private boolean pickOffer(long[] at) {
        if (at == null) return false;
        Game g = ui.game;
        LandMap.Pick p = LandMap.pick(g.getCityLand(), g.getLandManager().getMarket(), at[0], at[1], (byte) 0);
        if (p.owner() != LandMap.OFFER) return false;
        side = p.side();
        place = p.place();
        picker.picked(side, place);
        requestDraw();
        return true;
    }

    /** A click on a plot while buying tools are on beside the panel (LND1-B): toggles the block if pickable or picked. */
    boolean clickOnPlot(long x, long y) {
        if (!expanded || !canPick()) return false;
        boolean ok = blockClick(x, y);
        if (ok) requestDraw();
        return ok;
    }

    /** Whether the land office's own page is on show - under the map's tools, which the office is drawn again beneath when something is bought; the funding page and what it falls short with are the sheet's. */
    private boolean officeShown() {
        return "showLandMenu".equals(ui.currentScreen);
    }

    /** (UX2) The funding page, or what it fell short with, is on show: the land tools off, the map staying on the ground under the sheet, the picks kept for the purchase (backFromFunding; back() brings the tools again). */
    private void toPage() {
        plainGround();
        ui.frame.place();
    }

    /** "Open in the land office": the map put away on the offer's row, the office's side and pick. */
    void toOffice(int s, int p) {
        side = s;
        place = p;
        picker.picked(s, p);
        collapse(true);
    }

    /** (LND1-B) Leaving the panel's funding view keeps land tools on beside the panel and clears picks when bought. */
    void back(boolean fromFunding) {
        if (!backFromFunding) return;
        backFromFunding = false;
        if (!fromFunding) {
            bought = null;
            picks.clear();
        }
        requestDraw();
    }

    /** The receipt by the ground just bought (board 6): the card's purchase, those of it no longer listed - "2 of 3 offers" when it fell short - in the office's words (LandScreen.mapReceiptNode()); with none bought, the card as it stands. */
    private void showBought() {
        Bought b = bought;
        if (b == null || buyBox == null) return;
        LandMarket market = ui.game.getLandManager().getMarket();
        List<int[]> places = new ArrayList<>();
        for (int i = 0; i < b.ids().size(); i++) if (market.find(b.ids().get(i)) == null) places.add(b.places().get(i));
        if (places.isEmpty()) {
            bought = null;
            showBuyCard();
            return;
        }
        picks.clear();
        cardFor = null;
        rings = List.of();
        receiptShown = true;
        cardAt = b.at();
        // "2 of 3 offers" when it fell short; "2 of 3 picks" where the card's title is not a count of offers (it names a place or the player's ground).
        String title = places.size() == b.ids().size() ? b.title()
                : places.size() + " of " + (b.title().endsWith(" offers") ? b.title() : b.ids().size() + " picks");
        // ...and only the offers' places list their next ground (a draft's is no offer's place).
        List<int[]> offerPlaces = new ArrayList<>();
        for (int[] sp : places) if (sp[2] == 0) offerPlaces.add(new int[] { sp[0], sp[1] });
        buyBox.getChildren().setAll(ui.landScreen.mapReceiptNode(title, offerPlaces, this));
        Kept.give(buyBox.visibleProperty(), true);
        layoutBuyCard();
        requestDraw();
    }

    /**
     * Esc and Enter on the main map, from UserInterface's key filter (LND1-B):
     * Esc closes a nation card on any page, clears an active land pick when buying tools are on, or closes a building card
     * on plain ground; Enter buys the active land pick when priced (and waits while pricing, keeping TOUR2's Enter fence).
     */
    boolean cardKey(javafx.scene.input.KeyEvent e) {
        KeyCode k = e.getCode();
        // Let Frame close the layers popover before clearing a land pick or nation card.
        if (k == KeyCode.ESCAPE && ui.frame.layersOpen()) return false;
        // A nation's card closes on Esc on every page (WN2 + LND1-B).
        if (k == KeyCode.ESCAPE && nationBox != null && nationBox.isVisible()) {
            hideNationCard();
            requestDraw();
            return true;
        }
        if (!landTools) return k == KeyCode.ESCAPE && onEscape != null && onEscape.getAsBoolean();
        if (k == KeyCode.ESCAPE && hasPick()) {
            clearPick();
            return true;
        }
        if (k == KeyCode.ENTER && hasPick()) {
            // REV-LND1-B #2 & #11: verify displayed quote & editable tier without silently refreshing IDs first.
            if (!offersDrawn() || picks.pricing()) return true;
            LandScreen.PickQuote shown = ui.landScreen.shownQuote();
            if (shown == null) return true;
            ui.landScreen.pressPanelBuy(shown);
            return true;
        }
        return false;
    }

    /* =====================================================================
       THE NATIONS AND THEIR BORDERS (WN2; docs/studies/spec-nations.md 6.1, 8)

       Jerus: "a toggle on the map ui", "a map button to ... toggle borders",
       "dot ... each nation stats on their land ... canada would show gdp and
       ... population", "clicking would show more stats", "legend should be
       collapsable". The model half is NationsMap (the borders at a view's level
       of detail, the dots and where the names fit, what is under a point, the
       card): this is the toolkit's, and it recomputes no figure, colour or
       placement. THE MAP MUST NOT GET SLOWER (MP1 made it fast): nothing is
       drawn or read of the nations while a chip is off; the file is read on the
       FX thread only for a click's or a hover's one ownerAt(); a view at rest
       draws from NationsMap's caches and the marks kept here. THE TRADE ROUTES
       (WN3, board 1) are TradeLanes': the lanes of the city's trade by partner,
       shared and branching, cached by the month's figures, culled to the view
       and stroked as one path a width; on a generated world, the biggest
       partners as arrows at the edge. Their figures come from one seam,
       tradeFeed().
       ===================================================================== */

    /** The Nations chip's tooltip (WN2). */
    static final String NATIONS_TIP = "A dot at each nation's largest port or city, by its output; its name, output and people on its land where they fit."
            + " Click one for its card.";

    /** ...and the Borders chip's. */
    static final String BORDERS_TIP = "The nations' borders, dashed white, at the far views; up close only where one crosses the city's ground.";

    /** ...and the Resources chip's (LM1): what it shows, on every world, and how wide the map may be for it. */
    static final String RESOURCES_TIP = "The deposits: zoomed out, an icon at each one in its resource's colour with its mark (Fe iron, O oil, St stone, C coal, Cu copper, U uranium);"
            + " closer in, a dot a field about the city's ground and offers. Past " + DepositMarks.ICON_CELLS_MOST + " world cells across ("
            + String.format("%,.0f", DepositMarks.ICON_CELLS_MOST * (double) World.CELL * World.PLOT_M / 1000) + " km) the map is too wide for them.";

    /** ...and the Trade routes chip's (WN3, MKT1). */
    String tradeTip() {
        return "This month's trade as routes from the city: violet what we sell, sand what we buy, the width by money, none for a partner under "
                + Money.unitPrice(tradeFeed().minLane()) + " a month."
                + " Partners the same way share a lane. On a generated world, the biggest partners as arrows at the map's edge.";
    }

    /** The legend's words for the two kinds of route (the board's, less its "it"). */
    static final String TRADE_SELL_WORDS = "What we sell, a month", TRADE_BUY_WORDS = "What we buy";

    /** A route's colours: the business violet for what we sell and the ore's sand for what we buy (Palette's), at the board's stroke opacity, .78. */
    static final double TRADE_ALPHA = 0.78;
    static final Color TRADE_SELL = Color.web(Palette.BUSINESS, TRADE_ALPHA), TRADE_BUY = Color.web(Palette.ORE, TRADE_ALPHA);

    /** A generated world's arrow is this many pixels long from its tip inward... */
    static final double ARROW_LEN_PX = 34;

    /** ...with a head this many pixels long, and this much wider than the shaft either side. */
    static final double ARROW_HEAD_PX = 9, ARROW_HEAD_WIDE_PX = 3;

    /** A stand-in for a feed that gave no figures. */
    private static final double[] NO_FIGURES = new double[0];

    /** A dot's label, the name: sans semibold, 11 px (the board's .lbl)... */
    static final double LABEL_NAME_PX = 11;

    /** ...and the figures under it, mono, 9.5 px (the board's .lbl2). */
    static final double LABEL_FIGURES_PX = 9.5;

    /** A dot's edge, in pixels: 1.2, in NationsMap.DOT_EDGE_ARGB (the board's). */
    static final double DOT_EDGE_PX = 1.2;

    /** A label's halo, drawn under its words: 3 px wide in NationsMap.DOT_EDGE_ARGB at 0.75 (the board's .lbl stroke). */
    static final double HALO_PX = 3, HALO_ALPHA = 0.75;

    /** The widths of label words kept, by string (the names never change and the figures change once a year): the 600 most recently used. */
    static final int WIDTHS_MOST = 600;

    /** A nation's card is this wide, in pixels: 330 (the board's .card)... */
    static final double NATION_CARD_W = 330;

    /** ...and its head, its distance line and its rows stand this many pixels apart: 4. */
    static final double NATION_CARD_GAP = 4;

    /**
     * The nations' map, built once for the process on WORKER from the world file, which is kept open for the game's life - the map's exact
     * ownerAt() reads it, so it is never closed. Null until the first Earth map asks (askNationsBuild()); it completes with null where the file
     * is not here or will not open (one println says so) and the chips are not shown.
     */
    private static volatile CompletableFuture<NationsMap> nationsBuild;

    /** The build asked of WORKER the first time it is wanted. */
    private static synchronized CompletableFuture<NationsMap> askNationsBuild() {
        if (nationsBuild == null) nationsBuild = CompletableFuture.supplyAsync(MapView::buildNations, WORKER);
        return nationsBuild;
    }

    /** The world file opened and the map made of it, on WORKER; null (and a line in the log) where there is no file or it will not open. */
    private static NationsMap buildNations() {
        java.nio.file.Path file = WorldData.locate();
        if (file == null) {
            System.out.println("The nations are not on the map: the world file is not here.");
            return null;
        }
        WorldData data = null;
        try {
            data = WorldData.open(file);
            return NationsMap.of(data);
        } catch (java.io.IOException | RuntimeException e) {
            System.out.println("The nations are not on the map: the world file " + file + " would not open: " + e);
            if (data != null) {
                try {
                    data.close();
                } catch (java.io.IOException ignored) {
                    // Nothing more to do with a file that will not close.
                }
            }
            return null;
        }
    }

    /** The nations' figures of the game on the screen (Game.getNations(), asked on WORKER: its first build is the path to 2100), and the game they are of; and the game they were asked for. */
    private Nations nations;
    private Game nationsOf, nationsAskedOf;
    /** Whether this view waits for the map's build to come back (it draws again when it does). */
    private boolean nationsWaiting;

    /** The dots and labels of the last view drawn, and what they were made for: the view (a copy), the year, the figures and the map. The hover and the click read the same list. */
    private List<NationsMap.Mark> marks = List.of();
    private GlobeFrame marksView;
    private int marksYear;
    private Nations marksFrom;
    private NationsMap marksOf;

    /** The label fonts, and the width of words in them kept by string (the names never change, the figures once a year). */
    private javafx.scene.text.Font nameFont, figuresFont;
    private final javafx.scene.text.Text measure = new javafx.scene.text.Text();
    private final Map<String, Double> nameWidths = widths(), figuresWidths = widths();
    private final java.util.function.ToDoubleFunction<String> nameW = s -> widthOf(s, nameFont, nameWidths),
            figuresW = s -> widthOf(s, figuresFont, figuresWidths);

    /** The plane's projection round the city's spot, kept per world (the borders that cross the city's ground are found on it). */
    private EarthProj planeProj;
    private World.Key planeProjKey;

    /** The city's trade as the screen holds it (WN3): the lanes of the last figures and the map they were made for, a generated world's arrows. */
    private TradeLanes lanes;
    private NationsMap lanesOf;
    private TradeLanes.Arrows arrows;

    /** A nation's card in the pane, the nation it is of (0 for none), what it was drawn for, and the point on the screen it stands beside. */
    private VBox nationBox;
    private int nationShown;
    private String nationKey;
    private double nationX, nationY;

    /** A bounded map of widths by string, the most recently used kept. */
    private static Map<String, Double> widths() {
        return new LinkedHashMap<String, Double>(128, 0.75f, true) {
            @Override protected boolean removeEldestEntry(Map.Entry<String, Double> e) { return size() > WIDTHS_MOST; }
        };
    }

    /** The width of words in a font, kept: a Text measured once per string. */
    private double widthOf(String words, javafx.scene.text.Font font, Map<String, Double> kept) {
        Double w = kept.get(words);
        if (w == null) {
            measure.setFont(font);
            measure.setText(words);
            w = measure.getLayoutBounds().getWidth();
            kept.put(words, w);
        }
        return w;
    }

    /** Another city or another game: the nations of the last one are not this one's. */
    private void forgetNations() {
        nations = null;
        nationsOf = null;
        nationsAskedOf = null;
        marksView = null;
        marks = List.of();
        lanes = null;
        lanesOf = null;
        arrows = null;
        callPartners = CallPartners.NONE;
    }

    /**
     * Asked every frame (keepUp()): on an Earth world, once a chip is on or the map is over the window - the chips are shown only once the
     * map is built, so a player who turned both off can turn them on - the nations' map is asked of WORKER (once for the process) and, when
     * Nations is on, the game's nations (once for the game). Each comes back on the FX thread and draws the view again. Nothing is asked
     * of a generated world but, with Trade routes on and the feed naming a stand-in place (WN3), the map alone: its nodes are where the arrows stand.
     */
    private void nationsUp(CityLand land) {
        if (ui.prefs == null) return;
        boolean earth = NationsMap.drawsOn(land.key());
        if (!earth && !(expanded && ui.prefs.isTradeRoutesOnMap() && standsIn())) return;
        boolean nationsOn = earth && ui.prefs.isNationsOnMap();
        if (earth && !nationsOn && !ui.prefs.isBordersOnMap() && !ui.prefs.isTradeRoutesOnMap() && !expanded) return;
        CompletableFuture<NationsMap> build = askNationsBuild();
        if (!build.isDone() && !nationsWaiting) {
            nationsWaiting = true;
            build.whenComplete((m, e) -> Platform.runLater(() -> {
                nationsWaiting = false;
                ui.frame.syncLayers();
                requestDraw();
            }));
        }
        Game g = ui.game;
        if (nationsOn && nationsAskedOf != g) {
            nationsAskedOf = g;
            WORKER.submit(() -> {
                Nations made = null;
                try {
                    made = g.getNations();
                } catch (RuntimeException e) {
                    System.out.println("The nations could not be made for the map: " + e);
                }
                Nations got = made;
                Platform.runLater(() -> {
                    if (ui.game == g) {
                        nations = got;
                        nationsOf = g;
                    }
                    requestDraw();
                });
            });
        }
    }

    /** The nations' map when it is built and this city stands on the real Earth; null on a generated world, before the build and where the world file is not here. */
    private NationsMap nationsMap() {
        Game g = ui.game;
        CompletableFuture<NationsMap> build = nationsBuild;
        if (g == null || build == null || !build.isDone() || build.isCompletedExceptionally() || !NationsMap.drawsOn(g.getCityLand().key())) return null;
        return build.getNow(null);
    }

    /** The game's nations when they are in for the game on the screen, else null. */
    private Nations nationsNow() { return nationsOf == ui.game ? nations : null; }

    /** The nations' map when it is built, whatever world this is: a generated world's arrows stand by its nodes though it draws no nations. */
    private NationsMap builtMap() {
        CompletableFuture<NationsMap> build = nationsBuild;
        return build == null || !build.isDone() || build.isCompletedExceptionally() ? null : build.getNow(null);
    }

    /* ----- the city's trade (WN3) ----- */

    /**
     * The city's trade by partner - THE ONE SEAM the wiring filled (WN3): the game's feed over last month's trade by partner and the year to date
     * (Game.getTradeFeed(), an immutable snapshot published through a volatile, so this is safe on the screen's thread and costs a frame nothing);
     * no trade where the game has no world market, so nothing is drawn, no chip shows on a generated world and no card has trade rows.
     */
    private TradeLanes.Feed tradeFeed() {
        Game g = ui.game;
        return g == null ? TradeLanes.Feed.NONE : g.getTradeFeed();
    }

    /**
     * The partners the month's boats and trains go to (WN7): CallPartners over the feed's snapshot when it is one (PartnerTrade.Snapshot), the city's
     * place - the real Earth's, the spot the globe is centred on, else a generated world's stand-in the feed names - the nations' nodes from the built
     * map, and the nation the city stands in. Kept while the snapshot, the place and the host are the same (CallPartners.matches()), else made again
     * (a few thousand sums, once a month); CallPartners.NONE, which draws exactly what the map drew before, while any of them is missing.
     */
    private CallPartners partnersNow() {
        Game g = ui.game;
        if (g == null || !(tradeFeed() instanceof PartnerTrade.Snapshot s)) return CallPartners.NONE;
        NationsMap nm = builtMap();
        if (nm == null) return CallPartners.NONE;
        World.Key key = g.getCityLand().key();
        double lat, lon;
        if (NationsMap.drawsOn(key)) {
            lat = key.lat();
            lon = EarthProj.normaliseLon(key.lon());
        } else if (standsIn()) {
            lat = s.standInLat();
            lon = s.standInLon();
        } else {
            return CallPartners.NONE;
        }
        WorldMarket market = g.getWorldMarket();
        int host = market == null ? 0 : market.host();
        if (!callPartners.matches(s, lat, lon, host)) {
            int n = Math.min(s.nations(), nm.count());
            double[] nodeLat = new double[n], nodeLon = new double[n];
            for (int i = 0; i < n; i++) {
                nodeLat[i] = nm.nodeLat(i + 1);
                nodeLon[i] = nm.nodeLon(i + 1);
            }
            callPartners = CallPartners.of(s, lat, lon, nodeLat, nodeLon, host);
        }
        return callPartners;
    }

    /** Whether this is a generated world whose feed names the place the city stands in, so its partners can be drawn as arrows. */
    private boolean standsIn() {
        Game g = ui.game;
        if (g == null || NationsMap.drawsOn(g.getCityLand().key())) return false;
        TradeLanes.Feed f = tradeFeed();
        return Double.isFinite(f.standInLat()) && Double.isFinite(f.standInLon());
    }

    /** The lanes of the feed's figures now: the ones kept while the month, the city, the map and every figure are the same, else made again (a fraction of a millisecond; never in a frame that has them). */
    private TradeLanes lanesNow(NationsMap nm) {
        TradeLanes.Feed f = tradeFeed();
        double[] ex = f.exportsByNation() == null ? NO_FIGURES : f.exportsByNation(), im = f.importsByNation() == null ? NO_FIGURES : f.importsByNation();
        if (lanes == null || lanesOf != nm || !lanes.matches(f.month(), globe.cityLat(), globe.cityLon(), ex, im, f.minLane())) {
            lanes = TradeLanes.of(nm, globe.cityLat(), globe.cityLon(), f.month(), ex, im, f.minLane());
            lanesOf = nm;
        }
        return lanes;
    }

    /** A generated world's arrows of the feed's figures now, kept the same way; null where the map is not built or the feed names no stand-in. */
    private TradeLanes.Arrows arrowsNow() {
        NationsMap nm = builtMap();
        if (nm == null || !standsIn()) return null;
        TradeLanes.Feed f = tradeFeed();
        double[] ex = f.exportsByNation() == null ? NO_FIGURES : f.exportsByNation(), im = f.importsByNation() == null ? NO_FIGURES : f.importsByNation();
        if (arrows == null || !arrows.matches(f.month(), f.standInLat(), f.standInLon(), ex, im, f.minLane())) arrows = TradeLanes.Arrows.of(nm, f.standInLat(), f.standInLon(), f.month(), ex, im, f.minLane());
        return arrows;
    }

    /* ----- the map layers (LND1-B: driven from Frame's bottom-right layers menu on every page) ----- */

    /** Whether Borders and Nations apply on this world (real Earth with nations map built). */
    boolean hasEarthLayers() { return nationsMap() != null; }

    /** Whether Trade routes apply on this world (real Earth or generated world with a stand-in place). */
    boolean hasTradeRoutes() { return nationsMap() != null || standsIn(); }

    void flipResources() {
        ui.prefs.setResourcesOnMap(!ui.prefs.isResourcesOnMap());
        layersFlipped();
    }

    void flipNations() {
        ui.prefs.setNationsOnMap(!ui.prefs.isNationsOnMap());
        layersFlipped();
    }

    void flipBorders() {
        ui.prefs.setBordersOnMap(!ui.prefs.isBordersOnMap());
        layersFlipped();
    }

    void flipTrade() {
        ui.prefs.setTradeRoutesOnMap(!ui.prefs.isTradeRoutesOnMap());
        layersFlipped();
    }

    /** A layer switch flipped: saved at once, nation card closed if Nations turned off, layers menu synced, map redrawn. */
    private void layersFlipped() {
        ui.prefs.save(ui.game.getGameFiles());
        if (!ui.prefs.isNationsOnMap()) hideNationCard();
        ui.frame.syncLayers();
        requestDraw();
    }

    /* ----- the legend ----- */

    /**
     * The legend's nations entries - {colour, words} - on an Earth world with the map built: the border's white while Borders is on, the dot's colour
     * while Nations is on and the view is a globe's, and (WN3) the violet and the sand of the trade while Trade routes is on and there is trade to
     * draw - lanes on a globe, arrows on a generated world's map.
     */
    private List<String[]> nationsEntries() {
        NationsMap nm = nationsMap();
        List<String[]> out = new ArrayList<>();
        if (nm != null) {
            if (ui.prefs.isBordersOnMap()) out.add(new String[] { css(NationsMap.BORDER_ARGB), NationsMap.BORDER_WORDS });
            if (ui.prefs.isNationsOnMap() && onGlobe()) out.add(new String[] { css(NationsMap.DOT_ARGB), NationsMap.NATION_WORDS });
        }
        boolean trade;
        if (!ui.prefs.isTradeRoutesOnMap()) trade = false;
        else if (nm != null) trade = onGlobe() && lanesNow(nm).partners() > 0;
        else {
            TradeLanes.Arrows a = expanded ? arrowsNow() : null;
            trade = a != null && a.count() > 0;
        }
        if (trade) {
            out.add(new String[] { Palette.BUSINESS, TRADE_SELL_WORDS });
            out.add(new String[] { Palette.ORE, TRADE_BUY_WORDS });
        }
        return out;
    }

    /* ----- drawing ----- */

    /** Runs of border stroked as ONE path - the runs are many and short, about 6,000 on the planet - 1 px, dashed NationsMap.BORDER_DASH_PX, white at BORDER_ALPHA; the width and dashes put back. */
    private static void strokeRuns(GraphicsContext gc, NationsMap.Runs r) {
        if (r.runs() == 0) return;
        double width = gc.getLineWidth();
        double[] dashes = gc.getLineDashes();
        gc.setStroke(colour(NationsMap.BORDER_ARGB, NationsMap.BORDER_ALPHA));
        gc.setLineWidth(1);
        gc.setLineDashes(NationsMap.BORDER_DASH_PX);
        gc.beginPath();
        for (int k = 0; k < r.runs(); k++) {
            int from = r.starts[k], to = r.starts[k + 1];
            if (to - from < 2) continue;
            gc.moveTo(r.xs[from], r.ys[from]);
            for (int i = from + 1; i < to; i++) gc.lineTo(r.xs[i], r.ys[i]);
        }
        gc.stroke();
        gc.beginPath();
        gc.setLineDashes(dashes);
        gc.setLineWidth(width);
    }

    /**
     * The city's trade lanes on the globe, between the borders and the dots (WN3, board 1): TradeLanes.runs() of the view - the edges in view,
     * each shared lane once - stroked a path to each colour and whole width (at most TradeLanes.BUCKETS strokes however many partners), violet
     * what we sell and sand what we buy, round ended, at TRADE_ALPHA; the line's width, cap and join put back. Nothing when the chip is off or
     * there is no trade; the lanes themselves are made only when the month's figures move (lanesNow()).
     */
    private void tradeLanes(GraphicsContext gc, NationsMap nm) {
        if (!ui.prefs.isTradeRoutesOnMap()) return;
        TradeLanes l = lanesNow(nm);
        if (l.partners() == 0) return;
        TradeLanes.Drawn d = l.runs(globe);
        NationsMap.Runs r = d.runs;
        if (r.runs() == 0) return;
        double width = gc.getLineWidth();
        javafx.scene.shape.StrokeLineCap cap = gc.getLineCap();
        javafx.scene.shape.StrokeLineJoin join = gc.getLineJoin();
        gc.setLineCap(javafx.scene.shape.StrokeLineCap.ROUND);
        gc.setLineJoin(javafx.scene.shape.StrokeLineJoin.ROUND);
        for (int b = 0; b < TradeLanes.BUCKETS; b++) {
            int firstRun = d.bucketRuns[b], endRun = d.bucketRuns[b + 1];
            if (endRun == firstRun) continue;
            gc.setStroke(TradeLanes.Drawn.sellBucket(b) ? TRADE_SELL : TRADE_BUY);
            gc.setLineWidth(TradeLanes.Drawn.widthOf(b));
            gc.beginPath();
            for (int k = firstRun; k < endRun; k++) {
                int from = r.starts[k], to = r.starts[k + 1];
                if (to - from < 2) continue;
                gc.moveTo(r.xs[from], r.ys[from]);
                for (int i = from + 1; i < to; i++) gc.lineTo(r.xs[i], r.ys[i]);
            }
            gc.stroke();
        }
        gc.beginPath();
        gc.setLineCap(cap);
        gc.setLineJoin(join);
        gc.setLineWidth(width);
    }

    /** How far down the map the alert row's band runs: a label's top is kept below it (AlertRow's marks stand over the map there, with the figure under each icon), held with no alert up too, as MapCards.TOP is. */
    static final double ROW_BAND_PX = AlertRow.TOP + AlertRow.MARK + AlertRow.GAP;

    /** A label's top, pushed down out of the alert row's band where it stands in it (UX23, CHECK 5: "Mozambique" under the marks); as it was where it clears the band. */
    static double clearOfRow(double top) { return Math.max(top, ROW_BAND_PX); }

    /** The boxes of the labels the last draw wrote, {x, y, width, height} in the window: the trade arrows' names and the nations' marks'. For a check. */
    List<double[]> placeLabelBoxes() {
        javafx.geometry.Bounds at = canvas.localToScene(canvas.getBoundsInLocal());
        List<double[]> all = new ArrayList<>();
        for (List<double[]> boxes : List.of(arrowLabelBoxes, markLabelBoxes)) {
            for (double[] b : boxes) all.add(new double[] {b[0] + at.getMinX(), b[1] + at.getMinY(), b[2], b[3]});
        }
        return all;
    }

    private final List<double[]> arrowLabelBoxes = new ArrayList<>(), markLabelBoxes = new ArrayList<>();
    private final Map<String, Double> arrowWidths = widths();

    /**
     * A generated world's partners as arrows at the edge of its map (WN3, the study 6.4): the biggest TradeLanes.ARROWS_MAX over the floor, each at
     * the edge on its bearing from the stand-in place the feed names - a violet arrow pointing out for what we sell and a sand one pointing in for
     * what we buy, side by side, widths by money - with the nation's name where the feed gives it. On the expanded map only.
     */
    private void tradeArrows(GraphicsContext gc) {
        arrowLabelBoxes.clear();
        if (!expanded || ui.prefs == null || !ui.prefs.isTradeRoutesOnMap()) return;
        TradeLanes.Arrows a = arrowsNow();
        if (a == null || a.count() == 0) return;
        a.place(canvas.getWidth(), canvas.getHeight());
        TradeLanes.Feed feed = tradeFeed();
        double width = gc.getLineWidth();
        javafx.scene.shape.StrokeLineCap cap = gc.getLineCap();
        gc.setLineCap(javafx.scene.shape.StrokeLineCap.BUTT);
        for (int k = 0; k < a.count(); k++) {
            if (a.sellPx(k) > 0) arrow(gc, a.x(k), a.y(k), a.dirX(k), a.dirY(k), a.sellPx(k), -a.buyPx(k) / 2.0, true, TRADE_SELL);
            if (a.buyPx(k) > 0) arrow(gc, a.x(k), a.y(k), a.dirX(k), a.dirY(k), a.buyPx(k), a.sellPx(k) / 2.0, false, TRADE_BUY);
        }
        gc.setLineCap(cap);
        gc.setLineWidth(width);
        gc.setTextAlign(TextAlignment.CENTER);
        gc.setTextBaseline(VPos.CENTER);
        gc.setLineJoin(javafx.scene.shape.StrokeLineJoin.ROUND);
        gc.setFont(Palette.Fonts.sansStrongFont(LABEL_NAME_PX));
        for (int k = 0; k < a.count(); k++) {
            String name = feed.nameOf(a.nation(k));
            if (name == null || name.isEmpty()) continue;
            double lx = a.x(k) - a.dirX(k) * (ARROW_LEN_PX + 8 + name.length() * 2.5), ly = a.y(k) - a.dirY(k) * (ARROW_LEN_PX + 8);
            // A name at the top edge stood under the alert marks (UX23, CHECK 5): it stands under the row's band instead, still on its arrow's side.
            ly = clearOfRow(ly - LABEL_NAME_PX / 2) + LABEL_NAME_PX / 2;
            arrowLabelBoxes.add(new double[] {lx - widthOf(name, Palette.Fonts.sansStrongFont(LABEL_NAME_PX), arrowWidths) / 2, ly - LABEL_NAME_PX / 2,
                    widthOf(name, Palette.Fonts.sansStrongFont(LABEL_NAME_PX), arrowWidths), LABEL_NAME_PX});
            gc.setLineWidth(HALO_PX);
            gc.setStroke(colour(NationsMap.DOT_EDGE_ARGB, HALO_ALPHA));
            gc.strokeText(name, lx, ly);
            gc.setFill(Color.web(Palette.TEXT));
            gc.fillText(name, lx, ly);
        }
        gc.setLineJoin(javafx.scene.shape.StrokeLineJoin.MITER);
        gc.setLineWidth(width);
        gc.setTextAlign(TextAlignment.LEFT);
        gc.setTextBaseline(VPos.BASELINE);
        gc.setFont(Palette.Fonts.monoFont(Palette.SIZE_BODY));
    }

    /**
     * One arrow of the edge: a shaft ARROW_LEN_PX long inward from its tip, a head at the outer end if it points out (what we sell) and at the inner
     * end if it points in (what we buy), the whole moved `off` pixels sideways (to the right of the outward way) so the pair lie side by side.
     */
    private static void arrow(GraphicsContext gc, double tipX, double tipY, double ux, double uy, double width, double off, boolean out, Color colour) {
        double nx = -uy, ny = ux, ax = tipX + nx * off, ay = tipY + ny * off;
        double bx = ax - ux * ARROW_LEN_PX, by = ay - uy * ARROW_LEN_PX;
        double head = ARROW_HEAD_PX + width / 2, wide = width / 2 + ARROW_HEAD_WIDE_PX;
        double hx = out ? ax : bx, hy = out ? ay : by, dx = out ? ux : -ux, dy = out ? uy : -uy;
        double baseX = hx - dx * head, baseY = hy - dy * head;
        gc.setStroke(colour);
        gc.setLineWidth(width);
        gc.strokeLine(out ? bx : ax, out ? by : ay, baseX, baseY);
        gc.setFill(colour);
        gc.beginPath();
        gc.moveTo(hx, hy);
        gc.lineTo(baseX + nx * wide, baseY + ny * wide);
        gc.lineTo(baseX - nx * wide, baseY - ny * wide);
        gc.closePath();
        gc.fill();
        gc.beginPath();
    }

    /** The globe's nations (after its picture, under the city's own drawing): the borders with Borders on, the trade's lanes with Trade routes on, the dots and labels with Nations on - each only when the map is built, and the dots only once the game's nations are in. */
    private void globeNations(GraphicsContext gc) {
        NationsMap nm = nationsMap();
        if (nm == null) return;
        if (ui.prefs.isBordersOnMap()) strokeRuns(gc, nm.borders(globe));
        tradeLanes(gc, nm);
        Nations ns = nationsNow();
        if (ui.prefs.isNationsOnMap() && ns != null) drawMarks(gc, nationMarks(nm, ns));
    }

    /**
     * The dots and labels of the globe's view now (NationsMap.marks()), made again only when the view is not the one they were made for
     * (GlobeFrame.sameView()), the year moved, the figures or the map are another's, or a font changed; the same list the hover and the click read.
     */
    private List<NationsMap.Mark> nationMarks(NationsMap nm, Nations ns) {
        int year = Nations.yearOf(ui.game.getMonth());
        javafx.scene.text.Font name = Palette.Fonts.sansStrongFont(LABEL_NAME_PX), figures = Palette.Fonts.monoFont(LABEL_FIGURES_PX);
        if (!name.equals(nameFont) || !figures.equals(figuresFont)) {
            nameFont = name;
            figuresFont = figures;
            nameWidths.clear();
            figuresWidths.clear();
            marksView = null;
        }
        if (marksView == null || !marksView.sameView(globe) || marksYear != year || marksFrom != ns || marksOf != nm) {
            marks = nm.marks(globe, ns, year, nameW, figuresW);
            marksView = globe.copy(globe.width(), globe.height(), globe.kmPx());
            marksYear = year;
            marksFrom = ns;
            marksOf = nm;
        }
        return marks;
    }

    /** The dots (NationsMap.DOT_ARGB at DOT_ALPHA, edged), then the labels of those that fit: the name as the board's .lbl and the figures as its .lbl2, centred, each on its halo. */
    private void drawMarks(GraphicsContext gc, List<NationsMap.Mark> list) {
        markLabelBoxes.clear();
        if (list.isEmpty()) return;
        double width = gc.getLineWidth();
        Color fill = colour(NationsMap.DOT_ARGB, NationsMap.DOT_ALPHA), edge = colour(NationsMap.DOT_EDGE_ARGB);
        gc.setLineWidth(DOT_EDGE_PX);
        for (NationsMap.Mark m : list) {
            gc.setFill(fill);
            gc.fillOval(m.x() - m.r(), m.y() - m.r(), 2 * m.r(), 2 * m.r());
            gc.setStroke(edge);
            gc.strokeOval(m.x() - m.r(), m.y() - m.r(), 2 * m.r(), 2 * m.r());
        }
        gc.setTextAlign(TextAlignment.CENTER);
        gc.setTextBaseline(VPos.BASELINE);
        gc.setLineJoin(javafx.scene.shape.StrokeLineJoin.ROUND);
        gc.setLineWidth(HALO_PX);
        gc.setStroke(colour(NationsMap.DOT_EDGE_ARGB, HALO_ALPHA));
        gc.setFont(nameFont);
        gc.setFill(Color.web(Palette.TEXT));
        for (NationsMap.Mark m : list) {
            if (!m.labelled()) continue;
            // Under the alert row's band, not under its marks (UX23, CHECK 5): the name and its figures move down together.
            double drop = clearOfRow(m.ly() - LABEL_NAME_PX) + LABEL_NAME_PX - m.ly();
            gc.strokeText(m.name(), m.lx(), m.ly() + drop);
            gc.fillText(m.name(), m.lx(), m.ly() + drop);
            double wide = widthOf(m.name(), nameFont, nameWidths);
            markLabelBoxes.add(new double[] {m.lx() - wide / 2, m.ly() + drop - LABEL_NAME_PX, wide, LABEL_NAME_PX + NationsMap.LABEL_LINE_PX});
        }
        gc.setFont(figuresFont);
        gc.setFill(Color.web(Palette.TEXT_LABEL));
        for (NationsMap.Mark m : list) {
            if (!m.labelled()) continue;
            double drop = clearOfRow(m.ly() - LABEL_NAME_PX) + LABEL_NAME_PX - m.ly();
            gc.strokeText(m.figures(), m.lx(), m.ly() + drop + NationsMap.LABEL_LINE_PX);
            gc.fillText(m.figures(), m.lx(), m.ly() + drop + NationsMap.LABEL_LINE_PX);
        }
        gc.setLineJoin(javafx.scene.shape.StrokeLineJoin.MITER);
        gc.setLineWidth(width);
        gc.setTextAlign(TextAlignment.LEFT);
        gc.setFont(Palette.Fonts.monoFont(Palette.SIZE_BODY));
    }

    /**
     * The borders on the city's plane (the plane's tier on Earth, and the land office's small map), after the tiles and what runs over them
     * and before the world lines and the overlays: only the lines that cross the box of plots of the city's land and its listed offers
     * (NationsMap.crossing(), which keeps its answer against the box, so it is found again only when the land or the offers move), cut and
     * projected by NationsMap.planeBorders(). No dots on the plane: the near view is the city's.
     */
    private void planeBorders(GraphicsContext gc, MapFrame f) {
        if (!ui.prefs.isBordersOnMap()) return;
        NationsMap nm = nationsMap();
        if (nm == null) return;
        CityLand land = ui.game.getCityLand();
        double[] box = crossingBox(land, ui.game.getLandManager().getMarket());
        if (box == null) return;
        World.Key key = land.key();
        if (planeProj == null || !key.equals(planeProjKey)) {
            planeProj = new EarthProj(key.lat(), key.lon());
            planeProjKey = key;
        }
        int[] lines = nm.crossing(planeProj, box[0], box[1], box[2], box[3]);
        if (lines.length > 0) strokeRuns(gc, nm.planeBorders(planeProj, f, lines));
    }

    /** The box of plots {x0, y0, x1, y1} of the city's land and its listed offers, as the reach is found from them (GlobeFrame.reachKm()); null with neither. */
    private static double[] crossingBox(CityLand land, LandMarket market) {
        double x0 = Double.MAX_VALUE, y0 = Double.MAX_VALUE, x1 = -Double.MAX_VALUE, y1 = -Double.MAX_VALUE;
        boolean any = false;
        LandGrid grid = land.grid();
        if (grid.ownedPlots() > 0) {
            x0 = grid.minX();
            y0 = grid.minY();
            x1 = grid.maxX();
            y1 = grid.maxY();
            any = true;
        }
        for (LandParcel p : market.getListing()) {
            x0 = Math.min(x0, p.getX0());
            y0 = Math.min(y0, p.getY0());
            x1 = Math.max(x1, p.getX1());
            y1 = Math.max(y1, p.getY1());
            any = true;
        }
        return any ? new double[] { x0, y0, x1, y1 } : null;
    }

    /* ----- the pointer ----- */

    /**
     * What hovering a dot says (NationsMap.hoverWords(), its last line the blue CLICK_FOR_CARD), or null where the pointer is over no dot,
     * Nations is off, or the city's plane is drawn under it: there the land office's hover and click come first, so a dot over a city founded
     * at its nation's largest place never hides an offer.
     */
    private List<String> nationHoverWords(double sx, double sy) {
        NationsMap nm = nationsMap();
        Nations ns = nationsNow();
        if (nm == null || ns == null || !ui.prefs.isNationsOnMap() || plotAt(sx, sy) != null) return null;
        NationsMap.Mark dot = nm.dotAt(nationMarks(nm, ns), sx, sy);
        if (dot == null) return null;
        return nm.hoverWords(ns, dot.nation(), Nations.yearOf(ui.game.getMonth()), globe.cityLat(), globe.cityLon());
    }

    /** Whose land is under the pointer, where the city's plane is not drawn: a nation's or an area's name (NationsMap.ownerName() of the exact ownerAt()); null elsewhere or with Nations off. */
    private String ownerWords(double sx, double sy) {
        NationsMap nm = nationsMap();
        if (nm == null || !ui.prefs.isNationsOnMap() || plotAt(sx, sy) != null) return null;
        double[] ll = globe.latLonAt(sx, sy);
        return ll == null ? null : nm.ownerName(nm.ownerAt(ll[0], ll[1]));
    }

    /**
     * A click on the expanded globe with Nations on, where the city's plane is not drawn under the pointer (plotAt() is null): on a dot or
     * on a nation's land (NationsMap.nationAt(): the dot, else the exact owner) opens that nation's card. False anywhere else - over the
     * sea or an area, over the plane's ground, where the land office's click comes first even under a dot - and the click runs as it did,
     * which closes the card.
     */
    private boolean nationClick(double sx, double sy) {
        if (!onGlobe() || !ui.prefs.isNationsOnMap()) return false;
        NationsMap nm = nationsMap();
        Nations ns = nationsNow();
        if (nm == null || ns == null || plotAt(sx, sy) != null) return false;
        int nation = nm.nationAt(globe, nationMarks(nm, ns), sx, sy);
        if (nation == 0) return false;
        showNationCard(nation, sx, sy);
        return true;
    }

    /* ----- the card ----- */

    /** A nation's card opened beside the point clicked: the buying card (and its picks) goes, as there is only ever one. */
    private void showNationCard(int nation, double sx, double sy) {
        closeCard();
        nationShown = nation;
        nationX = sx;
        nationY = sy;
        fillNationCard();
    }

    /** The card's doors, the row fillNationCard() puts under its grid (UX12: a row of its own, which a check presses in). */
    HBox nationDoors(int nation, String iso3) {
        // The card's door to the Rankings tab (LB2; spec-leaderboards 9): the map is put away first, without drawing the office it left, and the tab opens on this nation.
        Label allMeasures = door("All its measures", Palette.MONEY, () -> {
            collapse(false);
            ui.rankingsScreen.openOn(iso3);
        });
        HBox doors = new HBox(Palette.GAP_LOOSE, allMeasures);
        doors.setAlignment(Pos.CENTER_LEFT);
        // ...and to Trade > Partners (WN6): the same, onto this nation's page, where the city has a market to trade with it by.
        if (ui.game.getPartnerTrade() != null) doors.getChildren().add(tradeDoor(nation));
        return doors;
    }

    /** The card's door to Trade > Partners, on this nation's page: the map is put away first. */
    private Label tradeDoor(int nation) {
        return door("Its trade with us", Palette.BUSINESS, () -> {
            collapse(false);
            ui.tradeScreen.openNation(nation);
        });
    }

    /** What the card was drawn for: the nation and the month, which moves the year and the D$ it is struck in. */
    private String nationCardKey() { return nationShown + "|" + ui.game.getMonth(); }

    /** The card made (again) for the nation shown, from NationsMap.card(): its head - the name, the region as a tag, a "×" - the distance under it, and its rows in a grid of three columns. */
    private void fillNationCard() {
        NationsMap nm = nationsMap();
        Nations ns = nationsNow();
        if (nationBox == null || nm == null || ns == null || globe == null || nationShown == 0) {
            hideNationCard();
            return;
        }
        Game g = ui.game;
        // The D$ a US$ is the foreign accounts' rate (Markets.getExchangeRate() is that times the world's price level).
        // WN4: the money's rate this month where the city has the world's moneys, else the file's year.
        // XR4: ...and the policy rate of its central bank where the money is one of the eight and the city has the policy rates (a row, else none).
        WorldMoneys moneys = g.getWorldMoneys();
        // CUR1: the model keeps these in the moneys' founding units; the card says them in today's (MoneyReform), the file's year rate as the month's is.
        MoneyReform mr = g.getMoneyReform();
        int year = Nations.yearOf(g.getMonth());
        Nations.Year inYear = ns.year(nationShown, year);
        double monthRate = moneys == null ? Double.NaN : moneys.rateOfNation(nationShown);
        double unitsPerUsd = mr.shownRate(inYear.money() == null ? "" : inYear.money(), monthRate > 0 && !Double.isInfinite(monthRate) ? monthRate : inYear.rateToUsd());
        NationsMap.Card c = nm.card(ns, nationShown, year, globe.cityLat(), globe.cityLon(), mr.shownLocalPerUsd(g.getForeignAccounts().getRate()),
                tradeFeed().yearToDate(nationShown), unitsPerUsd, g.getPolicyRates());
        nationKey = nationCardKey();
        Label name = new Label(c.name());
        name.setStyle(Palette.strong(15, Palette.TEXT));
        name.setMinWidth(Region.USE_PREF_SIZE);
        HBox head = new HBox(Palette.GAP, name);
        head.setAlignment(Pos.CENTER_LEFT);
        if (!c.region().isEmpty()) {
            Label tag = new Label(c.region());
            tag.setStyle("-fx-padding: 1 6 1 6;" + Palette.block(Palette.PINNED, Palette.EDGE) + Palette.words(Palette.SIZE_LABEL, Palette.TEXT_LABEL));
            tag.setMinWidth(0);
            head.getChildren().add(tag);
        }
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        Label close = new Label("×");
        close.setStyle(Palette.words(Palette.SIZE_SECTION, Palette.TEXT_MUTED) + " -fx-cursor: hand;");
        close.setMinWidth(Region.USE_PREF_SIZE);
        Kept.give(close.onMouseClickedProperty(), e -> {
            hideNationCard();
            requestDraw();
            e.consume();
        });
        head.getChildren().addAll(spacer, close);
        Label distance = new Label(c.distance());
        distance.setStyle(Palette.words(Palette.SIZE_LABEL, Palette.TEXT_MUTED));
        GridPane grid = new GridPane();
        grid.setHgap(Palette.GAP + 2);
        grid.setVgap(3);
        ColumnConstraints labels = new ColumnConstraints(), values = new ColumnConstraints(), ranks = new ColumnConstraints();
        values.setHgrow(Priority.ALWAYS);
        values.setMinWidth(0);
        ranks.setHalignment(HPos.RIGHT);
        Kept.columns(grid).addAll(labels, values, ranks);
        int row = 0;
        for (NationsMap.Row r : c.rows()) {
            Label k = new Label(r.label());
            k.setStyle(Palette.words(Palette.SIZE_LABEL, Palette.TEXT_LABEL));
            k.setMinWidth(Region.USE_PREF_SIZE);
            // The value wraps rather than widen the card (a tiny rate reads long).
            Label v = new Label(r.value());
            v.setStyle(Palette.figureRegular(Palette.SIZE_LABEL, Palette.TEXT));
            v.setWrapText(true);
            v.setMinWidth(0);
            Label rank = new Label(r.rank());
            rank.setStyle(Palette.figureRegular(Palette.SIZE_LABEL, Palette.TEXT_MUTED));
            rank.setMinWidth(Region.USE_PREF_SIZE);
            GridPane.setValignment(k, VPos.TOP);
            GridPane.setValignment(v, VPos.TOP);
            GridPane.setValignment(rank, VPos.TOP);
            grid.add(k, 0, row);
            grid.add(v, 1, row);
            grid.add(rank, 2, row);
            row++;
        }
        nationBox.setStyle("-fx-background-color: " + Palette.RAISED + "; -fx-background-radius: 8; -fx-border-color: " + Palette.EDGE
                + "; -fx-border-radius: 8; -fx-padding: 11 13 10 13; -fx-effect: dropshadow(gaussian, rgba(0,0,0,0.45), 14, 0.2, 0, 3);");
        nationBox.setMinWidth(NATION_CARD_W);
        nationBox.setPrefWidth(NATION_CARD_W);
        nationBox.setMaxWidth(NATION_CARD_W);
        HBox doors = nationDoors(nationShown, ns.iso3(nationShown));
        nationBox.getChildren().setAll(head, distance, grid, doors);
        Kept.give(nationBox.visibleProperty(), true);
        nationBox.applyCss();
        nationBox.autosize();
        placeNationCard();
    }

    /** The card beside the point clicked, as the buying card stands beside its offer: CARD_GAP off it, at its right else its left, level with it and CARD_MARGIN at least inside the view. */
    private void placeNationCard() {
        if (nationBox == null || !nationBox.isVisible()) return;
        double vw = cardsWidth(), vh = canvas.getHeight();
        double cw = nationBox.getWidth(), ch = nationBox.getHeight();
        double left = nationX + CARD_GAP;
        if (left + cw > vw - CARD_MARGIN) left = nationX - CARD_GAP - cw;
        double top = nationY - ch / 2;
        left = Math.max(CARD_MARGIN, Math.min(left, vw - cw - CARD_MARGIN));
        top = Math.max(CARD_MARGIN, Math.min(top, vh - ch - CARD_MARGIN));
        nationBox.setTranslateX(Math.rint(left));
        nationBox.setTranslateY(Math.rint(top));
    }

    /** The card put away. */
    private void hideNationCard() {
        nationShown = 0;
        nationKey = null;
        if (nationBox == null) return;
        nationBox.getChildren().clear();
        Kept.give(nationBox.visibleProperty(), false);
    }

    /** A frame's look at the card (tick()): made again when the month moved - the year's figures and the D$ it is struck in - and put away if its nation is not shown any more (Nations off, another game). */
    private void syncNationCard() {
        if (nationBox == null || !nationBox.isVisible()) return;
        if (!ui.prefs.isNationsOnMap() || nationsNow() == null) {
            hideNationCard();
            return;
        }
        if (!nationCardKey().equals(nationKey)) fillNationCard();
    }

    /* =====================================================================
       EXPAND: THE MAP OVER THE WHOLE WINDOW

       Since UX2 the big map is the ground of the window (Frame.ground, at
       the stage's bottom) under every page: ground() lays it there plain,
       expand() with the land office's tools (the head, the card, the buy
       box, the picks), plainGround() takes the tools off and collapse()
       puts the canvas back in the office's hero. Frame.place() moves it
       between the three at every draw.
       ===================================================================== */

    /** (LND1-B) Opens the Land office on the Buy land tab so buying tools turn on directly over the main map beside the panel. */
    void expand() {
        if (ui.game == null) return;
        ui.landScreen.zoningTab = false;
        ui.frame.widen(false);
        ui.landScreen.showLandMenu();
    }

    /** Clears failed async read tickets upon arriving at the Land office so a fresh open always retries (REV-LND1-B #15). */
    void retryFailedOnOpen() {
        quickPickRead.retryFailed();
        offerRead.retryFailed();
    }

    /** (LND1-B) Turns buying tools on or off over the grounded main map (called by Frame.place() when the Land office Buy land panel opens or closes). */
    void setLandTools(boolean on) {
        if (on) {
            if (!expanded) ground();
            // Already open: never auto-retry a failed read on ordinary panel redraws (REV-LND1-B #15).
            if (landTools) return;
            // REV-LND1-B #15: retry any read that failed while closed (or previously failed) upon opening the office.
            boolean retried = quickPickRead.failed() || offerRead.failed();
            quickPickRead.retryFailed();
            offerRead.retryFailed();
            landTools = true;
            panelSyncFor = ui.game != null ? cardKey(picks.live(ui.game)) + "|" + pickDropNote() : null;
            layMode();
            setCinematic(ui.cinematicHidesChrome());
            Kept.give(canvas.cursorProperty(), javafx.scene.Cursor.OPEN_HAND);
            fitPane();
            if (retried) syncLandPanel();
            requestDraw();
        } else {
            plainGround();
        }
    }

    /** The canvas is in the big pane on the frame's ground, the land office's hero left without it. */
    boolean grounded() { return expanded; }

    /** The map is grounded with the land office's buying tools active beside the panel (LND1-B). */
    boolean landTools() { return expanded && landTools; }

    /** No separate map head since LND1-B: the map fills the ground edge-to-edge. */
    double headRoom() { return 0; }

    /** No separate map side padding since LND1-B. */
    double sideRoom() { return 0; }

    /** How much of the picture's right the needs sidebar covers (UX4): hover cards and the pick tag stay clear of it. */
    private double besideRight;

    /** ...as the sidebar stands now (NeedsBar.place()). */
    void besideRight(double px) {
        if (besideRight == px) return;
        besideRight = px;
        requestDraw();
    }

    /** How much of the picture's left an open side panel covers (Frame.place()): hover cards and the pick tag stay clear of it. */
    void besideLeft(double px) {
        if (besideLeft == px) return;
        besideLeft = px;
        requestDraw();
    }

    /** The width the cards stand in: the canvas's, less what the sidebar covers. */
    double cardsWidth() { return canvas.getWidth() - besideRight; }

    /**
     * The map as the ground of the window (UX2): the canvas in the big pane and the pane on the frame's ground, plain - no head, no
     * cards, no padding, no picks, no focus taken. The view it had stays when it was set up; the first time, or after forget(), it is
     * opened on the city as Expand opens it. Cheap when it is on the ground already.
     */
    void ground() {
        if (expanded) return;
        if (bigPane == null) buildPane();
        putOnGround();
        landTools = false;
        layMode();
        hideBuyCard();
        hideNationCard();
        Kept.give(card.visibleProperty(), false);
        setCinematic(ui.cinematicHidesChrome());
        Kept.give(canvas.cursorProperty(), javafx.scene.Cursor.OPEN_HAND);
        fitPane();
        if (!bigOpen) openBig();
        else requestDraw();
    }

    /**
     * The land office's buying tools off, the map staying on the ground (UX2, LND1-B, REV-LND1-B #3, #10):
     * always clears picks, pick funding and hover state even if tools were already off (e.g. wide mode or menu transition).
     */
    void plainGround() {
        boolean wasTools = landTools;
        boolean hadPick = hasPick() || bought != null || cardFor != null || hoveredBlock >= 0 || shapeDropNote != null;
        landTools = false;
        boxing = false;
        hoveredBlock = -1;
        shapeDropNote = null;
        lastPickTagBox = null;
        panelSyncFor = null;
        if (!backFromFunding) {
            picks.clear();
            bought = null;
            if (ui.landScreen != null) ui.landScreen.clearPickFunding();
        }
        if (!expanded || (!wasTools && !hadPick)) return;
        hideBuyCard();
        Kept.give(card.visibleProperty(), false);
        refreshHover();
        layMode();
        fitPane();
        requestDraw();
    }

    /** What stands over the canvas of the expanded map besides the map's own cards (MapCards): the key, a nation's and the hover's. */
    List<javafx.scene.Node> overCanvas() { return List.of(legendBox, buyBox, nationBox, card); }

    /** The canvas into the big pane and the big pane onto the ground: what both expand() and ground() begin with. */
    private void putOnGround() {
        watchGround();
        expanded = true;
        smallBox.getChildren().remove(canvas);
        bigBox.getChildren().add(0, canvas);
        showIf(readout, false);
        ui.frame.layGround(bigPane);
    }

    /** The ground's size moves the canvas: a listener on it, put in once. */
    private void watchGround() {
        if (groundWatched) return;
        groundWatched = true;
        ui.frame.ground.widthProperty().addListener((o, was, now) -> fitPane());
        ui.frame.ground.heightProperty().addListener((o, was, now) -> fitPane());
    }

    /**
     * The big pane fills the ground edge-to-edge in every mode (LND1-B: no separate map head or padding).
     */
    private void layMode() {
        if (bigPane == null) return;
        bigPane.setStyle(plainStyle);
        bigBox.setClip(null);
        Kept.give(card.opacityProperty(), cinematic ? 0 : 1);
        layLegend();
    }

    /** The legend shown while it is asked for and the replay is not filming the picture alone. */
    private void layLegend() {
        if (legendBox != null) showIf(legendBox, legendOut && !cinematic);
    }

    /** Whether the legend is out (Frame's legend button). */
    boolean legendShown() { return legendOut; }

    /** The legend's node, null before the pane is built: the goal card (FG1, GoalCard) stands aside where it covers its place. */
    javafx.scene.Node legendNode() { return legendBox; }

    /** The legend out or put away: hidden on the ground by default, plain and with the land office's tools alike. */
    void legendShown(boolean out) {
        if (legendOut == out) return;
        legendOut = out;
        layLegend();
        requestDraw();
    }

    /** The wide sheet is over the map (Frame.place()): while covered no frame is drawn from time alone, input that still reaches the canvas draws as ever; uncovered, it draws once. */
    void cover(boolean covered) {
        if (this.covered == covered) return;
        this.covered = covered;
        if (!covered) requestDraw();
    }

    /** One zoom step about the canvas's centre, as the + and - keys take it (Frame's buttons). */
    void zoomStep(int dir) {
        if (!expanded || big == null) return;
        zoomBig(big.width() / 2, big.height() / 2, dir);
        requestDraw();
    }

    /**
     * Expanded on a box of plots (0.7.134, batch MM2): the minimap's click,
     * the map over the window fitted on what the stamp frames
     * (MiniMapFrame.open()) rather than on the land office's opening; Fit
     * goes back to that. With no box, as Expand opens.
     */
    void expandOn(MiniMapFrame.Box box) {
        expand();
        if (big != null && box != null) {
            MiniMapFrame.open(big, box);
            if (globe != null) {
                globeOpens();
                follow();
            }
            requestDraw();
        }
    }

    /** Esc, the button, or the frame (UX2: Frame.place() on the office's page): the land tools off, the pane off the ground and the canvas back in the office, and the office drawn again when asked - the card's picks dropped (0.7.137), and its purchase forgotten unless the funding page has it (B5). */
    void collapse(boolean redraw) {
        hoverQuotes.leave();
        if (!expanded) return;
        ReplayCamera cam = ui.replayCamera();
        if (cam != null) cam.mapGone();
        expanded = false;
        landTools = false;
        covered = false;
        ui.panKeysTo(null);
        keyW = keyA = keyS = keyD = false;
        keyNanos = 0;
        boxing = false;
        // The funding page buys these very ids (toFunding(), buyOnLoan() falling short), and the drafts of the picked blocks stand
        // in the office only while the picks do (BL1, Picks.clear()): through it the picks are kept, and back() or the receipt
        // lets them go.
        if (!backFromFunding) picks.clear();
        if (!backFromFunding) bought = null;
        hideBuyCard();
        hideNationCard();
        ui.frame.liftGround(bigPane);
        if (card != null) Kept.give(card.visibleProperty(), false);
        Kept.give(canvas.cursorProperty(), javafx.scene.Cursor.DEFAULT);
        bigBox.getChildren().remove(canvas);
        smallBox.getChildren().add(0, canvas);
        canvas.setWidth(SMALL_W);
        canvas.setHeight(SMALL_H);
        requestDraw();
        if (redraw) onClose.run();
    }

    private void buildPane() {
        card = new VBox(2);
        card.setStyle("-fx-background-color: #0b1118e6; -fx-background-radius: 6; -fx-border-color: " + Palette.EDGE
                + "; -fx-border-radius: 6; -fx-padding: 6 9 7 9;");
        // Laid out by hand at the pointer: never managed, so the pane never stretches it.
        Kept.give(card.mouseTransparentProperty(), true);
        Kept.give(card.managedProperty(), false);
        Kept.give(card.visibleProperty(), false);
        VBox legend = legend();
        legendBox = legend;
        StackPane.setAlignment(legend, Pos.BOTTOM_RIGHT);
        // (UX2) Left of the zoom column, which stands in the frame's gutter at the ground's right edge.
        StackPane.setMargin(legend, new Insets(Palette.GAP, Frame.GUTTER + Palette.GAP, Palette.GAP, Palette.GAP));
        // Unused hidden container (Your pick moved into the Land office panel in LND1-B).
        buyBox = new VBox();
        Kept.give(buyBox.managedProperty(), false);
        Kept.give(buyBox.visibleProperty(), false);
        // A nation's card (WN2): laid out by hand beside the point clicked, under the hover card.
        nationBox = new VBox(NATION_CARD_GAP);
        Kept.give(nationBox.managedProperty(), false);
        Kept.give(nationBox.visibleProperty(), false);
        bigBox = new StackPane(legend, ui.frame.cards.legend, buyBox, nationBox, ui.frame.cards.card, card);
        StackPane.setAlignment(ui.frame.cards.legend, Pos.TOP_LEFT);
        StackPane.setAlignment(ui.frame.cards.card, Pos.TOP_LEFT);
        StackPane.setAlignment(card, Pos.TOP_LEFT);
        StackPane.setAlignment(buyBox, Pos.TOP_LEFT);
        StackPane.setAlignment(nationBox, Pos.TOP_LEFT);
        bigBox.setStyle("-fx-background-color: " + Palette.STAGE + ";");
        plainStyle = "-fx-background-color: " + Palette.STAGE + ";";
        bigPane = new VBox(bigBox);
        bigPane.setStyle(plainStyle);
        layLegend();
    }


    /**
     * The canvas sized to the pane, which fills the frame's ground (UX2): the ground's own size - not the window's less the header -
     * inside the padding and under the head with the land office's tools, and the whole ground plain (City History's rule, read
     * off the ground). Run again when the ground resizes (watchGround()).
     */
    private void fitPane() {
        if (!expanded) return;
        double w = ui.frame.ground.getWidth() - 2 * padded(PANE_SIDE);     // (TR1) padded(): none in cinematic mode, none on the plain ground
        double h = ui.frame.ground.getHeight() - padded(PANE_TOP) - padded(PANE_BOTTOM) - padded(PANE_HEAD);
        if (w <= 0 || h <= 0) return;
        w = Math.floor(w);
        h = Math.floor(h);
        if (canvas.getWidth() == w && canvas.getHeight() == h && big != null) return;
        canvas.setWidth(w);
        canvas.setHeight(h);
        bigBox.setMinSize(w, h);
        Pieces.prefSize(bigBox, w, h);
        bigBox.setMaxSize(w, h);
        if (big == null) big = new MapFrame(w, h);
        else big.resize(w, h);
        if (globe != null) {
            globe.resize(w, h);
            follow();
        }
        if (!bigOpen) openBig();      // sized for the first time, after the ground was laid out
        else requestDraw();
    }

    /** The expanded map on the city, as the small map opens - on Earth too (spec-globe 3.7), the globe's view on the plane's. */
    private void openBig() {
        if (big == null) return;
        bigOpen = true;
        LandMap.open(big, ui.game.getCityLand(), ui.game.getLandManager().getMarket());
        globeUp(ui.game.getCityLand(), ui.game.getLandManager().getMarket(), fittedFor);
        if (globe != null) {
            globeOpens();
            follow();
        }
        requestDraw();
    }

    /** Fit (0): on Earth the whole planet, facing the city, north up (spec-globe 3.7); on a generated world the city, as it opens. */
    private void fitBig() {
        if (big == null) return;
        if (globe == null) {
            openBig();
            return;
        }
        globe.fit();
        follow();
        requestDraw();
    }

    /** The legend's entries in a tier (since 0.7.135 the model's, LandMap.legend(): on the globe the kinds of ground, the city's ring and edge, in the GROUND tier its offers; on the plane the plane's), as CSS colours and words. */
    static List<String[]> legendEntries(int tier) { return legendEntries(tier, false); }

    /** ...on an Earth world with earth-2's layers (`relief`, LandMap.reliefDrawn(); ET1 slice D) also the three greys, forest on a slope and, on the plane, the shallow sea; omits hatched "On offer" since LND1-B no longer draws standing offers on the map (REV-LND1-B #19). */
    static List<String[]> legendEntries(int tier, boolean relief) {
        List<String[]> out = new ArrayList<>();
        for (LandMap.Entry e : LandMap.legend(tier, relief)) {
            if (LandMap.OFFER_WORDS.equals(e.words())) continue;
            out.add(new String[] { css(e.colour()), e.words() });
        }
        return out;
    }

    /** ...the plane's, at every scale on a generated world. */
    static List<String[]> legendEntries() { return legendEntries(GlobeFrame.PLANE); }

    /** Rows a column of the legend holds: 17, its 52 entries in three columns and the first row of a fourth, and the zones set after them (since 0.8.2 the train, 51 in three columns before; since 0.8.1 the transport class, the railway's four and the gateway, 46 in three columns of 16 before; since 0.8.0 the four industries' works and the seven looks of the materials, 35 in three columns of 12 before; since 0.7.127 ice and the desert, 33 before; since 0.7.97, nine for the shore and the sea; 24 in two before; 11 until 0.7.72 added the railway to its 22; 0.7.88 the tracks). */
    static final int LEGEND_ROWS = 17;

    /** The legend's line under the boats' entries (0.7.97; the research's 4.4, mockup 3's legend). */
    static final String SHIP_SIZE_WORDS = "Ships are drawn 1.6\u00d7 their size until 6 px a plot";

    /** The legend's line for the trucks (0.8.8, batch FR5; spec-freight 4.7): "Trucks: one per 12 loads", the unit's words filled in by trucksWords(). */
    static final String TRUCK_WORDS = "Trucks: one per %s";

    /** ...and its words for N loads a truck: "Trucks: one per load" for one, "Trucks: one per 1,200 loads" for more. */
    static String trucksWords(int loads) {
        return String.format(TRUCK_WORDS, loads <= 1 ? "load" : String.format("%,d loads", loads));
    }

    /** The legend's unmade streets (0.7.88; spec 5): a street the city has bought no road for - the model's words since 0.7.135. */
    static final String TRACK_ENTRY = LandMap.TRACK_ENTRY;

    /** The legend's note under its entries, when the city has buildings its plans hold none of (R7; spec 5): how many are packed at its edge. */
    static String packedWords(int packed) {
        return String.format("%,d building%s packed at the city's edge: the city is short of ground", packed, packed == 1 ? "" : "s");
    }

    /** ...and when the city has road its streets have no room for (star RD2-4): how much, in plots. */
    static String surplusWords(long plots) {
        return String.format("%,d plots of road more than its streets carry", plots);
    }

    /** ...and (FR7 slice 3) when the model has track the railway's ways do not use - its main line, its sidings and its branches - how much, in plots; the model's words (LandMap.trackSurplusWords()). */
    static String trackWords(long plots) {
        return LandMap.trackSurplusWords(plots);
    }

    /** The legend's note's widest, in pixels: the legend's own width at most, so it wraps under the entries. */
    static final double LEGEND_NOTE_WIDTH = 300;

    private final Label legendNote = new Label();
    /** The zones the legend was laid out with (0.8.0): their words, joined. */
    private String legendZones = "";
    private final GridPane legendGrid = new GridPane();
    private final Label shipsLine = new Label(SHIP_SIZE_WORDS);
    /** The legend's trucks line: shown while trucks are drawn this frame (legendTrucks()). */
    private final Label trucksLine = new Label();

    private VBox legend() {
        legendGrid.setHgap(Palette.GAP_LOOSE);
        legendGrid.setVgap(2);
        legendTier = Integer.MIN_VALUE;
        legendFor(GlobeFrame.PLANE);
        legendNote.setStyle(Palette.words(Palette.SIZE_LABEL, Palette.TEXT_LABEL));
        legendNote.setWrapText(true);
        legendNote.setMaxWidth(LEGEND_NOTE_WIDTH);
        showIf(legendNote, false);
        shipsLine.setStyle(Palette.words(Palette.SIZE_LABEL, Palette.TEXT_MUTED));
        trucksLine.setStyle(Palette.words(Palette.SIZE_LABEL, Palette.TEXT_MUTED));
        showIf(trucksLine, false);
        // The legend folds (WN2; Jerus: "legend should be collapsable"): its head line takes the click, and the body - the entries, the
        // ships' and trucks' lines and the note - stays mouse-transparent as the whole box was, so a drag or a click on the map under
        // them goes through. The box itself has no background and picks only through its head (setPickOnBounds(false)). Since UX5 it folds
        // whole, to the frame's button by the zoom.
        legendBody = new VBox(6, legendGrid, shipsLine, trucksLine, legendNote);
        Kept.give(legendBody.mouseTransparentProperty(), true);
        legendChevron.setMinWidth(Region.USE_PREF_SIZE);
        legendChevron.setStyle(Palette.strong(Palette.SIZE_LABEL, Palette.TEXT_LABEL));
        Label legendWord = new Label("Legend");
        legendWord.setStyle(Palette.strong(Palette.SIZE_LABEL, Palette.TEXT_LABEL));
        legendFoldHint.setStyle(Palette.words(Palette.SIZE_LABEL, Palette.TEXT_MUTED));
        legendHead = new HBox(6, legendChevron, legendWord, legendFoldHint);
        legendHead.setAlignment(Pos.CENTER_LEFT);
        Kept.give(legendHead.cursorProperty(), javafx.scene.Cursor.HAND);
        // (UX5) The head folds it to the frame's button by the zoom, which opens it again: one fold, where UX2 left two.
        Kept.give(legendHead.onMouseClickedProperty(), e -> {
            ui.frame.keyShown(false);
            e.consume();
        });
        legendHead.setStyle("-fx-background-color: #0b1118d9; -fx-background-radius: 6 6 0 0; -fx-padding: 7 10 0 10;");
        legendBody.setStyle("-fx-background-color: #0b1118d9; -fx-background-radius: 0 0 6 6; -fx-padding: 7 10 8 10;");
        VBox box = new VBox(legendHead, legendBody);
        box.setMaxSize(Region.USE_PREF_SIZE, Region.USE_PREF_SIZE);
        box.setPickOnBounds(false);
        return box;
    }

    /** The legend's head line, its chevron and its "click to fold" (WN2), and its body. */
    private HBox legendHead;
    private VBox legendBody;
    private final Label legendChevron = new Label("▾"), legendFoldHint = new Label(LEGEND_FOLD_WORDS);

    /** The head line's words after its chevron and "Legend" (the board's .lh). */
    static final String LEGEND_FOLD_WORDS = "· click to fold";

    /** The legend laid out for a tier (0.7.135, spec-globe 3.7): its entries (legendEntries()), and the ships' line on the plane alone. */
    private void legendFor(int tier) {
        // ...and (0.8.0) on the plane the zones set, drawn again when they move.
        List<String[]> zones = tier == GlobeFrame.PLANE ? zoneEntries() : List.of();
        // ...and (ET5) the amber hatch's entry while the city owns ground no port links, in the same list so the legend is drawn again when it comes or goes.
        if (tier == GlobeFrame.PLANE) {
            List<String[]> islands = islandEntries();
            if (!islands.isEmpty()) {
                zones = new ArrayList<>(zones);
                zones.addAll(islands);
            }
        }
        // ...and (WN2) on an Earth world the nations' entries: the border's white while Borders is on, the dot's colour while Nations is on and a globe is drawn.
        List<String[]> nationsKey = nationsEntries();
        if (!nationsKey.isEmpty()) {
            zones = new ArrayList<>(zones);
            zones.addAll(nationsKey);
        }
        String zoneKey = String.join("|", zones.stream().map(z -> z[1]).toList());
        boolean relief = shownMap != null && LandMap.reliefDrawn(shownMap.worldKey());
        if (tier == legendTier && zoneKey.equals(legendZones) && relief == legendRelief) return;
        legendTier = tier;
        legendZones = zoneKey;
        legendRelief = relief;
        legendGrid.getChildren().clear();
        List<String[]> entries = new ArrayList<>(legendEntries(tier, relief));
        entries.addAll(zones);
        for (int i = 0; i < entries.size(); i++) {
            legendGrid.add(keySwatch(entries.get(i)[0], entries.get(i)[1]), i / LEGEND_ROWS, i % LEGEND_ROWS);
        }
        showIf(shipsLine, tier == GlobeFrame.PLANE);
    }

    /** The tier the legend and the hover are for (MS2): the globe's on Earth - the plane at every scale closer than the handoff, past the reach too, where the plane's own ground is what is drawn - and the plane at every scale on a generated world. */
    private int shownTier() { return globe != null ? globe.legendTier() : GlobeFrame.PLANE; }

    /** The trucks' line: how many loads a truck stands for while any is drawn this frame, on the plane; hidden otherwise. */
    private void legendTrucks() {
        boolean on = trucksStand > 0 && shownTier() == GlobeFrame.PLANE;
        if (on) trucksLine.setText(trucksWords(trucksStand));
        showIf(trucksLine, on);
    }

    /** The legend's note, from the map's packing at the city's edge once it is drawn (never planned here): what the city has no room for - on the plane. */
    private void legendNote() {
        if (shownMap == null) return;
        if (shownTier() != GlobeFrame.PLANE) {
            showIf(legendNote, false);
            return;
        }
        long[] f = shownMap.legendFiguresIfDrawn();
        String words = null;
        if (f != null && f[0] > 0) words = packedWords((int) f[0]);
        if (f != null && f[1] > 0) words = words == null ? surplusWords(f[1]) : words + "; " + surplusWords(f[1]);
        if (f != null && f[2] > 0) words = words == null ? trackWords(f[2]) : words + "; " + trackWords(f[2]);
        if (words != null) legendNote.setText(words);
        showIf(legendNote, words != null);
    }

    /** A box's corners rounded off its contents. */
    private static void clip(Region box) {
        javafx.scene.shape.Rectangle clip = new javafx.scene.shape.Rectangle();
        clip.widthProperty().bind(box.widthProperty());
        clip.heightProperty().bind(box.heightProperty());
        clip.setArcWidth(16);
        clip.setArcHeight(16);
        box.setClip(clip);
    }

    /* =====================================================================
       REPLAY: CINEMATIC (TR1, 2026-10-31)

       A replay's cinematic mode (UserInterface.replayCinematic(), ReplayMode)
       hides everything round the picture so the screen recorder films the
       map and nothing else. On the expanded map that is its head line (with
       the hint), its legend, its hover card, the scale bar and the mouse
       cursor, and the pane's padding: the canvas fills the pane, which lies
       at the window's top (the header is gone) and fills the window.
       fitPane() sizes the canvas from padded(), so none of the padding is
       taken off it. The window-level half - the header, the rail, the
       construction panel, the toasts, the time bar - is UserInterface's.
       Nothing here is read by normal play: the flag is off until a replay
       turns it on.
       ===================================================================== */

    /** Whether the replay's cinematic mode is on for this view: the scale bar is not drawn, the head and the legend are hidden, the cursor is none. */
    private boolean cinematic;

    /** Holds the canvas's cursor at none while cinematic mode is on, whatever cursorFor() or a press asks for. */
    private final javafx.beans.value.ChangeListener<javafx.scene.Cursor> cursorOff = (o, was, now) -> {
        if (now != javafx.scene.Cursor.NONE) Kept.give(canvas.cursorProperty(), javafx.scene.Cursor.NONE);
    };

    /** No separate map head or padding since LND1-B. */
    private double padded(double px) { return 0; }

    /**
     * Cinematic mode on or off for the expanded map: the head, the legend, the hover card and the padding gone and the cursor
     * none, or all of it back as it was. The canvas is sized again to the pane, which must already lie at the window's top
     * (UserInterface.replayCinematic() lifts it first). A map that is not expanded keeps only the flag, which expand() reads.
     */
    void setCinematic(boolean on) {
        boolean was = cinematic;
        cinematic = on;
        if (!on && !was) return;        // normal play: nothing to put back
        canvas.cursorProperty().removeListener(cursorOff);
        if (on && expanded) {
            canvas.cursorProperty().addListener(cursorOff);
            Kept.give(canvas.cursorProperty(), javafx.scene.Cursor.NONE);
        } else if (expanded) {
            Kept.give(canvas.cursorProperty(), javafx.scene.Cursor.OPEN_HAND);
        }
        if (bigPane == null || !expanded) return;
        layMode();
        if (big != null) fitPane();
    }

    /**
     * The expanded map's view for the input log (InputRecorder): {1 on Earth else 0, a, b, scale, roll} - the globe's centre
     * latitude and longitude, its km a pixel and its roll, or the plane's centre x and y, its scale and 0 - or null when the
     * map is not expanded.
     */
    double[] replayView() {
        if (!expanded) return null;
        if (globe != null) return new double[] {1, globe.centreLat(), globe.centreLon(), globe.kmPx(), globe.roll()};
        return big == null ? null : new double[] {0, big.centreX(), big.centreY(), big.scale(), 0};
    }

    /** Another month of a replay's city, loaded whole, with the ground kept (UX5): what is worked out against a version that starts again at every load is worked out again. */
    void replayMonth() {
        draftsFailed = 0;
        requestDraw();
    }

    /** The city's map is another object (a replay's quick step swapped it): the view draws again, and the frame's keepUp() takes the new map, so a small map in the office and the expanded one both follow. */
    void replayChanged() {
        requestDraw();
    }

    /* =====================================================================
       REPLAY: THE CAMERA, THE PAINT BUDGET AND THE QUICK STEP (TR1, 2026-10-31)

       The camera's arithmetic is CameraPath (the glide, the fly, the smooth
       hand) and its state ReplayCamera's; this is the toolkit's half, which
       only applies what they say. Each frame (tick(), after keys()) it asks
       the camera for a Shot: a view to take whole (a glide, a fly) or a
       Move to ease on (the wheel, W A S D and the drift
       through the smooth hand), and applies it as a drag and a notch of the
       wheel do (the globe's set(), zoomAt(), pan(), then follow(); the
       plane's). In a replay the wheel's notches and W A S D's velocity go to
       the smooth hand instead of moving the view at once (replayWheel(),
       keys()), a replay paints REPLAY_FRAME_MS of tiles a frame, not
       FRAME_MS, and a quick step's new map is taken with its pictures
       (takingSameLand(), staleAll()). With no replay on, none of it runs:
       replayCamera() asks ui.replayCamera(), null outside a replay.
       ===================================================================== */

    /** The most a frame spends painting tiles in a replay, in ms: 24 - a replay computes no month, so a frame's whole share is the picture's, and a view reached by the camera comes in over two or three frames, not eight. */
    static final double REPLAY_FRAME_MS = 24;

    /** A gap between two camera frames longer than this, in seconds, is not time the camera moved in: 0.25 - the pump stops when the view is idle and a glide or a fly must not find the minutes gone by in its first frame. */
    static final double CAMERA_PAUSE_S = 0.25;

    /** Set while reset() runs for a replay's quick step: the pictures are kept, stale (staleAll()), not thrown out. */
    private boolean keepPictures;

    /** When the camera's last frame was taken, for its dt (0 when it has not run). */
    private long camNanos;

    /**
     * Whether the city's new map is a replay's quick step on the land on show: a replay is on and the new map is of the same world
     * as the one shown. The pictures are then kept (staleAll()) rather than thrown out, so the map does not repaint from nothing every
     * month the bar plays. A load (forget(), the whole month) keeps the full reset.
     */
    private boolean takingSameLand(CityMap next) {
        return ui.replayOn() && shownMap != null && tiles != null && next.worldKey().equals(shownMap.worldKey());
    }

    /**
     * Every kept picture made stale against the new map, none thrown out: a tile picture's version and key forgotten, so the next
     * paint() reads its inputs again and repaints it only if their stamp (a hash of the content, the same across maps) moved; a far
     * node keeps its ground (the expensive part, asked of WORKER) and is coloured again. The version and key counters of a CityMap
     * (changes(), the runs', siteGen) start again in every map, so neither is trusted across two. While a tile waits for its plans
     * (the new map has drawn none) its old picture stays on screen.
     */
    private void staleAll() {
        for (Pictures p : List.of(l0small, l0big, l1, l2)) {
            for (Img i : p.values()) {
                i.version = Long.MIN_VALUE;
                i.keyed = false;
            }
        }
        for (Img i : nodes.values()) {
            i.version = Long.MIN_VALUE;
            i.stamp = Long.MIN_VALUE;
        }
    }

    /** The expanded map's view as a camera view (month 0: the camera puts the month on), or null when it is not expanded: on Earth the globe's centre and km a pixel, elsewhere the plane's centre and pixels a plot. */
    CameraPath.View cameraView() {
        if (!expanded) return null;
        if (globe != null) return new CameraPath.View(true, globe.centreLat(), globe.centreLon(), globe.kmPx(), 0);
        return big == null ? null : new CameraPath.View(false, big.centreX(), big.centreY(), big.scale(), 0);
    }

    /** The widest view as a camera view, what Fit shows: on Earth the whole planet facing the city, on a generated world the whole world from its middle; null when the map is not expanded. */
    CameraPath.View cameraWhole() {
        if (!expanded) return null;
        if (globe != null) return new CameraPath.View(true, globe.cityLat(), globe.cityLon(), globe.mostKmPx(), 0);
        return big == null ? null : new CameraPath.View(false, World.SIDE / 2.0, World.SIDE / 2.0, big.leastScale(), 0);
    }

    /** A view taken whole (a glide's, a fly's, or one of a move's load): the globe set to it and the plane following, or the plane set. */
    private void applyCameraView(CameraPath.View v) {
        if (globe != null && v.globe()) {
            globe.set(v.a(), v.b(), v.scale());
            follow();
        } else if (globe == null && !v.globe()) {
            big.set(v.a(), v.b(), v.scale());
        } else {
            return;
        }
        if (card != null) Kept.give(card.visibleProperty(), false);
        dirty = true;
    }

    /** A view put on the expanded map by hand (TR2: Follow's logged view), as the camera's is, and what the smooth hand had still to ease let go (UX5); nothing when the map is not over the window or the view is of the other kind of ground. */
    void replayShowView(CameraPath.View v) {
        if (!expanded || v == null || (globe == null && big == null)) return;
        applyCameraView(v);
        ReplayCamera cam = ui.replayCamera();
        if (cam != null) cam.settle();
    }

    /** The smooth hand's step: the zoom about its anchor as the wheel's notch is applied, then the pan as a drag's. */
    private void applyMove(CameraPath.Move m) {
        if (m.zoom() != 1) {
            if (globe != null) globe.zoomAt(m.sx(), m.sy(), 1 / m.zoom());
            else big.zoomAt(m.sx(), m.sy(), m.zoom());
        }
        if (m.dx() != 0 || m.dy() != 0) {
            if (globe != null) globe.pan(m.dx(), m.dy());
            else big.pan(m.dx(), m.dy());
        }
        if (globe != null) follow();
        if (card != null) Kept.give(card.visibleProperty(), false);
        dirty = true;
    }

    /**
     * One frame of the replay's camera (tick()): W A S D's velocity to the smooth hand, then the camera's Shot applied. True while
     * it has more to do - a glide in flight, a move still easing - which keeps the frames coming. Nothing outside a replay; a map
     * that is not expanded has no camera to move, and a glide in flight is let go.
     */
    private boolean replayCamera() {
        ReplayCamera cam = ui.replayCamera();
        if (cam == null) {
            camNanos = 0;
            if (move != null) endMove();
            return false;
        }
        if (!expanded || big == null) {
            camNanos = 0;
            cam.mapGone();
            if (move != null) endMove();
            return false;
        }
        long now = System.nanoTime();
        double dt = camNanos == 0 ? 0 : (now - camNanos) / 1e9;
        camNanos = now;
        if (dt > CAMERA_PAUSE_S) dt = 0;        // the frames had stopped (the view was idle), or a load held this one up: a pause, not a jump
        javafx.stage.Window win = canvas.getScene() == null ? null : canvas.getScene().getWindow();
        if (win != null && !win.isFocused()) keyW = keyA = keyS = keyD = false;
        // (UX5) the plain ground's logged view is the view: a key re-enacted moves nothing of its own.
        double[] v = ui.replayHoldsGround() ? new double[2] : MapFrame.keyVelocity(keyW, keyA, keyS, keyD);
        if (v[0] != 0 || v[1] != 0 || (pressed && moved >= CLICK_SLOP)) cam.hand();
        cam.smooth().keys(v[0], v[1]);
        cam.smooth().centre(big.width() / 2, big.height() / 2);
        if (move != null && (move.serial != cam.serial() || !cam.holdsLoad())) {      // (CM1) the move ran out, was let go, cancelled, failed or replaced
            boolean unfinished = !move.running && move.serial == cam.serial();       // a load cancelled before its click: the view goes back to where the move begins
            endMove();
            if (unfinished) backToStart(cam);
        }
        if (cam.loading()) {
            camNanos = 0;
            if (move == null) beginMove(cam);
            return loadStep(cam);
        }
        if (cam.ready()) {          // (CM1) the start view held until the click
            camNanos = 0;
            return false;
        }
        boolean wasMoving = cam.moving();       // (CM1) a move's last frame leaves the camera idle, and is tallied
        ReplayCamera.Shot shot = cam.frame(dt);
        if (shot.view() != null) applyCameraView(shot.view());
        else if (shot.move() != null) applyMove(shot.move());
        if (shot.view() != null && move != null && move.running && !move.planned.contains(shot.view())) moveTally.offPlan++;
        if (wasMoving || cam.moving()) {
            tallyTasks = WORKER.asked();
            tallyEvicted = evictedNow();
            tallyThisFrame = true;
        }
        return shot.more() || move != null;      // (CM1) a move that ended is let go of on the next frame (endMove()): the pump must not stop before it, or the pins stay on an idle view
    }

    /** The wheel's notches in a replay: eased in by the smooth hand about the pointer, and a glide in flight let go; on a plain ground held to its log (UX5) nothing. False outside a replay, and the wheel moves the view at once. */
    private boolean replayWheel(double sx, double sy, double notches) {
        ReplayCamera cam = ui.replayCamera();
        if (cam == null || !expanded || big == null) return false;
        if (ui.replayHoldsGround()) return true;        // (UX5) the log has the view the turn left
        cam.hand();
        cam.smooth().wheel(sx, sy, notches);
        if (card != null) Kept.give(card.visibleProperty(), false);
        requestDraw();
        return true;
    }

    /* ----- the move loaded before it runs (CM1) ----- */

    /*
     * A replay's camera move loaded before it runs (CM1, 2026-11-03): Jerus films his trailer from a replay and a glide or a fly out
     * that reaches the screen before the worker has shows half of it black. A move therefore LOADS first (ReplayCamera.LOAD): loadStep()
     * takes the camera's plan views (ReplayCamera.planView(), ReplayCamera.PLAN_HZ a second of the move's own clock) one after another
     * and paints each with the real paint() until nothing it needs is missing (loadSettled()), up to LOAD_MAX_S, while the
     * caches are pinned (Pictures.pinned) so the walk does not let go of its own early views; then the move waits for a click and
     * runs on pictures that are all there. A move across months keeps, for each month, what the load saw (MoveLoad's store): a quick
     * step to another month makes a new CityMap whose district plans are not drawn and every picture stale, and the run takes the
     * month's pictures from the store (takeTile(), takeNode()) rather than ask the worker for them all again at every month.
     * {@code move} is null outside a loaded move, so the normal game runs none of this.
     */

    /** How long the worker may sit idle while a view of the load still lacks something before the load passes it, in seconds: 2 - a far node or chart the worker cannot ground never comes back, and the load is not held by it; the Ready line counts them. */
    static final double STUCK_S = 2;

    /** The overall seconds allowed for a replay move to load, including busy worker time: 120 leaves room for CM2's whole-disc and multi-month loads. */
    static final double LOAD_MAX_S = 120;

    /** The share of the heap still available at a load's start that it may add before stopping: 0.8 leaves headroom even for a city already using most of the heap. */
    static final double LOAD_HEAP_SHARE = 0.8;

    /** The height of the words written over the map while a move loads or waits for its click, in pixels: 28. */
    static final int LOAD_WORDS_PX = 28;

    /** A tile's picture as a month showed it: the stamp it was painted at and its own copy of the image (the cache paints a picture in place when its stamp moves). */
    private record TileCopy(long stamp, WritableImage image) { }

    /** A far node as a month showed it: the stamp and whether it was partial, and its own copies of the image and the colours. */
    private record NodeCopy(long stamp, boolean partial, WritableImage image, int[] pixels) { }

    /** What a loaded move holds: where the walk is, whether the run has begun, the views given up, and (for a move across months) the pictures each month showed. */
    private static final class MoveLoad {
        final int serial, of;
        final boolean months;
        final ReplayCity city;
        /** The plan's next view, the views passed, whether the view {@code next} is taken, and since when the worker has sat idle on it (0 for not idle). */
        int next, passed;
        boolean applied;
        long idleSince;
        final long started = System.nanoTime();
        final LoadMemory memory = new LoadMemory(heapUsed(), Runtime.getRuntime().maxMemory());
        boolean passing;
        boolean deficient;
        /** From the click's wait to the move's end: the run takes pictures from the store. */
        boolean running;
        /** The far nodes and chart nodes that were asked and never came back, when their view was passed. */
        final Set<Long> stuckNodes = new HashSet<>(), stuckCharts = new HashSet<>();
        final Set<Long> stuckTiles = new HashSet<>();
        final Set<CityMap.District> stuckPictures = new HashSet<>();
        /** Whether a view was passed whose deposits never came back: no view waits for them after (MWT1). */
        boolean stuckDeposits;
        /** Month, then (cache index and tile key) to the tile's picture; and (cache index and tile key) to the copies by stamp. */
        final HashMap<Integer, HashMap<Long, TileCopy>> tilesAt = new HashMap<>();
        final HashMap<Long, List<TileCopy>> tileCopies = new HashMap<>();
        /** Month, then node key to the node's picture; and node key to the copies. */
        final HashMap<Integer, HashMap<Long, NodeCopy>> nodesAt = new HashMap<>();
        final HashMap<Long, List<NodeCopy>> nodeCopies = new HashMap<>();
        /** Every view the load painted, so the run's tally can count a frame that showed any other (MoveTally.offPlan). */
        final Set<CameraPath.View> planned = new HashSet<>();

        MoveLoad(int serial, int of, boolean months, ReplayCity city) {
            this.serial = serial;
            this.of = of;
            this.months = months;
            this.city = city;
        }
    }

    /** The loaded move, or null (always, outside a replay's glide or fly). */
    private MoveLoad move;

    /** Whether a loaded move is running across months: the pictures come from its store. */
    private boolean moveRunning() { return move != null && move.running && move.months; }

    private void beginMove(ReplayCamera cam) {
        move = new MoveLoad(cam.serial(), cam.planViews(), cam.movesTime(), cam.moveCity());
        if (move.months) move.city.beginMove();
        pin(true);
    }

    /** The move ran out, was let go, cancelled, failed or replaced: the caches are let go of for room again, down to their sizes. */
    private void endMove() {
        if (move == null) return;
        if (move.months) move.city.endMove();
        move = null;
        pin(false);
        dirty = true;
    }

    /** Release a cancelled move synchronously, restoring a load's starting month and view before its map can detach. */
    void cancelMove(ReplayCamera cam) {
        boolean loading = move != null && !move.running;
        endMove();
        if (loading) backToStart(cam);
        requestDraw();
    }

    /** A load that did not reach its click, ended: the view and the month back to where the move begins. */
    private void backToStart(ReplayCamera cam) {
        CameraPath.View v0 = cam.startView();
        cam.showMonthOf(v0);
        keepUp();
        applyCameraView(v0);
    }

    private void pin(boolean on) {
        for (Pictures p : List.of(l0small, l0big, l1, l2, nodes, charts)) {
            p.pinned = on;
            if (!on) p.trim();
        }
        farFields.pin(on);
        nearFields.pin(on);
        islandRead.pin(on);
    }

    /**
     * One frame of the load, within REPLAY_FRAME_MS: the plan's views from the next one on, each taken (and its month shown), painted
     * with the real paint() and left only when loadSettled() says it lacks nothing. A view that painted something is looked at
     * again at once; one waiting on the worker waits for the next frame. A view the worker sits idle on for STUCK_S is passed. True
     * while there are frames to come.
     */
    private boolean loadStep(ReplayCamera cam) {
        MoveLoad m = move;
        long until = System.nanoTime() + (long) (REPLAY_FRAME_MS * 1e6);
        while (true) {
            if (System.nanoTime() - m.started >= (long) (LOAD_MAX_S * 1e9)) {
                cam.loadFailed("the move reached the " + (int) LOAD_MAX_S + " s load limit: shorten it or zoom less");
                endMove();
                backToStart(cam);
                return false;
            }
            if (m.memory.over(MapView::heapUsed, System::gc)) {
                Runtime rt = Runtime.getRuntime();
                long used = heapUsed() >> 20, most = rt.maxMemory() >> 20;
                cam.loadFailed("the move needs more memory than the game has (" + used + " of " + most + " MB): shorten it or zoom less");
                endMove();
                backToStart(cam);
                return false;
            }
            if (m.next >= m.of) {
                CameraPath.View v0 = cam.startView();
                cam.showMonthOf(v0);
                keepUp();
                applyCameraView(v0);
                m.running = true;
                cam.loadDone(m.passed);
                requestDraw();
                return true;
            }
            if (!m.applied) {
                CameraPath.View v = cam.planView(m.next);
                cam.showMonthOf(v);
                keepUp();
                applyCameraView(v);
                m.planned.add(v);
                m.applied = true;
            }
            long tasks = WORKER.asked();
            boolean wasDirty = dirty;
            dirty = false;
            boolean more = tiles != null && paint(until);
            boolean painted = dirty;
            dirty = dirty || wasDirty;
            if (more) break;
            if (painted) {
                if (System.nanoTime() > until) break;
                continue;
            }
            if (WORKER.asked() == tasks && loadSettled(m)) {
                if (m.months) scanView(m, true, cam.shownMonth());
                if (m.deficient) m.passed++;
                m.next++;
                m.applied = false;
                m.deficient = false;
                m.idleSince = 0;
                if (System.nanoTime() > until) break;
                continue;
            }
            if (WORKER.getActiveCount() == 0 && WORKER.getQueue().isEmpty() && !pictureComing()) {
                long now = System.nanoTime();
                if (m.idleSince == 0) {
                    m.idleSince = now;
                } else if (now - m.idleSince > (long) (STUCK_S * 1e9)) {
                    passView(m);
                    continue;
                }
            } else {
                m.idleSince = 0;
            }
            break;
        }
        cam.loading(m.next, m.of, m.passed);
        return true;
    }

    /** Give an idle, incomplete view up once, remembering requests and visible cells that were never requested (CM1b). */
    private void passView(MoveLoad m) {
        m.passed++;
        m.stuckNodes.addAll(nodesAsked);
        m.stuckCharts.addAll(chartsAsked);
        m.stuckPictures.addAll(picturesAsked);
        if (!depositsLoaded()) m.stuckDeposits = true;
        m.passing = true;
        try { scanView(m, false, 0); } finally { m.passing = false; }
        m.next++;
        m.applied = false;
        m.deficient = false;
        m.idleSince = 0;
    }

    private static long heapUsed() {
        Runtime rt = Runtime.getRuntime();
        return rt.totalMemory() - rt.freeMemory();
    }

    /** A load's incremental heap budget, with at most one collection across all its views (CM1b). */
    static final class LoadMemory {
        final long limit;
        boolean collected;

        LoadMemory(long start, long most) {
            limit = start + (long) (LOAD_HEAP_SHARE * Math.max(0, most - start));
        }

        boolean over(java.util.function.LongSupplier used, Runnable collect) {
            if (used.getAsLong() <= limit) return false;
            if (!collected) {
                collected = true;
                collect.run();
            }
            return used.getAsLong() > limit;
        }
    }

    /** The view as it stands lacks nothing, outside a move: loadSettled() with nothing passed (ReplayMoveProbe's and ReplayCheck's wait for a still view). */
    boolean viewSettled() { return loadSettled(NO_MOVE); }

    /** Whether the map is in sight (Arrival, REV-SSP1): its pane on the ground, or the land office's hero, in a window that shows, it and every parent visible. */
    boolean onShow() {
        javafx.scene.Node n = expanded ? bigPane : smallBox;
        javafx.scene.Scene s = n == null ? null : n.getScene();
        if (s == null || s.getWindow() == null || !s.getWindow().isShowing()) return false;
        for (javafx.scene.Node p = n; p != null; p = p.getParent()) if (!p.isVisible()) return false;
        return true;
    }

    /** A move with nothing passed and nothing kept, for viewSettled(). */
    private static final MoveLoad NO_MOVE = new MoveLoad(0, 0, false, null);

    /** Whether a loaded move is held (CM1: ReplayMoveProbe.check(), which ReplayCheck 5d runs). */
    boolean moveHeld() { return move != null; }

    /** How many of the six picture caches are pinned (CM1: as moveHeld(); 6 while a move is loaded, 0 otherwise). */
    int cachesPinned() {
        int n = 0;
        for (Pictures p : List.of(l0small, l0big, l1, l2, nodes, charts)) if (p.pinned) n++;
        return n;
    }

    /** The frames tick() has drawn since this view was made (CM1: ReplayCheck 5d's "the normal game draws its map"). */
    long framesDrawn() { return framesDrawn; }

    /** Whether the map's pump is running, a frame asked for (FrameBench: the map gone idle). */
    boolean pumping() { return running; }

    /** Whether W, A, S or D is held on the map (FrameBench: the keys handed away). */
    boolean panHeld() { return keyW || keyA || keyS || keyD; }

    /** A frame asked for though no input came (Frame.place(), REV-UX2): a redraw of the window with the map in sight, a
     *  month or a building, reaches a map whose pump has stopped with nothing to draw. */
    void wake() { requestDraw(); }

    /** W, A, S and D let go: the keys handed to the page or to nothing (UserInterface.panKeysTo(), REV-UX2), whose key-ups
     *  the map no longer hears, as keys() lets them go when the window loses the focus. */
    void releaseKeys() {
        keyW = keyA = keyS = keyD = false;
        keyNanos = 0;
    }

    private long framesDrawn;

    /**
     * Whether the view as it stands lacks nothing: no far node, district picture or chart node is asked of WORKER and not back (but
     * those a passed view left stuck), and everything the draw would read is in and current - on the plane at a tile level every tile
     * in view has a picture, at FAR every node has its colours and is not a partial one still waiting for pictures it would be given;
     * on the globe in the GROUND tier the same for the plane's nodes near the city and every chart node in range. The PICTURE tier
     * lacks nothing but the planet's first picture while it is being made; and the deposits a view on the plane draws are in hand (MWT1).
     */
    private boolean loadSettled(MoveLoad m) {
        if (tiles == null) return false;
        for (Long k : nodesAsked) if (!m.stuckNodes.contains(k)) return false;
        for (Long k : chartsAsked) if (!m.stuckCharts.contains(k)) return false;
        for (CityMap.District d : picturesAsked) {
            if (!m.stuckPictures.contains(d)) return false;
            m.deficient = true;
        }
        if (m.stuckDeposits) m.deficient = true;
        else if (!depositsLoaded()) return false;
        return islandsLoaded() && !pictureComing() && scanView(m, false, 0);
    }

    /** A loaded plane move waits for the hatch as well as the deposits; complete answers are pinned across its months. */
    private boolean islandsLoaded() {
        Game g = ui.game;
        return onGlobe() || !g.getLandManager().getLandmasses().anyUnlinked() || islands(g, g.getCityLand()) != null;
    }

    /** Whether the deposits the view as it stands draws are in hand, or the world's cells they are found in; else they are asked of WORKER (MWT1). */
    private boolean depositsLoaded() {
        if (onGlobe() || !ui.prefs.isResourcesOnMap()) return true;
        CityLand land = ui.game.getCityLand();
        LandMarket market = ui.game.getLandManager().getMarket();
        int level = frame().level();
        if (level == MapFrame.L1 || level == MapFrame.L2) return dotsFound(land, market);
        return level != MapFrame.FAR || farFields.loaded(land, landKey(land, market), frame(), this::readAway);
    }

    /** Whether the view as it stands is the planet's and the planet's first picture is being made: what a move's load waits for since it is no longer made as the city opens (MWT1). */
    private boolean pictureComing() {
        if (!onGlobe()) return false;
        pictureUp();
        return globeData != null && GlobePicture.best(globeData) == null && GlobePicture.making(globeData);
    }

    /** The cells of the view being loaded, as loadSettled() reads them; with {@code record} (the view settled, a move across months) each is copied into the month's store. */
    private boolean scanView(MoveLoad m, boolean record, int month) {
        if (onGlobe()) {
            if (globe.tier() != GlobeFrame.GROUND) return true;
            long[] r = globeNodes(globe);
            if (r != null) {
                MapFrame pf = new MapFrame(globe.width(), globe.height());
                pf.set(globe.planeX(), globe.planeY(), globe.planeScale());
                if (!nodesHold(m, r[0], r[1], r[2], r[3], r[4], pf, record, month)) return false;
            }
            long[] cr = chartNodes(globe);
            if (cr != null && !record) {
                for (long ny = cr[4]; ny <= cr[5]; ny++) {
                    for (long nx = cr[2]; nx <= cr[3]; nx++) {
                        long key = chartKey(cr[1], cr[0], nx, ny);
                        if (m.stuckCharts.contains(key)) { m.deficient = true; continue; }
                        Img img = charts.get(key);
                        if (img == null || img.pixels == null) {
                            if (m.passing) m.stuckCharts.add(key); else return false;
                        }
                    }
                }
            }
            return true;
        }
        MapFrame f = frame();
        int level = f.level();
        if (level == MapFrame.FAR) return nodesHold(m, f.nodePlots(), f.nodeX0(), f.nodeX1(), f.nodeY0(), f.nodeY1(), f, record, month);
        Pictures pictures = picturesFor(level, MapFrame.tilePx(level, f.scale()));
        int cache = cacheIndex(pictures);
        for (long[] t : tilesInView(f)) {
            long key = MapTiles.key(t[0], t[1]);
            long slot = ((long) cache << 58) ^ key;
            if (m.stuckTiles.contains(slot)) { m.deficient = true; continue; }
            Img img = pictures.get(key);
            if (img == null || img.image == null || img.version != version) {
                if (m.passing) { m.stuckTiles.add(slot); continue; }
                return false;
            }
            if (record) storeTile(m, month, cache, key, img);
        }
        return true;
    }

    /** The far nodes nx0 to nx1 and ny0 to ny1 at `plots` a pixel all coloured and current (and, with `record`, copied into the month's store); `asker` is the frame the pictures they lack are asked for by (paintNodes()). */
    private boolean nodesHold(MoveLoad m, long plots, long nx0, long nx1, long ny0, long ny1, MapFrame asker, boolean record, int month) {
        long kept = shownMap.picturesKept();
        Boolean fits = null;
        for (long ny = ny0; ny <= ny1; ny++) {
            for (long nx = nx0; nx <= nx1; nx++) {
                long key = nodeKey(plots, nx, ny);
                if (m.stuckNodes.contains(key)) { m.deficient = true; continue; }
                Img img = nodes.get(key);
                if (img == null || img.image == null || img.pixels == null || img.version != version) {
                    if (m.passing) { m.stuckNodes.add(key); continue; }
                    return false;
                }
                if (img.partial && img.pictures != kept) {
                    if (fits == null) fits = tiles.picturesFit(asker);
                    if (fits) {
                        if (m.passing) { m.stuckNodes.add(key); continue; }
                        return false;
                    }
                }
                if (record) storeNode(m, month, key, img);
            }
        }
        return true;
    }

    private int cacheIndex(Pictures p) { return p == l0small ? 0 : p == l0big ? 1 : p == l1 ? 2 : 3; }

    /** A tile's picture kept as the month showed it: one copy for each stamp the tile was painted at, whatever month showed it. */
    private void storeTile(MoveLoad m, int month, int cache, long key, Img img) {
        long slot = ((long) cache << 58) ^ key;
        HashMap<Long, TileCopy> at = m.tilesAt.computeIfAbsent(month, k -> new HashMap<>());
        TileCopy have = at.get(slot);
        if (have != null && have.stamp() == img.stamp) return;
        List<TileCopy> copies = m.tileCopies.computeIfAbsent(slot, k -> new ArrayList<>());
        TileCopy c = null;
        for (TileCopy x : copies) {
            if (x.stamp() == img.stamp) {
                c = x;
                break;
            }
        }
        if (c == null) {
            c = new TileCopy(img.stamp, new WritableImage(img.image.getPixelReader(), (int) img.image.getWidth(), (int) img.image.getHeight()));
            copies.add(c);
        }
        at.put(slot, c);
    }

    /** A far node kept as the month showed it: one copy for each stamp (and partial or not) the node was coloured at. */
    private void storeNode(MoveLoad m, int month, long key, Img img) {
        HashMap<Long, NodeCopy> at = m.nodesAt.computeIfAbsent(month, k -> new HashMap<>());
        NodeCopy have = at.get(key);
        if (have != null && have.stamp() == img.stamp && have.partial() == img.partial) return;
        List<NodeCopy> copies = m.nodeCopies.computeIfAbsent(key, k -> new ArrayList<>());
        NodeCopy c = null;
        for (NodeCopy x : copies) {
            if (x.stamp() == img.stamp && x.partial() == img.partial) {
                c = x;
                break;
            }
        }
        if (c == null) {
            int n = MapFrame.NODE_PX;
            c = new NodeCopy(img.stamp, img.partial, new WritableImage(img.image.getPixelReader(), n, n), img.pixels.clone());
            copies.add(c);
        }
        at.put(key, c);
    }

    /** A stale tile picture given the month's copy from the store, current against the map; false where the store has none for it (the month on screen is the camera's). */
    private boolean takeTile(Img img, int cacheIndex, long key) {
        ReplayCamera cam = ui.replayCamera();
        HashMap<Long, TileCopy> at = cam == null ? null : move.tilesAt.get(cam.shownMonth());
        TileCopy c = at == null ? null : at.get(((long) cacheIndex << 58) ^ key);
        if (c == null) return false;
        img.image = c.image();
        img.stamp = c.stamp();
        img.version = version;
        img.keyed = false;
        dirty = true;
        return true;
    }

    /** ...and a stale far node given the month's colours; on a miss its image and colours are let go (they may be the store's, not to be painted over) and the node is coloured the normal way. */
    private boolean takeNode(Img img, long key, long picturesKept) {
        ReplayCamera cam = ui.replayCamera();
        HashMap<Long, NodeCopy> at = cam == null ? null : move.nodesAt.get(cam.shownMonth());
        NodeCopy c = at == null ? null : at.get(key);
        if (c == null) {
            img.image = null;
            img.pixels = null;
            return false;
        }
        img.image = c.image();
        img.pixels = c.pixels();
        img.partial = c.partial();
        img.pictures = picturesKept;
        img.stamp = c.stamp();
        img.version = version;
        dirty = true;
        return true;
    }

    /**
     * The map while a move loads: nothing but the words (ReplayCamera.overlay()) on the plain ground - the walk jumps through the
     * move's views and what it paints is not for the eye. False (draw as usual) outside a load, and once the load waits for its click.
     */
    private boolean drawLoading() {
        if (!loading()) return false;
        ReplayCamera cam = ui.replayCamera();
        GraphicsContext gc = canvas.getGraphicsContext2D();
        gc.setFill(colour(TileRaster.VOID));
        gc.fillRect(0, 0, canvas.getWidth(), canvas.getHeight());
        boatsLive = false;
        trucksStand = 0;
        String words = cam == null ? null : cam.overlay();
        if (words != null) overWords(gc, words);
        return true;
    }

    /** Whether a replay's move is being loaded, and the canvas holds its words alone. */
    private boolean loading() { return move != null && !move.running; }

    /** The map as usual, and over it the words of a loaded move waiting for its click ("Ready - click to run"). */
    private void drawReady() {
        if (move == null || !move.running) return;
        ReplayCamera cam = ui.replayCamera();
        String words = cam == null ? null : cam.overlay();
        if (words != null) overWords(canvas.getGraphicsContext2D(), words);
    }

    /** Words in a box in the middle of the canvas. */
    private void overWords(GraphicsContext gc, String words) {
        double w = canvas.getWidth(), h = canvas.getHeight();
        javafx.scene.text.Font font = Palette.Fonts.monoFont(LOAD_WORDS_PX);
        double tw = widthOf(words, font, callWidths), pad = LOAD_WORDS_PX, bw = tw + 2 * pad, bh = LOAD_WORDS_PX + pad;
        double line = gc.getLineWidth();
        gc.setFill(Color.web(Palette.PANEL, 0.94));
        gc.fillRect(w / 2 - bw / 2, h / 2 - bh / 2, bw, bh);
        gc.setLineWidth(1);
        gc.setStroke(Color.web(Palette.EDGE));
        gc.strokeRect(w / 2 - bw / 2, h / 2 - bh / 2, bw, bh);
        gc.setLineWidth(line);
        gc.setFont(font);
        gc.setFill(Color.web(Palette.TEXT_HEAD));
        gc.setTextAlign(TextAlignment.CENTER);
        gc.setTextBaseline(VPos.CENTER);
        gc.fillText(words, w / 2, h / 2);
        gc.setTextAlign(TextAlignment.LEFT);
        gc.setTextBaseline(VPos.BASELINE);
    }

    /** A press on the map while a loaded move waits for it runs the move; one while it loads does nothing (the map under the words is not the eye's; Escape cancels); nothing outside a replay. */
    private boolean replayRunsOnClick() {
        ReplayCamera cam = ui.replayCamera();
        if (cam == null) return false;
        if (cam.loading()) return true;
        if (!cam.ready()) return false;
        cam.run();
        requestDraw();
        return true;
    }

    /* ----- CM1: what a camera move shows unpainted (MoveTally) ----- */

    /**
     * What each frame of a replay's glide or fly showed that was not painted, counted (CM1, 2026-11-02): per frame the cells (a plane
     * tile or far node, a globe plane node or chart node, a sampled screen point on the globe) drawn as nothing (black: VOID), from a
     * stand-in (coarse: another level's picture of the tile, or on the globe what falls to beyond() - the carried picture or the
     * planet's), or from a picture of an older month or map (stale); plus the frames drawn at half resolution, the WORKER tasks
     * submitted and the pictures let go (evicted) while the move ran, and the gap between frames. Totals, and the same by where the
     * frame drew: "L0", "L1", "L2", "FAR" on the plane, "GROUND" and "PICTURE" on the globe. Taken in tallyMove(), only for frames of a
     * replay camera's GLIDE or FLY (tick()), and read on the FX thread (ReplayMoveProbe prints report()). The tally's own lookups run
     * in the frame it counts, so its cost is in the gaps it reports.
     *
     * <p>WHY IT EXISTS (CM1): Jerus films his trailer from a replay and "half the screen is black while you zoom out well". The batch
     * loads a whole move before it runs; it measures first, so it can say which cause makes the black frames - tiles not drawn in time,
     * the worker behind, pictures let go for room, a stand-in showing, a half-resolution draw - and its last check asserts on these
     * figures.
     */
    static final class MoveTally {
        /** Frames tallied; of them the ones with anything black, coarse or stale; and those a globe drew at half resolution. */
        long frames, unpaintedFrames, halfFrames;
        /** Cells drawn as nothing, from a stand-in, from an older version: each summed over the frames. */
        long black, coarse, stale;
        /** WORKER tasks submitted, and pictures let go by the caches, during the frames (from the camera's frame to the tally's, summed). */
        long asks, evicted;
        /** Frames whose asks came out below nothing: none can, Worker.asked() only grows (FB7: getTaskCount() could, under load). */
        long asksBelowNothing;
        /** Frames of a loaded move's run that showed a view its load never painted (CM1: the run stays on the plan, at any frame rate). */
        long offPlan;
        /** The gaps between consecutive tallied frames, summed and the worst, in nanoseconds (the first frame after reset() has no gap). */
        long frameNanosSum, worstFrameNanos;
        /** By where the frame drew: {frames, unpainted frames, black, coarse, stale}. */
        final Map<String, long[]> byWhere = new LinkedHashMap<>();

        private static final String[] WHERES = { "L0", "L1", "L2", "FAR", "GROUND", "PICTURE" };
        private long lastNanos;
        private boolean timed;

        /** Back to nothing counted: a move is about to begin. */
        void reset() {
            frames = unpaintedFrames = halfFrames = black = coarse = stale = asks = evicted = offPlan = frameNanosSum = worstFrameNanos = asksBelowNothing = 0;
            byWhere.clear();
            lastNanos = 0;
            timed = false;
        }

        /** One frame taken at {@code now} (System.nanoTime()): what it drew from, what it showed unpainted, and what it cost the worker and the caches. */
        void frame(long now, String where, long blackCells, long coarseCells, long staleCells, boolean half, long asked, long letGo) {
            frames++;
            if (timed) {
                long gap = now - lastNanos;
                frameNanosSum += gap;
                worstFrameNanos = Math.max(worstFrameNanos, gap);
            }
            lastNanos = now;
            timed = true;
            boolean unpainted = blackCells + coarseCells + staleCells > 0;
            if (unpainted) unpaintedFrames++;
            if (half) halfFrames++;
            black += blackCells;
            coarse += coarseCells;
            stale += staleCells;
            asks += asked;
            if (asked < 0) asksBelowNothing++;
            evicted += letGo;
            long[] w = byWhere.computeIfAbsent(where, k -> new long[5]);
            w[0]++;
            if (unpainted) w[1]++;
            w[2] += blackCells;
            w[3] += coarseCells;
            w[4] += staleCells;
        }

        /** The tally in a few lines: the totals, a line for each place the frames drew, and the frame rate. */
        String report() {
            java.util.Locale root = java.util.Locale.ROOT;
            StringBuilder sb = new StringBuilder();
            sb.append(String.format(root, "  frames %d, unpainted %d, half resolution %d%n", frames, unpaintedFrames, halfFrames));
            sb.append(String.format(root, "  black %d, coarse %d, stale %d; worker asks %d, pictures let go %d, off the plan %d%n", black, coarse, stale, asks, evicted, offPlan));
            for (String where : WHERES) {
                long[] w = byWhere.get(where);
                if (w != null) sb.append(String.format(root, "  %-8s frames %d, unpainted %d, black %d, coarse %d, stale %d%n", where, w[0], w[1], w[2], w[3], w[4]));
            }
            if (frames > 1 && frameNanosSum > 0) {
                double meanMs = frameNanosSum / 1e6 / (frames - 1);
                sb.append(String.format(root, "  frame gap mean %.1f ms (%.0f fps), worst %.1f ms%n", meanMs, 1000 / meanMs, worstFrameNanos / 1e6));
            } else {
                sb.append("  frame gap: fewer than two frames\n");
            }
            return sb.toString();
        }
    }

    private final MoveTally moveTally = new MoveTally();

    /** The camera move tally (CM1), for ReplayMoveProbe: reset it before a move, read it after. */
    MoveTally moveTally() { return moveTally; }

    /** Set by replayCamera() for a frame of a glide or fly, and cleared by tick() when it has tallied the frame; WORKER's asks (Worker.asked()) and the caches' evictions as that frame began. */
    private boolean tallyThisFrame;
    private long tallyTasks, tallyEvicted;

    /** Every cache's evictions summed (Pictures.evicted). */
    private long evictedNow() {
        return l0small.evicted + l0big.evicted + l1.evicted + l2.evicted + nodes.evicted + charts.evicted;
    }

    /**
     * The frame tick() has just painted and drawn, counted into the move tally (CM1): its cells looked up as the draw looked them up
     * (drawTiles(), drawNodes(), drawGlobePart()), in the draw's order, so the caches' access order is the one the draw left. It reads
     * what the draw read and changes nothing of the view's, and asks WORKER nothing. On the globe the picture tier is the planet's own
     * and counts only as a frame; the ground tier counts the plane's nodes and the chart nodes in range that are not in (or are
     * stale), and the on-planet points sampled every 32 px that neither the plane nor a chart draws, which are drawn from beyond(): during
     * a move the carried picture or the planet's coarse one.
     */
    private void tallyMove() {
        long black = 0, coarse = 0, stale = 0;
        String where;
        boolean half = false;
        if (onGlobe()) {
            half = globeHalf;
            if (globe.tier() == GlobeFrame.PICTURE) {
                where = "PICTURE";
            } else {
                where = "GROUND";
                long plots = MapFrame.nodePlotsAt(globe.planeScale());
                long[] r = globeNodes(globe);
                if (r != null) {
                    for (long ny = r[3]; ny <= r[4]; ny++) {
                        for (long nx = r[1]; nx <= r[2]; nx++) {
                            Img img = nodes.get(nodeKey(plots, nx, ny));
                            if (img == null || img.pixels == null) coarse++;
                            else if (img.version != version) stale++;
                        }
                    }
                }
                long[] cr = chartNodes(globe);
                if (cr != null) {
                    for (long ny = cr[4]; ny <= cr[5]; ny++) {
                        for (long nx = cr[2]; nx <= cr[3]; nx++) {
                            Img img = charts.get(chartKey(cr[1], plots, nx, ny));
                            if (img == null || img.pixels == null) coarse++;
                        }
                    }
                }
                double w = globe.width(), h = globe.height();
                for (double sy = 16; sy < h; sy += 32) {
                    for (double sx = 16; sx < w; sx += 32) {
                        if (globe.onPlanet(sx, sy) && !(globe.drawsHold(sx, sy) || globe.chartHolds(sx, sy, move != null))) coarse++;
                    }
                }
            }
        } else {
            MapFrame f = frame();
            int level = f.level();
            where = level == MapFrame.FAR ? "FAR" : level == MapFrame.L0 ? "L0" : level == MapFrame.L1 ? "L1" : "L2";
            boolean drawn = tiles != null;      // draw() paints no map without one: every cell is VOID
            if (level == MapFrame.FAR) {
                long plots = f.nodePlots();
                for (long ny = f.nodeY0(); ny <= f.nodeY1(); ny++) {
                    for (long nx = f.nodeX0(); nx <= f.nodeX1(); nx++) {
                        Img img = drawn ? nodes.get(nodeKey(plots, nx, ny)) : null;
                        if (img == null || img.image == null) black++;
                        else if (img.version != version) stale++;
                    }
                }
            } else {
                // The picture of a tile and its stand-ins, as drawTiles() builds and walks them (keep the two in step).
                int px = MapFrame.tilePx(level, f.scale());
                Pictures here = picturesFor(level, px);
                List<Pictures> standIns = new ArrayList<>();
                for (Pictures p : List.of(l2, l1, l0small, l0big)) if (p != here) standIns.add(p);
                if (level == MapFrame.L0 && px >= MapFrame.BIG_TILE_PX) {
                    standIns.remove(l0small);
                    standIns.add(0, l0small);
                }
                for (long ty = f.tileY0(); ty <= f.tileY1(); ty++) {
                    for (long tx = f.tileX0(); tx <= f.tileX1(); tx++) {
                        if (!drawn) {
                            black++;
                            continue;
                        }
                        long key = MapTiles.key(tx, ty);
                        Img img = here.get(key);
                        boolean own = img != null;
                        if (img == null) {
                            for (Pictures p : standIns) {
                                img = p.get(key);
                                if (img != null) break;
                            }
                        }
                        if (img == null || img.image == null) black++;
                        else if (!own) coarse++;
                        else if (img.version != version) stale++;
                    }
                }
            }
        }
        moveTally.frame(System.nanoTime(), where, black, coarse, stale, half, WORKER.asked() - tallyTasks, evictedNow() - tallyEvicted);
    }
}
