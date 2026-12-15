# LaunchNoteBench.java - 571 lines · 68 methods · 1 constants · interface

`ham/citybuildersim/ui/LaunchNoteBench.java` - generated 2026-12-15 by CodeMap; line numbers are as of that run.

> The real window at its first screen, for LaunchNoteCheck (LN1): made as a player's launch makes it, or as
> every other bench makes it, on a scratch city; the launch note, the main menu and Send feedback's box
> read and pressed, and pictured for the notes.

**Uses:** [UserInterface](UserInterface.md) (8), [FollowBench](FollowBench.md) (7), [InputLog](InputLog.md) (5), [DemoEndScreen](DemoEndScreen.md) (3), [PagePictures](PagePictures.md) (3), [FirstHour](FirstHour.md) (2), [InputRecorder](InputRecorder.md) (2), [Game](Game.md) (1), [GameVersion](GameVersion.md) (1), [LaunchNoteScreen](LaunchNoteScreen.md) (1), [FeedbackScreen](FeedbackScreen.md) (1), [FollowRules](FollowRules.md) (1), [Founding](Founding.md) (1), [Notice](Notice.md) (1), [FrameBench](FrameBench.md) (1)

**Used by (2):** [DemoCapCheck](DemoCapCheck.md), [LaunchNoteCheck](LaunchNoteCheck.md)

## Sections

| line | section |
|---:|---|
| 113 | · the names the harness asserts against |
| 119 | · the demo's end (CAP1, DemoCapCheck): a played city, the real clock and its play button |
| 221 | · the window's first screen, and a city |
| 247 | · readings |
| 337 | · presses |
| 511 | · the machinery |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 39 | `LaunchNoteBench.ARRIVE_MS` | `150` | How long a press is left before the window is read (ms). |

## Fields (state)

| line | field | says |
|---:|---|---|
| 41 | `private UserInterface ui` |  |
| 42 | `private Stage stage` |  |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 36 | 536 | **type** `public final class LaunchNoteBench` | The real window at its first screen, for LaunchNoteCheck (LN1): made as a player's launch makes it, or as every other bench makes it, on a scratch city; the launch note, the main menu and Send feedback's box read and ... |
| 45 | 17 | `public LaunchNoteBench(Game g, boolean launched, double width, double height) throws Exception` | The window at this size: launched, as JavaFX makes a player's; otherwise as every bench makes its own. |
| 64 | 3 | `public double menuGap() throws Exception` | The gap between the main menu column's rows, as it is placed now (the column is Quit's parent), or NaN with no Quit (SCW1, MFT1). |
| 69 | 1 | `public static double menuGapWide()` | The mockups' gap, from which a short window closes it (UserInterface.MENU_GAP). |
| 72 | 1 | `public static double menuGapLeast()` | The least a short window closes it to (UserInterface.MENU_GAP_LEAST). |
| 75 | 16 | `public boolean versionBesideMenu() throws Exception` | Whether the entire version label is in the margin to the left of the menu column. |
| 93 | 3 | `public static String startJavaFx()` | Why JavaFX cannot start here, or null when it is up. |
| 98 | 14 | `public void close() throws Exception` | The window put away, its timers stopped and its screens let go (OpeningBench.close's reasons). |

### the names the harness asserts against (lines 113-118)

| line | len | member | says |
|---:|---:|---|---|
| 115 | 1 | `public static String noteScreen()` |  |
| 116 | 1 | `public static String feedbackScreen()` |  |
| 117 | 1 | `public static List<String> gameMenus()` |  |

### the demo's end (CAP1, DemoCapCheck): a played city, the real clock and its play button (lines 119-220)

| line | len | member | says |
|---:|---:|---|---|
| 121 | 1 | `public static String demoEndScreen()` |  |
| 124 | 1 | `public static List<String> storeOpened()` | Every address the closing screen's store button was asked to open this run. |
| 130 | 5 | `public static List<String> countBrowser()` | The closing screen's browser swapped for a list, for the rest of this JVM: what the list holds is every address that reached the browser's door. |
| 140 | 6 | `public String tourToItsEnd() throws Exception` | The tutorial begun as the menu's Tutorial begins it, walked by Next to its last card and its button pressed (Run the city, past the founding): the screen on show after (DemoCapCheck 6, REV-TOUR2 9). |
| 148 | 6 | `public void openPlayed() throws Exception` | The game's own city opened in the window as it stands, as a load opens it (FrameBench's way in). |
| 156 | 1 | `public void fastest() throws Exception` | The clock's speed set to its top rung, as the ladder's last click sets it. |
| 159 | 12 | `public void play() throws Exception` | The header's play button pressed, the control a player presses (FollowBench.clockButton's way to it). |
| 173 | 1 | `public boolean clockRunning() throws Exception` | Whether the clock runs. |
| 176 | 8 | `public boolean waitClockStops(long ms) throws Exception` | Waits until the clock stops itself or the time is up; whether it stopped. |
| 186 | 9 | `public List<String> headerWords() throws Exception` | The header's words on show, the line under the clock among them. |
| 197 | 12 | `public List<String> headerCut() throws Exception` | The header's labels whose words are cut short on show (faults()' rule, for the strip). |
| 211 | 6 | `public void size(double width, double height) throws Exception` | The window made this size, and laid out. |
| 219 | 1 | `public void history() throws Exception` | The History tab's screen opened, as its rail button opens it. |

### the window's first screen, and a city (lines 221-246)

