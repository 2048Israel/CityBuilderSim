# HousingInventory.java - 347 lines · 37 methods · 1 constants · model

`ham/citybuildersim/HousingInventory.java` - generated 2026-12-01 by CodeMap; line numbers are as of that run.

> Aggregate housing titles, occupants and listings over the physical stacks.
> WHY (RES2): listings and titles partition existing homes; neither creates
> structures. One equivalent service cohort per recipe is sufficient until
> HO1 introduces differing obligations. No row depends on represented count.

**Uses:** [HousingRecipe](HousingRecipe.md) (17), [BuildingsStacks](BuildingsStacks.md) (10), [BuildingsTemplate](BuildingsTemplate.md) (1)

**Used by (21):** [BuildCardCheck](BuildCardCheck.md), [BuildingManager](BuildingManager.md), [DataSave](DataSave.md), [EconomyManager](EconomyManager.md), [FamilyModel](FamilyModel.md), [Game](Game.md), [HomeMarket](HomeMarket.md), [HomeMarketCheck](HomeMarketCheck.md), [HouseholdBalance](HouseholdBalance.md), [HousingChoice](HousingChoice.md), [HousingChoiceCheck](HousingChoiceCheck.md), [HousingInventoryCheck](HousingInventoryCheck.md), [HousingMarket](HousingMarket.md), [HousingMarketCheck](HousingMarketCheck.md), [InvestCheck](InvestCheck.md), [MonetaryCheck](MonetaryCheck.md), [Parking](Parking.md), [ParkingCheck](ParkingCheck.md), [ReadPathCheck](ReadPathCheck.md), [RealEstate](RealEstate.md), [SaveFileCheck](SaveFileCheck.md)

## Enum constants

| line | constant | says |
|---:|---|---|
| 19 | `HousingInventory.Owner.REAL_ESTATE` |  |
| 19 | `HousingInventory.Owner.HOUSEHOLD` |  |
| 19 | `HousingInventory.Owner.ESTATE` |  |
| 19 | `HousingInventory.Owner.OUTBOUND` |  |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 18 | `HousingInventory.FOUNDING_PLACES` | `100` | The founding places are an endowment, without saleable front doors. |

## Fields (state)

| line | field | says |
|---:|---|---|
| 30 | `public int recipe` |  |
| 31 | `public String dwelling` |  |
| 32 | `public Owner owner` |  |
| 33 | `public double owned, occupied, listedVacant, listedOccupied` |  |
| 44 | `private final Supplier<List<BuildingsStacks>> stacks` |  |
| 45 | `private final LongSupplier endowments` |  |
| 46 | `private final Map<Key, Map<Owner, Holding>> holdings` |  |
| 304 | `private java.util.function.IntConsumer onPhysicalChange` | Told the recipe whose standing structures have just changed (HO1): what is common to them is shared by the titles over what stands now (HomeMarket.physicalChanged()). |

## Methods, in file order

| line | len | member | says |
|---:|---:|---|---|
| 16 | 332 | **type** `public final class HousingInventory` | Aggregate housing titles, occupants and listings over the physical stacks. |
| 19 | 1 | **type** `public enum Owner` |  |
| 20 | 1 | **type** `public record Key(int recipe, String dwelling)` |  |
| 21 | 5 | **type** `public record Stock(Key key, HousingRecipe recipe, HousingRecipe.Dwelling dwelling, long structures, long p...` |  |
| 23 | 1 | `public double homes()` _(in HousingInventory.Stock)_ |  |
| 24 | 1 | `public double pipeline()` _(in HousingInventory.Stock)_ |  |
| 26 | 1 | **type** `public record Allocation(double structure, double land, double collateral)` |  |
| 29 | 14 | **type** `public static final class Holding` | A saved class/owner cohort. |
| 34 | 1 | `public Holding()` _(in HousingInventory.Holding)_ |  |
| 35 | 1 | `Holding(Key key, Owner owner)` _(in HousingInventory.Holding)_ |  |
| 36 | 6 | `Holding copy()` _(in HousingInventory.Holding)_ |  |
| 48 | 3 | `HousingInventory(Supplier<List<BuildingsStacks>> stacks, LongSupplier endowments)` |  |
| 53 | 11 | `public List<Stock> stock()` | Physical recipe/service cohorts, including sites; a read never caches or trades. |
| 66 | 8 | `private Stock stock(Key key)` | One class of stock(), the first of its key, without the list of the others. |
| 74 | 4 | `private Holding held(Key key, Owner owner)` |  |
| 78 | 4 | `private Holding writable(Key key, Owner owner)` |  |
| 82 | 3 | `private static void quantity(double n)` |  |
| 85 | 1 | `private static double tolerance(double n)` |  |
| 87 | 13 | `public double owned(Key key, Owner owner)` |  |
| 100 | 4 | `public double occupied(Key key, Owner owner)` |  |
| 104 | 1 | `public double vacant(Key key, Owner owner)` |  |
| 105 | 4 | `public double listed(Key key, Owner owner, boolean occupied)` |  |
| 109 | 1 | `public long foundingCapacity()` |  |
| 110 | 5 | `public long homes()` |  |
| 115 | 5 | `public long pipelineHomes()` |  |
| 120 | 7 | `public long capacity()` |  |
| 128 | 15 | `public double ownedCapacity(Owner owner, boolean includePipeline)` | The RE portfolio includes its sites, but never the founding endowment. |
| 143 | 8 | `public long[] homesBySize()` |  |
| 153 | 9 | `public void occupy(Key key, Owner owner, double amount)` | Explicit occupancy input; listings cannot exceed either occupied or vacant stock. |
| 162 | 8 | `public void list(Key key, Owner owner, double vacant, double occupied)` |  |
| 172 | 16 | `public void transfer(Key key, Owner from, Owner to, double amount, double occupied)` | Atomic title transfer, retaining the stated occupied quantity; no money or physical work. |
| 190 | 9 | `public Allocation allocate(Key key, Owner owner, double amount, double structure, double land, double collateral)` | Fixed title weights partition actual project books/collateral for a later funded sale. |
| 203 | 25 | `public void match(double[] occupiedBySize)` | Legacy match input by size, distributed evenly across equivalent class doors. |
| 230 | 14 | `public void matchClasses(Map<Key, Double> occupied)` | Typed version of the monthly match, preserving conveyed occupants and listing subsets. |
| 246 | 9 | `boolean mayRemove(BuildingsStacks stack, long amount)` | Physical removal cannot destroy a title already conveyed to another owner. |
| 256 | 8 | `long removable(BuildingsStacks stack)` | How many of a stack's structures may physically go: those Real Estate's own titles still make whole, all of them where it holds no homes. |
| 269 | 19 | `void destroy(BuildingsStacks stack, long structures, long exposed)` | The titles of structures about to be lost, whoever holds them (HO1; Game.homesDestroyed()): every holder's homes of the template fall in the share that goes of the `exposed` structures (those no demolition is ordered ... |
| 288 | 14 | `void physicalChanged(BuildingsStacks stack)` |  |
| 305 | 1 | `void onPhysicalChange(java.util.function.IntConsumer told)` |  |
| 307 | 5 | `private void coalesce()` |  |
| 313 | 1 | `void clear()` | A new city clears assignments together with the physical stacks. |
| 314 | 5 | `public List<Holding> forSave()` |  |
| 320 | 27 | `public void restore(List<Holding> saved)` | Validates the whole saved matrix before replacing it; no reconstruction of economic flows. |

