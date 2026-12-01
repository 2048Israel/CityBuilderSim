# UX10 - Sectors and Government in the panel: the notes

Brief: `docs/queue/UX10.md` (UX1's audit 3, worst problems 2 and 5; mockups 2 and 4). Built on 0.9.239, merged up to
0.9.242 (MWT1; bundle B: NGR1, LPM1, FO2, BMD1, UX5; MKR2, PH1, OX2, AP10). The interface alone: no model class is edited and no getter added, so nothing that moves the city moves.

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
| BANKED | `Game.getTreasuryChange()` | the balance and its steps, footed with an exchange gain and a custody gain in the month |
| the year's paid out: Spending's line, AGAINST THE ECONOMY's | `spendingYear()` | twelve months' revenue less their balances, plus the three gains the balances have |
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
  on the city's own paper come to it unclaimed (`getCustodyDebtGain()`), was in the balance and on no line. It is no cash, as
  the model's `getTreasuryNotCash()` has it, so it is a step from the balance to BANKED, a line of the treasury's month, a row
  under Spending's total and in the year's paid out (REV-UX10 1 and 2). **Main's gap**: a month with one had DEFICIT/SURPLUS and
  its steps miss BANKED by the gain, the model's own residual having taken it off.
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

On the PC, `./batch-check.sh --here` with the fourteen harnesses that read the changed screens: UiSteadyCheck (its
`-government-revenue` green, no known red left in it), FrameCheck, BooksPanelCheck (8 sections, 2 min), BuildCardCheck,
FB13Check, GdpCheck, HistoryCheck, MoneyWordsCheck, FormatsCheck, StepsCheck, BondPremiumCheck, NewUnitCheck, CurrencyCheck
all green; KeptCheck one red of mine and no other (HT1-H's rows green on that tree), section 54's "a door was found on a
Sectors page": the wide Operations page's only door was the one to Investors. The pointer goes on the panel form's Build door
now, and the harness whole is green after it. `--fast` clean, Stale 0 firm (CLAUDE.md's
count of interface files 67 to 71). The pick is ALL (AllChecks.java); the review line names UserInterface.java.

**On bundle B**: a business's page in the panel lights its works by UX5's hook (the legend beside the panel); MapHooksCheck 7
asked for "On the map" over a business's wide page, so it takes Sectors' narrow form away for that and now presses Wide and
Esc in the panel too. NewGameCheck 19 found one new field, `UserInterface.benchNarrow`, a bench's alone: named. The eight that read
the merge's code - UiSteadyCheck, FrameCheck, BooksPanelCheck, MapHooksCheck, NewGameCheck, ReplayCheck, OpeningPoliciesCheck,
KeptCheck - green but one: UiSteadyCheck 1, 051, "15 moved", a pixel, green the run before. It is mine: the equity bridge's
bar is a `Pane`, whose preferred width is where its last layout put its parts, so the row shared its room out otherwise at
the next. It has a width of its own now; UiSteadyCheck twice green after it, BooksPanelCheck with it.

KeptCheck draws both tabs in the panel (`booksInThePanel`): the list with its fold closed and opened, a business's five pages
in both views, Freight's divisions, Government's four pages with its folds, months stepped, wide and back, each redraw equal
to a page built new.

**Mutations**, each in a copy of one class, BooksPanelCheck's section run on it, all red: a row with last month's figure (1);
the losing not first (1); what it runs at in caption's size (1); the bare rows drawn (1); a headline's share the year's (2);
kept the balance (2, with the exchange gain the fixture sets); the bar's mark with nothing taken off (2); green by NEEDS YOU
alone (3); the strip's GDP to History (4); the investors' banner twice (5); a line left out of what it owns (5); the share
chart at the wide width (6, 25 pages); the Fit button over the value (7: main's own 50x10 overprint, found); the developer's
line back (8).

**The panel's width**: every page of both tabs, folds closed and open, on the stock city, the young town (slot 1's copy),
month 600 and month 2,405: no words past a card or the panel, none cut short, none over another.

**REV-UX10** (a stranger, on fd77183f3; one P1, two P2, three P3), all mended, seven mutations red (the step; the treasury's
line; the year; Spending's row; the banner off on Statement; off with nothing recorded; the fold's sum):
1 the step above, BooksPanelCheck 2 footed with both gains in the month; 2 the year and Spending's rows, the gain put in
History's last month; 3 the investors' banner is left out of Investors' Summary alone, which has the word at its head: its
Statement and a business with nothing recorded draw none (BooksPanelCheck 5: both views, wide and in the panel, Retail's bank
branches, an empty business); 4 the panel's other pages flash a "Built" month as the wide ones do; 5 TAX TAKE's note is "of
GDP, this month" before there are twelve; 6 the fold's line says what its businesses kept, so the rows and it come to KEPT
(BooksPanelCheck 1: a folded business given an earning month).

## 6. Files

`ui/`: SectorScreen, GovernmentScreen, StatementView, Pieces (trendChart's width, factGrid, payerRow), UserInterface (the
strip's GDP, `narrowNow()`), Frame, KeptBench, PagePictures (a panel page's wide form); new SectorPanel, GovernmentPanel,
PanelPieces (UX9's), BooksBench. BooksPanelCheck (new), KeptCheck, FrameCheck, AllChecks. No field of a screen holds
anything of a city that `leaveCity()` does not already put back (the list's fold is a key in `detailsOpen`).

## 7. Pictures

`docs/studies/ux10/`, six pairs; the full sets (048 to 057 of three cities, and the branch's wide forms) on scratch.

## 8. Left

- **UX9's `PanelPagesCheck.TABS`** takes `sectors` and `government` when the two meet.
- A figure strip's cells size each figure by its own length (PanelPieces, UX9's), so "+$14.1k" stands smaller than "$6.57M"
  in one strip. Left to UX9's piece.

## 9. For the manual

- Sectors and Government open in the panel; Wide lays a page over the map, Esc folds it back.
- The list: the losing first, then Build's market order; "N sectors with nothing built" opens to a line each.
- A headline's "% of annual GDP" is this month's at a year's rate, the sum of the rows'; the line under it is the last
  twelve months'.
- The balance is green only for a surplus in a year of surplus. The bars' difference is "kept" or "short"; exchange gains and
  paper the city came by stand on lines under it and are in the balance.
- The strip's GDP opens Government's Output, and "Over the years" the History line.
- Revenue's "details: gains tax and unclaimed property" is what is assessed, owed and held, and is no revenue.
