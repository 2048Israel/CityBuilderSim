# AlertsScreen.java - 580 lines · 40 methods · 4 constants · interface

`ham/citybuildersim/ui/AlertsScreen.java` - generated 2026-12-02 by CodeMap; line numbers are as of that run.

> The alerts' page (UX3): one alert in the panel - what is happening, its figures, its last two years against the steps
> it worsens by, what to do about it, and putting it away - and the lists of the open ones, the dismissed and the settled.
> 
> <p>WHY. A mark on the row (AlertRow) says what; this says the rest, in one place for every kind, where the game had a
> notice's monospaced body in the inbox, a card on a page or nothing. Laid out as UX1's mockup 7 drew it.
> 
> <p>It opens in the panel beside the map (Frame.NARROW), and draws nothing of its own making: the figure, the steps, the
> words, the months and the pages that mend it are {@link Alerts}', the history the inbox's.

**Uses:** [Palette](Palette.md) (91), [Kept](Kept.md) (80), [Alerts](Alerts.md) (44), [Icons](Icons.md) (21), [BuildAdvice](BuildAdvice.md) (13), [TimeChart](TimeChart.md) (7), [CityCalendar](CityCalendar.md) (5), [Inbox](Inbox.md) (5), [PolicyScreen](PolicyScreen.md) (5), [AlertRow](AlertRow.md) (4), [TradeScreen](TradeScreen.md) (4), [Pieces](Pieces.md) (3), [UserInterface](UserInterface.md) (2), [Money](Money.md) (2), [Frame](Frame.md) (1), [ChartModel](ChartModel.md) (1), [HistoryScreen](HistoryScreen.md) (1), [FinancesScreen](FinancesScreen.md) (1), [GovernmentScreen](GovernmentScreen.md) (1), [Notice](Notice.md) (1), [LandmassView](LandmassView.md) (1)

**Used by (2):** [Frame](Frame.md), [UserInterface](UserInterface.md)

## Sections

| line | section |
|---:|---|
| 59 | · going to it |
| 116 | · the page |
| 165 | ONE ALERT |
| 380 | THE LISTS |
| 477 | THE DOORS: the page that mends an alert, for each Alerts.Page |
| 563 | · pieces |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 40 | `AlertsScreen.SCREEN` | `"showAlerts"` | Its screen's name. |
| 42 | `AlertsScreen.ALL` | `"All open", DISMISSED = "Dismissed", HISTORY = "History"` |  |
| 45 | `AlertsScreen.WIDE` | `Frame.PANEL_WIDTH - 36` | The page's column: the panel's width less its margins; wide, the same column. |
| 48 | `AlertsScreen.STORIES` | `60` | How many settled and open stories the history lists. |

## Fields (state)

| line | field | says |
|---:|---|---|
| 50 | `private final UserInterface ui` |  |
| 51 | `final Kept.Pool pool` |  |
| 54 | `private Alerts.Kind kind` | The alert open, or null for a list; and the list's tab. |
| 55 | `private String tab` |  |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 37 | 544 | **type** `final class AlertsScreen` | The alerts' page (UX3): one alert in the panel - what is happening, its figures, its last two years against the steps it worsens by, what to do about it, and putting it away - and the lists of the open ones, the dismi... |
| 57 | 1 | `AlertsScreen(UserInterface ui)` |  |

### going to it (lines 59-115)

| line | len | member | says |
|---:|---:|---|---|
| 62 | 7 | `void open(Alerts.Kind k)` | One alert, at its top; the notices it is told by are read from here on. |
| 71 | 5 | `void openFirst()` | The first mark's alert, as a click on it opens it, or the list where none is open (PagePictures). |
| 78 | 1 | `void openList()` | Every open alert: the "+N" mark's, and the path's "Alerts". |
| 80 | 6 | `void openTab(String name)` |  |
| 87 | 3 | `private void toTop()` |  |
| 91 | 3 | `void show()` |  |
| 96 | 1 | `boolean isOn(Alerts.Kind k)` | Whether this alert is the one open in the panel. |
| 99 | 1 | `Alerts.Kind kind()` | The alert open, or null for a list. |
| 101 | 1 | `String tab()` |  |
| 104 | 5 | `void forget()` | Another city: the list, and nothing of the last one's open. |
| 111 | 4 | `String words()` | What the path calls the alert open: its title, or its kind's name once it has settled. |

