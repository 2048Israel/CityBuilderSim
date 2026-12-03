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
