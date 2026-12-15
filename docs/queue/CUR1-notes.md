# CUR1 - the moneys reform themselves (notes)

Jerus, 2026-12-13 (desk chat): "Basically say every 150 years or something, if one keeps it enabled in settings, all the currencies including yours adjust, thus not affecting any charts too much". The brief is `docs/queue/CUR1.md`.

## What was built

- **`MoneyReform`** (new, the rule and the units). There is one shared date every 150 years from the founding: January 2050 for a 1900 city, then 2200 and so on (`EVERY_YEARS`).
  - At a date, every money whose prices have risen tenfold or more since the founding, in its unit of today, drops the whole powers of ten of that rise (`DATE_AT` = 10). The nations' moneys, the in-game US dollar and the city's own all do.
  - A money up less than tenfold keeps its unit, and nothing is ever multiplied up. After a date every money stands between one and ten times its founding level.
  - A money's level is its rate to the US dollar against its founding rate, times the in-game US price level, divided by its unit. The city's level is `PriceIndex.getIndex()` over the city's unit.
- **The city's half** is `Game.reformCurrency()`. It is the button's own reform, run at the start of the month (`Game.reformTheMoneys()`, the first statement of `nextMonth()`), in one step of ten to the zeros.
  - `Denomination.FACTORS` stay 10, 100 and 1000 for the button. The automatic step is any power of ten within `Denomination.MAX_UNIT`.
  - The button and its preview are unchanged, and a player's own reforms count: the city's level is read in today's unit.
- **The nations' half** is a unit and nothing else. The model keeps every foreign figure in its money's founding unit for ever (see "Where the units live"). `MoneyReform` holds each money's zeros, and the screens show and read foreign figures through it (`shown*`, `typed*`).
- **The switch** is on by default, in Settings ("The money", "Moneys reform themselves"), and saved with the city. Off, nothing happens by itself.
- **The notice**: one inbox notice on a date when something reformed ("Every money was reformed"). It names the date, the city's factor and its money's new name, the US dollar, and how many other moneys reformed with the largest. It ends: nothing real changed, and Settings can turn it off. There is no choice to make.
- **The save**: two DataSave fields, `moneysReform` (the switch) and `moneyZeros` (zeros per money code), restored in Game's load path. A save from before them loads with the switch on and every money in founding units, which is right for any city before 2050. No format bump is needed: no old save reads wrongly.

## The calls (each ★, with the reasons)

1. **★ Where the units live: at the edge for the foreign moneys, in the model for the city's.**
   - The in-game US dollar is the unit of every foreign price: dozens of model fields, constants and thresholds, the history series and the world file's rates. Dividing all of them at a date would be DenominationCheck's fourteen-faults lesson again (a constant in absolute money is a cached figure; a threshold is worse).
   - Doubles keep relative precision, so a founding-unit figure in 2200 is as exact as a reformed one.
   - The city's money already has a tested reform (the twin law), so its half reuses it.
   - Consequence: the model's traces and every conservation law are untouched by a foreign reform by construction. Only what a page says changes.
2. **★ The count is read on prices, in today's unit.** The brief says "drops the whole powers of ten it gained". The gain is the money's prices against the founding's, so a city whose player already lopped zeros by the button does not lose them again.
   - This was a fault found in building: the city's count first read `getIndex()` alone. That index is founding-relative and no reform divides it, so a city that had pressed the button would have dropped its zeros twice. It now reads index over unit.
3. **★ Early drops: yes, for the nations' moneys, past a thousand times (`EARLY_AT`), silently, and off with the switch.** Measured with MoneyReformCheck section 5 over 300 years (3,601 months):
   - Historical (seed 48213), 158 moneys:
     - 140 reform at 2050 and 158 at 2200.
     - 30 drop zeros early, the first in 2001. ZWN drops 17 zeros in all, VES 14 (5 at once in 2018); the rest 3 each.
     - The early ones are mostly the moneys that really redenominated: TRY (2005), GHS (2007), UAH, BYN (2016), RSD, AOA, ARS, SDG, ZWN (2006, 2008, 2009), VES (2008, 2018, 2021), TJS, UZS, SLE (2022), SRD, CDF, IRR, SYP.
     - Without early drops, ZWN would show rates of 10^17 for forty years, in a money Zimbabwe itself reformed three times.
   - Random (seeds 48213, 7, 99), 155 moneys: 142-143 reform at 2050 and 154-155 at 2200. 7 or 8 moneys drop early, from the 1980s, never more than three zeros at once.
   - The city's own money drops only at a date. Between dates its zeros are the player's (the button), as Jerus's brief has them.
   - An early drop makes no notice, so the inbox does not fill with a dozen foreign notices a century. A date makes the one notice.
4. **★ One step of ten to the zeros, not repeated button steps.** The brief offered "a wider step or two steps". `reformCurrency(10^z)` is one call whatever z is, and the twin law holds for it (DenominationCheck 3b). Repeating button steps would split one decision into several inbox lines and decision-log entries.
5. **★ A notice only when something dropped.** A date on which no money reached tenfold, possible on a deflating world, makes no notice and no record.
6. **★ The rankings' "Game US$" stays in the founding game dollar.**
   - The board compares the live city with saved cities, read from their history files, whose own units the board never reads.
   - One common unit is the honest column, and it is the founding game dollar.
   - The city's own money and real 2015 US$, the board's other two moneys, are unaffected.
7. **★ What is not converted**: real 2015 US$ (RealDollar, `dollarsPer2015Usd`, the world file's published figures such as a nation's GDP or its published land price a hectare), because it is a dated real unit.
   - Also not converted: a sentence kept as text, which stays in its day's units, and GameLog's developer file.
   - The city's kept sentences written after a date are in that day's units. These are the land receipts, the treasury journal's "Bought land with US$...", the decision log's peg and band lines, and the seller's money in a receipt (`Game.usdWords`/`usdPaid`/`pegShown`).

## Latent faults fixed (the button's, found by the automatic one)

