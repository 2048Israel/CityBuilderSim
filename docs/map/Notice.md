# Notice.java - 148 lines · 22 methods · 0 constants · model

`ham/citybuildersim/Notice.java` - generated 2026-12-17 by CodeMap; line numbers are as of that run.

> One thing the city needs told about, and whether anybody has looked at it.
> 
> WHY THE TEXT IS STORED RATHER THAN REBUILT
> 
> Every other panel in this game derives its words from the city as it is now,
> and that is right for a panel, because a panel describes the present. A
> notice does not. A notice says "on month 340 your builders started being laid
> off, and here is what it was costing", and by the time the player reads it
> the city may have moved on - so rebuilding the sentence from today's figures
> would rewrite history, and a RESOLVED notice could not be rebuilt at all: the
> condition it describes is gone, and the numbers behind it with it.
> 
> So the body is written when the notice is raised and refreshed every month it
> is still true, which keeps a live warning current and freezes a resolved one
> at the last thing it actually said.
> 
> THREE MONTHS, AND THEY MEAN DIFFERENT THINGS
> 
> raised   - when the city first said it. Never changes.
> read     - when the player opened it. 0 while unread, and unread is what
>            makes a notice force the inbox open.
> resolved - when the condition stopped being true. 0 while it still is. A
>            resolved notice stays in the list, greyed, for two years.

**Uses:** [GameFiles](GameFiles.md) (2)

**Used by (36):** [Alerts](Alerts.md), [AlertsCheck](AlertsCheck.md), [AlertsScreen](AlertsScreen.md), [AuctionCheck](AuctionCheck.md), [AutoBuildCheck](AutoBuildCheck.md), [BankCheck](BankCheck.md), [CausesOfDeathCheck](CausesOfDeathCheck.md), [ConstructionControlCheck](ConstructionControlCheck.md), [DataSave](DataSave.md), [DenominationCheck](DenominationCheck.md), [DiscoveryCheck](DiscoveryCheck.md), [DrawnEdgeCheck](DrawnEdgeCheck.md), [EdgeBench](EdgeBench.md), [FB13Check](FB13Check.md), [FirstHourBench](FirstHourBench.md), [FirstHourCheck](FirstHourCheck.md), [FrameBench](FrameBench.md), [FundCheck](FundCheck.md), [Game](Game.md), [GoldStandardCheck](GoldStandardCheck.md), [Inbox](Inbox.md), [InboxCheck](InboxCheck.md), [KeptCheck](KeptCheck.md), [LandmassCheck](LandmassCheck.md), [LaunchNoteBench](LaunchNoteBench.md), [LaunchNoteCheck](LaunchNoteCheck.md), [LongPlaytest](LongPlaytest.md), [MoneyPagesCheck](MoneyPagesCheck.md), [PlaytestFixCheck](PlaytestFixCheck.md), [PrizeCheck](PrizeCheck.md), [SaveCompatibilityCheck](SaveCompatibilityCheck.md), [SaveSafetyCheck](SaveSafetyCheck.md), [SaveSlotCheck](SaveSlotCheck.md), [SoundCheck](SoundCheck.md), [UserInterface](UserInterface.md), [WaterStaffCheck](WaterStaffCheck.md)

## Fields (state)

| line | field | says |
|---:|---|---|
| 38 | `private String key` | Which condition this is. |
| 40 | `private String title` |  |
| 41 | `private List<String> body` |  |
| 43 | `private int raised` |  |
| 44 | `private int read` |  |
| 45 | `private int resolved` |  |
| 48 | `private SaveContext saveContext` | Immutable subject of a disk-pair warning; absent in notices written by older builds. |

## Methods, in file order

| line | len | member | says |
|---:|---:|---|---|
| 33 | 116 | **type** `public class Notice implements Cloneable` | One thing the city needs told about, and whether anybody has looked at it. |
| 51 | 5 | **type** `record SaveContext(String target, String cityId)` | A repair belongs to one actual destination and founding city, independently of a fork's timeline. |
| 52 | 3 | `static SaveContext of(java.nio.file.Path target, String cityId)` _(in Notice.SaveContext)_ |  |
| 57 | 1 | `SaveContext saveContext()` |  |
| 60 | 4 | `boolean concernsSave(SaveContext context, int slot)` | Unknown old autosave subjects concern slot zero; an unknown saved-history subject remains conservative. |
| 66 | 4 | `boolean repairedBy(SaveContext context, int slot)` | Unknown saved-history origins cannot be settled by a proof about a known different subject. |
| 72 | 1 | `Notice()` | Gson needs it. |
| 74 | 6 | `Notice(String key, String title, List<String> body, int month)` |  |
| 81 | 4 | `Notice(String key, String title, List<String> body, int month, SaveContext context)` |  |
| 92 | 9 | `Notice copy()` | A copy that shares nothing with this notice (UP1, 2026-10-22): the autosave is written on another thread while markRead(), markResolved() and refresh() go on changing the live ones. |
| 102 | 1 | `public String getKey()` |  |
| 103 | 1 | `public String getTitle()` |  |
| 106 | 4 | `public List<String> getBody()` | Never null, even on a notice from a save written before the field existed. |
| 111 | 1 | `public int getRaised()` |  |
| 112 | 1 | `public int getRead()` |  |
| 113 | 1 | `public int getResolved()` |  |
| 115 | 1 | `public boolean isRead()` |  |
| 116 | 1 | `public boolean isResolved()` |  |
| 119 | 1 | `public boolean isUrgent()` | Unread AND still true: the only state that interrupts the player. |
| 121 | 4 | `void refresh(String title, List<String> body)` |  |
| 126 | 3 | `void markRead(int month)` |  |
| 130 | 3 | `void markResolved(int month)` |  |
| 135 | 3 | `void reopen()` | Standing again, as it was raised (PT1-M2: the wait on ground back within its year, Inbox.takeMonth()). |
| 145 | 3 | `int monthsSinceResolved(int month)` | How old the resolution is, for the two-year cull. |

