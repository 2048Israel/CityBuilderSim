# DataSave.java - 3,416 lines · 575 methods · 1 constants · model

`ham/citybuildersim/DataSave.java` - generated 2026-12-14 by CodeMap; line numbers are as of that run.

> (no class header - the file explains itself in its section banners)

**Uses:** [SavedTimeline](SavedTimeline.md) (9), [Motoring](Motoring.md) (9), [GameFiles](GameFiles.md) (9), [Notice](Notice.md) (7), [Founding](Founding.md) (7), [Bank](Bank.md) (7), [SectorBooks](SectorBooks.md) (6), [World](World.md) (5), [Nations](Nations.md) (5), [SaveCopy](SaveCopy.md) (5), [DebtManager](DebtManager.md) (5), [Rollover](Rollover.md) (5), [Alerts](Alerts.md) (4), [Inbox](Inbox.md) (4), [BuildLog](BuildLog.md) (4), [Currency](Currency.md) (4), [FoundingSchools](FoundingSchools.md) (4), [CapSetting](CapSetting.md) (4), [HousingInventory](HousingInventory.md) (3), [HousingMarket](HousingMarket.md) (3), [Parking](Parking.md) (3), [HomeMarket](HomeMarket.md) (3), [HouseholdBalance](HouseholdBalance.md) (3), [HomeContracts](HomeContracts.md) (3), [LoanPackage](LoanPackage.md) (3), [BuildingManager](BuildingManager.md) (3), [ConstructionControl](ConstructionControl.md) (3), [DecisionLog](DecisionLog.md) (3), [AutoBuilder](AutoBuilder.md) (3), [StrategicReserve](StrategicReserve.md) (3)... and 26 more

**Used by (31):** [CurrencyRegimeCheck](CurrencyRegimeCheck.md), [EarthTerrainCheck](EarthTerrainCheck.md), [FittingCheck](FittingCheck.md), [FuelSplit](FuelSplit.md), [Game](Game.md), [GameFiles](GameFiles.md), [GoldMiningCheck](GoldMiningCheck.md), [HistoricalLicenceCheck](HistoricalLicenceCheck.md), [HistoricalRecipeCheck](HistoricalRecipeCheck.md), [HousingInventoryCheck](HousingInventoryCheck.md), [Inbox](Inbox.md), [LandmassCheck](LandmassCheck.md), [LicenceFeesCheck](LicenceFeesCheck.md), [MapCheck](MapCheck.md), [ModernEngineeringCheck](ModernEngineeringCheck.md), [MoneyDatesCheck](MoneyDatesCheck.md), [MoneySignCheck](MoneySignCheck.md), [PolicyOpenCheck](PolicyOpenCheck.md), [PopulationCheck](PopulationCheck.md), [PostwarRecipeCheck](PostwarRecipeCheck.md), [PublicLicenceCheck](PublicLicenceCheck.md), [RateRuleCheck](RateRuleCheck.md), [Recording](Recording.md), [ReplayCheck](ReplayCheck.md), [SaveCompatibilityCheck](SaveCompatibilityCheck.md), [SaveConversions](SaveConversions.md), [SaveFileCheck](SaveFileCheck.md), [SaveSlotCheck](SaveSlotCheck.md), [SaveWriter](SaveWriter.md), [SavedHistory](SavedHistory.md), [SavedTimeline](SavedTimeline.md)

## Sections

