# RateRuleCheck.java - 961 lines · 43 methods · 33 constants · harnesses

`ham/citybuildersim/RateRuleCheck.java` - generated 2026-11-28 by CodeMap; line numbers are as of that run.

> The rate rule smooths through the world's shadow and steps, and reads the core: less food, energy and the city's own fees (ASH2).
> 
> Jerus's Ashbourne findings 7, 14 and 14b. With the autopilot on the dial the top of every month set the dial to the rule's rate on the
> year's inflation, whole: the rule went 2.86 > 1.24 > 2.65% in m192-199 on a single month's prices entering and leaving the year's
> window, and a food shock took it from 11.7% to 22.4% in m205-211 while the last month ran at 7.1% a year - and the bank funds
> overnight at the rate, so every swing was the bank's. Now the rule's shadow closes DebtManager.RULE_CLOSE of its gap to the rule's rate
> each month, the dial stands at the whole RULE_STEP nearest it, and the rate it reads is the core's year
> (PriceIndex.ruleInflation()), which leaves out groceries, meals, petrol, lamp oil, home coal and the city's own fees.
> 
> WHAT THIS HAS TO PROVE, in the order of the sections; each fixture CAUSES its condition (a bare PriceIndex fed by hand a steady path
> and a shock, a bare DebtManager, a town stood up on a scratch folder) and asserts against the model's own constants, never a typed
> number. "The bound" for a month is RULE_CLOSE x |the rule's rate - the shadow before| + RULE_STEP:
> 
>   1. A ONE-MONTH SPIKE moves the rate by a bounded step, and nothing comes back twelve months later. The old rule jumps with the year's
>      figure when the month enters it and again when the month leaves it; the dial never moves past the bound in any month, its move at
>      the spike and a year on is under a quarter of the old rule's, the dial stands on the step grid within half a step of the
>      shadow, and on target it settles on the rule's own rate (a dial stepping toward the shadow and never past it stood a step
>      off for good: 3.25% where Standard says 3.00%). BOTH SIDES: a level
>      step that stays is answered - the shadow follows it as the closed form says - and its leaving the window is no jump either; and
>      the proof can fail: the old rule, run through the same harness, breaks the bound where the spike enters and leaves the window.
> 
>   2. A FOOD-AND-ENERGY SHOCK moves the rate less than a broad one of the same size. Two indexes with the same headline level, one with
>      the five components of food and energy dearer and one with every price dearer: the first leaves the core on the steady path and
>      the dial where it was, the second raises the core and the dial (and the first, read through the headline's year, would have
>      moved the dial: the proof can fail). A fee the city raises moves the headline and not the core. The real effect, rent
>      following food up, raises the core and the dial.
> 
>   3. EVERY STRICTNESS SMOOTHS. At each of the five: the spike's bound and quarter, a constant 6% closing on the rule's rate within a
>      step, and the shadow's gap halving in RULE_HALF_LIFE months.
> 
>   4. THE HAND-OVER AND THE FIRST RATE. A rule given the dial by the player's hand starts from the dial and does not jump; so does a
>      newly based index at its first rate; groceries joining a basket based without them, and a rebase, leave the core's level where it
>      was. THE GAME: a town stood up on scratch is played with the rule on the dial, and a bare DebtManager given the town's own
>      snapshot of a month gives the town's dial and shadow to the bit; with the hand back on the dial the shadow is the dial.
> 
>   5. THE SAVE. The shadow and the core come back from a save to the bit and play on as the city they were saved from; a save from
>      before ASH2 (no shadow, the price index's array without the core's tail) starts the shadow at the dial, reads the headline until
>      the core has a year of its own, and moves the dial no more than the bound in its first month.
> 
>   6. THE MONEY AUDIT is exact to the cent in every month the towns of sections 4 and 5 played.
> 
> Every city lives in GameFiles.scratch(); none touches a save slot 1-9 (the one save is slot 10 of a scratch folder).

**Uses:** [DebtManager](DebtManager.md) (94), [PriceIndex](PriceIndex.md) (67), [Game](Game.md) (8), [ForeignAccounts](ForeignAccounts.md) (7), [GameFiles](GameFiles.md) (6), [MoneyAudit](MoneyAudit.md) (3), [DataSave](DataSave.md) (2), [CentralBankCheck](CentralBankCheck.md) (1)

## Sections

