# UX12 - the Bank, the central bank and Trade in the panel: notes

Built 2026-12-01 on `batch/UX12`, cut from 0.9.244 (f8cbfa658), main merged at 0.9.245 (EDU2 with BKH1), 0.9.246 (UX9 with UX10), 0.9.247 (HO1), 0.9.248 (UX11), 0.9.249 (UX7), 0.9.250 (DM5) and 0.9.251 (UX17 with EIF1 and EDL1). The brief is
`docs/queue/UX12.md`; the account it answers is `docs/studies/ux1/audit-4-bank-trade.md`. No month moves: nothing in the model is
changed, the screens read its getters and press its own setters, so no ensemble is owed. `★` is a design choice Jerus may overturn.

## 1. What was found, on main

The account was checked first on main 0.9.244 with `ui.PagePictures`, on the big city (the playtest's, month 2,406) and the young town
(a copy of a save, month 115). Pictures: `docs/studies/ux12/`.

- **One alert, once.** UX3 had already moved the "under its minimum" card and Trade's four to its marks; what was left on every Bank page
  was the other action cards: a failed bank's rescue, the offer of preferred, "no bank", a sheet that does not foot, and on Funding
  "Some of its funding is foreign" whenever there was any (its .25 typed in the screen). They stood on the central bank's nine pages too.
- **Empty pages.** Holdings with nothing held: 28 rows of $0. An income statement of "–" in a city whose central bank carries a loss of
  $2.14T. Nine tabs, about two pages' worth.
- **The dials.** The policy rate read on one page and set on another tab; the target as a slider, a stepper and six chips at once; the term
  paper and the advance the same way; the rule's −4.67% against a dial that ends at 0% inside a grey paragraph.
- **Danger.** The central bank's equity (−$1.07T, −99.5% of what it holds) on its balance sheet alone, in the statement's white; inflation −2.59%
  against 2% white; trust 28% white; the bank's profit of $8.25B green beside a return on equity of −81.59%; the leverage ratio white whatever
  it was. The same city on this branch's main (0.9.245, whose played path differs) stands at −$2.07T, −2.99%, 27% and −196.44%.
- **Two faults found in passing, mended here.** (a) Picking a regime on the central bank's page left a peg's staged money and par staged
  (Policy's own page drops them): `PolicyScreen.dropForOther()` is now the one place both use. (b) A force's bar of no length kept its
  last month's visibility after a redraw (mine, in the panel's form; MoneyPagesCheck 7 found it).

## 2. What changed

- **Both tabs are in the panel** (`Frame.NARROW`), each page drawn in its panel form or its wide one: two `Kept` scopes, no node shared.
  A long table opens wide from its line. Every figure of the wide pages is kept there.
- **`ui/BankPanel`, `ui/TradePanel`** (new): what stays at the top (figures, chips, tabs) and the page under them.
- **`ui/CentralBankScreen`**: nine tabs are six chips over eight pages: Overview, The dials, Inflation & trust, Its books (Income, Balance
  sheet, Money), Holdings and History. Holdings is a chip only once it holds or has traded paper, History once there is a chart to draw;
  a door to either still lands on its one line, with a door to the dial. Six figures stand at the top of every page: M0, equity, its month,
  the policy rate, inflation, trust.
- **`ui/CentralDials`** (new): every power it has, in one page, each one control.
- **`ui/Danger`** (new): the tone of a figure in danger, each line the model's own (section 4).
- **`ui/WalkRows`** (new): the profit's waterfall as rows with bars, at the page's top.
- **`BankScreen.actionCards()`**: whole on the choice, the Overview and Capital & owners; one line with the door to it on the bank's other
  pages; none on the central bank's. BKH1's rule is kept as it shipped: the offer's card stands with the plan, its words are BKH1's.
- **`MoneyPagesCheck`** (new, 1,170 assertions) with **`ui/MoneyBench`**; **`KeptCheck`** 104-106 restated (section 5).

## 3. The dials: setter, step, bounds, and what is refused

| dial | setter | bounds and step | refused |
|---|---|---|---|
| Policy rate | staged `"policy"`, Apply → `DebtManager.takeTheDial(rate)` | `MIN_POLICY_RATE` 0 to `MAX_POLICY_RATE` 100%, .05 points | while `isTied()` or on gold (gold with the rule aiming at prices is untied, and the next month's top ties it again): no slider, the words say what holds it and whose the spread is, a door to Policy |
| Who holds it | `DebtManager.setAutopilot(bool)` | two chips | never refused: while tied or on gold the chips are "In your hand" and "In the rule's hand", the spread's |
| How the currency is set | staged `XR_REGIME`, Apply → `Game.setCurrencyRegime()` | five chips | gold while `goldPriced()` is false and it is not in force |
| Inflation target | `DebtManager.setInflationTarget()` | 0 to 20%, half a point | – |
| How strictly | `DebtManager.setStrictness()` | five chips | – |
| Share of the term paper | `CentralBank.setTargetShare()` | 0 to `MAX_QE_SHARE`, 10 points | – |
| Advance to the treasury | `CentralBank.setAdvancesCeilingMonths()` | 0 to 36 months, one | – |
| Holdings: pace; auction share | `HoldingsRules.set()` | 0 to 25%, .25 points; 0 to 100%, one point | the auction share while `directPurchasesAllowed()` is false |
| Holdings: how it runs off; buying at issue | `HoldingsRules.set()` | chips | – |
| The bank's nine rules | `BankRules.set()` | `BankRules.Dial`'s own | – |

Two are staged because they were (Policy's own staged set, one tray); the rest are set at once, as on main. `MoneyPagesCheck` 3 asserts of
each: the thumb and the words are the model's value, on the step or off it; a step moves it one step, a drag says what it will set and sets
that; no step past an end; what is refused has no control or a shut one.

## 4. Danger's lines, and where each is the model's

Equity under 0 (`CentralBank.equity()`), a month's loss, the advances at `ceilingBound()`: red. This year's inflation:
the header's own colour (`UserInterface.inflationColour()`, Jerus's three lines), since the header's tile shows the same figure. The inflation
smoothed over a year, which trust is judged on: amber past `Expectations.TOLERANCE`, red past `MISS_SCALE` more (where a miss costs trust at
full speed). Trust: amber under `CityNeeds.TRUST_RED`.
The rule past the dial's end (`MIN_POLICY_RATE`, `MAX_POLICY_RATE`): amber. The two ratios: red under `capitalMinimum()` /
`leverageMinimum()`, amber under their targets. The bank's profit: green only while it pays or returns (`payoutStance()`), so never while it
is on BKH1's plan. Money from abroad: red while `CapitalFlows.isStopped()` or the vault holds under `PANIC_BACKING` of it (the
alert's two reasons, and Trade's gauge's red: REV-UX12A 6), and the line says which; plain otherwise whatever its share. `MoneyPagesCheck` 5 asserts both sides of each line and the colour on the pages, panel and wide.

## 5. Checks

- **MoneyPagesCheck**: all OK, whole: 1 nothing yet, 2 it fits (1920x1080 and 1536x864, after a month, a city of millions, banks in danger, a
  peg, a band), 3 the dials, 4 the doors, 5 danger, 6 one alert, 7 kept,
  8 Trade's figures and doors (REV-UX12B 3), 9 the home book (HO1). Ten mutations, each red in its own section: the rate's step (4 red),
  the share rounded to another (3), the peg's staging left (1), the equity's line (5), trust's line (6), a door's target dropped (7), the cards
  whole everywhere (14), Holdings' line gone (2), the head not kept (9), the leverage's column too narrow (7).
- **The mends' assertions, each red with its line undone** (the section, how many red): the year's inflation by trust's lines (5, 15); gold's slider
  back (3, 4); whose the spread is under a peg (3, 1); the chips' names while tied (3, 1); the band's aim dropped (3, 1); a rule's figure while tied
  (3, 15); the failed bank's own capital in the legend's grey (6, 1); a fall in prices left out (8, 3); a GDP a head of nothing shown (8, 1); two
  of the five figures' doors swapped (8, 8); the exchange's target dropped (8, 4); "Buy reserves" not buying (8, 2); a partner's row with no door
  (8, 16); "Open wide" not opening its fold (8, 12); the vault's rows without their own scope (8, 1); what is owed with none held (8, 1) and its
  door (8, 1) dropped; the map's door dropped (8, 1); the two shapes of a nation's card under one key (7, 4); the river's labels not held over
  its foot (2, 1); its label 100 px wide (2, 1; 112 px hold every name in this PC's font, 128 is the margin for another's); the homes' line (9, 2).
- **KeptCheck walks the panel** (`moneyInThePanel`, REV-UX12B 2): Trade's six pages and a nation's month after month (72), its picks, folds,
  toggles, table and vault, each page wide and back (74); the Bank's seven and its Overview (55, 57) and the central bank's (104, 106) the same.
  The lists of choices are the wide walk's own, taken out of `kp6Trade` as methods. Red with a force's bar shown by a plain `setVisible`: 2.
  It adds about 5 minutes on this PC. **KeptTimingCheck** costs the panel's Trade Overview and its heaviest page (81, KEPT_TRADE_MS), and the
  Bank's heaviest in the panel (68, KEPT_BANK_MS).
- **The second round** (REV-UX12A's second look and REV-UX12B's second read on b99b2ba41, both SHIP, five P3s): the slider's "rule" mark
  stands where the rule in force wants (`wanted()`, clamped to the dial) as the figure above it does, not at the inflation rule's rate; Trade's pages
  are back in section 6's two danger loops: none of Trade's own words says "under its minimum" or "The bank has failed", so nothing needed
  narrowing, and 4688accdf had dropped them without a reason (it should not have); a dollar owed with none held reads once, "US$1.2M", not
  "US$1.2M (US$1.2M)"; the map's door is pressed in the doors row the card puts under its grid (`MapView.nationDoors()`), since the bench has no
  globe and the card hides before it fills; every "Open wide" line is matched whole, its count read and the fold's own count asked of it (a
  nation's "N more goods", Lending's "N more businesses owe nothing"), and the nation's line is among those met; the sheet's line of the
  families opens on its note's three figures on the wide page, and the panel's Statement view names it as its key does.
- **Its mutations** (the section, how many red): the mark at the inflation rule's rate in a band aiming at the currency (3, 1);
  Trade's Overview with the bank's failure and its minimum on it (6, 2); the dollars' bracket back (8, 1); the card's door to its trade dropped
  from its row (8, 1); the nation's line reworded (8, 2) and dropped (8, 1); the note's two parts swapped (9, 1); the Statement view's old name
  (9, 1). Lending's "N more businesses owe nothing" is in no fixture of this check (nor of the box's whole run), so its rewording stays green:
  its two rows are exact, and a line of Lending's that matches neither is red.
