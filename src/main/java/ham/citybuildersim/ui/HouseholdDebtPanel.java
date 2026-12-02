package ham.citybuildersim.ui;

import ham.citybuildersim.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.VBox;
import static ham.citybuildersim.ui.Money.*;
import static ham.citybuildersim.ui.Pieces.*;
import static ham.citybuildersim.ui.Statement.*;
import static ham.citybuildersim.ui.Levers.*;

/** The debt survey on Household money, after HS3's stage page (HC1/HC2). */
final class HouseholdDebtPanel {
    String tier = "All tiers", stage = "All stages";
    boolean adult, annual;

    /** Read the selected population and year from the model's own statistics. */
    DebtStatistics.Snapshot snapshot(Game game) {
        PayTier pay = null;
        for (PayTier t : PayTier.values()) if (t.getLabel().equals(tier)) pay = t;
        DebtStatistics.Stage age = null;
        for (DebtStatistics.Stage s : DebtStatistics.Stage.values()) if (stageName(s).equals(stage)) age = s;
        if (annual && !game.getHistorySave().getDebtSurveys().isEmpty()) {
            List<DebtStatistics.Survey> surveys = game.getHistorySave().getDebtSurveys();
            String key = tier.equals("Untiered") ? "UNTIERED" : pay == null ? "All" : pay.name();
            if (age != null) key = key.equals("All") ? age.name() : key + ":" + age.name();
            return surveys.get(surveys.size() - 1).groups().get(key);
        }
        return tier.equals("Untiered") ? DebtStatistics.untiered(game.getHouseholdBalance(), age)
                : DebtStatistics.of(game.getHouseholdBalance(), pay, age);
    }

    static String stageName(DebtStatistics.Stage s) {
        return switch (s) {
            case YOUNG -> "Young";
            case ESTABLISHED -> "Established";
            case SENIOR -> "Senior";
            case ELDER -> "Elder";
            case OTHER -> "Outside families";
        };
    }

    /**
     * Cards lead with the share affected; the full comparison remains behind details. UX9: in the panel the three figures are the page's
     * figures strip and the filters one small row of toggles with the pay tier and the stage under a caption each; Wide keeps the cards.
     */
    VBox draw(Game game, Runnable redraw, boolean details, boolean narrow) {
        DebtStatistics.Snapshot s = snapshot(game);
        DebtStatistics.Measure card = (adult ? s.perAdult() : s.perHousehold()).get(DebtStatistics.Kind.CARD);
        String holding = pct(card.shareHolding()), service = pct(s.debtServiceRatio()), late = pct(card.delinquency());
        String unit = adult ? "of adults" : "of households";
        javafx.scene.Node vitals;
        if (narrow) {
            vitals = Kept.scope("figures", () -> PanelPieces.figures(List.of(
                    PanelPieces.Figure.of("HOLDING A CARD BALANCE", holding, Palette.TEXT_HEAD, unit),
                    PanelPieces.Figure.of("DEBT SERVICE RATIO", service, Palette.TEXT_HEAD, "required payments / disposable income"),
                    PanelPieces.Figure.of("LATE CARD BALANCES", late, Palette.WARN, "of the card book"))));
        } else {
            GridPane cards = equalColumns(3, Palette.GAP);
            cards.add(Kept.scope("holding", () -> PeopleScreen.statCard("HOLDING A CARD BALANCE", holding, Palette.TEXT_HEAD, unit, null)), 0, 0);
            cards.add(Kept.scope("service", () -> PeopleScreen.statCard("DEBT SERVICE RATIO", service, Palette.TEXT_HEAD,
                    "required payments / disposable income", null)), 1, 0);
            cards.add(Kept.scope("late", () -> PeopleScreen.statCard("LATE CARD BALANCES", late, Palette.WARN, "of the card book", null)), 2, 0);
            vitals = cards;
        }
        List<String> tiers = new ArrayList<>(List.of("All tiers"));
        for (PayTier t : PayTier.values()) tiers.add(t.getLabel());
        tiers.add("Untiered");
        List<String> stages = new ArrayList<>(List.of("All stages"));
        for (DebtStatistics.Stage a : DebtStatistics.Stage.values()) stages.add(stageName(a));
        // The counting unit and month or survey are two small toggles in one row; the tier and the stage have the room of a row each, under a caption.
        javafx.scene.layout.HBox toggles = Kept.scope("toggles", () -> {
            javafx.scene.layout.FlowPane unitChips = Kept.scope("basis", () -> chipStrip(new String[]{"Per household", "Per adult"},
                    adult ? "Per adult" : "Per household", Palette.SIZE_LABEL, v -> { adult = v.equals("Per adult"); redraw.run(); }));
            javafx.scene.layout.FlowPane yearChips = Kept.scope("year", () -> chipStrip(new String[]{"Current month", "Latest yearly survey"},
                    annual ? "Latest yearly survey" : "Current month", Palette.SIZE_LABEL, v -> { annual = v.equals("Latest yearly survey"); redraw.run(); }));
            unitChips.setAlignment(javafx.geometry.Pos.CENTER_LEFT);
            yearChips.setAlignment(javafx.geometry.Pos.CENTER_LEFT);
            unitChips.setPrefWrapLength(TOGGLE_UNIT);
            yearChips.setPrefWrapLength(TOGGLE_YEAR);
            javafx.scene.layout.HBox row = Kept.row(Palette.GAP_LOOSE, unitChips, yearChips);
            row.setAlignment(javafx.geometry.Pos.CENTER_LEFT);
            return row;
        });
        VBox out = Kept.column(Palette.GAP,
                toggles,
                Kept.scope("tiers", () -> filterRow("Pay tier", chipStrip(tiers.toArray(String[]::new), tier, Palette.SIZE_LABEL,
                        v -> { tier = v; redraw.run(); }), narrow)),
                Kept.scope("stages", () -> filterRow("Stage", chipStrip(stages.toArray(String[]::new), stage, Palette.SIZE_LABEL,
                        v -> { stage = v; redraw.run(); }), narrow)),
                vitals);
        List<DebtStatistics.Survey> surveys = game.getHistorySave().getDebtSurveys();
        String when = annual && !surveys.isEmpty()
                ? "Yearly survey, month " + surveys.get(surveys.size() - 1).month()
                : "Current month" + (annual ? " — no yearly survey yet" : "");
        out.getChildren().add(Kept.scope("when", () -> PeopleScreen.words(when + " · " + String.format(Locale.ROOT, "%.0f households · %.0f adults", s.households(), s.adults()),
                Palette.SIZE_LABEL, Palette.TEXT_MUTED)));
        if (details) out.getChildren().add(Kept.scope("table", () -> table(s)));
        return out;
    }

