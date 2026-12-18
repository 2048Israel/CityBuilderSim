package ham.citybuildersim.ui;

import ham.citybuildersim.EarthData;
import ham.citybuildersim.EarthProj;
import ham.citybuildersim.EarthSite;
import ham.citybuildersim.GlobeFrame;
import ham.citybuildersim.GlobePicture;
import ham.citybuildersim.MapFrame;
import ham.citybuildersim.MapTiles;
import ham.citybuildersim.TileRaster;
import ham.citybuildersim.World;
import ham.citybuildersim.ui.Palette.Fonts;
import ham.citybuildersim.ui.SavedPlaces.City;
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.function.BiConsumer;
import javafx.animation.AnimationTimer;
import javafx.animation.PauseTransition;
import javafx.animation.Transition;
import javafx.application.Platform;
import javafx.event.Event;
import javafx.event.EventHandler;
import javafx.geometry.BoundingBox;
import javafx.geometry.Bounds;
import javafx.geometry.Pos;
import javafx.scene.Cursor;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextInputControl;
import javafx.scene.control.Tooltip;
import javafx.scene.image.ImageView;
import javafx.scene.image.PixelFormat;
import javafx.scene.image.WritableImage;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.input.MouseButton;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.Pane;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Line;
import javafx.scene.shape.Rectangle;
import javafx.util.Duration;

/**
 * The title screen's Earth. The founding camera, the map's own texture and one
 * button for each city, projected through the very frame on show.
 *
 * WHY (GLB1-A): a full-size globe takes longer than a pulse to paint. Keep only
 * the next view while one is drawing. During a drag use a smaller image, never
 * smaller hit targets. At rest spend the pixels on the coast again.
 *
 * WHY (GLB1-B): founding a city is this globe in another mode (found()): no
 * pins, a click picks a place, and the view may come down to 150 m a pixel. Two
 * tiers by the camera's scale, as the founding page's own globe had: WIDE, the
 * map's globe through GlobePicture.view(), and CLOSE, the ground drawn round
 * the view's centre on its plane. One camera, one worker, one frame in flight.
 */
final class MenuGlobe extends Pane {
    /** What the founding page lets the globe ask of it. */
    interface Site {
        /** A click on the planet that was not a drag: the place under it, degrees. */
        void picked(double lat, double lon);

        /** The Earth world a view centred at (lat, lon) is drawn on: the spot's own while the view is centred on it, else the default world's. */
        World.Key key(double lat, double lon);
    }

    /** How close a pick from the search or Random spot opens: 0.3 km a pixel, the 5 km round the site 33 pixels across. */
    static final double PICK_KM_PX = 0.3;

    /** The closest view in founding mode: 150 m a pixel, five plots (the founding globe's closest since spec-earth 2). */
    static final double LEAST_KM_PX = 5 * World.PLOT_M / 1000.0;

    /** The widest scale the camera's globe is still north up and never its plane: GlobeFrame.HANDOFF_KM x ZOOM_STEP^ROLL_NOTCHES, 0.75 km a pixel, where its roll starts to ease (GLB1-B: a big canvas's half pixel is under it). */
    private static final double NORTH_UP_KM_PX = GlobeFrame.HANDOFF_KM * Math.pow(GlobeFrame.ZOOM_STEP, GlobeFrame.ROLL_NOTCHES);

    /** The close ground's light, as paint() gives the disc's centre (a = b = 0, z = 1): the wide pass's, so the handoff does not flash. */
    private static final double CENTRE_LIGHT = .16 + .92 * Math.pow(.77, .8);

    /** What a notch of the wheel scrolls, deltaY, as the platform gives it: a + or - button or key zooms by two of them, as main's founding globe's did. */
    private static final double NOTCH = 40;

    /** The wheel zooms by e to the deltaY over this, so a notch is a zoom of 1.2. */
    private static final double WHEEL_DIVISOR = 220;

    /** The zoom buttons' gap from the pane's top and right edges, as main's founding globe had it. */
    private static final double ZOOMS_MARGIN = 8;

    private static final int[] COLOURS = GlobePicture.colours(false);
    private static final double RADIUS = EarthProj.RADIUS_M / 1000;
    /** Around the cost of the small founding globe on four workers (GLB1-A notes). */
    private static final double MOVING_PIXELS = 640 * 360;
    /** The close ground at rest is drawn at this many pixels, not the 4,000,000 the globe is: its terrain costs 0.2 microseconds a pixel on 20 cores, so a frame at rest stays under the 150 ms that a drag waits for (GLB1-B's probe at 1920 x 1080). */
    private static final double CLOSE_PIXELS = 500_000;
    /** The far rule (the wide view below the picture's scale) is drawn at rest at FAR_PIXEL_KM / kmPx pixels, pixels times km a pixel: 500,000 kept a 1920 x 1080 frame between 100 and 340 ms from 0.8 to 2.5 km a pixel on this laptop (GLB1-B's probe), and past 2.5 the texture is drawn at full size. */
    private static final double FAR_PIXEL_KM = 500_000;
    private final ImageView earth = new ImageView();
    private final Region shade = new Region();
    private final Pane marks = new Pane();
    private final List<Pin> pins = new ArrayList<>();
    private final PauseTransition rest = new PauseTransition(Duration.millis(145));
    private final BiConsumer<MenuGlobe, City> choose;
    private EarthData data;
    private GlobeFrame camera, drawn;
    private boolean busy, pending, moving, touched, read;

    int pinCount() { return read ? pins.size() : -1; }
    private double startX, startY, left, fit;
    private Transition flight;

    /* ----- founding mode (GLB1-B) ----- */

