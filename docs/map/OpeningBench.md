# OpeningBench.java - 526 lines · 79 methods · 2 constants · interface

`ham/citybuildersim/ui/OpeningBench.java` - generated 2026-12-12 by CodeMap; line numbers are as of that run.

> The real window from its main menu, for OpeningPoliciesCheck (FO2): a city founded through the founding screen or
> through its last step, and the opening policies' popup read and pressed as a player meets it.
> 
> <p>WHY. The popup stands between two screens no harness opened: SteadyBench and FrameBench land on a city already
> open. This is their window (UserInterface.start on a transparent stage off the screen) left at the main menu, with
> the founding's and the popup's handles; every reading and press runs on the FX thread, the layout's pulses after it.

**Uses:** [OpeningPolicies](OpeningPolicies.md) (13), [FollowBench](FollowBench.md) (6), [PolicyScreen](PolicyScreen.md) (6), [SteadyBench](SteadyBench.md) (5), [Pieces](Pieces.md) (5), [UserInterface](UserInterface.md) (4), [Ladder](Ladder.md) (4), [Sector](Sector.md) (4), [Game](Game.md) (2), [Palette](Palette.md) (2), [FoundingScreen](FoundingScreen.md) (2), [PagePictures](PagePictures.md) (2), [TaxPolicy](TaxPolicy.md) (2), [Frame](Frame.md) (1), [Founding](Founding.md) (1), [Money](Money.md) (1)

**Used by (1):** [OpeningPoliciesCheck](OpeningPoliciesCheck.md)

## Sections

| line | section |
|---:|---|
| 93 | · the popup's own names and dials, for the harness to assert against |
| 102 | · the founding |
| 122 | · readings |
| 336 | · presses |
| 489 | · the machinery |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 40 | `OpeningBench.ARRIVE_MS` | `150` | How long a press is left before the window is read (ms). |
| 43 | `OpeningBench.EARTH_MS` | `120_000` | The longest the founding screen is left to look for the Earth's data (ms). |

## Fields (state)

| line | field | says |
|---:|---|---|
| 45 | `private final Game g` |  |
| 46 | `private UserInterface ui` |  |
| 47 | `private Stage stage` |  |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 37 | 490 | **type** `public final class OpeningBench` | The real window from its main menu, for OpeningPoliciesCheck (FO2): a city founded through the founding screen or through its last step, and the opening policies' popup read and pressed as a player meets it. |
| 50 | 18 | `public OpeningBench(Game g, double width, double height) throws Exception` | The game's window at its main menu, at this size. |
| 70 | 3 | `public static String startJavaFx()` | Why JavaFX cannot start here, or null when it is up. |
| 78 | 14 | `public void close() throws Exception` | The window put away; its city plays on by hand. |

### the popup's own names and dials, for the harness to assert against (lines 93-101)

| line | len | member | says |
|---:|---:|---|---|
| 95 | 1 | `public static String popup()` |  |
| 96 | 1 | `public static List<String> popupDials()` |  |
| 97 | 1 | `public static String accent()` |  |
| 98 | 1 | `public static String foundingScreen()` |  |
| 99 | 1 | `public static String mapScreen()` |  |
| 100 | 1 | `public static double panelWidth()` |  |

### the founding (lines 102-121)

| line | len | member | says |
|---:|---:|---|---|
| 105 | 1 | `public void found(Founding choices) throws Exception` | The founding screen's last step, with these choices: what Found's button and Enter both call. |
| 108 | 7 | `public void openFoundingScreen(String name) throws Exception` | The founding screen opened as New city opens it, on a generated world, the city named, its other defaults standing. |
| 116 | 5 | `private Object field(String name) throws ReflectiveOperationException` |  |

### readings (lines 122-335)

