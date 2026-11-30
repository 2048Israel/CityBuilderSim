# OpeningPolicies.java - 310 lines · 18 methods · 9 constants · interface

`ham/citybuildersim/ui/OpeningPolicies.java` - generated 2026-11-30 by CodeMap; line numbers are as of that run.

> The opening policies: the popup between "Found the city" and the city's first month, where its promises - pensions,
> EI, food assistance and subsidies - are set or skipped (FO2, 2026-11-30).
> 
> WHY. A city is founded promising nothing (OP1, TaxPolicy.openAtFounding()), and what it promises could be set only
> once it was open, down in the Policy tab, so a founding's retired had no income until the player found it (BO1-S).
> Jerus, 2026-11-24: "just when they click found city a popup appears that of you want to put up some policies before
> game start, aka pension food assistance amd ei, subsidy. like same as in policy acreen just immediately available the
> pmayer can just click and set or just skip and done".
> 
> THE POLICY SCREEN'S OWN CONTROLS. Every card here is the one the PROMISES pages draw (PolicyScreen.contributionCard()
> and its four fellows, and the subsidies' sector cards), staged into the policy screen's own set and read through the
> same previews; nothing is copied and no figure is this class's. Two things differ, because the popup is one decision
> and not a page of them: a card has no Apply of its own (PolicyScreen.applyFoot()) and a sector's "Protect it" is
> staged like a dial. NOTHING REACHES THE CITY UNTIL START, so Skip, or Esc, is a founding nobody touched: no dial, no
> subsidy and no line in the decision log. Start puts the staged set on the city through the dials' own setters
> (PolicyScreen.applyOpening()).
> 
> A GAME MENU, NOT A DIALOG (UserInterface.GAME_MENUS). It is drawn over the founding screen's dimmed backdrop and
> redrawn as any screen is, so a dial's redraw is ui.redraw(); the clock stands still on it, the rail and the keys are
> away, and a replay's Follow drops what was clicked on it, as it does what was clicked on the founding screen.
> 
> DRAWN KEPT (Kept), from a pool of its own: a dial moved sets its figures on the nodes on show.

**Uses:** [Kept](Kept.md) (28), [PolicyScreen](PolicyScreen.md) (17), [Palette](Palette.md) (14), [TaxPolicy](TaxPolicy.md) (7), [UserInterface](UserInterface.md) (3), [Sector](Sector.md) (3), [Money](Money.md) (2), [EconomyManager](EconomyManager.md) (1)

**Used by (3):** [OpeningBench](OpeningBench.md), [PagePictures](PagePictures.md), [UserInterface](UserInterface.md)

## Sections

| line | section |
|---:|---|
| 89 | · up and away |
| 129 | · the keys |
| 151 | · what is staged |
| 185 | · the drawing |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 53 | `OpeningPolicies.SCREEN` | `"showOpeningPolicies"` | This screen's name for keepMenu(), the key filter and isGameMenu(). |
| 56 | `OpeningPolicies.PAGES` | `{ "Pensions", "Out of work", "Food", "Subsidies" }` | The four pages Jerus named, by the PROMISES tabs' own names and in their order; Health and Schools stay on the tab. |
| 59 | `OpeningPolicies.PANEL` | `980` | The panel's width: two dial cards at their policy-screen ladder (380) beside each other, and its padding. |
| 62 | `OpeningPolicies.PANEL_PAD` | `40` | The panel's padding, left and right, the founding panel's. |
| 65 | `OpeningPolicies.BODY` | `370` | The cards' height: the tallest page of dials whole at 1,920 and at the laptop's 1,536 wide; Subsidies scrolls inside it. |
| 68 | `OpeningPolicies.BODY_LEAST` | `160` | The least the cards' scroller gives way to on a short window. |
| 71 | `OpeningPolicies.STAGED` | `62` | The staged list's height, two rows of its chips, held with nothing staged so the buttons never move. |
| 74 | `OpeningPolicies.SECTORS_ACROSS` | `4` | How many sector cards stand side by side on Subsidies. |
| 156 | `OpeningPolicies.DIALS` | `List.of(new Dial("contrib", "Pension contribution", TaxPolicy : : getContribu...` |  |

## Fields (state)

| line | field | says |
|---:|---|---|
| 76 | `private final UserInterface ui` |  |
| 81 | `final Kept.Pool pool` | The nodes this popup made at its last draw, handed back to it at the next. |
| 84 | `private String page` | The page open, one of PAGES. |
| 87 | `private boolean enterHeld` | Whether the Enter that founded the city is still held: its repeats start nothing. |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 50 | 261 | **type** `final class OpeningPolicies` | The opening policies: the popup between "Found the city" and the city's first month, where its promises - pensions, EI, food assistance and subsidies - are set or skipped (FO2, 2026-11-30). |
| 78 | 1 | `OpeningPolicies(UserInterface ui)` |  |

### up and away (lines 89-128)

| line | len | member | says |
|---:|---:|---|---|
| 92 | 6 | `void show()` | Up, on the city just founded: its first page, with nothing staged - nothing of the last city's among it. |
| 100 | 4 | `void leaveCity()` | Nothing of the last city's popup: its first page, and no Enter held (NGR1; UserInterface.leaveTheLastCity()). |
| 106 | 1 | `boolean isUp()` | Whether the popup is what the window shows. |
| 109 | 5 | `void start()` | The promises staged, put on the city; and the city opens. |
| 116 | 5 | `void skip()` | Nothing put on the city: it opens as it was founded. |
| 122 | 6 | `private void leave()` |  |

### the keys (lines 129-150)

| line | len | member | says |
|---:|---:|---|---|
| 132 | 1 | `void heldEnter()` | Enter founded the city, and is down: it starts nothing until it is let go. |
| 135 | 3 | `void released(KeyCode code)` | A key let go. |
| 140 | 10 | `boolean key(KeyCode code)` | A key pressed while the popup is up: Enter starts, Esc skips, P opens no menu over it. |

### what is staged (lines 151-184)

| line | len | member | says |
|---:|---:|---|---|
| 154 | 1 | **type** `private record Dial(String key, String name, ToDoubleFunction<TaxPolicy> now, DoubleFunction<String> read)` | One of the five dials, as the staged list names it: its key in the staged set, its name, the city's value and how it reads. |
| 164 | 1 | **type** `record Change(String key, String words, Runnable out)` | One staged change in the list: what it is, and what takes it back out. |
| 167 | 17 | `List<Change> changes()` | Every staged change: the dials in their pages' order, then the sectors protected as one. |

### the drawing (lines 185-310)

| line | len | member | says |
|---:|---:|---|---|
| 187 | 3 | `void draw()` |  |
| 192 | 26 | `private void panel()` | The panel in the middle of the window, over the founding screen's dimmed backdrop. |
| 220 | 6 | `private static String[] icons()` | The pages' icons, the PROMISES tabs' own. |
| 228 | 4 | `void open(String name)` | A page's chip. |
| 234 | 30 | `private ScrollPane body()` | The page's cards, scrolling where they are taller than their room. |
| 266 | 18 | `private Node staged()` | What is staged, a chip a change that comes out with its ×; its room is held with nothing in it. |
| 286 | 24 | `private Node bar()` | The keys in words, then Skip and Start at the right - clear of where the founding screen's Found was clicked, so a double click starts nothing. |

