# KeptCheck.java - 15,476 lines · 422 methods · 51 constants · harnesses

`ham/citybuildersim/KeptCheck.java` - generated 2026-12-16 by CodeMap; line numbers are as of that run.

> The People page kept between redraws (study UP4, docs/studies/spec-screens-in-place.md): each
> month's redraw run over last month's nodes ends exactly where a page built new would, and costs
> a fraction of it.
> 
> WHY THIS EXISTS. A kept page (ui.Kept) runs the screen's own drawing code every month over the
> nodes it made the month before. What can go wrong is what a node carries from one month into the
> next: a value set under a condition that no longer holds, a list added to, a listener added
> twice, a picture told only half its new figures. None of it shows on the month it is written;
> all of it shows as a page that is not the page the city would draw. So this draws the page both
> ways at every month of a played stretch and compares them - every node's words, style, the
> values code set, handlers, tooltip and place, and at some months every pixel. What it costs is
> KeptTimingCheck's since FS4, so that this harness is correctness alone (its sections 5, 10, 13, 20,
> 24, 28, 32, 39, 43, 52, 68, 81 and 90 are there, under their numbers, on this harness's city).
> 
> It needs the JavaFX toolkit but no window: the page is laid out on a scene of its own
> (ui.KeptBench). Where the toolkit cannot start (the cloud has no display) it says so in one line
> and exits 0.
> 
> What it has to prove (FS5: the detailed premises live beside their sections and in their assertion labels):
> 
> The kept law is common to every page: the same top nodes, no allocation on an unchanged draw,
> HANDED_BACK of the nodes drawn again, and equality to a page built new. The signature includes
> words, styles, values, handlers, tooltips and layout. Pixels use SHADE_LEVELS and SHADED_SHARE.
> A deliberately spoiled figure must differ, and the following kept redraw must repair it.
> Choices exercise folds, views, controls and model actions; opened folds must add to the page.
> Controls keep the same node and the player's typed or dragged value until release commits it.
> Hover looks persist under a still pointer and clear when it leaves; tooltips keep their identity.
> KBP1 blocks and KRT1 layout differences are traced with the model and clock held still:
> recurring faults stay hard, and permitted nonrepeating readings are printed and counted.
> 
> Sections (each method gives its fixture and each assertion gives the complete law):
>   1-4. People: retention, signatures, pictures and reshaping.
>   6-9. Chrome: header and rail retention, signatures, pictures and changing screens.
>  11-12. The header and the three panels kept and equal to freshly built panels.
>  14-19. City History: kept pages, signatures, pictures, charts, controls and changing views; 14b (UX23-C) the big
>         chart's picker, open and searched, kept across a month.
>  21-23. Infrastructure: kept pages, equality and reshaping.
>  25-27. Services: kept pages, equality and reshaping.
>  29-31. Land: kept pages, equality and reshaping.
>  33-34. Land's shortfall pages and controls keep the player's hand.
>  35-38. Build: kept pages, equality, pictures and changing choices on caused building states.
>  40-42. Construction: kept pages, equality and reshaping, with works deliberately on site.
>  44-45. Build's refused orders, funding pages and held controls.
>  46-49. Sectors: kept pages, signatures, pictures and reshaping of the businesses and statements.
>  50-51. Industry pictures retain identity, repaint only changed figures, and count up by speed.
>  53-54. Sectors' controls and hover; the clock redraws the screen shown.
>  55-57. Bank: kept pages, signatures, pictures, statements, folds and views, wide and in the panel; KBP1 traced held still.
>  58-60. Finances: kept pages, equality and choices; the fixture books every kind of paper.
>  61-63. Fund: kept pages, equality, portfolios, lots, tickets, search and activity.
>         A new lot settles through the book; its page and both reviews are watched past settlement.
>  64-67. Money pictures, count-up, held boxes, hover and tooltips.
>  69-71. Government: kept pages, equality, folds, lines and policy doors.
>  72-74. Trade: kept pages, equality, nations, folds, controls and the currency warning's bound; in the panel too (UX12).
>  75-77. Policy: kept pages, equality and all choices, with a zone caused when needed.
>  78-80. Policy's held dials, Trade's count-up, and the three screens' hover and tooltip identity.
>  82-84. Household money: kept pages, pictures, signatures, cells, folds and views.
>  85-87. Rankings: kept pages, pictures, signatures and every choice; the read awaits its worker.
>  88-89. The clock never rebuilds a rail screen; Household money and Rankings keep hover and tooltips.
>  91. Door cards set their hand style once per draw, whole.
>  92-93. Unchanged pages set no property twice; real show methods retain their page and pool.
> ... (19 more lines in the source)

**Uses:** [KeptBench](KeptBench.md) (1065), [Game](Game.md) (263), [ResearchView](ResearchView.md) (114), [Sectors](Sectors.md) (79), [Money](Money.md) (64), [FundView](FundView.md) (62), [FundLedger](FundLedger.md) (59), [Auction](Auction.md) (56), [Debt](Debt.md) (49), [CorporateBond](CorporateBond.md) (34), [BuildAdvice](BuildAdvice.md) (30), [ResearchViewCheck](ResearchViewCheck.md) (28), [DecisionLog](DecisionLog.md) (22), [BuildingsTemplate](BuildingsTemplate.md) (21), [TreasuryFund](TreasuryFund.md) (21), [Equity](Equity.md) (21), [OrderBook](OrderBook.md) (21), [ForeignAccounts](ForeignAccounts.md) (20), [Where](Where.md) (20), [ResearchCatalog](ResearchCatalog.md) (19), [GameFiles](GameFiles.md) (18), [GovernmentView](GovernmentView.md) (18), [KeptScrollReading](KeptScrollReading.md) (17), [DebtManager](DebtManager.md) (16), [Notice](Notice.md) (15), [Alerts](Alerts.md) (15), [SectorFlow](SectorFlow.md) (14), [Bank](Bank.md) (13), [Exchange](Exchange.md) (13), [CityCalendar](CityCalendar.md) (12)... and 93 more

**Used by (14):** [ChartFitCheck](ChartFitCheck.md), [KeptBondMarket](KeptBondMarket.md), [KeptPaperFixture](KeptPaperFixture.md), [KeptTimingCheck](KeptTimingCheck.md), [MapCheck](MapCheck.md), [MoneyPagesCheck](MoneyPagesCheck.md), [MoneyWordsCheck](MoneyWordsCheck.md), [NewUnitCheck](NewUnitCheck.md), [ResearchViewCheck](ResearchViewCheck.md), [SankeyCheck](SankeyCheck.md), [SankeyPaneSections](SankeyPaneSections.md), [SectorPictureCheck](SectorPictureCheck.md), [StepsCheck](StepsCheck.md), [ToastCheck](ToastCheck.md)

## Sections

