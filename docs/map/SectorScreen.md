# SectorScreen.java - 9,080 lines · 422 methods · 106 constants · interface

`ham/citybuildersim/ui/SectorScreen.java` - generated 2026-12-14 by CodeMap; line numbers are as of that run.

> The sector economy: every business in the city as a card, and each one's
> five pages - what goes in and what comes out, the income statement with
> last month beside it, the balance sheet and its owners, cash and credit,
> and what its investors decided and why.
> 
> Split out of UserInterface on 2026-09-18 (the shell still reads which
> sector and page are open, openSector and sectorPage, for the rail and the
> scroll memory; other screens open a sector's books through
> openSectorBooks()). REDRAWN IN BUILD'S STYLE in 0.7.30 (the project's
> spec-sectors-0730.md): the list was fifteen 560 px rows of a figure and a
> blurb, and each page a statement column of label-and-figure lines under
> grey paragraphs. The pictures lead now - fifteen cards under four figures,
> each with a running-at bar and its investors' word; a business as inputs →
> the plant (its rate as a ring, the six throttles as a cascade) → outputs; a
> waterfall over the income statement; the balance sheet as two bars and an
> owners card; the month's cash as a bridge; and the investors' decision as
> one line with each building's first gate. The statements stay, whole, and
> still open into their parts; every paragraph is behind an (i).

**Uses:** [Palette](Palette.md) (1100), [Kept](Kept.md) (965), [Sector](Sector.md) (226), [SectorStatements](SectorStatements.md) (143), [FreightView](FreightView.md) (128), [OilView](OilView.md) (122), [Icons](Icons.md) (107), [SectorBooks](SectorBooks.md) (100), [StatementView](StatementView.md) (98), [RefineryView](RefineryView.md) (90), [BuildCard](BuildCard.md) (76), [BuildScreen](BuildScreen.md) (61), [SectorsView](SectorsView.md) (57), [IndustryPicture](IndustryPicture.md) (53), [SectorFlow](SectorFlow.md) (39), [Formats](Formats.md) (37), [ChainView](ChainView.md) (27), [HousingPicture](HousingPicture.md) (23), [PanelPieces](PanelPieces.md) (22), [SankeyPane](SankeyPane.md) (22), [BusinessDebtManager](BusinessDebtManager.md) (20), [BuildingsTemplate](BuildingsTemplate.md) (19), [BusinessInvestment](BusinessInvestment.md) (18), [ResearchView](ResearchView.md) (16), [Equity](Equity.md) (15), [Game](Game.md) (15), [BuildAdvice](BuildAdvice.md) (13), [SectorPicture](SectorPicture.md) (13), [Pieces](Pieces.md) (12), [CityCalendar](CityCalendar.md) (11)... and 48 more

**Used by (20):** [BankScreen](BankScreen.md), [BooksBench](BooksBench.md), [BuildScreen](BuildScreen.md), [CentralBankScreen](CentralBankScreen.md), [EconomyPage](EconomyPage.md), [Frame](Frame.md), [FundScreen](FundScreen.md), [HistoryScreen](HistoryScreen.md), [KeptBench](KeptBench.md), [KeptTextBench](KeptTextBench.md), [LandScreen](LandScreen.md), [MapBench](MapBench.md), [MapCards](MapCards.md), [MapLenses](MapLenses.md), [PagePictures](PagePictures.md), [SankeyPane](SankeyPane.md), [SectorPanel](SectorPanel.md), [StatementView](StatementView.md), [TradeScreen](TradeScreen.md), [UserInterface](UserInterface.md)

## Sections