    private Site site;
    private boolean pickable = true, foundable, dragging;
    /** The page's spot stands and the globe is to look at (step 2, the dive): a click picks nothing. */
    private boolean locked;
    /** The page's dive is under way, and what to run if it ends without landing. */
    private boolean diving;
    private Runnable diveLost;
    private double pressX, pressY;
    /** The view the picture shown was drawn for when it is the close tier's: its centre's latitude and longitude, its full-size km a pixel, and the pixel its centre is at (x, y); null when it is the globe's (drawn). */
    private double[] closeView;
    /** The world the page named for the last picture asked for, and for the picture on show (null where none was: the globe at the title, a far view the texture draws). */
    private World.Key askedKey, shownKey;
    private double spotLat = Double.NaN, spotLon = Double.NaN, siteLat = Double.NaN, siteLon = Double.NaN, ringKm = Double.NaN;
    private final Circle spotDot = new Circle(3.5, Color.web(Palette.WARN));
    private final Circle siteRing = new Circle();
    private final Line siteAcross = new Line(), siteDown = new Line();
    /** W, A, S and D held, and when they last turned the view. */
    private boolean keyW, keyA, keyS, keyD;
    private long keyNanos;
    /** The frames that turn the view while a key is held: made at the first key (an AnimationTimer needs the toolkit, which a harness's window has not started). */
    private AnimationTimer keys;
    /** The + and - buttons, in the pane only while the page's globe is this one (found()), and the keys that zoom, heard on the scene while it is. */
    private final VBox zooms = new VBox(4);
    private final EventHandler<KeyEvent> zoomKeys = e -> {
        if (site == null || e.isShortcutDown() || e.isAltDown() || getScene() == null || getScene().getFocusOwner() instanceof TextInputControl) return;
        if (zoomKey(e.getCode())) e.consume();
    };
    private Scene keyScene;

    MenuGlobe(List<SavedPlaces.Slot> slots, BiConsumer<MenuGlobe, City> choose) {
        this.choose = choose;
        setMinSize(0, 0);
        setStyle("-fx-background-color: " + Palette.STAGE + ";");
        Rectangle crop = new Rectangle();
        crop.widthProperty().bind(widthProperty());
        crop.heightProperty().bind(heightProperty());
        setClip(crop);
        earth.setManaged(false);
        shade.setMouseTransparent(true);
        marks.setPickOnBounds(false);
        getChildren().addAll(earth, shade, marks);
        getChildren().forEach(n -> n.setManaged(false));
        siteRing.setFill(Color.TRANSPARENT);
        for (var n : List.of(siteRing, siteAcross, siteDown, spotDot)) {
            n.setManaged(false);
            n.setMouseTransparent(true);
            n.setVisible(false);
        }
        for (var n : List.of(siteRing, siteAcross, siteDown)) n.setStrokeWidth(1.5);
        marks.getChildren().addAll(siteRing, siteAcross, siteDown, spotDot);
        Button closer = zoomButton("+", "Closer"), wider = zoomButton("-", "Wider");
        closer.setOnAction(e -> step(1));
        wider.setOnAction(e -> step(-1));
        zooms.getChildren().addAll(closer, wider);
        zooms.setManaged(false);
        // A press or a click on a zoom button is the button's: it picks no place under it and turns no view.
        for (var type : List.of(MouseEvent.MOUSE_PRESSED, MouseEvent.MOUSE_RELEASED, MouseEvent.MOUSE_CLICKED, MouseEvent.MOUSE_DRAGGED)) zooms.addEventHandler(type, Event::consume);
        rest.setOnFinished(e -> { moving = false; request(); });
        setCursor(Cursor.OPEN_HAND);
        setOnMousePressed(e -> {
            if (site != null) {
                requestFocus();
                pressX = e.getX();
                pressY = e.getY();
                dragging = false;
            }
            if (!e.isPrimaryButtonDown() || flight != null) return;
            startX = e.getX();
            startY = e.getY();
            setCursor(Cursor.CLOSED_HAND);
        });
        setOnMouseReleased(e -> setCursor(Cursor.OPEN_HAND));
        setOnMouseDragged(e -> {
            if (!e.isPrimaryButtonDown() || flight != null || camera == null) return;
            // A click that wobbles a few pixels still picks: the view turns only once the pointer is past them.
            if (site != null && !dragging) {
                if (Math.abs(e.getX() - pressX) + Math.abs(e.getY() - pressY) <= 4) return;
                dragging = true;
            }
            turn(startX - left, startY, e.getX() - left, e.getY());
            startX = e.getX();
            startY = e.getY();
            move();
        });
        setOnMouseClicked(e -> {
            if (site == null || !pickable || locked || flight != null || e.getButton() != MouseButton.PRIMARY || !e.isStillSincePress()) return;
            double[] ll = latLonAt(e.getX(), e.getY());
            if (ll != null) site.picked(ll[0], ll[1]);
        });
        setOnScroll(e -> {
            if (wheel(e.getX(), e.getY(), e.getDeltaY(), false)) e.consume();
        });
        setOnKeyPressed(e -> { if (site != null && held(e.getCode(), true)) e.consume(); });
        setOnKeyReleased(e -> { if (site != null && held(e.getCode(), false)) e.consume(); });
        focusedProperty().addListener((o, was, now) -> { if (!now) letGo(); });
        sceneProperty().addListener((o, was, now) -> {
            listenKeys();
            if (now == null) {
                rest.stop();
                if (flight != null) flight.stop();
                if (site != null) flight = null;
                diveLost();
                letGo();
                return;
            }
            // A direct load can attach the title and open the ground in the same FX turn.
            // Such a menu must never start a planet picture (MapWaitCheck 7).
            Platform.runLater(() -> {
                if (getScene() != now) return;
                Thread.ofVirtual().name("Menu Earth").start(() -> {
                    EarthData reader = EarthSite.gameData().reader();
                    if (reader != null) reader.identity();  // prepare's first lookup can read the file
                    List<City> cities = SavedPlaces.read(slots);
                    Platform.runLater(() -> {
                        if (getScene() != now) return;
                        data = reader;
                        read = true;
                        if (reader != null) GlobePicture.prepare(reader, () -> Platform.runLater(this::request));
                        for (City city : cities) pins.add(new Pin(city, pins.isEmpty()));
                        if (!touched && !cities.isEmpty() && camera != null) face(cities.getFirst());
                        request();
                    });
                });
            });
        });
    }

