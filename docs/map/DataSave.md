# DataSave.java - 3,326 lines · 558 methods · 1 constants · model

`ham/citybuildersim/DataSave.java` - generated 2026-12-13 by CodeMap; line numbers are as of that run.

> (no class header - the file explains itself in its section banners)

**Uses:** [Motoring](Motoring.md) (9), [Founding](Founding.md) (7), [Bank](Bank.md) (7), [SectorBooks](SectorBooks.md) (6), [World](World.md) (5), [Nations](Nations.md) (5), [SaveCopy](SaveCopy.md) (5), [DebtManager](DebtManager.md) (5), [Rollover](Rollover.md) (5), [Notice](Notice.md) (4), [Alerts](Alerts.md) (4), [Inbox](Inbox.md) (4), [BuildLog](BuildLog.md) (4), [Currency](Currency.md) (4), [GameFiles](GameFiles.md) (4), [FoundingSchools](FoundingSchools.md) (4), [CapSetting](CapSetting.md) (4), [HousingInventory](HousingInventory.md) (3), [HousingMarket](HousingMarket.md) (3), [Parking](Parking.md) (3), [HomeMarket](HomeMarket.md) (3), [HouseholdBalance](HouseholdBalance.md) (3), [HomeContracts](HomeContracts.md) (3), [LoanPackage](LoanPackage.md) (3), [BuildingManager](BuildingManager.md) (3), [ConstructionControl](ConstructionControl.md) (3), [DecisionLog](DecisionLog.md) (3), [AutoBuilder](AutoBuilder.md) (3), [StrategicReserve](StrategicReserve.md) (3), [UtilitiesHandler](UtilitiesHandler.md) (3)... and 23 more

**Used by (26):** [CurrencyRegimeCheck](CurrencyRegimeCheck.md), [EarthTerrainCheck](EarthTerrainCheck.md), [FittingCheck](FittingCheck.md), [FuelSplit](FuelSplit.md), [Game](Game.md), [GoldMiningCheck](GoldMiningCheck.md), [HistoricalLicenceCheck](HistoricalLicenceCheck.md), [HistoricalRecipeCheck](HistoricalRecipeCheck.md), [HousingInventoryCheck](HousingInventoryCheck.md), [LandmassCheck](LandmassCheck.md), [LicenceFeesCheck](LicenceFeesCheck.md), [MapCheck](MapCheck.md), [ModernEngineeringCheck](ModernEngineeringCheck.md), [MoneyDatesCheck](MoneyDatesCheck.md), [MoneySignCheck](MoneySignCheck.md), [PolicyOpenCheck](PolicyOpenCheck.md), [PopulationCheck](PopulationCheck.md), [PostwarRecipeCheck](PostwarRecipeCheck.md), [PublicLicenceCheck](PublicLicenceCheck.md), [RateRuleCheck](RateRuleCheck.md), [Recording](Recording.md), [ReplayCheck](ReplayCheck.md), [SaveConversions](SaveConversions.md), [SaveFileCheck](SaveFileCheck.md), [SaveSlotCheck](SaveSlotCheck.md), [SaveWriter](SaveWriter.md)

## Sections

| line | section |
|---:|---|
| 390 | · land and ore |
| 499 | · the shedding warning |
| 739 | · the header |
| 1238 | · construction, by id |
| 1599 | · charged, not derived |
| 1722 | · policy |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 1053 | `DataSave.LOANS_GSON` | `new Gson()` | The one Gson the two loan lists below go through (GT1, 2026-11-02): a new Gson per fill had to build its reflective adapters for Debt and BusinessDebt again each time, about half a millisecond of the month that autosa... |

## Fields (state)

