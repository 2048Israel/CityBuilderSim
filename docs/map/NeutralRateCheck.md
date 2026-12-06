# NeutralRateCheck.java - 723 lines · 21 methods · 23 constants · harnesses

`ham/citybuildersim/NeutralRateCheck.java` - generated 2026-12-05 by CodeMap; line numbers are as of that run.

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
> neutral moves DebtManager.NEUTRAL_LEARNING of the miss it answered, after the dial is set, with corroborating labour or
> annual inflation evidence and neither signal opposing it; it holds still at a stop, is bounded real and is saved.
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
>      estimate stood elsewhere. Every month played holds the money audit. The labour gate's trend crosses to the bit too, and
>      a save from before it reads its first month's unemployment as the trend.
>   5. THE EVIDENCE GATE (REV-CBAC1d). The trend reads unemployment before updating; labour or the separate year-over-year
>      headline can corroborate the core miss past its band, and neither may oppose it. Fixtures isolate each leg, each veto,
>      neutral bands/edges, and the reviewer's exact unemployment 6.25% / trend 6% / inflation 3% disagreement. Disagreement
>      holds without prior relaxation, including at the ceiling; corroborated downward evidence leaves the ceiling at once.
>   6. INDEPENDENT COUNTEREXAMPLE. Annual headline on target and independently fixed zero labour gap cannot teach the neutral,
>      despite 600 months of an upward core miss, then 600 downward. Core alone is insufficient.
>   7. STOCK TRAP: separately, both the 180e gate and this one remain in the zero-bound trap with the added endogenous labour stock.
>      This preserves a policy-tools finding without changing the original floor experiment.
> 
> Every city lives in GameFiles.scratch(); none touches a save slot 1-9 (the one save is slot 10 of a scratch folder).

**Uses:** [DebtManager](DebtManager.md) (149), [Bank](Bank.md) (16), [Game](Game.md) (11), [ForeignAccounts](ForeignAccounts.md) (5), [GameFiles](GameFiles.md) (4), [MoneyAudit](MoneyAudit.md) (3), [CentralBankCheck](CentralBankCheck.md) (1), [PriceIndex](PriceIndex.md) (1)

**Used by (1):** [SaveFileCheck](SaveFileCheck.md)

## Sections

| line | section |
|---:|---|
| 96 | · the bare economy |
| 213 | · the town |
| 258 | 1. THE ESTIMATE ALONE |
| 389 | 2. THE BARE ECONOMY |
| 421 | 3. THE FLOOR |
| 448 | 4. THE SAVE |
| 552 | 5. THE LABOUR GATE |

## Enum constants

