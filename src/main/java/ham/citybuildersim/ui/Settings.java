package ham.citybuildersim.ui;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.Tooltip;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

/**
 * A setting drawn as a setting (batch UX11): a choice of a few as rows with a ring, the one chosen filled, and what
 * each does under its name; and a short choice as one switch of joined cells.
 *
 * <p>WHY. Finances drew every setting as the page's own tabs, underlined words in a strip: the rollover's three modes,
 * the highest yield it will take, what happens when the bank fails, the search's filters. A tab says "another page is
 * behind this", and a press on one of these changed what the treasury does next month. A tab is
 * {@link Pieces#chipStrip} or {@link PanelPieces#tabs}; a setting is one of these two.
 */
final class Settings {

    /** The ring's side, and the dot's in the chosen one. */
    private static final double RING = 14, DOT = 6;

    /** The words' room at an option's sides. */
    private static final double SIDE = 6;

    /** The key in an option's properties for its name, for a bench to find it by. */
    static final String NAME = "setting.option";

    private Settings() { }

    /**
     * A choice as rows: the title with its (i), and a row an option - its ring, its name, its line - with its whole words
     * on hover. A pick runs `pick` with the option's name.
     */
    static VBox rows(String title, String info, String[] names, String current, String[] lines, String[] tips, Consumer<String> pick) {
        VBox box = Kept.column(2);
        if (title != null) box.getChildren().add(Kept.scope("caption", () -> FinancesScreen.caption(title, info)));
        for (int i = 0; i < names.length; i++) {
            String line = lines != null && i < lines.length ? lines[i] : null, tip = tips != null && i < tips.length ? tips[i] : null;
            String name = names[i];
            box.getChildren().add(Kept.scope("option:" + name, () -> row(name, line, tip, name.equals(current), pick)));
        }
        box.setFillWidth(true);
        return box;
    }

    private static HBox row(String name, String line, String tip, boolean on, Consumer<String> pick) {
        Region ring = Kept.region();
        square(ring, RING);
        ring.setStyle("-fx-background-radius: " + RING + "; -fx-border-radius: " + RING + "; -fx-border-width: 1.5; -fx-border-color: "
                + (on ? Palette.ACCENT : Palette.TEXT_MUTED) + "; -fx-background-color: transparent;");
        Region dot = Kept.region();
        square(dot, DOT);
        dot.setStyle("-fx-background-radius: " + DOT + "; -fx-background-color: " + (on ? Palette.ACCENT : "transparent") + ";");
        StackPane mark = Kept.of(StackPane.class, StackPane::new);
        Kept.set(mark.getChildren(), List.of(ring, dot));
        mark.setMinWidth(RING);
        Label n = Kept.label(name);
        n.setStyle(Palette.strong(Palette.SIZE_BODY, on ? Palette.TEXT_HEAD : Palette.TEXT_BODY));
        n.setMinWidth(0);
        VBox said = Kept.column(1, n);
        if (line != null) {
            said.getChildren().add(Kept.scope("line", () -> {
                Label l = Kept.label(line);
                l.setStyle(Palette.words(Palette.SIZE_LABEL, on ? Palette.TEXT_LABEL : Palette.TEXT_MUTED));
                l.setWrapText(true);
                l.setMinWidth(0);
                l.setMinHeight(Region.USE_PREF_SIZE);
                return l;
            }));
        }
        said.setMinWidth(0);
        said.setFillWidth(true);
        HBox.setHgrow(said, Priority.ALWAYS);
        // A row of the box's own and not a button: a button asks its graphic's height at no width, and a line of two was cut to one.
        HBox option = Kept.row(9, mark, said);
        option.setAlignment(Pos.TOP_LEFT);
        option.setMaxWidth(Double.MAX_VALUE);
        option.setMinWidth(0);
        option.getProperties().put(NAME, name);
        String rest = "-fx-padding: 5 " + SIDE + " 5 " + SIDE + "; -fx-background-radius: 6; -fx-cursor: hand; -fx-background-color: ";
        String lies = on ? Palette.PINNED : "transparent";
        option.setStyle(rest + (option.isHover() ? Palette.CONTROL : lies) + ";");
        Kept.give(option.onMouseEnteredProperty(), e -> option.setStyle(rest + Palette.CONTROL + ";"));
        Kept.give(option.onMouseExitedProperty(), e -> option.setStyle(rest + lies + ";"));
        Kept.give(option.onMouseClickedProperty(), e -> pick.accept(name));
        Pieces.keyed(option, () -> pick.accept(name));
        if (tip != null) {
            Tooltip t = Kept.tip(option, tip, 250);
            t.setWrapText(true);
            t.setMaxWidth(Pieces.POPOVER_WIDTH);
        }
        return option;
    }