### the page (lines 116-164)

| line | len | member | says |
|---:|---:|---|---|
| 118 | 18 | `private void page()` |  |
| 138 | 12 | `private Node tabs(Alerts.View view)` | The page's own chips: the alert open, then the three lists. |
| 151 | 13 | `private static Label chip(String words, boolean on, Runnable go)` |  |

### ONE ALERT (lines 165-379)

| line | len | member | says |
|---:|---:|---|---|
| 169 | 21 | `private void alert(VBox body, Alerts.Alert a)` |  |
| 192 | 13 | `private Node head(Alerts.Alert a)` | The alert's mark, its title and since when. |
| 207 | 3 | `private static String small(String said)` | The same words in the middle of a line: the first letter small, a month's name left as it is. |
| 212 | 11 | `private Node figures(Alerts.Alert a)` | Four tiles: the figure, the step it crossed, the one that would bring it back, and how long it has been open. |
| 224 | 8 | `private static Node tile(String name, String value, String colour)` |  |
| 234 | 18 | `private Node happening(Alerts.Reading r)` | What it is, with its figures; what that does to the city; and what else the month's notice knew of it. |
| 254 | 32 | `private Node trend(Alerts.Reading r, Alerts.Standing s)` | The figure's months against the steps it has crossed and the next: the game's small chart, its steps dashed. |
| 288 | 18 | `private Node whatToDo(Alerts.Reading r)` | The pages that mend it, each a button: what Build would order first where the city builds for it. |
| 308 | 3 | `private BuildAdvice.Suggestion advice(Alerts.Reading r)` | What Build suggests for the need the alert reads, where the city builds for it; null for none. |
| 312 | 19 | `private static Node door(String words, String right, String svg, boolean first, Runnable go)` |  |
| 333 | 14 | `private Node away(Alerts.Alert a)` | The button that puts it away and when it is back; put away, when it was and the way to take that back. |
| 349 | 9 | `static String backWhen(Alerts.Alert a, int now)` | "It comes back at 50%, if it turns bad, or in Mar 1908 if it still holds, and goes by itself once it clears.": of one put away, or of one put away now. |
| 360 | 6 | `private Node settled()` | An alert whose condition has cleared while it was open in the panel. |
| 368 | 11 | `private Node story()` | The alert's own history, the newest line first. |

### THE LISTS (lines 380-476)

| line | len | member | says |
|---:|---:|---|---|
| 384 | 10 | `private void open(VBox body, Alerts.View view)` |  |
| 395 | 10 | `private void dismissed(VBox body, Alerts.View view)` |  |
| 407 | 30 | `private Node entry(Alerts.Alert a, String said, String act, Runnable go)` | One alert of a list: its icon, its title and line, its figure, and the one thing to do with it here; a click opens it. |
| 438 | 13 | `private void history(VBox body)` |  |
| 453 | 9 | `static VBox storyRow(Inbox.AlertStory s, Runnable go)` | One story in a list - the inbox's too: the alert, and its lines, the newest last. |
| 464 | 12 | `static String storyWords(Inbox.AlertStory s)` | "opened Mar 1907 · dismissed May 1907 · settled Jan 1908", the first and the last five of a long one. |

### THE DOORS: the page that mends an alert, for each Alerts.Page (lines 477-562)

| line | len | member | says |
|---:|---:|---|---|
| 482 | 22 | `private static String iconOf(Alerts.Page p)` | A page's icon on its button. |
| 510 | 41 | `void go(Alerts.Page p, Alerts.Kind from)` | The page opened: the doors the needs' rows and the notices' buttons have opened since 0.7.24, one for each page an alert can name. |
| 553 | 9 | `private void link()` | The first unlinked landmass the city owns ground on: the card of what would link it, or the land office where the shore must be bought first. |

### pieces (lines 563-580)

| line | len | member | says |
|---:|---:|---|---|
| 565 | 7 | `private static VBox card()` |  |
| 573 | 7 | `private static Label words(String text, String style)` |  |

