# OpeningBench.java - 980 lines · 155 methods · 5 constants · interface

`ham/citybuildersim/ui/OpeningBench.java` - generated 2026-12-19 by CodeMap; line numbers are as of that run.

> The real window from its main menu, for OpeningPoliciesCheck (FO2, restated for GLB1-B): a city founded the way a player founds one - New
> city on the main screen, the spot, Next, the starting policies, Start - and the founding page's two steps read and pressed as a player meets them.
> 
> <p>WHY. The page stands between two screens no harness opened: SteadyBench and FrameBench land on a city already open. This is their window
> (UserInterface.start on a transparent stage off the screen) left at the main menu, with the founding page's handles; every reading and press
> runs on the FX thread, the layout's pulses after it. Until GLB1-B the policies were a popup after the city was founded, and this bench read the
> popup; now they are step 2 of the founding page, beside the main screen's globe, and the city is founded when Start's dive lands.

**Uses:** [OpeningPolicies](OpeningPolicies.md) (18), [MenuGlobe](MenuGlobe.md) (17), [GlobeFrame](GlobeFrame.md) (9), [FollowBench](FollowBench.md) (6), [Founding](Founding.md) (6), [FoundingScreen](FoundingScreen.md) (5), [PolicyScreen](PolicyScreen.md) (4), [PagePictures](PagePictures.md) (4), [Pieces](Pieces.md) (4), [UserInterface](UserInterface.md) (3), [Palette](Palette.md) (3), [SteadyBench](SteadyBench.md) (3), [Game](Game.md) (2), [Money](Money.md) (2), [TaxPolicy](TaxPolicy.md) (2), [Frame](Frame.md) (1), [Ladder](Ladder.md) (1), [World](World.md) (1), [Kept](Kept.md) (1)

**Used by (1):** [OpeningPoliciesCheck](OpeningPoliciesCheck.md)

## Sections