| line | len | member | says |
|---:|---:|---|---|
| 124 | 1 | `private<T> T read(Callable<T> c) throws Exception` |  |
| 127 | 1 | `public String screen() throws Exception` | The screen on show (UserInterface.currentScreen). |
| 130 | 1 | `public boolean onMenu() throws Exception` | Whether the screen on show is one of the game's menus, the city's chrome away. |
| 133 | 1 | `public List<String> words() throws Exception` | Every word the popup shows, in the order it is drawn. |
| 135 | 5 | `private static List<String> words(Node n)` |  |
| 142 | 1 | `public List<String> staged() throws Exception` | What is staged: the popup's list. |
| 145 | 1 | `public int stagedKeys() throws Exception` | How many keys the policy screen's staged set holds. |
| 148 | 1 | `public void stage(String key, double value) throws Exception` | A value staged on the policy screen and never applied, as a player leaves one behind. |
| 155 | 1 | `public void reopen() throws Exception` | The popup opened over a city that has months behind it: a founding has nobody in it and no wage paid, so every figure its promises would change is nil there, and a sum of two dials is told from one of them only on a c... |
| 158 | 1 | `public TaxPolicy stagedPolicy() throws Exception` | The city's policy with everything staged put through a copy: the one reading every figure on the popup is to be of (PolicyScreen.stagedPolicy()). |
| 161 | 1 | `public static String amount(double thousands)` | The words the popup writes a sum of money in thousands, a share to none and to two places in (PolicyScreen.amount(), pct0(); Money.pct2()). |
| 162 | 1 | `public static String pct0(double share)` |  |
| 163 | 1 | `public static String pct2(double share)` |  |
| 166 | 7 | `public List<String> popupRows() throws Exception` | The rows of the page by whom, by their names, top to bottom. |
| 175 | 3 | `public List<String> row(String name) throws Exception` | What a row says, by its name: its words in the order drawn. |
| 180 | 3 | `public double[] rowBox(String name) throws Exception` | A row's box in the scene, {x, y, width, height}, by its name; the head's with null. |
| 185 | 3 | `public List<String> head() throws Exception` | What the page's head says: its three figures, each as "caption, as it stands, then the staged figure if it moved". |
| 190 | 2 | **type** `public record DialView(String key, String name, double min, double max, double step, double current, String...` | One dial as the Lever has it, with how the page reads its ends, its step and its value, and where the Ladder stands on it. |
| 194 | 14 | `public DialView dialView(String key) throws Exception` | The dial of this key as the Lever has it and as the page draws it. |
| 210 | 1 | `public List<String> dial(String key) throws Exception` | What a dial says, by its key: its name, its Ladder's buttons, reading, tick and ends in the order drawn. |
| 212 | 5 | `private Node dialNode(String key)` |  |
| 219 | 7 | `public void dialStep(String key, String glyph, int times) throws Exception` | A dial's + or - pressed so many times, the dial found by its key. |
| 228 | 4 | `public void protect(Sector sector) throws Exception` | A sector's chip pressed, the sectors unfolded first when it is past the first few. |
| 233 | 3 | `private boolean chipShown(Sector sector) throws Exception` |  |
| 238 | 4 | `public void more() throws Exception` | "+ more" or "fewer" pressed: the sectors past the first few unfolded, or folded. |
| 244 | 6 | `public double tick(Sector sector) throws Exception` | A sector chip's tick as drawn: 1 ticked, 0 not, NaN with no tick on it at all. |
| 252 | 39 | `public List<String> faults() throws Exception` | What is wrong with the popup in the window it has: what stands past its panel's side, words cut short, words over words. |
| 293 | 1 | `public double[] panelBox() throws Exception` | The popup's panel in the scene, {x, y, width, height}. |
| 296 | 1 | `public double[] buttonBox(String words) throws Exception` | A button of the popup's by its words, in the scene. |
| 299 | 1 | `public double scrollRoom() throws Exception` | How far the popup's rows can scroll: 0 when they stand whole. |
| 302 | 4 | `public double scrollTo(double fraction) throws Exception` | The popup's rows scrolled to the fraction given of their run; where they stand, in pixels. |
| 307 | 1 | `public double place() throws Exception` |  |
| 309 | 5 | `private ScrollPane scroller()` |  |
| 315 | 4 | `private static double[] box(Node n)` |  |
| 321 | 1 | `public SteadyBench.Shape shape() throws Exception` | The whole scene measured, for SteadyBench.compare(). |
| 324 | 11 | `public List<String> drawn() throws Exception` | The popup as drawn: every node under it by its class, words, style, box and state, a line each. |

