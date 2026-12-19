# AlertsCheck.java - 2,099 lines · 71 methods · 12 constants · harnesses

`ham/citybuildersim/AlertsCheck.java` - generated 2026-12-19 by CodeMap; line numbers are as of that run.

> The alert row's model: one mark a kind, in order, put away and back by the rules, and every warning of the game a kind.
> 
> WHAT THIS HAS TO PROVE (UX3), and none of it is how a mark is drawn - UiSteadyCheck and FrameCheck hold that:
> 
>   1. ONE MARK A KIND. A condition that holds for forty months is one mark that opened once, whatever its
>      figure does in them, and one that flickers at its line is the same mark, not a new one a month.
> 
>   2. BAD BEFORE WARNINGS, and of the same the newest first.
> 
>   3. EIGHT SHOW, and the rest fold into one "+N".
> 
>   4. A DISMISSED ALERT STAYS OUT while its figure holds, or gets better.
> 
>   5. IT IS BACK A STEP WORSE, the month its figure crosses the next threshold past the one it stood at, and
>      what it was told by in the inbox is the story of it.
> 
>   6. IT IS BACK TWELVE MONTHS ON if it still holds.
> 
>   7. IT LEAVES WHEN ITS CONDITION CLEARS, dismissed or not, and a later one is a new alert.
> 
>   8. THE DISMISSED SET SURVIVES A SAVE AND A LOAD, with the figures' months and the stories; a save from
>      before the row reads as nothing dismissed.
> 
>   9. EVERY ONE OF TODAY'S WARNINGS HAS ITS KIND: the header's list row by row, the standing notices the
>      toasts told, the bank's card, Trade's four and the strip's red figures, each caused on a founded city
>      and seen on the row with its page; and no letter is a mark.
> 
>  10. A CURRENCY REFORM divides the figures that are money, with the months kept of them, and nothing else: a
>      dismissed alert stays dismissed, at its step, through it and through a save.
> 
>  11. A MONTH WITH NO FIGURE IS A GAP in its line, not a month that was not there.
> 
>  12. WHAT TO DO is Build's suggestion for the alert's own need: its kind of care, its school, the wires or the
>      plants, the burials or the plots.
> 
>  13. ONE VERDICT (UX17). A mark is red exactly while its need's circle, ring and row are: at every share of the streets,
>      the water and the power (a road at 104% served is an amber mark beside an amber "tight" circle), whatever is on site
>      for it, for the month's dispatch, for those a fee turns away and for the people out of work; no red circle is without
>      its mark and no listed row is; turning red is a step of its figure; and a building that opens brings back nothing
>      that was put away.
> 
> Every fixture CAUSES its condition on a city founded for it; none reads a played city.

**Uses:** [Alerts](Alerts.md) (508), [CityNeeds](CityNeeds.md) (106), [Inbox](Inbox.md) (77), [AlertsBench](AlertsBench.md) (62), [Game](Game.md) (60), [BuildAdvice](BuildAdvice.md) (21), [Notice](Notice.md) (12), [FrameBench](FrameBench.md) (12), [GovernmentView](GovernmentView.md) (11), [CareType](CareType.md) (11), [GameFiles](GameFiles.md) (9), [CityCalendar](CityCalendar.md) (7), [BuildingsTemplate](BuildingsTemplate.md) (5), [DecisionLog](DecisionLog.md) (5), [MoneyText](MoneyText.md) (4), [Money](Money.md) (4), [EducationType](EducationType.md) (3), [LandmassView](LandmassView.md) (2), [Founding](Founding.md) (2), [PriceIndex](PriceIndex.md) (2), [Formats](Formats.md) (2), [AutoBuilder](AutoBuilder.md) (2), [GamePrefs](GamePrefs.md) (2), [FollowBench](FollowBench.md) (2), [LongPlaytest](LongPlaytest.md) (2), [ForeignAccounts](ForeignAccounts.md) (1), [CausesOfDeath](CausesOfDeath.md) (1), [UtilitiesHandler](UtilitiesHandler.md) (1), [InfrastructureManager](InfrastructureManager.md) (1), [Substations](Substations.md) (1)... and 12 more

