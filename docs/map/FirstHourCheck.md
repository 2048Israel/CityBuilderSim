# FirstHourCheck.java - 1,409 lines · 71 methods · 17 constants · harnesses

`ham/citybuildersim/FirstHourCheck.java` - generated 2026-12-12 by CodeMap; line numbers are as of that run.

> TOUR1's harness: the first hour's pages in the real window on scratch cities - the founding screen's quick start, the
> opening policies' defaults button, the advice box's next step, and the tutorial: its offer at a founding, its stops
> on the real controls and what it leaves behind (FirstHour is the one source of their words).
> 
> What it has to prove:
>   1. The quick start: a fresh profile's New city opens the founding screen with a spot chosen on the real Earth and
>      the city named for its place, and once the spot's card is measured one press of Found the city founds the city
>      and the opening policies come up; every choice is still there (Random spot, the search, the name field, the
>      presets, the generated world), a name the player typed stays, and the page fits at 1536 x 864 and 1920 x 1080.
>      A window made as every bench makes it opens the page as it was, so no bench waits on a globe measure it did not
>      ask for.
>   2. The defaults button: on a first city (no saved city in any slot nor the autosave of the window's save folder) the
>      opening policies carry one button above the rows, FirstHour.DEFAULTS, the button Enter presses while nothing is
>      staged; one press starts the city exactly as "Start the city" with nothing staged and "Start as it stands" do
>      (every dial, the protected sectors, the decision log). Nothing is hidden. A later city's page is as it was, and
>      the popup fits with the button at both sizes.
>   3. The advice box always names a next step: the model's FirstHour.next() on cities founded as a player founds one
>      (PLAY, then BUILD, DEBT, POLICIES as each is seen or done, then PLAY paused or QUIET running, never none); on a
>      city played month by month, every month the row carries an alert with a page the box names the first such alert
>      and the page the game gives it; and in the real window, at both sizes, month by month, the console's words are
>      never "nothing to suggest", where the advice has no tile they are next()'s words whole inside the console, and a
>      click on them does the step's own action (the clock runs; Build, Borrow and Policy open and the box moves on; an
>      alert's page opens as its card opens it).
>   4. The tutorial is offered when a city is founded in a player's window, once the opening policies close and the city is
>      open (FirstHour.OFFER, its two buttons, the clock standing; Enter takes it, Esc skips it); Skip is one press and
>      the city is the city a twin founded without the offer has (month, money, buildings, the same save); it is asked at
>      every founding; a save loaded through the Load page's own load, or by Continue, is never offered it, nor is a
>      window made as every bench makes it.
>   5. Every stop stands on a real control, on show: at 1536 x 864 and 1920 x 1080, walked by Next on a founded city, the
>      stop's page is the one on show, its control is found by its id, shown and whole inside the window, the ring is round
>      it, the card shows the stop's words whole inside the window and covers no part of the control, and neither Space nor
>      a press or the wheel on the page beneath changes anything; the card is placed again when the window is resized.
>      FirstHour.RAIL's keys are the rail's own, in its order, and the stops are in Jerus's order: build, auto, debt,
>      policies, the rail, play.
>   6. Skipping or finishing leaves the city untouched and the clock as it was: the same month, money, buildings and save,
>      the screen that was on show, the clock running at its speed or paused as it was; the menu's Tutorial opens the tour
>      again in a city and is not there with no city open, and the menu with it fits at both sizes.
>   7. The first hour's labels say it plainly (the relabels): on a city founded as a player founds one and on a played one
>      (a second year, in debt, its wealth past five years of revenue), in the window at both sizes, each relabelled label the
>      city shows is on show and is its constant (the INFLATION tile's first rate, the OUT OF WORK tile's line, the GDP tile's
>      second-year line, the console's debt link, rollover tail and OWED note, the alert chip's four names, the government's
>      wealth bands), and none of the old words is on show anywhere in the window; where a label cannot be caused on the
>      bench it is held through the model or the screen's own builder, and the label says so. The strip, the console and the
>      page still fit.
>   Where cbs.tour.pictures names a folder, section 5 writes a PNG of every stop, section 4 one of the offer, and sections 1 to 3
>   the first five minutes: the founding page as it opens, the opening policies with the defaults button, the advice box at
>   the founding month and on the played city.
> 
> WHY THIS EXISTS. A release-plan session went through Jerus's 0.9.312 screenshots of a new player's first five minutes
> and found a name and a globe pick before Found would light, and a wall of promises before the city appeared. TOUR1
> (Jerus, 2026-12-11, "Yes, send it") widened the tour into the first hour; each of its changes is held here in the
> window a player has, never in a model alone.

**Uses:** [FirstHour](FirstHour.md) (197), [FirstHourBench](FirstHourBench.md) (150), [Game](Game.md) (76), [Alerts](Alerts.md) (33), [Founding](Founding.md) (25), [GovernmentView](GovernmentView.md) (17), [CityNeeds](CityNeeds.md) (11), [Borrowing](Borrowing.md) (7), [Rollover](Rollover.md) (7), [SaveFileCheck](SaveFileCheck.md) (6), [GameFiles](GameFiles.md) (3), [Inbox](Inbox.md) (3), [FoundingName](FoundingName.md) (2), [DecisionLog](DecisionLog.md) (2), [Sector](Sector.md) (2), [GamePrefs](GamePrefs.md) (2), [Auction](Auction.md) (1), [DebtQuote](DebtQuote.md) (1), [Palette](Palette.md) (1), [PriceIndex](PriceIndex.md) (1), [InboxCheck](InboxCheck.md) (1)

## Sections

| line | section |
|---:|---|
| 117 | · 1 |
| 221 | · 2 |
| 343 | · 3 |
| 565 | · 3 (c): the real window |
| 720 | · 4 |
| 848 | · 5 |
| 1050 | · 6 |
| 1156 | · 7 |
| 1337 | · what a city promises, and the saves |
| 1380 | · the fixtures |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 76 | `FirstHourCheck.out` | `System.out` |  |
| 79 | `FirstHourCheck.WINDOWS` | `{ { 1536, 864 }, { 1920, 1080 } }` | The two windows every page must fit (FinancesPanelCheck's). |
| 82 | `FirstHourCheck.WAIT_MS` | `120_000` | The longest a wait for the Earth's data, a spot or a card is given (ms): a bound, never a pause, since each wait ends the moment its condition holds. |
| 85 | `FirstHourCheck.BENCH_QUIET_MS` | `3_000` | How long a bench's founding page is left to show it opens as it was (ms): long enough for the quick start's worker to have answered, were it to run. |
| 88 | `FirstHourCheck.ROWS` | `List.of("Seniors", "The out of work", "The hungry", "Sectors")` | The rows of the opening policies' page by whom, in the order drawn (OpeningPoliciesCheck's). |
| 346 | `FirstHourCheck.NO_ALERT` | `new Alerts.View(List.of(), List.of())` | The row with nothing on it: an input of next(), for the steps that stand where no alert does. |
| 349 | `FirstHourCheck.ROW_MONTHS` | `400` | The most months section 3's played city is given for its row to carry SEVERAL_KINDS kinds (the 80's default city, automatic building on, carries fifteen in four hundred). |
| 352 | `FirstHourCheck.SEVERAL_KINDS` | `8` | How many distinct kinds the played city's row must have carried before it is let go: several, so the box names more than one page. |
| 355 | `FirstHourCheck.ROW_LEAST` | `200` | ...and the least months it is played, so the row's kinds change under the box and the player has dismissed the box's warning at least once (every hundred months). |
| 358 | `FirstHourCheck.NEXT_WIDTH` | `FirstHourBench.nextWidth()` | The next step's width the console draws it at (BottomConsole.NEXT_WIDTH), for what the log prints. |
| 361 | `FirstHourCheck.BENCH_MONTHS` | `24` | The months of the real window stepped by hand, a city each. |
| 364 | `FirstHourCheck.PLAYED_MONTHS` | `120` | The months the bench's played city has run before its window opens (it is auto-built: its row carries warnings). |
| 723 | `FirstHourCheck.PICTURES` | `System.getProperty("cbs.tour.pictures")` | Where the pictures go: the folder cbs.tour.pictures names (none: no pictures are written). |
| 851 | `FirstHourCheck.BENEATH` | `List.of(FirstHour.PLAY_CONTROL, FirstHour.railControl("land"), FirstHour.rail...` | The central points of the controls pressed beneath the layer, one of which is out of the card and the ring at every stop. |
| 1159 | `FirstHourCheck.OLD_PHRASES` | `List.of("nobody spare", "none spare", "same structure", "the book:", "no city...` | The phrases TOUR1 took off the screen, found in any label on show (lower-cased). |
| 1162 | `FirstHourCheck.OLD_WORDS` | `List.of("slack", "hoarding", "thin")` | ...the single words, found whole in a label on show (a page's prose may say "nothing" and "something"). |
| 1165 | `FirstHourCheck.OLD_LONE` | `List.of("trust", "capital", "busts", "owed")` | ...and the alert chip's four lone names, found as a whole name in a label of the chip's list. |

## Fields (state)

| line | field | says |
|---:|---|---|
| 74 | `static int fails` |  |
| 569 | `int months, tiles, links, fewestLast` |  |
| 570 | `double widest, tallest` |  |
| 571 | `final Map<FirstHour.Step, Integer> steps` |  |
| 572 | `final List<String> said` |  |
| 1382 | `static int used` |  |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 72 | 1338 | **type** `public class FirstHourCheck` | TOUR1's harness: the first hour's pages in the real window on scratch cities - the founding screen's quick start, the opening policies' defaults button, the advice box's next step, and the tutorial: its offer at a fou... |
| 90 | 1 | `private FirstHourCheck()` |  |
| 92 | 24 | `public static void main(String[] args) throws Exception` |  |

### 1 (lines 117-220)

| line | len | member | says |
|---:|---:|---|---|
| 119 | 41 | `static void quickStart() throws Exception` |  |
| 162 | 11 | `static void choicesStay(String at, FirstHourBench b) throws Exception` | Every choice the page had before is still on it, on the quick start's page. |
| 175 | 31 | `static void choicesWork() throws Exception` | What the choices do on the quick start's page: Random spot names the city, a typed name stays, the generated world founds as it did. |
| 208 | 12 | `static void asBenchesOpenIt() throws Exception` | A window made as every bench makes it opens the founding page as it was: no spot, no name, nothing measured. |

### 2 (lines 221-342)

| line | len | member | says |
|---:|---:|---|---|
| 223 | 37 | `static void defaultsButton() throws Exception` |  |
| 262 | 10 | `static void twins(Game byButton, Founding f, Game plain) throws Exception` | The button's city against the twins: "Start the city" with nothing staged, "Start as it stands", and the city as founded. |
| 273 | 10 | `static Game startedBy(String button, Founding f) throws Exception` |  |
| 285 | 26 | `static void enterAndStaged(Founding f) throws Exception` | Enter on a first city: the defaults while nothing is staged, the staged set once something is. |
| 313 | 29 | `static void laterCity(Founding f, List<String> firstWords) throws Exception` | A city that is not the first: the same page, without the button. |

### 3 (lines 343-564)

| line | len | member | says |
|---:|---:|---|---|
| 366 | 6 | `static void nextStep() throws Exception` |  |
| 374 | 5 | `static Game founded(String label, int months) throws Exception` | A city founded as a player founds one (the defaults, nothing staged), then so many months on its own: unbuilt, unborrowed, no decision, the automatic building off. |
| 381 | 7 | `static boolean borrowed(Game g) throws Exception` | A real borrowing through the model's own issue path (Borrowing.issue, as the Borrow page's button books it): whether the paper was issued. |
| 390 | 5 | `static FirstHour.Next next(Game g, Alerts.View row, boolean running, FirstHour.Step...seen)` | What next() names for a city, its row, the clock and the steps seen. |
| 396 | 3 | `static boolean names(FirstHour.Next n, FirstHour.Step step, String words)` |  |
| 401 | 75 | `static void theSequence() throws Exception` | (a) The first hour's sequence, in the model, without the toolkit. |
| 478 | 61 | `static void everyWarningNamesItsPage() throws Exception` | (b) A city played month by month: every month the row has an alert with a page, the box names the first such alert's own page. |
| 540 | 4 | `static Alerts.Alert firstWithAPage(Alerts.View row)` |  |
| 546 | 18 | `static void checkMonth(Game g, Alerts.View row, Alerts.Alert first, List<String> wrong)` | One month of (b): next() against the row, with the clock either way and nothing or everything seen. |

