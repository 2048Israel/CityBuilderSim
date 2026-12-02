# HousingChoiceCheck.java - 516 lines · 21 methods · 0 constants · harnesses

`ham/citybuildersim/HousingChoiceCheck.java` - generated 2026-12-02 by CodeMap; line numbers are as of that run.

> Caused cardinality, budget, preference, incumbent and fair-tie findings for typed housing.
> WHY (RES3): neither a pooled price nor a catalogue table proves who obtains an actual home.

**Uses:** [HousingChoice](HousingChoice.md) (162), [FamilyModel](FamilyModel.md) (21), [HousingMarket](HousingMarket.md) (10), [Game](Game.md) (7), [HousingInventory](HousingInventory.md) (6), [HouseholdBalance](HouseholdBalance.md) (2), [GameFiles](GameFiles.md) (2)

## Fields (state)

| line | field | says |
|---:|---|---|
| 10 | `static int fails` |  |

## Methods, in file order

| line | len | member | says |
|---:|---:|---|---|
| 9 | 508 | **type** `public final class HousingChoiceCheck` | Caused cardinality, budget, preference, incumbent and fair-tie findings for typed housing. |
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
| 255 | 14 | `static HousingChoice.Result doubleGuests(Game game, List<HousingChoice.Demand> demands, List<HousingChoice.Offer> offers, List<...` |  |
| 270 | 42 | `static void groupingBoundaries()` |  |
| 313 | 11 | `static HousingChoice.Result hostBook(Game game, int key, double tiny, boolean unfitAlternative) throws ReflectiveOperationExcep...` |  |
| 325 | 23 | `static void hostRoomRounding()` |  |
| 349 | 18 | `static void residualOutcomes()` |  |
| 367 | 50 | `static void normalResiduals()` |  |
| 419 | 97 | `public static void main(String[] args)` |  |