### presses (lines 336-488)

| line | len | member | says |
|---:|---:|---|---|
| 339 | 8 | `public void shoot(java.io.File file) throws Exception` | The window as it shows now, as a PNG at this path, for the eye. |
| 349 | 1 | `public void redraw() throws Exception` | The window drawn again in place. |
| 352 | 1 | `public void redrawNew() throws Exception` | ...and with every kept node of the popup let go, so each is made new. |
| 355 | 1 | `public void month() throws Exception` | A month played and the window redrawn, as the clock does it. |
| 358 | 7 | `public void clock(boolean run) throws Exception` | The clock set running by its own switch, or paused. |
| 367 | 1 | `public void press(String words) throws Exception` | A button pressed, by its words: the popup's, or the founding screen's. |
| 370 | 1 | `private Node root()` | Where the presses look: the popup or the founding screen while one is up, else the page in the city's sheet. |
| 373 | 1 | `private Node dock()` | The page beside the panel while one is docked there and no popup is up, else null (UX23: a promise's page docks beside Policy's list, its cards there). |
| 376 | 4 | `private Node onShow(java.util.function.Predicate<Node> is)` | The first node that is, on the page in the sheet or the popup (root()), then in the page docked beside the panel. |
| 381 | 7 | `private Button button(String words)` |  |
| 390 | 7 | `public void step(String card, String glyph, int times) throws Exception` | A dial's + or − pressed so many times, the dial found by its card's title. |
| 399 | 10 | `public int layerChanges() throws Exception` | How often the popup's layer was emptied or filled while the window was drawn again: none, for a redraw that set its figures on the nodes on show. |
| 411 | 1 | `public static String noPayroll()` | What a card says whose figures come off the wages while none is paid (EIF1), and whether any word on show reads exactly this. |
| 412 | 1 | `public boolean says(String word) throws Exception` |  |
| 415 | 8 | `public double[] covered() throws Exception` | The contribution card's "Covered" bars, before and after, at the thumb where it stands: the figures its bars are drawn to. |
| 425 | 1 | `public List<String> card(String title) throws Exception` | A card's words, found by its title. |
| 428 | 3 | `public void toggle(Sector sector) throws Exception` | A sector's toggle pressed, the card found by the sector's name. |
| 433 | 3 | `public void action(String starts) throws Exception` | A card's own action pressed (its "Set ..." on the policy screen), by the first of its words. |
| 438 | 3 | `public boolean hasAction(String starts) throws Exception` | Whether a card's own action stands anywhere on the page, by the first of its words. |
| 443 | 6 | `public void takeOut(String words) throws Exception` | A staged chip's × clicked, by the chip's words. |
| 451 | 7 | `private Node cardOf(String title)` | The card a title stands in: the nearest box with a ground of its own that holds a dial or an action. |
| 459 | 5 | `private static Node under(Node root, java.util.function.Predicate<Node> is)` |  |
| 466 | 4 | `public void key(KeyCode code) throws Exception` | A key pressed on the window through the scene's filters, and let go. |
| 471 | 1 | `public void keyDown(KeyCode code) throws Exception` |  |
| 473 | 1 | `public void keyUp(KeyCode code) throws Exception` |  |
| 475 | 5 | `private void keyEvent(javafx.event.EventType<KeyEvent> type, KeyCode code)` |  |
| 482 | 6 | `public void promises(String page) throws Exception` | A page of the policy screen's PROMISES opened, as the rail and its chips open it. |

### the machinery (lines 489-526)

| line | len | member | says |
|---:|---:|---|---|
| 491 | 1 | **type** `private interface Act` |  |
| 491 | 1 | `void run() throws Exception` _(in OpeningBench.Act)_ |  |
| 493 | 5 | `private void act(Act a) throws Exception` |  |
| 499 | 7 | `private static void click(Node n)` |  |
| 507 | 4 | `private static void walk(Node n, java.util.function.Consumer<Node> each)` |  |
| 513 | 13 | `private void settle() throws Exception` | Pulses and their layout, as the other benches settle. |

