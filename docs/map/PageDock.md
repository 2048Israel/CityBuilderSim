# PageDock.java - 280 lines · 18 methods · 4 constants · interface

`ham/citybuildersim/ui/PageDock.java` - generated 2026-12-15 by CodeMap; line numbers are as of that run.

> A page's docked cards (UX22, docs/queue/UX22.md; docs/studies/ux19/c/README.md, "the docked card"): over the map at
> the panel's right while a page of Finances, the Bank or Trade is in the panel, as Borrow's quote is (Frame.borrowDock,
> UX15) - a line of the book's ticket, the fund's rules, the bank's trading desk, the floor under the vault.
> 
> <p>WHY. A line's page and its close ticket were two pages, and the fund's rules a tab: what a page acts on was a click
> away from what it shows. Docked beside the panel, the card and the list stay in sight together, on the map's side
> the panel leaves empty. Borrow's quote had the only dock, its own; this is the same place for every other page, beside
> it (a page is never Borrow and another at once), so Frame keeps the borrow dock as it was. The room is the window's,
> though: at the laptop's 1536 x 864 the fund's rules card is taller than the room between the alert row and the bottom
> console, which stands over the dock's column, so a card that only grew would be squeezed (a note cut to one line) or
> run under the console with its buttons out of reach. The dock scrolls.
> 
> <p>HOW. A page drawn in the panel calls {@link #show(String, List)} with its cards, each drawn inside a Kept scope
> keyed by the page and the card ({@code Kept.scope(page + "/" + i, ...)}), so the clock's redraw sets the month on
> the nodes on show and a card's scroll never moves; a page with nothing to dock calls {@link #hide()}. Frame.place()
> shows the scroller only while the screen that docked it is the one on show, in the panel. Wide, a page draws the same
> cards in its own column and docks nothing.
> 
> <p>The cards stand in {@link #box}, a VBox that is as wide as the quote and as tall as its cards need; the stage holds
> {@link #scroller}, a transparent ScrollPane around it (fit to width, no horizontal bar, the vertical one as needed, in
> {@link #BAR} of room at the cards' right so the cards keep their width with it on). The scroller is as tall as the cards,
> or as the room from its top margin to the console's top ({@link BottomConsole#ABOVE} between; the stage's foot while the
> console is not on show), whichever is less: never taller than its cards, so the map under it stays clickable, and never
> under the console. Its height is read at the layout pass, and the room is told of at its three changes (the stage's
> height, the console put on or away, the console folded), each only when it is not the room the scroller was laid for.
> The scroll stays at its pixel through a redraw (Kept.Places holds it: the run changes with the cards, and a vvalue is a
> fraction of the run), and goes back to the top when another page docks.

**Uses:** [Kept](Kept.md) (11), [BottomConsole](BottomConsole.md) (6), [AlertRow](AlertRow.md) (3), [Pieces](Pieces.md) (3), [UserInterface](UserInterface.md) (2), [Frame](Frame.md) (2), [NeedsBar](NeedsBar.md) (2), [BorrowScreen](BorrowScreen.md) (1)

**Used by (13):** [BankScreen](BankScreen.md), [ConsoleBench](ConsoleBench.md), [ConstructionBench](ConstructionBench.md), [ConstructionScreen](ConstructionScreen.md), [FinancesBench](FinancesBench.md), [FinancesScreen](FinancesScreen.md), [Frame](Frame.md), [FundScreen](FundScreen.md), [MoneyBench](MoneyBench.md), [PanelBench](PanelBench.md), [PeopleScreen](PeopleScreen.md), [PolicyBench](PolicyBench.md), [PolicyScreen](PolicyScreen.md)

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 46 | `PageDock.WIDTH` | `BorrowScreen.QUOTE_WIDTH` | The dock's width: the borrow quote's, so the two docks are one column over the map. |
| 49 | `PageDock.BAR` | `16` | The room the scroller keeps at the cards' right for its vertical bar, so the cards are as wide with the bar as without. |
| 52 | `PageDock.FOOT` | `12` | The gap between the dock and the stage's foot where no console stands there. |
| 55 | `PageDock.TOP` | `AlertRow.TOP + AlertRow.MARK + 10` | The dock's top margin: under the alert row. |

## Fields (state)

| line | field | says |
|---:|---|---|
| 58 | `final VBox box` | The cards, one under another. |
| 61 | `final ScrollPane scroller` | What the stage holds: the cards in a transparent scroller, as tall as they are or as the room allows. |
| 64 | `final Kept.Pool pool` | Their kept nodes, between redraws. |
| 66 | `private final UserInterface ui` |  |
| 69 | `private String screen, page` | The screen whose page docked the cards (UserInterface.currentScreen), and the page's own key; null with none. |
| 72 | `private double width` | The width the cards are docked at now (HHS1): WIDTH for every page but one that asks for more, which show() sets and forget() puts back. |
| 75 | `private String shownKey` | The screen and page last docked, kept through the page's own hide() and show() at a redraw; null once a placing finds nothing docked. |
| 78 | `private double fitted` | The room the scroller was last laid for (NaN: none yet). |
| 85 | `private Runnable resized` | What the page that docked the cards asks to run when the stage's width or height changes while they are on show (REV-HHS1-c 4: the household's books took their width from the stage at a draw alone, so a window resized... |
| 88 | `private List<Supplier<Node>> cards` | The cards last docked, as their page gave them: what a check's fresh draw draws again (drawFresh(), KeptCheck UX20 on the household's books). |

## Methods, in file order

| line | len | member | says |
|---:|---:|---|---|
| 43 | 238 | **type** `final class PageDock` | A page's docked cards (UX22, docs/queue/UX22.md; docs/studies/ux19/c/README.md, "the docked card"): over the map at the panel's right while a page of Finances, the Bank or Trade is in the panel, as Borrow's quote is (... |
| 90 | 23 | `PageDock(UserInterface ui)` |  |
| 118 | 10 | `void standOn(Region stage)` | Told the stage that holds the scroller (UserInterface, where the stage is built): the room changes with the stage's height, with the console put on or away, and with it folded (BottomConsole.fold() sets the knob's acc... |
| 130 | 4 | `double room()` | The room for the scroller: under its top margin, over the console's top and the gap above it (the stage's foot with no console). |
| 136 | 5 | `private double foot()` | How much of the stage's foot is taken: the gap, or the console's shell and its knob and the gap above them. |
| 143 | 3 | `private void followStage()` | The page's own answer to a stage of another size (resized), while its cards are on show. |
| 148 | 6 | `private void fit()` | The scroller laid again where the room is not the one it was laid for. |
| 159 | 4 | `double across()` | The room for a docked card's width (HHS1): from the dock's left margin, beside the panel, to the Needs column the alert row also keeps clear of (AlertRow's own measure), less the scroller's bar; 0 before the scroller ... |
| 165 | 3 | `void show(String page, List<Supplier<Node>> cards)` | Docks a page's cards at the dock's own width: the borrow quote's. |
| 174 | 3 | `void show(String page, List<Supplier<Node>> cards, double width)` | Docks a page's cards at `width` (HHS1; a page that wants more than the quote's width, as the household's books do): `page` names the page (the Kept scopes' key, so another page's cards are never reused for this one), ... |
| 179 | 36 | `void show(String page, List<Supplier<Node>> cards, double width, Runnable resized)` | ...and `resized`, what to run when the stage's width or height changes while these cards are on show (the household's books, HHS1). |
| 220 | 12 | `List<Node> drawFresh()` | The cards drawn again from a pool of nothing into the box, the kept ones taken out of it and returned, for putBack() (REV-HHS1 8: KeptCheck compares the household's docked books with a draw built new, as it compares a... |
| 234 | 3 | `void putBack(List<Node> kept)` | The kept cards back in the box after drawFresh(), as they were, with no draw that could heal one. |
| 239 | 6 | `void hide()` | Nothing docked: the page on show has no card beside the panel. |
| 247 | 1 | `String page()` | The page whose cards are docked, or null: what a check reads. |
| 250 | 3 | `boolean showing()` | Whether the cards are on show: a page docked them, its screen is on show, and it is drawn in the panel. |
| 255 | 4 | `void place()` | Shows the scroller, or not: at the frame's every placing, and at each show() and hide(). |
| 260 | 4 | `private void lay()` |  |
| 266 | 14 | `void forget()` | A new city: nothing kept, nothing docked. |

