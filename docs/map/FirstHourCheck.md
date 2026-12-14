# FirstHourCheck.java - 2,584 lines · 100 methods · 42 constants · harnesses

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
>      Enter takes it and Esc skips it, section 8's); Skip is one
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
>      list leaves it wholly below the page's view; in a window shrunk to 1024 x 640, 800 x 600 or 640 x 480 every card moves
>      on by a press in the middle of its ring's opening, in the window and never under the card, and at 400 x 300, where the card
>      must lie over it, the card's body lets that press through (REV-TOUR2 delta 9). Automatic building's card carries the real switch, off by default: Turn it on (and Enter, section 8's)
>      turns it on through AutoBuilder.setOn with its decision, I'll build it myself (and Right, section 8's) leaves it off,
>      the switch turns it either way and a right-click neither way (a double-click once, section 8's), a city with it on already is told so, and nothing else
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
> ... (36 more lines in the source)

**Uses:** [FirstHour](FirstHour.md) (404), [FirstHourBench](FirstHourBench.md) (197), [Game](Game.md) (89), [Alerts](Alerts.md) (35), [Founding](Founding.md) (31), [GovernmentView](GovernmentView.md) (17), [CityNeeds](CityNeeds.md) (15), [BuildAdvice](BuildAdvice.md) (14), [BuildingType](BuildingType.md) (12), [Borrowing](Borrowing.md) (7), [Rollover](Rollover.md) (7), [CityCalendar](CityCalendar.md) (6), [SaveFileCheck](SaveFileCheck.md) (6), [GameFiles](GameFiles.md) (5), [DecisionLog](DecisionLog.md) (3), [Inbox](Inbox.md) (3), [FoundingName](FoundingName.md) (2), [Sector](Sector.md) (2), [FirstGoal](FirstGoal.md) (2), [Notice](Notice.md) (2), [GamePrefs](GamePrefs.md) (2), [Auction](Auction.md) (1), [DebtQuote](DebtQuote.md) (1), [Palette](Palette.md) (1), [PriceIndex](PriceIndex.md) (1), [InboxCheck](InboxCheck.md) (1)

## Sections

| line | section |
|---:|---|
| 193 | · 1 |
| 314 | · 2 |
| 436 | · 3 |
| 663 | · 3 (c): the real window |
| 818 | · 4 |
| 932 | · 5 |
| 1484 | · 6 |
| 1725 | · 7 |
| 1906 | · what a city promises, and the saves |
| 1949 | · 8 |
| 2234 | · 9 |
| 2368 | · 10 |
| 2555 | · the fixtures |

## Enum constants

| line | constant | says |
|---:|---|---|
| 1953 | `FirstHourCheck.Held.ENTER` |  |
| 1953 | `FirstHourCheck.Held.ESC` |  |
| 1953 | `FirstHourCheck.Held.RIGHT` |  |
| 1953 | `FirstHourCheck.Held.DOUBLE` |  |
| 1961 | `FirstHourCheck.Change.START` |  |
| 1962 | `FirstHourCheck.Change.FOUND` |  |
| 1963 | `FirstHourCheck.Change.CARD` |  |
| 1964 | `FirstHourCheck.Change.SWITCH` |  |
| 1965 | `FirstHourCheck.Change.LAST` |  |
| 1966 | `FirstHourCheck.Change.SKIP` |  |
| 1967 | `FirstHourCheck.Change.MENU` |  |
| 1968 | `FirstHourCheck.Change.NEW_CITY` |  |
| 1969 | `FirstHourCheck.Change.POLICIES` |  |
| 1970 | `FirstHourCheck.Change.TAKE` |  |
| 1971 | `FirstHourCheck.Change.DECLINE` |  |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 120 | `FirstHourCheck.out` | `System.out` |  |
| 123 | `FirstHourCheck.WINDOWS` | `{ { 1536, 864 }, { 1920, 1080 } }` | The two windows every page must fit (FinancesPanelCheck's). |
| 126 | `FirstHourCheck.WAIT_MS` | `120_000` | The longest a wait for the Earth's data, a spot or a card is given (ms): a bound, never a pause, since each wait ends the moment its condition holds. |
| 129 | `FirstHourCheck.BENCH_QUIET_MS` | `3_000` | How long a bench's founding page is left to show it opens as it was (ms): long enough for the quick start's worker to have answered, were it to run. |
| 132 | `FirstHourCheck.SHORT` | `{ 1536, 460 }` | A window too short for automatic building's card to show at the top of Build: its control lies wholly below the page's view until the tour scrolls it in (REV-TOUR2 2). |
| 138 | `FirstHourCheck.SMALL` | `{ { 800, 600 }, { 1024, 640 }, { 640, 480 } }` | Windows a player may shrink the game to, the tour walked in each by a press in every ring's opening (REV-TOUR2 delta 9): the page wider than the window, its sides out of it; at the last, no room beside Build's list fo... |
| 141 | `FirstHourCheck.TINY` | `{ 400, 300 }` | A window too small for any place to leave the middle of a ring's opening free of the card: the press goes through the card's body. |
| 144 | `FirstHourCheck.MENU_LEAST` | `{ 1280, 720 }` | The least window the main menu's column must fit in a city, with Record and Replay and the tutorial's row (TOUR2). |
| 147 | `FirstHourCheck.FOLD_MONTHS` | `36` | How long the city in that window has stood unbuilt (months): its advice list long enough to put automatic building's card under the fold (REV-TOUR2 2). |
| 150 | `FirstHourCheck.NARROW` | `{ 600, 760 }` | A window narrower than the offer's row, which the window lets a player make: the window has no least width (REV-TOUR2 6). |
| 153 | `FirstHourCheck.HELD_PRESSES` | `3` | How many presses a held key sends before it is let go, in the fixtures for a key held down (the keyboard's repeat, REV-TOUR2 4). |
| 156 | `FirstHourCheck.MOST_BORROWINGS` | `8` | The most borrowings the fixtures make to bring a city's rating off AAA (REV-TOUR2 12), each four times the last: a bound, the fixture stopping once it is off. |
| 159 | `FirstHourCheck.GOAL_BACK_MS` | `3_000` | The longest the ring is given to go back to the goal card once it is on show again (ms): a bound, the wait ending once it has. |
| 162 | `FirstHourCheck.ROWS` | `List.of("Seniors", "The out of work", "The hungry", "Sectors")` | The rows of the opening policies' page by whom, in the order drawn (OpeningPoliciesCheck's). |
| 439 | `FirstHourCheck.NO_ALERT` | `new Alerts.View(List.of(), List.of())` | The row with nothing on it: an input of next(), for the steps that stand where no alert does. |
| 442 | `FirstHourCheck.ROW_MONTHS` | `400` | The most months section 3's played city is given for its row to carry SEVERAL_KINDS kinds (the 80's default city, automatic building on, carries fifteen in four hundred). |
| 445 | `FirstHourCheck.SEVERAL_KINDS` | `8` | How many distinct kinds the played city's row must have carried before it is let go: several, so the box names more than one page. |
| 448 | `FirstHourCheck.ROW_LEAST` | `200` | ...and the least months it is played, so the row's kinds change under the box and the player has dismissed the box's warning at least once (every hundred months). |
| 451 | `FirstHourCheck.NEXT_WIDTH` | `FirstHourBench.nextWidth()` | The next step's width the console draws it at (BottomConsole.NEXT_WIDTH), for what the log prints. |
| 454 | `FirstHourCheck.BENCH_MONTHS` | `24` | The months of the real window stepped by hand, a city each. |
| 457 | `FirstHourCheck.PLAYED_MONTHS` | `120` | The months the bench's played city has run before its window opens (it is auto-built: its row carries warnings). |
| 821 | `FirstHourCheck.PICTURES` | `System.getProperty("cbs.tour.pictures")` | Where the pictures go: the folder cbs.tour.pictures names (none: no pictures are written). |
| 935 | `FirstHourCheck.BENEATH` | `List.of(FirstHour.PLAY_CONTROL, FirstHour.GOAL_CONTROL, FirstHour.railControl...` | The central points of the controls pressed beneath the layer, one of which is out of the card and the ring at every card. |
| 939 | `FirstHourCheck.ORDER` | `List.of(FirstHour.BUILD_CARD, FirstHour.INVESTORS_CARD, FirstHour.AUTO_CARD, ...` | The cards in Jerus's order (his picture, 2026-12-13): build, investors, automatic building, borrow, rules, warnings, the rest of the rail, go. |
| 943 | `FirstHourCheck.BONE_TYPES` | `Map.of("power", EnumSet.of(BuildingType.ELECTRICITY), "water", EnumSet.of(Bui...` | The building types each of the build card's chips names: together they must be every type the city builds itself (BuildAdvice's city categories). |
| 948 | `FirstHourCheck.MOST_MONTHS_TO_AN_ALERT` | `48` | The most months the window plays a founded city for its alert row to carry an alert (the warnings card on the row). |
| 951 | `FirstHourCheck.MOST_SENTENCES` | `2, MOST_WORDS = 25` | The most a card's words may run to (Jerus: one or two sentences, short). |
| 1728 | `FirstHourCheck.OLD_PHRASES` | `List.of("nobody spare", "none spare", "same structure", "the book:", "no city...` | The phrases TOUR1 took off the screen, found in any label on show (lower-cased). |
| 1731 | `FirstHourCheck.OLD_WORDS` | `List.of("slack", "hoarding", "thin")` | ...the single words, found whole in a label on show (a page's prose may say "nothing" and "something"). |
| 1734 | `FirstHourCheck.OLD_LONE` | `List.of("trust", "capital", "busts", "owed")` | ...and the alert chip's four lone names, found as a whole name in a label of the chip's list. |
| 1981 | `FirstHourCheck.NOT_A_PAIR` | `Map.ofEntries(Map.entry("START/ENTER", "Enter presses the start screen's butt...` | The pairs of the table no player's hands carry across, and why: the key is the change's other way, or does nothing where it would land. |
| 2003 | `FirstHourCheck.INERT` | `Map.of("FOUND/DOUBLE", "the tour's shade", "CARD/DOUBLE", "the tour's shade",...` | The pairs played whose second half lands, at 1536 x 864, on nothing that takes it, so they are not red without the fence: where the second click lands. |
| 2009 | `FirstHourCheck.PLAYED` | `new java.util.LinkedHashSet<>()` | The pairs played, each once, in the order played. |
| 2028 | `FirstHourCheck.WALKS` | `List.of(FirstHourCheck : : clicksWalk, FirstHourCheck : : keysWalk, FirstHour...` |  |
| 2043 | `FirstHourCheck.FOUND_IT` | `"Found the city", AS_IT_STANDS = "Start as it stands"` |  |
| 2044 | `FirstHourCheck.RING` | `b -> { double[] r = b.stand().ring(); return r = = null ? null : new double[]...` |  |
| 2052 | `FirstHourCheck.LIT` | `b -> b.enabled(FOUND_IT)` |  |
| 2053 | `FirstHourCheck.TOUR_ON` | `b -> b.tourUp() & & ! b.offerUp()` |  |
| 2054 | `FirstHourCheck.POPUP_ON` | `b -> b.screen().equals(FirstHourBench.popup())` |  |
| 2055 | `FirstHourCheck.AT_THE_MAP` | `b -> ! b.tourUp() & & b.screen().equals(FirstHourBench.mapScreen()) & & ! b.r...` |  |
| 2237 | `FirstHourCheck.PLACE` | `"Lon"` | A place the founding search finds on the real Earth. |
| 2371 | `FirstHourCheck.LETTER` | `"A letter to fold"` | The letter section 10 folds open and shut. |

## Fields (state)

| line | field | says |
|---:|---|---|
| 118 | `static int fails` |  |
| 667 | `int months, tiles, links, fewestLast` |  |
| 668 | `double widest, tallest` |  |
| 669 | `final Map<FirstHour.Step, Integer> steps` |  |
| 670 | `final List<String> said` |  |
| 1954 | `final String words` |  |
| 1955 | `final KeyCode key` |  |
| 1972 | `final String words` |  |
| 2015 | `static String unfenced` | The pair played with the fence let down before its second half, its walk ending there: the mutation that shows each pair red before the fence. |
| 2018 | `static boolean redUnfenced` | Whether the pair played unfenced went red. |
| 2557 | `static int used` |  |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 116 | 2469 | **type** `public class FirstHourCheck` | TOUR1's harness: the first hour's pages in the real window on scratch cities - the founding screen's quick start, the opening policies' defaults button, the advice box's next step, and the tutorial: its offer at a fou... |
| 164 | 1 | `private FirstHourCheck()` |  |
| 166 | 26 | `public static void main(String[] args) throws Exception` |  |

### 1 (lines 193-313)

| line | len | member | says |
|---:|---:|---|---|
| 195 | 58 | `static void quickStart() throws Exception` |  |
| 255 | 11 | `static void choicesStay(String at, FirstHourBench b) throws Exception` | Every choice the page had before is still on it, on the quick start's page. |
| 268 | 31 | `static void choicesWork() throws Exception` | What the choices do on the quick start's page: Random spot names the city, a typed name stays, the generated world founds as it did. |
| 301 | 12 | `static void asBenchesOpenIt() throws Exception` | A window made as every bench makes it opens the founding page as it was: no spot, no name, nothing measured. |

### 2 (lines 314-435)

| line | len | member | says |
|---:|---:|---|---|
| 316 | 37 | `static void defaultsButton() throws Exception` |  |
| 355 | 10 | `static void twins(Game byButton, Founding f, Game plain) throws Exception` | The button's city against the twins: "Start the city" with nothing staged, "Start as it stands", and the city as founded. |
| 366 | 10 | `static Game startedBy(String button, Founding f) throws Exception` |  |
| 378 | 26 | `static void enterAndStaged(Founding f) throws Exception` | Enter on a first city: the defaults while nothing is staged, the staged set once something is. |
| 406 | 29 | `static void laterCity(Founding f, List<String> firstWords) throws Exception` | A city that is not the first: the same page, without the button. |

### 3 (lines 436-662)

| line | len | member | says |
|---:|---:|---|---|
| 459 | 6 | `static void nextStep() throws Exception` |  |
| 467 | 5 | `static Game founded(String label, int months) throws Exception` | A city founded as a player founds one (the defaults, nothing staged), then so many months on its own: unbuilt, unborrowed, no decision, the automatic building off. |
| 474 | 1 | `static boolean borrowed(Game g) throws Exception` | A real borrowing through the model's own issue path (Borrowing.issue, as the Borrow page's button books it): whether the paper was issued. |
| 477 | 7 | `static boolean borrowed(Game g, double times) throws Exception` | A real borrowing of so many times the least the Borrow page takes, through the same issue path: whether the paper was issued. |
| 486 | 5 | `static FirstHour.Next next(Game g, Alerts.View row, boolean running, FirstHour.Step...seen)` | What next() names for a city, its row, the clock and the steps seen. |
| 492 | 3 | `static boolean names(FirstHour.Next n, FirstHour.Step step, String words)` |  |
| 497 | 77 | `static void theSequence() throws Exception` | (a) The first hour's sequence, in the model, without the toolkit. |
| 576 | 61 | `static void everyWarningNamesItsPage() throws Exception` | (b) A city played month by month: every month the row has an alert with a page, the box names the first such alert's own page. |
| 638 | 4 | `static Alerts.Alert firstWithAPage(Alerts.View row)` |  |
| 644 | 18 | `static void checkMonth(Game g, Alerts.View row, Alerts.Alert first, List<String> wrong)` | One month of (b): next() against the row, with the clock either way and nothing or everything seen. |

