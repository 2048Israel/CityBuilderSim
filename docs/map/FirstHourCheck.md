# FirstHourCheck.java - 1,711 lines · 78 methods · 21 constants · harnesses

`ham/citybuildersim/FirstHourCheck.java` - generated 2026-12-13 by CodeMap; line numbers are as of that run.

> TOUR1's harness: the first hour's pages in the real window on scratch cities - the founding screen's quick start, the
> opening policies' defaults button, the advice box's next step, and the tutorial: its offer at a founding, its eight
> cards on the real controls and what it leaves behind (FirstHour is the one source of their words).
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
>      open (FirstHour.OFFER_TITLE and OFFER, its two buttons, the clock standing; Enter takes it, Esc skips it); Skip is one
>      press and the city is the city a twin founded without the offer has (month, money, buildings, the same save); it is
>      asked at every founding; a save loaded through the Load page's own load, or by Continue, is never offered it, nor is a
>      window made as every bench makes it.
>   5. Eight cards (TOUR2, Jerus's picture of 2026-12-13), each on its own control where it has one: build, investors,
>      automatic building, borrow, rules, warnings, the rest of the rail, go, each a title and at most two short sentences.
>      The build card's chips are every building the city builds; the borrow card's ladder is every letter the game gives,
>      the city's own marked; the rail card is the rail's own entries in its order less Build and Policy, Finances among
>      them; the warnings are the city's own first three, or examples said to be; the last card's words are FirstGoal's goal,
>      live. At 1536 x 864 and 1920 x 1080, walked on a founded city, each card's page is the one on show, its control is
>      found by its id, shown and whole, the ring is round it and the card covers none of it (a card with no control, or one
>      the window cannot show, stands in the middle with no ring; the last card's goal off show, it points at the clock's
>      play), its title, words, chips, dots and buttons are drawn whole inside the window, and neither Space nor a press or
>      the wheel on the page beneath changes anything; the card is placed again when the window is resized. Automatic
>      building's card carries the real switch, off by default: Turn it on (and Enter) turns it on through AutoBuilder.setOn
>      with its decision, I'll build it myself (and Right) leaves it off, the switch turns it either way, a city with it on
>      already is told so, and nothing else of the city changes.
>   6. Skipping leaves the city untouched and the clock as it was: the same month, money, buildings and save, the screen
>      that was on show, the clock running at its speed or paused as it was; the last card's button (Start the city at the
>      founding, Run the city later) starts the clock at the speed it had, the city otherwise untouched; the menu's Tutorial
>      opens the tour again in a city and is not there with no city open, and the menu with it fits at both sizes.
>   7. The first hour's labels say it plainly (the relabels): on a city founded as a player founds one and on a played one
>      (a second year, in debt, its wealth past five years of revenue), in the window at both sizes, each relabelled label the
>      city shows is on show and is its constant (the INFLATION tile's first rate, the OUT OF WORK tile's line, the GDP tile's
>      second-year line, the console's debt link, rollover tail and OWED note, the alert chip's four names, the government's
>      wealth bands), and none of the old words is on show anywhere in the window; where a label cannot be caused on the
>      bench it is held through the model or the screen's own builder, and the label says so. The strip, the console and the
>      page still fit.
>   Where cbs.tour.pictures names a folder, section 5 writes a PNG of every card, section 4 one of the offer, and sections 1 to 3
>   the first five minutes: the founding page as it opens, the opening policies with the defaults button, the advice box at
>   the founding month and on the played city.
> 
> WHY THIS EXISTS. A release-plan session went through Jerus's 0.9.312 screenshots of a new player's first five minutes
> and found a name and a globe pick before Found would light, and a wall of promises before the city appeared. TOUR1
> (Jerus, 2026-12-11, "Yes, send it") widened the tour into the first hour; each of its changes is held here in the
> window a player has, never in a model alone. TOUR2 (Jerus, 2026-12-13, his picture) cut the tour's 18 stops to eight
> ... (1 more lines in the source)

