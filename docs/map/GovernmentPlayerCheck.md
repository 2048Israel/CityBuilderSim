# GovernmentPlayerCheck.java - 354 lines · 18 methods · 1 constants · harnesses

`ham/citybuildersim/GovernmentPlayerCheck.java` - generated 2026-12-18 by CodeMap; line numbers are as of that run.

> The test player's annual wealth policy: both directions, boundaries, caps, the first eligible January and the actual skip/reload path.
> 
> WHY (GV1/GV2). The study's December modulo missed January's newly opened levers (R0's dates; since OP1 every lever is open from the
> founding, and the player's first move is month 13's), and a driver that only reviewed its skip's endpoint
> could cross years without ever reviewing policy. The fixtures cause each balance directly; the last section plays through two actual
> Januaries, saving and loading between them, and counts how often taxes really move. Every city and its slot 10 live in scratch data.
> Since YTR1 (folded into PW8) the player reads the treasury's own position, and a section causes the three readings that misled it:
> a full vault over a broke treasury, a rich fund over a treasury short of a month's cash, and the rescue's warrants struck at a floor price,
> which since FWR1 are capped and diluted, so the player reads them as Government > Overview does.

**Uses:** [GovernmentPlayer](GovernmentPlayer.md) (61), [GovernmentView](GovernmentView.md) (52), [Game](Game.md) (23), [TaxPolicy](TaxPolicy.md) (14), [LongPlaytest](LongPlaytest.md) (8), [PolicyDates](PolicyDates.md) (7), [HistorySave](HistorySave.md) (5), [TreasuryFund](TreasuryFund.md) (5), [Equity](Equity.md) (5), [GameFiles](GameFiles.md) (4), [Bank](Bank.md) (4), [CityCalendar](CityCalendar.md) (2), [ExchangeCheck](ExchangeCheck.md) (1)

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 19 | `GovernmentPlayerCheck.out` | `System.out` |  |

## Fields (state)

| line | field | says |
|---:|---|---|
| 20 | `private static int fails` |  |

## Methods, in file order

| line | len | member | says |
|---:|---:|---|---|
| 18 | 337 | **type** `public final class GovernmentPlayerCheck` | The test player's annual wealth policy: both directions, boundaries, caps, the first eligible January and the actual skip/reload path. |
| 22 | 4 | `private static void check(String label, boolean ok)` |  |
| 27 | 5 | `private static void same(String label, double actual, double expected)` |  |
| 33 | 3 | `private static Game city(String label)` |  |
| 38 | 5 | `private static void at(Game g, int month) throws ReflectiveOperationException` | A fixture's date, set on the city as its month (the policy hears no month since OP1). |
| 44 | 10 | `private static void history(Game g, int count, double revenue) throws ReflectiveOperationException` |  |
| 56 | 8 | `private static HistorySave historyThrough(Game g, int count, double revenue, int through) throws ReflectiveOperationException` | Explicit dates also permit the founding's intentional future-history negative control. |
| 66 | 5 | `private static void wealth(Game g, double years)` | The treasury's cash set so the player's own position (GovernmentPlayer.positionYears(), YTR1) reads the years asked. |
| 72 | 8 | `private static void rates(Game g, double profit, double sales, double pension, double ei, int withdrawal)` |  |
| 81 | 8 | `private static void levers(Game g, double profit, double sales, double pension, double ei, int withdrawal)` |  |
| 90 | 47 | `private static void directionsAndCaps() throws Exception` |  |
| 138 | 43 | `private static void calendarAndBoundaries() throws Exception` |  |
| 182 | 19 | `private static void openFromFounding() throws Exception` |  |
| 203 | 5 | `private static void fundCash(Game g, double cash) throws ReflectiveOperationException` | The fund's cash set directly, as a fund that has been paid in holds it. |
| 209 | 73 | `private static void treasuryPosition() throws Exception` |  |
| 283 | 10 | `private static double rate(Game g, PolicyDates.Lever lever)` |  |
| 294 | 12 | `private static void fixtureRunnerKeepsPolicy()` |  |
| 307 | 29 | `private static void skipsAndReload() throws Exception` |  |
| 337 | 17 | `public static void main(String[] args) throws Exception` |  |

