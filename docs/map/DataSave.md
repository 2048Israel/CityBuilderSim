# DataSave.java - 3,220 lines · 526 methods · 1 constants · model

`ham/citybuildersim/DataSave.java` - generated 2026-12-01 by CodeMap; line numbers are as of that run.

> (no class header - the file explains itself in its section banners)

**Uses:** [Motoring](Motoring.md) (9), [Founding](Founding.md) (7), [Bank](Bank.md) (7), [SectorBooks](SectorBooks.md) (6), [World](World.md) (5), [Nations](Nations.md) (5), [SaveCopy](SaveCopy.md) (5), [DebtManager](DebtManager.md) (5), [Rollover](Rollover.md) (5), [Notice](Notice.md) (4), [Alerts](Alerts.md) (4), [Inbox](Inbox.md) (4), [BuildLog](BuildLog.md) (4), [Currency](Currency.md) (4), [GameFiles](GameFiles.md) (4), [CapSetting](CapSetting.md) (4), [HousingInventory](HousingInventory.md) (3), [HousingMarket](HousingMarket.md) (3), [Parking](Parking.md) (3), [BuildingManager](BuildingManager.md) (3), [ConstructionControl](ConstructionControl.md) (3), [DecisionLog](DecisionLog.md) (3), [AutoBuilder](AutoBuilder.md) (3), [StrategicReserve](StrategicReserve.md) (3), [UtilitiesHandler](UtilitiesHandler.md) (3), [Ports](Ports.md) (3), [Zoning](Zoning.md) (3), [Landmasses](Landmasses.md) (3), [Bridges](Bridges.md) (3), [PartnerTrade](PartnerTrade.md) (3)... and 17 more

**Used by (25):** [CurrencyRegimeCheck](CurrencyRegimeCheck.md), [EarthTerrainCheck](EarthTerrainCheck.md), [FittingCheck](FittingCheck.md), [FuelSplit](FuelSplit.md), [Game](Game.md), [GoldMiningCheck](GoldMiningCheck.md), [HistoricalLicenceCheck](HistoricalLicenceCheck.md), [HistoricalRecipeCheck](HistoricalRecipeCheck.md), [HousingInventoryCheck](HousingInventoryCheck.md), [LandmassCheck](LandmassCheck.md), [LicenceFeesCheck](LicenceFeesCheck.md), [MapCheck](MapCheck.md), [ModernEngineeringCheck](ModernEngineeringCheck.md), [MoneyDatesCheck](MoneyDatesCheck.md), [MoneySignCheck](MoneySignCheck.md), [PolicyOpenCheck](PolicyOpenCheck.md), [PopulationCheck](PopulationCheck.md), [PostwarRecipeCheck](PostwarRecipeCheck.md), [PublicLicenceCheck](PublicLicenceCheck.md), [RateRuleCheck](RateRuleCheck.md), [Recording](Recording.md), [ReplayCheck](ReplayCheck.md), [SaveFileCheck](SaveFileCheck.md), [SaveSlotCheck](SaveSlotCheck.md), [SaveWriter](SaveWriter.md)

## Sections

