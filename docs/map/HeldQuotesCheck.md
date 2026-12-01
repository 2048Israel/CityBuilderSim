# HeldQuotesCheck.java - 540 lines · 17 methods · 3 constants · harnesses

`ham/citybuildersim/HeldQuotesCheck.java` - generated 2026-12-01 by CodeMap; line numbers are as of that run.

> The quotes one reading of the advice holds are the bare ones, to the bit, and are let go at its end (AP10, 2026-12-01;
> docs/queue/AP10-notes.md).
> 
> WHY. The auto-builder was 40% of the month of Jerus's Ersia: each plan it weighed was priced on a bond quoted through
> whole auctions of a few different faces, hundreds of times a month, each reading the bidders again. A reading of the
> advice now reads them once (WorksValue, THE QUOTES HELD FOR ONE READING). A held figure is wrong the day something it
> reads moves under it, so every way it could is caused here and the held figure compared with the bare one.
> 
> WHAT THIS HAS TO PROVE:
> 
>   1. ONE READING QUOTES EACH THING ONCE. In a reading of the advice that borrows, no auction is run twice for the same
>      paper and the bidders are read once; the suggestion is the bare one's to the bit. Red on 0.9.239.
> 
>   2. NOTHING OUTLIVES THE READING. With the quotes warm, each thing they read is changed (a bond sold, an order placed,
>      a wind farm, depots, ground, the yard, a till, a family's savings, the bank's capital, the world's deposits, a stop, a month): the next
>      reading's figures are the bare ones, and not the warm ones.
> 
>   3. WHAT A QUOTE IS TOLD APART BY. Within one reading every kind of paper, term, face, line and cap, every count and
>      building, is its own quote, the bare one; the bidders of a bank with no equity are read for each face; a proposal's
>      own pricing, which reads a template as it stands, neither reads nor leaves a held order.
> 
>   4. THE READING'S EDGES. It ends when its reading throws; a reading inside another of its city is the outer one's;
>      another city's holds its own and gives the outer back; another thread and a bare reading hold nothing.
> 
>   5. A PASS'S OWN ORDERS AND SALES. Cities on automatic building borrow and build more than once within a pass, month
>      after month: every quote handed back held is compared with the bare one, and none differs.
> 
>   6. A CAP THAT CANNOT BIND READS NO TABLE. A sale whose households' cap covers the face at the dearest the paper can
>      cost is the sale that reads the table, to the bit, over every kind, face, line, cap and curve here; the bound is
>      never under what the table holds; and both sides of it are met.
> 
> Every fixture CAUSES its condition; every figure is read off the model's own getters and constants.

**Uses:** [Auction](Auction.md) (81), [WorksValue](WorksValue.md) (49), [Game](Game.md) (30), [BuildAdvice](BuildAdvice.md) (8), [BuildingsTemplate](BuildingsTemplate.md) (7), [YieldCurve](YieldCurve.md) (7), [WorksFinanceCheck](WorksFinanceCheck.md) (4), [GameFiles](GameFiles.md) (4), [LongPlaytest](LongPlaytest.md) (4), [NewUnit](NewUnit.md) (4), [AutoBuilder](AutoBuilder.md) (3), [UtilitiesHandler](UtilitiesHandler.md) (2), [CallTree](CallTree.md) (2), [TempDirs](TempDirs.md) (1), [DebtQuote](DebtQuote.md) (1), [Sectors](Sectors.md) (1), [Household](Household.md) (1), [LicenceFees](LicenceFees.md) (1), [BuildingManager](BuildingManager.md) (1), [DebtManager](DebtManager.md) (1)

## Sections

| line | section |
|---:|---|
| 85 | · 1 |
| 125 | · 2 |
| 193 | · 3 |
| 309 | · 4 |
| 352 | · 5 |
| 413 | · 6 |
| 498 | · the same figure, to the bit |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 55 | `HeldQuotesCheck.out` | `System.out` |  |
| 70 | `HeldQuotesCheck.YEARS` | `Game.BUILD_BOND_YEARS` | A bond the figures here are read on: the face the cash asks, and the term. |
| 355 | `HeldQuotesCheck.PASS_MONTHS` | `24` | Months the passes of section 5 are played. |

## Fields (state)

| line | field | says |
|---:|---|---|
| 56 | `static int fails` |  |
| 139 | `static boolean handedBack` | Whether every second asking in a reading() was handed the first's. |
| 473 | `static int leastWrong` |  |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 53 | 488 | **type** `public final class HeldQuotesCheck` | The quotes one reading of the advice holds are the bare ones, to the bit, and are let go at its end (AP10, 2026-12-01; docs/queue/AP10-notes.md). |
| 58 | 4 | `static void check(String words, boolean condition)` |  |
| 63 | 5 | `static void quietly(Runnable work)` |  |
| 72 | 12 | `public static void main(String[] args) throws java.io.IOException` |  |

### 1 (lines 85-124)

| line | len | member | says |
|---:|---:|---|---|
| 88 | 9 | `static Game shortOfPower(String name, boolean unfitted)` | A city whose power falls short and whose cash is spent, on automatic building: the plan is all borrowed. |
| 98 | 26 | `static void oneReading(Path root)` |  |

### 2 (lines 125-192)

| line | len | member | says |
|---:|---:|---|---|
| 128 | 1 | **type** `record Figures(Auction.Bidders bidders, DebtQuote bond, Game.BuildQuote order, int output, double variable)` | What a reading holds: the bidders, a bond for an amount of cash, an order, the builders' output and the variable share (its standing kW). |
| 130 | 7 | `static Figures read(Game g)` |  |
| 142 | 7 | `static Figures reading(Game g)` | The figures of one reading, asked twice in it: the second time held. |
| 150 | 42 | `static void nothingOutlives(Game g)` |  |

### 3 (lines 193-308)

| line | len | member | says |
|---:|---:|---|---|
| 195 | 99 | `static void toldApart(Game g)` |  |
| 296 | 12 | `static<T> T licencePricing(Supplier<T> reading)` | Inside a licence's pricing on this thread (LicenceFees.pricing()), as its own fee reads. |

### 4 (lines 309-351)

| line | len | member | says |
|---:|---:|---|---|
| 311 | 40 | `static void edges(Path root, Game g)` |  |

### 5 (lines 352-412)

| line | len | member | says |
|---:|---:|---|---|
| 358 | 13 | `static Game shortOfWorks(Path root)` | A served town whose power, water and clinics are gone and whose cash is spent, on automatic building: a pass orders one after another, borrowing. |
| 372 | 40 | `static void passes(Path root)` |  |

### 6 (lines 413-497)

| line | len | member | says |
|---:|---:|---|---|
| 415 | 57 | `static void cannotBind(Game g)` |  |
| 476 | 4 | `static void check0(String words, boolean condition)` | A check made many times: printed only when it fails. |
| 481 | 16 | `static boolean always(YieldCurve curve)` |  |

### the same figure, to the bit (lines 498-540)

| line | len | member | says |
|---:|---:|---|---|
| 501 | 39 | `static boolean same(Object a, Object b)` | Whether two figures are the same to the bit: doubles by their bits, records and the game's own quotes field by field, the rest by equals(). |

