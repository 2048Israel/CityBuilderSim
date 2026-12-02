# Alerts.java - 1,022 lines · 90 methods · 14 constants · model

`ham/citybuildersim/Alerts.java` - generated 2026-12-02 by CodeMap; line numbers are as of that run.

> Every open condition the game warns of, one entry a kind, and what the player has put away.
> 
> <p>WHY (UX3, the alert row; Jerus's plan of the interface, docs/queue/UX1-notes.md). The same warnings were
> told in five places, each measured where it was drawn: the header's "Needs you" chip and its drawer, the red
> toasts, the inbox's standing notices, the bank's card on sixteen pages and Trade's four on every one of
> its. A condition could stand in three of them at once and be missing from a fourth, and none of them could
> be put away: the player who had decided to live with a short school read it every month. Here each is one
> {@link Kind}, with one state, one figure and the page that mends it, and the interface measures none.
> 
> <p>WHAT IS MEASURED AND WHAT IS KEPT. {@link #measure(Game)} reads the city as it stands, a pure reading of
> the rows {@link CityNeeds} lists, the inbox's open conditions, the bank, the foreign accounts and the year book
> ({@link Reading}). What is kept is a {@link Standing} for each kind: when it opened, when the player put it
> away and at what step, and its figure's last {@link #TREND_MONTHS} months. {@link #takeMonth(Game)} moves the
> standings on once a month, beside the inbox's; {@link #view(Game)} is the row as it would read now, so an
> order placed between two months shows at once and an old save's row is whole before its next month runs.
> 
> <p>THE RETURN RULE. A dismissed alert comes back when its figure crosses the next threshold past the one it
> stood at (its {@link Reading#step()}), when a warning turns bad, or {@link #RETURN_MONTHS} months later if it still
> holds; it leaves by itself the month its condition clears. Every one of those is a line of its story in the
> inbox ({@link Inbox.AlertStory}).

**Uses:** [CityNeeds](CityNeeds.md) (82), [GovernmentView](GovernmentView.md) (15), [Inbox](Inbox.md) (15), [Game](Game.md) (8), [Notice](Notice.md) (7), [Formats](Formats.md) (7), [BuildAdvice](BuildAdvice.md) (5), [CareType](CareType.md) (5), [ForeignAccounts](ForeignAccounts.md) (4), [YearBook](YearBook.md) (3), [Bank](Bank.md) (3), [CapitalFlows](CapitalFlows.md) (3), [LandmassView](LandmassView.md) (2), [HistorySave](HistorySave.md) (2), [LandManager](LandManager.md) (1), [Health](Health.md) (1), [PopulationManager](PopulationManager.md) (1), [Migration](Migration.md) (1), [PriceIndex](PriceIndex.md) (1), [BusinessDebtManager](BusinessDebtManager.md) (1)

**Used by (13):** [AlertRow](AlertRow.md), [AlertsCheck](AlertsCheck.md), [AlertsScreen](AlertsScreen.md), [DataSave](DataSave.md), [Frame](Frame.md), [FrameBench](FrameBench.md), [FrameCheck](FrameCheck.md), [Game](Game.md), [Inbox](Inbox.md), [PanelPagesCheck](PanelPagesCheck.md), [SaveSlotCheck](SaveSlotCheck.md), [UserInterface](UserInterface.md), [WaterStaffCheck](WaterStaffCheck.md)

## Sections

| line | section |
|---:|---|
| 71 | THE KINDS, AND THE PAGES THAT MEND THEM |
| 222 | A READING: one kind, as the city stands |
| 344 | · the pieces |
| 394 | · the services |
| 474 | · the people |
| 515 | · the ground and the builders |
| 557 | · the money |
| 648 | · abroad: the four Trade's cards told |
| 677 | · the files |
| 686 | · the steps |
| 728 | THE STANDINGS: what is kept of each kind, and saved |
| 895 | THE VIEW: the row as it reads now |
| 952 | WHAT THE PLAYER DOES |
| 988 | SAVE AND LOAD |

## Enum constants

| line | constant | says |
|---:|---|---|
| 78 | `Alerts.Unit.NONE` | No figure: the condition holds or it does not. |
| 80 | `Alerts.Unit.SHARE` | A share, "62%". |
| 82 | `Alerts.Unit.FINE_SHARE` | A share to a tenth, "2.4%". |
| 84 | `Alerts.Unit.TIMES` | A multiple, "1.6x". |
| 86 | `Alerts.Unit.COUNT` | A headcount or a count of things. |
| 88 | `Alerts.Unit.MONTHS` | Months. |
| 90 | `Alerts.Unit.YEARS` | Years of revenue. |
| 92 | `Alerts.Unit.MONEY` | The model's thousands. |
| 94 | `Alerts.Unit.AREA` | Ground, in square feet. |
| 99 | `Alerts.Page.UTILITIES` |  |
| 99 | `Alerts.Page.ROADS` |  |
| 99 | `Alerts.Page.HEALTHCARE` |  |
| 99 | `Alerts.Page.EDUCATION` |  |
| 100 | `Alerts.Page.SAFETY` |  |
| 100 | `Alerts.Page.HOMES` |  |
| 100 | `Alerts.Page.SHOPS` |  |
| 100 | `Alerts.Page.FOOD_PROMISE` |  |
| 101 | `Alerts.Page.LAND` |  |
| 101 | `Alerts.Page.LANDMASS` |  |
| 101 | `Alerts.Page.BUILDERS` |  |
| 101 | `Alerts.Page.CONSTRUCTION` |  |
| 102 | `Alerts.Page.AUTO_BUILD` |  |
| 102 | `Alerts.Page.FINANCES` |  |
| 102 | `Alerts.Page.RATE` |  |
| 103 | `Alerts.Page.LADDER` |  |
| 103 | `Alerts.Page.BANK` |  |
| 103 | `Alerts.Page.BANK_CAPITAL` |  |
| 103 | `Alerts.Page.LENDING` |  |
| 104 | `Alerts.Page.PENSIONS` |  |
| 104 | `Alerts.Page.WAGES` |  |
| 104 | `Alerts.Page.TAXES` |  |
| 104 | `Alerts.Page.MONEY` |  |
| 105 | `Alerts.Page.GOVERNMENT` |  |
| 105 | `Alerts.Page.WORK` |  |
| 105 | `Alerts.Page.PEOPLE` |  |
| 105 | `Alerts.Page.REPORTS` |  |
| 106 | `Alerts.Page.RESERVES` |  |
| 106 | `Alerts.Page.LEAVING` |  |
| 106 | `Alerts.Page.DOLLAR_DEBT` |  |
| 106 | `Alerts.Page.SAVES` |  |
| 120 | `Alerts.Kind.POWER` |  |
| 121 | `Alerts.Kind.WATER` |  |
| 122 | `Alerts.Kind.STREETS` |  |
| 123 | `Alerts.Kind.HIGHWAYS` |  |
| 124 | `Alerts.Kind.GENERAL_CARE` |  |
| 125 | `Alerts.Kind.CHILDCARE` |  |
| 126 | `Alerts.Kind.SENIOR_CARE` |  |
| 127 | `Alerts.Kind.DEAD` |  |
| 128 | `Alerts.Kind.PLOTS` |  |
| 129 | `Alerts.Kind.DISEASE` |  |
| 130 | `Alerts.Kind.SCHOOLS` |  |
| 131 | `Alerts.Kind.COLLEGES` |  |
| 132 | `Alerts.Kind.CRIME` |  |
| 133 | `Alerts.Kind.CELLS` |  |
| 134 | `Alerts.Kind.HOMES` |  |
| 135 | `Alerts.Kind.FOOD` |  |
| 136 | `Alerts.Kind.LAND` |  |
| 137 | `Alerts.Kind.ISLANDS` |  |
| 138 | `Alerts.Kind.BUILDERS` |  |
| 139 | `Alerts.Kind.OVERTIME` |  |
| 140 | `Alerts.Kind.AUTO_BUILD` |  |
| 141 | `Alerts.Kind.TREASURY` |  |
| 142 | `Alerts.Kind.BANK` |  |
| 143 | `Alerts.Kind.BANK_MINIMUM` |  |
| 144 | `Alerts.Kind.BORROWING` |  |
| 145 | `Alerts.Kind.FALLS_DUE` |  |
| 146 | `Alerts.Kind.PENSIONS` |  |
| 147 | `Alerts.Kind.WAGES` |  |
| 148 | `Alerts.Kind.BUDGET` |  |
| 149 | `Alerts.Kind.PRICES` |  |
| 150 | `Alerts.Kind.DEFLATION` |  |
| 151 | `Alerts.Kind.BUSTS` |  |
| 152 | `Alerts.Kind.WEALTH` |  |
| 153 | `Alerts.Kind.OUT_OF_WORK` |  |
| 154 | `Alerts.Kind.POPULATION` |  |
| 155 | `Alerts.Kind.OUTPUT` |  |
| 156 | `Alerts.Kind.IMPORT_COVER` |  |
| 157 | `Alerts.Kind.MONEY_LEAVING` |  |
| 158 | `Alerts.Kind.DOLLAR_DEBT` |  |
| 159 | `Alerts.Kind.AUTOSAVE` |  |
| 805 | `Alerts.Move.NONE` |  |
| 805 | `Alerts.Move.OPENED` |  |
| 805 | `Alerts.Move.SAME` |  |
| 805 | `Alerts.Move.BACK_WORSE` |  |
| 805 | `Alerts.Move.BACK_YEAR` |  |
| 805 | `Alerts.Move.CLEARED` |  |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 36 | `Alerts.TREND_MONTHS` | `24` | How many months of an alert's figure are kept, and drawn on its page. |
| 39 | `Alerts.RETURN_MONTHS` | `12` | How long a dismissal holds while the condition does: a year on, the alert is back. |
| 42 | `Alerts.SAME_MONTHS` | `3` | How long after an alert cleared the same condition back is the same alert: its opening and its dismissal stand, so a figure that sits on its line does not open a new one each month. |
| 45 | `Alerts.SHOWN` | `8` | How many marks the row shows; the rest fold into one "+N". |
| 48 | `Alerts.OUT_OF_WORK` | `CityNeeds.JOBLESS_HIGH` | Out of work past this share of the workforce is high, and an amber mark: CityNeeds' line (UX4), the People page's and the sidebar's. |
| 51 | `Alerts.POPULATION_FALL` | `.005` | A city that lost this share of its people in twelve months is shrinking: past it an amber mark (the strip's month net flickers; a year of it does not). |
| 54 | `Alerts.OUTPUT_FALL` | `.0005` | Real output down by more than this in twelve months is falling: under it the strip reads "flat". |
| 57 | `Alerts.DEFLATION` | `.10` | Prices falling faster than this a year are collapsing, whatever the target: the strip's red (UserInterface.STRIP_DEFLATION_ALARM). |
| 60 | `Alerts.SICK_STEPS` | `{ CityNeeds.SICK_YELLOW, CityNeeds.SICK_RED,.20,.30,.50 }` | What a running outbreak worsens by: the shares of the workforce off sick. |
| 63 | `Alerts.SERVED_STEPS` | `{ 1,.75,.50,.25,.10 }` | What a served share worsens by past its red line: the shares of the need still met. |
| 66 | `Alerts.NO_ROOM` | `1e6` | A bank's strain past this has no share to say: there is no room at all under what it has lent (Bank.strain()). |
| 69 | `Alerts.SHARE_STEPS` | `{.40,.60,.80 }` | What a share that is worse as it rises worsens by past its red line. |
| 182 | `Alerts.CONDITIONS` | `Map.ofEntries(Map.entry("shedding", List.of(Kind.BUILDERS)), Map.entry("landl...` | The inbox's conditions that are an alert's, and the kinds each is told by. |
| 1001 | `Alerts.IN_MONEY` | `EnumSet.of(Kind.TREASURY)` | The kinds whose figure is the city's money, not a share, a count or months: what a currency reform divides. |

## Fields (state)

| line | field | says |
|---:|---|---|
| 108 | `private final String label` |  |
| 161 | `private final String label, means` |  |
| 321 | `private final Game game` |  |
| 322 | `private final Inbox inbox` |  |
| 323 | `private final Map<CityNeeds.Kind, List<CityNeeds.Need>> needs` |  |
| 324 | `private final EnumMap<Kind, Reading> out` |  |
| 735 | `private String kind` |  |
| 737 | `private int opened, cleared` | The month it opened, 0 for never; the month it cleared, 0 while it holds. |
| 739 | `private int shown` | The month the row last took it: its opening, or its return. |
| 741 | `private int dismissed, dismissedStep` | The month the player put it away, 0 while it is on the row; and the step it stood at, and whether it was red. |
| 742 | `private boolean dismissedBad` |  |
| 744 | `private int step` | Its step at the last reading. |
| 746 | `private List<Double> values` | Its figure, a month each, the newest last; null for a month with none. |
| 807 | `private final EnumMap<Kind, Standing> standings` |  |
| 810 | `private int taken` | The month the figures were last taken. |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 33 | 990 | **type** `public final class Alerts` | Every open condition the game warns of, one entry a kind, and what the player has put away. |

### THE KINDS, AND THE PAGES THAT MEND THEM (lines 71-221)

| line | len | member | says |
|---:|---:|---|---|
| 76 | 20 | **type** `public enum Unit` | How a kind's figure is written. |
| 98 | 16 | **type** `public enum Page` | A page that mends an alert: what a button opens, and the words on it. |
| 110 | 1 | `Page(String label)` _(in Alerts.Page)_ |  |
| 112 | 1 | `public String label()` _(in Alerts.Page)_ |  |
| 119 | 61 | **type** `public enum Kind` | What an alert is about, one a page that mends it: the order a city is built in, which is the row's order inside a month. |
| 163 | 4 | `Kind(String label, String means)` _(in Alerts.Kind)_ |  |
| 169 | 1 | `public String label()` _(in Alerts.Kind)_ | The kind's short name, for a list and the page's path. |
| 172 | 1 | `public String means()` _(in Alerts.Kind)_ | What it is to the city, in a sentence or two. |
| 175 | 4 | `static Kind named(String name)` _(in Alerts.Kind)_ | The kind saved under this name, or null: a save from a later version. |
| 196 | 7 | `public static List<Kind> kindsOf(String noticeKey)` | The kinds an inbox notice is told by, empty for a letter: what happened once and is read once (the bank's letters, a rollover's sale, the gold's, a technology found, a demolition done). |
| 205 | 3 | `public static boolean isLetter(Notice notice)` | Whether a notice is a letter: it stays in the inbox and is never a mark. |
| 210 | 6 | `private static GovernmentView.Band wealthBand(String key)` | The wealth band a standing notice's key names, or null for another key. |
| 218 | 3 | `private static boolean isWarned(GovernmentView.Band band)` | The wealth bands a mark warns of: short of money at one end, sitting on it at the other. |

### A READING: one kind, as the city stands (lines 222-727)

| line | len | member | says |
|---:|---:|---|---|
| 241 | 54 | **type** `public record Reading(Kind kind, boolean holds, boolean bad, double value, double[] steps, boolean higherWo...` | One kind as the city stands. |
| 245 | 3 | `{ ... }` _(in Alerts.Reading)_ | A row's reading and the hot money's reason start in the small letters their own places want: here the line stands alone, a sentence. |
| 250 | 3 | `public int step()` _(in Alerts.Reading)_ | How many of its steps the figure has crossed, at least 1 while it holds and 0 while it does not. |
| 255 | 6 | `public int crossed()` _(in Alerts.Reading)_ | How many of its steps the figure has crossed, whatever holds. |
| 263 | 3 | `public String figure()` _(in Alerts.Reading)_ | The figure in words, or "" where there is none. |
| 268 | 3 | `public boolean hasFigure()` _(in Alerts.Reading)_ | Whether the figure is one with steps to draw its months against. |
| 273 | 4 | `public String crossedWords()` _(in Alerts.Reading)_ | The threshold the figure last crossed, in words; "" where there is none. |
| 279 | 3 | `public String nextWords()` _(in Alerts.Reading)_ | The next threshold its figure would cross, in words; "" where there is none past this one. |
| 284 | 3 | `public String pastWords(int step)` _(in Alerts.Reading)_ | The figure that brings it back once it has been put away at a step, in words; "" where none is past it. |
| 289 | 5 | `public BuildAdvice.Suggestion answeredBy(List<BuildAdvice.Suggestion> advice)` _(in Alerts.Reading)_ | The first of Build's suggestions that is for the need it reads: the whole measure, its kind of care or its school with it; null for none. |
| 297 | 15 | `public static String words(Unit unit, double v)` | A figure in a kind's unit. |
| 314 | 3 | `public static List<Reading> measure(Game game)` | Every kind as the city stands, in the kinds' order: those open and those not, since the figure of one that is not is what its trend draws. |
| 319 | 408 | **type** `private static final class Measure` | The reading of the city: a fresh one a measure, gone with it. |
| 326 | 5 | `Measure(Game game)` _(in Alerts.Measure)_ |  |
| 332 | 11 | `List<Reading> all()` _(in Alerts.Measure)_ |  |
| 346 | 3 | `private static Reading none(Kind k)` _(in Alerts.Measure)_ |  |
| 350 | 4 | `private CityNeeds.Need need(CityNeeds.Kind kind)` _(in Alerts.Measure)_ |  |
| 355 | 4 | `private CityNeeds.Need care(CareType type)` _(in Alerts.Measure)_ |  |
| 360 | 4 | `private void put(Kind k, boolean holds, boolean bad, double value, double[] steps, boolean higherWorse, Unit unit, String title...` _(in Alerts.Measure)_ |  |
| 366 | 4 | `private void row(Kind k, CityNeeds.Need n, double value, double[] steps, boolean higherWorse, Unit unit, String title, Page...p...` _(in Alerts.Measure)_ | A row of NEEDS YOU whose own figure is the alert's: open while the row is listed, red while the row is. |
| 372 | 7 | `private void served(Kind k, CityNeeds.Need n, String subject, Page page)` _(in Alerts.Measure)_ | A served row: its figure the share of the need still met. |
| 380 | 4 | `private List<String> body(String key)` _(in Alerts.Measure)_ |  |
| 385 | 3 | `private boolean stands(String key)` _(in Alerts.Measure)_ |  |
| 389 | 4 | `private String title(String key, String otherwise)` _(in Alerts.Measure)_ |  |
| 396 | 53 | `private void services()` _(in Alerts.Measure)_ |  |
| 451 | 22 | `private void higherSchools()` _(in Alerts.Measure)_ | The schools above the ladder, one mark: a count of those listed, and the one with the fewest seats for who would come. |
| 476 | 28 | `private void people()` _(in Alerts.Measure)_ |  |
| 506 | 8 | `private static double yearOf(HistorySave h, String series)` _(in Alerts.Measure)_ | A recorded stock against itself a year before, as a change; not a number in a city's first year. |
| 517 | 39 | `private void ground()` _(in Alerts.Measure)_ |  |
| 559 | 88 | `private void money()` _(in Alerts.Measure)_ |  |
| 650 | 26 | `private void abroad()` _(in Alerts.Measure)_ |  |
| 679 | 6 | `private void files()` _(in Alerts.Measure)_ |  |
| 688 | 3 | `private static double finite(double v)` _(in Alerts.Measure)_ |  |
| 693 | 6 | `private static double[] below(double[] lines)` _(in Alerts.Measure)_ | A served row's two lines, then the shares under its red one. |
| 701 | 3 | `private static double[] above(double yellow, double red)` _(in Alerts.Measure)_ | Two lines that are worse as they rise, then 1-2-5 of each size past the second, to five thousand. |
| 706 | 3 | `private static double[] counts(double yellow, double red)` _(in Alerts.Measure)_ | The same for a headcount, to fifty million. |
| 710 | 5 | `private static double[] rising(double yellow, double red, double most)` _(in Alerts.Measure)_ |  |
| 716 | 6 | `private static double[] joined(double first, double[] rest)` _(in Alerts.Measure)_ |  |
| 723 | 3 | `private static double[] array(List<Double> s)` _(in Alerts.Measure)_ |  |

### THE STANDINGS: what is kept of each kind, and saved (lines 728-894)

| line | len | member | says |
|---:|---:|---|---|
| 733 | 70 | **type** `public static final class Standing implements Cloneable` | One kind's standing: when it opened, what the player did with it, and its figure's months. |
| 749 | 1 | `Standing()` _(in Alerts.Standing)_ | Gson needs it. |
| 751 | 1 | `Standing(Kind kind)` _(in Alerts.Standing)_ |  |
| 754 | 9 | `Standing copy()` _(in Alerts.Standing)_ | A copy that shares nothing with this one: the autosave is written on another thread (SaveCopy). |
| 764 | 1 | `public Kind kind()` _(in Alerts.Standing)_ |  |
| 765 | 1 | `public int opened()` _(in Alerts.Standing)_ |  |
| 766 | 1 | `public int shown()` _(in Alerts.Standing)_ |  |
| 767 | 1 | `public int cleared()` _(in Alerts.Standing)_ |  |
| 768 | 1 | `public int step()` _(in Alerts.Standing)_ |  |
| 771 | 1 | `public boolean isOpen()` _(in Alerts.Standing)_ | Whether its condition held when it was last read. |
| 774 | 1 | `public boolean isDismissed()` _(in Alerts.Standing)_ | Whether the player has put it away and it has not come back. |
| 776 | 1 | `public int dismissedMonth()` _(in Alerts.Standing)_ |  |
| 777 | 1 | `public int dismissedStep()` _(in Alerts.Standing)_ |  |
| 778 | 1 | `public boolean dismissedBad()` _(in Alerts.Standing)_ |  |
| 781 | 5 | `private void putAway(Reading r, int month)` _(in Alerts.Standing)_ | Put away at what a reading reads. |
| 788 | 4 | `private void putBack()` _(in Alerts.Standing)_ | Back on the row, or never off it. |
| 794 | 1 | `public int returnMonth()` _(in Alerts.Standing)_ | The month it is back by, if it still holds. |
| 797 | 5 | `public double[] trend()` _(in Alerts.Standing)_ | Its figure's months, the newest last; not a number for a month with none. |
| 805 | 1 | **type** `private enum Move` | What a reading did to a standing. |
| 813 | 27 | `private static Move move(Standing s, Reading r, int month)` | A standing moved on by a reading, and what moved it: the one place the rules are. |
| 845 | 3 | `public void takeMonth(Game game)` | The month: every kind read, its standing moved on, its figure's month taken and its story told to the inbox. |
| 850 | 20 | `void take(List<Reading> readings, int month, Inbox inbox)` | The same on readings already taken: what a harness gives it. |
| 871 | 13 | `private static void tell(Inbox inbox, Reading r, Standing s, Move m, int month)` |  |
| 885 | 9 | `private static void note(Standing s, double value, boolean again)` |  |

### THE VIEW: the row as it reads now (lines 895-951)

| line | len | member | says |
|---:|---:|---|---|
| 900 | 9 | **type** `public record Alert(Reading reading, Standing standing)` | One alert as the row shows it: the reading and its standing. |
| 902 | 1 | `public Kind kind()` _(in Alerts.Alert)_ |  |
| 903 | 1 | `public boolean isBad()` _(in Alerts.Alert)_ |  |
| 904 | 1 | `public String title()` _(in Alerts.Alert)_ |  |
| 905 | 1 | `public String line()` _(in Alerts.Alert)_ |  |
| 906 | 1 | `public int count()` _(in Alerts.Alert)_ |  |
| 907 | 1 | `public int opened()` _(in Alerts.Alert)_ |  |
| 911 | 15 | **type** `public record View(List<Alert> row, List<Alert> dismissed)` | The row: what is on it, and what the player has put away, each bad first, then the newest. |
| 914 | 1 | `public List<Alert> marks()` _(in Alerts.View)_ | The marks shown: the first eight. |
| 917 | 1 | `public int folded()` _(in Alerts.View)_ | How many the "+N" mark stands for. |
| 920 | 5 | `public Alert of(Kind kind)` _(in Alerts.View)_ | The alert of a kind, on the row or put away, or null when its condition does not hold. |
| 928 | 3 | `public View view(Game game)` | The row as it reads now: the standings against a fresh reading, neither changed. |
| 932 | 12 | `View view(List<Reading> readings, int month)` |  |
| 946 | 5 | `private static int order(Alert a, Alert b)` | Bad before a warning; of the same, the one the row took last; of the same month, the order the kinds are in. |

### WHAT THE PLAYER DOES (lines 952-987)

| line | len | member | says |
|---:|---:|---|---|
| 957 | 3 | `public void dismiss(Game game, Kind kind)` | Put away until it worsens a step, or for a year: the standing notices it is told by count as read, and its story says so. |
| 961 | 9 | `void dismiss(Reading r, int month, Inbox inbox)` |  |
| 972 | 6 | `public void undo(Game game, Kind kind)` | The dismissal taken back: the alert is on the row where it was. |
| 980 | 3 | `public void seen(Game game, Kind kind)` | The player has opened the alert: the standing notices it is told by are read, so the clock does not stop for them again. |
| 984 | 3 | `private static void seen(Inbox inbox, Kind kind, int month)` |  |

### SAVE AND LOAD (lines 988-1022)

| line | len | member | says |
|---:|---:|---|---|
| 993 | 3 | `public List<Standing> all()` | The standings, in the kinds' order: what a save keeps (DataSave.setAlerts copies them). |
| 998 | 1 | `public int takenMonth()` | The month the figures were last taken: 0 before the first. |
| 1004 | 1 | `static boolean inMoney(Kind kind)` | Whether the kind's figure is money: its readings are in Unit.MONEY, and only theirs (AlertsCheck). |
| 1007 | 3 | `public void redenominate(double scale)` | A currency reform: the months kept of a figure in money, in the new money (Game.reformCurrency()); a step counts thresholds and a dismissal is none, so neither moves. |
| 1012 | 10 | `public void restoreFrom(List<Standing> loaded, int takenMonth)` | Takes over a loaded city's standings: none in a save from before the alert row (UX3), which is nothing dismissed and no month of any figure. |

