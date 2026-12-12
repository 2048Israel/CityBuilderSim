# OpeningPolicies.java - 612 lines · 34 methods · 13 constants · interface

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
> THE DEFAULTS BUTTON (TOUR1, 2026-12-11; Jerus: "Yes, send it"). A first city meets this page as a wall of rows before its
> first month. So on a first city - the window's save folder holds no saved city, in any slot or the autosave, as the main menu's
> YOUR CITIES and Continue read it - one button stands at the top of the panel, on the title's row and above the rows,
> FirstHour.DEFAULTS, and it is the button Enter presses while nothing is staged. It is "Start as it stands" by another name: nothing staged, no dial moved, no subsidy, no decision
> logged. Nothing is hidden - the rows, the dials and both buttons below stay - and a later city's page is as it was.
> 
> DRAWN KEPT (Kept), from a pool of its own: a dial moved sets its figures on the nodes on show.

**Uses:** [Palette](Palette.md) (80), [Kept](Kept.md) (70), [PolicyScreen](PolicyScreen.md) (34), [TaxPolicy](TaxPolicy.md) (14), [PolicyPreview](PolicyPreview.md) (14), [Money](Money.md) (8), [Sector](Sector.md) (6), [Icons](Icons.md) (4), [UserInterface](UserInterface.md) (3), [GameFiles](GameFiles.md) (2), [Game](Game.md) (2), [SaveHeader](SaveHeader.md) (1), [FirstHour](FirstHour.md) (1), [EconomyManager](EconomyManager.md) (1), [Unemployment](Unemployment.md) (1), [Ladder](Ladder.md) (1)

**Used by (3):** [FirstHourBench](FirstHourBench.md), [OpeningBench](OpeningBench.md), [UserInterface](UserInterface.md)

## Sections

| line | section |
|---:|---|
| 121 | · up and away |
| 179 | · the keys |
| 201 | · the dials, as PolicyScreen's Levers have them |
| 230 | · what is staged |
| 254 | · the drawing |
| 318 | · what the city starts paying |
| 366 | · the four rows, by whom |
| 563 | · what is changed, and the way out |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 70 | `OpeningPolicies.SCREEN` | `"showOpeningPolicies"` | This screen's name for keepMenu(), the key filter and isGameMenu(). |
| 73 | `OpeningPolicies.PANEL` | `1320` | The panel's width: the three figures of its head across, and a row's who beside its two dials. |
| 76 | `OpeningPolicies.PANEL_PAD` | `40` | The panel's padding, left and right, the founding panel's. |
| 79 | `OpeningPolicies.ROWS` | `470` | The rows' height, held whatever is staged so the buttons never move: the four rows whole with their figures moved, and the sectors unfolded scroll inside it. |
| 82 | `OpeningPolicies.ROWS_LEAST` | `160` | The least the rows' scroller gives way to on a short window. |
| 85 | `OpeningPolicies.STAGED` | `62` | The staged list's height, two rows of its chips, held with nothing staged so the buttons never move. |
| 88 | `OpeningPolicies.WHO` | `460` | How wide the who of a row is: its name, what it is, and what it pays. |
| 91 | `OpeningPolicies.DIAL` | `330` | How wide one dial is: its name over its Ladder. |
| 94 | `OpeningPolicies.SECTORS_SHOWN` | `12` | How many sectors show before "+ more" opens the rest. |
| 97 | `OpeningPolicies.ROW` | `"opening.row"` | The property a row of the page carries its name under, for a harness to find it by. |
| 100 | `OpeningPolicies.DIAL_KEY` | `"opening.dial"` | The property a dial carries its key under, for a harness to find it by. |
| 103 | `OpeningPolicies.HEAD` | `"opening.head"` | The property the head carries, for a harness to find it by. |
| 212 | `OpeningPolicies.DIALS` | `List.of(new Dial("contrib", "What workers pay in", "Pension contribution", "o...` | The dials, in the order of their rows. |

## Fields (state)

| line | field | says |
|---:|---|---|
| 105 | `private final UserInterface ui` |  |
| 110 | `final Kept.Pool pool` | The nodes this popup made at its last draw, handed back to it at the next. |
| 113 | `private boolean moreOpen` | Whether the sectors past the first few are shown. |
| 116 | `private boolean firstCity` | Whether this city is the player's first (TOUR1), asked as the popup comes up: the defaults button is on a first city's page only. |
| 119 | `private boolean enterHeld` | Whether the Enter that founded the city is still held: its repeats start nothing. |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 67 | 546 | **type** `final class OpeningPolicies` | The opening policies: the popup between "Found the city" and the city's first month, where its promises - pensions, EI, food assistance and subsidies - are set, or the city starts as it stands (FO2, 2026-11-30; one pa... |
| 107 | 1 | `OpeningPolicies(UserInterface ui)` |  |

### up and away (lines 121-178)

