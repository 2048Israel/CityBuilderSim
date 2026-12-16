package ham.citybuildersim.ui;

import ham.citybuildersim.EarthData;
import ham.citybuildersim.EarthProj;
import ham.citybuildersim.EarthSite;
import ham.citybuildersim.GlobeFrame;
import ham.citybuildersim.GlobePicture;
import ham.citybuildersim.ui.Palette.Fonts;
import ham.citybuildersim.ui.SavedPlaces.City;
import java.text.NumberFormat;
import java.util.ArrayList;
import java.util.List;
import java.util.function.BiConsumer;
import javafx.animation.PauseTransition;
import javafx.animation.Transition;
import javafx.application.Platform;
import javafx.geometry.BoundingBox;
import javafx.geometry.Bounds;
import javafx.geometry.Pos;
import javafx.scene.Cursor;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.image.ImageView;
import javafx.scene.image.PixelFormat;
import javafx.scene.image.WritableImage;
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
 */
final class MenuGlobe extends Pane {
    private static final int[] COLOURS = GlobePicture.colours(false);
    private static final double RADIUS = EarthProj.RADIUS_M / 1000;
    /** Around the cost of the small founding globe on four workers (GLB1-A notes). */
    private static final double MOVING_PIXELS = 640 * 360;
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
        rest.setOnFinished(e -> { moving = false; request(); });
        setCursor(Cursor.OPEN_HAND);
        setOnMousePressed(e -> {
            if (!e.isPrimaryButtonDown() || flight != null) return;
            startX = e.getX();
            startY = e.getY();
            setCursor(Cursor.CLOSED_HAND);
        });
        setOnMouseReleased(e -> setCursor(Cursor.OPEN_HAND));
        setOnMouseDragged(e -> {
            if (!e.isPrimaryButtonDown() || flight != null || camera == null) return;
            camera.drag(startX - left, startY, e.getX() - left, e.getY());
            startX = e.getX();
            startY = e.getY();
            move();
        });
        setOnScroll(e -> {
            if (flight != null || camera == null || e.getDeltaY() == 0) return;
            double km = Math.clamp(camera.kmPx() * Math.exp(-e.getDeltaY() / 220), fit / 4, camera.mostKmPx());
            camera.zoomAt(e.getX() - left, e.getY(), km / camera.kmPx());
            move();
            e.consume();
        });
        sceneProperty().addListener((o, was, now) -> {
            if (now == null) {
                rest.stop();
                if (flight != null) flight.stop();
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
        busy = true;
        int width = (int) camera.width(), height = (int) camera.height();
        double scale = Math.min(1, Math.sqrt((moving ? MOVING_PIXELS : 4_000_000) / (width * (double) height)));
        int w = Math.max(1, (int) Math.round(width * scale)), h = Math.max(1, (int) Math.round(height * scale));
        GlobeFrame view = camera.copy(width, height, camera.kmPx());
        GlobeFrame small = camera.copy(w, h, camera.kmPx() * width / w);
        EarthData reader = data;
        Thread.ofVirtual().name("Menu frame").start(() -> {
            try {
                GlobePicture picture = reader == null ? null : GlobePicture.best(reader);
                int[] pixels = paint(picture, small, w, h);
                Platform.runLater(() -> show(view, pixels, w, h));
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

    private void show(GlobeFrame view, int[] pixels, int w, int h) {
        try {
            if (getScene() == null || view.width() != camera.width() || view.height() != camera.height()) return;
            WritableImage image = earth.getImage() instanceof WritableImage old && old.getWidth() == w && old.getHeight() == h
                    ? old : new WritableImage(w, h);
            image.getPixelWriter().setPixels(0, 0, w, h, PixelFormat.getIntArgbPreInstance(), pixels, 0, w);
            earth.setImage(image);
            drawn = view;
            List<Bounds> labels = new ArrayList<>();
            for (Pin pin : pins) pin.place(labels);
        } finally {
            finished();
        }
    }

    /** The prototype's light from the upper left, a blue limb, and a dark sea until the first texture is ready. */
    private static int[] paint(GlobePicture picture, GlobeFrame view, int w, int h) {
        int[] px = new int[w * h];
        double r = RADIUS / view.kmPx();
        GlobePicture.bands(h, GlobePicture.cores(), (from, to) -> {
            if (picture != null) picture.frame(view, COLOURS, 0, px, from, to);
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
