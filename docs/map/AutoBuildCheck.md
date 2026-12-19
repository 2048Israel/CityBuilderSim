# AutoBuildCheck.java - 2,340 lines · 55 methods · 10 constants · harnesses

`ham/citybuildersim/AutoBuildCheck.java` - generated 2026-12-19 by CodeMap; line numbers are as of that run.

> Automatic building (0.7.73, batch N4): AutoBuilder's month held to its
> rules, in a city it builds for decades and in fixtures that cause each of
> the things that hold it back.
> 
> WHY. Jerus: "an automatic build and acquire debt button for basically
> automatic building, with a required slack button that you add, aka
> maintain say 15% surplus service of everything ... right in the build
> menu, and on/off, so that one can focus on other things." A switch that
> spends the treasury and borrows by itself every month has to be shown to
> keep its word over a city's life, not on one order: what it builds, what
> it borrows, and that a saved city plays on as the one it was saved from.
> 
> What this has to prove:
>   1. THE SETTINGS: a new city has it off, at a 15% margin and a debt
>      limit of 240% of a year's GDP (0.7.101, Jerus's A6; 60% from 0.7.81,
>      15% of revenue until then), "Build from cash anyway" off; the sliders
>      keep to their steps and their ends - the limit's to 600%, past 300%
>      as he asked; switching it, moving a slider and the toggle are
>      decisions; off, a month's pass does nothing; a save from before it
>      loads with it off at its defaults, one from 0.7.73 to 0.7.80 - its
>      limit a share of revenue - with the default limit and the toggle off,
>      and one from 0.7.81 to 0.7.100 at the old default with the new one.
>   2. THE ADVICE'S CARD: the first order a pass places is the build
>      advice's card for that measure at the player's margin - its building
>      and its count - where nothing cuts it.
>   3. A CITY ON IT FOR DECADES, played by the test player with the city's
>      works left to it (-Dplaytest.autobuild's player): after every pass
>      every service it keeps is at or above the margin's target, or has
>      works under way, or the pass said why not - and each reason it gave
>      is true, a hold for the money or the ground only where no building in
>      the advice's ranking could be paid for one of (0.7.101); it builds
>      nothing it may not order - its remit, or a sea terminal its own port
>      measure ordered and its cargo pays back (FR3) - and buys ground (0.7.77; none until then)
>      only for its own orders - each short of ground when it was weighed,
>      placed, of a building it may order - bare ground only, the city's
>      ground grown in a pass by exactly what they bought; it never borrows
>      past the debt limit - the city's debt over a year of GDP after every
>      pass that borrowed at or under it (0.7.81; debt payments over revenue
>      until then; since 0.7.101 all the city owes over the output it has
>      recorded), the ground's price in what it borrowed - and a pass that
>      begins over it orders nothing and borrows nothing; nor spends the
>      cash under a month's tax; and (0.7.104) every order of a building the
>      payback holds - a school, a station, a prison, a line - paid back at
>      the count it placed, as it weighed it (a staffed order fitting what
>      the budget left until then).
>   4. A SAVED CITY PLAYS ON AS THE ONE IT WAS SAVED FROM: the city at the
>      end of section 3, saved and loaded, and both run on with it on - the
>      cash, the debt, every building and site, the ground it owns and what
>      it bought, the people and its own log, month by month, to the cent;
>      and (0.7.77) a town with no ground free, saved before its first pass,
>      buys its ground and builds the same, saved or not, to the cent.
>   5. WHAT HOLDS IT BACK, CAUSED: a debt limit of nothing, a limit that
>      binds and one that does not - each one held as it says, and the
>      inbox's notice raised while it holds and settled when it is switched
>      off; (0.7.104, Jerus's decision of 2026-10-10) an essential service
>      ordered in a town spending past its revenue, where the budget held it
>      until then, and a school held where it would not pay back - the inbox
>      giving its figure - and ordered in a twin where it would; and (0.7.81) THE LIMIT, A SHARE
>      OF GDP: a bond's face is what it adds to the debt (since 0.7.101 with
>      the overdraft it clears; the debt all the city owes - its overdraft
> ... (57 more lines in the source)

**Uses:** [AutoBuilder](AutoBuilder.md) (382), [Game](Game.md) (116), [BuildAdvice](BuildAdvice.md) (110), [LongPlaytest](LongPlaytest.md) (56), [BuildingsTemplate](BuildingsTemplate.md) (32), [DecisionLog](DecisionLog.md) (24), [CityNeeds](CityNeeds.md) (24), [ChildcareCheck](ChildcareCheck.md) (23), [GameFiles](GameFiles.md) (16), [Ports](Ports.md) (14), [CareType](CareType.md) (14), [LandManager](LandManager.md) (11), [WorksValue](WorksValue.md) (10), [LandParcel](LandParcel.md) (9), [EducationType](EducationType.md) (9), [Observation](Observation.md) (7), [DebtQuote](DebtQuote.md) (7), [Notice](Notice.md) (6), [PriceLevel](PriceLevel.md) (4), [LandMarket](LandMarket.md) (4), [UtilitiesHandler](UtilitiesHandler.md) (3), [ConstructionControl](ConstructionControl.md) (3), [NationalAccounts](NationalAccounts.md) (3), [TreasuryFund](TreasuryFund.md) (2), [BuildingManager](BuildingManager.md) (2), [TaxPolicy](TaxPolicy.md) (2), [CityLand](CityLand.md) (2), [Resource](Resource.md) (2), [TempDirs](TempDirs.md) (1), [Founding](Founding.md) (1)... and 7 more

**Used by (4):** [AskProceedsCheck](AskProceedsCheck.md), [IslandLinkCheck](IslandLinkCheck.md), [MoneyWordsCheck](MoneyWordsCheck.md), [WorksFinanceCheck](WorksFinanceCheck.md)

## Sections

| line | section |
|---:|---|
| 243 | · 11 |
| 292 | · 9 |
| 331 | · 1 |
| 405 | · 2 |
| 454 | · 3 |
| 967 | · 4 |
| 1135 | · 5 |
| 1288 | · 6 |
| 1338 | · 7 |
| 2254 | · 8 |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 469 | `AutoBuildCheck.heldBy` | `new LinkedHashMap<>()` | The passes that held a kept service short of its target with nothing on site, by the cut that held it. |
| 471 | `AutoBuildCheck.builtBy` | `new LinkedHashMap<>()` | The buildings it ordered over the run, by measure. |
| 1341 | `AutoBuildCheck.YOUNG_MONTH` | `60` | The month the young city is played to before the refusal: the 0.7.89 city that stalled was refused at month 60. |
| 1344 | `AutoBuildCheck.SHORT` | `280 * PriceLevel.FACTOR` | What the refused order is short of, in thousands, the game's money: $0.28M, the 0.7.89 city's ($24.11M of treasury against $24.39M of order). |
| 1347 | `AutoBuildCheck.AFTER_MONTHS` | `24` | The months the city plays on after the refusal, its debt limit left where the fixture pinned it. |
| 1350 | `AutoBuildCheck.LOOK_MONTHS` | `6` | The months between the test player's looks, as section 3's loop plays: it plays on, then moves. |
| 1353 | `AutoBuildCheck.YOUNG_PEOPLE` | `100_000` | A young city has fewer people than this at the refusal: a town, not the city it grows into. |
| 1691 | `AutoBuildCheck.ROOM` | `50_000 * PriceLevel.FACTOR` | A month's property tax withRoom() adds, in thousands: $50M, far past what any pass in the town orders runs to (0.7.101; the payback's since 0.7.104). |
| 1808 | `AutoBuildCheck.OVER_SQ_FT` | `1_000_000` | The over-full fixture's deficit, in square feet: a million, a sixth of Jerus's 5.66M at month 416 (runs/fixN5-notes.md) - any deficit makes the point. |
| 1849 | `AutoBuildCheck.ORE_TONNES` | `1` | A tonne of iron under each offer of the ore fixture: any ore makes an offer not bare ground (LandMarket.bareGround()). |

## Fields (state)

| line | field | says |
|---:|---|---|
| 133 | `static int fails` |  |
| 134 | `static PrintStream out` |  |
| 135 | `static PrintStream quiet` |  |
| 457 | `static int passes, kept, atTarget, works, held, nothing, unexplained, borrowingPasses, ordered` | What a pass found, measure by measure, over the run. |
| 458 | `static int outsideRemit, underReserve, overLimit, falseHolds` |  |
| 460 | `static int outsideRead, terminalsRead, outsideTaken, orderingPasses, portOrders, portUnpaid` | Buildings outside the remit that did not rise, read after the passes that ordered something, and those mayBuild() took; the port orders, and those that do not pay back (WRS1). |
| 462 | `static int paybackOrders, unpaid` | Orders of a building the payback holds (0.7.104), and those not paid back at their count as the pass weighed it. |
| 464 | `static int walked` | Orders placed past the advice's first card, which the money or the ground could not pay for one of, or (0.7.104) which would not pay back - the budget would not run until then (0.7.101). |
| 466 | `static int landPasses, landMismatch, landOrders, landNotItsOwn, oreBought, landBorrowPasses` | The ground it bought (0.7.77): passes the city's ground grew in, those not by exactly what its orders bought, orders that bought ground, those not its own short orders, offers holding ore, passes that borrowed with gr... |
| 467 | `static double landSqFt, landCost` |  |
| 473 | `static double worstShare` | The city's debt over a year of GDP after the passes that borrowed, the worst (0.7.81); passes that began over the limit, and the orders and bonds placed in them. |
| 474 | `static int overPasses, overOrders, overBonds` |  |
| 475 | `static double mostOver` |  |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 131 | 2210 | **type** `public class AutoBuildCheck` | Automatic building (0.7.73, batch N4): AutoBuilder's month held to its rules, in a city it builds for decades and in fixtures that cause each of the things that hold it back. |
| 137 | 4 | `static void assertTrue(String label, boolean ok)` |  |
| 147 | 11 | `static Game decadesEnd(Path root, Game decades)` | Section 12's city: the decades' city as it ended, saved to slot 10 before section 4 plays it on and loaded afresh (slot 11 is past SLOT_COUNT). |
| 160 | 19 | `static void reformedPayback(Game g)` | Section 12: the decades' city, done with, reformed by sixteen (exact in binary); what its builder keeps in money divided with it. |
| 181 | 5 | `static void cents(String label, double actual, double expected)` | Two money figures, in thousands, equal to the cent. |
| 187 | 5 | `static void quietly(Runnable r)` |  |
| 193 | 27 | `public static void main(String[] args) throws Exception` |  |
| 222 | 20 | `static void historicalBuilding()` | R1f: power exists in 1900; force a shortage rather than requiring modern general-care supply. |

### 11 (lines 243-291)

| line | len | member | says |
|---:|---:|---|---|
| 250 | 41 | `static void labourHeldThroughAPass()` | AP5: the pass opens a scope and holds the vacancies, the posts and a sector's buildings in it; every one it reads held is compared with the bare figure to the bit (WorksValue.labourChecked), the pass's own orders incl... |

### 9 (lines 292-330)

| line | len | member | says |
|---:|---:|---|---|
| 295 | 35 | `static void cashWorksOverLimit(Path root)` | AW1 causes both missing works and their ground, with the same switches as the standalone test city. |

### 1 (lines 331-404)

| line | len | member | says |
|---:|---:|---|---|
| 333 | 71 | `static void theSettings(Path root)` |  |

### 2 (lines 405-453)

| line | len | member | says |
|---:|---:|---|---|
| 407 | 46 | `static void theAdvicesCard(Path root)` |  |

### 3 (lines 454-966)

| line | len | member | says |
|---:|---:|---|---|
| 477 | 163 | `static Game decades(Path root)` |  |
| 642 | 18 | `static java.util.function.Consumer<Boolean> passReader(Game g)` | The decades' reading of a pass, before and after it, by look() (0.7.102: a function, so the copy that borrows is read the same). |
| 662 | 9 | `static long[] standingAndOnSite(Game g)` | Every template's standing and on-site count, by id. |
| 679 | 10 | `static boolean mayBuild(AutoBuilder ab, BuildingsTemplate t, long rose)` | Whether `rose` more of a building in this pass are ones it may build: a remit building, or a sea terminal that the pass's steps ordered at least as many of, for the port measure it serves. |
| 695 | 15 | `static boolean paysItsWay(Game g, BuildingsTemplate t, long n)` | Whether n of a terminal, on site by this pass's order, pay back on their kind's tonnes no other berth takes (Ports.payingCount()). |
| 712 | 97 | `static void look(Game g, AutoBuilder ab, long[] before, double[] snap)` | One pass, read: what rose, what it did measure by measure, the debt, the cash and (0.7.104) the payback. |
| 821 | 22 | `static boolean holdIsTrue(Game g, AutoBuilder ab, AutoBuilder.Step s)` | A hold, checked after the pass against the city as the pass left it. |
| 845 | 13 | `static boolean noneOtherPays(Game g, AutoBuilder ab, BuildAdvice.Measure m)` | The advice's ranking for a measure walked as the pass walks it (0.7.101), on the city as the pass left it: none of its buildings pays back (0.7.104; is run by the budget until then) and is paid for one of, its ground ... |
| 860 | 13 | `static boolean paysForOne(Game g, AutoBuilder ab, BuildAdvice.Measure m, BuildAdvice.Suggestion c, boolean fromCash)` | Whether one of a card pays back where the payback holds it (0.7.104; is run by the budget until then) and is paid for, its ground and all: at or under the limit by the cash over the reserve and past it a bond that kee... |
| 875 | 12 | `static BuildAdvice.Suggestion cardFor(Game g, AutoBuilder ab, BuildAdvice.Measure m, BuildingsTemplate t)` | The advice's card for a measure whose building is t, walking its ranking as the pass does (0.7.104): null where t is not in it. |
| 889 | 77 | `static boolean heldBuildingIsTrue(Game g, AutoBuilder ab, AutoBuilder.Step s)` | The held building's own reason, true after the pass. |

### 4 (lines 967-1134)

| line | len | member | says |
|---:|---:|---|---|
| 969 | 109 | `static void savedAndLoaded(Path root, Game g)` |  |
| 1087 | 47 | `static void groundSavedAndLoaded(Path root)` | A city buying its ground, saved and loaded (0.7.77): the town with no ground free, it on, saved before its first pass; both run on with it on - the cash, the debt, the ground owned and what it bought, every building a... |

### 5 (lines 1135-1287)

| line | len | member | says |
|---:|---:|---|---|
| 1137 | 150 | `static void whatHoldsIt(Path root)` |  |

### 6 (lines 1288-1337)

| line | len | member | says |
|---:|---:|---|---|
| 1300 | 37 | `static void theCardsVerdict(Path root)` | THE ADVICE'S CARD CARRIES THE PAYBACK'S VERDICT (PT1-M3; Jerus, 2026-10-12: "yes do rec"). |

### 7 (lines 1338-2253)

| line | len | member | says |
|---:|---:|---|---|
| 1356 | 10 | `static void youngMonths(Game g, int months)` | The test player's game for some months: the pass, the economy, and (every LOOK_MONTHS) its moves. |
| 1368 | 34 | `static Game youngCity(GameFiles files)` | The young city: the test player's founding and rhythm as decades() plays them, automatic building on, played to YOUNG_MONTH (LongPlaytest.AUTOBUILD set by the caller). |
| 1404 | 11 | `static long retireServing(Game g, BuildAdvice.Measure m)` | Every building that serves a measure retired, and how many were: the city short of that service (deficitTown() does as much to a town). |
| 1417 | 8 | `static long onSite(Game g, BuildAdvice.Measure m)` | How many of a measure's buildings are on site, not yet open (AutoBuilder.serving() less what stands). |
| 1427 | 7 | `static AutoBuilder.Step firstRefused(AutoBuilder ab)` | The first step of a pass that was held for the money, none ordered ahead of it: the order the pass would place, were the money there. |
| 1440 | 7 | `static double oneOf(Game g, AutoBuilder.Step s)` | One of a step's building, its ground and all, as the pass weighs it before it holds or walks on (total(), groundFor()): a hold's step carries no cost (the pass holds before it prices an order), so it is priced here, o... |
| 1476 | 169 | `static void youngRefused(Path root)` | A YOUNG CITY REFUSED FOR A SMALL SUM KEEPS BUILDING (FW4). |
| 1647 | 7 | `static Game loaded(GameFiles files, Game of)` | A copy of a city saved to slot 10 in `files`, loaded: its rate held where the city's is (XR1, a fixture's pin that no save carries). |
| 1656 | 15 | `static void warrantElementary(Game g)` | Children between the first-work threshold and half a school, so the first-school law is actually reached. |
| 1673 | 10 | `static Game noElementary(Path root, String name)` | ChildcareCheck's town with its elementary schools retired and their replacement warranted. |
| 1685 | 4 | `static BuildAdvice.Suggestion cardFor(Game g, BuildAdvice.Measure m)` | The advice's card for a measure, as WHAT WOULD HELP MOST offers it now; null where it offers none. |
| 1707 | 8 | `static void withRoom(Game g)` | The town fixture with room (0.7.101): its healthcare and education bills - four medical schools and a university, three times its revenue - cleared, ROOM more property tax, and its accounts refreshed; the pass reads t... |
| 1725 | 81 | `static void theWalk(Path root)` | THE RANKING, WALKED (0.7.101): with the cash for one of a building the advice ranks after its first card but not for one of the first, and no bond within the limit (the town brought just under it, nearTheLimit(); a li... |
| 1811 | 4 | `static double oneCosts(Game g, BuildAdvice.Suggestion c)` | One of a card, its ground and all (AutoBuilder.groundFor()): what the pass weighs for one; +∞ with no ground to be had. |
| 1823 | 24 | `static void overFull(Path root)` | ONLY THE ORDER'S OWN GROUND (0.7.101, Jerus's decision A5): in a town whose buildings stand on more ground than it owns, an order on ground of its own could not be placed (Game.buildStack()'s NO_LAND) - so it buys non... |
| 1852 | 6 | `static Game noGround(Path root, String name)` | The town with no ground free: its ground cut to what its buildings use (Game's land office relists for the smaller city). |
| 1860 | 4 | `static AutoBuilder.Step firstLand(AutoBuilder ab)` | The first step of the last pass that bought ground, or null. |
| 1866 | 164 | `static void theGround(Path root)` | THE GROUND IT BUYS (0.7.77): none free, at a limit of nothing and of the most, only ore on offer. |
| 2032 | 5 | `static double annualised(Game g)` | A year of GDP as SummaryScreen's Debt/GDP reads it (Pieces.annualGdp()): the history's last twelve, scaled up from fewer. |
| 2039 | 3 | `static double justOver(Game g)` | The debt limit's next step over a city's debt now (0.7.81): a limit it is within. |
| 2052 | 16 | `static double nearTheLimit(Game g)` | A town brought just under the debt limit's next step over its debt (0.7.101): a twenty-year bond on the funding page as large as keeps the city's debt within that step - found by halving, to the bond's granule - so th... |
| 2080 | 5 | `static Game repay(Game g)` | HL1 (2026-11-11): THE TOWN'S CENTRAL BANK REPAID OUT OF THE CASH IT WAS GIVEN, SO IT STANDS WITHIN THE DEBT LIMIT WHEN THE PASS READS IT. |
| 2087 | 7 | `static Game repaid(Game g)` | ...and the fixture line saying so, with the ratio it gives. |
| 2099 | 8 | `static Game overTheLimit(Game g)` | A town over the debt limit (0.7.81): a twenty-year bond for twice the default limit's years of GDP, so the city's debt is past DEFAULT_DEBT_LIMIT whatever the bond's price, and its cash back where it was - the cash to... |
| 2113 | 140 | `static void theLimit(Path root, BuildAdvice.Measure roads)` | THE LIMIT, A SHARE OF GDP (0.7.81): a bond's face is what it adds to the debt; under the limit a bond that would cross it is not taken; over it nothing is built and nothing borrowed, with the cash to pay; and with Bui... |

### 8 (lines 2254-2340)

| line | len | member | says |
|---:|---:|---|---|
| 2263 | 46 | `static void careOfEveryKind(Path root)` | Care of every kind is essential (CC1-S), and a school is not: a town spending past its revenue, short of general care, of senior care or of childcare, orders that kind with nothing weighed for its payback; the same so... |
| 2315 | 14 | `static Game deficitTown(Path root, String name, BuildAdvice.Measure retired)` | ChildcareCheck's town with every building that serves a measure retired, the auto-builder on and the town spending past its revenue - every service's bill as section 5's deficit town has it, and as much again: short o... |
| 2330 | 4 | `static AutoBuilder.Step stepFor(AutoBuilder ab, BuildAdvice.Measure m)` |  |
| 2335 | 5 | `static long siteCount(Game g)` |  |

