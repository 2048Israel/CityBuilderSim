# MoneyPagesCheck.java - 765 lines · 36 methods · 8 constants · harnesses

`ham/citybuildersim/MoneyPagesCheck.java` - generated 2026-12-01 by CodeMap; line numbers are as of that run.

> The Bank, the central bank and Trade hold in the panel: every page fits, every dial says the value the model holds and no other,
> and what is in danger is coloured by the model's own lines (ui/BankPanel, ui/CentralDials, ui/Danger, ui/TradePanel).
> 
> WHY (UX12, 2026-12-01). Study UX1's audit 4 (docs/studies/ux1): sixteen Bank pages with one alert on each, nine central bank tabs
> holding about two pages, its dials on three pages drawn three ways, an equity of minus 214% in grey and a profit in green beside a
> return of minus 405%. The pages were 1,480 px wide and the panel is 560. A page fails there by being cut and a control by saying
> what the model does not hold; neither throws.
> 
> WHAT THIS HAS TO PROVE, on the playtest's young town in the real window (ui.MoneyBench):
> 
>   1. NOTHING YET IS ONE LINE. In a city a month old the central bank's Holdings is one line with a door to the dial and no table, its
>      income of nothing one line, and neither Holdings nor History is a chip until it has something; a door to it still lands on it.
> 
>   2. IT FITS, in the panel and wide, at 1920 x 1080 and at the laptop's 1536 x 864, after a month, in a city of millions, with its banks in
>      danger, on a peg and in a band: every page of the two tabs opens in the panel, nothing stands past its side, no words are cut
>      short and none lie over others.
> 
>   3. THE DIALS, each one control. Its ends and its step are the model's, its thumb and its reading the value the model holds, on the
>      step or off it; one step moves the model one step (a staged dial its staged value alone, until Apply), a drag says what it will
>      set and sets it, and a step past an end is not offered. A choice lights the one in force and no other. What the rule or the law
>      refuses has no control or a shut one: a tied rate has no slider, gold with no price is shut, the auction share while the law
>      forbids buying. "Leave it as it is" and Apply drop the card's own staging and nothing else's.
> 
>   4. THE DOORS. The policy rate's door, the figures' and every dial's land with the dial's card in view; a page named as it was before
>      (the nine tabs) lands on a page there is; the alerts' links land on the bank's pages.
> 
>   5. DANGER, from both sides of each of the model's lines (Danger), and on the pages: the central bank's equity, its loss, inflation
>      off its target, trust, the advances at their ceiling, the two ratios, the bank's profit and the money from abroad.
> 
>   6. ONE ALERT, ONCE: with the bank under its minimum no page of the central bank or of Trade says it in a card, and the page that
>      measures it says it beside its gauge; with it failed, its rescue is a card on the choice, the Overview and Capital & owners, and
>      one line with a door to it on the bank's other pages.
> 
>   7. KEPT: a redraw of the same month makes no node of a page in the panel, a month keeps nine in ten, and the page is equal to one
>      built new.
> 
> {@code -Dmoney.only=3,5} runs the named sections alone.

**Uses:** [MoneyBench](MoneyBench.md) (137), [Danger](Danger.md) (29), [ForeignAccounts](ForeignAccounts.md) (24), [DebtManager](DebtManager.md) (17), [HoldingsRules](HoldingsRules.md) (16), [KeptBench](KeptBench.md) (10), [CentralBank](CentralBank.md) (9), [Bank](Bank.md) (8), [FollowBench](FollowBench.md) (7), [KeptCheck](KeptCheck.md) (6), [Expectations](Expectations.md) (5), [BankRules](BankRules.md) (4), [PriceIndex](PriceIndex.md) (4), [LongPlaytest](LongPlaytest.md) (3), [GameFiles](GameFiles.md) (2), [GamePrefs](GamePrefs.md) (2), [CapitalFlows](CapitalFlows.md) (2), [CityNeeds](CityNeeds.md) (2), [Game](Game.md) (1), [FrameBench](FrameBench.md) (1), [BuildingManager](BuildingManager.md) (1), [BuildingsStacks](BuildingsStacks.md) (1)

## Sections

