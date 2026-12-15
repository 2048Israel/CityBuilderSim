# MoneyReformCheck.java - 660 lines · 15 methods · 0 constants · harnesses

`ham/citybuildersim/MoneyReformCheck.java` - generated 2026-12-14 by CodeMap; line numbers are as of that run.

> The moneys reforming themselves (CUR1, MoneyReform): the rule, the units and
> how often it fires on the real world, without a city. The city's half, that
> the automatic reform is a change of units and nothing else, is
> LongPlaytest's twins across the real date (REV-CUR1 2).
> 
> WHY THIS EXISTS. Jerus, 2026-12-13: "every 150 years or something, if one
> keeps it enabled in settings, all the currencies including yours adjust".
> What this has to prove:
>   1. the shared dates fall every 150 years from the founding's month 1,
>      January 2050 for the 1900 city, and nowhere else;
>   2. a money drops the whole powers of ten in its prices against the
>      founding, at DATE_AT and past it at a date, at EARLY_AT between them;
>      under them it keeps its unit, and nothing is ever multiplied up;
>   3. off, nothing happens;
>   4. a figure shown and a figure typed are the same value: every pair of a
>      rate and an amount reads the same in the city's money after a reform;
>   5. on the real world (Historical, and Random's seeds), counted: how many
>      moneys each date reforms and which reform early, and after a date
>      every money stands under DATE_AT times its founding;
>   6. the save carries the switch and the zeros;
>   7. a page says today's units: the vault's page after the dollar's reform
>      shows the model's US$ over the unit and the city's money untouched,
>      while the model's own figures do not move.
>   8. after the review (REV-CUR1 15, 4 and 11, 3): the year book's foreign
>      series in today's units, the playtest's floors in founding money, and
>      a rate in the history kept to its figures at any size, never nought.
>   9. the reform's own sites after the second review (REV-CUR1 delta 2), each on a line of its
>      own: the treasury's advances, the smallest issue's floor, a burial's saving, the shed's points
>      and a loan abroad written in today's dollars.
>  10. the playtest's own founding-money sites, each through its function on a city reformed by a
>      thousand: the rate's floor both ways, the borrowing floor, the defaults' floor, the audit cent.
>  11. the third review (REV-CUR1 delta 3): in section 9's city, a sector's subsidy, the repairs share and the
>      auctions' faces scale; an action drawn before the reform is refused with one notice (Game.inMoneyOf());
>      and the twins' window flags a parting in every month the playtest holds, the year's last too.
>  12. another nation's money dropping alone leaves the money's epoch, so nothing typed is refused; the yen's raises it.
>  13. every money-moving call a screen makes takes its sum as a draft (REV-CUR1 delta 4): one drawn before a reform moves
>      nothing - the fund, the vault, Borrow, the funding quote and its pair, a buyback - and the inbox says why.
>      Borrow's issue refuses a draft that is not its ask's sum, or one cleared to nothing (REV-CUR1 delta 5, 7).
>  14. the bank's offer (Issue and accept on the bond, on the bill, Accept with the cash), the overdraft and Call it take the
>      money of their press (REV-CUR1 delta 6, B): each pressed before a reform moves nothing, and says why; each pressed now runs.

**Uses:** [MoneyReform](MoneyReform.md) (53), [LongPlaytest](LongPlaytest.md) (24), [Nations](Nations.md) (19), [Game](Game.md) (16), [Borrowing](Borrowing.md) (14), [GapFunding](GapFunding.md) (12), [MoneyDraft](MoneyDraft.md) (10), [CityCalendar](CityCalendar.md) (8), [GameFiles](GameFiles.md) (7), [HistorySave](HistorySave.md) (7), [Auction](Auction.md) (7), [VaultView](VaultView.md) (5), [YearBook](YearBook.md) (5), [MoneyAudit](MoneyAudit.md) (5), [PriceLevel](PriceLevel.md) (5), [Inbox](Inbox.md) (5), [WorldData](WorldData.md) (4), [DebtManager](DebtManager.md) (3), [ForeignAccounts](ForeignAccounts.md) (2), [MoneyBench](MoneyBench.md) (2), [BorrowCheck](BorrowCheck.md) (2), [Debt](Debt.md) (2), [Buyback](Buyback.md) (2), [WorldMoneys](WorldMoneys.md) (2), [AuctionTally](AuctionTally.md) (1), [BondMarket](BondMarket.md) (1), [DebtQuote](DebtQuote.md) (1), [DecisionLog](DecisionLog.md) (1), [LoanPackage](LoanPackage.md) (1), [BookDesk](BookDesk.md) (1)... and 1 more

**Used by (1):** [BorrowScreenCheck](BorrowScreenCheck.md)

## Sections

| line | section |
|---:|---|
| 70 | · · 1. the dates |
| 88 | · · 2. the count |
| 129 | · · 3. off |
| 137 | · · 4. shown and typed |
| 156 | · · 5. the real world |
| 159 | · · 6. the save |
| 173 | · · 7. a page says today's units |

## Fields (state)

| line | field | says |
|---:|---|---|
| 53 | `static int fails` |  |
| 54 | `static PrintStream out` |  |

## Methods, in file order

| line | len | member | says |
|---:|---:|---|---|
| 51 | 610 | **type** `public class MoneyReformCheck` | The moneys reforming themselves (CUR1, MoneyReform): the rule, the units and how often it fires on the real world, without a city. |
| 56 | 4 | `static void assertTrue(String label, boolean ok)` |  |
| 61 | 5 | `static void close(String label, double actual, double expected, double tol)` |  |
| 67 | 126 | `public static void main(String[] args) throws Exception` |  |
| 199 | 32 | `static void pageInTodaysUnits()` | A founded city's vault page (VaultView, the table the trade page draws) before and after the dollar drops two zeros: every US$ figure is the model's over a hundred, the city's money a US$ a hundred times more, the vau... |
| 236 | 13 | `static void yearBookUnits()` | The year book's foreign series in today's units (REV-CUR1 15): a nation's money to the dollar moves when the dollar alone drops zeros (it was left as it was unless the nation's own money had), and the US price level, ... |
| 255 | 13 | `static void ratesNeverNought()` | A rate in the history never records as nought (REV-CUR1 3; EP1b's century file): four places from a tenth up, as before to the bit, and RATE_DIGITS significant figures under it, so the early euro and yuan in today's m... |
| 274 | 22 | `static void playtestInFoundingMoney()` | LongPlaytest's own floors and audit cents in founding money (REV-CUR1 4 and 11): its households' chain flags the same real gap in either unit, where the cent and the floor under the move in today's money let a reforme... |
| 302 | 57 | `static void reformSites()` | The reform's own sites, each on a line of its own (REV-CUR1 delta 2: 1, 3, 6, 7 and 12), each red with its site alone taken out: a founded city reformed by a hundred, its treasury's advances, the smallest issue's floo... |
| 365 | 28 | `static void playtestSites()` | The playtest's own founding-money sites, each through its function (REV-CUR1 delta 2, 12): a founded city reformed by a thousand, where its rate to the dollar stands under the old flat cent, so a cent left in today's ... |
| 399 | 29 | `static void foreignAlone()` | The twins' window (REV-CUR1 delta 3, D): made-up twin months, the reformed copy's money a hundredth from the date, parted by twice the billionth in one month at a time. |
| 429 | 73 | `static void modelGates()` |  |
| 504 | 14 | `static double offer(Game g, double share)` | The bank asking the treasury for capital, under its minimum and on its plan, with the treasury holding `share` of what it asks. |
| 519 | 64 | `static void pressGates()` |  |
| 584 | 18 | `static void twinWindow()` |  |
| 604 | 56 | `static void realWorld() throws Exception` | Historical and three Random seeds over 300 years, the rule as Game.reformTheMoneys() runs it, counted. |

