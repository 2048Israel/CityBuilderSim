# HistorySave.java - 2,883 lines · 126 methods · 7 constants · model

`ham/citybuildersim/HistorySave.java` - generated 2026-12-19 by CodeMap; line numbers are as of that run.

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

**Uses:** [YearBook](YearBook.md) (13), [PartnerTrade](PartnerTrade.md) (9), [DebtStatistics](DebtStatistics.md) (8), [AgeBand](AgeBand.md) (7), [PriceIndex](PriceIndex.md) (6), [Crime](Crime.md) (4), [Game](Game.md) (4), [CityCalendar](CityCalendar.md) (4), [PriceLevel](PriceLevel.md) (4), [FamilyStructure](FamilyStructure.md) (3), [ResearchCatalog](ResearchCatalog.md) (3), [WorldMoneys](WorldMoneys.md) (3), [Equity](Equity.md) (3), [PowerView](PowerView.md) (2), [LicenceFees](LicenceFees.md) (2), [GameFiles](GameFiles.md) (2), [EconomyManager](EconomyManager.md) (1), [NationalAccounts](NationalAccounts.md) (1), [PopulationManager](PopulationManager.md) (1), [PopulationCohorts](PopulationCohorts.md) (1), [Migration](Migration.md) (1), [LabourMarket](LabourMarket.md) (1), [JobType](JobType.md) (1), [WageBand](WageBand.md) (1), [Education](Education.md) (1), [Good](Good.md) (1), [ForeignAccounts](ForeignAccounts.md) (1), [Nations](Nations.md) (1), [PolicyRates](PolicyRates.md) (1), [Bank](Bank.md) (1)... and 10 more

**Used by (82):** [Alerts](Alerts.md), [AlertsCheck](AlertsCheck.md), [BankScreen](BankScreen.md), [BooksPanelCheck](BooksPanelCheck.md), [BuildAdvice](BuildAdvice.md), [BuybackCheck](BuybackCheck.md), [CentralBankScreen](CentralBankScreen.md), [ChartCheck](ChartCheck.md), [ChartModel](ChartModel.md), [ChildcareCheck](ChildcareCheck.md), [CityMeasures](CityMeasures.md), [ClockCheck](ClockCheck.md), [CpiCoverageFinding](CpiCoverageFinding.md), [DataSave](DataSave.md), [DeathRecordCheck](DeathRecordCheck.md), [DebtExchangeCheck](DebtExchangeCheck.md), [DemoCap](DemoCap.md), [DenominationCheck](DenominationCheck.md), [EconomyManager](EconomyManager.md), [EconomyPage](EconomyPage.md), [FinancesPanelCheck](FinancesPanelCheck.md), [FinancesScreen](FinancesScreen.md), [FundScreen](FundScreen.md), [FundView](FundView.md), [Game](Game.md), [GameFiles](GameFiles.md), [GdpOverYearCheck](GdpOverYearCheck.md), [GovernmentPlayerCheck](GovernmentPlayerCheck.md), [GovernmentScreen](GovernmentScreen.md), [GovernmentView](GovernmentView.md), [GovernmentViewCheck](GovernmentViewCheck.md), [HeldQuotesCheck](HeldQuotesCheck.md), [HistoryCheck](HistoryCheck.md), [HistoryScreen](HistoryScreen.md), [HouseholdMemoryCheck](HouseholdMemoryCheck.md), [Inbox](Inbox.md), [InboxCheck](InboxCheck.md), [InterestAbroadCheck](InterestAbroadCheck.md), [KeptBench](KeptBench.md), [KeptCheck](KeptCheck.md), [LandScreen](LandScreen.md), [LicenceFeesCheck](LicenceFeesCheck.md), [MoneyReformCheck](MoneyReformCheck.md), [NewGameCheck](NewGameCheck.md), [PartnersCheck](PartnersCheck.md), [PendingHistories](PendingHistories.md), [PeopleScreen](PeopleScreen.md), [PolicyScreen](PolicyScreen.md), [PowerViewCheck](PowerViewCheck.md), [PriceLevelCheck](PriceLevelCheck.md), [PublicLicenceCheck](PublicLicenceCheck.md), [Rankings](Rankings.md), [RankingsCheck](RankingsCheck.md), [ReadPathCheck](ReadPathCheck.md), [Recording](Recording.md), [ReformTwin](ReformTwin.md), [ReloadCheck](ReloadCheck.md), [ReplayCheck](ReplayCheck.md), [ReplayCity](ReplayCity.md), [ReplayGraphLayer](ReplayGraphLayer.md), [ReplayGraphs](ReplayGraphs.md), [ResearchViewCheck](ResearchViewCheck.md), [SaveCompatibilityCheck](SaveCompatibilityCheck.md), [SaveConversions](SaveConversions.md), [SaveFileCheck](SaveFileCheck.md), [SaveSlotCheck](SaveSlotCheck.md), [SaveWriter](SaveWriter.md), [SavedBackups](SavedBackups.md), [SavedCities](SavedCities.md), [SavedHistory](SavedHistory.md), [SavedTimeline](SavedTimeline.md), [ScaleCheck](ScaleCheck.md), [SectorScreen](SectorScreen.md), [ServicesScreen](ServicesScreen.md), [TradeScreen](TradeScreen.md), [UiProbe](UiProbe.md), [UserInterface](UserInterface.md), [VaultTable](VaultTable.md), [VaultView](VaultView.md), [WorldMoneysCheck](WorldMoneysCheck.md), [YearBook](YearBook.md), [YearBookCheck](YearBookCheck.md)

## Sections

