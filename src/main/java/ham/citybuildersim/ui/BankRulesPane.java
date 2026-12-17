package ham.citybuildersim.ui;

import ham.citybuildersim.BankRules;

/**
 * A saved banking rule's knob: one Ladder, set at once, its ends, step and reading the dial's.
 * WHY (CBK3): two screens must set one rule, with Kept retaining the nodes
 * and Ladder retaining the player's thumb when a month redraws the page. Its
 * page of every rule as a card (build) went with UX23, when Policy › Credit
 * drew each rule on a track with this Ladder as its knob.
 */
final class BankRulesPane {

    /** One rule's Ladder, set at once, its ends, step and reading the dial's (UX23: Credit draws each rule on a track, and the Ladder is the knob). */
    static Ladder ladder(BankRules rules, BankRules.Dial dial, Runnable redraw, double wide) {
        return Ladder.dimensionless(dial.min, dial.max, dial.step).readBy(v -> BankRules.reading(dial, v))
                .current(rules.get(dial))
                .appliesAtOnce(v -> { rules.set(dial, v); redraw.run(); })
                .wide(wide);
    }
}
