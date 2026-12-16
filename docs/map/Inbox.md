# Inbox.java - 1,293 lines · 81 methods · 8 constants · model

`ham/citybuildersim/Inbox.java` - generated 2026-12-16 by CodeMap; line numbers are as of that run.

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

**Uses:** [MoneyText](MoneyText.md) (48), [Notice](Notice.md) (37), [Game](Game.md) (23), [GovernmentView](GovernmentView.md) (9), [ForeignAccounts](ForeignAccounts.md) (8), [Bank](Bank.md) (7), [ConstructionControl](ConstructionControl.md) (6), [Healthcare](Healthcare.md) (6), [TreasuryFund](TreasuryFund.md) (5), [LandmassView](LandmassView.md) (5), [Crime](Crime.md) (5), [CareType](CareType.md) (5), [CausesOfDeath](CausesOfDeath.md) (4), [Currency](Currency.md) (4), [GoldPrice](GoldPrice.md) (4), [Research](Research.md) (4), [ResearchCatalog](ResearchCatalog.md) (4), [Health](Health.md) (4), [AgeBand](AgeBand.md) (4), [Alerts](Alerts.md) (3), [BuildingManager](BuildingManager.md) (2), [LandManager](LandManager.md) (2), [CityNeeds](CityNeeds.md) (2), [Migration](Migration.md) (2), [ResearchView](ResearchView.md) (1), [Landmasses](Landmasses.md) (1), [BuildAdvice](BuildAdvice.md) (1), [GameFiles](GameFiles.md) (1), [Sector](Sector.md) (1), [BusinessDebtManager](BusinessDebtManager.md) (1)... and 2 more

**Used by (17):** [Alerts](Alerts.md), [AlertsBench](AlertsBench.md), [AlertsCheck](AlertsCheck.md), [AlertsScreen](AlertsScreen.md), [DataSave](DataSave.md), [DiscoveryCheck](DiscoveryCheck.md), [FirstHourCheck](FirstHourCheck.md), [FundCheck](FundCheck.md), [Game](Game.md), [InboxCheck](InboxCheck.md), [LandmassCheck](LandmassCheck.md), [LandmassView](LandmassView.md), [Notice](Notice.md), [PlaytestFixCheck](PlaytestFixCheck.md), [PrizeCheck](PrizeCheck.md), [SaveSlotCheck](SaveSlotCheck.md), [UserInterface](UserInterface.md)

## Sections

| line | section |
|---:|---|
| 59 | THE MONTH |
| 515 | · the autosave (UP6) |
| 653 | READING |
| 741 | SAVE AND LOAD |
| 774 | THE ALERTS' STORIES (UX3) |
| 859 | · what the Alerts page's History reads (UX23): counts of the record, so no screen counts them |
| 941 | · what the envelope and its list read (UX3): the letters, which are the notices no alert tells |
| 965 | WHAT EACH ONE SAYS |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 39 | `Inbox.KEEP_MONTHS` | `24` | How long a resolved notice stays readable. |
| 42 | `Inbox.LANDLOCK_REPEAT_MONTHS` | `12` | How long the "nowhere to build" notice stands before the wait is told again in a new one (PT1-M2): a year. |
| 45 | `Inbox.WEALTH_BAND_PREFIX` | `"wealth-band:"` | The standing wealth band's saved key (GV1): the suffix is GovernmentView.Band's name. |
| 48 | `Inbox.GENERAL_SAID` | `.9` | The share of the city that can see a doctor under which the healthcare notice says so; the general care alert opens at the same line (UX3). |
| 213 | `Inbox.REPAIRED_AT_LOAD` | `"repaired-at-load"` | The key of the letter a load writes when it puts right what an older version's save carried (repairedAtLoad()). |
| 629 | `Inbox.BODY_COLUMNS` | `62` | A body line's most characters (0.7.73): the measure the bodies written by hand keep, inside the list's width in its mono face. |
| 787 | `Inbox.AlertStory.OPENED` | `"opened", DISMISSED = "dismissed", BACK_WORSE = "back, worse a step", BACK_YE...` | What a line of a story says. |
| 791 | `Inbox.AlertStory.LINES` | `24` | A story's most lines: an alert dismissed and back for decades keeps its opening and its newest. |

## Fields (state)