### 3 (c): the real window (lines 663-817)

| line | len | member | says |
|---:|---:|---|---|
| 666 | 6 | **type** `static final class Tally` | What a run of months on the bench read of the advice box. |
| 673 | 11 | `static void onTheBench() throws Exception` |  |
| 689 | 58 | `static void foundedOnTheBench(String at, double[] size) throws Exception` | A city founded in the window as a player founds it: PLAY at the founding month, then each step by its click (the clock run at its slowest, so no month lands on the way), then 24 months by hand. |
| 749 | 28 | `static void playedOnTheBench(String at, double[] size, Game played) throws Exception` | A city played before the window opened, with a row of warnings: 24 months by hand, then a click on a warning. |
| 779 | 23 | `static void adviceNow(FirstHourBench b, Tally t, String when) throws Exception` | One month of the console, as the player reads it. |
| 803 | 10 | `static void report(String what, Tally t)` |  |
| 814 | 3 | `static String first(List<String> list)` |  |

### 4 (lines 818-931)

| line | len | member | says |
|---:|---:|---|---|
| 824 | 1 | **type** `record Books(int month, double cash, String buildings)` | A city's month, money and buildings, for "the same city" between two moments. |
| 826 | 1 | `static Books books(Game g)` |  |
| 829 | 4 | `static void foundAndStart(FirstHourBench b, Founding f) throws Exception` | A city founded in this window as a player founds it: the founding's last step, then the opening policies' defaults button (a first city's one click). |
| 835 | 4 | `static void picture(FirstHourBench b, String name, double[] size) throws Exception` | A picture of the window as it stands, where cbs.tour.pictures says: its name says what it is and at what size. |
| 840 | 57 | `static void offered() throws Exception` |  |
| 899 | 9 | `static void againAtEveryFounding(Founding f, FirstHourBench b) throws Exception` | A second city founded in the same player's window is offered it again: asked at every founding. |
| 910 | 21 | `static void savesAreNotOffered(Founding f) throws Exception` | A save loaded (the Load page's own load, and Continue) is never offered the tutorial. |

### 5 (lines 932-1483)

| line | len | member | says |
|---:|---:|---|---|
| 953 | 3 | `static boolean inside(double[] box, double[] win, double margin)` |  |
| 957 | 6 | `static boolean overlap(double[] a, double[] b)` |  |
| 965 | 4 | `static boolean holds(double[] outer, double[] inner, double pad)` | Whether the outer box holds the inner one with at least this much to spare on every side. |
| 971 | 3 | `static boolean centred(double[] card, double[] win)` | Whether the card stands in the middle of the window. |
| 976 | 1 | `static int sentences(String s)` | How many sentences: each ends at a full stop, a question or an exclamation mark followed by a space or the end. |
| 978 | 1 | `static int wordCount(String s)` |  |
| 980 | 104 | `static void cards() throws Exception` |  |
| 1089 | 20 | `static void belowTheFold() throws Exception` | Automatic building's control wholly below Build's view when its card comes up: a short window over a city whose advice list is long, its unbuilt years asking for every work. |
| 1111 | 43 | `static void missingControl() throws Exception` | A control the window cannot show: the card stands in the middle with its words, and Next goes on, so a player is never stuck. |
| 1156 | 40 | `static void walkTheCards(double[] size) throws Exception` | Every card of the tour, by its main button, on a city founded in a window of this size. |
| 1198 | 35 | `static FirstHourBench.Stand cardStands(String at, FirstHourBench b, Game g, int i, int n, FirstHour.Card s, String page) throws...` | What the card on show stands on, as the window draws it. |
| 1235 | 11 | `static List<String> bodyOf(FirstHourBench b, FirstHour.Card s) throws Exception` | The words a card's body must show, one to a label, in the order drawn. |
| 1248 | 26 | `static void nothingBeneath(String who, FirstHourBench b, Game g, FirstHourBench.Stand st, String page) throws Exception` | Space, a press on a control of the page beneath and the wheel over it, with the card on show: nothing changes. |
| 1275 | 4 | `private static boolean inCard(FirstHourBench.Stand st, double[] point)` |  |
| 1281 | 23 | `static void warningsOfAPlayedCity() throws Exception` | The warnings card on a city whose alert row has alerts: it stands on the row, and shows the city's own first three as the row words them. |
| 1306 | 44 | `static void resizedWalk() throws Exception` | A press on the highlighted control does what the main button does, and the control is not pressed; and a resize puts the card again, wherever the window goes. |
| 1356 | 39 | `static void smallWindows(FirstHourBench b, Game g) throws Exception` | The tour from the menu in each of SMALL's windows and in TINY, every card moved on by a press in the middle of its ring's opening (by its main button where the window shows no ring): in SMALL's the card is laid off th... |
| 1397 | 6 | `static boolean coversMiddle(double[] card, double[] ring)` | Whether a card's box covers any of the middle of a ring's opening (FirstHourBench.pressRoom() square, or the opening where smaller). |
| 1409 | 65 | `static void theSwitch() throws Exception` | Automatic building's card carries the real switch: "Turn it on" turns it on as Build's switch does (AutoBuilder.setOn, a decision in the log) and moves on; "I'll build it myself" and Right move on and leave it off; th... |
| 1476 | 7 | `static void toTheSwitch(FirstHourBench b) throws Exception` | The tour from the menu, on to automatic building's card. |

### 6 (lines 1484-1724)

| line | len | member | says |
|---:|---:|---|---|
| 1486 | 7 | `static void leavesNothing() throws Exception` |  |
| 1498 | 35 | `static void leaves(boolean finish) throws Exception` | The tour over a city founded and paused: finished by the last card's button, or skipped at a middle card by the ×. |
| 1539 | 41 | `static void startedOverPages() throws Exception` | The tour begun over a page the player chose (REV-TOUR2 1, 8): over Build > Education its cards open Build on its Overview, where their controls are, and ring them, and Skip tour puts Build back on Education; over Fina... |
| 1582 | 59 | `static void theClock() throws Exception` | The clock: skipped, running at a speed other than 1x runs again at it and paused stays paused; finished, it runs at the speed it had. |
| 1643 | 81 | `static void theMenu() throws Exception` | The main menu's Tutorial, a row of its column (TOUR2): a new player's first button, a row under New city with saves and in a city; it fits, and opens the tour. |

### 7 (lines 1725-1905)

| line | len | member | says |
|---:|---:|---|---|
| 1737 | 12 | `static List<String> oldWordsIn(List<String> labels)` | The old words found in these labels on show, each as it was found: none where TOUR1 took them all off. |
| 1751 | 8 | `static List<String> workLine(Game g)` | What the OUT OF WORK tile's line says for this city, in the wide form and the narrow: none where the line is something else (the count of people, jobs going unfilled). |
| 1761 | 4 | `static boolean showsAny(List<String> words, List<String> options)` | Whether any label on show is one of these (the longest wording that fits is drawn, so any one is the label). |
| 1767 | 31 | `static void labelsByBuilders() throws Exception` | The labels as the model and the screens' own builders have them: held through the constants, with no window (where the bench cannot cause the label, the window's checks below leave it to these). |
| 1799 | 9 | `static void labels() throws Exception` |  |
| 1810 | 10 | `static void labelsFit(String at, FirstHourBench b) throws Exception` | The checks every state's window has: the old words nowhere on show, and the strip, the console and the page whole. |
| 1822 | 34 | `static void labelsFounded(String at, double[] size) throws Exception` | A city founded as a player founds one: the strip's first-rate figure, the line under OUT OF WORK, and the console's debt link, OWED and rollover. |
| 1862 | 37 | `static void labelsSecondYear(String at, double[] size) throws Exception` | A city in its second year and in debt (twelve months of output, not twenty-four), drawn first as it is - the GDP tile's second-year line, the console's debt link counting the paper - and then with its wealth past five... |
| 1901 | 4 | `static void sameSave(String label, com.google.gson.JsonElement before, Game after) throws Exception` | Two cities' saves, as the first one was before: the saved state, every key of the save but when it was written. |

### what a city promises, and the saves (lines 1906-1948)

| line | len | member | says |
|---:|---:|---|---|
| 1909 | 5 | `static List<Double> dials(Game g)` | Every dial the popup reads, in its order. |
| 1916 | 3 | `static List<String> protectedSectors(Game g)` | The sectors protected, by key. |
| 1921 | 3 | `static List<String> decisions(Game g)` | The decision log, a line an entry. |
| 1925 | 1 | `static String what(Game g)` |  |
| 1927 | 3 | `static boolean promisesNothing(Game g)` |  |
| 1932 | 4 | `static void sameBooks(String label, Game one, Game two)` | Two cities' tax policy (every dial the popup reads), protected sectors and decision log, the same. |
| 1938 | 5 | `static void sameCity(String label, Game one, Game two) throws Exception` | Two cities' saves, every key of the save but when it was written (OpeningPoliciesCheck's rule). |
| 1944 | 4 | `static String firstOff(List<String> a, List<String> b)` |  |

