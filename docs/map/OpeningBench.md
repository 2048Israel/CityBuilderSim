# OpeningBench.java - 334 lines · 54 methods · 2 constants · interface

`ham/citybuildersim/ui/OpeningBench.java` - generated 2026-11-30 by CodeMap; line numbers are as of that run.

> The real window from its main menu, for OpeningPoliciesCheck (FO2): a city founded through the founding screen or
> through its last step, and the opening policies' popup read and pressed as a player meets it.
> 
> <p>WHY. The popup stands between two screens no harness opened: SteadyBench and FrameBench land on a city already
> open. This is their window (UserInterface.start on a transparent stage off the screen) left at the main menu, with
> the founding's and the popup's handles; every reading and press runs on the FX thread, the layout's pulses after it.

**Uses:** [FollowBench](FollowBench.md) (6), [OpeningPolicies](OpeningPolicies.md) (4), [SteadyBench](SteadyBench.md) (4), [Pieces](Pieces.md) (4), [UserInterface](UserInterface.md) (3), [Game](Game.md) (2), [FoundingScreen](FoundingScreen.md) (2), [Frame](Frame.md) (1), [Founding](Founding.md) (1), [PagePictures](PagePictures.md) (1), [Sector](Sector.md) (1), [PolicyScreen](PolicyScreen.md) (1)

**Used by (1):** [OpeningPoliciesCheck](OpeningPoliciesCheck.md)

## Sections

| line | section |
|---:|---|
| 78 | · the popup's own names and dials, for the harness to assert against |
| 86 | · the founding |
| 106 | · readings |
| 178 | · presses |
| 297 | · the machinery |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 39 | `OpeningBench.ARRIVE_MS` | `150` | How long a press is left before the window is read (ms). |
| 42 | `OpeningBench.EARTH_MS` | `120_000` | The longest the founding screen is left to look for the Earth's data (ms). |

## Fields (state)

| line | field | says |
|---:|---|---|
| 44 | `private final Game g` |  |
| 45 | `private UserInterface ui` |  |
| 46 | `private Stage stage` |  |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 36 | 299 | **type** `public final class OpeningBench` | The real window from its main menu, for OpeningPoliciesCheck (FO2): a city founded through the founding screen or through its last step, and the opening policies' popup read and pressed as a player meets it. |
| 49 | 18 | `public OpeningBench(Game g, double width, double height) throws Exception` | The game's window at its main menu, at this size. |
| 69 | 3 | `public static String startJavaFx()` | Why JavaFX cannot start here, or null when it is up. |
| 74 | 3 | `public void close() throws Exception` | The window put away; its city plays on by hand. |

### the popup's own names and dials, for the harness to assert against (lines 78-85)

| line | len | member | says |
|---:|---:|---|---|
| 80 | 1 | `public static String popup()` |  |
| 81 | 1 | `public static List<String> popupPages()` |  |
| 82 | 1 | `public static String foundingScreen()` |  |
| 83 | 1 | `public static String mapScreen()` |  |
| 84 | 1 | `public static double panelWidth()` |  |

### the founding (lines 86-105)

| line | len | member | says |
|---:|---:|---|---|
| 89 | 1 | `public void found(Founding choices) throws Exception` | The founding screen's last step, with these choices: what Found's button and Enter both call. |
| 92 | 7 | `public void openFoundingScreen(String name) throws Exception` | The founding screen opened as New city opens it, on a generated world, the city named, its other defaults standing. |
| 100 | 5 | `private Object field(String name) throws ReflectiveOperationException` |  |

### readings (lines 106-177)

