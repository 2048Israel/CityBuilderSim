# The code map

Generated 2026-12-19 by `ham.citybuildersim.tools.CodeMap` - do not edit; regenerate with `Regenerate maps.bat` (or `Maps`).

**How to use it.** Open this file first. Every source file is one row here; open `docs/map/NAME.md` for the one you need and it lists that file's banner sections and every method with its line number, so you can read the forty lines that matter instead of the file. `docs/dials.md` has every constant, `docs/month-order.md` the order the month runs in, `docs/harnesses.md` what every check asserts.

**The tree:** 893 files, 979,984 lines, 46,672 methods, 9,711 constants. `GameVersion.VERSION` is "0.9.363", `SAVE_FORMAT` 69.

## model (371 files)

| file | lines | methods | what it is | used by |
|---|---:|---:|---|---:|
| [AdultStage.java](AdultStage.md) | 88 | 10 | The two stages of an adult life inside AgeBand.ADULT: the young, 18-34, and the established, 35-69. | 34 |
| [AdviceValueOracle.java](AdviceValueOracle.md) | 418 | 16 | Independent discounted arithmetic for BuildAdviceCheck's complete-plan law. | 3 |
| [AgeBand.java](AgeBand.md) | 181 | 12 | The six ages of a resident. | 66 |
| [Alerts.java](Alerts.md) | 1,419 | 125 | Every open condition the game warns of, one entry a kind, and what the player has put away. | 31 |
| [ArrivalMix.java](ArrivalMix.md) | 189 | 9 | What the world's movers hold by year: the skill mix a month's arrivals are drawn from, in a city founded the 1900 way. | 13 |
| [Auction.java](Auction.md) | 714 | 47 | The city's paper sold at auction: the bidders, each by its own rule in the game, and the one yield that clears them. | 60 |
| [AuctionTally.java](AuctionTally.md) | 158 | 12 | The city's auctions counted: how many sales the treasury has booked, what they sold and what they asked, how often the stop sat more than a point o... | 7 |
| [AutoBuilder.java](AutoBuilder.md) | 3,850 | 241 | Automatic building (0.7.73): the city's own works ordered for the player once a month - power, water, the roads and their lines, care, schools and ... | 37 |
| [BalanceSheet.java](BalanceSheet.md) | 201 | 30 | A simple balance sheet for one business in the city. | 6 |
| [Bank.java](Bank.md) | 7,938 | 579 | The city's commercial bank: every loan in it, and every default. | 115 |
| [BankRules.java](BankRules.md) | 77 | 10 | The city's saved banking rules, shared by lenders and both policy pages. | 21 |
| [BankSheetFlow.java](BankSheetFlow.md) | 201 | 15 | The commercial bank's statement of financial position as a Sankey (UX22, docs/queue/UX22.md 9; mockup 18): where its money comes from, the bank at ... | 3 |
| [BankView.java](BankView.md) | 42 | 5 | Detail rows and bar scales on the commercial bank's pages. | 2 |
| [BoatSchedule.java](BoatSchedule.md) | 1,068 | 62 | The month's ships, as a pure function of time: which calls the city's sea trade makes, when each arrives, and where each boat is at any moment (0.7... | 21 |
| [BondFaces.java](BondFaces.md) | 200 | 25 | One household cell's bonds: the face per household it holds of each, by the bond's id (CorporateBond.id()), as two arrays kept in id order, the ord... | 2 |
| [BondMarket.java](BondMarket.md) | 2,490 | 208 | The corporate bond market: every bond the city's businesses have issued, who holds each, the order book each trades on, and the rule each participa... | 43 |
| [BookDesk.java](BookDesk.md) | 194 | 21 | The debt book as a desk: every figure the book page and a line's page draw (CD6, spec-city-debt.md section 7, boards 1 and 2), a pure model of what... | 14 |
| [Borrowing.java](Borrowing.md) | 451 | 38 | What the city may borrow, what it is quoted, what the quote does to the city, and the one door that books it: the model behind the borrow screen's ... | 19 |
| [BridgeGround.java](BridgeGround.md) | 157 | 13 | The ground a bridge is surveyed over, read from the World and the city's land: the Earth's terrain, relief and landmass a tile at a time, the city'... | 2 |
| [BridgeSurvey.java](BridgeSurvey.md) | 521 | 29 | The survey of a long bridge's crossing: the shortest chain of plots from the city's own dry ground on a far landmass to its own buildable ground on... | 10 |
| [BridgeView.java](BridgeView.md) | 98 | 11 | What the build card says of a long bridge's crossing: the refusal of a survey in its own words, and the pieces of the line a surveyed crossing gets. | 10 |
| [BridgeWorks.java](BridgeWorks.md) | 126 | 7 | What a long bridge's span costs, in US dollars a metre by kind and by the depth of the water it crosses, and the construction points those dollars ... | 15 |
| [Bridges.java](Bridges.md) | 321 | 31 | The city's long bridges, built and building: for each, the template it was ordered as, its kind, the two landings and the landmass at each end, its... | 11 |
| [BudgetLines.java](BudgetLines.md) | 142 | 8 | The budget's lines as Government's Revenue and Spending list them (UX20, docs/queue/UX20.md 4 and 8): every line a figure NationalAccounts keeps, i... | 10 |
| [BuildAdvice.java](BuildAdvice.md) | 3,764 | 221 | What the city should build next, and why: the Build tab's categories and the measures its five city categories open on, each measure's figure befor... | 106 |
| [BuildCard.java](BuildCard.md) | 2,323 | 139 | One build card's figures, for every one of the buildings in buildings.json (0.7.25; 143 of them since FR3, the Bulk Berth): what it gives the city ... | 78 |
| [BuildLog.java](BuildLog.md) | 162 | 10 | What the city has gained, and when. | 6 |
| [BuildersShort.java](BuildersShort.md) | 371 | 20 | The builders short (FC1): what an order pays a point of work as the builders run out of points for the sites - a premium that rises with the months... | 15 |
| [BuildingCatalog.java](BuildingCatalog.md) | 896 | 30 | Reads the building definitions out of buildings.json. | 26 |
| [BuildingInstance.java](BuildingInstance.md) | 40 | 4 |  | 1 |
| [BuildingManager.java](BuildingManager.md) | 10,728 | 382 | The city's buildings: the catalogue of templates, the stacks standing and on site with the contracts the builders are working to and who placed the... | 225 |
| [BuildingType.java](BuildingType.md) | 255 | 0 |  | 129 |
| [BuildingVisual.java](BuildingVisual.md) | 553 | 24 | How the painted map draws each building type: its class and colour, its footprint (the model's own land for it), whether it is a road and of which ... | 37 |
| [BuildingsStacks.java](BuildingsStacks.md) | 1,038 | 96 | One building type in the city: how many stand, how many are on site, and the progress, material and contract its sites carry. | 117 |
| [BuildingsTemplate.java](BuildingsTemplate.md) | 1,836 | 207 | One kind of building, and what it costs to put up. | 327 |
| [BusinessDebt.java](BusinessDebt.md) | 100 | 14 | Base class for private-sector borrowing. | 13 |
| [BusinessDebtManager.java](BusinessDebtManager.md) | 3,984 | 266 | Private-sector credit. | 66 |
| [BusinessInvestment.java](BusinessInvestment.md) | 2,646 | 216 | Capacity planning for the private sector. | 120 |
| [BusinessLoan.java](BusinessLoan.md) | 72 | 7 | A fixed-term business loan: interest-only each month, principal repaid in full at maturity. | 9 |
| [Buyback.java](Buyback.md) | 432 | 28 | The city's paper bought back in a reverse auction: every holder offers what it holds in slices, each at the price where its own buying rule would s... | 23 |
| [CallPartners.java](CallPartners.md) | 233 | 16 | Who each ship and train of the month calls on: a nation drawn by the month's tonnes of the call's kind of cargo, and the compass bearing of its nod... | 4 |
| [CallTree.java](CallTree.md) | 330 | 18 | What a callable bond is worth, and what the right to call it costs: a Ho-Lee short-rate tree on monthly steps, fitted to the city's curve (CD4, doc... | 12 |
| [CameraPath.java](CameraPath.md) | 237 | 21 | The replay camera's arithmetic without the toolkit (TR1, 2026-10-31): the glide between two marked views, the fly out to the whole Earth and back, ... | 7 |
| [CapSetting.java](CapSetting.md) | 78 | 8 | A cap on the yield an automatic sale takes, saved and said (D28). | 5 |
| [CapitalFlows.java](CapitalFlows.md) | 942 | 59 | Hot money: what comes in chasing a spread, and what happens when it leaves. | 32 |
| [CareType.java](CareType.md) | 170 | 7 | What a healthcare building actually does. | 50 |
| [CausesOfDeath.java](CausesOfDeath.md) | 1,805 | 78 | The causes of death of 1900, and how history and the city take them away. | 13 |
| [CellSpread.java](CellSpread.md) | 64 | 7 | Closed forms for the amounts among a cell's holders (HC1). | 9 |
| [CentralBank.java](CentralBank.md) | 1,713 | 154 | The city's central bank: the balance sheet its money is made on, and the one place money is made or destroyed. | 49 |
| [CentralBankStatements.java](CentralBankStatements.md) | 320 | 17 | The central bank's month as formal statements (CBK1): its income statement down to the profit and what the strike did with it, its balance sheet ag... | 9 |
| [ChainView.java](ChainView.md) | 487 | 43 | The Sectors chain as a pure model (UX21): every sector in its place in the chain from the ground to the shops, what it bought and what it sold in t... | 11 |
| [ChartModel.java](ChartModel.md) | 1,111 | 82 | What a time chart shows, as numbers: the window of months it looks at and how a drag, a wheel, a range button and the overview move it; the ticks o... | 23 |
| [CityBalance.java](CityBalance.md) | 89 | 10 | The city's own balance sheet, as Finances' hub draws it (UX22, docs/queue/UX22.md 1; mockups 9 and 10): what it owns - its treasury and its fund - ... | 3 |
| [CityBasket.java](CityBasket.md) | 122 | 2 | What the city eats: the basket per head, struck from the households' own statements, and the file's reference basket for a city that has none yet. | 1 |
| [CityCalendar.java](CityCalendar.md) | 150 | 13 | Turns the month counter into a date a person can hold in their head. | 112 |
| [CityLand.java](CityLand.md) | 1,439 | 106 | The city's land on the world: whole blocks of a grid lined up with the world - the centre it was founded or converted with, and every purchase sinc... | 80 |
| [CityMap.java](CityMap.md) | 12,449 | 631 | The city map's data: the city's buildings counted by type in each 7.68 km district of its land, placed month by month so nothing placed ever moves,... | 48 |
| [CityMeasures.java](CityMeasures.md) | 470 | 23 | The city's figure for each of the Rankings' 70 measures (spec-leaderboards 6, "Where the game's side comes from"), worked out of its HistorySave an... | 4 |
| [CityNeeds.java](CityNeeds.md) | 1,682 | 86 | NEEDS YOU, measured: everything with a lever, each against its own line, in the order a city is built - the list the left panel's Summary prints, t... | 70 |
| [CityRuns.java](CityRuns.md) | 5,709 | 284 | The city's highways and railway as runs on corridors: each laid month by month from its hub's lines out, straight by preference, never moved, with ... | 21 |
| [CityShore.java](CityShore.md) | 655 | 42 | The city's works on its shore as the map draws them: each sea terminal's box on owned dry ground at the water with its quay run straight out over o... | 20 |
| [ClockPace.java](ClockPace.md) | 311 | 19 | The clock's pace (UP2): how much of each frame the months may take, how often the screen is redrawn and what the redraw cost, and what speed the ci... | 5 |
| [ConstructionControl.java](ConstructionControl.md) | 1,057 | 77 | The player's hand on the construction queue (0.7.22): the order the city's own sites are served in, the sites it has put on overtime, the orders it... | 45 |
| [Consumption.java](Consumption.md) | 827 | 38 | What a household eats, and what changes it. | 11 |
| [CorporateBond.java](CorporateBond.md) | 254 | 30 | A corporate bond: a sector's debt to investors, issued at par through bookbuilding, paying a fixed coupon every month and its whole face at the end. | 30 |
| [CpiCoverageFinding.java](CpiCoverageFinding.md) | 409 | 17 | Nine-component CPI coverage, comparable prices, and native saved observations. | 1 |
| [CpiReferenceFinding.java](CpiReferenceFinding.md) | 195 | 11 | Actual reference expenditure and purchase coverage, using the pre-correction API. | 1 |
| [CreditRules.java](CreditRules.md) | 125 | 20 | The city's saved rules for lending to households (HO4): the card's rate cap and its minimum payment, and the home loan's stress test, GDS and TDS, ... | 14 |
| [Credits.java](Credits.md) | 450 | 24 | The Credits page's sections: the Earth data's attribution, the nations' attribution, the fonts', icons' and libraries' notices with their licences,... | 7 |
| [Crime.java](Crime.md) | 542 | 62 | Crime, the police who deter and catch it, and the prisons that hold who they catch. | 23 |
| [Currency.java](Currency.md) | 467 | 34 | What the city's money is called, and how it is written. | 68 |
| [DataSave.java](DataSave.md) | 3,514 | 600 | sections: land and ore, the shedding warning... | 35 |
| [Debt.java](Debt.md) | 1,582 | 127 | One piece of city paper. | 83 |
| [DebtManager.java](DebtManager.md) | 3,899 | 317 | The city's borrowing: every bond, note and dollar bond the treasury owes, the market that prices the next one, and the policy rate every price of m... | 101 |
| [DebtQuote.java](DebtQuote.md) | 360 | 18 | What a loan would cost, worked out BEFORE the player agrees to it. | 49 |
| [DebtStatistics.java](DebtStatistics.md) | 252 | 21 | Household debt as the statistics offices print it, read from the cells (HC2). | 10 |
| [DecisionLog.java](DecisionLog.md) | 281 | 34 | What the player decided, and when: every change of a policy and every spend at scale, one short line each, at the month it was made (0.7.23). | 60 |
| [DemoCap.java](DemoCap.md) | 152 | 16 | The demo's cap: in the demo build the clock stops at January 1950, fifty years after every city's founding, and the closing screen says so; the pai... | 5 |
| [DemolitionLog.java](DemolitionLog.md) | 148 | 11 | What the city has lost, and when. | 10 |
| [Denomination.java](Denomination.md) | 219 | 15 | The currency's unit, and the power to lop zeros off it. | 28 |
| [Deposit.java](Deposit.md) | 280 | 14 | One field of a resource in the world's ground: which resource, the world cell it is listed in and its place in that cell's list, its centre as a pl... | 65 |
| [DepositMarks.java](DepositMarks.md) | 421 | 40 | The deposits the land office's map marks when it is zoomed far out: which to find for a view, which of them to draw, and the mark each is drawn wit... | 5 |
| [DistrictPicture.java](DistrictPicture.md) | 309 | 17 | A district's picture for the far views: 32 x 32 pixels, a pixel for 8 x 8 plots (240 m), each the colour of one of its 64 plots - the plot a fixed ... | 7 |
| [DistrictPlan.java](DistrictPlan.md) | 8,017 | 295 | One district's street plan: from its ground, the buildings and road plots the city map gives it and the city's highway and railway plots through it... | 23 |
| [EarthData.java](EarthData.md) | 1,465 | 133 | The reader of earth-2.bin (and of earth-1.bin, whose layers it holds), the real Earth's ground as data: its layers' 1-degree tiles inflated into an... | 49 |
| [EarthMemory.java](EarthMemory.md) | 95 | 8 | A memory of the Earth's that the threads reading it share: the last so many things made, by key, the least recently asked for let go past them - an... | 8 |
| [EarthProj.java](EarthProj.md) | 456 | 35 | The real Earth flattened round a city's spot: Lambert's azimuthal equal-area projection on a sphere, forward and inverse, the world's plots in metr... | 29 |
| [EarthSite.java](EarthSite.md) | 724 | 44 | A spot on the real Earth as the founding screen weighs it: whether the game has the Earth's data, the place names a player searches, the spot the s... | 26 |
| [EarthTerrain.java](EarthTerrain.md) | 3,423 | 181 | The real Earth's ground on the world's plots: a tile, a plot, a line or a region at a time, each world cell's land and forest (the cells pass), the... | 31 |
| [EconomyManager.java](EconomyManager.md) | 3,124 | 313 | The private economy: every sector, every market, the credit desk, the tax policy and the national accounts, and the month they run in. | 111 |
| [Education.java](Education.md) | 1,287 | 77 | Who the city teaches, what it costs, and why anybody bothers. | 27 |
| [EducationType.java](EducationType.md) | 191 | 11 | What a school actually teaches. | 60 |
| [Equipment.java](Equipment.md) | 173 | 16 | A piece of equipment a building template carries: what it is called, when it is known, which 1900 form it ends (if any), what fitting it buys and h... | 47 |
| [EquipmentFit.java](EquipmentFit.md) | 501 | 35 | What a piece of equipment would earn a building and what it would cost, and whether that pays: research-design 2.2's rule, steps 1 to 4, and each p... | 33 |
| [EquipmentForms.java](EquipmentForms.md) | 239 | 21 | Sets R0c's 1900 forms from the buildings still without the equipment that ends them: the steam share of each sector, the farms' horse share and the... | 6 |
| [Equity.java](Equity.md) | 1,378 | 121 | The share register: who owns the city's companies, what they paid for them, and what the companies pay them back. | 80 |
| [EstateCustody.java](EstateCustody.md) | 155 | 38 | The treasury's passive owner of assets for which an estate has no heir (HT1). | 7 |
| [Exchange.java](Exchange.md) | 2,892 | 222 | The stock exchange: one order book per company, where every share that changes hands meets its buyer, and the price is the quote: the middle of an ... | 36 |
| [Expectations.java](Expectations.md) | 410 | 20 | What the city expects prices to do, and how far it believes the central bank. | 20 |
| [FamilyModel.java](FamilyModel.md) | 3,363 | 170 | How the city's people are arranged into households, and what each earns. | 49 |
| [FamilyStructure.java](FamilyStructure.md) | 119 | 7 | The shapes a household comes in. | 58 |
| [Feedback.java](Feedback.md) | 297 | 23 | Send feedback's post (LN1): what the player typed, the contact they gave if any, the game's version and the Windows version, as one JSON body to La... | 3 |
| [FinancialOwnerFinding.java](FinancialOwnerFinding.md) | 106 | 7 | Caused absent-owner and positive fractional-owner laws, registered through DenominationCheck. | 2 |
| [FirstGoal.java](FirstGoal.md) | 168 | 17 | The city's first goal (FG1, Jerus 2026-12-11): the next city region of the Rankings' Real world 2025 board to pass in people, one step up at a time... | 6 |
| [FirstHour.java](FirstHour.md) | 366 | 15 | The first hour's words, in one place: the tour's cards and the advice box's next steps read the same strings, and the advice box's next step for a ... | 14 |
| [Fitout.java](Fitout.md) | 198 | 23 | One new building's equipment as its order fixes it (R1e): the pieces of its template it comes WITHOUT, chosen when the order is quoted and frozen o... | 23 |
| [Fittings.java](Fittings.md) | 157 | 15 | The fittings on site: pieces of equipment ordered for a standing building and not yet worked, first ordered first worked. | 5 |
| [FleetEconomics.java](FleetEconomics.md) | 454 | 50 | The economics of changing one template's fleet, at today's prices. | 14 |
| [FleetPlan.java](FleetPlan.md) | 246 | 35 | A paid opening's site, equipment and physical deliveries, or the delivery for a standing refit. | 11 |
| [FloatingRateNote.java](FloatingRateNote.md) | 218 | 20 | A floating-rate note: a coupon every month on the whole face, the month's policy rate plus a margin fixed at the sale, and the face at the end - at... | 12 |
| [FloorView.java](FloorView.md) | 511 | 89 | What the Policy tab's minimum-wage page draws (WS1): the floor against the going rate and the unskilled wage, against the average wage and the worl... | 4 |
| [FollowPlayer.java](FollowPlayer.md) | 174 | 15 | Plays an InputTimeline in real time (TR2, 2026-11-09): the cursor of Follow. | 2 |
| [ForeignAccounts.java](ForeignAccounts.md) | 4,081 | 270 | The city's dealings with the rest of the world: the balance of payments, the reserve position, and the exchange rate. | 97 |
| [ForeignCouponView.java](ForeignCouponView.md) | 50 | 3 | What the Government screen says of the coupons the city pays abroad: the note on its "...of which paid abroad" row, from the moneys the city's fore... | 2 |
| [Formats.java](Formats.md) | 391 | 43 | The formats the game's figures are written in, without the toolkit: money, a percentage, a count with its unit, an axis's tick, a factor. | 115 |
| [Founding.java](Founding.md) | 718 | 68 | How a city was founded: its name, its money's name, and the treasury and the vault the founders left it. | 200 |
| [FoundingMoney.java](FoundingMoney.md) | 79 | 7 | The historical quotes offered to a founder (CUR2). | 5 |
| [FoundingName.java](FoundingName.md) | 73 | 6 | The city's name as the Found-a-city page holds it: blank to begin with, filled by a place searched, and the player's own once they have typed one (... | 3 |
| [FoundingSchools.java](FoundingSchools.md) | 64 | 4 | The schools and the faculty a city is founded with (EDU2): which set of them, by the way it was founded. | 16 |
| [FreightView.java](FreightView.md) | 569 | 35 | The Freight sector's divisions as the screens draw them (batch FR4; docs/studies/spec-freight-and-infrastructure.md 6): the city's freight this mon... | 13 |
| [FuelSplit.java](FuelSplit.md) | 229 | 8 | FUEL, split into the PETROL and DIESEL it became: a save written before 0.7.76 converted once, on its load, before anything is restored (batch O1; ... | 2 |
| [FundLedger.java](FundLedger.md) | 822 | 100 | The city's fund's cost basis: what each holding cost, by the average-cost method, what its sales and maturities realized, what it has paid in incom... | 20 |
| [FundView.java](FundView.md) | 1,018 | 46 | The city's fund as the screens read it (0.7.39): every holding with its average cost and P&L, what the fund has made since it began and by kind, it... | 15 |
| [Game.java](Game.md) | 27,733 | 1386 | sections: A FOUNDING FINDS NO OTHER CITY (NGR1, 2026-11-30), THE CITY FOUNDED THE 1900 WAY, AND WHAT A NEW BUILDING COMES WITH (R1b, 2026-11-05; do... | 478 |
| [GameFiles.java](GameFiles.md) | 1,652 | 133 | Where the game keeps its files, and how it writes them. | 303 |
| [GameLog.java](GameLog.md) | 640 | 32 | Everything the game prints, written somewhere a player can find it. | 14 |
| [GamePrefs.java](GamePrefs.md) | 371 | 50 | How the player likes the window, kept between runs. | 35 |
| [GameVersion.java](GameVersion.md) | 8,458 | 6 | What build this is, and what shape its saves are. | 38 |
| [GapFunding.java](GapFunding.md) | 147 | 16 | How the gap past the cash is paid on the page every "on credit" button opens (UX16): on the overdraft, by a bill or a bond for the gap at the term ... | 13 |
| [Gateways.java](Gateways.md) | 207 | 11 | The city's two gateways - the highway's and the railway's - as one point on the city's edge: the bearing, every SeaRoutes.BEARING_STEP degrees, wit... | 2 |
| [Geology.java](Geology.md) | 1,326 | 49 | The Earth's geology as its deposits read it: each USGS province's class - ocean, shield, fold belt, rift, shelf, basin or other - by the data's nam... | 11 |
| [GlobeFrame.java](GlobeFrame.md) | 1,088 | 93 | The Earth's map as a globe, without the toolkit: where the view looks on the planet, how close and which way is up, how a notch of the wheel, a dra... | 16 |
| [GlobePicture.java](GlobePicture.md) | 513 | 45 | The planet's picture: a code a texel on a latitude-longitude grid at ARCMIN - a World class and, since ET1, its relief - made from the Earth's data... | 11 |
| [GoldPrice.java](GoldPrice.md) | 332 | 22 | Gold's price in US dollars a fine troy ounce, a month at a time (batch GD1; spec-gold-money 4.1): the statute's par to March 1933, a ten-month path... | 13 |
| [Good.java](Good.md) | 1,447 | 26 | A thing that can be made, bought, held, imported and exported. | 229 |
| [GoodsMarket.java](GoodsMarket.md) | 674 | 68 | Where one good clears between whoever makes it and whoever wants it. | 91 |
| [GovernmentFlow.java](GovernmentFlow.md) | 152 | 9 | Government's month as a Sankey (UX20, docs/queue/UX20.md 8, study UX19A mockup 14): each tax and income, Revenue's lines, into what was taken in; o... | 3 |
| [GovernmentPlayer.java](GovernmentPlayer.md) | 99 | 3 | The test player's annual response to the government's wealth, shared by the playtest and its measuring drivers. | 2 |
| [GovernmentView.java](GovernmentView.md) | 269 | 34 | What the government owns net of its paper, in years of its revenue, and the existing levers that can give an excess back (GV1, spec-wealth 3.2). | 12 |
| [GridOffers.java](GridOffers.md) | 356 | 28 | The city's offers on the block grid: on each of its four sides six places, left to right facing out, and in each place one standing offer - a recta... | 11 |
| [HarbourYard.java](HarbourYard.md) | 508 | 31 | The picture of one work on the shore at the near view (HB2, 2026-11-09): its open cargo yard by what it handles, the stock on it at a level, and th... | 4 |
| [Health.java](Health.md) | 450 | 27 | How much of the workforce is off sick this month. | 32 |
| [Healthcare.java](Healthcare.md) | 1,044 | 62 | The city's healthcare service: what it costs, what it collects, and what it does with the dead. | 37 |
| [HistoryGrapher.java](HistoryGrapher.md) | 115 | 1 |  | 1 |
| [HistoryInstallFailure.java](HistoryInstallFailure.md) | 127 | 11 | Save-check fixture: obstruct the final history rename after the coherent predecessor was staged. | 2 |
| [HistorySave.java](HistorySave.md) | 2,883 | 126 | Every month the city has ever lived, one number at a time. | 82 |
| [HoldingsRules.java](HoldingsRules.md) | 97 | 14 | The central bank's saved rules for its holdings of the city's paper: how fast the book moves toward the holdings dial, how it shrinks, its share of... | 11 |
| [HomeContracts.java](HomeContracts.md) | 201 | 20 | The city's home-loan contracts (HO1): one for the loans of a month, a kind (insured or not), a posted rate and an amortization, and what a dollar f... | 7 |
| [HomeFuel.java](HomeFuel.md) | 163 | 19 | The homes' lamp oil and coal: what the households that light with a lamp and heat with a stove ask of the shops each month, as two shares of the ho... | 4 |
| [HomeLoan.java](HomeLoan.md) | 717 | 61 | The underwriting of a household mortgage, as pure arithmetic: what a cell's households need in savings and in income to buy one home at one price, ... | 11 |
| [HomeMarket.java](HomeMarket.md) | 3,310 | 226 | The market for the homes households own (HO1): what Real Estate and the sellers who must sell (an estate, a leaver, a defaulter) list each month, a... | 19 |
| [HomePower.java](HomePower.md) | 208 | 21 | What the households' homes pay the utility for their power (PW8): the kW the homes the households live in draw, cell by cell, the bill struck on it... | 6 |
| [Household.java](Household.md) | 2,083 | 177 | Every household of one shape at one pay tier, as one ledger. | 87 |
| [HouseholdAccounts.java](HouseholdAccounts.md) | 1,877 | 160 | The city's residents, treated as one household. | 40 |
| [HouseholdBalance.java](HouseholdBalance.md) | 8,355 | 544 | The households' balance sheet: what they have saved, what they owe, and what happens in the month they cannot cover the shop. | 109 |
| [HouseholdBooks.java](HouseholdBooks.md) | 175 | 36 | The figures a household's books draw on People's Household money (HHS1), docked beside the panel and in Wide: the shares of take-home, the months o... | 10 |
| [HouseholdFlow.java](HouseholdFlow.md) | 173 | 10 | A household's month as a Sankey (UX20, docs/queue/UX20.md 8, study UX19A mockup 13): the wages, the EI of an adult out of work at its table (HF1) a... | 11 |
| [HouseholdJournal.java](HouseholdJournal.md) | 87 | 11 | The settled detail of Household money (HHS2). | 2 |
| [HousingChoice.java](HousingChoice.md) | 518 | 38 | A bounded household-cell to dwelling-class allocation, retaining valid leases first. | 19 |
| [HousingForms.java](HousingForms.md) | 112 | 11 | The fourteen fixed forms, geometry and capital partitions of the RES1 catalogue. | 14 |
| [HousingInventory.java](HousingInventory.md) | 369 | 39 | Aggregate housing titles, occupants and listings over the physical stacks. | 30 |
| [HousingMarket.java](HousingMarket.md) | 1,286 | 95 | One monthly residential quote and clearing, with saved class prices and actual leases. | 21 |
| [HousingPicture.java](HousingPicture.md) | 578 | 44 | The city's homes laid out as a picture, to scale (REU1): a row for each residential form standing or on site, its building's pictogram and its name... | 3 |
| [HousingRecipe.java](HousingRecipe.md) | 55 | 6 | The fixed dwelling mix and rights delivered by one residential structure. | 22 |
| [HousingView.java](HousingView.md) | 515 | 48 | The city's homes as the Real Estate page draws them (REU1; docs/queue/REU1.md, docs/studies/spec-real-estate.md sections 8, 10 and 14): every resid... | 9 |
| [HydroSites.java](HydroSites.md) | 451 | 33 | The city's hydro sites: where a river and a drop lie on the ground it owns - the places a Hydro Station can be ordered (HY1, 2026-10-26; docs/queue... | 13 |
| [Inbox.java](Inbox.md) | 1,494 | 95 | Everything the city has had to say for itself, newest first. | 22 |
| [IndustryPicture.java](IndustryPicture.md) | 1,667 | 86 | Each materials industry's month drawn as a picture, laid out to scale (0.7.143, batch I12; docs/studies/spec-materials.md 2.13, the study's mockups... | 8 |
| [IndustryView.java](IndustryView.md) | 906 | 64 | Each materials industry's month as a picture (0.7.141, batch I11; docs/studies/spec-materials.md 2.13): where what it worked came from - its fields... | 12 |
| [InflationLinkedBond.java](InflationLinkedBond.md) | 311 | 28 | An inflation-linked bond: a REAL coupon every month on a principal that follows the city's price index, and at the end the indexed principal, never... | 18 |
| [InfrastructureManager.java](InfrastructureManager.md) | 1,364 | 109 | The road network: what the city's buildings demand of it, what it can carry, and what happens when the first number passes the second. | 41 |
| [InputLog.java](InputLog.md) | 500 | 42 | What the player did in a sitting, as a file (TR1, 2026-10-31): the mouse, the keys and the markers beside them - the window's size, the screen open... | 11 |
| [InputTimeline.java](InputTimeline.md) | 390 | 34 | A recording's input logs read as one timeline (TR2, 2026-11-09): which sitting holds each recorded month, the segments those make, where Follow can... | 4 |
| [InterchangeGround.java](InterchangeGround.md) | 169 | 9 | The ground a highway interchange keeps: a 19 x 19 plot reserve centred on each highway x highway crossing (a cloverleaf), an 11 x 11 one beside eac... | 5 |
| [InterimLoan.java](InterimLoan.md) | 35 | 1 | Interim financing: the bank's loan to a sector in the month it defaulted, for what the month's bills left unpaid after its debt was written down, r... | 6 |
| [Investor.java](Investor.md) | 49 | 7 | Whoever is paying for a building. | 21 |
| [JobQualifications.java](JobQualifications.md) | 50 | 4 | The share of modern diploma posts a historical crew requires when no equipment sets its qualifications. | 7 |
| [JobType.java](JobType.md) | 20 | 0 |  | 150 |
| [KeptBondMarket.java](KeptBondMarket.md) | 225 | 11 | KeptCheck's own bond market: native business bonds sold through BondMarket.issue, by a sector of the city at the market's clearing coupon for it, u... | 1 |
| [KeptPaperFixture.java](KeptPaperFixture.md) | 700 | 29 | Native buyer liquidity for KeptCheck's paper, and a completed RE-loss month that tests it (KPB1). | 2 |
| [KeptScrollReading.java](KeptScrollReading.md) | 158 | 12 | The words a player was reading, measured independently of Kept's scroll hold (KAN1). | 9 |
| [KidneyPool.java](KidneyPool.md) | 453 | 29 | The people living with kidney failure, band by band: who enters it each month, whom dialysis serves, and who dies of it unserved (MED5, docs/studie... | 7 |
| [KnownReds.java](KnownReds.md) | 130 | 8 | The common red-line judge for the suite, batch checks and publisher. | 2 |
| [LabourMarket.java](LabourMarket.md) | 1,232 | 81 | What labour costs, and why it costs that. | 35 |
| [LandClassView.java](LandClassView.md) | 150 | 13 | What the land office and the sector statements say about the CLASSES of ground (ET3, spec-earth2-terrain 5.3), in words, worked out without a node:... | 4 |
| [LandDrawing.java](LandDrawing.md) | 308 | 29 | Counts plotted ground and redraws a city's centre to a requested area. | 12 |
| [LandFactors.java](LandFactors.md) | 235 | 19 | Each nation's land factor: what a hectare of its land costs against a hectare of Canada's (1, D21), at the founding and as its output a head moves ... | 8 |
| [LandGrid.java](LandGrid.md) | 439 | 35 | The ground a city owns, as a region quadtree over the world's plots: which holding owns each plot, and how much of any block or rectangle of plots ... | 29 |
| [LandManager.java](LandManager.md) | 3,331 | 302 | The city's land: what it owns, what is built on, and what it sells. | 134 |
| [LandMap.java](LandMap.md) | 2,761 | 169 | The city's land as the map view sees it: the outlines it draws - the centre's blocks, the city's edge as runs along block lines, an offer's rectang... | 32 |
| [LandMarket.java](LandMarket.md) | 1,905 | 118 | The land office's window: twenty-four offers standing, six on each side of the city - in each place a rectangle of whole blocks against the city's ... | 42 |
| [LandParcel.java](LandParcel.md) | 517 | 66 | One offer on the market, as the land office lists it: a rectangle of whole blocks against one side of the city, in one of that side's six places, w... | 69 |
| [LandReads.java](LandReads.md) | 274 | 22 | The Earth's answers for a pointer, an offer card and the island hatch, read away from the screen (MWT2). | 5 |
| [LandSellers.java](LandSellers.md) | 574 | 37 | The nation that sells each plot of a real-Earth world's ground, and an offer's unowned ground split by its sellers. | 7 |
| [LandSellersView.java](LandSellersView.md) | 117 | 5 | What the land office says of who sells an offer's ground: a pure function of the offer's sellers (LandParcel.getSellers()) and the nations' names (... | 3 |
| [LandmassView.java](LandmassView.md) | 683 | 50 | What the screens and the investors' words say of the city's landmasses: pure functions of the model's figures, so that the words are written in one... | 19 |
| [Landmasses.java](Landmasses.md) | 1,573 | 122 | The city's ground counted by landmass, and which landmasses the city's buildings may stand on: its books by landmass (each landmass's owned dry gro... | 45 |
| [LargeExposures.java](LargeExposures.md) | 395 | 28 | The commercial bank's borrowers and connected groups, and the large-exposure limit held against them (LE1): who in an industry owes the bank what, ... | 4 |
| [LaunchNote.java](LaunchNote.md) | 77 | 6 | The launch note: what a player is told each time the game starts, while it is a free demo (LN1), and where Send feedback posts what they write. | 5 |
| [LicenceFees.java](LicenceFees.md) | 734 | 62 | The patent rent on discoveries imported by a city founded the 1900 way. | 32 |
| [LoanPackage.java](LoanPackage.md) | 888 | 67 | A package of a bank's household loans sold as a pass-through: the buyer is paid the loans' interest less the bank's servicing fee and their princip... | 17 |
| [LongTermBond.java](LongTermBond.md) | 208 | 21 | A bond: a fixed coupon every month on the whole face, and the face at the end - at 2, 5, 10, 20, 30 or 50 years, sold in lines that reopen (CD2). | 38 |
| [LuxuryCounter.java](LuxuryCounter.md) | 160 | 10 | The households' discretionary spending: the boutiques and the restaurants, each striking its price against the queue. | 1 |
| [MagnitudeSteps.java](MagnitudeSteps.md) | 62 | 8 | The steps of a count, an area or an amount, following its leading digit. | 7 |
| [MapBuildings.java](MapBuildings.md) | 282 | 27 | What the map says of a building and which buildings a page lights on it (UX5): the card's figures and the lit sets, read off the model's getters an... | 14 |
| [MapFrame.java](MapFrame.md) | 374 | 47 | The map view's arithmetic without the toolkit: where the view looks and how close, how a drag, a notch of the wheel and a held key (0.7.135) move i... | 36 |
| [MapSiteHistory.java](MapSiteHistory.md) | 423 | 26 | The resource sites' plot classes as they change each month, kept sparsely by district for the plans' historical ground. | 2 |
| [MapTiles.java](MapTiles.md) | 1,419 | 80 | The map view's tiles without the toolkit: each tile's ground kept so it is read from the world once, its inputs stamped so a tile is painted again ... | 14 |
| [Markets.java](Markets.md) | 819 | 46 | Every goods market in the city, and the month they clear in. | 58 |
| [MedicalRows.java](MedicalRows.md) | 65 | 5 | Which of the research catalogue's medical rows (M, PM) a city knows in a month, and how far ahead of the world it found each (R2f). | 8 |
| [MediumTermBond.java](MediumTermBond.md) | 256 | 18 | The amortizing bond: the workhorse of municipal finance - at 5 to 30 years in fives, one coupon, each sale its own line (CD2). | 15 |
| [Migration.java](Migration.md) | 1,659 | 70 | Why people move to this city, and the much narrower question of why they leave. | 25 |
| [MiniMapFrame.java](MiniMapFrame.md) | 316 | 32 | The minimap's arithmetic without the toolkit: what the stamp at the rail's foot and its hover preview frame - the city's built-up ground, the groun... | 6 |
| [MoneyAudit.java](MoneyAudit.md) | 1,828 | 46 | Where the money went this month, and whether it all went somewhere. | 135 |
| [MoneyDraft.java](MoneyDraft.md) | 37 | 4 | A sum of money the player can release - typed, or put there by a preset, a step, a quote, a shortfall or a funding gap - with the money's epoch (Ga... | 14 |
| [MoneyReform.java](MoneyReform.md) | 209 | 26 | The moneys reforming themselves (CUR1): one shared date every 150 years from the founding, when every money, the city's and each nation's, drops th... | 23 |
| [MoneyRules.java](MoneyRules.md) | 878 | 70 | Source checks for MKT1: a fixed unit in a caption, dial or cash comparison outlived the reform. | 1 |
| [MoneyText.java](MoneyText.md) | 348 | 56 | Formats figures in the city's current money, including amounts in saved prose. | 32 |
| [Mortgage.java](Mortgage.md) | 615 | 49 | An insured mortgage on a new residential building: a level payment every month over a forty-year amortization, at a rate fixed for a ten-year term ... | 28 |
| [Motoring.java](Motoring.md) | 489 | 33 | The households' car market: the second-hand pass, then the showroom, with the road told what is parked on it - and since 0.7.49 the drivers' fuel a... | 12 |
| [NationalAccounts.java](NationalAccounts.md) | 1,762 | 152 | The city's GDP, measured properly, plus the government's own books. | 69 |
| [Nations.java](Nations.md) | 846 | 48 | The nations beyond the city, each on the world's path: its year - output, people, prices and its money's rate to the US dollar - from the path (His... | 53 |
| [NationsMap.java](NationsMap.md) | 1,071 | 68 | The nations on the map, without the toolkit: the borders simplified and cut to a view, each nation's dot and the name written on its land, what lie... | 12 |
| [NewUnit.java](NewUnit.md) | 349 | 51 | One new building of a template, as it would run (QN1): the recipe, posts, utility draw, output and input of a building ordered now - the pieces it ... | 55 |
| [Notice.java](Notice.md) | 175 | 26 | One thing the city needs told about, and whether anybody has looked at it. | 37 |
| [Observation.java](Observation.md) | 71 | 5 | The played city's path premises, reported without counting a failure. | 11 |
| [Offending.java](Offending.md) | 182 | 5 | Who is at risk of offending, sorted by reason, and the thefts handed to them. | 1 |
| [OilView.java](OilView.md) | 1,349 | 73 | The oil industry on one page (0.7.96, batch O12; docs/studies/spec-oil.md 2.13): the city's wells by kind with what they would lift over the next t... | 7 |
| [OldMetal.java](OldMetal.md) | 418 | 40 | The city's old steel: what it throws out each month that a Scrap Yard can buy and sort into scrap - its scrapped cars, its demolitions, its fabrica... | 27 |
| [OptionalReadGuard.java](OptionalReadGuard.md) | 855 | 40 | Parse-only check of SAVE1's finite optional-input boundary, without loading model classes. | 1 |
| [OptionalReads.java](OptionalReads.md) | 134 | 23 | The one failure boundary for optional saved observations and backup discovery. | 11 |
| [OrderBook.java](OrderBook.md) | 580 | 60 | A limit-order book for one instrument: buy and sell orders from named participants, each a price and a quantity, matched by price-time priority. | 30 |
| [OrderSettlementCases.java](OrderSettlementCases.md) | 313 | 19 | Compare whole-order estimates with the production and sale ledgers of delivered fleets. | 1 |
| [OreView.java](OreView.md) | 71 | 4 | The land office's Ore card as the model reads it (batch I13-L): for each ore the city's ground holds, its deposits, the tonnes still in the ground,... | 2 |
| [OrphanHousehold.java](OrphanHousehold.md) | 42 | 10 | Children no family holds, by age band. | 5 |
| [OutwardInvestment.java](OutwardInvestment.md) | 760 | 50 | Outward investment: what the city's businesses do with money the bank will not pay for. | 19 |
| [OwnerHousehold.java](OwnerHousehold.md) | 117 | 12 | The owner families, as one ledger: one two-adult household per company that has listed and not gone broke. | 12 |
| [Parking.java](Parking.md) | 1,038 | 77 | Aggregate shared parking pools, rights and leases over the housing stock. | 12 |
| [PartnerTrade.java](PartnerTrade.md) | 621 | 44 | The city's trade by partner: what it sold to each nation and bought of each this month and so far this year, by good, and every finished year's tab... | 25 |
| [PartnersView.java](PartnersView.md) | 321 | 16 | The Partners board's and a nation's page's figures (WN6; docs/studies/spec-nations.md 8, boards 2 and 3, D29): the table of who the city trades wit... | 6 |
| [PayTier.java](PayTier.md) | 135 | 6 | The six pay levels a household can be in. | 100 |
| [PendingHistories.java](PendingHistories.md) | 219 | 20 | A native target's temporary full history, bound to the exact city that can publish beside it. | 5 |
| [PolicyDates.java](PolicyDates.md) | 189 | 17 | When Canada first had each of the Policy tab's levers, as history: the game month Canada first had each one in a city founded in January 1900, the ... | 27 |
| [PolicyPreview.java](PolicyPreview.md) | 853 | 65 | What a staged set of the Policy tab's dials would do, by the model's own arithmetic (0.7.36): the tax take under another policy, line by line, and ... | 27 |
| [PolicyRates.java](PolicyRates.md) | 357 | 25 | The policy rates of the eight central banks of the moneys the vault holds (XR4; spec-exchange-rates 3.8, Jerus's calls 9 and 11): the Federal Reser... | 14 |
| [PolicySaveInventory.java](PolicySaveInventory.md) | 377 | 20 | Classifies the keys declared by DataSave and the leaves of its policy carriers. | 1 |
| [PopulationCohorts.java](PopulationCohorts.md) | 845 | 54 | The city's age pyramid, and since the switch, the city's POPULATION. | 53 |
| [PopulationManager.java](PopulationManager.md) | 1,433 | 77 | The working population: the workforce by skill band, the city's posts and their wages by job type, and who fills which post (fillByBand()). | 62 |
| [Ports.java](Ports.md) | 765 | 57 | The city's ports: the berths its sea terminals stand, the share of each kind of cargo they take off the lorries and the railway, and the tonnes tha... | 66 |
| [PowerDispatch.java](PowerDispatch.md) | 497 | 35 | One month's merit order for the city's grid: the rows that make power, the load a month asks of them cut in six half-blocks, and the price each hal... | 36 |
| [PowerDraw.java](PowerDraw.md) | 147 | 4 | The power a building draws when it runs short of full (PL1, 2026-11-30): a standing share of its draw that is there whatever it makes, and the rest... | 9 |
| [PowerView.java](PowerView.md) | 95 | 4 | The power screen's pure projection of a retained dispatch and its struck tariff. | 6 |
| [PriceIndex.java](PriceIndex.md) | 953 | 51 | What a month costs a household, against what it cost at founding. | 44 |
| [PriceLevel.java](PriceLevel.md) | 84 | 5 | The price level a city is founded at, 1900's: the US consumer price index of the calendar's first year over its 2025, and the series it is read fro... | 149 |
| [PrisonerHousehold.java](PrisonerHousehold.md) | 79 | 17 | Adults serving a sentence, as one ledger: the prisoners' ledger. | 7 |
| [PromisesFlow.java](PromisesFlow.md) | 339 | 18 | The six promises' last month as a flow (UX23, docs/queue/UX23.md 5 and 15; study UX19 mockup 19): where the money for each came from (the treasury,... | 3 |
| [QuayCrane.java](QuayCrane.md) | 173 | 11 | The cranes that work a boat at its terminal's quay (HB2, 2026-11-09), as lines and a hook in world plots: where each lies, where its hook is and wh... | 2 |
| [QuayRail.java](QuayRail.md) | 148 | 10 | Which terminals on the harbour's quay the railway reaches (HB2, 2026-11-09), and the plots of track between their boxes: pure, from the shore and t... | 3 |
| [Rankings.java](Rankings.md) | 764 | 41 | The Rankings board as the screen draws it: a measure's table of ranked places, the active city among the real world's 196 nations and 62 city regio... | 8 |
| [RateCase.java](RateCase.md) | 102 | 9 | The homes' power tariff (PW8): what a household pays a kWh its home is delivered, set once a year by a rate case on the test year past, each month'... | 4 |
| [RealDollar.java](RealDollar.md) | 137 | 9 | The real US dollar, constant 2015 dollars, and what the city's money is against it (WN4, D29): the D$ per real US$, the city's real GDP in it, and ... | 8 |
| [Recipe.java](Recipe.md) | 249 | 32 | A way a building runs: what it uses, what it makes, who it needs and what it draws, and when it is known and what piece of equipment it needs. | 24 |
| [RecipeChange.java](RecipeChange.md) | 73 | 5 | One discovery's signed undo, relative to a template's immutable modern figures. | 14 |
| [RecipeChanges.java](RecipeChanges.md) | 833 | 67 | Composes independent discovery changes on the selected process recipe. | 23 |
| [Recipes.java](Recipes.md) | 522 | 37 | Chooses the recipe each part of a stack runs, at the city's own prices, and sets the template's figures to what its buildings run: the driver of R1... | 25 |
| [Recording.java](Recording.md) | 746 | 48 | One recorded city on disk (TR1, 2026-10-31): the folder {@code recordings/<id>/} that "Record this city" keeps, and the one place that knows its fi... | 19 |
| [RefineryView.java](RefineryView.md) | 1,618 | 83 | The refinery's month as a picture (0.7.95, batch O11; docs/studies/spec-oil.md 2.12): the crude it ran and where that came from, the column's cuts,... | 17 |
| [ReformDials.java](ReformDials.md) | 522 | 31 | The paths a policy amount takes from a real step button to the proposed value in the new currency. | 1 |
| [ReformFields.java](ReformFields.md) | 721 | 35 | Reads denomination-sensitive fields from the live model for DenominationCheck. | 1 |
| [ReformFlowTwin.java](ReformFlowTwin.md) | 207 | 17 | The needs and the money diagrams use the same amounts after repeated reforms. | 1 |
| [ReformPanelTwin.java](ReformPanelTwin.md) | 199 | 13 | The money shown on bank, housing and schooling panels survives a currency reform. | 1 |
| [ReformPayments.java](ReformPayments.md) | 270 | 15 | Payments at currency units that exposed the issue floor and the shortfall tolerances. | 1 |
| [ReformTwin.java](ReformTwin.md) | 293 | 16 | Domestic debt and the month's history agree across currency reforms. | 1 |
| [ReplayCity.java](ReplayCity.md) | 224 | 21 | The throwaway copy of a recorded city that replay shows (TR1, 2026-10-31): a Game of its own, in a scratch folder, that loads any recorded month an... | 7 |
| [ReplayGraphs.java](ReplayGraphs.md) | 92 | 6 | The faint lines behind the city in a replay (TR1, 2026-10-31), without the toolkit: a recorded series read once from the recording's own history, e... | 3 |
| [Research.java](Research.md) | 1,367 | 116 | The city's research (R3): the grants the player sets, the posts they buy, the researchers who fill them, the work piled on each open problem, the d... | 40 |
| [ResearchCatalog.java](ResearchCatalog.md) | 431 | 28 | The research catalogue (R2): every discovery the city's schools can make, read out of research.json: its code, the field that researches it, what i... | 65 |
| [ResearchPreview.java](ResearchPreview.md) | 451 | 26 | What a set of research dials would find in this city over the next YEARS years, from the DISTRIBUTION of the hidden sizes and never from the city's... | 4 |
| [ResearchView.java](ResearchView.md) | 1,323 | 115 | What the research screens draw (R5): every discovery on a timeline by field (found here, or from abroad on its arrival, history's date today), the ... | 24 |
| [Resource.java](Resource.md) | 227 | 13 | The eight things that lie in the world's ground: iron ore, oil, stone, coal, copper, uranium and standing timber, each with how thickly its fields ... | 92 |
| [RetiredHousehold.java](RetiredHousehold.md) | 78 | 11 | A household with nobody of working age in it: a senior or an elder, alone or as a couple, at the pay tier its people retired from. | 11 |
| [Rollover.java](Rollover.md) | 380 | 33 | What falls due next month, refinanced: the treasury's rollover setting and the ledger of the surplus it has netted (0.7.13). | 31 |
| [RunWorks.java](RunWorks.md) | 135 | 4 | What a highway or a railway line needs built on each class of ground beyond what it costs on the flat - cuts and fills on foothill, a viaduct on st... | 5 |
| [SafetyType.java](SafetyType.md) | 72 | 4 | What a safety building does: police, or prison cells. | 16 |
| [SalesFoot.java](SalesFoot.md) | 97 | 3 | A sector's month in the trade record against its books, and the bridge between them, each side to the cent (batch CCB1, built in MTI1, 2026-12-02):... | 2 |
| [SalesTaxLedger.java](SalesTaxLedger.md) | 248 | 24 | The month's sales tax, as tax payable less input tax credits. | 6 |
| [Sankey.java](Sankey.md) | 576 | 52 | A flow as data (UX24, docs/queue/UX24.md; study UX19, set C, mockups 18 and 19): nodes standing in columns, the links between them each a figure th... | 37 |
| [SankeyPaneSections.java](SankeyPaneSections.md) | 337 | 15 | SankeyCheck's sections 4 and 5: ui.SankeyPane on the page, kept across the clock's redraw, and its camera. | 1 |
| [SaveConversions.java](SaveConversions.md) | 652 | 57 | The ordered, one-format steps that bring a saved city and its history to this build. | 7 |
| [SaveCopy.java](SaveCopy.md) | 54 | 5 | The small copies a save's snapshot is made of: a list or map copied, with each element copied too where the elements can change. | 9 |
| [SaveFolderClaim.java](SaveFolderClaim.md) | 173 | 8 | The one game that may write a save folder: an operating-system lock on small files in the game's folder, taken by the launcher before anything else... | 4 |
| [SaveHeader.java](SaveHeader.md) | 183 | 29 | Just enough of a save to label it on the slot list. | 16 |
| [SavePaths.java](SavePaths.md) | 79 | 6 | Physical save paths, including absent targets beneath real parents. | 18 |
| [SaveWriter.java](SaveWriter.md) | 434 | 28 | The one thread saves are written on, for the whole JVM: it takes a finished snapshot of a city and turns it into the save, the map and the history ... | 16 |
| [SavedBackups.java](SavedBackups.md) | 412 | 29 | One recoverable rolling backup generation for a native target's city, map and history. | 3 |
| [SavedCities.java](SavedCities.md) | 327 | 24 | The player's other saved cities as the Rankings board reads them (spec-leaderboards 5, LB3): slots 1 to GameFiles.SLOT_COUNT of a GameFiles, read o... | 6 |
| [SavedGenerations.java](SavedGenerations.md) | 431 | 42 | Bounded publication transactions whose exact content witnesses identify their timelines. | 12 |
| [SavedHistory.java](SavedHistory.md) | 982 | 81 | Ownership and time bounds of a saved history, independently of a successful pair write. | 17 |
| [SavedTimeline.java](SavedTimeline.md) | 339 | 39 | The proven branch of a founded city, with each ancestor bounded by its earliest intervening fork. | 18 |
| [SchoolAttendance.java](SchoolAttendance.md) | 142 | 5 | Who goes to school by year: the share of a basic stage's age who would take a seat there, in a city founded the 1900 way. | 2 |
| [SchoolingLadder.java](SchoolingLadder.md) | 183 | 18 | What each qualification pays after its course's cost, as a level monthly wage. | 8 |
| [SeaLanes.java](SeaLanes.md) | 210 | 15 | The sea lanes a map draws: every leg of every terminal's route once - a leg that many routes share, once - indexed by the district cells it reaches... | 4 |
| [SeaRoutes.java](SeaRoutes.md) | 974 | 45 | Each sea terminal's route out to the world: found once on a grid of the sea at 480 m, pulled straight, sailed from the terminal's quay out to the o... | 6 |
| [Sector.java](Sector.md) | 5,153 | 374 | One business in the city, and the template every sector extends. | 243 |
| [SectorBooks.java](SectorBooks.md) | 1,089 | 61 | A month of books for every business in the city, and last month's too. | 45 |
| [SectorFlow.java](SectorFlow.md) | 294 | 18 | One business's month as a flow (0.7.30): what went in, what its plant made of it and what held the plant back, and what came out - each good's unit... | 22 |
| [SectorPicture.java](SectorPicture.md) | 1,563 | 78 | Every other sector's month laid out as a picture, to scale (UX25): what it bought and from whom at the left, one block for each kind of its works w... | 3 |
| [SectorState.java](SectorState.md) | 348 | 6 | One sector, as a save carries it. | 21 |
| [SectorStatements.java](SectorStatements.md) | 1,391 | 86 | A business's month as formal statements (0.7.74): the income statement classified down through gross and operating profit, the balance sheet in cur... | 39 |
| [SectorView.java](SectorView.md) | 919 | 44 | One sector's month as a picture's figures, for every sector the refinery and the ten industries do not take (UX25): what it bought and from whom, e... | 10 |
| [Sectors.java](Sectors.md) | 516 | 49 | Every sector in the city, in one order, by one name. | 227 |
| [SectorsView.java](SectorsView.md) | 433 | 25 | The Sectors list as a pure model (UX21): a row for each sector with what a screen draws of it, the three orders it is sorted in, the one gate that ... | 13 |
| [ServicesManager.java](ServicesManager.md) | 512 | 43 | / | 16 |
| [ShadowBasket.java](ShadowBasket.md) | 202 | 1 | What a played city WOULD buy, measured against what it spends today. | 0 |
| [ShipShapes.java](ShipShapes.md) | 169 | 10 | How the map draws a boat: its length and beam by its class, its outline and deck marks as points in plots about where it is and the way it heads, i... | 8 |
| [Shipper.java](Shipper.md) | 28 | 5 | A party whose month of trade the freight bills: a sector, or the power plants' fuel (PFR1). | 10 |
| [ShortTermTBill.java](ShortTermTBill.md) | 121 | 14 | A bill: borrow now, repay one lump, no coupon - at 1, 3, 6 or 12 months, each sale its own line (CD2). | 19 |
| [Sickness.java](Sickness.md) | 550 | 40 | Who has been sick, and for how long - and the ones it kills. | 15 |
| [SimulationEngine.java](SimulationEngine.md) | 265 | 5 | The order the month runs in: the sites advance, the roads, the posts and the wages, the people, then the economy and the services. | 1 |
| [SitePreparation.java](SitePreparation.md) | 74 | 3 | What it takes to prepare a foothill site for a building, as builders' work: the earth a pad is cut and filled in and the wall where it meets the sl... | 8 |
| [SocialSecurity.java](SocialSecurity.md) | 150 | 9 | Contributions off every wage, and a pension for everyone too old to work. | 8 |
| [StackCrew.java](StackCrew.md) | 332 | 38 | The whole crew of a projected stack and the signed change between two states. | 26 |
| [StrategicReserve.java](StrategicReserve.md) | 238 | 32 | The city's strategic reserve of crude oil: what it holds, what it paid for it, and what the player has told it to fill and release (0.7.85, batch O... | 16 |
| [StreetCurves.java](StreetCurves.md) | 152 | 8 | A street's smooth line from the plots it is laid on, and the plots that line's band reaches: pure - plots in, points in plots out, no plan and no s... | 4 |
| [StudentHousehold.java](StudentHousehold.md) | 63 | 11 | Full-time students, as one ledger. | 13 |
| [Substations.java](Substations.md) | 80 | 8 | The city's wires: the district Substation (100 MW) and the small distribution substation (5 MW), and their own costs in the power bill. | 28 |
| [SupplierCredit.java](SupplierCredit.md) | 255 | 21 | What a buyer owes its suppliers for stock they let it have on credit (0.7.44): the grocers' trade credit, struck and repaid a month at a time. | 9 |
| [TaxPolicy.java](TaxPolicy.md) | 1,908 | 123 | The city's tax rates - the revenue half of what the player actually decides. | 96 |
| [TempDirs.java](TempDirs.md) | 141 | 7 | The one place a harness, or a scratch city, gets a temporary folder from: one folder per JVM under the system temp folder, deleted when that JVM ex... | 117 |
| [TileGround.java](TileGround.md) | 146 | 12 | Whole tiles' exact counts, kept by region (PLN2): each 32-plot tile's plots by World's classes, its dry ground by relief and its shallow sea after ... | 4 |
| [TilePainter.java](TilePainter.md) | 952 | 45 | Paints one tile of the city map: from the tile's ground, what the city owns of it, its district's street plan through it - each street's kind, widt... | 28 |
| [TileRaster.java](TileRaster.md) | 4,565 | 168 | A painted tile as pixels: an int[] of 0xAARRGGBB, a row at a time, at a whole number of pixels a plot - what the map view hands PixelWriter.setPixe... | 31 |
| [TimeSkipReport.java](TimeSkipReport.md) | 711 | 70 | What happened while you were not watching. | 12 |
| [Timing.java](Timing.md) | 208 | 16 | The suite's clock verdicts and the soft skip for work whose only verdict is time. | 25 |
| [TrackCurves.java](TrackCurves.md) | 377 | 27 | The railway's curves as one geometry, for the drawing and for the trains' routes alike (FX5, 0.8.18): a polyline's corners rounded with arcs of a r... | 9 |
| [Trade.java](Trade.md) | 40 | 4 | One fill: somebody sold somebody some units of a good at a price. | 57 |
| [TradeBand.java](TradeBand.md) | 253 | 21 | The freight band of what the city trades, split into its legs, as the Trade tab draws it (batch FR4; docs/studies/spec-freight-and-infrastructure.m... | 2 |
| [TradeFlow.java](TradeFlow.md) | 157 | 13 | What the city trades across its edge, by good and by partner, as a Sankey (UX22, docs/queue/UX22.md 14; mockup 19): from the nations it bought from... | 3 |
| [TradeFoot.java](TradeFoot.md) | 104 | 3 | The partners' month against the balance of payments' month, and the bridge between them, each side to the cent (batch TPF1, built in MTI1, 2026-12-... | 3 |
| [TradeLanes.java](TradeLanes.md) | 907 | 74 | The city's trade as routes on the Earth's map, without the toolkit: one lane from the city toward each partner, the lanes that go the same way shar... | 11 |
| [TradeRiver.java](TradeRiver.md) | 106 | 6 | Trade's river as a Sankey (UX24, docs/queue/UX24.md 3): the month across the city's edge in three stages, what came in, THE MONTH, what went out, e... | 5 |
| [Traffic.java](Traffic.md) | 60 | 3 | The three things that move, which used to be one number. | 45 |
| [TrainSchedule.java](TrainSchedule.md) | 710 | 54 | The month's trains, as a pure function of time: which trains the city's railed tonnes make, when each reaches its yard, and where each one is at an... | 15 |
| [TrainShapes.java](TrainShapes.md) | 92 | 6 | How the map draws a train: each vehicle's body and its load's mark as points in plots about where it is and the way it heads, and their colours by ... | 3 |
| [TreasuryFund.java](TreasuryFund.md) | 1,515 | 191 | The city's fund: the government's holding of its own city's companies and their bonds, bought on the order book by a rule and by the player's hand,... | 58 |
| [TreasuryJournal.java](TreasuryJournal.md) | 303 | 18 | The treasury's journal: every movement of the city's cash that is neither a budget line nor paper raised or repaid, recorded by name as it happens,... | 18 |
| [TreasuryLine.java](TreasuryLine.md) | 185 | 2 | Every kind of payment the treasury makes, and whether it is a promise. | 12 |
| [TruckSchedule.java](TruckSchedule.md) | 592 | 38 | The month's trucks, as a pure function of time: which loads Haulage's trucks carry, when each reaches its gate, and where each one is at any moment... | 5 |
| [TruckShapes.java](TruckShapes.md) | 95 | 4 | How the map draws a truck: its body as points in plots about where it is and the way it heads, and its colour by what it carries - what ui/MapView ... | 1 |
| [UnemployedHousehold.java](UnemployedHousehold.md) | 93 | 15 | Adults who are out of work, as one ledger per situation. | 17 |
| [Unemployment.java](Unemployment.md) | 631 | 42 | The people out of work: how many, who they were, what Employment Insurance pays them, and who has lost their home. | 20 |
| [UtilitiesHandler.java](UtilitiesHandler.md) | 1,781 | 172 | sections: WATER SUPPLY, THE FRESH WATER LIMIT (0.7.59, batch J2; spec-land 2.3 and star 7)... | 72 |
| [VaultFloor.java](VaultFloor.md) | 110 | 13 | A floor under the vault (UX22, docs/queue/UX22.md, "Two model changes"; mockup 15): a standing order for the treasury to keep N months of imports i... | 6 |
| [VaultView.java](VaultView.md) | 72 | 2 | The vault in eight, and gold (WN6, GD2; docs/studies/spec-nations.md 8, the Trade screen's The reserves with the eight moneys in a table): what the... | 4 |
| [WageBand.java](WageBand.md) | 170 | 7 | The four education bands the wage tax is set by. | 70 |
| [WageLadder.java](WageLadder.md) | 147 | 10 | The wage ladder a city is founded on: today's (PayTier's) or 1901's (the census's). | 12 |
| [WantedPosts.java](WantedPosts.md) | 231 | 22 | The posts the city's businesses wanted this month and the staffing gate would not let them open, and the part of them the labour market prices as i... | 5 |
| [WaterSettled.java](WaterSettled.md) | 84 | 5 | The city's water as its last month settled it: what was asked and not served, and what one more works of each kind would treat (SW2; read by Buildi... | 4 |
| [WorkingHousehold.java](WorkingHousehold.md) | 83 | 13 | A household with an earner in it, at one pay tier. | 25 |
| [WorksValue.java](WorksValue.md) | 941 | 68 | A work's discounted cost and the output its service prevents losing (HW1). | 22 |
| [World.java](World.md) | 2,237 | 127 | The world a city is founded on: a flat square the size of the Earth with its sea, lakes, forest and beaches, the founding site with its lake and ri... | 130 |
| [WorldChain.java](WorldChain.md) | 151 | 4 | The world market's chain: for each good made of other goods, which goods and in what shares of its price, and the order the January solves the good... | 2 |
| [WorldData.java](WorldData.md) | 1,205 | 110 | The reader of world-1.bin, the nations' world as data: the 196 nations and the areas no nation holds, their borders (an owner a 15" cell, and the l... | 38 |
| [WorldEconomy.java](WorldEconomy.md) | 550 | 27 | The rest of the world, which has its own inflation and did not use to: the in-game US dollar's price level, which is the US's own path where the ci... | 17 |
| [WorldMarket.java](WorldMarket.md) | 2,755 | 170 | The world market: each traded good's price in each of the 196 nations on a smooth spatial equilibrium (a CES gravity model), solved once a year, an... | 21 |
| [WorldMeasures.java](WorldMeasures.md) | 388 | 46 | The Rankings' real-world figures: world-2025.json's 196 nations and city regions, the 70 measures each is ranked on, every place's latest figure of... | 14 |
| [WorldMoneys.java](WorldMoneys.md) | 804 | 56 | The world's moneys against the US dollar, a month at a time (WN4; spec-exchange-rates 3.7, spec-nations 5.1): each money's rate is its purchasing-p... | 38 |
| [YearBook.java](YearBook.md) | 1,796 | 91 | The run, one line a year - for READING rather than for drawing. | 30 |
| [YieldCurve.java](YieldCurve.md) | 342 | 24 | The city's curve: a discount factor for every month to fifty years, built from the dial the market expects, the credit spreads, and the shape the t... | 19 |
| [Zoning.java](Zoning.md) | 411 | 40 | The city's zoning (0.7.107, batch Z1): ground held for one sector's buildings - a share of the city's dry ground or a size in square kilometres, at... | 30 |
| [ZoningView.java](ZoningView.md) | 421 | 24 | Policy › Zoning as figures (0.7.109, batch Z2; the project's spec-zoning.md 4, the zoning study's three boards): the hub's four figures, the city's... | 5 |

## sectors (31 files)

| file | lines | methods | what it is | used by |
|---|---:|---:|---|---:|
| [Agriculture.java](Agriculture.md) | 583 | 29 | The fields, and what they cost the city in ground. | 17 |
| [Automotive.java](Automotive.md) | 339 | 9 | The automobile industry. | 4 |
| [BusinessServices.java](BusinessServices.md) | 446 | 19 | Somebody else's work, done here, paid for from outside. | 11 |
| [CementConcrete.java](CementConcrete.md) | 73 | 2 | Kilns and cement plants - Cement & Concrete (0.7.131, batch I7; docs/studies/spec-materials.md 2.1, 2.12 and 5's I7 row; the study's 6): stone's pr... | 7 |
| [CoalMining.java](CoalMining.md) | 526 | 30 | Coal mines and the plants that wash their coal - Coal Mining (0.7.126, batch I6; docs/studies/spec-materials.md 2.1, 2.10 and 5's I6 row; the study... | 13 |
| [Construction.java](Construction.md) | 1,400 | 83 | The builders. | 35 |
| [CopperMining.java](CopperMining.md) | 305 | 13 | Copper mines and the leach plants on oxide fields - Copper Mining (0.7.133, batch I8; docs/studies/spec-materials.md 2.1, 2.4 and 5's I8 row; the s... | 12 |
| [CopperRefining.java](CopperRefining.md) | 304 | 17 | Smelters, refineries and rod mills - Copper Refining (0.7.133, batch I8; docs/studies/spec-materials.md 2.1, 2.7, 2.9, 2.12 and 5's I8 row; the stu... | 17 |
| [ExtractionSector.java](ExtractionSector.md) | 729 | 49 | A sector that digs or cuts one resource out of the ground the city owns: the template every extraction industry of the materials chains extends (0.... | 23 |
| [FoodIndustry.java](FoodIndustry.md) | 105 | 7 | The mills and the plants that feed the shops. | 5 |
| [FoodProcessing.java](FoodProcessing.md) | 667 | 22 | The plants between the farm and the shelf. | 4 |
| [Forestry.java](Forestry.md) | 660 | 40 | The crews that cut the city's forest, and the plantations they plant - Forestry (0.7.138, batch I9; docs/studies/spec-materials.md 2.1, 2.11 and 5'... | 14 |
| [Freight.java](Freight.md) | 2,335 | 120 | The Freight sector: the city's carrier, in the railway's slot (FR2, 2026-10-18; docs/studies/spec-freight-and-infrastructure.md 3.1, D1). | 50 |
| [GoldMining.java](GoldMining.md) | 172 | 16 | Gold mines and their mills recover fine ounces at a geology-dependent grade. | 4 |
| [Haulage.java](Haulage.md) | 1,699 | 111 | Freight's Haulage division: the trucks that carry the city leg of every bulk tonne (FR2, 2026-10-18; docs/studies/spec-freight-and-infrastructure.m... | 37 |
| [HeavyIndustry.java](HeavyIndustry.md) | 418 | 26 | The mills - Iron & Steel since 0.7.120, under the key it was saved by, "Heavy Industry": the arc furnaces, which melt scrap into steel, and since 0... | 36 |
| [LuxuryRetail.java](LuxuryRetail.md) | 600 | 25 | The luxury shops. | 6 |
| [Manufacturing.java](Manufacturing.md) | 519 | 25 | What the city makes out of its own steel, and ships. | 8 |
| [Materials.java](Materials.md) | 144 | 7 | The materials plant. | 2 |
| [Mining.java](Mining.md) | 85 | 4 | Iron mines - Iron Mining since 0.7.120, under the key it was saved by, "Mining" (Jerus's Q2, 2026-10-08: rename, keeping the saved keys). | 33 |
| [Oil.java](Oil.md) | 1,768 | 118 | Oil wells. | 22 |
| [PortDivision.java](PortDivision.md) | 363 | 27 | Freight's Ports division: the crews that work the city's berths, paid by the shippers who use them and paying the city for the quay (FR3, 2026-10-1... | 16 |
| [ProcessingSector.java](ProcessingSector.md) | 809 | 66 | A sector that turns goods into other goods in works it builds by what pays: the template every processing industry of the materials chains extends ... | 27 |
| [Quarrying.java](Quarrying.md) | 437 | 24 | Quarries - Quarrying (0.7.131, batch I7; docs/studies/spec-materials.md 2.1, 2.4, 2.10 and 5's I7 row; the study's 6): the third materials chain's ... | 10 |
| [RealEstate.java](RealEstate.md) | 1,318 | 118 | The landlords. | 32 |
| [RefineryFlow.java](RefineryFlow.md) | 431 | 38 | The refinery as a campus of units, and a month's flow through them (0.7.80, batch O4; docs/studies/spec-oil.md 2.3): the crude units' run cut into ... | 23 |
| [Refining.java](Refining.md) | 2,072 | 123 | The refinery. | 33 |
| [Restaurants.java](Restaurants.md) | 540 | 26 | The kitchens. | 8 |
| [Retail.java](Retail.md) | 1,577 | 119 | The shops. | 56 |
| [SpreadPlanner.java](SpreadPlanner.md) | 895 | 76 | The spread planner (0.7.82, batch O5; docs/studies/spec-oil.md 2.4, and docs/studies/spec-materials.md 2.6): what a processing sector orders - of t... | 53 |
| [WoodProducts.java](WoodProducts.md) | 107 | 2 | Sawmills, and the panel, pulp, paper and pellet mills - Wood Products (0.7.140, batch I10; docs/studies/spec-materials.md 2.1, 2.7, 2.8, 2.12 and 5... | 8 |

## interface (137 files)

| file | lines | methods | what it is | used by |
|---|---:|---:|---|---:|
| [AlertRow.java](AlertRow.md) | 759 | 44 | The alert row (UX3, UX23): a mark for every red alert the game warns of, each with its figure under its icon, the reds in the needs' order (people,... | 11 |
| [AlertsBench.java](AlertsBench.md) | 396 | 56 | The Alerts page in the game's own window, for AlertsCheck's drawn sections: a tab opened by the screen's own door, a row, a tile, a chip, a cross o... | 3 |
| [AlertsScreen.java](AlertsScreen.md) | 1,042 | 70 | The alerts' page (UX3): one alert in the panel - what is happening, its figures, its last two years against the steps it worsens by, what to do abo... | 6 |
| [Arrival.java](Arrival.md) | 196 | 13 | A bench's wait for a page to arrive after a press: until its work is back and nothing moves on it, or, once its work is back, the bench's old fixed... | 2 |
| [BankLabels.java](BankLabels.md) | 140 | 3 | Short captions for the two banks' statements. | 2 |
| [BankPanel.java](BankPanel.md) | 91 | 5 | The Bank tab in the panel (UX12): the switch of its three places (UX22), the commercial bank's Overview and the pages behind it, the central bank's... | 1 |
| [BankRulesPane.java](BankRulesPane.md) | 21 | 1 | A saved banking rule's knob: one Ladder, set at once, its ends, step and reading the dial's. | 1 |
| [BankScreen.java](BankScreen.md) | 6,085 | 267 | The bank tab: whether the city's bank is healthy and what it charges, on an Overview - its state in a sentence, its capital in its band, eight figu... | 13 |
| [BooksBench.java](BooksBench.md) | 868 | 100 | The real window with a page in its panel, measured for BooksPanelCheck (UX10): what of the page lies past the panel, what words are cut short, and ... | 4 |
| [BorrowBench.java](BorrowBench.md) | 1,617 | 205 | The borrow screen in the game's own window, for BorrowScreenCheck (UX15): its page in the panel and wide, the ticket over the map, read as the play... | 6 |
| [BorrowScreen.java](BorrowScreen.md) | 1,543 | 119 | The borrow screen (UX15): an amount, a term, a kind and one button, with the quote and what it does to the city beside them. | 6 |
| [BorrowTicket.java](BorrowTicket.md) | 329 | 22 | The borrow ticket (UX15): one strip over the map - the amount and its presets, the kind as icons, at home or abroad, the term, the quote and the bu... | 1 |
| [BottomConsole.java](BottomConsole.md) | 1,620 | 98 | The map's crowned bottom console (UX14): two independent wings and one fold handle. | 8 |
| [Branding.java](Branding.md) | 124 | 4 | The game's identity on screen: its icon on the window (every size of resources/icons/ handed to the stage, so Windows takes the one it needs for th... | 3 |
| [BuildCatalogue.java](BuildCatalogue.md) | 279 | 12 | What Wide opens on a Build category: every kind at once in a table, by family and group, in the same columns, and sorted by any of them (UX7; UX1's... | 1 |
| [BuildPanel.java](BuildPanel.md) | 828 | 45 | A Build category's page: its head - the fourteen categories as icons in two labelled sets, the filters and the sort - its tiles, a building each, u... | 4 |
| [BuildScreen.java](BuildScreen.md) | 6,814 | 306 | The build tab: the Overview it opens on and the fourteen categories' pages (A CATEGORY'S PAGE, UX7: a tile a building, BuildPanel's, and the card o... | 35 |
| [BuildTiles.java](BuildTiles.md) | 332 | 37 | What a Build page lays out, worked out without drawing it: the category's families, their groups and a tile a building, each tile with the city's c... | 9 |
| [BuildingLook.java](BuildingLook.md) | 309 | 22 | What a building looks like wherever it is named: its icon and its colour, asked in one place. | 13 |
| [CapChips.java](CapChips.md) | 228 | 11 | The highest yield a sale will take, as three chips and a yield box: fair plus a point (the default), a yield the player names, or Fill it (CD2, D28). | 4 |
| [CentralBankScreen.java](CentralBankScreen.md) | 1,286 | 84 | The central bank's pages in the Bank tab: six figures at the top of each - its money, its equity, its month, the rate, inflation and trust - and un... | 15 |
| [CentralDials.java](CentralDials.md) | 722 | 37 | The dials of the central bank, all of them on its page and each drawn one way (UX12): the policy rate, the inflation target, how strictly it is hel... | 9 |
| [ChainPane.java](ChainPane.md) | 185 | 15 | Every sector on the one picture (UX26), on SankeyPane's drawer and camera. | 4 |
| [ChainPaneCheck.java](ChainPaneCheck.md) | 127 | 7 | The combined picture on the real drawer, kept and built new at the same camera (UX26). | 1 |
| [ChartBench.java](ChartBench.md) | 646 | 46 | The time chart as ChartCheck and HistoryCheck drive it (UX23-C): a TimeChart made and handed its lines on the FX thread, then done to as the player... | 3 |
| [ChartFitBench.java](ChartFitBench.md) | 130 | 3 | The full-screen chart on a scene of its own - no stage, no window - laid out at a window's size with some lines picked, for ChartFitCheck (FW10): t... | 1 |
| [CityBuilderSim.java](CityBuilderSim.md) | 83 | 3 | The way in. | 1 |
| [ConsoleBench.java](ConsoleBench.md) | 1,585 | 67 | The bottom console in the real window, read and pressed for UiSteadyCheck (UX14). | 1 |
| [ConstructionBench.java](ConstructionBench.md) | 588 | 69 | The construction page in the game's own window, for ConstructionPageCheck: the page opened by the doors it has, the four figures, the queue's gauge... | 2 |
| [ConstructionScreen.java](ConstructionScreen.md) | 1,678 | 77 | The construction page (0.7.22; one page in the panel since UX23): the builders in four figures, the queue on a gauge of its own, every site once in... | 9 |
| [CreditRulesPane.java](CreditRulesPane.md) | 77 | 4 | The city's rules for lending to households on Policy's Bank rules page, beside the banking rules and the holdings': the card's rate cap and its min... | 1 |
| [CurrencyTable.java](CurrencyTable.md) | 154 | 9 | The country quotes behind More options. | 1 |
| [Danger.java](Danger.md) | 100 | 14 | What colour a figure of the two banks is drawn in when it is a danger (UX12): every line here asks the model where its own minimum, floor or target... | 5 |
| [DemoEndScreen.java](DemoEndScreen.md) | 145 | 7 | The demo's closing screen (CAP1): what the demo build shows when its clock reaches January 1950, and again at each press of play there. | 2 |
| [EconomyPage.java](EconomyPage.md) | 361 | 15 | Sectors' first chip, THE ECONOMY (UX20, mockup 12; it was Government's Output page, 0.7.31): what the city makes and who buys it, beside the list's... | 2 |
| [EdgeBench.java](EdgeBench.md) | 467 | 40 | The drawn edges read in the real window, for DrawnEdgeCheck (UXE1): every chart on show, its words as its last frame drew them against its plot, an... | 4 |
| [FeedbackScreen.java](FeedbackScreen.md) | 198 | 14 | Send feedback's box (LN1): what the player writes, a contact if they want a reply, and Send, which posts it through Feedback.sendLater and says wha... | 5 |
| [FinanceFigures.java](FinanceFigures.md) | 255 | 24 | The figures at the head of each of Finances' pages (batch UX11): four or five a page, each a getter of the model's, worked out without drawing them... | 6 |
| [FinanceSheets.java](FinanceSheets.md) | 413 | 27 | The wide tables of Finances, made from the model's getters and drawn by {@link SheetTable} (batch UX11, mockup 3). | 6 |
| [FinancesBench.java](FinancesBench.md) | 1,349 | 135 | Finances' pages in the real window, in the panel and wide, read from outside for FinancesPanelCheck (UX11): every page of the walk (PagePictures) o... | 5 |
| [FinancesPanel.java](FinancesPanel.md) | 115 | 6 | Finances in the panel (batch UX11): the page's figures in a row and its tabs, which stay, and under them the page in one column, a card's width. | 1 |
| [FinancesScreen.java](FinancesScreen.md) | 7,248 | 348 | The Finances tab: what the city owes and when it falls due, what its paper costs and who holds it, why its money costs what it does, every piece an... | 26 |
| [FirstHourBench.java](FirstHourBench.md) | 2,259 | 288 | The real window for FirstHourCheck (TOUR1): made as a player's launch makes it, or as every bench makes it, on a scratch city; the main menu's New ... | 3 |
| [FollowBench.java](FollowBench.md) | 961 | 34 | The Reenactor on the real window (TR2, 2026-11-09): a city's window made as the game makes it (UserInterface.start on an undecorated stage that is ... | 52 |
| [FollowRules.java](FollowRules.md) | 106 | 3 | What Follow re-enacts of a logged sitting and what it drops (TR2, 2026-11-09): the verdict on one logged input event, from the screen the player ha... | 5 |
| [FoundingScreen.java](FoundingScreen.md) | 1,817 | 108 | Found a city: two steps in a panel at the left of the menu's globe - where, its name and its money; then its starting policies - and the dive into ... | 6 |
| [Frame.java](Frame.md) | 1,011 | 48 | The window's frame (UX2): the city's map as the ground of every screen, and the page laid over it - in the panel, {@link #PANEL_WIDTH} px beside th... | 24 |
| [FrameBench.java](FrameBench.md) | 1,580 | 159 | The real window on a city, for FrameCheck (UX2): the frame as the player meets it - the map on the ground, a rail button's page in the wide sheet o... | 36 |
| [FundScreen.java](FundScreen.md) | 3,344 | 157 | The city's fund on the Finances tab, as a brokerage (0.7.39), one page since UX22: a verdict, its worth over the years, what it holds as a treemap ... | 10 |
| [FundingBench.java](FundingBench.md) | 578 | 68 | The two funding pages in the game's own window, for FundingPageCheck (UX16): Build's page, which every short run opens, and the land office's, whic... | 2 |
| [GhostLayer.java](GhostLayer.md) | 141 | 11 | The ghost cursor (TR2, 2026-11-09): a see-through pointer arrow drawn at a scene point over the replay's window, in {@link Palette#GHOST}, with a r... | 1 |
| [GoalCard.java](GoalCard.md) | 212 | 9 | The city's first goal on the map (FG1, Jerus 2026-12-11): a card under the needs sidebar, its width, naming the next city region of the Rankings to... | 2 |
| [GovernmentPanel.java](GovernmentPanel.md) | 225 | 9 | The Government tab drawn in the panel beside the map (UX10, mockup 4): the five figures, the three pages' chips, and the page in one column, each o... | 1 |
| [GovernmentScreen.java](GovernmentScreen.md) | 2,711 | 142 | The government tab: where the city's money came from and went, the road from what it EARNED through the budget's SURPLUS to what the cash BANKED, w... | 11 |
| [HeadlineRow.java](HeadlineRow.md) | 138 | 8 | The tiles, side by side: equal shares of the row, except that a tile never gets less than its least width - its figure until 0.7.24, the widest of ... | 2 |
| [HeadlineTile.java](HeadlineTile.md) | 235 | 17 | One figure's inside in the strip (UX2; a tile of three rows with a sparkline from 0.7.24 until then): the label in its area's colour on the top row... | 7 |
| [HistoryScreen.java](HistoryScreen.md) | 3,372 | 138 | City History: the city as a shape over time. | 17 |
| [HoldingsRulesPane.java](HoldingsRulesPane.md) | 28 | 1 | The central bank's financing line, under its holdings' rules on its dials (CentralDials): what it has lent the treasury at auction lately, and what... | 1 |
| [HouseholdDebtPanel.java](HouseholdDebtPanel.md) | 171 | 7 | The debt survey on Household money, after HS3's stage page (HC1/HC2). | 2 |
| [Icons.java](Icons.md) | 1,300 | 11 | The rail's icons, as vector outlines - and since 0.7.24 the Build tab's, one per category, the few the frame draws (the money block, the "Needs you... | 45 |
| [InfrastructureScreen.java](InfrastructureScreen.md) | 2,171 | 103 | The infrastructure tab: the roads, the trams, the freight and the ports - four modes, each a chip with its one figure (UX21; the five figures and t... | 6 |
| [InputFence.java](InputFence.md) | 274 | 16 | The window's input fence: a key held down acts once, and the second click of a double-click acts only on what the first press found, as it was then. | 1 |
| [InputRecorder.java](InputRecorder.md) | 257 | 16 | The window's input kept for the replay's ghost (TR1, 2026-10-31): while "Record this city" is on, the mouse and the keys of the sitting - and the m... | 2 |
| [IslandChip.java](IslandChip.md) | 49 | 2 | The chip the map draws on a landmass no port links: its lines of amber mono caption on a dark rounded plate the width of the longer line (MT1, BK1-L). | 3 |
| [Kept.java](Kept.md) | 2,319 | 180 | A page kept between redraws (study UP4, docs/studies/spec-screens-in-place.md): the nodes a screen's code made at its last draw, handed back to the... | 85 |
| [KeptAnchorBench.java](KeptAnchorBench.md) | 1,004 | 30 | Small caused scroll fixtures beside the real-page cases, without playing a city (KAN1). | 2 |
| [KeptBench.java](KeptBench.md) | 7,951 | 801 | The game's kept screens on scenes of their own, without a stage, for KeptCheck and KeptTimingCheck. | 26 |
| [KeptSizesBench.java](KeptSizesBench.md) | 309 | 18 | KMW1's pages: a node's sizes are its draw's, kept or not (KeptSizesCheck). | 2 |
| [KeptTextBench.java](KeptTextBench.md) | 362 | 27 | KLB1's pages: a kept label emptied after it had words, and a kept Text laid out after a label of its words, are what a node built new is (KeptTextC... | 1 |
| [Ladder.java](Ladder.md) | 577 | 47 | One dial, drawn the one way: a "−" worth one step, a slider that snaps to the step, a "+" worth one step, the reading, and a line under them saying... | 27 |
| [LandQuickPicks.java](LandQuickPicks.md) | 1,038 | 36 | The Land office's "Pick it for me" suggestions (LND1-B): up to three compact, 4-connected patches of the cheapest linked dry land joined to the cit... | 8 |
| [LandScreen.java](LandScreen.md) | 4,372 | 214 | The land office: whether the city has room to grow, and which ground to buy - since 0.7.61 round the city's map (batch J4; the project's spec-land.... | 9 |
| [LaunchNoteBench.java](LaunchNoteBench.md) | 572 | 68 | The real window at its first screen, for LaunchNoteCheck (LN1): made as a player's launch makes it, or as every other bench makes it, on a scratch ... | 2 |
| [LaunchNoteScreen.java](LaunchNoteScreen.md) | 68 | 2 | The launch note (LN1): the first screen of a player's window while LaunchNote.SHOWN, over the title's backdrop, with OK to the main menu and Send f... | 5 |
| [LeastWindow.java](LeastWindow.md) | 171 | 11 | The least the game's window is let be: the scene, what the player sees, at least WIDE x HIGH logical px, or what the visual bounds of the screen th... | 7 |
| [Levers.java](Levers.md) | 186 | 5 | The pieces a policy lever is drawn with: the dial card (dialCard(), 0.7.36) - the dial on a card with what it does beside it, which every dial on t... | 5 |
| [MapBench.java](MapBench.md) | 1,354 | 176 | The map's hooks in the real window, for MapHooksCheck, UiSteadyCheck and the pictures (UX5): the view put on a building, the canvas clicked where i... | 2 |
| [MapCards.java](MapCards.md) | 806 | 46 | What stands over the map on the ground (UX5): the small card of the building clicked, beside it, and the legend of the buildings a page has lit, at... | 3 |
| [MapLenses.java](MapLenses.md) | 490 | 38 | What the plain ground draws over the city for a lens or a page, besides the buildings a page lights (UXM1): the traffic lens - every street tinted ... | 2 |
| [MapLit.java](MapLit.md) | 433 | 33 | The buildings lit on the map (UX5): a set a page asked for, outlined over the map's own picture - the city's in Building pink, the market's in Busi... | 3 |
| [MapRead.java](MapRead.md) | 104 | 8 | One current map input's complete answer, handed from a worker to the screen (MWT2). | 2 |
| [MapView.java](MapView.md) | 7,595 | 387 | The city map on screen: one Canvas the land office shows small, 600 x 400, and Expand lays over the window to pan and zoom, drawn from the model's ... | 21 |
| [MapWaitBench.java](MapWaitBench.md) | 1,072 | 132 | The game's window on a city, its map the main view, for MapWaitCheck (MWT1): zoomed a notch at a time, asked whether the screen's thread answers, a... | 1 |
| [MenuGlobe.java](MenuGlobe.md) | 924 | 56 | The title screen's Earth. | 6 |
| [Money.java](Money.md) | 364 | 39 | Every figure the interface prints as money, in one place. | 79 |
| [MoneyBench.java](MoneyBench.md) | 1,569 | 181 | The Bank, the central bank and Trade in the game's own window, for MoneyPagesCheck: each page opened by its screen's own door, in the panel or wide... | 8 |
| [NeedsBar.java](NeedsBar.md) | 307 | 14 | The needs sidebar (UX4, 2026-11-30): the city's eleven needs as small circles and words at the window's right edge, {@link #WIDTH} px wide over the... | 7 |
| [NeedsBench.java](NeedsBench.md) | 305 | 39 | The needs sidebar in the real window, with the handles NeedsBarCheck reads and presses (UX4): FrameBench's window, the sidebar's rows as they are d... | 1 |
| [NightMap.java](NightMap.md) | 268 | 10 | The menu's night photograph of an Earth city (GLB1-A). | 1 |
| [NightPictures.java](NightPictures.md) | 137 | 9 | One city's disposable picture work. | 1 |
| [OpeningBench.java](OpeningBench.md) | 980 | 155 | The real window from its main menu, for OpeningPoliciesCheck (FO2, restated for GLB1-B): a city founded the way a player founds one - New city on t... | 1 |
| [OpeningPolicies.java](OpeningPolicies.md) | 428 | 33 | Step 2 of founding a city, "Starting policies": the model and the two panels of the page where the player answers three questions - pensions, EI an... | 6 |
| [PageDock.java](PageDock.md) | 280 | 18 | A page's docked cards (UX22, docs/queue/UX22.md; docs/studies/ux19/c/README.md, "the docked card"): over the map at the panel's right while a page ... | 13 |
| [PagePictures.java](PagePictures.md) | 701 | 31 | The picture tool (UX1): a copied city's every rail page and sub-page as the real window draws it at 1920x1080, one PNG each, for the interface rewo... | 22 |
| [Palette.java](Palette.md) | 790 | 27 | Every colour, size and spacing this game is allowed to use, in one place. | 104 |
| [PanelBench.java](PanelBench.md) | 2,468 | 287 | The pages of a tab in the real window, in the panel and wide, read from outside for PanelPagesCheck (UX9): every page the walk draws (PagePictures)... | 3 |
| [PanelPieces.java](PanelPieces.md) | 640 | 37 | The shapes a page drawn in the panel is made of (batch UX9, mockup 1): its tabs, its figures in one row, its cards as rows with a ring, the one "Bu... | 32 |
| [PartnersPage.java](PartnersPage.md) | 1,522 | 80 | Trade &gt; Partners (WN6; docs/studies/spec-nations.md 8, board 2) and a nation's page behind it: who the city trades with, nation by nation; for a... | 3 |
| [PeopleScreen.java](PeopleScreen.md) | 7,556 | 363 | The People tab and its second page, Household money. | 9 |
| [Pieces.java](Pieces.md) | 7,269 | 345 | The small pieces of text and layout every screen is made from: a sentence, an alert, a sub-heading, a grid and its cells, a chip strip, a vitals ba... | 79 |
| [PolicyBench.java](PolicyBench.md) | 1,665 | 140 | Policy in the game's own window, for PolicyPagesCheck: each page opened by the screen's own door, a hub tile or a link pressed as a player's hand p... | 3 |
| [PolicyScreen.java](PolicyScreen.md) | 8,104 | 488 | The Policy tab: every number the city sets for itself - the taxes, the wage floor, the price of money and the promises - each a dial with what it w... | 32 |
| [RankingsBench.java](RankingsBench.md) | 241 | 34 | The Rankings tab in the game's own window, for RankingsCheck's panel section: the tab opened by the screen's own door, the card and the tiles as th... | 1 |
| [RankingsScreen.java](RankingsScreen.md) | 2,191 | 106 | The Rankings tab: the active city on a board of the real world's nations and city regions (or of the nations of its own world), measure by measure,... | 4 |
| [Reenactor.java](Reenactor.md) | 466 | 33 | Re-enacts one logged input event in the window (TR2, 2026-11-09): the mouse moved over the copy's real nodes, pressed, dragged, released and clicke... | 2 |
| [RendererBench.java](RendererBench.md) | 120 | 8 | Harness boundary for retired windows and renderer faults; no graphics backend, cache flags or budgets change. | 6 |
| [ReplayCamera.java](ReplayCamera.md) | 399 | 48 | The replay's camera (TR1, 2026-10-31): the two marked views and the glide between them, the fly out to the whole Earth and back, the load of a move... | 4 |
| [ReplayGraphLayer.java](ReplayGraphLayer.md) | 225 | 10 | The faint GDP and population lines behind the city in a replay (TR1, 2026-10-31): one mouse-transparent canvas laid over the window's content and u... | 1 |
| [ReplayMode.java](ReplayMode.md) | 1,712 | 89 | Replay mode (TR1, 2026-10-31): a recorded city (Recording) shown on a throwaway copy of it (ReplayCity) in the game's own window, with a time bar a... | 6 |
| [ReplayMoveProbe.java](ReplayMoveProbe.md) | 1,162 | 39 | What a replay's camera moves show unpainted, measured: it opens the real window full screen on a recorded city in replay mode, runs the seven moves... | 1 |
| [ResearchScreen.java](ResearchScreen.md) | 889 | 54 | Policy > Research (R5; redrawn for the panel by UX23, mockup 7): the fifth Policy area, ONE page where there were three (Overview, Funding and Found). | 6 |
| [SankeyPane.java](SankeyPane.md) | 879 | 56 | The one Sankey drawer (UX24, docs/queue/UX24.md 2): a laid-out {@link Sankey} drawn through Kept, with a camera that zooms and pans. | 18 |
| [SavedPlaces.java](SavedPlaces.md) | 39 | 3 | The Earth's saved cities, one pin per city, the latest save first. | 3 |
| [SchoolingProbe.java](SchoolingProbe.md) | 63 | 2 | Reads the qualification ladder's actual drawing inputs without starting a JavaFX window. | 1 |
| [SectorPanel.java](SectorPanel.md) | 180 | 11 | The Sectors tab drawn in the panel beside the map (UX10, mockup 2): the list, and a business's five pages under its five figures. | 2 |
| [SectorScreen.java](SectorScreen.md) | 8,830 | 431 | The sector economy: every business in the city as a card, and each one's five pages - what goes in and what comes out, the income statement with la... | 20 |
| [ServicesScreen.java](ServicesScreen.md) | 5,204 | 306 | The services tab: the four systems the city runs for its people - health, education, utilities and safety - each opening on an Overview whose one p... | 16 |
| [Settings.java](Settings.md) | 163 | 7 | A setting drawn as a setting (batch UX11): a choice of a few as rows with a ring, the one chosen filled, and what each does under its name; and a s... | 9 |
| [SheetTable.java](SheetTable.md) | 569 | 41 | The wide sheet's table (batch UX11, mockup 3): a first column that stays where it is, the others in named groups with their unit under their headin... | 4 |
| [SignFont.java](SignFont.md) | 71 | 4 | Which signs for the city's money the interface's own faces can draw. | 3 |
| [SingleEdgesBench.java](SingleEdgesBench.md) | 231 | 11 | The single-screen edge words as their actual painters drew them (UXE2). | 1 |
| [Sound.java](Sound.md) | 582 | 44 | The game's sound (SND1): the one class that plays anything. | 7 |
| [SoundBench.java](SoundBench.md) | 394 | 64 | A Sound with an ear for a speaker (SND1): SoundCheck's way into ui.Sound, which plays nothing outside a player's game. | 1 |
| [Statement.java](Statement.md) | 540 | 29 | The rows a statement is built from: a head, a line, a note, a total, a disclosure that opens, and the two-column book the sector pages and the bank... | 57 |
| [StatementView.java](StatementView.md) | 730 | 45 | A formal statement on the page (0.7.74): SectorStatements' rows set as an accountant sets them - a title block, the columns (note, this month, last... | 12 |
| [SteadyBench.java](SteadyBench.md) | 385 | 32 | The real window on a city, page by page, measured for UiSteadyCheck (UX1): every node on the scene, where it sits, and where every scroller stands,... | 3 |
| [SummaryScreen.java](SummaryScreen.md) | 1,570 | 33 | The left panel's content: the summary and the dashboard - the vitals, the alert block, the six lines that are always worth a glance or the thirteen... | 18 |
| [TimeChart.java](TimeChart.md) | 2,983 | 182 | A chart of months (0.7.23): lines over a window the player drags, wheels and ranges through, years on its axis, recessions named on their bands, th... | 21 |
| [ToastRoom.java](ToastRoom.md) | 142 | 7 | The corner a toast stands in, given up by the page (TS1): while a toast shows, the page's foot takes a bottom padding as tall as the toasts and the... | 2 |
| [Tour.java](Tour.md) | 1,126 | 74 | The tutorial over the real window (TOUR1, Jerus 2026-12-10/11; eight cards since TOUR2, 2026-12-13): a layer above everything the window draws - th... | 3 |
| [TradePanel.java](TradePanel.md) | 47 | 3 | Trade &amp; the world in the panel (UX12): its four pages (UX22; six until then) in the panel's 560 px. | 1 |
| [TradeScreen.java](TradeScreen.md) | 4,406 | 212 | The Trade & the world tab: how the city stands against the world this month - what it sells and buys abroad, the month's balance of payments, what ... | 14 |
| [UiProbe.java](UiProbe.md) | 790 | 25 | What the window costs the JavaFX thread as a city ages, measured: it grows the playtest's city to the months it is given, opens the real window on ... | 0 |
| [UserInterface.java](UserInterface.md) | 8,637 | 331 | The window: the stage and its theme, the header - the clock and the speed, the money block, five headline tiles, the rating and the inbox - the rai... | 82 |
| [VaultTable.java](VaultTable.md) | 309 | 17 | The vault in eight moneys and gold (WN6, GD2; docs/studies/spec-nations.md 8, board 3): the first card of Trade &gt; The reserves where the vault h... | 1 |
| [WalkRows.java](WalkRows.md) | 127 | 6 | A waterfall of many steps in the panel's width (UX12): one row a step - its name, its bar standing where the running total was before it and reachi... | 2 |
| [ZoningScreen.java](ZoningScreen.md) | 1,289 | 86 | Policy › Zoning (0.7.109, batch Z2): the fifth Policy area - the city's ground and its zones on one page, a sector's zone on its own page of dial c... | 6 |

## harnesses (332 files)

| file | lines | methods | what it is | used by |
|---|---:|---:|---|---:|
| [AgricultureCheck.java](AgricultureCheck.md) | 528 | 8 | The ground under the loaf. | 0 |
| [AlertsCheck.java](AlertsCheck.md) | 2,099 | 71 | The alert row's model: one mark a kind, in order, put away and back by the rules, and every warning of the game a kind. | 3 |
| [AllChecks.java](AllChecks.md) | 653 | 32 | Runs every harness, one JVM each, and says which failed. | 8 |
| [ArrivalMixCheck.java](ArrivalMixCheck.md) | 398 | 21 | The skill mix of the arrivals by year (R0d slice 2): the year's mix in a city founded the 1900 way, and WageBand's ceilings in every other city. | 0 |
| [AshbourneCheck.java](AshbourneCheck.md) | 771 | 24 | Four findings from Jerus's Ashbourne (slot 2, months 193-241), each caused on a fixture of this harness's own (ASH4; docs/queue/ASH-findings.md, do... | 3 |
| [AshbourneMendsCheck.java](AshbourneMendsCheck.md) | 973 | 30 | Four small mends from Ashbourne, and the founding year's hunger (ASH3; Jerus's Ashbourne findings 13, 15, 10 and 6, docs/queue/ASH-findings.md, and... | 4 |
| [AskProceedsCheck.java](AskProceedsCheck.md) | 711 | 30 | The bond proceeds an open ask has raised pay its works, as a fenced fund pays them: the treasury holds them outside the operating reserve, the orde... | 2 |
| [AuctionCheck.java](AuctionCheck.md) | 2,006 | 49 | The city's paper sold at auction: one clearing yield, and what it costs. | 4 |
| [AutoBuildCheck.java](AutoBuildCheck.md) | 2,340 | 55 | Automatic building (0.7.73, batch N4): AutoBuilder's month held to its rules, in a city it builds for decades and in fixtures that cause each of th... | 4 |
| [BankCheck.java](BankCheck.md) | 5,333 | 37 | The commercial bank, and the families it discharges. | 6 |
| [BankFailureCheck.java](BankFailureCheck.md) | 735 | 23 | The hands-off bank's failures, caused separately and counted across Random cities. | 0 |
| [BankRulesCheck.java](BankRulesCheck.md) | 1,568 | 49 | The window against collateral and the bank's rules as the player's dials. | 5 |
| [BankStanceCheck.java](BankStanceCheck.md) | 584 | 25 | The bank's stance holds across its minimum: a capital plan begins at the first close under it and ends after a year of closes in a row at or over i... | 2 |
| [BasketYearCheck.java](BasketYearCheck.md) | 807 | 37 | The household's basket by year (R0e slice 1): the year's basket in a city founded the 1900 way, today's in every other. | 2 |
| [BondCheck.java](BondCheck.md) | 2,286 | 63 | Corporate bonds (0.7.12): the bond, how it is sold, when a sector takes it over the bank, who loses what in a default, what the bank charges for co... | 3 |
| [BondFacesCheck.java](BondFacesCheck.md) | 271 | 10 | A household cell's bonds in two arrays (BondFaces, OBK1) against the TreeMap they were in before: every operation a caller makes, and every walk an... | 1 |
| [BondPremiumCheck.java](BondPremiumCheck.md) | 1,386 | 53 | The bank's purchased bond premiums carried (BPM1): what the bank pays over face for the city's paper is its cost, carried and amortised over the pa... | 1 |
| [BooksCheck.java](BooksCheck.md) | 299 | 3 | Verifies a sector's income statement and balance sheet, off the template. | 0 |
| [BooksPanelCheck.java](BooksPanelCheck.md) | 2,080 | 78 | Sectors and Government hold in the panel: what a business keeps and what the government takes in are read there, every headline is the sum of the r... | 0 |
| [BorrowCheck.java](BorrowCheck.md) | 844 | 34 | The model behind the borrow screen (Borrowing): what it offers, what it quotes, what it says the quote does to the city, and the one door that book... | 7 |
| [BorrowScreenCheck.java](BorrowScreenCheck.md) | 1,706 | 70 | The borrow screen writes the model's figures and books them: its page (in the panel and wide) and the ticket over the map, in the game's own window... | 0 |
| [BrandingCheck.java](BrandingCheck.md) | 219 | 5 | The game's icon is in the jar at every size it is given, the exe's .ico carries the sizes it should, the store's title art is drawn to the start sc... | 0 |
| [BridgeCheck.java](BridgeCheck.md) | 1,249 | 49 | The long bridges checked (ET6, 2026-10-26; docs/queue/ET6-notes.md): the survey of a crossing on grids of its own making and on the Earth, what a s... | 3 |
| [BridgeMapCheck.java](BridgeMapCheck.md) | 1,015 | 51 | A long bridge that stands is laid by the runs, kept clear by the plans and drawn with its deck (ET6; docs/studies/spec-earth2-terrain.md 6.5 and 6.6). | 1 |
| [BuildAdviceCheck.java](BuildAdviceCheck.md) | 2,328 | 67 | The Build overview's advice (0.7.24): BuildAdvice's rule held to NEEDS YOU's list, to the quote, and to the model's own figures, in a played city -... | 4 |
| [BuildCardCheck.java](BuildCardCheck.md) | 3,202 | 64 | The build card (0.7.25): BuildCard's figures for every building in buildings.json (143 since FR3, the Bulk Berth) held to the model's own reads - t... | 1 |
| [BuildMenuCheck.java](BuildMenuCheck.md) | 433 | 4 | Verifies that every building in the game can describe itself. | 0 |
| [BuildersFirstCheck.java](BuildersFirstCheck.md) | 705 | 17 | The builders' own depots first (0.7.130, batch T1-C): the rule that serves a depot on site the crews' rule would starve - keep there past the month... | 3 |
| [BuildingDataCheck.java](BuildingDataCheck.md) | 1,564 | 18 | The migration's safety net: buildings.json must produce exactly the templates the hardcoded definitions did. | 0 |
| [BuildingStackCheck.java](BuildingStackCheck.md) | 680 | 14 | A building stack that holds more than 2^31 - 1 buildings reads back whole: through an order, through the save and the load, through ScaleCheck's sc... | 0 |
| [BusinessServicesCheck.java](BusinessServicesCheck.md) | 528 | 6 | The sector whose customer is not in the city. | 0 |
| [BuybackCheck.java](BuybackCheck.md) | 1,640 | 50 | The city's paper bought back in a reverse auction (CD4, spec-city-debt.md section 6.2-6.3; D12, D17-D19, D26, D34): every holder but the central ba... | 2 |
| [CalendarCheck.java](CalendarCheck.md) | 318 | 7 | The date on the status bar, and the log of what the city has finished. | 0 |
| [CallCheck.java](CallCheck.md) | 870 | 32 | Callable bonds, the call and "worth calling" (CD4, spec-city-debt.md sections 2.6 and 6.4; D22, D23, D24): a bond of ten years or more may be sold ... | 2 |
| [CapitalFlowCheck.java](CapitalFlowCheck.md) | 967 | 11 | Hot money: does it come for the right reason, and does it leave for one? | 0 |
| [CapitalGainsCheck.java](CapitalGainsCheck.md) | 1,040 | 34 | Household average-cost stocks and investment taxes, through the real fills, census and city (HT1). | 2 |
| [CarCheck.java](CarCheck.md) | 1,513 | 13 | The cars: who buys one, what it costs them, and what it does to the road. | 2 |
| [CardCheck.java](CardCheck.md) | 602 | 16 | Cards inside a household cell: shapes, shocks, minimums, arrears, and the bank (HC1). | 3 |
| [CarryTradeCheck.java](CarryTradeCheck.md) | 430 | 5 | The carry trade: the other side of hot money, and the bank's first borrower. | 0 |
| [CausesOfDeathCheck.java](CausesOfDeathCheck.md) | 1,839 | 45 | Proves the causes of death of 1900 (R0b, slice 1): the model on its own, before the month hands its rates to the cohorts. | 3 |
| [CementConcreteCheck.java](CementConcreteCheck.md) | 368 | 11 | Cement & Concrete, checked (0.7.131, batch I7; docs/studies/spec-materials.md 2.1, 2.3, 2.12, 4 and 5's I7 row; the study's - materials-chains-rese... | 0 |
| [CentralBankCheck.java](CentralBankCheck.md) | 3,257 | 59 | Proves the central bank's books: that money is made and destroyed on them and nowhere else, every price 0.7.0 hangs off the policy rate, and its tw... | 3 |
| [CentralBankCostCheck.java](CentralBankCostCheck.md) | 727 | 31 | The central bank's paper at amortised cost (CBAC1): what it pays over face for the city's paper is its cost, carried and amortised into its profit ... | 1 |
| [CentralBankPaceCheck.java](CentralBankPaceCheck.md) | 1,110 | 37 | Proves the central bank's pace on its holdings and its auction share (CBK2): the pace dial both ways, the runoff's caps, sales at market with the g... | 0 |
| [CentralBankStatementCheck.java](CentralBankStatementCheck.md) | 544 | 20 | The central bank's own statements (CBK1): CentralBankStatements' income statement, balance sheet and money made and destroyed held to the central b... | 1 |
| [ChainViewCheck.java](ChainViewCheck.md) | 445 | 18 | The Sectors chain's model, checked (UX21): ChainView puts each sector in one stage by the one rule, each link's money is the sums of its SectorFlow... | 0 |
| [ChartCheck.java](ChartCheck.md) | 1,260 | 36 | The charts (0.7.23): the player's decisions as the model records them, and the arithmetic City History's charts are drawn by - the window, the tick... | 0 |
| [ChartFitCheck.java](ChartFitCheck.md) | 156 | 4 | The full-screen chart's foot is on the screen (FW10): with the legend wrapped to two rows or three, the chart still ends inside the window and the ... | 0 |
| [ChildcareCheck.java](ChildcareCheck.md) | 684 | 24 | Childcare resized (0.7.71, batch N2): the three childcare centres, the build advice's size that fits the need (BuildAdvice, THE SIZE THAT FITS THE ... | 7 |
| [ClockCheck.java](ClockCheck.md) | 690 | 25 | The clock's pace (UP2): a redraw is paced by what it cost, a frame spends a budget on months and drops what it could not run, the header's speed sa... | 1 |
| [CoalMiningCheck.java](CoalMiningCheck.md) | 683 | 16 | Coal Mining, checked (0.7.126, batch I6; docs/studies/spec-materials.md 2.1, 2.4, 2.10, 4 and 5's I6 row; the study's - materials-chains-research.m... | 4 |
| [ConstructionControlCheck.java](ConstructionControlCheck.md) | 1,133 | 27 | The player's hand on the construction queue (0.7.22): each of ConstructionControl's five rules held to its own arithmetic, in a played city. | 1 |
| [ConstructionPageCheck.java](ConstructionPageCheck.md) | 1,092 | 37 | The construction page holds in the window: the builders in four figures, the queue on a gauge with its two ticks, every site once in one list with ... | 1 |
| [ConstructionTrapCheck.java](ConstructionTrapCheck.md) | 1,653 | 44 | The builders short (FC1) and the foreign crews always on offer beside them (FC2): what an order pays a point of work as the repairs leave the build... | 3 |
| [ConsumptionCheck.java](ConsumptionCheck.md) | 343 | 4 | Verifies the consumption model against the two laws it is shaped to obey, and guards the data file against the Java. | 0 |
| [CopperBufferCheck.java](CopperBufferCheck.md) | 250 | 10 | A stock buffer must not buy feed worth more than its undemanded output (CPB1). | 1 |
| [CopperMiningCheck.java](CopperMiningCheck.md) | 526 | 13 | Copper Mining, checked (0.7.133, batch I8; docs/studies/spec-materials.md 2.1, 2.3, 2.4, 4 and 5's I8 row; the study's - materials-chains-research.... | 6 |
| [CopperRefiningCheck.java](CopperRefiningCheck.md) | 1,516 | 32 | Copper Refining, checked (0.7.133, batch I8; docs/studies/spec-materials.md 2.1, 2.7, 2.9, 2.12, 4 and 5's I8 row; the study's - materials-chains-r... | 1 |
| [CreditCheck.java](CreditCheck.md) | 2,298 | 19 | Verifies private-sector credit: pricing, origination, rollover, cash conservation. | 0 |
| [CreditCrunchCheck.java](CreditCrunchCheck.md) | 1,268 | 34 | A credit crunch and the city's homes (MC1, 2026-11-20): a bank whose leverage ratio binds, standing in its band between its leverage minimum and it... | 0 |
| [CreditsCheck.java](CreditsCheck.md) | 595 | 13 | The Credits page shows every attribution file the exe ships, in full, and the fonts' notice and licence, the icons', the libraries' licences and no... | 0 |
| [CrimeCheck.java](CrimeCheck.md) | 426 | 8 | Crime, the police and the prisons: every claim in claude/crime-has-reasons.md, each with its own cause. | 0 |
| [CrossingCheck.java](CrossingCheck.md) | 520 | 27 | Short crossings of bridgeable water (ET6; spec-earth2-terrain 6.2, D12): the shallow sea is water a road or a railway may bridge, exactly as fresh ... | 0 |
| [CurrencyCheck.java](CurrencyCheck.md) | 1,857 | 56 | Proves the currency under a central bank (0.7.2): the rate answers to the real rate, the vault is spent defending it, and the dial and the carry ap... | 6 |
| [CurrencyRegimeCheck.java](CurrencyRegimeCheck.md) | 2,580 | 79 | Proves the D$'s four regimes - Float, Lean against falls (the default), Band and Peg to the US$ - hold the currency where they say and cost what th... | 8 |
| [CurveCheck.java](CurveCheck.md) | 962 | 45 | Proves the curve from the dial the market expects (CD1, spec-city-debt.md section 3): the expected dial's path, the zero rates it compounds to, the... | 0 |
| [DeathCareFirstCheck.java](DeathCareFirstCheck.md) | 559 | 19 | Death care first while the dead wait (0.7.129, batch T1-B): the rule that serves the city's own cemeteries and crematoria first out of its share of... | 8 |
| [DeathRecordCheck.java](DeathRecordCheck.md) | 977 | 25 | The running totals of the dead, by age and for the orphans and the unhoused. | 0 |
| [DebtExchangeCheck.java](DebtExchangeCheck.md) | 770 | 23 | The exchange gain (loss) on the city's foreign-currency debt (CD7, spec-city-debt.md section 5): each dollar piece carried in US$ and read in D$ at... | 0 |
| [DebtMoneysCheck.java](DebtMoneysCheck.md) | 637 | 19 | The city's paper in any of the eight moneys (CD8, Jerus 2026-10-23): the city sells bills and bonds abroad in the euro, the yen, the pound, the yua... | 11 |
| [DebtStatisticsCheck.java](DebtStatisticsCheck.md) | 120 | 6 | The statistics office's debt figures against distributions and their component sums (HC2). | 0 |
| [DemoCapCheck.java](DemoCapCheck.md) | 340 | 7 | CAP1's harness: the demo build's clock stops at January 1950, in the real window on a played city on scratch, and the paid build plays on, a save m... | 0 |
| [DenominationCheck.java](DenominationCheck.md) | 1,718 | 50 | A currency reform is a change of units, and this is how we know. | 9 |
| [DeskCheck.java](DeskCheck.md) | 1,365 | 35 | The debt desk's figures (CD6, spec-city-debt.md sections 7 and 8): the figures the debt screens used to work out for themselves, held to the model ... | 1 |
| [DeterminismCheck.java](DeterminismCheck.md) | 446 | 19 | The month reads nothing of the machine it runs on: the same city, played in JVMs set up as opposite machines, comes out the same to the bit. | 3 |
| [DialysisCheck.java](DialysisCheck.md) | 841 | 29 | Proves kidney failure's pool (MED5, KidneyPool): its incidence by band is USRDS's, M4's ramp serves it at general care's coverage from history's mo... | 0 |
| [DiscoveryCheck.java](DiscoveryCheck.md) | 1,613 | 46 | The city finds discoveries of its own, and a discovery found here is known here from the month it was found (R3, slice A: Research, and the seam in... | 6 |
| [DistressBleedCheck.java](DistressBleedCheck.md) | 598 | 18 | The distress rule for a price taker whose operating losses the bank's shortfall desk is still lending: it sells its plant over BusinessInvestment.B... | 0 |
| [DrawnEdgeCheck.java](DrawnEdgeCheck.md) | 659 | 27 | No word at or past a drawn edge (UXE1): every word a chart draws on its plot - a flag's, a mark's, a band's name - lies whole inside the plot, and ... | 0 |
| [DriverlessTruckCheck.java](DriverlessTruckCheck.md) | 467 | 23 | The driverless truck (R6b, FE1): the Truck Depot's second piece of equipment, the kit that ends the driver's cab, and what a depot fitted with it d... | 0 |
| [ER1Check.java](ER1Check.md) | 458 | 16 | The growth hold when a full city's treasury cannot buy a whole land offer, and its repair: the offer funded on the land office's bond while a secto... | 0 |
| [EarthCheck.java](EarthCheck.md) | 1,066 | 33 | The Earth's reader (0.7.111, batch E1; the project's spec-earth.md 2 and 8): EarthProj's projection, blend and areas held to the spec's measures, a... | 18 |
| [EarthDepositsCheck.java](EarthDepositsCheck.md) | 789 | 36 | Deposits where the geology says (0.8.12, batch EG1; docs/studies/spec-earth2-terrain.md 8.5): oil by a province's known petroleum, iron on shields ... | 0 |
| [EarthFoundingCheck.java](EarthFoundingCheck.md) | 706 | 18 | Founding a city on the real Earth (0.7.121, batch E4; the project's spec-earth.md 2, 6 and 8): the founding card's figures against the plots they a... | 0 |
| [EarthTerrainCheck.java](EarthTerrainCheck.md) | 2,719 | 65 | The Earth's ground (0.7.115, batch E2; the project's spec-earth.md 3 and 8): EarthTerrain's plots held to the data they are drawn from on the three... | 4 |
| [EducationCheck.java](EducationCheck.md) | 2,173 | 23 | Verifies the schools: who gets taught, who is allowed to practise, and what it costs. | 6 |
| [ElectrolyserCheck.java](ElectrolyserCheck.md) | 507 | 24 | Electrolysis at 46 kWh a kilogram (R6d, FE10: the US energy department's target for a PEM system, 55 today; projected 2034, window 2031-2037): the ... | 1 |
| [EnsembleCheck.java](EnsembleCheck.md) | 470 | 25 | Checks the ensemble runner, driver compilation, policy names and stored baseline. | 0 |
| [EquipmentCheck.java](EquipmentCheck.md) | 1,230 | 48 | Equipment as data, the count of buildings still without it on each stack, R0c's 1900 forms set from that count, and (slice B) what a piece would ea... | 24 |
| [EquityCheck.java](EquityCheck.md) | 595 | 10 | Verifies the share register: who buys, at what price, what they are paid, and that a month with owners in it still adds up. | 0 |
| [EssentialWorksCheck.java](EssentialWorksCheck.md) | 1,645 | 42 | Essential works ordered for their unmet service, including their ground (HW1). | 11 |
| [ExchangeCheck.java](ExchangeCheck.md) | 1,934 | 43 | Verifies the exchange on the order book (0.7.12 round 2): what the desk posts and what it is not obliged to take, who trades with whom and at what ... | 11 |
| [ExchangeRateCheck.java](ExchangeRateCheck.md) | 1,714 | 59 | Proves the D$ is a float that follows its parity and swings like a real currency (XR1, 2026-10-21): parity is the basket with rent held to a third,... | 2 |
| [ExpectationsCheck.java](ExpectationsCheck.md) | 633 | 23 | Proves the anchor (Expectations, 0.7.42): credibility won on target and lost to a miss nobody leans against, expected inflation and its floor, the ... | 0 |
| [FB13Check.java](FB13Check.md) | 600 | 13 | FB13's three texts, each asked of the model that says it: the island's words (AL1-W), the Government screen's coupons abroad (CD9-G) and the build ... | 0 |
| [FarmlandReserveCheck.java](FarmlandReserveCheck.md) | 419 | 17 | The farmland reserve, the model (RG1, 2026-11-25; Jerus, 2026-11-24: "Policy, that also lets farms crops as well be cheaper"): the fields' zone at ... | 0 |
| [FieldOperatorsCheck.java](FieldOperatorsCheck.md) | 488 | 22 | Driverless field work (R6d, FE8: Deere's goal of a fully autonomous corn and soybean season by 2030, projected 2033, window 2030-2036): the autonom... | 0 |
| [FinancesPanelCheck.java](FinancesPanelCheck.md) | 1,791 | 70 | Finances holds in the panel and on the wide sheet: every page opens in both and fits, every figure at a page's head is the model's and the row's it... | 0 |
| [FirstGoalCheck.java](FirstGoalCheck.md) | 257 | 12 | The city's first goal held to what it promises (FG1, Jerus 2026-12-11: "next to pass: <real city region> at N people", one step up the Rankings at ... | 0 |
| [FirstHourCheck.java](FirstHourCheck.md) | 3,041 | 109 | TOUR1's harness: the first hour's pages in the real window on scratch cities - the founding screen's quick start, the founding's second step (the s... | 0 |
| [FitoutCheck.java](FitoutCheck.md) | 919 | 37 | A new building's equipment is chosen and priced at its order, kept on its site, saved, and delivered at its finish (R1e): Fitout, BuildingsStacks' ... | 2 |
| [FittingCheck.java](FittingCheck.md) | 1,468 | 44 | Fitting the equipment (R1b): the 1900 forms at rest between the presses, a Game's forms cleared when it founds or loads another city, the city foun... | 28 |
| [FleetOrderSweepCheck.java](FleetOrderSweepCheck.md) | 894 | 40 | Whole-order card versus completed mixed fleet, through the labour market and employer wage books. | 2 |
| [FloatLinkCheck.java](FloatLinkCheck.md) | 2,092 | 71 | The floating-rate note and the inflation-linked bond (CD5, spec-city-debt.md sections 2.4, 2.5, 5.3 and 5.4; D25): a floater pays the month's polic... | 5 |
| [FoodIndustryCheck.java](FoodIndustryCheck.md) | 67 | 2 | The mills counted in the heads their retirement measure serves (RT2). | 0 |
| [FoodProcessingCheck.java](FoodProcessingCheck.md) | 641 | 7 | The third of the shelf that arrives already made. | 0 |
| [ForeignCheck.java](ForeignCheck.md) | 2,206 | 18 | The balance of payments, and whether the boundary it is drawn on is honest. | 8 |
| [ForeignChoiceCheck.java](ForeignChoiceCheck.md) | 1,819 | 60 | The choices that use the foreign crews (FC2b): a payer - a business by its own sum, the city from its card - hands its share of one site's remainin... | 0 |
| [ForeignCrewsCheck.java](ForeignCrewsCheck.md) | 1,080 | 33 | The foreign crews always on offer (FC2): the threshold past which the city's orders go abroad, read at the exchange rate the city's money stands at... | 1 |
| [ForeignDebtCheck.java](ForeignDebtCheck.md) | 1,101 | 15 | Borrowing in somebody else's money. | 3 |
| [ForestryCheck.java](ForestryCheck.md) | 712 | 21 | Forestry, checked (0.7.138, batch I9; docs/studies/spec-materials.md 2.1, 2.3, 2.4, 2.11, 4 and 5's I9 row; the study's - materials-chains-research... | 4 |
| [FormatsCheck.java](FormatsCheck.md) | 395 | 14 | Proves the shared readable percentage rule (SX1) and the one way a figure of money is written (UX8), without the toolkit. | 0 |
| [Forms1900Check.java](Forms1900Check.md) | 1,063 | 41 | The farm's horses, the factory's steam, road freight's horse and wagon and the homes' lamp oil and coal, as forms a share of a sector or of the hom... | 14 |
| [FoundingSchoolsCheck.java](FoundingSchoolsCheck.md) | 437 | 27 | The founding schools (EDU2, 2026-11-30): a founded city holds school places at every level its year had, and a few of a research faculty. | 1 |
| [FoundingYardCheck.java](FoundingYardCheck.md) | 635 | 27 | The founding yard (PT1-M4, 2026-10-12): the works department's free 400 points a month are retired and every city founds with one Builders' Yard st... | 0 |
| [FrameCheck.java](FrameCheck.md) | 1,130 | 25 | The frame holds: the city's map is the window's ground, a rail button lays its page over it, and the path line, Esc, the number keys and the zoom d... | 1 |
| [FreightViewCheck.java](FreightViewCheck.md) | 816 | 28 | FreightView, the model behind the Freight screens, held to the study's board 2 (docs/studies/spec-freight-and-infrastructure.md 6): the city's frei... | 0 |
| [FundCheck.java](FundCheck.md) | 3,059 | 63 | Proves the city's fund, the bank's rescue for its shares, the preferred a standing bank asks for, and the Insane founding (0.7.14). | 1 |
| [FundLedgerCheck.java](FundLedgerCheck.md) | 1,304 | 31 | Proves the city's fund's cost basis (FundLedger, 0.7.39): average cost, what sales, maturities, write-downs and a rescue realize, income apart, thr... | 2 |
| [FundingPageCheck.java](FundingPageCheck.md) | 1,218 | 87 | The two funding pages are wired to the model behind them: Build's page and the land office's, in the game's own window (ui/BuildScreen, ui/LandScre... | 1 |
| [GapFundingCheck.java](GapFundingCheck.md) | 432 | 20 | The model behind the page a short order opens (GapFunding): how the gap past the cash is paid, and for how long. | 3 |
| [GapOrderCheck.java](GapOrderCheck.md) | 414 | 14 | A planner orders to the gap, not one building a month (OG1, 2026-11-22). | 0 |
| [GatewayCheck.java](GatewayCheck.md) | 1,948 | 74 | A city's gateway is the way the world is. | 5 |
| [GdpCheck.java](GdpCheck.md) | 1,297 | 12 | Verifies the national accounts: the identity, growth rates, and the government's books - and, since 0.7.58, that every good a sector holds is stock... | 0 |
| [GdpOverYearCheck.java](GdpOverYearCheck.md) | 615 | 31 | Verifies that the model reads a city's GDP over twelve months, in today's money, and not one month times twelve (GDV2). | 0 |
| [GlobeCheck.java](GlobeCheck.md) | 3,499 | 110 | The Earth's map as a globe, its model half (0.7.132, batch E8; docs/studies/spec-globe.md 3 and 4's E8 row): EarthProj's orthographic projection, G... | 1 |
| [GoldMiningCheck.java](GoldMiningCheck.md) | 303 | 13 | Gold Mining from geological fields through the mill to exports and the mint. | 2 |
| [GoldPriceCheck.java](GoldPriceCheck.md) | 491 | 23 | Gold's price a month (batch GD1; spec-gold-money 4.1): GoldPrice's statutes, its table, its refusal of a table that is not whole, and the rule afte... | 0 |
| [GoldStandardCheck.java](GoldStandardCheck.md) | 1,451 | 42 | The gold standard (batch GD3; spec-gold-money 4.3): the D$ on Gold, a mint price that keeps its value when it is entered, the rate held inside the ... | 3 |
| [GovernmentPlayerCheck.java](GovernmentPlayerCheck.md) | 354 | 18 | The test player's annual wealth policy: both directions, boundaries, caps, the first eligible January and the actual skip/reload path. | 0 |
| [GovernmentViewCheck.java](GovernmentViewCheck.md) | 503 | 13 | The government's wealth bands and advice, measured without moving its books (GV1). | 0 |
| [GridCheck.java](GridCheck.md) | 621 | 22 | The block grid (0.7.65, batch M1): the city's owned ground as a quadtree, every plot's owner exact against a raster, and its offers six a side - ap... | 1 |
| [GroceryCheck.java](GroceryCheck.md) | 492 | 10 | Groceries at a price, the shelf cleared stickily, and food assistance (0.7.43): the households' demand curve, the clearing price, who is handed the... | 1 |
| [GroundInputCheck.java](GroundInputCheck.md) | 371 | 17 | A works the ground limits buys the inputs of what its ground gives it, not of its plant (NG1). | 1 |
| [GroundSkipCheck.java](GroundSkipCheck.md) | 352 | 13 | The test player's ground across its long skips (LP-G1): a growing town whose ground holds the look's BuildAdvice.HORIZON months but not the skip af... | 0 |
| [HaulageCheck.java](HaulageCheck.md) | 1,867 | 49 | Freight's trucks, held to FR2's brief: the city leg of every bulk tonne is billed once, by Haulage, at a quote the trucks' own books set, and the v... | 9 |
| [HealthCheck.java](HealthCheck.md) | 2,251 | 14 | Sickness: what it moves, and - much more importantly - what it does not. | 0 |
| [HeldQuotesCheck.java](HeldQuotesCheck.md) | 1,009 | 30 | The quotes one reading of the advice holds are the bare ones, to the bit, and are let go at its end (AP10, 2026-12-01; docs/queue/AP10-notes.md). | 2 |
| [HistoricalLicenceCheck.java](HistoricalLicenceCheck.md) | 873 | 28 | R2d's independent discoveries meet R2c's captured patent service. | 14 |
| [HistoricalRecipeCheck.java](HistoricalRecipeCheck.md) | 989 | 36 | Each sourced 1900 undo runs before its entry, knowledge alone does not fit equipment, independent pieces compose, and the default city stays modern. | 17 |
| [HistoryCheck.java](HistoryCheck.md) | 1,654 | 41 | Verifies the graph history: recording, alignment, and the round trip. | 0 |
| [HoldersCheck.java](HoldersCheck.md) | 3,176 | 70 | Proves who holds the city's own paper (0.7.1): that the households buy it at the settle, are paid on it, sell it back, and are paid when it is boug... | 3 |
| [HomeMarketCheck.java](HomeMarketCheck.md) | 8,285 | 260 | Owning a home: the underwriting of a household mortgage, and the sharing of a market's homes among the households that can afford more than one (HO1). | 6 |
| [HomePowerCheck.java](HomePowerCheck.md) | 1,615 | 46 | The homes pay for their power (PW8, 2026-12-08): HomePower measures the kW the homes the households live in draw, cell by cell; the month's end str... | 0 |
| [HomeRailCheck.java](HomeRailCheck.md) | 971 | 30 | The railway's carriage of the city's own bulk, and the port yard, held to FR6's brief: a bulk tonne bought at home rides a siding at the city leg's... | 2 |
| [HomeRowsCheck.java](HomeRowsCheck.md) | 1,011 | 45 | A lot's sale takes its rows whole, oldest first (WRS1, HomeMarket.sellLot()): the rows of one seller kind and class at one ask are sold in the orde... | 0 |
| [HouseholdCheck.java](HouseholdCheck.md) | 2,210 | 22 | Verifies the residents' books and the demolition log. | 0 |
| [HouseholdFlowCheck.java](HouseholdFlowCheck.md) | 939 | 25 | Money follows people: the households' balance carries each month's own flows - the retiring, the ageing on, the dead and the leavers - with the sto... | 4 |
| [HouseholdMemoryCheck.java](HouseholdMemoryCheck.md) | 518 | 13 | The households remember: the builder keeps what still fits. | 5 |
| [HouseholdStageCheck.java](HouseholdStageCheck.md) | 564 | 11 | The two adult stages: the young, 18-34, and the established, 35-69, each with a pyramid compartment, households and books of its own (HS2). | 0 |
| [HousingCheck.java](HousingCheck.md) | 1,353 | 16 | Audits the three subsystems that describe the same housing, every month, and makes them agree. | 0 |
| [HousingChoiceCheck.java](HousingChoiceCheck.md) | 847 | 39 | Caused cardinality, budget, preference, incumbent and fair-tie findings for typed housing. | 0 |
| [HousingDoorCheck.java](HousingDoorCheck.md) | 624 | 12 | The landlords' order at the lender's door (HN1, 2026-11-18): a played city's households held from the homes that fit them while the plan passed tho... | 0 |
| [HousingInventoryCheck.java](HousingInventoryCheck.md) | 288 | 11 | Aggregate housing inventory, caused through recipes, construction and transfers. | 0 |
| [HousingMarketCheck.java](HousingMarketCheck.md) | 2,196 | 72 | Integrated quotes, funded sites, rental receipts, budgets and reload evidence. | 0 |
| [HousingViewCheck.java](HousingViewCheck.md) | 1,539 | 54 | The Real Estate page's homes as figures and as a picture (REU1): HousingView's every figure against the getter it reads, and HousingPicture's boxes... | 0 |
| [HungerCheck.java](HungerCheck.md) | 759 | 34 | A town with no shop goes hungry, the screens say so, and the price index does not wait for the shop (HG1). | 2 |
| [HydroCheck.java](HydroCheck.md) | 628 | 17 | The Hydro Station and the river it needs (HY1, 2026-10-26; docs/queue/HY1-notes.md): the physics of a drop against its own constants, the sites on ... | 1 |
| [HydrogenSteelCheck.java](HydrogenSteelCheck.md) | 524 | 22 | The Hydrogen Steel Works, checked (R6b, FE4: hydrogen-reduced iron, Boden, Sweden, projected June 2028): the near-future row that makes steel from ... | 1 |
| [InboxCheck.java](InboxCheck.md) | 747 | 14 | Verifies the inbox: raising, refreshing, resolving, culling and the round trip. | 1 |
| [IndustryRingCheck.java](IndustryRingCheck.md) | 284 | 10 | Verifies the playtest's ring watch, the law by which LongPlaytest flags "industry stands in a ring beyond the homes" (layoutRingFlags, layoutRingBe... | 0 |
| [IndustryViewCheck.java](IndustryViewCheck.md) | 1,252 | 35 | The materials pictograms' model, checked (0.7.141, batch I11; docs/studies/spec-materials.md 2.13, 4's IndustryViewCheck line and 5's I11 row): Ind... | 2 |
| [InfrastructureCheck.java](InfrastructureCheck.md) | 1,184 | 8 | The road network, from the curve up to a city that actually jams. | 0 |
| [InterestAbroadCheck.java](InterestAbroadCheck.md) | 1,232 | 41 | The central banks of the eight moneys the vault holds and the price of money the city reads (batch XR4, interest abroad; spec-exchange-rates 3.8, J... | 3 |
| [InterventionCheck.java](InterventionCheck.md) | 607 | 15 | Proves a purchase or sale of dollars moves the D$ a BOUNDED amount (XI1, 2026-11-06): linear up to INTERVENTION_LINEAR of a year's GDP, exactly as ... | 0 |
| [InvestCheck.java](InvestCheck.md) | 2,879 | 34 | Verifies the private investment engine: forecasting, the demand tests, and the brake. | 4 |
| [IslandLinkCheck.java](IslandLinkCheck.md) | 815 | 26 | The island link checked (AL1, 2026-11-09; docs/queue/AL1.md): the rule that says what the city should order to link an island it owns ground on, th... | 0 |
| [IslandNetCheck.java](IslandNetCheck.md) | 834 | 32 | A highway net never stops while the city has ground, and a net is laid on every piece of ground the water parts (CL5). | 3 |
| [IslandRailCheck.java](IslandRailCheck.md) | 1,042 | 48 | The railway has a piece of its own on each piece of the city's ground the water parts, its track dealt by built weight and its yards on the islands... | 1 |
| [IssueCapCheck.java](IssueCapCheck.md) | 956 | 32 | One issue of the city's paper takes at most a quarter of the households' savings past their cushion (ASH4-A; Jerus, 2026-11-29, "Yes cap for now"; ... | 0 |
| [JunctionCheck.java](JunctionCheck.md) | 2,549 | 98 | Proves that the junctions and interchanges of spec-freight 4.6 are drawn by rule from what crosses what, not as buildings (0.8.1, batch FR0; D19). | 5 |
| [KeptCheck.java](KeptCheck.md) | 15,500 | 422 | The People page kept between redraws (study UP4, docs/studies/spec-screens-in-place.md): each month's redraw run over last month's nodes ends exact... | 14 |
| [KeptSizesCheck.java](KeptSizesCheck.md) | 122 | 7 | A kept node's sizes are its draw's (KMW1): a node a kept draw hands to other code than set its min, preferred or max size, wide or high, comes out ... | 0 |
| [KeptTextCheck.java](KeptTextCheck.md) | 127 | 8 | A kept label emptied after it had words, and a kept Text laid out after a label of its words, are what a node built new is (KLB1): the two states o... | 0 |
| [KeptTimingCheck.java](KeptTimingCheck.md) | 740 | 21 | What the kept pages cost: KeptCheck's timed sections, each kept month on a page against the same month built new, within its budget through Timing. | 0 |
| [KnownRedsCheck.java](KnownRedsCheck.md) | 447 | 15 | The harness for AllChecks' known reds, time limit and resource admission. | 0 |
| [LabourCheck.java](LabourCheck.md) | 2,573 | 31 | Verifies the labour market: who can hold a job, and what it costs. | 5 |
| [LandCheck.java](LandCheck.md) | 4,917 | 76 | Verifies the land ledger: what the city owns, what it can allocate, what it charges, and that the three numbers never drift apart. | 11 |
| [LandClassCheck.java](LandClassCheck.md) | 1,348 | 51 | A price for each class of ground, checked (ET3, slice A; docs/studies/spec-earth2-terrain.md 5.1 and 5.2): the going price stays the price of flat ... | 4 |
| [LandNationsCheck.java](LandNationsCheck.md) | 1,909 | 68 | Land bought from the nation it lies in, checked (WN5; docs/studies/spec-nations.md 6.2-6.4, D21, D22): the land table, each nation's land factor an... | 1 |
| [LandlordPortCheck.java](LandlordPortCheck.md) | 827 | 33 | The landlord port, held to FR3's brief (docs/queue/FR3.md): the city builds and keeps the sea terminals and Freight's Ports division works them. | 1 |
| [LandmassCheck.java](LandmassCheck.md) | 4,160 | 125 | The city's ground counted by landmass, and the island rule, checked (ET5; the ET5 design): a landmass is read from the Earth's data at every plot, ... | 10 |
| [LargeExposureCheck.java](LargeExposureCheck.md) | 751 | 25 | The bank's large-exposure limit (LE1): its borrowers, its connected groups and the gate before every door. | 0 |
| [LaunchNoteCheck.java](LaunchNoteCheck.md) | 655 | 28 | LN1's harness: the launch note and Send feedback, in the real window on scratch cities, with the site faked by a loopback server. | 0 |
| [LicenceFeesCheck.java](LicenceFeesCheck.md) | 550 | 15 | Licence fees leave a running firm's money and enter this month's current account. | 4 |
| [LongPlaytest.java](LongPlaytest.md) | 11,927 | 287 | A city played for 2,400 months at the gate and 4,000 once a night on main (tools/nightly.sh), the way a person plays. | 120 |
| [LuxuryRetailCheck.java](LuxuryRetailCheck.md) | 323 | 11 | What a luxury shop's post sells: its payroll over its margin at BEA's mark (LX1, 2026-11-17). | 0 |
| [MainLineCheck.java](MainLineCheck.md) | 2,203 | 75 | The main line is the railway's run from its gateway to the freight station, the yard nearest the gate arm's end, and it is drawn double where the c... | 2 |
| [ManufacturingCheck.java](ManufacturingCheck.md) | 903 | 13 | The ninth sector: what the city makes out of its own steel, and ships. | 1 |
| [MapCheck.java](MapCheck.md) | 17,341 | 477 | The city map's data and painter: the districts add up to the model's counts every month and nothing placed moves, the painter draws each district's... | 15 |
| [MapHooksCheck.java](MapHooksCheck.md) | 2,573 | 61 | The map's hooks hold: a click on a building opens its card with its owner told right and the model's own figures, and a page that lights its buildi... | 1 |
| [MapWaitCheck.java](MapWaitCheck.md) | 2,479 | 82 | Proves that the map and pointer never wait for the Earth's file (MWT1, MWT2): a tile of the Earth's data in memory is handed over, and another is r... | 0 |
| [MarketCheck.java](MarketCheck.md) | 684 | 22 | Verifies the efficient market (EM1, 2026-10-29): one value for a share, every holder reading it, and a price that follows it - each claim on a fixt... | 1 |
| [MarketClearCheck.java](MarketClearCheck.md) | 880 | 56 | A market that has offers enough gives every buyer its whole bid, and the buyer imports nothing (MKR1); a draw hands over what it says it took (MKR2). | 0 |
| [MaterialsCheck.java](MaterialsCheck.md) | 2,411 | 49 | The materials chains, checked: the shared machinery every chain stands on (0.7.112, batch I2; docs/studies/spec-materials.md 2.1, 2.5-2.8 and 4), a... | 39 |
| [MedicineCheck.java](MedicineCheck.md) | 866 | 41 | Proves the research catalogue's medical rows (R2f) move the constants they map to: a medical row a 1900 city finds ahead of the world brings its st... | 2 |
| [MiningCheck.java](MiningCheck.md) | 600 | 10 | Ore and scrap, from the bands they clear in to what an arc furnace makes of scrap and a mine of ore. | 13 |
| [ModernEngineeringCheck.java](ModernEngineeringCheck.md) | 594 | 28 | E21's crop-only historical undo, its actual farm production and patent bill, and the saved physical state on either side of the discovery. | 2 |
| [ModernRowsCheck.java](ModernRowsCheck.md) | 873 | 24 | R6f's three research rows and R6e-rest's one, each undone in a city founded the 1900 way until it is known: robot-assisted surgery's share of gener... | 0 |
| [MonetaryCheck.java](MonetaryCheck.md) | 2,011 | 51 | Money: what a basket costs, what the world charges, and what the rate does. | 3 |
| [MoneyDatesCheck.java](MoneyDatesCheck.md) | 268 | 10 | Proves Canada's dated gold in a city founded the 1900 way: both episodes, Money the player's from the first month, and a reserve exhaustion that su... | 2 |
| [MoneyPagesCheck.java](MoneyPagesCheck.md) | 3,447 | 126 | The Bank, the central bank and Trade hold in the panel: every page fits, every dial says the value the model holds and no other, and what is in dan... | 9 |
| [MoneyReformCheck.java](MoneyReformCheck.md) | 2,803 | 89 | The moneys reforming themselves (CUR1, MoneyReform): the rule, the units and how often it fires on the real world, without a city. | 1 |
| [MoneySignCheck.java](MoneySignCheck.md) | 410 | 10 | The money's sign is the city's to choose and place (FM1). | 0 |
| [MoneyWordsCheck.java](MoneyWordsCheck.md) | 1,226 | 38 | The words of every page, read off the nodes, in a city whose money is written after the figure (FM1). | 1 |
| [MonthPostsCheck.java](MonthPostsCheck.md) | 23 | 2 | Proves the labour figures held for a pass and across a month survive every writer, with the original walks compared as raw bits (AP5/AP6). | 0 |
| [MortgageCheck.java](MortgageCheck.md) | 1,358 | 30 | The landlords' insured mortgages (0.7.11): the instrument, the lender's tests, the city's insurance and the bank's book. | 1 |
| [NationsCheck.java](NationsCheck.md) | 680 | 23 | The nations beyond the city and the path they are on (batch WN1; the project's spec-nations.md 7): Nations' year - output, people, prices and the r... | 0 |
| [NeedsBarCheck.java](NeedsBarCheck.md) | 933 | 37 | The needs sidebar says what the city's needs are: every need's ring, colour, word and figure agree with how much of it is met, and the sidebar, Bui... | 0 |
| [NewGameCheck.java](NewGameCheck.md) | 2,140 | 43 | Does "Start New Game" actually start a new game? | 8 |
| [NewUnitCheck.java](NewUnitCheck.md) | 2,386 | 60 | A new building is read as it would run, not as the fleet standing runs: NewUnit beside the template, read by every future-building figure. | 0 |
| [ObservationCheck.java](ObservationCheck.md) | 126 | 4 | Holds the path-observation contract with a premise deliberately held off. | 0 |
| [OilCheck.java](OilCheck.md) | 2,471 | 48 | Fuel, from the oil in the ground to the drivers' tanks (0.7.62, batch K; the project's spec-land.md 2.7 and section 3's K entry). | 3 |
| [OilViewCheck.java](OilViewCheck.md) | 706 | 20 | The oil industry screen (0.7.96, batch O12; docs/studies/spec-oil.md 2.13): OilView's figures, words, chart and levers, held to the model's own rea... | 1 |
| [OpeningOrderCheck.java](OpeningOrderCheck.md) | 1,056 | 50 | R7. | 0 |
| [OpeningPoliciesCheck.java](OpeningPoliciesCheck.md) | 1,475 | 55 | The founding page's second step, "Starting policies": three questions - pensions, EI, food assistance, each None, Lean or Generous - a figure for w... | 0 |
| [OrderBookCheck.java](OrderBookCheck.md) | 639 | 33 | The limit-order book (0.7.12), on its own: the rules any instrument trades by, proved on a book that knows nothing about what it trades. | 1 |
| [OrderDoorCheck.java](OrderDoorCheck.md) | 709 | 25 | An order at the door (FB15, 2026-11-20): a landlord's order sized, and its owners asked, at the price buildFor() charges; a project's order the len... | 6 |
| [OrderSearchCheck.java](OrderSearchCheck.md) | 1,139 | 34 | The order searches against the countdowns they replaced (0.7.54; the order's size is a formula since BA1). | 5 |
| [OutsideCheck.java](OutsideCheck.md) | 1,003 | 6 | The people outside the families: the out of work, the students, the unhoused and the orphans (2026-09-11). | 0 |
| [OwnerCheck.java](OwnerCheck.md) | 1,004 | 28 | The owner families (BO1): one two-adult household per company that has listed and not gone broke, holding the company's founding stake alone. | 1 |
| [PackageCheck.java](PackageCheck.md) | 2,394 | 90 | Banks selling loans: a package's price, its buyers' appetite and the money it moves (LP1). | 0 |
| [PackagingCheck.java](PackagingCheck.md) | 703 | 19 | The built image carries Temurin's runtime with its notices, Microsoft's terms for the C runtime files, the libraries' texts and the complete corres... | 0 |
| [PanelPagesCheck.java](PanelPagesCheck.md) | 4,687 | 123 | People, Services, Infrastructure and the Land office hold in the panel: every page of the four opens beside the map at the panel's width, keeps eve... | 1 |
| [ParkingCheck.java](ParkingCheck.md) | 2,128 | 83 | The aggregate parking model: pools, rights, leases and their bills (RES4, slice 1: the model's own sections, each on a synthetic fixture built from... | 5 |
| [PartnerCallsCheck.java](PartnerCallsCheck.md) | 1,322 | 40 | The ships and trains that go to their partners, as a model (batch WN7, 2026-11-01; docs/studies/spec-nations.md 9): PartnerTrade's month tonnes by ... | 0 |
| [PartnersCheck.java](PartnersCheck.md) | 1,057 | 26 | The model the Trade screen's Partners board, a nation's page and The reserves read (batch WN6, "Nations: the screens"; docs/studies/spec-nations.md... | 2 |
| [PassThroughCheck.java](PassThroughCheck.md) | 940 | 23 | Proves the city's goods are struck at a D$ that follows the D$ slowly (AN1, 2026-10-22): each month the goods' D$ closes EconomyManager.PASS_THROUG... | 0 |
| [PegAnchorCheck.java](PegAnchorCheck.md) | 686 | 22 | The peg's anchor (batch WN4b; ForeignAccounts, THE REGIMES, THE PEG'S ANCHOR): the D$ can be pegged to any of the eight moneys, not only the US$. | 2 |
| [PlanCheck.java](PlanCheck.md) | 5,869 | 194 | The district plan: one street network, + junctions no nearer than eight plots, every building within reach and none on a street or beside a highway... | 5 |
| [PlantFreightCheck.java](PlantFreightCheck.md) | 608 | 24 | The power plants' fuel pays its freight, through the game's own month (PFR1, 2026-12-02): the coal and oil the utility burns were drawn from the ma... | 0 |
| [PlaytestFixCheck.java](PlaytestFixCheck.md) | 233 | 9 | Verifies the small fixes of a played city (PT1): words and the log, nothing the month does. | 0 |
| [PolicyCheck.java](PolicyCheck.md) | 479 | 5 | The Policy tab: banded wage tax, per-sector offsets, the VAT, and subsidies. | 0 |
| [PolicyOpenCheck.java](PolicyOpenCheck.md) | 437 | 15 | Every Policy lever is open from the city's first month, in every city, and nothing opens one later (OP1, 2026-11-19). | 1 |
| [PolicyPagesCheck.java](PolicyPagesCheck.md) | 3,326 | 114 | The Policy tab holds in the window: every door lands where the thing is, every page fits, and the hub says what the model holds and no other (ui/Po... | 0 |
| [PolicyPreviewCheck.java](PolicyPreviewCheck.md) | 2,146 | 43 | The Policy tab's previews (0.7.36): PolicyPreview and the reads it is made of, held to the month's own books in a played city. | 2 |
| [PopulationCheck.java](PopulationCheck.md) | 1,746 | 14 | The demographics: do they hold together, and do they move the city the way they were told to? | 0 |
| [PortCheck.java](PortCheck.md) | 2,472 | 75 | The city's ports and their boats (0.7.86, batch O9; docs/studies/spec-oil.md 2.9, 2.10 and 4's PortCheck; runs/research-freight.md 5). | 6 |
| [PostwarRecipeCheck.java](PostwarRecipeCheck.md) | 1,024 | 25 | The postwar engineering and business discoveries run their sourced earlier figures, compose in either order, retain saved decisions and leave defau... | 1 |
| [PowerDispatchCheck.java](PowerDispatchCheck.md) | 413 | 24 | The month's merit order (PW1, 2026-11-11; PowerDispatch, UtilitiesHandler's struck book): the load cut in six half-blocks, the works first, the win... | 0 |
| [PowerDrawCheck.java](PowerDrawCheck.md) | 1,372 | 51 | A building's power draw follows what it does: an idle works draws its standing share (PL1; PowerDraw, Sector.settleActivity()). | 1 |
| [PowerFloorCheck.java](PowerFloorCheck.md) | 260 | 16 | The order floors count the power a run saves (PWF1, 2026-12-02). | 0 |
| [PowerPlanCheck.java](PowerPlanCheck.md) | 1,849 | 56 | The power planner (PW3): wind and solar by place and season, the reserve test and the spread, checked on caused cities. | 2 |
| [PowerPlantsCheck.java](PowerPlantsCheck.md) | 674 | 23 | The power plants and their fuels (PW2, 2026-11-23; spec-electricity 2.3 and 2.5): the Oil-Fired Plant, the Diesel Station, the Oil-Fired Turbine, t... | 0 |
| [PowerPriceCheck.java](PowerPriceCheck.md) | 792 | 32 | The month's power at the market's price, through the game's own month (PW1, 2026-11-11; Jerus's Q1: "Market price"): the struck book's prices, what... | 8 |
| [PowerViewCheck.java](PowerViewCheck.md) | 385 | 15 | Power observations against native dispatch, including shortage, curtailment, fuel order, phase timing and saves. | 1 |
| [PowerWiresCheck.java](PowerWiresCheck.md) | 2,403 | 112 | The wires are ordered with the power, and the grid is planned at its date and latitude (batch PW9-G). | 2 |
| [PriceLevelCheck.java](PriceLevelCheck.md) | 1,754 | 66 | A city founded at 1900's prices is today's real economy with every dollar multiplied by one factor, and this is how we know (EP1, Jerus 2026-10-30:... | 14 |
| [PrizeCheck.java](PrizeCheck.md) | 2,366 | 89 | A prize pays only for a result, a Research Lab goes for the cheapest problem the purse pays for, and the schools' share of a purse buys posts (R4, ... | 1 |
| [PromisesFlowCheck.java](PromisesFlowCheck.md) | 520 | 19 | The six promises' money as a flow (UX23, docs/queue/UX23.md 5, 15 and The guard): PromisesFlow's bands held to the getters the Promises pages print... | 0 |
| [PublicLicenceCheck.java](PublicLicenceCheck.md) | 794 | 34 | The city's own patented works pay R2c's patent rent too: a utility whose upgrade came from abroad is billed the patent share of the service it deli... | 4 |
| [QuarryingCheck.java](QuarryingCheck.md) | 639 | 13 | Quarrying, checked (0.7.131, batch I7; docs/studies/spec-materials.md 2.1, 2.3, 2.4, 2.10, 4 and 5's I7 row; the study's - materials-chains-researc... | 2 |
| [QuayCraneCheck.java](QuayCraneCheck.md) | 409 | 17 | The quay crane (HB2, 2026-11-09; QuayCrane, BoatSchedule.atQuay()): a boat at its terminal's quay is worked by a light line from over the ship to t... | 0 |
| [QuayRailCheck.java](QuayRailCheck.md) | 657 | 39 | The quay lines of the harbour, the spur the railway lays to each, and the railed terminals QuayRail reads from them (batch HB2, Jerus 2026-11-09: "... | 0 |
| [RES5Check.java](RES5Check.md) | 1,700 | 64 | Standing-home disposal and declining unsold asks (RES5): a landlord's ordinary or distressed exit lists its homes standing, and an unsold row's ask... | 1 |
| [RailCheck.java](RailCheck.md) | 822 | 9 | The railway: what it charges, who pays it, and what it does to the band. | 2 |
| [RailDepotCheck.java](RailDepotCheck.md) | 734 | 16 | The railway's stations: the Rail Depot, and the rules that put a station first and track only where it is needed (FR7, 2026-10-18; docs/queue/FR7.m... | 2 |
| [RailDrawCheck.java](RailDrawCheck.md) | 1,998 | 82 | Proves that the railway is drawn as rail, not as a cased road band (0.8.1, batch FR0; docs/studies/spec-freight-and-infrastructure.md 4.3, D15, D18). | 0 |
| [RankingsCheck.java](RankingsCheck.md) | 2,124 | 61 | The Rankings board held to what it promises (batch LB2; the project's spec-leaderboards.md 3, 4, 6 and 9): Rankings' pivot and display, its two boa... | 0 |
| [RateRuleCheck.java](RateRuleCheck.md) | 1,375 | 53 | The rate rule smooths through the world's shadow and steps, and reads the core: less food, energy and the city's own fees (ASH2). | 0 |
| [ReadPathCheck.java](ReadPathCheck.md) | 2,610 | 19 | Reading the city must not change the city. | 4 |
| [RealDollarCheck.java](RealDollarCheck.md) | 707 | 25 | The two US dollars (batch WN4, D29; spec-nations 10 item 29, spec-exchange-rates 3.9): the in-game US$ inflating on the US's path, and the real US$... | 1 |
| [RecipeCheck.java](RecipeCheck.md) | 1,361 | 48 | Recipes (R1c): the ways a building runs, as data on its template, chosen at the city's prices in a city founded the 1900 way, set on the template's... | 10 |
| [RefineryCheck.java](RefineryCheck.md) | 1,551 | 36 | The refinery's units and the flow through them (0.7.80, batch O4; docs/studies/spec-oil.md 2.3, and 4's RefineryCheck), and since 0.7.82 the spread... | 2 |
| [RefineryViewCheck.java](RefineryViewCheck.md) | 632 | 23 | The refinery's pictogram (0.7.95, batch O11; docs/studies/spec-oil.md 2.12): RefineryView's figures and its picture, held to the model's own reads ... | 3 |
| [ReloadCheck.java](ReloadCheck.md) | 1,264 | 60 | Plays a city, saves it, loads the save into a second game, runs both a month and compares what each would save: a reloaded city has to play its nex... | 2 |
| [ReplayCheck.java](ReplayCheck.md) | 2,628 | 54 | Replay of a recorded city (batch TR1, 2026-10-31): the recorder, the throwaway copy, the input log, and what recording costs; and Follow (batch TR2... | 3 |
| [ResearchCheck.java](ResearchCheck.md) | 1,331 | 27 | The research catalogue is read whole from research.json, every discovery is on history's date with what it needs first, and the reader refuses what... | 15 |
| [ResearchPreviewCheck.java](ResearchPreviewCheck.md) | 944 | 41 | The preview each dial card on Policy > Research shows: what a set of dials would find here over ten years (R3b, slice A: ResearchPreview, and the w... | 1 |
| [ResearchViewCheck.java](ResearchViewCheck.md) | 2,010 | 50 | What the research screens read (R5, slice A: ResearchView, three series in HistorySave, ChartModel.flags(log, more), Recipes.chosen()). | 6 |
| [RestaurantsCheck.java](RestaurantsCheck.md) | 575 | 6 | A meal out is food, and it is the same food. | 0 |
| [RestructureCheck.java](RestructureCheck.md) | 418 | 5 | Buying the city's own debt back, at what the paper is actually worth. | 2 |
| [RoadCheck.java](RoadCheck.md) | 1,209 | 35 | The roads over their lives, and a gravel road paved (0.7.70, batch N1): BuildAdvice's A ROAD OVER ITS LIFE and ConstructionControl's F, held to the... | 1 |
| [RobustnessCheck.java](RobustnessCheck.md) | 688 | 6 | What the game does when something is already broken. | 0 |
| [RunWorksCheck.java](RunWorksCheck.md) | 1,311 | 40 | Highways and rail on the slopes (ET4, slices A and B; docs/studies/spec-earth2-terrain.md 4.3, decision D10): a highway's or a railway line's groun... | 2 |
| [SankeyCheck.java](SankeyCheck.md) | 996 | 31 | The one Sankey drawer (UX24, docs/queue/UX24.md): Sankey's arithmetic and layout, Trade's river and every sector's books' money (the Operations flo... | 1 |
| [SaveCompatibilityCheck.java](SaveCompatibilityCheck.md) | 6,770 | 216 | Native cities carried across save formats, and failures that must leave a running city alone. | 0 |
| [SaveFileCheck.java](SaveFileCheck.md) | 8,424 | 159 | Verifies where saves go and how they are written. | 24 |
| [SaveSafetyCheck.java](SaveSafetyCheck.md) | 1,625 | 71 | A save never loses a city the player had, and never tells him it kept one it did not (DS-SAVE, the save-safety study). | 1 |
| [SaveSlotCheck.java](SaveSlotCheck.md) | 2,526 | 65 | Verifies the slot system: ten saves plus an autosave, the version stamp, and the labels the menu is drawn from. | 2 |
| [ScaleCheck.java](ScaleCheck.md) | 2,668 | 77 | A city past 2^31 people (0.7.53): its counts read back whole, its posts, doors and household places add up to the last one, and a save gives them a... | 3 |
| [SchoolAttendanceCheck.java](SchoolAttendanceCheck.md) | 392 | 16 | Verifies who goes to school by year (EDU3, 2026-12-02; SchoolAttendance): a basic stage teaches the year's share of its age in a city founded the 1... | 0 |
| [SchoolingLadderCheck.java](SchoolingLadderCheck.md) | 229 | 7 | Hand-summed monthly cash ledgers for every after-cost qualification (WG3). | 2 |
| [SchoolingPageCheck.java](SchoolingPageCheck.md) | 68 | 1 | Compares After school's actual qualification steps (Services > Education, UX20; they were Policy > Wages' bars) with the pure model (WG3/WS2). | 0 |
| [SectorFlowCheck.java](SectorFlowCheck.md) | 498 | 18 | The flow (0.7.30): SectorFlow's figures - what went into each business, what its plant made of it and what held it back, and what came out - held t... | 0 |
| [SectorPictureCheck.java](SectorPictureCheck.md) | 2,185 | 65 | The picture every sector without one now gets (UX25: SectorView's figures and SectorPicture's layout of them), checked: its figures held to the mod... | 0 |
| [SectorStatementCheck.java](SectorStatementCheck.md) | 1,544 | 35 | The sector statements (0.7.74, batch S1): SectorStatements' formal statements held to the model's own figures, every sector and the bank, every mon... | 4 |
| [SectorsViewCheck.java](SectorsViewCheck.md) | 661 | 21 | The Sectors list's model, checked (UX21): SectorsView's rows are the getters' figures, its three orders are permutations in their orders, the gate ... | 1 |
| [ShortSellingCheck.java](ShortSellingCheck.md) | 1,525 | 53 | Verifies a share's price as its quote, and the short selling that brings a bubble down (EM2, 2026-10-30) - each claim on a fixture that causes it, ... | 7 |
| [SicknessCheck.java](SicknessCheck.md) | 426 | 7 | The long sick: who stays sick, and who it kills. | 0 |
| [SkipReportCheck.java](SkipReportCheck.md) | 323 | 5 | Verifies the fast-forward summary. | 0 |
| [SlopeCheck.java](SlopeCheck.md) | 990 | 34 | Buildable by slope, checked (ET2, slice D; docs/studies/spec-earth2-terrain.md 3.2, 3.4, 4.1, 4.2, 4.4): a building stands on flat and foothill gro... | 1 |
| [SoundCheck.java](SoundCheck.md) | 821 | 23 | SND1's harness: the game's first sound - the effects tools.SoundEffects makes, the list that credits them, the volumes Settings keeps, and ui.Sound... | 0 |
| [StaffingDrawCheck.java](StaffingDrawCheck.md) | 1,124 | 52 | The harness for GW1's staffing gate that counts the draw: a business orders a building only when the city could staff Sector.MIN_STAFFABLE_TO_ORDER... | 1 |
| [StaffingTieCheck.java](StaffingTieCheck.md) | 522 | 29 | The harness for TQ1's tie rule at the staffing gate: a planner whose buildings the gate refused hands WantedPosts one hold (LD1), and where two of ... | 0 |
| [StaleCheck.java](StaleCheck.md) | 331 | 6 | The prose still describes the code: the firm half of `tools.Stale`, asserted, and `tools.Names` proved on a fixture. | 0 |
| [StandingThroughputCheck.java](StandingThroughputCheck.md) | 224 | 18 | The same kiln at unchanged prices and crew-fill, with only completed physical production different. | 0 |
| [StepsCheck.java](StepsCheck.md) | 445 | 13 | Magnitude controls follow the figure and bond lots follow the month's money. | 0 |
| [SubstationCheck.java](SubstationCheck.md) | 629 | 35 | Substations at both sides of their carry, the order that keeps the peak covered, and their costs in the bills (PW5). | 19 |
| [SulphideLeachCheck.java](SulphideLeachCheck.md) | 404 | 18 | The Sulphide Leach & SX-EW Plant, checked (R6b, FE2: sulphide heap leaching, Johnson Camp, Arizona, Nov 2025): the near-future row that lets a sulp... | 1 |
| [SupplierCreditCheck.java](SupplierCreditCheck.md) | 404 | 11 | The grocers' supplier credit (0.7.44): stock bought on the suppliers' credit when the till cannot pay for it, owed for a month, repaid out of the s... | 1 |
| [TimingCheck.java](TimingCheck.md) | 787 | 35 | Checks hard and soft timing, JVM forwarding, suite coverage and paired medians. | 0 |
| [ToastCheck.java](ToastCheck.md) | 407 | 16 | A toast stays out of the page's way (TS1): while a toast shows, the page's foot takes a bottom padding as tall as the toasts, the scroll's pixel of... | 0 |
| [TownGridCheck.java](TownGridCheck.md) | 697 | 25 | Power for a small town (batch ASH1). | 0 |
| [TradeBandCheck.java](TradeBandCheck.md) | 534 | 19 | TradeBand, the model behind the Trade tab's band in legs, held to the study's last bullet of section 6 (docs/studies/spec-freight-and-infrastructur... | 0 |
| [TradeCostCheck.java](TradeCostCheck.md) | 634 | 6 | The wedge between what the world charges and what it pays, and what it is made of. | 0 |
| [TreasuryCheck.java](TreasuryCheck.md) | 1,908 | 46 | Plays a city and audits what the screens say the treasury did. | 5 |
| [TruckRouteCheck.java](TruckRouteCheck.md) | 2,002 | 65 | Proves the trucks' routes (0.8.8, batch FR5, slice B; docs/studies/spec-freight-and-infrastructure.md 4.7, D21): the ways the map lets a truck driv... | 0 |
| [UiSteadyCheck.java](UiSteadyCheck.md) | 297 | 8 | The window holds still: a redraw with nothing changed changes nothing on screen, and a month keeps the player's place. | 0 |
| [UndemandedFeedCheck.java](UndemandedFeedCheck.md) | 383 | 15 | No feed is bought for undemanded output that cannot cover it (CPB2). | 0 |
| [VanCheck.java](VanCheck.md) | 537 | 6 | The vans: what a sector needs, what it costs it, and what happens while it waits for them. | 0 |
| [VaultMoneysCheck.java](VaultMoneysCheck.md) | 1,239 | 27 | The vault in eight moneys (batch WN4, slice C; spec-nations 5.2-5.4): ForeignAccounts keeps a balance in each of the eight vault moneys, takes a do... | 0 |
| [Village1900Check.java](Village1900Check.md) | 1,081 | 31 | Why the 1900 city stalls (R1g's finding), and what R1g's two switches change: the playtest's village founded the 1900 way, played the playtest's wa... | 0 |
| [WageLadderCheck.java](WageLadderCheck.md) | 458 | 14 | The wage ladder a city is founded on (R0d): today's PayTier ladder in every city but one founded the 1900 way, which pays 1901's, the census's. | 0 |
| [WantedPostsCheck.java](WantedPostsCheck.md) | 1,057 | 31 | The posts the staffing gate refused bid their band's wage up (LD1; WantedPosts). | 1 |
| [WaterCheck.java](WaterCheck.md) | 533 | 10 | Sanity harness for water production, demand, throttling and billing - and, since 0.7.59, the fresh water limit and the desalination plant (sections... | 0 |
| [WaterFirstCheck.java](WaterFirstCheck.md) | 1,139 | 44 | The water works first while water is short (SW2, 2026-11-30): the rule that serves the city's own water works, as far as they would cover what is s... | 0 |
| [WaterPowerCheck.java](WaterPowerCheck.md) | 435 | 18 | The water priced from its cost, as PW1 prices power (PW1-W, 2026-11-23; Jerus's Q1 for power: "Market price"), with the licence's power read from t... | 0 |
| [WaterStaffCheck.java](WaterStaffCheck.md) | 565 | 29 | A town short of water is sold its works for the staff it can get, and the builder's line says why nothing more is ordered: the works on site and wh... | 2 |
| [WellCheck.java](WellCheck.md) | 1,647 | 31 | The oil wells' lives (0.7.84, batch O7; docs/studies/spec-oil.md 2.6 and 4's WellCheck, the land half) - and since 0.7.91 the sea's (batch O10; spe... | 3 |
| [WholesaleFundingCheck.java](WholesaleFundingCheck.md) | 761 | 22 | The bank's own wholesale spread, a twelve-month ladder and a market closed to an insolvent bank (BFW1), and the increment on the window's overdue p... | 0 |
| [WoodProductsCheck.java](WoodProductsCheck.md) | 653 | 16 | Wood Products, checked (0.7.140, batch I10; docs/studies/spec-materials.md 2.1, 2.2, 2.3, 2.7, 2.8, 2.12, 4 and 5's I10 row; the study's - material... | 0 |
| [WorksFinanceCheck.java](WorksFinanceCheck.md) | 1,111 | 28 | Essential funding reservations, actual parcel cash and quoted bond terms (HW1). | 5 |
| [WorldCheck.java](WorldCheck.md) | 782 | 8 | The world a city is founded on: the same seed makes the same world, and the world is the one the design describes - its sea, lakes and forest, its ... | 1 |
| [WorldDataCheck.java](WorldDataCheck.md) | 1,384 | 45 | The nations' world file's reader (batch WN0; the project's spec-nations.md 3.3): WorldData's reading of world-1.bin held to tools/world/worldread.p... | 13 |
| [WorldMarketCheck.java](WorldMarketCheck.md) | 2,086 | 61 | The world market (batch WN3; the project's spec-nations.md 4): the nations' January solve held to the equations it solves, the calibration held to ... | 0 |
| [WorldMeasuresCheck.java](WorldMeasuresCheck.md) | 663 | 25 | The Rankings' real-world file held to what it promises (batch LB1; the project's spec-leaderboards.md 6-8): WorldMeasures' reading of world-2025.js... | 1 |
| [WorldMoneysCheck.java](WorldMoneysCheck.md) | 1,282 | 49 | The world's moneys (batch WN4; spec-exchange-rates 3.7, spec-nations 5.1): WorldMoneys' monthly rate of each money to the US dollar - its parity pa... | 1 |
| [YearBookCheck.java](YearBookCheck.md) | 1,240 | 46 | Proves the year book folds each series the way that series has to be folded, and that the file says so. | 0 |
| [YoungBankCheck.java](YoungBankCheck.md) | 444 | 14 | A young town's bank against the lone plant it lends for, and the first plant that plant is weighed as: the harness of DQ1, "young towns borrow ahea... | 0 |
| [ZoningCheck.java](ZoningCheck.md) | 652 | 17 | Zoning and the forest law, the model (0.7.107, batch Z1): Zoning, and LandManager's ZONES AND THE FOREST LAW, held to the ledger, the treasury, the... | 0 |
| [ZoningViewCheck.java](ZoningViewCheck.md) | 820 | 29 | Policy › Zoning's figures (0.7.109, batch Z2): ZoningView, and the words zoning puts on the screens it does not own - NEEDS YOU's GROUND row, the b... | 0 |

## tools (22 files)

| file | lines | methods | what it is | used by |
|---|---:|---:|---|---:|
| [ChipRender.java](ChipRender.md) | 101 | 3 | Renders the island chip for review (MT1, BK1-L): the chip as it was (one line, a 3 px dark stroke) and as it is (two lines on a dark rounded plate,... | 0 |
| [CodeMap.java](CodeMap.md) | 177 | 3 | The code map: docs/map/README.md, one row per file, and docs/map/NAME.md for every file, listing its banner sections and every member with the line... | 1 |
| [Dials.java](Dials.md) | 55 | 2 | Every dial in the game on one page: docs/dials.md lists each static final constant in the tree with its value, its line, and the sentence above it. | 3 |
| [HarbourRenders.java](HarbourRenders.md) | 983 | 53 | Renders a Bergen city's harbour for review, headless: HB1's placement before and after, and three ways to draw a terminal's box under the quay wall... | 0 |
| [HarnessMap.java](HarnessMap.md) | 135 | 3 | What every harness asserts, in its own words: docs/harnesses.md. | 1 |
| [IslandRailRenders.java](IslandRailRenders.md) | 123 | 7 | Renders what RI1 did for an island the city's port links, for review: the island's own railway, a rail hub nearest the terminal with its track and ... | 0 |
| [JavaScan.java](JavaScan.md) | 666 | 39 | A structural read of one Java source file, without a compiler. | 8 |
| [LandClassRenders.java](LandClassRenders.md) | 175 | 6 | Renders what ET3 says about the classes of ground, for review: the land office's prices and offers by class and note 11 of the sector statements, i... | 0 |
| [LandTable.java](LandTable.md) | 362 | 13 | Makes src/main/resources/world/land-2024.json, the table LandFactors reads: every nation's land a hectare, in US dollars of 2024, from the publishe... | 1 |
| [ManualToMarkdown.java](ManualToMarkdown.md) | 1,522 | 82 | The published manual as two files the repository keeps: docs/manual.md, which GitHub renders when it is clicked, and docs/manual.html, the page its... | 0 |
| [Maps.java](Maps.md) | 30 | 1 | Regenerates every generated document in one go: the code map, the dials, the month order and the harness map. | 0 |
| [MonthOrder.java](MonthOrder.md) | 167 | 6 | The month as a numbered list: docs/month-order.md walks the top-level statements of the methods that make up a month, in order, each with its line ... | 1 |
| [Names.java](Names.md) | 436 | 26 | Lists the names a branch's new prose uses that the tree does not declare. | 3 |
| [Packaging.java](Packaging.md) | 717 | 34 | Build EXE.bat's source archives and its check of the built image (CR1-J): the packaging JDK checked against the pins, the complete corresponding so... | 2 |
| [ReliefRenders.java](ReliefRenders.md) | 152 | 6 | Renders the map's relief for review: six PNG files drawn by the game's own painters, headless. | 0 |
| [RunRenders.java](RunRenders.md) | 206 | 7 | Renders what ET4 slice C did to the map, for review: where a city's highways and railway run across steep ground, a viaduct, and across very steep ... | 0 |
| [SaveDump.java](SaveDump.md) | 133 | 4 | Looks inside a save without loading the game - or reading the file. | 0 |
| [SlopeRenders.java](SlopeRenders.md) | 275 | 10 | Renders what ET2 did to the map and the founding card, for review: a city played on the real Earth and drawn by the game's own painters, headless, ... | 0 |
| [SoundEffects.java](SoundEffects.md) | 184 | 15 | The game's sound effects, made in code and written as WAV files (SND1): a click, a building placed, a bond issued, a warning and a milestone, each ... | 1 |
| [SourceTree.java](SourceTree.md) | 154 | 13 | The whole source tree, scanned once, and the little that every generator shares: where the sources are, where the documents go, what area a file be... | 9 |
| [Stale.java](Stale.md) | 633 | 27 | Finds the comments and documents that have stopped being true, mechanically. | 2 |
| [Where.java](Where.md) | 71 | 1 | Finds a member by name anywhere in the tree and, if asked, prints it. | 1 |