| line | section |
|---:|---|
| 398 | · land and ore |
| 507 | · the shedding warning |
| 747 | · the header |
| 1328 | · construction, by id |
| 1689 | · charged, not derived |
| 1812 | · policy |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 1135 | `DataSave.LOANS_GSON` | `new Gson()` | The one Gson the two loan lists below go through (GT1, 2026-11-02): a new Gson per fill had to build its reflective adapters for Debt and BusinessDebt again each time, about half a millisecond of the month that autosa... |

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
| 43 | `private String cityId` | Stable identity of the founded city, independent of a save job or destination slot. |
| 45 | `private String timelineId` | The active branch; absent legacy values use the founded identity. |
| 46 | `private java.util.Map<String, Integer> timelineAncestors` |  |
| 47 | `private SavedTimeline.Origin historyOrigin` |  |
| 49 | `private transient SavedTimeline.Session writeSession` | Shared only by snapshots of one live game; a real load always installs a new session. |
| 60 | `private String cityName` | THE FOUNDING RECORD (0.7.10): the city's name, its money's five names and the treasury and vault it was founded with - see Founding. |
| 61 | `private String currencyName` |  |
| 62 | `private String currencyPlural` |  |
| 63 | `private String currencyCode` |  |
| 64 | `private String currencySymbol` |  |
| 65 | `private String currencyQualified` |  |
| 67 | `private Boolean currencySignAfter` | Whether the money's sign follows the figure (FM1); a save without the key reads false, the sign before. |
| 68 | `private Double foundingCash` |  |
| 69 | `private Double foundingReserveUsd` |  |
| 78 | `private Long worldSeed` | ...AND THE WORLD IT STANDS ON (0.7.56): the seed of the city's World. |
| 91 | `private String worldKind` | ...AND WHETHER IT IS THE REAL EARTH (0.7.121, batch E4; spec-earth 6), kept together: worldKind "EARTH" on a city founded on the Earth, absent on a generated world's - every save before 0.7.121 is one; the spot, earth... |
| 92 | `private Double earthLat` |  |
| 93 | `private Double earthLon` |  |
| 94 | `private String earthData` |  |
| 103 | `private String worldPath` | ...AND THE PATH OF THE WORLD BEYOND IT (WN1; spec-nations 7.3): which path the nations take, the enum's name() ("HISTORICAL" or "RANDOM"), and the seed that draws it - not the ground's worldSeed above. |
| 104 | `private Long pathSeed` |  |
| 111 | `private Boolean foundedUnfitted` | ...AND WHETHER IT WAS FOUNDED THE 1900 WAY (R1b; Founding.isUnfitted()): written only for a city that was, so a city founded the default way writes no key and a save without one reads false (getFounding()). |
| 114 | `private double cash` | save variables |
| 115 | `private long[] buildings` |  |
| 118 | `private java.util.List<HousingInventory.Holding> housingInventory` | RES2 bounded title/occupancy/listing cohorts; physical stock stays in buildings[]. |
| 119 | `private HousingMarket.State housingMarket` |  |
| 123 | `private Parking.State parking` | RES4: the parking pools, their leases and the common accounts; a save without the key has no leases and no bills (null resets). |
| 131 | `private HomeMarket.Snapshot homeMarket` | HO1: the home market (the classes' quotes and charges, the seller cohorts, the common accounts and the month's flows) and the homes the households own, per household of each cell (HouseholdBalance.homePositionsForSave... |
| 134 | `private java.util.List<HouseholdBalance.HomeRow> homePositions` |  |
| 137 | `private java.util.List<HomeContracts.Contract> homeContracts` |  |
| 141 | `private LoanPackage.Book loanPackages` | LP1: the bank's book of sold packages, whole. |
| 144 | `private Motoring.UsedTrade usedCarTrade` |  |
| 148 | `private Motoring.NewTrade newCarTrade` |  |
| 152 | `private Motoring.PetrolPrices petrolPrices` |  |
| 157 | `private int month` |  |
| 158 | `private JsonArray debts` |  |
| 166 | `private JsonArray businessDebts` | Private-sector loans. |
| 173 | `private double[] progress` | LEGACY construction state: one entry per stack, in build order. |
| 174 | `private int[] underConstruction` |  |
| 185 | `private double[] constructionProgressById` | Construction, keyed by template id - the same key buildings[] uses. |
| 186 | `private long[] underConstructionById` |  |
| 188 | `private double[] materialsOwedById` | Material the sites still have to draw, by id. |
| 190 | `private double[] contractValueById` | The builders' contract still on each template's sites, by id. |
| 192 | `private java.util.List<BuildingManager.ContractRecord> contractRecords` | ...and who placed each part of it, with its material still to draw and the allowance priced in for it (0.7.19). |
| 197 | `private Long foundingEndowments` | How many founding endowments the city holds (FW9; BuildingManager.getFoundingEndowments()): 1 for every city a player founds, K for a harness's copy of one K times over. |
| 202 | `private String foundingSchools` | The schools and the faculty the city was founded with (EDU2; FoundingSchools), by name, written only for a city that has them. |
| 212 | `private ConstructionControl.State constructionControl` | The player's hand on the queue (0.7.22; ConstructionControl): the city's order of its own sites, the rushes and their months on overtime, the cancels waiting for the month's end, the stopped shells, the demolitions on... |
| 220 | `private java.util.List<DecisionLog.Entry> decisionLog` | What the player decided, and when (0.7.23; DecisionLog): every change of a policy and every spend at scale, a month, a kind and a line each. |
| 228 | `private AutoBuilder.State autoBuild` | Automatic building (0.7.73; AutoBuilder): the switch, the spare margin and the debt limit, its log of orders and what held it back at its last pass. |
| 238 | `private StrategicReserve.State reserve` | The city's strategic reserve (0.7.85, batch O8; StrategicReserve): the crude its tanks hold and what it cost, the release standing and the fill ordered, and the month's trades the next strike settles (runs/ spec-oil.m... |
| 245 | `private UtilitiesHandler.PowerState powerBooks` | The utility's struck book (PW1; UtilitiesHandler, THE MERIT ORDER): the prices this month's power is billed at, the ratio it served and the fuel bought at the next strike, and the month's fuel paid. |
| 256 | `private Ports.State portMonth` | The city's ports (0.7.86, batch O9; Ports): each kind of cargo's share of its tonnes at sea in force, whether it goes before the railway, the class crude goes in, the road's two shares, and the month's tonnes by kind ... |
| 267 | `private Zoning.State zoning` | The city's zones, its forest law and the forest cleared for building (0.7.107, batch Z1; Zoning, LandManager's ZONES AND THE FOREST LAW): each zone's sector, size and its kind, price share and the ground used in it; t... |
| 276 | `private Landmasses.State landmasses` | Where the city's sea terminals stand (ET5, 2026-10-25; Landmasses): per terminal template the landmass ids of its standing, on-site and stopped units, oldest first, and of the units a demolition on site is taking down. |
| 284 | `private Bridges.State bridges` | The city's long bridges (ET6, 2026-10-26; Bridges): each one built or building - its template, kind, the two landings and the landmass at each end, its length, the deepest and mean depth of the water under it, the cor... |
| 294 | `private Integer worldYear` | The world market (WN3, 2026-10-28; WorldMarket, Game's THE WORLD MARKET), when the city has one - a world file was there: the year its January last solved (worldYear), and the solved state, every modelled good's mill ... |
| 295 | `private double[] worldPrices` |  |
| 296 | `private double[] worldScales` |  |
| 297 | `private PartnerTrade.State partnerTrade` |  |
| 305 | `private double[] worldMoneys` | The world's moneys (WN4, 2026-10-30; WorldMoneys, Game's THE WORLD'S MONEYS IN THE MONTH), when the city has a world market: the month they stand in, the dollar cycle, the risk-off and each money's rate, swing, terms ... |
| 313 | `private double[] policyRates` | The eight central banks' policy rates (XR4, 2026-10-31; PolicyRates, Game's THE WORLD'S MONEYS IN THE MONTH), when the city has a world market: the month they stand in and each bank's rate, shadow, target and inflatio... |
| 334 | `private double propertyTaxCharged` | The property tax the city CHARGED this month, rather than a figure derived from its state. |
| 349 | `private double cityInterestAccrued` | Interest the city's own bonds accrued this month, not yet charged. |
| 360 | `private double cityForeignInterest` | ...AND THE MONTH'S COUPONS ABROAD (CD9, CD7-E, 2026-11-08): the foreign paper's interest, every money's, in D$, that EARNED's expenses carry beside the accrued interest (EconomyManager.getForeignInterest()). |
| 371 | `private java.util.List<SectorState> sectors` | EVERY SECTOR, WHOLE, BY NAME - and every market's price (2026-09-11, the sector template). |
| 372 | `private java.util.List<Markets.State> markets` |  |
| 385 | `private OldMetal.State oldMetal` | The city's old steel (0.7.123, batch I4; OldMetal): what it has thrown out since its Scrap Yards last bought, by seller and by source, and the yards' last month. |
| 396 | `private long workforce` | The workforce the month was worked by - see PopulationManager.restoreWorkforce(). |
| 432 | `private Double worldSeaTheta` |  |
| 433 | `private double[] worldTotals` |  |
| 434 | `private double[] landCentre` |  |
| 435 | `private double[][] landCentreRects` |  |
| 436 | `private double[][] landHoldings` |  |
| 437 | `private double[][] landPartFields` |  |
| 438 | `private double[][] landConverted` |  |
| 439 | `private double[] landLanes` |  |
| 440 | `private double[][] landPurchases` |  |
| 441 | `private double[][] landOffers` |  |
| 442 | `private double[] landCentreRelief` |  |
| 443 | `private double[][] landHoldingsRelief` |  |
| 444 | `private double[][] landOffersRelief` |  |
| 452 | `private double[][] landOffersSellers` | WN5 (2026-11-01; spec-nations 6.2-6.4): who sells each offer standing - a row for each of landOffers, in its order, of (nation, km2, US$ thousands) for each nation whose ground it holds (LandParcel.sellersRow()), an e... |
| 453 | `private double[] landBoughtKm2` |  |
| 454 | `private double[] landBoughtUsd` |  |
| 455 | `private Integer nextOfferId` |  |
| 456 | `private double[] depletion` |  |
| 464 | `private Double oilDepletionAtSea` | What the platform wells have lifted from the city's offshore pool of crude, in tonnes (0.7.93, SAVE_FORMAT 35; LandManager's THE TWO OIL POOLS): since then the depletion's oil is the ground pool's alone. |
| 474 | `private double[][] depletionByType` | What has been taken out of each typed resource by type (0.7.110, batch I1; LandManager's THE GROUND BY TYPE): a row per resource in Resource's order, its types in Resource.typesOf()'s order, null for a resource whose ... |
| 482 | `private Integer landOldWorldHoldings` | How many of the city's holdings - the centre, then its purchases in the order made - hold the old world's fields (0.7.99, SAVE_FORMAT 36; CityLand.oldWorldHoldings()): 0 for a city founded on 0.7.99. |
| 483 | `private double[] landListing` |  |
| 485 | `private double[] landMarketPrices` | The office's struck prices and the unit it lists at - see LandMarket.getPriceState(). |
| 486 | `private Integer ironDeposits` |  |
| 487 | `private Double ironReserveTonnes` |  |
| 494 | `private Double freshRights` | The city's water rights, units a month of fresh water it may treat past what its lakes and river yield (0.7.59; Game, THE FRESH WATER LIMIT AND THE COAST). |
| 499 | `private double[] waterSettled` | The city's water as its last month settled it (SW2; WaterSettled.toState()): what was short, the share served, the fresh water left, and what one more works of each kind would treat. |
| 505 | `private Long mapStamp` | The stamp of the city map's sidecar written with this save (0.7.60, batch J3; CityMap.writeSidecar()): a load reads slot-NN-map.bin only when its stamp is this one. |
| 523 | `private int constructionShedMonth` |  |
| 524 | `private double constructionShedPoints` |  |
| 531 | `private double[] nationalAccounts` | The month's GDP, and the inventory level it was measured against. |
| 542 | `private List<Double> gdpRolling` | The rolling year of GDP, exactly (0.7.81, batch N6): NationalAccounts' history, the last HISTORY_MONTHS of the month's GDP. |
| 552 | `private java.util.List<DemolitionLog.Entry> demolitions` | Two records of things that HAPPENED, rather than things the city has. |
| 559 | `private java.util.List<BuildLog.Entry> builds` | The other half of that history: what the city GAINED. |
| 560 | `private java.util.Map<String, Double> writeOffTotals` |  |
| 568 | `private java.util.Map<String, Integer> restructureCounts` | The rest of the borrower's record: how many times each sector has been written down, and how many months of borrowing ban it has left. |
| 569 | `private java.util.Map<String, Integer> blockedMonths` |  |
| 577 | `private java.util.Map<String, double[]> creditStatements` | The last quarter of month-end readings the bank rates each sector on (0.7.8, round 3: BusinessDebtManager, THE BANK READS A BORROWER FROM ITS LAST QUARTER), by sector name: {owed, owned, ...}, oldest first. |
| 589 | `private java.util.Map<String, Double> mortgageRepaid` | THE LANDLORDS' MORTGAGES (0.7.11): the principal their payments took in the month saved, by sector - a flow the Bank tab and the landlords' screen read the month after - and the city's insurance book: the premiums it ... |
| 590 | `private java.util.Map<String, Double> insuranceClaims` |  |
| 591 | `private double insurancePremiums` |  |
| 594 | `private long constructionMaterials` | The city's own yard, in units. |
| 595 | `private long population` |  |
| 606 | `private java.util.List<SectorBooks.SectorMonth> sectorBooks` | THE SECTOR STATEMENTS, this month and last. |
| 607 | `private java.util.List<SectorBooks.SectorMonth> sectorBooksBefore` |  |
| 637 | `private java.util.Map<String, double[][]> sectorDebt, sectorDebtBefore` | ...AND THE DEBT THEIR SHEETS SPLIT (FW2, 2026-10-24): R1's interest by instrument and R2's debt by kind and when it falls due, this month's and last month's, by sector (SectorBooks.Debt) - and what had moved each sect... |
| 638 | `private java.util.Map<String, double[][]> creditMoved` |  |
| 654 | `private java.util.Map<String, java.util.Map<String, double[]>> sectorStock` | The stock each sector's books revalue next month (FW6, 2026-10-25): every business's stock by good as the month closed, {units, price} under the good's name (SectorBooks.stockToSave()). |
| 664 | `private java.util.Map<String, double[]> sectorShares, sectorSharesBefore` | Each listed company's share as this month closed and as last month did (FW6, 2026-10-25), by sector, in SectorBooks.SHARES_SLOTS slots (SectorBooks.sharesToSave()). |
| 674 | `private boolean reports` | settings |
| 675 | `private boolean graphs` |  |
| 687 | `private String recordingId` | THE RECORDING'S SWITCH AND ID (TR1, 2026-10-31). |
| 688 | `private boolean recording` |  |
| 699 | `private double householdSavings` | What the residents have not spent, since the city was founded. |
| 709 | `private double landOwned` | Land. |
| 711 | `private Double landAllocatedSqFt` | AW2: the live land ledger, including an explicit zero; absent saves retain footprint reconstruction. |
| 713 | `private Double landFootprintSqFt` | AW2: the catalogue footprint at save time, so a later plot-size change adjusts the ledger by its delta. |
| 714 | `private int landBlocksPurchased` |  |
| 715 | `private double landPricePerSqFt` |  |
| 724 | `private Double landWorksSqFt` | ET2 (spec-earth2-terrain 3.2, 4.2, 4.4): the part of what is built on that works stand on (LandManager.getWorksSqFt()), and the foothill prepared so far (getPreparedSqFt(), which never falls, so it is history and not ... |
| 725 | `private Double landPreparedSqFt` |  |
| 732 | `private Double landRunsSqFt` | ET4 (spec-earth2-terrain 4.3): the part of what is built on that highways and railway lines stand on (LandManager.getRunsSqFt()). |
| 741 | `private double incomeTaxRate` | Tax rates. |
| 742 | `private double propertyTaxRate` |  |
| 873 | `private double[] treasuryMonth` | The last month the treasury closed: opening, closing, raised, repaid, surplus, and whether it happened at all. |
| 891 | `private String[] treasuryJournalLabels` | The treasury's journal: the non-budget movements by name, last month (what the bridge shows) and the month in progress, as two pairs of parallel arrays - a label and its amount in thousands, signed as the treasury see... |
| 892 | `private double[] treasuryJournalAmounts` |  |
| 893 | `private String[] treasuryJournalPendingLabels` |  |
| 894 | `private double[] treasuryJournalPendingAmounts` |  |
| 902 | `private double treasuryRaisedPending` | What the treasury has raised by issuing paper since the last strike - Game.treasuryRaisedSoFar - carried for the reason cityCapitalSpending is: a city saved between two presses has already raised what the next strike ... |
| 911 | `private double retiredGainPending` | The gain on paper the treasury has retired since the last strike - Game.retiredGainSoFar (CD3), the carrying value less the price paid - carried for the same reason: a city saved between two presses, after a buyback, ... |
| 920 | `private double[] interestBookedByKind` | The month's interest expense on each kind of paper, in DebtManager.BOOK_KINDS' order - DebtManager.interestByKind (CD6), the rows of the budget's interest line the Government tab's grid reads after the month. |
| 929 | `private double[][] curveBook` | The curve as the months behind it stood (CD6): one row a month, the newest DebtManager.CURVE_KEPT - [month, the dial, the city's zero rates at DebtManager.CURVE_TENORS, the world's at the same tenors] - DebtManager.cu... |
| 940 | `private double cityPaperUnsettled` | The city's own paper its bank has taken and not yet paid for, with the discount on it - Game.getCityPaperUnsettled() - carried since 2026-09-21 because the bank now PAYS for the paper at the settle after the issue, an... |
| 941 | `private double cityDiscountUnsettled` |  |
| 979 | `private double[] governmentMonth` | The government's own month: twenty-three revenue and spending lines, saved and restored as one. |
| 1016 | `private transient java.util.List<SavedHistory.Reference> interpretedHistorySources` | Full interpreted old-schema sources travel with a deferred first write, including a Save As destination. |
| 1339 | `private int[] stackOrder` | THE ORDER THE CITY'S BUILDINGS STAND IN (0.7.43): their template ids in BuildingManager's list, which is the order each was first bought. |
| 1357 | `private java.util.Map<Integer, Double> abroadOwedById` | Each site's work on the foreign crews' book in points, by template id (REV-FC2, the second review; BuildingsStacks.abroadClaim, BuildingManager.abroadOwedOf()), only the sites with some, and written always, an empty m... |
| 1371 | `private java.util.Map<Integer, Double> abroadClaimById` | ...and the same sites' claims in their own unit (R1g; BuildingManager.getAbroadClaimById()): the shares the premium his payers paid is earned by, to the bit, where the points are the claims rescaled to his book. |
| 1385 | `private java.util.Map<Integer, java.util.Map<String, Long>> unfittedById` | The buildings still WITHOUT a piece of equipment, by template id and then by the piece's id (R1; BuildingsStacks' unfitted counts), written only for the stacks that have any: null, or empty, is every building fitted. |
| 1402 | `private java.util.Map<Integer, java.util.List<BuildingsStacks.Lot>> lotsById` | The equipment each site's orders froze, by template id (R1e; BuildingsStacks' lots: so many buildings, the pieces they come without), written only for the sites that have a lot, so only a city founded the 1900 way eve... |
| 1419 | `private java.util.Map<Integer, java.util.List<String>> recipeChoices` | The recipes the two parts of a stack run (R1c; Recipes), by template id: [the fitted part's recipe id, the unfitted part's], written only for a template where a part runs a recipe other than the default, so only a cit... |
| 1422 | `private java.util.Map<Integer, Double> licenceFees` | The last captured royalty per installed building, by template id; a saved flow for standing readers (R2c). |
| 1436 | `private Double publicIpPending, publicIpPaid` | The bill on the city's own patented works (R2c-P; LicenceFees.capturePublic()): what production accrued, to be paid at the next strike, and what the last strike paid. |
| 1460 | `private double[] homePayIndices` | The 1900 home's walk (R1g; Recipes, THE HOME'S COST MOVES WITH WAGES): the last Recipes.PAY_MONTHS months' pay index, oldest first, and the game month of the newest, written only for a city founded the 1900 way with t... |
| 1461 | `private Integer homePayMonth` |  |
| 1479 | `private java.util.List<Fittings.Job> fittings` | The fittings on site (R1b; Fittings), in the order placed, each with the template, the piece, who ordered it and the points still owed: written only while there is a job, so a city with none writes no key and a save w... |
| 1498 | `public java.util.Map<String, Double> grants` |  |
| 1499 | `public java.util.Map<String, Integer> posts` |  |
| 1500 | `public java.util.Map<String, Double> piles` |  |
| 1501 | `public java.util.Map<String, Integer> found` |  |
| 1502 | `public double payroll, costs` |  |
| 1505 | `public java.util.Map<String, Double> prizes` | R4: the prize dials, the pots, the labs' part of the piles, the city's own researchers on each problem last month, the months in a row a field has had a lab too many, and the prize the treasury paid the labs that mont... |
| 1506 | `public java.util.Map<String, Double> pots` |  |
| 1507 | `public java.util.Map<String, Double> labPiles` |  |
| 1508 | `public java.util.Map<String, Double> cityShares` |  |
| 1509 | `public java.util.Map<String, Integer> labIdleMonths` |  |
| 1510 | `public double prizePaid` |  |
| 1513 | `public java.util.Map<String, Double> researchers` | R3b: the month's researchers, idle researchers, open problems, lab researchers and idle lab researchers by field name (only the fields above nothing), which Research.month() struck and a load would otherwise read as 0... |
| 1514 | `public java.util.Map<String, Double> idle` |  |
| 1515 | `public java.util.Map<String, Integer> open` |  |
| 1516 | `public java.util.Map<String, Double> labResearchers` |  |
| 1517 | `public java.util.Map<String, Double> labsIdle` |  |
| 1520 | `private ResearchRecord research` |  |
| 1822 | `private double[] taxPolicyState` |  |
| 1835 | `private double[] householdBalance` | What the households have saved and what they owe, per pay tier. |
| 1847 | `private String[] householdCellKeys` | The same stock, per CELL of the family matrix - one shape at one tier - since 2026-09-10, when the households became objects (Household, HouseholdBalance). |
| 1848 | `private double[] householdCells` |  |
| 1851 | `private Double hungerMeasured` | The people the hunger was measured on (REV-MKR2): null on a save from before it, which HouseholdBalance.restoreCells() reads as it read itself. |
| 1862 | `private java.util.Map<String, Integer> ownerFamilies` | The owner line (BO1): the companies that have an owner family, each with its months at the exchange's floor, keyed by Equity.COMPANIES name. |
| 1871 | `private Double ownerAdults` | The owner families' adults as the month's census counted them (BO1): FamilyModel's, out of the labour force. |
| 1883 | `private double bankCash` | The bank's cash. |
| 1886 | `private double[] bankFunding` | CBK3: foreign wholesale stock and the financing flows the saved month settled. |
| 1888 | `private double[] bankRules` | CBK3 banking dials; a missing key reads every rule at its default. |
| 1892 | `private java.util.Map<String, double[]> largeExposures` | The bank's borrowers' shares of each industry's book (LE1, LargeExposures): moved only by the limit, so a save without them reads the size shares. |
| 1896 | `private double[] creditRules` | The lending rules for households (HO4, CreditRules.toSave()), by the dials' order; absent in a save from before them. |
| 1908 | `private Double bankSecurities` | The desk's inventory as the bank carries it (Bank.getSecurities(), FL1): the mark of its last re-mark, the exchange's step. |
| 1918 | `private double rentWeight` | The housing match the month's rent was struck on. |
| 1921 | `private java.util.List<String> subsidisedSectors` | The protected sectors, by name, and the month's VAT ledger by name. |
| 1922 | `private SalesTaxLedger.State salesTax` |  |
| 1924 | `private java.util.List<TaxPolicy.SectorOffsets> sectorOffsets` | Every sector's three tax offsets, by name. |
| 1968 | `private Double bankHouseholdDeposits, bankSectorDeposits` | The bank's deposit book as the month last set it (FW2, 2026-10-24; F-S1-1): what the families and the businesses had banked when Game.refreshBank() last ran in the month, which the load's own refreshBank() would re-re... |
| 1986 | `private double bankBranchesCapitalised` | Branches the shareholders have already paid capital for. |
| 1998 | `private double bankProfitLastMonth` | The bank's profit for the month this save was taken in. |
| 2004 | `private double bankDepositRate` | What savers were paid. |
| 2023 | `private double[] foreignAccounts` | R0f: includes the Canadian gold episode and its exhausted flag (ForeignAccounts slots 156-157). |
| 2029 | `private double[] rateHistory` | Game's ring of the last twelve exchange rates and how full it is (XR1): the year's depreciation the hot money reads. |
| 2042 | `private double[] centralBank` | The central bank's balance sheet (0.7.0), under its own key: the two advances, the paper it holds, reserves and currency, the loss it carries, the remittance it owes, the lifetime totals and the trailing revenue its c... |
| 2053 | `private String[] treasuryArrearsKeys` | What the treasury owes and has not paid (0.7.0): its arrears, as two parallel arrays - the ledger's key ("LINE" or "LINE:sector", see TreasuryLine) and the amount in thousands. |
| 2054 | `private double[] treasuryArrearsAmounts` |  |
| 2071 | `private double[] foreignStanding` | The city's standing with foreign lenders: the default scar and how long ago it was earned. |
| 2080 | `private double[] vaultFloor` | The floor under the vault (UX22): {months, share, bought this month, bought since the city began} (VaultFloor.toSaveArray()). |
| 2092 | `private double[] capitalFlows` | Hot money: how much is here, and how long the city has left to sweat. |
| 2098 | `private String capitalFlowsStopReason` | The words the sudden stop gave when it began (FW6, 2026-10-25): a String the capital flows' array cannot hold, for the Trade screen's card. |
| 2109 | `private double[] outwardInvestment` | The city's own savings abroad, per sector. |
| 2120 | `private String[] equityKeys` | The share register, company by company, named. |
| 2121 | `private double[] equity` |  |
| 2128 | `private double[] exchange` | The exchange's quotes, company by company, named. |
| 2133 | `private Exchange.State exchangeState` | The exchange on its order books (0.7.12 round 2): every company's book with its resting orders, fair value, the split factors and the record. |
| 2152 | `private double[] bankSolvency` | How often the bank has failed, what its creditors ate (before 0.7.14, when nothing absorbs a hole any more), whether it is frozen right now, and - on the end since 0.7.9 - what the city has put into it in rescues over... |
| 2171 | `private double[] housingOccupancy` | Doors that were lived in when the month's housing pass ran. |
| 2188 | `private double[] bankLastMonth` | The bank's last CLOSED month: payroll, upkeep, interest earned, book. |
| 2200 | `private double[] bankPricingHistory` | The record the bank's loan prices are struck from (0.7.7): a year of payroll and upkeep beside the book they served - flows, which no month's end state can give back. |
| 2212 | `private double bankLateProfit` | What the bank earned after its month's close (0.7.7) - the desk's re-mark, its dividends, the paper it bought from the households - which the next month's taxed profit carries. |
| 2227 | `private java.util.Map<String, double[]> bankAllowance` | What the bank has set aside against its books (0.7.8), book by book - each sector's name and Bank.HOUSEHOLD_BOOK to {the allowance, what it held when the month opened, what the month wrote off, whether it is in troubl... |
| 2239 | `private double[] bankCapitalRecord` | The record the bank's capital target is struck from (0.7.8): its worst year of provisions and the rings of the last year's provisions and weighted book, and the owners' year of dividends and buybacks. |
| 2250 | `private double[] bankMonthLines` | The bank's month, line by line (0.7.8): every flow its income statement, its equity's movement and its funding page read. |
| 2252 | `private Bank.HeldBooks bankHeldBooks` | Immutable held book snapshot; its sector arrays are defensively copied by the record. |
| 2266 | `private double[] bankStatementYear` | The bank's year of statements (0.7.9): the months before the one saved, each filed whole at the top of the month after - what the Bank tab's last-month column and its last twelve months are read from. |
| 2279 | `private double[] bankSheetYear` | The bank's balance sheet at the top of each of the last twelve months (0.7.13): every line of it and its loans by sector, what the Balance sheet page's year-ago column is read from. |
| 2291 | `private Double bankPaidInOpening` | The bank's equity in two parts (0.7.13, round 2): its paid-in capital and its retained earnings at the top of the saved month, by name - the month's own causes are its statement lines (bankMonthLines). |
| 2292 | `private Double bankRetainedOpening` |  |
| 2305 | `private java.util.List<Bank.Preferred> bankPreferred` | The city's preferred in its bank (0.7.14), block by block - its par, the month it was issued, the dividend cap a share and its warrants - and the arrears with their record (Bank.preferredRecordToSave()). |
| 2306 | `private double[] bankPreferredRecord` |  |
| 2323 | `private TreasuryFund.State fund` | The city's fund (0.7.14), by name (TreasuryFund.State): its cash, its dial, the rescue setting, the bank's pending offer and its clocks, the rescues and the player's orders. |
| 2330 | `private double[] debtMarket` | The city's debt market as it last struck its rate (0.7.14): DebtManager.marketToSave(). |
| 2336 | `private double[] auctionTally` | The city's auctions counted (CD2, D33): AuctionTally.toSave(), fourteen slots. |
| 2348 | `private double[] priceIndex` | The price basket, its weights, and a year of readings. |
| 2362 | `private double[] expectations` | The anchor (0.7.42): credibility, smoothed inflation, expected inflation, the expected price level and whether it was seeded, then the month's lean, the level its money constants are struck at and (0.7.45) the month's... |
| 2375 | `private double[] worldEconomy` | The world's price level and what it is rising at. |
| 2391 | `private double tradedExchangeRate` | THE RATE THE MONTH WAS TRADED AT, as EconomyManager holds it: the foreign rate times the world's price level, struck at the top of the month and fanned out to the food market and the building manager. |
| 2402 | `private double struckRate` | The D$ per US$ the city's goods were struck at (AN1, EconomyManager's THE D$ THE GOODS ARE STRUCK AT): the state the next month's strike moves from, which neither the D$ nor the traded rate above can give back. |
| 2417 | `private double[] denomination` | The currency's unit and how many reforms it has been through. |
| 2432 | `private Double policyRate` | The policy rate. |
| 2443 | `private Boolean policyAutopilot` | Whether the rule held the dial when this was saved (0.7.0) - see DebtManager's autopilot. |
| 2453 | `private Double policyRuleShadow` | The rule's shadow (ASH2; DebtManager.getRuleShadow()): where the rule has the rate, which the dial follows in whole steps. |
| 2462 | `private String policyAim` | What the autopilot aims at (XR2; DebtManager.Aim), by name. |
| 2476 | `private Double pegSpread` | The spread the dial stands at over the US's rate under a peg (XR2), a fraction a year. |
| 2488 | `private String rolloverMode` | The treasury's rollover (0.7.13), by name: its setting, the ledger of what it netted from the year's surplus - {month, netted} pairs, so two months cannot net the same surplus twice across a reload - and its record (R... |
| 2489 | `private double[] rolloverLedger` |  |
| 2490 | `private double[] rolloverRecord` |  |
| 2510 | `private String rolloverCapMode` | ...and the cap its auctions take (CD2, D28), the mode by name and the tail or yield beside it, two plain fields because a cap's Fill it carries no number and Gson writes no NaN (CapSetting). |
| 2511 | `private double rolloverCapValue` |  |
| 2528 | `private Boolean landPaidFromVault` | How the land office pays (0.7.6) - Game.isLandPaidFromVault(): true out of the vault's dollars, false converting cash. |
| 2541 | `private double[] landMonth` | The land bought since the last press, which the month to come books (LPM1, 2026-11-30): what the city paid for it (LandManager.getLandPurchasesThisMonth()), then the part bought abroad as ForeignAccounts.landMonthForS... |
| 2559 | `private Double inflationTarget` | The inflation target the rule aims at (0.7.4) - DebtManager .getInflationTarget(). |
| 2571 | `private String policyStrictness` | How strictly the rule holds the target (0.7.52) - DebtManager .getStrictness(), by name, beside the target for the same reason. |
| 2584 | `private double qeTargetShare` | The central bank's holdings dial (0.7.1): the share of the city's term paper it aims to hold - CentralBank.getTargetShare(). |
| 2595 | `private double[] holdingsRules` | The holdings' rules beside the dial (CBK2): the pace, how the book shrinks, the auction share and the law on direct purchases, in HoldingsRules.Dial's order. |
| 2608 | `private Double advancesCeilingMonths` | The advances ceiling dial (0.7.2): the most the treasury may owe its central bank, in months of its revenue - CentralBank .getAdvancesCeilingMonths(). |
| 2621 | `private double householdPaperRatio` | The month's ratio for the households' city paper (0.7.1): their book at the curve over its face, which their plan reads - so it is carried, and the load path re-strikes the plan on the figure the live path used. |
| 2640 | `private BondMarket.State bondMarket` | THE BUSINESSES' BONDS (0.7.12): every bond and who holds it, every order book's resting orders, the market's month and its record over the city's life (BondMarket.State); what defaults have taken off the bonds, by sec... |
| 2641 | `private java.util.Map<String, Double> bondWrittenOff` |  |
| 2642 | `private double householdBondRatio` |  |
| 2643 | `private java.util.Map<String, java.util.Map<String, Double>> householdBondsByCell` |  |
| 2661 | `private double buybackToHouseholdsUnsettled` | What a buyback between two presses paid the households and a dollar bond's holders and the next month has not yet declared (0.7.1) - Game.getBuybackUnsettled() less the central bank's share, which rides in its own array. |
| 2662 | `private double buybackAbroadUnsettled` |  |
| 2685 | `private double rememberedCommute` | The commute the city REMEMBERS, which decides how many of its car owners get on a tram - see InfrastructureManager.noteCongestion(). |
| 2691 | `private double carsPerHousehold` | Cars per household, as the road read it. |
| 2705 | `private double transitBill` | The month's transit bill as advanceDemographics() 6d struck it (0.7.49): the buses' and trams' wages and upkeep. |
| 2715 | `private Double handOnPublicPay, handOnPensions, handOnWageTax` | What the next sync hands the households on as the payers paid it (HL2, item 4; Game.handOnPublicPay): the public payrolls, the pensions and the wage tax the last strike read. |
| 2734 | `private double captiveShare` | ...and the commute as 6d struck it (0.7.49): the share of the working cells' workers with no car of their own, and a journey's fuel in the month's money. |
| 2748 | `private double[] householdFuel` | ...and the drivers' fuel as 6d drew it (0.7.62, batch K): the bill, the part of it imported and the litres - a draw off the refiners' shelf is a month passing and cannot be run again by a load. |
| 2758 | `private double[] homeFuelSale` | ...and the homes' lamp oil and coal as 6d struck them for the households' next bill (R0e): {homes, litres, tonnes, bill, cost, imported} (HomeFuel.heldSale()) - a sale off the refiners' and mines' shelves is a month p... |
| 2771 | `private double[] householdGraduates` | ...and the students who finished a course and wait for the next census to carry their loans to the working families, beside the ones who carried theirs at this month's (0.7.63; HouseholdBalance.graduatesToSave()). |
| 2784 | `private double[] householdFlows` | ...and the month's flows waiting for the next census (HS1, HouseholdBalance.flowsToSave()): the shares of each band who retired, aged on, died and left, which carry their own money at the census before the pool. |
| 2786 | `private double[] householdInvestmentTaxes` | HT1's struck investment-tax transfers and actual assessment counts. |
| 2787 | `private double[] securedHouseholdTaxes, securedForeignTaxes` |  |
| 2788 | `private EstateCustody.State estateCustody` |  |
| 2789 | `private double unbackedCustodyPaper` |  |
| 2810 | `private double householdParkingBilled` | RES4 (REV-RES4): the parking the month's settled cells were billed (HouseholdBalance.getLastParkingBilled()), a figure of the month that no census rebuilds, so a loaded city read none until its next press. |
| 2818 | `private HomePower.State homePower` | PW8: the households' homes' power bills, struck at the month's end and the ones the last settlement billed (HomePower). |
| 2823 | `private double householdPowerBilled` | PW8: the power the month's settled cells were billed for their homes (HouseholdBalance.getLastPowerBilled()), a figure of the month no census rebuilds. |
| 2828 | `private double householdPowerUnpaid` | HL2 (REV-HL2): the part of that bill the cells could not fund (HouseholdBalance.getUnpaid(POWER)), which the utility did not book. |
| 2833 | `private double[] householdPowerByRow` | PW8: ...and the same by the row (HouseholdBalance.getLastPowerByRow()), for the row's own statement. |
| 2849 | `private double costOfLiving` | How far wages have chased the cost of living. |
| 2863 | `private double bankTaxCharged` | The tax the city actually took off the bank this month. |
| 2889 | `private double rentWeightStudio` | The studio half of that weight, added 2026-09-09 with the segment split. |
| 2922 | `private double[] cohorts` | The demographics. |
| 2946 | `private String[] bandNames` | THE AGE BANDS THIS WHOLE SAVE WAS WRITTEN WITH (2026-09-15). |
| 2948 | `private double[] families` |  |
| 2949 | `private double[] migration` |  |
| 2959 | `private double[] unemployment` | The people out of work: the EI claims by the month they began, who is past EI, who has been evicted, and the month the flows were struck against (2026-09-11). |
| 2968 | `private double[] sickness` | Who has been sick how long: five rings of thirteen monthly shares, the last month's deaths from sickness by band, the recovery and whether the ring has been seeded (2026-09-11). |
| 2971 | `private double[] sicknessAcute` | Acute influenza shares by saved age band, beside the mortality ring (R0h); null means none. |
| 2981 | `private double[] crime` | Crime and the prisons (2026-09-11): six monthly cohorts of prisoners, the month as it was struck - the rate next month's migration reads, the killings next month's pyramid reads - and the running totals. |
| 2994 | `private double[] health` | The month's sickness: the outbreak still decaying, and the rate the sectors were throttled by. |
| 3009 | `private double[] causesOfDeath` | The causes of death of 1900 (R0b; CausesOfDeath.getState()): last month's dead of each of the seven, the dead of each since the city began, the last twelve months' dead of each, one slot to a month, and the people sic... |
| 3020 | `private double[] kidneyPool` | Kidney failure's pool (MED5; KidneyPool.getState()): the people living with it whom dialysis serves, by band, and last month's flows (who entered it, the unserved, the served who died) and the share served. |
| 3033 | `private double[] healthcare` | The health service: plots used, the unburied backlog, and the month's bill. |
| 3036 | `private double[] healthcareAccess` | SZ1: the month's offered care and shares who could pay it; null when the save did not carry access. |
| 3052 | `private double[] labour` | The minimum wage, then the eleven wages the city is actually paying. |
| 3055 | `private double[] populationWageTotals` | The held full-staffing population wage bill by job type, in local money. |
| 3069 | `private double[] wantedPosts` | The posts per wage band the staffing gate refused this month that the labour market prices as if they were offered (LD1; WantedPosts). |
| 3081 | `private double[] skilledWorkforce` | How many skilled workers the city has, by band. |
| 3098 | `private double[] licences` | Who is licensed to practise what, and the schools' running total. |
| 3099 | `private double[] education` |  |
| 3134 | `private String[] shapeNames` | The household shapes this save was written with. |
| 3176 | `private java.util.Map<String, Integer> sectorLossMonths` | The private sector's memory, and the player's own turn. |
| 3177 | `private java.util.Map<String, Integer> sectorOperatingLossMonths` |  |
| 3178 | `private java.util.List<Long> populationTrend` |  |
| 3179 | `private double cityCapitalSpending` |  |
| 3180 | `private double monthlyMaterialImports` |  |
| 3187 | `private double monthlyMaterialImportBill` | The same imports in money, at the price each was charged at - the builders' materials expense and the accounts' import line. |
| 3188 | `private long materialsConsumed` |  |
| 3203 | `private java.util.List<Double> buildersWork` | The work each recent month ordered of the builders, their own depots left out, and what everyone else's sites owed when the last advance ended (OG1; BusinessInvestment, THE WORK THE CITY SENDS THE BUILDERS): what the ... |
| 3204 | `private Double buildersOwedAfterAdvance` |  |
| 3218 | `private Double usedCarPrice` | What a used car went for in the month (PW2; Motoring.getUsedCarPrice()): the households' cars are marked at it in their assets (HouseholdBalance.assets(), Game's car mark), and a loaded city read none until its next m... |
| 3239 | `private double cityMaintenancePaid` | What the treasury paid the builders to keep the city's own buildings up. |
| 3256 | `private java.util.Map<String, String> lastInvestment` | THE INVESTORS' LAST WORD ON EACH SECTOR (0.7.102, Jerus's A22): what the month's investment pass decided for it and why - "Built 2 ...", "Holding: ...", a refusal - as Game.getLastInvestment() reads it, the Sectors sc... |
| 3273 | `private java.util.Map<String, Double> subsidyPaid` | What each protected sector was paid last month. |
| 3284 | `private double[] householdStatement` | The residents' month: twelve scalars and eleven per-tier arrays. |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 12 | 3405 | **type** `public class DataSave implements Cloneable` |  |
| 120 | 1 | `public void setHousingMarket(HousingMarket.State state)` |  |
| 121 | 1 | `public HousingMarket.State getHousingMarket()` |  |
| 124 | 1 | `public void setParking(Parking.State state)` |  |
| 125 | 1 | `public Parking.State getParking()` |  |
| 132 | 1 | `public void setHomeMarket(HomeMarket.Snapshot state)` |  |
| 133 | 1 | `public HomeMarket.Snapshot getHomeMarket()` |  |
| 135 | 1 | `public void setHomePositions(java.util.List<HouseholdBalance.HomeRow> rows)` |  |
| 136 | 1 | `public java.util.List<HouseholdBalance.HomeRow> getHomePositions()` |  |
| 138 | 1 | `public void setHomeContracts(java.util.List<HomeContracts.Contract> contracts)` |  |
| 139 | 1 | `public java.util.List<HomeContracts.Contract> getHomeContracts()` |  |
| 142 | 1 | `public void setLoanPackages(LoanPackage.Book book)` |  |
| 143 | 1 | `public LoanPackage.Book getLoanPackages()` |  |
| 145 | 1 | `public void setUsedCarTrade(Motoring.UsedTrade state)` |  |
| 146 | 1 | `public Motoring.UsedTrade getUsedCarTrade()` |  |
| 149 | 1 | `public void setNewCarTrade(Motoring.NewTrade state)` |  |
| 150 | 1 | `public Motoring.NewTrade getNewCarTrade()` |  |
| 153 | 1 | `public void setPetrolPrices(Motoring.PetrolPrices state)` |  |
| 154 | 1 | `public Motoring.PetrolPrices getPetrolPrices()` |  |
| 155 | 1 | `public void setHousingInventory(java.util.List<HousingInventory.Holding> holdings)` |  |
| 156 | 1 | `public java.util.List<HousingInventory.Holding> getHousingInventory()` |  |
| 374 | 1 | `public void setSectors(java.util.List<SectorState> s)` |  |
| 375 | 1 | `public java.util.List<SectorState> getSectors()` |  |
| 376 | 1 | `public void setMarkets(java.util.List<Markets.State> m)` |  |
| 377 | 1 | `public java.util.List<Markets.State> getMarkets()` |  |
| 387 | 1 | `public void setOldMetal(OldMetal.State s)` |  |
| 389 | 1 | `public OldMetal.State getOldMetal()` | The old steel as saved (0.7.123), or null on a save from before. |