| line | section |
|---:|---|
| 365 | · land and ore |
| 474 | · the shedding warning |
| 714 | · the header |
| 1211 | · construction, by id |
| 1566 | · charged, not derived |
| 1689 | · policy |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 1026 | `DataSave.LOANS_GSON` | `new Gson()` | The one Gson the two loan lists below go through (GT1, 2026-11-02): a new Gson per fill had to build its reflective adapters for Debt and BusinessDebt again each time, about half a millisecond of the month that autosa... |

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
| 50 | `private String cityName` | THE FOUNDING RECORD (0.7.10): the city's name, its money's five names and the treasury and vault it was founded with - see Founding. |
| 51 | `private String currencyName` |  |
| 52 | `private String currencyPlural` |  |
| 53 | `private String currencyCode` |  |
| 54 | `private String currencySymbol` |  |
| 55 | `private String currencyQualified` |  |
| 57 | `private Boolean currencySignAfter` | Whether the money's sign follows the figure (FM1); a save without the key reads false, the sign before. |
| 58 | `private Double foundingCash` |  |
| 59 | `private Double foundingReserveUsd` |  |
| 68 | `private Long worldSeed` | ...AND THE WORLD IT STANDS ON (0.7.56): the seed of the city's World. |
| 81 | `private String worldKind` | ...AND WHETHER IT IS THE REAL EARTH (0.7.121, batch E4; spec-earth 6), kept together: worldKind "EARTH" on a city founded on the Earth, absent on a generated world's - every save before 0.7.121 is one; the spot, earth... |
| 82 | `private Double earthLat` |  |
| 83 | `private Double earthLon` |  |
| 84 | `private String earthData` |  |
| 93 | `private String worldPath` | ...AND THE PATH OF THE WORLD BEYOND IT (WN1; spec-nations 7.3): which path the nations take, the enum's name() ("HISTORICAL" or "RANDOM"), and the seed that draws it - not the ground's worldSeed above. |
| 94 | `private Long pathSeed` |  |
| 101 | `private Boolean foundedUnfitted` | ...AND WHETHER IT WAS FOUNDED THE 1900 WAY (R1b; Founding.isUnfitted()): written only for a city that was, so a city founded the default way writes no key and a save without one reads false (getFounding()). |
| 104 | `private double cash` | save variables |
| 105 | `private long[] buildings` |  |
| 108 | `private java.util.List<HousingInventory.Holding> housingInventory` | RES2 bounded title/occupancy/listing cohorts; physical stock stays in buildings[]. |
| 109 | `private HousingMarket.State housingMarket` |  |
| 113 | `private Parking.State parking` | RES4: the parking pools, their leases and the common accounts; a save without the key has no leases and no bills (null resets). |
| 116 | `private Motoring.UsedTrade usedCarTrade` |  |
| 120 | `private Motoring.NewTrade newCarTrade` |  |
| 124 | `private Motoring.PetrolPrices petrolPrices` |  |
| 129 | `private int month` |  |
| 130 | `private JsonArray debts` |  |
| 138 | `private JsonArray businessDebts` | Private-sector loans. |
| 145 | `private double[] progress` | LEGACY construction state: one entry per stack, in build order. |
| 146 | `private int[] underConstruction` |  |
| 157 | `private double[] constructionProgressById` | Construction, keyed by template id - the same key buildings[] uses. |
| 158 | `private long[] underConstructionById` |  |
| 160 | `private double[] materialsOwedById` | Material the sites still have to draw, by id. |
| 162 | `private double[] contractValueById` | The builders' contract still on each template's sites, by id. |
| 164 | `private java.util.List<BuildingManager.ContractRecord> contractRecords` | ...and who placed each part of it, with its material still to draw and the allowance priced in for it (0.7.19). |
| 169 | `private Long foundingEndowments` | How many founding endowments the city holds (FW9; BuildingManager.getFoundingEndowments()): 1 for every city a player founds, K for a harness's copy of one K times over. |
| 179 | `private ConstructionControl.State constructionControl` | The player's hand on the queue (0.7.22; ConstructionControl): the city's order of its own sites, the rushes and their months on overtime, the cancels waiting for the month's end, the stopped shells, the demolitions on... |
| 187 | `private java.util.List<DecisionLog.Entry> decisionLog` | What the player decided, and when (0.7.23; DecisionLog): every change of a policy and every spend at scale, a month, a kind and a line each. |
| 195 | `private AutoBuilder.State autoBuild` | Automatic building (0.7.73; AutoBuilder): the switch, the spare margin and the debt limit, its log of orders and what held it back at its last pass. |
| 205 | `private StrategicReserve.State reserve` | The city's strategic reserve (0.7.85, batch O8; StrategicReserve): the crude its tanks hold and what it cost, the release standing and the fill ordered, and the month's trades the next strike settles (runs/ spec-oil.m... |
| 212 | `private UtilitiesHandler.PowerState powerBooks` | The utility's struck book (PW1; UtilitiesHandler, THE MERIT ORDER): the prices this month's power is billed at, the ratio it served and the fuel bought at the next strike, and the month's fuel paid. |
| 223 | `private Ports.State portMonth` | The city's ports (0.7.86, batch O9; Ports): each kind of cargo's share of its tonnes at sea in force, whether it goes before the railway, the class crude goes in, the road's two shares, and the month's tonnes by kind ... |
| 234 | `private Zoning.State zoning` | The city's zones, its forest law and the forest cleared for building (0.7.107, batch Z1; Zoning, LandManager's ZONES AND THE FOREST LAW): each zone's sector, size and its kind, price share and the ground used in it; t... |
| 243 | `private Landmasses.State landmasses` | Where the city's sea terminals stand (ET5, 2026-10-25; Landmasses): per terminal template the landmass ids of its standing, on-site and stopped units, oldest first, and of the units a demolition on site is taking down. |
| 251 | `private Bridges.State bridges` | The city's long bridges (ET6, 2026-10-26; Bridges): each one built or building - its template, kind, the two landings and the landmass at each end, its length, the deepest and mean depth of the water under it, the cor... |
| 261 | `private Integer worldYear` | The world market (WN3, 2026-10-28; WorldMarket, Game's THE WORLD MARKET), when the city has one - a world file was there: the year its January last solved (worldYear), and the solved state, every modelled good's mill ... |
| 262 | `private double[] worldPrices` |  |
| 263 | `private double[] worldScales` |  |
| 264 | `private PartnerTrade.State partnerTrade` |  |
| 272 | `private double[] worldMoneys` | The world's moneys (WN4, 2026-10-30; WorldMoneys, Game's THE WORLD'S MONEYS IN THE MONTH), when the city has a world market: the month they stand in, the dollar cycle, the risk-off and each money's rate, swing, terms ... |
| 280 | `private double[] policyRates` | The eight central banks' policy rates (XR4, 2026-10-31; PolicyRates, Game's THE WORLD'S MONEYS IN THE MONTH), when the city has a world market: the month they stand in and each bank's rate, shadow, target and inflatio... |
| 301 | `private double propertyTaxCharged` | The property tax the city CHARGED this month, rather than a figure derived from its state. |
| 316 | `private double cityInterestAccrued` | Interest the city's own bonds accrued this month, not yet charged. |
| 327 | `private double cityForeignInterest` | ...AND THE MONTH'S COUPONS ABROAD (CD9, CD7-E, 2026-11-08): the foreign paper's interest, every money's, in D$, that EARNED's expenses carry beside the accrued interest (EconomyManager.getForeignInterest()). |
| 338 | `private java.util.List<SectorState> sectors` | EVERY SECTOR, WHOLE, BY NAME - and every market's price (2026-09-11, the sector template). |
| 339 | `private java.util.List<Markets.State> markets` |  |
| 352 | `private OldMetal.State oldMetal` | The city's old steel (0.7.123, batch I4; OldMetal): what it has thrown out since its Scrap Yards last bought, by seller and by source, and the yards' last month. |
| 363 | `private long workforce` | The workforce the month was worked by - see PopulationManager.restoreWorkforce(). |
| 399 | `private Double worldSeaTheta` |  |
| 400 | `private double[] worldTotals` |  |
| 401 | `private double[] landCentre` |  |
| 402 | `private double[][] landCentreRects` |  |
| 403 | `private double[][] landHoldings` |  |
| 404 | `private double[][] landPartFields` |  |
| 405 | `private double[][] landConverted` |  |
| 406 | `private double[] landLanes` |  |
| 407 | `private double[][] landPurchases` |  |
| 408 | `private double[][] landOffers` |  |
| 409 | `private double[] landCentreRelief` |  |
| 410 | `private double[][] landHoldingsRelief` |  |
| 411 | `private double[][] landOffersRelief` |  |
| 419 | `private double[][] landOffersSellers` | WN5 (2026-11-01; spec-nations 6.2-6.4): who sells each offer standing - a row for each of landOffers, in its order, of (nation, km2, US$ thousands) for each nation whose ground it holds (LandParcel.sellersRow()), an e... |
| 420 | `private double[] landBoughtKm2` |  |
| 421 | `private double[] landBoughtUsd` |  |
| 422 | `private Integer nextOfferId` |  |
| 423 | `private double[] depletion` |  |
| 431 | `private Double oilDepletionAtSea` | What the platform wells have lifted from the city's offshore pool of crude, in tonnes (0.7.93, SAVE_FORMAT 35; LandManager's THE TWO OIL POOLS): since then the depletion's oil is the ground pool's alone. |
| 441 | `private double[][] depletionByType` | What has been taken out of each typed resource by type (0.7.110, batch I1; LandManager's THE GROUND BY TYPE): a row per resource in Resource's order, its types in Resource.typesOf()'s order, null for a resource whose ... |
| 449 | `private Integer landOldWorldHoldings` | How many of the city's holdings - the centre, then its purchases in the order made - hold the old world's fields (0.7.99, SAVE_FORMAT 36; CityLand.oldWorldHoldings()): 0 for a city founded on 0.7.99. |
| 450 | `private double[] landListing` |  |
| 452 | `private double[] landMarketPrices` | The office's struck prices and the unit it lists at - see LandMarket.getPriceState(). |
| 453 | `private Integer ironDeposits` |  |
| 454 | `private Double ironReserveTonnes` |  |
| 461 | `private Double freshRights` | The city's water rights, units a month of fresh water it may treat past what its lakes and river yield (0.7.59; Game, THE FRESH WATER LIMIT AND THE COAST). |
| 466 | `private double[] waterSettled` | The city's water as its last month settled it (SW2; WaterSettled.toState()): what was short, the share served, the fresh water left, and what one more works of each kind would treat. |
| 472 | `private Long mapStamp` | The stamp of the city map's sidecar written with this save (0.7.60, batch J3; CityMap.writeSidecar()): a load reads slot-NN-map.bin only when its stamp is this one. |
| 490 | `private int constructionShedMonth` |  |
| 491 | `private double constructionShedPoints` |  |
| 498 | `private double[] nationalAccounts` | The month's GDP, and the inventory level it was measured against. |
| 509 | `private List<Double> gdpRolling` | The rolling year of GDP, exactly (0.7.81, batch N6): NationalAccounts' history, the last HISTORY_MONTHS of the month's GDP. |
| 519 | `private java.util.List<DemolitionLog.Entry> demolitions` | Two records of things that HAPPENED, rather than things the city has. |
| 526 | `private java.util.List<BuildLog.Entry> builds` | The other half of that history: what the city GAINED. |
| 527 | `private java.util.Map<String, Double> writeOffTotals` |  |
| 535 | `private java.util.Map<String, Integer> restructureCounts` | The rest of the borrower's record: how many times each sector has been written down, and how many months of borrowing ban it has left. |
| 536 | `private java.util.Map<String, Integer> blockedMonths` |  |
| 544 | `private java.util.Map<String, double[]> creditStatements` | The last quarter of month-end readings the bank rates each sector on (0.7.8, round 3: BusinessDebtManager, THE BANK READS A BORROWER FROM ITS LAST QUARTER), by sector name: {owed, owned, ...}, oldest first. |
| 556 | `private java.util.Map<String, Double> mortgageRepaid` | THE LANDLORDS' MORTGAGES (0.7.11): the principal their payments took in the month saved, by sector - a flow the Bank tab and the landlords' screen read the month after - and the city's insurance book: the premiums it ... |
| 557 | `private java.util.Map<String, Double> insuranceClaims` |  |
| 558 | `private double insurancePremiums` |  |
| 561 | `private long constructionMaterials` | The city's own yard, in units. |
| 562 | `private long population` |  |
| 573 | `private java.util.List<SectorBooks.SectorMonth> sectorBooks` | THE SECTOR STATEMENTS, this month and last. |
| 574 | `private java.util.List<SectorBooks.SectorMonth> sectorBooksBefore` |  |
| 604 | `private java.util.Map<String, double[][]> sectorDebt, sectorDebtBefore` | ...AND THE DEBT THEIR SHEETS SPLIT (FW2, 2026-10-24): R1's interest by instrument and R2's debt by kind and when it falls due, this month's and last month's, by sector (SectorBooks.Debt) - and what had moved each sect... |
| 605 | `private java.util.Map<String, double[][]> creditMoved` |  |
| 621 | `private java.util.Map<String, java.util.Map<String, double[]>> sectorStock` | The stock each sector's books revalue next month (FW6, 2026-10-25): every business's stock by good as the month closed, {units, price} under the good's name (SectorBooks.stockToSave()). |
| 631 | `private java.util.Map<String, double[]> sectorShares, sectorSharesBefore` | Each listed company's share as this month closed and as last month did (FW6, 2026-10-25), by sector, in SectorBooks.SHARES_SLOTS slots (SectorBooks.sharesToSave()). |
| 641 | `private boolean reports` | settings |
| 642 | `private boolean graphs` |  |
| 654 | `private String recordingId` | THE RECORDING'S SWITCH AND ID (TR1, 2026-10-31). |
| 655 | `private boolean recording` |  |
| 666 | `private double householdSavings` | What the residents have not spent, since the city was founded. |
| 676 | `private double landOwned` | Land. |
| 678 | `private Double landAllocatedSqFt` | AW2: the live land ledger, including an explicit zero; absent saves retain footprint reconstruction. |
| 680 | `private Double landFootprintSqFt` | AW2: the catalogue footprint at save time, so a later plot-size change adjusts the ledger by its delta. |
| 681 | `private int landBlocksPurchased` |  |
| 682 | `private double landPricePerSqFt` |  |
| 691 | `private Double landWorksSqFt` | ET2 (spec-earth2-terrain 3.2, 4.2, 4.4): the part of what is built on that works stand on (LandManager.getWorksSqFt()), and the foothill prepared so far (getPreparedSqFt(), which never falls, so it is history and not ... |
| 692 | `private Double landPreparedSqFt` |  |
| 699 | `private Double landRunsSqFt` | ET4 (spec-earth2-terrain 4.3): the part of what is built on that highways and railway lines stand on (LandManager.getRunsSqFt()). |
| 708 | `private double incomeTaxRate` | Tax rates. |
| 709 | `private double propertyTaxRate` |  |
| 840 | `private double[] treasuryMonth` | The last month the treasury closed: opening, closing, raised, repaid, surplus, and whether it happened at all. |
| 858 | `private String[] treasuryJournalLabels` | The treasury's journal: the non-budget movements by name, last month (what the bridge shows) and the month in progress, as two pairs of parallel arrays - a label and its amount in thousands, signed as the treasury see... |
| 859 | `private double[] treasuryJournalAmounts` |  |
| 860 | `private String[] treasuryJournalPendingLabels` |  |
| 861 | `private double[] treasuryJournalPendingAmounts` |  |
| 869 | `private double treasuryRaisedPending` | What the treasury has raised by issuing paper since the last strike - Game.treasuryRaisedSoFar - carried for the reason cityCapitalSpending is: a city saved between two presses has already raised what the next strike ... |
| 878 | `private double retiredGainPending` | The gain on paper the treasury has retired since the last strike - Game.retiredGainSoFar (CD3), the carrying value less the price paid - carried for the same reason: a city saved between two presses, after a buyback, ... |
| 887 | `private double[] interestBookedByKind` | The month's interest expense on each kind of paper, in DebtManager.BOOK_KINDS' order - DebtManager.interestByKind (CD6), the rows of the budget's interest line the Government tab's grid reads after the month. |
| 896 | `private double[][] curveBook` | The curve as the months behind it stood (CD6): one row a month, the newest DebtManager.CURVE_KEPT - [month, the dial, the city's zero rates at DebtManager.CURVE_TENORS, the world's at the same tenors] - DebtManager.cu... |
| 907 | `private double cityPaperUnsettled` | The city's own paper its bank has taken and not yet paid for, with the discount on it - Game.getCityPaperUnsettled() - carried since 2026-09-21 because the bank now PAYS for the paper at the settle after the issue, an... |
| 908 | `private double cityDiscountUnsettled` |  |
| 946 | `private double[] governmentMonth` | The government's own month: twenty-three revenue and spending lines, saved and restored as one. |
| 1222 | `private int[] stackOrder` | THE ORDER THE CITY'S BUILDINGS STAND IN (0.7.43): their template ids in BuildingManager's list, which is the order each was first bought. |
| 1240 | `private java.util.Map<Integer, Double> abroadOwedById` | Each site's work on the foreign crews' book in points, by template id (REV-FC2, the second review; BuildingsStacks.abroadClaim, BuildingManager.abroadOwedOf()), only the sites with some, and written always, an empty m... |
| 1254 | `private java.util.Map<Integer, Double> abroadClaimById` | ...and the same sites' claims in their own unit (R1g; BuildingManager.getAbroadClaimById()): the shares the premium his payers paid is earned by, to the bit, where the points are the claims rescaled to his book. |
| 1268 | `private java.util.Map<Integer, java.util.Map<String, Long>> unfittedById` | The buildings still WITHOUT a piece of equipment, by template id and then by the piece's id (R1; BuildingsStacks' unfitted counts), written only for the stacks that have any: null, or empty, is every building fitted. |
| 1285 | `private java.util.Map<Integer, java.util.List<BuildingsStacks.Lot>> lotsById` | The equipment each site's orders froze, by template id (R1e; BuildingsStacks' lots: so many buildings, the pieces they come without), written only for the sites that have a lot, so only a city founded the 1900 way eve... |
| 1302 | `private java.util.Map<Integer, java.util.List<String>> recipeChoices` | The recipes the two parts of a stack run (R1c; Recipes), by template id: [the fitted part's recipe id, the unfitted part's], written only for a template where a part runs a recipe other than the default, so only a cit... |
| 1305 | `private java.util.Map<Integer, Double> licenceFees` | The last captured royalty per installed building, by template id; a saved flow for standing readers (R2c). |
| 1319 | `private Double publicIpPending, publicIpPaid` | The bill on the city's own patented works (R2c-P; LicenceFees.capturePublic()): what production accrued, to be paid at the next strike, and what the last strike paid. |
| 1343 | `private double[] homePayIndices` | The 1900 home's walk (R1g; Recipes, THE HOME'S COST MOVES WITH WAGES): the last Recipes.PAY_MONTHS months' pay index, oldest first, and the game month of the newest, written only for a city founded the 1900 way with t... |
| 1344 | `private Integer homePayMonth` |  |
| 1362 | `private java.util.List<Fittings.Job> fittings` | The fittings on site (R1b; Fittings), in the order placed, each with the template, the piece, who ordered it and the points still owed: written only while there is a job, so a city with none writes no key and a save w... |
| 1381 | `public java.util.Map<String, Double> grants` |  |
| 1382 | `public java.util.Map<String, Integer> posts` |  |
| 1383 | `public java.util.Map<String, Double> piles` |  |
| 1384 | `public java.util.Map<String, Integer> found` |  |
| 1385 | `public double payroll, costs` |  |
| 1388 | `public java.util.Map<String, Double> prizes` | R4: the prize dials, the pots, the labs' part of the piles, the city's own researchers on each problem last month, the months in a row a field has had a lab too many, and the prize the treasury paid the labs that mont... |
| 1389 | `public java.util.Map<String, Double> pots` |  |
| 1390 | `public java.util.Map<String, Double> labPiles` |  |
| 1391 | `public java.util.Map<String, Double> cityShares` |  |
| 1392 | `public java.util.Map<String, Integer> labIdleMonths` |  |
| 1393 | `public double prizePaid` |  |
| 1396 | `public java.util.Map<String, Double> researchers` | R3b: the month's researchers, idle researchers, open problems, lab researchers and idle lab researchers by field name (only the fields above nothing), which Research.month() struck and a load would otherwise read as 0... |
| 1397 | `public java.util.Map<String, Double> idle` |  |
| 1398 | `public java.util.Map<String, Integer> open` |  |
| 1399 | `public java.util.Map<String, Double> labResearchers` |  |
| 1400 | `public java.util.Map<String, Double> labsIdle` |  |
| 1403 | `private ResearchRecord research` |  |
| 1699 | `private double[] taxPolicyState` |  |
| 1712 | `private double[] householdBalance` | What the households have saved and what they owe, per pay tier. |
| 1724 | `private String[] householdCellKeys` | The same stock, per CELL of the family matrix - one shape at one tier - since 2026-09-10, when the households became objects (Household, HouseholdBalance). |
| 1725 | `private double[] householdCells` |  |
| 1728 | `private Double hungerMeasured` | The people the hunger was measured on (REV-MKR2): null on a save from before it, which HouseholdBalance.restoreCells() reads as it read itself. |
| 1739 | `private java.util.Map<String, Integer> ownerFamilies` | The owner line (BO1): the companies that have an owner family, each with its months at the exchange's floor, keyed by Equity.COMPANIES name. |
| 1748 | `private Double ownerAdults` | The owner families' adults as the month's census counted them (BO1): FamilyModel's, out of the labour force. |
| 1760 | `private double bankCash` | The bank's cash. |
| 1763 | `private double[] bankFunding` | CBK3: foreign wholesale stock and the financing flows the saved month settled. |
| 1765 | `private double[] bankRules` | CBK3 banking dials; a missing key reads every rule at its default. |
| 1777 | `private Double bankSecurities` | The desk's inventory as the bank carries it (Bank.getSecurities(), FL1): the mark of its last re-mark, the exchange's step. |
| 1787 | `private double rentWeight` | The housing match the month's rent was struck on. |
| 1790 | `private java.util.List<String> subsidisedSectors` | The protected sectors, by name, and the month's VAT ledger by name. |
| 1791 | `private SalesTaxLedger.State salesTax` |  |
| 1793 | `private java.util.List<TaxPolicy.SectorOffsets> sectorOffsets` | Every sector's three tax offsets, by name. |
| 1837 | `private Double bankHouseholdDeposits, bankSectorDeposits` | The bank's deposit book as the month last set it (FW2, 2026-10-24; F-S1-1): what the families and the businesses had banked when Game.refreshBank() last ran in the month, which the load's own refreshBank() would re-re... |
| 1855 | `private double bankBranchesCapitalised` | Branches the shareholders have already paid capital for. |
| 1867 | `private double bankProfitLastMonth` | The bank's profit for the month this save was taken in. |
| 1873 | `private double bankDepositRate` | What savers were paid. |
| 1892 | `private double[] foreignAccounts` | R0f: includes the Canadian gold episode and its exhausted flag (ForeignAccounts slots 156-157). |
| 1898 | `private double[] rateHistory` | Game's ring of the last twelve exchange rates and how full it is (XR1): the year's depreciation the hot money reads. |
| 1911 | `private double[] centralBank` | The central bank's balance sheet (0.7.0), under its own key: the two advances, the paper it holds, reserves and currency, the loss it carries, the remittance it owes, the lifetime totals and the trailing revenue its c... |
| 1922 | `private String[] treasuryArrearsKeys` | What the treasury owes and has not paid (0.7.0): its arrears, as two parallel arrays - the ledger's key ("LINE" or "LINE:sector", see TreasuryLine) and the amount in thousands. |
| 1923 | `private double[] treasuryArrearsAmounts` |  |
| 1940 | `private double[] foreignStanding` | The city's standing with foreign lenders: the default scar and how long ago it was earned. |
| 1952 | `private double[] capitalFlows` | Hot money: how much is here, and how long the city has left to sweat. |
| 1958 | `private String capitalFlowsStopReason` | The words the sudden stop gave when it began (FW6, 2026-10-25): a String the capital flows' array cannot hold, for the Trade screen's card. |
| 1969 | `private double[] outwardInvestment` | The city's own savings abroad, per sector. |
| 1980 | `private String[] equityKeys` | The share register, company by company, named. |
| 1981 | `private double[] equity` |  |
| 1988 | `private double[] exchange` | The exchange's quotes, company by company, named. |
| 1993 | `private Exchange.State exchangeState` | The exchange on its order books (0.7.12 round 2): every company's book with its resting orders, fair value, the split factors and the record. |
| 2012 | `private double[] bankSolvency` | How often the bank has failed, what its creditors ate (before 0.7.14, when nothing absorbs a hole any more), whether it is frozen right now, and - on the end since 0.7.9 - what the city has put into it in rescues over... |
| 2031 | `private double[] housingOccupancy` | Doors that were lived in when the month's housing pass ran. |
| 2048 | `private double[] bankLastMonth` | The bank's last CLOSED month: payroll, upkeep, interest earned, book. |
| 2060 | `private double[] bankPricingHistory` | The record the bank's loan prices are struck from (0.7.7): a year of payroll and upkeep beside the book they served - flows, which no month's end state can give back. |
| 2072 | `private double bankLateProfit` | What the bank earned after its month's close (0.7.7) - the desk's re-mark, its dividends, the paper it bought from the households - which the next month's taxed profit carries. |
| 2087 | `private java.util.Map<String, double[]> bankAllowance` | What the bank has set aside against its books (0.7.8), book by book - each sector's name and Bank.HOUSEHOLD_BOOK to {the allowance, what it held when the month opened, what the month wrote off, whether it is in troubl... |
| 2099 | `private double[] bankCapitalRecord` | The record the bank's capital target is struck from (0.7.8): its worst year of provisions and the rings of the last year's provisions and weighted book, and the owners' year of dividends and buybacks. |
| 2110 | `private double[] bankMonthLines` | The bank's month, line by line (0.7.8): every flow its income statement, its equity's movement and its funding page read. |
| 2112 | `private Bank.HeldBooks bankHeldBooks` | Immutable held book snapshot; its sector arrays are defensively copied by the record. |
| 2126 | `private double[] bankStatementYear` | The bank's year of statements (0.7.9): the months before the one saved, each filed whole at the top of the month after - what the Bank tab's last-month column and its last twelve months are read from. |
| 2139 | `private double[] bankSheetYear` | The bank's balance sheet at the top of each of the last twelve months (0.7.13): every line of it and its loans by sector, what the Balance sheet page's year-ago column is read from. |
| 2151 | `private Double bankPaidInOpening` | The bank's equity in two parts (0.7.13, round 2): its paid-in capital and its retained earnings at the top of the saved month, by name - the month's own causes are its statement lines (bankMonthLines). |
| 2152 | `private Double bankRetainedOpening` |  |
| 2165 | `private java.util.List<Bank.Preferred> bankPreferred` | The city's preferred in its bank (0.7.14), block by block - its par, the month it was issued, the dividend cap a share and its warrants - and the arrears with their record (Bank.preferredRecordToSave()). |
| 2166 | `private double[] bankPreferredRecord` |  |
| 2183 | `private TreasuryFund.State fund` | The city's fund (0.7.14), by name (TreasuryFund.State): its cash, its dial, the rescue setting, the bank's pending offer and its clocks, the rescues and the player's orders. |
| 2190 | `private double[] debtMarket` | The city's debt market as it last struck its rate (0.7.14): DebtManager.marketToSave(). |
| 2196 | `private double[] auctionTally` | The city's auctions counted (CD2, D33): AuctionTally.toSave(), fourteen slots. |
| 2208 | `private double[] priceIndex` | The price basket, its weights, and a year of readings. |
| 2222 | `private double[] expectations` | The anchor (0.7.42): credibility, smoothed inflation, expected inflation, the expected price level and whether it was seeded, then the month's lean, the level its money constants are struck at and (0.7.45) the month's... |
| 2235 | `private double[] worldEconomy` | The world's price level and what it is rising at. |
| 2251 | `private double tradedExchangeRate` | THE RATE THE MONTH WAS TRADED AT, as EconomyManager holds it: the foreign rate times the world's price level, struck at the top of the month and fanned out to the food market and the building manager. |
| 2262 | `private double struckRate` | The D$ per US$ the city's goods were struck at (AN1, EconomyManager's THE D$ THE GOODS ARE STRUCK AT): the state the next month's strike moves from, which neither the D$ nor the traded rate above can give back. |
| 2277 | `private double[] denomination` | The currency's unit and how many reforms it has been through. |
| 2292 | `private Double policyRate` | The policy rate. |
| 2303 | `private Boolean policyAutopilot` | Whether the rule held the dial when this was saved (0.7.0) - see DebtManager's autopilot. |
| 2313 | `private Double policyRuleShadow` | The rule's shadow (ASH2; DebtManager.getRuleShadow()): where the rule has the rate, which the dial follows in whole steps. |
| 2322 | `private String policyAim` | What the autopilot aims at (XR2; DebtManager.Aim), by name. |
| 2336 | `private Double pegSpread` | The spread the dial stands at over the US's rate under a peg (XR2), a fraction a year. |
| 2348 | `private String rolloverMode` | The treasury's rollover (0.7.13), by name: its setting, the ledger of what it netted from the year's surplus - {month, netted} pairs, so two months cannot net the same surplus twice across a reload - and its record (R... |
| 2349 | `private double[] rolloverLedger` |  |
| 2350 | `private double[] rolloverRecord` |  |
| 2370 | `private String rolloverCapMode` | ...and the cap its auctions take (CD2, D28), the mode by name and the tail or yield beside it, two plain fields because a cap's Fill it carries no number and Gson writes no NaN (CapSetting). |
| 2371 | `private double rolloverCapValue` |  |
| 2388 | `private Boolean landPaidFromVault` | How the land office pays (0.7.6) - Game.isLandPaidFromVault(): true out of the vault's dollars, false converting cash. |
| 2401 | `private double[] landMonth` | The land bought since the last press, which the month to come books (LPM1, 2026-11-30): what the city paid for it (LandManager.getLandPurchasesThisMonth()), then the part bought abroad as ForeignAccounts.landMonthForS... |
| 2419 | `private Double inflationTarget` | The inflation target the rule aims at (0.7.4) - DebtManager .getInflationTarget(). |
| 2431 | `private String policyStrictness` | How strictly the rule holds the target (0.7.52) - DebtManager .getStrictness(), by name, beside the target for the same reason. |
| 2444 | `private double qeTargetShare` | The central bank's holdings dial (0.7.1): the share of the city's term paper it aims to hold - CentralBank.getTargetShare(). |
| 2455 | `private double[] holdingsRules` | The holdings' rules beside the dial (CBK2): the pace, how the book shrinks, the auction share and the law on direct purchases, in HoldingsRules.Dial's order. |
| 2468 | `private Double advancesCeilingMonths` | The advances ceiling dial (0.7.2): the most the treasury may owe its central bank, in months of its revenue - CentralBank .getAdvancesCeilingMonths(). |
| 2481 | `private double householdPaperRatio` | The month's ratio for the households' city paper (0.7.1): their book at the curve over its face, which their plan reads - so it is carried, and the load path re-strikes the plan on the figure the live path used. |
| 2500 | `private BondMarket.State bondMarket` | THE BUSINESSES' BONDS (0.7.12): every bond and who holds it, every order book's resting orders, the market's month and its record over the city's life (BondMarket.State); what defaults have taken off the bonds, by sec... |
| 2501 | `private java.util.Map<String, Double> bondWrittenOff` |  |
| 2502 | `private double householdBondRatio` |  |
| 2503 | `private java.util.Map<String, java.util.Map<String, Double>> householdBondsByCell` |  |
| 2521 | `private double buybackToHouseholdsUnsettled` | What a buyback between two presses paid the households and a dollar bond's holders and the next month has not yet declared (0.7.1) - Game.getBuybackUnsettled() less the central bank's share, which rides in its own array. |
| 2522 | `private double buybackAbroadUnsettled` |  |
| 2545 | `private double rememberedCommute` | The commute the city REMEMBERS, which decides how many of its car owners get on a tram - see InfrastructureManager.noteCongestion(). |
| 2551 | `private double carsPerHousehold` | Cars per household, as the road read it. |
| 2565 | `private double transitBill` | The month's transit bill as advanceDemographics() 6d struck it (0.7.49): the buses' and trams' wages and upkeep. |
| 2578 | `private double captiveShare` | ...and the commute as 6d struck it (0.7.49): the share of the working cells' workers with no car of their own, and a journey's fuel in the month's money. |
| 2592 | `private double[] householdFuel` | ...and the drivers' fuel as 6d drew it (0.7.62, batch K): the bill, the part of it imported and the litres - a draw off the refiners' shelf is a month passing and cannot be run again by a load. |
| 2602 | `private double[] homeFuelSale` | ...and the homes' lamp oil and coal as 6d struck them for the households' next bill (R0e): {homes, litres, tonnes, bill, cost, imported} (HomeFuel.heldSale()) - a sale off the refiners' and mines' shelves is a month p... |
| 2615 | `private double[] householdGraduates` | ...and the students who finished a course and wait for the next census to carry their loans to the working families, beside the ones who carried theirs at this month's (0.7.63; HouseholdBalance.graduatesToSave()). |
| 2628 | `private double[] householdFlows` | ...and the month's flows waiting for the next census (HS1, HouseholdBalance.flowsToSave()): the shares of each band who retired, aged on, died and left, which carry their own money at the census before the pool. |
| 2630 | `private double[] householdInvestmentTaxes` | HT1's struck investment-tax transfers and actual assessment counts. |
| 2631 | `private double[] securedHouseholdTaxes, securedForeignTaxes` |  |
| 2632 | `private EstateCustody.State estateCustody` |  |
| 2633 | `private double unbackedCustodyPaper` |  |
| 2654 | `private double householdParkingBilled` | RES4 (REV-RES4): the parking the month's settled cells were billed (HouseholdBalance.getLastParkingBilled()), a figure of the month that no census rebuilds, so a loaded city read none until its next press. |
| 2670 | `private double costOfLiving` | How far wages have chased the cost of living. |
| 2684 | `private double bankTaxCharged` | The tax the city actually took off the bank this month. |
| 2710 | `private double rentWeightStudio` | The studio half of that weight, added 2026-09-09 with the segment split. |
| 2743 | `private double[] cohorts` | The demographics. |
| 2767 | `private String[] bandNames` | THE AGE BANDS THIS WHOLE SAVE WAS WRITTEN WITH (2026-09-15). |
| 2769 | `private double[] families` |  |
| 2770 | `private double[] migration` |  |
| 2780 | `private double[] unemployment` | The people out of work: the EI claims by the month they began, who is past EI, who has been evicted, and the month the flows were struck against (2026-09-11). |
| 2789 | `private double[] sickness` | Who has been sick how long: five rings of thirteen monthly shares, the last month's deaths from sickness by band, the recovery and whether the ring has been seeded (2026-09-11). |
| 2792 | `private double[] sicknessAcute` | Acute influenza shares by saved age band, beside the mortality ring (R0h); null means none. |
| 2802 | `private double[] crime` | Crime and the prisons (2026-09-11): six monthly cohorts of prisoners, the month as it was struck - the rate next month's migration reads, the killings next month's pyramid reads - and the running totals. |
| 2815 | `private double[] health` | The month's sickness: the outbreak still decaying, and the rate the sectors were throttled by. |
| 2826 | `private double[] causesOfDeath` | The causes of death of 1900 (R0b; CausesOfDeath.getState()): last month's dead of each of the seven, the dead of each since the city began, the last twelve months' dead of each, one slot to a month, and the people sic... |
| 2839 | `private double[] healthcare` | The health service: plots used, the unburied backlog, and the month's bill. |
| 2842 | `private double[] healthcareAccess` | SZ1: the month's offered care and shares who could pay it; null when the save did not carry access. |
| 2858 | `private double[] labour` | The minimum wage, then the eleven wages the city is actually paying. |
| 2861 | `private double[] populationWageTotals` | The held full-staffing population wage bill by job type, in local money. |
| 2875 | `private double[] wantedPosts` | The posts per wage band the staffing gate refused this month that the labour market prices as if they were offered (LD1; WantedPosts). |
| 2887 | `private double[] skilledWorkforce` | How many skilled workers the city has, by band. |
| 2904 | `private double[] licences` | Who is licensed to practise what, and the schools' running total. |
| 2905 | `private double[] education` |  |
| 2940 | `private String[] shapeNames` | The household shapes this save was written with. |
| 2980 | `private java.util.Map<String, Integer> sectorLossMonths` | The private sector's memory, and the player's own turn. |
| 2981 | `private java.util.Map<String, Integer> sectorOperatingLossMonths` |  |
| 2982 | `private java.util.List<Long> populationTrend` |  |
| 2983 | `private double cityCapitalSpending` |  |
| 2984 | `private double monthlyMaterialImports` |  |
| 2991 | `private double monthlyMaterialImportBill` | The same imports in money, at the price each was charged at - the builders' materials expense and the accounts' import line. |
| 2992 | `private long materialsConsumed` |  |
| 3007 | `private java.util.List<Double> buildersWork` | The work each recent month ordered of the builders, their own depots left out, and what everyone else's sites owed when the last advance ended (OG1; BusinessInvestment, THE WORK THE CITY SENDS THE BUILDERS): what the ... |
| 3008 | `private Double buildersOwedAfterAdvance` |  |
| 3022 | `private Double usedCarPrice` | What a used car went for in the month (PW2; Motoring.getUsedCarPrice()): the households' cars are marked at it in their assets (HouseholdBalance.assets(), Game's car mark), and a loaded city read none until its next m... |
| 3043 | `private double cityMaintenancePaid` | What the treasury paid the builders to keep the city's own buildings up. |
| 3060 | `private java.util.Map<String, String> lastInvestment` | THE INVESTORS' LAST WORD ON EACH SECTOR (0.7.102, Jerus's A22): what the month's investment pass decided for it and why - "Built 2 ...", "Holding: ...", a refusal - as Game.getLastInvestment() reads it, the Sectors sc... |
| 3077 | `private java.util.Map<String, Double> subsidyPaid` | What each protected sector was paid last month. |
| 3088 | `private double[] householdStatement` | The residents' month: twelve scalars and eleven per-tier arrays. |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 12 | 3209 | **type** `public class DataSave implements Cloneable` |  |
| 110 | 1 | `public void setHousingMarket(HousingMarket.State state)` |  |
| 111 | 1 | `public HousingMarket.State getHousingMarket()` |  |
| 114 | 1 | `public void setParking(Parking.State state)` |  |
| 115 | 1 | `public Parking.State getParking()` |  |
| 117 | 1 | `public void setUsedCarTrade(Motoring.UsedTrade state)` |  |
| 118 | 1 | `public Motoring.UsedTrade getUsedCarTrade()` |  |
| 121 | 1 | `public void setNewCarTrade(Motoring.NewTrade state)` |  |
| 122 | 1 | `public Motoring.NewTrade getNewCarTrade()` |  |
| 125 | 1 | `public void setPetrolPrices(Motoring.PetrolPrices state)` |  |
| 126 | 1 | `public Motoring.PetrolPrices getPetrolPrices()` |  |
| 127 | 1 | `public void setHousingInventory(java.util.List<HousingInventory.Holding> holdings)` |  |
| 128 | 1 | `public java.util.List<HousingInventory.Holding> getHousingInventory()` |  |
| 341 | 1 | `public void setSectors(java.util.List<SectorState> s)` |  |
| 342 | 1 | `public java.util.List<SectorState> getSectors()` |  |
| 343 | 1 | `public void setMarkets(java.util.List<Markets.State> m)` |  |
| 344 | 1 | `public java.util.List<Markets.State> getMarkets()` |  |
| 354 | 1 | `public void setOldMetal(OldMetal.State s)` |  |
| 356 | 1 | `public OldMetal.State getOldMetal()` | The old steel as saved (0.7.123), or null on a save from before. |

