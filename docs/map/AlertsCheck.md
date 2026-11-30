# AlertsCheck.java - 801 lines · 31 methods · 5 constants · harnesses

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
> Every fixture CAUSES its condition on a city founded for it; none reads a played city.

**Uses:** [Alerts](Alerts.md) (237), [Inbox](Inbox.md) (58), [CityNeeds](CityNeeds.md) (29), [Game](Game.md) (26), [Notice](Notice.md) (8), [GovernmentView](GovernmentView.md) (5), [BuildingsTemplate](BuildingsTemplate.md) (4), [GameFiles](GameFiles.md) (3), [LandmassView](LandmassView.md) (2), [CareType](CareType.md) (2), [PriceIndex](PriceIndex.md) (2), [ForeignAccounts](ForeignAccounts.md) (1), [Founding](Founding.md) (1), [WageBand](WageBand.md) (1), [Bank](Bank.md) (1), [BusinessDebtManager](BusinessDebtManager.md) (1), [HistorySave](HistorySave.md) (1)

**Used by (1):** [FrameCheck](FrameCheck.md)

## Sections

| line | section |
|---:|---|
| 67 | · readings made here, so a figure is what the section says it is |
| 128 | 1. ONE MARK A KIND |
| 166 | 2. BAD BEFORE WARNINGS, THEN THE NEWEST |
| 204 | 3. EIGHT SHOW, THE REST FOLD |
| 226 | 4. A DISMISSED ALERT STAYS OUT |
| 265 | 5. BACK A STEP WORSE |
| 322 | 6. BACK A YEAR ON |
| 346 | 7. IT LEAVES WHEN ITS CONDITION CLEARS |
| 391 | 8. THE DISMISSED SET, SAVED AND LOADED |
| 466 | 9. EVERY ONE OF TODAY'S WARNINGS HAS ITS KIND |
| 606 | THE CITIES, AND WHAT CAUSES EACH KIND |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 70 | `AlertsCheck.STEPS` | `{ 10, 20, 30 }` | The steps of every made reading: worse as it rises. |
| 471 | `AlertsCheck.NEEDS_YOU` | `new EnumMap<>(Map.ofEntries(Map.entry(CityNeeds.Kind.POWER, List.of(Alerts.Ki...` | What the header's list showed, and the kind each row is now; CARE is told by its care type. |
| 497 | `AlertsCheck.NOTICES` | `Map.ofEntries(Map.entry("shedding", List.of(Alerts.Kind.BUILDERS)), Map.entry...` | The inbox's standing notices, and the kinds each is now: what a toast told. |
| 515 | `AlertsCheck.LETTERS` | `List.of("resolved", "preferred", "demolished", "autobuild-land", "autobuild-a...` | What stays a letter: it happened, it is read once, and it is never a mark. |
| 680 | `AlertsCheck.LIVED` | `EnumSet.of(Alerts.Kind.GENERAL_CARE, Alerts.Kind.CHILDCARE, Alerts.Kind.SENIO...` | The kinds whose condition is measured on people who have arrived, a bank that has opened or a month on record. |

## Fields (state)

| line | field | says |
|---:|---|---|
| 47 | `static int fails` |  |
| 48 | `static PrintStream out` |  |
| 49 | `static PrintStream quiet` |  |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 45 | 757 | **type** `public class AlertsCheck` | The alert row's model: one mark a kind, in order, put away and back by the rules, and every warning of the game a kind. |
| 51 | 4 | `static void assertTrue(String label, boolean ok)` |  |
| 56 | 4 | `static void report(String label, boolean ok, String detail)` |  |
| 61 | 5 | `static void quietly(Runnable r)` |  |

### readings made here, so a figure is what the section says it is (lines 67-127)

