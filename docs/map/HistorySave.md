# HistorySave.java - 2,680 lines · 106 methods · 6 constants · model

`ham/citybuildersim/HistorySave.java` - generated 2026-12-14 by CodeMap; line numbers are as of that run.

> Every month the city has ever lived, one number at a time.
> 
> WHY THE SERIES ARE NAMED FIELDS AND NOT A MAP
> 
> A Map<String, List<Double>> would be shorter and would let a series be added
> without touching anything. It is not used, and the reason is on disk: this
> class IS the file format. Gson matches JSON to fields BY NAME, so a history
> written before a series existed still loads into this build - the missing
> list simply stays empty - and a history written by this build still loads
> into an older one, which ignores what it does not recognise. Moving to a map
> would change the shape of every history file ever written and break both
> directions at once, to save a few lines.
> 
> WHAT A SHORT SERIES MEANS
> 
> It means the city was ALIVE before that number was being kept, so the series
> lines up with the END of the month axis and not the start. A save from before
> sickness was recorded has 400 months and no sick rate; play ten more and it
> has 410 months and ten sick rates, describing months 401-410. aligned() is
> the only correct way to read one, and the graph goes through it - drawing a
> short series from the left would silently place the last decade's data in the
> founding years.
> 
> WHAT IS NOT HERE
> 
> Anything derivable. Unemployment is workforce and jobs, GDP per capita is GDP
> and population, the average wage is the wage bill and the workforce. Storing
> a derived series would double the file to hold numbers that can disagree with
> the ones they came from, and the first time they did, nothing would say which
> was right. Derived() computes them on the way to the screen.
> 
> PAST FIVE HUNDRED YEARS, A YEAR TO A POINT (0.7.55)
> 
> Jerus: "at the 500y mark, past data starts converting to yearly figures,
> but always keep 500 recent years in monthly". The newest MONTHLY_KEPT
> months stay a month to an entry; a calendar year all of whose months are
> older than those folds into one entry (foldOldYears(), at the end of every
> recordMonth()), each series by the rule the year book reads it by
> (YearBook.kindOf()): a flow's months ADDED, a level's LAST month, a rate's
> months AVERAGED. The fold's entry sits on the axis at its year's last
> month, and foldedMonths says how many months each folded entry holds - the
> first yearlyPoints() entries are years, every one after is a month. A
> history from before 0.7.55 has no foldedMonths and is all months, as it
> always was.
> 
> READ A MONTH AT A TIME. aligned() hands a folded year's flow back as its
> monthly average - the year's sum over its months - so a chart's line, a
> per-head figure and a rolling year all read one unit across the boundary;
> a level is its year's end and a rate its year's average, as stored. What
> needs the sum itself (total(), runningTotal(), recentTotal(), worstYear())
> reads the stored figures, and monthsIn() says what each entry weighs.

**Uses:** [YearBook](YearBook.md) (8), [AgeBand](AgeBand.md) (7), [PartnerTrade](PartnerTrade.md) (6), [PriceIndex](PriceIndex.md) (6), [DebtStatistics](DebtStatistics.md) (5), [Crime](Crime.md) (4), [Game](Game.md) (4), [PriceLevel](PriceLevel.md) (4), [FamilyStructure](FamilyStructure.md) (3), [ResearchCatalog](ResearchCatalog.md) (3), [WorldMoneys](WorldMoneys.md) (3), [Equity](Equity.md) (3), [CityCalendar](CityCalendar.md) (3), [PowerView](PowerView.md) (2), [LicenceFees](LicenceFees.md) (2), [GameFiles](GameFiles.md) (2), [EconomyManager](EconomyManager.md) (1), [NationalAccounts](NationalAccounts.md) (1), [PopulationManager](PopulationManager.md) (1), [PopulationCohorts](PopulationCohorts.md) (1), [Migration](Migration.md) (1), [LabourMarket](LabourMarket.md) (1), [JobType](JobType.md) (1), [WageBand](WageBand.md) (1), [Education](Education.md) (1), [Good](Good.md) (1), [ForeignAccounts](ForeignAccounts.md) (1), [Nations](Nations.md) (1), [PolicyRates](PolicyRates.md) (1), [Bank](Bank.md) (1)... and 10 more

