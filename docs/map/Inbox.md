# Inbox.java - 1,208 lines · 73 methods · 8 constants · model

`ham/citybuildersim/Inbox.java` - generated 2026-12-15 by CodeMap; line numbers are as of that run.

> Everything the city has had to say for itself, newest first.
> 
> WHAT THIS REPLACED
> 
> Four red boxes that appeared in the middle of the main screen and had to be
> dismissed before you could get on with anything. They worked - the shedding
> banner is the reason a 4,000-month playtest stopped freezing at 660 people -
> but they had two faults a banner cannot fix. A dismissed banner was gone: no
> record it had ever appeared, and nothing to go back to when the player
> changed their mind three months later. And a banner only exists on the screen
> it was written for, so a warning raised during a fifty-month skip was
> announced to an empty room.
> 
> A notice does neither. It is raised by the CITY, once a month, whether
> anybody is watching; it stays in the list after it is read; and it stays
> after it is resolved, greyed, for two years, so "what went wrong in the
> forties" has an answer.
> 
> WHY THE TEXT IS BUILT HERE AND NOT ON THE SCREEN
> 
> Because the screen is not always there. These sentences used to be built
> inside UserInterface, which meant they could only be built while somebody was
> looking at the main menu - so a condition that arose and passed inside a skip
> produced no words at all. Built here, they are written the month the
> condition is true, and the screen's only job is to draw them.

**Uses:** [Notice](Notice.md) (35), [Game](Game.md) (20), [GovernmentView](GovernmentView.md) (11), [ForeignAccounts](ForeignAccounts.md) (8), [Bank](Bank.md) (7), [Healthcare](Healthcare.md) (6), [LandmassView](LandmassView.md) (5), [ConstructionControl](ConstructionControl.md) (5), [Crime](Crime.md) (5), [CareType](CareType.md) (5), [CausesOfDeath](CausesOfDeath.md) (4), [GoldPrice](GoldPrice.md) (4), [ResearchCatalog](ResearchCatalog.md) (4), [Health](Health.md) (4), [AgeBand](AgeBand.md) (4), [Research](Research.md) (3), [Alerts](Alerts.md) (3), [TreasuryFund](TreasuryFund.md) (2), [BuildingManager](BuildingManager.md) (2), [LandManager](LandManager.md) (2), [CityNeeds](CityNeeds.md) (2), [Migration](Migration.md) (2), [Currency](Currency.md) (1), [ResearchView](ResearchView.md) (1), [Landmasses](Landmasses.md) (1), [BuildAdvice](BuildAdvice.md) (1), [GameFiles](GameFiles.md) (1), [Sector](Sector.md) (1), [BusinessDebtManager](BusinessDebtManager.md) (1), [Formats](Formats.md) (1)... and 2 more

**Used by (16):** [Alerts](Alerts.md), [AlertsBench](AlertsBench.md), [AlertsCheck](AlertsCheck.md), [AlertsScreen](AlertsScreen.md), [DataSave](DataSave.md), [DiscoveryCheck](DiscoveryCheck.md), [FirstHourCheck](FirstHourCheck.md), [FundCheck](FundCheck.md), [Game](Game.md), [InboxCheck](InboxCheck.md), [LandmassCheck](LandmassCheck.md), [LandmassView](LandmassView.md), [PlaytestFixCheck](PlaytestFixCheck.md), [PrizeCheck](PrizeCheck.md), [SaveSlotCheck](SaveSlotCheck.md), [UserInterface](UserInterface.md)

## Sections