| line | len | member | says |
|---:|---:|---|---|
| 72 | 4 | `static Alerts.Reading reading(Alerts.Kind kind, boolean holds, boolean bad, double value)` |  |
| 77 | 3 | `static Alerts.Reading water(double value)` |  |
| 82 | 5 | `static int live(Alerts alerts, Inbox inbox, int from, double...figures)` | The months of one figure, taken one a month from `from`. |
| 88 | 6 | `static List<String> said(Inbox inbox, Alerts.Kind kind)` |  |
| 95 | 5 | `static List<Alerts.Kind> kinds(List<Alerts.Alert> alerts)` |  |
| 101 | 3 | `static boolean onRow(Alerts alerts, Alerts.Reading r, int month)` |  |
| 105 | 3 | `static boolean putAway(Alerts alerts, Alerts.Reading r, int month)` |  |
| 109 | 18 | `public static void main(String[] args) throws Exception` |  |

### 1. ONE MARK A KIND (lines 128-165)

| line | len | member | says |
|---:|---:|---|---|
| 131 | 34 | `static void oneMarkAKind()` |  |

### 2. BAD BEFORE WARNINGS, THEN THE NEWEST (lines 166-203)

| line | len | member | says |
|---:|---:|---|---|
| 169 | 34 | `static void order()` |  |

### 3. EIGHT SHOW, THE REST FOLD (lines 204-225)

| line | len | member | says |
|---:|---:|---|---|
| 207 | 18 | `static void eight()` |  |

### 4. A DISMISSED ALERT STAYS OUT (lines 226-264)

| line | len | member | says |
|---:|---:|---|---|
| 229 | 35 | `static void staysOut()` |  |

### 5. BACK A STEP WORSE (lines 265-321)

| line | len | member | says |
|---:|---:|---|---|
| 268 | 53 | `static void aStepWorse()` |  |

### 6. BACK A YEAR ON (lines 322-345)

| line | len | member | says |
|---:|---:|---|---|
| 325 | 20 | `static void aYearOn()` |  |

### 7. IT LEAVES WHEN ITS CONDITION CLEARS (lines 346-390)

| line | len | member | says |
|---:|---:|---|---|
| 349 | 41 | `static void clears()` |  |

### 8. THE DISMISSED SET, SAVED AND LOADED (lines 391-465)

| line | len | member | says |
|---:|---:|---|---|
| 394 | 66 | `static void saved()` |  |
| 461 | 4 | `static Alerts.Standing standing(Game g, Alerts.Kind kind)` |  |

### 9. EVERY ONE OF TODAY'S WARNINGS HAS ITS KIND (lines 466-605)

| line | len | member | says |
|---:|---:|---|---|
| 518 | 87 | `static void everyWarning()` |  |

### THE CITIES, AND WHAT CAUSES EACH KIND (lines 606-801)

| line | len | member | says |
|---:|---:|---|---|
| 611 | 8 | `static Game founded(String label)` | A city founded, before its first month: nobody has arrived, and nothing holds. |
| 621 | 10 | `static Game town(String label, int months)` | ...and one given homes for a town and nothing else, and months to fill them: people with no work, no school and no doctor. |
| 632 | 4 | `static BuildingsTemplate template(Game g, String name)` |  |
| 637 | 4 | `static Alerts.Reading of(Game g, Alerts.Kind kind)` |  |
| 643 | 5 | `static void retire(Game g, java.util.function.Predicate<BuildingsTemplate> picked)` | Every unit of the buildings a test picks, retired. |
| 649 | 12 | `static Field field(Class<?> type, String name)` |  |
| 662 | 7 | `static void set(Object of, String name, Object value)` |  |
| 671 | 7 | `static<T> T get(Object of, String name)` |  |
| 684 | 98 | `static Alerts.Reading cause(Game g, Alerts.Kind kind)` | One kind's condition caused on a city, and its reading after: the figure itself where a month would overwrite the cause. |
| 784 | 17 | `static void year(Game g, String series, Number was, Number is)` | Three years of the record as a city keeps it, the last of them down from `was` to `is`, prices level. |

