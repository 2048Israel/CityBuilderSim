# AlertsScreen.java - 1,042 lines · 70 methods · 8 constants · interface

`ham/citybuildersim/ui/AlertsScreen.java` - generated 2026-12-15 by CodeMap; line numbers are as of that run.

> The alerts' page (UX3): one alert in the panel - what is happening, its figures, its last two years against the steps
> it worsens by, what to do about it, and putting it away - and the lists of the open ones, the dismissed and the settled.
> 
> <p>WHY. A mark on the row (AlertRow) says what; this says the rest, in one place for every kind, where the game had a
> notice's monospaced body in the inbox, a card on a page or nothing. Laid out as UX1's mockup 7 drew it.
> 
> <p>It opens in the panel beside the map (Frame.NARROW), and draws nothing of its own making: the figure, the steps, the
> words, the months and the pages that mend it are {@link Alerts}', the history the inbox's.
> 
> <p>UX23 (mockups 13 and 14) folds the inbox in. The head is three figures (TO ACT ON and TO WATCH press to filter the list
> to their colour, THE OLDEST); the tabs are Open, Letters, Dismissed and History. Open is grouped by the page that answers each
> alert ({@link Alerts.Group}), or by age, or the worst first, the choice kept for the session; a row opens in place. Letters are
> the inbox's list as it was (UserInterface.noticeRow()). History is the record as a time line, a bar to an alert, from the month
> it opened (Inbox.AlertStory) to now or to the month it settled. Every count on it is the model's: Alerts.View's and the Inbox's.

**Uses:** [Palette](Palette.md) (171), [Kept](Kept.md) (153), [Alerts](Alerts.md) (83), [Icons](Icons.md) (24), [Inbox](Inbox.md) (18), [CityCalendar](CityCalendar.md) (13), [BuildAdvice](BuildAdvice.md) (13), [Pieces](Pieces.md) (10), [TimeChart](TimeChart.md) (6), [AlertRow](AlertRow.md) (5), [PolicyScreen](PolicyScreen.md) (5), [TradeScreen](TradeScreen.md) (4), [UserInterface](UserInterface.md) (2), [Money](Money.md) (2), [Notice](Notice.md) (2), [Frame](Frame.md) (1), [HistoryScreen](HistoryScreen.md) (1), [FinancesScreen](FinancesScreen.md) (1), [GovernmentScreen](GovernmentScreen.md) (1)

**Used by (6):** [AlertRow](AlertRow.md), [AlertsBench](AlertsBench.md), [Frame](Frame.md), [KeptBench](KeptBench.md), [PagePictures](PagePictures.md), [UserInterface](UserInterface.md)

## Sections

| line | section |
|---:|---|
| 101 | · going to it |
| 182 | · the page |
| 267 | ONE ALERT |
| 489 | THE LISTS |
| 493 | · the Open list's head: how many need acting on, how many to watch, and the oldest |
| 546 | · the Open list: grouped by the page that answers it, by age, or the worst first |
| 740 | · Letters: the notices no alert tells, as the inbox listed them |
| 752 | · History: the record as a time line, one bar to an alert |
| 936 | THE DOORS: the page that mends an alert, for each Alerts.Page |
| 1025 | · pieces |

## Enum constants

| line | constant | says |
|---:|---|---|
| 65 | `AlertsScreen.Order.PAGE` |  |
| 65 | `AlertsScreen.Order.AGE` |  |
| 65 | `AlertsScreen.Order.WORST` |  |
| 74 | `AlertsScreen.Range.FIRST` |  |
| 74 | `AlertsScreen.Range.FIFTY` |  |
| 74 | `AlertsScreen.Range.TEN` |  |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 47 | `AlertsScreen.SCREEN` | `"showAlerts"` | Its screen's name. |
| 49 | `AlertsScreen.ALL` | `"All open", LETTERS = "Letters", DISMISSED = "Dismissed", HISTORY = "History"` |  |
| 52 | `AlertsScreen.WIDE` | `Frame.PANEL_WIDTH - 36` | The page's column: the panel's width less its margins; wide, the same column. |
| 55 | `AlertsScreen.STORIES` | `60` | How many recorded alerts the history draws a bar for: the newest of them. |
| 58 | `AlertsScreen.LONG_STANDING` | `120` | How long an open alert has stood, in months, to be called long-standing in the sentence the record earns: a decade. |
| 61 | `AlertsScreen.TRACK` | `290` | The time line's width in px: its bars run from the line's start to now across it. |
| 609 | `AlertsScreen.FIGURE` | `84` | The width the figure has on a row: "14.7 years" and "−$50.0k" in the figure's own face. |
| 832 | `AlertsScreen.TITLES` | `WIDE - TRACK - 8 - 12` | The title column's width: what the time line leaves of the page. |

## Fields (state)