| line | field | says |
|---:|---|---|
| 54 | `private List<Notice> notices` | Newest LAST, because that is the order they happened in and appending is the honest way to record a sequence. |
| 57 | `private List<AlertStory> stories` | Every alert's story, oldest first (UX3): told by Alerts, kept KEEP_MONTHS after it settles as a notice is. |
| 793 | `private String kind, title` |  |
| 794 | `private List<Integer> months` |  |
| 795 | `private List<String> said` |  |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 36 | 1258 | **type** `public class Inbox` | Everything the city has had to say for itself, newest first. |

### THE MONTH (lines 59-514)

| line | len | member | says |
|---:|---:|---|---|
| 70 | 141 | `public void takeMonth(Game game)` | Raise what is newly true, refresh what still is, resolve what is not. |
| 231 | 48 | `public void repairedAtLoad(int month, double cancelled, double left, double shares, double worth, double[] transfer, Currency c...` | WHAT THE LOAD PUT RIGHT (REV-FWR1 6; delta 3 6; delta 5 1): a city saved by an older version held warrants on the bank past Bank.WARRANT_MAX_SHARE of its shares, which the load cut back (Bank.repairWarrants()), or a t... |
| 285 | 6 | `static String shareCount(double n)` | A count of shares as a letter prints it (REV-FWR1 delta 5 3): whole, with separators, from a thousand up or when it is whole; under that with two decimals, so a quarter of a share cancelled reads 0.25 and not 0; under... |
| 293 | 6 | `private void takePreferred(Game game, int month)` | The bank's offer of preferred, its letter taken on the offer as it stands: raised, restated, or settled once it no longer waits. |
| 305 | 1 | `void retakePreferred(Game game, int month)` | ...again at an older save's load (REV-FWR1 delta 3 6, delta 4 2): the letter the save carried was written on main's count and price, and may promise warrants the room no longer has, below the cap as well as past it. |
| 314 | 7 | `void rebandWealth(Game game, int month)` | The government's wealth letter struck again on mended wealth (REV-FWR1 9, delta 4 2, delta 5 2): an older save's standing letter was struck on main's undiluted warrants ("idle cash" on a government in debt). |
| 323 | 7 | `private Notice standingWealth()` | The government's standing wealth letter, or null. |
| 341 | 38 | `private void takeWealth(Game game, int month)` | The government's wealth band (GV1), remembered by its standing notice's key. |
| 381 | 10 | `private static List<String> influenzaBody(Game game)` | The influenza's notice (R0b): its dead last month and in the last twelve, and the share of the workforce off sick with it. |
| 393 | 5 | `private static String people(double count)` | "1 person", "41 people": a count of the dead, rounded to a whole one. |
| 405 | 7 | `private void takeGold(Game game, int month)` | The US$'s gold dates (GD3), one condition each, keyed "gold:" and the date's name (gold:LEFT_1933, gold:PAR_1934, gold:WINDOW_1971): a city on Gold has a decision to make in the month the dollar left gold, came back a... |
| 417 | 18 | `private static List<MoneyText> goldBody(Game game, ForeignAccounts.GoldEvent e)` | What a gold date's notice says, wrapped to the list's width: what the US$ did, where the D$ stands (the mint price, the centre it holds the rate around and the rate itself), and the three answers by their words, answe... |
| 443 | 32 | `private void takeResearch(Game game, int month)` | What the city's research found and what reached it from abroad (R3), each a one-off: raised in the month it happened, keyed "found:" or "abroad:" and the discovery's code so that it is raised once, settled the month a... |
| 480 | 4 | `static String prizeSentence(Research.Purse purse)` | Where a find's prize went (R4): "The $12.0M prize: $9.1M to the Research Labs, $2.9M to the schools' grants." A part of nothing is left out ("The $12.0M prize: $12.0M to the schools' grants."). |
| 485 | 6 | `private static String prizeSentence(Research.Purse purse, MoneyText.Writer w)` |  |
| 493 | 3 | `private static String capital(String phrase)` | "the Medical school" as a sentence starts it: "The Medical school". |
| 502 | 12 | `private void takeIslands(Game game, int month)` | The ground the city owns on landmasses no port links (ET5), a standing notice for each, key "island:" and its id: it stays while the landmass is unlinked and the words in it follow what the city owns there, and it is ... |

### the autosave (UP6) (lines 515-652)

