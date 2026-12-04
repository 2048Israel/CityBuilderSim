# GovernmentScreen.java - 2,798 lines · 135 methods · 42 constants · interface

`ham/citybuildersim/ui/GovernmentScreen.java` - generated 2026-12-04 by CodeMap; line numbers are as of that run.

> The government tab: where the city's money came from and went, the road
> from what it EARNED through the budget's SURPLUS to what the cash BANKED,
> who pays every line and where each is decided, what the city owes and has
> promised, and what its economy makes - three pages under five figures (Output, what the city makes, moved to Sectors' The economy: UX20).
> 
> WHY, and why it looks like this (0.7.31). Split out of UserInterface on
> 2026-09-18 with its banners verbatim, it was a 560 px statement column
> of rows and two dozen paragraphs; Jerus, on the screens not yet redone:
> "the others are still full of text and the design could be more intuitive
> and fun", and on the header: "the money one has is barely visible to see
> as well as ones income" - where "+$1.5B a month" stood by the cash while
> the cash grew $2.3B and no screen said why. Redrawn in Build's style (the
> project's spec-government-0731.md): the two rings - the walkthrough's
> keeper - with the balance between them; the three figures named the same
> way everywhere, EARNED, SURPLUS and BANKED, and the steps between them as
> one card the model reads end to end (Game.getEarnedToBudget() and the
> treasury's bridge); Revenue and Spending as ranked bars that open into who
> pays, each with a door to where the line is decided; the debt, the
> services that charge and the pensions as cards; Output led by History's
> GDP layers. The old statements are behind "details" and the paragraphs
> behind an (i). The rail opens showGovernmentMenu(); open() is every other
> door in.

**Uses:** [Palette](Palette.md) (235), [Kept](Kept.md) (171), [Icons](Icons.md) (69), [Money](Money.md) (44), [NationalAccounts](NationalAccounts.md) (36), [CityNeeds](CityNeeds.md) (23), [CareType](CareType.md) (16), [EconomyManager](EconomyManager.md) (12), [GovernmentView](GovernmentView.md) (12), [GovernmentFlow](GovernmentFlow.md) (10), [BudgetLines](BudgetLines.md) (9), [HouseholdAccounts](HouseholdAccounts.md) (7), [EducationType](EducationType.md) (6), [BuildScreen](BuildScreen.md) (5), [TaxPolicy](TaxPolicy.md) (4), [PolicyScreen](PolicyScreen.md) (3), [FinancesScreen](FinancesScreen.md) (3), [HistorySave](HistorySave.md) (3), [ServicesScreen](ServicesScreen.md) (3), [SankeyPane](SankeyPane.md) (3), [Pieces](Pieces.md) (3), [PanelPieces](PanelPieces.md) (3), [TreasuryJournal](TreasuryJournal.md) (3), [Sector](Sector.md) (3), [TreasuryFund](TreasuryFund.md) (3), [DebtManager](DebtManager.md) (3), [UserInterface](UserInterface.md) (2), [GovernmentPanel](GovernmentPanel.md) (2), [Sankey](Sankey.md) (2), [CentralBank](CentralBank.md) (2)... and 18 more

**Used by (11):** [AlertsScreen](AlertsScreen.md), [BooksBench](BooksBench.md), [EconomyPage](EconomyPage.md), [FinancesScreen](FinancesScreen.md), [Frame](Frame.md), [FrameBench](FrameBench.md), [GovernmentPanel](GovernmentPanel.md), [KeptBench](KeptBench.md), [PagePictures](PagePictures.md), [PeopleScreen](PeopleScreen.md), [UserInterface](UserInterface.md)

## Sections

| line | section |
|---:|---|
| 60 | THE GOVERNMENT. |
| 291 | · THE FIVE FIGURES (0.7.31; four until then) |
| 431 | · the screen's own pieces |
| 470 | · the month and the year, said once (UX10) |
| 672 | · the doors (D15) |
| 788 | THE OVERVIEW (0.7.31) |
| 814 | · UX20: the head, the alarm and the month as a flow (mockups 9 and 14) |
| 1077 | · government wealth (GV1) |
| 1189 | · the rings and the balance |
| 1200 | · the books (CD3) |
| 1284 | · from EARNED to BANKED |
| 1311 | · the books (CD3) |
| 1599 | · against the economy |
| 1664 | THE TWO LISTS (0.7.31: ranked bars). |
| 1905 | · who pays what |
| 2126 | · what it spends |
| 2166 | WHAT THE DEBT COSTS, BY THE PAPER IT IS OWED ON |
| 2305 | · · and the money that is not on this statement |
| 2387 | REVENUE AND SPENDING (0.7.31) |
| 2533 | · the three cards |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 97 | `GovernmentScreen.GOV_PAGES` | `{ "Overview", "Revenue", "Spending" }` | The tab's three pages, in the strip's order; the first is the one it starts on, and falls back to for a page it does not know (Output left for Sectors' The economy, UX20). |
| 101 | `GovernmentScreen.GOV_ICONS` | `{ Icons.OVERVIEW, Icons.COIN, Icons.FINANCES }` | Each page's icon on its chip (0.7.31). |
| 127 | `GovernmentScreen.FRAME_CHROME` | `232` | How much of the stage the fixed frame takes above the page's scroller - the head, the five figures with SURPLUS's change, the pages, and their gaps - until the frame is laid out and its own height is read (0.7.31). |
| 130 | `GovernmentScreen.STAGE_REST` | `36` | What the menu spends around the frame and the page: its padding over and under them and the gap between, and the four pixels of slack its height is held to (UserInterface's rootMenu) - SectorScreen's, for the same fra... |
| 133 | `GovernmentScreen.BRIDGE` | `"#bridge", BALANCE = "#balance"` | The scroll targets on the Overview: the bridge card and the balance. |
| 223 | `GovernmentScreen.BOUND_TO_FRAME` | `"gov.frame", BOUND_TO_SCROLLER = "gov.scroller"` | The key in a kept scroller's properties for the frame its height is bound to, and in a kept page's for the scroller its width is bound to (frameOver()). |
| 274 | `GovernmentScreen.HEAD_INFO` | `"What the city took in and paid out last month, and what its money did." + "E...` | The tab's (i): what the five figures are, in a breath. |
| 449 | `GovernmentScreen.TRAILING_MONTHS` | `12` | A year on this tab is the trailing year of its line where History records it (B7, 0.7.47): the last TRAILING_MONTHS months, once the line has that many; until then, and for a line History does not record, the month × 12. |
| 452 | `GovernmentScreen.LINE_KEYS` | `java.util.Map.ofEntries(java.util.Map.entry("Business tax", List.of("taxBusin...` | The History series each budget line is, where it records one - the line's own figure each month (a series of something else, like the care's and the schools' net cost against their gross lines, is not one). |
| 532 | `GovernmentScreen.REVENUE_KEYS` | `List.of("revenue")` | What was taken in: History's revenue. |
| 534 | `GovernmentScreen.SURPLUS_KEYS` | `List.of("surplus")` | ...the balance: History's surplus, negative for a deficit. |
| 554 | `GovernmentScreen.RETIRED_GAIN_KEY` | `"retiredGain"` | ...the gain (loss) on debt retired, which the balance carries and spending does not (CD4, CD3's ★5). |
| 557 | `GovernmentScreen.DEBT_EXCHANGE_KEY` | `"debtExchange"` | ...and the exchange gain (loss) on the city's foreign-currency paper, which the balance carries and spending does not (CD7). |
| 560 | `GovernmentScreen.CUSTODY_GAIN_KEY` | `"custodyDebtGain"` | ...and the gain (loss) on the city's own paper come to it unclaimed, the third of them (HT1's series; UX10). |
| 820 | `GovernmentScreen.IN_TONES` | `{ Palette.MONEY, Palette.MONEY_LIGHT, Palette.MONEY_DARK }, OUT_TONES = { Pal...` | The money tones the lines take in turn, in (the money blue's steps) and out (the spending orange's): Revenue's rows, Spending's and their openings. |
| 1192 | `GovernmentScreen.SURPLUS_INFO` | `"It took in more than it spent.A surplus pays down debt or buys the next " + ...` | P1's rest: what a surplus is for. |
| 1196 | `GovernmentScreen.DEFICIT_INFO` | `"It spent more than it took in.That gap is borrowed, and next month's " + "in...` | ...and what a deficit costs. |
| 1303 | `GovernmentScreen.DIALS_INFO` | `"EARNED is read at today's tax rates; the budget was struck at the month's." ...` | The dials' step's tooltip (the spec's B7). |
| 1308 | `GovernmentScreen.RESIDUAL_INFO` | `"What the named steps do not explain: timing between the books and the money,...` | The "not accounted for" step's tooltip. |
| 1314 | `GovernmentScreen.NOT_CASH_INTEREST_INFO` | `"The budget charges the discount wearing off the city's paper as " + "interes...` | The not-cash interest step's tooltip: the discount wearing off the city's paper, charged to the budget and paid to nobody yet. |
| 1320 | `GovernmentScreen.NOT_CASH_GAIN_INFO` | `"Buying paper back for less than it is carried at books a gain, and for " + "...` | The not-cash gain step's tooltip: the gain on paper bought back, booked against what it was carried at, paid by nobody. |
| 1325 | `GovernmentScreen.CUSTODY_GAIN_INFO` | `"The city's own paper in an estate nobody came for comes to the city, and wha...` | The gain (loss) on the city's own paper come to it unclaimed (UX10): what its line and its row say of it. |
| 1330 | `GovernmentScreen.NOT_CASH_CUSTODY_INFO` | `"The city's own paper that came to it unclaimed is taken off what it owes, an...` | ...and the bridge's step for it. |
| 1334 | `GovernmentScreen.NOT_CASH_UPLIFT_INFO` | `"A linked bond's principal follows the price index, and the budget " + "charg...` | The not-cash uplift step's tooltip (CD5): the indexation of the linked bonds, charged to the budget and paid in the bond's last month. |
| 1341 | `GovernmentScreen.RETIRED_GAIN_INFO` | `"Paper bought back before it falls due is booked at what it was carried " + "...` | The gain (loss) on debt retired: the line under the budget's operating lines, and what is in the balance. |
| 1602 | `GovernmentScreen.ECONOMY_INFO` | `"A year of revenue against a year of output is the only honest way to " + "co...` | P8: why a month against a year. |
| 1609 | `GovernmentScreen.NO_YEAR` | `"There is no output recorded yet, so nothing here can be put in " + "proporti...` | P7: no month of output yet. |
| 1698 | `GovernmentScreen.LIST_COLUMNS` | `{ 100, 60, 70 }` | The column heads' widths: a month, of the budget, of GDP. |
| 1701 | `GovernmentScreen.TAX_COLUMNS` | `{ 100, 60, 70, 64 }` | ...and Revenue's, with a tax's rate after its share of GDP (UX20, mockup 10). |
| 1704 | `GovernmentScreen.LIST_DOOR` | `96` | ...and the door's at the end of a row: "set it ›", "Land office ›". |
| 2068 | `GovernmentScreen.FUND_INFO` | `String.format("The withdrawal dial's share of everything the city's fund hold...` | P20: the fund's transfer. |
| 2416 | `GovernmentScreen.CLAIMS_INFO` | `"A gains tax is struck when paper is sold and paid when the cash is there: wh...` | What the claims fold says of itself. |
| 2536 | `GovernmentScreen.PRINCIPAL_INFO` | `"Not on the list above, and deliberately: repaying principal is not " + "spen...` | P27: principal is not spending. |
| 2541 | `GovernmentScreen.TERM_INFO` | `"A term loan pays its coupon every month and the whole face at the end, so th...` | P28: term loans. |
| 2546 | `GovernmentScreen.SERIAL_INFO` | `"Serial bonds amortise - a slice of principal falls due every anniversary, so...` | P29: serial bonds. |
| 2550 | `GovernmentScreen.FLOATING_INFO` | `"A floating-rate note pays the policy rate of the month plus a margin fixed a...` | Floating-rate notes (CD5, spec-city-debt.md 2.4). |
| 2556 | `GovernmentScreen.LINKED_INFO` | `"An inflation-linked bond pays a real coupon on a principal that follows the ...` | Inflation-linked bonds (CD5, spec-city-debt.md 2.5). |
| 2562 | `GovernmentScreen.NOTES_INFO` | `"A note pays no coupon.The lender's return is the discount, taken out of the ...` | P31: notes. |
| 2568 | `GovernmentScreen.COUPON_INFO` | `"The coupons on the budget are struck from what the city actually paid over a...` | P30: the coupon and the budget disagreeing. |
| 2747 | `GovernmentScreen.BOTH_DEFICIT_INFO` | `"Both run at a deficit on purpose.What the deficit buys is on the " + "Servic...` | P32, as it is true: both cost the city more than they charge. |
| 2751 | `GovernmentScreen.NOT_BOTH_INFO` | `"Care and the schools are meant to run at a deficit: what it buys is on the "...` | ...and when one does not (B16: fees with no bill). |
| 2794 | `GovernmentScreen.PENSIONS_INFO` | `"It is pay-as-you-go: this month's workers pay this month's pensioners, so " ...` | P33: pay-as-you-go. |

## Fields (state)

| line | field | says |
|---:|---|---|
| 48 | `final UserInterface ui` | The window this screen draws into: its game, its root, its clearMenu(). |
| 53 | `final Kept.Pool pool` | The nodes this screen made at its last draw, handed back to it at the next (KP6; study UP4, docs/studies/spec-screens-in-place.md). |
| 103 | `String govPage` |  |
| 112 | `final java.util.Set<String> open` | What is standing open - a line's payers, a "details" fold, a bridge column's "N more" - by key. |
| 115 | `private String scrollTarget` | Where the page is to be scrolled to once it is drawn: a line's key, BRIDGE or BALANCE; null for the top. |
| 118 | `final java.util.Map<String, Node> targets` | The nodes a door on this tab can scroll to, by the same keys, as the page draws them. |
| 121 | `javafx.scene.control.ScrollPane body` | The page's scroller: the wide page's, or the panel's (GovernmentPanel). |
| 124 | `private final GovernmentPanel panel` | The tab as the panel draws it (UX10). |
| 817 | `final SankeyPane.Camera flowCamera` | Where the month's flow is looked at from: the clock's redraw never moves it. |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 45 | 2754 | **type** `final class GovernmentScreen` | The government tab: where the city's money came from and went, the road from what it EARNED through the budget's SURPLUS to what the cash BANKED, who pays every line and where each is decided, what the city owes and h... |
| 50 | 1 | `GovernmentScreen(UserInterface ui)` |  |
| 56 | 3 | `void forget()` | Every node is made new at the next draw: another city opened (UserInterface.anotherCity()). |

### THE GOVERNMENT. (lines 60-290)

| line | len | member | says |
|---:|---:|---|---|
| 142 | 10 | `void open(String page, String line)` | The tab opened on one of its pages (0.7.31): at its top, or with `line` - a budget line's name on Revenue or Spending, which opens it and scrolls to it, or BRIDGE or BALANCE on the Overview - in view. |
| 154 | 1 | `static String lineKey(String page, String line)` | A line's key on its page: what its open state and its scroll target are kept under. |
| 156 | 16 | `void showGovernmentMenu()` |  |
| 179 | 37 | `void drawPage()` | The page itself, put in the window through setPage(): what keepMenu runs as a kept draw from the pool, and what KeptBench runs kept and built new for KeptCheck - the page `govPage` names under its frame. |
| 218 | 3 | `private void toTop()` | The page on show scrolled to its top: a page opened is drawn from the top, and another page is a scope of its own with a scroller of its own, which opens there; but the page opened may be the one already on show, whos... |
| 226 | 27 | `private void frameOver(VBox frame, VBox page)` | The fixed frame over a scrolling page, at the page's width, the page as tall as what is left under the frame as laid out (SectorScreen's, 0.7.30). |
| 255 | 11 | `void scrollTo(Node target)` | Scroll the page to a node on it (InfrastructureScreen's). |
| 268 | 4 | `void showOnOverview(String target)` | The Overview's bridge or balance in view: scrolled to where it is, or the Overview opened on it. |
| 285 | 5 | `HBox head()` | The head: "Government" with the money blue's swatch, and at its right the two doors every page has - the taxes, on Policy, and the revenue and the surplus over the years, in City History. |

### THE FIVE FIGURES (0.7.31; four until then) (lines 291-430)

| line | len | member | says |
|---:|---:|---|---|
| 304 | 1 | **type** `record Kpi(String label, String value, String note, String tone, String where, String brief)` | One of the five figures, worked out without drawing it: its label, its figure, its note, its colour, where its click goes, and its note in the panel. |
| 307 | 35 | `List<Kpi> kpis(NationalAccounts na, List<CityNeeds.Need> all)` | The five figures (pure: the probe reads them as the strip shows them). |
| 344 | 8 | `Runnable[] kpiDoors()` | Where each of the five figures goes. |
| 353 | 16 | `HBox vitals(EconomyManager em, NationalAccounts na, List<CityNeeds.Need> all)` |  |
| 371 | 26 | `void withSpark(VBox cell, String series)` | A limit cell with a year of a History series as a sparkline at the right of its figure, and its change on last month under the note (ServicesScreen.kpiCell()'s shape). |
| 399 | 13 | `String change(String series)` | A money series' change on last month, from its last two points in History: "▲ $1.4M on last month"; null with fewer than two. |
| 414 | 4 | `static CityNeeds.Need need(List<CityNeeds.Need> all, CityNeeds.Kind kind)` | NEEDS YOU's row of a kind - the one judge of it - or null when it is not measured. |
| 420 | 4 | `static int needLevel(List<CityNeeds.Need> all, CityNeeds.Kind kind)` | ...its level: 0 green, 1 amber, 2 red, -1 not measured. |
| 426 | 4 | `static String needTone(List<CityNeeds.Need> all, CityNeeds.Kind kind, String none)` | ...and its colour, or `none` when it is not measured. |

### the screen's own pieces (lines 431-469)

| line | len | member | says |
|---:|---:|---|---|
| 434 | 4 | `static String m(double thousands)` | Money with a true minus (B15: tightMoney() writes a hyphen, signedTight() a minus, and both stood on one page). |
| 440 | 1 | `static String s(double thousands)` | Money signed, as a movement: "+$1.2M", "−$3.5M", "$0". |

### the month and the year, said once (UX10) (lines 470-671)

| line | len | member | says |
|---:|---:|---|---|
| 482 | 11 | **type** `record Budget(double revenue, double spending, double balance, double retiredGain, double exchangeGain, dou...` | The budget as every headline of the tab reads it: a month's figures, the last twelve months', and the year of output they are shares of. |
| 485 | 1 | `double kept()` _(in GovernmentScreen.Budget)_ | What the two bars leave: what came in less what was paid out, before the gains the balance carries. |
| 487 | 1 | `double ofGdp(double month)` _(in GovernmentScreen.Budget)_ | A month's amount as a share of a year's output, at the month's own rate; not a number with no output. |
| 489 | 1 | `double yearOfGdp(double year)` _(in GovernmentScreen.Budget)_ | A year's amount as a share of it. |
| 491 | 1 | `boolean disagree()` _(in GovernmentScreen.Budget)_ | Whether the month ran one way and the last twelve months the other. |
| 495 | 7 | `Budget budget(NationalAccounts na)` | This month's budget, and the last twelve months' once History has them. |
| 508 | 5 | `static String balanceTone(Budget b, List<CityNeeds.Need> all)` | The balance's colour: NEEDS YOU's THE BUDGET row's where it warns; green only for a surplus in a year that was not a deficit; else the headings' ink. |
| 515 | 1 | `static String share(double of)` | A share of a year's output, to two decimals: "4.61%", or a dash with no year to compare. |
| 518 | 1 | `static String shareShort(double of)` | ...and to one, as a headline writes it. |
| 521 | 4 | `static String yearLine(Budget b, NationalAccounts na, double year)` | The last twelve months of a figure as the headlines' second line says them, or null before History has them. |
| 527 | 3 | `static String monthShare(Budget b, NationalAccounts na, double month)` | A month's share in a headline: "21.6% of annual GDP at this month's rate". |
| 537 | 6 | `boolean trailing(List<String> keys)` | Whether History has TRAILING_MONTHS months of every one of these series (and there is one). |
| 545 | 7 | `double yearOf(double monthly, List<String> keys)` | A line's year: the sum of its series' last TRAILING_MONTHS months where trailing(), the month × 12 where not. |
| 572 | 8 | `double spendingYear(double monthly)` | ...what was paid out: what came in less the balance, plus the gain on debt retired that the balance carries (NationalAccounts.getBalance() is revenue less expenses plus that gain) - their trailing years, or the month ... |
| 582 | 1 | `static String minus(String figure)` | A formatted figure's hyphen as a minus (B15). |
| 585 | 7 | `static Label words(String text, double size, String tone)` | Words that wrap, at a size, in a colour. |
| 594 | 6 | `static Label figure(String text, double size, String tone)` | A figure that is never cut, at a size, in a colour. |
| 602 | 9 | `static HBox caption(String text, String info)` | A picture's caption: a few words in capitals, with an (i) after them when `info` is not null. |
| 613 | 14 | `static HBox cardHead(String svg, String colour, String name, String info, Node door)` | A card's head: its icon in a square tinted in its colour, its name, its (i), and a door at its right (each of the last two may be null). |
| 629 | 8 | `static VBox card(Node...rows)` | A card on Build's ground: RAISED, radius 8, a 1 px edge, padding 14. |
| 639 | 12 | `static HBox cardLine(String label, String value, String tone)` | A line of a card: words at the left, wrapping, and a figure at the right. |
| 653 | 5 | `static HBox cardLine(String label, String value, String tone, String info)` | ...with an (i) after its words. |
| 660 | 3 | `static HBox noteLine(String shown, String whole, double wide)` | A muted line with its whole behind an (i), wrapping at `wide`. |
| 665 | 6 | `static VBox column(Node...rows)` | A statement column, for a fold or an opened line: the old rows at their old width (D14). |

### the doors (D15) (lines 672-787)

| line | len | member | says |
|---:|---:|---|---|
| 675 | 7 | `void openPolicy(String area, String page)` | Policy, on one of its areas and pages, at its top (SectorScreen.openPolicy()'s). |
| 684 | 6 | `void openFinances(String area, String page)` | Finances, on one of its subjects and pages. |
| 696 | 27 | `static String[] policyPlace(String line)` | Where a budget line is decided (0.7.31, the spec's D15), as Policy's {area, page} - each a page in PolicyScreen's own lists - or null for a line no dial on Policy sets. |
| 725 | 1 | **type** `record Door(String words, Runnable go)` | A budget line's door: its words and where it goes - a dial on Policy, or the screen the line is decided on; null for none. |
| 727 | 27 | `Door doorOf(String line)` |  |
| 756 | 31 | `static String iconOf(String line)` | Each budget line's icon (the spec's section 6): every one an icon the rail and Build already draw. |

### THE OVERVIEW (0.7.31) (lines 788-813)

| line | len | member | says |
|---:|---:|---|---|
| 798 | 15 | `void overviewPage(VBox page, EconomyManager em, NationalAccounts na, List<CityNeeds.Need> all)` |  |

### UX20: the head, the alarm and the month as a flow (mockups 9 and 14) (lines 814-1076)

| line | len | member | says |
|---:|---:|---|---|
| 824 | 12 | `static HBox flowKey(String colour, String text)` | A key to a colour: a swatch and its words, a scope by the colour so the clock's redraw hands it back. |
| 838 | 13 | `static HBox titled(String svg, String colour, String title, String right)` | A section's head with its pictogram, its words and a figure at the right. |
| 857 | 61 | `VBox headCard(NationalAccounts na, List<CityNeeds.Need> all)` | THE BUDGET, THIS MONTH (UX20, mockup 9): the month's result as the head, in NEEDS YOU's colour, what came in and what went out in the money tones, what the two leave and the gains the balance carries; and beside it th... |
| 923 | 14 | `Node withoutCard(NationalAccounts na)` | ...and what the surplus leans on: the month's result without the lines that are not tax (GovernmentView.withoutNonTax(): the taxes less all that was paid out), the lines named, a door to Revenue where they stand apart... |
| 942 | 24 | `HBox wealthScale(GovernmentView view)` | Where the government stands on one scale from broke to hoarding (UX20, mockup 9): the five bands GovernmentView names, the one it is in lit in its verdict's colour and the rest dimmed; null before a comparable year of... |
| 971 | 44 | `VBox countsLine(List<Anchor> anchors, List<List<BridgeStep>> steps)` | EARNED, the budget and BANKED in one line with the steps between (UX20, mockup 9): three tiles, and under them the three largest steps of the bridge (Game.getEarnedToBudget() and the cash's) as chips, the rest counted. |
| 1021 | 17 | `VBox flowCard(NationalAccounts na)` | THE MONTH, AS A FLOW (UX20, mockups 9 and 14; Jerus, 12-02: "diagrams like sankey diagrams"): GovernmentFlow's Sankey, every band a BudgetLines figure, in place of the two rings; each node its pictogram (iconOf for a ... |
| 1040 | 3 | `private void flowDoor(String door)` | A node of the flow opens its row: the door names the page and the line (GovernmentFlow.door()). |
| 1045 | 8 | `static String flowIcon(Sankey.Node n)` | A node's pictogram: the lines' own (iconOf), what was taken in the government's, the gains and the result the treasury's. |
| 1058 | 12 | `VBox centralLine()` | The central bank, in one line (UX20; the box went to the Bank, UX19C): what the city owes it against its ceiling, the arrears if any, and the door to the Bank's central bank page. |
| 1072 | 4 | `boolean showsCentralBank()` | Whether the Overview has a central bank's line: the city owes it, has ever been advanced anything by it, or has arrears. |

### government wealth (GV1) (lines 1077-1188)

| line | len | member | says |
|---:|---:|---|---|
| 1080 | 25 | `VBox wealthCard()` | The government's net financial wealth and three existing doors for returning it; every amount comes from the pure view. |
| 1107 | 29 | `VBox waysBack(GovernmentView view, boolean narrow)` | The three doors that return wealth, each with what it would return a month. |
| 1138 | 7 | `static Region spring()` | A gap that takes the room left in a row. |
| 1147 | 6 | `static String wealthWords(GovernmentView view)` | A full year's comparable wealth, or the reason the ratio cannot yet be measured. |
| 1155 | 8 | `static String wealthColour(GovernmentView.Band band)` | Both too little and too much wealth call for attention; no band is drawn before a comparable year exists. |
| 1165 | 23 | `Region wealthAdvice(String key, boolean narrow, String text, String monthly, String action, Runnable go, String info)` | One kept advice row, with an illustrative monthly amount and a door only while that action is available. |

### the rings and the balance (lines 1189-1199)

### the books (CD3) (lines 1200-1283)

| line | len | member | says |
|---:|---:|---|---|
| 1207 | 6 | `static Node retiredGainLine(NationalAccounts na, double wide)` | The gain (below nothing, a loss) on debt retired as a muted line with its (i), or null at nothing: the balance takes it and the lines above it do not (NationalAccounts.getRetiredGain()), so a month it is not zero the ... |
| 1219 | 6 | `static Node debtExchangeLine(NationalAccounts na, double wide)` | CD7: the exchange gain (loss) on the city's foreign-currency paper as a muted line with its (i), or null at nothing: the balance takes it (NationalAccounts.getDebtExchangeGain()) and the lines above it do not, so a mo... |
| 1227 | 6 | `static Node custodyGainLine(NationalAccounts na, double wide)` | UX10: the gain (loss) on the city's own paper among what came to it unclaimed, as a muted line with its (i), or null at nothing: the third of the gains in the balance and not in the two bars. |
| 1235 | 12 | `static Node retiredGainRow(NationalAccounts na)` | ...and as a row under the Spending page's total, its own line below the operating lines: the words, an (i), the figure on the right. |
| 1249 | 12 | `static Node debtExchangeRow(NationalAccounts na)` | CD7: ...and the same exchange gain (loss) as a row under the Spending page's total, beside the retired gain's. |
| 1263 | 12 | `static Node custodyGainRow(NationalAccounts na)` | UX10: ...and the gain (loss) on the city's own paper come to it, the third such row. |
| 1277 | 6 | `static void place(Region r, double x, double w, double h)` | A region held at a size, at x along a plain Pane (which sizes its children to their preferred size). |

### from EARNED to BANKED (lines 1284-1310)

| line | len | member | says |
|---:|---:|---|---|
| 1287 | 14 | `static String bridgeInfo()` | The bridge card's (i): P2, rewritten, and P3. |

### the books (CD3) (lines 1311-1598)

| line | len | member | says |
|---:|---:|---|---|
| 1347 | 6 | `static String debtExchangeInfo()` | CD7: the exchange gain (loss) on the city's foreign-currency paper: the line under the budget's operating lines, and what is in the balance. |
| 1355 | 4 | `static String notCashExchangeInfo()` | CD7: the exchange step's tooltip: the D$'s move on the dollar paper, booked in the budget, paid by nobody. |
| 1367 | 50 | `VBox bridgeCard(NationalAccounts na)` | FROM EARNED TO BANKED: three tiles - the header's figure, the budget, the cash - and the steps between each pair, every one a model figure by name (Game.getEarnedToBudget() and its residual; the bridge's raised and re... |
| 1419 | 13 | `List<BridgeStep> earnedSteps()` | The steps from EARNED to the budget: Game.getEarnedToBudget() a line each, and what they leave - today's dials. |
| 1434 | 35 | `List<BridgeStep> cashSteps()` | The steps from the budget to the cash: paper raised and repaid, the journal's lines in the player's words, and what is not accounted for. |
| 1471 | 9 | `BridgeStep mostly(double balance)` | The biggest step from the budget to the cash, when the cash moved more by those steps than by the budget (P4's alert, as a chip) - or null. |
| 1482 | 12 | `static String journalIcon(String label)` | A journal line's icon, by the words TreasuryJournal records it in. |
| 1496 | 12 | `Runnable journalDoor(String label)` | ...and where it is decided (the spec's section 4): reserves on Trade, the fund on Finances, the bank's shares on Bank, the central bank on Policy, repairs and salvage on Build's construction page, fares on Infrastruct... |
| 1516 | 45 | `VBox treasuryStatement()` | The treasury's month as the old page said it, in the fold: opened with, closed with, grew or fell by; the budget, the paper and every journal line with what was not accounted for; and the change. |
| 1563 | 10 | `static Node outsideRows(NationalAccounts na)` | CD7: the rows under the Spending page's total that the balance carries and the total does not: the retired gain's, the exchange gain's and, since UX10, the one on its own paper come to it; null at none. |
| 1578 | 6 | `VBox subsidiesSpendDetail(double total, String colour)` | The Subsidies line, opened (R3b): what the city paid to keep its sectors alive (Game.getTotalSubsidyPaid()) and the labs' share of a find's purse (Game.getPrizePaid(), TreasuryLine.PRIZES), which the books strike in t... |
| 1586 | 12 | `static int moved(javafx.scene.layout.GridPane grid, int row, String label, double amount, boolean under)` | One row of the fold's grid: a movement, signed, and a zero written as one. |

### against the economy (lines 1599-1663)

| line | len | member | says |
|---:|---:|---|---|
| 1622 | 41 | `VBox economyCard(NationalAccounts na)` | AGAINST THE ECONOMY: what was taken in, paid out and kept or short - the surplus or deficit - and the care and schools staff's wages, as bars on one scale of per cent of a year's GDP - a month and a year in their tool... |

### THE TWO LISTS (0.7.31: ranked bars). (lines 1664-1904)

| line | len | member | says |
|---:|---:|---|---|
| 1680 | 3 | `static List<String> revenueNames()` | Revenue's line names: BudgetLines' (UX20), the one list the rows, the flow and the head read. |
| 1684 | 3 | `List<Double> revenueAmounts(NationalAccounts na)` |  |
| 1689 | 3 | `static List<String> spendingNames()` | Spending's line names: BudgetLines' (the lines' history is in its class comment: repairs came back in 0.7.102, A15). |
| 1693 | 3 | `List<Double> spendingAmounts(NationalAccounts na)` |  |
| 1707 | 4 | `String scaledYearInfo(NationalAccounts na)` | P19, on the "of GDP" head while the year is scaled up. |
| 1712 | 107 | `void listPage(VBox page, String pageName, String verb, List<String> names, List<Double> amounts, double total, NationalAccounts...` |  |
| 1821 | 9 | `private VBox rankedList(String key, List<RankRow> rows, double total, boolean narrow, double[] columns)` | One list of ranked rows, the panel's two-line rows or Wide's bars, every row findable for the doors that scroll to it. |
| 1832 | 14 | `String rateOf(String line)` | A tax's rate as its dial states it (TaxPolicy's getters, a share of the base), or nothing for a levy that is not a share (a duty a litre, a dues multiple, a gains inclusion). |
| 1848 | 8 | `static Label totalCell(String text, int column, boolean narrow)` | One of the total row's three figures, in the list's own column (UX10: its shares were on no row): the amount, all of the budget, and its share of GDP - what the headline says. |
| 1858 | 3 | `HBox listHead(NationalAccounts na)` | The column heads over a list, in the rows' own columns; the "of GDP" head carries P19 while the year is scaled. |
| 1863 | 41 | `HBox listHead(NationalAccounts na, boolean rate)` | ...and with the rate's head after them, over Revenue's taxes (UX20). |

### who pays what (lines 1905-2125)

| line | len | member | says |
|---:|---:|---|---|
| 1908 | 1 | `double statementWide()` | How wide an opened line's panel is: a statement's width, or what the panel leaves it. |
| 1911 | 1 | **type** `record Payer(String who, double amount, String rate)` | One payer inside an opened line. |
| 1918 | 18 | `VBox payers(String caption, String note, List<Payer> who, double total, String colour)` | A line opened (0.7.31): its payers as one bar - the row's colour at two strengths, alternating - then a payer row each, and the old note behind the (i) on the panel's first line. |
| 1938 | 8 | `String colourOf(String line, List<String> names, List<Double> amounts)` | A line's colour as the list draws it: the money tone its rank takes, blue in and orange out (UX20); the grey rest for a line with nothing. |
| 1948 | 17 | `VBox businessTaxDetail(double total, String colour)` | Business tax, by the companies that pay it - every sector, and the bank. |
| 1967 | 13 | `VBox salesTaxDetail(double total, String colour)` | Sales tax, by the sector that remitted it. |
| 1982 | 13 | `VBox wageTaxDetail(double total, String colour)` | Wage tax, by the pay tier that earned the wages. |
| 1997 | 11 | `VBox contributionsDetail(double total, String colour)` | Pension contributions, by the tier that paid them. |
| 2010 | 20 | `VBox propertyTaxDetail(double total, String colour)` | Property tax, by the sector it is assessed on. |
| 2032 | 17 | `VBox healthFeeDetail(double total, String colour)` | Healthcare fees, by the kind of care that charged them - and the burials and cremations, which charge with no care bill of their own. |
| 2051 | 15 | `VBox schoolFeeDetail(double total, String colour)` | School fees, by the course. |
| 2075 | 15 | `VBox fundTransferDetail()` | THE TRANSFER FROM THE CITY'S FUND (0.7.14), opened from its line: due, paid and short this month, and the fund it is struck on. |
| 2092 | 8 | `static String insuranceInfo()` | P21: the mortgage insurance. |
| 2109 | 16 | `VBox mortgageInsuranceDetail()` | THE CITY'S MORTGAGE INSURANCE (0.7.11), opened from either of its two lines: the premiums taken this month and what they were on, what the insurance paid the bank, and the book over the city's life - does the city mak... |

### what it spends (lines 2126-2165)

| line | len | member | says |
|---:|---:|---|---|
| 2129 | 17 | `VBox healthSpendDetail(double total, String colour)` | Healthcare spending, by the kind of care it is spent on. |
| 2148 | 17 | `VBox educationSpendDetail(double total, String colour)` | Education spending, by the school it is spent on. |

### WHAT THE DEBT COSTS, BY THE PAPER IT IS OWED ON (lines 2166-2386)

| line | len | member | says |
|---:|---:|---|---|
| 2207 | 3 | **type** `record PaperKind(String name, int count, double principal, double coupon, String note, double discount, int...` | One kind of paper, totalled: its pieces, principal (face), the coupons it pays next month in cash (a linker's uplift not among them: DebtManager.getUpliftDueNextMonth()), the discounts it was sold at, and the soonest ... |
| 2211 | 31 | `java.util.List<PaperKind> paperKinds()` |  |
| 2243 | 3 | `static PaperKind kind(String name, double[] t, String note)` |  |
| 2248 | 6 | `PaperKind paperKind(String name)` | One kind's row, or an empty one. |
| 2256 | 13 | `String interestInfo(double repaid)` | P24: interest is the only part of debt service that is an expense. |
| 2276 | 37 | `VBox debtServiceDetail(double total, String colour)` | The interest line, opened into the paper it is charged on. |
| 2320 | 15 | `VBox foodAssistanceDetail(double total, String colour)` | Food assistance, by who it was paid to (0.7.45): each kind of household's vouchers at the last sale (HouseholdBalance.foodAssistanceByRow()), which add to the treasury's line - not the households' own books, which car... |
| 2340 | 8 | `VBox researchSpendDetail(double total, String colour)` | The research line, opened (R3b): the bill the accounts book is the pay of the posts the grants bought (already in the households' wages, which count a post as the job it is) and the laboratories' other costs (EconomyM... |
| 2350 | 11 | `VBox pensionDetail(double total, String colour)` | Pensions, and who they go to. |
| 2370 | 16 | `VBox landSpendDetail(double total, String colour)` | The land line, opened (0.7.6): the land office is paid in US dollars, and the budget carries it at what it cost in local money on the day - paid by converting cash, or out of the vault with no cash moving at all (the ... |

### REVENUE AND SPENDING (0.7.31) (lines 2387-2532)

| line | len | member | says |
|---:|---:|---|---|
| 2391 | 23 | `void revenuePage(VBox page, EconomyManager em, NationalAccounts na)` |  |
| 2421 | 1 | **type** `private record Claim(String words, double amount)` | One line of the claims fold: its words and its figure. |
| 2429 | 23 | `Node claimsFold(NationalAccounts na)` | The gains tax and the unclaimed property the city is owed or holds, as a fold with a row a figure (UX10), or null with nothing owed or held. |
| 2453 | 42 | `void spendingPage(VBox page, EconomyManager em, NationalAccounts na, List<CityNeeds.Need> all)` |  |
| 2501 | 18 | `Node pensionAlarm(EconomyManager em, List<CityNeeds.Need> all)` | PENSIONS, as an alarm (UX20, mockup 10): the share the contributions paid and what came out of general revenue, shown when the model says the scheme is paid wholly from revenue (nothing contributed against a bill) or ... |
| 2521 | 11 | `HBox infrastructureLine(EconomyManager em)` | What the roads, the transit and the ports cost the city all together, EconomyManager.getInfrastructureNet() (the figure Infrastructure's Books read), as a line with a door to Infrastructure's first page (its Books tab... |

### the three cards (lines 2533-2798)

| line | len | member | says |
|---:|---:|---|---|
| 2583 | 55 | `VBox debtCard(NationalAccounts na, double spending)` | THE DEBT: the principal by paper as one bar in the maturity ladder's three steps, what is owed and what it costs a month (since CD3 the interest on the city's paper: the coupons and the discount wearing off), a line a... |
| 2644 | 15 | `VBox debtCost(NationalAccounts na)` | What the debt costs a month, as a statement (UX20, mockup 10): the coupons paid in cash and the discount (or premium) wearing off, which come to the budget's interest line (NationalAccounts.getInterestExpense() is bot... |
| 2661 | 42 | `List<String[]> debtLines(NationalAccounts na)` | THE DEBT card's lines, {words, (i)} each, the first the total with no (i) (pure: the probe reads them). |
| 2709 | 36 | `Node debtGrid(double spending)` | S6's grid: pieces, owed (face), carried (CD3), interest a month (the effective interest), of spending - plain figures. |
| 2764 | 11 | `VBox servicesCard(EconomyManager em)` | THE SERVICES THAT CHARGE: care and the schools, each a bar of its fees against its bill and one line - what the fees cover and the net cost, or what they ran over by, or that there was no bill. |
| 2777 | 6 | `static String serviceWords(String name, double bill, double fees, double net)` | One service's words: what its fees cover and its net cost, what they ran over by, or that there was no bill (B3, B16). |
| 2785 | 7 | `static VBox serviceLine(String name, double bill, double fees, double net)` | One service: its fees against its bill as a bar, and its words. |

