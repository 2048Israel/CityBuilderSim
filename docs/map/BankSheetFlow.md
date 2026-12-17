# BankSheetFlow.java - 201 lines · 15 methods · 7 constants · model

`ham/citybuildersim/BankSheetFlow.java` - generated 2026-12-17 by CodeMap; line numbers are as of that run.

> The commercial bank's statement of financial position as a Sankey (UX22, docs/queue/UX22.md 9; mockup 18): where
> its money comes from, the bank at its TOTAL ASSETS, the loans at their gross, and what it holds - every band a
> line of SectorStatements.bankSheet(), read by its id, so the drawer (ui.SankeyPane) adds nothing.
> 
> <p>WHY. Its books' Picture drew the sheet as two bars, assets against claims, and a bar of totals says neither
> where the money came from nor where it went. A sheet is a flow read across: what funds it (its liabilities and its
> equity) into the bank, and the bank out into what it holds. The figures are the statement's own rows, so the
> picture and the Statement view cannot disagree.
> 
> <p>THE SHAPE. Column 0, where its money comes from: each liability line and TOTAL EQUITY as one band (its lines
> can be losses), and the allowance for bad loans as a closing band, outlined and hatched - the gap between what it
> lent and what the loans are counted at, entered on the left so nothing is drawn negative. Column 1, the bank, at
> TOTAL ASSETS (= TOTAL LIABILITIES AND EQUITY). Column 2, the loans at their gross: the net from the bank and the
> allowance in. Column 3, what it holds: the reserves, the paper, the bonds, the desk's shares and any residual
> straight from the bank, and each kind of loan from the loans. A line at nothing is no band. A line on the wrong
> side of nothing - a liability below nothing, a hole in its equity - is drawn on the other side, so every node foots;
> with none such the bank's node is TOTAL ASSETS exactly (SankeyCheck). The memorandum (the deposits it holds for
> others) is off the sheet and no band.
> 
> <p>Pure: reads the table handed in and changes nothing.

**Uses:** [Sankey](Sankey.md) (28), [SectorStatements](SectorStatements.md) (25), [Bank](Bank.md) (22), [Formats](Formats.md) (4)

**Used by (3):** [BankScreen](BankScreen.md), [MoneyPagesCheck](MoneyPagesCheck.md), [SankeyCheck](SankeyCheck.md)

## Enum constants

| line | constant | says |
|---:|---|---|
| 66 | `BankSheetFlow.Side.NONE` |  |
| 66 | `BankSheetFlow.Side.ASSETS` |  |
| 66 | `BankSheetFlow.Side.LIABILITIES` |  |
| 66 | `BankSheetFlow.Side.EQUITY` |  |
| 66 | `BankSheetFlow.Side.MEMO` |  |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 32 | `BankSheetFlow.BANK` | `"bank"` | The bank's node. |
| 35 | `BankSheetFlow.LOANS` | `SectorStatements.BS_GROSS` | The loans' node: the gross row's own id, so the node is that row's figure. |
| 38 | `BankSheetFlow.EQUITY` | `SectorStatements.BS_EQUITY` | Equity's band: TOTAL EQUITY's row id. |
| 41 | `BankSheetFlow.EQUITY_HOLE` | `"bs.equityHole"` | A hole in its equity (TOTAL EQUITY below nothing), drawn out of the bank as a closing band. |
| 44 | `BankSheetFlow.ALLOWANCE` | `SectorStatements.sheetId(Bank.Sheet.ALLOWANCE)` | The allowance's row id: a closing band into the loans. |
| 47 | `BankSheetFlow.LENDING_DOOR` | `"lending"` | The door a tap on a kind of loan opens: the bank's Lending page. |
| 50 | `BankSheetFlow.HEADS` | `List.of("WHERE IT COMES FROM", "THE BANK", "", "WHAT IT HOLDS")` | The heads over its four columns. |

## Methods, in file order

| line | len | member | says |
|---:|---:|---|---|
| 27 | 175 | **type** `public final class BankSheetFlow` | The commercial bank's statement of financial position as a Sankey (UX22, docs/queue/UX22.md 9; mockup 18): where its money comes from, the bank at its TOTAL ASSETS, the loans at their gross, and what it holds - every ... |
| 29 | 1 | `private BankSheetFlow()` |  |
| 53 | 1 | `public static Sankey of(SectorStatements.Table sheet)` | This month's sheet. |
| 55 | 3 | `public static Sankey of(SectorStatements.Table sheet, double moneyUnit)` |  |
| 60 | 1 | `public static Sankey yearAgo(SectorStatements.Table sheet)` | ...and a year ago's, off the statement's other column (mockup 18's docked card); empty when the year ago is not known. |
| 62 | 3 | `public static Sankey yearAgo(SectorStatements.Table sheet, double moneyUnit)` |  |
| 66 | 1 | **type** `private enum Side` |  |
| 68 | 78 | `private static Sankey build(SectorStatements.Table sheet, boolean then, double moneyUnit)` |  |
| 148 | 3 | `private static double figure(SectorStatements.Row r, boolean then)` | A row's figure this month or a year ago; NaN for a row with none. |
| 153 | 8 | `private static String equityNote(SectorStatements.Table sheet, boolean then)` | Equity's note: what it is made of, its paid-in and what it kept or lost. |
| 162 | 3 | `private static boolean is(String id, Bank.Sheet line)` |  |
| 166 | 5 | `private static String loanTone(String id)` |  |
| 172 | 5 | `private static Sankey.Icon loanIcon(String id)` |  |
| 178 | 5 | `private static String heldTone(String id)` |  |
| 184 | 6 | `private static Sankey.Icon heldIcon(String id)` |  |
| 191 | 4 | `private static String fundingTone(String id)` |  |
| 196 | 5 | `private static Sankey.Icon fundingIcon(String id)` |  |