### land and ore (lines 365-473)

### the shedding warning (lines 474-713)

| line | len | member | says |
|---:|---:|---|---|
| 576 | 3 | `public void setSectorBooks(java.util.List<SectorBooks.SectorMonth> books)` |  |
| 580 | 3 | `public void setSectorBooksBefore(java.util.List<SectorBooks.SectorMonth> books)` |  |
| 584 | 3 | `public java.util.List<SectorBooks.SectorMonth> getSectorBooks()` |  |
| 588 | 3 | `public java.util.List<SectorBooks.SectorMonth> getSectorBooksBefore()` |  |
| 607 | 4 | `public void setSectorDebt(java.util.Map<String, double[][]> now, java.util.Map<String, double[][]> before)` |  |
| 611 | 1 | `public java.util.Map<String, double[][]> getSectorDebt()` |  |
| 612 | 1 | `public java.util.Map<String, double[][]> getSectorDebtBefore()` |  |
| 613 | 1 | `public void setCreditMoved(java.util.Map<String, double[][]> moved)` |  |
| 614 | 1 | `public java.util.Map<String, double[][]> getCreditMoved()` |  |
| 623 | 1 | `public void setSectorStock(java.util.Map<String, java.util.Map<String, double[]>> stock)` |  |
| 624 | 1 | `public java.util.Map<String, java.util.Map<String, double[]>> getSectorStock()` |  |
| 633 | 4 | `public void setSectorShares(java.util.Map<String, double[]> now, java.util.Map<String, double[]> before)` |  |
| 637 | 1 | `public java.util.Map<String, double[]> getSectorShares()` |  |
| 638 | 1 | `public java.util.Map<String, double[]> getSectorSharesBefore()` |  |

