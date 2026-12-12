# LaunchNoteBench.java - 463 lines · 58 methods · 1 constants · interface

`ham/citybuildersim/ui/LaunchNoteBench.java` - generated 2026-12-12 by CodeMap; line numbers are as of that run.

> The real window at its first screen, for LaunchNoteCheck (LN1): made as a player's launch makes it, or as
> every other bench makes it, on a scratch city; the launch note, the main menu and Send feedback's box
> read and pressed, and pictured for the notes.

**Uses:** [FollowBench](FollowBench.md) (7), [UserInterface](UserInterface.md) (6), [InputLog](InputLog.md) (5), [PagePictures](PagePictures.md) (3), [DemoEndScreen](DemoEndScreen.md) (2), [InputRecorder](InputRecorder.md) (2), [Game](Game.md) (1), [LaunchNoteScreen](LaunchNoteScreen.md) (1), [FeedbackScreen](FeedbackScreen.md) (1), [FollowRules](FollowRules.md) (1), [Founding](Founding.md) (1)

**Used by (2):** [DemoCapCheck](DemoCapCheck.md), [LaunchNoteCheck](LaunchNoteCheck.md)

## Sections

| line | section |
|---:|---|
| 78 | · the names the harness asserts against |
| 84 | · the demo's end (CAP1, DemoCapCheck): a played city, the real clock and its play button |
| 165 | · the window's first screen, and a city |
| 179 | · readings |
| 269 | · presses |
| 403 | · the machinery |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 33 | `LaunchNoteBench.ARRIVE_MS` | `150` | How long a press is left before the window is read (ms). |

## Fields (state)

| line | field | says |
|---:|---|---|
| 35 | `private UserInterface ui` |  |
| 36 | `private Stage stage` |  |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 30 | 434 | **type** `public final class LaunchNoteBench` | The real window at its first screen, for LaunchNoteCheck (LN1): made as a player's launch makes it, or as every other bench makes it, on a scratch city; the launch note, the main menu and Send feedback's box read and ... |
| 39 | 17 | `public LaunchNoteBench(Game g, boolean launched, double width, double height) throws Exception` | The window at this size: launched, as JavaFX makes a player's; otherwise as every bench makes its own. |
| 58 | 3 | `public static String startJavaFx()` | Why JavaFX cannot start here, or null when it is up. |
| 63 | 14 | `public void close() throws Exception` | The window put away, its timers stopped and its screens let go (OpeningBench.close's reasons). |

### the names the harness asserts against (lines 78-83)

| line | len | member | says |
|---:|---:|---|---|
| 80 | 1 | `public static String noteScreen()` |  |
| 81 | 1 | `public static String feedbackScreen()` |  |
| 82 | 1 | `public static List<String> gameMenus()` |  |

### the demo's end (CAP1, DemoCapCheck): a played city, the real clock and its play button (lines 84-164)

| line | len | member | says |
|---:|---:|---|---|
| 86 | 1 | `public static String demoEndScreen()` |  |
| 89 | 1 | `public static List<String> storeOpened()` | Every address the closing screen's store button was asked to open this run. |
| 92 | 6 | `public void openPlayed() throws Exception` | The game's own city opened in the window as it stands, as a load opens it (FrameBench's way in). |
| 100 | 1 | `public void fastest() throws Exception` | The clock's speed set to its top rung, as the ladder's last click sets it. |
| 103 | 12 | `public void play() throws Exception` | The header's play button pressed, the control a player presses (FollowBench.clockButton's way to it). |
| 117 | 1 | `public boolean clockRunning() throws Exception` | Whether the clock runs. |
| 120 | 8 | `public boolean waitClockStops(long ms) throws Exception` | Waits until the clock stops itself or the time is up; whether it stopped. |
| 130 | 9 | `public List<String> headerWords() throws Exception` | The header's words on show, the line under the clock among them. |
| 141 | 12 | `public List<String> headerCut() throws Exception` | The header's labels whose words are cut short on show (faults()' rule, for the strip). |
| 155 | 6 | `public void size(double width, double height) throws Exception` | The window made this size, and laid out. |
| 163 | 1 | `public void history() throws Exception` | The History tab's screen opened, as its rail button opens it. |

### the window's first screen, and a city (lines 165-178)