### 8 (lines 1949-2233)

| line | len | member | says |
|---:|---:|---|---|
| 1952 | 6 | **type** `enum Held` | What carries across a change of screen (REV-TOUR2 delta 3): a key held down, whose repeats come after the change, and a double-click, whose second click does. |
| 1956 | 1 | `Held(String words, KeyCode key)` _(in FirstHourCheck.Held)_ |  |
| 1960 | 15 | **type** `enum Change` | Every change of screen on the tutorial's path, in its order: the start screen's, the founding page's, the cards', the city menu's, and New city's. |
| 1973 | 1 | `Change(String words)` _(in FirstHourCheck.Change)_ |  |
| 2021 | 3 | **type** `static final class Unfenced extends RuntimeException` | Thrown once the unfenced pair is played: its walk goes no further. |
| 2022 | 1 | `Unfenced()` _(in FirstHourCheck.Unfenced)_ |  |
| 2026 | 1 | **type** `interface Walk` | A window walking part of the tutorial's path, its pairs in order. |
| 2026 | 1 | `void run() throws Exception` _(in FirstHourCheck.Walk)_ |  |
| 2031 | 1 | **type** `interface Target` | Where a change's own control is in the scene, for its click: null where it is not on show. |
| 2031 | 1 | `double[] at(FirstHourBench b) throws Exception` _(in FirstHourCheck.Target)_ |  |
| 2034 | 1 | **type** `interface Ready` | What the window has once the change is made, and must: the founding page lit, the tour up on its card, the popup, the map. |
| 2034 | 1 | `boolean now(FirstHourBench b) throws Exception` _(in FirstHourCheck.Ready)_ |  |
| 2036 | 6 | `static Target button(String...words)` |  |
| 2047 | 5 | `static double[][] ringPoints(double[] r)` | A ring's box (x, y, width, height, as stand().ring() gives it) at nine points: its middle, its four sides 1 px in, on the line, and its four corners 2 px in. |
| 2067 | 30 | `static void theFence() throws Exception` | The input fence (REV-TOUR2 delta 3): every change of screen on the tutorial's path against a held Enter, a held Esc, a held Right and a double-click, on three windows that walk the path. |
| 2099 | 17 | `static void clicksWalk() throws Exception` | The tutorial from the start screen by double-clicks and Enter, the switch, and Right off the last card. |
| 2122 | 28 | `static void keysWalk() throws Exception` | Keys held through clicks: Esc through the start screen's button, Right through Found and the menu's Tutorial, Enter through it; Esc off a card, a double-click on Skip tour and on Tutorial over Build's panel; Enter off... |
| 2152 | 33 | `static void newCityWalk() throws Exception` | Double-clicks on Found and Next, and on the last ring's Play; then New city, its opening policies and the offer, by every input. |
| 2192 | 31 | `static void pair(FirstHourBench b, Change change, Held in, Target target, Ready ready) throws Exception` | One pair: the change made by the input's first half, then its second half on what came; the window as the change left it. |
| 2225 | 8 | `static void toLastCard(FirstHourBench b, Game g) throws Exception` | The tour walked on to its last card, past automatic building's by I'll build it myself where it is off. |

