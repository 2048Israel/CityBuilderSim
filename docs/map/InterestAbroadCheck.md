# InterestAbroadCheck.java - 1,344 lines · 42 methods · 16 constants · harnesses

`ham/citybuildersim/InterestAbroadCheck.java` - generated 2026-12-14 by CodeMap; line numbers are as of that run.

> The central banks of the eight moneys the vault holds and the price of money the city reads (batch XR4, interest abroad; spec-exchange-rates 3.8,
> Jerus's calls 9 and 11): PolicyRates' monthly rate of each bank - the real table January 1900 to December 2025 on Historical (EP1b-A; before a
> bank's own first line its gap anchor's rate or its first line held), the rule after it and from the second month on Random - held to the table
> where the table is the truth, to the rule's own constants where it rules, and to the city where the
> US's rate stands for the world's price of money (DebtManager.worldRate()).
> 
> WHY. The world's price of money was a constant 2% against a world whose inflation is a path, so the world's real rate swung with the path and the
> city's real gap with it. A table can be mistranscribed, a rule can step off its grid or through zero, a rate can be handed to the city late or
> not at all, a save can lose the state that the next month's step reads: each is checked here against the constants the class publishes, never a
> formula copied from it.
> 
> THE DATA. Section 1 needs no world file. The rest need the full world-1.bin (-Dcbs.world=<path>, WorldData.locate()), for its 196 nations and their
> price levels; a line says when it is not named, and those sections did not run.
> 
> What this has to prove:
>   1. THE TABLE FROM 1900 (EP1b-A): each of the eight has a rate in every one of the 1,512 months, January 1900 to December 2025; spot values agree
>      with the banks' own history, 1900 to 2025; each bank's own first line is the month its records begin (the Fed's predecessor rates from the
>      first month, the Bank of Canada's from March 1935, the pound's, the yen's and the franc's from 1946, the mark's from July 1948, the cash rate
>      from April 1976, the yuan's from January 1950); before it a gap bank's rate is its anchor's in every month (CAD and CNY the US$'s, AUD the pound's) and
>      every other bank's is its first line held, and each gap bank hands over in one step, its own first line less its anchor's the month before;
>      historical() is NaN outside the table and for a code that is not one of the eight; a table that is not whole is refused naming its line.
>   2. HISTORICAL REPLAYS THE TABLE, THEN THE RULE: a PolicyRates over a Historical WorldMoneys equals the table in every month from February 1900 to
>      December 2025, rate and shadow, and reads nothing and is not ruling there (on main the rule ran 1900-1999 on the US CPI the stand-in gave every
>      nation, the eight rates followed the Fed's, and January 2000 snapped each bank to the table: every move is now the table's own); it runs the
>      rule from January 2026; in every ruled month (the 888 to December 2099) the target is targetFor() of the inflation read, the shadow closes its
>      gap by the half-life, every change of every money is a whole multiple of STEP, no rate falls below LOWER_BOUND, no rate is further than STEP
>      from its shadow, and no rate moves past it.
>   3. RANDOM RUNS THE RULE FROM THE SECOND MONTH: month 0 is the table's first month, 1900's; ruling from month 1; two builds on one seed give identical
>      rates; the US's mean real rate is within a point of its neutral real rate; the target is the one targetFor() gives for the inflation read, the
>      real target rises TAYLOR_WEIGHT for each point of inflation over the bank's target, never goes under LOWER_BOUND, and the shadow closes its gap
>      to the target by the half-life.
>   4. THE CITY READS THE US'S RATE: a city with the world file has worldRate() equal to the US's policy rate every month; the real rate gap reads
>      it, and the tied rate, the currency rate, the foreign rate and the peg spread's bounds with it; the equity's required return stays on the constant.
>   5. NO WORLD, THE CONSTANT: a bare DebtManager, a city on the literals and a city quieted for the D$ all read WORLD_BASE_RATE.
>   6. THE SAVE: toSaveArray/restore continues bit for bit on both paths, a save that is not this one's is refused and changes nothing, nothing in the
>      save is a number that is none, and a city saved and loaded has the same eight rates, the same price of money and the same history.
>   7. THE VAULT EARNS EACH MONEY'S RATE TO THE CENT (no world file needed): a ForeignAccounts with balances in three moneys earns balance x rate / 12
>      in each one's own units on a positive, a zero and a negative rate, and keeps it; the month's US$ is their sum at the month's cross rates and
>      the cross move is the same before and after; a negative rate never takes a balance below zero; a money with no rate this month, or a bank
>      whose rate is no number, earns nothing; a month it is not called reads 0 (the lifetime kept); the month's, the lifetime, the driver and the
>      yield ride the array at slots 142-146 and an older array reads nothing earned.
>   8. A RISK-OFF UNWINDS THE HOT MONEY AND THE CARRY BY THEIR STOCKS (no world file needed): settled to a stock, a month of a risk-off at size 1
>      sends home RISK_OFF_HOT_UNWIND of the stock the ordinary month left, inside the month's departures; twice the stock unwinds twice as much,
>      half the level half; a level past 1 / the dial takes the whole stock and no more; level 0 (or no number, or below zero) is the untouched twin
>      to the bit; the carry the same with RISK_OFF_CARRY_UNWIND, inside the month's repaid and the change returned; the months are counted once
>      though both books are in one; the save, reset and a reform carry the lot.
>   9. IN A CITY: the vault's interest each month is the sum over the eight of the balance before x that bank's rate / 12 at the month's cross
>      rates, to the cent; a forced risk-off in a city that holds hot money sends some home the month it starts, the audit sees it cross the edge
>      and closes, the log says so; a city quieted for the D$ earns nothing and unwinds nothing though its own moneys are in a risk-off; a save
>      carries the lot and the loaded city does not earn the saved month twice. The 24 months are played; the hot money the risk-off unwinds is
>      set on the city at the month it is forced (HOT_STOCK_SHARE of the target its dial draws, the bank funded as Game funds it) and the world
>      calmed through its own save array, so the unwinding reads the fixture and not what the path left.
> 
> Every fixture causes its condition: a Historical moneys for the table's replay, a Random one for the rule from month 1, a town for the city's
> reading, and a table with one line wrong for each refusal.

**Uses:** [PolicyRates](PolicyRates.md) (129), [WorldMoneys](WorldMoneys.md) (51), [CapitalFlows](CapitalFlows.md) (45), [DebtManager](DebtManager.md) (36), [Nations](Nations.md) (23), [ForeignAccounts](ForeignAccounts.md) (21), [Game](Game.md) (20), [WorldData](WorldData.md) (13), [World](World.md) (10), [ForeignCheck](ForeignCheck.md) (9), [HistorySave](HistorySave.md) (6), [Founding](Founding.md) (3), [WorldMarket](WorldMarket.md) (2), [Equity](Equity.md) (2), [GameFiles](GameFiles.md) (1), [Bank](Bank.md) (1), [YearBook](YearBook.md) (1), [MoneyAudit](MoneyAudit.md) (1)

**Used by (3):** [CurrencyRegimeCheck](CurrencyRegimeCheck.md), [DebtMoneysCheck](DebtMoneysCheck.md), [PegAnchorCheck](PegAnchorCheck.md)

## Sections

| line | section |
|---:|---|
| 162 | THE RUNS - helpers the sections share |
| 225 | 1. THE TABLE |
| 420 | 2. HISTORICAL REPLAYS, THEN THE RULE |
| 520 | 3. RANDOM RUNS THE RULE FROM THE SECOND MONTH |
| 652 | 6. THE SAVE (the rates) |
| 719 | 4. THE CITY READS THE US'S RATE |
| 780 | 5. NO WORLD, THE CONSTANT |
| 816 | 6. THE SAVE (the city) |
| 852 | 7. THE VAULT EARNS (ForeignAccounts, no world file needed) |
| 999 | 8. A RISK-OFF UNWINDS THE HOT MONEY AND THE CARRY BY THEIR STOCKS (CapitalFlows) |
| 1145 | 9. IN A CITY: THE VAULT EARNS, MONEY RUNS HOME, THE AUDIT CLOSES |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 69 | `InterestAbroadCheck.out` | `System.out` | Where the harness prints: the console. |
| 70 | `InterestAbroadCheck.quiet` | `new PrintStream(java.io.OutputStream.nullOutputStream())` |  |
| 73 | `InterestAbroadCheck.SEED` | `9_101` | The seed the single-world sections use, and the others the mean real rate is counted over. |
| 74 | `InterestAbroadCheck.SEEDS` | `{ 9_101, 9_102, 9_103, 9_104, 9_105 }` |  |
| 77 | `InterestAbroadCheck.LONG` | `1_200` | The months a Random run covers: a hundred years from the calendar's first January (the last month stepped is 1,199). |
| 80 | `InterestAbroadCheck.HISTORICAL_END` | `at(2099, 12) + 1` | The month after the last a Historical run steps: December 2099 is the last, the nations' path (the rule rules the 888 months after the table's end). |
| 83 | `InterestAbroadCheck.RULED` | `888` | The months the rule rules on Historical after the table: January 2026 to December 2099. |
| 86 | `InterestAbroadCheck.EXACT` | `1e-12` | Two rates or two logs that should be one differ by less than this. |
| 230 | `InterestAbroadCheck.SPOTS` | `{ { "USD", 1900, 1,.0571 }, { "USD", 1914, 10,.0547 }, { "USD", 1914, 11,.055...` | The spot values of the table, from the file's own history: bank, year, month, rate. |
| 359 | `InterestAbroadCheck.FIRST_OWN` | `{ { "USD", 1900, 1 }, { "EUR", 1948, 7 }, { "JPY", 1946, 1 }, { "GBP", 1946, ...` | Each bank's own first line in the table, the month its records begin (policy-rates.tsv's header names each): bank, year, month. |
| 364 | `InterestAbroadCheck.HANDOVER` | `{ { "CAD",.025 -.015 }, { "AUD",.0731 -.09 }, { "CNY", 2.16 -.015 } }` | Each gap bank's handover, its own first line less its anchor's rate the month before, a fraction a year (the table's figures). |
| 373 | `InterestAbroadCheck.PBOC_RECORD` | `{ { 1950, 1, 2.16, "the annals: 180 per mille at the start of 1950, state ind...` | Each change of the People's Bank of China's statutory lending rate to state industry (from 1985 its one-year working-capital rate) from the first the record gives to the BIS's own first change: year, month, the rate a... |
| 857 | `InterestAbroadCheck.CROSS` | `{ 1, 1.10, 0.0070, 1.27, 0.14, 0.73, 0.65, 1.12 }` | The cross rates the section hands: US$ per unit of the US$, euro, yen, pound, yuan, Canadian and Australian dollar and franc. |
| 1150 | `InterestAbroadCheck.HOT_DIAL` | `.15` | The dial the hot-money city is put at: well over the US's rate in any year, so the spread is there. |
| 1164 | `InterestAbroadCheck.HOT_STOCK_SHARE` | `.5` | The share of the hot money's target the city is set to hold before a risk-off: under it, so the month's arrivals go on beside the risk-off (XI1's case for the audit's net law). |
| 1167 | `InterestAbroadCheck.RISK_OFF_SLOT` | `7` | The slot of the world's risk-off level in WorldMoneys.toSaveArray(): after its four header numbers, the month, whether it is opened and the dollar cycle. |

## Fields (state)

| line | field | says |
|---:|---|---|
| 67 | `static int fails` |  |
| 101 | `int n, bad` |  |
| 102 | `String first` |  |
| 168 | `final WorldData data` |  |
| 169 | `final double[] shares` |  |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 65 | 1280 | **type** `public class InterestAbroadCheck` | The central banks of the eight moneys the vault holds and the price of money the city reads (batch XR4, interest abroad; spec-exchange-rates 3.8, Jerus's calls 9 and 11): PolicyRates' monthly rate of each bank - the r... |
| 88 | 4 | `static void assertTrue(String label, boolean ok)` |  |
| 94 | 4 | `static void close(String label, double got, double wanted, double tol)` | Two figures that should be one, to a tolerance. |
| 100 | 12 | **type** `static final class Tally` | Figures compared one by one, reported as one line: every one has to agree, and at least one has to have been read. |
| 104 | 7 | `void see(boolean ok, Supplier<String> what)` _(in InterestAbroadCheck.Tally)_ |  |
| 113 | 6 | `static void tally(String label, Tally t)` |  |
| 120 | 1 | `static boolean same(double a, double b)` |  |
| 123 | 3 | `static void exact(String label, double got, double wanted)` | Two figures that should be one to the bit. |
| 128 | 1 | `static int at(int year, int month)` | The month index of a calendar month: months since January of the calendar's first year (Nations.FIRST_YEAR). |
| 130 | 31 | `public static void main(String[] args) throws Exception` |  |

### THE RUNS - helpers the sections share (lines 162-224)

| line | len | member | says |
|---:|---:|---|---|
| 167 | 13 | **type** `static final class World` | The world file and what is built on it: the nations' commodity shares of exports the moneys are given. |
| 171 | 6 | `World(WorldData data)` _(in InterestAbroadCheck.World)_ |  |
| 178 | 1 | `WorldMoneys moneys(Nations.Path path, long seed)` _(in InterestAbroadCheck.World)_ |  |
| 182 | 6 | `static void run(WorldMoneys w, PolicyRates r, int last)` | Steps a moneys and its rates together, each to the month last (both stand at the same month). |
| 190 | 5 | `static double[] ratesOf(PolicyRates r)` | The rates of the eight as they stand, in WorldMoneys.EIGHT's order. |
| 196 | 5 | `static void quietly(Runnable work)` |  |
| 203 | 1 | `static void play(Game city)` | One month of a city, the narration sent nowhere. |
| 206 | 18 | `static Game town(String label, boolean quietForTheD, boolean onLiterals)` | A trading town on the default founding, as WorldMoneysCheck builds it, on a scratch folder; quieted for the D$ or on the literals where asked (before its first month). |

### 1. THE TABLE (lines 225-419)

| line | len | member | says |
|---:|---:|---|---|
| 239 | 118 | `static void theTable()` |  |
| 387 | 5 | `static String validTable()` | A valid table's text: a comment and January 2000 for each of the eight at 1%, so the first line of a defect added is line 10. |
| 393 | 4 | `static double[][] parsed(String text)` |  |
| 398 | 7 | `static PolicyRates.Table table(String text)` |  |
| 407 | 12 | `static void refused(String defect, String text, String where)` | A table with one defect is refused: IllegalStateException, and the message says where. |

### 2. HISTORICAL REPLAYS, THEN THE RULE (lines 420-519)

| line | len | member | says |
|---:|---:|---|---|
| 424 | 95 | `static void theReplay(World world)` |  |

### 3. RANDOM RUNS THE RULE FROM THE SECOND MONTH (lines 520-651)

| line | len | member | says |
|---:|---:|---|---|
| 524 | 115 | `static void theRandomRule(World world)` |  |
| 641 | 10 | `static boolean refusedStep(PolicyRates r, int month, double[] before)` | A step to a month that is not the next is refused, and the rates are as they were. |

### 6. THE SAVE (the rates) (lines 652-718)

| line | len | member | says |
|---:|---:|---|---|
| 656 | 54 | `static void theSaveOfTheRates(World world)` |  |
| 712 | 6 | `static boolean restoredIsUnread(World world, double[] atStart)` | The unread state restores as unread: a fresh one's save, restored into another, reads NaN for a target and an inflation again. |

### 4. THE CITY READS THE US'S RATE (lines 719-779)

| line | len | member | says |
|---:|---:|---|---|
| 723 | 47 | `static void theCity()` |  |
| 771 | 8 | `static boolean historyAgrees(Game g, PolicyRates p)` |  |

### 5. NO WORLD, THE CONSTANT (lines 780-815)

| line | len | member | says |
|---:|---:|---|---|
| 784 | 31 | `static void theConstant()` |  |

### 6. THE SAVE (the city) (lines 816-851)

| line | len | member | says |
|---:|---:|---|---|
| 820 | 31 | `static void theSaveOfTheCity()` |  |

### 7. THE VAULT EARNS (ForeignAccounts, no world file needed) (lines 852-998)

| line | len | member | says |
|---:|---:|---|---|
| 860 | 11 | `static ForeignAccounts threeMoneys()` | A vault holding US$50, 100 euros and 10,000 yen at CROSS (bought at a rate of 2), the month booked: the fixture the earning is asked of. |
| 873 | 8 | `static double[] mixedRates()` | The eight rates a section hands: the dollar's 4.8%, the euro's nothing, the yen's -0.1%, and the rest at 1%. |
| 882 | 116 | `static void theVaultEarns()` |  |

### 8. A RISK-OFF UNWINDS THE HOT MONEY AND THE CARRY BY THEIR STOCKS (CapitalFlows) (lines 999-1144)

| line | len | member | says |
|---:|---:|---|---|
| 1004 | 5 | `static void hotMonth(CapitalFlows f, int m, double gdp, double level)` | One month of hot money at a city paying 9% against a 2% world with a point of risk, GDP as given, a risk-off at this level. |
| 1011 | 5 | `static CapitalFlows hotSettled(double gdp)` | Hot money settled to its target (a hundred and twenty months of calm). |
| 1018 | 8 | `static CapitalFlows carrySettled(double headroom)` | A carry book settled to its target (a city paying 0.5% against a 2% world, a billion of headroom). |
| 1028 | 5 | `static double riskOffAt(double level)` | What a risk-off of this level sends home from a settled hot money at 10,000 GDP. |
| 1034 | 110 | `static void theUnwind()` |  |

### 9. IN A CITY: THE VAULT EARNS, MONEY RUNS HOME, THE AUDIT CLOSES (lines 1145-1344)

| line | len | member | says |
|---:|---:|---|---|
| 1153 | 9 | `static Game hotTown(String label, boolean quietForTheD)` | A town with banks to take hot money into, as CapitalFlowCheck's city has them. |
| 1173 | 13 | `static double setHotStock(Game g, double stock)` | The city's hot money set by name (CapitalFlows.placeArrivalForTest / setStockForTest, as CurrencyRegimeCheck.placeHotMoney places it) to this stock, and the bank that funds it moved as Game moves it when a month's sto... |
| 1188 | 6 | `static void calmTheWorld(WorldMoneys w)` | The world calm: its risk-off level put to nothing through its own save array, as a load puts a state back (what the draws left of an earlier one is gone). |
| 1196 | 11 | `static String playCaptured(Game city)` | One month of a city with what it printed captured. |
| 1208 | 136 | `static void inACity()` |  |

