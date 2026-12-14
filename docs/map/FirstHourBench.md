# FirstHourBench.java - 1,677 lines · 242 methods · 2 constants · interface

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

**Uses:** [Tour](Tour.md) (22), [UserInterface](UserInterface.md) (15), [FirstHour](FirstHour.md) (13), [BottomConsole](BottomConsole.md) (9), [FollowBench](FollowBench.md) (8), [Alerts](Alerts.md) (8), [AlertRow](AlertRow.md) (7), [Game](Game.md) (6), [FoundingScreen](FoundingScreen.md) (6), [MapView](MapView.md) (6), [OpeningPolicies](OpeningPolicies.md) (5), [LandMap](LandMap.md) (5), [PagePictures](PagePictures.md) (4), [Palette](Palette.md) (3), [GamePrefs](GamePrefs.md) (3), [HeadlineTile](HeadlineTile.md) (3), [EarthSite](EarthSite.md) (2), [FrameBench](FrameBench.md) (2), [HeadlineRow](HeadlineRow.md) (2), [LaunchNoteScreen](LaunchNoteScreen.md) (1), [Frame](Frame.md) (1), [BuildScreen](BuildScreen.md) (1), [TaxPolicy](TaxPolicy.md) (1), [Founding](Founding.md) (1), [Sector](Sector.md) (1), [PolicyScreen](PolicyScreen.md) (1), [LandMarket](LandMarket.md) (1), [LandParcel](LandParcel.md) (1), [LandReads](LandReads.md) (1), [Pieces](Pieces.md) (1)... and 3 more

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
| 813 | · the input fence's table (REV-TOUR2 delta 3) |
| 864 | · what the fence's two rules are shown on (REV-TOUR2 delta 5) |
| 1112 | · the pointer, as the scene routes it (REV-TOUR2 delta 5) |
| 1419 | · the first hour's plain labels, found by their ids (TOUR1, section 7) |
| 1503 | · what is wrong with the page |
| 1591 | · the machinery |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 54 | `FirstHourBench.ARRIVE_MS` | `50` | How long a press is left before the window is read (ms). |
| 57 | `FirstHourBench.POLL_MS` | `50` | How long the screen's thread is polled between readings of a wait (ms). |

## Fields (state)

| line | field | says |
|---:|---|---|
| 59 | `private UserInterface ui` |  |
| 60 | `private Stage stage` |  |
| 1046 | `private final List<String> heard` | From here, each press, click and typed character the window's own filters hear, by its type and what it went to (describe()); heard() ends it and says them. |
| 1047 | `private javafx.event.EventHandler<Event> ear` |  |
| 1121 | `private Node pressTarget` | The node a gesture's first press went to, and what it hung from then, kept while any button is down, as the scene keeps its press target (Scene.MouseHandler's pdrEventTarget, JavaFX 21): a second button's press and ev... |
| 1122 | `private List<Node> pressHung` |  |
| 1123 | `private boolean pressSettled` |  |
| 1124 | `private final java.util.EnumSet<javafx.scene.input.MouseButton> buttonsDown` |  |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 51 | 1627 | **type** `public final class FirstHourBench` | The real window for FirstHourCheck (TOUR1): made as a player's launch makes it, or as every bench makes it, on a scratch city; the main menu's New city, the founding page's spot, name and card, and the opening policie... |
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

### the tutorial: the offer, the eight cards and the menu's button (TOUR1, TOUR2) (lines 518-812)