- **What section 2 found beyond the brief:** in a month of one big band and hairs the river's last labels stood past its foot, over the line
  under it (wide too, on main): they are pushed back up from the foot (`labelTops`). A name at the
  left side stood at its line's left and its figure at the right: both stand beside the bar.
- **KeptCheck** 104-106, restated, not weakened: `CENTRAL_LONG` was two of the nine old pages typed in; the pages longer than the bench's
  window are measured now and two at least are asked for. BKH1's held offer was driven on the central bank's income statement, which
  carries no card of the commercial bank's since this batch: it is driven on Capital & owners, the page that measures it, same assertions.
- **KeptCheck 78**, restated once: main's harness held the profit tax's thumb through one month and asked that its card show a moved row. The
  central bank has eight pages to keep, not nine, so KeptCheck plays 27 months fewer before Policy's, and on this PC it landed on a month in
  which the whole city pays $0.19 of profit tax: at 15% and at 15.5% the card reads the same, rightly (3 rows moved while dragged, 0 after).
  The thumb is held until a month lands in which the two rates' takes are a dollar apart (twelve at most, and that is asserted), then the same
  assertions. Red before: `...the card's effects drawn at the thumb (0 moved rows, 3 while dragged)`. On the box's path the first month is one.
- **Named, on the merge with 0.9.246, on the gate box (1,492 s): 27 harnesses OK**, none red: MoneyPagesCheck, KeptCheck, UiSteadyCheck,
  PanelPagesCheck, BooksPanelCheck, FrameCheck, NewGameCheck, MoneyWordsCheck, CentralBankStatementCheck, PolicyPreviewCheck,
  PolicyOpenCheck, MapHooksCheck, AlertsCheck, InboxCheck, OpeningPoliciesCheck, StepsCheck, TimingCheck, ChartFitCheck, BorrowScreenCheck,
  StaleCheck, CentralBankCheck, BankCheck, BankStanceCheck, YoungBankCheck, CurrencyCheck, PartnersCheck, KeptTimingCheck. Before the merge, on the
  laptop, also ReplayCheck, NeedsBarCheck and BuildMenuCheck OK. NewGameCheck 19 asked for `UserInterface.benchNarrow`, named as UX10 does.
