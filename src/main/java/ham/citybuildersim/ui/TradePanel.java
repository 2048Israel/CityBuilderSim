package ham.citybuildersim.ui;

import javafx.geometry.Pos;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

/**
 * Trade &amp; the world in the panel (UX12): its four pages (UX22; six until then) in the panel's 560 px. Nothing stays at the top: each page
 * opens with its own verdict and four figures, and the Overview's four doors take the place of the tab strip (the path line over the panel
 * is the way back); under them is TradeScreen's own page ({@link TradeScreen#sections}), drawn narrow. The long tables - the goods, the
 * partners, a nation's, the month's statement - are the wide page's, one door away.
 *
 * <p>WHY. The tab was one of the wide pages over the map (Frame), and Jerus asked for the window's other pages in the panel, with
 * the map beside them (UX1's mockup 5). Nothing here reads the model: a page's figures are the cells TradeScreen draws.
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
        trade.ui.setPage(Kept.scope("panel", () -> PanelPieces.page(body)));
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
