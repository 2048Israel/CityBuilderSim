# Alerts.java - 1,222 lines · 114 methods · 14 constants · model

`ham/citybuildersim/Alerts.java` - generated 2026-12-15 by CodeMap; line numbers are as of that run.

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
> 
> <p>THE COLOUR IS THE ONE VERDICT (UX17, 2026-12-01). A mark is red while its need's verdict is
> ({@link CityNeeds.Need#verdictLevel()}), what the sidebar's circle, Build's ring and the need's page are coloured
> by, and amber otherwise; it was red by NEEDS YOU's list, so a road at 104 to 111% served was a red mark beside an
> amber "tight" circle. Three things are read apart:
> <ul><li>WHETHER IT IS OPEN is still the list's line (and the inbox's, for general care), so no alert is lost; with
> it, whenever the verdict is red.
> <li>ITS STEPS are the figure's: the list's two lines and the shares under them, the whole of it among them. A served
> need turns red where its step at 100% is crossed, under 100% and never at it.
> <li>ITS RETURN reads those steps and that red, and no margin of its own: the mark has to be the circle's colour at
> every redraw, and a figure that sits on its line is held by {@link #SAME_MONTHS} and the step it was put away at. A
> building that opens is no worsening: the verdict is not eased while one is on site, so nothing turns red when it is done.
> </ul>

**Uses:** [CityNeeds](CityNeeds.md) (87), [GovernmentView](GovernmentView.md) (16), [Inbox](Inbox.md) (15), [Game](Game.md) (9), [Notice](Notice.md) (7), [Formats](Formats.md) (7), [BuildAdvice](BuildAdvice.md) (5), [CareType](CareType.md) (5), [ForeignAccounts](ForeignAccounts.md) (4), [YearBook](YearBook.md) (3), [Bank](Bank.md) (3), [CapitalFlows](CapitalFlows.md) (3), [LandmassView](LandmassView.md) (2), [HistorySave](HistorySave.md) (2), [LandManager](LandManager.md) (1), [Health](Health.md) (1), [PopulationManager](PopulationManager.md) (1), [Migration](Migration.md) (1), [PriceIndex](PriceIndex.md) (1), [BusinessDebtManager](BusinessDebtManager.md) (1)

**Used by (28):** [AlertRow](AlertRow.md), [AlertsBench](AlertsBench.md), [AlertsCheck](AlertsCheck.md), [AlertsScreen](AlertsScreen.md), [DataSave](DataSave.md), [FirstHour](FirstHour.md), [FirstHourBench](FirstHourBench.md), [FirstHourCheck](FirstHourCheck.md), [Frame](Frame.md), [FrameBench](FrameBench.md), [FrameCheck](FrameCheck.md), [FundCheck](FundCheck.md), [Game](Game.md), [GovernmentViewCheck](GovernmentViewCheck.md), [HeadlineTile](HeadlineTile.md), [Inbox](Inbox.md), [InboxCheck](InboxCheck.md), [KeptCheck](KeptCheck.md), [Money](Money.md), [MoneyBench](MoneyBench.md), [PanelPagesCheck](PanelPagesCheck.md), [SaveCompatibilityCheck](SaveCompatibilityCheck.md), [SaveSlotCheck](SaveSlotCheck.md), [SoundBench](SoundBench.md), [SoundCheck](SoundCheck.md), [Tour](Tour.md), [UserInterface](UserInterface.md), [WaterStaffCheck](WaterStaffCheck.md)

## Sections

| line | section |
|---:|---|
| 85 | THE KINDS, AND THE PAGES THAT MEND THEM |
| 276 | A READING: one kind, as the city stands |
| 423 | · the pieces |
| 489 | · the services |
| 578 | · the people |
| 619 | · the ground and the builders |
| 661 | · the money |
| 759 | · abroad: the four Trade's cards told |
| 793 | · the files |
| 811 | · the steps |
| 854 | THE STANDINGS: what is kept of each kind, and saved |
| 1038 | THE VIEW: the row as it reads now |
| 1152 | WHAT THE PLAYER DOES |
| 1188 | SAVE AND LOAD |

## Enum constants

| line | constant | says |
|---:|---|---|
| 92 | `Alerts.Unit.NONE` | No figure: the condition holds or it does not. |
| 94 | `Alerts.Unit.SHARE` | A share, "62%". |
| 96 | `Alerts.Unit.FINE_SHARE` | A share to a tenth, "2.4%". |
| 98 | `Alerts.Unit.TIMES` | A multiple, "1.6x". |
| 100 | `Alerts.Unit.COUNT` | A headcount or a count of things. |
| 102 | `Alerts.Unit.MONTHS` | Months. |
| 104 | `Alerts.Unit.YEARS` | Years of revenue. |
| 106 | `Alerts.Unit.MONEY` | The model's thousands. |
| 108 | `Alerts.Unit.AREA` | Ground, in square feet. |
| 113 | `Alerts.Page.UTILITIES` |  |
| 113 | `Alerts.Page.ROADS` |  |
| 113 | `Alerts.Page.HEALTHCARE` |  |
| 113 | `Alerts.Page.HEALTH` |  |
| 113 | `Alerts.Page.EDUCATION` |  |
| 114 | `Alerts.Page.SAFETY` |  |
| 114 | `Alerts.Page.HOMES` |  |
| 114 | `Alerts.Page.SHOPS` |  |
| 114 | `Alerts.Page.FOOD_PROMISE` |  |
| 115 | `Alerts.Page.LAND` |  |
| 115 | `Alerts.Page.LANDMASS` |  |
| 115 | `Alerts.Page.BUILDERS` |  |
| 115 | `Alerts.Page.CONSTRUCTION` |  |
| 116 | `Alerts.Page.AUTO_BUILD` |  |
| 116 | `Alerts.Page.FINANCES` |  |
| 116 | `Alerts.Page.RATE` |  |
| 117 | `Alerts.Page.LADDER` |  |
| 117 | `Alerts.Page.BANK` |  |
| 117 | `Alerts.Page.BANK_CAPITAL` |  |
| 117 | `Alerts.Page.LENDING` |  |
| 118 | `Alerts.Page.PENSIONS` |  |
| 118 | `Alerts.Page.WAGES` |  |
| 118 | `Alerts.Page.TAXES` |  |
| 118 | `Alerts.Page.MONEY` |  |
| 119 | `Alerts.Page.GOVERNMENT` |  |
| 119 | `Alerts.Page.WORK` |  |
| 119 | `Alerts.Page.PEOPLE` |  |
| 119 | `Alerts.Page.REPORTS` |  |
| 120 | `Alerts.Page.RESERVES` |  |
| 120 | `Alerts.Page.LEAVING` |  |
| 120 | `Alerts.Page.DOLLAR_DEBT` |  |
| 120 | `Alerts.Page.SAVES` |  |
| 122 | `Alerts.Page.SERVICES` | The pages a group of alerts is answered by as a whole (UX23, the Alerts page's group heads): never a kind's own page. |
| 122 | `Alerts.Page.INFRASTRUCTURE` |  |
| 122 | `Alerts.Page.SECTORS` |  |
| 136 | `Alerts.Group.PEOPLE` |  |
| 136 | `Alerts.Group.SERVICES` |  |
| 136 | `Alerts.Group.GROUND` |  |
| 137 | `Alerts.Group.MONEY` |  |
| 137 | `Alerts.Group.BUSINESS` |  |
| 137 | `Alerts.Group.GAME` |  |
| 172 | `Alerts.Kind.POWER` |  |
| 173 | `Alerts.Kind.WATER` |  |
| 174 | `Alerts.Kind.STREETS` |  |
| 175 | `Alerts.Kind.HIGHWAYS` |  |
| 176 | `Alerts.Kind.GENERAL_CARE` |  |
| 177 | `Alerts.Kind.CHILDCARE` |  |
| 178 | `Alerts.Kind.SENIOR_CARE` |  |
| 179 | `Alerts.Kind.DEAD` |  |
| 180 | `Alerts.Kind.PLOTS` |  |
| 181 | `Alerts.Kind.DISEASE` |  |
| 182 | `Alerts.Kind.SCHOOLS` |  |
| 183 | `Alerts.Kind.COLLEGES` |  |
| 184 | `Alerts.Kind.CRIME` |  |
| 185 | `Alerts.Kind.CELLS` |  |
| 186 | `Alerts.Kind.HOMES` |  |
| 187 | `Alerts.Kind.FOOD` |  |
| 188 | `Alerts.Kind.LAND` |  |
| 189 | `Alerts.Kind.ISLANDS` |  |
| 190 | `Alerts.Kind.BUILDERS` |  |
| 191 | `Alerts.Kind.OVERTIME` |  |
| 192 | `Alerts.Kind.AUTO_BUILD` |  |
| 193 | `Alerts.Kind.TREASURY` |  |
| 194 | `Alerts.Kind.BANK` |  |
| 195 | `Alerts.Kind.BANK_MINIMUM` |  |
| 196 | `Alerts.Kind.BORROWING` |  |
| 197 | `Alerts.Kind.FALLS_DUE` |  |
| 198 | `Alerts.Kind.PENSIONS` |  |
| 199 | `Alerts.Kind.WAGES` |  |
| 200 | `Alerts.Kind.BUDGET` |  |
| 201 | `Alerts.Kind.PRICES` |  |
| 202 | `Alerts.Kind.DEFLATION` |  |
| 203 | `Alerts.Kind.BUSTS` |  |
| 204 | `Alerts.Kind.WEALTH` |  |
| 205 | `Alerts.Kind.OUT_OF_WORK` |  |
| 206 | `Alerts.Kind.POPULATION` |  |
| 207 | `Alerts.Kind.OUTPUT` |  |
| 208 | `Alerts.Kind.IMPORT_COVER` |  |
| 209 | `Alerts.Kind.MONEY_LEAVING` |  |
| 210 | `Alerts.Kind.DOLLAR_DEBT` |  |
| 211 | `Alerts.Kind.AUTOSAVE` |  |
| 931 | `Alerts.Move.NONE` |  |
| 931 | `Alerts.Move.OPENED` |  |
| 931 | `Alerts.Move.SAME` |  |
| 931 | `Alerts.Move.BACK_WORSE` |  |
| 931 | `Alerts.Move.BACK_YEAR` |  |
| 931 | `Alerts.Move.CLEARED` |  |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 50 | `Alerts.TREND_MONTHS` | `24` | How many months of an alert's figure are kept, and drawn on its page. |
| 53 | `Alerts.RETURN_MONTHS` | `12` | How long a dismissal holds while the condition does: a year on, the alert is back. |
| 56 | `Alerts.SAME_MONTHS` | `3` | How long after an alert cleared the same condition back is the same alert: its opening and its dismissal stand, so a figure that sits on its line does not open a new one each month. |
| 59 | `Alerts.SHOWN` | `8` | How many marks the row shows; the rest fold into one "+N". |
| 62 | `Alerts.OUT_OF_WORK` | `CityNeeds.JOBLESS_HIGH` | Out of work past this share of the workforce is high, and a mark, red where the Jobs circle is (CityNeeds.joblessLevel()): CityNeeds' line (UX4), the People page's and the sidebar's. |
| 65 | `Alerts.POPULATION_FALL` | `.005` | A city that lost this share of its people in twelve months is shrinking: past it an amber mark (the strip's month net flickers; a year of it does not). |
| 68 | `Alerts.OUTPUT_FALL` | `.0005` | Real output down by more than this in twelve months is falling: under it the strip reads "flat". |
| 71 | `Alerts.DEFLATION` | `.10` | Prices falling faster than this a year are collapsing, whatever the target: the strip's red (UserInterface.STRIP_DEFLATION_ALARM). |
| 74 | `Alerts.SICK_STEPS` | `{ CityNeeds.SICK_YELLOW, CityNeeds.SICK_RED,.20,.30,.50 }` | What a running outbreak worsens by: the shares of the workforce off sick. |
| 77 | `Alerts.SERVED_STEPS` | `{ 1,.75,.50,.25,.10 }` | What a served share worsens by past its red line: the shares of the need still met. |
| 80 | `Alerts.NO_ROOM` | `1e6` | A bank's strain past this has no share to say: there is no room at all under what it has lent (Bank.strain()). |
| 83 | `Alerts.SHARE_STEPS` | `{.40,.60,.80 }` | What a share that is worse as it rises worsens by past its red line. |
| 234 | `Alerts.CONDITIONS` | `Map.ofEntries(Map.entry("shedding", List.of(Kind.BUILDERS)), Map.entry("landl...` | The inbox's conditions that are an alert's, and the kinds each is told by. |
| 1201 | `Alerts.IN_MONEY` | `EnumSet.of(Kind.TREASURY)` | The kinds whose figure is the city's money, not a share, a count or months: what a currency reform divides. |

## Fields (state)

| line | field | says |
|---:|---|---|
| 124 | `private final String label` |  |
| 139 | `private final String label` |  |
| 140 | `private final Page home` |  |
| 213 | `private final String label, means` |  |
| 400 | `private final Game game` |  |
| 401 | `private final Inbox inbox` |  |
| 402 | `private final Map<CityNeeds.Kind, List<CityNeeds.Need>> needs` |  |
| 403 | `private final EnumMap<Kind, Reading> out` |  |
| 861 | `private String kind` |  |
| 863 | `private int opened, cleared` | The month it opened, 0 for never; the month it cleared, 0 while it holds. |
| 865 | `private int shown` | The month the row last took it: its opening, or its return. |
| 867 | `private int dismissed, dismissedStep` | The month the player put it away, 0 while it is on the row; and the step it stood at, and whether it was red. |
| 868 | `private boolean dismissedBad` |  |
| 870 | `private int step` | Its step at the last reading. |
| 872 | `private List<Double> values` | Its figure, a month each, the newest last; null for a month with none. |
| 933 | `private final EnumMap<Kind, Standing> standings` |  |
| 936 | `private int taken` | The month the figures were last taken. |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 47 | 1176 | **type** `public final class Alerts` | Every open condition the game warns of, one entry a kind, and what the player has put away. |

### THE KINDS, AND THE PAGES THAT MEND THEM (lines 85-275)

| line | len | member | says |
|---:|---:|---|---|
| 90 | 20 | **type** `public enum Unit` | How a kind's figure is written. |
| 112 | 18 | **type** `public enum Page` | A page that mends an alert: what a button opens, and the words on it. |
| 126 | 1 | `Page(String label)` _(in Alerts.Page)_ |  |
| 128 | 1 | `public String label()` _(in Alerts.Page)_ |  |
| 135 | 18 | **type** `public enum Group` | The page an alert is answered by, as the Alerts page groups its rows (UX23): the needs' order, people, services, the ground, the money, the business, and the game's own last. |
| 142 | 4 | `Group(String label, Page home)` _(in Alerts.Group)_ |  |
| 148 | 1 | `public String label()` _(in Alerts.Group)_ | The head's name. |
| 151 | 1 | `public Page home()` _(in Alerts.Group)_ | The page the head's link opens. |
| 155 | 11 | `public static Group groupOf(Kind kind)` | The group an alert's kind is answered in: the page of the people, of the services, of the ground and the works on it, of the money, of the firms, or the game's. |
| 171 | 61 | **type** `public enum Kind` | What an alert is about, one a page that mends it: the order a city is built in, which is the row's order inside a month. |
| 215 | 4 | `Kind(String label, String means)` _(in Alerts.Kind)_ |  |
| 221 | 1 | `public String label()` _(in Alerts.Kind)_ | The kind's short name, for a list and the page's path. |
| 224 | 1 | `public String means()` _(in Alerts.Kind)_ | What it is to the city, in a sentence or two. |
| 227 | 4 | `static Kind named(String name)` _(in Alerts.Kind)_ | The kind saved under this name, or null: a save from a later version. |
| 250 | 7 | `public static List<Kind> kindsOf(String noticeKey)` | The kinds an inbox notice is told by, empty for a letter: what happened once and is read once (the bank's letters, a rollover's sale, the gold's, a technology found, a demolition done). |
| 259 | 3 | `public static boolean isLetter(Notice notice)` | Whether a notice is a letter: it stays in the inbox and is never a mark. |
| 264 | 6 | `private static GovernmentView.Band wealthBand(String key)` | The wealth band a standing notice's key names, or null for another key. |
| 272 | 3 | `private static boolean isWarned(GovernmentView.Band band)` | The wealth bands a mark warns of: short of money at one end, sitting on it at the other. |

### A READING: one kind, as the city stands (lines 276-853)

| line | len | member | says |
|---:|---:|---|---|
| 296 | 71 | **type** `public record Reading(Kind kind, boolean holds, boolean bad, double value, double[] steps, boolean higherWo...` | One kind as the city stands. |
| 300 | 4 | `{ ... }` _(in Alerts.Reading)_ | A row's reading and the hot money's reason start in the small letters their own places want: here the line stands alone, a sentence. |
| 306 | 4 | `public Reading(Kind kind, boolean holds, boolean bad, double value, double[] steps, boolean higherWorse, int atLeast, Unit unit...` _(in Alerts.Reading)_ | A reading whose figure is its value in its unit: the one most kinds are. |
| 312 | 3 | `Reading headed(String headline)` _(in Alerts.Reading)_ | The same reading whose figure prints this: the number its line is about (CHECK 4). |
| 317 | 3 | `public int step()` _(in Alerts.Reading)_ | How many of its steps the figure has crossed, at least 1 while it holds and 0 while it does not. |
| 322 | 6 | `public int crossed()` _(in Alerts.Reading)_ | How many of its steps the figure has crossed, whatever holds. |
| 330 | 3 | `public String figure()` _(in Alerts.Reading)_ | The figure in words, or "" where there is none. |
| 335 | 3 | `public String valueWords()` _(in Alerts.Reading)_ | The reading, in the same units as its trend and thresholds. |
| 340 | 3 | `public boolean hasFigure()` _(in Alerts.Reading)_ | Whether the figure is one with steps to draw its months against. |
| 345 | 4 | `public String crossedWords()` _(in Alerts.Reading)_ | The threshold the figure last crossed, in words; "" where there is none. |
| 351 | 3 | `public String nextWords()` _(in Alerts.Reading)_ | The next threshold its figure would cross, in words; "" where there is none past this one. |
| 356 | 3 | `public String pastWords(int step)` _(in Alerts.Reading)_ | The figure that brings it back once it has been put away at a step, in words; "" where none is past it. |
| 361 | 5 | `public BuildAdvice.Suggestion answeredBy(List<BuildAdvice.Suggestion> advice)` _(in Alerts.Reading)_ | The first of Build's suggestions that is for the need it reads: the whole measure, its kind of care or its school with it; null for none. |
| 373 | 1 | `public static String trustWords(double credibility)` | How far the city believes the bank, a whole per cent, floored so a trust under CityNeeds.TRUST_RED never reads as half: "29%" for 29.6%. |
| 376 | 15 | `public static String words(Unit unit, double v)` | A figure in a kind's unit. |
| 393 | 3 | `public static List<Reading> measure(Game game)` | Every kind as the city stands, in the kinds' order: those open and those not, since the figure of one that is not is what its trend draws. |
| 398 | 455 | **type** `private static final class Measure` | The reading of the city: a fresh one a measure, gone with it. |
| 405 | 5 | `Measure(Game game)` _(in Alerts.Measure)_ |  |
| 411 | 11 | `List<Reading> all()` _(in Alerts.Measure)_ |  |
| 426 | 4 | `private void headed(Kind k, String figure)` _(in Alerts.Measure)_ | A kind's figure printed as the number its line is about (CHECK 4): what is printed only, never the value, the steps or what a month reads. |
| 431 | 3 | `private static Reading none(Kind k)` _(in Alerts.Measure)_ |  |
| 435 | 4 | `private CityNeeds.Need need(CityNeeds.Kind kind)` _(in Alerts.Measure)_ |  |
| 440 | 4 | `private CityNeeds.Need care(CareType type)` _(in Alerts.Measure)_ |  |
| 445 | 4 | `private void put(Kind k, boolean holds, boolean bad, double value, double[] steps, boolean higherWorse, Unit unit, String title...` _(in Alerts.Measure)_ |  |
| 451 | 3 | `private static boolean red(CityNeeds.Need n)` _(in Alerts.Measure)_ | Red by the one verdict (UX17): what the need's circle, its ring, its row and its page are coloured by; the list's own level for a row with no share. |
| 456 | 3 | `private static boolean open(CityNeeds.Need n)` _(in Alerts.Measure)_ | Open while NEEDS YOU lists the row, and while its verdict is red: no red circle is without its mark. |
| 461 | 4 | `private void row(Kind k, CityNeeds.Need n, double value, double[] steps, boolean higherWorse, Unit unit, String title, Page...p...` _(in Alerts.Measure)_ | A row of NEEDS YOU whose own figure is the alert's: open while the row is listed (open()), red while its verdict is (red()). |
| 467 | 7 | `private void served(Kind k, CityNeeds.Need n, String subject, Page page)` _(in Alerts.Measure)_ | A served row: its figure the share of the need still met. |
| 475 | 4 | `private List<String> body(String key)` _(in Alerts.Measure)_ |  |
| 480 | 3 | `private boolean stands(String key)` _(in Alerts.Measure)_ |  |
| 484 | 4 | `private String title(String key, String otherwise)` _(in Alerts.Measure)_ |  |
| 491 | 62 | `private void services()` _(in Alerts.Measure)_ |  |
| 555 | 22 | `private void higherSchools()` _(in Alerts.Measure)_ | The schools above the ladder, one mark: a count of those listed, and the one with the fewest seats for who would come. |
| 580 | 28 | `private void people()` _(in Alerts.Measure)_ |  |
| 610 | 8 | `private static double yearOf(HistorySave h, String series)` _(in Alerts.Measure)_ | A recorded stock against itself a year before, as a change; not a number in a city's first year. |
| 621 | 39 | `private void ground()` _(in Alerts.Measure)_ |  |
| 663 | 95 | `private void money()` _(in Alerts.Measure)_ |  |
| 761 | 31 | `private void abroad()` _(in Alerts.Measure)_ |  |
| 795 | 15 | `private void files()` _(in Alerts.Measure)_ |  |
| 813 | 3 | `private static double finite(double v)` _(in Alerts.Measure)_ |  |
| 818 | 7 | `private static double[] below(double[] lines)` _(in Alerts.Measure)_ | A served row's two lines, then the shares under its second. |
| 827 | 3 | `private static double[] above(double yellow, double red)` _(in Alerts.Measure)_ | Two lines that are worse as they rise, then 1-2-5 of each size past the second, to five thousand. |
| 832 | 3 | `private static double[] counts(double yellow, double red)` _(in Alerts.Measure)_ | The same for a headcount, to fifty million. |
| 836 | 5 | `private static double[] rising(double yellow, double red, double most)` _(in Alerts.Measure)_ |  |
| 842 | 6 | `private static double[] joined(double first, double[] rest)` _(in Alerts.Measure)_ |  |
| 849 | 3 | `private static double[] array(List<Double> s)` _(in Alerts.Measure)_ |  |

### THE STANDINGS: what is kept of each kind, and saved (lines 854-1037)

| line | len | member | says |
|---:|---:|---|---|
| 859 | 70 | **type** `public static final class Standing implements Cloneable` | One kind's standing: when it opened, what the player did with it, and its figure's months. |
| 875 | 1 | `Standing()` _(in Alerts.Standing)_ | Gson needs it. |
| 877 | 1 | `Standing(Kind kind)` _(in Alerts.Standing)_ |  |
| 880 | 9 | `Standing copy()` _(in Alerts.Standing)_ | A copy that shares nothing with this one: the autosave is written on another thread (SaveCopy). |
| 890 | 1 | `public Kind kind()` _(in Alerts.Standing)_ |  |
| 891 | 1 | `public int opened()` _(in Alerts.Standing)_ |  |
| 892 | 1 | `public int shown()` _(in Alerts.Standing)_ |  |
| 893 | 1 | `public int cleared()` _(in Alerts.Standing)_ |  |
| 894 | 1 | `public int step()` _(in Alerts.Standing)_ |  |
| 897 | 1 | `public boolean isOpen()` _(in Alerts.Standing)_ | Whether its condition held when it was last read. |
| 900 | 1 | `public boolean isDismissed()` _(in Alerts.Standing)_ | Whether the player has put it away and it has not come back. |
| 902 | 1 | `public int dismissedMonth()` _(in Alerts.Standing)_ |  |
| 903 | 1 | `public int dismissedStep()` _(in Alerts.Standing)_ |  |
| 904 | 1 | `public boolean dismissedBad()` _(in Alerts.Standing)_ |  |
| 907 | 5 | `private void putAway(Reading r, int month)` _(in Alerts.Standing)_ | Put away at what a reading reads. |
| 914 | 4 | `private void putBack()` _(in Alerts.Standing)_ | Back on the row, or never off it. |
| 920 | 1 | `public int returnMonth()` _(in Alerts.Standing)_ | The month it is back by, if it still holds. |
| 923 | 5 | `public double[] trend()` _(in Alerts.Standing)_ | Its figure's months, the newest last; not a number for a month with none. |
| 931 | 1 | **type** `private enum Move` | What a reading did to a standing. |
| 939 | 27 | `private static Move move(Standing s, Reading r, int month)` | A standing moved on by a reading, and what moved it: the one place the rules are. |
| 971 | 3 | `public void takeMonth(Game game)` | The month: every kind read, its standing moved on, its figure's month taken and its story told to the inbox. |
| 980 | 6 | `void retake(Game game, Kind kind)` | One kind read again on the month already taken (REV-FWR1 9): a load that cancelled the city's warrants mends the wealth the WEALTH card reads, and its month's figure is replaced with the mended one. |
| 988 | 3 | `private static String capitalised(String words)` | "Owes 7.6 years of its revenue": GovernmentView.yearsWords() at the head of a line. |
| 993 | 20 | `void take(List<Reading> readings, int month, Inbox inbox)` | The same on readings already taken: what a harness gives it. |
| 1014 | 13 | `private static void tell(Inbox inbox, Reading r, Standing s, Move m, int month)` |  |
| 1028 | 9 | `private static void note(Standing s, double value, boolean again)` |  |

### THE VIEW: the row as it reads now (lines 1038-1151)

| line | len | member | says |
|---:|---:|---|---|
| 1043 | 9 | **type** `public record Alert(Reading reading, Standing standing)` | One alert as the row shows it: the reading and its standing. |
| 1045 | 1 | `public Kind kind()` _(in Alerts.Alert)_ |  |
| 1046 | 1 | `public boolean isBad()` _(in Alerts.Alert)_ |  |
| 1047 | 1 | `public String title()` _(in Alerts.Alert)_ |  |
| 1048 | 1 | `public String line()` _(in Alerts.Alert)_ |  |
| 1049 | 1 | `public int count()` _(in Alerts.Alert)_ |  |
| 1050 | 1 | `public int opened()` _(in Alerts.Alert)_ |  |
| 1054 | 8 | **type** `public record Cluster(Group group, List<Alert> alerts)` | The alerts of one group, in the row's order. |
| 1057 | 1 | `public int reds()` _(in Alerts.Cluster)_ | How many are red. |
| 1060 | 1 | `public int ambers()` _(in Alerts.Cluster)_ | How many are amber. |
| 1064 | 62 | **type** `public record View(List<Alert> row, List<Alert> dismissed)` | The row: what is on it, and what the player has put away, each bad first, then the newest. |
| 1067 | 1 | `public List<Alert> marks()` _(in Alerts.View)_ | The marks shown: the first eight. |
| 1070 | 1 | `public int folded()` _(in Alerts.View)_ | How many the "+N" mark stands for. |
| 1073 | 1 | `public int reds()` _(in Alerts.View)_ | How many on the row are red: the city fails someone (the Alerts page's TO ACT ON). |
| 1076 | 1 | `public int ambers()` _(in Alerts.View)_ | How many on the row are amber: a line is near (TO WATCH). |
| 1079 | 1 | `public int openReds()` _(in Alerts.View)_ | How many open conditions are red, on the row or put away: the history's STILL OPEN. |
| 1082 | 1 | `public int open()` _(in Alerts.View)_ | How many conditions are open, on the row or put away. |
| 1085 | 1 | `public int openAmbers()` _(in Alerts.View)_ | How many open conditions are amber, on the row or put away. |
| 1088 | 5 | `public Alert oldest()` _(in Alerts.View)_ | The alert on the row that opened longest ago, the first of them where two opened together; null for an empty row. |
| 1095 | 9 | `public List<Cluster> groups()` _(in Alerts.View)_ | The row by the page that answers it: the groups in the needs' order, those with an alert only, each alert in the row's order (red before amber, the newest first). |
| 1106 | 5 | `public List<Alert> byAge()` _(in Alerts.View)_ | The row by age: the oldest first, and of those that opened together the row's own order. |
| 1113 | 5 | `public List<Alert> worstFirst()` _(in Alerts.View)_ | The row worst first: red before amber, then by how many of its steps the figure has crossed, and of the same the row's own order. |
| 1120 | 5 | `public Alert of(Kind kind)` _(in Alerts.View)_ | The alert of a kind, on the row or put away, or null when its condition does not hold. |
| 1128 | 3 | `public View view(Game game)` | The row as it reads now: the standings against a fresh reading, neither changed. |
| 1132 | 12 | `View view(List<Reading> readings, int month)` |  |
| 1146 | 5 | `private static int order(Alert a, Alert b)` | Bad before a warning; of the same, the one the row took last; of the same month, the order the kinds are in. |

### WHAT THE PLAYER DOES (lines 1152-1187)

| line | len | member | says |
|---:|---:|---|---|
| 1157 | 3 | `public void dismiss(Game game, Kind kind)` | Put away until it worsens a step, or for a year: the standing notices it is told by count as read, and its story says so. |
| 1161 | 9 | `void dismiss(Reading r, int month, Inbox inbox)` |  |
| 1172 | 6 | `public void undo(Game game, Kind kind)` | The dismissal taken back: the alert is on the row where it was. |
| 1180 | 3 | `public void seen(Game game, Kind kind)` | The player has opened the alert: the standing notices it is told by are read, so the clock does not stop for them again. |
| 1184 | 3 | `private static void seen(Inbox inbox, Kind kind, int month)` |  |

### SAVE AND LOAD (lines 1188-1222)

| line | len | member | says |
|---:|---:|---|---|
| 1193 | 3 | `public List<Standing> all()` | The standings, in the kinds' order: what a save keeps (DataSave.setAlerts copies them). |
| 1198 | 1 | `public int takenMonth()` | The month the figures were last taken: 0 before the first. |
| 1204 | 1 | `static boolean inMoney(Kind kind)` | Whether the kind's figure is money: its readings are in Unit.MONEY, and only theirs (AlertsCheck). |
| 1207 | 3 | `public void redenominate(double scale)` | A currency reform: the months kept of a figure in money, in the new money (Game.reformCurrency()); a step counts thresholds and a dismissal is none, so neither moves. |
| 1212 | 10 | `public void restoreFrom(List<Standing> loaded, int takenMonth)` | Takes over a loaded city's standings: none in a save from before the alert row (UX3), which is nothing dismissed and no month of any figure. |