### the header (lines 714-1210)

| line | len | member | says |
|---:|---:|---|---|
| 716 | 1 | `public void setSlotName(String name)` |  |
| 719 | 24 | `public void setFounding(Founding f)` | The founding record, whole. |
| 754 | 36 | `public Founding getFounding(double meanInflation)` | The founding record this save carries, handed the world's mean the load has just restored. |
| 792 | 1 | `public Long getWorldSeed()` | The world seed as saved, or null on a save from before 0.7.56 - which getFounding() derives one for. |
| 795 | 1 | `public String getWorldKind()` | The world's kind as saved (0.7.121): "EARTH" on a city founded on the real Earth, null on a generated world's and on every save before 0.7.121. |
| 798 | 1 | `public boolean isOnEarth()` | Whether the save is a city on the real Earth (0.7.121): worldKind EARTH. |
| 801 | 1 | `public Double getEarthLat()` | The Earth's spot as saved, latitude in degrees (0.7.121); null on a generated world. |
| 804 | 1 | `public Double getEarthLon()` | ...its longitude. |
| 807 | 1 | `public String getEarthData()` | The Earth's data the city was drawn from, by identity ("earth-2:<hash>", 0.7.121); null on a generated world. |
| 810 | 1 | `public String getWorldPath()` | The path of the world beyond the city as saved (WN1): "HISTORICAL" or "RANDOM", null on a save from before it. |
| 813 | 1 | `public Long getPathSeed()` | The path's seed as saved (WN1); null on a save from before it. |
| 824 | 5 | `public String earthProblem()` | Why this save's world cannot be read here, or null (0.7.121): a kind this build does not know, or an Earth city whose spot is missing or whose data is not this build's or not here, or (0.7.127) that was saved before i... |
| 831 | 1 | `public String getCityName()` | The city's name as saved, or null on a save from before 0.7.10. |
| 842 | 1 | `public void setTreasuryMonth(double[] state)` |  |
| 843 | 1 | `public double[] getTreasuryMonth()` |  |
| 910 | 4 | `public void setCityPaperUnsettled(double cash, double discount)` |  |
| 914 | 1 | `public double getCityPaperUnsettled()` |  |
| 915 | 1 | `public double getCityDiscountUnsettled()` |  |
| 917 | 7 | `public void setTreasuryJournal(String[] labels, double[] amounts, String[] pendingLabels, double[] pendingAmounts)` |  |
| 924 | 1 | `public String[] getTreasuryJournalLabels()` |  |
| 925 | 1 | `public double[] getTreasuryJournalAmounts()` |  |
| 926 | 1 | `public String[] getTreasuryJournalPendingLabels()` |  |
| 927 | 1 | `public double[] getTreasuryJournalPendingAmounts()` |  |
| 928 | 1 | `public void setTreasuryRaisedPending(double v)` |  |
| 929 | 1 | `public double getTreasuryRaisedPending()` |  |
| 930 | 1 | `public void setRetiredGainPending(double v)` |  |
| 931 | 1 | `public double getRetiredGainPending()` |  |
| 932 | 1 | `public void setInterestBookedByKind(double[] v)` |  |
| 933 | 1 | `public double[] getInterestBookedByKind()` |  |
| 934 | 1 | `public void setCurveBook(double[][] v)` |  |
| 935 | 1 | `public double[][] getCurveBook()` |  |
| 948 | 1 | `public void setGovernmentMonth(double[] state)` |  |
| 949 | 1 | `public double[] getGovernmentMonth()` |  |
| 950 | 1 | `public String getSlotName()` |  |
| 953 | 5 | `public void stamp(String gameVersion, int saveFormat, long savedAt)` | Stamped at save time so a save always says which build wrote it. |
| 959 | 1 | `public String getGameVersion()` |  |
| 960 | 1 | `public int getSaveFormat()` |  |
| 961 | 1 | `public long getSavedAt()` |  |
| 963 | 1 | `public void setHouseholdSavings(double value)` |  |
| 964 | 1 | `public double getHouseholdSavings()` |  |
| 966 | 1 | `public void setLandOwned(double sqFt)` |  |
| 967 | 1 | `public void setLandAllocatedSqFt(double sqFt)` |  |
| 968 | 1 | `public void setLandFootprintSqFt(double sqFt)` |  |
| 969 | 1 | `public void setLandBlocksPurchased(int blocks)` |  |
| 970 | 1 | `public void setLandPricePerSqFt(double price)` |  |
| 972 | 4 | `public void setLandWorks(double worksSqFt, double preparedSqFt)` | The works' ground and the foothill prepared (ET2): LandManager.getWorksSqFt() and getPreparedSqFt(). |
| 977 | 1 | `public void setLandRuns(double runsSqFt)` | The runs' ground (ET4): LandManager.getRunsSqFt(). |
| 979 | 1 | `public double getLandOwned()` |  |
| 980 | 1 | `public Double getLandAllocatedSqFt()` |  |
| 981 | 1 | `public Double getLandFootprintSqFt()` |  |
| 982 | 1 | `public int getLandBlocksPurchased()` |  |
| 983 | 1 | `public double getLandPricePerSqFt()` |  |
| 985 | 1 | `public Double getLandWorksSqFt()` | The works' ground as saved (ET2), or null on a save without it: read from the standing buildings. |
| 987 | 1 | `public Double getLandPreparedSqFt()` | The foothill prepared as saved (ET2), or null on a save without it. |
| 989 | 1 | `public Double getLandRunsSqFt()` | The runs' ground as saved (ET4), or null on a save without it: read from the standing highways and railway lines. |
| 991 | 1 | `public void setIncomeTaxRate(double rate)` |  |
| 992 | 1 | `public void setPropertyTaxRate(double rate)` |  |
| 994 | 1 | `public double getIncomeTaxRate()` |  |
| 995 | 1 | `public double getPropertyTaxRate()` |  |
| 997 | 3 | `public void setUnderConstruction(int[] underConstruction)` |  |
| 1002 | 3 | `public void setCash(double money)` | setters |
| 1006 | 3 | `public void setMonth(int month)` |  |
| 1010 | 3 | `public void setBuildingNum(int i)` |  |
| 1014 | 6 | `public void setBuildingQuantity(int index, long quantity)` |  |
| 1028 | 3 | `public void setDebt(List<Debt> debts)` |  |
| 1032 | 3 | `public void setProgress(double[] progress)` |  |
| 1036 | 3 | `public void setConstructionMaterials(long constructionMaterials)` |  |
| 1040 | 3 | `public void setPopulation(long population)` |  |
| 1043 | 3 | `public void setReports(boolean reports)` |  |
| 1056 | 4 | `public void setNotices(java.util.List<Notice> notices)` | The city's inbox. |
| 1062 | 4 | `public void setAlerts(java.util.List<Alerts.Standing> alerts, int taken)` | The alert row's standings and the month they were taken (UX3): copies, as the notices are, since a dismissal changes a live one. |
| 1068 | 3 | `public void setAlertStories(java.util.List<Inbox.AlertStory> stories)` | The alerts' stories (UX3): copies, for the same reason. |
| 1071 | 3 | `public void setGraphs(boolean graphs)` |  |
| 1075 | 4 | `public void setRecording(String id, boolean on)` | The recording's id (null: never recorded) and whether "Record this city" is on (TR1; see the field). |
| 1112 | 28 | `public GameFiles.Result saveGame(GameFiles files, int slot)` | Writes the save, and refuses to take the game down with it if it cannot. |
| 1159 | 10 | `public DataSave snapshot()` | A copy of this save for the writer thread (UP1, 2026-10-22): the object itself, shallow, plus a copy of every array or list DataSave mutates in place. |
| 1178 | 25 | `String describeUnwritable()` | Names the field that broke, if it can find it. |
| 1204 | 4 | `private void append(StringBuilder sb, String name, double value)` |  |

