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

    public static List<long[]> offerTypes(ham.citybuildersim.CityLand land, List<ham.citybuildersim.LandParcel> parcels) {
        List<long[]> types = new ArrayList<>();
        // The office's old synchronous count (LandScreen.typesOn() until MWT2c2), kept here as the reference: CityLand.sitesOnByType() summed.
        for (ham.citybuildersim.Resource r : ham.citybuildersim.Resource.values()) {
            long[] sum = new long[r.typesOf().size()];
            for (ham.citybuildersim.LandParcel p : parcels) {
                long[] one = land.sitesOnByType(p, r);
                for (int i = 0; i < sum.length; i++) sum[i] += one[i];
            }
            types.add(sum);
        }
        return types;
    }

    /** The handoff itself, with the reading and returning queues driven independently. */
    public static java.util.Map<String, Boolean> readLifecycle() throws Exception {
        java.util.Map<String, Boolean> checks = new java.util.LinkedHashMap<>();
        java.util.Deque<Runnable> work = new java.util.concurrent.ConcurrentLinkedDeque<>();
        java.util.Deque<Runnable> back = new java.util.concurrent.ConcurrentLinkedDeque<>();
        java.util.concurrent.atomic.AtomicInteger prepared = new java.util.concurrent.atomic.AtomicInteger();
        java.util.concurrent.atomic.AtomicInteger read = new java.util.concurrent.atomic.AtomicInteger();
        java.util.concurrent.atomic.AtomicInteger ready = new java.util.concurrent.atomic.AtomicInteger();
        MapRead<Integer> answer = new MapRead<>(work::add, back::add, ready::incrementAndGet);
        java.util.concurrent.CountDownLatch in = new java.util.concurrent.CountDownLatch(1), go = new java.util.concurrent.CountDownLatch(1);
        Object first = fx(() -> answer.get("city A / plot A", () -> {
            if (!Platform.isFxApplicationThread()) throw new AssertionError("copy made off FX");
            prepared.incrementAndGet();
            return () -> {
                if (Platform.isFxApplicationThread()) throw new AssertionError("read on FX");
                read.incrementAndGet();
                in.countDown();
                try { go.await(ANSWERS_S, TimeUnit.SECONDS); } catch (InterruptedException e) { Thread.currentThread().interrupt(); }
                return 1;
            };
        }));
        checks.put("a cold input returns no partial answer", first == null && fx(answer::pending));
        Thread old = new Thread(work.removeFirst(), "held map input");
        old.start();
        try {
            checks.put("fixture: an old input is in its worker's read", in.await(ANSWERS_S, TimeUnit.SECONDS));
            fx(() -> answer.get("city A / plot B", () -> { prepared.incrementAndGet(); return () -> { read.incrementAndGet(); return 2; }; }));
            go.countDown();
            old.join(ANSWERS_S * 1000L);
            runRead(work.removeFirst());
            fx(() -> { back.removeLast().run(); return null; });
            Integer current = fx(() -> answer.get("city A / plot B", () -> { throw new AssertionError("prepared again"); }));
            fx(() -> { back.removeFirst().run(); return null; });
            checks.put("a later answer cannot replace the newer pointer's answer", current != null && current == 2 && (Integer) get(answer, "answer") == 2 && ready.get() == 1);
            checks.put("one request per current key, copied on FX and read on a worker", prepared.get() == 2 && read.get() == 2 && !fx(answer::pending));
            fx(() -> answer.get("city B / plot B", () -> () -> 3));
            checks.put("a new city drops the old answer before its own read", get(answer, "answer") == null && fx(answer::pending));
            fx(() -> { answer.forget(); return null; });
            runRead(work.removeFirst());
            checks.put("an input forgotten before its read starts is skipped", back.isEmpty() && get(answer, "answer") == null && !fx(answer::pending));
            checks.put("forgetting is not an interrupt of a reader", !old.isInterrupted());
        } finally {
            go.countDown();
            old.join(ANSWERS_S * 1000L);
        }
        for (boolean error : new boolean[] {false, true}) {
            fx(() -> answer.get(error ? "error" : "exception", () -> () -> { if (error) throw new StackOverflowError("a check's"); throw new IllegalStateException("a check's"); }));
            runRead(work.removeFirst());
            fx(() -> { back.removeFirst().run(); return null; });
            fx(() -> answer.get(error ? "error" : "exception", () -> { throw new AssertionError("failed input retried every frame"); }));
            checks.put("a read's " + (error ? "Error" : "exception") + " completes empty and is not retried each frame", !fx(answer::pending) && work.isEmpty() && get(answer, "answer") == null);
        }
        fx(() -> { answer.forget(); return null; });
        fx(() -> answer.get("exception", () -> () -> 4));
        runRead(work.removeFirst());
        fx(() -> { back.removeFirst().run(); return null; });
        checks.put("forgetting permits a failed input to be tried again", (Integer) get(answer, "answer") == 4 && !fx(answer::pending));
        // A running job is forgotten too, as when the pointer leaves: its later publication must do nothing.
        fx(() -> answer.get("left", () -> () -> 5));
        runRead(work.removeFirst());
        int before = ready.get();
        fx(() -> { answer.forget(); back.removeFirst().run(); return null; });
        checks.put("a late answer after the pointer leaves neither installs nor wakes it", get(answer, "answer") == null && ready.get() == before && !fx(answer::pending));
        checks.putAll(pinLifecycle());
        checks.putAll(queuePressure());
        return checks;
    }

    /** Pointer motion while a disk read is held retains one queued job, whose input is the latest when it starts. */
    private static java.util.Map<String, Boolean> queuePressure() throws Exception {
        java.util.Map<String, Boolean> checks = new java.util.LinkedHashMap<>();
        java.util.Deque<Runnable> work = new java.util.concurrent.ConcurrentLinkedDeque<>(), back = new java.util.concurrent.ConcurrentLinkedDeque<>();
        java.util.concurrent.atomic.AtomicInteger copies = new java.util.concurrent.atomic.AtomicInteger(), reads = new java.util.concurrent.atomic.AtomicInteger(), ready = new java.util.concurrent.atomic.AtomicInteger();
        java.util.concurrent.CountDownLatch in = new java.util.concurrent.CountDownLatch(1), go = new java.util.concurrent.CountDownLatch(1);
        MapRead<Integer> answer = new MapRead<>(work::add, back::add, ready::incrementAndGet);
        fx(() -> answer.get(-1, () -> () -> {
            in.countDown();
            try { go.await(ANSWERS_S, TimeUnit.SECONDS); } catch (InterruptedException e) { Thread.currentThread().interrupt(); }
            return -1;
        }));
        Thread old = new Thread(work.removeFirst(), "held map queue pressure");
        old.start();
        int last = 256;
        try {
            checks.put("fixture: queue pressure starts with a worker held in its read", in.await(ANSWERS_S, TimeUnit.SECONDS));
            int peak = fx(() -> {
                int maximum = 0;
                for (int key = 0; key <= last; key++) {
                    int value = key;
                    answer.get(key, () -> {
                        if (!Platform.isFxApplicationThread()) throw new AssertionError("copy made off FX");
                        copies.incrementAndGet();
                        return () -> { reads.incrementAndGet(); return value; };
                    });
                    maximum = Math.max(maximum, work.size());
                }
                return maximum;
            });
            checks.put("many distinct pointer keys keep at most one queued worker job while an older read is held", peak == 1 && work.size() == 1 && copies.get() == last + 1 && reads.get() == 0);
            go.countDown();
            old.join(ANSWERS_S * 1000L);
            while (!work.isEmpty()) runRead(work.removeFirst());
            fx(() -> { while (!back.isEmpty()) back.removeFirst().run(); return null; });
            Integer newest = fx(() -> answer.get(last, () -> { throw new AssertionError("latest key copied twice"); }));
            checks.put("the queued job claims the latest input without reading intermediate pointer keys", newest != null && newest == last && reads.get() == 1 && ready.get() == 1 && !fx(answer::pending));
        } finally {
            go.countDown();
            old.join(ANSWERS_S * 1000L);
        }
        return checks;
    }

    private static void runRead(Runnable job) throws Exception {
        Thread worker = new Thread(job, "map input check");
        worker.start();
        worker.join(ANSWERS_S * 1000L);
        if (worker.isAlive()) throw new AssertionError("map input check did not finish");
    }

    /** Cold MWT2 input memories, with the world's file not read by this setup. */
    public void coldReads() throws Exception {
        fx(() -> {
            for (String name : List.of("pointerRead", "globeRead", "offerRead", "islandRead")) ((MapRead<?>) get(map(), name)).forget();
            var reader = MapView.class.getDeclaredField("landReads");
            reader.setAccessible(true);
            reader.set(map(), new ham.citybuildersim.LandReads(g.getCityLand().key()));
            var key = MapView.class.getDeclaredField("readsWorld");
            key.setAccessible(true);
            key.set(map(), g.getCityLand().key());
            return null;
        });
    }

    private javafx.scene.canvas.Canvas canvas() throws Exception { return (javafx.scene.canvas.Canvas) get(map(), "canvas"); }

    private static javafx.scene.input.MouseEvent mouse(javafx.event.EventType<javafx.scene.input.MouseEvent> type, double x, double y) {
        return new javafx.scene.input.MouseEvent(type, x, y, x, y, javafx.scene.input.MouseButton.NONE, 0,
                false, false, false, false, false, false, false, false, false, false, null);
    }

    public void hoverPlot(long x, long y) throws Exception {
        fx(() -> {
            MapFrame f = (MapFrame) call("frame", new Class<?>[] {});
            canvas().getOnMouseMoved().handle(mouse(javafx.scene.input.MouseEvent.MOUSE_MOVED, f.screenX(x + 0.5), f.screenY(y + 0.5)));
            call("tick", new Class<?>[] {});
            return null;
        });
    }

    public void exitPointer() throws Exception {
        fx(() -> { canvas().getOnMouseExited().handle(mouse(javafx.scene.input.MouseEvent.MOUSE_EXITED, 0, 0)); return null; });
    }

    public boolean hoverVisible() throws Exception { return fx(() -> ((javafx.scene.Node) get(map(), "card")).isVisible()); }

    public List<String> hoverLines() throws Exception {
        return fx(() -> {
            List<String> words = new ArrayList<>();
            for (javafx.scene.Node node : ((javafx.scene.layout.VBox) get(map(), "card")).getChildren()) words.add(((javafx.scene.control.Label) node).getText());
            return words;
        });
    }

    public Object pointAnswer() throws Exception { return fx(() -> get(get(map(), "pointerRead"), "answer")); }
    public Object offerAnswer() throws Exception { return fx(() -> get(get(map(), "offerRead"), "answer")); }

    public void showOffer(int id) throws Exception {
        fx(() -> {
            ((ham.citybuildersim.LandMap.Picks) get(map(), "picks")).only(g, id);
            call("showBuyCard", new Class<?>[] {});
            return null;
        });
    }

    public void closeOffer() throws Exception { fx(() -> { map().clearPick(); return null; }); }
    public record PurchaseState(double cash, int purchased, boolean receipt, Object bought, List<?> card, List<Integer> ids) { }
    public PurchaseState purchaseState() throws Exception {
        return fx(() -> new PurchaseState(g.getCash(), g.getLandManager().getBlocksPurchased(), (Boolean) get(map(), "receiptShown"), get(map(), "bought"),
                List.copyOf(((javafx.scene.layout.VBox) get(map(), "buyBox")).getChildren()), ((ham.citybuildersim.LandMap.Picks) get(map(), "picks")).live(g)));
    }
    /** Enter through the same Scene filter as a real key, including its typing/card routing: pressed and let go, as a key is (the window's fence holds a second press with no release between, TOUR2). */
    public void enterOffer() throws Exception {
        fx(() -> {
            canvas().requestFocus();
            javafx.event.Event.fireEvent(stage.getScene().getRoot(), new javafx.scene.input.KeyEvent(javafx.scene.input.KeyEvent.KEY_PRESSED, "", "", javafx.scene.input.KeyCode.ENTER, false, false, false, false));
            javafx.event.Event.fireEvent(stage.getScene().getRoot(), new javafx.scene.input.KeyEvent(javafx.scene.input.KeyEvent.KEY_RELEASED, "", "", javafx.scene.input.KeyCode.ENTER, false, false, false, false));
            return null;
        });
    }
    public boolean fundingOnly(int id) throws Exception {
        return fx(() -> { // No types: the fixture asks only the card's funding and loans, and reads no field here.
            LandScreen.MapCard card = ui.landScreen.mapCard(List.of(id), java.util.Map.of()); return card != null && card.funding() && card.loans().isEmpty(); });
    }
    public boolean fundingFor(List<Integer> ids) throws Exception {
        // The funding unfolds in the Land office (UX21 S7b, LND1-B): the office's screen, with the plots' funding open on it.
        return fx(() -> "showLandMenu".equals(ui.currentScreen) && ids.equals(ui.landScreen.fundingIds));
    }
    public boolean offerVisible() throws Exception {
        return fx(() -> map().hasPick() && !map().pickPricing() && !map().pickIds().isEmpty());
    }
    @SuppressWarnings("unchecked") public List<double[]> rings() throws Exception { return fx(() -> List.copyOf((List<double[]>) get(map(), "rings"))); }
    public boolean readPending(String name) throws Exception { return fx(() -> ((MapRead<?>) get(map(), name)).pending()); }

    public void hatch() throws Exception {
        fx(() -> {
            MapFrame f = (MapFrame) call("frame", new Class<?>[] {});
            Game now = ui.game;
            call("islandHatch", new Class<?>[] {javafx.scene.canvas.GraphicsContext.class, MapFrame.class, Game.class, ham.citybuildersim.CityLand.class},
                    canvas().getGraphicsContext2D(), f, now, now.getCityLand());
            return null;
        });
    }

    @SuppressWarnings("unchecked") public List<long[]> hatchRuns() throws Exception { return fx(() -> List.copyOf((List<long[]>) get(map(), "islandRuns"))); }

    public void hoverFarGlobe() throws Exception {
        fx(() -> {
            GlobeFrame globe = globe();
            globe.set(0, 0, GlobeFrame.PICTURE_FROM_KM);
            double x = globe.width() / 2, y = globe.height() / 2;
            canvas().getOnMouseMoved().handle(mouse(javafx.scene.input.MouseEvent.MOUSE_MOVED, x, y));
            call("hover", new Class<?>[] {double.class, double.class}, x, y);
            return null;
        });
    }

    private static java.util.Map<String, Boolean> pinLifecycle() throws Exception {
        java.util.Map<String, Boolean> checks = new java.util.LinkedHashMap<>();
        java.util.Deque<Runnable> work = new java.util.ArrayDeque<>(), back = new java.util.ArrayDeque<>();
        MapRead<Integer> held = new MapRead<>(work::add, back::add, () -> {});
        fx(() -> { held.pin(true); return null; });
        for (int value : new int[] {1, 2}) {
            fx(() -> held.get(value, () -> () -> value));
            runRead(work.removeFirst());
            fx(() -> { back.removeFirst().run(); return null; });
        }
        int one = fx(() -> held.get(1, () -> { throw new AssertionError("preloaded A read again"); }));
        int two = fx(() -> held.get(2, () -> { throw new AssertionError("preloaded B read again"); }));
        checks.put("a loaded move retains every complete key it preloaded", one == 1 && two == 2 && work.isEmpty());
        fx(() -> { held.pin(false); return null; });
        Integer current = fx(() -> held.get(2, () -> { throw new AssertionError("current answer forgotten"); }));
        Object missed = fx(() -> held.get(1, () -> () -> 1));
        checks.put("ending the move releases older keys and keeps only the current answer", current == 2 && missed == null && work.size() == 1);
        runRead(work.removeFirst());
        fx(() -> { back.removeFirst().run(); return null; });
        fx(() -> { held.pin(true); held.forget(); return null; });
        Object forgotten = fx(() -> held.get(1, () -> () -> 1));
        checks.put("a real reset clears even the pinned answers of a previous city", forgotten == null && work.size() == 1);
        runRead(work.removeFirst());
        fx(() -> { back.removeFirst().run(); held.pin(false); return null; });
        return checks;
    }

    private ReplayMode replayMode() throws Exception {
        var method = UserInterface.class.getDeclaredMethod("replayMode");
        method.setAccessible(true);
        return (ReplayMode) method.invoke(ui);
    }

    public void startReplay(ham.citybuildersim.Recording recording) throws Exception {
        fx(() -> {
            ReplayMode mode = replayMode();
            var enter = ReplayMode.class.getDeclaredMethod("enter", ham.citybuildersim.Recording.class);
            enter.setAccessible(true);
            enter.invoke(mode, recording);
            if (!ui.replayOn()) throw new AssertionError("replay fixture did not open");
            ui.replayOpenMap();
            mode.moveCity().beginMove();
            call("pin", new Class<?>[] {boolean.class}, true);
            return null;
        });
    }

    /** One real replay step followed by the loader's own island readiness check, in the same FX turn. */
    public boolean replayHatchMonth(int month) throws Exception {
        return fx(() -> {
            replayMode().showMonth(month);
            call("keepUp", new Class<?>[] {});
            long before = MapView.WORKER.asked();
            boolean loaded = (Boolean) call("islandsLoaded", new Class<?>[] {});
            return loaded && MapView.WORKER.asked() == before;
        });
    }

    public boolean replayQuick() throws Exception { return fx(() -> !replayMode().moveCity().wholeMonth()); }
    public void endReplayPin() throws Exception { fx(() -> { call("pin", new Class<?>[] {boolean.class}, false); replayMode().moveCity().endMove(); return null; }); }

    /** The real Expand action turns on the land office's cursor and picking path. */
    public boolean landOffice() throws Exception {
        return fx(() -> { ui.landScreen.showLandMenu(); map().expand(); return (Boolean) call("canPick", new Class<?>[] {}); });
    }

    public boolean blockPickable(long block) throws Exception { return fx(() -> ((ham.citybuildersim.LandMap.Picks) get(map(), "picks")).pickable(ui.game, block)); }
    public boolean pickBlock(long block) throws Exception {
        return fx(() -> {
            boolean picked = ((ham.citybuildersim.LandMap.Picks) get(map(), "picks")).onlyBlock(ui.game, block);
            call("showBuyCard", new Class<?>[] {});
            return picked;
        });
    }
    public boolean draftReady() throws Exception {
        long until = System.nanoTime() + TimeUnit.SECONDS.toNanos(ANSWERS_S);
        while (fx(() -> ((ham.citybuildersim.LandMap.Picks) get(map(), "picks")).pricing())) {
            if (System.nanoTime() > until) return false;
            Thread.sleep(20);
        }
        return true;
    }
    public List<Integer> offerIds() throws Exception { return fx(() -> ((ham.citybuildersim.LandMap.Picks) get(map(), "picks")).live(ui.game)); }
    public void redrawOffer() throws Exception { fx(() -> { call("showBuyCard", new Class<?>[] {}); return null; }); }

    /* ----- MWT2c2: the land office's rows through the real click and the real Buy ----- */

    /** The office's rows' answer forgotten as coldReads() forgets the other inputs' (kept apart, so the earlier windows' fixtures stay as they were). */
    public void coldRows() throws Exception { fx(() -> { ((MapRead<?>) get(map(), "rowRead")).forget(); return null; }); }

    /** Whether the office's rows' read is still out. */
    public boolean rowsPending() throws Exception { return readPending("rowRead"); }

    public record RowsRead(Object key, Object ticket) { }

    public RowsRead rowsRead() throws Exception {
        return fx(() -> {
            Object rows = get(map(), "rowRead");
            return new RowsRead(get(rows, "key"), get(rows, "ticket"));
        });
    }

    private static javafx.scene.input.MouseEvent mouse(javafx.event.EventType<javafx.scene.input.MouseEvent> type, double x, double y,
                                                       javafx.scene.input.MouseButton button, int clicks, boolean down) {
        return new javafx.scene.input.MouseEvent(type, x, y, x, y, button, clicks,
                false, false, false, false, down && button == javafx.scene.input.MouseButton.PRIMARY, false, false, false, false, down, null);
    }

    /** A plot's middle relative to the map's free left edge, and the free width/height: the panel covers the left, the sidebar the right. */
    public double[] screenOf(long x, long y) throws Exception {
        return fx(() -> {
            MapFrame f = (MapFrame) call("frame", new Class<?>[] {});
            double left = ui.narrowNow() ? Frame.PANEL_WIDTH : 0;
            return new double[] { f.screenX(x + 0.5) - left, f.screenY(y + 0.5),
                (Double) call("cardsWidth", new Class<?>[] {}) - left, canvas().getHeight() };
        });
    }

    /** Native candidate coordinates and the actual window/canvas geometry, for a fixture's provenance. */
    public String geometry(long x, long y) throws Exception {
        return fx(() -> {
            MapFrame f = (MapFrame) call("frame", new Class<?>[] {});
            var canvas = canvas();
            return "view=[" + f.centreX() + "," + f.centreY() + "," + f.scale() + "] frame=" + f.width() + "x" + f.height()
                    + " raw=[" + f.screenX(x + .5) + "," + f.screenY(y + .5) + "] canvas=" + canvas.getWidth() + "x" + canvas.getHeight()
                    + " canvasScene=" + canvas.localToScene(canvas.getBoundsInLocal())
                    + " panel=" + ui.narrowNow() + " sheetScene=" + ui.frame.sheet.localToScene(ui.frame.sheet.getBoundsInLocal())
                    + " cardsWidth=" + call("cardsWidth", new Class<?>[] {}) + " map=" + map().grounded() + "/" + map().landTools()
                    + " stage=" + stage.getWidth() + "x" + stage.getHeight() + " scene=" + canvas.getScene().getWidth() + "x" + canvas.getScene().getHeight()
                    + " headerMin=" + ui.header.minWidth(-1) + " headerPref=" + ui.header.prefWidth(-1);
        });
    }

    /** The panel's real left obstruction and the map's right obstruction, in canvas pixels. */
    public double[] freeBounds() throws Exception {
        return fx(() -> {
            var c = canvas();
            var panel = c.sceneToLocal(ui.frame.sheet.localToScene(ui.frame.sheet.getLayoutBounds()));
            return new double[] {ui.narrowNow() ? panel.getMaxX() : 0, 0,
                    (Double) call("cardsWidth", new Class<?>[] {}), c.getHeight()};
        });
    }

    /** The real plane's centre and scale, to restore a fixture's view after a native pan. */
    public double[] view() throws Exception {
        return fx(() -> {
            MapFrame f = (MapFrame) call("frame", new Class<?>[] {});
            return new double[] {f.centreX(), f.centreY(), f.scale()};
        });
    }

    public void view(double[] v) throws Exception { fx(() -> { map().lookAt(v[0], v[1], v[2]); return null; }); }

    /** Pan the actual MapView so this plot, rather than invented screen coordinates, occupies the requested pixel. */
    public void putPlot(long x, long y, double across, double down) throws Exception {
        fx(() -> {
            MapFrame f = (MapFrame) call("frame", new Class<?>[] {});
            map().lookAt(x + .5 - (across - f.width() / 2) / f.scale(),
                    y + .5 - (down - f.height() / 2) / f.scale(), f.scale());
            return null;
        });
    }

    /** The place the office has picked on its side (-1 for none). */
    public int officePlace() throws Exception { return fx(() -> ui.landScreen.place); }

    /** A real primary press and release on the map canvas over a plot, fired at the canvas through the Scene, so the map's own mouse handlers take it as a click. */
    public void clickPlot(long x, long y) throws Exception {
        double[] at = fx(() -> {
            MapFrame f = (MapFrame) call("frame", new Class<?>[] {});
            javafx.geometry.Point2D scene = canvas().localToScene(f.screenX(x + 0.5), f.screenY(y + 0.5));
            return new double[] { scene.getX(), scene.getY() };
        });
        fx(() -> {
            javafx.event.Event.fireEvent(canvas(), mouse(javafx.scene.input.MouseEvent.MOUSE_PRESSED, at[0], at[1], javafx.scene.input.MouseButton.PRIMARY, 1, true));
            return null;
        });
        fx(() -> {
            javafx.event.Event.fireEvent(canvas(), mouse(javafx.scene.input.MouseEvent.MOUSE_RELEASED, at[0], at[1], javafx.scene.input.MouseButton.PRIMARY, 1, false));
            return null;
        });
    }

    /** (LND1-B) Redraws the Land office panel without leaving map tools or clearing the active pick. */
    public void redrawOffice() throws Exception {
        fx(() -> { ui.landScreen.showLandMenu(); return null; });
    }

    /** The land office as the Land button opens it, beside the main map with buying tools active, drawn twice (the first draw lays the sheet that the second draws in). */
    public boolean panelOffice() throws Exception {
        return fx(() -> {
            ui.frame.leaveMapTools();
            ui.landScreen.showLandMenu();
            ui.landScreen.showLandMenu();
            return ui.narrowNow() && map().grounded() && map().landTools() && "showLandMenu".equals(ui.currentScreen);
        });
    }

    /** (LND1-B) Forgets the office's quick-picks read so the next draw computes them cold on QUOTES. */
    public void coldQuickPicks() throws Exception { fx(() -> { ((MapRead<?>) get(map(), "quickPickRead")).forget(); return null; }); }

    /** (LND1-B) Whether the office's quick-picks read on QUOTES is still out. */
    public boolean quickPicksPending() throws Exception { return readPending("quickPickRead"); }

    /** (LND1-B) The key and ticket of quickPickRead, to test failure non-retry and reopen retry. */
    public RowsRead quickPicksRead() throws Exception {
        return fx(() -> {
            Object qp = get(map(), "quickPickRead");
            return new RowsRead(get(qp, "key"), get(qp, "ticket"));
        });
    }

    /** (LND1-B) Waits until quickPickRead and WORKER are both idle. */
    public boolean settleQuickPicks() throws Exception {
        long until = System.nanoTime() + TimeUnit.SECONDS.toNanos(ANSWERS_S);
        while (quickPicksPending()) {
            if (System.nanoTime() > until) return false;
            Thread.sleep(30);
        }
        return settle(false);
    }

    /** (LND1-B) How many "Pick it for me" quick-pick cards are currently visible in the Land office panel. */
    public int quickPickButtonsShown() throws Exception {
        return fx(() -> {
            int[] n = {0};
            walk(ui.frame.sheet, node -> {
                if (node instanceof javafx.scene.control.Label l && l.getText() != null && l.getText().startsWith("+")
                        && l.getParent() != null && l.getParent().getOnMouseClicked() != null && PagePictures.shown(l)) n[0]++;
            });
            return n[0];
        });
    }

    /** (LND1-B) Whether the main map currently has an active land pick. */
    public boolean hasPick() throws Exception { return fx(() -> map().hasPick()); }

    /** (LND1-B) Visible label strings inside the Land office panel sheet. */
    public List<String> panelWords() throws Exception {
        return fx(() -> {
            List<String> out = new ArrayList<>();
            walk(ui.frame.sheet, n -> {
                if (PagePictures.shown(n) && n instanceof javafx.scene.control.Labeled l && l.getText() != null && !l.getText().isEmpty()) {
                    out.add(l.getText());
                }
            });
            return out;
        });
    }

    /** (LND1-B) Name of the worker thread executor backing quickPickRead (must be separate from QUOTES / land-quote). */
    public String quickPickWorkerThreadName() throws Exception {
        return fx(() -> {
            Object qp = get(map(), "quickPickRead");
            Object away = get(qp, "away");
            return away == MapView.QUOTES ? "land-quote" : "separate";
        });
    }

    /** (LND1-B) Current panel quickPickRead failure flag (read via reflection so it works before & after mend). */
    public boolean quickPicksFailed() throws Exception {
        return fx(() -> ((MapRead<?>) get(map(), "quickPickRead")).failed());
    }

    /** (LND1-B) Leaves the office while quickPickRead is still pending, without waiting for it to finish. */
    public void leaveOfficeNow() throws Exception {
        fx(() -> { ui.frame.showGround(); return null; });
    }

    /** (LND1-B) Zooms the globe out to its PICTURE tier (and optionally spins to the far side of Earth). */
    public boolean zoomToGlobePicture(boolean farSide) throws Exception {
        return fx(() -> {
            GlobeFrame gl = (GlobeFrame) get(map(), "globe");
            if (gl == null) return false;
            if (farSide) gl.set(-gl.cityLat(), gl.cityLon() >= 0 ? gl.cityLon() - 180 : gl.cityLon() + 180, GlobeFrame.PICTURE_FROM_KM * 4);
            else gl.fit();
            call("follow", new Class<?>[] {});
            call("syncCard", new Class<?>[] {});
            call("requestDraw", new Class<?>[] {});
            return gl.tier() == GlobeFrame.PICTURE;
        });
    }

    /** (LND1-B) Whether the map is currently in an editable tier (not globe PICTURE). */
    public boolean offersDrawnNow() throws Exception {
        return fx(() -> {
            GlobeFrame gl = (GlobeFrame) get(map(), "globe");
            return gl == null || gl.tier() != GlobeFrame.PICTURE;
        });
    }

    /** (LND1-B) Clicks the first rendered quick-pick button in the Land office panel. */
    public boolean clickFirstQuickPick() throws Exception {
        return fx(() -> {
            javafx.scene.Node[] target = { null };
            walk(ui.frame.sheet, node -> {
                if (target[0] == null && node instanceof javafx.scene.control.Label l && l.getText() != null && l.getText().startsWith("+")
                        && l.getParent() != null && l.getParent().getOnMouseClicked() != null && PagePictures.shown(l)) {
                    target[0] = l.getParent();
                }
            });
            if (target[0] == null) return false;
            javafx.event.Event.fireEvent(target[0], mouse(javafx.scene.input.MouseEvent.MOUSE_CLICKED,
                    0, 0, javafx.scene.input.MouseButton.PRIMARY, 1, false));
            return true;
        });
    }

    /** (LND1-B) Whether Your pick currently has an enabled Buy button. */
    public boolean buyButtonEnabled() throws Exception {
        return fx(() -> {
            boolean[] enabled = { false };
            walk(ui.frame.sheet, n -> {
                if (n instanceof Pieces.ActionButton b && b.press().main() != null
                        && b.press().main().startsWith("Buy for ") && !b.isDisabled()) {
                    enabled[0] = true;
                }
            });
            return enabled[0];
        });
    }

    /** (LND1-B) Active pick parcel ids from MapView. */
    public List<Integer> pickIds() throws Exception {
        return fx(() -> List.copyOf(map().pickIds()));
    }

    /** (LND1-B) Clicks a plot directly through MapView.clickOnPlot (for multi-square L-shape edit tests). */
    public boolean clickPlotDirect(long x, long y) throws Exception {
        return fx(() -> map().clickOnPlot(x, y));
    }

    /** (LND1-B) Clicks the first enabled ActionButton inside the Land office panel matching a prefix (e.g. "Buy 2 plots"). */
    public boolean pressActionStartingWith(String prefix) throws Exception {
        return fx(() -> {
            Pieces.ActionButton[] target = { null };
            walk(ui.frame.sheet, n -> {
                if (target[0] == null && PagePictures.shown(n) && n instanceof Pieces.ActionButton b && !b.isDisabled()
                        && b.press() != null && b.press().main() != null && b.press().main().startsWith(prefix)) {
                    target[0] = b;
                }
            });
            if (target[0] == null) return false;
            javafx.event.Event.fireEvent(target[0], mouse(javafx.scene.input.MouseEvent.MOUSE_CLICKED,
                    0, 0, javafx.scene.input.MouseButton.PRIMARY, 1, false));
            return true;
        });
    }

    /** (LND1-B) Occupies the dedicated quick-picks worker until the returned Runnable is called (proves hover on QUOTES is not blocked; REV-LND1-B #14). */
    public Runnable holdQuickPicksWorker() throws Exception {
        java.util.concurrent.CountDownLatch entered = new java.util.concurrent.CountDownLatch(1);
        java.util.concurrent.CountDownLatch release = new java.util.concurrent.CountDownLatch(1);
        MapView.QUICK_PICKS.execute(() -> {
            entered.countDown();
            try { release.await(15, TimeUnit.SECONDS); } catch (InterruptedException ignored) { Thread.currentThread().interrupt(); }
        });
        if (!entered.await(5, TimeUnit.SECONDS)) throw new AssertionError("QUICK_PICKS worker did not start");
        return release::countDown;
    }

    /** (LND1-B) Runs an action on the FX thread and redraws the Land office panel cleanly. */
    public void onFx(Runnable r) throws Exception {
        fx(() -> { r.run(); return null; });
    }

    /** (LND1-B) Current quick picks returned by MapView.quickPicks() on FX. */
    public List<LandQuickPicks.Pick> quickPicksList() throws Exception {
        return fx(() -> {
            List<LandQuickPicks.Pick> p = map().quickPicks();
            return p == null ? null : List.copyOf(p);
        });
    }

    /** (LND1-B) Rendered price labels of visible quick-pick buttons in the Land office panel. */
    public List<String> quickPickCardPrices() throws Exception {
        return fx(() -> {
            List<String> out = new ArrayList<>();
            walk(ui.frame.sheet, node -> {
                if (PagePictures.shown(node) && node instanceof javafx.scene.layout.VBox box
                        && box.getOnMouseClicked() != null && box.getChildren().size() >= 2
                        && box.getChildren().get(0) instanceof javafx.scene.control.Label l0
                        && l0.getText() != null && l0.getText().startsWith("+")
                        && box.getChildren().get(1) instanceof javafx.scene.control.Label l1) {
                    out.add(l1.getText());
                }
            });
            return out;
        });
    }

    /** (LND1-B) Value text of the visible Your pick row whose left label equals {@code label}. */
    public String landRowValue(String label) throws Exception {
        return fx(() -> {
            String[] found = { null };
            walk(ui.frame.sheet, n -> {
                if (found[0] != null || !PagePictures.shown(n)) return;
                if (n instanceof javafx.scene.layout.HBox row && row.getChildren().size() == 3
                        && row.getChildren().get(0) instanceof javafx.scene.control.Labeled l
                        && label.equals(l.getText())
                        && row.getChildren().get(2) instanceof javafx.scene.control.Labeled v) {
                    found[0] = v.getText();
                }
            });
            return found[0];
        });
    }

    /** (LND1-B) Checks the Your pick Buy button's state (cold: disabled "Reading ground…", firing buys nothing; warm: enabled "Buy for …"). */
    public boolean panelBuyState(boolean cold) throws Exception {
        return fx(() -> {
            List<Pieces.ActionButton> btns = new ArrayList<>();
            walk(ui.frame.sheet, n -> {
                if (n instanceof Pieces.ActionButton b && (b.press().main().startsWith("Buy for ") || b.press().main().equals("Reading ground…"))) btns.add(b);
            });
            if (btns.size() != 1) return false;
            Pieces.ActionButton b = btns.get(0);
            if (b.isDisabled() != cold) return false;
            if (cold) {
                if (!b.press().main().equals("Reading ground…")) return false;
                javafx.event.Event.fireEvent(b, mouse(javafx.scene.input.MouseEvent.MOUSE_CLICKED,
                        0, 0, javafx.scene.input.MouseButton.PRIMARY, 1, false));
            } else if (!b.press().main().startsWith("Buy for ")) {
                return false;
            }
            return true;
        });
    }

    /** (LND1-B) Fires the enabled Your pick Buy button in the Land office panel. */
    public boolean pressPanelBuyButton() throws Exception {
        return fx(() -> {
            List<Pieces.ActionButton> btns = new ArrayList<>();
            walk(ui.frame.sheet, n -> {
                if (n instanceof Pieces.ActionButton b && b.press().main().startsWith("Buy for ") && !b.isDisabled()) btns.add(b);
            });
            if (btns.size() != 1) return false;
            javafx.event.Event.fireEvent(btns.get(0), mouse(javafx.scene.input.MouseEvent.MOUSE_CLICKED,
                    0, 0, javafx.scene.input.MouseButton.PRIMARY, 1, false));
            return true;
        });
    }

    /** (LND1-B) The tooltip text on the "Deposits" row in Your pick, or null when no deposits row is shown. */
    public String pickDepositTooltip() throws Exception {
        return fx(() -> {
            String[] out = {null};
            walk(ui.frame.sheet, n -> {
                if (out[0] != null || !(n instanceof javafx.scene.control.Label l) || !"Deposits".equals(l.getText())) return;
                for (javafx.scene.Node c = l; c != null && out[0] == null; c = c.getParent()) {
                    javafx.scene.control.Tooltip t = Kept.tipOf(c);
                    if (t != null && t.getText() != null) out[0] = t.getText();
                }
            });
            return out[0];
        });
    }

    /** (LND1-B) Whether Your pick's Deposits tooltip contains this deposit line. */
    public static boolean pickSays(String tooltip, String depositTip) {
        if (tooltip == null) return false;
        for (String line : tooltip.split("\n")) if (line.equals(depositTip)) return true;
        return false;
    }

    /** (LND1-B) Whether Your pick's Deposits tooltip has the resource's line end in exactly these type words. */
    public static boolean pickSaysTypes(String tooltip, ham.citybuildersim.Resource r, String words) {
        if (tooltip == null) return false;
        for (String line : tooltip.split("\n")) if (line.startsWith(r.label() + ": ") && line.endsWith(" - " + words)) return true;
        return false;
    }

    public boolean leaveOffice() throws Exception {
        return fx(() -> {
            ui.frame.showGround();
            return Frame.GROUND.equals(ui.currentScreen);
        });
    }

    /** Whether the office is drawn in the panel now, and not in its wide form. */
    public boolean narrow() throws Exception { return fx(() -> ui.narrowNow()); }

    /** The side the office shows. */
    public int officeSide() throws Exception { return fx(() -> ui.landScreen.side); }

    /** The screen the window shows. */
    public String screen() throws Exception { return fx(() -> ui.currentScreen); }

    /** Every node under `n` once - a scroll pane's content is its child through the skin too - each handed to `each`. */
    private static void walk(javafx.scene.Node n, java.util.function.Consumer<javafx.scene.Node> each) {
        walk(n, each, java.util.Collections.newSetFromMap(new java.util.IdentityHashMap<>()));
    }

    private static void walk(javafx.scene.Node n, java.util.function.Consumer<javafx.scene.Node> each, java.util.Set<javafx.scene.Node> seen) {
        if (!seen.add(n)) return;
        each.accept(n);
        if (n instanceof javafx.scene.control.ScrollPane s && s.getContent() != null) walk(s.getContent(), each, seen);
        if (n instanceof javafx.scene.Parent p) for (javafx.scene.Node c : p.getChildrenUnmodifiable()) walk(c, each, seen);
    }

    /** Every tooltip's words anywhere in the window: what a player would read hovering each thing. */
    public List<String> tooltips() throws Exception {
        return fx(() -> {
            List<String> words = new ArrayList<>();
            walk(stage.getScene().getRoot(), n -> {
                javafx.scene.control.Tooltip t = Kept.tipOf(n);
                if (t != null && t.getText() != null) words.add(t.getText());
            });
            return words;
        });
    }

    private List<javafx.scene.control.Button> buyPills(ham.citybuildersim.LandParcel p) {
        List<javafx.scene.control.Button> pills = new ArrayList<>();
        walk(stage.getScene().getRoot(), n -> {
            javafx.scene.control.Tooltip t = Kept.tipOf(n);
            if (n instanceof javafx.scene.control.Button b && t != null && ("Buy " + p.where()).equals(t.getText())) pills.add(b);
        });
        return pills;
    }

    /** How many Buy pills the window draws for an offer. */
    public int buyPillCount(ham.citybuildersim.LandParcel p) throws Exception { return fx(() -> buyPills(p).size()); }

    /** The affordable pills and Best N control in the office, including those waiting for the first warm. */
    public boolean officeBuys(ham.citybuildersim.LandParcel p, boolean cold) throws Exception {
        return fx(() -> {
            List<javafx.scene.control.Button> pills = buyPills(p);
            List<Pieces.ActionButton> best = new ArrayList<>();
            walk(stage.getScene().getRoot(), n -> {
                if (n instanceof Pieces.ActionButton b && b.press().main().startsWith("Buy the best ")) best.add(b);
            });
            if (pills.isEmpty() || best.size() != 1 || best.get(0).isDisabled() != cold
                    || pills.stream().anyMatch(pill -> pill.isDisabled() != cold)) return false;
            if (cold) {
                pills.forEach(javafx.scene.control.Button::fire);
                javafx.event.Event.fireEvent(best.get(0), mouse(javafx.scene.input.MouseEvent.MOUSE_CLICKED,
                        0, 0, javafx.scene.input.MouseButton.PRIMARY, 1, false));
            }
            return true;
        });
    }

    /** The row Buy pill of an offer pressed: the button the office draws for it, fired as its press does. False where the window has not exactly one. */
    public boolean pressBuy(ham.citybuildersim.LandParcel p) throws Exception {
        return fx(() -> {
            List<javafx.scene.control.Button> pills = buyPills(p);
            if (pills.size() != 1) return false;
            pills.get(0).fire();
            return true;
        });
    }

    /** Whether an offer holds sites of a resource that has types: the deposits whose tooltip says them. */
    public static boolean typed(ham.citybuildersim.LandParcel p, ham.citybuildersim.Resource r) { return r.inFields() && r.hasTypes() && p.getSites(r) > 0; }

    /**
     * What a typed deposit of an offer says on its row's tooltip (DepositWords.tip()) with its sites by type `counts`, or while they are
     * still being read (null): "Iron ore: 56 sites, 38.4 Mt - 30 hematite, 26 magnetite" and the like.
     */
    public static String typedTip(ham.citybuildersim.LandParcel p, ham.citybuildersim.Resource r, long[] counts) {
        return LandScreen.depositWords(q -> q == r ? p.getSites(q) : 0, p::getAmount, q -> counts == null ? LandScreen.READING : counts).get(0).tip();
    }

    /** Whether a tooltip is an offer's row's and says this deposit tip: the row's tip has each deposit's on a line of its own. */
    public static boolean rowSays(String tooltip, String depositTip) { return tooltip.contains("\n" + depositTip + LandScreen.WHOLE_FIELDS); }

    /** Whether a row's tooltip has the resource's line end in exactly these type words: "... - 30 hematite, 26 magnetite" and the field words after. */
    public static boolean rowSaysTypes(String tooltip, ham.citybuildersim.Resource r, String words) {
        for (String line : tooltip.split("\n")) if (line.startsWith(r.label() + ": ") && line.endsWith(" - " + words + LandScreen.WHOLE_FIELDS)) return true;
        return false;
    }

    /** A typed resource's sites by type in words (LandScreen.typeWords()). */
    public static String typeWords(ham.citybuildersim.Resource r, long[] byType) { return LandScreen.typeWords(r, byType); }

    /** What a typed deposit's tooltip says in place of its types until they are read. */
    public static String readingTypes() { return LandScreen.READING_TYPES; }
}
