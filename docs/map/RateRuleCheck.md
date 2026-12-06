# RateRuleCheck.java - 1,392 lines · 54 methods · 39 constants · harnesses

`ham/citybuildersim/RateRuleCheck.java` - generated 2026-12-06 by CodeMap; line numbers are as of that run.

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
>      newly based index at its first rate; a band's currency aim handed to the mix takes off the term its dial carried and adds today's,
>      a gap that moved from 1% to 2% raising the dial by the rise whole (REV-ASH2 P1-2); groceries joining a basket based without them,
>      and a rebase, leave the core's level where it was. THE MARKET'S PATH (REV-ASH2, ASH2-A): a market prices the bank's known
>      reaction function, so while the rule holds the dial the curve's expected path is the rule's own recurrence from its shadow
>      (YieldCurve.ruledPath()); who holds it is read as it stands, so the hand taken, handed back, the autopilot off or the city
>      not letting the rule hold it moves the path at once, with no month or strike between. THE GAME: a town stood up on scratch is
>      played with the rule on the dial, and a bare DebtManager given the town's own snapshot of a month gives the town's dial and shadow
>      to the bit, and the town's expected path is the recurrence written out here, to the bit; with the hand back on the dial the shadow
>      is the dial.
> 
>   5. THE SAVE. The shadow and the core come back from a save to the bit and play on as the city they were saved from; a save from
>      before ASH2 (no shadow, the price index's array without the core's tail) starts the shadow at the dial, reads the headline until
>      the core has a year of its own, and moves the dial no more than the bound in its first month - loaded cold, or into a game already
>      playing with a shadow of its own, which then plays on as the cold load does, to the bit (REV-ASH2 P1-1). The town's hand taken
>      and handed back, each with no month between, prices the new hand's path at once and after a save and reload, to the bit.
> 
>   6. THE LEAN ON THE RULE'S PATH (ASH2-H). Expectations measures the lean against what holding the target takes; while the
>      smoothing rule holds the dial that is its path (DebtManager.holdingPath()), the shadow moved by the Standard rule's distance
>      from the bank's own, so the rule's own lag is not read as a bank that does not lean. Main read it against the whole advice,
>      which a dial closing at RULE_CLOSE a month trails for years in a lasting miss: trust fell, expected inflation rose and the
>      core sat half a point higher (AUTO2's A1, 3.36% against 2.91%). A bare sustained miss at LEAN_PACE: at Standard the path is
>      the shadow to the bit; at Loose it is the Standard advice closed by the share of the way Loose's shadow has come; the smoothed dial measured on its path keeps
>      the trust a bank on the rule's own rate keeps (it loses under LEAN_SHARE of what the whole advice's measure takes, and
>      that measure takes some: the proof can fail); a looser rule still leans less; a stricter one (Strict, Very strict) never
>      leans less than the Standard in a year's miss from neutral, which the Standard-less-own offset broke (REV-ASH2); a peg or
>      the hand gets holdingRate() itself.
>      THE GAME: the town, its dial put at neutral, at Standard under the lowest target, and handed back, strikes its lean each month
>      against the path, to the bit, and in most months the whole advice would have given another.
> 
> ... (3 more lines in the source)

**Uses:** [DebtManager](DebtManager.md) (140), [PriceIndex](PriceIndex.md) (68), [Game](Game.md) (16), [Expectations](Expectations.md) (10), [YieldCurve](YieldCurve.md) (9), [ForeignAccounts](ForeignAccounts.md) (7), [GameFiles](GameFiles.md) (6), [DataSave](DataSave.md) (4), [MoneyAudit](MoneyAudit.md) (3), [CentralBankCheck](CentralBankCheck.md) (1)

## Sections

