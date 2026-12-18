package ham.citybuildersim.ui;

import ham.citybuildersim.TaxPolicy;
import ham.citybuildersim.Unemployment;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Hyperlink;
import javafx.scene.control.Label;
import javafx.scene.control.Tooltip;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;

import java.util.ArrayList;
import java.util.Collections;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.function.DoubleFunction;
import java.util.function.ToDoubleFunction;

/**
 * Step 2 of founding a city, "Starting policies": the model and the two panels of the page where the player answers three questions - pensions,
 * EI and food assistance, each None, Lean or Generous - sees what comes off every wage, and may fine-tune the five dials under them. The founding
 * page (FoundingScreen) puts policies() and fineTune() beside the globe and founds the city when the player presses Start on this step: the
 * promises staged here (promises()) go to UserInterface.foundCity(), which puts them on the city as it opens.
 *
 * WHY (GLB1-B). This was the opening policies' popup (FO2, 2026-11-30): a screen of its own, shown after "Found the city", where four rows by whom
 * - seniors, the out of work, the hungry, sectors - held five dials and a chip a sector, and "Start the city" put what was staged on the city that
 * already stood. A city was founded before its player had said what it promises, and the page was a wall of dials to a first city. Jerus (GLB1,
 * point 3) made founding two steps on one panel beside the globe: the place, name and money; then these promises, and the city is founded only
 * when Start is pressed on the second. Back between the steps keeps what was answered here (the choices live on this object until the next city
 * is left, UserInterface.leaveTheLastCity()). The three questions are his (2026-12-14): QUESTIONS holds his table, and a dial moved by hand under
 * Fine-tune leaves no question lit. Sector subsidies are not asked here any more: they stay on the Policy tab.
 *
 * NOTHING REACHES A CITY UNTIL IT IS FOUNDED. This page stages in a map of its own, not PolicyScreen's: before Start no city of this founding
 * exists to stage on. The figure it shows is read of a policy built as a city is founded (openingPolicy()) with the staged values put on it
 * through PolicyScreen.onCopy(), the setters' own door, so what the page says comes off every wage is what the founded city's payslip loses.
 */
final class OpeningPolicies {

    /** The width of the founding panel's content, in pixels: the lead, a question's three buttons, the wage box and a dial's Ladder are this wide. */
    static final double PANEL_INNER = 360;

    /** The property a question's row of buttons carries its question's name under, for a harness to find it by. */
    static final String ROW = "opening.row";

    /** The property a dial carries its key under, for a harness to find it by. */
    static final String DIAL_KEY = "opening.dial";

    /** The window it belongs to: kept for UserInterface's field, which builds it so; this step draws through the Runnable the founding page hands it. */
    OpeningPolicies(UserInterface ui) { }

    /* ----- the dials, as PolicyScreen's Levers have them ----- */

    /** One of the five dials: its staged key, its name on the page and on its chip, what it is of, the city's value, its top, its step and how it reads. */
    record Dial(String key, String name, String chip, String of, ToDoubleFunction<TaxPolicy> now,
                Ladder.Grid grid, DoubleFunction<String> read) {
        /** The dial as PolicyScreen's Lever has it, at the city's own value: its ends, its step and its reading are the one source of every word about it. */
        PolicyScreen.Lever lever(TaxPolicy policy) {
            return new PolicyScreen.Lever(key, name, now.applyAsDouble(policy), grid, read, v -> { });
        }
    }

    /** The dials, in the order of their rows. */
    static final List<Dial> DIALS = List.of(
            new Dial("contrib", "What workers pay in", "Pension contribution", "of every wage", TaxPolicy::getContributionRate,
                    Ladder.dimensionless(0, TaxPolicy.MAX_CONTRIBUTION, .0025), Money::pct2),
            new Dial("pension", "What seniors receive", "Pension", "of the founding unskilled wage", TaxPolicy::getPensionReplacement,
                    Ladder.dimensionless(0, TaxPolicy.MAX_REPLACEMENT, .01), PolicyScreen::pct0),
            new Dial("eiPremium", "What workers pay for EI", "EI premium", "of every wage", TaxPolicy::getEiPremiumRate,
                    Ladder.dimensionless(0, TaxPolicy.MAX_EI_PREMIUM, .0005), Money::pct2),
            new Dial("eiBenefit", "What EI replaces", "EI benefit", "of the wage they lost", TaxPolicy::getEiBenefitRate,
                    Ladder.dimensionless(0, TaxPolicy.MAX_EI_BENEFIT, .01), PolicyScreen::pct0),
            new Dial("foodAssistance", "Food assistance", "Food assistance", "of an eligible household's baskets", TaxPolicy::getFoodAssistance,
                    Ladder.dimensionless(0, TaxPolicy.MAX_FOOD_ASSISTANCE, .05), PolicyScreen::pct0));