| line | section |
|---:|---|
| 1259 | INFRASTRUCTURE, SERVICES AND THE LAND OFFICE (KP2), sections 21 to 35: each page kept, shown as a page |
| 2001 | UX20 (H-A2): People's and Household money's new pages, kept across a month |
| 2259 | · KAN1: GSS1's caused rows restated by the words in view, at middle and foot alike |
| 3323 | FB12: the landmass table reached and kept (KP2b-N) |
| 3740 | BUILD AND THE CONSTRUCTION PAGE (KP3), sections 36 to 46: each page kept, shown as a page built new shows it, |
| 4540 | SECTORS (KP4), sections 47 to 54: the list and a business's five pages, each page drawn kept from the screen's pool and |
| 4622 | THE RESEARCH SCREENS ON THE SECTORS AND BUILD TABS (R5, slice B2): sections 96 and 97 |
| 5677 | THE MONEY SCREENS (KP5), sections 55 to 68: the Bank tab, the Finances tab and the city's fund, each page drawn kept ... |
| 5901 | · The Bank's choice and the central bank (CBK1) |
| 6161 | · Finances |
| 6963 | · the city's fund |
| 8282 | · the pictures (64) |
| 9013 | · the count-up (65) |
| 9239 | · the boxes (66) |
| 9403 | · the hover (67) and the cost (68) |
| 9465 | GOVERNMENT, TRADE & THE WORLD AND POLICY (KP6), sections 69 to 81: the three screens KP6 keeps, each page drawn kept ... |
| 10112 | · Trade |
| 10532 | · Policy |
| 10802 | · the controls (78) |
| 11263 | · the count-up (79) |
| 11554 | · the hover (80) and the cost (81) |
| 11704 | POLICY > RESEARCH'S OVERVIEW AND FUNDING (R3b, slice B), sections 99 to 101: the two pages, the hub's Research card, ... |
| 12342 | THE RESEARCH AREA (R5, slice B1), section 95: the Found page kept, and what City History's flags and the stacking of ... |
| 12633 | HOUSEHOLD MONEY AND THE RANKINGS TAB (KP7), sections 82 to 90: the last two screens on the rail kept - each page draw... |
| 12953 | · a slider greyed while held (91) |
| 13060 | THE KEPT SCREENS' COST SWEEP (KP2b), section 92: a style, a text, a graphic, a padding or a width set again on a node... |
| 13458 | THE DRAWER'S BAR, THE CONSTRUCTION TAB AND THE SPEED'S READING (UP7): sections 94 and 98 |
| 14351 | Section 115 (HO5): the households' homes, kept - THEIR HOMES on Household money (its four figures, its stage rows and... |
| 14542 | UX21 S8a, sections 108 to 112: the pages the batch redrew, kept - Sectors' three tabs, a sector's The month and Inves... |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 125 | `KeptCheck.CITY_MONTHS` | `600` | The months the city is played to before the page is watched: a city with a history, households of every shape, a full ladder. |
| 128 | `KeptCheck.MONTHS` | `25` | The months watched, kept against new: two years and a month, so a January and a year's turn are among them. |
| 131 | `KeptCheck.QUIET` | `new PrintStream(OutputStream.nullOutputStream())` | Where a month's log goes while month() runs it: nowhere. |
| 214 | `KeptCheck.SHADE_LEVELS` | `64` | The most a pixel of the kept page may differ from the new page's, in any channel, out of 255: the edge of a small shape a kept picture moved to another place on the page is shaded by the renderer's cached outline a le... |
| 217 | `KeptCheck.SHADED_SHARE` | `0.001` | ...and at most this share of the page's pixels may differ at all (114 and 110 of 2.8 million measured). |
| 260 | `KeptCheck.CHROME_SCREENS` | `{ "showPopulationInfoMenu", "showLandMenu", "showSectorMenu", "showBankMenu",...` | The screens the chrome is shown on, one a month: the tab lit on the rail follows, and the last is a game menu (no clock, no rail). |
| 736 | `KeptCheck.TICKED` | `"unemployment"` | The first of these lines picked and not in the preset the page opens on: a line to tick and untick. |
| 1265 | `KeptCheck.HANDED_BACK` | `0.9` | The share of a page's nodes a month's redraw hands back, at least: nine in ten (the People page's rule). |
| 1268 | `KeptCheck.KP6_HANDED_BACK` | `.75` | Main's floor for changing content; REV-FS5: a nonrepeating block is still subject to a hard retention law. |
| 1314 | `KeptCheck.HELD_STILL` | `2` | How many times a difference is looked at again with the model and the clock held still before it is a kept fault (KRT1). |
| 1526 | `KeptCheck.BLOCKS_TRACED` | `3` | The months a block a redraw made new is traced in (KBP1), at the most each section: what it made and what it dropped, in words. |
| 1875 | `KeptCheck.UX21_INFRA_HAND_ON` | `6, UX21_SECTORS_HAND_ON = 19, UX21_PANEL_HAND_ON = 78` | The months UX21's pages hand the city on short of the pages they redrew: Infrastructure's four modes play 6 fewer than its five pages did (the Books page's PICTURE_MONTHS), and Sectors' three pages of a business 19 fe... |
| 1889 | `KeptCheck.SERVICES_FOLDS` | `{ { "Health/Overview", "health:sick" }, { "Health/General care", "health:gene...` | The folds each page of Services has, by "system/page" (a page not named has none; the books sheets are drawn whole), as UX20 left them: Health's pages each the statement and the fee fold, the schools' ladder as a tabl... |
| 2004 | `KeptCheck.UX20_MONTHS` | `4` | Months each UX20 sequence below is held through: enough for a figure to move and for a page to be handed back more than once. |
| 2262 | `KeptCheck.GSS1_HEAD_PX` | `9` | How much taller a fixture makes the head over a page's scroller, as a figure's note that wraps to another line makes it (Lending wide, 4 px at PW8's month 7384). |
| 2586 | `KeptCheck.CLAIMS_TITLE` | `"gains tax and unclaimed property: owed and held, not revenue"` | The claims fold's title on Revenue (GovernmentScreen.claimsFold()). |
| 3746 | `KeptCheck.SITE_ROWS` | `6` | The rows the Sites tab and the timeline are kept at while Build and the construction page are watched: a site each. |
| 3749 | `KeptCheck.SITE_ORDER` | `{ "Gravel Road", "Walk-in Clinic", "Paved Road", "Bus Network", "Elementary S...` | What is ordered, in turn, to put a site on: the cheap, quick works first. |
| 4096 | `KeptCheck.FUNDING_SHORT_BY` | `4` | How many times over the funding page's run is short of what the market lends: each offer's bids reach at most this part of the gap (KBF1). |
| 4228 | `KeptCheck.RANKINGS_WORKER` | `"rankings-saved-cities"` | The name of the Rankings tab's one thread for the saved cities (RankingsScreen's WORKER). |
| 4548 | `KeptCheck.PICTURE_MONTHS` | `6` | The months the pictures are watched through (section 50): each month a repaint or not, and a page built new beside it. |
| 4554 | `KeptCheck.NOT_PLAIN` | `java.util.Set.of(Sectors.RETAIL, Sectors.RESTAURANTS, Sectors.LUXURY_RETAIL, ...` | The keys a plain business is not taken from: the shops, the kitchens, the counters, the landlords, the haulier and the fuel's two. |
| 4627 | `KeptCheck.R5_MONTHS` | `6` | The months each of the research sections plays on its page, kept over last month's nodes against a page built new. |
| 5363 | `KeptCheck.SWING_STEPS` | `3` | How many of its printed steps the swing moves the business's net income by each month (KS2): past a rounding with room to spare. |
| 5705 | `KeptCheck.BANK_FOLDS` | `{ { "Profit", "profit:statement", "Interest earned", "Fees", "Provisions for ...` | What the Bank's folds hold, by page: the fold's key, then the lines a player opens inside it (each a key the page's own bookLine opens by). |
| 6164 | `KeptCheck.PAPER` | `{ { "Note", "12", "" }, { "Float", "5", "" }, { "Serial", "10", "" }, { "Term...` | The paper the money sections sell, one of each kind the Borrow page offers (and a callable bond too): {kind, term, "callable" or ""}. |
| 6172 | `KeptCheck.SELL_ORDER` | `{ 4, 0, 1, 2, 3, 5 }` | The order sellPaper sells PAPER in: the 20-year bond first, the piece that falls due last, which sections 64, 66 and 67 draw for dozens of months, then the rest as PAPER has them. |
| 6447 | `KeptCheck.IN_THE_PANEL` | `2` | How many of the book's kinds of line, and of the market's bonds, are opened in the panel: the ones that run longest. |
| 6996 | `KeptCheck.SETTLED_WATCH` | `3` | The months a lot the let-go month settled is watched through in 63: its page and its two reviews, a month landing after each. |
| 7000 | `KeptCheck.FUND_PAY_IN_ISSUES` | `200` | What 61 pays into a fund that holds nothing, in the city's smallest bond issues: a fund with something to buy whatever the treasury holds (FS5). |
| 7003 | `KeptCheck.FUND_HELD_DUES` | `3` | How many months of the fund's transfer its cash is kept over while 63's choices are watched: the transfer is paid from cash, and nothing is sold for it (KF63). |
| 7801 | `KeptCheck.SHOW_MORE_PRESSES` | `2, SHOW_MORE_MONTHS = 3` | The Show more presses and then the months section 63 watches the longest issuer's expanded search over (RES3). |
| 8133 | `KeptCheck.DOWN_LOTS` | `40` | The lots of the sector in default section 63 writes down in a month: more than the fund's page shows at once, as the nightly's city had (31 to 70 a month). |
| 8309 | `KeptCheck.MOST_TO_PAY` | `{ "98.5", "101.5" }` | The most to pay typed on Close it now in the odd months of the watch, by turns (Spot's month hand). |
| 8312 | `KeptCheck.LADDER_MONTHS` | `(b, m) -> { if(m % 2 = = 1) b.financesTyped(2, MOST_TO_PAY [ m / 2 % 2 ]); }` | Close it now's month hand: the most to pay typed in the odd months, left in the even (the ladder's offers can stand still for months). |
| 8322 | `KeptCheck.PAPER_LASTS` | `60` | The months a piece of paper 66's boxes and 67's book row are drawn on must still run: 66 lands a dozen months, 67 fewer. |
| 8325 | `KeptCheck.PRICED_CLOSES` | `2` | The month-closes of prices a line's page needs before it draws its PathChart (FinancesScreen.linePage(): two points make a line). |
| 8510 | `KeptCheck.DESK_KINDS` | `java.util.Set.of("CurveChart", "DeskCurve", "DeskBars", "PathChart", "Buyback...` | The kinds of picture the bond desk draws, from the curve and the book (WG1-R). |
| 9482 | `KeptCheck.TRADE_FOLDS_THAT_ADD` | `java.util.Set.of("month:ledger", "reserves:eight")` | The folds the Trade sections open that have to add to their page in any city that trades: the month's ledger and the eight moneys over the years. |
| 9706 | `KeptCheck.PIN_CITY_MONTHS` | `12` | The most months the empty-book city is played, before it prices a GDP and a tax revenue, a few. |
| 9709 | `KeptCheck.PIN_BISECTED_TO` | `4` | The overdraft the market's pin is bisected to, in dollars: a few. |
| 9712 | `KeptCheck.PINNED_BAND` | `"The Treasury bill rate has reached its ceiling."` | The words of the band the ledger's pin raises (FinancesScreen.alertBands). |
| 10260 | `KeptCheck.TRADE_FOLDS_IN_PANEL` | `java.util.Set.of("goods:all", "band:all", "partners:all", "partners:goods")` | The Trade folds the panel draws: where the wide page folds a table or a chart, the panel has the door to the wide page (UX12). |
| 10543 | `KeptCheck.DIALS` | `KeptBench.CENTRAL_DIALS` | The central bank's The dials page (UX22): where the policy rate, the target, how strictly and the currency's reform are set. |
| 12546 | `KeptCheck.CLOCK_MONTHS` | `3` | The months landed, each followed by the clock's redraw, on every screen in section 88. |
| 13113 | `KeptCheck.PAPER_WAIT_MONTHS` | `CapitalFlows.PANIC_MONTHS + 6` | The months section 92 waits, at most, for a market that will take a piece: a world panic's length (PANIC_MONTHS) and half a year. |
| 13351 | `KeptCheck.RANKINGS_READ_GUARD_MS` | `600_000` | How long a read of the saved cities is waited on before it is called hung (KRW1, FS5, the study's FS1-C): ten minutes, ten times the minute it had to land in. |
| 13463 | `KeptCheck.SITE_COUNTS` | `{ 0, 1, 3 }` | The sites a state puts the city in: none, one (the tab says "1 site"), three (it says "3 sites"). |
| 14041 | `KeptCheck.KEPT_HEAP_SHARE` | `.75` | A full KeptCheck's objects leave at least a quarter of its suite heap for the next pages (KP2c): the live heap after release, less the render targets the software renderer keeps on it (FS5, GB5's star 5: the box's Mon... |
| 14357 | `KeptCheck.FAMILIES_CARDS` | `"THE FAMILIES' CARDS", FAMILIES_MORTGAGES = "THE FAMILIES' MORTGAGES"` | Lending's two cards of the families, by their titles (BankScreen.cardBookCard(), mortgageBookCard()). |
| 14887 | `KeptCheck.BOOKS_MONTHS` | `3` | The months section 113 steps a page that has to stay the same node through: three, the brief's least. |

## Fields (state)

| line | field | says |
|---:|---|---|
| 110 | `static int fails` |  |
| 143 | `static Runnable afterMonth` | What is done after every month played, with the log off, while a fixture has to be held through the months (KP3: the city's sites); null for nothing. |
| 1279 | `long kept, again` |  |
| 1280 | `int redraws, quiet, madeMost` |  |
| 1281 | `private long last` |  |
| 1317 | `static int heldReadings` | The differences that did not repeat held still, with their content the same: a reading, printed, not failed (KRT1). |
| 1321 | `final String directory` |  |
| 1322 | `String phase` |  |
| 1323 | `int month, look` |  |
| 1324 | `long population` |  |
| 1325 | `boolean disabled` |  |
| 1328 | `private static HealthcareCapture healthcareCapture` | FX-only scope; never holds signatures, Game or Nodes. |
| 1533 | `static int blocks, blocksRepeated, blockReadings, sectionBlocks` | The redraws that made a block (more than a tenth of what they drew again), how many of them made a node again drawn unchanged, held still (KBP1), and how many a choice's month made that did not: the month's content, r... |
| 2568 | `static int ux20ToggleChanges` |  |
| 3752 | `private static int siteTurn` |  |
| 7006 | `static int fundShortMonths` | The months, since fundHeld() began, that the fund's cash stood under FUND_HELD_DUES months' transfer after its top-up (WG1-R: none may). |
| 7125 | `final Map<String, FundShare> shares` |  |
| 7126 | `final Map<String, Double> purchased` |  |
| 7127 | `final List<String> buys` |  |
| 7128 | `final FundLedger.Activity handBond` |  |
| 7129 | `double handBondPaid` |  |
| 7130 | `boolean handBondClosed, handBondFilled` |  |
| 7131 | `long sequence` |  |
| 7132 | `int openRows, month` |  |
| 7133 | `final long openingBuys` |  |
| 7134 | `boolean covered` |  |
| 8698 | `final KeptBench bench` |  |
| 8699 | `final java.lang.reflect.Constructor<?> constructor` |  |
| 8700 | `final java.lang.reflect.Method set, host, passes` |  |
| 8701 | `final Pane kept, root` |  |
| 8702 | `double width` |  |
| 9472 | `static int checks` | The assertions made so far, for the count a stretch of the KP6 sections reports. |
| 10867 | `String none, reading0, dragged, kept, differs, dropped, firstHeard` |  |
| 10868 | `boolean sameReading, sameBar, heldPressed, heldStill, heldAfter, same, tray, trayGone, stagedMid, saysDragg...` |  |
| 10869 | `int heardText, heardStyle, control, arrowsBefore, arrowsDragged, arrowsMid` |  |
| 10871 | `final List<Double> takes` | What the thumb's rate would take over the city's, in dollars, each month the thumb was held through (the profit tax's dial alone). |
| 10872 | `double shown, valueNow, thumb, cityAt, cityMid, cityAfter, cityBack, step, min` |  |
| 10873 | `Double stagedAt` |  |
| 10875 | `int epochAt` | The money's epoch at the press, and whether a reform of it landed under the hand (CUR1: the release lets go, as every draft does). |
| 10876 | `boolean reformed` |  |
| 10880 | `static boolean reformUnderHand` | Whether the next held dial has a reform of the city's money armed for the month that lands under the hand (REV-CUR1 delta 4, 6). |
| 12957 | `String none, differs, dropped, reading` |  |
| 12958 | `boolean heldPressed, heldGreyed, changingGreyed, sameBar, heldAfter` |  |
| 12959 | `double value, want, back, city` |  |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 108 | 15369 | **type** `public class KeptCheck` | The People page kept between redraws (study UP4, docs/studies/spec-screens-in-place.md): each month's redraw run over last month's nodes ends exactly where a page built new would, and costs a fraction of it. |
| 112 | 5 | `static void check(String label, boolean ok)` |  |
| 119 | 4 | `static void check(String label, boolean ok, String found)` | The same, with what was found printed under a failure (R3b, sections 99 to 101). |
| 133 | 5 | `static<T> T fx(Callable<T> c) throws Exception` |  |
| 140 | 1 | `static String startJavaFx()` | The toolkit started, or why not (then this harness has nothing to run on): the one start, FollowBench's (GB5). |
| 146 | 10 | `static void month(Game g)` | A month, as the clock runs it, its log kept off this harness's output. |
| 158 | 9 | `static<T> T quietly(Callable<T> call) throws Exception` | A call made with the game's narration kept off this harness's output (a purchase tells the log what it bought). |
| 169 | 28 | `static String firstDifference(List<String> kept, List<String> fresh)` | The first line where two signatures part, or null when they are the same. |
| 199 | 6 | `static void png(int[] px, java.nio.file.Path to) throws java.io.IOException` | A snapshot (width, height, then ARGB) written as a PNG, for -Dkeptcheck.out=DIR: the two pages a pixel check found apart. |
| 220 | 10 | `static boolean alike(int[] a, int[] b)` | Whether two snapshots are the same picture: the same size, no pixel past SHADE_LEVELS, few past none. |
| 232 | 16 | `static String pixelDifference(int[] a, int[] b)` | Where two snapshots part: their sizes, or how many pixels differ and the box round them. |
| 249 | 3 | `static String clip(String s)` |  |
| 253 | 5 | `static double median(List<Double> v)` |  |
| 264 | 228 | `static void chrome(Game g, KeptBench bench) throws Exception` | Sections 6 to 10 (UP2): real refreshHeader/refreshTabRail, kept and fresh on their own scenes. |
| 494 | 10 | `static void panelStates(KeptBench bench, int at)` | The panels' states, month by month: the city panel's mode, and which of its sections are open. |
| 509 | 193 | `static void panels(Game g, KeptBench bench) throws Exception` | Sections 11 to 13: the city panel and the construction panel kept (UP2, slice 2b), each on a scene of its own, beside the header and the rail of 6 to 10. |
| 705 | 3 | **type** `interface Hand` | A hand on City History's choices: what it does to the bench, and why it cannot be shown (null when it can). |
| 706 | 1 | `String on(KeptBench bench) throws Exception` _(in KeptCheck.Hand)_ |  |
| 716 | 13 | **type** `record Choice(String name, Hand hand, boolean opens, boolean acts, Hand baseline)` | One choice that reshapes the page: its name and the hand that makes it; `opens` for a fold opened, which has to add to the page (KP2); `acts` for a choice that makes the model act (KP3: automatic building turned on or... |
| 717 | 3 | `Choice(String name, Hand hand, boolean opens, boolean acts)` _(in KeptCheck.Choice)_ |  |
| 721 | 3 | `Choice(String name, Hand hand, boolean opens)` _(in KeptCheck.Choice)_ |  |
| 725 | 3 | `Choice(String name, Hand hand)` _(in KeptCheck.Choice)_ |  |
| 731 | 3 | `static Choice acting(String name, Hand hand)` | A choice that makes the model act (see Choice.acts). |
| 742 | 322 | `static void history(Game g, KeptBench bench) throws Exception` | Sections 14 to 20: City History kept (KP1). |
| 1066 | 7 | `private static boolean landUntil(Game g, java.util.function.BooleanSupplier moved)` | Months landed until the figure has moved (at most twelve): whether it did. |
| 1075 | 3 | `private static String nullIfOffered(String refusal, String what)` | The choice's refusal, as the premise it could not meet, or null when the chart is offered. |
| 1080 | 77 | `static void crosshair(Game g, KeptBench bench) throws Exception` | Section 18: ChartModel owns the window; kept charts retain the crosshair and hovered legend chip that fresh detachment clears. |
| 1159 | 99 | `static void countUp(Game g, KeptBench bench) throws Exception` | Section 19: real People/History show methods count up paused or through COUNT_UP_TOP, and set figures immediately above it. |

### INFRASTRUCTURE, SERVICES AND THE LAND OFFICE (KP2), sections 21 to 35: each page kept, shown as a page (lines 1259-2000)

| line | len | member | says |
|---:|---:|---|---|
| 1278 | 34 | **type** `static final class Redraws` | Kept's rule as a share, the same on any city (FS4): a redraw hands back HANDED_BACK of the nodes it draws again, that is of the smaller of the last draw and this one, summed over the redraws watched. |
| 1284 | 3 | `Redraws(long first)` _(in KeptCheck.Redraws)_ | From a first draw of `first` nodes. |
| 1289 | 9 | `void add(int made, int handed)` _(in KeptCheck.Redraws)_ | One redraw: the nodes it made and the nodes it handed back. |
| 1300 | 3 | `boolean holds(double share)` _(in KeptCheck.Redraws)_ | Whether the redraws handed back `share` of what they drew again, or more. |
| 1304 | 3 | `String counts()` _(in KeptCheck.Redraws)_ |  |
| 1308 | 3 | `String quietLine()` _(in KeptCheck.Redraws)_ |  |
| 1320 | 8 | **type** `private static final class HealthcareCapture` | WHY (FS5): clipped Healthcare reports lost the leaf; observe existing pairs without another UI operation. |
| 1326 | 1 | `HealthcareCapture(String directory)` _(in KeptCheck.HealthcareCapture)_ |  |
| 1330 | 11 | `private static String observedAgainstNewHeld(Game g, KeptBench bench, KeptBench.Page page, boolean pixels, HealthcareCapture ca...` | FX-only scope; never holds signatures, Game or Nodes. |
| 1342 | 5 | `private static Object healthcareField(Object owner, String name) throws ReflectiveOperationException` |  |
| 1348 | 3 | `private static String healthcareDimensions(javafx.scene.Node node)` |  |
| 1353 | 86 | `private static void captureHealthcarePair(KeptBench bench, List<String> kept, List<String> fresh)` | After restore only: local JSON data contains strings/primitives and the two existing string lists, never Nodes. |
| 1441 | 5 | `static List<String> unplaced(List<String> lines)` | A signature line without where layout put it: its class, words, style, values, handlers and tooltip (KRT1). |
| 1452 | 3 | `static String againstNewHeld(KeptBench bench, KeptBench.Page page, boolean pixels) throws Exception` | FS4/KRT1: compare kept and fresh signatures/pixels, retrying layout-only differences HELD_STILL times. |
| 1457 | 38 | `static String againstNewHeld(KeptBench bench, KeptBench.Page page, boolean pixels, Runnable readHeld) throws Exception` | Read the held page after its existing settle, before a fresh draw can affect it (KAN1). |
| 1497 | 3 | `static String againstNew(KeptBench bench, KeptBench.Page page) throws Exception` | The page as it stands (drawn kept, and laid out) against the same page built new: the first difference, or null. |
| 1507 | 17 | `static String againstNew(KeptBench bench, KeptBench.Page page, boolean pixels) throws Exception` | ...and, for a page with pictures painted on canvases, which no signature holds (KP7, the Rankings table), the canvases' pixels too: the signature's difference first, else the canvases' (no pixel more than SHADE_LEVELS... |
| 1536 | 9 | `static List<String> wordsOf(java.util.Collection<javafx.scene.Node> nodes, int most)` | The words of these nodes (a Labeled's text, a Text's), sorted, the first `most` of them: what a block a month made or dropped said (KBP1). |
| 1550 | 18 | `static boolean blockHeldStill(KeptBench bench, KeptBench.Page page, java.util.Set<javafx.scene.Node> before, int made, long dra...` | FS5/KBP1: redraw a new block unchanged. |
| 1573 | 49 | `static void pageKeptCaused(Game g, KeptBench bench, KeptBench.Page page, int n) throws Exception` | The common kept law: same top nodes, no unchanged allocation, HANDED_BACK of what each month draws again. |
| 1624 | 17 | **type** `record RateRead(double points, boolean pinned)` | One reading of the city's rate against the top of the curve, in points (rate less ceiling), and whether the ledger calls it pinned (KBQ1). |
| 1625 | 3 | `static RateRead of(DebtManager ledger)` _(in KeptCheck.RateRead)_ |  |
| 1629 | 3 | `public String toString()` _(in KeptCheck.RateRead)_ |  |
| 1634 | 6 | `static String all(List<RateRead> reads)` _(in KeptCheck.RateRead)_ | The readings a draw's bands were read on, each, or "not read" when it read none. |
| 1643 | 11 | `static String unchangedDrawReceipt(KeptBench bench, KeptBench.Page page, java.util.Set<javafx.scene.Node> before, RateRead rate...` | KBQ1's receipt: what a draw of an unchanged page made and dropped (the words), and the rate before it, at each reading of the bands, and after it. |
| 1656 | 71 | `static void pageShows(Game g, KeptBench bench, KeptBench.Page page, int n) throws Exception` | Section n: the kept page shows what the page built new shows, month after month, to the pixel at three months, and a figure made wrong is seen and set right. |
| 1733 | 3 | `static void pageReshapedCaused(Game g, KeptBench bench, KeptBench.Page page, int n, List<Choice> choices) throws Exception` | Each choice and its following month equal a page built new; opened folds add to it. |
| 1738 | 3 | `static void pageReshapedCaused(Game g, KeptBench bench, KeptBench.Page page, int n, List<Choice> choices, boolean pixels) throw...` | ...and, with `pixels`, each redraw's picture against the page built new's as well (KP7: the Rankings table is painted, and no signature holds it). |
| 1742 | 86 | `private static void pageReshapedCaused(Game g, KeptBench bench, KeptBench.Page page, int n, List<Choice> choices, boolean pixel...` |  |
| 1830 | 3 | `static Choice choice(String name, Hand hand)` | A choice with no side effect on the model: a hand that changes the screen's state only. |
| 1835 | 9 | `static String ensureTransit(Game g) throws Exception` | Transit built from the model's own types: a Bus Network ordered if the city has none, a month played; what it found. |
| 1846 | 19 | `static void infrastructure(Game g, KeptBench bench) throws Exception` | Sections 21 to 24: Infrastructure kept. |
| 1878 | 5 | `static void handOn(Game g, int months, String block) throws Exception` | The months a redrawn block hands the city on short, played (quietly, as every section plays one) so the next block starts where it was tuned. |
| 1898 | 23 | `static void services(Game g, KeptBench bench) throws Exception` | Sections 25 to 28: Services kept, every system's every sub-page and every fold on it. |
| 1926 | 74 | `static void cityInThePanel(Game g, KeptBench bench) throws Exception` | Sections 21, 25, 29, 33 and 82 in the panel (UX9): People, Household money, Services, Infrastructure and the land office drawn in their panel form month after month, reshaped, and drawn wide and back: each redraw equa... |

### UX20 (H-A2): People's and Household money's new pages, kept across a month (lines 2001-2258)

| line | len | member | says |
|---:|---:|---|---|
| 2014 | 25 | `static void ux20Kept(Game g, KeptBench bench) throws Exception` | UX20's guard (docs/queue/UX20.md, "The guard"): what the redone People and Household money pages hand back across a month, in the panel and Wide, each as an object that is the same before and after (a kept node is one... |
| 2041 | 22 | `static void ux20ServicesKept(Game g, KeptBench bench) throws Exception` | UX20's guard for Services' four systems in the panel and in Wide (ux20Services), run after every other section: it plays about two hundred months. |
| 2069 | 22 | `static void ux20GovernmentKept(Game g, KeptBench bench) throws Exception` | UX20's guard for Government's three pages and Sectors' The economy in the panel and in Wide (ux20Government, H-K2, docs/queue/UX20.md "The guard"), run beside H-K1's ux20ServicesKept and before it: each page held acro... |
| 2093 | 22 | `static void ux20Government(Game g, KeptBench bench, String form, boolean panel) throws Exception` | Government's three pages and Sectors' The economy in one form: each held across a month (ux20Held), the Overview's flow (ux20Flow), the rolling year (ux20Chart). |
| 2119 | 3 | `static void ux20GovernmentDraw(KeptBench bench) throws Exception` | Government's real month redraw, including keepMenu's pixel hold on this bench's scene. |
| 2125 | 3 | `static void bankDraw(KeptBench bench)` | The Bank's real month redraw, keepMenu's hold on this bench's scene, as ux20GovernmentDraw has Government's (GSS1): drawKept(Page) draws the page alone with no hold, so Lending at its foot measured a bare ScrollPane, ... |
| 2130 | 17 | `static void realDraw(KeptBench bench, Runnable show)` | A tab's real show method run with the window's scene set to the bench's, so keepMenu's hold of the page's places is on this scene. |
| 2148 | 3 | `static void economyDraw(KeptBench bench, KeptBench.Page page)` |  |
| 2152 | 3 | `static void householdDraw(KeptBench bench, KeptBench.Page page)` |  |
| 2157 | 31 | `static void monthlyRouteProof(Game g) throws Exception` | The monthly checks must use the same hold as these real pages, including later layout growth. |
| 2192 | 60 | `static void governmentPlaceProof() throws Exception` | Cause the original row/height transition, with the empty-lines sentence still wrapped. |
| 2253 | 5 | `private static void governmentPlaceNodes(javafx.scene.Node node, List<javafx.scene.Node> nodes)` |  |

### KAN1: GSS1's caused rows restated by the words in view, at middle and foot alike (lines 2259-3322)

| line | len | member | says |
|---:|---:|---|---|
| 2271 | 137 | `static void footPlaceProof() throws Exception` | GSS1's caused coverage of KeptCheck's three scroll reds (Government in the panel, Spending, at months 5898 and 7117; Lending wide at 7384), through the real show paths. |
| 2410 | 5 | `static javafx.scene.Node footRow(javafx.scene.Node content)` | The Revenue page's Business tax row (its label), or null when the page has none. |
| 2417 | 3 | `static double footTop(javafx.scene.Node content, javafx.scene.Node n)` | A node's top in its scroller's content, in px. |
| 2422 | 48 | `static void kan1Pictures(String revision) throws Exception` | Native laptop pictures of the two requested pages, one scratch city and one JVM per revision. |
| 2471 | 9 | `static void kan1Picture(javafx.scene.Scene scene, Path file) throws Exception` |  |
| 2482 | 8 | `static javafx.scene.layout.Region footHead(javafx.scene.control.ScrollPane scroll)` | The node over a scroller in the box that lays the two out, a page's head: the child before the scroller's branch, or null. |
| 2492 | 12 | `static void footSettle(javafx.scene.Parent root) throws Exception` | The page laid out as a frame's pulses would lay it out, four times over (governmentPlaceProof's). |
| 2506 | 10 | `static javafx.scene.Parent footTravel(javafx.scene.control.ScrollPane scroll, double travel) throws Exception` | The page's scene made again at the height that leaves its scroller `travel` px to scroll (governmentPlaceProof's way), and laid out. |
| 2518 | 39 | `static void governmentFoldBandProof() throws Exception` | KGF1's caused coverage: a wealth fold arrives and leaves in both forms, shut and open. |
| 2559 | 8 | `static void governmentBand(Game g, double years, GovernmentView.Band expected, String label)` | Use the model's wealth/revenue reads and band constants, with its explicit fixture treasury setter. |
| 2570 | 1 | **type** `record Ux20Toggle(javafx.scene.control.Labeled node, boolean open)` |  |
| 2571 | 1 | **type** `record Ux20Toggles(Map<String, Ux20Toggle> byTitle, boolean unique, int count)` |  |
| 2574 | 10 | `static Ux20Toggles ux20Toggles(KeptBench bench)` | foldToggles supplies only "details <arrow> <title>"; the title is independent of order, arrow and Node identity. |
| 2593 | 10 | `static boolean claimsDue(Game g)` | Whether the accounts owe or hold anything the claims fold reads, from the accounts themselves: the month's gains tax struck, collected, outstanding, written off or set off, and the custody's paper, its losses and gain... |
| 2609 | 118 | `static void ux20Held(Game g, KeptBench bench, KeptBench.Page page, String name, java.util.function.BiConsumer<KeptBench, Boolea...` | One page held across a month, as ux20ServicesPage holds a page of Services (the page read by KeptBench.shownParts() and shownScroller()): its folds and lines shut and, where `folds` puts them (true for open, false for... |
| 2732 | 47 | `static void ux20Flow(Game g, KeptBench bench, KeptBench.Page page, String name) throws Exception` | The Overview's month as a flow (GovernmentScreen.flowCard), in either form: its card and SankeyPane the same nodes after every month, the zoom and pan put by hand held by a redraw and by every month, and the page equa... |
| 2781 | 27 | `static void ux20Chart(Game g, KeptBench bench, KeptBench.Page page, String name, boolean panel) throws Exception` | The rolling year of The economy: wide, the one TimeChart the page holds is the same chart after every month; in the panel the page holds none (a line and a door in its place). |
| 2815 | 23 | `static void ux20Services(Game g, KeptBench bench, String form, boolean panel) throws Exception` | UX20's guard for Services' four systems (H-K1, docs/queue/UX20.md "The guard"), in the panel and in Wide: the strip's four tabs, every page of Health (five), Education (three), Utilities (three) and Safety (one) with ... |
| 2840 | 72 | `static void ux20Tabs(Game g, KeptBench bench, KeptBench.Page services, String form) throws Exception` | The four system tabs: each one's chip, name, worst figure and dot the same node after a month, the figure the new month's words and the dot its verdict. |
| 2914 | 7 | `static void ux20SafetyCells(Crime crime, boolean open)` | Rounded figures can hold for months. |
| 2926 | 78 | `static void ux20ServicesPage(Game g, KeptBench bench, KeptBench.Page services, String form, String area, String page, int[] scr...` | One page of a system, held across a month with its folds shut and (where it has folds) open: its parts the same nodes, its scroller and place, its fold toggles, and the page equal to one built new. |
| 3006 | 3 | `static double offset(javafx.scene.control.ScrollPane sc)` | How far a scroller is scrolled, in pixels: its place by the room it has to move in (a place kept when the page grows is the same pixels, not the same share). |
| 3011 | 3 | `static double farthest(javafx.scene.control.ScrollPane sc)` | The farthest a scroller can be scrolled, in pixels. |
| 3016 | 36 | `static void ux20AfterSchool(Game g, KeptBench bench, KeptBench.Page services, String form) throws Exception` | After school's switch of the adult's working life: each stage put, lit, held across a month with its two chips the same buttons, the page equal to one built new. |
| 3054 | 46 | `static void ux20People(Game g, KeptBench bench, String form) throws Exception` | People: the head card, each alarm row and the six groups are the same nodes after a month's redraw. |
| 3102 | 69 | `static void ux20Matrix(Game g, KeptBench bench, String form) throws Exception` | Household money's matrix: its cells the same nodes after a month with the new month's figures, and its switch where it was put. |
| 3173 | 44 | `static void ux20Books(Game g, KeptBench bench, String form) throws Exception` | An open household's books and a tier's: the card, the flow's SankeyPane and its camera, the switch of the halves and the statement's lines, kept across a month (Wide; in the panel they dock beside it, HHS1, and sectio... |
| 3219 | 103 | `static void ux20Book(Game g, KeptBench bench, KeptBench.Page money, String form, String what, String key) throws Exception` | One open books (a cell's or a tier's, by its key) across months: its flow half, then its statement half, then back to the flow. |

### FB12: the landmass table reached and kept (KP2b-N) (lines 3323-3739)

| line | len | member | says |
|---:|---:|---|---|
| 3326 | 6 | `static List<String> landmassWords(javafx.scene.Node node)` | Labels under a node, in the order the table puts them in its cells. |
| 3334 | 8 | `static List<javafx.scene.Node> landmassNodes(javafx.scene.Node node)` | Every authored node of the grid, omitting a control's toolkit-owned skin. |
| 3347 | 5 | `static javafx.scene.layout.VBox landmassGrid(KeptBench bench)` | The actual page's landmasses box (UX21 S7b: the table became a card a landmass, its heading over them), identified by the model's own title: the column whose first node says LandmassView.TABLE_TITLE and whose next is ... |
| 3354 | 11 | `static boolean landmassCells(javafx.scene.layout.VBox box, Game game)` | The box's actual cards against the model's rows (a card each, in the rows' order: name, "N dry", Free, Ports, Linked); an absent box cannot pass. |
| 3367 | 56 | `static void landmassTable() throws Exception` | An Earth scratch city causes the missing table: owning a second landmass, then more of that same island. |
| 3425 | 48 | `static void land(Game g, KeptBench bench) throws Exception` | Sections 29 to 33: the land office kept - its sides, places, count, fold and way of paying, a plot bought, the funding page and the page for when the city fell short. |
| 3481 | 9 | `static String buyTheBestOffer(Game g, KeptBench b) throws Exception` | The best offer bought through the bench (KeptBench.landBuy(), a row's Buy), the city first given the least that pays for it where it cannot (FC2): the played city reaches this section at month 1043 in a slump of its o... |
| 3492 | 132 | `static void controls(Game g, KeptBench bench) throws Exception` | Section 34: Transit fare holds node/thumb/reading/ladder through a month, commits on release, follows external changes; History filter retains text/caret/focus. |
| 3626 | 102 | `static void hover(Game g, KeptBench bench) throws Exception` | Section 35: the hover kept. |
| 3730 | 9 | `private static void hoverLine(java.util.Map<String, Boolean> found, String where, String kind, String result)` | One hover result: printed, counted as found when the page had the node, and a check that it held. |

### BUILD AND THE CONSTRUCTION PAGE (KP3), sections 36 to 46: each page kept, shown as a page built new shows it, (lines 3740-4539)

| line | len | member | says |
|---:|---:|---|---|
| 3755 | 12 | `static boolean buyGround(Game g, BuildingsTemplate t, int n) throws Exception` | Ground bought through the model for an order that found none: the cheapest offer that covers the shortfall, the cash it lacks borrowed on Build's bond; whether it was bought. |
| 3769 | 30 | `static String ensureSites(Game g, int rows) throws Exception` | Orders through the model until the city has `rows` sites on (a row each on the Sites tab, a bar each on the timeline): what it did, in a line. |
| 3801 | 9 | `static void keepSites(Game g)` | From now every month played tops the sites up to SITE_ROWS (the fixture holds while the pages are watched), until stopSites(). |
| 3811 | 3 | `static void stopSites()` |  |
| 3816 | 9 | `private static String pickAndType(KeptBench b, KeptBench.Page page, String at, int tile, String count) throws Exception` | A building's tile picked on a Build page and a count typed on its card, the page drawn between them as the click draws it: what went wrong, or null. |
| 3830 | 9 | `static void build(Game g, KeptBench bench) throws Exception` | Build's pages, in the panel they stand in (UX7) and opened wide: the Overview, a city category and a market one with two orders dialled up (so that the order bar shows) and one's card at the foot, kept, as built new, ... |
| 3840 | 119 | `private static void buildPages(Game g, KeptBench bench) throws Exception` |  |
| 3961 | 33 | `static void constructionGaugeProof() throws Exception` | KCP1: a gauge drawn with both marks, then stalled or without foreign crews, is a fresh gauge's whole layout. |
| 3996 | 9 | `static Pane constructionGaugeNode() throws Exception` | The actual private gauge, reached by reflection so this fixture adds no production test API. |
| 4007 | 9 | `static void setConstructionGauge(Pane gauge, double queue, double foreign) throws Exception` | Primitive drawer inputs deliberately cross both hidden branches; the model's calculation is not copied. |
| 4017 | 9 | `static int[] constructionGaugePixels(Pane gauge)` |  |
| 4028 | 66 | `static void construction(Game g, KeptBench bench) throws Exception` | The construction page, with the city's sites on: the Sites tab kept, shown, reshaped by its tabs, a pick and the find box, and costed. |
| 4099 | 118 | `static void stopped(Game g, KeptBench bench) throws Exception` | Section 44: caused buildRunStop, funding and shortfall/cap states (FUNDING_SHORT_BY); arrival and next month equal fresh. |
| 4219 | 7 | `static String bytesOf(java.nio.file.Path file)` | A file's size as the trace prints it: its bytes, or "missing". |
| 4234 | 21 | `static String workerThread(String name)` | A thread by its name, as the trace needs it: its state, its priority, the CPU it has had, the machine's CPU load, the top of its stack and its first frames in the game's own code (which file it reads); or that there i... |
| 4257 | 3 | `static double cpuLoad()` | The machine's CPU load since the last call, 0 to 1, or -1 when the platform will not say (its first call answers 0: call it once to start). |
| 4262 | 6 | `static boolean pageSays(KeptBench bench, String words)` | Whether a label on the page as drawn says these words (its whole text, or the start of it). |
| 4270 | 228 | `static void buildControls(Game g, KeptBench bench) throws Exception` | Section 45: auto-build slider holds/commits; cap-yield and construction-find boxes retain node/text/caret/focus; a count typed refills the order bar in place. |
| 4500 | 39 | `static void buildHover(Game g, KeptBench bench) throws Exception` | Section 46: the hover. |

### SECTORS (KP4), sections 47 to 54: the list and a business's five pages, each page drawn kept from the screen's pool and (lines 4540-4621)

| line | len | member | says |
|---:|---:|---|---|
| 4551 | 1 | **type** `record SectorKinds(String plain, String materials)` | The businesses the Sectors sections take besides the shops, the landlords and Freight: a plain one with a plant standing, and a materials industry with works to draw. |
| 4558 | 11 | `static SectorKinds sectorKinds(Game g)` | The plain business this city has, by the model's own reading of its plants, and the materials industry its works draw: wood products, which ensureWorks() puts up a sawmill for (null when it has none standing). |
| 4575 | 18 | `static String ensureWorks(Game g) throws Exception` | A drawable materials month, with a sawmill supplied through BuildingManager when none stands. |
| 4595 | 8 | `static void arrive(KeptBench bench, KeptBench.Page page) throws Exception` | A page arrived at: back on its home, drawn and laid out, as the bench's other pages are before their sections. |
| 4605 | 6 | `static Hand on(String key, String page, boolean statement)` | The hand that opens a business's page in a view. |
| 4613 | 3 | `static String called(Game g, String key)` | What a business is called on the screen. |
| 4618 | 3 | `static String possessive(String name)` | A name's possessive as the lines say it: "Retail's", "Wood Products'". |

### THE RESEARCH SCREENS ON THE SECTORS AND BUILD TABS (R5, slice B2): sections 96 and 97 (lines 4622-5676)

| line | len | member | says |
|---:|---:|---|---|
| 4630 | 5 | `static int occurrences(String whole, String part)` | How many times `part` is in `whole`. |
| 4637 | 10 | `static void researchScreens(Game g, KeptBench played) throws Exception` | Sections 96/97: Investors equipment and Build NEW in ResearchViewCheck.researchTown() (1900) and the played city without either. |
| 4649 | 124 | `static void researchEquipment(Game g, KeptBench played) throws Exception` | Section 96: equipment cards match model rows/verdicts; binder stays while tractor is unknown, then found card follows search. |
| 4775 | 160 | `static void researchBuild(Game g, KeptBench played) throws Exception` | Section 97: Electric Arc Furnace NEW chip/edge/origin/strip/dots follow seen-month, not model age (find restored to month9); lab purpose and played-city absence. |
| 4937 | 116 | `static void sectors(Game g, KeptBench bench) throws Exception` | Sections 47 to 54: the Sectors tab kept. |
| 5063 | 47 | `static void sectorsWeigh(Game g, KeptBench bench, KeptBench.Page list, String ops) throws Exception` | Section 47: a draw weighs only the buildings it shows weighed (KT2): the list none, opened to its second row or not, a landlord's The month each kind its picture draws (UX25: the picture says what one more would face;... |
| 5112 | 3 | **type** `record Weighed(long weighings, long forecasts)` | The buildings a draw weighs (BuildCard.weighings), and the housing forecasts it builds (HousingMarket.forecasts). |
| 5113 | 1 | `public String toString()` _(in KeptCheck.Weighed)_ |  |
| 5117 | 13 | `static Weighed weighedBy(KeptBench bench, KeptBench.Page page, Hand hand) throws Exception` | What one kept draw of a page weighs, the hand given put on it first. |
| 5132 | 35 | `static void sectorsPictures(Game g, KeptBench bench, String works, String worksName) throws Exception` | Section 50: IndustryPane, LegBar, HousingPane (REU1) and RefineryPicture retain identity/nine-in-ten shapes, repaint only changed views and equal fresh without same-month repaint. |
| 5169 | 74 | `static void picturesKept(Game g, KeptBench bench, KeptBench.Page page, String what, java.util.function.Function<KeptBench, List...` | Picture months: find may remove nodes; paints marks view-driven pictures, not retained bar parts. |
| 5245 | 10 | `static String againstNewAsIs(KeptBench bench, KeptBench.Page page) throws Exception` | The page as it stands with no animation finished first, against the same page built new: the first difference, or null. |
| 5262 | 6 | `private static boolean figuresMoved(String[][] words, boolean business)` | Whether the figures a Sectors page counts have moved between last month and this: on the list its KEPT and some card's, on a business's page the business's KEPT, the one figure there that counts (countingFigures). |
| 5270 | 7 | `private static String stood(String[][] words, boolean business)` | Why no month in twelve moved the figures, by the twelfth month's words: the KEPT watched, last month's and this, and the cards that moved (R1g). |
| 5286 | 3 | `static Runnable businessMoving(Game g, KeptBench bench, String key) throws Exception` | KS2: the plain business's month made to move while 51 is watched, and what puts it back. |
| 5295 | 29 | `static Runnable businessMoving(Game g, KeptBench bench, String key, boolean list) throws Exception` | The swing on `key`, sized on the list's KEPT when `list` (R1g): the list's view waits on the city's total, printed a unit above any one business's when the city is large, and a swing sized on the business's own steps ... |
| 5330 | 10 | `static double swungOffset(Game g, KeptBench bench, String key, double offset, boolean list)` | The property offset that moves a business's net income by SWING_STEPS of the steps it is printed in this month, from the offset it has (KS2): up where the tax allows it and down otherwise. |
| 5342 | 5 | `static double swingStep(KeptBench bench, String key, boolean list)` | The step the swing is sized on: the business's net income's printed step, or the list's KEPT's when that is the larger and `list` (R1g). |
| 5349 | 12 | `static String listMover(Game g)` | The business the list's view swings (R1g): the largest by assessed value, any business, so a swing of the list's steps is the fewest points of its tax. |
| 5366 | 15 | `static double printedStep(String words)` | The step a figure is printed in, in the model's thousands: its unit's tenth ("$1.2B" moves in tenths of a billion), a thousand on "$418k", a dollar below. |
| 5383 | 6 | `private static List<javafx.scene.control.Label> countingFigures(KeptBench bench, String key)` | The figures on a Sectors page that count up: the KEPT, and on the list every card's net income. |
| 5395 | 67 | `static String countRung(Game g, KeptBench bench, String key, String page, int at, boolean paused, boolean expect) throws Exception` | One clock speed of section 51 on one page (`key` null for the list): the page is shown, a month lands and it is shown again; a count starts on each figure that moved exactly where `expect` says, the waterfall grows an... |
| 5464 | 70 | `static void sectorsCountUp(Game g, KeptBench bench, String plain) throws Exception` | Section 51: Sectors counts/waterfall/ring at each clock rung and paused obey COUNT_UP_TOP, stop past it and read current words; businessMoving (KS2) causes movement. |
| 5536 | 19 | `static Game seaTown() throws Exception` | The oil reserve's city: OilViewCheck's sea town (a platform with its wells, two land wells, a Strategic Reserve with FILL ordered), its fixture's report lines kept off this output. |
| 5557 | 24 | `static void sectorsControls() throws Exception` | Section 53: real sea-town oil FILL/RELEASE dials retain held node/thumb/reading/ladder, commit on release, follow external changes and equal fresh. |
| 5583 | 68 | `static void dial(Game sea, KeptBench bench, KeptBench.Page page, int which, String name, String key, java.util.function.DoubleF...` | One of the reserve's dials (the `which`th slider on the page), pressed, held across a month, released, and set outside a draw. |
| 5653 | 23 | `static void sectorsHover(Game g, KeptBench bench, String plain) throws Exception` | Section 54: the hover. |

### THE MONEY SCREENS (KP5), sections 55 to 68: the Bank tab, the Finances tab and the city's fund, each page drawn kept ... (lines 5677-5900)

| line | len | member | says |
|---:|---:|---|---|
| 5684 | 3 | `private static boolean twoViews(String page)` | The Bank tab's pages that have two views, a Picture and a Statement: Its books (UX22; Profit and Balance sheet had a Summary and a Statement each). |
| 5692 | 3 | `private static boolean onStatement(String page)` | The old pages that are parts of Its books (UX22) have their folds in its Statement view (wide): a check that opens one opens the page in that view. |
| 5697 | 6 | `static Hand bankOn(String page, boolean statement)` | The hand that opens a Bank page, in a view (the Overview when `page` is null). |
| 5712 | 94 | `static void bank(Game g, KeptBench bench) throws Exception` | Sections 55 to 57: the Bank tab kept. |
| 5811 | 14 | `static Hand changing(KeptBench.Page page, Hand hand)` | A hand that has to change the page (the premise of a line opened that adds no node: a statement line's detail is built hidden and shown): the page drawn before and after, and the choice refused as made if the two are ... |
| 5827 | 73 | `static void bankPicks(Game g, KeptBench bench) throws Exception` | Section 57: Bank Overview/open Profit have asserted scrolling room; picking same scope resets scroll to top, while another page/view opens its own scroller there. |

### The Bank's choice and the central bank (CBK1) (lines 5901-6160)

| line | len | member | says |
|---:|---:|---|---|
| 5904 | 3 | `static String centralName(String page)` | What the harness calls one of the central bank's pages: its Overview, or "the central bank's Income statement page". |
| 5909 | 6 | `static Hand bankBondsOn()` | The hand that puts the Bank tab on its bond market (the switch's third place; the choice of the two banks until UX22). |
| 5917 | 6 | `static Hand centralOn(String page)` | The hand that puts the Bank tab on one page of the central bank. |
| 5925 | 34 | `static void central(Game g, KeptBench bench) throws Exception` | Sections 104 to 106: the Bank tab's choice of its two banks, and the central bank's pages, kept (CBK1). |
| 5965 | 102 | `static void centralPicks(Game g, KeptBench bench) throws Exception` | Section 106: a chip of the central bank picked lands at the top of its page, as the commercial bank's does (bankPicks): the page's own chip keeps its scroller and puts it at the top, a month leaves it where the player... |
| 6069 | 91 | `static void bankOfferViewportProof() throws Exception` | Section 106, BKH1: alternating native closes keep the actual offer card above a derived viewport boundary. |

### Finances (lines 6161-6962)

| line | len | member | says |
|---:|---:|---|---|
| 6175 | 3 | `static String pieceWords(Debt d)` | A piece of paper in words: its kind, as the book writes it, and its maturity. |
| 6183 | 14 | `static List<Debt> sellPaper(Game g, KeptBench bench) throws Exception` | One piece of every kind PAPER names, sold through the Borrow page's model handlers and settled by a month played. |
| 6202 | 3 | `static Debt sellPiece(Game g, KeptBench bench, String[] paper, double face) throws Exception` | A real sale at the default cap, then Fill it if refused. |
| 6207 | 68 | `static Debt sellPiece(Game g, KeptBench bench, String[] paper, double face, boolean fillOnly) throws Exception` | A prior-paper fixture can ask the same native Fill it handler directly; the proceeds and settle laws are identical. |
| 6277 | 5 | `static void settledPaper(Debt d)` | The model's settle has paid for the paper and registered at least one actual holder. |
| 6284 | 6 | `static Hand financesOn(String area, String page)` | The hand that puts the Finances tab on an area and a page. |
| 6292 | 7 | `static Hand lineOf(Debt piece)` | The hand that opens a piece's own page, and the piece still on the books is its premise. |
| 6301 | 7 | `static Hand closeOf(Debt piece)` | The hand that opens Close it now on a piece (from its line's page when that is open), the same premise. |
| 6314 | 9 | `static Hand openedTicket(Hand hand)` | A hand, then the ticket's two folds opened as a click on each would (UX22): the price path is under "its price since it was sold" and the offers' ladder under "the offers, a bar a slice" in the book's ticket, closed u... |
| 6325 | 120 | `static void finances(Game g, KeptBench bench) throws Exception` | Sections 58 to 60: the Finances tab kept. |
| 6450 | 5 | `static void bothForms(List<Choice> out, String name, Hand hand, boolean acts)` | A page of Finances in the panel, then wide, then in the panel again. |
| 6457 | 13 | `static void panelPaperLive(Game g, KeptBench bench, Debt term, Debt linked, String at, int months) throws Exception` | The two native panel sales must remain those same paid lines through the actual watched stretch. |
| 6479 | 17 | `static void printBankPath(Game g, String at)` | The bank's book by borrower where the panel's paper is sold (MA3, 2026-12-08, the trace REV-MA3's P1 asked for: the bank entered the panel on 0.81% of its weighted book on MA3's path, 17.9% on main's): what is lent to... |
| 6505 | 6 | `static double roomForThePanelsPaper(Game g, String at, int sales) throws Exception` | Cause the full paper batch's room through eligible households and debt-free businesses (KPB1). |
| 6517 | 114 | `static void alertsKept() throws Exception` | Section 108: Alerts is kept (UX23). |
| 6633 | 41 | `static void lettersStates(AlertsBench alerts, Game town) throws Exception` | Sections 11/12's two-notice laws moved to Letters: each insertion, reading, unfolding and removal caused on the native page. |
| 6676 | 8 | `static void lettersEqualNew(AlertsBench alerts, String state) throws Exception` | The kept/native and genuinely fresh/native readings use exactly the common signature and pixel tolerances. |
| 6686 | 13 | `private static void causeAlerts(AlertsBench a, Game town) throws Exception` | The kinds the page is checked on, caused where they do not hold (AlertsCheck's causeMore on this city). |
| 6705 | 132 | `static void financesInThePanel(Game g, KeptBench bench) throws Exception` | Sections 58 to 63 in the panel (UX11): the hub, every area's pages, the book on a year, a line and Close it now, the issues and a bond's book, and the fund's pages with a security, drawn in their panel form month afte... |
| 6842 | 18 | `static Game borrowCity() throws Exception` | Borrow's own city, with a finite bank bid that clears the normal ask and leaves the fortyfold ask short. |
| 6862 | 70 | `static List<Choice> borrowChoices(Game g, KeptBench bench) throws Exception` | Borrow's choices on the finite-bid fixture. |
| 6934 | 28 | `static void financesMenus(Game g, KeptBench bench) throws Exception` | Sections 60's last part: the foreign default menu and the debt result menu, each an arrival and a month later. |

### the city's fund (lines 6963-8281)

| line | len | member | says |
|---:|---:|---|---|
| 6966 | 6 | `static Hand fundOn(String page)` | The fund's pages by name (Portfolio, Search, Activity, Rules & cash). |
| 6974 | 6 | `static Hand securityOf(String key, String from)` | The hand that opens a security's page by its lot key, from a page of the fund. |
| 6982 | 6 | `static Hand ticket(boolean buy, boolean byAmount, double amount, String kind, int steps, boolean review)` | The hand that sets the ticket on the security open. |
| 6990 | 4 | `static String lotOf(List<String> from, String prefix, List<String> not, boolean rescue)` | The first lot key in `from` that starts with `prefix` and is not in `not` (and has no ":rescue" in it unless `rescue`), or null. |
| 7012 | 32 | `static Runnable fundHeld(Game g) throws Exception` | KF63: hold the rule over its default withdrawal and keep cash over FUND_HELD_DUES transfers. |
| 7046 | 3 | `static void fundRule(Game g, boolean letGo)` | Under fundHeld(), the rule let go (the default withdrawal: it buys) or held again (a step over it: it buys nothing), KF63. |
| 7051 | 16 | `static String lastingBond(Game g, List<String> from, List<String> not) throws Exception` | The bond among `from` and not in `not` that runs the longest (none of the rescue's), or null: a bond's page watched for a run of months must not be repaid in it (KF63). |
| 7069 | 16 | `static String soldBond(Game g, List<String> from, List<String> not) throws Exception` | The bond among `from` and not in `not` that runs the longest and that the world or the bank holds (none of the rescue's), or null: one a holder can sell into the fund's hand (KBM1, as KF63's). |
| 7087 | 6 | `static int monthsLeft(Game g, String key) throws Exception` | How many months the bond under `key` runs from now, 0 when it is gone. |
| 7095 | 6 | `static long automaticFundBuys(Game g)` | Automatic bids already committed before a rule hold: the following market step must drain both books. |
| 7103 | 6 | `static int cancelAutomaticFundOrders(Game g)` | Explicitly cancel the automatic strategy's outstanding commitments, leaving the hand's orders alone. |
| 7111 | 1 | **type** `record FundShare(double units, double total, double split)` | Raw ownership, including a holding below the screen's DUST, and its share-unit denomination. |
| 7114 | 8 | `static boolean heldFundShare(FundShare before, double units, double total, double splitSince)` | A split may expose old dust; it cannot explain an increase in the fund's economic holding. |
| 7124 | 110 | **type** `static final class HeldFundWatch` | Section 63's held watch: physical ownership and every appended ledger row, observed before trimming can hide a buy. |
| 7136 | 3 | `HeldFundWatch(Game g)` _(in KeptCheck.HeldFundWatch)_ |  |
| 7140 | 17 | `HeldFundWatch(Game g, String handBondKey)` _(in KeptCheck.HeldFundWatch)_ |  |
| 7158 | 46 | `void observe(Game g)` _(in KeptCheck.HeldFundWatch)_ |  |
| 7205 | 28 | `List<String> unexplained(Game g, List<String> opening, List<String> closing)` _(in KeptCheck.HeldFundWatch)_ |  |
| 7236 | 92 | `static void heldFundOwnershipFixture() throws Exception` | Native register splits cross the UI threshold without buying; real buys and an unbooked increase remain red. |
| 7330 | 348 | `static void fund(Game g, KeptBench bench) throws Exception` | Sections 61 to 63: the city's fund kept. |
| 7680 | 10 | `static List<OrderBook.Fill> settleFundBid(BondMarket market, CorporateBond bond, TreasuryFund.HandOrder bid)` | FS5/KFP1: isolate the posted hand bid from rival bids, then cause its counterparty through the book's real settlement. |
| 7692 | 5 | `static int fundDial(String name) throws Exception` | The screen's own paging dials, also used by the bench's package-private hands. |
| 7699 | 9 | `static List<javafx.scene.layout.HBox> fundResultRows(KeptBench bench)` | Search rows in their on-screen order, leaving section heads and the paging control out. |
| 7710 | 15 | `static void fundSearchPage(Game g, KeptBench bench, int limit)` | The names in Search have the market's original order, including a held lot repeated in its market section. |
| 7727 | 43 | `static void fundYearNet(Game g) throws Exception` | FP1's real sale, income and contribution in one older year cause the summary's different money columns. |
| 7779 | 3 | `static int searchPagesLong(Game g, int rows) throws Exception` | FB6 (LX1's two Search lines): the fund's Search list made longer than two of its pages. |
| 7789 | 11 | `static int olderYears(Game g) throws Exception` | FB6 (LX1's Activity line): the fund's record given lines in two older years. |
| 7804 | 5 | `static CorporateBond searchIssue(Game g, String key)` | A normal minimum-size issue, paid by native bidders and credited once, as Game.sectorInvestor() credits its returned proceeds (KeptBondMarket.issue, its books closed around it). |
| 7811 | 5 | `static void searchFixtureMonth(Game g)` | This independent city's native month must not invoke the played city's afterMonth cash maintenance. |
| 7818 | 17 | `static Game searchFixture(int rows)` | Cause the long named query at the probe's fixed early month; funding every minimum issue remains a hard native premise. |
| 7837 | 1 | **type** `record SearchContract(String issuer, int maturity, double face, double writtenOff)` | Every query-matching live contract is followed by id, including Luxury Retail and any native shortfall issues. |
| 7840 | 44 | `static void searchInventory(Game g, String named, int through, Map<Integer, SearchContract> tracked, java.util.Set<String> prev...` | Inventory actual hits and matching live contracts; no maturity or lost hit may supply growth, and native face moves stay visible. |
| 7891 | 88 | `static void searchShowMoreBounded(Game played, int rows) throws Exception` | Section 63 (RES3): Show more on the longest issuer's search hands back every row on show and makes only the next SEARCH_ROWS, and over SHOW_MORE_MONTHS months the expanded rows stay the same nodes, as many as the pres... |
| 7981 | 150 | `static void fundLists(Game g, KeptBench bench, KeptBench.Page tab) throws Exception` | Section 63 opens and shuts the paging controls and each older year, kept against a page built new. |
| 8141 | 99 | `static void fundWriteDowns() throws Exception` | Section 63 (FAR1): a month's write-downs of one sector's bonds are one line of Activity, every figure its lots' sum, that opens to its lots; the record keeps its row a lot, and so does each security's own page. |
| 8242 | 3 | `private static double scrollRoom(javafx.scene.control.ScrollPane scroller)` | How far a scroller's content can travel (px), as laid out now. |
| 8247 | 34 | `static void fundWarrantRow() throws Exception` | A loaded preferred block's warrants give a reused Search row an empty move after a wrapped value. |

### the pictures (64) (lines 8282-9012)

| line | len | member | says |
|---:|---:|---|---|
| 8290 | 9 | **type** `record Spot(String label, KeptBench.Page page, Hand setup, MonthHand month, OwnCity own, java.util.Set<Stri...` | A place a picture is seen: its label, the page, the hand that sets the page for it after the page's home, and what the player does on the page in each month it is watched, after the month and before the draw (null: no... |
| 8291 | 3 | `Spot(String label, KeptBench.Page page, Hand setup, MonthHand month)` _(in KeptCheck.Spot)_ |  |
| 8295 | 3 | `Spot(String label, KeptBench.Page page, Hand setup)` _(in KeptCheck.Spot)_ |  |
| 8301 | 1 | **type** `record OwnCity(Game game, KeptBench bench, List<Boolean> sold)` | A city a spot is watched on of its own (RES3, 2026-11-26): its game and bench, and whether its Borrow quote sold in each month watched. |
| 8304 | 3 | **type** `interface MonthHand` | What the player does on a page in a month of the watch (the first month is 1). |
| 8305 | 1 | `void on(KeptBench bench, int month) throws Exception` _(in KeptCheck.MonthHand)_ |  |
| 8315 | 5 | `static Debt longestPiece(KeptBench bench) throws Exception` | The piece of paper on the books that falls due last: the one a line's page and Close it now are drawn on (null when the city has none). |
| 8333 | 16 | `static Debt paperLasting(Game g, KeptBench bench, String what) throws Exception` | KS2: the piece of paper sections 66 and 67 draw on, caused. |
| 8351 | 72 | `static List<Spot> pictureSpots(Game g, KeptBench bench, Debt piece) throws Exception` | The places the money screens' pictures are: one page of each tab that holds some, and the pages behind them. |
| 8425 | 83 | `static void moneyPictures(Game g, KeptBench bench) throws Exception` | Section 64: census money pictures on their first two pages retain nodes/nine-in-ten parts, repaint only changed figures, never repaint an unchanged draw, and equal fresh. |
| 8513 | 6 | `static double[] deskFigures(Game g)` | What those pictures read of the model, to the bit (WG1-R): the curve at 12 and 120 months and what the book is worth today. |
| 8521 | 119 | `static void pictureKept(Game g, KeptBench bench, Spot spot, String kind) throws Exception` | One kind of picture on one page, watched for PICTURE_MONTHS months. |
| 8642 | 5 | `static Auction.Result auctionChartSale(Pane chart) throws ReflectiveOperationException` | AU1: the exact sale the chart was told, for the red-on-main face/paint evidence. |
| 8649 | 9 | `static int[] auctionChartPixels(Pane chart)` | AU1: a chart's actual raster, including its dimensions, rather than the signature's rounded coordinates. |
| 8660 | 17 | `static String auctionChartAgainstNew(Game g, KeptBench bench, KeptBench.Page page) throws Exception` | AU1: retain the full-page comparison and also compare the kept/fresh chart pixels, without signature rounding. |
| 8680 | 13 | `static<T> T auctionWith(T record, String name, Object value) throws ReflectiveOperationException` | AU1: change one record component without reproducing either the auction or the screen's comparison scheme. |
| 8694 | 1 | **type** `record AuctionTelling(Auction.Result sale, Auction.Bidders bidders, java.util.function.DoubleFunction<Strin...` |  |
| 8697 | 39 | **type** `static final class AuctionProbe` | AU1's standalone chart on the same themed, fixed host and CSS/layout passes as the bench's existing controlled probes. |
| 8704 | 12 | `AuctionProbe(KeptBench bench, AuctionTelling initial) throws Exception` _(in KeptCheck.AuctionProbe)_ |  |
| 8717 | 1 | `Pane host(Pane chart) throws Exception` _(in KeptCheck.AuctionProbe)_ |  |
| 8719 | 4 | `void layout(Pane chart, Pane parent) throws Exception` _(in KeptCheck.AuctionProbe)_ |  |
| 8724 | 4 | `void tell(AuctionTelling telling) throws Exception` _(in KeptCheck.AuctionProbe)_ |  |
| 8729 | 6 | `Pane fresh(AuctionTelling telling) throws Exception` _(in KeptCheck.AuctionProbe)_ |  |
| 8738 | 6 | `static List<String> auctionWords(javafx.scene.Node node)` | Words actually installed on nodes, for the text-only/subpixel controls and the actual SFP1 output rows. |
| 8745 | 4 | `static javafx.scene.shape.Circle auctionDot(Pane chart)` |  |
| 8751 | 25 | `static void auctionMutation(AuctionProbe probe, AuctionTelling base, String name, AuctionTelling changed, boolean moves, boolea...` | Each positive premise is a changed fresh raster, and each negative premise is an exactly equal fresh raster. |
| 8777 | 4 | `static AuctionTelling auctionTelling(Auction.Ask ask, Auction.Bidders bidders, Auction.Cap cap, java.util.function.DoubleFuncti...` |  |
| 8783 | 5 | `static double auctionChartConstant(String name) throws ReflectiveOperationException` | AU1 N2: one of AuctionChart's static constants (SAMPLES, PATH_GRID, FACE_AT_TOP), read off the class. |
| 8791 | 12 | `static List<Double> auctionPathCoordinates(Pane chart) throws ReflectiveOperationException` | AU1 N2: every coordinate the kept chart's prepared drawing hands a shape (a Stroke's ends, a Band's and the Total's points, the stop dot's centre); the Words' layout is no shape's and is left out. |
| 8806 | 10 | `static List<List<Double>> auctionBandTops(Pane chart) throws ReflectiveOperationException` | AU1 N2: the y of every vertex along each band's top edge in the kept chart's prepared drawing, the foot's band first (a Band's points run its top edge, then the edge under it back). |
| 8818 | 8 | `static Object auctionChartCall(String name, Object...args) throws ReflectiveOperationException` | AU1 N2: one of AuctionChart's static methods (yieldRange, heightOf), called by name on these arguments. |
| 8833 | 16 | `static double[][] auctionRawTops(AuctionTelling t) throws ReflectiveOperationException` | AU1 N2: each band's top edge at the chart's even sample yields (SAMPLES + 1 of them across the axis), before any projection to a shape peer's precision: what no prepared drawing can say once it has been put on a grid. |
| 8851 | 5 | `static boolean auctionOnGrid(Pane chart) throws ReflectiveOperationException` | AU1 N2: the kept chart's prepared drawing keeps every shape coordinate on the grid of 1/PATH_GRID pixel, each exactly the float the shape peer draws. |
| 8863 | 51 | `static void auctionMidHeightDust(KeptBench bench, java.util.function.DoubleFunction<String> money) throws Exception` | AU1 N2 (FPA1's review of SFP1/AU1): in a played city the face moved 9 in 4,313,910,641 from one month to the next with every raster identical, and a band standing at mid-height moves a vertex's y by about 1e-7 pixel, ... |
| 8916 | 65 | `static void auctionChartMutations(KeptBench bench) throws Exception` | AU1: exact raster controls for drawn/unused fields, real subpixel geometry, current formatters, tooltip-only changes and resizing. |
| 8983 | 29 | `static void sectorOutputRows(KeptBench bench) throws Exception` | SFP1: invoke the actual row and its caption in a Kept draw; power revenue is work with no Good to dereference. |

### the count-up (65) (lines 9013-9238)

| line | len | member | says |
|---:|---:|---|---|
| 9016 | 10 | `static int[] started(KeptBench bench, java.util.Set<Animation> before)` | The animations a draw has started since `before` that are running now: {pops, counts and growths, others}. |
| 9028 | 5 | `static java.util.Set<Animation> animationsNow(KeptBench bench)` | The animations on the page now, as a set by identity. |
| 9035 | 5 | `static int running(KeptBench bench, Class<? extends Animation> kind)` | How many animations of a kind run on the page now. |
| 9042 | 7 | `static String stillOrNot(KeptBench bench)` | What is wrong with a page on which nothing may animate: a running animation, a figure not at rest. |
| 9055 | 29 | `static String bankRung(Game g, KeptBench bench, String page, int at, boolean paused, boolean expect) throws Exception` | One clock speed of section 65 on the Bank tab (the Overview when `page` is null): the page is shown, a month lands (one that moved the capital ratio, on the Overview) and it is shown again; the PROFIT figure pops and ... |
| 9086 | 4 | `static void steerGauge(Game g)` | The Bank's risk-weighted ratio made the one that binds (see bankRung()): the book weighed for risk set to twenty times what the bank holds. |
| 9092 | 15 | `private static String bankRungChecks(Game g, KeptBench bench, String page, int at, boolean paused, boolean expect, java.util.Se...` | ...what the month that landed started, once shown (the weighted book still steered on the Overview, so that the page built new beside it is drawn on the same bank). |
| 9112 | 10 | `static void fundPaymentMonth(Game g)` | A holding and a payment settled into the model fields the Portfolio reads, after the real month has landed. |
| 9124 | 29 | `static String fundRung(Game g, KeptBench bench, int at, boolean paused, boolean expect) throws Exception` | ...and the fund's Portfolio, through the tab's real show method: the worth counts on and a payment pops. |
| 9155 | 83 | `static void moneyCountUp(Game g, KeptBench bench) throws Exception` | Section 65: Bank profit/capital and Fund worth/payment animations obey paused/COUNT_UP_TOP at every rung, stop above it and show current figures. |

### the boxes (66) (lines 9239-9402)

| line | len | member | says |
|---:|---:|---|---|
| 9246 | 63 | `static void boxHeld(Game g, KeptBench bench, String name, KeptBench.Page page, Hand setup, Runnable show, java.util.function.Su...` | One box on a page, given the focus and typed into (a node's `setFocused` when this scene has no window to give the focus: the line says which): a month landed through the real show method twice - the same node, its te... |
| 9311 | 52 | `static void boxEnter(Game g, KeptBench bench, String name, KeptBench.Page page, Hand setup, Runnable show, java.util.function.S...` | Section 66 Enter (KP2b/KP5): focused yield "4.5" commits and redraws as "4.500" on the same node/caret/focus; putBack restores the cap around the test. |
| 9365 | 37 | `static void moneyControls(Game g, KeptBench bench) throws Exception` | Section 66: the boxes keep the player's hand - Close it now's two, the ask's, the yield boxes of Borrow's and the rollover's chips (typed into, a chip pressed, and Enter), the fund's search box. |

### the hover (67) and the cost (68) (lines 9403-9464)

| line | len | member | says |
|---:|---:|---|---|
| 9406 | 30 | `static void moneyHover(Game g, KeptBench bench) throws Exception` | Section 67: the hover. |
| 9438 | 19 | `static void money(Game g, KeptBench bench) throws Exception` | Sections 55 to 67, and 104 to 106 (the Bank's choice and the central bank): the money screens kept (68, their cost, is KeptTimingCheck's since FS4). |
| 9459 | 5 | `private static long took(String what, long since)` | What a stretch of the money sections took, in a line; the clock's reading for the next. |

### GOVERNMENT, TRADE & THE WORLD AND POLICY (KP6), sections 69 to 81: the three screens KP6 keeps, each page drawn kept ... (lines 9465-10111)

| line | len | member | says |
|---:|---:|---|---|
| 9475 | 5 | `private static long tookWith(String what, long since, int checksSince)` | What a stretch of the KP6 sections took and how many assertions it made, in a line; the clock's reading for the next. |
| 9489 | 21 | `static double[] makeDeficit(Game g) throws Exception` | The taxes cut to nothing, the central bank printing for the treasury and two lines of arrears owed; what the dials were. |
| 9512 | 10 | `static void endDeficit(Game g, double[] was)` | The dials put back where makeDeficit() found them. |
| 9524 | 5 | `static int linesSaying(KeptBench bench, String marker)` | How many lines of the page's signature hold a marker (a card the page draws only in some states). |
| 9531 | 5 | `static List<Choice> asActing(List<Choice> choices)` | Acting choices (Choice.acts): model ranking/budget changes may replace cards; print their share without asserting retention, but still require every redraw equal fresh. |
| 9538 | 27 | `static List<Choice> governmentChoices(boolean debt)` | The Government tab's pages, folds and lines as choices (the folds that must add to their page only where the city has what they fold). |
| 9567 | 21 | `static int[] linesThatAdd(KeptBench bench, KeptBench.Page tab, String page) throws Exception` | How many of a Government page's lines add to it when opened into who pays: {added, tried}. |
| 9590 | 3 | `static void governmentComparisonsReleased(KeptBench bench) throws Exception` | FS5: drain callbacks from the non-FX driver, then judge the fresh graph's lifetime without another draw. |
| 9594 | 27 | `private static void comparisonsReleased(KeptBench bench, boolean bank) throws Exception` |  |
| 9623 | 3 | `private static boolean comparisonFreshReleased(KeptBench.ReleasedComparison r)` | The identical lifetime law for the ordinary restore and its real leaked-page negative control. |
| 9628 | 15 | `static void governmentGutterProof(Game g) throws Exception` | The native scrollbar boundary is checked before the long played-page sequence. |
| 9651 | 33 | `static void walkAxisProof(Game g) throws Exception` | KPZ1: the Bank's Profit waterfall (WalkRows) draws a one-pixel axis at the walk's zero line. |
| 9686 | 8 | `private static void walkAxisDetail(String move, KeptBench.WalkAxisMove m)` | One move's axis and first differences, as indented detail lines. |
| 9695 | 9 | `private static void walkAxisChecks(String move, KeptBench.WalkAxisMove m)` |  |
| 9715 | 12 | **type** `private record BookDraw(RateRead before, List<RateRead> bandsRead, RateRead after, boolean says, int made, ...` | What one kept draw of the empty book saw: the rate before it, at each reading of its bands, and after it; whether the page says the pin; the nodes it made; KBQ1's receipt of them. |
| 9717 | 3 | `boolean readPosted()` _(in KeptCheck.BookDraw)_ | Whether the bands read the rate that was already posted when the draw began. |
| 9722 | 4 | `String reading()` _(in KeptCheck.BookDraw)_ | Where the bands' last reading stood and where the draw left the rate, as a label's words. |
| 9729 | 11 | `private static long[] postedBookMarket(String draw, Game city, double cash, boolean pinned)` | Prove the empty book's rate and overdraft are already published, then capture the entire saved price. |
| 9741 | 3 | `private static long[] bookMarketBits(DebtManager ledger)` |  |
| 9745 | 4 | `private static void bookMarketUnchanged(String draw, DebtManager ledger, long[] before)` |  |
| 9751 | 19 | `private static BookDraw drawBook(String draw, KeptBench bench, KeptBench.Page page, Game city, double cash, boolean pinned) thr...` | One kept draw of the empty book's page, the hook on its bands for the draw's length only. |
| 9772 | 4 | `private static void bookDrawDetail(String draw, BookDraw d)` | A draw's detail line: the rate less the ceiling before it, at each reading of the bands, and after it, each pinned or not, and whether the band's words are on the page. |
| 9778 | 17 | `private static String[] bookAgainstNew(String of, KeptBench bench, KeptBench.Page page, Game city, double cash, boolean pinned)...` | The kept page against the page built new in its place, as pageShows sets them: the first difference of their signatures, and of their pictures (null for none). |
| 9797 | 4 | `private static void bookEqualsNew(String of, String[] differ)` | The two checks that a redraw equals the page built new: its signature, and its pixels. |
| 9807 | 111 | `static void emptyBookPinProof() throws Exception` | FPA1 and KBQ1: a stale rate once left the empty book's alert band a draw late. |
| 9923 | 60 | `static void booksInThePanel(Game g, KeptBench bench) throws Exception` | Sections 49 and 71 in the panel (UX10): the Sectors tab's list and businesses, and the Government tab's pages, drawn in their panel form month after month, shown, reshaped, and drawn wide and back: each redraw equal t... |
| 9985 | 126 | `static void kp6Government(Game g, KeptBench bench) throws Exception` | Sections 69 to 71: the Government tab kept. |

### Trade (lines 10112-10531)

| line | len | member | says |
|---:|---:|---|---|
| 10115 | 6 | `static Hand tradeOn(String page)` | The hand that puts the Trade tab on a page. |
| 10123 | 6 | `static Hand tradeNationOn(int nation)` | The hand that puts the Trade tab on a nation's page behind Partners (0 is the table). |
| 10131 | 6 | `static Hand tradeFold(String key, boolean open)` | A fold or a line of the Trade tab opened or closed. |
| 10139 | 3 | **type** `interface Verify` | What a scenario of 74b checks of the warning's three texts (title, line, what is behind its (i)), null under the bound. |
| 10140 | 1 | `void on(String[] words)` _(in KeptCheck.Verify)_ |  |
| 10150 | 20 | `static void boundRun(Game g, KeptBench bench, KeptBench.Page tab, double annual, String name, ForeignAccounts.Regime regime, bo...` | One scenario of 74b (XI2): the regime is entered (a peg struck, a band centred, at the rate of the day), the treasury has dealt the pieces (shares of a year's output; the vault only, no month's cash), and the exchange... |
| 10177 | 73 | `static void kp6TradeBound(Game g, KeptBench bench, KeptBench.Page tab, String reservesName) throws Exception` | Section 74b (XI2): Trade's warning past the bound reads the month's dealing and not the deal in hand, and says what the regime does with it. |
| 10252 | 6 | `static List<Choice> tradePicks(List<String> names)` | Trade's pages picked in turn, and the first again. |
| 10263 | 17 | `static List<Choice> tradeFoldWalk(List<String> names, boolean panel)` | Every page's folds and lines, opened outermost first and closed innermost first; on the wide pages the ones that must add to their page say so. |
| 10282 | 14 | `static List<Choice> tradeToggles(String monthName, String goodsName, boolean panel)` | The Month page on the river and on the steps (and its ledger, wide); What we trade by business and by good. |
| 10298 | 30 | `static List<Choice> tradeTable(String partnersName, List<Integer> partners, List<Good> goods, boolean panel)` | Partners: the span, the goods, the nations' pages and back to the table. |
| 10330 | 25 | `static List<Choice> tradeVault(Game g, String reservesName)` | The reserves: the exchange's ask, buying and selling, the eight moneys and the mix of the vault, put back at the end. |
| 10360 | 68 | `static void moneyInThePanel(Game g, KeptBench bench) throws Exception` | Sections 55, 57, 72, 74 and 104 to 106 in the panel (UX12): Trade's six pages and a nation's, the Bank and the central bank drawn in their panel form month after month, reshaped, and drawn wide and back: each redraw e... |
| 10430 | 101 | `static void kp6Trade(Game g, KeptBench bench) throws Exception` | Sections 72 to 74: Trade & the World kept. |

### Policy (lines 10532-10801)

| line | len | member | says |
|---:|---:|---|---|
| 10535 | 6 | `static Hand policyOn(String area, String page)` | The hand that puts Policy on an area and a page (the hub when `area` is null). |
| 10546 | 3 | `static Choice policyPage(String area, String page)` | A choice that opens a page of Policy. |
| 10551 | 3 | `static Choice stage(String name, String key, double value)` | A choice that stages a change under a lever's key. |
| 10556 | 3 | `static Choice drop(String name)` | A choice that drops everything staged. |
| 10561 | 3 | `static Choice policyFold(String name, String key, boolean open, boolean adds)` | A fold or a line of Policy, opened or closed, as a choice (`opens` for a fold that has to add to its page). |
| 10566 | 3 | `static Choice landZoningPage(String name, String page)` | A choice that puts the Land office's Zoning tab on a page (null: the ground; a zone's, "zone:Agriculture"), as its door would (UX21 S8a). |
| 10571 | 3 | `static Choice landZoningFold(String name, String key, boolean open, boolean adds)` | A line of the Land office's Zoning tab (its sector picker) unfolded or folded, as a choice (UX21 S8a; `adds` for a line that has to add to its page). |
| 10576 | 6 | `static Choice policyAllClosed(String name)` | Every fold and line of Policy closed. |
| 10584 | 180 | `static void kp6Policy(Game g, KeptBench bench) throws Exception` | Sections 75 to 77: Policy and zoning kept. |
| 10770 | 31 | `static void peopleShort(Game g, KeptBench bench, String[] hunger) throws Exception` | People's WHO GOES SHORT list and card (sections 1 to 5 draw the page): with people short of food the card says so and draws its bar, the People page kept for a stretch of months equals a page built new, and Policy's F... |

### the controls (78) (lines 10802-11262)

| line | len | member | says |
|---:|---:|---|---|
| 10808 | 1 | **type** `record AtOnce(java.util.function.Supplier<Double> now, Runnable putBack)` | A dial that applies at once and stages nothing (the policy rate page's target and HOW STRICT): what the model reads at the dial now, and how it is put back (KP2b: the held dials were all staged ones). |
| 10811 | 4 | `static java.util.function.Function<List<javafx.scene.control.Slider>, javafx.scene.control.Slider> sliderAt(int index, double m...` | The slider at a place in a page's sliders, when it has these ends - else null (the page is not the page this expects). |
| 10817 | 7 | `static java.util.function.Function<List<javafx.scene.control.Slider>, javafx.scene.control.Slider> offsetDial(int index)` | The slider at a place among a page's sliders that run under nothing (a tax offset's dial, which reaches below zero), else null. |
| 10826 | 12 | `static String whoSet()` | The few frames of the code that made a change just heard by a listener (skipping this harness and the listener's own plumbing): who set it. |
| 10843 | 21 | `static String taxDialMoving(KeptBench bench, int index) throws Exception` | The first sector whose zone page has a tax dial (the `index`th that runs under nothing) that moves what the ITS TAXES card says it would do when it is dragged two steps, the dial put back after - or null. |
| 10866 | 12 | **type** `static final class Held` | What one held dial did, for holdDial to judge. |
| 10883 | 6 | `static void holdDial(Game g, KeptBench bench, String what, String area, String page, java.util.function.Function<List<javafx.sc...` | Section 78: Policy dials write unchanged readings once, retain held identity/thumb/reading/effects through months, then stage/apply/drop and equal fresh (KP2b). |
| 10891 | 8 | `static void holdDial(Game g, KeptBench bench, String what, String area, String page, String[] open, java.util.function.Function...` | ...on a page opened with the lines `open` open (Taxes' TOGETHER: the together row's card open under it). |
| 10905 | 7 | `static void dialsDial(Game g, KeptBench bench, String what, java.util.function.Function<List<javafx.scene.control.Slider>, java...` | Section 78's dial on The dials (UX22: the policy rate and the target's ladder moved there from Policy's Money page), held as holdDial holds one: the same press, drag, month, release and drop, on the Bank tab drawn thr... |
| 10921 | 6 | `static void landZoningDial(Game g, KeptBench bench, String what, String page, java.util.function.Function<List<javafx.scene.con...` | Section 78's dial on the land office's Zoning tab (UX21: a zone's page moved there from Policy), held as holdDial holds one on the office drawn through its own show method (bench.showLand). |
| 10929 | 154 | `private static void holdDialOn(Game g, KeptBench bench, String what, KeptBench.Page p, Runnable show, boolean trayed, java.util...` | holdDial's body on a page and the show method that draws it (`trayed`: the page is Policy's or the land office's, with the tray under the page). |
| 11085 | 72 | `static void heldWithCardInFront(Game g, KeptBench bench, String what, KeptBench.Page p, Hand setup, Hand front, int least, Stri...` | Section 78: setup then front inserts a keyed card before a held dial; the original node/thumb/reading/ladder stay with their payer/course, not list position. |
| 11159 | 30 | `static void policyDialsKeep(Game g, KeptBench bench) throws Exception` | Section 78's last part: a card in front of a held dial, on the Schools page (a course's own price in front of the loan's) and on a tax page (a payer's own move in front of another's). |
| 11195 | 33 | `static void strictChips(Game g, KeptBench bench, int was) throws Exception` | Section 78's HOW STRICT (KP2b): a slider on the policy rate page until UX22, and on The dials a choice of five chips, which cannot be held. |
| 11230 | 32 | `static void kp6Controls(Game g, KeptBench bench) throws Exception` | Section 78: the controls on Policy - a tax page's rate dial, a zone's ground dial (on the land office's Zoning since UX21), and a card coming in front of a held dial - and the central bank's dials, the policy rate's, ... |

### the count-up (79) (lines 11263-11553)

| line | len | member | says |
|---:|---:|---|---|
| 11266 | 3 | `private static boolean moved(String[] words)` | Whether a counted figure's words moved between last month and this. |
| 11271 | 5 | **type** `record TradeCountHistory(List<List<Number>> series, int[] at, Number[] before) implements AutoCloseable` | The exact prior saved-month entries used by TradeScreen.countFrom, restored before another model month. |
| 11272 | 3 | `public void close()` _(in KeptCheck.TradeCountHistory)_ |  |
| 11284 | 33 | `static TradeCountHistory tradeCountHistory(Game g, KeptBench bench, boolean changed)` | KP6-N/FS5: stagnant real trade is valid. |
| 11319 | 4 | `static boolean tradeCountMatches(javafx.scene.control.Label figure, Animation before, boolean wanted)` | The actual started-animation predicate, shared by positive counts and the no-move controls. |
| 11330 | 68 | `static String tradeRung(Game g, KeptBench bench, String page, boolean bars, int at, boolean paused, boolean expect, boolean cha...` | One clock speed of section 79 on a Trade page: one real month lands, with both prior saved-month words caused by tradeCountHistory. |
| 11403 | 21 | `static String quietRung(Game g, KeptBench bench, KeptBench.Page page, Runnable open, Runnable show, int at, boolean paused, boo...` | One clock speed on a page that has no animation to run (a Government or Policy page): a month lands and the page is shown through its real show method; nothing starts at any rung, nothing is running or off its rest, a... |
| 11426 | 127 | `static void kp6CountUp(Game g, KeptBench bench) throws Exception` | Section 79: Trade SOLD/BOUGHT counts and Overview/What-we-trade bars obey paused/COUNT_UP_TOP, stop past it and show current words; Government/Policy never animate. |

### the hover (80) and the cost (81) (lines 11554-11703)

| line | len | member | says |
|---:|---:|---|---|
| 11557 | 14 | `private static void hoverKP6(Game g, KeptBench bench, java.util.Map<String, Boolean> found, String where, KeptBench.Page page, ...` | The pointer put over a node of each kind on a page (its `setup` made first), hoverLine() saying what came of it; `found` notes where a node was found. |
| 11573 | 42 | `static void kp6Hover(Game g, KeptBench bench) throws Exception` | Section 80: Government/Trade/Policy doors, cells and rows retain node and mouse-entered look under a still pointer; mouse-exited restores their rest look. |
| 11617 | 56 | `static void kp6Tips(Game g, KeptBench bench) throws Exception` | Section 80: surviving nodes on all three screens (including Trade river) keep the same Tooltip across a month; Kept.tip updates its words/delay. |
| 11675 | 28 | `static void screensKP6(Game g, KeptBench bench) throws Exception` | Sections 69 to 80: Government, Trade & the World and Policy kept (81, their cost, is KeptTimingCheck's since FS4). |

### POLICY > RESEARCH'S OVERVIEW AND FUNDING (R3b, slice B), sections 99 to 101: the two pages, the hub's Research card, ... (lines 11704-12341)

| line | len | member | says |
|---:|---:|---|---|
| 11714 | 6 | `static Game researchFundingTown() throws Exception` | The city of sections 99 to 101: ResearchViewCheck.fundedTown() - a 1900 city with two Universities, an Institute of technology and a Medical school, and grants in engineering, medicine and business that bought posts -... |
| 11722 | 12 | `static Game researchDefaultTown() throws Exception` | A city founded the default way with a University and a grant in engineering that bought posts (ResearchViewCheck's section 15 city), played three months. |
| 11737 | 8 | `static ResearchView.Card syntheticCard(boolean researching, int room, int inReach, double idle, double total, boolean grantMove...` | A Funding card made by hand: the read that ResearchScreen.sayWords() chooses a sentence from. |
| 11751 | 19 | `static void sayCases() throws Exception` | The sentence under a Funding card for every case the model's reads can make, in the order the screen chooses among them: a city founded the default way; no school; nothing in reach; a prize that brings labs; one under... |
| 11771 | 4 | `static String fieldWord(ResearchCatalog.Field f)` | A field as the screens read it: "Engineering". |
| 11776 | 6 | `private static String hubDiscoveries(ResearchView.Overview ov)` |  |
| 11784 | 3 | `static String researchersWord(double n)` | "412 researchers", "1 researcher". |
| 11789 | 10 | `static List<String> shownWith(KeptBench bench, KeptBench.Page page, Hand hand) throws Exception` | The page home, a hand on it, drawn and laid out: its signature. |
| 11804 | 25 | `static void monthsAgainstNew(Game town, KeptBench bench, KeptBench.Page page, String what, int months, Hand hand) throws Exception` | A page, after a hand on it, kept over last month's nodes for `months` months: the signature equal to a page built new at each, and nine in ten of its nodes handed back on average (the share section 96 holds a page to). |
| 11831 | 60 | `static void researchFundingNoReach() throws Exception` | A real founding before the catalogue opens business in month 18 and medicine in month 66. |
| 11893 | 25 | `static void researchFunding(Game g, KeptBench defaultBench) throws Exception` | Sections 99-101 (R3b, UX23): Research's one page in default and funded 1900 cities equal fresh; model reads, staged/held/applied dials are checked. |
| 11920 | 117 | `static void researchDefaultWay(Game g, KeptBench defaultBench) throws Exception` | Section 99, the first part: in a city founded the default way (UX23: the Overview and Funding are the one Research page). |
| 12039 | 44 | `static void researchOverview(Game town, KeptBench bench) throws Exception` | Section 99, the second part: the Research page's figures and field cards, and the hub's Research card, in the 1900 town (UX23: the Overview is the one Research page). |
| 12085 | 184 | `static void researchFundingPage(Game town, KeptBench bench) throws Exception` | Section 100: the field cards' grant and prize dials in the 1900 town (UX23: the Funding page is the Research page's field cards). |
| 12271 | 70 | `static void researchSchoolsAndBooks(Game town, KeptBench bench) throws Exception` | Section 101: the schools' research posts on Services, the research line on Government's Spending list, and the wage floor's payroll. |

### THE RESEARCH AREA (R5, slice B1), section 95: the Found page kept, and what City History's flags and the stacking of ... (lines 12342-12632)

| line | len | member | says |
|---:|---:|---|---|
| 12347 | 8 | `static boolean has(List<String> signature, String...words)` | Whether some line of a signature has all of these words in it. |
| 12357 | 3 | `static String label(String text)` | A label's line in a signature: `Label "text"`. |
| 12362 | 179 | `static void researchFound(Game g, KeptBench defaultBench) throws Exception` | Section 95 (R5): default quiet Found card versus researchTown finds/recipe/equipment/template/charts, kept and reshaped; pure timeline stacking/ticks/flags/colours/decisions. |
| 12543 | 1 | **type** `private record RailScreen(String label, String name, java.util.function.Consumer<KeptBench> show)` | A rail screen the clock is held to in section 88: how it is called here, the name its show method gives the window, and the call that shows it. |
| 12549 | 83 | `static void kp7Clock(Game g, KeptBench bench) throws Exception` | Section 88: prove rebuiltInPlace counts old redraws but not arrivals; all real rail screens retain tops, screen name and handed-back nodes through CLOCK_MONTHS. |

### HOUSEHOLD MONEY AND THE RANKINGS TAB (KP7), sections 82 to 90: the last two screens on the rail kept - each page draw... (lines 12633-12952)

| line | len | member | says |
|---:|---:|---|---|
| 12640 | 62 | `static void kp7Household(Game g, KeptBench bench) throws Exception` | Sections 82 to 84: Household money kept, shown as a page built new shows it, and kept right through what reshapes it. |
| 12704 | 97 | `static void kp7Rankings(Game g, KeptBench bench) throws Exception` | Sections 85 to 87: the Rankings tab kept, shown as a page built new shows it, and kept right through what reshapes it - to the pixel, since its table is painted. |
| 12807 | 57 | `static int[] tipsAcrossMonth(Game g, KeptBench bench, KeptBench.Page page) throws Exception` | KHT1/FS5: hold FamilyModel and ledger cell counts across one month so grid cells stay open. |
| 12866 | 25 | `static void kp7Hover(Game g, KeptBench bench) throws Exception` | Section 89: Household doors/cells and Rankings rows retain identity/hover while still and clear on exit; surviving tooltips keep identity across open cells/drawers/measures. |
| 12893 | 40 | `static void kp7Tips(Game g, KeptBench bench) throws Exception` | Section 89's last part: the tooltips are kept on Household money and the Rankings tab. |
| 12935 | 17 | `static void screensKP7(Game g, KeptBench bench) throws Exception` | Sections 82 to 89: Household money and the Rankings tab kept, and the clock never rebuilding a rail screen (88); 90, their cost, is KeptTimingCheck's since FS4. |

### a slider greyed while held (91) (lines 12953-13059)

| line | len | member | says |
|---:|---:|---|---|
| 12956 | 5 | **type** `static final class Greyed` | What one greying of a held slider did, for greyedWhileHeld to judge. |
| 12963 | 61 | `static void greyedWhileHeld(Game g, KeptBench bench) throws Exception` | Section 91 (KP2b/KP2c): disabled policy-rate dial (on The dials since UX22) releases at scene (pressed/dragged), clears held/valueChanging, follows a new staged value and returns when dropped. |
| 13026 | 33 | `static void doorsStyledOnce(Game g, KeptBench bench) throws Exception` | Section 91 (KP2b): Policy hub/tax door cards set whole hand style once per draw; unchanged redraw fires no style changes, manual mutation proves the counter. |

### THE KEPT SCREENS' COST SWEEP (KP2b), section 92: a style, a text, a graphic, a padding or a width set again on a node... (lines 13060-13457)

| line | len | member | says |
|---:|---:|---|---|
| 13070 | 20 | `static void nothingSet(KeptBench bench, KeptBench.Page page, String name, Hand hand) throws Exception` | A page home, a hand on it, drawn and laid out, drawn once more with a listener on every style, text, graphic, padding and width on it (KeptBench.redrawSets), no month between: how many of them the second draw wrote, a... |
| 13091 | 3 | `static void nothingSet(KeptBench bench, KeptBench.Page page, String name) throws Exception` |  |
| 13096 | 15 | `static List<Debt> piecesOnTheBooks(Game g, KeptBench bench) throws Exception` | The pieces on the books, or a real sale settled through the model; a refusal leaves the nonempty premise hard red. |
| 13127 | 13 | `static List<Debt> piecesOnTheBooksAfterAPanic(Game g, KeptBench bench) throws Exception` | Section 92's premise with the wait a city would make: piecesOnTheBooks, and while the books stay empty because the world is in a panic, a month played and the sale asked again, at most PAPER_WAIT_MONTHS. |
| 13142 | 8 | `static boolean tooThin(Game g)` | The market takes less than the least issue the city may sell: a Term 10 of minimumIssueSize() at Fill it sells under it (HF1). |
| 13155 | 7 | `static void letGo(KeptBench bench, java.util.function.Consumer<KeptBench> forget) throws Exception` | Section 92 lets one tab's pages go before it opens the next (KP2b): the tab forgotten, as another city opened leaves it, and the pages built new released (KeptBench.release). |
| 13164 | 129 | `static void kp2bSets(Game g, KeptBench bench) throws Exception` | Section 92: the pages the sweep mended, each redrawn with nothing new in the city. |
| 13295 | 34 | `static void kp2bHouseholdMoney(Game g, KeptBench bench) throws Exception` | Section 92 on Household money (KP7, taken into KP2b): the page as it opens, each view, every cell of the grid opened, the statement and the books stacked under the grid. |
| 13334 | 11 | `static int rankingsSavedCities(KeptBench bench) throws Exception` | The city saved into slot 10 of the harness's own folder and read back, so that the Rankings tab has a saved city on its board: section 87 does it, and does nothing here where it has run. |
| 13358 | 9 | `static boolean rankingsReadAwaited(KeptBench bench) throws Exception` | The Rankings tab's read of the saved cities waited on to its own end: the screen's worker hands its answer to the FX thread, which clears its reading flag and keeps the snapshot (rankingsReadLanded), asked between sle... |
| 13374 | 24 | `static void kp2bRowsPicture(Game g, KeptBench bench) throws Exception` | Section 93: the Rankings table's picture (KP2b), the one node on the page that paints its rows. |
| 13404 | 53 | `static void kp2bRankings(Game g, KeptBench bench) throws Exception` | Section 92 on the Rankings tab (KP7, taken into KP2b): the page as it opens, each board, money, prices and conversion, some measures (every tenth, the last and the first no real place is ranked on), each filter, Aroun... |

### THE DRAWER'S BAR, THE CONSTRUCTION TAB AND THE SPEED'S READING (UP7): sections 94 and 98 (lines 13458-14350)

| line | len | member | says |
|---:|---:|---|---|
| 13470 | 4 | `static void putSitesOn(BuildingManager buildings, int n)` | Puts the played city's building stacks in a state with this many sites on (the stacks' own setter, the one a loaded save uses): the first n stacks under construction, the rest not, so the tab's count and its tooltip a... |
| 13476 | 4 | `static boolean cityIsScratch(Game g)` | Whether the scratch city's folder is under this JVM's TempDirs folder: then a click that saves the prefs writes nothing of the player's. |
| 13482 | 196 | `static void up7Frame(Game g, KeptBench bench) throws Exception` | Section 94 (UP7): the construction tab kept and fresh across fold/screen/site states, with spoil/redraw/hover/tooltip/clicks (the drawer's bar beside it went with the drawer, UX3). |
| 13680 | 17 | `static ClockPace paceFor(double rung, boolean short_)` | A pace on a clock moved by hand, run past a full window: at pace, or short of the rung (a rung of 50 by months of 120 ms as ClockCheck's falls, the rest by a city that runs at two fifths of it). |
| 13699 | 4 | `static void drawHeader(KeptBench bench) throws Exception` | The header drawn kept and laid out, as the clock's redraw leaves it. |
| 13705 | 183 | `static void up7Speed(Game g, KeptBench bench) throws Exception` | Section 98 (UP7): real header pace at/short of every rung uses speed-only amber or rung colour, fixed unclipped width, stationary neighbours and one changed write. |
| 13890 | 9 | `static boolean onceEach(KeptBench.Sets s)` | Whether a draw wrote the reading's words once and its style once, and nothing else. |
| 13901 | 134 | `static void fb2Repairs(Game g, KeptBench bench) throws Exception` | Section 103 (FB2): cause KL1 quote, KS1-UI header/bar, BF1-K Partners/Search and KS1-Gov recurring-line regressions independently of the played city path. |
| 14044 | 60 | `private static void rendererCacheControls(KeptBench bench) throws Exception` | Return this diagnostic frame before the final GC, so its roots cannot inflate the heap reading. |
| 14110 | 45 | `static void buildOpened(Game g, KeptBench bench) throws Exception` | Section 107: what UX7 added to Build's pages, last of the pages so that no section above is at another month for it: the pages opened wide (the Overview's columns, the catalogue's one table), the card put away, every ... |
| 14157 | 100 | `static void kp2cMends(Game g, KeptBench bench) throws Exception` | Section 102: the kept sweep's remaining draw, drag and retention conditions, each caused here. |
| 14258 | 70 | `public static void main(String[] args) throws Exception` |  |
| 14338 | 12 | `static Game playedCity(GameFiles files) throws Exception` | KeptCheck's city, Danzik: LongPlaytest's probe city, today's (probeTodayCity(); R1g: the playtest founds the 1900 city since, and this one's sections assert what a city founded the default way has, every discovery kno... |

### Section 115 (HO5): the households' homes, kept - THEIR HOMES on Household money (its four figures, its stage rows and... (lines 14351-14541)

| line | len | member | says |
|---:|---:|---|---|
| 14360 | 6 | `static boolean saysFigure(List<String> words, String[] figure)` | Whether a page says a figure as the screen words it (PeopleScreen.homeFigures): its label, and close after the label its value and its note. |
| 14368 | 3 | `static String scrollLost(javafx.scene.control.ScrollPane before, javafx.scene.Node content, KeptScrollReading reading, javafx.s...` | What a month did to the words in view: same scroller and content, with the surviving anchor held (KAN1). |
| 14377 | 5 | `static void homesMonths(Game g, KeptBench bench, KeptBench.Page page, java.util.function.Supplier<javafx.scene.control.ScrollPa...` | A page held across UX20_MONTHS months, scrolled to its foot first (where the homes stand): after each month's redraw `fault` finds the page's words not what the view of that month gives (null when they are), the nodes... |
| 14384 | 58 | `static void homesMonths(Game g, KeptBench bench, KeptBench.Page page, java.util.function.Supplier<javafx.scene.control.ScrollPa...` | ...each month's redraw made by `redraw`: the Bank's through its real show path (bankDraw, GSS1), the hold on the place a month's redraw has in the game. |
| 14444 | 29 | `static void homesOnMoney(Game g, KeptBench bench, String form, boolean panel, int[] scrolls) throws Exception` | THEIR HOMES on Household money in one form: what the page carries of the view, then held across a month. |
| 14475 | 21 | `static void homesOnLending(Game g, KeptBench bench, String form, int[] scrolls) throws Exception` | The families' two books on Lending in one form: the two titles and their figures, then held across a month. |
| 14504 | 37 | `static void homesKept(Game g, KeptBench bench) throws Exception` | Section 115 (HO5): the households' homes are kept. |

### UX21 S8a, sections 108 to 112: the pages the batch redrew, kept - Sectors' three tabs, a sector's The month and Inves... (lines 14542-15476)

| line | len | member | says |
|---:|---:|---|---|
| 14548 | 10 | `static List<String> holdPlants(Game g)` | The sectors' plants held (BusinessInvestment.holdSector) so that no industry arrives mid-section; the keys held, to release. |
| 14560 | 1 | **type** `interface Put` | A scroll put to a pixel. |
| 14560 | 1 | `void to(double px) throws Exception` _(in KeptCheck.Put)_ |  |
| 14567 | 82 | `static void dockedKept() throws Exception` | Section 114 (UX23, slice 18): the pages docked beside the panel, each drawn in the panel (a window short enough that its cards are taller than the room beside the panel, so the dock scrolls), a month played and drawn ... |
| 14656 | 69 | `static void ux20Docked(ham.citybuildersim.ui.PanelBench h, String what, String key) throws Exception` | UX20's comparisons of one book (a cell's or a tier's, by its key) on the docked books (REV-HHS1 8; ux20Book's on the dock, PanelBench's frame): its flow half across months - the card and the pane the same nodes, the s... |
| 14727 | 3 | `static void dockHeld(String what, String key, Callable<String> docked, Callable<double[]> scroll, Put put, Callable<int[]> keep...` | One docked page: docked under its key, kept across a month as the same nodes, its scroll (where it has a run) at its pixel. |
| 14732 | 18 | `static void dockHeld(String what, String key, Callable<String> docked, Callable<double[]> scroll, Put put, Callable<int[]> keep...` | The same, with a failed count printing the dock's nodes that were new after the month (the page's own reader of them: class, words, style classes). |
| 14752 | 23 | `static void ux21Pages(Game g, KeptBench bench) throws Exception` | Sections 108 to 112 (UX21 S8a) and 113 (S8b). |
| 14777 | 46 | `static void sectorTabs(Game g, KeptBench bench) throws Exception` | Section 108: Sectors' three tabs - The economy (a door), The list in each of its three orders, The chain on By stage - kept, and what moves between them. |
| 14825 | 60 | `static void sectorPagesOfOne(Game g, KeptBench bench) throws Exception` | Section 109: one business's The month and Investors, wide and in the panel - the share's ladder and its Order book fold kept across a month - and the three pages between each other. |
| 14890 | 5 | `static Sankey booksSankey(Game g, String key)` | The Sankey SectorStatements draws for a business's month: what the Picture's pane has to be set to. |
| 14902 | 38 | `static void sectorBooksKept(Game g, KeptBench bench) throws Exception` | Section 113 (UX21 S8b): a business's The books, its Picture and its Statement view, wide and in the panel. |
| 14942 | 36 | `static void booksPicture(Game g, KeptBench bench, String key, KeptBench.Page picture) throws Exception` | Section 113, the Picture: its Sankey is one pane through the months, set to each month's Sankey and painted again where that moved. |
| 14983 | 46 | `static void booksStatement(Game g, KeptBench bench, String key, KeptBench.Page unfolded) throws Exception` | Section 113, the Statement view with its cash flows unfolded: through the months the cards are the same nodes, the cash flows still unfold to every line of the model's statement, and each line's figure is the month's. |
| 15031 | 25 | `static void booksScrollHeld(Game g, KeptBench bench, KeptBench.Page page) throws Exception` | Section 113: a page shown through the real show method with the player scrolled down it keeps the scroller, and the scroll, when a month lands. |
| 15061 | 52 | `static void booksDoors(Game g, KeptBench bench, String key, String from) throws Exception` | Section 113, the doors by an old name ("Income", "Balance sheet", "Cash & debt"): each lands The books at its statement in the Statement view, its scroll goes there, and the player scrolled away from it stays away acr... |
| 15118 | 33 | `static void booksPicks(Game g, KeptBench bench, String key, String name, String form, boolean panel) throws Exception` | Section 113, the switch's pick and what stays open behind it: the Picture and the Statement view picked in turn, the cash flows unfolded and folded, a note and every note opened and closed, an open statement carried t... |
| 15153 | 28 | `static void infrastructureModes(Game g, KeptBench bench) throws Exception` | Section 110: Infrastructure's four modes (Roads, Transit, Freight, Ports), each kept and as the page built new, wide and in the panel, and the strip between them. |
| 15183 | 97 | `static void landTabs(Game g, KeptBench bench) throws Exception` | Sections 111 and 112: the land office's two tabs - Buy ground with a row's funding unfolded, and Zoning's ground with its picker open - kept, wide and in the panel. |
| 15282 | 194 | `static void mainSections(Game g, KeptBench bench) throws Exception` | Every section, in order, on the played city. |

