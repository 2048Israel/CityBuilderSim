# CreditRulesPane.java - 77 lines · 4 methods · 0 constants · interface

`ham/citybuildersim/ui/CreditRulesPane.java` - generated 2026-12-11 by CodeMap; line numbers are as of that run.

> The city's rules for lending to households on Policy's Bank rules page,
> beside the banking rules and the holdings': the card's rate cap and its
> minimum payment, then the home loan's stress test, GDS, TDS, minimum down
> payment and amortization, each set at once; under each group, what the
> rules make of a card and of a first home today (PolicyPreview.creditAt()).
> Last, under its own heading, what the bank keeps of the loans it sells (LP1).
> WHY (HO4): HC1 and HO1 built both on Canada's rules as constants the player
> could not move. BankRulesPane's shape (CBK3): Kept keeps the nodes and
> Ladder the player's thumb when a month redraws the page.

**Uses:** [Palette](Palette.md) (13), [CreditRules](CreditRules.md) (10), [PolicyScreen](PolicyScreen.md) (9), [Money](Money.md) (6), [Kept](Kept.md) (5), [Ladder](Ladder.md) (4), [PolicyPreview](PolicyPreview.md) (4), [Game](Game.md) (3)

**Used by (1):** [PolicyScreen](PolicyScreen.md)

## Methods, in file order

| line | len | member | says |
|---:|---:|---|---|
| 20 | 58 | **type** `final class CreditRulesPane` | The city's rules for lending to households on Policy's Bank rules page, beside the banking rules and the holdings': the card's rate cap and its minimum payment, then the home loan's stress test, GDS, TDS, minimum down... |
| 21 | 30 | `static VBox build(Game game, Runnable redraw)` |  |
| 53 | 5 | `static String cardLine(Game game)` | One plain line: the card's rate today for a holder who owes nothing, and the share of a balance its minimum asks a month. |
| 60 | 9 | `static String homeLine(Game game)` | ...and what a first home asks today: the least down, its insurance, the rate it is tested at and the largest loan the tests pass. |
| 71 | 6 | `static Ladder ladder(CreditRules rules, CreditRules.Dial dial, Runnable redraw, double wide)` | One rule's Ladder as build() makes it, set at once, its ends, step and reading the dial's (UX23: Credit draws each rule on a track, and the Ladder is the knob). |

