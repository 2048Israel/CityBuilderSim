# UX8 - the figures read one way: notes

Batch UX8, built by a headless Opus session from the orchestrator's brief (`docs/queue/UX8.md`), on
`batch/UX8` cut from main at ca3527fc8 (0.9.229, which holds UX2). Every call this batch took without
Jerus is marked ★.

## 1. What it builds

1. **One money formatter.** `Formats` (the model's) has the rule and `ui/Money` (the interface's) reads
   it. A figure in text is whole dollars under $10,000, then three significant figures in k, M, B or T
   (`Formats.figure`): "$948k", "$14.2M", "$2.26T". Nothing goes past T: 1,320 trillion is "$1,320T".
   The private `money()` copies (AutoBuilder, DecisionLog's readers, Inbox, IndustryView, OilView,
   LandMap, NationsMap, RefineryView, LandClassView, CityNeeds) go through it.
2. **A column in one unit.** `Formats.Unit.ofColumn(largest)` is the unit a table's largest figure takes
   (under 100,000 of it, one decimal); the unit is said once, in the card's or table's head
   ("$ millions"), and the cells are bare figures with separators, right-aligned. Built into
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
- **An axis of an index, a rate, a per cent or a ratio keeps its decimals** (its largest tick under 1,000).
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

## 5. For the manual

(Not this batch's; for the next edition.) Every sum is written to three figures in k, M, B or T, and a
table says its unit once, above the figures. The city's money has one sign, the one chosen at the founding;
"US$" and the other moneys' marks stand where two moneys meet.

## 6. Left

Nothing is left for Jerus. The private dollars in the log file (`GameLog`) and the percent figures' hyphens
(the strip's "-4.3% / yr") are as they were: neither is money on a page.