### land and ore (lines 398-506)

### the shedding warning (lines 507-746)

| line | len | member | says |
|---:|---:|---|---|
| 609 | 3 | `public void setSectorBooks(java.util.List<SectorBooks.SectorMonth> books)` |  |
| 613 | 3 | `public void setSectorBooksBefore(java.util.List<SectorBooks.SectorMonth> books)` |  |
| 617 | 3 | `public java.util.List<SectorBooks.SectorMonth> getSectorBooks()` |  |
| 621 | 3 | `public java.util.List<SectorBooks.SectorMonth> getSectorBooksBefore()` |  |
| 640 | 4 | `public void setSectorDebt(java.util.Map<String, double[][]> now, java.util.Map<String, double[][]> before)` |  |
| 644 | 1 | `public java.util.Map<String, double[][]> getSectorDebt()` |  |
| 645 | 1 | `public java.util.Map<String, double[][]> getSectorDebtBefore()` |  |
| 646 | 1 | `public void setCreditMoved(java.util.Map<String, double[][]> moved)` |  |
| 647 | 1 | `public java.util.Map<String, double[][]> getCreditMoved()` |  |
| 656 | 1 | `public void setSectorStock(java.util.Map<String, java.util.Map<String, double[]>> stock)` |  |
| 657 | 1 | `public java.util.Map<String, java.util.Map<String, double[]>> getSectorStock()` |  |
| 666 | 4 | `public void setSectorShares(java.util.Map<String, double[]> now, java.util.Map<String, double[]> before)` |  |
| 670 | 1 | `public java.util.Map<String, double[]> getSectorShares()` |  |
| 671 | 1 | `public java.util.Map<String, double[]> getSectorSharesBefore()` |  |

