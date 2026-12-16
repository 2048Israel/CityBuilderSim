# Alerts.java - 1,408 lines · 125 methods · 17 constants · model

`ham/citybuildersim/Alerts.java` - generated 2026-12-16 by CodeMap; line numbers are as of that run.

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

**Uses:** [CityNeeds](CityNeeds.md) (91), [GovernmentView](GovernmentView.md) (19), [Inbox](Inbox.md) (15), [Game](Game.md) (13), [Notice](Notice.md) (8), [LandmassView](LandmassView.md) (8), [BuildAdvice](BuildAdvice.md) (7), [Formats](Formats.md) (7), [CareType](CareType.md) (5), [ForeignAccounts](ForeignAccounts.md) (4), [YearBook](YearBook.md) (3), [Bank](Bank.md) (3), [CapitalFlows](CapitalFlows.md) (3), [HistorySave](HistorySave.md) (2), [Currency](Currency.md) (1), [BuildingsTemplate](BuildingsTemplate.md) (1), [LandManager](LandManager.md) (1), [Health](Health.md) (1), [PopulationManager](PopulationManager.md) (1), [Migration](Migration.md) (1), [PriceIndex](PriceIndex.md) (1), [BusinessDebtManager](BusinessDebtManager.md) (1)

**Used by (30):** [AlertRow](AlertRow.md), [AlertsBench](AlertsBench.md), [AlertsCheck](AlertsCheck.md), [AlertsScreen](AlertsScreen.md), [BuildPanel](BuildPanel.md), [BuildScreen](BuildScreen.md), [DataSave](DataSave.md), [FirstHour](FirstHour.md), [FirstHourBench](FirstHourBench.md), [FirstHourCheck](FirstHourCheck.md), [Frame](Frame.md), [FrameBench](FrameBench.md), [FrameCheck](FrameCheck.md), [FundCheck](FundCheck.md), [Game](Game.md), [GovernmentViewCheck](GovernmentViewCheck.md), [HeadlineTile](HeadlineTile.md), [Inbox](Inbox.md), [InboxCheck](InboxCheck.md), [KeptCheck](KeptCheck.md), [Money](Money.md), [MoneyBench](MoneyBench.md), [PanelPagesCheck](PanelPagesCheck.md), [SaveSlotCheck](SaveSlotCheck.md), [SoundBench](SoundBench.md), [SoundCheck](SoundCheck.md), [Tour](Tour.md), [TradeScreen](TradeScreen.md), [UserInterface](UserInterface.md), [WaterStaffCheck](WaterStaffCheck.md)

## Sections

| line | section |
|---:|---|
| 88 | THE KINDS, AND THE PAGES THAT MEND THEM |
| 315 | A READING: one kind, as the city stands |
| 469 | · the pieces |
| 535 | · the services |
| 624 | · the people |
| 665 | · the ground and the builders |
| 707 | · the money |
| 805 | · abroad: the four Trade's cards told |
| 839 | · the files |
| 848 | · the steps |
| 891 | THE STANDINGS: what is kept of each kind, and saved |
| 1075 | THE VIEW: the row as it reads now |
| 1338 | WHAT THE PLAYER DOES |
| 1374 | SAVE AND LOAD |

## Enum constants

