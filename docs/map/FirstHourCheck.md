# FirstHourCheck.java - 2,682 lines · 103 methods · 45 constants · harnesses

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
>      list leaves it wholly below the page's view; the tour can always go on: in the least window (960 x 540 seen, no smaller, on any screen and scale) and windows of
>      1024 x 640, 1280 x 720 and an odd 1100 x 620, with automatic building off and on, every card's controls lie wholly in
>      the window under their own middles, a ring's opening has its middle off the card, and a press by
>      coordinates there or on the main button moves the tour on (REV-TOUR2 deltas 9 and 10). Automatic building's card carries the real switch, off by default: Turn it on (and Enter, section 8's)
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
> ... (37 more lines in the source)

**Uses:** [FirstHour](FirstHour.md) (405), [FirstHourBench](FirstHourBench.md) (198), [Game](Game.md) (89), [Alerts](Alerts.md) (35), [Founding](Founding.md) (31), [GovernmentView](GovernmentView.md) (17), [CityNeeds](CityNeeds.md) (15), [BuildAdvice](BuildAdvice.md) (14), [BuildingType](BuildingType.md) (12), [LeastWindow](LeastWindow.md) (9), [Borrowing](Borrowing.md) (7), [Rollover](Rollover.md) (7), [CityCalendar](CityCalendar.md) (6), [SaveFileCheck](SaveFileCheck.md) (6), [GameFiles](GameFiles.md) (5), [DecisionLog](DecisionLog.md) (3), [Inbox](Inbox.md) (3), [FoundingName](FoundingName.md) (2), [Sector](Sector.md) (2), [FirstGoal](FirstGoal.md) (2), [Notice](Notice.md) (2), [GamePrefs](GamePrefs.md) (2), [Auction](Auction.md) (1), [DebtQuote](DebtQuote.md) (1), [Palette](Palette.md) (1), [PriceIndex](PriceIndex.md) (1), [InboxCheck](InboxCheck.md) (1)

## Sections

| line | section |
|---:|---|
| 202 | · 1 |
| 323 | · 2 |
| 445 | · 3 |
| 672 | · 3 (c): the real window |
| 827 | · 4 |
| 941 | · 5 |
| 1582 | · 6 |
| 1823 | · 7 |
| 2004 | · what a city promises, and the saves |
| 2047 | · 8 |
| 2332 | · 9 |
| 2466 | · 10 |
| 2653 | · the fixtures |

## Enum constants

