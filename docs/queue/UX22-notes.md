# UX22 - Finances, the Bank, the central bank and Trade redrawn: notes

Builder: Claude (Opus 5.5), headless, worktree `cl-UX22`, branch `batch/UX22`, cut from origin/main 49d6b1684 (0.9.262).

## Plan (kept current; what must survive a compaction)

Order: the model, the save, then the screens (contract 4).

1. Model, built by me:
   - The fund's What it earns (TreasuryFund.WithdrawalRule; captured at startMonth, step 18, from the closed
     month's dividends + coupons; paid at settleTreasury, step 62; kept back from cashForTheRule() so the rule
     never spends it). FundCheck section; SaveFileCheck.
   - The floor under the vault (VaultFloor, new: the dials and the rule; Game.buyToTheFloor() beside step 57,
     after settleTheEdge, through Game.buyForeignCurrency). DataSave field `vaultFloor`; VaultMoneysCheck section;
     SaveFileCheck.
   - Pure getters: CityBalance, BookDesk.cashCovers, the reform's preview, BankSheetFlow, TradeFlow,
     PartnerTrade.monthCells(). SankeyCheck's two sections.
2. Screens in the brief's four slices: Finances; the Bank, the bond market, Lending's tint; the books'
   Picture | Statement for both banks and the central bank with its dials; Trade with the floor and the Sankey.
3. Benches and guards: FinancesPanelCheck, MoneyPagesCheck, KeptCheck; pictures by ui.PagePictures.
4. The orchestrator, 2026-12-03 17:28: Trade's Partners page clips wide figures (HCT1 found four MoneyPagesCheck
   reds, main's latent fault: fixed 84 px columns in PartnersPage and Pieces, gridCell without a fit) - mine, in the
   Trade slice; once HCT1 ships, merge it and take its four MoneyPagesCheck rows naming UX22 out of
   docs/notes/known-reds.txt. And no text clipped, on the edge or outside its box on any page this batch redraws, at
   1920x1080 and the laptop's size (Jerus, 12-03).