- **Named, with the mends on the merge with 0.9.248, on the gate box (1,534 s): the same 27 and FinancesPanelCheck and NeedsBarCheck
  (UX11's) OK**; MoneyPagesCheck 1,170 assertions, none red. StaleCheck alone was red: CLAUDE.md's "eighty-six files" of the interface,
  which this branch's six (`BankPanel`, `CentralDials`, `Danger`, `MoneyBench`, `TradePanel`, `WalkRows`) make ninety-two; said so, and OK.
- **The merge with 0.9.246**: `Frame.NARROW` and `PagePictures.PANEL_PAGES` are the union, and the shared pieces are main's byte for byte (this
  branch adds nothing to them); `MoneyBench` opens wide by `Frame.widen(true)`.
- **The merges with 0.9.247 and 0.9.248**: HO1's lines have their places (section 6); UX11's Finances joins `Frame.NARROW`, `PANEL_PAGES`
  and `AllChecks.DISPLAY` beside this branch's, and its `KeptBench`, `Pieces`, `SheetTable` and the header's "POLICY RATE" are main's as they are.
- **The merge with 0.9.249**: UX7's Build joins `Frame.NARROW`; the interface is ninety-seven files (CLAUDE.md), main's ninety-one and this
  branch's six.
- **The merges with 0.9.250 and 0.9.251**: DM5's and UX17's (with EIF1 and EDL1) changes are main's as they are; the maps
  regenerated after each, and `--fast` green on the merge with 0.9.251 (the compile, the maps, Stale's 0 firm findings, the tree).
- The second round's named harnesses were not run again on the box: the orchestrator's call, since the ALL dry run covers them.
- **The ALL dry run on fc62398af (0.9.251 merged, main at 76d154f91), the gate box: exit 0** (run
  `/home/jerus/cbs/runs/cbs-gate-UX12-504wXZVQ`, the suite in 2,771 s, exit 3: known reds only, main's: BondCheck, CarCheck,
  DenominationCheck, FundCheck, GroundSkipCheck, HoldersCheck, HousingDoorCheck, InvestCheck, LongPlaytest, MonetaryCheck, OrderDoorCheck,
  PlanCheck, RailDrawCheck, RoadCheck, SectorFlowCheck). MoneyPagesCheck, KeptCheck and StaleCheck all OK; no unnamed lines. After this
  run, only these notes and the ship file changed.

## 6. Calls

- ★ One control is a slider with its step, or chips; the preset chips beside sliders went.
- ★ Six chips, not nine, and "Its books" holds three tabs. Zero lines are left out in the panel; the wide statement has them all.
- ★ "Capital & owners" is "Capital" on the panel's chip, so the seven stand in one row.
- ★ The action cards are whole on the three pages a notice, an alert or the rail lands on, and a line everywhere else.
- ★ The foreign-funding card is a line of Funding's own, in the model's tone with its reason.
- ★ "Reserves held there" on Funding is "Cash not lent, held there": the bank's unlent cash and the reserves on the central bank's sheet (M0)
  are two figures ($0 and $3.17T in the big city), and both were called reserves.
- ★ Trade's five figures are not repeated on its Overview in the panel; each force on the rate is one row.
- ★ REV-UX12A 1: the inflation at the top of the central bank's pages has the header's colour, not trust's line: one figure, one colour, on the
  screen at once. It is called Inflation on every page, as the header calls it (the dials' page said "Deflation -3.5%").
- HO1's home book (0.9.247) is in the families' book, and main's bank pages had no line of it and called the whole of it credit lines: the sheet's line
  is "Lent to the families" and says the two parts, Lending's card has what is owed on credit lines and on homes, what is insured, lent, repaid and
  lost, and "What it lent this month" the homes. The claims line is the landlords' alone, as main's. Every sum is the model's getter's.
- ★ The panel's "Open wide" opens the fold its table is under on the wide page (REV-UX12B 4), and leaves it open: the player asked for it.
- A nation's figures: "This year" is the file's "real" and "prices"; a fall is a figure (REV-UX12B 1), no figure is the file's "-" alone.
- The Statement view's line of the families (`SectorStatements`, the panel's sheet) was still "The families' credit lines" while the key, the
  wide sheet and the bars said "Lent to the families", and since HO1 it holds their homes too: it is "Lent to the families". It is a label of the
  statement's model; no harness read it.
- A borrower's leverage under .01 reads "under 0.01×" in its row (a ratio of 0.00855× was cut).
- The central pages keep "—" for nothing, the statement view's own glyph.
- `HoldingsRulesPane` and `BankRulesPane` stay for Policy (UX13's).

## 7. Shared pieces

- **Bundle D's, byte for byte** (main's since 0.9.246): `PanelPieces`, `Frame`, `StatementView`,
  `ToastRoom`, the pieces in `Pieces`, `KeptBench.narrow()`.
- **Mine, beside what was there:** `Frame.NARROW` gains the two tabs; `PolicyScreen.dropForOther()`; `VaultTable`'s panel rows;
  `MoneyBench.press`. With the mends: `PanelPieces.openWide()` gains an overload that runs something first (the old one delegates),
  `UserInterface.inflationColour()` is package-private, `MapView.nationDoors()` is the map card's row of doors as a method of its own (the card draws
  what it drew; `tradeDoor()` private), `Ladder.Marks.markedAt()` reads where a mark stands, `TradeScreen.targets` package-private. No shared method's behaviour is changed for these pages alone.

## 8. For the manual

- The Bank, the central bank and Trade open in the panel beside the map; **Wide** has every table.
- The central bank has six pages. **The dials** is where everything it can set is set, the policy rate and the currency included: pick, then
  Apply; the others take effect at once. "You set it / The rule sets it" is there.
- A figure is red where the model acts on it and amber short of that: the bank's capital under its minimum and its target, inflation off
  its target, trust under a half, the central bank's equity below nothing.
- Holdings and History are pages once there is something on them.

## 9. For the batches that follow

- **UX13** (Policy): the central bank's dials are drawn by `CentralDials`; Policy's own pages of the rate and the currency are untouched,
  and share its staged set.
- **SFP1**: Holdings' ladder and Trade's pictures are `Pieces`' as before.