| line | section |
|---:|---|
| 106 | · the fixtures' own figures |
| 281 | · the town's own |
| 350 | 1. a one-month spike |
| 443 | 2. a food-and-energy shock |
| 542 | 3. every strictness |
| 584 | 4. the hand-over, the first rate, the game |
| 809 | 5. the save |
| 949 | 6. the money audit |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 92 | `RateRuleCheck.sectionCounts` | `new int [ 7 ], sectionFailed = new int [ 7 ]` |  |
| 109 | `RateRuleCheck.STEADY` | `.02` | Fixture: the pace of the steady path every bare index follows, a year's prices up this much; also the target the bare rules hold (so the steady path is on target). |
| 112 | `RateRuleCheck.G` | `Math.pow(1 + STEADY, 1.0 / 12)` | Fixture: the steady path's month, the twelfth root of a year. |
| 115 | `RateRuleCheck.SETTLED` | `PriceIndex.SETTLING_MONTHS + PriceIndex.WINDOW + 10 * DebtManager.RULE_HALF_LIFE` | Fixture: the months of steady path before the spike: the basing, a year of readings, and ten half-lives of the shadow, so the rule has settled. |
| 118 | `RateRuleCheck.S` | `SETTLED + 1` | Fixture: the first month of every shock. |
| 121 | `RateRuleCheck.AFTER` | `14` | Fixture: how far past the spike a bare index is played: the month it leaves the window and two more. |
| 124 | `RateRuleCheck.START_DIAL` | `DebtManager.NEUTRAL_RATE + 4 * DebtManager.RULE_STEP` | Fixture: where the bare rules' dial starts: four steps over the neutral rate, so the settling to the steady path is a real one. |
| 127 | `RateRuleCheck.SPIKE` | `1.05` | Fixture: every price and fee of the spike month, and of the level step. |
| 130 | `RateRuleCheck.SHOCK` | `1.02` | Fixture: a shocked price's rise a month, and the months it rises for. |
| 131 | `RateRuleCheck.SHOCK_MONTHS` | `6` |  |
| 134 | `RateRuleCheck.RENT_LAG` | `3` | Fixture: rent follows food up this many months after it. |
| 137 | `RateRuleCheck.OVER` | `12` | Fixture: how far past the shock's end the dials are compared: a year. |
| 138 | `RateRuleCheck.END` | `S + SHOCK_MONTHS - 1 + OVER` |  |
| 141 | `RateRuleCheck.FEE_RAISE` | `1.5` | Fixture: the factor every fee line is raised by in the case of the city's own fees. |
| 144 | `RateRuleCheck.FOOD_ENERGY` | `{ PriceIndex.GROCERIES, PriceIndex.MEALS, PriceIndex.PETROL, PriceIndex.LAMP_...` | Fixture: the components of food and energy, the rule's core leaves out (the fees are the sixth, SERVICES). |
| 147 | `RateRuleCheck.PRICE` | `{ 2, 100, 20, 50, 0, 5000, 1.5, 3, 40 }` | Fixture: the base prices and the monthly spends of the components in the order PriceIndex keeps them (SERVICES is read from the fee lines), and the fee lines' own. |
| 148 | `RateRuleCheck.SPEND` | `{ 1500, 3000, 800, 400, 0, 600, 500, 150, 250 }` |  |
| 149 | `RateRuleCheck.FEE` | `{ 30, 80, 2, 5 }` |  |
| 150 | `RateRuleCheck.FEE_SPEND` | `{ 120, 100, 60, 40 }` |  |
| 153 | `RateRuleCheck.MOST` | `200` | Fixture: the most months a bare index here is fed. |
| 266 | `RateRuleCheck.NONE` | `null` |  |
| 284 | `RateRuleCheck.SLOT` | `10` | The scratch slot the save is in: the assistant's slot in a scratch folder, never the player's 1-9. |
| 287 | `RateRuleCheck.MOST_MONTHS` | `60` | The most months the town is played for a condition (a year of prices, a shadow apart from the dial). |
| 290 | `RateRuleCheck.RULED_MONTHS` | `18, HAND_MONTHS = 3` | Months the town is played with the rule on the dial, and with the player's hand on it. |
| 293 | `RateRuleCheck.OFF_RULE` | `8 * DebtManager.RULE_STEP` | Fixture: how far over the rule's rate the dial is put by hand before the rule takes it, so the rule has the whole gap to close. |
| 296 | `RateRuleCheck.TOWN_TARGET` | `.03` | Fixture: the target and strictness the town's rule is set to, so the snapshot carries something besides the defaults. |
| 297 | `RateRuleCheck.TOWN_STRICTNESS` | `DebtManager.Strictness.STRICT` |  |
| 303 | `RateRuleCheck.townAudit` | `new Audit(), reloadedAudit = new Audit()` |  |
| 545 | `RateRuleCheck.CONSTANT` | `.06` | Fixture: the constant inflation the strictness cases hold the rule at. |
| 586 | `RateRuleCheck.HAND_DIAL` | `.06, STALE_SHADOW =.12, ELSEWHERE =.08` |  |
| 630 | `RateRuleCheck.MIX_TERM` | `.02` | The currency's term a band's mix adds to the rule's dial, in the hand-over's case: two points, so a term counted twice is far off a half step. |
| 673 | `RateRuleCheck.MEAL_RISE` | `1.004, SHELF_RISE = 1.003, FLAT_RENT = 100, FLAT_LUXURY = 50, MEAL_BASE = 20,...` | Fixture: rent and luxury held flat, meals dearer a month, groceries from the month after the basing at their own rise. |
| 674 | `RateRuleCheck.RENT_SPEND` | `3000, LUXURY_SPEND = 400, MEAL_SPEND = 800, SHELF_SPEND = 1500` |  |

