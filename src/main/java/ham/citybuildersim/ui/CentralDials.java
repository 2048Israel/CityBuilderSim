package ham.citybuildersim.ui;

import ham.citybuildersim.BankRules;
import ham.citybuildersim.CentralBank;
import ham.citybuildersim.CentralBankStatements;
import ham.citybuildersim.DebtManager;
import ham.citybuildersim.Expectations;
import ham.citybuildersim.ForeignAccounts;
import ham.citybuildersim.Game;
import ham.citybuildersim.HoldingsRules;
import ham.citybuildersim.PolicyPreview;
import ham.citybuildersim.PriceIndex;
import ham.citybuildersim.ui.Pieces.Effect;
import java.util.ArrayList;
import java.util.List;
import java.util.function.DoubleFunction;
import javafx.scene.Node;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import static ham.citybuildersim.ui.BankScreen.card;
import static ham.citybuildersim.ui.BankScreen.cardHead;
import static ham.citybuildersim.ui.BankScreen.cardLine;
import static ham.citybuildersim.ui.BankScreen.line;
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
 */
final class CentralDials {

    /** The widths of a card's ladder, effects and figures: the panel's card, which the wide page's two columns hold too. */
    static final double LADDER = PanelPieces.CARD_WIDE;

    /** The policy rate's step: five basis points, Policy's. */
    static final double RATE_STEP = .0005;

    /** Where a door lands: the card of one dial. */
    static final String RATE = "dial:rate", TARGET = "dial:target", STRICT = "dial:strict", HOLDINGS = "dial:holdings",
            ADVANCES = "dial:advances", CURRENCY = "dial:currency", HOLDINGS_RULES = "dial:holdings rules", BANK_RULES = "dial:bank rules";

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

    /** The page: the six dials, then the two sets of rules. */
    void page(VBox p, boolean narrow) {
        List<Node> dials = new ArrayList<>();
        dials.add(target(RATE, Kept.scope("rate", this::rateCard)));
        dials.add(target(CURRENCY, Kept.scope("currency", this::currencyCard)));
        dials.add(target(TARGET, Kept.scope("target", this::targetCard)));
        dials.add(target(STRICT, Kept.scope("strict", this::strictCard)));
        dials.add(target(HOLDINGS, Kept.scope("holdings", this::holdingsCard)));
        dials.add(target(ADVANCES, Kept.scope("advances", this::advancesCard)));
        p.getChildren().add(Kept.scope("dials", () -> columns(narrow, dials)));
        p.getChildren().add(target(HOLDINGS_RULES, Kept.scope("holdings rules", () -> holdingsRules(narrow))));
        p.getChildren().add(target(BANK_RULES, Kept.scope("bank rules", () -> bankRules(narrow))));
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
       THE POLICY RATE
       ===================================================================== */

    /**
     * What the rule in force wants of the rate: the inflation rule's, or in a band whose rule aims at the currency or at both, that one's
     * (DebtManager.currencyRate(), mixRate()). NaN where none is in force - a rate tied to another's - or before a year of prices.
     */
    private double wanted(DebtManager market, boolean known) {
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
    private String holder(DebtManager market) {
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
                    hand, line(handWords(market, gold)), Kept.scope("door", () -> doorPill("The spread, on Policy", Icons.EXCHANGE, Palette.MONEY,
                            () -> bank.openPolicy("Money", "The currency")))));
        }
        double want = policy.staged("policy", rate);
        Ladder ladder = policy.ownLadder("policy", rate, DebtManager.MIN_POLICY_RATE, DebtManager.MAX_POLICY_RATE, RATE_STEP, Money::pct2);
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
        Ladder ladder = Ladder.of(DebtManager.MIN_INFLATION_TARGET, DebtManager.MAX_INFLATION_TARGET, PolicyScreen.TARGET_STEP, DebtManager::targetWords)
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
        Ladder ladder = Ladder.of(0, CentralBank.MAX_QE_SHARE, PolicyScreen.HOLDINGS_STEP, CentralDials::exactShare)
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
        Ladder ladder = Ladder.of(0, CentralBank.MAX_ADVANCES_CEILING, PolicyScreen.CEILING_STEP, CentralDials::exactMonths)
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
        c.getChildren().add(Kept.scope("door", () -> doorPill("The currency, on Policy", Icons.EXCHANGE, Palette.MONEY,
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
                return rule(d.label, d.explanation, Ladder.of(d.min, d.max, d.step, v -> HoldingsRules.reading(d, v)).stepReads(Money::pct2)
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
            rows.add(Kept.scope(d, () -> rule(d.label, d.explanation, Ladder.of(d.min, d.max, d.step, v -> BankRules.reading(d, v))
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
