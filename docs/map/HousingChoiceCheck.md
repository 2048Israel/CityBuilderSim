# HousingChoiceCheck.java - 847 lines · 39 methods · 0 constants · harnesses

`ham/citybuildersim/HousingChoiceCheck.java` - generated 2026-12-18 by CodeMap; line numbers are as of that run.

> Caused cardinality, budget, preference, incumbent and fair-tie findings for typed housing.
> WHY (RES3): neither a pooled price nor a catalogue table proves who obtains an actual home.

**Uses:** [HousingChoice](HousingChoice.md) (196), [FamilyModel](FamilyModel.md) (39), [Game](Game.md) (32), [HousingMarket](HousingMarket.md) (29), [HousingInventory](HousingInventory.md) (9), [GameFiles](GameFiles.md) (7), [UnemployedHousehold](UnemployedHousehold.md) (4), [StudentHousehold](StudentHousehold.md) (3), [MoneyAudit](MoneyAudit.md) (3), [Founding](Founding.md) (3), [HouseholdBalance](HouseholdBalance.md) (2), [LongPlaytest](LongPlaytest.md) (2), [WorkingHousehold](WorkingHousehold.md) (2), [FamilyStructure](FamilyStructure.md) (2), [HousingRecipe](HousingRecipe.md) (1), [WorldEconomy](WorldEconomy.md) (1)

## Fields (state)

| line | field | says |
|---:|---|---|
| 10 | `static int fails` |  |
| 506 | `private final List<HousingChoice.Lease> rows` |  |
| 507 | `private int visits` |  |

## Methods, in file order

| line | len | member | says |
|---:|---:|---|---|
| 9 | 839 | **type** `public final class HousingChoiceCheck` | Caused cardinality, budget, preference, incumbent and fair-tie findings for typed housing. |
| 11 | 1 | `static void check(String label, boolean yes)` |  |
| 12 | 1 | `static void near(String label, double a, double b)` |  |
| 13 | 1 | `static HousingChoice.Demand d(String key, double n, int size, int children, int tier, double budget)` |  |
| 14 | 2 | `static HousingChoice.Offer o(String key, double n, int size, double area, double quality, double garden, boolean accessible, do...` |  |
| 16 | 1 | `static double count(HousingChoice.Result r, String cell, String home)` |  |
| 17 | 1 | `static HousingChoice.Result clear(List<HousingChoice.Demand> d, List<HousingChoice.Offer> o)` |  |
| 18 | 16 | `static void retainedHalfLeases()` |  |
| 35 | 14 | `static void mixedContracts()` |  |
| 49 | 1 | `static List<HousingChoice.Lease> canonical(List<HousingChoice.Lease> leases)` |  |
| 50 | 58 | `static void paidExcessContracts()` |  |
| 113 | 32 | `static void crowdedTotals()` | What is crowded still once the paid excess has doors of its own (HO1, 2026-12-01: KeptCheck's city stopped its month here on the gate box). |
| 145 | 27 | `static void fractionalExcessBook()` |  |
| 173 | 21 | `static void tenureFollowsThePeople()` | Tenure (RES3c, 2026-11-25): the doors follow the people across cells, and a sitter keeps its door within the census line. |
| 196 | 58 | `static void emergencyRounding()` | A paid door's subtraction residue must not change the free host places' rationing. |
| 256 | 53 | `static void emergencySharingCommit()` | Allocated flow is real even when an equivalent pool's share is below census residue resolution. |
| 311 | 14 | `static HousingMarket sharingPhase(Game game, List<HousingChoice.Demand> demands, List<HousingChoice.Offer> offers, List<Housing...` | Runs the sharing phase from a validated book and publishes its unchanged output by clear()'s own steps. |
| 326 | 14 | `static void sharingBook(String label, HousingMarket market, List<HousingChoice.Offer> offers)` |  |
| 342 | 50 | `static void emergencySharingControls()` | The existing census clamp is exercised within its own tolerance, before normal hosts or guest donations are committed. |
| 393 | 14 | `static HousingChoice.Result doubleGuests(Game game, List<HousingChoice.Demand> demands, List<HousingChoice.Offer> offers, List<...` |  |
| 408 | 42 | `static void groupingBoundaries()` |  |
| 451 | 11 | `static HousingChoice.Result hostBook(Game game, int key, double tiny, boolean unfitAlternative) throws ReflectiveOperationExcep...` |  |
| 463 | 23 | `static void hostRoomRounding()` |  |
| 487 | 18 | `static void residualOutcomes()` |  |
| 505 | 18 | **type** `private static final class CountedLeaseBook extends AbstractList<HousingChoice.Lease>` |  |
| 509 | 3 | `CountedLeaseBook(List<HousingChoice.Lease> rows)` _(in HousingChoiceCheck.CountedLeaseBook)_ |  |
| 513 | 5 | `public HousingChoice.Lease get(int index)` _(in HousingChoiceCheck.CountedLeaseBook)_ |  |
| 519 | 3 | `public int size()` _(in HousingChoiceCheck.CountedLeaseBook)_ |  |
| 524 | 27 | `static void summaryLeaseVisits()` |  |
| 552 | 50 | `static void normalResiduals()` |  |
| 604 | 1 | `private static HousingMarket nativeMarket(Game g)` |  |
| 605 | 4 | `private static void nativeCount(String label, double actual, double expected)` |  |
| 609 | 3 | `private static void nativeMoney(String label, double actual, double expected)` |  |
| 612 | 5 | `private static void nativeBuild(Game g, String name, long quantity)` |  |
| 617 | 6 | `private static void nativeConstruction(Game g, String label)` |  |
| 623 | 46 | `private static void nativeBook(Game g, String label)` |  |
| 669 | 9 | `private static void nativeAudits(Game g, String label)` |  |
| 678 | 6 | `private static void nativeArray(String label, double[] a, double[] b)` |  |
| 684 | 10 | `private static void nativePersisted(Game live, Game loaded, String label)` |  |
| 695 | 50 | `private static void nativeContinuation()` | Native production cause nearest the exact boundary control; the old class may also pass this city. |
| 746 | 101 | `public static void main(String[] args)` |  |