    private void face(City city) {
        camera.set(Math.clamp(city.latitude() - 10, -75, 75), city.longitude() + 23, fit);
    }

    @Override protected void layoutChildren() {
        double w = getWidth(), h = getHeight();
        if (w < 1 || h < 1) return;
        // The zoom buttons stand in the top right corner, clear of the page's panels at the left.
        if (zooms.getParent() == this) {
            zooms.autosize();
            zooms.relocate(w - zooms.getWidth() - ZOOMS_MARGIN, ZOOMS_MARGIN);
        }
        double width = Math.round(.84 * w);
        left = Math.round(.71 * w - width / 2);
        double scale = camera == null ? 1 : camera.kmPx() / fit;
        fit = RADIUS / Math.min(.578 * h, .327 * w);
        double km = fit * scale;
        if (camera != null && width == camera.width() && h == camera.height()) return;
        double lat = camera == null ? 30 : camera.centreLat();
        double lon = camera == null ? -38 : camera.centreLon();
        camera = new GlobeFrame(width, h, lat, lon);
        camera.set(lat, lon, km);
        if (site != null && !isWide()) camera.set(lat, lon, snapped(camera.kmPx()));
        if (!touched && !pins.isEmpty()) face(pins.getFirst().city);
        earth.setX(left);
        earth.setFitWidth(width);
        earth.setFitHeight(h);
        shade.resizeRelocate(left - 1, 0, Math.max(200, w * .2), h);
        shade.setStyle("-fx-background-color: linear-gradient(to right, #0b1118, transparent);");
        marks.resize(w, h);
        request();
    }

    private void move() {
        moving = touched = true;
        rest.playFromStart();
        request();
    }

    private void request() {
        if (!read || getScene() == null || camera == null) return;
        if (busy) { pending = true; return; }
        int width = (int) camera.width(), height = (int) camera.height();
        boolean close = site != null && !isWide();
        // The wide view below the picture's scale is drawn by the far rule only at rest, and where the rule's budget
        // reaches it (GLB1-B): moving, or where it would be the texture anyway, the texture draws it as the title does,
        // because the rule costs up to seconds a frame there.
        boolean far = site != null && !close && camera.kmPx() < GlobeFrame.PICTURE_FROM_KM;
        double rule = far && !moving ? rulePixels(width, height) : 0;
        double scale = Math.min(1, Math.sqrt((moving ? MOVING_PIXELS : close ? CLOSE_PIXELS : rule > 0 ? rule : 4_000_000) / (width * (double) height)));
        // The close ground is drawn a whole number of plots a pixel, so a smaller image takes the size at which those
        // plots are the camera's scale (a rounded scale would slip the pointer's grip on a drag): `every` plots a pixel
        // in an image of width x p / every, p being the plots a pixel the camera has.
        double p = camera.kmPx() * 1000 / World.PLOT_M;
        long every = Math.max(1, Math.round(p / scale));
        int w = Math.max(1, (int) Math.round(close ? width * p / every : width * scale));
        int h = Math.max(1, (int) Math.round(close ? height * p / every : height * scale));
        GlobeFrame view = camera.copy(width, height, camera.kmPx());
        GlobeFrame small = camera.copy(w, h, camera.kmPx() * width / w);
        // The world the view is drawn on is the page's to say, asked here on the FX thread. The close tier's image is
        // whole plots a pixel and its middle plot is pixel (w / 2, h / 2): the scale and centre it truly has, at full
        // size, are what the marks are laid by.
        World.Key key = site == null || far && rule == 0 ? null : site.key(camera.centreLat(), camera.centreLon());
        askedKey = key;
        double[] seen = close ? new double[] { camera.centreLat(), camera.centreLon(), plots(small.kmPx()) * World.PLOT_M / 1000.0 * w / width,
            (w / 2) * (double) width / w, (h / 2) * (double) height / h } : null;
        EarthData reader = data;
        busy = true;
        Thread.ofVirtual().name("Menu frame").start(() -> {
            try {
                GlobePicture picture = reader == null ? null : GlobePicture.best(reader);
                int[] pixels = paint(picture, small, w, h, key, close && reader != null);
                Platform.runLater(() -> show(view, seen, key, pixels, w, h));
            } catch (RuntimeException e) {
                System.out.println("Could not draw the menu globe: " + e);
                Platform.runLater(this::finished);
            }
        });
    }

    private void finished() {
        busy = false;
        if (pending) { pending = false; request(); }
    }