| line | field | says |
|---:|---|---|
| 27 | `private java.util.List<Notice> notices` | See setNotices: null on every save written before the inbox existed. |
| 30 | `private java.util.List<Alerts.Standing> alerts` | The alerts' standings - what the player has dismissed, the step and the month, and each figure's months - and the month they were last taken (UX3): null and 0 in a save from before the alert row, which is nothing dism... |
| 31 | `private int alertsTaken` |  |
| 34 | `private java.util.List<Inbox.AlertStory> alertStories` | The alerts' stories the inbox keeps (UX3): null in a save from before the alert row. |
| 36 | `private String slotName` |  |
| 37 | `private String gameVersion` |  |
| 38 | `private int saveFormat` |  |
| 39 | `private long savedAt` |  |
| 41 | `private String savePairToken` | The city/history write this snapshot belongs to (SAVE1); absent in legacy files. |
| 52 | `private String cityName` | THE FOUNDING RECORD (0.7.10): the city's name, its money's five names and the treasury and vault it was founded with - see Founding. |
| 53 | `private String currencyName` |  |
| 54 | `private String currencyPlural` |  |
| 55 | `private String currencyCode` |  |
| 56 | `private String currencySymbol` |  |
| 57 | `private String currencyQualified` |  |
| 59 | `private Boolean currencySignAfter` | Whether the money's sign follows the figure (FM1); a save without the key reads false, the sign before. |
| 60 | `private Double foundingCash` |  |
| 61 | `private Double foundingReserveUsd` |  |
| 70 | `private Long worldSeed` | ...AND THE WORLD IT STANDS ON (0.7.56): the seed of the city's World. |
| 83 | `private String worldKind` | ...AND WHETHER IT IS THE REAL EARTH (0.7.121, batch E4; spec-earth 6), kept together: worldKind "EARTH" on a city founded on the Earth, absent on a generated world's - every save before 0.7.121 is one; the spot, earth... |
| 84 | `private Double earthLat` |  |
| 85 | `private Double earthLon` |  |
| 86 | `private String earthData` |  |
| 95 | `private String worldPath` | ...AND THE PATH OF THE WORLD BEYOND IT (WN1; spec-nations 7.3): which path the nations take, the enum's name() ("HISTORICAL" or "RANDOM"), and the seed that draws it - not the ground's worldSeed above. |
| 96 | `private Long pathSeed` |  |
| 103 | `private Boolean foundedUnfitted` | ...AND WHETHER IT WAS FOUNDED THE 1900 WAY (R1b; Founding.isUnfitted()): written only for a city that was, so a city founded the default way writes no key and a save without one reads false (getFounding()). |
| 106 | `private double cash` | save variables |
| 107 | `private long[] buildings` |  |
| 110 | `private java.util.List<HousingInventory.Holding> housingInventory` | RES2 bounded title/occupancy/listing cohorts; physical stock stays in buildings[]. |
| 111 | `private HousingMarket.State housingMarket` |  |
| 115 | `private Parking.State parking` | RES4: the parking pools, their leases and the common accounts; a save without the key has no leases and no bills (null resets). |
| 123 | `private HomeMarket.Snapshot homeMarket` | HO1: the home market (the classes' quotes and charges, the seller cohorts, the common accounts and the month's flows) and the homes the households own, per household of each cell (HouseholdBalance.homePositionsForSave... |
| 126 | `private java.util.List<HouseholdBalance.HomeRow> homePositions` |  |
| 129 | `private java.util.List<HomeContracts.Contract> homeContracts` |  |
| 133 | `private LoanPackage.Book loanPackages` | LP1: the bank's book of sold packages, whole. |
| 136 | `private Motoring.UsedTrade usedCarTrade` |  |
| 140 | `private Motoring.NewTrade newCarTrade` |  |
| 144 | `private Motoring.PetrolPrices petrolPrices` |  |
| 149 | `private int month` |  |
| 150 | `private JsonArray debts` |  |
| 158 | `private JsonArray businessDebts` | Private-sector loans. |
| 165 | `private double[] progress` | LEGACY construction state: one entry per stack, in build order. |
| 166 | `private int[] underConstruction` |  |
| 177 | `private double[] constructionProgressById` | Construction, keyed by template id - the same key buildings[] uses. |
| 178 | `private long[] underConstructionById` |  |
| 180 | `private double[] materialsOwedById` | Material the sites still have to draw, by id. |
| 182 | `private double[] contractValueById` | The builders' contract still on each template's sites, by id. |
| 184 | `private java.util.List<BuildingManager.ContractRecord> contractRecords` | ...and who placed each part of it, with its material still to draw and the allowance priced in for it (0.7.19). |
| 189 | `private Long foundingEndowments` | How many founding endowments the city holds (FW9; BuildingManager.getFoundingEndowments()): 1 for every city a player founds, K for a harness's copy of one K times over. |
| 194 | `private String foundingSchools` | The schools and the faculty the city was founded with (EDU2; FoundingSchools), by name, written only for a city that has them. |
| 204 | `private ConstructionControl.State constructionControl` | The player's hand on the queue (0.7.22; ConstructionControl): the city's order of its own sites, the rushes and their months on overtime, the cancels waiting for the month's end, the stopped shells, the demolitions on... |
| 212 | `private java.util.List<DecisionLog.Entry> decisionLog` | What the player decided, and when (0.7.23; DecisionLog): every change of a policy and every spend at scale, a month, a kind and a line each. |
| 220 | `private AutoBuilder.State autoBuild` | Automatic building (0.7.73; AutoBuilder): the switch, the spare margin and the debt limit, its log of orders and what held it back at its last pass. |
| 230 | `private StrategicReserve.State reserve` | The city's strategic reserve (0.7.85, batch O8; StrategicReserve): the crude its tanks hold and what it cost, the release standing and the fill ordered, and the month's trades the next strike settles (runs/ spec-oil.m... |
| 237 | `private UtilitiesHandler.PowerState powerBooks` | The utility's struck book (PW1; UtilitiesHandler, THE MERIT ORDER): the prices this month's power is billed at, the ratio it served and the fuel bought at the next strike, and the month's fuel paid. |
| 248 | `private Ports.State portMonth` | The city's ports (0.7.86, batch O9; Ports): each kind of cargo's share of its tonnes at sea in force, whether it goes before the railway, the class crude goes in, the road's two shares, and the month's tonnes by kind ... |
| 259 | `private Zoning.State zoning` | The city's zones, its forest law and the forest cleared for building (0.7.107, batch Z1; Zoning, LandManager's ZONES AND THE FOREST LAW): each zone's sector, size and its kind, price share and the ground used in it; t... |
| 268 | `private Landmasses.State landmasses` | Where the city's sea terminals stand (ET5, 2026-10-25; Landmasses): per terminal template the landmass ids of its standing, on-site and stopped units, oldest first, and of the units a demolition on site is taking down. |
| 276 | `private Bridges.State bridges` | The city's long bridges (ET6, 2026-10-26; Bridges): each one built or building - its template, kind, the two landings and the landmass at each end, its length, the deepest and mean depth of the water under it, the cor... |
| 286 | `private Integer worldYear` | The world market (WN3, 2026-10-28; WorldMarket, Game's THE WORLD MARKET), when the city has one - a world file was there: the year its January last solved (worldYear), and the solved state, every modelled good's mill ... |
| 287 | `private double[] worldPrices` |  |
| 288 | `private double[] worldScales` |  |
| 289 | `private PartnerTrade.State partnerTrade` |  |
| 297 | `private double[] worldMoneys` | The world's moneys (WN4, 2026-10-30; WorldMoneys, Game's THE WORLD'S MONEYS IN THE MONTH), when the city has a world market: the month they stand in, the dollar cycle, the risk-off and each money's rate, swing, terms ... |
| 305 | `private double[] policyRates` | The eight central banks' policy rates (XR4, 2026-10-31; PolicyRates, Game's THE WORLD'S MONEYS IN THE MONTH), when the city has a world market: the month they stand in and each bank's rate, shadow, target and inflatio... |
| 326 | `private double propertyTaxCharged` | The property tax the city CHARGED this month, rather than a figure derived from its state. |
| 341 | `private double cityInterestAccrued` | Interest the city's own bonds accrued this month, not yet charged. |
| 352 | `private double cityForeignInterest` | ...AND THE MONTH'S COUPONS ABROAD (CD9, CD7-E, 2026-11-08): the foreign paper's interest, every money's, in D$, that EARNED's expenses carry beside the accrued interest (EconomyManager.getForeignInterest()). |
| 363 | `private java.util.List<SectorState> sectors` | EVERY SECTOR, WHOLE, BY NAME - and every market's price (2026-09-11, the sector template). |
| 364 | `private java.util.List<Markets.State> markets` |  |
| 377 | `private OldMetal.State oldMetal` | The city's old steel (0.7.123, batch I4; OldMetal): what it has thrown out since its Scrap Yards last bought, by seller and by source, and the yards' last month. |
| 388 | `private long workforce` | The workforce the month was worked by - see PopulationManager.restoreWorkforce(). |
| 424 | `private Double worldSeaTheta` |  |
| 425 | `private double[] worldTotals` |  |
| 426 | `private double[] landCentre` |  |
| 427 | `private double[][] landCentreRects` |  |
| 428 | `private double[][] landHoldings` |  |
| 429 | `private double[][] landPartFields` |  |
| 430 | `private double[][] landConverted` |  |
| 431 | `private double[] landLanes` |  |
| 432 | `private double[][] landPurchases` |  |
| 433 | `private double[][] landOffers` |  |
| 434 | `private double[] landCentreRelief` |  |
| 435 | `private double[][] landHoldingsRelief` |  |
| 436 | `private double[][] landOffersRelief` |  |
| 444 | `private double[][] landOffersSellers` | WN5 (2026-11-01; spec-nations 6.2-6.4): who sells each offer standing - a row for each of landOffers, in its order, of (nation, km2, US$ thousands) for each nation whose ground it holds (LandParcel.sellersRow()), an e... |
| 445 | `private double[] landBoughtKm2` |  |
| 446 | `private double[] landBoughtUsd` |  |
| 447 | `private Integer nextOfferId` |  |
| 448 | `private double[] depletion` |  |
| 456 | `private Double oilDepletionAtSea` | What the platform wells have lifted from the city's offshore pool of crude, in tonnes (0.7.93, SAVE_FORMAT 35; LandManager's THE TWO OIL POOLS): since then the depletion's oil is the ground pool's alone. |
| 466 | `private double[][] depletionByType` | What has been taken out of each typed resource by type (0.7.110, batch I1; LandManager's THE GROUND BY TYPE): a row per resource in Resource's order, its types in Resource.typesOf()'s order, null for a resource whose ... |
| 474 | `private Integer landOldWorldHoldings` | How many of the city's holdings - the centre, then its purchases in the order made - hold the old world's fields (0.7.99, SAVE_FORMAT 36; CityLand.oldWorldHoldings()): 0 for a city founded on 0.7.99. |
| 475 | `private double[] landListing` |  |
| 477 | `private double[] landMarketPrices` | The office's struck prices and the unit it lists at - see LandMarket.getPriceState(). |
| 478 | `private Integer ironDeposits` |  |
| 479 | `private Double ironReserveTonnes` |  |
| 486 | `private Double freshRights` | The city's water rights, units a month of fresh water it may treat past what its lakes and river yield (0.7.59; Game, THE FRESH WATER LIMIT AND THE COAST). |
| 491 | `private double[] waterSettled` | The city's water as its last month settled it (SW2; WaterSettled.toState()): what was short, the share served, the fresh water left, and what one more works of each kind would treat. |
| 497 | `private Long mapStamp` | The stamp of the city map's sidecar written with this save (0.7.60, batch J3; CityMap.writeSidecar()): a load reads slot-NN-map.bin only when its stamp is this one. |
| 515 | `private int constructionShedMonth` |  |
| 516 | `private double constructionShedPoints` |  |
| 523 | `private double[] nationalAccounts` | The month's GDP, and the inventory level it was measured against. |
| 534 | `private List<Double> gdpRolling` | The rolling year of GDP, exactly (0.7.81, batch N6): NationalAccounts' history, the last HISTORY_MONTHS of the month's GDP. |
| 544 | `private java.util.List<DemolitionLog.Entry> demolitions` | Two records of things that HAPPENED, rather than things the city has. |
| 551 | `private java.util.List<BuildLog.Entry> builds` | The other half of that history: what the city GAINED. |
| 552 | `private java.util.Map<String, Double> writeOffTotals` |  |
| 560 | `private java.util.Map<String, Integer> restructureCounts` | The rest of the borrower's record: how many times each sector has been written down, and how many months of borrowing ban it has left. |
| 561 | `private java.util.Map<String, Integer> blockedMonths` |  |
| 569 | `private java.util.Map<String, double[]> creditStatements` | The last quarter of month-end readings the bank rates each sector on (0.7.8, round 3: BusinessDebtManager, THE BANK READS A BORROWER FROM ITS LAST QUARTER), by sector name: {owed, owned, ...}, oldest first. |
| 581 | `private java.util.Map<String, Double> mortgageRepaid` | THE LANDLORDS' MORTGAGES (0.7.11): the principal their payments took in the month saved, by sector - a flow the Bank tab and the landlords' screen read the month after - and the city's insurance book: the premiums it ... |
| 582 | `private java.util.Map<String, Double> insuranceClaims` |  |
| 583 | `private double insurancePremiums` |  |
| 586 | `private long constructionMaterials` | The city's own yard, in units. |
| 587 | `private long population` |  |
| 598 | `private java.util.List<SectorBooks.SectorMonth> sectorBooks` | THE SECTOR STATEMENTS, this month and last. |
| 599 | `private java.util.List<SectorBooks.SectorMonth> sectorBooksBefore` |  |
| 629 | `private java.util.Map<String, double[][]> sectorDebt, sectorDebtBefore` | ...AND THE DEBT THEIR SHEETS SPLIT (FW2, 2026-10-24): R1's interest by instrument and R2's debt by kind and when it falls due, this month's and last month's, by sector (SectorBooks.Debt) - and what had moved each sect... |
| 630 | `private java.util.Map<String, double[][]> creditMoved` |  |
| 646 | `private java.util.Map<String, java.util.Map<String, double[]>> sectorStock` | The stock each sector's books revalue next month (FW6, 2026-10-25): every business's stock by good as the month closed, {units, price} under the good's name (SectorBooks.stockToSave()). |
| 656 | `private java.util.Map<String, double[]> sectorShares, sectorSharesBefore` | Each listed company's share as this month closed and as last month did (FW6, 2026-10-25), by sector, in SectorBooks.SHARES_SLOTS slots (SectorBooks.sharesToSave()). |
| 666 | `private boolean reports` | settings |
| 667 | `private boolean graphs` |  |
| 679 | `private String recordingId` | THE RECORDING'S SWITCH AND ID (TR1, 2026-10-31). |
| 680 | `private boolean recording` |  |
| 691 | `private double householdSavings` | What the residents have not spent, since the city was founded. |
| 701 | `private double landOwned` | Land. |
| 703 | `private Double landAllocatedSqFt` | AW2: the live land ledger, including an explicit zero; absent saves retain footprint reconstruction. |
| 705 | `private Double landFootprintSqFt` | AW2: the catalogue footprint at save time, so a later plot-size change adjusts the ledger by its delta. |
| 706 | `private int landBlocksPurchased` |  |
| 707 | `private double landPricePerSqFt` |  |
| 716 | `private Double landWorksSqFt` | ET2 (spec-earth2-terrain 3.2, 4.2, 4.4): the part of what is built on that works stand on (LandManager.getWorksSqFt()), and the foothill prepared so far (getPreparedSqFt(), which never falls, so it is history and not ... |
| 717 | `private Double landPreparedSqFt` |  |
| 724 | `private Double landRunsSqFt` | ET4 (spec-earth2-terrain 4.3): the part of what is built on that highways and railway lines stand on (LandManager.getRunsSqFt()). |
| 733 | `private double incomeTaxRate` | Tax rates. |
| 734 | `private double propertyTaxRate` |  |
| 865 | `private double[] treasuryMonth` | The last month the treasury closed: opening, closing, raised, repaid, surplus, and whether it happened at all. |
| 883 | `private String[] treasuryJournalLabels` | The treasury's journal: the non-budget movements by name, last month (what the bridge shows) and the month in progress, as two pairs of parallel arrays - a label and its amount in thousands, signed as the treasury see... |
| 884 | `private double[] treasuryJournalAmounts` |  |
| 885 | `private String[] treasuryJournalPendingLabels` |  |
| 886 | `private double[] treasuryJournalPendingAmounts` |  |
| 894 | `private double treasuryRaisedPending` | What the treasury has raised by issuing paper since the last strike - Game.treasuryRaisedSoFar - carried for the reason cityCapitalSpending is: a city saved between two presses has already raised what the next strike ... |
| 903 | `private double retiredGainPending` | The gain on paper the treasury has retired since the last strike - Game.retiredGainSoFar (CD3), the carrying value less the price paid - carried for the same reason: a city saved between two presses, after a buyback, ... |
| 912 | `private double[] interestBookedByKind` | The month's interest expense on each kind of paper, in DebtManager.BOOK_KINDS' order - DebtManager.interestByKind (CD6), the rows of the budget's interest line the Government tab's grid reads after the month. |
| 921 | `private double[][] curveBook` | The curve as the months behind it stood (CD6): one row a month, the newest DebtManager.CURVE_KEPT - [month, the dial, the city's zero rates at DebtManager.CURVE_TENORS, the world's at the same tenors] - DebtManager.cu... |
| 932 | `private double cityPaperUnsettled` | The city's own paper its bank has taken and not yet paid for, with the discount on it - Game.getCityPaperUnsettled() - carried since 2026-09-21 because the bank now PAYS for the paper at the settle after the issue, an... |
| 933 | `private double cityDiscountUnsettled` |  |
| 971 | `private double[] governmentMonth` | The government's own month: twenty-three revenue and spending lines, saved and restored as one. |
| 1249 | `private int[] stackOrder` | THE ORDER THE CITY'S BUILDINGS STAND IN (0.7.43): their template ids in BuildingManager's list, which is the order each was first bought. |
| 1267 | `private java.util.Map<Integer, Double> abroadOwedById` | Each site's work on the foreign crews' book in points, by template id (REV-FC2, the second review; BuildingsStacks.abroadClaim, BuildingManager.abroadOwedOf()), only the sites with some, and written always, an empty m... |
| 1281 | `private java.util.Map<Integer, Double> abroadClaimById` | ...and the same sites' claims in their own unit (R1g; BuildingManager.getAbroadClaimById()): the shares the premium his payers paid is earned by, to the bit, where the points are the claims rescaled to his book. |
| 1295 | `private java.util.Map<Integer, java.util.Map<String, Long>> unfittedById` | The buildings still WITHOUT a piece of equipment, by template id and then by the piece's id (R1; BuildingsStacks' unfitted counts), written only for the stacks that have any: null, or empty, is every building fitted. |
| 1312 | `private java.util.Map<Integer, java.util.List<BuildingsStacks.Lot>> lotsById` | The equipment each site's orders froze, by template id (R1e; BuildingsStacks' lots: so many buildings, the pieces they come without), written only for the sites that have a lot, so only a city founded the 1900 way eve... |
| 1329 | `private java.util.Map<Integer, java.util.List<String>> recipeChoices` | The recipes the two parts of a stack run (R1c; Recipes), by template id: [the fitted part's recipe id, the unfitted part's], written only for a template where a part runs a recipe other than the default, so only a cit... |
| 1332 | `private java.util.Map<Integer, Double> licenceFees` | The last captured royalty per installed building, by template id; a saved flow for standing readers (R2c). |
| 1346 | `private Double publicIpPending, publicIpPaid` | The bill on the city's own patented works (R2c-P; LicenceFees.capturePublic()): what production accrued, to be paid at the next strike, and what the last strike paid. |
| 1370 | `private double[] homePayIndices` | The 1900 home's walk (R1g; Recipes, THE HOME'S COST MOVES WITH WAGES): the last Recipes.PAY_MONTHS months' pay index, oldest first, and the game month of the newest, written only for a city founded the 1900 way with t... |
| 1371 | `private Integer homePayMonth` |  |
| 1389 | `private java.util.List<Fittings.Job> fittings` | The fittings on site (R1b; Fittings), in the order placed, each with the template, the piece, who ordered it and the points still owed: written only while there is a job, so a city with none writes no key and a save w... |
| 1408 | `public java.util.Map<String, Double> grants` |  |
| 1409 | `public java.util.Map<String, Integer> posts` |  |
| 1410 | `public java.util.Map<String, Double> piles` |  |
| 1411 | `public java.util.Map<String, Integer> found` |  |
| 1412 | `public double payroll, costs` |  |
| 1415 | `public java.util.Map<String, Double> prizes` | R4: the prize dials, the pots, the labs' part of the piles, the city's own researchers on each problem last month, the months in a row a field has had a lab too many, and the prize the treasury paid the labs that mont... |
| 1416 | `public java.util.Map<String, Double> pots` |  |
| 1417 | `public java.util.Map<String, Double> labPiles` |  |
| 1418 | `public java.util.Map<String, Double> cityShares` |  |
| 1419 | `public java.util.Map<String, Integer> labIdleMonths` |  |
| 1420 | `public double prizePaid` |  |
| 1423 | `public java.util.Map<String, Double> researchers` | R3b: the month's researchers, idle researchers, open problems, lab researchers and idle lab researchers by field name (only the fields above nothing), which Research.month() struck and a load would otherwise read as 0... |
| 1424 | `public java.util.Map<String, Double> idle` |  |
| 1425 | `public java.util.Map<String, Integer> open` |  |
| 1426 | `public java.util.Map<String, Double> labResearchers` |  |
| 1427 | `public java.util.Map<String, Double> labsIdle` |  |
| 1430 | `private ResearchRecord research` |  |
| 1732 | `private double[] taxPolicyState` |  |
| 1745 | `private double[] householdBalance` | What the households have saved and what they owe, per pay tier. |
| 1757 | `private String[] householdCellKeys` | The same stock, per CELL of the family matrix - one shape at one tier - since 2026-09-10, when the households became objects (Household, HouseholdBalance). |
| 1758 | `private double[] householdCells` |  |
| 1761 | `private Double hungerMeasured` | The people the hunger was measured on (REV-MKR2): null on a save from before it, which HouseholdBalance.restoreCells() reads as it read itself. |
| 1772 | `private java.util.Map<String, Integer> ownerFamilies` | The owner line (BO1): the companies that have an owner family, each with its months at the exchange's floor, keyed by Equity.COMPANIES name. |
| 1781 | `private Double ownerAdults` | The owner families' adults as the month's census counted them (BO1): FamilyModel's, out of the labour force. |
| 1793 | `private double bankCash` | The bank's cash. |
| 1796 | `private double[] bankFunding` | CBK3: foreign wholesale stock and the financing flows the saved month settled. |
| 1798 | `private double[] bankRules` | CBK3 banking dials; a missing key reads every rule at its default. |
| 1802 | `private java.util.Map<String, double[]> largeExposures` | The bank's borrowers' shares of each industry's book (LE1, LargeExposures): moved only by the limit, so a save without them reads the size shares. |
| 1806 | `private double[] creditRules` | The lending rules for households (HO4, CreditRules.toSave()), by the dials' order; absent in a save from before them. |
| 1818 | `private Double bankSecurities` | The desk's inventory as the bank carries it (Bank.getSecurities(), FL1): the mark of its last re-mark, the exchange's step. |
| 1828 | `private double rentWeight` | The housing match the month's rent was struck on. |
| 1831 | `private java.util.List<String> subsidisedSectors` | The protected sectors, by name, and the month's VAT ledger by name. |
| 1832 | `private SalesTaxLedger.State salesTax` |  |
| 1834 | `private java.util.List<TaxPolicy.SectorOffsets> sectorOffsets` | Every sector's three tax offsets, by name. |
| 1878 | `private Double bankHouseholdDeposits, bankSectorDeposits` | The bank's deposit book as the month last set it (FW2, 2026-10-24; F-S1-1): what the families and the businesses had banked when Game.refreshBank() last ran in the month, which the load's own refreshBank() would re-re... |
| 1896 | `private double bankBranchesCapitalised` | Branches the shareholders have already paid capital for. |
| 1908 | `private double bankProfitLastMonth` | The bank's profit for the month this save was taken in. |
| 1914 | `private double bankDepositRate` | What savers were paid. |
| 1933 | `private double[] foreignAccounts` | R0f: includes the Canadian gold episode and its exhausted flag (ForeignAccounts slots 156-157). |
| 1939 | `private double[] rateHistory` | Game's ring of the last twelve exchange rates and how full it is (XR1): the year's depreciation the hot money reads. |
| 1952 | `private double[] centralBank` | The central bank's balance sheet (0.7.0), under its own key: the two advances, the paper it holds, reserves and currency, the loss it carries, the remittance it owes, the lifetime totals and the trailing revenue its c... |
| 1963 | `private String[] treasuryArrearsKeys` | What the treasury owes and has not paid (0.7.0): its arrears, as two parallel arrays - the ledger's key ("LINE" or "LINE:sector", see TreasuryLine) and the amount in thousands. |
| 1964 | `private double[] treasuryArrearsAmounts` |  |
| 1981 | `private double[] foreignStanding` | The city's standing with foreign lenders: the default scar and how long ago it was earned. |
| 1990 | `private double[] vaultFloor` | The floor under the vault (UX22): {months, share, bought this month, bought since the city began} (VaultFloor.toSaveArray()). |
| 2002 | `private double[] capitalFlows` | Hot money: how much is here, and how long the city has left to sweat. |
| 2008 | `private String capitalFlowsStopReason` | The words the sudden stop gave when it began (FW6, 2026-10-25): a String the capital flows' array cannot hold, for the Trade screen's card. |
| 2019 | `private double[] outwardInvestment` | The city's own savings abroad, per sector. |
| 2030 | `private String[] equityKeys` | The share register, company by company, named. |
| 2031 | `private double[] equity` |  |
| 2038 | `private double[] exchange` | The exchange's quotes, company by company, named. |
| 2043 | `private Exchange.State exchangeState` | The exchange on its order books (0.7.12 round 2): every company's book with its resting orders, fair value, the split factors and the record. |
| 2062 | `private double[] bankSolvency` | How often the bank has failed, what its creditors ate (before 0.7.14, when nothing absorbs a hole any more), whether it is frozen right now, and - on the end since 0.7.9 - what the city has put into it in rescues over... |
| 2081 | `private double[] housingOccupancy` | Doors that were lived in when the month's housing pass ran. |
| 2098 | `private double[] bankLastMonth` | The bank's last CLOSED month: payroll, upkeep, interest earned, book. |
| 2110 | `private double[] bankPricingHistory` | The record the bank's loan prices are struck from (0.7.7): a year of payroll and upkeep beside the book they served - flows, which no month's end state can give back. |
| 2122 | `private double bankLateProfit` | What the bank earned after its month's close (0.7.7) - the desk's re-mark, its dividends, the paper it bought from the households - which the next month's taxed profit carries. |
| 2137 | `private java.util.Map<String, double[]> bankAllowance` | What the bank has set aside against its books (0.7.8), book by book - each sector's name and Bank.HOUSEHOLD_BOOK to {the allowance, what it held when the month opened, what the month wrote off, whether it is in troubl... |
| 2149 | `private double[] bankCapitalRecord` | The record the bank's capital target is struck from (0.7.8): its worst year of provisions and the rings of the last year's provisions and weighted book, and the owners' year of dividends and buybacks. |
| 2160 | `private double[] bankMonthLines` | The bank's month, line by line (0.7.8): every flow its income statement, its equity's movement and its funding page read. |
| 2162 | `private Bank.HeldBooks bankHeldBooks` | Immutable held book snapshot; its sector arrays are defensively copied by the record. |
| 2176 | `private double[] bankStatementYear` | The bank's year of statements (0.7.9): the months before the one saved, each filed whole at the top of the month after - what the Bank tab's last-month column and its last twelve months are read from. |
| 2189 | `private double[] bankSheetYear` | The bank's balance sheet at the top of each of the last twelve months (0.7.13): every line of it and its loans by sector, what the Balance sheet page's year-ago column is read from. |
| 2201 | `private Double bankPaidInOpening` | The bank's equity in two parts (0.7.13, round 2): its paid-in capital and its retained earnings at the top of the saved month, by name - the month's own causes are its statement lines (bankMonthLines). |
| 2202 | `private Double bankRetainedOpening` |  |
| 2215 | `private java.util.List<Bank.Preferred> bankPreferred` | The city's preferred in its bank (0.7.14), block by block - its par, the month it was issued, the dividend cap a share and its warrants - and the arrears with their record (Bank.preferredRecordToSave()). |
| 2216 | `private double[] bankPreferredRecord` |  |
| 2233 | `private TreasuryFund.State fund` | The city's fund (0.7.14), by name (TreasuryFund.State): its cash, its dial, the rescue setting, the bank's pending offer and its clocks, the rescues and the player's orders. |
| 2240 | `private double[] debtMarket` | The city's debt market as it last struck its rate (0.7.14): DebtManager.marketToSave(). |
| 2246 | `private double[] auctionTally` | The city's auctions counted (CD2, D33): AuctionTally.toSave(), fourteen slots. |
| 2258 | `private double[] priceIndex` | The price basket, its weights, and a year of readings. |
| 2272 | `private double[] expectations` | The anchor (0.7.42): credibility, smoothed inflation, expected inflation, the expected price level and whether it was seeded, then the month's lean, the level its money constants are struck at and (0.7.45) the month's... |
| 2285 | `private double[] worldEconomy` | The world's price level and what it is rising at. |
| 2301 | `private double tradedExchangeRate` | THE RATE THE MONTH WAS TRADED AT, as EconomyManager holds it: the foreign rate times the world's price level, struck at the top of the month and fanned out to the food market and the building manager. |
| 2312 | `private double struckRate` | The D$ per US$ the city's goods were struck at (AN1, EconomyManager's THE D$ THE GOODS ARE STRUCK AT): the state the next month's strike moves from, which neither the D$ nor the traded rate above can give back. |
| 2327 | `private double[] denomination` | The currency's unit and how many reforms it has been through. |
| 2342 | `private Double policyRate` | The policy rate. |
| 2353 | `private Boolean policyAutopilot` | Whether the rule held the dial when this was saved (0.7.0) - see DebtManager's autopilot. |
| 2363 | `private Double policyRuleShadow` | The rule's shadow (ASH2; DebtManager.getRuleShadow()): where the rule has the rate, which the dial follows in whole steps. |
| 2372 | `private String policyAim` | What the autopilot aims at (XR2; DebtManager.Aim), by name. |
| 2386 | `private Double pegSpread` | The spread the dial stands at over the US's rate under a peg (XR2), a fraction a year. |
| 2398 | `private String rolloverMode` | The treasury's rollover (0.7.13), by name: its setting, the ledger of what it netted from the year's surplus - {month, netted} pairs, so two months cannot net the same surplus twice across a reload - and its record (R... |
| 2399 | `private double[] rolloverLedger` |  |
| 2400 | `private double[] rolloverRecord` |  |
| 2420 | `private String rolloverCapMode` | ...and the cap its auctions take (CD2, D28), the mode by name and the tail or yield beside it, two plain fields because a cap's Fill it carries no number and Gson writes no NaN (CapSetting). |
| 2421 | `private double rolloverCapValue` |  |
| 2438 | `private Boolean landPaidFromVault` | How the land office pays (0.7.6) - Game.isLandPaidFromVault(): true out of the vault's dollars, false converting cash. |
| 2451 | `private double[] landMonth` | The land bought since the last press, which the month to come books (LPM1, 2026-11-30): what the city paid for it (LandManager.getLandPurchasesThisMonth()), then the part bought abroad as ForeignAccounts.landMonthForS... |
| 2469 | `private Double inflationTarget` | The inflation target the rule aims at (0.7.4) - DebtManager .getInflationTarget(). |
| 2481 | `private String policyStrictness` | How strictly the rule holds the target (0.7.52) - DebtManager .getStrictness(), by name, beside the target for the same reason. |
| 2494 | `private double qeTargetShare` | The central bank's holdings dial (0.7.1): the share of the city's term paper it aims to hold - CentralBank.getTargetShare(). |
| 2505 | `private double[] holdingsRules` | The holdings' rules beside the dial (CBK2): the pace, how the book shrinks, the auction share and the law on direct purchases, in HoldingsRules.Dial's order. |
| 2518 | `private Double advancesCeilingMonths` | The advances ceiling dial (0.7.2): the most the treasury may owe its central bank, in months of its revenue - CentralBank .getAdvancesCeilingMonths(). |
| 2531 | `private double householdPaperRatio` | The month's ratio for the households' city paper (0.7.1): their book at the curve over its face, which their plan reads - so it is carried, and the load path re-strikes the plan on the figure the live path used. |
| 2550 | `private BondMarket.State bondMarket` | THE BUSINESSES' BONDS (0.7.12): every bond and who holds it, every order book's resting orders, the market's month and its record over the city's life (BondMarket.State); what defaults have taken off the bonds, by sec... |
| 2551 | `private java.util.Map<String, Double> bondWrittenOff` |  |
| 2552 | `private double householdBondRatio` |  |
| 2553 | `private java.util.Map<String, java.util.Map<String, Double>> householdBondsByCell` |  |
| 2571 | `private double buybackToHouseholdsUnsettled` | What a buyback between two presses paid the households and a dollar bond's holders and the next month has not yet declared (0.7.1) - Game.getBuybackUnsettled() less the central bank's share, which rides in its own array. |
| 2572 | `private double buybackAbroadUnsettled` |  |
| 2595 | `private double rememberedCommute` | The commute the city REMEMBERS, which decides how many of its car owners get on a tram - see InfrastructureManager.noteCongestion(). |
| 2601 | `private double carsPerHousehold` | Cars per household, as the road read it. |
| 2615 | `private double transitBill` | The month's transit bill as advanceDemographics() 6d struck it (0.7.49): the buses' and trams' wages and upkeep. |
| 2625 | `private Double handOnPublicPay, handOnPensions, handOnWageTax` | What the next sync hands the households on as the payers paid it (HL2, item 4; Game.handOnPublicPay): the public payrolls, the pensions and the wage tax the last strike read. |
| 2644 | `private double captiveShare` | ...and the commute as 6d struck it (0.7.49): the share of the working cells' workers with no car of their own, and a journey's fuel in the month's money. |
| 2658 | `private double[] householdFuel` | ...and the drivers' fuel as 6d drew it (0.7.62, batch K): the bill, the part of it imported and the litres - a draw off the refiners' shelf is a month passing and cannot be run again by a load. |
| 2668 | `private double[] homeFuelSale` | ...and the homes' lamp oil and coal as 6d struck them for the households' next bill (R0e): {homes, litres, tonnes, bill, cost, imported} (HomeFuel.heldSale()) - a sale off the refiners' and mines' shelves is a month p... |
| 2681 | `private double[] householdGraduates` | ...and the students who finished a course and wait for the next census to carry their loans to the working families, beside the ones who carried theirs at this month's (0.7.63; HouseholdBalance.graduatesToSave()). |
| 2694 | `private double[] householdFlows` | ...and the month's flows waiting for the next census (HS1, HouseholdBalance.flowsToSave()): the shares of each band who retired, aged on, died and left, which carry their own money at the census before the pool. |
| 2696 | `private double[] householdInvestmentTaxes` | HT1's struck investment-tax transfers and actual assessment counts. |
| 2697 | `private double[] securedHouseholdTaxes, securedForeignTaxes` |  |
| 2698 | `private EstateCustody.State estateCustody` |  |
| 2699 | `private double unbackedCustodyPaper` |  |
| 2720 | `private double householdParkingBilled` | RES4 (REV-RES4): the parking the month's settled cells were billed (HouseholdBalance.getLastParkingBilled()), a figure of the month that no census rebuilds, so a loaded city read none until its next press. |
| 2728 | `private HomePower.State homePower` | PW8: the households' homes' power bills, struck at the month's end and the ones the last settlement billed (HomePower). |
| 2733 | `private double householdPowerBilled` | PW8: the power the month's settled cells were billed for their homes (HouseholdBalance.getLastPowerBilled()), a figure of the month no census rebuilds. |
| 2738 | `private double householdPowerUnpaid` | HL2 (REV-HL2): the part of that bill the cells could not fund (HouseholdBalance.getUnpaid(POWER)), which the utility did not book. |
| 2743 | `private double[] householdPowerByRow` | PW8: ...and the same by the row (HouseholdBalance.getLastPowerByRow()), for the row's own statement. |
| 2759 | `private double costOfLiving` | How far wages have chased the cost of living. |
| 2773 | `private double bankTaxCharged` | The tax the city actually took off the bank this month. |
| 2799 | `private double rentWeightStudio` | The studio half of that weight, added 2026-09-09 with the segment split. |
| 2832 | `private double[] cohorts` | The demographics. |
| 2856 | `private String[] bandNames` | THE AGE BANDS THIS WHOLE SAVE WAS WRITTEN WITH (2026-09-15). |
| 2858 | `private double[] families` |  |
| 2859 | `private double[] migration` |  |
| 2869 | `private double[] unemployment` | The people out of work: the EI claims by the month they began, who is past EI, who has been evicted, and the month the flows were struck against (2026-09-11). |
| 2878 | `private double[] sickness` | Who has been sick how long: five rings of thirteen monthly shares, the last month's deaths from sickness by band, the recovery and whether the ring has been seeded (2026-09-11). |
| 2881 | `private double[] sicknessAcute` | Acute influenza shares by saved age band, beside the mortality ring (R0h); null means none. |
| 2891 | `private double[] crime` | Crime and the prisons (2026-09-11): six monthly cohorts of prisoners, the month as it was struck - the rate next month's migration reads, the killings next month's pyramid reads - and the running totals. |
| 2904 | `private double[] health` | The month's sickness: the outbreak still decaying, and the rate the sectors were throttled by. |
| 2919 | `private double[] causesOfDeath` | The causes of death of 1900 (R0b; CausesOfDeath.getState()): last month's dead of each of the seven, the dead of each since the city began, the last twelve months' dead of each, one slot to a month, and the people sic... |
| 2930 | `private double[] kidneyPool` | Kidney failure's pool (MED5; KidneyPool.getState()): the people living with it whom dialysis serves, by band, and last month's flows (who entered it, the unserved, the served who died) and the share served. |
| 2943 | `private double[] healthcare` | The health service: plots used, the unburied backlog, and the month's bill. |
| 2946 | `private double[] healthcareAccess` | SZ1: the month's offered care and shares who could pay it; null when the save did not carry access. |
| 2962 | `private double[] labour` | The minimum wage, then the eleven wages the city is actually paying. |
| 2965 | `private double[] populationWageTotals` | The held full-staffing population wage bill by job type, in local money. |
| 2979 | `private double[] wantedPosts` | The posts per wage band the staffing gate refused this month that the labour market prices as if they were offered (LD1; WantedPosts). |
| 2991 | `private double[] skilledWorkforce` | How many skilled workers the city has, by band. |
| 3008 | `private double[] licences` | Who is licensed to practise what, and the schools' running total. |
| 3009 | `private double[] education` |  |
| 3044 | `private String[] shapeNames` | The household shapes this save was written with. |
| 3086 | `private java.util.Map<String, Integer> sectorLossMonths` | The private sector's memory, and the player's own turn. |
| 3087 | `private java.util.Map<String, Integer> sectorOperatingLossMonths` |  |
| 3088 | `private java.util.List<Long> populationTrend` |  |
| 3089 | `private double cityCapitalSpending` |  |
| 3090 | `private double monthlyMaterialImports` |  |
| 3097 | `private double monthlyMaterialImportBill` | The same imports in money, at the price each was charged at - the builders' materials expense and the accounts' import line. |
| 3098 | `private long materialsConsumed` |  |
| 3113 | `private java.util.List<Double> buildersWork` | The work each recent month ordered of the builders, their own depots left out, and what everyone else's sites owed when the last advance ended (OG1; BusinessInvestment, THE WORK THE CITY SENDS THE BUILDERS): what the ... |
| 3114 | `private Double buildersOwedAfterAdvance` |  |
| 3128 | `private Double usedCarPrice` | What a used car went for in the month (PW2; Motoring.getUsedCarPrice()): the households' cars are marked at it in their assets (HouseholdBalance.assets(), Game's car mark), and a loaded city read none until its next m... |
| 3149 | `private double cityMaintenancePaid` | What the treasury paid the builders to keep the city's own buildings up. |
| 3166 | `private java.util.Map<String, String> lastInvestment` | THE INVESTORS' LAST WORD ON EACH SECTOR (0.7.102, Jerus's A22): what the month's investment pass decided for it and why - "Built 2 ...", "Holding: ...", a refusal - as Game.getLastInvestment() reads it, the Sectors sc... |
| 3183 | `private java.util.Map<String, Double> subsidyPaid` | What each protected sector was paid last month. |
| 3194 | `private double[] householdStatement` | The residents' month: twelve scalars and eleven per-tier arrays. |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 12 | 3315 | **type** `public class DataSave implements Cloneable` |  |
| 112 | 1 | `public void setHousingMarket(HousingMarket.State state)` |  |
| 113 | 1 | `public HousingMarket.State getHousingMarket()` |  |
| 116 | 1 | `public void setParking(Parking.State state)` |  |
| 117 | 1 | `public Parking.State getParking()` |  |
| 124 | 1 | `public void setHomeMarket(HomeMarket.Snapshot state)` |  |
| 125 | 1 | `public HomeMarket.Snapshot getHomeMarket()` |  |
| 127 | 1 | `public void setHomePositions(java.util.List<HouseholdBalance.HomeRow> rows)` |  |
| 128 | 1 | `public java.util.List<HouseholdBalance.HomeRow> getHomePositions()` |  |
| 130 | 1 | `public void setHomeContracts(java.util.List<HomeContracts.Contract> contracts)` |  |
| 131 | 1 | `public java.util.List<HomeContracts.Contract> getHomeContracts()` |  |
| 134 | 1 | `public void setLoanPackages(LoanPackage.Book book)` |  |
| 135 | 1 | `public LoanPackage.Book getLoanPackages()` |  |
| 137 | 1 | `public void setUsedCarTrade(Motoring.UsedTrade state)` |  |
| 138 | 1 | `public Motoring.UsedTrade getUsedCarTrade()` |  |
| 141 | 1 | `public void setNewCarTrade(Motoring.NewTrade state)` |  |
| 142 | 1 | `public Motoring.NewTrade getNewCarTrade()` |  |
| 145 | 1 | `public void setPetrolPrices(Motoring.PetrolPrices state)` |  |
| 146 | 1 | `public Motoring.PetrolPrices getPetrolPrices()` |  |
| 147 | 1 | `public void setHousingInventory(java.util.List<HousingInventory.Holding> holdings)` |  |
| 148 | 1 | `public java.util.List<HousingInventory.Holding> getHousingInventory()` |  |
| 366 | 1 | `public void setSectors(java.util.List<SectorState> s)` |  |
| 367 | 1 | `public java.util.List<SectorState> getSectors()` |  |
| 368 | 1 | `public void setMarkets(java.util.List<Markets.State> m)` |  |
| 369 | 1 | `public java.util.List<Markets.State> getMarkets()` |  |
| 379 | 1 | `public void setOldMetal(OldMetal.State s)` |  |
| 381 | 1 | `public OldMetal.State getOldMetal()` | The old steel as saved (0.7.123), or null on a save from before. |