| line | section |
|---:|---|
| 59 | THE MONTH |
| 460 | · the autosave (UP6) |
| 579 | READING |
| 667 | SAVE AND LOAD |
| 691 | THE ALERTS' STORIES (UX3) |
| 776 | · what the Alerts page's History reads (UX23): counts of the record, so no screen counts them |
| 858 | · what the envelope and its list read (UX3): the letters, which are the notices no alert tells |
| 882 | WHAT EACH ONE SAYS |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 39 | `Inbox.KEEP_MONTHS` | `24` | How long a resolved notice stays readable. |
| 42 | `Inbox.LANDLOCK_REPEAT_MONTHS` | `12` | How long the "nowhere to build" notice stands before the wait is told again in a new one (PT1-M2): a year. |
| 45 | `Inbox.WEALTH_BAND_PREFIX` | `"wealth-band:"` | The standing wealth band's saved key (GV1): the suffix is GovernmentView.Band's name. |
| 48 | `Inbox.GENERAL_SAID` | `.9` | The share of the city that can see a doctor under which the healthcare notice says so; the general care alert opens at the same line (UX3). |
| 228 | `Inbox.WARRANTS_CANCELLED` | `"warrants-cancelled"` | The key of the letter a load writes when it cancels the city's warrants on the bank (warrantsCancelled()). |
| 555 | `Inbox.BODY_COLUMNS` | `62` | A body line's most characters (0.7.73): the measure the bodies written by hand keep, inside the list's width in its mono face. |
| 704 | `Inbox.AlertStory.OPENED` | `"opened", DISMISSED = "dismissed", BACK_WORSE = "back, worse a step", BACK_YE...` | What a line of a story says. |
| 708 | `Inbox.AlertStory.LINES` | `24` | A story's most lines: an alert dismissed and back for decades keeps its opening and its newest. |

## Fields (state)

| line | field | says |
|---:|---|---|
| 54 | `private List<Notice> notices` | Newest LAST, because that is the order they happened in and appending is the honest way to record a sequence. |
| 57 | `private List<AlertStory> stories` | Every alert's story, oldest first (UX3): told by Alerts, kept KEEP_MONTHS after it settles as a notice is. |
| 710 | `private String kind, title` |  |
| 711 | `private List<Integer> months` |  |
| 712 | `private List<String> said` |  |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 36 | 1173 | **type** `public class Inbox` | Everything the city has had to say for itself, newest first. |

### THE MONTH (lines 59-459)

| line | len | member | says |
|---:|---:|---|---|
| 70 | 156 | `public void takeMonth(Game game)` | Raise what is newly true, refresh what still is, resolve what is not. |
| 239 | 15 | `public void warrantsCancelled(int month, double cancelled, double left, double shares, double worth)` | THE LOAD CANCELLED WARRANTS (REV-FWR1 6): a city saved by an older version held warrants on the bank past Bank.WARRANT_MAX_SHARE of its shares, which the load cut back (Bank.repairWarrants()). |
| 261 | 20 | `void rebandWealth(Game game, int month)` | The government's wealth letter struck again on mended wealth (REV-FWR1 9): a load that cancelled warrants leaves the standing letter's band the one the old count made ("idle cash" on a government in debt). |
| 292 | 38 | `private void takeWealth(Game game, int month)` | The government's wealth band (GV1), remembered by its standing notice's key. |
| 332 | 10 | `private static List<String> influenzaBody(Game game)` | The influenza's notice (R0b): its dead last month and in the last twelve, and the share of the workforce off sick with it. |
| 344 | 5 | `private static String people(double count)` | "1 person", "41 people": a count of the dead, rounded to a whole one. |
| 356 | 7 | `private void takeGold(Game game, int month)` | The US$'s gold dates (GD3), one condition each, keyed "gold:" and the date's name (gold:LEFT_1933, gold:PAR_1934, gold:WINDOW_1971): a city on Gold has a decision to make in the month the dollar left gold, came back a... |
| 368 | 18 | `private static List<String> goldBody(Game game, ForeignAccounts.GoldEvent e)` | What a gold date's notice says, wrapped to the list's width: what the US$ did, where the D$ stands (the mint price, the centre it holds the rate around and the rate itself), and the three answers by their words, answe... |
| 394 | 31 | `private void takeResearch(Game game, int month)` | What the city's research found and what reached it from abroad (R3), each a one-off: raised in the month it happened, keyed "found:" or "abroad:" and the discovery's code so that it is raised once, settled the month a... |
| 430 | 6 | `static String prizeSentence(Research.Purse purse)` | Where a find's prize went (R4): "The $12.0M prize: $9.1M to the Research Labs, $2.9M to the schools' grants." A part of nothing is left out ("The $12.0M prize: $12.0M to the schools' grants."). |
| 438 | 3 | `private static String capital(String phrase)` | "the Medical school" as a sentence starts it: "The Medical school". |
| 447 | 12 | `private void takeIslands(Game game, int month)` | The ground the city owns on landmasses no port links (ET5), a standing notice for each, key "island:" and its id: it stays while the landmass is unlinked and the words in it follow what the city owns there, and it is ... |

