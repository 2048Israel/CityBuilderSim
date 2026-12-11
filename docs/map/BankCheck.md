# BankCheck.java - 5,284 lines · 37 methods · 25 constants · harnesses

`ham/citybuildersim/BankCheck.java` - generated 2026-12-10 by CodeMap; line numbers are as of that run.

> The commercial bank, and the families it discharges.
> 
> WHAT IS ACTUALLY BEING ASKED
> 
> Before this went in there were three lenders in the game and none of them was
> anybody: a sector borrowed from BusinessDebtManager, the city sold bonds to a
> market, and a family short of the shop borrowed from nothing at all. Money
> arrived from outside the city and interest disappeared out of it.
> 
> So the questions here are not "does the class compile". They are:
> 
>   1. Does the price of credit actually depend on the bank - since 0.7.7 on
>      what lending costs it, not on how lent out it is? A price that no
>      borrower pays is a number on a screen.
>   2. Does the money still add up, now that four flows that used to run to and
>      from nowhere run between two pools inside the city?
>   3. Does a family that cannot carry its debt get discharged - and does the
>      bank, not thin air, eat the loss?
>   4. Does the trading desk's statement add up? Jerus: "the bank, just
>      explain to me the trading desk, cause a bunch of times it's losing
>      billions of dollars due to the trading desk." The opened lines have to
>      sum to the figure above them, and the term that makes them - the
>      re-mark of what the desk holds - is measured on a fixture that trades
>      and counted on a played city.
>   5. Does the bank PAY for the city's paper? It held every bond the city
>      sold and, until 2026-09-21, had never handed over a dollar for one -
>      section 10. Since 0.7.1 it pays for what the households did not take,
>      and earns the discount as it accretes rather than the month it settles.
>   6. Does what the Bank tab prints add up (0.7.9, section 13)? The ladder's
>      parts are its prime, the weight table foots to the weighted book, and
>      the equity's movement leaves nothing unexplained - three figures the
>      screen used to work out for itself, two of them wrongly. Since
>      0.7.13 the Balance sheet page too: its lines are what totalAssets()
>      and totalLiabilities() sum, it foots this month and a year ago, and
>      the year ago survives a save; and its equity's two parts, paid in
>      and retained - and since 0.7.14 the city's preferred, a third - add
>      up to it to the cent every month and move by exactly their own
>      causes, and an older save does not invent them. Those are read on a
>      played city whose founding, loan, owners' capital, dividend, buyback,
>      loss, bond, treasury buyback and rescue are each set in a month of
>      its own (TAB_* dials; FS9: a played city's own path moved under them). Since 0.7.33
>      (section 13b) every rate the ladder draws in its parts is those parts
>      - a sector's quote to the bit, an insured mortgage to 1e-12 - a city
>      just loaded quotes its record and its concentration, and the branch
>      verdict is the investors' planner's, which is a read. And the interest
>      margin, month and year, is read against what earns the bank interest -
>      its loans, the paper and bonds it holds, and its reserves - and not its
>      loan book alone, which made it 9,972% in a city whose reserves were 700
>      times its loans (BK1, GitHub issue #5).
>   7. Does the desk keep to the bank's capital (0.7.8, section 17)? It buys
>      the bank's own shares back only with what the bank holds over its
>      target, and other companies' only while the bank would still hold its
>      target with them on its books, at the weight the weighted book gives
>      the desk; what it will not buy stays with the seller.
>   8. Does the bank keep its capital like a business (0.7.8, sections 7-12)?
>      It sets aside for the loans that will not come back and draws a
>      write-off against that first, chooses its target from the worst year
>      it has lived through, keeps its profit and lends slower under it,
>      pays a share inside its band and returns the excess over it - and a
>      reload reads the same month.
> ... (75 more lines in the source)

**Uses:** [Bank](Bank.md) (396), [BusinessDebtManager](BusinessDebtManager.md) (124), [HouseholdBalance](HouseholdBalance.md) (55), [Game](Game.md) (48), [Sectors](Sectors.md) (46), [MoneyAudit](MoneyAudit.md) (45), [ExchangeCheck](ExchangeCheck.md) (33), [Equity](Equity.md) (25), [FamilyStructure](FamilyStructure.md) (21), [PriceLevel](PriceLevel.md) (20), [Exchange](Exchange.md) (19), [PayTier](PayTier.md) (17), [DebtManager](DebtManager.md) (16), [GameFiles](GameFiles.md) (16), [CentralBank](CentralBank.md) (14), [OrderBook](OrderBook.md) (12), [BusinessInvestment](BusinessInvestment.md) (11), [Founding](Founding.md) (10), [Household](Household.md) (10), [DecisionLog](DecisionLog.md) (10), [TempDirs](TempDirs.md) (8), [BuildingsTemplate](BuildingsTemplate.md) (6), [Debt](Debt.md) (6), [Sector](Sector.md) (5), [BusinessLoan](BusinessLoan.md) (3), [WageBand](WageBand.md) (3), [EconomyManager](EconomyManager.md) (3), [SectorBooks](SectorBooks.md) (3), [JobType](JobType.md) (3), [Ladder](Ladder.md) (3)... and 18 more

**Used by (6):** [BankStanceCheck](BankStanceCheck.md), [BondCheck](BondCheck.md), [LargeExposureCheck](LargeExposureCheck.md), [ModernRowsCheck](ModernRowsCheck.md), [PackageCheck](PackageCheck.md), [YoungBankCheck](YoungBankCheck.md)

## Sections

| line | section |
|---:|---|
| 318 | · 1. the two limits |
| 364 | · 1b. WHAT TO PAY SAVERS IS A DECISION |
| 463 | · · ...and it does not open counters either |
| 513 | · 2. STRAIN IS NOT A PRICE (0.7.7) |
| 709 | · 3. WHAT IT PAYS, WHAT IT TAKES, WHAT IT KEEPS (0.7.7) |
| 944 | · 4. a real city, and its money |
| 1072 | · 5. the save carries the bank's cash |
| 1133 | · 6. a family that cannot carry it |
| 1274 | · 6b. what a family cannot fund, bill by bill (HL2, REV-HL2 r2) |
| 1336 | · 7. and the city opens its own |
| 1591 | · 8. the accounting identities, on a played city |
| 1934 | · 8b. the trading desk's statement foots |
| 2043 | · 12. a reload reads the same month (0.7.8) |
| 2267 | · 9. capital is the constraint, and it can run out |
| 2360 | 14. A SECTOR DEFAULTS A SLICE AT A TIME (0.7.8) |
| 2803 | 15. A FAILING SECTOR'S PLANT, SOLD TO THE BUILDERS (0.7.8) |
| 3093 | 16. THE BANK READS A BORROWER FROM ITS LAST QUARTER (0.7.8) |
| 3178 | 19. THE BRANCHES, BY THEIR CUSTOMERS (0.7.19) |
| 3401 | 17. THE DESK HELD TO THE BANK'S CAPITAL (0.7.8) |
| 3554 | 13. WHAT THE BANK TAB READS (0.7.9) |
| 4158 | 7-11. THE BANK AS A BUSINESS WITH ITS CAPITAL (0.7.8) |
| 4536 | 10. the bank pays for the city's paper (2026-09-21) |
| 4800 | 13b. THE TAB DRAWS EACH RATE IN ITS PARTS (0.7.33) |
| 4979 | THE PAGE'S TWO INTEGRITY CARDS READ THE BOOK'S SIZE (BI1, 2026-11-20) |
| 5146 | THE EQUITY-MOVEMENT ALERT READS THE MOVEMENT'S SIZE (BI2, 2026-11-20) |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 152 | `BankCheck.BOOKING_MONTHS` | `1` | The months a town is played after a loan is written by hand, for the bank to read its books at the close of one: a month, which is when refreshBank() reads them. |
| 155 | `BankCheck.LOAN_BY_HAND` | `50` | What each sector is lent by hand, $k, in the towns that read a bank's books: more than the books' rounding and less than a sector's assets, so nobody defaults in the month. |
| 158 | `BankCheck.CARRY_HEADROOM_BY_HAND` | `3_000` | The bank's spare book the carry's own rule may lend from when foreigners borrow by hand, $k: wide enough that the rule's target, a share of it, is more than the stock it moves in a month. |
| 161 | `BankCheck.ALLOWANCE_BY_HAND` | `10` | What the families' allowance is raised by, by hand, before a reload between two months, $k: more than a reload could round away. |
| 164 | `BankCheck.SLICE_TOWN_MONTHS` | `1` | The months the town of the slice section is played before the claim is first taken on: the first, which gives each sector its books and the lender its assets to read. |
| 167 | `BankCheck.SLICE_LEVERAGE` | `1.2` | What retail owes against what it owns, taken on again between each month of the slice section: past the watch line and under the default point, so a slice defaults each month and no month is news. |
| 170 | `BankCheck.SLICE_TILL_MONTHS` | `4` | The months of its bills (the larger of last month's, and the interest on the claim just taken on) that retail's till is topped up to before each month of the slice section, so that no month's bill is left unpaid for w... |
| 173 | `BankCheck.PAST_THE_LINE_LEVERAGE` | `2` | What retail owes against what it owns when its month is to be news, after the slice section's quiet months: twice what it owns, past the default point (BusinessDebtManager.INSOLVENCY_TRIGGER). |
| 176 | `BankCheck.FAMILIES_WITHIN_MONTHS` | `12` | The most months a new town is waited for its families to arrive and want groceries, before retail is put in distress: the capacity rule reads no demand until they have, and past this the wait fails as a fixture. |
| 179 | `BankCheck.CHARTER_COVER_UNDER` | `.1` | How far the town's fees leave the charter under its cost, as a share of it, for the law that it never closes "however far": under a tenth. |
| 182 | `BankCheck.BUILDERS_CASH_FOR_A_SALE` | `100_000` | What the builders hold, at least, before a sale of plant, $k: more than the material of the shop retail holds at the day's price, so they can pay for all of it. |
| 185 | `BankCheck.PARTS_TOWN_MONTHS` | `1` | The months the town of the rate-parts section is played before its lender is handed a record and a concentration: the first, which prices every sector. |
| 188 | `BankCheck.CONCENTRATION_BY_HAND` | `.004` | The concentration charge the rate-parts section hands one sector, a year: more than the rates' own rounding and less than a spread. |
| 191 | `BankCheck.TAB_LEND_MONTH` | `2` | The month of the tab city, counted from the first played, in which a claim on retail is written by hand (BusinessDebtManager.issueLoan) and paid out by the bank: after the founding month, with retail's books standing. |
| 194 | `BankCheck.TAB_LEND_SHARE` | `.5` | The share of the room retail has under the lender's ceiling (MAX_LOAN_TO_ASSETS of its assets, less what it owes) that the tab city's by-hand claim takes: half, so retail is lent to and stays far from every line. |
| 197 | `BankCheck.TAB_CAPITAL_MONTH` | `5` | The month of the tab city in which its owners put the bank one top of its band's equity in by hand (Bank.injectCapital), between two presses, so that the next month it holds that over the top and its rule pays a twelf... |
| 200 | `BankCheck.TAB_BUYBACK_MONTH` | `9` | The month of the tab city in which the bank's desk buys its own shares back by hand (Bank.buyBackOwnShares), between two presses and after the capital above, so there is spare capital over its target to spend. |
| 203 | `BankCheck.TAB_BUYBACK_SHARE` | `.5` | The share of its spare capital over its target that the tab city's by-hand buyback spends: half, so the bank ends the month over its target, as the desk's own rule would leave it. |
| 206 | `BankCheck.TAB_LOSS_MONTH` | `20` | The month of the tab city in which a claim past the default point is written on retail by hand (the section-14 dial PAST_THE_LINE_LEVERAGE), so its firms default in the month after, whole: a year and a half after the ... |
| 209 | `BankCheck.TAB_BOND_MONTH` | `12` | The month of the tab city in which the city borrows on a bond that the bank buys at the next settle. |
| 212 | `BankCheck.TAB_TREASURY_BUYBACK_MONTH` | `30` | The month of the tab city in which the treasury buys that bond back between two presses, which is in no income statement. |
| 215 | `BankCheck.TAB_RESCUE_MONTH` | `45` | The month of the tab city in which the city puts capital into the bank that stands, between two presses: its preferred, since 0.7.14. |
| 218 | `BankCheck.TAB_PLAYED` | `TAB_RESCUE_MONTH + 1 + Bank.YEAR_MONTHS` | The months the tab city is played: through its last caused event, the rescue, and the year after it that a year ago on the Balance sheet page needs to read a sheet that has the rescue in it. |
| 226 | `BankCheck.DESK_MONTHS` | `6` | The months the trading desk is stepped after the leavers sell it their shares, so it goes on to hold, re-mark and sell what it bought. |
| 5197 | `BankCheck.OLD_ABSOLUTE` | `.005` | What the Bank page's three sites tested before BI2: an absolute $5 (.005 of a thousand). |

## Fields (state)

| line | field | says |
|---:|---|---|
| 147 | `static int fails` |  |
| 148 | `static PrintStream out` |  |
| 149 | `static PrintStream quiet` |  |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 145 | 5140 | **type** `public class BankCheck` | The commercial bank, and the families it discharges. |
| 221 | 3 | `static boolean parted(double drawn, double priced)` | Whether a rate drawn in its parts is the rate priced, to 1e-12 of it: the parts' arithmetic can part from the pricing's by an ulp on another path. |
| 228 | 4 | `static void assertTrue(String label, boolean ok)` |  |
| 234 | 5 | `static double[] sheetOf(Bank bank)` | The bank's balance sheet as it stands, every line of it (0.7.13). |
| 240 | 9 | `static void close(String label, double actual, double expected, double tol)` |  |
| 255 | 11 | `static void playRecordingEarningAssets(Game city, int months, java.util.List<Double> closed)` | Plays a city this many months, one at a time and quietly, and adds to the list the bank's earning assets as each month closed - the figure the sheet ring files at the next startMonth() (BK1). |
| 267 | 6 | `static BuildingsTemplate template(Game game, String name)` |  |
| 280 | 9 | `static double deskParts(Exchange exchange, Equity register, Bank bank)` | The trading desk's statement as the bank screen opens it, less the re-mark: sold to households and abroad, bought from both, dividends on the inventory, tendered into buybacks - the same getters BankScreen reads, with... |
| 298 | 10 | `static double capitalMoved(Bank b)` | Everything that moves the bank's equity that is not its net income: capital put in (both halves), the treasury's, the founding settlement, less its dividend - and since 0.7.8 its own shares, issued or bought back, whi... |
| 309 | 3 | `static double deskParts(Game game)` |  |
| 313 | 2046 | `public static void main(String[] args) throws Exception` |  |

### 14. A SECTOR DEFAULTS A SLICE AT A TIME (0.7.8) (lines 2360-2802)

| line | len | member | says |
|---:|---:|---|---|
| 2383 | 9 | `static double staged(double principal, double leverage)` | The allowance the round-2 brief writes down, staged firm by firm, computed here rather than by the model: principal x ((1 - s2) x EL12 + s2 x ELlife), s2 = N(ln(L / SECTOR_WATCH_LEVERAGE) / ASSET_VOLATILITY), EL12 = m... |
| 2394 | 5 | `static double hazard(double leverage)` | The monthly hazard the brief writes down, 1 - (1 - PD)^(1/12), computed here rather than by the model. |
| 2401 | 9 | `static BusinessDebtManager lender(String sector, double assets, double...loans)` | A lender with one sector owing these loans against these assets. |
| 2411 | 391 | `static void theSectorDefaultsASliceAtATime() throws Exception` |  |

### 15. A FAILING SECTOR'S PLANT, SOLD TO THE BUILDERS (0.7.8) (lines 2803-3092)

| line | len | member | says |
|---:|---:|---|---|
| 2825 | 10 | `static void holdFromOrdering(Game city, String sector, double overdraft)` | Retail held from ordering a shop, as the first sale's loop holds it (BA1, 2026-11-05): credit shut for twelve months, the register's twelve losing months so the owners raise nothing, and the till overdrawn by `overdra... |
| 2837 | 8 | `static void restoreDistressStreaks(BusinessInvestment plans, String sector, int months)` | Sets both distress-loss streaks (QR1), leaving every other sector's histories as they stand. |
| 2847 | 12 | `static double losingShopRepairs(Game city, Sector retail, BuildingsTemplate shop)` | Causes the next strike's operating loss with real shop repairs, sized from its booked revenue (QR1). |
| 2860 | 232 | `static void aFailingSectorsPlantIsSoldToTheBuilders() throws Exception` |  |

### 16. THE BANK READS A BORROWER FROM ITS LAST QUARTER (0.7.8) (lines 3093-3177)

| line | len | member | says |
|---:|---:|---|---|
| 3108 | 69 | `static void theBankReadsTheQuarter()` |  |

### 19. THE BRANCHES, BY THEIR CUSTOMERS (0.7.19) (lines 3178-3400)

| line | len | member | says |
|---:|---:|---|---|
| 3221 | 179 | `static void theBranchesByTheirCustomers() throws Exception` |  |

### 17. THE DESK HELD TO THE BANK'S CAPITAL (0.7.8) (lines 3401-3553)

| line | len | member | says |
|---:|---:|---|---|
| 3420 | 133 | `static void theDeskIsHeldToTheBanksCapital()` |  |

### 13. WHAT THE BANK TAB READS (0.7.9) (lines 3554-4157)

| line | len | member | says |
|---:|---:|---|---|
| 3570 | 587 | `static void whatTheBankTabReads() throws Exception` |  |

### 7-11. THE BANK AS A BUSINESS WITH ITS CAPITAL (0.7.8) (lines 4158-4535)

| line | len | member | says |
|---:|---:|---|---|
| 4171 | 8 | `static Bank lentOut(double capital, double book)` | A bank with one branch, this much capital and this much lent - equity is the capital, its cash what it lent past it. |
| 4181 | 5 | `static java.util.Map<String, double[]> owing(String sector, double principal, double assets)` | The sectors' positions as the bank's provide() reads them: one sector, owing this against these assets. |
| 4187 | 348 | `static void theBankAsABusinessWithItsCapital()` |  |

### 10. the bank pays for the city's paper (2026-09-21) (lines 4536-4799)

| line | len | member | says |
|---:|---:|---|---|
| 4590 | 194 | `static void theBankPaysForTheCitysPaper() throws Exception` |  |
| 4792 | 7 | `static double interestMonthEnded(Debt d)` | BPM1: the month of the bank's own discount on a piece that has just ended its month, by the interest method and from where it ended: the yield that prices the bank's slice of what is still owed at what the bank carrie... |

### 13b. THE TAB DRAWS EACH RATE IN ITS PARTS (0.7.33) (lines 4800-4978)

| line | len | member | says |
|---:|---:|---|---|
| 4818 | 160 | `static void theTabDrawsEachRateInItsParts() throws Exception` |  |

### THE PAGE'S TWO INTEGRITY CARDS READ THE BOOK'S SIZE (BI1, 2026-11-20) (lines 4979-5145)

| line | len | member | says |
|---:|---:|---|---|
| 4999 | 12 | `static Bank bookOf(double scale, int k)` | A bank built by hand whose books are of this scale, k giving each figure its fraction so that their sums round (BI1): no city, no save. |
| 5013 | 9 | `static void fileYearAgo(Bank bank, double off)` | Files the bank's own sheet as the one a year ago, its lines `off` more than its equity line (a residual of `off`): the save's own path (restoreSheetYear). |
| 5024 | 4 | `static void splitEquity(Bank bank, double off)` | Splits the bank's equity into paid in and retained, `off` more than equity makes: what a save carries (restoreEquitySplit), the preferred being nothing here. |
| 5030 | 7 | `static boolean aBankOfNoSplitOrYear()` | A bank that has kept no split (a save from before the bank kept it) and no year of sheets reads both as adding up. |
| 5038 | 107 | `static void theIntegrityCardsReadTheBooksSize()` |  |

### THE EQUITY-MOVEMENT ALERT READS THE MOVEMENT'S SIZE (BI2, 2026-11-20) (lines 5146-5284)

| line | len | member | says |
|---:|---:|---|---|
| 5167 | 22 | `static double[] movementFigures(double scale, int k, double out)` | The seventeen figures of a movement by hand, in the record's order (opening ... |
| 5190 | 3 | `static Bank.EquityMovement movementFrom(double[] f)` |  |
| 5194 | 1 | `static Bank.EquityMovement movementOf(double scale, int k, double out)` |  |
| 5199 | 85 | `static void theEquityMovementAlertReadsTheMovementsSize()` |  |