### the header (lines 747-1327)

| line | len | member | says |
|---:|---:|---|---|
| 749 | 1 | `public void setSlotName(String name)` |  |
| 752 | 24 | `public void setFounding(Founding f)` | The founding record, whole. |
| 787 | 36 | `public Founding getFounding(double meanInflation)` | The founding record this save carries, handed the world's mean the load has just restored. |
| 825 | 1 | `public Long getWorldSeed()` | The world seed as saved, or null on a save from before 0.7.56 - which getFounding() derives one for. |
| 828 | 1 | `public String getWorldKind()` | The world's kind as saved (0.7.121): "EARTH" on a city founded on the real Earth, null on a generated world's and on every save before 0.7.121. |
| 831 | 1 | `public boolean isOnEarth()` | Whether the save is a city on the real Earth (0.7.121): worldKind EARTH. |
| 834 | 1 | `public Double getEarthLat()` | The Earth's spot as saved, latitude in degrees (0.7.121); null on a generated world. |
| 837 | 1 | `public Double getEarthLon()` | ...its longitude. |
| 840 | 1 | `public String getEarthData()` | The Earth's data the city was drawn from, by identity ("earth-2:<hash>", 0.7.121); null on a generated world. |
| 843 | 1 | `public String getWorldPath()` | The path of the world beyond the city as saved (WN1): "HISTORICAL" or "RANDOM", null on a save from before it. |
| 846 | 1 | `public Long getPathSeed()` | The path's seed as saved (WN1); null on a save from before it. |
| 857 | 5 | `public String earthProblem()` | Why this save's world cannot be read here, or null (0.7.121): a kind this build does not know, or an Earth city whose spot is missing or whose data is not this build's or not here, or (0.7.127) that was saved before i... |
| 864 | 1 | `public String getCityName()` | The city's name as saved, or null on a save from before 0.7.10. |
| 875 | 1 | `public void setTreasuryMonth(double[] state)` |  |
| 876 | 1 | `public double[] getTreasuryMonth()` |  |
| 943 | 4 | `public void setCityPaperUnsettled(double cash, double discount)` |  |
| 947 | 1 | `public double getCityPaperUnsettled()` |  |
| 948 | 1 | `public double getCityDiscountUnsettled()` |  |
| 950 | 7 | `public void setTreasuryJournal(String[] labels, double[] amounts, String[] pendingLabels, double[] pendingAmounts)` |  |
| 957 | 1 | `public String[] getTreasuryJournalLabels()` |  |
| 958 | 1 | `public double[] getTreasuryJournalAmounts()` |  |
| 959 | 1 | `public String[] getTreasuryJournalPendingLabels()` |  |
| 960 | 1 | `public double[] getTreasuryJournalPendingAmounts()` |  |
| 961 | 1 | `public void setTreasuryRaisedPending(double v)` |  |
| 962 | 1 | `public double getTreasuryRaisedPending()` |  |
| 963 | 1 | `public void setRetiredGainPending(double v)` |  |
| 964 | 1 | `public double getRetiredGainPending()` |  |
| 965 | 1 | `public void setInterestBookedByKind(double[] v)` |  |
| 966 | 1 | `public double[] getInterestBookedByKind()` |  |
| 967 | 1 | `public void setCurveBook(double[][] v)` |  |
| 968 | 1 | `public double[][] getCurveBook()` |  |
| 981 | 1 | `public void setGovernmentMonth(double[] state)` |  |
| 982 | 1 | `public double[] getGovernmentMonth()` |  |
| 983 | 1 | `public String getSlotName()` |  |
| 986 | 5 | `public void stamp(String gameVersion, int saveFormat, long savedAt)` | Stamped at save time so a save always says which build wrote it. |
| 992 | 1 | `public String getGameVersion()` |  |
| 993 | 1 | `public int getSaveFormat()` |  |
| 994 | 1 | `public long getSavedAt()` |  |
| 995 | 1 | `public String getSavePairToken()` |  |
| 996 | 1 | `void setSavePairToken(String token)` |  |
| 997 | 1 | `public String getCityId()` |  |
| 998 | 1 | `void setCityId(String id)` |  |
| 999 | 1 | `String getTimelineId()` |  |
| 1000 | 1 | `java.util.Map<String, Integer> getTimelineAncestors()` |  |
| 1001 | 5 | `void setTimeline(String id, java.util.Map<String, Integer> ancestors)` |  |
| 1006 | 1 | `SavedTimeline.Origin getHistoryOrigin()` |  |
| 1007 | 1 | `void setHistoryOrigin(SavedTimeline.Origin origin)` |  |
| 1008 | 4 | `SavedTimeline.Session writeSession()` |  |
| 1012 | 1 | `void beginLoadedSession(String cityHash)` |  |
| 1013 | 1 | `void projectWriteSession(HistorySave history)` |  |
| 1018 | 3 | `java.util.List<SavedHistory.Reference> interpretedHistorySources()` |  |
| 1022 | 3 | `void setInterpretedHistorySources(java.util.List<SavedHistory.Reference> sources)` |  |
| 1030 | 6 | `String legacyCityId()` | Raw immutable founding fields, before getFounding's mutable legacy defaults are applied. |
| 1038 | 23 | `static String legacyCityId(Object[] founding)` | The same raw founding projection is available to streaming recording metadata, without rebuilding a city. |
| 1063 | 8 | `boolean hasRecordedSaveFailure(java.nio.file.Path target, int slot)` | Only failures about this original disk pair can veto honest legacy adoption. |
| 1072 | 1 | `public void setHouseholdSavings(double value)` |  |
| 1073 | 1 | `public double getHouseholdSavings()` |  |
| 1075 | 1 | `public void setLandOwned(double sqFt)` |  |
| 1076 | 1 | `public void setLandAllocatedSqFt(double sqFt)` |  |
| 1077 | 1 | `public void setLandFootprintSqFt(double sqFt)` |  |
| 1078 | 1 | `public void setLandBlocksPurchased(int blocks)` |  |
| 1079 | 1 | `public void setLandPricePerSqFt(double price)` |  |
| 1081 | 4 | `public void setLandWorks(double worksSqFt, double preparedSqFt)` | The works' ground and the foothill prepared (ET2): LandManager.getWorksSqFt() and getPreparedSqFt(). |
| 1086 | 1 | `public void setLandRuns(double runsSqFt)` | The runs' ground (ET4): LandManager.getRunsSqFt(). |
| 1088 | 1 | `public double getLandOwned()` |  |
| 1089 | 1 | `public Double getLandAllocatedSqFt()` |  |
| 1090 | 1 | `public Double getLandFootprintSqFt()` |  |
| 1091 | 1 | `public int getLandBlocksPurchased()` |  |
| 1092 | 1 | `public double getLandPricePerSqFt()` |  |
| 1094 | 1 | `public Double getLandWorksSqFt()` | The works' ground as saved (ET2), or null on a save without it: read from the standing buildings. |
| 1096 | 1 | `public Double getLandPreparedSqFt()` | The foothill prepared as saved (ET2), or null on a save without it. |
| 1098 | 1 | `public Double getLandRunsSqFt()` | The runs' ground as saved (ET4), or null on a save without it: read from the standing highways and railway lines. |
| 1100 | 1 | `public void setIncomeTaxRate(double rate)` |  |
| 1101 | 1 | `public void setPropertyTaxRate(double rate)` |  |
| 1103 | 1 | `public double getIncomeTaxRate()` |  |
| 1104 | 1 | `public double getPropertyTaxRate()` |  |
| 1106 | 3 | `public void setUnderConstruction(int[] underConstruction)` |  |
| 1111 | 3 | `public void setCash(double money)` | setters |
| 1115 | 3 | `public void setMonth(int month)` |  |
| 1119 | 3 | `public void setBuildingNum(int i)` |  |
| 1123 | 6 | `public void setBuildingQuantity(int index, long quantity)` |  |
| 1137 | 3 | `public void setDebt(List<Debt> debts)` |  |
| 1141 | 3 | `public void setProgress(double[] progress)` |  |
| 1145 | 3 | `public void setConstructionMaterials(long constructionMaterials)` |  |
| 1149 | 3 | `public void setPopulation(long population)` |  |
| 1152 | 3 | `public void setReports(boolean reports)` |  |
| 1165 | 4 | `public void setNotices(java.util.List<Notice> notices)` | The city's inbox. |
| 1171 | 4 | `public void setAlerts(java.util.List<Alerts.Standing> alerts, int taken)` | The alert row's standings and the month they were taken (UX3): copies, as the notices are, since a dismissal changes a live one. |
| 1177 | 3 | `public void setAlertStories(java.util.List<Inbox.AlertStory> stories)` | The alerts' stories (UX3): copies, for the same reason. |
| 1180 | 3 | `public void setGraphs(boolean graphs)` |  |
| 1184 | 4 | `public void setRecording(String id, boolean on)` | The recording's id (null: never recorded) and whether "Record this city" is on (TR1; see the field). |
| 1221 | 3 | `public GameFiles.Result saveGame(GameFiles files, int slot)` | Writes the save, and refuses to take the game down with it if it cannot. |
| 1225 | 3 | `GameFiles.Result saveGame(GameFiles files, int slot, java.util.function.Consumer<String> stage)` |  |
| 1229 | 28 | `private GameFiles.Result saveGameLocked(GameFiles files, int slot, java.util.function.Consumer<String> stage)` |  |
| 1276 | 10 | `public DataSave snapshot()` | A copy of this save for the writer thread (UP1, 2026-10-22): the object itself, shallow, plus a copy of every array or list DataSave mutates in place. |
| 1295 | 25 | `String describeUnwritable()` | Names the field that broke, if it can find it. |
| 1321 | 4 | `private void append(StringBuilder sb, String name, double value)` |  |