- **The fare dial, the big one.** A reform divided the player's fare (`TaxPolicy.redenominate()`) and raised the network's unit (`setFareUnit()`). The network's own copy of the dial, `InfrastructureManager.fareDial`, waited for the month's step 6d to be told again. So every rider counted before 6d in the reform month read the fare times the reform: fewer riders, a different month, a different city.
  - How it was found. LongPlaytest's city at 2050 (62,233 people, prices 29,283 times the founding's), saved at month 1799 and loaded four ways. The automatic reform matched the button by 10,000 to the bit. The button by 16, exact in binary, parted the city as far: 0.41% of the month's output and 32 people in the reform month.
  - A reflection walk (`target/probe/Cur1Walk.java`, never committed) compared 7.1 million numbers at the press and a month on. 2,932 were left alone at the press and were money by the month's end. Scaling all of them by hand closed the twin exactly, and a bisect over their 641 shapes in 16 runs found one: `fareDial`.
  - The mend: `InfrastructureManager.redenominateFare(scale)`, called in `reformCurrency()` beside the unit. A city reformed before its first press reloads with the dial divided too (`keepTheFoundingState()`, beside the wage table; SaveFileCheck's every-field twins found it).
  - After: the same four ways, 40 of 40 rows OK at 1e-9, 63,837 people every way.
- **The cost sentinel** (display only). `Sector.redenominate()` divided `Output.costPerUnit` even when it held `Double.MAX_VALUE`, "nothing to cost". The screens read anything under MAX as a cost, so between the press and the month a line with no plant showed a cost of 1e307. The sentinel is now kept.
- **The mint.** `ForeignAccounts.redenominate()` did not divide the mint, the D$ an ounce and the D$ per US$ a gold standard holds. A city on gold that pressed the reform button kept its old mint price, so the gold points were off by the factor. Both are now divided by the scale with every other city-money figure.

## Left, and why

- **The twins still part by rounding, HCT2's class.** On the played city the first parting left after the trace's mends is a bond residue kept in one twin and dropped in the other (the trace, 3). DenominationCheck's town reformed by an exact 16 (`target/probe/Cur1Small.java`, never committed) parts in the second month only below 1e-15 of its money: an estate's `listedVacant` is 2.9e-21 against 0, lease funding halves sit near 1e-19, one cohort's late loan is 1.7e-10 apart. These are absolute dust floors that no unit follows (6-10, ruled to stand). HCT2's decade rows stay at main's size. The 16 pairs judge whether the parting moves cities or only paths (the trace and the pairs, below).
- `PriceIndex.MIN_BASE` (1e-9) is an absolute floor under the index's bases. A twin reformed four zeros past an uninflated city reached it: DenominationCheck 3b's first draft parted at 5% on the price level.
  - A real automatic reform never takes a city below its founding magnitude: by the rule, after a date its figures are 1-10 times the founding's.
  - The button alone can reach the floor, by lopping 10^9 off a city whose prices never rose. That is a pre-existing limit and not this batch's. 3b uses the one zero a real date drops.
- The headline tile's "fxRate" sparkline (UserInterface) plots a shape, unchanged by a scale, so it is left alone.
- `LandMap.hoverWords()`, the static card the harnesses read, says the model's dollar. The map's own card (`LandReads.Point.words`, which MapView calls) says today's.

## The slices (Sonnet, `target/cur1-display-rule.md`), and what the review changed

- **A**: the trade page (about 70 sites, its charts' series), the vault's table, PartnersView, the summary, the nation card. Review: kept as built.
- **B**: PolicyScreen (about 65 lines through `curUsd`/`curIn`/`usdNow`/`perUsdToday`), BorrowScreen (the typed amount abroad in and out with `typedIn`), FinancesScreen, GovernmentScreen, UserInterface, CentralDials, CentralBankScreen.
  - `thinVaultWords`'s three-argument form, which a harness calls, reads as before any reform.
  - Review: kept as built.
- **C**: LandScreen (28 sites), BuildScreen, HistoryScreen's series, LandClassView, YearBook.
  - Review changes:
    - YearBook's new overloads had no caller, and Game's `writeBooks()` now passes the reform.
    - The land map's hover line "On offer: ... US$" had no Game. It now has an overload through `LandReads.Point.words`, called by MapView's two cards.
    - The decision lines and receipts in Game were the builder's.
- `MoneyReform.zerosOf(null)` is safe (a code that is no money, an ounce): a TreeMap throws on a null key.

## The review's mends (REV-CUR1, fifteen P1s; the orchestrator's ruling, 18:40)

The bar: a finding is mended if a player would notice it. Each mend has a fixture that is red with the mend taken out (the mutation worktree, every mend out at once, `target/mutate.pl`).

1. **Mended.** The treasury's last close, its raised and repaid and its surplus are divided in a reform (`reformCurrency()`). Left in the old money, a reform by a hundred opened the next month's bridge on the old balance and paid a hundred times the surplus-share grant (TaxPolicy:745). DenominationCheck #1: the close, the flows and the grant over the factor.
2. **Mended.** DenominationCheck's button twin is a control again: no automatic reform forced on it, the decade back to main's 88 months at the button's factor (its seven decade rows read main's known HCT2 values to the digit). The moneys' own reform is checked on its real date instead: LongPlaytest saves the played city at m1799 and plays two copies 14 months across m1801, on and off, every month compared (people, index, GDP, rent, rate, cash, debt, deposits), held to 1e-9 the month before, the date's month and the month after; the switch off holds the unit and tells nothing; the reform is told once, in its month. DenominationCheck's plain bus town holds the switch and the notice inside a skip.
3. **Mended.** HistorySave rounds a fresh money figure on the founding money's grid (`money2` = round2(v x unit) / unit; FX four places, shelf prices six), the grid a rebase keeps, so old and new entries follow one rule and an FX rate never rounds to zero sooner than at the founding. The history saves its unit. DenominationCheck #3: the month after a reform within a founding cent, the rollover's month of spending and the fund's year at 1e-9. A rate keeps four places from a tenth up, as before to the bit, and four significant figures under it (`rate4`, the world's moneys and the city's own alike), so a positive rate never records as nought at any size: EP1b's review found the century file's early euro and yuan recorded as 0. MoneyReformCheck, red with four places alone.
4. **Mended** with 11. LongPlaytest's minimum borrowing (5000 x FACTOR) and its .01 FX floor are founding money in today's unit (`LongPlaytest.founding()`); the US-dollar ask stays in US dollars, which the model keeps in founding units.
5. **The evidence** (below): the trace and the 16 pairs.
6.-10. **Ruled: the guards stand** (HomeMarket, RealEstate, PriceIndex, HouseholdBalance, Education, Exchange, LoanPackage, Bank, CentralBank, BondMarket, FundLedger, AutoBuilder, Game), as they stood at the founding, no blanket scaling; the pairs judge whether they bias a reformed city (below).
11. **Mended.** The households' chain reads the cent and the floor under the move in founding money (`chainOpen(..., unit)`), M0's move the same. MoneyReformCheck: ten founding cents flagged at unit 1 and after a reform by a thousand.
12. **Mended.** The fare dial the network applied is saved (`DataSave.appliedFare`) and reloaded before the riders use it, not the edit waiting for the month. DenominationCheck's bus town: edited, saved, reloaded; the dial, the fare share and the riders the live city's.
13. **Mended** (Sonnet slice). Money typed and not yet sent (the Borrow ask, its typing and refusal, the Trade amount, the staged lever) is cleared when the units move (`UserInterface.dropDraftsIfUnitsMoved()`, in `redraw()`, the clock's draw and the month's landing, which draws at once). BorrowScreenCheck 11.
14. **Mended.** A skip's report goes into the new unit with the city (`TimeSkipReport.redenominate()`), so its change and sums read one unit. A replayed month reads the recording's history put back in its own unit (`HistorySave.inUnit()`, ReplayCity). DenominationCheck (the skip) and ReplayCheck (a month before a reform).
15. **Mended.** The year book divides a nation's rate when the dollar alone drops zeros (a money is three capitals), and the US price index, a ratio, is never divided (YearBook, HistoryScreen, TradeScreen). MoneyReformCheck.

## The trace and the pairs (REV-CUR1 5)

**The trace.** LongPlaytest saves the played city at m1799 (`-Dplaytest.twins`; its prices 252 times the founding's, two zeros at the date). The probe loads it twice, sets the switch on in one, and walks every number of both cities after each step of months 1801 and 1802 (`target/probe/Cur1Date.java` with `Cur1Walk.java`, hooks on the month's statements; never committed). The first decisions that differed, in order:

1. **The builder's payback year** (`AutoBuilder.paidMonths`), read at the pass in the date's month. It was left in the old money, so `paid()`'s lesser of the month and the year read the month alone, for a year. Behind it, **the national accounts' bus fares and bill** (`transitFares`, `transitSpending`) and the write-offs added back were also left in the old money: the month's revenue read 2.33 times over. Mended in 2d92ddf91. AutoBuildCheck 12 and the bus towns' accounts rows are red with the mends taken out.
2. **The homes' power tariff.** The strike in the reform's month reads the last dispatch's rows, and the reform had left each row's running cost a kWh (`PowerDispatch.Row.marginal`) in the old unit. The struck plants' running cost read 100 times over and the homes' cost of service 10.6 times. The played city's rate case was heard that month, so the tariff, and every home's bill, ran 1.62 times for a year. Mended in d28108205: the rows are scaled along with what they earned. HomePowerCheck 12 is red with the mend taken out. With the mend the twins hold at m1802 (1,270,105 people each); before it they parted there by 16 people.
3. **Rounding, left.** The first parting that remains is in the households' bond holdings in the date's month. A cell that sells the whole of a bond keeps the subtraction's residue in one twin (4.7e-24 of face a household) and drops it in the other (`BondMarket.Settle.settle()`, `max(0, face - q / households)`). This is neither a floor nor a unit: it is the last bit of a division by a hundred, which is not exact in binary. It is the ruling's case: the law cannot be exact through a chaotic city.

**The pairs.** Sixteen seeds of the ensemble's runner (AUTO2, 2,400 months), each played with the switch on (d28108205) and off (60761e566, `-Densemble.moneyReform=off`; the mends since act only inside a reform, so it is the same model). All 16 pairs are identical to m1800. Each AUTO2 city drops one zero at the date. Output is in founding money (on's times ten). Ratios are on over off:

