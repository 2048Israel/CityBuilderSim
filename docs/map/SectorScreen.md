# SectorScreen.java - 9,057 lines · 421 methods · 106 constants · interface

`ham/citybuildersim/ui/SectorScreen.java` - generated 2026-12-13 by CodeMap; line numbers are as of that run.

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

**Uses:** [Palette](Palette.md) (1098), [Kept](Kept.md) (964), [Sector](Sector.md) (226), [SectorStatements](SectorStatements.md) (143), [FreightView](FreightView.md) (128), [OilView](OilView.md) (122), [Icons](Icons.md) (107), [SectorBooks](SectorBooks.md) (100), [StatementView](StatementView.md) (98), [RefineryView](RefineryView.md) (90), [BuildCard](BuildCard.md) (76), [BuildScreen](BuildScreen.md) (60), [SectorsView](SectorsView.md) (57), [IndustryPicture](IndustryPicture.md) (53), [SectorFlow](SectorFlow.md) (39), [Formats](Formats.md) (37), [ChainView](ChainView.md) (27), [HousingPicture](HousingPicture.md) (23), [PanelPieces](PanelPieces.md) (22), [SankeyPane](SankeyPane.md) (22), [BusinessDebtManager](BusinessDebtManager.md) (20), [BuildingsTemplate](BuildingsTemplate.md) (19), [BusinessInvestment](BusinessInvestment.md) (18), [ResearchView](ResearchView.md) (16), [Equity](Equity.md) (15), [BuildAdvice](BuildAdvice.md) (13), [SectorPicture](SectorPicture.md) (13), [Pieces](Pieces.md) (12), [CityCalendar](CityCalendar.md) (11), [Game](Game.md) (11)... and 48 more

**Used by (20):** [BankScreen](BankScreen.md), [BooksBench](BooksBench.md), [BuildScreen](BuildScreen.md), [CentralBankScreen](CentralBankScreen.md), [EconomyPage](EconomyPage.md), [Frame](Frame.md), [FundScreen](FundScreen.md), [HistoryScreen](HistoryScreen.md), [KeptBench](KeptBench.md), [KeptTextBench](KeptTextBench.md), [LandScreen](LandScreen.md), [MapBench](MapBench.md), [MapCards](MapCards.md), [MapLenses](MapLenses.md), [PagePictures](PagePictures.md), [SankeyPane](SankeyPane.md), [SectorPanel](SectorPanel.md), [StatementView](StatementView.md), [TradeScreen](TradeScreen.md), [UserInterface](UserInterface.md)

## Sections

