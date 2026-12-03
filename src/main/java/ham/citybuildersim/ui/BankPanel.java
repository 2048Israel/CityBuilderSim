package ham.citybuildersim.ui;

import ham.citybuildersim.Bank;
import java.util.ArrayList;
import java.util.List;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

/**
 * The Bank tab in the panel (UX12): the switch of its three places (UX22), the commercial bank's Overview and the six pages behind it, the
 * central bank's and the bond market's, each in the panel's 560 px. What stays at the top is the switch, the page's figures in one strip of cells, its chips and, on a
 * page with two views or three books, its tabs; under them is BankScreen's own page ({@link BankScreen#sections}), drawn narrow.
 *
 * <p>WHY. The tab was one of the wide pages over the map (Frame), and Jerus asked for the window's other pages in the panel, with
 * the map beside them (UX1's mockup 5). Nothing here reads the model: a figure is the cell the wide page's strip shows.
 */
final class BankPanel {

    private final BankScreen bank;

    BankPanel(BankScreen bank) { this.bank = bank; }

    /** The page open, put in the window through setPage(). */
    void draw(boolean fresh) {
        VBox column = Kept.scope("page", () -> {
            VBox c = PanelPieces.column();
            StatementView.in(StatementView.PANEL_TABLE, () -> bank.sections(c, fresh));
            c.getChildren().add(Kept.scope("doors", this::doors));
            return c;
        });
        ScrollPane body = PanelPieces.body(bank.ui, column);
        bank.body = body;
        VBox head = Kept.scope("head", this::head);
        bank.ui.setPage(Kept.scope("panel", () -> PanelPieces.page(head, body)));
    }

    /** The chips as the panel's one row says them, in CHIPS' order: "Capital & owners" is its first word. */
    private static final String[] SAYS = BankScreen.CHIPS.clone();
    static {
        for (int i = 0; i < SAYS.length; i++) if ("Capital & owners".equals(SAYS[i])) SAYS[i] = "Capital";
    }

    /** What stays: the switch of the three places, then the figures, the chips, the tabs. */
    private VBox head() {
        Node places = Kept.scope("places", bank::placeSwitch);
        // Each place's figures and strip are scopes of its own (keyed by the place), so a row one place made is never handed to another's builder.
        if (BankScreen.BONDS.equals(bank.side)) {
            return PanelPieces.head(places, Kept.scope("bonds-figures", () -> PanelPieces.figures(bank.bondFigures())));
        }
        if (BankScreen.CENTRAL.equals(bank.side)) {
            return PanelPieces.head(places, Kept.scope("central-figures", () -> PanelPieces.figures(CentralBankScreen.capitals(bank.central.figures()))),
                    Kept.scope("central-strip", bank.central::strip), bank.central.bookTabs());
        }
        // The Overview's four figures are the page's own, under its verdict (UX22), and Lending has four of its own: each a scope keyed by what it draws.
        Node figures = bank.bankArea == null ? null
                : bank.lendingOpen() ? Kept.scope("lending-figures", () -> PanelPieces.figures(bank.lendingFigures()))
                : Kept.scope("figures", () -> PanelPieces.figures(figures()));
        return PanelPieces.head(places, figures,
                Kept.scope("strip", () -> Pieces.chipStripSaying(BankScreen.CHIPS, SAYS, null,
                        bank.bankArea == null ? BankScreen.OVERVIEW : bank.bankPage, Palette.SIZE_LABEL, bank::pick)),
                bank.switched() ? Kept.scope("views", () -> PanelPieces.tabs(new String[] {StatementView.SUMMARY, StatementView.STATEMENT},
                        bank.ui.sectorScreen.statementView ? StatementView.STATEMENT : StatementView.SUMMARY,
                        name -> bank.pickView(StatementView.STATEMENT.equals(name)))) : null);
    }

    /** The commercial bank's four, the wide strip's own cells, each a door; the stance is said under the ratio it is read from. */
    List<PanelPieces.Figure> figures() {
        Bank b = bank.ui.game.getBank();
        List<BankScreen.Cell> cells = bank.stripCells();
        Runnable[] go = bank.stripDoors();
        List<PanelPieces.Figure> out = new ArrayList<>();
        for (int i = 0; i < cells.size(); i++) {
            BankScreen.Cell c = cells.get(i);
            PanelPieces.Figure f = PanelPieces.Figure.of(c.label(), c.value(), c.tone(), c.brief()).to(c.note() + "\n" + c.where(), go[i]);
            out.add(i == 1 ? f.moved(bank.stanceNow(b).toLowerCase()) : f);
        }
        return out;
    }

    /** The page's (i) and the doors its wide head has, at its foot. */
    private HBox doors() {
        boolean centralBank = BankScreen.CENTRAL.equals(bank.side), bonds = BankScreen.BONDS.equals(bank.side);
        Region gap = Kept.region();
        HBox.setHgrow(gap, Priority.ALWAYS);
        HBox row = Kept.row(Palette.GAP_LOOSE, Kept.scope("info", () -> Pieces.infoButton(bank.pageSaid(), true)));
        // The bond market has no door of the two banks': the policy rate is the central bank's, the rescue the commercial bank's.
        if (!bonds) row.getChildren().addAll(gap, Kept.scope("rate", bank.central::dialsDoor));
        if (!bonds && !centralBank) row.getChildren().add(Kept.scope("fails", bank::failsDoor));
        row.setAlignment(Pos.CENTER_LEFT);
        return row;
    }
}
