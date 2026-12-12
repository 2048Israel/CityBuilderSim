# MonetaryCheck.java - 2,011 lines · 51 methods · 15 constants · harnesses

`ham/citybuildersim/MonetaryCheck.java` - generated 2026-12-12 by CodeMap; line numbers are as of that run.

> Money: what a basket costs, what the world charges, and what the rate does.
> 
> WHAT IS ACTUALLY BEING ASKED
> 
>   1. Does the price index measure what households BUY, on a basket fixed at a
>      base period? A CPI that re-weights as spending shifts shows no inflation
>      for a family that switched to cheaper food while eating worse.
>      Nine components use actual trailing reference spending,
>      struck again every REBASE_MONTHS and chained, so neither the level nor
>      the year's rate jumps at a link - and since 0.7.45 each component's own
>      level runs through it too.
> 
>   2. Do prices RATION? A shop that can meet a fifth of demand and charges
>      cost-plus is not a shop, it is a queue - and a model with no demand-pull
>      channel gives a policy rate nothing to cool. Since 0.7.43 the shelf aims
>      at the price that clears, between its floor and CLEARING_CAP over it,
>      and moves CLEAR_SPEED of the way there a month.
> 
>   3. Is the world a real place? Its own inflation is the one price shock the
>      player cannot cause and cannot stop.
> 
>   4. And does the rate DO anything - to credit, to the currency, and to the
>      city that has to live with it? And since 0.7.4, does the rule aim
>      where the player's target says, and only move its intercept?
> 
>   5. Does all of it hold in a real city, and survive a reload? (FS10: a city
>      played 132 months for the identity; its three premises - the basket
>      based, the world's prices moved, the currency off its bounds - set on
>      it by PriceIndex.restore(), WorldEconomy.shockLevel() and pinRate().)
> 
>   6. Does the rate lower inflation overall, while higher financing costs
>      can delay housing starts and raise the same class's rents later?
>      Require a point of pooled headline disinflation across the declared
>      towns. In the original founding, keep the positive headline effect
>      and the point on its common basket at the observed grocery floors;
>      an adverse scarcity offset must name actual physical shortages.
>      Measure the policy slope and the timing of
>      the paired estimate across the fixed world-path sample, rather than make
>      a local supply inversion a universal adjacent-rate law. Across that
>      sample, require the non-shelter sign and shortage attribution below,
>      and the saving return reaching each live plan.
>      Jerus,
>      2026-11-23: "sometimes its as simple as check reality"; sources and
>      the revised laws' evidence is in docs/queue/RES3-notes.md and
>      docs/queue/CBK3-notes.md.
>      (FS10, MQ1: the D$ held by ForeignAccounts.pinRate() from month 25,
>      so a month's delay in the hand cannot move the currency the rows
>      ride on; read over three whole calendar years, months 49 to 84, the
>      world market's yearly solves in the same months of every run; the
>      builders' crews and the month's delay, in each year and over the
>      three, asserted hard, not waited for.)

**Uses:** [PriceIndex](PriceIndex.md) (97), [Game](Game.md) (26), [DebtManager](DebtManager.md) (24), [ForeignAccounts](ForeignAccounts.md) (18), [Retail](Retail.md) (17), [HousingInventory](HousingInventory.md) (12), [LongPlaytest](LongPlaytest.md) (12), [CityCalendar](CityCalendar.md) (11), [Founding](Founding.md) (8), [GameFiles](GameFiles.md) (7), [WorldEconomy](WorldEconomy.md) (6), [PriceLevel](PriceLevel.md) (5), [BuildingsTemplate](BuildingsTemplate.md) (3), [Investor](Investor.md) (1), [Good](Good.md) (1), [Sector](Sector.md) (1), [GoodsMarket](GoodsMarket.md) (1), [BuildingManager](BuildingManager.md) (1), [TempDirs](TempDirs.md) (1), [CpiCoverageFinding](CpiCoverageFinding.md) (1), [HousingMarket](HousingMarket.md) (1), [HousingChoice](HousingChoice.md) (1), [Sectors](Sectors.md) (1), [WorldMarket](WorldMarket.md) (1), [Bank](Bank.md) (1)

**Used by (3):** [CurveCheck](CurveCheck.md), [ExpectationsCheck](ExpectationsCheck.md), [HouseholdCheck](HouseholdCheck.md)

## Sections