### land and ore (lines 390-498)

### the shedding warning (lines 499-738)

| line | len | member | says |
|---:|---:|---|---|
| 601 | 3 | `public void setSectorBooks(java.util.List<SectorBooks.SectorMonth> books)` |  |
| 605 | 3 | `public void setSectorBooksBefore(java.util.List<SectorBooks.SectorMonth> books)` |  |
| 609 | 3 | `public java.util.List<SectorBooks.SectorMonth> getSectorBooks()` |  |
| 613 | 3 | `public java.util.List<SectorBooks.SectorMonth> getSectorBooksBefore()` |  |
| 632 | 4 | `public void setSectorDebt(java.util.Map<String, double[][]> now, java.util.Map<String, double[][]> before)` |  |
| 636 | 1 | `public java.util.Map<String, double[][]> getSectorDebt()` |  |
| 637 | 1 | `public java.util.Map<String, double[][]> getSectorDebtBefore()` |  |
| 638 | 1 | `public void setCreditMoved(java.util.Map<String, double[][]> moved)` |  |
| 639 | 1 | `public java.util.Map<String, double[][]> getCreditMoved()` |  |
| 648 | 1 | `public void setSectorStock(java.util.Map<String, java.util.Map<String, double[]>> stock)` |  |
| 649 | 1 | `public java.util.Map<String, java.util.Map<String, double[]>> getSectorStock()` |  |
| 658 | 4 | `public void setSectorShares(java.util.Map<String, double[]> now, java.util.Map<String, double[]> before)` |  |
| 662 | 1 | `public java.util.Map<String, double[]> getSectorShares()` |  |
| 663 | 1 | `public java.util.Map<String, double[]> getSectorSharesBefore()` |  |

