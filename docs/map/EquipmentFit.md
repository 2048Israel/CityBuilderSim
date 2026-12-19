# EquipmentFit.java - 501 lines · 35 methods · 1 constants · model

`ham/citybuildersim/EquipmentFit.java` - generated 2026-12-19 by CodeMap; line numbers are as of that run.

> What a piece of equipment would earn a building and what it would cost, and whether that pays: research-design 2.2's rule, steps 1 to 4, and
> each piece's verdict, read on demand and never in the month.
> 
> WHY (R1, 2026-11-05; docs/queue/R1-notes.md calls 10 and 11; Jerus: "equipment requires investment, thus sectors would not, and could not, even
> invest until it's actually worth it"). Nothing priced a refit before: a building had one way to run, and R0c's 1900 forms were shares nobody
> set. R1 slice A made the pieces data and counted the buildings still without each; this is the question R1b's order and R5's screen ask of a
> count, in the planner's own terms, for ONE building of a stack and one piece that fits it:
> 
>   1. g, what it adds a month: the building's spread with the piece less without it, at the city's prices (gain);
>   2. C, what it costs: what fitting buys at the city's prices, plus its work (cost);
>   3. it pays over its life: g x the annuity of its life at the sector's REAL rate is at least C;
>   4. it passes the money gate as a building does: g is at least the interest hurdle on its WHOLE cost.
> 
> Both of 3 and 4 must hold, and a gain of nothing never pays. The verdict (Verdict, Kind) is a record the screens print and R1b ranks;
> the all-fitted alternative calls none of this (since R1b only a city founded the 1900 way reads verdictForNew(), when a building opens:
> Game.fitWhatFinished()), and it books, buys and fits nothing (call 10). T is the piece's own life, not the lesser of that
> and the building's remaining life, because a stack keeps no building's age (call 11).
> 
> Two layers: a pure core (annuityFactor(), steamGain(), cartGain(), driverGain(), operatorGain(), electrolyserGain(), cost(), judge()) that takes its prices as arguments, so a harness can move
> one across the break-even, and the game layer (verdict(), rank()) that reads the city's.

**Uses:** [BuildingsTemplate](BuildingsTemplate.md) (26), [Game](Game.md) (26), [Equipment](Equipment.md) (22), [FleetPlan](FleetPlan.md) (16), [Fitout](Fitout.md) (13), [Recipes](Recipes.md) (9), [Haulage](Haulage.md) (7), [NewUnit](NewUnit.md) (7), [SpreadPlanner](SpreadPlanner.md) (6), [BusinessInvestment](BusinessInvestment.md) (6), [Sector](Sector.md) (5), [Good](Good.md) (4), [RecipeChanges](RecipeChanges.md) (4), [Agriculture](Agriculture.md) (3), [Research](Research.md) (3), [BuildingsStacks](BuildingsStacks.md) (3), [Recipe](Recipe.md) (2), [JobType](JobType.md) (2), [MoneyText](MoneyText.md) (2), [HydroSites](HydroSites.md) (1), [Markets](Markets.md) (1), [HeavyIndustry](HeavyIndustry.md) (1), [BusinessDebtManager](BusinessDebtManager.md) (1), [Fittings](Fittings.md) (1)

**Used by (33):** [BusinessInvestment](BusinessInvestment.md), [DiscoveryCheck](DiscoveryCheck.md), [DriverlessTruckCheck](DriverlessTruckCheck.md), [ElectrolyserCheck](ElectrolyserCheck.md), [EquipmentCheck](EquipmentCheck.md), [FieldOperatorsCheck](FieldOperatorsCheck.md), [Fitout](Fitout.md), [FitoutCheck](FitoutCheck.md), [FittingCheck](FittingCheck.md), [Game](Game.md), [HistoricalLicenceCheck](HistoricalLicenceCheck.md), [HistoricalRecipeCheck](HistoricalRecipeCheck.md), [InvestCheck](InvestCheck.md), [KeptCheck](KeptCheck.md), [LicenceFees](LicenceFees.md), [LicenceFeesCheck](LicenceFeesCheck.md), [ModernRowsCheck](ModernRowsCheck.md), [MoneyWordsCheck](MoneyWordsCheck.md), [NewUnit](NewUnit.md), [NewUnitCheck](NewUnitCheck.md), [OpeningOrderCheck](OpeningOrderCheck.md), [PostwarRecipeCheck](PostwarRecipeCheck.md), [PublicLicenceCheck](PublicLicenceCheck.md), [RecipeChanges](RecipeChanges.md), [RecipeCheck](RecipeCheck.md), [ResearchCheck](ResearchCheck.md), [ResearchScreen](ResearchScreen.md), [ResearchView](ResearchView.md), [ResearchViewCheck](ResearchViewCheck.md), [Sector](Sector.md), [SectorScreen](SectorScreen.md), [StackCrew](StackCrew.md), [StandingThroughputCheck](StandingThroughputCheck.md)

## Sections

| line | section |
|---:|---|
| 72 | THE PURE CORE: figures in, figures out |
| 183 | THE GAME LAYER: the city's prices, read on demand |

## Enum constants

| line | constant | says |
|---:|---|---|
| 44 | `EquipmentFit.Kind.FITTED` | No building of the stack lacks the piece. |
| 46 | `EquipmentFit.Kind.NOT_KNOWN` | Its "since" is not known at the city's month: a year not yet come, or a catalogue code not yet discovered (the tractor's PE14 is June 1917, research.json). |
| 48 | `EquipmentFit.Kind.PAYS` | Steps 3 and 4 both hold: over its life it earns back its cost, and a month's gain carries the interest hurdle on its whole cost. |
| 50 | `EquipmentFit.Kind.NOT_YET` | Either step fails (or its gain or cost cannot be had): earnsBack, over the cost, says how far short. |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 421 | `EquipmentFit.BEST_FIRST` | `Comparator.comparingDouble(Verdict : : earningsOnCost).reversed().thenCompari...` | How R1b orders what pays: earnings on cost, the best first; the same earnings by template id and then piece id, so that no list order biases it. |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 37 | 465 | **type** `public final class EquipmentFit` | What a piece of equipment would earn a building and what it would cost, and whether that pays: research-design 2.2's rule, steps 1 to 4, and each piece's verdict, read on demand and never in the month. |
| 39 | 1 | `private EquipmentFit()` |  |
| 42 | 10 | **type** `public enum Kind` | Where a piece stands for a stack: the screens' four verdicts (research-design 2.2). |
| 69 | 2 | **type** `public record Verdict(Kind kind, int templateId, String pieceId, double gain, double cost, int lifeMonths, ...` | One piece on one building of a stack, judged. |