**Used by (3):** [FrameCheck](FrameCheck.md), [KeptCheck](KeptCheck.md), [SaveFileCheck](SaveFileCheck.md)

## Sections

| line | section |
|---:|---|
| 84 | · readings made here, so a figure is what the section says it is |
| 151 | 1. ONE MARK A KIND |
| 189 | 2. BAD BEFORE WARNINGS, THEN THE NEWEST |
| 227 | 3. EIGHT SHOW, THE REST FOLD |
| 249 | 4. A DISMISSED ALERT STAYS OUT |
| 288 | 5. BACK A STEP WORSE |
| 345 | 6. BACK A YEAR ON |
| 369 | 7. IT LEAVES WHEN ITS CONDITION CLEARS |
| 414 | 8. THE DISMISSED SET, SAVED AND LOADED |
| 489 | 9. EVERY ONE OF TODAY'S WARNINGS HAS ITS KIND |
| 654 | 10. A CURRENCY REFORM |
| 751 | 11. A MONTH WITH NO FIGURE IS A GAP |
| 784 | 12. THE SUGGESTION IS THE ALERT'S OWN NEED'S |
| 840 | 13. ONE VERDICT: THE MARK, THE CIRCLE AND THE ROW (UX17) |
| 1071 | THE CITIES, AND WHAT CAUSES EACH KIND |
| 1269 | 14. THE FIGURE THAT HEADS AN ALERT IS THE ONE ITS LINE IS ABOUT (UX23, CHECK 4) |
| 1383 | 15. THE GROUPS AND THE THREE ORDERS (UX23) |
| 1439 | 16. THE RECORD'S COUNTS: the inbox's, so no screen counts them (UX23) |
| 1459 | 17 and 18. THE DRAWN PAGE: the open list, the letters, the history and the mail chip (UX23) |
| 1775 | 19. THE CITY'S ALERT MARKS, THE CHIP OF AMBERS AND THE CARD (UX23, mockup 11) |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 87 | `AlertsCheck.STEPS` | `{ 10, 20, 30 }` | The steps of every made reading: worse as it rises. |
| 494 | `AlertsCheck.NEEDS_YOU` | `new EnumMap<>(Map.ofEntries(Map.entry(CityNeeds.Kind.POWER, List.of(Alerts.Ki...` | What the header's list showed, and the kind each row is now; CARE is told by its care type. |
| 520 | `AlertsCheck.NOTICES` | `Map.ofEntries(Map.entry("shedding", List.of(Alerts.Kind.BUILDERS)), Map.entry...` | The inbox's standing notices, and the kinds each is now: what a toast told. |
| 540 | `AlertsCheck.LETTERS` | `List.of("resolved", "preferred", "demolished", "autobuild-land", "autobuild-a...` | What stays a letter: it happened, it is read once, and it is never a mark. |
| 659 | `AlertsCheck.LOP` | `100` | The reform's factor. |
| 1145 | `AlertsCheck.LIVED` | `EnumSet.of(Alerts.Kind.GENERAL_CARE, Alerts.Kind.CHILDCARE, Alerts.Kind.SENIO...` | The kinds whose condition is measured on people who have arrived, a bank that has opened or a month on record. |
| 1463 | `AlertsCheck.WINDOWS` | `{ { 1920, 1080 }, { 1536, 864 } }` |  |
| 1466 | `AlertsCheck.LARGER_ROW` | `{ 1280, 720 }` | The smaller window section 19 puts the city of millions' row in beside the panel, past its room by more than LARGER_ROW_PAST (GDV2). |
| 1469 | `AlertsCheck.LARGER_ROW_PAST` | `0.05` | How far past its room the larger row must be for its fixture: a twentieth, where a row shrunk both ways lost a click's height (REV-GDV2 9). |
| 1781 | `AlertsCheck.ABOUT_THE_STRIP` | `List.of(Alerts.Kind.WEALTH, Alerts.Kind.OUT_OF_WORK, Alerts.Kind.OUTPUT, Aler...` | The kinds the strip's feet are checked on: caused where they do not hold, whatever else the city has. |
| 1784 | `AlertsCheck.TILE_OF` | `Map.ofEntries(Map.entry(Alerts.Kind.TREASURY, "TREASURY"), Map.entry(Alerts.K...` | The tile each kind is about, as this check holds it apart from the ui's own map: the names are HeadlineTile.Tile's. |
| 1792 | `AlertsCheck.STRIP` | `List.of("TREASURY", "POPULATION", "GDP", "INFLATION", "OUT_OF_WORK", "POLICY_...` | The strip's six, in the order it draws them. |

