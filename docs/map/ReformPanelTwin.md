# ReformPanelTwin.java - 199 lines · 13 methods · 0 constants · model

`ham/citybuildersim/ReformPanelTwin.java` - generated 2026-12-19 by CodeMap; line numbers are as of that run.

> The money shown on bank, housing and schooling panels survives a currency reform.

**Uses:** [CentralBankStatements](CentralBankStatements.md) (14), [Bank](Bank.md) (9), [BankView](BankView.md) (8), [Game](Game.md) (6), [HousingView](HousingView.md) (4), [HomeMarket](HomeMarket.md) (4), [Parking](Parking.md) (4), [CentralBank](CentralBank.md) (3), [SectorStatements](SectorStatements.md) (3), [HousingPicture](HousingPicture.md) (2), [IndustryPicture](IndustryPicture.md) (2), [AdultStage](AdultStage.md) (2), [EducationType](EducationType.md) (2), [DenominationCheck](DenominationCheck.md) (1), [Denomination](Denomination.md) (1), [GameFiles](GameFiles.md) (1), [BuildingManager](BuildingManager.md) (1), [HousingForms](HousingForms.md) (1), [Sectors](Sectors.md) (1)

**Used by (1):** [ReformTwin](ReformTwin.md)

## Methods, in file order

| line | len | member | says |
|---:|---:|---|---|
| 11 | 189 | **type** `final class ReformPanelTwin` | The money shown on bank, housing and schooling panels survives a currency reform. |
| 13 | 1 | `private ReformPanelTwin()` |  |
| 15 | 17 | `static void check()` |  |
| 33 | 57 | `private static Game city(String name)` |  |
| 91 | 9 | `private static void setRecordedMoney(Object ledger, String name, double amount)` |  |
| 101 | 20 | `private static void commercialBank(String label, Bank before, Bank after, double unit)` |  |
| 122 | 7 | `private static void bankBars(String label, double a, double b, double reformA, double reformB, double unit)` |  |
| 130 | 17 | `private static void centralBank(String label, CentralBank before, CentralBank after, double unit)` |  |
| 148 | 4 | `private static void residual(String label, SectorStatements.Row before, SectorStatements.Row after, double unit)` |  |
| 153 | 21 | `private static void housing(String label, HousingView.View before, HousingView.View after, double unit)` |  |
| 175 | 3 | `private static boolean hasRow(IndustryPicture.Cell cell, String label)` |  |
| 179 | 3 | `private static boolean hot(IndustryPicture.Cell cell, String label)` |  |
| 183 | 11 | `private static void schooling(String label, Game plain, Game reformed, double unit)` |  |
| 195 | 4 | `private static void money(String label, double before, double after, double unit)` |  |