5. Where it stands (2026-12-04 03:50, before the laptop's 05:00 restart): slices 1-13 built and committed, main
   0.9.272 merged. The final UI guards on 47ddcc745 (target/ux22/bc-final3.txt): UiSteadyCheck, FrameCheck,
   MoneyPagesCheck, FinancesPanelCheck and BorrowScreenCheck green; KeptCheck's one red (with its "5 of 6") was the
   callable Term 20 sold at month 2899: its diagnostic read every condition true but the cash, which moved
   1.9928124057533577E10 for proceeds of 1.992812405753358E10, 3e-6 short, where the allowance was two ulps of the
   cash before (6.89e9) and the sum landed at 2.68e10, past two powers of two. Mended: the allowance is two ulps of
   the larger of the two (a rounding allowance, not a loosening). FinancesBench's cut rule (reads "...") and
   SheetTable.groupsHigh came after bc-final3; FinancesPanelCheck ran green on them apart (target/ux22/fpc-cut2.txt).
   The after pictures are retaken on the final classes and reviewed (the Pictures section). Stopped here for the
   restart. 04:25: the six UI guards all OK on f0f9b6cd4 (target/ux22/bc-final4.txt; KeptCheck's callable Term 20 sale
   OK), --fast green, the maps committed; mends-at mailed, the stranger's review next (after the restart): merge
   origin/main before its mends: 0.9.274 (KFS1, MED2) merged 06:18 (c41f2758d). On it: MoneyPagesCheck 14 red (the
   young town's central bank idle) and KeptCheck 64's ladder red on the box, both mended (Calls); KeptCheck all OK on
   the box at 1706adac4 (target/ux22/bc-box274c.txt), MoneyPagesCheck all OK there (bc-box274.txt); UiSteadyCheck,
   FrameCheck, FinancesPanelCheck, BorrowScreenCheck, SankeyCheck, SaveFileCheck, ChartCheck OK here (bc-merge274.txt).
   The two left are UXE1's (c0c688ce8).
6. REV-UX22's HOLD at 940a0cc22 (12:07), mended on cc09a330d: (1) a reform scales the floor's two figures
   (`VaultFloor.redenominate`, beside the fund's), VaultMoneysCheck's line; (2) SaveFileCheck's round trip compares
   PartnerTrade's monthCells, and the Saves section names all three fields; (3) KeptCheck's paper room sells its
   shares through `Game.capitaliseBank()` (Equity.offer) by `capitaliseBankForTest`, not a bare injectCapital;
   (4) MoneyBench's guards: words at least INSET (3 px) inside the page's and the dock's side, other ink EDGE 0
   past it, neighbouring columns' ink COLUMN_GAP (6 px) apart, and FinancesBench's words the same INSET (the Finances
   pages had the same pixel's allowance; FinancesPanelCheck green on it); (5) the floor buys through `Game.payForReserves()`,
   the exchange Buy's money path without its decision line, and notes each month's buy in the game log only;
   (6) no mend, as the review said. Merged 0.9.275 (EDU3) after (f9efbd939). On the merged tree, here (the box held by
   LE1): VaultMoneysCheck, SaveFileCheck, MoneyPagesCheck, FinancesPanelCheck, UiSteadyCheck all OK
   (target/ux22/bc-mends2.txt); KeptCheck before the merge, here, its one red the laptop's DeskCurve (above); on the
   laptop's months the eased floor gives the paper its room, so the share sale is the box's to show. REV-UX22 gave
   SHIP at d345fb3bd (14:03); its P3, FinancesBench's SIDE_PX 1 to 0, done after, FinancesPanelCheck all OK.
7. The dry run at e00866ae3 (box run cbs-gate-UX22-dXzeO4ut, 15:46) red on two NEW, both this batch's:
   - MoneyWordsCheck 2: Trade's money heads wrote "$" in a Krona city ("The vault and the $", "THE $", "The $: the rate,
     ...", "and the $: ..."). Mended: `TradeScreen.pageWords()` and `moneyHead()` write `Money.ours()` (the game's own
     "whatever the " + ours() precedent), VAULT stays the page's key (the strip, the head, Frame's crumbs read the
     words); the (i)'s prose says "the vault and the currency". MoneyWordsCheck all OK here (target/ux22/bc-words.txt);
     MoneyPagesCheck all OK (bc-words2.txt).
   - KeptCheck "before the line choices": the paper room on 0.9.275's months, the city's numbers grown to 1e17: MED2's
     preferred refused and Equity.offer's world declined the bank (its dividend test), the households alone 2.0e15.
     A refusal with the price added means a treasury overdrawn, so `cash + size` fell short: the fixture gives the
     price on top of no less than nothing and puts the cash back after, printing the cash and its room.
   - Merged 0.9.276 (LE1, 015bfefde): LE1's section 60 calls the same helper, so sections 60 and 71, the panel's entry
     and the line choices all take the share route and the cash fix (REV-LE1: whichever lands second moves both).
     KeptCheck and FrameCheck all OK on it here (target/ux22/bc-box276.txt; the box held by UXE1 and HF1), the DeskCurve
     green on these months too. "W held on the map pans it" was red here once before the merge, UX4's noted flake
     (another window holding the focus), green on the box's dry run and here after.
   - Merged 0.9.277 (UXE1, e8a0c7381): DrawnEdgeCheck and MapHooksCheck all OK on the box (target/ux22/bc-277.txt);
     CLAUDE.md's interface count 104 to 105 (this batch's PageDock beside UXE1's EdgeBench; Stale's firm finding).
8. The second dry run at d58dfdad8 (box run cbs-gate-UX22-ApkglL85, 19:00) red on three NEW, two this batch's to mend:
   - KeptCheck, 5 lines: the panel's longest Term 50 and Linked 30 refused at month 5709 (the bank's room 0), where
     the entry's call had read 6.1e18 at the floor a month before, at 5708; the six PAPER sales and their settle came
     between. Mended at 546964f44 by a second read of the room before the two (all OK on the laptop, whose bank stood
     well over the floor there); UX20's city (entry at 6061) showed the second read could not hold, the bank's equity
     falling a month after the sales, so UX20 sells the two at the entry, inside the room it reads for PAPER.length + 2,
     before sellPaper()'s settle, and drops the second read (green on the box, red with the old order put back). The
     merge of 0.9.278 takes UX20's lines over UX22's; roomForThePanelsPaper is main's byte for byte.
   - MoneyPagesCheck 2, 8 lines: LE1's new sheet line "Term wholesale borrowing abroad" (BFW1) cut short beside its
     band in the sheet's Sankey ("Term wholesale borrowing ..."), on every city that borrowed abroad, the panel and
     wide. The tag's box is SankeyPane's 28 px (labelTall()), one line of name over its figure; the name is 138 px at
     the caption's size and its tag 128 px (a print of the label's parents, on the laptop). Mended where UX22 already
     shortens such names: `BankScreen.SHEET_SHORT` gives it "Wholesale abroad", the full name in the band's tip.
     The red reproduced on the laptop at d58dfdad8 (the same 8 lines), section 2 all OK after (target/ux22/mp2-after.log).
   - MapHooksCheck: JDK 21's spurious GCLocker OOM; the same tree alone on the box all 213 OK (bc-277.txt). The
     orchestrator: no known-reds row, the next dry run takes it, mailed if it recurs.
   - Merged 0.9.278 (UX20, 06e42387e). KeptCheck: UX20's panel entry (above). FinancesScreen.hubPage: UX22's sheet kept,
     and UX20's F3 carried onto it: the rollover's plan prices the debt market (Game.rolloverPlan()), so the card that
     draws it, the standing orders' (docked or laid wide), is made first and laid out last. Icons: both sides' icons,
     RIGHT (both had chevron-right) once. PanelPieces: UX22's dock cards and UX20's groups, both. FrameCheck's item 5
     both paths. CLAUDE.md's interface count 105 to 106 (UX20's EconomyPage). KeptCheck, MoneyPagesCheck, DrawnEdgeCheck
     and PanelPagesCheck after it on the box (target/ux22/bc-278.txt): all OK but one KeptCheck line, UX20's H-K2
     "Government in the panel, Spending: ...the scroll is where it was put" (month 5898: 194.0 px to 197.0 px). UX20's
     page meets month 5898 on this tree's path; UX22 changes nothing it draws (GovernmentScreen, SankeyPane, Kept
     untouched; PanelPieces and Pieces additions only; PageDock shows only for the screen that docked it), and
     Government is not this batch's. The orchestrator gave it GSS1 (the ship file's ## queued and ## known-reds rows).
     The finding, for GSS1: KeptCheck's H-K2 opens Government in the panel right after the Finances panel section,
     so on this tree at months about 5895 to 5898 (the panel entered at 5708). The Spending page, scrolled to the
     middle (194.0 px), stands at 197.0 px after the month to 5898, 3 of its 4 months held; the same page with every
     fold open held all 4, and Overview and Revenue held theirs. Something above the place grows 3 px at that month
     and the scroll is not held against it. Main's city misses it because it plays a month for each page UX22 merged
     away (the sections that walk the Bank's and Trade's pages), so it enters the panel some 350 months later (6061 on
     UX20's tree) and H-K2's four months never meet 5898's figures.
9. The third dry run at 804c24572 (main d302dd174, box run /home/jerus/cbs/runs/cbs-gate-UX22-u8H04Qth, 00:21 to
   01:13): gate exit 0, known red only. KeptCheck's one red is GSS1's line (month 5898, 194.0 to 197.0 px, as on the
   box before it); the panel's Term and Linked, MoneyPagesCheck and MapHooksCheck all OK. The gate-run line is the
   ship file's first.

## Calls (★ a design choice)

- ★ **What it earns, timed.** The fund pays, at step 62 (settleTreasury), the dividends and coupons it took the month
  before: `startMonth` (step 18) captures them as `earnedDue` before zeroing the month's figures, so the transfer is a
  month behind its income, as Norway's rule is a year behind its worth. `cashForTheRule()` keeps the month's own income
  back, so a sale the rule makes never spends what is owed. The default rule's path is the old code verbatim, each
  branch behind `paysWhatItEarns()`.
- ★ **The floor's step** is `Game.buyToTheFloor()`, straight after `settleTheEdge()` (step 57), through
  `buyForeignCurrency`, the exchange's own path: the peg's or the band's dollars are paid first, and the order buys
  with what is left. Off by default (new city and old save), so the step returns at once.
- ★ **One dock beside the panel** (`ui/PageDock`, new; Frame holds it beside UX15's borrow dock, the same place):
  a page in the panel calls `ui.frame.dock.show(page, cards)`, each card a Kept scope of its page; `hide()` when it
  has none; Frame shows it only while the screen that docked it is on show in the panel, never with Borrow's. Wide, a
  page draws its cards in its own column. `PanelPieces.dockCard` is the card's shape (set.css's `.dock`). Shared
  pieces added beside: `PageDock`, `PanelPieces.dockCard`, `Frame.dock`, one child on the stage in UserInterface.
- ★ **Icons.ofGood** gives the mockups' eighteen goods their own icon and every other good its chain's (STONE for the
  quarries', INGOT for the metals, LOGS for the wood, HEAP for coal, DROP for the oils, CABLE, FLASK, GOLD_BARS);
  FOOD now only for the foods with no icon of their own and the meals.
- ★ **The hub keeps its five figures** at the head (the brief: every figure of 061 and 171 stays, and YOUR RATE has
  no other home on the hub); mockups 9 and 10 draw none. The band's headline is the mockup's "the coupon takes X% of
  the month's take", its colour and tag the Debt service page's twelve-month level. Buy back's door shows the cash it
  pays from (the brief), not the close's loss (mockup 10). The fund block's "73% of it one company" has no getter and
  is not drawn. "4 pieces · coupon a month" and "rated AAA" (061's old tiles): the pieces are the owes blocks, the
  coupon on the band, the rating under YOUR RATE.
- ★ **The position** (slice 2): one page, "Overview"; its head the cash, what is owed at face (carried in its note),
  the net and the debt against output; cards Debt service, Who holds it, Your rate; "Debt service", "Home & abroad"
  and "Your rate" still open it, scrolled to their card. The ten-year rate taken apart is docked in the panel. The
  balance, the economy's shares, the owed chart, the curve, the real rates and the measures are drawn wide only, with
  "Open wide" in the panel (the mockup's panel draws none of them). `creditBandCard` went (the built-up card repeats
  its band). The market's path (`expectCard()`) is off the position, for the dials (slice 4).
- **Assertions moved** (FinancesPanelCheck): the walk's `>= 14` pages is `>= FinancesBench.pagesWalked()` (three tabs
  are cards); the old tabs' head figures (raw, by id) are the cards' figures as written (`row`, `under`, the card's
  words), since a card's figure is words; "the first figure is the next twelve months" is the debt service card's
  title and share; the position's `carried` head is `owed` at face with the carried under it; the `yourRate` and
  `policyRate` heads leave the position (the rate is on Your rate's card; the dial goes to the dials).
- ★ **The book** (slice 3): every line a card (its kind's icon, its life bar with today marked, what closing it at
  fair would book); a card pressed opens the line's ticket, one docked card (`BOOK_DOCK`, wide in the page's column):
  the figures, fair against the holders' asks, the face boxes and chips, the cash bar, and the new chip "what the cash
  pays · N%" off `Game.bookCashCovers`. The rest of 206 and 207 (price path, six months, holders, sales, offers,
  comparisons, journal, the call) in folds under it. "A line" and "Close it now" (`LINE_PAGE`, `CLOSE_PAGE`) land on
  the book, the second with the ticket on closing. No sort switch (Due | Face | Closing); the head's fourth figure
  ("to close with $X") would be a FinanceFigures change and is not drawn. Wide keeps the table under the cards,
  "EVERY LINE, IN COLUMNS". BottomConsole's buyback form draws through the private `closePage`, unchanged.
- **Assertions moved** (slice 3): FinancesPanelCheck 4's "a line's page" figures read the ticket (`fig:face`,
  `fig:worth`, `fig:carried`, `fig:yield`); 11's two "THE NEAREST TO FALL DUE" say "EVERY LINE"; FrameCheck 5 and
  its last scroll-level row restated (Borrow's "Abroad" is two crumbs in `Frame.path()`), again in slice 4.
- ★ **The fund** (slice 4): one page, `PAGES` = {"Portfolio"}; Holdings, By hand, Search, Activity and Rules & cash
  land on it scrolled to their part (`FundScreen.asked()`, once: a month's redraw never moves it). A neutral verdict;
  ten years with one rescue mark per resolution; the holdings as a squarified treemap (`FundScreen.Treemap`, a block a
  holding kept by its key) with its Search box and chips; the month as `Pieces.waterfall`; the rules docked (in the
  panel always open, wide in the column) with the switch A share of its worth | What it earns
  (`game.setFundWithdrawalRule`), the steps dial only under the first, "Owed to the treasury next month"
  (`fundTransferDue()`) under both and the month's dividends and coupons (`earnedOwed()`) under the second. The
  panel's parts, largest and latest cards retired: the record is wide only, the panel draws the waterfall. Not drawn:
  the month's net change in the fund's cash (no getter: the waterfall's foot is asserted as the sum of its steps
  against the getters) and the mockup's "To buy" chip (no model filter; "Held" kept). Wide has two boxes, the
  treemap's Search and the table's "Find a holding".
- **Assertions moved** (slice 4, FinancesPanelCheck 16 new): the holdings and record tables picked by column
  (`tableWith`); the holdings box typed by its prompt (`typeInHoldings`); "Pay in/Draw out in the first screenful"
  reads the dock (`downRules`); the Search chips checked on the one page; Activity's chips wide only, the panel checks
  the waterfall; FrameCheck 5 on "Finances › The city's fund › <a security>" (three crumbs), its scroll-level row the
  same. The rescue marks are checked against `getResolutions().size()` (the fixture has none).

- ★ **The Bank's switch** (slice 5): three places at the top of every Bank page (the commercial bank `Icons.BANK`,
  the central bank, the bond market `Icons.CANDLES`), a field of BankScreen; the choice page (184) and `openChoice()`
  gone: the rail's bank icon and the crumbs' "Bank" open the commercial bank's Overview (`UserInterface`'s rail reset
  and `Frame.path()`'s crumb, one line each). Bank › The bond market is drawn by FinancesScreen's bond code called
  from BankScreen ("THE BOND MARKET": the helpers too entangled to move), its redraws the Bank's, a bond's book docked
  in the panel and in the column wide. Finances › Money went: the central bank's Money page gained "WHAT THE PUBLIC
  HOLDS - M2" (the households', businesses' and abroad deposits and the currency, a bar and a line each) and the M2
  and M0 chart; interest on reserves, issued and retired were in its statement already. `FinanceFigures.moneyPage`
  deleted (nothing called it). The Bank's door scroll lays the scene out first (the switch made the frame taller:
  the target and holdings rules cards landed 4-21 px above the window, wide).
