# UX8 - the figures read one way: notes

Batch UX8, built by a headless Opus session from the orchestrator's brief (`docs/queue/UX8.md`), on
`batch/UX8` cut from main at ca3527fc8 (0.9.229, which holds UX2). Every call this batch took without
Jerus is marked ★.

## 1. What it builds

1. **One money formatter.** `Formats` (the model's) has the rule and `ui/Money` (the interface's) reads
   it. A figure in text is whole dollars under $10,000, then three significant figures in k, M, B or T
   (`Formats.figure`): "$948k", "$14.2M", "$2.26T"; the price of one thing is whole to $1M (3b, 1). Nothing
   goes past T: 1,320 trillion is "$1,320T".
   The private `money()` copies (AutoBuilder, DecisionLog's readers, Inbox, IndustryView, OilView,
   LandMap, NationsMap, RefineryView, LandClassView, CityNeeds) go through it.
2. **A column in one unit.** `Formats.Unit.ofColumn(largest)` is the unit a table's largest figure takes
   (under 100,000 of it, one decimal); the unit is said once, in the card's or table's head
   ("$ millions, rounded"), and the cells are bare figures with separators, right-aligned. Built into
   `ui/Statement` (bookLine and bookTotal), StatementView (a sector's income, cash and balance sheets),
   the bank's sheet, equity and books, the fund's kinds, portfolio and ladders, the debt desk and the
   bond tables, and the central bank's balance sheet and its ladders.
3. **Axes.** TimeChart and History read the unit of the largest tick: "$0 · $1T · $2T".
4. **The sign.** The city's sign is the same on every page ("$"; "D$" is gone from the pages), the
   minus is a true minus before it ("−$2.0T"), and a foreign money's mark ("US$", "€") stands only where
   two moneys meet. Where a foreign mark would be the city's own sign, the code stands in for it
   (`ForeignAccounts.markOf`).
5. **Factors and units.** `Formats.factor` "×30.7k" and `Formats.times` "30.7k×", three significant
   figures at most; the wage floor's step says "a month"; Zoning's pages in km² throughout.

## 2. The calls ★

- **Three figures in text, and a third digit that is zero under ten is dropped**: "$2.0T", not "$2.00T".
  "$25.0M" keeps its third figure.
- **Two names, not eight**: a sum (`Money.money`, `Formats.sum`) and a price (`Money.unitPrice`,
  `Formats.amount`). The old names (moneyFull, usdFull, signedTight, dFull) stay as doors to the same two,
  so a page's line is unchanged where it already read right.
- **The planners' sentences keep their bytes** (the trace, t-house.csv and t-bank.csv hold two of them, and
  saved games hold others): `Formats.read()` reads a sentence at the page's door, so "$14,155,161.0k" is
  "$14.2B" on the page, and an old save's sentences read the same way.
- **A foreign money is marked, and the city's never is.** ("D$" was the mark on the city's own money where
  two meet: now the other is marked.) `Currency.qualifiedSymbol()` stays for the save and the playtest's
  report; nothing on a page writes it.
- **An axis of an index, a rate, a per cent or a ratio keeps its decimals** (its largest tick under 1,000),
  and a reading of one (a card, a pin) keeps main's at any size.
- **What keeps the text's shape**: a two-column statement of text lines (`Pieces.statementLine`), a cell
  that holds a sum and its per cent (UNREALIZED, GAIN, "If closed now"), the desk foot's "coupon a month",
  and the vault's table, whose total cell holds two moneys.
- **An exact typed ask stays to the dollar** in Finances' ask box (`askShown`): the player typed it.
- **A count is not money**: `Money.shortNumber`, TradeScreen.compact, BuildScreen.pointsWords, Zoning's m³
  and the thresholds that are constants ("2×") are left.
