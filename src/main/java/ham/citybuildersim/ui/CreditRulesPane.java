package ham.citybuildersim.ui;

import ham.citybuildersim.CreditRules;
import ham.citybuildersim.Game;
import ham.citybuildersim.PolicyPreview;
import java.util.Locale;
import javafx.scene.layout.VBox;

/**
 * The city's rules for lending to households on Policy's Bank rules page,
 * beside the banking rules and the holdings': the card's rate cap and its
 * minimum payment, then the home loan's stress test, GDS, TDS, minimum down
 * payment and amortization, each set at once; under each group, what the
 * rules make of a card and of a first home today (PolicyPreview.creditAt()).
 * Last, under its own heading, what the bank keeps of the loans it sells (LP1).
 * WHY (HO4): HC1 and HO1 built both on Canada's rules as constants the player
 * could not move. BankRulesPane's shape (CBK3): Kept keeps the nodes and
 * Ladder the player's thumb when a month redraws the page.
 */
final class CreditRulesPane {
    static VBox build(Game game, Runnable redraw) {
        CreditRules rules = game.getBank().credit();
        VBox page = Kept.column(Palette.GAP);
        page.getChildren().add(PolicyScreen.words("LENDING TO HOUSEHOLDS · set at once",
                Palette.SIZE_LABEL + 2, Palette.TEXT));
        for (CreditRules.Dial dial : CreditRules.Dial.values()) {
            // What the bank keeps of the loans it sells is its own line, after the home loan's terms and not one of them (LP1).
            if (dial == CreditRules.Dial.RETENTION)
                page.getChildren().add(Kept.scope("head:sold", () -> PolicyScreen.words("LOANS THE BANK SELLS · set at once",
                        Palette.SIZE_LABEL + 2, Palette.TEXT)));
            page.getChildren().add(Kept.scope(dial, () -> {
                Ladder ladder = Ladder.dimensionless(dial.min, dial.max, dial.step).readBy(v -> CreditRules.reading(dial, v))
                        .current(rules.get(dial))
                        .appliesAtOnce(v -> { rules.set(dial, v); redraw.run(); })
                        .wide(420);
                return PolicyScreen.card(
                        PolicyScreen.words(dial.label, Palette.SIZE_LABEL + 1, Palette.TEXT),
                        ladder.build(),
                        PolicyScreen.words(dial.explanation, Palette.SIZE_LABEL, Palette.TEXT_LABEL));
            }));
            // What the card's two rules make of a card, and the loan's five of a first home: the model's figures at the rules in force.
            if (dial == CreditRules.Dial.CARD_MINIMUM)
                page.getChildren().add(Kept.scope("credit card line", () -> PolicyScreen.words(cardLine(game),
                        Palette.SIZE_LABEL, Palette.TEXT_LABEL)));
            if (dial == CreditRules.Dial.AMORTIZATION)
                page.getChildren().add(Kept.scope("credit home line", () -> PolicyScreen.words(homeLine(game),
                        Palette.SIZE_LABEL, Palette.TEXT_LABEL)));
        }
        return page;
    }

    /** One plain line: the card's rate today for a holder who owes nothing, and the share of a balance its minimum asks a month. */
    static String cardLine(Game game) {
        PolicyPreview.Credit c = PolicyPreview.creditAt(game, game.getBank().credit());
        return "A card costs " + Money.pct2(c.cardRate()) + " a year today, more for a holder deep in debt up to the cap, and its minimum asks "
                + Money.pct2(c.minimumShare()) + " of the balance a month.";
    }

    /** ...and what a first home asks today: the least down, its insurance, the rate it is tested at and the largest loan the tests pass. */
    static String homeLine(Game game) {
        PolicyPreview.Credit c = PolicyPreview.creditAt(game, game.getBank().credit());
        String insurance = c.insured() ? ", insured by the city for " + Money.pct2(c.premium()) + " of the loan" : ", not insured";
        return "A first home today: " + PolicyScreen.pct0(c.down()) + " down" + insurance + ", "
                + Money.pct2(c.cashAtClosing()) + " of the price in cash at closing with the transfer tax. Posted at "
                + Money.pct2(c.mortgageRate()) + ", tested at " + Money.pct2(c.stressRate()) + ": the largest loan the tests pass is "
                + String.format(Locale.ROOT, "%.1f", c.loanToIncome()) + " years' gross income, before the home's tax, heat and fees; other debts may take "
                + PolicyScreen.pct0(c.tdsRoom()) + " of gross income before they cut it.";
    }

    /** One rule's Ladder as build() makes it, set at once, its ends, step and reading the dial's (UX23: Credit draws each rule on a track, and the Ladder is the knob). */
    static Ladder ladder(CreditRules rules, CreditRules.Dial dial, Runnable redraw, double wide) {
        return Ladder.dimensionless(dial.min, dial.max, dial.step).readBy(v -> CreditRules.reading(dial, v))
                .current(rules.get(dial))
                .appliesAtOnce(v -> { rules.set(dial, v); redraw.run(); })
                .wide(wide);
    }
}
