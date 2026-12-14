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

- **The twins still part at dust level, HCT2's class.** DenominationCheck's town reformed by an exact 16 (`target/probe/Cur1Small.java`, never committed) parts in the second month only below 1e-15 of its money. Examples: an estate's `listedVacant` is 2.9e-21 against 0, lease funding halves sit near 1e-19, and one cohort's late loan is 1.7e-10 apart. These are absolute dust floors in the housing market that no unit follows. They part the twins as rounding does: HCT2's decade rows stay at main's size (output 6.36e-5 apart), and LongPlaytest's single path still leaves main's around m1876. That is older than this batch and broad; whether the reform moves cities rather than paths is the 80's question.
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
3. **Mended.** HistorySave rounds a fresh money figure on the founding money's grid (`money2` = round2(v x unit) / unit; FX four places, shelf prices six), the grid a rebase keeps, so old and new entries follow one rule and an FX rate never rounds to zero sooner than at the founding. The history saves its unit. DenominationCheck #3: the month after a reform within a founding cent, the rollover's month of spending and the fund's year at 1e-9.
4. **Mended** with 11. LongPlaytest's minimum borrowing (5000 x FACTOR) and its .01 FX floor are founding money in today's unit (`LongPlaytest.founding()`); the US-dollar ask stays in US dollars, which the model keeps in founding units.
5. **The evidence** (below): the trace and the 16 pairs.
6.-10. **Ruled: the guards stand** (HomeMarket, RealEstate, PriceIndex, HouseholdBalance, Education, Exchange, LoanPackage, Bank, CentralBank, BondMarket, FundLedger, AutoBuilder, Game), as they stood at the founding, no blanket scaling; the pairs judge whether they bias a reformed city (below).
11. **Mended.** The households' chain reads the cent and the floor under the move in founding money (`chainOpen(..., unit)`), M0's move the same. MoneyReformCheck: ten founding cents flagged at unit 1 and after a reform by a thousand.
12. **Mended.** The fare dial the network applied is saved (`DataSave.appliedFare`) and reloaded before the riders use it, not the edit waiting for the month. DenominationCheck's bus town: edited, saved, reloaded; the dial, the fare share and the riders the live city's.
13. **Mended** (Sonnet slice). Money typed and not yet sent (the Borrow ask, its typing and refusal, the Trade amount, the staged lever) is cleared when the units move (`UserInterface.dropDraftsIfUnitsMoved()`, in `redraw()`, the clock's draw and the month's landing, which draws at once). BorrowScreenCheck 11.
14. **Mended.** A skip's report goes into the new unit with the city (`TimeSkipReport.redenominate()`), so its change and sums read one unit. A replayed month reads the recording's history put back in its own unit (`HistorySave.inUnit()`, ReplayCity). DenominationCheck (the skip) and ReplayCheck (a month before a reform).
15. **Mended.** The year book divides a nation's rate when the dollar alone drops zeros (a money is three capitals), and the US price index, a ratio, is never divided (YearBook, HistoryScreen, TradeScreen). MoneyReformCheck.

## Checks

- **Final** (`batch-check.sh DenominationCheck MoneyReformCheck SaveFileCheck LongPlaytest GroundSkipCheck`, on the laptop: AP14's dry run held the box): exit 3. The only reds are main's known ones: HCT2's seven decade rows in DenominationCheck and LP-G2's landlords in GroundSkipCheck. Compile, maps and Stale (0 firm) are clean.
- **DenominationCheck 3b** is the twin law for the automatic reform: one zero at a date, in the same month and a year on at 1e-9, before the decade's inherited drift.
- **The bus towns** now assert the network's dial in founding money across a reform. With `redenominateFare` taken out, that row is red and nothing else is new (mutation run, `target/bc10.txt`).
- **MoneyReformCheck** covers the rule, the count on 300 years of three worlds, the early drops, the switch, the save, the notice and section 7, the vault's page in today's units.
- **SaveFileCheck** carries the switch off and the zeros (USD 1, ZWN 17) through a save. Its every-field twins found the founding-month reload of the fare dial.
- **LongPlaytest restates two continuity checks in the new unit** in the month the moneys reform: the households' chain and M0's move. A ledger restates its last close the same way (check-reality). Without that they were red at m1801 on the unit alone.
- **LongPlaytest moves (moves_playtest=yes).** On the box, main ends at 5,337,853 people at m2405 and CUR1 at 3,839,017. The paths match through m1815, where prices are exactly a hundredth, and part around m1876 (8, 10 or 11 turbines).
  - An exact ÷2 reform parts there too (4,106,439). A 1e-13 nudge or a $1 nudge with no reform reproduces main to the digit.
  - The fare mend does not change that path (still 3,839,017 on the box).
  - The rest is the dust floors under "Left, and why". The 80 at the ensemble judges whether cities move or only paths.
- **Month cost:** 13.27 yardsticks on the box (main's about 13). The laptop's 14.87 was under AP14's load and is noise.
- **Probes** (`target/probe/`, never committed): Cur1Twin, Cur1Three (the four ways), Cur1Walk (the reflection walk), Cur1Fix (scale-and-bisect), Cur1Small (the town by an exact 16, month by month).

## For the manual

- **Settings, "The money": Moneys reform themselves** (on by default).
  - Every 150 years from the founding (January 2050 for a city founded in 1900), every money whose prices have risen tenfold or more since the founding drops the zeros of that rise. That covers the city's own money, the US dollar and every nation's money.
  - A money up 40 times becomes four of the new unit for every forty of the old, so its prices read again as they did at the founding, between one and ten times.
  - Nothing real changes: every price, wage, balance, loan and chart is the same value in the new unit, and the charts are redrawn in it.
  - One inbox notice says what reformed. The city's money takes its new name as with the reform button, which stays the player's to press at any time.
  - A nation's money whose prices pass a thousand times between dates (a hyperinflation) drops its zeros at once, as Zimbabwe, Venezuela and Turkey did, with no notice.
  - Turning the setting off stops all of it. The setting is kept with the city.
