# HousingChoiceCheck.java - 572 lines · 22 methods · 0 constants · harnesses

`ham/citybuildersim/HousingChoiceCheck.java` - generated 2026-12-02 by CodeMap; line numbers are as of that run.

> Caused cardinality, budget, preference, incumbent and fair-tie findings for typed housing.
> WHY (RES3): neither a pooled price nor a catalogue table proves who obtains an actual home.

**Uses:** [HousingChoice](HousingChoice.md) (167), [FamilyModel](FamilyModel.md) (26), [HousingMarket](HousingMarket.md) (18), [Game](Game.md) (10), [HousingInventory](HousingInventory.md) (6), [GameFiles](GameFiles.md) (3), [HouseholdBalance](HouseholdBalance.md) (2), [UnemployedHousehold](UnemployedHousehold.md) (2), [StudentHousehold](StudentHousehold.md) (1)

## Fields (state)

| line | field | says |
|---:|---|---|
| 10 | `static int fails` |  |

## Methods, in file order

| line | len | member | says |
|---:|---:|---|---|
| 9 | 564 | **type** `public final class HousingChoiceCheck` | Caused cardinality, budget, preference, incumbent and fair-tie findings for typed housing. |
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
| 310 | 14 | `static HousingChoice.Result doubleGuests(Game game, List<HousingChoice.Demand> demands, List<HousingChoice.Offer> offers, List<...` |  |
| 325 | 42 | `static void groupingBoundaries()` |  |
| 368 | 11 | `static HousingChoice.Result hostBook(Game game, int key, double tiny, boolean unfitAlternative) throws ReflectiveOperationExcep...` |  |
| 380 | 23 | `static void hostRoomRounding()` |  |
| 404 | 18 | `static void residualOutcomes()` |  |
| 422 | 50 | `static void normalResiduals()` |  |
| 474 | 98 | `public static void main(String[] args)` |  |