### construction, by id (lines 1211-1565)

| line | len | member | says |
|---:|---:|---|---|
| 1224 | 1 | `public void setStackOrder(int[] templateIds)` |  |
| 1225 | 1 | `public int[] getStackOrder()` |  |
| 1227 | 6 | `public void setConstructionById(long[] underConstruction, double[] progress, double[] materialsOwed, double[] contractValue)` |  |
| 1242 | 3 | `public void setAbroadOwedById(java.util.Map<Integer, Double> byId)` |  |
| 1247 | 1 | `public java.util.Map<Integer, Double> getAbroadOwedById()` | The points by template id, empty for a save with none abroad, null for a save from before the key. |
| 1256 | 3 | `public void setAbroadClaimById(java.util.Map<Integer, Double> byId)` |  |
| 1261 | 1 | `public java.util.Map<Integer, Double> getAbroadClaimById()` | The claims by template id, empty for a save with none abroad, null for a save from before the key. |
| 1270 | 3 | `public void setUnfittedById(java.util.Map<Integer, java.util.Map<String, Long>> byId)` |  |
| 1275 | 3 | `public java.util.Map<Integer, java.util.Map<String, Long>> getUnfittedById()` | The unfitted counts the save carries by template id, or an empty map for a save with none (every building fitted). |
| 1287 | 3 | `public void setLotsById(java.util.Map<Integer, java.util.List<BuildingsStacks.Lot>> byId)` |  |
| 1292 | 3 | `public java.util.Map<Integer, java.util.List<BuildingsStacks.Lot>> getLotsById()` | The lots the save carries by template id, or an empty map for a save with none (every building on site loose). |
| 1307 | 3 | `public void setLicenceFees(java.util.Map<Integer, Double> byId)` |  |
| 1311 | 3 | `public java.util.Map<Integer, Double> getLicenceFees()` |  |
| 1321 | 1 | `public double getPublicIpPending()` |  |
| 1323 | 1 | `public void setPublicIpPending(double amount)` | Stores the amount owed, null (no key in the file) for 0, a figure not finite or below 0 (R2c-P). |
| 1324 | 1 | `public double getPublicIpPaid()` |  |
| 1326 | 1 | `public void setPublicIpPaid(double amount)` | Stores the amount last paid, null (no key in the file) for 0, a figure not finite or below 0 (R2c-P). |
| 1328 | 3 | `public void setRecipeChoices(java.util.Map<Integer, java.util.List<String>> byId)` |  |
| 1333 | 3 | `public java.util.Map<Integer, java.util.List<String>> getRecipeChoices()` | The recipe choices the save carries by template id, or an empty map for a save with none (every building on its default). |
| 1347 | 4 | `public void setHomePay(double[] months, int month)` | Stores the walk's months and the month of the newest; null (no key in the file) with none. |
| 1353 | 1 | `public double[] getHomePayIndices()` | The walk's saved months, oldest first, or null for a save with none. |
| 1356 | 1 | `public int getHomePayMonth()` | The game month of the newest of getHomePayIndices(), 0 for a save with none. |
| 1365 | 3 | `public void setFittings(java.util.List<Fittings.Job> jobs)` | The jobs to write: a list of the caller's own copies (Fittings.view()), or none. |
| 1370 | 1 | `public java.util.List<Fittings.Job> getFittings()` | The fittings the save carries, or null for a save with none. |
| 1380 | 22 | **type** `public static final class ResearchRecord` | The city's research (R3; Research): the grants by field name, the posts the month struck by field name, the work piled by code and the discoveries found here by code with the month each was found, in the order found. |
| 1410 | 3 | `public void setResearch(Research r, double payroll, double costs)` | The research to write with the month's bill (EconomyManager.getResearchPayroll(), getResearchCosts()), or none: a city that has no grant, post, pile or find and no researcher this month writes no key. |
| 1415 | 25 | `public void setResearch(Research r, double payroll, double costs, double prizePaid)` | ...and with the prize the treasury paid the labs that month (R4), after the prize dials, the pots, the labs' piles, the city's shares and the idle counts, which Research gives. |
| 1442 | 1 | `public ResearchRecord getResearch()` | The research the save carries, or null for a save with none. |
| 1445 | 1 | `public boolean hasContractsById()` | False on a save that kept one order book for the whole city. |
| 1447 | 1 | `public void setContractRecords(java.util.List<BuildingManager.ContractRecord> records)` |  |
| 1449 | 1 | `public java.util.List<BuildingManager.ContractRecord> getContractRecords()` | Null on a save from before 0.7.19. |
| 1451 | 1 | `public void setFoundingEndowments(long endowments)` |  |
| 1453 | 1 | `public long getFoundingEndowments()` | The founding endowments as saved, or 1 on a save without the figure (FW9). |
| 1456 | 1 | `public void setConstructionControl(ConstructionControl.State state)` | UP1: a copy - toState() is the control's own live state. |
| 1458 | 1 | `public ConstructionControl.State getConstructionControl()` | Null on a save from before 0.7.22 (format 27 and older). |
| 1460 | 1 | `public void setDecisionLog(java.util.List<DecisionLog.Entry> log)` |  |
| 1462 | 1 | `public java.util.List<DecisionLog.Entry> getDecisionLog()` | Null on a save from before 0.7.23 (format 28 and older). |
| 1464 | 1 | `public void setAutoBuild(AutoBuilder.State state)` |  |
| 1466 | 1 | `public AutoBuilder.State getAutoBuild()` | Null on a save from before 0.7.73. |
| 1468 | 1 | `public void setReserve(StrategicReserve.State state)` |  |
| 1470 | 1 | `public StrategicReserve.State getReserve()` | Null on a save from before 0.7.85. |
| 1472 | 1 | `public void setPowerBooks(UtilitiesHandler.PowerState state)` |  |
| 1474 | 1 | `public UtilitiesHandler.PowerState getPowerBooks()` | Null on a save from before PW1: the founding book. |
| 1476 | 1 | `public void setZoning(Zoning.State state)` |  |
| 1478 | 1 | `public Zoning.State getZoning()` | Null on a save from before 0.7.107, or with nothing zoned, no law and no forest cleared. |
| 1480 | 1 | `public void setLandmasses(Landmasses.State state)` |  |
| 1482 | 1 | `public Landmasses.State getLandmasses()` |  |
| 1484 | 1 | `public void setBridges(Bridges.State state)` |  |
| 1487 | 1 | `public Bridges.State getBridges()` | Null on a save from before ET6, and for a city with no bridge. |
| 1490 | 6 | `public void setWorldMarket(Integer year, double[] prices, double[] scales)` | The world market's solved year and state (WN3), copied: all three or none. |
| 1498 | 1 | `public Integer getWorldYear()` | The year the saved world last solved, or null on a save with no world market (older, or no world file). |
| 1501 | 1 | `public double[] getWorldPrices()` | The saved mill prices, good-major; null with no market. |
| 1504 | 1 | `public double[] getWorldScales()` | The saved supply scales; null with no market. |
| 1507 | 1 | `public void setWorldMoneys(double[] state)` | The world's moneys' state (WN4), copied; null for none. |
| 1510 | 1 | `public double[] getWorldMoneys()` | The saved world moneys (WorldMoneys.toSaveArray()); null on a save with none (older, or no world file). |
| 1513 | 1 | `public void setPolicyRates(double[] state)` | The eight central banks' policy rates' state (XR4), copied; null for none. |
| 1516 | 1 | `public double[] getPolicyRates()` | The saved policy rates (PolicyRates.toSaveArray()); null on a save with none (older, or no world file). |
| 1519 | 1 | `public void setPartnerTrade(PartnerTrade.State state)` | The city's trade by partner (WN3), the producer's fresh state. |
| 1522 | 1 | `public PartnerTrade.State getPartnerTrade()` | Null on a save with no world market. |
| 1524 | 1 | `public void setPortMonth(Ports.State state)` |  |
| 1526 | 1 | `public Ports.State getPortMonth()` | Null on a save from before 0.7.86. |
| 1529 | 3 | `public boolean hasConstructionById()` | False for a save written before the format changed. |
| 1533 | 3 | `public int getConstructionByIdLength()` |  |
| 1537 | 6 | `public long getUnderConstructionById(int templateId)` |  |
| 1544 | 6 | `public double getConstructionProgressById(int templateId)` |  |
| 1551 | 6 | `public double getContractValueById(int templateId)` |  |
| 1559 | 6 | `public double getMaterialsOwedById(int templateId)` | Zero on a save that has no record: its orders drew their material the day they were placed. |

