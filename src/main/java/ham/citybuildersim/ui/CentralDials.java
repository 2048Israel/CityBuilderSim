package ham.citybuildersim.ui;

import ham.citybuildersim.BankRules;
import ham.citybuildersim.CentralBank;
import ham.citybuildersim.CentralBankStatements;
import ham.citybuildersim.DebtManager;
import ham.citybuildersim.Denomination;
import ham.citybuildersim.Expectations;
import ham.citybuildersim.ForeignAccounts;
import ham.citybuildersim.Formats;
import ham.citybuildersim.Game;
import ham.citybuildersim.GameLog;
import ham.citybuildersim.HoldingsRules;
import ham.citybuildersim.PolicyPreview;
import ham.citybuildersim.PriceIndex;
import ham.citybuildersim.ui.Pieces.Effect;
import java.util.ArrayList;
import java.util.List;
import java.util.function.DoubleFunction;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import static ham.citybuildersim.ui.BankScreen.card;
import static ham.citybuildersim.ui.BankScreen.cardHead;
import static ham.citybuildersim.ui.BankScreen.cardLine;
import static ham.citybuildersim.ui.BankScreen.figure;
import static ham.citybuildersim.ui.BankScreen.line;
import static ham.citybuildersim.ui.BankScreen.muted;
import static ham.citybuildersim.ui.BankScreen.m;
import static ham.citybuildersim.ui.BankScreen.words;
import static ham.citybuildersim.ui.Money.*;
import static ham.citybuildersim.ui.Pieces.*;

/**
 * The dials of the central bank, all of them on its page and each drawn one way (UX12): the policy rate, the inflation
 * target, how strictly it is held, the share of the term paper it aims at, how far it advances the treasury, how the
 * currency is set, and the rules it sets for its holdings and for the commercial bank. A dial is a slider with its step
 * ({@link Ladder}), a choice of a few is chips, and no dial is both.
 *
 * <p>WHY. UX1's audit 4, worst problem 4: the policy rate and the currency were set on Policy, the four lesser dials
 * here, and each of those was drawn three ways at once - a row of preset chips, a slider and its buttons - while the
 * key fact, that the rule wanted less than the dial's least and the city sat in deflation, was a grey paragraph. The
 * fact is figures now, over the dial they are about.
 *
 * <p>WHAT EACH ONE SAYS IS WHAT THE MODEL HOLDS. A control's ends and step are the model's own (DebtManager's,
 * CentralBank's, the rules' Dial), it hands the model's own setter a whole step, and its reading is struck from the
 * getter at every draw. Where a rule or a law refuses a setting the control is not there to be moved: the policy rate
 * under a peg or gold, the auction share while the law forbids direct purchases, gold in a month it has no price.
 *
 * <p>The policy rate and the currency are staged, as they are on Policy - the same staged set, so a change proposed on
 * one page is the change the other shows - and the rest apply at once. Policy's pages keep the previews behind each
 * (UX13 lays those out).
 *
 * <p>UX22 (mockup 13) made the page the one home of every dial: a verdict on the gap between the dial and its rule with every rate in the city
 * on one line, the market's path beside the dial (Finances' card, docked in the panel), and the currency's reform (Policy's, a row with its
 * confirm and a preview struck by Game.afterReform()), with jump chips to each.
 */
final class CentralDials {

    /** The widths of a card's ladder, effects and figures: the panel's card, which the wide page's two columns hold too. */
    static final double LADDER = PanelPieces.CARD_WIDE;

    /** The policy rate's step: five basis points, Policy's. */
    static final double RATE_STEP = .0005;

    /** Where a door lands: the card of one dial. */
    static final String RATE = "dial:rate", TARGET = "dial:target", STRICT = "dial:strict", HOLDINGS = "dial:holdings",
            ADVANCES = "dial:advances", CURRENCY = "dial:currency", HOLDINGS_RULES = "dial:holdings rules", BANK_RULES = "dial:bank rules";

    /** ...and (UX22) the verdict on the rate line, the market's path beside the dial (wide: a card of the page's column) and the reform's row. */
    static final String VERDICT = "dial:verdict", EXPECT = "dial:expect", REFORM = "dial:reform";

    /** The key the market's path is docked under beside the panel (PageDock): the dials' own. */
    static final String DOCK = "central-dials";

    /** The jump chips' words, the card each lands on and its icon, in the page's order (mockup 13). */
    static final String[] JUMPS = {"The rate", "The rule", "The currency", "Holdings", "Advances", "Reform"};
    static final String[] JUMP_KEYS = {RATE, TARGET, CURRENCY, HOLDINGS, ADVANCES, REFORM};
    private static final String[] JUMP_ICONS = {Icons.PERCENT, Icons.SCALES, Icons.EXCHANGE, Icons.VAULT, Icons.CEILING, Icons.BANKNOTE};

    /** The jump chip last landed on, lit, kept through a redraw. */
    String lit = RATE;

    /** Who can hold the policy rate: the player, or the rule. */
    static final String YOU = "You set it", RULE = "The rule sets it";

    /** ...where the currency ties the rate and neither sets it: whose hand it is in (handWords() says whose the spread is). */
    static final String YOURS = "In your hand", RULES = "In the rule's hand";

    private final UserInterface ui;
    private final BankScreen bank;

    CentralDials(UserInterface ui, BankScreen bank) {
        this.ui = ui;
        this.bank = bank;
    }