    private void show(GlobeFrame view, double[] seen, World.Key key, int[] pixels, int w, int h) {
        try {
            if (getScene() == null || view.width() != camera.width() || view.height() != camera.height()) return;
            WritableImage image = earth.getImage() instanceof WritableImage old && old.getWidth() == w && old.getHeight() == h
                    ? old : new WritableImage(w, h);
            image.getPixelWriter().setPixels(0, 0, w, h, PixelFormat.getIntArgbPreInstance(), pixels, 0, w);
            earth.setImage(image);
            drawn = view;
            closeView = seen;
            shownKey = key;
            if (site != null) placeMarks();
            else if (seen == null) {
                List<Bounds> labels = new ArrayList<>();
                for (Pin pin : pins) pin.place(labels);
            }
        } finally {
            finished();
        }
    }

    /**
     * The prototype's light from the upper left, a blue limb, and a dark sea until the first texture is ready.
     * In founding mode `key` names the world the view is drawn on (GlobePicture.view()), and `ground` has the
     * close tier's ground drawn round the view's centre instead, in the light of the disc's centre (GLB1-B).
     */
    private static int[] paint(GlobePicture picture, GlobeFrame view, int w, int h, World.Key key, boolean ground) {
        if (ground) {
            int[] px = ground(key, view.centreLat(), view.centreLon(), view.kmPx(), w, h);
            GlobePicture.bands(h, GlobePicture.cores(), (from, to) -> {
                for (int i = from * w; i < to * w; i++) px[i] = rgb(CENTRE_LIGHT * (px[i] >> 16 & 255), CENTRE_LIGHT * (px[i] >> 8 & 255), CENTRE_LIGHT * (px[i] & 255));
            });
            return px;
        }
        int[] px = new int[w * h];
        double r = RADIUS / view.kmPx();
        if (picture != null && key != null) picture.view(view, key, COLOURS, 0, px);
        GlobePicture.bands(h, GlobePicture.cores(), (from, to) -> {
            if (picture != null && key == null) picture.frame(view, COLOURS, 0, px, from, to);
            for (int y = from; y < to; y++) {
                double b = (h * .5 - y - .5) / r;
                for (int x = 0; x < w; x++) {
                    int i = y * w + x;
                    double a = (x + .5 - w * .5) / r, q = a * a + b * b;
                    if (q >= 1) {
                        double d = Math.sqrt(q) - 1;
                        double glow = .75 * Math.exp(-26 * d) + .25 * Math.exp(-7 * d);
                        px[i] = rgb(11 + 51 * glow, 17 + 107 * glow, 24 + 184 * glow);
                    } else {
                        int c = picture == null ? 0x294d73 : px[i];
                        double z = Math.sqrt(1 - q), edge = (1 - z) * (1 - z) * (1 - z);
                        double light = .16 + .92 * Math.pow(Math.max(0, .45 * (b - a) + .77 * z), .8);
                        px[i] = rgb(light * (c >> 16 & 255) + 24 * edge, light * (c >> 8 & 255) + 51 * edge,
                                light * (c & 255) + 86 * edge);
                    }
                }
            }
        });
        return px;
    }

    private static int rgb(double r, double g, double b) {
        return 0xff000000 | Math.min(255, (int) r) << 16 | Math.min(255, (int) g) << 8 | Math.min(255, (int) b);
    }

    void fly(City city, Runnable landed) {
        if (flight != null) return;
        marks.setVisible(false);
        rest.stop();
        moving = touched = true;
        double lat = camera.centreLat(), lon = camera.centreLon(), factor = camera.kmPx() / fit;
        double delta = Math.IEEEremainder(city.longitude() - lon, 360);
        flight = new Transition() {
            { setCycleDuration(Duration.millis(520)); }
            @Override protected void interpolate(double t) {
                camera.set(lat + t * (city.latitude() - lat), lon + t * delta, fit * factor / (1 + 2 * t));
                request();
            }
        };
        flight.setOnFinished(e -> {
            moving = false;
            request();
            landed.run();
        });
        flight.play();
    }

    /* =====================================================================
       FOUNDING MODE (GLB1-B): the founding page's globe, moved here
       ===================================================================== */

    private static final Color FOUNDABLE = Color.web(Palette.ACCENT_LIGHT), NOT_FOUNDABLE = Color.web(Palette.BAD_SOFT);

    /** Founding mode on for a page, or off with null: the pins are shown again, and the view no closer than the title lets it be. */
    void found(Site now) {
        boolean was = site != null;
        site = now;
        setFocusTraversable(now != null);
        letGo();
        dragging = false;
        locked = false;
        if (now != null) {
            touched = true;
            for (Pin pin : pins) pin.hide();
            if (zooms.getParent() != this) getChildren().add(zooms);
            requestLayout();
        } else if (was) {
            getChildren().remove(zooms);
            endFlight();
            moving = false;
            closeView = null;
            if (camera != null && camera.kmPx() < fit / 4) camera.set(camera.centreLat(), camera.centreLon(), fit / 4);
        }
        listenKeys();
        placeMarks();
        request();
    }

    /** Whether a click picks a place and the marks show: false on a generated world, which has no Earth to pick on. */
    void pickable(boolean on) {
        pickable = on;
        placeMarks();
        rekey();
    }

    /** The page's world may have changed (a seed typed, rolled): the ground is drawn again if the view is now on another world than the last picture was asked for (REV-GLB1-B round 1, 5). */
    void rekey() {
        if (site == null || camera == null || askedKey == null) return;
        if (!askedKey.equals(site.key(camera.centreLat(), camera.centreLon()))) request();
    }

    /** The marks of the page's spot and its site (NaN for none): the site's ring has the radius ringKm and is the accent where `foundable`, else the warning. */
    void marks(double spotLat, double spotLon, double siteLat, double siteLon, double ringKm, boolean foundable) {
        this.spotLat = spotLat;
        this.spotLon = spotLon;
        this.siteLat = siteLat;
        this.siteLon = siteLon;
        this.ringKm = ringKm;
        this.foundable = foundable;
        placeMarks();
        rekey();
    }

