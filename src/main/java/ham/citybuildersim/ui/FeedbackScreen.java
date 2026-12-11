package ham.citybuildersim.ui;

import ham.citybuildersim.Feedback;
import ham.citybuildersim.LaunchNote;

import javafx.application.Platform;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.control.TextFormatter;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

/**
 * Send feedback's box (LN1): what the player writes, a contact if they want a reply, and Send, which posts
 * it through Feedback.sendLater and says what came of it. A game menu like Settings: over the backdrop
 * with no city open, in the middle column in one; reached from the launch note and from the main menu.
 *
 * WHY THE WORDS ARE KEPT HERE. A send that fails keeps them, so they can be sent again or copied (the
 * brief); and Esc opens the main menu from anywhere, typing or not, so the box keeps what was typed
 * until it is sent rather than lose a paragraph to one key. Nothing is written to disk: the input log
 * of a recorded city keeps no key pressed while the box is on show (InputRecorder, REV-LN1).
 *
 * WHILE IT SENDS the words and the contact cannot be changed, and a stored answer clears only what still
 * holds what was sent (REV-LN1: words typed after Send were cleared with the sent ones).
 */
final class FeedbackScreen {

    /** This screen's name for clearMenu(), isGameMenu() and coldMenu(). */
    static final String SCREEN = "showFeedbackMenu";

    /** How many lines of the text box show before it scrolls. */
    static final int ROWS = 9;

    private final UserInterface ui;

    /* What the player has typed and what the last send said: kept across draws, cleared by a send that is stored. */
    private String draft = "", contact = "", said = null;
    private boolean sending, saidSent;

    /* The nodes of the box on show, so an answer arriving later writes into them. */
    private TextArea area;
    private TextField contactField;
    private Label status, count;
    private Button send;

    FeedbackScreen(UserInterface ui) {
        this.ui = ui;
    }

    /** The box drawn: the heading, what goes, the words, the contact, Send and Back, and what the last send said. */
    void show() {
        ui.clearMenu(SCREEN, this::show);
        VBox page = ui.menuPage();

        Label title = ui.pageTitle("SEND FEEDBACK");
        Label goes = new Label(LaunchNote.whatGoes());
        goes.setWrapText(true);
        goes.setMaxWidth(LaunchNoteScreen.WORDS);
        goes.setStyle("-fx-font-size: 13px; -fx-text-fill: " + Palette.TEXT_MUTED + ";");

        area = new TextArea(draft);
        area.setTextFormatter(limit(LaunchNote.FEEDBACK_TEXT_MAX));
        area.setWrapText(true);
        area.setPrefRowCount(ROWS);
        area.setPrefWidth(LaunchNoteScreen.WORDS);
        area.setMaxWidth(LaunchNoteScreen.WORDS);
        area.setPromptText("What worked, what did not, what you wish it did.");
        count = new Label();
        count.setStyle("-fx-font-size: 12px; -fx-text-fill: " + Palette.TEXT_MUTED + ";");

        Label who = new Label(LaunchNote.contactPrompt());
        who.setStyle("-fx-font-size: 13px; -fx-text-fill: " + Palette.TEXT_LABEL + ";");
        VBox.setMargin(who, new javafx.geometry.Insets(6, 0, 0, 0));
        contactField = new TextField(contact);
        contactField.setTextFormatter(limit(LaunchNote.FEEDBACK_CONTACT_MAX));
        contactField.setPrefWidth(LaunchNoteScreen.WORDS);
        contactField.setMaxWidth(LaunchNoteScreen.WORDS);
        contactField.setPromptText("an email, or your name on Steam or itch.io");

        status = new Label();
        status.setWrapText(true);
        status.setMaxWidth(LaunchNoteScreen.WORDS);

        send = loudButton("Send");
        send.setOnAction(e -> send());
        Button back = quietButton("Back");
        back.setOnAction(e -> ui.showMainMenu());
        HBox buttons = new HBox(10, back, send);
        buttons.setAlignment(Pos.CENTER_RIGHT);
        buttons.setMaxWidth(LaunchNoteScreen.WORDS);

        area.textProperty().addListener((o, was, now) -> {
            draft = now;
            if (!sending) said = null;      // the last send's words go when the player writes again
            refresh();
        });
        contactField.textProperty().addListener((o, was, now) -> contact = now);

        // One left-aligned column: in a city the middle column centres what it holds, and the labels would stand apart from the boxes.
        VBox column = new VBox(10, goes, area, count, who, contactField, status, buttons);
        column.setAlignment(Pos.TOP_LEFT);
        column.setMaxWidth(Region.USE_PREF_SIZE);
        page.getChildren().addAll(title, column);
        refresh();
        area.requestFocus();
        area.positionCaret(draft.length());
    }

