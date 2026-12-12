# OpeningPolicies.java - 551 lines · 28 methods · 13 constants · interface

`ham/citybuildersim/ui/OpeningPolicies.java` - generated 2026-12-12 by CodeMap; line numbers are as of that run.

> The opening policies: the popup between "Found the city" and the city's first month, where its promises - pensions,
> EI, food assistance and subsidies - are set, or the city starts as it stands (FO2, 2026-11-30; one page since UX23).
> 
> WHY. A city is founded promising nothing (OP1, TaxPolicy.openAtFounding()), and what it promises could be set only
> once it was open, down in the Policy tab, so a founding's retired had no income until the player found it (BO1-S).
> Jerus, 2026-11-24: "just when they click found city a popup appears that of you want to put up some policies before
> game start, aka pension food assistance amd ei, subsidy. like same as in policy acreen just immediately available the
> pmayer can just click and set or just skip and done".
> 
> ONE PAGE, BY WHOM (UX23, mockup 17). It had four tabs, and each card counted its own dial alone: with both pension dials
> moved, one card said the treasury pays $4,229 and the other $2,568, where together it is $1,091. Now the page has what
> the city starts paying at its head - out of the treasury a month, raised for the promises, what a payslip loses - and four
> rows by whom: seniors, the out of work, the hungry, sectors. Every figure on it is read of the policy with EVERYTHING
> staged put through a copy (PolicyScreen.stagedPolicy(), through PolicyPreview), against the city as it stands: Start
> puts every staged dial on the city together, so a figure that counted a dial alone would be a figure of no city. A dial
> is PolicyScreen's own Ladder, on its Lever's ends, step and reading, today's value ticked on it and a change in the
> accent; a sector is a chip to tick. Every promise stays on Policy, under Promises, to set or take back whenever.
> 
> NOTHING REACHES THE CITY UNTIL START. "Start as it stands" (and Esc) is a founding nobody touched: no dial, no subsidy and
> no line in the decision log. "Start the city" (and Enter) puts the staged set on the city through the dials' own setters
> (PolicyScreen.applyOpening()). Every change staged is a chip, and a chip takes its change out.
> 
> A GAME MENU, NOT A DIALOG (UserInterface.GAME_MENUS). It is drawn over the founding screen's dimmed backdrop and
> redrawn as any screen is, so a dial's redraw is ui.redraw(); the clock stands still on it, the rail and the keys are
> away, and a replay's Follow drops what was clicked on it, as it does what was clicked on the founding screen.
> 
> DRAWN KEPT (Kept), from a pool of its own: a dial moved sets its figures on the nodes on show.

**Uses:** [Palette](Palette.md) (78), [Kept](Kept.md) (64), [PolicyScreen](PolicyScreen.md) (34), [TaxPolicy](TaxPolicy.md) (14), [PolicyPreview](PolicyPreview.md) (14), [Money](Money.md) (8), [Sector](Sector.md) (6), [Icons](Icons.md) (4), [UserInterface](UserInterface.md) (3), [Game](Game.md) (2), [EconomyManager](EconomyManager.md) (1), [Unemployment](Unemployment.md) (1), [Ladder](Ladder.md) (1)

**Used by (2):** [OpeningBench](OpeningBench.md), [UserInterface](UserInterface.md)

## Sections

| line | section |
|---:|---|
| 109 | · up and away |
| 149 | · the keys |
| 171 | · the dials, as PolicyScreen's Levers have them |
| 200 | · what is staged |
| 224 | · the drawing |
| 257 | · what the city starts paying |
| 305 | · the four rows, by whom |
| 502 | · what is changed, and the way out |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 61 | `OpeningPolicies.SCREEN` | `"showOpeningPolicies"` | This screen's name for keepMenu(), the key filter and isGameMenu(). |
| 64 | `OpeningPolicies.PANEL` | `1320` | The panel's width: the three figures of its head across, and a row's who beside its two dials. |
| 67 | `OpeningPolicies.PANEL_PAD` | `40` | The panel's padding, left and right, the founding panel's. |
| 70 | `OpeningPolicies.ROWS` | `470` | The rows' height, held whatever is staged so the buttons never move: the four rows whole with their figures moved, and the sectors unfolded scroll inside it. |
| 73 | `OpeningPolicies.ROWS_LEAST` | `160` | The least the rows' scroller gives way to on a short window. |
| 76 | `OpeningPolicies.STAGED` | `62` | The staged list's height, two rows of its chips, held with nothing staged so the buttons never move. |
| 79 | `OpeningPolicies.WHO` | `460` | How wide the who of a row is: its name, what it is, and what it pays. |
| 82 | `OpeningPolicies.DIAL` | `330` | How wide one dial is: its name over its Ladder. |
| 85 | `OpeningPolicies.SECTORS_SHOWN` | `12` | How many sectors show before "+ more" opens the rest. |
| 88 | `OpeningPolicies.ROW` | `"opening.row"` | The property a row of the page carries its name under, for a harness to find it by. |
| 91 | `OpeningPolicies.DIAL_KEY` | `"opening.dial"` | The property a dial carries its key under, for a harness to find it by. |
| 94 | `OpeningPolicies.HEAD` | `"opening.head"` | The property the head carries, for a harness to find it by. |
| 182 | `OpeningPolicies.DIALS` | `List.of(new Dial("contrib", "What workers pay in", "Pension contribution", "o...` | The dials, in the order of their rows. |

## Fields (state)