**Used by (72):** [Alerts](Alerts.md), [AlertsCheck](AlertsCheck.md), [BankScreen](BankScreen.md), [BooksPanelCheck](BooksPanelCheck.md), [BuildAdvice](BuildAdvice.md), [BuybackCheck](BuybackCheck.md), [CentralBankScreen](CentralBankScreen.md), [ChartCheck](ChartCheck.md), [ChartModel](ChartModel.md), [ChildcareCheck](ChildcareCheck.md), [CityMeasures](CityMeasures.md), [ClockCheck](ClockCheck.md), [CpiCoverageFinding](CpiCoverageFinding.md), [DeathRecordCheck](DeathRecordCheck.md), [DebtExchangeCheck](DebtExchangeCheck.md), [DemoCap](DemoCap.md), [DenominationCheck](DenominationCheck.md), [EconomyManager](EconomyManager.md), [EconomyPage](EconomyPage.md), [FinancesPanelCheck](FinancesPanelCheck.md), [FinancesScreen](FinancesScreen.md), [FundScreen](FundScreen.md), [FundView](FundView.md), [Game](Game.md), [GovernmentPlayerCheck](GovernmentPlayerCheck.md), [GovernmentScreen](GovernmentScreen.md), [GovernmentView](GovernmentView.md), [GovernmentViewCheck](GovernmentViewCheck.md), [HeldQuotesCheck](HeldQuotesCheck.md), [HistoryCheck](HistoryCheck.md), [HistoryScreen](HistoryScreen.md), [HouseholdMemoryCheck](HouseholdMemoryCheck.md), [Inbox](Inbox.md), [InboxCheck](InboxCheck.md), [InterestAbroadCheck](InterestAbroadCheck.md), [KeptBench](KeptBench.md), [KeptCheck](KeptCheck.md), [LandScreen](LandScreen.md), [LicenceFeesCheck](LicenceFeesCheck.md), [PartnersCheck](PartnersCheck.md), [PeopleScreen](PeopleScreen.md), [PolicyScreen](PolicyScreen.md), [PowerViewCheck](PowerViewCheck.md), [PriceLevelCheck](PriceLevelCheck.md), [PublicLicenceCheck](PublicLicenceCheck.md), [Rankings](Rankings.md), [RankingsCheck](RankingsCheck.md), [ReadPathCheck](ReadPathCheck.md), [Recording](Recording.md), [ReplayCheck](ReplayCheck.md), [ReplayCity](ReplayCity.md), [ReplayGraphLayer](ReplayGraphLayer.md), [ReplayGraphs](ReplayGraphs.md), [ResearchViewCheck](ResearchViewCheck.md), [SaveCompatibilityCheck](SaveCompatibilityCheck.md), [SaveConversions](SaveConversions.md), [SaveFileCheck](SaveFileCheck.md), [SaveSlotCheck](SaveSlotCheck.md), [SaveWriter](SaveWriter.md), [SavedCities](SavedCities.md), [SavedHistory](SavedHistory.md), [ScaleCheck](ScaleCheck.md), [SectorScreen](SectorScreen.md), [ServicesScreen](ServicesScreen.md), [TradeScreen](TradeScreen.md), [UiProbe](UiProbe.md), [UserInterface](UserInterface.md), [VaultTable](VaultTable.md), [VaultView](VaultView.md), [WorldMoneysCheck](WorldMoneysCheck.md), [YearBook](YearBook.md), [YearBookCheck](YearBookCheck.md)

## Sections

| line | section |
|---:|---|
| 89 | · THE AXIS |
| 120 | · money |
| 140 | · people |
| 181 | · what throttles |
| 198 | · prices |
| 209 | · the edge |
| 272 | · money and credit |
| 317 | · what the bank could carry, and how hard |
| 356 | · the price of money (0.7.7) |
| 371 | · the bank's capital (0.7.8) |
| 400 | · the budget |
| 416 | · housing |
| 426 | · school and care |
| 432 | · outside the families |
| 461 | · THE CENTRAL BANK, 0.7.0. The Money page's year and the year book's: |
| 475 | · THE LONG SICK, 2026-09-11. How many have been sick more than two |
| 483 | · THE HOUSEHOLDS, BY SHAPE, 2026-09-11. Jerus: a record of how many |
| 493 | · WHO DIED, 2026-09-11. The month's dead by age band, and how many of |
| 509 | · CRIME, THE POLICE AND THE PRISONS, 2026-09-11 (night). The rate a |
| 533 | · what runs out |
| 537 | · the market |
| 561 | · the sectors (0.7.4) |
| 581 | · the world's moneys (WN4, 2026-10-30) |
| 605 | · the research (R5, 2026-11-06) |
| 652 | · the trade by partner (WN3, 2026-10-28) |
| 671 | · GDP in layers (0.7.6) |
| 688 | · the city's fund (0.7.39) |
| 704 | · the new price model, read (0.7.45) |
| 770 | RECORDING |
| 866 | · · the edge |
| 898 | · · money and credit |
| 963 | · · the budget |
| 973 | · · housing |
| 979 | · · school and care |
| 986 | · · outside the families |
| 1034 | · · what runs out |
| 1038 | · · the market |
| 1051 | · · the sectors |
| 1059 | · · the new price model, read (0.7.45) |
| 1082 | · · the research (R5) |
| 1098 | · · the city's fund (0.7.39) |
| 1110 | THE FOLD (0.7.55) |
| 1692 | READING |
| 1870 | · a series' record, counted (0.7.9) |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 118 | `HistorySave.MONTHLY_KEPT` | `6_000` | Months kept a month to an entry, the newest: five hundred years (0.7.55). |
| 603 | `HistorySave.WORLD_CYCLE` | `"worldCycle", WORLD_RISK_OFF = "worldRiskOff"` | The dollar cycle's series and the risk-off's. |
| 647 | `HistorySave.RESEARCH_SPEND` | `"researchSpend"` | The month's research bill and prizes paid, the city's money. |
| 650 | `HistorySave.EQUIPMENT_FITTED` | `"equipmentFitted"` | The share of the equipment standing that is fitted, 0 to 1; begins when there is equipment to count. |
| 1226 | `HistorySave.LONG_SERIES` | `java.util.Set.of("jobs", "workforce", "outOfWork", "population", "births", "d...` | The series kept as whole numbers, a List<Long> each: what appendMonth() adds as longs to an empty one. |
| 1248 | `HistorySave.SHARE_PRICE_DIGITS` | `6` | Share prices are recorded to six significant figures: a consolidated company's price per founding share is far under a ten-thousandth (C5); and, since EP1, so are the wage, the rent and the prices of food, materials, ... |

## Fields (state)