| line | section |
|---:|---|
| 87 | THE SECTOR ECONOMY. |
| 353 | · THE LIST (0.7.30) |
| 944 | · UXM1: the row under the pointer lights its buildings on the map |
| 1132 | · THE INVESTORS' WORD, IN A KIND (0.7.30) |
| 1297 | ONE BUSINESS, THREE PAGES |
| 1390 | THE BOOKS (UX21, S5b): TWO VIEWS, THE SWITCH AT ITS TOP |
| 2007 | · the screen's own pieces |
| 2263 | A STATEMENT LINE THAT OPENS |
| 2352 | · THE INCOME STATEMENT |
| 2354 | · what the two big lines open into |
| 2454 | · INCOME · THE SHIPPERS BY DIVISION (FR4, 2026-10-20) |
| 2807 | INCOME (0.7.30; 0.7.74): A WATERFALL, IN SHORT, AND THE STATEMENT |
| 2933 | THE BALANCE SHEET'S RATIOS (0.7.30; UX21) |
| 3307 | CASH AND CREDIT (0.7.30; UX21): THE BRIDGE ITS PICTURE DRAWS, AND WHAT |
| 3671 | STATEMENT VIEWS (0.7.74): A SUMMARY AND A STATEMENT |
| 3797 | · Income |
| 3836 | · Balance sheet |
| 3890 | · Cash & debt |
| 4123 | · Investors |
| 4764 | THE INVESTORS (0.7.30): WHY ISN'T IT BUILDING, AND WHAT WOULD LET IT? |
| 4797 | · · what it decided |
| 4803 | · · its buildings |
| 4813 | · · for its shareholders, and its share (UX21; its owners' card's reads, the Bank's Owners page's still) |
| 4819 | · · its equipment (R5) |
| 4827 | · · and what stops it |
| 4859 | · · the rules |
| 4872 | · · what you control |
| 5175 | ITS EQUIPMENT (R5, slice B2; research-design 2.2 and 5.5, mockup 4) |
| 5375 | OPERATIONS (0.7.30): INPUTS → THE PLANT → OUTPUTS |
| 5461 | · THE MONTH · WHAT HOLDS THE PLANT, AND ITS BUILDINGS (UX21) |
| 5606 | · OPERATIONS · HOW ITS TONNES MOVE (FR4, 2026-10-20) |
| 5940 | · ...and Iron & Steel's Pelletising Plant, before and after a siding |
| 5978 | · OPERATIONS · THE REFINERY (0.7.95) |
| 6440 | · OPERATIONS · THE MATERIALS INDUSTRIES (0.7.143) |
| 6675 | · THE MONTH · THE HOMES (REU1) |
| 6894 | · THE MONTH · EVERY OTHER SECTOR'S PICTURE (UX25) |
| 7214 | · OPERATIONS· THE OIL INDUSTRY (0.7.96) |
| 7797 | · OPERATIONS · FREIGHT (FR4, 2026-10-19) |
| 7935 | · ALL |
| 8201 | · HAULAGE |
| 8346 | · RAIL |
| 8403 | · PORTS |
| 8476 | · THE SHELF (0.7.45) |
| 8637 | · WHAT IT CHARGES (0.7.45) |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 128 | `SectorScreen.SECTOR_HOME` | `"The month"` | The page a business opens on, and falls back to for a page it does not know: its month (UX21). |
| 132 | `SectorScreen.SECTOR_PAGES` | `{ "The month", "The books", "Investors" }` | The three pages, in the strip's order: The month, The books (its Picture and its Statement) and Investors. |
| 141 | `SectorScreen.BOOKS` | `SECTOR_PAGES [ 1 ], INVESTORS = SECTOR_PAGES [ 2 ]` | The books' page and the investors', by the names the strip and the doors use. |
| 144 | `SectorScreen.PAGE_ICONS` | `{ Icons.INDUSTRY, Icons.FINANCES, Icons.SECTOR }` | Each page's icon on its chip: the plant, the ledger, the investors. |
| 147 | `SectorScreen.OLD_MONTH` | `"Operations"` | Today's page name for The month, which stays a door and is never drawn (UX21). |
| 150 | `SectorScreen.STATEMENTS` | `{ "Income", "Balance sheet", "Cash & debt" }` | The books' three statements, in the order The books draws them; the old page names "Income", "Balance sheet" and "Cash & debt" are doors to their part. |
| 185 | `SectorScreen.FRAME_CHROME` | `250` | How much of the stage a business's fixed frame takes above its page's scroller - the head with who it is, the four figures, the pages, and their gaps (the investors' line is Investors' alone since UX21) - until the fr... |
| 188 | `SectorScreen.LIST_CHROME` | `232` | ...and the list's: its head, its three tabs and its four figures (0.7.30; UX21). |
| 191 | `SectorScreen.CHAIN_CHROME` | `232` | ...and the chain's: its head, its three tabs and its four figures (UX21). |
| 194 | `SectorScreen.STAGE_REST` | `36` | What the menu spends around the frame and the page: its padding over and under them and the gap between, and the four pixels of slack its height is held to (UserInterface's rootMenu) - so the page is what is left unde... |
| 197 | `SectorScreen.COUNT_MILLIS` | `400` | How long a figure takes to count from last month's to this month's (0.7.30). |
| 200 | `SectorScreen.SWEEP_MILLIS` | `700` | ...and the plant's ring to sweep up from nothing (0.7.30). |
| 348 | `SectorScreen.BOUND_TO_FRAME` | `"sector.frame", BOUND_TO_SCROLLER = "sector.scroller"` | The key in a kept scroller's properties for the frame its height is bound to, and in a kept page's for the scroller its width is bound to (frameOver()). |
| 358 | `SectorScreen.LIST_INFO` | `"What the city's businesses kept this month, after tax - a row each for the b...` | What the list's (i) holds. |
| 366 | `SectorScreen.NOTHING_YET_LIST` | `"The sector books are written when a month closes.This city has not " + "clos...` | The empty books' sentence (the old list's alert). |
| 370 | `SectorScreen.NOTHING_YET_SECTOR` | `"This city has not closed a month since it was loaded, so there is no " + "st...` | ...and a business's (the old page's alert). |
| 374 | `SectorScreen.TOP_PAGES` | `{ "The economy", "The list", "The chain" }` | Sectors' three tabs, the chips at the head of every form: The economy (UX20's page, Government's Output moved here), the list, the chain. |
| 377 | `SectorScreen.TOP_ICONS` | `{ Icons.REPORTS, Icons.SECTOR, Icons.LINKED }` | Each tab's icon on its chip: the report's line, the sectors' mark, a link. |
| 380 | `SectorScreen.ORDER_WORDS` | `{ "By family", "By what it kept", "By what it runs at" }` | The words on the list's three sorts' chips, in SectorsView.Order's order, and what the list says under them of the one on. |
| 381 | `SectorScreen.ORDER_SAYS` | `{ "Build's families, the sectors in its market order", "the biggest first; th...` |  |
| 386 | `SectorScreen.ROW_BAR_WIDE` | `120, ROW_BAR_HIGH = 4` | The width and height of the bar under a row's name (px). |
| 389 | `SectorScreen.GATE_ICONS` | `{ Icons.STAFF, Icons.UTILITIES, Icons.DROP, Icons.ROADS, Icons.HEALTH, Icons....` | The icon of each gate in SectorFlow.THROTTLES' order, on the line that says it. |
| 461 | `SectorScreen.BOUGHT_INFO` | `"Everything the city's businesses bought this month, goods and services alike...` | BOUGHT ABROAD's (i). |
| 465 | `SectorScreen.SOLD_INFO` | `"Everything the city's businesses sold this month, goods and work alike, and ...` | SOLD ABROAD's (i). |
| 469 | `SectorScreen.CHAIN_INFO` | `"Every sector in its place in the chain, from the ground to the shops: to the...` | What the chain's head says of itself, behind its (i). |
| 476 | `SectorScreen.CHAIN_VIEWS` | `{ "Picture", "By stage" }` | The combined Picture opens first (UX26); UX21's By stage stays beside it. |
| 483 | `SectorScreen.CHAIN_BAR_WIDE` | `84, CHAIN_BAR_HIGH = 6, CHAIN_MID_WIDE = 168` | The width and height of the bar of a chain row (px), the width of the middle where the sector stands, and the two tones of a bar. |
| 484 | `SectorScreen.CITY_TONE` | `Palette.PEOPLE, ABROAD_TONE = Palette.TEXT_LABEL` |  |
| 487 | `SectorScreen.STAGE_ICONS` | `{ Icons.FARMS, Icons.INDUSTRY, Icons.GEAR, Icons.SHOPS }` | The Icons mark of each stage of the chain, in ChainView.Stage's order. |
| 1101 | `SectorScreen.RUNNING_INFO` | `"How much of what its plants could make each business made this month: its " ...` | RUNNING AT's (i). |
| 1408 | `SectorScreen.STATEMENT_CHIPS` | `{ "Profit or loss", "Financial position", "Cash flows", "Changes in equity", ...` | The Statement view's chips, in the page's order, and the part of the page each lands the scroll on: the old page names for the first three (what a door lands at), then the equity statement and the notes. |
| 1411 | `SectorScreen.CHANGES` | `"Changes in equity", NOTES = "Notes"` | The two parts of the Statement view that are no old page's: the equity statement and the notes. |
| 1414 | `SectorScreen.CHIP_TARGETS` | `{ STATEMENTS [ 0 ], STATEMENTS [ 1 ], STATEMENTS [ 2 ], CHANGES, NOTES }` | What each chip lands on, by STATEMENT_CHIPS' order. |
| 1417 | `SectorScreen.MONEY_INFO` | `"The month's money, left to right: what it sold, by good, abroad and in the t...` | The money card's (i). |
| 1422 | `SectorScreen.OWNS_INFO` | `"One scale for both bars: what it owns above, its lenders' claim and its owne...` | The sheet card's (i). |
| 1426 | `SectorScreen.BRIDGE_INFO` | `"The cash it started the month with and ended it with, at the ends; between t...` | The cash card's (i). |
| 1968 | `SectorScreen.MARGIN_NOTE` | `"of what it takes"` | MARGIN's note. |
| 2471 | `SectorScreen.SHIPPER_COLUMN` | `80` | The width of one figure column of the shippers table. |
| 2474 | `SectorScreen.SHIPPER_HEADS` | `{ ham.citybuildersim.sectors.Haulage.BILLED_AS, FreightView.RAIL_BILLED_AS, h...` | The shippers table's column heads: the lines the bills are raised under, then the sum. |
| 2824 | `SectorScreen.OPERATING_INFO` | `"What the business made from trading, after its sales tax and the ground it "...` | The operating line's (i): what it is, and the model's own operating income, which is before the ground and the sales tax (D4, D5). |
| 2828 | `SectorScreen.REFUND_INFO` | `"The sales tax line is a REFUND this month: the credit on what this sector " ...` | The sales tax refund's (i). |
| 2843 | `SectorScreen.RATIO` | `"cbs.ratio"` | A ratio row's mark, for ratioColumn(): its name and its (i) when there is none of it this month, else "". |
| 3548 | `SectorScreen.WATCHED` | `"Past this the bank watches the sector's loans.", OWES_ALL = "Leverage 1: it ...` | What the gauge's two marks are. |
| 3698 | `SectorScreen.INCOME` | `"income", SHEET = "sheet", EQUITY = "equity", CASH = "cash"` | Each statement's key in a business's open set: an open note on one is "income:note:5" in linesOpen(). |
| 3701 | `SectorScreen.OUTSIDE_INFO` | `"Money that reached its books outside its trading: the city's subsidy and the...` | Note 6, and the equity statement's outside line: what the outside lines are (F1). |
| 3710 | `SectorScreen.DERIVED_INFO` | `"Derived when the city was loaded: its save was made before share capital was...` | Share capital's line and note, when a save from before 0.7.75 was loaded (R3). |
| 3716 | `SectorScreen.CAPITAL_INFO` | `"What its owners put in: the book its founders' shares were issued against, a...` | Share capital's line and note (R3). |
| 3721 | `SectorScreen.STOCK_WORDS` | `"Stock is held at what it would fetch today, so a price collapse shrinks this...` | Note 7: the stock. |
| 3725 | `SectorScreen.LAND_WORDS` | `"Its land at today's prices, by the ground it stands on: a share of the city'...` | Note 11 (ET3, spec-earth2-terrain 5.3): its land by the ground it stands on. |
| 3743 | `SectorScreen.ABROAD_WORDS` | `"What it has sent abroad for the world's rate, in the city's money at the rat...` | Note 9: what it holds abroad. |
| 3748 | `SectorScreen.DUE_WORDS` | `"What its loans, bonds and mortgages ask at the twelve settles ahead: a loan ...` | What falls due within a year (R2), behind its line's and its card's (i). |
| 3753 | `SectorScreen.NOT_SPLIT_WORDS` | `"When it falls due is counted at the next month's books: a load keeps the deb...` | The month after a load, R2's line. |
| 3839 | `SectorScreen.EQUITY_HEADS` | `{ "share capital", "kept, revalued", "total" }` | The equity statement's columns (R3). |
| 3842 | `SectorScreen.REVALUED_INFO` | `"Whatever else moved its equity, worked out as what is left: a building bough...` | The equity statement's remainder's (i). |
| 3893 | `SectorScreen.SCHEDULE_RATE` | `70, SCHEDULE_RUNS = 80` | The debt schedule's columns (R7): the kind (DEBT_KIND), five figures (DEBT_FIGURE), the rate and when the last of it falls due. |
| 3896 | `SectorScreen.SCHEDULE_INFO` | `"What it owed of each kind at last month's sheet, what it borrowed, repaid an...` | The schedule's (i). |
| 4037 | `SectorScreen.DEBT_KIND` | `130, DEBT_FIGURE = 100` | The debt card's columns: the kind, then owed, within a year, in one to five, after five, and the month's interest. |
| 4040 | `SectorScreen.PANEL_KIND` | `116, PANEL_FIGURE = 66` | ...and in the panel (UX10): the kind and five figures in its card's inside. |
| 4152 | `SectorScreen.EVERY_GATE_INFO` | `"Each building it can put up at every gate investors ask - ore, a licence, " ...` | EVERY BUILDING AT EVERY GATE's (i): since 0.7.122 the last gate the interest on its whole cost, consider()'s brake (batch C1). |
| 4163 | `SectorScreen.GATE_NAME` | `200, GATE_MARK = 44, GATE_FIGURE = 96, GATE_PAYBACK = 84, GATE_PAYS = 210` | The grid's columns: the building, a gate's mark, a figure, the payback, how it would pay. |
| 4166 | `SectorScreen.GATE_HEADS` | `SectorsView.GATE_HEADS` | The gates' heads, in BuildCard.GateKind's order: the sixth, since 0.7.122, the interest on its whole cost, and the seventh (I13-L) the mortgage lender's test - a column only where a building of the sector is a landlor... |
| 4401 | `SectorScreen.SHARE_ROWS` | `{ new ShareRow("Shares", "n", SectorBooks.ShareFigures : : shares), new Share...` |  |
| 4453 | `SectorScreen.SHARE_LABEL` | `220, SHARE_FIGURE = 120` | The report's columns. |
| 4660 | `SectorScreen.ShareLadder.LANE` | `15, ZONE = 18, BAND = 10, GAP = 8, HEIGHT = 3 * LANE + ZONE` |  |
| 4662 | `SectorScreen.ShareLadder.LANES` | `{ { 0, 1, 2 }, { 0, 1, 2 }, { 1, 2, 0 }, { 1, 2, 0 }, { 1, 2, 0 } }` | The lanes a mark's label may stand in, best first: 0 over the line, 1 and 2 under it. |
| 4782 | `SectorScreen.CONTROL_INFO` | `"None of this is yours to set.These are private companies deciding for " + "t...` | WHAT YOU CONTROL's (i): the old page's last paragraph. |
| 4787 | `SectorScreen.WAITING_INFO` | `"This business wants to build and there is nowhere to put it.It is the one " ...` | The waiting-on-ground alert's (i). |
| 5194 | `SectorScreen.EQUIPMENT_INFO` | `"A piece is fitted only when it pays over its own life: what it saves a month...` | ITS EQUIPMENT's (i): research-design 2.2's rule, in two sentences. |
| 5399 | `SectorScreen.FLOW_INFO` | `"Each row's money is the month the books closed on - the Income page's - and ...` | The flow's money and units: which month each is (SectorFlow's two months). |
| 5470 | `SectorScreen.HOLDS_INFO` | `"The six things a plant is run at: its posts filled, the power, the water, th...` | The (i) of WHAT HOLDS THE PLANT. |
| 5475 | `SectorScreen.BINDS` | `{ { "Staffing binds", "its posts are %s filled" }, { "Power binds", "the grid...` | What the gate that binds says, by THROTTLES' index: "Roads bind: ..." - its first word and its verb, and what its ratio is the share of. |
| 5647 | `SectorScreen.TONNES_INFO` | `"How this business's freight went in the month billed, good by good.Tonnes it...` | What the strip's (i) says. |
| 5657 | `SectorScreen.PELLET_INFO` | `"The Pelletising Plant's city legs at nameplate - every tonne of the bulk goo...` | The siding line's (i) is its own sentence; the plant card's. |
| 5664 | `SectorScreen.MOVE_NAME` | `150` | The width of a line's name column. |
| 5754 | `SectorScreen.VANS_WORDS` | `"city leg: in the business's own vans, not a month's flow, so not counted"` | What a good with no city leg in the model says, in the panel. |
| 5996 | `SectorScreen.REFINERY_HEAD` | `"THE REFINERY THIS MONTH"` | The card's heading, its line, and what its (i) says. |
| 5998 | `SectorScreen.REFINERY_SUB` | `"where the crude went · ribbons to scale"` | ...the line beside the heading... |
| 6000 | `SectorScreen.REFINERY_INFO` | `"The month's crude comes in on the left, from the wells, the reserve or the w...` | ...and the (i)'s words: the picture read from left to right. |
| 6342 | `SectorScreen.HATCHES` | `new java.util.HashMap<>()` | The hatchings made so far, by colour and opacity (hatch()'s cache). |
| 6458 | `SectorScreen.INDUSTRY_INFO` | `"On the left is what the month worked: a mine's fields, each a vessel filled ...` | What the materials card's (i) says: the picture read from left to right. |
| 6690 | `SectorScreen.HOMES_INFO` | `"Each form of home standing in the city, or on site, is one row: its building...` |  |
| 6910 | `SectorScreen.SECTOR_INFO` | `"On the left is what the month bought, by who sold it: another sector here, t...` | What the sector card's (i) says: the picture read from left to right. |
| 6923 | `SectorScreen.SECTOR_STRIP_WORDS` | `"a works' bar its run, then what holds it · a feed's or a sale's bar the city...` | The words beside the strip's heading under a sector's picture. |
| 7232 | `SectorScreen.OIL_WELLS_INFO` | `"The city's wells by kind.A land well lifts the ground pool - the oil under t...` | What the oil industry's (i)s say. |
| 7238 | `SectorScreen.OIL_UNITS_INFO` | `"Every kind of refinery unit.Its spread is what it makes of a litre of its fe...` | ...THE REFINERY's, its units' table... |
| 7243 | `SectorScreen.OIL_PRODUCTS_INFO` | `"Every product of the refinery, and crude: its price here and the world's, th...` | ...PRODUCTS', crude's and the nine products' table... |
| 7247 | `SectorScreen.OIL_RESERVE_INFO` | `"The city's own crude, in its Strategic Reserves' tanks.Fill orders crude for...` | ...and THE STRATEGIC RESERVE's, which the Fill and Release cards' (i)s say too. |
| 7253 | `SectorScreen.RESERVE_CAVEAT` | `"bought at the next clearing at what crude then costs; what the room cannot t...` | The Fill card's caveat under its effects... |
| 7255 | `SectorScreen.RESERVE_CAVEAT_INFO` | `"A fill is an order for the next clearing: the wells' crude pro rata with the...` | ...and what its (i) says: an order for the next clearing, paid at the next strike. |
| 7259 | `SectorScreen.RELEASE_CAVEAT` | `"offered to the refiners; what they do not take stays in the tanks"` | The Release card's caveat; its (i) is OIL_RESERVE_INFO. |
| 7262 | `SectorScreen.RESERVE_LADDER` | `380` | The lever's ladder width on its dial card. |
| 7685 | `SectorScreen.PANEL_PRODUCTS` | `{ 0, 66, 64, 64, 64, 64 }` | The products' columns in the panel: the product takes the rest. |
| 7688 | `SectorScreen.PANEL_PRODUCT_HEADS` | `{ "Product", "price", "made", "used", "imports", "exports" }` | ...and their heads. |
| 7831 | `SectorScreen.FREIGHT_STRIP_INFO` | `"Freight is three businesses in one set of books: Haulage's trucks, the " + "...` | What the division strip's (i) says. |
| 7837 | `SectorScreen.FREIGHT_LEGS_INFO` | `"Every tonne that crossed the city's boundary went the long haul by the " + "...` | The legs card's (i). |
| 7845 | `SectorScreen.FREIGHT_SHIPPERS_INFO` | `"The shippers billed by this division this month, largest bill first: each se...` | The shippers card's (i). |
| 8052 | `SectorScreen.LEG_NAME` | `120` | The width of a leg's name column. |
| 8091 | `SectorScreen.LegBar.BAND` | `26` | The bar's height, in pixels: 26. |
| 8240 | `SectorScreen.FREIGHT_TRUCKS_INFO` | `"The trucks Haulage owns against the trucks the plant standing asks for to " ...` | Haulage's fleet card's (i). |
| 8245 | `SectorScreen.FREIGHT_HAULAGE_QUOTE_INFO` | `"What a tonne's city leg costs the shipper.The rule: Haulage's running " + "c...` | Haulage's price card's (i). |
| 8392 | `SectorScreen.FREIGHT_RAIL_INFO` | `"The wagon sets the railway owns against the sets its track standing needs." ...` | The railway's fleet card's (i). |
| 8399 | `SectorScreen.FREIGHT_RAIL_QUOTE_INFO` | `"What the railway charges a tonne, as a share of what a lorry charges the " +...` | The railway's price card's (i). |
| 8429 | `SectorScreen.FREIGHT_PORTS_INFO` | `"The terminals standing by kind, the tonnes each kind handled this month " + ...` | The berths card's (i). |
| 8573 | `SectorScreen.SHELF_INFO` | `"A basket is one person's groceries for a month.The shelf moves a sixth of th...` | THE SHELF's (i). |
| 8711 | `SectorScreen.FLOW_TALL` | `200` | The least a Sankey stands on the books' Picture, px; taller where its rows' labels need it. |
| 8747 | `SectorScreen.FOLD_PAST` | `6` | The goods a column folds into one row past this many (the shops' and the kitchens' thirteen foods). |

## Fields (state)

| line | field | says |
|---:|---|---|
| 51 | `final UserInterface ui` | The window this screen draws into: its game, its root, its clearMenu(). |
| 56 | `final Kept.Pool pool` | The nodes this screen made at its last draw, handed back to it at the next (KP4; study UP4, docs/studies/spec-screens-in-place.md). |
| 123 | `private final SectorPanel panel` | The tab as the panel draws it (UX10). |
| 126 | `Sector openSector` | Which sector's books are open, or null for the list. |
| 129 | `String sectorPage` |  |
| 135 | `boolean economy` | Whether the row is on The economy (no business open; UX20); false is the list or the chain, as `topPage` says, which the tab lands on as before. |
| 138 | `private final EconomyPage economyPage` | The page The economy is drawn by (UX20). |
| 153 | `String booksAt` | Which statement of The books a door landed at, or null when none did: kept while the game runs, never saved (leaveCity() puts it back). |
| 176 | `final java.util.Set<String> detailsOpen` | Which "details" folds are open - kept while the game runs, not saved (0.7.30). |
| 179 | `private final java.util.Map<String, java.util.Set<String>> linesOpen` | Which statement lines are open, by sector and then by label (0.7.30: a waterfall's bar opens its line). |
| 182 | `private final java.util.Map<String, Integer> drawnAt` | The month each view was last drawn at: its figures count up and its ring sweeps once a month, not on every redraw. |
| 351 | `javafx.scene.control.ScrollPane body` | The page's scroller. |
| 392 | `String topPage` | Which of the three tabs is open - kept while the game runs, never saved; the list lands first. |
| 395 | `SectorsView.Order listOrder` | The order the list is sorted in - kept while the game runs, never saved; by family first. |
| 477 | `final ChainPane.State chainState` |  |
| 480 | `String chainView` | Which of CHAIN_VIEWS is open - kept while the game runs, never saved (leaveCity() puts it back on the first). |
| 953 | `private Region underRow` | The row under the pointer that lights the map, what it lights, and the lines the legend says under a set in a tone; none. |
| 954 | `private java.util.function.Supplier<MapBuildings.Lit> underLit` |  |
| 955 | `private List<String> underWords` |  |
| 1431 | `private String booksScroll` | Where The books' scroll lands on its next draw (a door, a link or a band of the Sankey asked for it): a part of the page by its old name or CHANGES or NOTES, or null. |
| 1434 | `final java.util.Map<String, Node> booksNodes` | The parts of The books on show, by what a door lands at: refilled at each draw, so the scroll finds the node now drawn. |
| 1437 | `String booksLanded` | What the scroll last landed on (the bench reads it), or null. |
| 1440 | `final SankeyPane.Camera booksCamera` | Where the books' Sankey is looked at from: the view's, never the model's - kept while the game runs, the clock's redraw never moves it. |
| 3687 | `boolean statementView` | Whether the pages draw the formal statement rather than the summary (D1): kept while the game runs, never saved; the Bank tab's two statements read it too. |
| 3695 | `boolean showChange` | The Statement view's change and common-size columns, each on or off from its toolbar, on every statement at once. |
| 4663 | `private List<Mark> marks` |  |
| 4664 | `private double lo, hi` |  |
| 4665 | `private final Region track` |  |
| 4666 | `private final List<Region> ticks` |  |
| 4667 | `private final List<Label> labels` |  |
| 5114 | `private String fitRefusedKey, fitRefused` | The player's Fit last refused (R1b): the building and piece it was asked of ("template id:piece id"), the words, and the month, shown under its pill in that month only. |
| 5115 | `private int fitRefusedMonth` |  |
| 5116 | `private Game.CityRefit replacementFit` |  |
| 6046 | `private Sectors sectors` |  |
| 6047 | `private RefineryView.View view` |  |
| 6048 | `RefineryView.Picture painted` |  |
| 6049 | `private double drawnAt` |  |
| 6051 | `private boolean moved` | Whether the view moved since the last paint. |
| 6052 | `private final Kept.Pool shapes` |  |
| 6517 | `private Game game` |  |
| 6518 | `private IndustryView.View view` |  |
| 6519 | `IndustryPicture.Picture painted` |  |
| 6520 | `private double drawnAt` |  |
| 6522 | `private boolean moved` | Whether the view moved since the last paint. |
| 6523 | `private final Kept.Pool shapes` |  |
| 6848 | `private Game game` |  |
| 6849 | `private HousingView.View view` |  |
| 6850 | `IndustryPicture.Picture painted` |  |
| 6851 | `private double drawnAt` |  |
| 6852 | `private boolean moved` |  |
| 6853 | `private final Kept.Pool shapes` |  |
| 6930 | `final SankeyPane.Camera pictureCamera` | Where a sector's picture is looked at from (UX24's camera, no camera of its own): the view's, never the model's - kept while the game runs, never saved, so the clock's redraw keeps the zoom and the place; another sect... |
| 7041 | `private Game game` |  |
| 7042 | `private SectorView.View view` |  |
| 7043 | `private SankeyPane.Camera camera` |  |
| 7044 | `private java.util.function.Consumer<String> open` |  |
| 7045 | `private Label scaleOut` |  |
| 7047 | `private IndustryPicture.Picture atFit` | The whole picture at fit: the view's height and the foot's lines come from it. |
| 7048 | `IndustryPicture.Picture painted` |  |
| 7049 | `private double drawnAt` |  |
| 7051 | `private double tall` | The view's height: the picture's own at fit, never under IndustryPicture.HEIGHT. |
| 7053 | `private boolean moved` | Whether the view moved since the last paint. |
| 7054 | `private double pressX, pressY, pressCameraX, pressCameraY` |  |
| 7055 | `private final Kept.Pool shapes` |  |
| 7056 | `private final javafx.scene.layout.Pane canvas` |  |
| 7057 | `private final javafx.scene.shape.Rectangle clip` |  |
| 7058 | `private final Label zoomOut` |  |
| 7060 | `private final HBox foot` |  |
| 7849 | `FreightView.Division freightDivision` | The division the Freight sector's Operations page is open on - kept while the game runs, not saved (FR4); InfrastructureScreen's doors may set it before opening the page. |
| 8092 | `private List<FreightView.Row> rows` |  |
| 8093 | `private double scale` |  |
| 8094 | `private java.util.function.Consumer<FreightView.Division> door` |  |
| 8095 | `private final Region track` |  |
| 8096 | `private final List<javafx.scene.shape.Rectangle> blocks` |  |
| 8097 | `private final List<Label> labels` |  |
| 8099 | `private String laidOut` | What the layout read at the last set(): see layoutKey(). |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 48 | 9033 | **type** `final class SectorScreen` | The sector economy: every business in the city as a card, and each one's five pages - what goes in and what comes out, the income statement with last month beside it, the balance sheet and its owners, cash and credit,... |
| 53 | 1 | `SectorScreen(UserInterface ui)` |  |
| 59 | 4 | `void forget()` | Every node is made new at the next draw: another city opened (UserInterface.anotherCity()). |
| 65 | 21 | `void leaveCity()` | Another city opened (UserInterface.leaveTheLastCity()): no Fit was refused in it, no month of it has been drawn, and the Operations Sankey at fit (UX24). |

### THE SECTOR ECONOMY. (lines 87-352)

| line | len | member | says |
|---:|---:|---|---|
| 159 | 15 | `void land(String name)` | The one place a page name becomes a page (UX21): a name of the three pages is itself; "Operations" is The month; "Income", "Balance sheet" and "Cash & debt" are The books, with `booksAt` naming the statement they land... |
| 203 | 7 | `void openSectorBooks(Sector sector, String page)` | Open one business's books from somewhere else in the game. |
| 212 | 8 | `void openSectorStatement(Sector sector)` | One business's income statement in the Statement view, in one draw (UX23: the map card's "Its statement"): its books at Income with the Statement view on. |
| 222 | 5 | `void open(String page)` | One of the open business's pages, at its top; one of today's five names lands where land() says. |
| 229 | 6 | `void backToList()` | Back to the list, at its top. |
| 237 | 6 | `void openEconomy()` | The row's first chip: what the city makes and who buys it, at its top (UX20: it was Government's Output page). |
| 245 | 11 | `void openTop(String chip)` | A chip of the row pressed: The economy (UX20), or the list or the chain at its top (UX21). |
| 258 | 3 | `String topOpen()` | Which of the three tabs is on show: The economy where it is open, else the list or the chain (`topPage`). |
| 266 | 12 | `HBox topStrip()` | The row of three tabs, the open one picked with its icon in the accent: at the head of The economy, the list and the chain, wide and in the panel. |
| 280 | 5 | `void showSectorMenu()` | The tab lands here: what every business in the city earned. |
| 291 | 18 | `void drawPage()` | The page itself, put in the window through setPage(): what keepMenu runs as a kept draw from the pool, and what KeptBench runs kept and built new for KeptCheck - the list, or the business and page `openSector` and `se... |
| 311 | 4 | `private boolean freshMonth(String view)` | Whether this draw of a view is the first since its month changed - the count-ups and the sweep run then and on no other redraw (and, with UserInterface.countsUp(), only at a clock speed a figure can count at). |
| 317 | 29 | `void frameOver(VBox frame, VBox page, double chrome)` | The fixed frame over a scrolling page, at the page's width: the shape every redrawn tab has (Infrastructure's, 0.7.29). |

### THE LIST (0.7.30) (lines 353-943)

| line | len | member | says |
|---:|---:|---|---|
| 398 | 1 | **type** `private record Door(String words, Runnable go)` | A way out of a line the list says once: the words on its button and where it goes. |
| 401 | 3 | `boolean chainOpen()` | Whether the chain is the tab on show (The economy is `economy`'s, and the list is the rest). |
| 405 | 14 | `void listScreen()` |  |
| 421 | 12 | `void chainScreen()` | The chain tab, wide: its head, its tabs and its four figures over its page. |
| 435 | 8 | `HBox chainVitals(SectorBooks books, List<Sector> order, boolean animate)` | The chain's three sale-record figures, in both views. |
| 445 | 4 | `static String abroadWords(ChainView.Side side)` | BOUGHT ABROAD's and SOLD ABROAD's figure: the share that goes abroad as a whole percent, a dash before anything is bought or sold. |
| 451 | 3 | `static String boughtNote(ChainView.Chain chain)` | What is under BOUGHT ABROAD: the sum abroad of the sum bought. |
| 456 | 3 | `static String soldNote(ChainView.Chain chain)` | ...and under SOLD ABROAD. |
| 495 | 29 | `VBox chainBody()` | The chain's page in either form (the panel's column or the wide page's width): the gate that holds most of the plants and the word the investors share, said once on top as the list says them; the views' chips where th... |
| 526 | 16 | `private HBox chainViews()` | The chain's views as chips, the open one picked. |
| 544 | 4 | `private static void raise(VBox box)` | The page's frame: a raised card under its own padding. |
| 554 | 19 | `private VBox byStage(ChainView.Chain chain, List<SectorsView.Row> rows)` | By stage: each stage of the chain, from the ground to the shops, a line for it (its icons for the sectors with nothing standing, how many and why) and a row for each sector with something standing - what it bought to ... |
| 575 | 5 | `private static Label sideHead(String words)` | What a side of the chain's rows is headed in: a caption that stays the width of its words, so it stands beside the middle. |
| 582 | 7 | `private VBox stageOf(ChainView.Chain chain, ChainView.Stage st, Map<Sector, SectorsView.Row> rowOf, double scale)` | One stage: its line, then a row for each of its sectors with something standing. |
| 591 | 30 | `private HBox stageLine(ChainView.Chain chain, ChainView.Stage st)` | A stage's line: its icon and name, and to the right an icon for each of its sectors with nothing standing, how many and the first two reasons. |
| 623 | 18 | `private HBox chainCells(Node bought, Node mid, Node sold)` | A row of the chain's three cells: what was bought, the sector in the middle, what was sold - the two outer cells share what the middle leaves. |
| 643 | 19 | `private HBox sideOf(ChainView.Side side, double scale, String key, boolean bought)` | What one side of a link was: its sum and, where it was anything, its bar split city and abroad on the page's scale. |
| 667 | 23 | `private HBox chainRow(ChainView.Link l, SectorsView.Row r, double scale)` | One sector with something standing: what it bought (its sum, then its bar), its icon, name and what it kept and ran at, what it sold (its bar, then its sum). |
| 692 | 3 | `private Runnable opener(Sector x)` | Where a press on a sector goes: its books, or Infrastructure's Freight page for Freight. |
| 701 | 11 | `private VBox breaksOf(ChainView.Chain chain)` | Where the chain breaks: each good the town buys abroad that a sector here makes, the most paid abroad first - the maker's icon, the good with what is paid abroad and its share, the gate the maker's best building meets... |
| 713 | 27 | `private HBox breakRow(ChainView.Break b)` |  |
| 746 | 16 | `VBox listBody()` | The list's page in either form (the panel's column or the wide page's width): the gate that holds most of the plants and the word the investors share, each said once on top; the sort; a row each for the sectors with s... |
| 764 | 3 | `private HBox nothingYet()` | The empty books' line, the list's and the chain's: nothing recorded yet. |
| 769 | 6 | `private List<Node> alarms(SectorsView.Gate gate, SectorsView.Cause cause)` | The two lines the list and the chain say on top, each only where there is one: the gate that holds most of the plants, and the word the investors share. |
| 777 | 11 | `private HBox gateAlarm(SectorsView.Gate gate)` | The gate that holds most of the plants, said once: "roads 43% · under 6 sectors", and the way to relieve it. |
| 790 | 16 | `private HBox causeAlarm(SectorsView.Cause cause)` | The word most of the investors share, said once: "the bank is short of capital · 4 sectors", with the sectors as icons that open their books. |
| 808 | 11 | `private Door gateDoor(int throttle)` | The screen that relieves a gate (SectorFlow.THROTTLES' order): People for the staff, the Build category the strip's door names for power, water and health, Infrastructure for the roads and the freight. |
| 821 | 9 | `private Door causeDoor(BuildCard.WordKind kind)` | The screen that answers a shared word: the bank for credit and money, the land office for land, People for staff; none for the rest. |
| 832 | 8 | `private Node sectorIcon(Sector x, double box, double size, String tone, String id)` | A sector's icon in a square that opens its books, its name on hover. |
| 842 | 12 | `private VBox sortLine()` | The three sorts as chips, and under them what the one on says. |
| 856 | 17 | `private VBox rowsOf(List<SectorsView.Row> shown, SectorsView.Gate said)` | The rows, under Build's families as small heads when sorted by family. |
| 874 | 6 | `private Label familyHead(String family)` |  |
| 886 | 57 | `private VBox listRow(SectorsView.Row r, SectorsView.Gate said)` | One sector with something standing or on site: its icon, its name and what it runs at (or the homes let) - its gate only where it is not the one said on top - its workers, what it kept and its move on last month; the ... |

### UXM1: the row under the pointer lights its buildings on the map (lines 944-1131)

| line | len | member | says |
|---:|---:|---|---|
| 961 | 6 | `MapBuildings.Lit underPointer()` | What the row under the pointer lights on the map (MapCards.pageSet()), or null: none is, the row has left the window or the pointer, or the page is wide. |
| 969 | 3 | `boolean chainOnShow()` | Whether The chain is the page on show (MapLenses' call-outs stand at the town's edge beside it): Sectors' tab, no sector open, The chain at its top. |
| 974 | 1 | `List<String> underWords()` | The legend's lines under a set the row under the pointer lights in a tone (MapCards.toneLines()): "losing $12.2k a month". |
| 977 | 8 | `private void lightUnder(Region row, java.util.function.Supplier<MapBuildings.Lit> lights, List<String> words)` | The row now under the pointer and what it lights, or (lights null) the pointer gone from it: the map beside the panel lit again. |
| 987 | 7 | `private void opensLighting(Region row, Runnable go, String rest, java.util.function.Supplier<MapBuildings.Lit> lights, List<Str...` | A row that opens something, lit under the pointer as opens() lights it, and lighting what it is about on the map while the pointer is on it. |
| 996 | 7 | `private void opens(Region row, Runnable go, String rest)` | A row that opens something, lit under the pointer (chosen from isHover() where it is set: KP2). |
| 1004 | 7 | `private static Label rowWords(String text, String tone, String id)` |  |
| 1013 | 9 | `static String runsWords(SectorsView.Row r)` | What a row's plant runs at in words: the grocers' "handed over 93% of what was asked", a landlord's homes let, a plant's rate, or what is on site with nothing standing. |
| 1024 | 4 | `static double runsFill(SectorsView.Row r)` | The share of the bar under a row's name when it is not the share of all that was kept: what it runs at, the homes let, the groceries handed over. |
| 1030 | 8 | `private VBox foldsOf(List<SectorsView.Fold> folds)` | The sectors with nothing standing and nothing on site, a line a reason: the reason, how many, and the sectors as icons that open their books. |
| 1039 | 18 | `private HBox foldLine(SectorsView.Fold f)` |  |
| 1059 | 3 | `List<Sector> marketOrder()` | The sectors in Build's market order: by the group their own buildings are under (BuildCard.groupRank()), then as Sectors lists them. |
| 1070 | 14 | `HBox listVitals(SectorBooks books, List<Sector> order, boolean animate)` | The list's four figures: what they all kept, with its move on last month; how many lost, the two that lost most named; who works there, against the posts; and the range they run at, over every business with a plant an... |
| 1086 | 7 | `private VBox keptCell(SectorsView.Figures l, boolean animate)` | KEPT, counted up from last month's on a new month: the list's first figure and the chain's. |
| 1095 | 4 | `private VBox losingCell(SectorsView.Figures l, int of)` | LOSING: the two that lose most, and the rest behind the (i): the list's second figure and the chain's. |
| 1109 | 6 | `String groupWords(Sector sector)` | "Industry · food mills": the Build category and the group a sector's own buildings are under, once when they are one. |
| 1117 | 3 | `static Label caption(String text, String tone)` | A line of caption that wraps, in a colour. |
| 1122 | 9 | `static Label caption(String text, String tone, String more)` | ...with more style (KP2b: a table's note, with its room), given where the caption is made and not added to its style after. |

### THE INVESTORS' WORD, IN A KIND (0.7.30) (lines 1132-1296)

| line | len | member | says |
|---:|---:|---|---|
| 1144 | 15 | `static String kindIcon(BuildCard.WordKind k)` |  |
| 1161 | 8 | `static String kindColour(BuildCard.WordKind k)` | The kind's colour: its edge and its icon. |
| 1171 | 3 | `static String kindWord(BuildCard.WordKind k)` | ...and its word, before the sector's. |
| 1176 | 6 | `String sectorWords(BuildCard.SectorInvestors si)` | The words after the kind: what is on site of theirs, the build card's "nothing recorded" before a month has run, or the word with "Holding: " gone. |
| 1184 | 5 | `static String shortWord(String words)` | A word's short form for a card: a "Built", "Sold" or "Scrapped" word up to its " - " (the frame's line and the tooltip have the rest). |
| 1191 | 10 | `static String builtTag(String word)` | "+2 Industrial Bakery": what a "Built" word built, for the month's flash; null for any other word. |
| 1203 | 4 | `static String textColour(BuildCard.WordKind k)` | A kind's word in a colour that reads as text: the grey kinds' edge is too faint for words. |
| 1216 | 3 | `VBox investorsLine(BuildCard.SectorInvestors si, boolean animate, double iconBox)` | The investors' line (0.7.30): under every page's strip, 36 high on the raised ground with a 3 px edge in the kind's colour - its icon in a tinted square, the kind in a word and the sector's word whole ("Investors ›" a... |
| 1221 | 3 | `VBox investorsLine(BuildCard.SectorInvestors si, boolean animate, double iconBox, String room)` | ...with the room round it (the decision card's is more: KP2b, given where the line is made, not replaced in its style after). |
| 1226 | 35 | `VBox investorsLine(BuildCard.SectorInvestors si, boolean animate, double iconBox, String room, Node door)` | ...with a door at the right of its first row (the decision card's Construction ›), or none: null. |
| 1263 | 11 | `static HBox kindRow(BuildCard.WordKind k, String words, double box)` | One kind's row: its icon square, its word and the words after it, wrapping. |
| 1276 | 13 | `static void flash(Region r)` | A region's one flash in the building pink: a "Built" month landing (0.7.30). |
| 1291 | 5 | `static void noFlash(Region r)` | ...and where none is due: the region's effect is set to nothing and a fade still running on it from the last draw stopped (set on both sides, KP4). |

### ONE BUSINESS, THREE PAGES (lines 1297-1389)

| line | len | member | says |
|---:|---:|---|---|
| 1314 | 48 | `void drawSectorScreen()` |  |
| 1364 | 1 | `boolean saysItself(SectorBooks.SectorMonth now)` | Whether the page on show has its investors' word in itself, the decision card at its head: Investors' summary, of a business with a month recorded (its statement draws no card, and a page with nothing recorded draws o... |
| 1367 | 1 | `boolean showsInvestorsLine()` | Whether the investors' status line is drawn on this page at all (UX21): on Investors alone, by the page itself or by the frame over it. |
| 1370 | 19 | `private VBox pageOf(Sector sector, SectorBooks.SectorMonth now, SectorBooks.SectorMonth then, BuildCard.SectorInvestors si, boo...` | The open business's page, on the column it is drawn in. |

### THE BOOKS (UX21, S5b): TWO VIEWS, THE SWITCH AT ITS TOP (lines 1390-2006)

| line | len | member | says |
|---:|---:|---|---|
| 1443 | 5 | `void booksPage(VBox p, Sector sector, SectorBooks.SectorMonth now, SectorBooks.SectorMonth then, boolean animate)` | THE BOOKS: the Picture or the Statement, as `statementView` says, under a scope of its own. |
| 1449 | 4 | `private<N extends Node> N booksNode(String target, N n)` |  |
| 1455 | 9 | `private VBox picturePage(Sector sector, SectorBooks.SectorMonth now, SectorBooks.SectorMonth then, boolean animate)` | The Picture: the money as a Sankey, what it owns against whose it is, and where its cash went. |
| 1466 | 10 | `private static Label bookLink(String words, Runnable go)` | A card's head link: its words and a mark, opening what it names. |
| 1478 | 23 | `private VBox moneyCard(Sector sector, SectorBooks.SectorMonth now, SectorBooks.SectorMonth then)` | THE MONTH'S MONEY: SectorStatements.sankey on the one drawer at the page's width, and under it what the statement's profit leaves outside the picture. |
| 1503 | 65 | `private VBox ownsCard(Sector sector, SectorBooks.SectorMonth now, SectorBooks.SectorMonth then)` | WHAT IT OWNS, AND WHOSE IT IS: the sheet as two bars on one scale, and three figures - return on equity, debt to equity and what it could borrow at. |
| 1570 | 39 | `private VBox cashBridgeCard(Sector sector, SectorBooks.SectorMonth now, SectorBooks.SectorMonth then, boolean animate)` | CASH: WHERE IT WENT: the month's cash as a bridge in the cash flows' three sections, and free cash flow, what its owners took of it, and its cash in days. |
| 1611 | 16 | `void openBookDoor(String door)` | A door of the Sankey (SectorStatements.DOOR_INCOME or DOOR_CASH and a row's id): the Statement view at that statement, the row's line open where it folds. |
| 1629 | 6 | `void showBooksAt(String target)` | The Statement view on, its scroll to land on a part of it (a name of CHIP_TARGETS), at the page's top first. |
| 1637 | 13 | `private void landBooksScroll()` | After a draw: the scroll lands on the part a door or a link asked for, once the page is laid out; a part not on show leaves it at the top. |
| 1652 | 11 | `void scrollTo(Node target)` | Scroll the page to a node on it (InfrastructureScreen's). |
| 1665 | 6 | `private void chipPicked(String chip)` | A chip of the Statement view picked: the scroll goes to its statement, with no redraw. |
| 1673 | 31 | `private VBox statementPage(Sector sector, SectorBooks.SectorMonth now, SectorBooks.SectorMonth then)` | The Statement view: a chip to each statement, the four in their order, then the notes. |
| 1706 | 14 | `private VBox profitCard(Sector sector, SectorBooks.SectorMonth now, SectorBooks.SectorMonth then)` | The statement of profit or loss, with its notes opening in place. |
| 1722 | 13 | `private VBox positionCard(Sector sector, SectorBooks.SectorMonth now, SectorBooks.SectorMonth then)` | The statement of financial position: the classified sheet, its balance ticked from the model's own check. |
| 1737 | 15 | `private java.util.function.IntFunction<Node> sheetNotes(Sector sector, SectorStatements.Table t, Formats.Unit unit, SectorBooks...` | What each note of the sheet opens on, by its number (null for a number it has none). |
| 1754 | 1 | `private static String foldKey(Sector sector, String statement)` | The key of a statement's fold in `detailsOpen`: kept while the game runs, never saved. |
| 1757 | 13 | `private Label foldToggle(String key, boolean opened)` | A statement's fold: a line that says what it opens, "▸" while it is folded, "▾" while open. |
| 1772 | 9 | `private static SectorStatements.Table bottomLines(SectorStatements.Table t, String...also)` | A statement folded to its bottom lines: its subtotals and totals, a residual that shows (NOT ACCOUNTED FOR), and the lines named. |
| 1783 | 14 | `private VBox cashFlowsCard(Sector sector, SectorBooks.SectorMonth now, SectorBooks.SectorMonth then)` | The statement of cash flows: folded to its bottom lines, open in place. |
| 1799 | 14 | `private VBox equityCard(Sector sector, SectorBooks.SectorMonth now, SectorStatements.Table eq)` | The statement of changes in equity: folded to where it began and where it ended, open in place. |
| 1815 | 28 | `private VBox notesPart(Sector sector, SectorBooks.SectorMonth now, SectorBooks.SectorMonth then)` | THE NOTES: its ratios, its debt by kind and by when it falls due, and what it borrows on - what the old pages held under their statements. |
| 1845 | 4 | `String familyOf(Sector sector)` | The Build words the business's family is told in: its category ("Industry"), or null with no buildings of its own (BuildCard.categoryOf). |
| 1851 | 4 | `String groupOn(Sector sector)` | The name the swatch line gives the business's group "as on Build": its group ("Food"), else its category, else nothing. |
| 1857 | 37 | `private HBox titleOf(Sector sector, boolean crumb)` | The business's icon, name and family on one line, after "Sectors ›" and its separator when `crumb` (the wide frame's; the panel has its own way back). |
| 1899 | 22 | `private HBox whoLine(Sector sector, boolean narrow)` | Who it is, under the name (UX19 mockup 4): a swatch in Build's colour and the group its buildings are under, "Food, as on Build", and what the business is, the blurb today's (i) held. |
| 1923 | 13 | `VBox sectorHead(Sector sector)` | The head: "Sectors ›" - the way back - the business's icon, name and family, a door to its buildings on Build, and under them who it is (UX21). |
| 1938 | 4 | `VBox panelHead(Sector sector)` | The head beside the map (UX21): the same who it is, without the way back the panel's own title carries. |
| 1944 | 5 | `static String cashNote(SectorBooks.SectorMonth now)` | CASH's note: the days of its costs the cash lasts (SectorStatements.daysOfCash), or the overdraft; "in its own account" where it spends nothing to measure by. |
| 1951 | 1 | `static String owesFigure(SectorBooks.SectorMonth now)` | OWES' figure: what it owes in loans and bonds, or "nothing". |
| 1954 | 4 | `static String owesWords(boolean blocked, int blockedMonths, double rate)` | OWES' note: the ban, or what new borrowing would cost it a year (BusinessDebtManager.getRate), said as the Cash & debt page says the rate. |
| 1960 | 6 | `static String keptNote(SectorBooks.SectorMonth now, SectorBooks.SectorMonth then)` | KEPT's note: "after tax" until there is a last month, then what it moved on it. |
| 1974 | 26 | `HBox sectorVitals(Sector sector, SectorBooks.SectorMonth now, SectorBooks.SectorMonth then, boolean animate)` | The four figures (UX21): KEPT with its move, MARGIN, CASH in the days of its costs it lasts, OWES with what borrowing would cost it. |
| 2002 | 4 | `static String handedTone(Retail shops)` | ...its verdict: what went unhanded, on GOING SHORT's own lines (the UI spec's D10) - one hunger rule, not a second. |

### the screen's own pieces (lines 2007-2262)

| line | len | member | says |
|---:|---:|---|---|
| 2010 | 1 | `static String m(double thousands)` | Money in the model's thousands, as the statements write it: "$13.6M". |
| 2013 | 1 | `static String marginWords(double share)` | A margin to a tenth of a per cent, with no sign on one that rounds to nothing (B11). |
| 2016 | 3 | `static VBox kpi(String label, String value, String note, String tone, String info, String where, Runnable go)` | A limit cell with an (i) after its label when `info` is not null. |
| 2021 | 14 | `static VBox kpi(String label, String value, String note, String tone, String noteTone, String info, String where, Runnable go)` | ...with the note in a colour of its own (a move on last month, up or down), given where the cell is made (KP2b: it was set after). |
| 2037 | 1 | `static Label figureOf(VBox cell)` | A limit cell's figure, for its count-up. |
| 2041 | 17 | `static void countUp(Label label, double from, double to, java.util.function.DoubleFunction<String> words)` | A figure counted from last month's to this month's over COUNT_MILLIS, ending on this month's exactly (0.7.30). |
| 2064 | 4 | `static void stopCounting(javafx.scene.Node figure)` | A figure on a kept label that does not count at this draw has no count-up left running from the last (City History's stopCounting, KP1): the clock too fast to follow (UserInterface.countsUp()), or a redraw in the same... |
| 2073 | 16 | `static Region sweep(Region ring)` | A ring (Pieces.ring()) whose arc sweeps up from nothing over SWEEP_MILLIS - there is no last month's rate to sweep from (0.7.30). |
| 2091 | 7 | `static Region spring()` | A spacer that takes the room left in a row - a scope of its own (KP4), so one drawn only sometimes shifts no other region's node (a swatch would inherit its grow). |
| 2100 | 14 | `static HBox alertLine(String svg, String colour, String text, String info, Node right)` | One line that something is wrong or waiting: its icon in a colour, a few words, and the whole of it behind an (i). |
| 2116 | 9 | `static VBox card(Node...children)` | A card on the raised ground: a picture's frame. |
| 2127 | 12 | `static HBox head(String text, String info, Node right)` | A picture's caption in capitals, with an (i) after it when `info` is not null, and something at its right. |
| 2141 | 9 | `static Label figure(String text, double size, String tone)` | A figure, never cut, at a size, in a colour. |
| 2152 | 9 | `static Node withInfo(Node line, String info)` | An (i) after a statement line's label: the paragraph that sat under it (0.7.30). |
| 2163 | 3 | `java.util.Set<String> linesOpen(Sector sector)` | The statement lines open on one business's pages. |
| 2168 | 15 | `static HBox ratioRow(String name, String value, String colour, String info)` | A ratio as a chip in a row: its name, the chip, and its (i). |
| 2185 | 3 | `static VBox ratioColumn(String title, Node...rows)` | A ratio column, 300 wide, beside a statement. |
| 2190 | 39 | `static VBox ratioColumn(double pref, double max, String title, Node...rows)` | ...at a width of its own (KP2b: the borrowing and financing columns', given where the column is made, not set again after it). |
| 2231 | 17 | `static HBox keyPart(String colour, String name, String figure)` | One part of a bar's key: its swatch, its name and its figure. |
| 2250 | 5 | `static javafx.scene.layout.FlowPane flowOf(double gap, Node...what)` | What is handed it, side by side and wrapping. |
| 2257 | 5 | `static javafx.scene.layout.FlowPane key(List<HBox> parts)` | A bar's key, wrapping. |

### A STATEMENT LINE THAT OPENS (lines 2263-2351)

| line | len | member | says |
|---:|---:|---|---|
| 2296 | 4 | `HBox bookDetailRow(String label, String value, boolean indented, String tone)` | One line inside an opened statement line. |
| 2301 | 30 | `private HBox bookDetailRowOf(String label, String value, boolean indented, String tone)` |  |
| 2332 | 3 | `HBox bookDetailRow(String label, double amount, boolean indented)` |  |
| 2337 | 11 | `Label bookDetailNote(String text)` | A sentence at the bottom of an opened line, when the split has something to say. |

### THE INCOME STATEMENT (lines 2352-2353)

### what the two big lines open into (lines 2354-2453)

| line | len | member | says |
|---:|---:|---|---|
| 2367 | 5 | `VBox revenueDetail(Sector sector)` | Revenue, by good, each split into what the city took and what was shipped. |
| 2373 | 80 | `private VBox revenueDetailOf(Sector sector)` |  |

### INCOME · THE SHIPPERS BY DIVISION (FR4, 2026-10-20) (lines 2454-2806)

| line | len | member | says |
|---:|---:|---|---|
| 2478 | 60 | `Node shippersByDivision()` | The shippers billed this month, a column a division, or null when no haul has billed anyone yet. |
| 2540 | 19 | `HBox shipperRow(Node first, Node[] cells, String style)` | One row of the shippers table: its first column, then the figure columns at their width. |
| 2561 | 5 | `Label shipperTotal(double amount)` | A footer figure of the shippers table. |
| 2568 | 15 | `Label shipperFigure(double amount, Sector sector, String tone, String word)` | A shipper's figure for a division: a door to its input line, or a dash that opens nothing where the division billed it nothing. |
| 2585 | 5 | `void openInputLine(Sector shipper)` | A shipper's input line: its Income page, the Statement view, the cost of sales opened. |
| 2602 | 4 | `VBox inputsDetail(Sector sector)` | The cost of sales, by good, each split into what the city grew or made and what was landed. |
| 2607 | 77 | `private VBox inputsDetailOf(Sector sector)` |  |
| 2686 | 4 | `VBox wagesDetail(Sector sector)` | Wages by pay tier - which kind of worker this business is actually paying. |
| 2691 | 53 | `private VBox wagesDetailOf(Sector sector)` |  |
| 2756 | 4 | `VBox salesTaxDetail(Sector sector)` | The sales tax, as the ledger actually strikes it: charged on what was sold here, credited for what suppliers already remitted, and the difference remitted. |
| 2761 | 45 | `private VBox salesTaxDetailOf(Sector sector)` |  |

### INCOME (0.7.30; 0.7.74): A WATERFALL, IN SHORT, AND THE STATEMENT (lines 2807-2932)

| line | len | member | says |
|---:|---:|---|---|
| 2833 | 8 | `private static HBox ratio(String name, String value, String colour, String info)` | A ratio's row, a scope keyed by its name (KP4): a ratio that comes and goes with the month's figures shifts no other row's nodes. |
| 2846 | 3 | `static String pctWords(double share)` | A share as a ratio chip writes it: a tenth of a per cent, a dash where it means nothing. |
| 2851 | 3 | `static String timesWords(double x)` | Times over, a dash where it means nothing. |
| 2863 | 63 | `VBox incomeRatios(Sector sector, SectorStatements.Table t, SectorBooks.SectorMonth now)` | The Income page's ratios, both views: gross, operating and net margin, interest cover on the statement's operating profit (D10, F6), the effective tax rate, the wages' take and earnings a share - and its format's own:... |
| 2928 | 4 | `void openNote(Sector sector, String table, int note)` | A line's door into the Statement view at its statement with one note open (a detail's link to the note it came from). |

### THE BALANCE SHEET'S RATIOS (0.7.30; UX21) (lines 2933-3306)

| line | len | member | says |
|---:|---:|---|---|
| 2949 | 39 | `VBox balanceRatios(Sector sector, SectorStatements.Table t, SectorBooks.SectorMonth now, SectorBooks.SectorMonth then)` | The Balance sheet's ratios, both views: current and quick (what falls due within a year needs R2, so they read a dash the month after a load), debt to equity and to assets, the owners' share, return on equity a year o... |
| 2990 | 28 | `static VBox sheetRow(String name, List<Segment> parts, double scale, String total, List<HBox> keyParts)` | One bar of the sheet: its name, the bar on the sheet's scale, its total, and its key under it. |
| 3041 | 63 | `VBox ownersCard(int company, double bookEquity, double netIncome, boolean wide)` | Who owns a company, what a share is worth, and what it pays - as a card (0.7.30, D11), on a sector's Investors page since 0.7.75 (D7; its Balance sheet until then, which keeps a door to it - `wide`: the figures beside... |
| 3110 | 67 | `javafx.scene.layout.FlowPane marketStrip(int company, double bookEquity, double paid)` | The market in a strip of small figures (the owners card's, and the Investors page's share card behind its "Order book"): the quote, the bid and the ask, the last trade, fair value, the return, the yield, the market ca... |
| 3179 | 29 | `String ownersPolicy(int company)` | The owners card's (i): its regime and payout policy, and what it has raised and paid since founding. |
| 3210 | 19 | `static VBox miniFigure(String name, String value, String under, String tone, String info)` | One small figure in a strip: its name over it, a line under it, and an (i) when `info` is not null. |
| 3231 | 28 | `VBox orderBook(OrderBook shareBook)` | The order book's two sides, five levels each, as the old block's tables - in plain figures (B10). |
| 3265 | 6 | `void ownersBlock(VBox column, int company, double bookEquity, double netIncome)` | Who owns a company, for the Bank's Owners page: the owners card, in its statement column (0.7.30, D11; the block of statement lines this drew until then is the card's now). |
| 3278 | 28 | `Node sharePriceChart(int company)` | One company's share price over the city's life: the quote (the last trade until EM2, the desk's quote until 0.7.12 round 2) against what the register says a share is worth, both per founding share - the trend chart, w... |

### CASH AND CREDIT (0.7.30; UX21): THE BRIDGE ITS PICTURE DRAWS, AND WHAT (lines 3307-3670)

| line | len | member | says |
|---:|---:|---|---|
| 3319 | 18 | `static List<Step> cashSteps(SectorStatements.Table cash)` | The bridge's steps: the cash flow statement's three sections, each with its three biggest items as its tooltip, and NOT ACCOUNTED FOR when there is any. |
| 3339 | 17 | `static String biggest(SectorStatements.Table t, String head, String total)` | A section's three biggest lines this month, in words: "Profit for the month +$1.2M\nIts suppliers' credit, net −$310k". |
| 3362 | 19 | `VBox carryCard(Sector sector, SectorStatements.Table inc, SectorStatements.Table cash, SectorBooks.SectorMonth now)` | CAN IT CARRY WHAT IT OWES (the Cash & debt summary): interest cover on the statement's operating profit (D10), its debt over a year of what its trading brings in, and whether it can borrow at all. |
| 3383 | 28 | `List<Node> whenDue(Sector sector)` | WHEN IT FALLS DUE (R2), under what it owes by kind: within a year, in one to five, after five - the city debt's ladder colours; or not counted yet. |
| 3413 | 11 | `static VBox endFigure(String name, String value, String tone)` | A figure at a bridge's end: its name over it. |
| 3426 | 25 | `String spreadInfo(String key)` | The spread paragraph, behind the rate bar's (i) (the old page's note under "It pays"). |
| 3458 | 88 | `VBox creditPictures(Sector sector, SectorBooks.SectorMonth now)` | Beside the reconciliation: its rate in parts - prime, its own risk, its record, the book's concentration (BusinessDebtManager's pricing); its leverage on a scale to the default point, with the bank's watch line and ow... |
| 3551 | 119 | `List<Sector.Line> creditLines(Sector sector, SectorBooks.SectorMonth now)` | Every credit line the page had, as lines for the fact grid - its paragraphs as the notes under them (the grid's (i)s). |

### STATEMENT VIEWS (0.7.74): A SUMMARY AND A STATEMENT (lines 3671-3796)

| line | len | member | says |
|---:|---:|---|---|
| 3690 | 3 | `String viewFirst()` | The switch's first word on the page open: Picture on The books (UX21: its other view is the Sankey and the sheet, UX22's word for the bank's Its books), Summary on Investors. |
| 3732 | 9 | `List<SectorStatements.Row> landNoteRows(List<SectorStatements.Row> rows)` | Note 11's rows for the screen: SectorStatements.landNote()'s, each labelled with its square kilometres and its price a square metre (LandClassView.landNoteLabel()); the value is the statement's own column. |
| 3757 | 5 | `void pickView(boolean statement)` | The switch picked: this page in the other view, at its top. |
| 3764 | 3 | `SectorStatements.Table incomeTable(Sector sector, SectorBooks.SectorMonth now, SectorBooks.SectorMonth then)` | One business's income statement this month, its finance note from R1. |
| 3769 | 4 | `SectorStatements.Table sheetTable(Sector sector, SectorBooks.SectorMonth now, SectorBooks.SectorMonth then)` | ...and its sheet, its debt by when it falls due from R2. |
| 3775 | 5 | `StatementView.Columns columns(String shareWord)` | A statement's columns as the toolbar left them; `shareWord` null for one with no common size. |
| 3782 | 8 | `HBox toolbar(SectorStatements.Table t, String table, StatementView.Columns c, java.util.Set<String> open, java.util.function.In...` | A statement's toolbar: its two columns, and its notes opened and closed together (none without notes). |
| 3792 | 1 | `static String period(SectorBooks.SectorMonth now)` | "For the month of January 2200". |
| 3795 | 1 | `static String asAt(SectorBooks.SectorMonth now)` | "As January 2200 closed". |

### Income (lines 3797-3835)

| line | len | member | says |
|---:|---:|---|---|
| 3800 | 16 | `java.util.function.IntFunction<Node> incomeNotes(Sector sector, SectorStatements.Table t, Formats.Unit unit)` | What each note of a business's income statement opens on, by its number (null for a number it has none). |
| 3818 | 17 | `static String incomeInfo(String id, SectorBooks.SectorMonth now)` | An income statement row's (i), by id. |

### Balance sheet (lines 3836-3889)

| line | len | member | says |
|---:|---:|---|---|
| 3847 | 22 | `static String equityInfo(String id, SectorBooks.SectorMonth now)` | An equity statement row's (i), by id: R6's four parts, the founders' shares and the rest. |
| 3871 | 18 | `static String sheetInfo(String id, SectorBooks.SectorMonth now)` | A sheet row's (i), by id. |

### Cash & debt (lines 3890-4122)

| line | len | member | says |
|---:|---:|---|---|
| 3912 | 48 | `VBox scheduleCard(Sector sector)` | ITS DEBT THIS MONTH, BY KIND (the Cash & debt statement; R7): the roll-forward from last month's sheet to this month's - at the start, borrowed, repaid, written off, at the end - with each kind's rate and when the las... |
| 3962 | 12 | `static Formats.Unit scheduleUnit(SectorStatements.Schedule s, SectorBooks.SectorMonth now, SectorBooks.SectorMonth before)` | The one unit the schedule takes (UX8): what the largest of its rows needs, its total's among them. |
| 3976 | 17 | `private static Node scheduleRow(String kind, double[] v, double rate, double runsTo, Formats.Unit unit, boolean total)` | One kind's row of the schedule: its five figures, its rate and when the last of it falls due. |
| 3994 | 18 | `private static HBox scheduleRow(String[] words, String labelStyle, String figureStyle)` |  |
| 4014 | 21 | `static String cashInfo(String id, SectorBooks.SectorMonth now)` | A cash flow row's (i), by id. |
| 4042 | 1 | `private static double debtKind()` |  |
| 4044 | 1 | `private static double debtFigure()` |  |
| 4053 | 39 | `VBox debtCard(Sector sector)` | ITS DEBT, BY KIND AND BY WHEN IT FALLS DUE (the Cash & debt statement): each kind it owes on (R2) with when it falls due and the month's interest on it (R1), its suppliers on a line at no interest, and the city debt's... |
| 4093 | 7 | `private static HBox debtRow(String kind, double[] v, Formats.Unit unit, boolean total)` |  |
| 4101 | 21 | `private static HBox debtRow(String[] words, String labelStyle, String figureStyle)` |  |

### Investors (lines 4123-4763)

| line | len | member | says |
|---:|---:|---|---|
| 4131 | 19 | `void investorStatementView(VBox page, Sector sector, SectorBooks.SectorMonth now, SectorBooks.SectorMonth then, BuildCard.Secto...` | The investor report (spec 4.4): a share this month against last, who holds it and what it has raised and paid, how it is financed against the equity share it aims for, and since 0.7.75 every building at every gate (R4... |
| 4169 | 6 | `VBox everyGate(Sector sector)` | Every building it owns at every gate (R4): one row each, and what it means under it. |
| 4177 | 43 | `private VBox everyGateRows(List<BuildCard.Appraisal> all)` | Every gate in the panel (UX10): a building a block - its gates by name with their marks, what one earns, costs and takes to pay back, how it would pay, and what it means. |
| 4222 | 3 | `private static VBox gateFigure(String what, String figure, String tone)` | One of a building's figures in the panel, named over it. |
| 4226 | 80 | `private VBox everyGateOf(List<BuildCard.Appraisal> all)` |  |
| 4308 | 11 | `Node gateMark(BuildCard.GateMark g)` | One gate's mark: a tick, a cross with why behind a tooltip, or a dash where it is not one this building has. |
| 4321 | 6 | `static String paybackWords(double months)` | The months its estimate would take to earn what one costs, in months under two years and years past them; "never" when it would not pay. |
| 4329 | 11 | `static String paysWords(BuildCard.Appraisal a)` | How one would be paid for, as shares of its cost: "40% shares · 12% its own · 48% borrowed", the parts that are not nothing. |
| 4342 | 13 | `static String gateShort(BuildCard.GateMark g)` | A failed gate in two or three words, for the "so" line's second refusal: an INTEREST gate's a borrowing ban where that is why (0.7.122). |
| 4365 | 29 | `String soWords(BuildCard.Appraisal a)` | What a building's gates mean (R4's "so"): it passes every one; ground is all that stops it, which the player can buy; it would not pay, or not carry its interest on its whole cost (0.7.122), which no gate opening woul... |
| 4399 | 1 | **type** `record ShareRow(String label, String kind, java.util.function.ToDoubleFunction<SectorBooks.ShareFigures> of)` | The report's rows: its label, its kind - "n" a count, "$" money a share, "%" a share, "x" times, "M" money - and the figure of the model's record (SectorBooks.shareFigures()) it says, in the order the report draws them. |
| 4415 | 24 | `VBox shareReport(Sector sector, SectorBooks.SectorMonth now, SectorBooks.SectorMonth then)` | A SHARE: the report's first block, this month against last; saved since FW6, so counted after a load too (a save from before it reads "not counted" until a month has run). |
| 4441 | 10 | `static String shareWords(double v, String kind)` | One of the report's figures in words, by its kind. |
| 4455 | 19 | `private static HBox shareRow(String label, String now, String then, String labelStyle, String figureStyle)` |  |
| 4476 | 25 | `VBox whoHoldsIt(int company)` | WHO HOLDS IT: the households, the world and the bank's desk, and what it has raised from them and paid them since founding. |
| 4503 | 15 | `VBox howFinanced(int company, SectorBooks.SectorMonth now)` | HOW IT IS FINANCED: what it owes and its owners' equity, each a share of what it owns, against the equity share it aims for. |
| 4525 | 12 | `javafx.scene.layout.GridPane forShareholders(Sector sector, SectorBooks.SectorMonth now)` | FOR ITS SHAREHOLDERS (UX21): four figures of a share as the month closed, in the strip's look - earnings a share and the dividend a share (the month's, the dividend's total under it), the price over a year's earnings ... |
| 4539 | 13 | `List<ShareLadder.Mark> ladderMarks(int company)` | The marks of ITS SHARE's ladder, in the order they are drawn: the bid, the ask, the quote, the last trade and fair value - each with its price, NaN where the book has none. |
| 4554 | 4 | `static String returnsWords(double expectedReturn, double yield, double boughtBack)` | What the share's return, yield and buy-back say under the ladder: "returns 5.0% a year at the price · yields 2.0% · bought back 0.01%"; the last is left out in a month nothing was bought back. |
| 4565 | 81 | `VBox shareCard(Sector sector, SectorBooks.SectorMonth now)` | ITS SHARE (UX21): the share as a ladder - the bid and the ask as a band on one line, the quote, the last trade and fair value as marks, each with its price - under it what it returns, yields and had bought back, who h... |
| 4653 | 109 | **type** `static final class ShareLadder extends javafx.scene.layout.Pane` | A share's price ladder (UX21), a picture of the game's own: one line, the bid and the ask as a band on it, and a mark on it for each of the bid, the ask, the quote, the last trade and fair value, each labelled with it... |
| 4655 | 4 | **type** `record Mark(String name, double at, String colour)` _(in SectorScreen.ShareLadder)_ | One mark: its name, its price (NaN: not on the book, not drawn) and its colour. |
| 4657 | 1 | `String words()` _(in SectorScreen.ShareLadder.Mark)_ | The words of its label: "bid $17,704". |
| 4669 | 16 | `ShareLadder()` _(in SectorScreen.ShareLadder)_ |  |
| 4687 | 22 | `void set(List<Mark> now)` _(in SectorScreen.ShareLadder)_ | The marks as they stand now, the five of them in the order the ladder draws them; the scale is their least and greatest with a margin. |
| 4711 | 1 | `List<Mark> marks()` _(in SectorScreen.ShareLadder)_ | The marks as the ladder holds them: what the check reads against the register's and the exchange's own. |
| 4713 | 1 | `protected double computePrefWidth(double height)` _(in SectorScreen.ShareLadder)_ |  |
| 4714 | 1 | `protected double computeMinHeight(double width)` _(in SectorScreen.ShareLadder)_ |  |
| 4715 | 1 | `protected double computePrefHeight(double width)` _(in SectorScreen.ShareLadder)_ |  |
| 4717 | 1 | `private double x(double at, double w)` _(in SectorScreen.ShareLadder)_ |  |
| 4719 | 42 | `protected void layoutChildren()` _(in SectorScreen.ShareLadder)_ |  |

### THE INVESTORS (0.7.30): WHY ISN'T IT BUILDING, AND WHAT WOULD LET IT? (lines 4764-5174)

| line | len | member | says |
|---:|---:|---|---|
| 4790 | 94 | `void investorPage(VBox page, Sector sector, SectorBooks.SectorMonth now, BuildCard.SectorInvestors si, boolean animate)` |  |
| 4886 | 78 | `List<String[]> rules(Sector sector, SectorBooks.SectorMonth now)` | The rules it builds by, as {chip, its old note or null}: the landlords' mortgage tests or everybody else's interest test, the horizon and trend, the population, the headroom, the order rule, and the builders' exception. |
| 4966 | 19 | `static String losingInfo(int lossMonths, boolean nothingToSell)` | The LOSING tile's (i): where it stands against the rule, in the rule's own number (B9's "six" was a literal). |
| 4991 | 16 | `VBox decisionCard(BuildCard.SectorInvestors si, boolean animate)` | Its decision as a card, 56 high: the kind's icon in a square, the kind in a word, and the word whole; Retail's bank branches a second line; a "Built" month flashing once with what it built. |
| 5013 | 17 | `VBox buildingsList(List<BuildCard.Investors> weighed)` | Each building it can put up (UX21, the panel's page and the wide page's alike): a row each - its icon, its name and how many stand and are on site, "adds $X a month; its investors reckon $Y", at the right a tick "ever... |
| 5032 | 6 | `String addsWords(BuildingsTemplate t, BuildCard.Investors inv)` | What a building adds and what its investors reckon, as a row's second line: "adds $3.76B a month; its investors reckon $1.07B a month"; with one of them not measured, the other alone. |
| 5040 | 16 | `private Node gateOf(BuildCard.Investors inv)` | The first gate a building fails, or that it passes every one: each a scope of its own, drawn at the right of its row. |
| 5058 | 54 | `private VBox buildingRows(List<BuildCard.Investors> shown, List<BuildingsTemplate> templates)` | The buildings, a row each (UX21): the same in the panel's column and at the wide page's width; a click opens the building's category on Build. |
| 5127 | 35 | `private Node fitPill(BuildingsTemplate t)` | The player's Fit (R1b): one small pill on a building's row, "Fit <piece> - <cost>" at the verdict's cost, for the first piece known to the city (at its month, finds included: R5) with a building of the stack left to f... |
| 5163 | 11 | `private String fittingTerms(Game.CityRefit offer)` |  |

### ITS EQUIPMENT (R5, slice B2; research-design 2.2 and 5.5, mockup 4) (lines 5175-5374)

| line | len | member | says |
|---:|---:|---|---|
| 5200 | 1 | **type** `private record VerdictWords(String word, String line, String tone)` | How a piece's card says its verdict: the word, the line under it (null for none) and the colour of both. |
| 5207 | 11 | `private static VerdictWords verdictWords(EquipmentFit.Verdict v)` | A verdict in words: FITTED "all fitted"; PAYS "next: it pays" with what it earns back over its life against what it costs ("earns back $52k of $68k over 10 years"); NOT_YET "not worth it yet" with the same line, in th... |
| 5225 | 11 | `static String originWords(ResearchView.PieceRow row)` | Where a piece came from: "found here, May 1973 · 1.5 years before the world" for one the city's researchers found first, "from abroad, June 1974" for one the world had on history's date (a discovery, or a year later t... |
| 5238 | 10 | `VBox equipmentCards(List<ResearchView.PieceRow> rows)` | A card for each piece the rows hold, in the order the pieces first appear (a piece is the same on every kind of building that carries it). |
| 5250 | 18 | `private VBox equipmentCard(List<ResearchView.PieceRow> rows)` | One piece's card: its name, where it came from, what it does (a find's own words) and a row for each kind of building that carries it. |
| 5270 | 46 | `private GridPane equipmentRows(List<ResearchView.PieceRow> rows)` | A piece's rows, one for each kind of building: its name, how many carry the piece (and how many are being fitted), and the verdict. |
| 5318 | 11 | `static String gateIcon(BuildCard.GateKind k)` | A gate's icon: the deposit's pick, the licence's cap, the staffing test's person, the land, the money - and the bank for the interest on its whole cost (0.7.122). |
| 5331 | 12 | `static VBox tile(String name, Node figure, String line, String edge, String info)` | One of WHAT STOPS IT's tiles: its name, its figure, a line, a colour for its edge when it is the stop, and an (i). |
| 5345 | 10 | `static HBox rule(String text, String info)` | A rule as a chip, with its old note behind an (i). |
| 5357 | 8 | `static HBox controlDoor(String svg, String words, Runnable go)` | A door to a control the player holds: its icon, and where it goes. |
| 5367 | 7 | `void openPolicy(String area, String page)` | Policy, on one of its pages, at its top. |

### OPERATIONS (0.7.30): INPUTS → THE PLANT → OUTPUTS (lines 5375-5460)

| line | len | member | says |
|---:|---:|---|---|
| 5409 | 51 | `void monthPage(VBox page, Sector sector, boolean animate)` | THE MONTH (UX21; was Operations, which stays a door to it): the picture first - every sector's (UX25: the refinery's, a materials industry's, or SectorView's for the rest) - then the month's rows and its ring (the flo... |

### THE MONTH · WHAT HOLDS THE PLANT, AND ITS BUILDINGS (UX21) (lines 5461-5605)

| line | len | member | says |
|---:|---:|---|---|
| 5484 | 6 | `static String holdsWords(SectorFlow.Plant p)` | The line under the tiles: which gate binds and what it does to the plant, or that none does. |
| 5492 | 30 | `VBox holdsCard(SectorFlow.Plant p)` | WHAT HOLDS THE PLANT: six tiles, the binding one lit, the line that says it and its door; the staffing figure at the head's right. |
| 5524 | 16 | `private VBox gateTile(SectorFlow.Plant p, int at, boolean lit, boolean narrow)` | One gate as a tile: its icon, the share it lets through, its word and a small bar; lit amber when it is the one that binds. |
| 5542 | 5 | `List<BuildingsTemplate> buildingsOf(Sector sector)` | The building templates the sector owns, in the catalogue's order (Sectors.ownerOf(), not the city's own). |
| 5549 | 4 | `double valueAddedOf(BuildingsTemplate t)` | A building's value added a month where the model has one (a maker's or an office's: BuildCard.valueAdded()), else NaN. |
| 5555 | 8 | `VBox buildingsCard(Sector sector, List<BuildingsTemplate> mine)` | ITS BUILDINGS: a row each - its name, how many stand and are on site, its value added a month where there is one - and a row opens its card on Build. |
| 5565 | 34 | `private HBox buildingRow(Sector sector, BuildingsTemplate t)` | One building: its icon and name, how many stand (and on site), and its value added a month. |
| 5601 | 4 | `static String buildingCount(long standing, long onSite)` | How many of a building stand and are on site, as a row says it: "3 standing", "none", "2 standing · 1 on site". |

### OPERATIONS · HOW ITS TONNES MOVE (FR4, 2026-10-20) (lines 5606-5939)

| line | len | member | says |
|---:|---:|---|---|
| 5667 | 13 | `List<Node> tonnesPanels(Sector sector)` | The strip's cards for a business: none for one with no freight. |
| 5682 | 5 | `void openFreightAt(FreightView.Division division)` | A division on Freight's page, from another business's: its books open on the division chosen. |
| 5689 | 10 | `Label worksDoor(String words, FreightView.Division division)` | A door to a division on Freight's page, in the accent: "Haulage ›". |
| 5701 | 18 | `VBox tonnesCard(FreightView.Tonnes t)` | HOW ITS TONNES MOVE: a line a good and way, the key, the month's bill by division, and what a siding saves. |
| 5721 | 3 | `Region moveRow(Haulage.Move move)` | One good's way: its name and tonnes, then its legs in the order the tonnes travel. |
| 5726 | 26 | `private VBox moveRows(Haulage.Move move)` | ...and in the panel (UX10): its name and tonnes on a line, its legs under it, each half the width; a good in vans says so on a line of its own. |
| 5756 | 6 | `private Node longHaulCell(Haulage.Move move, boolean landed)` |  |
| 5763 | 6 | `private Node cityCell(Haulage.Move move, boolean landed)` |  |
| 5770 | 36 | `private HBox moveRowWide(Haulage.Move move)` |  |
| 5808 | 9 | `VBox legCell(String caption, List<FreightView.Row> rows, double scale)` | A leg's bar under its caption, to a line's own tonnes, each mode a door to its division on Freight's page. |
| 5819 | 3 | `static FreightView.Row tonnesRow(FreightView.Leg leg, FreightView.Mode mode, double tonnes)` | One bar of a leg: a mode's tonnes, paid abroad where the mode is, and the division it opens. |
| 5824 | 19 | `javafx.scene.layout.FlowPane tonnesKey(FreightView.Tonnes t)` | The key under the lines: a swatch a mode it used, with its tonnes in the month, and the hatching. |
| 5845 | 8 | `HBox modeKey(FreightView.Mode mode, double tonnes)` | One item of a key: a mode's swatch (hatched where paid abroad), its name and its tonnes. |
| 5855 | 32 | `Node freightBill(FreightView.Tonnes t)` | THE MONTH'S FREIGHT BILL, by division: a bar of the three statement lines, a row each, and the sum; null with no bill. |
| 5889 | 23 | `HBox billRow(FreightView.Division division, double bill, String why)` | A division's row of the bill: its dot and door, what it was for, and the money; a dash where it billed nothing. |
| 5914 | 25 | `Node sidingLine(FreightView.Tonnes t)` | What a siding saves: what the one it has already carries, or - said to be a "would" - what one would; null where the trucks carry nothing. |

### ...and Iron & Steel's Pelletising Plant, before and after a siding (lines 5940-5977)

| line | len | member | says |
|---:|---:|---|---|
| 5943 | 16 | `VBox pelletCard(FreightView.Plant plant)` | THE PELLETISING PLANT'S CITY LEGS, at nameplate: all by truck, and with a siding, side by side. |
| 5961 | 16 | `VBox planHalf(String tag, FreightView.Plan plan, double tonnes)` | One way of moving the plant's tonnes: its tag, the trucks it takes, the tonnes by mode and what a month of haulage costs. |

### OPERATIONS · THE REFINERY (0.7.95) (lines 5978-6439)

| line | len | member | says |
|---:|---:|---|---|
| 6009 | 30 | `VBox refineryCard(RefineryView.View v)` | Refining's picture and strip, or a line saying why there is nothing to draw. |
| 6045 | 38 | **type** `static final class RefineryPicture extends javafx.scene.layout.Pane` | The picture: RefineryView.picture() at the pane's width, painted. |
| 6054 | 6 | `RefineryPicture()` _(in SectorScreen.RefineryPicture)_ |  |
| 6062 | 7 | `void set(RefineryView.View view, Sectors sectors)` _(in SectorScreen.RefineryPicture)_ | The month's view: painted again only where it moved (records compare by value) or the width does. |
| 6070 | 12 | `private void draw(double width)` _(in SectorScreen.RefineryPicture)_ |  |
| 6085 | 14 | `static List<Node> paint(RefineryView.Picture p, Sectors sectors)` | A picture's shapes as nodes, in its painting order: the ribbons, the boxes over them, the outlines, lines, icons and words. |
| 6106 | 4 | `static List<Node> shapes(List<RefineryView.Ribbon> ribbons, List<RefineryView.Box> boxes, List<RefineryView.Outline> outlines, ...` | A picture's ribbons, the boxes over them, its outlines and lines, as nodes in that order (the refinery's and, since 0.7.143, the materials industries'). |
| 6116 | 17 | `static List<Node> shapes(List<RefineryView.Ribbon> ribbons, List<RefineryView.Box> boxes, List<RefineryView.Outline> outlines, ...` | ...and, for the sectors' picture (UX25), each ribbon with the words it says under the pointer (the tip at its own index of `tips`; none where the list is null or runs short) and each box that opens a sector on a click... |
| 6135 | 3 | `private static Node ribbon(RefineryView.Ribbon r)` | A ribbon: the one painter's (UX24, SankeyPane.ribbon), filled in its colours (hatched where imported), out of the pointer's way. |
| 6140 | 11 | `private static Node ribbon(RefineryView.Ribbon r, String tip)` | ...or, where it has a tip (UX25: a sector's picture), under the pointer with the words it says, as a box's are. |
| 6153 | 3 | `private static Node box(RefineryView.Box b)` | A box: a rectangle, with the words it says under the pointer where it has any, and out of the pointer's way where it has none. |
| 6158 | 30 | `private static Node box(RefineryView.Box b, Runnable go)` | ...or, where `go` is given (UX25: a sector's party), a hand over it that runs `go` on a click that was not a drag. |
| 6190 | 8 | `private static Node outline(RefineryView.Outline o)` | An outline: an SVG path, filled and stroked as it says. |
| 6200 | 10 | `private static Node line(RefineryView.Line l)` | A line, in its colour. |
| 6212 | 21 | `static List<Node> text(RefineryView.Words w)` | A word and the run after it on its line, from its baseline, aligned on its x; over a halo of the ground if it asks. |
| 6235 | 9 | `private static javafx.scene.text.Text run(RefineryView.Words r)` | One run of words: its text, in its face and colour (a scope of its own: the halo's stroke is on a halo alone). |
| 6246 | 15 | `private static javafx.scene.text.Text halo(javafx.scene.text.Text t, double x, double y)` | A run's halo: the same words in the ground's colour, stroked round, under it. |
| 6263 | 9 | `static javafx.scene.text.Font font(RefineryView.Face f, double size)` | A picture's face at a size: Plex Sans at its three weights, Plex Mono at two. |
| 6274 | 19 | `static String iconOf(RefineryView.Mark m, Sectors sectors)` | What an icon of the picture's is drawn as. |
| 6295 | 8 | `static javafx.scene.paint.ImagePattern hatch(String colour, double opacity)` | The import's hatching in a colour (mockup 1's: a stripe at .85 every eight pixels on a ground at .14), at an opacity; one pattern a colour and opacity. |
| 6309 | 22 | `static javafx.scene.image.Image stillImage(int n, java.util.function.BiFunction<Integer, Integer, javafx.scene.paint.Color> col...` | A square image of these colours that never changes, read from a PNG made here. |
| 6333 | 7 | `private static void chunk(java.nio.ByteBuffer png, String name, byte[] bytes, int length)` | One chunk of a PNG: its length, its name, its bytes and their CRC. |
| 6345 | 19 | `static VBox refineryStrip(RefineryView.View v)` | THIS MONTH, BY PRODUCT: its heading, and a cell a product in equal columns. |
| 6366 | 9 | `private static int stripAcross(GridPane grid, int cells)` | A strip's columns: a cell each across the page, or two in the panel (UX10). |
| 6377 | 8 | `private static Node stripTop(Label head, Label words)` | A strip's heading and its words: beside it, or under it and wrapping in the panel. |
| 6387 | 52 | `static VBox stripCell(RefineryView.Cell c)` | One product's cell: its swatch and name, its bar, and its five lines. |

### OPERATIONS · THE MATERIALS INDUSTRIES (0.7.143) (lines 6440-6674)

| line | len | member | says |
|---:|---:|---|---|
| 6469 | 33 | `VBox industryCard(IndustryView.View v)` | A materials industry's picture and strip, or a line saying why there is nothing to draw. |
| 6504 | 6 | `static Label monoCaption(String words)` | A picture's scale in words, in mono at the picture's size (the refinery's and the materials industries'). |
| 6516 | 38 | **type** `static final class IndustryPane extends javafx.scene.layout.Pane` | The picture: IndustryPicture.picture() at the pane's width, painted. |
| 6525 | 6 | `IndustryPane()` _(in SectorScreen.IndustryPane)_ |  |
| 6533 | 7 | `void set(Game game, IndustryView.View view)` _(in SectorScreen.IndustryPane)_ | The month's view: painted again only where it moved (records compare by value) or the width does. |
| 6541 | 12 | `private void draw(double width)` _(in SectorScreen.IndustryPane)_ |  |
| 6556 | 14 | `static List<Node> paintIndustry(IndustryPicture.Picture p, Sectors sectors)` | A materials picture's shapes as nodes, in its painting order: the ribbons, the boxes over them, the outlines, lines, icons and words. |
| 6572 | 23 | `static String iconOf(IndustryPicture.Mark m, Sectors sectors)` | What an icon of a materials picture's is drawn as: a field by its resource, the works by their roof. |
| 6597 | 3 | `static VBox industryStrip(IndustryView.View v)` | THIS MONTH, CELL BY CELL: its heading, and a cell a field, the forest, a product, the old metal or the power, in equal columns. |
| 6605 | 18 | `static VBox cellStrip(String headWords, String stripWords, List<IndustryPicture.Cell> cells)` | A strip of IndustryPicture.Cells under a heading and its words, in equal columns (UX25: the one painter of the materials industries' strip and of every other sector's; the nodes it makes for an industry are the same a... |
| 6625 | 49 | `static VBox industryCell(IndustryPicture.Cell c)` | One cell: its swatch and name, its bar in its segments, and its lines. |

### THE MONTH · THE HOMES (REU1) (lines 6675-6893)

| line | len | member | says |
|---:|---:|---|---|
| 6701 | 31 | `VBox housingCard(HousingView.View v)` | The city's homes: the picture, the cells, the listings and the table (wide), or the cells and a door to Wide (the panel). |
| 6735 | 23 | `static VBox housingStrip(List<IndustryPicture.Cell> cells)` | The homes' strip as cellStrip draws a strip, but at most HousingPicture.STRIP_ACROSS cells a row on the wide page (two in the panel, as every strip): its own grid beside cellStrip, which is left as it is for the indus... |
| 6760 | 16 | `static VBox housingListings(List<String> lines)` | The homes listed for sale, a line a row of the model's, under a heading; a line saying none when there are none. |
| 6778 | 21 | `static VBox housingTable(List<HousingPicture.TableLine> lines)` | Every class of home: a form's line (its sums) and its classes' under it, in columns, the figures in mono at the right. |
| 6801 | 14 | `static Label tableCell(String words, int column, boolean head, boolean form)` | A cell of the table: its words, the first column in sans at the left, the rest in mono at the right; every value set on both sides. |
| 6817 | 14 | `static List<Node> paintHousing(IndustryPicture.Picture p, Game game)` | A homes picture's shapes as nodes, in its painting order: the boxes, the pictograms, the words. |
| 6833 | 8 | `static String housingIcon(IndustryPicture.Mark m, Game game)` | A pictogram of the homes picture: a form's by its building's look (BuildingLook, the Build tab's), the parking's a car. |
| 6847 | 46 | **type** `static final class HousingPane extends javafx.scene.layout.Pane` | The homes picture: HousingPicture.picture() at the pane's width, painted, as tall as the picture is (a row a form). |
| 6855 | 6 | `HousingPane()` _(in SectorScreen.HousingPane)_ |  |
| 6863 | 8 | `void set(Game game, HousingView.View view)` _(in SectorScreen.HousingPane)_ | The month's view: painted again only where it moved (records compare by value) or the width does. |
| 6873 | 3 | `String scaleWords()` _(in SectorScreen.HousingPane)_ | The scale in words, of the picture on show. |
| 6877 | 15 | `private void draw(double width)` _(in SectorScreen.HousingPane)_ |  |

### THE MONTH · EVERY OTHER SECTOR'S PICTURE (UX25) (lines 6894-7213)

| line | len | member | says |
|---:|---:|---|---|
| 6937 | 44 | `VBox sectorCard(SectorView.View v)` | A sector's month as a picture and its strip, or a line saying why there is nothing to draw. |
| 6983 | 3 | `static VBox sectorStrip(SectorView.View v)` | THIS MONTH, CELL BY CELL, for a sector: SectorPicture.strip's cells on the materials' own painter. |
| 6988 | 4 | `void openSectorKey(String key)` | A press on a seller or a taker of the picture that is a sector (its key): that sector's page, as the list's row opens it. |
| 6997 | 34 | `static List<Node> paintSector(IndustryPicture.Picture p, List<String> tips, Sectors sectors, java.util.function.Consumer<String...` | A sector's picture's shapes as nodes (UX25), in painting order: paintIndustry's, with a tip on each ribbon (`tips` at its index) and a hand on the box and the icon of a seller or a taker that is a sector, which opens ... |
| 7040 | 173 | **type** `static final class SectorPane extends javafx.scene.layout.Pane` | A sector's picture: SectorPicture.picture() at the pane's width and the camera's zoom, painted, clipped to its view and moved under it by the camera. |
| 7062 | 43 | `SectorPane()` _(in SectorScreen.SectorPane)_ |  |
| 7107 | 7 | `private void size(double view)` _(in SectorScreen.SectorPane)_ | The pane's size for a view this tall: the view and the camera's row under it. |
| 7116 | 7 | `protected void layoutChildren()` _(in SectorScreen.SectorPane)_ |  |
| 7125 | 10 | `void set(Game game, SectorView.View view, SankeyPane.Camera camera, java.util.function.Consumer<String> open)` _(in SectorScreen.SectorPane)_ | The month's view and the camera: painted again only where the view (records compare by value), the width or the camera's zoom moved. |
| 7137 | 3 | `void scaleOn(Label out)` _(in SectorScreen.SectorPane)_ | The label that says the scale on show: told it again whenever the pane paints. |
| 7142 | 3 | `String scaleWords(IndustryPicture.Picture fallback)` _(in SectorScreen.SectorPane)_ | The scale on show in words: the painted picture's, or `fallback`'s before the pane has painted. |
| 7147 | 8 | `private void zoomAt(double px, double py, double factor)` _(in SectorScreen.SectorPane)_ | Zooms by a factor, the point under (px, py) of the view held where it is. |
| 7156 | 30 | `private void draw(double width)` _(in SectorScreen.SectorPane)_ |  |
| 7188 | 10 | `private void place()` _(in SectorScreen.SectorPane)_ | The picture moved under the view, held inside it: no shape painted again. |
| 7200 | 5 | `java.util.List<javafx.scene.Node> parts()` _(in SectorScreen.SectorPane)_ | What the pane holds now, for the bench (KeptBench.partsOf): the picture's shapes, then the camera's row. |
| 7207 | 1 | `double viewWidth()` _(in SectorScreen.SectorPane)_ | The view's size, px: the window the camera looks through. |
| 7208 | 1 | `double viewHeight()` _(in SectorScreen.SectorPane)_ |  |
| 7211 | 1 | `void wheel(double px, double py, double factor)` _(in SectorScreen.SectorPane)_ | The wheel's turn at a point, for the bench: zoomed by `factor` about (px, py). |

### OPERATIONS· THE OIL INDUSTRY (0.7.96) (lines 7214-7796)

| line | len | member | says |
|---:|---:|---|---|
| 7265 | 23 | `List<Node> oilPanels(OilView.View v)` | Oil's panels, in the page's order. |
| 7296 | 10 | `static VBox oilBox(Node...rows)` | A box of the page (mockup 2's .box): the panel's ground, an edge, its rows. |
| 7308 | 20 | `static HBox oilHead(String title, String line, String info, Node right)` | A box's heading: its title, its line, an (i), and something at its right. |
| 7330 | 9 | `static Label oilWords(String text, double size, String colour)` | Words at a size in a colour, wrapping. |
| 7341 | 3 | `static String oilWordsStyle(double size, String colour)` | The style oilWords() gives its label, whole: a caller that adds to it sets the sum, never reads the label's own. |
| 7346 | 8 | `static Label oilFigure(String text, double size, String colour)` | A figure at a size in a colour, the regular weight, never cut. |
| 7356 | 7 | `static void oilTip(Node n, String tip)` | A tooltip on a node. |
| 7365 | 9 | `static Region oilSwatch(String colour)` | A swatch: a product's or a series' colour in a small square. |
| 7376 | 35 | `static GridPane oilFigures(OilView.View v)` | The four figures across the page (mockup 2's .figs). |
| 7413 | 59 | `VBox oilWells(OilView.View v)` | THE WELLS: the two cards by kind, the chart with its legend, the investors' words. |
| 7474 | 11 | `static VBox oilCard(String svg, String name, String count)` | A wells card (mockup 2's .wc): its icon, its name, its count at the right. |
| 7487 | 11 | `static HBox oilFact(OilView.Fact f)` | A line of a wells card (mockup 2's .kv): its words, its figure at the right. |
| 7500 | 19 | `static VBox oilPlatform(OilView.PlatformLine p)` | A platform's lines (mockup 2's .plat): its colour, its name and its figure, and under them its words. |
| 7521 | 25 | `static GridPane oilTable(double[] widths, String[] heads, boolean[] right)` | A table's grid and its heads: a column a width (0: it takes the rest), each column's cells to the right where `right` says. |
| 7548 | 11 | `static HBox oilCell(Node n, boolean right)` | A cell: its node in the cell's padding, to the left or the right; a left cell's words wrap in the column's width. |
| 7561 | 10 | `static Region oilRule()` | A rule under a table's row. |
| 7573 | 10 | `static Label oilPill(String text, String colour)` | A pill (mockup 2's .pill): its words in its colour, an edge of it. |
| 7585 | 17 | `VBox oilUnits(OilView.View v)` | THE REFINERY: its units as a table, and the refiners' word. |
| 7604 | 30 | `private VBox oilUnitRows(OilView.View v)` | ...in the panel (UX10): a unit a few lines - its name, count and state, what it turns into what, its three figures named, and its words. |
| 7635 | 7 | `private static HBox unitFigure(String what, String figure, String tone)` |  |
| 7644 | 23 | `private static void unitRow(GridPane t, OilView.UnitLine u, int row)` | One unit's two grid rows, a rule and its cells, from grid row `row` of the table. |
| 7669 | 14 | `VBox oilProducts(OilView.View v)` | PRODUCTS: crude and the nine, a row each. |
| 7691 | 26 | `private VBox oilProductRows(OilView.View v)` | The products in the panel (UX10): what each costs here and the month's litres; the world's price, its ladder and where each went are the wide table's. |
| 7719 | 17 | `private static void productRow(GridPane t, OilView.ProductLine p, int row)` | One product's two grid rows, a rule and its cells, from grid row `row` of the table. |
| 7738 | 44 | `VBox oilReserve(OilView.View v)` | THE STRATEGIC RESERVE: its lines, and its two levers on dial cards; or the words that none stands. |
| 7784 | 12 | `static java.util.function.DoubleFunction<List<Pieces.Effect>> effects(Game g, java.util.function.DoubleFunction<List<OilView.Ef...` | A lever's effects (OilView.Effect) as the dial card's rows: tonnes in the model's words, money in the city's mark. |

### OPERATIONS · FREIGHT (FR4, 2026-10-19) (lines 7797-7934)

| line | len | member | says |
|---:|---:|---|---|
| 7852 | 9 | `static String modeColour(FreightView.Mode mode)` | The colour a mode's bar is drawn in: the world's lorries slate, the railway steel, the ships blue, Haulage's trucks sand, the sidings a step darker than the railway. |
| 7863 | 8 | `static String divisionColour(FreightView.Division division)` | The dot a division's chip wears: the mode it is mostly about, and steel for All. |
| 7873 | 1 | `static String n0(double v)` | A whole number with its thousands grouped. |
| 7876 | 1 | `static String tShort(double t)` | Tonnes in the short form: "412k t". |
| 7879 | 11 | `List<Node> freightPanels(FreightView.View v)` | Freight's cards, in the page's order: the division strip, then the chosen division. |
| 7892 | 5 | `void openFreightDivision(FreightView.Division division)` | One of the divisions, from the top of the page. |
| 7899 | 23 | `HBox freightStrip()` | DIVISION, and its four chips: All, Haulage, Rail, Ports, each with the dot of its mode. |
| 7924 | 10 | `Label freightDoor(String words, FreightView.Division division)` | A door to a division in the accent: "Haulage ›". |

### ALL (lines 7935-8200)

| line | len | member | says |
|---:|---:|---|---|
| 7938 | 29 | `List<Node> freightAll(FreightView.View v)` | The legs card, then a card a division. |
| 7969 | 4 | `VBox divisionCard(String title, FreightView.Division division, List<Sector.Line> lines)` | A division's summary: its name, a door into it, and its few figures. |
| 7975 | 4 | `static double legTonnes(FreightView.Legs legs, FreightView.Mode mode)` | The tonnes the legs chart keeps for a mode. |
| 7981 | 4 | `static String quoteWords(FreightView.Quote q)` | A quote as the division states it: a price a tonne, or a share of what a lorry charges; "estimated" until a month has struck it. |
| 7987 | 4 | `static String say(FreightView.Quote q, double value)` | One figure of a quote in its unit. |
| 7993 | 40 | `VBox freightLegs(FreightView.Legs legs)` | THE CITY'S FREIGHT THIS MONTH, IN LEGS: a bar a leg, its modes in segments, and the key. |
| 8035 | 6 | `static javafx.scene.layout.StackPane modeSwatch(FreightView.Mode mode, boolean abroad)` | A mode's swatch: its colour in a small block, hatched over where the tonnes are paid abroad. |
| 8043 | 7 | `private static javafx.scene.shape.Rectangle swatchBlock(javafx.scene.paint.Paint paint)` | One 14 by 10 block of a swatch, in a paint. |
| 8055 | 16 | `HBox legRow(FreightView.Leg leg, double total, List<FreightView.Row> rows, double scale)` | A leg: its name and tonnes, and its bar. |
| 8073 | 5 | `static LegBar legBar(List<FreightView.Row> rows, double scale, java.util.function.Consumer<FreightView.Division> door)` | A leg's bar, kept: the one the last draw made, told its rows and its scale (Kept: a picture is told its figures by set()). |
| 8089 | 111 | **type** `static final class LegBar extends javafx.scene.layout.Pane` | A leg's bar: its modes' tonnes end to end to the scale given, each in its mode's colour, hatched where the tonnes are paid abroad, named when the name fits and always in a tooltip, and a door to its division where it ... |
| 8101 | 10 | `LegBar()` _(in SectorScreen.LegBar)_ |  |
| 8113 | 27 | `void set(List<FreightView.Row> rows, double scale, java.util.function.Consumer<FreightView.Division> door)` _(in SectorScreen.LegBar)_ | The month's rows, scale and door: the parts are kept while the rows are as many as they were. |
| 8142 | 25 | `private void build()` _(in SectorScreen.LegBar)_ | The parts made afresh, a block, its stripe and its label a row, over the track. |
| 8169 | 5 | `private String layoutKey()` _(in SectorScreen.LegBar)_ | Every figure and word the layout reads, in one string: laid out again only when it differs. |
| 8175 | 24 | `protected void layoutChildren()` _(in SectorScreen.LegBar)_ |  |

### HAULAGE (lines 8201-8345)

| line | len | member | says |
|---:|---:|---|---|
| 8204 | 34 | `List<Node> haulagePanels(FreightView.View v)` | Haulage: its fleet, its price, its shippers. |
| 8251 | 13 | `VBox fleetCard(String title, String info, String sub, double have, double need, double asked, String colour, String words, Stri...` | A fleet card: its words, a bar against what is needed, and the fact grid under. |
| 8271 | 14 | `VBox quoteCard(String title, String info, String sub, FreightView.Quote q, String floorIs, String targetIs)` | A division's price: its bar against the rule's floor and target where the model keeps them, and the three figures under it - FLOOR, TARGET, QUOTE - a dash for the one it does not keep, "estimated" until a month has st... |
| 8287 | 9 | `static VBox quoteTile(String name, String is, String figure)` | One of a quote's three figures: its name, the figure, what it is. |
| 8298 | 29 | `VBox shippersCard(FreightView.View v, java.util.function.ToDoubleFunction<FreightView.Shipper> part, double total)` | SHIPPERS BILLED: the shippers this division billed, largest first, with the total: the sectors, each a door to its operations, and the power plants' fuel (PFR1), which has no page. |
| 8329 | 16 | `private HBox shipperRow(FreightView.Shipper s, java.util.function.ToDoubleFunction<FreightView.Shipper> part, double widest)` | One shipper's row: its name (a door to its operations where it is a sector), its bar and its bill. |

### RAIL (lines 8346-8402)

| line | len | member | says |
|---:|---:|---|---|
| 8349 | 41 | `List<Node> railPanels(FreightView.View v)` | Rail: its wagon sets, its quote, its shippers. |

### PORTS (lines 8403-8475)

| line | len | member | says |
|---:|---:|---|---|
| 8406 | 21 | `List<Node> portsPanels(FreightView.View v)` | Ports: the berths by kind, and the shippers billed for handling. |
| 8439 | 3 | `static Object berthScope(FreightView.Berth b)` | The scope a berth kind's row is made in (KP2b): its kind, and another for a kind with no berth standing - its quote's second line says nothing, and a wrapped label that had words and is emptied keeps the wrapping widt... |
| 8444 | 31 | `HBox berthRow(FreightView.Berth b)` | One kind of berth: its name, the berths, the fill bar with its tonnes, and the handling quote. |

### THE SHELF (0.7.45) (lines 8476-8636)

| line | len | member | says |
|---:|---:|---|---|
| 8485 | 4 | **type** `record ShelfWords(boolean counted, double shelf, double floor, double cap, double clearing, boolean clearin...` | THE SHELF's words and figures, worked out without drawing them. |
| 8491 | 7 | `static String wayWords(double speed)` | A share of the way in words: "a sixth", "a quarter", "half". |
| 8499 | 60 | `ShelfWords shelfWords(Retail r)` |  |
| 8561 | 10 | `static String throttleCategory(SectorFlow.Plant plant)` | The Build category that relieves the thinnest of a plant's power, road and health (D13's rule, one plant), or null. |
| 8580 | 56 | `VBox shelfCard(Retail r)` | THE SHELF: what a basket costs, beside the baskets and what limited them. |

### WHAT IT CHARGES (0.7.45) (lines 8637-9080)

| line | len | member | says |
|---:|---:|---|---|
| 8643 | 1 | **type** `record ChargesWords(double floor, double ceiling, double charged, double target, String line, String served...` | WHAT IT CHARGES' words and figures, worked out without drawing them. |
| 8650 | 3 | `static String served(double served, double reach, double wanted)` | "Served nothing" when a month counted a reach or a want and served none of it; a reload counts none of the three until its month runs (they are the month's flows, not saved), and that is not a month that served nothing. |
| 8654 | 9 | `static ChargesWords chargesWords(Restaurants k)` |  |
| 8664 | 9 | `static ChargesWords chargesWords(LuxuryRetail l)` |  |
| 8675 | 15 | `VBox marginCard(ChargesWords w)` | WHAT IT CHARGES: the margin as a run from its floor to its ceiling, the target a dashed rule. |
| 8692 | 17 | `VBox everyLine(Sector sector)` | The old page, whole: Sector.operations() drawn as statement lines. |
| 8718 | 27 | `VBox flowCard(Sector sector, SectorFlow.Flow flow, boolean animate)` | The flow: the rows as the card has always printed them - what goes in, the plant with its ring and its six throttles, what comes out - so no figure is lost. |
| 8750 | 49 | `VBox inputsColumn(Sector sector, SectorFlow.Flow flow)` | WHAT GOES IN: each good bought - the city's part and the world's - and each service, by name. |
| 8801 | 9 | `static HBox rowHead(Node name, String info, String money)` | A row's head: its name (and its (i)), and its money at the right. |
| 8812 | 29 | `VBox inputRow(SectorFlow.In i, boolean counted)` | One good bought: its name, the city's part and the world's on a bar, the units and the share, the money; or a service, by name. |
| 8843 | 16 | `static String inputWords(SectorFlow.In i)` | A good bought, in words: "82,647 t · 7% from the city · on hand 3,478 vans". |
| 8861 | 4 | `static String units(double n, Good g)` | A count of a good in its unit, "under 1 van" for a fraction that would read "0 vans". |
| 8872 | 55 | `VBox plantCard(Sector sector, SectorFlow.Flow flow, boolean animate)` | THE PLANT: how many stand and are on site; a ring of the rate it runs at, sweeping up on a new month. |
| 8929 | 8 | `static HBox centred(Node n)` | A node centred in a row of its own. |
| 8939 | 17 | `VBox outputsColumn(SectorFlow.Flow flow)` | WHAT COMES OUT: each good made against what it could make - sold here, shipped, into stock, idled - its price and cost; and work billed. |
| 8958 | 41 | `private VBox outputRow(SectorFlow.Out o, SectorFlow.Flow flow)` | One good made: its name, price and money, its bar of where it went, and its words. |
| 9001 | 29 | `static String outputWords(SectorFlow.Out o, BuildCard.Note note)` | A good made, in words: "made 78,615 t of 203,400 · 32,018 here · 46,598 shipped"; a seller-priced one against the Build note's capacity. |
| 9032 | 9 | `static String coverWords(BuildCard.Note note)` | What a seller-priced good's capacity is, in the Build note's words. |
| 9043 | 6 | `static String railWords(BuildCard.Note note, boolean counted)` | The railway's work against its track, off Build's note (RAIL {the city's trade in tonnes, the network's capacity}); null for anyone else. |
| 9055 | 5 | `static HBox noteInLayers(String shown, String whole)` | A sector's note in two layers (0.7.21; Sector.Line.note(shown, whole)): the short line where statementNote() would put the paragraph, and the paragraph behind its (i). |
| 9062 | 5 | `static String moveColour(String tone)` | The colour of the list's KEPT move: SectorsView's tone, the name of the Palette area it is coloured from. |
| 9069 | 11 | `static String toneColour(Sector.Line.Tone tone)` | The palette colour a sector's line asked for, or none. |