### construction, by id (lines 1328-1688)

| line | len | member | says |
|---:|---:|---|---|
| 1341 | 1 | `public void setStackOrder(int[] templateIds)` |  |
| 1342 | 1 | `public int[] getStackOrder()` |  |
| 1344 | 6 | `public void setConstructionById(long[] underConstruction, double[] progress, double[] materialsOwed, double[] contractValue)` |  |
| 1359 | 3 | `public void setAbroadOwedById(java.util.Map<Integer, Double> byId)` |  |
| 1364 | 1 | `public java.util.Map<Integer, Double> getAbroadOwedById()` | The points by template id, empty for a save with none abroad, null for a save from before the key. |
| 1373 | 3 | `public void setAbroadClaimById(java.util.Map<Integer, Double> byId)` |  |
| 1378 | 1 | `public java.util.Map<Integer, Double> getAbroadClaimById()` | The claims by template id, empty for a save with none abroad, null for a save from before the key. |
| 1387 | 3 | `public void setUnfittedById(java.util.Map<Integer, java.util.Map<String, Long>> byId)` |  |
| 1392 | 3 | `public java.util.Map<Integer, java.util.Map<String, Long>> getUnfittedById()` | The unfitted counts the save carries by template id, or an empty map for a save with none (every building fitted). |
| 1404 | 3 | `public void setLotsById(java.util.Map<Integer, java.util.List<BuildingsStacks.Lot>> byId)` |  |
| 1409 | 3 | `public java.util.Map<Integer, java.util.List<BuildingsStacks.Lot>> getLotsById()` | The lots the save carries by template id, or an empty map for a save with none (every building on site loose). |
| 1424 | 3 | `public void setLicenceFees(java.util.Map<Integer, Double> byId)` |  |
| 1428 | 3 | `public java.util.Map<Integer, Double> getLicenceFees()` |  |
| 1438 | 1 | `public double getPublicIpPending()` |  |
| 1440 | 1 | `public void setPublicIpPending(double amount)` | Stores the amount owed, null (no key in the file) for 0, a figure not finite or below 0 (R2c-P). |
| 1441 | 1 | `public double getPublicIpPaid()` |  |
| 1443 | 1 | `public void setPublicIpPaid(double amount)` | Stores the amount last paid, null (no key in the file) for 0, a figure not finite or below 0 (R2c-P). |
| 1445 | 3 | `public void setRecipeChoices(java.util.Map<Integer, java.util.List<String>> byId)` |  |
| 1450 | 3 | `public java.util.Map<Integer, java.util.List<String>> getRecipeChoices()` | The recipe choices the save carries by template id, or an empty map for a save with none (every building on its default). |
| 1464 | 4 | `public void setHomePay(double[] months, int month)` | Stores the walk's months and the month of the newest; null (no key in the file) with none. |
| 1470 | 1 | `public double[] getHomePayIndices()` | The walk's saved months, oldest first, or null for a save with none. |
| 1473 | 1 | `public int getHomePayMonth()` | The game month of the newest of getHomePayIndices(), 0 for a save with none. |
| 1482 | 3 | `public void setFittings(java.util.List<Fittings.Job> jobs)` | The jobs to write: a list of the caller's own copies (Fittings.view()), or none. |
| 1487 | 1 | `public java.util.List<Fittings.Job> getFittings()` | The fittings the save carries, or null for a save with none. |
| 1497 | 22 | **type** `public static final class ResearchRecord` | The city's research (R3; Research): the grants by field name, the posts the month struck by field name, the work piled by code and the discoveries found here by code with the month each was found, in the order found. |
| 1527 | 3 | `public void setResearch(Research r, double payroll, double costs)` | The research to write with the month's bill (EconomyManager.getResearchPayroll(), getResearchCosts()), or none: a city that has no grant, post, pile or find and no researcher this month writes no key. |
| 1532 | 25 | `public void setResearch(Research r, double payroll, double costs, double prizePaid)` | ...and with the prize the treasury paid the labs that month (R4), after the prize dials, the pots, the labs' piles, the city's shares and the idle counts, which Research gives. |
| 1559 | 1 | `public ResearchRecord getResearch()` | The research the save carries, or null for a save with none. |
| 1562 | 1 | `public boolean hasContractsById()` | False on a save that kept one order book for the whole city. |
| 1564 | 1 | `public void setContractRecords(java.util.List<BuildingManager.ContractRecord> records)` |  |
| 1566 | 1 | `public java.util.List<BuildingManager.ContractRecord> getContractRecords()` | Null on a save from before 0.7.19. |
| 1568 | 1 | `public void setFoundingEndowments(long endowments)` |  |
| 1570 | 1 | `public long getFoundingEndowments()` | The founding endowments as saved, or 1 on a save without the figure (FW9). |
| 1572 | 3 | `public void setFoundingSchools(FoundingSchools schools)` |  |
| 1576 | 1 | `public FoundingSchools getFoundingSchools()` | The founding schools as saved, or NONE on a save without them (EDU2). |
| 1579 | 1 | `public void setConstructionControl(ConstructionControl.State state)` | UP1: a copy - toState() is the control's own live state. |
| 1581 | 1 | `public ConstructionControl.State getConstructionControl()` | Null on a save from before 0.7.22 (format 27 and older). |
| 1583 | 1 | `public void setDecisionLog(java.util.List<DecisionLog.Entry> log)` |  |
| 1585 | 1 | `public java.util.List<DecisionLog.Entry> getDecisionLog()` | Null on a save from before 0.7.23 (format 28 and older). |
| 1587 | 1 | `public void setAutoBuild(AutoBuilder.State state)` |  |
| 1589 | 1 | `public AutoBuilder.State getAutoBuild()` | Null on a save from before 0.7.73. |
| 1591 | 1 | `public void setReserve(StrategicReserve.State state)` |  |
| 1593 | 1 | `public StrategicReserve.State getReserve()` | Null on a save from before 0.7.85. |
| 1595 | 1 | `public void setPowerBooks(UtilitiesHandler.PowerState state)` |  |
| 1597 | 1 | `public UtilitiesHandler.PowerState getPowerBooks()` | Null on a save from before PW1: the founding book. |
| 1599 | 1 | `public void setZoning(Zoning.State state)` |  |
| 1601 | 1 | `public Zoning.State getZoning()` | Null on a save from before 0.7.107, or with nothing zoned, no law and no forest cleared. |
| 1603 | 1 | `public void setLandmasses(Landmasses.State state)` |  |
| 1605 | 1 | `public Landmasses.State getLandmasses()` |  |
| 1607 | 1 | `public void setBridges(Bridges.State state)` |  |
| 1610 | 1 | `public Bridges.State getBridges()` | Null on a save from before ET6, and for a city with no bridge. |
| 1613 | 6 | `public void setWorldMarket(Integer year, double[] prices, double[] scales)` | The world market's solved year and state (WN3), copied: all three or none. |
| 1621 | 1 | `public Integer getWorldYear()` | The year the saved world last solved, or null on a save with no world market (older, or no world file). |
| 1624 | 1 | `public double[] getWorldPrices()` | The saved mill prices, good-major; null with no market. |
| 1627 | 1 | `public double[] getWorldScales()` | The saved supply scales; null with no market. |
| 1630 | 1 | `public void setWorldMoneys(double[] state)` | The world's moneys' state (WN4), copied; null for none. |
| 1633 | 1 | `public double[] getWorldMoneys()` | The saved world moneys (WorldMoneys.toSaveArray()); null on a save with none (older, or no world file). |
| 1636 | 1 | `public void setPolicyRates(double[] state)` | The eight central banks' policy rates' state (XR4), copied; null for none. |
| 1639 | 1 | `public double[] getPolicyRates()` | The saved policy rates (PolicyRates.toSaveArray()); null on a save with none (older, or no world file). |
| 1642 | 1 | `public void setPartnerTrade(PartnerTrade.State state)` | The city's trade by partner (WN3), the producer's fresh state. |
| 1645 | 1 | `public PartnerTrade.State getPartnerTrade()` | Null on a save with no world market. |
| 1647 | 1 | `public void setPortMonth(Ports.State state)` |  |
| 1649 | 1 | `public Ports.State getPortMonth()` | Null on a save from before 0.7.86. |
| 1652 | 3 | `public boolean hasConstructionById()` | False for a save written before the format changed. |
| 1656 | 3 | `public int getConstructionByIdLength()` |  |
| 1660 | 6 | `public long getUnderConstructionById(int templateId)` |  |
| 1667 | 6 | `public double getConstructionProgressById(int templateId)` |  |
| 1674 | 6 | `public double getContractValueById(int templateId)` |  |
| 1682 | 6 | `public double getMaterialsOwedById(int templateId)` | Zero on a save that has no record: its orders drew their material the day they were placed. |