## Fields (state)

| line | field | says |
|---:|---|---|
| 60 | `static int fails` |  |
| 61 | `static PrintStream out` |  |
| 62 | `static PrintStream quiet` |  |
| 164 | `final PriceIndex px` |  |
| 165 | `final DebtManager dm` |  |
| 166 | `final double step` |  |
| 167 | `int month, firstRate` |  |
| 169 | `boolean wholeRule, headlineRule` | The proof can fail: the old rule (the dial set whole to the rule's rate each month) in place of the smoothing one, and the rule reading the headline's year in place of the core's. |
| 170 | `final double[] headline` |  |
| 171 | `final double[] dial` |  |
| 172 | `final double[] index` |  |
| 299 | `static GameFiles files` |  |
| 300 | `static Game town` |  |
| 302 | `static double savedDial, savedShadow, savedHeadline` | What the town stood at when section 5 saved it: the dial, the shadow and the headline's year. |
| 307 | `int months, missing, broken` |  |
| 308 | `double worst` |  |
| 309 | `String first` |  |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 58 | 904 | **type** `public class RateRuleCheck` | The rate rule smooths through the world's shadow and steps, and reads the core: less food, energy and the city's own fees (ASH2). |
| 64 | 1 | `static void check(String label, boolean ok)` |  |
| 66 | 6 | `static void check(String label, boolean ok, String detail)` |  |
| 74 | 3 | `static void near(String label, double actual, double expected, double tol)` | A figure against the harness's own, to an absolute tolerance. |
| 78 | 5 | `static void quietly(Runnable r)` |  |
| 84 | 1 | `static boolean bits(double a, double b)` |  |
| 86 | 5 | `static double[] filled(int n, double value)` |  |
| 94 | 5 | `static void section(int n, String title)` |  |
| 100 | 5 | `static void endSection(int n)` |  |

### the fixtures' own figures (lines 106-280)

| line | len | member | says |
|---:|---:|---|---|
| 156 | 1 | **type** `interface Shock` | What a shock does to the steady path in a month: the factors on each component's price and on each fee line's, both filled with 1 before it is called. |
| 156 | 1 | `void at(int month, double[] component, double[] fee)` _(in RateRuleCheck.Shock)_ |  |
| 163 | 60 | **type** `static final class Bare` | A bare PriceIndex and a bare DebtManager the rule runs on, as the town's month does it (Game.nextMonth()): every component priced and bought every month on a path growing at one pace, the four fee lines priced and pai... |
| 174 | 9 | `Bare(DebtManager.Strictness s, double dialStart, double pace)` _(in RateRuleCheck.Bare)_ |  |
| 184 | 1 | `void run(int upTo, Shock shock)` _(in RateRuleCheck.Bare)_ |  |
| 186 | 32 | `void next(Shock shock)` _(in RateRuleCheck.Bare)_ |  |
| 219 | 1 | `double moved(int m)` _(in RateRuleCheck.Bare)_ |  |
| 221 | 1 | `double oldMoved(int m)` _(in RateRuleCheck.Bare)_ |  |
| 225 | 5 | `static double ruleOnTheSteadyPath(DebtManager.Strictness s)` | The rule's rate on the steady path at a strictness, at the target the bare rules hold. |
| 232 | 10 | `static double[] overBound(Bare b, int from, int to)` | The months from..to the dial moved more than that month's bound, and the worst excess over it. |
| 243 | 1 | `static String overWords(double[] over)` |  |
| 246 | 10 | `static double[] apart(Bare b, int from, int to)` | The months from..to the shadow stood more than half a RULE_STEP from the dial (the dial is the step nearest it), and the widest gap. |
| 257 | 1 | `static String apartWords(double[] apart)` |  |
| 260 | 5 | `static double drift(Bare b, int from, int to)` | The most the dial strayed from its value at `from` in the months from..to. |
| 269 | 3 | `static Shock spikeAt(int at)` | The spike: every price and fee dearer by SPIKE in the month `at`, and on the path again the month after. |
| 274 | 3 | `static Shock stepAt(int at)` | The level step: every price and fee dearer by SPIKE from the month `at` on, for good. |
| 279 | 1 | `static double risen(int m, int from)` | What every shock's price has risen by in a month: SHOCK for each of SHOCK_MONTHS months from the month `from`, then held. |

### the town's own (lines 281-349)

| line | len | member | says |
|---:|---:|---|---|
| 306 | 18 | **type** `static final class Audit` | What the money audit said of every month played through play(): the worst residual over its tolerance, and the months that broke it. |
| 311 | 12 | `void take(Game g)` _(in RateRuleCheck.Audit)_ |  |
| 326 | 4 | `static void play(Game g, Audit audit)` | One month of the clock, as the player's button makes it, audited. |
| 331 | 18 | `public static void main(String[] args) throws Exception` |  |

### 1. a one-month spike (lines 350-442)

| line | len | member | says |
|---:|---:|---|---|
| 352 | 90 | `static void sectionOne()` |  |

### 2. a food-and-energy shock (lines 443-541)

| line | len | member | says |
|---:|---:|---|---|
| 446 | 5 | `static double foodAndEnergyWeight(PriceIndex px)` | The five components' weights summed, as the basket in force weighs them. |
| 452 | 89 | `static void sectionTwo()` |  |

### 3. every strictness (lines 542-583)

| line | len | member | says |
|---:|---:|---|---|
| 547 | 36 | `static void sectionThree()` |  |

### 4. the hand-over, the first rate, the game (lines 584-808)

| line | len | member | says |
|---:|---:|---|---|
| 588 | 8 | `static void sectionFour()` |  |
| 597 | 31 | `static void theHandOver()` |  |
| 637 | 17 | `static void theMixHandedOver()` | A band's currency aim handed to the mix (the builder's own finding, ASH2): the dial the currency's aim left carries the gap's term already, and a rule that started its shadow at that dial added the term again on top, ... |
| 656 | 15 | `static void theFirstRate()` | A newly based bare index at a faster pace: before its first rate the dial is untouched, and at it the dial moves no more than the bound. |
| 681 | 47 | `static void theCoreAcrossAJoinAndARebase()` | A basket based without groceries (rent, a luxury and meals bought) with every core price held flat: the groceries come a month after the basing, join the basket a year later (PriceIndex.WEIGHT_MONTHS), and the basket ... |
| 730 | 78 | `static void theTownPlayed()` | The town the sections 4 and 5 play: stood up as CentralBankCheck's towns are, on a scratch folder, and played to a year of prices. |

### 5. the save (lines 809-948)

| line | len | member | says |
|---:|---:|---|---|
| 811 | 25 | `static void sectionFive() throws Exception` |  |
| 838 | 10 | `static void theFollowedShadowSaved()` | A save made while the rule does not hold the dial carries no shadow, so a reload starts the rule's next month from the dial, as the unbroken game does. |
| 850 | 26 | `static void theSavedRule() throws Exception` | A fresh Game on the same files loads the slot: the shadow, the dial and the core come back, and a month played on both gives the same again. |
| 878 | 8 | `static GameFiles copiedTo(String label) throws java.io.IOException` | The slot's files copied to another scratch folder, so a case can rewrite them without touching the save. |
| 888 | 30 | `static void anOldSave() throws Exception` | A save from before ASH2: no shadow, the price index's array without the core's tail. |
| 920 | 28 | `static void theBareIndexSaved()` | A bare index restored from its array, whole and less CORE_TAIL. |

### 6. the money audit (lines 949-961)

| line | len | member | says |
|---:|---:|---|---|
| 951 | 10 | `static void sectionSix()` |  |