    /**
     * The page (UX22, mockup 13): the jump chips, the verdict on the rate line, then the dials - the rate, the market's path beside it (docked
     * in the panel, a card of the wide page's column), the target and how strictly, the currency's five ways, the holdings, the advances and the
     * reform's row - and the two sets of rules.
     */
    void page(VBox p, boolean narrow) {
        List<Node> dials = new ArrayList<>();
        p.getChildren().add(Kept.scope("jump", this::jumpRow));
        p.getChildren().add(target(VERDICT, Kept.scope("verdict", this::verdictCard)));
        dials.add(target(RATE, Kept.scope("rate", this::rateCard)));
        if (!narrow) dials.add(target(EXPECT, Kept.scope("expect", () -> expectDock(false))));
        dials.add(target(TARGET, Kept.scope("target", this::targetCard)));
        dials.add(target(STRICT, Kept.scope("strict", this::strictCard)));
        dials.add(target(CURRENCY, Kept.scope("currency", this::currencyCard)));
        dials.add(target(HOLDINGS, Kept.scope("holdings", this::holdingsCard)));
        dials.add(target(ADVANCES, Kept.scope("advances", this::advancesCard)));
        dials.add(target(REFORM, Kept.scope("reform", this::reformCard)));
        p.getChildren().add(Kept.scope("dials", () -> columns(narrow, dials)));
        p.getChildren().add(target(HOLDINGS_RULES, Kept.scope("holdings rules", () -> holdingsRules(narrow))));
        p.getChildren().add(target(BANK_RULES, Kept.scope("bank rules", () -> bankRules(narrow))));
        if (narrow && ui.frame != null) ui.frame.dock.show(DOCK, List.of(() -> expectDock(true)));
    }

    private <N extends Node> N target(String key, N node) {
        bank.target(key, node);
        return node;
    }

    /** Cards down the panel, or down two columns of the wide page, each as tall as it is. */
    private static Region columns(boolean narrow, List<Node> cards) {
        if (narrow) return PanelPieces.cards(true, 1, cards);
        VBox left = Kept.column(TILE_GAP), right = Kept.column(TILE_GAP);
        for (int i = 0; i < cards.size(); i++) (i % 2 == 0 ? left : right).getChildren().add(cards.get(i));
        GridPane two = equalColumns(2, TILE_GAP);
        two.add(left, 0, 0);
        two.add(right, 1, 0);
        return two;
    }

    /* =====================================================================
       THE VERDICT, THE MARKET'S PATH AND THE REFORM (UX22, mockup 13)

       One home for every dial. The verdict is the gap between the dial and its
       rule, with every rate in the city on one line under it (Policy's own
       rateLine(), drawn here too); the market's path is what Finances' Your
       rate card said of where the market expects the dial, docked beside the
       panel; and the currency reform is Policy's, a row of the page with its
       confirm and a preview of what a figure would read after it, struck by
       Game.afterReform() and never by this screen.
       ===================================================================== */

    /** The chips that jump to a dial's card, the one last landed on lit. */
    Node jumpRow() {
        int at = java.util.Arrays.asList(JUMP_KEYS).indexOf(lit);
        return Kept.column(Palette.GAP_TIGHT, chipStrip(JUMPS, JUMP_ICONS, JUMPS[Math.max(0, at)], Palette.SIZE_LABEL, name -> {
            lit = JUMP_KEYS[java.util.Arrays.asList(JUMPS).indexOf(name)];
            bank.openCentral(CentralBankScreen.DIALS, lit);
        }));
    }

    /** What the verdict says, worked out without drawing it (pure: the probe reads it): its headline, the tone of it, who holds the dial, and its sentence. */
    record Verdict(String head, String tone, String tag, String says) { }

    /**
     * The gap between the dial and its rule: who holds the dial, how far it is from where the rule says (amber while the player holds it off the
     * rule), what prices are doing and what the rule wants. A rate tied to another's has no rule: who holds it.
     */
    Verdict verdict() {
        DebtManager market = ui.game.getDebtManager();
        PriceIndex px = ui.game.getPriceIndex();
        boolean known = px.hasRate(), tied = market.isTied();
        double rate = market.getPolicyRate(), rule = wanted(market, known);
        boolean answers = !Double.isNaN(rule), past = answers && Danger.pastTheDial(rule);
        double stops = !answers ? Double.NaN : Math.max(DebtManager.MIN_POLICY_RATE, Math.min(DebtManager.MAX_POLICY_RATE, rule));
        String head, tone = Danger.NONE;
        if (!answers) head = holder(market) + " the dial at " + pct2(rate);
        else if (Math.abs(rate - stops) < RATE_STEP / 2) head = holder(market) + " the dial at " + pct2(rate) + ", where the rule says";
        else {
            head = holder(market) + " the dial " + points(Math.abs(rate - stops)).replace("+", "") + (rate > stops ? " over" : " under") + " the rule";
            if (!market.isAutopilot()) tone = Palette.WARN;
        }
        String tag = tied ? "tied" : market.isAutopilot() ? "by the rule" : "by hand";
        String prices = !known ? "A year of prices has not been struck yet"
                : "Prices " + (px.inflation() < 0 ? "fall " : "rise ") + ratePct(Math.abs(px.inflation())) + " a year";
        String rules = tied ? "the dial is tied to another's rate, so there is no rule here"
                : !answers ? "the rule reads a year of prices first"
                : "the rule wants " + ratePct(rule) + (past ? " and the dial stops at " + pct2(stops) : "");
        return new Verdict(head, tone, tag, prices + "; " + rules + ". Every rate in the city, on one scale:");
    }

    /** One rate on a scale: where, its name and colour, dashed or solid, and its tooltip. */
    record Mark(double at, String name, String colour, boolean dashed, String tip) { }

