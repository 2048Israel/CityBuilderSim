# LaunchNoteBench.java - 408 lines · 50 methods · 1 constants · interface

`ham/citybuildersim/ui/LaunchNoteBench.java` - generated 2026-12-12 by CodeMap; line numbers are as of that run.

> The real window at its first screen, for LaunchNoteCheck (LN1): made as a player's launch makes it, or as
> every other bench makes it, on a scratch city; the launch note, the main menu and Send feedback's box
> read and pressed, and pictured for the notes.

**Uses:** [FollowBench](FollowBench.md) (7), [UserInterface](UserInterface.md) (6), [InputLog](InputLog.md) (5), [FirstHour](FirstHour.md) (2), [InputRecorder](InputRecorder.md) (2), [Game](Game.md) (1), [LaunchNoteScreen](LaunchNoteScreen.md) (1), [FeedbackScreen](FeedbackScreen.md) (1), [Founding](Founding.md) (1), [PagePictures](PagePictures.md) (1)

**Used by (1):** [LaunchNoteCheck](LaunchNoteCheck.md)

## Sections

| line | section |
|---:|---|
| 92 | · the names the harness asserts against |
| 98 | · the window's first screen, and a city |
| 124 | · readings |
| 214 | · presses |
| 348 | · the machinery |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 34 | `LaunchNoteBench.ARRIVE_MS` | `150` | How long a press is left before the window is read (ms). |

## Fields (state)