### 9 (lines 2234-2367)

| line | len | member | says |
|---:|---:|---|---|
| 2240 | 4 | `static void held(FirstHourBench b, KeyCode k) throws Exception` | A key held down: pressed, its repeats, then let go. |
| 2246 | 11 | `static void toFirstCard(FirstHourBench b) throws Exception` | The tutorial on its first card: through Found where the founding page is lit, else skipped and replayed from the menu. |
| 2259 | 108 | `static void theFenceReads() throws Exception` | One window walked through each change no screen announces, and each button the window's account of the pointer could get wrong (REV-TOUR2 delta 4). |

### 10 (lines 2368-2554)

| line | len | member | says |
|---:|---:|---|---|
| 2374 | 162 | `static void theTwoRules(FirstHourBench b, Game g) throws Exception` | Section 10 on section 9's window, its city founded and its tour done (REV-TOUR2 delta 5: one fixture to a finding, each red on ce3ffed01). |
| 2538 | 6 | `static void toFounding(FirstHourBench b) throws Exception` | The tour left (skipped, where it is up), the menu opened and New city pressed: the founding page, lit. |
| 2546 | 8 | `static void toOffer(FirstHourBench b, boolean leaveTour) throws Exception` | A city founded through the popup's start, so the offer is up; the tour on show left first (skipped) where told. |

### the fixtures (lines 2555-2584)

| line | len | member | says |
|---:|---:|---|---|
| 2560 | 3 | `static Game game(String label)` | A city on its own scratch folder: never one of the real saves. |
| 2565 | 6 | `static FirstHourBench bench(Game g, boolean launched, double[] size) throws Exception` | The real window on a city, launched as a player's or as every bench makes it, at a size. |
| 2572 | 5 | `static<T> T quietly(java.util.concurrent.Callable<T> c) throws Exception` |  |
| 2578 | 1 | `static void check(String label, boolean ok)` |  |
| 2580 | 4 | `static void check(String label, boolean ok, String detail)` |  |