    /** A dial by its key. */
    static Dial dial(String key) {
        for (Dial d : DIALS) if (d.key().equals(key)) return d;
        throw new IllegalArgumentException("no dial " + key);
    }

    /* ----- the three questions ----- */

    /** How much a question promises: nothing, a lean promise or a generous one. */
    enum Choice {
        NONE("None"), LEAN("Lean"), GENEROUS("Generous");

        /** The words on its button. */
        final String label;

        Choice(String label) { this.label = label; }
    }

    /** One question: its name (the Policy tab's own page name), the dials it sets and, for each choice, the value of each of those dials in the order of its keys. */
    record Question(String name, List<String> keys, Map<Choice, double[]> values) { }

    /** The name of the question about pensions: Policy's Pensions page. */
    static final String PENSIONS = "Pensions";

    /** The name of the question about EI: Policy's EI page. */
    static final String EI = "EI";

    /** The name of the question about food help: Policy's Food assistance page. */
    static final String FOOD = "Food assistance";

    /**
     * The three questions and what each answer sets, Jerus's table (2026-12-14): "Just go with lean is they pay pension 4% and they get 60% and
     * generous is they pay 1% and get 95%. And ei is lean 1.6% get 75% and generous is pay 0% and get 90% and food lean is 25% generous is 75%."
     * None is the city as it is founded: nothing promised.
     */
    static final List<Question> QUESTIONS = List.of(
            new Question(PENSIONS, List.of("contrib", "pension"), table(new double[] {0, 0}, new double[] {.04, .60}, new double[] {.01, .95})),
            new Question(EI, List.of("eiPremium", "eiBenefit"), table(new double[] {0, 0}, new double[] {.016, .75}, new double[] {0, .90})),
            new Question(FOOD, List.of("foodAssistance"), table(new double[] {0}, new double[] {.25}, new double[] {.75})));

    private static Map<Choice, double[]> table(double[] none, double[] lean, double[] generous) {
        Map<Choice, double[]> table = new EnumMap<>(Choice.class);
        table.put(Choice.NONE, none);
        table.put(Choice.LEAN, lean);
        table.put(Choice.GENEROUS, generous);
        return Collections.unmodifiableMap(table);
    }

    /* ----- what is staged ----- */

    /** What the player has set, by the dials' keys: only a value that is not the founding value is held, so a city on None all down stages nothing. */
    private final Map<String, Double> staged = new LinkedHashMap<>();

    /**
     * Step 2's nodes a held thumb writes in place (REV-GLB1-B round 2, 4): each question's three buttons, and the figure under "Off every wage".
     * The panel last built holds them; a thumb that stages as it moves is not let go, so nothing is built until it is, and these say what it staged.
     */
    private final Map<Question, Button[]> lights = new LinkedHashMap<>();
    private Label wageFigure;

    /** Nothing staged: the next city starts on its own answers (UserInterface.leaveTheLastCity()). */
    void reset() { staged.clear(); }

    /** The promises to put on the city as it is founded: every dial that is not at its founding value, a copy that a later change here does not reach. */
    Map<String, Double> promises() { return Collections.unmodifiableMap(new LinkedHashMap<>(staged)); }

    /** A dial's value as the founded city would have it: the staged one, or the founding value. */
    double value(String key) {
        Double v = staged.get(key);
        return v != null ? v : founding(key);
    }

    /** A dial set by hand (Fine-tune's): staged, or taken out of the staged when it is the founding value again. */
    void set(String key, double v) {
        if (Levers.moved(v, founding(key), dial(key).grid().step())) staged.put(key, v); else staged.remove(key);
    }

    /** What a question's dials say now: the choice whose values they all are, or null when they are none of them (fine-tuned). */
    Choice chosen(Question q) {
        for (Choice c : Choice.values()) {
            double[] preset = q.values().get(c);
            boolean all = true;
            for (int i = 0; i < preset.length && all; i++) {
                String key = q.keys().get(i);
                all = !Levers.moved(value(key), preset[i], dial(key).grid().step());
            }
            if (all) return c;
        }
        return null;
    }

