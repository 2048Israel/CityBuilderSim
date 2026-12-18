# HouseholdJournal.java - 87 lines · 11 methods · 0 constants · model

`ham/citybuildersim/HouseholdJournal.java` - generated 2026-12-18 by CodeMap; line numbers are as of that run.

> The settled detail of Household money (HHS2). The regular save already keeps the
> payslip totals, positions, plan and grocery sale. Keep the additional entries together,
> after trading has ended. A load must never feed these transactions back to settlement.

**Uses:** [HouseholdAccounts](HouseholdAccounts.md) (3), [Household](Household.md) (3), [HouseholdBooks](HouseholdBooks.md) (2), [HouseholdBalance](HouseholdBalance.md) (1), [FamilyModel](FamilyModel.md) (1)

**Used by (2):** [DataSave](DataSave.md), [HouseholdAccounts](HouseholdAccounts.md)

## Methods, in file order

| line | len | member | says |
|---:|---:|---|---|
| 12 | 76 | **type** `public record HouseholdJournal(Map<String, Activity> cells, List<HouseholdAccounts.FeeParts> rows, City cit...` | The settled detail of Household money (HHS2). |
| 13 | 5 | `{ ... }` |  |
| 20 | 1 | `public Map<String, Activity> cells()` | Restrict the caller's view only. |
| 22 | 1 | `Activity activity(String key)` |  |
| 25 | 24 | **type** `public record Activity(Household.Allocation allocation, double drawn, double borrowed, double repaid, doubl...` | Flows on the statement plus the amount the bank would still lend at the close. |
| 30 | 6 | `static Activity of(Household c)` _(in HouseholdJournal.Activity)_ |  |
| 37 | 6 | `Activity scaled(double f)` _(in HouseholdJournal.Activity)_ |  |
| 44 | 1 | `public boolean cutOff()` _(in HouseholdJournal.Activity)_ |  |
| 45 | 3 | `public boolean planCapped(Household c, double moneyUnit)` _(in HouseholdJournal.Activity)_ |  |
| 51 | 15 | **type** `public record City(double contributionRate, double eiRate, double healthRate, double pensionPerSenior, doub...` | Effective rates on the wages struck, even if policy changes while the player is paused. |
| 53 | 7 | `static City of(HouseholdAccounts hh)` _(in HouseholdJournal.City)_ |  |
| 61 | 4 | `City scaled(double f)` _(in HouseholdJournal.City)_ |  |
| 68 | 11 | **type** `public record Transfers(double dividends, double estatePassed, double estateRepaid, double estateWrittenOff...` | The trades and transfers shown alongside the city totals, plus households who had to share. |
| 70 | 4 | `static Transfers of(HouseholdBalance bal, FamilyModel families)` _(in HouseholdJournal.Transfers)_ |  |
| 75 | 3 | `Transfers scaled(double f)` _(in HouseholdJournal.Transfers)_ |  |
| 80 | 7 | `HouseholdJournal scaled(double f)` |  |