## Fields (state)

| line | field | says |
|---:|---|---|
| 64 | `static int fails` |  |
| 65 | `static PrintStream out` |  |
| 66 | `static PrintStream quiet` |  |
| 1484 | `static AlertsBench bench` |  |
| 1485 | `static Game city` |  |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 62 | 2038 | **type** `public class AlertsCheck` | The alert row's model: one mark a kind, in order, put away and back by the rules, and every warning of the game a kind. |
| 68 | 4 | `static void assertTrue(String label, boolean ok)` |  |
| 73 | 4 | `static void report(String label, boolean ok, String detail)` |  |
| 78 | 5 | `static void quietly(Runnable r)` |  |

### readings made here, so a figure is what the section says it is (lines 84-150)

| line | len | member | says |
|---:|---:|---|---|
| 89 | 4 | `static Alerts.Reading reading(Alerts.Kind kind, boolean holds, boolean bad, double value)` |  |
| 94 | 3 | `static Alerts.Reading water(double value)` |  |
| 99 | 5 | `static int live(Alerts alerts, Inbox inbox, int from, double...figures)` | The months of one figure, taken one a month from `from`. |
| 105 | 6 | `static List<String> said(Inbox inbox, Alerts.Kind kind)` |  |
| 112 | 5 | `static List<Alerts.Kind> kinds(List<Alerts.Alert> alerts)` |  |
| 118 | 3 | `static boolean onRow(Alerts alerts, Alerts.Reading r, int month)` |  |
| 122 | 3 | `static boolean putAway(Alerts alerts, Alerts.Reading r, int month)` |  |
| 126 | 24 | `public static void main(String[] args) throws Exception` |  |

### 1. ONE MARK A KIND (lines 151-188)

| line | len | member | says |
|---:|---:|---|---|
| 154 | 34 | `static void oneMarkAKind()` |  |

### 2. BAD BEFORE WARNINGS, THEN THE NEWEST (lines 189-226)

| line | len | member | says |
|---:|---:|---|---|
| 192 | 34 | `static void order()` |  |

### 3. EIGHT SHOW, THE REST FOLD (lines 227-248)

| line | len | member | says |
|---:|---:|---|---|
| 230 | 18 | `static void eight()` |  |

### 4. A DISMISSED ALERT STAYS OUT (lines 249-287)

| line | len | member | says |
|---:|---:|---|---|
| 252 | 35 | `static void staysOut()` |  |

### 5. BACK A STEP WORSE (lines 288-344)

| line | len | member | says |
|---:|---:|---|---|
| 291 | 53 | `static void aStepWorse()` |  |

### 6. BACK A YEAR ON (lines 345-368)

| line | len | member | says |
|---:|---:|---|---|
| 348 | 20 | `static void aYearOn()` |  |

### 7. IT LEAVES WHEN ITS CONDITION CLEARS (lines 369-413)

| line | len | member | says |
|---:|---:|---|---|
| 372 | 41 | `static void clears()` |  |

### 8. THE DISMISSED SET, SAVED AND LOADED (lines 414-488)

