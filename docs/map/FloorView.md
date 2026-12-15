# FloorView.java - 517 lines · 89 methods · 10 constants · model

`ham/citybuildersim/FloorView.java` - generated 2026-12-15 by CodeMap; line numbers are as of that run.

> What the Policy tab's minimum-wage page draws (WS1): the floor against the going rate and the unskilled wage, against the average wage and the world's
> nations, what a full-time floor job pays for, who is paid it or near it, the tie, the move a staged floor makes, every job's target at the two floors,
> the joined market, and the words that go beside them. A read of the city at one moment and a staged floor; nothing kept, nothing booked, no JavaFX.
> 
> WHY (WS1; docs/studies/spec-wages.md 3.6). The page's rule is the screens' rule - every figure through a public model getter, never recomputed in the
> screen - and the page needs a dozen figures that no one getter holds: the floor's share of the going rate and of the average wage, the cover of a
> floor job, the workers a staged floor lifts and what they are paid at the two targets, the nations the gauge is drawn against. They are made once, here,
> where a harness (PolicyPreviewCheck) can hold each to a hand sum of the model's own getters, and the screen only paints them. The words take the
> screen's money writer as an argument, so the model makes no "$" of its own and one writer serves the whole page.
> 
> A NUMBER THAT HAS NO MEANING IS NaN, NOT 0: a share of an average nobody is paid, a share of a going rate of nothing, an average pay of no workers.
> The screen writes NaN as a dash (Formats), and a 0 would be read as a fact.

**Uses:** [LabourMarket](LabourMarket.md) (17), [PolicyPreview](PolicyPreview.md) (11), [WageBand](WageBand.md) (8), [JobType](JobType.md) (5), [Formats](Formats.md) (2), [Game](Game.md) (2), [WorldMeasures](WorldMeasures.md) (2), [PopulationManager](PopulationManager.md) (1), [HouseholdAccounts](HouseholdAccounts.md) (1)

**Used by (4):** [PolicyBench](PolicyBench.md), [PolicyPagesCheck](PolicyPagesCheck.md), [PolicyPreviewCheck](PolicyPreviewCheck.md), [PolicyScreen](PolicyScreen.md)

## Sections

| line | section |
|---:|---|
| 239 | AGAINST THE GOING RATE |
| 289 | AGAINST THE AVERAGE WAGE, AND THE NATIONS |
| 316 | WHAT A FULL-TIME FLOOR JOB PAYS FOR |
| 337 | WHO IS NEAR IT |
| 381 | THE TIE |
| 392 | THE PREVIEW: THE FLOOR'S OWN MOVE |
| 447 | PER JOB, AND THE JOINED MARKET |
| 460 | THE WORDS |

## Enum constants

| line | constant | says |
|---:|---|---|
| 48 | `FloorView.Zone.NEVER` |  |
| 48 | `FloorView.Zone.GLUT` |  |
| 48 | `FloorView.Zone.ALWAYS` |  |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 27 | `FloorView.GAUGE_TOP` | `1.5` | The right end of the gauge against the going rate: 1.5 times it, over the floor a player would ever mean to set. |
| 30 | `FloorView.NEVER_UNDER` | `LabourMarket.MIN_MULTIPLE` | Under this share of the going rate the floor never binds: the market alone stops at it (LabourMarket.MIN_MULTIPLE). |
| 33 | `FloorView.ALWAYS_OVER` | `1.0` | Over this share of the going rate the floor binds even when hands are short: the going rate is what the market pays at exactly enough workers. |
| 36 | `FloorView.BAND_LOW_PERCENTILE` | `.10` | The nation at this percentile (nearest rank, counted from the lowest ratio) is the bottom of the middle band of nations. |
| 39 | `FloorView.BAND_HIGH_PERCENTILE` | `.90` | The nation at this percentile (nearest rank) is the top of the middle band of nations. |
| 42 | `FloorView.CANADA` | `"CAN"` | The world file's id for Canada, the nation the page names beside the lowest and the highest. |
| 45 | `FloorView.NO_POSTS_WORDS` | `"no posts here"` | What a job's row says when the city has no posts of it. |
| 64 | `FloorView.FORMAT` | `Formats.INSTANCE` |  |
| 365 | `FloorView.PAID_LIMIT` | `"paid up to " + Math.round(LabourMarket.PINNED_TOLERANCE * 100) + "% above th...` | Whom paidTotal() counts, in words (REV-WGB1), the one limit the tile, the sentence under the knob and the line under the tiles all say. |
| 368 | `FloorView.NEAR_LIMIT` | `"paid more than " + Math.round(LabourMarket.PINNED_TOLERANCE * 100) + "% and ...` | ...and whom nearTotal() counts (LabourMarket.isNearTheFloor()): the band past that limit. |