| line | field | says |
|---:|---|---|
| 96 | `private List<Integer> month` |  |
| 99 | `private String savePairToken` | The city/history write this snapshot belongs to (SAVE1); absent in legacy files. |
| 101 | `private String cityId` | The founded city whose observations these are; absent in legacy files. |
| 104 | `private transient boolean untrusted` | A restored history whose ownership or ordering failed validation; catching up cannot repair it. |
| 115 | `private List<Integer> foldedMonths` | How many months each folded year holds, oldest first (0.7.55): the first foldedMonths.size() entries of the axis, and of every series lined up with it, are years - see PAST FIVE HUNDRED YEARS above. |
| 121 | `private List<Double> cash` |  |
| 122 | `private List<Double> gdp` |  |
| 123 | `private List<Double> debt` |  |
| 124 | `private List<Double> interestRate` |  |
| 127 | `private List<Double> revenue` | Government revenue and what it kept, both monthly. |
| 128 | `private List<Double> surplus` |  |
| 131 | `private List<Double> retiredGain` | The gain (loss) on debt retired, monthly (CD4, CD3's ★5): the surplus carries it and spending does not, so a year's spending is revenue less the surplus PLUS this - without it the year netted a buyback's gain into spe... |
| 134 | `private List<Double> debtExchange` | The exchange gain (loss) on the city's foreign-currency debt, monthly (CD7): the surplus carries it and spending does not, and no cash moved on it, so the rollover's netting and the fund's pay-in read the surplus LESS... |
| 138 | `private List<Double> cityCapital` | The city's capital spending, monthly (ASH3, Ashbourne finding 10): what it paid for buildings and works (NationalAccounts.getCapitalSpending()). |
| 141 | `private List<Long> jobs` |  |
| 142 | `private List<Long> workforce` |  |
| 151 | `private List<Long> outOfWork` | The people out of work - the labour force less the posts FILLED, the People screen's figure (PopulationManager.getUnemployed()). |
| 152 | `private List<Long> population` |  |
| 155 | `private List<Long> births` | The four flows that move the population, and only these four move it. |
| 156 | `private List<Long> deaths` |  |
| 157 | `private List<Long> arrivals` |  |
| 158 | `private List<Long> departures` |  |
| 161 | `private List<Double> totalWage` | The wage BILL, not the average - the average needs the workforce too. |
| 164 | `private List<Double> minimumWage` | The dial the player sets, and what the labour market did with it. |
| 174 | `private List<Double> unskilledPremium` | What an unskilled hour costs relative to its base, and how much of the workforce has any training at all. |
| 175 | `private List<Double> skilledShare` |  |
| 178 | `private List<Double> schoolCoverage` | The schools: how much of the basic ladder is covered, and what it costs. |
| 179 | `private List<Double> schoolBill` |  |
| 182 | `private List<Double> energyRatio` |  |
| 183 | `private List<Double> waterRatio` |  |
| 184 | `private List<Double> roadRatio` |  |
| 185 | `private List<Double> sickRate` |  |
| 186 | `private List<Double> careCoverage` |  |
| 196 | `private List<Double> outbreak` | The outbreak running, as extra absence on top of what the city's care explains (Health.getOutbreakSeverity()); 0 between outbreaks. |
| 204 | `private List<Double> landPrice` | What the world asks the city for a square foot of ground, in thousands of US DOLLARS since 0.7.6 (LandManager.getGroundUsdPerSqFt()); the months an older save recorded are local money, and stay as recorded. |
| 205 | `private List<Double> foodPrice` |  |
| 206 | `private List<Double> materialsPrice` |  |
| 207 | `private List<Double> orePrice` |  |
| 222 | `private List<Double> fxRate` |  |
| 229 | `private List<Double> fxParity` | Parity beside the rate (0.7.35): where a basket costs the same here and abroad, in the rate's own units (ForeignAccounts.getParity()), so the Trade tab can draw the two on one chart. |
| 237 | `private List<Double> fxFair` | The fundamentals' level beside the rate (XR1, 2026-10-21): where parity's trend and the real gap, the balance and the cover put the D$ before the market and the interventions (ForeignAccounts.getFairLevel()), in the r... |
| 243 | `private List<Double> fxMarket` | ...and how far the rate sat from that level, a fraction, positive weaker (ForeignAccounts.deviationFromFair()): the market's swing and the interventions, a ratio and not money. |
| 251 | `private List<Double> fxShadow` | The shadow rate (XR2, 2026-10-22): where the float's rule put the D$ at the month's reprice, in the rate's own units (ForeignAccounts .getShadowRate()) - the rate itself under Lean and Float, the rate the hold is set ... |
| 257 | `private List<Double> fxCover` | ...and the vault's cover, in months of imports (ForeignAccounts .importCover(), at most 99): the hold's reserve, beside the shadow. |
| 258 | `private List<Double> reservesUsd` |  |
| 259 | `private List<Double> foreignDebtUsd` |  |
| 260 | `private List<Double> currentAccount` |  |
| 261 | `private List<Double> exportsAbroad` |  |
| 262 | `private List<Double> importsAbroad` |  |
| 264 | `private List<Double> ipCharges` | Imported patent services, local money, already inside importsAbroad (R2c). |
| 266 | `private List<Double> ipAccrued` | Production's accrued IP bill, paid at the following strike (R2c). |
| 268 | `private List<Double> publicIpCharges` | The licence the city's own patented works paid abroad at the strike, local money, inside importsAbroad (R2c-P). |
| 270 | `private List<Double> publicIpAccrued` | The public works' bill the month accrued, paid at the following strike (R2c-P). |
| 278 | `private List<Double> priceIndex` |  |
| 289 | `private List<Double> usPrices` | The game dollar's price level since founding (LB3, 2026-10-31): the US prices (WorldEconomy.getPriceLevel()), 1 at founding, the "P" the Rankings board divides a city's money by to reach a dollar of 2015. |
| 296 | `private List<Double> expectedInflation` | THE ANCHOR (0.7.42): what the city expected inflation to be, a fraction a year, and how far it believed the bank (Expectations) - both ratios, so a reform leaves them alone. |
| 297 | `private List<Double> credibility` |  |
| 298 | `private List<Double> businessDebt` |  |
| 305 | `private List<Double> businessBonds` | The face of every business bond outstanding, in money (HD1, 2026-10-29): businessDebt is the loans and mortgages only, so the fade of the bonds (the companies that borrow in the bond market, the funds that hold them) ... |
| 312 | `private List<Double> bankDeposits` | bankPremium WAS HERE until 0.7.7: the points the strained bank added to every rate in the city. |
| 313 | `private List<Double> bankLent` |  |
| 314 | `private List<Double> bankEquity` |  |
| 315 | `private List<Double> bankWriteOffs` |  |
| 332 | `private List<Double> bankCapacity` |  |
| 333 | `private List<Double> bankStrain` |  |
| 334 | `private List<Double> bankProfit` |  |
| 335 | `private List<Double> bankBranches` |  |
| 336 | `private List<Double> householdSavings` |  |
| 337 | `private List<Double> capitalGainsTax` |  |
| 338 | `private List<Double> unclaimedReceipts` |  |
| 339 | `private List<Double> custodyNoncash` |  |
| 340 | `private List<Double> custodyLoss` |  |
| 341 | `private List<Double> custodyDebtGain` |  |
| 342 | `private List<Double> custodyPaperRetired` |  |
| 343 | `private List<Double> custodyBook` |  |
| 344 | `private List<Double> custodyPaper` |  |
| 345 | `private List<Double> custodyPaperFinding` |  |
| 346 | `private List<Double> custodyUsd` |  |
| 347 | `private List<Double> custodyCars` |  |
| 348 | `private List<Double> custodyLossCarry` |  |
| 349 | `private List<Double> custodyCouponDue` |  |
| 350 | `private List<Double> dividendTax` |  |
| 351 | `private List<Double> capitalTaxConsolidated` |  |
| 352 | `private List<Double> capitalTaxWrittenOff` |  |
| 353 | `private List<Double> capitalTaxOutstanding` |  |
| 354 | `private List<Double> capitalTaxAssessed` |  |
| 366 | `private List<Double> policyRate` |  |
| 367 | `private List<Double> bankPrime` |  |
| 368 | `private List<Double> bankDepositRate` |  |
| 369 | `private List<Double> bankFees` |  |
| 381 | `private List<Double> bankCapitalRatio` |  |
| 382 | `private List<Double> bankCapitalTarget` |  |
| 383 | `private List<Double> bankAllowance` |  |
| 384 | `private List<Double> bankProvisions` |  |
| 385 | `private List<Double> bankDividends` |  |
| 386 | `private List<Double> bankReturnOnEquity` |  |
| 397 | `private List<Double> bankLeverageRatio` | ...AND THE OTHER MEASURE (A7, 0.7.46; the Bank spec's D11): its equity over everything on its sheet (Bank.leverageRatio()) and the target it holds on that measure (leverageTarget()). |
| 398 | `private List<Double> bankLeverageTarget` |  |
| 407 | `private List<Double> taxWage` |  |
| 408 | `private List<Double> taxProperty` |  |
| 409 | `private List<Double> taxSales` |  |
| 410 | `private List<Double> taxBusiness` |  |
| 411 | `private List<Double> taxIndustrial` |  |
| 412 | `private List<Double> contributions` |  |
| 413 | `private List<Double> pensionBill` |  |
| 414 | `private List<Double> healthBill` |  |
| 422 | `private List<Double> rentPrice` |  |
| 423 | `private List<Long> homes` |  |
| 424 | `private List<Double> households` |  |
| 427 | `private List<Double> students` |  |
| 428 | `private List<Double> graduates` |  |
| 429 | `private List<Double> licences` |  |
| 430 | `private List<Double> unburied` |  |
| 439 | `private List<Double> outOfWorkOnEi` |  |
| 440 | `private List<Double> outOfWorkOffEi` |  |
| 441 | `private List<Double> unhoused` |  |
| 442 | `private List<Double> orphans` |  |
| 443 | `private List<Double> evicted` |  |
| 444 | `private List<Double> eiPaid` |  |
| 445 | `private List<Double> eiPremiums` |  |
| 447 | `private List<Double> healthPremiums` | The health premium collected, a month at a time - the EI premium's shape (2026-09-19). |
| 448 | `private List<Double> studentGrants` |  |
| 455 | `private List<Double> foodAssistance` | FOOD ASSISTANCE (0.7.43): what the treasury paid toward the households' groceries a month, and the baskets that bought at the price charged. |
| 456 | `private List<Double> fedByAssistance` |  |
| 457 | `private List<Double> studentLoansOwed` |  |
| 459 | `private List<Double> studentLoanInterest` | Interest the graduates paid on their student loans, a month at a time - the premiums' shape (2026-09-21). |
| 469 | `private List<Double> m0` |  |
| 470 | `private List<Double> m2` |  |
| 471 | `private List<Double> advancesToTreasury` |  |
| 472 | `private List<Double> reserves` |  |
| 473 | `private List<Double> remittance` |  |
| 479 | `private List<Double> sickPastTwoMonths` |  |
| 480 | `private List<Double> diedOfIllness` |  |
| 481 | `private List<Double> sickRecovery` |  |
| 491 | `private Map<String, List<Double>> householdsByShape` |  |
| 499 | `private List<Double> deathsBabies` |  |
| 500 | `private List<Double> deathsChildren` |  |
| 501 | `private List<Double> deathsTeens` |  |
| 502 | `private List<Double> deathsAdults` |  |
| 503 | `private List<Double> deathsSeniors` |  |
| 505 | `private List<Double> deathsElders` | The over-85s, since the band was split on 2026-09-15. |
| 506 | `private List<Double> deathsOrphans` |  |
| 507 | `private List<Double> deathsUnhoused` |  |
| 516 | `private List<Double> crimeRate` |  |
| 517 | `private List<Double> policeCoverage` |  |
| 518 | `private List<Double> prisoners` |  |
| 520 | `private List<Double> owners` | The owner families' adults, off the labour force (PopulationManager.getOwners()): YearBook.labourForce() takes them off as the model does (BO1-S). |
| 521 | `private List<Double> caughtNotHeld` |  |
| 522 | `private List<Double> stolen` |  |
| 523 | `private List<Double> deathsKilled` |  |
| 524 | `private List<Double> safetyBill` |  |
| 525 | `private Map<String, List<Double>> crimeByCause` |  |
| 534 | `private List<Long> constructionCapacity` |  |
| 535 | `private List<Double> landUse` |  |
| 554 | `private Map<String, List<Double>> sharePrice` |  |
| 555 | `private Map<String, List<Double>> shareValue` |  |
| 578 | `private Map<String, List<Double>> sectorNetIncome` |  |
| 579 | `private Map<String, List<Double>> sectorWorkers` |  |
| 594 | `private Map<String, List<Double>> worldMoney` |  |
| 624 | `private Map<String, List<Double>> researchSeries` |  |
| 627 | `private Map<String, List<Double>> powerSeries` | Struck power observations, at the strike month; source dispatch and paid dispatch months are separate series. |
| 629 | `private List<DebtStatistics.Survey> debtSurveys` | Annual household debt surveys (HC2), on their own year axis. |
| 664 | `private List<PartnerTrade.Table> tradeByPartner` |  |
| 683 | `private List<Double> consumption` |  |
| 684 | `private List<Double> investment` |  |
| 685 | `private List<Double> government` |  |
| 686 | `private List<Double> netExports` |  |
| 700 | `private List<Double> fundValue` |  |
| 701 | `private List<Double> fundPutIn` |  |
| 702 | `private List<Double> fundTakenOut` |  |
| 720 | `private List<Double> expectedLevel` |  |
| 721 | `private List<Double> indexGroceries` |  |
| 722 | `private List<Double> indexRent` |  |
| 723 | `private List<Double> indexMeals` |  |
| 724 | `private List<Double> indexLuxury` |  |
| 725 | `private List<Double> indexServices` |  |
| 726 | `private List<Double> indexNewCars` |  |
| 727 | `private List<Double> indexPetrol` |  |
| 728 | `private List<Double> indexLampOil` |  |
| 729 | `private List<Double> indexHomeCoal` |  |
| 730 | `private List<Double> weightGroceries` |  |
| 731 | `private List<Double> weightRent` |  |
| 732 | `private List<Double> weightMeals` |  |
| 733 | `private List<Double> weightLuxury` |  |
| 734 | `private List<Double> weightServices` |  |
| 735 | `private List<Double> weightNewCars` |  |
| 736 | `private List<Double> weightPetrol` |  |
| 737 | `private List<Double> weightLampOil` |  |
| 738 | `private List<Double> weightHomeCoal` |  |
| 739 | `private List<Double> basketLinkedAt` |  |
| 740 | `private List<Double> shelfPrice` |  |
| 741 | `private List<Double> shelfFloor` |  |
| 742 | `private List<Double> basketsAsked` |  |
| 743 | `private List<Double> basketsHanded` |  |
| 744 | `private List<Double> hunger` |  |
| 745 | `private List<Double> hungerPricedOut` |  |
| 746 | `private List<Double> householdsAssisted` |  |
| 747 | `private List<Double> mealMargin` |  |
| 748 | `private List<Double> mealTargetMargin` |  |
| 749 | `private List<Double> luxuryMargin` |  |
| 750 | `private List<Double> luxuryTargetMargin` |  |
| 1597 | `private transient List<Later> owed` | The snapshots taken with snapshotLater() and not yet copied; guarded by this object's monitor. |
| 1600 | `private transient volatile boolean anyOwed` | True while {@link #owed} holds a snapshot: read by every mutator without the lock, so a city that is not being saved pays a field read. |
| 1624 | `private HistorySave copy` |  |
| 2636 | `private final double[] values` |  |
| 2637 | `private final BitSet nulls` |  |
| 2659 | `private final long[] values` |  |
| 2660 | `private final BitSet nulls` |  |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 87 | 2594 | **type** `public class HistorySave` | Every month the city has ever lived, one number at a time. |

### THE AXIS (lines 89-119)

### money (lines 120-139)

### people (lines 140-180)

### what throttles (lines 181-197)

### prices (lines 198-208)

### the edge (lines 209-271)

### money and credit (lines 272-316)

### what the bank could carry, and how hard (lines 317-355)

### the price of money (0.7.7) (lines 356-370)

### the bank's capital (0.7.8) (lines 371-399)

### the budget (lines 400-415)

### housing (lines 416-425)

### school and care (lines 426-431)

### outside the families (lines 432-460)

### THE CENTRAL BANK, 0.7.0. The Money page's year and the year book's: (lines 461-474)

### THE LONG SICK, 2026-09-11. How many have been sick more than two (lines 475-482)

### THE HOUSEHOLDS, BY SHAPE, 2026-09-11. Jerus: a record of how many (lines 483-492)

### WHO DIED, 2026-09-11. The month's dead by age band, and how many of (lines 493-508)

### CRIME, THE POLICE AND THE PRISONS, 2026-09-11 (night). The rate a (lines 509-532)

| line | len | member | says |
|---:|---:|---|---|
| 528 | 1 | `public static String crimeKey(Crime.Cause cause)` | The series name the screens ask for, per reason for crime. |
| 531 | 1 | `public static String householdKey(FamilyStructure shape)` | The series name the screens ask for, per household shape. |

### what runs out (lines 533-536)

### the market (lines 537-560)

| line | len | member | says |
|---:|---:|---|---|
| 558 | 1 | `public static String priceKey(String company)` | The series name the screens ask for, per company. |
| 559 | 1 | `public static String valueKey(String company)` |  |

### the sectors (0.7.4) (lines 561-580)

### the world's moneys (WN4, 2026-10-30) (lines 581-604)

| line | len | member | says |
|---:|---:|---|---|
| 597 | 1 | `public static String worldRateKey(String code)` | The series of a major's units to the US dollar: "fxEUR". |
| 600 | 1 | `public static String policyRateKey(String code)` | The series of a central bank's policy rate, a fraction a year (XR4): "policyUSD", for each of the eight, the dollar's too. |

### the research (R5, 2026-11-06) (lines 605-651)

| line | len | member | says |
|---:|---:|---|---|
| 631 | 1 | `public List<DebtStatistics.Survey> getDebtSurveys()` |  |
| 633 | 7 | `private void recordPower(Game game)` |  |
| 642 | 3 | `public static String researchersKey(ResearchCatalog.Field field)` | The series of a field's researchers (the city's and the labs'): "researchersEngineering", "researchersMedicine", "researchersBusiness", "researchersLaw". |

### the trade by partner (WN3, 2026-10-28) (lines 652-670)

| line | len | member | says |
|---:|---:|---|---|
| 667 | 1 | `public static String netIncomeKey(String sector)` | The series name the screens ask for, per sector: the month's net income after tax. |
| 669 | 1 | `public static String workersKey(String sector)` | ...and its posts filled. |

### GDP in layers (0.7.6) (lines 671-687)

### the city's fund (0.7.39) (lines 688-703)

### the new price model, read (0.7.45) (lines 704-769)

| line | len | member | says |
|---:|---:|---|---|
| 753 | 1 | `public static String indexKey(int component)` | The name each component's chained level is kept under (PriceIndex.COMPONENTS order): "indexGroceries" and so on. |
| 756 | 1 | `public static String weightKey(int component)` | ...and its weight in the basket in force: "weightGroceries" and so on. |
| 758 | 7 | `private static String capitalised(String s)` |  |
| 767 | 1 | `private List<List<Double>> indexLists()` | The component lists in COMPONENTS order, for the recording and the reform. |
| 768 | 1 | `private List<List<Double>> weightLists()` |  |

### RECORDING (lines 770-1109)

| line | len | member | says |
|---:|---:|---|---|
| 785 | 324 | `public void recordMonth(Game game)` | One month, read off the city itself. |

### THE FOLD (0.7.55) (lines 1110-1691)

| line | len | member | says |
|---:|---:|---|---|
| 1127 | 14 | `public void foldOldYears()` | Folds every calendar year whose months are all older than the newest MONTHLY_KEPT, oldest first; nothing in a history of MONTHLY_KEPT months or fewer. |
| 1143 | 10 | `private void foldYear(int from, int to)` | Axis entries [from, to) - one calendar year's months - into one entry at the year's last month, every series by its rule. |
| 1163 | 36 | `private static void foldSeries(String name, List<? extends Number> raw, int axis, int from, int to)` | One series' months for axis entries [from, to), folded in place by its rule (YearBook.kindOf()): FLOW added, RATE averaged, LEVEL - and a series nobody has given a rule, as the year book folds it - the last. |
| 1209 | 15 | `void appendMonth(int m, java.util.function.ToDoubleFunction<String> value)` | Harnesses only (0.7.55): one more month on every series this history has, each value asked of `value` by the series' name, then the fold recordMonth() ends with - so a history can be grown past MONTHLY_KEPT without a ... |
| 1237 | 6 | `private static double sum(double[] values)` | A whole array in one figure. |
| 1244 | 1 | `private static double round2(double v)` |  |
| 1245 | 1 | `private static double round4(double v)` |  |
| 1251 | 5 | `static double roundSig(double v)` | A price per founding share to SHARE_PRICE_DIGITS significant figures; 0 stays 0, and a figure that is not a number is kept as 0, as finite() keeps the rest (JSON holds no NaN). |
| 1258 | 4 | `static double atTodaysPrices(double d)` | The value at today's prices to SHARE_PRICE_DIGITS significant figures, before roundSig scales it back by FACTOR; a zero (and a negative one) stays itself. |
| 1264 | 3 | `static boolean onTodaysGrid(double d)` | True if d is a figure roundSig could have recorded: its six figures at today's prices, times FACTOR, give these very bits back; a figure that is not finite, or that a reform or a fold moved off the grid, is not. |
| 1268 | 1 | `private static double round6(double v)` | Six places, for a price in thousands that four would round to a dime - and to nothing after a reform (0.7.45: the shelf). |
| 1270 | 1 | `private static double finite(double v)` | A reading the file can hold: JSON has no NaN, so a figure not struck yet is kept as 0 (0.7.45's series). |
| 1283 | 228 | `public void restoreFrom(HistorySave loaded)` | Takes over another history wholesale - the load path. |
| 1513 | 1 | `public List<PartnerTrade.Table> getTradeByPartner()` | The finished years of the city's trade by partner (WN3), oldest first; empty on a city with no world market or a history from before it. |
| 1516 | 1 | `public int tradeYears()` | How many finished years of trade by partner the history holds. |
| 1518 | 3 | `boolean hasTradeAtOrAfter(int year)` |  |
| 1523 | 4 | `public void setTradeByPartner(List<PartnerTrade.Table> years)` | Sets the finished years (Game, when a year finishes): a copy of the list; the tables are immutable. |
| 1529 | 6 | `private static Map<String, List<Double>> copyMap(Map<String, List<Double>> from)` | A map of series, copied list by list, and never null - see copy(). |
| 1546 | 3 | `private static<T> List<T> copy(List<T> from)` | A copy, and never null. |
| 1560 | 12 | `public GameFiles.Result saveHistory(GameFiles files, int slot)` | The graph history. |
| 1579 | 5 | `public HistorySave snapshot()` | A copy of this history for the writer thread (UP1, 2026-10-22): every series copied into new lists, whose entries are immutable numbers, by restoreFrom() - the one place every series is listed, so a series added later... |
| 1603 | 9 | `public Later snapshotLater()` | A snapshot of this history that is copied by whoever asks for it first (the save writer), or by the next change of the history. |
| 1614 | 6 | `private void settle()` | Makes every copy still owed, before the series change. |
| 1622 | 20 | **type** `public final class Later` | One snapshotLater(): the copy, made once, on the first get(). |
| 1626 | 1 | `private Later()` _(in HistorySave.Later)_ |  |
| 1629 | 12 | `public HistorySave get()` _(in HistorySave.Later)_ | The snapshot: this history as it stood when it was asked for, copied now if nobody has yet. |
| 1652 | 34 | `public HistorySave cutAt(int lastMonth)` | A copy of this history as it stood at {@code lastMonth} (TR1, 2026-10-31): only the axis entries whose month is at most it, and what every series held for them. |
| 1688 | 3 | `private static void dropEmpty(Map<String, List<Double>> series)` | The series of a keyed map that a cut left with no point, gone with their names (cutAt()). |

### READING (lines 1692-1869)

| line | len | member | says |
|---:|---:|---|---|
| 1701 | 1 | `public int months()` | How many entries the axis has - a month each, and since 0.7.55 a year each for the oldest yearlyPoints() of a history past MONTHLY_KEPT. |
| 1704 | 1 | `public List<Integer> getMonth()` | The axis: each entry's month, and a folded year's last month (0.7.55). |
| 1706 | 1 | `String getSavePairToken()` |  |
| 1707 | 1 | `String getCityId()` |  |
| 1709 | 4 | `void setCityId(String id)` |  |
| 1715 | 4 | `void setSavePairToken(String token)` | Metadata changes settle older lazy snapshots before touching their source. |
| 1721 | 4 | `void trustLoadedPair(boolean trusted)` | Only a newly accepted load may restore trust; a later city month or successful city write proves nothing. |
| 1726 | 1 | `boolean isUntrusted()` |  |
| 1729 | 12 | `boolean orderedAxis()` | Folded years still occupy strictly increasing positions on the same axis. |
| 1742 | 4 | `boolean endsAt(int cityMonth)` |  |
| 1748 | 7 | `String writeProblem(int cityMonth)` | A refused history write remains a partial result even when the city itself lands. |
| 1757 | 1 | `public int yearlyPoints()` | How many of the axis's entries, from the first, are folded years (0.7.55); 0 in a history of MONTHLY_KEPT months or fewer. |
| 1760 | 3 | `public int monthsIn(int i)` | The months axis entry i holds: 1 for a month, and a folded year's months (0.7.55). |
| 1765 | 3 | `public int firstMonthOf(int i)` | The first month axis entry i holds: its own month for a month, a folded year's first (0.7.55). |
| 1770 | 5 | `public int monthsLived()` | How many months the city has lived: every entry's months together (0.7.55) - months() until a year folds. |
| 1784 | 9 | `public int back(int i, int months)` | The entry `months` months before entry i (0.7.55): the month that far back, or the folded year that holds it - so "a year before" a folded year is the year before it, and before a month in the first year after the fol... |
| 1813 | 8 | `public double[] aligned(String name)` | A series as doubles, padded at the FRONT to the full month axis. |
| 1832 | 21 | `public double[] alignedTail(String name, int n)` | The last {@code n} entries of aligned(name), and no more of it (UP2): the same figures as aligned(name)'s tail, value for value - the front padding as NaN, a folded year's flow as its monthly average where the tail re... |
| 1855 | 14 | `public double[] raw(String name)` | A series as it is stored, padded at the front as aligned() is: a folded year's flow is the year's sum (0.7.55). |

### a series' record, counted (0.7.9) (lines 1870-2680)

| line | len | member | says |
|---:|---:|---|---|
| 1883 | 8 | `public int monthsUnder(String series, String line)` | Months in which both series were recorded and the first stood under the second: the bank's months under its capital target (bankCapitalRatio against bankCapitalTarget). |
| 1893 | 6 | `public int monthsUnder(String series, double level)` | ...and under a fixed level: its months under the city's minimum. |
| 1901 | 6 | `public int monthsRecorded(String series)` | Months a series was recorded in - a folded year's months each (0.7.55). |
| 1909 | 5 | `public double total(String series)` | A flow added up over the months it was recorded: the stored figures, so a folded year adds its sum (0.7.55). |
| 1922 | 7 | `public double changeOver(String series, int months)` | How far a series has moved over the last `months` months, as a share of where it stood then: the last recorded value over the one `months` entries before it, less one (0.7.35: the Trade tab's rate this month and over ... |
| 1935 | 12 | `public double recentTotal(String series, int months)` | A flow added up over the last `months` months only, those recorded among them (0.7.35: the Trade tab's year of exports and imports). |
| 1953 | 16 | `public double worstYear(String series)` | A flow's worst year: the largest sum of any twelve months in a row since it was first recorded - over fewer than twelve, what there is. |
| 1971 | 13 | `private static double worstYear(double[] a)` | worstYear()'s twelve months in a row, over a run of months. |
| 1991 | 15 | `public static double[] runningTotal(double[] monthly)` | A monthly series summed from its first recorded month, for the running totals of the dead. |
| 2012 | 3 | `public double[] runningTotal(String series)` | ...and a series of this history summed from its first recorded entry (0.7.55): off the stored figures, so a folded year adds its sum - what City History's running totals read. |
| 2017 | 211 | `public Map<String, List<? extends Number>> seriesByName()` | Every stored series, by the name the screen asks for. |
| 2230 | 1 | `public List<Double> getCash()` | The originals, still here because other code and the harnesses read them. |
| 2231 | 1 | `public List<Double> getGdp()` |  |
| 2232 | 1 | `public List<Double> getDebt()` |  |
| 2233 | 1 | `public List<Double> getInterestRate()` |  |
| 2234 | 1 | `public List<Long> getJobs()` |  |
| 2235 | 1 | `public List<Long> getWorkforce()` |  |
| 2236 | 1 | `public List<Long> getOutOfWork()` |  |
| 2237 | 1 | `public List<Long> getPopulation()` |  |
| 2250 | 61 | `public void redenominate(double scale)` | Redraws the city's whole history in the new unit. |
| 2313 | 9 | `private static void scaleAll(double scale, List<Double>...series)` |  |
| 2329 | 15 | `public HistorySave slim(java.util.Set<String> keep)` | A history with this one's axis and only the named series (LB3): every other series empty, so it reads as not recorded, a name this history has no series of ignored. |
| 2346 | 3 | `private void trimFoldedMonths()` | foldedMonths cut to the axis's length: a history can never hold more folded years than it has months (slim and readKept). |
| 2357 | 31 | `static HistorySave readKept(Reader in, Set<String> keep)` | What slim(keep) gives on the history in `in`, without the whole parse (LB4): every series but the kept ones is skipped as the JSON is read (Gson skips the key of a field the exclusion strategy drops, building nothing ... |
| 2390 | 16 | `private static List<Double> packed(List<Double> list)` | A series as a PackedDoubles, null entries kept; a null series is an empty one. |
| 2408 | 21 | `private static Set<String> keptFields(Set<String> keep)` | The names of the fields readKept reads: the axis and foldedMonths (all slim copies besides the series) and the field behind each kept series, found as slim finds it, through seriesByName(). |
| 2431 | 40 | **type** `private static final class PackedDoublesAdapter extends TypeAdapter<List<Double>>` | The Gson adapter of a kept List<Double> series: a PackedDoubles, null entries kept, a null list read as an empty one. |
| 2433 | 23 | `public List<Double> read(JsonReader in) throws IOException` _(in HistorySave.PackedDoublesAdapter)_ |  |
| 2458 | 12 | `public void write(JsonWriter out, List<Double> list) throws IOException` _(in HistorySave.PackedDoublesAdapter)_ |  |
| 2479 | 11 | **type** `private static final class TodaysSeries extends TypeAdapter<List<Double>>` | CU2 (REV-CU2-1): the file's form of the eight prices roundSig records (the wage, the rent, food, materials, ore, ground and each company's two share prices): six figures at today's prices write short, {"todays":[1.234... |
| 2481 | 3 | `public List<Double> read(JsonReader in) throws IOException` _(in HistorySave.TodaysSeries)_ |  |
| 2486 | 3 | `public void write(JsonWriter out, List<Double> list) throws IOException` _(in HistorySave.TodaysSeries)_ |  |
| 2492 | 31 | **type** `private static final class TodaysSeriesByCompany extends TypeAdapter<Map<String, List<Double>>>` | CU2 (REV-CU2-1): the same form for a company's series, an object of company to series, in the map's order, each series by the rule of TodaysSeries. |
| 2494 | 14 | `public Map<String, List<Double>> read(JsonReader in) throws IOException` _(in HistorySave.TodaysSeriesByCompany)_ |  |
| 2510 | 12 | `public void write(JsonWriter out, Map<String, List<Double>> byCompany) throws IOException` _(in HistorySave.TodaysSeriesByCompany)_ |  |
| 2525 | 27 | `private static void writeTodaysSeries(JsonWriter out, List<Double> list) throws IOException` | A series as {"todays":[...]} if it has a value and every value is on roundSig's grid, else as the plain array Gson writes a List<Double>; null stays null. |
| 2554 | 18 | `private static List<Double> readTodaysSeries(JsonReader in) throws IOException` | A series from either form: the plain array as written, or "todays" times FACTOR (the product roundSig makes); null entries stay where they were, a null series is null. |
| 2574 | 13 | `private static void readDoublesInto(JsonReader in, List<Double> into, boolean todays) throws IOException` | The array at the reader as boxed doubles, nulls kept; the entries of a "todays" array are multiplied by FACTOR, as roundSig multiplies, the others are the file's own doubles. |
| 2589 | 44 | **type** `private static final class PackedLongsAdapter extends TypeAdapter<List<Long>>` | The Gson adapter of a kept List<Long> series: a PackedLongs, null entries kept, a null list read as an empty one. |
| 2591 | 27 | `public List<Long> read(JsonReader in) throws IOException` _(in HistorySave.PackedLongsAdapter)_ |  |
| 2620 | 12 | `public void write(JsonWriter out, List<Long> list) throws IOException` _(in HistorySave.PackedLongsAdapter)_ |  |
| 2635 | 21 | **type** `static final class PackedDoubles extends AbstractList<Double> implements RandomAccess` | A kept List<Double> series as a double[] (LB4): read only, a null entry (a BitSet, allocated only when one is met) reads back as null, so equals and hashCode are the boxed list's. |
| 2639 | 4 | `PackedDoubles(double[] values, BitSet nulls)` _(in HistorySave.PackedDoubles)_ |  |
| 2645 | 3 | `public int size()` _(in HistorySave.PackedDoubles)_ |  |
| 2650 | 5 | `public Double get(int index)` _(in HistorySave.PackedDoubles)_ |  |
| 2658 | 21 | **type** `static final class PackedLongs extends AbstractList<Long> implements RandomAccess` | A kept List<Long> series as a long[] (LB4): read only, a null entry reads back as null, as PackedDoubles. |
| 2662 | 4 | `PackedLongs(long[] values, BitSet nulls)` _(in HistorySave.PackedLongs)_ |  |
| 2668 | 3 | `public int size()` _(in HistorySave.PackedLongs)_ |  |
| 2673 | 5 | `public Long get(int index)` _(in HistorySave.PackedLongs)_ |  |

