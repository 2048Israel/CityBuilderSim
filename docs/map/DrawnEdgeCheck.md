# DrawnEdgeCheck.java - 659 lines · 27 methods · 9 constants · harnesses

`ham/citybuildersim/DrawnEdgeCheck.java` - generated 2026-12-11 by CodeMap; line numbers are as of that run.

> No word at or past a drawn edge (UXE1): every word a chart draws on its plot - a flag's, a mark's, a band's name - lies whole
> inside the plot, and a toast never covers the bottom console.
> 
> WHY (UXE1, 2026-12-04). Jerus, 2026-12-03, on UX27's console: "loving it, just some words are right on the edge, and
> sometimes outside, which is unprofessional". UX22's pictures found two more, outside its own pages: ui.TimeChart's flag words
> cut at the chart's right edge (the fund's WHAT IT IS WORTH "Bough...", Bank History's ITS RATES "Bought $3.22B..." and a "$"
> past the plot, the basket mark's word as "ba"), on every chart, for the last flag's room ran on into the right axis's gutter
> and past the canvas where no axis stands; and the toast "The bank failed, and the city took it over" over the console's
> figures, for the toasts stood lifted over the borrow ticket alone, never over the console under it.
> 
> WHAT THIS HAS TO PROVE:
> 
>   1. THE PLACEMENT (TimeChart.placeFlagWords, pure, at the chart's own dials): a flag's words to its right where they fit,
>      to the pixel; turned to its left at the plot's edge, and taking their room from the flag before; bare where neither side
>      holds them whole; and over many lanes, no drawn word past the plot, over another or over a flag's stem. And a big chart
>      drawn by hand at three widths (ui.EdgeBench.byHand()), a band starting, the basket's mark and a flag standing at its right
>      edge: the band's name left off, the mark's word turned to its line's left, the flag's words turned whole or the flag bare;
>      and the pointer at its turned pennant's tip finds the flag.
>   2. THE CHARTS IN THE WINDOW: the young town and a city of millions, at 1920 x 1080 and 1536 x 864, a decision of the fund's
>      and one of the bank's in the latest months, so a flag stands at the right edge of the fund's WHAT IT IS WORTH and Bank
>      History's ITS RATES with words that would pass it: those words drawn whole and turned to its left where the room there
>      holds them, the flag bare where it does not, and the turned case caused on both charts; and every word every chart on
>      show drew inside its plot and its canvas, and whole.
>   3. THE TOAST: the same cities and windows, the bank-failed toast up, on the plain map and beside the panel, the console
>      unfolded, folded, and with its card open by the zoom: no toast meets the console's shell or card, each stands in the
>      window, and the toasts are lifted only where the console reaches their corner.
>   4. THE SHARED FRAME, in the same cities, windows and places: no word of the strip, the rail, the needs bar, the alerts' row,
>      the console or the toasts drawn cut (a control's own ellipsis) or past the window.
>   5. THE CONSOLE'S WINGS (Jerus's 1928 city, 2026-12-04: the advice empty and three of YOUR LAST, at 16:10, put quick build's
>      More and its chooser over the money wing's "MONEY AND DEBT" and its 130.6%): the same cities at those windows and at
>      1920 x 1200 and 1536 x 960, on the map and beside the panel, quick build in either wing, the advice empty, three and the city's
>      own, YOUR LAST none, his three and more than a wing holds: every word, icon and control inside its own wing, no word cut,
>      and no icon or control over words not its own.

**Uses:** [EdgeBench](EdgeBench.md) (74), [SingleEdgesBench](SingleEdgesBench.md) (10), [FollowBench](FollowBench.md) (8), [LandmassCheck](LandmassCheck.md) (5), [PanelPagesCheck](PanelPagesCheck.md) (5), [LongTermBond](LongTermBond.md) (4), [GameFiles](GameFiles.md) (3), [CityCalendar](CityCalendar.md) (3), [DecisionLog](DecisionLog.md) (3), [EarthCheck](EarthCheck.md) (2), [World](World.md) (2), [PanelBench](PanelBench.md) (2), [Debt](Debt.md) (2), [GamePrefs](GamePrefs.md) (2), [BuildingType](BuildingType.md) (2), [PopulationCohorts](PopulationCohorts.md) (2), [Notice](Notice.md) (2), [FrameBench](FrameBench.md) (1), [WorldMeasures](WorldMeasures.md) (1), [EarthTerrain](EarthTerrain.md) (1), [EarthData](EarthData.md) (1), [Game](Game.md) (1), [LongPlaytest](LongPlaytest.md) (1), [Money](Money.md) (1), [BuildingManager](BuildingManager.md) (1), [BuildingsStacks](BuildingsStacks.md) (1), [BuildingsTemplate](BuildingsTemplate.md) (1), [CareType](CareType.md) (1), [EducationType](EducationType.md) (1), [SafetyType](SafetyType.md) (1)

## Sections

| line | section |
|---:|---|
| 94 | 1. the placement, pure |
| 203 | · 1. a chart drawn by hand |
| 260 | 2 and 3: in the window |
| 426 | · 2. the charts |
| 513 | · 3. the toast |
| 570 | · 5. the console's wings |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 53 | `DrawnEdgeCheck.out` | `System.out` |  |
| 64 | `DrawnEdgeCheck.PX` | `.5` | Two drawn edges are the same to this (px): a text box's rounding against the canvas's. |
| 67 | `DrawnEdgeCheck.BANK_FAILED` | `"The bank failed, and the city took it over"` | The bank-failed toast's words (Inbox's "resolved" notice), the one UX22's pictures found over the console. |
| 206 | `DrawnEdgeCheck.HAND_FLAG` | `"Bought $3.22B of the bank's preferred shares"` | The words of the fixture's flag: the bank's purchase UX22's pictures found cut ("Bought $3.22B..."). |
| 266 | `DrawnEdgeCheck.WINDOWS` | `PanelPagesCheck.WINDOWS` | The two windows: the study's and the laptop's (PanelPagesCheck's). |
| 370 | `DrawnEdgeCheck.WING_WINDOWS` | `{ WINDOWS [ 0 ], WINDOWS [ 1 ], { 1920, 1200 }, { 1536, 960 } }` | The console's wings' windows: the two of every section, and two at 16:10 - 1920 x 1200, and 1536 x 960, Jerus's own (his 1928 city's picture is 1916 x 1197 at Windows' 125%: the rail 93 px for 77, the shell 1093 for 8... |
| 429 | `DrawnEdgeCheck.SPACE` | `4` | Months played before each of the fixture's decisions, so the latest flag stands clear of the one before where the plot is wide enough. |
| 573 | `DrawnEdgeCheck.JERUS_LAST` | `List.of("Gravel Road", "Paved Road", "Diesel Station")` | YOUR LAST as Jerus's 1928 city had it, beside an empty advice, when its More and chooser slid over the money wing. |
| 576 | `DrawnEdgeCheck.MANY` | `9` | How many of the city's standing kinds are given as YOUR LAST for its most: more than a wing holds at any window here. |

## Fields (state)

| line | field | says |
|---:|---|---|
| 54 | `static int fails` |  |
| 262 | `static Game g` |  |
| 263 | `static PanelBench b` |  |
| 364 | `static int threeLast` | How many of section 5's cases in the city's windows showed YOUR LAST's three whole: where the room holds them, the case caused. |
| 432 | `static int turnedFund, turnedBank` | How many charts, the fund's and the bank's, showed their edge flag's words whole and turned to its left: the case the fixture must cause. |
| 652 | `static int faultPictures` | Under -Ddrawnedge.pictures, how many of section 5's faulty cases are pictured (the first six). |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 50 | 610 | **type** `public final class DrawnEdgeCheck` | No word at or past a drawn edge (UXE1): every word a chart draws on its plot - a flag's, a mark's, a band's name - lies whole inside the plot, and a toast never covers the bottom console. |
| 51 | 1 | `private DrawnEdgeCheck()` |  |
| 56 | 1 | `static void check(String label, boolean ok)` |  |
| 58 | 4 | `static void check(String label, boolean ok, String detail)` |  |
| 69 | 24 | `public static void main(String[] args) throws Exception` |  |

### 1. the placement, pure (lines 94-202)

| line | len | member | says |
|---:|---:|---|---|
| 97 | 24 | `static void singleScreens() throws Exception` | UXE2: the three single-screen painters, their endpoint words caused at resized widths. |
| 123 | 17 | `static void islandScreens() throws Exception` | UXE2's uncertain sweep: an actual owned, unlinked island panned against both canvas edges. |
| 141 | 59 | `static void placement()` |  |
| 201 | 1 | `static String row(double[] p)` |  |

### 1. a chart drawn by hand (lines 203-259)

| line | len | member | says |
|---:|---:|---|---|
| 213 | 46 | `static void byHand() throws Exception` | A big chart drawn by hand at three widths (ui.EdgeBench.byHand()): the mark and the flag at the last month, and a band starting BAND_LATE months before it, each word too wide to stand to its right there - the conditio... |

### 2 and 3: in the window (lines 260-425)

| line | len | member | says |
|---:|---:|---|---|
| 268 | 40 | `static void window(String city) throws Exception` |  |
| 310 | 38 | `static void debtWings(String city) throws Exception` | UXE3: live term paper makes the debt wing's next-due date wider than its empty-book reading. |
| 350 | 12 | `static LongTermBond pricePath() throws Exception` | A live line's thirteen historical January-to-January prices, with no month between the seed and reading. |
| 373 | 17 | `static void fresh() throws Exception` | The playtest's young town in a window of its own. |
| 392 | 18 | `static void millions() throws Exception` | The young town's buildings and people PanelPagesCheck.TIMES over, and EACH of the city's own buildings besides: the long figures of a city of millions (PanelPagesCheck's). |
| 411 | 1 | **type** `interface Step` |  |
| 411 | 1 | `void run() throws Exception` _(in DrawnEdgeCheck.Step)_ |  |
| 414 | 9 | `static void quiet(Step s) throws Exception` | A step whose report to the console is kept out of the check's. |
| 424 | 1 | `static void month() throws Exception` |  |

### 2. the charts (lines 426-512)

| line | len | member | says |
|---:|---:|---|---|
| 434 | 23 | `static void charts(String at) throws Exception` |  |
| 463 | 49 | `static void page(String where, String key) throws Exception` | The page on show: a chart keyed `key` has a decision's flag at its right edge whose words would pass it drawn to its right; they are drawn whole and turned to its left where the room there holds them, else the flag st... |

### 3. the toast (lines 513-569)

| line | len | member | says |
|---:|---:|---|---|
| 515 | 24 | `static void toast(String at) throws Exception` |  |
| 541 | 4 | `static void frameWords(String where) throws Exception` | 4. |
| 547 | 1 | `static Notice bankFailed()` | The bank-failed notice as Inbox raises it this month ("resolved"). |
| 550 | 19 | `static void clear(String where, boolean reaches) throws Exception` | The toasts up against the console as it stands: none meets its shell or its card, each in the window; `reaches` asserts the console reaches their corner. |

### 5. the console's wings (lines 570-659)

| line | len | member | says |
|---:|---:|---|---|
| 584 | 51 | `static void wings(String at) throws Exception` | Section 5: the console unfolded on the map and beside the panel, quick build in the left wing and in the right, as the city has it and with the advice empty and three of its kinds, YOUR LAST 0, Jerus's three and nine:... |
| 637 | 13 | `static int[] wingCase(String where) throws Exception` | One case of section 5: what quick build shows, and the wings' faults, none. |
| 654 | 3 | `static boolean overlap(double[] a, double[] z)` |  |
| 658 | 1 | `static String box(double[] r)` |  |

