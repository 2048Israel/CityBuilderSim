# FirstHourCheck.java - 1,947 lines · 80 methods · 28 constants · harnesses

`ham/citybuildersim/FirstHourCheck.java` - generated 2026-12-14 by CodeMap; line numbers are as of that run.

> TOUR1's harness: the first hour's pages in the real window on scratch cities - the founding screen's quick start, the
> opening policies' defaults button, the advice box's next step, and the tutorial: its offer at a founding, its eight
> cards on the real controls and what it leaves behind (FirstHour is the one source of their words).
> 
> What it has to prove:
>   1. The quick start: a fresh profile's launch reaches a new player's start screen (Start with the tutorial, then New
>      city, no Continue); its New city, or at 1920 x 1080 its Start with the tutorial, opens the founding screen with a
>      spot chosen on the real Earth and the city named for its place, and once the spot's card is measured one press of
>      Found the city founds the city and the opening policies come up (the tutorial's: the tour on its first card, no
>      offer, no popup, nothing put on the city); every choice is still there (Random spot, the search, the name field, the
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
>      open (FirstHour.OFFER_TITLE and OFFER, its two buttons, the clock standing, whole in a window narrower than its row;
>      Enter takes it, held down as one press, Esc skips it); Skip is one
>      press and the city is the city a twin founded without the offer has (month, money, buildings, the same save); it is
>      asked at every founding; a save loaded through the Load page's own load, or by Continue, is never offered it, nor is a
>      window made as every bench makes it.
>   5. Eight cards (TOUR2, Jerus's picture of 2026-12-13), each on its own control where it has one: build, investors,
>      automatic building, borrow, rules, warnings, the rest of the rail, go, each a title and at most two short sentences.
>      The build card's chips are every building the city builds; the borrow card's ladder is every letter the game gives,
>      the city's own marked; the rail card is the rail's own entries in its order less Build and Policy, Finances among
>      them; the warnings are the city's own first three, as their readings word them and in their tones, or examples said
>      to be, each in the tone the game gives its figure; the last card's words are FirstGoal's goal, live. At 1536 x 864 and
>      1920 x 1080, walked on a founded city, each card's page is the one on show, its control is found by its id, shown and
>      whole, the ring is round it over the shade's hole and the card covers none of it (a card with no control, or one the
>      window cannot show, stands in the middle with no ring; the last card points at the goal card, with the goal aside under
>      the map's key at the clock's play, back at the goal once the window lets it show), its title, words, chips, dots and buttons are drawn whole
>      inside the window, and neither Space nor a press or the wheel on the page beneath changes anything; the card is placed
>      again when the window is resized, automatic building's control scrolled in where a short window over a long advice
>      list leaves it wholly below the page's view. Automatic building's card carries the real switch, off by default: Turn it on (and Enter, held down as
>      one press) turns it on through AutoBuilder.setOn with its decision, I'll build it myself (and Right) leaves it off,
>      the switch turns it either way and a right-click neither way, a city with it on already is told so, and nothing else
>      of the city changes.
>   6. Skipping leaves the city untouched and the clock as it was: the same month, money, buildings and save, the screen
>      that was on show with the area the player had open (Build > Education, whose cards still find Build's Overview,
>      Finances > Borrow, Policy > Taxes), the clock running at its speed or paused as it was; the last card's button (Start
>      the city at the founding, Run the city later, on a city in its second year and off AAA, whose letter and year the
>      cards show) starts the clock at the speed it had, the city otherwise untouched. The menu's Tutorial is a row of its
>      column, never at the top right (TOUR2): on an empty folder's start screen it is first, big, filled and focused, with
>      no Continue; with an autosave it is third, under Continue and New city; with only a save that cannot be read there
>      is no new player's button and no dead Continue (New city first); pressed with no city open it opens the founding
>      page, and the menu again leaves that; in a city it is under New city, starts the tour there, and the column fits at
>      1536 x 864 and at 1280 x 720 with Record and Replay (the start screen's column at both sizes is section 1's).
>   7. The first hour's labels say it plainly (the relabels): on a city founded as a player founds one and on a played one
>      (a second year, in debt, its wealth past five years of revenue), in the window at both sizes, each relabelled label the
>      city shows is on show and is its constant (the INFLATION tile's first rate, the OUT OF WORK tile's line, the GDP tile's
> ... (13 more lines in the source)

**Uses:** [FirstHour](FirstHour.md) (367), [FirstHourBench](FirstHourBench.md) (181), [Game](Game.md) (89), [Alerts](Alerts.md) (35), [Founding](Founding.md) (33), [GovernmentView](GovernmentView.md) (17), [CityNeeds](CityNeeds.md) (15), [BuildingType](BuildingType.md) (12), [BuildAdvice](BuildAdvice.md) (9), [Borrowing](Borrowing.md) (7), [Rollover](Rollover.md) (7), [CityCalendar](CityCalendar.md) (6), [SaveFileCheck](SaveFileCheck.md) (6), [GameFiles](GameFiles.md) (5), [DecisionLog](DecisionLog.md) (3), [Inbox](Inbox.md) (3), [FoundingName](FoundingName.md) (2), [Sector](Sector.md) (2), [FirstGoal](FirstGoal.md) (2), [GamePrefs](GamePrefs.md) (2), [Auction](Auction.md) (1), [DebtQuote](DebtQuote.md) (1), [Palette](Palette.md) (1), [PriceIndex](PriceIndex.md) (1), [InboxCheck](InboxCheck.md) (1)

## Sections

| line | section |
|---:|---|
| 159 | · 1 |
| 280 | · 2 |
| 402 | · 3 |
| 629 | · 3 (c): the real window |
| 784 | · 4 |
| 927 | · 5 |
| 1453 | · 6 |
| 1694 | · 7 |
| 1875 | · what a city promises, and the saves |
| 1918 | · the fixtures |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 97 | `FirstHourCheck.out` | `System.out` |  |
| 100 | `FirstHourCheck.WINDOWS` | `{ { 1536, 864 }, { 1920, 1080 } }` | The two windows every page must fit (FinancesPanelCheck's). |
| 103 | `FirstHourCheck.WAIT_MS` | `120_000` | The longest a wait for the Earth's data, a spot or a card is given (ms): a bound, never a pause, since each wait ends the moment its condition holds. |
| 106 | `FirstHourCheck.BENCH_QUIET_MS` | `3_000` | How long a bench's founding page is left to show it opens as it was (ms): long enough for the quick start's worker to have answered, were it to run. |
| 109 | `FirstHourCheck.SHORT` | `{ 1536, 460 }` | A window too short for automatic building's card to show at the top of Build: its control lies wholly below the page's view until the tour scrolls it in (REV-TOUR2 2). |
| 112 | `FirstHourCheck.MENU_LEAST` | `{ 1280, 720 }` | The least window the main menu's column must fit in a city, with Record and Replay and the tutorial's row (TOUR2). |
| 115 | `FirstHourCheck.FOLD_MONTHS` | `36` | How long the city in that window has stood unbuilt (months): its advice list long enough to put automatic building's card under the fold (REV-TOUR2 2). |
| 118 | `FirstHourCheck.NARROW` | `{ 600, 760 }` | A window narrower than the offer's row, which the window lets a player make: the window has no least width (REV-TOUR2 6). |
| 121 | `FirstHourCheck.HELD_PRESSES` | `3` | How many presses a held key sends before it is let go, in the fixtures for a key held down (the keyboard's repeat, REV-TOUR2 4). |
| 124 | `FirstHourCheck.MOST_BORROWINGS` | `8` | The most borrowings the fixtures make to bring a city's rating off AAA (REV-TOUR2 12), each four times the last: a bound, the fixture stopping once it is off. |
| 127 | `FirstHourCheck.GOAL_BACK_MS` | `3_000` | The longest the ring is given to go back to the goal card once it is on show again (ms): a bound, the wait ending once it has. |
| 130 | `FirstHourCheck.ROWS` | `List.of("Seniors", "The out of work", "The hungry", "Sectors")` | The rows of the opening policies' page by whom, in the order drawn (OpeningPoliciesCheck's). |
| 405 | `FirstHourCheck.NO_ALERT` | `new Alerts.View(List.of(), List.of())` | The row with nothing on it: an input of next(), for the steps that stand where no alert does. |
| 408 | `FirstHourCheck.ROW_MONTHS` | `400` | The most months section 3's played city is given for its row to carry SEVERAL_KINDS kinds (the 80's default city, automatic building on, carries fifteen in four hundred). |
| 411 | `FirstHourCheck.SEVERAL_KINDS` | `8` | How many distinct kinds the played city's row must have carried before it is let go: several, so the box names more than one page. |
| 414 | `FirstHourCheck.ROW_LEAST` | `200` | ...and the least months it is played, so the row's kinds change under the box and the player has dismissed the box's warning at least once (every hundred months). |
| 417 | `FirstHourCheck.NEXT_WIDTH` | `FirstHourBench.nextWidth()` | The next step's width the console draws it at (BottomConsole.NEXT_WIDTH), for what the log prints. |
| 420 | `FirstHourCheck.BENCH_MONTHS` | `24` | The months of the real window stepped by hand, a city each. |
| 423 | `FirstHourCheck.PLAYED_MONTHS` | `120` | The months the bench's played city has run before its window opens (it is auto-built: its row carries warnings). |
| 787 | `FirstHourCheck.PICTURES` | `System.getProperty("cbs.tour.pictures")` | Where the pictures go: the folder cbs.tour.pictures names (none: no pictures are written). |
| 930 | `FirstHourCheck.BENEATH` | `List.of(FirstHour.PLAY_CONTROL, FirstHour.GOAL_CONTROL, FirstHour.railControl...` | The central points of the controls pressed beneath the layer, one of which is out of the card and the ring at every card. |
| 934 | `FirstHourCheck.ORDER` | `List.of(FirstHour.BUILD_CARD, FirstHour.INVESTORS_CARD, FirstHour.AUTO_CARD, ...` | The cards in Jerus's order (his picture, 2026-12-13): build, investors, automatic building, borrow, rules, warnings, the rest of the rail, go. |
| 938 | `FirstHourCheck.BONE_TYPES` | `Map.of("power", EnumSet.of(BuildingType.ELECTRICITY), "water", EnumSet.of(Bui...` | The building types each of the build card's chips names: together they must be every type the city builds itself (BuildAdvice's city categories). |
| 943 | `FirstHourCheck.MOST_MONTHS_TO_AN_ALERT` | `48` | The most months the window plays a founded city for its alert row to carry an alert (the warnings card on the row). |
| 946 | `FirstHourCheck.MOST_SENTENCES` | `2, MOST_WORDS = 25` | The most a card's words may run to (Jerus: one or two sentences, short). |
| 1697 | `FirstHourCheck.OLD_PHRASES` | `List.of("nobody spare", "none spare", "same structure", "the book:", "no city...` | The phrases TOUR1 took off the screen, found in any label on show (lower-cased). |
| 1700 | `FirstHourCheck.OLD_WORDS` | `List.of("slack", "hoarding", "thin")` | ...the single words, found whole in a label on show (a page's prose may say "nothing" and "something"). |
| 1703 | `FirstHourCheck.OLD_LONE` | `List.of("trust", "capital", "busts", "owed")` | ...and the alert chip's four lone names, found as a whole name in a label of the chip's list. |

## Fields (state)

| line | field | says |
|---:|---|---|
| 95 | `static int fails` |  |
| 633 | `int months, tiles, links, fewestLast` |  |
| 634 | `double widest, tallest` |  |
| 635 | `final Map<FirstHour.Step, Integer> steps` |  |
| 636 | `final List<String> said` |  |
| 1920 | `static int used` |  |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 93 | 1855 | **type** `public class FirstHourCheck` | TOUR1's harness: the first hour's pages in the real window on scratch cities - the founding screen's quick start, the opening policies' defaults button, the advice box's next step, and the tutorial: its offer at a fou... |
| 132 | 1 | `private FirstHourCheck()` |  |
| 134 | 24 | `public static void main(String[] args) throws Exception` |  |

### 1 (lines 159-279)

| line | len | member | says |
|---:|---:|---|---|
| 161 | 58 | `static void quickStart() throws Exception` |  |
| 221 | 11 | `static void choicesStay(String at, FirstHourBench b) throws Exception` | Every choice the page had before is still on it, on the quick start's page. |
| 234 | 31 | `static void choicesWork() throws Exception` | What the choices do on the quick start's page: Random spot names the city, a typed name stays, the generated world founds as it did. |
| 267 | 12 | `static void asBenchesOpenIt() throws Exception` | A window made as every bench makes it opens the founding page as it was: no spot, no name, nothing measured. |

### 2 (lines 280-401)

| line | len | member | says |
|---:|---:|---|---|
| 282 | 37 | `static void defaultsButton() throws Exception` |  |
| 321 | 10 | `static void twins(Game byButton, Founding f, Game plain) throws Exception` | The button's city against the twins: "Start the city" with nothing staged, "Start as it stands", and the city as founded. |
| 332 | 10 | `static Game startedBy(String button, Founding f) throws Exception` |  |
| 344 | 26 | `static void enterAndStaged(Founding f) throws Exception` | Enter on a first city: the defaults while nothing is staged, the staged set once something is. |
| 372 | 29 | `static void laterCity(Founding f, List<String> firstWords) throws Exception` | A city that is not the first: the same page, without the button. |

### 3 (lines 402-628)

| line | len | member | says |
|---:|---:|---|---|
| 425 | 6 | `static void nextStep() throws Exception` |  |
| 433 | 5 | `static Game founded(String label, int months) throws Exception` | A city founded as a player founds one (the defaults, nothing staged), then so many months on its own: unbuilt, unborrowed, no decision, the automatic building off. |
| 440 | 1 | `static boolean borrowed(Game g) throws Exception` | A real borrowing through the model's own issue path (Borrowing.issue, as the Borrow page's button books it): whether the paper was issued. |
| 443 | 7 | `static boolean borrowed(Game g, double times) throws Exception` | A real borrowing of so many times the least the Borrow page takes, through the same issue path: whether the paper was issued. |
| 452 | 5 | `static FirstHour.Next next(Game g, Alerts.View row, boolean running, FirstHour.Step...seen)` | What next() names for a city, its row, the clock and the steps seen. |
| 458 | 3 | `static boolean names(FirstHour.Next n, FirstHour.Step step, String words)` |  |
| 463 | 77 | `static void theSequence() throws Exception` | (a) The first hour's sequence, in the model, without the toolkit. |
| 542 | 61 | `static void everyWarningNamesItsPage() throws Exception` | (b) A city played month by month: every month the row has an alert with a page, the box names the first such alert's own page. |
| 604 | 4 | `static Alerts.Alert firstWithAPage(Alerts.View row)` |  |
| 610 | 18 | `static void checkMonth(Game g, Alerts.View row, Alerts.Alert first, List<String> wrong)` | One month of (b): next() against the row, with the clock either way and nothing or everything seen. |

