package ham.citybuildersim.ui;

import java.util.ArrayList;
import java.util.List;
import javafx.geometry.Pos;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

/**
 * Trade &amp; the world in the panel (UX12): its six pages in the panel's 560 px. What stays at the top is the tab's five figures in one
 * strip of cells, each a door, and its six chips in one row; under them is TradeScreen's own page ({@link TradeScreen#sections}), drawn
 * narrow. The long tables - the goods, the partners, a nation's - are the wide page's, one door away.
 *
 * <p>WHY. The tab was one of the wide pages over the map (Frame), and Jerus asked for the window's other pages in the panel, with
 * the map beside them (UX1's mockup 5). Nothing here reads the model: a figure is the cell the wide page's strip shows.
 */
final class TradePanel {

    private final TradeScreen trade;

    TradePanel(TradeScreen trade) { this.trade = trade; }

    /** The page open, put in the window through setPage(). */
    void draw(boolean fresh) {
        VBox column = Kept.scope("page", () -> {
            VBox c = PanelPieces.column();
            StatementView.in(StatementView.PANEL_TABLE, () -> trade.sections(c, fresh));
            c.getChildren().add(Kept.scope("doors", this::doors));
            return c;
        });
        ScrollPane body = PanelPieces.body(trade.ui, column);
        trade.body = body;
        VBox head = Kept.scope("head", () -> PanelPieces.head(Kept.scope("figures", () -> PanelPieces.figures(figures())),
                Kept.scope("strip", () -> Pieces.chipStrip(TradeScreen.PAGES, null, trade.tradePage, Palette.SIZE_LABEL, trade::open))));
        trade.ui.setPage(Kept.scope("panel", () -> PanelPieces.page(head, body)));
    }

    /** The tab's five, the wide strip's own cells with their figure and note as the panel says them; the currency's says how far it is from parity. */
    List<PanelPieces.Figure> figures() {
        List<TradeScreen.Cell> cells = trade.kpiCells();
        Runnable[] go = trade.kpiDoors();
        List<PanelPieces.Figure> out = new ArrayList<>();
        for (int i = 0; i < cells.size(); i++) {
            TradeScreen.Cell c = cells.get(i);
            out.add(PanelPieces.Figure.of(c.label(), c.figure(), c.tone(), c.brief()).to(c.value() + "\n" + c.note() + "\n" + c.where(), go[i]));
        }
        return out;
    }

    /** The page's (i) and the wide head's door to its lines over the years, at its foot. */
    private HBox doors() {
        Region gap = Kept.region();
        HBox.setHgrow(gap, Priority.ALWAYS);
        HBox row = Kept.row(Palette.GAP_LOOSE, Kept.scope("info", () -> Pieces.infoButton(TradeScreen.pageInfo(trade.tradePage), true)), gap,
                Kept.scope("years", () -> Pieces.doorPill("Over the years", Icons.REPORTS, Palette.ACCENT, trade::overTheYears)));
        row.setAlignment(Pos.CENTER_LEFT);
        return row;
    }
}
