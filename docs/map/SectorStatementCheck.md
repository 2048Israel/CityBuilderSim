# SectorStatementCheck.java - 1,540 lines · 35 methods · 9 constants · harnesses

`ham/citybuildersim/SectorStatementCheck.java` - generated 2026-12-11 by CodeMap; line numbers are as of that run.

> The sector statements (0.7.74, batch S1): SectorStatements' formal
> statements held to the model's own figures, every sector and the bank,
> every month of two played cities, and across a save.
> 
> WHY. Jerus asked for "both a summarized and a detailed actual statement"
> of every sector, and for the bank's in a bank's own order. A statement
> whose subtotals are its own sums has to be shown to land on the model's
> figures, or it is a second set of books that can drift from the first -
> the screen would then print a gross profit, an operating profit and a
> cash flow nobody had checked. The spec (the project's
> spec-sector-statements.md, section 7) lists what must hold; this is it.
> 
> What this has to prove:
>   1. THE INCOME STATEMENT: its profit before tax is preTaxIncome to the
>      cent and its profit netIncome; each subtotal is the model's own
>      identity (revenue after sales tax, gross, operating); its total result
>      is the profit and the named outside lines; the finance costs' note
>      (R1) adds to the line in every month it is counted.
>   2. THE CASH FLOW: the three sections and the cash at the start, with
>      unexplained() as the residual, are the cash at the end - which is the
>      cash - so every term of unexplained() is in exactly one section.
>   3. THE CLASSIFIED SHEET: current and long-lived assets are the total
>      assets; what falls due within a year and later are the liabilities;
>      R2's kinds are the debt line; equity and claims close; last month's
>      column is last month's sheet.
>   4. THE EQUITY STATEMENT closes from last month's equity to this month's,
>      its owners' lines are equityRaised, dividendsPaid and
>      sharesBoughtBack, and its outside line is the income statement's.
>   5. THE BANK: its net interest income, total operating income, profit
>      before tax, profit and what it kept are its Bank.Lines; its interest
>      income and its fees are their lines; its sheet's totals are the
>      bank's, its equity in its parts.
>   6. A SAVE AND A LOAD keep every comparative: every row of every
>      statement built from saved figures is the same to the cent; R1, R2
>      and the shares read not counted after the load and counted a month on.
>   7. THE FORMATS: each sector reads as the kind of business it declares.
> 
> Both cities cause what is checked: a month with the outside lines, debt
> falling due within a year, the interest split counted, bonds repaid.
> 
> BATCH S2 (0.7.75) adds, in the same sections and three of its own:
>   1. the outside lines' new four - the bonds written off, the bank's fees,
>      the mortgages' premiums and the bonds' issuing costs (F2, R5) - the
>      last three outside only in a month struck before 0.7.102, which
>      expenses them over each debt's life inside the profit (A16);
>   4. THE EQUITY STATEMENT IN COLUMNS (R3, R6): its share capital starts
>      at last month's paid-in and ends at this month's, closing on its own
>      lines - the founders' shares, issued, bought back - so the register's
>      money moves exactly as the month's books say; every row's columns
>      add to its figure; the sheet's land is its square feet at its price;
>   6. a save keeps the columns and the register's paid-in, R7 counts again
>      two months on, and a FORMAT-32 SAVE is refused, below the floor, its
>      file untouched and nothing derived (since 0.7.120; until then it
>      loaded with its paid-in derived and said so, closed, and saved again
>      in this build's format loaded back to the cent);
>   8. THE DEBT SCHEDULE (R7): each kind's start, borrowed, repaid, written
>      off and end close, and from close to close the running totals are
>      the month's own loans, bonds, repayments and write-offs - and since
>      0.7.102 (A16, F-S1-2) the sheet is read at the close, so nothing is
>      lent after it and section 3 holds its debt, land and buildings to
> ... (3 more lines in the source)

**Uses:** [SectorStatements](SectorStatements.md) (148), [Game](Game.md) (44), [Sector](Sector.md) (24), [SectorBooks](SectorBooks.md) (22), [LongPlaytest](LongPlaytest.md) (18), [Bank](Bank.md) (15), [Sectors](Sectors.md) (15), [Construction](Construction.md) (12), [Equity](Equity.md) (11), [BuildCard](BuildCard.md) (11), [SalesFoot](SalesFoot.md) (10), [Debt](Debt.md) (8), [GameFiles](GameFiles.md) (5), [GameVersion](GameVersion.md) (5), [ConstructionTrapCheck](ConstructionTrapCheck.md) (3), [DeathCareFirstCheck](DeathCareFirstCheck.md) (2), [Statement](Statement.md) (2), [JobType](JobType.md) (2), [Good](Good.md) (2), [TempDirs](TempDirs.md) (1), [TreasuryFund](TreasuryFund.md) (1), [EconomyManager](EconomyManager.md) (1), [SaveFileCheck](SaveFileCheck.md) (1), [BuildingsTemplate](BuildingsTemplate.md) (1), [LandManager](LandManager.md) (1), [Oil](Oil.md) (1), [Founding](Founding.md) (1), [SectorState](SectorState.md) (1)

**Used by (4):** [LongPlaytest](LongPlaytest.md), [RunWorksCheck](RunWorksCheck.md), [SlopeCheck](SlopeCheck.md), [SupplierCreditCheck](SupplierCreditCheck.md)

## Sections

| line | section |
|---:|---|
| 291 | · the two cities |
| 380 | · one month |
| 397 | · · 1. the income statement |
| 456 | · · 2. the cash flow |
| 472 | · · 3. the classified sheet |
| 521 | · · 4. the equity statement |
| 569 | · · 5. the bank |
| 605 | · 8, a month |
| 639 | · 1-5 |
| 672 | · 6 |
| 944 | · 7 |
| 984 | · 6, an older save |
| 1042 | · 8 |
| 1063 | · 9 |
| 1138 | · CCB1 |
| 1232 | 4. AND EVERY FIGURE ON THE PAGE IS A FIGURE (2026-09-16) |
| 1313 | · · the sheet |
| 1318 | · · the income statement |
| 1332 | · · the cash flow |
| 1426 | · AND IT HAS TO SURVIVE A SAVE. |
| 1458 | · · and the month after |
| 1464 | · 5. CONSTRUCTION'S MATERIALS ARE THE STATEMENT'S MONTH (A5, 0.7.46) |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 96 | `SectorStatementCheck.CENT` | `.00001` | A cent, in the model's thousands. |
| 134 | `SectorStatementCheck.tallies` | `new LinkedHashMap<>()` | The tallies of one city's run, by identity. |
| 250 | `SectorStatementCheck.salesBridges` | `new IdentityHashMap<>()` | SalesBridge per city, fed by audit() every month it audits. |
| 253 | `SectorStatementCheck.SALES_MONTHS_ASKED` | `100` | The sector-months the law across months has to have been asked of, in a city, with money in them (the plain founding's 120 months reach far more), or the section has proved nothing. |
| 383 | `SectorStatementCheck.bondsSoonBefore` | `new LinkedHashMap<>()` | Last month's bonds falling due within a year, by sector: what this month's bond repayments must be inside. |
| 730 | `SectorStatementCheck.SOLD_MONTHS` | `48` | The months the calm town is given to sell its builders' spare points abroad (ForeignCrewsCheck 5 gives it 24 to run its queue down, and 24 more). |
| 732 | `SectorStatementCheck.SOLD_SLOT` | `11, STRUCK_SLOT = 12` | The scratch slots the builders' sale is saved in: the month it is pending, and the month it is struck. |
| 987 | `SectorStatementCheck.NEW_FIELDS` | `{ "paidIn", "founded", "paidInDerived", "loanFees", "premiums", "bondCosts", ...` | The S2 fields a save from before 0.7.75 does not carry in its books' months. |
| 1275 | `SectorStatementCheck.BooksAudit.TOLERANCE` | `1e-6` | Everything here is in thousands, so a tenth of a cent is plenty. |

## Fields (state)

| line | field | says |
|---:|---|---|
| 91 | `static int fails` |  |
| 92 | `static PrintStream out` |  |
| 93 | `static PrintStream quiet` |  |
| 111 | `int checked, missed` |  |
| 112 | `double worst` |  |
| 113 | `String where` |  |
| 151 | `int read, across, busy, failed` | Sector-months read; those the law was asked of; of those, ones with money in them (a side's afterTheStrike or lastMonthsLate over its tolerance); and those it failed in on either side. |
| 153 | `int soldFailed, boughtFailed` | Of the sector-months it failed in: the sold side failed, the bought side failed. |
| 155 | `final Map<String, Integer> failedBy` | ...and by sector, in the order they first failed. |
| 157 | `int apart, firstMonths` | Sector-months whose sold side's trade record and books parted by more than the tolerance, the two as they stand; and those with sold trades over it and no sold books (a first trading month). |
| 159 | `int offMarket` | Sector-months whose sold side held goods sold off the market (Retail's resale to the households, SalesFoot.Side.offTheMarket). |
| 161 | `double worst` | The worst miss in any sector-month asked, either side, and its month (-1 none); the figures it was struck from; the month of the first failure (-1 none). |
| 162 | `int worstMonth` |  |
| 163 | `String worstText` |  |
| 165 | `final List<String> failures` | The first three failures: city month, sector, side, the two figures and the miss. |
| 167 | `String egSector` | The first first trading month: its sector, month, sold traded and sold beforeTheStrike; and, once the next month is read, its sold books, sold beforeTheStrike and the money's change across (last month's unit over this... |
| 168 | `int egMonth` |  |
| 169 | `double egTraded, egBefore, egAfter` |  |
| 170 | `int egNextMonth` |  |
| 171 | `double egNextBooks, egNextBefore, egRate` |  |
| 172 | `private Map<String, SalesFoot> last` |  |
| 173 | `private int lastMonth` |  |
| 174 | `private double lastUnit` |  |
| 256 | `static int statements, outsideMonths, splitCounted, splitMissing, owedMissing, dueSoonMonths, residualShown...` | What the cities caused: sector-months with each condition. |
| 260 | `static int upfrontMonths, bondCostMonths, foundedMonths, issuedMonths, boughtBackMonths, derivedMonths, sto...` | ...and S2's (0.7.75): sector-months with each of the new lines, and with each flow of the debt schedule. |
| 265 | `static int expensedMonths` | ...and 0.7.102's (A16): sector-months that expensed some of what their borrowing cost them up front. |
| 705 | `static String worstRow` | The row the last comparison missed worst on, for the message. |
| 1227 | `static int fails` |  |
| 1228 | `static int months` |  |
| 1229 | `static int statements` |  |
| 1230 | `static int screenLines` |  |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 89 | 1452 | **type** `public class SectorStatementCheck` | The sector statements (0.7.74, batch S1): SectorStatements' formal statements held to the model's own figures, every sector and the bank, every month of two played cities, and across a save. |
| 98 | 4 | `static void assertTrue(String label, boolean ok)` |  |
| 103 | 5 | `static void quietly(Runnable r)` |  |
| 110 | 22 | **type** `static final class Tally` | One identity's tally over a run: how many times it was checked, how many missed by more than a cent, and the worst miss. |
| 115 | 11 | `void near(double actual, double expected, String at)` _(in SectorStatementCheck.Tally)_ |  |
| 127 | 4 | `String words()` _(in SectorStatementCheck.Tally)_ |  |
| 136 | 1 | `static Tally t(String name)` |  |
| 139 | 3 | `static double salesTolerance(SalesFoot.Side s)` | What one side of a SalesFoot may be off by (CCB1): a cent, or a part in a million million of the largest of its terms (PartnersCheck.tolerance's rule). |
| 149 | 99 | **type** `static final class SalesBridge` | SalesFoot's law across months (CCB1), kept over months read one at a time, and what it counted: this file keeps one per city and LongPlaytest one per window, and both read the counts the same way (the shape of Partner... |
| 177 | 55 | `void see(List<SalesFoot> now, double unit)` _(in SectorStatementCheck.SalesBridge)_ | The month's every sector (empty with no markets: the chain of months is broken) and the money's unit it was struck in. |
| 234 | 5 | `String counts()` _(in SectorStatementCheck.SalesBridge)_ | The counts as one line. |
| 241 | 6 | `String example()` _(in SectorStatementCheck.SalesBridge)_ | The first first trading month as a sentence, and what the next month's books held of it (none when it is not read). |
| 267 | 23 | `public static void main(String[] args) throws Exception` |  |

### the two cities (lines 291-379)

| line | len | member | says |
|---:|---:|---|---|
| 294 | 43 | `static Game playersCity(Path root)` | The test player's city (LongPlaytest.main()'s founding and its rhythm), audited every month: thirty years. |
| 339 | 14 | `static Game plainCity(Path root)` | SectorBooksCheck's city: a plain founding, played on, audited every month. |
| 360 | 11 | `static Game youngCity(Path root)` | A plain founding three years old, for section 9's F11: its labour is slack (about four in ten of its workers have no job), so a building that would lose money still passes its staffing gate and stops first at the land. |
| 373 | 6 | `static void months(Game g, int n)` | Months played one at a time, each audited. |

### one month (lines 380-604)

| line | len | member | says |
|---:|---:|---|---|
| 386 | 218 | `static void audit(Game g)` | Every sector's four statements and the bank's two, held to the model. |

### 8, a month (lines 605-638)

| line | len | member | says |
|---:|---:|---|---|
| 615 | 23 | `static void scheduleOf(String key, SectorBooks books, SectorBooks.SectorMonth now, String at)` | The debt schedule (R7), this month: each kind closes from last month's sheet to this month's; and from close to close the running totals are the month's own figures - the loans' principal written (what it was handed a... |

### 1-5 (lines 639-671)

| line | len | member | says |
|---:|---:|---|---|
| 641 | 30 | `static void everyMonth()` |  |

### 6 (lines 672-943)

| line | len | member | says |
|---:|---:|---|---|
| 675 | 10 | `static Map<String, double[]> rows(SectorStatements.Table t)` | Every row of a table, this month and last, as text to the cent: what a save must keep. |
| 687 | 16 | `static double compare(Map<String, double[]> a, Map<String, double[]> b, Set<String> skip)` | The rows two tables share, compared to the cent; @return the worst miss, infinite for a figure one knows and the other does not. |
| 708 | 6 | `static boolean sameDebt(SectorBooks.Debt x, SectorBooks.Debt y)` | Two of R1 and R2's records the same to the cent, field by field: both null, or every array alike. |
| 715 | 6 | `static boolean near(double[][] x, double[][] y)` |  |
| 722 | 6 | `static boolean near(double[] x, double[] y)` |  |
| 743 | 49 | `static void theWorkSoldAbroadSaved(Path root)` | REV-FC2b: the builders' spare points sold abroad (FC2) are an export with no good behind it, named on the opened revenue line (Sector.Ledger.servicesSold, struck into Statement.servicesSold). |
| 794 | 5 | `static boolean sameParts(Map<String, Double> x, Map<String, Double> y)` | Two named maps the same to the cent, name by name. |
| 800 | 143 | `static void savedAndLoaded(Path root, Game g)` |  |

### 7 (lines 944-983)

| line | len | member | says |
|---:|---:|---|---|
| 946 | 37 | `static void theFormats(Game g)` |  |

### 6, an older save (lines 984-1041)

| line | len | member | says |
|---:|---:|---|---|
| 1000 | 41 | `static void anOlderSave(Game g) throws Exception` | A FORMAT-32 SAVE (0.7.74's shape), made from the test player's city by taking out what 0.7.75 added - the register's three slots a company and the books' new fields - is refused since 0.7.120 (batch I3: the floor, Gam... |

### 8 (lines 1042-1062)

| line | len | member | says |
|---:|---:|---|---|
| 1044 | 18 | `static void theSchedule()` |  |

### 9 (lines 1063-1137)

| line | len | member | says |
|---:|---:|---|---|
| 1074 | 63 | `static void everyGate(Game...cities)` | Every building at every gate (R4), on the test player's city as it stands: each one's first failure is the build card's gate (gate()); a gate it has not is NONE - no ore without a site, no licence, no posts, no ground... |

### CCB1 (lines 1138-1540)

| line | len | member | says |
|---:|---:|---|---|
| 1146 | 41 | `static void theSalesAgainstTheRecord(Game player, Game plain, Game young)` | SalesFoot's law across months, on every month audit() saw of each city (CCB1): per sector and side, this month's lastMonthsLate is last month's afterTheStrike in this month's money. |
| 1225 | 315 | **type** `static final class BooksAudit` | Plays a city and audits every sector's statements, every month. |
| 1248 | 10 | `static boolean isAFigure(String value)` _(in SectorStatementCheck.BooksAudit)_ |  |
| 1259 | 14 | `static void pageIsReadable(Game game)` _(in SectorStatementCheck.BooksAudit)_ |  |
| 1278 | 4 | `static void check(String label, boolean ok, String detail)` _(in SectorStatementCheck.BooksAudit)_ | One labelled assertion, printed either way (0.7.46): the rest of this harness speaks only when it fails. |
| 1283 | 9 | `static void near(String what, String sector, int month, double actual, double expected)` _(in SectorStatementCheck.BooksAudit)_ |  |
| 1293 | 246 | `static void run(String[] args)` _(in SectorStatementCheck.BooksAudit)_ |  |