**Uses:** [FirstHour](FirstHour.md) (320), [FirstHourBench](FirstHourBench.md) (169), [Game](Game.md) (87), [Alerts](Alerts.md) (35), [Founding](Founding.md) (32), [GovernmentView](GovernmentView.md) (17), [BuildingType](BuildingType.md) (12), [CityNeeds](CityNeeds.md) (11), [Borrowing](Borrowing.md) (7), [Rollover](Rollover.md) (7), [SaveFileCheck](SaveFileCheck.md) (6), [GameFiles](GameFiles.md) (3), [DecisionLog](DecisionLog.md) (3), [Inbox](Inbox.md) (3), [FoundingName](FoundingName.md) (2), [Sector](Sector.md) (2), [BuildAdvice](BuildAdvice.md) (2), [FirstGoal](FirstGoal.md) (2), [CityCalendar](CityCalendar.md) (2), [GamePrefs](GamePrefs.md) (2), [Auction](Auction.md) (1), [DebtQuote](DebtQuote.md) (1), [Palette](Palette.md) (1), [PriceIndex](PriceIndex.md) (1), [InboxCheck](InboxCheck.md) (1)

## Sections

| line | section |
|---:|---|
| 126 | · 1 |
| 230 | · 2 |
| 352 | · 3 |
| 576 | · 3 (c): the real window |
| 731 | · 4 |
| 861 | · 5 |
| 1311 | · 6 |
| 1458 | · 7 |
| 1639 | · what a city promises, and the saves |
| 1682 | · the fixtures |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 85 | `FirstHourCheck.out` | `System.out` |  |
| 88 | `FirstHourCheck.WINDOWS` | `{ { 1536, 864 }, { 1920, 1080 } }` | The two windows every page must fit (FinancesPanelCheck's). |
| 91 | `FirstHourCheck.WAIT_MS` | `120_000` | The longest a wait for the Earth's data, a spot or a card is given (ms): a bound, never a pause, since each wait ends the moment its condition holds. |
| 94 | `FirstHourCheck.BENCH_QUIET_MS` | `3_000` | How long a bench's founding page is left to show it opens as it was (ms): long enough for the quick start's worker to have answered, were it to run. |
| 97 | `FirstHourCheck.ROWS` | `List.of("Seniors", "The out of work", "The hungry", "Sectors")` | The rows of the opening policies' page by whom, in the order drawn (OpeningPoliciesCheck's). |
| 355 | `FirstHourCheck.NO_ALERT` | `new Alerts.View(List.of(), List.of())` | The row with nothing on it: an input of next(), for the steps that stand where no alert does. |
| 358 | `FirstHourCheck.ROW_MONTHS` | `400` | The most months section 3's played city is given for its row to carry SEVERAL_KINDS kinds (the 80's default city, automatic building on, carries fifteen in four hundred). |
| 361 | `FirstHourCheck.SEVERAL_KINDS` | `8` | How many distinct kinds the played city's row must have carried before it is let go: several, so the box names more than one page. |
| 364 | `FirstHourCheck.ROW_LEAST` | `200` | ...and the least months it is played, so the row's kinds change under the box and the player has dismissed the box's warning at least once (every hundred months). |
| 367 | `FirstHourCheck.NEXT_WIDTH` | `FirstHourBench.nextWidth()` | The next step's width the console draws it at (BottomConsole.NEXT_WIDTH), for what the log prints. |
| 370 | `FirstHourCheck.BENCH_MONTHS` | `24` | The months of the real window stepped by hand, a city each. |
| 373 | `FirstHourCheck.PLAYED_MONTHS` | `120` | The months the bench's played city has run before its window opens (it is auto-built: its row carries warnings). |
| 734 | `FirstHourCheck.PICTURES` | `System.getProperty("cbs.tour.pictures")` | Where the pictures go: the folder cbs.tour.pictures names (none: no pictures are written). |
| 864 | `FirstHourCheck.BENEATH` | `List.of(FirstHour.PLAY_CONTROL, FirstHour.GOAL_CONTROL, FirstHour.railControl...` | The central points of the controls pressed beneath the layer, one of which is out of the card and the ring at every card. |
| 868 | `FirstHourCheck.ORDER` | `List.of(FirstHour.BUILD_CARD, FirstHour.INVESTORS_CARD, FirstHour.AUTO_CARD, ...` | The cards in Jerus's order (his picture, 2026-12-13): build, investors, automatic building, borrow, rules, warnings, the rest of the rail, go. |
| 872 | `FirstHourCheck.BONE_TYPES` | `Map.of("power", EnumSet.of(BuildingType.ELECTRICITY), "water", EnumSet.of(Bui...` | The building types each of the build card's chips names: together they must be every type the city builds itself (BuildAdvice's city categories). |
| 877 | `FirstHourCheck.MOST_MONTHS_TO_AN_ALERT` | `48` | The most months the window plays a founded city for its alert row to carry an alert (the warnings card on the row). |
| 880 | `FirstHourCheck.MOST_SENTENCES` | `2, MOST_WORDS = 25` | The most a card's words may run to (Jerus: one or two sentences, short). |
| 1461 | `FirstHourCheck.OLD_PHRASES` | `List.of("nobody spare", "none spare", "same structure", "the book:", "no city...` | The phrases TOUR1 took off the screen, found in any label on show (lower-cased). |
| 1464 | `FirstHourCheck.OLD_WORDS` | `List.of("slack", "hoarding", "thin")` | ...the single words, found whole in a label on show (a page's prose may say "nothing" and "something"). |
| 1467 | `FirstHourCheck.OLD_LONE` | `List.of("trust", "capital", "busts", "owed")` | ...and the alert chip's four lone names, found as a whole name in a label of the chip's list. |

## Fields (state)

| line | field | says |
|---:|---|---|
| 83 | `static int fails` |  |
| 580 | `int months, tiles, links, fewestLast` |  |
| 581 | `double widest, tallest` |  |
| 582 | `final Map<FirstHour.Step, Integer> steps` |  |
| 583 | `final List<String> said` |  |
| 1684 | `static int used` |  |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 81 | 1631 | **type** `public class FirstHourCheck` | TOUR1's harness: the first hour's pages in the real window on scratch cities - the founding screen's quick start, the opening policies' defaults button, the advice box's next step, and the tutorial: its offer at a fou... |
| 99 | 1 | `private FirstHourCheck()` |  |
| 101 | 24 | `public static void main(String[] args) throws Exception` |  |

### 1 (lines 126-229)

| line | len | member | says |
|---:|---:|---|---|
| 128 | 41 | `static void quickStart() throws Exception` |  |
| 171 | 11 | `static void choicesStay(String at, FirstHourBench b) throws Exception` | Every choice the page had before is still on it, on the quick start's page. |
| 184 | 31 | `static void choicesWork() throws Exception` | What the choices do on the quick start's page: Random spot names the city, a typed name stays, the generated world founds as it did. |
| 217 | 12 | `static void asBenchesOpenIt() throws Exception` | A window made as every bench makes it opens the founding page as it was: no spot, no name, nothing measured. |

### 2 (lines 230-351)

| line | len | member | says |
|---:|---:|---|---|
| 232 | 37 | `static void defaultsButton() throws Exception` |  |
| 271 | 10 | `static void twins(Game byButton, Founding f, Game plain) throws Exception` | The button's city against the twins: "Start the city" with nothing staged, "Start as it stands", and the city as founded. |
| 282 | 10 | `static Game startedBy(String button, Founding f) throws Exception` |  |
| 294 | 26 | `static void enterAndStaged(Founding f) throws Exception` | Enter on a first city: the defaults while nothing is staged, the staged set once something is. |
| 322 | 29 | `static void laterCity(Founding f, List<String> firstWords) throws Exception` | A city that is not the first: the same page, without the button. |

### 3 (lines 352-575)

| line | len | member | says |
|---:|---:|---|---|
| 375 | 6 | `static void nextStep() throws Exception` |  |
| 383 | 5 | `static Game founded(String label, int months) throws Exception` | A city founded as a player founds one (the defaults, nothing staged), then so many months on its own: unbuilt, unborrowed, no decision, the automatic building off. |
| 390 | 7 | `static boolean borrowed(Game g) throws Exception` | A real borrowing through the model's own issue path (Borrowing.issue, as the Borrow page's button books it): whether the paper was issued. |
| 399 | 5 | `static FirstHour.Next next(Game g, Alerts.View row, boolean running, FirstHour.Step...seen)` | What next() names for a city, its row, the clock and the steps seen. |
| 405 | 3 | `static boolean names(FirstHour.Next n, FirstHour.Step step, String words)` |  |
| 410 | 77 | `static void theSequence() throws Exception` | (a) The first hour's sequence, in the model, without the toolkit. |
| 489 | 61 | `static void everyWarningNamesItsPage() throws Exception` | (b) A city played month by month: every month the row has an alert with a page, the box names the first such alert's own page. |
| 551 | 4 | `static Alerts.Alert firstWithAPage(Alerts.View row)` |  |
| 557 | 18 | `static void checkMonth(Game g, Alerts.View row, Alerts.Alert first, List<String> wrong)` | One month of (b): next() against the row, with the clock either way and nothing or everything seen. |