    /** A question answered: each of its dials set to the choice's value. */
    void choose(Question q, Choice c) {
        double[] preset = q.values().get(c);
        for (int i = 0; i < preset.length; i++) set(q.keys().get(i), preset[i]);
    }

    /** What is staged, as words a harness reads: "Pension contribution 0.00% → 4.00%", the dials in their order. */
    List<String> changes() {
        List<String> out = new ArrayList<>();
        for (Dial d : DIALS) {
            if (!staged.containsKey(d.key())) continue;
            out.add(d.chip() + " " + d.read().apply(founding(d.key())) + " → " + d.read().apply(staged.get(d.key())));
        }
        return out;
    }

    /**
     * The policy a city is founded with, built as Founding.foundingBuildersRate() builds it: a new TaxPolicy, opened as at a founding. A harness
     * holds it equal to the founded city's (the five dials, and payslipShare()), so the page's figures are the city's.
     */
    static TaxPolicy openingPolicy() {
        TaxPolicy founding = new TaxPolicy();
        founding.openAtFounding();
        return founding;
    }

    /** A dial's founding value. */
    private static double founding(String key) { return dial(key).now().applyAsDouble(openingPolicy()); }

    /** The founding policy with every staged value put on it through PolicyScreen.onCopy(): what the city would be on Start. */
    TaxPolicy previewPolicy() {
        TaxPolicy preview = openingPolicy();
        for (Map.Entry<String, Double> e : staged.entrySet()) PolicyScreen.onCopy(preview, e.getKey(), e.getValue());
        return preview;
    }

    /** What comes off every wage with everything staged: the wage tax and the premiums (TaxPolicy.payslipShare()). */
    double offEveryWage() { return previewPolicy().payslipShare(null); }

    /** The wage tax rate alone, as the city would have it. */
    double wageTax() { return previewPolicy().getWageTaxRate(); }

    /* ----- the words ----- */

    /** What a question says of the values given its dials (a choice's, for its button's tooltip), read through the dials' own readings and their `of` words; a question whose dials are all at nothing says so. */
    static String line(Question q, ToDoubleFunction<String> value) {
        boolean none = true;
        for (String key : q.keys()) none &= !on(key, value);
        return switch (q.name()) {
            case PENSIONS -> none ? "No public pension."
                    : pays("contrib", value) + " Seniors receive " + says("pension", value) + ".";
            case EI -> none ? "No EI."
                    : pays("eiPremium", value) + " The unemployed receive " + says("eiBenefit", value) + ", " + eiLimits() + ".";
            case FOOD -> none ? "No food assistance." : "The city pays " + says("foodAssistance", value) + ".";
            default -> throw new IllegalArgumentException("no question " + q.name());
        };
    }

    /**
     * What the game applies to a claim besides the share (Unemployment): up to the insured maximum, for up to EI_MONTHS months. The maximum is a multiple
     * of the founded city's unskilled wage, which a city founded the 1900 way strikes on 1901's (TaxPolicy), so the page says the rule, from
     * Unemployment's own constants, and no figure (REV-GLB1-B round 1, 15). It is in tooltips: no new line on the page.
     */
    static String eiLimits() {
        return String.format(Locale.ROOT, "up to the insured maximum of %.2f times the unskilled wage a month, for up to %d months",
                Unemployment.MAX_INSURABLE_MULTIPLE, Unemployment.EI_MONTHS);
    }

    /** Whether a dial is above nothing. */
    private static boolean on(String key, ToDoubleFunction<String> value) {
        return Levers.moved(value.applyAsDouble(key), 0, dial(key).grid().step());
    }

    /** What a dial reads and what it is of: "4.00% of every wage". */
    private static String says(String key, ToDoubleFunction<String> value) {
        Dial d = dial(key);
        return d.read().apply(value.applyAsDouble(key)) + " " + d.of();
    }

    /** What workers pay, of a premium or contribution dial: "Workers pay 4.00% of every wage." or "Workers pay nothing.". */
    private static String pays(String key, ToDoubleFunction<String> value) {
        return on(key, value) ? "Workers pay " + says(key, value) + "." : "Workers pay nothing.";
    }

    /** The line under the title: where these can be changed later (GLB1-B, Jerus 2026-12-17: "small text below buttons is basically banned" - the city's name question went). */
    private static String lead() {
        return "Change these later in Policy › " + PolicyScreen.PROMISES + ".";
    }

    /* ----- the panels ----- */