    /**
     * Rows on one scale with rates marked across them (Pieces.scaleRows()), each rate named in a key under the scale, in the order they stand on it.
     * ScaleRows stands a rule's name over the rows where it clears the last, and rates a point or two apart on a scale of a few percent (the target,
     * what people expect, the year smoothed) do not clear: their names would be set over one another. A name in a key wraps and is cut by nothing.
     */
    static Node scaled(List<Pieces.ScaleRow> rows, double scale, List<Mark> marks, double nameWidth, double figureWidth) {
        List<Mark> sorted = new ArrayList<>(marks);
        sorted.sort(java.util.Comparator.comparingDouble(Mark::at));
        List<Pieces.Rule> rules = new ArrayList<>();
        for (Mark m : sorted) rules.add(new Pieces.Rule(m.at(), m.colour(), m.dashed(), null, m.tip(), null));
        Node[] swatches = new Node[sorted.size()];
        for (int i = 0; i < swatches.length; i++) {
            final Mark m = sorted.get(i);
            swatches[i] = Kept.scope("mark" + i, () -> keySwatch(m.colour(), m.name()));
        }
        return Kept.column(6, Pieces.scaleRows(rows, scale, rules, nameWidth, figureWidth, 14), Kept.scope("key", () -> FinancesScreen.keyRow(swatches)));
    }

    /**
     * THE RATE LINE: the dial as a bar, every other rate in the city a rule across it, named in the key under it (PolicyScreen.rateMarks(), the
     * same marks as Policy's own line), on 0 to a quarter past the highest, never under 3%.
     */
    private Node rateLine(double rate, double want, boolean moved) {
        List<Mark> marks = new ArrayList<>();
        double top = 0;
        for (PolicyScreen.RateMark m : ui.policyScreen.rateMarks(rate, want, moved)) {
            marks.add(new Mark(m.at(), m.name(), m.colour(), m.dashed(), m.tip()));
            top = Math.max(top, m.at());
        }
        List<Pieces.Run> runs = new ArrayList<>();
        runs.add(Pieces.Run.of(0, rate, Palette.MONEY).tip("The policy rate " + pct2(rate)));
        if (moved) runs.add(Pieces.Run.of(0, want, Palette.ACCENT).outlined().tip("Staged " + pct2(want)));
        return scaled(List.of(Pieces.ScaleRow.of("the dial", moved ? pct2(rate) + " → " + pct2(want) : pct2(rate), runs)), Math.max(.03, top * 1.25), marks, 70, 130);
    }

    /** THE VERDICT: who holds the dial and how far it is from its rule, over every rate in the city on one line (PolicyScreen.rateLine()). */
    private VBox verdictCard() {
        Verdict v = verdict();
        PolicyScreen policy = ui.policyScreen;
        double rate = ui.game.getDebtManager().getPolicyRate(), want = policy.staged("policy", rate);
        String ink = Danger.NONE.equals(v.tone()) ? Palette.TEXT_HEAD : v.tone();
        Label title = Kept.label(v.head());
        title.setWrapText(true);
        title.setMinWidth(0);
        title.setStyle(Palette.strong(Palette.SIZE_HEADING, ink));
        HBox.setHgrow(title, Priority.ALWAYS);
        HBox top = Kept.row(Palette.GAP, title, Kept.scope("tag", () -> chip(v.tag(), Danger.NONE.equals(v.tone()) ? Palette.TEXT_LABEL : v.tone())));
        top.setAlignment(Pos.CENTER_LEFT);
        VBox c = Kept.column(8, top, words(v.says(), Palette.SIZE_BODY, Palette.TEXT_LABEL),
                Kept.scope("line", () -> rateLine(rate, want, Math.abs(want - rate) > 1e-12)));
        c.setMaxWidth(Double.MAX_VALUE);
        c.setStyle(BankScreen.actionStyle(Danger.NONE.equals(v.tone()) ? Palette.MONEY : v.tone()));
        return c;
    }

    /**
     * WHAT THE MARKET EXPECTS OF THE DIAL (Finances' expectCard(), moved here): the dial today and where it expects it in a year, in five and at
     * last, as four bars; the rule's own rate; and what that says. Docked beside the panel, a card of the wide page's own column.
     */
    VBox expectDock(boolean docked) {
        DebtManager l = ui.game.getDebtManager();
        double[] at = {l.getPolicyRate(), l.expectedDialIn(12), l.expectedDialIn(60), l.settledDial()};
        String[] names = {"today", "in a year", "in five", "settles"};
        double top = 0;
        for (double v : at) top = Math.max(top, Math.abs(v));
        final double high = top;
        HBox bars = Kept.row(Palette.GAP);
        for (int i = 0; i < at.length; i++) {
            final int k = i;
            VBox bar = Kept.scope(names[k], () -> pathBar(names[k], at[k], high, k == 0));
            HBox.setHgrow(bar, Priority.ALWAYS);
            bar.setMaxWidth(Double.MAX_VALUE);
            bars.getChildren().add(bar);
        }
        String how = l.isTied()
                ? "Under the peg the market prices the dial staying tied, whoever holds it, and not coming back to the inflation rule."
                : l.ruleHoldsTheDial()
                ? "On autopilot the market prices the rule's own path: the rate closes half its gap to the rule every "
                + DebtManager.RULE_HALF_LIFE + " months, in quarter points."
                : "By hand, a dial held off the rule is expected to come back to it over about "
                + ham.citybuildersim.YieldCurve.DRIFT_MONTHS + " months.";
        return PanelPieces.dockCard(Icons.CALENDAR, Palette.WARN, "WHAT THE MARKET EXPECTS OF THE DIAL",
                Kept.scope("info", () -> infoButton(FinancesScreen.EXPECT_INFO, true)), docked, bars,
                cardLine(l.isTied() ? "Tied: the US's rate and the spread" : "The rule, at today's inflation", pct2(l.ruleNow()), null),
                FinancesScreen.flag(FinancesScreen.expectWords(l, ui.game.getCredibility()), Palette.RAISED), muted(how));
    }