### 3 (c): the real window (lines 629-783)

| line | len | member | says |
|---:|---:|---|---|
| 632 | 6 | **type** `static final class Tally` | What a run of months on the bench read of the advice box. |
| 639 | 11 | `static void onTheBench() throws Exception` |  |
| 655 | 58 | `static void foundedOnTheBench(String at, double[] size) throws Exception` | A city founded in the window as a player founds it: PLAY at the founding month, then each step by its click (the clock run at its slowest, so no month lands on the way), then 24 months by hand. |
| 715 | 28 | `static void playedOnTheBench(String at, double[] size, Game played) throws Exception` | A city played before the window opened, with a row of warnings: 24 months by hand, then a click on a warning. |
| 745 | 23 | `static void adviceNow(FirstHourBench b, Tally t, String when) throws Exception` | One month of the console, as the player reads it. |
| 769 | 10 | `static void report(String what, Tally t)` |  |
| 780 | 3 | `static String first(List<String> list)` |  |

### 4 (lines 784-926)

| line | len | member | says |
|---:|---:|---|---|
| 790 | 1 | **type** `record Books(int month, double cash, String buildings)` | A city's month, money and buildings, for "the same city" between two moments. |
| 792 | 1 | `static Books books(Game g)` |  |
| 795 | 4 | `static void foundAndStart(FirstHourBench b, Founding f) throws Exception` | A city founded in this window as a player founds it: the founding's last step, then the opening policies' defaults button (a first city's one click). |
| 801 | 4 | `static void picture(FirstHourBench b, String name, double[] size) throws Exception` | A picture of the window as it stands, where cbs.tour.pictures says: its name says what it is and at what size. |
| 806 | 58 | `static void offered() throws Exception` |  |
| 866 | 9 | `static void againAtEveryFounding(Founding f, FirstHourBench b) throws Exception` | A second city founded in the same player's window is offered it again: asked at every founding. |
| 877 | 21 | `static void keysOfTheOffer(Founding f) throws Exception` | Enter takes the offer, Esc skips it. |
| 899 | 4 | `static boolean offerEnter(FirstHourBench b, Game g) throws Exception` |  |
| 905 | 21 | `static void savesAreNotOffered(Founding f) throws Exception` | A save loaded (the Load page's own load, and Continue) is never offered the tutorial. |

### 5 (lines 927-1452)

| line | len | member | says |
|---:|---:|---|---|
| 948 | 3 | `static boolean inside(double[] box, double[] win, double margin)` |  |
| 952 | 6 | `static boolean overlap(double[] a, double[] b)` |  |
| 960 | 4 | `static boolean holds(double[] outer, double[] inner, double pad)` | Whether the outer box holds the inner one with at least this much to spare on every side. |
| 966 | 3 | `static boolean centred(double[] card, double[] win)` | Whether the card stands in the middle of the window. |
| 971 | 1 | `static int sentences(String s)` | How many sentences: each ends at a full stop, a question or an exclamation mark followed by a space or the end. |
| 973 | 1 | `static int wordCount(String s)` |  |
| 975 | 104 | `static void cards() throws Exception` |  |
| 1084 | 20 | `static void belowTheFold() throws Exception` | Automatic building's control wholly below Build's view when its card comes up: a short window over a city whose advice list is long, its unbuilt years asking for every work. |
| 1106 | 43 | `static void missingControl() throws Exception` | A control the window cannot show: the card stands in the middle with its words, and Next goes on, so a player is never stuck. |
| 1151 | 40 | `static void walkTheCards(double[] size) throws Exception` | Every card of the tour, by its main button, on a city founded in a window of this size. |
| 1193 | 35 | `static FirstHourBench.Stand cardStands(String at, FirstHourBench b, Game g, int i, int n, FirstHour.Card s, String page) throws...` | What the card on show stands on, as the window draws it. |
| 1230 | 11 | `static List<String> bodyOf(FirstHourBench b, FirstHour.Card s) throws Exception` | The words a card's body must show, one to a label, in the order drawn. |
| 1243 | 26 | `static void nothingBeneath(String who, FirstHourBench b, Game g, FirstHourBench.Stand st, String page) throws Exception` | Space, a press on a control of the page beneath and the wheel over it, with the card on show: nothing changes. |
| 1270 | 4 | `private static boolean inCard(FirstHourBench.Stand st, double[] point)` |  |
| 1276 | 23 | `static void warningsOfAPlayedCity() throws Exception` | The warnings card on a city whose alert row has alerts: it stands on the row, and shows the city's own first three as the row words them. |
| 1301 | 43 | `static void resizedWalk() throws Exception` | A press on the highlighted control does what the main button does, and the control is not pressed; and a resize puts the card again, wherever the window goes. |
| 1350 | 93 | `static void theSwitch() throws Exception` | Automatic building's card carries the real switch: "Turn it on" turns it on as Build's switch does (AutoBuilder.setOn, a decision in the log) and moves on; "I'll build it myself" and Right move on and leave it off; th... |
| 1445 | 7 | `static void toTheSwitch(FirstHourBench b) throws Exception` | The tour from the menu, on to automatic building's card. |

### 6 (lines 1453-1693)

| line | len | member | says |
|---:|---:|---|---|
| 1455 | 7 | `static void leavesNothing() throws Exception` |  |
| 1467 | 35 | `static void leaves(boolean finish) throws Exception` | The tour over a city founded and paused: finished by the last card's button, or skipped at a middle card by the ×. |
| 1508 | 41 | `static void startedOverPages() throws Exception` | The tour begun over a page the player chose (REV-TOUR2 1, 8): over Build > Education its cards open Build on its Overview, where their controls are, and ring them, and Skip tour puts Build back on Education; over Fina... |
| 1551 | 59 | `static void theClock() throws Exception` | The clock: skipped, running at a speed other than 1x runs again at it and paused stays paused; finished, it runs at the speed it had. |
| 1612 | 81 | `static void theMenu() throws Exception` | The main menu's Tutorial, a row of its column (TOUR2): a new player's first button, a row under New city with saves and in a city; it fits, and opens the tour. |

### 7 (lines 1694-1874)

| line | len | member | says |
|---:|---:|---|---|
| 1706 | 12 | `static List<String> oldWordsIn(List<String> labels)` | The old words found in these labels on show, each as it was found: none where TOUR1 took them all off. |
| 1720 | 8 | `static List<String> workLine(Game g)` | What the OUT OF WORK tile's line says for this city, in the wide form and the narrow: none where the line is something else (the count of people, jobs going unfilled). |
| 1730 | 4 | `static boolean showsAny(List<String> words, List<String> options)` | Whether any label on show is one of these (the longest wording that fits is drawn, so any one is the label). |
| 1736 | 31 | `static void labelsByBuilders() throws Exception` | The labels as the model and the screens' own builders have them: held through the constants, with no window (where the bench cannot cause the label, the window's checks below leave it to these). |
| 1768 | 9 | `static void labels() throws Exception` |  |
| 1779 | 10 | `static void labelsFit(String at, FirstHourBench b) throws Exception` | The checks every state's window has: the old words nowhere on show, and the strip, the console and the page whole. |
| 1791 | 34 | `static void labelsFounded(String at, double[] size) throws Exception` | A city founded as a player founds one: the strip's first-rate figure, the line under OUT OF WORK, and the console's debt link, OWED and rollover. |
| 1831 | 37 | `static void labelsSecondYear(String at, double[] size) throws Exception` | A city in its second year and in debt (twelve months of output, not twenty-four), drawn first as it is - the GDP tile's second-year line, the console's debt link counting the paper - and then with its wealth past five... |
| 1870 | 4 | `static void sameSave(String label, com.google.gson.JsonElement before, Game after) throws Exception` | Two cities' saves, as the first one was before: the saved state, every key of the save but when it was written. |

### what a city promises, and the saves (lines 1875-1917)

| line | len | member | says |
|---:|---:|---|---|
| 1878 | 5 | `static List<Double> dials(Game g)` | Every dial the popup reads, in its order. |
| 1885 | 3 | `static List<String> protectedSectors(Game g)` | The sectors protected, by key. |
| 1890 | 3 | `static List<String> decisions(Game g)` | The decision log, a line an entry. |
| 1894 | 1 | `static String what(Game g)` |  |
| 1896 | 3 | `static boolean promisesNothing(Game g)` |  |
| 1901 | 4 | `static void sameBooks(String label, Game one, Game two)` | Two cities' tax policy (every dial the popup reads), protected sectors and decision log, the same. |
| 1907 | 5 | `static void sameCity(String label, Game one, Game two) throws Exception` | Two cities' saves, every key of the save but when it was written (OpeningPoliciesCheck's rule). |
| 1913 | 4 | `static String firstOff(List<String> a, List<String> b)` |  |

### the fixtures (lines 1918-1947)

| line | len | member | says |
|---:|---:|---|---|
| 1923 | 3 | `static Game game(String label)` | A city on its own scratch folder: never one of the real saves. |
| 1928 | 6 | `static FirstHourBench bench(Game g, boolean launched, double[] size) throws Exception` | The real window on a city, launched as a player's or as every bench makes it, at a size. |
| 1935 | 5 | `static<T> T quietly(java.util.concurrent.Callable<T> c) throws Exception` |  |
| 1941 | 1 | `static void check(String label, boolean ok)` |  |
| 1943 | 4 | `static void check(String label, boolean ok, String detail)` |  |

