# PolicyScreen.java - 8,043 lines · 464 methods · 158 constants · interface

`ham/citybuildersim/ui/PolicyScreen.java` - generated 2026-12-15 by CodeMap; line numbers are as of that run.

> The Policy tab: every number the city sets for itself - the taxes, the
> wage floor, the price of money and the promises - each a dial with what
> it would do beside it, on a hub of four area cards and the levers that are
> biting, and the pages behind them, a picture a page. Since 0.7.109 (batch
> Z2) a fifth area and card, Zoning - the city's ground, its zones and the
> forest law - whose pages ZoningScreen draws, staged and applied through
> this screen's set and tray.
> 
> WHY THIS SHAPE (0.7.36). It was a 560 px statement column in a 1,270 px
> centre: a landing of four rows and a list of flags, and behind it thirteen
> pages, each a lever's figure in 20 px type, a paragraph, the ladder, and
> once moved a statement of what it would do - the paragraphs most of the
> screen. Jerus, on the screens not yet redone: "the others are still full
> of text and the design could be more intuitive and fun". Redrawn in
> Build's style (the project's spec-policy-0735.md): the hub's four AREA
> CARDS, each a door with its figure and a small picture, over WHAT IS
> BITING, a card a lever forcing someone's hand, and the decisions lately
> made; four areas with a chip each in the head and their pages as tabs;
> every page a picture first - the tax take as a bar, the payers ranked, the
> wage ladder against the floor, the rates on one line, the pension's cover
> beside a pensioner's month - and every dial a DIAL CARD (Levers.dialCard())
> with what it does beside it, before and after, following the thumb. Every
> paragraph is behind an (i); every old table behind "details".
> 
> EVERY "AFTER" IS THE MODEL'S (the spec's D2). A staged set goes through a
> detached copy of the city's policy (TaxPolicy.copy()) and its own setters,
> and each figure is the owner's read of the copy - PolicyPreview's tax take
> and THE BUDGET, EconomyManager's payroll lines, Unemployment's pool, the
> bank's own rule for its savers. The screen adds nothing up.
> 
> AND EVERY DIAL IS STILL A PROPOSAL UNTIL IT IS APPLIED (the spec's D4,
> unchanged): the taxes' and the schools' dials stage into the tray at the
> foot of the stage and one press applies them; the wage floor, the policy
> rate and the promises' dials keep an Apply on their own card, as since XR2
> (0.8.22) does each card of Money's currency page; the target
> and since 0.7.52 how strictly the rule holds it, the central bank's
> holdings and ceiling, the hand on the dial and the subsidies apply at
> once; and a page change throws the staged set away.
> 
> Split out of UserInterface on 2026-09-18. The shell reads which area and
> page are open (policyArea, policyPage) for the rail and the scroll memory,
> and other screens open a page by setting them and calling showPolicyMenu();
> the transit fare on Infrastructure, and since 0.7.48 the fund's
> withdrawal on Finances, are staged with ownLadder() and applied with
> applyFoot(), which is why they stay here. Every dial is drawn
> by one class, Ladder (0.7.6).

**Uses:** [Palette](Palette.md) (621), [Kept](Kept.md) (398), [ForeignAccounts](ForeignAccounts.md) (224), [TaxPolicy](TaxPolicy.md) (170), [Icons](Icons.md) (157), [PolicyPreview](PolicyPreview.md) (93), [DebtManager](DebtManager.md) (67), [FloorView](FloorView.md) (55), [PromisesFlow](PromisesFlow.md) (46), [Money](Money.md) (40), [Ladder](Ladder.md) (35), [CityNeeds](CityNeeds.md) (32), [BankRules](BankRules.md) (27), [LabourMarket](LabourMarket.md) (26), [Currency](Currency.md) (26), [Education](Education.md) (25), [EducationType](EducationType.md) (24), [Sector](Sector.md) (23), [ZoningScreen](ZoningScreen.md) (19), [EconomyManager](EconomyManager.md) (19), [Pieces](Pieces.md) (15), [WageBand](WageBand.md) (13), [HouseholdBalance](HouseholdBalance.md) (13), [CreditRules](CreditRules.md) (12), [TimeChart](TimeChart.md) (12), [ResearchScreen](ResearchScreen.md) (11), [DecisionLog](DecisionLog.md) (11), [CareType](CareType.md) (10), [Formats](Formats.md) (9), [HouseholdAccounts](HouseholdAccounts.md) (9)... and 43 more

**Used by (30):** [AlertsScreen](AlertsScreen.md), [BooksBench](BooksBench.md), [BorrowBench](BorrowBench.md), [CentralBankScreen](CentralBankScreen.md), [CentralDials](CentralDials.md), [CreditRulesPane](CreditRulesPane.md), [FinancesScreen](FinancesScreen.md), [FirstHourBench](FirstHourBench.md), [FoundingScreen](FoundingScreen.md), [Frame](Frame.md), [GovernmentPanel](GovernmentPanel.md), [GovernmentScreen](GovernmentScreen.md), [HoldingsRulesPane](HoldingsRulesPane.md), [InfrastructureScreen](InfrastructureScreen.md), [KeptBench](KeptBench.md), [LandScreen](LandScreen.md), [MoneyBench](MoneyBench.md), [OpeningBench](OpeningBench.md), [OpeningPolicies](OpeningPolicies.md), [PagePictures](PagePictures.md), [PanelBench](PanelBench.md), [PeopleScreen](PeopleScreen.md), [Pieces](Pieces.md), [PolicyBench](PolicyBench.md), [ResearchScreen](ResearchScreen.md), [SchoolingProbe](SchoolingProbe.md), [SummaryScreen](SummaryScreen.md), [TradeScreen](TradeScreen.md), [UserInterface](UserInterface.md), [ZoningScreen](ZoningScreen.md)

## Sections

