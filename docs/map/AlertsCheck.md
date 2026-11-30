# AlertsCheck.java - 998 lines · 40 methods · 6 constants · harnesses

`ham/citybuildersim/AlertsCheck.java` - generated 2026-11-30 by CodeMap; line numbers are as of that run.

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
> Every fixture CAUSES its condition on a city founded for it; none reads a played city.

**Uses:** [Alerts](Alerts.md) (282), [Inbox](Inbox.md) (61), [CityNeeds](CityNeeds.md) (50), [Game](Game.md) (37), [BuildAdvice](BuildAdvice.md) (20), [Notice](Notice.md) (8), [GameFiles](GameFiles.md) (7), [GovernmentView](GovernmentView.md) (5), [CareType](CareType.md) (5), [BuildingsTemplate](BuildingsTemplate.md) (4), [EducationType](EducationType.md) (3), [LandmassView](LandmassView.md) (2), [Founding](Founding.md) (2), [PriceIndex](PriceIndex.md) (2), [ForeignAccounts](ForeignAccounts.md) (1), [WageBand](WageBand.md) (1), [Bank](Bank.md) (1), [BusinessDebtManager](BusinessDebtManager.md) (1), [HistorySave](HistorySave.md) (1)

**Used by (2):** [FrameCheck](FrameCheck.md), [SaveFileCheck](SaveFileCheck.md)

## Sections

| line | section |
|---:|---|
| 75 | · readings made here, so a figure is what the section says it is |
| 137 | 1. ONE MARK A KIND |
| 175 | 2. BAD BEFORE WARNINGS, THEN THE NEWEST |
| 213 | 3. EIGHT SHOW, THE REST FOLD |
| 235 | 4. A DISMISSED ALERT STAYS OUT |
| 274 | 5. BACK A STEP WORSE |
| 331 | 6. BACK A YEAR ON |
| 355 | 7. IT LEAVES WHEN ITS CONDITION CLEARS |
| 400 | 8. THE DISMISSED SET, SAVED AND LOADED |
| 475 | 9. EVERY ONE OF TODAY'S WARNINGS HAS ITS KIND |
| 617 | 10. A CURRENCY REFORM |
| 714 | 11. A MONTH WITH NO FIGURE IS A GAP |
| 747 | 12. THE SUGGESTION IS THE ALERT'S OWN NEED'S |
| 803 | THE CITIES, AND WHAT CAUSES EACH KIND |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 78 | `AlertsCheck.STEPS` | `{ 10, 20, 30 }` | The steps of every made reading: worse as it rises. |
| 480 | `AlertsCheck.NEEDS_YOU` | `new EnumMap<>(Map.ofEntries(Map.entry(CityNeeds.Kind.POWER, List.of(Alerts.Ki...` | What the header's list showed, and the kind each row is now; CARE is told by its care type. |
| 506 | `AlertsCheck.NOTICES` | `Map.ofEntries(Map.entry("shedding", List.of(Alerts.Kind.BUILDERS)), Map.entry...` | The inbox's standing notices, and the kinds each is now: what a toast told. |
| 524 | `AlertsCheck.LETTERS` | `List.of("resolved", "preferred", "demolished", "autobuild-land", "autobuild-a...` | What stays a letter: it happened, it is read once, and it is never a mark. |
| 622 | `AlertsCheck.LOP` | `100` | The reform's factor. |
| 877 | `AlertsCheck.LIVED` | `EnumSet.of(Alerts.Kind.GENERAL_CARE, Alerts.Kind.CHILDCARE, Alerts.Kind.SENIO...` | The kinds whose condition is measured on people who have arrived, a bank that has opened or a month on record. |

## Fields (state)

| line | field | says |
|---:|---|---|
| 55 | `static int fails` |  |
| 56 | `static PrintStream out` |  |
| 57 | `static PrintStream quiet` |  |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 53 | 946 | **type** `public class AlertsCheck` | The alert row's model: one mark a kind, in order, put away and back by the rules, and every warning of the game a kind. |
| 59 | 4 | `static void assertTrue(String label, boolean ok)` |  |
| 64 | 4 | `static void report(String label, boolean ok, String detail)` |  |
| 69 | 5 | `static void quietly(Runnable r)` |  |

### readings made here, so a figure is what the section says it is (lines 75-136)

| line | len | member | says |
|---:|---:|---|---|
| 80 | 4 | `static Alerts.Reading reading(Alerts.Kind kind, boolean holds, boolean bad, double value)` |  |
| 85 | 3 | `static Alerts.Reading water(double value)` |  |
| 90 | 5 | `static int live(Alerts alerts, Inbox inbox, int from, double...figures)` | The months of one figure, taken one a month from `from`. |
| 96 | 6 | `static List<String> said(Inbox inbox, Alerts.Kind kind)` |  |
| 103 | 5 | `static List<Alerts.Kind> kinds(List<Alerts.Alert> alerts)` |  |
| 109 | 3 | `static boolean onRow(Alerts alerts, Alerts.Reading r, int month)` |  |
| 113 | 3 | `static boolean putAway(Alerts alerts, Alerts.Reading r, int month)` |  |
| 117 | 19 | `public static void main(String[] args) throws Exception` |  |