| line | len | member | says |
|---:|---:|---|---|
| 521 | 1 | `public static double ringPad()` | The tour's own dials, for the harness to assert against: the ring's padding, the card's margin from the window and its gap from the ring, and its width. |
| 522 | 1 | `public static double cardMargin()` |  |
| 523 | 1 | `public static double cardGap()` |  |
| 524 | 1 | `public static double cardWidth()` |  |
| 525 | 1 | `public static double railCardWidth()` |  |
| 526 | 1 | `public static double cardNarrowest()` |  |
| 529 | 1 | `public static double menuFaceBig()` | The new player's first button's least height on the start screen (px). |
| 532 | 1 | `public static String layerId()` | The ids of the tour's own layer, card and ring. |
| 535 | 1 | `public static int normalSpeed()` | The speed step the clock starts a city at (1x): a clock run at the slowest step, 0, lands no month while a check is made. |
| 538 | 1 | `public boolean tourUp() throws Exception` | The offer or a card is up. |
| 541 | 1 | `public boolean offerUp() throws Exception` | The offer is what is up. |
| 544 | 1 | `public int tourIndex() throws Exception` | The card on show (0 for the first) and how many cards there are. |
| 545 | 1 | `public int tourCount() throws Exception` |  |
| 548 | 1 | `public double[] windowSize() throws Exception` | The window's size, as the scene has it. |
| 551 | 1 | `public String railPage() throws Exception` | The rail page the screen on show belongs to ("" for none): what a card's page is held against. |
| 554 | 1 | `public List<String> railKeys() throws Exception` | The rail's own keys, top to foot (UserInterface.railKeys(), from the tabs the rail is drawn from). |
| 557 | 1 | `public List<String> railLabels() throws Exception` | The rail's own names, top to foot, as its buttons say them (UserInterface.railLabel()). |
| 560 | 7 | `public List<String> railIds() throws Exception` | The ids on the rail's buttons as the window drew them, top to foot (null for a button with none). |
| 569 | 7 | `public int carriers(String id) throws Exception` | Every node of the window (under its own layers, not the tour's) that carries this id, shown or not. |
| 578 | 6 | `public void clock(boolean running, int speed) throws Exception` | The clock set as a player leaves it: running or paused, at this step of the speed ladder. |
| 586 | 1 | `public int speed() throws Exception` | The clock's step on the speed ladder. |
| 589 | 1 | `public void menu() throws Exception` | The main menu opened as Esc opens it, over the city. |
| 592 | 7 | `public void loadSlot(int slot) throws Exception` | A saved city loaded as the Load page's rows load it (UserInterface.loadSlot). |
| 606 | 3 | **type** `public record Stand(String stop, String page, String control, int carriers, boolean shown, boolean same, bo...` | What a card stands on in the window now, in the scene's pixels ({x, y, width, height}; null for none): its title, words, the words of its body (chips, letters, warnings, the rail's entries, the keys, the switch's row)... |
| 616 | 66 | `public Stand stand() throws Exception` | The card on show as the window draws it, read independently of the tour's own idea of it: its control found by its id among the window's own layers, whether it is on show and whole, the ring, the card, the card's word... |
| 683 | 1 | `private static double[] box(Bounds b)` |  |
| 686 | 3 | `private static String nameOf(Button b)` | A button by its words, or by its name where it shows none (the card's ×, Skip tour). |
| 691 | 8 | `public void tourPress(String words) throws Exception` | The tour card's button with these words pressed (Next, Turn it on, Start the city, Show me, Skip, the × by its name Skip tour). |
| 701 | 1 | `public boolean tourSwitch() throws Exception` | Automatic building's switch on its card, clicked as a pointer clicks it; false where the card on show has none. |
| 704 | 1 | `public boolean tourSwitch(javafx.scene.input.MouseButton button) throws Exception` | ...clicked with this button of the pointer (a right-click: SECONDARY). |
| 707 | 15 | `public boolean tourSwitch(javafx.scene.input.MouseButton button, int clicks) throws Exception` | ...this many times in one go, as a double-click (2) delivers its clicks: counts 1, 2, ..., each to the switch then under the pointer. |
| 724 | 6 | `public String tourSwitchWords() throws Exception` | The switch's words as the card has them for a reader ("Automatic building: on"), null where the card on show has none. |
| 736 | 16 | `public List<String> warningsExpected() throws Exception` | The warnings card's words as the alert row stands now, from the alerts' own readings and not the card's formatter (REV-TOUR2 11): the row's first FirstHour.WARNINGS_SHOWN, each its reading's figure where it has one an... |
| 754 | 9 | `public List<String> warningTonesExpected() throws Exception` | The tone each warning should be drawn in, by the alert row (an alert's isBad) or the example's own: "red" or "amber", in order. |
| 765 | 16 | `public List<String> warningTones() throws Exception` | The tone each warning on the card is drawn in, by its words' colour: "red" (Palette.BAD), "amber" (Palette.WARN) or another colour's name, in order. |
| 783 | 3 | `public int alertCount() throws Exception` | How many alerts the window's alert row carries now. |
| 788 | 7 | `public String pickedAt(double x, double y) throws Exception` | The topmost of the window's own layers that takes a pointer at this point of the scene, by its id or class: where a real press there would land. |
| 796 | 8 | `private Node topAt(double x, double y)` |  |
| 806 | 1 | `public void pressAt(double x, double y) throws Exception` | A press, its release and its click at this point of the scene, delivered to the layer a real pointer would land on. |
| 809 | 3 | `public void pressAt(double x, double y, javafx.scene.input.MouseButton button) throws Exception` | ...with this button of the pointer (a right-click: SECONDARY). |

### the input fence's table (REV-TOUR2 delta 3) (lines 813-863)

| line | len | member | says |
|---:|---:|---|---|
| 816 | 1 | `public int heldBack() throws Exception` | How many presses the window's input fence has held back since the window was made. |
| 819 | 5 | `public void searchFor(String words) throws Exception` | The founding page's place search focused, and these words typed in it a key at a time, as a keyboard types them (type()). |
| 826 | 13 | `public void type(char c) throws Exception` | A character typed at the focus as a keyboard sends it: its key's press, the character (KEY_TYPED, what a text field writes), the release. |
| 841 | 1 | `public void clearSearch() throws Exception` | The founding page's place search emptied, as the player's delete leaves it. |
| 844 | 1 | `public String searchWords() throws Exception` | What the founding page's place search holds. |
| 847 | 1 | `public int placesPicked() throws Exception` | How many places the founding search has picked, and whether Found would found a city now. |
| 848 | 1 | `public boolean readyToFound() throws Exception` |  |
| 851 | 1 | `public void openTicket() throws Exception` | The frame's popups and sheet: the borrow ticket opened, the console's card of this kind opened, the page on show opened wide, the plain ground. |
| 852 | 1 | `public void openConsoleCard(String kind) throws Exception` |  |
| 853 | 1 | `public void openWide() throws Exception` |  |
| 855 | 1 | `public boolean ticketShowing() throws Exception` |  |
| 856 | 1 | `public boolean consoleCardShowing() throws Exception` |  |
| 857 | 1 | `public boolean inPanel() throws Exception` |  |
| 860 | 3 | `public void letFenceDown() throws Exception` | The fence's memory of what is down and of the gesture let go, as if it had heard none of it: the mutation a harness plays a pair under to show it red without the fence. |

### what the fence's two rules are shown on (REV-TOUR2 delta 5) (lines 864-1111)

| line | len | member | says |
|---:|---:|---|---|
| 867 | 10 | `public double[] buttonMatching(String pattern) throws Exception` | The centre in the scene of the button on show whose words match this pattern, anywhere in the window; null where none does. |
| 879 | 10 | `public List<String> buttonsMatching(String pattern) throws Exception` | The words of every button in the window matching this pattern, shown or not: what buttonMatching() chose among. |
| 890 | 5 | `private static double[] centre(Node n)` |  |
| 897 | 10 | `public int subsidiesStaged() throws Exception` | How many sectors the opening policies' chips have a subsidy staged for that is not today's: what taking the policies would change. |
| 909 | 9 | `public boolean enterWhileMeasuring() throws Exception` | Random spot pressed and, while it measures its spot (Found not ready yet), Enter pressed and kept down, in one FX turn so the measure cannot land between: whether it was measuring. |
| 924 | 20 | `public boolean pickLandEnterDown() throws Exception` | The land office's map opened with its tools on the ground, the first block of an offer that has to be priced picked through the map's own path (MapView.picks, showBuyCard), as a click on it picks it, and Enter pressed... |
| 945 | 5 | `private static ham.citybuildersim.LandMap.Picks picks(MapView m) throws ReflectiveOperationException` |  |
| 952 | 1 | `public boolean pricing() throws Exception` | The land office's pick still being priced; and the ground the city owns (ft²), and its debt. |
| 953 | 1 | `public double landOwned() throws Exception` |  |
| 954 | 1 | `public double cityDebt() throws Exception` |  |
| 957 | 12 | `public boolean quoteReady() throws Exception` | The buy box holding a quote Enter would act on, by MapView's own Enter path: priced, the offer read, a card made of it. |
| 971 | 1 | `public void openPopover() throws Exception` | A popover opened over the page, as a card's dot opens its receipt (Pieces.openPopover); and whether one is showing. |
| 972 | 3 | `public boolean popoverShowing() throws Exception` |  |
| 977 | 14 | `public double[] letterAt(ham.citybuildersim.Notice notice) throws Exception` | This letter the inbox's only one, on the Letters tab, folded: the centre of its title, whose click folds it open and shut; and the letter open (UserInterface.inboxExpanded), "" for none. |
| 991 | 1 | `public String letterOpen() throws Exception` |  |
| 994 | 1 | `public double[] knobAt() throws Exception` | The centre of the console's knob, which folds it; and whether it is folded. |
| 995 | 1 | `public boolean consoleFolded() throws Exception` |  |
| 998 | 4 | `public double[] legendHeadAt() throws Exception` | The map's key put out, and the centre of its head, which folds it; and whether it is out. |
| 1002 | 1 | `public boolean legendShown() throws Exception` |  |
| 1005 | 9 | `public double[] shadeAt() throws Exception` | A point on the tour's shade, off its card and ring, where a press lands on the shade itself; null where no edge of the window is. |
| 1015 | 5 | `private Node shade() throws ReflectiveOperationException` |  |
| 1022 | 22 | `public int shadeReleaseFilters() throws Exception` | How many filters for the pointer's release the tour's shade carries, as JavaFX keeps them (the node's EventHandlerManager): the window's own put none there. |
| 1048 | 14 | `public void listen() throws Exception` |  |
| 1062 | 7 | `public List<String> heard() throws Exception` |  |
| 1075 | 13 | `public String mark() throws Exception` | What a stray press could change, in one line: the screen, the tour (down, the offer, or its card), the clock and its speed, automatic building, the decisions logged, the founding page's preset, the orders typed on Bui... |
| 1090 | 1 | `public void keyDown(KeyCode code) throws Exception` | A key pressed and kept down: its press alone. |
| 1093 | 7 | `public void keyRepeatsThenUp(KeyCode code, int repeats) throws Exception` | The key still down sending its repeats, as a keyboard does while it is held (each in its own pass), then let go. |
| 1106 | 5 | `public String clickAt(double x, double y, int count) throws Exception` | A click at this point of the scene, as a pointer makes one: its press, release and click, all three with this click count (2: a double-click's second), as the scene routes them (gesture()). |

### the pointer, as the scene routes it (REV-TOUR2 delta 5) (lines 1112-1418)

| line | len | member | says |
|---:|---:|---|---|
| 1127 | 4 | `private Node aim(double x, double y)` | Where the scene sends a press or a release now: the gesture's node while a button is down, else the deepest node at this point; null: the scene. |
| 1133 | 5 | `private Node pressTargetNow()` | The gesture's node as the scene holds it now: the press's, or, taken out of the scene after its press, the first of what it hung from still in it; null: the scene. |
| 1140 | 14 | `private Node press(double x, double y, javafx.scene.input.MouseButton button, int count, javafx.scene.input.MouseButton...alsoD...` | A press of this button here, these others down with it, as the scene sends it; what it went to (null: the scene). |
| 1156 | 12 | `private void release(double x, double y, javafx.scene.input.MouseButton button, int count, boolean click)` | This button let go here, as the scene sends it: picked before it goes, to the gesture's node; its click, where it was down, to the deepest node both the gesture's node (as the release left it) and the one picked hang ... |
| 1169 | 5 | `private void letGo()` |  |
| 1175 | 1 | `private javafx.scene.input.MouseButton[] down()` |  |
| 1184 | 8 | `private String gesture(double x, double y, javafx.scene.input.MouseButton button, int count)` | A gesture of the pointer at this point of the scene, delivered as the scene delivers one (Scene.MouseHandler and its ClickGenerator, JavaFX 21): the press to the deepest node there that takes a pointer (to the gesture... |
| 1194 | 6 | `private List<javafx.event.EventTarget> hangsFrom(Node n)` | A node and what it hangs from now, to the scene, as the scene lists a target's hierarchy (the scene last, kept from the press); the scene alone for none. |
| 1202 | 6 | `private static MouseEvent mouseEvent(javafx.event.EventType<MouseEvent> type, double x, double y, javafx.scene.input.MouseButto...` | A pointer's event at this point with this button, and these buttons down as it happens. |
| 1210 | 9 | `public String pressOnly(double x, double y, javafx.scene.input.MouseButton button, javafx.scene.input.MouseButton...alsoDown) t...` | A press alone at this point, these buttons down with it, its release not sent: a button held, or a release the window missed. |
| 1221 | 1 | `public boolean pressHeld() throws Exception` | Whether the window counts a button as down: its clock's redraw held (UserInterface.holdPresses()), read a turn after the last event, so its release's runLater has run. |
| 1224 | 3 | `public void releaseAt(double x, double y, javafx.scene.input.MouseButton button) throws Exception` | A button let go at this point, and its click, as the scene sends them (release()). |
| 1229 | 7 | `public void moveTo(double x, double y) throws Exception` | The pointer moved to this point with no button down, as the scene sends a move: whatever the bench held down is let go unheard, as the scene lets its press target go. |
| 1238 | 1 | `public String landsOn(double x, double y) throws Exception` | What a click at this point would land on, as clickAt() names it. |
| 1241 | 10 | `public double[] buttonAt(String words) throws Exception` | The centre in the scene of the button with these words (or name) on show: on the tour's card or offer while one is up, else on the page; null where none is. |
| 1253 | 8 | `public double[] switchAt() throws Exception` | The centre in the scene of the card's automatic building switch, null where the card on show has none. |
| 1263 | 1 | `public String firstKind() throws Exception` | The first kind on Build's category page on show (BuildScreen.pageCards), null where the page has none. |
| 1266 | 1 | `public void order(String kind, long n) throws Exception` | A count typed on a kind's card (BuildScreen.orderQty), as the player's stepper leaves it: an order pending, which Enter builds. |
| 1269 | 8 | `private Node deepAt(double x, double y)` | The deepest node of the window's own layers on show at this point that takes a pointer, the last drawn first, as the scene picks. |
| 1283 | 16 | `private static Node pick(Node n, double x, double y)` | The node the scene picks at this point in n, as Node.pickNode does (JavaFX 21, REV-TOUR2 delta 5): shown, taking a pointer, in its clip; a parent's children, the last drawn first, wherever the parent's bounds hold the... |
| 1301 | 5 | `private static String describe(Node n)` | A node by the button it is part of (its words or name), else its own id, else its class. |
| 1308 | 8 | `public void scrollAt(double x, double y) throws Exception` | A scroll of the wheel at this point of the scene, delivered to the layer a real pointer would land on. |
| 1318 | 6 | `public double pageScroll() throws Exception` | The page's own scroller's position (0 to 1; -1 where the page has none): what a wheel over the layer must leave alone. |
| 1326 | 9 | `public double[] centreOf(String id) throws Exception` | The centre in the scene of the first node of the window's own layers with this id that is on show; null where none is. |
| 1337 | 1 | `public void foldConsole() throws Exception` | The console folded, as its own button folds it. |
| 1340 | 3 | `public void dropId(String id) throws Exception` | The id taken off every node of the window's own layers that carries it, as a screen that no longer sets it would leave them: the fixture for a control the tour cannot find. |
| 1345 | 4 | `public boolean belowView(String id) throws Exception` | Whether the first laid node with this id lies wholly below the view of the scroller it stands in: automatic building's card under a short window's fold (REV-TOUR2 2). |
| 1351 | 13 | `public double[] inView(String id) throws Exception` | The first laid node with this id, its top and foot in the scene, and the top and foot of the scroller's view it stands in; null where it has none. |
| 1366 | 5 | `private static boolean laid(Node n)` | Whether a node is laid in the window, read here and not through the tour: in the scene, it and every ancestor visible, with a size. |
| 1373 | 1 | `public void mapKey() throws Exception` | The map's key put out or folded by its button beside the zoom, a click on it as the mouse makes one (FrameBench.zoomButton(2), NeedsBarCheck 10). |
| 1376 | 1 | `public boolean goalAside() throws Exception` | Whether the goal card stands aside because the map's key, out, covers its place (GoalCard.covered(), REV-TOUR2 7). |
| 1379 | 1 | `public void openBuild(String category) throws Exception` | Build opened on this category, as its strip opens it; and the category Build keeps, which the rail opens it on. |
| 1380 | 1 | `public String buildCategory() throws Exception` |  |
| 1383 | 1 | `public void openFinances(String area) throws Exception` | Finances opened on this area (Borrow), as its hub's door opens it (financeArea() reads it back). |
| 1386 | 1 | `public void openPolicy(String area) throws Exception` | Policy opened on this area (Taxes), as its hub's door opens it; and the area open (null: the hub). |
| 1387 | 1 | `public String policyArea() throws Exception` |  |
| 1390 | 1 | `public int layerCount() throws Exception` | How many layers the window stacks (the window's own, the menu's, a dialog, the tour's). |
| 1393 | 1 | `public void rail(String key) throws Exception` | A rail page opened as its button opens it. |
| 1396 | 6 | `public void resize(double width, double height) throws Exception` | The window made another size, and drawn at it. |
| 1404 | 4 | `public void tourPicture(File folder, String name) throws Exception` | The window as it stands, as a PNG named for the card, into this folder (the notes' pictures). |
| 1410 | 8 | `public static String buildings(Game g)` | A buildings summary of the city for the harness's "untouched" comparison: every template's name and how many stand. |

### the first hour's plain labels, found by their ids (TOUR1, section 7) (lines 1419-1502)

| line | len | member | says |
|---:|---:|---|---|
| 1422 | 11 | `public List<String> windowWords() throws Exception` | Every word on show in the window's own layer (the tour's is another): the strip, the rail, the page, the console and the alert row, one to a label or run of text. |
| 1435 | 1 | `public List<String> headerFaults() throws Exception` | What is wrong with the strip across the top of the window (faults()' rules on the header): words past the window, cut short, over other words. |
| 1438 | 7 | `public double[] stripRoom() throws Exception` | The strip's tiles: the width they need whole, their figures never cut (HeadlineRow's least width), and the width the row has: {needed, room}. |
| 1447 | 1 | `public List<String> chipNames() throws Exception` | The alert chip's names as the row draws them (AlertRow.names()). |
| 1450 | 1 | `public static String firstRateFigure(boolean based, int months, boolean narrow)` | The INFLATION tile's figure before the first rate, as the screen builds it (UserInterface.firstRateFigure). |
| 1451 | 1 | `public static String firstRate()` |  |
| 1452 | 1 | `public static String firstRateNarrow()` |  |
| 1455 | 1 | `public String gdpLine() throws Exception` | The line the strip's GDP tile draws beside its figure, "" where the row left it out (HeadlineRow: a line without the room). |
| 1458 | 12 | `String tileLine(String label) throws Exception` | A strip tile's line: its visible labels are its label, its figure and its line, in that order; "" where it draws none. |
| 1472 | 1 | `public static String treasuryState(Game g)` | The word the strip's treasury block shows beside the cash for this city's open alerts (HeadlineTile.stateOf): "" where none is about it. |
| 1475 | 1 | `public static String noneFree()` | The OUT OF WORK tile's line, in its narrow form and its normal one (the wide form where no one is free is CityNeeds.NO_WORKERS_FREE). |
| 1476 | 1 | `public static String joblessNormal()` |  |
| 1479 | 1 | `public static String growthAt24()` | The GDP tile's line in the second year, wide and narrow. |
| 1480 | 1 | `public static String growthAt24Narrow()` |  |
| 1483 | 1 | `public static String bookWords(Game g)` | The console's debt link for this city, and the words it is made of; the console's rollover tail, and the OWED figure's note as the console's own reading builds it. |
| 1484 | 1 | `public static String debts()` |  |
| 1485 | 1 | `public static String noDebts()` |  |
| 1486 | 1 | `public static String rollsWords(Game g)` |  |
| 1487 | 1 | `public static String owedNote()` |  |
| 1488 | 1 | `public static String owedNote(Game g)` |  |
| 1491 | 1 | `public static String outOfWorkNote(double jobless, double unemployed, long unfilled)` | The People page's note for the OUT OF WORK figure, as the page builds it (PeopleScreen.outOfWorkNote). |
| 1494 | 1 | `public static List<String> rolloverChips()` | The rollover chips' words on the Finances page (FinancesScreen.ROLLOVER_CHIPS). |
| 1497 | 1 | `public static String shortName(Alerts.Kind kind)` | What the alert chip calls an amber of this kind (AlertRow.shortName), and the four short names TOUR1 gave. |
| 1498 | 1 | `public static String bankTrust()` |  |
| 1499 | 1 | `public static String bankCapital()` |  |
| 1500 | 1 | `public static String firmsBust()` |  |
| 1501 | 1 | `public static String dollarDebt()` |  |

### what is wrong with the page (lines 1503-1590)

| line | len | member | says |
|---:|---:|---|---|
| 1510 | 3 | `public List<String> faults() throws Exception` | What is wrong with the page in the window it has: words past the window's side or foot, words cut short, words over words (OpeningBench.faults' rules for the whole page on show). |
| 1515 | 35 | `private List<String> faultsOn(Node root)` | faults()' rules for whatever is under this node, on the screen's thread. |
| 1556 | 21 | `public List<String> over(String words) throws Exception` | What the button with these words stands over: every other button whose face it overlaps, and every word outside it that it covers, and whether it is inside the window. |
| 1579 | 4 | `public void picture(File file) throws Exception` | The window as it stands, as a PNG (the notes' pictures). |
| 1585 | 5 | `public boolean fxFree(long ms) throws Exception` | Whether the screen's thread is free: a task put on it now runs within so many milliseconds. |

### the machinery (lines 1591-1677)

| line | len | member | says |
|---:|---:|---|---|
| 1594 | 3 | `private Node page()` | The page on show: the title layer's content while it is over the window, else the middle column. |
| 1598 | 7 | `private Button find(String words)` |  |
| 1607 | 6 | `private static String buttonWords(Button b)` | A button's words: its own, or the first label of its graphic (the main menu's buttons). |
| 1615 | 13 | `private static Bounds shown(Node n)` | A node's box in the scene as far as the scrollers it stands in show it; null where they show none of it. |
| 1629 | 4 | `private static boolean isIn(Node n, Node in)` |  |
| 1634 | 4 | `private static boolean visible(Node n)` |  |
| 1639 | 4 | `private static boolean inTextBox(Node n)` |  |
| 1644 | 1 | **type** `private interface Act` |  |
| 1644 | 1 | `void run() throws Exception` _(in FirstHourBench.Act)_ |  |
| 1646 | 5 | `private void act(Act a) throws Exception` |  |
| 1653 | 4 | `private void actNow(Act a) throws Exception` | As act(), with no wait for what comes later: the input fence's table, whose pairs wait on what a change brings (FirstHourCheck.pair). |
| 1658 | 4 | `private static void walk(Node n, java.util.function.Consumer<Node> each)` |  |
| 1664 | 13 | `private void settle() throws Exception` | Pulses and their layout, as the other benches settle. |

