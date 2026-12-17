# FirstHourBench.java - 2,080 lines · 269 methods · 3 constants · interface

`ham/citybuildersim/ui/FirstHourBench.java` - generated 2026-12-17 by CodeMap; line numbers are as of that run.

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

**Uses:** [Tour](Tour.md) (31), [FollowBench](FollowBench.md) (20), [UserInterface](UserInterface.md) (16), [FirstHour](FirstHour.md) (14), [LeastWindow](LeastWindow.md) (10), [BottomConsole](BottomConsole.md) (9), [Alerts](Alerts.md) (9), [Game](Game.md) (7), [AlertRow](AlertRow.md) (7), [FoundingScreen](FoundingScreen.md) (6), [MapView](MapView.md) (6), [OpeningPolicies](OpeningPolicies.md) (5), [PolicyScreen](PolicyScreen.md) (5), [LandMap](LandMap.md) (5), [PagePictures](PagePictures.md) (4), [Palette](Palette.md) (3), [GamePrefs](GamePrefs.md) (3), [HeadlineTile](HeadlineTile.md) (3), [BuildScreen](BuildScreen.md) (2), [MenuGlobe](MenuGlobe.md) (2), [EarthSite](EarthSite.md) (2), [FrameBench](FrameBench.md) (2), [HeadlineRow](HeadlineRow.md) (2), [BuildAdvice](BuildAdvice.md) (1), [LaunchNoteScreen](LaunchNoteScreen.md) (1), [Frame](Frame.md) (1), [TaxPolicy](TaxPolicy.md) (1), [Founding](Founding.md) (1), [Sector](Sector.md) (1), [LandMarket](LandMarket.md) (1)... and 6 more

**Used by (3):** [AlertsCheck](AlertsCheck.md), [BuildAdviceCheck](BuildAdviceCheck.md), [FirstHourCheck](FirstHourCheck.md)

## Sections

| line | section |
|---:|---|
| 112 | · the names the harness asserts against |
| 141 | · the window's moves |
| 228 | · readings: the window |
| 325 | · readings: the founding page |
| 405 | · readings: the popup |
| 410 | · the advice box: the console's quick-build wing (TOUR1) |
| 569 | · the tutorial: the offer, the eight cards and the menu's button (TOUR1, TOUR2) |
| 950 | · the input fence's table (REV-TOUR2 delta 3) |
| 1001 | · what the fence's two rules are shown on (REV-TOUR2 delta 5) |
| 1253 | · the pointer, as the scene routes it (REV-TOUR2 delta 5) |
| 1821 | · the first hour's plain labels, found by their ids (TOUR1, section 7) |
| 1906 | · what is wrong with the page |
| 1994 | · the machinery |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 55 | `FirstHourBench.ARRIVE_MS` | `50` | How long a press is left before the window is read (ms). |
| 58 | `FirstHourBench.POLL_MS` | `50` | How long the screen's thread is polled between readings of a wait (ms). |
| 1476 | `FirstHourBench.SPOT` | `55` | The middle of the scratch spot, in the scene. |

## Fields (state)

