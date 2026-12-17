package ham.citybuildersim.ui;

import javafx.beans.InvalidationListener;
import javafx.beans.WeakInvalidationListener;
import javafx.geometry.Rectangle2D;
import javafx.scene.Scene;
import javafx.stage.Screen;
import javafx.stage.Stage;

import java.util.List;
import java.util.function.Function;

/**
 * The least the game's window is let be: the scene, what the player sees, at least WIDE x HIGH logical px, or what the visual
 * bounds of the screen the window is on leave where they are smaller, kept as the window moves between screens and scales.
 *
 * WHY: REV-TOUR2 delta 11. The least was read once, from the primary screen, and set as the stage's size. JavaFX turns a stage's
 * least into physical px when it is set (WindowStage.setMinimumSize) and never again, so a window moved from a 200% screen to a
 * 100% one kept a 1920 x 1080 physical least on a 1366 x 768 screen. And a stage's size counts its frame and title bar, which the
 * player does not see. Delta 12: that frame, read as the stage less its scene, was read while the window grew to its least, when
 * the stage's size has changed and the scene's not yet, so each read asked for a frame more, up to the screen's edge; and a
 * least of the screen's visual bounds could be a physical px past its work area, which JavaFX gives in whole logical px.
 */
public final class LeastWindow {

    /** The least the scene is let be, in logical px: a 1080p screen at 150% scaling, the smallest real screen (WIN1, Jerus 2026-12-16: "Yes, 1280×720"; 960 x 540 from REV-TOUR2 delta 10). */
    public static final double WIDE = 1280, HIGH = 720;

    /** What the window's screen and frame give it: the screen's visual bounds (logical px) and its own scale, the window's output scale, and the frame round the scene (logical px). */
    public record Room(Rectangle2D visual, double screenX, double screenY, double scaleX, double scaleY, double frameW, double frameH) {
        /** A room whose screen is at the window's own scale. */
        public Room(Rectangle2D visual, double scaleX, double scaleY, double frameW, double frameH) {
            this(visual, scaleX, scaleY, scaleX, scaleY, frameW, frameH);
        }
    }

    /**
     * The stage's least in a room: the scene WIDE x HIGH with the frame round it, or what the screen's visual bounds hold (cap)
     * where that is smaller; {wide, high} in logical px, then {wide, high} in physical px as JavaFX sends them to the native
     * window: Stage rounds the logical px up, WindowStage the scaled ones.
     */
    public static double[] least(Room r) {
        double w = Math.min(WIDE + r.frameW(), cap(r.visual().getWidth(), r.screenX(), r.scaleX())), h = Math.min(HIGH + r.frameH(), cap(r.visual().getHeight(), r.screenY(), r.scaleY()));
        return new double[] {w, h, Math.ceil(Math.ceil(w) * r.scaleX()), Math.ceil(Math.ceil(h) * r.scaleY())};
    }

    /**
     * The most of a screen's visual length a least may take: whole logical px at the window's scale whose physical px stay inside
     * the work area. JavaFX gives the length in whole logical px at the screen's own scale, rounded up or to the nearest (an 820 px
     * work height at 150% is 547, which is 821 px again), so the work area is taken as the fewest physical px that length can
     * stand for. The two scales differ while a window is dragged onto another screen: Windows JavaFX rescales it only once more
     * than 60% of it is there (REV-TOUR2 delta 13).
     */
    public static double cap(double visual, double screen, double scale) {
        double physical = Math.floor((visual - 1) * screen) + 1;
        return Math.floor(physical / scale + 1e-9);
    }

    /** Which of these screens' bounds holds the most of a window at x, y, w wide and h high: its index, or -1 where none holds any of it. */
    public static int holding(List<Rectangle2D> screens, double x, double y, double w, double h) {
        int at = -1;
        double most = 0;
        for (int i = 0; i < screens.size(); i++) {
            Rectangle2D b = screens.get(i);
            double across = Math.min(b.getMaxX(), x + w) - Math.max(b.getMinX(), x), down = Math.min(b.getMaxY(), y + h) - Math.max(b.getMinY(), y);
            if (across > 0 && down > 0 && across * down > most) {
                most = across * down;
                at = i;
            }
        }
        return at;
    }