    /** The view flown to a place over 520 ms, as fly() does, and (`closer`) to PICK_KM_PX if it is wider than that. */
    void centre(double lat, double lon, boolean closer) {
        if (camera == null || diving) return;   // a dive takes no other flight: it would end without landing
        double km = closer && camera.kmPx() > PICK_KM_PX ? PICK_KM_PX : camera.kmPx();
        travel(lat, lon, Math.clamp(km, LEAST_KM_PX, camera.mostKmPx()), 520, null);
    }

    /**
     * Start's dive: the view flown in to a place over 700 ms, down to LEAST_KM_PX, across the handoff into the ground, and `landed` run on the FX
     * thread - or, when the dive ends without landing (its flight stopped, the globe taken off the scene), `lost` run instead, so the page unlocks.
     * The globe takes no centre() in a dive.
     */
    void dive(double lat, double lon, Runnable landed, Runnable lost) {
        if (camera == null) {
            landed.run();
            return;
        }
        endFlight();
        diving = true;
        diveLost = lost;
        travel(lat, lon, LEAST_KM_PX, 700, () -> {
            diving = false;
            diveLost = null;
            landed.run();
        });
    }

    /** Lets the page know its dive ended without landing. */
    private void diveLost() {
        Runnable lost = diveLost;
        boolean was = diving;
        diving = false;
        diveLost = null;
        if (was && lost != null) lost.run();
    }

    /** The page's spot stands and the globe is to look at (step 2, the dive): a click picks nothing while it is locked. */
    void lock(boolean on) { locked = on; }

    /**
     * The place under a point of this pane, through the picture on show, degrees; null off the planet, and outside the picture, where no ground is
     * on show (REV-GLB1-B round 1, 10). Between a resize and the picture drawn for the new size, the picture on show is the old size's stretched
     * over the new one, so the point is taken through that stretch: a click lands on the ground it is seen on.
     */
    double[] latLonAt(double x, double y) {
        if (camera == null || drawn == null) return null;
        double ix = x - left;
        if (ix < 0 || y < 0 || ix >= camera.width() || y >= camera.height()) return null;
        double px = ix / stretchX(), py = y / stretchY();
        if (closeView != null) return planeLatLonAt(closeView[0], closeView[1], closeView[2], closeView[3], closeView[4], px, py);
        return drawn.latLonAt(px, py);
    }

    /** How far the picture on show is stretched across and down to fill the camera's size now: 1 once the picture is the size's own. */
    private double stretchX() { return drawn == null ? 1 : camera.width() / drawn.width(); }

    private double stretchY() { return drawn == null ? 1 : camera.height() / drawn.height(); }

    /** Where a place is drawn, in this pane's coordinates; null where it is not seen. */
    double[] at(double lat, double lon) {
        double[] p = drawnAt(lat, lon);
        return p == null ? null : new double[] { left + p[0], p[1] };
    }

    /** The camera's scale, km a pixel; NaN before there is one. */
    double kmPx() { return camera == null ? Double.NaN : camera.kmPx(); }

    /** The widest scale the camera has, km a pixel (the whole planet in its picture); NaN before there is one. */
    double widest() { return camera == null ? Double.NaN : camera.mostKmPx(); }

    /** The world the picture on show was drawn on, as the page named it; null where it named none. */
    World.Key shownKey() { return shownKey; }

    /** Whether a flight (a centring or the dive) is under way. */
    boolean flying() { return flight != null; }

    /** Where a place lies in the picture shown, in its own pixels: through the view it was drawn for; null where it is not seen. */
    private double[] drawnAt(double lat, double lon) {
        if (camera == null || drawn == null) return null;
        double[] p = closeView != null ? planeAt(closeView[0], closeView[1], closeView[2], closeView[3], closeView[4], lat, lon) : drawn.at(lat, lon);
        return p == null ? null : new double[] { p[0] * stretchX(), p[1] * stretchY() };
    }

    /** The marks laid through the view last drawn, so they sit on the picture shown in both tiers; none for NaN, off the picture, or while nothing is pickable. */
    private void placeMarks() {
        double[] s = markAt(spotLat, spotLon), c = markAt(siteLat, siteLon);
        spotDot.setVisible(s != null);
        if (s != null) {
            spotDot.setCenterX(s[0]);
            spotDot.setCenterY(s[1]);
        }
        double km = closeView != null ? closeView[2] : drawn == null ? Double.NaN : drawn.kmPx(), r = ringKm / km * stretchX();
        Color stroke = foundable ? FOUNDABLE : NOT_FOUNDABLE;
        siteRing.setVisible(c != null && r >= 4);
        siteAcross.setVisible(c != null);
        siteDown.setVisible(c != null);
        if (c == null) return;
        siteRing.setCenterX(c[0]);
        siteRing.setCenterY(c[1]);
        if (r >= 4) siteRing.setRadius(r);
        siteAcross.setStartX(c[0] - 6);
        siteAcross.setEndX(c[0] + 6);
        siteAcross.setStartY(c[1]);
        siteAcross.setEndY(c[1]);
        siteDown.setStartX(c[0]);
        siteDown.setEndX(c[0]);
        siteDown.setStartY(c[1] - 6);
        siteDown.setEndY(c[1] + 6);
        siteRing.setStroke(stroke);
        siteAcross.setStroke(stroke);
        siteDown.setStroke(stroke);
    }