| seed | people m2000, on | ratio | people m2400, on | ratio | output m2000 ratio | output m2400 ratio | first month apart |
|---|---|---|---|---|---|---|---|
| 0 | 1728460 | 0.996 | 4799464 | 1.036 | 1.014 | 0.874 | 1858 |
| 1 | 4452612 | 0.998 | 8113447 | 0.962 | 1.005 | 0.937 | 1921 |
| 2 | 4879844 | 0.820 | 8333597 | 0.822 | 0.666 | 0.544 | 1857 |
| 3 | 3194591 | 1.000 | 4832065 | 1.000 | 1.000 | 1.001 | 2316 |
| 4 | 3017998 | 1.000 | 4514253 | 0.899 | 1.000 | 1.001 | 2050 |
| 5 | 3288775 | 1.013 | 5571383 | 0.908 | 1.037 | 0.785 | 1844 |
| 6 | 3722443 | 0.825 | 7708801 | 1.158 | 0.844 | 1.264 | 1815 |
| 7 | 3295800 | 0.967 | 6553211 | 0.666 | 0.962 | 0.997 | 1820 |
| 8 | 2864911 | 1.010 | 5458442 | 0.928 | 0.996 | 0.990 | 1818 |
| 9 | 4244102 | 1.030 | 6464835 | 0.816 | 1.097 | 0.765 | 1838 |
| 10 | 3843801 | 1.005 | 7005308 | 1.028 | 1.008 | 0.928 | 1838 |
| 11 | 3579099 | 1.000 | 5495270 | 0.991 | 1.075 | 0.993 | 1860 |
| 12 | 2607609 | 1.033 | 4673422 | 0.766 | 0.852 | 0.520 | 1808 |
| 13 | 3140816 | 0.998 | 4925618 | 0.950 | 1.022 | 1.052 | 1816 |
| 14 | 4142048 | 1.018 | 6165075 | 0.905 | 1.044 | 0.989 | 1815 |
| 15 | 2793243 | 1.000 | 5093656 | 0.731 | 1.000 | 0.819 | 2199 |

- **They part late now.** The first month whose people differ ranges from 1808 to 2316 (half by 1840). Seeds 3, 15 and 4 are identical until 2316, 2199 and 2050. Before the power mend every pair parted in 1802-1807.
- **No lean that holds.** People, on below off, of the pairs that have parted: 6 of 13 at m2000, 8 of 13 at m2100, 6 of 14 at m2200, 12 of 15 at m2400. Output at m2400: 12 of 16. The ruling's bar (about 12 of 16) is met at m2400 alone, and the marks before it lean the other way or not at all.
- **The traced path holds no floor to scale.** Its first parting is a rounding residue (the trace, 3), so the ruling's remedy, the floors on the traced path scaled with the unit, has nothing to act on. Left for Delta 2's judgment, with these figures.

## Delta 2's mends (REV-CUR1 delta 2; the ruling, 23:26)

Each site has a line of its own, red with that one site put back (no combined mutations: `target/probe/mutate.sh`, the site's file compiled apart, run through a driver with the harness's own lines; never committed).

