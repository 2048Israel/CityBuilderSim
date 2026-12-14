# FirstHourBench.java - 1,179 lines · 177 methods · 2 constants · interface

`ham/citybuildersim/ui/FirstHourBench.java` - generated 2026-12-14 by CodeMap; line numbers are as of that run.

> The real window for FirstHourCheck (TOUR1): made as a player's launch makes it, or as every bench makes it, on a
> scratch city; the main menu's New city, the founding page's spot, name and card, and the opening policies' buttons
> read, pressed and pictured; what is on show checked against the window. Section 3's readings of the advice box
> (the console's quick-build wing) are here too: the next step's words and whether they are a link, the clock, the
> seen steps, a click on the words, and what is wrong with the console.
> 
> WHY. The first hour's pages are a player's first minutes, so they are held in the window a player has: the founding
> page opened as New city opens it, and the popup as founding a city opens it. LaunchNoteBench's ways (a window at a
> size, launched or as a bench; words, presses, faults, what a button stands over) are borrowed here with the founding
> page's own state read through its fields, as OpeningBench reads it; later slices of the batch add the tour's and
> the advice box's readings to this class. A text in a scroller is measured as far as the scroller shows it: a page
> that scrolls by design (the founding page in a short window) is not faulted for the part it scrolls away.

**Uses:** [Tour](Tour.md) (20), [UserInterface](UserInterface.md) (14), [FirstHour](FirstHour.md) (13), [BottomConsole](BottomConsole.md) (9), [Alerts](Alerts.md) (8), [AlertRow](AlertRow.md) (7), [Game](Game.md) (6), [FollowBench](FollowBench.md) (6), [FoundingScreen](FoundingScreen.md) (6), [OpeningPolicies](OpeningPolicies.md) (5), [PagePictures](PagePictures.md) (4), [Palette](Palette.md) (3), [GamePrefs](GamePrefs.md) (3), [HeadlineTile](HeadlineTile.md) (3), [EarthSite](EarthSite.md) (2), [FrameBench](FrameBench.md) (2), [HeadlineRow](HeadlineRow.md) (2), [LaunchNoteScreen](LaunchNoteScreen.md) (1), [Frame](Frame.md) (1), [BuildScreen](BuildScreen.md) (1), [TaxPolicy](TaxPolicy.md) (1), [Founding](Founding.md) (1), [PeopleScreen](PeopleScreen.md) (1), [FinancesScreen](FinancesScreen.md) (1)

**Used by (1):** [FirstHourCheck](FirstHourCheck.md)

## Sections

| line | section |
|---:|---|
| 102 | · the names the harness asserts against |
| 127 | · the window's moves |
| 177 | · readings: the window |
| 274 | · readings: the founding page |
| 354 | · readings: the popup |
| 359 | · the advice box: the console's quick-build wing (TOUR1) |
| 518 | · the tutorial: the offer, the eight cards and the menu's button (TOUR1, TOUR2) |
| 927 | · the first hour's plain labels, found by their ids (TOUR1, section 7) |
| 1011 | · what is wrong with the page |
| 1099 | · the machinery |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 54 | `FirstHourBench.ARRIVE_MS` | `150` | How long a press is left before the window is read (ms). |
| 57 | `FirstHourBench.POLL_MS` | `50` | How long the screen's thread is polled between readings of a wait (ms). |

## Fields (state)

