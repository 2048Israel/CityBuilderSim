package ham.citybuildersim.ui;

import ham.citybuildersim.CityNeeds;
import java.util.ArrayList;
import java.util.List;
import java.util.function.Consumer;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

/**
 * Finances in the panel (batch UX11): the page's figures in a row and its tabs, which stay, and under them the page in
 * one column, a card's width. The pages are {@link FinancesScreen}'s own, which lay themselves in one column here and
 * in two on the wide sheet; this is the frame round them, and the hub's four doors.
 *
 * <p>WHY. Finances opened over the whole map at any size of the window. Its hub put the way on at the foot: the six
 * cards were under the ladder and the two settings, cut off at 1600 by 1000 until the page was scrolled, so the first
 * thing a player came for was the last thing on the page.
 */
final class FinancesPanel {

    /** How many of the hub's four doors (UX22; seven until then) stand in a row of the panel: all of them. */
    static final int DOORS_ACROSS = 4;

    private final FinancesScreen fin;

    FinancesPanel(FinancesScreen fin) {
        this.fin = fin;
    }

    /** The page on show: its figures and its tabs, which stay, and the page under them in its scroller. */
    void draw(String[] pages, String current, List<CityNeeds.Need> all, Consumer<VBox> drawn) {
        List<List<FinanceFigures.Fig>> figures = new ArrayList<>(1);
        // UX22: a page docks cards beside the panel only through its own draw (the hub's standing orders); every other page has none.
        if (fin.ui.frame != null) fin.ui.frame.dock.hide();
        VBox column = Kept.scope("page", () -> {
            VBox c = PanelPieces.column();
            drawn.accept(c);
            // The bands stand first and are asked last, as the wide sheet's are: a page's quote reprices the market, and "pinned" is read off that price.
            // FPA1: the head's figures are asked before them too, as the wide sheet asks its own: the empty book's page asks no quote, its head's
            // does, and bands asked before it read the month's last price, one draw late ("pinned", "overdrawn").
            figures.add(fin.figures(all));
            c.getChildren().addAll(0, fin.alertBands());
            c.getChildren().add(Kept.scope("foot", this::foot));
            return c;
        });
        ScrollPane body = PanelPieces.body(fin.ui, column);
        fin.body = body;
        VBox head = Kept.scope("head", () -> PanelPieces.head(
                Kept.scope("figures", () -> PanelPieces.figures(cells(figures.get(0)))),
                pages.length > 1 ? Kept.scope("tabs", () -> PanelPieces.tabs(pages, current, name -> fin.open(fin.financeArea, name, null))) : null));
        fin.ui.setPage(Kept.scope("panel", () -> PanelPieces.page(head, body)));
    }

    /** The page's figures as the panel's cells, a click on one opening the page it names. */
    List<PanelPieces.Figure> cells(List<FinanceFigures.Fig> figs) {
        List<PanelPieces.Figure> out = new ArrayList<>();
        for (FinanceFigures.Fig f : figs) {
            PanelPieces.Figure cell = PanelPieces.Figure.of(f.label(), f.value(), f.tone(), f.note());
            Runnable go = fin.doorOf(f);
            out.add(go != null || f.panelTip() != null ? cell.to(f.panelTip(), go) : cell);
        }
        return out;
    }

    /** What the page is, behind its (i), and the debt and the rate over the years. */
    private HBox foot() {
        Region push = Kept.region();
        HBox.setHgrow(push, Priority.ALWAYS);
        Label what = Kept.label(fin.financeArea == null ? "About Finances" : "About this page");
        what.setStyle(Palette.words(Palette.SIZE_LABEL, Palette.TEXT_MUTED));
        HBox row = Kept.row(6, what, Pieces.infoButton(fin.pageInfo(), false), push, Pieces.door("Over the years", Palette.ACCENT, fin::overTheYears));
        row.setAlignment(Pos.CENTER_LEFT);
        return row;
    }

    /* ----- the hub's doors ----- */

    /**
     * The four, under "what you can do" on the hub (UX22; seven tiles until then): a tile each, its figure and its line, in one row of the
     * panel and of the wide sheet. `words` are FinancesScreen.areaWords(): each tile says the figures it is given and computes none.
     */
    GridPane doors(List<FinancesScreen.AreaCard> words) {
        GridPane grid = Pieces.equalColumns(DOORS_ACROSS, 8);
        for (int i = 0; i < words.size(); i++) {
            FinancesScreen.AreaCard w = words.get(i);
            FinancesScreen.Door d = FinancesScreen.DOORS.get(i);
            VBox tile = Kept.scope(d.name(), () -> tile(d, w));
            GridPane.setFillHeight(tile, true);
            grid.add(tile, i % DOORS_ACROSS, i / DOORS_ACROSS);
        }
        return grid;
    }

    private VBox tile(FinancesScreen.Door d, FinancesScreen.AreaCard w) {
        Label name = Kept.label(d.name());
        name.setStyle(Palette.strong(Palette.SIZE_BODY, Palette.TEXT_HEAD));
        name.setWrapText(true);
        name.setMinWidth(0);
        HBox top = Kept.row(6, Pieces.icon(d.icon(), d.tint(), 13), name);
        top.setAlignment(Pos.TOP_LEFT);
        Label figure = Kept.label(w.figure());
        figure.setStyle(Palette.figure(Palette.SIZE_SECTION, w.figureTone()));
        VBox tile = Kept.column(2, top, figure, PanelPieces.note(w.line(), w.lineTone()));
        if (w.chip() != null) tile.getChildren().add(Kept.scope("chip", () -> PanelPieces.note(w.chip(), Palette.WARN)));
        tile.setMinWidth(0);
        tile.setMaxWidth(Double.MAX_VALUE);
        tile.setMaxHeight(Double.MAX_VALUE);
        fin.doorLook(tile, d);
        return tile;
    }

}
