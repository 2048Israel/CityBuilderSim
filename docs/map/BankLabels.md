# BankLabels.java - 140 lines · 3 methods · 1 constants · interface

`ham/citybuildersim/ui/BankLabels.java` - generated 2026-12-18 by CodeMap; line numbers are as of that run.

> Short captions for the two banks' statements. The ledger and its other readers keep the formal account names.

**Uses:** [CentralBankStatements](CentralBankStatements.md) (61), [SectorStatements](SectorStatements.md) (49), [Bank](Bank.md) (37), [CentralBank](CentralBank.md) (20)

**Used by (3):** [BankScreen](BankScreen.md), [CentralBankScreen](CentralBankScreen.md), [MoneyBench](MoneyBench.md)

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 16 | `BankLabels.NAMES` | `Map.ofEntries(entry(CentralBankStatements.I_INCOME_HEAD, "Interest and gains"...` |  |

## Methods, in file order

| line | len | member | says |
|---:|---:|---|---|
| 13 | 128 | **type** `final class BankLabels` | Short captions for the two banks' statements. |
| 14 | 1 | `private BankLabels()` |  |
| 128 | 3 | `static String label(Row row)` |  |
| 133 | 7 | `static Table display(Table table)` | Preserve every column, note, threshold and key, including the rows hidden at zero. |

