# UX11 - Finances in the panel and the wide sheet: notes

Batch UX11, built by a headless Opus session from `docs/queue/UX11.md` on `batch/UX11`, cut from main at
f8cbfa658 (0.9.244). Every call made without Jerus is marked ★. No model change: the model gains getters only
(`FundView.RangeWalk` and `rangeWalk()`, read from the recorded series).

## 1. What was built

1. **The hub's doors are first.** Seven tiles over everything else on the hub, panel and wide: The position, The
   book, Borrow at home, Borrow abroad, Money, The bond market, The city's fund. The two Borrow doors open UX15's
   one screen at home and abroad; there is no second borrow form. The path line is the way back ("Finances › The
   book › 10⅞% Dec 2019"); the pages' own back buttons are gone.
2. **Every page has a panel form** (`FinancesPanel`): its own four or five figures in a row (not the hub's five on
   all fourteen pages), its pages as tabs, one chart, lines, and "Open wide" with what is behind it.
3. **The wide tables** are one piece, `ui/SheetTable`: a first column that stays while the rest scrolls, columns in
   named groups, shaded rows, a totals row, rows that are doors, rows inside rows. On it (`ui/FinanceSheets`): every
   issue of the bond market (by business, opened to its bonds, or by due date, with a box), the bond picked from a
   table with a box (it was 12 chips of 173), the book's every line, the fund's every holding, what the fund did,
   and a line's next six months on the books.
4. **The headline figures are given once** (`ui/FinanceFigures`), and the panel's row and the wide strip draw the
   same list: section 3 names the getter and the row each must equal.
5. **Settings look like settings** (`ui/Settings`): a list of rows with a mark for the long ones (the rollover, the
   bank's resolution), one raised switch on a ground for the short ones (the caps, Search's and Activity's
   filters, the fund's share). Tabs are the only thing that looks like a tab.
6. **The fund:** Pay in and Draw out are the first card of Rules & cash; "The dial" is now THE YEARLY SHARE; the
   chart's return is written as a walk (worth then, put in, paid out, made, worth now); an empty fund says so in a
   sentence instead of a $0 to $1 chart.

## 2. The brief against main first (0.9.244, the same pages drawn before any edit)

The playtest city at month 2,406 (`PagePictures playtest 2400`) and slot 1's copy at month 115.

| the brief or audit 3 | on main at 0.9.244 | built |
|---|---|---|
| doors at the hub's foot (worst 4) | yes: the last thing, under three cards | the first thing |
| the fund chart against its words (worst 3) | yes, and the cause is not the axis: at month 2,406 the page said "+$1.08T (+19.5%) over 10Y" beside a line that went from $6.0T to $6.0T, because the return adds back what the fund paid out to the budget and the line does not; the second line (put in less taken out) ran at −$4T and took half the plot | the walk under the return says both; the second line is off until pressed |
| the axis "$1000000B" | gone (UX8: $10T, $5T) | nothing |
| debt service's headline two measures | yes: the next 12 months or the month's coupon, whichever was worse, in one place | THE NEXT 12 MONTHS always first, with and without paper, and with nothing taken in ("—") |
| two rates of one name | yes: THE RATE 3.67% on every Finances page (the city's) under the strip's policy rate | YOUR RATE everywhere in Finances and on Borrow (which still said THE RATE); the strip's is POLICY RATE since UX2 |
| "the dial" two things | yes: the fund's share of the surplus was THE DIAL | THE YEARLY SHARE; in Finances "the dial" is the policy rate only |
| settings drawn as tabs (057, 063, 069) | 057 and 069 yes; 063 was Borrow's and went with UX15 | settings |
| Pay in and Draw out below the fold | yes, the fourth card of the page | first |
| write-downs one row each | gone: FAR1 (2026-11-30) groups them by sector and month; kept, on the new table | the group opens to its lots |
| a bond from 12 chips of 173 | yes (181 bonds) | a table with a box |
| the bonds' names ("Restaurants 2318", "#2260 Restaurants") | both carry # now | nothing |
| "R$" against "$" (057) | gone (UX8) | nothing |
| the coupon's "8NN" (062) | gone | nothing |
| a flat-zero "Advanced to the treasury" chart (065) | yes | a sentence while nothing is advanced, in the panel |
| an empty fund draws everything (068) | yes | a sentence |
| the dollar debt's sign against Government's (060) | yes: a green "−R$3,431" for a gain | "the currency's move booked +$16.6k last month, a gain", the budget's sign |
| the credit band, against the economy: 1,150 px for three bars | yes | the panel's width; laid wide, two columns |

The audit's counts of pages are UX1's; main numbers Finances from 058 now (its 057 is 058, and so on). Its "this
is the central bank's material" (061, 065), "file it with Bank" (071) and "on the building's card" (066) are moves
between tabs, not this batch's ★.

**The brief's `ui/StatementView.java`:** Finances draws no budget statement (only `StatementView.change` for one
figure); the budget's statement is Government's (UX10). "The statement tables must take a line they were not
written for" (HO1's property tax, closing tax, premiums, claims) is met here by the sheet: section 10 of the check
draws a table with a group, a column and rows no page has, and it fits.

## 3. Each headline, its getter, and the row it must equal

Asserted by `FinancesPanelCheck` 2 (the getter, in the panel and wide, and its words) and 4 (the rows in bold).

| page | figure | getter | row |
|---|---|---|---|
| hub | TREASURY | `Game.getCash()` | the strip's |
| | OWED | `DebtManager.getAllPrincipal()` | the book's OWED, AT FACE |
| | YOUR RATE | `Game.getInterestRate()` | the position's, your rate's |
| | COUPON | `DebtManager.getMonthlyCoupon()` | the book's COUPON |
| | NEXT DUE | the soonest piece's `getOustandingPrincipal()` | the first of NEXT DUE |
| the position | OWED, AS CARRIED · NET · OF GDP | `getCarryingValue()`; `getCash()` less it; `getAllPrincipal()` over annual GDP | the balance's bars; Debt outstanding |
| debt service | THE NEXT 12 MONTHS | `dueWithin(12)` over 12 of `getTotalRevenue()` | the band's second figure |
| | DUE IN THEM · A MONTH'S COUPON · COUPON · INTEREST | `dueWithin(12)`; `getMonthlyCoupon()` over the take; itself; `getInterestExpense()` | the band's first; LAST MONTH's interest |
| home & abroad | OWED AT HOME · OWED ABROAD · ABROAD · RESERVES | the principal less what is foreign; `getForeignPrincipalUsd()` at the rate; its share; `getReserves()` | WHO HOLDS IT |
| your rate | POLICY RATE · 10-YEAR · REAL 10-YEAR · INFLATION PRICED | `getPolicyRate()`; `curveRate(120)`; `fairRealCoupon(120, 0)`; `breakevenInflation(120, 0)` | the curve; THE 10-YEAR RATE, TAKEN APART |
| the book | OWED, AT FACE · CARRIED · WORTH TODAY | `BookDesk.face/carried/worth()` | **the table's totals row** |
| | COUPON · A POINT ON THE CURVE | `BookDesk.coupon()/valueOfAPoint()` | |
| a line | FACE · CARRIED · WORTH TODAY · YIELD | `BookDesk.Line` | **its row of the book** |
| Money | M2 · M0 · IT HOLDS · ITS EQUITY (· ADVANCED) | `Game.getM2()`; `CentralBank.m0/totalAssets/equity/getAdvancesToTreasury()` | the central bank's book |
| the bond market | OUTSTANDING · ISSUERS | `BondMarket`'s faces; `byIssuer().size()` | **the issues' totals row; its rows** |
| a bond's book | OWED · COUPON · WORTH · ITS YIELD · LAST TRADED | `CorporateBond`, `modelPrice/modelYield/lastPrice` | **its row of the issues** |
| the fund | WORTH · ITS CASH | `FundView.portfolio`'s value and cash | **the holdings' totals row; its cash row** |
| | MADE SINCE IT BEGAN · INCOME · PAID THE TREASURY | the portfolio's gain, income and transfer of last month | SINCE IT BEGAN; TO THE TREASURY |
| a security | PRICE · YOU HOLD · UNREALIZED | `FundView.Position` | **its row of the holdings** |

## 4. ★ Calls

- ★ Each page's head shows that page's figures. The hub's five stood over all fourteen pages; the treasury and the
  rate are in the strip at the top of every page anyway.
- ★ The panel's OWED says "the paper at face, 25% of GDP", as the wide strip's: UX15 asked that Finances' OWED be told
  from Borrow's, which counts all that is owed. (It had been shortened to "at face"; REV-UX11's seventh.)
- ★ The fund's chart opens on one line. The net put in is a press on its legend away, and the walk says it in figures.
- ★ "A default abroad is still charged for: 0.0 points" was drawn on every Finances page of a city whose charge had
  faded to nothing but not to zero. The warning now ends when what is left rounds to nothing.
- ★ The falls-due chart's "later" column has its figure under its name: "heaviest" was drawn over it.
- ★ A line longer than the curve (a 100-year bond) stands at the curve's end instead of past the card.
- ★ A holding's payment ("paid +$26k this month") keeps its blue line and its pop as the month lands, now in the
  table's first column.
- `ui/PanelPieces`, `Frame.inPanel()`, `KeptBench.narrow()` and `UserInterface.benchNarrow` are UX9's, from bundle D's
  merge; this batch's copies and its `Frame.narrowNow()`/`openWide()` are gone. The one piece added beside the shared ones
  is `Pieces.keyed`: a row that Tab stops at and Enter opens, with the ring the buttons have.
- ★ A row answers Enter and not Space: Space is the clock's on every screen, taken before the page sees it.
- ★ The panel's book lists the year a column of the ladder named, every line of it ("later": every line from it on), and a
  door back to the nearest; a year the city only pays coupons in says so and lists the next after it.
- ★ A bond is found by its business, its number, its coupon and the year it falls due, on both tables. The year it was sold
  is drawn and not asked: one box cannot mean two years.
- ★ What a security's price is stays under its name, whole, on both forms; the strip's cell says it on hovering.
- ★ THE WITHDRAWAL, THE YEARLY SHARE and PAY IN keep their own controls: a rate on a slider, a share in steps, an
  amount in a box. The audit's "three controls on one page" is three kinds of number.
- ★ A gain of ten times the cost or more is written as a multiple ("×14"), not as four figures of per cent.
- ★ A note too long for a fifth of the panel is shortened there, with the whole in its tip ("dividends, coupons").

## 5. The check: `FinancesPanelCheck` (new, twelve sections)

In the real window, on a town of today with paper, two businesses' bonds and a fund with shares, bonds and cash;
section 6 also on a city just founded (nothing taken in) and a town with little paper. **Its first run was 55 red of
671**, the faults the pages' own: names cut in the panel's tables, a 9 px table (the six months), notes of three and
four lines at 10 px, a dot past the sheet's side (the 100-year line), a security's price with no figure behind it.

It does not compile on main (the figures it reads are given by this batch's one list), so red on main is section 2's
pictures. **Shown red on the branch** by nine faults put in one scratch copy of the classes (34 red, each in the
section that owns it): YOUR RATE reading the policy rate and called THE RATE (2, 7); the book's CARRIED one per cent
up (2, 4); the holdings' cost left out of the totals (3); the walk without what was put in (5); the chart's second
line on (5); the label changed where nothing was taken in (6); the doors moved to the hub's foot (8); the box keeping
every row (9); a long name that does not wrap (1, 10).

KeptBench: "financeCard" is found by the door's own mark, `sheetRow` replaces the old holding row, and a press on a
table's words is the row's (the words have no handler of their own). KeptCheck 59, 65 and 67 read the new rows; what
they assert is unchanged. BorrowScreenCheck: THE RATE is YOUR RATE; its OWED line is main's own. FrameCheck's wide
page is Finances laid wide: it presses Wide on the path first, since Finances opens in the panel now, and the strip's
"RATE" there is "POLICY RATE" (the strip's own name since UX2; Finances' figure beside it is YOUR RATE); what it asserts
of a wide page is unchanged.

**KeptCheck, "Finances in the panel" (the last section, on UX9's `KeptBench.narrow()`):** the hub and the book in their
panel form kept and shown against new month after month; every area's page, the issues by due date and asked, two bonds'
books, the book on a year, from a year and on one with none, two kinds of line with Close it now, the fund's four pages
and two securities, each in the panel, wide and back. It holds nothing on main, where Finances has no panel form.

**REV-UX11's nine** (its first pass, on 7b25baee2), each shown red on the branch by undoing the mend in one scratch copy
of the classes: FinancesPanelCheck 51 red
(2, 3, 4, 5, 6, 8) and BorrowScreenCheck's OWED line (7). 1: a kept fault put in the panel's book alone (words appended to
a row in place of set) is three red choices of KeptCheck's panel section; the sections before it draw Finances wide. 9 is this
section's FrameCheck sentence. Sections 11 and 12 of the check are new, and its figures' notes are walked on every page
in both forms.

**What the panel's Kept section found on its first whole run** (the suite's city at month 5,600): Close it now on a
callable line, drawn kept without the band "Your rate is pinned" and new with it. The panel asked its bands before its
page; a page's quote reprices the market, so the band was one draw late. The bands are asked after the page now, as the
wide sheet's always were. (Two choices of that run asserted that a fold adds to the panel where the fold is the wide
sheet's: mended in the check.)

**REV-UX11's second pass** (on 62710915b: SHIP, four P3). a: the panel's book on a year, laid wide, has its table
scrolled to that year's first line (the panel's draw had spent the door's target). b: a year that is over is let go of, and
the page is on the nearest again. Both are section 11's, each red with its mend undone: the named row 1,766 px under the
window, at the top; "IN 1907" in 1908. c: `Pieces.keyed` says it is called at every draw of a row. d is left as it is:
section 12 opens a row by `requestFocus`, so its "Tab stops at" is `focusTraversable` read off, and no Tab is pressed.

## 6. Checks

- Before the merge of 0.9.245, on the laptop: NewGameCheck, BorrowScreenCheck and FinancesPanelCheck all OK; KeptCheck
  ALL OK. (It drew Finances and the fund wide only then; these notes said both forms. The panel's section came with the
  mends.)
- On the merged tree, on the gate box (ten named harnesses): BorrowScreenCheck, ChartFitCheck, FrameCheck, KeptCheck,
  MapHooksCheck, MoneyWordsCheck, NewGameCheck and StaleCheck OK; UiSteadyCheck its known red alone
  (055-government-revenue's "Capital gains: assessed", UX9's row), so none of 057 to 071 is new. FinancesPanelCheck: one
  red, its own fixture ("the fund has cash"): with the founded schools the town's fund had bought with all it
  had. The fixture now causes it (a little more paid in at the end), and the check is all OK.
- The mends, on bundle D (978c966ea), twelve named harnesses, the laptop (the box had UX9's dry run): BooksPanelCheck,
  BorrowScreenCheck, ChartFitCheck, FinancesPanelCheck, FrameCheck, KeptCheck (the panel's section in it), MapHooksCheck,
  MoneyWordsCheck, NewGameCheck, PanelPagesCheck, StaleCheck and UiSteadyCheck all OK, with no known red left in
  UiSteadyCheck. 0.9.246, merged after it, changes one source line of that tree: the version.
- `./batch-check.sh --fast` on the merge of 0.9.246: compile OK, 0 firm findings.
- The pick is ALL (AllChecks.java is the suite), so the suite itself is the dry run's.
- The second pass's mends, on the laptop: FinancesPanelCheck all OK (a and b each red with its mend undone).
- The ALL dry run on 5eb7dfc63 (0.9.247 merged; the gate box, run cbs-gate-UX11-d6UEYJ8d): two reds, both this batch's.
  NewGameCheck: `FinancesScreen.wasNarrow`, a's new field, was not put back by a new game (now it is). NeedsBarCheck 7 and
  8: their wide page was Finances, which opens in the panel now; they press Wide on the path first, as FrameCheck does,
  and what they assert of the wide sheet is unchanged. NeedsBarCheck, NewGameCheck and FinancesPanelCheck OK on the box
  after.
- **The ALL dry run on 45aef1a85, the gate box: exit 0** (run `/home/jerus/cbs/runs/cbs-gate-UX11-CmqgaN0h`, the suite in
  2,693 s, exit 3: known reds only, main's).

## 7. Slices

- **Slice A** (Sonnet, xhigh): the position's four pages, a line, Close it now and Money in the panel, and the
  bench. Reviewed against the brief and its pictures; kept whole. It found the dollar debt's sign and the flat-zero
  chart.
- The fund and the bond market were mine, in a second worktree (`batch/UX11-b`, merged and removed).

## 8. Pictures

`docs/studies/ux11/`: six pairs, main against the branch. The full sets (39 pages a city, panel and wide) are on the PC
under `C:\Users\Jerus\AppData\Local\Temp\cbs-UX11-scratch\pics\`.

## 9. For the manual

Not this batch's to write. What changed for a reader: Finances opens in the panel beside the map, its seven doors
first; Wide lays the tables; each page's figures are the page's own; THE RATE is YOUR RATE; the fund's "dial" is THE
YEARLY SHARE; Pay in and Draw out are the first card of the fund's Rules & cash; the bond market's bonds are found by
typing in a box.
