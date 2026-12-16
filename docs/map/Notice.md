# Notice.java - 146 lines · 21 methods · 0 constants · model

`ham/citybuildersim/Notice.java` - generated 2026-12-16 by CodeMap; line numbers are as of that run.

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

**Uses:** [MoneyText](MoneyText.md) (7), [Currency](Currency.md) (6), [Inbox](Inbox.md) (2)

**Used by (33):** [Alerts](Alerts.md), [AlertsCheck](AlertsCheck.md), [AlertsScreen](AlertsScreen.md), [AuctionCheck](AuctionCheck.md), [AutoBuildCheck](AutoBuildCheck.md), [BankCheck](BankCheck.md), [CausesOfDeathCheck](CausesOfDeathCheck.md), [ConstructionControlCheck](ConstructionControlCheck.md), [DataSave](DataSave.md), [DenominationCheck](DenominationCheck.md), [DiscoveryCheck](DiscoveryCheck.md), [DrawnEdgeCheck](DrawnEdgeCheck.md), [EdgeBench](EdgeBench.md), [FB13Check](FB13Check.md), [FirstHourBench](FirstHourBench.md), [FirstHourCheck](FirstHourCheck.md), [FrameBench](FrameBench.md), [FundCheck](FundCheck.md), [GoldStandardCheck](GoldStandardCheck.md), [Inbox](Inbox.md), [InboxCheck](InboxCheck.md), [KeptCheck](KeptCheck.md), [LandmassCheck](LandmassCheck.md), [LaunchNoteBench](LaunchNoteBench.md), [LaunchNoteCheck](LaunchNoteCheck.md), [LongPlaytest](LongPlaytest.md), [MoneyPagesCheck](MoneyPagesCheck.md), [PlaytestFixCheck](PlaytestFixCheck.md), [PrizeCheck](PrizeCheck.md), [SaveSlotCheck](SaveSlotCheck.md), [SoundCheck](SoundCheck.md), [UserInterface](UserInterface.md), [WaterStaffCheck](WaterStaffCheck.md)

## Fields (state)

| line | field | says |
|---:|---|---|
| 38 | `private String key` | Which condition this is. |
| 40 | `private String title` |  |
| 41 | `private List<MoneyText> body` |  |
| 42 | `private boolean wrapped` |  |
| 43 | `private transient Currency currency` |  |
| 45 | `private int raised` |  |
| 46 | `private int read` |  |
| 47 | `private int resolved` |  |

## Methods, in file order

| line | len | member | says |
|---:|---:|---|---|
| 33 | 114 | **type** `public class Notice implements Cloneable` | One thing the city needs told about, and whether anybody has looked at it. |
| 50 | 1 | `Notice()` | Gson needs it. |
| 52 | 3 | `Notice(String key, String title, List<String> body, int month)` |  |
| 56 | 5 | `Notice(String key, String title, List<MoneyText> body, int month, boolean wrapped, Currency currency)` |  |
| 68 | 9 | `Notice copy()` | A copy that shares nothing with this notice (UP1, 2026-10-22): the autosave is written on another thread while markRead(), markResolved() and refresh() go on changing the live ones. |
| 78 | 1 | `public String getKey()` |  |
| 79 | 1 | `public String getTitle()` |  |
| 82 | 11 | `public List<String> getBody()` | Never null, even on a notice from a save written before the field existed. |
| 94 | 1 | `public int getRaised()` |  |
| 95 | 1 | `public int getRead()` |  |
| 96 | 1 | `public int getResolved()` |  |
| 98 | 1 | `public boolean isRead()` |  |
| 99 | 1 | `public boolean isResolved()` |  |
| 102 | 1 | `public boolean isUrgent()` | Unread AND still true: the only state that interrupts the player. |
| 104 | 3 | `void refresh(String title, List<String> body)` |  |
| 108 | 6 | `void refreshWords(String title, List<MoneyText> body, boolean wrapped, Currency currency)` |  |
| 115 | 4 | `void useCurrency(Currency currency)` |  |
| 120 | 3 | `void redenominate(double scale)` |  |
| 124 | 3 | `void markRead(int month)` |  |
| 128 | 3 | `void markResolved(int month)` |  |
| 133 | 3 | `void reopen()` | Standing again, as it was raised (PT1-M2: the wait on ground back within its year, Inbox.takeMonth()). |
| 143 | 3 | `int monthsSinceResolved(int month)` | How old the resolution is, for the two-year cull. |

