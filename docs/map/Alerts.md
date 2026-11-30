# Alerts.java - 995 lines · 87 methods · 13 constants · model

`ham/citybuildersim/Alerts.java` - generated 2026-11-30 by CodeMap; line numbers are as of that run.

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

**Uses:** [CityNeeds](CityNeeds.md) (81), [GovernmentView](GovernmentView.md) (15), [Inbox](Inbox.md) (15), [Game](Game.md) (8), [Notice](Notice.md) (7), [Formats](Formats.md) (6), [CareType](CareType.md) (5), [ForeignAccounts](ForeignAccounts.md) (4), [YearBook](YearBook.md) (3), [CapitalFlows](CapitalFlows.md) (3), [LandmassView](LandmassView.md) (2), [HistorySave](HistorySave.md) (2), [Bank](Bank.md) (2), [LandManager](LandManager.md) (1), [Health](Health.md) (1), [PopulationManager](PopulationManager.md) (1), [Migration](Migration.md) (1), [PriceIndex](PriceIndex.md) (1), [BusinessDebtManager](BusinessDebtManager.md) (1)

**Used by (12):** [AlertRow](AlertRow.md), [AlertsCheck](AlertsCheck.md), [AlertsScreen](AlertsScreen.md), [DataSave](DataSave.md), [Frame](Frame.md), [FrameBench](FrameBench.md), [FrameCheck](FrameCheck.md), [Game](Game.md), [Inbox](Inbox.md), [PeopleScreen](PeopleScreen.md), [SaveSlotCheck](SaveSlotCheck.md), [UserInterface](UserInterface.md)

## Sections

| line | section |
|---:|---|
| 69 | THE KINDS, AND THE PAGES THAT MEND THEM |
| 220 | A READING: one kind, as the city stands |
| 335 | · the pieces |
| 385 | · the services |
| 465 | · the people |
| 506 | · the ground and the builders |
| 548 | · the money |
| 636 | · abroad: the four Trade's cards told |
| 665 | · the files |
| 674 | · the steps |
| 716 | THE STANDINGS: what is kept of each kind, and saved |
| 879 | THE VIEW: the row as it reads now |
| 936 | WHAT THE PLAYER DOES |
| 972 | SAVE AND LOAD |

## Enum constants