### the header (lines 739-1237)

| line | len | member | says |
|---:|---:|---|---|
| 741 | 1 | `public void setSlotName(String name)` |  |
| 744 | 24 | `public void setFounding(Founding f)` | The founding record, whole. |
| 779 | 36 | `public Founding getFounding(double meanInflation)` | The founding record this save carries, handed the world's mean the load has just restored. |
| 817 | 1 | `public Long getWorldSeed()` | The world seed as saved, or null on a save from before 0.7.56 - which getFounding() derives one for. |
| 820 | 1 | `public String getWorldKind()` | The world's kind as saved (0.7.121): "EARTH" on a city founded on the real Earth, null on a generated world's and on every save before 0.7.121. |
| 823 | 1 | `public boolean isOnEarth()` | Whether the save is a city on the real Earth (0.7.121): worldKind EARTH. |
| 826 | 1 | `public Double getEarthLat()` | The Earth's spot as saved, latitude in degrees (0.7.121); null on a generated world. |
| 829 | 1 | `public Double getEarthLon()` | ...its longitude. |
| 832 | 1 | `public String getEarthData()` | The Earth's data the city was drawn from, by identity ("earth-2:<hash>", 0.7.121); null on a generated world. |
| 835 | 1 | `public String getWorldPath()` | The path of the world beyond the city as saved (WN1): "HISTORICAL" or "RANDOM", null on a save from before it. |
| 838 | 1 | `public Long getPathSeed()` | The path's seed as saved (WN1); null on a save from before it. |
| 849 | 5 | `public String earthProblem()` | Why this save's world cannot be read here, or null (0.7.121): a kind this build does not know, or an Earth city whose spot is missing or whose data is not this build's or not here, or (0.7.127) that was saved before i... |
| 856 | 1 | `public String getCityName()` | The city's name as saved, or null on a save from before 0.7.10. |
| 867 | 1 | `public void setTreasuryMonth(double[] state)` |  |
| 868 | 1 | `public double[] getTreasuryMonth()` |  |
| 935 | 4 | `public void setCityPaperUnsettled(double cash, double discount)` |  |
| 939 | 1 | `public double getCityPaperUnsettled()` |  |
| 940 | 1 | `public double getCityDiscountUnsettled()` |  |
| 942 | 7 | `public void setTreasuryJournal(String[] labels, double[] amounts, String[] pendingLabels, double[] pendingAmounts)` |  |
| 949 | 1 | `public String[] getTreasuryJournalLabels()` |  |
| 950 | 1 | `public double[] getTreasuryJournalAmounts()` |  |
| 951 | 1 | `public String[] getTreasuryJournalPendingLabels()` |  |
| 952 | 1 | `public double[] getTreasuryJournalPendingAmounts()` |  |
| 953 | 1 | `public void setTreasuryRaisedPending(double v)` |  |
| 954 | 1 | `public double getTreasuryRaisedPending()` |  |
| 955 | 1 | `public void setRetiredGainPending(double v)` |  |
| 956 | 1 | `public double getRetiredGainPending()` |  |
| 957 | 1 | `public void setInterestBookedByKind(double[] v)` |  |
| 958 | 1 | `public double[] getInterestBookedByKind()` |  |
| 959 | 1 | `public void setCurveBook(double[][] v)` |  |
| 960 | 1 | `public double[][] getCurveBook()` |  |
| 973 | 1 | `public void setGovernmentMonth(double[] state)` |  |
| 974 | 1 | `public double[] getGovernmentMonth()` |  |
| 975 | 1 | `public String getSlotName()` |  |
| 978 | 5 | `public void stamp(String gameVersion, int saveFormat, long savedAt)` | Stamped at save time so a save always says which build wrote it. |
| 984 | 1 | `public String getGameVersion()` |  |
| 985 | 1 | `public int getSaveFormat()` |  |
| 986 | 1 | `public long getSavedAt()` |  |
| 987 | 1 | `public String getSavePairToken()` |  |
| 988 | 1 | `void setSavePairToken(String token)` |  |
| 990 | 1 | `public void setHouseholdSavings(double value)` |  |
| 991 | 1 | `public double getHouseholdSavings()` |  |
| 993 | 1 | `public void setLandOwned(double sqFt)` |  |
| 994 | 1 | `public void setLandAllocatedSqFt(double sqFt)` |  |
| 995 | 1 | `public void setLandFootprintSqFt(double sqFt)` |  |
| 996 | 1 | `public void setLandBlocksPurchased(int blocks)` |  |
| 997 | 1 | `public void setLandPricePerSqFt(double price)` |  |
| 999 | 4 | `public void setLandWorks(double worksSqFt, double preparedSqFt)` | The works' ground and the foothill prepared (ET2): LandManager.getWorksSqFt() and getPreparedSqFt(). |
| 1004 | 1 | `public void setLandRuns(double runsSqFt)` | The runs' ground (ET4): LandManager.getRunsSqFt(). |
| 1006 | 1 | `public double getLandOwned()` |  |
| 1007 | 1 | `public Double getLandAllocatedSqFt()` |  |
| 1008 | 1 | `public Double getLandFootprintSqFt()` |  |
| 1009 | 1 | `public int getLandBlocksPurchased()` |  |
| 1010 | 1 | `public double getLandPricePerSqFt()` |  |
| 1012 | 1 | `public Double getLandWorksSqFt()` | The works' ground as saved (ET2), or null on a save without it: read from the standing buildings. |
| 1014 | 1 | `public Double getLandPreparedSqFt()` | The foothill prepared as saved (ET2), or null on a save without it. |
| 1016 | 1 | `public Double getLandRunsSqFt()` | The runs' ground as saved (ET4), or null on a save without it: read from the standing highways and railway lines. |
| 1018 | 1 | `public void setIncomeTaxRate(double rate)` |  |
| 1019 | 1 | `public void setPropertyTaxRate(double rate)` |  |
| 1021 | 1 | `public double getIncomeTaxRate()` |  |
| 1022 | 1 | `public double getPropertyTaxRate()` |  |
| 1024 | 3 | `public void setUnderConstruction(int[] underConstruction)` |  |
| 1029 | 3 | `public void setCash(double money)` | setters |
| 1033 | 3 | `public void setMonth(int month)` |  |
| 1037 | 3 | `public void setBuildingNum(int i)` |  |
| 1041 | 6 | `public void setBuildingQuantity(int index, long quantity)` |  |
| 1055 | 3 | `public void setDebt(List<Debt> debts)` |  |
| 1059 | 3 | `public void setProgress(double[] progress)` |  |
| 1063 | 3 | `public void setConstructionMaterials(long constructionMaterials)` |  |
| 1067 | 3 | `public void setPopulation(long population)` |  |
| 1070 | 3 | `public void setReports(boolean reports)` |  |
| 1083 | 4 | `public void setNotices(java.util.List<Notice> notices)` | The city's inbox. |
| 1089 | 4 | `public void setAlerts(java.util.List<Alerts.Standing> alerts, int taken)` | The alert row's standings and the month they were taken (UX3): copies, as the notices are, since a dismissal changes a live one. |
| 1095 | 3 | `public void setAlertStories(java.util.List<Inbox.AlertStory> stories)` | The alerts' stories (UX3): copies, for the same reason. |
| 1098 | 3 | `public void setGraphs(boolean graphs)` |  |
| 1102 | 4 | `public void setRecording(String id, boolean on)` | The recording's id (null: never recorded) and whether "Record this city" is on (TR1; see the field). |
| 1139 | 28 | `public GameFiles.Result saveGame(GameFiles files, int slot)` | Writes the save, and refuses to take the game down with it if it cannot. |
| 1186 | 10 | `public DataSave snapshot()` | A copy of this save for the writer thread (UP1, 2026-10-22): the object itself, shallow, plus a copy of every array or list DataSave mutates in place. |
| 1205 | 25 | `String describeUnwritable()` | Names the field that broke, if it can find it. |
| 1231 | 4 | `private void append(StringBuilder sb, String name, double value)` |  |

