package ham.citybuildersim.ui;

import ham.citybuildersim.Deposit;
import ham.citybuildersim.DepositMarks;
import ham.citybuildersim.Game;
import ham.citybuildersim.GlobeFrame;
import ham.citybuildersim.MapFrame;
import ham.citybuildersim.MapTiles;
import ham.citybuildersim.World;
import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Callable;
import java.util.concurrent.FutureTask;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.TimeoutException;
import javafx.application.Platform;
import javafx.stage.Stage;
import javafx.stage.StageStyle;

/**
 * The game's window on a city, its map the main view, for MapWaitCheck (MWT1): zoomed a notch at a time, asked whether the screen's thread
 * answers, and what the map has asked for and drawn.
 *
 * WHY. The map's waits are the screen's thread's: they are seen only in the window, with the map's worker, the planet's picture and the
 * screen all reading the planet's data. The stage is transparent and off the screen, as SteadyBench's is.
 */
public final class MapWaitBench {

    /** The screen's thread has stopped answering when it does not run a call in this long (s): far past a slow machine's frame, and only ever waited out by a map that waits. */
    public static final int ANSWERS_S = 120;

    private final Game g;
    private final UserInterface ui;
    private final Stage stage;

    /** Why JavaFX cannot start here, or null when it is up. */
    public static String startJavaFx() { return FollowBench.startJavaFx(); }

    /** The game's window on this city as it lands after a load: the map on the ground. */
    public MapWaitBench(Game g) throws Exception {
        this.g = g;
        Object[] made = fx(() -> {
            UserInterface u = new UserInterface(g);
            Stage s = new Stage();
            s.initStyle(StageStyle.UNDECORATED);
            s.setOpacity(0);
            u.start(s);
            s.setFullScreen(false);
            s.setMaximized(false);
            s.setX(-5000);
            s.setY(0);
            s.setWidth(PagePictures.WIDTH);
            s.setHeight(PagePictures.HEIGHT);
            PagePictures.call(u, "anotherCity");
            PagePictures.call(u, "openCity");
            if (!u.currentScreen.equals(Frame.GROUND)) u.frame.showGround();
            return new Object[] { u, s };
        });
        ui = (UserInterface) made[0];
        stage = (Stage) made[1];
    }

    /** Runs on the screen's thread and waits for the answer, ANSWERS_S at most (a TimeoutException): what a map that waits fails. */
    public static <T> T fx(Callable<T> c) throws Exception {
        FutureTask<T> t = new FutureTask<>(c);
        Platform.runLater(t);
        return t.get(ANSWERS_S, TimeUnit.SECONDS);
    }

    /** Whether the screen's thread answers. */
    public static boolean answers() throws Exception {
        try {
            fx(() -> null);
            return true;
        } catch (TimeoutException e) {
            return false;
        }
    }

    private MapView map() { return ui.landScreen.mapView(); }

    private static Object get(Object of, String field) throws Exception {
        var f = of.getClass().getDeclaredField(field);
        f.setAccessible(true);
        return f.get(of);
    }

    private GlobeFrame globe() throws Exception { return (GlobeFrame) get(map(), "globe"); }

    /** Whether the map is over the window on the Earth: its globe made. */
    public boolean open() throws Exception {
        for (int i = 0; i < ANSWERS_S * 10; i++) {
            if (fx(() -> (Boolean) get(map(), "expanded") && globe() != null)) return true;
            Thread.sleep(100);
        }
        return false;
    }

    /** Left alone until the worker has nothing to do and has handed back what it did, four looks running: false where it was still at it after ANSWERS_S. `held` for a worker that is held on purpose: a few frames, and true. */
    public boolean settle(boolean held) throws Exception {
        long until = System.nanoTime() + TimeUnit.SECONDS.toNanos(ANSWERS_S);
        int still = 0;
        while (still < 4) {
            Thread.sleep(40);
            boolean quiet = held || MapView.WORKER.getActiveCount() == 0 && MapView.WORKER.getQueue().isEmpty();
            fx(() -> null);
            still = quiet ? still + 1 : 0;
            if (System.nanoTime() > until) return false;
        }
        return true;
    }

    /** Left alone until it draws no more - no frame in fifteen of the screen's turns running: false where it was drawing still after ANSWERS_S. */
    public boolean idle() throws Exception {
        long until = System.nanoTime() + TimeUnit.SECONDS.toNanos(ANSWERS_S), was = -1;
        for (int still = 0; still < 15; ) {
            Thread.sleep(30);
            long now = drawn();
            still = now == was ? still + 1 : 0;
            was = now;
            if (System.nanoTime() > until) return false;
        }
        return true;
    }

    private Object call(String method, Class<?>[] kinds, Object... with) throws Exception {
        var m = MapView.class.getDeclaredMethod(method, kinds);
        m.setAccessible(true);
        return m.invoke(map(), with);
    }

    /** Nothing read for the deposits on the worker, and come back: what the map does for what it read, and no more. */
    public void deposits() throws Exception { fx(() -> call("readAway", new Class<?>[] { Runnable.class, Runnable.class }, (Runnable) () -> { }, (Runnable) () -> { })); }

    /** A tile's ground out of view asked of the worker: whether it was not in hand. */
    public boolean ground(long tx, long ty) throws Exception {
        return fx(() -> {
            boolean away = ((MapTiles) get(map(), "tiles")).groundAway(tx, ty);
            call("askGround", new Class<?>[] { long.class, long.class }, tx, ty);
            return away;
        });
    }

    /** Whether a tile's ground is in hand. */
    public boolean inHand(long tx, long ty) throws Exception { return fx(() -> !((MapTiles) get(map(), "tiles")).groundAway(tx, ty)); }

