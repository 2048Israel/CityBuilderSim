# PageDock.java - 103 lines · 7 methods · 1 constants · interface

`ham/citybuildersim/ui/PageDock.java` - generated 2026-12-04 by CodeMap; line numbers are as of that run.

> A page's docked cards (UX22, docs/queue/UX22.md; docs/studies/ux19/c/README.md, "the docked card"): over the map at
> the panel's right while a page of Finances, the Bank or Trade is in the panel, as Borrow's quote is (Frame.borrowDock,
> UX15) - a line of the book's ticket, the fund's rules, the bank's trading desk, the floor under the vault.
> 
> <p>WHY. A line's page and its close ticket were two pages, and the fund's rules a tab: what a page acts on was a click
> away from what it shows. Docked beside the panel, the card and the list stay in sight together, on the map's side
> the panel leaves empty. Borrow's quote had the only dock, its own; this is the same place for every other page, beside
> it (a page is never Borrow and another at once), so Frame keeps the borrow dock as it was.
> 
> <p>HOW. A page drawn in the panel calls {@link #show(String, List)} with its cards, each drawn inside a Kept scope
> keyed by the page and the card ({@code Kept.scope(page + "/" + i, ...)}), so the clock's redraw sets the month on
> the nodes on show and a card's scroll never moves; a page with nothing to dock calls {@link #hide()}. Frame.place()
> shows the box only while the screen that docked it is the one on show, in the panel. Wide, a page draws the same
> cards in its own column and docks nothing.

**Uses:** [Kept](Kept.md) (5), [Pieces](Pieces.md) (3), [UserInterface](UserInterface.md) (2), [AlertRow](AlertRow.md) (2), [BorrowScreen](BorrowScreen.md) (1), [Frame](Frame.md) (1)

**Used by (5):** [BankScreen](BankScreen.md), [FinancesBench](FinancesBench.md), [FinancesScreen](FinancesScreen.md), [Frame](Frame.md), [FundScreen](FundScreen.md)

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 32 | `PageDock.WIDTH` | `BorrowScreen.QUOTE_WIDTH` | The dock's width: the borrow quote's, so the two docks are one column over the map. |

## Fields (state)

| line | field | says |
|---:|---|---|
| 35 | `final VBox box` | The cards, one under another. |
| 38 | `final Kept.Pool pool` | Their kept nodes, between redraws. |
| 40 | `private final UserInterface ui` |  |
| 43 | `private String screen, page` | The screen whose page docked the cards (UserInterface.currentScreen), and the page's own key; null with none. |

## Methods, in file order

| line | len | member | says |
|---:|---:|---|---|
| 29 | 75 | **type** `final class PageDock` | A page's docked cards (UX22, docs/queue/UX22.md; docs/studies/ux19/c/README.md, "the docked card"): over the map at the panel's right while a page of Finances, the Bank or Trade is in the panel, as Borrow's quote is (... |
| 45 | 10 | `PageDock(UserInterface ui)` |  |
| 60 | 14 | `void show(String page, List<Supplier<Node>> cards)` | Docks a page's cards: `page` names the page (the Kept scopes' key, so another page's cards are never reused for this one), and each supplier draws one card. |
| 76 | 5 | `void hide()` | Nothing docked: the page on show has no card beside the panel. |
| 83 | 1 | `String page()` | The page whose cards are docked, or null: what a check reads. |
| 86 | 3 | `boolean showing()` | Whether the cards are on show: a page docked them, its screen is on show, and it is drawn in the panel. |
| 91 | 3 | `void place()` | Shows the box, or not: at the frame's every placing and at each show() and hide(). |
| 96 | 7 | `void forget()` | A new city: nothing kept, nothing docked. |

