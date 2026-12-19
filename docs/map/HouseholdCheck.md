# HouseholdCheck.java - 2,210 lines · 22 methods · 11 constants · harnesses

`ham/citybuildersim/HouseholdCheck.java` - generated 2026-12-19 by CodeMap; line numbers are as of that run.

> Verifies the residents' books and the demolition log.
> 
> The household statement is the last missing side of this economy's ledger, so
> what matters most here is that it is the OTHER SIDE of figures that already
> exist rather than a second, differently-computed version of them. If the
> people can be shown paying a different rent from the one landlords are shown
> receiving, the statement is worse than useless.
> 
> Three sections CAUSE their conditions (FS16) where they once read them off a
> played town: the flatshare section on a one-tier town's family model and
> hand-struck books (flatshareTown(), flatshareBooks()), the real deposit
> rate on a founding handed the rate savers are paid (handSavingAReturn()),
> and the commute on a bus town whose homes are handed cars (Household.cars).

**Uses:** [PayTier](PayTier.md) (128), [HouseholdBalance](HouseholdBalance.md) (101), [FamilyStructure](FamilyStructure.md) (96), [Household](Household.md) (64), [HouseholdAccounts](HouseholdAccounts.md) (63), [HouseholdFlow](HouseholdFlow.md) (43), [FamilyModel](FamilyModel.md) (27), [SocialSecurity](SocialSecurity.md) (15), [UnemployedHousehold](UnemployedHousehold.md) (11), [AdultStage](AdultStage.md) (10), [DemolitionLog](DemolitionLog.md) (9), [Sankey](Sankey.md) (9), [TaxPolicy](TaxPolicy.md) (8), [BuildingsTemplate](BuildingsTemplate.md) (7), [PriceLevel](PriceLevel.md) (7), [Statement](Statement.md) (7), [HouseholdBooks](HouseholdBooks.md) (7), [RealEstate](RealEstate.md) (6), [Equity](Equity.md) (5), [RetiredHousehold](RetiredHousehold.md) (4), [WorkingHousehold](WorkingHousehold.md) (4), [Game](Game.md) (4), [WageBand](WageBand.md) (3), [BuildingManager](BuildingManager.md) (3), [StudentHousehold](StudentHousehold.md) (3), [BuildingType](BuildingType.md) (3), [MonetaryCheck](MonetaryCheck.md) (3), [NationalAccounts](NationalAccounts.md) (2), [Bank](Bank.md) (2), [Sectors](Sectors.md) (2)... and 6 more

## Sections

| line | section |
|---:|---|
| 122 | · 1. the statement |
| 144 | · 2. spending more than they earn |
| 166 | · 3. accumulating |
| 184 | · 4. per head |
| 208 | · 5. it is the other side of consumption |
| 226 | · 6. the demolition log |
| 254 | · 7. it fades out |
| 286 | · 8. the same books, per tier |
| 418 | · 9. rent is per home, not per head |
| 496 | · 10. pensions |
| 671 | · THE BUDGET CONSTRAINT |
| 825 | · SIXTY-EIGHT CELLS, AND THE MONEY FOLLOWS THE PEOPLE |
| 1172 | · POSITIVE FRACTIONAL HOUSEHOLDS OWN THEIR POSITIONS |
| 1290 | · AND WHEN THEY CANNOT AFFORD A HOME, THEY SHARE |
| 1399 | · A HOME IS A SIZE, AND A HOUSEHOLD HAS TO FIT |
| 1520 | AND WHAT IT SPENDS ANSWERS THE REAL RATE (0.7.3) |
| 1810 | THE FEES BY PART (UX20, docs/queue/UX20.md 7) |
| 1946 | MONTHS OF COVER (UX20, docs/queue/UX20.md 7) |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 71 | `HouseholdCheck.FLATSHARE_ADULTS` | `600` | Adults in the flatshare fixture's town, all in the unskilled tier: enough that its singles divide into fives. |
| 74 | `HouseholdCheck.FLATSHARE_RENT` | `400` | The rent a door pays in the flatshare fixture's books, in the game's thousands. |
| 77 | `HouseholdCheck.FLATSHARE_BASKET` | `300` | ...and the basket a head buys: living alone costs FLATSHARE_RENT + FLATSHARE_BASKET. |
| 80 | `HouseholdCheck.FLATSHARE_TAX` | `.60` | The income tax of the flatshare fixture, 60% as the town this replaced had it. |
| 83 | `HouseholdCheck.FLATSHARE_TAKE_HOME` | `500` | What one earner takes home in the flatshare fixture: a basket paid and not a home, so a single adult is priced out of living alone and five of them are not. |
| 1542 | `HouseholdCheck.HAND_REAL_RETURN` | `.03` | The real return the rate fixture hands savers: three points above nought, so the factor is one less SAVING_RESPONSE of it, well inside the floor and the ceiling. |
| 1545 | `HouseholdCheck.RATE_MONTHS` | `3` | Months the rate fixture's city is stepped with savers handed their return before the month it is read at: the audit's months. |
| 1740 | `HouseholdCheck.HAND_CARS_PER_HOME` | `1` | Cars the commute fixture hands every home: one, the ceiling of ownership a month's buyers meet (Motoring.getOwnershipCeiling() starts at 1). |
| 1743 | `HouseholdCheck.COMMUTE_MONTHS_BEFORE_CARS` | `2` | Months the commute town is played before its homes are handed cars: enough for the households to exist and the buses to be riding (fares read from the second month). |
| 1746 | `HouseholdCheck.COMMUTE_MONTHS_AFTER_CARS` | `2` | ...and the months after, before it is read: the first strikes the drivers' fuel and the second reaches the books, which carry the month before's. |
| 1818 | `HouseholdCheck.FEE_CARE` | `30, FEE_TUITION = 12, FEE_FARES = 25, FEE_FUEL = 40, FEE_INTEREST = 18, FEE_B...` | The fee fixture's bills for the unskilled row, in the game's thousands: each part's whole, split by the accounts' own rules. |