    /** Whether a tile's ground came back unread. */
    public boolean givenUp(long tx, long ty) throws Exception { return fx(() -> ((java.util.Set<?>) get(get(map(), "tiles"), "groundUnread")).contains(MapTiles.key(tx, ty))); }

    /** The view's version moved: what the map does about the ground that could not be read. */
    public void groundAgain() throws Exception { fx(() -> { ((MapTiles) get(map(), "tiles")).groundAgain(); return null; }); }

    /** The tiles a replay's quick step leaves: another map's of the same world, the ground in hand theirs (TR1). */
    public void stepped() throws Exception {
        fx(() -> {
            var f = MapView.class.getDeclaredField("tiles");
            f.setAccessible(true);
            MapTiles was = (MapTiles) f.get(map());
            f.set(map(), new MapTiles(was.map(), was));
            return null;
        });
    }

    /** The pointer over the middle of the view, every tile's ground let go first: whether the one under it is still not in hand. */
    public boolean hoverAway() throws Exception {
        return fx(() -> {
            MapFrame f = (MapFrame) get(map(), "big");
            MapTiles t = (MapTiles) get(map(), "tiles");
            long tx = Math.floorDiv((long) Math.floor(f.plotX(f.width() / 2)), World.TILE), ty = Math.floorDiv((long) Math.floor(f.plotY(f.height() / 2)), World.TILE);
            ((java.util.Map<?, ?>) get(t, "terrain")).clear();
            call("hover", new Class<?>[] { double.class, double.class }, f.width() / 2, f.height() / 2);
            return f.level() == MapFrame.L0 && t.ready(tx, ty) && t.groundAway(tx, ty);
        });
    }

    /** Deposits asked of the worker whose reading throws an Error: whether they come back. */
    public boolean depositsThrow() throws Exception {
        java.util.concurrent.CountDownLatch back = new java.util.concurrent.CountDownLatch(1);
        fx(() -> call("readAway", new Class<?>[] { Runnable.class, Runnable.class }, (Runnable) () -> { throw new StackOverflowError("a check's"); }, (Runnable) back::countDown));
        return back.await(ANSWERS_S, TimeUnit.SECONDS);
    }

    /** The map opened at the view it has (MapView.globeOpens()), its picture not asked for, and a frame drawn. */
    public void opensHere() throws Exception {
        fx(() -> call("globeOpens", new Class<?>[0]));
        pictureAgain();
    }

    /** Whether a move's load would leave the view as it stands: it lacks nothing. */
    public boolean lacksNothing() throws Exception { return fx(() -> map().viewSettled()); }

    /** The picture to be asked for again by the next frame. */
    public void pictureAgain() throws Exception {
        fx(() -> {
            var f = MapView.class.getDeclaredField("pictureAsked");
            f.setAccessible(true);
            f.set(map(), false);
            return call("requestDraw", new Class<?>[0]);
        });
    }

    /** The map zoomed a notch out, about its middle. */
    public void out() throws Exception { fx(() -> { map().zoomStep(-1); return null; }); }

    /** A notch in. */
    public void in() throws Exception { fx(() -> { map().zoomStep(1); return null; }); }

    /** Km a pixel of the view. */
    public double kmPx() throws Exception { return fx(() -> globe().kmPx()); }

    /** The plane's level (MapFrame), or -1 on the globe. */
    public int level() throws Exception { return fx(() -> globe().tier() != GlobeFrame.PLANE ? -1 : ((MapFrame) get(map(), "big")).level()); }

    /** The globe's tier (GlobeFrame). */
    public int tier() throws Exception { return fx(() -> globe().tier()); }

    /** Whether this globe's picture has been asked for. */
    public boolean pictureAsked() throws Exception { return fx(() -> (Boolean) get(map(), "pictureAsked")); }

    /** Whether the globe has an image of its own drawn. */
    public boolean globeDrawn() throws Exception { return fx(() -> get(map(), "globeImg") != null); }

    /** The frames the map has drawn. */
    public long drawn() throws Exception { return fx(() -> map().framesDrawn()); }

    /** The deposits the FAR view's icons are drawn from, and those the middle views' dots are. */
    public List<Deposit> icons() throws Exception { return fx(() -> new ArrayList<>(((DepositMarks.Search) get(map(), "farFields")).found())); }
    public List<Deposit> dots() throws Exception { return fx(() -> new ArrayList<>(((DepositMarks.Near) get(map(), "nearFields")).found())); }

    /** The deposits a search of its own finds for the view as it stands, the world read here. */
    public List<Deposit> wanted() throws Exception {
        return fx(() -> {
            MapFrame f = (MapFrame) get(map(), "big");
            List<Deposit> in = new ArrayList<>(DepositMarks.thin(new DepositMarks.Search().forView(g.getCityLand(), 0, f), f));
            return in;
        });
    }

    /** ...and those the view draws. */
    public List<Deposit> drawnIcons() throws Exception {
        List<Deposit> found = icons();
        return fx(() -> DepositMarks.thin(found, (MapFrame) get(map(), "big")));
    }

    /** A month played and the page redrawn, as the clock does it. */
    public void month() throws Exception { fx(() -> { g.toggleNextMonth(); ui.redraw(); return null; }); }

    /** The priority the map's worker runs its jobs at. */
    public static int workerPriority() throws Exception { return MapView.WORKER.submit(() -> Thread.currentThread().getPriority()).get(ANSWERS_S, TimeUnit.SECONDS); }

    /** The window closed. */
    public void close() throws Exception { fx(() -> { stage.hide(); return null; }); }
}