1. **The treasury's advances** scale (`DebtManager.redenominate`), so the port's freight reads what the city owes in one unit. MoneyReformCheck 9.
3. **The smallest issue's floor** (`Game.minimumIssueSize()`) and **a burial's month of saving** (`Game.burialThreshold()`) are the founding's in today's unit. They were the only live x FACTOR figures on the reform's path the audit found unscaled: after AUTO2's one-zero reform both stood ten times too high. MoneyReformCheck 9, a line each.
4. **The drafts** a reform clears now include the fund's transfer, its ticket's order and loans, and a buyback's face and limit (`UserInterface.dropDraftsIfUnitsMoved()`). BorrowScreenCheck 11, a line each.
5. **The currency foot's apply button** (peg, re-peg, mint price) holds the clock while it is down, as Borrow's (`UserInterface.HOLDS_CLOCK`). BorrowScreenCheck 12 presses a staged peg with the clock at top speed.
6. **The Land office's parts** show the founding's dollars in today's and the US index as a ratio (`LandScreen.partsWords`). **A loan abroad is logged** in today's units of its money, as its receipt is. MoneyReformCheck 7 and 9.
7. **The builder's log** (cost, borrowed, land) scales, as the Build screen writes it. AutoBuildCheck 12. **The shed's points** no longer divide: capacity is a real quantity. MoneyReformCheck 9.
10. **The ensemble's rate floor** is the founding's cent in today's unit, as LongPlaytest's. It bound in none of the 64 runs (4 labels x 16 seeds): the least rate was 0.044 (seed 11, on, m1925). No pair needed a rerun.
11. **The twins** are held to the billionth through `TWIN_RESIDUE_AT`, the month LongPlaytest measured them first parting. On the box they never part in the year after (1.25e-10 at m1813), so the whole year is held.
12. **The playtest's founding-money sites** each go through a function of their own (`usdFor`, `localFor`, `borrowingFloor`, `forgivenFloor`, `auditCent`). MoneyReformCheck 10 holds each on a city reformed by a thousand, a line each.
2 and 9 stand (the auction grid, MoneyAudit's tolerance). Neither trace below lands on them.

**The traces (s2 and s12, the pairs that part furthest).** Both cities were replayed from the founding with the switch turned on in one twin at m1799. Every figure was walked after each month (`target/probe/Cur1Ens.java`).
- **s2:** the first parting is at m1801, in the households' bond holdings. A cell's bonds are held as arrays ordered by id. The reformed twin keeps two bonds at 1.3e-23 and 8.5e-22 of face a household, where the plain twin came to exactly nought and removed them. Its arrays sit two places further on: the plain twin's faces[3], 5.9186205270932980e-06, is the reformed twin's faces[5], 5.9186205270933020e-07, times ten. This is residue (c), `BondMarket.Settle.settle()`'s `max(0, face - q / households)`, the last bit of a division by ten. People are equal through m1818.
- **s12:** the first parting is also at m1801 in the bond faces, residue (c), with figures of the same kind (1e-22 to 1e-26). The parking lists shift at m1803, and people part at m1804 by one.
- **The lean:** the late systematic faults delta 2 found are mended: the issue floor and the burial threshold were ten times too high after the reform, and the advances were left in the old unit. What remains at both first partings is residue (c), which is scatter.

## Delta 3's mends (REV-CUR1 delta 3; the ruling, 01:47)

- A. **The money's epoch** (`Game.moneyEpoch()`) is raised once at every reform that moves a money the player types in: the city's (the button's or the automatic one) or one of the eight it borrows, trades and pegs in (`WorldMoneys.EIGHT`, `Reform.touchesTheCity()`). Another nation's early drop raises none: raised there, it made every live control on every screen inert in that month (KeptCheck 34's held fare slider, red here); the screens' own units key (`UserInterface.unitsOf`) reads the same eight (`MoneyReform.dealtIn`). Every draw reads the units first (`UserInterface.clearMenu`): a page drawn after a reform by any other way than the clock's (a tab opened after a skip; KeptCheck's own draws) left the units key stale, and the next redraw took the move for new and dropped a draft typed in the new money (KeptCheck 78's policy-rate dial, red on the box: nothing staged at its thumb; BorrowScreenCheck 11 now opens a page after a reform with no draw between). A city opened in the window takes its own units as the window's mark, as a new window does (`leaveTheLastCity`; NewGameCheck 19 named the mark left from the last city). A held slider lets go across a reform, as every staged draft does; KeptCheck 78 asserts that when a reform lands under its hand. Every press that sends money takes the epoch in the draw that drew its figures. `Game.inMoneyOf(epoch, action)` runs the action, or refuses it with one inbox line ("The money was reformed; re-enter it", resolved at the next month), and the screen redraws. The presses: the book's and the console's Buy back, Borrow, the fund's Place it, pay in, draw out and loans, Trade's exchange, Policy's Apply and Apply all, and the currency foot. A held press keeps the draw it began in, since the redraw waits for the release, so a reform under it is refused. **The live controls** are let go through Kept (`Kept.unitsMoved()`, raised where the drafts are dropped): a focused box is set to what the page holds, and a step chip or a Ladder drawn before the reform does nothing. This is silent, since nothing is sent. UserInterface's input layer is untouched (TOUR2). BorrowScreenCheck 13 holds each kind across a real reform (`Game.reformTheMoneysNextMonthForTest`), plus a focused box. Borrow and the currency foot hold the clock already. The fund's pay in, draw out and loans, Trade's exchange, Policy's Apply and the Ladder take the same call but have no held test of their own.
- B. **The month's subsidies and repairs** (`subsidyPaid`, `cityMaintenancePaid`) scale with the totals EconomyManager scales. MoneyReformCheck 9, a line each.
- C. **The auction tally's** saved faces, sold and asked, and its last sale, scale (`AuctionTally.redenominate`). MoneyReformCheck 9.
- D. **The ensemble** converts through LongPlaytest's `usdFor` and `localFor`, with no copy of its own. MoneyReformCheck 10 pins the rate under the floor, so **the clamp** binds, a line each. **The twin window** is `LongPlaytest.twinsPartedWhileHeld()` and `twinGap()`, which `scheduledReformTwins` reads. MoneyReformCheck 11 holds it on made-up rows: a pair that never parts, one past the billionth at the window's last month, and one a person apart at the date.
- E. **The builder's log** must show the right cost, borrowing and land, each sixteen times the reformed one, not just a cost above nought. AutoBuildCheck 12.

## Delta 4's mends (REV-CUR1 delta 4, on 1b8429ad1): the value, not the action

- **A sum the player can release is a `MoneyDraft`**: the amount and the money's epoch it was worked out in, the only way such a sum is set. A preset, a step, a door, a toggle, a quote, a shortfall or a gap stamps the epoch of the draw it was worked out in (`int drawn = moneyEpoch()`, taken in the draw, never at the press). A typed or live sum takes today's (`Game.draft`). A step keeps the older epoch of the two.
- **The gate is at the model call** (`Game.current(MoneyDraft...)`, with the inbox's one line). It covers the fund's pay in, draw out, share, bond and loan orders, the vault's buy and sell, a buyback, Borrow's issue (`Borrowing.issue(game, sum, ...)`) and the funding quote (`GapFunding.Quote` keeps its epoch; `issue()`). The pair, issue then build or buy, goes through as one (`GapFunding.issueThen()`), or neither runs. Build's card, the land office's and the map's (`cardOffers()`, what MapView's Buy on a loan runs) all go through it (1, 2). The vault's dollar loans for land check the dollar gap as drawn.
- **Every draw drops a stale draft** (`UserInterface.dropStaleDrafts()`, run when the units have not moved since the last draw). A sum put back by a press held across a reform is dropped, with the line, before a page shows it: Borrow's preset, Build's More ways, the vault's step, the fund ticket's toggle and its Pay in (3, 4). A staged lever keeps its epoch too (`PolicyScreen.stagedIn`), and each Apply asks it.
- **The review goes with the amount**, at a reform and when "Choose an amount" chooses one (5). A Place it drawn before a reform is refused, with the line, before it can ask for a review.
- **The dial takes the units at the press** (`Ladder`, `kept.pressedIn`). A page drawn under the hand (Space pressed mid-drag) hands the release to the ladder drawn in the new money, and the thumb taken in the old money lets go (6).
- **111** asserts that each term chooser opens. Where the pages' months earned the plot back, the city is put short again (7).

### Every sum a screen hands to a money-moving call, and its draft

| where | call | the sum | its draft |
|---|---|---|---|
| Borrow | `Borrowing.issue(game, sum, ask, quote)` | the ask | `borrowAsk`: typed, today's; a preset, a step, More ways, the draw's; Clear, none |
| the book's and the console's Buy back | `Game.buyBack(debt, face, max)` | the face | typed, its `FaceDraft` epoch; a chip, the draw's; none typed, today's |
| the fund's Pay in and Draw out | `fundPayIn`, `fundDrawOut(MoneyDraft)` | `fundAsk` | its steps, the draw's; the ticket's Pay in, the shortfall's draw |
| the fund's ticket | `fundBuyShares`, `fundBuyBond(..., MoneyDraft, limit)`; a sale (units) only while its draft is current | the quote's money | the ticket's draft: steps, parts and the toggle, the draw's; All free cash and Choose, today's |
| the fund's loans | `fundBuyPackages(kind, MoneyDraft)` | `loansAmount` | the chip, the draw's; typed, today's |
| Trade's exchange | `buyForeignCurrency`, `sellForeignCurrency(MoneyDraft, code)` | `tradeExchange` | the vault's steps and the ask's steps, the draw's; typed, today's |
| Build's funding cards | `GapFunding.issueThen(g, quote, cap, build)` | the gap | the quote's (struck in the draw) |
| the land office's and the map's cards, cash | the same, then the purchase | the gap | the quote's |
| the land office's dollar loans | `handleForeignForCash` after `current(gapSum)` | the dollar gap | the draw's |
| Build's More ways | `openBorrowFor(ask, drawn)`, then Borrow | the gap | the draw's |
| the land office's More ways | `openBorrowFor(ask, epoch)`, then Borrow | the gap, read at the press | today's |
| Policy's Apply (the tray, a card's bar, the currency foot) | the lever's setter | the staged value | `stagedIn`: a stepper and the old par, the draw's; a dial, its press's units |
| the Bank's preferred offer | `handleLongBondForCash`, `handleTBillLogic(preferredOfferShortBy())` | read at the press | today's |
| the overdraft, a purchase in cash, a build | `onTheOverdraft(invoice)`, `buyLandParcels`, `buildStack` | read from the model at the press | today's |

### The fixtures, each red before

- **BorrowScreenCheck 14.** Each press is held while a real reform lands: Borrow's preset, the ticket's "by amount", Pay in and the vault's step. Each drops its sum and the inbox has the line, after a control pressed in its own money puts the sum there. A reform clears the review, and Choose opens none. The wage floor's dial, with Space pressed mid-drag, stages nothing.
- **FundingPageCheck 8.** Build's, the office's and the map's bond and bill are drawn before a reform of a hundred and let go after it, the city given the cash for the order itself first, so only the pair's refusal holds it back. So are the vault's dollar bond and note for land. The books are as they were, nothing is placed and the line is there. Build's More ways carries no ask; the office's asks for today's gap.
- **MoneyReformCheck 13.** Each draft call on a reformed city, and the draft's steps.
- **KeptCheck 78.** The research town's grant is held with a reform armed under it, the page drawn while it is held: nothing is staged. **111**: both term choosers open.

## Delta 5's ruling (REV-CUR1 delta 5, on a5c538468: FIX, 4 P1 + 3 P2; close the class)

The class: the draft's epoch belongs to a press, not to a control. (i) Navigation (select, fit, back, open) never carries a money epoch; only the money-moving action does. (ii) The epoch is captured at the press and travels with it to the release; a redraw never re-arms an armed control with fresh amounts, a fresh limit or a fresh handler. (iii) The model call checks the draft against the exact ask it was quoted for, and refuses a mismatch or a cleared draft. (iv) A refused stale press tells the player why. One sweep proves it: every armed money control, a reform between press and release (mouse, Space and keys) refuses, tells, moves nothing; every navigation control works after a reform. Each finding a case in it; each mend red alone by a one-site mutation.

1. P1 Pieces chip (851-852), MapView 5743, 5795, 5976-5980: Select every offer, Fit, Back built once die silently after any reform.
2. P1 FinancesScreen 4634-4640, 4793-4801, 5832-5839: a partial Buy back held through a reform, Space before release: the same armed button gets a fresh handler for all the face, no limit (BorrowBench 565 stops without redrawing).
3. P1 CentralDials 351-359: Issue the new currency held across an automatic reform runs the old factor after its proposal was cleared; Denomination 134-140 checks the unchanged founding index and ceiling.
4. P1 KeptCheck 2631, 2682: assert the claims fold's visibility against tax and custody each month, exempt only proven absences, keep the rest of the coverage.
5. P2 LandScreen 3452-3453, Pieces 852: the map's note chip swallows a stale click before the loan guard can tell; FundingBench 297 must press the chip itself.
6. P2 Ladder 215-235: any key release removes the mouse epoch; keep the mouse and key lifetimes apart (BorrowBench 667-670 omits the key release).
7. P2 Borrowing 408-410, 433-439: one sum checked, another issued; BorrowScreen 332 passes the live draft beside the drawn ask; a cleared draft passes Game.current. Bind the draft to the quoted ask at draw, reject a mismatch.

Not CUR1's: MKT1 mends the reform's scaling of treasurySurplus and NationalAccounts' fares.

### Delta 5's mends: the press (`ui/Kept`, THE PRESS)

- **An armed control keeps its press.** `Kept.armed(n)` records the money's epoch when the mouse goes down on it, and apart from that when a key does; each press ends at its own release, so a key's release never ends the mouse's (6). The release hands its own press's epoch to what it runs. A button's action reads `Kept.pressedIn(event, drawn)`. A chip or an action button runs inside `Kept.letGo(n, ...)`, so a sum it stamps takes `Kept.pressedIn(drawn)`, the older of the two. A redraw under the hand renews the handler, never the press (2, 3, 7).
- **What a control runs belongs to the press too (ii).** A page drawn under the hand gave a held control the redraw's handler. The ticket's Pay in, held through Space, then ran a go drawn after the reform with no shortfall in it: it put nothing back and told nobody. Now `Kept.give`, and a draw's reset of a handler it omits, leave a held armed control's onAction and onMouseClicked as its press found them. The new ones go in once the release and its click have been delivered (`Kept.whenLetGo`). An action button's go waits the same way. A key's press ends when the focus leaves the control, so a key let go elsewhere never holds a control's go for ever. The ladder's release stays the latest draw's: its press's epoch refuses an old thumb, and the new money settles it.
- **The window, held weakly.** The presses read the window's money through `Kept.money(ui)`, which holds the window by a weak reference. The first cut kept two static lambdas over the last window made, and every closed fixture window stayed alive. The suite's release checks went red: RankingsCheck 23, KeptCheck's rail, UiSteadyCheck, MoneyPagesCheck, PolicyPagesCheck and ConstructionPageCheck.
- **Navigation reads no epoch** (1). The chip's own guard is gone: it compared every later click with the units the chip was built in. A chip that goes somewhere goes. Select every offer, Fit, Back, All the ways to pay and More ways all work after any reform, and after the map reopens.
- **A refused press tells, at the press** (iv, 5). Inside a press of a money gone since, `Kept.pressedIn(int)` posts the inbox's line, so a sum it stamps is dropped and the player is told why. The model's call refuses it too. The map's note chip now runs its loan, and the loan's guard tells (5).
- **The model checks the exact ask** (iii, 7). `Borrowing.issue(game, sum, ask, shown)` refuses a draft that is not its ask's sum, a cleared one included. Borrow's `Look` binds the draft beside its ask at the draw. The reform's Issue goes through `Game.reformCurrency(factor, epoch)` (3).
- **Found by the sweep.** A buyback's quick picks (a quarter, a half, all on offer) stamped the face's draft and then set the box. The box's own listener then restamped the draft as typed today. So "a quarter" pressed before a reform put back a quarter of the old line in the new money. `FinancesScreen.setCloseBox` now sets the box first.
- **Gone, once the press tells:** the early `Kept.current` returns in the fund's Pay in, Draw out and loans; the by-amount toggle's `refusedPress`; and the exchange's epoch check. The exchange's "choose an amount" now stamps the press's epoch.
- **KeptCheck (4).** Each month on the Revenue page, the claims fold is asserted against `claimsDue()`, which sums tax and custody as GovernmentScreen does: shown when due, hidden when not. A disappearance exempts the fold's toggle only where the claims are proven gone: shown last month and not due now. Everything else keeps its coverage.

### The sweep

- **BorrowScreenCheck 15.** Nineteen money controls, each held in three ways while a real reform lands: the mouse alone; Space pressed under the hand; an arrow pressed and let go mid-hold, then Space. A press that holds the clock has the reform land at once.
  - The money it moves: Borrow's button; the book's and the console's Buy back, half the line asked; the fund's Place it, Pay in, Draw out and loans order; the exchange, asked and not; the peg's apply; the reform's Issue.
  - The sums it puts back: Borrow's preset; the ticket's by amount, its + step and its Pay in; the vault's step; a quarter; the peg's step; the wage floor's dial.
  - Each press moves no money and puts back no sum, and the inbox says why.
- **FundingPageCheck 9.** Each control is the real node, held in the same three ways: Build's and the office's bond and bill cards, the vault's dollar bond and note, and the map card's bond button and note chip. The map's Select every offer, Fit, All the ways to pay and Back are pressed after a reform, and again after another with the map reopened. More ways is pressed on both pages.
- **The bench, made honest.** A release fired at a node the redraw had taken from the scene never reached the scene's filters, so the window held the clock until the pointer moved. The next case's month never landed, and its reform never came. The bench now moves the pointer after such a release, as a player's hand does (`BorrowBench.movedOn`). "Held while a reform landed" now reads the epoch as the reform crossed, not at the release: the Issue's own reform had passed for the bench's.
- **Two cases with no reform** (BorrowScreenCheck 15). The Issue held while the page is drawn again with a hundred staged issues the ten it was pressed for. A key pressed on the Issue and let go after the focus moved on leaves no press behind: the next click issues what the page shows.
- **MoneyReformCheck 13.** Borrow's issue books nothing and tells when its draft is of today's money but another sum than its ask, or cleared. The same ask with its own sum books.

## Delta 6's ruling (REV-CUR1 delta 6, on 0de25e1c0: FIX, 5 P1 + 2 P2; close it from the other end)

Six rounds guarded press by press, and each left another gesture. Two rules close it. (A) A reform aborts all input in flight: every live press on every control (every mouse button, Space, keys) is cancelled, every abandoned or pending handler dropped, every amount box being edited reset to its value in the new money, and one notice says "The money was reformed: amounts were reset in the new money." A release, click or keystroke of an aborted press does nothing. (B) Every money-moving model call checks the epoch: the bank's Issue and accept, the cash Accept, the overdraft cards and Call it.

1. P1 Kept 1187-1188, Ladder 194-196, 234-236: every mouse button shares one press. A right-click mid-drag after Space's redraw overwrote the old epoch, and its release staged the old thumb in the new money. Match the primary gesture only.
2. P1 UserInterface 7023-7031, Kept 1195-1239: a lost mouse-up left the press and its old handler on the control; a quarter chosen after could still buy all. Cancel abandoned presses at focus loss too.
3. P1 UserInterface 1583-1594, 6954; FinancesScreen 5577-5581; BorrowScreen 561-565, 633: a digit typed in a focused box after a reform, before the release, stamped the whole old number as current.
4. P1 BankScreen 6012-6054, Pieces 1925-1926: the bank's Issue and accept ignored the press's epoch; the cash Accept was unarmed.
5. P2 BuildScreen 6416, 6487; LandScreen 2977, 3135; FinancesScreen 5962: the overdraft cards and Call it paid at live prices, and the sweep left them out.
6. P1 KeptCheck 2677-2715: the claims fold's exemption weakened every page's floor (four shared of six where it was six of twelve).
7. P2 BorrowBench 589-591, FundingBench 396-398: the benches clicked a node the redraw had taken away.

### Delta 6's mends

- **A reform aborts all input in flight** (`ui/Kept`, THE REFORM). Every control a page keeps registers with the reform (`abortable`): armed controls, chips, boxes and the ladder's bars. At a reform, `Kept.reformed()` lets go of every press on record, drops every handler a draw left waiting, and notes what was in flight. Then `dropDraftsIfUnitsMoved` posts the one line. What is left of a press taken before it does nothing: its drags, its release, the click the scene makes of it, a held key's repeats and what they type, and its key's release. A button is disarmed; its key let go still reaches it, so it comes up, and the action that fires is consumed.
- **The window draws at once on a reform**, a held press or not (3). A box under the hand shows the new money before a key reaches it, so the digit typed lands in an empty box and Enter stamps nothing old.
- **The primary button alone** (1). Another button pressed, released or clicked during a press does nothing. It is consumed only while a press is on record: AlertRow's right-click stays the player's. The ladder's bars ignore every gesture but the primary one.
- **The focus leaving ends a mouse press** (2). Its release is lost, so the press is aborted as a reform aborts it. A press still on record when the next one starts lost its release elsewhere: the handlers that waited on it go in, or are dropped where the money has moved since.
- **Every money-moving model call checks the epoch** (B). `Game.acceptPreferredOffer(epoch)`, `fundPreferredOffer(epoch, bond)`, `onTheOverdraft(epoch, ...)` and `callLine(debt, epoch)` run inside `inMoneyOf`. The bank's page, Build's and the Land office's overdraft cards, and the book's Call it pass their press's epoch. The cash Accept is armed.
- **The benches release where JavaFX does** (7). The probe (`target/probe/FxRelease.java`) shows that JavaFX 21 sends the release and click of a press whose node has gone to the nearest ancestor still on show. A second button pressed mid-hold goes the same way. `FxConsume` shows that a filter added later on the same node still sees an earlier filter's consume. The hand lets go a turn after its other gestures, never in the same one: a release fired in the turn of a second button's click found that click's mark (`Kept.off()`, cleared on the next turn) still set, and hid a second button's release ending the press.
- **KeptCheck (6).** The claims fold is held to the accounts and exempt only where they prove it gone. Every other fold keeps the floor it always had: half the first page's toggles, every month. Three folds falling to one would be four of twelve, red.
- **The notice counts what was reset** (this pass, after the sweep pressed every control again). `Kept.reformed()` counts a mouse press with its button down and a key held on a control. The window counts the drafts typed and, now, Policy's staged changes: the reform drops them with their review in the tray, and the line now says so (MKT1's "and the notice says so"). Three counts went:
  - A focused box. Its digits are its screen's draft, counted with the drafts; a box with none, or a count or a search box, has nothing reset, and the line was false there.
  - A handler waiting on a press. It waits on a press counted already, or on one lost long since, which leaves nothing to see: the reform's own draw puts its successor in at once.
  - The line in the window's not-moved branch. Every reform `Kept` sees moves the units key (the city's unit, or a dealt-in money's zeros, `MoneyReform.touchesTheCity()`), so it could not run.
  The stale drop at the next press after a lost one went too: the reform, or the focus leaving, had already dropped or put in what waited.
- **KeptCheck 78, restated** (check-reality). A month that reforms the money under a held slider lets the thumb go; the node is the same.
- **MKT1's review (20:53, main's screens): a draft kept across a reform.** On this branch each draft was already reset at the reform (REV-CUR1 13) and refused by the model if older (delta 4). BorrowScreenCheck 16 now reads what the press after spends. Reset was chosen over rescaling, as the notice says and REV-CUR1 13 ruled. A buyback's face, reset, is all on offer, the page as it opens fresh, and its button says so. The same reopen under main's behaviour (both gates out) shows the old half's 500,000 in the box, its button clamped to the whole line. Borrow, the exchange and the fund spend the old draft in the new money: 32 reds.