| line | field | says |
|---:|---|---|
| 67 | `final String label` |  |
| 76 | `final int months` |  |
| 81 | `private final UserInterface ui` |  |
| 82 | `final Kept.Pool pool` |  |
| 85 | `private Alerts.Kind kind` | The alert open, or null for a list; and the list's tab. |
| 86 | `private String tab` |  |
| 89 | `Order order` | The order the Open list is in: kept for the session, whatever the city. |
| 92 | `Boolean red` | The colour the Open list is filtered to: true for red, false for amber, null for both. |
| 95 | `Alerts.Kind unfolded` | The row opened in place on the Open list, or null; the range History draws and the bar it has open. |
| 96 | `Range range` |  |
| 97 | `String picked` |  |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 44 | 999 | **type** `final class AlertsScreen` | The alerts' page (UX3): one alert in the panel - what is happening, its figures, its last two years against the steps it worsens by, what to do about it, and putting it away - and the lists of the open ones, the dismi... |
| 64 | 7 | **type** `enum Order` | How the Open list is ordered (UX23): by the page that answers it, the oldest first, or the worst first. |
| 69 | 1 | `Order(String label)` _(in AlertsScreen.Order)_ |  |
| 73 | 7 | **type** `enum Range` | How far back History draws, in months, 0 for from the first alert in the record. |
| 78 | 1 | `Range(int months)` _(in AlertsScreen.Range)_ |  |
| 99 | 1 | `AlertsScreen(UserInterface ui)` |  |

### going to it (lines 101-181)

| line | len | member | says |
|---:|---:|---|---|
| 104 | 7 | `void open(Alerts.Kind k)` | One alert, at its top; the notices it is told by are read from here on. |
| 113 | 5 | `void openFirst()` | The first mark's alert, as a click on it opens it, or the list where none is open (PagePictures). |
| 120 | 4 | `void openList()` | Every open alert: the "+N" mark's, and the path's "Alerts". |
| 126 | 5 | `void openWatch()` | The Open tab filtered to the ambers: what the city's chip of them opens (UX23). |
| 133 | 1 | `void openLetters()` | The letters, as the strip's envelope opens them. |
| 136 | 4 | `void openLetter(String key)` | One letter unfolded on Letters, read, as a toast's press opens it. |
| 141 | 6 | `void openTab(String name)` |  |
| 148 | 3 | `private void toTop()` |  |
| 152 | 3 | `void show()` |  |
| 157 | 1 | `boolean isOn(Alerts.Kind k)` | Whether this alert is the one open in the panel. |
| 160 | 1 | `Alerts.Kind kind()` | The alert open, or null for a list. |
| 162 | 1 | `String tab()` |  |
| 165 | 10 | `void forget()` | Another city: the list, and nothing of the last one's open. |
| 177 | 4 | `String words()` | What the path calls the alert open: its title, or its kind's name once it has settled. |

### the page (lines 182-266)

| line | len | member | says |
|---:|---:|---|---|
| 184 | 22 | `private void page()` |  |
| 208 | 13 | `private Node tabs(Alerts.View view)` | The page's own chips: the alert open, then the four lists. |
| 223 | 18 | `private Node choice()` | The choice under the tabs: the Open list's order, or how far back History draws. |
| 242 | 4 | `private void setOrder(Order o)` |  |
| 247 | 5 | `private void setRange(Range r)` |  |
| 253 | 13 | `private static Label chip(String words, boolean on, Runnable go)` |  |

### ONE ALERT (lines 267-488)

| line | len | member | says |
|---:|---:|---|---|
| 271 | 24 | `private void alert(VBox body, Alerts.Alert a)` |  |
| 297 | 13 | `private Node head(Alerts.Alert a)` | The alert's mark, its title and since when. |
| 312 | 3 | `private static String small(String said)` | The same words in the middle of a line: the first letter small, a month's name left as it is. |
| 317 | 13 | `private Node figures(Alerts.Alert a)` | Four tiles: the figure, the step it crossed, the one that would bring it back, and how long it has been open. |
| 331 | 8 | `private static Node tile(String name, String value, String colour)` |  |
| 341 | 18 | `private Node happening(Alerts.Reading r)` | What it is, with its figures; what that does to the city; and what else the month's notice knew of it. |
| 361 | 33 | `private Node trend(Alerts.Reading r, Alerts.Standing s)` | The figure's months against the steps it has crossed and the next: the game's small chart, its steps dashed. |
| 396 | 18 | `private Node whatToDo(Alerts.Reading r)` | The pages that mend it, each a button: what Build would order first where the city builds for it. |
| 416 | 3 | `private BuildAdvice.Suggestion advice(Alerts.Reading r)` | What Build suggests for the need the alert reads, where the city builds for it; null for none. |
| 420 | 19 | `private static Node door(String words, String right, String svg, boolean first, Runnable go)` |  |
| 441 | 14 | `private Node away(Alerts.Alert a)` | The button that puts it away and when it is back; put away, when it was and the way to take that back. |
| 457 | 10 | `static String backWhen(Alerts.Alert a, int now)` | "It comes back at 50%, if it turns bad, or in Mar 1908 if it still holds, and goes by itself once it clears.": of one put away, or of one put away now. |
| 469 | 6 | `private Node settled()` | An alert whose condition has cleared while it was open in the panel. |
| 477 | 11 | `private Node story()` | The alert's own history, the newest line first. |

