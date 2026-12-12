package ham.citybuildersim.ui;

import ham.citybuildersim.DemoCap;

import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.function.BiConsumer;

/**
 * The demo's closing screen (CAP1): what the demo build shows when its clock reaches January 1950, and
 * again at each press of play there. The city's fifty years, the save carrying over to the full game,
 * and the store page; then back to the city, every screen and the history open, the months stopped.
 * Every word is DemoCap's; this draws them.
 *
 * WHY. Jerus, 2026-12-11: the free demo stops at 1950 once Early Access is out. A clock that stops with
 * one line under it would read as a bug; this says why, and where the city goes on.
 *
 * A GAME MENU (UserInterface.GAME_MENUS): drawn in the middle column over a city, the clock idle while it
 * is up, Esc to the main menu as every other. "Read the city" goes back to the screen it covered.
 */
final class DemoEndScreen {

    /** This screen's name for clearMenu(), isGameMenu() and coldMenu(). */
    static final String SCREEN = "showDemoEnd";

    /** How wide the words run, LaunchNoteScreen's measure: a line in one look at 1536 wide and at 1920. */
    static final double WORDS = LaunchNoteScreen.WORDS;

    /** Every address the store button was asked to open this run, the player's or not: DemoCapCheck reads it. */
    static final List<String> opened = new CopyOnWriteArrayList<>();

    /**
     * The one door to the player's browser, HostServices.showDocument: open() goes through it and nothing
     * else does. DemoCapCheck swaps in its own and counts what reaches it (REV-CAP1), so a check proves
     * no address gets this far outside a player's game, and no check reaches a real browser.
     */
    static volatile BiConsumer<UserInterface, String> browser = (ui, address) -> ui.getHostServices().showDocument(address);

    private final UserInterface ui;

    DemoEndScreen(UserInterface ui) {
        this.ui = ui;
    }

    /** The closing screen drawn: heading, the city's fifty years, the table, the store's line, then Save, the store and back to the city. */
    void show() {
        ui.clearMenu(SCREEN, this::show);
        VBox page = ui.menuPage();
        int month = ui.game.getMonth();

        Label title = Kept.label(DemoCap.title());
        title.setWrapText(true);
        title.setMaxWidth(WORDS);
        title.setStyle(Palette.strong(Palette.SIZE_TITLE, Palette.TEXT_HEAD) + " -fx-padding: 0 0 6 0;");

        VBox words = Kept.column(10);
        for (String p : DemoCap.paragraphs(ui.game.getCityName(), month)) words.getChildren().add(paragraph(p));

        page.getChildren().addAll(title, words, table(month));

        Label store = paragraph(DemoCap.storeLine());
        store.setStyle("-fx-font-size: 13px; -fx-text-fill: " + Palette.TEXT_MUTED + ";");

        Button save = FeedbackScreen.quietButton("Save this city");
        Kept.give(save.onActionProperty(), e -> ui.showSavingMenu());
        Button shop = FeedbackScreen.quietButton("Open the store page");
        Kept.give(shop.onActionProperty(), e -> open(ui, DemoCap.STORE_ADDRESS));
        Button back = FeedbackScreen.loudButton("Read the city");
        back.setDefaultButton(true);
        Kept.give(back.onActionProperty(), e -> ui.backToTheCity());
        HBox buttons = Kept.row(10, save, shop, back);
        buttons.setAlignment(Pos.CENTER_RIGHT);
        buttons.setMaxWidth(WORDS);
        VBox.setMargin(buttons, new javafx.geometry.Insets(12, 0, 0, 0));

        page.getChildren().addAll(store, buttons);
        back.requestFocus();
    }

    /** The city's fifty years: a row a figure, its founding's and its now (DemoCap.fiftyYears). */
    private GridPane table(int month) {
        GridPane g = Kept.grid();
        g.setHgap(28);
        g.setVgap(4);
        g.setMaxWidth(WORDS);
        VBox.setMargin(g, new javafx.geometry.Insets(6, 0, 0, 0));
        List<String> heads = DemoCap.columns(month);
        g.add(cell("", true, false), 0, 0);
        g.add(cell(heads.get(0), true, true), 1, 0);
        g.add(cell(heads.get(1), true, true), 2, 0);
        int r = 1;
        for (DemoCap.Row row : DemoCap.fiftyYears(ui.game.getHistorySave())) {
            g.add(cell(row.what(), false, false), 0, r);
            g.add(cell(figure(row, row.then()), false, true), 1, r);
            g.add(cell(figure(row, row.now()), false, true), 2, r);
            r++;
        }
        return g;
    }

    private static String figure(DemoCap.Row row, double v) {
        return row.money() ? Money.money(v) : Money.people(v);
    }

    private static Label cell(String text, boolean head, boolean right) {
        Label l = Kept.label(text);
        l.setMinWidth(Region.USE_PREF_SIZE);
        if (right) l.setMaxWidth(Double.MAX_VALUE);
        l.setAlignment(right ? Pos.CENTER_RIGHT : Pos.CENTER_LEFT);
        l.setStyle(head ? "-fx-font-size: 12px; -fx-font-weight: bold; -fx-text-fill: " + Palette.TEXT_MUTED + ";"
                : "-fx-font-size: 14px; -fx-text-fill: " + Palette.TEXT_LABEL + ";");
        return l;
    }

    private static Label paragraph(String p) {
        Label line = Kept.label(p);
        line.setWrapText(true);
        line.setMaxWidth(WORDS);
        line.setMinHeight(Region.USE_PREF_SIZE);
        line.setStyle("-fx-font-size: 15px; -fx-text-fill: " + Palette.TEXT_LABEL + ";");
        return line;
    }

    /**
     * The store page asked for: noted, and handed to the browser only in a player's game
     * (DemoCap.isPlayersGame, CityBuilderSim.main's alone), so no harness or bench opens a browser.
     */
    static void open(UserInterface ui, String address) {
        opened.add(address);
        if (!DemoCap.isPlayersGame()) return;
        try {
            browser.accept(ui, address);
        } catch (RuntimeException e) {
            ham.citybuildersim.GameLog.failure("Could not open the store page " + address, e);
        }
    }
}