| line | field | says |
|---:|---|---|
| 36 | `private UserInterface ui` |  |
| 37 | `private Stage stage` |  |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 31 | 378 | **type** `public final class LaunchNoteBench` | The real window at its first screen, for LaunchNoteCheck (LN1): made as a player's launch makes it, or as every other bench makes it, on a scratch city; the launch note, the main menu and Send feedback's box read and ... |
| 40 | 17 | `public LaunchNoteBench(Game g, boolean launched, double width, double height) throws Exception` | The window at this size: launched, as JavaFX makes a player's; otherwise as every bench makes its own. |
| 59 | 3 | `public void size(double width, double height) throws Exception` | The window at another size, as a player drags it, and still (SCW1, MFT1). |
| 64 | 3 | `public double menuGap() throws Exception` | The gap between the main menu column's rows, as it is placed now (the column is Quit's parent), or NaN with no Quit (SCW1, MFT1). |
| 69 | 1 | `public static double menuGapWide()` | The mockups' gap, from which a short window closes it (UserInterface.MENU_GAP). |
| 72 | 3 | `public static String startJavaFx()` | Why JavaFX cannot start here, or null when it is up. |
| 77 | 14 | `public void close() throws Exception` | The window put away, its timers stopped and its screens let go (OpeningBench.close's reasons). |

### the names the harness asserts against (lines 92-97)

| line | len | member | says |
|---:|---:|---|---|
| 94 | 1 | `public static String noteScreen()` |  |
| 95 | 1 | `public static String feedbackScreen()` |  |
| 96 | 1 | `public static List<String> gameMenus()` |  |

### the window's first screen, and a city (lines 98-123)

| line | len | member | says |
|---:|---:|---|---|
| 101 | 1 | `public void opening(boolean noteOn) throws Exception` | The first screen drawn again as start() draws it, with the switch given (UserInterface.opening). |
| 108 | 12 | `public boolean openCity(Founding choices) throws Exception` | A city founded with these choices and opened as it stands, its promises skipped (OpeningBench.found's way in), and the tutorial's offer, which a player's window raises on the founded city (TOUR1), skipped as a player ... |
| 122 | 1 | `public void menu() throws Exception` | The main menu, as Esc opens it. |

### readings (lines 124-213)

| line | len | member | says |
|---:|---:|---|---|
| 126 | 1 | `private<T> T read(Callable<T> c) throws Exception` |  |
| 129 | 1 | `public String screen() throws Exception` | The screen on show (UserInterface.currentScreen). |
| 132 | 1 | `public boolean cityOpen() throws Exception` | Whether a city is open in the window. |
| 135 | 10 | `public List<String> words() throws Exception` | Every word on show, in the order drawn: the title layer's while it is up, else the middle column's. |
| 147 | 1 | `public boolean hasButton(String words) throws Exception` | Whether a button with these words is on show. |
| 150 | 1 | `public boolean isDefault(String words) throws Exception` | Whether the button with these words is the one Enter presses. |
| 153 | 1 | `public boolean enabled(String words) throws Exception` | Whether the button with these words can be pressed. |
| 156 | 1 | `public boolean overBackdrop() throws Exception` | Whether the page on show is drawn over the title's backdrop (no city open) rather than in the middle column. |
| 159 | 1 | `public String typed() throws Exception` | What the box's text and contact hold, and what its status says (null when it says nothing). |
| 160 | 1 | `public String contactTyped() throws Exception` |  |
| 161 | 3 | `public String status() throws Exception` |  |
| 164 | 1 | `public boolean sending() throws Exception` |  |
| 170 | 33 | `public List<String> faults() throws Exception` | What is wrong with the page in the window it has: words past the window's side or foot, words cut short, words over words (OpeningBench.faults' rules, for the whole page on show). |
| 205 | 5 | `public boolean fxFree(long ms) throws Exception` | Whether the screen's thread is free: a task put on it now runs within so many milliseconds. |
| 212 | 1 | `public static String fxThread() throws Exception` | The name of the screen's thread. |

### presses (lines 214-347)

| line | len | member | says |
|---:|---:|---|---|
| 217 | 7 | `public void press(String words) throws Exception` | The button with these words pressed. |
| 226 | 6 | `public void pressLater(String words)` | The button with these words pressed on the screen's thread, not waited for: the press goes on while the caller reads. |
| 238 | 20 | `public List<String> over(String words) throws Exception` | What the button with these words stands over: every other button whose face it overlaps, and every word outside it that it covers, and whether it is inside the window. |
| 259 | 4 | `private static boolean isIn(Node n, Node in)` |  |
| 265 | 1 | `public void type(String words) throws Exception` | Words typed into the box, as a paste puts them: through its limit. |
| 266 | 1 | `public void typeContact(String words) throws Exception` |  |
| 269 | 3 | `public boolean editable() throws Exception` | Whether the box's words and contact can be changed now. |
| 277 | 15 | `public void keys(String letters) throws Exception` | Letters as the keyboard sends them, pressed, typed and released, to what has the keys (the box's words when it is on show, else the page): what the scene's filters, the input log's among them, see. |
| 294 | 9 | `public boolean record(long ms) throws Exception` | The city on show recorded (its folder the scratch city's), up to so many ms for the input log to open; whether it did. |
| 305 | 14 | `public List<String> loggedKeys() throws Exception` | The recording stopped and its input log closed: the words of every key it kept, pressed or released, in order ("" for a key with none). |
| 320 | 5 | `private InputRecorder recorder() throws Exception` |  |
| 327 | 4 | `public boolean sendAndWait(long ms) throws Exception` | Send pressed, and the answer waited for, up to so many milliseconds; whether it came. |
| 333 | 8 | `public boolean waitAnswer(long ms) throws Exception` | The answer to a send already pressed waited for, up to so many milliseconds; whether it came. |
| 343 | 4 | `public void picture(File file) throws Exception` | The window as it stands, as a PNG (the notes' pictures). |

### the machinery (lines 348-408)

| line | len | member | says |
|---:|---:|---|---|
| 351 | 3 | `private Node page()` | The page on show: the title layer's content while it is over the window, else the middle column (showTitleLayer takes the layer off). |
| 355 | 7 | `private Button find(String words)` |  |
| 364 | 6 | `private static String buttonWords(Button b)` | A button's words: its own, or the first label of its graphic (the main menu's buttons). |
| 371 | 4 | `private static boolean visible(Node n)` |  |
| 376 | 4 | `private static boolean inTextBox(Node n)` |  |
| 381 | 1 | **type** `private interface Act` |  |
| 381 | 1 | `void run() throws Exception` _(in LaunchNoteBench.Act)_ |  |
| 383 | 5 | `private void act(Act a) throws Exception` |  |
| 389 | 4 | `private static void walk(Node n, java.util.function.Consumer<Node> each)` |  |
| 395 | 13 | `private void settle() throws Exception` | Pulses and their layout, as the other benches settle. |

