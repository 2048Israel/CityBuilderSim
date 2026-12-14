# TradeScreen.java - 4,641 lines · 206 methods · 80 constants · interface

`ham/citybuildersim/ui/TradeScreen.java` - generated 2026-12-14 by CodeMap; line numbers are as of that run.

> The Trade & the world tab: how the city stands against the world this
> month - what it sells and buys abroad, the month's balance of payments,
> what a US dollar costs and which way it is going, and the vault - on an
> Overview and four pages behind it, a picture a page.
> 
> WHY THIS SHAPE (0.7.35). It was a 560 px statement column in a 1,270 px
> centre: a landing of four rows and three quiet gauges, then nine pages
> under four areas, each a ledger with a paragraph under every line (the
> river of the month the one picture). Jerus, on the screens not yet redone:
> "the others are still full of text and the design could be more intuitive
> and fun". Redrawn in Build's style (the project's spec-trade-0734.md): one
> strip of five pages - Overview, The month, What we trade, The currency,
> The reserves - the five figures across the top of every one, each a door;
> the Overview leads with what the city trades as mirrored bars a good,
> bought to the left and sold to the right, beside the rate on its own
> chart, and the three gauges that decide whether a shock is survivable;
> The month a waterfall from exports to the month's balance with the river
> one toggle away; What we trade every good, or every business, with the
> ten years and the record since founding; The currency the rate, its
> chart and the forces on it as diverging bars; The reserves whose the
> vault is, how long it would last, and the exchange. Every paragraph is
> behind an (i); every statement the pages printed is behind "details".
> 
> THE GOODS ARE THE BUSINESSES' OWN BOOKS (Game.getTradeByGood()): each
> sector's statement split by good, home and abroad, which foots to the
> balance of payments to the bit (ForeignCheck), the railway's fuel and the households' named;
> not the markets' tally, which does not (the spec's B13). Colours say the
> kind - exports the business violet, imports its darker step, income and
> capital the money blues - and the verdict colours stay on the gauges,
> THE CURRENCY and IN THE VAULT, the alerts and what was walked away from
> (the spec's D7); one parity rule (ForeignAccounts.PARITY_WATCH and
> PARITY_FAR) for this tab, the drawer's THE CURRENCY row and the
> header's rate line (D8).
> 
> BEFORE A MONTH IS COUNTED (ForeignAccounts.isMonthCounted()) - a city
> just founded, or loaded from a save before 0.7.46 - the tab says "not
> counted yet" until a month turns, rather than printing the flows' zeros
> as the month's figures. Since 0.7.46 the save carries the month's flows
> (the spec's D4, A2 in the model fixes), so a newer save loads counted.
> 
> The shell reads which page is open (tradePage) for the rail and the
> scroll memory, and FinancesScreen's doors set tradeArea, which names a
> page; the panel is rebuilt on the clock, so the page, the scroll position,
> the folds, the river's toggle, the goods' toggle and the exchange's ask
> all survive a redraw.

**Uses:** [Palette](Palette.md) (471), [Kept](Kept.md) (304), [ForeignAccounts](ForeignAccounts.md) (200), [Money](Money.md) (61), [Icons](Icons.md) (54), [TradeBand](TradeBand.md) (25), [Currency](Currency.md) (22), [VaultFloor](VaultFloor.md) (20), [Sectors](Sectors.md) (18), [PanelPieces](PanelPieces.md) (17), [TimeChart](TimeChart.md) (16), [SankeyPane](SankeyPane.md) (16), [Sankey](Sankey.md) (15), [MoneyDraft](MoneyDraft.md) (14), [CapitalFlows](CapitalFlows.md) (12), [SectorScreen](SectorScreen.md) (10), [BuildScreen](BuildScreen.md) (9), [PartnersView](PartnersView.md) (9), [Good](Good.md) (8), [Pieces](Pieces.md) (7), [HistoryScreen](HistoryScreen.md) (7), [ChartModel](ChartModel.md) (6), [HistorySave](HistorySave.md) (6), [Sector](Sector.md) (5), [TradeRiver](TradeRiver.md) (5), [TradeFlow](TradeFlow.md) (5), [FreightView](FreightView.md) (4), [EconomyManager](EconomyManager.md) (3), [UserInterface](UserInterface.md) (2), [PartnersPage](PartnersPage.md) (2)... and 26 more

**Used by (14):** [AlertsScreen](AlertsScreen.md), [BankScreen](BankScreen.md), [BorrowBench](BorrowBench.md), [FinancesScreen](FinancesScreen.md), [Frame](Frame.md), [KeptBench](KeptBench.md), [MoneyBench](MoneyBench.md), [PagePictures](PagePictures.md), [PartnersPage](PartnersPage.md), [PolicyScreen](PolicyScreen.md), [SummaryScreen](SummaryScreen.md), [TradePanel](TradePanel.md), [UserInterface](UserInterface.md), [VaultTable](VaultTable.md)

## Sections

| line | section |
|---:|---|
| 119 | TRADE & THE WORLD (0.7.35): THE FRAME |
| 250 | · one way to write each number |
| 311 | · the frame |
| 532 | · the five figures |
| 699 | · the screen's own pieces |
| 919 | THE OVERVIEW (0.7.35; the landing's four rows until then; redrawn in UX22, mockup 14 of study UX19C) |
| 1106 | · what we trade, as bars |
| 1477 | · the three gauges |
| 1544 | THE MONTH (0.7.35; "The picture" and "The two accounts" until then) |
| 1816 | · the river |
| 1848 | · what is held where |
| 1944 | · the statement, under details |
| 2048 | WHAT WE TRADE (0.7.35; "In and out" and "Since founding" until then) |
| 2150 | · the goods by partner, and the month beside them (UX22, mockup 19) |
| 2468 | · THE BAND IN LEGS (FR4, 2026-10-20) |
| 2781 | THE VAULT AND THE $ (UX22, mockup 15 of study UX19C; The currency and The reserves until then) |
| 3040 | UX22: The currency is no page: its cards are the vault page's, drawn by vaultPage() under the cover and beside the te... |
| 3282 | · what moved it |
| 3706 | · where the fundamentals hold it |
| 3925 | · what the rate is doing |
| 3993 | UX22: The reserves is no page either: whoseCard, leaveCard, movedCard and the exchange are the vault page's (vaultPag... |
| 4251 | · the exchange |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 135 | `TradeScreen.OVERVIEW` | `"Overview", GOODS = "What we trade", PARTNERS = "Partners", VAULT = "The vaul...` | The four pages (UX22; six until then): the Overview, What we trade, Partners (since WN6) and The vault and the $, which The currency and The reserves became. |
| 138 | `TradeScreen.MONTH` | `"The month", CURRENCY = "The currency", RESERVES = "The reserves"` | The three pages that stopped being pages (UX22): The month is the Overview's card, The currency and The reserves the vault's. |
| 141 | `TradeScreen.PAGES` | `{ OVERVIEW, GOODS, PARTNERS, VAULT }` | The pages as the strip lists them. |
| 160 | `TradeScreen.PAGE_ICONS` | `{ Icons.OVERVIEW, Icons.LORRY, Icons.FLAG, Icons.VAULT }` | ...and each one's icon: the tiles, the lorry, the flag, the vault. |
| 175 | `TradeScreen.TRADE_HOME` | `OVERVIEW` | The page the tab opens on, and the one the rail's trade icon resets to. |
| 190 | `TradeScreen.TRADE_MONEY_PAGES` | `{ "The rate", "What is moving it" }` | The currency's two pages until 0.7.35: a door that names the first lands on The currency. |
| 193 | `TradeScreen.TRADE_VAULT_PAGES` | `{ "What is yours", "Cover", "Exchange" }` | The reserves' three pages until 0.7.35: a door that names the first lands on The reserves. |
| 234 | `TradeScreen.FRAME_CHROME` | `200` | How much of the stage the fixed frame takes above the page's scroller - the head, the chips and the five figures - until the frame is laid out and its own height is read. |
| 237 | `TradeScreen.STAGE_REST` | `36` | What the menu spends around the frame and the page: its padding over and under them and the gap between, and the four pixels of slack its height is held to (UserInterface's rootMenu) - BankScreen's, for the same frame. |
| 240 | `TradeScreen.GROW_MILLIS` | `500` | How long the bars take to grow out of their axis when a month lands. |
| 243 | `TradeScreen.OVERVIEW_GOODS` | `8, PAGE_GOODS = 12` | The Overview shows this many goods; What we trade this many before "+N more" (the spec's D6). |
| 246 | `TradeScreen.EXCHANGE_CARD` | `"#exchange", HOLDINGS = "#holdings", FORCES = "#forces", DEBT = "#debt", LEAV...` | The scroll targets a door can land on. |
| 473 | `TradeScreen.BOUND_TO_FRAME` | `"trade.frame", BOUND_TO_SCROLLER = "trade.scroller"` | The key in a kept scroller's properties for the frame its height is bound to, and in a kept page's for the scroller its width is bound to (frameOver()). |
| 489 | `TradeScreen.LEAD_INFO` | `"What the city sells, what it buys, and what it owes in somebody else's money...` | The tab's (i): the landing's lead (the spec's L2), and what the Overview shows. |
| 495 | `TradeScreen.PAGE_INFO` | `{ "What the city sells abroad and what it buys, good by good or business by b...` | Each page's (i), in PAGES' order after the Overview: what it holds (the landing's row blurbs until 0.7.35). |
| 543 | `TradeScreen.NOT_COUNTED` | `"not counted yet"` | What a figure of the month says until a month has turned since the city was loaded or founded (ForeignAccounts.isMonthCounted()). |
| 546 | `TradeScreen.NOT_COUNTED_NOTE` | `"since the city was founded, or loaded from a save before 0.7.46: a month on,...` | ...and its note. |
| 941 | `TradeScreen.OVERVIEW_DOCK` | `"trade-overview"` | The Overview's partners, docked beside the panel (PageDock). |
| 1101 | `TradeScreen.GAUGES_INFO` | `"Always here, deliberately understated, and the same three every month - so a...` | The section's (i): the banner's reason (the spec's L8). |
| 1280 | `TradeScreen.PANEL_NAMES` | `140, PANEL_NET = 70` | The names' and the net column's widths in the panel's mirrored bars (UX12). |
| 1283 | `TradeScreen.TRADE_INFO` | `"Every good the city's businesses sold abroad and bought abroad this month, f...` | WHAT WE TRADE's (i). |
| 1291 | `TradeScreen.NOTHING_CROSSED` | `"Nothing crossed the city's edge this month.No exports, no imports, nothing "...` | The empty month's whole (the spec's M2). |
| 1361 | `TradeScreen.PUMP_WORDS` | `String.format("The grocers' filling stations buy the drivers' petrol at whole...` | Petrol's popover, under the pump price (0.7.83): where it comes from - the fuel duty on the sign since 0.7.103. |
| 1367 | `TradeScreen.FREIGHT_AFTER_LOAD` | `"Not counted yet: the railway's freight on each good is struck when the month...` | The prices before a month is counted - a city just founded, or loaded from a save before 0.7.46 (the spec's B14; a newer save carries the month's trade the freight is struck on, A1). |
| 1392 | `TradeScreen.RATE_INFO` | `"How many of the city's dollars one US dollar costs.Higher is a weaker curren...` | THE CURRENCY's (i): the unit, and parity (the spec's Q1, Q3). |
| 1399 | `TradeScreen.REAL_USD_INFO` | `"The game has two US dollars.The one above is the in-game one, whose prices m...` | The real 2015 US$'s (i) (D29): the game has two US dollars, and this is the one the nations' output is counted in. |
| 1405 | `TradeScreen.STRUCK_INFO` | `String.format("What the city's traded goods are priced at: the dock's imports...` | THE RATE's line for the D$ the goods are struck at (AN2): what the traded goods are priced at, and how it follows the rate (AN1's PASS_THROUGH). |
| 1412 | `TradeScreen.REAL_EFFECTIVE_INFO` | `"The city's dollar against the moneys of the nations it trades with, each wei...` | The real effective rate's (i) (D29). |
| 1418 | `TradeScreen.WEIGHS_NAMED` | `4` | How many partners the line under the real effective rate names before it says how many more there are (WN5b). |
| 1498 | `TradeScreen.COVER_SCALE` | `ForeignAccounts.COMFORTABLE_COVER * 2` | The cover gauge's scale: twice the comfortable line, a year of imports. |
| 1525 | `TradeScreen.PARITY_SCALE` | `ForeignAccounts.PARITY_FAR * 1.5` | The parity gauge's scale either side: half as far again as PARITY_FAR, so the red band shows. |
| 1528 | `TradeScreen.COVER_INFO` | `String.format("Import cover is the oldest test there is: if every dollar of "...` | The gauges' (i)s: what each one measures (the cover sentence, the spec's C1; the others the landing's notes). |
| 1534 | `TradeScreen.BACKING_INFO` | `String.format("The vault against the foreign money parked in the city's bank,...` | ...the backing gauge's: the vault against the money that can leave, and where a run becomes likely. |
| 1538 | `TradeScreen.PARITY_INFO` | `String.format("How far the rate sits from parity - where a basket costs the s...` | ...and the parity gauge's: the one parity rule's two lines, and where else they are read. |
| 1562 | `TradeScreen.NOTHING` | `.0005` | Under half a dollar is nothing: a step that small is named, not drawn. |
| 1627 | `TradeScreen.CURRENT_INFO` | `"What the city earned from the world by selling it things, less what it spent...` | The current account's note (the spec's A1). |
| 1632 | `TradeScreen.FINANCIAL_INFO` | `"Borrowing abroad and foreign money parking here are both inflows, and neithe...` | The financial account's note (A2). |
| 1637 | `TradeScreen.INCOME_INFO` | `"Interest and dividends: what the businesses' and the households' paper abroa...` | The income line's note (B3). |
| 1642 | `TradeScreen.SURPLUS_INFO` | `"A surplus month: the world owes the city a little more than it did, and that...` | The month's closing words (the spec's D17). |
| 1646 | `TradeScreen.DEFICIT_INFO` | `"A deficit month has to be settled in somebody else's money: out of the vault...` | ...and a deficit month's. |
| 1758 | `TradeScreen.MONTH_INFO` | `"Every dollar that crossed the city's edge this month, and which way.Steps: e...` | The hero's (i). |
| 1764 | `TradeScreen.NOT_SAVED_INFO` | `"The month's flows across the edge - what was sold and bought abroad, the inc...` | Why a city reads nothing yet (the spec's B1): founded, or loaded from a save before 0.7.46, which did not carry the month's flows (D4, built as A2). |
| 1770 | `TradeScreen.HAND_INFO` | `"Below the line, and deliberately: an intervention does not earn or spend any...` | The treasury's hand (the spec's A6). |
| 1775 | `TradeScreen.VALUATION_INFO` | `"%s of foreign claims were written off this month.It improves what the city o...` | The valuation change (M5, A4; D15: a chip, not an alert). |
| 1783 | `TradeScreen.VALUATION_LOSS_INFO` | `"%s of the city's claims abroad were lost this month - a short closed for not...` | ...and the valuation that goes against the city (LF1c): a short closed for nothing leaves its buyers with a claim on the world gone, the world let off, so a month's valuation can net under nothing. |
| 1840 | `TradeScreen.RIVER_INFO` | `"Band width is money.The two sides balance because they must: what came in an...` | The river's foot (the spec's section 4: one line, the rest in the (i), no colour named). |
| 1846 | `TradeScreen.DEFAULT_TIP_MILLIS` | `1000` | How long a tooltip waits before it shows when the code names no delay: JavaFX's own default, a second (what Tooltip.install gave the river's bars). |
| 1938 | `TradeScreen.HOLDINGS_INFO` | `"The stocks the flows add up to - the rough shape of an international investm...` | The holdings' (i) (the spec's A5). |
| 2156 | `TradeScreen.GOODS_MONTH` | `"goods:month"` | The goods-by-partner Sankey draws the month rather than the year while this key is in openLines (the fold keys' own home, so a redraw on the clock and the page's leaving and coming back keep it); the year is the defau... |
| 2159 | `TradeScreen.PARTNERS_WIDE` | `742, PARTNERS_TALL = 470` | The goods-by-partner Sankey's width in the wide page (mockup 19's 742 px), and its least height: five columns of labels need room. |
| 2162 | `TradeScreen.CARD_AROUND` | `26` | What a card spends around the drawing it holds: its padding (12 a side) and its edge, so the river beside the goods takes what is left of the page. |
| 2165 | `TradeScreen.PANEL_HEADS` | `List.of("FROM", "BOUGHT", "CITY", "SOLD", "TO")` | The column heads over the partners' Sankey in the panel, where its five columns stand about 50 px apart and TradeFlow.HEADS run over each other. |
| 2168 | `TradeScreen.LABEL_SLACK` | `12` | What a name's label gives up out of the room its column leaves it: the halo's padding and the pane's own margin, so the name is one line and the figure under it is not cut. |
| 2213 | `TradeScreen.BY_PARTNER_INFO` | `"What the city bought abroad and sold abroad, good by good and nation by nati...` | The card's (i): what the Sankey shows and where the year's cells come from. |
| 2362 | `TradeScreen.RECORD_INFO` | `"One month says whether a mill was staffed.The run says whether the city earn...` | The record's sentence (the spec's H1). |
| 2425 | `TradeScreen.WORLD_INFO` | `"Every world price is quoted in the world's money and converted at the rate.S...` | The world prices' note (the spec's G3). |
| 2486 | `TradeScreen.BAND_LEGS_INFO` | `"Between what the world pays for a good and what it charges to bring one in "...` | The card's (i): the legs, who each is paid to, and the two readings. |
| 2497 | `TradeScreen.NO_BAND` | `"No good the city trades has both a world buyer and a world seller yet, so th...` | The card's line while no good has a band: the world will not both buy and sell anything the city makes. |
| 2501 | `TradeScreen.NO_BAND_TRADE` | `"Nothing has crossed the edge in the month the books last struck, so there is...` | ...and while the books have no trade to weigh it by (a city just founded, or a month with nothing across the edge). |
| 2660 | `TradeScreen.BandBar.BAND` | `26` | The bar's height, in pixels: 26, the Freight page's LegBar's. |
| 2798 | `TradeScreen.FLOOR_DOCK` | `"trade-vault"` | The floor's dock (PageDock): the order's choices beside the panel while the vault page is in it. |
| 3022 | `TradeScreen.FLOOR_INFO` | `String.format("A standing order to keep %d or %d months of imports in the vau...` | THE FLOOR's (i): what the order is and what stops it. |
| 3114 | `TradeScreen.PANEL_RATE_TALL` | `200` | How high the rate's plot is in the panel, under the title, the span chips and the legend. |
| 3276 | `TradeScreen.FAIR_INFO` | `String.format("The fair level is where the fundamentals alone put the currenc...` | The fair-level gauge's (i): what the level is and why its gauge has no verdict. |
| 3323 | `TradeScreen.FORCE_LANE` | `104, FORCE_FIGURE = 64` | The width of a force's bar in the panel, its centre line in the middle, and of its figure. |
| 3633 | `TradeScreen.HOLD_INFO` | `"The part of the month's move the vault's hold made: under a peg the rate sta...` | THE HOLD's (i): what it is, why the six do not stand on their own under it, and what it is outside a band and a peg. |
| 3652 | `TradeScreen.FORCES_INFO` | `"These parts add to the month's move, in log points of the rate.Parity's tren...` | The forces card's (i): the parts and what each is, the world's among them, and under a band or a peg the hold. |
| 3662 | `TradeScreen.TREND_INFO` | `"The city's price level against the world's, on the basket with rent held to ...` | ...and each force's own (i): what it is, and the dials behind it. |
| 3665 | `TradeScreen.REAL_RATE_INFO` | `String.format("A real rate over the world's brings money here and holds the "...` |  |
| 3670 | `TradeScreen.BALANCE_INFO` | `String.format("A year of the current and the financial account together, agai...` |  |
| 3674 | `TradeScreen.COVER_FORCE_INFO` | `String.format("An empty vault costs the currency a %.0f%% discount, falling t...` |  |
| 3677 | `TradeScreen.INTERVENTION_INFO` | `String.format("Dollars the treasury buys cheapen the currency and dollars it ...` |  |
| 3684 | `TradeScreen.WORLD_FORCE_INFO` | `String.format("The dollar's own swing against every money, money running to s...` |  |
| 3695 | `TradeScreen.MARKET_INFO` | `String.format("The currency's own swing, drawn from the city's seed so the sa...` |  |
| 3700 | `TradeScreen.GATE_INFO` | `String.format("How much of the market's swing and of the fundamentals - the r...` | The gate's (i): what it lets through, and what it does not gate. |
| 3892 | `TradeScreen.FUNDAMENTALS_INFO` | `"The rate built up from parity, one step at a time, each row the rate after "...` | The steps card's (i): how to read the table. |
| 3900 | `TradeScreen.RULE` | `String.format("The rate is parity's trend, times where the fundamentals put t...` | THE RULE, folded at the page's foot: the board's paragraph in the model's words and dials. |
| 3988 | `TradeScreen.VAULT_MOVED_INFO` | `"The vault is kept in dollars, so its dollar figure stays put and its local f...` | What the currency does to the vault (the spec's E2 note, both ways). |
| 4060 | `TradeScreen.ONE_POT_INFO` | `"The vault is one pot — the game does not tag a dollar as borrowed or earned,...` | WHOSE IT IS's (i) (the spec's R4, and B11: the method's name is out of it). |
| 4334 | `TradeScreen.MONEY_CHIP` | `{ "US$", "Euro", "Yen", "Pound", "Yuan", "C$", "A$", "Franc", "Gold" }` | The names on the exchange's chips (WN4), in ForeignAccounts' order: WorldMoneys.EIGHT's, then gold's (GD2, the ninth, in ounces). |

## Fields (state)

| line | field | says |
|---:|---|---|
| 79 | `final UserInterface ui` | The window this screen draws into: its game, its root, its clearMenu(). |
| 82 | `final PartnersPage partners` | The Partners page and the nation's behind it (WN6): its choices - the nation, the span, the good - survive the redraw in its fields. |
| 85 | `private final VaultTable vault` | The reserves in eight (WN6): the vault's table of the eight moneys and the years behind it. |
| 94 | `final Kept.Pool pool` | The nodes this screen made at its last draw, handed back to it at the next (KP6; study UP4, docs/studies/spec-screens-in-place.md). |
| 178 | `String tradePage` | The page open: one of PAGES. |
| 187 | `String tradeArea` | A page asked for by name from outside, read once and then null: the nine pages lived under four areas until 0.7.35, and FinancesScreen's doors still set the area ("The currency", "The reserves") with its first page (T... |
| 196 | `final Set<String> openLines` | What the player has opened - a fold, the goods past the first twelve - by key, so a redraw on the clock leaves it open. |
| 199 | `boolean showRiver` | The month page draws the river rather than the steps (the spec's D2: the steps lead, the river one toggle away), kept while the game runs. |
| 202 | `boolean byBusiness` | What we trade draws a row a business rather than a row a good (D19), kept while the game runs. |
| 205 | `boolean tradeBuying` | The exchange: buying foreign money rather than selling it, and how much is asked, in local money. |
| 206 | `MoneyDraft tradeExchange` |  |
| 209 | `String tradeMoney` | ...and in which money (WN4): a code of the nine (the eight and "XAU"), or null for the reserve mix when buying and the largest holding when selling. |
| 212 | `private String scrollTarget` | Where the page is to be scrolled to once it is drawn - a card's key - or null for its top. |
| 215 | `private Good popGood` | A good whose popover opens once What we trade is drawn - an Overview row's click - or null. |
| 218 | `final Map<String, Node> targets` | The nodes a door on this tab can scroll to, by key, as the page draws them. |
| 221 | `javafx.scene.control.ScrollPane body` | The page's scroller. |
| 224 | `final TradePanel panel` | The tab in the panel (UX12). |
| 227 | `private final ChartModel rateWindow` | The currency chart's window and the lines its legend has hidden, kept across the month's redraw so a chart dragged back stays where it was put. |
| 228 | `private final Set<String> rateHidden` |  |
| 231 | `private int drawnMonth` | The month the tab last drew: a new month landing is when its figures count up and its bars grow. |
| 1822 | `final SankeyPane.Camera riverCamera` | Where the river is looked at from (UX24): the view's, never the model's - kept while the game runs, never saved, so the clock's redraw keeps the zoom and the place, and back to fit when the player picks the river. |
| 2171 | `final SankeyPane.Camera partnerCamera` | Where the goods-by-partner Sankey is looked at from (the view's, kept while the game runs, never saved): back to fit when the span changes. |
| 2661 | `private List<TradeBand.Piece> pieces` |  |
| 2662 | `private double scale` |  |
| 2663 | `private boolean named` |  |
| 2665 | `private String shape, laidOut` | What the parts were made for at the last set() (see shapeOf()), and what the layout read (see layoutKey()): null before the first. |
| 2666 | `private final Region track` |  |
| 2667 | `private final List<javafx.scene.shape.Rectangle> blocks` |  |
| 2668 | `private final List<Label> labels` |  |
| 2801 | `boolean floorOpen` | The floor card is open (the chip in the cover's card opens it), and the order as it is staged: the months and the share chosen, not yet kept. |
| 2802 | `int floorMonths` |  |
| 2803 | `double floorShare` |  |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 76 | 4566 | **type** `final class TradeScreen` | The Trade & the world tab: how the city stands against the world this month - what it sells and buys abroad, the month's balance of payments, what a US dollar costs and which way it is going, and the vault - on an Ove... |
| 87 | 5 | `TradeScreen(UserInterface ui)` |  |
| 97 | 3 | `void forget()` | Every node is made new at the next draw: another city opened (UserInterface.anotherCity()). |
| 102 | 16 | `void leaveCity()` | Another city opened (UserInterface.leaveTheLastCity()): nothing is asked at the exchange, no nation is open - a number names another there - no month drawn, the charts back on their range, and the river at fit (UX24). |

### TRADE & THE WORLD (0.7.35): THE FRAME (lines 119-249)

| line | len | member | says |
|---:|---:|---|---|
| 148 | 1 | `static String pageWords(String page)` | A page's name as the strip, the head and the crumbs write it: the vault's names the city's own money (Money.ours(), "The vault and the kr" where the money is the Krona), the rest as they are. |
| 151 | 4 | `static String pageOfWords(String words)` | ...and back: the page a strip's words name (the words themselves where none does). |
| 157 | 1 | `static String moneyHead()` | The money's cell's head, on the Overview and the vault page: "THE $", "THE kr" (pageWords()' WHY). |
| 163 | 5 | `static String pageOf(String name)` | The page an old name (The month, The currency, The reserves) is on now; any other name is its own page. |
| 170 | 3 | `static String partOf(String name)` | The card of that page an old name's figure is on (a door that names only the old page lands on it); null for a name that is no old page's. |

### one way to write each number (lines 250-310)

| line | len | member | says |
|---:|---:|---|---|
| 253 | 1 | `String sym()` | The city's sign, for the tab's prose. |
| 256 | 1 | `String d(double thousands)` | Local money: "$2.4M", "−$725k". |
| 259 | 1 | `String dFull(double thousands)` | ...the same since UX8, as Money.moneyFull() is. |
| 262 | 1 | `String signedD(double thousands)` | ...signed, as a movement: "+$1.2M", "−$3.5M", "$0". |
| 265 | 1 | `String unitD(double thousands)` | A price a unit: "$29.6k", "$1.31". |
| 268 | 1 | `String perUsd(double rate)` | An exchange rate with its unit, the header's way: "$0.7072 per US$" (the spec's B4). |
| 271 | 1 | `private MoneyReform mr()` | The moneys' units (CUR1): the model keeps every foreign figure in its money's founding unit and a screen shows and reads them through this. |
| 274 | 6 | `private static double[] scaled(double[] series, double factor)` | A history series of founding units, in today's: every point times `factor` (the series itself is kept as it was; NaN stays NaN). |
| 282 | 5 | `String oneOfOurs()` | One of ours in theirs: "$1 = US$1.41", "$1 = US¢0.27" for a currency worth under a cent of theirs. |
| 289 | 4 | `static String parityWords(ForeignAccounts fx)` | How far from parity, in words: "26.2% stronger than parity", "at parity", "held fixed" - and "1.2M times parity" for a rate at its guard (farFrom()). |
| 295 | 3 | `static String parityTone(int level)` | A parity level's colour: plain near, the watch amber, far red (ForeignAccounts.parityLevel()). |
| 300 | 3 | `static String coverTone(int level)` | A cover level's colour: red thin, amber under comfortable, plain over it (ForeignAccounts.coverLevel()). |
| 305 | 5 | `static String moveWords(double move)` | A move as a fraction, in words with its direction - a rate up is a weaker currency: "0.229% weaker", "0.142% stronger", "no move". |

### the frame (lines 311-531)

| line | len | member | says |
|---:|---:|---|---|
| 319 | 24 | `void showForeignMenu()` | The tab's entry point: the Overview, or the page the player was on. |
| 351 | 42 | `void drawPage()` | The page itself, put in the window through setPage(): what keepMenu runs as a kept draw from the pool, and what KeptBench runs kept and built new for KeptCheck - the page `tradePage` names (a nation's, on Partners, wh... |
| 395 | 8 | `void sections(VBox p, boolean fresh)` | The page open, in the panel's column or the wide page's. |
| 405 | 4 | `void open(String page)` | One of the six pages, at its top: a chip picked, or a door. |
| 411 | 4 | `void openNation(int nation)` | A nation's page on Partners (the map card's "Its trade with us", the Overview's partners strip, a row of the table), at its top. |
| 417 | 8 | `void open(String page, String target)` | ...scrolled to a card on it (the doors land where the figure is taken apart). |
| 431 | 3 | `private void toTop()` | The page on show scrolled to its top (KP6): a chip or a door picked draws its page from the top, and another page is a scope of its own with a scroller of its own, which opens there; but the page the pick names may be... |
| 436 | 1 | `void openOverview()` | The Overview, at its top. |
| 439 | 5 | `void openExchange(boolean buying)` | The exchange card, buying or selling - an ask the other way cleared: the import cover alert's "Buy reserves". |
| 446 | 25 | `private void frameOver(VBox frame, VBox page)` | The fixed frame over a scrolling page, at the page's width, the page as tall as what is left under the frame as laid out (BankScreen's). |
| 476 | 11 | `void scrollTo(Node target)` | Scroll the page to a node on it (InfrastructureScreen's). |
| 507 | 4 | `static String pageInfo(String page)` | A page's (i) by its name. |
| 517 | 5 | `HBox head()` | The head: "Trade & the world" with the business violet's swatch, or the breadcrumb "Trade › The currency", "Trade" a way back to the Overview; at its right a door to City History on the page's own lines. |
| 524 | 7 | `void overTheYears()` | City History, on the open page's own lines. |

### the five figures (lines 532-698)

| line | len | member | says |
|---:|---:|---|---|
| 535 | 6 | **type** `record Cell(String label, String value, String note, String tone, String where, String figure, String brief)` | One figure of the strip, worked out without drawing it: its label, its figure, its note, its colour, and where its click goes; `figure` and `brief` are the figure and the note in the panel's width (UX12). |
| 536 | 1 | `Cell(String label, String value, String note, String tone, String where)` _(in TradeScreen.Cell)_ |  |
| 539 | 1 | `Cell narrow(String figure, String brief)` _(in TradeScreen.Cell)_ | ...with the panel's own. |
| 553 | 27 | `List<Cell> kpiCells()` | THE FOUR of the Overview (UX22; the five that stood over every page until then; pure: the probe reads them as the page shows them). |
| 582 | 6 | `private Cell dollarCell()` | THE $ (UX22; THE CURRENCY until then): the rate, and how far it is from parity in the parity rule's colour (D8). |
| 593 | 16 | `List<Cell> vaultCells()` | THE FOUR of the vault page (UX22; pure): what it holds, in the cover's colour (red under THIN_COVER, amber under COMFORTABLE_COVER: B10's green over a red alert gone), what it must pay for, the $, and the money that c... |
| 611 | 3 | `Runnable[] kpiDoors()` | Where each of the Overview's four goes. |
| 616 | 3 | `Runnable[] vaultDoors()` | ...and each of the vault's. |
| 625 | 32 | `Node figuresFour(List<Cell> four, Runnable[] go, int dollar, boolean counted, boolean fresh)` | A page's four figures (UX22): in the panel PanelPieces' cells, each a door; wide the limit cells of the old strip, each a door too. |
| 663 | 11 | `private void countFrom(VBox cell, HistorySave h, String series, double now, boolean counts)` | A cell's figure counted up from the month before's, History's second-last point (SectorScreen.countUp()) when `counts`; else (KP6) the count the last draw gave the figure stopped, for a draw that does not count - a cl... |
| 676 | 5 | `String rateMove()` | The rate's move on last month, from History's last two points: "▲ 0.100% weaker this month"; null with fewer than two or no move to three places (the spec's section 5). |
| 683 | 15 | `static VBox actionCard(String svg, String tone, String title, String line, String whole, Node act)` | One action card: its icon square, its title, one line with the whole behind an (i), and its door (null: none), on the raised ground with a 3 px top edge in `tone` (BankScreen's). |

### the screen's own pieces (lines 699-918)

| line | len | member | says |
|---:|---:|---|---|
| 702 | 3 | `static Label words(String text, double size, String tone)` | Words that wrap, at a size, in a colour. |
| 707 | 7 | `static Label wordsIn(String text, String style)` | Words that wrap, in a style of their own (KP2b: a total's, strong): made so, not made in the plain style and set again. |
| 716 | 7 | `static Label figure(String text, double size, String tone)` | A figure that is never cut, at a size, in a colour. |
| 725 | 17 | `static HBox cardHead(String svg, String colour, String title, String info, Node right)` | A card's head: its icon in a square tinted in its colour, its title in capitals, an (i) when `info` is not null, and at its right `right` (null: nothing) - BankScreen's. |
| 744 | 7 | `static VBox card(Node...rows)` | A card on Build's ground: RAISED, radius 8, a 1 px edge, padding 12. |
| 753 | 4 | `static String cardStyle(String edge)` | The card's ground, with its edge in a colour. |
| 763 | 12 | `static VBox doorCard(Runnable go, Node...rows)` | A card that opens somewhere: the accent edge under the pointer, and a click goes. |
| 777 | 3 | `static HBox cardLine(String label, String value, String tone)` | A line of a card: words at the left, wrapping, and a figure at the right. |
| 782 | 14 | `static HBox cardLine(String label, String value, String tone, String info)` | ...with an (i) after its words. |
| 798 | 3 | `static HBox noteLine(String shown, String whole, double wide)` | A muted line with its whole behind an (i), wrapping at `wide`. |
| 803 | 4 | `static Node line(String text, String whole)` | A plain line of words in a card, wrapping, with its whole behind an (i) when `whole` is not null. |
| 809 | 4 | `private Node said(String text, String whole)` | A line of a card with its whole behind an (i): wrapping at the card's width where the page is the panel's (UX12), else as line() does. |
| 815 | 1 | `static Label muted(String text)` | ...muted. |
| 818 | 5 | `static Label quiet(String text)` | A heading's quiet words at its right, never cut (Pieces.hint() at its own width). |
| 825 | 9 | `static HBox chipInfo(String text, String colour, String whole)` | A chip, and after it an (i) holding `whole` when that is not null. |
| 836 | 5 | `static FlowPane chips(Node...cs)` | A row of chips, wrapping. |
| 843 | 6 | `static VBox column(Node...rows)` | A statement column, for a fold: the old rows at their old width. |
| 851 | 3 | `static Label statementNote(String text)` | A statement's note in a scope of its own (KP6): a note drawn only sometimes, or a table's rows in a number that changes, shifts no label after it. |
| 856 | 3 | `HBox openWide(String line, String key)` | "Open wide" over a table the wide page has under a fold (UX12): the press opens the fold too, so what it named is on show. |
| 861 | 4 | `VBox fold(String key, String caption, java.util.function.Supplier<Node> inside)` | A fold kept on this screen: "details ▸ caption". |
| 871 | 4 | `static<R extends Region> R alone(R card)` | A card placed by itself in the page's column: its own height again. |
| 877 | 12 | `static GridPane row(Node...cards)` | Cards side by side in equal columns, each as tall as the tallest. |
| 891 | 1 | `static HBox swatch(String colour, String name)` | A key's entry: a swatch and a name. |
| 894 | 5 | `static FlowPane keyRow(Node...entries)` | A row of a key: entries with a gap, wrapping. |
| 901 | 3 | `static Segment seg(double amount, String colour, String tip)` | A stretch of a segment bar with its tooltip. |
| 906 | 1 | `Sector sector(String key)` | A sector by its key, or null. |
| 909 | 4 | `void openSector(String key)` | One business's books, on its Operations page (Sectors › it). |
| 915 | 3 | `HBox sectorDoor(String words, String key)` | A door to one business: a pill in the business violet with its icon. |

### THE OVERVIEW (0.7.35; the landing's four rows until then; redrawn in UX22, mockup 14 of study UX19C) (lines 919-1105)

| line | len | member | says |
|---:|---:|---|---|
| 943 | 40 | `void overviewPage(VBox page, boolean fresh)` |  |
| 985 | 5 | `void openStatement()` | The statement of the month, on the wide page with its fold open (the door "The month"): the panel's press widens the page first. |
| 992 | 1 | **type** `record Verdict(String head, String tone, String tag, int red)` | What the verdict says, worked out without drawing it (pure: the probe reads it): its headline, its colour (null: none), its tag, and how many of the three gauges are red. |
| 999 | 21 | `Verdict verdict(boolean vault)` | THE VERDICT (pure): the three gauges a shock is judged on, each at the colour it already had - red under THIN_COVER, red under PANIC_BACKING, red past PARITY_FAR - and the card red when two are. |
| 1022 | 27 | `private VBox verdictCard(boolean vault)` | THE VERDICT: the headline and its tag over the three gauges in a row, each a door to the card that takes it apart. |
| 1051 | 14 | `private VBox gaugeColumn(String name, Gauge g, double[] edges, String[] tones, String lines, String info, Runnable go)` | One gauge of the verdict: its name, its reading in its colour, its band with the city's mark on it, and its verdict word with the lines the band stands on. |
| 1067 | 17 | `private Node doorsRow()` | The four doors that replace the six tabs: the month's statement, what we trade, the partners, the vault and the $, each with its headline and a line of what is behind it. |
| 1086 | 13 | `private VBox doorTile(String svg, String name, String headline, String tone, String line, Runnable go)` | One door: its icon and name, its headline, and a line of what is behind it; each wraps, none is cut. |

### what we trade, as bars (lines 1106-1476)

| line | len | member | says |
|---:|---:|---|---|
| 1114 | 2 | **type** `record GoodRow(String icon, String name, double bought, double sold, double net, String tip, Good good, Str...` | One row of the goods or the businesses, worked out without drawing it (pure: the probe reads them): its icon, its name, what it bought and sold abroad, its net, its tooltip, and the good or the sector key it opens (on... |
| 1128 | 25 | `List<GoodRow> goodRows(Sectors.TradeByGood t)` | Every good that crossed the edge this month, largest side first (the spec's D6: a good with nothing either way is not a row), then what was bought abroad with no good behind it, by the sector that bought it, and since... |
| 1155 | 7 | `String goodTip(Sectors.GoodTrade g)` | A good's tooltip: what crossed each way, and who. |
| 1164 | 10 | `String whoWords(Map<String, Double> who)` | "Automotive D$288.4M, Manufacturing D$37.0M" - by sector, largest first. |
| 1176 | 4 | `static String who(String key)` | A buyer's or seller's name in words: a sector's key, "the households", since 0.7.85 "the city's reserve" (Sectors.CITY: its crude), and since PW1 "the power plants" (Sectors.UTILITY: their coal and upkeep). |
| 1182 | 3 | `static boolean hasPage(String key)` | ...and whether it has a sector's page to open: not the households, not the city (0.7.85), not the power plants (PW1). |
| 1192 | 19 | `List<GoodRow> businessRows(Sectors.TradeByGood t)` | A row a business (pure, the spec's D19): every sector that sold or bought abroad this month, off its statement's exports and imports, and the households' cars when they bought any - and their fuel (0.7.49), on the sam... |
| 1213 | 23 | `MirrorRows mirror(List<GoodRow> rows, String leftHead, String rightHead, boolean nets, boolean toPage)` | The rows as mirrored bars, each a click: a good's popover, a business's books. |
| 1242 | 36 | `VBox tradeCard(int shown, boolean fresh, boolean page)` | WHAT WE TRADE, as a card: the goods as mirrored bars, the first `shown` of them, the rest folded into one line; on the Overview a door to What we trade (a row there opens What we trade with its popover). |
| 1301 | 51 | `Node goodPopover(Good good)` | A good's popover (the spec's section 3): who sold it and who bought it, by sector; what the world pays for one and charges to bring one in, the market's own prices (GoodsMarket.exportPrice(), importPrice() - the railw... |
| 1354 | 5 | `static List<Map.Entry<String, Double>> sorted(Map<String, Double> who)` | Who, largest first. |
| 1375 | 15 | `String regimeLine()` | How the D$ is held, in one muted line, when it is not Lean (XR2; pure): "Held at a peg of D$1.300", "In a band of D$1.261-D$1.339", "Floating freely". |
| 1426 | 12 | `static String weighsWords(List<RealDollar.Weighed> weighed, Nations nations, boolean moneys)` | The line under the real effective rate (WN5b): "Weighs Germany 50% · Japan 25% · United States 25%", the WEIGHS_NAMED largest shares in whole percents, most weight first and a tie by nation number, then " · 12 more" f... |
| 1450 | 26 | `TimeChart rateChart(HistorySave h, ChartModel window, boolean main, double width, double height)` | The rate and parity on a chart: History's fxRate in the money blue and fxParity (recorded since 0.7.35; since XR1 the basket with rent held to a third) in its light step, and on the big one fxFair (recorded since XR1)... |

### the three gauges (lines 1477-1543)

| line | len | member | says |
|---:|---:|---|---|
| 1484 | 1 | **type** `record Gauge(String reading, String chip, String chipTone, double at, boolean muted)` | One gauge's words, worked out without drawing it (pure: the probe reads them): its reading, its chip and the chip's colour (null: none), where its mark sits (0 to 1), and whether the reading does not apply. |
| 1487 | 9 | `Gauge cover()` | Import cover on 0 to 12 months: red under THIN_COVER "crisis pricing", amber under COMFORTABLE_COVER "thin", green "comfortable" (pure). |
| 1501 | 10 | `Gauge backing()` | What backs the money that can leave, on 0 to 200%: red under PANIC_BACKING "a run likely", amber under 100% "thin", green "covered" (pure). |
| 1513 | 10 | `Gauge parity()` | How far the rate has run from parity, either side, on 0 to 1.5 times PARITY_FAR: "near" plain, "far" amber past PARITY_WATCH, "very far" red past PARITY_FAR (D8; pure). |

### THE MONTH (0.7.35; "The picture" and "The two accounts" until then) (lines 1544-1815)

| line | len | member | says |
|---:|---:|---|---|
| 1559 | 1 | **type** `record Walk(List<Step> steps, List<String> nothing)` | The walk worked out without drawing it (pure: the probe reads it): its steps, and the steps at nothing named in a line. |
| 1573 | 27 | `Walk monthWalk()` | THE MONTH'S STEPS (pure): sold abroad up, bought abroad down, the trade balance; the income from abroad, net - up in the money blue when the city received more than it paid, down in its darker step when it paid more (... |
| 1602 | 4 | `static void step(List<Step> steps, List<String> nothing, String name, double amount, String colour, String tip)` | A plain step, or its name in the line of nothing when it is under NOTHING. |
| 1608 | 3 | `static String incomeName(double received)` | The income line's name follows its sign (B3): received, or paid. |
| 1613 | 5 | `String signedFull(double thousands)` | "+D$1,234,567" or "−D$…", every digit. |
| 1620 | 5 | `String topGoods(Sectors.TradeByGood t, boolean sold)` | The two goods that moved most one way, for a tooltip and the river's note (the spec's B8: the words were static and untrue). |
| 1655 | 58 | `VBox monthHero()` | THE MONTH ACROSS THE EDGE: the two accounts as chips at the right, the toggle "steps · river", the picture, the month in one sentence, and the treasury's hand and the claims written off as chips when there were any. |
| 1720 | 24 | `private Node monthSteps(ForeignAccounts fx)` | THE MONTH, as steps (UX22, mockup 14): the current account on one scale from the axis - sold abroad up, bought abroad down, the income from abroad, then the current account itself, a column from the axis in the spent ... |
| 1746 | 10 | `private Node capitalLine(ForeignAccounts fx)` | The capital that paid for the current account, in a line: what came in, what went out, and the month's balance at the right. |
| 1788 | 3 | `static String valuationChip(double change, String shown)` | The chip for the month's valuation change, by its sign: claims written off in the city's favour, or lost against it. |
| 1793 | 3 | `static String valuationInfo(double change, String shown)` | The sentence behind that chip. |
| 1798 | 4 | `static String valuationNote(double change)` | The note under the statement's "Claims written off" line, by the sign of the month's valuation change. |
| 1804 | 3 | `static String forgivenChip(double forgiven, String shown)` | The chip for what has been written off since founding, by its sign: forgiven or settled in the city's favour, or net against it. |
| 1809 | 6 | `static String forgivenInfo(double forgiven)` | The sentence behind that chip. |

### the river (lines 1816-1847)

| line | len | member | says |
|---:|---:|---|---|
| 1829 | 9 | `VBox river(Sankey r, boolean narrow)` | THE RIVER (the Trade tab's since 0.6.x; on the one drawer since UX24): TradeRiver's Sankey, in three stages - what came in, THE MONTH, what went out - drawn by ui.SankeyPane at the panel's width or Wide's, a band of g... |

### what is held where (lines 1848-1943)

| line | len | member | says |
|---:|---:|---|---|
| 1858 | 60 | `VBox holdingsCard()` | WHAT THE CITY HOLDS ABROAD · WHAT THE WORLD HOLDS HERE: two bars on one scale - abroad, the businesses' paper, the households' and the vault; here, the city's shares in the world's hands, the businesses' bonds it hold... |
| 1920 | 3 | `private static void keyIf(VBox into, double amount, String colour, String name, String figures)` | A key line in the panel (UX12), where there is anything to say: a scope keyed by its name, so a part that comes or goes shifts no other. |
| 1925 | 11 | `static HBox keyLine(String colour, String name, String figures)` | A key's row: its swatch, its name, and its figures at the right. |

### the statement, under details (lines 1944-2047)

| line | len | member | says |
|---:|---:|---|---|
| 1955 | 92 | `VBox ledger()` | THE BALANCE OF PAYMENTS, as the statement it was (the old "The two accounts" page, verbatim but for these: the income line's label follows its sign, and the current account's note counts that line either way (B3); eve... |

### WHAT WE TRADE (0.7.35; "In and out" and "Since founding" until then) (lines 2048-2149)

| line | len | member | says |
|---:|---:|---|---|
| 2065 | 20 | `void goodsPage(VBox page, boolean fresh)` |  |
| 2087 | 57 | `VBox goodsHero(boolean fresh)` | The hero: the head with the toggle and its three figures, the bars, and the rest folded. |
| 2145 | 4 | `private String goodsHint()` |  |

### the goods by partner, and the month beside them (UX22, mockup 19) (lines 2150-2467)

| line | len | member | says |
|---:|---:|---|---|
| 2174 | 37 | `VBox byPartnerCard()` | THE GOODS ACROSS THE EDGE, BY PARTNER: PartnerTrade's year (or its month) as TradeFlow's Sankey, nations to goods to the city and back out, a nation a door to Partners. |
| 2223 | 13 | `private String byPartnerFoot(PartnersView.Table sums, boolean month, ForeignAccounts fx)` | The line under the drawing. |
| 2238 | 3 | `private void partnerDoor(String door)` | A node of the goods-by-partner Sankey tapped: a nation opens Partners. |
| 2247 | 24 | `static Sankey shortened(Sankey flow, double width)` | The partners' Sankey with each name held to the room its label has: SankeyPane's label box is a name over a figure and two lines tall, so a name that wraps cuts the figure under it. |
| 2273 | 27 | `VBox monthAcrossCard()` | THE MONTH ACROSS THE EDGE beside the goods: UX24's river as the Overview draws it, at the width the page leaves it wide. |
| 2302 | 8 | `private VBox riverBeside(Sankey r, double w)` | The river at a width of its own (river() draws the panel's or Wide's): the same Sankey, camera and door. |
| 2312 | 25 | `VBox tenYearsCard()` | THE LAST TEN YEARS: History's exports and imports abroad on one small chart, and the last twelve months in figures. |
| 2343 | 17 | `Walk recordWalk()` | SINCE FOUNDING (pure): sold, bought, the income from abroad - its name following its sign (B3: it read "paid abroad" for D$159.4B received) - capital, and the whole record, the model's balanceFromFlows(). |
| 2365 | 34 | `VBox sinceFoundingCard()` |  |
| 2408 | 15 | `VBox worldPrices()` | THE WORLD'S PRICES in one line (the spec's G3) and, under "details", every good the world trades with the city: what it pays for one and what it charges to bring one in - the market's own prices, freight in them (B5) ... |
| 2430 | 37 | `Node priceGrid()` | The grid under "details". |

### THE BAND IN LEGS (FR4, 2026-10-20) (lines 2468-2780)

| line | len | member | says |
|---:|---:|---|---|
| 2505 | 9 | `static String legColour(TradeBand.Part part)` | The colour of a leg's bar: the Freight page's mode colours where it has one, and a grey of its own for the world's margin. |
| 2516 | 28 | `VBox bandInLegsCard()` | THE BAND IN LEGS: the month's trade in the legs as one bar with its key, and under details each good's own gap. |
| 2546 | 5 | `static BandBar bandBar(List<TradeBand.Piece> pieces, List<String> tips, double scale, boolean named)` | A band's bar (KP6): a picture on a kept page is told its pieces by set(); anywhere else this is a new bar, as it was. |
| 2553 | 4 | `String wholeTip(TradeBand.Whole whole, TradeBand.Piece p)` | One leg's tooltip on the whole's bar: its name, its money, its share of the gap, and who is paid. |
| 2559 | 16 | `FlowPane bandKey(TradeBand.Whole whole)` | The bar's key: a swatch a leg - hatched where it is paid abroad - with its name, its money and its share of the band. |
| 2577 | 16 | `static javafx.scene.layout.StackPane legSwatch(TradeBand.Part part)` | A leg's key swatch: its colour, hatched over where the money is paid abroad (the Freight page's key). |
| 2595 | 51 | `Node bandGoods(TradeBand.Band band)` | Under details: a row a good - those that crossed first - its gap in legs as a share of what the world charges to bring one in, all on one scale. |
| 2658 | 122 | **type** `static final class BandBar extends javafx.scene.layout.Pane` | A band's bar: its pieces laid end to end to a scale (0 or less: their sum), each in its leg's colour and hatched where the money is paid abroad, each with a tooltip and, when asked, its name inside where it fits - the... |
| 2671 | 10 | `BandBar()` _(in TradeScreen.BandBar)_ | The track and the bar's own size, made once in its life; the pieces come with set(). |
| 2683 | 23 | `void set(List<TradeBand.Piece> pieces, List<String> tips, double scale, boolean named)` _(in TradeScreen.BandBar)_ | What the bar draws now: the pieces and each one's tooltip, the scale (0 or less: their sum), and whether the legs are named inside. |
| 2708 | 5 | `private String shapeOf()` _(in TradeScreen.BandBar)_ | What the parts depend on: whether the legs are named inside, and which leg each piece is. |
| 2715 | 5 | `private String layoutKey()` _(in TradeScreen.BandBar)_ | Every figure the layout reads, in one string: laid out again only when it differs. |
| 2722 | 30 | `private void build()` _(in TradeScreen.BandBar)_ | The parts made afresh, a block, a hatched stripe and (when named) a label a piece. |
| 2753 | 26 | `protected void layoutChildren()` _(in TradeScreen.BandBar)_ |  |

### THE VAULT AND THE $ (UX22, mockup 15 of study UX19C; The currency and The reserves until then) (lines 2781-3039)

| line | len | member | says |
|---:|---:|---|---|
| 2805 | 62 | `void vaultPage(VBox page)` |  |
| 2873 | 29 | `VBox coverCard()` | HOW LONG IT WOULD LAST (UX22, mockup 15): the cover on a band with the model's lines at THIN_COVER and COMFORTABLE_COVER months (the floor's own 3 and 6, VaultFloor.MONTHS_CHOICES), what the vault is against a month o... |
| 2904 | 10 | `private Node stepDoor(double months, double local)` | One of the exchange's steps: "to 3 months +$76.0B", a door that opens the exchange buying that sum. |
| 2916 | 6 | `private void askAt(double local, int epoch)` | A step's press: the exchange, buying, at that sum (the exchange holds it to the cash there is). |
| 2924 | 22 | `private HBox floorChip()` | The chip that opens the floor: "Keep a floor", and what the order says now - off, or its months. |
| 2948 | 5 | `private void stageTheOrder()` | The order as it stands, staged: what the floor card opens on. |
| 2955 | 1 | `static String monthsWords(int months)` | What a months choice says: "off", "3 months". |
| 2958 | 4 | `static String shareWords(double share)` | A share of the cash a month as it is written: "0.5%", "1%". |
| 2970 | 50 | `private VBox floorCard(boolean docked)` | A FLOOR UNDER THE VAULT (UX22, mockup 15): the standing order's choices - off, 3 or 6 months of imports (VaultFloor.MONTHS_CHOICES), and at most 0.5%, 1% or 2% of the treasury's cash a month (SHARE_CHOICES) - what it ... |
| 3029 | 10 | `private HBox howItIsSet()` | HOW IT IS SET (UX22): the regime in a line, and a door to the central bank's dials, where the currency's rule is set. |

### UX22: The currency is no page: its cards are the vault page's, drawn by vaultPage() under the cover and beside the te... (lines 3040-3281)

| line | len | member | says |
|---:|---:|---|---|
| 3079 | 33 | `private VBox overTime(HistorySave h, ForeignAccounts fx)` | The rate over time, beside THE RATE: the big chart on the tab's own window, with the notes on what History recorded since which build. |
| 3122 | 10 | `private static void panelToolbar(TimeChart chart)` | UX12: the big chart's toolbar is one row of the title, the legend and the span chips, which crushes the three in the panel's width. |
| 3142 | 69 | `VBox rateCard()` | THE RATE: what a US dollar costs at 28 px with its unit; one of ours in theirs; this month's move; the key to reading it (a rising figure is a cheaper currency); then two gauges of one scale either side of their centr... |
| 3213 | 8 | `private static HBox gaugeLine(String name, String info, Node verdict)` | A gauge's name with its (i) and its verdict chip at the right of them, in the panel (UX12). |
| 3223 | 4 | `static double gaugeAt(double deviation)` | Where a deviation sits on the two gauges, 0 to 1 across: the centre at nothing, PARITY_SCALE either side at the ends. |
| 3229 | 9 | `static HBox gaugeEnds()` | The two gauges' ends, named in the scale they share: "‹ 75% stronger" and "75% weaker ›". |
| 3240 | 7 | `static String compact(double v)` | A number past a thousand written short, so a currency at its guard fits a card: "1,234.5", "12,346", "1.2M", "1.0B". |
| 3249 | 5 | `static String farFrom(double deviation, String anchor)` | How far a rate sits from a level, in words: "8.3% weaker than the fair level", "at parity", and past a hundredfold "1.2M times parity" - the rate at its guard fits the card. |
| 3256 | 18 | `static String parityLineInfo(ForeignAccounts fx)` | The parity gauge's (i): which way the rate sits and what that does, then what parity is and what follows it (the spec's Q3). |

### what moved it (lines 3282-3705)

| line | len | member | says |
|---:|---:|---|---|
| 3294 | 27 | `VBox forcesCard()` | WHAT MOVED IT THIS MONTH (XR1; board 1): the month's move by force as the model struck it - parity's trend, the real rate, the balance, the vault's cover, interventions and the market (ForeignAccounts.getMoveTrend() a... |
| 3326 | 19 | `private static HBox forceHeads()` | The words over the bars' lane in the panel: which way each side of the centre line is (UX12). |
| 3350 | 43 | `private static HBox forceRow(Force f, double scale)` | One force in the panel (UX12): its name with its (i), which holds the month's sentence and what the force is, and at the right a small bar about a centre line, to the left where it made the {@code D$} stronger, and it... |
| 3401 | 15 | `List<Force> moveForces()` | The seven forces and their sum as the bars' rows (pure): each its sentence under its name, the (i) behind what the force is. |
| 3418 | 3 | `boolean showsWorld(ForeignAccounts fx)` | Whether THE WORLD is a row: the city has the world's moneys, or the world moved the rate last month (a pure read of the foreign accounts and the game). |
| 3423 | 4 | `static boolean showsHold(ForeignAccounts fx)` | Whether THE HOLD is a row: the regime is a band, a peg or the gold, or the hold moved the rate last month (a peg that broke, a regime since left). |
| 3429 | 6 | `static String pointsOfRate(double move)` | A log move as percentage points of the rate, signed with a true minus: "+0.440%", "−0.120%", and whole past a hundred points so a currency at its guard fits the figure column. |
| 3437 | 7 | `static String gateWords(ForeignAccounts fx)` | How much of the market and the fundamentals the city's trade lets reach the rate, in words (pure). |
| 3446 | 5 | `static String heldWords(double log, String subject)` | What a log shift does to the rate, as a sentence's verb: "holds it about 2.4% dearer", "holds the D$ about 10.5% cheaper", "leaves it where it stands". |
| 3453 | 6 | `static String overUnder(double gap)` | A real rate gap in the sentence's words: "1.0 point over the world's real rate", "level with the world's real rate". |
| 3461 | 7 | `static String balancePhrase(ForeignAccounts fx)` | The overall balance in words: "a deficit of 0.2% of GDP", "a surplus of 1.4% of GDP", "a balance within 0.05% of GDP", or that no year of output is known yet. |
| 3470 | 5 | `static String coverPhrase(ForeignAccounts fx)` | The vault in the sentence's words: "an empty vault", "a vault holding 6.2 months of imports", "a vault with no import bill to cover". |
| 3477 | 10 | `String trendSentence()` | PARITY'S TREND (pure): which way the city's prices ran against the world's this month, and that the rate follows them one for one. |
| 3489 | 8 | `String realRateSentence()` | THE REAL RATE (pure): the dial, the inflation people expect, the gap to the world's real rate, where that holds the currency, and how fast. |
| 3499 | 6 | `String balanceSentence()` | THE BALANCE (pure): trade and capital over twelve months against a year of output, and where that holds the currency. |
| 3507 | 17 | `String coverSentence()` | THE VAULT'S COVER (pure): how many months of imports it holds, the market's discount for the shortfall from THIN_COVER, and whether it moved anything this month. |
| 3526 | 14 | `String interventionSentence()` | INTERVENTIONS (pure): what the treasury bought or sold this month, what the central bank sold defending the currency, and what is still felt - or that nothing was dealt. |
| 3545 | 12 | `String worldSentence()` | THE WORLD (WN4; pure): the dollar's own swing against every money, money running to safety, and the prices of what the city sells abroad, each as what it has the currency standing at now (gated by the city's trade, as... |
| 3559 | 9 | `String marketSentence()` | THE MARKET (pure): the currency's own swing, what is left of the month's move, where it stands and how fast it fades. |
| 3574 | 57 | `String holdSentence()` | THE HOLD (XR2; pure): what the vault did to the rate beside where the float's rule put it - a peg held, a band's edge held, or the peg letting go - in the month's own figures; or that nothing was held. |
| 3641 | 9 | `String totalSentence()` | THE MONTH'S MOVE (pure): where US$1 stood and where it stands, which the forces (and the hold, when it is a row) add up to. |

### where the fundamentals hold it (lines 3706-3924)

| line | len | member | says |
|---:|---:|---|---|
| 3709 | 1 | **type** `record FairStep(String name, String what, double after, boolean total)` | One step of the build-up: its name, what it does in words (null: the name spans), the rate after it, and whether it is a result (the fair level, the rate). |
| 3719 | 22 | `VBox fundamentalsCard()` | WHERE THE FUNDAMENTALS HOLD IT (XR1; board 1): US$1 in the city's money built up step by step - parity, the real rate, the vault's cover, the balance, parity's trend ahead of (or behind) the month's parity, which make... |
| 3746 | 25 | `Node fairRows(List<FairStep> steps, double base)` | The steps in the panel (UX12): a step a row - its name, its (i) holding what it does, the rate after it at the right - and under it its thin bar on the same log scale across the card. |
| 3780 | 40 | `List<FairStep> fairSteps()` | The steps from parity to the rate (pure): each computed from the model's getters, the fair level reached by them and set to getFairLevel() itself (they are equal but for rounding); the market's step is what the rate h... |
| 3822 | 5 | `static double fairBase(List<FairStep> steps)` | Where the table's bars start: a rate of 1, or the lowest step when a step runs under it. |
| 3829 | 47 | `Node fairTable(List<FairStep> steps, double base)` | The steps as a table: step, what it does, a thin bar from `base` on a log scale, and the rate after it. |
| 3878 | 12 | `String fadeSentence()` | How fast a market swing fades, and where it would be halfway back (pure): the rate halfway to the fair level in logs, by the half-life's month. |
| 3920 | 4 | `static String signedPct3(double v)` | A fraction as a signed per cent to three places, with a true minus: "−0.229%". |

### what the rate is doing (lines 3925-3992)

| line | len | member | says |
|---:|---:|---|---|
| 3928 | 36 | `VBox dollarDebtCard()` | THE DOLLAR DEBT (the spec's Q4): owed abroad in US$, what that is at this rate, and what the currency did to it - or one line when nothing is owed. |
| 3966 | 20 | `VBox vaultCard()` | THE VAULT (E2): its dollars, what they are worth at this rate, and what the currency did to them - a door to The reserves. |

### UX22: The reserves is no page either: whoseCard, leaveCard, movedCard and the exchange are the vault page's (vaultPag... (lines 3993-4250)

| line | len | member | says |
|---:|---:|---|---|
| 4018 | 40 | `VBox whoseCard()` | WHOSE IT IS: the claim bar - the dollar paper in the money blue's dark step, the parked money sand, the city's own in the money blue (B7: they were amber, red and green, verdicts on parts of one pot) - and a line a pa... |
| 4074 | 17 | `VBox claimBar(double gross, double debt, double parked, double wholesale, double own)` | One bar of the vault with the claims against it eaten out of the left (the Trade tab's since 0.7.0), at any width: drawn as one stock with bites taken out, because the question is what is left; when the claims run pas... |
| 4093 | 33 | `VBox leaveCard()` | THE MONEY THAT CAN LEAVE (the spec's C2): what is parked here, what pulls it, and what it has done before. |
| 4131 | 15 | `List<Node> riskOffLines(CapitalFlows hot)` | ...and what the risk-offs did to it (XR4; pure): when one has ever sent the hot money or the carry home, a line of the local money it took, the months counted, and this month's share of it where this month was one. |
| 4148 | 1 | **type** `record Moved(String words, String tone, String info)` | One of WHAT ELSE MOVED THE VAULT's chips, worked out without drawing it (pure): its words, its colour, its (i). |
| 4156 | 78 | `List<Moved> moved()` | WHAT ELSE MOVED THE VAULT (pure; the spec's E2-E5): the currency's move on its dollars, the central bank's defence - amber the month it sold, an event (section 5) - the land office's dollars out of it, and on a young ... |
| 4235 | 15 | `VBox movedCard()` |  |

### the exchange (lines 4251-4641)

| line | len | member | says |
|---:|---:|---|---|
| 4254 | 1 | **type** `record PastBound(String title, String line, String whole)` | The warning past the bound (XI2): its title, its line and what sits behind its (i). |
| 4263 | 50 | `PastBound pastBound()` | The warning for an ask that takes the month's dealing past INTERVENTION_LINEAR of a year's output, or null (pure: the model's figures only). |
| 4315 | 15 | `Press exchangePress()` | What a press on the exchange's button says (pure: the probe reads it): GO with the amount; CHOOSE with nothing asked yet - a press asks the smallest step and prices it, and never trades. |
| 4340 | 3 | `static String ownMoney(int k, double thousands)` | A balance of one of the nine in its own money, abbreviated and marked: "€3.4M". |
| 4345 | 3 | `static String goldPrice(double usdPerOunce, String unit)` | Gold's price this month, US$ an ounce (ForeignAccounts.getMoneyUsd(GOLD)), as the screens say it: "US$20.67 an ounce", or with the unit "oz", "US$20.67 an oz". |
| 4354 | 15 | `FlowPane moneyPicker(ForeignAccounts fx)` | THE MONEY PICKER (WN4, under the toggle): "By the mix" when buying and "The largest" when selling, then the eight that have a rate this month (just the US$ with no world file), and Gold last when it has a price (GD2: ... |
| 4376 | 42 | `VBox reserveMix(ForeignAccounts fx)` | THE RESERVE MIX (WN4, D20): where a purchase of the treasury's, the strong edge's or a peg's goes - All US$ (the default), Match our trade, or Choose - read from and written to ForeignAccounts; under Choose nine rows ... |
| 4420 | 10 | `List<double[]> exchangeSteps(double ceiling)` | The exchange's "to N months" steps (pure, D12): buying and short, each cover line the cash can reach, as {months, local money}; the shares, all of it and clear are the card's own. |
| 4439 | 168 | `VBox exchangeCard()` | BUY OR SELL FOREIGN MONEY (the Exchange page until 0.7.35): the toggle, the first sentence with the rest behind the (i), what can be spent or sold, the ask and its steps, what it would do - before and after, the cover... |
| 4609 | 32 | `Node claimsGrid()` | The two claims, side by side (the spec's R5, under "details"), and what was walked away from (R6). |

