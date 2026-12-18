# PolicyScreen.java - 8,102 lines · 490 methods · 158 constants · interface

`ham/citybuildersim/ui/PolicyScreen.java` - generated 2026-12-18 by CodeMap; line numbers are as of that run.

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

**Uses:** [Palette](Palette.md) (610), [Kept](Kept.md) (389), [ForeignAccounts](ForeignAccounts.md) (223), [TaxPolicy](TaxPolicy.md) (174), [Icons](Icons.md) (136), [PolicyPreview](PolicyPreview.md) (94), [DebtManager](DebtManager.md) (69), [Ladder](Ladder.md) (69), [FloorView](FloorView.md) (52), [PromisesFlow](PromisesFlow.md) (48), [Money](Money.md) (39), [CityNeeds](CityNeeds.md) (34), [BankRules](BankRules.md) (29), [LabourMarket](LabourMarket.md) (27), [Education](Education.md) (25), [Currency](Currency.md) (25), [EducationType](EducationType.md) (24), [Sector](Sector.md) (24), [EconomyManager](EconomyManager.md) (21), [ZoningScreen](ZoningScreen.md) (19), [WageBand](WageBand.md) (19), [HouseholdBalance](HouseholdBalance.md) (15), [DecisionLog](DecisionLog.md) (13), [ResearchScreen](ResearchScreen.md) (12), [CreditRules](CreditRules.md) (12), [TimeChart](TimeChart.md) (12), [Pieces](Pieces.md) (11), [HouseholdAccounts](HouseholdAccounts.md) (10), [Bank](Bank.md) (10), [CareType](CareType.md) (10)... and 45 more

**Used by (32):** [AlertsScreen](AlertsScreen.md), [BooksBench](BooksBench.md), [BorrowBench](BorrowBench.md), [CentralBankScreen](CentralBankScreen.md), [CentralDials](CentralDials.md), [CreditRulesPane](CreditRulesPane.md), [FinancesScreen](FinancesScreen.md), [FirstHourBench](FirstHourBench.md), [FoundingScreen](FoundingScreen.md), [Frame](Frame.md), [GovernmentPanel](GovernmentPanel.md), [GovernmentScreen](GovernmentScreen.md), [HoldingsRulesPane](HoldingsRulesPane.md), [InfrastructureScreen](InfrastructureScreen.md), [KeptBench](KeptBench.md), [LandScreen](LandScreen.md), [MoneyBench](MoneyBench.md), [NeedsBar](NeedsBar.md), [OpeningBench](OpeningBench.md), [OpeningPolicies](OpeningPolicies.md), [PagePictures](PagePictures.md), [PanelBench](PanelBench.md), [PeopleScreen](PeopleScreen.md), [Pieces](Pieces.md), [PolicyBench](PolicyBench.md), [ResearchScreen](ResearchScreen.md), [SchoolingProbe](SchoolingProbe.md), [ServicesScreen](ServicesScreen.md), [SummaryScreen](SummaryScreen.md), [TradeScreen](TradeScreen.md), [UserInterface](UserInterface.md), [ZoningScreen](ZoningScreen.md)

## Sections