| line | constant | says |
|---:|---|---|
| 76 | `Alerts.Unit.NONE` | No figure: the condition holds or it does not. |
| 78 | `Alerts.Unit.SHARE` | A share, "62%". |
| 80 | `Alerts.Unit.FINE_SHARE` | A share to a tenth, "2.4%". |
| 82 | `Alerts.Unit.TIMES` | A multiple, "1.6x". |
| 84 | `Alerts.Unit.COUNT` | A headcount or a count of things. |
| 86 | `Alerts.Unit.MONTHS` | Months. |
| 88 | `Alerts.Unit.YEARS` | Years of revenue. |
| 90 | `Alerts.Unit.MONEY` | The model's thousands. |
| 92 | `Alerts.Unit.AREA` | Ground, in square feet. |
| 97 | `Alerts.Page.UTILITIES` |  |
| 97 | `Alerts.Page.ROADS` |  |
| 97 | `Alerts.Page.HEALTHCARE` |  |
| 97 | `Alerts.Page.EDUCATION` |  |
| 98 | `Alerts.Page.SAFETY` |  |
| 98 | `Alerts.Page.HOMES` |  |
| 98 | `Alerts.Page.SHOPS` |  |
| 98 | `Alerts.Page.FOOD_PROMISE` |  |
| 99 | `Alerts.Page.LAND` |  |
| 99 | `Alerts.Page.LANDMASS` |  |
| 99 | `Alerts.Page.BUILDERS` |  |
| 99 | `Alerts.Page.CONSTRUCTION` |  |
| 100 | `Alerts.Page.AUTO_BUILD` |  |
| 100 | `Alerts.Page.FINANCES` |  |
| 100 | `Alerts.Page.RATE` |  |
| 101 | `Alerts.Page.LADDER` |  |
| 101 | `Alerts.Page.BANK` |  |
| 101 | `Alerts.Page.BANK_CAPITAL` |  |
| 101 | `Alerts.Page.LENDING` |  |
| 102 | `Alerts.Page.PENSIONS` |  |
| 102 | `Alerts.Page.WAGES` |  |
| 102 | `Alerts.Page.TAXES` |  |
| 102 | `Alerts.Page.MONEY` |  |
| 103 | `Alerts.Page.GOVERNMENT` |  |
| 103 | `Alerts.Page.WORK` |  |
| 103 | `Alerts.Page.PEOPLE` |  |
| 103 | `Alerts.Page.REPORTS` |  |
| 104 | `Alerts.Page.RESERVES` |  |
| 104 | `Alerts.Page.LEAVING` |  |
| 104 | `Alerts.Page.DOLLAR_DEBT` |  |
| 104 | `Alerts.Page.SAVES` |  |
| 118 | `Alerts.Kind.POWER` |  |
| 119 | `Alerts.Kind.WATER` |  |
| 120 | `Alerts.Kind.STREETS` |  |
| 121 | `Alerts.Kind.HIGHWAYS` |  |
| 122 | `Alerts.Kind.GENERAL_CARE` |  |
| 123 | `Alerts.Kind.CHILDCARE` |  |
| 124 | `Alerts.Kind.SENIOR_CARE` |  |
| 125 | `Alerts.Kind.DEAD` |  |
| 126 | `Alerts.Kind.PLOTS` |  |
| 127 | `Alerts.Kind.DISEASE` |  |
| 128 | `Alerts.Kind.SCHOOLS` |  |
| 129 | `Alerts.Kind.COLLEGES` |  |
| 130 | `Alerts.Kind.CRIME` |  |
| 131 | `Alerts.Kind.CELLS` |  |
| 132 | `Alerts.Kind.HOMES` |  |
| 133 | `Alerts.Kind.FOOD` |  |
| 134 | `Alerts.Kind.LAND` |  |
| 135 | `Alerts.Kind.ISLANDS` |  |
| 136 | `Alerts.Kind.BUILDERS` |  |
| 137 | `Alerts.Kind.OVERTIME` |  |
| 138 | `Alerts.Kind.AUTO_BUILD` |  |
| 139 | `Alerts.Kind.TREASURY` |  |
| 140 | `Alerts.Kind.BANK` |  |
| 141 | `Alerts.Kind.BANK_MINIMUM` |  |
| 142 | `Alerts.Kind.BORROWING` |  |
| 143 | `Alerts.Kind.FALLS_DUE` |  |
| 144 | `Alerts.Kind.PENSIONS` |  |
| 145 | `Alerts.Kind.WAGES` |  |
| 146 | `Alerts.Kind.BUDGET` |  |
| 147 | `Alerts.Kind.PRICES` |  |
| 148 | `Alerts.Kind.DEFLATION` |  |
| 149 | `Alerts.Kind.BUSTS` |  |
| 150 | `Alerts.Kind.WEALTH` |  |
| 151 | `Alerts.Kind.OUT_OF_WORK` |  |
| 152 | `Alerts.Kind.POPULATION` |  |
| 153 | `Alerts.Kind.OUTPUT` |  |
| 154 | `Alerts.Kind.IMPORT_COVER` |  |
| 155 | `Alerts.Kind.MONEY_LEAVING` |  |
| 156 | `Alerts.Kind.DOLLAR_DEBT` |  |
| 157 | `Alerts.Kind.AUTOSAVE` |  |
| 793 | `Alerts.Move.NONE` |  |
| 793 | `Alerts.Move.OPENED` |  |
| 793 | `Alerts.Move.SAME` |  |
| 793 | `Alerts.Move.BACK_WORSE` |  |
| 793 | `Alerts.Move.BACK_YEAR` |  |
| 793 | `Alerts.Move.CLEARED` |  |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 34 | `Alerts.TREND_MONTHS` | `24` | How many months of an alert's figure are kept, and drawn on its page. |
| 37 | `Alerts.RETURN_MONTHS` | `12` | How long a dismissal holds while the condition does: a year on, the alert is back. |
| 40 | `Alerts.SAME_MONTHS` | `3` | How long after an alert cleared the same condition back is the same alert: its opening and its dismissal stand, so a figure that sits on its line does not open a new one each month. |
| 43 | `Alerts.SHOWN` | `8` | How many marks the row shows; the rest fold into one "+N". |
| 46 | `Alerts.OUT_OF_WORK` | `.07` | Out of work past this share of the workforce is high, and an amber mark: the People page's line (PeopleScreen.OUT_OF_WORK_HIGH). |
| 49 | `Alerts.POPULATION_FALL` | `.005` | A city that lost this share of its people in twelve months is shrinking: past it an amber mark (the strip's month net flickers; a year of it does not). |
| 52 | `Alerts.OUTPUT_FALL` | `.0005` | Real output down by more than this in twelve months is falling: under it the strip reads "flat". |
| 55 | `Alerts.DEFLATION` | `.10` | Prices falling faster than this a year are collapsing, whatever the target: the strip's red (UserInterface.STRIP_DEFLATION_ALARM). |
| 58 | `Alerts.SICK_STEPS` | `{ CityNeeds.SICK_YELLOW, CityNeeds.SICK_RED,.20,.30,.50 }` | What a running outbreak worsens by: the shares of the workforce off sick. |
| 61 | `Alerts.SERVED_STEPS` | `{ 1,.75,.50,.25,.10 }` | What a served share worsens by past its red line: the shares of the need still met. |
| 64 | `Alerts.NO_ROOM` | `1e6` | A bank's strain past this has no share to say: there is no room at all under what it has lent (Bank.strain()). |
| 67 | `Alerts.SHARE_STEPS` | `{.40,.60,.80 }` | What a share that is worse as it rises worsens by past its red line. |
| 180 | `Alerts.CONDITIONS` | `Map.ofEntries(Map.entry("shedding", List.of(Kind.BUILDERS)), Map.entry("landl...` | The inbox's conditions that are an alert's, and the kinds each is told by. |

## Fields (state)

| line | field | says |
|---:|---|---|
| 106 | `private final String label` |  |
| 159 | `private final String label, means` |  |
| 312 | `private final Game game` |  |
| 313 | `private final Inbox inbox` |  |
| 314 | `private final Map<CityNeeds.Kind, List<CityNeeds.Need>> needs` |  |
| 315 | `private final EnumMap<Kind, Reading> out` |  |
| 723 | `private String kind` |  |
| 725 | `private int opened, cleared` | The month it opened, 0 for never; the month it cleared, 0 while it holds. |
| 727 | `private int shown` | The month the row last took it: its opening, or its return. |
| 729 | `private int dismissed, dismissedStep` | The month the player put it away, 0 while it is on the row; and the step it stood at, and whether it was red. |
| 730 | `private boolean dismissedBad` |  |
| 732 | `private int step` | Its step at the last reading. |
| 734 | `private List<Double> values` | Its figure, a month each, the newest last; null for a month with none. |
| 795 | `private final EnumMap<Kind, Standing> standings` |  |
| 798 | `private int taken` | The month the figures were last taken. |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 31 | 965 | **type** `public final class Alerts` | Every open condition the game warns of, one entry a kind, and what the player has put away. |

### THE KINDS, AND THE PAGES THAT MEND THEM (lines 69-219)

| line | len | member | says |
|---:|---:|---|---|
| 74 | 20 | **type** `public enum Unit` | How a kind's figure is written. |
| 96 | 16 | **type** `public enum Page` | A page that mends an alert: what a button opens, and the words on it. |
| 108 | 1 | `Page(String label)` _(in Alerts.Page)_ |  |
| 110 | 1 | `public String label()` _(in Alerts.Page)_ |  |
| 117 | 61 | **type** `public enum Kind` | What an alert is about, one a page that mends it: the order a city is built in, which is the row's order inside a month. |
| 161 | 4 | `Kind(String label, String means)` _(in Alerts.Kind)_ |  |
| 167 | 1 | `public String label()` _(in Alerts.Kind)_ | The kind's short name, for a list and the page's path. |
| 170 | 1 | `public String means()` _(in Alerts.Kind)_ | What it is to the city, in a sentence or two. |
| 173 | 4 | `static Kind named(String name)` _(in Alerts.Kind)_ | The kind saved under this name, or null: a save from a later version. |
| 194 | 7 | `public static List<Kind> kindsOf(String noticeKey)` | The kinds an inbox notice is told by, empty for a letter: what happened once and is read once (the bank's letters, a rollover's sale, the gold's, a technology found, a demolition done). |
| 203 | 3 | `public static boolean isLetter(Notice notice)` | Whether a notice is a letter: it stays in the inbox and is never a mark. |
| 208 | 6 | `private static GovernmentView.Band wealthBand(String key)` | The wealth band a standing notice's key names, or null for another key. |
| 216 | 3 | `private static boolean isWarned(GovernmentView.Band band)` | The wealth bands a mark warns of: short of money at one end, sitting on it at the other. |

### A READING: one kind, as the city stands (lines 220-715)

| line | len | member | says |
|---:|---:|---|---|
| 239 | 47 | **type** `public record Reading(Kind kind, boolean holds, boolean bad, double value, double[] steps, boolean higherWo...` | One kind as the city stands. |
| 243 | 3 | `{ ... }` _(in Alerts.Reading)_ | A row's reading and the hot money's reason start in the small letters their own places want: here the line stands alone, a sentence. |
| 248 | 3 | `public int step()` _(in Alerts.Reading)_ | How many of its steps the figure has crossed, at least 1 while it holds and 0 while it does not. |
| 253 | 6 | `public int crossed()` _(in Alerts.Reading)_ | How many of its steps the figure has crossed, whatever holds. |
| 261 | 3 | `public String figure()` _(in Alerts.Reading)_ | The figure in words, or "" where there is none. |
| 266 | 3 | `public boolean hasFigure()` _(in Alerts.Reading)_ | Whether the figure is one with steps to draw its months against. |
| 271 | 4 | `public String crossedWords()` _(in Alerts.Reading)_ | The threshold the figure last crossed, in words; "" where there is none. |
| 277 | 3 | `public String nextWords()` _(in Alerts.Reading)_ | The next threshold its figure would cross, in words; "" where there is none past this one. |
| 282 | 3 | `public String pastWords(int step)` _(in Alerts.Reading)_ | The figure that brings it back once it has been put away at a step, in words; "" where none is past it. |
| 288 | 15 | `public static String words(Unit unit, double v)` | A figure in a kind's unit. |
| 305 | 3 | `public static List<Reading> measure(Game game)` | Every kind as the city stands, in the kinds' order: those open and those not, since the figure of one that is not is what its trend draws. |
| 310 | 405 | **type** `private static final class Measure` | The reading of the city: a fresh one a measure, gone with it. |
| 317 | 5 | `Measure(Game game)` _(in Alerts.Measure)_ |  |
| 323 | 11 | `List<Reading> all()` _(in Alerts.Measure)_ |  |
| 337 | 3 | `private static Reading none(Kind k)` _(in Alerts.Measure)_ |  |
| 341 | 4 | `private CityNeeds.Need need(CityNeeds.Kind kind)` _(in Alerts.Measure)_ |  |
| 346 | 4 | `private CityNeeds.Need care(CareType type)` _(in Alerts.Measure)_ |  |
| 351 | 4 | `private void put(Kind k, boolean holds, boolean bad, double value, double[] steps, boolean higherWorse, Unit unit, String title...` _(in Alerts.Measure)_ |  |
| 357 | 4 | `private void row(Kind k, CityNeeds.Need n, double value, double[] steps, boolean higherWorse, Unit unit, String title, Page...p...` _(in Alerts.Measure)_ | A row of NEEDS YOU whose own figure is the alert's: open while the row is listed, red while the row is. |
| 363 | 7 | `private void served(Kind k, CityNeeds.Need n, String subject, Page page)` _(in Alerts.Measure)_ | A served row: its figure the share of the need still met. |
| 371 | 4 | `private List<String> body(String key)` _(in Alerts.Measure)_ |  |
| 376 | 3 | `private boolean stands(String key)` _(in Alerts.Measure)_ |  |
| 380 | 4 | `private String title(String key, String otherwise)` _(in Alerts.Measure)_ |  |
| 387 | 53 | `private void services()` _(in Alerts.Measure)_ |  |
| 442 | 22 | `private void higherSchools()` _(in Alerts.Measure)_ | The schools above the ladder, one mark: a count of those listed, and the one with the fewest seats for who would come. |
| 467 | 28 | `private void people()` _(in Alerts.Measure)_ |  |
| 497 | 8 | `private static double yearOf(HistorySave h, String series)` _(in Alerts.Measure)_ | A recorded stock against itself a year before, as a change; not a number in a city's first year. |
| 508 | 39 | `private void ground()` _(in Alerts.Measure)_ |  |
| 550 | 85 | `private void money()` _(in Alerts.Measure)_ |  |
| 638 | 26 | `private void abroad()` _(in Alerts.Measure)_ |  |
| 667 | 6 | `private void files()` _(in Alerts.Measure)_ |  |
| 676 | 3 | `private static double finite(double v)` _(in Alerts.Measure)_ |  |
| 681 | 6 | `private static double[] below(double[] lines)` _(in Alerts.Measure)_ | A served row's two lines, then the shares under its red one. |
| 689 | 3 | `private static double[] above(double yellow, double red)` _(in Alerts.Measure)_ | Two lines that are worse as they rise, then 1-2-5 of each size past the second, to five thousand. |
| 694 | 3 | `private static double[] counts(double yellow, double red)` _(in Alerts.Measure)_ | The same for a headcount, to fifty million. |
| 698 | 5 | `private static double[] rising(double yellow, double red, double most)` _(in Alerts.Measure)_ |  |
| 704 | 6 | `private static double[] joined(double first, double[] rest)` _(in Alerts.Measure)_ |  |
| 711 | 3 | `private static double[] array(List<Double> s)` _(in Alerts.Measure)_ |  |

### THE STANDINGS: what is kept of each kind, and saved (lines 716-878)

| line | len | member | says |
|---:|---:|---|---|
| 721 | 70 | **type** `public static final class Standing implements Cloneable` | One kind's standing: when it opened, what the player did with it, and its figure's months. |
| 737 | 1 | `Standing()` _(in Alerts.Standing)_ | Gson needs it. |
| 739 | 1 | `Standing(Kind kind)` _(in Alerts.Standing)_ |  |
| 742 | 9 | `Standing copy()` _(in Alerts.Standing)_ | A copy that shares nothing with this one: the autosave is written on another thread (SaveCopy). |
| 752 | 1 | `public Kind kind()` _(in Alerts.Standing)_ |  |
| 753 | 1 | `public int opened()` _(in Alerts.Standing)_ |  |
| 754 | 1 | `public int shown()` _(in Alerts.Standing)_ |  |
| 755 | 1 | `public int cleared()` _(in Alerts.Standing)_ |  |
| 756 | 1 | `public int step()` _(in Alerts.Standing)_ |  |
| 759 | 1 | `public boolean isOpen()` _(in Alerts.Standing)_ | Whether its condition held when it was last read. |
| 762 | 1 | `public boolean isDismissed()` _(in Alerts.Standing)_ | Whether the player has put it away and it has not come back. |
| 764 | 1 | `public int dismissedMonth()` _(in Alerts.Standing)_ |  |
| 765 | 1 | `public int dismissedStep()` _(in Alerts.Standing)_ |  |
| 766 | 1 | `public boolean dismissedBad()` _(in Alerts.Standing)_ |  |
| 769 | 5 | `private void putAway(Reading r, int month)` _(in Alerts.Standing)_ | Put away at what a reading reads. |
| 776 | 4 | `private void putBack()` _(in Alerts.Standing)_ | Back on the row, or never off it. |
| 782 | 1 | `public int returnMonth()` _(in Alerts.Standing)_ | The month it is back by, if it still holds. |
| 785 | 5 | `public double[] trend()` _(in Alerts.Standing)_ | Its figure's months, the newest last; not a number for a month with none. |
| 793 | 1 | **type** `private enum Move` | What a reading did to a standing. |
| 801 | 27 | `private static Move move(Standing s, Reading r, int month)` | A standing moved on by a reading, and what moved it: the one place the rules are. |
| 833 | 3 | `public void takeMonth(Game game)` | The month: every kind read, its standing moved on, its figure's month taken and its story told to the inbox. |
| 838 | 16 | `void take(List<Reading> readings, int month, Inbox inbox)` | The same on readings already taken: what a harness gives it. |
| 855 | 13 | `private static void tell(Inbox inbox, Reading r, Standing s, Move m, int month)` |  |
| 869 | 9 | `private static void note(Standing s, double value, boolean again)` |  |

### THE VIEW: the row as it reads now (lines 879-935)

| line | len | member | says |
|---:|---:|---|---|
| 884 | 9 | **type** `public record Alert(Reading reading, Standing standing)` | One alert as the row shows it: the reading and its standing. |
| 886 | 1 | `public Kind kind()` _(in Alerts.Alert)_ |  |
| 887 | 1 | `public boolean isBad()` _(in Alerts.Alert)_ |  |
| 888 | 1 | `public String title()` _(in Alerts.Alert)_ |  |
| 889 | 1 | `public String line()` _(in Alerts.Alert)_ |  |
| 890 | 1 | `public int count()` _(in Alerts.Alert)_ |  |
| 891 | 1 | `public int opened()` _(in Alerts.Alert)_ |  |
| 895 | 15 | **type** `public record View(List<Alert> row, List<Alert> dismissed)` | The row: what is on it, and what the player has put away, each bad first, then the newest. |
| 898 | 1 | `public List<Alert> marks()` _(in Alerts.View)_ | The marks shown: the first eight. |
| 901 | 1 | `public int folded()` _(in Alerts.View)_ | How many the "+N" mark stands for. |
| 904 | 5 | `public Alert of(Kind kind)` _(in Alerts.View)_ | The alert of a kind, on the row or put away, or null when its condition does not hold. |
| 912 | 3 | `public View view(Game game)` | The row as it reads now: the standings against a fresh reading, neither changed. |
| 916 | 12 | `View view(List<Reading> readings, int month)` |  |
| 930 | 5 | `private static int order(Alert a, Alert b)` | Bad before a warning; of the same, the one the row took last; of the same month, the order the kinds are in. |

### WHAT THE PLAYER DOES (lines 936-971)

| line | len | member | says |
|---:|---:|---|---|
| 941 | 3 | `public void dismiss(Game game, Kind kind)` | Put away until it worsens a step, or for a year: the standing notices it is told by count as read, and its story says so. |
| 945 | 9 | `void dismiss(Reading r, int month, Inbox inbox)` |  |
| 956 | 6 | `public void undo(Game game, Kind kind)` | The dismissal taken back: the alert is on the row where it was. |
| 964 | 3 | `public void seen(Game game, Kind kind)` | The player has opened the alert: the standing notices it is told by are read, so the clock does not stop for them again. |
| 968 | 3 | `private static void seen(Inbox inbox, Kind kind, int month)` |  |

### SAVE AND LOAD (lines 972-995)

| line | len | member | says |
|---:|---:|---|---|
| 977 | 3 | `public List<Standing> all()` | The standings, in the kinds' order: what a save keeps (DataSave.setAlerts copies them). |
| 982 | 1 | `public int takenMonth()` | The month the figures were last taken: 0 before the first. |
| 985 | 10 | `public void restoreFrom(List<Standing> loaded, int takenMonth)` | Takes over a loaded city's standings: none in a save from before the alert row (UX3), which is nothing dismissed and no month of any figure. |

