# HistoryCheck.java - 1,654 lines · 41 methods · 3 constants · harnesses

`ham/citybuildersim/HistoryCheck.java` - generated 2026-12-11 by CodeMap; line numbers are as of that run.

> Verifies the graph history: recording, alignment, and the round trip. Not
> part of the game.
> 
> WHY THIS EXISTS
> 
> The history went from eight series to twenty-three, and every one of the
> three ways that can go wrong is silent.
> 
> 1. A SERIES THAT IS NEVER RECORDED looks exactly like one that is, until you
>    open the graph and it is empty - which is a long way from where the
>    mistake was made.
> 2. A SERIES MISSING FROM restoreFrom() records perfectly all session and
>    vanishes on reload. The live game and the reloaded game disagree and
>    nothing says so.
> 3. A SHORT SERIES - one added after a city was already being played - lines
>    up with the END of the month axis and not the start. Draw it from the left
>    instead and last decade's sickness appears in the founding years, plotted
>    confidently against the wrong months.
> 
> The third is the interesting one, because it is the only bug here that
> produces a graph that looks completely fine.
> 
> And since 0.7.55, a fourth (section 6): past HistorySave.MONTHLY_KEPT months
> the oldest years fold a year to an entry, each series by its rule, and
> every reader has to read a folded year as a year - a fold that summed a
> level, or a chart that drew a year's flow as one month's, looks fine too.
> 
> And since CU2 (REV-CU2-1), a fifth (section 7): the eight prices roundSig
> records are written at today's prices to six figures and read back times
> FACTOR, and a reload that moved one bit of one of them would move the bank's
> volatility, and every trace played from the file, without a word.
> 
> And since UX23-C, a sixth (section 8): every chart in the game has a picker
> over every series the history keeps. A series it cannot reach, or a search
> that misses a label, is a series no chart can show, and nothing says so.
> 
> And since UX23, a seventh (section 9): City History is one page - the topics down the side, each a preset that fills the chart's
> picker, the chart the keyed "history" TimeChart. A topic that put the wrong lines on the chart, a line the player added that a
> topic took away, a picker that lost a series or a door that landed on nothing would look like a page all the same.
> 
> FS17: sections 1, 2, 2b and 2c are identities over whatever was played and stay so. What sections 2d, 2e and 2f read off a played city
> is caused now: the bank's fees, loss record and sheet on one fixture bank (a founding with a loan written to Retail, its capital record
> put by hand to no bad year and then to the worst one, its fee taken as the settle takes it - the "lent" city, scratch files), and the
> schools' diplomas at the month they first flow, inside a bound that fails as a fixture.

**Uses:** [HistorySave](HistorySave.md) (58), [YearBook](YearBook.md) (24), [Game](Game.md) (22), [ChartBench](ChartBench.md) (17), [Bank](Bank.md) (12), [PowerView](PowerView.md) (11), [KeptBench](KeptBench.md) (9), [GameFiles](GameFiles.md) (8), [Equity](Equity.md) (6), [MoneyAudit](MoneyAudit.md) (6), [BusinessDebtManager](BusinessDebtManager.md) (4), [EducationCheck](EducationCheck.md) (4), [Exchange](Exchange.md) (4), [DecisionLog](DecisionLog.md) (3), [ChartModel](ChartModel.md) (3), [Household](Household.md) (2), [OrderBook](OrderBook.md) (2), [PowerPriceCheck](PowerPriceCheck.md) (2), [Currency](Currency.md) (2), [SavedCities](SavedCities.md) (2), [TempDirs](TempDirs.md) (1), [SectorBooks](SectorBooks.md) (1), [Sector](Sector.md) (1), [NationalAccounts](NationalAccounts.md) (1), [FollowBench](FollowBench.md) (1), [Palette](Palette.md) (1), [Good](Good.md) (1), [PriceLevel](PriceLevel.md) (1)

## Sections