| line | section |
|---:|---|
| 313 | · 1. the basket |
| 337 | · · the high and low water marks |
| 389 | · · nine components, the year's weights, chained (0.7.43) |
| 545 | · 2. prices ration |
| 586 | · 3. the world is a real place |
| 619 | · 4. and the rate does something |
| 747 | · 5. in a city, and across a reload |
| 874 | 6. INFLATION FALLS WITH THE RATE (asserted since 0.7.3; measured |
| 1727 | ANNUAL TIMING: MEASURED SUPPLY AND PRICES (LQ2) |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 64 | `MonetaryCheck.POLICY_SEEDS` | `java.util.stream.LongStream.range(16, 32).toArray()` | Independent validation paths; timing limits were calibrated on the default town and paths 0-15. |
| 997 | `MonetaryCheck.HELD_RATES` | `{.03,.10,.20,.40 }` | The policy rates the one founding is held at, from month 25: the three of the baseline, and since 0.7.2 a fourth at 40% - past the old stop of the dial (25% until 0.7.2), the uncapped case. |
| 1000 | `MonetaryCheck.MEASURED_MONTHS` | `84` | The month each run ends at, and its window with it: the December of the seventh year, the month before the next January's solve of the world's prices (asserted against the calendar). |
| 1003 | `MonetaryCheck.WINDOW_YEARS` | `3` | The January-to-December windows: three, each eleven index intervals annualized, keeping the original measurement dates. |
| 1011 | `MonetaryCheck.HELD_FROM` | `LongPlaytest.HELD_AFTER + 1` | The month the dial is held from: the one after LongPlaytest.HELD_AFTER, the months the held runs start after. |
| 1026 | `MonetaryCheck.ORDERING_RESOLUTION` | `.0065` | The original 0.65-point ordering resolution. |
| 1032 | `MonetaryCheck.SHELF_SETTLING` | `.02` | How far over its floor a shelf with no shortage in its window may close, still settling: 1.25% read (town 21 at 3%, whose January solve of month 61 moved its invoices), the least of a shortage's 12.6% (town 27 at 10%). |
| 1035 | `MonetaryCheck.TIMING_LIMIT` | `.0075` | Frozen before validation: twice 0.356534 points on default/path 0-15, rounded up to a quarter point. |
| 1037 | `MonetaryCheck.ANNUAL_TIMING_LIMIT` | `.02` | Frozen before validation: twice the 0.961207-point pooled annual response, rounded up to a quarter point. |
| 1040 | `MonetaryCheck.TRANSMISSION_FLOOR` | `.01` | Minimum annual effect: a point on pooled headline CPI (with the groceries at the shelf's floor since ASH3) and on the original common basket at grocery floors; a flat channel fails. |
| 1043 | `MonetaryCheck.NON_SHELTER_AGREEING` | `14` | Of the sixteen declared towns, the fewest whose common-basket non-shelter effect is positive with the groceries at the shelf's floor (Call B, 2026-11-25; at the floor since ASH3); each whose observed effect is not nam... |
| 1977 | `MonetaryCheck.WORLD_LEVEL_SET` | `1.5` | The world's price level section 5's fixture sets (WorldEconomy.shockLevel()): half again the founding's 1.0, far past the one point its premise asks. |
| 1980 | `MonetaryCheck.PINNED_RATE` | `1.0` | The rate section 5's fixture pins the currency at (ForeignAccounts.pinRate()): one D$ to the US$, a long way from either bound. |
| 1983 | `MonetaryCheck.FIXTURE_SHELF_RISE` | `.01` | What the fixture's shelf rises a month, a fraction: a point, so the index it strikes is not 1.000 and its year of readings reads a rate. |
| 1986 | `MonetaryCheck.FIXTURE_RENT_RISE` | `.005` | ...and what its rent rises a month: half of that, so the two components part. |

## Fields (state)

| line | field | says |
|---:|---|---|
| 65 | `private static long policySeed` |  |
| 76 | `double asks, paid` |  |
| 77 | `int marketMonths, stockMonths, tradeMonths` |  |
| 79 | `private final java.util.List<HousingStart> starts` |  |
| 80 | `private final java.util.Map<HousingInventory.Key, ClassYear> later` |  |
| 284 | `static int fails` |  |
| 285 | `static PrintStream out` |  |
| 286 | `static PrintStream quiet` |  |
| 1167 | `static double fewestCrews` | The fewest of its posts the builders offered in any held month of the runs since the last reset (0.7.17). |
| 1180 | `static boolean solvesOnTheCalendar` | Whether, in every month of every run's window so far (heldRun()), the world market had solved in that month's own calendar year: its yearly repricings fall on each January of the window, the same months in every run, ... |
| 1183 | `static boolean basedBeforeWindow` | Whether the basket was based before the window opened in every run so far (heldRun()): an index not yet based reads 0% over it. |
| 1186 | `static boolean shelfRestruck` | Whether, in every run so far (heldRun()), the shelf's floor struck again on its own basket and invoices (ShelfBasket.floorOn()) was the shops' own, to the bit, at the window's open and its close. |
| 1189 | `static double heldAt` | The rate every run's D$ is pinned at (heldRun()): the founding's in the month the dial is first held, NaN until the first run sets it. |
| 1192 | `static boolean currencyHeld` | Whether every run's D$ stood at heldAt, pinned, in every month from the hold to the window's close (heldRun()). |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 61 | 1951 | **type** `public class MonetaryCheck` | Money: what a basket costs, what the world charges, and what the rate does. |
| 66 | 1 | **type** `private record HousingStart(int month, long doors, HousingInventory.Key key)` |  |
| 71 | 1 | **type** `private record PaidSupply(double postedRent, double rentPerDoor, int marketMonths, int stockMonths, int tra...` | One class over the window's first year: its mean posted rent over the months it was on the market, its mean paid rent per door over the months it traded, and the months it was on the market, had homes standing and tra... |
| 73 | 51 | **type** `private static final class HousingTown extends Game` | Harness-only observation at acceptance; no model flow or saved order state is reconstructed. |
| 75 | 4 | **type** `private static final class ClassYear` _(in MonetaryCheck.HousingTown)_ | One class's running sums over the window's first year, kept for every class: the started class is known only after both rates run (SCT1). |
| 81 | 1 | `HousingTown(GameFiles files, Founding founding)` _(in MonetaryCheck.HousingTown)_ |  |
| 82 | 7 | `public boolean buildFor(Investor payer, BuildingsTemplate template, long quantity)` _(in MonetaryCheck.HousingTown)_ |  |
| 89 | 4 | `long earlyStarts()` _(in MonetaryCheck.HousingTown)_ |  |
| 94 | 6 | `java.util.Map<HousingInventory.Key, Long> earlyStartsByClass()` _(in MonetaryCheck.HousingTown)_ | ...by class, a template and its first dwelling (HousingInventory's key): the class the rate's starts fell in is read from these (SCT1). |
| 100 | 16 | `void observeSupply()` _(in MonetaryCheck.HousingTown)_ |  |
| 117 | 6 | `java.util.Map<HousingInventory.Key, PaidSupply> laterSupply()` _(in MonetaryCheck.HousingTown)_ | ...every class's year as read: the posted-rent line, its paid twin and their fixtures pick the class the starts fell in from these (SCT1). |
| 125 | 13 | **type** `private record GrocerySale(int month, double demand, double supply, double handOver, boolean shelfBound, do...` | The last sale's retained native readings, observed after each completed month, without re-running its demand curve. |
| 127 | 5 | `static GrocerySale read(Game g)` _(in MonetaryCheck.GrocerySale)_ |  |
| 132 | 4 | `boolean physicalShortage()` _(in MonetaryCheck.GrocerySale)_ |  |
| 136 | 1 | `boolean clearingPressure()` _(in MonetaryCheck.GrocerySale)_ |  |
| 145 | 23 | **type** `private record ShelfBasket(double[] kg, double[] cost, double opening, double floor)` | The shelf's basket and its invoices after a month, as Retail.endOfMonth() struck the floor on them (ASH4): each good's kilograms in a person-month (Retail.kgPerHead()), what the shops paid for it - the local and the i... |
| 146 | 15 | `static ShelfBasket read(Game g)` _(in MonetaryCheck.ShelfBasket)_ |  |
| 162 | 5 | `double floorOn(double[] basket)` _(in MonetaryCheck.ShelfBasket)_ | The floor struck on a basket of the caller's at these invoices: the opening price, or the basket's cost at RETAIL_MARKUP if more. |
| 169 | 28 | **type** `private record BasketPrices(double[] quantities, double[] prices, int linked, double index)` | Flatten the services sub-basket too: changing fee shares must not masquerade as a price response. |
| 170 | 1 | `{ ... }` _(in MonetaryCheck.BasketPrices)_ |  |
| 171 | 1 | `public double[] quantities()` _(in MonetaryCheck.BasketPrices)_ |  |
| 172 | 1 | `public double[] prices()` _(in MonetaryCheck.BasketPrices)_ |  |
| 173 | 17 | `static BasketPrices read(PriceIndex p)` _(in MonetaryCheck.BasketPrices)_ |  |
| 190 | 6 | `double cost(double[] q, boolean withoutRent)` _(in MonetaryCheck.BasketPrices)_ |  |
| 198 | 4 | **type** `private record AnnualTiming(BasketPrices from, BasketPrices to, double floorFrom, double floorTo, GrocerySa...` | An immutable January-to-December observation: eleven index intervals, annualized as the original check measured them. |
| 200 | 1 | `{ ... }` _(in MonetaryCheck.AnnualTiming)_ |  |
| 203 | 4 | **type** `private record PremiumRemoval(double price, java.util.List<GrocerySale> chain)` | A positive premium removed only with its retained pressure-to-paid chain; an empty chain leaves the native price alone. |
| 204 | 1 | `{ ... }` _(in MonetaryCheck.PremiumRemoval)_ |  |
| 205 | 1 | `boolean removed()` _(in MonetaryCheck.PremiumRemoval)_ |  |
| 207 | 5 | **type** `private record AnnualMeasure(double observed, double floor, double verified, boolean reconstructed, boolean...` |  |
| 210 | 1 | `int removed()` _(in MonetaryCheck.AnnualMeasure)_ |  |
| 218 | 39 | **type** `private record PriceWindow(BasketPrices from, BasketPrices to, double spendFactor, double expectedInflation...` | One run's window: its two baskets, its mean spending plan, the window's mean expected inflation (Expectations.getExpectedInflation(), what the shelf's floor and the fees are struck at), the shelf's floor at either end... |
| 222 | 1 | `{ ... }` _(in MonetaryCheck.PriceWindow)_ |  |
| 223 | 3 | `double nonShelterInflation(double[] quantities)` _(in MonetaryCheck.PriceWindow)_ |  |
| 227 | 3 | `double nonShelterAtFloor(double[] quantities)` _(in MonetaryCheck.PriceWindow)_ | ...with the groceries priced at the shelf's floor at either end, each run's floor struck on its own basket. |
| 234 | 3 | `double nonShelterAtFloor(double[] quantities, PriceWindow common)` _(in MonetaryCheck.PriceWindow)_ | ...with the groceries at the shelf's floor at either end struck on one physical basket, the common window's at its open (ASH4, (c)'s note): the same basket with the shortage mark-up taken out, the grocery basket's con... |
| 238 | 3 | `double headlineAtFloor(double[] quantities, PriceWindow common)` _(in MonetaryCheck.PriceWindow)_ | ...and the headline, rent in, with the groceries at those floors on the same one basket (ASH3: the pooled law reads it). |
| 242 | 3 | `double shelfOverFloor()` _(in MonetaryCheck.PriceWindow)_ | The closing shelf's groceries over its own floor, as a share of it: what a shortage's mark-up has put there, or a shelf still settling back to it. |
| 246 | 3 | `double inflationAtFloor(double[] quantities, boolean withoutRent)` _(in MonetaryCheck.PriceWindow)_ | Observed price decomposition, on the same quantities; this does not re-play a city at a different price. |
| 249 | 7 | `private double inflationAtFloors(double[] quantities, boolean withoutRent, double atFrom, double atTo)` _(in MonetaryCheck.PriceWindow)_ |  |
| 257 | 8 | **type** `private record PolicyComparison(long seed, double[] inflation, double[][] years, double[] late, double[][] ...` |  |
| 280 | 3 | `static boolean shortOfGroceries(ham.citybuildersim.sectors.Retail shops)` | A grocery shortage this month: the sale clearing over the shelf's floor, so that its target stands more than SHELF_SETTLING over it (Retail.getScarcityMultiple(), the target over the floor), or clearing past the cap (... |
| 288 | 4 | `static void assertTrue(String label, boolean ok)` |  |
| 293 | 9 | `static void close(String label, double actual, double expected, double tol)` |  |
| 303 | 570 | `public static void main(String[] args) throws Exception` |  |

### 6. INFLATION FALLS WITH THE RATE (asserted since 0.7.3; measured (lines 874-1726)

| line | len | member | says |
|---:|---:|---|---|
| 1006 | 3 | `static int windowMonths()` | The months a window is, from its first January to its last December: the years before the last whole, and the eleven of the last after its January's own solve, from the model's calendar (CityCalendar.monthOfYear(MEASU... |
| 1046 | 3 | `static void step(Game g, double heldRate)` | One month, as the playtest steps it: a broke city steps rather than skips. |
| 1051 | 7 | `static void step(Game g, double heldRate, int heldFrom)` | ...holding the dial from a month of the caller's: the paired timing run holds it a month late. |
| 1060 | 3 | `static Game founding(Path root, String label)` | The playtest's default founding, to the month before the dial is held. |
| 1071 | 3 | `static Game founding(Path root, String label, boolean onLiterals)` | ...on the goods' literals where asked (Game.playOnLiterals()); no section here asks since WN3-R. |
| 1079 | 3 | `static Game founding(Path root, String label, boolean onLiterals, String...held)` | ...with the sectors named held out of the investor's building (BusinessInvestment.holdSector()), as the harnesses that read a steady bank hold the one whose plant on a bank loan the bank cannot carry (WN3 held Cement ... |
| 1087 | 78 | `static Game founding(Path root, String label, boolean onLiterals, boolean causesHeldOff, String...held)` | ...with the causes of 1900 held off from the first month where asked (R0b call 7): only heldRun() asks, the three harnesses that borrow this founding (CurveCheck, ExpectationsCheck, HouseholdCheck) keep the deaths of ... |
| 1170 | 8 | `static double[] fingerprint(Game g)` | What the founding looks like the month before the dial moves - equal across the runs, or they are not one founding. |
| 1195 | 10 | `static void reportHeldRent(Game g, String label)` | Read the rent counter-channel without changing any paid lease, quote, policy input or assertion. |
| 1214 | 3 | `static double heldRun(Path root, String label, double rate, int heldFrom, double[] print, Game[] city, double[] years)` | One run of the founding at a held rate: the dial held from heldFrom, the D$ pinned (ForeignAccounts.pinRate()) at the founding's rate in its own last month, HELD_FROM, on time and late alike, and inflation over the wi... |
| 1218 | 107 | `private static double heldRun(Path root, String label, double rate, int heldFrom, double[] print, Game[] city, double[] years, ...` |  |
| 1327 | 6 | `static double median(double[] values)` | The median of the towns' effects, the mean of the middle two for an even count. |
| 1334 | 242 | `static void inflationFallsWithTheRate(Path root)` |  |
| 1577 | 149 | `private static PolicyComparison policyComparison(Path root, long seed)` |  |

### ANNUAL TIMING: MEASURED SUPPLY AND PRICES (LQ2) (lines 1727-2011)

| line | len | member | says |
|---:|---:|---|---|
| 1730 | 7 | `private static double annualCost(BasketPrices basket, double[] quantities, double groceries)` | Prices the same native quantities, changing only the grocery price; fee prices and quantities remain their observed own-arm values. |
| 1743 | 22 | `private static PremiumRemoval verifiedPremium(AnnualTiming timing, BasketPrices endpoint, double floor, GrocerySale paid)` | A preceding actual handover shortage must have posted an above-floor price, paid through every intervening native sale. |
| 1766 | 33 | `private static AnnualMeasure annualMeasure(AnnualTiming timing, double originalAnnual)` |  |
| 1805 | 8 | `private static double wholeWindowVerified(java.util.List<AnnualTiming> years)` | The whole window's annualized rate with only its first January's and last December's verified grocery premia taken out (SCT1). |
| 1814 | 7 | `private static String annualPremiumEvidence(long seed, String side, PremiumRemoval removal)` |  |
| 1837 | 79 | `private static void annualTimingLaw(java.util.List<PolicyComparison> comparisons)` | WHY (LQ2): a timing change can move a loss-making shop's ordinary retirement across a later road/staff bottleneck. |
| 1924 | 51 | `private static void originalHeadlineLaw(double[] inflation, PriceWindow[] prices, double[] quantities)` | ★ CBK3: investment contraction can reduce supply as well as demand (BoE 2024 transmission account, ECB Lane 2023). |
| 1994 | 10 | `static PriceIndex basedBasket(int shoppingMonths)` | FS10: a price index put through the model's own door, PriceIndex.takeMonth(): a shelf and a rent, each month with spending on both in it (the households' 40 on food and 60 on rent, the weights the basket is struck on)... |
| 2005 | 6 | `static BuildingsTemplate template(Game game, String name)` |  |

