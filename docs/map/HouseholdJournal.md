# HouseholdJournal.java - 81 lines · 9 methods · 0 constants · model

`ham/citybuildersim/HouseholdJournal.java` - generated 2026-12-15 by CodeMap; line numbers are as of that run.

> The settled detail of Household money (HHS2). The regular save already keeps the
> payslip totals, positions, plan and grocery sale. Keep the additional entries together,
> after trading has ended. A load must never feed these transactions back to settlement.

**Uses:** [HouseholdAccounts](HouseholdAccounts.md) (3), [Household](Household.md) (3), [HouseholdBooks](HouseholdBooks.md) (2), [HouseholdBalance](HouseholdBalance.md) (1), [FamilyModel](FamilyModel.md) (1)

**Used by (3):** [DataSave](DataSave.md), [HouseholdAccounts](HouseholdAccounts.md), [HouseholdBooks](HouseholdBooks.md)

## Methods, in file order

| line | len | member | says |
|---:|---:|---|---|
| 12 | 70 | **type** `public record HouseholdJournal(Map<String, Activity> cells, List<HouseholdAccounts.FeeParts> rows, City cit...` | The settled detail of Household money (HHS2). |
| 13 | 4 | `{ ... }` |  |
| 19 | 24 | **type** `public record Activity(Household.Allocation allocation, double drawn, double borrowed, double repaid, doubl...` | Flows on the statement plus the amount the bank would still lend at the close. |
| 24 | 6 | `static Activity of(Household c)` _(in HouseholdJournal.Activity)_ |  |
| 31 | 6 | `Activity scaled(double f)` _(in HouseholdJournal.Activity)_ |  |
| 38 | 1 | `public boolean cutOff()` _(in HouseholdJournal.Activity)_ |  |
| 39 | 3 | `public boolean planCapped(Household c)` _(in HouseholdJournal.Activity)_ |  |
| 45 | 15 | **type** `public record City(double contributionRate, double eiRate, double healthRate, double pensionPerSenior, doub...` | Effective rates on the wages struck, even if policy changes while the player is paused. |
| 47 | 7 | `static City of(HouseholdAccounts hh)` _(in HouseholdJournal.City)_ |  |
| 55 | 4 | `City scaled(double f)` _(in HouseholdJournal.City)_ |  |
| 62 | 11 | **type** `public record Transfers(double dividends, double estatePassed, double estateRepaid, double estateWrittenOff...` | The trades and transfers shown alongside the city totals, plus households who had to share. |
| 64 | 4 | `static Transfers of(HouseholdBalance bal, FamilyModel families)` _(in HouseholdJournal.Transfers)_ |  |
| 69 | 3 | `Transfers scaled(double f)` _(in HouseholdJournal.Transfers)_ |  |
| 74 | 7 | `HouseholdJournal scaled(double f)` |  |