### The sweep (delta 6)

- **BorrowScreenCheck 15.** A fourth way to hold: Space, then the other button clicked mid-hold. The bank's bond and bill Issue and accept, its cash Accept and a callable line's Call it are held all four ways. After each case, the control is shown again and takes a fresh press. A press whose release was lost (released off the window, or the focus gone and back), then a quarter, buys a quarter. Borrow's box and the buyback's face edited across a reform: the digit lands in the new money's empty box. A key held in a box types nothing after the reform. A right-click on the floor's track moves no thumb. A drag after the reform leaves the thumb where the new money draws it.
- **BorrowScreenCheck 16.** Seven drafts left across a reform, by the button and by the month: Borrow's amount, a buyback's half, a reserve purchase, the fund's transfer, its loans, its order and an order at its review. Each is reset and told; each press spends none of it.
- **FundingPageCheck 9.** The overdraft held the four ways; the other button mid-hold on every card; Back held across a reform; a fresh press after each.
- **MoneyReformCheck 14.** Each model call refuses a stale epoch on its own and runs in today's.
- **Every control works normally afterwards, read for real.** A press that only reached the control proved too little: a handler the reform left behind would have passed. After each case the control is pressed again as the hand presses it, and must do its work in the new money: the money it moves moves, and the sum it puts back comes back. The notice is read as the reform is drawn, the hand still down, and a button stands up then. A reform landed at once under a clock-holding press is drawn as a month draws it.
- **A key held on a dial.** End held on the floor's dial across the month's reform is told with the key still down. Its release stages nothing, and the next drag stages a floor.
- **Section 16's eighth draft:** Policy's staged floor, dropped, told, its foot gone.
- **The fixtures.**
  - Readings compare to a part in a billion of the larger. A peg after many reforms is near 1e-10, and the old tolerance, absolute below one, passed its devaluation as no move.
  - The bench stops the clock in the pulse the reform lands in. A timer started after the window's runs after it in each pulse. Before, a second month could land behind the reform, and its end settled the reform's line (`Inbox.takeMonth()`).
  - A town is renewed once its money is 10,000 times its own (`SWEEP_UNIT_LIMIT`). The sweep's reforms take zeros off with no rise in prices, and at a few millionths a dial's step rounded to nothing. The full sweep took 152 s over 25 towns, against 156 s over 9.