| line | constant | says |
|---:|---|---|
| 144 | `NeutralRateCheck.Bank.OWN` |  |
| 144 | `NeutralRateCheck.Bank.FIXED` |  |
| 144 | `NeutralRateCheck.Bank.LEARNS_AT_THE_FLOOR` |  |
| 144 | `NeutralRateCheck.Bank.LEGACY_LABOUR` |  |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 88 | `NeutralRateCheck.STANDARD` | `DebtManager.Strictness.STANDARD` |  |
| 91 | `NeutralRateCheck.TARGET` | `DebtManager.DEFAULT_INFLATION_TARGET` | The target the bare managers hold: the default, so the estimate's nominal is its real rate plus it. |
| 94 | `NeutralRateCheck.PHI_LESS_ONE` | `DebtManager.TAYLOR_WEIGHT - 1` | The rule's slope at Standard, over one: what a fixed neutral's error is divided by to make its steady miss. |
| 99 | `NeutralRateCheck.TRUE_REAL` | `.024` | Fixture: the bare economy's own neutral real rate: 2.4%, between the replays' 2.1% (on the headline) and 2.7% (on expected inflation). |
| 102 | `NeutralRateCheck.KAPPA` | `.04` | Fixture: how far inflation moves in a month for each point the real rate stands under the economy's neutral (a year's inflation, so a twentieth of a point a month at a point under: an accelerationist curve the smoothe... |
| 105 | `NeutralRateCheck.LABOUR_RESPONSE` | `.05` | Bare economy's lagged unemployment response: a one-point real-rate shortfall lowers unemployment .05 points per month (fixture estimate, fixed before checking outcomes). |
| 108 | `NeutralRateCheck.LABOUR_RETURN` | `1.0 / 24` | Bare economy's unemployment returns 1/24 of its distance to NATURAL monthly, independently of the inflation target or learning gate (fixture estimate). |
| 111 | `NeutralRateCheck.MONTHS` | `1200, TAIL = 120` | Fixture: the months each bare economy runs, and the last stretch of them its settling is read on: a hundred years, the last ten. |
| 114 | `NeutralRateCheck.SETTLED` | `.001` | How near the target the settled core's mean comes on the city's estimate, and the estimate to the economy's neutral: a tenth of a point. |
| 117 | `NeutralRateCheck.FIXED_NEAR` | `DebtManager.RULE_STEP / PHI_LESS_ONE / 3` | How near the fixed neutral's settled core comes to its closed form, the target plus the error over (phi - 1): the dial's grid, RULE_STEP, over (phi - 1) would be the most a whole step's rounding could move it; a third... |
| 120 | `NeutralRateCheck.PAST_CEILING` | `DebtManager.NEUTRAL_REAL_CEILING +.01` | Fixture: an economy whose own neutral real rate is past the estimate's ceiling by a point. |
| 123 | `NeutralRateCheck.SETTLED_AGAIN` | `.005` | How near the target the core's last decade comes back after the floor: half a point, the dial's whole steps holding a slow cycle there that the steady run of section 2 does not have. |
| 126 | `NeutralRateCheck.FALLEN_REAL` | `-.02` | Fixture: the fall in the economy's neutral that sends the settled rule to the floor, and the months it lasts (from FALL_AT). |
| 127 | `NeutralRateCheck.FALL_AT` | `600, FALL_MONTHS = 18` |  |
| 147 | `NeutralRateCheck.LEGACY_LABOUR_BAND` | `.005` | Historical 180e6e1dc labour band, solely for the matched-stock diagnostic replay: half a percentage point. |
| 150 | `NeutralRateCheck.LEGACY_RELAX` | `1.0 / 120` | Historical 180e6e1dc prior relaxation, solely for that replay: one 120th of the distance each contradicting month. |
| 216 | `NeutralRateCheck.SLOT` | `10` | The scratch slot the save is in: the assistant's slot in a scratch folder, never the player's 1-9. |
| 219 | `NeutralRateCheck.MOST_MONTHS` | `60` | The most months the town is played for a condition: a year of prices, the estimate moved. |
| 222 | `NeutralRateCheck.ELSEWHERE` | `DebtManager.DEFAULT_INFLATION_TARGET + DebtManager.NEUTRAL_REAL_CEILING` | Fixture: the estimate a game holds before an old save is loaded into it: the ceiling's, far from NEUTRAL_RATE. |
| 557 | `NeutralRateCheck.NATURAL` | `.06, OVER = TARGET +.01, UNDER = TARGET -.01` | Fixture: the natural unemployment the bare managers' trend is set at, and a core a point over the target (a miss Standard answers whole). |
| 560 | `NeutralRateCheck.SLACK` | `NATURAL + 2 * DebtManager.LABOUR_GAP_BAND, TIGHT = NATURAL - 2 * DebtManager....` | Fixture: unemployment twice the gate's band from the trend, slack and tight, and half the band, inside it. |
| 662 | `NeutralRateCheck.PRICE_SHOCK_MONTHS` | `12, QUIET_MONTHS = 120` | A shared one-point annual price disturbance lasts a year; the unchanged real neutral and unemployment supply no independent shift. |
| 665 | `NeutralRateCheck.SHOCK_RESIDUE` | `DebtManager.NEUTRAL_INFLATION_BAND` | After ten quiet years the shock's remaining neutral error must fit within half a tenth-point reporting step. |