- **Assertions moved** (slice 5, to MoneyPagesCheck 10 `moved()`): Money's m2/m0/assets/equity heads, read on the
  central bank's Money and Overview, as written (their raw-equals-model half went with `FinanceFigures.moneyPage`,
  whose raw was the model's own getter); the bond market's four heads and a bond's book (the coupon a card line,
  `pct2(coupon) + " a year, paid monthly"`); tables add up, headline equals row, the layout setting,
  found-by-number/year/coupon (wide and the panel's picker), Enter in the box (the first found is by due date wide
  and largest in the panel: "#1" matches "#11", so it expects that bond, not the fixture's small one). Restated: MoneyPagesCheck 1
  "an income of nothing is one line" reads under the switch (`MoneyBench.pageWords()`); the bond market's wide lists
  read the table's rows (`FinancesBench.tables()`); WIDE knows `bonds`. FinancesPanelCheck 16's waterfall foot sums
  the steps shown (the page leaves out the sub-dollar ones).
- ★ **The commercial bank** (slice 6): the Overview's verdict is the capital gauge with its banner (one card, still
  captioned "CAPITAL...", which KeptBench's `bankGauge()` reads by); four figures (profit, return on equity, lent
  out, deposits); what to watch (the scorecard's cells the model colours amber or red); six doors; the ladder of
  rates, already bars of its parts, as it was; the trading desk docked (`bank-overview`; wide, a card at the page's
  foot), Profit with a one-card door to it. Lending: four figures in the head; the borrowers as rows worst first
  (a switch Stage | Owes | Rate), each its sector's icon, rate over prime, a leverage bar on `SECTOR_WATCH_LEVERAGE`
  and `INSOLVENCY_TRIGGER`, what it owes and its stage chip; the one pressed docked (`bank-lending`; wide beside the
  rows), its third step "3 · shut out" lit by `isBorrowingBlocked` (the model has no stage 3: `getStage` is 1 or 2,
  so the legend draws none). The landlord, family and carry cards, set aside, pricing and the tables unchanged.
  `stanceRow`, `stancePanel`, `scorecard`, `borrowerRow`, `borrowerCard` removed (the stance's words are the tip of
  "IT LENDS").
- ★ **Lending's map tint** (slice 6): "Its buildings lit" is a switch in the panel only (wide, a page over the map
  lights nothing). Shared, added beside: `MapBuildings.Lit` gains a fourth component `tone` (a three-argument
  constructor keeps every caller; `toned()`), the maker `MapBuildings.inTone(...)`; `MapLit.tint()` colours the
  districts, tiles and outlines in the tone; `MapCards.pageSet()` gains case "bank" and `legendKids` the tone's lines
  (`toneLines()`), the only changes to MapCards' existing methods (UX18 shipped; the panel lights a set only through
  `pageSet`). The legend's kinds keep the owners' colour; the outlines and tint are amber.