| line | len | member | says |
|---:|---:|---|---|
| 108 | 1 | `private<T> T read(Callable<T> c) throws Exception` |  |
| 111 | 1 | `public String screen() throws Exception` | The screen on show (UserInterface.currentScreen). |
| 114 | 1 | `public boolean onMenu() throws Exception` | Whether the screen on show is one of the game's menus, the city's chrome away. |
| 117 | 1 | `public List<String> words() throws Exception` | Every word the popup shows, in the order it is drawn. |
| 119 | 5 | `private static List<String> words(Node n)` |  |
| 126 | 1 | `public List<String> staged() throws Exception` | What is staged: the popup's list. |
| 129 | 1 | `public int stagedKeys() throws Exception` | How many keys the policy screen's staged set holds. |
| 132 | 1 | `public void stage(String key, double value) throws Exception` | A value staged on the policy screen and never applied, as a player leaves one behind. |
| 135 | 1 | `public double[] panelBox() throws Exception` | The popup's panel in the scene, {x, y, width, height}. |
| 138 | 1 | `public double[] buttonBox(String words) throws Exception` | A button of the popup's by its words, in the scene. |
| 141 | 1 | `public double scrollRoom() throws Exception` | How far the popup's cards can scroll: 0 when they stand whole. |
| 144 | 4 | `public double scrollTo(double fraction) throws Exception` | The popup's cards scrolled to the fraction given of their run; where they stand, in pixels. |
| 149 | 1 | `public double place() throws Exception` |  |
| 151 | 5 | `private ScrollPane scroller()` |  |
| 157 | 4 | `private static double[] box(Node n)` |  |
| 163 | 1 | `public SteadyBench.Shape shape() throws Exception` | The whole scene measured, for SteadyBench.compare(). |
| 166 | 11 | `public List<String> drawn() throws Exception` | The popup as drawn: every node under it by its class, words, style, box and state, a line each. |

### presses (lines 178-296)

| line | len | member | says |
|---:|---:|---|---|
| 181 | 1 | `public void redraw() throws Exception` | The window drawn again in place. |
| 184 | 1 | `public void redrawNew() throws Exception` | ...and with every kept node of the popup let go, so each is made new. |
| 187 | 1 | `public void month() throws Exception` | A month played and the window redrawn, as the clock does it. |
| 190 | 7 | `public void clock(boolean run) throws Exception` | The clock set running by its own switch, or paused. |
| 199 | 1 | `public void press(String words) throws Exception` | A button pressed, by its words: the popup's, or the founding screen's. |
| 202 | 1 | `private Node root()` | Where the presses look: the popup or the founding screen while one is up, else the page in the city's sheet. |
| 204 | 6 | `private Button button(String words)` |  |
| 212 | 7 | `public void step(String card, String glyph, int times) throws Exception` | A dial's + or − pressed so many times, the dial found by its card's title. |
| 221 | 10 | `public int layerChanges() throws Exception` | How often the popup's layer was emptied or filled while the window was drawn again: none, for a redraw that set its figures on the nodes on show. |
| 233 | 1 | `public List<String> card(String title) throws Exception` | A card's words, found by its title. |
| 236 | 3 | `public void toggle(Sector sector) throws Exception` | A sector's toggle pressed, the card found by the sector's name. |
| 241 | 3 | `public void action(String starts) throws Exception` | A card's own action pressed (its "Set ..." on the policy screen), by the first of its words. |
| 246 | 3 | `public boolean hasAction(String starts) throws Exception` | Whether a card's own action stands anywhere on the page, by the first of its words. |
| 251 | 6 | `public void takeOut(String words) throws Exception` | A staged chip's × clicked, by the chip's words. |
| 259 | 7 | `private Node cardOf(String title)` | The card a title stands in: the nearest box with a ground of its own that holds a dial or an action. |
| 267 | 5 | `private static Node under(Node root, java.util.function.Predicate<Node> is)` |  |
| 274 | 4 | `public void key(KeyCode code) throws Exception` | A key pressed on the window through the scene's filters, and let go. |
| 279 | 1 | `public void keyDown(KeyCode code) throws Exception` |  |
| 281 | 1 | `public void keyUp(KeyCode code) throws Exception` |  |
| 283 | 5 | `private void keyEvent(javafx.event.EventType<KeyEvent> type, KeyCode code)` |  |
| 290 | 6 | `public void promises(String page) throws Exception` | A page of the policy screen's PROMISES opened, as the rail and its chips open it. |

### the machinery (lines 297-334)

| line | len | member | says |
|---:|---:|---|---|
| 299 | 1 | **type** `private interface Act` |  |
| 299 | 1 | `void run() throws Exception` _(in OpeningBench.Act)_ |  |
| 301 | 5 | `private void act(Act a) throws Exception` |  |
| 307 | 7 | `private static void click(Node n)` |  |
| 315 | 4 | `private static void walk(Node n, java.util.function.Consumer<Node> each)` |  |
| 321 | 13 | `private void settle() throws Exception` | Pulses and their layout, as the other benches settle. |