    private static void square(Region r, double side) {
        // Set when unchanged too, through the properties, which then changes nothing, so that a kept node's draw still owns its sizes
        // (Kept.loosen(), KMW1); a setter asks a layout at every call until its property is made (REV-KMW1).
        r.minWidthProperty().set(side);
        r.minHeightProperty().set(side);
        Pieces.prefSize(r, side, side);
        r.maxWidthProperty().set(side);
        r.maxHeightProperty().set(side);
    }

    /** A short choice as one switch: its options side by side on one ground, the chosen one raised on it. */
    static HBox cells(String[] names, String current, Consumer<String> pick) {
        HBox strip = Kept.row(2);
        Kept.set(strip.getChildren(), options(names, current, pick));
        strip.setAlignment(Pos.CENTER_LEFT);
        strip.setMaxWidth(Region.USE_PREF_SIZE);
        strip.setStyle(GROUND);
        return strip;
    }

    /** ...of more options than a row of the panel holds: they run on to the next row. */
    static FlowPane flowing(String[] names, String current, double wide, Consumer<String> pick) {
        FlowPane strip = Kept.flow(2, 2);
        Kept.set(strip.getChildren(), options(names, current, pick));
        strip.setAlignment(Pos.CENTER_LEFT);
        strip.setPrefWrapLength(wide);
        strip.setMaxWidth(wide);
        strip.setStyle(GROUND);
        return strip;
    }

    /** The ground a switch's options lie on. */
    private static final String GROUND = "-fx-padding: 2; -fx-background-color: " + Palette.PANEL + "; -fx-background-radius: 7; -fx-border-radius: 7; -fx-border-color: "
            + Palette.EDGE + ";";

    private static List<Node> options(String[] names, String current, Consumer<String> pick) {
        List<Node> kids = new ArrayList<>();
        for (String name : names) {
            kids.add(Kept.scope(name, () -> {
                boolean on = name.equals(current);
                Button b = Kept.of(Button.class, Button::new);
                b.setText(name);
                b.setMinWidth(Region.USE_PREF_SIZE);
                b.getProperties().put(NAME, name);
                String rest = Palette.words(Palette.SIZE_LABEL, on ? Palette.TEXT_HEAD : Palette.TEXT_LABEL)
                        + " -fx-padding: 3 10 3 10; -fx-background-radius: 5; -fx-border-color: transparent; -fx-background-insets: 0; -fx-cursor: hand; -fx-background-color: ";
                String lies = on ? Palette.CONTROL_EDGE : "transparent";
                b.setStyle(rest + (b.isHover() && !on ? Palette.CONTROL : lies) + ";");
                Kept.give(b.onMouseEnteredProperty(), e -> b.setStyle(rest + (on ? lies : Palette.CONTROL) + ";"));
                Kept.give(b.onMouseExitedProperty(), e -> b.setStyle(rest + lies + ";"));
                // A pick goes whatever the money did; a sum it converts is stamped with its press (Kept, THE PRESS).
                Kept.armed(b);
                Kept.give(b.onActionProperty(), e -> Kept.letGo(b, () -> pick.accept(name)));
                return b;
            }));
        }
        return kids;
    }
}
