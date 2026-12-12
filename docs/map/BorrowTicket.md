# BorrowTicket.java - 328 lines · 22 methods · 3 constants · interface

`ham/citybuildersim/ui/BorrowTicket.java` - generated 2026-12-12 by CodeMap; line numbers are as of that run.

> The borrow ticket (UX15): one strip over the map - the amount and its presets, the kind as icons, at home or abroad, the term, the
> quote and the button - that the console's Borrow opens.
> 
> WHY. Borrowing was three clicks and a scroll from the map. Jerus, 2026-11-29, on docs/studies/ux15's mockup 3: "i love ticket.png
> image for its wuick borrow". It is the borrow screen's other door: every choice, figure and press is BorrowScreen's and stands on
> the same ask, so what is picked here is what the whole page opens on, the quote is the same quote and the button books the same
> issue. What it leaves out - who buys it, the bids, the highest yield, the finer steps - is on the page, one link away.
> 
> THE WAY IN is {@link #open()}, which UserInterface.openBorrowTicket() runs: the one method a console calls. It lies over the plain
> map only: a page opened over the map puts it away, Esc and its close button close it. standOver() lifts it clear of a console's
> crown at the stage's foot (UX14); until there is one it stands FOOT off the edge.

**Uses:** [Kept](Kept.md) (40), [Palette](Palette.md) (35), [BorrowScreen](BorrowScreen.md) (23), [Borrowing](Borrowing.md) (15), [FinancesScreen](FinancesScreen.md) (10), [Icons](Icons.md) (4), [UserInterface](UserInterface.md) (3), [Pieces](Pieces.md) (3), [Frame](Frame.md) (2), [NeedsBar](NeedsBar.md) (2), [Money](Money.md) (1), [BuildScreen](BuildScreen.md) (1)

**Used by (1):** [Frame](Frame.md)

## Sections

| line | section |
|---:|---|
| 74 | · the way in and out |
| 119 | · laid and drawn |
| 183 | · the amount |
| 220 | · what kind, where and for how long |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 34 | `BorrowTicket.WIDTH` | `1340, SIDE = 14, FOOT = 24` | How wide it is at the most, and how far off the stage's sides and its foot it stands. |
| 37 | `BorrowTicket.MUCH_WIDTH` | `384, QUOTE_WIDTH = 360` | The amount's column and the quote's; what is between them is the kinds'. |
| 40 | `BorrowTicket.TILE` | `56` | A kind's button. |

## Fields (state)

| line | field | says |
|---:|---|---|
| 42 | `private final UserInterface ui` |  |
| 43 | `private final Frame frame` |  |
| 46 | `final HBox box` | The strip, over the map at the stage's foot. |
| 48 | `final Kept.Pool pool` |  |
| 51 | `private boolean open, onMap` | Whether it has been opened and not closed, and whether the plain map is on show for it to lie over. |
| 54 | `private double over` | How tall what stands at the stage's foot under it is (standOver()). |
| 132 | `private double underToasts` | How tall the console stands under the toasts' corner, where it reaches it (UXE1; BottomConsole.lay()): 0 where it stands beside them. |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 31 | 298 | **type** `public final class BorrowTicket` | The borrow ticket (UX15): one strip over the map - the amount and its presets, the kind as icons, at home or abroad, the term, the quote and the button - that the console's Borrow opens. |
| 56 | 17 | `BorrowTicket(UserInterface ui, Frame frame)` |  |

### the way in and out (lines 74-118)

| line | len | member | says |
|---:|---:|---|---|
| 77 | 9 | `public void open()` | The ticket opened over the map: what the console's Borrow runs (UserInterface.openBorrowTicket()). |
| 88 | 5 | `public void close()` | ...and closed: the map is as it was, and what was chosen is kept. |
| 95 | 1 | `public boolean showing()` | Open and on show over the map. |
| 98 | 6 | `public void standOver(double tall)` | Lifts it over what stands at the stage's foot, `tall` pixels of it (UX14's console); nothing for none. |
| 106 | 4 | `void forget()` | Another city: closed, and nothing kept. |
| 112 | 6 | `void redrawn()` | A replay's other month of the same city (Frame.forget()): open as it stands, its nodes made new at the next draw. |

### laid and drawn (lines 119-182)

| line | len | member | says |
|---:|---:|---|---|
| 122 | 5 | `private void stand()` | Clear of the needs bar, and of the construction panel it stands beside where that is open; over what stands at the foot. |
| 129 | 1 | `javafx.geometry.Bounds covers()` | Its box in the window while it is out, or null: the tag of a kind being placed stands clear of it (UX7). |
| 135 | 1 | `double underToasts()` | The console's height under the toasts' corner as BottomConsole.lay() last gave it (BorrowBench). |
| 138 | 5 | `void consoleUnderToasts(double tall)` | The console's height under the toasts' corner, `tall` pixels of it, or 0 where it stands clear of them (UXE1). |
| 145 | 1 | `private void toasts()` | The toasts stand over it while it is out, and over the console where it reaches their corner while it is not (UXE1). |
| 151 | 10 | `void place(boolean map, boolean page)` | Laid with the rest of the frame at every draw (Frame.place()): `map` is whether the plain map is on show, `page` whether a page is over it. |
| 163 | 19 | `void draw()` | Drawn on the ask as it stands, kept: a month that lands sets the figures on the nodes on show. |

### the amount (lines 183-219)

| line | len | member | says |
|---:|---:|---|---|
| 185 | 28 | `private Node much(BorrowScreen s, BorrowScreen.Look at)` |  |
| 215 | 4 | `void wholePage()` | The whole page, on the ask as it stands. |

### what kind, where and for how long (lines 220-328)

| line | len | member | says |
|---:|---:|---|---|
| 222 | 39 | `private Node what(BorrowScreen s, BorrowScreen.Look at)` |  |
| 263 | 7 | `private String meaning(BorrowScreen s, BorrowScreen.Look at)` | What the kind is, in a sentence, and what the call is or why it is not to be had; abroad, whose money it is owed in. |
| 271 | 11 | `private static Node title(String words, String says)` |  |
| 283 | 10 | `private static Region rule()` |  |
| 295 | 17 | `private static Node tile(String svg, String name, boolean on, boolean offered, Runnable go, String tip)` | A choice as its icon over its name. |
| 313 | 15 | `private Node term(BorrowScreen s, Borrowing.TermChoice t, Borrowing.Ask ask)` |  |