    /** One of the path's four bars: the rate over a column as tall as it is against the tallest, and when it is. */
    private static VBox pathBar(String name, double value, double top, boolean today) {
        double h = top > 0 ? Math.max(2, Math.abs(value) / top * 46) : 2;
        Region bar = Kept.region();
        bar.setMinHeight(h);
        bar.setPrefHeight(h);
        bar.setMaxHeight(h);
        bar.setStyle("-fx-background-color: " + (today ? Palette.TEXT_HEAD : Palette.WARN) + "; -fx-background-radius: 3 3 0 0;");
        VBox c = Kept.column(3, figure(pct2(value), Palette.SIZE_LABEL + 1, Palette.TEXT_HEAD), bar, muted(name));
        c.setAlignment(Pos.BOTTOM_CENTER);
        return c;
    }

    /**
     * CURRENCY REFORM (Policy's, moved here): a new unit worth a round number of the old, as a row with its confirm. Prices since founding against
     * where a reform unlocks; the factors on offer; and, once one is picked - staged as Policy stages it - what a figure of the city's would read
     * after it, struck by Game.afterReform(), and the button that issues it through Game.reformCurrency(), the call Policy's makes.
     */
    VBox reformCard() {
        PolicyScreen policy = ui.policyScreen;
        Game g = ui.game;
        Denomination unit = g.getDenomination();
        double index = g.getPriceIndex().getIndex();
        VBox c = card(cardHead(Icons.BANKNOTE, Palette.MONEY, "CURRENCY REFORM", policy.reformInfo(), null), line(firstWords(policy.reformInfo())),
                cardLine("Prices since founding", String.format("%s of %s", Formats.times(index), Formats.times(Denomination.UNLOCK_AT)), null),
                bulletBar(index, Denomination.UNLOCK_AT, Palette.MONEY, 0, "prices since founding, against where a reform unlocks"));
        if (!g.canReformCurrency()) {
            String reason = unit.getUnit() >= Denomination.MAX_UNIT
                    ? "The currency unit has reached its maximum. Further reform is unavailable."
                    : !unit.roomForReform() ? "Even the smallest reform would exceed the currency limit."
                    : String.format("Not yet: at %.0f times founding prices this becomes available, and until then "
                            + "a reform would be a change of units nobody asked for.", Denomination.UNLOCK_AT);
            c.getChildren().add(Kept.scope("notYet", () -> muted(reason)));
            return c;
        }
        double factor = policy.staged("reform", 0);
        double[] all = Denomination.FACTORS;
        String[] names = new String[all.length];
        for (int i = 0; i < all.length; i++) {
            names[i] = factorWords(all[i]);
        }
        c.getChildren().add(Kept.scope("factors", () -> choiceOf(names, pickedAt(all, factor), i -> {
            policy.stage("reform", all[i]);
            again();
        }, null, i -> !unit.canLop(all[i]))));
        if (factor <= 0) {
            c.getChildren().add(Kept.scope("pick one", () -> muted("Pick how many of today's " + g.getCurrency().plural() + " one new one should be worth. "
                    + "Nothing happens until you do.")));
            return c;
        }
        var shops = g.getSectors().retail();
        var landlords = g.getSectors().realEstate();
        var labour = g.getLabourMarket();
        var fx = g.getForeignAccounts();
        List<Node> tags = List.of(
                Kept.scope("shelf", () -> PolicyScreen.priceTag("A unit on the shelf", unitPrice(shops.getStoreSellPrice()),
                        unitPrice(Game.afterReform(shops.getStoreSellPrice(), factor)))),
                Kept.scope("rent", () -> PolicyScreen.priceTag("Rent, per person housed", unitPrice(landlords.getRentPrice()),
                        unitPrice(Game.afterReform(landlords.getRentPrice(), factor)))),
                Kept.scope("wage", () -> PolicyScreen.priceTag("The minimum wage", unitPrice(labour.cashMinimumWage()),
                        unitPrice(Game.afterReform(labour.cashMinimumWage(), factor)))),
                Kept.scope("cash", () -> PolicyScreen.priceTag("The city's cash", money(g.getCash()), money(Game.afterReform(g.getCash(), factor)))),
                // A RATE, NOT A SUM: local money per US dollar, so the reform divides it, as a price is.
                Kept.scope("dollar", () -> PolicyScreen.priceTag("US$1 costs", fxRate(g.getMoneyReform().shownLocalPerUsd(fx.getRate())), fxRate(g.getMoneyReform().shownLocalPerUsd(Game.afterReform(fx.getRate(), factor))))));
        int across = ui.narrowNow() ? 2 : 3;
        GridPane grid = equalColumns(across, 8);
        for (int i = 0; i < tags.size(); i++) grid.add(tags.get(i), i % across, i / across);
        c.getChildren().add(Kept.scope("tags", () -> grid));
        c.getChildren().add(Kept.scope("one", () -> muted(String.format("One new one is %,.0f of today's. Nothing happens until you confirm.", factor))));
        String now = unit.name(g.getCurrency()), then = PolicyScreen.afterName(unit, factor, g.getCurrency());
        int drawn = g.moneyEpoch();   // the factor is this money's: a reform since, or a press taken before one, issues nothing (REV-CUR1 delta 5, 3)
        c.getChildren().add(Kept.scope("foot", () -> {
            Pieces.ActionButton go = actionButton(Icons.BANKNOTE, Palette.MONEY, ACTION_TALL,
                    new Press(Look.GO, "Issue the new " + g.getCurrency().name(),
                            "the " + now + " becomes the " + then + ": one for " + String.format("%,.0f", factor)),
                    () -> {
                        if (g.reformCurrency(factor, Kept.pressedIn(drawn))) {
                            GameLog.note(String.format("Currency reform: one new %s for %,.0f old ones.", g.getCurrency().name(), factor));
                        } else {
                            policy.dropProposal();   // refused: nothing moved, and the proposal goes
                        }
                        // Issued, the window counts what else was staged (a rate) as it drops it, so the one line says so (REV-CUR1 delta 7, 11).
                        ui.redraw();
                    });
            go.setMaxWidth(420);
            Pieces.ActionButton no = actionButton(Icons.CLOSE, Palette.TEXT_LABEL, ACTION_INLINE,
                    new Press(Look.CHOOSE, "Leave it as it is", null), () -> { policy.dropProposal(); ui.redraw(); });
            no.setMaxWidth(200);
            HBox foot = Kept.row(10, go, no);
            foot.setAlignment(Pos.CENTER_LEFT);
            return foot;
        }));
        return c;
    }

