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
 * player does not see.
 */
public final class LeastWindow {

    /** The least the scene is let be, in logical px: a 1080p screen at 200% scaling (REV-TOUR2 delta 10, as revised). */
    public static final double WIDE = 960, HIGH = 540;

    /** What the window's screen and frame give it: the screen's visual bounds (logical px), the window's output scale, and the frame round the scene (logical px). */
    public record Room(Rectangle2D visual, double scaleX, double scaleY, double frameW, double frameH) {}

    /**
     * The stage's least in a room: the scene WIDE x HIGH with the frame round it, or the screen's visual bounds where they are
     * smaller; {wide, high} in logical px, then {wide, high} in physical px, as JavaFX sends them to the native window.
     */
    public static double[] least(Room r) {
        double w = Math.min(WIDE + r.frameW(), r.visual().getWidth()), h = Math.min(HIGH + r.frameH(), r.visual().getHeight());
        return new double[] {w, h, Math.ceil(w * r.scaleX()), Math.ceil(h * r.scaleY())};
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

    /** The room of the screen the stage is on (the one holding the most of it, else the primary), at the stage's own output scale, with the frame its scene leaves. */
    public static Room roomOf(Stage s) {
        List<Screen> screens = Screen.getScreens();
        int at = holding(screens.stream().map(Screen::getBounds).toList(), s.getX(), s.getY(), s.getWidth(), s.getHeight());
        Screen on = at < 0 ? Screen.getPrimary() : screens.get(at);
        Scene scene = s.getScene();
        boolean framed = scene != null && s.getWidth() > 0 && scene.getWidth() > 0;
        return new Room(on.getVisualBounds(), s.getOutputScaleX(), s.getOutputScaleY(),
                framed ? Math.max(0, s.getWidth() - scene.getWidth()) : 0, framed ? Math.max(0, s.getHeight() - scene.getHeight()) : 0);
    }

    private final Stage stage;
    private final Function<Stage, Room> rooms;
    private final InvalidationListener look = o -> apply();
    private Room applied;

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
                was.widthProperty().removeListener(look);
                was.heightProperty().removeListener(look);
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
        scene.widthProperty().addListener(look);
        scene.heightProperty().addListener(look);
    }

    /**
     * The least set again where the window's room has changed. On a change of scale it is sent to the native window again even
     * where it is the same in logical px: JavaFX sends a least only when its value changes, in the scale of that moment.
     */
    void apply() {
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