| line | section |
|---:|---|
| 127 | · the fixtures' own figures |
| 310 | · the town's own |
| 380 | 1. a one-month spike |
| 473 | 2. a food-and-energy shock |
| 572 | 3. every strictness |
| 615 | 4. the hand-over, the first rate, the game |
| 981 | 5. the save |
| 1203 | 6. the lean on the rule's path (ASH2-H) |
| 1380 | 7. the money audit |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 113 | `RateRuleCheck.sectionCounts` | `new int [ 8 ], sectionFailed = new int [ 8 ]` |  |
| 130 | `RateRuleCheck.STEADY` | `.02` | Fixture: the pace of the steady path every bare index follows, a year's prices up this much; also the target the bare rules hold (so the steady path is on target). |
| 133 | `RateRuleCheck.G` | `Math.pow(1 + STEADY, 1.0 / 12)` | Fixture: the steady path's month, the twelfth root of a year. |
| 136 | `RateRuleCheck.SETTLED` | `PriceIndex.SETTLING_MONTHS + PriceIndex.WINDOW + 10 * DebtManager.RULE_HALF_LIFE` | Fixture: the months of steady path before the spike: the basing, a year of readings, and ten half-lives of the shadow, so the rule has settled. |
| 139 | `RateRuleCheck.S` | `SETTLED + 1` | Fixture: the first month of every shock. |
| 142 | `RateRuleCheck.AFTER` | `14` | Fixture: how far past the spike a bare index is played: the month it leaves the window and two more. |
| 145 | `RateRuleCheck.START_DIAL` | `DebtManager.NEUTRAL_RATE + 4 * DebtManager.RULE_STEP` | Fixture: where the bare rules' dial starts: four steps over the neutral rate, so the settling to the steady path is a real one. |
| 148 | `RateRuleCheck.SPIKE` | `1.05` | Fixture: every price and fee of the spike month, and of the level step. |
| 151 | `RateRuleCheck.SHOCK` | `1.02` | Fixture: a shocked price's rise a month, and the months it rises for. |
| 152 | `RateRuleCheck.SHOCK_MONTHS` | `6` |  |
| 155 | `RateRuleCheck.RENT_LAG` | `3` | Fixture: rent follows food up this many months after it. |
| 158 | `RateRuleCheck.OVER` | `12` | Fixture: how far past the shock's end the dials are compared: a year. |
| 159 | `RateRuleCheck.END` | `S + SHOCK_MONTHS - 1 + OVER` |  |
| 162 | `RateRuleCheck.FEE_RAISE` | `1.5` | Fixture: the factor every fee line is raised by in the case of the city's own fees. |
| 165 | `RateRuleCheck.FOOD_ENERGY` | `{ PriceIndex.GROCERIES, PriceIndex.MEALS, PriceIndex.PETROL, PriceIndex.LAMP_...` | Fixture: the components of food and energy, the rule's core leaves out (the fees are the sixth, SERVICES). |
| 168 | `RateRuleCheck.PRICE` | `{ 2, 100, 20, 50, 0, 5000, 1.5, 3, 40 }` | Fixture: the base prices and the monthly spends of the components in the order PriceIndex keeps them (SERVICES is read from the fee lines), and the fee lines' own. |
| 169 | `RateRuleCheck.SPEND` | `{ 1500, 3000, 800, 400, 0, 600, 500, 150, 250 }` |  |
| 170 | `RateRuleCheck.FEE` | `{ 30, 80, 2, 5 }` |  |
| 171 | `RateRuleCheck.FEE_SPEND` | `{ 120, 100, 60, 40 }` |  |
| 174 | `RateRuleCheck.MOST` | `200` | Fixture: the most months a bare index here is fed. |
| 295 | `RateRuleCheck.NONE` | `null` |  |
| 313 | `RateRuleCheck.SLOT` | `10` | The scratch slot the save is in: the assistant's slot in a scratch folder, never the player's 1-9. |
| 316 | `RateRuleCheck.MOST_MONTHS` | `60` | The most months the town is played for a condition (a year of prices, a shadow apart from the dial). |
| 319 | `RateRuleCheck.RULED_MONTHS` | `18, HAND_MONTHS = 3` | Months the town is played with the rule on the dial, and with the player's hand on it. |
| 322 | `RateRuleCheck.OFF_RULE` | `8 * DebtManager.RULE_STEP` | Fixture: how far over the rule's rate the dial is put by hand before the rule takes it, so the rule has the whole gap to close. |
| 325 | `RateRuleCheck.TOWN_TARGET` | `.03` | Fixture: the target and strictness the town's rule is set to, so the snapshot carries something besides the defaults. |
| 326 | `RateRuleCheck.TOWN_STRICTNESS` | `DebtManager.Strictness.STRICT` |  |
| 332 | `RateRuleCheck.townAudit` | `new Audit(), reloadedAudit = new Audit()` |  |
| 575 | `RateRuleCheck.CONSTANT` | `.06` | Fixture: the constant inflation the strictness cases hold the rule at. |
| 617 | `RateRuleCheck.HAND_DIAL` | `.06, STALE_SHADOW =.12, ELSEWHERE =.08` |  |
| 662 | `RateRuleCheck.OLD_TERM` | `.01, MIX_TERM =.02` | The currency's term in the dial the band's currency aim leaves, and the term the mix adds the month after: the gap moved, so the term doubled (REV-ASH2 P1-2's case). |
| 698 | `RateRuleCheck.PATH_MONTHS` | `24` | The months of the expected path the town's and the bare manager's are compared on: two years, the rule's half-life more than twice. |
| 735 | `RateRuleCheck.STRUCK_NOW` | `STEADY +.03` | The struck figures the path's part strikes: inflation over the target, so the rule's path moves, expected to settle on it. |
| 821 | `RateRuleCheck.MEAL_RISE` | `1.004, SHELF_RISE = 1.003, FLAT_RENT = 100, FLAT_LUXURY = 50, MEAL_BASE = 20,...` | Fixture: rent and luxury held flat, meals dearer a month, groceries from the month after the basing at their own rise. |
| 822 | `RateRuleCheck.RENT_SPEND` | `3000, LUXURY_SPEND = 400, MEAL_SPEND = 800, SHELF_SPEND = 1500` |  |
| 1206 | `RateRuleCheck.LEAN_PACE` | `.06` | Fixture: the pace of the sustained miss: a year's prices up this much while the bare rules hold STEADY, four points over. |
| 1209 | `RateRuleCheck.LEAN_SHARE` | `.1` | The most of the trust main's measure takes from the smoothed rule's dial that the measure on the rule's path may take: a tenth. |
| 1212 | `RateRuleCheck.LEAN_MONTHS` | `12` | Months the town is played with the rule closing from the neutral rate on a target under its inflation. |
| 1215 | `RateRuleCheck.LEAN_YEAR` | `12` | Fixture: the months of the stricter rules' miss from neutral: a year. |

## Fields (state)

| line | field | says |
|---:|---|---|
| 81 | `static int fails` |  |
| 82 | `static PrintStream out` |  |
| 83 | `static PrintStream quiet` |  |
| 185 | `final PriceIndex px` |  |
| 186 | `final DebtManager dm` |  |
| 187 | `final double step` |  |
| 188 | `int month, firstRate` |  |
| 190 | `boolean wholeRule, headlineRule` | The proof can fail: the old rule (the dial set whole to the rule's rate each month) in place of the smoothing one, and the rule reading the headline's year in place of the core's. |
| 191 | `final double[] headline` |  |
| 192 | `final double[] dial` |  |
| 193 | `final double[] index` |  |
| 328 | `static GameFiles files` |  |
| 329 | `static Game town` |  |
| 331 | `static double savedDial, savedShadow, savedHeadline` | What the town stood at when section 5 saved it: the dial, the shadow and the headline's year. |
| 336 | `int months, missing, broken` |  |
| 337 | `double worst` |  |
| 338 | `String first` |  |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 79 | 1314 | **type** `public class RateRuleCheck` | The rate rule smooths through the world's shadow and steps, and reads the core: less food, energy and the city's own fees (ASH2). |
| 85 | 1 | `static void check(String label, boolean ok)` |  |
| 87 | 6 | `static void check(String label, boolean ok, String detail)` |  |
| 95 | 3 | `static void near(String label, double actual, double expected, double tol)` | A figure against the harness's own, to an absolute tolerance. |
| 99 | 5 | `static void quietly(Runnable r)` |  |
| 105 | 1 | `static boolean bits(double a, double b)` |  |
| 107 | 5 | `static double[] filled(int n, double value)` |  |
| 115 | 5 | `static void section(int n, String title)` |  |
| 121 | 5 | `static void endSection(int n)` |  |

### the fixtures' own figures (lines 127-309)

| line | len | member | says |
|---:|---:|---|---|
| 177 | 1 | **type** `interface Shock` | What a shock does to the steady path in a month: the factors on each component's price and on each fee line's, both filled with 1 before it is called. |
| 177 | 1 | `void at(int month, double[] component, double[] fee)` _(in RateRuleCheck.Shock)_ |  |
| 184 | 61 | **type** `static final class Bare` | A bare PriceIndex and a bare DebtManager the rule runs on, as the town's month does it (Game.nextMonth()): every component priced and bought every month on a path growing at one pace, the four fee lines priced and pai... |
| 195 | 9 | `Bare(DebtManager.Strictness s, double dialStart, double pace)` _(in RateRuleCheck.Bare)_ |  |
| 205 | 1 | `void run(int upTo, Shock shock)` _(in RateRuleCheck.Bare)_ |  |
| 207 | 33 | `void next(Shock shock)` _(in RateRuleCheck.Bare)_ |  |
| 241 | 1 | `double moved(int m)` _(in RateRuleCheck.Bare)_ |  |
| 243 | 1 | `double oldMoved(int m)` _(in RateRuleCheck.Bare)_ |  |
| 251 | 1 | `static void heldNeutral(DebtManager d)` | The bare rules' neutral put back at NEUTRAL_RATE after each rule's month (ASH2-N): these sections prove the smoothing, whose closed forms are struck against a rule that holds still, so the rule they close on runs on t... |
| 254 | 5 | `static double ruleOnTheSteadyPath(DebtManager.Strictness s)` | The rule's rate on the steady path at a strictness, at the target the bare rules hold. |
| 261 | 10 | `static double[] overBound(Bare b, int from, int to)` | The months from..to the dial moved more than that month's bound, and the worst excess over it. |
| 272 | 1 | `static String overWords(double[] over)` |  |
| 275 | 10 | `static double[] apart(Bare b, int from, int to)` | The months from..to the shadow stood more than half a RULE_STEP from the dial (the dial is the step nearest it), and the widest gap. |
| 286 | 1 | `static String apartWords(double[] apart)` |  |
| 289 | 5 | `static double drift(Bare b, int from, int to)` | The most the dial strayed from its value at `from` in the months from..to. |
| 298 | 3 | `static Shock spikeAt(int at)` | The spike: every price and fee dearer by SPIKE in the month `at`, and on the path again the month after. |
| 303 | 3 | `static Shock stepAt(int at)` | The level step: every price and fee dearer by SPIKE from the month `at` on, for good. |
| 308 | 1 | `static double risen(int m, int from)` | What every shock's price has risen by in a month: SHOCK for each of SHOCK_MONTHS months from the month `from`, then held. |

### the town's own (lines 310-379)

| line | len | member | says |
|---:|---:|---|---|
| 335 | 18 | **type** `static final class Audit` | What the money audit said of every month played through play(): the worst residual over its tolerance, and the months that broke it. |
| 340 | 12 | `void take(Game g)` _(in RateRuleCheck.Audit)_ |  |
| 355 | 4 | `static void play(Game g, Audit audit)` | One month of the clock, as the player's button makes it, audited. |
| 360 | 19 | `public static void main(String[] args) throws Exception` |  |

### 1. a one-month spike (lines 380-472)

| line | len | member | says |
|---:|---:|---|---|
| 382 | 90 | `static void sectionOne()` |  |

### 2. a food-and-energy shock (lines 473-571)

| line | len | member | says |
|---:|---:|---|---|
| 476 | 5 | `static double foodAndEnergyWeight(PriceIndex px)` | The five components' weights summed, as the basket in force weighs them. |
| 482 | 89 | `static void sectionTwo()` |  |

### 3. every strictness (lines 572-614)

| line | len | member | says |
|---:|---:|---|---|
| 577 | 37 | `static void sectionThree()` |  |

### 4. the hand-over, the first rate, the game (lines 615-980)

| line | len | member | says |
|---:|---:|---|---|
| 619 | 9 | `static void sectionFour()` |  |
| 629 | 31 | `static void theHandOver()` |  |
| 671 | 25 | `static void theMixHandedOver()` | A band's currency aim handed to the mix (the builder's own finding, ASH2, and REV-ASH2 P1-2): the dial the currency's aim left carries the gap's term of its month, and the mix adds the term of its own. |
| 701 | 11 | `static double[] recurrence(DebtManager d, double floor, double shadow, double now, double settle)` | The expected dial t months on, the rule's recurrence written out (REV-ASH2, ASH2-A): the shadow s closes RULE_CLOSE of its gap a month on the rule at the inflation expected, and what stood over it closes at DRIFT_MONTHS. |
| 714 | 4 | `static String apart(double[] path, double[] rec)` | The first PATH_MONTHS + 1 months of a path equal the recurrence's, to the bit; the first month apart, or null. |
| 720 | 5 | `static double widest(double[] a, double[] b)` | The largest gap between two paths over their first PATH_MONTHS months. |
| 727 | 6 | `static double[] curvePath(DebtManager d)` | The curve's path read out month by month (the floor's path, DebtManager.curve()). |
| 745 | 57 | `static void theRuledPath()` | THE MARKET PRICES THE RULE (REV-ASH2, ASH2-A; Broadbent, Bank of England, 2022: a market prices the bank's known reaction function). |
| 804 | 15 | `static void theFirstRate()` | A newly based bare index at a faster pace: before its first rate the dial is untouched, and at it the dial moves no more than the bound. |
| 829 | 47 | `static void theCoreAcrossAJoinAndARebase()` | A basket based without groceries (rent, a luxury and meals bought) with every core price held flat: the groceries come a month after the basing, join the basket a year later (PriceIndex.WEIGHT_MONTHS), and the basket ... |
| 878 | 102 | `static void theTownPlayed()` | The town the sections 4 and 5 play: stood up as CentralBankCheck's towns are, on a scratch folder, and played to a year of prices. |

### 5. the save (lines 981-1202)

| line | len | member | says |
|---:|---:|---|---|
| 983 | 26 | `static void sectionFive() throws Exception` |  |
| 1015 | 21 | `static void theFollowedShadowSaved()` | A save made while the rule does not hold the dial carries the shadow that month left, the dial less the currency's term in it, so a reload's next ruled month starts where the unbroken game's does; one made after a han... |
| 1038 | 26 | `static void theSavedRule() throws Exception` | A fresh Game on the same files loads the slot: the shadow, the dial and the core come back, and a month played on both gives the same again. |
| 1066 | 7 | `static Game savedAndLoaded(String label) throws Exception` | The town saved to the slot as it stands and loaded on a fresh game on the same files. |
| 1080 | 28 | `static void theHandChangedAndSaved() throws Exception` | REV-ASH2's second look: who holds the dial, changed in the town with no month and no strike between, and across a save and reload. |
| 1110 | 8 | `static GameFiles copiedTo(String label) throws java.io.IOException` | The slot's files copied to another scratch folder, so a case can rewrite them without touching the save. |
| 1120 | 52 | `static void anOldSave() throws Exception` | A save from before ASH2: no shadow, the price index's array without the core's tail. |
| 1174 | 28 | `static void theBareIndexSaved()` | A bare index restored from its array, whole and less CORE_TAIL. |

### 6. the lean on the rule's path (ASH2-H) (lines 1203-1379)

| line | len | member | says |
|---:|---:|---|---|
| 1218 | 6 | `static double leanOf(double smoothed, double target, double policy, double neutral, double rule)` | The lean as Expectations.takeMonth() strikes it, written out: how far from neutral toward `rule` the rate stands when the advice fights the miss. |
| 1226 | 5 | `static Bare missing(DebtManager.Strictness s)` | A bare index on the LEAN_PACE path with the rule taking the dial from the neutral rate at its first rate, the city letting it hold the dial once there is a year of prices (as Game's rule source does). |
| 1232 | 147 | `static void sectionSix()` |  |

### 7. the money audit (lines 1380-1392)

| line | len | member | says |
|---:|---:|---|---|
| 1382 | 10 | `static void sectionSeven()` |  |