## Fields (state)

| line | field | says |
|---:|---|---|
| 63 | `static int fails` |  |
| 64 | `static PrintStream out` |  |
| 65 | `static PrintStream quiet` |  |
| 131 | `final double[] core` |  |
| 132 | `final boolean[] atStop` |  |
| 133 | `double minEstimate` |  |
| 134 | `int floorMonths, frozenMoved` |  |
| 135 | `int corroborating, contradicting, unconfirmed, learning` |  |
| 224 | `static int audited, auditBroken` |  |
| 225 | `static String firstBroken` |  |
| 452 | `static GameFiles files` |  |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 61 | 663 | **type** `public class NeutralRateCheck` | The rate rule's neutral is the city's own estimate, revised as the evidence moves, and bounded (ASH2-N). |
| 67 | 1 | `static void check(String label, boolean ok)` |  |
| 69 | 5 | `static void check(String label, boolean ok, String detail)` |  |
| 76 | 3 | `static void near(String label, double actual, double expected, double tol)` | A figure against the harness's own, to an absolute tolerance. |
| 80 | 5 | `static void quietly(Runnable r)` |  |
| 86 | 1 | `static boolean bits(double a, double b)` |  |

### the bare economy (lines 96-212)

| line | len | member | says |
|---:|---:|---|---|
| 130 | 13 | **type** `static final class Run` | One bare economy's run: the core each month, the dial set on it, the estimate after the month, and whether the rule's advice stood at a stop. |
| 137 | 5 | `double tailMean(double[] a)` _(in NeutralRateCheck.Run)_ |  |
| 144 | 1 | **type** `enum Bank` |  |
| 158 | 3 | `static Run economy(Bank bank, double trueReal, double fallenReal, int fallAt, int fallMonths)` | The bare economy, run on a bare manager's rule: each month the rule's month on this month's core sets the dial, and next month's core moves KAPPA of the gap between the economy's neutral real rate and the dial less th... |
| 163 | 47 | `static Run economy(Bank bank, double trueReal, double fallenReal, int fallAt, int fallMonths, boolean stock)` | The original experiment has no labour stock; the separate trap finding explicitly adds the same stock to both gates. |
| 211 | 1 | `static Run economy(Bank bank, double trueReal)` |  |

### the town (lines 213-257)

| line | len | member | says |
|---:|---:|---|---|
| 228 | 10 | `static void play(Game g)` | One month of the clock, as the player's button makes it, its money audit read. |
| 239 | 18 | `public static void main(String[] args) throws Exception` |  |

### 1. THE ESTIMATE ALONE (lines 258-388)

| line | len | member | says |
|---:|---:|---|---|
| 262 | 126 | `static void theEstimateAlone()` |  |

### 2. THE BARE ECONOMY (lines 389-420)

| line | len | member | says |
|---:|---:|---|---|
| 393 | 27 | `static void theBareEconomy()` |  |

### 3. THE FLOOR (lines 421-447)

| line | len | member | says |
|---:|---:|---|---|
| 425 | 22 | `static void theFloor()` |  |

### 4. THE SAVE (lines 448-551)

| line | len | member | says |
|---:|---:|---|---|
| 455 | 13 | `static boolean savedTrendChecks() throws Exception` | SaveFileCheck borrows the native save fixture, including the labour trend and missing-key loads. |
| 469 | 82 | `static void theSave() throws Exception` |  |

### 5. THE LABOUR GATE (lines 552-723)

| line | len | member | says |
|---:|---:|---|---|
| 564 | 10 | `static DebtManager gated(double estimate, double unemployment)` | A bare manager on the rule at this estimate, its trend set at NATURAL, the month's labour read at this unemployment. |
| 575 | 68 | `static void theLabourGate()` |  |
| 644 | 16 | `static void theIndependentCounterexample()` |  |
| 667 | 32 | `static void theSharedPriceShock()` |  |
| 700 | 22 | `static void theStockTrap()` |  |