    /** Send pressed: the words posted on Feedback's own thread, the box waiting, the answer put on this thread when it comes. */
    private void send() {
        if (sending || !Feedback.sendable(draft)) return;
        String text = draft, who = contact;
        sending = true;
        said = "Sending...";
        saidSent = false;
        refresh();
        Feedback.sendLater(text, who, a -> Platform.runLater(() -> answered(a, text, who)));
    }

    /** A send's answer: stored clears what still holds what was sent, and thanks; anything else keeps the words and says why. */
    private void answered(Feedback.Answer a, String text, String who) {
        sending = false;
        if (a.sent()) {
            if (draft.equals(text)) {
                draft = "";
                if (area != null) area.setText("");
            }
            if (contact.equals(who)) {
                contact = "";
                if (contactField != null) contactField.setText("");
            }
        }
        said = a.words();                   // after the clearing, whose listener forgets the last send's words
        saidSent = a.sent();
        refresh();
    }

    /** The count, the status and Send's state, as the words and the last send leave them. */
    private void refresh() {
        if (count == null) return;
        count.setText(String.format("%,d of %,d characters", draft.length(), LaunchNote.FEEDBACK_TEXT_MAX));
        status.setText(said == null ? "" : said);
        status.setVisible(said != null);
        status.setManaged(said != null);
        status.setStyle("-fx-font-size: 14px; -fx-text-fill: " + (saidSent ? Palette.GOOD : sending ? Palette.TEXT_LABEL : Palette.BAD) + ";");
        send.setDisable(sending || !Feedback.sendable(draft));
        area.setEditable(!sending);
        contactField.setEditable(!sending);
    }

    /** A text box held to so many characters: a paste past it keeps what fits. */
    static TextFormatter<String> limit(int max) {
        return new TextFormatter<>(c -> {
            int over = c.getControlNewText().length() - max;
            if (over <= 0) return c;
            String added = c.getText();
            if (over > added.length()) return null;
            c.setText(added.substring(0, added.length() - over));
            int end = c.getRangeStart() + c.getText().length();
            c.selectRange(end, end);
            return c;
        });
    }

    /** The one button a screen of these leads with: OK, Send. */
    static Button loudButton(String words) {
        Button b = new Button(words);
        b.setStyle("-fx-font-size: 15px; -fx-font-weight: bold; -fx-text-fill: " + Palette.ON_FILL + ";"
                + " -fx-background-color: " + Palette.MONEY + "; -fx-background-radius: 8;"
                + " -fx-border-color: transparent; -fx-padding: 10 26 10 26; -fx-cursor: hand;");
        return b;
    }

    /** ...and the others: Back, Send feedback. */
    static Button quietButton(String words) {
        Button b = new Button(words);
        b.setStyle("-fx-font-size: 15px; -fx-text-fill: " + Palette.TEXT_HEAD + ";"
                + " -fx-background-color: " + Palette.RAISED + "; -fx-background-radius: 8;"
                + " -fx-border-color: " + Palette.EDGE + "; -fx-border-radius: 8;"
                + " -fx-padding: 10 20 10 20; -fx-cursor: hand;");
        return b;
    }

    /* ----- what LaunchNoteBench reads ----- */

    TextArea area() { return area; }
    TextField contactField() { return contactField; }
    Label status() { return status; }
    Button sendButton() { return send; }
    boolean sending() { return sending; }

    /** Whether a key pressed now is kept out of a recorded city's input log: while the box is on show (InputRecorder). */
    static boolean unlogged(String screen) { return SCREEN.equals(screen); }
}