## Fields (state)

| line | field | says |
|---:|---|---|
| 66 | `private final WageBand lowestBand` |  |
| 68 | `private final double stagedFloor` |  |
| 71 | `private final double goingRate, floor, staged, unskilledWage, held, heldNow` | Against the going rate. |
| 72 | `private final double floorOverGoing, stagedOverGoing, unskilledOverGoing` |  |
| 75 | `private final double averageWage, floorOverAverage, stagedOverAverage, heldNowOverAverage, lowBandsShare` | Against the average wage, the nations. |
| 76 | `private final List<Nation> nations` |  |
| 77 | `private final Nation lowestNation, highestNation, canada, bandLow, bandHigh` |  |
| 78 | `private final int nationsInBand` |  |
| 81 | `private final double payslipShare, takeHome, rent, food, fees, costSum, left, cover` | What a full-time floor job pays for. |
| 84 | `private final double[] paid, near` | Who is near it. |
| 85 | `private final double paidTotal, nearTotal, postsFilled, everyoneElse` |  |
| 88 | `private final LabourMarket.FloorTie tie` | The tie. |
| 89 | `private final double tieShare, enteringShare` |  |
| 92 | `private final double lifted, liftedShare, liftedPayNow, liftedPayThen, payrollNow, payrollThen, payrollMove` | The preview, the floor's own move only. |
| 95 | `private final double liftedNext, liftedNextShare, liftedPayToday, liftedPayNext, payrollNextNow, payrollNex...` | ...and its hold next month (WGB1). |
| 96 | `private final double floorNextNow, floorNextThen, passingNext, passingPay, fallingNext, fallingShare, stage...` |  |
| 99 | `private final List<JobRow> jobs` | Per job, and the joined market. |
| 100 | `private final boolean joined` |  |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 24 | 494 | **type** `public final class FloorView` | What the Policy tab's minimum-wage page draws (WS1): the floor against the going rate and the unskilled wage, against the average wage and the world's nations, what a full-time floor job pays for, who is paid it or ne... |
| 48 | 1 | **type** `public enum Zone` | Where a floor sits against the going rate: it never binds, binds only while hands are plentiful, or binds always. |
| 51 | 1 | **type** `public record Nation(String id, String name, double kaitz)` | A nation with a minimum-wage-to-average-wage figure in the world file (key "kaitz"). |
| 54 | 1 | **type** `public record JobRow(JobType job, long posts, double filled, double wage, double targetNow, double targetSt...` | One job type's row: its posts and fill, its wage, its target at the floor in force and at the staged floor, whether the staged floor moves it. |
| 57 | 6 | `public static Zone zoneOf(double shareOfGoingRate)` | The zone a share of the going rate falls in: under NEVER_UNDER never, over ALWAYS_OVER always, else GLUT; null when the share is not a number. |
| 103 | 3 | `public static FloorView of(Game g, double stagedFloor)` | The page's figures for a city and a staged real floor, in founding money as the dial holds it (the floor in force, LabourMarket.getMinimumWage(), when nothing is staged). |
| 107 | 121 | `private FloorView(Game g, double stagedFloor)` |  |
| 230 | 3 | `private static double over(double a, double b)` | a over b, NaN when b is not a positive finite number. |
| 235 | 3 | `private static int nearestRank(double p, int n)` | The 1-based rank of the nearest-rank percentile p among n: ceil(p x n), at least 1 (a hair under it, so an exact product does not round up). |

### AGAINST THE GOING RATE (lines 239-288)