    /** A factor's chip: "1,000 to 1". */
    static String factorWords(double factor) { return String.format("%,.0f to 1", factor); }

    /** Where a factor staged stands among those offered, or -1 for none. */
    private static int pickedAt(double[] all, double factor) {
        for (int i = 0; i < all.length; i++) if (all[i] == factor) return i;
        return -1;
    }

    /* =====================================================================
       THE POLICY RATE
       ===================================================================== */

    /**
     * What the rule in force wants of the rate: the inflation rule's, or in a band whose rule aims at the currency or at both, that one's
     * (DebtManager.currencyRate(), mixRate()). NaN where none is in force - a rate tied to another's - or before a year of prices.
     */
    double wanted(DebtManager market, boolean known) {
        if (market.isTied()) return Double.NaN;
        ForeignAccounts fx = ui.game.getForeignAccounts();
        double core = ui.game.getPriceIndex().ruleInflation();
        if (bandAim(market) == DebtManager.Aim.CURRENCY) return market.currencyRate(fx.currencyGap());
        if (!known) return Double.NaN;
        return bandAim(market) == DebtManager.Aim.MIX ? market.mixRate(core, fx.currencyGap()) : market.ruleRate(core);
    }

    /** What the rule aims at where that is not prices alone: the currency or both, in a band, in the rule's hand; null elsewhere. */
    private DebtManager.Aim bandAim(DebtManager market) {
        boolean band = market.isAutopilot() && ui.game.getForeignAccounts().getRegime() == ForeignAccounts.Regime.BAND;
        return band && (market.getAim() == DebtManager.Aim.CURRENCY || market.getAim() == DebtManager.Aim.MIX) ? market.getAim() : null;
    }

    /**
     * What the rule in force wants, where the dial stops, who holds what and the inflation it answers: the key fact, in figures. A rate tied
     * to another's has no rule and no dial: who holds it, and the inflation.
     */
    List<PanelPieces.Figure> rateFigures() {
        DebtManager market = ui.game.getDebtManager();
        PriceIndex px = ui.game.getPriceIndex();
        double target = market.getInflationTarget(), rate = market.getPolicyRate();
        boolean known = px.hasRate(), tied = market.isTied();
        double core = px.ruleInflation(), rule = wanted(market, known);
        DebtManager.Aim aim = bandAim(market);
        boolean answers = !Double.isNaN(rule), past = answers && Danger.pastTheDial(rule);
        double stops = !answers ? Double.NaN : Math.max(DebtManager.MIN_POLICY_RATE, Math.min(DebtManager.MAX_POLICY_RATE, rule));
        List<PanelPieces.Figure> out = new ArrayList<>();
        if (!tied) {
            out.add(PanelPieces.Figure.of("The rule wants", answers ? ratePct(rule) : "—", past ? Palette.WARN : Danger.NONE,
                    !answers ? "a year of prices first" : aim == DebtManager.Aim.CURRENCY ? "for the currency"
                            : aim == DebtManager.Aim.MIX ? "prices and the currency" : "it reads " + ratePct(core))
                    .to(!answers ? "The rule reads a year of inflation, and there is not yet a year of prices to read."
                            : aim == null ? market.adviceReason(core) : "The rule aims at " + aimed(aim) + " in this band.", null));
            if (past) out.add(PanelPieces.Figure.of("The dial stops at", pct2(stops), Danger.NONE, rule < stops ? "its least" : "its most"));
        }
        out.add(PanelPieces.Figure.of(holder(market), pct2(rate), Danger.NONE,
                tied ? "no dial" : !answers ? "a year" : Math.abs(rate - stops) < RATE_STEP / 2 ? "as the rule says"
                        : points(rate - stops) + (past ? " from there" : " from it")));
        out.add(PanelPieces.Figure.of("Inflation", known ? ratePct(px.inflation()) : "—",
                Danger.inflation(px, target), "aims at " + DebtManager.targetWords(target)));
        return CentralBankScreen.capitals(out);
    }

    /** Who holds the rate, over the rate: "You hold", "The rule holds", "The peg holds", "Gold holds". */
    String holder(DebtManager market) {
        if (market.isTied()) return ui.game.getForeignAccounts().getRegime() == ForeignAccounts.Regime.GOLD ? "Gold holds" : "The peg holds";
        return market.isAutopilot() ? "The rule holds" : "You hold";
    }

    /**
     * A rate with no slider: whose hand it is in, and whose the spread over the money it is tied to is - as the model strikes it
     * (DebtManager.tiedRate() under a peg, where an aim at prices or gold leaves the player's spread; goldRate() under gold, untied while
     * the rule aims at prices).
     */
    static String handWords(DebtManager market, boolean gold) {
        if (!market.isAutopilot()) return "In your hand: the spread is yours.";
        DebtManager.Aim aim = market.getAim();
        String rules = "In the rule's hand, aiming at " + aimed(aim);
        if (!spreadIsTheRules(market, gold)) return gold ? rules + ": it sets the rate. In your hand gold ties it, and the spread is yours."
                : rules + ", which sets no spread under a peg: the spread is yours.";
        return rules + ": it sets the spread, from " + (aim == DebtManager.Aim.GOLD ? "the gold cover." : "the currency's distance from its target.");
    }