### charged, not derived (lines 1689-1811)

| line | len | member | says |
|---:|---:|---|---|
| 1691 | 1 | `public void setPropertyTaxCharged(double value)` |  |
| 1692 | 1 | `public double getPropertyTaxCharged()` |  |
| 1694 | 1 | `public void setCityInterestAccrued(double value)` |  |
| 1695 | 1 | `public double getCityInterestAccrued()` |  |
| 1697 | 1 | `public void setCityForeignInterest(double value)` |  |
| 1698 | 1 | `public double getCityForeignInterest()` |  |
| 1700 | 1 | `public void setWorkforce(long workforce)` |  |
| 1703 | 1 | `public long getWorkforce()` | -1 when the save predates this field. |
| 1706 | 16 | `public void setCityLand(double[] centre, double[][] centreRects, double[][] holdings, double[][] partFields, double[][] convert...` | The city's land on the world, whole (0.7.57; on the block grid since 0.7.67, format 32): see land and ore above. |
| 1728 | 5 | `public void setCityLandRelief(double[] centre, double[][] holdings, double[][] offers)` | The city's ground by relief and shallow sea (ET1): the centre's, a row for each purchase and a row for each offer standing, each CityLand.RELIEF_AREAS figures in km2 (CityLand.centreReliefState(), holdingsReliefState(... |
| 1735 | 3 | `public void setLandOffersSellers(double[][] offers)` | Who sells each offer standing (WN5; LandMarket.getOffersSellersState()), a row for each of landOffers; null for none. |
| 1740 | 4 | `public void setLandBought(double[] km2, double[] usd)` | What the city has bought from each nation, in km2 and in thousands of US dollars (WN5; Game.getLandBoughtKm2()): a figure for each nation of the world file and index 0 for the purchases with no seller named; null for ... |
| 1746 | 1 | `public double[] getLandCentre()` | The centre's record: 24 wide in format 32, 25 (with a half-side) in format 31. |
| 1748 | 1 | `public double[][] getLandCentreRects()` | The centre's blocks (format 32). |
| 1750 | 1 | `public double[][] getLandHoldings()` | The purchases since, 31 wide (format 32). |
| 1752 | 1 | `public double[][] getLandPartFields()` | The fields held in part (format 32), or null. |
| 1754 | 1 | `public double[][] getLandConverted()` | A converted city's purchase history (format 32), or null. |
| 1756 | 1 | `public double[] getLandLanes()` | A format-31 save's lanes: read only to convert. |
| 1758 | 1 | `public double[][] getLandPurchases()` | A format-31 save's purchases, 28 wide: read only to convert. |
| 1759 | 1 | `public double[][] getLandOffers()` |  |
| 1761 | 1 | `public double[] getLandCentreRelief()` | The centre's dry ground by relief and shallow sea as saved (ET1), or null on a save from before: all flat. |
| 1763 | 1 | `public double[][] getLandHoldingsRelief()` | The purchases' relief, a row each in landHoldings' order, or null: all flat. |
| 1765 | 1 | `public double[][] getLandOffersRelief()` | The offers' relief, a row each in landOffers' order, or null: all flat. |
| 1767 | 1 | `public double[][] getLandOffersSellers()` | The offers' sellers, a row each in landOffers' order, or null: every offer the host's whole (WN5). |
| 1769 | 1 | `public double[] getLandBoughtKm2()` | The km2 bought from each nation (index 0: no seller named), or null for nothing bought (WN5). |
| 1771 | 1 | `public double[] getLandBoughtUsd()` | ...and the thousands of US dollars paid. |
| 1773 | 1 | `public int getNextOfferId()` | The next offer's id, 1 on a save that has none. |
| 1774 | 1 | `public double[] getDepletion()` |  |
| 1776 | 1 | `public void setOilDepletionAtSea(double tonnes)` |  |
| 1777 | 1 | `public void setDepletionByType(double[][] byType)` |  |
| 1779 | 1 | `public double[][] getDepletionByType()` | E by type as saved (0.7.110), a row per resource or null for the walk's reading; null on a save that carries none. |
| 1781 | 1 | `public Double getOilDepletionAtSea()` | The offshore pool's E as saved (0.7.93), or null on a save from before the two pools. |
| 1783 | 1 | `public void setLandOldWorldHoldings(int holdings)` |  |
| 1785 | 1 | `public Integer getLandOldWorldHoldings()` | How many holdings hold the old world's fields, as saved (0.7.99), or null on a save from before. |
| 1786 | 1 | `public double[] getWorldTotals()` |  |
| 1788 | 1 | `public Double getWorldSeaTheta()` | The world's sea level as stored, or null on a save from before 0.7.57. |
| 1790 | 1 | `public void setFreshRights(double units)` |  |
| 1792 | 1 | `public Double getFreshRights()` | The water rights as saved, or null on a save from before 0.7.59. |
| 1794 | 1 | `public void setWaterSettled(double[] state)` |  |
| 1796 | 1 | `public double[] getWaterSettled()` | The city's water as its last month settled it, or null on a save from before SW2. |
| 1798 | 1 | `public void setMapStamp(Long stamp)` |  |
| 1800 | 1 | `public Long getMapStamp()` | The city map's sidecar stamp, or null when the city had no map (or the save is from before 0.7.60). |
| 1803 | 1 | `public double[] getLandListing()` | An older save's nine parcels, read by nothing since 0.7.57 but kept to say what the save carried. |
| 1804 | 1 | `public void setLandMarketPrices(double[] state)` |  |
| 1805 | 1 | `public double[] getLandMarketPrices()` |  |
| 1807 | 1 | `public int getIronDeposits()` | An older save's pool of iron sites, 0 when it carries none: kept only as an obsolete save key. |
| 1809 | 1 | `public double getIronReserveTonnes()` | ...and its tonnes. |

### policy (lines 1812-3416)

| line | len | member | says |
|---:|---:|---|---|
| 1889 | 1 | `public void setBankRules(double[] state)` |  |
| 1890 | 1 | `public double[] getBankRules()` |  |
| 1893 | 1 | `public void setLargeExposures(java.util.Map<String, double[]> state)` |  |
| 1894 | 1 | `public java.util.Map<String, double[]> getLargeExposures()` |  |
| 1897 | 1 | `public void setCreditRules(double[] state)` |  |
| 1898 | 1 | `public double[] getCreditRules()` |  |
| 1899 | 1 | `public void setBankFunding(double[] state)` |  |
| 1900 | 1 | `public double[] getBankFunding()` |  |
| 1926 | 1 | `public void setSubsidisedSectors(java.util.List<String> keys)` |  |
| 1927 | 1 | `public java.util.List<String> getSubsidisedSectors()` |  |
| 1928 | 1 | `public void setSalesTax(SalesTaxLedger.State state)` |  |
| 1929 | 1 | `public SalesTaxLedger.State getSalesTax()` |  |
| 1930 | 1 | `public void setSectorOffsets(java.util.List<TaxPolicy.SectorOffsets> o)` |  |
| 1931 | 1 | `public java.util.List<TaxPolicy.SectorOffsets> getSectorOffsets()` |  |
| 1933 | 1 | `public void setTaxPolicyState(double[] state)` |  |
| 1934 | 1 | `public double[] getTaxPolicyState()` |  |
| 1936 | 1 | `public void setHouseholdBalance(double[] state)` |  |
| 1937 | 1 | `public double[] getHouseholdBalance()` |  |
| 1939 | 4 | `public void setHouseholdCells(String[] keys, double[] state)` |  |
| 1943 | 1 | `public String[] getHouseholdCellKeys()` |  |
| 1944 | 1 | `public double[] getHouseholdCells()` |  |
| 1946 | 1 | `public void setHungerMeasured(Double people)` |  |
| 1947 | 1 | `public Double getHungerMeasured()` |  |
| 1949 | 1 | `public void setOwnerFamilies(java.util.Map<String, Integer> line)` |  |
| 1950 | 1 | `public java.util.Map<String, Integer> getOwnerFamilies()` |  |
| 1951 | 1 | `public void setOwnerAdults(double adults)` |  |
| 1952 | 1 | `public double getOwnerAdults()` |  |
| 1954 | 1 | `public void setBankCash(double cash)` |  |
| 1955 | 1 | `public double getBankCash()` |  |
| 1957 | 1 | `public void setBankSecurities(Double value)` |  |
| 1958 | 1 | `public Double getBankSecurities()` |  |
| 1970 | 4 | `public void setBankDeposits(double household, double sector)` |  |
| 1974 | 1 | `public Double getBankHouseholdDeposits()` |  |
| 1975 | 1 | `public Double getBankSectorDeposits()` |  |
| 1988 | 1 | `public void setBankBranchesCapitalised(double n)` |  |
| 1989 | 1 | `public double getBankBranchesCapitalised()` |  |
| 2000 | 1 | `public void setBankProfitLastMonth(double v)` |  |
| 2001 | 1 | `public double getBankProfitLastMonth()` |  |
| 2005 | 1 | `public void setBankDepositRate(double v)` |  |
| 2006 | 1 | `public double getBankDepositRate()` |  |
| 2025 | 1 | `public void setForeignAccounts(double[] state)` |  |
| 2026 | 1 | `public double[] getForeignAccounts()` |  |
| 2031 | 1 | `public void setRateHistory(double[] ring)` |  |
| 2032 | 1 | `public double[] getRateHistory()` |  |
| 2044 | 1 | `public void setCentralBank(double[] state)` |  |
| 2045 | 1 | `public double[] getCentralBank()` |  |
| 2056 | 4 | `public void setTreasuryArrears(String[] keys, double[] amounts)` |  |
| 2060 | 1 | `public String[] getTreasuryArrearsKeys()` |  |
| 2061 | 1 | `public double[] getTreasuryArrearsAmounts()` |  |
| 2073 | 1 | `public void setForeignStanding(double[] state)` |  |
| 2074 | 1 | `public double[] getForeignStanding()` |  |
| 2082 | 1 | `public void setVaultFloor(double[] state)` |  |
| 2083 | 1 | `public double[] getVaultFloor()` |  |
| 2094 | 1 | `public void setCapitalFlows(double[] state)` |  |
| 2095 | 1 | `public double[] getCapitalFlows()` |  |
| 2100 | 1 | `public void setCapitalFlowsStopReason(String reason)` |  |
| 2101 | 1 | `public String getCapitalFlowsStopReason()` |  |
| 2111 | 1 | `public void setOutwardInvestment(double[] state)` |  |
| 2112 | 1 | `public double[] getOutwardInvestment()` |  |
| 2123 | 1 | `public void setEquity(String[] keys, double[] state)` |  |
| 2124 | 1 | `public String[] getEquityKeys()` |  |
| 2125 | 1 | `public double[] getEquity()` |  |
| 2129 | 1 | `public void setExchange(double[] state)` |  |
| 2130 | 1 | `public double[] getExchange()` |  |
| 2135 | 1 | `public void setExchangeState(Exchange.State state)` | UP1: a copy - toState() lists the exchange's own books. |
| 2136 | 1 | `public Exchange.State getExchangeState()` |  |
| 2154 | 1 | `public void setBankSolvency(double[] state)` |  |
| 2155 | 1 | `public double[] getBankSolvency()` |  |
| 2173 | 1 | `public void setHousingOccupancy(double[] state)` |  |
| 2174 | 1 | `public double[] getHousingOccupancy()` |  |
| 2190 | 1 | `public void setBankLastMonth(double[] state)` |  |
| 2191 | 1 | `public double[] getBankLastMonth()` |  |
| 2202 | 1 | `public void setBankPricingHistory(double[] state)` |  |
| 2203 | 1 | `public double[] getBankPricingHistory()` |  |
| 2214 | 1 | `public void setBankLateProfit(double value)` |  |
| 2215 | 1 | `public double getBankLateProfit()` |  |
| 2229 | 1 | `public void setBankAllowance(java.util.Map<String, double[]> state)` |  |
| 2230 | 1 | `public java.util.Map<String, double[]> getBankAllowance()` |  |
| 2241 | 1 | `public void setBankCapitalRecord(double[] state)` |  |
| 2242 | 1 | `public double[] getBankCapitalRecord()` |  |
| 2254 | 1 | `public void setBankMonthLines(double[] state)` |  |
| 2255 | 1 | `public double[] getBankMonthLines()` |  |
| 2256 | 1 | `public void setBankHeldBooks(Bank.HeldBooks state)` |  |
| 2257 | 1 | `public Bank.HeldBooks getBankHeldBooks()` |  |
| 2268 | 1 | `public void setBankStatementYear(double[] state)` |  |
| 2269 | 1 | `public double[] getBankStatementYear()` |  |
| 2281 | 1 | `public void setBankSheetYear(double[] state)` |  |
| 2282 | 1 | `public double[] getBankSheetYear()` |  |
| 2294 | 1 | `public void setBankPaidInOpening(Double value)` |  |
| 2295 | 1 | `public Double getBankPaidInOpening()` |  |
| 2296 | 1 | `public void setBankRetainedOpening(Double value)` |  |
| 2297 | 1 | `public Double getBankRetainedOpening()` |  |
| 2308 | 5 | `public void setBankPreferred(java.util.List<Bank.Preferred> blocks, double[] record)` |  |
| 2313 | 1 | `public java.util.List<Bank.Preferred> getBankPreferred()` |  |
| 2314 | 1 | `public double[] getBankPreferredRecord()` |  |
| 2326 | 1 | `public void setFund(TreasuryFund.State state)` | UP1: a copy - toState() lists the fund's own resolutions and orders. |
| 2327 | 1 | `public TreasuryFund.State getFund()` |  |
| 2332 | 1 | `public void setDebtMarket(double[] market)` |  |
| 2333 | 1 | `public double[] getDebtMarket()` |  |
| 2338 | 1 | `public void setAuctionTally(double[] tally)` |  |
| 2339 | 1 | `public double[] getAuctionTally()` |  |
| 2350 | 1 | `public void setPriceIndex(double[] state)` |  |
| 2351 | 1 | `public double[] getPriceIndex()` |  |
| 2364 | 1 | `public void setExpectations(double[] state)` |  |
| 2365 | 1 | `public double[] getExpectations()` |  |
| 2377 | 1 | `public void setWorldEconomy(double[] state)` |  |
| 2378 | 1 | `public double[] getWorldEconomy()` |  |
| 2393 | 1 | `public void setTradedExchangeRate(double rate)` |  |
| 2394 | 1 | `public double getTradedExchangeRate()` |  |
| 2404 | 1 | `public void setStruckRate(double rate)` |  |
| 2405 | 1 | `public double getStruckRate()` |  |
| 2419 | 1 | `public void setDenomination(double[] state)` |  |
| 2420 | 1 | `public double[] getDenomination()` |  |
| 2434 | 1 | `public void setPolicyRate(double rate)` |  |
| 2436 | 1 | `public Double getPolicyRate()` | The rate as saved, or null on a save that did not carry one. |
| 2445 | 1 | `public void setPolicyAutopilot(boolean on)` |  |
| 2446 | 1 | `public boolean getPolicyAutopilot()` |  |
| 2455 | 1 | `public void setPolicyRuleShadow(double shadow)` |  |
| 2456 | 1 | `public Double getPolicyRuleShadow()` |  |
| 2464 | 1 | `public void setPolicyAim(String name)` |  |
| 2465 | 6 | `public DebtManager.Aim getPolicyAim()` |  |
| 2478 | 1 | `public void setPegSpread(double spread)` |  |
| 2479 | 1 | `public double getPegSpread()` |  |
| 2492 | 1 | `public void setRolloverMode(String mode)` |  |
| 2494 | 5 | `public Rollover.Mode getRolloverMode()` | The setting as saved; MANUAL for an older save or a name this build does not know. |
| 2499 | 1 | `public void setRolloverLedger(double[] ledger)` |  |
| 2500 | 1 | `public double[] getRolloverLedger()` |  |
| 2501 | 1 | `public void setRolloverRecord(double[] record)` |  |
| 2502 | 1 | `public double[] getRolloverRecord()` |  |
| 2513 | 5 | `public void setRolloverCap(Auction.Cap cap)` |  |
| 2518 | 3 | `public Auction.Cap getRolloverCap()` |  |
| 2530 | 1 | `public void setLandPaidFromVault(boolean fromVault)` |  |
| 2531 | 1 | `public boolean getLandPaidFromVault()` |  |
| 2543 | 5 | `public void setLandMonth(double paid, double[] abroad)` |  |
| 2548 | 1 | `public double getLandPaidSinceThePress()` |  |
| 2549 | 1 | `public double[] getLandAbroadSinceThePress()` |  |
| 2561 | 1 | `public void setInflationTarget(double target)` |  |
| 2563 | 1 | `public Double getInflationTarget()` | The target as saved, or null on a save from before the dial. |
| 2573 | 1 | `public void setPolicyStrictness(String name)` |  |
| 2575 | 1 | `public DebtManager.Strictness getPolicyStrictness()` | The strictness as saved; STANDARD for an older save or a name this build does not know. |
| 2586 | 1 | `public void setQeTargetShare(double share)` |  |
| 2587 | 1 | `public double getQeTargetShare()` |  |
| 2596 | 1 | `public void setHoldingsRules(double[] state)` |  |
| 2597 | 1 | `public double[] getHoldingsRules()` |  |
| 2610 | 1 | `public void setAdvancesCeilingMonths(double months)` |  |
| 2612 | 1 | `public Double getAdvancesCeilingMonths()` | The ceiling as saved, or null on a save from before the dial. |
| 2623 | 1 | `public void setHouseholdPaperRatio(double ratio)` |  |
| 2624 | 1 | `public double getHouseholdPaperRatio()` |  |
| 2646 | 1 | `public void setBondMarket(BondMarket.State state)` | UP1: a copy - toState() lists the market's own bonds and books. |
| 2647 | 1 | `public BondMarket.State getBondMarket()` |  |
| 2648 | 1 | `public void setBondWrittenOff(java.util.Map<String, Double> totals)` |  |
| 2649 | 1 | `public java.util.Map<String, Double> getBondWrittenOff()` |  |
| 2650 | 1 | `public void setHouseholdBondRatio(double ratio)` |  |
| 2651 | 1 | `public double getHouseholdBondRatio()` |  |
| 2652 | 1 | `public void setHouseholdBondsByCell(java.util.Map<String, java.util.Map<String, Double>> byCell)` |  |
| 2653 | 1 | `public java.util.Map<String, java.util.Map<String, Double>> getHouseholdBondsByCell()` |  |
| 2664 | 4 | `public void setBuybackUnsettled(double households, double abroad)` |  |
| 2668 | 1 | `public double getBuybackToHouseholdsUnsettled()` |  |
| 2669 | 1 | `public double getBuybackAbroadUnsettled()` |  |
| 2693 | 1 | `public void setCarsPerHousehold(double v)` |  |
| 2694 | 1 | `public double getCarsPerHousehold()` |  |
| 2707 | 1 | `public void setTransitBill(double v)` |  |
| 2708 | 1 | `public double getTransitBill()` |  |
| 2717 | 5 | `public void setHandOn(double publicPay, double pensions, double wageTax)` |  |
| 2722 | 1 | `public double getHandOnPublicPay()` |  |
| 2723 | 1 | `public double getHandOnPensions()` |  |
| 2724 | 1 | `public double getHandOnWageTax()` |  |
| 2736 | 1 | `public void setCaptiveShare(double v)` |  |
| 2737 | 1 | `public double getCaptiveShare()` |  |
| 2738 | 1 | `public void setFuelPerJourney(double v)` |  |
| 2739 | 1 | `public double getFuelPerJourney()` |  |
| 2750 | 1 | `public void setHouseholdFuel(double[] v)` |  |
| 2751 | 1 | `public double[] getHouseholdFuel()` |  |
| 2760 | 1 | `public void setHomeFuelSale(double[] v)` |  |
| 2761 | 1 | `public double[] getHomeFuelSale()` |  |
| 2773 | 1 | `public void setHouseholdGraduates(double[] v)` |  |
| 2774 | 1 | `public double[] getHouseholdGraduates()` |  |
| 2790 | 1 | `public void setEstateCustody(EstateCustody.State state)` |  |
| 2791 | 1 | `public EstateCustody.State getEstateCustody()` |  |
| 2792 | 1 | `public void setUnbackedCustodyPaper(double face)` |  |
| 2793 | 1 | `public double getUnbackedCustodyPaper()` |  |
| 2794 | 1 | `public void setSecuredHouseholdTaxes(double[] state)` |  |
| 2795 | 1 | `public double[] getSecuredHouseholdTaxes()` |  |
| 2796 | 1 | `public void setSecuredForeignTaxes(double[] state)` |  |
| 2797 | 1 | `public double[] getSecuredForeignTaxes()` |  |
| 2798 | 1 | `public void setHouseholdInvestmentTaxes(double[] state)` |  |
| 2799 | 1 | `public double[] getHouseholdInvestmentTaxes()` |  |
| 2802 | 1 | `public void setHouseholdFlows(double[] v)` |  |
| 2803 | 1 | `public double[] getHouseholdFlows()` |  |
| 2811 | 1 | `public void setHouseholdParkingBilled(double v)` |  |
| 2812 | 1 | `public double getHouseholdParkingBilled()` |  |
| 2819 | 1 | `public void setHomePower(HomePower.State state)` |  |
| 2820 | 1 | `public HomePower.State getHomePower()` |  |
| 2824 | 1 | `public void setHouseholdPowerBilled(double v)` |  |
| 2825 | 1 | `public double getHouseholdPowerBilled()` |  |
| 2829 | 1 | `public void setHouseholdPowerUnpaid(double v)` |  |
| 2830 | 1 | `public double getHouseholdPowerUnpaid()` |  |
| 2834 | 1 | `public void setHouseholdPowerByRow(double[] v)` |  |
| 2835 | 1 | `public double[] getHouseholdPowerByRow()` |  |
| 2837 | 1 | `public void setRememberedCommute(double v)` |  |
| 2838 | 3 | `public double getRememberedCommute()` |  |
| 2851 | 1 | `public void setCostOfLiving(double v)` |  |
| 2852 | 1 | `public double getCostOfLiving()` |  |
| 2865 | 1 | `public void setBankTaxCharged(double v)` |  |
| 2866 | 1 | `public double getBankTaxCharged()` |  |
| 2870 | 1 | `public void setRentWeight(double weight)` | What the landlords billed this month - see FamilyModel.setRentWeight(). |
| 2871 | 1 | `public double getRentWeight()` |  |
| 2891 | 1 | `public void setRentWeightStudio(double weight)` |  |
| 2892 | 1 | `public double getRentWeightStudio()` |  |
| 2894 | 4 | `public void setConstructionShedding(int month, double points)` |  |
| 2898 | 1 | `public int getConstructionShedMonth()` |  |
| 2899 | 1 | `public double getConstructionShedPoints()` |  |
| 2901 | 3 | `public void setDemolitions(java.util.List<DemolitionLog.Entry> entries)` |  |
| 2904 | 1 | `public java.util.List<DemolitionLog.Entry> getDemolitions()` |  |
| 3102 | 1 | `public void setLicences(double[] a)` | UP1: a copy, not the live head counts - PopulationManager hands out its own arrays. |
| 3103 | 1 | `public double[] getLicences()` |  |
| 3104 | 1 | `public void setEducation(double[] a)` |  |
| 3105 | 1 | `public double[] getEducation()` |  |
| 3107 | 1 | `public void setLabour(double[] a)` |  |
| 3108 | 1 | `public double[] getLabour()` |  |
| 3109 | 1 | `public void setPopulationWageTotals(double[] a)` |  |
| 3110 | 1 | `public double[] getPopulationWageTotals()` |  |
| 3111 | 1 | `public void setWantedPosts(double[] a)` |  |
| 3112 | 1 | `public double[] getWantedPosts()` |  |
| 3114 | 1 | `public void setSkilledWorkforce(double[] a)` | UP1: a copy, not the live head counts. |
| 3115 | 1 | `public double[] getSkilledWorkforce()` |  |
| 3117 | 1 | `public void setCohorts(double[] a)` |  |
| 3118 | 1 | `public double[] getCohorts()` |  |
| 3121 | 1 | `public void setBandNames(String[] names)` |  |
| 3123 | 1 | `public String[] getBandNames()` | Null on a save from before the names travelled: read it as LEGACY_BANDS. |
| 3137 | 1 | `public void setShapeNames(String[] names)` |  |
| 3138 | 1 | `public String[] getShapeNames()` |  |
| 3139 | 1 | `public void setFamilies(double[] a)` |  |
| 3140 | 1 | `public double[] getFamilies()` |  |
| 3141 | 1 | `public void setMigration(double[] a)` |  |
| 3142 | 1 | `public double[] getMigration()` |  |
| 3143 | 1 | `public void setUnemployment(double[] a)` |  |
| 3144 | 1 | `public double[] getUnemployment()` |  |
| 3145 | 1 | `public void setSickness(double[] a)` |  |
| 3146 | 1 | `public double[] getSickness()` |  |
| 3147 | 1 | `public void setSicknessAcute(double[] a)` |  |
| 3148 | 1 | `public double[] getSicknessAcute()` |  |
| 3149 | 1 | `public void setCrime(double[] a)` |  |
| 3150 | 1 | `public double[] getCrime()` |  |
| 3151 | 1 | `public void setHealth(double[] a)` |  |
| 3152 | 1 | `public double[] getHealth()` |  |
| 3153 | 1 | `public void setCausesOfDeath(double[] a)` |  |
| 3154 | 1 | `public double[] getCausesOfDeath()` |  |
| 3155 | 1 | `public void setKidneyPool(double[] a)` |  |
| 3156 | 1 | `public double[] getKidneyPool()` |  |
| 3157 | 1 | `public void setHealthcare(double[] a)` |  |
| 3158 | 1 | `public double[] getHealthcare()` |  |
| 3159 | 1 | `public void setHealthcareAccess(double[] a)` |  |
| 3160 | 1 | `public double[] getHealthcareAccess()` |  |
| 3190 | 1 | `public void setSectorLossMonths(java.util.Map<String, Integer> m)` |  |
| 3191 | 1 | `public java.util.Map<String, Integer> getSectorLossMonths()` |  |
| 3192 | 1 | `public void setSectorOperatingLossMonths(java.util.Map<String, Integer> m)` |  |
| 3193 | 1 | `public java.util.Map<String, Integer> getSectorOperatingLossMonths()` |  |
| 3194 | 1 | `public void setPopulationTrend(java.util.List<Long> l)` |  |
| 3195 | 1 | `public java.util.List<Long> getPopulationTrend()` |  |
| 3206 | 1 | `public void setBuildersWork(java.util.List<Double> l)` |  |
| 3207 | 1 | `public java.util.List<Double> getBuildersWork()` |  |
| 3208 | 1 | `public void setBuildersOwedAfterAdvance(Double v)` |  |
| 3209 | 1 | `public Double getBuildersOwedAfterAdvance()` |  |
| 3220 | 1 | `public void setUsedCarPrice(Double v)` |  |
| 3221 | 1 | `public Double getUsedCarPrice()` |  |
| 3222 | 1 | `public void setCityCapitalSpending(double v)` |  |
| 3223 | 1 | `public double getCityCapitalSpending()` |  |
| 3241 | 1 | `public void setCityMaintenancePaid(double v)` |  |
| 3242 | 1 | `public double getCityMaintenancePaid()` |  |
| 3258 | 1 | `public void setLastInvestment(java.util.Map<String, String> m)` |  |
| 3259 | 1 | `public java.util.Map<String, String> getLastInvestment()` |  |
| 3260 | 1 | `public void setMonthlyMaterialImports(double v)` |  |
| 3261 | 1 | `public double getMonthlyMaterialImports()` |  |
| 3262 | 1 | `public void setMonthlyMaterialImportBill(double v)` |  |
| 3263 | 1 | `public double getMonthlyMaterialImportBill()` |  |
| 3264 | 1 | `public void setMaterialsConsumed(long v)` |  |
| 3265 | 1 | `public long getMaterialsConsumed()` |  |
| 3274 | 1 | `public void setSubsidyPaid(java.util.Map<String, Double> v)` |  |
| 3275 | 1 | `public java.util.Map<String, Double> getSubsidyPaid()` |  |
| 3285 | 1 | `public void setHouseholdStatement(double[] v)` |  |
| 3286 | 1 | `public double[] getHouseholdStatement()` |  |
| 3288 | 4 | `public void setBuilds(java.util.List<BuildLog.Entry> entries)` |  |
| 3292 | 1 | `public java.util.List<BuildLog.Entry> getBuilds()` |  |
| 3294 | 3 | `public void setWriteOffTotals(java.util.Map<String, Double> totals)` |  |
| 3297 | 1 | `public java.util.Map<String, Double> getWriteOffTotals()` |  |
| 3299 | 3 | `public void setRestructureCounts(java.util.Map<String, Integer> counts)` |  |
| 3302 | 1 | `public java.util.Map<String, Integer> getRestructureCounts()` |  |
| 3304 | 3 | `public void setBlockedMonths(java.util.Map<String, Integer> months)` |  |
| 3307 | 1 | `public java.util.Map<String, Integer> getBlockedMonths()` |  |
| 3309 | 3 | `public void setCreditStatements(java.util.Map<String, double[]> statements)` |  |
| 3312 | 1 | `public java.util.Map<String, double[]> getCreditStatements()` |  |
| 3314 | 1 | `public void setMortgageRepaid(java.util.Map<String, Double> repaid)` |  |
| 3315 | 1 | `public java.util.Map<String, Double> getMortgageRepaid()` |  |
| 3317 | 1 | `public void setInsuranceClaims(java.util.Map<String, Double> claims)` |  |
| 3318 | 1 | `public java.util.Map<String, Double> getInsuranceClaims()` |  |
| 3320 | 1 | `public void setInsurancePremiums(double premiums)` |  |
| 3321 | 1 | `public double getInsurancePremiums()` |  |
| 3323 | 1 | `public void setNationalAccounts(double[] state)` |  |
| 3324 | 1 | `public double[] getNationalAccounts()` |  |
| 3326 | 1 | `public void setGdpRolling(List<Double> months)` |  |
| 3327 | 1 | `public List<Double> getGdpRolling()` |  |
| 3337 | 3 | `public int getUnderConstructionLength()` | Null-safe, because new saves no longer write the legacy arrays at all. |
| 3340 | 3 | `public int getUnderConstruction(int index)` |  |
| 3343 | 3 | `public double getCash()` |  |
| 3347 | 3 | `public int getMonth()` |  |
| 3351 | 3 | `public long getBuildingQuantity(int index)` |  |
| 3355 | 3 | `public int getBuildingsLength()` |  |
| 3359 | 3 | `public JsonArray getDebt()` |  |
| 3364 | 3 | `public void setBusinessDebt(List<BusinessDebt> loans)` | All instrument fields, including BF1 retirementClaim, go out and back through the loan JSON. |
| 3368 | 3 | `public JsonArray getBusinessDebt()` |  |
| 3372 | 3 | `public int getProgressLength()` |  |
| 3376 | 3 | `public double getProgress(int index)` |  |
| 3380 | 3 | `public long getConstructionMaterials()` |  |
| 3384 | 3 | `public long getPopulation()` |  |
| 3387 | 3 | `public boolean getReports()` |  |
| 3390 | 3 | `public java.util.List<Notice> getNotices()` |  |
| 3394 | 3 | `public java.util.List<Alerts.Standing> getAlerts()` | The alert row's standings, or null in a save from before it (UX3). |
| 3398 | 3 | `public int getAlertsTaken()` | The month the standings were last taken, 0 before the first (UX3). |
| 3402 | 3 | `public java.util.List<Inbox.AlertStory> getAlertStories()` | The alerts' stories, or null in a save from before the alert row (UX3). |
| 3405 | 3 | `public boolean getGraphs()` |  |
| 3409 | 3 | `public String getRecordingId()` | The recording's id, or null in a city never recorded and in a save from before TR1. |
| 3413 | 3 | `public boolean isRecording()` | Whether the city was recording when it was saved; false in a save from before TR1. |

