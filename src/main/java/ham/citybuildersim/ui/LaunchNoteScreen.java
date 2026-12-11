package ham.citybuildersim.ui;

import ham.citybuildersim.LaunchNote;

import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

/**
 * The launch note (LN1): the first screen of a player's window while LaunchNote.SHOWN, over the title's
 * backdrop, with OK to the main menu and Send feedback to the box. Its words are LaunchNote's.
 *
 * WHY A SCREEN AND NOT A DIALOG. A modal that waited at launch would hold every bench that starts the
 * window; a game menu (UserInterface.GAME_MENUS) holds nothing: the window is up and drawn, the note is
 * only what it shows first, and Esc goes to the menu as from any game menu. It is drawn only for the
 * window JavaFX makes at a player's launch (UserInterface.opening()), never for a bench's.
 */
final class LaunchNoteScreen {

    /** This screen's name for clearMenu(), isGameMenu() and coldMenu(). */
    static final String SCREEN = "showLaunchNote";

    /** How wide the note's words run, so a line reads in one look at 1536 wide and at 1920. */
    static final double WORDS = 520;

    private final UserInterface ui;

    LaunchNoteScreen(UserInterface ui) {
        this.ui = ui;
    }

    /** The note drawn: its heading, its paragraphs, then Send feedback and OK, OK the one Enter presses. */
    void show() {
        ui.clearMenu(SCREEN, this::show);
        VBox page = ui.menuPage();

        Label title = new Label(LaunchNote.title());
        title.setWrapText(true);
        title.setMaxWidth(WORDS);
        title.setStyle(Palette.strong(Palette.SIZE_TITLE, Palette.TEXT_HEAD) + " -fx-padding: 0 0 6 0;");

        VBox words = new VBox(10);
        for (String p : LaunchNote.paragraphs()) {
            Label line = new Label(p);
            line.setWrapText(true);
            line.setMaxWidth(WORDS);
            line.setMinHeight(Region.USE_PREF_SIZE);
            line.setStyle("-fx-font-size: 15px; -fx-text-fill: " + Palette.TEXT_LABEL + ";");
            words.getChildren().add(line);
        }

        Button feedback = FeedbackScreen.quietButton("Send feedback");
        feedback.setOnAction(e -> ui.feedbackScreen.show());
        Button ok = FeedbackScreen.loudButton("OK");
        ok.setDefaultButton(true);
        ok.setOnAction(e -> ui.showMainMenu());
        HBox buttons = new HBox(10, feedback, ok);
        buttons.setAlignment(Pos.CENTER_RIGHT);
        buttons.setMaxWidth(WORDS);
        VBox.setMargin(buttons, new javafx.geometry.Insets(12, 0, 0, 0));

        page.getChildren().addAll(title, words, buttons);
        ok.requestFocus();
    }
}