    /**
     * Step 2's panel: the lead, the three questions each with its three buttons (what a choice sets is its button's tooltip), what comes off every wage, and the link that opens
     * or closes Fine-tune. Drawn of plain nodes at PANEL_INNER wide; any choice calls changed, and the founding page redraws whole.
     */
    Node policies(Runnable changed, Runnable fineTune, boolean fineOpen) {
        lights.clear();
        wageFigure = null;
        VBox page = new VBox(14);
        page.setPrefWidth(PANEL_INNER);
        page.setMinWidth(PANEL_INNER);
        page.setMaxWidth(PANEL_INNER);
        Label lead = words(lead(), Palette.SIZE_BODY, Palette.TEXT_LABEL);
        page.getChildren().add(lead);
        for (Question q : QUESTIONS) page.getChildren().add(question(q, changed));
        page.getChildren().add(wage());
        Hyperlink fine = new Hyperlink(fineOpen ? "Hide the dials" : "Fine-tune");
        fine.setStyle(Palette.words(Palette.SIZE_SECTION - 1, Palette.ACCENT));
        fine.setOnAction(e -> fineTune.run());
        page.getChildren().add(fine);
        return page;
    }

    /**
     * One question: its caption and its three joined buttons (the chosen one in the accent; none when the dials were fine-tuned). No line under
     * them (GLB1-B, Jerus 2026-12-17: "small text below buttons is basically banned"): what a choice sets is line() of its own values, its button's tooltip.
     */
    private Node question(Question q, Runnable changed) {
        Choice chosen = chosen(q);
        HBox buttons = new HBox(0);
        buttons.setAlignment(Pos.CENTER_LEFT);
        buttons.getProperties().put(ROW, q.name());
        Choice[] all = Choice.values();
        Button[] lit = new Button[all.length];
        for (int i = 0; i < all.length; i++) {
            Choice c = all[i];
            Button b = choiceButton(c.label, c == chosen, i, all.length);
            b.setOnAction(e -> { choose(q, c); changed.run(); });
            double[] preset = q.values().get(c);
            b.setTooltip(tip(line(q, key -> preset[q.keys().indexOf(key)])));
            buttons.getChildren().add(b);
            lit[i] = b;
        }
        lights.put(q, lit);
        return new VBox(5, caption(q.name()), buttons);
    }

    /** One of a question's joined buttons, as the founding page's chips are: the chosen one filled in the accent, the ends rounded. */
    private static Button choiceButton(String words, boolean on, int at, int of) {
        Button b = new Button(words);
        double width = PANEL_INNER / of;
        b.setPrefWidth(width);
        b.setMinWidth(width);
        b.setMaxWidth(width);
        b.setFocusTraversable(false);
        b.setStyle(choiceStyle(on, at, of));
        return b;
    }

    /** A question's button's look, lit (filled in the accent) or not, its ends rounded by where it stands among `of`. */
    private static String choiceStyle(boolean on, int at, int of) {
        String radius = at == 0 ? "8 0 0 8" : at == of - 1 ? "0 8 8 0" : "0";
        return "-fx-font-size: 13px; -fx-font-weight: bold;"
                + " -fx-text-fill: " + (on ? Palette.ON_FILL : Palette.TEXT_LABEL) + ";"
                + " -fx-background-color: " + (on ? Palette.ACCENT : Palette.RAISED) + ";"
                + " -fx-background-radius: " + radius + "; -fx-border-radius: " + radius + ";"
                + " -fx-border-color: " + Palette.EDGE + "; -fx-padding: 7 0 7 0; -fx-cursor: hand;";
    }

    /**
     * What is staged written into step 2 as it stands, no node made (REV-GLB1-B round 2, 4): each question's light, the answer the dials now
     * match or none, and the figure under "Off every wage". A held Fine-tune thumb stages as it moves and calls this, so the panel never shows
     * a light or a figure the city would not be founded with.
     */
    private void shown() {
        Choice[] all = Choice.values();
        for (Map.Entry<Question, Button[]> e : lights.entrySet()) {
            Choice chosen = chosen(e.getKey());
            Button[] lit = e.getValue();
            for (int i = 0; i < lit.length; i++) {
                String look = choiceStyle(all[i] == chosen, i, all.length);
                if (!look.equals(lit[i].getStyle())) lit[i].setStyle(look);
            }
        }
        if (wageFigure != null) {
            String figure = Money.pct2(offEveryWage());
            if (!figure.equals(wageFigure.getText())) wageFigure.setText(figure);
        }
    }