| line | section |
|---:|---|
| 102 | · 1. every series is recorded, every month |
| 171 | · 2. it survives a save and a reload |
| 209 | · 2b. every sector's two series (0.7.4) |
| 254 | · 2c. GDP's four parts (0.7.6) |
| 307 | · 2d. the dial and the bank's three prices (0.7.7) |
| 368 | · 2e. the bank's capital (0.7.8) |
| 440 | · 2f. the month's graduates (A6, 0.7.46) |
| 486 | · 2g. a consolidated company's price (C5, 0.7.48) |
| 525 | · 3. A SHORT SERIES LINES UP WITH THE END |
| 603 | · 3a. a year of a flow (B7, 0.7.47) |
| 632 | · 3b. a 0.7.6 history still loads (0.7.7) |
| 702 | · 4. the derived series do not divide by zero |
| 726 | · 5. a new game forgets it |
| 830 | 9. City History's page (UX23, mockup 8) |
| 1259 | 6. past five hundred years, a year to a point (0.7.55) |
| 1459 | 7. the eight prices write at today's prices (CU2, REV-CU2-1) |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 67 | `HistoryCheck.OUT` | `System.out` | The game narrates every month to stdout; the findings are the output here. |
| 68 | `HistoryCheck.QUIET` | `new PrintStream(new OutputStream() { @ Override public void write(int b) { } })` |  |
| 1472 | `HistoryCheck.PRICES` | `{ "minimumWage", "landPrice", "foodPrice", "materialsPrice", "orePrice", "ren...` |  |

## Fields (state)

| line | field | says |
|---:|---|---|
| 64 | `static int fails` |  |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 62 | 1593 | **type** `public class HistoryCheck` | Verifies the graph history: recording, alignment, and the round trip. |
| 73 | 4 | `static void quietly(Runnable work)` | Runs a stretch of months without the monthly report burying the results. |
| 78 | 4 | `static void assertTrue(String label, boolean ok)` |  |
| 83 | 6 | `static void close(String label, double a, double b)` |  |
| 90 | 661 | `public static void main(String[] args) throws Exception` |  |
| 753 | 25 | `static void powerSuffix(HistorySave h, String key, double latest)` | Monthly optional observations occupy an actual suffix, with unknown earlier months, never invented zeroes. |
| 785 | 44 | `static void everyChartsPicker() throws Exception` | 8. |

### 9. City History's page (UX23, mockup 8) (lines 830-1258)

| line | len | member | says |
|---:|---:|---|---|
| 842 | 3 | `static<T> T fx(java.util.concurrent.Callable<T> c) throws Exception` | The toolkit's thread: FollowBench's one. |
| 846 | 6 | `static java.lang.reflect.Field fieldOf(Class<?> k, String name) throws Exception` |  |
| 854 | 5 | `static Object read(Object on, String name) throws Exception` | A field of an object the package keeps to itself. |
| 861 | 5 | `static Object readStatic(String type, String name) throws Exception` | A static field of a class the package keeps to itself. |
| 868 | 11 | `static Object call(Object on, String name, Object...args) throws Exception` | A method of an object by its name and how many arguments it takes (pass an array as one argument by casting it to Object). |
| 881 | 13 | `static List<javafx.scene.Node> nodesUnder(List<? extends javafx.scene.Node> roots)` | Every node under these, themselves included, once each: a scroller's content too. |
| 895 | 5 | `static List<javafx.scene.control.Label> labelsUnder(List<? extends javafx.scene.Node> roots)` |  |
| 902 | 4 | `static void click(javafx.scene.Node target)` | A click on a node, as the pointer makes one: it bubbles up to the row or chip that holds the handler. |
| 908 | 6 | `static javafx.scene.Parent topicsColumn(ham.citybuildersim.ui.KeptBench bench)` | The page's topics column: the box that holds the heading "WHAT HAPPENED", which every column of topics ends with. |
| 916 | 9 | `static javafx.scene.control.Label topicLabel(ham.citybuildersim.ui.KeptBench bench, String name)` | A topic's label in the topics column (null where there is none, or two). |
| 927 | 5 | `static int onThePage(ham.citybuildersim.ui.KeptBench bench, String words)` | How many labels on the whole page say exactly this. |
| 934 | 4 | `static boolean lit(javafx.scene.control.Label topic)` | Whether a topic's row is drawn lit: the accent along its edge. |
| 941 | 3 | `static List<String> picked(Object screen) throws Exception` | What the screen has on the chart, in order. |
| 946 | 3 | `static List<String> added(Object screen) throws Exception` |  |
| 951 | 5 | `static List<String> legendWords(ham.citybuildersim.ui.KeptBench bench)` | The words the big chart's legend says, chip by chip. |
| 958 | 8 | `static List<String> notDrawn(ham.citybuildersim.ui.KeptBench bench, List<String> keys, java.util.Map<String, String> labelOf)` | The lines of keys not drawn on the chart's legend (a key's label starts a legend chip's words), "label (key)" each. |
| 968 | 4 | `static javafx.scene.Node pickerRow(ham.citybuildersim.ui.KeptBench bench, String key)` | A series' row in the big chart's open picker, or null. |
| 973 | 3 | `static void settle(ham.citybuildersim.ui.KeptBench bench) throws Exception` |  |
| 977 | 200 | `static void thePage(Game city) throws Exception` |  |
| 1179 | 79 | `static void firstPowerObservation() throws Exception` | Four fixed native months expose the first observation; no synthetic history, aging, or search for a passing month. |

