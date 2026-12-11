# GovernmentPlayerCheck.java - 307 lines · 17 methods · 1 constants · harnesses

`ham/citybuildersim/GovernmentPlayerCheck.java` - generated 2026-12-11 by CodeMap; line numbers are as of that run.

> The test player's annual wealth policy: both directions, boundaries, caps, the first eligible January and the actual skip/reload path.
> 
> WHY (GV1/GV2). The study's December modulo missed January's newly opened levers (R0's dates; since OP1 every lever is open from the
> founding, and the player's first move is month 13's), and a driver that only reviewed its skip's endpoint
> could cross years without ever reviewing policy. The fixtures cause each balance directly; the last section plays through two actual
> Januaries, saving and loading between them, and counts how often taxes really move. Every city and its slot 10 live in scratch data.
> Since YTR1 (folded into PW8) the player reads the treasury's own position, and a section causes the three readings that misled it:
> a full vault over a broke treasury, a rich fund over a treasury short of a month's cash, and the rescue's warrants struck at a floor price.

**Uses:** [GovernmentPlayer](GovernmentPlayer.md) (62), [GovernmentView](GovernmentView.md) (36), [Game](Game.md) (22), [TaxPolicy](TaxPolicy.md) (14), [LongPlaytest](LongPlaytest.md) (8), [PolicyDates](PolicyDates.md) (7), [TreasuryFund](TreasuryFund.md) (5), [GameFiles](GameFiles.md) (4), [HistorySave](HistorySave.md) (2), [CityCalendar](CityCalendar.md) (2)

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 18 | `GovernmentPlayerCheck.out` | `System.out` |  |

## Fields (state)

| line | field | says |
|---:|---|---|
| 19 | `private static int fails` |  |

## Methods, in file order

| line | len | member | says |
|---:|---:|---|---|
| 17 | 291 | **type** `public final class GovernmentPlayerCheck` | The test player's annual wealth policy: both directions, boundaries, caps, the first eligible January and the actual skip/reload path. |
| 21 | 4 | `private static void check(String label, boolean ok)` |  |
| 26 | 5 | `private static void same(String label, double actual, double expected)` |  |
| 32 | 3 | `private static Game city(String label)` |  |
| 37 | 5 | `private static void at(Game g, int month) throws ReflectiveOperationException` | A fixture's date, set on the city as its month (the policy hears no month since OP1). |
| 43 | 7 | `private static void history(Game g, int count, double revenue) throws ReflectiveOperationException` |  |
| 52 | 5 | `private static void wealth(Game g, double years)` | The treasury's cash set so the player's own position (GovernmentPlayer.positionYears(), YTR1) reads the years asked. |
| 58 | 8 | `private static void rates(Game g, double profit, double sales, double pension, double ei, int withdrawal)` |  |
| 67 | 8 | `private static void levers(Game g, double profit, double sales, double pension, double ei, int withdrawal)` |  |
| 76 | 41 | `private static void directionsAndCaps() throws Exception` |  |
| 118 | 35 | `private static void calendarAndBoundaries() throws Exception` |  |
| 154 | 19 | `private static void openFromFounding() throws Exception` |  |
| 175 | 5 | `private static void fundCash(Game g, double cash) throws ReflectiveOperationException` | The fund's cash set directly, as a fund that has been paid in holds it. |
| 181 | 54 | `private static void treasuryPosition() throws Exception` |  |
| 236 | 10 | `private static double rate(Game g, PolicyDates.Lever lever)` |  |
| 247 | 12 | `private static void fixtureRunnerKeepsPolicy()` |  |
| 260 | 29 | `private static void skipsAndReload() throws Exception` |  |
| 290 | 17 | `public static void main(String[] args) throws Exception` |  |