| line | len | member | says |
|---:|---:|---|---|
| 417 | 66 | `static void saved()` |  |
| 484 | 4 | `static Alerts.Standing standing(Game g, Alerts.Kind kind)` |  |

### 9. EVERY ONE OF TODAY'S WARNINGS HAS ITS KIND (lines 489-653)

| line | len | member | says |
|---:|---:|---|---|
| 543 | 110 | `static Game everyWarning()` |  |

### 10. A CURRENCY REFORM (lines 654-750)

| line | len | member | says |
|---:|---:|---|---|
| 662 | 1 | **type** `record Reformed(Game city, Alerts.Standing before, Alerts.Reading read, Alerts.Standing after, boolean done)` | A city with tax, its treasury overdrawn past two steps for months and put away; then its currency reformed. |
| 664 | 24 | `static Reformed reformed(String label, GameFiles files)` |  |
| 690 | 10 | `static boolean scaled(Alerts.Standing before, Alerts.Standing after)` | The treasury's months a hundredth of what they were, the dismissal and its step unmoved. |
| 701 | 31 | `static void aReform()` |  |
| 734 | 16 | `static boolean saveChecks()` | SaveFileCheck: a treasury's dismissed alert reformed in the middle crosses a save, in the new money. |

### 11. A MONTH WITH NO FIGURE IS A GAP (lines 751-783)

| line | len | member | says |
|---:|---:|---|---|
| 754 | 29 | `static void gaps()` |  |

### 12. THE SUGGESTION IS THE ALERT'S OWN NEED'S (lines 784-839)

| line | len | member | says |
|---:|---:|---|---|
| 789 | 3 | `static BuildAdvice.Suggestion suggestion(BuildAdvice.Measure m)` | A suggestion of Build's for a measure, and nothing else of it. |
| 793 | 3 | `static CityNeeds.Need need(CityNeeds.Kind kind, CareType care, EducationType school, boolean wires)` |  |
| 797 | 3 | `static Alerts.Reading reads(CityNeeds.Need need)` |  |
| 801 | 38 | `static void theAdviceIsTheNeeds()` |  |

### 13. ONE VERDICT: THE MARK, THE CIRCLE AND THE ROW (UX17) (lines 840-1070)

| line | len | member | says |
|---:|---:|---|---|
| 845 | 8 | `static Alerts.Kind markOf(CityNeeds.Need n)` | The mark a need is told by; null for the freight, which is the investors' and has a circle and no mark. |
| 854 | 5 | `static Map<Alerts.Kind, Alerts.Reading> marks(Game g)` |  |
| 860 | 1 | `static String tone(boolean holds, boolean bad)` |  |
| 863 | 23 | `static String apart(Game g)` | Where a city's marks and its circles, rows and list part, or null: a mark red and its need not, or its need red and it not; a red circle over a mark that is not; a listed row with no mark. |
| 887 | 4 | `static CityNeeds.Need row(Game g, CityNeeds.Kind kind)` |  |
| 892 | 4 | `static CityNeeds.Ring circle(Game g, CityNeeds.Circle c)` |  |
| 898 | 23 | `static void serve(Game g, CityNeeds.Kind kind, double share)` | The city's streets, water or power serving this share of what is asked of them. |
| 923 | 5 | `static int crossed(double[] steps, double share)` | How many of a served row's steps a share has crossed, as Reading.crossed() counts them. |
| 929 | 134 | `static void oneVerdict()` |  |
| 1064 | 6 | `private static void bankWarning(Alerts.Reading r, String warning)` |  |

### THE CITIES, AND WHAT CAUSES EACH KIND (lines 1071-1268)