| line | section |
|---:|---|
| 102 | · the page's own names and dials, for the harness to assert against |
| 136 | · the founding |
| 157 | · readings |
| 266 | · step 2's questions |
| 339 | · Fine-tune's dials |
| 379 | · what is wrong with the page, and where it stands |
| 552 | · presses |
| 563 | · late answers, the globe's clicks and the exit's question (REV-GLB1-B round 1) |
| 616 | · the globe's ground, its edge, its size and its zoom (REV-GLB1-B round 1, RC: findings 5, 10 and 12) |
| 933 | · the machinery |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 43 | `OpeningBench.ARRIVE_MS` | `150` | How long a press is left before the window is read (ms). |
| 46 | `OpeningBench.POLL_MS` | `50` | How long a wait is polled between its readings (ms). |
| 49 | `OpeningBench.EARTH_MS` | `120_000` | The longest the founding screen is left to look for the Earth's data (ms). |
| 52 | `OpeningBench.DIVE_MS` | `120_000` | The longest Start is given to dive into the spot and found the city (ms): a bound, the wait ending once the city's map is up. |
| 619 | `OpeningBench.WHEEL_NOTCH` | `40` | What a notch of a mouse wheel scrolls, deltaY: what the platform gives (the globe's wheel zooms by the exponent of a share of it). |

## Fields (state)

| line | field | says |
|---:|---|---|
| 54 | `private final Game g` |  |
| 55 | `private UserInterface ui` |  |
| 56 | `private Stage stage` |  |
| 565 | `private final List<Runnable> held` |  |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 40 | 941 | **type** `public final class OpeningBench` | The real window from its main menu, for OpeningPoliciesCheck (FO2, restated for GLB1-B): a city founded the way a player founds one - New city on the main screen, the spot, Next, the starting policies, Start - and the... |
| 59 | 18 | `public OpeningBench(Game g, double width, double height) throws Exception` | The game's window at its main menu, at this size. |
| 79 | 3 | `public static String startJavaFx()` | Why JavaFX cannot start here, or null when it is up. |
| 87 | 14 | `public void close() throws Exception` | The window put away; its city plays on by hand. |

### the page's own names and dials, for the harness to assert against (lines 102-135)

| line | len | member | says |
|---:|---:|---|---|
| 105 | 1 | `public static List<String> dialKeys()` | The dials' keys in the order of Fine-tune's rows (OpeningPolicies.DIALS). |
| 107 | 1 | `public static String dialName(String key)` | A dial's name on the page, and how much one step of it is (its Lever's grid). |
| 108 | 1 | `public static double dialStep(String key)` |  |
| 110 | 1 | `public static String reads(String key, double value)` | A dial's value as the page reads it ("4.00%", "60%"). |
| 112 | 1 | `public static List<String> questionNames()` | The questions' names in the order of their rows, and the words on a question's buttons in their order (OpeningPolicies.QUESTIONS, Choice). |
| 113 | 1 | `public static List<String> choiceLabels()` |  |
| 115 | 1 | `public static String foundingShare()` | What comes off every wage under the founding policy, nothing chosen: the figure step 2 opens on, as the page writes it. |
| 116 | 1 | `public static String accent()` |  |
| 117 | 1 | `public static String mainMenu()` |  |
| 118 | 1 | `public static String foundingScreen()` |  |
| 119 | 1 | `public static String mapScreen()` |  |
| 121 | 1 | `public static double panelWidth()` | The width of a panel's content (OpeningPolicies.PANEL_INNER) and of a panel with its padding (FoundingScreen.PANEL_W). |
| 122 | 1 | `public static double panelOuterWidth()` |  |
| 123 | 1 | `public static String pct0(double share)` |  |
| 124 | 1 | `public static String pct2(double share)` |  |
| 130 | 5 | `public static double shareWith(Map<String, Double> dials)` | What comes off every wage with the founding policy and these dials put on it through PolicyScreen.onCopy(), the setters' own door: a reading of the model, for a harness to hold the page's figure against (a dial alone,... |

### the founding (lines 136-156)

| line | len | member | says |
|---:|---:|---|---|
| 139 | 1 | `public void found(Founding choices) throws Exception` | A city founded with these choices and no promises, as UserInterface.foundCity() does it for a harness or a picture: the city opens on its map. |
| 145 | 5 | `public void toMenu() throws Exception` | The main screen, as a player gets to it: from a city, the pause box's Main menu; from the founding page, its menu; on it already, nothing. |
| 151 | 5 | `private Object field(String name) throws ReflectiveOperationException` |  |

### readings (lines 157-265)

| line | len | member | says |
|---:|---:|---|---|
| 159 | 1 | `private<T> T read(Callable<T> c) throws Exception` |  |
| 162 | 1 | `public String screen() throws Exception` | The screen on show (UserInterface.currentScreen). |
| 168 | 18 | `public boolean replaceIfAsked(long ms) throws Exception` | New city over a city whose autosave is its only copy asks first since SVS1 (DS-SAVE finding 7): the card's "Replace it" pressed, as a player who lets the city go presses it, once the card is up; nothing once the found... |
| 188 | 1 | `public boolean onMenu() throws Exception` | Whether the screen on show is one of the game's menus, the city's chrome away. |
| 191 | 8 | `public boolean until(long ms, Callable<Boolean> condition) throws Exception` | The condition (read through this bench, on the caller's thread) waited for, up to so many milliseconds: whether it came true. |
| 201 | 1 | `public boolean earthKnown() throws Exception` | Whether the founding page has heard back about the Earth's data (it is looked for off the screen's thread). |
| 204 | 1 | `public boolean onEarth() throws Exception` | Whether the founding page is on the real Earth, and not on a generated world. |
| 207 | 1 | `public boolean spotChosen() throws Exception` | Whether a spot is chosen on the globe, and where: latitude and longitude in degrees (NaN until one is). |
| 208 | 1 | `public double[] spot() throws Exception` |  |
| 211 | 1 | `public int step() throws Exception` | The step on show: 1, where and the money; 2, the starting policies. |
| 214 | 1 | `public String nameShown() throws Exception` | The city's name as the field holds it, and a name typed into the field as a player types it. |
| 215 | 1 | `public void typeName(String words) throws Exception` |  |
| 218 | 1 | `public Founding.Preset money() throws Exception` | The starting money chosen, and a card of it pressed as a player presses one (the card's title is the click's target). |
| 219 | 7 | `public void chooseMoney(Founding.Preset preset) throws Exception` |  |
| 228 | 1 | `public List<String> words() throws Exception` | Every word the page shows, in the order it is drawn: the founding page's panels while it is up, else the screen's. |
| 230 | 5 | `private static List<String> words(Node n)` |  |
| 237 | 7 | `public List<String> buttons() throws Exception` | Every button and link on show with words, in the order drawn. |
| 246 | 1 | `public boolean hasButton(String words) throws Exception` | Whether a button or link with these words is on show, and whether it can be pressed. |
| 247 | 1 | `public boolean enabled(String words) throws Exception` |  |
| 250 | 1 | `public Map<String, Double> promises() throws Exception` | What is staged on the page for the founded city: the dials not at their founding value, by key (OpeningPolicies.promises()). |
| 253 | 1 | `public List<String> staged() throws Exception` | What the player's moves on step 2 come to, as words: the dials not at their founding value ("Pension 0.00% → 60%"). |
| 256 | 1 | `public int stagedKeys() throws Exception` | How many keys the policy screen's staged set holds (a city's own, apart from the page's). |
| 259 | 6 | `public void stage(String key, double value) throws Exception` | A value staged on the policy screen and never applied, as a player leaves one behind (the dial's Ladder stages it so). |

### step 2's questions (lines 266-338)

| line | len | member | says |
|---:|---:|---|---|
| 269 | 7 | `public List<String> questions() throws Exception` | The questions on the page, by their names, top to bottom. |
| 278 | 7 | `public List<String> options(String question) throws Exception` | The words on a question's buttons, in their order. |
| 287 | 9 | `public String chosen(String question) throws Exception` | The button of a question that is lit (in the accent), or null when none is: the dials were fine-tuned off every answer. |
| 298 | 7 | `public void choose(String question, String option) throws Exception` | A question's button pressed, by the question's name and the words on the button. |
| 307 | 6 | `public String choiceTip(String question, String option) throws Exception` | A question's button's tooltip, by the question's name and the words on the button: what the choice promises (null with none). |
| 315 | 7 | `public String dialTip(String key) throws Exception` | The tooltip over a Fine-tune dial's name and what it is of, by the dial's key (null with none). |
| 323 | 5 | `private Node row(String question)` |  |
| 330 | 5 | `public String offEveryWage() throws Exception` | The figure under "Off every wage", as the page writes it ("9.45%"), or null when the caption is not on show. |
| 337 | 1 | `public double preview() throws Exception` | What the page's model says comes off every wage with everything staged: OpeningPolicies.previewPolicy()'s payslip share. |

### Fine-tune's dials (lines 339-378)

| line | len | member | says |
|---:|---:|---|---|
| 342 | 3 | **type** `public record DialView(String key, String name, double min, double max, double step, double current, String...` | One dial as the Lever has it, with how the page reads its ends, its step and its value, where the Ladder stands on it, and the slider's own ends and step (no line under it says them, GLB1-B). |
| 347 | 13 | `public DialView dialView(String key) throws Exception` | The dial of this key as the Lever has it at the founding policy, and as Fine-tune draws it. |
| 362 | 1 | `public List<String> dial(String key) throws Exception` | What a dial says, by its key: its name, what it is of, its Ladder's buttons, reading and ends in the order drawn. |
| 364 | 5 | `private Node dialNode(String key)` |  |
| 371 | 7 | `public void dialStep(String key, String glyph, int times) throws Exception` | A dial's + or - pressed so many times, the dial found by its key. |

### what is wrong with the page, and where it stands (lines 379-551)

| line | len | member | says |
|---:|---:|---|---|
| 385 | 54 | `public List<String> faults() throws Exception` | What is wrong with the founding page in the window it has: words past the window's edge or their panel's side, words cut short, words over words. |
| 441 | 4 | `private static Node panelOf(Node n, Node page)` | The child of the page's host that a node stands in (the panel), or null when it stands in none. |
| 447 | 7 | `public List<double[]> panelBoxes() throws Exception` | The panels in the scene, left to right: {x, y, width, height} of each. |
| 456 | 12 | `public List<String> buttonsOutside() throws Exception` | The buttons and links on show that stand even in part outside the window, by their words. |
| 470 | 1 | `public double[] windowSize() throws Exception` | The window's size as its scene has it: {width, height}. |
| 473 | 1 | `public double[] buttonBox(String words) throws Exception` | A button's box in the scene, {x, y, width, height}. |
| 476 | 7 | `public double scrollRoom() throws Exception` | How far anything on the page can scroll: 0 when it all stands whole. |
| 484 | 4 | `private static double[] box(Node n)` |  |
| 490 | 13 | `public List<String> drawn() throws Exception` | The page as drawn: every node under it by its class, words, style, box and state, a line each. |
| 505 | 8 | `public void shoot(java.io.File file) throws Exception` | The window as it shows now, as a PNG at this path, for the eye. |
| 515 | 1 | `public void redraw() throws Exception` | The window drawn again in place. |
| 518 | 1 | `public void redrawNew() throws Exception` | The page built again from nothing, as a first draw builds it: what an unchanged redraw is held equal to (REV-GLB1-B round 1, 16). |
| 521 | 1 | `public SteadyBench.Shape shape() throws Exception` | The whole scene measured, for SteadyBench.compare(): every node, so a node made, lost or moved by a redraw shows. |
| 524 | 1 | `public void focus(String words) throws Exception` | The button or link with these words given the focus, as a click or Tab leaves it. |
| 527 | 1 | `public Node focusOwner() throws Exception` | The node that has the focus in the window: the node itself, for a harness to hold it the same across a redraw. |
| 530 | 3 | `public void drag(String key, double value) throws Exception` | A dial's thumb dragged to a value and held there: its reading moves, and the hand is not let go (no release). |
| 535 | 1 | `public void clock(boolean run) throws Exception` | The clock set running by its own switch, or paused. |
| 538 | 1 | `public void letFenceDown() throws Exception` | The window's input fence let down, as if it had heard no key: the window lost its focus with a key down, and that key's release went elsewhere. |
| 541 | 10 | `public int layerChanges() throws Exception` | How often the title layer was emptied or filled while the window was drawn again: none, for a redraw that keeps the globe it stands on. |

### presses (lines 552-562)

| line | len | member | says |
|---:|---:|---|---|
| 555 | 1 | `public void month() throws Exception` | A month played and the window redrawn, as the clock does it. |
| 558 | 1 | `public void press(String words) throws Exception` | A button or link pressed, by its words: the founding page's, the main screen's, or the city's. |
| 561 | 1 | `public boolean waitForCity() throws Exception` | Start's dive waited out: whether the city's map came up within DIVE_MS. |

### late answers, the globe's clicks and the exit's question (REV-GLB1-B round 1) (lines 563-615)

| line | len | member | says |
|---:|---:|---|---|
| 568 | 6 | `public void holdAnswers(boolean on) throws Exception` | The page's worker answers and the dive's landing held, to land when released (on), or run as they always do (off); what was held stays held. |
| 576 | 3 | `public int held()` | How many answers are held. |
| 581 | 10 | `public void releaseHeld() throws Exception` | The held answers landed now, in the order they came, on the window's thread. |
| 593 | 1 | `public boolean flying() throws Exception` | Whether the globe is in a flight, and whether the page is in Start's dive. |
| 594 | 1 | `public boolean diving() throws Exception` |  |
| 600 | 15 | `public boolean clickGlobe(double dx, double dy) throws Exception` | A click on the globe, dx and dy pixels from where the spot is drawn, as a player clicks it (pressed, released, clicked), once the globe is still and has the spot in its picture. |

### the globe's ground, its edge, its size and its zoom (REV-GLB1-B round 1, RC: findings 5, 10 and 12) (lines 616-932)

| line | len | member | says |
|---:|---:|---|---|
| 621 | 1 | `private MenuGlobe globe() throws ReflectiveOperationException` |  |
| 623 | 5 | `private static Object inGlobe(MenuGlobe globe, String name) throws ReflectiveOperationException` |  |
| 630 | 6 | `private static void clickAt(MenuGlobe globe, double x, double y)` | A click as a player makes it (pressed, released, clicked) on the globe at a point of its pane. |
| 638 | 1 | `public ham.citybuildersim.World.Key globeKey() throws Exception` | The world the globe's picture on show was drawn on, as the page named it; null where it named none. |
| 641 | 1 | `public double globeKm() throws Exception` | The globe's scale and its widest, km a pixel; and its closest, which every globe has. |
| 642 | 1 | `public double globeWidest() throws Exception` |  |
| 643 | 1 | `public static double globeClosest()` |  |
| 646 | 1 | `public static double pickedKm()` | How close a pick opens the globe, km a pixel. |
| 649 | 7 | `private boolean globeReady() throws ReflectiveOperationException` | Whether the globe is still, its picture on show is the camera's (drawn for its size and its view), and the spot is in it. |
| 658 | 1 | `public boolean globeStill() throws Exception` | Waits for the globe to be still with its picture on show the camera's and the spot in it: whether it was. |
| 663 | 5 | `public boolean clickGlobeImage(double ix, double iy) throws Exception` | A click on the globe at a point of its picture - (ix, iy) pixels from the picture's top-left corner, so ix below 0 is left of it - once the globe is still. |
| 675 | 15 | `public double[] resizeGlobeAndClick(double scale, double fx, double fy) throws Exception` | The globe made `scale` times larger, as a window made larger does it (its pane resized and laid out, so the picture drawn for the old size is stretched over the new one and the new picture is yet to come), and, in tha... |
| 692 | 5 | `private Button zoomButton(String glyph) throws ReflectiveOperationException` | The globe's zoom button with these words ("+" or "-"); null with none. |
| 698 | 4 | `private boolean inGlobeTree(Node n)` |  |
| 704 | 1 | `public boolean hasZoomButton(String glyph) throws Exception` | Whether the globe on the title layer has a zoom button with these words that is on show, and its tooltip's words (null with none). |
| 705 | 3 | `public String zoomTip(String glyph) throws Exception` |  |
| 710 | 1 | `public double[] zoomBox(String glyph) throws Exception` | A zoom button's box in the scene, {x, y, width, height}. |
| 713 | 5 | `public boolean pressZoom(String glyph, int times) throws Exception` | A zoom button pressed so many times, in one turn; whether there was one. |
| 720 | 9 | `public void wheel(double deltaY) throws Exception` | The wheel turned on the globe's centre by this deltaY (a notch is WHEEL_NOTCH; positive is closer), as a player's hand does it. |
| 731 | 1 | `public void focusGlobe() throws Exception` | The focus put on the globe, or on one of the page's fields by its name in the page (nameField, searchField). |
| 732 | 1 | `public void focusField(String name) throws Exception` |  |
| 733 | 1 | `public boolean globeFocused() throws Exception` |  |
| 736 | 7 | `public int zoomButtonsShown() throws Exception` | How many zoom buttons ("+" and "-") the title layer shows: the founding page's globe has two, the main screen's none. |
| 744 | 1 | `public String searchShown() throws Exception` | What the search field holds, and a search typed into it. |
| 745 | 1 | `public void typeSearch(String words) throws Exception` |  |
| 747 | 1 | `public void quickStart() throws Exception` |  |
| 748 | 1 | `public Founding choices() throws Exception` |  |
| 750 | 4 | `public void picture() throws Exception` |  |
| 755 | 3 | `private TextInputControl moneyInput(String id)` |  |
| 759 | 1 | `public void focusMoney(String id) throws Exception` |  |
| 760 | 1 | `public String moneyText(String id) throws Exception` |  |
| 761 | 1 | `public void typeMoney(String id, String text) throws Exception` |  |
| 763 | 4 | `public void typeTreasury(String millions) throws Exception` |  |
| 769 | 6 | `public boolean releasedFoundingPage() throws Exception` | The window retains FoundingScreen across visits. |
| 777 | 1 | `public void typeSeed(String seed) throws Exception` | The world's seed field (More options open) typed into, and the seed the page holds. |
| 778 | 1 | `public String worldSeed() throws Exception` |  |
| 781 | 1 | `public void typePathSeed(String seed) throws Exception` | The path's seed typed into its field (More options open), as a player types one. |
| 784 | 10 | `public List<String> usable() throws Exception` | Every control on the page a player can use now: its words, or its kind for a field and an (i). |
| 796 | 6 | `public void startAndPick(String start, double lat, double lon) throws Exception` | Start pressed and, in the same turn, a spot picked as a late answer or a search's hit would pick it. |
| 804 | 1 | `public void askQuit() throws Exception` | The quit question asked, answered with Cancel, and whether it is up. |
| 805 | 1 | `public void answerQuit() throws Exception` |  |
| 806 | 1 | `public boolean quitAsked() throws Exception` |  |
| 809 | 10 | `private Node page()` | Where the presses look: the founding page's panels while it is up, the title layer on another menu, else the page in the city's sheet. |
| 820 | 1 | `private Node root()` |  |
| 823 | 1 | `private Node dock()` | The page beside the panel while one is docked there and no menu is up, else null (UX23: a promise's page docks beside Policy's list, its cards there). |
| 826 | 4 | `private Node onShow(java.util.function.Predicate<Node> is)` | The first node that is, on the page in the sheet or the menu (page()), then in the page docked beside the panel. |
| 832 | 7 | `private ButtonBase control(String words, boolean must)` | The button or link with these words that is on show; null (or a thrown fault) with none. |
| 841 | 6 | `private static String wordsOf(ButtonBase b)` | A button's words: its own, or the first label of its graphic (the main menu's buttons). |
| 849 | 7 | `public void step(String card, String glyph, int times) throws Exception` | A dial's + or − pressed so many times, the dial found by its card's title. |
| 858 | 1 | `public boolean says(String word) throws Exception` | Whether these exact words are visible in the panel or its dock. |
| 861 | 8 | `public double[] covered() throws Exception` | The contribution card's "Covered" bars, before and after, at the thumb where it stands: the figures its bars are drawn to. |
| 871 | 1 | `public List<String> card(String title) throws Exception` | A card's words, found by its title. |
| 874 | 9 | `public String cardRange(String title) throws Exception` | The Policy slider's visible reading carries its range and step. |
| 885 | 3 | `public void action(String starts) throws Exception` | A card's own action pressed (its "Set ..." on the policy screen), by the first of its words. |
| 890 | 3 | `public boolean hasAction(String starts) throws Exception` | Whether a card's own action stands anywhere on the page, by the first of its words. |
| 895 | 7 | `private Node cardOf(String title)` | The card a title stands in: the nearest box with a ground of its own that holds a dial or an action. |
| 903 | 5 | `private static Node under(Node root, java.util.function.Predicate<Node> is)` |  |
| 910 | 4 | `public void key(KeyCode code) throws Exception` | A key pressed on the window through the scene's filters, and let go. |
| 915 | 1 | `public void keyDown(KeyCode code) throws Exception` |  |
| 917 | 1 | `public void keyUp(KeyCode code) throws Exception` |  |
| 919 | 5 | `private void keyEvent(javafx.event.EventType<KeyEvent> type, KeyCode code)` |  |
| 926 | 6 | `public void promises(String page) throws Exception` | A page of the policy screen's PROMISES opened, as the rail and its chips open it. |

### the machinery (lines 933-980)

| line | len | member | says |
|---:|---:|---|---|
| 935 | 1 | **type** `private interface Act` |  |
| 935 | 1 | `void run() throws Exception` _(in OpeningBench.Act)_ |  |
| 937 | 5 | `private void act(Act a) throws Exception` |  |
| 943 | 7 | `private static void click(Node n)` |  |
| 951 | 4 | `private static void walk(Node n, java.util.function.Consumer<Node> each)` |  |
| 956 | 4 | `private static boolean visible(Node n)` |  |
| 961 | 4 | `private static boolean inTextBox(Node n)` |  |
| 967 | 13 | `private void settle() throws Exception` | Pulses and their layout, as the other benches settle. |

