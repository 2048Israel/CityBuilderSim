# NeutralRateCheck.java - 454 lines · 14 methods · 15 constants · harnesses

`ham/citybuildersim/NeutralRateCheck.java` - generated 2026-12-03 by CodeMap; line numbers are as of that run.

> The rate rule's neutral is the city's own estimate, revised as the evidence moves, and bounded (ASH2-N).
> 
> WHY. Main's rule ran on a fixed neutral, DebtManager.NEUTRAL_RATE: a one-point real rate, .03 nominal at the default 2%
> target. ASH2's replays of main 0.9.224 (AUTO2's sixteen seeds, m241-2400, medians of per-seed means) found the economy's
> own neutral real rate at 2.1% on the dial less the headline and 2.7% on the dial less expected inflation, and in rule months
> with the headline above zero main ran 4.28% at a 2.10% real rate. At phi 1.5 a neutral a point or more low holds inflation
> two points or more over target for good, which is what 4.28% is; the floor's months (21.6% at or under zero) pulled the mean
> down to 2.98%, so A1 passed at 2.91% and hid it. Main 0.9.255's baseline still has A1 at 2.68%. No central bank holds its
> neutral fixed: the FOMC revises its longer-run rate at every Summary of Economic Projections and the New York Fed
> re-estimates Holston, Laubach and Williams' r* each quarter. Now each month the rule holds the dial on inflation alone, its
> neutral moves DebtManager.NEUTRAL_LEARNING of the miss it answered, after the dial is set; it holds still where the rule is
> at a stop of the dial; it is bounded, real, between NEUTRAL_REAL_FLOOR and NEUTRAL_REAL_CEILING; and it is saved.
> 
> WHAT THIS HAS TO PROVE, in the order of the sections; every fixture causes its condition and asserts against the model's own
> constants:
> 
>   1. THE ESTIMATE ALONE, on a bare manager. It opens at NEUTRAL_RATE, and there the rule, its advice and the neutral are the
>      fixed rule's to the bit, at every strictness and target over a grid of inflation. A month over the aim lifts it
>      NEUTRAL_LEARNING of the miss the rule answers and one under lowers it; inside a loose bank's band it holds; at the
>      floor's advice, at the cap's, a mix's month and an inflation that is not a number it holds, to the bit. A lasting miss
>      either way stops it at the ceiling or the floor, exactly. ruleMonth() sets the dial ruledDial() read before it, to the
>      bit, and moves the estimate after it as revisedNeutral() said; the rule, its advice and neutralRate() read the moved
>      estimate; and the market's path reads it (the path's cache keys on it: moved and put back, the path moves and comes back
>      to the bit).
>   2. A BARE ECONOMY whose own neutral is over the rule's: an accelerationist curve, inflation rising KAPPA of the gap between
>      the economy's neutral real rate and the dial less inflation each month. On the city's estimate the core settles on the
>      target and the estimate on the economy's neutral; on the fixed neutral (the estimate put back each month) it settles
>      over the target by the neutral's error over (phi - 1), so the proof can fail. An economy whose neutral is past the
>      ceiling stops the estimate at the ceiling.
>   3. THE FLOOR. The same economy, settled, takes a fall in its neutral that sends the rule to the floor: through every month
>      the rule is at the floor the estimate holds still to the bit, the rule leaves the floor, and its months there are fewer
>      than a bank that learned at the floor too would spend (written out here, the proof can fail). The spells of the played
>      economy are AUTO2's, counted by the ensemble on the box (the batch's notes).
>   4. THE SAVE. A town stood up on scratch is played with the rule on the dial until its estimate has moved; saved and loaded
>      fresh, the estimate is the saved one to the bit, and the month after the two cities' estimates, dials and shadows are
>      the same to the bit; a save from before ASH2-N (no key) opens at NEUTRAL_RATE, loaded cold and loaded into a game whose
>      estimate stood elsewhere. Every month played holds the money audit.
> 
> Every city lives in GameFiles.scratch(); none touches a save slot 1-9 (the one save is slot 10 of a scratch folder).

**Uses:** [DebtManager](DebtManager.md) (101), [Bank](Bank.md) (11), [Game](Game.md) (9), [ForeignAccounts](ForeignAccounts.md) (5), [GameFiles](GameFiles.md) (4), [MoneyAudit](MoneyAudit.md) (3), [CentralBankCheck](CentralBankCheck.md) (1), [PriceIndex](PriceIndex.md) (1)

## Sections

| line | section |
|---:|---|
| 87 | · the bare economy |
| 169 | · the town |
| 210 | 1. THE ESTIMATE ALONE |
| 330 | 2. THE BARE ECONOMY |
| 359 | 3. THE FLOOR |
| 386 | 4. THE SAVE |

## Enum constants