| line | section |
|---:|---|
| 153 | 1. nothing yet |
| 197 | 2. it fits |
| 268 | 3. the dials |
| 474 | 4. the doors |
| 514 | 5. danger |
| 665 | 6. one alert, once |
| 707 | 7. kept |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 67 | `MoneyPagesCheck.WINDOWS` | `{ { 1920, 1080 }, { 1536, 864 } }` | The study's window and the laptop's (1920 x 1080 at Windows' 125%), in the toolkit's pixels. |
| 70 | `MoneyPagesCheck.MONTHS` | `14, MOST = 60` | How many months the played town has had at the least, and at the most while a year of prices is still to come (PriceIndex.hasRate()). |
| 73 | `MoneyPagesCheck.SAME` | `1e-9` | Two of the model's figures are the same to this: a double's own rounding. |
| 76 | `MoneyPagesCheck.SHOWN` | `4` | How many of a page's faults a failing line prints. |
| 245 | `MoneyPagesCheck.TIMES` | `10_000` | How many of each of its buildings the city of millions has. |
| 649 | `MoneyPagesCheck.TREASURY` | `1, CURRENCY = 4, MONTHS_SEEN = 4, YEAR = 5` | Slots of CentralBank.toSaveArray() and PriceIndex.toSaveArray(), asserted by the fixtures they cause. |
| 702 | `MoneyPagesCheck.WHOLE` | `List.of("bank", "bank/Overview", "bank/Capital & owners")` | The pages that draw the bank's action cards whole, a word of the rescue's card alone, and the failure's title. |
| 703 | `MoneyPagesCheck.RESCUE` | `"OF IT, THE CAPITAL TO REOPEN", FAILED = "The bank has failed"` |  |

## Fields (state)

| line | field | says |
|---:|---|---|
| 56 | `static int fails` |  |
| 57 | `static PrintStream out` |  |
| 78 | `static Game g` |  |
| 79 | `static MoneyBench b` |  |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 54 | 712 | **type** `public class MoneyPagesCheck` | The Bank, the central bank and Trade hold in the panel: every page fits, every dial says the value the model holds and no other, and what is in danger is coloured by the model's own lines (ui/BankPanel, ui/CentralDial... |
| 59 | 1 | `static void check(String label, boolean ok)` |  |
| 61 | 4 | `static void check(String label, boolean ok, String detail)` |  |
| 81 | 15 | `public static void main(String[] args) throws Exception` |  |
| 97 | 4 | `static boolean runs(int section)` |  |
| 102 | 13 | `static void run() throws Exception` |  |
| 117 | 17 | `static void found(int months) throws Exception` | The playtest's young town, this many months on, in a window of its own. |
| 135 | 1 | **type** `interface Work` |  |
| 135 | 1 | `void run() throws Exception` _(in MoneyPagesCheck.Work)_ |  |
| 138 | 9 | `static void quietly(Work work) throws Exception` | What the model prints while a month is played is kept out of the check's. |
| 148 | 1 | `static void month() throws Exception` |  |
| 151 | 1 | `static void change(Runnable r) throws Exception` | The model changed by its own hand, and the page drawn. |

### 1. nothing yet (lines 153-196)

| line | len | member | says |
|---:|---:|---|---|
| 155 | 27 | `static void nothingYet() throws Exception` |  |
| 184 | 6 | `static Runnable put(CentralBank cb, double[] to) throws Exception` | The central bank put as an array says; what it returns puts it back (its two dials are kept outside the array). |
| 191 | 5 | `static void restore(CentralBank cb, double[] to, double share, double months)` |  |

### 2. it fits (lines 197-267)

| line | len | member | says |
|---:|---:|---|---|
| 199 | 44 | `static void fits() throws Exception` |  |
| 248 | 14 | `static void everyPage(String city, boolean played, Runnable put) throws Exception` | The city put as it is told (with a month played on it, or as it stands), and every page of it in the panel and wide at the laptop's window. |
| 263 | 4 | `static void whole(String page) throws Exception` |  |

### 3. the dials (lines 268-473)

| line | len | member | says |
|---:|---:|---|---|
| 271 | 1 | **type** `interface Held` | A dial of the model's: what it holds, and the words for a value of it. |
| 271 | 1 | `double now()` _(in MoneyPagesCheck.Held)_ |  |
| 272 | 1 | **type** `interface Says` |  |
| 272 | 1 | `String of(double v)` _(in MoneyPagesCheck.Says)_ |  |
| 274 | 135 | `static void dials() throws Exception` |  |
| 410 | 4 | `static boolean pressed(ForeignAccounts.Regime r) throws Exception` |  |
| 416 | 6 | `static void regimes(String what, ForeignAccounts.Regime lit) throws Exception` | One way of the five is lit: the one named. |
| 423 | 1 | `static boolean onStep(double v, double step)` |  |
| 426 | 10 | `static void stands(String what, String card, String under, double min, double max, double step, Held held, Says says) throws Ex...` | A dial stands as the model has it: its ends, its step, its thumb and its reading. |
| 438 | 8 | `static void ends(String what, String card, String under, double min, double max, java.util.function.DoubleConsumer set) throws ...` | At an end of the model's the step past it is not offered, and the other is. |
| 448 | 25 | `static void atOnce(String what, String card, String under, double min, double max, double step, Held held, java.util.function.D...` | A dial set at once: as the model has it, one step at a time, dragged, off its step, and at its ends. |

### 4. the doors (lines 474-513)

| line | len | member | says |
|---:|---:|---|---|
| 477 | 5 | `static boolean lands(String dial) throws Exception` | A door that names a dial's card lands with the card in view. |
| 483 | 30 | `static void doors() throws Exception` |  |

### 5. danger (lines 514-664)

| line | len | member | says |
|---:|---:|---|---|
| 517 | 3 | `static void line(String what, String under, String wantUnder, String over, String wantOver)` | A line of the model's from both sides: the colour each side has. |
| 521 | 3 | `static String name(String tone)` |  |
| 526 | 9 | `static void shown(String what, String page, String label, String tone) throws Exception` | A figure of the page's top row is in its tone. |
| 536 | 111 | `static void danger() throws Exception` |  |
| 652 | 9 | `static void yearOf(PriceIndex px, double[] saved, double rise)` | A price index whose year's rise is this. |
| 663 | 1 | `static double equityAt(Bank bank, double cash)` | The bank's equity at a cash, by the model: its equity now less what its cash is over it. |

### 6. one alert, once (lines 665-706)

| line | len | member | says |
|---:|---:|---|---|
| 667 | 33 | `static void onceOnly() throws Exception` |  |
| 705 | 1 | `static int count(List<String> words, String said)` |  |

### 7. kept (lines 707-765)

| line | len | member | says |
|---:|---:|---|---|
| 709 | 56 | `static void kept() throws Exception` |  |