| line | len | member | says |
|---:|---:|---|---|
| 224 | 1 | `public void opening(boolean noteOn) throws Exception` | The first screen drawn again as start() draws it, with the switch given (UserInterface.opening). |
| 231 | 12 | `public boolean openCity(Founding choices) throws Exception` | A city founded with these choices and opened as it stands, its promises skipped (OpeningBench.found's way in), and the tutorial's offer, which a player's window raises on the founded city (TOUR1), skipped as a player ... |
| 245 | 1 | `public void menu() throws Exception` | The main menu, as Esc opens it. |

### readings (lines 247-336)

| line | len | member | says |
|---:|---:|---|---|
| 249 | 1 | `private<T> T read(Callable<T> c) throws Exception` |  |
| 252 | 1 | `public String screen() throws Exception` | The screen on show (UserInterface.currentScreen). |
| 255 | 1 | `public boolean cityOpen() throws Exception` | Whether a city is open in the window. |
| 258 | 10 | `public List<String> words() throws Exception` | Every word on show, in the order drawn: the title layer's while it is up, else the middle column's. |
| 270 | 1 | `public boolean hasButton(String words) throws Exception` | Whether a button with these words is on show. |
| 273 | 1 | `public boolean isDefault(String words) throws Exception` | Whether the button with these words is the one Enter presses. |
| 276 | 1 | `public boolean enabled(String words) throws Exception` | Whether the button with these words can be pressed. |
| 279 | 1 | `public boolean overBackdrop() throws Exception` | Whether the page on show is drawn over the title's backdrop (no city open) rather than in the middle column. |
| 282 | 1 | `public String typed() throws Exception` | What the box's text and contact hold, and what its status says (null when it says nothing). |
| 283 | 1 | `public String contactTyped() throws Exception` |  |
| 284 | 3 | `public String status() throws Exception` |  |
| 287 | 1 | `public boolean sending() throws Exception` |  |
| 293 | 33 | `public List<String> faults() throws Exception` | What is wrong with the page in the window it has: words past the window's side or foot, words cut short, words over words (OpeningBench.faults' rules, for the whole page on show). |
| 328 | 5 | `public boolean fxFree(long ms) throws Exception` | Whether the screen's thread is free: a task put on it now runs within so many milliseconds. |
| 335 | 1 | `public static String fxThread() throws Exception` | The name of the screen's thread. |

### presses (lines 337-510)

| line | len | member | says |
|---:|---:|---|---|
| 340 | 7 | `public void press(String words) throws Exception` | The button with these words pressed. |
| 349 | 6 | `public void confirmFrom(String words) throws Exception` | The shared confirmation above an already focused main-menu button. |
| 356 | 7 | `public void dialogKey(KeyCode key, boolean shift) throws Exception` |  |
| 364 | 3 | `public String focusedButton() throws Exception` |  |
| 369 | 18 | `public void openLetter(Notice notice) throws Exception` | Open a letter through its heading, on the live Letters page. |
| 389 | 6 | `public void pressLater(String words)` | The button with these words pressed on the screen's thread, not waited for: the press goes on while the caller reads. |
| 401 | 20 | `public List<String> over(String words) throws Exception` | What the button with these words stands over: every other button whose face it overlaps, and every word outside it that it covers, and whether it is inside the window. |
| 422 | 4 | `private static boolean isIn(Node n, Node in)` |  |
| 428 | 1 | `public void type(String words) throws Exception` | Words typed into the box, as a paste puts them: through its limit. |
| 429 | 1 | `public void typeContact(String words) throws Exception` |  |
| 432 | 3 | `public boolean editable() throws Exception` | Whether the box's words and contact can be changed now. |
| 440 | 15 | `public void keys(String letters) throws Exception` | Letters as the keyboard sends them, pressed, typed and released, to what has the keys (the box's words when it is on show, else the page): what the scene's filters, the input log's among them, see. |
| 457 | 9 | `public boolean record(long ms) throws Exception` | The city on show recorded (its folder the scratch city's), up to so many ms for the input log to open; whether it did. |
| 468 | 14 | `public List<String> loggedKeys() throws Exception` | The recording stopped and its input log closed: the words of every key it kept, pressed or released, in order ("" for a key with none). |
| 483 | 5 | `private InputRecorder recorder() throws Exception` |  |
| 490 | 4 | `public boolean sendAndWait(long ms) throws Exception` | Send pressed, and the answer waited for, up to so many milliseconds; whether it came. |
| 496 | 8 | `public boolean waitAnswer(long ms) throws Exception` | The answer to a send already pressed waited for, up to so many milliseconds; whether it came. |
| 506 | 4 | `public void picture(File file) throws Exception` | The window as it stands, as a PNG (the notes' pictures). |

### the machinery (lines 511-571)

| line | len | member | says |
|---:|---:|---|---|
| 514 | 3 | `private Node page()` | The page on show: the title layer's content while it is over the window, else the middle column (showTitleLayer takes the layer off). |
| 518 | 7 | `private Button find(String words)` |  |
| 527 | 6 | `private static String buttonWords(Button b)` | A button's words: its own, or the first label of its graphic (the main menu's buttons). |
| 534 | 4 | `private static boolean visible(Node n)` |  |
| 539 | 4 | `private static boolean inTextBox(Node n)` |  |
| 544 | 1 | **type** `private interface Act` |  |
| 544 | 1 | `void run() throws Exception` _(in LaunchNoteBench.Act)_ |  |
| 546 | 5 | `private void act(Act a) throws Exception` |  |
| 552 | 4 | `private static void walk(Node n, java.util.function.Consumer<Node> each)` |  |
| 558 | 13 | `private void settle() throws Exception` | Pulses and their layout, as the other benches settle. |