    /** What the rule aims at, inside a sentence. */
    private static String aimed(DebtManager.Aim aim) {
        return switch (aim) {
            case INFLATION -> "prices";
            case CURRENCY -> "the currency";
            case MIX -> "both prices and the currency";
            case GOLD -> "the gold";
        };
    }

    /** Whether the rule sets the spread of a tied rate: an aim at the currency or both, or at gold while the city is on it. */
    private static boolean spreadIsTheRules(DebtManager market, boolean gold) {
        DebtManager.Aim aim = market.getAim();
        return market.isAutopilot() && aim != DebtManager.Aim.INFLATION && (gold || aim != DebtManager.Aim.GOLD);
    }

    /**
     * The rate: what the rule wants in figures, who holds it, the slider. Tied to another's rate (a peg, gold) there is no slider: the
     * currency sets it. Nor on gold while the rule aims at prices, the one case gold leaves it untied: a rate picked there would take it
     * from the rule, and gold would tie it at the next month's top.
     */
    VBox rateCard() {
        DebtManager market = ui.game.getDebtManager();
        PriceIndex px = ui.game.getPriceIndex();
        PolicyScreen policy = ui.policyScreen;
        double rate = market.getPolicyRate();
        Node figures = Kept.scope("figures", () -> PanelPieces.figures(rateFigures()));
        ForeignAccounts fx = ui.game.getForeignAccounts();
        boolean gold = fx.getRegime() == ForeignAccounts.Regime.GOLD, shut = market.isTied() || gold;
        Node hand = Kept.scope("hand", () -> choice(shut ? new String[] {YOURS, RULES} : new String[] {YOU, RULE}, market.isAutopilot() ? 1 : 0, i -> {
            market.setAutopilot(i == 1);
            again();
        }, PolicyScreen.HAND_INFO));
        if (shut) {
            double tied = policy.tiedNow(market, fx);
            double spread = spreadIsTheRules(market, gold) ? tied - market.tieRate() : market.getPegSpread();
            return Kept.scope("tied", () -> card(cardHead(Icons.BANK, Palette.MONEY, "THE POLICY RATE", policy.rateInfo(), null), figures,
                    line(market.isTied() ? "No dial: it is tied to " + PolicyScreen.tieOwner(fx) + " rate, " + policy.tiedWords(tied, spread, " plus ", " less ") + "."
                            : "No dial: the city is on gold, and the rule sets its rate while it aims at prices."),
                    hand, line(handWords(market, gold)), Kept.scope("door", () -> doorPill("The currency's way, below", Icons.EXCHANGE, Palette.MONEY,
                            () -> bank.openCentral(CentralBankScreen.DIALS, CURRENCY)))));
        }
        double want = policy.staged("policy", rate);
        Ladder ladder = policy.ownLadder("policy", rate,
                Ladder.dimensionless(DebtManager.MIN_POLICY_RATE, DebtManager.MAX_POLICY_RATE, RATE_STEP), Money::pct2);
        // REV-UX12A: the mark is what the rule in force wants (wanted()), where the dial stops it, as the figures above say it.
        double wants = wanted(market, px.hasRate());
        if (!Double.isNaN(wants)) ladder.marks(new double[] {Math.max(DebtManager.MIN_POLICY_RATE, Math.min(DebtManager.MAX_POLICY_RATE, wants))}, new String[] {"rule"});
        return Levers.dialCard(new Levers.DialCard(Icons.BANK, Palette.MONEY, "THE POLICY RATE", policy.rateInfo(), null, null,
                List.of(figures, hand), ladder, want, policy.dialEffects(rate), "It reprices no bond already sold.", PolicyScreen.REPRICE_INFO,
                policy.currencyFootThen("Set the policy rate to " + pct2(want), () -> market.takeTheDial(want), this::again, "policy")), LADDER, true);
    }

    /* =====================================================================
       THE TARGET, AND HOW STRICTLY IT IS HELD
       ===================================================================== */

    /** The target's (i). */
    static final String TARGET_INFO = "The rate of rise the city holds prices to. The rule aims the policy rate at it, people expect it as far "
            + "as they trust the bank, and trust is judged on it: inflation smoothed over a year, within " + share1(Expectations.TOLERANCE)
            + " counting as on target.";

    /** The target: a slider by half points, and what the rule would set at each. */
    VBox targetCard() {
        DebtManager market = ui.game.getDebtManager();
        PriceIndex px = ui.game.getPriceIndex();
        double target = market.getInflationTarget();
        boolean known = px.hasRate();
        double core = px.ruleInflation();
        Ladder ladder = Ladder.dimensionless(DebtManager.MIN_INFLATION_TARGET, DebtManager.MAX_INFLATION_TARGET, PolicyScreen.TARGET_STEP)
                .readBy(DebtManager::targetWords)
                .current(target)
                .appliesAtOnce(v -> {
                    market.setInflationTarget(PolicyScreen.halfPoint(v));
                    again();
                });
        DoubleFunction<List<Effect>> effects = v -> {
            List<Effect> out = new ArrayList<>();
            if (known) out.add(Effect.of("The rule would want, at this inflation", market.ruleRate(core, target), market.ruleRate(core, v), Money::pct2).delta(Money::points));
            out.add(Effect.of(known ? "...and on target" : "The rule would want, on target", market.ruleRate(target, target), market.ruleRate(v, v), Money::pct2).delta(Money::points));
            return out;
        };
        return Levers.dialCard(new Levers.DialCard(Icons.FLAME, Palette.MONEY, "THE INFLATION TARGET", TARGET_INFO,
                null, null, null, ladder, target, effects, null, null, null), LADDER, true);
    }