| line | field | says |
|---:|---|---|
| 60 | `private UserInterface ui` |  |
| 61 | `private Stage stage` |  |
| 1187 | `private final List<String> heard` | From here, each press, click and typed character the window's own filters hear, by its type and what it went to (describe()); heard() ends it and says them. |
| 1188 | `private javafx.event.EventHandler<Event> ear` |  |
| 1263 | `private Node pressTarget` | The node a gesture's first press went to, and what it hung from then, kept while any button is down, as the scene keeps its press target (Scene.MouseHandler's pdrEventTarget, JavaFX 21): a second button's press and ev... |
| 1264 | `private List<Node> pressHung` |  |
| 1266 | `private boolean pdr` | The first press is out (Scene's pdrInProgress): a removal from the chain from here on trims it. |
| 1268 | `private final List<Node> watched` | The chain as the press found it, each node's scene watched for its removal. |
| 1269 | `private final javafx.beans.value.ChangeListener<Scene> trim` |  |
| 1270 | `private final java.util.EnumSet<javafx.scene.input.MouseButton> buttonsDown` |  |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 52 | 2029 | **type** `public final class FirstHourBench` | The real window for FirstHourCheck (TOUR1): made as a player's launch makes it, or as every bench makes it, on a scratch city; the main menu's New city, the founding page's spot, name and card, and the opening policie... |
| 64 | 18 | `public FirstHourBench(Game g, boolean launched, double width, double height) throws Exception` | The window at this size: launched, as JavaFX makes a player's; otherwise as every bench makes its own. |
| 84 | 3 | `public static String startJavaFx()` | Why JavaFX cannot start here, or null when it is up. |
| 89 | 14 | `public void close() throws Exception` | The window put away, its timers stopped and its screens let go (OpeningBench.close's reasons). |
| 105 | 1 | **type** `public record Order(String action, String shortfall, String words)` | The same card supplies both the narrow button and the wide one. |
| 107 | 4 | `public static Order recommendation(Game game, BuildAdvice.Suggestion suggestion)` |  |

### the names the harness asserts against (lines 112-140)

| line | len | member | says |
|---:|---:|---|---|
| 114 | 1 | `public static String noteScreen()` |  |
| 115 | 1 | `public static String foundingScreen()` |  |
| 116 | 1 | `public static String popup()` |  |
| 118 | 1 | `public static String tourLayerId()` | The tour's layer by the name describe() gives it. |
| 119 | 1 | `public static String mapScreen()` |  |
| 122 | 1 | `public static String growthWords(double factor)` | The screens the advice's steps open, by the names clearMenu() is given: Build's, Policy's, the Finances tab's (whose Borrow area is financeArea()) and City History's. |
| 124 | 1 | `public static String buildScreen()` |  |
| 125 | 1 | `public static String policyScreen()` |  |
| 126 | 1 | `public static String financesScreen()` |  |
| 127 | 1 | `public static String historyScreen()` |  |
| 130 | 1 | `public static double nextWidth()` | The width the advice's next step is broken at where the row has the room (BottomConsole.NEXT_WIDTH). |
| 133 | 1 | `public static double wingTall()` | The height a wing stands in the console (BottomConsole.WING_TALL): the caption's line and the words under it are all of it. |
| 136 | 1 | `public static List<String> dialKeys()` | The five dials the opening policies read, by their keys (OpeningPolicies.DIALS). |
| 139 | 1 | `public static double dialNow(String key, TaxPolicy policy)` | A dial's value in a policy, as the popup reads it (OpeningPolicies.Dial.now). |

### the window's moves (lines 141-227)

| line | len | member | says |
|---:|---:|---|---|
| 144 | 3 | `public void toMenu() throws Exception` | The launch note's OK pressed if the note is up, so the window stands on the main menu. |
| 149 | 1 | `public void found(Founding choices) throws Exception` | A city founded with these choices (the founding screen's Found, and Enter on it, end here): the opening policies come up. |
| 152 | 4 | `public void key(KeyCode code) throws Exception` | A key pressed on the window through the scene's filters, and let go. |
| 158 | 4 | `public void keyHeld(KeyCode code, int presses) throws Exception` | A key held down: pressed this many times without a release between (the keyboard's repeat), then let go. |
| 163 | 5 | `private void keyEvent(javafx.event.EventType<KeyEvent> type, KeyCode code)` |  |
| 170 | 7 | `public void press(String words) throws Exception` | The button with these words pressed. |
| 179 | 5 | `public int pinCount() throws Exception` | The number of cities, including those on the hidden side, or -1 until the slot read has finished. |
| 186 | 6 | `public void saveForGlobe() throws Exception` | Take the same picture as the pause box's Main menu after a scratch save. |
| 194 | 4 | `public boolean nightShown() throws Exception` | The night layer is a sibling of the globe. |
| 200 | 14 | `public boolean film(String action, boolean press) throws Exception` | The film control has no word on its face. |
| 216 | 3 | `public void typeName(String words) throws Exception` | The city's name typed into the founding page's field, as a player types it. |
| 221 | 6 | `public void stage(String key, double value) throws Exception` | A value staged on the popup, as a dial moved leaves it, and the popup drawn again. |

### readings: the window (lines 228-324)

| line | len | member | says |
|---:|---:|---|---|
| 230 | 1 | `private<T> T read(Callable<T> c) throws Exception` |  |
| 233 | 1 | `public String screen() throws Exception` | The screen on show (UserInterface.currentScreen). |
| 236 | 10 | `public List<String> words() throws Exception` | Every word on show, in the order drawn: the title layer's while it is up, else the middle column's. |
| 248 | 1 | `public boolean hasButton(String words) throws Exception` | Whether a button with these words is on show. |
| 251 | 10 | `public List<String> menuColumn() throws Exception` | The main menu's column, top to bottom: each of its buttons' words, the face's first label (TOUR2: the tutorial a row of it). |
| 263 | 7 | `public int buttonCount(String words) throws Exception` | How many buttons on show have these words. |
| 272 | 9 | `public String menuUnder(String words) throws Exception` | The words under the menu button with these words, its face's second label; null with none. |
| 283 | 3 | `public boolean menuFilled(String words) throws Exception` | Whether the menu button with these words is drawn filled, the accent's blue, as the menu's first choice is. |
| 288 | 1 | `public double buttonHeight(String words) throws Exception` | The height the button with these words is drawn at; NaN with none. |
| 291 | 1 | `public String focusedButton() throws Exception` | The words of the button with the keyboard's focus; null where no button has it. |
| 294 | 1 | `public boolean isDefault(String words) throws Exception` | Whether the button with these words is the one Enter presses. |
| 297 | 1 | `public boolean enabled(String words) throws Exception` | Whether the button with these words can be pressed. |
| 300 | 11 | `public double top(String words) throws Exception` | The top of a button or a line of words on show, in the scene's pixels; NaN where there is none. |
| 313 | 11 | `public double scrollRoom() throws Exception` | How far the page on show can scroll, in pixels of its content (0 where it stands whole). |

### readings: the founding page (lines 325-404)

| line | len | member | says |
|---:|---:|---|---|
| 328 | 1 | `public boolean earthKnown() throws Exception` | Whether the founding page has heard back about the Earth's data (it is looked for off the screen's thread). |
| 331 | 1 | `public boolean onEarth() throws Exception` | Whether the founding page is on the real Earth (the chip), and not on a generated world. |
| 334 | 1 | `public boolean spotChosen() throws Exception` | Whether a spot is chosen on the globe. |
| 337 | 1 | `public double[] spot() throws Exception` | The spot's latitude and longitude, degrees (NaN until one is chosen). |
| 340 | 1 | `public String spotPlace() throws Exception` | The place the spot was picked by (Random spot's or the search's), or null for a click or no spot. |
| 343 | 1 | `public boolean cardMeasured() throws Exception` | Whether the spot's card has been measured. |
| 346 | 1 | `public boolean goodStart() throws Exception` | Whether the spot's card makes a good first city, as the quick start asks (FoundingScreen.goodStart), and its warnings. |
| 347 | 3 | `public List<String> cardWarnings() throws Exception` |  |
| 350 | 1 | `public static int quickTries()` |  |
| 357 | 17 | `public boolean generatedDuringQuickStart() throws Exception` | REV-TOUR1's race, replayed: the quick start begun and Generated pressed in one FX turn, so its draws are still on the worker; then the worker drained and its answer let land. |
| 376 | 1 | `public String nameShown() throws Exception` | What the name field holds. |
| 379 | 3 | `public boolean nameEditable() throws Exception` | Whether the name field can be typed in. |
| 384 | 4 | `public boolean searchOnShow() throws Exception` | Whether the search field is on show and can be typed in. |
| 390 | 8 | `public boolean until(long ms, Callable<Boolean> condition) throws Exception` | The condition (read through this bench, on the caller's thread) waited for, up to so many milliseconds: whether it came true. |
| 399 | 5 | `private Object field(String name) throws ReflectiveOperationException` |  |

### readings: the popup (lines 405-409)

| line | len | member | says |
|---:|---:|---|---|
| 408 | 1 | `public List<String> staged() throws Exception` | Every change staged on the popup, in its words. |

### the advice box: the console's quick-build wing (TOUR1) (lines 410-568)

| line | len | member | says |
|---:|---:|---|---|
| 413 | 6 | `public void openCity() throws Exception` | A city played before the window opened, put in it as a load puts one (FrameBench's way): its map, its rail, its console. |
| 421 | 8 | `public void quickOnLeft() throws Exception` | The console's quick-build wing on the left, the other wing the money's, the console unfolded and drawn: where the advice stands. |
| 431 | 1 | `public boolean consoleShown() throws Exception` | Whether the console is on show. |
| 434 | 6 | `public void stepMonth() throws Exception` | One month by hand, as the clock lands it (Game.toggleNextMonth()), and the window drawn again. |
| 442 | 1 | `public void toGround() throws Exception` | The window's screen put back on the map, where the console is: Frame.showGround(). |
| 445 | 6 | `public void dismissAll() throws Exception` | Every alert on the row put away, one at a time, as the Dismiss button does (UserInterface.dismissAlert()). |
| 453 | 1 | `public void openAlertPage(Alerts.Page page, Alerts.Kind kind) throws Exception` | The alert's page opened as the alert card's own button opens it (AlertsScreen.go()). |
| 456 | 1 | `public String financeArea() throws Exception` | The Finances tab's area on show or last shown (null: its hub). |
| 459 | 1 | `public boolean running() throws Exception` | Whether the clock runs. |
| 462 | 7 | `public java.util.Set<FirstHour.Step> seen() throws Exception` | The first hour's steps whose page the player opened in this window (UserInterface.seenSteps), a copy. |
| 471 | 3 | `public FirstHour.Next expectedNext() throws Exception` | The next step as the model gives it for what the window stands on: the city's own fresh row, the clock, the seen steps. |
| 476 | 1 | `public int adviceTiles() throws Exception` | How many tiles the advice shows in the quick-build wing at its last draw (BottomConsole.quickShown()). |
| 479 | 1 | `public int lastTiles() throws Exception` | How many tiles YOUR LAST shows in the quick-build wing at its last draw (BottomConsole.quickShown()). |
| 482 | 6 | `public String adviceLines() throws Exception` | The advice group's words under its caption, as drawn, one line to a "\n": null where the advice has tiles in their place. |
| 490 | 4 | `public String adviceWords() throws Exception` | The advice's words in one line: the lines joined, the arrow's no-break space as the space it looks. |
| 496 | 3 | `public boolean adviceIsLink() throws Exception` | Whether the advice's words are a door: a click does something, and the hand shows under the pointer. |
| 501 | 3 | `public String adviceStyle() throws Exception` | The advice's words' style as it stands at rest (the link's own: the accent, the hand, no underline until the pointer is over it); null where the advice has tiles. |
| 506 | 8 | `public double[] adviceBox() throws Exception` | The advice's words in the scene: {x, y, width, height}; null where the advice has tiles. |
| 516 | 7 | `public double[] quickWingBox() throws Exception` | The quick-build wing's own box in the scene: {x, y, width, height}. |
| 525 | 7 | `public void clickAdvice() throws Exception` | A click on the advice's words, as the pointer makes one. |
| 534 | 9 | `public List<String> consoleWords() throws Exception` | The words the console shows, every label on show in its wings, one to a label, in the order drawn. |
| 549 | 7 | `public List<String> consoleFaults() throws Exception` | What is wrong with the console: words past the window, cut short or over other words (faults()' rules, on the quick-build wing, the left one quickOnLeft() makes), and every word and door of the console nearer than its... |
| 558 | 10 | `private Labeled adviceBody()` | The advice group's body, a label, or null where the advice shows tiles (or no console is drawn). |

### the tutorial: the offer, the eight cards and the menu's button (TOUR1, TOUR2) (lines 569-949)

| line | len | member | says |
|---:|---:|---|---|
| 572 | 1 | `public static double ringPad()` | The tour's own dials, for the harness to assert against: the ring's padding, the card's margin from the window and its gap from the ring, and its width. |
| 573 | 1 | `public static double cardMargin()` |  |
| 575 | 1 | `public static double pressRoom()` | The middle of a ring's opening a card laid over the ring never covers (px square), Tour's. |
| 577 | 1 | `public static double ringWidth()` | How thick the ring's line is (px), Tour's. |
| 578 | 1 | `public static double cardGap()` |  |
| 579 | 1 | `public static double cardWidth()` |  |
| 580 | 1 | `public static double railCardWidth()` |  |
| 581 | 1 | `public static double cardNarrowest()` |  |
| 584 | 1 | `public static double menuFaceBig()` | The new player's first button's least height on the start screen (px). |
| 587 | 1 | `public static String layerId()` | The ids of the tour's own layer, card and ring. |
| 590 | 1 | `public static int normalSpeed()` | The speed step the clock starts a city at (1x): a clock run at the slowest step, 0, lands no month while a check is made. |
| 593 | 1 | `public boolean tourUp() throws Exception` | The offer or a card is up. |
| 596 | 1 | `public boolean offerUp() throws Exception` | The offer is what is up. |
| 599 | 1 | `public int tourIndex() throws Exception` | The card on show (0 for the first) and how many cards there are. |
| 600 | 1 | `public int tourCount() throws Exception` |  |
| 603 | 1 | `public double[] windowSize() throws Exception` | The window's size, as the scene has it. |
| 606 | 1 | `public String railPage() throws Exception` | The rail page the screen on show belongs to ("" for none): what a card's page is held against. |
| 609 | 1 | `public List<String> railKeys() throws Exception` | The rail's own keys, top to foot (UserInterface.railKeys(), from the tabs the rail is drawn from). |
| 612 | 1 | `public List<String> railLabels() throws Exception` | The rail's own names, top to foot, as its buttons say them (UserInterface.railLabel()). |
| 615 | 7 | `public List<String> railIds() throws Exception` | The ids on the rail's buttons as the window drew them, top to foot (null for a button with none). |
| 624 | 7 | `public int carriers(String id) throws Exception` | Every node of the window (under its own layers, not the tour's) that carries this id, shown or not. |
| 633 | 6 | `public void clock(boolean running, int speed) throws Exception` | The clock set as a player leaves it: running or paused, at this step of the speed ladder. |
| 641 | 1 | `public int speed() throws Exception` | The clock's step on the speed ladder. |
| 644 | 4 | `public void menu() throws Exception` | The main menu opened as Esc opens it, over the city. |
| 650 | 7 | `public void loadSlot(int slot) throws Exception` | A saved city loaded as the Load page's rows load it (UserInterface.loadSlot). |
| 664 | 3 | **type** `public record Stand(String stop, String page, String control, int carriers, boolean shown, boolean same, bo...` | What a card stands on in the window now, in the scene's pixels ({x, y, width, height}; null for none): its title, words, the words of its body (chips, letters, warnings, the rail's entries, the keys, the switch's row)... |
| 674 | 66 | `public Stand stand() throws Exception` | The card on show as the window draws it, read independently of the tour's own idea of it: its control found by its id among the window's own layers, whether it is on show and whole, the ring, the card, the card's word... |
| 741 | 1 | `private static double[] box(Bounds b)` |  |
| 744 | 3 | `private static String nameOf(Button b)` | A button by its words, or by its name where it shows none (the card's ×, Skip tour). |
| 749 | 1 | **type** `public record CardControl(String name, double[] box)` | A control of the tour's card: its name (a button's words, the × by its name, the switch as Tour.SWITCH_ID) and its box in the scene. |
| 756 | 1 | **type** `public record Step(String stop, double[] ring, double[] card, List<String> faults, List<CardControl> contro...` | The card on show as a press would meet it, read in one turn: its id, the ring and the card's boxes (null where none), what is wrong with the card (faultsOn), its controls, the control the scene picks under each one's ... |
| 759 | 21 | `public Step step() throws Exception` | The card on show, as Step reads it. |
| 782 | 7 | `private String controlAt(Node card, double x, double y)` | The card's control a press at this point of the scene lands in, by the scene's picking (deepAt): a button's name, Tour.SWITCH_ID, or null. |
| 794 | 9 | `public void tourFromStart(boolean auto) throws Exception` | The tour from its first card in one turn, as the menu's Tutorial starts it, with the clock stopped at its slowest step and automatic building on or off as a fixture sets it (no decision logged): the state the cards ar... |
| 805 | 11 | `public void pressOnce(double x, double y) throws Exception` | A press, its release and its click at this point of the scene, as pressAt delivers them, with one pass of the window's layout after for its wait. |
| 818 | 7 | `public double[] laidBoxOf(String id) throws Exception` | The first laid node with this id under the window's own layers, its whole box in the scene, out of the window or not; null where none is laid. |
| 827 | 8 | `public void tourPress(String words) throws Exception` | The tour card's button with these words pressed (Next, Turn it on, Start the city, Show me, Skip, the × by its name Skip tour). |
| 837 | 1 | `public boolean tourSwitch() throws Exception` | Automatic building's switch on its card, clicked as a pointer clicks it; false where the card on show has none. |
| 840 | 1 | `public boolean tourSwitch(javafx.scene.input.MouseButton button) throws Exception` | ...clicked with this button of the pointer (a right-click: SECONDARY). |
| 843 | 15 | `public boolean tourSwitch(javafx.scene.input.MouseButton button, int clicks) throws Exception` | ...this many times in one go, as a double-click (2) delivers its clicks: counts 1, 2, ..., each to the switch then under the pointer. |
| 860 | 6 | `public String tourSwitchWords() throws Exception` | The switch's words as the card has them for a reader ("Automatic building: on"), null where the card on show has none. |
| 872 | 17 | `public List<String> warningsExpected() throws Exception` | The warnings card's words as the alert row stands now, from the alerts' own readings and not the card's formatter (REV-TOUR2 11): the row's first FirstHour.WARNINGS_SHOWN, each its reading's figure where it has one an... |
| 891 | 9 | `public List<String> warningTonesExpected() throws Exception` | The tone each warning should be drawn in, by the alert row (an alert's isBad) or the example's own: "red" or "amber", in order. |
| 902 | 16 | `public List<String> warningTones() throws Exception` | The tone each warning on the card is drawn in, by its words' colour: "red" (Palette.BAD), "amber" (Palette.WARN) or another colour's name, in order. |
| 920 | 3 | `public int alertCount() throws Exception` | How many alerts the window's alert row carries now. |
| 925 | 7 | `public String pickedAt(double x, double y) throws Exception` | The topmost of the window's own layers that takes a pointer at this point of the scene, by its id or class: where a real press there would land. |
| 933 | 8 | `private Node topAt(double x, double y)` |  |
| 943 | 1 | `public void pressAt(double x, double y) throws Exception` | A press, its release and its click at this point of the scene, delivered to the layer a real pointer would land on. |
| 946 | 3 | `public void pressAt(double x, double y, javafx.scene.input.MouseButton button) throws Exception` | ...with this button of the pointer (a right-click: SECONDARY). |

### the input fence's table (REV-TOUR2 delta 3) (lines 950-1000)

| line | len | member | says |
|---:|---:|---|---|
| 953 | 1 | `public int heldBack() throws Exception` | How many presses the window's input fence has held back since the window was made. |
| 956 | 5 | `public void searchFor(String words) throws Exception` | The founding page's place search focused, and these words typed in it a key at a time, as a keyboard types them (type()). |
| 963 | 13 | `public void type(char c) throws Exception` | A character typed at the focus as a keyboard sends it: its key's press, the character (KEY_TYPED, what a text field writes), the release. |
| 978 | 1 | `public void clearSearch() throws Exception` | The founding page's place search emptied, as the player's delete leaves it. |
| 981 | 1 | `public String searchWords() throws Exception` | What the founding page's place search holds. |
| 984 | 1 | `public int placesPicked() throws Exception` | How many places the founding search has picked, and whether Found would found a city now. |
| 985 | 1 | `public boolean readyToFound() throws Exception` |  |
| 988 | 1 | `public void openTicket() throws Exception` | The frame's popups and sheet: the borrow ticket opened, the console's card of this kind opened, the page on show opened wide, the plain ground. |
| 989 | 1 | `public void openConsoleCard(String kind) throws Exception` |  |
| 990 | 1 | `public void openWide() throws Exception` |  |
| 992 | 1 | `public boolean ticketShowing() throws Exception` |  |
| 993 | 1 | `public boolean consoleCardShowing() throws Exception` |  |
| 994 | 1 | `public boolean inPanel() throws Exception` |  |
| 997 | 3 | `public void letFenceDown() throws Exception` | The fence's memory of what is down and of the gesture let go, as if it had heard none of it: the mutation a harness plays a pair under to show it red without the fence. |

### what the fence's two rules are shown on (REV-TOUR2 delta 5) (lines 1001-1252)

| line | len | member | says |
|---:|---:|---|---|
| 1004 | 10 | `public double[] buttonMatching(String pattern) throws Exception` | The centre in the scene of the button on show whose words match this pattern, anywhere in the window; null where none does. |
| 1016 | 10 | `public List<String> buttonsMatching(String pattern) throws Exception` | The words of every button in the window matching this pattern, shown or not: what buttonMatching() chose among. |
| 1027 | 5 | `private static double[] centre(Node n)` |  |
| 1034 | 10 | `public int subsidiesStaged() throws Exception` | How many sectors the opening policies' chips have a subsidy staged for that is not today's: what taking the policies would change. |
| 1046 | 9 | `public boolean enterWhileMeasuring() throws Exception` | Random spot pressed and, while it measures its spot (Found not ready yet), Enter pressed and kept down, in one FX turn so the measure cannot land between: whether it was measuring. |
| 1061 | 20 | `public boolean pickLandEnterDown() throws Exception` | The land office's map opened with its tools on the ground, the first block of an offer that has to be priced picked through the map's own path (MapView.picks, showBuyCard), as a click on it picks it, and Enter pressed... |
| 1082 | 5 | `private static ham.citybuildersim.LandMap.Picks picks(MapView m) throws ReflectiveOperationException` |  |
| 1089 | 1 | `public boolean pricing() throws Exception` | The land office's pick still being priced; and the ground the city owns (ft²), and its debt. |
| 1090 | 1 | `public double landOwned() throws Exception` |  |
| 1091 | 1 | `public double cityDebt() throws Exception` |  |
| 1094 | 12 | `public boolean quoteReady() throws Exception` | The buy box holding a quote Enter would act on, by MapView's own Enter path: priced, the offer read, a card made of it. |
| 1108 | 1 | `public void openPopover() throws Exception` | A popover opened over the page, as a card's dot opens its receipt (Pieces.openPopover); and whether one is showing. |
| 1109 | 3 | `public boolean popoverShowing() throws Exception` |  |
| 1114 | 14 | `public double[] letterAt(ham.citybuildersim.Notice notice) throws Exception` | This letter the inbox's only one, on the Letters tab, folded: the centre of its title, whose click folds it open and shut; and the letter open (UserInterface.inboxExpanded), "" for none. |
| 1128 | 1 | `public String letterOpen() throws Exception` |  |
| 1131 | 1 | `public double[] knobAt() throws Exception` | The centre of the console's knob, which folds it; and whether it is folded. |
| 1132 | 1 | `public boolean consoleFolded() throws Exception` |  |
| 1135 | 4 | `public double[] legendHeadAt() throws Exception` | The map's key put out, and the centre of its head, which folds it; and whether it is out. |
| 1139 | 1 | `public boolean legendShown() throws Exception` |  |
| 1142 | 9 | `public double[] shadeAt() throws Exception` | A point on the tour's shade, off its card and ring, where a press lands on the shade itself; null where no edge of the window is. |
| 1152 | 5 | `private Node shade() throws ReflectiveOperationException` |  |
| 1159 | 6 | `public int shadeReleaseFilters() throws Exception` | How many filters for the pointer's release the tour's shade carries, as JavaFX keeps them (the node's EventHandlerManager): the window's own put none there. |
| 1167 | 18 | `private static int releaseFilters(Node node) throws ReflectiveOperationException` | How many filters for the pointer's release a node carries, as JavaFX keeps them (the node's EventHandlerManager). |
| 1189 | 14 | `public void listen() throws Exception` |  |
| 1203 | 7 | `public List<String> heard() throws Exception` |  |
| 1216 | 13 | `public String mark() throws Exception` | What a stray press could change, in one line: the screen, the tour (down, the offer, or its card), the clock and its speed, automatic building, the decisions logged, the founding page's preset, the orders typed on Bui... |
| 1231 | 1 | `public void keyDown(KeyCode code) throws Exception` | A key pressed and kept down: its press alone. |
| 1234 | 7 | `public void keyRepeatsThenUp(KeyCode code, int repeats) throws Exception` | The key still down sending its repeats, as a keyboard does while it is held (each in its own pass), then let go. |
| 1247 | 5 | `public String clickAt(double x, double y, int count) throws Exception` | A click at this point of the scene, as a pointer makes one: its press, release and click, all three with this click count (2: a double-click's second), as the scene routes them (gesture()). |

### the pointer, as the scene routes it (REV-TOUR2 delta 5) (lines 1253-1820)

| line | len | member | says |
|---:|---:|---|---|
| 1273 | 3 | `private Node aim(double x, double y)` | Where the scene sends a press or a release now: the gesture's node while a button is down, else the deepest node at this point; null: the scene. |
| 1278 | 13 | `private void trimToScene()` | The gesture handed to the first of its chain still in the scene, as handleNodeRemoval hands it to what the removed node hung from; none: the scene. |
| 1292 | 4 | `private void unwatch()` |  |
| 1298 | 19 | `private Node press(double x, double y, javafx.scene.input.MouseButton button, int count, javafx.scene.input.MouseButton...alsoD...` | A press of this button here, these others down with it, as the scene sends it; what it went to (null: the scene). |
| 1319 | 12 | `private void release(double x, double y, javafx.scene.input.MouseButton button, int count, boolean click)` | This button let go here, as the scene sends it: picked before it goes, to the gesture's node; its click, where it was down, to the deepest node both the gesture's node (as the release left it) and the one picked hang ... |
| 1332 | 7 | `private void letGo()` |  |
| 1340 | 1 | `private javafx.scene.input.MouseButton[] down()` |  |
| 1349 | 8 | `private String gesture(double x, double y, javafx.scene.input.MouseButton button, int count)` | A gesture of the pointer at this point of the scene, delivered as the scene delivers one (Scene.MouseHandler and its ClickGenerator, JavaFX 21): the press to the deepest node there that takes a pointer (to the gesture... |
| 1359 | 6 | `private List<javafx.event.EventTarget> hangsFrom(Node n)` | A node and what it hangs from now, to the scene, as the scene lists a target's hierarchy (the scene last, kept from the press); the scene alone for none. |
| 1367 | 6 | `private static MouseEvent mouseEvent(javafx.event.EventType<MouseEvent> type, double x, double y, javafx.scene.input.MouseButto...` | A pointer's event at this point with this button, and these buttons down as it happens. |
| 1375 | 9 | `public String pressOnly(double x, double y, javafx.scene.input.MouseButton button, javafx.scene.input.MouseButton...alsoDown) t...` | A press alone at this point, these buttons down with it, its release not sent: a button held, or a release the window missed. |
| 1390 | 18 | `public List<String> pressPutBackRelease() throws Exception` | A press on a scratch spot over the window, the spot taken out of its layer and put back while the button is down, then the release: what the press and the release went to, by describe(). |
| 1413 | 18 | `public boolean heldThroughQuickRepress() throws Exception` | A press on a scratch spot, its release and a second press of the same button, all in one FX turn, the second left down: whether the window still counts it down a turn later, when the release's runLater has run. |
| 1437 | 16 | `public boolean heldAfterPressTakesItsLayer() throws Exception` | A press on a scratch spot whose layer consumes every pointer event and takes itself out of the window in the press, as the tour's does: whether the window still counts the press down once the release, sent to the spot... |
| 1458 | 16 | `public int[] pressThenHidden() throws Exception` | A press on a scratch spot left down, then the window hidden, as Stage.close() hides it (its WINDOW_HIDDEN): the release filters on the spot while it is down; whether the window still counts it down after; and the filt... |
| 1479 | 13 | `private javafx.scene.layout.Region scratchSpot()` | A scratch spot, 30 px a side at 40, 40, on a layer of its own over the window that takes no pointer itself: what a fixture presses where no screen acts. |
| 1494 | 1 | `public boolean pressHeld() throws Exception` | Whether the window counts a button as down: its clock's redraw held (UserInterface.holdPresses()), read a turn after the last event, so its release's runLater has run. |
| 1497 | 3 | `public void releaseAt(double x, double y, javafx.scene.input.MouseButton button) throws Exception` | A button let go at this point, and its click, as the scene sends them (release()). |
| 1502 | 7 | `public void moveTo(double x, double y) throws Exception` | The pointer moved to this point with no button down, as the scene sends a move: whatever the bench held down is let go unheard, as the scene lets its press target go. |
| 1511 | 1 | `public String landsOn(double x, double y) throws Exception` | What a click at this point would land on, as clickAt() names it. |
| 1514 | 10 | `public double[] buttonAt(String words) throws Exception` | The centre in the scene of the button with these words (or name) on show: on the tour's card or offer while one is up, else on the page; null where none is. |
| 1526 | 8 | `public double[] switchAt() throws Exception` | The centre in the scene of the card's automatic building switch, null where the card on show has none. |
| 1536 | 1 | `public String firstKind() throws Exception` | The first kind on Build's category page on show (BuildScreen.pageCards), null where the page has none. |
| 1539 | 1 | `public void order(String kind, long n) throws Exception` | A count typed on a kind's card (BuildScreen.orderQty), as the player's stepper leaves it: an order pending, which Enter builds. |
| 1542 | 9 | `private Node deepAt(double x, double y)` | The deepest node of the window's own layers on show at this point that takes a pointer, the last drawn first, as the scene picks. |
| 1557 | 16 | `private static Node pick(Node n, double x, double y)` | The node the scene picks at this point in n, as Node.pickNode does (JavaFX 21, REV-TOUR2 delta 5): shown, taking a pointer, in its clip; a parent's children, the last drawn first, wherever the parent's bounds hold the... |
| 1575 | 5 | `private static String describe(Node n)` | A node by the button it is part of (its words or name), else its own id, else its class. |
| 1582 | 8 | `public void scrollAt(double x, double y) throws Exception` | A scroll of the wheel at this point of the scene, delivered to the layer a real pointer would land on. |
| 1592 | 6 | `public double pageScroll() throws Exception` | The page's own scroller's position (0 to 1; -1 where the page has none): what a wheel over the layer must leave alone. |
| 1600 | 9 | `public double[] centreOf(String id) throws Exception` | The centre in the scene of the first node of the window's own layers with this id that is on show; null where none is. |
| 1611 | 1 | `public void foldConsole() throws Exception` | The console folded, as its own button folds it. |
| 1614 | 3 | `public void dropId(String id) throws Exception` | The id taken off every node of the window's own layers that carries it, as a screen that no longer sets it would leave them: the fixture for a control the tour cannot find. |
| 1619 | 4 | `public boolean belowView(String id) throws Exception` | Whether the first laid node with this id lies wholly below the view of the scroller it stands in: automatic building's card under a short window's fold (REV-TOUR2 2). |
| 1625 | 13 | `public double[] inView(String id) throws Exception` | The first laid node with this id, its top and foot in the scene, and the top and foot of the scroller's view it stands in; null where it has none. |
| 1640 | 5 | `private static boolean laid(Node n)` | Whether a node is laid in the window, read here and not through the tour: in the scene, it and every ancestor visible, with a size. |
| 1647 | 1 | `public void mapKey() throws Exception` | The map's key put out or folded by its button beside the zoom, a click on it as the mouse makes one (FrameBench.zoomButton(2), NeedsBarCheck 10). |
| 1650 | 1 | `public boolean goalAside() throws Exception` | Whether the goal card stands aside because the map's key, out, covers its place (GoalCard.covered(), REV-TOUR2 7). |
| 1653 | 1 | `public void openBuild(String category) throws Exception` | Build opened on this category, as its strip opens it; and the category Build keeps, which the rail opens it on. |
| 1654 | 1 | `public String buildCategory() throws Exception` |  |
| 1657 | 1 | `public void openFinances(String area) throws Exception` | Finances opened on this area (Borrow), as its hub's door opens it (financeArea() reads it back). |
| 1660 | 1 | `public void openPolicy(String area) throws Exception` | Policy opened on this area (Taxes), as its hub's door opens it; and the area open (null: the hub). |
| 1661 | 1 | `public String policyArea() throws Exception` |  |
| 1664 | 1 | `public int layerCount() throws Exception` | How many layers the window stacks (the window's own, the menu's, a dialog, the tour's). |
| 1667 | 1 | `public void rail(String key) throws Exception` | A rail page opened as its button opens it. |
| 1670 | 7 | `public void resize(double width, double height) throws Exception` | The window made another size, and drawn at it: the scene, what the player sees, this size, the stage as much larger as its frame. |
| 1683 | 8 | `public void onScreen(double wide, double high) throws Exception` | The window's least as LeastWindow keeps it on a screen of this visual size {wide, high} (logical px), smaller than the least: LeastWindow.least of that room at the stage's own scale and frame (WIN1: the bench's own sc... |
| 1693 | 3 | `private double[] frame()` | The frame round the scene, as LeastWindow reads it (none on a bench's undecorated stage). |
| 1698 | 6 | `public double[] leastRoom() throws Exception` | The room LeastWindow reads for this window: the visual bounds of the screen it is on {wide, high}, then its frame {wide, high} (logical px). |
| 1717 | 70 | `public static double[][] leastFollows(double[][] visuals, double[] frame) throws Exception` | LeastWindow on a stage of its own, over rooms given here with this frame round the scene, the stage moved and rescaled as a window moved between screens is (REV-TOUR2 delta 11, 12). |
| 1789 | 15 | `private static void leastStep(Stage s, List<double[]> rows, int[] sets, int[] reads, Callable<Void> step) throws Exception` | One of leastFollows' steps: the step, its row, then the scene once a pulse has resized it to the stage (three seconds at most). |
| 1806 | 4 | `public void tourPicture(File folder, String name) throws Exception` | The window as it stands, as a PNG named for the card, into this folder (the notes' pictures). |
| 1812 | 8 | `public static String buildings(Game g)` | A buildings summary of the city for the harness's "untouched" comparison: every template's name and how many stand. |

### the first hour's plain labels, found by their ids (TOUR1, section 7) (lines 1821-1905)

| line | len | member | says |
|---:|---:|---|---|
| 1824 | 11 | `public List<String> windowWords() throws Exception` | Every word on show in the window's own layer (the tour's is another): the strip, the rail, the page, the console and the alert row, one to a label or run of text. |
| 1837 | 1 | `public List<String> headerFaults() throws Exception` | What is wrong with the strip across the top of the window (faults()' rules on the header): words past the window, cut short, over other words. |
| 1840 | 7 | `public double[] stripRoom() throws Exception` | The strip's tiles: the width they need whole, their figures never cut (HeadlineRow's least width), and the width the row has: {needed, room}. |
| 1849 | 1 | `public List<String> chipNames() throws Exception` | The alert chip's names as the row draws them (AlertRow.names()). |
| 1852 | 1 | `public static String firstRateFigure(boolean based, int months, boolean narrow)` | The INFLATION tile's figure before the first rate, as the screen builds it (UserInterface.firstRateFigure). |
| 1853 | 1 | `public static String firstRate()` |  |
| 1854 | 1 | `public static String firstRateNarrow()` |  |
| 1857 | 1 | `public String gdpLine() throws Exception` | The line the strip's GDP tile draws beside its figure, "" where the row left it out (HeadlineRow: a line without the room). |
| 1860 | 12 | `String tileLine(String label) throws Exception` | A strip tile's line: its visible labels are its label, its figure and its line, in that order; "" where it draws none. |
| 1874 | 1 | `public static String treasuryState(Game g)` | The word the strip's treasury block shows beside the cash for this city's open alerts (HeadlineTile.stateOf): "" where none is about it. |
| 1877 | 1 | `public static String noneFree()` | The OUT OF WORK tile's line, in its narrow form and its normal one (the wide form where no one is free is CityNeeds.NO_WORKERS_FREE). |
| 1878 | 1 | `public static String joblessNormal()` |  |
| 1881 | 1 | `public static String growthAt24()` | The GDP tile's line in the second year, wide and narrow. |
| 1882 | 1 | `public static String growthAt24Narrow()` |  |
| 1885 | 1 | `public static String bookWords(Game g)` | The console's debt link for this city, and the words it is made of; the console's rollover tail, and the OWED figure's note as the console's own reading builds it. |
| 1886 | 1 | `public static String debts()` |  |
| 1887 | 1 | `public static String noDebts()` |  |
| 1888 | 1 | `public static String rollsWords(Game g)` |  |
| 1889 | 1 | `public static String owedNote()` |  |
| 1890 | 1 | `public static String owedNote(Game g)` |  |
| 1893 | 1 | `public static String outOfWorkNote(double jobless, double unemployed, long unfilled)` | The People page's note for the OUT OF WORK figure, as the page builds it (PeopleScreen.outOfWorkNote). |
| 1896 | 1 | `public static List<String> rolloverChips()` | The rollover chips' words on the Finances page (FinancesScreen.ROLLOVER_CHIPS). |
| 1899 | 1 | `public static String shortName(Alerts.Kind kind)` | What the alert chip calls an amber of this kind (AlertRow.shortName), and the four short names TOUR1 gave. |
| 1900 | 1 | `public static List<String> policyTabs()` |  |
| 1901 | 1 | `public static String bankTrust()` |  |
| 1902 | 1 | `public static String bankCapital()` |  |
| 1903 | 1 | `public static String firmsBust()` |  |
| 1904 | 1 | `public static String dollarDebt()` |  |

### what is wrong with the page (lines 1906-1993)

| line | len | member | says |
|---:|---:|---|---|
| 1913 | 3 | `public List<String> faults() throws Exception` | What is wrong with the page in the window it has: words past the window's side or foot, words cut short, words over words (OpeningBench.faults' rules for the whole page on show). |
| 1918 | 35 | `private List<String> faultsOn(Node root)` | faults()' rules for whatever is under this node, on the screen's thread. |
| 1959 | 21 | `public List<String> over(String words) throws Exception` | What the button with these words stands over: every other button whose face it overlaps, and every word outside it that it covers, and whether it is inside the window. |
| 1982 | 4 | `public void picture(File file) throws Exception` | The window as it stands, as a PNG (the notes' pictures). |
| 1988 | 5 | `public boolean fxFree(long ms) throws Exception` | Whether the screen's thread is free: a task put on it now runs within so many milliseconds. |

### the machinery (lines 1994-2080)

| line | len | member | says |
|---:|---:|---|---|
| 1997 | 3 | `private Node page()` | The page on show: the title layer's content while it is over the window, else the middle column. |
| 2001 | 7 | `private Button find(String words)` |  |
| 2010 | 6 | `private static String buttonWords(Button b)` | A button's words: its own, or the first label of its graphic (the main menu's buttons). |
| 2018 | 13 | `private static Bounds shown(Node n)` | A node's box in the scene as far as the scrollers it stands in show it; null where they show none of it. |
| 2032 | 4 | `private static boolean isIn(Node n, Node in)` |  |
| 2037 | 4 | `private static boolean visible(Node n)` |  |
| 2042 | 4 | `private static boolean inTextBox(Node n)` |  |
| 2047 | 1 | **type** `private interface Act` |  |
| 2047 | 1 | `void run() throws Exception` _(in FirstHourBench.Act)_ |  |
| 2049 | 5 | `private void act(Act a) throws Exception` |  |
| 2056 | 4 | `private void actNow(Act a) throws Exception` | As act(), with no wait for what comes later: the input fence's table, whose pairs wait on what a change brings (FirstHourCheck.pair). |
| 2061 | 4 | `private static void walk(Node n, java.util.function.Consumer<Node> each)` |  |
| 2067 | 13 | `private void settle() throws Exception` | Pulses and their layout, as the other benches settle. |