| line | len | member | says |
|---:|---:|---|---|
| 124 | 7 | `void show()` | Up, on the city just founded: nothing staged - nothing of the last city's among it. |
| 133 | 7 | `private boolean noSavedCity()` | Whether the window's save folder holds no saved city: none readable here in slots 1 to 10, none in the autosave - what YOUR CITIES and Continue read (UserInterface.headerOf()). |
| 142 | 1 | `private boolean enterIsDefaults()` | Whether Enter presses the defaults button: on a first city, while nothing is staged (with something staged, Enter starts the city with it, as ever). |
| 145 | 5 | `void leaveCity()` | Nothing of the last city's popup: its sectors folded, no Enter held, and no first city's button (NGR1; UserInterface.leaveTheLastCity()). |
| 152 | 1 | `boolean isUp()` | Whether the popup is what the window shows. |
| 155 | 5 | `void start()` | "Start the city": the promises staged, put on the city; and the city opens. |
| 162 | 5 | `void startAsItStands()` | "Start as it stands": nothing put on the city, whatever was staged: it opens as it was founded. |
| 169 | 1 | `void useDefaults()` | "Use the defaults" (a first city's, TOUR1): what the form's defaults are - nothing staged, the city as founded, so exactly "Start as it stands". |
| 171 | 7 | `private void leave()` |  |

### the keys (lines 179-200)

| line | len | member | says |
|---:|---:|---|---|
| 182 | 1 | `void heldEnter()` | Enter founded the city, and is down: it starts nothing until it is let go. |
| 185 | 3 | `void released(KeyCode code)` | A key let go. |
| 190 | 10 | `boolean key(KeyCode code)` | A key pressed while the popup is up: Enter starts, Esc starts as it stands, P opens no menu over it. |

### the dials, as PolicyScreen's Levers have them (lines 201-229)

| line | len | member | says |
|---:|---:|---|---|
| 204 | 6 | **type** `record Dial(String key, String name, String chip, String of, ToDoubleFunction<TaxPolicy> now, double max, d...` | One of the five dials: its staged key, its name on the page and on its chip, what it is of, the city's value, its top, its step and how it reads. |
| 206 | 3 | `PolicyScreen.Lever lever(TaxPolicy policy)` _(in OpeningPolicies.Dial)_ | The dial as PolicyScreen's Lever has it, at the city's own value: its ends, its step and its reading are the one source of every word about it. |
| 225 | 4 | `static Dial dial(String key)` | A dial by its key. |

### what is staged (lines 230-253)

| line | len | member | says |
|---:|---:|---|---|
| 233 | 1 | **type** `record Change(String key, String words, Runnable out)` | One staged change in the list: what it is, and what takes it back out. |
| 236 | 17 | `List<Change> changes()` | Every staged change: the dials in their rows' order, then the sectors protected as one. |

### the drawing (lines 254-317)

| line | len | member | says |
|---:|---:|---|---|
| 256 | 3 | `void draw()` |  |
| 261 | 24 | `private void panel()` | The panel in the middle of the window, over the founding screen's dimmed backdrop. |
| 286 | 5 | `private Label title()` |  |
| 297 | 7 | `private Node titleWithDefaults()` | A first city's title row (TOUR1): the title, and at its right FirstHour.DEFAULTS, the one click past the form and the button Enter presses while nothing is staged. |
| 306 | 11 | `private Button defaults()` | The defaults button: FirstHour.DEFAULTS, pressed it is "Start as it stands". |

### what the city starts paying (lines 318-365)

| line | len | member | says |
|---:|---:|---|---|
| 324 | 15 | `private Node head()` | What the city starts paying: out of the treasury a month, raised for the promises, and what a payslip loses, each as it stands and then as everything staged would have it - the one preview (PolicyScreen.stagedPolicy()). |
| 341 | 24 | `private Node cell(Effect e, String line)` | One head figure: its caption, as it stands in muted words and then the staged figure in the accent (the one figure, when nothing moves it), and a line. |

### the four rows, by whom (lines 366-562)

| line | len | member | says |
|---:|---:|---|---|
| 369 | 51 | `private ScrollPane rows()` | The four rows - seniors, the out of work, the hungry, sectors - scrolling where they are taller than their room. |
| 422 | 30 | `private Node row(String key, String svg, String colour, String name, String says, String basis, List<Effect> pays, Node dials)` | One row: its edge (in the accent once a dial of it is staged), its icon, who it is for and what it pays, and at the right its dials. |
| 454 | 9 | `private boolean changed(String key)` | Whether a row has a change of its own staged: a dial of it, or a sector. |
| 465 | 19 | `private Node pays(Effect e)` | One figure of what a row pays: its words, the figure as it stands in muted ink and, once staged, the staged figure in the accent. |
| 486 | 5 | `private Node dials(String...keys)` | The dials of a row side by side. |
| 496 | 17 | `private Node dial(PolicyScreen policy, Dial d)` | One dial: its name, and PolicyScreen's own Ladder on its Lever's ends, step and reading, today's value ticked on the track and what is staged in the accent. |
| 515 | 18 | `private Node sectors()` | The sectors as chips to tick, the first few and "+ more" to open the rest. |
| 535 | 9 | `private Node sectorChip(Sector sector)` | A sector's chip: ticked when it is to be protected from the first month, in the accent when that is not what it is today. |
| 546 | 16 | `private Node chip(String words, boolean on, boolean changed, boolean ticked, Runnable press)` | A chip, drawn one way ticked or not: its tick is always there, shown or not, and a change from today is in the accent. |

### what is changed, and the way out (lines 563-612)

| line | len | member | says |
|---:|---:|---|---|
| 566 | 20 | `private Node staged()` | What is changed, a chip a change that comes out with its ×; its room is held with nothing in it. |
| 588 | 24 | `private Node bar()` | The keys in words, then "Start as it stands" and "Start the city" at the right - clear of where the founding screen's Found was clicked, so a double click starts nothing. |

