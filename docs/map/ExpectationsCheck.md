# ExpectationsCheck.java - 633 lines · 23 methods · 1 constants · harnesses

`ham/citybuildersim/ExpectationsCheck.java` - generated 2026-12-11 by CodeMap; line numbers are as of that run.

> Proves the anchor (Expectations, 0.7.42): credibility won on target and lost to a miss nobody leans against, expected inflation and its floor, the expected price level, the wages' half-and-half indexing, the money constants struck at the level, the currency's anchored drift and its UIP level, and the anchor through a save. Not part of the game.
> 
> WHY THIS EXISTS. Until 0.7.42 nothing in the city read the inflation
> target and the money constants sat at founding money for good, so a push
> ended as a level step and the autopilot ran a city at about 0% a year
> whatever its target (the project's inflation-research.md). The anchor is
> the design that replaced that - spec-inflation.md, sections 2.1-2.5, batch
> P2 - and every rule in it is a recurrence with a constant in it, so each
> is asserted against its own constants, month by month, on a fixture that
> causes the condition.
> 
> What it has to prove, a section each:
> 
>   1. Before the basket is based the expected level is 1, expected and
>      smoothed inflation are the target, credibility waits at KSEED - on a
>      bare index and in a founding city, whose constants are at founding.
>   2. On target, credibility climbs a GAIN_MONTHS-th of the way to KMAX a
>      month, to the bit, and never past it; the month's step (0.7.45) is
>      nothing the month the anchor is seeded and the move it made after.
>   3. A miss nobody leans against costs a LOSS_MONTHS-th of the way to KMIN
>      times the miss's share of MISS_SCALE past TOLERANCE, both short of a
>      full miss and past it; a rate at the rule's advice costs nothing; a
>      rate halfway costs half; each month's step is the move it made, a
>      fall in the months it fell (NEEDS YOU's PRICES row, 0.7.45).
>   4. Expected inflation never goes under EXPECTED_FLOOR, in a deflation
>      where credibility and recent inflation would put it there.
>   5. The expected level compounds at expected inflation every month: a
>      year at it is the year's growth.
>   6. Wages: in steady inflation that is expected they grow at it, not at
>      twice it, and lag the index by two years of it; a level step nobody
>      expected passes a forty-eighth of its log a month and all of it in
>      the end.
>   7. In a city: every Pe-struck constant is founding / (unit / the struck
>      level), the fare is the dial at the level, a FIXED grant at the
>      expected level, the labour in a cost split at the level; a reform
>      divides them all at once, and the month after strikes them at the new
>      unit and the reformed twin agrees with its unreformed self.
>   8. The currency: a real gap held for good moves the rate to a level
>      and stops (restated for XR1, docs/studies/spec-exchange-rates.md 3.3:
>      the UIP level and the anchored drift of 0.7.42 are retired, and the
>      currency takes no drift from the anchor): a quiet-market currency
>      trading in balance, the vault at THIN_COVER or more, parity flat and
>      the gap held, ends at parity x exp(gate() x gapLevelFor(gap)) and a
>      month later has not moved; a pinned one does not move at all.
>   9. A save carries the anchor whole and the next month is the same
>      month, the month's step in its eighth slot (0.7.45), which a save of
>      seven slots reads as nothing; a save from before 0.7.42 is seeded -
>      credibility KSEED, the year's inflation smoothed, the level 1, its
>      constants at founding, its step nothing; a save of nine slots, from
>      before MA2, reads no stance.
>  10. The stance (MA2): before the basket is based there is none; every
>      month it moves a STANCE_MONTHS-th of the way to the real-rate gap
>      (the rate less last month's expected inflation, less neutral less
>      the target), and expected inflation stands STANCE_RESPONSE of it
>      under the anchor; held ten points over neutral it settles at the
>      gap over (1 - STANCE_RESPONSE), a rate under neutral puts expected
>      inflation over the target and one at neutral takes nothing.

**Uses:** [Expectations](Expectations.md) (59), [PriceIndex](PriceIndex.md) (18), [Game](Game.md) (17), [LabourMarket](LabourMarket.md) (7), [DebtManager](DebtManager.md) (6), [ForeignAccounts](ForeignAccounts.md) (5), [Retail](Retail.md) (4), [BuildingsTemplate](BuildingsTemplate.md) (4), [Bank](Bank.md) (4), [CareType](CareType.md) (3), [EducationType](EducationType.md) (3), [Healthcare](Healthcare.md) (2), [GameFiles](GameFiles.md) (2), [TaxPolicy](TaxPolicy.md) (2), [CurrencyCheck](CurrencyCheck.md) (2), [TempDirs](TempDirs.md) (1), [MonetaryCheck](MonetaryCheck.md) (1), [Education](Education.md) (1), [PayTier](PayTier.md) (1), [Equity](Equity.md) (1), [BuildingManager](BuildingManager.md) (1)

## Sections

| line | section |
|---:|---|
| 115 | · fixtures |
| 149 | 1. before the basket is based |
| 184 | 2. on target |
| 221 | 3. a miss |
| 279 | 4. the floor |
| 308 | 5. the level |
| 337 | 6. wages |
| 369 | 7. the constants |
| 466 | 8. the currency |
| 514 | 9. a save |
| 577 | 10. the stance (MA2) |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 118 | `ExpectationsCheck.TARGET` | `.03` | The target the bare fixtures aim at: not the default, so nothing reads the default by accident. |

## Fields (state)

| line | field | says |
|---:|---|---|
| 71 | `static int fails` |  |
| 72 | `static PrintStream out` |  |
| 73 | `static PrintStream quiet` |  |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 69 | 565 | **type** `public class ExpectationsCheck` | Proves the anchor (Expectations, 0.7.42): credibility won on target and lost to a miss nobody leans against, expected inflation and its floor, the expected price level, the wages' half-and-half indexing, the money con... |
| 75 | 4 | `static void check(String label, boolean ok)` |  |
| 80 | 9 | `static void close(String label, double actual, double expected, double tol)` |  |
| 90 | 4 | `static void quietly(Runnable r)` |  |
| 95 | 19 | `public static void main(String[] args) throws Exception` |  |

### fixtures (lines 115-148)

| line | len | member | says |
|---:|---:|---|---|
| 121 | 3 | `static void price(PriceIndex index, double level, int month)` | A month's basket at this price level, both halves spent alike. |
| 126 | 5 | `static int based(PriceIndex index)` | A basket based on a steady price: SETTLING_MONTHS of shopping at 1. |
| 133 | 5 | `static void press(Game g)` | One press of a city, as the playtest steps it: a broke city steps rather than skips. |
| 140 | 8 | `static Game city(Path root, String label, int toMonth)` | The playtest's founding (MonetaryCheck's), played on to this month. |

### 1. before the basket is based (lines 149-183)

| line | len | member | says |
|---:|---:|---|---|
| 150 | 33 | `static void beforeTheBase(Path root)` |  |

### 2. on target (lines 184-220)

| line | len | member | says |
|---:|---:|---|---|
| 185 | 35 | `static void onTarget()` |  |

### 3. a miss (lines 221-278)

| line | len | member | says |
|---:|---:|---|---|
| 224 | 29 | `static double[] miss(double annual, java.util.function.DoubleBinaryOperator policy, double wantLean)` | Plays a basket rising at `annual` past a based start, with the rate set by `policy` (neutral, the rule's advice): returns {worst deviation from the recurrence, months of a part-share miss, months of a full miss, month... |
| 254 | 24 | `static void aMiss()` |  |

### 4. the floor (lines 279-307)

| line | len | member | says |
|---:|---:|---|---|
| 280 | 27 | `static void theFloor()` |  |

### 5. the level (lines 308-336)

| line | len | member | says |
|---:|---:|---|---|
| 309 | 27 | `static void theLevel()` |  |

### 6. wages (lines 337-368)

| line | len | member | says |
|---:|---:|---|---|
| 338 | 30 | `static void wages()` |  |

### 7. the constants (lines 369-465)

| line | len | member | says |
|---:|---:|---|---|
| 372 | 8 | `static Game fresh(Path root)` | A city at founding, before any month has struck anything: its catalogue and its ground are the founding figures. |
| 382 | 15 | `static double[] constantsOf(Game g, String template)` | The Pe-struck constants a city holds, in order, for twins to be compared by. |
| 399 | 7 | `static double worstRelative(double[] scaled, double by, double[] against)` | The largest relative gap between each of `scaled` times `by` and its `against` - a House has no upkeep, so a zero against a zero is no gap. |
| 407 | 58 | `static void constants(Path root)` |  |

### 8. the currency (lines 466-513)

| line | len | member | says |
|---:|---:|---|---|
| 467 | 46 | `static void theCurrency(Path root)` |  |

### 9. a save (lines 514-576)

| line | len | member | says |
|---:|---:|---|---|
| 515 | 61 | `static void aSave(Path root) throws Exception` |  |

### 10. the stance (MA2) (lines 577-633)

| line | len | member | says |
|---:|---:|---|---|
| 580 | 21 | `static Expectations held(double over, int months, double[] worst)` | Plays a basket rising at the target past a based start, the rate `over` points over neutral and the advice at neutral, for `months`; each month's stance and expected inflation checked against their recurrences into wo... |
| 602 | 31 | `static void theStance()` |  |