    /** What comes off every wage: the figure and the wage tax within it; who pays the rest is the box's tooltip (GLB1-B, Jerus: "small text below buttons is basically banned"). */
    private Node wage() {
        Label figure = new Label(Money.pct2(offEveryWage()));
        figure.setStyle(Palette.figure(Palette.SIZE_LEAD, Palette.TEXT_HEAD));
        wageFigure = figure;
        Label tax = new Label(Money.pct2(wageTax()) + " is the wage tax");
        tax.setStyle(Palette.words(Palette.SIZE_BODY, Palette.TEXT_LABEL));
        HBox figures = new HBox(10, figure, tax);
        figures.setAlignment(Pos.BASELINE_LEFT);
        VBox box = new VBox(4, caption("Off every wage"), figures);
        box.setStyle("-fx-padding: 10 14 10 14; -fx-background-color: " + Palette.RAISED + "; -fx-background-radius: 8;"
                + " -fx-border-color: " + Palette.EDGE + "; -fx-border-radius: 8;");
        Tooltip.install(box, new Tooltip("The treasury pays whatever the premiums do not cover."));
        return box;
    }

    /**
     * Fine-tune: the five dials in their order, each its name and what it is of over PolicyScreen's own Ladder (as PolicyScreen.ownLadder() makes
     * one: the founding value ticked, the staged one shown, a move staged), PANEL_INNER wide. A dial that lands on a question's values lights it.
     */
    Node fineTune(Runnable changed) {
        VBox box = new VBox(10);
        box.setPrefWidth(PANEL_INNER);
        box.setMinWidth(PANEL_INNER);
        box.setMaxWidth(PANEL_INNER);
        box.getChildren().add(caption("Fine-tune"));
        for (Dial d : DIALS) {
            Ladder ladder = d.grid().readBy(d.read())
                    .current(founding(d.key()))
                    .showing(value(d.key()))
                    // What the reading shows is what is staged (REV-GLB1-B round 1, 4): a thumb held and not let go is staged as it moves, so Enter, Next,
                    // Back and Start take the rate shown. Not rebuilt (the release is what redraws), but step 2's lights and "Off every wage" are
                    // written in place as it moves, so the panel shows what the city would be charged (round 2, 4).
                    .onTrack(v -> { set(d.key(), v); shown(); })
                    .stages(v -> { set(d.key(), v); changed.run(); })
                    // No line under the slider at all (GLB1-B, Jerus 2026-12-17: "small text below buttons is basically banned"; no "it is" before it, desk-chat).
                    .endsLine(false)
                    .wide(PANEL_INNER);
            Label name = new Label(d.name());
            name.setStyle(Palette.strong(Palette.SIZE_LABEL + 1, Palette.TEXT_HEAD));
            Label of = new Label(d.of());
            of.setStyle(Palette.words(Palette.SIZE_CAPTION, Palette.TEXT_MUTED));
            HBox named = new HBox(6, name, of);
            named.setAlignment(Pos.BASELINE_LEFT);
            // What EI replaces is of the wage they lost, up to a maximum and for a time: the tooltip says so (no line under the dial, GLB1-B).
            if (d.key().equals("eiBenefit")) Tooltip.install(named, tip("The share of the wage they lost, " + eiLimits() + "."));
            VBox dial = new VBox(0, named, ladder.build());
            dial.getProperties().put(DIAL_KEY, d.key());
            box.getChildren().add(dial);
        }
        return box;
    }

    /** A tooltip that wraps: the EI sentence is longer than a line. */
    private static Tooltip tip(String words) {
        Tooltip t = new Tooltip(words);
        t.setWrapText(true);
        t.setMaxWidth(PANEL_INNER + 100);
        return t;
    }

    /** A section's caption over its controls, as the founding page sets them. */
    private static Label caption(String text) {
        Label caption = new Label(text);
        caption.setStyle(Palette.strong(Palette.SIZE_HEADING, Palette.TEXT_LABEL));
        return caption;
    }

    /** Words that wrap inside the panel's width, at a size, in a colour. */
    private static Label words(String text, int size, String tone) {
        Label l = new Label(text);
        l.setWrapText(true);
        l.setMinHeight(javafx.scene.layout.Region.USE_PREF_SIZE);
        l.setMaxWidth(PANEL_INNER);
        l.setStyle(Palette.words(size, tone));
        return l;
    }
}