| line | section |
|---:|---|
| 113 | POLICY (0.7.36; redrawn by UX23): THE FRAME |
| 557 | · the four figures |
| 640 | THE STAGED SET. |
| 789 | THE LADDER |
| 888 | · a sector's own rate (TXS1) |
| 940 | · the staged set, through a copy |
| 1068 | · the tray |
| 1153 | · a dial that keeps its own Apply |
| 1220 | · the screen's own pieces |
| 1471 | THE HUB (UX23, mockup 1; 0.7.36's four area cards and WHAT IS BITING until then) |
| 1535 | · · food: who ate less than a basket |
| 1546 | · · pensions: seniors a pension does not feed |
| 1558 | · · research: nobody at it |
| 1568 | · · the wage floor |
| 1579 | · · who is shut out: ONE row |
| 1594 | · · tuition |
| 1613 | · · the pension is mostly general revenue |
| 1621 | · · subsidies |
| 1631 | · · the rule and trust: ONE row |
| 1650 | · · the peg and the gold (XR2, the study's alerts) |
| 1672 | · · the money itself |
| 1680 | · · at the stops |
| 1695 | · · zoning (FW8) |
| 2037 | CREDIT (UX23, mockup 5): where the bank stands and the rule that binds it; each bank rule on a track (the law's knob,... |
| 2198 | · an area card (Zoning's and Research's own, no longer on the hub) |
| 2246 | · what is biting |
| 2277 | · · the wage floor |
| 2292 | · · who is shut out |
| 2303 | · · tuition |
| 2325 | · · pensions |
| 2334 | · · subsidies |
| 2348 | · · the price of money |
| 2367 | · · trust in the bank (0.7.45) |
| 2379 | · · the peg (XR2, the study's alerts) |
| 2409 | · · the money itself |
| 2417 | · · at the stops |
| 2438 | · · zoning (FW8) |
| 2460 | TAXES (0.7.36; THE FOUR TAXES until then) |
| 2496 | · THE PAGE: Policy › Taxes (UX23) |
| 2921 | · FUEL (0.7.103) |
| 2978 | · PORT DUES (FR4) |
| 3072 | · PROFIT, SALES, WAGE, PROPERTY |
| 3329 | · WHO PAYS (UX23) |
| 3337 | · DOCKED BESIDE THE PANEL (UX23, slice 18; mockups 3 and 6) |
| 3705 | WAGES - the floor |
| 3879 | THE LINE (UX23): one scale with its zones, its marks and a knob, drawn for Wages' floor and for each of Credit's bank... |
| 4134 | WAGES, redrawn for the panel (UX23, mockup 4), top to bottom: who the floor reaches first; the floor as a knob on one... |
| 4255 | · the floor's figures and their dates (WGB1, REV-WGB1) |
| 4595 | MONEY - the policy rate (its words and ladders; The dials draw it) |
| 4769 | · HOW STRICT (0.7.52): the dial beside the target - DebtManager's HOW STRICT |
| 4918 | · THE ANCHOR AND THE CURRENCY'S LEVEL (0.7.45) |
| 5014 | MONEY - the currency (XR2, 2026-10-22) |
| 5190 | · the pieces the currency page is built from |
| 5292 | · HOW THE D$ IS SET |
| 5481 | · THE PEG |
| 5716 | · THE BAND |
| 5811 | · THE GOLD STANDARD |
| 6001 | · WHO BUYS AT THE STRONG EDGE |
| 6055 | · WHAT THE DIAL AIMS AT |
| 6178 | · THE DIAL UNDER A PEG |
| 6259 | · BUY OR SELL THE D$ |
| 6295 | MONEY - the currency reform |
| 6338 | PROMISES, redrawn for the panel (UX23, mockups 6 and 19) |
| 6698 | PROMISES - the pension |
| 6905 | PROMISES - the out of work and the students (2026-09-11) |
| 6959 | PROMISES - food (0.7.45; the UI spec's 2.3 and D6) |
| 7178 | PROMISES - the clinic's price, and a premium (2026-09-19) |
| 7376 | PROMISES - the schools: the price of a place, who pays it, and the |
| 7916 | PROMISES - the standing subsidies |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 136 | `PolicyScreen.TAXES` | `"Taxes", WAGES = "Wages", CREDIT = "Credit", PROMISES = "Promises", RESEARCH ...` | The areas, by what kind of lever each is - Jerus picked the grouping: the taxes, the wage floor, the bank's rules (UX23's Credit, which took Money's Bank rules page), the promises and what the city's researchers have ... |
| 140 | `PolicyScreen.AREAS` | `{ TAXES, WAGES, CREDIT, PROMISES, RESEARCH }` | Policy ends with these five areas, in this order: the hub's tiles and the head's chips. |
| 143 | `PolicyScreen.AREA_ICONS` | `{ Icons.COIN, Icons.STAFF, Icons.SAFE, Icons.POPULATION, Icons.FLASK }` | ...and each one's icon: the coin, the staff, the safe, the people, the flask. |
| 151 | `PolicyScreen.OLD_DOORS` | `{ MONEY }` | The area that stays reachable only by its old doors, open(MONEY, page): Money's rate and reform landed on The dials with UX22, so their names open there (onTheDials); its one page left is the currency's anchor - the p... |
| 194 | `PolicyScreen.POLICY_HOME` | `"Taxes"` | The Taxes area's first page, its one page (UX23): where a door to the taxes lands, and the page the shell resets to. |
| 202 | `PolicyScreen.POLICY_TAX_PAGES` | `{ POLICY_HOME, "Who pays", "Fuel duty", "Port dues", "Capital gains" }` | Taxes' pages (UX23): the one page, Policy > Taxes, and the four it opens from its rows and its take: who pays (the four taxes on one list, by a switch), the fuel duty, the port dues and the capital gains. |
| 204 | `PolicyScreen.FLOOR_PAGE` | `"The floor"` | Wages' page (UX23): the floor, redrawn for the panel. |
| 219 | `PolicyScreen.POLICY_WAGE_PAGES` | `{ FLOOR_PAGE }` |  |
| 221 | `PolicyScreen.CURRENCY_PAGE` | `"The currency"` | Money's middle page (XR2): how the D$ is held - its regime, the peg or the band, who pays at the strong edge, what the dial aims at. |
| 223 | `PolicyScreen.POLICY_MONEY_PAGES` | `{ CURRENCY_PAGE }` | Money's one page left (UX23 after UX22): the policy rate and the currency reform are set on The dials, and open() sends their names there (onTheDials). |
| 225 | `PolicyScreen.RATE_PAGE` | `"The policy rate", REFORM_PAGE = "Currency reform"` | The names of Money's two pages that left for The dials: their old doors land on its rows. |
| 227 | `PolicyScreen.BANK_RULES_PAGE` | `"Bank rules"` | Credit's page (UX23): the bank's rules, the central bank's rules for its holdings and the rules for lending to households, moved from Money's Bank rules page; a later slice redraws it. |
| 228 | `PolicyScreen.POLICY_CREDIT_PAGES` | `{ BANK_RULES_PAGE }` |  |
| 230 | `PolicyScreen.PROMISES_HOME` | `"Promises"` | Promises (UX23): the one page, Policy > Promises, a list by whom and the flow of its money; the six sub-pages are today's six pages, each opened from a row (or a node of the flow). |
| 231 | `PolicyScreen.POLICY_PROMISE_PAGES` | `{ PROMISES_HOME, "Pensions", "Out of work", "Food", "Health", "Schools", "Sub...` |  |
| 234 | `PolicyScreen.TAX_ICONS` | `{ Icons.COIN, Icons.POPULATION, Icons.ofTax("fuel"), Icons.ofTax("port"), Ico...` | Each page's icon on its tab, in the pages' order (the crane for the port dues, FR4). |
| 236 | `PolicyScreen.WAGE_ICONS` | `{ Icons.STAFF }` | ...Wages' floor (the qualification ladder moved to Services > Education > After school, UX20). |
| 238 | `PolicyScreen.MONEY_ICONS` | `{ Icons.EXCHANGE }` | ...Money's one page: the two arrows for the currency (XR2). |
| 240 | `PolicyScreen.CREDIT_ICONS` | `{ Icons.BANK }` | ...Credit's one page: the bank. |
| 242 | `PolicyScreen.PROMISE_ICONS` | `{ Icons.POPULATION, Icons.CANE, Icons.STAFF, Icons.FOOD, Icons.HEALTH, Icons....` | ...and the promises': the people for the list, the cane, the briefcase, food, health, the schoolhouse and the sector icon for the subsidies (the page's own list, then each row's). |
| 251 | `PolicyScreen.FRAME_CHROME` | `200` | How much of the stage the fixed frame takes above the page's scroller - the head, the tabs and the four figures - until it is laid out and its own height read. |
| 254 | `PolicyScreen.STAGE_REST` | `36` | What the menu spends around the frame and the page: its padding over and under them and the gap between, and four pixels of slack (BankScreen's, for the same frame). |
| 257 | `PolicyScreen.TRAY_CHROME` | `90` | How tall the staged tray is taken to be until it is laid out. |
| 260 | `PolicyScreen.PAGE_LEAST` | `100` | The least height the page keeps over the tray, a few lines: at the smallest window, 1280 x 720, a tray of many changes needs the rest, with its fold open in the panel or stacked laid wide (REV-TXS1-B: at 220 px Apply ... |
| 297 | `PolicyScreen.SCREEN` | `"showPolicyMenu"` | The window's name for this tab while it is on show (UserInterface.currentScreen). |
| 510 | `PolicyScreen.BOUND_TO_FRAME` | `"policy.frame", BOUND_TO_SCROLLER = "policy.scroller", TRAY_NODE = "policy.tr...` | The keys in a kept scroller's properties for the frame its height is bound to, the tray on show and its height, and in a kept page's for the scroller its width is bound to (frameOver()). |
| 514 | `PolicyScreen.NO_TRAY` | `new Object()` | Stands in the scroller's properties for "no tray" (a properties map takes no null). |
| 517 | `PolicyScreen.LEAD_INFO` | `"Every number the city sets for itself, and what each one is doing this month...` | The tab's (i): the landing's lead, and the banner's line that every dial is a proposal (P1). |
| 741 | `PolicyScreen.INCOME_TAXES` | `{ "profit", "sales", "wage" }` | The three income taxes' names in their keys, profit · sales · wage. |
| 815 | `PolicyScreen.STEP_INCOME` | `.0025` | A quarter of a point - every rate that moves off the income tax. |
| 818 | `PolicyScreen.STEP_PROPERTY` | `.0005` | A twentieth of a point - property, where a quarter is a quarter of the tax. |
| 821 | `PolicyScreen.EVERY_TAX` | `"income"` | The staged key of "Every tax at once" on the Everything page - the one city rate's key, which is what that rate became in 0.7.4. |
| 1041 | `PolicyScreen.BUDGET_INFO` | `"Last month's surplus or deficit, and what it would be with this change: ever...` | THE BUDGET's (i). |
| 1050 | `PolicyScreen.SUBSIDY` | `"subsidy:"` |  |
| 1071 | `PolicyScreen.TRAY_INFO` | `"Everything staged on this page, applied together by one press.THE BUDGET is ...` | P20, the tray's (i). |
| 1407 | `PolicyScreen.SPLIT_OF` | `"policy.split"` | The key in a node's properties for the box and share its width is bound to (split()). |
| 1488 | `PolicyScreen.BANK` | `"Bank", BUILD = "Build"` | The doors that are not Policy's: the central bank's dials (Bank › Central bank › The dials), and a category of Build. |
| 1514 | `PolicyScreen.DIALS_WORDS` | `"The dials · Bank"` | The rule's and trust's one row's button: the central bank's page, said to be another tab in its words. |
| 1851 | `PolicyScreen.MOVED_RATE` | `new Door(BANK, CentralDials.RATE), MOVED_ZONING = new Door(ZONING, ZoningScre...` | The hub's two links for the line that says where Money and Zoning went: The dials on Bank (UX22), and the Land office's Zoning (UX21; open() sends Zoning's names there). |
| 1993 | `PolicyScreen.RECENT_DECISIONS` | `3` | How many of the latest decisions the hub lists. |
| 2044 | `PolicyScreen.ON_THE_BANK` | `{ BankRules.Dial.CAPITAL_MINIMUM, BankRules.Dial.COUNTERCYCLICAL, BankRules.D...` | The bank rules drawn on a track, in the order the page shows them: the bank's own (LE1's large-exposure limit among them: the most one borrower group may owe against the bank's capital), then the window's (the page's ... |
| 2046 | `PolicyScreen.THE_WINDOW` | `{ BankRules.Dial.WINDOW_SPREAD, BankRules.Dial.WINDOW_LIMIT }` |  |
| 2048 | `PolicyScreen.ON_BORROWERS` | `{ BankRules.Dial.MORTGAGE_DTI, BankRules.Dial.MORTGAGE_LTC, BankRules.Dial.BU...` | ...and the rules that bear on borrowers, which are BankRules' too: the mortgage's debt to income and loan to cost, and business credit. |
| 2051 | `PolicyScreen.TICK_BANK` | `Palette.GOOD, TICK_TARGET = Palette.TEXT_MUTED` | The colours of a track's ticks: the bank today, and its own target. |
| 2178 | `PolicyScreen.NOTHING_BINDING_INFO` | `"Nothing is binding.Every lever has room to move, no sector is shut " + "out ...` | P2: what the hub says when nothing is binding. |
| 2211 | `PolicyScreen.TAX_RAMP` | `{ Palette.MONEY_DARK, Palette.MONEY, Palette.MONEY_LIGHT, Palette.RAMP_REST }` | The money ramp the four taxes are drawn in, profit to property (the spec's 3.1): darker to lighter, then the rest. |
| 2220 | `PolicyScreen.TAX_NAMES` | `{ "Profit", "Sales", "Wage", "Property" }` | The four taxes by name, profit to property: their cards, the bar's parts and their pages. |
| 2483 | `PolicyScreen.CAVEAT` | `"Nothing here knows that the new rate changes what anybody does next month - ...` | What every preview on the tab owes the player, in one sentence (P21, the one every preview ended with until 0.7.36): behind each card's (i), once. |
| 2487 | `PolicyScreen.CAVEAT_LINE` | `"Struck on this month's books; behaviour is not projected."` | The caveat's line on a card. |
| 2499 | `PolicyScreen.WHO_PAYS_PAGE` | `"Who pays", FUEL_PAGE = "Fuel duty", GAINS_PAGE = "Capital gains"` | The Taxes area's sub-pages, each a door from the page: who pays, the fuel duty and the capital gains (the port dues' is PORT_DUES_PAGE). |
| 2502 | `PolicyScreen.TOGETHER` | `"taxes:together"` | What is kept open on Taxes while the game runs (openLines): the together row's card, with its dial, open under the row. |
| 2505 | `PolicyScreen.TAX_ROW_OF` | `"policy.tax.row", TAX_ROW_OPEN = "policy.tax.row.open", TAX_ROW_WORDS = "poli...` | The keys in a tax row's nodes' properties (the bench reads and presses by them): the row's tax, and on it the open mark, the words, the reading, the steps' sign and the door to who pays. |
| 2509 | `PolicyScreen.TOGETHER_ROW` | `"together"` | The together row's name in those properties and in the bench. |
| 2512 | `PolicyScreen.MIN_BAR_SHARE` | `.02` | The smallest share of its scale a bar is drawn at: a part under it would be a stub the eye takes for a fault, so it is not drawn and its figure says what it is. |
| 2515 | `PolicyScreen.PANEL_DIAL` | `400` | How wide a dial is drawn in the panel, its effects stacked under it (the panel is Frame.PANEL_WIDTH wide, less the frame's room and a card's). |
| 2518 | `PolicyScreen.WHO_ICONS` | `{ Icons.ofTax("profit"), Icons.ofTax("sales"), Icons.ofTax("wage"), Icons.ofT...` | The four taxes' icons, profit to property (Icons.ofTax). |
| 2647 | `PolicyScreen.TAKE_INFO` | `"Last month, by tax.Each has a rate of its own, and three of the four a " + "...` | The take's (i). |
| 2652 | `PolicyScreen.TAX_READING` | `88` | The room a row's rate reading has ("three rates" and "100.00%" fit in it), so the steppers of the rows stand under each other. |
| 2655 | `PolicyScreen.TAX_DOOR` | `104` | The width of a row's door to who pays ("By pay band ›" fits in it), so the steppers of the rows stand under each other. |
| 2916 | `PolicyScreen.EVERY_TAX_INFO` | `"Moves all three rates to one number.A sector or wage band you've set apart "...` | P5: every tax at once, its (i). |
| 2924 | `PolicyScreen.FUEL_DUTY` | `"fuelDuty"` | The staged key of the fuel duty dial (0.7.103, batch P4; Jerus's A7). |
| 2927 | `PolicyScreen.FUEL_DUTY_STEP` | `.00001` | One step of the fuel duty's ladder: a cent a litre at founding prices, in thousands. |
| 2930 | `PolicyScreen.FUEL_INFO` | `"A duty a litre on the petrol the drivers buy at the pump, paid to the treasu...` | The fuel duty's (i). |
| 2937 | `PolicyScreen.FUEL_CAVEAT` | `"Struck on last month's litres at the pump: the owners who would take the bus...` | The fuel duty's caveat, whole. |
| 2981 | `PolicyScreen.PORT_DUES_PAGE` | `"Port dues"` | The Taxes area's page of the port dues dial (FR4; the dial and its collection are FR3's, TaxPolicy.getPortDues() and sectors.PortDivision). |
| 2984 | `PolicyScreen.PORT_DUES` | `"portDues"` | The staged key of the port dues dial (FR4). |
| 2987 | `PolicyScreen.PORT_DUES_STEP` | `TaxPolicy.MAX_PORT_DUES / 40` | One step of the port dues' ladder: a fortieth of the dial's top, so the default (1) and the top are both on a step. |
| 3001 | `PolicyScreen.PORT_DUES_CAVEAT` | `"Struck on last month's tonnes across the berths.The handling charge carries ...` | The port dues' caveat, whole. |
| 3055 | `PolicyScreen.PROPERTY_NOT` | `"Property is not on this dial: it is charged on value rather than on income, ...` | P6. |
| 3075 | `PolicyScreen.PROFIT_INFO` | `"Charged on what each sector earned before tax.A sector that lost money " + "...` | P8, the profit tax's head. |
| 3080 | `PolicyScreen.LOSS_INFO` | `"A sector that lost money paid no profit tax at all, which is why the " + "fi...` | P4. |
| 3084 | `PolicyScreen.SALES_INFO` | `"Charged on VALUE ADDED - what a sector sells, less the tax it already " + "p...` | P10, the sales tax's head. |
| 3090 | `PolicyScreen.WAGE_INFO` | `"Taken off every payroll in the city before the household sees it.The " + "jo...` | P12, the wage tax's head. |
| 3095 | `PolicyScreen.PROPERTY_INFO` | `"Charged on what land and buildings are assessed at, whether or not the " + "...` | P14, the property tax's head. |
| 3100 | `PolicyScreen.PROPERTY_STEP_INFO` | `"A twentieth of a point a step rather than the quarter the other three " + "g...` | P15. |
| 3105 | `PolicyScreen.REFUND_INFO` | `"\"In refund\" means a sector's credits on what it bought exceed the tax " + ...` | P11. |
| 3111 | `PolicyScreen.ROLL_INFO` | `"The power and water plants are the city's own and exempt.Raising what " + "l...` | P16. |
| 3116 | `PolicyScreen.SALES_SCALED` | `"Scaled, not recomputed: each sector's net remittance moves by the ratio of i...` | The sales tax's preview, scaled (the spec's D11, B6). |
| 3143 | `PolicyScreen.OFFSET_INFO` | `"The dial reads the rate a row pays; what it keeps is a move in POINTS off th...` | P9, the offsets' note. |
| 3219 | `PolicyScreen.BANK_INFO` | `"The commercial bank's profit is taxed at Retail's rate - a Commercial Bank i...` | The bank's line (B5, D12). |
| 3343 | `PolicyScreen.WHO_DOCK` | `"policy-who-pays", PROMISE_DOCK = "policy-promise-"` | The dock's page keys (PageDock.show: the Kept scopes of its cards are keyed by it): Who pays', and a promise's by its name. |
| 3346 | `PolicyScreen.DOCK_DIAL` | `PageDock.WIDTH - 72` | The dock's usable width for a dial: the dock less a card's padding and the room beside it (PANEL_DIAL's is the panel's). |
| 3349 | `PolicyScreen.DOCK_GROUND` | `"-fx-padding: 12; -fx-background-color: " + Palette.PANEL + "; -fx-background...` | The ground of a docked page's cards (PanelPieces.dockCard's look): a page's loose heads and lines stand inside it, not at the dock's edge over the map. |
| 3590 | `PolicyScreen.OPENED_CARD_ROOM` | `new javafx.geometry.Insets(2, 0, 8, 34)` | The room round a card opened in place under its row (a payer's move, a kind of school's price): one object (KP2b), set where it is not that already (Pieces.vMargin), since setMargin asks the box for a layout whatever ... |
| 3593 | `PolicyScreen.OPENED_CARD_ROOM_DOCKED` | `new javafx.geometry.Insets(2, 0, 8, 0)` | ...docked beside the panel (slice 18) it has no indent: the dock is no wider than the panel's card, and the dial is laid for the room inside the list's card. |
| 3649 | `PolicyScreen.FARMLAND_INFO` | `"A field is worth what a developer would pay for it and grows what a " + "far...` | P17. |
| 3656 | `PolicyScreen.FARMLAND_CAVEAT` | `"Exact against today's land price.What it actually decides is whether " + "th...` | P19. |
| 3747 | `PolicyScreen.FLOOR_INFO` | `"The least any job may pay.The ladder rests on the going rate - what an unski...` | P22, the floor's (i). |
| 3756 | `PolicyScreen.PINNED_WORDS` | `"At least one skill level is oversupplied AND cannot get any cheaper, so " + ...` | P23, three forms (WG1): a band pinned with people spare AND paid the floor itself - the binding minimum wage. |
| 3761 | `PolicyScreen.PINNED_ABOVE_WORDS` | `"At least one skill level is oversupplied and paid as little as the market " ...` | ...a band pinned with people spare at the market's own bottom, above the floor: the floor is under them. |
| 3765 | `PolicyScreen.FREE_WORDS` | `"No skill level is pinned against the floor, so the labour market is " + "cle...` | ...no band pinned and nobody paid the floor. |
| 3802 | `PolicyScreen.FLOOR_CAVEAT_SHORT` | `"Next month: the pay the floor guarantees.In about a year: where wages settle."` | The line under the floor's effects (WGB1: it said only the year's, and the year's alone was counted). |
| 3805 | `PolicyScreen.FLOOR_CAVEAT` | `"Next month: a wage under the floor as staged is paid at least the floor from...` | P24; WGB1 the next month's hold. |
| 3815 | `PolicyScreen.FLOOR_DIAL_SHARE` | `.45` | The dial's column takes this share of the page beside the gauges' column. |
| 3818 | `PolicyScreen.FLOOR_DIAL_LEAST` | `450` | The dial's column is not let shrink under this: its 380 px dial, or its Apply bar (240 px and 170 and the gap between), and the card's padding. |
| 3821 | `PolicyScreen.ABOVE_GOING_NOTE` | `"What a floor above the going rate cost, measured: raising it 20% at month 24...` | What the study measured of a floor over the going rate, said under the dial while the floor it shows is over it. |
| 3826 | `PolicyScreen.GOING_INFO` | `"The floor against the going rate: what an unskilled post pays where there ar...` | The gauge against the going rate, behind its (i): what the three zones are, from FloorView's constants. |
| 3832 | `PolicyScreen.ZONE_NEVER_WORDS` | `"under " + pct0(FloorView.NEVER_UNDER) + ": never binds(the market alone stop...` | The first zone of the gauge against the going rate, named under it. |
| 3835 | `PolicyScreen.ZONE_GLUT_WORDS` | `pct0(FloorView.NEVER_UNDER).replace("%", "") + "–" + pct0(FloorView.ALWAYS_OV...` | ...the second. |
| 3838 | `PolicyScreen.ZONE_ALWAYS_WORDS` | `"over " + pct0(FloorView.ALWAYS_OVER) + ": binds even when hands are short"` | ...the third. |
| 3841 | `PolicyScreen.AVERAGE_INFO` | `"The floor over the average wage, the way minimum wages are compared across n...` | The gauge against the average wage, behind its (i). |
| 3846 | `PolicyScreen.JOB_PAYS_INFO` | `"A person working full time at the floor: what the payslip leaves of it, set ...` | The card of what a full-time floor job pays for, behind its (i). |
| 3850 | `PolicyScreen.COVER_WORDS` | `"Under 100% such workers share a home."` | ...the sentence under the cover figure. |
| 3853 | `PolicyScreen.NEAR_INFO` | `"The posts filled that pay the floor itself, and those that pay a little over...` | The card of who is near the floor, behind its (i). |
| 3857 | `PolicyScreen.TIE_INFO` | `"What the floor keeps pace with.Prices: the founding figure lifted by the cos...` | The card that ties the floor, behind its (i). |
| 3862 | `PolicyScreen.FLOOR_TIE` | `"floor:tie"` | The key a staged choice of the floor's tie is kept under until its Apply. |
| 3865 | `PolicyScreen.GAUGE_PX` | `400` | The width a gauge is taken to be when its tick names are kept apart: the narrowest it is in a page of a laptop's width. |
| 3868 | `PolicyScreen.NAME_CHAR_PX` | `5.5` | The width of a tick's name per letter at the caption size. |
| 3871 | `PolicyScreen.NAME_GAP_PX` | `8` | The room left between two tick names under a gauge. |
| 3874 | `PolicyScreen.WALK_SHOWN` | `.01` | A wage's walk is marked on the ladder only when its target is this share of the wage away: nearer is the width of the bar's own end. |
| 3877 | `PolicyScreen.FORMAT` | `Formats.INSTANCE` | The formats that write a number that may not be one as a dash. |
| 3884 | `PolicyScreen.LINE_ROOM` | `1.12` | How much room the wage line keeps past its furthest mark, as a multiple of it: the marks stay in the line whatever floor is staged, and a floor past it is held at its end. |
| 3890 | `PolicyScreen.LINE_NAME_GAP` | `6` | How far a line's names sit from each other along the line before one goes a row down, in pixels, and how many rows of names a line holds at most (WGB1: four, from three, so the wage line's four wages that a young city... |
| 3891 | `PolicyScreen.LINE_ROWS` | `4` |  |
| 3910 | `PolicyScreen.Line.INSET` | `Ladder.Marks.INSET` | Half the slider's thumb, as Ladder's marks take it: the scale starts and ends this far in. |
| 3911 | `PolicyScreen.Line.ROW` | `13, BAND = 12, KNOB = 18` |  |
| 4141 | `PolicyScreen.LINE_NEVER` | `"never binds", LINE_GLUT = "binds in a glut", LINE_ALWAYS = "binds when hands...` | The three zones' names on the wage line, as the going-rate gauge named them. |
| 4258 | `PolicyScreen.SET` | `" set", FROM_NEXT_MONTH = " from next month"` | A date on a floor figure: the setting, and the floor the month strikes from it. |
| 4261 | `PolicyScreen.PAID_TITLE` | `FloorView.PAID_LIMIT.toUpperCase(java.util.Locale.ROOT)` | The title over the count (REV-WGB1: it said PAID THE FLOOR, and counts those paid under it): FloorView.PAID_LIMIT, as the sentence under the knob says it. |
| 4618 | `PolicyScreen.TARGET_STEP` | `.005` | One step of the target's ladder (0.7.4): half a point. |
| 4621 | `PolicyScreen.HOLDINGS_STEP` | `.10` | One step of the holdings' ladder (0.7.6): ten points of the term paper, the chips' own spacing. |
| 4624 | `PolicyScreen.CEILING_STEP` | `1` | One step of the ceiling's ladder (0.7.6): a month of revenue, the unit the chips are in. |
| 4650 | `PolicyScreen.REAL_INFO` | `"The currency follows this one: a dial under the inflation people expect is a...` | P28's second half: the real differential - against the inflation people expect since 0.7.42 (the UI spec's B9). |
| 4656 | `PolicyScreen.REAL_DIAL_INFO` | `"The dial less the inflation people expect: what saving at the dial earns " +...` | The dial's own real rate (0.7.45): REAL_INFO's first half, for the dial alone. |
| 4723 | `PolicyScreen.HAND_INFO` | `"Jerus's autopilot: the rule can hold the dial.Every month, before anything i...` | P32. |
| 4727 | `PolicyScreen.REPRICE_INFO` | `"This does not reprice a single bond the city has already sold - every " + "c...` | P34: the dial card's caveat. |
| 4830 | `PolicyScreen.QE_LINE` | `"Buys term paper only: it reaches prices through what people own and through ...` | How QE reaches prices, in one plain line on the holdings card (0.7.45; the UI spec's D20). |
| 4902 | `PolicyScreen.CEILING_INFO` | `String.format("When the treasury runs dry the central bank advances the gap i...` | P36. |
| 4929 | `PolicyScreen.ANCHOR_INFO` | `"What people expect prices to do decides what they do next.Wages are asked " ...` | THE ANCHOR's (i): Expectations, in a player's words. |
| 5046 | `PolicyScreen.XR_REGIME` | `"xr:regime", XR_PAYER = "xr:payer", XR_AIM = "xr:aim", XR_PEG = "xr:peg", XR_...` | The staged keys of the currency page: the regime, who pays at the strong edge and what the dial aims at by ordinal; the peg; the band's centre, slope and width; the spread over the anchor's rate under a peg; the money... |
| 5051 | `PolicyScreen.PEG_STEP` | `.01` | One step of the peg's chips: a hundredth of the peg, up to devalue and down to revalue. |
| 5054 | `PolicyScreen.MINT_STEP` | `.01` | One step of the mint price, D$ an ounce: a hundredth of it, up to devalue and down to revalue. |
| 5057 | `PolicyScreen.CENTRE_STEP` | `.01` | One step of the band's centre: a hundredth of it. |
| 5060 | `PolicyScreen.SLOPE_STEP` | `.005, WIDTH_STEP =.005` | One step of the band's slope and of its width: half a point. |
| 5063 | `PolicyScreen.SPREAD_STEP` | `.0025` | One step of the spread over the US's rate: a quarter of a point. |
| 5066 | `PolicyScreen.CURRENCY_CHART_MONTHS` | `60` | The months the currency page's charts show: five years. |
| 5069 | `PolicyScreen.COVER_CHART_TOP` | `12` | The most months of import cover the vault's chart draws: a year. |
| 5072 | `PolicyScreen.DEAL_SHARE` | `.01` | The size of a deal the BUY OR SELL card weighs, a share of a year's output. |
| 6353 | `PolicyScreen.BY_WHOM` | `"By whom", THE_MONEY = "The money"` | The switch's two views, and their icons. |
| 6354 | `PolicyScreen.PROMISE_VIEWS` | `{ BY_WHOM, THE_MONEY }` |  |
| 6355 | `PolicyScreen.PROMISE_VIEW_ICONS` | `{ Icons.POPULATION, Icons.COIN }` |  |
| 6361 | `PolicyScreen.WHOM_OF` | `"policy.whom"` | The key in a row's properties for the promise it is, in PromisesFlow's words (the bench reads the order drawn). |
| 6364 | `PolicyScreen.WHOM_OPEN` | `"policy.whom.open"` | ...and on the row whose page is open beside the panel (slice 18), true. |
| 6617 | `PolicyScreen.PAYSLIP_INFO` | `"What a full payslip loses at the wage rate: the wage tax, and the pension co...` | The payslip card's (i). |
| 6661 | `PolicyScreen.MONEY_FLOW_INFO` | `"Left, where the money for each promise came from: the treasury's general rev...` | The flow's (i). |
| 6721 | `PolicyScreen.COVER_INFO` | `"The rest is general revenue - the same pot the schools and the hospitals " +...` | P41 and P47. |
| 6808 | `PolicyScreen.NO_PAYROLL` | `"No wage is paid here yet, so there is no payroll to count these on."` | payrollBasis() with no wage paid. |
| 6922 | `PolicyScreen.EI_INFO` | `"EI only pays the first twelve months, so a long bust costs less in EI than "...` | P57. |
| 7163 | `PolicyScreen.EI_NOW_INFO` | `"That is today's claimants at today's cheque, what the treasury pays at the t...` | The EI dial's "now", said whole: against the books the cover and the list print. |
| 7421 | `PolicyScreen.EVERY_SCHOOL` | `"tuitionScale"` | The staged key of "Every school at once" on the Schools page - the one tuition scale's key, which is what that scale became in 0.7.6. |
| 7424 | `PolicyScreen.TUITION_STEP` | `.05` | One step of every price-of-a-place ladder: a twentieth of the founding table. |
| 7464 | `PolicyScreen.SHARE_INFO` | `"The city's share of every course fee.Households pay the rest out of a " + "m...` | P48. |
| 7471 | `PolicyScreen.BURDEN_INFO` | `String.format("At %.0f%% of a month's wage nobody enrols at all: a red bar is...` | P49. |
| 7477 | `PolicyScreen.PRICE_INFO` | `"The founding tuition table times this, before the city's share comes off." +...` | P50. |
| 7485 | `PolicyScreen.SCHOOL_CAVEAT` | `"Against the courses being taken now, each kind's students at its own " + "pr...` | P51/P52: the schools' preview caveat. |
| 7880 | `PolicyScreen.LOAN_INFO` | `"Charged on a graduate's balance while they repay it, and on nothing while " ...` | P55. |
| 7886 | `PolicyScreen.LOAN_CAVEAT` | `"Against the balances the graduates owe today.The instalment itself does " + ...` | P56. |
| 7931 | `PolicyScreen.SUBSIDY_INFO` | `"A protected sector is topped up to break-even every month it loses money, " ...` | P69. |

## Fields (state)

| line | field | says |
|---:|---|---|
| 86 | `private final UserInterface ui` | The window this screen draws into: its game, its root, its clearMenu(). |
| 89 | `final ZoningScreen zoning` | The Zoning area's pages (0.7.109, batch Z2): drawn there, staged and applied through this screen's set and tray. |
| 92 | `final ResearchScreen research` | The Research area's pages (R5): drawn there from this screen's pool, under this screen's four figures and tray. |
| 101 | `final Kept.Pool pool` | The nodes this screen made at its last draw, handed back to it at the next - zoning's pages too, which draw from it (KP6; study UP4, docs/studies/spec-screens-in-place.md). |
| 192 | `String policyArea` | The area open, one of AREAS, or null for the hub. |
| 195 | `String policyPage` |  |
| 245 | `final Set<String> openLines` | What the player has opened - a fold, a payer's own dial, the folded zero payers - by key, so a redraw on the clock leaves it open (Land's rule: kept while the game runs, not saved; the spec's D15). |
| 248 | `private javafx.scene.control.ScrollPane body` | The page's scroller. |
| 656 | `final java.util.LinkedHashMap<String, Double> policyStaged` |  |
| 660 | `private final java.util.HashMap<String, Integer> stagedIn` | The money's epoch each staged value was worked out in (REV-CUR1 delta 4): written with it by stage(), and asked at every Apply (stagedCurrent()). |
| 668 | `final java.util.LinkedHashMap<String, Lever> stagedLevers` | Every lever a staged key was registered by, kept while the key stays staged (TXS1-B). |
| 679 | `final java.util.LinkedHashMap<String, Lever> policyLevers` | Every dial DRAWN this pass, by key. |
| 3332 | `String whoTax` | The tax Who pays shows, one of TAX_NAMES: set by the door that opens the page (homeOf's third word, a part of the take, the refund's button) and by the switch. |
| 3352 | `private boolean docking` | Whether a card of the dock is being drawn: the widgets a page lays for the panel's width are laid for the dock's. |
| 3913 | `private double min, max` |  |
| 3914 | `private List<Zone> zones` |  |
| 3915 | `private List<Mark> marks` |  |
| 3916 | `private String knobName` |  |
| 3917 | `private boolean amber` |  |
| 3918 | `private final List<Region> zoneBars` |  |
| 3919 | `private final List<Label> zoneNames` |  |
| 3921 | `private final List<Tooltip> tips` | Each tick's tooltip, null where its name is drawn. |
| 3923 | `private final List<Tooltip> zoneTips` | Each zone's tooltip, null where its name is drawn (REV-WGB1: a zone too narrow for its name gives it to the tooltip, never cut). |
| 3924 | `private Region knobDot, band` |  |
| 3925 | `private Label knobLabel` |  |
| 6358 | `String promisesView` | The view the page shows: kept while the game runs, so the clock's redraw leaves it as the player chose it. |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 83 | 7961 | **type** `final class PolicyScreen` | The Policy tab: every number the city sets for itself - the taxes, the wage floor, the price of money and the promises - each a dial with what it would do beside it, on a hub of four area cards and the levers that are... |
| 94 | 5 | `PolicyScreen(UserInterface ui)` |  |
| 104 | 3 | `void forget()` | Every node is made new at the next draw: another city opened (UserInterface.anotherCity()). |
| 109 | 3 | `void leaveCity()` | Another city opened (UserInterface.leaveTheLastCity()): nothing is staged. |

### POLICY (0.7.36; redrawn by UX23): THE FRAME (lines 113-556)

| line | len | member | says |
|---:|---:|---|---|
| 154 | 3 | `static boolean onTheDials(String area, String page)` | Whether an old door names Money's policy rate or its reform (or Money with no page), which are set on The dials now (UX22): open() lands there. |
| 159 | 3 | `static String dialsRow(String page)` | ...and the row of The dials it lands on: the reform's, or the rate's. |
| 170 | 20 | `static String[] homeOf(String area, String page)` | Where a thing that has moved now lives: the area and page an old door's names stand for (UX23's moves, docs/studies/ux19/d/moves.md). |
| 207 | 3 | `boolean redrawn()` | Whether the page open is drawn in the panel (UX23): Taxes, Wages, Credit, Promises and Research are; Money's and Zoning's pages are old doors. |
| 212 | 1 | `boolean oldDoorPage()` | Whether the page open is an old door's (UX23), drawn in the wide sheet: Money's and Zoning's pages. |
| 215 | 3 | `static boolean oldDoorPage(String area, String page)` | ...and any area and page, by the name they are reached by (homeOf's answer). |
| 263 | 4 | `static boolean firstPage(String area, String page)` | Whether a page is its area's own page, the one its tile opens, in an area of {@link #AREAS} (UX23): the path line ends at the area ("Policy › Wages"), as an area is one page now; a sub-page ("Policy › Taxes › Who pays... |
| 269 | 12 | `static String[] pagesOf(String area)` | The pages of an area, in their tabs' order. |
| 283 | 12 | `static String[] iconsOf(String area)` | ...and their icons. |
| 304 | 4 | `void showPolicyMenu()` | The tab's entry point: the hub, or the area and page open. |
| 315 | 85 | `void drawPage()` | The page itself, put in the window through setPage(): what keepMenu runs as a kept draw from the pool, and what KeptBench runs kept and built new for KeptCheck - the hub, or the area and page `policyArea` and `policyP... |
| 402 | 7 | `void openHub()` | The hub, at its top. |
| 411 | 24 | `void open(String area, String page)` | An area, on its first page or the one named, at its top (every door on this tab, and the shell's). |
| 440 | 3 | `static boolean onTheRates(String area, String page)` | Whether a page is one of a tax's two places, Taxes or Who pays (TXS1-B): a move goes with the player between them, by a row's door, the dock's × or a tab, since the tray names it on either (REV-TXS1-B: "By sector ›" c... |
| 445 | 1 | `void openArea(String area)` | An area's first page: a chip in the head. |
| 448 | 1 | `void openPage(String page)` | A page of the open area: a tab. |
| 455 | 3 | `private void toTop()` | The page on show scrolled to its top (KP6): a door or a chip draws its page from the top, and another page is a scope of its own with a scroller of its own, which opens there; but the page a door names may be the one ... |
| 464 | 44 | `private void frameOver(VBox frame, VBox page, Region tray)` | The fixed frame over a scrolling page and, when one is given, the tray under it: the page as tall as what is left between them (BankScreen's frame, with a foot). |
| 524 | 21 | `static String areaInfo(String area)` | Each area's (i): what it holds (the landing's row blurbs until 0.7.36). |
| 551 | 5 | `HBox head()` | The head: "Policy" with the money blue's swatch and nothing at its right on the hub - the tiles are the way in (UX23) - or the breadcrumb "Policy › Taxes" with "Policy" a way back to the hub and the five areas as chip... |

### the four figures (lines 557-639)

| line | len | member | says |
|---:|---:|---|---|
| 560 | 1 | **type** `record Cell(String label, String value, String note, String tone, String where)` | One figure of the strip, worked out without drawing it: its label, its figure, its note, its colour, and where its click goes. |
| 569 | 24 | `List<Cell> vitalCells()` | THE FOUR (pure: the probe reads them as the strip shows them). |
| 595 | 11 | `HBox vitals()` | The strip: the four as limit cells, each a door. |
| 608 | 7 | `static String ratesWords(TaxPolicy p)` | The rates in words: "15.00% on income · 1.50% a year on property", or the three once they have parted (B2: two places, as Money.pct2() says). |
| 617 | 4 | `static int needLevel(List<CityNeeds.Need> needs, CityNeeds.Kind kind)` | A NEEDS YOU row's level by its kind, in the list measured once a draw: 0 when it is not listed. |
| 623 | 3 | `static String levelTone(int level)` | A level's colour: plain, amber near the line, red past it. |
| 628 | 1 | `TaxPolicy policy()` | The city's policy. |
| 631 | 3 | `double taxRaised()` | Every tax line the city collected last month - CityNeeds' own sum since 0.7.24, which NEEDS YOU's TREASURY line reads too. |
| 636 | 3 | `int pinnedBands()` | Wage bands pinned to the floor with people spare in them - CityNeeds' count since 0.7.24, NEEDS YOU's WAGES line's. |

### THE STAGED SET. (lines 640-788)

| line | len | member | says |
|---:|---:|---|---|
| 683 | 4 | **type** `record Lever(String key, String name, double current, double min, double max, double step, java.util.functi...` | One dial: what it is, where it can go, how to read it, how to set it. |
| 688 | 1 | `boolean isStaged(String key)` |  |
| 690 | 4 | `double staged(String key, double current)` |  |
| 696 | 1 | `void stage(String key, double value)` | A value staged as worked out now: read off the city, or let go by a hand that took it in today's units (Ladder). |
| 702 | 7 | `void stage(String key, double value, int epoch)` | ...worked out in the money's `epoch`: a step or a chip drawn then. |
| 711 | 6 | `void unstage(String key)` | ...and a base key put back to what the city charges parts the together key as well, so the other two keep what it staged; the together key put back puts the three back. |
| 722 | 11 | `Lever leverOf(String key)` | The lever of a staged key, drawn or not: the one drawn this pass; a tax's own rate or the three together built afresh (a part of the together move staged where no row is drawn has no other); else the one it was staged... |
| 735 | 4 | `private void keepStagedLevers()` | Every staged key's lever drawn this pass is kept for it, and a key no longer staged keeps none. |
| 743 | 4 | `static boolean isIncomeBase(String key)` |  |
| 749 | 12 | `private void splitTogether()` | The together key staged is parted into the three: each it would move is staged on its own at its value, as the Unlink door did, in the money it was staged in. |
| 762 | 5 | `void dropProposal()` |  |
| 769 | 6 | `void dropStale()` | The staged values worked out before a reform - what a step or a chip held across it put back - dropped, with the inbox's one line. |
| 780 | 8 | `boolean stagedCurrent(String...keys)` | Whether these staged values - every one, with no keys - are of today's money (Game.current()): the gate every Apply passes, the tray's, a dial's own and the currency foot's, so a value put back by a press held across ... |

### THE LADDER (lines 789-887)

| line | len | member | says |
|---:|---:|---|---|
| 824 | 1 | `static String baseKey(String tax)` | The staged key of one income tax's own base (0.7.4): "base:profit", "base:sales" or "base:wage". |
| 832 | 9 | `Ladder ladderOf(Lever lever)` | A registered dial's Ladder, wired to the staged set: the lever goes in the register the tray names and applies from, the thumb sits at what is staged, and every move goes through propose(). |
| 843 | 4 | `static String stepWord(double step)` | How one step reads on a tax page's ends line: in points of the rate. |
| 848 | 3 | `static double bounded(double value, Lever lever)` |  |
| 859 | 6 | `void propose(Lever lever, double value)` | A dial has been moved to a value. |
| 875 | 5 | `boolean changesAtCurrent(Lever lever)` | Whether a lever still changes something at the value it reads as current (0.7.4): "Every tax at once" once the three income bases have parted. |
| 882 | 5 | `String nowReads(Lever lever)` | What a lever reads today, in words: its current value, or "three rates" and "a price per school" for the every-tax and every-school levers once they have parted; a sector's (a band's) own dial, the rate it pays today. |

### a sector's own rate (TXS1) (lines 888-939)

| line | len | member | says |
|---:|---:|---|---|
| 891 | 3 | `static boolean isOffsetKey(String key)` | Whether a staged key is a sector's (a band's) own move off its tax's city rate: "profit:retail", "sales:", "prop:", "wage:NONE". |
| 896 | 7 | `static double offsetRate(TaxPolicy p, String key)` | The rate a sector (a band) pays on a policy, by its own dial's key: the model's effective rate, its ends and all. |
| 909 | 1 | `String offsetReads(String key, double offset)` | How a sector's (a band's) own dial reads at a move off the city's rate: the rate that move gives, with everything else staged (TXS1: "15.00% → 1.50%"). |
| 912 | 8 | `static double cityRate(String which, TaxPolicy p)` | A tax's city rate on a policy: Profit, Sales, Wage or Property (a year's). |
| 922 | 3 | `static String pointsOff(double offset)` | A move off the city's rate in words, "13.50 points under" or "0.05 points over". |
| 930 | 6 | `static String againstCity(double offset, double city, double rate)` | Where a sector's own rate stands against its tax's city rate: "13.50 points under the city's 15.00%", or "At the city's 15.00%."; where the model holds the rate at an end of its range ("held at 0.00%"), the move is ke... |
| 938 | 1 | `static String ownRateTitle(String name)` | An opened row's card's name: "CONSTRUCTION'S OWN RATE", "UTILITIES' OWN RATE". |

### the staged set, through a copy (lines 940-1067)

| line | len | member | says |
|---:|---:|---|---|
| 954 | 35 | `static void onCopy(TaxPolicy p, String key, double v)` | What a staged key sets, on any policy: the one place a key is read as a dial for the preview (0.7.36). |
| 991 | 1 | `TaxPolicy stagedPolicy()` | The city's policy with everything staged put through a copy - every key in the order it was moved, and the grant's basis and amount together. |
| 994 | 17 | `TaxPolicy stagedPolicyWith(String key, double value)` | ...and one key at a value of the caller's on top (a dial card's thumb, while it is dragged). |
| 1013 | 5 | `TaxPolicy with(String key, double value)` | The city's policy with one key moved and nothing else: a dial with its own Apply previews its own move. |
| 1020 | 4 | `TaxPolicy.GrantBasis stagedBasis(TaxPolicy live)` | The grant's basis as staged, else the city's. |
| 1026 | 1 | `double stagedShare()` | The city's share of tuition as staged (Education's dial, not the policy's). |
| 1029 | 3 | `PolicyPreview.Budget stagedBudget()` | THE BUDGET under everything staged: PolicyPreview's (M8). |
| 1034 | 5 | `Effect budgetEffect(TaxPolicy after, double share)` | THE BUDGET as an effect row, before and after a policy and a share of the caller's. |
| 1048 | 1 | `static String subsidyKey(Sector sector)` | The staged key of a sector's standing subsidy (FO2): the opening policies stage it, where the Subsidies page sets it at once. |
| 1056 | 11 | `void applyOpening()` | The staged set put on the city, for the opening policies' Start (FO2): each dial through the setter its card's own Apply calls, each sector through the Subsidies page's, in the order they were moved; then the set is e... |

### the tray (lines 1068-1152)

| line | len | member | says |
|---:|---:|---|---|
| 1084 | 32 | `Region tray()` | The staged tray (the spec's 3.0): on the pages whose dials batch - the taxes' and the schools' - once anything is staged: a chip a change that comes out with its ×, THE BUDGET before and after the set, and Apply and D... |
| 1118 | 1 | **type** `record TrayItem(String key, String words)` | One staged change as the tray lists it: its key, and "The wage rate 15.00% → 16.00%". |
| 1121 | 10 | `List<TrayItem> trayItems()` | Each staged change the tray lists, in the order moved (pure: the probe reads them). |
| 1136 | 6 | `String heldMove(String key, double v)` | A sector's (a band's) staged move where the rate it gives is held at an end of its range (the city's rate staged under the move): " (15.25 points under)", so the chip names what Apply keeps; anything else, nothing (RE... |
| 1144 | 8 | `void applyStaged()` | Each staged value through its own dial's setter, drawn on this pass or not, then the set is empty. |

### a dial that keeps its own Apply (lines 1153-1219)

| line | len | member | says |
|---:|---:|---|---|
| 1175 | 10 | `Ladder ownLadder(String key, double current, double min, double max, double step, java.util.function.DoubleFunction<String> label)` | The lever itself: a Ladder (0.7.6) that STAGES a change rather than making one, for a dial that keeps its own Apply - the wage floor, the policy rate, the pension's two, EI's two, the clinic's two, the fare on Infrast... |
| 1191 | 18 | `HBox applyBar(String label, Runnable apply)` | Apply, or put it back (0.7.34's action button since 0.7.36: a GO in the money blue that says what it sets, and "Leave it as it is" beside it). |
| 1215 | 4 | `List<Node> applyFoot(String key, String label, Runnable apply)` | The foot of a card whose dial keeps its own Apply: the bar once its key is staged, nothing before. |

### the screen's own pieces (lines 1220-1470)

| line | len | member | says |
|---:|---:|---|---|
| 1223 | 3 | `static Label words(String text, double size, String tone)` | Words that wrap, at a size, in a colour. |
| 1228 | 7 | `static Label words(String text, double size, String tone, String more)` | ...with more style after the words' own, set with it in one call (KP2b: a style set twice at a draw is written twice at each). |
| 1237 | 6 | `static Label figure(String text, double size, String tone)` | A figure that is never cut, at a size, in a colour. |
| 1249 | 5 | `String struckWords(String what)` | A Pe-struck price's sentence for an (i) (0.7.45; the UI spec's D13): the level its founding figure is struck at this month - never set against the index, which an old save's level of 1 would misread. |
| 1256 | 20 | `static HBox cardHead(String svg, String colour, String title, String info, Node right)` | A card's head: its icon in a square tinted in its colour, its title in capitals, an (i) when `info` is not null, and at its right `right` (null: nothing) - BankScreen's. |
| 1278 | 5 | `static VBox card(Node...rows)` | A card on Build's ground: RAISED, radius 8, a 1 px edge, padding 12. |
| 1285 | 6 | `private static VBox cardBody(Node...rows)` | A card's rows, and no style yet: card() sets the plain one, doorCard(go, rows) the door's, each once. |
| 1293 | 4 | `static String cardStyle(String edge)` | The card's ground, with its edge in a colour. |
| 1299 | 4 | `static String openCardStyle()` | The ground of the card whose page is open beside the panel (slice 18): the pinned ground, in the accent's heavier edge. |
| 1309 | 3 | `static VBox doorCard(Runnable go, Node...rows)` | A card that opens somewhere: the accent edge under the pointer, and a click goes; a door inside it opens itself. |
| 1314 | 10 | `private static VBox door(VBox c, String own, Runnable go)` | A card made a door: `own` its style without the hand, set as the hand's here (lit under the pointer). |
| 1326 | 9 | `static HBox cardLine(String label, String value, String tone)` | A line of a card: words at the left, wrapping, and a figure at the right. |
| 1337 | 5 | `static HBox cardLine(String label, String value, String tone, String info)` | ...with an (i) after its words. |
| 1344 | 3 | `static HBox noteLine(String shown, String whole, double wide)` | A muted line with its whole behind an (i), wrapping at `wide`. |
| 1349 | 4 | `static Node line(String text, String whole)` | A plain line of words in a card, wrapping, with its whole behind an (i) when `whole` is not null. |
| 1355 | 1 | `static Label muted(String text)` | ...muted. |
| 1358 | 5 | `static Label quiet(String text)` | A heading's quiet words at its right, never cut. |
| 1365 | 5 | `static FlowPane chips(Node...cs)` | A row of chips, wrapping. |
| 1372 | 5 | `static FlowPane flowOf(double hgap, double vgap, Node...kids)` | A wrapping row with these gaps and these children (the kept FlowPane takes none in its constructor). |
| 1379 | 6 | `static VBox column(Node...rows)` | A statement column, for a fold: the old rows at their old width. |
| 1387 | 4 | `VBox fold(String key, String caption, java.util.function.Supplier<Node> inside)` | A fold kept on this screen: "details ▸ caption". |
| 1393 | 12 | `static GridPane row(Node...cards)` | Cards side by side in equal columns, each as tall as the tallest. |
| 1413 | 10 | `static HBox split(Region first, Region second, double share)` | Two cards side by side, the first `share` of the width (the floor's dial and the city's payroll). |
| 1425 | 6 | `private static void splitWidth(Region card, HBox both, double share)` | A card's preferred width bound to a share of the box it sits in, where it is not already. |
| 1433 | 7 | `Region spark(double[] all, int n, String colour, double width, double height)` | The last `n` months of a History series, for a sparkline - BankScreen's. |
| 1442 | 1 | `Sector sector(String key)` | A sector by its key, or null. |
| 1445 | 1 | `static String ptsMove(double d)` | A signed share in points: "+1.00 pts". |
| 1448 | 1 | `static String moneyMove(double d)` | Money with its sign, as a move: "+$2.5M", "−$1.2M", "$0". |
| 1451 | 4 | `static String moneyMoveFull(double d)` | ...every digit, for one household's or one person's money: "+$173", "−$41", "$0" under half a dollar. |
| 1457 | 4 | `static String amount(double v)` | Money that can be below nothing - a sector in refund, a surplus where a cost was - with a true minus: "$2.5M", "−$365k". |
| 1463 | 1 | `static String rateMove(double d)` | A rate's move in points: "+0.25 points". |
| 1466 | 1 | `static String pct0(double share)` | A percentage to none: "45%". |
| 1469 | 1 | `static String times(double scale)` | "x1.00". |

### THE HUB (UX23, mockup 1; 0.7.36's four area cards and WHAT IS BITING until then) (lines 1471-2036)

| line | len | member | says |
|---:|---:|---|---|
| 1485 | 1 | **type** `record Door(String area, String page)` | A place a hub button lands: a Policy area and page (page null: the area's first), or another tab (BANK: the central bank's dials; BUILD: a Build category). |
| 1491 | 1 | **type** `record Link(String words, String icon, Door door)` | A second button beside a need's dial: its words, its icon and where it lands. |
| 1499 | 2 | **type** `record Need(String tone, String icon, String figure, String sentence, String line, String area, String dial...` | One thing the hub puts to the player (pure: the probe reads it as the page shows it): its tone (a verdict's colour), icon, figure, sentence and a muted line; the area it is about (the tile whose badge counts it - Mone... |
| 1503 | 1 | **type** `record Gauge(List<Segment> parts, double scale, List<Tick> ticks, String left, String middle, String right)` | A gauge, drawn without its nodes: its parts and marks (Pieces' own records) on a scale, and the words under its two ends and its middle (null: none). |
| 1506 | 1 | **type** `record Tile(String area, String icon, String title, String figure, String unit, String line, String more, G...` | One area's tile: its icon and title, its headline figure with its unit, a line of state and a second (or null), its gauge, and how many needs above are about it, in the worst one's colour. |
| 1509 | 3 | `private static int rank(String tone)` | What a tone sorts by in the list: bad first, then amber, then the rest. |
| 1525 | 184 | `List<Need> needs()` | What needs a decision, bad first (pure: the probe reads it). |
| 1711 | 1 | `List<Tile> tiles()` | The tiles of THE LAWS, in the areas' order (pure: the probe reads them): each area's figures as the old area card read them, its badge the needs above that are about it. |
| 1713 | 20 | `List<Tile> tiles(List<Need> needs)` |  |
| 1735 | 9 | `Tile taxesTile()` | TAXES: what the four taxes took last month, the rates in words, and the take as a bar of profit · sales · wage · property. |
| 1746 | 30 | `Tile wagesTile()` | WAGES: the floor, how far it stands from what unskilled work goes for, and the three zones on that bar with the floor's tick. |
| 1778 | 28 | `Tile creditTile()` | CREDIT: the minimum the rule that binds the bank asks, where the bank stands against it, and the rule's own range with the floor and the bank marked. |
| 1808 | 20 | `Tile promisesTile()` | PROMISES: what the treasury pays on pensions, EI and food, how well the pension is covered, who is protected, and last month's six promises as one bar. |
| 1830 | 12 | `Tile researchTile()` | RESEARCH: the researchers at work, what was found, what is in reach, and the researchers by field as a bar. |
| 1844 | 5 | `void go(Door d)` | Where a hub button lands: another tab's door (the central bank's dials, at the row a BANK door names: CentralDials.RATE, REFORM; a category of Build), or a Policy area and page. |
| 1853 | 9 | `void hubPage(VBox page)` |  |
| 1864 | 18 | `VBox needsSection(List<Need> needs)` | NEEDS A DECISION: its rows, and the quiet line under them. |
| 1884 | 24 | `HBox needRow(Need n)` | One crisis: its icon in its tone, its figure big and its sentence, a muted line under them, and at the right the dial that answers it (and a second button where it has one). |
| 1910 | 12 | `HBox quietLine(List<Need> rest)` | What is not a crisis, as one quiet line: how many, the first in words and a link to its dial. |
| 1924 | 8 | `Label hubLink(String words, Door door)` | Words that are a door: the accent colour, never cut, the hand under the pointer. |
| 1934 | 26 | `VBox lawsSection(List<Tile> tiles)` | THE LAWS: the five tiles and the recent decisions in two columns. |
| 1962 | 14 | `VBox tileCard(Tile t)` | One area's tile: a door to the area, its icon and title with the badge and "›", its figure and unit, one or two lines of state and the gauge. |
| 1978 | 6 | `VBox gaugeBox(Gauge g)` | A gauge drawn: its bar, and under it the words at its two ends and its middle - no bare bar. |
| 1986 | 5 | `private static Region grower()` | A spacer that takes the room between two labels. |
| 1996 | 32 | `VBox decisionsCard()` | The sixth card: the latest three decisions of the policy kinds, each opening History at its month, and the door to every one. |
| 2030 | 6 | `FlowPane movedLine()` | The line that says where Money and Zoning went: the rate, the currency and reform to the central bank's dials, the ground and the forest law to the Land office - each link opens the new home (MOVED_RATE, MOVED_ZONING). |

### CREDIT (UX23, mockup 5): where the bank stands and the rule that binds it; each bank rule on a track (the law's knob,... (lines 2037-2197)

| line | len | member | says |
|---:|---:|---|---|
| 2054 | 8 | `static String ruleIcon(BankRules.Dial dial)` | The icon of each bank rule's row. |
| 2063 | 20 | `void creditPage(VBox p)` |  |
| 2085 | 8 | `HBox bankStands(Bank bank)` | WHERE THE BANK STANDS: its book and equity, its capital on the risk-weighted book against its minimum, and its leverage (Bank's getters). |
| 2095 | 1 | `static String ratioWords(double ratio)` | A ratio the bank reports, as words: a dash while it has nothing on its books (Bank answers an unbounded one). |
| 2098 | 17 | `HBox bindingAlarm(Bank bank)` | THE RULE THAT BINDS: the ratio on the measure that binds (Bank.bindingRatio()), its minimum and its target, in words. |
| 2117 | 3 | `static boolean binds(Bank bank, BankRules.Dial d)` | Whether this rule is the one that binds the bank today (Bank.leverageBinds(): the leverage floor, else the capital minimum). |
| 2122 | 9 | `static List<Line.Mark> ruleMarks(Bank bank, BankRules.Dial d)` | The ticks of a rule's track: the bank today and its own target, where Bank reads a figure for the rule (capital and leverage); none for the rest. |
| 2133 | 21 | `VBox ruleRow(Bank bank, BankRules.Dial d)` | One bank rule: its name and what it does, its Ladder (the law's knob: the dial's ends, step and reading), its track with the bank's ticks, amber if it binds. |
| 2156 | 5 | `VBox lendingRow(CreditRules rules, CreditRules.Dial d)` | One of the borrowers' rules (HO4's CreditRules): its name and what it does, and its Ladder, set at once. |
| 2163 | 4 | `static String lendingIcon(CreditRules.Dial d)` | The borrowers' rules' icons: the card's, then the home loan's, then the loans the bank sells. |
| 2169 | 7 | `private Node ruleHead(String icon, String name, String says, String chip)` | A rule's head: its icon, its name, a chip when it binds, and what it does in a line under. |
| 2182 | 9 | `List<DecisionLog.Entry> recentDecisions(int n)` | The last `n` decisions of the kinds this tab makes - taxes, promises, the central bank, the currency, zoning - newest first. |
| 2192 | 5 | `static boolean isPolicyKind(String kind)` |  |

### an area card (Zoning's and Research's own, no longer on the hub) (lines 2198-2245)

| line | len | member | says |
|---:|---:|---|---|
| 2201 | 8 | `VBox areaCard(String svg, String title, String figure, Node picture, String line, String foot, Runnable go)` | One area card: its icon and title with "›", its figure, a small picture, one line and a foot - the whole a door. |
| 2214 | 4 | `double[] taxesBooked()` | The four taxes last month, profit · sales · wage · property: the budget's first four revenue lines (BudgetLines), not summed again here (REV-TXS1-B). |
| 2223 | 8 | `static SegmentBar sliceBar(List<Slice> slices)` | Slices as one bar filling its card, each part's name and money its tooltip (a part below nothing draws nothing). |
| 2233 | 6 | `static String areaIcon(String area)` | An area's icon, as its chip has it; the old doors' too (the bank for Money, the flag on a plot for Zoning). |
| 2241 | 4 | `static String signedPct1(double v)` | Inflation as a signed share to one place, with a true minus: "+0.2%". |

### what is biting (lines 2246-2459)

| line | len | member | says |
|---:|---:|---|---|
| 2253 | 1 | **type** `record Flag(String tone, String heading, String body, String area, String page, String door)` | A lever that is forcing something: its colour (a verdict), its heading and what it means, and where it is undone - the area and page its door opens, and the door's words. |
| 2265 | 189 | `List<Flag> policyFlags()` | The levers that are currently forcing something. |
| 2456 | 3 | `static String capitalised(String word)` | "sales" to "Sales", for a flag that opens with a tax's name. |

### TAXES (0.7.36; THE FOUR TAXES until then) (lines 2460-2495)

| line | len | member | says |
|---:|---:|---|---|
| 2490 | 5 | `TaxPolicy previewFor(String key, double v, double current, double step)` | The policy a card previews at a thumb's value: everything staged, with the card's key at `v` - or exactly what is staged while the thumb rests where nothing of its own is staged (a parted every-tax dial at its current... |

### THE PAGE: Policy › Taxes (UX23) (lines 2496-2920)

| line | len | member | says |
|---:|---:|---|---|
| 2521 | 1 | `VBox dialIn(DialCard card)` | A dial card laid for the room the page has: in the panel the effects stack under the dial, in the wide sheet they stand beside it. |
| 2524 | 1 | `double dialPx(double panel)` | The width a promise page's dial is laid for: the panel's, or the dock's while a docked card is drawn (slice 18). |
| 2527 | 8 | `static Label link(String words, Runnable go)` | Words that are a door: the accent colour, never cut, the hand under the pointer. |
| 2537 | 10 | `static VBox stat(String caption, String figure, String tone, String line)` | One of a row of figures: its caption in capitals, its figure big, a line of words under it. |
| 2549 | 6 | `static HBox statRow(VBox...cells)` | A row of stats on a card's ground. |
| 2557 | 12 | `void taxesPage(VBox page)` | The one page of Taxes: the take, the budget and the payslip; the refund, if any sector is in one; YOUR TAXES; farmland's relief; the other duties. |
| 2571 | 16 | `HBox takeHead(TaxPolicy live)` | THE TAKE (what the taxes took last month, and its share of a year's output), THE BUDGET (after every promise, PolicyPreview's) and OFF A PAYSLIP (what a wage loses to the wage tax and the premiums). |
| 2589 | 7 | `List<Sector> inRefund()` | The sectors in refund on the sales tax, the deepest first. |
| 2598 | 26 | `HBox refundAlarm()` | The alarm: what the city refunded on the sales tax, who it went to, and the way to Who pays on Sales. |
| 2626 | 19 | `HBox nothingToTax()` | The sectors with nothing to tax, as one muted line and a door to Profit's rows (the books Who pays on Profit reads). |
| 2658 | 20 | `VBox yourTaxes(TaxPolicy live)` | YOUR TAXES: a row each for the four taxes - what it took last month, a stepper for its rate, a door to who pays it - and the three income taxes together, whose card opens under its row. |
| 2680 | 6 | `String takeWords(int i, double[] booked, double[] shares)` | What a tax took last month and its share of the take, as the old bar's legend said it ("$226k a month · 41%"); Sales is net, Property's rate is a year's. |
| 2688 | 15 | `HBox taxRow(int i, double[] booked, double[] shares, TaxPolicy live, boolean open)` | One tax's row: its icon in its old bar's colour, what it took, its rate with a step each way, and the door to who pays it by sector (by pay band, on Wage). |
| 2710 | 5 | `double baseAt(Lever lever)` | Where a tax's own rate stands staged: its own key, or the together key while that stands for it (Property is never on it) - the row and Who pays' card read the one number. |
| 2717 | 1 | `boolean baseStaged(String key)` | ...and whether it is staged at all, by its own key or the together one. |
| 2720 | 5 | `boolean togetherStaged()` | Whether anything of the three income taxes is staged, together or one by one. |
| 2738 | 4 | `double[] partedRates()` | The three rates as they stand staged, profit · sales · wage, when they have parted, applied or staged; null while they are one rate. |
| 2744 | 7 | `static boolean eachSteps(double[] rates, int sign)` | Whether each of the parted three can take a step of `sign` and stay inside its ends: one at the end it steps toward holds them all. |
| 2753 | 12 | `void stepEach(double[] rates, int sign)` | The parted three a step each from where they stand staged, each on its own key; one back at what the city charges is unstaged, as its own row's step would be. |
| 2767 | 22 | `HBox togetherRow(TaxPolicy live, boolean open)` | The last row: the three income taxes together, its stepper staging the together key from the rate they hold staged, or each of them a step once they have parted; pressed, it opens its card under it. |
| 2794 | 32 | `private HBox taxRowOf(String of, String svg, String colour, String name, String says, Lever lever, double at, String reading, b...` | A row of YOUR TAXES: the icon, the name and the words under it (which wrap, the column shrinking first), the stepper with its reading - in the accent while the rate is staged - and the door (or its room) at the right. |
| 2831 | 13 | `private Button taxStep(String glyph, int sign, Lever lever, double from)` | One of a row's two buttons: a step of the lever's from where the row reads, held inside its ends, the button off at the end it steps toward; the click stays its own, not the row's. |
| 2846 | 17 | `VBox togetherCard(TaxPolicy live)` | The three income rates as one dial, with the three as chips. |
| 2865 | 4 | `Lever togetherLever(TaxPolicy live)` | The together dial's lever: the income rate, the three's one number. |
| 2871 | 18 | `VBox dutiesSection(TaxPolicy live)` | OTHER DUTIES: the fuel duty, the port dues and the capital gains, each a row with its figure that opens its own page. |
| 2891 | 10 | `VBox dutyRow(String tax, String name, String page, String value, String line)` | One duty: its icon and name, the line under it, its figure at the right, the whole a door to its page. |
| 2903 | 5 | `void gainsPage(VBox page)` | The capital gains page: the inclusion dial, lifted out of the old Wage page, alone. |
| 2910 | 4 | `void openWhoPays(String tax)` | Opens Who pays on a tax: the door that names the tax. |

### FUEL (0.7.103) (lines 2921-2977)

| line | len | member | says |
|---:|---:|---|---|
| 2941 | 7 | `void fuelPage(VBox page)` | THE FUEL DUTY (0.7.103): its month, and its dial, staged into the tray with the taxes. |
| 2950 | 13 | `VBox fuelDutyCard(TaxPolicy live)` | The fuel duty's dial card: the duty a litre in today's money, what it would raise, the pump's litre and THE BUDGET. |
| 2965 | 12 | `DoubleFunction<List<Effect>> fuelDutyEffects(TaxPolicy live)` | The fuel duty's effects at any value of its thumb (pure: the probe reads them): the duty a month, a litre at the pump, THE BUDGET. |

### PORT DUES (FR4) (lines 2978-3071)

| line | len | member | says |
|---:|---:|---|---|
| 2990 | 9 | `static String portDuesInfo()` | The port dues' (i): what the dues are, who pays and who they pass to, what the default is and what the dial does. |
| 3006 | 8 | `void portDuesPage(VBox page)` | THE PORT DUES (FR4): last month's, and the dial, staged into the tray with the taxes. |
| 3016 | 15 | `VBox portDuesCard(TaxPolicy live)` | The port dues' dial card: the multiple of the default due, what the month's tonnes would pay, the handling charge a tonne by kind and THE BUDGET. |
| 3033 | 20 | `DoubleFunction<List<Effect>> portDuesEffects(TaxPolicy live)` | The port dues' effects at any value of its thumb (pure: the probe reads them): the dues a month, the handling a tonne of each kind with a berth, THE BUDGET. |
| 3058 | 13 | `DoubleFunction<List<Effect>> everyTaxEffects(TaxPolicy live)` |  |

### PROFIT, SALES, WAGE, PROPERTY (lines 3072-3328)

| line | len | member | says |
|---:|---:|---|---|
| 3122 | 5 | `static String baseInfo(String offsets)` | P7, a base rate's (i): what moves off it. |
| 3129 | 12 | `VBox gainsInclusionCard(TaxPolicy live)` | The accepted inclusion dial: the fraction of a net gain, at the holder's wage-tax rate. |
| 3150 | 18 | `Lever baseLever(String which, TaxPolicy live)` | The lever of a tax's own rate (Profit, Sales, Wage, Property): its key, its ends and its step, and the city's setter - a row's stepper and Who pays' card stage through the same one. |
| 3170 | 24 | `VBox baseCard(String which, TaxPolicy live)` | A tax's base on a dial card: what it raises and THE BUDGET before and after (and, for profit, the bank at Retail's rate - B5); on Who pays, "THE CITY'S <TAX> RATE". |
| 3196 | 21 | `DoubleFunction<List<Effect>> baseEffects(String which, String key, double current, double step, TaxPolicy live)` | A tax's base's effects at any value of its thumb (pure: the probe reads them): the tax a month, the bank on Profit, THE BUDGET. |
| 3225 | 3 | **type** `record Payer(String key, Lever lever, String svg, String name, double paid, String base, double rateNow, do...` | One payer of a tax: its row's key and lever (null: no dial - the bank), its icon and name, what it paid last month, what it is taxed on in words ("on $2.98B"; a sector in refund, its credit against what it owes), its ... |
| 3236 | 5 | `Lever ownLever(String key, String name, double current, double limit, double cap, double step, double city, java.util.function....` | A sector's (a band's) own dial: its move off the city's rate, its ends that move's limits narrowed to where the rate it gives reaches 0% and the tax's cap at the city's rate staged, on the limits' own grid (REV-TXS1-B... |
| 3243 | 5 | `static double[] ownEnds(double current, double staged, double limit, double cap, double step, double city)` | ...its two ends (pure): the lowest and highest moves, a step apart from -limit, whose rate stays within 0 and the cap, widened to the move kept and the one staged. |
| 3250 | 73 | `List<Payer> payersOf(String which, TaxPolicy live)` | The payers of a tax (pure: the probe reads them): every sector, or every band, with what the take strikes for each at the city's dials and the staged ones; the bank last on Profit. |
| 3325 | 3 | `static boolean paidNothing(Payer p)` | Whether a payer paid nothing to speak of and is folded into one row (a sector in refund is not: it is owed). |

### WHO PAYS (UX23) (lines 3329-3336)

| line | len | member | says |
|---:|---:|---|---|
| 3335 | 1 | `void whoPaysPage(VBox page)` | The page: Who pays, in the panel. |

### DOCKED BESIDE THE PANEL (UX23, slice 18; mockups 3 and 6) (lines 3337-3704)

| line | len | member | says |
|---:|---:|---|---|
| 3355 | 3 | `static boolean isPromisePage(String page)` | Whether a page of Promises is one of the six sub-pages of its list (the list itself is not). |
| 3363 | 6 | `String dockedPage()` | The page that docks beside the panel now, or null: Who pays (Taxes' own page stands under it), or one of Promises' six pages (the list by whom stands under it), while the panel is the form drawn. |
| 3371 | 9 | `private<T> T inDock(java.util.function.Supplier<T> draw)` | What a card of the dock is drawn by: its widgets laid for the dock's width. |
| 3386 | 26 | `void dockPage(String page)` | Docks the page: a head with its path and a × that puts it away, and under it the page's cards, each drawn through Kept in the dock's scope for it (PageDock). |
| 3414 | 59 | `VBox whoPays()` | Who pays, for the tax the door named: a switch of the four, what was paid, refunded and the net, the payers by what they pay, and the refunds apart. |
| 3475 | 4 | `void chooseTax(String tax)` | The switch pressed: the page, redrawn for another tax. |
| 3481 | 13 | `HBox booksOf(String tax, int paying, int refunded)` | PAID, REFUNDED and NET, which reconcile: the sales tax's by the ledger (what the sectors not in refund remitted, what the city paid back, and what was left), the others' the take as it was booked, with nothing refunded. |
| 3496 | 11 | `void addPayer(VBox list, Payer p, double scale, String which, boolean refund)` | A payer's row, and its own dial under it while it is open. |
| 3513 | 75 | `HBox payerRow(Payer p, double scale, boolean refund, boolean shown, Runnable toggle)` | One payer: its tax's icon (a sector's own for a sector), its name with what it is taxed on under it ("on $2.98B", and its own move off the rate where it has one), a bar on the page's scale (a stub is not drawn), its f... |
| 3601 | 16 | `VBox offsetCard(Payer p, String which)` | A payer's own rate, opened in place: its dial, reading the rate it gives (offsetReads), where that stands against the city's rate after everything staged ("13.50 points under the city's 15.00%"), "Back to the city's r... |
| 3619 | 28 | `DoubleFunction<List<Effect>> offsetEffects(Payer p, String which)` | A payer's own move's effects at any value of its thumb (pure: the probe reads them): its tax, the bank beside Retail's, THE BUDGET. |
| 3672 | 14 | `VBox farmlandCard(TaxPolicy live)` | The one dial that decides whether the city keeps its fields (T15). |
| 3688 | 16 | `DoubleFunction<List<Effect>> farmlandEffects(TaxPolicy live)` | The farmland relief's effects at any value of its thumb (pure: the probe reads them). |

### WAGES - the floor (lines 3705-3878)

| line | len | member | says |
|---:|---:|---|---|
| 3770 | 6 | `static String paidTheFloorWords(double workers)` | ...no band pinned, but some are paid the floor (workersPaidTheFloor(): at most PINNED_TOLERANCE over it): how many, and that none is short of work at it. |
| 3778 | 13 | `static String floorSays(LabourMarket market, PopulationManager people)` | What the floor page says of the labour market, one of the four forms above (the model's isPinned(), isPaidTheFloor() and workersPaidTheFloor()). |
| 3793 | 7 | `String floorTieWords(LabourMarket market)` | What the floor is tied to, in words (WG1): the tip on its rule and the dial card's (i) say it the same way. |

### THE LINE (UX23): one scale with its zones, its marks and a knob, drawn for Wages' floor and for each of Credit's bank... (lines 3879-4133)

| line | len | member | says |
|---:|---:|---|---|
| 3905 | 228 | **type** `static final class Line extends javafx.scene.layout.Pane` | A line of a scale (UX23): a band of coloured zones (each named over it), ticks (each named under it, the names kept apart by rows), and a knob at a value. |
| 3906 | 1 | **type** `record Zone(double from, double to, String colour, String name)` _(in PolicyScreen.Line)_ |  |
| 3907 | 1 | **type** `record Mark(double at, String colour, String name)` _(in PolicyScreen.Line)_ |  |
| 3927 | 1 | `Line()` _(in PolicyScreen.Line)_ |  |
| 3930 | 65 | `void set(double min, double max, List<Zone> zones, List<Mark> marks, double knob, String knobName, boolean amber, double width)` _(in PolicyScreen.Line)_ | What the line shows now: the scale, the zones, the marks, the knob (NaN: none) and its name, whether the track is amber, and the width (NaN: as wide as it is given). |
| 3996 | 1 | `List<Mark> marks()` _(in PolicyScreen.Line)_ |  |
| 3997 | 1 | `List<Zone> zones()` _(in PolicyScreen.Line)_ |  |
| 3998 | 1 | `double min()` _(in PolicyScreen.Line)_ |  |
| 3999 | 1 | `double max()` _(in PolicyScreen.Line)_ |  |
| 4000 | 1 | `double knob()` _(in PolicyScreen.Line)_ |  |
| 4001 | 1 | `boolean amber()` _(in PolicyScreen.Line)_ |  |
| 4004 | 5 | `double x(double v, double w)` _(in PolicyScreen.Line)_ | Where a value stands across a width: held at the ends of the scale. |
| 4011 | 1 | `double tickX(int i)` _(in PolicyScreen.Line)_ | The centre of tick i as laid out (NaN before a layout), and of the knob, and the edges of zone i as laid out. |
| 4013 | 1 | `double tickMidY(int i)` _(in PolicyScreen.Line)_ | The middle of tick i from top to bottom as laid out: where the bench points the mouse at it (REV-WGB1). |
| 4014 | 1 | `double knobX()` _(in PolicyScreen.Line)_ |  |
| 4015 | 1 | `double[] zoneX(int i)` _(in PolicyScreen.Line)_ |  |
| 4017 | 1 | `boolean zoneNameShown(int i)` _(in PolicyScreen.Line)_ | Whether zone i's name is drawn, its width as written, and its bar's tooltip (null: none; the name when it has no room). |
| 4018 | 1 | `double zoneNameWidth(int i)` _(in PolicyScreen.Line)_ |  |
| 4019 | 1 | `String zoneTip(int i)` _(in PolicyScreen.Line)_ |  |
| 4022 | 1 | `double[] nameBox(int i)` _(in PolicyScreen.Line)_ | Mark i's name as laid out: its left, top, width and height; whether it is drawn (a name with no row is not); and its tick's tooltip, which carries a name not drawn (null: none). |
| 4023 | 1 | `boolean nameShown(int i)` _(in PolicyScreen.Line)_ |  |
| 4024 | 1 | `String tickTip(int i)` _(in PolicyScreen.Line)_ |  |
| 4026 | 1 | `private double top()` _(in PolicyScreen.Line)_ |  |
| 4029 | 19 | `private int[] rows(double w)` _(in PolicyScreen.Line)_ | Each mark's row of names across a width, -1 where its name has none (see THE NAMES' ROWS above). |
| 4054 | 16 | `private static int[] laidOut(List<Integer> kept, double[] left, double[] right)` _(in PolicyScreen.Line)_ | The kept names laid left to right (by their left edge, then the order given), each in the first row where it starts LINE_NAME_GAP past the row's last name, which is then the row's rightmost; null when one finds no row... |
| 4072 | 14 | `private static Tooltip tipped(Region on, Tooltip had, String text)` _(in PolicyScreen.Line)_ | A tick's tooltip, Pieces' segment bar's way: installed with its text, its text set when it moves, taken off when there is none. |
| 4087 | 6 | `protected double computePrefHeight(double width)` _(in PolicyScreen.Line)_ |  |
| 4094 | 1 | `protected double computeMinHeight(double width)` _(in PolicyScreen.Line)_ |  |
| 4096 | 36 | `protected void layoutChildren()` _(in PolicyScreen.Line)_ |  |

### WAGES, redrawn for the panel (UX23, mockup 4), top to bottom: who the floor reaches first; the floor as a knob on one... (lines 4134-4254)

| line | len | member | says |
|---:|---:|---|---|
| 4143 | 17 | `void wagesPage(VBox page)` |  |
| 4165 | 28 | `VBox reachHead(LabourMarket market, FloorView view)` | WHO THE FLOOR REACHES FIRST: the floor, its share of the going rate and who is paid up to PINNED_TOLERANCE above it, then who is paid past that and up to NEAR_FLOOR above it (FloorView's, each named by its limit: Floo... |
| 4200 | 17 | `Line wageLine(FloorView view, boolean moved)` | THE WAGE LINE: every wage that judges the floor on one scale, in today's money: one adult's cost, where the floor starts to bind (NEVER_UNDER of the going rate), the unskilled wage, the going rate and the average, ove... |
| 4223 | 3 | `static double wageKnob(FloorView view, boolean moved)` | Where the wage line's knob stands (REV-WGB1): the floor the month will strike, never the dial's raw setting. |
| 4228 | 4 | `static String wageKnobWords(FloorView view, boolean moved)` | The knob's words on the wage line: its floor, dated "from next month" where the setting prints otherwise (REV-WGB1). |
| 4234 | 5 | `static List<Line.Zone> wageZones(FloorView view, double top)` | The wage line's three zones, the model's thresholds on the going rate (never binds, binds in a glut, binds when hands are short), the last to `top`. |
| 4241 | 3 | `static String wageZone(FloorView view, double at)` | The name of the wage line's zone a figure in today's money stands in: FloorView's one boundary (zoneAt(); a floor at the going rate binds in a glut). |
| 4246 | 8 | `static String zoneName(FloorView.Zone zone)` | A zone's name on the wage line and the reach head; "" for none. |

### the floor's figures and their dates (WGB1, REV-WGB1) (lines 4255-4594)

| line | len | member | says |
|---:|---:|---|---|
| 4269 | 5 | `static boolean datesDiffer(FloorView view, double set, double next)` | Whether a floor as set and the floor the month strikes from it read differently anywhere the page prints them (REV-WGB1): under the tie to the average wage, after Apply and before the month strikes it, or a dial past ... |
| 4281 | 2 | **type** `record FloorFigures(String floor, String floorCaption, String going, String goingCaption, String paidCaptio...` | The Wages page's floor figures as it prints them (REV-WGB1), each naming its date where the floor in force as set and the floor the month strikes from it print differently: a $40 floor applied on a $40 average under t... |
| 4285 | 17 | `static FloorFigures floorFigures(FloorView view, boolean moved, double foundingFloor)` | ...for a view, whether a floor is staged, and the floor in force at founding prices (THE FLOOR's caption when no date is needed). |
| 4304 | 3 | `static String sentence(String words)` | A sentence's first letter in capitals. |
| 4313 | 23 | `static List<Tick> apartNames(List<Tick> ticks, double scale)` | Tick names kept apart: the ticks in the order of their worth, each name kept unless it would run into one already kept, since a gauge has one line of names under it and a name is drawn centred under its tick. |
| 4338 | 45 | `VBox averageGaugeCard(FloorView view, boolean moved)` | AGAINST THE AVERAGE WAGE: a bar from nothing to the larger of 1 and the floor's shares, the middle band of the world file's nations striped, the lowest, Canada and the highest on it, and the floor and the staged floor. |
| 4385 | 11 | `private static HBox keyOf(String colour, String words)` | One tinted square and its words, for the key under a bar. |
| 4399 | 40 | `VBox jobPaysCard(FloorView view)` | WHAT A FULL-TIME MINIMUM JOB PAYS FOR: the take-home against one adult living alone, rent, food, fees and what is left in a bar, and how far it covers them. |
| 4441 | 3 | `static String countShare(double count, double share)` | A count of posts and its share of the posts filled: "33,744 · 95%". |
| 4446 | 7 | `static String tieName(LabourMarket.FloorTie tie, double share)` | What the tie is called on its chip: the average wage's with the share choosing it holds. |
| 4455 | 7 | `static String tieSays(LabourMarket.FloorTie tie)` | What a tie does, under its chip. |
| 4464 | 13 | `String enteringWords(LabourMarket market, FloorView view, LabourMarket.FloorTie tie)` | What choosing a tie does now, in words, before it is applied. |
| 4479 | 19 | `VBox tieCard(LabourMarket market, FloorView view)` | TIE IT TO: the three ties as the currency page's regimes are chosen, the one in force marked and a choice staged under its own key until its Apply. |
| 4500 | 16 | `private VBox tieFoot(String label, Runnable apply)` | The foot of the tie's card: Apply, and "Leave it as it is", the one above the other since the card is narrow; either takes the staged tie out. |
| 4518 | 22 | `VBox floorCard(LabourMarket market, double floor, FloorView view, boolean moved)` | THE MINIMUM WAGE on its dial card: read in today's money, set in founding money (D6); the tie and who is paid up to PINNED_TOLERANCE above it (FloorView.holdsWords()), the preview of the floor's own move beside the dial. |
| 4547 | 3 | `DoubleFunction<List<Effect>> floorEffects()` | The floor's effects at any value of its thumb (pure: the probe reads them): the floor's own move only, each from FloorView at that value. |
| 4552 | 42 | `static DoubleFunction<List<Effect>> floorEffects(Game game)` | ...for any city (REV-WGB1: PolicyPreviewCheck reads the rows on its own fixtures, through PolicyBench.floorRows()). |

### MONEY - the policy rate (its words and ladders; The dials draw it) (lines 4595-4768)

| line | len | member | says |
|---:|---:|---|---|
| 4627 | 3 | `static String monthsWords(double months)` | A ceiling as the ladder reads it: "1 month", "6 months". |
| 4632 | 3 | `static double halfPoint(double target)` | A target on the half-point grid, so a run of steps lands on 3% and not on 3.0000000000000004%. |
| 4637 | 11 | `String rateInfo()` | P25, the dial's line, and P26 corrected (the spec's B16: the city's paper is priced from the higher of the dial and the bank's cost of funds, not "at the dial"). |
| 4663 | 1 | **type** `record RateMark(double at, String name, String colour, boolean dashed, String tip)` | One rate on the line, worked out without drawing it: where, its name and colour, dashed or not, and its tooltip. |
| 4671 | 50 | `List<RateMark> rateMarks(double rate, double want, boolean moved)` | THE RATE LINE's marks (pure: the probe reads them): inflation (amber only past a point from the target, the old page's line), the target, the dial, the rule, savers, the city, prime and the world - and, staged, the di... |
| 4733 | 1 | `static String spendPct(double v)` | The spend factor to one place: the dial reaches it only through the savers' rate, a few tenths of a point at most, which a whole percent would round away. |
| 4736 | 9 | `String spendInfo()` | P29. |
| 4748 | 13 | `DoubleFunction<List<Effect>> dialEffects(double rate)` | The policy rate's effects at any value of its thumb (pure: the probe reads them). |
| 4764 | 1 | `static String plain(double v)` | A weight or a move in points as it is: "1.5", "1.375", "2" - one place would read 1.375 as 1.4. |
| 4767 | 1 | `static String pointsOf(double v)` | ...as points: "1 point", "1.25 points". |

### HOW STRICT (0.7.52): the dial beside the target - DebtManager's HOW STRICT (lines 4769-4917)

| line | len | member | says |
|---:|---:|---|---|
| 4772 | 12 | `static String strictInfo()` | HOW STRICT's (i): what each end does, from the model's own numbers. |
| 4786 | 4 | `static String strictWords(PolicyPreview.RuleAt r)` | The preview's words at a step (pure: the probe reads them): "Very strict: aims under 2.0%, at 1.0% · on target it sets 4.00% · at this inflation 5.10%". |
| 4792 | 1 | `static DebtManager.Strictness strictAt(double v)` | The step under a ladder's thumb. |
| 4796 | 16 | `String holdingsInfo()` | P35, both layers. |
| 4814 | 6 | `String holdingsLaw()` | The holdings' law in a sentence (CBK2): main's words while direct purchases are not allowed. |
| 4822 | 6 | `String holdingsPace()` | ...and the pace (CBK2): main's words at Auto. |
| 4834 | 3 | `VBox holdingsCard(DebtManager market)` | THE CENTRAL BANK's holdings (R8): the share of the term paper it aims to hold, set at once; the thirty-year rate once the book has moved there (M9). |
| 4839 | 26 | `VBox holdingsCard(DebtManager market, Runnable again)` | ...with what a dial's setting does once it has applied (CBK1): the card sets at once, as the rule's card on The dials does, so the Bank tab's central bank page draws it too. |
| 4871 | 11 | `String holdingsBankWords(Game.HoldingsPlan plan)` | What the next press's move of the holdings dial does to the commercial bank, in a line (ASH3, Ashbourne finding 13): the paper it gives up (or takes), the loss or gain booked on it against what its book carries it at,... |
| 4884 | 3 | `static String capitalFromTo(double before, double after)` | The commercial bank's capital ratio before and after a trade of the city's paper, in words: "its capital ratio from 14.1% to 12.3%" (ASH3; Bank.bindingRatio(), the one its tab shows). |
| 4889 | 3 | `private static String capitalShown(double ratio)` | One ratio of the bank's capital: "14.1%", and "nothing weighed" where there is no book to weigh. |
| 4894 | 6 | `DoubleFunction<List<Effect>> holdingsEffects()` | The holdings' effects at any value of its thumb (pure: the probe reads them). |
| 4912 | 5 | `DoubleFunction<List<Effect>> ceilingEffects()` | The ceiling's effects at any value of its thumb (pure: the probe reads them). |

### THE ANCHOR AND THE CURRENCY'S LEVEL (0.7.45) (lines 4918-5013)

| line | len | member | says |
|---:|---:|---|---|
| 4926 | 1 | `static boolean offTarget(Expectations e, double target)` | True when what trust is judged on - inflation smoothed over a year - is off the target by more than Expectations.TOLERANCE: the rate line's inflation tick and the rule's band go amber (the UI spec's D4). |
| 4942 | 2 | **type** `record AnchorWords(String figure, double trust, String trustWords, String move, String moveTone, String lea...` | The anchor's words, worked out without drawing them (pure: the probe reads them). |
| 4945 | 31 | `AnchorWords anchorWords()` |  |
| 4987 | 16 | `static String notLeaningWords(Game g, double miss)` | Why the month's lean is nothing, on the model's own condition (Expectations.takeMonth()): the lean counts only when the advice that holds the target - the Standard rule's at any strictness since 0.7.52 (DebtManager.ho... |
| 5005 | 5 | `static String stepPts(double step)` | A month's move in trust, in points, signed with a true minus: "+0.2 pts", "−0.91 pts" (two places under a twentieth of a point). |
| 5012 | 1 | `static String rate2(double rate)` | A yearly rate to two places with a true minus: "2.15%", "−0.40%". |

### MONEY - the currency (XR2, 2026-10-22) (lines 5014-5189)

| line | len | member | says |
|---:|---:|---|---|
| 5075 | 1 | `private String sym()` | The city's sign, for the page's prose. |
| 5078 | 1 | `private String curRate(double rate)` | An exchange rate in the city's money: "$1.411". |
| 5081 | 1 | `private MoneyReform mr()` | The moneys' units (CUR1): the model keeps every foreign figure in its money's founding unit, and this page shows them through this. |
| 5084 | 1 | `private String curUsd(double localPerUsd)` | An exchange rate, the city's money per founding US$, written in today's units. |
| 5087 | 1 | `private String curIn(int k, double localPerUnit)` | ...the city's money per founding unit of the money k (its place in the eight, 0 the US$): a peg in its anchor's money. |
| 5090 | 1 | `private String usdNow(double amount)` | A sum of founding US$, written in today's units. |
| 5093 | 7 | `private double[] perUsdToday(double[] series)` | A history series of the city's money per founding US$ (the rate, the shadow), in today's units: every point times the US$'s unit (the series itself is kept as it was). |
| 5102 | 6 | `private int stagedAnchor(ForeignAccounts fx)` | The money the peg is kept in, staged or kept (WN4b): its index in the eight, the US$ (0) by default. |
| 5110 | 1 | `static String anchorMark(int k)` | A money's mark as the page shows it (WN4b): the US$'s as the page has always written it (Currency.FOREIGN_SYMBOL), the others' without the franc's trailing space: "€", "CHF" (pure). |
| 5113 | 1 | `private double rateIn(ForeignAccounts fx, int k)` | The float's rate today in the money k, D$ per unit of it: the rate over the money's US$ price (pure). |
| 5116 | 5 | `static String tieOwner(ForeignAccounts fx)` | Whose rate the tied dial stands over (WN4b): "the US's" for a peg kept in the US$, else the money's own name: "the euro's" (pure). |
| 5123 | 3 | `static String aimsOwner(ForeignAccounts fx)` | ...and the rate of the aim's line, which holds a band as well as a peg: the peg's anchor's under a peg, the US's under a band (pure). |
| 5128 | 1 | `private String curLocal(double thousands)` | Local money: "$2.4M", "−$725k". |
| 5131 | 4 | `static String curGap(double gap, String target)` | A gap of the shadow from its target in words: "8.5% weaker than the peg", "3.0% stronger than the centre", "level with the peg" (pure). |
| 5137 | 3 | `static String curMonths(double months)` | A number of months of imports in words: "1 month", "3 months", "1.5 months" (pure). |
| 5142 | 5 | `private<E extends Enum<E>> E stagedChoice(String key, E now, E[] all)` | The choice staged under `key`, or the one in force: an enum staged by its ordinal. |
| 5149 | 4 | `private<E extends Enum<E>> void choose(String key, E now, E pick)` | Stages a choice, or puts the staging back when it is the one in force; and draws the page again. |
| 5155 | 3 | `ForeignAccounts.Regime stagedRegime(ForeignAccounts.Regime now)` | The regime staged, or the one in force. |
| 5165 | 24 | `void currencyPage(VBox page)` | THE CURRENCY PAGE: the regime and what entering it does; the peg or the band, whichever is in force (a note when one is staged and not yet); who pays at the strong edge and what the dial aims at; and under a peg the d... |

### the pieces the currency page is built from (lines 5190-5291)

| line | len | member | says |
|---:|---:|---|---|
| 5193 | 10 | `private Label choiceChip(String name, boolean lit, Runnable pick)` | The chip of one choice: lit when it is the one staged or in force, a click picking it. |
| 5205 | 9 | `private VBox option(String name, String says, boolean lit, boolean inForce, Runnable pick)` | One option of a choice: its chip (lit when it is the one staged or in force), "in force" beside it when it is, and what it does underneath. |
| 5216 | 3 | `private static VBox fxCell(String label, String value, String line, String info)` | One figure on a panel, as the rate line's cells are: its label (with an (i) when `info` is given), its figure and a line under it. |
| 5221 | 12 | `private static VBox fxCell(String label, String value, String line, String info, String tone)` | ...its figure in the colour given: a verdict's where the figure is one (the gold cover under the law's). |
| 5235 | 9 | `private HBox stepper(String key, double now, double step, double lo, double hi, String down, String up)` | A figure's − and + steps, staged under `key` against what it is now; `down` and `up` say what each does. |
| 5246 | 5 | `private void restage(String key, double now, double to, double step, double lo, double hi, int epoch)` | A stepped value staged on the grid of its steps from what it is now, held between its limits, or put back when it is where it started. |
| 5258 | 3 | `private List<Node> currencyFoot(String label, Runnable apply, String...keys)` | The foot of a card of this page: Apply, and "Leave it as it is", once any of its keys is staged - and only theirs go when it is pressed, so a second card's staging survives the first one's Apply (applyFoot() drops the... |
| 5263 | 28 | `List<Node> currencyFootThen(String label, Runnable apply, Runnable again, String...keys)` | ...with what its buttons do once they have set or dropped what was staged (UX12): the central bank's page draws itself again, not Policy. |

### HOW THE D$ IS SET (lines 5292-5480)

| line | len | member | says |
|---:|---:|---|---|
| 5295 | 9 | `static String regimeSays(ForeignAccounts.Regime r)` | What each regime does, in a line (the board's own words). |
| 5306 | 18 | `String regimeInfo()` | The regime card's (i): the four ways, and what history says of a peg. |
| 5326 | 16 | `String regimeNow(ForeignAccounts fx)` | What the regime in force means now, in a line (pure). |
| 5344 | 14 | `String regimeEntering(ForeignAccounts fx, ForeignAccounts.Regime r)` | What entering a regime does, today (pure): a peg pegs at the rate of the day, a band centres on it. |
| 5365 | 1 | `String thinVaultWords(ForeignAccounts fx, ForeignAccounts.Regime want)` | The warning under a peg or a band that is staged and not in force (XR5; Jerus, "Warn on a thin vault"): the vault's months against a gap of BREAK_GAP, where doubt starts to break a peg (ForeignAccounts.monthsHoldingGa... |
| 5368 | 1 | `static String thinVaultWords(ForeignAccounts fx, ForeignAccounts.Regime want, String sym)` | ...with the city's money's mark handed in (pure: the harness reads it without a window). |
| 5371 | 16 | `static String thinVaultWords(ForeignAccounts fx, ForeignAccounts.Regime want, String sym, MoneyReform mr)` | ...and the moneys' units (CUR1) the vault's dollars are shown in: one that has not reformed is the founding's, as before (pure). |
| 5389 | 1 | `private static String cap(String word)` | A word with its first letter capital (pure). |
| 5392 | 11 | `private String regimeApplies(ForeignAccounts fx, ForeignAccounts.Regime r)` | The chip row's Apply button: what pressing it does. |
| 5405 | 10 | `String breakLine(ForeignAccounts fx)` | The last peg that broke and how many have, in words; null before the first (pure). |
| 5420 | 27 | `VBox regimeCard(ForeignAccounts fx, ForeignAccounts.Regime now, ForeignAccounts.Regime want)` | HOW THE D$ IS SET: the four regimes as chips with a line each, the one in force marked, a choice staged until Apply, and what entering it does. |
| 5449 | 6 | `void dropForOther(ForeignAccounts.Regime now, ForeignAccounts.Regime r)` | What a regime picked leaves nothing to apply to goes with the choice, here and on the central bank's page (UX12). |
| 5457 | 23 | `List<Node> regimeFoot(ForeignAccounts fx, ForeignAccounts.Regime now, ForeignAccounts.Regime want, Runnable again)` | The regime staged: its Apply and "Leave it as it is", or nothing while none is; the same on the central bank's page (UX12), which draws itself again. |

### THE PEG (lines 5481-5715)

| line | len | member | says |
|---:|---:|---|---|
| 5484 | 14 | `String pegInfo()` | THE PEG's (i): what holds it, how it breaks, and what a devaluation is. |
| 5500 | 9 | `private String pegAnchorInfo()` | What a peg kept in another money than the US$ adds to THE PEG's (i) (WN4b); nothing for the US$, so its text is what it was (pure). |
| 5511 | 7 | `String pegBreakWords(ForeignAccounts fx)` | The break sentence: what breaks a peg, this month's chance, and where the D$ would land (pure). |
| 5520 | 7 | `static String floorWords(double months)` | The vault's life at this pace, in words: "the floor in 8 months", "under its floor", "not falling" (pure). |
| 5529 | 25 | `private Node[] pegCells(ForeignAccounts fx, double held)` | The four figures under the peg: the shadow rate, what the vault did this month, the vault and its pace (pure of drawing). |
| 5562 | 25 | `private List<Node> anchorPicker(ForeignAccounts fx, boolean inForce)` | The money the peg is kept in (WN4b): a line saying whose it is ("PEGGED TO" under a peg, "TO BE PEGGED TO" while it is only chosen) and a chip for each of the eight that has a rate this month, lit for the one staged (... |
| 5594 | 63 | `VBox pegCard(ForeignAccounts fx, ForeignAccounts.Regime now)` | THE PEG (when it is in force; a short note when it is only staged): the peg with steps to devalue or revalue, the shadow rate, what the vault did this month, its cover and its pace to the floor, how a peg breaks, the ... |
| 5659 | 3 | `private static double[] curTail(double[] all, int from)` | The last CURRENCY_CHART_MONTHS months of a History series (aligned to the months), from the index `from`. |
| 5664 | 5 | `private static double[] curFlat(int n, double level)` | A flat line `n` months long: a level the chart draws across it. |
| 5671 | 8 | `private TimeChart curChart(List<Integer> months, List<TimeChart.Line> lines, TimeChart.Axis axis, double width, double height)` | A small chart of the given lines over `months`, on the left axis given. |
| 5681 | 4 | `private TimeChart.Line curLine(String key, String label, String colour, double[] values, java.util.function.DoubleFunction<Stri...` | One of the page's lines: History's series `key` over the last months, on the left axis, drawn in `colour`, read with `reads`. |
| 5687 | 28 | `Node pegCharts()` | Two small charts under a peg: the rate (the peg while it holds) beside the shadow, and the vault's cover with its floor marked. |

### THE BAND (lines 5716-5810)

| line | len | member | says |
|---:|---:|---|---|
| 5719 | 11 | `String bandInfo()` | THE BAND's (i): the three settings, the two edges and what the vault does at each. |
| 5732 | 19 | `String bandMonthWords(ForeignAccounts fx)` | What the band did this month in a line: the weak edge touched, the strong, or inside (pure). |
| 5758 | 33 | `VBox bandCard(ForeignAccounts fx, ForeignAccounts.Regime now)` | THE BAND (when it is in force; a short note when it is only staged): the centre, slope and width with steps, the two edges, what the band did this month, the shadow's gap from the centre, and the rate and the shadow o... |
| 5793 | 17 | `Node bandChart(ForeignAccounts fx)` | The rate and the shadow over the last CURRENCY_CHART_MONTHS months with today's two edges drawn flat across them, labelled "the band as set now". |

### THE GOLD STANDARD (lines 5811-6000)

| line | len | member | says |
|---:|---:|---|---|
| 5814 | 3 | `static boolean goldPriced(ForeignAccounts fx)` | Whether gold has a price this month, so the mint can be struck against it: the city has the world's file and has played a month (pure). |
| 5819 | 3 | `private String mintWords(double price)` | A mint price with the money's mark, to the four places the mint strikes at: "$20.6718" (pure). |
| 5824 | 4 | `private String goldPriceWords(ForeignAccounts fx)` | Gold's price this month, US$ an ounce, as Trade says it: "US$20.67 an ounce" (pure). |
| 5830 | 3 | `private double goldPar(ForeignAccounts fx)` | The par gold would be struck at: the one staged, else the day's rate times gold's price, D$ an ounce; NaN where gold has no price (pure). |
| 5835 | 7 | `String goldEntering(ForeignAccounts fx)` | What entering gold does today: strikes the mint at the par, and the rate that is against the US$ (pure). |
| 5844 | 3 | `private static String coverShare(double cover)` | The gold cover in words: "45.3%", or that there is no money to cover (pure). |
| 5849 | 7 | `static String coverPace(double months)` | How long the gold above the law's cover lasts at the last reprice's sales, in words (floorWords' style): "8 months" (to the law's cover), "under the law's cover", "not falling" (pure). |
| 5858 | 4 | `private static String signedUsd(double thousands)` | A US$ sum with a true minus: "US$1.2M", "−US$340k" (pure). |
| 5864 | 9 | `String goldInfo()` | THE GOLD STANDARD's (i): the mint, the points, the cover and the break. |
| 5875 | 13 | `String goldEventWords(ForeignAccounts fx, ForeignAccounts.GoldEvent e)` | What the US$ did on one of the dates of its own gold history, and what each answer does to the city's money, in a paragraph (pure). |
| 5890 | 20 | `private VBox goldDecision(ForeignAccounts fx)` | The US$'s decision, when one of its dates has opened it: the event, a paragraph, and the three answers (GD3). |
| 5916 | 45 | `VBox goldCard(ForeignAccounts fx, ForeignAccounts.Regime now)` | THE GOLD STANDARD (when it is in force; a short note when it is only staged): the mint price with steps to re-strike it, the centre and the gold points either side, gold's price; the cover against the law's, the gold ... |
| 5963 | 37 | `private VBox goldNote(ForeignAccounts fx)` | THE GOLD STANDARD while only staged: the par to strike, what the vault's gold would cover at it, and where to buy gold first. |

### WHO BUYS AT THE STRONG EDGE (lines 6001-6054)

| line | len | member | says |
|---:|---:|---|---|
| 6004 | 6 | `static String payerSays(ForeignAccounts.EdgePayer p)` | Each payer's line, under its chip: what paying that way does (star 6's own words). |
| 6012 | 6 | `static String payerApplies(ForeignAccounts.EdgePayer p)` | What the payer's Apply says: the chip's words, and that it buys at the strong edge. |
| 6020 | 8 | `static String payerInfo()` | WHO BUYS AT THE STRONG EDGE's (i). |
| 6030 | 24 | `VBox payerCard(ForeignAccounts fx)` | WHO BUYS AT THE STRONG EDGE (star 6): the two payers as chips, the default marked, what is owed now and what has been bought since founding. |

### WHAT THE DIAL AIMS AT (lines 6055-6177)

| line | len | member | says |
|---:|---:|---|---|
| 6058 | 13 | `String aimSays(DebtManager.Aim a)` | Each aim's line, from the model's constants (star 13). |
| 6073 | 14 | `String aimInfo()` | WHAT THE DIAL AIMS AT's (i). |
| 6089 | 1 | `boolean hasUsRate()` | Whether the city has the world file's policy rates (XR4), so the US's rate is the Federal Reserve's; false, and the US's rate is the world's own constant (pure). |
| 6092 | 1 | `String worldsRate()` | What the world's rate is called beside the dial: the US's where it is the Federal Reserve's, the world's where it is the constant (pure). |
| 6095 | 1 | `String worldName()` | ...and as a short word on the rate line: "US" or "world" (pure). |
| 6098 | 8 | `String usRateInfo()` | What the US's rate is this month, in words (pure): the Federal Reserve's policy rate, this month's figure, or the world's own constant for a city with no world file. |
| 6108 | 13 | `String aimDialNow(DebtManager.Aim a, ForeignAccounts fx)` | What each aim would set the dial to now, under the regime in force (pure): a rate; null for a rule that reads inflation before there is a year of prices to read. |
| 6123 | 4 | `String aimWouldSet(DebtManager.Aim a, ForeignAccounts fx)` | ...as a sentence: "It would set the dial to 3.10% now.", or that it has nothing to read yet. |
| 6135 | 42 | `VBox aimCard(ForeignAccounts fx)` | WHAT THE DIAL AIMS AT (star 13): inflation, the currency or a mix as chips, each with the dial it would set now under the regime in force; that it acts only with the autopilot on, with a door to where that is set; and... |

### THE DIAL UNDER A PEG (lines 6178-6258)

| line | len | member | says |
|---:|---:|---|---|
| 6181 | 16 | `String pegDialInfo()` | THE DIAL UNDER A PEG's (i): the tie, the spread, and the trinity. |
| 6199 | 6 | `String tiedWords(double dial, double spread, String plus, String minus)` | The tied dial in words: "2.50% = the US's 2.00% + the spread 0.50%" (the anchor's, "the euro's 2.00%", under a peg kept in another money; "the gold's spread" when the rule aims at the gold), or with the joiners "plus"... |
| 6207 | 3 | `double tiedNow(DebtManager market, ForeignAccounts fx)` | The tied dial now: the peg's (DebtManager.tiedRate()), or the gold's from the cover (goldRate()) under gold (pure). |
| 6219 | 39 | `VBox pegDialCard(ForeignAccounts fx)` | THE DIAL UNDER A PEG (star 5; the board's "the dial is still yours" became the tie): the dial as the US's rate plus the spread, the spread with quarter-point steps - or the rule's, with the autopilot aiming at the cur... |

### BUY OR SELL THE D$ (lines 6259-6294)

| line | len | member | says |
|---:|---:|---|---|
| 6262 | 15 | `String dealWords(ForeignAccounts fx)` | What a deal of DEAL_SHARE of a year's output would do to the rate, under the regime in force (pure). |
| 6279 | 7 | `String dealInfo()` | BUY OR SELL THE D$'s (i). |
| 6288 | 6 | `VBox dealCard(ForeignAccounts fx)` | BUY OR SELL THE D$: what a deal of 1% of a year's output would do, and a door to Trade's reserves, where the dealing is. |

### MONEY - the currency reform (lines 6295-6337)

| line | len | member | says |
|---:|---:|---|---|
| 6312 | 7 | `String reformInfo()` | P37. |
| 6322 | 7 | `static VBox priceTag(String what, String before, String after)` | One price tag: what it is, today, and after the reform in the accent. |
| 6331 | 6 | `static String afterName(Denomination unit, double factor, Currency money)` | What the city's money would be called after lopping by this factor. |

### PROMISES, redrawn for the panel (UX23, mockups 6 and 19) (lines 6338-6697)

| line | len | member | says |
|---:|---:|---|---|
| 6371 | 1 | **type** `record Whom(String key, String page, String icon, int level, String figure, String says, String line, List<...` | One row of the list by whom, worked out without drawing it (pure: the probe reads it as the page shows it): the promise's key and the sub-page it opens, its icon, the LEVEL of the alarm it is coloured by (2 red, 1 amb... |
| 6374 | 1 | `static String whomTone(int level)` | A level's colour: red 2, amber 1, the plain edge 0. |
| 6377 | 6 | `int pensionLevel()` | The pension's level (pure): what the hub's needs() raises it at - 2 a crisis (going short, or no pension), 1 eating out of savings, 0 covered or no pensioner household. |
| 6385 | 7 | `int needLevel(CityNeeds.Kind...kinds)` | The worst level among the city's needs of these kinds (CityNeeds.measure, the lines the strip's circles and the drawer read). |
| 6394 | 9 | `int unaffordableCourses()` | How many courses cost more than anybody can carry (the hub's own count: a burden at Education.MAX_BURDEN). |
| 6408 | 89 | `List<Whom> whom()` | The six rows, worst first (pure): by the level of the alarm each is coloured by, then by what it cost last month, the fixed order (the hungry, seniors, the out of work, the sectors, the sick, the students) breaking a ... |
| 6499 | 9 | `void promisesPage(VBox page)` | The page: the switch, and under it the list by whom with what a payslip loses, or the money as a flow. |
| 6510 | 4 | `void chooseView(String view)` | The switch pressed: the page, redrawn for the other view. |
| 6516 | 11 | `VBox promisesWhom()` | BY WHOM: the six rows, worst first, each a door to its sub-page. |
| 6529 | 13 | `VBox howTheyAre(Whom w)` | How they are doing: the figure and its words in the level's colour, and the line under them (the row's, and the docked page's outcome card, by the same getter's figures). |
| 6544 | 8 | `VBox outcomeCard(Whom w)` | A promise's page docked starts from the outcome (mockup 6): its row's icon and how they are doing, in the level's own edge. |
| 6554 | 28 | `VBox whomRow(Whom w, boolean open)` | One row: its icon in the level's colour, how they are doing, what it cost last month, and under them the dials that keep the promise; a card that is a door to the sub-page, marked while its page is open beside the panel. |
| 6584 | 31 | `VBox payslipCard(TaxPolicy live)` | WHAT A PAYSLIP LOSES (moved here from Taxes' old Wage page): the wage tax and the three premiums on one bar, each a door - the premiums to their dials. |
| 6621 | 38 | `VBox promisesMoney()` | THE MONEY: the six promises' last month as one flow, under the head it sums to and over the zeros it does not draw. |
| 6666 | 11 | `static String zeroIcon(String key)` | A promise or source's icon, for a zero's pill. |
| 6679 | 4 | `void promiseDoor(String door)` | A node's or a zero's door: a promise's sub-page, or Finances for the treasury (PromisesFlow's own door names). |
| 6685 | 6 | `Node side(Node...cards)` | Cards side by side in the wide sheet, one column in the panel (UX23): a card in the panel is as wide as the page. |
| 6693 | 4 | `Node quietHead(String title, String info, String quiet)` | A section's head with its quiet words at the right in the wide sheet, and under it, wrapped, in the panel (a line of words that is never cut has no room beside a title there). |

### PROMISES - the pension (lines 6698-6904)

| line | len | member | says |
|---:|---:|---|---|
| 6730 | 1 | **type** `record Month(String word, String says, String tone)` | What a household's month means, in one of three forms (0.7.27, P42): its chip's word, its sentence and its verdict colour. |
| 6733 | 15 | `Month pensionerMonth()` | A pensioner household's month (pure: the probe reads it). |
| 6749 | 48 | `void pensionPage(VBox page)` |  |
| 6803 | 3 | `String payrollBasis(EconomyManager em, String payroll)` | What a card's figures off the wages stand against, as its caption (EIF1): last month's payroll, and while none has run that there is none - a city before its first month, on the opening policies (ui/OpeningPolicies) a... |
| 6811 | 3 | `static String seniorsBasis(EconomyManager em)` | What the seniors' figures stand against (EIF1): those who live here, and with none that there are none. |
| 6816 | 3 | `static String claimantsBasis(Unemployment u)` | What EI's figures stand against (EIF1): the claimants as they stand, and with none that there are none. |
| 6821 | 3 | `double insuredMaximum(Unemployment u)` | The insured maximum (EIF1): the month's own, and before the first month has struck one what today's unskilled wage makes it. |
| 6826 | 12 | `VBox contributionCard(EconomyManager em, TaxPolicy policy)` | WHAT WORKERS PAY IN (P-4): the contribution, its own Apply; collected, covered, out of the treasury and a payslip before and after (M3: struck on the wage bill, so a dial at nothing previews something - B9). |
| 6840 | 19 | `DoubleFunction<List<Effect>> contributionEffects(TaxPolicy policy)` | The contribution's effects at any value of its thumb (pure: the probe reads them). |
| 6861 | 19 | `VBox pensionDialCard(EconomyManager em, TaxPolicy policy, HouseholdBalance bal)` | WHAT SENIORS RECEIVE (P-5): the pension, of the FOUNDING unskilled wage (B10, D9), its own Apply; each senior, paid, out of the treasury and what one pensioner household would have. |
| 6882 | 22 | `DoubleFunction<List<Effect>> pensionEffects(TaxPolicy policy)` | The pension's effects at any value of its thumb (pure: the probe reads them). |

### PROMISES - the out of work and the students (2026-09-11) (lines 6905-6958)

| line | len | member | says |
|---:|---:|---|---|
| 6928 | 3 | `static String cost(double v)` | Money a line takes out of the treasury, a surplus with a true minus: "$2.5M", "−$1.0M". |
| 6932 | 26 | `void outOfWorkPage(VBox page)` |  |

### PROMISES - food (0.7.45; the UI spec's 2.3 and D6) (lines 6959-7177)

| line | len | member | says |
|---:|---:|---|---|
| 6971 | 7 | `void foodPage(VBox page)` |  |
| 6980 | 18 | `VBox whoGoesWithoutIn(Runnable shops)` | WHO GOES WITHOUT in the panel (UX23): Pieces.whoGoesWithout's card with its figure wrapped, since "under 0.01% of the people measured ate less than a basket" is wider than the panel. |
| 7000 | 15 | `VBox aidList(List<AidRow> rows)` | WHO WOULD GET IT's rows in the panel: a row a household kind, its name and the baskets it got, a bar of them, and who is in it under. |
| 7017 | 6 | `String foodStatus(double share)` | The dial card's status (pure: the probe reads it): who a voucher would go to at the last sale's price. |
| 7032 | 15 | `VBox foodAssistanceCard(TaxPolicy policy)` | FOOD ASSISTANCE (0.7.43; its own tab since 0.7.45), its own Apply: the treasury's voucher toward an eligible household's baskets - what it would have paid at the last sale, the households who would hold one, the baske... |
| 7049 | 11 | `DoubleFunction<List<Effect>> foodEffects(TaxPolicy policy)` | The food assistance dial's effects at any value of its thumb (pure: the probe reads them). |
| 7062 | 1 | **type** `record AidRow(int row, String name, double got, String gotWords, String figures)` | One row of WHO WOULD GET IT, worked out without drawing it (pure: the probe reads them). |
| 7065 | 18 | `List<AidRow> aidRows()` | WHO WOULD GET IT's rows: every household row a voucher would reach or did, most eligible first. |
| 7089 | 6 | `static String basketShare(double share)` | Baskets got per basket needed, as a row says it: "got 0.58 of a basket", "got every basket", "got no basket" for nothing, and a share too small for two places in words ("got almost no basket"). |
| 7097 | 18 | `VBox whoWouldGetIt()` | WHO WOULD GET IT (the UI spec's 2.3 item 3): a row a household kind, its baskets got per basket needed, who a voucher reaches. |
| 7117 | 11 | `VBox eiPremiumCard(EconomyManager em, TaxPolicy policy)` | What workers pay for EI (E-3), its own Apply: raised, and what EI and the grants take from the treasury. |
| 7130 | 8 | `DoubleFunction<List<Effect>> eiPremiumEffects(TaxPolicy policy)` | The EI premium's effects at any value of its thumb (pure: the probe reads them). |
| 7140 | 15 | `VBox eiBenefitCard(EconomyManager em, TaxPolicy policy, Unemployment u)` | What EI replaces (E-3), its own Apply: the pool's bill, a claimant's cheque and the treasury's share, struck on the pool (M5). |
| 7157 | 4 | `String eiNow(Unemployment u, double benefit)` | What the EI dial's figure is, and the cover's is not (UX23, Checks to settle 6): the claimants as they stand times today's cheque, where the cover and the Promises list print last month's books. |
| 7167 | 10 | `DoubleFunction<List<Effect>> eiBenefitEffects(TaxPolicy policy)` | The EI benefit's effects at any value of its thumb (pure: the probe reads them). |

### PROMISES - the clinic's price, and a premium (2026-09-19) (lines 7178-7375)

| line | len | member | says |
|---:|---:|---|---|
| 7203 | 1 | **type** `record Corner(String word, String says)` | The corner the city is in (P62): its chip's word, and its sentence. |
| 7205 | 23 | `Corner corner()` |  |
| 7230 | 8 | `String coverWords()` | P63's line: what the fees and the premium cover - or that the service cost nothing (B19: it read "Fees cover 0% of the cost" in a city with fees and no cost). |
| 7239 | 41 | `void healthPage(VBox page)` |  |
| 7282 | 16 | `String turnedAwayInfo()` | P64, both layers. |
| 7300 | 26 | `VBox feeCard(Healthcare care, TaxPolicy policy)` | WHAT A PATIENT PAYS (S-4), its own Apply: the break-even marked on the dial, the three fees, the fees at full and the treasury's share - at full service both sides (B13). |
| 7328 | 18 | `DoubleFunction<List<Effect>> feeEffects(TaxPolicy policy)` | The care fee's effects at any value of its thumb (pure: the probe reads them). |
| 7348 | 17 | `VBox healthPremiumCard(EconomyManager em, Healthcare care, TaxPolicy policy)` | WHAT EVERY WAGE PAYS (S-5), its own Apply: raised, and the treasury's share. |
| 7367 | 8 | `DoubleFunction<List<Effect>> healthPremiumEffects(TaxPolicy policy)` | The health premium's effects at any value of its thumb (pure: the probe reads them). |

### PROMISES - the schools: the price of a place, who pays it, and the (lines 7376-7915)

| line | len | member | says |
|---:|---:|---|---|
| 7427 | 1 | `static String schoolKey(EducationType kind)` | The staged key of one school kind's own price (0.7.6): "tuitionScale:UNIVERSITY". |
| 7430 | 1 | `static String scaleWords(double scale)` | A tuition scale as the page writes it: "x1.00". |
| 7433 | 13 | `static String grantWords(TaxPolicy.GrantBasis basis, double amount, double level)` | The grant in words, for a line that names it: "15% of an unskilled wage a month". |
| 7448 | 8 | `static String basisName(TaxPolicy.GrantBasis basis)` | What a basis is called on its chip. |
| 7458 | 4 | `static String amountWords(TaxPolicy.GrantBasis basis, double amount, double level)` | How a basis's amount reads on its dial: dollars, or a percentage of the thing it is a share of. |
| 7491 | 3 | `double stagedScaleOf(TaxPolicy policy, EducationType kind)` | The scale a preview prices one kind of school at: its own lever if staged, else every school at once if that is, else what it is (0.7.6). |
| 7495 | 48 | `void schoolsPage(VBox page)` |  |
| 7545 | 5 | `static List<EducationType> schoolKinds()` | The nine kinds a school can be, in EducationType order: everything bar NONE (TaxPolicy's own list, which it keeps to itself). |
| 7552 | 4 | `Lever register(Lever lever)` | A dial on this page, registered so the tray can name and apply it. |
| 7558 | 4 | `Lever kindLever(EducationType kind, TaxPolicy policy)` | One kind's own price, as a lever. |
| 7564 | 2 | **type** `record Course(EducationType kind, double now, double then, boolean standing, double places, double students...` | One course's row, worked out without drawing it: its burden now and staged, whether a school of it stands, and its four figures. |
| 7568 | 11 | `List<Course> courses(Education schools, TaxPolicy policy, double[] places)` | The nine courses (pure: the probe reads them): what a place costs a family as a share of a month's wage, at the city's price and share and at the staged ones (PolicyPreview.schoolBurden()). |
| 7581 | 18 | `VBox burdenRows(Education schools, TaxPolicy policy, double[] places)` | WHO CAN AFFORD A PLACE: the nine as bars on 0 to 100% of a month's wage with a tick at MAX_BURDEN, red past it; each opens into its own price. |
| 7601 | 66 | `HBox courseRow(Course c, double scale, boolean shown, Runnable toggle)` | One course: its name ("▸ its price"), its bar - red past the line where nobody enrols - with the staged burden a ghost, its figure, and "no school" when none stands. |
| 7675 | 28 | `VBox kindCard(Course c, TaxPolicy policy)` | One kind's own price, opened in place (K-3): its dial - greyed with nothing standing, since a price for a school the city does not have moves nothing today, though every school at once still sets it - its places, stud... |
| 7705 | 16 | `DoubleFunction<List<Effect>> kindEffects(Course c, TaxPolicy policy)` | A kind's own price's effects at any value of its thumb (pure: the probe reads them). |
| 7723 | 7 | `VBox shareCard(Lever lever, Education schools, TaxPolicy policy)` | The city's share of tuition (K-1, registered): what households pay and what the city waives before and after, and THE BUDGET. |
| 7732 | 14 | `DoubleFunction<List<Effect>> shareEffects(TaxPolicy policy)` | The city's share's effects at any value of its thumb (pure: the probe reads them). |
| 7748 | 11 | `VBox schoolsMonthCard(Education schools)` | THE SCHOOLS THIS MONTH (K-2), footing: staff and buildings, less what households paid, is the net cost; the tuition waived beside it in grey, outside the sum (B17, D13). |
| 7761 | 14 | `VBox everySchoolCard(Lever lever, TaxPolicy policy)` | Every school at once (K-3, registered): its dial ("a price per school" until moved, once the nine have parted), what the courses are billed and households pay, and THE BUDGET. |
| 7777 | 13 | `DoubleFunction<List<Effect>> everySchoolEffects(TaxPolicy policy)` | Every school's price's effects at any value of its thumb (pure: the probe reads them). |
| 7792 | 20 | `String grantInfo(TaxPolicy policy)` | P53, with its figures. |
| 7820 | 41 | `VBox grantCard(TaxPolicy policy)` | What a student is granted (K-5, registered): the basis as chips - a chip stages the basis AND today's grant re-expressed in its unit, so the switch alone changes nothing until the amount moves - and the amount's dial ... |
| 7863 | 15 | `DoubleFunction<List<Effect>> grantEffects(TaxPolicy policy)` | The grant's amount's effects at any value of its thumb (pure: the probe reads them). |
| 7891 | 14 | `VBox loanCard(Lever lever, TaxPolicy policy)` | What the loan costs them afterwards (K-6, registered): what is owed and repaid, and a month's interest and THE BUDGET before and after (HouseholdBalance.studentInterestAt()). |
| 7907 | 8 | `DoubleFunction<List<Effect>> loanEffects(TaxPolicy policy)` | The loan rate's effects at any value of its thumb (pure: the probe reads them). |

### PROMISES - the standing subsidies (lines 7916-8043)

| line | len | member | says |
|---:|---:|---|---|
| 7938 | 22 | `void subsidyPage(VBox page)` |  |
| 7962 | 5 | `String subsidyStatus(Sector sector)` | What a sector's subsidy says of it: protected or not, and what it was paid last month. |
| 7969 | 4 | `void toggleSubsidy(Sector sector)` | A sector's toggle, which applies at once. |
| 7975 | 14 | `HBox subsidyOutcome(BusinessDebtManager credit)` | The subsidies' outcome: how many of the sectors are protected, what the treasury paid last month, and how many cannot borrow. |
| 7991 | 14 | `HBox subsidyRow(Sector sector, boolean on, String status, boolean blocked)` | A sector's row in the panel: its icon and name, its status under it, what it was paid last month at the right, the lockout's tag, and its toggle. |
| 8007 | 9 | `GridPane openingSubsidies(int across)` | The same cards on the opening policies (FO2): a toggle is staged, for Start to set, where the page's applies at once. |
| 8018 | 15 | `private GridPane sectorGrid(int across, java.util.function.Function<Sector, VBox> draw)` | A card a sector, `across` of them side by side. |
| 8035 | 8 | `private VBox subsidyCard(Sector sector, boolean on, String status, boolean blocked, Runnable toggle)` | A sector's card: protected or not in words, the lockout's tag, and its toggle. |