### construction, by id (lines 1238-1598)

| line | len | member | says |
|---:|---:|---|---|
| 1251 | 1 | `public void setStackOrder(int[] templateIds)` |  |
| 1252 | 1 | `public int[] getStackOrder()` |  |
| 1254 | 6 | `public void setConstructionById(long[] underConstruction, double[] progress, double[] materialsOwed, double[] contractValue)` |  |
| 1269 | 3 | `public void setAbroadOwedById(java.util.Map<Integer, Double> byId)` |  |
| 1274 | 1 | `public java.util.Map<Integer, Double> getAbroadOwedById()` | The points by template id, empty for a save with none abroad, null for a save from before the key. |
| 1283 | 3 | `public void setAbroadClaimById(java.util.Map<Integer, Double> byId)` |  |
| 1288 | 1 | `public java.util.Map<Integer, Double> getAbroadClaimById()` | The claims by template id, empty for a save with none abroad, null for a save from before the key. |
| 1297 | 3 | `public void setUnfittedById(java.util.Map<Integer, java.util.Map<String, Long>> byId)` |  |
| 1302 | 3 | `public java.util.Map<Integer, java.util.Map<String, Long>> getUnfittedById()` | The unfitted counts the save carries by template id, or an empty map for a save with none (every building fitted). |
| 1314 | 3 | `public void setLotsById(java.util.Map<Integer, java.util.List<BuildingsStacks.Lot>> byId)` |  |
| 1319 | 3 | `public java.util.Map<Integer, java.util.List<BuildingsStacks.Lot>> getLotsById()` | The lots the save carries by template id, or an empty map for a save with none (every building on site loose). |
| 1334 | 3 | `public void setLicenceFees(java.util.Map<Integer, Double> byId)` |  |
| 1338 | 3 | `public java.util.Map<Integer, Double> getLicenceFees()` |  |
| 1348 | 1 | `public double getPublicIpPending()` |  |
| 1350 | 1 | `public void setPublicIpPending(double amount)` | Stores the amount owed, null (no key in the file) for 0, a figure not finite or below 0 (R2c-P). |
| 1351 | 1 | `public double getPublicIpPaid()` |  |
| 1353 | 1 | `public void setPublicIpPaid(double amount)` | Stores the amount last paid, null (no key in the file) for 0, a figure not finite or below 0 (R2c-P). |
| 1355 | 3 | `public void setRecipeChoices(java.util.Map<Integer, java.util.List<String>> byId)` |  |
| 1360 | 3 | `public java.util.Map<Integer, java.util.List<String>> getRecipeChoices()` | The recipe choices the save carries by template id, or an empty map for a save with none (every building on its default). |
| 1374 | 4 | `public void setHomePay(double[] months, int month)` | Stores the walk's months and the month of the newest; null (no key in the file) with none. |
| 1380 | 1 | `public double[] getHomePayIndices()` | The walk's saved months, oldest first, or null for a save with none. |
| 1383 | 1 | `public int getHomePayMonth()` | The game month of the newest of getHomePayIndices(), 0 for a save with none. |
| 1392 | 3 | `public void setFittings(java.util.List<Fittings.Job> jobs)` | The jobs to write: a list of the caller's own copies (Fittings.view()), or none. |
| 1397 | 1 | `public java.util.List<Fittings.Job> getFittings()` | The fittings the save carries, or null for a save with none. |
| 1407 | 22 | **type** `public static final class ResearchRecord` | The city's research (R3; Research): the grants by field name, the posts the month struck by field name, the work piled by code and the discoveries found here by code with the month each was found, in the order found. |
| 1437 | 3 | `public void setResearch(Research r, double payroll, double costs)` | The research to write with the month's bill (EconomyManager.getResearchPayroll(), getResearchCosts()), or none: a city that has no grant, post, pile or find and no researcher this month writes no key. |
| 1442 | 25 | `public void setResearch(Research r, double payroll, double costs, double prizePaid)` | ...and with the prize the treasury paid the labs that month (R4), after the prize dials, the pots, the labs' piles, the city's shares and the idle counts, which Research gives. |
| 1469 | 1 | `public ResearchRecord getResearch()` | The research the save carries, or null for a save with none. |
| 1472 | 1 | `public boolean hasContractsById()` | False on a save that kept one order book for the whole city. |
| 1474 | 1 | `public void setContractRecords(java.util.List<BuildingManager.ContractRecord> records)` |  |
| 1476 | 1 | `public java.util.List<BuildingManager.ContractRecord> getContractRecords()` | Null on a save from before 0.7.19. |
| 1478 | 1 | `public void setFoundingEndowments(long endowments)` |  |
| 1480 | 1 | `public long getFoundingEndowments()` | The founding endowments as saved, or 1 on a save without the figure (FW9). |
| 1482 | 3 | `public void setFoundingSchools(FoundingSchools schools)` |  |
| 1486 | 1 | `public FoundingSchools getFoundingSchools()` | The founding schools as saved, or NONE on a save without them (EDU2). |
| 1489 | 1 | `public void setConstructionControl(ConstructionControl.State state)` | UP1: a copy - toState() is the control's own live state. |
| 1491 | 1 | `public ConstructionControl.State getConstructionControl()` | Null on a save from before 0.7.22 (format 27 and older). |
| 1493 | 1 | `public void setDecisionLog(java.util.List<DecisionLog.Entry> log)` |  |
| 1495 | 1 | `public java.util.List<DecisionLog.Entry> getDecisionLog()` | Null on a save from before 0.7.23 (format 28 and older). |
| 1497 | 1 | `public void setAutoBuild(AutoBuilder.State state)` |  |
| 1499 | 1 | `public AutoBuilder.State getAutoBuild()` | Null on a save from before 0.7.73. |
| 1501 | 1 | `public void setReserve(StrategicReserve.State state)` |  |
| 1503 | 1 | `public StrategicReserve.State getReserve()` | Null on a save from before 0.7.85. |
| 1505 | 1 | `public void setPowerBooks(UtilitiesHandler.PowerState state)` |  |
| 1507 | 1 | `public UtilitiesHandler.PowerState getPowerBooks()` | Null on a save from before PW1: the founding book. |
| 1509 | 1 | `public void setZoning(Zoning.State state)` |  |
| 1511 | 1 | `public Zoning.State getZoning()` | Null on a save from before 0.7.107, or with nothing zoned, no law and no forest cleared. |
| 1513 | 1 | `public void setLandmasses(Landmasses.State state)` |  |
| 1515 | 1 | `public Landmasses.State getLandmasses()` |  |
| 1517 | 1 | `public void setBridges(Bridges.State state)` |  |
| 1520 | 1 | `public Bridges.State getBridges()` | Null on a save from before ET6, and for a city with no bridge. |
| 1523 | 6 | `public void setWorldMarket(Integer year, double[] prices, double[] scales)` | The world market's solved year and state (WN3), copied: all three or none. |
| 1531 | 1 | `public Integer getWorldYear()` | The year the saved world last solved, or null on a save with no world market (older, or no world file). |
| 1534 | 1 | `public double[] getWorldPrices()` | The saved mill prices, good-major; null with no market. |
| 1537 | 1 | `public double[] getWorldScales()` | The saved supply scales; null with no market. |
| 1540 | 1 | `public void setWorldMoneys(double[] state)` | The world's moneys' state (WN4), copied; null for none. |
| 1543 | 1 | `public double[] getWorldMoneys()` | The saved world moneys (WorldMoneys.toSaveArray()); null on a save with none (older, or no world file). |
| 1546 | 1 | `public void setPolicyRates(double[] state)` | The eight central banks' policy rates' state (XR4), copied; null for none. |
| 1549 | 1 | `public double[] getPolicyRates()` | The saved policy rates (PolicyRates.toSaveArray()); null on a save with none (older, or no world file). |
| 1552 | 1 | `public void setPartnerTrade(PartnerTrade.State state)` | The city's trade by partner (WN3), the producer's fresh state. |
| 1555 | 1 | `public PartnerTrade.State getPartnerTrade()` | Null on a save with no world market. |
| 1557 | 1 | `public void setPortMonth(Ports.State state)` |  |
| 1559 | 1 | `public Ports.State getPortMonth()` | Null on a save from before 0.7.86. |
| 1562 | 3 | `public boolean hasConstructionById()` | False for a save written before the format changed. |
| 1566 | 3 | `public int getConstructionByIdLength()` |  |
| 1570 | 6 | `public long getUnderConstructionById(int templateId)` |  |
| 1577 | 6 | `public double getConstructionProgressById(int templateId)` |  |
| 1584 | 6 | `public double getContractValueById(int templateId)` |  |
| 1592 | 6 | `public double getMaterialsOwedById(int templateId)` | Zero on a save that has no record: its orders drew their material the day they were placed. |