### 3 (c): the real window (lines 576-730)

| line | len | member | says |
|---:|---:|---|---|
| 579 | 6 | **type** `static final class Tally` | What a run of months on the bench read of the advice box. |
| 586 | 11 | `static void onTheBench() throws Exception` |  |
| 602 | 58 | `static void foundedOnTheBench(String at, double[] size) throws Exception` | A city founded in the window as a player founds it: PLAY at the founding month, then each step by its click (the clock run at its slowest, so no month lands on the way), then 24 months by hand. |
| 662 | 28 | `static void playedOnTheBench(String at, double[] size, Game played) throws Exception` | A city played before the window opened, with a row of warnings: 24 months by hand, then a click on a warning. |
| 692 | 23 | `static void adviceNow(FirstHourBench b, Tally t, String when) throws Exception` | One month of the console, as the player reads it. |
| 716 | 10 | `static void report(String what, Tally t)` |  |
| 727 | 3 | `static String first(List<String> list)` |  |

### 4 (lines 731-860)

| line | len | member | says |
|---:|---:|---|---|
| 737 | 1 | **type** `record Books(int month, double cash, String buildings)` | A city's month, money and buildings, for "the same city" between two moments. |
| 739 | 1 | `static Books books(Game g)` |  |
| 742 | 4 | `static void foundAndStart(FirstHourBench b, Founding f) throws Exception` | A city founded in this window as a player founds it: the founding's last step, then the opening policies' defaults button (a first city's one click). |
| 748 | 4 | `static void picture(FirstHourBench b, String name, double[] size) throws Exception` | A picture of the window as it stands, where cbs.tour.pictures says: its name says what it is and at what size. |
| 753 | 46 | `static void offered() throws Exception` |  |
| 801 | 9 | `static void againAtEveryFounding(Founding f, FirstHourBench b) throws Exception` | A second city founded in the same player's window is offered it again: asked at every founding. |
| 812 | 20 | `static void keysOfTheOffer(Founding f) throws Exception` | Enter takes the offer, Esc skips it. |
| 833 | 4 | `static boolean offerEnter(FirstHourBench b, Game g) throws Exception` |  |
| 839 | 21 | `static void savesAreNotOffered(Founding f) throws Exception` | A save loaded (the Load page's own load, and Continue) is never offered the tutorial. |

### 5 (lines 861-1310)

| line | len | member | says |
|---:|---:|---|---|
| 882 | 3 | `static boolean inside(double[] box, double[] win, double margin)` |  |
| 886 | 6 | `static boolean overlap(double[] a, double[] b)` |  |
| 894 | 4 | `static boolean holds(double[] outer, double[] inner, double pad)` | Whether the outer box holds the inner one with at least this much to spare on every side. |
| 900 | 3 | `static boolean centred(double[] card, double[] win)` | Whether the card stands in the middle of the window. |
| 905 | 1 | `static int sentences(String s)` | How many sentences: each ends at a full stop, a question or an exclamation mark followed by a space or the end. |
| 907 | 1 | `static int wordCount(String s)` |  |
| 909 | 83 | `static void cards() throws Exception` |  |
| 994 | 33 | `static void missingControl() throws Exception` | A control the window cannot show: the card stands in the middle with its words, and Next goes on, so a player is never stuck. |
| 1029 | 37 | `static void walkTheCards(double[] size) throws Exception` | Every card of the tour, by its main button, on a city founded in a window of this size. |
| 1068 | 32 | `static FirstHourBench.Stand cardStands(String at, FirstHourBench b, Game g, int i, int n, FirstHour.Card s, String page) throws...` | What the card on show stands on, as the window draws it. |
| 1102 | 11 | `static List<String> bodyOf(FirstHourBench b, FirstHour.Card s) throws Exception` | The words a card's body must show, one to a label, in the order drawn. |
| 1115 | 26 | `static void nothingBeneath(String who, FirstHourBench b, Game g, FirstHourBench.Stand st, String page) throws Exception` | Space, a press on a control of the page beneath and the wheel over it, with the card on show: nothing changes. |
| 1142 | 4 | `private static boolean inCard(FirstHourBench.Stand st, double[] point)` |  |
| 1148 | 23 | `static void warningsOfAPlayedCity() throws Exception` | The warnings card on a city whose alert row has alerts: it stands on the row, and shows the city's own first three as the row words them. |
| 1173 | 43 | `static void resizedWalk() throws Exception` | A press on the highlighted control does what the main button does, and the control is not pressed; and a resize puts the card again, wherever the window goes. |
| 1222 | 79 | `static void theSwitch() throws Exception` | Automatic building's card carries the real switch: "Turn it on" turns it on as Build's switch does (AutoBuilder.setOn, a decision in the log) and moves on; "I'll build it myself" and Right move on and leave it off; th... |
| 1303 | 7 | `static void toTheSwitch(FirstHourBench b) throws Exception` | The tour from the menu, on to automatic building's card. |

### 6 (lines 1311-1457)

| line | len | member | says |
|---:|---:|---|---|
| 1313 | 7 | `static void leavesNothing() throws Exception` |  |
| 1325 | 35 | `static void leaves(boolean finish) throws Exception` | The tour over a city founded and paused: finished by the last card's button, or skipped at a middle card by the ×. |
| 1362 | 17 | `static void startedOverAPage() throws Exception` | The tour begun over a page: skipped, it puts that page back. |
| 1381 | 51 | `static void theClock() throws Exception` | The clock: skipped, running at a speed other than 1x runs again at it and paused stays paused; finished, it runs at the speed it had. |
| 1434 | 23 | `static void theMenu() throws Exception` | The main menu's Tutorial: there in a city, not with none open, fits at both sizes, and opens the tour. |

### 7 (lines 1458-1638)

| line | len | member | says |
|---:|---:|---|---|
| 1470 | 12 | `static List<String> oldWordsIn(List<String> labels)` | The old words found in these labels on show, each as it was found: none where TOUR1 took them all off. |
| 1484 | 8 | `static List<String> workLine(Game g)` | What the OUT OF WORK tile's line says for this city, in the wide form and the narrow: none where the line is something else (the count of people, jobs going unfilled). |
| 1494 | 4 | `static boolean showsAny(List<String> words, List<String> options)` | Whether any label on show is one of these (the longest wording that fits is drawn, so any one is the label). |
| 1500 | 31 | `static void labelsByBuilders() throws Exception` | The labels as the model and the screens' own builders have them: held through the constants, with no window (where the bench cannot cause the label, the window's checks below leave it to these). |
| 1532 | 9 | `static void labels() throws Exception` |  |
| 1543 | 10 | `static void labelsFit(String at, FirstHourBench b) throws Exception` | The checks every state's window has: the old words nowhere on show, and the strip, the console and the page whole. |
| 1555 | 34 | `static void labelsFounded(String at, double[] size) throws Exception` | A city founded as a player founds one: the strip's first-rate figure, the line under OUT OF WORK, and the console's debt link, OWED and rollover. |
| 1595 | 37 | `static void labelsSecondYear(String at, double[] size) throws Exception` | A city in its second year and in debt (twelve months of output, not twenty-four), drawn first as it is - the GDP tile's second-year line, the console's debt link counting the paper - and then with its wealth past five... |
| 1634 | 4 | `static void sameSave(String label, com.google.gson.JsonElement before, Game after) throws Exception` | Two cities' saves, as the first one was before: the saved state, every key of the save but when it was written. |

### what a city promises, and the saves (lines 1639-1681)

| line | len | member | says |
|---:|---:|---|---|
| 1642 | 5 | `static List<Double> dials(Game g)` | Every dial the popup reads, in its order. |
| 1649 | 3 | `static List<String> protectedSectors(Game g)` | The sectors protected, by key. |
| 1654 | 3 | `static List<String> decisions(Game g)` | The decision log, a line an entry. |
| 1658 | 1 | `static String what(Game g)` |  |
| 1660 | 3 | `static boolean promisesNothing(Game g)` |  |
| 1665 | 4 | `static void sameBooks(String label, Game one, Game two)` | Two cities' tax policy (every dial the popup reads), protected sectors and decision log, the same. |
| 1671 | 5 | `static void sameCity(String label, Game one, Game two) throws Exception` | Two cities' saves, every key of the save but when it was written (OpeningPoliciesCheck's rule). |
| 1677 | 4 | `static String firstOff(List<String> a, List<String> b)` |  |

### the fixtures (lines 1682-1711)

| line | len | member | says |
|---:|---:|---|---|
| 1687 | 3 | `static Game game(String label)` | A city on its own scratch folder: never one of the real saves. |
| 1692 | 6 | `static FirstHourBench bench(Game g, boolean launched, double[] size) throws Exception` | The real window on a city, launched as a player's or as every bench makes it, at a size. |
| 1699 | 5 | `static<T> T quietly(java.util.concurrent.Callable<T> c) throws Exception` |  |
| 1705 | 1 | `static void check(String label, boolean ok)` |  |
| 1707 | 4 | `static void check(String label, boolean ok, String detail)` |  |

