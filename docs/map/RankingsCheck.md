# RankingsCheck.java - 2,124 lines · 61 methods · 13 constants · harnesses

`ham/citybuildersim/RankingsCheck.java` - generated 2026-12-19 by CodeMap; line numbers are as of that run.

> The Rankings board held to what it promises (batch LB2; the project's spec-leaderboards.md 3, 4, 6 and 9):
> Rankings' pivot and display, its two boards, its ranking, its sentence and lock, and CityMeasures' reading
> of the city's history.
> 
> WHY. A board that ranks a city's GDP beside Japan's has three ways to be quietly wrong that no screen would
> show: a Money toggle that reorders the table (a city passing a nation by changing the unit it is shown in),
> a city's own figure that does not come back to the figure the rest of the game shows, and a nation of the
> city's own world whose row is not the figure Nations gives for that month. Each is an identity, and the rest
> is the rules a rank is read by (lower is better ranks ascending, ties share, a place with no figure is no
> row, never 0) and the sentence that names what is on screen. A city measure whose unit is wrong by a factor
> of a thousand (the model counts money in thousands) would put the city a thousand times poorer than Japan, so
> its figures are held to the history's own reader times the named factor.
> 
> THE DATA. world-2025.json in the resources, and the nations of the world file: the fixture's twelve
> (WorldData.FIXTURE) unless -Dcbs.world names the full world-1.bin, which gives all 196 nations; a line says
> which. The live city is a scratch city (GameFiles.scratch) played to month 40 by the playtest's own probe.
> 
> What this has to prove:
>   1. THE PIVOT'S IDENTITIES: the city's own figure in its own money is X under this month's rate and PPP, and X
>      at founding's prices under Constant (a wage, which has no constant series, X); the order of a board is the
>      same in the city's money, game US$ and real US$, on both boards.
>   2. AT FOUNDING A GAME US$ IS THE BRIDGE'S WORTH OF REAL US$ (D1, EP1): a fresh city's game dollar price level is 1, and every row of
>      every money measure in real US$ is RealDollar.BRIDGE times the same row in game US$ (28.4 from 1900: a founding dollar is a 1900 dollar);
>      a played city's is more than that.
>   3. CONSTANT HOLDS A STEADY REAL FIGURE WHILE ITS RATE MOVES: the same figures at another rate and price
>      level are the same US$ of 2015 under Constant, and not under this month's rate.
>   4. YOUR WORLD'S ROWS EQUAL NATIONS' FIGURES FOR THE MONTH: people, output, inflation, growth, area and
>      density of every nation, on both paths at two years; Historical's equal the world file to 2025; a region is
>      its nation's times its share; the board ranks exactly the ten measures D15 names.
>   5. LOWER IS BETTER RANKS ASCENDING: a DOWN measure's first row has the least value, an UP's and a NONE's the most.
>   6. TIES SHARE A RANK: equal values share one, the next rank skips, the tie is by name.
>   7. A PLACE WITH NO FIGURE IS OFF, NEVER 0: and a measure nothing real publishes has the city alone.
>   8. THE REAL ROWS' PIVOT: current US$ times CPI-U 2015 over the figure's year, the .k and .ppp figures, and
>      household spending and wages by gdp.k and gdp.ppp over gdp.
>   9. AROUND YOU AND YOUR SIZE: the top three and the city with six either side, the places within ten times its people.
>  10. THE CITY'S MEASURES FROM HISTORY: a year of the history's own reader times the named factor, the rules
>      of a short city, a folded history and the life table.
>  11. THE LOCK AND THE SENTENCE: Prices locked where it must be, and the opening sentence names what is on screen.
> 
> LB3, YOUR SAVED CITIES. The fixture is the live city saved to a scratch folder (GameFiles.scratch, never the real save folder) at its
> month, played on a year and saved, then reformed by a factor of 100 and saved again: three slots, one city at three points.
>  12. READING THE SLOTS: slot 0 is written and left out, an empty slot is off, a save from an older build, a newer one, a damaged
>      one and one with no history are off and counted, every file's bytes and modified time are as they were after a read, and a
>      second refresh with nothing changed reuses every slot while one re-saved slot alone is read again.
>  13. PRICES MOVES ONLY SAVED ROWS, NEVER UNDER REAL US$: per year against static changes no other row; under real US$ and
>      under Constant, or for a measure that is not money, it changes nothing; in game US$ a saved city's figure is its own
>      year's (X over its rate) per year and its real figure at this city's prices static; static boards keep one order in the
>      three moneys; the sentence and the drawer name and open a saved city.
>  14. A REFORM LEAVES EVERY RANK: the same city saved before and after a reform by 100 ranks alike, on both boards, in every money,
>      Prices and Convert, for every measure, its values equal to 1e-9; side by side on one board the two share a rank (Rankings.TIE).
>  15. AT YOUR AGE EQUALS THE HISTORY FILE'S MONTH: a saved city older than the age has the figures, rate, parity and price level
>      of its history file at that month; one younger is no row and is listed as stopped, with its last month.
>  16. THE RANK LINE: one point for each December the city has a figure for, the last one the board's own rank for the city at that
>      December, and neither Your world nor the saved cities play any part.
>  17. THE SLIM HISTORY EQUALS THE FULL ONE: a slot keeps only the series the measures read, and the measures from it are the
>      full history's, figure for figure, at every month; the game dollar's price level is recorded each month and the reform
>      does not touch it.
>  18. CITYMEASURES.AT: at the last month it is of(); at the first month it was asked it is what of() said then, however far the
>      city has played since; a month the history never reached or no longer holds as a month has no figures; Extras.UNKNOWN
>      leaves out exactly what needs the land and the bands.
> ... (35 more lines in the source)

**Uses:** [Rankings](Rankings.md) (258), [CityMeasures](CityMeasures.md) (115), [SavedCities](SavedCities.md) (114), [WorldMeasures](WorldMeasures.md) (72), [Money](Money.md) (67), [Settings](Settings.md) (44), [Nations](Nations.md) (37), [HistorySave](HistorySave.md) (35), [GameFiles](GameFiles.md) (31), [Game](Game.md) (11), [AgeBand](AgeBand.md) (11), [WorldData](WorldData.md) (9), [RealDollar](RealDollar.md) (9), [CityCalendar](CityCalendar.md) (8), [LongPlaytest](LongPlaytest.md) (7), [WorldMeasuresCheck](WorldMeasuresCheck.md) (6), [RankingsBench](RankingsBench.md) (5), [GameVersion](GameVersion.md) (4), [WorldDataCheck](WorldDataCheck.md) (3), [RendererBench](RendererBench.md) (3), [YearBook](YearBook.md) (2), [LandManager](LandManager.md) (2), [GamePrefs](GamePrefs.md) (2), [FollowBench](FollowBench.md) (2), [ForeignAccounts](ForeignAccounts.md) (1), [FrameBench](FrameBench.md) (1), [BuildingManager](BuildingManager.md) (1), [BuildingsStacks](BuildingsStacks.md) (1), [MoneyPagesCheck](MoneyPagesCheck.md) (1)

## Sections

| line | section |
|---:|---|
| 310 | 1. THE PIVOT'S IDENTITIES |
| 362 | 2. AT FOUNDING A GAME US$ IS THE BRIDGE'S WORTH OF REAL US$ (D1, EP1) |
| 406 | 3. CONSTANT HOLDS A STEADY REAL FIGURE WHILE ITS RATE MOVES |
| 430 | 4. YOUR WORLD'S ROWS EQUAL NATIONS' FIGURES FOR THE MONTH |
| 539 | 5. LOWER IS BETTER RANKS ASCENDING |
| 571 | 6. TIES SHARE A RANK |
| 610 | 7. A PLACE WITH NO FIGURE IS OFF, NEVER 0 |
| 683 | 8. THE REAL ROWS' PIVOT |
| 749 | 9. AROUND YOU AND YOUR SIZE |
| 798 | 10. THE CITY'S MEASURES FROM HISTORY |
| 907 | 11. THE LOCK AND THE SENTENCE |
| 949 | LB3: YOUR SAVED CITIES. THE FIXTURE AND ITS HELPERS |
| 1062 | 12. READING THE SLOTS |
| 1128 | 13. PRICES MOVES ONLY SAVED ROWS, NEVER UNDER REAL US$ |
| 1254 | 14. A REFORM LEAVES EVERY RANK |
| 1302 | 15. AT YOUR AGE EQUALS THE HISTORY FILE'S MONTH |
| 1351 | 16. THE RANK LINE |
| 1433 | 17. THE SLIM HISTORY EQUALS THE FULL ONE |
| 1496 | 18. CITYMEASURES.AT |
| 1538 | 19. THE CITY IN PLAY, AS SAVED (LB4) |
| 1600 | 20. THE PACKED READ OF A SAVED HISTORY (LB4) |
| 1671 | 21. THE STAMP FOLLOWS EACH FILE OF A SLOT (LB5) |
| 1766 | 22. A SLOT WHOSE HEADER AND HISTORY SAY TWO MONTHS KEEPS ITS LAST WHOLE CITY (LB5-B) |
| 1844 | 23. THE PANEL (UX23, mockup 9) |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 143 | `RankingsCheck.out` | `System.out` | Where the harness prints: the console. |
| 146 | `RankingsCheck.SEED` | `7_001` | The seed of the nations' paths. |
| 149 | `RankingsCheck.LIVE_MONTH` | `40` | The month the live city is played to: over the two years real growth needs. |
| 152 | `RankingsCheck.TOLERANCE` | `1e-9` | How near two figures that should be one are: relative to the larger, with 1e-9 a floor. |
| 155 | `RankingsCheck.SHORT_YEAR` | `6` | The short year section 10 reads the city's measures at: the history's sixth month, half a year scaled to one. |
| 158 | `RankingsCheck.YEAR_HISTORY` | `2012, YEAR_RULE = 2050` | The years Your world is read at: one inside the world file's history, one the game's rule makes. |
| 161 | `RankingsCheck.MONEY` | `List.of("gdp", "gdp_pp", "hh_spend_pp", "avg_wage", "min_wage")` | The money measures of the file, and the ones Your world ranks of them. |
| 164 | `RankingsCheck.ABSENT` | `Set.of("participation", "tertiary", "yield_10y", "debt_foreign", "interest_re...` | The measures the brief leaves absent from the city, each for a reason CityMeasures' javadoc gives. |
| 168 | `RankingsCheck.CORE` | `List.of("gdp", "gdp_pp", "growth_real", "hh_spend_pp", "investment", "gov_spe...` | What a city of a few years has: every one of these is in its figures. |
| 970 | `RankingsCheck.LB3_FACTOR` | `100` |  |
| 1855 | `RankingsCheck.WINDOWS` | `{ { 1920, 1080 }, { 1536, 864 } }` | The study's window and the laptop's (1920 x 1080 at Windows' 125%), in the toolkit's pixels. |
| 1858 | `RankingsCheck.PANEL_MONTHS` | `14, PANEL_MOST = 60` | How many months the young town has had at the least, and at the most while a year of prices is still to come (PriceIndex.hasRate()). |
| 1861 | `RankingsCheck.FAULTS_SHOWN` | `4` | How many of a page's faults a failing line prints. |

## Fields (state)

| line | field | says |
|---:|---|---|
| 141 | `static int fails` |  |
| 182 | `int n, bad` |  |
| 183 | `String first` |  |
| 960 | `Game game` |  |
| 961 | `GameFiles files` |  |
| 962 | `boolean reformed` |  |
| 963 | `int youngLast, oldLast` |  |
| 964 | `Rankings.City before, after` |  |
| 965 | `CityMeasures.Extras youngExtras` |  |
| 966 | `Map<String, CityMeasures.Figure> youngReplayed` |  |
| 967 | `SavedCities snapshot` |  |
| 1863 | `static RankingsBench bench` |  |
| 1864 | `static Game panelGame` |  |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 139 | 1986 | **type** `public class RankingsCheck` | The Rankings board held to what it promises (batch LB2; the project's spec-leaderboards.md 3, 4, 6 and 9): Rankings' pivot and display, its two boards, its ranking, its sentence and lock, and CityMeasures' reading of ... |
| 175 | 4 | `static void check(String label, boolean ok)` | Prints a label and OK or FAIL; the exit code is the count of FAILs. |
| 181 | 12 | **type** `static final class Tally` | A check over many things, that says how many there were and the first that was wrong. |
| 185 | 7 | `void see(boolean ok, Supplier<String> what)` _(in RankingsCheck.Tally)_ |  |
| 194 | 6 | `static void tally(String label, Tally t)` |  |
| 201 | 3 | `static boolean near(double a, double b)` |  |
| 205 | 3 | `static Settings set(Board board, Money money, Convert convert)` |  |
| 210 | 3 | `static Row cityRow(Table t)` | The city's row of a table, null when it is off. |
| 215 | 3 | `static Rankings.City at(Rankings.City c, int year)` | The city at a year of its calendar, everything else as it is. |
| 220 | 3 | `static Rankings.City moved(Rankings.City c, double fx, double parity, double usPrices)` | The city with another rate, parity and price level, and its figures as they were. |
| 225 | 3 | `static Rankings.City with(Rankings.City c, Map<String, CityMeasures.Figure> figures)` | The city with other figures. |
| 229 | 3 | `static List<String> ids(Table t)` |  |
| 233 | 5 | `static Map<String, Row> byId(Table t)` |  |
| 239 | 3 | `static PrintStream nothing()` |  |
| 243 | 66 | `public static void main(String[] args) throws Exception` |  |

### 1. THE PIVOT'S IDENTITIES (lines 310-361)

| line | len | member | says |
|---:|---:|---|---|
| 314 | 47 | `static void thePivot(WorldMeasures wm, Nations nations, Rankings.City live)` |  |

### 2. AT FOUNDING A GAME US$ IS THE BRIDGE'S WORTH OF REAL US$ (D1, EP1) (lines 362-405)

| line | len | member | says |
|---:|---:|---|---|
| 366 | 29 | `static void atFounding(WorldMeasures wm, Nations nations, Rankings.City live, Rankings.City founded)` |  |
| 397 | 8 | `static void sameRows(Tally t, Table a, Table b, String what)` | Whether two tables of one measure have the same rows and each row's shown figure the same, to the digit. |

### 3. CONSTANT HOLDS A STEADY REAL FIGURE WHILE ITS RATE MOVES (lines 406-429)

| line | len | member | says |
|---:|---:|---|---|
| 410 | 19 | `static void theConstant(WorldMeasures wm, Nations nations, Rankings.City live)` |  |

### 4. YOUR WORLD'S ROWS EQUAL NATIONS' FIGURES FOR THE MONTH (lines 430-538)

| line | len | member | says |
|---:|---:|---|---|
| 434 | 104 | `static void yourWorld(WorldMeasures wm, WorldData data, Nations historical, Nations random, Rankings.City live)` |  |

### 5. LOWER IS BETTER RANKS ASCENDING (lines 539-570)

| line | len | member | says |
|---:|---:|---|---|
| 543 | 27 | `static void theOrder(WorldMeasures wm, Nations nations, Rankings.City live)` |  |

### 6. TIES SHARE A RANK (lines 571-609)

| line | len | member | says |
|---:|---:|---|---|
| 575 | 34 | `static void theTies(WorldMeasures wm, Nations nations, Rankings.City live) throws IOException` |  |

### 7. A PLACE WITH NO FIGURE IS OFF, NEVER 0 (lines 610-682)

| line | len | member | says |
|---:|---:|---|---|
| 614 | 68 | `static void theMissing(WorldMeasures wm, Nations nations, Rankings.City live) throws IOException` |  |

### 8. THE REAL ROWS' PIVOT (lines 683-748)

| line | len | member | says |
|---:|---:|---|---|
| 687 | 61 | `static void theRealPivot(WorldMeasures wm, Nations nations, Rankings.City live)` |  |

### 9. AROUND YOU AND YOUR SIZE (lines 749-797)

| line | len | member | says |
|---:|---:|---|---|
| 753 | 44 | `static void theWindows(WorldMeasures wm, Nations nations, Rankings.City live)` |  |

### 10. THE CITY'S MEASURES FROM HISTORY (lines 798-906)

| line | len | member | says |
|---:|---:|---|---|
| 802 | 93 | `static void theCity(WorldMeasures wm, Game g, Rankings.City live)` |  |
| 897 | 9 | `static double constantSeries(String name)` | A history by hand: every series the same every month, but the price index (1), the people and the bands' deaths (so that a life table has them). |

### 11. THE LOCK AND THE SENTENCE (lines 907-948)

| line | len | member | says |
|---:|---:|---|---|
| 911 | 37 | `static void theLockAndSentence(WorldMeasures wm, Nations nations, Rankings.City live)` |  |

### LB3: YOUR SAVED CITIES. THE FIXTURE AND ITS HELPERS (lines 949-1061)

| line | len | member | says |
|---:|---:|---|---|
| 959 | 10 | **type** `static final class Saves` | The live city saved three times to its own scratch folder: slot 1 at its month, slot 2 a year on, slot 3 the same month as slot 2 after a reform by 100. |
| 972 | 18 | `static Saves makeSaves(Game g, Rankings.City live)` |  |
| 991 | 9 | `static void quietly(Runnable work)` |  |
| 1001 | 3 | `static int lastMonth(HistorySave h)` |  |
| 1006 | 5 | `static CityMeasures.Extras liveExtras(Game g)` | What Rankings.City.of(Game) gives CityMeasures for the live city: its land, its bands and the wage floor in today's money. |
| 1013 | 5 | `static List<Rankings.Saved> only(List<Rankings.Saved> all, int...slots)` | The saved cities of these slots, in the order the slots are named. |
| 1020 | 7 | `static HistorySave fullHistory(GameFiles files, int slot) throws IOException` | A slot's history file read whole, as Game.loadHistory reads it. |
| 1029 | 3 | `static boolean same(Map<String, CityMeasures.Figure> a, Map<String, CityMeasures.Figure> b)` | Whether two sets of figures are the same, measure for measure in the same order, each figure to the digit. |
| 1034 | 3 | `static boolean relative(double a, double b)` | Two figures equal to a relative 1e-9, with no floor: a small figure is held as tightly as a large one. |
| 1039 | 11 | `static void copySlot(GameFiles from, int fromSlot, GameFiles to, int toSlot, int format, boolean history) throws IOException` | Copies slot `from` of one folder to slot `to` of another: the save with its format set to `format` unless that is 0, and the history file if asked. |
| 1052 | 9 | `static Map<Path, String> fingerprint(GameFiles files) throws IOException` | Every file under a folder: its size, modified time and a hash of its bytes. |

### 12. READING THE SLOTS (lines 1062-1127)

| line | len | member | says |
|---:|---:|---|---|
| 1066 | 55 | `static void theSlots(WorldMeasures wm, Nations nations, Saves f) throws IOException` |  |
| 1122 | 5 | `static boolean delete(GameFiles files, int slot) throws IOException` |  |

### 13. PRICES MOVES ONLY SAVED ROWS, NEVER UNDER REAL US$ (lines 1128-1253)

| line | len | member | says |
|---:|---:|---|---|
| 1132 | 121 | `static void thePrices(WorldMeasures wm, Nations nations, Saves f)` |  |

### 14. A REFORM LEAVES EVERY RANK (lines 1254-1301)

| line | len | member | says |
|---:|---:|---|---|
| 1258 | 43 | `static void theReform(WorldMeasures wm, Nations nations, Saves f)` |  |

### 15. AT YOUR AGE EQUALS THE HISTORY FILE'S MONTH (lines 1302-1350)

| line | len | member | says |
|---:|---:|---|---|
| 1306 | 44 | `static void theAge(WorldMeasures wm, Nations nations, Saves f) throws IOException` |  |

### 16. THE RANK LINE (lines 1351-1432)

| line | len | member | says |
|---:|---:|---|---|
| 1355 | 77 | `static void theRankLine(WorldMeasures wm, Nations nations, Saves f)` |  |

### 17. THE SLIM HISTORY EQUALS THE FULL ONE (lines 1433-1495)

| line | len | member | says |
|---:|---:|---|---|
| 1437 | 58 | `static void theSlimHistory(Saves f) throws IOException` |  |

### 18. CITYMEASURES.AT (lines 1496-1537)

| line | len | member | says |
|---:|---:|---|---|
| 1500 | 37 | `static void theMonth(Rankings.City live, Saves f)` |  |

### 19. THE CITY IN PLAY, AS SAVED (LB4) (lines 1538-1599)

| line | len | member | says |
|---:|---:|---|---|
| 1543 | 6 | `static void editedCopy(GameFiles from, int fromSlot, GameFiles to, int toSlot, Consumer<JsonObject> edit) throws IOException` | Copies a slot to another folder and edits its parsed save before it is written back: one key changed or removed, to cause one condition. |
| 1550 | 49 | `static void theCityInPlay(Saves f) throws IOException` |  |

### 20. THE PACKED READ OF A SAVED HISTORY (LB4) (lines 1600-1670)

| line | len | member | says |
|---:|---:|---|---|
| 1605 | 15 | `static String seriesOf(Collection<String> names, String type, String...not) throws NoSuchFieldException` | The first series name, in name order, of those given that HistorySave keeps in a field of that name typed List of `type` (Double or Long), not one of `not`. |
| 1622 | 48 | `static void thePackedRead() throws NoSuchFieldException` |  |

### 21. THE STAMP FOLLOWS EACH FILE OF A SLOT (LB5) (lines 1671-1765)

| line | len | member | says |
|---:|---:|---|---|
| 1676 | 6 | `static void rewriteSave(Path save, Consumer<JsonObject> edit, FileTime time) throws IOException` | Rewrites a slot's save file alone, one key changed (the history beside it is not touched), and puts its modified time at `time`. |
| 1683 | 82 | `static void theStamp(Saves f) throws IOException` |  |

### 22. A SLOT WHOSE HEADER AND HISTORY SAY TWO MONTHS KEEPS ITS LAST WHOLE CITY (LB5-B) (lines 1766-1843)

| line | len | member | says |
|---:|---:|---|---|
| 1770 | 73 | `static void theHeldCity(Saves f) throws IOException` |  |

### 23. THE PANEL (UX23, mockup 9) (lines 1844-2124)

| line | len | member | says |
|---:|---:|---|---|
| 1866 | 1 | **type** `interface Work` |  |
| 1866 | 1 | `void run() throws Exception` _(in RankingsCheck.Work)_ |  |
| 1869 | 9 | `static void windowQuietly(Work work) throws Exception` | What the model prints while a month is played is kept out of the check's. |
| 1880 | 4 | `static void panelCheck(String label, boolean ok, String found)` | A check that says what it found where it is red. |
| 1885 | 29 | `static void thePanel(WorldMeasures wm) throws Exception` |  |
| 1916 | 16 | `static void panelFound() throws Exception` | The playtest's young town, in a window of its own. |
| 1934 | 3 | `static Table modelTable(WorldMeasures wm, Board board, String key)` | The model's board of a measure for the city in the window now, in the opening's money and rate: what the page is held to. |
| 1939 | 8 | `static Row[] sidesOf(Table t)` | The places beside the city in the model's table: the last row of a better rank and the first of a worse one (a tie shares a rank and is neither). |
| 1948 | 4 | `static TileView tileOf(List<TileView> tiles, String key)` |  |
| 1953 | 143 | `static void panelIn(String city, WorldMeasures wm, boolean young) throws Exception` |  |
| 2098 | 26 | `static void panelDoors(WorldMeasures wm) throws Exception` | The old doors: the whole list, the rail, the nation's card on the map and Compare. |