### THE PURE CORE: figures in, figures out (lines 72-182)

| line | len | member | says |
|---:|---:|---|---|
| 79 | 5 | `public static double annuityFactor(int months, double annualRate)` | The level annuity's factor: the sum over t = 1..months of 1 / (1 + r / 12)^t, the present value of a unit a month for `months`. |
| 86 | 4 | `public static double steamCoalTonnes(BuildingsTemplate t)` | The tonnes of steam coal a building's engine would burn a month at nameplate: its grid draw (the units Sector bills, kW) in kWh at the engine's kilogrammes a kWh, in tonnes. |
| 96 | 4 | `public static double steamGain(BuildingsTemplate t, double coalPrice, double powerPrice)` | The electric drive's gain a month on one building (step 1): the steam coal its engine would burn at nameplate (steamCoalTonnes()) at the price of a tonne, less the grid power it would draw instead (the same units) at ... |
| 106 | 3 | `public static double cartGain(double truckRoom, double teamsPerTonne, double trucksPerTonne)` | The motor truck's gain a month on one depot (step 1): the tonnes its truck room carries a month at Haulage's own tonnes a truck, at what a tonne's city leg costs to run on teams (Haulage.horseEstimate()) less on truck... |
| 117 | 5 | `public static double driverGain(double truckRoom, double driverWage, double truckCapitalMonth)` | The driverless kit's gain a month on one depot (step 1, R6b): the same tonnes carried by fewer trucks and fewer posts. |
| 128 | 3 | `public static double operatorGain(int machines, double wageNoDiploma, double wageDiploma)` | The autonomy kit's gain a month on one farm (step 1, R6d, FE8): each of its machines (a tractor or a combine) strikes the operator's post, `wageNoDiploma` a month, and asks for the remote watch, WATCH_A_MACHINE of a D... |
| 137 | 3 | `public static double electrolyserGain(double unitsSaved, double powerPrice)` | The 46 kWh electrolyser's gain a month on one Hydrogen Steel Works (step 1, R6d, FE10): the grid units it no longer draws at nameplate (HeavyIndustry.unitsSavedAWorks()) at the unit's price, as steamGain() prices the ... |
| 142 | 5 | `public static double cost(Equipment piece, ToDoubleFunction<Good> price, double pointPrice)` | What fitting one building costs (step 2): each good the piece buys at its price, plus the piece's work at the price of a point. |
| 149 | 4 | `private static Kind settled(Equipment piece, int month, long unfitted, Research found)` | FITTED when no building of the stack lacks the piece, NOT_KNOWN when it is not known at the game month, else null: the two verdicts that price nothing. |
| 163 | 4 | `public static Verdict judge(Equipment piece, BuildingsTemplate t, int month, long unfitted, double gain, double cost, double an...` | The verdict from the four steps, given the figures (a harness's, or the game layer's). |
| 169 | 13 | `public static Verdict judge(Equipment piece, BuildingsTemplate t, int month, long unfitted, double gain, double cost, double an...` | The same in a city whose research may have found the piece's code before history's month (R3: Equipment.knownAt(int, Research)); no research (null) reads history's. |

### THE GAME LAYER: the city's prices, read on demand (lines 183-501)