    /** How strictly: five steps, chips - a choice of five is not a slider. */
    VBox strictCard() {
        DebtManager market = ui.game.getDebtManager();
        DebtManager.Strictness now = market.getStrictness();
        DebtManager.Strictness[] all = DebtManager.Strictness.values();
        String[] names = new String[all.length];
        for (int i = 0; i < all.length; i++) names[i] = all[i].words;
        Node chips = Kept.scope("chips", () -> choice(names, now.ordinal(), i -> {
            market.setStrictness(all[i]);
            again();
        }, null));
        return card(cardHead(Icons.POLICY, Palette.MONEY, "HOW STRICTLY IT IS HELD", PolicyScreen.strictInfo(), null), chips,
                line(PolicyScreen.strictWords(PolicyPreview.ruleAt(ui.game, now))));
    }

    /* =====================================================================
       ITS HOLDINGS, AND THE TREASURY'S ADVANCES
       ===================================================================== */

    /** The share of the term paper it aims at: a slider by tenths. */
    VBox holdingsCard() {
        DebtManager market = ui.game.getDebtManager();
        CentralBank cb = ui.game.getCentralBank();
        PolicyScreen policy = ui.policyScreen;
        Ladder ladder = Ladder.dimensionless(0, CentralBank.MAX_QE_SHARE, PolicyScreen.HOLDINGS_STEP).readBy(CentralDials::exactShare)
                .current(cb.getTargetShare())
                .appliesAtOnce(v -> {
                    cb.setTargetShare(Math.round(v * 100) / 100.0);
                    again();
                });
        List<Node> extras = new ArrayList<>();
        Game.HoldingsPlan plan = ui.game.holdingsPlan();
        if (plan.movesTheBank()) extras.add(Kept.scope("bank", () -> words(policy.holdingsBankWords(plan), Palette.SIZE_LABEL + 1, Palette.TEXT_LABEL)));
        return Levers.dialCard(new Levers.DialCard(Icons.SAFE, Palette.MONEY, "ITS SHARE OF THE TERM PAPER", policy.holdingsInfo() + " " + PolicyScreen.QE_LINE,
                null, cb.getPaperHeld() > 0 ? "holds " + m(cb.getPaperHeld()) + ", " + share1(market.centralBankShareOfTerm()) + " of it" : "holds none now",
                extras, ladder, cb.getTargetShare(), policy.holdingsEffects(), null, null, null), LADDER, true);
    }

    /** How far it advances the treasury: a slider by months. At the ceiling the next advance is refused, in red. */
    VBox advancesCard() {
        CentralBank cb = ui.game.getCentralBank();
        Ladder ladder = Ladder.dimensionless(0, CentralBank.MAX_ADVANCES_CEILING, PolicyScreen.CEILING_STEP).readBy(CentralDials::exactMonths)
                .current(cb.getAdvancesCeilingMonths())
                .appliesAtOnce(v -> {
                    cb.setAdvancesCeilingMonths(v);
                    again();
                });
        double used = CentralBankStatements.ceilingUsed(cb);
        List<Node> owed = something(cb.getAdvancesToTreasury()) ? List.of(Kept.scope("owed", () -> cardLine("The treasury owes it"
                + (Double.isNaN(used) ? "" : ", " + share1(used) + " of the ceiling"), m(cb.getAdvancesToTreasury()), Danger.advances(cb)))) : List.of();
        return Levers.dialCard(new Levers.DialCard(Icons.BANKNOTE, Palette.MONEY, "HOW FAR IT ADVANCES THE TREASURY", PolicyScreen.CEILING_INFO,
                null, "months of revenue: a ceiling of " + m(cb.ceiling()), owed, ladder,
                cb.getAdvancesCeilingMonths(), ui.policyScreen.ceilingEffects(), null, null, null), LADDER, true);
    }

    /* =====================================================================
       THE CURRENCY
       ===================================================================== */

    /** How the currency is set: the five ways as chips, what the one picked does, and its Apply. Its peg, band or par is set on Policy once it is in force. */
    VBox currencyCard() {
        ForeignAccounts fx = ui.game.getForeignAccounts();
        PolicyScreen policy = ui.policyScreen;
        ForeignAccounts.Regime now = fx.getRegime(), want = policy.stagedRegime(now);
        ForeignAccounts.Regime[] all = ForeignAccounts.Regime.values();
        String[] names = new String[all.length];
        for (int i = 0; i < all.length; i++) names[i] = all[i].words;
        Node chips = Kept.scope("chips", () -> choiceOf(names, want.ordinal(), i -> {
            policy.dropForOther(now, all[i]);
            if (all[i] == now) policy.unstage(PolicyScreen.XR_REGIME); else policy.stage(PolicyScreen.XR_REGIME, i);
            again();
        }, null, i -> !open(fx, now, all[i])));
        VBox c = card(cardHead(Icons.EXCHANGE, Palette.MONEY, "HOW THE CURRENCY IS SET", policy.regimeInfo(), null), chips,
                line(want == now ? policy.regimeNow(fx) : policy.regimeEntering(fx, want)));
        if (!open(fx, now, ForeignAccounts.Regime.GOLD)) {
            c.getChildren().add(Kept.scope("no gold", () -> words("Gold has no price this month, so it cannot be entered.", Palette.SIZE_LABEL, Palette.TEXT_MUTED)));
        }
        String thin = want == now ? null : policy.thinVaultWords(fx, want);
        if (thin != null) c.getChildren().add(Kept.scope("thin", () -> words(thin, Palette.SIZE_LABEL + 1, Palette.WARN)));
        c.getChildren().addAll(policy.regimeFoot(fx, now, want, this::again));
        // The five ways are this card's; a peg's rate, a band's edges and the gold's par are still set on Policy's page (UX19D moves them), once the way is in force.
        c.getChildren().add(Kept.scope("door", () -> doorPill("Its peg, band or par, on Policy", Icons.EXCHANGE, Palette.MONEY,
                () -> bank.openPolicy("Money", "The currency"))));
        return c;
    }