| line | constant | says |
|---:|---|---|
| 95 | `Alerts.Unit.NONE` | No figure: the condition holds or it does not. |
| 97 | `Alerts.Unit.SHARE` | A share, "62%". |
| 99 | `Alerts.Unit.FINE_SHARE` | A share to a tenth, "2.4%". |
| 101 | `Alerts.Unit.TIMES` | A multiple, "1.6x". |
| 103 | `Alerts.Unit.COUNT` | A headcount or a count of things. |
| 105 | `Alerts.Unit.MONTHS` | Months. |
| 107 | `Alerts.Unit.YEARS` | Years of revenue. |
| 109 | `Alerts.Unit.MONEY` | The model's thousands. |
| 111 | `Alerts.Unit.AREA` | Ground, in square feet. |
| 116 | `Alerts.Page.UTILITIES` |  |
| 116 | `Alerts.Page.ROADS` |  |
| 116 | `Alerts.Page.HEALTHCARE` |  |
| 116 | `Alerts.Page.HEALTH` |  |
| 116 | `Alerts.Page.EDUCATION` |  |
| 117 | `Alerts.Page.SAFETY` |  |
| 117 | `Alerts.Page.HOMES` |  |
| 117 | `Alerts.Page.SHOPS` |  |
| 117 | `Alerts.Page.FOOD_PROMISE` |  |
| 118 | `Alerts.Page.LAND` |  |
| 118 | `Alerts.Page.LANDMASS` |  |
| 118 | `Alerts.Page.BUILDERS` |  |
| 118 | `Alerts.Page.CONSTRUCTION` |  |
| 119 | `Alerts.Page.AUTO_BUILD` |  |
| 119 | `Alerts.Page.FINANCES` |  |
| 119 | `Alerts.Page.RATE` |  |
| 120 | `Alerts.Page.LADDER` |  |
| 120 | `Alerts.Page.BANK` |  |
| 120 | `Alerts.Page.BANK_CAPITAL` |  |
| 120 | `Alerts.Page.LENDING` |  |
| 121 | `Alerts.Page.PENSIONS` |  |
| 121 | `Alerts.Page.WAGES` |  |
| 121 | `Alerts.Page.TAXES` |  |
| 121 | `Alerts.Page.MONEY` |  |
| 122 | `Alerts.Page.GOVERNMENT` |  |
| 122 | `Alerts.Page.WORK` |  |
| 122 | `Alerts.Page.PEOPLE` |  |
| 122 | `Alerts.Page.REPORTS` |  |
| 123 | `Alerts.Page.RESERVES` |  |
| 123 | `Alerts.Page.LEAVING` |  |
| 123 | `Alerts.Page.DOLLAR_DEBT` |  |
| 123 | `Alerts.Page.SAVES` |  |
| 125 | `Alerts.Page.SERVICES` | The pages a group of alerts is answered by as a whole (UX23, the Alerts page's group heads): never a kind's own page. |
| 125 | `Alerts.Page.INFRASTRUCTURE` |  |
| 125 | `Alerts.Page.SECTORS` |  |
| 177 | `Alerts.Group.PEOPLE` |  |
| 177 | `Alerts.Group.SERVICES` |  |
| 177 | `Alerts.Group.GROUND` |  |
| 178 | `Alerts.Group.MONEY` |  |
| 178 | `Alerts.Group.BUSINESS` |  |
| 178 | `Alerts.Group.GAME` |  |
| 213 | `Alerts.Kind.POWER` |  |
| 214 | `Alerts.Kind.WATER` |  |
| 215 | `Alerts.Kind.STREETS` |  |
| 216 | `Alerts.Kind.HIGHWAYS` |  |
| 217 | `Alerts.Kind.GENERAL_CARE` |  |
| 218 | `Alerts.Kind.CHILDCARE` |  |
| 219 | `Alerts.Kind.SENIOR_CARE` |  |
| 220 | `Alerts.Kind.DEAD` |  |
| 221 | `Alerts.Kind.PLOTS` |  |
| 222 | `Alerts.Kind.DISEASE` |  |
| 223 | `Alerts.Kind.SCHOOLS` |  |
| 224 | `Alerts.Kind.COLLEGES` |  |
| 225 | `Alerts.Kind.CRIME` |  |
| 226 | `Alerts.Kind.CELLS` |  |
| 227 | `Alerts.Kind.HOMES` |  |
| 228 | `Alerts.Kind.FOOD` |  |
| 229 | `Alerts.Kind.LAND` |  |
| 230 | `Alerts.Kind.ISLANDS` |  |
| 231 | `Alerts.Kind.BUILDERS` |  |
| 232 | `Alerts.Kind.OVERTIME` |  |
| 233 | `Alerts.Kind.AUTO_BUILD` |  |
| 234 | `Alerts.Kind.TREASURY` |  |
| 235 | `Alerts.Kind.BANK` |  |
| 236 | `Alerts.Kind.BANK_MINIMUM` |  |
| 237 | `Alerts.Kind.BORROWING` |  |
| 238 | `Alerts.Kind.FALLS_DUE` |  |
| 239 | `Alerts.Kind.PENSIONS` |  |
| 240 | `Alerts.Kind.WAGES` |  |
| 241 | `Alerts.Kind.BUDGET` |  |
| 242 | `Alerts.Kind.PRICES` |  |
| 243 | `Alerts.Kind.DEFLATION` |  |
| 244 | `Alerts.Kind.BUSTS` |  |
| 245 | `Alerts.Kind.WEALTH` |  |
| 246 | `Alerts.Kind.OUT_OF_WORK` |  |
| 247 | `Alerts.Kind.POPULATION` |  |
| 248 | `Alerts.Kind.OUTPUT` |  |
| 249 | `Alerts.Kind.IMPORT_COVER` |  |
| 250 | `Alerts.Kind.MONEY_LEAVING` |  |
| 251 | `Alerts.Kind.DOLLAR_DEBT` |  |
| 252 | `Alerts.Kind.AUTOSAVE` |  |
| 968 | `Alerts.Move.NONE` |  |
| 968 | `Alerts.Move.OPENED` |  |
| 968 | `Alerts.Move.SAME` |  |
| 968 | `Alerts.Move.BACK_WORSE` |  |
| 968 | `Alerts.Move.BACK_YEAR` |  |
| 968 | `Alerts.Move.CLEARED` |  |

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
| 81 | `Alerts.NO_BANK` | `"There is no bank", FAILED_BANK = "The bank has failed"` |  |
| 82 | `Alerts.LENDING_LIMIT` | `"The bank has lent all it can"` |  |
| 83 | `Alerts.CAPITAL_STOP` | `"The money is leaving"` |  |
| 86 | `Alerts.SHARE_STEPS` | `{.40,.60,.80 }` | What a share that is worse as it rises worsens by past its red line. |
| 275 | `Alerts.CONDITIONS` | `Map.ofEntries(Map.entry("shedding", List.of(Kind.BUILDERS)), Map.entry("landl...` | The inbox's conditions that are an alert's, and the kinds each is told by. |
| 1387 | `Alerts.IN_MONEY` | `EnumSet.of(Kind.TREASURY)` | The kinds whose figure is the city's money, not a share, a count or months: what a currency reform divides. |

## Fields (state)

| line | field | says |
|---:|---|---|
| 127 | `private final String label` |  |
| 180 | `private final String label` |  |
| 181 | `private final Page home` |  |
| 254 | `private final String label, means` |  |
| 446 | `private final Game game` |  |
| 447 | `private final Inbox inbox` |  |
| 448 | `private final Map<CityNeeds.Kind, List<CityNeeds.Need>> needs` |  |
| 449 | `private final EnumMap<Kind, Reading> out` |  |
| 898 | `private String kind` |  |
| 900 | `private int opened, cleared` | The month it opened, 0 for never; the month it cleared, 0 while it holds. |
| 902 | `private int shown` | The month the row last took it: its opening, or its return. |
| 904 | `private int dismissed, dismissedStep` | The month the player put it away, 0 while it is on the row; and the step it stood at, and whether it was red. |
| 905 | `private boolean dismissedBad` |  |
| 907 | `private int step` | Its step at the last reading. |
| 909 | `private List<Double> values` | Its figure, a month each, the newest last; null for a month with none. |
| 970 | `private final EnumMap<Kind, Standing> standings` |  |
| 973 | `private int taken` | The month the figures were last taken. |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 47 | 1362 | **type** `public final class Alerts` | Every open condition the game warns of, one entry a kind, and what the player has put away. |

### THE KINDS, AND THE PAGES THAT MEND THEM (lines 88-314)

| line | len | member | says |
|---:|---:|---|---|
| 93 | 20 | **type** `public enum Unit` | How a kind's figure is written. |
| 115 | 56 | **type** `public enum Page` | A page that mends an alert: what a button opens, and the words on it. |
| 129 | 1 | `Page(String label)` _(in Alerts.Page)_ |  |
| 133 | 7 | `public String label(Game game)` _(in Alerts.Page)_ | Resolve the destination only when displaying the link. |
| 142 | 6 | `public String destination(Game game)` _(in Alerts.Page)_ | The detailed alert can offer two different jumps on the same Trade tab. |
| 149 | 1 | `public static String vaultTab()` _(in Alerts.Page)_ |  |
| 151 | 7 | `public static int newestIsland(Game game)` _(in Alerts.Page)_ |  |
| 159 | 11 | `private static String islandLabel(Game game)` _(in Alerts.Page)_ |  |
| 176 | 18 | **type** `public enum Group` | The page an alert is answered by, as the Alerts page groups its rows (UX23): the needs' order, people, services, the ground, the money, the business, and the game's own last. |
| 183 | 4 | `Group(String label, Page home)` _(in Alerts.Group)_ |  |
| 189 | 1 | `public String label()` _(in Alerts.Group)_ | The head's name. |
| 192 | 1 | `public Page home()` _(in Alerts.Group)_ | The page the head's link opens. |
| 196 | 11 | `public static Group groupOf(Kind kind)` | The group an alert's kind is answered in: the page of the people, of the services, of the ground and the works on it, of the money, of the firms, or the game's. |
| 212 | 61 | **type** `public enum Kind` | What an alert is about, one a page that mends it: the order a city is built in, which is the row's order inside a month. |
| 256 | 4 | `Kind(String label, String means)` _(in Alerts.Kind)_ |  |
| 262 | 1 | `public String label()` _(in Alerts.Kind)_ | The kind's short name, for a list and the page's path. |
| 265 | 1 | `public String means()` _(in Alerts.Kind)_ | What it is to the city, in a sentence or two. |
| 268 | 4 | `static Kind named(String name)` _(in Alerts.Kind)_ | The kind saved under this name, or null: a save from a later version. |
| 289 | 7 | `public static List<Kind> kindsOf(String noticeKey)` | The kinds an inbox notice is told by, empty for a letter: what happened once and is read once (the bank's letters, a rollover's sale, the gold's, a technology found, a demolition done). |
| 298 | 3 | `public static boolean isLetter(Notice notice)` | Whether a notice is a letter: it stays in the inbox and is never a mark. |
| 303 | 6 | `private static GovernmentView.Band wealthBand(String key)` | The wealth band a standing notice's key names, or null for another key. |
| 311 | 3 | `private static boolean isWarned(GovernmentView.Band band)` | The wealth bands a mark warns of: short of money at one end, sitting on it at the other. |

### A READING: one kind, as the city stands (lines 315-890)

| line | len | member | says |
|---:|---:|---|---|
| 335 | 78 | **type** `public record Reading(Kind kind, boolean holds, boolean bad, double value, double[] steps, boolean higherWo...` | One kind as the city stands. |
| 339 | 4 | `{ ... }` _(in Alerts.Reading)_ | A row's reading and the hot money's reason start in the small letters their own places want: here the line stands alone, a sentence. |
| 345 | 4 | `public Reading(Kind kind, boolean holds, boolean bad, double value, double[] steps, boolean higherWorse, int atLeast, Unit unit...` _(in Alerts.Reading)_ | A reading whose figure is its value in its unit: the one most kinds are. |
| 351 | 3 | `Reading headed(String headline)` _(in Alerts.Reading)_ | The same reading whose figure prints this: the number its line is about (CHECK 4). |
| 356 | 3 | `public int step()` _(in Alerts.Reading)_ | How many of its steps the figure has crossed, at least 1 while it holds and 0 while it does not. |
| 361 | 6 | `public int crossed()` _(in Alerts.Reading)_ | How many of its steps the figure has crossed, whatever holds. |
| 370 | 3 | `public boolean bankUnavailable()` _(in Alerts.Reading)_ | An empty book can give zero strain even when no bank can lend. |
| 375 | 4 | `public String figure()` _(in Alerts.Reading)_ | The figure in words, or "" where there is none. |
| 381 | 3 | `public String valueWords()` _(in Alerts.Reading)_ | The reading, in the same units as its trend and thresholds. |
| 386 | 3 | `public boolean hasFigure()` _(in Alerts.Reading)_ | Whether the figure is one with steps to draw its months against. |
| 391 | 4 | `public String crossedWords()` _(in Alerts.Reading)_ | The threshold the figure last crossed, in words; "" where there is none. |
| 397 | 3 | `public String nextWords()` _(in Alerts.Reading)_ | The next threshold its figure would cross, in words; "" where there is none past this one. |
| 402 | 3 | `public String pastWords(int step)` _(in Alerts.Reading)_ | The figure that brings it back once it has been put away at a step, in words; "" where none is past it. |
| 407 | 5 | `public BuildAdvice.Suggestion answeredBy(List<BuildAdvice.Suggestion> advice)` _(in Alerts.Reading)_ | The first of Build's suggestions that is for the need it reads: the whole measure, its kind of care or its school with it; null for none. |
| 419 | 1 | `public static String trustWords(double credibility)` | How far the city believes the bank, a whole per cent, floored so a trust under CityNeeds.TRUST_RED never reads as half: "29%" for 29.6%. |
| 422 | 15 | `public static String words(Unit unit, double v)` | A figure in a kind's unit. |
| 439 | 3 | `public static List<Reading> measure(Game game)` | Every kind as the city stands, in the kinds' order: those open and those not, since the figure of one that is not is what its trend draws. |
| 444 | 446 | **type** `private static final class Measure` | The reading of the city: a fresh one a measure, gone with it. |
| 451 | 5 | `Measure(Game game)` _(in Alerts.Measure)_ |  |
| 457 | 11 | `List<Reading> all()` _(in Alerts.Measure)_ |  |
| 472 | 4 | `private void headed(Kind k, String figure)` _(in Alerts.Measure)_ | A kind's figure printed as the number its line is about (CHECK 4): what is printed only, never the value, the steps or what a month reads. |
| 477 | 3 | `private static Reading none(Kind k)` _(in Alerts.Measure)_ |  |
| 481 | 4 | `private CityNeeds.Need need(CityNeeds.Kind kind)` _(in Alerts.Measure)_ |  |
| 486 | 4 | `private CityNeeds.Need care(CareType type)` _(in Alerts.Measure)_ |  |
| 491 | 4 | `private void put(Kind k, boolean holds, boolean bad, double value, double[] steps, boolean higherWorse, Unit unit, String title...` _(in Alerts.Measure)_ |  |
| 497 | 3 | `private static boolean red(CityNeeds.Need n)` _(in Alerts.Measure)_ | Red by the one verdict (UX17): what the need's circle, its ring, its row and its page are coloured by; the list's own level for a row with no share. |
| 502 | 3 | `private static boolean open(CityNeeds.Need n)` _(in Alerts.Measure)_ | Open while NEEDS YOU lists the row, and while its verdict is red: no red circle is without its mark. |
| 507 | 4 | `private void row(Kind k, CityNeeds.Need n, double value, double[] steps, boolean higherWorse, Unit unit, String title, Page...p...` _(in Alerts.Measure)_ | A row of NEEDS YOU whose own figure is the alert's: open while the row is listed (open()), red while its verdict is (red()). |
| 513 | 7 | `private void served(Kind k, CityNeeds.Need n, String subject, Page page)` _(in Alerts.Measure)_ | A served row: its figure the share of the need still met. |
| 521 | 4 | `private List<String> body(String key)` _(in Alerts.Measure)_ |  |
| 526 | 3 | `private boolean stands(String key)` _(in Alerts.Measure)_ |  |
| 530 | 4 | `private String title(String key, String otherwise)` _(in Alerts.Measure)_ |  |
| 537 | 62 | `private void services()` _(in Alerts.Measure)_ |  |
| 601 | 22 | `private void higherSchools()` _(in Alerts.Measure)_ | The schools above the ladder, one mark: a count of those listed, and the one with the fewest seats for who would come. |
| 626 | 28 | `private void people()` _(in Alerts.Measure)_ |  |
| 656 | 8 | `private static double yearOf(HistorySave h, String series)` _(in Alerts.Measure)_ | A recorded stock against itself a year before, as a change; not a number in a city's first year. |
| 667 | 39 | `private void ground()` _(in Alerts.Measure)_ |  |
| 709 | 95 | `private void money()` _(in Alerts.Measure)_ |  |
| 807 | 31 | `private void abroad()` _(in Alerts.Measure)_ |  |
| 841 | 6 | `private void files()` _(in Alerts.Measure)_ |  |
| 850 | 3 | `private static double finite(double v)` _(in Alerts.Measure)_ |  |
| 855 | 7 | `private static double[] below(double[] lines)` _(in Alerts.Measure)_ | A served row's two lines, then the shares under its second. |
| 864 | 3 | `private static double[] above(double yellow, double red)` _(in Alerts.Measure)_ | Two lines that are worse as they rise, then 1-2-5 of each size past the second, to five thousand. |
| 869 | 3 | `private static double[] counts(double yellow, double red)` _(in Alerts.Measure)_ | The same for a headcount, to fifty million. |
| 873 | 5 | `private static double[] rising(double yellow, double red, double most)` _(in Alerts.Measure)_ |  |
| 879 | 6 | `private static double[] joined(double first, double[] rest)` _(in Alerts.Measure)_ |  |
| 886 | 3 | `private static double[] array(List<Double> s)` _(in Alerts.Measure)_ |  |

### THE STANDINGS: what is kept of each kind, and saved (lines 891-1074)

| line | len | member | says |
|---:|---:|---|---|
| 896 | 70 | **type** `public static final class Standing implements Cloneable` | One kind's standing: when it opened, what the player did with it, and its figure's months. |
| 912 | 1 | `Standing()` _(in Alerts.Standing)_ | Gson needs it. |
| 914 | 1 | `Standing(Kind kind)` _(in Alerts.Standing)_ |  |
| 917 | 9 | `Standing copy()` _(in Alerts.Standing)_ | A copy that shares nothing with this one: the autosave is written on another thread (SaveCopy). |
| 927 | 1 | `public Kind kind()` _(in Alerts.Standing)_ |  |
| 928 | 1 | `public int opened()` _(in Alerts.Standing)_ |  |
| 929 | 1 | `public int shown()` _(in Alerts.Standing)_ |  |
| 930 | 1 | `public int cleared()` _(in Alerts.Standing)_ |  |
| 931 | 1 | `public int step()` _(in Alerts.Standing)_ |  |
| 934 | 1 | `public boolean isOpen()` _(in Alerts.Standing)_ | Whether its condition held when it was last read. |
| 937 | 1 | `public boolean isDismissed()` _(in Alerts.Standing)_ | Whether the player has put it away and it has not come back. |
| 939 | 1 | `public int dismissedMonth()` _(in Alerts.Standing)_ |  |
| 940 | 1 | `public int dismissedStep()` _(in Alerts.Standing)_ |  |
| 941 | 1 | `public boolean dismissedBad()` _(in Alerts.Standing)_ |  |
| 944 | 5 | `private void putAway(Reading r, int month)` _(in Alerts.Standing)_ | Put away at what a reading reads. |
| 951 | 4 | `private void putBack()` _(in Alerts.Standing)_ | Back on the row, or never off it. |
| 957 | 1 | `public int returnMonth()` _(in Alerts.Standing)_ | The month it is back by, if it still holds. |
| 960 | 5 | `public double[] trend()` _(in Alerts.Standing)_ | Its figure's months, the newest last; not a number for a month with none. |
| 968 | 1 | **type** `private enum Move` | What a reading did to a standing. |
| 976 | 27 | `private static Move move(Standing s, Reading r, int month)` | A standing moved on by a reading, and what moved it: the one place the rules are. |
| 1008 | 3 | `public void takeMonth(Game game)` | The month: every kind read, its standing moved on, its figure's month taken and its story told to the inbox. |
| 1017 | 6 | `void retake(Game game, Kind kind)` | One kind read again on the month already taken (REV-FWR1 9): a load that cancelled the city's warrants mends the wealth the WEALTH card reads, and its month's figure is replaced with the mended one. |
| 1025 | 3 | `private static String capitalised(String words)` | "Owes 7.6 years of its revenue": GovernmentView.yearsWords() at the head of a line. |
| 1030 | 20 | `void take(List<Reading> readings, int month, Inbox inbox)` | The same on readings already taken: what a harness gives it. |
| 1051 | 13 | `private static void tell(Inbox inbox, Reading r, Standing s, Move m, int month)` |  |
| 1065 | 9 | `private static void note(Standing s, double value, boolean again)` |  |

### THE VIEW: the row as it reads now (lines 1075-1337)

| line | len | member | says |
|---:|---:|---|---|
| 1081 | 40 | `public static String deferral(String reason)` | A deferral may come from a saved decision. |
| 1123 | 18 | `public static String needLine(CityNeeds.Need need)` | Preserve the amounts and qualifications from the need when it appears on Build or the map. |
| 1142 | 3 | `private static String siteTime(String line)` |  |
| 1146 | 3 | `private static String capacityLine(String line)` |  |
| 1151 | 6 | `public static String wealthWords(String title)` | The band names in the inbox refer to net wealth, including investments and debt. |
| 1159 | 79 | **type** `public record Alert(Reading reading, Standing standing)` | One alert as the row shows it: the reading and its standing. |
| 1161 | 1 | `public Kind kind()` _(in Alerts.Alert)_ |  |
| 1162 | 1 | `public boolean isBad()` _(in Alerts.Alert)_ |  |
| 1164 | 42 | `public String title()` _(in Alerts.Alert)_ | Titles used by the map, advice and tutorial. |
| 1207 | 3 | `private String capacity(String service)` _(in Alerts.Alert)_ |  |
| 1210 | 25 | `public String line()` _(in Alerts.Alert)_ |  |
| 1235 | 1 | `public int count()` _(in Alerts.Alert)_ |  |
| 1236 | 1 | `public int opened()` _(in Alerts.Alert)_ |  |
| 1240 | 8 | **type** `public record Cluster(Group group, List<Alert> alerts)` | The alerts of one group, in the row's order. |
| 1243 | 1 | `public int reds()` _(in Alerts.Cluster)_ | How many are red. |
| 1246 | 1 | `public int ambers()` _(in Alerts.Cluster)_ | How many are amber. |
| 1250 | 62 | **type** `public record View(List<Alert> row, List<Alert> dismissed)` | The row: what is on it, and what the player has put away, each bad first, then the newest. |
| 1253 | 1 | `public List<Alert> marks()` _(in Alerts.View)_ | The marks shown: the first eight. |
| 1256 | 1 | `public int folded()` _(in Alerts.View)_ | How many the "+N" mark stands for. |
| 1259 | 1 | `public int reds()` _(in Alerts.View)_ | How many on the row are red: the city fails someone (the Alerts page's TO ACT ON). |
| 1262 | 1 | `public int ambers()` _(in Alerts.View)_ | How many on the row are amber: a line is near (TO WATCH). |
| 1265 | 1 | `public int openReds()` _(in Alerts.View)_ | How many open conditions are red, on the row or put away: the history's STILL OPEN. |
| 1268 | 1 | `public int open()` _(in Alerts.View)_ | How many conditions are open, on the row or put away. |
| 1271 | 1 | `public int openAmbers()` _(in Alerts.View)_ | How many open conditions are amber, on the row or put away. |
| 1274 | 5 | `public Alert oldest()` _(in Alerts.View)_ | The alert on the row that opened longest ago, the first of them where two opened together; null for an empty row. |
| 1281 | 9 | `public List<Cluster> groups()` _(in Alerts.View)_ | The row by the page that answers it: the groups in the needs' order, those with an alert only, each alert in the row's order (red before amber, the newest first). |
| 1292 | 5 | `public List<Alert> byAge()` _(in Alerts.View)_ | The row by age: the oldest first, and of those that opened together the row's own order. |
| 1299 | 5 | `public List<Alert> worstFirst()` _(in Alerts.View)_ | The row worst first: red before amber, then by how many of its steps the figure has crossed, and of the same the row's own order. |
| 1306 | 5 | `public Alert of(Kind kind)` _(in Alerts.View)_ | The alert of a kind, on the row or put away, or null when its condition does not hold. |
| 1314 | 3 | `public View view(Game game)` | The row as it reads now: the standings against a fresh reading, neither changed. |
| 1318 | 12 | `View view(List<Reading> readings, int month)` |  |
| 1332 | 5 | `private static int order(Alert a, Alert b)` | Bad before a warning; of the same, the one the row took last; of the same month, the order the kinds are in. |

### WHAT THE PLAYER DOES (lines 1338-1373)

| line | len | member | says |
|---:|---:|---|---|
| 1343 | 3 | `public void dismiss(Game game, Kind kind)` | Put away until it worsens a step, or for a year: the standing notices it is told by count as read, and its story says so. |
| 1347 | 9 | `void dismiss(Reading r, int month, Inbox inbox)` |  |
| 1358 | 6 | `public void undo(Game game, Kind kind)` | The dismissal taken back: the alert is on the row where it was. |
| 1366 | 3 | `public void seen(Game game, Kind kind)` | The player has opened the alert: the standing notices it is told by are read, so the clock does not stop for them again. |
| 1370 | 3 | `private static void seen(Inbox inbox, Kind kind, int month)` |  |

### SAVE AND LOAD (lines 1374-1408)

| line | len | member | says |
|---:|---:|---|---|
| 1379 | 3 | `public List<Standing> all()` | The standings, in the kinds' order: what a save keeps (DataSave.setAlerts copies them). |
| 1384 | 1 | `public int takenMonth()` | The month the figures were last taken: 0 before the first. |
| 1390 | 1 | `static boolean inMoney(Kind kind)` | Whether the kind's figure is money: its readings are in Unit.MONEY, and only theirs (AlertsCheck). |
| 1393 | 3 | `public void redenominate(double scale)` | A currency reform: the months kept of a figure in money, in the new money (Game.reformCurrency()); a step counts thresholds and a dismissal is none, so neither moves. |
| 1398 | 10 | `public void restoreFrom(List<Standing> loaded, int takenMonth)` | Takes over a loaded city's standings: none in a save from before the alert row (UX3), which is nothing dismissed and no month of any figure. |