| line | section |
|---:|---|
| 86 | THE SECTOR ECONOMY. |
| 352 | · THE LIST (0.7.30) |
| 943 | · UXM1: the row under the pointer lights its buildings on the map |
| 1131 | · THE INVESTORS' WORD, IN A KIND (0.7.30) |
| 1296 | ONE BUSINESS, THREE PAGES |
| 1389 | THE BOOKS (UX21, S5b): TWO VIEWS, THE SWITCH AT ITS TOP |
| 2006 | · the screen's own pieces |
| 2262 | A STATEMENT LINE THAT OPENS |
| 2351 | · THE INCOME STATEMENT |
| 2353 | · what the two big lines open into |
| 2453 | · INCOME · THE SHIPPERS BY DIVISION (FR4, 2026-10-20) |
| 2806 | INCOME (0.7.30; 0.7.74): A WATERFALL, IN SHORT, AND THE STATEMENT |
| 2932 | THE BALANCE SHEET'S RATIOS (0.7.30; UX21) |
| 3306 | CASH AND CREDIT (0.7.30; UX21): THE BRIDGE ITS PICTURE DRAWS, AND WHAT |
| 3670 | STATEMENT VIEWS (0.7.74): A SUMMARY AND A STATEMENT |
| 3796 | · Income |
| 3835 | · Balance sheet |
| 3889 | · Cash & debt |
| 4122 | · Investors |
| 4763 | THE INVESTORS (0.7.30): WHY ISN'T IT BUILDING, AND WHAT WOULD LET IT? |
| 4796 | · · what it decided |
| 4802 | · · its buildings |
| 4812 | · · for its shareholders, and its share (UX21; its owners' card's reads, the Bank's Owners page's still) |
| 4818 | · · its equipment (R5) |
| 4826 | · · and what stops it |
| 4858 | · · the rules |
| 4871 | · · what you control |
| 5151 | ITS EQUIPMENT (R5, slice B2; research-design 2.2 and 5.5, mockup 4) |
| 5352 | OPERATIONS (0.7.30): INPUTS → THE PLANT → OUTPUTS |
| 5438 | · THE MONTH · WHAT HOLDS THE PLANT, AND ITS BUILDINGS (UX21) |
| 5583 | · OPERATIONS · HOW ITS TONNES MOVE (FR4, 2026-10-20) |
| 5917 | · ...and Iron & Steel's Pelletising Plant, before and after a siding |
| 5955 | · OPERATIONS · THE REFINERY (0.7.95) |
| 6417 | · OPERATIONS · THE MATERIALS INDUSTRIES (0.7.143) |
| 6652 | · THE MONTH · THE HOMES (REU1) |
| 6871 | · THE MONTH · EVERY OTHER SECTOR'S PICTURE (UX25) |
| 7191 | · OPERATIONS· THE OIL INDUSTRY (0.7.96) |
| 7774 | · OPERATIONS · FREIGHT (FR4, 2026-10-19) |
| 7912 | · ALL |
| 8178 | · HAULAGE |
| 8323 | · RAIL |
| 8380 | · PORTS |
| 8453 | · THE SHELF (0.7.45) |
| 8614 | · WHAT IT CHARGES (0.7.45) |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 127 | `SectorScreen.SECTOR_HOME` | `"The month"` | The page a business opens on, and falls back to for a page it does not know: its month (UX21). |
| 131 | `SectorScreen.SECTOR_PAGES` | `{ "The month", "The books", "Investors" }` | The three pages, in the strip's order: The month, The books (its Picture and its Statement) and Investors. |
| 140 | `SectorScreen.BOOKS` | `SECTOR_PAGES [ 1 ], INVESTORS = SECTOR_PAGES [ 2 ]` | The books' page and the investors', by the names the strip and the doors use. |
| 143 | `SectorScreen.PAGE_ICONS` | `{ Icons.INDUSTRY, Icons.FINANCES, Icons.SECTOR }` | Each page's icon on its chip: the plant, the ledger, the investors. |
| 146 | `SectorScreen.OLD_MONTH` | `"Operations"` | Today's page name for The month, which stays a door and is never drawn (UX21). |
| 149 | `SectorScreen.STATEMENTS` | `{ "Income", "Balance sheet", "Cash & debt" }` | The books' three statements, in the order The books draws them; the old page names "Income", "Balance sheet" and "Cash & debt" are doors to their part. |
| 184 | `SectorScreen.FRAME_CHROME` | `250` | How much of the stage a business's fixed frame takes above its page's scroller - the head with who it is, the four figures, the pages, and their gaps (the investors' line is Investors' alone since UX21) - until the fr... |
| 187 | `SectorScreen.LIST_CHROME` | `232` | ...and the list's: its head, its three tabs and its four figures (0.7.30; UX21). |
| 190 | `SectorScreen.CHAIN_CHROME` | `232` | ...and the chain's: its head, its three tabs and its four figures (UX21). |
| 193 | `SectorScreen.STAGE_REST` | `36` | What the menu spends around the frame and the page: its padding over and under them and the gap between, and the four pixels of slack its height is held to (UserInterface's rootMenu) - so the page is what is left unde... |
| 196 | `SectorScreen.COUNT_MILLIS` | `400` | How long a figure takes to count from last month's to this month's (0.7.30). |
| 199 | `SectorScreen.SWEEP_MILLIS` | `700` | ...and the plant's ring to sweep up from nothing (0.7.30). |
| 347 | `SectorScreen.BOUND_TO_FRAME` | `"sector.frame", BOUND_TO_SCROLLER = "sector.scroller"` | The key in a kept scroller's properties for the frame its height is bound to, and in a kept page's for the scroller its width is bound to (frameOver()). |
| 357 | `SectorScreen.LIST_INFO` | `"What the city's businesses kept this month, after tax - a row each for the b...` | What the list's (i) holds. |
| 365 | `SectorScreen.NOTHING_YET_LIST` | `"The sector books are written when a month closes.This city has not " + "clos...` | The empty books' sentence (the old list's alert). |
| 369 | `SectorScreen.NOTHING_YET_SECTOR` | `"This city has not closed a month since it was loaded, so there is no " + "st...` | ...and a business's (the old page's alert). |
| 373 | `SectorScreen.TOP_PAGES` | `{ "The economy", "The list", "The chain" }` | Sectors' three tabs, the chips at the head of every form: The economy (UX20's page, Government's Output moved here), the list, the chain. |
| 376 | `SectorScreen.TOP_ICONS` | `{ Icons.REPORTS, Icons.SECTOR, Icons.LINKED }` | Each tab's icon on its chip: the report's line, the sectors' mark, a link. |
| 379 | `SectorScreen.ORDER_WORDS` | `{ "By family", "By what it kept", "By what it runs at" }` | The words on the list's three sorts' chips, in SectorsView.Order's order, and what the list says under them of the one on. |
| 380 | `SectorScreen.ORDER_SAYS` | `{ "Build's families, the sectors in its market order", "the biggest first; th...` |  |
| 385 | `SectorScreen.ROW_BAR_WIDE` | `120, ROW_BAR_HIGH = 4` | The width and height of the bar under a row's name (px). |
| 388 | `SectorScreen.GATE_ICONS` | `{ Icons.STAFF, Icons.UTILITIES, Icons.DROP, Icons.ROADS, Icons.HEALTH, Icons....` | The icon of each gate in SectorFlow.THROTTLES' order, on the line that says it. |
| 460 | `SectorScreen.BOUGHT_INFO` | `"Everything the city's businesses bought this month, goods and services alike...` | BOUGHT ABROAD's (i). |
| 464 | `SectorScreen.SOLD_INFO` | `"Everything the city's businesses sold this month, goods and work alike, and ...` | SOLD ABROAD's (i). |
| 468 | `SectorScreen.CHAIN_INFO` | `"Every sector in its place in the chain, from the ground to the shops: to the...` | What the chain's head says of itself, behind its (i). |
| 475 | `SectorScreen.CHAIN_VIEWS` | `{ "Picture", "By stage" }` | The combined Picture opens first (UX26); UX21's By stage stays beside it. |
| 482 | `SectorScreen.CHAIN_BAR_WIDE` | `84, CHAIN_BAR_HIGH = 6, CHAIN_MID_WIDE = 168` | The width and height of the bar of a chain row (px), the width of the middle where the sector stands, and the two tones of a bar. |
| 483 | `SectorScreen.CITY_TONE` | `Palette.PEOPLE, ABROAD_TONE = Palette.TEXT_LABEL` |  |
| 486 | `SectorScreen.STAGE_ICONS` | `{ Icons.FARMS, Icons.INDUSTRY, Icons.GEAR, Icons.SHOPS }` | The Icons mark of each stage of the chain, in ChainView.Stage's order. |
| 1100 | `SectorScreen.RUNNING_INFO` | `"How much of what its plants could make each business made this month: its " ...` | RUNNING AT's (i). |
| 1407 | `SectorScreen.STATEMENT_CHIPS` | `{ "Profit or loss", "Financial position", "Cash flows", "Changes in equity", ...` | The Statement view's chips, in the page's order, and the part of the page each lands the scroll on: the old page names for the first three (what a door lands at), then the equity statement and the notes. |
| 1410 | `SectorScreen.CHANGES` | `"Changes in equity", NOTES = "Notes"` | The two parts of the Statement view that are no old page's: the equity statement and the notes. |
| 1413 | `SectorScreen.CHIP_TARGETS` | `{ STATEMENTS [ 0 ], STATEMENTS [ 1 ], STATEMENTS [ 2 ], CHANGES, NOTES }` | What each chip lands on, by STATEMENT_CHIPS' order. |
| 1416 | `SectorScreen.MONEY_INFO` | `"The month's money, left to right: what it sold, by good, abroad and in the t...` | The money card's (i). |
| 1421 | `SectorScreen.OWNS_INFO` | `"One scale for both bars: what it owns above, its lenders' claim and its owne...` | The sheet card's (i). |
| 1425 | `SectorScreen.BRIDGE_INFO` | `"The cash it started the month with and ended it with, at the ends; between t...` | The cash card's (i). |
| 1967 | `SectorScreen.MARGIN_NOTE` | `"of what it takes"` | MARGIN's note. |
| 2470 | `SectorScreen.SHIPPER_COLUMN` | `80` | The width of one figure column of the shippers table. |
| 2473 | `SectorScreen.SHIPPER_HEADS` | `{ ham.citybuildersim.sectors.Haulage.BILLED_AS, FreightView.RAIL_BILLED_AS, h...` | The shippers table's column heads: the lines the bills are raised under, then the sum. |
| 2823 | `SectorScreen.OPERATING_INFO` | `"What the business made from trading, after its sales tax and the ground it "...` | The operating line's (i): what it is, and the model's own operating income, which is before the ground and the sales tax (D4, D5). |
| 2827 | `SectorScreen.REFUND_INFO` | `"The sales tax line is a REFUND this month: the credit on what this sector " ...` | The sales tax refund's (i). |
| 2842 | `SectorScreen.RATIO` | `"cbs.ratio"` | A ratio row's mark, for ratioColumn(): its name and its (i) when there is none of it this month, else "". |
| 3547 | `SectorScreen.WATCHED` | `"Past this the bank watches the sector's loans.", OWES_ALL = "Leverage 1: it ...` | What the gauge's two marks are. |
| 3697 | `SectorScreen.INCOME` | `"income", SHEET = "sheet", EQUITY = "equity", CASH = "cash"` | Each statement's key in a business's open set: an open note on one is "income:note:5" in linesOpen(). |
| 3700 | `SectorScreen.OUTSIDE_INFO` | `"Money that reached its books outside its trading: the city's subsidy and the...` | Note 6, and the equity statement's outside line: what the outside lines are (F1). |
| 3709 | `SectorScreen.DERIVED_INFO` | `"Derived when the city was loaded: its save was made before share capital was...` | Share capital's line and note, when a save from before 0.7.75 was loaded (R3). |
| 3715 | `SectorScreen.CAPITAL_INFO` | `"What its owners put in: the book its founders' shares were issued against, a...` | Share capital's line and note (R3). |
| 3720 | `SectorScreen.STOCK_WORDS` | `"Stock is held at what it would fetch today, so a price collapse shrinks this...` | Note 7: the stock. |
| 3724 | `SectorScreen.LAND_WORDS` | `"Its land at today's prices, by the ground it stands on: a share of the city'...` | Note 11 (ET3, spec-earth2-terrain 5.3): its land by the ground it stands on. |
| 3742 | `SectorScreen.ABROAD_WORDS` | `"What it has sent abroad for the world's rate, in the city's money at the rat...` | Note 9: what it holds abroad. |
| 3747 | `SectorScreen.DUE_WORDS` | `"What its loans, bonds and mortgages ask at the twelve settles ahead: a loan ...` | What falls due within a year (R2), behind its line's and its card's (i). |
| 3752 | `SectorScreen.NOT_SPLIT_WORDS` | `"When it falls due is counted at the next month's books: a load keeps the deb...` | The month after a load, R2's line. |
| 3838 | `SectorScreen.EQUITY_HEADS` | `{ "share capital", "kept, revalued", "total" }` | The equity statement's columns (R3). |
| 3841 | `SectorScreen.REVALUED_INFO` | `"Whatever else moved its equity, worked out as what is left: a building bough...` | The equity statement's remainder's (i). |
| 3892 | `SectorScreen.SCHEDULE_RATE` | `70, SCHEDULE_RUNS = 80` | The debt schedule's columns (R7): the kind (DEBT_KIND), five figures (DEBT_FIGURE), the rate and when the last of it falls due. |
| 3895 | `SectorScreen.SCHEDULE_INFO` | `"What it owed of each kind at last month's sheet, what it borrowed, repaid an...` | The schedule's (i). |
| 4036 | `SectorScreen.DEBT_KIND` | `130, DEBT_FIGURE = 100` | The debt card's columns: the kind, then owed, within a year, in one to five, after five, and the month's interest. |
| 4039 | `SectorScreen.PANEL_KIND` | `116, PANEL_FIGURE = 66` | ...and in the panel (UX10): the kind and five figures in its card's inside. |
| 4151 | `SectorScreen.EVERY_GATE_INFO` | `"Each building it can put up at every gate investors ask - ore, a licence, " ...` | EVERY BUILDING AT EVERY GATE's (i): since 0.7.122 the last gate the interest on its whole cost, consider()'s brake (batch C1). |
| 4162 | `SectorScreen.GATE_NAME` | `200, GATE_MARK = 44, GATE_FIGURE = 96, GATE_PAYBACK = 84, GATE_PAYS = 210` | The grid's columns: the building, a gate's mark, a figure, the payback, how it would pay. |
| 4165 | `SectorScreen.GATE_HEADS` | `SectorsView.GATE_HEADS` | The gates' heads, in BuildCard.GateKind's order: the sixth, since 0.7.122, the interest on its whole cost, and the seventh (I13-L) the mortgage lender's test - a column only where a building of the sector is a landlor... |
| 4400 | `SectorScreen.SHARE_ROWS` | `{ new ShareRow("Shares", "n", SectorBooks.ShareFigures : : shares), new Share...` |  |
| 4452 | `SectorScreen.SHARE_LABEL` | `220, SHARE_FIGURE = 120` | The report's columns. |
| 4659 | `SectorScreen.ShareLadder.LANE` | `15, ZONE = 18, BAND = 10, GAP = 8, HEIGHT = 3 * LANE + ZONE` |  |
| 4661 | `SectorScreen.ShareLadder.LANES` | `{ { 0, 1, 2 }, { 0, 1, 2 }, { 1, 2, 0 }, { 1, 2, 0 }, { 1, 2, 0 } }` | The lanes a mark's label may stand in, best first: 0 over the line, 1 and 2 under it. |
| 4781 | `SectorScreen.CONTROL_INFO` | `"None of this is yours to set.These are private companies deciding for " + "t...` | WHAT YOU CONTROL's (i): the old page's last paragraph. |
| 4786 | `SectorScreen.WAITING_INFO` | `"This business wants to build and there is nowhere to put it.It is the one " ...` | The waiting-on-ground alert's (i). |
| 5171 | `SectorScreen.EQUIPMENT_INFO` | `"A piece is fitted only when it pays over its own life: what it saves a month...` | ITS EQUIPMENT's (i): research-design 2.2's rule, in two sentences. |
| 5376 | `SectorScreen.FLOW_INFO` | `"Each row's money is the month the books closed on - the Income page's - and ...` | The flow's money and units: which month each is (SectorFlow's two months). |
| 5447 | `SectorScreen.HOLDS_INFO` | `"The six things a plant is run at: its posts filled, the power, the water, th...` | The (i) of WHAT HOLDS THE PLANT. |
| 5452 | `SectorScreen.BINDS` | `{ { "Staffing binds", "its posts are %s filled" }, { "Power binds", "the grid...` | What the gate that binds says, by THROTTLES' index: "Roads bind: ..." - its first word and its verb, and what its ratio is the share of. |
| 5624 | `SectorScreen.TONNES_INFO` | `"How this business's freight went in the month billed, good by good.Tonnes it...` | What the strip's (i) says. |
| 5634 | `SectorScreen.PELLET_INFO` | `"The Pelletising Plant's city legs at nameplate - every tonne of the bulk goo...` | The siding line's (i) is its own sentence; the plant card's. |
| 5641 | `SectorScreen.MOVE_NAME` | `150` | The width of a line's name column. |
| 5731 | `SectorScreen.VANS_WORDS` | `"city leg: in the business's own vans, not a month's flow, so not counted"` | What a good with no city leg in the model says, in the panel. |
| 5973 | `SectorScreen.REFINERY_HEAD` | `"THE REFINERY THIS MONTH"` | The card's heading, its line, and what its (i) says. |
| 5975 | `SectorScreen.REFINERY_SUB` | `"where the crude went · ribbons to scale"` | ...the line beside the heading... |
| 5977 | `SectorScreen.REFINERY_INFO` | `"The month's crude comes in on the left, from the wells, the reserve or the w...` | ...and the (i)'s words: the picture read from left to right. |
| 6319 | `SectorScreen.HATCHES` | `new java.util.HashMap<>()` | The hatchings made so far, by colour and opacity (hatch()'s cache). |
| 6435 | `SectorScreen.INDUSTRY_INFO` | `"On the left is what the month worked: a mine's fields, each a vessel filled ...` | What the materials card's (i) says: the picture read from left to right. |
| 6667 | `SectorScreen.HOMES_INFO` | `"Each form of home standing in the city, or on site, is one row: its building...` |  |
| 6887 | `SectorScreen.SECTOR_INFO` | `"On the left is what the month bought, by who sold it: another sector here, t...` | What the sector card's (i) says: the picture read from left to right. |
| 6900 | `SectorScreen.SECTOR_STRIP_WORDS` | `"a works' bar its run, then what holds it · a feed's or a sale's bar the city...` | The words beside the strip's heading under a sector's picture. |
| 7209 | `SectorScreen.OIL_WELLS_INFO` | `"The city's wells by kind.A land well lifts the ground pool - the oil under t...` | What the oil industry's (i)s say. |
| 7215 | `SectorScreen.OIL_UNITS_INFO` | `"Every kind of refinery unit.Its spread is what it makes of a litre of its fe...` | ...THE REFINERY's, its units' table... |
| 7220 | `SectorScreen.OIL_PRODUCTS_INFO` | `"Every product of the refinery, and crude: its price here and the world's, th...` | ...PRODUCTS', crude's and the nine products' table... |
| 7224 | `SectorScreen.OIL_RESERVE_INFO` | `"The city's own crude, in its Strategic Reserves' tanks.Fill orders crude for...` | ...and THE STRATEGIC RESERVE's, which the Fill and Release cards' (i)s say too. |
| 7230 | `SectorScreen.RESERVE_CAVEAT` | `"bought at the next clearing at what crude then costs; what the room cannot t...` | The Fill card's caveat under its effects... |
| 7232 | `SectorScreen.RESERVE_CAVEAT_INFO` | `"A fill is an order for the next clearing: the wells' crude pro rata with the...` | ...and what its (i) says: an order for the next clearing, paid at the next strike. |
| 7236 | `SectorScreen.RELEASE_CAVEAT` | `"offered to the refiners; what they do not take stays in the tanks"` | The Release card's caveat; its (i) is OIL_RESERVE_INFO. |
| 7239 | `SectorScreen.RESERVE_LADDER` | `380` | The lever's ladder width on its dial card. |
| 7662 | `SectorScreen.PANEL_PRODUCTS` | `{ 0, 66, 64, 64, 64, 64 }` | The products' columns in the panel: the product takes the rest. |
| 7665 | `SectorScreen.PANEL_PRODUCT_HEADS` | `{ "Product", "price", "made", "used", "imports", "exports" }` | ...and their heads. |
| 7808 | `SectorScreen.FREIGHT_STRIP_INFO` | `"Freight is three businesses in one set of books: Haulage's trucks, the " + "...` | What the division strip's (i) says. |
| 7814 | `SectorScreen.FREIGHT_LEGS_INFO` | `"Every tonne that crossed the city's boundary went the long haul by the " + "...` | The legs card's (i). |
| 7822 | `SectorScreen.FREIGHT_SHIPPERS_INFO` | `"The shippers billed by this division this month, largest bill first: each se...` | The shippers card's (i). |
| 8029 | `SectorScreen.LEG_NAME` | `120` | The width of a leg's name column. |
| 8068 | `SectorScreen.LegBar.BAND` | `26` | The bar's height, in pixels: 26. |
| 8217 | `SectorScreen.FREIGHT_TRUCKS_INFO` | `"The trucks Haulage owns against the trucks the plant standing asks for to " ...` | Haulage's fleet card's (i). |
| 8222 | `SectorScreen.FREIGHT_HAULAGE_QUOTE_INFO` | `"What a tonne's city leg costs the shipper.The rule: Haulage's running " + "c...` | Haulage's price card's (i). |
| 8369 | `SectorScreen.FREIGHT_RAIL_INFO` | `"The wagon sets the railway owns against the sets its track standing needs." ...` | The railway's fleet card's (i). |
| 8376 | `SectorScreen.FREIGHT_RAIL_QUOTE_INFO` | `"What the railway charges a tonne, as a share of what a lorry charges the " +...` | The railway's price card's (i). |
| 8406 | `SectorScreen.FREIGHT_PORTS_INFO` | `"The terminals standing by kind, the tonnes each kind handled this month " + ...` | The berths card's (i). |
| 8550 | `SectorScreen.SHELF_INFO` | `"A basket is one person's groceries for a month.The shelf moves a sixth of th...` | THE SHELF's (i). |
| 8688 | `SectorScreen.FLOW_TALL` | `200` | The least a Sankey stands on the books' Picture, px; taller where its rows' labels need it. |
| 8724 | `SectorScreen.FOLD_PAST` | `6` | The goods a column folds into one row past this many (the shops' and the kitchens' thirteen foods). |

## Fields (state)

| line | field | says |
|---:|---|---|
| 51 | `final UserInterface ui` | The window this screen draws into: its game, its root, its clearMenu(). |
| 56 | `final Kept.Pool pool` | The nodes this screen made at its last draw, handed back to it at the next (KP4; study UP4, docs/studies/spec-screens-in-place.md). |
| 122 | `private final SectorPanel panel` | The tab as the panel draws it (UX10). |
| 125 | `Sector openSector` | Which sector's books are open, or null for the list. |
| 128 | `String sectorPage` |  |
| 134 | `boolean economy` | Whether the row is on The economy (no business open; UX20); false is the list or the chain, as `topPage` says, which the tab lands on as before. |
| 137 | `private final EconomyPage economyPage` | The page The economy is drawn by (UX20). |
| 152 | `String booksAt` | Which statement of The books a door landed at, or null when none did: kept while the game runs, never saved (leaveCity() puts it back). |
| 175 | `final java.util.Set<String> detailsOpen` | Which "details" folds are open - kept while the game runs, not saved (0.7.30). |
| 178 | `private final java.util.Map<String, java.util.Set<String>> linesOpen` | Which statement lines are open, by sector and then by label (0.7.30: a waterfall's bar opens its line). |
| 181 | `private final java.util.Map<String, Integer> drawnAt` | The month each view was last drawn at: its figures count up and its ring sweeps once a month, not on every redraw. |
| 350 | `javafx.scene.control.ScrollPane body` | The page's scroller. |
| 391 | `String topPage` | Which of the three tabs is open - kept while the game runs, never saved; the list lands first. |
| 394 | `SectorsView.Order listOrder` | The order the list is sorted in - kept while the game runs, never saved; by family first. |
| 476 | `final ChainPane.State chainState` |  |
| 479 | `String chainView` | Which of CHAIN_VIEWS is open - kept while the game runs, never saved (leaveCity() puts it back on the first). |
| 952 | `private Region underRow` | The row under the pointer that lights the map, what it lights, and the lines the legend says under a set in a tone; none. |
| 953 | `private java.util.function.Supplier<MapBuildings.Lit> underLit` |  |
| 954 | `private List<String> underWords` |  |
| 1430 | `private String booksScroll` | Where The books' scroll lands on its next draw (a door, a link or a band of the Sankey asked for it): a part of the page by its old name or CHANGES or NOTES, or null. |
| 1433 | `final java.util.Map<String, Node> booksNodes` | The parts of The books on show, by what a door lands at: refilled at each draw, so the scroll finds the node now drawn. |
| 1436 | `String booksLanded` | What the scroll last landed on (the bench reads it), or null. |
| 1439 | `final SankeyPane.Camera booksCamera` | Where the books' Sankey is looked at from: the view's, never the model's - kept while the game runs, the clock's redraw never moves it. |
| 3686 | `boolean statementView` | Whether the pages draw the formal statement rather than the summary (D1): kept while the game runs, never saved; the Bank tab's two statements read it too. |
| 3694 | `boolean showChange` | The Statement view's change and common-size columns, each on or off from its toolbar, on every statement at once. |
| 4662 | `private List<Mark> marks` |  |
| 4663 | `private double lo, hi` |  |
| 4664 | `private final Region track` |  |
| 4665 | `private final List<Region> ticks` |  |
| 4666 | `private final List<Label> labels` |  |
| 5113 | `private String fitRefusedKey, fitRefused` | The player's Fit last refused (R1b): the building and piece it was asked of ("template id:piece id"), the words, and the month, shown under its pill in that month only. |
| 5114 | `private int fitRefusedMonth` |  |
| 6023 | `private Sectors sectors` |  |
| 6024 | `private RefineryView.View view` |  |
| 6025 | `RefineryView.Picture painted` |  |
| 6026 | `private double drawnAt` |  |
| 6028 | `private boolean moved` | Whether the view moved since the last paint. |
| 6029 | `private final Kept.Pool shapes` |  |
| 6494 | `private Game game` |  |
| 6495 | `private IndustryView.View view` |  |
| 6496 | `IndustryPicture.Picture painted` |  |
| 6497 | `private double drawnAt` |  |
| 6499 | `private boolean moved` | Whether the view moved since the last paint. |
| 6500 | `private final Kept.Pool shapes` |  |
| 6825 | `private Game game` |  |
| 6826 | `private HousingView.View view` |  |
| 6827 | `IndustryPicture.Picture painted` |  |
| 6828 | `private double drawnAt` |  |
| 6829 | `private boolean moved` |  |
| 6830 | `private final Kept.Pool shapes` |  |
| 6907 | `final SankeyPane.Camera pictureCamera` | Where a sector's picture is looked at from (UX24's camera, no camera of its own): the view's, never the model's - kept while the game runs, never saved, so the clock's redraw keeps the zoom and the place; another sect... |
| 7018 | `private Game game` |  |
| 7019 | `private SectorView.View view` |  |
| 7020 | `private SankeyPane.Camera camera` |  |
| 7021 | `private java.util.function.Consumer<String> open` |  |
| 7022 | `private Label scaleOut` |  |
| 7024 | `private IndustryPicture.Picture atFit` | The whole picture at fit: the view's height and the foot's lines come from it. |
| 7025 | `IndustryPicture.Picture painted` |  |
| 7026 | `private double drawnAt` |  |
| 7028 | `private double tall` | The view's height: the picture's own at fit, never under IndustryPicture.HEIGHT. |
| 7030 | `private boolean moved` | Whether the view moved since the last paint. |
| 7031 | `private double pressX, pressY, pressCameraX, pressCameraY` |  |
| 7032 | `private final Kept.Pool shapes` |  |
| 7033 | `private final javafx.scene.layout.Pane canvas` |  |
| 7034 | `private final javafx.scene.shape.Rectangle clip` |  |
| 7035 | `private final Label zoomOut` |  |
| 7037 | `private final HBox foot` |  |
| 7826 | `FreightView.Division freightDivision` | The division the Freight sector's Operations page is open on - kept while the game runs, not saved (FR4); InfrastructureScreen's doors may set it before opening the page. |
| 8069 | `private List<FreightView.Row> rows` |  |
| 8070 | `private double scale` |  |
| 8071 | `private java.util.function.Consumer<FreightView.Division> door` |  |
| 8072 | `private final Region track` |  |
| 8073 | `private final List<javafx.scene.shape.Rectangle> blocks` |  |
| 8074 | `private final List<Label> labels` |  |
| 8076 | `private String laidOut` | What the layout read at the last set(): see layoutKey(). |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 48 | 9010 | **type** `final class SectorScreen` | The sector economy: every business in the city as a card, and each one's five pages - what goes in and what comes out, the income statement with last month beside it, the balance sheet and its owners, cash and credit,... |
| 53 | 1 | `SectorScreen(UserInterface ui)` |  |
| 59 | 4 | `void forget()` | Every node is made new at the next draw: another city opened (UserInterface.anotherCity()). |
| 65 | 20 | `void leaveCity()` | Another city opened (UserInterface.leaveTheLastCity()): no Fit was refused in it, no month of it has been drawn, and the Operations Sankey at fit (UX24). |

### THE SECTOR ECONOMY. (lines 86-351)

| line | len | member | says |
|---:|---:|---|---|
| 158 | 15 | `void land(String name)` | The one place a page name becomes a page (UX21): a name of the three pages is itself; "Operations" is The month; "Income", "Balance sheet" and "Cash & debt" are The books, with `booksAt` naming the statement they land... |
| 202 | 7 | `void openSectorBooks(Sector sector, String page)` | Open one business's books from somewhere else in the game. |
| 211 | 8 | `void openSectorStatement(Sector sector)` | One business's income statement in the Statement view, in one draw (UX23: the map card's "Its statement"): its books at Income with the Statement view on. |
| 221 | 5 | `void open(String page)` | One of the open business's pages, at its top; one of today's five names lands where land() says. |
| 228 | 6 | `void backToList()` | Back to the list, at its top. |
| 236 | 6 | `void openEconomy()` | The row's first chip: what the city makes and who buys it, at its top (UX20: it was Government's Output page). |
| 244 | 11 | `void openTop(String chip)` | A chip of the row pressed: The economy (UX20), or the list or the chain at its top (UX21). |
| 257 | 3 | `String topOpen()` | Which of the three tabs is on show: The economy where it is open, else the list or the chain (`topPage`). |
| 265 | 12 | `HBox topStrip()` | The row of three tabs, the open one picked with its icon in the accent: at the head of The economy, the list and the chain, wide and in the panel. |
| 279 | 5 | `void showSectorMenu()` | The tab lands here: what every business in the city earned. |
| 290 | 18 | `void drawPage()` | The page itself, put in the window through setPage(): what keepMenu runs as a kept draw from the pool, and what KeptBench runs kept and built new for KeptCheck - the list, or the business and page `openSector` and `se... |
| 310 | 4 | `private boolean freshMonth(String view)` | Whether this draw of a view is the first since its month changed - the count-ups and the sweep run then and on no other redraw (and, with UserInterface.countsUp(), only at a clock speed a figure can count at). |
| 316 | 29 | `void frameOver(VBox frame, VBox page, double chrome)` | The fixed frame over a scrolling page, at the page's width: the shape every redrawn tab has (Infrastructure's, 0.7.29). |

### THE LIST (0.7.30) (lines 352-942)

| line | len | member | says |
|---:|---:|---|---|
| 397 | 1 | **type** `private record Door(String words, Runnable go)` | A way out of a line the list says once: the words on its button and where it goes. |
| 400 | 3 | `boolean chainOpen()` | Whether the chain is the tab on show (The economy is `economy`'s, and the list is the rest). |
| 404 | 14 | `void listScreen()` |  |
| 420 | 12 | `void chainScreen()` | The chain tab, wide: its head, its tabs and its four figures over its page. |
| 434 | 8 | `HBox chainVitals(SectorBooks books, List<Sector> order, boolean animate)` | The chain's three sale-record figures, in both views. |
| 444 | 4 | `static String abroadWords(ChainView.Side side)` | BOUGHT ABROAD's and SOLD ABROAD's figure: the share that goes abroad as a whole percent, a dash before anything is bought or sold. |
| 450 | 3 | `static String boughtNote(ChainView.Chain chain)` | What is under BOUGHT ABROAD: the sum abroad of the sum bought. |
| 455 | 3 | `static String soldNote(ChainView.Chain chain)` | ...and under SOLD ABROAD. |
| 494 | 29 | `VBox chainBody()` | The chain's page in either form (the panel's column or the wide page's width): the gate that holds most of the plants and the word the investors share, said once on top as the list says them; the views' chips where th... |
| 525 | 16 | `private HBox chainViews()` | The chain's views as chips, the open one picked. |
| 543 | 4 | `private static void raise(VBox box)` | The page's frame: a raised card under its own padding. |
| 553 | 19 | `private VBox byStage(ChainView.Chain chain, List<SectorsView.Row> rows)` | By stage: each stage of the chain, from the ground to the shops, a line for it (its icons for the sectors with nothing standing, how many and why) and a row for each sector with something standing - what it bought to ... |
| 574 | 5 | `private static Label sideHead(String words)` | What a side of the chain's rows is headed in: a caption that stays the width of its words, so it stands beside the middle. |
| 581 | 7 | `private VBox stageOf(ChainView.Chain chain, ChainView.Stage st, Map<Sector, SectorsView.Row> rowOf, double scale)` | One stage: its line, then a row for each of its sectors with something standing. |
| 590 | 30 | `private HBox stageLine(ChainView.Chain chain, ChainView.Stage st)` | A stage's line: its icon and name, and to the right an icon for each of its sectors with nothing standing, how many and the first two reasons. |
| 622 | 18 | `private HBox chainCells(Node bought, Node mid, Node sold)` | A row of the chain's three cells: what was bought, the sector in the middle, what was sold - the two outer cells share what the middle leaves. |
| 642 | 19 | `private HBox sideOf(ChainView.Side side, double scale, String key, boolean bought)` | What one side of a link was: its sum and, where it was anything, its bar split city and abroad on the page's scale. |
| 666 | 23 | `private HBox chainRow(ChainView.Link l, SectorsView.Row r, double scale)` | One sector with something standing: what it bought (its sum, then its bar), its icon, name and what it kept and ran at, what it sold (its bar, then its sum). |
| 691 | 3 | `private Runnable opener(Sector x)` | Where a press on a sector goes: its books, or Infrastructure's Freight page for Freight. |
| 700 | 11 | `private VBox breaksOf(ChainView.Chain chain)` | Where the chain breaks: each good the town buys abroad that a sector here makes, the most paid abroad first - the maker's icon, the good with what is paid abroad and its share, the gate the maker's best building meets... |
| 712 | 27 | `private HBox breakRow(ChainView.Break b)` |  |
| 745 | 16 | `VBox listBody()` | The list's page in either form (the panel's column or the wide page's width): the gate that holds most of the plants and the word the investors share, each said once on top; the sort; a row each for the sectors with s... |
| 763 | 3 | `private HBox nothingYet()` | The empty books' line, the list's and the chain's: nothing recorded yet. |
| 768 | 6 | `private List<Node> alarms(SectorsView.Gate gate, SectorsView.Cause cause)` | The two lines the list and the chain say on top, each only where there is one: the gate that holds most of the plants, and the word the investors share. |
| 776 | 11 | `private HBox gateAlarm(SectorsView.Gate gate)` | The gate that holds most of the plants, said once: "roads 43% · under 6 sectors", and the way to relieve it. |
| 789 | 16 | `private HBox causeAlarm(SectorsView.Cause cause)` | The word most of the investors share, said once: "the bank is short of capital · 4 sectors", with the sectors as icons that open their books. |
| 807 | 11 | `private Door gateDoor(int throttle)` | The screen that relieves a gate (SectorFlow.THROTTLES' order): People for the staff, the Build category the strip's door names for power, water and health, Infrastructure for the roads and the freight. |
| 820 | 9 | `private Door causeDoor(BuildCard.WordKind kind)` | The screen that answers a shared word: the bank for credit and money, the land office for land, People for staff; none for the rest. |
| 831 | 8 | `private Node sectorIcon(Sector x, double box, double size, String tone, String id)` | A sector's icon in a square that opens its books, its name on hover. |
| 841 | 12 | `private VBox sortLine()` | The three sorts as chips, and under them what the one on says. |
| 855 | 17 | `private VBox rowsOf(List<SectorsView.Row> shown, SectorsView.Gate said)` | The rows, under Build's families as small heads when sorted by family. |
| 873 | 6 | `private Label familyHead(String family)` |  |
| 885 | 57 | `private VBox listRow(SectorsView.Row r, SectorsView.Gate said)` | One sector with something standing or on site: its icon, its name and what it runs at (or the homes let) - its gate only where it is not the one said on top - its workers, what it kept and its move on last month; the ... |

### UXM1: the row under the pointer lights its buildings on the map (lines 943-1130)

| line | len | member | says |
|---:|---:|---|---|
| 960 | 6 | `MapBuildings.Lit underPointer()` | What the row under the pointer lights on the map (MapCards.pageSet()), or null: none is, the row has left the window or the pointer, or the page is wide. |
| 968 | 3 | `boolean chainOnShow()` | Whether The chain is the page on show (MapLenses' call-outs stand at the town's edge beside it): Sectors' tab, no sector open, The chain at its top. |
| 973 | 1 | `List<String> underWords()` | The legend's lines under a set the row under the pointer lights in a tone (MapCards.toneLines()): "losing $12.2k a month". |
| 976 | 8 | `private void lightUnder(Region row, java.util.function.Supplier<MapBuildings.Lit> lights, List<String> words)` | The row now under the pointer and what it lights, or (lights null) the pointer gone from it: the map beside the panel lit again. |
| 986 | 7 | `private void opensLighting(Region row, Runnable go, String rest, java.util.function.Supplier<MapBuildings.Lit> lights, List<Str...` | A row that opens something, lit under the pointer as opens() lights it, and lighting what it is about on the map while the pointer is on it. |
| 995 | 7 | `private void opens(Region row, Runnable go, String rest)` | A row that opens something, lit under the pointer (chosen from isHover() where it is set: KP2). |
| 1003 | 7 | `private static Label rowWords(String text, String tone, String id)` |  |
| 1012 | 9 | `static String runsWords(SectorsView.Row r)` | What a row's plant runs at in words: the grocers' "handed over 93% of what was asked", a landlord's homes let, a plant's rate, or what is on site with nothing standing. |
| 1023 | 4 | `static double runsFill(SectorsView.Row r)` | The share of the bar under a row's name when it is not the share of all that was kept: what it runs at, the homes let, the groceries handed over. |
| 1029 | 8 | `private VBox foldsOf(List<SectorsView.Fold> folds)` | The sectors with nothing standing and nothing on site, a line a reason: the reason, how many, and the sectors as icons that open their books. |
| 1038 | 18 | `private HBox foldLine(SectorsView.Fold f)` |  |
| 1058 | 3 | `List<Sector> marketOrder()` | The sectors in Build's market order: by the group their own buildings are under (BuildCard.groupRank()), then as Sectors lists them. |
| 1069 | 14 | `HBox listVitals(SectorBooks books, List<Sector> order, boolean animate)` | The list's four figures: what they all kept, with its move on last month; how many lost, the two that lost most named; who works there, against the posts; and the range they run at, over every business with a plant an... |
| 1085 | 7 | `private VBox keptCell(SectorsView.Figures l, boolean animate)` | KEPT, counted up from last month's on a new month: the list's first figure and the chain's. |
| 1094 | 4 | `private VBox losingCell(SectorsView.Figures l, int of)` | LOSING: the two that lose most, and the rest behind the (i): the list's second figure and the chain's. |
| 1108 | 6 | `String groupWords(Sector sector)` | "Industry · food mills": the Build category and the group a sector's own buildings are under, once when they are one. |
| 1116 | 3 | `static Label caption(String text, String tone)` | A line of caption that wraps, in a colour. |
| 1121 | 9 | `static Label caption(String text, String tone, String more)` | ...with more style (KP2b: a table's note, with its room), given where the caption is made and not added to its style after. |

### THE INVESTORS' WORD, IN A KIND (0.7.30) (lines 1131-1295)

| line | len | member | says |
|---:|---:|---|---|
| 1143 | 15 | `static String kindIcon(BuildCard.WordKind k)` |  |
| 1160 | 8 | `static String kindColour(BuildCard.WordKind k)` | The kind's colour: its edge and its icon. |
| 1170 | 3 | `static String kindWord(BuildCard.WordKind k)` | ...and its word, before the sector's. |
| 1175 | 6 | `String sectorWords(BuildCard.SectorInvestors si)` | The words after the kind: what is on site of theirs, the build card's "nothing recorded" before a month has run, or the word with "Holding: " gone. |
| 1183 | 5 | `static String shortWord(String words)` | A word's short form for a card: a "Built", "Sold" or "Scrapped" word up to its " - " (the frame's line and the tooltip have the rest). |
| 1190 | 10 | `static String builtTag(String word)` | "+2 Industrial Bakery": what a "Built" word built, for the month's flash; null for any other word. |
| 1202 | 4 | `static String textColour(BuildCard.WordKind k)` | A kind's word in a colour that reads as text: the grey kinds' edge is too faint for words. |
| 1215 | 3 | `VBox investorsLine(BuildCard.SectorInvestors si, boolean animate, double iconBox)` | The investors' line (0.7.30): under every page's strip, 36 high on the raised ground with a 3 px edge in the kind's colour - its icon in a tinted square, the kind in a word and the sector's word whole ("Investors ›" a... |
| 1220 | 3 | `VBox investorsLine(BuildCard.SectorInvestors si, boolean animate, double iconBox, String room)` | ...with the room round it (the decision card's is more: KP2b, given where the line is made, not replaced in its style after). |
| 1225 | 35 | `VBox investorsLine(BuildCard.SectorInvestors si, boolean animate, double iconBox, String room, Node door)` | ...with a door at the right of its first row (the decision card's Construction ›), or none: null. |
| 1262 | 11 | `static HBox kindRow(BuildCard.WordKind k, String words, double box)` | One kind's row: its icon square, its word and the words after it, wrapping. |
| 1275 | 13 | `static void flash(Region r)` | A region's one flash in the building pink: a "Built" month landing (0.7.30). |
| 1290 | 5 | `static void noFlash(Region r)` | ...and where none is due: the region's effect is set to nothing and a fade still running on it from the last draw stopped (set on both sides, KP4). |

### ONE BUSINESS, THREE PAGES (lines 1296-1388)

| line | len | member | says |
|---:|---:|---|---|
| 1313 | 48 | `void drawSectorScreen()` |  |
| 1363 | 1 | `boolean saysItself(SectorBooks.SectorMonth now)` | Whether the page on show has its investors' word in itself, the decision card at its head: Investors' summary, of a business with a month recorded (its statement draws no card, and a page with nothing recorded draws o... |
| 1366 | 1 | `boolean showsInvestorsLine()` | Whether the investors' status line is drawn on this page at all (UX21): on Investors alone, by the page itself or by the frame over it. |
| 1369 | 19 | `private VBox pageOf(Sector sector, SectorBooks.SectorMonth now, SectorBooks.SectorMonth then, BuildCard.SectorInvestors si, boo...` | The open business's page, on the column it is drawn in. |

### THE BOOKS (UX21, S5b): TWO VIEWS, THE SWITCH AT ITS TOP (lines 1389-2005)

| line | len | member | says |
|---:|---:|---|---|
| 1442 | 5 | `void booksPage(VBox p, Sector sector, SectorBooks.SectorMonth now, SectorBooks.SectorMonth then, boolean animate)` | THE BOOKS: the Picture or the Statement, as `statementView` says, under a scope of its own. |
| 1448 | 4 | `private<N extends Node> N booksNode(String target, N n)` |  |
| 1454 | 9 | `private VBox picturePage(Sector sector, SectorBooks.SectorMonth now, SectorBooks.SectorMonth then, boolean animate)` | The Picture: the money as a Sankey, what it owns against whose it is, and where its cash went. |
| 1465 | 10 | `private static Label bookLink(String words, Runnable go)` | A card's head link: its words and a mark, opening what it names. |
| 1477 | 23 | `private VBox moneyCard(Sector sector, SectorBooks.SectorMonth now, SectorBooks.SectorMonth then)` | THE MONTH'S MONEY: SectorStatements.sankey on the one drawer at the page's width, and under it what the statement's profit leaves outside the picture. |
| 1502 | 65 | `private VBox ownsCard(Sector sector, SectorBooks.SectorMonth now, SectorBooks.SectorMonth then)` | WHAT IT OWNS, AND WHOSE IT IS: the sheet as two bars on one scale, and three figures - return on equity, debt to equity and what it could borrow at. |
| 1569 | 39 | `private VBox cashBridgeCard(Sector sector, SectorBooks.SectorMonth now, SectorBooks.SectorMonth then, boolean animate)` | CASH: WHERE IT WENT: the month's cash as a bridge in the cash flows' three sections, and free cash flow, what its owners took of it, and its cash in days. |
| 1610 | 16 | `void openBookDoor(String door)` | A door of the Sankey (SectorStatements.DOOR_INCOME or DOOR_CASH and a row's id): the Statement view at that statement, the row's line open where it folds. |
| 1628 | 6 | `void showBooksAt(String target)` | The Statement view on, its scroll to land on a part of it (a name of CHIP_TARGETS), at the page's top first. |
| 1636 | 13 | `private void landBooksScroll()` | After a draw: the scroll lands on the part a door or a link asked for, once the page is laid out; a part not on show leaves it at the top. |
| 1651 | 11 | `void scrollTo(Node target)` | Scroll the page to a node on it (InfrastructureScreen's). |
| 1664 | 6 | `private void chipPicked(String chip)` | A chip of the Statement view picked: the scroll goes to its statement, with no redraw. |
| 1672 | 31 | `private VBox statementPage(Sector sector, SectorBooks.SectorMonth now, SectorBooks.SectorMonth then)` | The Statement view: a chip to each statement, the four in their order, then the notes. |
| 1705 | 14 | `private VBox profitCard(Sector sector, SectorBooks.SectorMonth now, SectorBooks.SectorMonth then)` | The statement of profit or loss, with its notes opening in place. |
| 1721 | 13 | `private VBox positionCard(Sector sector, SectorBooks.SectorMonth now, SectorBooks.SectorMonth then)` | The statement of financial position: the classified sheet, its balance ticked from the model's own check. |
| 1736 | 15 | `private java.util.function.IntFunction<Node> sheetNotes(Sector sector, SectorStatements.Table t, Formats.Unit unit, SectorBooks...` | What each note of the sheet opens on, by its number (null for a number it has none). |
| 1753 | 1 | `private static String foldKey(Sector sector, String statement)` | The key of a statement's fold in `detailsOpen`: kept while the game runs, never saved. |
| 1756 | 13 | `private Label foldToggle(String key, boolean opened)` | A statement's fold: a line that says what it opens, "▸" while it is folded, "▾" while open. |
| 1771 | 9 | `private static SectorStatements.Table bottomLines(SectorStatements.Table t, String...also)` | A statement folded to its bottom lines: its subtotals and totals, a residual that shows (NOT ACCOUNTED FOR), and the lines named. |
| 1782 | 14 | `private VBox cashFlowsCard(Sector sector, SectorBooks.SectorMonth now, SectorBooks.SectorMonth then)` | The statement of cash flows: folded to its bottom lines, open in place. |
| 1798 | 14 | `private VBox equityCard(Sector sector, SectorBooks.SectorMonth now, SectorStatements.Table eq)` | The statement of changes in equity: folded to where it began and where it ended, open in place. |
| 1814 | 28 | `private VBox notesPart(Sector sector, SectorBooks.SectorMonth now, SectorBooks.SectorMonth then)` | THE NOTES: its ratios, its debt by kind and by when it falls due, and what it borrows on - what the old pages held under their statements. |
| 1844 | 4 | `String familyOf(Sector sector)` | The Build words the business's family is told in: its category ("Industry"), or null with no buildings of its own (BuildCard.categoryOf). |
| 1850 | 4 | `String groupOn(Sector sector)` | The name the swatch line gives the business's group "as on Build": its group ("Food"), else its category, else nothing. |
| 1856 | 37 | `private HBox titleOf(Sector sector, boolean crumb)` | The business's icon, name and family on one line, after "Sectors ›" and its separator when `crumb` (the wide frame's; the panel has its own way back). |
| 1898 | 22 | `private HBox whoLine(Sector sector, boolean narrow)` | Who it is, under the name (UX19 mockup 4): a swatch in Build's colour and the group its buildings are under, "Food, as on Build", and what the business is, the blurb today's (i) held. |
| 1922 | 13 | `VBox sectorHead(Sector sector)` | The head: "Sectors ›" - the way back - the business's icon, name and family, a door to its buildings on Build, and under them who it is (UX21). |
| 1937 | 4 | `VBox panelHead(Sector sector)` | The head beside the map (UX21): the same who it is, without the way back the panel's own title carries. |
| 1943 | 5 | `static String cashNote(SectorBooks.SectorMonth now)` | CASH's note: the days of its costs the cash lasts (SectorStatements.daysOfCash), or the overdraft; "in its own account" where it spends nothing to measure by. |
| 1950 | 1 | `static String owesFigure(SectorBooks.SectorMonth now)` | OWES' figure: what it owes in loans and bonds, or "nothing". |
| 1953 | 4 | `static String owesWords(boolean blocked, int blockedMonths, double rate)` | OWES' note: the ban, or what new borrowing would cost it a year (BusinessDebtManager.getRate), said as the Cash & debt page says the rate. |
| 1959 | 6 | `static String keptNote(SectorBooks.SectorMonth now, SectorBooks.SectorMonth then)` | KEPT's note: "after tax" until there is a last month, then what it moved on it. |
| 1973 | 26 | `HBox sectorVitals(Sector sector, SectorBooks.SectorMonth now, SectorBooks.SectorMonth then, boolean animate)` | The four figures (UX21): KEPT with its move, MARGIN, CASH in the days of its costs it lasts, OWES with what borrowing would cost it. |
| 2001 | 4 | `static String handedTone(Retail shops)` | ...its verdict: what went unhanded, on GOING SHORT's own lines (the UI spec's D10) - one hunger rule, not a second. |

### the screen's own pieces (lines 2006-2261)

| line | len | member | says |
|---:|---:|---|---|
| 2009 | 1 | `static String m(double thousands)` | Money in the model's thousands, as the statements write it: "$13.6M". |
| 2012 | 1 | `static String marginWords(double share)` | A margin to a tenth of a per cent, with no sign on one that rounds to nothing (B11). |
| 2015 | 3 | `static VBox kpi(String label, String value, String note, String tone, String info, String where, Runnable go)` | A limit cell with an (i) after its label when `info` is not null. |
| 2020 | 14 | `static VBox kpi(String label, String value, String note, String tone, String noteTone, String info, String where, Runnable go)` | ...with the note in a colour of its own (a move on last month, up or down), given where the cell is made (KP2b: it was set after). |
| 2036 | 1 | `static Label figureOf(VBox cell)` | A limit cell's figure, for its count-up. |
| 2040 | 17 | `static void countUp(Label label, double from, double to, java.util.function.DoubleFunction<String> words)` | A figure counted from last month's to this month's over COUNT_MILLIS, ending on this month's exactly (0.7.30). |
| 2063 | 4 | `static void stopCounting(javafx.scene.Node figure)` | A figure on a kept label that does not count at this draw has no count-up left running from the last (City History's stopCounting, KP1): the clock too fast to follow (UserInterface.countsUp()), or a redraw in the same... |
| 2072 | 16 | `static Region sweep(Region ring)` | A ring (Pieces.ring()) whose arc sweeps up from nothing over SWEEP_MILLIS - there is no last month's rate to sweep from (0.7.30). |
| 2090 | 7 | `static Region spring()` | A spacer that takes the room left in a row - a scope of its own (KP4), so one drawn only sometimes shifts no other region's node (a swatch would inherit its grow). |
| 2099 | 14 | `static HBox alertLine(String svg, String colour, String text, String info, Node right)` | One line that something is wrong or waiting: its icon in a colour, a few words, and the whole of it behind an (i). |
| 2115 | 9 | `static VBox card(Node...children)` | A card on the raised ground: a picture's frame. |
| 2126 | 12 | `static HBox head(String text, String info, Node right)` | A picture's caption in capitals, with an (i) after it when `info` is not null, and something at its right. |
| 2140 | 9 | `static Label figure(String text, double size, String tone)` | A figure, never cut, at a size, in a colour. |
| 2151 | 9 | `static Node withInfo(Node line, String info)` | An (i) after a statement line's label: the paragraph that sat under it (0.7.30). |
| 2162 | 3 | `java.util.Set<String> linesOpen(Sector sector)` | The statement lines open on one business's pages. |
| 2167 | 15 | `static HBox ratioRow(String name, String value, String colour, String info)` | A ratio as a chip in a row: its name, the chip, and its (i). |
| 2184 | 3 | `static VBox ratioColumn(String title, Node...rows)` | A ratio column, 300 wide, beside a statement. |
| 2189 | 39 | `static VBox ratioColumn(double pref, double max, String title, Node...rows)` | ...at a width of its own (KP2b: the borrowing and financing columns', given where the column is made, not set again after it). |
| 2230 | 17 | `static HBox keyPart(String colour, String name, String figure)` | One part of a bar's key: its swatch, its name and its figure. |
| 2249 | 5 | `static javafx.scene.layout.FlowPane flowOf(double gap, Node...what)` | What is handed it, side by side and wrapping. |
| 2256 | 5 | `static javafx.scene.layout.FlowPane key(List<HBox> parts)` | A bar's key, wrapping. |

### A STATEMENT LINE THAT OPENS (lines 2262-2350)

| line | len | member | says |
|---:|---:|---|---|
| 2295 | 4 | `HBox bookDetailRow(String label, String value, boolean indented, String tone)` | One line inside an opened statement line. |
| 2300 | 30 | `private HBox bookDetailRowOf(String label, String value, boolean indented, String tone)` |  |
| 2331 | 3 | `HBox bookDetailRow(String label, double amount, boolean indented)` |  |
| 2336 | 11 | `Label bookDetailNote(String text)` | A sentence at the bottom of an opened line, when the split has something to say. |

### THE INCOME STATEMENT (lines 2351-2352)

### what the two big lines open into (lines 2353-2452)

| line | len | member | says |
|---:|---:|---|---|
| 2366 | 5 | `VBox revenueDetail(Sector sector)` | Revenue, by good, each split into what the city took and what was shipped. |
| 2372 | 80 | `private VBox revenueDetailOf(Sector sector)` |  |

### INCOME · THE SHIPPERS BY DIVISION (FR4, 2026-10-20) (lines 2453-2805)

| line | len | member | says |
|---:|---:|---|---|
| 2477 | 60 | `Node shippersByDivision()` | The shippers billed this month, a column a division, or null when no haul has billed anyone yet. |
| 2539 | 19 | `HBox shipperRow(Node first, Node[] cells, String style)` | One row of the shippers table: its first column, then the figure columns at their width. |
| 2560 | 5 | `Label shipperTotal(double amount)` | A footer figure of the shippers table. |
| 2567 | 15 | `Label shipperFigure(double amount, Sector sector, String tone, String word)` | A shipper's figure for a division: a door to its input line, or a dash that opens nothing where the division billed it nothing. |
| 2584 | 5 | `void openInputLine(Sector shipper)` | A shipper's input line: its Income page, the Statement view, the cost of sales opened. |
| 2601 | 4 | `VBox inputsDetail(Sector sector)` | The cost of sales, by good, each split into what the city grew or made and what was landed. |
| 2606 | 77 | `private VBox inputsDetailOf(Sector sector)` |  |
| 2685 | 4 | `VBox wagesDetail(Sector sector)` | Wages by pay tier - which kind of worker this business is actually paying. |
| 2690 | 53 | `private VBox wagesDetailOf(Sector sector)` |  |
| 2755 | 4 | `VBox salesTaxDetail(Sector sector)` | The sales tax, as the ledger actually strikes it: charged on what was sold here, credited for what suppliers already remitted, and the difference remitted. |
| 2760 | 45 | `private VBox salesTaxDetailOf(Sector sector)` |  |

### INCOME (0.7.30; 0.7.74): A WATERFALL, IN SHORT, AND THE STATEMENT (lines 2806-2931)

| line | len | member | says |
|---:|---:|---|---|
| 2832 | 8 | `private static HBox ratio(String name, String value, String colour, String info)` | A ratio's row, a scope keyed by its name (KP4): a ratio that comes and goes with the month's figures shifts no other row's nodes. |
| 2845 | 3 | `static String pctWords(double share)` | A share as a ratio chip writes it: a tenth of a per cent, a dash where it means nothing. |
| 2850 | 3 | `static String timesWords(double x)` | Times over, a dash where it means nothing. |
| 2862 | 63 | `VBox incomeRatios(Sector sector, SectorStatements.Table t, SectorBooks.SectorMonth now)` | The Income page's ratios, both views: gross, operating and net margin, interest cover on the statement's operating profit (D10, F6), the effective tax rate, the wages' take and earnings a share - and its format's own:... |
| 2927 | 4 | `void openNote(Sector sector, String table, int note)` | A line's door into the Statement view at its statement with one note open (a detail's link to the note it came from). |

### THE BALANCE SHEET'S RATIOS (0.7.30; UX21) (lines 2932-3305)

| line | len | member | says |
|---:|---:|---|---|
| 2948 | 39 | `VBox balanceRatios(Sector sector, SectorStatements.Table t, SectorBooks.SectorMonth now, SectorBooks.SectorMonth then)` | The Balance sheet's ratios, both views: current and quick (what falls due within a year needs R2, so they read a dash the month after a load), debt to equity and to assets, the owners' share, return on equity a year o... |
| 2989 | 28 | `static VBox sheetRow(String name, List<Segment> parts, double scale, String total, List<HBox> keyParts)` | One bar of the sheet: its name, the bar on the sheet's scale, its total, and its key under it. |
| 3040 | 63 | `VBox ownersCard(int company, double bookEquity, double netIncome, boolean wide)` | Who owns a company, what a share is worth, and what it pays - as a card (0.7.30, D11), on a sector's Investors page since 0.7.75 (D7; its Balance sheet until then, which keeps a door to it - `wide`: the figures beside... |
| 3109 | 67 | `javafx.scene.layout.FlowPane marketStrip(int company, double bookEquity, double paid)` | The market in a strip of small figures (the owners card's, and the Investors page's share card behind its "Order book"): the quote, the bid and the ask, the last trade, fair value, the return, the yield, the market ca... |
| 3178 | 29 | `String ownersPolicy(int company)` | The owners card's (i): its regime and payout policy, and what it has raised and paid since founding. |
| 3209 | 19 | `static VBox miniFigure(String name, String value, String under, String tone, String info)` | One small figure in a strip: its name over it, a line under it, and an (i) when `info` is not null. |
| 3230 | 28 | `VBox orderBook(OrderBook shareBook)` | The order book's two sides, five levels each, as the old block's tables - in plain figures (B10). |
| 3264 | 6 | `void ownersBlock(VBox column, int company, double bookEquity, double netIncome)` | Who owns a company, for the Bank's Owners page: the owners card, in its statement column (0.7.30, D11; the block of statement lines this drew until then is the card's now). |
| 3277 | 28 | `Node sharePriceChart(int company)` | One company's share price over the city's life: the quote (the last trade until EM2, the desk's quote until 0.7.12 round 2) against what the register says a share is worth, both per founding share - the trend chart, w... |

### CASH AND CREDIT (0.7.30; UX21): THE BRIDGE ITS PICTURE DRAWS, AND WHAT (lines 3306-3669)

| line | len | member | says |
|---:|---:|---|---|
| 3318 | 18 | `static List<Step> cashSteps(SectorStatements.Table cash)` | The bridge's steps: the cash flow statement's three sections, each with its three biggest items as its tooltip, and NOT ACCOUNTED FOR when there is any. |
| 3338 | 17 | `static String biggest(SectorStatements.Table t, String head, String total)` | A section's three biggest lines this month, in words: "Profit for the month +$1.2M\nIts suppliers' credit, net −$310k". |
| 3361 | 19 | `VBox carryCard(Sector sector, SectorStatements.Table inc, SectorStatements.Table cash, SectorBooks.SectorMonth now)` | CAN IT CARRY WHAT IT OWES (the Cash & debt summary): interest cover on the statement's operating profit (D10), its debt over a year of what its trading brings in, and whether it can borrow at all. |
| 3382 | 28 | `List<Node> whenDue(Sector sector)` | WHEN IT FALLS DUE (R2), under what it owes by kind: within a year, in one to five, after five - the city debt's ladder colours; or not counted yet. |
| 3412 | 11 | `static VBox endFigure(String name, String value, String tone)` | A figure at a bridge's end: its name over it. |
| 3425 | 25 | `String spreadInfo(String key)` | The spread paragraph, behind the rate bar's (i) (the old page's note under "It pays"). |
| 3457 | 88 | `VBox creditPictures(Sector sector, SectorBooks.SectorMonth now)` | Beside the reconciliation: its rate in parts - prime, its own risk, its record, the book's concentration (BusinessDebtManager's pricing); its leverage on a scale to the default point, with the bank's watch line and ow... |
| 3550 | 119 | `List<Sector.Line> creditLines(Sector sector, SectorBooks.SectorMonth now)` | Every credit line the page had, as lines for the fact grid - its paragraphs as the notes under them (the grid's (i)s). |

### STATEMENT VIEWS (0.7.74): A SUMMARY AND A STATEMENT (lines 3670-3795)

| line | len | member | says |
|---:|---:|---|---|
| 3689 | 3 | `String viewFirst()` | The switch's first word on the page open: Picture on The books (UX21: its other view is the Sankey and the sheet, UX22's word for the bank's Its books), Summary on Investors. |
| 3731 | 9 | `List<SectorStatements.Row> landNoteRows(List<SectorStatements.Row> rows)` | Note 11's rows for the screen: SectorStatements.landNote()'s, each labelled with its square kilometres and its price a square metre (LandClassView.landNoteLabel()); the value is the statement's own column. |
| 3756 | 5 | `void pickView(boolean statement)` | The switch picked: this page in the other view, at its top. |
| 3763 | 3 | `SectorStatements.Table incomeTable(Sector sector, SectorBooks.SectorMonth now, SectorBooks.SectorMonth then)` | One business's income statement this month, its finance note from R1. |
| 3768 | 4 | `SectorStatements.Table sheetTable(Sector sector, SectorBooks.SectorMonth now, SectorBooks.SectorMonth then)` | ...and its sheet, its debt by when it falls due from R2. |
| 3774 | 5 | `StatementView.Columns columns(String shareWord)` | A statement's columns as the toolbar left them; `shareWord` null for one with no common size. |
| 3781 | 8 | `HBox toolbar(SectorStatements.Table t, String table, StatementView.Columns c, java.util.Set<String> open, java.util.function.In...` | A statement's toolbar: its two columns, and its notes opened and closed together (none without notes). |
| 3791 | 1 | `static String period(SectorBooks.SectorMonth now)` | "For the month of January 2200". |
| 3794 | 1 | `static String asAt(SectorBooks.SectorMonth now)` | "As January 2200 closed". |

### Income (lines 3796-3834)

| line | len | member | says |
|---:|---:|---|---|
| 3799 | 16 | `java.util.function.IntFunction<Node> incomeNotes(Sector sector, SectorStatements.Table t, Formats.Unit unit)` | What each note of a business's income statement opens on, by its number (null for a number it has none). |
| 3817 | 17 | `static String incomeInfo(String id, SectorBooks.SectorMonth now)` | An income statement row's (i), by id. |

### Balance sheet (lines 3835-3888)

| line | len | member | says |
|---:|---:|---|---|
| 3846 | 22 | `static String equityInfo(String id, SectorBooks.SectorMonth now)` | An equity statement row's (i), by id: R6's four parts, the founders' shares and the rest. |
| 3870 | 18 | `static String sheetInfo(String id, SectorBooks.SectorMonth now)` | A sheet row's (i), by id. |

### Cash & debt (lines 3889-4121)

| line | len | member | says |
|---:|---:|---|---|
| 3911 | 48 | `VBox scheduleCard(Sector sector)` | ITS DEBT THIS MONTH, BY KIND (the Cash & debt statement; R7): the roll-forward from last month's sheet to this month's - at the start, borrowed, repaid, written off, at the end - with each kind's rate and when the las... |
| 3961 | 12 | `static Formats.Unit scheduleUnit(SectorStatements.Schedule s, SectorBooks.SectorMonth now, SectorBooks.SectorMonth before)` | The one unit the schedule takes (UX8): what the largest of its rows needs, its total's among them. |
| 3975 | 17 | `private static Node scheduleRow(String kind, double[] v, double rate, double runsTo, Formats.Unit unit, boolean total)` | One kind's row of the schedule: its five figures, its rate and when the last of it falls due. |
| 3993 | 18 | `private static HBox scheduleRow(String[] words, String labelStyle, String figureStyle)` |  |
| 4013 | 21 | `static String cashInfo(String id, SectorBooks.SectorMonth now)` | A cash flow row's (i), by id. |
| 4041 | 1 | `private static double debtKind()` |  |
| 4043 | 1 | `private static double debtFigure()` |  |
| 4052 | 39 | `VBox debtCard(Sector sector)` | ITS DEBT, BY KIND AND BY WHEN IT FALLS DUE (the Cash & debt statement): each kind it owes on (R2) with when it falls due and the month's interest on it (R1), its suppliers on a line at no interest, and the city debt's... |
| 4092 | 7 | `private static HBox debtRow(String kind, double[] v, Formats.Unit unit, boolean total)` |  |
| 4100 | 21 | `private static HBox debtRow(String[] words, String labelStyle, String figureStyle)` |  |

### Investors (lines 4122-4762)

| line | len | member | says |
|---:|---:|---|---|
| 4130 | 19 | `void investorStatementView(VBox page, Sector sector, SectorBooks.SectorMonth now, SectorBooks.SectorMonth then, BuildCard.Secto...` | The investor report (spec 4.4): a share this month against last, who holds it and what it has raised and paid, how it is financed against the equity share it aims for, and since 0.7.75 every building at every gate (R4... |
| 4168 | 6 | `VBox everyGate(Sector sector)` | Every building it owns at every gate (R4): one row each, and what it means under it. |
| 4176 | 43 | `private VBox everyGateRows(List<BuildCard.Appraisal> all)` | Every gate in the panel (UX10): a building a block - its gates by name with their marks, what one earns, costs and takes to pay back, how it would pay, and what it means. |
| 4221 | 3 | `private static VBox gateFigure(String what, String figure, String tone)` | One of a building's figures in the panel, named over it. |
| 4225 | 80 | `private VBox everyGateOf(List<BuildCard.Appraisal> all)` |  |
| 4307 | 11 | `Node gateMark(BuildCard.GateMark g)` | One gate's mark: a tick, a cross with why behind a tooltip, or a dash where it is not one this building has. |
| 4320 | 6 | `static String paybackWords(double months)` | The months its estimate would take to earn what one costs, in months under two years and years past them; "never" when it would not pay. |
| 4328 | 11 | `static String paysWords(BuildCard.Appraisal a)` | How one would be paid for, as shares of its cost: "40% shares · 12% its own · 48% borrowed", the parts that are not nothing. |
| 4341 | 13 | `static String gateShort(BuildCard.GateMark g)` | A failed gate in two or three words, for the "so" line's second refusal: an INTEREST gate's a borrowing ban where that is why (0.7.122). |
| 4364 | 29 | `String soWords(BuildCard.Appraisal a)` | What a building's gates mean (R4's "so"): it passes every one; ground is all that stops it, which the player can buy; it would not pay, or not carry its interest on its whole cost (0.7.122), which no gate opening woul... |
| 4398 | 1 | **type** `record ShareRow(String label, String kind, java.util.function.ToDoubleFunction<SectorBooks.ShareFigures> of)` | The report's rows: its label, its kind - "n" a count, "$" money a share, "%" a share, "x" times, "M" money - and the figure of the model's record (SectorBooks.shareFigures()) it says, in the order the report draws them. |
| 4414 | 24 | `VBox shareReport(Sector sector, SectorBooks.SectorMonth now, SectorBooks.SectorMonth then)` | A SHARE: the report's first block, this month against last; saved since FW6, so counted after a load too (a save from before it reads "not counted" until a month has run). |
| 4440 | 10 | `static String shareWords(double v, String kind)` | One of the report's figures in words, by its kind. |
| 4454 | 19 | `private static HBox shareRow(String label, String now, String then, String labelStyle, String figureStyle)` |  |
| 4475 | 25 | `VBox whoHoldsIt(int company)` | WHO HOLDS IT: the households, the world and the bank's desk, and what it has raised from them and paid them since founding. |
| 4502 | 15 | `VBox howFinanced(int company, SectorBooks.SectorMonth now)` | HOW IT IS FINANCED: what it owes and its owners' equity, each a share of what it owns, against the equity share it aims for. |
| 4524 | 12 | `javafx.scene.layout.GridPane forShareholders(Sector sector, SectorBooks.SectorMonth now)` | FOR ITS SHAREHOLDERS (UX21): four figures of a share as the month closed, in the strip's look - earnings a share and the dividend a share (the month's, the dividend's total under it), the price over a year's earnings ... |
| 4538 | 13 | `List<ShareLadder.Mark> ladderMarks(int company)` | The marks of ITS SHARE's ladder, in the order they are drawn: the bid, the ask, the quote, the last trade and fair value - each with its price, NaN where the book has none. |
| 4553 | 4 | `static String returnsWords(double expectedReturn, double yield, double boughtBack)` | What the share's return, yield and buy-back say under the ladder: "returns 5.0% a year at the price · yields 2.0% · bought back 0.01%"; the last is left out in a month nothing was bought back. |
| 4564 | 81 | `VBox shareCard(Sector sector, SectorBooks.SectorMonth now)` | ITS SHARE (UX21): the share as a ladder - the bid and the ask as a band on one line, the quote, the last trade and fair value as marks, each with its price - under it what it returns, yields and had bought back, who h... |
| 4652 | 109 | **type** `static final class ShareLadder extends javafx.scene.layout.Pane` | A share's price ladder (UX21), a picture of the game's own: one line, the bid and the ask as a band on it, and a mark on it for each of the bid, the ask, the quote, the last trade and fair value, each labelled with it... |
| 4654 | 4 | **type** `record Mark(String name, double at, String colour)` _(in SectorScreen.ShareLadder)_ | One mark: its name, its price (NaN: not on the book, not drawn) and its colour. |
| 4656 | 1 | `String words()` _(in SectorScreen.ShareLadder.Mark)_ | The words of its label: "bid $17,704". |
| 4668 | 16 | `ShareLadder()` _(in SectorScreen.ShareLadder)_ |  |
| 4686 | 22 | `void set(List<Mark> now)` _(in SectorScreen.ShareLadder)_ | The marks as they stand now, the five of them in the order the ladder draws them; the scale is their least and greatest with a margin. |
| 4710 | 1 | `List<Mark> marks()` _(in SectorScreen.ShareLadder)_ | The marks as the ladder holds them: what the check reads against the register's and the exchange's own. |
| 4712 | 1 | `protected double computePrefWidth(double height)` _(in SectorScreen.ShareLadder)_ |  |
| 4713 | 1 | `protected double computeMinHeight(double width)` _(in SectorScreen.ShareLadder)_ |  |
| 4714 | 1 | `protected double computePrefHeight(double width)` _(in SectorScreen.ShareLadder)_ |  |
| 4716 | 1 | `private double x(double at, double w)` _(in SectorScreen.ShareLadder)_ |  |
| 4718 | 42 | `protected void layoutChildren()` _(in SectorScreen.ShareLadder)_ |  |

### THE INVESTORS (0.7.30): WHY ISN'T IT BUILDING, AND WHAT WOULD LET IT? (lines 4763-5150)

| line | len | member | says |
|---:|---:|---|---|
| 4789 | 94 | `void investorPage(VBox page, Sector sector, SectorBooks.SectorMonth now, BuildCard.SectorInvestors si, boolean animate)` |  |
| 4885 | 78 | `List<String[]> rules(Sector sector, SectorBooks.SectorMonth now)` | The rules it builds by, as {chip, its old note or null}: the landlords' mortgage tests or everybody else's interest test, the horizon and trend, the population, the headroom, the order rule, and the builders' exception. |
| 4965 | 19 | `static String losingInfo(int lossMonths, boolean nothingToSell)` | The LOSING tile's (i): where it stands against the rule, in the rule's own number (B9's "six" was a literal). |
| 4990 | 16 | `VBox decisionCard(BuildCard.SectorInvestors si, boolean animate)` | Its decision as a card, 56 high: the kind's icon in a square, the kind in a word, and the word whole; Retail's bank branches a second line; a "Built" month flashing once with what it built. |
| 5012 | 17 | `VBox buildingsList(List<BuildCard.Investors> weighed)` | Each building it can put up (UX21, the panel's page and the wide page's alike): a row each - its icon, its name and how many stand and are on site, "adds $X a month; its investors reckon $Y", at the right a tick "ever... |
| 5031 | 6 | `String addsWords(BuildingsTemplate t, BuildCard.Investors inv)` | What a building adds and what its investors reckon, as a row's second line: "adds $3.76B a month; its investors reckon $1.07B a month"; with one of them not measured, the other alone. |
| 5039 | 16 | `private Node gateOf(BuildCard.Investors inv)` | The first gate a building fails, or that it passes every one: each a scope of its own, drawn at the right of its row. |
| 5057 | 54 | `private VBox buildingRows(List<BuildCard.Investors> shown, List<BuildingsTemplate> templates)` | The buildings, a row each (UX21): the same in the panel's column and at the wide page's width; a click opens the building's category on Build. |
| 5125 | 25 | `private Node fitPill(BuildingsTemplate t)` | The player's Fit (R1b): one small pill on a building's row, "Fit <piece> - <cost>" at the verdict's cost, for the first piece known to the city (at its month, finds included: R5) with a building of the stack left to f... |

### ITS EQUIPMENT (R5, slice B2; research-design 2.2 and 5.5, mockup 4) (lines 5151-5351)

| line | len | member | says |
|---:|---:|---|---|
| 5177 | 1 | **type** `private record VerdictWords(String word, String line, String tone)` | How a piece's card says its verdict: the word, the line under it (null for none) and the colour of both. |
| 5184 | 11 | `private static VerdictWords verdictWords(EquipmentFit.Verdict v)` | A verdict in words: FITTED "all fitted"; PAYS "next: it pays" with what it earns back over its life against what it costs ("earns back $52k of $68k over 10 years"); NOT_YET "not worth it yet" with the same line, in th... |
| 5202 | 11 | `static String originWords(ResearchView.PieceRow row)` | Where a piece came from: "found here, May 1973 · 1.5 years before the world" for one the city's researchers found first, "from abroad, June 1974" for one the world had on history's date (a discovery, or a year later t... |
| 5215 | 10 | `VBox equipmentCards(List<ResearchView.PieceRow> rows)` | A card for each piece the rows hold, in the order the pieces first appear (a piece is the same on every kind of building that carries it). |
| 5227 | 18 | `private VBox equipmentCard(List<ResearchView.PieceRow> rows)` | One piece's card: its name, where it came from, what it does (a find's own words) and a row for each kind of building that carries it. |
| 5247 | 46 | `private GridPane equipmentRows(List<ResearchView.PieceRow> rows)` | A piece's rows, one for each kind of building: its name, how many carry the piece (and how many are being fitted), and the verdict. |
| 5295 | 11 | `static String gateIcon(BuildCard.GateKind k)` | A gate's icon: the deposit's pick, the licence's cap, the staffing test's person, the land, the money - and the bank for the interest on its whole cost (0.7.122). |
| 5308 | 12 | `static VBox tile(String name, Node figure, String line, String edge, String info)` | One of WHAT STOPS IT's tiles: its name, its figure, a line, a colour for its edge when it is the stop, and an (i). |
| 5322 | 10 | `static HBox rule(String text, String info)` | A rule as a chip, with its old note behind an (i). |
| 5334 | 8 | `static HBox controlDoor(String svg, String words, Runnable go)` | A door to a control the player holds: its icon, and where it goes. |
| 5344 | 7 | `void openPolicy(String area, String page)` | Policy, on one of its pages, at its top. |

### OPERATIONS (0.7.30): INPUTS → THE PLANT → OUTPUTS (lines 5352-5437)

| line | len | member | says |
|---:|---:|---|---|
| 5386 | 51 | `void monthPage(VBox page, Sector sector, boolean animate)` | THE MONTH (UX21; was Operations, which stays a door to it): the picture first - every sector's (UX25: the refinery's, a materials industry's, or SectorView's for the rest) - then the month's rows and its ring (the flo... |

### THE MONTH · WHAT HOLDS THE PLANT, AND ITS BUILDINGS (UX21) (lines 5438-5582)

| line | len | member | says |
|---:|---:|---|---|
| 5461 | 6 | `static String holdsWords(SectorFlow.Plant p)` | The line under the tiles: which gate binds and what it does to the plant, or that none does. |
| 5469 | 30 | `VBox holdsCard(SectorFlow.Plant p)` | WHAT HOLDS THE PLANT: six tiles, the binding one lit, the line that says it and its door; the staffing figure at the head's right. |
| 5501 | 16 | `private VBox gateTile(SectorFlow.Plant p, int at, boolean lit, boolean narrow)` | One gate as a tile: its icon, the share it lets through, its word and a small bar; lit amber when it is the one that binds. |
| 5519 | 5 | `List<BuildingsTemplate> buildingsOf(Sector sector)` | The building templates the sector owns, in the catalogue's order (Sectors.ownerOf(), not the city's own). |
| 5526 | 4 | `double valueAddedOf(BuildingsTemplate t)` | A building's value added a month where the model has one (a maker's or an office's: BuildCard.valueAdded()), else NaN. |
| 5532 | 8 | `VBox buildingsCard(Sector sector, List<BuildingsTemplate> mine)` | ITS BUILDINGS: a row each - its name, how many stand and are on site, its value added a month where there is one - and a row opens its card on Build. |
| 5542 | 34 | `private HBox buildingRow(Sector sector, BuildingsTemplate t)` | One building: its icon and name, how many stand (and on site), and its value added a month. |
| 5578 | 4 | `static String buildingCount(long standing, long onSite)` | How many of a building stand and are on site, as a row says it: "3 standing", "none", "2 standing · 1 on site". |

### OPERATIONS · HOW ITS TONNES MOVE (FR4, 2026-10-20) (lines 5583-5916)

| line | len | member | says |
|---:|---:|---|---|
| 5644 | 13 | `List<Node> tonnesPanels(Sector sector)` | The strip's cards for a business: none for one with no freight. |
| 5659 | 5 | `void openFreightAt(FreightView.Division division)` | A division on Freight's page, from another business's: its books open on the division chosen. |
| 5666 | 10 | `Label worksDoor(String words, FreightView.Division division)` | A door to a division on Freight's page, in the accent: "Haulage ›". |
| 5678 | 18 | `VBox tonnesCard(FreightView.Tonnes t)` | HOW ITS TONNES MOVE: a line a good and way, the key, the month's bill by division, and what a siding saves. |
| 5698 | 3 | `Region moveRow(Haulage.Move move)` | One good's way: its name and tonnes, then its legs in the order the tonnes travel. |
| 5703 | 26 | `private VBox moveRows(Haulage.Move move)` | ...and in the panel (UX10): its name and tonnes on a line, its legs under it, each half the width; a good in vans says so on a line of its own. |
| 5733 | 6 | `private Node longHaulCell(Haulage.Move move, boolean landed)` |  |
| 5740 | 6 | `private Node cityCell(Haulage.Move move, boolean landed)` |  |
| 5747 | 36 | `private HBox moveRowWide(Haulage.Move move)` |  |
| 5785 | 9 | `VBox legCell(String caption, List<FreightView.Row> rows, double scale)` | A leg's bar under its caption, to a line's own tonnes, each mode a door to its division on Freight's page. |
| 5796 | 3 | `static FreightView.Row tonnesRow(FreightView.Leg leg, FreightView.Mode mode, double tonnes)` | One bar of a leg: a mode's tonnes, paid abroad where the mode is, and the division it opens. |
| 5801 | 19 | `javafx.scene.layout.FlowPane tonnesKey(FreightView.Tonnes t)` | The key under the lines: a swatch a mode it used, with its tonnes in the month, and the hatching. |
| 5822 | 8 | `HBox modeKey(FreightView.Mode mode, double tonnes)` | One item of a key: a mode's swatch (hatched where paid abroad), its name and its tonnes. |
| 5832 | 32 | `Node freightBill(FreightView.Tonnes t)` | THE MONTH'S FREIGHT BILL, by division: a bar of the three statement lines, a row each, and the sum; null with no bill. |
| 5866 | 23 | `HBox billRow(FreightView.Division division, double bill, String why)` | A division's row of the bill: its dot and door, what it was for, and the money; a dash where it billed nothing. |
| 5891 | 25 | `Node sidingLine(FreightView.Tonnes t)` | What a siding saves: what the one it has already carries, or - said to be a "would" - what one would; null where the trucks carry nothing. |

### ...and Iron & Steel's Pelletising Plant, before and after a siding (lines 5917-5954)

| line | len | member | says |
|---:|---:|---|---|
| 5920 | 16 | `VBox pelletCard(FreightView.Plant plant)` | THE PELLETISING PLANT'S CITY LEGS, at nameplate: all by truck, and with a siding, side by side. |
| 5938 | 16 | `VBox planHalf(String tag, FreightView.Plan plan, double tonnes)` | One way of moving the plant's tonnes: its tag, the trucks it takes, the tonnes by mode and what a month of haulage costs. |

### OPERATIONS · THE REFINERY (0.7.95) (lines 5955-6416)

| line | len | member | says |
|---:|---:|---|---|
| 5986 | 30 | `VBox refineryCard(RefineryView.View v)` | Refining's picture and strip, or a line saying why there is nothing to draw. |
| 6022 | 38 | **type** `static final class RefineryPicture extends javafx.scene.layout.Pane` | The picture: RefineryView.picture() at the pane's width, painted. |
| 6031 | 6 | `RefineryPicture()` _(in SectorScreen.RefineryPicture)_ |  |
| 6039 | 7 | `void set(RefineryView.View view, Sectors sectors)` _(in SectorScreen.RefineryPicture)_ | The month's view: painted again only where it moved (records compare by value) or the width does. |
| 6047 | 12 | `private void draw(double width)` _(in SectorScreen.RefineryPicture)_ |  |
| 6062 | 14 | `static List<Node> paint(RefineryView.Picture p, Sectors sectors)` | A picture's shapes as nodes, in its painting order: the ribbons, the boxes over them, the outlines, lines, icons and words. |
| 6083 | 4 | `static List<Node> shapes(List<RefineryView.Ribbon> ribbons, List<RefineryView.Box> boxes, List<RefineryView.Outline> outlines, ...` | A picture's ribbons, the boxes over them, its outlines and lines, as nodes in that order (the refinery's and, since 0.7.143, the materials industries'). |
| 6093 | 17 | `static List<Node> shapes(List<RefineryView.Ribbon> ribbons, List<RefineryView.Box> boxes, List<RefineryView.Outline> outlines, ...` | ...and, for the sectors' picture (UX25), each ribbon with the words it says under the pointer (the tip at its own index of `tips`; none where the list is null or runs short) and each box that opens a sector on a click... |
| 6112 | 3 | `private static Node ribbon(RefineryView.Ribbon r)` | A ribbon: the one painter's (UX24, SankeyPane.ribbon), filled in its colours (hatched where imported), out of the pointer's way. |
| 6117 | 11 | `private static Node ribbon(RefineryView.Ribbon r, String tip)` | ...or, where it has a tip (UX25: a sector's picture), under the pointer with the words it says, as a box's are. |
| 6130 | 3 | `private static Node box(RefineryView.Box b)` | A box: a rectangle, with the words it says under the pointer where it has any, and out of the pointer's way where it has none. |
| 6135 | 30 | `private static Node box(RefineryView.Box b, Runnable go)` | ...or, where `go` is given (UX25: a sector's party), a hand over it that runs `go` on a click that was not a drag. |
| 6167 | 8 | `private static Node outline(RefineryView.Outline o)` | An outline: an SVG path, filled and stroked as it says. |
| 6177 | 10 | `private static Node line(RefineryView.Line l)` | A line, in its colour. |
| 6189 | 21 | `static List<Node> text(RefineryView.Words w)` | A word and the run after it on its line, from its baseline, aligned on its x; over a halo of the ground if it asks. |
| 6212 | 9 | `private static javafx.scene.text.Text run(RefineryView.Words r)` | One run of words: its text, in its face and colour (a scope of its own: the halo's stroke is on a halo alone). |
| 6223 | 15 | `private static javafx.scene.text.Text halo(javafx.scene.text.Text t, double x, double y)` | A run's halo: the same words in the ground's colour, stroked round, under it. |
| 6240 | 9 | `static javafx.scene.text.Font font(RefineryView.Face f, double size)` | A picture's face at a size: Plex Sans at its three weights, Plex Mono at two. |
| 6251 | 19 | `static String iconOf(RefineryView.Mark m, Sectors sectors)` | What an icon of the picture's is drawn as. |
| 6272 | 8 | `static javafx.scene.paint.ImagePattern hatch(String colour, double opacity)` | The import's hatching in a colour (mockup 1's: a stripe at .85 every eight pixels on a ground at .14), at an opacity; one pattern a colour and opacity. |
| 6286 | 22 | `static javafx.scene.image.Image stillImage(int n, java.util.function.BiFunction<Integer, Integer, javafx.scene.paint.Color> col...` | A square image of these colours that never changes, read from a PNG made here. |
| 6310 | 7 | `private static void chunk(java.nio.ByteBuffer png, String name, byte[] bytes, int length)` | One chunk of a PNG: its length, its name, its bytes and their CRC. |
| 6322 | 19 | `static VBox refineryStrip(RefineryView.View v)` | THIS MONTH, BY PRODUCT: its heading, and a cell a product in equal columns. |
| 6343 | 9 | `private static int stripAcross(GridPane grid, int cells)` | A strip's columns: a cell each across the page, or two in the panel (UX10). |
| 6354 | 8 | `private static Node stripTop(Label head, Label words)` | A strip's heading and its words: beside it, or under it and wrapping in the panel. |
| 6364 | 52 | `static VBox stripCell(RefineryView.Cell c)` | One product's cell: its swatch and name, its bar, and its five lines. |

### OPERATIONS · THE MATERIALS INDUSTRIES (0.7.143) (lines 6417-6651)

| line | len | member | says |
|---:|---:|---|---|
| 6446 | 33 | `VBox industryCard(IndustryView.View v)` | A materials industry's picture and strip, or a line saying why there is nothing to draw. |
| 6481 | 6 | `static Label monoCaption(String words)` | A picture's scale in words, in mono at the picture's size (the refinery's and the materials industries'). |
| 6493 | 38 | **type** `static final class IndustryPane extends javafx.scene.layout.Pane` | The picture: IndustryPicture.picture() at the pane's width, painted. |
| 6502 | 6 | `IndustryPane()` _(in SectorScreen.IndustryPane)_ |  |
| 6510 | 7 | `void set(Game game, IndustryView.View view)` _(in SectorScreen.IndustryPane)_ | The month's view: painted again only where it moved (records compare by value) or the width does. |
| 6518 | 12 | `private void draw(double width)` _(in SectorScreen.IndustryPane)_ |  |
| 6533 | 14 | `static List<Node> paintIndustry(IndustryPicture.Picture p, Sectors sectors)` | A materials picture's shapes as nodes, in its painting order: the ribbons, the boxes over them, the outlines, lines, icons and words. |
| 6549 | 23 | `static String iconOf(IndustryPicture.Mark m, Sectors sectors)` | What an icon of a materials picture's is drawn as: a field by its resource, the works by their roof. |
| 6574 | 3 | `static VBox industryStrip(IndustryView.View v)` | THIS MONTH, CELL BY CELL: its heading, and a cell a field, the forest, a product, the old metal or the power, in equal columns. |
| 6582 | 18 | `static VBox cellStrip(String headWords, String stripWords, List<IndustryPicture.Cell> cells)` | A strip of IndustryPicture.Cells under a heading and its words, in equal columns (UX25: the one painter of the materials industries' strip and of every other sector's; the nodes it makes for an industry are the same a... |
| 6602 | 49 | `static VBox industryCell(IndustryPicture.Cell c)` | One cell: its swatch and name, its bar in its segments, and its lines. |

### THE MONTH · THE HOMES (REU1) (lines 6652-6870)

| line | len | member | says |
|---:|---:|---|---|
| 6678 | 31 | `VBox housingCard(HousingView.View v)` | The city's homes: the picture, the cells, the listings and the table (wide), or the cells and a door to Wide (the panel). |
| 6712 | 23 | `static VBox housingStrip(List<IndustryPicture.Cell> cells)` | The homes' strip as cellStrip draws a strip, but at most HousingPicture.STRIP_ACROSS cells a row on the wide page (two in the panel, as every strip): its own grid beside cellStrip, which is left as it is for the indus... |
| 6737 | 16 | `static VBox housingListings(List<String> lines)` | The homes listed for sale, a line a row of the model's, under a heading; a line saying none when there are none. |
| 6755 | 21 | `static VBox housingTable(List<HousingPicture.TableLine> lines)` | Every class of home: a form's line (its sums) and its classes' under it, in columns, the figures in mono at the right. |
| 6778 | 14 | `static Label tableCell(String words, int column, boolean head, boolean form)` | A cell of the table: its words, the first column in sans at the left, the rest in mono at the right; every value set on both sides. |
| 6794 | 14 | `static List<Node> paintHousing(IndustryPicture.Picture p, Game game)` | A homes picture's shapes as nodes, in its painting order: the boxes, the pictograms, the words. |
| 6810 | 8 | `static String housingIcon(IndustryPicture.Mark m, Game game)` | A pictogram of the homes picture: a form's by its building's look (BuildingLook, the Build tab's), the parking's a car. |
| 6824 | 46 | **type** `static final class HousingPane extends javafx.scene.layout.Pane` | The homes picture: HousingPicture.picture() at the pane's width, painted, as tall as the picture is (a row a form). |
| 6832 | 6 | `HousingPane()` _(in SectorScreen.HousingPane)_ |  |
| 6840 | 8 | `void set(Game game, HousingView.View view)` _(in SectorScreen.HousingPane)_ | The month's view: painted again only where it moved (records compare by value) or the width does. |
| 6850 | 3 | `String scaleWords()` _(in SectorScreen.HousingPane)_ | The scale in words, of the picture on show. |
| 6854 | 15 | `private void draw(double width)` _(in SectorScreen.HousingPane)_ |  |

### THE MONTH · EVERY OTHER SECTOR'S PICTURE (UX25) (lines 6871-7190)

| line | len | member | says |
|---:|---:|---|---|
| 6914 | 44 | `VBox sectorCard(SectorView.View v)` | A sector's month as a picture and its strip, or a line saying why there is nothing to draw. |
| 6960 | 3 | `static VBox sectorStrip(SectorView.View v)` | THIS MONTH, CELL BY CELL, for a sector: SectorPicture.strip's cells on the materials' own painter. |
| 6965 | 4 | `void openSectorKey(String key)` | A press on a seller or a taker of the picture that is a sector (its key): that sector's page, as the list's row opens it. |
| 6974 | 34 | `static List<Node> paintSector(IndustryPicture.Picture p, List<String> tips, Sectors sectors, java.util.function.Consumer<String...` | A sector's picture's shapes as nodes (UX25), in painting order: paintIndustry's, with a tip on each ribbon (`tips` at its index) and a hand on the box and the icon of a seller or a taker that is a sector, which opens ... |
| 7017 | 173 | **type** `static final class SectorPane extends javafx.scene.layout.Pane` | A sector's picture: SectorPicture.picture() at the pane's width and the camera's zoom, painted, clipped to its view and moved under it by the camera. |
| 7039 | 43 | `SectorPane()` _(in SectorScreen.SectorPane)_ |  |
| 7084 | 7 | `private void size(double view)` _(in SectorScreen.SectorPane)_ | The pane's size for a view this tall: the view and the camera's row under it. |
| 7093 | 7 | `protected void layoutChildren()` _(in SectorScreen.SectorPane)_ |  |
| 7102 | 10 | `void set(Game game, SectorView.View view, SankeyPane.Camera camera, java.util.function.Consumer<String> open)` _(in SectorScreen.SectorPane)_ | The month's view and the camera: painted again only where the view (records compare by value), the width or the camera's zoom moved. |
| 7114 | 3 | `void scaleOn(Label out)` _(in SectorScreen.SectorPane)_ | The label that says the scale on show: told it again whenever the pane paints. |
| 7119 | 3 | `String scaleWords(IndustryPicture.Picture fallback)` _(in SectorScreen.SectorPane)_ | The scale on show in words: the painted picture's, or `fallback`'s before the pane has painted. |
| 7124 | 8 | `private void zoomAt(double px, double py, double factor)` _(in SectorScreen.SectorPane)_ | Zooms by a factor, the point under (px, py) of the view held where it is. |
| 7133 | 30 | `private void draw(double width)` _(in SectorScreen.SectorPane)_ |  |
| 7165 | 10 | `private void place()` _(in SectorScreen.SectorPane)_ | The picture moved under the view, held inside it: no shape painted again. |
| 7177 | 5 | `java.util.List<javafx.scene.Node> parts()` _(in SectorScreen.SectorPane)_ | What the pane holds now, for the bench (KeptBench.partsOf): the picture's shapes, then the camera's row. |
| 7184 | 1 | `double viewWidth()` _(in SectorScreen.SectorPane)_ | The view's size, px: the window the camera looks through. |
| 7185 | 1 | `double viewHeight()` _(in SectorScreen.SectorPane)_ |  |
| 7188 | 1 | `void wheel(double px, double py, double factor)` _(in SectorScreen.SectorPane)_ | The wheel's turn at a point, for the bench: zoomed by `factor` about (px, py). |

### OPERATIONS· THE OIL INDUSTRY (0.7.96) (lines 7191-7773)

| line | len | member | says |
|---:|---:|---|---|
| 7242 | 23 | `List<Node> oilPanels(OilView.View v)` | Oil's panels, in the page's order. |
| 7273 | 10 | `static VBox oilBox(Node...rows)` | A box of the page (mockup 2's .box): the panel's ground, an edge, its rows. |
| 7285 | 20 | `static HBox oilHead(String title, String line, String info, Node right)` | A box's heading: its title, its line, an (i), and something at its right. |
| 7307 | 9 | `static Label oilWords(String text, double size, String colour)` | Words at a size in a colour, wrapping. |
| 7318 | 3 | `static String oilWordsStyle(double size, String colour)` | The style oilWords() gives its label, whole: a caller that adds to it sets the sum, never reads the label's own. |
| 7323 | 8 | `static Label oilFigure(String text, double size, String colour)` | A figure at a size in a colour, the regular weight, never cut. |
| 7333 | 7 | `static void oilTip(Node n, String tip)` | A tooltip on a node. |
| 7342 | 9 | `static Region oilSwatch(String colour)` | A swatch: a product's or a series' colour in a small square. |
| 7353 | 35 | `static GridPane oilFigures(OilView.View v)` | The four figures across the page (mockup 2's .figs). |
| 7390 | 59 | `VBox oilWells(OilView.View v)` | THE WELLS: the two cards by kind, the chart with its legend, the investors' words. |
| 7451 | 11 | `static VBox oilCard(String svg, String name, String count)` | A wells card (mockup 2's .wc): its icon, its name, its count at the right. |
| 7464 | 11 | `static HBox oilFact(OilView.Fact f)` | A line of a wells card (mockup 2's .kv): its words, its figure at the right. |
| 7477 | 19 | `static VBox oilPlatform(OilView.PlatformLine p)` | A platform's lines (mockup 2's .plat): its colour, its name and its figure, and under them its words. |
| 7498 | 25 | `static GridPane oilTable(double[] widths, String[] heads, boolean[] right)` | A table's grid and its heads: a column a width (0: it takes the rest), each column's cells to the right where `right` says. |
| 7525 | 11 | `static HBox oilCell(Node n, boolean right)` | A cell: its node in the cell's padding, to the left or the right; a left cell's words wrap in the column's width. |
| 7538 | 10 | `static Region oilRule()` | A rule under a table's row. |
| 7550 | 10 | `static Label oilPill(String text, String colour)` | A pill (mockup 2's .pill): its words in its colour, an edge of it. |
| 7562 | 17 | `VBox oilUnits(OilView.View v)` | THE REFINERY: its units as a table, and the refiners' word. |
| 7581 | 30 | `private VBox oilUnitRows(OilView.View v)` | ...in the panel (UX10): a unit a few lines - its name, count and state, what it turns into what, its three figures named, and its words. |
| 7612 | 7 | `private static HBox unitFigure(String what, String figure, String tone)` |  |
| 7621 | 23 | `private static void unitRow(GridPane t, OilView.UnitLine u, int row)` | One unit's two grid rows, a rule and its cells, from grid row `row` of the table. |
| 7646 | 14 | `VBox oilProducts(OilView.View v)` | PRODUCTS: crude and the nine, a row each. |
| 7668 | 26 | `private VBox oilProductRows(OilView.View v)` | The products in the panel (UX10): what each costs here and the month's litres; the world's price, its ladder and where each went are the wide table's. |
| 7696 | 17 | `private static void productRow(GridPane t, OilView.ProductLine p, int row)` | One product's two grid rows, a rule and its cells, from grid row `row` of the table. |
| 7715 | 44 | `VBox oilReserve(OilView.View v)` | THE STRATEGIC RESERVE: its lines, and its two levers on dial cards; or the words that none stands. |
| 7761 | 12 | `static java.util.function.DoubleFunction<List<Pieces.Effect>> effects(Game g, java.util.function.DoubleFunction<List<OilView.Ef...` | A lever's effects (OilView.Effect) as the dial card's rows: tonnes in the model's words, money in the city's mark. |

### OPERATIONS · FREIGHT (FR4, 2026-10-19) (lines 7774-7911)

| line | len | member | says |
|---:|---:|---|---|
| 7829 | 9 | `static String modeColour(FreightView.Mode mode)` | The colour a mode's bar is drawn in: the world's lorries slate, the railway steel, the ships blue, Haulage's trucks sand, the sidings a step darker than the railway. |
| 7840 | 8 | `static String divisionColour(FreightView.Division division)` | The dot a division's chip wears: the mode it is mostly about, and steel for All. |
| 7850 | 1 | `static String n0(double v)` | A whole number with its thousands grouped. |
| 7853 | 1 | `static String tShort(double t)` | Tonnes in the short form: "412k t". |
| 7856 | 11 | `List<Node> freightPanels(FreightView.View v)` | Freight's cards, in the page's order: the division strip, then the chosen division. |
| 7869 | 5 | `void openFreightDivision(FreightView.Division division)` | One of the divisions, from the top of the page. |
| 7876 | 23 | `HBox freightStrip()` | DIVISION, and its four chips: All, Haulage, Rail, Ports, each with the dot of its mode. |
| 7901 | 10 | `Label freightDoor(String words, FreightView.Division division)` | A door to a division in the accent: "Haulage ›". |

### ALL (lines 7912-8177)

| line | len | member | says |
|---:|---:|---|---|
| 7915 | 29 | `List<Node> freightAll(FreightView.View v)` | The legs card, then a card a division. |
| 7946 | 4 | `VBox divisionCard(String title, FreightView.Division division, List<Sector.Line> lines)` | A division's summary: its name, a door into it, and its few figures. |
| 7952 | 4 | `static double legTonnes(FreightView.Legs legs, FreightView.Mode mode)` | The tonnes the legs chart keeps for a mode. |
| 7958 | 4 | `static String quoteWords(FreightView.Quote q)` | A quote as the division states it: a price a tonne, or a share of what a lorry charges; "estimated" until a month has struck it. |
| 7964 | 4 | `static String say(FreightView.Quote q, double value)` | One figure of a quote in its unit. |
| 7970 | 40 | `VBox freightLegs(FreightView.Legs legs)` | THE CITY'S FREIGHT THIS MONTH, IN LEGS: a bar a leg, its modes in segments, and the key. |
| 8012 | 6 | `static javafx.scene.layout.StackPane modeSwatch(FreightView.Mode mode, boolean abroad)` | A mode's swatch: its colour in a small block, hatched over where the tonnes are paid abroad. |
| 8020 | 7 | `private static javafx.scene.shape.Rectangle swatchBlock(javafx.scene.paint.Paint paint)` | One 14 by 10 block of a swatch, in a paint. |
| 8032 | 16 | `HBox legRow(FreightView.Leg leg, double total, List<FreightView.Row> rows, double scale)` | A leg: its name and tonnes, and its bar. |
| 8050 | 5 | `static LegBar legBar(List<FreightView.Row> rows, double scale, java.util.function.Consumer<FreightView.Division> door)` | A leg's bar, kept: the one the last draw made, told its rows and its scale (Kept: a picture is told its figures by set()). |
| 8066 | 111 | **type** `static final class LegBar extends javafx.scene.layout.Pane` | A leg's bar: its modes' tonnes end to end to the scale given, each in its mode's colour, hatched where the tonnes are paid abroad, named when the name fits and always in a tooltip, and a door to its division where it ... |
| 8078 | 10 | `LegBar()` _(in SectorScreen.LegBar)_ |  |
| 8090 | 27 | `void set(List<FreightView.Row> rows, double scale, java.util.function.Consumer<FreightView.Division> door)` _(in SectorScreen.LegBar)_ | The month's rows, scale and door: the parts are kept while the rows are as many as they were. |
| 8119 | 25 | `private void build()` _(in SectorScreen.LegBar)_ | The parts made afresh, a block, its stripe and its label a row, over the track. |
| 8146 | 5 | `private String layoutKey()` _(in SectorScreen.LegBar)_ | Every figure and word the layout reads, in one string: laid out again only when it differs. |
| 8152 | 24 | `protected void layoutChildren()` _(in SectorScreen.LegBar)_ |  |

### HAULAGE (lines 8178-8322)

| line | len | member | says |
|---:|---:|---|---|
| 8181 | 34 | `List<Node> haulagePanels(FreightView.View v)` | Haulage: its fleet, its price, its shippers. |
| 8228 | 13 | `VBox fleetCard(String title, String info, String sub, double have, double need, double asked, String colour, String words, Stri...` | A fleet card: its words, a bar against what is needed, and the fact grid under. |
| 8248 | 14 | `VBox quoteCard(String title, String info, String sub, FreightView.Quote q, String floorIs, String targetIs)` | A division's price: its bar against the rule's floor and target where the model keeps them, and the three figures under it - FLOOR, TARGET, QUOTE - a dash for the one it does not keep, "estimated" until a month has st... |
| 8264 | 9 | `static VBox quoteTile(String name, String is, String figure)` | One of a quote's three figures: its name, the figure, what it is. |
| 8275 | 29 | `VBox shippersCard(FreightView.View v, java.util.function.ToDoubleFunction<FreightView.Shipper> part, double total)` | SHIPPERS BILLED: the shippers this division billed, largest first, with the total: the sectors, each a door to its operations, and the power plants' fuel (PFR1), which has no page. |
| 8306 | 16 | `private HBox shipperRow(FreightView.Shipper s, java.util.function.ToDoubleFunction<FreightView.Shipper> part, double widest)` | One shipper's row: its name (a door to its operations where it is a sector), its bar and its bill. |

### RAIL (lines 8323-8379)

| line | len | member | says |
|---:|---:|---|---|
| 8326 | 41 | `List<Node> railPanels(FreightView.View v)` | Rail: its wagon sets, its quote, its shippers. |

### PORTS (lines 8380-8452)

| line | len | member | says |
|---:|---:|---|---|
| 8383 | 21 | `List<Node> portsPanels(FreightView.View v)` | Ports: the berths by kind, and the shippers billed for handling. |
| 8416 | 3 | `static Object berthScope(FreightView.Berth b)` | The scope a berth kind's row is made in (KP2b): its kind, and another for a kind with no berth standing - its quote's second line says nothing, and a wrapped label that had words and is emptied keeps the wrapping widt... |
| 8421 | 31 | `HBox berthRow(FreightView.Berth b)` | One kind of berth: its name, the berths, the fill bar with its tonnes, and the handling quote. |

### THE SHELF (0.7.45) (lines 8453-8613)

| line | len | member | says |
|---:|---:|---|---|
| 8462 | 4 | **type** `record ShelfWords(boolean counted, double shelf, double floor, double cap, double clearing, boolean clearin...` | THE SHELF's words and figures, worked out without drawing them. |
| 8468 | 7 | `static String wayWords(double speed)` | A share of the way in words: "a sixth", "a quarter", "half". |
| 8476 | 60 | `ShelfWords shelfWords(Retail r)` |  |
| 8538 | 10 | `static String throttleCategory(SectorFlow.Plant plant)` | The Build category that relieves the thinnest of a plant's power, road and health (D13's rule, one plant), or null. |
| 8557 | 56 | `VBox shelfCard(Retail r)` | THE SHELF: what a basket costs, beside the baskets and what limited them. |

### WHAT IT CHARGES (0.7.45) (lines 8614-9057)

| line | len | member | says |
|---:|---:|---|---|
| 8620 | 1 | **type** `record ChargesWords(double floor, double ceiling, double charged, double target, String line, String served...` | WHAT IT CHARGES' words and figures, worked out without drawing them. |
| 8627 | 3 | `static String served(double served, double reach, double wanted)` | "Served nothing" when a month counted a reach or a want and served none of it; a reload counts none of the three until its month runs (they are the month's flows, not saved), and that is not a month that served nothing. |
| 8631 | 9 | `static ChargesWords chargesWords(Restaurants k)` |  |
| 8641 | 9 | `static ChargesWords chargesWords(LuxuryRetail l)` |  |
| 8652 | 15 | `VBox marginCard(ChargesWords w)` | WHAT IT CHARGES: the margin as a run from its floor to its ceiling, the target a dashed rule. |
| 8669 | 17 | `VBox everyLine(Sector sector)` | The old page, whole: Sector.operations() drawn as statement lines. |
| 8695 | 27 | `VBox flowCard(Sector sector, SectorFlow.Flow flow, boolean animate)` | The flow: the rows as the card has always printed them - what goes in, the plant with its ring and its six throttles, what comes out - so no figure is lost. |
| 8727 | 49 | `VBox inputsColumn(Sector sector, SectorFlow.Flow flow)` | WHAT GOES IN: each good bought - the city's part and the world's - and each service, by name. |
| 8778 | 9 | `static HBox rowHead(Node name, String info, String money)` | A row's head: its name (and its (i)), and its money at the right. |
| 8789 | 29 | `VBox inputRow(SectorFlow.In i, boolean counted)` | One good bought: its name, the city's part and the world's on a bar, the units and the share, the money; or a service, by name. |
| 8820 | 16 | `static String inputWords(SectorFlow.In i)` | A good bought, in words: "82,647 t · 7% from the city · on hand 3,478 vans". |
| 8838 | 4 | `static String units(double n, Good g)` | A count of a good in its unit, "under 1 van" for a fraction that would read "0 vans". |
| 8849 | 55 | `VBox plantCard(Sector sector, SectorFlow.Flow flow, boolean animate)` | THE PLANT: how many stand and are on site; a ring of the rate it runs at, sweeping up on a new month. |
| 8906 | 8 | `static HBox centred(Node n)` | A node centred in a row of its own. |
| 8916 | 17 | `VBox outputsColumn(SectorFlow.Flow flow)` | WHAT COMES OUT: each good made against what it could make - sold here, shipped, into stock, idled - its price and cost; and work billed. |
| 8935 | 41 | `private VBox outputRow(SectorFlow.Out o, SectorFlow.Flow flow)` | One good made: its name, price and money, its bar of where it went, and its words. |
| 8978 | 29 | `static String outputWords(SectorFlow.Out o, BuildCard.Note note)` | A good made, in words: "made 78,615 t of 203,400 · 32,018 here · 46,598 shipped"; a seller-priced one against the Build note's capacity. |
| 9009 | 9 | `static String coverWords(BuildCard.Note note)` | What a seller-priced good's capacity is, in the Build note's words. |
| 9020 | 6 | `static String railWords(BuildCard.Note note, boolean counted)` | The railway's work against its track, off Build's note (RAIL {the city's trade in tonnes, the network's capacity}); null for anyone else. |
| 9032 | 5 | `static HBox noteInLayers(String shown, String whole)` | A sector's note in two layers (0.7.21; Sector.Line.note(shown, whole)): the short line where statementNote() would put the paragraph, and the paragraph behind its (i). |
| 9039 | 5 | `static String moveColour(String tone)` | The colour of the list's KEPT move: SectorsView's tone, the name of the Palette area it is coloured from. |
| 9046 | 11 | `static String toneColour(Sector.Line.Tone tone)` | The palette colour a sector's line asked for, or none. |

