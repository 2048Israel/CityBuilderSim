# AlertsCheck.java - 1,222 lines · 49 methods · 6 constants · harnesses

`ham/citybuildersim/AlertsCheck.java` - generated 2026-12-04 by CodeMap; line numbers are as of that run.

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

**Uses:** [Alerts](Alerts.md) (333), [CityNeeds](CityNeeds.md) (105), [Inbox](Inbox.md) (64), [Game](Game.md) (48), [BuildAdvice](BuildAdvice.md) (20), [CareType](CareType.md) (11), [Notice](Notice.md) (8), [GameFiles](GameFiles.md) (7), [GovernmentView](GovernmentView.md) (5), [BuildingsTemplate](BuildingsTemplate.md) (5), [EducationType](EducationType.md) (3), [LandmassView](LandmassView.md) (2), [Founding](Founding.md) (2), [PriceIndex](PriceIndex.md) (2), [ForeignAccounts](ForeignAccounts.md) (1), [UtilitiesHandler](UtilitiesHandler.md) (1), [InfrastructureManager](InfrastructureManager.md) (1), [Substations](Substations.md) (1), [WageBand](WageBand.md) (1), [Bank](Bank.md) (1), [BusinessDebtManager](BusinessDebtManager.md) (1), [HistorySave](HistorySave.md) (1)

**Used by (2):** [FrameCheck](FrameCheck.md), [SaveFileCheck](SaveFileCheck.md)

## Sections

| line | section |
|---:|---|
| 81 | · readings made here, so a figure is what the section says it is |
| 144 | 1. ONE MARK A KIND |
| 182 | 2. BAD BEFORE WARNINGS, THEN THE NEWEST |
| 220 | 3. EIGHT SHOW, THE REST FOLD |
| 242 | 4. A DISMISSED ALERT STAYS OUT |
| 281 | 5. BACK A STEP WORSE |
| 338 | 6. BACK A YEAR ON |
| 362 | 7. IT LEAVES WHEN ITS CONDITION CLEARS |
| 407 | 8. THE DISMISSED SET, SAVED AND LOADED |
| 482 | 9. EVERY ONE OF TODAY'S WARNINGS HAS ITS KIND |
| 621 | 10. A CURRENCY REFORM |
| 718 | 11. A MONTH WITH NO FIGURE IS A GAP |
| 751 | 12. THE SUGGESTION IS THE ALERT'S OWN NEED'S |
| 807 | 13. ONE VERDICT: THE MARK, THE CIRCLE AND THE ROW (UX17) |
| 1026 | THE CITIES, AND WHAT CAUSES EACH KIND |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 84 | `AlertsCheck.STEPS` | `{ 10, 20, 30 }` | The steps of every made reading: worse as it rises. |
| 487 | `AlertsCheck.NEEDS_YOU` | `new EnumMap<>(Map.ofEntries(Map.entry(CityNeeds.Kind.POWER, List.of(Alerts.Ki...` | What the header's list showed, and the kind each row is now; CARE is told by its care type. |
| 513 | `AlertsCheck.NOTICES` | `Map.ofEntries(Map.entry("shedding", List.of(Alerts.Kind.BUILDERS)), Map.entry...` | The inbox's standing notices, and the kinds each is now: what a toast told. |
| 531 | `AlertsCheck.LETTERS` | `List.of("resolved", "preferred", "demolished", "autobuild-land", "autobuild-a...` | What stays a letter: it happened, it is read once, and it is never a mark. |
| 626 | `AlertsCheck.LOP` | `100` | The reform's factor. |
| 1100 | `AlertsCheck.LIVED` | `EnumSet.of(Alerts.Kind.GENERAL_CARE, Alerts.Kind.CHILDCARE, Alerts.Kind.SENIO...` | The kinds whose condition is measured on people who have arrived, a bank that has opened or a month on record. |

## Fields (state)