### THE LISTS (lines 489-492)

### the Open list's head: how many need acting on, how many to watch, and the oldest (lines 493-545)

| line | len | member | says |
|---:|---:|---|---|
| 496 | 10 | `private Node openHead(Alerts.View view)` | Three figures: the reds (pressed, the list is the reds), the ambers (the same) and the longest standing. |
| 508 | 5 | `private void filter(boolean wantsRed)` | A colour pressed filters the list to it; pressed again, it is both. |
| 514 | 18 | `private static Node headTile(String name, String value, String colour, String said, boolean on, Runnable go)` |  |
| 534 | 5 | `static String years(int months)` | "200 years", "9 months": how long, in the one unit that reads at a glance. |
| 541 | 4 | `static String span(int months)` | "17 years 9 months": how long it ran. |

### the Open list: grouped by the page that answers it, by age, or the worst first (lines 546-739)

| line | len | member | says |
|---:|---:|---|---|
| 548 | 21 | `private void open(VBox body, Alerts.View view)` |  |
| 571 | 6 | `private List<Alerts.Alert> tone(List<Alerts.Alert> all)` | The alerts the colour chosen lets through, in the order they came. |
| 578 | 6 | `private Node group(Alerts.Cluster c, List<Alerts.Alert> shown)` |  |
| 586 | 21 | `private Node groupHead(Alerts.Cluster c)` | A group's head: its icon, its name, how many are red and amber, and the link to the page that answers them. |
| 615 | 54 | `private Node row(Alerts.Alert a)` | One open alert: its icon, its figure in its colour, its title and line, since when, and a cross that puts it away. |
| 671 | 15 | `private Node more(Alerts.Alert a)` | What a row opens to: since when and what it says, then the page that answers it and Dismiss. |
| 688 | 8 | `private static Label button(String words, Runnable go)` | A chip that does its one thing and does not press the row under it. |
| 697 | 10 | `private void dismissed(VBox body, Alerts.View view)` |  |
| 709 | 30 | `private Node entry(Alerts.Alert a, String said, String act, Runnable go)` | One alert of a list: its icon, its title and line, its figure, and the one thing to do with it here; a click opens it. |

### Letters: the notices no alert tells, as the inbox listed them (lines 740-751)

| line | len | member | says |
|---:|---:|---|---|
| 742 | 9 | `private void letters(VBox body)` |  |

### History: the record as a time line, one bar to an alert (lines 752-935)

| line | len | member | says |
|---:|---:|---|---|
| 755 | 11 | `private Node historyHead(Alerts.View view)` | Three figures of the record: how many alerts it holds, how many are still open and how many settled this year. |
| 768 | 3 | `static int yearOpened(int month)` | The month this year opened in: the first of its twelve. |
| 772 | 19 | `private void history(VBox body, Alerts.View view)` |  |
| 793 | 4 | `int start(Inbox inbox, int now)` | The month the time line starts at: the first alert's, or as far back as the range goes. |
| 799 | 11 | `List<Inbox.AlertStory> shown(Inbox inbox)` | The stories the line draws: the newest STORIES of those open or settled since its start, the oldest-opened first. |
| 811 | 1 | `static String storyKey(Inbox.AlertStory s)` |  |
| 814 | 9 | `String record(Alerts.View view)` | The one sentence the record earns, from the inbox's own counts: how many have stood a decade unsettled, and how many settled this year. |
| 824 | 6 | `private Node bars(List<Inbox.AlertStory> shown, Alerts.View view, int start, int now)` |  |
| 835 | 46 | `private Node bar(Inbox.AlertStory s, Alerts.View view, int start, int now)` | One recorded alert: its title and a bar from the month it opened to now, or to the month it settled (grey, with a tick at its end). |
| 883 | 21 | `private static Node axis(int start, int now)` | Five years under the line, from its start to now. |
| 906 | 18 | `private Node storyCard(Inbox.AlertStory s)` | The bar pressed: its alert, when it opened and settled, how long it ran, and the page that answers it. |
| 926 | 4 | `private Alerts.Page pageOf(Alerts.Kind k)` | The page that answers a kind: the first its reading names, or its group's where the reading names none. |
| 931 | 4 | `private static Alerts.Kind kindOf(String name)` |  |

### THE DOORS: the page that mends an alert, for each Alerts.Page (lines 936-1024)

| line | len | member | says |
|---:|---:|---|---|
| 941 | 25 | `private static String iconOf(Alerts.Page p)` | A page's icon on its button. |
| 972 | 45 | `void go(Alerts.Page p, Alerts.Kind from)` | The page opened: the doors the needs' rows and the notices' buttons have opened since 0.7.24, one for each page an alert can name. |
| 1019 | 5 | `private void link()` | The first unlinked landmass the city owns ground on: the card of what would link it, or the land office where the shore must be bought first. |

### pieces (lines 1025-1042)

| line | len | member | says |
|---:|---:|---|---|
| 1027 | 7 | `private static VBox card()` |  |
| 1035 | 7 | `private static Label words(String text, String style)` |  |

