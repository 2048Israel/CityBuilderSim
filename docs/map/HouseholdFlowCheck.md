# HouseholdFlowCheck.java - 939 lines · 25 methods · 5 constants · harnesses

`ham/citybuildersim/HouseholdFlowCheck.java` - generated 2026-12-12 by CodeMap; line numbers are as of that run.

> Money follows people: the households' balance carries each month's own flows
> - the retiring, the ageing on, the dead and the leavers - with the stocks
> they hold, before the census pool nets what is left (HS1).
> 
> WHY, AND WHAT THE OLD READING GOT WRONG. The pool sees only each cell's net
> change, so a retiring couple's savings stayed in their pay row for whoever
> joined it, a household coming into the retired row was handed whatever the
> strangers leaving other rows released, the survivor of a senior couple kept
> half, and a leaver's money stayed in the city whenever any cell grew. Every
> fixture below CAUSES one flow and puts a competing claimant in the same
> tier, a cell that grows by exactly the households the flow takes out of the
> row, so a pool that read the net change alone would hand the money to the
> wrong cell. Sections 1 to 7 run the month's census alone
> (HouseholdBalance.censusOnly()), with no month settled and nobody arriving
> with a buffer, so every figure is exact; section 8 counts the flows in a
> real city's months.
> 
> WHAT THIS HAS TO PROVE:
> 
>   1. A QUIET MONTH MOVES NOTHING. A balance holding stocks, no flow set and
>      a census equal to its counts comes out with every stock's total as it
>      was and every flow record at nought.
> 
>   2. A RETIREMENT AND AN AGEING ON CARRY THE CELL'S AVERAGE, stock by stock,
>      into the retired cell of the SAME FORMER TIER, and the cell they leave
>      keeps its average on fewer households.
> 
>   3. A PARTNER'S DEATH LEAVES THE SURVIVOR EVERYTHING: the household goes
>      whole to the alone cell of its row and tier, a working couple with a
>      child to the single parents; nothing is written off and no estate
>      passes.
> 
>   4. AN ESTATE REACHES THE TIER'S WORKING HOUSEHOLDS, the debt settled
>      from the savings, the shortfall and the student loan written off, the
>      rest passed in kind by grown-ups - and, with no heir of the tier, to
>      every working cell.
> 
>   5. A LEAVER TAKES THE AVERAGE OUT of the city, stock by stock, into the
>      record of each, and the evicted who give up leave the cell they were
>      taken from.
> 
>   6. EVERY STOCK IS CONSERVED, all the flows at once on one mixed fixture,
>      with a reshuffle no flow explains: what is held after, and what left
>      the city, is what was held before.
> 
>   7. THE ORPHANS WEIGH BY THEIR PEOPLE (OH1): a shrinking orphan cell's
>      stocks go to the city and no longer vanish, and a growing one claims
>      from the pool and makes nothing - but never a debt, a student loan or
>      a car (HS1's review).
> 
>   8. COUNTED IN A REAL RUN: the flows move savings in a city's months, and
>      the pool is left what no flow explains.
> 
>   9. WHAT A HOUSEHOLD REMEMBERS GOES WITH IT (PH1). The last sale as it
>      lived it, the year's investment income its food assistance is judged
>      on and the most it may owe were its cell's, so a household was counted
>      hungry, means-tested and rationed at the figures of whoever stood in
>      its cell before it: 103 people off EI came into a cell of 2^-43
>      households whose last month was hungry, and were. The fixtures move
>      households into that dust, into a real cell that went hungry, and out
> ... (4 more lines in the source)

**Uses:** [FamilyStructure](FamilyStructure.md) (103), [PayTier](PayTier.md) (85), [Household](Household.md) (76), [HouseholdBalance](HouseholdBalance.md) (36), [UnemployedHousehold](UnemployedHousehold.md) (17), [CityNeeds](CityNeeds.md) (8), [LongPlaytest](LongPlaytest.md) (6), [Pieces](Pieces.md) (5), [AgeBand](AgeBand.md) (4), [AdultStage](AdultStage.md) (3), [GameFiles](GameFiles.md) (2), [Game](Game.md) (2), [Equity](Equity.md) (1), [TempDirs](TempDirs.md) (1), [PriceLevel](PriceLevel.md) (1)

**Used by (4):** [CapitalGainsCheck](CapitalGainsCheck.md), [CardCheck](CardCheck.md), [HomeMarketCheck](HomeMarketCheck.md), [HouseholdStageCheck](HouseholdStageCheck.md)

## Sections

| line | section |
|---:|---|
| 291 | · 1. a quiet month moves nothing |
| 343 | · 2. a retirement and an ageing on carry the average |
| 427 | · 3. a partner's death leaves the survivor everything |
| 474 | · 4. an estate reaches the tier's working households |
| 534 | · 5. a leaver takes the average out |
| 583 | · 6. every stock is conserved |
| 636 | · 7. the orphans weigh by their people |
| 690 | · 8. counted in a real run |
| 751 | · 9. what a household remembers goes with it (PH1) |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 86 | `HouseholdFlowCheck.TOLERANCE` | `1e-9` | How close two figures must be, relative to the larger of the want and one: a stock is carried as an average times a count, so it is exact to the cent far inside this. |
| 125 | `HouseholdFlowCheck.STOCK_NAMES` | `{ "savings", "debt", "shares, every company", "dollars abroad", "student loan...` | The stocks the conservation reads, named: the paper is left out (a bare fixture's leavers' paper has no record). |
| 126 | `HouseholdFlowCheck.STOCKS` | `List.of(c -> c.savings, c -> c.debt, HouseholdFlowCheck : : sharesOf, c -> c....` |  |
| 129 | `HouseholdFlowCheck.KINDS` | `{ "retiring", "ageing on", "partner dies", "dying alone", "leaving", "moving ...` |  |
| 279 | `HouseholdFlowCheck.DUST` | `0x1p - 43` | The households PH1's dust cell held: what a pool's last digit made of nobody. |

## Fields (state)

| line | field | says |
|---:|---|---|
| 81 | `static int fails` |  |
| 82 | `static PrintStream out` |  |
| 83 | `static PrintStream quiet` |  |
| 192 | `final HouseholdBalance bal` |  |
| 193 | `private final double[][] census` |  |
| 195 | `private final double[][] youngCensus` | The young's census, cell by cell (HS2): the census above is the established's and the retired's. |
| 196 | `private final Map<Household, Double> outside` |  |

## Methods, in file order

| line | len | member | says |
|---:|---:|---|---|
| 79 | 861 | **type** `public class HouseholdFlowCheck` | Money follows people: the households' balance carries each month's own flows - the retiring, the ageing on, the dead and the leavers - with the stocks they hold, before the census pool nets what is left (HS1). |
| 88 | 5 | `static void check(String label, double got, double want)` |  |
| 94 | 4 | `static void assertTrue(String label, boolean ok)` |  |
| 99 | 5 | `static void quietly(Runnable r)` |  |
| 106 | 5 | `static double across(HouseholdBalance b, ToDoubleFunction<Household> perHousehold)` | One stock across every cell: per household times households. |
| 113 | 3 | `static double total(Household c, ToDoubleFunction<Household> stock)` | One cell's total of a stock. |
| 118 | 5 | `static double sharesOf(Household c)` | Every company's shares in one cell, a household's. |
| 132 | 11 | `static Household holds(Household c, double savings, double debt, double shares, double abroad, double loans, double cars, doubl...` | What the cell holds, a household's of each stock. |
| 145 | 3 | `static Household fill(Household c, double k)` | A cell holding some of everything, in proportion to k. |
| 150 | 5 | `static double[] held(HouseholdBalance b)` | What the city holds of each stock in STOCKS. |
| 156 | 5 | `static double sharesTakenAway(HouseholdBalance b)` |  |
| 163 | 9 | `static double[] left(HouseholdBalance b)` | What left the city of each stock in STOCKS, the estates' repayments among the savings and the debt. |
| 174 | 8 | `static boolean nothingElseIn(HouseholdBalance b, FamilyStructure shape, Household...except)` | True when no cell of the shape, but the ones named, holds a household or a stock. |
| 191 | 78 | **type** `static final class Town` | A fixture: a balance, and the census the month ends on. |
| 199 | 6 | `Household youngCell(FamilyStructure shape, PayTier tier, double households)` _(in HouseholdFlowCheck.Town)_ | A young working cell of this many households (HS2), expected to be as many at the census. |
| 207 | 7 | `Household cell(FamilyStructure shape, PayTier tier, double households)` _(in HouseholdFlowCheck.Town)_ | A family cell of this many households, expected to be as many at the census. |
| 216 | 4 | `Town expect(FamilyStructure shape, PayTier tier, double households)` _(in HouseholdFlowCheck.Town)_ | The census's count for a working cell. |
| 222 | 4 | `Town expectRetired(FamilyStructure shape, double total)` _(in HouseholdFlowCheck.Town)_ | ...a retired shape's total, every former tier together. |
| 228 | 4 | `Household outsideCell(Household c, double households)` _(in HouseholdFlowCheck.Town)_ | An outside cell of this many households, expected to be as many. |
| 234 | 4 | `Town expectOutside(Household c, double households)` _(in HouseholdFlowCheck.Town)_ | The census's count for an outside cell. |
| 240 | 8 | `Town drift(double factor)` _(in HouseholdFlowCheck.Town)_ | Every count the census holds, scaled: the reshuffles no flow explains. |
| 250 | 4 | `void run()` _(in HouseholdFlowCheck.Town)_ | The month's census alone, as the balance reads it. |
| 256 | 5 | `void settle()` _(in HouseholdFlowCheck.Town)_ | The month settled with nothing in it but the census: what counts the hungry (PH1). |
| 262 | 6 | `private HouseholdBalance.Census census()` _(in HouseholdFlowCheck.Town)_ |  |
| 271 | 6 | `static Household ate(Household c, double shortBy, double shortAtFull)` | A cell whose last sale left `shortBy` of its baskets unbought, and `shortAtFull` of them with the shelves full. |
| 282 | 3 | `static boolean isZero(double x)` | True for a figure that is nought to the tolerance. |
| 286 | 653 | `public static void main(String[] args) throws Exception` |  |

