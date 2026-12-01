# UX10 - Sectors and Government in the panel: the notes

Brief: `docs/queue/UX10.md` (UX1's audit 3, worst problems 2 and 5; mockups 2 and 4). Built on 0.9.239, merged up to
0.9.240 (MWT1). The interface alone: no model class is edited and no getter added, so nothing that moves the city moves.

## 1. What was built

- **`Frame.NARROW`** gains `showSectorMenu` and `showGovernmentMenu`: both tabs open in the 560 px panel beside the map,
  Wide lays them over it, Esc folds back. A page asks `UserInterface.narrowNow()` (or, inside a business's pages,
  `StatementView.narrow()`), which is the frame's mode as the page is drawn, so a page has one method for its two forms.
- **`ui/SectorPanel`** (new): the list - a row a business, what it kept, its workers, what its plants run at and what cuts
  that most in body type, its investors' word. The losing first, the worst at the top, red; the rest in Build's market
  order; those with nothing standing one line ("13 sectors with nothing built") that opens to a line each. A business: the
  five figures, the five pages as tabs, its investors' banner once, and the balance sheet in two columns.
- **`SectorScreen`**: every card of the five pages at the panel's width. Income, Cash & debt and the statements are this
  month and last month, the change and common-size columns behind Wide; the ratios two abreast, and a ratio there is none of
  this month in one line of words; the equity's walk a bridge on its own scale; the flow stacked, the plant's ring beside its
  cascade, how its tonnes move a row a leg, the refinery's and the industry's pictures a strip with "Open wide", the oil's
  units, grid and products as rows, Freight's divisions stacked. Investors by its tab alone.
- **`ui/GovernmentPanel`** (new) and **`GovernmentScreen`**: the balance first, then its two rings, the walk from EARNED to
  BANKED downward, the year against the economy; Revenue and Spending as rows of two lines; Output's figures over its chart
  and its four parts two by two.
- **`PanelPieces`** is UX9's, byte for byte (`origin/batch/UX9` a7459f274, agreed by mail): its tabs, figures, rows and the
  "open wide" line. UX9's `PanelPagesCheck.TABS` takes `sectors` and `government` when the two meet.
- **`BooksBench`/`BooksPanelCheck`** (new, in `AllChecks`): the two tabs in the real window; `KeptCheck` draws both in the
  panel month after month, reshaped, wide and back, each redraw equal to a page built new; `FrameCheck` 6's page with no
  narrow form is Government with its form taken away.

## 2. Each headline, its getter and the row it equals

Asserted by BooksPanelCheck 1, 2 and 5, from the words drawn.

| headline | getter | equals |
|---|---|---|
| Revenue's and its total; Overview's ring "taken in" and bar | `NationalAccounts.getTotalRevenue()` | the sum of `revenueAmounts()`, each a row with its figure |
| Revenue's share of GDP | revenue x 12 over `Pieces.annualGdp()` | its rows' shares, summed |
| Spending's and its total, the ring "paid out", the bar | `getTotalExpenses()` | the sum of `spendingAmounts()` |
| Spending's share of GDP | spending x 12 over the same | its rows' shares, summed |
| SURPLUS / DEFICIT, on the strip and in the block | `getBalance()` | revenue - spending + the gains, each on a line under the bars |
| kept / short | revenue - spending | the two bars' difference |
| EARNED | `Game.getIncome()` | the balance, less its steps |
| BANKED | `Game.getTreasuryChange()` | the balance and its steps |
| TAX TAKE | the last twelve months' revenue over the year's output | Revenue's line for the year; AGAINST THE ECONOMY's Taken in |
| OWED | `DebtManager.getAllPrincipal()` | Spending's THE DEBT |
| Output's GDP, and the top strip's way to it | `getGdp()` | consumption + investment + government + net exports, its four cards |
| the list's KEPT | `SectorBooks.get(s).netIncome()`, summed | its rows' figures and the folded's |
| a business's total assets | `SectorMonth.totalAssets()` | what it owns, line by line |

## 3. Calls

Each ★ is a design choice of mine, the brief silent on it.

- ★ **A headline's share is the month's at a year's rate**, so the rows under it sum to it, and the last twelve months stand
  on a line that says so. It was the year's share over the month's rows (13.8% over rows of 6.4%). This takes back B7 of
  0.7.47 for the rows' shares; a row's tooltip keeps its twelve months.
- ★ **The balance's verdict** is green only for a surplus in a year that was not a deficit and that NEEDS YOU does not warn
  of. A month's surplus in a deficit year is in the headings' ink, and the year has a figure of its own with its own word.
- ★ **kept / short is the two bars' difference**, where it was the balance, gains and all; each gain has a line. The third,
  on the city's own paper come to it unclaimed (`getCustodyDebtGain()`), was in the balance and on no line.
- ★ **A bridge step in the player's words**: "Exchange gain (loss) that was no cash"; "Its own paper come to it, no cash".
- ★ **The assessed claims are a fold** on Revenue ("gains tax and unclaimed property: owed and held, not revenue"), a row a
  figure, drawn while any is something. The developer's line of eleven figures, and the flicker, went with it.
- ★ **Giving money back**: the three ways are folded while there is nothing to give back.
- ★ **Output's bar** draws net exports below nothing as what lies past GDP's mark; it was one more part that added.
- ★ **The top strip's GDP opens Government's Output**, whose "Over the years" opens the History line it opened.
- ★ **The list's fold** is a business with nothing standing and nobody at work that is not losing; what its cash earned is
  on its line. The wide list is as it was, but what a sector runs at is in body type there too.
- ★ **QUOTE, FAIR VALUE and YIELD once** on Investors: ITS OWNERS has them, FOR ITS SHAREHOLDERS had them again.
- ★ **The Fit button** is in the gate's cell, wide and narrow; a fact's long figure stands under its label; a payer's long
  note under its name.
- ★ **Behind Wide in the panel**: the statements' change and share columns, the refinery's and the industry's pictures, the
  oil products' world price, its multiple of crude and where it went, the list's groups and postings (Show more has them).
- **"The share chart's $946k beside a quote of $89"** is a founding share against today's, the splits between, and its (i)
  says so: left.

## 4. Audit 3, finding by finding

- **Worst 5, the list** (13 of 25 cards "no plant standing", the reason in the smallest type): section 1.
- **Worst 2, overprint**: the Fit pill over VALUE ADDED (BooksPanelCheck 7 with the pill put back: "one over the other by
  50x10: Fit Electric motors..."), the gauge's labels, the pills past their card.
- **A deficit in green, "111% of revenue"**: the verdict; the share is of what it took in, and says so.
- **Ratios of empty "–" pills; the equity walk on the assets' scale; three ways to Investors, the banner twice**: gone.
- **GDP had no way in but Output's tab**: the strip's GDP.
- **UX1's F2** (UiSteadyCheck 055): retired with the line.

## 5. Checks

(figures at the end of the batch; see section 7)

## 6. Files

`ui/`: SectorScreen, GovernmentScreen, StatementView, Pieces (trendChart's width, factGrid, payerRow), UserInterface (the
strip's GDP, `narrowNow()`), Frame, KeptBench, PagePictures (a panel page's wide form); new SectorPanel, GovernmentPanel,
PanelPieces (UX9's), BooksBench. BooksPanelCheck (new), KeptCheck, FrameCheck, AllChecks. No field of a screen holds
anything of a city that `leaveCity()` does not already put back (the list's fold is a key in `detailsOpen`).
