# CreditRulesPane.java - 64 lines · 3 methods · 0 constants · interface

`ham/citybuildersim/ui/CreditRulesPane.java` - generated 2026-12-05 by CodeMap; line numbers are as of that run.

> The city's rules for lending to households on Policy's Bank rules page,
> beside the banking rules and the holdings': the card's rate cap and its
> minimum payment, then the home loan's stress test, GDS, TDS, minimum down
> payment and amortization, each set at once; under each group, what the
> rules make of a card and of a first home today (PolicyPreview.creditAt()).
> WHY (HO4): HC1 and HO1 built both on Canada's rules as constants the player
> could not move. BankRulesPane's shape (CBK3): Kept keeps the nodes and
> Ladder the player's thumb when a month redraws the page.

**Uses:** [Palette](Palette.md) (11), [PolicyScreen](PolicyScreen.md) (8), [CreditRules](CreditRules.md) (6), [Money](Money.md) (6), [Kept](Kept.md) (4), [PolicyPreview](PolicyPreview.md) (4), [Game](Game.md) (3), [Ladder](Ladder.md) (2)

**Used by (1):** [PolicyScreen](PolicyScreen.md)

## Methods, in file order

| line | len | member | says |
|---:|---:|---|---|
| 19 | 46 | **type** `final class CreditRulesPane` | The city's rules for lending to households on Policy's Bank rules page, beside the banking rules and the holdings': the card's rate cap and its minimum payment, then the home loan's stress test, GDS, TDS, minimum down... |
| 20 | 26 | `static VBox build(Game game, Runnable redraw)` |  |
| 48 | 5 | `static String cardLine(Game game)` | One plain line: the card's rate today for a holder who owes nothing, and the share of a balance its minimum asks a month. |
| 55 | 9 | `static String homeLine(Game game)` | ...and what a first home asks today: the least down, its insurance, the rate it is tested at and the largest loan the tests pass. |