| line | field | says |
|---:|---|---|
| 96 | `private final UserInterface ui` |  |
| 101 | `final Kept.Pool pool` | The nodes this popup made at its last draw, handed back to it at the next. |
| 104 | `private boolean moreOpen` | Whether the sectors past the first few are shown. |
| 107 | `private boolean enterHeld` | Whether the Enter that founded the city is still held: its repeats start nothing. |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 58 | 494 | **type** `final class OpeningPolicies` | The opening policies: the popup between "Found the city" and the city's first month, where its promises - pensions, EI, food assistance and subsidies - are set, or the city starts as it stands (FO2, 2026-11-30; one pa... |
| 98 | 1 | `OpeningPolicies(UserInterface ui)` |  |

### up and away (lines 109-148)

| line | len | member | says |
|---:|---:|---|---|
| 112 | 6 | `void show()` | Up, on the city just founded: nothing staged - nothing of the last city's among it. |
| 120 | 4 | `void leaveCity()` | Nothing of the last city's popup: its sectors folded, and no Enter held (NGR1; UserInterface.leaveTheLastCity()). |
| 126 | 1 | `boolean isUp()` | Whether the popup is what the window shows. |
| 129 | 5 | `void start()` | "Start the city": the promises staged, put on the city; and the city opens. |
| 136 | 5 | `void startAsItStands()` | "Start as it stands": nothing put on the city, whatever was staged: it opens as it was founded. |
| 142 | 6 | `private void leave()` |  |

### the keys (lines 149-170)

| line | len | member | says |
|---:|---:|---|---|
| 152 | 1 | `void heldEnter()` | Enter founded the city, and is down: it starts nothing until it is let go. |
| 155 | 3 | `void released(KeyCode code)` | A key let go. |
| 160 | 10 | `boolean key(KeyCode code)` | A key pressed while the popup is up: Enter starts, Esc starts as it stands, P opens no menu over it. |

### the dials, as PolicyScreen's Levers have them (lines 171-199)

| line | len | member | says |
|---:|---:|---|---|
| 174 | 6 | **type** `record Dial(String key, String name, String chip, String of, ToDoubleFunction<TaxPolicy> now, double max, d...` | One of the five dials: its staged key, its name on the page and on its chip, what it is of, the city's value, its top, its step and how it reads. |
| 176 | 3 | `PolicyScreen.Lever lever(TaxPolicy policy)` _(in OpeningPolicies.Dial)_ | The dial as PolicyScreen's Lever has it, at the city's own value: its ends, its step and its reading are the one source of every word about it. |
| 195 | 4 | `static Dial dial(String key)` | A dial by its key. |

### what is staged (lines 200-223)

| line | len | member | says |
|---:|---:|---|---|
| 203 | 1 | **type** `record Change(String key, String words, Runnable out)` | One staged change in the list: what it is, and what takes it back out. |
| 206 | 17 | `List<Change> changes()` | Every staged change: the dials in their rows' order, then the sectors protected as one. |

### the drawing (lines 224-256)

| line | len | member | says |
|---:|---:|---|---|
| 226 | 3 | `void draw()` |  |
| 231 | 25 | `private void panel()` | The panel in the middle of the window, over the founding screen's dimmed backdrop. |

### what the city starts paying (lines 257-304)

| line | len | member | says |
|---:|---:|---|---|
| 263 | 15 | `private Node head()` | What the city starts paying: out of the treasury a month, raised for the promises, and what a payslip loses, each as it stands and then as everything staged would have it - the one preview (PolicyScreen.stagedPolicy()). |
| 280 | 24 | `private Node cell(Effect e, String line)` | One head figure: its caption, as it stands in muted words and then the staged figure in the accent (the one figure, when nothing moves it), and a line. |

### the four rows, by whom (lines 305-501)

| line | len | member | says |
|---:|---:|---|---|
| 308 | 51 | `private ScrollPane rows()` | The four rows - seniors, the out of work, the hungry, sectors - scrolling where they are taller than their room. |
| 361 | 30 | `private Node row(String key, String svg, String colour, String name, String says, String basis, List<Effect> pays, Node dials)` | One row: its edge (in the accent once a dial of it is staged), its icon, who it is for and what it pays, and at the right its dials. |
| 393 | 9 | `private boolean changed(String key)` | Whether a row has a change of its own staged: a dial of it, or a sector. |
| 404 | 19 | `private Node pays(Effect e)` | One figure of what a row pays: its words, the figure as it stands in muted ink and, once staged, the staged figure in the accent. |
| 425 | 5 | `private Node dials(String...keys)` | The dials of a row side by side. |
| 435 | 17 | `private Node dial(PolicyScreen policy, Dial d)` | One dial: its name, and PolicyScreen's own Ladder on its Lever's ends, step and reading, today's value ticked on the track and what is staged in the accent. |
| 454 | 18 | `private Node sectors()` | The sectors as chips to tick, the first few and "+ more" to open the rest. |
| 474 | 9 | `private Node sectorChip(Sector sector)` | A sector's chip: ticked when it is to be protected from the first month, in the accent when that is not what it is today. |
| 485 | 16 | `private Node chip(String words, boolean on, boolean changed, boolean ticked, Runnable press)` | A chip, drawn one way ticked or not: its tick is always there, shown or not, and a change from today is in the accent. |

### what is changed, and the way out (lines 502-551)

| line | len | member | says |
|---:|---:|---|---|
| 505 | 20 | `private Node staged()` | What is changed, a chip a change that comes out with its ×; its room is held with nothing in it. |
| 527 | 24 | `private Node bar()` | The keys in words, then "Start as it stands" and "Start the city" at the right - clear of where the founding screen's Found was clicked, so a double click starts nothing. |