### 6. past five hundred years, a year to a point (0.7.55) (lines 1259-1458)

| line | len | member | says |
|---:|---:|---|---|
| 1271 | 128 | `static void folds(Path root) throws Exception` |  |
| 1401 | 7 | `static double value(String name, int month)` | The value grown for a series in a month: a flow and a level whole numbers, a rate a quarter. |
| 1415 | 16 | `static double[] expected(String name, List<Double> in, int from, int years)` | What a series must hold after the fold, worked out here and not by the fold: its months from `from`, the first `years` calendar years folded by its rule - a flow added oldest first, a rate's months added and divided, ... |
| 1433 | 5 | `static String bookCell(double v)` | The year book's cell for a figure, as the book prints it: its own compact(), through a one-row history. |
| 1440 | 7 | `static HistorySave withSeries(HistorySave h, String map, String key)` | A history with one more company's series, empty, so it begins with the next month appended. |
| 1449 | 9 | `static String dropSeries(String json, String name)` | Removes one "name": [ ... |

### 7. the eight prices write at today's prices (CU2, REV-CU2-1) (lines 1459-1654)

| line | len | member | says |
|---:|---:|---|---|
| 1475 | 8 | `static Map<String, List<? extends Number>> eight(HistorySave h)` | The eight prices of a history, by the name seriesByName() gives them: the six, and each company's share price and value. |
| 1485 | 6 | `static JsonElement inFile(JsonObject file, String name)` | One of the eight in the written file: the field by its name, or a company's series inside its share field. |
| 1493 | 7 | `static int figures(String number)` | The significant digits a number is written with: its mantissa's, from the first to the last that is not a zero. |
| 1502 | 12 | `static boolean sameBits(List<? extends Number> a, List<? extends Number> b)` | Two series the same length, with a null where the other has one and every other entry the same double to the bit. |
| 1516 | 8 | `static int sameEight(HistorySave a, HistorySave b)` | How many of the eight in `a` are, to the bit, what `b` has under the same name. |
| 1526 | 6 | `static int plainBytes(HistorySave h)` | The text the eight take when each is written by Gson as the plain array of its doubles, the form before CU2. |
| 1534 | 6 | `static int writtenBytes(HistorySave h, JsonObject file)` | The text the eight take in the file as written: each one's element, as Gson writes it. |
| 1541 | 105 | `static void todaysPrices(Path root, GameFiles files, Game city) throws Exception` |  |
| 1647 | 7 | `static void cleanUp(Path root)` |  |