### 3 (c): the real window (lines 565-719)

| line | len | member | says |
|---:|---:|---|---|
| 568 | 6 | **type** `static final class Tally` | What a run of months on the bench read of the advice box. |
| 575 | 11 | `static void onTheBench() throws Exception` |  |
| 591 | 58 | `static void foundedOnTheBench(String at, double[] size) throws Exception` | A city founded in the window as a player founds it: PLAY at the founding month, then each step by its click (the clock run at its slowest, so no month lands on the way), then 24 months by hand. |
| 651 | 28 | `static void playedOnTheBench(String at, double[] size, Game played) throws Exception` | A city played before the window opened, with a row of warnings: 24 months by hand, then a click on a warning. |
| 681 | 23 | `static void adviceNow(FirstHourBench b, Tally t, String when) throws Exception` | One month of the console, as the player reads it. |
| 705 | 10 | `static void report(String what, Tally t)` |  |
| 716 | 3 | `static String first(List<String> list)` |  |

### 4 (lines 720-847)

| line | len | member | says |
|---:|---:|---|---|
| 726 | 1 | **type** `record Books(int month, double cash, String buildings)` | A city's month, money and buildings, for "the same city" between two moments. |
| 728 | 1 | `static Books books(Game g)` |  |
| 731 | 4 | `static void foundAndStart(FirstHourBench b, Founding f) throws Exception` | A city founded in this window as a player founds it: the founding's last step, then the opening policies' defaults button (a first city's one click). |
| 737 | 4 | `static void picture(FirstHourBench b, String name, double[] size) throws Exception` | A picture of the window as it stands, where cbs.tour.pictures says: its name says what it is and at what size. |
| 742 | 45 | `static void offered() throws Exception` |  |
| 789 | 9 | `static void againAtEveryFounding(Founding f, FirstHourBench b) throws Exception` | A second city founded in the same player's window is offered it again: asked at every founding. |
| 800 | 19 | `static void keysOfTheOffer(Founding f) throws Exception` | Enter takes the offer, Esc skips it. |
| 820 | 4 | `static boolean offerEnter(FirstHourBench b, Game g) throws Exception` |  |
| 826 | 21 | `static void savesAreNotOffered(Founding f) throws Exception` | A save loaded (the Load page's own load, and Continue) is never offered the tutorial. |

### 5 (lines 848-1049)

| line | len | member | says |
|---:|---:|---|---|
| 854 | 3 | `static boolean inside(double[] box, double[] win, double margin)` |  |
| 858 | 6 | `static boolean overlap(double[] a, double[] b)` |  |
| 866 | 4 | `static boolean holds(double[] outer, double[] inner, double pad)` | Whether the outer box holds the inner one with at least this much to spare on every side. |
| 871 | 25 | `static void stops() throws Exception` |  |
| 898 | 30 | `static void missingControl() throws Exception` | A control the window cannot show: the card stands in the middle with the stop's words, and Next goes on, so a player is never stuck. |
| 930 | 27 | `static void walkTheStops(double[] size) throws Exception` | Every stop of the tour, by Next, on a city founded in a window of this size. |
| 959 | 20 | `static FirstHourBench.Stand stopStands(String at, FirstHourBench b, int i, int n, FirstHour.Stop s, String page) throws Exception` | What the stop on show stands on, as the window draws it. |
| 981 | 25 | `static void nothingBeneath(String who, FirstHourBench b, Game g, FirstHourBench.Stand st, String page) throws Exception` | Space, a press on a control of the page beneath and the wheel over it, with the stop on show: nothing changes. |
| 1007 | 4 | `private static boolean inCard(FirstHourBench.Stand st, double[] point)` |  |
| 1013 | 36 | `static void resizedWalk() throws Exception` | A press on the highlighted control moves on as Next does, and the control is not pressed; and a resize puts the card again, wherever the window goes. |

### 6 (lines 1050-1155)

| line | len | member | says |
|---:|---:|---|---|
| 1052 | 7 | `static void leavesNothing() throws Exception` |  |
| 1061 | 28 | `static void leaves(boolean finish) throws Exception` | The tour over a city founded and paused: finished at the last stop, or skipped at a middle one. |
| 1091 | 15 | `static void startedOverAPage() throws Exception` | The tour begun over a page: skipped, it puts that page back. |
| 1108 | 22 | `static void theClock() throws Exception` | The clock as it was: running at a speed other than 1x runs again at it, paused stays paused. |
| 1132 | 23 | `static void theMenu() throws Exception` | The main menu's Tutorial: there in a city, not with none open, fits at both sizes, and opens the tour. |

### 7 (lines 1156-1336)

| line | len | member | says |
|---:|---:|---|---|
| 1168 | 12 | `static List<String> oldWordsIn(List<String> labels)` | The old words found in these labels on show, each as it was found: none where TOUR1 took them all off. |
| 1182 | 8 | `static List<String> workLine(Game g)` | What the OUT OF WORK tile's line says for this city, in the wide form and the narrow: none where the line is something else (the count of people, jobs going unfilled). |
| 1192 | 4 | `static boolean showsAny(List<String> words, List<String> options)` | Whether any label on show is one of these (the longest wording that fits is drawn, so any one is the label). |
| 1198 | 31 | `static void labelsByBuilders() throws Exception` | The labels as the model and the screens' own builders have them: held through the constants, with no window (where the bench cannot cause the label, the window's checks below leave it to these). |
| 1230 | 9 | `static void labels() throws Exception` |  |
| 1241 | 10 | `static void labelsFit(String at, FirstHourBench b) throws Exception` | The checks every state's window has: the old words nowhere on show, and the strip, the console and the page whole. |
| 1253 | 34 | `static void labelsFounded(String at, double[] size) throws Exception` | A city founded as a player founds one: the strip's first-rate figure, the line under OUT OF WORK, and the console's debt link, OWED and rollover. |
| 1293 | 37 | `static void labelsSecondYear(String at, double[] size) throws Exception` | A city in its second year and in debt (twelve months of output, not twenty-four), drawn first as it is - the GDP tile's second-year line, the console's debt link counting the paper - and then with its wealth past five... |
| 1332 | 4 | `static void sameSave(String label, com.google.gson.JsonElement before, Game after) throws Exception` | Two cities' saves, as the first one was before: the saved state, every key of the save but when it was written. |

### what a city promises, and the saves (lines 1337-1379)

| line | len | member | says |
|---:|---:|---|---|
| 1340 | 5 | `static List<Double> dials(Game g)` | Every dial the popup reads, in its order. |
| 1347 | 3 | `static List<String> protectedSectors(Game g)` | The sectors protected, by key. |
| 1352 | 3 | `static List<String> decisions(Game g)` | The decision log, a line an entry. |
| 1356 | 1 | `static String what(Game g)` |  |
| 1358 | 3 | `static boolean promisesNothing(Game g)` |  |
| 1363 | 4 | `static void sameBooks(String label, Game one, Game two)` | Two cities' tax policy (every dial the popup reads), protected sectors and decision log, the same. |
| 1369 | 5 | `static void sameCity(String label, Game one, Game two) throws Exception` | Two cities' saves, every key of the save but when it was written (OpeningPoliciesCheck's rule). |
| 1375 | 4 | `static String firstOff(List<String> a, List<String> b)` |  |

### the fixtures (lines 1380-1409)

| line | len | member | says |
|---:|---:|---|---|
| 1385 | 3 | `static Game game(String label)` | A city on its own scratch folder: never one of the real saves. |
| 1390 | 6 | `static FirstHourBench bench(Game g, boolean launched, double[] size) throws Exception` | The real window on a city, launched as a player's or as every bench makes it, at a size. |
| 1397 | 5 | `static<T> T quietly(java.util.concurrent.Callable<T> c) throws Exception` |  |
| 1403 | 1 | `static void check(String label, boolean ok)` |  |
| 1405 | 4 | `static void check(String label, boolean ok, String detail)` |  |