| line | section |
|---:|---|
| 89 | · THE AXIS |
| 122 | · money |
| 142 | · people |
| 183 | · what throttles |
| 200 | · prices |
| 211 | · the edge |
| 274 | · money and credit |
| 319 | · what the bank could carry, and how hard |
| 358 | · the price of money (0.7.7) |
| 373 | · the bank's capital (0.7.8) |
| 402 | · the budget |
| 418 | · housing |
| 428 | · school and care |
| 434 | · outside the families |
| 463 | · THE CENTRAL BANK, 0.7.0. The Money page's year and the year book's: |
| 477 | · THE LONG SICK, 2026-09-11. How many have been sick more than two |
| 485 | · THE HOUSEHOLDS, BY SHAPE, 2026-09-11. Jerus: a record of how many |
| 495 | · WHO DIED, 2026-09-11. The month's dead by age band, and how many of |
| 511 | · CRIME, THE POLICE AND THE PRISONS, 2026-09-11 (night). The rate a |
| 535 | · what runs out |
| 539 | · the market |
| 563 | · the sectors (0.7.4) |
| 583 | · the world's moneys (WN4, 2026-10-30) |
| 607 | · the research (R5, 2026-11-06) |
| 654 | · the trade by partner (WN3, 2026-10-28) |
| 673 | · GDP in layers (0.7.6) |
| 690 | · the city's fund (0.7.39) |
| 706 | · the new price model, read (0.7.45) |
| 772 | RECORDING |
| 869 | · · the edge |
| 901 | · · money and credit |
| 966 | · · the budget |
| 976 | · · housing |
| 982 | · · school and care |
| 989 | · · outside the families |
| 1037 | · · what runs out |
| 1041 | · · the market |
| 1054 | · · the sectors |
| 1062 | · · the new price model, read (0.7.45) |
| 1085 | · · the research (R5) |
| 1101 | · · the city's fund (0.7.39) |
| 1114 | THE FOLD (0.7.55) |
| 1830 | READING |
| 2056 | · a series' record, counted (0.7.9) |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 120 | `HistorySave.MONTHLY_KEPT` | `6_000` | Months kept a month to an entry, the newest: five hundred years (0.7.55). |
| 605 | `HistorySave.WORLD_CYCLE` | `"worldCycle", WORLD_RISK_OFF = "worldRiskOff"` | The dollar cycle's series and the risk-off's. |
| 649 | `HistorySave.RESEARCH_SPEND` | `"researchSpend"` | The month's research bill and prizes paid, the city's money. |
| 652 | `HistorySave.EQUIPMENT_FITTED` | `"equipmentFitted"` | The share of the equipment standing that is fitted, 0 to 1; begins when there is equipment to count. |
| 1312 | `HistorySave.LONG_SERIES` | `java.util.Set.of("jobs", "workforce", "outOfWork", "population", "births", "d...` | The series kept as whole numbers, a List<Long> each: what appendMonth() adds as longs to an empty one. |
| 1345 | `HistorySave.RATE_DIGITS` | `4` | The fewest significant figures a rate keeps below a tenth, where four places would keep fewer (REV-CUR1 3; EP1b's century file). |
| 1382 | `HistorySave.SHARE_PRICE_DIGITS` | `6` | Share prices are recorded to six significant figures: a consolidated company's price per founding share is far under a ten-thousandth (C5); and, since EP1, so are the wage, the rent and the prices of food, materials, ... |

## Fields (state)

| line | field | says |
|---:|---|---|
| 96 | `private List<Integer> month` |  |
| 99 | `private String savePairToken` | The city/history write this snapshot belongs to (SAVE1); absent in legacy files. |
| 101 | `private String cityId` | The founded city whose observations these are; absent in legacy files. |
| 102 | `private String timelineId` |  |
| 103 | `private Map<String, Integer> timelineAncestors` |  |
| 106 | `private transient boolean untrusted` | A restored history whose ownership or ordering failed validation; catching up cannot repair it. |
| 117 | `private List<Integer> foldedMonths` | How many months each folded year holds, oldest first (0.7.55): the first foldedMonths.size() entries of the axis, and of every series lined up with it, are years - see PAST FIVE HUNDRED YEARS above. |
| 123 | `private List<Double> cash` |  |
| 124 | `private List<Double> gdp` |  |
| 125 | `private List<Double> debt` |  |
| 126 | `private List<Double> interestRate` |  |
| 129 | `private List<Double> revenue` | Government revenue and what it kept, both monthly. |
| 130 | `private List<Double> surplus` |  |
| 133 | `private List<Double> retiredGain` | The gain (loss) on debt retired, monthly (CD4, CD3's ★5): the surplus carries it and spending does not, so a year's spending is revenue less the surplus PLUS this - without it the year netted a buyback's gain into spe... |
| 136 | `private List<Double> debtExchange` | The exchange gain (loss) on the city's foreign-currency debt, monthly (CD7): the surplus carries it and spending does not, and no cash moved on it, so the rollover's netting and the fund's pay-in read the surplus LESS... |
| 140 | `private List<Double> cityCapital` | The city's capital spending, monthly (ASH3, Ashbourne finding 10): what it paid for buildings and works (NationalAccounts.getCapitalSpending()). |
| 143 | `private List<Long> jobs` |  |
| 144 | `private List<Long> workforce` |  |
| 153 | `private List<Long> outOfWork` | The people out of work - the labour force less the posts FILLED, the People screen's figure (PopulationManager.getUnemployed()). |
| 154 | `private List<Long> population` |  |
| 157 | `private List<Long> births` | The four flows that move the population, and only these four move it. |
| 158 | `private List<Long> deaths` |  |
| 159 | `private List<Long> arrivals` |  |
| 160 | `private List<Long> departures` |  |
| 163 | `private List<Double> totalWage` | The wage BILL, not the average - the average needs the workforce too. |
| 166 | `private List<Double> minimumWage` | The dial the player sets, and what the labour market did with it. |
| 176 | `private List<Double> unskilledPremium` | What an unskilled hour costs relative to its base, and how much of the workforce has any training at all. |
| 177 | `private List<Double> skilledShare` |  |
| 180 | `private List<Double> schoolCoverage` | The schools: how much of the basic ladder is covered, and what it costs. |
| 181 | `private List<Double> schoolBill` |  |
| 184 | `private List<Double> energyRatio` |  |
| 185 | `private List<Double> waterRatio` |  |
| 186 | `private List<Double> roadRatio` |  |
| 187 | `private List<Double> sickRate` |  |
| 188 | `private List<Double> careCoverage` |  |
| 198 | `private List<Double> outbreak` | The outbreak running, as extra absence on top of what the city's care explains (Health.getOutbreakSeverity()); 0 between outbreaks. |
| 206 | `private List<Double> landPrice` | What the world asks the city for a square foot of ground, in thousands of US DOLLARS since 0.7.6 (LandManager.getGroundUsdPerSqFt()); the months an older save recorded are local money, and stay as recorded. |
| 207 | `private List<Double> foodPrice` |  |
| 208 | `private List<Double> materialsPrice` |  |
| 209 | `private List<Double> orePrice` |  |
| 224 | `private List<Double> fxRate` |  |
| 231 | `private List<Double> fxParity` | Parity beside the rate (0.7.35): where a basket costs the same here and abroad, in the rate's own units (ForeignAccounts.getParity()), so the Trade tab can draw the two on one chart. |
| 239 | `private List<Double> fxFair` | The fundamentals' level beside the rate (XR1, 2026-10-21): where parity's trend and the real gap, the balance and the cover put the D$ before the market and the interventions (ForeignAccounts.getFairLevel()), in the r... |
| 245 | `private List<Double> fxMarket` | ...and how far the rate sat from that level, a fraction, positive weaker (ForeignAccounts.deviationFromFair()): the market's swing and the interventions, a ratio and not money. |
| 253 | `private List<Double> fxShadow` | The shadow rate (XR2, 2026-10-22): where the float's rule put the D$ at the month's reprice, in the rate's own units (ForeignAccounts .getShadowRate()) - the rate itself under Lean and Float, the rate the hold is set ... |
| 259 | `private List<Double> fxCover` | ...and the vault's cover, in months of imports (ForeignAccounts .importCover(), at most 99): the hold's reserve, beside the shadow. |
| 260 | `private List<Double> reservesUsd` |  |
| 261 | `private List<Double> foreignDebtUsd` |  |
| 262 | `private List<Double> currentAccount` |  |
| 263 | `private List<Double> exportsAbroad` |  |
| 264 | `private List<Double> importsAbroad` |  |
| 266 | `private List<Double> ipCharges` | Imported patent services, local money, already inside importsAbroad (R2c). |
| 268 | `private List<Double> ipAccrued` | Production's accrued IP bill, paid at the following strike (R2c). |
| 270 | `private List<Double> publicIpCharges` | The licence the city's own patented works paid abroad at the strike, local money, inside importsAbroad (R2c-P). |
| 272 | `private List<Double> publicIpAccrued` | The public works' bill the month accrued, paid at the following strike (R2c-P). |
| 280 | `private List<Double> priceIndex` |  |
| 291 | `private List<Double> usPrices` | The game dollar's price level since founding (LB3, 2026-10-31): the US prices (WorldEconomy.getPriceLevel()), 1 at founding, the "P" the Rankings board divides a city's money by to reach a dollar of 2015. |
| 298 | `private List<Double> expectedInflation` | THE ANCHOR (0.7.42): what the city expected inflation to be, a fraction a year, and how far it believed the bank (Expectations) - both ratios, so a reform leaves them alone. |
| 299 | `private List<Double> credibility` |  |
| 300 | `private List<Double> businessDebt` |  |
| 307 | `private List<Double> businessBonds` | The face of every business bond outstanding, in money (HD1, 2026-10-29): businessDebt is the loans and mortgages only, so the fade of the bonds (the companies that borrow in the bond market, the funds that hold them) ... |
| 314 | `private List<Double> bankDeposits` | bankPremium WAS HERE until 0.7.7: the points the strained bank added to every rate in the city. |
| 315 | `private List<Double> bankLent` |  |
| 316 | `private List<Double> bankEquity` |  |
| 317 | `private List<Double> bankWriteOffs` |  |
| 334 | `private List<Double> bankCapacity` |  |
| 335 | `private List<Double> bankStrain` |  |
| 336 | `private List<Double> bankProfit` |  |
| 337 | `private List<Double> bankBranches` |  |
| 338 | `private List<Double> householdSavings` |  |
| 339 | `private List<Double> capitalGainsTax` |  |
| 340 | `private List<Double> unclaimedReceipts` |  |
| 341 | `private List<Double> custodyNoncash` |  |
| 342 | `private List<Double> custodyLoss` |  |
| 343 | `private List<Double> custodyDebtGain` |  |
| 344 | `private List<Double> custodyPaperRetired` |  |
| 345 | `private List<Double> custodyBook` |  |
| 346 | `private List<Double> custodyPaper` |  |
| 347 | `private List<Double> custodyPaperFinding` |  |
| 348 | `private List<Double> custodyUsd` |  |
| 349 | `private List<Double> custodyCars` |  |
| 350 | `private List<Double> custodyLossCarry` |  |
| 351 | `private List<Double> custodyCouponDue` |  |
| 352 | `private List<Double> dividendTax` |  |
| 353 | `private List<Double> capitalTaxConsolidated` |  |
| 354 | `private List<Double> capitalTaxWrittenOff` |  |
| 355 | `private List<Double> capitalTaxOutstanding` |  |
| 356 | `private List<Double> capitalTaxAssessed` |  |
| 368 | `private List<Double> policyRate` |  |
| 369 | `private List<Double> bankPrime` |  |
| 370 | `private List<Double> bankDepositRate` |  |
| 371 | `private List<Double> bankFees` |  |
| 383 | `private List<Double> bankCapitalRatio` |  |
| 384 | `private List<Double> bankCapitalTarget` |  |
| 385 | `private List<Double> bankAllowance` |  |
| 386 | `private List<Double> bankProvisions` |  |
| 387 | `private List<Double> bankDividends` |  |
| 388 | `private List<Double> bankReturnOnEquity` |  |
| 399 | `private List<Double> bankLeverageRatio` | ...AND THE OTHER MEASURE (A7, 0.7.46; the Bank spec's D11): its equity over everything on its sheet (Bank.leverageRatio()) and the target it holds on that measure (leverageTarget()). |
| 400 | `private List<Double> bankLeverageTarget` |  |
| 409 | `private List<Double> taxWage` |  |
| 410 | `private List<Double> taxProperty` |  |
| 411 | `private List<Double> taxSales` |  |
| 412 | `private List<Double> taxBusiness` |  |
| 413 | `private List<Double> taxIndustrial` |  |
| 414 | `private List<Double> contributions` |  |
| 415 | `private List<Double> pensionBill` |  |
| 416 | `private List<Double> healthBill` |  |
| 424 | `private List<Double> rentPrice` |  |
| 425 | `private List<Long> homes` |  |
| 426 | `private List<Double> households` |  |
| 429 | `private List<Double> students` |  |
| 430 | `private List<Double> graduates` |  |
| 431 | `private List<Double> licences` |  |
| 432 | `private List<Double> unburied` |  |
| 441 | `private List<Double> outOfWorkOnEi` |  |
| 442 | `private List<Double> outOfWorkOffEi` |  |
| 443 | `private List<Double> unhoused` |  |
| 444 | `private List<Double> orphans` |  |
| 445 | `private List<Double> evicted` |  |
| 446 | `private List<Double> eiPaid` |  |
| 447 | `private List<Double> eiPremiums` |  |
| 449 | `private List<Double> healthPremiums` | The health premium collected, a month at a time - the EI premium's shape (2026-09-19). |
| 450 | `private List<Double> studentGrants` |  |
| 457 | `private List<Double> foodAssistance` | FOOD ASSISTANCE (0.7.43): what the treasury paid toward the households' groceries a month, and the baskets that bought at the price charged. |
| 458 | `private List<Double> fedByAssistance` |  |
| 459 | `private List<Double> studentLoansOwed` |  |
| 461 | `private List<Double> studentLoanInterest` | Interest the graduates paid on their student loans, a month at a time - the premiums' shape (2026-09-21). |
| 471 | `private List<Double> m0` |  |
| 472 | `private List<Double> m2` |  |
| 473 | `private List<Double> advancesToTreasury` |  |
| 474 | `private List<Double> reserves` |  |
| 475 | `private List<Double> remittance` |  |
| 481 | `private List<Double> sickPastTwoMonths` |  |
| 482 | `private List<Double> diedOfIllness` |  |
| 483 | `private List<Double> sickRecovery` |  |
| 493 | `private Map<String, List<Double>> householdsByShape` |  |
| 501 | `private List<Double> deathsBabies` |  |
| 502 | `private List<Double> deathsChildren` |  |
| 503 | `private List<Double> deathsTeens` |  |
| 504 | `private List<Double> deathsAdults` |  |
| 505 | `private List<Double> deathsSeniors` |  |
| 507 | `private List<Double> deathsElders` | The over-85s, since the band was split on 2026-09-15. |
| 508 | `private List<Double> deathsOrphans` |  |
| 509 | `private List<Double> deathsUnhoused` |  |
| 518 | `private List<Double> crimeRate` |  |
| 519 | `private List<Double> policeCoverage` |  |
| 520 | `private List<Double> prisoners` |  |
| 522 | `private List<Double> owners` | The owner families' adults, off the labour force (PopulationManager.getOwners()): YearBook.labourForce() takes them off as the model does (BO1-S). |
| 523 | `private List<Double> caughtNotHeld` |  |
| 524 | `private List<Double> stolen` |  |
| 525 | `private List<Double> deathsKilled` |  |
| 526 | `private List<Double> safetyBill` |  |
| 527 | `private Map<String, List<Double>> crimeByCause` |  |
| 536 | `private List<Long> constructionCapacity` |  |
| 537 | `private List<Double> landUse` |  |
| 556 | `private Map<String, List<Double>> sharePrice` |  |
| 557 | `private Map<String, List<Double>> shareValue` |  |
| 580 | `private Map<String, List<Double>> sectorNetIncome` |  |
| 581 | `private Map<String, List<Double>> sectorWorkers` |  |
| 596 | `private Map<String, List<Double>> worldMoney` |  |
| 626 | `private Map<String, List<Double>> researchSeries` |  |
| 629 | `private Map<String, List<Double>> powerSeries` | Struck power observations, at the strike month; source dispatch and paid dispatch months are separate series. |
| 631 | `private List<DebtStatistics.Survey> debtSurveys` | Annual household debt surveys (HC2), on their own year axis. |
| 666 | `private List<PartnerTrade.Table> tradeByPartner` |  |
| 685 | `private List<Double> consumption` |  |
| 686 | `private List<Double> investment` |  |
| 687 | `private List<Double> government` |  |
| 688 | `private List<Double> netExports` |  |
| 702 | `private List<Double> fundValue` |  |
| 703 | `private List<Double> fundPutIn` |  |
| 704 | `private List<Double> fundTakenOut` |  |
| 722 | `private List<Double> expectedLevel` |  |
| 723 | `private List<Double> indexGroceries` |  |
| 724 | `private List<Double> indexRent` |  |
| 725 | `private List<Double> indexMeals` |  |
| 726 | `private List<Double> indexLuxury` |  |
| 727 | `private List<Double> indexServices` |  |
| 728 | `private List<Double> indexNewCars` |  |
| 729 | `private List<Double> indexPetrol` |  |
| 730 | `private List<Double> indexLampOil` |  |
| 731 | `private List<Double> indexHomeCoal` |  |
| 732 | `private List<Double> weightGroceries` |  |
| 733 | `private List<Double> weightRent` |  |
| 734 | `private List<Double> weightMeals` |  |
| 735 | `private List<Double> weightLuxury` |  |
| 736 | `private List<Double> weightServices` |  |
| 737 | `private List<Double> weightNewCars` |  |
| 738 | `private List<Double> weightPetrol` |  |
| 739 | `private List<Double> weightLampOil` |  |
| 740 | `private List<Double> weightHomeCoal` |  |
| 741 | `private List<Double> basketLinkedAt` |  |
| 742 | `private List<Double> shelfPrice` |  |
| 743 | `private List<Double> shelfFloor` |  |
| 744 | `private List<Double> basketsAsked` |  |
| 745 | `private List<Double> basketsHanded` |  |
| 746 | `private List<Double> hunger` |  |
| 747 | `private List<Double> hungerPricedOut` |  |
| 748 | `private List<Double> householdsAssisted` |  |
| 749 | `private List<Double> mealMargin` |  |
| 750 | `private List<Double> mealTargetMargin` |  |
| 751 | `private List<Double> luxuryMargin` |  |
| 752 | `private List<Double> luxuryTargetMargin` |  |
| 1367 | `private double unit` | The city's unit its money series are in (Denomination.getUnit(): founding money per one of them), saved with them: set as each month is recorded and moved with every rebase (redenominate()), so a copy cut at an earlie... |
| 1735 | `private transient List<Later> owed` | The snapshots taken with snapshotLater() and not yet copied; guarded by this object's monitor. |
| 1738 | `private transient volatile boolean anyOwed` | True while {@link #owed} holds a snapshot: read by every mutator without the lock, so a city that is not being saved pays a field read. |
| 1762 | `private HistorySave copy` |  |
| 2839 | `private final double[] values` |  |
| 2840 | `private final BitSet nulls` |  |
| 2862 | `private final long[] values` |  |
| 2863 | `private final BitSet nulls` |  |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 87 | 2797 | **type** `public class HistorySave` | Every month the city has ever lived, one number at a time. |

### THE AXIS (lines 89-121)

### money (lines 122-141)

### people (lines 142-182)

### what throttles (lines 183-199)

### prices (lines 200-210)

### the edge (lines 211-273)

### money and credit (lines 274-318)

### what the bank could carry, and how hard (lines 319-357)

### the price of money (0.7.7) (lines 358-372)

### the bank's capital (0.7.8) (lines 373-401)

### the budget (lines 402-417)

### housing (lines 418-427)

### school and care (lines 428-433)

### outside the families (lines 434-462)

### THE CENTRAL BANK, 0.7.0. The Money page's year and the year book's: (lines 463-476)

### THE LONG SICK, 2026-09-11. How many have been sick more than two (lines 477-484)

### THE HOUSEHOLDS, BY SHAPE, 2026-09-11. Jerus: a record of how many (lines 485-494)

### WHO DIED, 2026-09-11. The month's dead by age band, and how many of (lines 495-510)

### CRIME, THE POLICE AND THE PRISONS, 2026-09-11 (night). The rate a (lines 511-534)

| line | len | member | says |
|---:|---:|---|---|
| 530 | 1 | `public static String crimeKey(Crime.Cause cause)` | The series name the screens ask for, per reason for crime. |
| 533 | 1 | `public static String householdKey(FamilyStructure shape)` | The series name the screens ask for, per household shape. |

### what runs out (lines 535-538)

### the market (lines 539-562)

| line | len | member | says |
|---:|---:|---|---|
| 560 | 1 | `public static String priceKey(String company)` | The series name the screens ask for, per company. |
| 561 | 1 | `public static String valueKey(String company)` |  |

### the sectors (0.7.4) (lines 563-582)

### the world's moneys (WN4, 2026-10-30) (lines 583-606)

| line | len | member | says |
|---:|---:|---|---|
| 599 | 1 | `public static String worldRateKey(String code)` | The series of a major's units to the US dollar: "fxEUR". |
| 602 | 1 | `public static String policyRateKey(String code)` | The series of a central bank's policy rate, a fraction a year (XR4): "policyUSD", for each of the eight, the dollar's too. |

### the research (R5, 2026-11-06) (lines 607-653)

| line | len | member | says |
|---:|---:|---|---|
| 633 | 1 | `public List<DebtStatistics.Survey> getDebtSurveys()` |  |
| 635 | 7 | `private void recordPower(Game game)` |  |
| 644 | 3 | `public static String researchersKey(ResearchCatalog.Field field)` | The series of a field's researchers (the city's and the labs'): "researchersEngineering", "researchersMedicine", "researchersBusiness", "researchersLaw". |

### the trade by partner (WN3, 2026-10-28) (lines 654-672)

| line | len | member | says |
|---:|---:|---|---|
| 669 | 1 | `public static String netIncomeKey(String sector)` | The series name the screens ask for, per sector: the month's net income after tax. |
| 671 | 1 | `public static String workersKey(String sector)` | ...and its posts filled. |

### GDP in layers (0.7.6) (lines 673-689)

### the city's fund (0.7.39) (lines 690-705)

### the new price model, read (0.7.45) (lines 706-771)

| line | len | member | says |
|---:|---:|---|---|
| 755 | 1 | `public static String indexKey(int component)` | The name each component's chained level is kept under (PriceIndex.COMPONENTS order): "indexGroceries" and so on. |
| 758 | 1 | `public static String weightKey(int component)` | ...and its weight in the basket in force: "weightGroceries" and so on. |
| 760 | 7 | `private static String capitalised(String s)` |  |
| 769 | 1 | `private List<List<Double>> indexLists()` | The component lists in COMPONENTS order, for the recording and the reform. |
| 770 | 1 | `private List<List<Double>> weightLists()` |  |

### RECORDING (lines 772-1113)

| line | len | member | says |
|---:|---:|---|---|
| 787 | 326 | `public void recordMonth(Game game)` | One month, read off the city itself. |

### THE FOLD (0.7.55) (lines 1114-1829)

| line | len | member | says |
|---:|---:|---|---|
| 1131 | 14 | `public void foldOldYears()` | Folds every calendar year whose months are all older than the newest MONTHLY_KEPT, oldest first; nothing in a history of MONTHLY_KEPT months or fewer. |
| 1147 | 10 | `private void foldYear(int from, int to)` | Axis entries [from, to) - one calendar year's months - into one entry at the year's last month, every series by its rule. |
| 1167 | 10 | `private static void foldSeries(String name, List<? extends Number> raw, int axis, int from, int to)` | One series' months for axis entries [from, to), folded in place by its rule (YearBook.kindOf()): FLOW added, RATE averaged, LEVEL - and a series nobody has given a rule, as the year book folds it - the last. |
| 1178 | 30 | `private static Number foldedValue(String name, List<? extends Number> raw, int s, int e)` |  |
| 1210 | 58 | `boolean containsRecordedPrefix(HistorySave prior, int cutoff)` | Exact stored observations, allowing only the same complete-year folding the model performs. |
| 1269 | 4 | `private static Number prefixValue(String name, List<? extends Number> values, int from, int to)` |  |
| 1274 | 4 | `private static boolean hasNull(List<? extends Number> values, int from, int to)` |  |
| 1279 | 6 | `private static boolean sameStoredNumber(Number first, Number second)` |  |
| 1295 | 15 | `void appendMonth(int m, java.util.function.ToDoubleFunction<String> value)` | Harnesses only (0.7.55): one more month on every series this history has, each value asked of `value` by the series' name, then the fold recordMonth() ends with - so a history can be grown past MONTHLY_KEPT without a ... |
| 1323 | 6 | `private static double sum(double[] values)` | A whole array in one figure. |
| 1330 | 1 | `private static double round2(double v)` |  |
| 1331 | 1 | `private static double round4(double v)` |  |
| 1341 | 1 | `private double money2(double v)` | The city's money is rounded in the founding money's cents (REV-CUR1 3): the grid redenominate() leaves the months before a reform on, so one rule holds for both. |
| 1342 | 1 | `private double money4(double v)` |  |
| 1352 | 4 | `static double rate4(double v)` | A rate to four places, or below a tenth to RATE_DIGITS significant figures: a positive rate never records as nought, at any size. |
| 1358 | 1 | `static double rateOnGrid(double v, double unit)` | ...a rate in the city's money, on the founding money's grid at a unit (founding money per one): rate4 of its founding figure, back in the unit. |
| 1359 | 1 | `private double money6(double v)` |  |
| 1360 | 1 | `private double moneySig(double v)` |  |
| 1370 | 1 | `public double getUnit()` | The unit the money series are in, 0 where a history from before CUR1's review does not say. |
| 1376 | 4 | `public HistorySave inUnit(double target)` | This history's money in another unit (founding money per one), in place: what a month loaded from a recording shows beside the recording's history, rebased by every reform since (ReplayCity). |
| 1385 | 5 | `static double roundSig(double v)` | A price per founding share to SHARE_PRICE_DIGITS significant figures; 0 stays 0, and a figure that is not a number is kept as 0, as finite() keeps the rest (JSON holds no NaN). |
| 1392 | 4 | `static double atTodaysPrices(double d)` | The value at today's prices to SHARE_PRICE_DIGITS significant figures, before roundSig scales it back by FACTOR; a zero (and a negative one) stays itself. |
| 1398 | 3 | `static boolean onTodaysGrid(double d)` | True if d is a figure roundSig could have recorded: its six figures at today's prices, times FACTOR, give these very bits back; a figure that is not finite, or that a reform or a fold moved off the grid, is not. |
| 1402 | 1 | `private static double round6(double v)` | Six places, for a price in thousands that four would round to a dime - and to nothing after a reform (0.7.45: the shelf). |
| 1404 | 1 | `private static double finite(double v)` | A reading the file can hold: JSON has no NaN, so a figure not struck yet is kept as 0 (0.7.45's series). |
| 1417 | 232 | `public void restoreFrom(HistorySave loaded)` | Takes over another history wholesale - the load path. |
| 1651 | 1 | `public List<PartnerTrade.Table> getTradeByPartner()` | The finished years of the city's trade by partner (WN3), oldest first; empty on a city with no world market or a history from before it. |
| 1654 | 1 | `public int tradeYears()` | How many finished years of trade by partner the history holds. |
| 1656 | 3 | `boolean hasTradeAtOrAfter(int year)` |  |
| 1661 | 4 | `public void setTradeByPartner(List<PartnerTrade.Table> years)` | Sets the finished years (Game, when a year finishes): a copy of the list; the tables are immutable. |
| 1667 | 6 | `private static Map<String, List<Double>> copyMap(Map<String, List<Double>> from)` | A map of series, copied list by list, and never null - see copy(). |
| 1684 | 3 | `private static<T> List<T> copy(List<T> from)` | A copy, and never null. |
| 1698 | 12 | `public GameFiles.Result saveHistory(GameFiles files, int slot)` | The graph history. |
| 1717 | 5 | `public HistorySave snapshot()` | A copy of this history for the writer thread (UP1, 2026-10-22): every series copied into new lists, whose entries are immutable numbers, by restoreFrom() - the one place every series is listed, so a series added later... |
| 1741 | 9 | `public Later snapshotLater()` | A snapshot of this history that is copied by whoever asks for it first (the save writer), or by the next change of the history. |
| 1752 | 6 | `private void settle()` | Makes every copy still owed, before the series change. |
| 1760 | 20 | **type** `public final class Later` | One snapshotLater(): the copy, made once, on the first get(). |
| 1764 | 1 | `private Later()` _(in HistorySave.Later)_ |  |
| 1767 | 12 | `public HistorySave get()` _(in HistorySave.Later)_ | The snapshot: this history as it stood when it was asked for, copied now if nobody has yet. |
| 1790 | 34 | `public HistorySave cutAt(int lastMonth)` | A copy of this history as it stood at {@code lastMonth} (TR1, 2026-10-31): only the axis entries whose month is at most it, and what every series held for them. |
| 1826 | 3 | `private static void dropEmpty(Map<String, List<Double>> series)` | The series of a keyed map that a cut left with no point, gone with their names (cutAt()). |

### READING (lines 1830-2055)

| line | len | member | says |
|---:|---:|---|---|
| 1839 | 1 | `public int months()` | How many entries the axis has - a month each, and since 0.7.55 a year each for the oldest yearlyPoints() of a history past MONTHLY_KEPT. |
| 1842 | 1 | `public List<Integer> getMonth()` | The axis: each entry's month, and a folded year's last month (0.7.55). |
| 1844 | 1 | `String getSavePairToken()` |  |
| 1845 | 1 | `String getCityId()` |  |
| 1846 | 1 | `String getTimelineId()` |  |
| 1847 | 1 | `Map<String, Integer> getTimelineAncestors()` |  |
| 1848 | 5 | `void setTimeline(String id, Map<String, Integer> ancestors)` |  |
| 1854 | 4 | `void setCityId(String id)` |  |
| 1860 | 4 | `void setSavePairToken(String token)` | Metadata changes settle older lazy snapshots before touching their source. |
| 1866 | 4 | `void trustLoadedPair(boolean trusted)` | Only a newly accepted load may restore trust; a later city month or successful city write proves nothing. |
| 1871 | 1 | `boolean isUntrusted()` |  |
| 1874 | 12 | `boolean orderedAxis()` | Folded years still occupy strictly increasing positions on the same axis. |
| 1887 | 4 | `boolean endsAt(int cityMonth)` |  |
| 1893 | 7 | `String writeProblem(int cityMonth)` | A refused history write remains a partial result even when the city itself lands. |
| 1902 | 1 | `public int yearlyPoints()` | How many of the axis's entries, from the first, are folded years (0.7.55); 0 in a history of MONTHLY_KEPT months or fewer. |
| 1905 | 3 | `public int monthsIn(int i)` | The months axis entry i holds: 1 for a month, and a folded year's months (0.7.55). |
| 1910 | 3 | `public int firstMonthOf(int i)` | The first month axis entry i holds: its own month for a month, a folded year's first (0.7.55). |
| 1915 | 5 | `public int monthsLived()` | How many months the city has lived: every entry's months together (0.7.55) - months() until a year folds. |
| 1929 | 9 | `public int back(int i, int months)` | The entry `months` months before entry i (0.7.55): the month that far back, or the folded year that holds it - so "a year before" a folded year is the year before it, and before a month in the first year after the fol... |
| 1958 | 8 | `public double[] aligned(String name)` | A series as doubles, padded at the FRONT to the full month axis. |
| 1977 | 21 | `public double[] alignedTail(String name, int n)` | The last {@code n} entries of aligned(name), and no more of it (UP2): the same figures as aligned(name)'s tail, value for value - the front padding as NaN, a folded year's flow as its monthly average where the tail re... |
| 2004 | 17 | `public double[] monthlyWindow(String name, int throughMonth, int count)` | Exactly {@code count} calendar months ending at {@code throughMonth}, oldest first. |
| 2023 | 10 | `int firstInWindow(int throughMonth, int count)` | First interval that could overlap the calendar window; no whole-history scan for a recent window. |
| 2035 | 4 | `int monthsInWindow(int i, int throughMonth, int count)` | The represented dates of one entry inside a calendar window, including a clipped folded interval. |
| 2041 | 14 | `public double[] raw(String name)` | A series as it is stored, padded at the front as aligned() is: a folded year's flow is the year's sum (0.7.55). |

### a series' record, counted (0.7.9) (lines 2056-2883)

| line | len | member | says |
|---:|---:|---|---|
| 2069 | 8 | `public int monthsUnder(String series, String line)` | Months in which both series were recorded and the first stood under the second: the bank's months under its capital target (bankCapitalRatio against bankCapitalTarget). |
| 2079 | 6 | `public int monthsUnder(String series, double level)` | ...and under a fixed level: its months under the city's minimum. |
| 2087 | 6 | `public int monthsRecorded(String series)` | Months a series was recorded in - a folded year's months each (0.7.55). |
| 2095 | 5 | `public double total(String series)` | A flow added up over the months it was recorded: the stored figures, so a folded year adds its sum (0.7.55). |
| 2108 | 7 | `public double changeOver(String series, int months)` | How far a series has moved over the last `months` months, as a share of where it stood then: the last recorded value over the one `months` entries before it, less one (0.7.35: the Trade tab's rate this month and over ... |
| 2121 | 3 | `public double recentTotal(String series, int months)` | A flow added up over the last `months` months only, those recorded among them (0.7.35: the Trade tab's year of exports and imports). |
| 2126 | 17 | `public double recentTotal(String series, int months, int throughMonth)` | The same available-flow sum, anchored to a caller's actual calendar month rather than the graph's endpoint. |
| 2149 | 16 | `public double worstYear(String series)` | A flow's worst year: the largest sum of any twelve months in a row since it was first recorded - over fewer than twelve, what there is. |
| 2167 | 17 | `private double worstYear(double[] a, int base)` | worstYear()'s twelve months in a row, over a run of months. |
| 2191 | 15 | `public static double[] runningTotal(double[] monthly)` | A monthly series summed from its first recorded month, for the running totals of the dead. |
| 2212 | 3 | `public double[] runningTotal(String series)` | ...and a series of this history summed from its first recorded entry (0.7.55): off the stored figures, so a folded year adds its sum - what City History's running totals read. |
| 2217 | 211 | `public Map<String, List<? extends Number>> seriesByName()` | Every stored series, by the name the screen asks for. |
| 2430 | 1 | `public List<Double> getCash()` | The originals, still here because other code and the harnesses read them. |
| 2431 | 1 | `public List<Double> getGdp()` |  |
| 2432 | 1 | `public List<Double> getDebt()` |  |
| 2433 | 1 | `public List<Double> getInterestRate()` |  |
| 2434 | 1 | `public List<Long> getJobs()` |  |
| 2435 | 1 | `public List<Long> getWorkforce()` |  |
| 2436 | 1 | `public List<Long> getOutOfWork()` |  |
| 2437 | 1 | `public List<Long> getPopulation()` |  |
| 2450 | 62 | `public void redenominate(double scale)` | Redraws the city's whole history in the new unit. |
| 2514 | 9 | `private static void scaleAll(double scale, List<Double>...series)` |  |
| 2530 | 17 | `public HistorySave slim(java.util.Set<String> keep)` | A history with this one's axis and only the named series (LB3): every other series empty, so it reads as not recorded, a name this history has no series of ignored. |
| 2549 | 3 | `private void trimFoldedMonths()` | foldedMonths cut to the axis's length: a history can never hold more folded years than it has months (slim and readKept). |
| 2560 | 31 | `static HistorySave readKept(Reader in, Set<String> keep)` | What slim(keep) gives on the history in `in`, without the whole parse (LB4): every series but the kept ones is skipped as the JSON is read (Gson skips the key of a field the exclusion strategy drops, building nothing ... |
| 2593 | 16 | `private static List<Double> packed(List<Double> list)` | A series as a PackedDoubles, null entries kept; a null series is an empty one. |
| 2611 | 21 | `private static Set<String> keptFields(Set<String> keep)` | The names of the fields readKept reads: the axis and foldedMonths (all slim copies besides the series) and the field behind each kept series, found as slim finds it, through seriesByName(). |
| 2634 | 40 | **type** `private static final class PackedDoublesAdapter extends TypeAdapter<List<Double>>` | The Gson adapter of a kept List<Double> series: a PackedDoubles, null entries kept, a null list read as an empty one. |
| 2636 | 23 | `public List<Double> read(JsonReader in) throws IOException` _(in HistorySave.PackedDoublesAdapter)_ |  |
| 2661 | 12 | `public void write(JsonWriter out, List<Double> list) throws IOException` _(in HistorySave.PackedDoublesAdapter)_ |  |
| 2682 | 11 | **type** `private static final class TodaysSeries extends TypeAdapter<List<Double>>` | CU2 (REV-CU2-1): the file's form of the eight prices roundSig records (the wage, the rent, food, materials, ore, ground and each company's two share prices): six figures at today's prices write short, {"todays":[1.234... |
| 2684 | 3 | `public List<Double> read(JsonReader in) throws IOException` _(in HistorySave.TodaysSeries)_ |  |
| 2689 | 3 | `public void write(JsonWriter out, List<Double> list) throws IOException` _(in HistorySave.TodaysSeries)_ |  |
| 2695 | 31 | **type** `private static final class TodaysSeriesByCompany extends TypeAdapter<Map<String, List<Double>>>` | CU2 (REV-CU2-1): the same form for a company's series, an object of company to series, in the map's order, each series by the rule of TodaysSeries. |
| 2697 | 14 | `public Map<String, List<Double>> read(JsonReader in) throws IOException` _(in HistorySave.TodaysSeriesByCompany)_ |  |
| 2713 | 12 | `public void write(JsonWriter out, Map<String, List<Double>> byCompany) throws IOException` _(in HistorySave.TodaysSeriesByCompany)_ |  |
| 2728 | 27 | `private static void writeTodaysSeries(JsonWriter out, List<Double> list) throws IOException` | A series as {"todays":[...]} if it has a value and every value is on roundSig's grid, else as the plain array Gson writes a List<Double>; null stays null. |
| 2757 | 18 | `private static List<Double> readTodaysSeries(JsonReader in) throws IOException` | A series from either form: the plain array as written, or "todays" times FACTOR (the product roundSig makes); null entries stay where they were, a null series is null. |
| 2777 | 13 | `private static void readDoublesInto(JsonReader in, List<Double> into, boolean todays) throws IOException` | The array at the reader as boxed doubles, nulls kept; the entries of a "todays" array are multiplied by FACTOR, as roundSig multiplies, the others are the file's own doubles. |
| 2792 | 44 | **type** `private static final class PackedLongsAdapter extends TypeAdapter<List<Long>>` | The Gson adapter of a kept List<Long> series: a PackedLongs, null entries kept, a null list read as an empty one. |
| 2794 | 27 | `public List<Long> read(JsonReader in) throws IOException` _(in HistorySave.PackedLongsAdapter)_ |  |
| 2823 | 12 | `public void write(JsonWriter out, List<Long> list) throws IOException` _(in HistorySave.PackedLongsAdapter)_ |  |
| 2838 | 21 | **type** `static final class PackedDoubles extends AbstractList<Double> implements RandomAccess` | A kept List<Double> series as a double[] (LB4): read only, a null entry (a BitSet, allocated only when one is met) reads back as null, so equals and hashCode are the boxed list's. |
| 2842 | 4 | `PackedDoubles(double[] values, BitSet nulls)` _(in HistorySave.PackedDoubles)_ |  |
| 2848 | 3 | `public int size()` _(in HistorySave.PackedDoubles)_ |  |
| 2853 | 5 | `public Double get(int index)` _(in HistorySave.PackedDoubles)_ |  |
| 2861 | 21 | **type** `static final class PackedLongs extends AbstractList<Long> implements RandomAccess` | A kept List<Long> series as a long[] (LB4): read only, a null entry reads back as null, as PackedDoubles. |
| 2865 | 4 | `PackedLongs(long[] values, BitSet nulls)` _(in HistorySave.PackedLongs)_ |  |
| 2871 | 3 | `public int size()` _(in HistorySave.PackedLongs)_ |  |
| 2876 | 5 | `public Long get(int index)` _(in HistorySave.PackedLongs)_ |  |

