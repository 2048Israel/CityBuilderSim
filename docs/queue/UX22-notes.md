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