### the autosave (UP6) (lines 460-578)

| line | len | member | says |
|---:|---:|---|---|
| 463 | 3 | `public void autosavesPaused(int month, boolean paused, String advice)` | The broken-skip warning (UP6b): it stands through hand saves and is settled when that city is loaded again. |
| 472 | 21 | `public void autosaveWritten(int month, GameFiles.Result result)` | An autosave that could not be written whole (UP6, LB3-S), a condition notice keyed "autosave": the save failed, or it landed beside a history that could not be written (the slot then holds the new save and an older hi... |
| 499 | 16 | `private static List<String> overtimeBody(Game game)` | Every city's site on overtime whose next month is its third or later (ConstructionControl, B. |
| 517 | 12 | `private static List<String> demolishedBody(Game game)` | The demolitions that finished this month: the material sold to the builders, the ground freed. |
| 538 | 15 | `private void take(Game game, int month, String key, boolean nowTrue, String title, List<String> body)` | One condition, this month. |
| 558 | 14 | `static List<String> wrapped(String text, int columns)` | A sentence broken at spaces into lines of at most `columns` characters (a longer word on a line of its own). |
| 574 | 4 | `private void cull(int month)` | Drop what has been settled longer than anybody needs to remember. |

### READING (lines 579-666)

| line | len | member | says |
|---:|---:|---|---|
| 584 | 5 | `public List<Notice> newestFirst()` | Newest first, which is the order the screen wants and nothing else does. |
| 591 | 1 | `public List<Notice> all()` | In the order they happened. |
| 593 | 1 | `public int size()` |  |
| 605 | 6 | `public Notice urgent()` | The one that interrupts: newest unread notice whose condition still holds. |
| 613 | 5 | `public int unread()` | What goes on the envelope. |
| 620 | 3 | `public static String toastKey(Notice n)` | What the window's toasts remember a notice by: its key and the month it was raised (PT1: here, where a harness can hold it). |
| 629 | 7 | `public List<Notice> toToast(java.util.Set<String> toasted)` | The urgent notices not yet toasted, oldest first, each added to `toasted` as it is returned: the window shows these and nothing else, so a notice is toasted once. |
| 642 | 3 | `public void markAllToasted(java.util.Set<String> toasted)` | Every notice now in the inbox counts as toasted (PT1): what a load calls, so a notice raised before the save is not toasted again at once. |
| 647 | 6 | `Notice latest(String key)` | The newest notice for a condition, live or settled, or null if there is not one. |
| 655 | 7 | `public Notice live(String key)` | The live notice for a condition, or null if there is not one. |
| 663 | 3 | `public void markRead(Notice notice, int month)` |  |

### SAVE AND LOAD (lines 667-690)

| line | len | member | says |
|---:|---:|---|---|
| 681 | 4 | `public void restoreFrom(List<Notice> loaded)` | Takes over a loaded inbox wholesale. |
| 686 | 4 | `public void reset()` |  |

### THE ALERTS' STORIES (UX3) (lines 691-775)

| line | len | member | says |
|---:|---:|---|---|
| 701 | 63 | **type** `public static final class AlertStory` | One alert from its opening to its settling. |
| 715 | 1 | `AlertStory()` _(in Inbox.AlertStory)_ | Gson needs it. |
| 717 | 4 | `AlertStory(String kind, String title)` _(in Inbox.AlertStory)_ |  |
| 723 | 6 | `AlertStory copy()` _(in Inbox.AlertStory)_ | A copy that shares nothing with this one: the autosave is written on another thread (Notice.copy). |
| 730 | 1 | `public String kind()` _(in Inbox.AlertStory)_ |  |
| 731 | 1 | `public String title()` _(in Inbox.AlertStory)_ |  |
| 734 | 1 | `public int size()` _(in Inbox.AlertStory)_ | How many lines it has, each with its month; the first is its opening. |
| 735 | 1 | `public int month(int i)` _(in Inbox.AlertStory)_ |  |
| 736 | 1 | `public String said(int i)` _(in Inbox.AlertStory)_ |  |
| 739 | 1 | `public int lastMonth()` _(in Inbox.AlertStory)_ | The month of its last line. |
| 740 | 1 | `public boolean isSettled()` _(in Inbox.AlertStory)_ |  |
| 743 | 1 | `public int opened()` _(in Inbox.AlertStory)_ | The month it opened: its first line's. |
| 746 | 1 | `public int settled()` _(in Inbox.AlertStory)_ | The month it settled, or -1 while it is open. |
| 748 | 8 | `private void say(int month, String what)` _(in Inbox.AlertStory)_ |  |
| 757 | 6 | `private void unsay(String what)` _(in Inbox.AlertStory)_ |  |
| 766 | 6 | `public List<AlertStory> storiesNewestFirst()` | Every story, the one last added to first: the order the list draws. |
| 774 | 1 | `public List<AlertStory> stories()` | Every story, in the order they opened: what a save keeps. |

### what the Alerts page's History reads (UX23): counts of the record, so no screen counts them (lines 776-857)

| line | len | member | says |
|---:|---:|---|---|
| 779 | 1 | `public int recorded()` | How many alerts the record holds. |
| 782 | 5 | `public int stillOpen()` | How many of them are still open: not settled. |
| 789 | 5 | `public int settledSince(int month)` | How many settled in this month or after it. |
| 796 | 5 | `public int openBefore(int month)` | How many are still open that opened before this month. |
| 803 | 5 | `public int firstOpened()` | The month the first alert in the record opened, or -1 where the record is empty. |
| 810 | 4 | `public AlertStory story(String kind)` | The newest story of a kind, or null. |
| 816 | 10 | `void tellAlert(String kind, String title, int month, String what)` | A line of an alert's story: OPENED begins a new one, any other is added to the kind's newest. |
| 828 | 6 | `void reopenAlert(String kind, String title, int month)` | The same alert back within Alerts.SAME_MONTHS of clearing: its "settled" is taken back, and where it has no story one is opened. |
| 836 | 4 | `void untellAlert(String kind, String what)` | The last line of a kind's story taken back, where it is this one (an undone dismissal). |
| 842 | 4 | `void titleAlert(String kind, String title)` | An open alert's title as it reads now ("No ground to build on", after "Little ground to build on"). |
| 848 | 3 | `void cullStories(int month)` | The stories settled longer ago than a notice is kept, dropped. |
| 853 | 4 | `public void restoreStories(List<AlertStory> loaded)` | Takes over a loaded city's stories: none in a save from before the alert row. |

### what the envelope and its list read (UX3): the letters, which are the notices no alert tells (lines 858-881)

| line | len | member | says |
|---:|---:|---|---|
| 861 | 5 | `public List<Notice> lettersNewestFirst()` | The letters, newest first. |
| 868 | 5 | `public int unreadLetters()` | What goes on the envelope since UX3: the letters unread, settled or not. |
| 875 | 6 | `public Notice urgentLetter()` | The newest unread letter that still stands, or null: what turns the envelope red. |

### WHAT EACH ONE SAYS (lines 882-1208)

| line | len | member | says |
|---:|---:|---|---|
| 891 | 21 | `private static List<String> sheddingBody(Game game)` |  |
| 913 | 35 | `private static List<String> landLockBody(Game game)` |  |
| 950 | 4 | `private static String sectorLabel(Game game, String key)` | A sector's name from its key, as the land office's Waiting card names it (the key when there is no such sector). |
| 955 | 24 | `private static List<String> bankBody(Game game)` |  |
| 981 | 20 | `private static List<String> resolvedBody(Game game, TreasuryFund.Resolution r)` | The month the city resolved the bank (0.7.14): the log's sentence, with its figures. |
| 1003 | 31 | `private static List<String> preferredBody(Game game)` | The bank's offer (0.7.14): the popup's sentence, TARP's terms. |
| 1043 | 37 | `private static List<String> defaultsBody(Game game)` | FIRMS GOING BUST (0.7.8). |
| 1082 | 1 | `private static String money(double thousands)` | Thousands - the unit the model counts in - as every page writes a sum (Formats.sum()): "$1.3M", "$450k". |
| 1090 | 33 | `private static List<String> crimeBody(Game game)` | Crime at one and a half times Canada's rate or worse, or people the police caught with no cell to hold them (2026-09-11). |
| 1136 | 72 | `private static List<String> healthcareBody(Game game)` | The three things healthcare is silently costing the city, when they apply. |