    /** A mark's place in this pane: null for NaN, for a place not seen, and for one off the picture. */
    private double[] markAt(double lat, double lon) {
        if (site == null || !pickable || camera == null || Double.isNaN(lat) || Double.isNaN(lon)) return null;
        double[] p = drawnAt(lat, lon);
        return p != null && p[0] >= 0 && p[0] <= camera.width() && p[1] >= 0 && p[1] <= camera.height() ? new double[] { left + p[0], p[1] } : null;
    }

    /* ----- the two tiers ----- */

    /** The scale from which the view is drawn through the map's globe: wider is WIDE, closer CLOSE. The camera's own canvas's half pixel (GlobeFrame.halfPixelKm(), it is no longer 560 x 270), but never closer than NORTH_UP_KM_PX. */
    private double handoff() {
        return Math.max(GlobeFrame.halfPixelKm(camera.width(), camera.height()), NORTH_UP_KM_PX);
    }

    /** Whether the camera is wide: drawn through the map's globe. */
    private boolean isWide() { return camera.kmPx() >= handoff(); }

    /** A scale as drawn: close, a whole number of plots a pixel, five at least. */
    private double snapped(double km) {
        return km >= handoff() ? km : Math.max(5, plots(km)) * World.PLOT_M / 1000.0;
    }

    /** The pixels the far rule is drawn at, at rest: FAR_PIXEL_KM / kmPx; 0 where that leaves its image's km a pixel at the picture's scale or past, where GlobePicture.view() would draw the texture anyway, so the texture is drawn at full size instead. */
    private double rulePixels(int width, int height) {
        double px = Math.min(4_000_000, FAR_PIXEL_KM / camera.kmPx());
        double scale = Math.min(1, Math.sqrt(px / (width * (double) height)));
        return camera.kmPx() / scale >= GlobeFrame.PICTURE_FROM_KM ? 0 : px;
    }

    /** The plots a pixel of a scale, rounded: what ground() draws at. */
    private static long plots(double kmPx) { return Math.max(1, Math.round(kmPx * 1000 / World.PLOT_M)); }

    /**
     * A zoom by a factor (under one closer) at a point of the picture: the point under it stays under it - through the globe while wide, round the view's
     * centre close - or, `centred`, on the view's centre, which stays the centre (a button's or a key's: x and y are not asked).
     */
    private void zoom(double x, double y, double by, boolean centred) {
        if (site == null) {
            camera.zoomAt(x, y, by);
            return;
        }
        double was = camera.kmPx(), to = snapped(Math.max(LEAST_KM_PX, Math.min(camera.mostKmPx(), was * by)));
        double lat = camera.centreLat(), lon = camera.centreLon(), cx = Math.floor(camera.width() / 2), cy = Math.floor(camera.height() / 2);
        if (centred) {
            camera.set(lat, lon, to);
            return;
        }
        if (was >= handoff() && to >= handoff()) {
            camera.zoomAt(x, y, to / was);
            if (camera.kmPx() < handoff()) camera.set(camera.centreLat(), camera.centreLon(), handoff());
            return;
        }
        double[] p = was >= handoff() ? camera.latLonAt(x, y) : planeLatLonAt(lat, lon, was, cx, cy, x, y);
        if (p != null) {
            // The point back under the pointer on the plane round the old centre, at the new scale.
            EarthProj plane = new EarthProj(lat, EarthProj.normaliseLon(lon));
            double[] xy = new double[2], ll = new double[2];
            if (plane.forward(p[0], p[1], xy) && plane.inverse(xy[0] - (x - cx) * to * 1000, xy[1] + (y - cy) * to * 1000, ll)) {
                lat = ll[0];
                lon = ll[1];
            }
        }
        camera.set(lat, lon, to);
    }

    /**
     * The wheel's zoom by a scroll of deltaY (positive closer) at a point of this pane, or `centred` on the view's centre: bounded by the closest and the
     * widest view the page lets it be. False when it did nothing (a flight, no camera, no scroll).
     */
    private boolean wheel(double x, double y, double deltaY, boolean centred) {
        if (flight != null || camera == null || deltaY == 0) return false;
        double km = Math.clamp(camera.kmPx() * Math.exp(-deltaY / WHEEL_DIVISOR), site == null ? fit / 4 : LEAST_KM_PX, camera.mostKmPx());
        zoom(x - left, y, km / camera.kmPx(), centred);
        move();
        return true;
    }

    /** A + (positive) or - button or key: two wheel notches a step, on the view's centre, bounded as the wheel is. */
    private void step(int steps) {
        wheel(0, 0, steps * 2 * NOTCH, true);
    }

    /** A key of the zoom - + (also =, and the numpad's) closer, - (and the numpad's) wider; whether the key was one. */
    private boolean zoomKey(KeyCode code) {
        int steps = switch (code) {
            case PLUS, EQUALS, ADD -> 1;
            case MINUS, SUBTRACT -> -1;
            default -> 0;
        };
        if (steps == 0) return false;
        step(steps);
        return true;
    }

    /** The keys of the zoom heard on the scene while this is the founding page's globe, and on none else: the page has them as well as the globe. */
    private void listenKeys() {
        Scene now = site == null ? null : getScene();
        if (now == keyScene) return;
        if (keyScene != null) keyScene.removeEventHandler(KeyEvent.KEY_PRESSED, zoomKeys);
        keyScene = now;
        if (now != null) now.addEventHandler(KeyEvent.KEY_PRESSED, zoomKeys);
    }