| line | section |
|---:|---|
| 113 | POLICY (0.7.36; redrawn by UX23): THE FRAME |
| 556 | · the four figures |
| 640 | THE STAGED SET. |
| 792 | THE LADDER |
| 891 | · a sector's own rate (TXS1) |
| 943 | · the staged set, through a copy |
| 1073 | · the tray |
| 1153 | · a dial that keeps its own Apply |
| 1217 | · the screen's own pieces |
| 1468 | THE HUB (UX23, mockup 1; 0.7.36's four area cards and WHAT IS BITING until then) |
| 1532 | · · food: who ate less than a basket |
| 1543 | · · pensions: seniors a pension does not feed |
| 1555 | · · research: nobody at it |
| 1565 | · · the wage floor |
| 1576 | · · who is shut out: ONE row |
| 1591 | · · tuition |
| 1610 | · · the pension is mostly general revenue |
| 1618 | · · subsidies |
| 1628 | · · the rule and trust: ONE row |
| 1648 | · · the peg and the gold (XR2, the study's alerts) |
| 1673 | · · the money itself |
| 1681 | · · at the stops |
| 1694 | · · zoning (FW8) |
| 2104 | CREDIT (UX23, mockup 5): where the bank stands and the rule that binds it; each bank rule on a track (the law's knob,... |
| 2284 | · an area card (Zoning's and Research's own, no longer on the hub) |
| 2332 | · what is biting |
| 2363 | · · the wage floor |
| 2378 | · · who is shut out |
| 2389 | · · tuition |
| 2411 | · · pensions |
| 2420 | · · subsidies |
| 2434 | · · the price of money |
| 2453 | · · trust in the bank (0.7.45) |
| 2465 | · · the peg (XR2, the study's alerts) |
| 2495 | · · the money itself |
| 2503 | · · at the stops |
| 2524 | · · zoning (FW8) |
| 2546 | TAXES (0.7.36; THE FOUR TAXES until then) |
| 2582 | · THE PAGE: Policy › Taxes (UX23) |
| 3091 | · FUEL (0.7.103) |
| 3150 | · PORT DUES (FR4) |
| 3235 | · PROFIT, SALES, WAGE, PROPERTY |
| 3456 | · WHO PAYS (UX23) |
| 3464 | · DOCKED BESIDE THE PANEL (UX23, slice 18; mockups 3 and 6) |
| 3840 | WAGES - the floor |
| 4002 | THE LINE (UX23): one scale with its zones, its marks and a knob, drawn for Wages' floor and for each of Credit's bank... |
| 4257 | WAGES, redrawn for the panel (UX23, mockup 4), top to bottom: who the floor reaches first; the floor as a knob on one... |
| 4376 | · the floor's figures and their dates (WGB1, REV-WGB1) |
| 4719 | MONEY - the policy rate (its words and ladders; The dials draw it) |
| 4893 | · HOW STRICT (0.7.52): the dial beside the target - DebtManager's HOW STRICT |
| 5042 | · THE ANCHOR AND THE CURRENCY'S LEVEL (0.7.45) |
| 5137 | MONEY - the currency (XR2, 2026-10-22) |
| 5313 | · the pieces the currency page is built from |
| 5428 | · HOW THE D$ IS SET |
| 5595 | · THE PEG |
| 5817 | · THE BAND |
| 5903 | · THE GOLD STANDARD |
| 6088 | · WHO BUYS AT THE STRONG EDGE |
| 6136 | · WHAT THE DIAL AIMS AT |
| 6255 | · THE DIAL UNDER A PEG |
| 6331 | · BUY OR SELL THE D$ |
| 6367 | MONEY - the currency reform |
| 6407 | PROMISES, redrawn for the panel (UX23, mockups 6 and 19) |
| 6761 | PROMISES - the pension |
| 6970 | PROMISES - the out of work and the students (2026-09-11) |
| 7024 | PROMISES - food (0.7.45; the UI spec's 2.3 and D6) |
| 7249 | PROMISES - the clinic's price, and a premium (2026-09-19) |
| 7443 | PROMISES - the schools: the price of a place, who pays it, and the |
| 7978 | PROMISES - the standing subsidies |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 136 | `PolicyScreen.TAXES` | `"Taxes", WAGES = "Wages", CREDIT = "Credit", PROMISES = "Transfers", RESEARCH...` | The areas, by what kind of lever each is - Jerus picked the grouping: the taxes, the wage floor, the bank's rules (UX23's Credit, which took Money's Bank rules page), the promises and what the city's researchers have ... |
| 140 | `PolicyScreen.AREAS` | `{ TAXES, WAGES, CREDIT, PROMISES, RESEARCH }` | Policy ends with these five areas, in this order: the hub's tiles and the head's chips. |
| 143 | `PolicyScreen.AREA_ICONS` | `{ Icons.COIN, Icons.STAFF, Icons.SAFE, Icons.POPULATION, Icons.FLASK }` | ...and each one's icon: the coin, the staff, the safe, the people, the flask. |
| 151 | `PolicyScreen.OLD_DOORS` | `{ MONEY }` | The area that stays reachable only by its old doors, open(MONEY, page): Money's rate and reform landed on The dials with UX22, so their names open there (onTheDials); its one page left is the currency's anchor - the p... |
| 195 | `PolicyScreen.POLICY_HOME` | `"Taxes"` | The Taxes area's first page, its one page (UX23): where a door to the taxes lands, and the page the shell resets to. |
| 203 | `PolicyScreen.POLICY_TAX_PAGES` | `{ POLICY_HOME, "Who pays", "Fuel duty", "Port dues", "Capital gains" }` | Taxes' pages (UX23): the one page, Policy > Taxes, and the four it opens from its rows and its take: who pays (the four taxes on one list, by a switch), the fuel duty, the port dues and the capital gains. |
| 205 | `PolicyScreen.FLOOR_PAGE` | `"The floor"` | Wages' page (UX23): the floor, redrawn for the panel. |
| 220 | `PolicyScreen.POLICY_WAGE_PAGES` | `{ FLOOR_PAGE }` |  |
| 222 | `PolicyScreen.CURRENCY_PAGE` | `"The currency"` | Money's middle page (XR2): how the D$ is held - its regime, the peg or the band, who pays at the strong edge, what the dial aims at. |
| 224 | `PolicyScreen.POLICY_MONEY_PAGES` | `{ CURRENCY_PAGE }` | Money's one page left (UX23 after UX22): the policy rate and the currency reform are set on The dials, and open() sends their names there (onTheDials). |
| 226 | `PolicyScreen.RATE_PAGE` | `"The policy rate", REFORM_PAGE = "Currency reform"` | The names of Money's two pages that left for The dials: their old doors land on its rows. |
| 228 | `PolicyScreen.BANK_RULES_PAGE` | `"Bank rules"` | Credit's page (UX23): the bank's rules, the central bank's rules for its holdings and the rules for lending to households, moved from Money's Bank rules page; a later slice redraws it. |
| 229 | `PolicyScreen.POLICY_CREDIT_PAGES` | `{ BANK_RULES_PAGE }` |  |
| 231 | `PolicyScreen.PROMISES_HOME` | `PROMISES` | Promises (UX23): the one page, Policy > Promises, a list by whom and the flow of its money; the six sub-pages are today's six pages, each opened from a row (or a node of the flow). |
| 232 | `PolicyScreen.POLICY_PROMISE_PAGES` | `{ PROMISES_HOME, "Pensions", "Out of work", "Food", "Health", "Schools", "Sub...` |  |
| 235 | `PolicyScreen.TAX_ICONS` | `{ Icons.COIN, Icons.POPULATION, Icons.ofTax("fuel"), Icons.ofTax("port"), Ico...` | Each page's icon on its tab, in the pages' order (the crane for the port dues, FR4). |
| 237 | `PolicyScreen.WAGE_ICONS` | `{ Icons.STAFF }` | ...Wages' floor (the qualification ladder moved to Services > Education > After school, UX20). |
| 239 | `PolicyScreen.MONEY_ICONS` | `{ Icons.EXCHANGE }` | ...Money's one page: the two arrows for the currency (XR2). |
| 241 | `PolicyScreen.CREDIT_ICONS` | `{ Icons.BANK }` | ...Credit's one page: the bank. |
| 243 | `PolicyScreen.PROMISE_ICONS` | `{ Icons.POPULATION, Icons.CANE, Icons.STAFF, Icons.FOOD, Icons.HEALTH, Icons....` | ...and the promises': the people for the list, the cane, the briefcase, food, health, the schoolhouse and the sector icon for the subsidies (the page's own list, then each row's). |
| 252 | `PolicyScreen.FRAME_CHROME` | `200` | How much of the stage the fixed frame takes above the page's scroller - the head, the tabs and the four figures - until it is laid out and its own height read. |
| 255 | `PolicyScreen.STAGE_REST` | `36` | What the menu spends around the frame and the page: its padding over and under them and the gap between, and four pixels of slack (BankScreen's, for the same frame). |
| 258 | `PolicyScreen.TRAY_CHROME` | `90` | How tall the staged tray is taken to be until it is laid out. |
| 261 | `PolicyScreen.PAGE_LEAST` | `100` | The least height the page keeps over the tray, a few lines: at the smallest window, 1280 x 720, a tray of many changes needs the rest, with its fold open in the panel or stacked laid wide (REV-TXS1-B: at 220 px Apply ... |
| 298 | `PolicyScreen.SCREEN` | `"showPolicyMenu"` | The window's name for this tab while it is on show (UserInterface.currentScreen). |
| 511 | `PolicyScreen.BOUND_TO_FRAME` | `"policy.frame", BOUND_TO_SCROLLER = "policy.scroller", TRAY_NODE = "policy.tr...` | The keys in a kept scroller's properties for the frame its height is bound to, the tray on show and its height, and in a kept page's for the scroller its width is bound to (frameOver()). |
| 515 | `PolicyScreen.NO_TRAY` | `new Object()` | Stands in the scroller's properties for "no tray" (a properties map takes no null). |
| 518 | `PolicyScreen.LEAD_INFO` | `"Select a policy area to review the current settings.Preview a change before ...` | The tab's (i): the landing's lead, and the banner's line that every dial is a proposal (P1). |
| 744 | `PolicyScreen.INCOME_TAXES` | `{ "profit", "sales", "wage" }` | The three income taxes' names in their keys, profit · sales · wage. |
| 818 | `PolicyScreen.STEP_INCOME` | `.0025` | A quarter of a point - every rate that moves off the income tax. |
| 821 | `PolicyScreen.STEP_PROPERTY` | `.0005` | A twentieth of a point - property, where a quarter is a quarter of the tax. |
| 824 | `PolicyScreen.EVERY_TAX` | `"income"` | The staged key of "Every tax at once" on the Everything page - the one city rate's key, which is what that rate became in 0.7.4. |
| 1044 | `PolicyScreen.BUDGET_INFO` | `"Last month's surplus or deficit, and what it would be with this change: ever...` | THE BUDGET's (i). |
| 1049 | `PolicyScreen.BUDGET_ESTIMATE` | `"Last month's balance plus the estimated change at current activity." + " Ban...` |  |
| 1055 | `PolicyScreen.SUBSIDY` | `"subsidy:"` |  |
| 1076 | `PolicyScreen.TRAY_INFO` | `"Apply all changes together.Estimates hold activity constant.Leaving discards...` | P20, the tray's (i). |
| 1404 | `PolicyScreen.SPLIT_OF` | `"policy.split"` | The key in a node's properties for the box and share its width is bound to (split()). |
| 1485 | `PolicyScreen.BANK` | `"Bank", BUILD = "Build"` | The doors that are not Policy's: the central bank's dials (Bank › Central bank › The dials), and a category of Build. |
| 1511 | `PolicyScreen.DIALS_WORDS` | `"The dials · Bank"` | The rule's and trust's one row's button: the central bank's page, said to be another tab in its words. |
| 1903 | `PolicyScreen.MOVED_RATE` | `new Door(BANK, CentralDials.RATE), MOVED_ZONING = new Door(ZONING, ZoningScre...` | The hub's two links for the line that says where Money and Zoning went: The dials on Bank (UX22), and the Land office's Zoning (UX21; open() sends Zoning's names there). |
| 2045 | `PolicyScreen.RECENT_DECISIONS` | `3` | How many of the latest decisions the hub lists. |
| 2111 | `PolicyScreen.ON_THE_BANK` | `{ BankRules.Dial.CAPITAL_MINIMUM, BankRules.Dial.COUNTERCYCLICAL, BankRules.D...` | The bank rules drawn on a track, in the order the page shows them: the bank's own (LE1's large-exposure limit among them: the most one borrower group may owe against the bank's capital), then the window's (the page's ... |
| 2113 | `PolicyScreen.THE_WINDOW` | `{ BankRules.Dial.WINDOW_SPREAD, BankRules.Dial.WINDOW_LIMIT }` |  |
| 2115 | `PolicyScreen.ON_BORROWERS` | `{ BankRules.Dial.MORTGAGE_DTI, BankRules.Dial.MORTGAGE_LTC, BankRules.Dial.BU...` | ...and the rules that bear on borrowers, which are BankRules' too: the mortgage's debt to income and loan to cost, and business credit. |
| 2118 | `PolicyScreen.TICK_BANK` | `Palette.GOOD, TICK_TARGET = Palette.TEXT_MUTED` | The colours of a track's ticks: the bank today, and its own target. |
| 2265 | `PolicyScreen.NOTHING_BINDING_INFO` | `"Review current settings below.Alerts appear here when a policy needs attenti...` | P2: what the hub says when nothing is binding. |
| 2297 | `PolicyScreen.TAX_RAMP` | `{ Palette.MONEY_DARK, Palette.MONEY, Palette.MONEY_LIGHT, Palette.RAMP_REST }` | The money ramp the four taxes are drawn in, profit to property (the spec's 3.1): darker to lighter, then the rest. |
| 2306 | `PolicyScreen.TAX_NAMES` | `{ "Profit", "Sales", "Wage", "Property" }` | The four taxes by name, profit to property: their cards, the bar's parts and their pages. |
| 2569 | `PolicyScreen.CAVEAT` | `"Nothing here knows that the new rate changes what anybody does next month - ...` | What every preview on the tab owes the player, in one sentence (P21, the one every preview ended with until 0.7.36): behind each card's (i), once. |
| 2573 | `PolicyScreen.CAVEAT_LINE` | `"Struck on this month's books; behaviour is not projected."` | The caveat's line on a card. |
| 2585 | `PolicyScreen.WHO_PAYS_PAGE` | `"Who pays", FUEL_PAGE = "Fuel duty", GAINS_PAGE = "Capital gains"` | The Taxes area's sub-pages, each a door from the page: who pays, the fuel duty and the capital gains (the port dues' is PORT_DUES_PAGE). |
| 2588 | `PolicyScreen.TOGETHER` | `"taxes:together"` | What is kept open on Taxes while the game runs (openLines): the optional single-rate control under All three. |
| 2591 | `PolicyScreen.TAX_ROW_OF` | `"policy.tax.row", TAX_ROW_OPEN = "policy.tax.row.open", TAX_ROW_WORDS = "poli...` | The bench reads the tax, open mark, words, reading and door to Who pays. |
| 2595 | `PolicyScreen.TOGETHER_ROW` | `"together"` | The together row's name in those properties and in the bench. |
| 2598 | `PolicyScreen.MIN_BAR_SHARE` | `.02` | The smallest share of its scale a bar is drawn at: a part under it would be a stub the eye takes for a fault, so it is not drawn and its figure says what it is. |
| 2601 | `PolicyScreen.PANEL_DIAL` | `400` | How wide a dial is drawn in the panel, its effects stacked under it (the panel is Frame.PANEL_WIDTH wide, less the frame's room and a card's). |
| 2728 | `PolicyScreen.OTHER_TAXES` | `"taxes:other", OTHER_LABEL = "Fuel duty, port dues, capital gains and farmland"` | Which other taxes and which rate estimates the player left open. |
| 2731 | `PolicyScreen.TAX_DIAL` | `252, TAX_DOOR = 90` | Width of the rate control and of its link, so all four tracks line up. |
| 2734 | `PolicyScreen.PAYER_DIAL` | `282` | One row in the narrower dock. |
| 3087 | `PolicyScreen.EVERY_TAX_INFO` | `"The plus and minus buttons on All three change each rate by one step." + "Us...` | P5: every tax at once, its (i). |
| 3094 | `PolicyScreen.FUEL_DUTY` | `"fuelDuty"` | The staged key of the fuel duty dial (0.7.103, batch P4; Jerus's A7). |
| 3097 | `PolicyScreen.FUEL_DUTY_STEPS` | `100` | The number of steps across the fuel duty's range. |
| 3100 | `PolicyScreen.FUEL_INFO` | `"A duty a litre on the petrol the drivers buy at the pump, paid to the treasu...` | The fuel duty's (i). |
| 3107 | `PolicyScreen.FUEL_CAVEAT` | `"Uses last month's litres sold.Drivers may switch to transit."` | The fuel duty's caveat, whole. |
| 3153 | `PolicyScreen.PORT_DUES_PAGE` | `"Port dues"` | The Taxes area's page of the port dues dial (FR4; the dial and its collection are FR3's, TaxPolicy.getPortDues() and sectors.PortDivision). |
| 3156 | `PolicyScreen.PORT_DUES` | `"portDues"` | The staged key of the port dues dial (FR4). |
| 3159 | `PolicyScreen.PORT_DUES_STEP` | `TaxPolicy.MAX_PORT_DUES / 40` | One step of the port dues' ladder: a fortieth of the dial's top, so the default (1) and the top are both on a step. |
| 3173 | `PolicyScreen.PORT_DUES_CAVEAT` | `"Uses last month's tonnage.Higher handling charges can reduce shippers' profi...` | The port dues' caveat, whole. |
| 3237 | `PolicyScreen.PROFIT_INFO` | `"Sectors pay tax on profits.A sector that makes a loss pays no profit tax, " ...` |  |
| 3240 | `PolicyScreen.SALES_INFO` | `"Sectors charge sales tax on what they sell and deduct the tax they paid on p...` |  |
| 3243 | `PolicyScreen.WAGE_INFO` | `"Employers deduct wage tax from pay.Jobs are grouped into pay bands by the ed...` |  |
| 3245 | `PolicyScreen.PROPERTY_INFO` | `"Owners pay annual property tax on the assessed value of land and buildings "...` |  |
| 3248 | `PolicyScreen.PROPERTY_STEP_INFO` | `"One step is 0.05 percentage points.The other taxes use 0.25 points." + "Rais...` |  |
| 3251 | `PolicyScreen.REFUND_INFO` | `"The city refunds the difference when tax credits on purchases exceed tax on ...` |  |
| 3254 | `PolicyScreen.ROLL_INFO` | `"City power and water plants are exempt.Higher land prices can raise assessme...` |  |
| 3257 | `PolicyScreen.SALES_SCALED` | `"For a sector with a positive current rate, the estimate scales last month’s ...` |  |
| 3262 | `PolicyScreen.BASE_INFO` | `"The city rate is the base rate for this tax.Sectors and pay bands keep " + "...` |  |
| 3280 | `PolicyScreen.OFFSET_INFO` | `"The dial shows the rate paid.The city keeps the difference in percentage poi...` | P9, the offsets' note. |
| 3347 | `PolicyScreen.BANK_INFO` | `"Set the bank’s profit tax rate under Retail.Tax on this month’s profit is du...` | The bank's line (B5, D12). |
| 3470 | `PolicyScreen.WHO_DOCK` | `"policy-who-pays", PROMISE_DOCK = "policy-promise-"` | The dock's page keys (PageDock.show: the Kept scopes of its cards are keyed by it): Who pays', and a promise's by its name. |
| 3473 | `PolicyScreen.DOCK_DIAL` | `PageDock.WIDTH - 72` | The dock's usable width for a dial: the dock less a card's padding and the room beside it (PANEL_DIAL's is the panel's). |
| 3476 | `PolicyScreen.DOCK_GROUND` | `"-fx-padding: 12; -fx-background-color: " + Palette.PANEL + "; -fx-background...` | The ground of a docked page's cards (PanelPieces.dockCard's look): a page's loose heads and lines stand inside it, not at the dock's edge over the map. |
| 3748 | `PolicyScreen.OPENED_CARD_ROOM` | `new javafx.geometry.Insets(2, 0, 8, 34)` | The room round a card opened in place under its row (a kind of school's price): one object (KP2b), set where it is not that already (Pieces.vMargin), since setMargin asks the box for a layout whatever it is given. |
| 3751 | `PolicyScreen.OPENED_CARD_ROOM_DOCKED` | `new javafx.geometry.Insets(2, 0, 8, 0)` | ...docked beside the panel (slice 18) it has no indent: the dock is no wider than the panel's card, and the dial is laid for the room inside the list's card. |
| 3783 | `PolicyScreen.FARMLAND_INFO` | `"Relief reduces the share of farmland value subject to property tax." + "As l...` |  |
| 3786 | `PolicyScreen.FARMLAND_CAVEAT` | `"The estimate uses today’s land price.It excludes future changes in farming."` |  |
| 3882 | `PolicyScreen.FLOOR_INFO` | `"The monthly minimum wage applies to public and private jobs." + "Expenses ar...` | P22, the floor's (i). |
| 3887 | `PolicyScreen.PINNED_WORDS` | `"At least one skill level is oversupplied AND cannot get any cheaper, so " + ...` | P23, three forms (WG1): a band pinned with people spare AND paid the floor itself - the binding minimum wage. |
| 3892 | `PolicyScreen.PINNED_ABOVE_WORDS` | `"At least one skill level is oversupplied and paid as little as the market " ...` | ...a band pinned with people spare at the market's own bottom, above the floor: the floor is under them. |
| 3896 | `PolicyScreen.FREE_WORDS` | `"No skill level is pinned against the floor, so the labour market is " + "cle...` | ...no band pinned and nobody paid the floor. |
| 3933 | `PolicyScreen.FLOOR_CAVEAT_SHORT` | `"No migration · Wage adjustment ≈ 1 year"` | The line under the floor's effects (WGB1: it said only the year's, and the year's alone was counted). |
| 3936 | `PolicyScreen.FLOOR_CAVEAT` | `"Next month, each job pays at least the minimum wage in effect then." + "If y...` | P24; WGB1 the next month's hold. |
| 3942 | `PolicyScreen.FLOOR_DIAL_SHARE` | `.45` | The dial's column takes this share of the page beside the gauges' column. |
| 3945 | `PolicyScreen.FLOOR_DIAL_LEAST` | `450` | The dial's column is not let shrink under this: its 380 px dial, or its Apply bar (240 px and 170 and the gap between), and the card's padding. |
| 3948 | `PolicyScreen.ABOVE_GOING_NOTE` | `"What a floor above the going rate cost, measured: raising it 20% at month 24...` | What the study measured of a floor over the going rate, said under the dial while the floor it shows is over it. |
| 3953 | `PolicyScreen.GOING_INFO` | `"Base pay is the unskilled wage when labour supply matches demand." + "The mi...` | The gauge against the going rate, behind its (i): what the three zones are, from FloorView's constants. |
| 3957 | `PolicyScreen.ZONE_NEVER_WORDS` | `"Below " + pct0(FloorView.NEVER_UNDER) + " of base pay, the market minimum is...` | The first zone of the gauge against the going rate, named under it. |
| 3960 | `PolicyScreen.ZONE_GLUT_WORDS` | `"At " + pct0(FloorView.NEVER_UNDER) + "–" + pct0(FloorView.ALWAYS_OVER) + " o...` | ...the second. |
| 3963 | `PolicyScreen.ZONE_ALWAYS_WORDS` | `"Above " + pct0(FloorView.ALWAYS_OVER) + " of base pay, the minimum wage can ...` | ...the third. |
| 3966 | `PolicyScreen.AVERAGE_INFO` | `"The Kaitz index compares the minimum wage with average pay." + "The shaded r...` | The gauge against the average wage, behind its (i). |
| 3970 | `PolicyScreen.JOB_PAYS_INFO` | `"Take-home pay uses the set minimum wage and the lowest wage band’s deduction...` | The card of what a full-time floor job pays for, behind its (i). |
| 3974 | `PolicyScreen.COVER_WORDS` | `"Below 100%, take-home pay falls short of living costs."` | ...the sentence under the cover figure. |
| 3977 | `PolicyScreen.NEAR_INFO` | `"These shares use filled jobs.Both groups compare current pay with the set mi...` | The card of who is near the floor, behind its (i). |
| 3980 | `PolicyScreen.TIE_INFO` | `"Price indexation adjusts the minimum wage with the cost of living." + "Wage ...` | The card that ties the floor, behind its (i). |
| 3985 | `PolicyScreen.FLOOR_TIE` | `"floor:tie"` | The key a staged choice of the floor's tie is kept under until its Apply. |
| 3988 | `PolicyScreen.GAUGE_PX` | `400` | The width a gauge is taken to be when its tick names are kept apart: the narrowest it is in a page of a laptop's width. |
| 3991 | `PolicyScreen.NAME_CHAR_PX` | `5.5` | The width of a tick's name per letter at the caption size. |
| 3994 | `PolicyScreen.NAME_GAP_PX` | `8` | The room left between two tick names under a gauge. |
| 3997 | `PolicyScreen.WALK_SHOWN` | `.01` | A wage's walk is marked on the ladder only when its target is this share of the wage away: nearer is the width of the bar's own end. |
| 4000 | `PolicyScreen.FORMAT` | `Formats.INSTANCE` | The formats that write a number that may not be one as a dash. |
| 4007 | `PolicyScreen.LINE_ROOM` | `1.12` | How much room the wage line keeps past its furthest mark, as a multiple of it: the marks stay in the line whatever floor is staged, and a floor past it is held at its end. |
| 4013 | `PolicyScreen.LINE_NAME_GAP` | `6` | How far a line's names sit from each other along the line before one goes a row down, in pixels, and how many rows of names a line holds at most (WGB1: four, from three, so the wage line's four wages that a young city... |
| 4014 | `PolicyScreen.LINE_ROWS` | `4` |  |
| 4033 | `PolicyScreen.Line.INSET` | `Ladder.Marks.INSET` | Half the slider's thumb, as Ladder's marks take it: the scale starts and ends this far in. |
| 4034 | `PolicyScreen.Line.ROW` | `13, BAND = 12, KNOB = 18` |  |
| 4264 | `PolicyScreen.LINE_NEVER` | `"Below " + pct0(FloorView.NEVER_UNDER), LINE_GLUT = "Can bind in a labour sur...` | The three zones' names on the wage line, as the going-rate gauge named them. |
| 4379 | `PolicyScreen.SET` | `" set", FROM_NEXT_MONTH = " from next month"` | A date on a floor figure: the setting, and the floor the month strikes from it. |
| 4382 | `PolicyScreen.PAID_TITLE` | `FloorView.PAID_LIMIT.toUpperCase(java.util.Locale.ROOT)` | The title over the count (REV-WGB1: it said PAID THE FLOOR, and counts those paid under it): FloorView.PAID_LIMIT, as the sentence under the knob says it. |
| 4742 | `PolicyScreen.TARGET_STEP` | `.005` | One step of the target's ladder (0.7.4): half a point. |
| 4745 | `PolicyScreen.HOLDINGS_STEP` | `.10` | One step of the holdings' ladder (0.7.6): ten points of the term paper, the chips' own spacing. |
| 4748 | `PolicyScreen.CEILING_STEP` | `1` | One step of the ceiling's ladder (0.7.6): a month of revenue, the unit the chips are in. |
| 4774 | `PolicyScreen.REAL_INFO` | `"The currency follows this one: a dial under the inflation people expect is a...` | P28's second half: the real differential - against the inflation people expect since 0.7.42 (the UI spec's B9). |
| 4780 | `PolicyScreen.REAL_DIAL_INFO` | `"The dial less the inflation people expect: what saving at the dial earns " +...` | The dial's own real rate (0.7.45): REAL_INFO's first half, for the dial alone. |
| 4847 | `PolicyScreen.HAND_INFO` | `"Jerus's autopilot: the rule can hold the dial.Every month, before anything i...` | P32. |
| 4851 | `PolicyScreen.REPRICE_INFO` | `"This does not reprice a single bond the city has already sold - every " + "c...` | P34: the dial card's caveat. |
| 4954 | `PolicyScreen.QE_LINE` | `"Buys term paper only: it reaches prices through what people own and through ...` | How QE reaches prices, in one plain line on the holdings card (0.7.45; the UI spec's D20). |
| 5026 | `PolicyScreen.CEILING_INFO` | `String.format("When the treasury runs dry the central bank advances the gap i...` | P36. |
| 5053 | `PolicyScreen.ANCHOR_INFO` | `"What people expect prices to do decides what they do next.Wages are asked " ...` | THE ANCHOR's (i): Expectations, in a player's words. |
| 5169 | `PolicyScreen.XR_REGIME` | `"xr:regime", XR_PAYER = "xr:payer", XR_AIM = "xr:aim", XR_PEG = "xr:peg", XR_...` | The staged keys of the currency page: the regime, who pays at the strong edge and what the dial aims at by ordinal; the peg; the band's centre, slope and width; the spread over the anchor's rate under a peg; the money... |
| 5174 | `PolicyScreen.PEG_STEP` | `.01` | One step of the peg's chips: a hundredth of the peg, up to devalue and down to revalue. |
| 5177 | `PolicyScreen.MINT_STEP` | `.01` | One step of the mint price, D$ an ounce: a hundredth of it, up to devalue and down to revalue. |
| 5180 | `PolicyScreen.CENTRE_STEP` | `.01` | One step of the band's centre: a hundredth of it. |
| 5183 | `PolicyScreen.SLOPE_STEP` | `.005, WIDTH_STEP =.005` | One step of the band's slope and of its width: half a point. |
| 5186 | `PolicyScreen.SPREAD_STEP` | `.0025` | One step of the spread over the US's rate: a quarter of a point. |
| 5189 | `PolicyScreen.CURRENCY_CHART_MONTHS` | `60` | The months the currency page's charts show: five years. |
| 5192 | `PolicyScreen.COVER_CHART_TOP` | `12` | The most months of import cover the vault's chart draws: a year. |
| 5195 | `PolicyScreen.DEAL_SHARE` | `.01` | The size of a deal the BUY OR SELL card weighs, a share of a year's output. |
| 6422 | `PolicyScreen.BY_WHOM` | `"By whom", THE_MONEY = "The money"` | The switch's two views, and their icons. |
| 6423 | `PolicyScreen.PROMISE_VIEWS` | `{ BY_WHOM, THE_MONEY }` |  |
| 6424 | `PolicyScreen.PROMISE_VIEW_ICONS` | `{ Icons.POPULATION, Icons.COIN }` |  |
| 6430 | `PolicyScreen.WHOM_OF` | `"policy.whom"` | The key in a row's properties for the promise it is, in PromisesFlow's words (the bench reads the order drawn). |
| 6433 | `PolicyScreen.WHOM_OPEN` | `"policy.whom.open"` | ...and on the row whose page is open beside the panel (slice 18), true. |
| 6681 | `PolicyScreen.PAYSLIP_INFO` | `"The base wage tax excludes wage band adjustments.The other deductions are th...` | The payslip card's (i). |
| 6725 | `PolicyScreen.MONEY_FLOW_INFO` | `"Each band shows how much a source on the left funds a programme on the right...` | The flow's (i). |
| 6784 | `PolicyScreen.COVER_INFO` | `"The rest is general revenue - the same pot the schools and the hospitals " +...` | P41 and P47. |
| 6871 | `PolicyScreen.NO_PAYROLL` | `"No wage is paid here yet, so there is no payroll to count these on."` | payrollBasis() with no wage paid. |
| 6887 | `PolicyScreen.ESTIMATE_LIMITS` | `"Estimates exclude changes in behaviour."` |  |
| 6987 | `PolicyScreen.EI_INFO` | `"EI only pays the first twelve months, so a long bust costs less in EI than "...` | P57. |
| 7235 | `PolicyScreen.EI_NOW_INFO` | `"This estimate uses current claimants and benefits.The summary above and the ...` | The EI dial's "now", said whole: against the books the cover and the list print. |
| 7488 | `PolicyScreen.EVERY_SCHOOL` | `"tuitionScale"` | The staged key of "Every school at once" on the Schools page - the one tuition scale's key, which is what that scale became in 0.7.6. |
| 7491 | `PolicyScreen.TUITION_STEP` | `.05` | One step of every price-of-a-place ladder: a twentieth of the founding table. |
| 7531 | `PolicyScreen.SHARE_INFO` | `"The city's share of every course fee.Households pay the rest out of a " + "m...` | P48. |
| 7538 | `PolicyScreen.BURDEN_INFO` | `String.format("At %.0f%% of a month's wage nobody enrols at all: a red bar is...` | P49. |
| 7544 | `PolicyScreen.PRICE_INFO` | `"The founding tuition table times this, before the city's share comes off." +...` | P50. |
| 7552 | `PolicyScreen.SCHOOL_CAVEAT` | `"Uses current enrolment and course prices.Lower tuition can raise enrolment a...` | P51/P52: the schools' preview caveat. |
| 7944 | `PolicyScreen.LOAN_INFO` | `"Charged on a graduate's balance while they repay it, and on nothing while " ...` | P55. |
| 7950 | `PolicyScreen.LOAN_CAVEAT` | `"Uses current balances.Monthly principal stays at 1/114 of the balance.Intere...` | P56. |
| 7993 | `PolicyScreen.SUBSIDY_INFO` | `"The city covers monthly losses, even in default, so the sector keeps its cap...` | P69. |

## Fields (state)

| line | field | says |
|---:|---|---|
| 86 | `private final UserInterface ui` | The window this screen draws into: its game, its root, its clearMenu(). |
| 89 | `final ZoningScreen zoning` | The Zoning area's pages (0.7.109, batch Z2): drawn there, staged and applied through this screen's set and tray. |
| 92 | `final ResearchScreen research` | The Research area's pages (R5): drawn there from this screen's pool, under this screen's four figures and tray. |
| 101 | `final Kept.Pool pool` | The nodes this screen made at its last draw, handed back to it at the next - zoning's pages too, which draw from it (KP6; study UP4, docs/studies/spec-screens-in-place.md). |
| 193 | `String policyArea` | The area open, one of AREAS, or null for the hub. |
| 196 | `String policyPage` |  |
| 246 | `final Set<String> openLines` | What the player has opened - a fold, a payer's own dial, the folded zero payers - by key, so a redraw on the clock leaves it open (Land's rule: kept while the game runs, not saved; the spec's D15). |
| 249 | `private javafx.scene.control.ScrollPane body` | The page's scroller. |
| 656 | `final java.util.LinkedHashMap<String, Double> policyStaged` |  |
| 660 | `private final java.util.HashMap<String, Integer> stagedIn` | The money's epoch each staged value was worked out in (REV-CUR1 delta 4): written with it by stage(), and asked at every Apply (stagedCurrent()). |
| 668 | `final java.util.LinkedHashMap<String, Lever> stagedLevers` | Every lever a staged key was registered by, kept while the key stays staged (TXS1-B). |
| 679 | `final java.util.LinkedHashMap<String, Lever> policyLevers` | Every dial DRAWN this pass, by key. |
| 3459 | `String whoTax` | The tax Who pays shows, one of TAX_NAMES: set by the door that opens the page (homeOf's third word, a part of the take, the refund's button) and by the switch. |
| 3479 | `private boolean docking` | Whether a card of the dock is being drawn: the widgets a page lays for the panel's width are laid for the dock's. |
| 3544 | `final Map<String, PayerPlace> drawn` |  |
| 3552 | `final List<BandLine> rows` |  |
| 3553 | `Label count, none` |  |
| 4036 | `private double min, max` |  |
| 4037 | `private List<Zone> zones` |  |
| 4038 | `private List<Mark> marks` |  |
| 4039 | `private String knobName` |  |
| 4040 | `private boolean amber` |  |
| 4041 | `private final List<Region> zoneBars` |  |
| 4042 | `private final List<Label> zoneNames` |  |
| 4044 | `private final List<Tooltip> tips` | Each tick's tooltip, null where its name is drawn. |
| 4046 | `private final List<Tooltip> zoneTips` | Each zone's tooltip, null where its name is drawn (REV-WGB1: a zone too narrow for its name gives it to the tooltip, never cut). |
| 4047 | `private Region knobDot, band` |  |
| 4048 | `private Label knobLabel` |  |
| 6427 | `String promisesView` | The view the page shows: kept while the game runs, so the clock's redraw leaves it as the player chose it. |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 83 | 8020 | **type** `final class PolicyScreen` | The Policy tab: every number the city sets for itself - the taxes, the wage floor, the price of money and the promises - each a dial with what it would do beside it, on a hub of four area cards and the levers that are... |
| 94 | 5 | `PolicyScreen(UserInterface ui)` |  |
| 104 | 3 | `void forget()` | Every node is made new at the next draw: another city opened (UserInterface.anotherCity()). |
| 109 | 3 | `void leaveCity()` | Another city opened (UserInterface.leaveTheLastCity()): nothing is staged. |

### POLICY (0.7.36; redrawn by UX23): THE FRAME (lines 113-555)

| line | len | member | says |
|---:|---:|---|---|
| 154 | 3 | `static boolean onTheDials(String area, String page)` | Whether an old door names Money's policy rate or its reform (or Money with no page), which are set on The dials now (UX22): open() lands there. |
| 159 | 3 | `static String dialsRow(String page)` | ...and the row of The dials it lands on: the reform's, or the rate's. |
| 170 | 21 | `static String[] homeOf(String area, String page)` | Where a thing that has moved now lives: the area and page an old door's names stand for (UX23's moves, docs/studies/ux19/d/moves.md). |
| 208 | 3 | `boolean redrawn()` | Whether the page open is drawn in the panel (UX23): Taxes, Wages, Credit, Promises and Research are; Money's and Zoning's pages are old doors. |
| 213 | 1 | `boolean oldDoorPage()` | Whether the page open is an old door's (UX23), drawn in the wide sheet: Money's and Zoning's pages. |
| 216 | 3 | `static boolean oldDoorPage(String area, String page)` | ...and any area and page, by the name they are reached by (homeOf's answer). |
| 264 | 4 | `static boolean firstPage(String area, String page)` | Whether a page is its area's own page, the one its tile opens, in an area of {@link #AREAS} (UX23): the path line ends at the area ("Policy › Wages"), as an area is one page now; a sub-page ("Policy › Taxes › Who pays... |
| 270 | 12 | `static String[] pagesOf(String area)` | The pages of an area, in their tabs' order. |
| 284 | 12 | `static String[] iconsOf(String area)` | ...and their icons. |
| 305 | 4 | `void showPolicyMenu()` | The tab's entry point: the hub, or the area and page open. |
| 316 | 85 | `void drawPage()` | The page itself, put in the window through setPage(): what keepMenu runs as a kept draw from the pool, and what KeptBench runs kept and built new for KeptCheck - the hub, or the area and page `policyArea` and `policyP... |
| 403 | 7 | `void openHub()` | The hub, at its top. |
| 412 | 24 | `void open(String area, String page)` | An area, on its first page or the one named, at its top (every door on this tab, and the shell's). |
| 441 | 3 | `static boolean onTheRates(String area, String page)` | Whether a page is one of a tax's two places, Taxes or Who pays (TXS1-B): a move goes with the player between them, by a row's door, the dock's × or a tab, since the tray names it on either (REV-TXS1-B: "By sector ›" c... |
| 446 | 1 | `void openArea(String area)` | An area's first page: a chip in the head. |
| 449 | 1 | `void openPage(String page)` | A page of the open area: a tab. |
| 456 | 3 | `private void toTop()` | The page on show scrolled to its top (KP6): a door or a chip draws its page from the top, and another page is a scope of its own with a scroller of its own, which opens there; but the page a door names may be the one ... |
| 465 | 44 | `private void frameOver(VBox frame, VBox page, Region tray)` | The fixed frame over a scrolling page and, when one is given, the tray under it: the page as tall as what is left between them (BankScreen's frame, with a foot). |
| 521 | 18 | `static String areaInfo(String area)` | Each area's (i): what it holds (the landing's row blurbs until 0.7.36). |
| 545 | 10 | `HBox head()` | The head: "Policy" with the money blue's swatch and nothing at its right on the hub - the tiles are the way in (UX23) - or the breadcrumb "Policy › Taxes" with "Policy" a way back to the hub and the five areas as chip... |

### the four figures (lines 556-639)

| line | len | member | says |
|---:|---:|---|---|
| 559 | 1 | **type** `record Cell(String label, String value, String note, String tone, String where)` | One figure of the strip, worked out without drawing it: its label, its figure, its note, its colour, and where its click goes. |
| 568 | 25 | `List<Cell> vitalCells()` | THE FOUR (pure: the probe reads them as the strip shows them). |
| 595 | 11 | `HBox vitals()` | The strip: the four as limit cells, each a door. |
| 608 | 7 | `static String ratesWords(TaxPolicy p)` | The rates in words: "15.00% on income · 1.50% a year on property", or the three once they have parted (B2: two places, as Money.pct2() says). |
| 617 | 4 | `static int needLevel(List<CityNeeds.Need> needs, CityNeeds.Kind kind)` | A NEEDS YOU row's level by its kind, in the list measured once a draw: 0 when it is not listed. |
| 623 | 3 | `static String levelTone(int level)` | A level's colour: plain, amber near the line, red past it. |
| 628 | 1 | `TaxPolicy policy()` | The city's policy. |
| 631 | 3 | `double taxRaised()` | Every tax line the city collected last month - CityNeeds' own sum since 0.7.24, which NEEDS YOU's TREASURY line reads too. |
| 636 | 3 | `int pinnedBands()` | Wage bands pinned to the floor with people spare in them - CityNeeds' count since 0.7.24, NEEDS YOU's WAGES line's. |

### THE STAGED SET. (lines 640-791)

| line | len | member | says |
|---:|---:|---|---|
| 683 | 7 | **type** `record Lever(String key, String name, double current, Ladder.Grid grid, java.util.function.DoubleFunction<S...` | One dial: what it is, where it can go, how to read it, how to set it. |
| 686 | 1 | `double min()` _(in PolicyScreen.Lever)_ |  |
| 687 | 1 | `double max()` _(in PolicyScreen.Lever)_ |  |
| 688 | 1 | `double step()` _(in PolicyScreen.Lever)_ |  |
| 691 | 1 | `boolean isStaged(String key)` |  |
| 693 | 4 | `double staged(String key, double current)` |  |
| 699 | 1 | `void stage(String key, double value)` | A value staged as worked out now: read off the city, or let go by a hand that took it in today's units (Ladder). |
| 705 | 7 | `void stage(String key, double value, int epoch)` | ...worked out in the money's `epoch`: a step or a chip drawn then. |
| 714 | 6 | `void unstage(String key)` | ...and a base key put back to what the city charges parts the together key as well, so the other two keep what it staged; the together key put back puts the three back. |
| 725 | 11 | `Lever leverOf(String key)` | The lever of a staged key, drawn or not: the one drawn this pass; a tax's own rate or the three together built afresh (a part of the together move staged where no row is drawn has no other); else the one it was staged... |
| 738 | 4 | `private void keepStagedLevers()` | Every staged key's lever drawn this pass is kept for it, and a key no longer staged keeps none. |
| 746 | 4 | `static boolean isIncomeBase(String key)` |  |
| 752 | 12 | `private void splitTogether()` | The together key staged is parted into the three: each it would move is staged on its own at its value, as the Unlink door did, in the money it was staged in. |
| 765 | 5 | `void dropProposal()` |  |
| 772 | 6 | `void dropStale()` | The staged values worked out before a reform - what a step or a chip held across it put back - dropped, with the inbox's one line. |
| 783 | 8 | `boolean stagedCurrent(String...keys)` | Whether these staged values - every one, with no keys - are of today's money (Game.current()): the gate every Apply passes, the tray's, a dial's own and the currency foot's, so a value put back by a press held across ... |

### THE LADDER (lines 792-890)

| line | len | member | says |
|---:|---:|---|---|
| 827 | 1 | `static String baseKey(String tax)` | The staged key of one income tax's own base (0.7.4): "base:profit", "base:sales" or "base:wage". |
| 835 | 9 | `Ladder ladderOf(Lever lever)` | A registered dial's Ladder, wired to the staged set: the lever goes in the register the tray names and applies from, the thumb sits at what is staged, and every move goes through propose(). |
| 846 | 4 | `static String stepWord(double step)` | How one step reads on a tax page's ends line: in points of the rate. |
| 851 | 3 | `static double bounded(double value, Lever lever)` |  |
| 862 | 6 | `void propose(Lever lever, double value)` | A dial has been moved to a value. |
| 878 | 5 | `boolean changesAtCurrent(Lever lever)` | Whether a lever still changes something at the value it reads as current (0.7.4): "Every tax at once" once the three income bases have parted. |
| 885 | 5 | `String nowReads(Lever lever)` | What a lever reads today, in words: its current value, or "three rates" and "a price per school" for the every-tax and every-school levers once they have parted; a sector's (a band's) own dial, the rate it pays today. |

### a sector's own rate (TXS1) (lines 891-942)

| line | len | member | says |
|---:|---:|---|---|
| 894 | 3 | `static boolean isOffsetKey(String key)` | Whether a staged key is a sector's (a band's) own move off its tax's city rate: "profit:retail", "sales:", "prop:", "wage:NONE". |
| 899 | 7 | `static double offsetRate(TaxPolicy p, String key)` | The rate a sector (a band) pays on a policy, by its own dial's key: the model's effective rate, its ends and all. |
| 912 | 1 | `String offsetReads(String key, double offset)` | How a sector's (a band's) own dial reads at a move off the city's rate: the rate that move gives, with everything else staged (TXS1: "15.00% → 1.50%"). |
| 915 | 8 | `static double cityRate(String which, TaxPolicy p)` | A tax's city rate on a policy: Profit, Sales, Wage or Property (a year's). |
| 925 | 3 | `static String pointsOff(double offset)` | A move off the city's rate in words, "13.50 points under" or "0.05 points over". |
| 933 | 6 | `static String againstCity(double offset, double city, double rate)` | Where a sector's own rate stands against its tax's city rate: "13.50 points under the city's 15.00%", or "At the city's 15.00%."; where the model holds the rate at an end of its range ("held at 0.00%"), the move is ke... |
| 941 | 1 | `static String ownRateTitle(String name)` | An opened row's card's name: "CONSTRUCTION'S OWN RATE", "UTILITIES' OWN RATE". |

### the staged set, through a copy (lines 943-1072)

| line | len | member | says |
|---:|---:|---|---|
| 957 | 35 | `static void onCopy(TaxPolicy p, String key, double v)` | What a staged key sets, on any policy: the one place a key is read as a dial for the preview (0.7.36). |
| 994 | 1 | `TaxPolicy stagedPolicy()` | The city's policy with everything staged put through a copy - every key in the order it was moved, and the grant's basis and amount together. |
| 997 | 17 | `TaxPolicy stagedPolicyWith(String key, double value)` | ...and one key at a value of the caller's on top (a dial card's thumb, while it is dragged). |
| 1016 | 5 | `TaxPolicy with(String key, double value)` | The city's policy with one key moved and nothing else: a dial with its own Apply previews its own move. |
| 1023 | 4 | `TaxPolicy.GrantBasis stagedBasis(TaxPolicy live)` | The grant's basis as staged, else the city's. |
| 1029 | 1 | `double stagedShare()` | The city's share of tuition as staged (Education's dial, not the policy's). |
| 1032 | 3 | `PolicyPreview.Budget stagedBudget()` | THE BUDGET under everything staged: PolicyPreview's (M8). |
| 1037 | 5 | `Effect budgetEffect(TaxPolicy after, double share)` | THE BUDGET as an effect row, before and after a policy and a share of the caller's. |
| 1053 | 1 | `static String subsidyKey(Sector sector)` | The staged key of a sector's standing subsidy (FO2): the opening policies stage it, where the Subsidies page sets it at once. |
| 1061 | 11 | `void applyOpening()` | The staged set put on the city, for the opening policies' Start (FO2): each dial through the setter its card's own Apply calls, each sector through the Subsidies page's, in the order they were moved; then the set is e... |

### the tray (lines 1073-1152)

| line | len | member | says |
|---:|---:|---|---|
| 1084 | 32 | `Region tray()` | The staged tray (the spec's 3.0): on the pages whose dials batch - the taxes' and the schools' - once anything is staged: a chip a change that comes out with its ×, THE BUDGET before and after the set, and Apply and D... |
| 1118 | 1 | **type** `record TrayItem(String key, String words)` | One staged change as the tray lists it: its key, and "Wage tax 15.00% → 16.00%". |
| 1121 | 10 | `List<TrayItem> trayItems()` | Each staged change the tray lists, in the order moved (pure: the probe reads them). |
| 1136 | 6 | `String heldMove(String key, double v)` | A sector's (a band's) staged move where the rate it gives is held at an end of its range (the city's rate staged under the move): " (15.25 points under)", so the chip names what Apply keeps; anything else, nothing (RE... |
| 1144 | 8 | `void applyStaged()` | Each staged value through its own dial's setter, drawn on this pass or not, then the set is empty. |

### a dial that keeps its own Apply (lines 1153-1216)

| line | len | member | says |
|---:|---:|---|---|
| 1175 | 9 | `Ladder ownLadder(String key, double current, Ladder.Grid grid, DoubleFunction<String> label)` | The lever itself: a Ladder (0.7.6) that STAGES a change rather than making one, for a dial that keeps its own Apply - the wage floor, the policy rate, the pension's two, EI's two, the clinic's two, the fare on Infrast... |
| 1190 | 18 | `HBox applyBar(String label, Runnable apply)` | Apply, or put it back (0.7.34's action button since 0.7.36: a GO in the money blue that says what it sets, and "Leave it as it is" beside it). |
| 1213 | 3 | `List<Node> applyFoot(String key, String label, Runnable apply)` | The foot of a card whose dial keeps its own Apply: the bar once its key is staged, nothing before. |

### the screen's own pieces (lines 1217-1467)

| line | len | member | says |
|---:|---:|---|---|
| 1220 | 3 | `static Label words(String text, double size, String tone)` | Words that wrap, at a size, in a colour. |
| 1225 | 7 | `static Label words(String text, double size, String tone, String more)` | ...with more style after the words' own, set with it in one call (KP2b: a style set twice at a draw is written twice at each). |
| 1234 | 6 | `static Label figure(String text, double size, String tone)` | A figure that is never cut, at a size, in a colour. |
| 1246 | 5 | `String struckWords(String what)` | A Pe-struck price's sentence for an (i) (0.7.45; the UI spec's D13): the level its founding figure is struck at this month - never set against the index, which an old save's level of 1 would misread. |
| 1253 | 20 | `static HBox cardHead(String svg, String colour, String title, String info, Node right)` | A card's head: its icon in a square tinted in its colour, its title in capitals, an (i) when `info` is not null, and at its right `right` (null: nothing) - BankScreen's. |
| 1275 | 5 | `static VBox card(Node...rows)` | A card on Build's ground: RAISED, radius 8, a 1 px edge, padding 12. |
| 1282 | 6 | `private static VBox cardBody(Node...rows)` | A card's rows, and no style yet: card() sets the plain one, doorCard(go, rows) the door's, each once. |
| 1290 | 4 | `static String cardStyle(String edge)` | The card's ground, with its edge in a colour. |
| 1296 | 4 | `static String openCardStyle()` | The ground of the card whose page is open beside the panel (slice 18): the pinned ground, in the accent's heavier edge. |
| 1306 | 3 | `static VBox doorCard(Runnable go, Node...rows)` | A card that opens somewhere: the accent edge under the pointer, and a click goes; a door inside it opens itself. |
| 1311 | 10 | `private static VBox door(VBox c, String own, Runnable go)` | A card made a door: `own` its style without the hand, set as the hand's here (lit under the pointer). |
| 1323 | 9 | `static HBox cardLine(String label, String value, String tone)` | A line of a card: words at the left, wrapping, and a figure at the right. |
| 1334 | 5 | `static HBox cardLine(String label, String value, String tone, String info)` | ...with an (i) after its words. |
| 1341 | 3 | `static HBox noteLine(String shown, String whole, double wide)` | A muted line with its whole behind an (i), wrapping at `wide`. |
| 1346 | 4 | `static Node line(String text, String whole)` | A plain line of words in a card, wrapping, with its whole behind an (i) when `whole` is not null. |
| 1352 | 1 | `static Label muted(String text)` | ...muted. |
| 1355 | 5 | `static Label quiet(String text)` | A heading's quiet words at its right, never cut. |
| 1362 | 5 | `static FlowPane chips(Node...cs)` | A row of chips, wrapping. |
| 1369 | 5 | `static FlowPane flowOf(double hgap, double vgap, Node...kids)` | A wrapping row with these gaps and these children (the kept FlowPane takes none in its constructor). |
| 1376 | 6 | `static VBox column(Node...rows)` | A statement column, for a fold: the old rows at their old width. |
| 1384 | 4 | `VBox fold(String key, String caption, java.util.function.Supplier<Node> inside)` | A fold kept on this screen: "details ▸ caption". |
| 1390 | 12 | `static GridPane row(Node...cards)` | Cards side by side in equal columns, each as tall as the tallest. |
| 1410 | 10 | `static HBox split(Region first, Region second, double share)` | Two cards side by side, the first `share` of the width (the floor's dial and the city's payroll). |
| 1422 | 6 | `private static void splitWidth(Region card, HBox both, double share)` | A card's preferred width bound to a share of the box it sits in, where it is not already. |
| 1430 | 7 | `Region spark(double[] all, int n, String colour, double width, double height)` | The last `n` months of a History series, for a sparkline - BankScreen's. |
| 1439 | 1 | `Sector sector(String key)` | A sector by its key, or null. |
| 1442 | 1 | `static String ptsMove(double d)` | A signed share in points: "+1.00 pts". |
| 1445 | 1 | `static String moneyMove(double d)` | Money with its sign, as a move: "+$2.5M", "−$1.2M", "$0". |
| 1448 | 1 | `static String moneyMoveFull(double d)` | A signed movement for one household or person, keeping fractional amounts. |
| 1451 | 1 | `static String unitPriceMove(double d)` | A per-person price change with its sign and the same precision as the price. |
| 1454 | 4 | `static String amount(double v)` | Money that can be below nothing - a sector in refund, a surplus where a cost was - with a true minus: "$2.5M", "−$365k". |
| 1460 | 1 | `static String rateMove(double d)` | A rate's move in points: "+0.25 points". |
| 1463 | 1 | `static String pct0(double share)` | A percentage to none: "45%". |
| 1466 | 1 | `static String times(double scale)` | "x1.00". |

### THE HUB (UX23, mockup 1; 0.7.36's four area cards and WHAT IS BITING until then) (lines 1468-2103)

| line | len | member | says |
|---:|---:|---|---|
| 1482 | 1 | **type** `record Door(String area, String page)` | A place a hub button lands: a Policy area and page (page null: the area's first), or another tab (BANK: the central bank's dials; BUILD: a Build category). |
| 1488 | 1 | **type** `record Link(String words, String icon, Door door)` | A second button beside a need's dial: its words, its icon and where it lands. |
| 1496 | 2 | **type** `record Need(String tone, String icon, String figure, String sentence, String line, String area, String dial...` | One thing the hub puts to the player (pure: the probe reads it as the page shows it): its tone (a verdict's colour), icon, figure, sentence and a muted line; the area it is about (the tile whose badge counts it - Mone... |
| 1500 | 1 | **type** `record Gauge(List<Segment> parts, double scale, List<Tick> ticks, String left, String middle, String right)` | A gauge, drawn without its nodes: its parts and marks (Pieces' own records) on a scale, and the words under its two ends and its middle (null: none). |
| 1503 | 1 | **type** `record Tile(String area, String icon, String title, String figure, String unit, String line, String more, G...` | One area's tile: its icon and title, its headline figure with its unit, a line of state and a second (or null), its gauge, and how many needs above are about it, in the worst one's colour. |
| 1506 | 3 | `private static int rank(String tone)` | What a tone sorts by in the list: bad first, then amber, then the rest. |
| 1522 | 187 | `List<Need> needs()` | What needs a decision, bad first (pure: the probe reads it). |
| 1710 | 8 | `private String retirementShortfall()` |  |
| 1719 | 7 | `private static String projectCounts(ResearchView.Overview overview)` |  |
| 1727 | 12 | `private String credibilityDetail(DebtManager market, PriceIndex index, int level, boolean showTrust)` |  |
| 1740 | 9 | `private static String breakReason(ForeignAccounts.BreakCause cause)` |  |
| 1750 | 3 | `private static String reserveTime(double months)` |  |
| 1754 | 6 | `private static String reserveTime(double months, String threshold)` |  |
| 1761 | 1 | `List<Tile> tiles()` | The tiles of THE LAWS, in the areas' order (pure: the probe reads them): each area's figures as the old area card read them, its badge the needs above that are about it. |
| 1763 | 20 | `List<Tile> tiles(List<Need> needs)` |  |
| 1785 | 13 | `Tile taxesTile()` | TAXES: what the four taxes took last month, the rates in words, and the take as a bar of profit · sales · wage · property. |
| 1800 | 27 | `Tile wagesTile()` | WAGES: the floor, how far it stands from what unskilled work goes for, and the three zones on that bar with the floor's tick. |
| 1829 | 29 | `Tile creditTile()` | CREDIT: the minimum the rule that binds the bank asks, where the bank stands against it, and the rule's own range with the floor and the bank marked. |
| 1860 | 20 | `Tile promisesTile()` | PROMISES: what the treasury pays on pensions, EI and food, how well the pension is covered, who is protected, and last month's six promises as one bar. |
| 1882 | 12 | `Tile researchTile()` | RESEARCH: the researchers at work, what was found, what is in reach, and the researchers by field as a bar. |
| 1896 | 5 | `void go(Door d)` | Where a hub button lands: another tab's door (the central bank's dials, at the row a BANK door names: CentralDials.RATE, REFORM; a category of Build), or a Policy area and page. |
| 1905 | 9 | `void hubPage(VBox page)` |  |
| 1916 | 18 | `VBox needsSection(List<Need> needs)` | NEEDS A DECISION: its rows, and the quiet line under them. |
| 1936 | 24 | `HBox needRow(Need n)` | One crisis: its icon in its tone, its figure big and its sentence, a muted line under them, and at the right the dial that answers it (and a second button where it has one). |
| 1962 | 12 | `HBox quietLine(List<Need> rest)` | What is not a crisis, as one quiet line: how many, the first in words and a link to its dial. |
| 1976 | 8 | `Label hubLink(String words, Door door)` | Words that are a door: the accent colour, never cut, the hand under the pointer. |
| 1986 | 26 | `VBox lawsSection(List<Tile> tiles)` | THE LAWS: the five tiles and the recent decisions in two columns. |
| 2014 | 14 | `VBox tileCard(Tile t)` | One area's tile: a door to the area, its icon and title with the badge and "›", its figure and unit, one or two lines of state and the gauge. |
| 2030 | 6 | `VBox gaugeBox(Gauge g)` | A gauge drawn: its bar, and under it the words at its two ends and its middle - no bare bar. |
| 2038 | 5 | `private static Region grower()` | A spacer that takes the room between two labels. |
| 2048 | 13 | `static String decisionWords(DecisionLog.Entry e)` | Read the recorded amount in its original currency, including decisions restored from a save. |
| 2063 | 32 | `VBox decisionsCard()` | The sixth card: the latest three decisions of the policy kinds, each opening History at its month, and the door to every one. |
| 2097 | 6 | `FlowPane movedLine()` | The line that says where Money and Zoning went: the rate, the currency and reform to the central bank's dials, the ground and the forest law to the Land office - each link opens the new home (MOVED_RATE, MOVED_ZONING). |

### CREDIT (UX23, mockup 5): where the bank stands and the rule that binds it; each bank rule on a track (the law's knob,... (lines 2104-2283)

| line | len | member | says |
|---:|---:|---|---|
| 2121 | 8 | `static String ruleIcon(BankRules.Dial dial)` | The icon of each bank rule's row. |
| 2130 | 20 | `void creditPage(VBox p)` |  |
| 2152 | 8 | `HBox bankStands(Bank bank)` | WHERE THE BANK STANDS: its book and equity, its capital on the risk-weighted book against its minimum, and its leverage (Bank's getters). |
| 2162 | 1 | `static String ratioWords(double ratio)` | A ratio the bank reports, as words: a dash while it has nothing on its books (Bank answers an unbounded one). |
| 2165 | 18 | `HBox bindingAlarm(Bank bank)` | THE RULE THAT BINDS: the ratio on the measure that binds (Bank.bindingRatio()), its minimum and its target, in words. |
| 2185 | 3 | `static boolean binds(Bank bank, BankRules.Dial d)` | Whether this rule is the one that binds the bank today (Bank.leverageBinds(): the leverage floor, else the capital minimum). |
| 2190 | 9 | `static List<Line.Mark> ruleMarks(Bank bank, BankRules.Dial d)` | The ticks of a rule's track: the bank today and its own target, where Bank reads a figure for the rule (capital and leverage); none for the rest. |
| 2201 | 23 | `VBox ruleRow(Bank bank, BankRules.Dial d)` | One bank rule: its name and what it does, its Ladder (the law's knob: the dial's ends, step and reading), its track with the bank's ticks, amber if it binds. |
| 2226 | 21 | `VBox lendingRow(CreditRules rules, CreditRules.Dial d)` | One of the borrowers' rules (HO4's CreditRules): its name and what it does, and its Ladder, set at once. |
| 2249 | 4 | `static String lendingIcon(CreditRules.Dial d)` | The borrowers' rules' icons: the card's, then the home loan's, then the loans the bank sells. |
| 2255 | 8 | `private Node ruleHead(String icon, String name, String says, String chip)` | A rule's head: its icon, its name, a chip when it binds, and its definition in an (i). |
| 2268 | 9 | `List<DecisionLog.Entry> recentDecisions(int n)` | The last `n` decisions of the kinds this tab makes - taxes, promises, the central bank, the currency, zoning - newest first. |
| 2278 | 5 | `static boolean isPolicyKind(String kind)` |  |

### an area card (Zoning's and Research's own, no longer on the hub) (lines 2284-2331)

| line | len | member | says |
|---:|---:|---|---|
| 2287 | 8 | `VBox areaCard(String svg, String title, String figure, Node picture, String line, String foot, Runnable go)` | One area card: its icon and title with "›", its figure, a small picture, one line and a foot - the whole a door. |
| 2300 | 4 | `double[] taxesBooked()` | The four taxes last month, profit · sales · wage · property: the budget's first four revenue lines (BudgetLines), not summed again here (REV-TXS1-B). |
| 2309 | 8 | `static SegmentBar sliceBar(List<Slice> slices)` | Slices as one bar filling its card, each part's name and money its tooltip (a part below nothing draws nothing). |
| 2319 | 6 | `static String areaIcon(String area)` | An area's icon, as its chip has it; the old doors' too (the bank for Money, the flag on a plot for Zoning). |
| 2327 | 4 | `static String signedPct1(double v)` | Inflation as a signed share to one place, with a true minus: "+0.2%". |

### what is biting (lines 2332-2545)

| line | len | member | says |
|---:|---:|---|---|
| 2339 | 1 | **type** `record Flag(String tone, String heading, String body, String area, String page, String door)` | A lever that is forcing something: its colour (a verdict), its heading and what it means, and where it is undone - the area and page its door opens, and the door's words. |
| 2351 | 189 | `List<Flag> policyFlags()` | The levers that are currently forcing something. |
| 2542 | 3 | `static String capitalised(String word)` | "sales" to "Sales", for a flag that opens with a tax's name. |

### TAXES (0.7.36; THE FOUR TAXES until then) (lines 2546-2581)

| line | len | member | says |
|---:|---:|---|---|
| 2576 | 5 | `TaxPolicy previewFor(String key, double v, double current, double step)` | The policy an individual dial previews at its thumb's value. |

### THE PAGE: Policy › Taxes (UX23) (lines 2582-3090)

| line | len | member | says |
|---:|---:|---|---|
| 2604 | 1 | `VBox dialIn(DialCard card)` | A dial card laid for the room the page has: in the panel the effects stack under the dial, in the wide sheet they stand beside it. |
| 2607 | 1 | `double dialPx(double panel)` | The width a promise page's dial is laid for: the panel's, or the dock's while a docked card is drawn (slice 18). |
| 2610 | 8 | `static Label link(String words, Runnable go)` | Words that are a door: the accent colour, never cut, the hand under the pointer. |
| 2620 | 10 | `static VBox stat(String caption, String figure, String tone, String line)` | One of a row of figures: its caption in capitals, its figure big, a line of words under it. |
| 2632 | 6 | `static HBox statRow(VBox...cells)` | A row of stats on a card's ground. |
| 2640 | 25 | `void taxesPage(VBox page)` | TXS2. |
| 2667 | 16 | `HBox takeHead(TaxPolicy live)` | THE TAKE (what the taxes took last month, and its share of a year's output), THE BUDGET (after every promise, PolicyPreview's) and OFF A PAYSLIP (what a wage loses to the wage tax and the premiums). |
| 2685 | 7 | `List<Sector> inRefund()` | The sectors in refund on the sales tax, the deepest first. |
| 2694 | 8 | `String refundNames()` | Refunds stay visible on Sales. |
| 2704 | 12 | `String nothingToTax()` | Count from the closed books, including a sector with profit and a zero rate. |
| 2718 | 8 | `String takeInfo()` | The revenue summary's note. |
| 2736 | 4 | `void toggleTax(String key)` |  |
| 2743 | 17 | `static HBox taxLine(boolean selected, Runnable go, Node...cells)` | A flat row, with the current tax highlighted when its list is beside it. |
| 2761 | 7 | `static<T extends Region> T taxName(T node)` |  |
| 2769 | 3 | `HBox taxFold(String key, String text, String amount)` |  |
| 2773 | 7 | `HBox taxFold(String key, Label label, String amount)` |  |
| 2782 | 17 | `static HBox taxTabs(String[] names, String active, java.util.function.Consumer<String> pick)` | Four plain text tabs here and five on the main page. |
| 2801 | 5 | `String takeWords(int i, double[] booked, double[] shares)` | What a tax took last month and its share of the four taxes. |
| 2809 | 37 | `void addCityRate(VBox list, String tax, TaxPolicy live, String amount, boolean inside)` | The city's lever appears both here and on Everyone. |
| 2847 | 12 | `static Button taxLink(String text, double width, Runnable go)` |  |
| 2862 | 26 | `VBox inlineDial(Lever lever, Ladder ladder, double width, String previous, double reference, VBox notes, DoubleFunction<List<Ef...` | Closed rows read the booked amount and staged rate without running every tax preview. |
| 2890 | 11 | `VBox taxNotes(String title, String info, String status, boolean sales)` | Range, notes and the live changes are one press from the tax or payer name. |
| 2908 | 5 | `double baseAt(Lever lever)` | Where a tax's own rate stands staged: its own key, or the together key while that stands for it (Property is never on it) - the row and Who pays' card read the one number. |
| 2915 | 1 | `boolean baseStaged(String key)` | ...and whether it is staged at all, by its own key or the together one. |
| 2918 | 5 | `boolean togetherStaged()` | Whether anything of the three income taxes is staged, together or one by one. |
| 2936 | 4 | `double[] partedRates()` | The three rates as they stand staged, profit · sales · wage, when they have parted, applied or staged; null while they are one rate. |
| 2942 | 7 | `static boolean eachSteps(double[] rates, int sign)` | Whether each of the parted three can take a step of `sign` and stay inside its ends: one at the end it steps toward holds them all. |
| 2951 | 12 | `void stepEach(double[] rates, int sign)` | The parted three a step each from where they stand staged, each on its own key; one back at what the city charges is unstaged, as its own row's step would be. |
| 2965 | 25 | `HBox togetherRow(TaxPolicy live)` | All three only steps. |
| 2995 | 12 | `private Button taxStep(String glyph, int sign, Lever lever, double from)` | One of a row's two buttons: a step of the lever's from where the row reads, held inside its ends, the button off at the end it steps toward; the click stays its own, not the row's. |
| 3009 | 31 | `VBox togetherCard(TaxPolicy live)` | Setting one rate deliberately replaces any differences. |
| 3042 | 4 | `Lever togetherLever(TaxPolicy live)` | The together dial's lever: the income rate, the three's one number. |
| 3048 | 17 | `VBox dutiesSection(TaxPolicy live)` | OTHER DUTIES: the fuel duty, the port dues and the capital gains, each a row with its figure that opens its own page. |
| 3067 | 5 | `HBox dutyRow(String name, String page, String value, String line)` | Other tax details have their own pages. |
| 3074 | 5 | `void gainsPage(VBox page)` | The capital gains page: the inclusion dial, lifted out of the old Wage page, alone. |
| 3081 | 4 | `void openWhoPays(String tax)` | Opens Who pays on a tax: the door that names the tax. |

### FUEL (0.7.103) (lines 3091-3149)

| line | len | member | says |
|---:|---:|---|---|
| 3110 | 7 | `void fuelPage(VBox page)` | THE FUEL DUTY (0.7.103): its month, and its dial, staged into the tray with the taxes. |
| 3119 | 11 | `VBox fuelDutyCard(TaxPolicy live)` | The fuel duty's dial card: the duty a litre in today's money, what it would raise, the pump's litre and THE BUDGET. |
| 3132 | 3 | `private Ladder.Grid fuelDutyGrid()` | The fuel duty's founding cap divided into the same steps for both the dial and its preview. |
| 3137 | 12 | `DoubleFunction<List<Effect>> fuelDutyEffects(TaxPolicy live)` | The fuel duty's effects at any value of its thumb (pure: the probe reads them): the duty a month, a litre at the pump, THE BUDGET. |

### PORT DUES (FR4) (lines 3150-3234)

| line | len | member | says |
|---:|---:|---|---|
| 3162 | 9 | `static String portDuesInfo()` | The port dues' (i): what the dues are, who pays and who they pass to, what the default is and what the dial does. |
| 3176 | 8 | `void portDuesPage(VBox page)` | THE PORT DUES (FR4): last month's, and the dial, staged into the tray with the taxes. |
| 3186 | 15 | `VBox portDuesCard(TaxPolicy live)` | The port dues' dial card: the multiple of the default due, what the month's tonnes would pay, the handling charge a tonne by kind and THE BUDGET. |
| 3203 | 20 | `DoubleFunction<List<Effect>> portDuesEffects(TaxPolicy live)` | The port dues' effects at any value of its thumb (pure: the probe reads them): the dues a month, the handling a tonne of each kind with a berth, THE BUDGET. |
| 3225 | 9 | `List<Effect> everyTaxEffects(PolicyPreview.TaxTake now, TaxPolicy after)` | The rates shown above the common slider, including any individual adjustments. |

### PROFIT, SALES, WAGE, PROPERTY (lines 3235-3455)

| line | len | member | says |
|---:|---:|---|---|
| 3266 | 12 | `VBox gainsInclusionCard(TaxPolicy live)` | The accepted inclusion dial: the fraction of a net gain, at the holder's wage-tax rate. |
| 3287 | 19 | `Lever baseLever(String which, TaxPolicy live)` | The lever of a tax's own rate (Profit, Sales, Wage, Property): its key, its ends and its step, and the city's setter - a row's stepper and Who pays' card stage through the same one. |
| 3308 | 14 | `VBox cityNotes(String which, TaxPolicy live)` | How the tax applies, beside its estimate. |
| 3324 | 21 | `DoubleFunction<List<Effect>> baseEffects(String which, String key, double current, double step, TaxPolicy live)` | A tax's base's effects at any value of its thumb (pure: the probe reads them): the tax a month, the bank on Profit, THE BUDGET. |
| 3351 | 3 | **type** `record Payer(String key, Lever lever, String name, double paid, String base, double rateNow, double rateThe...` | A sector's booked payment or a band's estimate at the rates shown. |
| 3362 | 5 | `Lever ownLever(String key, String name, double current, double limit, double cap, double step, double city, java.util.function....` | A sector's (a band's) own dial: its move off the city's rate, its ends that move's limits narrowed to where the rate it gives reaches 0% and the tax's cap at the city's rate staged, on the limits' own grid (REV-TXS1-B... |
| 3369 | 5 | `static double[] ownEnds(double current, double staged, double limit, double cap, double step, double city)` | ...its two ends (pure): the lowest and highest moves, a step apart from -limit, whose rate stays within 0 and the cap, widened to the move kept and the one staged. |
| 3376 | 72 | `List<Payer> payersOf(String which, TaxPolicy live)` | The payers of a tax (pure: the probe reads them): every sector, or every band, with what the take strikes for each at the city's dials and the staged ones; the bank last on Profit. |
| 3450 | 3 | `static boolean paidNothing(Payer p)` | Whether a payer paid nothing to speak of and is folded into one row (a sector in refund is not: it is owed). |
| 3454 | 1 | `static boolean negligibleTax(double amount)` |  |

### WHO PAYS (UX23) (lines 3456-3463)

| line | len | member | says |
|---:|---:|---|---|
| 3462 | 1 | `void whoPaysPage(VBox page)` | The page: Who pays, in the panel. |

### DOCKED BESIDE THE PANEL (UX23, slice 18; mockups 3 and 6) (lines 3464-3839)

| line | len | member | says |
|---:|---:|---|---|
| 3482 | 3 | `static boolean isPromisePage(String page)` | Whether a page of Promises is one of the six sub-pages of its list (the list itself is not). |
| 3490 | 6 | `String dockedPage()` | The page that docks beside the panel now, or null: Who pays (Taxes' own page stands under it), or one of Promises' six pages (the list by whom stands under it), while the panel is the form drawn. |
| 3498 | 9 | `private<T> T inDock(java.util.function.Supplier<T> draw)` | What a card of the dock is drawn by: its widgets laid for the dock's width. |
| 3513 | 24 | `void dockPage(String page)` | Docks the page: a head with its path and a × that puts it away, and under it the page's cards, each drawn through Kept in the dock's scope for it (PageDock). |
| 3541 | 1 | **type** `private record PayerPlace(String group, javafx.scene.control.Slider control)` | Only the previous drawing of this particular list. |
| 3543 | 3 | **type** `private static final class PayerPlaces` |  |
| 3547 | 1 | **type** `private record BandLine(WageBand band, Label amount, SegmentBar bar, Ladder dial)` |  |
| 3551 | 32 | **type** `private final class BandEstimates` | The bands are estimates, so both counts and the bars follow the thumb. |
| 3555 | 3 | `String caption(int n)` _(in PolicyScreen.BandEstimates)_ |  |
| 3559 | 3 | `void followDials()` _(in PolicyScreen.BandEstimates)_ |  |
| 3563 | 19 | `void show(TaxPolicy shown)` _(in PolicyScreen.BandEstimates)_ |  |
| 3586 | 68 | `VBox whoPays()` | The same dials in the dock or laid wide. |
| 3656 | 4 | `void chooseTax(String tax)` | The switch pressed: the page, redrawn for another tax. |
| 3662 | 13 | `HBox booksOf(String tax, int paying, int refunded)` | PAID, REFUNDED and NET, which reconcile: the sales tax's by the ledger (what the sectors not in refund remitted, what the city paid back, and what was left), the others' the take as it was booked, with nothing refunded. |
| 3676 | 4 | `private static List<Segment> payerBar(double paid, double scale, boolean refund)` |  |
| 3683 | 63 | `void addPayer(VBox list, Payer p, double scale, String which, double city, PayerPlaces places, String group, BandEstimates bands)` | Each payer keeps its controls through a change of rank. |
| 3754 | 28 | `DoubleFunction<List<Effect>> offsetEffects(Payer p, String which)` | A payer's own move's effects at any value of its thumb (pure: the probe reads them): its tax, the bank beside Retail's, THE BUDGET. |
| 3801 | 15 | `VBox farmlandRow(TaxPolicy live)` | The one dial that decides whether the city keeps its fields (T15). |
| 3817 | 4 | `Lever farmlandLever(TaxPolicy live)` |  |
| 3823 | 16 | `DoubleFunction<List<Effect>> farmlandEffects(TaxPolicy live)` | The farmland relief's effects at any value of its thumb (pure: the probe reads them). |

### WAGES - the floor (lines 3840-4001)

| line | len | member | says |
|---:|---:|---|---|
| 3901 | 6 | `static String paidTheFloorWords(double workers)` | ...no band pinned, but some are paid the floor (workersPaidTheFloor(): at most PINNED_TOLERANCE over it): how many, and that none is short of work at it. |
| 3909 | 13 | `static String floorSays(LabourMarket market, PopulationManager people)` | What the floor page says of the labour market, one of the four forms above (the model's isPinned(), isPaidTheFloor() and workersPaidTheFloor()). |
| 3924 | 7 | `String floorTieWords(LabourMarket market)` | What the floor is tied to, in words (WG1): the tip on its rule and the dial card's (i) say it the same way. |

### THE LINE (UX23): one scale with its zones, its marks and a knob, drawn for Wages' floor and for each of Credit's bank... (lines 4002-4256)

| line | len | member | says |
|---:|---:|---|---|
| 4028 | 228 | **type** `static final class Line extends javafx.scene.layout.Pane` | A line of a scale (UX23): a band of coloured zones (each named over it), ticks (each named under it, the names kept apart by rows), and a knob at a value. |
| 4029 | 1 | **type** `record Zone(double from, double to, String colour, String name)` _(in PolicyScreen.Line)_ |  |
| 4030 | 1 | **type** `record Mark(double at, String colour, String name)` _(in PolicyScreen.Line)_ |  |
| 4050 | 1 | `Line()` _(in PolicyScreen.Line)_ |  |
| 4053 | 65 | `void set(double min, double max, List<Zone> zones, List<Mark> marks, double knob, String knobName, boolean amber, double width)` _(in PolicyScreen.Line)_ | What the line shows now: the scale, the zones, the marks, the knob (NaN: none) and its name, whether the track is amber, and the width (NaN: as wide as it is given). |
| 4119 | 1 | `List<Mark> marks()` _(in PolicyScreen.Line)_ |  |
| 4120 | 1 | `List<Zone> zones()` _(in PolicyScreen.Line)_ |  |
| 4121 | 1 | `double min()` _(in PolicyScreen.Line)_ |  |
| 4122 | 1 | `double max()` _(in PolicyScreen.Line)_ |  |
| 4123 | 1 | `double knob()` _(in PolicyScreen.Line)_ |  |
| 4124 | 1 | `boolean amber()` _(in PolicyScreen.Line)_ |  |
| 4127 | 5 | `double x(double v, double w)` _(in PolicyScreen.Line)_ | Where a value stands across a width: held at the ends of the scale. |
| 4134 | 1 | `double tickX(int i)` _(in PolicyScreen.Line)_ | The centre of tick i as laid out (NaN before a layout), and of the knob, and the edges of zone i as laid out. |
| 4136 | 1 | `double tickMidY(int i)` _(in PolicyScreen.Line)_ | The middle of tick i from top to bottom as laid out: where the bench points the mouse at it (REV-WGB1). |
| 4137 | 1 | `double knobX()` _(in PolicyScreen.Line)_ |  |
| 4138 | 1 | `double[] zoneX(int i)` _(in PolicyScreen.Line)_ |  |
| 4140 | 1 | `boolean zoneNameShown(int i)` _(in PolicyScreen.Line)_ | Whether zone i's name is drawn, its width as written, and its bar's tooltip (null: none; the name when it has no room). |
| 4141 | 1 | `double zoneNameWidth(int i)` _(in PolicyScreen.Line)_ |  |
| 4142 | 1 | `String zoneTip(int i)` _(in PolicyScreen.Line)_ |  |
| 4145 | 1 | `double[] nameBox(int i)` _(in PolicyScreen.Line)_ | Mark i's name as laid out: its left, top, width and height; whether it is drawn (a name with no row is not); and its tick's tooltip, which carries a name not drawn (null: none). |
| 4146 | 1 | `boolean nameShown(int i)` _(in PolicyScreen.Line)_ |  |
| 4147 | 1 | `String tickTip(int i)` _(in PolicyScreen.Line)_ |  |
| 4149 | 1 | `private double top()` _(in PolicyScreen.Line)_ |  |
| 4152 | 19 | `private int[] rows(double w)` _(in PolicyScreen.Line)_ | Each mark's row of names across a width, -1 where its name has none (see THE NAMES' ROWS above). |
| 4177 | 16 | `private static int[] laidOut(List<Integer> kept, double[] left, double[] right)` _(in PolicyScreen.Line)_ | The kept names laid left to right (by their left edge, then the order given), each in the first row where it starts LINE_NAME_GAP past the row's last name, which is then the row's rightmost; null when one finds no row... |
| 4195 | 14 | `private static Tooltip tipped(Region on, Tooltip had, String text)` _(in PolicyScreen.Line)_ | A tick's tooltip, Pieces' segment bar's way: installed with its text, its text set when it moves, taken off when there is none. |
| 4210 | 6 | `protected double computePrefHeight(double width)` _(in PolicyScreen.Line)_ |  |
| 4217 | 1 | `protected double computeMinHeight(double width)` _(in PolicyScreen.Line)_ |  |
| 4219 | 36 | `protected void layoutChildren()` _(in PolicyScreen.Line)_ |  |

### WAGES, redrawn for the panel (UX23, mockup 4), top to bottom: who the floor reaches first; the floor as a knob on one... (lines 4257-4375)

| line | len | member | says |
|---:|---:|---|---|
| 4266 | 17 | `void wagesPage(VBox page)` |  |
| 4288 | 26 | `VBox reachHead(LabourMarket market, FloorView view)` | WHO THE FLOOR REACHES FIRST: the floor, its share of the going rate and who is paid up to PINNED_TOLERANCE above it, then who is paid past that and up to NEAR_FLOOR above it (FloorView's, each named by its limit: Floo... |
| 4321 | 17 | `Line wageLine(FloorView view, boolean moved)` | THE WAGE LINE: every wage that judges the floor on one scale, in today's money: one adult's cost, where the floor starts to bind (NEVER_UNDER of the going rate), the unskilled wage, the going rate and the average, ove... |
| 4344 | 3 | `static double wageKnob(FloorView view, boolean moved)` | Where the wage line's knob stands (REV-WGB1): the floor the month will strike, never the dial's raw setting. |
| 4349 | 4 | `static String wageKnobWords(FloorView view, boolean moved)` | The knob's words on the wage line: its floor, dated "from next month" where the setting prints otherwise (REV-WGB1). |
| 4355 | 5 | `static List<Line.Zone> wageZones(FloorView view, double top)` | The wage line's three zones, the model's thresholds on the going rate (never binds, binds in a glut, binds when hands are short), the last to `top`. |
| 4362 | 3 | `static String wageZone(FloorView view, double at)` | The name of the wage line's zone a figure in today's money stands in: FloorView's one boundary (zoneAt(); a floor at the going rate binds in a glut). |
| 4367 | 8 | `static String zoneName(FloorView.Zone zone)` | A zone's name on the wage line and the reach head; "" for none. |

### the floor's figures and their dates (WGB1, REV-WGB1) (lines 4376-4718)

| line | len | member | says |
|---:|---:|---|---|
| 4390 | 5 | `static boolean datesDiffer(FloorView view, double set, double next)` | Whether a floor as set and the floor the month strikes from it read differently anywhere the page prints them (REV-WGB1): under the tie to the average wage, after Apply and before the month strikes it, or a dial past ... |
| 4402 | 2 | **type** `record FloorFigures(String floor, String floorCaption, String going, String goingCaption, String paidCaptio...` | The Wages page's floor figures as it prints them (REV-WGB1), each naming its date where the floor in force as set and the floor the month strikes from it print differently: a $40 floor applied on a $40 average under t... |
| 4406 | 17 | `static FloorFigures floorFigures(FloorView view, boolean moved, double foundingFloor)` | ...for a view, whether a floor is staged, and the floor in force at founding prices (THE FLOOR's caption when no date is needed). |
| 4425 | 3 | `static String sentence(String words)` | A sentence's first letter in capitals. |
| 4434 | 23 | `static List<Tick> apartNames(List<Tick> ticks, double scale)` | Tick names kept apart: the ticks in the order of their worth, each name kept unless it would run into one already kept, since a gauge has one line of names under it and a name is drawn centred under its tick. |
| 4459 | 45 | `VBox averageGaugeCard(FloorView view, boolean moved)` | AGAINST THE AVERAGE WAGE: a bar from nothing to the larger of 1 and the floor's shares, the middle band of the world file's nations striped, the lowest, Canada and the highest on it, and the floor and the staged floor. |
| 4506 | 11 | `private static HBox keyOf(String colour, String words)` | One tinted square and its words, for the key under a bar. |
| 4520 | 40 | `VBox jobPaysCard(FloorView view)` | WHAT A FULL-TIME MINIMUM JOB PAYS FOR: the take-home against one adult living alone, rent, food, fees and what is left in a bar, and how far it covers them. |
| 4562 | 3 | `static String countShare(double count, double share)` | A count of posts and its share of the posts filled: "33,744 · 95%". |
| 4567 | 7 | `static String tieName(LabourMarket.FloorTie tie, double share)` | What the tie is called on its chip: the average wage's with the share choosing it holds. |
| 4576 | 7 | `static String tieSays(LabourMarket.FloorTie tie)` | What a tie does, under its chip. |
| 4585 | 16 | `String enteringWords(LabourMarket market, FloorView view, LabourMarket.FloorTie tie)` | What choosing a tie does now, in words, before it is applied. |
| 4603 | 19 | `VBox tieCard(LabourMarket market, FloorView view)` | TIE IT TO: the three ties as the currency page's regimes are chosen, the one in force marked and a choice staged under its own key until its Apply. |
| 4624 | 16 | `private VBox tieFoot(String label, Runnable apply)` | The foot of the tie's card: Apply, and "Leave it as it is", the one above the other since the card is narrow; either takes the staged tie out. |
| 4642 | 23 | `VBox floorCard(LabourMarket market, double floor, FloorView view, boolean moved)` | THE MINIMUM WAGE on its dial card: read in today's money, set in founding money (D6); the tie and who is paid up to PINNED_TOLERANCE above it (FloorView.holdsWords()), the preview of the floor's own move beside the dial. |
| 4672 | 3 | `DoubleFunction<List<Effect>> floorEffects()` | The floor's effects at any value of its thumb (pure: the probe reads them): the floor's own move only, each from FloorView at that value. |
| 4677 | 41 | `static DoubleFunction<List<Effect>> floorEffects(Game game)` | ...for any city (REV-WGB1: PolicyPreviewCheck reads the rows on its own fixtures, through PolicyBench.floorRows()). |

### MONEY - the policy rate (its words and ladders; The dials draw it) (lines 4719-4892)

| line | len | member | says |
|---:|---:|---|---|
| 4751 | 3 | `static String monthsWords(double months)` | A ceiling as the ladder reads it: "1 month", "6 months". |
| 4756 | 3 | `static double halfPoint(double target)` | A target on the half-point grid, so a run of steps lands on 3% and not on 3.0000000000000004%. |
| 4761 | 11 | `String rateInfo()` | P25, the dial's line, and P26 corrected (the spec's B16: the city's paper is priced from the higher of the dial and the bank's cost of funds, not "at the dial"). |
| 4787 | 1 | **type** `record RateMark(double at, String name, String colour, boolean dashed, String tip)` | One rate on the line, worked out without drawing it: where, its name and colour, dashed or not, and its tooltip. |
| 4795 | 50 | `List<RateMark> rateMarks(double rate, double want, boolean moved)` | THE RATE LINE's marks (pure: the probe reads them): inflation (amber only past a point from the target, the old page's line), the target, the dial, the rule, savers, the city, prime and the world - and, staged, the di... |
| 4857 | 1 | `static String spendPct(double v)` | The spend factor to one place: the dial reaches it only through the savers' rate, a few tenths of a point at most, which a whole percent would round away. |
| 4860 | 9 | `String spendInfo()` | P29. |
| 4872 | 13 | `DoubleFunction<List<Effect>> dialEffects(double rate)` | The policy rate's effects at any value of its thumb (pure: the probe reads them). |
| 4888 | 1 | `static String plain(double v)` | A weight or a move in points as it is: "1.5", "1.375", "2" - one place would read 1.375 as 1.4. |
| 4891 | 1 | `static String pointsOf(double v)` | ...as points: "1 point", "1.25 points". |

### HOW STRICT (0.7.52): the dial beside the target - DebtManager's HOW STRICT (lines 4893-5041)

| line | len | member | says |
|---:|---:|---|---|
| 4896 | 12 | `static String strictInfo()` | HOW STRICT's (i): what each end does, from the model's own numbers. |
| 4910 | 4 | `static String strictWords(PolicyPreview.RuleAt r)` | The preview's words at a step (pure: the probe reads them): "Very strict: aims under 2.0%, at 1.0% · on target it sets 4.00% · at this inflation 5.10%". |
| 4916 | 1 | `static DebtManager.Strictness strictAt(double v)` | The step under a ladder's thumb. |
| 4920 | 16 | `String holdingsInfo()` | P35, both layers. |
| 4938 | 6 | `String holdingsLaw()` | The holdings' law in a sentence (CBK2): main's words while direct purchases are not allowed. |
| 4946 | 6 | `String holdingsPace()` | ...and the pace (CBK2): main's words at Auto. |
| 4958 | 3 | `VBox holdingsCard(DebtManager market)` | THE CENTRAL BANK's holdings (R8): the share of the term paper it aims to hold, set at once; the thirty-year rate once the book has moved there (M9). |
| 4963 | 26 | `VBox holdingsCard(DebtManager market, Runnable again)` | ...with what a dial's setting does once it has applied (CBK1): the card sets at once, as the rule's card on The dials does, so the Bank tab's central bank page draws it too. |
| 4995 | 11 | `String holdingsBankWords(Game.HoldingsPlan plan)` | What the next press's move of the holdings dial does to the commercial bank, in a line (ASH3, Ashbourne finding 13): the paper it gives up (or takes), the loss or gain booked on it against what its book carries it at,... |
| 5008 | 3 | `static String capitalFromTo(double before, double after)` | The commercial bank's capital ratio before and after a trade of the city's paper, in words: "its capital ratio from 14.1% to 12.3%" (ASH3; Bank.bindingRatio(), the one its tab shows). |
| 5013 | 3 | `private static String capitalShown(double ratio)` | One ratio of the bank's capital: "14.1%", and "nothing weighed" where there is no book to weigh. |
| 5018 | 6 | `DoubleFunction<List<Effect>> holdingsEffects()` | The holdings' effects at any value of its thumb (pure: the probe reads them). |
| 5036 | 5 | `DoubleFunction<List<Effect>> ceilingEffects()` | The ceiling's effects at any value of its thumb (pure: the probe reads them). |

### THE ANCHOR AND THE CURRENCY'S LEVEL (0.7.45) (lines 5042-5136)

| line | len | member | says |
|---:|---:|---|---|
| 5050 | 1 | `static boolean offTarget(Expectations e, double target)` | True when what trust is judged on - inflation smoothed over a year - is off the target by more than Expectations.TOLERANCE: the rate line's inflation tick and the rule's band go amber (the UI spec's D4). |
| 5066 | 2 | **type** `record AnchorWords(String figure, double trust, String trustWords, String move, String moveTone, String lea...` | The anchor's words, worked out without drawing them (pure: the probe reads them). |
| 5069 | 30 | `AnchorWords anchorWords()` |  |
| 5110 | 16 | `static String notLeaningWords(Game g, double miss)` | Why the month's lean is nothing, on the model's own condition (Expectations.takeMonth()): the lean counts only when the advice that holds the target - the Standard rule's at any strictness since 0.7.52 (DebtManager.ho... |
| 5128 | 5 | `static String stepPts(double step)` | A month's move in trust, in points, signed with a true minus: "+0.2 pts", "−0.91 pts" (two places under a twentieth of a point). |
| 5135 | 1 | `static String rate2(double rate)` | A yearly rate to two places with a true minus: "2.15%", "−0.40%". |

### MONEY - the currency (XR2, 2026-10-22) (lines 5137-5312)

| line | len | member | says |
|---:|---:|---|---|
| 5198 | 1 | `private String sym()` | The city's sign, for the page's prose. |
| 5201 | 1 | `private String curRate(double rate)` | An exchange rate in the city's money: "$1.411". |
| 5204 | 1 | `private MoneyReform mr()` | The moneys' units (CUR1): the model keeps every foreign figure in its money's founding unit, and this page shows them through this. |
| 5207 | 1 | `private String curUsd(double localPerUsd)` | An exchange rate, the city's money per founding US$, written in today's units. |
| 5210 | 1 | `private String curIn(int k, double localPerUnit)` | ...the city's money per founding unit of the money k (its place in the eight, 0 the US$): a peg in its anchor's money. |
| 5213 | 1 | `private String usdNow(double amount)` | A sum of founding US$, written in today's units. |
| 5216 | 7 | `private double[] perUsdToday(double[] series)` | A history series of the city's money per founding US$ (the rate, the shadow), in today's units: every point times the US$'s unit (the series itself is kept as it was). |
| 5225 | 6 | `private int stagedAnchor(ForeignAccounts fx)` | The money the peg is kept in, staged or kept (WN4b): its index in the eight, the US$ (0) by default. |
| 5233 | 1 | `static String anchorMark(int k)` | A money's mark as the page shows it (WN4b): the US$'s as the page has always written it (Currency.FOREIGN_SYMBOL), the others' without the franc's trailing space: "€", "CHF" (pure). |
| 5236 | 1 | `private double rateIn(ForeignAccounts fx, int k)` | The float's rate today in the money k, D$ per unit of it: the rate over the money's US$ price (pure). |
| 5239 | 5 | `static String tieOwner(ForeignAccounts fx)` | Whose rate the tied dial stands over (WN4b): "the US's" for a peg kept in the US$, else the money's own name: "the euro's" (pure). |
| 5246 | 3 | `static String aimsOwner(ForeignAccounts fx)` | ...and the rate of the aim's line, which holds a band as well as a peg: the peg's anchor's under a peg, the US's under a band (pure). |
| 5251 | 1 | `private String curLocal(double thousands)` | Local money: "$2.4M", "−$725k". |
| 5254 | 4 | `static String curGap(double gap, String target)` | A gap of the shadow from its target in words: "8.5% weaker than the peg", "3.0% stronger than the centre", "level with the peg" (pure). |
| 5260 | 3 | `static String curMonths(double months)` | A number of months of imports in words: "1 month", "3 months", "1.5 months" (pure). |
| 5265 | 5 | `private<E extends Enum<E>> E stagedChoice(String key, E now, E[] all)` | The choice staged under `key`, or the one in force: an enum staged by its ordinal. |
| 5272 | 4 | `private<E extends Enum<E>> void choose(String key, E now, E pick)` | Stages a choice, or puts the staging back when it is the one in force; and draws the page again. |
| 5278 | 3 | `ForeignAccounts.Regime stagedRegime(ForeignAccounts.Regime now)` | The regime staged, or the one in force. |
| 5288 | 24 | `void currencyPage(VBox page)` | THE CURRENCY PAGE: the regime and what entering it does; the peg or the band, whichever is in force (a note when one is staged and not yet); who pays at the strong edge and what the dial aims at; and under a peg the d... |

### the pieces the currency page is built from (lines 5313-5427)

| line | len | member | says |
|---:|---:|---|---|
| 5316 | 10 | `private Label choiceChip(String name, boolean lit, Runnable pick)` | The chip of one choice: lit when it is the one staged or in force, a click picking it. |
| 5328 | 3 | `private VBox option(String name, String says, boolean lit, boolean inForce, Runnable pick)` | One option of a choice: its chip (lit when it is the one staged or in force), "in force" beside it when it is, and what it does underneath. |
| 5332 | 11 | `private VBox option(String name, String says, boolean lit, boolean inForce, Runnable pick, boolean visible)` |  |
| 5345 | 3 | `private static VBox fxCell(String label, String value, String line, String info)` | One figure on a panel, as the rate line's cells are: its label (with an (i) when `info` is given), its figure and a line under it. |
| 5350 | 12 | `private static VBox fxCell(String label, String value, String line, String info, String tone)` | ...its figure in the colour given: a verdict's where the figure is one (the gold cover under the law's). |
| 5364 | 9 | `private HBox stepper(String key, double now, Ladder.Grid grid, String down, String up)` | A figure's − and + steps, staged under `key` against what it is now; `down` and `up` say what each does. |
| 5375 | 5 | `private void restage(String key, double now, double to, Ladder.Grid grid, int epoch)` | A stepped value staged on the grid of its steps from what it is now, held between its limits, or put back when it is where it started. |
| 5382 | 5 | `private Ladder.Grid quoteGrid(double quote, double share)` | A step is a share of the live exchange quote, with a minimum of one step. |
| 5394 | 3 | `private List<Node> currencyFoot(String label, Runnable apply, String...keys)` | The foot of a card of this page: Apply, and "Leave it as it is", once any of its keys is staged - and only theirs go when it is pressed, so a second card's staging survives the first one's Apply (applyFoot() drops the... |
| 5399 | 28 | `List<Node> currencyFootThen(String label, Runnable apply, Runnable again, String...keys)` | ...with what its buttons do once they have set or dropped what was staged (UX12): the central bank's page draws itself again, not Policy. |

### HOW THE D$ IS SET (lines 5428-5594)

| line | len | member | says |
|---:|---:|---|---|
| 5431 | 9 | `static String regimeSays(ForeignAccounts.Regime r)` | What each regime does, in a line (the board's own words). |
| 5442 | 5 | `String regimeInfo()` | The regime card's (i): the four ways, and what history says of a peg. |
| 5449 | 12 | `String regimeNow(ForeignAccounts fx)` | What the regime in force means now, in a line (pure). |
| 5463 | 12 | `String regimeEntering(ForeignAccounts fx, ForeignAccounts.Regime r)` | What entering a regime does, today (pure): a peg pegs at the rate of the day, a band centres on it. |
| 5482 | 1 | `String thinVaultWords(ForeignAccounts fx, ForeignAccounts.Regime want)` | The warning under a peg or a band that is staged and not in force (XR5; Jerus, "Warn on a thin vault"): the vault's months against a gap of BREAK_GAP, where doubt starts to break a peg (ForeignAccounts.monthsHoldingGa... |
| 5485 | 1 | `static String thinVaultWords(ForeignAccounts fx, ForeignAccounts.Regime want, String sym)` | ...with the city's money's mark handed in (pure: the harness reads it without a window). |
| 5488 | 16 | `static String thinVaultWords(ForeignAccounts fx, ForeignAccounts.Regime want, String sym, MoneyReform mr)` | ...and the moneys' units (CUR1) the vault's dollars are shown in: one that has not reformed is the founding's, as before (pure). |
| 5506 | 1 | `private static String cap(String word)` | A word with its first letter capital (pure). |
| 5509 | 11 | `private String regimeApplies(ForeignAccounts fx, ForeignAccounts.Regime r)` | The chip row's Apply button: what pressing it does. |
| 5522 | 9 | `String breakLine(ForeignAccounts fx)` | The last peg that broke and how many have, in words; null before the first (pure). |
| 5536 | 25 | `VBox regimeCard(ForeignAccounts fx, ForeignAccounts.Regime now, ForeignAccounts.Regime want)` | HOW THE D$ IS SET: the four regimes as chips with a line each, the one in force marked, a choice staged until Apply, and what entering it does. |
| 5563 | 6 | `void dropForOther(ForeignAccounts.Regime now, ForeignAccounts.Regime r)` | What a regime picked leaves nothing to apply to goes with the choice, here and on the central bank's page (UX12). |
| 5571 | 23 | `List<Node> regimeFoot(ForeignAccounts fx, ForeignAccounts.Regime now, ForeignAccounts.Regime want, Runnable again)` | The regime staged: its Apply and "Leave it as it is", or nothing while none is; the same on the central bank's page (UX12), which draws itself again. |

### THE PEG (lines 5595-5816)

| line | len | member | says |
|---:|---:|---|---|
| 5598 | 8 | `String pegInfo()` | THE PEG's (i): what holds it, how it breaks, and what a devaluation is. |
| 5608 | 7 | `private String pegAnchorInfo()` | What a peg kept in another money than the US$ adds to THE PEG's (i) (WN4b); nothing for the US$, so its text is what it was (pure). |
| 5617 | 6 | `String pegBreakWords(ForeignAccounts fx)` | The break sentence: what breaks a peg, this month's chance, and where the D$ would land (pure). |
| 5625 | 7 | `static String floorWords(double months)` | The vault's life at this pace, in words: "the floor in 8 months", "under its floor", "not falling" (pure). |
| 5634 | 23 | `private Node[] pegCells(ForeignAccounts fx, double held)` | The four figures under the peg: the shadow rate, what the vault did this month, the vault and its pace (pure of drawing). |
| 5665 | 25 | `private List<Node> anchorPicker(ForeignAccounts fx, boolean inForce)` | The money the peg is kept in (WN4b): a line saying whose it is ("PEGGED TO" under a peg, "TO BE PEGGED TO" while it is only chosen) and a chip for each of the eight that has a rate this month, lit for the one staged (... |
| 5697 | 61 | `VBox pegCard(ForeignAccounts fx, ForeignAccounts.Regime now)` | THE PEG (when it is in force; a short note when it is only staged): the peg with steps to devalue or revalue, the shadow rate, what the vault did this month, its cover and its pace to the floor, how a peg breaks, the ... |
| 5760 | 3 | `private static double[] curTail(double[] all, int from)` | The last CURRENCY_CHART_MONTHS months of a History series (aligned to the months), from the index `from`. |
| 5765 | 5 | `private static double[] curFlat(int n, double level)` | A flat line `n` months long: a level the chart draws across it. |
| 5772 | 8 | `private TimeChart curChart(List<Integer> months, List<TimeChart.Line> lines, TimeChart.Axis axis, double width, double height)` | A small chart of the given lines over `months`, on the left axis given. |
| 5782 | 4 | `private TimeChart.Line curLine(String key, String label, String colour, double[] values, java.util.function.DoubleFunction<Stri...` | One of the page's lines: History's series `key` over the last months, on the left axis, drawn in `colour`, read with `reads`. |
| 5788 | 28 | `Node pegCharts()` | Two small charts under a peg: the rate (the peg while it holds) beside the shadow, and the vault's cover with its floor marked. |

### THE BAND (lines 5817-5902)

| line | len | member | says |
|---:|---:|---|---|
| 5820 | 6 | `String bandInfo()` | THE BAND's (i): the three settings, the two edges and what the vault does at each. |
| 5828 | 17 | `String bandMonthWords(ForeignAccounts fx)` | What the band did this month in a line: the weak edge touched, the strong, or inside (pure). |
| 5852 | 31 | `VBox bandCard(ForeignAccounts fx, ForeignAccounts.Regime now)` | THE BAND (when it is in force; a short note when it is only staged): the centre, slope and width with steps, the two edges, what the band did this month, the shadow's gap from the centre, and the rate and the shadow o... |
| 5885 | 17 | `Node bandChart(ForeignAccounts fx)` | The rate and the shadow over the last CURRENCY_CHART_MONTHS months with today's two edges drawn flat across them, labelled "the band as set now". |

### THE GOLD STANDARD (lines 5903-6087)

| line | len | member | says |
|---:|---:|---|---|
| 5906 | 3 | `static boolean goldPriced(ForeignAccounts fx)` | Whether gold has a price this month, so the mint can be struck against it: the city has the world's file and has played a month (pure). |
| 5911 | 3 | `private String mintWords(double price)` | A mint price in the currency's unit, with the precision used for exchange rates. |
| 5916 | 4 | `private String goldPriceWords(ForeignAccounts fx)` | Gold's price this month, US$ an ounce, as Trade says it: "US$20.67 an ounce" (pure). |
| 5922 | 3 | `private double goldPar(ForeignAccounts fx)` | The par gold would be struck at: the one staged, else the day's rate times gold's price, D$ an ounce; NaN where gold has no price (pure). |
| 5927 | 7 | `String goldEntering(ForeignAccounts fx)` | What entering gold does today: strikes the mint at the par, and the rate that is against the US$ (pure). |
| 5936 | 3 | `private static String coverShare(double cover)` | The gold cover in words: "45.3%", or that there is no money to cover (pure). |
| 5941 | 7 | `static String coverPace(double months)` | How long the gold above the law's cover lasts at the last reprice's sales, in words (floorWords' style): "8 months" (to the law's cover), "under the law's cover", "not falling" (pure). |
| 5950 | 4 | `private static String signedUsd(double thousands)` | A US$ sum with a true minus: "US$1.2M", "−US$340k" (pure). |
| 5956 | 5 | `String goldInfo()` | THE GOLD STANDARD's (i): the mint, the points, the cover and the break. |
| 5963 | 11 | `String goldEventWords(ForeignAccounts fx, ForeignAccounts.GoldEvent e)` | What the US$ did on one of the dates of its own gold history, and what each answer does to the city's money, in a paragraph (pure). |
| 5976 | 20 | `private VBox goldDecision(ForeignAccounts fx)` | The US$'s decision, when one of its dates has opened it: the event, a paragraph, and the three answers (GD3). |
| 6002 | 45 | `VBox goldCard(ForeignAccounts fx, ForeignAccounts.Regime now)` | THE GOLD STANDARD (when it is in force; a short note when it is only staged): the mint price with steps to re-strike it, the centre and the gold points either side, gold's price; the cover against the law's, the gold ... |
| 6049 | 38 | `private VBox goldNote(ForeignAccounts fx)` | THE GOLD STANDARD while only staged: the par to strike, what the vault's gold would cover at it, and where to buy gold first. |

### WHO BUYS AT THE STRONG EDGE (lines 6088-6135)

| line | len | member | says |
|---:|---:|---|---|
| 6091 | 6 | `static String payerSays(ForeignAccounts.EdgePayer p)` | Each payer's line, under its chip: what paying that way does (star 6's own words). |
| 6099 | 6 | `static String payerApplies(ForeignAccounts.EdgePayer p)` | What the payer's Apply says: the chip's words, and that it buys at the strong edge. |
| 6107 | 4 | `static String payerInfo()` | WHO BUYS AT THE STRONG EDGE's (i). |
| 6113 | 22 | `VBox payerCard(ForeignAccounts fx)` | WHO BUYS AT THE STRONG EDGE (star 6): the two payers as chips, the default marked, what is owed now and what has been bought since founding. |

### WHAT THE DIAL AIMS AT (lines 6136-6254)

| line | len | member | says |
|---:|---:|---|---|
| 6139 | 13 | `String aimSays(DebtManager.Aim a)` | Each aim's line, from the model's constants (star 13). |
| 6154 | 6 | `static String mixBase(ForeignAccounts fx)` | Mix adds the currency spread to the prevailing anchor where a tie is in force. |
| 6162 | 7 | `String aimInfo()` | WHAT THE DIAL AIMS AT's (i). |
| 6171 | 1 | `boolean hasUsRate()` | Whether the city has the world file's policy rates (XR4), so the US's rate is the Federal Reserve's; false, and the US's rate is the world's own constant (pure). |
| 6174 | 1 | `String worldsRate()` | What the world's rate is called beside the dial: the US's where it is the Federal Reserve's, the world's where it is the constant (pure). |
| 6177 | 1 | `String worldName()` | ...and as a short word on the rate line: "US" or "world" (pure). |
| 6180 | 8 | `String usRateInfo()` | What the US's rate is this month, in words (pure): the Federal Reserve's policy rate, this month's figure, or the world's own constant for a city with no world file. |
| 6190 | 13 | `String aimDialNow(DebtManager.Aim a, ForeignAccounts fx)` | What each aim would set the dial to now, under the regime in force (pure): a rate; null for a rule that reads inflation before there is a year of prices to read. |
| 6205 | 4 | `String aimWouldSet(DebtManager.Aim a, ForeignAccounts fx)` | ...as a sentence: "It would set the dial to 3.10% now.", or that it has nothing to read yet. |
| 6217 | 37 | `VBox aimCard(ForeignAccounts fx)` | WHAT THE DIAL AIMS AT (star 13): inflation, the currency or a mix as chips, each with the dial it would set now under the regime in force; that it acts only with the autopilot on, with a door to where that is set; and... |

### THE DIAL UNDER A PEG (lines 6255-6330)

| line | len | member | says |
|---:|---:|---|---|
| 6258 | 12 | `String pegDialInfo()` | THE DIAL UNDER A PEG's (i): the tie, the spread, and the trinity. |
| 6272 | 6 | `String tiedWords(double dial, double spread, String plus, String minus)` | The tied dial in words: "2.50% = the US's 2.00% + the spread 0.50%" (the anchor's, "the euro's 2.00%", under a peg kept in another money; "the gold's spread" when the rule aims at the gold), or with the joiners "plus"... |
| 6280 | 3 | `double tiedNow(DebtManager market, ForeignAccounts fx)` | The tied dial now: the peg's (DebtManager.tiedRate()), or the gold's from the cover (goldRate()) under gold (pure). |
| 6292 | 38 | `VBox pegDialCard(ForeignAccounts fx)` | THE DIAL UNDER A PEG (star 5; the board's "the dial is still yours" became the tie): the dial as the US's rate plus the spread, the spread with quarter-point steps - or the rule's, with the autopilot aiming at the cur... |

### BUY OR SELL THE D$ (lines 6331-6366)

| line | len | member | says |
|---:|---:|---|---|
| 6334 | 15 | `String dealWords(ForeignAccounts fx)` | What a deal of DEAL_SHARE of a year's output would do to the rate, under the regime in force (pure). |
| 6351 | 7 | `String dealInfo()` | BUY OR SELL THE D$'s (i). |
| 6360 | 6 | `VBox dealCard(ForeignAccounts fx)` | BUY OR SELL THE D$: what a deal of 1% of a year's output would do, and a door to Trade's reserves, where the dealing is. |

### MONEY - the currency reform (lines 6367-6406)

| line | len | member | says |
|---:|---:|---|---|
| 6384 | 4 | `String reformInfo()` | P37. |
| 6391 | 7 | `static VBox priceTag(String what, String before, String after)` | One price tag: what it is, today, and after the reform in the accent. |
| 6400 | 6 | `static String afterName(Denomination unit, double factor, Currency money)` | What the city's money would be called after lopping by this factor. |

### PROMISES, redrawn for the panel (UX23, mockups 6 and 19) (lines 6407-6760)

| line | len | member | says |
|---:|---:|---|---|
| 6440 | 1 | **type** `record Whom(String key, String page, String icon, int level, String figure, String says, String line, List<...` | One row of the list by whom, worked out without drawing it (pure: the probe reads it as the page shows it): the promise's key and the sub-page it opens, its icon, the LEVEL of the alarm it is coloured by (2 red, 1 amb... |
| 6443 | 1 | `static String whomTone(int level)` | A level's colour: red 2, amber 1, the plain edge 0. |
| 6446 | 6 | `int pensionLevel()` | The pension's level (pure): what the hub's needs() raises it at - 2 a crisis (going short, or no pension), 1 eating out of savings, 0 covered or no pensioner household. |
| 6454 | 7 | `int needLevel(CityNeeds.Kind...kinds)` | The worst level among the city's needs of these kinds (CityNeeds.measure, the lines the strip's circles and the drawer read). |
| 6463 | 9 | `int unaffordableCourses()` | How many courses cost more than anybody can carry (the hub's own count: a burden at Education.MAX_BURDEN). |
| 6477 | 90 | `List<Whom> whom()` | The six rows, worst first (pure): by the level of the alarm each is coloured by, then by what it cost last month, the fixed order (the hungry, seniors, the out of work, the sectors, the sick, the students) breaking a ... |
| 6569 | 9 | `void promisesPage(VBox page)` | The page: the switch, and under it the list by whom with what a payslip loses, or the money as a flow. |
| 6580 | 4 | `void chooseView(String view)` | The switch pressed: the page, redrawn for the other view. |
| 6586 | 11 | `VBox promisesWhom()` | BY WHOM: the six rows, worst first, each a door to its sub-page. |
| 6599 | 16 | `VBox howTheyAre(Whom w)` | Keep the outcome on the row while the programme is open beside it. |
| 6618 | 28 | `VBox whomRow(Whom w, boolean open)` | One row: its icon in the level's colour, how they are doing, its cost, and under them the dials that keep the promise; a card that is a door to the sub-page, marked while its page is open beside the panel. |
| 6648 | 31 | `VBox payslipCard(TaxPolicy live)` | PAYROLL DEDUCTIONS (moved here from Taxes' old Wage page): the wage tax and the three premiums on one bar, each a door - the premiums to their dials. |
| 6685 | 38 | `VBox promisesMoney()` | THE MONEY: the six promises' last month as one flow, under the head it sums to and over the zeros it does not draw. |
| 6729 | 11 | `static String zeroIcon(String key)` | A promise or source's icon, for a zero's pill. |
| 6742 | 4 | `void promiseDoor(String door)` | A node's or a zero's door: a promise's sub-page, or Finances for the treasury (PromisesFlow's own door names). |
| 6748 | 6 | `Node side(Node...cards)` | Cards side by side in the wide sheet, one column in the panel (UX23): a card in the panel is as wide as the page. |
| 6756 | 4 | `Node quietHead(String title, String info, String quiet)` | A section's head with its quiet words at the right in the wide sheet, and under it, wrapped, in the panel (a line of words that is never cut has no room beside a title there). |

### PROMISES - the pension (lines 6761-6969)

| line | len | member | says |
|---:|---:|---|---|
| 6793 | 1 | **type** `record Month(String word, String says, String tone)` | What a household's month means, in one of three forms (0.7.27, P42): its chip's word, its sentence and its verdict colour. |
| 6796 | 15 | `Month pensionerMonth()` | A pensioner household's month (pure: the probe reads it). |
| 6812 | 48 | `void pensionPage(VBox page)` |  |
| 6866 | 3 | `String payrollBasis(EconomyManager em, String payroll)` | What a card's figures off the wages stand against, as its caption (EIF1): last month's payroll, and while none has run that there is none - a city before its first month, on the opening policies (ui/OpeningPolicies) a... |
| 6874 | 3 | `static String seniorsBasis(EconomyManager em)` | What the seniors' figures stand against (EIF1): those who live here, and with none that there are none. |
| 6879 | 3 | `static String claimantsBasis(Unemployment u)` | What EI's figures stand against (EIF1): the claimants as they stand, and with none that there are none. |
| 6883 | 3 | `private static String payrollLabel(EconomyManager em, String label)` |  |
| 6890 | 3 | `double insuredMaximum(Unemployment u)` | The insured maximum (EIF1): the month's own, and before the first month has struck one what today's unskilled wage makes it. |
| 6895 | 11 | `VBox contributionCard(EconomyManager em, TaxPolicy policy)` | WHAT WORKERS PAY IN (P-4): the contribution, its own Apply; collected, covered, out of the treasury and a payslip before and after (M3: struck on the wage bill, so a dial at nothing previews something - B9). |
| 6908 | 19 | `DoubleFunction<List<Effect>> contributionEffects(TaxPolicy policy)` | The contribution's effects at any value of its thumb (pure: the probe reads them). |
| 6929 | 16 | `VBox pensionDialCard(EconomyManager em, TaxPolicy policy, HouseholdBalance bal)` | WHAT SENIORS RECEIVE (P-5): the pension, of the FOUNDING unskilled wage (B10, D9), its own Apply; each senior, paid, out of the treasury and what one pensioner household would have. |
| 6947 | 22 | `DoubleFunction<List<Effect>> pensionEffects(TaxPolicy policy)` | The pension's effects at any value of its thumb (pure: the probe reads them). |

### PROMISES - the out of work and the students (2026-09-11) (lines 6970-7023)

| line | len | member | says |
|---:|---:|---|---|
| 6993 | 3 | `static String cost(double v)` | Money a line takes out of the treasury, a surplus with a true minus: "$2.5M", "−$1.0M". |
| 6997 | 26 | `void outOfWorkPage(VBox page)` |  |

### PROMISES - food (0.7.45; the UI spec's 2.3 and D6) (lines 7024-7248)

| line | len | member | says |
|---:|---:|---|---|
| 7036 | 7 | `void foodPage(VBox page)` |  |
| 7045 | 26 | `VBox whoGoesWithoutIn(Runnable shops)` | The same food breakdown in both layouts, wrapping in the dock. |
| 7073 | 15 | `VBox aidList(List<AidRow> rows)` | WHO WOULD GET IT's rows in the panel: a row a household kind, its name and the baskets it got, a bar of them, and who is in it under. |
| 7090 | 6 | `String foodStatus(double share)` | The dial card's status (pure: the probe reads it): who a voucher would go to at the last sale's price. |
| 7105 | 15 | `VBox foodAssistanceCard(TaxPolicy policy)` | FOOD ASSISTANCE (0.7.43; its own tab since 0.7.45), its own Apply: the treasury's voucher toward an eligible household's baskets - what it would have paid at the last sale, the households who would hold one, the baske... |
| 7122 | 11 | `DoubleFunction<List<Effect>> foodEffects(TaxPolicy policy)` | The food assistance dial's effects at any value of its thumb (pure: the probe reads them). |
| 7135 | 1 | **type** `record AidRow(int row, String name, double got, String gotWords, String figures)` | One row of WHO WOULD GET IT, worked out without drawing it (pure: the probe reads them). |
| 7138 | 18 | `List<AidRow> aidRows()` | WHO WOULD GET IT's rows: every household row a voucher would reach or did, most eligible first. |
| 7162 | 6 | `static String basketShare(double share)` | Baskets got per basket needed, as a row says it: "got 0.58 of a basket", "got every basket", "got no basket" for nothing, and a share too small for two places in words ("got almost no basket"). |
| 7170 | 17 | `VBox whoWouldGetIt()` | WHO WOULD GET IT (the UI spec's 2.3 item 3): a row a household kind, its baskets got per basket needed, who a voucher reaches. |
| 7189 | 11 | `VBox eiPremiumCard(EconomyManager em, TaxPolicy policy)` | What workers pay for EI (E-3), its own Apply: raised, and what EI and the grants take from the treasury. |
| 7202 | 8 | `DoubleFunction<List<Effect>> eiPremiumEffects(TaxPolicy policy)` | The EI premium's effects at any value of its thumb (pure: the probe reads them). |
| 7212 | 14 | `VBox eiBenefitCard(EconomyManager em, TaxPolicy policy, Unemployment u)` | What EI replaces (E-3), its own Apply: the pool's bill, a claimant's cheque and the treasury's share, struck on the pool (M5). |
| 7228 | 5 | `String eiNow(Unemployment u, double benefit)` | What the EI dial's figure is, and the cover's is not (UX23, Checks to settle 6): the claimants as they stand times today's cheque, where the cover and the Promises list print last month's books. |
| 7238 | 10 | `DoubleFunction<List<Effect>> eiBenefitEffects(TaxPolicy policy)` | The EI benefit's effects at any value of its thumb (pure: the probe reads them). |

### PROMISES - the clinic's price, and a premium (2026-09-19) (lines 7249-7442)

| line | len | member | says |
|---:|---:|---|---|
| 7274 | 1 | **type** `record Corner(String word, String says)` | The corner the city is in (P62): its chip's word, and its sentence. |
| 7276 | 23 | `Corner corner()` |  |
| 7301 | 7 | `String coverWords()` | P63's line: what the fees and the premium cover - or that the service cost nothing (B19: it read "Fees cover 0% of the cost" in a city with fees and no cost). |
| 7309 | 41 | `void healthPage(VBox page)` |  |
| 7352 | 16 | `String turnedAwayInfo()` | P64, both layers. |
| 7370 | 23 | `VBox feeCard(Healthcare care, TaxPolicy policy)` | WHAT A PATIENT PAYS (S-4), its own Apply: the break-even marked on the dial, the three fees, the fees at full and the treasury's share - at full service both sides (B13). |
| 7395 | 18 | `DoubleFunction<List<Effect>> feeEffects(TaxPolicy policy)` | The care fee's effects at any value of its thumb (pure: the probe reads them). |
| 7415 | 17 | `VBox healthPremiumCard(EconomyManager em, Healthcare care, TaxPolicy policy)` | WHAT EVERY WAGE PAYS (S-5), its own Apply: raised, and the treasury's share. |
| 7434 | 8 | `DoubleFunction<List<Effect>> healthPremiumEffects(TaxPolicy policy)` | The health premium's effects at any value of its thumb (pure: the probe reads them). |

### PROMISES - the schools: the price of a place, who pays it, and the (lines 7443-7977)

| line | len | member | says |
|---:|---:|---|---|
| 7494 | 1 | `static String schoolKey(EducationType kind)` | The staged key of one school kind's own price (0.7.6): "tuitionScale:UNIVERSITY". |
| 7497 | 1 | `static String scaleWords(double scale)` | A tuition scale as the page writes it: "x1.00". |
| 7500 | 13 | `static String grantWords(TaxPolicy.GrantBasis basis, double amount, double level)` | The grant in words, for a line that names it: "15% of an unskilled wage a month". |
| 7515 | 8 | `static String basisName(TaxPolicy.GrantBasis basis)` | What a basis is called on its chip. |
| 7525 | 4 | `static String amountWords(TaxPolicy.GrantBasis basis, double amount, double level)` | How a basis's amount reads on its dial: dollars, or a percentage of the thing it is a share of. |
| 7555 | 3 | `double stagedScaleOf(TaxPolicy policy, EducationType kind)` | The scale a preview prices one kind of school at: its own lever if staged, else every school at once if that is, else what it is (0.7.6). |
| 7559 | 46 | `void schoolsPage(VBox page)` |  |
| 7607 | 5 | `static List<EducationType> schoolKinds()` | The nine kinds a school can be, in EducationType order: everything bar NONE (TaxPolicy's own list, which it keeps to itself). |
| 7614 | 4 | `Lever register(Lever lever)` | A dial on this page, registered so the tray can name and apply it. |
| 7620 | 4 | `Lever kindLever(EducationType kind, TaxPolicy policy)` | One kind's own price, as a lever. |
| 7626 | 2 | **type** `record Course(EducationType kind, double now, double then, boolean standing, double places, double students...` | One course's row, worked out without drawing it: its burden now and staged, whether a school of it stands, and its four figures. |
| 7630 | 11 | `List<Course> courses(Education schools, TaxPolicy policy, double[] places)` | The nine courses (pure: the probe reads them): what a place costs a family as a share of a month's wage, at the city's price and share and at the staged ones (PolicyPreview.schoolBurden()). |
| 7643 | 18 | `VBox burdenRows(Education schools, TaxPolicy policy, double[] places)` | WHO CAN AFFORD A PLACE: the nine as bars on 0 to 100% of a month's wage with a tick at MAX_BURDEN, red past it; each opens into its own price. |
| 7663 | 66 | `HBox courseRow(Course c, double scale, boolean shown, Runnable toggle)` | One course: its name ("▸ its price"), its bar - red past the line where nobody enrols - with the staged burden a ghost, its figure, and "no school" when none stands. |
| 7737 | 28 | `VBox kindCard(Course c, TaxPolicy policy)` | One kind's own price, opened in place (K-3): its dial - greyed with nothing standing, since a price for a school the city does not have moves nothing today, though every school at once still sets it - its places, stud... |
| 7767 | 16 | `DoubleFunction<List<Effect>> kindEffects(Course c, TaxPolicy policy)` | A kind's own price's effects at any value of its thumb (pure: the probe reads them). |
| 7785 | 7 | `VBox shareCard(Lever lever, Education schools, TaxPolicy policy)` | The city's share of tuition (K-1, registered): what households pay and what the city waives before and after, and THE BUDGET. |
| 7794 | 14 | `DoubleFunction<List<Effect>> shareEffects(TaxPolicy policy)` | The city's share's effects at any value of its thumb (pure: the probe reads them). |
| 7810 | 11 | `VBox schoolsMonthCard(Education schools)` | THE SCHOOLS THIS MONTH (K-2), footing: staff and buildings, less what households paid, is the net cost; the tuition waived beside it in grey, outside the sum (B17, D13). |
| 7823 | 14 | `VBox everySchoolCard(Lever lever, TaxPolicy policy)` | Every school at once (K-3, registered): its dial ("a price per school" until moved, once the nine have parted), what the courses are billed and households pay, and THE BUDGET. |
| 7839 | 13 | `DoubleFunction<List<Effect>> everySchoolEffects(TaxPolicy policy)` | Every school's price's effects at any value of its thumb (pure: the probe reads them). |
| 7854 | 20 | `String grantInfo(TaxPolicy policy)` | P53, with its figures. |
| 7882 | 43 | `VBox grantCard(TaxPolicy policy)` | What a student is granted (K-5, registered): the basis as chips - a chip stages the basis AND today's grant re-expressed in its unit, so the switch alone changes nothing until the amount moves - and the amount's dial ... |
| 7927 | 15 | `DoubleFunction<List<Effect>> grantEffects(TaxPolicy policy)` | The grant's amount's effects at any value of its thumb (pure: the probe reads them). |
| 7953 | 14 | `VBox loanCard(Lever lever, TaxPolicy policy)` | What the loan costs them afterwards (K-6, registered): what is owed and repaid, and a month's interest and THE BUDGET before and after (HouseholdBalance.studentInterestAt()). |
| 7969 | 8 | `DoubleFunction<List<Effect>> loanEffects(TaxPolicy policy)` | The loan rate's effects at any value of its thumb (pure: the probe reads them). |

### PROMISES - the standing subsidies (lines 7978-8102)

| line | len | member | says |
|---:|---:|---|---|
| 7996 | 22 | `void subsidyPage(VBox page)` |  |
| 8020 | 5 | `String subsidyStatus(Sector sector)` | What a sector's subsidy says of it: protected or not, and what it was paid last month. |
| 8027 | 4 | `void toggleSubsidy(Sector sector)` | A sector's toggle, which applies at once. |
| 8033 | 14 | `HBox subsidyOutcome(BusinessDebtManager credit)` | The subsidies' outcome: how many of the sectors are protected, what the treasury paid last month, and how many cannot borrow. |
| 8049 | 15 | `HBox subsidyRow(Sector sector, boolean on, boolean blocked)` | A sector's row in the panel: its icon and name, its status under it, what it was paid last month at the right, the lockout's tag, and its toggle. |
| 8066 | 9 | `GridPane openingSubsidies(int across)` | The same cards on the opening policies (FO2): a toggle is staged, for Start to set, where the page's applies at once. |
| 8077 | 15 | `private GridPane sectorGrid(int across, java.util.function.Function<Sector, VBox> draw)` | A card a sector, `across` of them side by side. |
| 8094 | 8 | `private VBox subsidyCard(Sector sector, boolean on, String status, boolean blocked, Runnable toggle)` | A sector's card: protected or not in words, the lockout's tag, and its toggle. |