### charged, not derived (lines 1599-1721)

| line | len | member | says |
|---:|---:|---|---|
| 1601 | 1 | `public void setPropertyTaxCharged(double value)` |  |
| 1602 | 1 | `public double getPropertyTaxCharged()` |  |
| 1604 | 1 | `public void setCityInterestAccrued(double value)` |  |
| 1605 | 1 | `public double getCityInterestAccrued()` |  |
| 1607 | 1 | `public void setCityForeignInterest(double value)` |  |
| 1608 | 1 | `public double getCityForeignInterest()` |  |
| 1610 | 1 | `public void setWorkforce(long workforce)` |  |
| 1613 | 1 | `public long getWorkforce()` | -1 when the save predates this field. |
| 1616 | 16 | `public void setCityLand(double[] centre, double[][] centreRects, double[][] holdings, double[][] partFields, double[][] convert...` | The city's land on the world, whole (0.7.57; on the block grid since 0.7.67, format 32): see land and ore above. |
| 1638 | 5 | `public void setCityLandRelief(double[] centre, double[][] holdings, double[][] offers)` | The city's ground by relief and shallow sea (ET1): the centre's, a row for each purchase and a row for each offer standing, each CityLand.RELIEF_AREAS figures in km2 (CityLand.centreReliefState(), holdingsReliefState(... |
| 1645 | 3 | `public void setLandOffersSellers(double[][] offers)` | Who sells each offer standing (WN5; LandMarket.getOffersSellersState()), a row for each of landOffers; null for none. |
| 1650 | 4 | `public void setLandBought(double[] km2, double[] usd)` | What the city has bought from each nation, in km2 and in thousands of US dollars (WN5; Game.getLandBoughtKm2()): a figure for each nation of the world file and index 0 for the purchases with no seller named; null for ... |
| 1656 | 1 | `public double[] getLandCentre()` | The centre's record: 24 wide in format 32, 25 (with a half-side) in format 31. |
| 1658 | 1 | `public double[][] getLandCentreRects()` | The centre's blocks (format 32). |
| 1660 | 1 | `public double[][] getLandHoldings()` | The purchases since, 31 wide (format 32). |
| 1662 | 1 | `public double[][] getLandPartFields()` | The fields held in part (format 32), or null. |
| 1664 | 1 | `public double[][] getLandConverted()` | A converted city's purchase history (format 32), or null. |
| 1666 | 1 | `public double[] getLandLanes()` | A format-31 save's lanes: read only to convert. |
| 1668 | 1 | `public double[][] getLandPurchases()` | A format-31 save's purchases, 28 wide: read only to convert. |
| 1669 | 1 | `public double[][] getLandOffers()` |  |
| 1671 | 1 | `public double[] getLandCentreRelief()` | The centre's dry ground by relief and shallow sea as saved (ET1), or null on a save from before: all flat. |
| 1673 | 1 | `public double[][] getLandHoldingsRelief()` | The purchases' relief, a row each in landHoldings' order, or null: all flat. |
| 1675 | 1 | `public double[][] getLandOffersRelief()` | The offers' relief, a row each in landOffers' order, or null: all flat. |
| 1677 | 1 | `public double[][] getLandOffersSellers()` | The offers' sellers, a row each in landOffers' order, or null: every offer the host's whole (WN5). |
| 1679 | 1 | `public double[] getLandBoughtKm2()` | The km2 bought from each nation (index 0: no seller named), or null for nothing bought (WN5). |
| 1681 | 1 | `public double[] getLandBoughtUsd()` | ...and the thousands of US dollars paid. |
| 1683 | 1 | `public int getNextOfferId()` | The next offer's id, 1 on a save that has none. |
| 1684 | 1 | `public double[] getDepletion()` |  |
| 1686 | 1 | `public void setOilDepletionAtSea(double tonnes)` |  |
| 1687 | 1 | `public void setDepletionByType(double[][] byType)` |  |
| 1689 | 1 | `public double[][] getDepletionByType()` | E by type as saved (0.7.110), a row per resource or null for the walk's reading; null on a save that carries none. |
| 1691 | 1 | `public Double getOilDepletionAtSea()` | The offshore pool's E as saved (0.7.93), or null on a save from before the two pools. |
| 1693 | 1 | `public void setLandOldWorldHoldings(int holdings)` |  |
| 1695 | 1 | `public Integer getLandOldWorldHoldings()` | How many holdings hold the old world's fields, as saved (0.7.99), or null on a save from before. |
| 1696 | 1 | `public double[] getWorldTotals()` |  |
| 1698 | 1 | `public Double getWorldSeaTheta()` | The world's sea level as stored, or null on a save from before 0.7.57. |
| 1700 | 1 | `public void setFreshRights(double units)` |  |
| 1702 | 1 | `public Double getFreshRights()` | The water rights as saved, or null on a save from before 0.7.59. |
| 1704 | 1 | `public void setWaterSettled(double[] state)` |  |
| 1706 | 1 | `public double[] getWaterSettled()` | The city's water as its last month settled it, or null on a save from before SW2. |
| 1708 | 1 | `public void setMapStamp(Long stamp)` |  |
| 1710 | 1 | `public Long getMapStamp()` | The city map's sidecar stamp, or null when the city had no map (or the save is from before 0.7.60). |
| 1713 | 1 | `public double[] getLandListing()` | An older save's nine parcels, read by nothing since 0.7.57 but kept to say what the save carried. |
| 1714 | 1 | `public void setLandMarketPrices(double[] state)` |  |
| 1715 | 1 | `public double[] getLandMarketPrices()` |  |
| 1717 | 1 | `public int getIronDeposits()` | An older save's pool of iron sites, 0 when it carries none: kept only as an obsolete save key. |
| 1719 | 1 | `public double getIronReserveTonnes()` | ...and its tonnes. |

### policy (lines 1722-3326)

| line | len | member | says |
|---:|---:|---|---|
| 1799 | 1 | `public void setBankRules(double[] state)` |  |
| 1800 | 1 | `public double[] getBankRules()` |  |
| 1803 | 1 | `public void setLargeExposures(java.util.Map<String, double[]> state)` |  |
| 1804 | 1 | `public java.util.Map<String, double[]> getLargeExposures()` |  |
| 1807 | 1 | `public void setCreditRules(double[] state)` |  |
| 1808 | 1 | `public double[] getCreditRules()` |  |
| 1809 | 1 | `public void setBankFunding(double[] state)` |  |
| 1810 | 1 | `public double[] getBankFunding()` |  |
| 1836 | 1 | `public void setSubsidisedSectors(java.util.List<String> keys)` |  |
| 1837 | 1 | `public java.util.List<String> getSubsidisedSectors()` |  |
| 1838 | 1 | `public void setSalesTax(SalesTaxLedger.State state)` |  |
| 1839 | 1 | `public SalesTaxLedger.State getSalesTax()` |  |
| 1840 | 1 | `public void setSectorOffsets(java.util.List<TaxPolicy.SectorOffsets> o)` |  |
| 1841 | 1 | `public java.util.List<TaxPolicy.SectorOffsets> getSectorOffsets()` |  |
| 1843 | 1 | `public void setTaxPolicyState(double[] state)` |  |
| 1844 | 1 | `public double[] getTaxPolicyState()` |  |
| 1846 | 1 | `public void setHouseholdBalance(double[] state)` |  |
| 1847 | 1 | `public double[] getHouseholdBalance()` |  |
| 1849 | 4 | `public void setHouseholdCells(String[] keys, double[] state)` |  |
| 1853 | 1 | `public String[] getHouseholdCellKeys()` |  |
| 1854 | 1 | `public double[] getHouseholdCells()` |  |
| 1856 | 1 | `public void setHungerMeasured(Double people)` |  |
| 1857 | 1 | `public Double getHungerMeasured()` |  |
| 1859 | 1 | `public void setOwnerFamilies(java.util.Map<String, Integer> line)` |  |
| 1860 | 1 | `public java.util.Map<String, Integer> getOwnerFamilies()` |  |
| 1861 | 1 | `public void setOwnerAdults(double adults)` |  |
| 1862 | 1 | `public double getOwnerAdults()` |  |
| 1864 | 1 | `public void setBankCash(double cash)` |  |
| 1865 | 1 | `public double getBankCash()` |  |
| 1867 | 1 | `public void setBankSecurities(Double value)` |  |
| 1868 | 1 | `public Double getBankSecurities()` |  |
| 1880 | 4 | `public void setBankDeposits(double household, double sector)` |  |
| 1884 | 1 | `public Double getBankHouseholdDeposits()` |  |
| 1885 | 1 | `public Double getBankSectorDeposits()` |  |
| 1898 | 1 | `public void setBankBranchesCapitalised(double n)` |  |
| 1899 | 1 | `public double getBankBranchesCapitalised()` |  |
| 1910 | 1 | `public void setBankProfitLastMonth(double v)` |  |
| 1911 | 1 | `public double getBankProfitLastMonth()` |  |
| 1915 | 1 | `public void setBankDepositRate(double v)` |  |
| 1916 | 1 | `public double getBankDepositRate()` |  |
| 1935 | 1 | `public void setForeignAccounts(double[] state)` |  |
| 1936 | 1 | `public double[] getForeignAccounts()` |  |
| 1941 | 1 | `public void setRateHistory(double[] ring)` |  |
| 1942 | 1 | `public double[] getRateHistory()` |  |
| 1954 | 1 | `public void setCentralBank(double[] state)` |  |
| 1955 | 1 | `public double[] getCentralBank()` |  |
| 1966 | 4 | `public void setTreasuryArrears(String[] keys, double[] amounts)` |  |
| 1970 | 1 | `public String[] getTreasuryArrearsKeys()` |  |
| 1971 | 1 | `public double[] getTreasuryArrearsAmounts()` |  |
| 1983 | 1 | `public void setForeignStanding(double[] state)` |  |
| 1984 | 1 | `public double[] getForeignStanding()` |  |
| 1992 | 1 | `public void setVaultFloor(double[] state)` |  |
| 1993 | 1 | `public double[] getVaultFloor()` |  |
| 2004 | 1 | `public void setCapitalFlows(double[] state)` |  |
| 2005 | 1 | `public double[] getCapitalFlows()` |  |
| 2010 | 1 | `public void setCapitalFlowsStopReason(String reason)` |  |
| 2011 | 1 | `public String getCapitalFlowsStopReason()` |  |
| 2021 | 1 | `public void setOutwardInvestment(double[] state)` |  |
| 2022 | 1 | `public double[] getOutwardInvestment()` |  |
| 2033 | 1 | `public void setEquity(String[] keys, double[] state)` |  |
| 2034 | 1 | `public String[] getEquityKeys()` |  |
| 2035 | 1 | `public double[] getEquity()` |  |
| 2039 | 1 | `public void setExchange(double[] state)` |  |
| 2040 | 1 | `public double[] getExchange()` |  |
| 2045 | 1 | `public void setExchangeState(Exchange.State state)` | UP1: a copy - toState() lists the exchange's own books. |
| 2046 | 1 | `public Exchange.State getExchangeState()` |  |
| 2064 | 1 | `public void setBankSolvency(double[] state)` |  |
| 2065 | 1 | `public double[] getBankSolvency()` |  |
| 2083 | 1 | `public void setHousingOccupancy(double[] state)` |  |
| 2084 | 1 | `public double[] getHousingOccupancy()` |  |
| 2100 | 1 | `public void setBankLastMonth(double[] state)` |  |
| 2101 | 1 | `public double[] getBankLastMonth()` |  |
| 2112 | 1 | `public void setBankPricingHistory(double[] state)` |  |
| 2113 | 1 | `public double[] getBankPricingHistory()` |  |
| 2124 | 1 | `public void setBankLateProfit(double value)` |  |
| 2125 | 1 | `public double getBankLateProfit()` |  |
| 2139 | 1 | `public void setBankAllowance(java.util.Map<String, double[]> state)` |  |
| 2140 | 1 | `public java.util.Map<String, double[]> getBankAllowance()` |  |
| 2151 | 1 | `public void setBankCapitalRecord(double[] state)` |  |
| 2152 | 1 | `public double[] getBankCapitalRecord()` |  |
| 2164 | 1 | `public void setBankMonthLines(double[] state)` |  |
| 2165 | 1 | `public double[] getBankMonthLines()` |  |
| 2166 | 1 | `public void setBankHeldBooks(Bank.HeldBooks state)` |  |
| 2167 | 1 | `public Bank.HeldBooks getBankHeldBooks()` |  |
| 2178 | 1 | `public void setBankStatementYear(double[] state)` |  |
| 2179 | 1 | `public double[] getBankStatementYear()` |  |
| 2191 | 1 | `public void setBankSheetYear(double[] state)` |  |
| 2192 | 1 | `public double[] getBankSheetYear()` |  |
| 2204 | 1 | `public void setBankPaidInOpening(Double value)` |  |
| 2205 | 1 | `public Double getBankPaidInOpening()` |  |
| 2206 | 1 | `public void setBankRetainedOpening(Double value)` |  |
| 2207 | 1 | `public Double getBankRetainedOpening()` |  |
| 2218 | 5 | `public void setBankPreferred(java.util.List<Bank.Preferred> blocks, double[] record)` |  |
| 2223 | 1 | `public java.util.List<Bank.Preferred> getBankPreferred()` |  |
| 2224 | 1 | `public double[] getBankPreferredRecord()` |  |
| 2236 | 1 | `public void setFund(TreasuryFund.State state)` | UP1: a copy - toState() lists the fund's own resolutions and orders. |
| 2237 | 1 | `public TreasuryFund.State getFund()` |  |
| 2242 | 1 | `public void setDebtMarket(double[] market)` |  |
| 2243 | 1 | `public double[] getDebtMarket()` |  |
| 2248 | 1 | `public void setAuctionTally(double[] tally)` |  |
| 2249 | 1 | `public double[] getAuctionTally()` |  |
| 2260 | 1 | `public void setPriceIndex(double[] state)` |  |
| 2261 | 1 | `public double[] getPriceIndex()` |  |
| 2274 | 1 | `public void setExpectations(double[] state)` |  |
| 2275 | 1 | `public double[] getExpectations()` |  |
| 2287 | 1 | `public void setWorldEconomy(double[] state)` |  |
| 2288 | 1 | `public double[] getWorldEconomy()` |  |
| 2303 | 1 | `public void setTradedExchangeRate(double rate)` |  |
| 2304 | 1 | `public double getTradedExchangeRate()` |  |
| 2314 | 1 | `public void setStruckRate(double rate)` |  |
| 2315 | 1 | `public double getStruckRate()` |  |
| 2329 | 1 | `public void setDenomination(double[] state)` |  |
| 2330 | 1 | `public double[] getDenomination()` |  |
| 2344 | 1 | `public void setPolicyRate(double rate)` |  |
| 2346 | 1 | `public Double getPolicyRate()` | The rate as saved, or null on a save that did not carry one. |
| 2355 | 1 | `public void setPolicyAutopilot(boolean on)` |  |
| 2356 | 1 | `public boolean getPolicyAutopilot()` |  |
| 2365 | 1 | `public void setPolicyRuleShadow(double shadow)` |  |
| 2366 | 1 | `public Double getPolicyRuleShadow()` |  |
| 2374 | 1 | `public void setPolicyAim(String name)` |  |
| 2375 | 6 | `public DebtManager.Aim getPolicyAim()` |  |
| 2388 | 1 | `public void setPegSpread(double spread)` |  |
| 2389 | 1 | `public double getPegSpread()` |  |
| 2402 | 1 | `public void setRolloverMode(String mode)` |  |
| 2404 | 5 | `public Rollover.Mode getRolloverMode()` | The setting as saved; MANUAL for an older save or a name this build does not know. |
| 2409 | 1 | `public void setRolloverLedger(double[] ledger)` |  |
| 2410 | 1 | `public double[] getRolloverLedger()` |  |
| 2411 | 1 | `public void setRolloverRecord(double[] record)` |  |
| 2412 | 1 | `public double[] getRolloverRecord()` |  |
| 2423 | 5 | `public void setRolloverCap(Auction.Cap cap)` |  |
| 2428 | 3 | `public Auction.Cap getRolloverCap()` |  |
| 2440 | 1 | `public void setLandPaidFromVault(boolean fromVault)` |  |
| 2441 | 1 | `public boolean getLandPaidFromVault()` |  |
| 2453 | 5 | `public void setLandMonth(double paid, double[] abroad)` |  |
| 2458 | 1 | `public double getLandPaidSinceThePress()` |  |
| 2459 | 1 | `public double[] getLandAbroadSinceThePress()` |  |
| 2471 | 1 | `public void setInflationTarget(double target)` |  |
| 2473 | 1 | `public Double getInflationTarget()` | The target as saved, or null on a save from before the dial. |
| 2483 | 1 | `public void setPolicyStrictness(String name)` |  |
| 2485 | 1 | `public DebtManager.Strictness getPolicyStrictness()` | The strictness as saved; STANDARD for an older save or a name this build does not know. |
| 2496 | 1 | `public void setQeTargetShare(double share)` |  |
| 2497 | 1 | `public double getQeTargetShare()` |  |
| 2506 | 1 | `public void setHoldingsRules(double[] state)` |  |
| 2507 | 1 | `public double[] getHoldingsRules()` |  |
| 2520 | 1 | `public void setAdvancesCeilingMonths(double months)` |  |
| 2522 | 1 | `public Double getAdvancesCeilingMonths()` | The ceiling as saved, or null on a save from before the dial. |
| 2533 | 1 | `public void setHouseholdPaperRatio(double ratio)` |  |
| 2534 | 1 | `public double getHouseholdPaperRatio()` |  |
| 2556 | 1 | `public void setBondMarket(BondMarket.State state)` | UP1: a copy - toState() lists the market's own bonds and books. |
| 2557 | 1 | `public BondMarket.State getBondMarket()` |  |
| 2558 | 1 | `public void setBondWrittenOff(java.util.Map<String, Double> totals)` |  |
| 2559 | 1 | `public java.util.Map<String, Double> getBondWrittenOff()` |  |
| 2560 | 1 | `public void setHouseholdBondRatio(double ratio)` |  |
| 2561 | 1 | `public double getHouseholdBondRatio()` |  |
| 2562 | 1 | `public void setHouseholdBondsByCell(java.util.Map<String, java.util.Map<String, Double>> byCell)` |  |
| 2563 | 1 | `public java.util.Map<String, java.util.Map<String, Double>> getHouseholdBondsByCell()` |  |
| 2574 | 4 | `public void setBuybackUnsettled(double households, double abroad)` |  |
| 2578 | 1 | `public double getBuybackToHouseholdsUnsettled()` |  |
| 2579 | 1 | `public double getBuybackAbroadUnsettled()` |  |
| 2603 | 1 | `public void setCarsPerHousehold(double v)` |  |
| 2604 | 1 | `public double getCarsPerHousehold()` |  |
| 2617 | 1 | `public void setTransitBill(double v)` |  |
| 2618 | 1 | `public double getTransitBill()` |  |
| 2627 | 5 | `public void setHandOn(double publicPay, double pensions, double wageTax)` |  |
| 2632 | 1 | `public double getHandOnPublicPay()` |  |
| 2633 | 1 | `public double getHandOnPensions()` |  |
| 2634 | 1 | `public double getHandOnWageTax()` |  |
| 2646 | 1 | `public void setCaptiveShare(double v)` |  |
| 2647 | 1 | `public double getCaptiveShare()` |  |
| 2648 | 1 | `public void setFuelPerJourney(double v)` |  |
| 2649 | 1 | `public double getFuelPerJourney()` |  |
| 2660 | 1 | `public void setHouseholdFuel(double[] v)` |  |
| 2661 | 1 | `public double[] getHouseholdFuel()` |  |
| 2670 | 1 | `public void setHomeFuelSale(double[] v)` |  |
| 2671 | 1 | `public double[] getHomeFuelSale()` |  |
| 2683 | 1 | `public void setHouseholdGraduates(double[] v)` |  |
| 2684 | 1 | `public double[] getHouseholdGraduates()` |  |
| 2700 | 1 | `public void setEstateCustody(EstateCustody.State state)` |  |
| 2701 | 1 | `public EstateCustody.State getEstateCustody()` |  |
| 2702 | 1 | `public void setUnbackedCustodyPaper(double face)` |  |
| 2703 | 1 | `public double getUnbackedCustodyPaper()` |  |
| 2704 | 1 | `public void setSecuredHouseholdTaxes(double[] state)` |  |
| 2705 | 1 | `public double[] getSecuredHouseholdTaxes()` |  |
| 2706 | 1 | `public void setSecuredForeignTaxes(double[] state)` |  |
| 2707 | 1 | `public double[] getSecuredForeignTaxes()` |  |
| 2708 | 1 | `public void setHouseholdInvestmentTaxes(double[] state)` |  |
| 2709 | 1 | `public double[] getHouseholdInvestmentTaxes()` |  |
| 2712 | 1 | `public void setHouseholdFlows(double[] v)` |  |
| 2713 | 1 | `public double[] getHouseholdFlows()` |  |
| 2721 | 1 | `public void setHouseholdParkingBilled(double v)` |  |
| 2722 | 1 | `public double getHouseholdParkingBilled()` |  |
| 2729 | 1 | `public void setHomePower(HomePower.State state)` |  |
| 2730 | 1 | `public HomePower.State getHomePower()` |  |
| 2734 | 1 | `public void setHouseholdPowerBilled(double v)` |  |
| 2735 | 1 | `public double getHouseholdPowerBilled()` |  |
| 2739 | 1 | `public void setHouseholdPowerUnpaid(double v)` |  |
| 2740 | 1 | `public double getHouseholdPowerUnpaid()` |  |
| 2744 | 1 | `public void setHouseholdPowerByRow(double[] v)` |  |
| 2745 | 1 | `public double[] getHouseholdPowerByRow()` |  |
| 2747 | 1 | `public void setRememberedCommute(double v)` |  |
| 2748 | 3 | `public double getRememberedCommute()` |  |
| 2761 | 1 | `public void setCostOfLiving(double v)` |  |
| 2762 | 1 | `public double getCostOfLiving()` |  |
| 2775 | 1 | `public void setBankTaxCharged(double v)` |  |
| 2776 | 1 | `public double getBankTaxCharged()` |  |
| 2780 | 1 | `public void setRentWeight(double weight)` | What the landlords billed this month - see FamilyModel.setRentWeight(). |
| 2781 | 1 | `public double getRentWeight()` |  |
| 2801 | 1 | `public void setRentWeightStudio(double weight)` |  |
| 2802 | 1 | `public double getRentWeightStudio()` |  |
| 2804 | 4 | `public void setConstructionShedding(int month, double points)` |  |
| 2808 | 1 | `public int getConstructionShedMonth()` |  |
| 2809 | 1 | `public double getConstructionShedPoints()` |  |
| 2811 | 3 | `public void setDemolitions(java.util.List<DemolitionLog.Entry> entries)` |  |
| 2814 | 1 | `public java.util.List<DemolitionLog.Entry> getDemolitions()` |  |
| 3012 | 1 | `public void setLicences(double[] a)` | UP1: a copy, not the live head counts - PopulationManager hands out its own arrays. |
| 3013 | 1 | `public double[] getLicences()` |  |
| 3014 | 1 | `public void setEducation(double[] a)` |  |
| 3015 | 1 | `public double[] getEducation()` |  |
| 3017 | 1 | `public void setLabour(double[] a)` |  |
| 3018 | 1 | `public double[] getLabour()` |  |
| 3019 | 1 | `public void setPopulationWageTotals(double[] a)` |  |
| 3020 | 1 | `public double[] getPopulationWageTotals()` |  |
| 3021 | 1 | `public void setWantedPosts(double[] a)` |  |
| 3022 | 1 | `public double[] getWantedPosts()` |  |
| 3024 | 1 | `public void setSkilledWorkforce(double[] a)` | UP1: a copy, not the live head counts. |
| 3025 | 1 | `public double[] getSkilledWorkforce()` |  |
| 3027 | 1 | `public void setCohorts(double[] a)` |  |
| 3028 | 1 | `public double[] getCohorts()` |  |
| 3031 | 1 | `public void setBandNames(String[] names)` |  |
| 3033 | 1 | `public String[] getBandNames()` | Null on a save from before the names travelled: read it as LEGACY_BANDS. |
| 3047 | 1 | `public void setShapeNames(String[] names)` |  |
| 3048 | 1 | `public String[] getShapeNames()` |  |
| 3049 | 1 | `public void setFamilies(double[] a)` |  |
| 3050 | 1 | `public double[] getFamilies()` |  |
| 3051 | 1 | `public void setMigration(double[] a)` |  |
| 3052 | 1 | `public double[] getMigration()` |  |
| 3053 | 1 | `public void setUnemployment(double[] a)` |  |
| 3054 | 1 | `public double[] getUnemployment()` |  |
| 3055 | 1 | `public void setSickness(double[] a)` |  |
| 3056 | 1 | `public double[] getSickness()` |  |
| 3057 | 1 | `public void setSicknessAcute(double[] a)` |  |
| 3058 | 1 | `public double[] getSicknessAcute()` |  |
| 3059 | 1 | `public void setCrime(double[] a)` |  |
| 3060 | 1 | `public double[] getCrime()` |  |
| 3061 | 1 | `public void setHealth(double[] a)` |  |
| 3062 | 1 | `public double[] getHealth()` |  |
| 3063 | 1 | `public void setCausesOfDeath(double[] a)` |  |
| 3064 | 1 | `public double[] getCausesOfDeath()` |  |
| 3065 | 1 | `public void setKidneyPool(double[] a)` |  |
| 3066 | 1 | `public double[] getKidneyPool()` |  |
| 3067 | 1 | `public void setHealthcare(double[] a)` |  |
| 3068 | 1 | `public double[] getHealthcare()` |  |
| 3069 | 1 | `public void setHealthcareAccess(double[] a)` |  |
| 3070 | 1 | `public double[] getHealthcareAccess()` |  |
| 3100 | 1 | `public void setSectorLossMonths(java.util.Map<String, Integer> m)` |  |
| 3101 | 1 | `public java.util.Map<String, Integer> getSectorLossMonths()` |  |
| 3102 | 1 | `public void setSectorOperatingLossMonths(java.util.Map<String, Integer> m)` |  |
| 3103 | 1 | `public java.util.Map<String, Integer> getSectorOperatingLossMonths()` |  |
| 3104 | 1 | `public void setPopulationTrend(java.util.List<Long> l)` |  |
| 3105 | 1 | `public java.util.List<Long> getPopulationTrend()` |  |
| 3116 | 1 | `public void setBuildersWork(java.util.List<Double> l)` |  |
| 3117 | 1 | `public java.util.List<Double> getBuildersWork()` |  |
| 3118 | 1 | `public void setBuildersOwedAfterAdvance(Double v)` |  |
| 3119 | 1 | `public Double getBuildersOwedAfterAdvance()` |  |
| 3130 | 1 | `public void setUsedCarPrice(Double v)` |  |
| 3131 | 1 | `public Double getUsedCarPrice()` |  |
| 3132 | 1 | `public void setCityCapitalSpending(double v)` |  |
| 3133 | 1 | `public double getCityCapitalSpending()` |  |
| 3151 | 1 | `public void setCityMaintenancePaid(double v)` |  |
| 3152 | 1 | `public double getCityMaintenancePaid()` |  |
| 3168 | 1 | `public void setLastInvestment(java.util.Map<String, String> m)` |  |
| 3169 | 1 | `public java.util.Map<String, String> getLastInvestment()` |  |
| 3170 | 1 | `public void setMonthlyMaterialImports(double v)` |  |
| 3171 | 1 | `public double getMonthlyMaterialImports()` |  |
| 3172 | 1 | `public void setMonthlyMaterialImportBill(double v)` |  |
| 3173 | 1 | `public double getMonthlyMaterialImportBill()` |  |
| 3174 | 1 | `public void setMaterialsConsumed(long v)` |  |
| 3175 | 1 | `public long getMaterialsConsumed()` |  |
| 3184 | 1 | `public void setSubsidyPaid(java.util.Map<String, Double> v)` |  |
| 3185 | 1 | `public java.util.Map<String, Double> getSubsidyPaid()` |  |
| 3195 | 1 | `public void setHouseholdStatement(double[] v)` |  |
| 3196 | 1 | `public double[] getHouseholdStatement()` |  |
| 3198 | 4 | `public void setBuilds(java.util.List<BuildLog.Entry> entries)` |  |
| 3202 | 1 | `public java.util.List<BuildLog.Entry> getBuilds()` |  |
| 3204 | 3 | `public void setWriteOffTotals(java.util.Map<String, Double> totals)` |  |
| 3207 | 1 | `public java.util.Map<String, Double> getWriteOffTotals()` |  |
| 3209 | 3 | `public void setRestructureCounts(java.util.Map<String, Integer> counts)` |  |
| 3212 | 1 | `public java.util.Map<String, Integer> getRestructureCounts()` |  |
| 3214 | 3 | `public void setBlockedMonths(java.util.Map<String, Integer> months)` |  |
| 3217 | 1 | `public java.util.Map<String, Integer> getBlockedMonths()` |  |
| 3219 | 3 | `public void setCreditStatements(java.util.Map<String, double[]> statements)` |  |
| 3222 | 1 | `public java.util.Map<String, double[]> getCreditStatements()` |  |
| 3224 | 1 | `public void setMortgageRepaid(java.util.Map<String, Double> repaid)` |  |
| 3225 | 1 | `public java.util.Map<String, Double> getMortgageRepaid()` |  |
| 3227 | 1 | `public void setInsuranceClaims(java.util.Map<String, Double> claims)` |  |
| 3228 | 1 | `public java.util.Map<String, Double> getInsuranceClaims()` |  |
| 3230 | 1 | `public void setInsurancePremiums(double premiums)` |  |
| 3231 | 1 | `public double getInsurancePremiums()` |  |
| 3233 | 1 | `public void setNationalAccounts(double[] state)` |  |
| 3234 | 1 | `public double[] getNationalAccounts()` |  |
| 3236 | 1 | `public void setGdpRolling(List<Double> months)` |  |
| 3237 | 1 | `public List<Double> getGdpRolling()` |  |
| 3247 | 3 | `public int getUnderConstructionLength()` | Null-safe, because new saves no longer write the legacy arrays at all. |
| 3250 | 3 | `public int getUnderConstruction(int index)` |  |
| 3253 | 3 | `public double getCash()` |  |
| 3257 | 3 | `public int getMonth()` |  |
| 3261 | 3 | `public long getBuildingQuantity(int index)` |  |
| 3265 | 3 | `public int getBuildingsLength()` |  |
| 3269 | 3 | `public JsonArray getDebt()` |  |
| 3274 | 3 | `public void setBusinessDebt(List<BusinessDebt> loans)` | All instrument fields, including BF1 retirementClaim, go out and back through the loan JSON. |
| 3278 | 3 | `public JsonArray getBusinessDebt()` |  |
| 3282 | 3 | `public int getProgressLength()` |  |
| 3286 | 3 | `public double getProgress(int index)` |  |
| 3290 | 3 | `public long getConstructionMaterials()` |  |
| 3294 | 3 | `public long getPopulation()` |  |
| 3297 | 3 | `public boolean getReports()` |  |
| 3300 | 3 | `public java.util.List<Notice> getNotices()` |  |
| 3304 | 3 | `public java.util.List<Alerts.Standing> getAlerts()` | The alert row's standings, or null in a save from before it (UX3). |
| 3308 | 3 | `public int getAlertsTaken()` | The month the standings were last taken, 0 before the first (UX3). |
| 3312 | 3 | `public java.util.List<Inbox.AlertStory> getAlertStories()` | The alerts' stories, or null in a save from before the alert row (UX3). |
| 3315 | 3 | `public boolean getGraphs()` |  |
| 3319 | 3 | `public String getRecordingId()` | The recording's id, or null in a city never recorded and in a save from before TR1. |
| 3323 | 3 | `public boolean isRecording()` | Whether the city was recording when it was saved; false in a save from before TR1. |