| line | len | member | says |
|---:|---:|---|---|
| 186 | 4 | `private static double cityPrice(Game game, Good good)` | The city's price of a good: what the planners weigh it at (SpreadPlanner.cityValue() of its market); 0 for none. |
| 198 | 2 | **type** `private record Opening(Set<String> fitted, Set<String> looseFitted, long quantity, long completing, boolean...` | One building's gain a month from a piece, at the city's prices: the electric drive's from the coal's and the grid's price (the unit price the sectors are billed, EconomyManager.getPowerPriceFor(t)), the motor truck's ... |
| 201 | 3 | `static double gainForRefit(Game game, BuildingsTemplate t, Equipment piece, FleetPlan plan)` |  |
| 205 | 12 | `private static double gainOf(Game game, BuildingsTemplate t, Equipment piece, Opening proposed, FleetPlan refit)` |  |
| 219 | 38 | `static double grossGainOf(Game game, BuildingsTemplate t, Equipment piece)` | Gain before patent rent, also used to bill the pieces actually fitted (R2c). |
| 258 | 3 | `static double steamGainOf(Game game, BuildingsTemplate template)` |  |
| 270 | 3 | `public static Verdict verdict(Game game, BuildingsStacks stack, Equipment piece)` | The verdict on ONE building of a stack for a piece: FITTED when no building of the stack lacks it, NOT_KNOWN when it is not known in the city's month, else its gain and cost at the city's prices (the cost's work at wh... |
| 280 | 13 | `public static Verdict verdictForNew(Game game, BuildingsTemplate t, Equipment piece, long quantity)` | The verdict on a NEW building for a piece (R1b; research-design 2.2 step 6, "New buildings come with every piece that pays"): the same judgement as verdict() for one building that lacks the piece, pricing scoped chang... |
| 295 | 5 | `public static Set<String> fittedForNew(Game game, BuildingsTemplate t, long quantity)` | Ephemeral new-building choice: remove one worst failure, in catalogue order on ties, then re-evaluate. |
| 302 | 4 | `static Set<String> fittedForNew(Game game, BuildingsTemplate t, long quantity, java.util.function.ToDoubleFunction<Fitout> invo...` | A distinct site, or a later order in a run, prices alternatives in its own quote context. |
| 307 | 4 | `static Set<String> fittedForNew(Game game, BuildingsTemplate t, long quantity, java.util.function.ToDoubleFunction<Fitout> invo...` |  |
| 313 | 12 | `static Game.BuildQuote openingQuote(Game game, BuildingsTemplate t, long quantity, boolean ordinary, java.util.function.Functio...` | Keep the complete invoices for this one order's fit decision and reuse the selected alternative. |
| 327 | 6 | `static boolean choosesForOrder(Game game, BuildingsTemplate t)` | Equipment with no known alternative has the same opening fit at every order size. |
| 335 | 4 | `static Set<String> fittedAtCompletion(Game game, BuildingsTemplate t, long completed)` | Legacy buildings with no saved fitout are already on the stack when their equipment is chosen. |
| 341 | 4 | `static Set<String> fittedOnSite(Game game, BuildingsTemplate t, long loose)` | A legacy site has no recorded fit. |
| 346 | 7 | `private static Set<String> chosenForNew(Game game, BuildingsTemplate t, long quantity, long completing, boolean legacy, java.ut...` |  |
| 354 | 26 | `private static Set<String> chooseNew(Game game, BuildingsTemplate t, long quantity, long completing, boolean legacy, java.util....` |  |
| 382 | 3 | `private static Verdict priced(Game game, BuildingsTemplate t, Equipment piece, long unfitted, Opening proposed)` | verdict()'s and verdictForNew()'s one pricing: the template, the piece and how many of the buildings asked about lack it (0 for none: FITTED). |
| 386 | 1 | **type** `private record Assessment(Verdict verdict, FleetPlan refit)` |  |
| 388 | 3 | `private static Assessment assess(Game game, BuildingsTemplate t, Equipment piece, long unfitted, Opening proposed)` |  |
| 392 | 17 | `private static Assessment pricedAsStanding(Game game, BuildingsTemplate t, Equipment piece, long unfitted, Opening proposed)` |  |
| 410 | 9 | `private static double openingCost(BuildingsTemplate t, Equipment piece, Opening opening)` |  |
| 429 | 5 | `public static List<Verdict> rank(Game game, Sector sector)` | Every piece that pays on the sector's stacks, best first: for each stack of the sector with a building unfitted that is not already being fitted (the unfitted count less the fittings on site, R1b), each such piece who... |
| 435 | 16 | `private static List<Assessment> rankRefits(Game game, Sector sector)` |  |
| 467 | 34 | `public static BusinessInvestment.Decision choose(Game game, Sector sector, BusinessInvestment.Decision plan)` | THE ORDER, ONE AT A TIME (R1b; research-design 2.2 step 5: "It competes with new buildings. |