    /** How wide the two toggles' chips run before they wrap: the unit's two and the survey's two, so the row fits the panel's card. */
    private static final double TOGGLE_UNIT = 190, TOGGLE_YEAR = 270;

    /** A filter's strip of chips under (the panel) or beside (Wide) a small caption that names it, wrapped to the room it has. */
    private static javafx.scene.Node filterRow(String caption, javafx.scene.layout.FlowPane strip, boolean narrow) {
        Label name = PeopleScreen.words(caption, Palette.SIZE_LABEL, Palette.TEXT_MUTED);
        strip.setAlignment(javafx.geometry.Pos.CENTER_LEFT);
        strip.setPrefWrapLength(narrow ? PanelPieces.CARD_WIDE : WIDE_STRIP);
        if (narrow) return Kept.column(2, name, strip);
        name.setMinWidth(CAPTION_COL);
        name.setPrefWidth(CAPTION_COL);
        javafx.scene.layout.HBox row = Kept.row(Palette.GAP_LOOSE, name, strip);
        row.setAlignment(javafx.geometry.Pos.CENTER_LEFT);
        return row;
    }

    /** How wide Wide's chips run before they wrap, and the column its filters' captions stand in. */
    private static final double WIDE_STRIP = 900, CAPTION_COL = 64;

    /** Each kind's amounts are among holders; the late rates name their denominator. */
    VBox table(DebtStatistics.Snapshot s) {
        GridPane grid = Kept.grid();
        grid.setHgap(Palette.GAP); grid.setVgap(Palette.GAP_TIGHT);
        String[] heads = {"Debt kind", "Holding", "Median", "Mean", "Late", "60+ days*", "Late balances", "Charged off / year"};
        for (int col = 0; col < heads.length; col++) grid.add(heading(heads[col]), col, 0);
        int row = 1;
        for (DebtStatistics.Kind k : DebtStatistics.Kind.values()) {
            DebtStatistics.Measure m = (adult ? s.perAdult() : s.perHousehold()).get(k);
            String name = switch (k) {
                case TOTAL -> "All debt";
                case CARD -> "Credit cards";
                case STUDENT -> "Student loans";
                case CAR -> "Separate car loans";
                case MORTGAGE -> "Mortgages";
            };
            String[] values = {name, pct(m.shareHolding()), tightMoney(toDollars(m.medianAmongHolders())),
                    tightMoney(toDollars(m.meanAmongHolders())), pct(m.lateShare()), pct(m.late60Share()),
                    pct(m.delinquency()), pct(m.annualChargeOff())};
            for (int col = 0; col < values.length; col++) grid.add(heading(values[col]), col, row);
            row++;
        }
        ScrollPane scroll = Kept.of(ScrollPane.class, ScrollPane::new);
        scroll.setContent(grid); scroll.setFitToHeight(true); scroll.setPrefViewportHeight(150);
        scroll.setStyle("-fx-background-color: transparent;");
        VBox out = Kept.column(Palette.GAP, scroll);
        out.getChildren().addAll(
                statementLine("Debt / annual disposable income", pct(s.debtToDisposableIncome())),
                statementLine("Debt / assets", pct(s.debtToAssets())),
                statementLine("Paying over 40% of disposable income", pct(adult ? s.adultsPayingOver40() : s.payingOver40())),
                statementLine("...among debtors", pct(adult ? s.adultDebtorsPayingOver40() : s.debtorsPayingOver40())),
                statementLine("Bankruptcies this month", String.format(Locale.ROOT, "%.2f", adult ? s.bankruptAdults() : s.bankruptcies())),
                statementLine("Homes sold in arrears this month", String.format(Locale.ROOT, "%.2f", s.forcedSales())),
                PeopleScreen.words("Median and mean are among holders. Holding and late shares use the selected population; late balances and annualised net charge-offs use the debt book. "
                        + "*60+ days is an estimate from the late stock. Total debt uses an approximate spread; adult amounts split household debts evenly. "
                        + "Car finance is on the card. Separate car loans, mortgages and forced home sales await their model; homes are not yet in assets.",
                        Palette.SIZE_BODY, Palette.TEXT_MUTED));
        return out;
    }

    private static Label heading(String text) {
        Label label = Kept.label(text);
        label.setStyle(Palette.figure(Palette.SIZE_LABEL, Palette.TEXT_BODY));
        label.setMinWidth(javafx.scene.layout.Region.USE_PREF_SIZE);
        return label;
    }

    private static String pct(double value) { return String.format(Locale.ROOT, "%.2f%%", 100 * value); }
}