### 1. ONE MARK A KIND (lines 137-174)

| line | len | member | says |
|---:|---:|---|---|
| 140 | 34 | `static void oneMarkAKind()` |  |

### 2. BAD BEFORE WARNINGS, THEN THE NEWEST (lines 175-212)

| line | len | member | says |
|---:|---:|---|---|
| 178 | 34 | `static void order()` |  |

### 3. EIGHT SHOW, THE REST FOLD (lines 213-234)

| line | len | member | says |
|---:|---:|---|---|
| 216 | 18 | `static void eight()` |  |

### 4. A DISMISSED ALERT STAYS OUT (lines 235-273)

| line | len | member | says |
|---:|---:|---|---|
| 238 | 35 | `static void staysOut()` |  |

### 5. BACK A STEP WORSE (lines 274-330)

| line | len | member | says |
|---:|---:|---|---|
| 277 | 53 | `static void aStepWorse()` |  |

### 6. BACK A YEAR ON (lines 331-354)

| line | len | member | says |
|---:|---:|---|---|
| 334 | 20 | `static void aYearOn()` |  |

### 7. IT LEAVES WHEN ITS CONDITION CLEARS (lines 355-399)

| line | len | member | says |
|---:|---:|---|---|
| 358 | 41 | `static void clears()` |  |

### 8. THE DISMISSED SET, SAVED AND LOADED (lines 400-474)

| line | len | member | says |
|---:|---:|---|---|
| 403 | 66 | `static void saved()` |  |
| 470 | 4 | `static Alerts.Standing standing(Game g, Alerts.Kind kind)` |  |

### 9. EVERY ONE OF TODAY'S WARNINGS HAS ITS KIND (lines 475-616)

| line | len | member | says |
|---:|---:|---|---|
| 527 | 89 | `static void everyWarning()` |  |

### 10. A CURRENCY REFORM (lines 617-713)

| line | len | member | says |
|---:|---:|---|---|
| 625 | 1 | **type** `record Reformed(Game city, Alerts.Standing before, Alerts.Reading read, Alerts.Standing after, boolean done)` | A city with tax, its treasury overdrawn past two steps for months and put away; then its currency reformed. |
| 627 | 24 | `static Reformed reformed(String label, GameFiles files)` |  |
| 653 | 10 | `static boolean scaled(Alerts.Standing before, Alerts.Standing after)` | The treasury's months a hundredth of what they were, the dismissal and its step unmoved. |
| 664 | 31 | `static void aReform()` |  |
| 697 | 16 | `static boolean saveChecks()` | SaveFileCheck: a treasury's dismissed alert reformed in the middle crosses a save, in the new money. |

### 11. A MONTH WITH NO FIGURE IS A GAP (lines 714-746)

| line | len | member | says |
|---:|---:|---|---|
| 717 | 29 | `static void gaps()` |  |

### 12. THE SUGGESTION IS THE ALERT'S OWN NEED'S (lines 747-802)

| line | len | member | says |
|---:|---:|---|---|
| 752 | 3 | `static BuildAdvice.Suggestion suggestion(BuildAdvice.Measure m)` | A suggestion of Build's for a measure, and nothing else of it. |
| 756 | 3 | `static CityNeeds.Need need(CityNeeds.Kind kind, CareType care, EducationType school, boolean wires)` |  |
| 760 | 3 | `static Alerts.Reading reads(CityNeeds.Need need)` |  |
| 764 | 38 | `static void theAdviceIsTheNeeds()` |  |

### THE CITIES, AND WHAT CAUSES EACH KIND (lines 803-998)

| line | len | member | says |
|---:|---:|---|---|
| 808 | 8 | `static Game founded(String label)` | A city founded, before its first month: nobody has arrived, and nothing holds. |
| 818 | 10 | `static Game town(String label, int months)` | ...and one given homes for a town and nothing else, and months to fill them: people with no work, no school and no doctor. |
| 829 | 4 | `static BuildingsTemplate template(Game g, String name)` |  |
| 834 | 4 | `static Alerts.Reading of(Game g, Alerts.Kind kind)` |  |
| 840 | 5 | `static void retire(Game g, java.util.function.Predicate<BuildingsTemplate> picked)` | Every unit of the buildings a test picks, retired. |
| 846 | 12 | `static Field field(Class<?> type, String name)` |  |
| 859 | 7 | `static void set(Object of, String name, Object value)` |  |
| 868 | 7 | `static<T> T get(Object of, String name)` |  |
| 881 | 98 | `static Alerts.Reading cause(Game g, Alerts.Kind kind)` | One kind's condition caused on a city, and its reading after: the figure itself where a month would overwrite the cause. |
| 981 | 17 | `static void year(Game g, String series, Number was, Number is)` | Three years of the record as a city keeps it, the last of them down from `was` to `is`, prices level. |

