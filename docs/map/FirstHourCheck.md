# FirstHourCheck.java - 3,041 lines · 109 methods · 50 constants · harnesses

`ham/citybuildersim/FirstHourCheck.java` - generated 2026-12-19 by CodeMap; line numbers are as of that run.

> TOUR1's harness: the first hour's pages in the real window on scratch cities - the founding screen's quick start, the
> founding's second step (the starting policies), the advice box's next step, and the tutorial: its offer at a founding,
> its eight cards on the real controls and what it leaves behind (FirstHour is the one source of their words).
> 
> What it has to prove:
>   1. The quick start: a fresh profile's launch reaches a new player's start screen (Start with the tutorial, then New
>      city, no Continue); its New city, or at 1920 x 1080 its Start with the tutorial, opens the founding screen with a
>      spot chosen on the real Earth and the city named for its place, and once the spot's card is measured one press of
>      Start the city (the tutorial's one step) founds the city with the tour on its first card, no offer, no step 2,
>      nothing put on the city, and New city's Next goes on to step 2, whose Start founds it (GLB1-B); every choice is
>      still there (Random, the search, the name field, the presets, and in More options the generated world), a name
>      the player typed stays, and the page fits at 1536 x 864 and 1920 x 1080. A window made as every bench makes it
>      opens the page as it was, so no bench waits on a globe measure it did not ask for.
>   2. The starting policies, step 2: on a first city (no saved city in any slot nor the autosave of the window's save
>      folder) step 2 opens on None for each of its three questions with nothing staged, and nothing is founded before
>      Start; one press of Start founds the defaults, the city newGame() founds with the same founding (every dial, the
>      protected sectors, the decision log), and so does Enter. Nothing is hidden, a later city's page is the same words,
>      and the page fits, Fine-tune open too, at 1280 x 720 and 1920 x 1080 (this replaces the popup's defaults button,
>      FirstHour.DEFAULTS, which went with the popup).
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
>      list leaves it wholly below the page's view; the tour can always go on: in the least window (1280 x 720 seen, no smaller, on any screen and scale) and windows of
>      1280 x 800, 1366 x 768 and an odd 1470 x 830, with automatic building off and on, every card's controls lie wholly in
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
>      no Continue; with an autosave it follows Load a city; with only a save that cannot be read there
>      is no new player's button and no dead Continue (New city first); pressed with no city open it opens the founding
>      page, and the menu again leaves that; in a city it is under Settings, starts the tour there, and the column fits at
> ... (44 more lines in the source)

**Uses:** [FirstHour](FirstHour.md) (391), [FirstHourBench](FirstHourBench.md) (209), [Game](Game.md) (83), [Alerts](Alerts.md) (35), [GameFiles](GameFiles.md) (33), [Founding](Founding.md) (30), [BuildAdvice](BuildAdvice.md) (17), [CityNeeds](CityNeeds.md) (15), [GovernmentView](GovernmentView.md) (15), [BuildingType](BuildingType.md) (12), [NewGameCheck](NewGameCheck.md) (11), [SaveFileCheck](SaveFileCheck.md) (10), [LeastWindow](LeastWindow.md) (8), [Borrowing](Borrowing.md) (7), [Rollover](Rollover.md) (7), [CityCalendar](CityCalendar.md) (6), [GamePrefs](GamePrefs.md) (4), [DecisionLog](DecisionLog.md) (3), [Inbox](Inbox.md) (3), [SavePaths](SavePaths.md) (3), [SaveFolderClaim](SaveFolderClaim.md) (3), [FoundingName](FoundingName.md) (2), [Sector](Sector.md) (2), [FirstGoal](FirstGoal.md) (2), [SaveHeader](SaveHeader.md) (2), [Notice](Notice.md) (2), [SaveWriter](SaveWriter.md) (2), [Auction](Auction.md) (1), [DebtQuote](DebtQuote.md) (1), [Palette](Palette.md) (1)... and 5 more

## Sections

| line | section |
|---:|---|
| 219 | · 1 |
| 355 | · 2 |
| 483 | · 3 |
| 710 | · 3 (c): the real window |
| 867 | · 4 |
| 981 | · 5 |
| 1641 | · 6 |
| 1928 | · 7 |
| 2116 | · what a city promises, and the saves |
| 2170 | · 8 |
| 2459 | · 9 |
| 2593 | · 10 |
| 2772 | · 11 |
| 2940 | · 12 |
| 3012 | · the fixtures |

## Enum constants

| line | constant | says |
|---:|---|---|
| 2174 | `FirstHourCheck.Held.ENTER` |  |
| 2174 | `FirstHourCheck.Held.ESC` |  |
| 2174 | `FirstHourCheck.Held.RIGHT` |  |
| 2174 | `FirstHourCheck.Held.DOUBLE` |  |
| 2182 | `FirstHourCheck.Change.START` |  |
| 2183 | `FirstHourCheck.Change.FOUND` |  |
| 2184 | `FirstHourCheck.Change.CARD` |  |
| 2185 | `FirstHourCheck.Change.SWITCH` |  |
| 2186 | `FirstHourCheck.Change.LAST` |  |
| 2187 | `FirstHourCheck.Change.SKIP` |  |
| 2188 | `FirstHourCheck.Change.MENU` |  |
| 2189 | `FirstHourCheck.Change.NEW_CITY` |  |
| 2190 | `FirstHourCheck.Change.POLICIES` |  |
| 2191 | `FirstHourCheck.Change.TAKE` |  |
| 2192 | `FirstHourCheck.Change.DECLINE` |  |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 129 | `FirstHourCheck.out` | `System.out` |  |
| 132 | `FirstHourCheck.WINDOWS` | `{ { 1536, 864 }, { 1920, 1080 } }` | The two windows every page must fit (FinancesPanelCheck's). |
| 135 | `FirstHourCheck.WAIT_MS` | `120_000` | The longest a wait for the Earth's data, a spot or a card is given (ms): a bound, never a pause, since each wait ends the moment its condition holds. |
| 138 | `FirstHourCheck.BENCH_QUIET_MS` | `3_000` | How long a bench's founding page is left to show it opens as it was (ms): long enough for the quick start's worker to have answered, were it to run. |
| 146 | `FirstHourCheck.SHORT` | `{ 1536, 540 }` | A window too short for automatic building's card to show at the top of Build: on a screen this size, smaller than the least, which the window then follows (LeastWindow's second rule), its control lies wholly below the... |
| 149 | `FirstHourCheck.LEAST` | `{ LeastWindow.WIDE, LeastWindow.HIGH }` | The least window the game is let be (LeastWindow's: 1080p at 150%, WIN1), where the page is wider than the window and its sides out of it. |
| 152 | `FirstHourCheck.SCREENS` | `{ { 1366, 768, 1 }, { 1920, 1080, 1 }, { 1920, 1080, 1.5 }, { 1920, 1080, 2 }...` | Screens the window's least is checked on, {wide, high, scale} in physical px: 1366 x 768 at 100%, 1920 x 1080 at 100, 150 and 200%, 3840 x 2160 at 200 and 300% (REV-TOUR2 delta 11). |
| 155 | `FirstHourCheck.TASKBAR` | `48` | The taskbar a screen's visual bounds leave out (logical px): Windows 11's. |
| 158 | `FirstHourCheck.FRAME` | `{ 16, 39 }` | A window's frame round its scene, {wide, high} in logical px: Windows' edges and title bar, about. |
| 161 | `FirstHourCheck.ROUNDED` | `{ { 1366, 820, 1.5, 911, 547, 1.5 }, { 1366, 820, 1.5, 1366 / 1.5, 820 / 1.5,...` | A work area of 1366 x 820 px at 150%, {wide, high (physical px), scale, visual wide, high (logical px), the window's scale}: as Windows JavaFX gives it, in whole logical px (547 high, which is 821 px again), and as it... |
| 164 | `FirstHourCheck.MIXED` | `{ 1366, 768 - TASKBAR, 1, 1366, 768 - TASKBAR, 2 }` | A 1366 x 768 screen at 100% under a window still at 200%, as ROUNDED's and the window's scale last: Windows JavaFX rescales a window dragged onto another screen only once more than 60% of it is there (REV-TOUR2 delta ... |
| 167 | `FirstHourCheck.SMALL` | `{ { 1280, 800 }, { 1366, 768 }, { 1470, 830 } }` | Windows a player may shrink the game to above the least, the last an odd one: the tour walked in each and in LEAST by presses alone (REV-TOUR2 delta 10; WIN1: the Steam Deck's 1280 x 800, an old laptop's 1366 x 768, a... |
| 170 | `FirstHourCheck.MENU_LEAST` | `{ 1280, 720 }` | The least window the pause box must fit, with the film control and the tutorial's row. |
| 173 | `FirstHourCheck.FOLD_MONTHS` | `36` | How long the city in that window has stood unbuilt (months): its advice list long enough to put automatic building's card under the fold (REV-TOUR2 2). |
| 177 | `FirstHourCheck.HELD_PRESSES` | `3` | How many presses a held key sends before it is let go, in the fixtures for a key held down (the keyboard's repeat, REV-TOUR2 4). |
| 180 | `FirstHourCheck.MOST_BORROWINGS` | `8` | The most borrowings the fixtures make to bring a city's rating off AAA (REV-TOUR2 12), each four times the last: a bound, the fixture stopping once it is off. |
| 183 | `FirstHourCheck.GOAL_BACK_MS` | `3_000` | The longest the ring is given to go back to the goal card once it is on show again (ms): a bound, the wait ending once it has. |
| 186 | `FirstHourCheck.QUESTIONS` | `List.of("Pensions", "EI", "Food assistance")` | The questions of founding's step 2, in the order drawn (OpeningPoliciesCheck's). |
| 486 | `FirstHourCheck.NO_ALERT` | `new Alerts.View(List.of(), List.of())` | The row with nothing on it: an input of next(), for the steps that stand where no alert does. |
| 489 | `FirstHourCheck.ROW_MONTHS` | `400` | The most months section 3's played city is given for its row to carry SEVERAL_KINDS kinds (the 80's default city, automatic building on, carries fifteen in four hundred). |
| 492 | `FirstHourCheck.SEVERAL_KINDS` | `8` | How many distinct kinds the played city's row must have carried before it is let go: several, so the box names more than one page. |
| 495 | `FirstHourCheck.ROW_LEAST` | `200` | ...and the least months it is played, so the row's kinds change under the box and the player has dismissed the box's warning at least once (every hundred months). |
| 498 | `FirstHourCheck.NEXT_WIDTH` | `FirstHourBench.nextWidth()` | The next step's width the console draws it at (BottomConsole.NEXT_WIDTH), for what the log prints. |
| 501 | `FirstHourCheck.BENCH_MONTHS` | `24` | The months of the real window stepped by hand, a city each. |
| 504 | `FirstHourCheck.PLAYED_MONTHS` | `120` | The months the bench's played city has run before its window opens (it is auto-built: its row carries warnings). |
| 870 | `FirstHourCheck.PICTURES` | `System.getProperty("cbs.tour.pictures")` | Where the pictures go: the folder cbs.tour.pictures names (none: no pictures are written). |
| 984 | `FirstHourCheck.BENEATH` | `List.of(FirstHour.PLAY_CONTROL, FirstHour.GOAL_CONTROL, FirstHour.railControl...` | The central points of the controls pressed beneath the layer, one of which is out of the card and the ring at every card. |
| 988 | `FirstHourCheck.ORDER` | `List.of(FirstHour.BUILD_CARD, FirstHour.INVESTORS_CARD, FirstHour.AUTO_CARD, ...` | The cards in Jerus's order (his picture, 2026-12-13): build, investors, automatic building, borrow, rules, warnings, the rest of the rail, go. |
| 992 | `FirstHourCheck.SERVICE_TYPES` | `Map.of("power", EnumSet.of(BuildingType.ELECTRICITY, BuildingType.WATER), "ro...` | The building types each of the build card's chips names: together they must be every type the city builds itself (BuildAdvice's city categories). |
| 997 | `FirstHourCheck.MOST_MONTHS_TO_AN_ALERT` | `48` | The most months the window plays a founded city for its alert row to carry an alert (the warnings card on the row). |
| 1000 | `FirstHourCheck.MOST_SENTENCES` | `2, MOST_WORDS = 25` | The most a card's words may run to (Jerus: one or two sentences, short). |
| 1931 | `FirstHourCheck.OLD_PHRASES` | `List.of("nobody spare", "none spare", "same structure", "the book:", "no city...` | The phrases TOUR1 took off the screen, found in any label on show (lower-cased). |
| 1934 | `FirstHourCheck.OLD_WORDS` | `List.of("slack", "hoarding", "thin")` | ...the single words, found whole in a label on show (a page's prose may say "nothing" and "something"). |
| 1937 | `FirstHourCheck.OLD_LONE` | `List.of("trust", "capital", "busts", "owed")` | ...and the alert chip's four lone names, found as a whole name in a label of the chip's list. |
| 2202 | `FirstHourCheck.NOT_A_PAIR` | `Map.ofEntries(Map.entry("START/ENTER", "Enter presses the start screen's butt...` | The pairs of the table no player's hands carry across, and why: the key is the change's other way, or does nothing where it would land. |
| 2225 | `FirstHourCheck.INERT` | `Map.of("FOUND/DOUBLE", "the tour's shade", "CARD/DOUBLE", "the tour's shade",...` | The pairs played whose second half lands, at 1536 x 864, on nothing that takes it, so they are not red without the fence: where the second click lands. |
| 2231 | `FirstHourCheck.PLAYED` | `new java.util.LinkedHashSet<>()` | The pairs played, each once, in the order played. |
| 2250 | `FirstHourCheck.WALKS` | `List.of(FirstHourCheck : : clicksWalk, FirstHourCheck : : keysWalk, FirstHour...` |  |
| 2266 | `FirstHourCheck.FOUND_IT` | `"Start the city", NEXT_IT = "Next"` | The founding page's buttons: Start the city founds from the tutorial's one step and from New city's second; Next goes on from New city's first (GLB1-B). |
| 2267 | `FirstHourCheck.RING` | `b -> { double[] r = b.stand().ring(); return r = = null ? null : new double[]...` |  |
| 2275 | `FirstHourCheck.LIT` | `b -> b.enabled(FOUND_IT)` |  |
| 2276 | `FirstHourCheck.NEXT_LIT` | `b -> b.enabled(NEXT_IT)` |  |
| 2277 | `FirstHourCheck.TOUR_ON` | `b -> b.tourUp() & & ! b.offerUp()` |  |
| 2278 | `FirstHourCheck.STEP_TWO` | `b -> b.screen().equals(FirstHourBench.foundingScreen()) & & b.foundingStep() ...` |  |
| 2279 | `FirstHourCheck.OFFER_ON` | `b -> b.tourUp() & & b.offerUp()` |  |
| 2280 | `FirstHourCheck.AT_THE_MAP` | `b -> ! b.tourUp() & & b.screen().equals(FirstHourBench.mapScreen()) & & ! b.r...` |  |
| 2462 | `FirstHourCheck.PLACE` | `"Lon"` | A place the founding search finds on the real Earth. |
| 2596 | `FirstHourCheck.LETTER` | `"A letter to fold"` | The letter section 10 folds open and shut. |
| 2775 | `FirstHourCheck.RETURNS_MS` | `3_000` | How long Quit may keep the window's thread, the writer held, before it is taken to be waiting for the writer (ms). |
| 2778 | `FirstHourCheck.CARD_MS` | `20_000` | The longest a card that follows a save's report is waited for (ms): a refused write gives up after GameFiles' one-second lock wait. |

## Fields (state)

| line | field | says |
|---:|---|---|
| 127 | `static int fails` |  |
| 714 | `int months, tiles, links, fewestLast` |  |
| 715 | `double widest, tallest` |  |
| 716 | `final Map<FirstHour.Step, Integer> steps` |  |
| 717 | `final List<String> said` |  |
| 2175 | `final String words` |  |
| 2176 | `final KeyCode key` |  |
| 2193 | `final String words` |  |
| 2237 | `static String unfenced` | The pair played with the fence let down before its second half, its walk ending there: the mutation that shows each pair red before the fence. |
| 2240 | `static boolean redUnfenced` | Whether the pair played unfenced went red. |
| 3014 | `static int used` |  |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 125 | 2917 | **type** `public class FirstHourCheck` | TOUR1's harness: the first hour's pages in the real window on scratch cities - the founding screen's quick start, the founding's second step (the starting policies), the advice box's next step, and the tutorial: its o... |
| 188 | 1 | `private FirstHourCheck()` |  |
| 190 | 28 | `public static void main(String[] args) throws Exception` |  |

### 1 (lines 219-354)

| line | len | member | says |
|---:|---:|---|---|
| 221 | 65 | `static void quickStart() throws Exception` |  |
| 288 | 15 | `static void choicesStay(String at, FirstHourBench b) throws Exception` | Every choice the page had before is still on it, on the quick start's page. |
| 305 | 34 | `static void choicesWork() throws Exception` | What the choices do on the quick start's page: Random names the city, a typed name stays, the generated world founds as it did. |
| 341 | 13 | `static void asBenchesOpenIt() throws Exception` | A window made as every bench makes it opens the founding page as it was: no spot, no name, nothing measured. |

### 2 (lines 355-482)

| line | len | member | says |
|---:|---:|---|---|
| 357 | 44 | `static void defaultsButton() throws Exception` |  |
| 403 | 9 | `static void toStepTwo(FirstHourBench b) throws Exception` | New city pressed on the main screen, the Earth known, Random pressed, Next lit and pressed: step 2 of a founding, as a player gets there. |
| 417 | 4 | `static void letTheCityGo(FirstHourBench b) throws Exception` | New city over a city whose autosave is its only copy asks first since SVS1 (DS-SAVE finding 7); the player here lets it go, Replace it, as toFounding's does (GLB1-B: these fixtures found from a city that is open). |
| 423 | 4 | `static void startAndWait(FirstHourBench b) throws Exception` | Start the city pressed on step 2, and the dive into the spot waited out: the city's map. |
| 429 | 28 | `static void enterOnStepTwo() throws Exception` | Enter on a first city's step 2, nothing answered, starts the city as it was founded: the key Enter pressed once on each step. |
| 459 | 23 | `static void laterCity(List<String> firstWords) throws Exception` | A city that is not the first: step 2 is the same page (nothing on it asks whether a city was saved before). |

### 3 (lines 483-709)

| line | len | member | says |
|---:|---:|---|---|
| 506 | 6 | `static void nextStep() throws Exception` |  |
| 514 | 5 | `static Game founded(String label, int months) throws Exception` | A city founded as a player founds one (the defaults, nothing staged), then so many months on its own: unbuilt, unborrowed, no decision, the automatic building off. |
| 521 | 1 | `static boolean borrowed(Game g) throws Exception` | A real borrowing through the model's own issue path (Borrowing.issue, as the Borrow page's button books it): whether the paper was issued. |
| 524 | 7 | `static boolean borrowed(Game g, double times) throws Exception` | A real borrowing of so many times the least the Borrow page takes, through the same issue path: whether the paper was issued. |
| 533 | 5 | `static FirstHour.Next next(Game g, Alerts.View row, boolean running, FirstHour.Step...seen)` | What next() names for a city, its row, the clock and the steps seen. |
| 539 | 3 | `static boolean names(FirstHour.Next n, FirstHour.Step step, String words)` |  |
| 544 | 77 | `static void theSequence() throws Exception` | (a) The first hour's sequence, in the model, without the toolkit. |
| 623 | 61 | `static void everyWarningNamesItsPage() throws Exception` | (b) A city played month by month: every month the row has an alert with a page, the box names the first such alert's own page. |
| 685 | 4 | `static Alerts.Alert firstWithAPage(Alerts.View row)` |  |
| 691 | 18 | `static void checkMonth(Game g, Alerts.View row, Alerts.Alert first, List<String> wrong)` | One month of (b): next() against the row, with the clock either way and nothing or everything seen. |

### 3 (c): the real window (lines 710-866)

| line | len | member | says |
|---:|---:|---|---|
| 713 | 6 | **type** `static final class Tally` | What a run of months on the bench read of the advice box. |
| 720 | 11 | `static void onTheBench() throws Exception` |  |
| 736 | 60 | `static void foundedOnTheBench(String at, double[] size) throws Exception` | A city founded in the window as a player founds it: PLAY at the founding month, then each step by its click (the clock run at its slowest, so no month lands on the way), then 24 months by hand. |
| 798 | 28 | `static void playedOnTheBench(String at, double[] size, Game played) throws Exception` | A city played before the window opened, with a row of warnings: 24 months by hand, then a click on a warning. |
| 828 | 23 | `static void adviceNow(FirstHourBench b, Tally t, String when) throws Exception` | One month of the console, as the player reads it. |
| 852 | 10 | `static void report(String what, Tally t)` |  |
| 863 | 3 | `static String first(List<String> list)` |  |

### 4 (lines 867-980)

| line | len | member | says |
|---:|---:|---|---|
| 873 | 1 | **type** `record Books(int month, double cash, String buildings)` | A city's month, money and buildings, for "the same city" between two moments. |
| 875 | 1 | `static Books books(Game g)` |  |
| 878 | 3 | `static void foundAndStart(FirstHourBench b, Founding f) throws Exception` | A city founded in this window as the founding page's last step founds it (UserInterface.foundCity opens the city itself since GLB1-B). |
| 883 | 4 | `static void picture(FirstHourBench b, String name, double[] size) throws Exception` | A picture of the window as it stands, where cbs.tour.pictures says: its name says what it is and at what size. |
| 888 | 55 | `static void offered() throws Exception` |  |
| 945 | 12 | `static void againAtEveryFounding(Founding f, FirstHourBench b, Game game) throws Exception` | A second city founded in the same player's window is offered it again: asked at every founding. |
| 959 | 21 | `static void savesAreNotOffered(Founding f) throws Exception` | A save loaded (the Load page's own load, and Continue) is never offered the tutorial. |

### 5 (lines 981-1640)

| line | len | member | says |
|---:|---:|---|---|
| 1002 | 3 | `static boolean inside(double[] box, double[] win, double margin)` |  |
| 1006 | 6 | `static boolean overlap(double[] a, double[] b)` |  |
| 1014 | 4 | `static boolean holds(double[] outer, double[] inner, double pad)` | Whether the outer box holds the inner one with at least this much to spare on every side. |
| 1020 | 3 | `static boolean centred(double[] card, double[] win)` | Whether the card stands in the middle of the window. |
| 1025 | 1 | `static int sentences(String s)` | How many sentences: each ends at a full stop, a question or an exclamation mark followed by a space or the end. |
| 1027 | 1 | `static int wordCount(String s)` |  |
| 1029 | 109 | `static void cards() throws Exception` |  |
| 1143 | 20 | `static void belowTheFold() throws Exception` | Automatic building's control wholly below Build's view when its card comes up: a short window over a city whose advice list is long, its unbuilt years asking for every work. |
| 1165 | 43 | `static void missingControl() throws Exception` | A control the window cannot show: the card stands in the middle with its words, and Next goes on, so a player is never stuck. |
| 1210 | 40 | `static void walkTheCards(double[] size) throws Exception` | Every card of the tour, by its main button, on a city founded in a window of this size. |
| 1252 | 35 | `static FirstHourBench.Stand cardStands(String at, FirstHourBench b, Game g, int i, int n, FirstHour.Card s, String page) throws...` | What the card on show stands on, as the window draws it. |
| 1289 | 11 | `static List<String> bodyOf(FirstHourBench b, FirstHour.Card s) throws Exception` | The words a card's body must show, one to a label, in the order drawn. |
| 1302 | 26 | `static void nothingBeneath(String who, FirstHourBench b, Game g, FirstHourBench.Stand st, String page) throws Exception` | Space, a press on a control of the page beneath and the wheel over it, with the card on show: nothing changes. |
| 1329 | 4 | `private static boolean inCard(FirstHourBench.Stand st, double[] point)` |  |
| 1335 | 23 | `static void warningsOfAPlayedCity() throws Exception` | The warnings card on a city whose alert row has alerts: it stands on the row, and shows the city's own first three as the row words them. |
| 1360 | 44 | `static void resizedWalk() throws Exception` | A press on the highlighted control does what the main button does, and the control is not pressed; and a resize puts the card again, wherever the window goes. |
| 1412 | 60 | `static void smallWindows(FirstHourBench b, Game g) throws Exception` | The tour can always go on, the check of REV-TOUR2 delta 10: walked by presses alone in LEAST and each of SMALL's windows, from its first card in both of automatic building's states, set afresh for each. |
| 1480 | 62 | `static void leastWindow(FirstHourBench b) throws Exception` | The window's least (REV-TOUR2 delta 11, 12): LeastWindow.least over SCREENS and ROUNDED, the scene LEAST with the frame round it where a screen's work area holds it, else nearly all that area, never past it in logical... |
| 1544 | 3 | `static String fmt(double v)` | A length as it reads: whole where it is whole, else to two places. |
| 1549 | 4 | `static double[] middleOf(double[] ring)` | The middle of a ring's opening a card never covers where a place leaves it free: FirstHourBench.pressRoom() square round its centre, or the opening where smaller. |
| 1555 | 5 | `static boolean coversMiddle(double[] card, double[] ring)` | Whether a card's box covers any of the middle of a ring's opening (FirstHourBench.pressRoom() square, or the opening where smaller). |
| 1566 | 65 | `static void theSwitch() throws Exception` | Automatic building's card carries the real switch: "Turn it on" turns it on as Build's switch does (AutoBuilder.setOn, a decision in the log) and moves on; "I'll build it myself" and Right move on and leave it off; th... |
| 1633 | 7 | `static void toTheSwitch(FirstHourBench b) throws Exception` | The tour from the menu, on to automatic building's card. |

### 6 (lines 1641-1927)

| line | len | member | says |
|---:|---:|---|---|
| 1643 | 7 | `static void leavesNothing() throws Exception` |  |
| 1655 | 35 | `static void leaves(boolean finish) throws Exception` | The tour over a city founded and paused: finished by the last card's button, or skipped at a middle card by the ×. |
| 1696 | 41 | `static void startedOverPages() throws Exception` | The tour begun over a page the player chose (REV-TOUR2 1, 8): over Build > Education its cards open Build on its Overview, where their controls are, and ring them, and Skip tour puts Build back on Education; over Fina... |
| 1739 | 59 | `static void theClock() throws Exception` | The clock: skipped, running at a speed other than 1x runs again at it and paused stays paused; finished, it runs at the speed it had. |
| 1800 | 127 | `static void theMenu() throws Exception` | The main menu's Tutorial, a row of its column (TOUR2): a new player's first button, a row on the globe and in the pause box; it fits, and opens the tour. |

### 7 (lines 1928-2115)

| line | len | member | says |
|---:|---:|---|---|
| 1940 | 12 | `static List<String> oldWordsIn(List<String> labels)` | The old words found in these labels on show, each as it was found: none where TOUR1 took them all off. |
| 1954 | 8 | `static List<String> workLine(Game g)` | What the OUT OF WORK tile's line says for this city, in the wide form and the narrow: none where the line is something else (the count of people, jobs going unfilled). |
| 1964 | 4 | `static boolean showsAny(List<String> words, List<String> options)` | Whether any label on show is one of these (the longest wording that fits is drawn, so any one is the label). |
| 1970 | 39 | `static void labelsByBuilders() throws Exception` | The labels as the model and the screens' own builders have them: held through the constants, with no window (where the bench cannot cause the label, the window's checks below leave it to these). |
| 2010 | 9 | `static void labels() throws Exception` |  |
| 2021 | 10 | `static void labelsFit(String at, FirstHourBench b) throws Exception` | The checks every state's window has: the old words nowhere on show, and the strip, the console and the page whole. |
| 2033 | 33 | `static void labelsFounded(String at, double[] size) throws Exception` | A city founded as a player founds one: the strip's first-rate figure, the line under OUT OF WORK, and the console's debt link, OWED and rollover. |
| 2072 | 37 | `static void labelsSecondYear(String at, double[] size) throws Exception` | A city in its second year and in debt (twelve months of output, not twenty-four), drawn first as it is - the GDP tile's second-year line, the console's debt link counting the paper - and then with its wealth past five... |
| 2111 | 4 | `static void sameSave(String label, com.google.gson.JsonElement before, Game after) throws Exception` | One city's save before and after the tour, apart from each write's metadata. |

### what a city promises, and the saves (lines 2116-2169)

| line | len | member | says |
|---:|---:|---|---|
| 2119 | 5 | `static List<Double> dials(Game g)` | Every dial the popup reads, in its order. |
| 2126 | 3 | `static List<String> protectedSectors(Game g)` | The sectors protected, by key. |
| 2131 | 3 | `static List<String> decisions(Game g)` | The decision log, a line an entry. |
| 2135 | 1 | `static String what(Game g)` |  |
| 2137 | 3 | `static boolean promisesNothing(Game g)` |  |
| 2142 | 4 | `static void sameBooks(String label, Game one, Game two)` | Two cities' tax policy (every dial the popup reads), protected sectors and decision log, the same. |
| 2148 | 16 | `static void sameCity(String label, Game one, Game two) throws Exception` | Independent foundings' saves, apart from their identities and each write's metadata. |
| 2165 | 4 | `static String firstOff(List<String> a, List<String> b)` |  |

### 8 (lines 2170-2458)

| line | len | member | says |
|---:|---:|---|---|
| 2173 | 6 | **type** `enum Held` | What carries across a change of screen (REV-TOUR2 delta 3): a key held down, whose repeats come after the change, and a double-click, whose second click does. |
| 2177 | 1 | `Held(String words, KeyCode key)` _(in FirstHourCheck.Held)_ |  |
| 2181 | 15 | **type** `enum Change` | Every change of screen on the tutorial's path, in its order: the start screen's, the founding page's, the cards', the city menu's, and New city's. |
| 2194 | 1 | `Change(String words)` _(in FirstHourCheck.Change)_ |  |
| 2243 | 3 | **type** `static final class Unfenced extends RuntimeException` | Thrown once the unfenced pair is played: its walk goes no further. |
| 2244 | 1 | `Unfenced()` _(in FirstHourCheck.Unfenced)_ |  |
| 2248 | 1 | **type** `interface Walk` | A window walking part of the tutorial's path, its pairs in order. |
| 2248 | 1 | `void run() throws Exception` _(in FirstHourCheck.Walk)_ |  |
| 2253 | 1 | **type** `interface Target` | Where a change's own control is in the scene, for its click: null where it is not on show. |
| 2253 | 1 | `double[] at(FirstHourBench b) throws Exception` _(in FirstHourCheck.Target)_ |  |
| 2256 | 1 | **type** `interface Ready` | What the window has once the change is made, and must: the founding page lit, the tour up on its card, step 2, the offer, the map. |
| 2256 | 1 | `boolean now(FirstHourBench b) throws Exception` _(in FirstHourCheck.Ready)_ |  |
| 2258 | 6 | `static Target button(String...words)` |  |
| 2270 | 5 | `static double[][] ringPoints(double[] r)` | A ring's box (x, y, width, height, as stand().ring() gives it) at nine points: its middle, its four sides 1 px in, on the line, and its four corners 2 px in. |
| 2292 | 30 | `static void theFence() throws Exception` | The input fence (REV-TOUR2 delta 3): every change of screen on the tutorial's path against a held Enter, a held Esc, a held Right and a double-click, on three windows that walk the path. |
| 2324 | 17 | `static void clicksWalk() throws Exception` | The tutorial from the start screen by double-clicks and Enter, the switch, and Right off the last card. |
| 2347 | 28 | `static void keysWalk() throws Exception` | Keys held through clicks: Esc through the start screen's button, Right through Found and the menu's Tutorial, Enter through it; Esc off a card, a double-click on Skip tour and on Tutorial over Build's panel; Enter off... |
| 2377 | 33 | `static void newCityWalk() throws Exception` | Double-clicks on Start and Next, and on the last ring's Play; then New city, its two steps and the offer, by every input. |
| 2417 | 31 | `static void pair(FirstHourBench b, Change change, Held in, Target target, Ready ready) throws Exception` | One pair: the change made by the input's first half, then its second half on what came; the window as the change left it. |
| 2450 | 8 | `static void toLastCard(FirstHourBench b, Game g) throws Exception` | The tour walked on to its last card, past automatic building's by I'll build it myself where it is off. |

### 9 (lines 2459-2592)

| line | len | member | says |
|---:|---:|---|---|
| 2465 | 4 | `static void held(FirstHourBench b, KeyCode k) throws Exception` | A key held down: pressed, its repeats, then let go. |
| 2471 | 11 | `static void toFirstCard(FirstHourBench b) throws Exception` | The tutorial on its first card: through Found where the founding page is lit, else skipped and replayed from the menu. |
| 2484 | 108 | `static void theFenceReads() throws Exception` | One window walked through each change no screen announces, and each button the window's account of the pointer could get wrong (REV-TOUR2 delta 4). |

### 10 (lines 2593-2771)

| line | len | member | says |
|---:|---:|---|---|
| 2599 | 150 | `static void theTwoRules(FirstHourBench b, Game g) throws Exception` | Section 10 on section 9's window, its city founded and its tour done (REV-TOUR2 delta 5: one fixture to a finding, each red on ce3ffed01). |
| 2755 | 10 | `static void toFounding(FirstHourBench b) throws Exception` | The tour left (skipped, where it is up), the menu opened and New city pressed: the founding page, its Next lit. |
| 2767 | 4 | `static void toOffer(FirstHourBench b, boolean leaveTour) throws Exception` | A city founded (the founding page's last step), so the offer is up; the tour on show left first (skipped) where told. |

### 11 (lines 2772-2939)

| line | len | member | says |
|---:|---:|---|---|
| 2787 | 152 | `static void theExitThatCannotSave() throws Exception` | 11 (SVS1 REV #1, #11, #15, #17; round 2 #4, #9). |

### 12 (lines 2940-3011)

| line | len | member | says |
|---:|---:|---|---|
| 2948 | 20 | `static void theSecondCopysWindow() throws Exception` | 12 (SVS1 REV round 2 #8). |
| 2970 | 13 | `static Map<String, String> slotBytes(GameFiles files, int slot) throws Exception` | (SVS1 REV round 2 #4) Every file of numbered slot {@code slot} under the saves folder, its backups and journals with it, but its locks: name to bytes' hash. |
| 2985 | 3 | `static void cancelCard(FirstHourBench b) throws Exception` | The card up, if any, cancelled. |
| 2990 | 21 | `static java.util.concurrent.CountDownLatch holdSlot(GameFiles files, int slot) throws Exception` | Another thread holding numbered slot {@code slot}'s in-JVM write lock (slot 0 the autosave's) until the latch returned is counted down. |

### the fixtures (lines 3012-3041)

| line | len | member | says |
|---:|---:|---|---|
| 3017 | 3 | `static Game game(String label)` | A city on its own scratch folder: never one of the real saves. |
| 3022 | 6 | `static FirstHourBench bench(Game g, boolean launched, double[] size) throws Exception` | The real window on a city, launched as a player's or as every bench makes it, at a size. |
| 3029 | 5 | `static<T> T quietly(java.util.concurrent.Callable<T> c) throws Exception` |  |
| 3035 | 1 | `static void check(String label, boolean ok)` |  |
| 3037 | 4 | `static void check(String label, boolean ok, String detail)` |  |