    /** The room of the screen the stage is on (the one holding the most of it, else the primary), at that screen's scale and the stage's own, with its frame. */
    public static Room roomOf(Stage s) {
        List<Screen> screens = Screen.getScreens();
        int at = holding(screens.stream().map(Screen::getBounds).toList(), s.getX(), s.getY(), s.getWidth(), s.getHeight());
        Screen on = at < 0 ? Screen.getPrimary() : screens.get(at);
        double[] frame = frameOf(s);
        return new Room(on.getVisualBounds(), on.getOutputScaleX(), on.getOutputScaleY(), s.getOutputScaleX(), s.getOutputScaleY(), frame[0], frame[1]);
    }

    /**
     * The frame round a shown stage's scene {wide, high}, from where the scene lies in the window: its left edge twice across
     * (the side borders), its top and that edge down (the title bar and the borders). The offset holds while the window is
     * resized; the stage's size less the scene's does not, the stage's changing at once and the scene's after the native window.
     */
    public static double[] frameOf(Stage s) {
        Scene scene = s.getScene();
        if (scene == null || !s.isShowing()) return new double[2];
        double x = Math.max(0, scene.getX()), y = Math.max(0, scene.getY());
        return new double[] {2 * x, y + x};
    }

    private final Stage stage;
    private final Function<Stage, Room> rooms;
    private final InvalidationListener look = o -> apply();
    private Room applied;
    private boolean applying, again;

    /** The least kept on this stage from now on, from the screen it is on. */
    public static LeastWindow keep(Stage stage) {
        return new LeastWindow(stage, LeastWindow::roomOf);
    }

    /** The least kept on this stage from the room this gives (a bench's own rooms; the game's is roomOf). */
    LeastWindow(Stage stage, Function<Stage, Room> rooms) {
        this.stage = stage;
        this.rooms = rooms;
        stage.xProperty().addListener(look);
        stage.yProperty().addListener(look);
        stage.widthProperty().addListener(look);
        stage.heightProperty().addListener(look);
        stage.outputScaleXProperty().addListener(look);
        stage.outputScaleYProperty().addListener(look);
        stage.sceneProperty().addListener((o, was, now) -> {
            if (was != null) {
                was.xProperty().removeListener(look);
                was.yProperty().removeListener(look);
            }
            hook(now);
            apply();
        });
        hook(stage.getScene());
        // A screen's bounds or scale changed in the display's settings: the list is set again. Weak, so the screens keep no stage.
        Screen.getScreens().addListener(new WeakInvalidationListener(look));
        apply();
    }

    private void hook(Scene scene) {
        if (scene == null) return;
        scene.xProperty().addListener(look);
        scene.yProperty().addListener(look);
    }

    /**
     * The least set again where the window's room has changed. A change the setting makes itself (the window grown to its least)
     * is read once after it, never inside it.
     */
    void apply() {
        if (applying) {
            again = true;
            return;
        }
        applying = true;
        try {
            for (int pass = 0; pass < 2; pass++) {
                again = false;
                write();
                if (!again) break;
            }
        } finally {
            applying = false;
        }
    }

    /**
     * The least for the room as it stands. On a change of scale it is sent to the native window again even where it is the same
     * in logical px: JavaFX sends a least only when its value changes, in the scale of that moment.
     */
    private void write() {
        Room r = rooms.apply(stage);
        if (r.equals(applied)) return;
        boolean rescaled = applied != null && (applied.scaleX() != r.scaleX() || applied.scaleY() != r.scaleY());
        applied = r;
        double[] l = least(r);
        if (rescaled && stage.getMinWidth() == l[0] && stage.getMinHeight() == l[1]) stage.setMinWidth(0);
        stage.setMinWidth(l[0]);
        stage.setMinHeight(l[1]);
    }
}