- **The bank's offer, made to sell.** Pieces.coverCash() holds an offer card's button when its sale comes up short. A sale of 129 lost to its fee, and after a month the curve's fair yield plus the 1% tail sat under 1/appetite (5%). The fixture asks half the offer and raises the expectations a half point at a time until the bond and the bill both sell.

## Checks

- **Final:** the box's named run after delta 2's mends (00:35, MoneyReformCheck, BorrowScreenCheck, AutoBuildCheck, LongPlaytest, DenominationCheck, CentralBankCheck, HomePowerCheck): main's known reds alone, except BorrowScreenCheck 12, whose bench opened Money with no page, which goes to the central bank's dials (UX22), and so found no peg button. It opens the currency page now. After merging main at 0.9.333, the box's named run (MoneyReformCheck, BorrowScreenCheck, AutoBuildCheck, LongPlaytest, PolicyPagesCheck, CentralBankCheck) is green, exit 0: the twins hold from m1800 to m1813 (1.25e-10 at m1813), and 4,798,543 people at m2405 at 13.12 yardsticks a month.
- **The twin law on the real date** is LongPlaytest's twins (the mends, 2); DenominationCheck's button twin is a control again.
- **Red by mutation, each mend out:** DenominationCheck #1, #3, #12, the skip and the bus towns' accounts; MoneyReformCheck 15, 4 and 11 and the rates; BorrowScreenCheck 11; ReplayCheck; AutoBuildCheck 12; HomePowerCheck 12.
- **Red by mutation, delta 2, each site alone** (19 runs, each red on its own line and nothing else): the advances, the issue floor, the burial's saving, the abroad log, the shed's points, the Land office's dollars and its index (MoneyReformCheck 9 and 7); `usdFor`, `localFor`, `borrowingFloor`, `forgivenFloor`, `auditCent` (MoneyReformCheck 10); the fund's transfer, its ticket, its loans, the buyback's face, its limit (BorrowScreenCheck 11); the held peg press (BorrowScreenCheck 12, its two lines); the builder's log (AutoBuildCheck 12).
- **Red by mutation, delta 3, each site alone** (22 runs, `target/probe/chain3.sh`): the subsidies, the repairs, the tally's faces sold, its faces asked, its last sale, and DebtManager's call (MoneyReformCheck 9, each on its own line); the epoch's raise at the button's reform and the refusal's notice (MoneyReformCheck 9); the clamp in `usdFor`, the clamp in `localFor` (MoneyReformCheck 10, a line each); the window's month, the people's gap and the factor (MoneyReformCheck 11); the automatic reform's raise, the book's Buy back, the console's, Place it, the step chip and the focused box (BorrowScreenCheck 13, each on its own lines; the two Buy backs, put back, buy a whole line in the old money, which leaves the next fixture without one); the builder's log's cost, borrowing and land (AutoBuildCheck 12, a line each). After the narrowing (4 runs, `target/probe/chain4.sh`): the automatic reform's raise taken out (BorrowScreenCheck 13, every held kind); raised at any drop (MoneyReformCheck 12, the foreign drop's line); the eight left out of `touchesTheCity` (MoneyReformCheck 12, the yen's lines); every money's zeros in the screens' units key (BorrowScreenCheck 11, the foreign drop's line); the units read taken out of `clearMenu` (BorrowScreenCheck 11, the page opened bare after a reform: both lines).
- **Red by mutation, delta 4, each site alone** (25 runs, `target/probe/chain6.sh`): the draft's gate itself (`Game.current`), the fund's pay in, draw out, shares, bonds and loans, the vault's buy and sell, the buyback, Borrow's issue and the funding quote's issue (MoneyReformCheck 13, each on its own lines); the pair's gate in `issueThen` (FundingPageCheck 8, all six pairs: Build's red since its city is given the cash after the reform, so the build alone can pay), Build's pair taken apart, the office's, Build's More ways stamped at the press, the vault's dollar gap (FundingPageCheck 8, each on its own lines); Borrow's preset, the ticket's toggle, Pay in's shortfall and the vault's step stamped at the press, Choose's review, the reform's review clear, the stale drop at every draw (BorrowScreenCheck 14, each on its own lines; the stale drop on all four held kinds), the press's units in the ladder (BorrowScreenCheck 14's floor and KeptCheck 78's research grant).
- **On the box, after delta 4's mends:** MoneyReformCheck, FundingPageCheck, BorrowScreenCheck and KeptCheck green. Two reds on the way were the mends' own: the fund's Place it held across a reform met the review the reform had cleared, and asked for a review instead of saying no (it now refuses an old draw first, with the line); and the ladder let go of the old thumb but left it, and its reading, where the old money put them until the next draw (it now puts both back where the new money draws them, KeptCheck 78's page equal to one built new).
- **After merging main (TXS1-B, 0.9.336), the box's whole suite:** two new reds. UiSteadyCheck's Borrow pages: PagePictures pressed the preset through its static city, null there (mended: `ui.game`). KeptCheck's Revenue, every fold open, in the panel: the claims fold comes and goes with the month's gains tax (months 0, 3 and 4 have it, 1 and 2 none, in this reformed city), so one toggle was shared where the check asked for half the months. A fold the month empties is not drawn (`claimsFold()`), which is right (check-reality): where the page's own set of folds moved, one month that kept a toggle across it is the proof; a page whose folds stand still still keeps them half the months. LongPlaytest green: 4,798,543 people at m2405, 13.63 yardsticks a month under the whole suite.
- **Red by mutation, delta 5, each site alone** (21 runs, `target/probe/chain7.sh`).
  - On its own lines: the chip's old units guard put back (FundingPageCheck 9: Select every offer, Fit, All the ways to pay and Back after a reform, and after another with the map reopened; the note chip's tell); the Issue without its press's epoch (BorrowScreenCheck 15); the claims fold hidden though due (KeptCheck's four Revenue pages); a key's release ending the mouse's press (the Buy backs, the by-amount toggle and the floor dial, in keys); Borrow's issue taking another sum or none (MoneyReformCheck 13); the press's epoch at a release (the floor dial); the face drafted before its box is set (a quarter); a held control's handler set at once (the ticket's Pay in under Space); an action button's go set at once (the restaged Issue; the exchange); a stray key's press kept (the stray key's Issue).
  - Behind the held-handler rule, so green alone. Each is red with that rule taken out (`target/probe/pairs.sh`: `Kept.give` and an action button's go set at once, which alone is red on its own two lines), each on lines beyond that base's: the book's and the console's Buy back reading the press's epoch; the tell at the press; the chip's `letGo`; the exchange's choose stamped with its press.
  - Green even then, and why. Borrow's go reading its press's epoch: its draft is bound to its ask, and a cleared one is refused, which MoneyReformCheck 13 shows red. The map card's note stamped with its press: no draw renews the map's card under the hand, so its chip always runs its own draw's quote. Both stay, so every money action reads its press the same way.
- **On the box, after delta 5's mends.** The first whole-suite run had six release checks red, all one fault: `Kept` kept the last window through two static lambdas (RankingsCheck 23, KeptCheck's rail, UiSteadyCheck, MoneyPagesCheck, PolicyPagesCheck and ConstructionPageCheck). MoneyReformCheck 13's control was red too, its issue handed no quote. Both are mended, and the nine harnesses are green. Then the whole suite again: known reds only (exit 3), Stale 0 firm. LongPlaytest is unmoved: 4,798,543 people at m2405, 13.33 yardsticks a month.
- **Red by mutation, delta 6, each site alone** (`target/probe/chain8.sh`, `chain9.sh`; BorrowScreenCheck 15 and 16, FundingPageCheck 9, MoneyReformCheck 14).
  - On its own lines:
    - The primary button alone: its press (6 lines), its release (6) and its click (5), the other button clicked mid-hold.
    - The ladder's bars' own guard (1). A stale drag (the floor's thumb, 1). The click the scene makes of a stale release (FundingPageCheck 9, 8).
    - A held key: its repeat (1) and what it types (1).
    - The focus leaving: it ends a mouse press (1); the window's watch on it (1); what waited put in at a lost press (1).
    - The reform letting go of every press (4).
    - Counted in flight: the mouse held (11, read as the reform is drawn) and a key held (End on the dial, 1). The in-flight line at all (11).
    - A button standing up at the reform (4). The drafts' line counting Policy's staged changes (2). The window drawing at once under a held press (the boxes' digits, 3).
    - The model's guards (MoneyReformCheck 14): the cash Accept (2), the Issue and accept (3), the overdraft (1) and Call it (2).
  - Two guards that back each other, so green alone. A stale release refused (rule A) is green alone, since the press's epoch (delta 5) refuses what it would run. With both out (`pair8.sh`), eight lines go red: the drafts' put-backs and the vault's and the quarter's work after.
  - The screens' half of B: the bank's three buttons, Call it and the two overdraft cards each hand the model their press's epoch. Each is green alone, green with A's stale release out (`chain8p.sh`), and green with the press's epoch out too (`chain8q.sh`; the overdraft runs' reds are that base's own, the same with no site taken out). The reason: a held control runs the handler drawn before the reform (delta 5's held-handler rule), and that handler stamps its own draw's epoch. The model's half, which is what B is for, is red alone (MoneyReformCheck 14).
  - Green, and why:
    - A key let go after a reform. The ladder commits through its key's press epoch (`LET_GO`), which the commit refuses, and a box's release types nothing.
    - A button's key-fired action. Space is the clock's in the city (the window's key filter), so no key fires a button there; the line stays for the menus.
    - The reform dropping what waited. Its own draw puts in every waiting handler's successor at once (`whenLetGo`, no press live), so no later release finds an old one; the drop keeps the list short.
    - A lost press taken off at the reform. Kept on record, it is refused at every turn (stale) and ended by the next press. Taking it off keeps a later reform from counting it while the mouse is down elsewhere.
- **On the box, after delta 6's mends** (the tree before the sweep was read for real): the whole suite, known reds only (exit 3), Stale 0 firm. LongPlaytest is unmoved: 4,798,543 people at m2405, 14.61 yardsticks a month with three checks on the box at once.
- **On the box, after the sweep was read for real (43aa65f91):** KeptCheck green (exit 0). MoneyReformCheck, BorrowScreenCheck, FundingPageCheck, PolicyPagesCheck, MoneyPagesCheck, UiSteadyCheck, FinancesPanelCheck and NewGameCheck green; DenominationCheck's "a decade on" seven are main's known red (exit 3). Stale 0 firm.
- **Here, after delta 3's mends:** MoneyReformCheck, AutoBuildCheck, BorrowScreenCheck, SaveFileCheck, PolicyPagesCheck, FinancesPanelCheck, AuctionCheck and DenominationCheck green, exit 0. SaveFileCheck names `moneyEpoch` among the fields a load does not keep: a loaded city is drawn afresh, with nothing pressed before the load.
- **On the box, after the narrowing:** the whole suite: NewGameCheck 19 alone red (the units mark left from the last city), mended; then NewGameCheck, BorrowScreenCheck, KeptCheck and MoneyReformCheck green, exit 0. LongPlaytest green here (the twins to m1813). KeptCheck 111's land fixture: this city, reformed at m1801, m3601 and m5401, pays for the whole shelf after 80 buys where main's falls short after 16 (the moneys move its path; the listing's dollars are main's code, untouched); the section now takes the cash under the best plot itself and gives it back after. Its laptop-only picture reds are known-reds row 94.
- **The bus towns** now assert the network's dial in founding money across a reform. With `redenominateFare` taken out, that row is red and nothing else is new (mutation run, `target/bc10.txt`).
- **MoneyReformCheck** covers the rule, the count on 300 years of three worlds, the early drops, the switch, the save, the notice and section 7, the vault's page in today's units.
- **SaveFileCheck** carries the switch off and the zeros (USD 1, ZWN 17) through a save. Its every-field twins found the founding-month reload of the fare dial.
- **LongPlaytest restates two continuity checks in the new unit** in the month the moneys reform: the households' chain and M0's move. A ledger restates its last close the same way (check-reality). Without that they were red at m1801 on the unit alone.
- **LongPlaytest moves (moves_playtest=yes).** Before the review the path matched main through m1815 and parted around m1876 (3,839,017 people at m2405 against main's 5,337,853); its twins parted in 1802 by 16 people until the power mend. After delta 2's mends the box ends at 4,798,543 people at m2405, 13.03 yardsticks a month; the twins hold to the billionth through the year after.
- **Month cost:** 13.03 yardsticks on the box after delta 2 (13.27 before it; main's about 13). The laptop's 14.87 was under AP14's load and is noise.
- **Probes** (`target/probe/`, never committed): Cur1Twin, Cur1Three (the four ways), Cur1Walk (the reflection walk), Cur1Fix (scale-and-bisect), Cur1Small (the town by an exact 16, month by month).

## For the manual

- **Settings, "The money": Moneys reform themselves** (on by default).
  - Every 150 years from the founding (January 2050 for a city founded in 1900), every money whose prices have risen tenfold or more since the founding drops the zeros of that rise. That covers the city's own money, the US dollar and every nation's money.
  - A money up 40 times becomes four of the new unit for every forty of the old, so its prices read again as they did at the founding, between one and ten times.
  - Nothing real changes: every price, wage, balance, loan and chart is the same value in the new unit, and the charts are redrawn in it.
  - One inbox notice says what reformed. The city's money takes its new name as with the reform button, which stays the player's to press at any time.
  - A nation's money whose prices pass a thousand times between dates (a hyperinflation) drops its zeros at once, as Zimbabwe, Venezuela and Turkey did, with no notice.
  - Turning the setting off stops all of it. The setting is kept with the city.