- **"×1.000" in a young town is now "×1.00"**: three figures.
- **Property tax "a year" and "a month"** (the audit's line 84) is left: the brief's item 4 does not name it.
- **Build's "Buy the best" and the header's "real 2015 US$"** count as places where two moneys meet
  (MoneyWordsCheck's MEETS).
- **The log file's lines** (`GameLog.note`) are left as they are: the log is not a page.
- **`PagePictures` takes `-Dpictures.width` and `-Dpictures.height`** (default 1920 by 1080, as before).

## 3. What the checks showed

Run one at a time on this PC, committed memory read before each; the logs are in `target/ux8/logs`.

- **The four the brief names**: FormatsCheck (sections 4-10: every magnitude from $1 to $10^18 in text, in a
  column and on an axis; a column of mixed magnitudes; "$4T"; the read of a planner's sentence; factors),
  MoneySignCheck (its table recorded again in the new shape), MoneyWordsCheck (section 5 walks every page in
  a "$" city and a "kr" city: the city's one sign, the minus before it and a true one, no unit past T, no
  four digits of a smaller unit, "US$" only on the pages where two moneys meet) and CurrencyCheck (section 7:
  22 cities of eleven signs, before and after the figure: no foreign mark is the city's sign): 0 fails each.
- **UiSteadyCheck**: one red, main's (`-government-revenue`, UX10 in known-reds). **FrameCheck**: 0.
  **KeptCheck**: one red, main's (the Profit page's policyRow, HT1-H).
- **Green**: ZoningViewCheck, ChartCheck, ChartFitCheck, BankCheck, FB13Check, PegAnchorCheck,
  PlaytestFixCheck, InboxCheck, OilViewCheck, RefineryViewCheck, IndustryViewCheck, SectorStatementCheck,
  BuildCardCheck, LandClassCheck, LandCheck, LandmassCheck, PartnersCheck, VaultMoneysCheck, NewGameCheck,
  ShortSellingCheck, PolicyPreviewCheck, TradeBandCheck, ForeignChoiceCheck, RunWorksCheck, MaterialsCheck,
  ScaleCheck, StepsCheck, AutoBuildCheck, TreasuryCheck, CreditCheck, GoldPriceCheck, HistoryCheck,
  GlobeCheck, BondCheck, MarketCheck, CentralBankStatementCheck, ReadPathCheck, ReloadCheck, ReplayCheck,
  MortgageCheck, BuybackCheck, DeskCheck.
- **Red with main's lines only, digit for digit**: FundCheck (a limit posts at its limit), PriceLevelCheck
  (--twin-1900, three lines), SectorFlowCheck (two lines), CarCheck (no edge found) - all in known-reds.
- **Restated pins** (the text a page shows changed, what it asserts did not): GlobeCheck (the nation card),
  BuildCardCheck (a card's word is the planner's as a page reads it), ScaleCheck (ten billion people's money
  ends at T), LandCheck and LandClassCheck (a receipt's and a class's sums), ZoningViewCheck (km²),
  PegAnchorCheck and FB13Check (the one sign), ReadPathCheck, KeptCheck (one line: the fund's mark).
- `./batch-check.sh --fast`: compile OK, stale 0 firm, the maps regenerated.

**The trace did not move.** The default LongPlaytest ran traced on main's classes (ca3527fc8) and the
branch's, one JVM each; both end "All checks passed", and the eight CSVs' md5s are equal:

| file | md5, main and the branch |
|---|---|
| t-bank.csv | b17dc762fee390f0a29891d7594ebb5d |
| t-bonds.csv | e7d8202f1966da022dc94abd5466c7fd |
| t-borrow.csv | 85e65a1f353fea983a8471301c1d2bbe |
| t-build.csv | 6f749e8b13e286303b690bdde7cdd00a |
| t-house.csv | 666ae162b6ecb1cbfb5b7eecca2b903e |
| t-labour.csv | c9d7ad5b039023e74215c6aca4edbd3f |
| t-month.csv | e599abf6dfdaba032904fb9a5f5aa453 |
| t-pop.csv | 8b933a09640ba7e95ac99d85e5028ebf |

## 3b. REV-UX8's eight, mended

The review's answer at 0469def4b was mended in full after merging main (UX6, then KT2: 0.9.231). Each has
a case that is red there: 0469def4b's source with the cases, and four doors in KeptBench over its own
code, was compiled apart and the cases run on it (FormatsCheck 19 red, CurrencyCheck's 7 and 8 nine,
MoneyWordsCheck two).

1. **A price keeps its cents** (FormatsCheck 5; red there: "$100.04" and "$100.05" read "$100"). They stop
   at $10,000 (`CENTS_UNTIL`): under it a cent tells two prices apart whatever the price is. ★★ From there a
   price is whole to the dollar, with commas, up to $1,000,000 (`PRICE_WHOLE_UNTIL`), and only then takes a
   unit: the orchestrator's call of 2026-11-30 on REV-UX8's second look, which found two share limits of
   $10,001 and $10,049 both kept as "$10.0k" in the decision log at 5de20a62b. A price is what somebody sets
   or pays for one share, bond, unit or building; totals and axes alone scale under a million. So `amount()`
   (a page's `unitPrice()`) is that for every price it already wrote (a quote, a limit, a wage, a fee, a
   fare, a m²), and these are prices now: a building's price on its card, its button and its receipt where
   one is ordered (`paid()`: several are a total), an auto-built one's, the pieces' and the link's, a plot's
   (the land office's, Build's "Buy the best", the map's, the receipt, what a seller is paid), a km², a trip;
   in the decision log a limit, the wage floor, the fare, a fixed grant, and one building demolished, bought
   out, restarted or paved. Grouped: "$9,999.99", "$948,454". What is clearly a sum and was printed with the
   price's name (a sector's lines, YearBook's, Freight's, Retail's, Oil's, the crews') is `sum()`, so it did
   not grow cents; a decision's totals keep cents under $1,000 as on main. FormatsCheck 5 holds the pair and
   every pair of neighbouring dollars to $1M, CurrencyCheck 8 the two decisions and the two order rows; both
   red on 5de20a62b.
2. **"<0.1", and "rounded"** (FormatsCheck 6; red there: 510 entries of every size read back, $1 beside
   $1B "0.0"). An entry that is not nothing and rounds to nothing is "<0.1" ("<1" in the dollar; "−<0.1");
   ★ under half a cent is dust and "0.0". The entries of a column are each asserted to half their last
   digit. A table with a unit says "in $ millions, rounded" once at its head (a narrow one "$ millions,
   rounded", the fund's "worth rounded"): MoneyWordsCheck 5 walks every page of two cities for a unit's
   head without it (red there on five pages in each). ★ A statement's line that is under its unit's tenth in both months is left off as it
   was (the nil rule); one on show says "<0.1".
3. **The desk's box reads every mark a page writes** (CurrencyCheck 7; red there: "EUR 1M" refused in a
   "€" city): the eight's signs, their codes and the mark each is written with, in any case, 880 typed.
4. **The unit is the largest row's** (FormatsCheck 6, a bank that owes $400M on $2M of assets, now and a
   year ago; red there: THOUSAND). `Unit.ofRows` over every row shown, the "Not accounted for" among them.
   The same way for what else took totals alone: the debt desk, the bond grids, the six months on the
   books, the fund's kinds and portfolio, the central bank's ladder, a sector's statements. Found by it:
   the bank's income took its unit from stocks (its book, its equity), and a sector's schedule and debt
   cards took the cash statement's.
5. **What a city keeps is in its own money** (CurrencyCheck 8, new: a "kr" city and a "€" city in one
   program, each deciding and playing with the other's on the window; red there: "kr per EUR" and "€ per
   €", a wage floor, a plot's receipt, five investors' words in each). An explicit currency in
   `DecisionLog` (amount(), price()), Game's land and peg lines, TaxPolicy, LabourMarket, AutoBuilder and
   Research; and ★ a month runs inside `Currency.using(getCurrency())` (Game.ourMonth()), which holds on
   its own thread and leaves the window's static alone, so the planners' words are the city's too.
6. **Three significant figures** (FormatsCheck 9; red there: 0.0004 "×0.000"): "×0.0004", "×0.0251"; a
   factor from a tenth up is as it was.
7. **Rates, indices and ratios keep main's decimals** (FormatsCheck 7; red there: 1234.5678 and 1234.5679
   alike): `HistoryScreen.fmtUnit` is main's for the three again.
8. **A log axis is in one unit** (FormatsCheck 7, 150 axes; red there: "$1B … $1T" on one): the largest
   tick's, "$0.001T · $0.01T · $0.1T · $1T"; ★ where the smallest would be over the nine characters the
   gutter has, the largest unit under it in which they all fit.

Restated pins: MoneySignCheck (four rows: a price's cents at $400, $1,000, $5,000 and $9,500) and
FormatsCheck's own. Merging UX3 (0.9.233): the alerts' money is sums, their "times" a factor ("1.60×",
where 30,698 of them read "30,698x"), and their chart's money axis is in one unit; AlertsCheck 0 fails.

**The checks after the mends**, on main merged at 0.9.233 to 0.9.235: FormatsCheck, MoneySignCheck,
MoneyWordsCheck, CurrencyCheck, AlertsCheck, FrameCheck, SectorStatementCheck, AutoBuildCheck, StaleCheck:
0 fails; UiSteadyCheck and KeptCheck (to section 102) main's one red each (`-government-revenue`, UX10; the Profit page's
policyRow, HT1-H). At 0.9.231: BankCheck, HistoryCheck, ChartCheck, PegAnchorCheck, DebtMoneysCheck,
CentralBankStatementCheck, BuildCardCheck, ScaleCheck, LandCheck, LandClassCheck, ReadPathCheck,
AgricultureCheck, AuctionCheck, BondCheck, BondPremiumCheck, BuildAdviceCheck, CallCheck,
ConstructionControlCheck, CreditCheck, CurrencyRegimeCheck, DebtExchangeCheck, EducationCheck,
FloatLinkCheck, FoodProcessingCheck, FundLedgerCheck, GoldMiningCheck, LandmassCheck, MortgageCheck,
OilCheck, PolicyPreviewCheck, SaveFileCheck, TradeBandCheck, TradeCostCheck, TreasuryCheck, WellCheck,
WorksFinanceCheck, WorldCheck, ZoningCheck: 0 fails; FundCheck, PriceLevelCheck and SectorFlowCheck main's
lines; GlobeCheck's BUILD_MS (737 ms) and MapCheck's 80 ms screens red by this PC's load alone (the wall
clock with other builders' JVMs on it). **The trace again**: the default LongPlaytest traced on the tree
merged at 0.9.234: "All checks passed" and the eight md5s of section 3.

**After the second look's P1** (the price rule, 42add7f69 on): shown red on 5de20a62b's source with the new
cases and two doors (`Formats.paid` over its own code, `KeptBench.orderWords`): FormatsCheck 4 red ("$10.0k" for
both, 993 neighbouring dollars alike), CurrencyCheck 8's two ("Order: buy 5,000 kr of Retail shares at 10.0k kr"
twice, and the two order rows). MoneyWordsCheck 5 lets a figure from $10,000 to $1M show every dollar only where it
is the price of one (a building's or its sticker, a plot's, a km²'s, a road's paving, a good's unit), 15 of them at
least; it found two wholes that were totals ("its whole cost", a building with its ground and lorries), put back.
Restated: MoneySignCheck's four price rows, ChartCheck (the floor, one demolition), LandCheck (the receipt),
LandClassCheck (an offer with its foothill prepared). 0 fails: FormatsCheck, MoneySignCheck, MoneyWordsCheck,
ChartCheck, LandCheck, LandClassCheck, BuildCardCheck, ZoningCheck; on 0.9.236 with FAR1 merged: FormatsCheck,
MoneyWordsCheck, ParkingCheck, TimingCheck, FundLedgerCheck, and FundCheck's one line of main's. ★ Left as totals:
a plan's whole cost, an ask's "raised" and "to raise", several buildings' or plots' bill, a shortfall.

**The dry run at 33d1b5bfc** (main 0.9.236, FAR1 and KT4; 2026-11-30) stopped on KeptCheck alone, two seams,
both a harness's own: FAR1's "its realized figure is its lots' sum" wrote what it expects with the qualified
sign ("D$"), where a page writes the city's "$"; and KeptBench's blankLabelsProbe looked `scheduleRow` up by
its old signature (its unit is a `Formats.Unit` since UX8), so section 103 threw. ★ The second was in this
batch's earlier KeptCheck runs too and was missed: they were read by their FAIL lines, and an exception at the
end has none. Every other method looked up by name in the harnesses was read against the tree: none other
moved. Mended, and KeptCheck run whole on the laptop: 1 FAILED, main's (the Profit page's policyRow, HT1-H),
to its last section.

## 4. The pictures

`ui.PagePictures` before (main ca3527fc8) and after, at 1920 by 1080: a young town (a copy of slot 1 at
month 115, 132 pictures) and the big city (the playtest's at month 2,406, 134 pictures). The map's ground
(122) is main's to the pixel in both. Every other picture holds the top strip, whose figures moved (three
figures in text, "RATE · $" and the one sign), so what moved is told by its body (under the strip):

- **Only the strip moved**: the town's 000, 002, 019-021, 023, 037, 039-043, 045, 046, 084, 085, 087, 088,
  117; the big city's 000, 002 (and its whole), 021, 023, 031, 036, 043, 045, 117.
- **Build (001, 004-018 and their wholes), Construction and the land office (003, 022)**: prices and the
  sign; an investor's word read with its sums ("$173k" for "$172,638.40"), which takes a line fewer on some
  cards: the cards under it are up to 24 px higher (009, 012, 014 in the town, 006 and 012 in the big city,
  whose whole pictures are 13 and 24 px shorter). No whole page is taller.
- **People, Services, Infrastructure (023-044)**: wages, fees and fares as prices, sums at three figures,
  factors at three.
- **Sectors (047-052) and Government (053-056)**: the sums; the statements in one unit, said in the head
  ("$ billions"), the cells right-aligned.
- **Finances (057-071)**: the sums; the bond tables, the desk and the fund in one unit a column; 066's
  strip is a line shorter ("bank loans and bonds together, $2.83M" fits), so the page is 13 px higher.
- **The bank and the central bank (072-083, 086; 074's and 087's in the big city)**: the balance sheet, the
  equity and the books in one unit; the sums; the axes.
- **Trade (089-094)**: the one sign; "US$" beside the city's money where two meet; the minus.
- **Policy (095-121)**: the sums, the factors, the wage floor's "a month", Zoning's km².

Opened at 1920 and at 1,536 by 864 (`-Dpictures.width`): the strip, the sectors' balance sheet and income,
the fund's portfolio, the bank's and the central bank's balance sheets, the book of every piece, the bond
market, Trade's month and currency, Build's farms, the sector's investors. No figure is cut, no header
("WORTH, $ BILLIONS", "in $ thousands") is cut, no column runs into the next; the top strip at 1,536 drops
its short lines into their tooltips, as UX2 built it. The share's chart on a sector's Investors page reads
"$466B" beside a quote of "$3.53M": main's, per founding share, and its (i) says so.

**After REV-UX8's eight** (0.9.234 merged, the young town again at 1,536 by 864, 124 pictures): opened the
bank's balance sheet ("in $ thousands, rounded" in both heads, "▲ <0.1" beside the set-aside), a sector's
balance sheet and cash and debt ("$ thousands, rounded" heads its first column, nothing cut), the fund's
portfolio, the bond market and the central bank's holdings. No head is cut, no row is taller. A probe of
every page's words for a figure with cents from $100 to $10,000 found prices alone (the freight bands, a
tonne's, a car's, a seat-month's, a rent).

## 5. For the manual

(Not this batch's; for the next edition.) Every sum is written to three figures in k, M, B or T, and a
table says its unit once, above the figures. The city's money has one sign, the one chosen at the founding;
"US$" and the other moneys' marks stand where two moneys meet.

## 6. Left

Nothing is left for Jerus. The private dollars in the log file (`GameLog`) and the percent figures' hyphens
(the strip's "-4.3% / yr") are as they were: neither is money on a page.