| line | field | says |
|---:|---|---|
| 61 | `static int fails` |  |
| 62 | `static PrintStream out` |  |
| 63 | `static PrintStream quiet` |  |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 59 | 1164 | **type** `public class AlertsCheck` | The alert row's model: one mark a kind, in order, put away and back by the rules, and every warning of the game a kind. |
| 65 | 4 | `static void assertTrue(String label, boolean ok)` |  |
| 70 | 4 | `static void report(String label, boolean ok, String detail)` |  |
| 75 | 5 | `static void quietly(Runnable r)` |  |

### readings made here, so a figure is what the section says it is (lines 81-143)

| line | len | member | says |
|---:|---:|---|---|
| 86 | 4 | `static Alerts.Reading reading(Alerts.Kind kind, boolean holds, boolean bad, double value)` |  |
| 91 | 3 | `static Alerts.Reading water(double value)` |  |
| 96 | 5 | `static int live(Alerts alerts, Inbox inbox, int from, double...figures)` | The months of one figure, taken one a month from `from`. |
| 102 | 6 | `static List<String> said(Inbox inbox, Alerts.Kind kind)` |  |
| 109 | 5 | `static List<Alerts.Kind> kinds(List<Alerts.Alert> alerts)` |  |
| 115 | 3 | `static boolean onRow(Alerts alerts, Alerts.Reading r, int month)` |  |
| 119 | 3 | `static boolean putAway(Alerts alerts, Alerts.Reading r, int month)` |  |
| 123 | 20 | `public static void main(String[] args) throws Exception` |  |

### 1. ONE MARK A KIND (lines 144-181)

| line | len | member | says |
|---:|---:|---|---|
| 147 | 34 | `static void oneMarkAKind()` |  |

### 2. BAD BEFORE WARNINGS, THEN THE NEWEST (lines 182-219)

| line | len | member | says |
|---:|---:|---|---|
| 185 | 34 | `static void order()` |  |

### 3. EIGHT SHOW, THE REST FOLD (lines 220-241)

| line | len | member | says |
|---:|---:|---|---|
| 223 | 18 | `static void eight()` |  |

### 4. A DISMISSED ALERT STAYS OUT (lines 242-280)

| line | len | member | says |
|---:|---:|---|---|
| 245 | 35 | `static void staysOut()` |  |

### 5. BACK A STEP WORSE (lines 281-337)

| line | len | member | says |
|---:|---:|---|---|
| 284 | 53 | `static void aStepWorse()` |  |

### 6. BACK A YEAR ON (lines 338-361)

| line | len | member | says |
|---:|---:|---|---|
| 341 | 20 | `static void aYearOn()` |  |

### 7. IT LEAVES WHEN ITS CONDITION CLEARS (lines 362-406)

| line | len | member | says |
|---:|---:|---|---|
| 365 | 41 | `static void clears()` |  |

### 8. THE DISMISSED SET, SAVED AND LOADED (lines 407-481)

| line | len | member | says |
|---:|---:|---|---|
| 410 | 66 | `static void saved()` |  |
| 477 | 4 | `static Alerts.Standing standing(Game g, Alerts.Kind kind)` |  |

### 9. EVERY ONE OF TODAY'S WARNINGS HAS ITS KIND (lines 482-620)

| line | len | member | says |
|---:|---:|---|---|
| 534 | 86 | `static void everyWarning()` |  |

### 10. A CURRENCY REFORM (lines 621-717)

| line | len | member | says |
|---:|---:|---|---|
| 629 | 1 | **type** `record Reformed(Game city, Alerts.Standing before, Alerts.Reading read, Alerts.Standing after, boolean done)` | A city with tax, its treasury overdrawn past two steps for months and put away; then its currency reformed. |
| 631 | 24 | `static Reformed reformed(String label, GameFiles files)` |  |
| 657 | 10 | `static boolean scaled(Alerts.Standing before, Alerts.Standing after)` | The treasury's months a hundredth of what they were, the dismissal and its step unmoved. |
| 668 | 31 | `static void aReform()` |  |
| 701 | 16 | `static boolean saveChecks()` | SaveFileCheck: a treasury's dismissed alert reformed in the middle crosses a save, in the new money. |