| line | len | member | says |
|---:|---:|---|---|
| 168 | 1 | `public void opening(boolean noteOn) throws Exception` | The first screen drawn again as start() draws it, with the switch given (UserInterface.opening). |
| 171 | 4 | `public void openCity(Founding choices) throws Exception` | A city founded with these choices and opened as it stands, its promises skipped (OpeningBench.found's way in). |
| 177 | 1 | `public void menu() throws Exception` | The main menu, as Esc opens it. |

### readings (lines 179-268)

| line | len | member | says |
|---:|---:|---|---|
| 181 | 1 | `private<T> T read(Callable<T> c) throws Exception` |  |
| 184 | 1 | `public String screen() throws Exception` | The screen on show (UserInterface.currentScreen). |
| 187 | 1 | `public boolean cityOpen() throws Exception` | Whether a city is open in the window. |
| 190 | 10 | `public List<String> words() throws Exception` | Every word on show, in the order drawn: the title layer's while it is up, else the middle column's. |
| 202 | 1 | `public boolean hasButton(String words) throws Exception` | Whether a button with these words is on show. |
| 205 | 1 | `public boolean isDefault(String words) throws Exception` | Whether the button with these words is the one Enter presses. |
| 208 | 1 | `public boolean enabled(String words) throws Exception` | Whether the button with these words can be pressed. |
| 211 | 1 | `public boolean overBackdrop() throws Exception` | Whether the page on show is drawn over the title's backdrop (no city open) rather than in the middle column. |
| 214 | 1 | `public String typed() throws Exception` | What the box's text and contact hold, and what its status says (null when it says nothing). |
| 215 | 1 | `public String contactTyped() throws Exception` |  |
| 216 | 3 | `public String status() throws Exception` |  |
| 219 | 1 | `public boolean sending() throws Exception` |  |
| 225 | 33 | `public List<String> faults() throws Exception` | What is wrong with the page in the window it has: words past the window's side or foot, words cut short, words over words (OpeningBench.faults' rules, for the whole page on show). |
| 260 | 5 | `public boolean fxFree(long ms) throws Exception` | Whether the screen's thread is free: a task put on it now runs within so many milliseconds. |
| 267 | 1 | `public static String fxThread() throws Exception` | The name of the screen's thread. |

### presses (lines 269-402)

| line | len | member | says |
|---:|---:|---|---|
| 272 | 7 | `public void press(String words) throws Exception` | The button with these words pressed. |
| 281 | 6 | `public void pressLater(String words)` | The button with these words pressed on the screen's thread, not waited for: the press goes on while the caller reads. |
| 293 | 20 | `public List<String> over(String words) throws Exception` | What the button with these words stands over: every other button whose face it overlaps, and every word outside it that it covers, and whether it is inside the window. |
| 314 | 4 | `private static boolean isIn(Node n, Node in)` |  |
| 320 | 1 | `public void type(String words) throws Exception` | Words typed into the box, as a paste puts them: through its limit. |
| 321 | 1 | `public void typeContact(String words) throws Exception` |  |
| 324 | 3 | `public boolean editable() throws Exception` | Whether the box's words and contact can be changed now. |
| 332 | 15 | `public void keys(String letters) throws Exception` | Letters as the keyboard sends them, pressed, typed and released, to what has the keys (the box's words when it is on show, else the page): what the scene's filters, the input log's among them, see. |
| 349 | 9 | `public boolean record(long ms) throws Exception` | The city on show recorded (its folder the scratch city's), up to so many ms for the input log to open; whether it did. |
| 360 | 14 | `public List<String> loggedKeys() throws Exception` | The recording stopped and its input log closed: the words of every key it kept, pressed or released, in order ("" for a key with none). |
| 375 | 5 | `private InputRecorder recorder() throws Exception` |  |
| 382 | 4 | `public boolean sendAndWait(long ms) throws Exception` | Send pressed, and the answer waited for, up to so many milliseconds; whether it came. |
| 388 | 8 | `public boolean waitAnswer(long ms) throws Exception` | The answer to a send already pressed waited for, up to so many milliseconds; whether it came. |
| 398 | 4 | `public void picture(File file) throws Exception` | The window as it stands, as a PNG (the notes' pictures). |

### the machinery (lines 403-463)

| line | len | member | says |
|---:|---:|---|---|
| 406 | 3 | `private Node page()` | The page on show: the title layer's content while it is over the window, else the middle column (showTitleLayer takes the layer off). |
| 410 | 7 | `private Button find(String words)` |  |
| 419 | 6 | `private static String buttonWords(Button b)` | A button's words: its own, or the first label of its graphic (the main menu's buttons). |
| 426 | 4 | `private static boolean visible(Node n)` |  |
| 431 | 4 | `private static boolean inTextBox(Node n)` |  |
| 436 | 1 | **type** `private interface Act` |  |
| 436 | 1 | `void run() throws Exception` _(in LaunchNoteBench.Act)_ |  |
| 438 | 5 | `private void act(Act a) throws Exception` |  |
| 444 | 4 | `private static void walk(Node n, java.util.function.Consumer<Node> each)` |  |
| 450 | 13 | `private void settle() throws Exception` | Pulses and their layout, as the other benches settle. |