- **Assertions retired** (slice 6): MoneyPagesCheck's two `WIDE` rows "# more business(es) owe nothing..." (Lending
  lists every borrower as a row, so the panel's line is gone). MoneyPagesCheck 11 new, MapHooksCheck all OK.
- ★ **The commercial bank's books** (slice 7): one page "Its books" (the strip: Overview, Its books, Lending, Funding,
  History), jump chips to Profit, The sheet and Capital & owners; the old names (the Overview's doors, alerts, the
  fund's) land on their part. Picture: the waterfall, the four cards, the desk's door, the sheet as
  `BankSheetFlow.of` through SankeyPane (a loan band opens Lending), both capital ratios on the model's lines, payout
  and how equity moved; in the panel the year ago (its four lines: SankeyPane needs about 460 px to keep its labels
  apart, the dock is 392, so the year ago's Sankey is wide only), the owners and the record docked (`BOOKS_DOCK`);
  the share-price chart and the order book's door on the panel's capital part (too wide for the dock). Eight long
  sheet labels have short names (`SHEET_SHORT`), the full name in the band's tip (SankeyPane's 28 px label box cuts a
  third line; room for labels in SankeyPane is UX24's piece). ★ Statement: no comparison chip - the model gives the
  income statement last month and the sheet a year ago, so each draws its own column always (a chip that hid one
  would take a figure off the page); the change wide (the panel too tight, as the toolbar's rule); "lines at nothing
  N" a fold a statement, closed by default, dimmed when open; the ratios beside; wide keeps the verbatim details
  folds. Shared, added beside in `StatementView`: `viewSwitch`, `stripWithSwitch` taking the first word, `PICTURE`,
  `AT_NOTHING`, `ROW_ID`, `nilCount`, a `table(..., showNil)` overload. "Every row" shown red by hand (the view
  skipping `b.SAVERS`: 12 assertions red, put back). Not caused in the guard: the year ago unknown (the city has a
  year on file).
- **Assertions moved** (slice 7): nine pointers from Profit, Balance sheet and Capital & owners to `bank/Its books`
  and the failure door's (MoneyPagesCheck 4 the alert's capital, 5 `PROFIT`'s tone, 6 WHOLE with Its books and its
  statement, 7 the one statement page in the kept list); the Overview's doors use the six old names and expect
  `pageOf(name)`; "Profit docks nothing" is "docks no desk"; the sheet's note wide opens its fold in the Statement;
  WIDE lost Profit's and Balance sheet's rows and gained `bank/Its books/statement` and `bank/Its books` "the order
  book". Retired: Profit's and Balance sheet's "Open wide" rows (the Statement is the panel's own). KeptCheck,
  KeptTimingCheck and MoneyWordsCheck spots moved to the one page.
- ★ **The central bank** (slice 8): the Overview's verdict is inflation against the target on one scale with the
  policy rate (`Danger.inflation`), with the trust gauge and every figure Inflation & trust had; Inflation & trust is
  no page, its doors (`openInflation()`) land on the card. Four figures; the sheet and the month in three lines, its
  equity in `Danger.equity`; six cells of what it sets, "Lends the city" the advances against their ceiling
  (`Danger.advances`); Holdings a door only once it holds paper (MoneyPagesCheck 1's "no chip with nothing held"
  stands); Money docked (`central-overview`; wide a card of the column), the Money page kept. The dials: jump chips, a
  verdict on the gap between the dial and its rule, the dials; the market's path (`expectCard()`, moved out of
  FinancesScreen, its static helpers left there) docked (`central-dials`; wide a column card), four bars and the old
  lines; the currency's five ways staged and applied as Policy's; the reform a row with its confirm
  (`reformCurrency`, staged under Policy's "reform" key) and a preview through `Game.afterReform` of the shelf price,
  rent, the minimum wage, the cash and the US$ rate (GDP has no getter there: not shown). The tied rate's door lands
  on the dials' currency row; the currency card's own door stays on Policy, "Its peg, band or par, on Policy", since
  the peg's, band's and par's cards are Policy's (UX19D moves them). Shared, added beside: `CentralDials.scaled()` and
  `Mark`, a key-named variant of `Pieces.scaleRows` (its rule names overlapped for rates a point apart, caught by
  "nothing past its side, cut short or over other words"): the marks are named in a key under the scale. MoneyPagesCheck
  13 new (re-founds the city at its start and end: the reform changes it); no assertion moved or retired.
- ★ **The central bank's books** (slice 9): `PAGES` is Overview, The dials, Its books, Holdings, History; Income,
  Balance sheet and Money are three parts of Its books under jump chips ("Profit", "The sheet", "Money" over the
  Picture; "Profit or loss", "Financial position", "Money" over the Statement), and their old names, opened by a door
  or by name, land on their part (`openBooks(part)`; `BankScreen.openCentral` sends an old name there). The switch
  shares the sector screens' `statementView` field (wide in the strip, in the panel the tabs under the chips).
  Picture: each page's ratios and Money's cards (its parts, M2 against M0, what the public holds, the chart, the vault,
  gold, since founding). Statement: the three tables as slice 7 draws them, each against its model's comparison, the
  ratios beside each (not docked, as slice 7), a statement of nothing one line as before. "Every row" shown red by hand
  (the view skipping the three tables' totals: `missing [cb.profit, cb.kept]`, `missing [cbs.assets,
  cbs.liabilities, cbs.claims]`; put back). KNC1's assertion moved with Money to `the central bank's Its books`, as
  hard. KeptCheck's and KeptTimingCheck's Money spots open Its books in whatever view the switch holds
  (`KeptBench.central()` cannot pin one; MoneyPagesCheck 7's kept pages hold Its books in both).
- **Assertions moved** (slice 9): MoneyPagesCheck 1's "income of nothing is one line" looks for the income's own title
  on Its books' Statement (the page also holds the sheet's title); the old-name doors (Balance sheet, Income, Money)
  land on Its books; the Balance sheet opens open Its books; the hub's Money door checks Its books with its Money part
  in view; "the Money page itself stays" says Money is a part of Its books; section 7 gained Its books' Picture and
  Statement (the kept pages' count matches `pages()`).
- ★ **Trade** (slice 10): `PAGES` is Overview, What we trade, Partners, The vault and the $; `pageOf` and `partOf` send
  The month, The currency and The reserves to the page and card that hold the figure now (the alerts' "Buy reserves",
  money that can leave and the dollar debt land on the exchange's, leave's and debt's cards on the vault page;
  AlertsScreen, BankScreen, PolicyScreen, SummaryScreen and FinancesScreen keep their calls). The overview: the three
  gauges the verdict (red when two are, today's readings and colours), four figures (sold, bought, the month, the $),
  the month as steps with the capital in a line (the river's toggle kept), what each holds of the other, the goods as
  bars, four doors (the month's to its statement wide), the partners docked (`trade-overview`; wide a column card; a
  partner's flag is `Icons.FLAG`: the model has no nations' flags). The vault and the $: the verdict, four figures,
  the cover on the 3- and 6-month lines with the exchange's steps, Buy reserves and the floor's chip; the rate on both
  scales with the 25% and 50% lines (only parity's bands coloured, as B19), "how it is set: The dials" to
  `CentralDials.CURRENCY`; the ten years through `TimeChart.kept`; whose it is and what the vault is in; under them
  everything the two pages had. The floor docked (`trade-vault`; wide a column card): off, 3 or 6 months, 0.5%, 1% or
  2%, staged and kept by "Keep the floor" through `game.setVaultFloor`, with `vaultFloorWouldBuy()`, the order as it
  stands, bought this month and since the city began. The crumb still says "Trade" (Frame's).
- ★ **Partners fits its figures** (slice 10, the orchestrator's 12-03 piece; slice 11 the panel): shared, added
  beside `grid` and `gridCell` (unchanged): `Pieces.fittedGrid` and `Pieces.fitCell`, columns as wide as their widest
  figure and a name column never narrower than its longest word; `PartnersPage`'s fixed `strip`/`stripRows` gone. HCT1's
  four MoneyPagesCheck rows naming UX22 green and out of known-reds. The panel's figures are 42 px at the city's short
  money, so MoneyPagesCheck 16 forces a 21-character figure into the first row at 1920x1080 and 1536x864 and asserts no
  column runs over its neighbour (red with the old 76 px columns put back).
- ★ **What we trade** (slice 11): the goods by partner as a Sankey (`TradeFlow.byPartner`), the chip Month | This year
  (`byPartnerMonth`; a key `GOODS_MONTH` in `openLines`, kept through a redraw: NewGameCheck lists screens' fields),
  Month with its line that the partners' sums and the balance of payments' do not foot yet and the goods to the edge
  below as before; a nation's node opens Partners; the month's river beside (wide, `riverBeside(r, w)` new: `river()`
  draws only at the panel's or Wide's width) and under (the panel). Nations' names cut to their label box with the full
  name in the tip; the closing bands "Sold past bought" and "Bought past sold"; the panel's column heads one word.
  Left out: the mockup's "Over the years ›" chip; by good | by business stays in the hero card.
- **Assertions moved and retired** (slices 10-11): MoneyPagesCheck 8's five figures are the overview's four (THE
  CURRENCY is THE $), the vault page's four in 15; the page chips' assertions wide only, the panel's doors in 15; the
  partner presses on the overview use the dock in the panel; `RESERVES`, `THE_RATE` and `MONTH` name the new pages;
  KeptCheck's Trade pages by name, "six pages" four, the river on the overview. Retired: KeptCheck's count-up views on
  What we trade and The month (the strip's SOLD and BOUGHT count on the overview only now; The month is no page).
  MoneyPagesCheck 2 also runs `trade/What we trade/month`.
- **Kept's reds on the new pages** (slice 4k and mine; KeptCheck on the laptop, main's own run there the control,
  all OK): the hub's blocks had a bar's region and a row's spring in one scope, so a block that changed form between
  months handed the spring the bar's style (each form its own scope now); `Game.cityBalance()` read the fund before
  `bookDesk()` struck the market, so the first reading of a month said the fund at last month's strike (it strikes
  first now: a pure getter of this batch, the trace untouched); the fund page and the ticket set a label's style
  twice a draw and a tile's size as one write (`FundScreen.strongWords`, width and height apart); the Bank's head,
  strip and figures scopes are keyed by the place, so a row the central bank made is never handed to the commercial
  bank's builder (KeptCheck 57 "...and back in the panel"). Spots pointed where the nodes are now, assertions
  unchanged: the book's price path and offers ladder open through their folds (`KeptCheck.openedTicket`), the
  rollover's yield box on the hub's standing card with "the highest yield" open (`KeptBench.financesRolloverCap`),
  UiSteadyCheck's buyback reads the docked ticket (`dock.box`) when the dock shows. Restated: KeptCheck's "paid-in fold
  opened" choice takes a same-month baseline (closing the fold), since the one-page fund's month content moved and
  the strict "adds to the page" compared across a month. FinancesBench's card tops and page heights lay the scene out
  before reading (the rate card read 648 against the window's 648 once, unsettled).
- **The last reds of the named guards** (slice 12k and mine, on 0.9.271): KeptCheck 74, `row()` stretches each card
  to the tallest and a kept card that stood in a row kept that stretch when the river set it alone (`TradeScreen.alone`
  sheds it); 92, the watch line's dot sized through `Pieces.prefSize` (written only when it changes); NewGameCheck 19,
  the floor's staged order (`floorOpen`, `floorMonths`, `floorShare`) and the sheet's Sankey camera put back for the
  next city, and `BankScreen.booksPart`, `lendingBy`, `CentralBankScreen.booksPart` and `CentralDials.lit` named the
  window's (the player's own view). Restated, every assertion as hard: StepsCheck's fund steps are read wide
  (`bench.narrow(false)`), since in the panel the rules card with PAY IN, DRAW OUT's steps is docked and a bench with
  no frame draws no dock; KeptCheck 79's two equal-words spots read the Overview (The month is no page), whose bars
  grow on a month's first draw: the figures start no count, the bars grow, and once grown the page is the one built
  new (the old spot's "still, and built new" in two halves); KeptCheck 106 derives its viewport each close from that
  close's page (the card's height and gap, halved, under the page), since Its books' waterfall has a step a line not
  nil and an adequate close's page is 161 px shorter than an under one's; the card, the page and the scroller held are
  asserted as before.
- **★ The panel's paper, caused where the floor leaves no room** (KeptCheck `roomForThePanelsPaper`, HT1-H2's
  fixture): the central bank's three books pages are one, Inflation & trust a card and Trade's six pages four, so the
  sections that walk the Bank's and Trade's pages play a month a page fewer (55 to 58: 112 months; Trade's: 104; the
  Bank in the panel: 140) and the panel is entered at month 5711 on the laptop where main's is 6129 (this branch before
  slice 5: 6127). There the bank stands on 1.3% of its weighted book: 0 of room at the 4% floor, the papers refused
  (1 of 6), and the native Term and Linked lines after them red. Main's laptop control is red on two of the family at
  its own months (6287: 2.7%). Mend: where easing to the floor leaves the room short, the bank sells new shares abroad
  for what it lacks (`Bank.injectCapital(0, x)`, the world's money, read by the balance of payments), as a bank under
  its floor is made to raise capital; where the floor leaves room (main's months) nothing is sold. The check is as
  hard (the room covers the sales). Main 0.9.274 (MED2) mended the same fixture its own way: under even the floor the
  city buys the preferred the bank asks for (`Game.acceptPreferredOffer()`). The merge keeps both, MED2's first (the
  game's own path, the Bank tab's button), and the shares abroad only for what the preferred leaves short or where
  none is on offer; MED2's check label and its preferred suffix unchanged.
- **The ladder's watch carries its hand** (KeptCheck 64, after the merge of 0.9.274): a line's page opens its ticket
  since UX22 (`openedTicket(lineOf(piece))`), so the census sees the BuybackLadder there too, and its watch opens
  Close it now's ticket (`closeOf(live)`) without Close it now's month hand, the most to pay typed in the odd months,
  which is there because the ladder's offers can stand still for months. On the gate box's months they did, all six,
  while the curve moved in all six: drawn in none, the page equal to one built new each month, and "a month whose
  figures moved draws it again" read 0 of 6. The ladder's watch now carries `LADDER_MONTHS` on whichever spot sees it:
  on the box 3 of 6 months drew it, on the laptop 5 of 6.
- **The DeskCurve on The book, still on the laptop** (KeptCheck 64, the merged tree on the laptop only): the desk's
  figures (the curve at 12 and 120 months, the book's worth) stood to the bit for the six months watched, so the
  fixture line "moved in 0 of the 6 months" was red; on the gate box's months they moved and it is green. The curve
  is the dial's expected path and the shape, so a city that holds its dial holds it: most likely the laptop's months,
  not the page. The watch now prints the figures where none moved: m2439 to m2444 read 16.66% and 11.27% and a book
  worth 9.95 million, each the same to the bit (target/checks/KeptCheck.log of bc-box274b). Not mended: a hand
  that moves the curve would move the played city for every section after 64.

- **★ The dock scrolls, and the sweeps read it** (slice 13, found by the pictures): at 1536x864 the fund's rules card
  docked in the panel (069) was taller than the room above the bottom console, which stands over the dock's column
  at both sizes: the VBox squeezed THE WITHDRAWAL's note to one line cut short and PAY IN, DRAW OUT's buttons fell
  under the console. FinancesBench's and MoneyBench's sweeps walked the panel, never the dock, so no check saw it.
  PageDock holds its cards in a transparent scroller as tall as they are or as the room between the alert row and the
  console's top (its fold and absence read), the scroll held at its pixel through a redraw and at the top for another
  page; both sweeps read the docked cards (words scrolled out of the dock's own viewport are no fault). The sweep then
  found three docked cards cut, mended: the book ticket's "no limit" chip (squeezed to "no li...": a flow, as the
  face's row is), the Bank's rescue record (wider than the dock: two lines narrow), a bond's book (474 px in a 392 px
  dock: `PanelPieces.dockCardWrapping`, depth rows at the dock's width, `FinancesScreen.DEPTH_DOCKED`). The panel's
  own rule for a cut word reads "…" only, JavaFX's ellipsis string is "...": the dock's rule reads the label's
  `getEllipsisString()`; the panel's rule is left as it is (not this batch's).
- **★ FinancesBench reads a cut word as JavaFX writes it** (mine): its sweep took a word as cut only where it ended
  in "…", and the game sets no ellipsis string, so every label JavaFX cut ended "..." and passed: FinancesPanelCheck's
  "fits" never saw a cut word. It reads the label's own ellipsis now (`FinancesBench.cut`). Red at once on section 10's
  table of a group not written for ("A GROUP NOT WRITTE..." over its one 130 px column); mended in SheetTable (drawn
  by Finances' screens alone): a group's name wider than its columns wraps, and the row of groups' headings is as tall
  as the tallest wrapped name (`SheetTable.groupsHigh`, measured before the first column's head and the groups' are
  drawn, so the two stay one height). With both, FinancesPanelCheck is all OK.
## The trace at the defaults

- **Byte-identical.** `LongPlaytest` (2,405 months) with `-Dplaytest.trace` on main's base (49d6b1684) and on the
  branch's model (da4121575, the model commits dc0f03dda and 552e88020 in it), built apart in scratch and run on the
  laptop one after the other (2026-12-03): all eight trace CSVs (month, borrow, house, pop, bank, bonds, build,
  labour) the same byte for byte (`cmp`; bank's md5 97118f4c...), the reports the same but for the clock. The
  fund's rule stands at A share of its worth and the floor off at the defaults, so neither runs. So no ensemble: the
  pick is the check.
- **Since the proof** the batch's commits touched the model only in `Game.cityBalance()` (struck before it reads the
  fund; a getter of this batch, read by Finances' hub and FinancesPanelCheck alone) and `MapBuildings` (the map's tint;
  nothing in the model reads it): the trace stands. The merges of main since (0.9.272, 0.9.274 with MED2's health)
  conflicted in KeptCheck and the generated docs alone, and brought no change of this batch's to the model: the two
  model changes still do not run at the defaults.

## The guards, red by mutation

Each new guard was run against a mutation of what it guards, in a scratch worktree at 0d611116f (all mutations at
once, one run a harness), then put back:

- FundCheck, What it earns: `TreasuryFund.dueOn` paying half the income: "between months what it owes is the
  month's income" red.
- VaultMoneysCheck 13: `VaultFloor.buy` buying the whole gap past the share: "...and never past the share of the
  cash" and four more red.
- SaveFileCheck: `VaultFloor.restore` not reading `boughtLife`, the fund not restoring its rule: "the fund's rule
  crosses a save" and "...and the floor's order and what it bought" red.
- SankeyCheck 6 and 7: a held-asset band at 0.9 of its row in `BankSheetFlow`, a bought good's ribbon at 0.9 in
  `TradeFlow`: "every band is its row's figure, by the row's id..." and "every ribbon is a cell of PartnerTrade's..."
  red, with the foots.
- FinancesPanelCheck 13: the owes total drawn at 1.01: "owing past all it owns...: the owes-total block says..." red,
  panel and wide. 14: the door's landing anchored on the wrong card: "...and lands on the #rate card" red; but a
  mapping of "Home & abroad" to the rate card stayed green, since the check asked the screen's own `positionCard`
  which card it meant - restated: the check pins each old name's card ("the screen sends "Home & abroad" to the
  #holders card"), shown red by the same mutation. 15: the ticket's share a point off: "the ticket's "what the cash
  pays" says Game.bookCashCovers()..." red. 16: the rule switch setting A share of its worth for both names:
  "pressing What it earns sets the model's rule" and seven more red.
- MoneyPagesCheck 10: the bond market's cell opening the commercial bank: "pressing the bond market shows it" red.
  11: the borrowers best first: "...the worst first: stage 2, then shut out, then the most leveraged" red. 12 and 14:
  the statements' every row, red by hand in their slices. 13: the reform's preview the figure itself: "...read
  Game.afterReform() of the model's own at 10 to 1" red at every factor. 15: the floor's dock at twice the getter:
  "the card's "this month it would buy" is the getter's..." red. 16: This year drawing the month: "the goods by
  partner is TradeFlow.byPartner of the partners' snapshot..." red (15 nodes against 16). The Partners fit: red with
  the old 76 px columns put back (slice 11).
FinancesPanelCheck 16's dock at 1536x864 (slice 13): with the scroller as tall as its cards, four red (the window
ends at 852 against the console's top at 754; Pay in at 753-793 and Draw out at 799-839 under the console).
FinancesBench's full cut rule (mine): red on SheetTable's cut group name ("A GROUP NOT WRITTE...", section 10) before
`groupsHigh`, green after; the old rule was green on the same cut.
MoneyPagesCheck 14's central bank's month (after the merge of 0.9.274): its young town's central bank earned and
made nothing in its last two months, so the Statement drew each statement as its line of words and 30 of 14's lines
were red (target/checks/MoneyPagesCheck.log of bc-merge274); the fixture now causes the month (the treasury emptied,
advanced and repaid, CentralBankStatementCheck's), asserted as a fixture line, and 14 is green (target/ux22/mpc14.txt).
REV-UX22's mends, each against a mutation compiled to scratch (C:/Users/Jerus/AppData/Local/Temp/ux22-mut, its
classes ahead of the tree's; logs target/ux22/mut-*.txt), on the mended tree:

- VaultMoneysCheck, the reform (REV-UX22 1): `Game.reformCurrency()` without `vaultFloor.redenominate(scale)`: "a
  reform puts what the order bought this month in the new money" and "...and what it bought since the city began"
  red (14.5 against 1.45).
- VaultMoneysCheck, the decision log (REV-UX22 5): `buyToTheFloor` buying through `buyForeignCurrency`: "...and wrote
  nothing in the player's decision log" red (1 entries, then 2).
- SaveFileCheck, the month's cells (REV-UX22 2): `PartnerTrade.restore` skipping `monthCells`: "...its month's cells
  and its year to date" red, beside the byte-for-byte lines that were red on it before.
- MoneyPagesCheck 2, the words' inset (REV-UX22 4): `PanelPieces.BODY` with no left room: every page red, "words 2 px
  in from the page's side (at least 3)", which the old guard (a pixel past the side) passed.
- MoneyPagesCheck 16, the columns' gap (REV-UX22 4): the Partners table's hgap 0: both columns checks red at both
  sizes, "column 1 stands 0 px from column 2", which the old guard (half a pixel over) passed.
- FinancesPanelCheck, the words' inset on the Finances pages: the same `PanelPieces.BODY` mutation: 46 of its fits
  lines red, "words at the side: "WHAT YOU CAN DO" from 78 to 178 in a sheet 76 to 636" (SIDE_PX's pixel passed it).

## Pictures (ui.PagePictures, on scratch)

- Before: main 647a9d894 in a spare worktree (C:/Users/Jerus/AppData/Local/Temp/ux22-kept), the young town and the
  big city, 83 pictures each (`before-young`, `before-big`). After: the final classes, 55 each (the merged pages show
  fewer), at 1920x1080 and at 1536x864 (`-Dpictures.width/height`): `after-young`, `after-young-1536`, `after-big`,
  `after-big-1536`, all under C:/Users/Jerus/AppData/Local/Temp/ux22-pics; the scripts are target/ux22/pics.sh and
  pics-after.sh, which read committed % before each JVM and keep its pid.
- Reviewed every after picture at both sizes: every word on the pages this batch redraws whole and inside its box;
  the dock's cards reach above the console at 1536 (slice 13 came out of this review). Two found, neither this
  batch's, reported in the mends-at mail and not mended here: TimeChart's flag labels cut at the chart's right edge
  ("Bough...", "ba" on the fund's WHAT IT IS WORTH, pictures 069 and 164; "Bought $3.22B...", "E", "$" on the Bank's
  History ITS RATES, 170), the shared chart's (UX23-C's lane); and the toast "The bank failed, and the city took it
  over" standing over the bottom console's figures (064-067), the toast's place, not a page's.

## Saves

Three saved fields, all new keys: the fund's withdrawal rule (`TreasuryFund`'s save), the floor under the vault
(`DataSave` `vaultFloor`: the months, the share, bought this month and since the city began), and the month's trade
by good and nation (`PartnerTrade.State.monthCells`, what What we trade's river draws on its Month chip, `TradeFlow.byPartnerMonth()`). The old-saves
rule (`docs/contract.md` 1): an old save (format 68, no key) reads null for each, so today's rule (A share of its
worth), the floor off, and no month's cells until the next month trades, which is what it played under or rebuilds
in a month, so nothing reads wrongly and there is no format bump. SaveFileCheck proves all three across a save (the
month's cells compared since REV-UX22 2, with a fixture line that there are some) and an old save's default.

## Shared pieces (added beside; none changed for a page alone)

- `ui/PageDock.java` (new; since slice 13 its cards in a scroller), `Frame.dock` (placed and forgotten with the frame), `UserInterface`'s stage child
  `frame.dock.scroller`, `PanelPieces.dockCard(...)` and `dockCardWrapping(...)` beside it (a title that wraps): the one
  dock beside the panel every redrawn page uses.
- `ui/Icons`: 17 new icons (Lucide 1.84.0's outlines, but CEILING, ARROW_IN and ARROW_OUT drawn here); `ofGood` each
  good its own.
- `ui/StatementView`: `viewSwitch`, `stripWithSwitch` taking the first word, `PICTURE`, `AT_NOTHING`, `ROW_ID`,
  `nilCount`, `table(..., showNil)` (the sector pages draw as before; SectorStatementCheck unchanged and green).
- `ui/Pieces`: `fittedGrid`, `fitCell` beside `grid` and `gridCell` (unchanged).
- `ui/SheetTable.groupsHigh` (a group name wider than its columns wraps; drawn by Finances alone) and
  `FinancesBench.cut` read by its sweep.
- `MapBuildings.Lit`'s fourth component `tone` (a three-argument constructor keeps every caller), `inTone(...)`;
  `MapLit.tint()`; `MapCards.pageSet()`'s case "bank" and `legendKids`' tone lines.
- `ui/CentralDials.scaled()` and `Mark` (a key-named `Pieces.scaleRows`).
- The model, beside what was: `VaultFloor.redenominate` (called by `Game.reformCurrency()` beside the fund's);
  `Game.payForReserves()` (private, the money half of `buyForeignCurrency()`, which keeps its decision line and log
  note unchanged); `Game.capitaliseBankForTest()` (package-private, the model's own share offer for a fixture).
- `ui/MoneyBench` (MoneyPagesCheck's alone): `EDGE` 1 to 0, and `INSET`, `COLUMN_GAP`, `LANDING` (the door's landing
  kept its old pixel under its own name), `pastSide`, `inkOf` (REV-UX22 4); `ui/FinancesBench.INSET` (MoneyBench's),
  read by its `side` for words, SIDE_PX the rest's, 1 to 0 as MoneyBench's EDGE (REV-UX22's SHIP, its P3;
  FinancesPanelCheck all OK on it, target/ux22/bc-sidepx.txt). PanelBench (Policy's, Government's) is not this batch's and keeps
  its pixel.
- One line each: `Frame.path()`'s Bank crumbs (the bond market's; "Bank" opens the commercial bank), the rail's bank
  icon (`UserInterface`: the commercial bank).

## For the manual (not this batch's to publish)

- Finances opens on the city's balance sheet: what it owns against what it owes, by line or by holder, the debt
  service band on the model's lines, four doors, the standing orders. The position, the book and the fund are one page
  each; old page names land on their part. A line's ticket docks beside the panel and says what the cash pays.
- The city's fund has a withdrawal rule: A share of its worth (as before) or What it earns (the month's dividends and
  coupons, paid the next month, never sold for).
- The Bank has a switch of three places: the commercial bank, the central bank, the bond market (moved from Finances,
  with Money gone to the central bank's Money). The commercial bank: the verdict on its capital, what to watch,
  Lending's borrowers worst first with their leverage, a map tint by credit stage, Its books as Picture | Statement.
- The central bank: inflation against the target as its verdict, Inflation & trust its card, Its books as Picture |
  Statement, and The dials as one home: the rate and its rule, the market's path, the currency's five ways and its
  reform with a preview of what a figure would read.
- Trade: the three gauges a shock is judged on, The vault and the $ as one page, What we trade as a Sankey by partner
  (Month | This year), and a standing order: the floor under the vault, keeping 3 or 6 months of imports, spending at
  most 0.5%, 1% or 2% of the treasury's cash a month.