### charged, not derived (lines 1566-1688)

| line | len | member | says |
|---:|---:|---|---|
| 1568 | 1 | `public void setPropertyTaxCharged(double value)` |  |
| 1569 | 1 | `public double getPropertyTaxCharged()` |  |
| 1571 | 1 | `public void setCityInterestAccrued(double value)` |  |
| 1572 | 1 | `public double getCityInterestAccrued()` |  |
| 1574 | 1 | `public void setCityForeignInterest(double value)` |  |
| 1575 | 1 | `public double getCityForeignInterest()` |  |
| 1577 | 1 | `public void setWorkforce(long workforce)` |  |
| 1580 | 1 | `public long getWorkforce()` | -1 when the save predates this field. |
| 1583 | 16 | `public void setCityLand(double[] centre, double[][] centreRects, double[][] holdings, double[][] partFields, double[][] convert...` | The city's land on the world, whole (0.7.57; on the block grid since 0.7.67, format 32): see land and ore above. |
| 1605 | 5 | `public void setCityLandRelief(double[] centre, double[][] holdings, double[][] offers)` | The city's ground by relief and shallow sea (ET1): the centre's, a row for each purchase and a row for each offer standing, each CityLand.RELIEF_AREAS figures in km2 (CityLand.centreReliefState(), holdingsReliefState(... |
| 1612 | 3 | `public void setLandOffersSellers(double[][] offers)` | Who sells each offer standing (WN5; LandMarket.getOffersSellersState()), a row for each of landOffers; null for none. |
| 1617 | 4 | `public void setLandBought(double[] km2, double[] usd)` | What the city has bought from each nation, in km2 and in thousands of US dollars (WN5; Game.getLandBoughtKm2()): a figure for each nation of the world file and index 0 for the purchases with no seller named; null for ... |
| 1623 | 1 | `public double[] getLandCentre()` | The centre's record: 24 wide in format 32, 25 (with a half-side) in format 31. |
| 1625 | 1 | `public double[][] getLandCentreRects()` | The centre's blocks (format 32). |
| 1627 | 1 | `public double[][] getLandHoldings()` | The purchases since, 31 wide (format 32). |
| 1629 | 1 | `public double[][] getLandPartFields()` | The fields held in part (format 32), or null. |
| 1631 | 1 | `public double[][] getLandConverted()` | A converted city's purchase history (format 32), or null. |
| 1633 | 1 | `public double[] getLandLanes()` | A format-31 save's lanes: read only to convert. |
| 1635 | 1 | `public double[][] getLandPurchases()` | A format-31 save's purchases, 28 wide: read only to convert. |
| 1636 | 1 | `public double[][] getLandOffers()` |  |
| 1638 | 1 | `public double[] getLandCentreRelief()` | The centre's dry ground by relief and shallow sea as saved (ET1), or null on a save from before: all flat. |
| 1640 | 1 | `public double[][] getLandHoldingsRelief()` | The purchases' relief, a row each in landHoldings' order, or null: all flat. |
| 1642 | 1 | `public double[][] getLandOffersRelief()` | The offers' relief, a row each in landOffers' order, or null: all flat. |
| 1644 | 1 | `public double[][] getLandOffersSellers()` | The offers' sellers, a row each in landOffers' order, or null: every offer the host's whole (WN5). |
| 1646 | 1 | `public double[] getLandBoughtKm2()` | The km2 bought from each nation (index 0: no seller named), or null for nothing bought (WN5). |
| 1648 | 1 | `public double[] getLandBoughtUsd()` | ...and the thousands of US dollars paid. |
| 1650 | 1 | `public int getNextOfferId()` | The next offer's id, 1 on a save that has none. |
| 1651 | 1 | `public double[] getDepletion()` |  |
| 1653 | 1 | `public void setOilDepletionAtSea(double tonnes)` |  |
| 1654 | 1 | `public void setDepletionByType(double[][] byType)` |  |
| 1656 | 1 | `public double[][] getDepletionByType()` | E by type as saved (0.7.110), a row per resource or null for the walk's reading; null on a save that carries none. |
| 1658 | 1 | `public Double getOilDepletionAtSea()` | The offshore pool's E as saved (0.7.93), or null on a save from before the two pools. |
| 1660 | 1 | `public void setLandOldWorldHoldings(int holdings)` |  |
| 1662 | 1 | `public Integer getLandOldWorldHoldings()` | How many holdings hold the old world's fields, as saved (0.7.99), or null on a save from before. |
| 1663 | 1 | `public double[] getWorldTotals()` |  |
| 1665 | 1 | `public Double getWorldSeaTheta()` | The world's sea level as stored, or null on a save from before 0.7.57. |
| 1667 | 1 | `public void setFreshRights(double units)` |  |
| 1669 | 1 | `public Double getFreshRights()` | The water rights as saved, or null on a save from before 0.7.59. |
| 1671 | 1 | `public void setWaterSettled(double[] state)` |  |
| 1673 | 1 | `public double[] getWaterSettled()` | The city's water as its last month settled it, or null on a save from before SW2. |
| 1675 | 1 | `public void setMapStamp(Long stamp)` |  |
| 1677 | 1 | `public Long getMapStamp()` | The city map's sidecar stamp, or null when the city had no map (or the save is from before 0.7.60). |
| 1680 | 1 | `public double[] getLandListing()` | An older save's nine parcels, read by nothing since 0.7.57 but kept to say what the save carried. |
| 1681 | 1 | `public void setLandMarketPrices(double[] state)` |  |
| 1682 | 1 | `public double[] getLandMarketPrices()` |  |
| 1684 | 1 | `public int getIronDeposits()` | An older save's pool of iron sites, 0 when it carries none: kept only as an obsolete save key. |
| 1686 | 1 | `public double getIronReserveTonnes()` | ...and its tonnes. |

### policy (lines 1689-3220)

| line | len | member | says |
|---:|---:|---|---|
| 1766 | 1 | `public void setBankRules(double[] state)` |  |
| 1767 | 1 | `public double[] getBankRules()` |  |
| 1768 | 1 | `public void setBankFunding(double[] state)` |  |
| 1769 | 1 | `public double[] getBankFunding()` |  |
| 1795 | 1 | `public void setSubsidisedSectors(java.util.List<String> keys)` |  |
| 1796 | 1 | `public java.util.List<String> getSubsidisedSectors()` |  |
| 1797 | 1 | `public void setSalesTax(SalesTaxLedger.State state)` |  |
| 1798 | 1 | `public SalesTaxLedger.State getSalesTax()` |  |
| 1799 | 1 | `public void setSectorOffsets(java.util.List<TaxPolicy.SectorOffsets> o)` |  |
| 1800 | 1 | `public java.util.List<TaxPolicy.SectorOffsets> getSectorOffsets()` |  |
| 1802 | 1 | `public void setTaxPolicyState(double[] state)` |  |
| 1803 | 1 | `public double[] getTaxPolicyState()` |  |
| 1805 | 1 | `public void setHouseholdBalance(double[] state)` |  |
| 1806 | 1 | `public double[] getHouseholdBalance()` |  |
| 1808 | 4 | `public void setHouseholdCells(String[] keys, double[] state)` |  |
| 1812 | 1 | `public String[] getHouseholdCellKeys()` |  |
| 1813 | 1 | `public double[] getHouseholdCells()` |  |
| 1815 | 1 | `public void setHungerMeasured(Double people)` |  |
| 1816 | 1 | `public Double getHungerMeasured()` |  |
| 1818 | 1 | `public void setOwnerFamilies(java.util.Map<String, Integer> line)` |  |
| 1819 | 1 | `public java.util.Map<String, Integer> getOwnerFamilies()` |  |
| 1820 | 1 | `public void setOwnerAdults(double adults)` |  |
| 1821 | 1 | `public double getOwnerAdults()` |  |
| 1823 | 1 | `public void setBankCash(double cash)` |  |
| 1824 | 1 | `public double getBankCash()` |  |
| 1826 | 1 | `public void setBankSecurities(Double value)` |  |
| 1827 | 1 | `public Double getBankSecurities()` |  |
| 1839 | 4 | `public void setBankDeposits(double household, double sector)` |  |
| 1843 | 1 | `public Double getBankHouseholdDeposits()` |  |
| 1844 | 1 | `public Double getBankSectorDeposits()` |  |
| 1857 | 1 | `public void setBankBranchesCapitalised(double n)` |  |
| 1858 | 1 | `public double getBankBranchesCapitalised()` |  |
| 1869 | 1 | `public void setBankProfitLastMonth(double v)` |  |
| 1870 | 1 | `public double getBankProfitLastMonth()` |  |
| 1874 | 1 | `public void setBankDepositRate(double v)` |  |
| 1875 | 1 | `public double getBankDepositRate()` |  |
| 1894 | 1 | `public void setForeignAccounts(double[] state)` |  |
| 1895 | 1 | `public double[] getForeignAccounts()` |  |
| 1900 | 1 | `public void setRateHistory(double[] ring)` |  |
| 1901 | 1 | `public double[] getRateHistory()` |  |
| 1913 | 1 | `public void setCentralBank(double[] state)` |  |
| 1914 | 1 | `public double[] getCentralBank()` |  |
| 1925 | 4 | `public void setTreasuryArrears(String[] keys, double[] amounts)` |  |
| 1929 | 1 | `public String[] getTreasuryArrearsKeys()` |  |
| 1930 | 1 | `public double[] getTreasuryArrearsAmounts()` |  |
| 1942 | 1 | `public void setForeignStanding(double[] state)` |  |
| 1943 | 1 | `public double[] getForeignStanding()` |  |
| 1954 | 1 | `public void setCapitalFlows(double[] state)` |  |
| 1955 | 1 | `public double[] getCapitalFlows()` |  |
| 1960 | 1 | `public void setCapitalFlowsStopReason(String reason)` |  |
| 1961 | 1 | `public String getCapitalFlowsStopReason()` |  |
| 1971 | 1 | `public void setOutwardInvestment(double[] state)` |  |
| 1972 | 1 | `public double[] getOutwardInvestment()` |  |
| 1983 | 1 | `public void setEquity(String[] keys, double[] state)` |  |
| 1984 | 1 | `public String[] getEquityKeys()` |  |
| 1985 | 1 | `public double[] getEquity()` |  |
| 1989 | 1 | `public void setExchange(double[] state)` |  |
| 1990 | 1 | `public double[] getExchange()` |  |
| 1995 | 1 | `public void setExchangeState(Exchange.State state)` | UP1: a copy - toState() lists the exchange's own books. |
| 1996 | 1 | `public Exchange.State getExchangeState()` |  |
| 2014 | 1 | `public void setBankSolvency(double[] state)` |  |
| 2015 | 1 | `public double[] getBankSolvency()` |  |
| 2033 | 1 | `public void setHousingOccupancy(double[] state)` |  |
| 2034 | 1 | `public double[] getHousingOccupancy()` |  |
| 2050 | 1 | `public void setBankLastMonth(double[] state)` |  |
| 2051 | 1 | `public double[] getBankLastMonth()` |  |
| 2062 | 1 | `public void setBankPricingHistory(double[] state)` |  |
| 2063 | 1 | `public double[] getBankPricingHistory()` |  |
| 2074 | 1 | `public void setBankLateProfit(double value)` |  |
| 2075 | 1 | `public double getBankLateProfit()` |  |
| 2089 | 1 | `public void setBankAllowance(java.util.Map<String, double[]> state)` |  |
| 2090 | 1 | `public java.util.Map<String, double[]> getBankAllowance()` |  |
| 2101 | 1 | `public void setBankCapitalRecord(double[] state)` |  |
| 2102 | 1 | `public double[] getBankCapitalRecord()` |  |
| 2114 | 1 | `public void setBankMonthLines(double[] state)` |  |
| 2115 | 1 | `public double[] getBankMonthLines()` |  |
| 2116 | 1 | `public void setBankHeldBooks(Bank.HeldBooks state)` |  |
| 2117 | 1 | `public Bank.HeldBooks getBankHeldBooks()` |  |
| 2128 | 1 | `public void setBankStatementYear(double[] state)` |  |
| 2129 | 1 | `public double[] getBankStatementYear()` |  |
| 2141 | 1 | `public void setBankSheetYear(double[] state)` |  |
| 2142 | 1 | `public double[] getBankSheetYear()` |  |
| 2154 | 1 | `public void setBankPaidInOpening(Double value)` |  |
| 2155 | 1 | `public Double getBankPaidInOpening()` |  |
| 2156 | 1 | `public void setBankRetainedOpening(Double value)` |  |
| 2157 | 1 | `public Double getBankRetainedOpening()` |  |
| 2168 | 5 | `public void setBankPreferred(java.util.List<Bank.Preferred> blocks, double[] record)` |  |
| 2173 | 1 | `public java.util.List<Bank.Preferred> getBankPreferred()` |  |
| 2174 | 1 | `public double[] getBankPreferredRecord()` |  |
| 2186 | 1 | `public void setFund(TreasuryFund.State state)` | UP1: a copy - toState() lists the fund's own resolutions and orders. |
| 2187 | 1 | `public TreasuryFund.State getFund()` |  |
| 2192 | 1 | `public void setDebtMarket(double[] market)` |  |
| 2193 | 1 | `public double[] getDebtMarket()` |  |
| 2198 | 1 | `public void setAuctionTally(double[] tally)` |  |
| 2199 | 1 | `public double[] getAuctionTally()` |  |
| 2210 | 1 | `public void setPriceIndex(double[] state)` |  |
| 2211 | 1 | `public double[] getPriceIndex()` |  |
| 2224 | 1 | `public void setExpectations(double[] state)` |  |
| 2225 | 1 | `public double[] getExpectations()` |  |
| 2237 | 1 | `public void setWorldEconomy(double[] state)` |  |
| 2238 | 1 | `public double[] getWorldEconomy()` |  |
| 2253 | 1 | `public void setTradedExchangeRate(double rate)` |  |
| 2254 | 1 | `public double getTradedExchangeRate()` |  |
| 2264 | 1 | `public void setStruckRate(double rate)` |  |
| 2265 | 1 | `public double getStruckRate()` |  |
| 2279 | 1 | `public void setDenomination(double[] state)` |  |
| 2280 | 1 | `public double[] getDenomination()` |  |
| 2294 | 1 | `public void setPolicyRate(double rate)` |  |
| 2296 | 1 | `public Double getPolicyRate()` | The rate as saved, or null on a save that did not carry one. |
| 2305 | 1 | `public void setPolicyAutopilot(boolean on)` |  |
| 2306 | 1 | `public boolean getPolicyAutopilot()` |  |
| 2315 | 1 | `public void setPolicyRuleShadow(double shadow)` |  |
| 2316 | 1 | `public Double getPolicyRuleShadow()` |  |
| 2324 | 1 | `public void setPolicyAim(String name)` |  |
| 2325 | 6 | `public DebtManager.Aim getPolicyAim()` |  |
| 2338 | 1 | `public void setPegSpread(double spread)` |  |
| 2339 | 1 | `public double getPegSpread()` |  |
| 2352 | 1 | `public void setRolloverMode(String mode)` |  |
| 2354 | 5 | `public Rollover.Mode getRolloverMode()` | The setting as saved; MANUAL for an older save or a name this build does not know. |
| 2359 | 1 | `public void setRolloverLedger(double[] ledger)` |  |
| 2360 | 1 | `public double[] getRolloverLedger()` |  |
| 2361 | 1 | `public void setRolloverRecord(double[] record)` |  |
| 2362 | 1 | `public double[] getRolloverRecord()` |  |
| 2373 | 5 | `public void setRolloverCap(Auction.Cap cap)` |  |
| 2378 | 3 | `public Auction.Cap getRolloverCap()` |  |
| 2390 | 1 | `public void setLandPaidFromVault(boolean fromVault)` |  |
| 2391 | 1 | `public boolean getLandPaidFromVault()` |  |
| 2403 | 5 | `public void setLandMonth(double paid, double[] abroad)` |  |
| 2408 | 1 | `public double getLandPaidSinceThePress()` |  |
| 2409 | 1 | `public double[] getLandAbroadSinceThePress()` |  |
| 2421 | 1 | `public void setInflationTarget(double target)` |  |
| 2423 | 1 | `public Double getInflationTarget()` | The target as saved, or null on a save from before the dial. |
| 2433 | 1 | `public void setPolicyStrictness(String name)` |  |
| 2435 | 1 | `public DebtManager.Strictness getPolicyStrictness()` | The strictness as saved; STANDARD for an older save or a name this build does not know. |
| 2446 | 1 | `public void setQeTargetShare(double share)` |  |
| 2447 | 1 | `public double getQeTargetShare()` |  |
| 2456 | 1 | `public void setHoldingsRules(double[] state)` |  |
| 2457 | 1 | `public double[] getHoldingsRules()` |  |
| 2470 | 1 | `public void setAdvancesCeilingMonths(double months)` |  |
| 2472 | 1 | `public Double getAdvancesCeilingMonths()` | The ceiling as saved, or null on a save from before the dial. |
| 2483 | 1 | `public void setHouseholdPaperRatio(double ratio)` |  |
| 2484 | 1 | `public double getHouseholdPaperRatio()` |  |
| 2506 | 1 | `public void setBondMarket(BondMarket.State state)` | UP1: a copy - toState() lists the market's own bonds and books. |
| 2507 | 1 | `public BondMarket.State getBondMarket()` |  |
| 2508 | 1 | `public void setBondWrittenOff(java.util.Map<String, Double> totals)` |  |
| 2509 | 1 | `public java.util.Map<String, Double> getBondWrittenOff()` |  |
| 2510 | 1 | `public void setHouseholdBondRatio(double ratio)` |  |
| 2511 | 1 | `public double getHouseholdBondRatio()` |  |
| 2512 | 1 | `public void setHouseholdBondsByCell(java.util.Map<String, java.util.Map<String, Double>> byCell)` |  |
| 2513 | 1 | `public java.util.Map<String, java.util.Map<String, Double>> getHouseholdBondsByCell()` |  |
| 2524 | 4 | `public void setBuybackUnsettled(double households, double abroad)` |  |
| 2528 | 1 | `public double getBuybackToHouseholdsUnsettled()` |  |
| 2529 | 1 | `public double getBuybackAbroadUnsettled()` |  |
| 2553 | 1 | `public void setCarsPerHousehold(double v)` |  |
| 2554 | 1 | `public double getCarsPerHousehold()` |  |
| 2567 | 1 | `public void setTransitBill(double v)` |  |
| 2568 | 1 | `public double getTransitBill()` |  |
| 2580 | 1 | `public void setCaptiveShare(double v)` |  |
| 2581 | 1 | `public double getCaptiveShare()` |  |
| 2582 | 1 | `public void setFuelPerJourney(double v)` |  |
| 2583 | 1 | `public double getFuelPerJourney()` |  |
| 2594 | 1 | `public void setHouseholdFuel(double[] v)` |  |
| 2595 | 1 | `public double[] getHouseholdFuel()` |  |
| 2604 | 1 | `public void setHomeFuelSale(double[] v)` |  |
| 2605 | 1 | `public double[] getHomeFuelSale()` |  |
| 2617 | 1 | `public void setHouseholdGraduates(double[] v)` |  |
| 2618 | 1 | `public double[] getHouseholdGraduates()` |  |
| 2634 | 1 | `public void setEstateCustody(EstateCustody.State state)` |  |
| 2635 | 1 | `public EstateCustody.State getEstateCustody()` |  |
| 2636 | 1 | `public void setUnbackedCustodyPaper(double face)` |  |
| 2637 | 1 | `public double getUnbackedCustodyPaper()` |  |
| 2638 | 1 | `public void setSecuredHouseholdTaxes(double[] state)` |  |
| 2639 | 1 | `public double[] getSecuredHouseholdTaxes()` |  |
| 2640 | 1 | `public void setSecuredForeignTaxes(double[] state)` |  |
| 2641 | 1 | `public double[] getSecuredForeignTaxes()` |  |
| 2642 | 1 | `public void setHouseholdInvestmentTaxes(double[] state)` |  |
| 2643 | 1 | `public double[] getHouseholdInvestmentTaxes()` |  |
| 2646 | 1 | `public void setHouseholdFlows(double[] v)` |  |
| 2647 | 1 | `public double[] getHouseholdFlows()` |  |
| 2655 | 1 | `public void setHouseholdParkingBilled(double v)` |  |
| 2656 | 1 | `public double getHouseholdParkingBilled()` |  |
| 2658 | 1 | `public void setRememberedCommute(double v)` |  |
| 2659 | 3 | `public double getRememberedCommute()` |  |
| 2672 | 1 | `public void setCostOfLiving(double v)` |  |
| 2673 | 1 | `public double getCostOfLiving()` |  |
| 2686 | 1 | `public void setBankTaxCharged(double v)` |  |
| 2687 | 1 | `public double getBankTaxCharged()` |  |
| 2691 | 1 | `public void setRentWeight(double weight)` | What the landlords billed this month - see FamilyModel.setRentWeight(). |
| 2692 | 1 | `public double getRentWeight()` |  |
| 2712 | 1 | `public void setRentWeightStudio(double weight)` |  |
| 2713 | 1 | `public double getRentWeightStudio()` |  |
| 2715 | 4 | `public void setConstructionShedding(int month, double points)` |  |
| 2719 | 1 | `public int getConstructionShedMonth()` |  |
| 2720 | 1 | `public double getConstructionShedPoints()` |  |
| 2722 | 3 | `public void setDemolitions(java.util.List<DemolitionLog.Entry> entries)` |  |
| 2725 | 1 | `public java.util.List<DemolitionLog.Entry> getDemolitions()` |  |
| 2908 | 1 | `public void setLicences(double[] a)` | UP1: a copy, not the live head counts - PopulationManager hands out its own arrays. |
| 2909 | 1 | `public double[] getLicences()` |  |
| 2910 | 1 | `public void setEducation(double[] a)` |  |
| 2911 | 1 | `public double[] getEducation()` |  |
| 2913 | 1 | `public void setLabour(double[] a)` |  |
| 2914 | 1 | `public double[] getLabour()` |  |
| 2915 | 1 | `public void setPopulationWageTotals(double[] a)` |  |
| 2916 | 1 | `public double[] getPopulationWageTotals()` |  |
| 2917 | 1 | `public void setWantedPosts(double[] a)` |  |
| 2918 | 1 | `public double[] getWantedPosts()` |  |
| 2920 | 1 | `public void setSkilledWorkforce(double[] a)` | UP1: a copy, not the live head counts. |
| 2921 | 1 | `public double[] getSkilledWorkforce()` |  |
| 2923 | 1 | `public void setCohorts(double[] a)` |  |
| 2924 | 1 | `public double[] getCohorts()` |  |
| 2927 | 1 | `public void setBandNames(String[] names)` |  |
| 2929 | 1 | `public String[] getBandNames()` | Null on a save from before the names travelled: read it as LEGACY_BANDS. |
| 2943 | 1 | `public void setShapeNames(String[] names)` |  |
| 2944 | 1 | `public String[] getShapeNames()` |  |
| 2945 | 1 | `public void setFamilies(double[] a)` |  |
| 2946 | 1 | `public double[] getFamilies()` |  |
| 2947 | 1 | `public void setMigration(double[] a)` |  |
| 2948 | 1 | `public double[] getMigration()` |  |
| 2949 | 1 | `public void setUnemployment(double[] a)` |  |
| 2950 | 1 | `public double[] getUnemployment()` |  |
| 2951 | 1 | `public void setSickness(double[] a)` |  |
| 2952 | 1 | `public double[] getSickness()` |  |
| 2953 | 1 | `public void setSicknessAcute(double[] a)` |  |
| 2954 | 1 | `public double[] getSicknessAcute()` |  |
| 2955 | 1 | `public void setCrime(double[] a)` |  |
| 2956 | 1 | `public double[] getCrime()` |  |
| 2957 | 1 | `public void setHealth(double[] a)` |  |
| 2958 | 1 | `public double[] getHealth()` |  |
| 2959 | 1 | `public void setCausesOfDeath(double[] a)` |  |
| 2960 | 1 | `public double[] getCausesOfDeath()` |  |
| 2961 | 1 | `public void setHealthcare(double[] a)` |  |
| 2962 | 1 | `public double[] getHealthcare()` |  |
| 2963 | 1 | `public void setHealthcareAccess(double[] a)` |  |
| 2964 | 1 | `public double[] getHealthcareAccess()` |  |
| 2994 | 1 | `public void setSectorLossMonths(java.util.Map<String, Integer> m)` |  |
| 2995 | 1 | `public java.util.Map<String, Integer> getSectorLossMonths()` |  |
| 2996 | 1 | `public void setSectorOperatingLossMonths(java.util.Map<String, Integer> m)` |  |
| 2997 | 1 | `public java.util.Map<String, Integer> getSectorOperatingLossMonths()` |  |
| 2998 | 1 | `public void setPopulationTrend(java.util.List<Long> l)` |  |
| 2999 | 1 | `public java.util.List<Long> getPopulationTrend()` |  |
| 3010 | 1 | `public void setBuildersWork(java.util.List<Double> l)` |  |
| 3011 | 1 | `public java.util.List<Double> getBuildersWork()` |  |
| 3012 | 1 | `public void setBuildersOwedAfterAdvance(Double v)` |  |
| 3013 | 1 | `public Double getBuildersOwedAfterAdvance()` |  |
| 3024 | 1 | `public void setUsedCarPrice(Double v)` |  |
| 3025 | 1 | `public Double getUsedCarPrice()` |  |
| 3026 | 1 | `public void setCityCapitalSpending(double v)` |  |
| 3027 | 1 | `public double getCityCapitalSpending()` |  |
| 3045 | 1 | `public void setCityMaintenancePaid(double v)` |  |
| 3046 | 1 | `public double getCityMaintenancePaid()` |  |
| 3062 | 1 | `public void setLastInvestment(java.util.Map<String, String> m)` |  |
| 3063 | 1 | `public java.util.Map<String, String> getLastInvestment()` |  |
| 3064 | 1 | `public void setMonthlyMaterialImports(double v)` |  |
| 3065 | 1 | `public double getMonthlyMaterialImports()` |  |
| 3066 | 1 | `public void setMonthlyMaterialImportBill(double v)` |  |
| 3067 | 1 | `public double getMonthlyMaterialImportBill()` |  |
| 3068 | 1 | `public void setMaterialsConsumed(long v)` |  |
| 3069 | 1 | `public long getMaterialsConsumed()` |  |
| 3078 | 1 | `public void setSubsidyPaid(java.util.Map<String, Double> v)` |  |
| 3079 | 1 | `public java.util.Map<String, Double> getSubsidyPaid()` |  |
| 3089 | 1 | `public void setHouseholdStatement(double[] v)` |  |
| 3090 | 1 | `public double[] getHouseholdStatement()` |  |
| 3092 | 4 | `public void setBuilds(java.util.List<BuildLog.Entry> entries)` |  |
| 3096 | 1 | `public java.util.List<BuildLog.Entry> getBuilds()` |  |
| 3098 | 3 | `public void setWriteOffTotals(java.util.Map<String, Double> totals)` |  |
| 3101 | 1 | `public java.util.Map<String, Double> getWriteOffTotals()` |  |
| 3103 | 3 | `public void setRestructureCounts(java.util.Map<String, Integer> counts)` |  |
| 3106 | 1 | `public java.util.Map<String, Integer> getRestructureCounts()` |  |
| 3108 | 3 | `public void setBlockedMonths(java.util.Map<String, Integer> months)` |  |
| 3111 | 1 | `public java.util.Map<String, Integer> getBlockedMonths()` |  |
| 3113 | 3 | `public void setCreditStatements(java.util.Map<String, double[]> statements)` |  |
| 3116 | 1 | `public java.util.Map<String, double[]> getCreditStatements()` |  |
| 3118 | 1 | `public void setMortgageRepaid(java.util.Map<String, Double> repaid)` |  |
| 3119 | 1 | `public java.util.Map<String, Double> getMortgageRepaid()` |  |
| 3121 | 1 | `public void setInsuranceClaims(java.util.Map<String, Double> claims)` |  |
| 3122 | 1 | `public java.util.Map<String, Double> getInsuranceClaims()` |  |
| 3124 | 1 | `public void setInsurancePremiums(double premiums)` |  |
| 3125 | 1 | `public double getInsurancePremiums()` |  |
| 3127 | 1 | `public void setNationalAccounts(double[] state)` |  |
| 3128 | 1 | `public double[] getNationalAccounts()` |  |
| 3130 | 1 | `public void setGdpRolling(List<Double> months)` |  |
| 3131 | 1 | `public List<Double> getGdpRolling()` |  |
| 3141 | 3 | `public int getUnderConstructionLength()` | Null-safe, because new saves no longer write the legacy arrays at all. |
| 3144 | 3 | `public int getUnderConstruction(int index)` |  |
| 3147 | 3 | `public double getCash()` |  |
| 3151 | 3 | `public int getMonth()` |  |
| 3155 | 3 | `public long getBuildingQuantity(int index)` |  |
| 3159 | 3 | `public int getBuildingsLength()` |  |
| 3163 | 3 | `public JsonArray getDebt()` |  |
| 3168 | 3 | `public void setBusinessDebt(List<BusinessDebt> loans)` | All instrument fields, including BF1 retirementClaim, go out and back through the loan JSON. |
| 3172 | 3 | `public JsonArray getBusinessDebt()` |  |
| 3176 | 3 | `public int getProgressLength()` |  |
| 3180 | 3 | `public double getProgress(int index)` |  |
| 3184 | 3 | `public long getConstructionMaterials()` |  |
| 3188 | 3 | `public long getPopulation()` |  |
| 3191 | 3 | `public boolean getReports()` |  |
| 3194 | 3 | `public java.util.List<Notice> getNotices()` |  |
| 3198 | 3 | `public java.util.List<Alerts.Standing> getAlerts()` | The alert row's standings, or null in a save from before it (UX3). |
| 3202 | 3 | `public int getAlertsTaken()` | The month the standings were last taken, 0 before the first (UX3). |
| 3206 | 3 | `public java.util.List<Inbox.AlertStory> getAlertStories()` | The alerts' stories, or null in a save from before the alert row (UX3). |
| 3209 | 3 | `public boolean getGraphs()` |  |
| 3213 | 3 | `public String getRecordingId()` | The recording's id, or null in a city never recorded and in a save from before TR1. |
| 3217 | 3 | `public boolean isRecording()` | Whether the city was recording when it was saved; false in a save from before TR1. |