    /** A zoom button as main's founding globe had it. */
    private static Button zoomButton(String words, String tip) {
        Button b = new Button(words);
        b.setStyle("-fx-font-size: 14px; -fx-font-weight: bold; -fx-text-fill: " + Palette.TEXT_HEAD + ";"
                + " -fx-background-color: " + Palette.RAISED + "; -fx-background-radius: 6; -fx-border-color: " + Palette.EDGE + ";"
                + " -fx-border-radius: 6; -fx-padding: 0; -fx-min-width: 28; -fx-min-height: 28; -fx-cursor: hand;");
        b.setTooltip(new Tooltip(tip));
        return b;
    }

    /** The view turned by the pointer from (x0, y0) to (x1, y1): the point grabbed stays under it - the globe's drag while wide, the plane round the view's centre slid close. */
    private void turn(double x0, double y0, double x1, double y1) {
        if (site == null || isWide()) camera.drag(x0, y0, x1, y1);
        else slide(x1 - x0, y1 - y0);
    }

    /** Close, the ground slid by (dx, dy) pixels: the new centre is the point that lay (dx, dy) back from it, on the plane round the old. */
    private void slide(double dx, double dy) {
        double[] ll = new double[2];
        double m = camera.kmPx() * 1000;
        if (new EarthProj(camera.centreLat(), EarthProj.normaliseLon(camera.centreLon())).inverse(-dx * m, dy * m, ll)) {
            camera.set(ll[0], ll[1], camera.kmPx());
        }
    }

    /** The latitude and longitude at pixel (px, py) of a view of the plane round (lat, lon), km a pixel, whose centre is pixel (cx, cy); null off the planet. */
    private static double[] planeLatLonAt(double lat, double lon, double kmPx, double cx, double cy, double px, double py) {
        double[] ll = new double[2];
        return new EarthProj(lat, EarthProj.normaliseLon(lon)).inverse((px - cx) * kmPx * 1000, (cy - py) * kmPx * 1000, ll) ? ll : null;
    }

    /** Where a latitude and longitude lie in that view; null where it is not seen. */
    private static double[] planeAt(double lat, double lon, double kmPx, double cx, double cy, double atLat, double atLon) {
        double[] xy = new double[2];
        if (!new EarthProj(lat, EarthProj.normaliseLon(lon)).forward(atLat, atLon, xy)) return null;
        return new double[] { cx + xy[0] / 1000 / kmPx, cy - xy[1] / 1000 / kmPx };
    }

    /**
     * The ground close, w x h pixels, a whole number of plots a pixel: the city's own far view (MapTiles.nodeTerrain())
     * on the Earth world `key` names - centred at (lat0, lon0), the view's centre, so the world's middle plot is the
     * view's middle pixel - each pixel's colour by its cover and relief as the map's far nodes are (ET1 slice D); the
     * void past the planet's rim. Cut in nodes, a band of them a core, on the frames' pool, as the globe's frames are
     * (the small moving image has only a few rows of nodes). Ported from the founding page's groundPixels (GLB1-B):
     * its canvas's size is a parameter.
     */
    static int[] ground(World.Key key, double lat0, double lon0, double kmPx, int w, int h) {
        long s = plots(kmPx);
        int n = MapFrame.NODE_PX, across = (w + n - 1) / n, down = (h + n - 1) / n;
        long x0 = World.SIDE / 2 - (w / 2) * s, y0 = World.SIDE / 2 - (h / 2) * s;
        int[] out = new int[w * h];
        GlobePicture.bands(across * down, GlobePicture.cores(), (k0, k1) -> {
            for (int k = k0; k < k1; k++) {
                int nx = k % across, ny = k / across;
                byte[] relief = new byte[n * n], node = MapTiles.nodeTerrain(key, x0 + (long) nx * n * s, y0 + (long) ny * n * s, s, relief);
                for (int v = 0; v < n && ny * n + v < h; v++) {
                    for (int u = 0; u < n && nx * n + u < w; u++) {
                        int i = nx * n + u, j = ny * n + v;
                        double mx = EarthProj.metresX(x0 + (i + 0.5) * s), my = EarthProj.metresY(y0 + (j + 0.5) * s);
                        out[j * w + i] = EarthProj.onPlanet(mx, my) ? TileRaster.colour(node[v * n + u], relief[v * n + u]) : TileRaster.VOID;
                    }
                }
            }
        });
        return out;
    }

    /* ----- flights ----- */

    /** A flight to a place at a scale: the position by the zoom's own curve (the place keeps its pixel while the scale falls geometrically), the scale geometric, `landed` run at the end. */
    private void travel(double lat, double lon, double toKm, double millis, Runnable landed) {
        endFlight();
        rest.stop();
        moving = touched = true;
        double lat0 = camera.centreLat(), lon0 = camera.centreLon(), km0 = camera.kmPx();
        double delta = Math.IEEEremainder(lon - lon0, 360), r = toKm / km0;
        Transition t = new Transition() {
            { setCycleDuration(Duration.millis(millis)); }
            @Override protected void interpolate(double f) {
                double u = Math.abs(r - 1) < 1e-9 ? f : (1 - Math.pow(r, f)) / (1 - r);
                double km = f >= 1 ? toKm : km0 * Math.pow(r, f);
                camera.set(lat0 + u * (lat - lat0), lon0 + u * delta, snapped(km));
                request();
            }
        };
        flight = t;
        t.setOnFinished(e -> {
            if (flight != t) return;
            flight = null;
            moving = false;
            request();
            if (landed != null) landed.run();
        });
        t.play();
    }

    private void endFlight() {
        if (flight == null) return;
        flight.stop();
        flight = null;
        diveLost();
    }

    /* ----- W, A, S and D (the founding page's, as the map's: MapFrame.keyVelocity()) ----- */