| line | field | says |
|---:|---|---|
| 59 | `private UserInterface ui` |  |
| 60 | `private Stage stage` |  |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 51 | 1129 | **type** `public final class FirstHourBench` | The real window for FirstHourCheck (TOUR1): made as a player's launch makes it, or as every bench makes it, on a scratch city; the main menu's New city, the founding page's spot, name and card, and the opening policie... |
| 63 | 17 | `public FirstHourBench(Game g, boolean launched, double width, double height) throws Exception` | The window at this size: launched, as JavaFX makes a player's; otherwise as every bench makes its own. |
| 82 | 3 | `public static String startJavaFx()` | Why JavaFX cannot start here, or null when it is up. |
| 87 | 14 | `public void close() throws Exception` | The window put away, its timers stopped and its screens let go (OpeningBench.close's reasons). |

### the names the harness asserts against (lines 102-126)

| line | len | member | says |
|---:|---:|---|---|
| 104 | 1 | `public static String noteScreen()` |  |
| 105 | 1 | `public static String foundingScreen()` |  |
| 106 | 1 | `public static String popup()` |  |
| 107 | 1 | `public static String mapScreen()` |  |
| 110 | 1 | `public static String buildScreen()` | The screens the advice's steps open, by the names clearMenu() is given: Build's, Policy's, the Finances tab's (whose Borrow area is financeArea()) and City History's. |
| 111 | 1 | `public static String policyScreen()` |  |
| 112 | 1 | `public static String financesScreen()` |  |
| 113 | 1 | `public static String historyScreen()` |  |
| 116 | 1 | `public static double nextWidth()` | The width the advice's next step is broken at where the row has the room (BottomConsole.NEXT_WIDTH). |
| 119 | 1 | `public static double wingTall()` | The height a wing stands in the console (BottomConsole.WING_TALL): the caption's line and the words under it are all of it. |
| 122 | 1 | `public static List<String> dialKeys()` | The five dials the opening policies read, by their keys (OpeningPolicies.DIALS). |
| 125 | 1 | `public static double dialNow(String key, TaxPolicy policy)` | A dial's value in a policy, as the popup reads it (OpeningPolicies.Dial.now). |

### the window's moves (lines 127-176)

| line | len | member | says |
|---:|---:|---|---|
| 130 | 3 | `public void toMenu() throws Exception` | The launch note's OK pressed if the note is up, so the window stands on the main menu. |
| 135 | 1 | `public void found(Founding choices) throws Exception` | A city founded with these choices (the founding screen's Found, and Enter on it, end here): the opening policies come up. |
| 138 | 4 | `public void key(KeyCode code) throws Exception` | A key pressed on the window through the scene's filters, and let go. |
| 144 | 4 | `public void keyHeld(KeyCode code, int presses) throws Exception` | A key held down: pressed this many times without a release between (the keyboard's repeat), then let go. |
| 149 | 5 | `private void keyEvent(javafx.event.EventType<KeyEvent> type, KeyCode code)` |  |
| 156 | 7 | `public void press(String words) throws Exception` | The button with these words pressed. |
| 165 | 3 | `public void typeName(String words) throws Exception` | The city's name typed into the founding page's field, as a player types it. |
| 170 | 6 | `public void stage(String key, double value) throws Exception` | A value staged on the popup, as a dial moved leaves it, and the popup drawn again. |

### readings: the window (lines 177-273)

| line | len | member | says |
|---:|---:|---|---|
| 179 | 1 | `private<T> T read(Callable<T> c) throws Exception` |  |
| 182 | 1 | `public String screen() throws Exception` | The screen on show (UserInterface.currentScreen). |
| 185 | 10 | `public List<String> words() throws Exception` | Every word on show, in the order drawn: the title layer's while it is up, else the middle column's. |
| 197 | 1 | `public boolean hasButton(String words) throws Exception` | Whether a button with these words is on show. |
| 200 | 10 | `public List<String> menuColumn() throws Exception` | The main menu's column, top to bottom: each of its buttons' words, the face's first label (TOUR2: the tutorial a row of it). |
| 212 | 7 | `public int buttonCount(String words) throws Exception` | How many buttons on show have these words. |
| 221 | 9 | `public String menuUnder(String words) throws Exception` | The words under the menu button with these words, its face's second label; null with none. |
| 232 | 3 | `public boolean menuFilled(String words) throws Exception` | Whether the menu button with these words is drawn filled, the accent's blue, as the menu's first choice is. |
| 237 | 1 | `public double buttonHeight(String words) throws Exception` | The height the button with these words is drawn at; NaN with none. |
| 240 | 1 | `public String focusedButton() throws Exception` | The words of the button with the keyboard's focus; null where no button has it. |
| 243 | 1 | `public boolean isDefault(String words) throws Exception` | Whether the button with these words is the one Enter presses. |
| 246 | 1 | `public boolean enabled(String words) throws Exception` | Whether the button with these words can be pressed. |
| 249 | 11 | `public double top(String words) throws Exception` | The top of a button or a line of words on show, in the scene's pixels; NaN where there is none. |
| 262 | 11 | `public double scrollRoom() throws Exception` | How far the page on show can scroll, in pixels of its content (0 where it stands whole). |

### readings: the founding page (lines 274-353)

| line | len | member | says |
|---:|---:|---|---|
| 277 | 1 | `public boolean earthKnown() throws Exception` | Whether the founding page has heard back about the Earth's data (it is looked for off the screen's thread). |
| 280 | 1 | `public boolean onEarth() throws Exception` | Whether the founding page is on the real Earth (the chip), and not on a generated world. |
| 283 | 1 | `public boolean spotChosen() throws Exception` | Whether a spot is chosen on the globe. |
| 286 | 1 | `public double[] spot() throws Exception` | The spot's latitude and longitude, degrees (NaN until one is chosen). |
| 289 | 1 | `public String spotPlace() throws Exception` | The place the spot was picked by (Random spot's or the search's), or null for a click or no spot. |
| 292 | 1 | `public boolean cardMeasured() throws Exception` | Whether the spot's card has been measured. |
| 295 | 1 | `public boolean goodStart() throws Exception` | Whether the spot's card makes a good first city, as the quick start asks (FoundingScreen.goodStart), and its warnings. |
| 296 | 3 | `public List<String> cardWarnings() throws Exception` |  |
| 299 | 1 | `public static int quickTries()` |  |
| 306 | 17 | `public boolean generatedDuringQuickStart() throws Exception` | REV-TOUR1's race, replayed: the quick start begun and Generated pressed in one FX turn, so its draws are still on the worker; then the worker drained and its answer let land. |
| 325 | 1 | `public String nameShown() throws Exception` | What the name field holds. |
| 328 | 3 | `public boolean nameEditable() throws Exception` | Whether the name field can be typed in. |
| 333 | 4 | `public boolean searchOnShow() throws Exception` | Whether the search field is on show and can be typed in. |
| 339 | 8 | `public boolean until(long ms, Callable<Boolean> condition) throws Exception` | The condition (read through this bench, on the caller's thread) waited for, up to so many milliseconds: whether it came true. |
| 348 | 5 | `private Object field(String name) throws ReflectiveOperationException` |  |

### readings: the popup (lines 354-358)

| line | len | member | says |
|---:|---:|---|---|
| 357 | 1 | `public List<String> staged() throws Exception` | Every change staged on the popup, in its words. |

### the advice box: the console's quick-build wing (TOUR1) (lines 359-517)

| line | len | member | says |
|---:|---:|---|---|
| 362 | 6 | `public void openCity() throws Exception` | A city played before the window opened, put in it as a load puts one (FrameBench's way): its map, its rail, its console. |
| 370 | 8 | `public void quickOnLeft() throws Exception` | The console's quick-build wing on the left, the other wing the money's, the console unfolded and drawn: where the advice stands. |
| 380 | 1 | `public boolean consoleShown() throws Exception` | Whether the console is on show. |
| 383 | 6 | `public void stepMonth() throws Exception` | One month by hand, as the clock lands it (Game.toggleNextMonth()), and the window drawn again. |
| 391 | 1 | `public void toGround() throws Exception` | The window's screen put back on the map, where the console is: Frame.showGround(). |
| 394 | 6 | `public void dismissAll() throws Exception` | Every alert on the row put away, one at a time, as the Dismiss button does (UserInterface.dismissAlert()). |
| 402 | 1 | `public void openAlertPage(Alerts.Page page, Alerts.Kind kind) throws Exception` | The alert's page opened as the alert card's own button opens it (AlertsScreen.go()). |
| 405 | 1 | `public String financeArea() throws Exception` | The Finances tab's area on show or last shown (null: its hub). |
| 408 | 1 | `public boolean running() throws Exception` | Whether the clock runs. |
| 411 | 7 | `public java.util.Set<FirstHour.Step> seen() throws Exception` | The first hour's steps whose page the player opened in this window (UserInterface.seenSteps), a copy. |
| 420 | 3 | `public FirstHour.Next expectedNext() throws Exception` | The next step as the model gives it for what the window stands on: the city's own fresh row, the clock, the seen steps. |
| 425 | 1 | `public int adviceTiles() throws Exception` | How many tiles the advice shows in the quick-build wing at its last draw (BottomConsole.quickShown()). |
| 428 | 1 | `public int lastTiles() throws Exception` | How many tiles YOUR LAST shows in the quick-build wing at its last draw (BottomConsole.quickShown()). |
| 431 | 6 | `public String adviceLines() throws Exception` | The advice group's words under its caption, as drawn, one line to a "\n": null where the advice has tiles in their place. |
| 439 | 4 | `public String adviceWords() throws Exception` | The advice's words in one line: the lines joined, the arrow's no-break space as the space it looks. |
| 445 | 3 | `public boolean adviceIsLink() throws Exception` | Whether the advice's words are a door: a click does something, and the hand shows under the pointer. |
| 450 | 3 | `public String adviceStyle() throws Exception` | The advice's words' style as it stands at rest (the link's own: the accent, the hand, no underline until the pointer is over it); null where the advice has tiles. |
| 455 | 8 | `public double[] adviceBox() throws Exception` | The advice's words in the scene: {x, y, width, height}; null where the advice has tiles. |
| 465 | 7 | `public double[] quickWingBox() throws Exception` | The quick-build wing's own box in the scene: {x, y, width, height}. |
| 474 | 7 | `public void clickAdvice() throws Exception` | A click on the advice's words, as the pointer makes one. |
| 483 | 9 | `public List<String> consoleWords() throws Exception` | The words the console shows, every label on show in its wings, one to a label, in the order drawn. |
| 498 | 7 | `public List<String> consoleFaults() throws Exception` | What is wrong with the console: words past the window, cut short or over other words (faults()' rules, on the quick-build wing, the left one quickOnLeft() makes), and every word and door of the console nearer than its... |
| 507 | 10 | `private Labeled adviceBody()` | The advice group's body, a label, or null where the advice shows tiles (or no console is drawn). |

### the tutorial: the offer, the eight cards and the menu's button (TOUR1, TOUR2) (lines 518-926)

| line | len | member | says |
|---:|---:|---|---|
| 521 | 1 | `public static double ringPad()` | The tour's own dials, for the harness to assert against: the ring's padding, the card's margin from the window and its gap from the ring, and its width. |
| 522 | 1 | `public static double cardMargin()` |  |
| 523 | 1 | `public static double cardGap()` |  |
| 524 | 1 | `public static double cardWidth()` |  |
| 525 | 1 | `public static double railCardWidth()` |  |
| 526 | 1 | `public static double cardNarrowest()` |  |
| 529 | 1 | `public static String layerId()` | The ids of the tour's own layer, card and ring. |
| 532 | 1 | `public static int normalSpeed()` | The speed step the clock starts a city at (1x): a clock run at the slowest step, 0, lands no month while a check is made. |
| 535 | 1 | `public boolean tourUp() throws Exception` | The offer or a card is up. |
| 538 | 1 | `public boolean offerUp() throws Exception` | The offer is what is up. |
| 541 | 1 | `public int tourIndex() throws Exception` | The card on show (0 for the first) and how many cards there are. |
| 542 | 1 | `public int tourCount() throws Exception` |  |
| 545 | 1 | `public double[] windowSize() throws Exception` | The window's size, as the scene has it. |
| 548 | 1 | `public String railPage() throws Exception` | The rail page the screen on show belongs to ("" for none): what a card's page is held against. |
| 551 | 1 | `public List<String> railKeys() throws Exception` | The rail's own keys, top to foot (UserInterface.railKeys(), from the tabs the rail is drawn from). |
| 554 | 1 | `public List<String> railLabels() throws Exception` | The rail's own names, top to foot, as its buttons say them (UserInterface.railLabel()). |
| 557 | 7 | `public List<String> railIds() throws Exception` | The ids on the rail's buttons as the window drew them, top to foot (null for a button with none). |
| 566 | 7 | `public int carriers(String id) throws Exception` | Every node of the window (under its own layers, not the tour's) that carries this id, shown or not. |
| 575 | 6 | `public void clock(boolean running, int speed) throws Exception` | The clock set as a player leaves it: running or paused, at this step of the speed ladder. |
| 583 | 1 | `public int speed() throws Exception` | The clock's step on the speed ladder. |
| 586 | 1 | `public void menu() throws Exception` | The main menu opened as Esc opens it, over the city. |
| 589 | 7 | `public void loadSlot(int slot) throws Exception` | A saved city loaded as the Load page's rows load it (UserInterface.loadSlot). |
| 603 | 3 | **type** `public record Stand(String stop, String page, String control, int carriers, boolean shown, boolean same, bo...` | What a card stands on in the window now, in the scene's pixels ({x, y, width, height}; null for none): its title, words, the words of its body (chips, letters, warnings, the rail's entries, the keys, the switch's row)... |
| 613 | 66 | `public Stand stand() throws Exception` | The card on show as the window draws it, read independently of the tour's own idea of it: its control found by its id among the window's own layers, whether it is on show and whole, the ring, the card, the card's word... |
| 680 | 1 | `private static double[] box(Bounds b)` |  |
| 683 | 3 | `private static String nameOf(Button b)` | A button by its words, or by its name where it shows none (the card's ×, Skip tour). |
| 688 | 8 | `public void tourPress(String words) throws Exception` | The tour card's button with these words pressed (Next, Turn it on, Start the city, Show me, Skip, the × by its name Skip tour). |
| 698 | 1 | `public boolean tourSwitch() throws Exception` | Automatic building's switch on its card, clicked as a pointer clicks it; false where the card on show has none. |
| 701 | 1 | `public boolean tourSwitch(javafx.scene.input.MouseButton button) throws Exception` | ...clicked with this button of the pointer (a right-click: SECONDARY). |
| 704 | 17 | `public boolean tourSwitch(javafx.scene.input.MouseButton button, int clicks) throws Exception` | ...this many times in one go, as a double-click (2) delivers its clicks: counts 1, 2, ..., each to the switch then under the pointer. |
| 723 | 6 | `public String tourSwitchWords() throws Exception` | The switch's words as the card has them for a reader ("Automatic building: on"), null where the card on show has none. |
| 735 | 16 | `public List<String> warningsExpected() throws Exception` | The warnings card's words as the alert row stands now, from the alerts' own readings and not the card's formatter (REV-TOUR2 11): the row's first FirstHour.WARNINGS_SHOWN, each its reading's figure where it has one an... |
| 753 | 9 | `public List<String> warningTonesExpected() throws Exception` | The tone each warning should be drawn in, by the alert row (an alert's isBad) or the example's own: "red" or "amber", in order. |
| 764 | 16 | `public List<String> warningTones() throws Exception` | The tone each warning on the card is drawn in, by its words' colour: "red" (Palette.BAD), "amber" (Palette.WARN) or another colour's name, in order. |
| 782 | 3 | `public int alertCount() throws Exception` | How many alerts the window's alert row carries now. |
| 787 | 1 | `public String pickedAt(double x, double y) throws Exception` | The topmost of the window's own layers that takes a pointer at this point of the scene, by its id or class: where a real press there would land. |
| 789 | 8 | `private Node topAt(double x, double y)` |  |
| 799 | 1 | `public void pressAt(double x, double y) throws Exception` | A press, its release and its click at this point of the scene, delivered to the layer a real pointer would land on. |
| 802 | 12 | `public void pressAt(double x, double y, javafx.scene.input.MouseButton button) throws Exception` | ...with this button of the pointer (a right-click: SECONDARY). |
| 816 | 8 | `public void scrollAt(double x, double y) throws Exception` | A scroll of the wheel at this point of the scene, delivered to the layer a real pointer would land on. |
| 826 | 6 | `public double pageScroll() throws Exception` | The page's own scroller's position (0 to 1; -1 where the page has none): what a wheel over the layer must leave alone. |
| 834 | 9 | `public double[] centreOf(String id) throws Exception` | The centre in the scene of the first node of the window's own layers with this id that is on show; null where none is. |
| 845 | 1 | `public void foldConsole() throws Exception` | The console folded, as its own button folds it. |
| 848 | 3 | `public void dropId(String id) throws Exception` | The id taken off every node of the window's own layers that carries it, as a screen that no longer sets it would leave them: the fixture for a control the tour cannot find. |
| 853 | 4 | `public boolean belowView(String id) throws Exception` | Whether the first laid node with this id lies wholly below the view of the scroller it stands in: automatic building's card under a short window's fold (REV-TOUR2 2). |
| 859 | 13 | `public double[] inView(String id) throws Exception` | The first laid node with this id, its top and foot in the scene, and the top and foot of the scroller's view it stands in; null where it has none. |
| 874 | 5 | `private static boolean laid(Node n)` | Whether a node is laid in the window, read here and not through the tour: in the scene, it and every ancestor visible, with a size. |
| 881 | 1 | `public void mapKey() throws Exception` | The map's key put out or folded by its button beside the zoom, a click on it as the mouse makes one (FrameBench.zoomButton(2), NeedsBarCheck 10). |
| 884 | 1 | `public boolean goalAside() throws Exception` | Whether the goal card stands aside because the map's key, out, covers its place (GoalCard.covered(), REV-TOUR2 7). |
| 887 | 1 | `public void openBuild(String category) throws Exception` | Build opened on this category, as its strip opens it; and the category Build keeps, which the rail opens it on. |
| 888 | 1 | `public String buildCategory() throws Exception` |  |
| 891 | 1 | `public void openFinances(String area) throws Exception` | Finances opened on this area (Borrow), as its hub's door opens it (financeArea() reads it back). |
| 894 | 1 | `public void openPolicy(String area) throws Exception` | Policy opened on this area (Taxes), as its hub's door opens it; and the area open (null: the hub). |
| 895 | 1 | `public String policyArea() throws Exception` |  |
| 898 | 1 | `public int layerCount() throws Exception` | How many layers the window stacks (the window's own, the menu's, a dialog, the tour's). |
| 901 | 1 | `public void rail(String key) throws Exception` | A rail page opened as its button opens it. |
| 904 | 6 | `public void resize(double width, double height) throws Exception` | The window made another size, and drawn at it. |
| 912 | 4 | `public void tourPicture(File folder, String name) throws Exception` | The window as it stands, as a PNG named for the card, into this folder (the notes' pictures). |
| 918 | 8 | `public static String buildings(Game g)` | A buildings summary of the city for the harness's "untouched" comparison: every template's name and how many stand. |

### the first hour's plain labels, found by their ids (TOUR1, section 7) (lines 927-1010)

| line | len | member | says |
|---:|---:|---|---|
| 930 | 11 | `public List<String> windowWords() throws Exception` | Every word on show in the window's own layer (the tour's is another): the strip, the rail, the page, the console and the alert row, one to a label or run of text. |
| 943 | 1 | `public List<String> headerFaults() throws Exception` | What is wrong with the strip across the top of the window (faults()' rules on the header): words past the window, cut short, over other words. |
| 946 | 7 | `public double[] stripRoom() throws Exception` | The strip's tiles: the width they need whole, their figures never cut (HeadlineRow's least width), and the width the row has: {needed, room}. |
| 955 | 1 | `public List<String> chipNames() throws Exception` | The alert chip's names as the row draws them (AlertRow.names()). |
| 958 | 1 | `public static String firstRateFigure(boolean based, int months, boolean narrow)` | The INFLATION tile's figure before the first rate, as the screen builds it (UserInterface.firstRateFigure). |
| 959 | 1 | `public static String firstRate()` |  |
| 960 | 1 | `public static String firstRateNarrow()` |  |
| 963 | 1 | `public String gdpLine() throws Exception` | The line the strip's GDP tile draws beside its figure, "" where the row left it out (HeadlineRow: a line without the room). |
| 966 | 12 | `String tileLine(String label) throws Exception` | A strip tile's line: its visible labels are its label, its figure and its line, in that order; "" where it draws none. |
| 980 | 1 | `public static String treasuryState(Game g)` | The word the strip's treasury block shows beside the cash for this city's open alerts (HeadlineTile.stateOf): "" where none is about it. |
| 983 | 1 | `public static String noneFree()` | The OUT OF WORK tile's line, in its narrow form and its normal one (the wide form where no one is free is CityNeeds.NO_WORKERS_FREE). |
| 984 | 1 | `public static String joblessNormal()` |  |
| 987 | 1 | `public static String growthAt24()` | The GDP tile's line in the second year, wide and narrow. |
| 988 | 1 | `public static String growthAt24Narrow()` |  |
| 991 | 1 | `public static String bookWords(Game g)` | The console's debt link for this city, and the words it is made of; the console's rollover tail, and the OWED figure's note as the console's own reading builds it. |
| 992 | 1 | `public static String debts()` |  |
| 993 | 1 | `public static String noDebts()` |  |
| 994 | 1 | `public static String rollsWords(Game g)` |  |
| 995 | 1 | `public static String owedNote()` |  |
| 996 | 1 | `public static String owedNote(Game g)` |  |
| 999 | 1 | `public static String outOfWorkNote(double jobless, double unemployed, long unfilled)` | The People page's note for the OUT OF WORK figure, as the page builds it (PeopleScreen.outOfWorkNote). |
| 1002 | 1 | `public static List<String> rolloverChips()` | The rollover chips' words on the Finances page (FinancesScreen.ROLLOVER_CHIPS). |
| 1005 | 1 | `public static String shortName(Alerts.Kind kind)` | What the alert chip calls an amber of this kind (AlertRow.shortName), and the four short names TOUR1 gave. |
| 1006 | 1 | `public static String bankTrust()` |  |
| 1007 | 1 | `public static String bankCapital()` |  |
| 1008 | 1 | `public static String firmsBust()` |  |
| 1009 | 1 | `public static String dollarDebt()` |  |

### what is wrong with the page (lines 1011-1098)

| line | len | member | says |
|---:|---:|---|---|
| 1018 | 3 | `public List<String> faults() throws Exception` | What is wrong with the page in the window it has: words past the window's side or foot, words cut short, words over words (OpeningBench.faults' rules for the whole page on show). |
| 1023 | 35 | `private List<String> faultsOn(Node root)` | faults()' rules for whatever is under this node, on the screen's thread. |
| 1064 | 21 | `public List<String> over(String words) throws Exception` | What the button with these words stands over: every other button whose face it overlaps, and every word outside it that it covers, and whether it is inside the window. |
| 1087 | 4 | `public void picture(File file) throws Exception` | The window as it stands, as a PNG (the notes' pictures). |
| 1093 | 5 | `public boolean fxFree(long ms) throws Exception` | Whether the screen's thread is free: a task put on it now runs within so many milliseconds. |

### the machinery (lines 1099-1179)

| line | len | member | says |
|---:|---:|---|---|
| 1102 | 3 | `private Node page()` | The page on show: the title layer's content while it is over the window, else the middle column. |
| 1106 | 7 | `private Button find(String words)` |  |
| 1115 | 6 | `private static String buttonWords(Button b)` | A button's words: its own, or the first label of its graphic (the main menu's buttons). |
| 1123 | 13 | `private static Bounds shown(Node n)` | A node's box in the scene as far as the scrollers it stands in show it; null where they show none of it. |
| 1137 | 4 | `private static boolean isIn(Node n, Node in)` |  |
| 1142 | 4 | `private static boolean visible(Node n)` |  |
| 1147 | 4 | `private static boolean inTextBox(Node n)` |  |
| 1152 | 1 | **type** `private interface Act` |  |
| 1152 | 1 | `void run() throws Exception` _(in FirstHourBench.Act)_ |  |
| 1154 | 5 | `private void act(Act a) throws Exception` |  |
| 1160 | 4 | `private static void walk(Node n, java.util.function.Consumer<Node> each)` |  |
| 1166 | 13 | `private void settle() throws Exception` | Pulses and their layout, as the other benches settle. |