    /** Whether a way can be entered this month: gold only while it has a price, or is in force (the model's setRegime refuses it otherwise). */
    static boolean open(ForeignAccounts fx, ForeignAccounts.Regime now, ForeignAccounts.Regime r) {
        return r != ForeignAccounts.Regime.GOLD || r == now || PolicyScreen.goldPriced(fx);
    }

    /* =====================================================================
       THE RULES IT SETS
       ===================================================================== */

    /** The rules for its holdings (CBK2): its pace, how it shrinks, its auction share - closed while the law is - and the law. */
    VBox holdingsRules(boolean narrow) {
        HoldingsRules rules = ui.game.getCentralBank().holdingsRules();
        List<Node> rows = new ArrayList<>();
        for (HoldingsRules.Dial d : HoldingsRules.Dial.values()) {
            rows.add(Kept.scope(d, () -> {
                if (isSwitch(d)) {
                    return rule(d.label, d.explanation, choice(new String[] {HoldingsRules.reading(d, d.min), HoldingsRules.reading(d, d.max)},
                            rules.get(d) >= d.max ? 1 : 0, i -> {
                                rules.set(d, i == 1 ? d.max : d.min);
                                again();
                            }, null), null);
                }
                boolean shut = d == HoldingsRules.Dial.AUCTION_SHARE && !rules.directPurchasesAllowed();
                return rule(d.label, d.explanation, Ladder.dimensionless(d.min, d.max, d.step)
                        .readBy(v -> HoldingsRules.reading(d, v)).stepReads(Money::pct2)
                        .current(rules.get(d)).greyed(shut)
                        .appliesAtOnce(v -> {
                            rules.set(d, v);
                            again();
                        }).wide(LADDER).build(), shut ? "Closed while the law forbids direct purchases." : null);
            }));
        }
        VBox all = Kept.column(PanelPieces.GAP, PanelPieces.heading("ITS HOLDINGS' RULES", null, null), columns(narrow, rows));
        all.getChildren().add(Kept.scope("financing", () -> words(HoldingsRulesPane.financingLine(ui.game), Palette.SIZE_LABEL, Palette.TEXT_LABEL)));
        return all;
    }

    /** Whether a dial has two settings only, and is chips: how it shrinks, and the law. */
    static boolean isSwitch(HoldingsRules.Dial d) { return d == HoldingsRules.Dial.QT_MODE || d == HoldingsRules.Dial.DIRECT_PURCHASES; }

    /** The rules it sets the commercial bank (CBK3), each a slider. */
    VBox bankRules(boolean narrow) {
        BankRules rules = ui.game.getBank().rules();
        List<Node> rows = new ArrayList<>();
        for (BankRules.Dial d : BankRules.Dial.values()) {
            rows.add(Kept.scope(d, () -> rule(d.label, d.explanation, Ladder.dimensionless(d.min, d.max, d.step)
                    .readBy(v -> BankRules.reading(d, v))
                    .current(rules.get(d))
                    .appliesAtOnce(v -> {
                        rules.set(d, v);
                        again();
                    }).wide(LADDER).build(), null)));
        }
        return Kept.column(PanelPieces.GAP, PanelPieces.heading("THE COMMERCIAL BANK'S RULES", null, null), columns(narrow, rows));
    }

    /** One rule: its name with what it does behind the (i), its control, and what refuses it (null: nothing). */
    private static VBox rule(String name, String info, Node control, String refused) {
        VBox c = card(Kept.scope("head", () -> sectionHead(name, info, null)), control);
        if (refused != null) c.getChildren().add(Kept.scope("refused", () -> words(refused, Palette.SIZE_LABEL, Palette.WARN)));
        return c;
    }

    /* ----- the pieces ----- */

    /** What a set does once it is the model's: the page drawn again, its scroll where it is. */
    private void again() { ui.redraw(); }

    /** A choice of a few: chips, the one in force lit, with its (i) after them (null: none). */
    private static FlowPane choice(String[] names, int now, java.util.function.IntConsumer pick, String info) {
        return choiceOf(names, now, pick, info, i -> false);
    }

    /** ...some of them shut this month: dimmed, and a press on one does nothing. */
    private static FlowPane choiceOf(String[] names, int now, java.util.function.IntConsumer pick, String info, java.util.function.IntPredicate shut) {
        FlowPane flow = Kept.flow(6, 6);
        for (int i = 0; i < names.length; i++) {
            final int at = i;
            final boolean closed = shut.test(i);
            flow.getChildren().add(Kept.scope(names[i], () -> {
                javafx.scene.control.Label chip = stepChip(names[at], () -> { if (at != now && !closed) pick.accept(at); }, at != now, at == now, null, Palette.SIZE_LABEL);
                Kept.give(chip.opacityProperty(), closed ? .45 : 1);
                return chip;
            }));
        }
        if (info != null) flow.getChildren().add(Kept.scope("info", () -> infoButton(info, true)));
        return flow;
    }

    /** A share in as few places as say it, one at most: "20%", "12.5%". */
    static String exactShare(double share) { return DebtManager.targetWords(share); }

    /** Months in as few places as say them, one at most: "6 months", "7.5 months". */
    static String exactMonths(double months) {
        return Math.abs(months - Math.rint(months)) < 1e-9 ? PolicyScreen.monthsWords(months) : String.format("%.1f months", months);
    }
}