    /** A key down or up on the focused globe: true when it was one of the four. */
    private boolean held(KeyCode code, boolean down) {
        switch (code) {
            case W: keyW = down; break;
            case A: keyA = down; break;
            case S: keyS = down; break;
            case D: keyD = down; break;
            default: return false;
        }
        if (keyW || keyA || keyS || keyD) {
            if (keyNanos == 0) keyNanos = System.nanoTime();
            if (keys == null) keys = new AnimationTimer() {
                @Override public void handle(long now) { keysFrame(); }
            };
            keys.start();
        }
        return true;
    }

    /** The focus gone: the keys let go, whose key-ups it would not hear. */
    private void letGo() {
        keyW = keyA = keyS = keyD = false;
    }

    /** A frame of the keys held: the view turned by MapFrame.keyVelocity() over the time since the last - the globe's keyPan() while wide, the ground slid close. */
    private void keysFrame() {
        if (!(keyW || keyA || keyS || keyD) || camera == null || getScene() == null) {
            keyNanos = 0;
            if (keys != null) keys.stop();
            return;
        }
        long now = System.nanoTime();
        double dt = keyNanos == 0 ? 0 : (now - keyNanos) / 1e9;
        keyNanos = now;
        if (flight != null) return;
        double[] v = MapFrame.keyVelocity(keyW, keyA, keyS, keyD);
        if (isWide()) camera.keyPan(v, dt);
        else {
            double[] d = MapFrame.keyStep(v, dt);
            slide(d[0], d[1]);
        }
        move();
    }

    private final class Pin {
        final City city;
        final Button name = new Button();
        final Circle dot;
        final Line stem = new Line();

        Pin(City city, boolean first) {
            this.city = city;
            String edge = first ? Palette.MONEY : Palette.TEXT;
            dot = new Circle(6, Color.web(edge));
            dot.setStroke(Color.web(edge, .32));
            dot.setStrokeWidth(4);
            dot.setStrokeType(javafx.scene.shape.StrokeType.OUTSIDE);
            stem.setStroke(Color.web(edge, .74));
            stem.setMouseTransparent(true);
            dot.setCursor(Cursor.HAND);
            dot.setOnMouseClicked(e -> {
                if (e.getButton() == javafx.scene.input.MouseButton.PRIMARY && e.isStillSincePress()) name.fire();
            });
            Label title = new Label(city.header().getCityName());
            title.setStyle(Fonts.sansSemiBold() + "-fx-text-fill: " + Palette.TEXT + "; -fx-font-size: 15px;");
            Label people = new Label(NumberFormat.getIntegerInstance().format(city.header().getPopulation()) + " people");
            people.setStyle("-fx-text-fill: " + Palette.TEXT_LABEL + "; -fx-font-size: 13px;");
            name.setGraphic(new VBox(1, title, people));
            name.setAccessibleText(title.getText() + ", " + people.getText());
            name.setAlignment(Pos.CENTER_LEFT);
            name.setCursor(Cursor.HAND);
            name.setOnAction(e -> choose.accept(MenuGlobe.this, city));
            Runnable paint = () -> name.setStyle("-fx-background-radius: 7; -fx-border-radius: 7; -fx-padding: 5 11;"
                    + "-fx-background-color: " + (name.isHover() ? Palette.HOVER : "rgba(16,25,36,.94)") + ";"
                    + "-fx-border-color: " + (name.isFocused() || first ? Palette.MONEY : Palette.CONTROL_EDGE) + ";");
            paint.run();
            name.focusedProperty().addListener(o -> paint.run());
            name.hoverProperty().addListener(o -> paint.run());
            marks.getChildren().addAll(stem, dot, name);
            for (var n : List.of(stem, dot, name)) {
                n.setManaged(false);
                n.setVisible(false);
            }
        }

        void hide() {
            dot.setVisible(false);
            stem.setVisible(false);
            name.setVisible(false);
        }

        void place(List<Bounds> labels) {
            double[] p = drawn.at(city.latitude(), city.longitude());
            double margin = Math.max(430, getWidth() * .35);
            boolean on = p != null && left + p[0] >= margin && left + p[0] < getWidth() - 10
                    && p[1] >= 10 && p[1] <= getHeight() - 10;
            dot.setVisible(on);
            if (!on) {
                stem.setVisible(false);
                name.setVisible(false);
                return;
            }
            double x = left + p[0], y = p[1];
            dot.setCenterX(x);
            dot.setCenterY(y);
            name.applyCss();
            double w = Math.min(220, Math.ceil(name.prefWidth(-1)));
            double h = Math.ceil(name.prefHeight(w));
            // Adjacent and coincident sites keep separate buttons. Try above and below, on either side.
            for (int step = 0; step < 2 * pins.size() + 2; step++) {
                double top = y + (step % 2 == 0 ? -1 : 1) * (step / 2 * (h + 6) + 6) - (step % 2 == 0 ? h : 0);
                top = Math.clamp(top, 8, getHeight() - h - 8);
                for (double at : new double[] {x + 16, x - w - 16}) {
                    if (at < margin || at + w > getWidth() - 8) continue;
                    Bounds box = new BoundingBox(at - 2, top - 2, w + 4, h + 4);
                    if (labels.stream().anyMatch(box::intersects)) continue;
                    labels.add(box);
                    stem.setStartX(x);
                    stem.setStartY(y);
                    stem.setEndX(at < x ? at + w : at);
                    stem.setEndY(top + h / 2);
                    name.resizeRelocate(at, top, w, h);
                    name.setVisible(true);
                    stem.setVisible(true);
                    return;
                }
            }
            stem.setVisible(false);
            name.setVisible(false);
        }
    }
}