| line | constant | says |
|---:|---|---|
| 128 | `NeutralRateCheck.Bank.OWN` |  |
| 128 | `NeutralRateCheck.Bank.FIXED` |  |
| 128 | `NeutralRateCheck.Bank.LEARNS_AT_THE_FLOOR` |  |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 79 | `NeutralRateCheck.STANDARD` | `DebtManager.Strictness.STANDARD` |  |
| 82 | `NeutralRateCheck.TARGET` | `DebtManager.DEFAULT_INFLATION_TARGET` | The target the bare managers hold: the default, so the estimate's nominal is its real rate plus it. |
| 85 | `NeutralRateCheck.PHI_LESS_ONE` | `DebtManager.TAYLOR_WEIGHT - 1` | The rule's slope at Standard, over one: what a fixed neutral's error is divided by to make its steady miss. |
| 90 | `NeutralRateCheck.TRUE_REAL` | `.024` | Fixture: the bare economy's own neutral real rate: 2.4%, between the replays' 2.1% (on the headline) and 2.7% (on expected inflation). |
| 93 | `NeutralRateCheck.KAPPA` | `.04` | Fixture: how far inflation moves in a month for each point the real rate stands under the economy's neutral (a year's inflation, so a twentieth of a point a month at a point under: an accelerationist curve the smoothe... |
| 96 | `NeutralRateCheck.MONTHS` | `1200, TAIL = 120` | Fixture: the months each bare economy runs, and the last stretch of them its settling is read on: a hundred years, the last ten. |
| 99 | `NeutralRateCheck.SETTLED` | `.001` | How near the target the settled core's mean comes on the city's estimate, and the estimate to the economy's neutral: a tenth of a point. |
| 102 | `NeutralRateCheck.FIXED_NEAR` | `DebtManager.RULE_STEP / PHI_LESS_ONE / 3` | How near the fixed neutral's settled core comes to its closed form, the target plus the error over (phi - 1): the dial's grid, RULE_STEP, over (phi - 1) would be the most a whole step's rounding could move it; a third... |
| 105 | `NeutralRateCheck.PAST_CEILING` | `DebtManager.NEUTRAL_REAL_CEILING +.01` | Fixture: an economy whose own neutral real rate is past the estimate's ceiling by a point. |
| 108 | `NeutralRateCheck.SETTLED_AGAIN` | `.005` | How near the target the core's last decade comes back after the floor: half a point, the dial's whole steps holding a slow cycle there that the steady run of section 2 does not have. |
| 111 | `NeutralRateCheck.FALLEN_REAL` | `-.02` | Fixture: the fall in the economy's neutral that sends the settled rule to the floor, and the months it lasts (from FALL_AT). |
| 112 | `NeutralRateCheck.FALL_AT` | `600, FALL_MONTHS = 18` |  |
| 172 | `NeutralRateCheck.SLOT` | `10` | The scratch slot the save is in: the assistant's slot in a scratch folder, never the player's 1-9. |
| 175 | `NeutralRateCheck.MOST_MONTHS` | `60` | The most months the town is played for a condition: a year of prices, the estimate moved. |
| 178 | `NeutralRateCheck.ELSEWHERE` | `DebtManager.DEFAULT_INFLATION_TARGET + DebtManager.NEUTRAL_REAL_CEILING` | Fixture: the estimate a game holds before an old save is loaded into it: the ceiling's, far from NEUTRAL_RATE. |

## Fields (state)

| line | field | says |
|---:|---|---|
| 54 | `static int fails` |  |
| 55 | `static PrintStream out` |  |
| 56 | `static PrintStream quiet` |  |
| 116 | `final double[] core` |  |
| 117 | `final boolean[] atStop` |  |
| 118 | `double minEstimate` |  |
| 119 | `int floorMonths, frozenMoved` |  |
| 180 | `static int audited, auditBroken` |  |
| 181 | `static String firstBroken` |  |
| 390 | `static GameFiles files` |  |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 52 | 403 | **type** `public class NeutralRateCheck` | The rate rule's neutral is the city's own estimate, revised as the evidence moves, and bounded (ASH2-N). |
| 58 | 1 | `static void check(String label, boolean ok)` |  |
| 60 | 5 | `static void check(String label, boolean ok, String detail)` |  |
| 67 | 3 | `static void near(String label, double actual, double expected, double tol)` | A figure against the harness's own, to an absolute tolerance. |
| 71 | 5 | `static void quietly(Runnable r)` |  |
| 77 | 1 | `static boolean bits(double a, double b)` |  |

### the bare economy (lines 87-168)

| line | len | member | says |
|---:|---:|---|---|
| 115 | 12 | **type** `static final class Run` | One bare economy's run: the core each month, the dial set on it, the estimate after the month, and whether the rule's advice stood at a stop. |
| 121 | 5 | `double tailMean(double[] a)` _(in NeutralRateCheck.Run)_ |  |
| 128 | 1 | **type** `enum Bank` |  |
| 136 | 30 | `static Run economy(Bank bank, double trueReal, double fallenReal, int fallAt, int fallMonths)` | The bare economy, run on a bare manager's rule: each month the rule's month on this month's core sets the dial, and next month's core moves KAPPA of the gap between the economy's neutral real rate and the dial less th... |
| 167 | 1 | `static Run economy(Bank bank, double trueReal)` |  |

### the town (lines 169-209)

| line | len | member | says |
|---:|---:|---|---|
| 184 | 10 | `static void play(Game g)` | One month of the clock, as the player's button makes it, its money audit read. |
| 195 | 14 | `public static void main(String[] args) throws Exception` |  |

### 1. THE ESTIMATE ALONE (lines 210-329)

| line | len | member | says |
|---:|---:|---|---|
| 214 | 115 | `static void theEstimateAlone()` |  |

### 2. THE BARE ECONOMY (lines 330-358)

| line | len | member | says |
|---:|---:|---|---|
| 334 | 24 | `static void theBareEconomy()` |  |

### 3. THE FLOOR (lines 359-385)

| line | len | member | says |
|---:|---:|---|---|
| 363 | 22 | `static void theFloor()` |  |

### 4. THE SAVE (lines 386-454)

| line | len | member | says |
|---:|---:|---|---|
| 392 | 62 | `static void theSave() throws Exception` |  |

