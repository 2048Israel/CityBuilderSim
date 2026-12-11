# CardCheck.java - 594 lines · 16 methods · 0 constants · harnesses

`ham/citybuildersim/CardCheck.java` - generated 2026-12-11 by CodeMap; line numbers are as of that run.

> Cards inside a household cell: shapes, shocks, minimums, arrears, and the bank (HC1).
> WHY: a cell average used to discharge all its neighbours and conceal thin buffers.
> Every edge is caused with the household's own inputs; money is checked as an identity.

**Uses:** [Bank](Bank.md) (41), [WorkingHousehold](WorkingHousehold.md) (24), [PayTier](PayTier.md) (21), [FamilyStructure](FamilyStructure.md) (19), [HouseholdBalance](HouseholdBalance.md) (19), [Household](Household.md) (16), [CellSpread](CellSpread.md) (12), [Game](Game.md) (8), [MoneyAudit](MoneyAudit.md) (8), [CreditRules](CreditRules.md) (8), [HouseholdFlowCheck](HouseholdFlowCheck.md) (6), [DebtStatistics](DebtStatistics.md) (5), [BusinessServices](BusinessServices.md) (4), [Good](Good.md) (3), [SaveFileCheck](SaveFileCheck.md) (3), [GameVersion](GameVersion.md) (2), [LongPlaytest](LongPlaytest.md) (2), [GameFiles](GameFiles.md) (2), [Sector](Sector.md) (2), [DecisionLog](DecisionLog.md) (2), [BusinessDebtManager](BusinessDebtManager.md) (1), [DebtManager](DebtManager.md) (1), [Equity](Equity.md) (1), [PopulationCohorts](PopulationCohorts.md) (1), [HouseholdMemoryCheck](HouseholdMemoryCheck.md) (1), [AdultStage](AdultStage.md) (1), [AgeBand](AgeBand.md) (1)

**Used by (3):** [HousingMarketCheck](HousingMarketCheck.md), [PackageCheck](PackageCheck.md), [SaveFileCheck](SaveFileCheck.md)

## Fields (state)

| line | field | says |
|---:|---|---|
| 13 | `static int fails` |  |

## Methods, in file order

| line | len | member | says |
|---:|---:|---|---|
| 12 | 583 | **type** `public final class CardCheck` | Cards inside a household cell: shapes, shocks, minimums, arrears, and the bank (HC1). |
| 14 | 3 | `static void check(String label, boolean pass)` |  |
| 17 | 3 | `static void close(String label, double got, double want, double tolerance)` |  |
| 20 | 5 | `static WorkingHousehold cell(double income, double savings, double debt, double holders)` |  |
| 25 | 26 | `static void spread()` |  |
| 52 | 19 | `static void closedLender()` | A lender can stay closed while borrowers' exclusion shares age normally. |
| 72 | 28 | `static void brokerRounding()` | A pure imported broker has no profit to list, at either currency scale. |
| 100 | 47 | `static void month()` |  |
| 147 | 41 | `static void chargeOff()` |  |
| 188 | 26 | `static void save()` |  |
| 214 | 15 | `static void neighbours()` |  |
| 229 | 17 | `static void census()` |  |
| 246 | 84 | `static void city()` |  |
| 337 | 151 | `static void levers()` | HO4: the city's CreditRules reach the card. |
| 489 | 9 | `public static void main(String[] args)` |  |
| 499 | 61 | `static void reviewFlows()` |  |
| 562 | 32 | `static boolean continues(Game live, Game loaded)` | Advance both real cities; a matching reload must also make the same next month. |