| line | constant | says |
|---:|---|---|
| 2051 | `FirstHourCheck.Held.ENTER` |  |
| 2051 | `FirstHourCheck.Held.ESC` |  |
| 2051 | `FirstHourCheck.Held.RIGHT` |  |
| 2051 | `FirstHourCheck.Held.DOUBLE` |  |
| 2059 | `FirstHourCheck.Change.START` |  |
| 2060 | `FirstHourCheck.Change.FOUND` |  |
| 2061 | `FirstHourCheck.Change.CARD` |  |
| 2062 | `FirstHourCheck.Change.SWITCH` |  |
| 2063 | `FirstHourCheck.Change.LAST` |  |
| 2064 | `FirstHourCheck.Change.SKIP` |  |
| 2065 | `FirstHourCheck.Change.MENU` |  |
| 2066 | `FirstHourCheck.Change.NEW_CITY` |  |
| 2067 | `FirstHourCheck.Change.POLICIES` |  |
| 2068 | `FirstHourCheck.Change.TAKE` |  |
| 2069 | `FirstHourCheck.Change.DECLINE` |  |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 122 | `FirstHourCheck.out` | `System.out` |  |
| 125 | `FirstHourCheck.WINDOWS` | `{ { 1536, 864 }, { 1920, 1080 } }` | The two windows every page must fit (FinancesPanelCheck's). |
| 128 | `FirstHourCheck.WAIT_MS` | `120_000` | The longest a wait for the Earth's data, a spot or a card is given (ms): a bound, never a pause, since each wait ends the moment its condition holds. |
| 131 | `FirstHourCheck.BENCH_QUIET_MS` | `3_000` | How long a bench's founding page is left to show it opens as it was (ms): long enough for the quick start's worker to have answered, were it to run. |
| 134 | `FirstHourCheck.SHORT` | `{ 1536, LeastWindow.HIGH }` | A window too short for automatic building's card to show at the top of Build, as short as the window is let be: its control lies wholly below the page's view until the tour scrolls it in (REV-TOUR2 2; 460 tall until t... |
| 137 | `FirstHourCheck.LEAST` | `{ LeastWindow.WIDE, LeastWindow.HIGH }` | The least window the game is let be (UserInterface's: 1080p at 200%), where the page is wider than the window and its sides out of it. |
| 140 | `FirstHourCheck.SCREENS` | `{ { 1366, 768, 1 }, { 1920, 1080, 1 }, { 1920, 1080, 1.5 }, { 1920, 1080, 2 }...` | Screens the window's least is checked on, {wide, high, scale} in physical px: 1366 x 768 at 100%, 1920 x 1080 at 100, 150 and 200%, 3840 x 2160 at 200 and 300% (REV-TOUR2 delta 11). |
| 143 | `FirstHourCheck.TASKBAR` | `48` | The taskbar a screen's visual bounds leave out (logical px): Windows 11's. |
| 146 | `FirstHourCheck.FRAME` | `{ 16, 39 }` | A window's frame round its scene, {wide, high} in logical px: Windows' edges and title bar, about. |
| 149 | `FirstHourCheck.ROUNDED` | `{ { 1366, 820, 1.5, 911, 547 }, { 1366, 820, 1.5, 1366 / 1.5, 820 / 1.5 } }` | A work area of 1366 x 820 px at 150%, {wide, high (physical px), scale, visual wide, high (logical px)}: as Windows JavaFX gives it, in whole logical px (547 high, which is 821 px again), and as its fractions, which S... |
| 152 | `FirstHourCheck.SMALL` | `{ { 1024, 640 }, { 1280, 720 }, { 1100, 620 } }` | Windows a player may shrink the game to above the least, the last an odd one: the tour walked in each and in LEAST by presses alone (REV-TOUR2 delta 10). |
| 155 | `FirstHourCheck.MENU_LEAST` | `{ 1280, 720 }` | The least window the main menu's column must fit in a city, with Record and Replay and the tutorial's row (TOUR2). |
| 158 | `FirstHourCheck.FOLD_MONTHS` | `36` | How long the city in that window has stood unbuilt (months): its advice list long enough to put automatic building's card under the fold (REV-TOUR2 2). |
| 162 | `FirstHourCheck.HELD_PRESSES` | `3` | How many presses a held key sends before it is let go, in the fixtures for a key held down (the keyboard's repeat, REV-TOUR2 4). |
| 165 | `FirstHourCheck.MOST_BORROWINGS` | `8` | The most borrowings the fixtures make to bring a city's rating off AAA (REV-TOUR2 12), each four times the last: a bound, the fixture stopping once it is off. |
| 168 | `FirstHourCheck.GOAL_BACK_MS` | `3_000` | The longest the ring is given to go back to the goal card once it is on show again (ms): a bound, the wait ending once it has. |
| 171 | `FirstHourCheck.ROWS` | `List.of("Seniors", "The out of work", "The hungry", "Sectors")` | The rows of the opening policies' page by whom, in the order drawn (OpeningPoliciesCheck's). |
| 448 | `FirstHourCheck.NO_ALERT` | `new Alerts.View(List.of(), List.of())` | The row with nothing on it: an input of next(), for the steps that stand where no alert does. |
| 451 | `FirstHourCheck.ROW_MONTHS` | `400` | The most months section 3's played city is given for its row to carry SEVERAL_KINDS kinds (the 80's default city, automatic building on, carries fifteen in four hundred). |
| 454 | `FirstHourCheck.SEVERAL_KINDS` | `8` | How many distinct kinds the played city's row must have carried before it is let go: several, so the box names more than one page. |
| 457 | `FirstHourCheck.ROW_LEAST` | `200` | ...and the least months it is played, so the row's kinds change under the box and the player has dismissed the box's warning at least once (every hundred months). |
| 460 | `FirstHourCheck.NEXT_WIDTH` | `FirstHourBench.nextWidth()` | The next step's width the console draws it at (BottomConsole.NEXT_WIDTH), for what the log prints. |
| 463 | `FirstHourCheck.BENCH_MONTHS` | `24` | The months of the real window stepped by hand, a city each. |
| 466 | `FirstHourCheck.PLAYED_MONTHS` | `120` | The months the bench's played city has run before its window opens (it is auto-built: its row carries warnings). |
| 830 | `FirstHourCheck.PICTURES` | `System.getProperty("cbs.tour.pictures")` | Where the pictures go: the folder cbs.tour.pictures names (none: no pictures are written). |
| 944 | `FirstHourCheck.BENEATH` | `List.of(FirstHour.PLAY_CONTROL, FirstHour.GOAL_CONTROL, FirstHour.railControl...` | The central points of the controls pressed beneath the layer, one of which is out of the card and the ring at every card. |
| 948 | `FirstHourCheck.ORDER` | `List.of(FirstHour.BUILD_CARD, FirstHour.INVESTORS_CARD, FirstHour.AUTO_CARD, ...` | The cards in Jerus's order (his picture, 2026-12-13): build, investors, automatic building, borrow, rules, warnings, the rest of the rail, go. |
| 952 | `FirstHourCheck.BONE_TYPES` | `Map.of("power", EnumSet.of(BuildingType.ELECTRICITY), "water", EnumSet.of(Bui...` | The building types each of the build card's chips names: together they must be every type the city builds itself (BuildAdvice's city categories). |
| 957 | `FirstHourCheck.MOST_MONTHS_TO_AN_ALERT` | `48` | The most months the window plays a founded city for its alert row to carry an alert (the warnings card on the row). |
| 960 | `FirstHourCheck.MOST_SENTENCES` | `2, MOST_WORDS = 25` | The most a card's words may run to (Jerus: one or two sentences, short). |
| 1826 | `FirstHourCheck.OLD_PHRASES` | `List.of("nobody spare", "none spare", "same structure", "the book:", "no city...` | The phrases TOUR1 took off the screen, found in any label on show (lower-cased). |
| 1829 | `FirstHourCheck.OLD_WORDS` | `List.of("slack", "hoarding", "thin")` | ...the single words, found whole in a label on show (a page's prose may say "nothing" and "something"). |
| 1832 | `FirstHourCheck.OLD_LONE` | `List.of("trust", "capital", "busts", "owed")` | ...and the alert chip's four lone names, found as a whole name in a label of the chip's list. |
| 2079 | `FirstHourCheck.NOT_A_PAIR` | `Map.ofEntries(Map.entry("START/ENTER", "Enter presses the start screen's butt...` | The pairs of the table no player's hands carry across, and why: the key is the change's other way, or does nothing where it would land. |
| 2101 | `FirstHourCheck.INERT` | `Map.of("FOUND/DOUBLE", "the tour's shade", "CARD/DOUBLE", "the tour's shade",...` | The pairs played whose second half lands, at 1536 x 864, on nothing that takes it, so they are not red without the fence: where the second click lands. |
| 2107 | `FirstHourCheck.PLAYED` | `new java.util.LinkedHashSet<>()` | The pairs played, each once, in the order played. |
| 2126 | `FirstHourCheck.WALKS` | `List.of(FirstHourCheck : : clicksWalk, FirstHourCheck : : keysWalk, FirstHour...` |  |
| 2141 | `FirstHourCheck.FOUND_IT` | `"Found the city", AS_IT_STANDS = "Start as it stands"` |  |
| 2142 | `FirstHourCheck.RING` | `b -> { double[] r = b.stand().ring(); return r = = null ? null : new double[]...` |  |
| 2150 | `FirstHourCheck.LIT` | `b -> b.enabled(FOUND_IT)` |  |
| 2151 | `FirstHourCheck.TOUR_ON` | `b -> b.tourUp() & & ! b.offerUp()` |  |
| 2152 | `FirstHourCheck.POPUP_ON` | `b -> b.screen().equals(FirstHourBench.popup())` |  |
| 2153 | `FirstHourCheck.AT_THE_MAP` | `b -> ! b.tourUp() & & b.screen().equals(FirstHourBench.mapScreen()) & & ! b.r...` |  |
| 2335 | `FirstHourCheck.PLACE` | `"Lon"` | A place the founding search finds on the real Earth. |
| 2469 | `FirstHourCheck.LETTER` | `"A letter to fold"` | The letter section 10 folds open and shut. |

## Fields (state)

| line | field | says |
|---:|---|---|
| 120 | `static int fails` |  |
| 676 | `int months, tiles, links, fewestLast` |  |
| 677 | `double widest, tallest` |  |
| 678 | `final Map<FirstHour.Step, Integer> steps` |  |
| 679 | `final List<String> said` |  |
| 2052 | `final String words` |  |
| 2053 | `final KeyCode key` |  |
| 2070 | `final String words` |  |
| 2113 | `static String unfenced` | The pair played with the fence let down before its second half, its walk ending there: the mutation that shows each pair red before the fence. |
| 2116 | `static boolean redUnfenced` | Whether the pair played unfenced went red. |
| 2655 | `static int used` |  |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 118 | 2565 | **type** `public class FirstHourCheck` | TOUR1's harness: the first hour's pages in the real window on scratch cities - the founding screen's quick start, the opening policies' defaults button, the advice box's next step, and the tutorial: its offer at a fou... |
| 173 | 1 | `private FirstHourCheck()` |  |
| 175 | 26 | `public static void main(String[] args) throws Exception` |  |

### 1 (lines 202-322)

| line | len | member | says |
|---:|---:|---|---|
| 204 | 58 | `static void quickStart() throws Exception` |  |
| 264 | 11 | `static void choicesStay(String at, FirstHourBench b) throws Exception` | Every choice the page had before is still on it, on the quick start's page. |
| 277 | 31 | `static void choicesWork() throws Exception` | What the choices do on the quick start's page: Random spot names the city, a typed name stays, the generated world founds as it did. |
| 310 | 12 | `static void asBenchesOpenIt() throws Exception` | A window made as every bench makes it opens the founding page as it was: no spot, no name, nothing measured. |

### 2 (lines 323-444)

| line | len | member | says |
|---:|---:|---|---|
| 325 | 37 | `static void defaultsButton() throws Exception` |  |
| 364 | 10 | `static void twins(Game byButton, Founding f, Game plain) throws Exception` | The button's city against the twins: "Start the city" with nothing staged, "Start as it stands", and the city as founded. |
| 375 | 10 | `static Game startedBy(String button, Founding f) throws Exception` |  |
| 387 | 26 | `static void enterAndStaged(Founding f) throws Exception` | Enter on a first city: the defaults while nothing is staged, the staged set once something is. |
| 415 | 29 | `static void laterCity(Founding f, List<String> firstWords) throws Exception` | A city that is not the first: the same page, without the button. |

### 3 (lines 445-671)

| line | len | member | says |
|---:|---:|---|---|
| 468 | 6 | `static void nextStep() throws Exception` |  |
| 476 | 5 | `static Game founded(String label, int months) throws Exception` | A city founded as a player founds one (the defaults, nothing staged), then so many months on its own: unbuilt, unborrowed, no decision, the automatic building off. |
| 483 | 1 | `static boolean borrowed(Game g) throws Exception` | A real borrowing through the model's own issue path (Borrowing.issue, as the Borrow page's button books it): whether the paper was issued. |
| 486 | 7 | `static boolean borrowed(Game g, double times) throws Exception` | A real borrowing of so many times the least the Borrow page takes, through the same issue path: whether the paper was issued. |
| 495 | 5 | `static FirstHour.Next next(Game g, Alerts.View row, boolean running, FirstHour.Step...seen)` | What next() names for a city, its row, the clock and the steps seen. |
| 501 | 3 | `static boolean names(FirstHour.Next n, FirstHour.Step step, String words)` |  |
| 506 | 77 | `static void theSequence() throws Exception` | (a) The first hour's sequence, in the model, without the toolkit. |
| 585 | 61 | `static void everyWarningNamesItsPage() throws Exception` | (b) A city played month by month: every month the row has an alert with a page, the box names the first such alert's own page. |
| 647 | 4 | `static Alerts.Alert firstWithAPage(Alerts.View row)` |  |
| 653 | 18 | `static void checkMonth(Game g, Alerts.View row, Alerts.Alert first, List<String> wrong)` | One month of (b): next() against the row, with the clock either way and nothing or everything seen. |

### 3 (c): the real window (lines 672-826)

| line | len | member | says |
|---:|---:|---|---|
| 675 | 6 | **type** `static final class Tally` | What a run of months on the bench read of the advice box. |
| 682 | 11 | `static void onTheBench() throws Exception` |  |
| 698 | 58 | `static void foundedOnTheBench(String at, double[] size) throws Exception` | A city founded in the window as a player founds it: PLAY at the founding month, then each step by its click (the clock run at its slowest, so no month lands on the way), then 24 months by hand. |
| 758 | 28 | `static void playedOnTheBench(String at, double[] size, Game played) throws Exception` | A city played before the window opened, with a row of warnings: 24 months by hand, then a click on a warning. |
| 788 | 23 | `static void adviceNow(FirstHourBench b, Tally t, String when) throws Exception` | One month of the console, as the player reads it. |
| 812 | 10 | `static void report(String what, Tally t)` |  |
| 823 | 3 | `static String first(List<String> list)` |  |

### 4 (lines 827-940)

| line | len | member | says |
|---:|---:|---|---|
| 833 | 1 | **type** `record Books(int month, double cash, String buildings)` | A city's month, money and buildings, for "the same city" between two moments. |
| 835 | 1 | `static Books books(Game g)` |  |
| 838 | 4 | `static void foundAndStart(FirstHourBench b, Founding f) throws Exception` | A city founded in this window as a player founds it: the founding's last step, then the opening policies' defaults button (a first city's one click). |
| 844 | 4 | `static void picture(FirstHourBench b, String name, double[] size) throws Exception` | A picture of the window as it stands, where cbs.tour.pictures says: its name says what it is and at what size. |
| 849 | 57 | `static void offered() throws Exception` |  |
| 908 | 9 | `static void againAtEveryFounding(Founding f, FirstHourBench b) throws Exception` | A second city founded in the same player's window is offered it again: asked at every founding. |
| 919 | 21 | `static void savesAreNotOffered(Founding f) throws Exception` | A save loaded (the Load page's own load, and Continue) is never offered the tutorial. |

### 5 (lines 941-1581)

| line | len | member | says |
|---:|---:|---|---|
| 962 | 3 | `static boolean inside(double[] box, double[] win, double margin)` |  |
| 966 | 6 | `static boolean overlap(double[] a, double[] b)` |  |
| 974 | 4 | `static boolean holds(double[] outer, double[] inner, double pad)` | Whether the outer box holds the inner one with at least this much to spare on every side. |
| 980 | 3 | `static boolean centred(double[] card, double[] win)` | Whether the card stands in the middle of the window. |
| 985 | 1 | `static int sentences(String s)` | How many sentences: each ends at a full stop, a question or an exclamation mark followed by a space or the end. |
| 987 | 1 | `static int wordCount(String s)` |  |
| 989 | 104 | `static void cards() throws Exception` |  |
| 1098 | 20 | `static void belowTheFold() throws Exception` | Automatic building's control wholly below Build's view when its card comes up: a short window over a city whose advice list is long, its unbuilt years asking for every work. |
| 1120 | 43 | `static void missingControl() throws Exception` | A control the window cannot show: the card stands in the middle with its words, and Next goes on, so a player is never stuck. |
| 1165 | 40 | `static void walkTheCards(double[] size) throws Exception` | Every card of the tour, by its main button, on a city founded in a window of this size. |
| 1207 | 35 | `static FirstHourBench.Stand cardStands(String at, FirstHourBench b, Game g, int i, int n, FirstHour.Card s, String page) throws...` | What the card on show stands on, as the window draws it. |
| 1244 | 11 | `static List<String> bodyOf(FirstHourBench b, FirstHour.Card s) throws Exception` | The words a card's body must show, one to a label, in the order drawn. |
| 1257 | 26 | `static void nothingBeneath(String who, FirstHourBench b, Game g, FirstHourBench.Stand st, String page) throws Exception` | Space, a press on a control of the page beneath and the wheel over it, with the card on show: nothing changes. |
| 1284 | 4 | `private static boolean inCard(FirstHourBench.Stand st, double[] point)` |  |
| 1290 | 23 | `static void warningsOfAPlayedCity() throws Exception` | The warnings card on a city whose alert row has alerts: it stands on the row, and shows the city's own first three as the row words them. |
| 1315 | 44 | `static void resizedWalk() throws Exception` | A press on the highlighted control does what the main button does, and the control is not pressed; and a resize puts the card again, wherever the window goes. |
| 1367 | 55 | `static void smallWindows(FirstHourBench b, Game g) throws Exception` | The tour can always go on, the check of REV-TOUR2 delta 10: walked by presses alone in LEAST and each of SMALL's windows, from its first card in both of automatic building's states, set afresh for each. |
| 1430 | 53 | `static void leastWindow(FirstHourBench b) throws Exception` | The window's least (REV-TOUR2 delta 11, 12): LeastWindow.least over SCREENS and ROUNDED, the scene LEAST with the frame round it where a screen's work area holds it, else nearly all that area, never past it in logical... |
| 1485 | 3 | `static String fmt(double v)` | A length as it reads: whole where it is whole, else to two places. |
| 1490 | 4 | `static double[] middleOf(double[] ring)` | The middle of a ring's opening a card never covers where a place leaves it free: FirstHourBench.pressRoom() square round its centre, or the opening where smaller. |
| 1496 | 5 | `static boolean coversMiddle(double[] card, double[] ring)` | Whether a card's box covers any of the middle of a ring's opening (FirstHourBench.pressRoom() square, or the opening where smaller). |
| 1507 | 65 | `static void theSwitch() throws Exception` | Automatic building's card carries the real switch: "Turn it on" turns it on as Build's switch does (AutoBuilder.setOn, a decision in the log) and moves on; "I'll build it myself" and Right move on and leave it off; th... |
| 1574 | 7 | `static void toTheSwitch(FirstHourBench b) throws Exception` | The tour from the menu, on to automatic building's card. |

### 6 (lines 1582-1822)

| line | len | member | says |
|---:|---:|---|---|
| 1584 | 7 | `static void leavesNothing() throws Exception` |  |
| 1596 | 35 | `static void leaves(boolean finish) throws Exception` | The tour over a city founded and paused: finished by the last card's button, or skipped at a middle card by the ×. |
| 1637 | 41 | `static void startedOverPages() throws Exception` | The tour begun over a page the player chose (REV-TOUR2 1, 8): over Build > Education its cards open Build on its Overview, where their controls are, and ring them, and Skip tour puts Build back on Education; over Fina... |
| 1680 | 59 | `static void theClock() throws Exception` | The clock: skipped, running at a speed other than 1x runs again at it and paused stays paused; finished, it runs at the speed it had. |
| 1741 | 81 | `static void theMenu() throws Exception` | The main menu's Tutorial, a row of its column (TOUR2): a new player's first button, a row under New city with saves and in a city; it fits, and opens the tour. |

### 7 (lines 1823-2003)

| line | len | member | says |
|---:|---:|---|---|
| 1835 | 12 | `static List<String> oldWordsIn(List<String> labels)` | The old words found in these labels on show, each as it was found: none where TOUR1 took them all off. |
| 1849 | 8 | `static List<String> workLine(Game g)` | What the OUT OF WORK tile's line says for this city, in the wide form and the narrow: none where the line is something else (the count of people, jobs going unfilled). |
| 1859 | 4 | `static boolean showsAny(List<String> words, List<String> options)` | Whether any label on show is one of these (the longest wording that fits is drawn, so any one is the label). |
| 1865 | 31 | `static void labelsByBuilders() throws Exception` | The labels as the model and the screens' own builders have them: held through the constants, with no window (where the bench cannot cause the label, the window's checks below leave it to these). |
| 1897 | 9 | `static void labels() throws Exception` |  |
| 1908 | 10 | `static void labelsFit(String at, FirstHourBench b) throws Exception` | The checks every state's window has: the old words nowhere on show, and the strip, the console and the page whole. |
| 1920 | 34 | `static void labelsFounded(String at, double[] size) throws Exception` | A city founded as a player founds one: the strip's first-rate figure, the line under OUT OF WORK, and the console's debt link, OWED and rollover. |
| 1960 | 37 | `static void labelsSecondYear(String at, double[] size) throws Exception` | A city in its second year and in debt (twelve months of output, not twenty-four), drawn first as it is - the GDP tile's second-year line, the console's debt link counting the paper - and then with its wealth past five... |
| 1999 | 4 | `static void sameSave(String label, com.google.gson.JsonElement before, Game after) throws Exception` | Two cities' saves, as the first one was before: the saved state, every key of the save but when it was written. |

### what a city promises, and the saves (lines 2004-2046)

| line | len | member | says |
|---:|---:|---|---|
| 2007 | 5 | `static List<Double> dials(Game g)` | Every dial the popup reads, in its order. |
| 2014 | 3 | `static List<String> protectedSectors(Game g)` | The sectors protected, by key. |
| 2019 | 3 | `static List<String> decisions(Game g)` | The decision log, a line an entry. |
| 2023 | 1 | `static String what(Game g)` |  |
| 2025 | 3 | `static boolean promisesNothing(Game g)` |  |
| 2030 | 4 | `static void sameBooks(String label, Game one, Game two)` | Two cities' tax policy (every dial the popup reads), protected sectors and decision log, the same. |
| 2036 | 5 | `static void sameCity(String label, Game one, Game two) throws Exception` | Two cities' saves, every key of the save but when it was written (OpeningPoliciesCheck's rule). |
| 2042 | 4 | `static String firstOff(List<String> a, List<String> b)` |  |

### 8 (lines 2047-2331)

| line | len | member | says |
|---:|---:|---|---|
| 2050 | 6 | **type** `enum Held` | What carries across a change of screen (REV-TOUR2 delta 3): a key held down, whose repeats come after the change, and a double-click, whose second click does. |
| 2054 | 1 | `Held(String words, KeyCode key)` _(in FirstHourCheck.Held)_ |  |
| 2058 | 15 | **type** `enum Change` | Every change of screen on the tutorial's path, in its order: the start screen's, the founding page's, the cards', the city menu's, and New city's. |
| 2071 | 1 | `Change(String words)` _(in FirstHourCheck.Change)_ |  |
| 2119 | 3 | **type** `static final class Unfenced extends RuntimeException` | Thrown once the unfenced pair is played: its walk goes no further. |
| 2120 | 1 | `Unfenced()` _(in FirstHourCheck.Unfenced)_ |  |
| 2124 | 1 | **type** `interface Walk` | A window walking part of the tutorial's path, its pairs in order. |
| 2124 | 1 | `void run() throws Exception` _(in FirstHourCheck.Walk)_ |  |
| 2129 | 1 | **type** `interface Target` | Where a change's own control is in the scene, for its click: null where it is not on show. |
| 2129 | 1 | `double[] at(FirstHourBench b) throws Exception` _(in FirstHourCheck.Target)_ |  |
| 2132 | 1 | **type** `interface Ready` | What the window has once the change is made, and must: the founding page lit, the tour up on its card, the popup, the map. |
| 2132 | 1 | `boolean now(FirstHourBench b) throws Exception` _(in FirstHourCheck.Ready)_ |  |
| 2134 | 6 | `static Target button(String...words)` |  |
| 2145 | 5 | `static double[][] ringPoints(double[] r)` | A ring's box (x, y, width, height, as stand().ring() gives it) at nine points: its middle, its four sides 1 px in, on the line, and its four corners 2 px in. |
| 2165 | 30 | `static void theFence() throws Exception` | The input fence (REV-TOUR2 delta 3): every change of screen on the tutorial's path against a held Enter, a held Esc, a held Right and a double-click, on three windows that walk the path. |
| 2197 | 17 | `static void clicksWalk() throws Exception` | The tutorial from the start screen by double-clicks and Enter, the switch, and Right off the last card. |
| 2220 | 28 | `static void keysWalk() throws Exception` | Keys held through clicks: Esc through the start screen's button, Right through Found and the menu's Tutorial, Enter through it; Esc off a card, a double-click on Skip tour and on Tutorial over Build's panel; Enter off... |
| 2250 | 33 | `static void newCityWalk() throws Exception` | Double-clicks on Found and Next, and on the last ring's Play; then New city, its opening policies and the offer, by every input. |
| 2290 | 31 | `static void pair(FirstHourBench b, Change change, Held in, Target target, Ready ready) throws Exception` | One pair: the change made by the input's first half, then its second half on what came; the window as the change left it. |
| 2323 | 8 | `static void toLastCard(FirstHourBench b, Game g) throws Exception` | The tour walked on to its last card, past automatic building's by I'll build it myself where it is off. |

### 9 (lines 2332-2465)

| line | len | member | says |
|---:|---:|---|---|
| 2338 | 4 | `static void held(FirstHourBench b, KeyCode k) throws Exception` | A key held down: pressed, its repeats, then let go. |
| 2344 | 11 | `static void toFirstCard(FirstHourBench b) throws Exception` | The tutorial on its first card: through Found where the founding page is lit, else skipped and replayed from the menu. |
| 2357 | 108 | `static void theFenceReads() throws Exception` | One window walked through each change no screen announces, and each button the window's account of the pointer could get wrong (REV-TOUR2 delta 4). |

### 10 (lines 2466-2652)

| line | len | member | says |
|---:|---:|---|---|
| 2472 | 162 | `static void theTwoRules(FirstHourBench b, Game g) throws Exception` | Section 10 on section 9's window, its city founded and its tour done (REV-TOUR2 delta 5: one fixture to a finding, each red on ce3ffed01). |
| 2636 | 6 | `static void toFounding(FirstHourBench b) throws Exception` | The tour left (skipped, where it is up), the menu opened and New city pressed: the founding page, lit. |
| 2644 | 8 | `static void toOffer(FirstHourBench b, boolean leaveTour) throws Exception` | A city founded through the popup's start, so the offer is up; the tour on show left first (skipped) where told. |

### the fixtures (lines 2653-2682)

| line | len | member | says |
|---:|---:|---|---|
| 2658 | 3 | `static Game game(String label)` | A city on its own scratch folder: never one of the real saves. |
| 2663 | 6 | `static FirstHourBench bench(Game g, boolean launched, double[] size) throws Exception` | The real window on a city, launched as a player's or as every bench makes it, at a size. |
| 2670 | 5 | `static<T> T quietly(java.util.concurrent.Callable<T> c) throws Exception` |  |
| 2676 | 1 | `static void check(String label, boolean ok)` |  |
| 2678 | 4 | `static void check(String label, boolean ok, String detail)` |  |

