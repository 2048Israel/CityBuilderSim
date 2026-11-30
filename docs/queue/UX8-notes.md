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

(Filled in as they run; see section 4.)

## 4. Where this stands (2026-11-30, 04:40, before the laptop's restart)

- Built and committed: items 1-5, FormatsCheck sections 4-10, MoneyWordsCheck section 5, CurrencyCheck
  section 7, MoneySignCheck's table.
- Green on the branch, one JVM at a time (target/ux8/wave1.txt): FormatsCheck, MoneySignCheck,
  MoneyWordsCheck, CurrencyCheck, ZoningViewCheck, ChartCheck, ChartFitCheck, BankCheck, FB13Check,
  PegAnchorCheck, PlaytestFixCheck, InboxCheck, IndustryViewCheck, SectorStatementCheck, LandClassCheck,
  LandCheck, PartnersCheck, VaultMoneysCheck, NewGameCheck, ShortSellingCheck, PolicyPreviewCheck,
  TradeBandCheck, ForeignChoiceCheck, RunWorksCheck, MaterialsCheck, StepsCheck, AutoBuildCheck,
  TreasuryCheck, CreditCheck, GoldPriceCheck, HistoryCheck, FrameCheck.
- UiSteadyCheck: its one red is main's (-government-revenue, UX10 in known-reds).
- Restated and to run again: GlobeCheck (the nation card), BuildCardCheck (4 words), ScaleCheck (reads).
- Not run yet (memory was over 85%): OilViewCheck, RefineryViewCheck, KeptCheck, FundCheck, BondCheck,
  MarketCheck, BankRulesCheck.
- The slot's after-pictures are in %TEMP%\cbs-UX8-scratch\pics\ux8-slot, main's in main-slot,
  the differences in diff-slot.txt (diff.ps1 compares two folders, crop.ps1 cuts a band). 122-map-ground
  is main's to the pixel; 19 pages moved in the header only; the rest moved in figures.
- To do: the playtest city's after-pictures (2400 months, pics/ux8-playtest), the slot at 1536 by 864
  (-Dpictures.width=1536 -Dpictures.height=864), the trace's eight md5s on main's classes and the
  branch's, `batch-check.sh --fast`, the maps, the ship file (drafted), "mends at".