### 11. A MONTH WITH NO FIGURE IS A GAP (lines 718-750)

| line | len | member | says |
|---:|---:|---|---|
| 721 | 29 | `static void gaps()` |  |

### 12. THE SUGGESTION IS THE ALERT'S OWN NEED'S (lines 751-806)

| line | len | member | says |
|---:|---:|---|---|
| 756 | 3 | `static BuildAdvice.Suggestion suggestion(BuildAdvice.Measure m)` | A suggestion of Build's for a measure, and nothing else of it. |
| 760 | 3 | `static CityNeeds.Need need(CityNeeds.Kind kind, CareType care, EducationType school, boolean wires)` |  |
| 764 | 3 | `static Alerts.Reading reads(CityNeeds.Need need)` |  |
| 768 | 38 | `static void theAdviceIsTheNeeds()` |  |

### 13. ONE VERDICT: THE MARK, THE CIRCLE AND THE ROW (UX17) (lines 807-1025)

| line | len | member | says |
|---:|---:|---|---|
| 812 | 8 | `static Alerts.Kind markOf(CityNeeds.Need n)` | The mark a need is told by; null for the freight, which is the investors' and has a circle and no mark. |
| 821 | 5 | `static Map<Alerts.Kind, Alerts.Reading> marks(Game g)` |  |
| 827 | 1 | `static String tone(boolean holds, boolean bad)` |  |
| 830 | 23 | `static String apart(Game g)` | Where a city's marks and its circles, rows and list part, or null: a mark red and its need not, or its need red and it not; a red circle over a mark that is not; a listed row with no mark. |
| 854 | 4 | `static CityNeeds.Need row(Game g, CityNeeds.Kind kind)` |  |
| 859 | 4 | `static CityNeeds.Ring circle(Game g, CityNeeds.Circle c)` |  |
| 865 | 23 | `static void serve(Game g, CityNeeds.Kind kind, double share)` | The city's streets, water or power serving this share of what is asked of them. |
| 890 | 5 | `static int crossed(double[] steps, double share)` | How many of a served row's steps a share has crossed, as Reading.crossed() counts them. |
| 896 | 129 | `static void oneVerdict()` |  |

### THE CITIES, AND WHAT CAUSES EACH KIND (lines 1026-1222)

| line | len | member | says |
|---:|---:|---|---|
| 1031 | 8 | `static Game founded(String label)` | A city founded, before its first month: nobody has arrived, and nothing holds. |
| 1041 | 10 | `static Game town(String label, int months)` | ...and one given homes for a town and nothing else, and months to fill them: people with no work, no school and no doctor. |
| 1052 | 4 | `static BuildingsTemplate template(Game g, String name)` |  |
| 1057 | 4 | `static Alerts.Reading of(Game g, Alerts.Kind kind)` |  |
| 1063 | 5 | `static void retire(Game g, java.util.function.Predicate<BuildingsTemplate> picked)` | Every unit of the buildings a test picks, retired. |
| 1069 | 12 | `static Field field(Class<?> type, String name)` |  |
| 1082 | 7 | `static void set(Object of, String name, Object value)` |  |
| 1091 | 7 | `static<T> T get(Object of, String name)` |  |
| 1104 | 99 | `static Alerts.Reading cause(Game g, Alerts.Kind kind)` | One kind's condition caused on a city, and its reading after: the figure itself where a month would overwrite the cause. |
| 1205 | 17 | `static void year(Game g, String series, Number was, Number is)` | Three years of the record as a city keeps it, the last of them down from `was` to `is`, prices level. |