| line | len | member | says |
|---:|---:|---|---|
| 244 | 1 | `public double stagedFloor()` | The staged floor as the dial holds it: real, in founding money. |
| 246 | 1 | `public double goingRate()` | The going rate in today's money: LabourMarket.cashGoingRate(). |
| 248 | 1 | `public double floor()` | The floor in force in today's money: LabourMarket.cashMinimumWage(). |
| 250 | 1 | `public double staged()` | The staged floor in today's money, the dial's reading: LabourMarket.cashAt(stagedFloor). |
| 255 | 1 | `public double held()` | The floor the staged dial holds, in today's money (REV-WGB1): LabourMarket.cashAt(PolicyPreview.floorCappedAt()). |
| 261 | 1 | `public boolean nextUnchanged()` | Whether the staged dial and the floor in force give the same floor next month (REV-WGB1): under the tie to the average wage, two settings past 70% of the average; then nobody's pay moves and the card says unchanged. |
| 263 | 1 | `public double heldNow()` | ...and the floor in force as the tie holds it next month (cashAt(floorCappedAt()) at the floor in force); floor() exactly under the other ties. |
| 265 | 1 | `public double unskilledWage()` | What the unskilled job is paid now: the lowest band's job, LabourMarket.getWage(NO_DIPLOMA). |
| 267 | 1 | `public double floorOverGoing()` | The floor over the going rate; NaN when the going rate is nothing. |
| 269 | 1 | `public double stagedOverGoing()` | The floor the staged dial holds over the going rate (held()). |
| 271 | 1 | `public double unskilledOverGoing()` | The unskilled wage over the going rate. |
| 273 | 1 | `public Zone floorZone()` | The zone the floor in force falls in; null when its share is not a number. |
| 275 | 1 | `public Zone stagedZone()` | The zone the floor the staged dial holds falls in. |
| 278 | 1 | `public double heldNowOverGoing()` | The floor the month strikes from the floor in force (heldNow()) over the going rate, and its zone (REV-WGB1: under the tie, after Apply, not the setting's). |
| 281 | 1 | `public Zone heldNowZone()` | ...its zone. |
| 284 | 1 | `public double heldNowOverAverage()` | ...over the average wage; NaN with nobody employed. |
| 287 | 1 | `public Zone zoneAt(double cash)` | The zone a figure in today's money stands in, by its share of the going rate (zoneOf(): the one boundary, equality in the glut). |

### AGAINST THE AVERAGE WAGE, AND THE NATIONS (lines 289-315)

| line | len | member | says |
|---:|---:|---|---|
| 294 | 1 | `public double averageWage()` | The average wage: PopulationManager.getAverageWage(), the wage bill over the posts filled (the Rankings'); 0 with nobody employed. |
| 296 | 1 | `public double floorOverAverage()` | The floor's share of the average wage; NaN with nobody employed. |
| 298 | 1 | `public double stagedOverAverage()` | The share of the average wage the staged dial holds the floor at (held(): under the tie, within its bounds); NaN with nobody employed. |
| 300 | 1 | `public double lowBandsShare()` | The share of the posts filled that are in the two lowest wage bands (why a city reads high against the average wage); NaN with none filled. |
| 302 | 1 | `public List<Nation> nations()` | The world file's nations with a minimum-wage-to-average-wage figure, lowest first. |
| 304 | 1 | `public Nation lowestNation()` | The nation with the lowest ratio; null with none. |
| 306 | 1 | `public Nation highestNation()` | The nation with the highest ratio; null with none. |
| 308 | 1 | `public Nation canada()` | Canada (CANADA); null when the file has no ratio for it. |
| 310 | 1 | `public Nation bandLow()` | The nation at BAND_LOW_PERCENTILE: the bottom of the middle band; null with no nations. |
| 312 | 1 | `public Nation bandHigh()` | The nation at BAND_HIGH_PERCENTILE: the top of the middle band; null with no nations. |
| 314 | 1 | `public int nationsInBand()` | How many nations have a ratio inside the middle band, its two ends included. |

### WHAT A FULL-TIME FLOOR JOB PAYS FOR (lines 316-336)

| line | len | member | says |
|---:|---:|---|---|
| 321 | 1 | `public double payslipShare()` | The share of a lowest-band payslip that does not reach the worker (TaxPolicy.payslipShare()). |
| 323 | 1 | `public double takeHome()` | The floor less the payslip's share. |
| 325 | 1 | `public double rent()` | A home's rent: HouseholdAccounts.rentPerHousehold(). |
| 327 | 1 | `public double food()` | A person's basket: HouseholdAccounts.shoppingPerHead(). |
| 329 | 1 | `public double fees()` | A person's fees: HouseholdAccounts.feesPerHead(). |
| 331 | 1 | `public double costSum()` | Rent, food and fees: what living alone costs (HouseholdAccounts.costOfLivingAlone()). |
| 333 | 1 | `public double left()` | What is left of the take-home after them; negative when the floor does not carry a person. |
| 335 | 1 | `public double cover()` | The take-home over what living alone costs: PolicyPreview.floorJobCover(). |

### WHO IS NEAR IT (lines 337-380)

| line | len | member | says |
|---:|---:|---|---|
| 342 | 1 | `public double paid(WageBand band)` | The posts filled that the floor is what pays, in this band (PopulationManager.workersPaidTheFloor()). |
| 344 | 1 | `public double near(WageBand band)` | The posts filled that are paid a little over the floor, in this band (PopulationManager.workersNearTheFloor()). |
| 346 | 1 | `public double atOrNear(WageBand band)` | The posts filled in this band that are paid the floor or a little over it: paid(band) and near(band) together. |
| 348 | 1 | `public double paidTotal()` | The posts filled that the floor is what pays, in every band. |
| 350 | 1 | `public double nearTotal()` | The posts filled that are paid a little over it, in every band. |
| 352 | 1 | `public double postsFilled()` | The posts filled, unrounded: posts times fill rate over every job, as PopulationManager.getJobsFilled() counts them. |
| 354 | 1 | `public double everyoneElse()` | The posts filled that are neither paid the floor nor near it. |
| 356 | 1 | `public double paidShare()` | The posts paid the floor over the posts filled; NaN with none filled. |
| 362 | 1 | `public double paidUpTo()` | The most a worker paidTotal() counts is paid (REV-WGB1): the floor in force as set times 1 + PINNED_TOLERANCE, LabourMarket.isPaidTheFloor()'s rule. |
| 372 | 1 | `public double overGoing(double cash)` | A figure in today's money over the going rate; NaN when the going rate is not a positive number (REV-WGB1: the page compares a setting's with next month's). |
| 375 | 1 | `public double overAverage(double cash)` | ...over the average wage; NaN with nobody employed. |
| 377 | 1 | `public double nearShare()` | The posts paid a little over the floor, over the posts filled; NaN with none filled. |
| 379 | 1 | `public double everyoneElseShare()` | The posts neither paid the floor nor near it, over the posts filled; NaN with none filled. |

### THE TIE (lines 381-391)

| line | len | member | says |
|---:|---:|---|---|
| 386 | 1 | `public LabourMarket.FloorTie tie()` | What the floor keeps pace with now. |
| 388 | 1 | `public double tieShare()` | The share of the average wage the tie asks (kept, unused, under another tie). |
| 390 | 1 | `public double enteringShare()` | The share choosing the average wage now would hold: the floor's share of it, held to the tie's range; the default share with nobody employed. |

### THE PREVIEW: THE FLOOR'S OWN MOVE (lines 392-446)

| line | len | member | says |
|---:|---:|---|---|
| 397 | 1 | `public double lifted()` | The posts filled in the jobs the staged floor moves (PolicyPreview.floorMoveAt()). |
| 399 | 1 | `public double liftedShare()` | Those workers over the posts filled; NaN with none filled. |
| 401 | 1 | `public double liftedPayNow()` | Their average monthly pay at the floor in force; NaN with none lifted. |
| 403 | 1 | `public double liftedPayThen()` | Their average monthly pay at the staged floor; NaN with none lifted. |
| 405 | 1 | `public double payrollNow()` | The city's wage bill a month at every job's target at the floor in force, the posts filled (FloorMove.billNow()). |
| 407 | 1 | `public double payrollThen()` | ...and at every job's target at the staged floor, once wages have walked there (FloorMove.billThen()). |
| 409 | 1 | `public double payrollMove()` | The city's wage bill a month once wages have walked to the staged floor, less what it is at the floor in force. |
| 415 | 1 | `public double liftedNext()` | Today's group (REV-WGB1): for a raised floor the posts filled paid under it today, as the month strikes it (floorNextThen()), whatever their wages do next month; for a lowered one the posts filled paid less next month... |
| 417 | 1 | `public double liftedNextShare()` | Those workers over the posts filled; NaN with none filled. |
| 419 | 1 | `public double liftedPayToday()` | Their average monthly pay today; NaN with none in the group. |
| 421 | 1 | `public double liftedPayNext()` | Their average monthly pay next month at the staged floor; NaN with none in the group. |
| 423 | 1 | `public double payrollNextNow()` | The city's wage bill next month at the floor in force, the posts filled (FloorHold.billNow()). |
| 425 | 1 | `public double payrollNextThen()` | ...and at the staged floor (FloorHold.billThen()). |
| 427 | 1 | `public double liftedAnyway()` | The posts filled among those a raised floor raises to it next month whose own targets are over it: rising there anyway (FloorHold.anyway()). |
| 429 | 1 | `public double anywayTarget()` | Their average target, the same at both floors; NaN with none. |
| 431 | 1 | `public double floorNextNow()` | The floor in today's money next month at the floor in force, as the month strikes it (PolicyPreview.floorNextAt(): the tie to the average wage). |
| 433 | 1 | `public double floorNextThen()` | ...and with the staged floor set today: under the tie it can differ from staged() (a share held at MAX_TIE_SHARE). |
| 435 | 1 | `public boolean raisedNext()` | Whether the staged floor, as the month strikes it, is over the floor in force's next month (the rows read "under the new floor today"). |
| 437 | 1 | `public double passingNext()` | The posts filled in today's group whose wages pass the raised floor next month on their own (FloorHold.passing()). |
| 439 | 1 | `public double passingPay()` | Their average pay next month, the same at both floors; NaN with none. |
| 441 | 1 | `public double fallingNext()` | The posts filled paid over the raised floor today whose wages fall under it next month, so it holds them at it (FloorHold.falling()). |
| 443 | 1 | `public double fallingShare()` | Those workers over the posts filled; NaN with none filled. |
| 445 | 1 | `public double ofFilled(double count)` | A count of people over the posts filled (REV-WGB1: each row's count with its own share, so a row reading 0 before reads 0, not the share after); NaN with none filled. |

### PER JOB, AND THE JOINED MARKET (lines 447-459)

| line | len | member | says |
|---:|---:|---|---|
| 452 | 1 | `public List<JobRow> jobs()` | Every job type's row, in JobType order. |
| 454 | 1 | `public JobRow job(JobType job)` | One job type's row. |
| 456 | 1 | `public boolean joined()` | Whether diploma holders fill the unskilled posts: the lowest band filled as one market with the band above it (BandFill.joinedAbove()). |
| 458 | 1 | `public double joinedWage()` | The wage the two bands share when they are one market (the unskilled wage); NaN when they are not. |

### THE WORDS (lines 460-517)

| line | len | member | says |
|---:|---:|---|---|
| 468 | 5 | `public String holdsWords(DoubleFunction<String> money)` | Whom paidTotal() counts, exactly (REV-WGB1): the workers paid up to PINNED_TOLERANCE above the floor in force as set (PAID_LIMIT, paidUpTo()), not those paid the floor itself; or that nobody is, and what unskilled wor... |
| 479 | 13 | `public String anywayWords(DoubleFunction<String> money)` | What today's group under a raised floor was doing without it (WGB1, REV-WGB1), one line: those whose wages pass it next month on their own (the same pay at either floor), and those it raises whose own targets are over... |
| 497 | 6 | `public String tieWords(DoubleFunction<String> money)` | That the tie to the average wage strikes the staged floor at another figure next month (REV-WGB1): a floor staged at the average wage holds the share at MAX_TIE_SHARE, and the month sets the floor at that share of the... |
| 505 | 5 | `public String joinedWords(DoubleFunction<String> money)` | That diploma holders fill the unskilled posts, so both bands pay the one wage; null when the bands are not one market. |
| 512 | 5 | `public String readsHighWords()` | Why the gauge against the average wage reads high, when it does (the floor's share of it is over the middle band's top); null otherwise. |