| line | len | member | says |
|---:|---:|---|---|
| 1076 | 8 | `static Game founded(String label)` | A city founded, before its first month: nobody has arrived, and nothing holds. |
| 1086 | 10 | `static Game town(String label, int months)` | ...and one given homes for a town and nothing else, and months to fill them: people with no work, no school and no doctor. |
| 1097 | 4 | `static BuildingsTemplate template(Game g, String name)` |  |
| 1102 | 4 | `static Alerts.Reading of(Game g, Alerts.Kind kind)` |  |
| 1108 | 5 | `static void retire(Game g, java.util.function.Predicate<BuildingsTemplate> picked)` | Every unit of the buildings a test picks, retired. |
| 1114 | 12 | `static Field field(Class<?> type, String name)` |  |
| 1127 | 7 | `static void set(Object of, String name, Object value)` |  |
| 1136 | 7 | `static<T> T get(Object of, String name)` |  |
| 1149 | 100 | `static Alerts.Reading cause(Game g, Alerts.Kind kind)` | One kind's condition caused on a city, and its reading after: the figure itself where a month would overwrite the cause. |
| 1251 | 17 | `static void year(Game g, String series, Number was, Number is)` | Three years of the record as a city keeps it, the last of them down from `was` to `is`, prices level. |

### 14. THE FIGURE THAT HEADS AN ALERT IS THE ONE ITS LINE IS ABOUT (UX23, CHECK 4) (lines 1269-1382)

| line | len | member | says |
|---:|---:|---|---|
| 1273 | 109 | `static void figures()` |  |

### 15. THE GROUPS AND THE THREE ORDERS (UX23) (lines 1383-1438)

| line | len | member | says |
|---:|---:|---|---|
| 1387 | 51 | `static void groups()` |  |

### 16. THE RECORD'S COUNTS: the inbox's, so no screen counts them (UX23) (lines 1439-1458)

| line | len | member | says |
|---:|---:|---|---|
| 1443 | 15 | `static void recordCounts()` |  |

### 17 and 18. THE DRAWN PAGE: the open list, the letters, the history and the mail chip (UX23) (lines 1459-1774)

| line | len | member | says |
|---:|---:|---|---|
| 1472 | 1 | **type** `interface Work` | Work that may throw what the toolkit's bench throws. |
| 1472 | 1 | `void run() throws Exception` _(in AlertsCheck.Work)_ |  |
| 1475 | 9 | `static void quietlyDo(Work work) throws Exception` | What the model prints while a month is played is kept out of the check's. |
| 1487 | 25 | `static void foundCity(int months, boolean grown) throws Exception` |  |
| 1514 | 13 | `static void causeMore() throws Exception` | The kinds this page is checked on, caused where they do not hold. |
| 1529 | 1 | `static String titleOf(Alerts.Alert a)` | What the open list says of one alert: its title, and "  ×n" where several of its kind hold. |
| 1531 | 1 | `static int at(List<String> words, String exact)` |  |
| 1533 | 1 | `static long times(List<String> words, String exact)` |  |
| 1535 | 17 | `static void drawn(Game influenza) throws Exception` |  |
| 1553 | 18 | `static void influenzaDetail(Game wave) throws Exception` |  |
| 1572 | 133 | `static void openList(String label) throws Exception` |  |
| 1706 | 69 | `static void lettersAndHistory(String label) throws Exception` |  |

### 19. THE CITY'S ALERT MARKS, THE CHIP OF AMBERS AND THE CARD (UX23, mockup 11) (lines 1775-2099)

| line | len | member | says |
|---:|---:|---|---|
| 1794 | 12 | `static void causeTiles() throws Exception` |  |
| 1808 | 10 | `static List<Alerts.Alert> expectedReds(Alerts.View view)` | The reds as the row should stand: the needs' order by group, and inside a group the one the row took last first. |
| 1819 | 1 | `static boolean grownCity(String label)` |  |
| 1821 | 3 | `static boolean meet(double[] a, double[] b)` |  |
| 1825 | 5 | `static List<String> kindsOf(List<String> says)` |  |
| 1831 | 188 | `static void cityMarks(String label) throws Exception` |  |
| 2020 | 79 | `static void cityStrip(String label) throws Exception` |  |