## Fields (state)

| line | field | says |
|---:|---|---|
| 20 | `static int fails` |  |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 18 | 2193 | **type** `public class HouseholdCheck` | Verifies the residents' books and the demolition log. |
| 22 | 6 | `static void check(String label, double actual, double expected)` |  |
| 29 | 4 | `static void assertTrue(String label, boolean ok)` |  |
| 35 | 5 | `static double across(HouseholdBalance b, java.util.function.ToDoubleFunction<Household> perHousehold)` | One stock across every cell: per household times households. |
| 49 | 5 | `static double shop(HouseholdBalance b, double price, double delivered)` | The shops' month for a fixture (0.7.43): every basket the households ask for at this price, or this share of them, handed over at it (HouseholdBalance.allocateGroceries(), the call Retail makes) - and what they paid, ... |
| 56 | 3 | `static double openingSavings(Household c)` | Undo the settled cash flows to read the position just after the census. |
| 61 | 3 | `static double openingDebt(Household c)` | Undo lending, fees, repayment and the charge-off to read the census's debt. |
| 66 | 3 | `static double censusWriteOff(HouseholdBalance b)` | Census/estate losses apart from the card's independently tested late pipeline. |
| 86 | 7 | `static FamilyModel flatshareTown()` | A town whose adults all work unskilled jobs: its households as the family model builds them, before any is priced out. |
| 95 | 24 | `static HouseholdAccounts flatshareBooks(FamilyModel town, double takeHomeEach)` | That town's books struck by hand: the rent a door and the basket a head set, and a wage that takes an earner home takeHomeEach after FLATSHARE_TAX. |
| 120 | 1399 | `public static void main(String[] args)` |  |

### AND WHAT IT SPENDS ANSWERS THE REAL RATE (0.7.3) (lines 1520-1809)

| line | len | member | says |
|---:|---:|---|---|
| 1548 | 3 | `static void handSavingAReturn(Game city)` | The bank is handed what it pays savers: the inflation they expect and HAND_REAL_RETURN over it. |
| 1552 | 186 | `static void whatItSpendsAnswersTheRealRate()` |  |
| 1762 | 47 | `static void theCommuteByRow()` | THE COMMUTE, BY ROW (0.7.49). |

### THE FEES BY PART (UX20, docs/queue/UX20.md 7) (lines 1810-1945)

| line | len | member | says |
|---:|---:|---|---|
| 1822 | 35 | `static HouseholdAccounts feeBooks(FamilyModel town)` | The flatshare town's books with every fee part charged to its unskilled row. |
| 1858 | 77 | `static void theFeesByPart()` |  |
| 1936 | 1 | `static double[] rowOf(int row, double v)` |  |
| 1937 | 1 | `static double poorPeople(FamilyModel t)` |  |
| 1938 | 1 | `static double poorHomes(FamilyModel t)` |  |
| 1940 | 5 | `static void close(String label, double actual, double expected, double within)` |  |

### MONTHS OF COVER (UX20, docs/queue/UX20.md 7) (lines 1946-2210)

| line | len | member | says |
|---:|---:|---|---|
| 1949 | 57 | `static void monthsOfCover()` |  |
| 2008 | 83 | `static void voucherBooks()` | HHS2. |
| 2094 | 116 | `static void everyLedger()` | Every ledger is represented, even kinds that can be empty for the whole year of GroceryCheck. |