| line | len | member | says |
|---:|---:|---|---|
| 518 | 3 | `public void autosavesPaused(int month, boolean paused, String advice)` | The broken-skip warning (UP6b): it stands through hand saves and is settled when that city is loaded again. |
| 527 | 21 | `public void autosaveWritten(int month, GameFiles.Result result)` | An autosave that could not be written whole (UP6, LB3-S), a condition notice keyed "autosave": the save failed, or it landed beside a history that could not be written (the slot then holds the new save and an older hi... |
| 554 | 16 | `private static List<String> overtimeBody(Game game)` | Every city's site on overtime whose next month is its third or later (ConstructionControl, B. |
| 572 | 15 | `private static List<MoneyText> demolishedBody(Game game)` | The demolitions that finished this month: the material sold to the builders, the ground freed. |
| 596 | 5 | `private void take(Game game, int month, String key, boolean nowTrue, String title, List<String> body)` | One condition, this month. |
| 602 | 14 | `private void takeWords(Game game, int month, String key, boolean nowTrue, String title, List<MoneyText> body, boolean wrapped)` |  |
| 618 | 9 | `private static List<MoneyText> paragraphs(List<MoneyText> words)` | Blank lines between paragraphs, kept until their amounts can be rendered and wrapped. |
| 632 | 14 | `static List<String> wrapped(String text, int columns)` | A sentence broken at spaces into lines of at most `columns` characters (a longer word on a line of its own). |
| 648 | 4 | `private void cull(int month)` | Drop what has been settled longer than anybody needs to remember. |

### READING (lines 653-740)

| line | len | member | says |
|---:|---:|---|---|
| 658 | 5 | `public List<Notice> newestFirst()` | Newest first, which is the order the screen wants and nothing else does. |
| 665 | 1 | `public List<Notice> all()` | In the order they happened. |
| 667 | 1 | `public int size()` |  |
| 679 | 6 | `public Notice urgent()` | The one that interrupts: newest unread notice whose condition still holds. |
| 687 | 5 | `public int unread()` | What goes on the envelope. |
| 694 | 3 | `public static String toastKey(Notice n)` | What the window's toasts remember a notice by: its key and the month it was raised (PT1: here, where a harness can hold it). |
| 703 | 7 | `public List<Notice> toToast(java.util.Set<String> toasted)` | The urgent notices not yet toasted, oldest first, each added to `toasted` as it is returned: the window shows these and nothing else, so a notice is toasted once. |
| 716 | 3 | `public void markAllToasted(java.util.Set<String> toasted)` | Every notice now in the inbox counts as toasted (PT1): what a load calls, so a notice raised before the save is not toasted again at once. |
| 721 | 6 | `Notice latest(String key)` | The newest notice for a condition, live or settled, or null if there is not one. |
| 729 | 7 | `public Notice live(String key)` | The live notice for a condition, or null if there is not one. |
| 737 | 3 | `public void markRead(Notice notice, int month)` |  |

### SAVE AND LOAD (lines 741-773)

| line | len | member | says |
|---:|---:|---|---|
| 755 | 3 | `public void restoreFrom(List<Notice> loaded)` | Takes over a loaded inbox wholesale. |
| 759 | 5 | `void restoreFrom(List<Notice> loaded, Currency currency)` |  |
| 765 | 3 | `void redenominate(double scale)` |  |
| 769 | 4 | `public void reset()` |  |

### THE ALERTS' STORIES (UX3) (lines 774-858)

| line | len | member | says |
|---:|---:|---|---|
| 784 | 63 | **type** `public static final class AlertStory` | One alert from its opening to its settling. |
| 798 | 1 | `AlertStory()` _(in Inbox.AlertStory)_ | Gson needs it. |
| 800 | 4 | `AlertStory(String kind, String title)` _(in Inbox.AlertStory)_ |  |
| 806 | 6 | `AlertStory copy()` _(in Inbox.AlertStory)_ | A copy that shares nothing with this one: the autosave is written on another thread (Notice.copy). |
| 813 | 1 | `public String kind()` _(in Inbox.AlertStory)_ |  |
| 814 | 1 | `public String title()` _(in Inbox.AlertStory)_ |  |
| 817 | 1 | `public int size()` _(in Inbox.AlertStory)_ | How many lines it has, each with its month; the first is its opening. |
| 818 | 1 | `public int month(int i)` _(in Inbox.AlertStory)_ |  |
| 819 | 1 | `public String said(int i)` _(in Inbox.AlertStory)_ |  |
| 822 | 1 | `public int lastMonth()` _(in Inbox.AlertStory)_ | The month of its last line. |
| 823 | 1 | `public boolean isSettled()` _(in Inbox.AlertStory)_ |  |
| 826 | 1 | `public int opened()` _(in Inbox.AlertStory)_ | The month it opened: its first line's. |
| 829 | 1 | `public int settled()` _(in Inbox.AlertStory)_ | The month it settled, or -1 while it is open. |
| 831 | 8 | `private void say(int month, String what)` _(in Inbox.AlertStory)_ |  |
| 840 | 6 | `private void unsay(String what)` _(in Inbox.AlertStory)_ |  |
| 849 | 6 | `public List<AlertStory> storiesNewestFirst()` | Every story, the one last added to first: the order the list draws. |
| 857 | 1 | `public List<AlertStory> stories()` | Every story, in the order they opened: what a save keeps. |

### what the Alerts page's History reads (UX23): counts of the record, so no screen counts them (lines 859-940)

| line | len | member | says |
|---:|---:|---|---|
| 862 | 1 | `public int recorded()` | How many alerts the record holds. |
| 865 | 5 | `public int stillOpen()` | How many of them are still open: not settled. |
| 872 | 5 | `public int settledSince(int month)` | How many settled in this month or after it. |
| 879 | 5 | `public int openBefore(int month)` | How many are still open that opened before this month. |
| 886 | 5 | `public int firstOpened()` | The month the first alert in the record opened, or -1 where the record is empty. |
| 893 | 4 | `public AlertStory story(String kind)` | The newest story of a kind, or null. |
| 899 | 10 | `void tellAlert(String kind, String title, int month, String what)` | A line of an alert's story: OPENED begins a new one, any other is added to the kind's newest. |
| 911 | 6 | `void reopenAlert(String kind, String title, int month)` | The same alert back within Alerts.SAME_MONTHS of clearing: its "settled" is taken back, and where it has no story one is opened. |
| 919 | 4 | `void untellAlert(String kind, String what)` | The last line of a kind's story taken back, where it is this one (an undone dismissal). |
| 925 | 4 | `void titleAlert(String kind, String title)` | An open alert's title as it reads now ("No ground to build on", after "Little ground to build on"). |
| 931 | 3 | `void cullStories(int month)` | The stories settled longer ago than a notice is kept, dropped. |
| 936 | 4 | `public void restoreStories(List<AlertStory> loaded)` | Takes over a loaded city's stories: none in a save from before the alert row. |

### what the envelope and its list read (UX3): the letters, which are the notices no alert tells (lines 941-964)

| line | len | member | says |
|---:|---:|---|---|
| 944 | 5 | `public List<Notice> lettersNewestFirst()` | The letters, newest first. |
| 951 | 5 | `public int unreadLetters()` | What goes on the envelope since UX3: the letters unread, settled or not. |
| 958 | 6 | `public Notice urgentLetter()` | The newest unread letter that still stands, or null: what turns the envelope red. |

### WHAT EACH ONE SAYS (lines 965-1293)

| line | len | member | says |
|---:|---:|---|---|
| 974 | 21 | `private static List<String> sheddingBody(Game game)` |  |
| 996 | 35 | `private static List<String> landLockBody(Game game)` |  |
| 1033 | 4 | `private static String sectorLabel(Game game, String key)` | A sector's name from its key, as the land office's Waiting card names it (the key when there is no such sector). |
| 1038 | 24 | `private static List<MoneyText> bankBody(Game game)` |  |
| 1064 | 21 | `private static List<MoneyText> resolvedBody(Game game, TreasuryFund.Resolution r)` | The month the city resolved the bank (0.7.14): the log's sentence, with its figures. |
| 1087 | 33 | `private static List<MoneyText> preferredBody(Game game)` | The bank's offer (0.7.14): the popup's sentence, TARP's terms. |
| 1129 | 38 | `private static List<MoneyText> defaultsBody(Game game)` | FIRMS GOING BUST (0.7.8). |
| 1174 | 34 | `private static List<MoneyText> crimeBody(Game game)` | Crime at one and a half times Canada's rate or worse, or people the police caught with no cell to hold them (2026-09-11). |
| 1221 | 72 | `private static List<String> healthcareBody(Game game)` | The three things healthcare is silently costing the city, when they apply. |

