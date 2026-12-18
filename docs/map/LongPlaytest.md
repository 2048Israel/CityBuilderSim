# LongPlaytest.java - 11,917 lines · 287 methods · 181 constants · harnesses

`ham/citybuildersim/LongPlaytest.java` - generated 2026-12-17 by CodeMap; line numbers are as of that run.

> A city played for 2,400 months at the gate and 4,000 once a night on main
> (tools/nightly.sh), the way a person plays.
> 
> WHY NOT JUST simulateMonths(4000)
> 
> A single long skip is one input. It exercises the month loop and almost
> nothing else: the player never intervenes, so the city settles into whatever
> equilibrium it finds in the first fifty months and then repeats it. Every bug
> that lives in the interaction between DECIDING and SIMULATING - the ones that
> need something to be built, taxed, borrowed against, saved or reloaded partway
> through - is invisible to it.
> 
> So this alternates. Short hands-on stretches where an advisor looks at the
> city and does something about it, long skips where it just runs, policy
> changes, borrowing, land purchases, demolitions, and save/reload round trips
> partway through. Roughly the shape of a real session, repeated about once
> every thirty months.
> 
> WHAT IT IS LOOKING FOR
> 
> Not "did it finish". A simulation that runs forever while quietly printing
> nonsense is worse than one that throws. Every month is audited against a list
> of things that must be true of any city in any state (below), and every
> reload is checked against the game it came from to the cent. Findings are
> deduplicated and reported with the month they first appeared, because a
> problem that starts at month 900 and a problem that starts at month 3 are
> different problems.

**Uses:** [Game](Game.md) (216), [MoneyAudit](MoneyAudit.md) (134), [BuildAdvice](BuildAdvice.md) (62), [CityMap](CityMap.md) (55), [Good](Good.md) (51), [Sector](Sector.md) (47), [Sectors](Sectors.md) (42), [Equity](Equity.md) (40), [BusinessDebtManager](BusinessDebtManager.md) (39), [BuildingsTemplate](BuildingsTemplate.md) (39), [Ports](Ports.md) (30), [Exchange](Exchange.md) (30), [GameFiles](GameFiles.md) (27), [Founding](Founding.md) (25), [Bank](Bank.md) (23), [CareType](CareType.md) (23), [LandManager](LandManager.md) (20), [TaxPolicy](TaxPolicy.md) (20), [PriceLevel](PriceLevel.md) (19), [HouseholdBalance](HouseholdBalance.md) (16), [DebtManager](DebtManager.md) (16), [TreasuryFund](TreasuryFund.md) (15), [AgeBand](AgeBand.md) (14), [Debt](Debt.md) (14), [WageBand](WageBand.md) (14), [LandParcel](LandParcel.md) (14), [SpreadPlanner](SpreadPlanner.md) (14), [BuildingManager](BuildingManager.md) (13), [Crime](Crime.md) (13), [DistrictPlan](DistrictPlan.md) (12)... and 105 more

**Used by (120):** [AlertsCheck](AlertsCheck.md), [AuctionCheck](AuctionCheck.md), [AutoBuildCheck](AutoBuildCheck.md), [BankRulesCheck](BankRulesCheck.md), [BondCheck](BondCheck.md), [BondPremiumCheck](BondPremiumCheck.md), [BooksPanelCheck](BooksPanelCheck.md), [BuildAdviceCheck](BuildAdviceCheck.md), [BuildingStackCheck](BuildingStackCheck.md), [BusinessServicesCheck](BusinessServicesCheck.md), [CapitalGainsCheck](CapitalGainsCheck.md), [CarCheck](CarCheck.md), [CardCheck](CardCheck.md), [CausesOfDeathCheck](CausesOfDeathCheck.md), [CentralBankCheck](CentralBankCheck.md), [CentralBankStatementCheck](CentralBankStatementCheck.md), [ChainViewCheck](ChainViewCheck.md), [ChildcareCheck](ChildcareCheck.md), [ClockCheck](ClockCheck.md), [ConsoleBench](ConsoleBench.md), [ConstructionPageCheck](ConstructionPageCheck.md), [CopperRefiningCheck](CopperRefiningCheck.md), [CreditCheck](CreditCheck.md), [CreditCrunchCheck](CreditCrunchCheck.md), [DemoCapCheck](DemoCapCheck.md), [DenominationCheck](DenominationCheck.md), [DeterminismCheck](DeterminismCheck.md), [DrawnEdgeCheck](DrawnEdgeCheck.md), [ER1Check](ER1Check.md), [EarthFoundingCheck](EarthFoundingCheck.md), [EducationCheck](EducationCheck.md), [ExchangeRateCheck](ExchangeRateCheck.md), [FarmlandReserveCheck](FarmlandReserveCheck.md), [FinancesPanelCheck](FinancesPanelCheck.md), [FollowBench](FollowBench.md), [FoodProcessingCheck](FoodProcessingCheck.md), [ForeignDebtCheck](ForeignDebtCheck.md), [FoundingSchoolsCheck](FoundingSchoolsCheck.md), [FrameCheck](FrameCheck.md), [GdpCheck](GdpCheck.md), [GovernmentPlayerCheck](GovernmentPlayerCheck.md), [GovernmentViewCheck](GovernmentViewCheck.md), [GroceryCheck](GroceryCheck.md), [GroundSkipCheck](GroundSkipCheck.md), [HarbourRenders](HarbourRenders.md), [HeldQuotesCheck](HeldQuotesCheck.md), [HomePowerCheck](HomePowerCheck.md), [HomeRailCheck](HomeRailCheck.md), [HouseholdFlowCheck](HouseholdFlowCheck.md), [HouseholdStageCheck](HouseholdStageCheck.md), [HousingChoiceCheck](HousingChoiceCheck.md), [HousingDoorCheck](HousingDoorCheck.md), [HousingMarketCheck](HousingMarketCheck.md), [IndustryRingCheck](IndustryRingCheck.md), [IndustryViewCheck](IndustryViewCheck.md), [InvestCheck](InvestCheck.md), [IslandLinkCheck](IslandLinkCheck.md), [IssueCapCheck](IssueCapCheck.md), [KeptCheck](KeptCheck.md), [KeptPaperFixture](KeptPaperFixture.md), [LandCheck](LandCheck.md), [LandClassRenders](LandClassRenders.md), [LandmassCheck](LandmassCheck.md), [LuxuryRetailCheck](LuxuryRetailCheck.md), [MapCheck](MapCheck.md), [MapHooksCheck](MapHooksCheck.md), [MonetaryCheck](MonetaryCheck.md), [MoneyPagesCheck](MoneyPagesCheck.md), [MoneyReformCheck](MoneyReformCheck.md), [MoneyWordsCheck](MoneyWordsCheck.md), [MortgageCheck](MortgageCheck.md), [NeedsBarCheck](NeedsBarCheck.md), [OilCheck](OilCheck.md), [OilViewCheck](OilViewCheck.md), [OrderDoorCheck](OrderDoorCheck.md), [OrderSearchCheck](OrderSearchCheck.md), [OwnerCheck](OwnerCheck.md), [PagePictures](PagePictures.md), [PanelPagesCheck](PanelPagesCheck.md), [ParkingCheck](ParkingCheck.md), [PartnersCheck](PartnersCheck.md), [PlanCheck](PlanCheck.md), [PolicyPagesCheck](PolicyPagesCheck.md), [PolicyPreviewCheck](PolicyPreviewCheck.md), [PortCheck](PortCheck.md), [PriceLevelCheck](PriceLevelCheck.md), [PromisesFlowCheck](PromisesFlowCheck.md), [PublicLicenceCheck](PublicLicenceCheck.md), [RankingsCheck](RankingsCheck.md), [RefineryViewCheck](RefineryViewCheck.md), [ReloadCheck](ReloadCheck.md), [ReplayCheck](ReplayCheck.md), [ReplayMoveProbe](ReplayMoveProbe.md), [ResearchCheck](ResearchCheck.md), [RestaurantsCheck](RestaurantsCheck.md), [RoadCheck](RoadCheck.md), [RunRenders](RunRenders.md), [SankeyCheck](SankeyCheck.md), [SankeyPaneSections](SankeyPaneSections.md), [SaveCompatibilityCheck](SaveCompatibilityCheck.md), [SaveFileCheck](SaveFileCheck.md), [SaveSlotCheck](SaveSlotCheck.md), [ScaleCheck](ScaleCheck.md), [SectorFlowCheck](SectorFlowCheck.md), [SectorPictureCheck](SectorPictureCheck.md), [SectorStatementCheck](SectorStatementCheck.md), [SectorsViewCheck](SectorsViewCheck.md), [ShadowBasket](ShadowBasket.md), [ShortSellingCheck](ShortSellingCheck.md), [SicknessCheck](SicknessCheck.md), [SlopeCheck](SlopeCheck.md), [SlopeRenders](SlopeRenders.md), [SubstationCheck](SubstationCheck.md), [UiProbe](UiProbe.md), [UiSteadyCheck](UiSteadyCheck.md), [Village1900Check](Village1900Check.md), [WellCheck](WellCheck.md), [WorldMarketCheck](WorldMarketCheck.md), [ZoningCheck](ZoningCheck.md), [ZoningViewCheck](ZoningViewCheck.md)

## Sections

| line | section |
|---:|---|
| 69 | FINDINGS |
| 88 | · `worst` MEANT `first`, AND THE PRINTOUT SAID SO (2026-09-09). |
| 130 | THE AUDIT |
| 201 | · A mechanic that is not counted over a real run is a mechanic nobody |
| 432 | RETIREMENT'S POSTS OVER A YEAR (RT3) |
| 1347 | · THE CONSERVATION LAWS, ON EVERY MONTH OF THE RUN (GT1, 2026-11-02) |
| 1414 | THE HOUSEHOLDS' OWN LINES, HELD AT NOUGHT (HL2, 2026-12-10) |
| 1654 | THE PARTNERS' MONTH AND THE ACCOUNTS', AND THE INVESTORS' COUNT OF MATERIALS, ON EVERY MONTH OF THE RUN (TPF1 and MTI... |
| 1787 | THE WINDOW'S SETTLES, WATCHED (WM1, 2026-11-29) |
| 2213 | · · AND NOTHING MOVED AFTER THE AUDIT STRUCK. |
| 2912 | THE ADVISOR |
| 2930 | WHO IS PLAYING (2026-09-17) |
| 2995 | THE CITY'S ESSENTIAL WORKS (AW1, 2026-11-12) |
| 3099 | THE RATE, HELD (2026-09-21) - the measurement 7.0 turns green |
| 3138 | THE FOUNDING, AS A CHOICE (0.7.10) |
| 3183 | THE WORLD BEYOND THE CITY (WN1; spec-nations 7.3) |
| 3203 | ON THE REAL EARTH (0.7.121, batch E4; the project's spec-earth.md 8) |
| 3292 | THE TRACE, BESIDE THE REPORT (0.7.10) |
| 3711 | THE CITY'S FUND AND THE BANK'S RESCUE, STATED (0.7.14) |
| 3752 | WAGES AGAINST THE INDEX (2026-09-21) |
| 3776 | THE CITY'S OWN PAPER, FOR THE ENSEMBLE (2026-09-21) |
| 3795 | THE HOLDINGS DIAL, HELD (0.7.1) |
| 3812 | THE CEILING, SET (0.7.2) |
| 3827 | THE TARGET, SET (0.7.4) |
| 4211 | · THE TWO THINGS THAT ARE NOT PURCHASES, done first and for free. |
| 4266 | · AND EVERYTHING THAT IS A PURCHASE. |
| 4650 | · AND THE BEST OF THEM WINS. |
| 4884 | THE PORTS (0.7.86, batch O9; docs/studies/spec-oil.md 5's O9 row) |
| 5276 | THE GROUND, WATCHED ACROSS A SKIP (LP-G1, 2026-11-23) |
| 7085 | RUNNING MONTHS |
| 7513 | SAVE / RELOAD, MID-RUN |
| 7522 | THE MONEYS' OWN REFORM ON ITS REAL DATE, AGAINST ITS TWIN (REV-CUR1 2) |
| 7993 | (untitled) |
| 8001 | · what the accounts added back (0.7.136, batch FX1) |
| 8026 | · the city's fund and the bank's rescue (0.7.14) |
| 8127 | · the fund's cost basis (0.7.39) |
| 8175 | · an Insane founding (0.7.14) |
| 8291 | · · founding: a few months at a time, by hand |
| 8388 | · · then the real rhythm |
| 8528 | · · the report |
| 8649 | · · BUSINESS SERVICES - and the point of printing it is the MECHANISM, |
| 10246 | THE DOOR FOR ui.UiProbe (UP1, 2026-10-23) |
| 10693 | · 1. a city that prospers |
| 10738 | · AND A BUS, WHICH IS THE WHOLE REASON THIS LINE EXISTS (2026-09-16). |
| 10803 | · AND LAND PAID FOR OUT OF THE VAULT (0.7.6). |
| 10832 | · 2. a city under stress |
| 10895 | · AND NOTHING MOVES AFTER THE AUDIT HAS STRUCK. |
| 10944 | · 4. AND A WORKS THAT MAKES ITS OWN POWER AND BUYS ITS CONSUMABLES |
| 10999 | · OLD STEEL (0.7.123, batch I4; OldMetal): a Scrap Yard buys the |
| 11075 | · OLD COPPER (0.7.133, batch I8; OldMetal.copper(), the spec's 2.9): |
| 11138 | · THE CITY'S PAPER ON ITS BOOKS (CD3, spec-city-debt.md section 5; |
| 11253 | · 12. the services' upkeep is bought of Business Services |
| 11347 | · 13. the households' books close |
| 11392 | · 14. a cent that vanishes from a household is seen |
| 11419 | · 15. a bond's face that no cell holds is named |
| 11546 | · 16. what comes off the payslips is in transit a press |
| 11614 | 17. the lines no measured city exercised have a caused month (HL2) |
| 11892 | 18. the own lines are held each at nought, not by their sum (HL2, REV-HL2) |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 51 | `LongPlaytest.TARGET_MONTHS` | `Integer.getInteger("playtest.months", 2400)` | The run's length: 2,400 months at the gate, 4,000 nightly (GT1, 2026-11-02: what 2026-11-01 found showed between months 1,100 and 1,800), or -Dplaytest.months=N for a look at one mechanic (a trace of its own, not the ... |
| 54 | `LongPlaytest.BENCH_FROM` | `2000` | The month-cost benchmark's first month (SSP1; Jerus 2026-12-09, "a slower game is not allowed"): the model's CPU is timed from here to BENCH_TO, the same months of this city at every gate and every nightly, and printe... |
| 57 | `LongPlaytest.BENCH_TO` | `2400` | The benchmark's last month: the gate's last (TARGET_MONTHS at the gate), so a gate's 2,400 months and a nightly's 4,000 time the same 400. |
| 60 | `LongPlaytest.MONTH_COST_LINE` | `"MONTH COST "` | The line's opening words, which ship.sh finds in this harness's log: the figure follows them, ms of the model thread's CPU a month. |
| 67 | `LongPlaytest.INDUSTRIAL_TUITION_GRANT` | `0.5` | The industrial city's students' grant, a share of the course's tuition: half, under TaxPolicy's TUITION_SHARE ceiling. |
| 77 | `LongPlaytest.findings` | `new LinkedHashMap<>()` |  |
| 183 | `LongPlaytest.illnessDeathsByBand` | `new double [ AgeBand.values().length ]` | The long sick (2026-09-11): who died of staying sick, by band, and the most ever ill past two months. |
| 185 | `LongPlaytest.deathsByBandRun` | `new double [ AgeBand.values().length ]` | Everyone who died, by band, and the orphans and the unhoused among them (2026-09-11). |
| 250 | `LongPlaytest.portBilledMonths` | `new int [ Ports.Cargo.values().length ]` | THE PORTS DIVISION OVER THE RUN (FR3, docs/queue/FR3.md 6 item 10): by kind of cargo, the months the division billed handling, the tonnes it handled and the last quote it struck; the handling billed and the port dues ... |
| 251 | `LongPlaytest.portTonnesRun` | `new double [ Ports.Cargo.values().length ]` |  |
| 252 | `LongPlaytest.portLastQuote` | `new double [ Ports.Cargo.values().length ]` |  |
| 276 | `LongPlaytest.BY_YEAR` | `{ "Gravel Road", "Paved Road", "Elevated Highway", "Rail Depot", "Rail Termin...` | THE ROADS AND THE RAILS BY YEAR (FR7, 2026-10-18; its brief's 5: "count in a real run how many highways, paved and gravel roads a long playtest builds, and in which years; the same for the rail rungs"): for each of th... |
| 279 | `LongPlaytest.byYearFirst` | `new int [ BY_YEAR.length ]` | ...the first month each stood, 0 for never. |
| 281 | `LongPlaytest.byYearAt` | `new long [ BY_YEAR.length ] [ 3 ]` | ...and how many stood at months 1,000, 2,000 and 3,000. |
| 286 | `LongPlaytest.FAR_FROM_PARITY` | `2.0` | How far from parity, as a multiple of it, a weak currency has to be to count as far from it. |
| 302 | `LongPlaytest.dialPath` | `new java.util.ArrayList<>()` | Every month's policy rate, for the dial's min, median and max over the run. |
| 304 | `LongPlaytest.inflationPath` | `new java.util.ArrayList<>()` | Every month's inflation reading, once the index has a year to read, for its median. |
| 313 | `LongPlaytest.spendPath` | `new java.util.ArrayList<>()` | Every month's spend factor (0.7.3): the share of their spending above subsistence the households planned at, on the month's real deposit rate - HouseholdBalance.getSpendFactor() after the month. |
| 331 | `LongPlaytest.bankNii` | `new double [ 12 ], bankFees = new double [ 12 ], bankOther = new double [ 12 ...` | THE BANK AS A BUSINESS (0.7.7): a trailing year of its statement, for the checkpoint line that prints its price build-up beside its margin, its cost ratio, its fee share and its return on equity - and the run's deposi... |
| 348 | `LongPlaytest.bankYears` | `new java.util.ArrayList<>()` | THE BANK'S CAPITAL, YEAR BY YEAR (0.7.8): its capital ratio and its own target averaged over each year, its return on the equity it opened the year with, its provisions over the loans it made (the businesses' and the ... |
| 371 | `LongPlaytest.watchSpell` | `new java.util.HashMap<>()` |  |
| 384 | `LongPlaytest.refusedOnPrice` | `new java.util.TreeMap<>()` |  |
| 394 | `LongPlaytest.houseReasons` | `new java.util.TreeMap<>()` |  |
| 429 | `LongPlaytest.salvageSpareBySector` | `new java.util.TreeMap<>()` | ...the spare-capacity rule's by the seller (RT1: how often a farm or a food plant retires in a real run, which until RT1 no city at the founding's level did). |
| 512 | `LongPlaytest.openedByStance` | `new java.util.TreeMap<>()` |  |
| 667 | `LongPlaytest.deskOverEquity` | `new java.util.ArrayList<>()` |  |
| 679 | `LongPlaytest.sharePriceOverFair` | `new java.util.ArrayList<>()` | 0.7.12 ROUND 2: the shares on the book, the dividends, and the default point - month by month, for the report's round-2 lines. |
| 683 | `LongPlaytest.refusedAtLineBySector` | `new java.util.LinkedHashMap<>()` |  |
| 718 | `LongPlaytest.deskBookAtFair` | `new java.util.ArrayList<>(), deskLargestPosition = new java.util.ArrayList<>()` |  |
| 798 | `LongPlaytest.companyTillsRun` | `new java.util.ArrayList<>()` | ---- 0.7.12 round 4: the companies' cash, the desk's excess, and can't pay means default ---- |
| 809 | `LongPlaytest.interimSeen` | `new java.util.IdentityHashMap<>()` |  |
| 810 | `LongPlaytest.interimLost` | `java.util.Collections.newSetFromMap(new java.util.IdentityHashMap<>())` |  |
| 811 | `LongPlaytest.cannotPayBySector` | `new java.util.TreeMap<>()` |  |
| 812 | `LongPlaytest.cannotPayForgivenBySector` | `new java.util.TreeMap<>()` |  |
| 813 | `LongPlaytest.cannotPayByReason` | `new java.util.EnumMap<>(BusinessDebtManager.ShortReason.class)` |  |
| 814 | `LongPlaytest.cannotPayForgivenByReason` | `new java.util.EnumMap<>(BusinessDebtManager.ShortReason.class)` |  |
| 815 | `LongPlaytest.cannotPaySpell` | `new java.util.HashMap<>()` |  |
| 818 | `LongPlaytest.cannotPaySpellBanned` | `new java.util.HashMap<>()` |  |
| 821 | `LongPlaytest.limitedBySector` | `new java.util.TreeMap<>()` | ---- round 6: buy only what it can pay for ---- |
| 822 | `LongPlaytest.forgoneBySector` | `new java.util.TreeMap<>()` | stock, inputs, fleet |
| 823 | `LongPlaytest.shelfShortBySector` | `new java.util.TreeMap<>()` | stock, inputs, fleet |
| 824 | `LongPlaytest.limitedLastMonth` | `new java.util.HashSet<>()` | all, after a cut |
| 827 | `LongPlaytest.defaultsOnStockBySector` | `new java.util.TreeMap<>()` |  |
| 828 | `LongPlaytest.defaultsAfterCutBySector` | `new java.util.TreeMap<>()` |  |
| 829 | `LongPlaytest.luxuryLeverage` | `new java.util.ArrayList<>()` |  |
| 830 | `LongPlaytest.RETAILERS` | `java.util.Set.of("Retail", "Restaurants", "Luxury Retail")` |  |
| 893 | `LongPlaytest.wageSpell` | `new java.util.HashMap<>()` | ---- round 7: a sector paying out more in wages than it takes in, on interim loans; a new sector's first year ---- |
| 894 | `LongPlaytest.wageSpells` | `new java.util.TreeMap<>()` | spells of a year or more, longest, its start |
| 895 | `LongPlaytest.firstPlant` | `new java.util.TreeMap<>()` | spells of a year or more, longest, its start |
| 896 | `LongPlaytest.bannedFirstYear` | `new java.util.TreeMap<>()` |  |
| 898 | `LongPlaytest.firstBillDefault` | `new java.util.TreeMap<>()` | ---- round 8: a cash-flow default on a new sector's first bill: {the month, 1 if it was lent in the interim} ---- |
| 902 | `LongPlaytest.lastProject` | `new java.util.HashMap<>()` | ...a ceiling default in the month after the sector bought plant with a loan; and a shell: a sector holding no plant, nothing built and nothing on site, that owes something - its defaults, what they left unpaid and wha... |
| 904 | `LongPlaytest.shellDefaults` | `new java.util.TreeMap<>()` |  |
| 905 | `LongPlaytest.shellSpell` | `new java.util.HashMap<>()` |  |
| 1057 | `LongPlaytest.MARKET_MONTHS` | `{ 600, 1200, 2400 }` | The months the MARKET line prints: EM1's before-and-after (its brief), and the run's last. |
| 1060 | `LongPlaytest.marketCum` | `new java.util.HashMap<>()` |  |
| 1106 | `LongPlaytest.BUBBLE_RATIO` | `10` | A share's last trade this many times its best bid, or its quote this many times its fair value, is a bubble month. |
| 1296 | `LongPlaytest.OLD_DIAL_STOP` | `.25` | The dial's stop before 0.7.2, for counting the months the uncapped dial spends past it. |
| 1380 | `LongPlaytest.HOMES_POWER_SHARE_LOW` | `0.01` | The floor of the band the median modern year's homes' power must land in, as a share of the households' spending (PW8, the orchestrator's call (C), 2026-12-08, 13:56 and 17:30: the median year, the typical home, is wh... |
| 1388 | `LongPlaytest.HOMES_POWER_SHARE_HIGH` | `0.04` | The ceiling of that band, the real one: the CEX puts electricity at 2.3% of a consumer unit's spending (BLS, Consumer Expenditures in 2023: $1,754 of $77,280). |
| 1396 | `LongPlaytest.HOMES_POWER_SHARE_CEILING` | `0.08714` | The hard ceiling no single modern year may pass: the highest national average electricity share of households' consumption Eurostat records, Bulgaria's 87.14 per mille in 2004 (HICP item weights, prc_hicp_inw, CP0451 ... |
| 1398 | `LongPlaytest.HOMES_POWER_FROM` | `1999, HOMES_POWER_TO = 2024` | The modern years the band is asserted in, the first and the last (the span the orchestrator named, 1999-2024). |
| 1400 | `LongPlaytest.REAL_HOME_KWH_MONTH` | `899` | A real home's draw, kWh a month: a US residential customer's 10,791 kWh in 2022, 899 a month (EIA). |
| 1406 | `LongPlaytest.homesPowerByYear` | `new java.util.TreeMap<>()` | PW8: by calendar year, the households' homes' power, their spending, the months played of the year, and what the share is made of (homesPowerShare()): the kWh billed, the households (a month's count, summed), the mont... |
| 1408 | `LongPlaytest.homesPricedAt` | `new java.util.TreeMap<>()` | PW8: by calendar year, the months each plant was the dearest that ran, the plant a home's kWh was priced at (homesPowerShare()). |
| 1477 | `LongPlaytest.HOMES_POWER_MEDIAN_OUTSIDE` | `"the median modern year's homes' power is outside its band of the households'...` | The finding when the median modern year's homes' power is outside HOMES_POWER_SHARE_LOW to HOMES_POWER_SHARE_HIGH. |
| 1479 | `LongPlaytest.HOMES_POWER_OVER_CEILING` | `"a modern year's homes' power is over the highest national share of the house...` | The finding for each modern year whose homes' power is over HOMES_POWER_SHARE_CEILING. |
| 1558 | `LongPlaytest.FOOD_BROKEN` | `"food was not conserved"` |  |
| 1559 | `LongPlaytest.POWER_BROKEN` | `"the utility's electricity revenue is not what the sectors and the households...` |  |
| 1560 | `LongPlaytest.WATER_BROKEN` | `"the water utility's revenue is not what the sectors were charged"` |  |
| 1668 | `LongPlaytest.YOUNG_TOWN_MONTHS` | `240` | The young town's months (TPF1): months 1 to this one. |
| 1670 | `LongPlaytest.BIG_CITY_MONTHS` | `400` | The big city's months (TPF1): this many, ending at the run's last (TARGET_MONTHS). |
| 1672 | `LongPlaytest.MATERIALS_SLACK` | `1e-9` | The units a month's float sums may part by in MTI1's comparison, a month at a time: a whole unit's ten-thousand-millionth. |
| 1782 | `LongPlaytest.WINDOW_LENT_PAST` | `"the window lent beyond eligible collateral after haircuts", WINDOW_CALL_MISS...` | The findings the window's settles can raise: the cap's (CBK3's own), and WM1's three on the margin call. |
| 2960 | `LongPlaytest.ATTENTIVE` | `"attentive".equalsIgnoreCase(System.getProperty("playtest.player", "occasiona...` | True when this run is played by somebody paying attention. |
| 2967 | `LongPlaytest.SCHOOLS` | `Boolean.getBoolean("playtest.schools")` | -Dplaytest.schools=true: the city builds schools, which the advisor never does. |
| 2970 | `LongPlaytest.CHILDCARE` | `Boolean.getBoolean("playtest.childcare")` | -Dplaytest.childcare=true (0.7.71, batch N2): the city builds childcare by the build advice's own card, which the advisor never does. |
| 3000 | `LongPlaytest.WORKS_LOW` | `.20` | A service under a fifth served is counted each month, including the founding. |
| 3002 | `LongPlaytest.worksLow` | `new LinkedHashMap<>()` |  |
| 3003 | `LongPlaytest.worksMin` | `new LinkedHashMap<>()` |  |
| 3004 | `LongPlaytest.worksReasons` | `new LinkedHashMap<>()` |  |
| 3005 | `LongPlaytest.worksPowerOrders` | `new LinkedHashMap<>()` |  |
| 3007 | `LongPlaytest.worksPowerByDecade` | `new java.util.TreeMap<>()` | ...and by the decade of the calendar they were ordered in (PW3: spec-electricity 6's third measure, against 2.9's table). |
| 3008 | `LongPlaytest.worksLowLater` | `new LinkedHashMap<>()` |  |
| 3010 | `LongPlaytest.WORKS_NEAR` | `.90` | Jerus's HW1 bar: near full service, with the length and cause of every dip visible. |
| 3011 | `LongPlaytest.worksUnder90` | `new LinkedHashMap<>(), worksSpell = new LinkedHashMap<>(), worksLongest = new...` |  |
| 3013 | `LongPlaytest.worksSpellLead` | `new LinkedHashMap<>(), worksLongestLead = new LinkedHashMap<>()` |  |
| 3014 | `LongPlaytest.worksSpellReasons` | `new LinkedHashMap<>(), worksLongestReasons = new LinkedHashMap<>()` |  |
| 3123 | `LongPlaytest.OWNERS` | `System.getProperty("playtest.owners") = = null ? null : "on".equals(System.ge...` | The owner line under -Dplaytest.owners=on\|off (BO1-S), or null for the city's own dial (OwnerHousehold.IN_CITIES); set, the report prints OwnerCheck's probe row at its months (OWNERS m...), so the line is measured on ... |
| 3127 | `LongPlaytest.POLICY_RATE` | `System.getProperty("playtest.policyRate") = = null ? null : Double.valueOf(Sy...` | The rate the dial is held at under -Dplaytest.policyRate, or null when the advisor sets it. |
| 3131 | `LongPlaytest.HELD_AFTER` | `24` | The month the held runs start after: the currency's settling months until XR1, kept at 24 so the held runs and the ensemble start where they always did. |
| 3158 | `LongPlaytest.FOUNDING` | `Founding.Preset.valueOf(System.getProperty("playtest.founding", "standard").t...` | The founding preset under -Dplaytest.founding, standard when unset. |
| 3168 | `LongPlaytest.FOUNDED_1900` | `"1900".equals(System.getProperty("playtest.founded", "1900").trim())` | Whether the run founds its city the 1900 way (R1d): the default since R1g, today's city under -Dplaytest.founded=today. |
| 3196 | `LongPlaytest.PATH` | `System.getProperty("playtest.world") = = null ? Nations.DEFAULT_PATH : Nation...` | The path under -Dplaytest.world, Nations.DEFAULT_PATH when unset. |
| 3200 | `LongPlaytest.PATH_SEED` | `Long.parseLong(System.getProperty("playtest.pathSeed", String.valueOf(Nations...` | The path's seed under -Dplaytest.pathSeed, Nations.DEFAULT_SEED when unset. |
| 3351 | `LongPlaytest.TRACE` | `System.getProperty("playtest.trace")` | The trace's prefix under -Dplaytest.trace, or null. |
| 3354 | `LongPlaytest.paperSeen` | `java.util.Collections.newSetFromMap(new java.util.IdentityHashMap<>())` | The paper already written to the borrow file, by identity. |
| 3700 | `LongPlaytest.AUTOPILOT` | `Boolean.getBoolean("playtest.autopilot")` | -Dplaytest.autopilot=true (0.7.0): the rule holds the dial from founding, through the game's own autopilot (DebtManager), and the advisor keeps its hands off it. |
| 3708 | `LongPlaytest.ROLLOVER` | `Rollover.Mode.valueOf(System.getProperty("playtest.rollover", "SAME_STRUCTURE...` | -Dplaytest.rollover=MANUAL\|SAME_STRUCTURE\|TWELVE_MONTH_BILL (0.7.13): the treasury's rollover for the run (Rollover). |
| 3735 | `LongPlaytest.RESCUE_AUTO` | `! "BUTTON".equalsIgnoreCase(System.getProperty("playtest.rescue", "AUTO").tri...` | The rescue setting under -Dplaytest.rescue, AUTO when unset. |
| 3738 | `LongPlaytest.PREFERRED_ACCEPT` | `! "DECLINE".equalsIgnoreCase(System.getProperty("playtest.preferred", "ACCEPT...` | The answer to the bank's offer under -Dplaytest.preferred, ACCEPT when unset. |
| 3741 | `LongPlaytest.SHORTS` | `! "off".equalsIgnoreCase(System.getProperty("playtest.shorts", "on").trim())` | Whether the world sells short under -Dplaytest.shorts, on when unset; "off" is the counterfactual (EM2): the market without them, to see what they change. |
| 3744 | `LongPlaytest.FUND_DIAL` | `fundDial(System.getProperty("playtest.fund", "0"))` | The fund's dial under -Dplaytest.fund, 0 when unset. |
| 3774 | `LongPlaytest.WAGES` | `Boolean.getBoolean("playtest.wages")` | -Dplaytest.wages=true: the wage index, the price index and the lag-implied level at each checkpoint. |
| 3793 | `LongPlaytest.BORROW_AT_HOME` | `Boolean.getBoolean("playtest.borrowAtHome")` | -Dplaytest.borrowAtHome=true: the advisor's borrowing goes to the city's own term bonds, never abroad. |
| 3809 | `LongPlaytest.QE_SHARE` | `System.getProperty("playtest.qeShare") = = null ? null : Double.valueOf(Syste...` | The holdings dial under -Dplaytest.qeShare, or null when nobody sets it. |
| 3824 | `LongPlaytest.ADVANCES_MONTHS` | `System.getProperty("playtest.advancesMonths") = = null ? null : Double.valueO...` | The advances ceiling under -Dplaytest.advancesMonths, in months of revenue, or null for the default. |
| 3849 | `LongPlaytest.MONEY_GATE` | `System.getProperty("playtest.moneyGate", "").trim()` | THE MONEY GATE, FOR THE COUNTERFACTUAL (0.7.82, batch O5; turned round at 0.7.112): since 0.7.112 the refiners' spread planner tests every order on its whole cost, whoever pays (SpreadPlanner.ON_ITS_WHOLE_COST, Jerus'... |
| 3852 | `LongPlaytest.REFINERY_TRACE` | `Boolean.getBoolean("playtest.refinery")` | -Dplaytest.refinery=true (0.7.82): the refiners' planner yearly - its outlook and its best candidates under both money gates (refineryLine()). |
| 3855 | `LongPlaytest.INFLATION_TARGET` | `System.getProperty("playtest.inflationTarget") = = null ? null : Double.value...` | The inflation target under -Dplaytest.inflationTarget, a fraction a year, or null for the default. |
| 3883 | `LongPlaytest.FLOAT_FROM_MONTH` | `60` | THE D$ OVER THE RUN (XR1, 2026-10-21): how the float behaved in this city, counted a month at a time (countTheFloat()) and printed as one line beside the currency's (docs/studies/spec-exchange-rates.md, 1.1: "volatili... |
| 4078 | `LongPlaytest.CHILDCARE_SEEN` | `{ 1_000, 2_000, 3_000, 4_000 }` | CHILDCARE ON THE MAP (0.7.139, batch CC1). |
| 4081 | `LongPlaytest.childcareSeen` | `new java.util.ArrayList<>()` | ...what it said at each, in order. |
| 4103 | `LongPlaytest.BUDGET_EVERY` | `Integer.getInteger("playtest.budget", 0)` | -Dplaytest.budget=N (0.7.139, batch CC1): every N months the treasury's month, line by line - what came in and what went out, care by kind and childcare's own running (its centres' posts and upkeep) beside it. |
| 4128 | `LongPlaytest.childcareBuilt` | `new java.util.TreeMap<>()` | ...the buildings, by name. |
| 4131 | `LongPlaytest.schoolsOrdered` | `new java.util.HashMap<>()` | What the flag has ordered of each school, so one under construction is not ordered twice. |
| 4788 | `LongPlaytest.OIL_FUEL_IMPORTS_SHARE` | `.01` | The share of a month's GDP the fuel bought abroad has to pass before the test player buys oil (0.7.62): spec-land 3's K entry, 1%. |
| 4818 | `LongPlaytest.refinedRun` | `new java.util.EnumMap<>(Good.class)` | ...and the refinery's products over the run (0.7.76, batch O1): made, by product, and what of them its tanks could not hold (spec-oil 6's joint-products risk). |
| 4922 | `LongPlaytest.terminalsOrdered` | `new java.util.TreeMap<>()` | Terminals the test player ordered, by name; the looks that found a berth's worth with no coast; the first terminal's month. |
| 4931 | `LongPlaytest.PORTS_TRACE` | `Boolean.getBoolean("playtest.ports")` | -Dplaytest.ports=true (0.7.86): the ports yearly - each kind's tonnes across the boundary, its berths, its share at sea and the month's calls (portsLine()). |
| 5014 | `LongPlaytest.refinersOpened` | `new java.util.TreeMap<>(), refinersSold = new java.util.TreeMap<>()` | THE SPREAD PLANNER'S BUILDINGS OVER THE RUN (0.7.82, batch O5): each of the refiners' buildings opened and sold back, and the crude units and the conversion units standing at most. |
| 5020 | `LongPlaytest.refinersLast` | `new java.util.HashMap<>()` | Each refiner's count last month, by template id (R1d): the refiners' known templates grow as a 1900 city researches them, so a count kept by the list's index ran past the first month's list (month 157 of the default p... |
| 5080 | `LongPlaytest.GROWTH_DISCOUNT` | `.15` | How much of a gain arrives later rather than now. |
| 5087 | `LongPlaytest.GROUND_AHEAD_CASH_SHARE` | `.10` | The share of the treasury's cash one look spends keeping ground ahead (0.7.58, J1d): a tenth, the share the war chest tops the reserves up from and the every-13th-stop purchase is held under. |
| 5129 | `LongPlaytest.GROUND_FUNDING` | `! "off".equalsIgnoreCase(System.getProperty("playtest.groundFunding", "on").t...` | -Dplaytest.groundFunding=off plays the player as it was until FB11, no ground funded (the run is then the old one to the byte), for a trace to set beside; on when unset. |
| 5163 | `LongPlaytest.FUNDED_SLACK` | `1e-6` | What a bond may fall short of the gap it was asked for and still fund the offer (FB11): a millionth of the price, the bond auction's rounding, not a part of the cash share. |
| 5319 | `LongPlaytest.GROUND_WATCH` | `! "off".equalsIgnoreCase(System.getProperty("playtest.groundWatch", "on").tri...` | -Dplaytest.groundWatch=off plays the skip as it was until LP-G1, no look inside it, for a trace to set beside (the run is then the old one to the byte); on when unset. |
| 5322 | `LongPlaytest.groundLooked` | `java.util.Collections.synchronizedMap(new java.util.WeakHashMap<>())` | The month each city's ground was last looked at (keepGroundAhead()), by the city: weakly held, so a harness's cities are let go. |
| 5357 | `LongPlaytest.GROUND_TRACE` | `groundTraceWindow(System.getProperty("playtest.groundTrace"))` | -Dplaytest.groundTrace=FROM-TO (LP-G1): the months whose ground looks and landlords are traced, to the error stream; unset, none and the run as it was. |
| 5496 | `LongPlaytest.mapSidecarMonths` | `new ArrayList<>()` | Actual played-city months whose saved sidecars were accepted directly, including every source journal (DM2). |
| 5563 | `LongPlaytest.LAYOUT_WINDOW` | `13` | How many months a window of the layout's watch is. |
| 5565 | `LongPlaytest.LAYOUT_STARTS` | `layoutStarts(TARGET_MONTHS)` | The months each window follows: TARGET_MONTHS / 4, / 2, 3 / 4 and TARGET_MONTHS - LAYOUT_WINDOW, those that fit in the run and clear the window before. |
| 5600 | `LongPlaytest.layoutSpillByMonth` | `new java.util.TreeMap<>()` | The spill's moves by the month they were found in (the month pair ending there): how many pairs had any, and when. |
| 5604 | `LongPlaytest.layoutOldBoxes` | `new java.util.HashMap<>()` | ...each district's industry boxes, by its key... |
| 5606 | `LongPlaytest.layoutOldDims` | `new java.util.HashMap<>()` | ...and each of those boxes' size (LayoutSnap.dims), in the same order. |
| 5608 | `LongPlaytest.layoutOldCounts` | `new java.util.HashMap<>()` | ...and each district's count of boxes by type. |
| 5610 | `LongPlaytest.layoutOldModel` | `new java.util.HashMap<>()` | ...and each district's model count of every type (District.count()) then and the lowest it has been in any month since: a finding's detail (an old works that left in a dip of its type's count did not move), not the test. |
| 5625 | `LongPlaytest.layoutOldSpill` | `new java.util.HashSet<>()` | The districts a spill reached when the oldest works were kept (a carry in), and the old works in a district a spill reached then or at the end, counted apart: a district joining the map's order ahead of them hands the... |
| 5638 | `LongPlaytest.layoutOldLive` | `new java.util.HashMap<>(), layoutOldSent = new java.util.HashMap<>()` | THE WORKS SENT ON (RN1-H-M, 2026-11-20). |
| 6112 | `LongPlaytest.layoutBandsAt` | `new ArrayList<>()` | How many boxes each window's first month holds in the homes' band, in industry and in the outer kinds, one phrase a window: what the oldest works are read against. |
| 6114 | `LongPlaytest.LAYOUT_RING_EVERY` | `500` | How many months apart the report reads the ring through the run, not only at its end (NRG1). |
| 6116 | `LongPlaytest.LAYOUT_PACKED_WATCH_MONTH` | `4000` | RIM1 measures housing capacity at the last month of the seed-zero nightly city. |
| 6118 | `LongPlaytest.LAYOUT_RING_HOMES_EDGE` | `0.9` | The homes' band's outer edge for the ring: the distance from the founding site that nine boxes of the band in ten stand within (NRG1). |
| 6120 | `LongPlaytest.LAYOUT_RING_INDUSTRY_SHARE` | `1.0 / 3` | Industry is a ring outside the city when more than this share of its boxes stands beyond the homes' edge: a third, above every real metro's share found, Osaka's at most 23.6% (NRG1). |
| 6122 | `LongPlaytest.LAYOUT_RING_HOMES_MIDDLE` | `0.5` | The homes' band's middle for the rim: the distance from the founding site that half the band's boxes stand within (NRG1). |
| 6124 | `LongPlaytest.LAYOUT_RING_INDUSTRY_FLOOR` | `0.25` | Industry is a rim around the homes when less than this share of its boxes stands nearer the founding site than the homes' middle: a quarter, under Osaka's least, 33.4% at its bands' edges (NRG1). |
| 6156 | `LongPlaytest.layoutRingsAt` | `new ArrayList<>()` | The ring every LAYOUT_RING_EVERY months, one phrase each (every box drawn, then the plans' alone): the margin by month (NRG1). |
| 6936 | `LongPlaytest.DEBT_SERVICE_LIMIT` | `.25` | Whether the advisor can afford the PAYMENTS, not whether it likes the size. |
| 6962 | `LongPlaytest.ABROAD_SHARE` | `.8` | CC1-S: the share of the city's own quote for a sale that the dollar quote for it must come under for the build to borrow abroad. |
| 6965 | `LongPlaytest.QUOTED_BORROWING` | `Boolean.parseBoolean(System.getProperty("playtest.quotedBorrowing", "true"))` | The build compares quotes for the sale by default (QB1); -Dplaytest.quotedBorrowing=false keeps the old rates-before-sale counterfactual. |
| 6995 | `LongPlaytest.SERVICE_YEAR` | `12` | The test's year, in months (ARL1). |
| 6998 | `LongPlaytest.SERVICE_PRINCIPAL` | `! "interest".equalsIgnoreCase(System.getProperty("playtest.servicing", "princ...` | The player's test counts principal and the book's own coupons by default (ARL1); -Dplaytest.servicing=interest keeps the rule before it (interestRuleLends()), for the paired traces. |
| 7065 | `LongPlaytest.refusals` | `new LinkedHashMap<>()` | Why the advisor could not do the thing it wanted to. |
| 7163 | `LongPlaytest.THREADS` | `java.lang.management.ManagementFactory.getThreadMXBean()` | The model's thread, whose CPU the benchmark reads (the model runs on the thread that calls simulateMonths). |
| 7184 | `LongPlaytest.YARDSTICK_LINE` | `"MONTH IN YARDSTICKS "` | The line's opening words for the month in yardsticks, the figure a gate judges (the ms move with the box's load, this does not). |
| 7187 | `LongPlaytest.YARDSTICK` | `2` | The yardstick's edition: raise it when the yardstick's work changes, for tools/cost.sh judges a gate only against rows of the same edition. |
| 7190 | `LongPlaytest.YARDSTICK_WARMUP` | `100` | How many months before the window the yardstick is already taken, untimed, for its compiling. |
| 7223 | `LongPlaytest.Yard.INTS` | `new int [ 1<<22 ]` |  |
| 7224 | `LongPlaytest.Yard.A` | `new double [ 4096 ], B = new double [ 4096 ]` |  |
| 7225 | `LongPlaytest.Yard.SHAPES` | `new Shape [ 4096 ]` |  |
| 7541 | `LongPlaytest.TWIN_MONTHS` | `14` | The months the twins play from the save: the month before the date, the date's, and a year after it. |
| 7551 | `LongPlaytest.TWIN_RESIDUE_AT` | `TWIN_MONTHS - 1` | The month after the date in which the played city's twins first part, counted from the date, as LongPlaytest measured it on its own city (REV-CUR1 delta 2, 11): every month before it, from the month before the date, i... |
| 7554 | `LongPlaytest.TWIN_HELD_TO` | `1e-9` | The most the twins may part by while they are held: a billionth of a figure, or no person. |
| 7579 | `LongPlaytest.TWIN_MONEY_FROM` | `4` | Each twin month's figures: the unit, the people, the price index, the inbox's reform notices that month, then the money (GDP, its year, rent, the rate, cash, debt, deposits). |
| 7582 | `LongPlaytest.TWIN_NOTICES` | `3` | The twin row's column of the reform notices the inbox raised that month. |
| 7663 | `LongPlaytest.TWIN_SLOT` | `10` | A save's slot for the twins, in their own scratch folder: never a player's. |
| 8004 | `LongPlaytest.ADDED_BACK_TERMS` | `{ "food", "materials", "luxuries", "held goods" }` | The inventory terms in NationalAccounts.getWrittenOffAddedBack()'s order. |
| 8006 | `LongPlaytest.addedBackMonths` | `new int [ ADDED_BACK_TERMS.length ], addedBackFirst = { - 1, - 1, - 1, - 1 },...` | Months each term added a write-off back, the first, and the largest with its month. |
| 8008 | `LongPlaytest.addedBackWorst` | `new double [ ADDED_BACK_TERMS.length ]` |  |
| 8010 | `LongPlaytest.EVENTS_PRINTED` | `12` | The events printed as they happen, each term's first few: enough to say where a trace moved. |
| 8063 | `LongPlaytest.stakes` | `new ArrayList<>()` |  |
| 8071 | `LongPlaytest.mostHeld` | `new double [ Equity.COMPANIES.length ]` |  |
| 8222 | `LongPlaytest.COPPER_WORKS` | `{ "Copper Smelter", "Electrolytic Refinery", "Scrap Copper Refinery", "Rod Mi...` | The copper works the summary counts at the end (CU2), by their names in buildings.json; CopperRefiningCheck's played count reads the line. |
| 10109 | `LongPlaytest.DISTINCT_ROUNDS` | `64` | The most letters distinctCuts() adds to a name: past the longest key there is nothing left to add. |
| 10258 | `LongPlaytest.PROBE_QUIET` | `new PrintStream(new OutputStream() { @ Override public void write(int b) { } ...` |  |
| 10264 | `LongPlaytest.PROBE_MONTH_NANOS` | `new long [ 20_000 ]` | Per-month wall time of the probe's run(g, 1), nanoseconds, by month index. |
| 10383 | `LongPlaytest.CLEAN_UP_WALKS` | `3` | The most times cleanUp() walks a scratch tree to have it gone: a file renamed or deleted under one walk is found, or not, by the next (RN1-H-M). |
| 10443 | `LongPlaytest.MoneyFixtures.OWN_LINES` | `MoneyAudit.OWN_LINES` | The households' own lines (HL1), by the label MoneyAudit.households() notes them under. |
| 10445 | `LongPlaytest.MoneyFixtures.UNPAID_LINE` | `"- sectors SalesUnpaid"` | The pools' line for the credit notes on the sales nobody paid (HL2, call 1): what the households' Unfunded line was. |
| 10468 | `LongPlaytest.MoneyFixtures.ROUTES_IN_THE_CITY` | `java.util.List.of("Real Estate(rent, bays)", "Retail(shopping, fuel)", "the c...` | The routes a bill nobody paid takes in the industrial city (routedMonth()): Real Estate, Retail, the city, the bank and the utility. |
| 11625 | `LongPlaytest.MoneyFixtures.CausedMonth.BOUND` | `36` | The presses a caused month is waited for: three years, past any intake, post or loan the levers below set going. |

## Fields (state)

| line | field | says |
|---:|---|---|
| 48 | `static PrintStream out` | Where the report goes. |
| 63 | `static long benchCpu, benchWall` | The benchmark's model CPU and wall, in nanoseconds, and the months they cover (run()). |
| 64 | `static int benchMonths` |  |
| 80 | `int count` |  |
| 81 | `int firstMonth` |  |
| 82 | `int lastMonth` |  |
| 83 | `String worst` |  |
| 84 | `double worstSize` |  |
| 85 | `int worstMonth` |  |
| 138 | `static double worstCrowding` | How far past the buildings' comfortable capacity the city was pulled. |
| 139 | `static int worstCrowdingMonth` |  |
| 158 | `static double worstUnemployment` | Unemployment, watched rather than asserted. |
| 159 | `static double lastUnemployment` |  |
| 161 | `static double totalEvicted` | The people outside the families, over the run (2026-09-11). |
| 169 | `static double usedOffered` | The second-hand car market over the run (2026-09-17). |
| 170 | `static int worstUnhousedMonth` |  |
| 172 | `static int monthsAnyTierDeclining` |  |
| 173 | `static int monthsPeopleLeft` |  |
| 178 | `static int outbreaks` | Sickness. |
| 179 | `static int monthsInOutbreak` |  |
| 180 | `static boolean wasInOutbreak` |  |
| 181 | `static double worstSickRate` |  |
| 186 | `static double orphanDeathsRun` |  |
| 187 | `static double allDeaths` |  |
| 188 | `static int worstLongSickMonth` |  |
| 195 | `static double personMonths` | The price at the clinic door (2026-09-19): person-months lived, so the deaths can be read per thousand a year; the people the fee turned away, summed for the mean; and the fees the households skipped, summed over the ... |
| 197 | `static double studentInterestSum` | The price of a place (2026-09-21): the interest the graduates paid and the grants paid, summed over the run. |
| 199 | `static double crimeVsSum` | Crime (2026-09-11): the rate against Canada's summed for the mean, the worst, and what it did over the run. |
| 208 | `static double peakSeats` |  |
| 209 | `static int peakSeatsMonth` |  |
| 210 | `static int monthsWithSeats` |  |
| 211 | `static int lastSeatMonth` |  |
| 212 | `static double serviceExportsRun` |  |
| 213 | `static double caughtRun` |  |
| 220 | `static double peakRate` | The currency over the run (2026-09-21): its dearest dollar and when, and how many months it spent far from parity. |
| 221 | `static int peakRateMonth` |  |
| 237 | `static int haulShortMonths` | FREIGHT'S TRUCKS OVER THE RUN (FR2): the months Haulage's trucks carried less than the city's legs and how short at worst, the fleet and the depots' room at their most, and what the run billed for how many tonnes. |
| 238 | `static double haulWorstShare` |  |
| 239 | `static String haulWorstSector` |  |
| 253 | `static double portHandlingRun` |  |
| 254 | `static int portBestUncoveredMonth` |  |
| 266 | `static int homeRailMonths` | THE CITY'S OWN BULK ON THE RAILWAY OVER THE RUN (FR6, docs/queue/FR6.md 5 item 3): the months the railway carried a share of what the city's works bought at home (the home share above zero) and the first of them, the ... |
| 267 | `static double homeRailedRun` |  |
| 283 | `static int needsLooks` | ...and NEEDS YOU read once a year: the looks, those listing the streets, the highways, and both (FR7 2.1). |
| 300 | `static int monthsAtGuard` | THE CURRENCY'S GUARD AND THE DIAL'S PATH, over the run (0.7.2). |
| 315 | `static double spendLow` | ...its lowest and highest, and the first month each was struck in. |
| 316 | `static int spendLowMonth` |  |
| 318 | `static int depositCappedMonths` | Months the bank's interest margin could not pay the deposit rate it chose, and paid what the margin had (Bank.isDepositPayoutHeld(), 0.7.7), and the first and last of them. |
| 334 | `static int bankMonths` |  |
| 335 | `static double shareSum` |  |
| 336 | `static int shareMonths` |  |
| 349 | `static double yrRatio, yrTarget, yrNet, yrProv, yrBook, yrDiv, yrBuyback, yrIssued, yrOpenEquity, yrOpenPop` |  |
| 350 | `static int yrMonths, yrFailuresOpen, yrFrozen, yrBranchMonths` |  |
| 351 | `static int rationedMonths, keepGoingMonths, payingMonths, returningMonths, rebuildingMonths` |  |
| 352 | `static double runDividends, runBuybacks, runIssued, runProvisions` |  |
| 354 | `static double runLoanMonths, runWrittenOff` | Every month's loans (the businesses' and the families') summed, and every write-off: the run's provisions over its average book, through the cycle rather than over the growth years alone. |
| 367 | `static int backstops, sliceMonths, newsMonths, pastWatchMonths, pastTriggerMonths, longestWatchSpell, longe...` | HOW THE DEFAULTS ARRIVE (0.7.8, a sector defaults a slice at a time): the backstop's whole-sector write-downs; the months any slice was written off, and the months one was news (BusinessDebtManager .defaultsAreNews())... |
| 369 | `static String longestWatchSector` |  |
| 370 | `static double sliceWrittenOff, worstWriteOffShare, worstWriteOff, lentPastWatch, runAllowanceUsed` |  |
| 372 | `static Notice lastDefaultNotice` |  |
| 382 | `static int loansPastWatch, loansPastOne, loansPastT, projectsPastOne` | ROUND 2 (0.7.8): the price off the curve and the plant sold as materials. |
| 383 | `static double lentPastOne, lentPastT, rateSumPastOne, rateMaxPastOne, rateSumPastT, rateMaxPastT` |  |
| 392 | `static int mortgagesWritten` | THE LANDLORDS' MORTGAGES (0.7.11): what they wrote, what the insurance took and paid, and every month's reason the landlords built or did not, counted by its words (houseReason()) - the batch's ensembles were read off... |
| 393 | `static double mortgagesLent, premiumsRun, claimsRun` |  |
| 427 | `static long salvageBuildingsDistress, salvageBuildingsSpare` |  |
| 430 | `static double salvageUnits, salvageUnitsBought, salvagePaid, salvagePaidDistress, salvageUsed` |  |
| 435 | `static RetirementWatch retirementWatch` |  |
| 438 | `final long[] opening` |  |
| 439 | `int months` |  |
| 440 | `long total` |  |
| 441 | `boolean overFifth` |  |
| 455 | `final Map<String, RetirementYear> years` |  |
| 456 | `final Map<String, Long> opening` |  |
| 457 | `final Map<String, Integer> episodes` |  |
| 458 | `int windows, overFifth` |  |
| 459 | `double worst` |  |
| 460 | `String worstSector` |  |
| 461 | `int worstMonth` |  |
| 511 | `static int leverageMonths, levBankMonths, branchesOpened, lastBranches` | THE LEVERAGE RATIO AND THE BRANCHES (0.7.11, round 2): how often the leverage requirement was the one that bound, the ratio at its lowest, and the branches opened - by where the bank's capital stood the month each one... |
| 511 | `static long branchesClosedSeen` |  |
| 513 | `static double lowestLeverage` |  |
| 514 | `static int lowestLeverageMonth` |  |
| 515 | `static int mortgagesRefusedForCapital` |  |
| 571 | `static double bondRunLoansDefaulted, bondRunLoansLost, bondRunBondsDefaulted, bondRunBondsLost` | THE BONDS (0.7.12): what defaulted in each class and what it lost - the recoveries the sources are read against - the months a sector owed bonds, and the peak share of the businesses' debt in bonds. |
| 572 | `static double bondPeakShare` |  |
| 573 | `static int bondPeakShareMonth, bondMonthsWithBonds` |  |
| 666 | `static int deskOverEquityMaxMonth` | ROUND 4 (0.7.8): the desk's inventory at the close against the bank's equity, month by month while a bank stands out of resolution - one in it holds its old inventory against the few dollars it has earned back, which ... |
| 668 | `static double deskOverEquityMax` |  |
| 680 | `static int shareListedMonths, shareTradedMonths, deskInventoryMonths, refusedAtLineMonths, projectsRefusedA...` |  |
| 681 | `static double deskPnlRun, deskInventorySum, ordinaryDividendsRun` |  |
| 682 | `static double refusedAtLineRun, notRenewedAtLineRun` |  |
| 794 | `static int landWaitMonths, landWaitNotices` | The months a sector waited on ground, and the "nowhere to build" notices raised (PT1-M2). |
| 795 | `static Notice lastLandWaitNotice` |  |
| 799 | `static double companyDepositInterestRun, companiesSoldShortRun, buybackRestingRun` |  |
| 800 | `static int overdraftMonths, overdraftNoLenderMonths, overdraftProjectMonths` |  |
| 801 | `static double overdraftSum, overdraftNoLenderSum, overdraftMax, overdraftProjectSum` |  |
| 802 | `static int cannotPayMonths, cannotPayBankUnderLine` |  |
| 803 | `static double cannotPayForgivenRun, cannotPayDebtDefaultedRun, cannotPayForgivenBanned` |  |
| 805 | `static int ruleOnMonths, projectRefusedForCapital, mortgageRefusedForCapital, lineRationedMonths` | ---- round 5: the lines that stay open, the growth doors the capital rule still shuts, and interim financing ---- |
| 806 | `static double lineLentRationedRun, lineLentPastOldRuleRun` |  |
| 807 | `static int interimWritten, interimRepaid, interimDefaultedAgain, interimRefusedPast, interimRefusedShut, ba...` |  |
| 808 | `static double interimWrittenSum, interimRepaidSum, interimWrittenOffSum, backstopInBanSum` |  |
| 816 | `static int longestCannotPaySpell, longestCannotPayStart, longestCannotPayBanned` |  |
| 817 | `static String longestCannotPaySector` |  |
| 825 | `static int defaultsAfterCut, defaultsOnStock, defaultsOnBondCost` |  |
| 826 | `static double defaultsAfterCutSum, defaultsOnStockSum, defaultsOnBondCostSum` |  |
| 903 | `static int afterProjectCeiling` |  |
| 906 | `static double shellUnpaid, shellInterim` |  |
| 907 | `static int shellMonths, shellLongest, shellLongestFrom` |  |
| 908 | `static String shellLongestWho` |  |
| 1059 | `static double buybackFilledRun, buybackLeftRun` | Over the run, month by month: the companies' buybacks filled (their statements), the bids left resting at the month's end, the book's turnover. |
| 1108 | `static int[] lastMonths, lastSpell, lastLongest, quoteMonths, quoteSpell, quoteLongest` | Per company, the company-months a last trade stood over BUBBLE_RATIO times the best bid, and the quote over BUBBLE_RATIO times fair value: the months, the spell running now and the longest. |
| 1305 | `static int worstCrimeMonth` |  |
| 1306 | `static double lastSickRate` |  |
| 1312 | `static int monthsUnburied` | DEATH CARE FIRST WHILE THE DEAD WAIT (0.7.129; BuildingManager): the months a month ended with anybody unburied, and the months the advance served the city's death care first - the first and the last of them. |
| 1319 | `static int monthsBuildersFirst` | THE BUILDERS' OWN DEPOTS FIRST (0.7.130; BuildingManager): the months the advance served a depot on site off the top of the month - the first and the last of them, those with the death care beside it, and the points t... |
| 1326 | `static int monthsWaterShort` | THE WATER WORKS FIRST WHILE WATER IS SHORT (SW2; BuildingManager): the months water was short, those with a works of the city's on site, the months the advance served works first - the first and the last of them - and... |
| 1327 | `static double waterFirstPoints` |  |
| 1328 | `static double buildersFirstPoints` |  |
| 1329 | `static double workLostToIllness` |  |
| 1330 | `static int monthsObserved` |  |
| 1331 | `static double totalDepartures` |  |
| 1332 | `static double totalArrivals` |  |
| 1345 | `static double lastM0` | M0 at the last audit, so the next can say what it moved by. |
| 1366 | `static double breadOpening` | The bread in the industry's shed before the month about to be audited ran; NaN when none is waiting. |
| 1368 | `static int foodMonths` | Months the food law was checked, the bread made and sold over them, and the range the closing stock covered. |
| 1369 | `static double breadMadeRun` |  |
| 1370 | `static double breadLow` |  |
| 1372 | `static int unbilledMonths` | Months the utility had draw nobody is invoiced for - the premise of the electricity law. |
| 1411 | `static int seaMonths` | PW1-W (REV-PW1-W 1): months the sea delivered water, the months it delivered under SEA_MARGIN_SHARE of its output (its power spread over the water served), the months it was under a tenth of the water served, and its ... |
| 1412 | `static double seaShareLow` |  |
| 1443 | `static MoneyAudit.Households chainLast` | The households' close the last audit() read, for the next month's open to be chained to it (HL2, item 5). |
| 1446 | `static double chainActs` | What the playtest's own acts handed the households since the last close: a demolition's land payment to the owners (HL2, chainOpen()). |
| 1676 | `final PartnersCheck.Bridge bridge` |  |
| 1678 | `final SectorStatementCheck.SalesBridge sales` | ...and SalesFoot's (CCB1): each sector's goods in the trade record against its books on show, the law across months asked of every sector and side. |
| 1680 | `int materialMonths, bookMonths` | Months the materials were read in, and of them those the builders' book held the forecast down in. |
| 1682 | `double take, bought, lastBought` | Over the months read: the market's newest take, the units bought abroad (PartnerTrade's imports), and the last month's. |
| 1683 | `private int lastMonth` |  |
| 1697 | `static TradeWindow youngTown` |  |
| 1771 | `static int landLedgerMonths, landLedgerDiffMonths, landLedgerWorstMonth` | AW2: actual played months whose land ledger differs from the catalogue footprint, counted without changing play. |
| 1772 | `static double landLedgerWorstSqFt` |  |
| 1775 | `static int bankFundingMonths, bankFundingCompletedMonths, deskStableBoundMonths` | CBK3: count actual posted bids limited by stable cash, once per audited month. |
| 1778 | `static int windowRepricedMonths, windowCalls, windowCallsOwed` | WM1: completed months that closed with the window over its collateral as repriced since the settle, and what the settles called, took and left owed. |
| 1779 | `static double windowCalled, windowCallsPaid, windowCallsLeft` |  |
| 1832 | `final Game city` |  |
| 1834 | `final List<Settle> settles` | The settles since the last audit, in order. |
| 1836 | `final List<Advance> advances` | ...and the advances outside one: the model's own lender makes none. |
| 1838 | `private double struck, struckCap` | The tranche the last settle or advance left, and the cap it was struck under. |
| 1839 | `private boolean settling` |  |
| 1840 | `private double opened, cap, openedFlow, since, lastHeld, lastFlow` |  |
| 1841 | `private int lastMonth` |  |
| 1843 | `private double unit` | The city's money unit the watch's figures are in (Denomination.getUnit()). |
| 2984 | `static boolean AUTOBUILD` | -Dplaytest.autobuild=true (0.7.73, batch N4): the player turns automatic building on at the founding (AutoBuilder, at its defaults) and leaves it the city's works - the advisor's power, water, road and transit, health... |
| 3001 | `static int worksMonths, worksOffMonths, worksDebtIdleMonths, worksLowMonths` |  |
| 3097 | `static boolean educationSet` | Whether any education dial or the schools flag was set, so the summary says what they did. |
| 3217 | `static String EARTH` | The spot under --earth or -Dplaytest.earth: a place's name or "lat,lon"; null for the default world. |
| 3240 | `static String earthPlace` | The place --earth named, for the report; null for a spot given as figures. |
| 3352 | `static java.io.PrintWriter traceMonths, traceBorrow, traceHouse, tracePop, traceBank, traceBonds, traceBuil...` |  |
| 3865 | `static int monthsDefended, peakDefenceMonth` | THE DEFENCE OVER THE RUN (0.7.2): the dollars the central bank sold defending the currency, in total and in its biggest month, and how many months it sold anything. |
| 3866 | `static double defendedUsdRun, peakDefenceUsd` |  |
| 3884 | `static int floatMonths, floatRun, floatRunLongest, floatSign, floatFarFromParity, floatDealt, floatMarketOver2` |  |
| 3885 | `static double floatSum, floatSum2, floatBiggest` |  |
| 3887 | `static double floatDealtBefore` | What the treasury had dealt since the last reprice when the month began: run() reads it before the month runs. |
| 3943 | `static int monthsLandBought` | THE LAND OFFICE OVER THE RUN (0.7.6): months the city bought land abroad and what it cost in local money at the day's rates - against the dollars ForeignAccounts counts, which is what the same land would have cost at ... |
| 3944 | `static double landLocalRun` |  |
| 3946 | `static int vaultLowMonth, halfGoneMonth, emptyMonth` | The vault's life: its lowest reading and when, and the first month the founders' dollars were half gone and all but gone - the question the defence's dials are asked. |
| 3947 | `static double vaultLow` |  |
| 3950 | `static double lagImplied` | The lag-implied wage index, walked month by month beside the game's own; NaN until the first month. |
| 4066 | `static int autoBuildGroundBought` | Offers bought for automatic building's ground (the autobuild flag). |
| 4126 | `static int childcareOrders` | What the childcare flag has ordered: orders, and buildings by name. |
| 4771 | `static int ironFieldsBought, ironFieldsOnBond, firstIronNeedMonth, firstIronMonth, ironCouldNotPay, ironNon...` | Over the run (0.7.64): iron offers bought, how many on the funding page's bond, the first look that needed iron, the first purchase's month and words, and the looks that needed iron and could not pay for the cheapest ... |
| 4772 | `static String firstIron` |  |
| 4775 | `static int ironDoesNotPay` | Over the run (0.7.67, M3b): the looks that needed iron whose cheapest field would not pay itself back (fieldEarnings() under fieldPayment()). |
| 4791 | `static int oilBought` | Offers with oil the test player bought over the run (0.7.62). |
| 4810 | `static double fuelBillRun, fuelAbroadRun` | Over the run (0.7.62): the drivers' and the railway's fuel, what of it was bought abroad, the first well and refinery, and the most refineries standing. |
| 4811 | `static int firstWellMonth, firstRefineryMonth` |  |
| 4811 | `static long mostRefineries` |  |
| 4814 | `static double crudeLiftedRun` | ...and the wells' decline over the run (0.7.84, batch O7; spec-oil 2.6): the crude they lifted and the most standing. |
| 4815 | `static long mostWells` |  |
| 4819 | `static double refinedWrittenOff` |  |
| 4830 | `static double vanDieselRun, vanDieselLitresRun, payrollRun, pumpBillRun, pumpWholesaleRun, pumpLitresRun, q...` | THE PHASE-1 BUYERS OVER THE RUN (0.7.83, batch O6; spec-oil 2.5 and 6's measure-first 4 and 5): the vans' diesel against the businesses' payrolls; the drivers' petrol at the pump against what it cost at wholesale, and... |
| 4831 | `static double lubricantsBoughtRun, lubricantsImportedRun, crudeRefinedLitresRun` |  |
| 4832 | `static int mostStations, firstStationMonth` |  |
| 4923 | `static int portsNoCoast, firstTerminalMonth` |  |
| 4926 | `static long callsRun` | The boats over the run: calls, the most in a month and when; the tonnes by sea and across the boundary; months crude was held back for room. |
| 4927 | `static int mostCalls, mostCallsMonth, lastCalls, heldBackMonths` |  |
| 4928 | `static double seaTonnesRun, boundaryTonnesRun` |  |
| 5021 | `static long mostCrudeUnits, mostConversionUnits` |  |
| 5021 | `static int firstRefinerMonth` |  |
| 5090 | `static int groundAheadBought, groundAheadShort` | Over the run: offers bought to keep ground ahead, their dry square feet and US dollars (thousands), and the looks the cash share stopped short. |
| 5091 | `static double groundAheadSqFt, groundAheadUsd` |  |
| 5094 | `static int groundAheadFunded, roomMovesFunded` | Over the run (FB11): the offers of those bought on the funding page's bond (fundGround()), and the local money the bonds raised. |
| 5095 | `static double groundAheadBorrowed` |  |
| 5098 | `static int groundBondsUnspent` | ...and the bonds fundGround() sold that bought no ground (an auction short of the gap, or the office refusing the offer), with what they raised: the money stays in the treasury, as buyWhole() leaves it (REV-FB11). |
| 5099 | `static double groundBondsUnspentRaised` |  |
| 5210 | `static int roomMovesBought` | Over the run (0.7.67, M3b): offers the room-to-grow move bought. |
| 5326 | `static int groundLooksInSkips, longestGroundGap` | Over the run (LP-G1): the ground looks made inside a skip, and the most months a skip let the ground go without one. |
| 5381 | `static int islandBridges, islandPorts, islandLinksHeld` | Over the run (AL1): the bridges and the sea terminals the test player ordered to link an island, and the links it could not order (none can be made, or an order was refused). |
| 5484 | `static int freshBought, coastsBought, waterLandOffered` | Over the run: offers bought for their lakes and river past the fresh water limit, offers bought for a coast, and the moves that offered either (0.7.59). |
| 5494 | `static int mapMonths, mapMismatches, mapReloads, mapReloadsSame` | THE CITY MAP, WATCHED (0.7.60, batch J3): the run asks for its city's map at the founding, so every month keeps it up (Game.reconcileMap()) and every save writes its sidecar - nothing in the model reads it, so the tra... |
| 5561 | `static boolean layoutOn` | ===== THE LAYOUT, WATCHED (batch CL3, 2026-10-21) ===== |
| 5581 | `long[] boxes` |  |
| 5582 | `int[] dims` |  |
| 5583 | `int[] byType` |  |
| 5584 | `int[] carryIn` |  |
| 5585 | `int[] carryLog` |  |
| 5586 | `int[] counted` |  |
| 5590 | `static Map<Long, LayoutSnap> layoutPrev` | The month before's snapshot of every district, by layoutKey(), and its month (the window's first month has none). |
| 5591 | `static int layoutPrevMonth` |  |
| 5593 | `static int layoutMonths, layoutPairs` | Over the run: months planned, month pairs compared, boxes compared, boxes that moved outside the spill's districts and inside them, and the nanoseconds the windows took. |
| 5594 | `static long layoutBoxes, layoutMoved, layoutMovedInSpill, layoutNanos` |  |
| 5596 | `static long layoutMovedOffRun` | ...and the boxes that left a district in a month pair because a run laid in that month lies across them or beside them (MF1): moved off it, counted apart and not flagged. |
| 5598 | `static long layoutMovedOffMine, layoutBackOnField` | ...and those a mine's or a well's ground born in that month crosses (DM5): moved off it, counted apart and not flagged; those of them found built on a resource's field again are, and their count. |
| 5602 | `static int layoutOldMonth` | The first window's first month: its month, each district's industry boxes (sorted keys) and its count of boxes by type. |
| 5612 | `static double[] layoutRing` | The ring at the last window's last month and its month: {homes km, homes boxes, industry km, industry boxes, outer km, outer boxes}, every box the map draws (its plans' and, since CL7, its packing at the city's edge);... |
| 5614 | `static double[] layoutRingPlans` | The same of the plans' boxes alone, the packing at the city's edge left out: the watch's count until CL7, for the report. |
| 5616 | `static double[][] layoutSpread` | Every drawn box's km at the ring's month, sorted: {the homes' band, industry} (NRG1); null until then. |
| 5618 | `static long layoutPackedDrawn` | The boxes the map's packing drew at the ring's month (CityMap.packedCounts(), less those with no ground): what the ring's packed boxes are held against in the report. |
| 5619 | `static int layoutRingMonth` |  |
| 5621 | `static long layoutOldN, layoutOldStand, layoutOldHeldN, layoutOldHeldStand` | The old works at the last window's last month: how many there were, how many stand where they stood, and the same for the types whose count held. |
| 5623 | `static long layoutOldMovedOff` | ...and how many of them are not where they stood because a run laid after the oldest works were kept lies across them or beside them: moved off it (MF1), counted apart and not flagged. |
| 5626 | `static long layoutOldSpillN, layoutOldSpillStand` |  |
| 5640 | `static long layoutOldSentOn` | ...and how many of the old works the counts kept were instances sent on, over the districts the watch judged (not those a spill reached): the term at work, counted. |
| 5642 | `static boolean layoutCountsSentOn` | Whether the watch counts the works sent on (true in play): a harness sets it false to judge a city by the law as it stood before RN1-H-M. |
| 6042 | `final double[][] km` |  |
| 6043 | `final int[] n` |  |
| 6044 | `final Map<Integer, Integer> packedByBand` |  |
| 6045 | `int packedDrawn` |  |
| 6679 | `static int pavings` | Over the run (0.7.70): the pavings ordered and the gravel roads in them. |
| 6679 | `static long roadsPaved` |  |
| 6974 | `static int bondsAtHome, bondsAbroad` | CC1-S: the build's bonds over the run, taken at home and abroad, and the dearest rate (marketRate) it took abroad. |
| 6975 | `static double dearestAbroad` |  |
| 7030 | `static int servicingAsked, servicingRefused, servicingRefusedInterestLent` | ARL1: what the player's test was asked, what it refused, those of them the interest rule would have lent, and the first of these in words; printed at the end. |
| 7031 | `static String servicingFirstRefused` |  |
| 7095 | `static int refusedSkips` |  |
| 7110 | `static int monthsOwing, monthsOwingAtHome, worstStrainMonth, peakCityDebtMonth` | THE CITY'S PAPER AND THE BANK THAT HOLDS IT, over the run (2026-09-21). |
| 7111 | `static int strainMonths, monthsWithoutCapacity` |  |
| 7112 | `static double strainSum, worstStrain, peakCityDebt, paperSettledRun` |  |
| 7120 | `static int monthsAtCeiling, monthsOnAdvances, peakAdvancesMonth, peakArrearsMonth, firstAdvanceMonth` | THE CENTRAL BANK OVER THE RUN (0.7.0): the most the treasury owed it, how long the ceiling bound, and the most the arrears rule left unpaid. |
| 7121 | `static double peakAdvances, peakArrears` |  |
| 7130 | `static int monthsHouseholdsBought, monthsDeskBought, monthsCentralBankTraded` | WHO HELD THE CITY'S PAPER OVER THE RUN (0.7.1): what the households paid at the settles and in how many months, what the bank's desk bought back from them and in how many, and what the central bank bought and sold - c... |
| 7137 | `static int monthsStudioLiftWaived, monthsFamilyLiftWaived` | THE LANDLORDS' GLUT (RN1, 2026-11-09): the months a leg of the rent was under GLUT_PRESSURE while a carry lift was waiting, so its rent was left at its own cost times its scarcity. |
| 7138 | `static double householdsBoughtRun, deskBoughtRun, couponsToHouseholdsRun` |  |
| 7140 | `static int monthsFirmsBought` | ...and the businesses' (CD2, slice 4). |
| 7141 | `static double couponsToFirmsRun` |  |
| 7143 | `static int monthsWorldBought, monthsWorldSold` | ...and the world's (CD2, slice 5): the months it bought, the months its paper went home through the desk, and what it was paid. |
| 7144 | `static double couponsToWorldRun, principalToWorldRun, peakWorldPaper` |  |
| 7153 | `static int peakCompressionMonth` | The most the central bank's holdings took off the long end, and when: the twenty-year paper a borrowing seed sells matures inside the run, so by month 4,002 the central bank usually holds none of it and the endpoint's... |
| 7154 | `static double peakCompression, longRateAtPeak, heldShareAtPeak` |  |
| 7193 | `static long yardCpu` | The yardstick's CPU, in nanoseconds, and how many were timed (yardstick()). |
| 7194 | `static int yardRuns` |  |
| 7195 | `static volatile double yardSink` |  |
| 7226 | `static long seed` |  |
| 7294 | `static int monthsCurveInverted, monthsCurveSteep` | THE CURVE, COUNTED (CD1, 2026-10-20). |
| 7295 | `static double widestExpectedMove` |  |
| 7345 | `private static boolean pw5DistrictReported` | Harness-only first-district census, enabled with -Dcbs.pw5.firstDistrict=true. |
| 7348 | `static java.util.function.BiConsumer<Game, Boolean> passiveObserver` | Optional harness-only passive reader; default null, no model seam. |
| 7995 | `static double lifetimeWriteOffs` |  |
| 7997 | `static double lowestPaidIn` | The bank's paid-in capital at its lowest, the month, and the most its two parts were ever off its equity (0.7.13, round 2). |
| 7998 | `static int lowestPaidInMonth` |  |
| 7999 | `static double lifetimeHouseholdWriteOffs` |  |
| 8029 | `static int buttonPresses` | Presses of the Bank tab's button that resolved the bank (-Dplaytest.rescue=BUTTON). |
| 8031 | `static int offersFunded` | Offers accepted after borrowing for them on the funding page's bond, and what that bond raised. |
| 8032 | `static double offerFundingRaised` |  |
| 8058 | `int month` |  |
| 8059 | `double at` |  |
| 8060 | `int under50` |  |
| 8061 | `double lowest` |  |
| 8064 | `static int resolutionsSeen` |  |
| 8066 | `static double fundPeak, fundCashShareSum` | The fund's value, its cash and the most of any company its market book held, over the run. |
| 8067 | `static int fundMonths` |  |
| 8069 | `static double warrantSharesSeen, warrantValueTaken` | The warrants' shares taken at expiry, at the price the month they were taken (share counts move with the exchange's splits, so the count alone does not add up across a run). |
| 8070 | `static int warrantExercises` |  |
| 8073 | `static int overCapCompanyMonths, companyMonthsWithShares, idleTransferMonths` | The fund against its cap (RB1): company-months its market book held over OWNERSHIP_LIMIT, of company-months with shares; the months it paid anything of its transfer from idle cash, and that money. |
| 8074 | `static double idleTransferPaid` |  |
| 8138 | `static double[] ledgerBefore` | THE FUND'S LEDGER, MONTH BY MONTH (FundLedger; the project's spec-fund-0739.md, 3.7, rule 3 - count a mechanic in a real run): the identity FundLedgerCheck holds on a fixture - realized + the change in unrealized = th... |
| 8139 | `static double ledgerWorst` |  |
| 8140 | `static int ledgerRuleRows, ledgerHandRows, ledgerMatured, ledgerWrittenDown, ledgerRescues` |  |
| 8178 | `static DebtQuote dayZeroBond, dayZeroNote` | What an Insane city was quoted on day 0 for its village, and what it borrowed in its first year. |
| 8179 | `static double villageInvoice, firstYearBorrowed` |  |
| 8180 | `static int insaneBorrowings` |  |
| 8225 | `static java.util.function.Consumer<Game> primaryCreated, monthObserved` | Optional primary-state observers (QR1): founding baseline, then audited months; null in the normal harness. |
| 10266 | `private static int probeStop` |  |
| 10418 | `static int fails` |  |
| 10439 | `static double worstDrift` | The worst post-audit drift any month of the last play() saw. |
| 10440 | `static String worstDriftPool` |  |
| 10449 | `int months` |  |
| 10451 | `double seized` | What the bankrupt's savings repaid the bank with over the run (HouseholdBalance.getSeizedAtBankruptcy()). |
| 10452 | `MoneyAudit.Households worst` |  |
| 10453 | `final java.util.Map<String, Integer> fired` |  |
| 10455 | `final java.util.Map<String, Integer> routed` | HL2 (REV-HL2): the months each seller took back its share of a bill nobody paid, the months a share went astray, and the first. |
| 10456 | `int routeBreaches` |  |
| 10457 | `String firstRouteBreach` |  |
| 10459 | `double rentBooked` | ...and the rent the landlords took back last month, which this month's strike names exempt (Sector.Statement.unpaidExempt). |
| 10461 | `static HouseholdsRun lastRun` |  |
| 10550 | `private final Game city` |  |
| 10551 | `private double previous` |  |
| 10552 | `int months` |  |
| 10553 | `double worstResidual` |  |
| 10555 | `double movedMostBy` | The press the amount in transit moved most in: by how much (signed) and the audit struck that month. |
| 10556 | `MoneyAudit.Households movedMostIn` |  |
| 11639 | `private final Game city` |  |
| 11640 | `private final java.util.List<Watch> watched` |  |
| 11641 | `final java.util.Map<String, Fired> fired` |  |
| 11642 | `int presses` |  |
| 11643 | `double worstHouseholds` |  |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 45 | 11873 | **type** `public class LongPlaytest` | A city played for 2,400 months at the gate and 4,000 once a night on main (tools/nightly.sh), the way a person plays. |

### FINDINGS (lines 69-87)

| line | len | member | says |
|---:|---:|---|---|
| 79 | 8 | **type** `static final class Finding` |  |

### `worst` MEANT `first`, AND THE PRINTOUT SAID SO (2026-09-09). (lines 88-129)

| line | len | member | says |
|---:|---:|---|---|
| 110 | 3 | `static void flag(int month, String what, String detail)` |  |
| 114 | 15 | `static void flag(int month, String what, String detail, double size)` |  |

### THE AUDIT (lines 130-200)

### A mechanic that is not counted over a real run is a mechanic nobody (lines 201-431)

| line | len | member | says |
|---:|---:|---|---|
| 397 | 21 | `static String houseReason(String line)` | The landlords' month in a word, off the advisor's line: what built it, or what stopped it. |
| 419 | 8 | `static void countMortgages(Game g)` |  |

### RETIREMENT'S POSTS OVER A YEAR (RT3) (lines 432-1346)

| line | len | member | says |
|---:|---:|---|---|
| 437 | 16 | **type** `static final class RetirementYear` |  |
| 443 | 9 | `double month(long posts, long shed)` _(in LongPlaytest.RetirementYear)_ |  |
| 454 | 49 | **type** `static final class RetirementWatch` |  |
| 463 | 7 | `void before(Game g)` _(in LongPlaytest.RetirementWatch)_ |  |
| 471 | 26 | `void after(Game g)` _(in LongPlaytest.RetirementWatch)_ |  |
| 498 | 4 | `void report(PrintStream out)` _(in LongPlaytest.RetirementWatch)_ |  |
| 517 | 47 | `static void countLeverage(Game g)` |  |
| 575 | 53 | `static void countBonds(Game g)` |  |
| 629 | 27 | `static void countPriceAndPlant(Game g)` |  |
| 685 | 1 | `static double pct(double part, double whole)` |  |
| 687 | 30 | `static void countShares(Game g)` |  |
| 720 | 10 | `static void countCapitalLimits(Game g)` |  |
| 732 | 5 | `static double maxOf(java.util.List<Double> v)` | The largest of a list, 0 when it is empty. |
| 739 | 6 | `static double quantile(java.util.List<Double> v, double p)` | The p-th quantile of a list, 0 when it is empty. |
| 746 | 46 | `static void countDefaults(Game g)` |  |
| 832 | 59 | `static void countRound6(Game g)` |  |
| 910 | 42 | `static void countRound7(Game g)` |  |
| 953 | 101 | `static void countRound4(Game g)` |  |
| 1062 | 41 | `static void countMarket(Game g)` |  |
| 1110 | 27 | `static void countBubbles(Game g, int month)` |  |
| 1139 | 9 | `static String mostOf(int[] months, int[] longest)` | The company-months in all (the bank's own apart), and the company with the most of them and its longest spell. |
| 1150 | 4 | `static String spread(java.util.List<Double> v)` | Lowest, median and highest of a sorted list, or "none". |
| 1156 | 5 | `static double forgivenTotal(EconomyManager em)` | Every overdraft forgiven over the run: the backstop's, the one path left that forgives (round 4's cash-flow test forgave too; since round 5 it lends the rest as interim financing). |
| 1163 | 6 | `static double shareOver(java.util.List<Double> v, double line)` | The share of a list's entries over a line, percent. |
| 1170 | 113 | `static void bankYear(Game g)` |  |
| 1285 | 9 | `static String yearSpread(int col, double scale)` | The median, least and most of one column over the growth years, as "m% (lo-hi%)". |
| 1299 | 6 | `static double median(java.util.List<Double> path)` | The median of a path, or zero for an empty one. |
| 1339 | 4 | `static double reformedBy(Game g, int month)` | The city's money's factor if the moneys reformed themselves at the open of `month` (CUR1: Game.reformTheMoneys(), the month's first act), else 1. |

### THE CONSERVATION LAWS, ON EVERY MONTH OF THE RUN (GT1, 2026-11-02) (lines 1347-1413)

### THE HOUSEHOLDS' OWN LINES, HELD AT NOUGHT (HL2, 2026-12-10) (lines 1414-1653)

| line | len | member | says |
|---:|---:|---|---|
| 1430 | 6 | `static boolean ownIsNought(MoneyAudit.Households hh)` | The households' own lines are nought (HL2), each of them and not only their sum: within a cent, or a part in ten million of what moved, as the residual is. |
| 1438 | 3 | `private static boolean isNought(double figure, MoneyAudit.Households hh)` | A figure of the households' identity within its tolerance: a cent, or a part in ten million of what moved. |
| 1457 | 1 | `static void chainOpen(int month, MoneyAudit.Households hh)` | The households' open is their last close (HL2, item 5), within the residual's tolerance: between the strike that closed a month and the next press's open no money of theirs moves but what the player does. |
| 1460 | 15 | `static void chainOpen(int month, MoneyAudit.Households hh, double by, double unit)` | ...with the last close restated in a new unit: `by` is the city's money's factor if it reformed at this month's open (reformedBy()). |
| 1482 | 6 | `static double homesPowerMedian(java.util.Collection<Double> shares)` | The median of the shares given (the mean of the middle two when they are even in number); NaN when none. |
| 1494 | 13 | `static List<HomesPowerFinding> homesPowerFindings(java.util.SortedMap<Integer, Double> modernShares)` | What the band finds in the whole modern years' shares, each year's share by its year (PW8, the orchestrator's call of 17:30): the median year outside HOMES_POWER_SHARE_LOW to HOMES_POWER_SHARE_HIGH, one finding, and e... |
| 1509 | 1 | **type** `record HomesPowerFinding(String what, String detail, double share)` | One finding of the homes' power band: its label, its detail, and the share it is about (the median's, or the year's). |
| 1516 | 41 | `static void homesPowerShare(PrintStream out, int endMonth)` | The homes' power as a share of the households' spending, year by year (PW8, the orchestrator's call (C), restated at 17:30): the whole modern years' (HOMES_POWER_FROM to HOMES_POWER_TO) findings by homesPowerFindings(... |
| 1562 | 91 | `static void conservation(Game g, int month)` |  |

### THE PARTNERS' MONTH AND THE ACCOUNTS', AND THE INVESTORS' COUNT OF MATERIALS, ON EVERY MONTH OF THE RUN (TPF1 and MTI... (lines 1654-1786)

| line | len | member | says |
|---:|---:|---|---|
| 1675 | 21 | **type** `static final class TradeWindow` | One window of the run: TradeFoot's bridge kept over it, and the materials' take against what was bought abroad. |
| 1685 | 10 | `void see(int month, TradeFoot foot, double unit, double newestTake, double imports, boolean book)` _(in LongPlaytest.TradeWindow)_ |  |
| 1700 | 19 | `static void partnersMonth(Game g, int month)` | The month's reads for TPF1 and MTI1, into the window or windows the month is in: see THE PARTNERS' MONTH AND THE ACCOUNTS'. |
| 1721 | 5 | `static void tradeFootOverTheRun(PrintStream out, int endMonth)` | The run's two windows, printed and judged (TPF1, MTI1 and CCB1): called once, at the end, before the findings are printed and counted. |
| 1727 | 42 | `private static void tradeWindow(PrintStream out, int endMonth, String title, String word, TradeWindow w, boolean servicesExpected)` |  |

### THE WINDOW'S SETTLES, WATCHED (WM1, 2026-11-29) (lines 1787-2911)

| line | len | member | says |
|---:|---:|---|---|
| 1803 | 161 | **type** `static class WindowWatch implements CentralBank.WindowProbe` |  |
| 1812 | 13 | **type** `record Settle(int month, double opened, double cap, double closed, double deferred, double reservesLeft, do...` _(in LongPlaytest.WindowWatch)_ | One settle: the month, what stood as it opened, the cap it was struck under, what it left lent and of that what it left owed past its call, the reserves left; and the principal that moved with no advance and no repaym... |
| 1815 | 1 | `double shortfall()` _(in LongPlaytest.WindowWatch.Settle)_ | The margin call: what stood past the collateral. |
| 1817 | 1 | `double paid()` _(in LongPlaytest.WindowWatch.Settle)_ | What the settle took back. |
| 1819 | 1 | `double window()` _(in LongPlaytest.WindowWatch.Settle)_ | The funded tranche it left: what is deferred is owed past it. |
| 1821 | 1 | `double cent()` _(in LongPlaytest.WindowWatch.Settle)_ | A cent, or the rounding of a window past ten billion of today's units (MoneyAudit.tolerance()), each in founding money, in the unit read. |
| 1823 | 1 | `double aCent()` _(in LongPlaytest.WindowWatch.Settle)_ | A cent of founding money in the unit read. |
| 1827 | 4 | **type** `record Advance(int month, double lent, double held, double cap, double unit)` _(in LongPlaytest.WindowWatch)_ | One advance outside a settle, read as it was posted: the month, what it lent, the principal it left and the cap it was lent under, in the unit it was read in. |
| 1829 | 1 | `double aCent()` _(in LongPlaytest.WindowWatch.Advance)_ | A cent of founding money in the unit read. |
| 1845 | 5 | `WindowWatch(Game city)` _(in LongPlaytest.WindowWatch)_ |  |
| 1856 | 8 | `private void restate()` _(in LongPlaytest.WindowWatch)_ | The watch's figures restated in the city's unit as it stands. |
| 1866 | 1 | `private double flow()` _(in LongPlaytest.WindowWatch)_ | The month's principal lent less repaid, the central bank's own two lines: cleared at the top of a month. |
| 1869 | 4 | `double drift()` _(in LongPlaytest.WindowWatch)_ | What the principal has moved by since it was last read with no line to show for it: the same month's lines have gone on counting, a new month's began at nothing. |
| 1875 | 6 | `void reread()` _(in LongPlaytest.WindowWatch)_ | Reads the principal and its lines as they stand. |
| 1883 | 5 | `void forget()` _(in LongPlaytest.WindowWatch)_ | What was read has been judged, or is left unjudged: the next audit's begins here. |
| 1891 | 17 | `public void settle(boolean closed)` _(in LongPlaytest.WindowWatch)_ | A settle or an advance reads the city in its unit as it stands, so what the watch kept from before is restated first, not after the new figures are read beside it (CUR1: the 80 after 851e119c1, the reform month m1801,... |
| 1910 | 7 | `public void advanced(double x)` _(in LongPlaytest.WindowWatch)_ | A settle's own advance is judged with its settle, on the cap that read as it opened. |
| 1918 | 4 | `private void strike(double under)` _(in LongPlaytest.WindowWatch)_ |  |
| 1924 | 4 | `boolean struckPast()` _(in LongPlaytest.WindowWatch)_ | Whether the last settle or advance was itself past its cap, which its own judgement has said. |
| 1933 | 5 | `double answersTo(double window, double repriced)` _(in LongPlaytest.WindowWatch)_ | The cap the window answers to: the one it was last struck under while it stands as that left it, and the collateral as it stands too once it has grown with no advance to show for it, by a cent whatever its size (REV-W... |
| 1941 | 1 | `static double centIn(double unit)` _(in LongPlaytest.WindowWatch)_ | A cent of founding money in a figure read in this unit (Denomination.getUnit()): every cent of the window's audit, the same real size on either side of a reform (REV-CUR1 delta 12: a write-off of ten cents flagged bef... |
| 1944 | 1 | `static double toleranceIn(double size, double unit)` _(in LongPlaytest.WindowWatch)_ | ...and MoneyAudit.tolerance() of a figure read in this unit, taken in founding money. |
| 1947 | 1 | `static double cap(Bank bank)` _(in LongPlaytest.WindowWatch)_ | The most the window may lend this bank as it stands: its collateral after haircuts, times its own rule. |
| 1950 | 5 | `static WindowWatch on(Game g)` _(in LongPlaytest.WindowWatch)_ | Watches this city's window from here on. |
| 1957 | 1 | `Settle last()` _(in LongPlaytest.WindowWatch)_ | The last settle read and not yet audited, or null. |
| 1960 | 3 | `static WindowWatch of(Game g)` _(in LongPlaytest.WindowWatch)_ | The watch on this city's window, or null where nobody attached one. |
| 1969 | 26 | `static void auditWindowSettle(WindowWatch.Settle s)` | One settle of the window as it was struck (WM1): lent inside its own cap, its margin call met or owed to the cent, the principal moved by money made or retired alone. |
| 1997 | 7 | `static void auditWindowAdvance(WindowWatch.Advance a)` | One advance outside a settle, judged on the cap it was lent under (REV-WM1): the settle that takes it back is no cover for it. |
| 2015 | 47 | `static void auditBankFunding(Game g)` | The completed month's funding, before the player's next actions. |
| 2063 | 833 | `static void audit(Game g)` |  |
| 2897 | 6 | `static void finiteArray(int month, String what, double[] values)` |  |
| 2904 | 7 | `static void finite(int month, String what, double value)` |  |

### THE ADVISOR (lines 2912-2929)

| line | len | member | says |
|---:|---:|---|---|
| 2928 | 1 | **type** `record Move(String label, double lost, java.util.function.BooleanSupplier act)` | ONE THING THE CITY COULD DO, AND WHAT IT IS WORTH. |

### WHO IS PLAYING (2026-09-17) (lines 2930-2994)

| line | len | member | says |
|---:|---:|---|---|
| 2964 | 1 | `static int longestSkip()` | Months the player will let pass before looking, at most. |
| 2987 | 7 | `static void startAutomaticWorks(Game g)` | The standalone test city's works, selected once at founding by both normal entry points (AW1). |

### THE CITY'S ESSENTIAL WORKS (AW1, 2026-11-12) (lines 2995-3098)

| line | len | member | says |
|---:|---:|---|---|
| 3018 | 17 | `static Map<String, Double> worksShares(Game g)` | Staffed supply over today's demand, capped at full service, with no demand fully served. |
| 3037 | 58 | `static void countWorks(Game g, boolean on, boolean over, int ordersBefore)` | Counts what the month's pass could do, then reads the service the completed month delivered. |

### THE RATE, HELD (2026-09-21) - the measurement 7.0 turns green (lines 3099-3137)

| line | len | member | says |
|---:|---:|---|---|
| 3134 | 3 | `static boolean holdsPolicyRate(Game g)` | True once the dial is the flag's rather than the advisor's: the flag is set and the held months have begun. |

### THE FOUNDING, AS A CHOICE (0.7.10) (lines 3138-3182)

| line | len | member | says |
|---:|---:|---|---|
| 3162 | 4 | `static Founding founding()` | The city the run founds: Danzik, on the flag's preset, in the default world, on the flag's path (see THE WORLD BEYOND THE CITY). |
| 3178 | 4 | `static Founding played(String earthSpot)` | The city the playtest itself plays - main(), probeCity() and the ensemble: founding(), or earthFounding() round {@code earthSpot} when it is not null, founded the 1900 way under FOUNDED_1900 (research known as of 1900... |

### THE WORLD BEYOND THE CITY (WN1; spec-nations 7.3) (lines 3183-3202)

### ON THE REAL EARTH (0.7.121, batch E4; the project's spec-earth.md 8) (lines 3203-3291)

| line | len | member | says |
|---:|---:|---|---|
| 3220 | 18 | `static Founding earthFounding(String spot)` | The founding on the real Earth round a spot (see the banner); throws, saying why, when the data or the spot is not to be had. |
| 3249 | 42 | `public static Game earthCity(String spot, int months, GameFiles files, PrintStream silent)` | A city founded on the real Earth round a spot and played `months` months as the playtest plays it (ET2: the run SlopeCheck 9 counts, for tools.SlopeRenders, which draws the map of the city this returns): the village's... |

### THE TRACE, BESIDE THE REPORT (0.7.10) (lines 3292-3710)

| line | len | member | says |
|---:|---:|---|---|
| 3361 | 15 | `static void notePaper(Game g, String purpose)` | Writes every piece of paper not yet written, with what it paid for - called the moment the advisor borrows, so the purpose is its own, and at the end of every month for whatever the game issued by itself. |
| 3377 | 57 | `static void traceOpen()` |  |
| 3435 | 57 | `static void traceMonth(Game g)` |  |
| 3502 | 43 | `static void traceLabour(Game g)` | The labour market's month, one row of <prefix>-labour.csv (0.7.18). |
| 3553 | 54 | `static void traceBuild(Game g)` | The builders, the doors and the wage bill, one row of <prefix>-build.csv (0.7.17). |
| 3609 | 7 | `static double cityOrderTax(Game g)` | The builders' tax in the city's orders still on site - paid with the order, not yet billed (revised 0.7.19). |
| 3618 | 5 | `static double sectorsCash(Game g)` | Every sector's till, summed (HD1): the cash half of the businesses' hoard. |
| 3625 | 5 | `static double sectorsPreTax(Game g)` | Every sector's month before profit tax, summed - what Luxury's share of the city's profit is read against (0.7.19). |
| 3637 | 17 | `static void tracePop(Game g)` | The people's month, one row of <prefix>-pop.csv (0.7.11, round 2): who lives here by age, what migration aimed at and did and why, and the two housing markets - the trace that asks why a city with the same jobs holds ... |
| 3656 | 24 | `static void traceHouse(Game g)` | The landlords' month, one row of <prefix>-house.csv (0.7.11). |
| 3681 | 11 | `static synchronized void traceClose()` |  |

### THE CITY'S FUND AND THE BANK'S RESCUE, STATED (0.7.14) (lines 3711-3751)

| line | len | member | says |
|---:|---:|---|---|
| 3746 | 5 | `static double fundDial(String s)` |  |

### WAGES AGAINST THE INDEX (2026-09-21) (lines 3752-3775)

### THE CITY'S OWN PAPER, FOR THE ENSEMBLE (2026-09-21) (lines 3776-3794)

### THE HOLDINGS DIAL, HELD (0.7.1) (lines 3795-3811)

### THE CEILING, SET (0.7.2) (lines 3812-3826)

### THE TARGET, SET (0.7.4) (lines 3827-4883)

| line | len | member | says |
|---:|---:|---|---|
| 3890 | 4 | `static void resetTheFloat()` | Clears THE D$ OVER THE RUN: a run's counts start from nothing (main() at its start; a harness before it plays a city of its own). |
| 3896 | 19 | `static void countTheFloat(Game g)` | The D$'s month, for THE D$ OVER THE RUN: called once a month from audit(), after the defence is counted. |
| 3917 | 5 | `static double floatVolatility()` | The D$'s volatility a year over the run from FLOAT_FROM_MONTH: the standard deviation of the monthly log move times the root of twelve; 0 before it has months. |
| 3930 | 5 | `public static void seedMarket(Game g, int seed)` | Seeds the D$'s market from the ensemble seed (XR1): Game founds every city's market from its world seed (Game.marketSeedFor()), which is the same for the ensemble's sixteen cities, so each takes a market of its own - ... |
| 3953 | 5 | `static void walkLag(Game g, double indexHanded)` | One month of the lag, on the index that month was handed. |
| 3960 | 9 | `static String wageEra(Game g)` | The three figures on one line, for a checkpoint or the end. |
| 3988 | 9 | `static void ensureSchools(Game g)` | Under the schools flag: the basic ladder, then a college, then a university, each when the city is big enough to carry it, and more of each as it grows - asked at every stop, so the schools arrive with the people rath... |
| 4020 | 3 | `static void childcareWhenNeeded(Game g)` | Under the childcare flag (0.7.71, batch N2): when NEEDS YOU lists childcare, the build advice's own card for it - the size that fits the need (since 0.7.101 its order over its life for the places it will fill, BuildAd... |
| 4025 | 12 | `static BuildAdvice.Suggestion orderChildcare(Game g)` | The rule itself, flag or none (ChildcareCheck plays it): the advice's childcare card when NEEDS YOU lists childcare, placed; that suggestion, or null when nothing was ordered. |
| 4049 | 15 | `static void groundForAutoBuild(Game g)` | Under the autobuild flag (0.7.73, N4): the ground automatic building said it was held back for, bought as the inbox's notice asks ("Buy land at the land office") - each such order's ground less what is free, by the bu... |
| 4083 | 12 | `static void noteChildcare(Game g, int month)` |  |
| 4105 | 19 | `static void budgetLine(Game g, int month)` |  |
| 4133 | 4 | `static void ensure(Game g, String name, int want)` |  |
| 4139 | 1 | `static int movesPerLook()` | ...and how many things it will fix when it does look. |
| 4199 | 462 | `static String advise(Game g)` | WHAT THE CITY DOES NEXT, AND WHY THIS IS NOT A LIST OF RULES ANY MORE. |
| 4719 | 31 | `static void ironWhenNeeded(Game g)` | IRON, A WHOLE FIELD AT A TIME (0.7.64, batch L). |
| 4758 | 11 | `static String buyWhole(Game g, LandParcel p, String purpose)` | Buys an offer as the land office does (0.7.64): out of the cash when it covers it - "cash" - or, converting and short, the funding page's BUILD_BOND_YEARS bond for the gap when canService() carries it, then the offer ... |
| 4778 | 3 | `static double[] fieldEarnings(Game g, int sites)` | What a field of `sites` iron sites would earn the city's mines a month (0.7.67, M3b): {mines, their monthly profit} - the build advice's since 0.7.101 (BuildAdvice.fieldEarnings(), moved there whole so Build's no-depo... |
| 4783 | 3 | `static double fieldPayment(Game g, LandParcel field)` | The month's payment that repays a field's price here over Game.BUILD_BOND_YEARS (0.7.67, M3b) - the build advice's since 0.7.101 (BuildAdvice.fieldPayment()). |
| 4802 | 6 | `static double fuelBoughtAbroad(Game g)` | The fuel the world sold the city last month (0.7.62): its drivers' (Game.getHouseholdFuelImports()) and its railway's (Freight.getFuelImported()) - their petrol and its diesel since 0.7.76 - and since 0.7.83 (batch O6... |
| 4834 | 49 | `static void countFuel(Game g)` |  |

### THE PORTS (0.7.86, batch O9; docs/studies/spec-oil.md 5's O9 row) (lines 4884-5275)

| line | len | member | says |
|---:|---:|---|---|
| 4933 | 22 | `static void portsWhenNeeded(Game g)` |  |
| 4957 | 5 | `static long terminalsStanding(Game g)` | The sea terminals standing, all kinds. |
| 4970 | 3 | `static BuildingsTemplate terminalFor(Game g, Ports.Cargo k, double uncovered, double carriable, double dial)` | The largest known terminal that pays back at the port dues dial (Ports.payingTerminal()). |
| 4975 | 14 | `static void countPorts(Game g)` | The month's boats and sea tonnes, counted (the calls without their quays: the map places them, since 0.7.97 on its sea routes). |
| 4991 | 12 | `static String portsLine(Game g, int calls)` | The ports this month, a line: by kind, tonnes in and out across the boundary, the berths standing, the share in force and the sea tonnes; the calls. |
| 5023 | 14 | `static void countRefiners(Game g)` |  |
| 5039 | 31 | `static String refineryLine(Game g)` | The refiners' planner this month, a line: what is short and spare, and the best-earning candidate (and the Oil Refinery's package) with the hurdle each money gate asks of it. |
| 5132 | 3 | `static boolean groundDemanded(Game g)` | Whether a sector waits on ground (FB11): last month's plans or landlords' orders refused for want of it, as Game.getLandBlockedSectors() keeps them. |
| 5145 | 16 | `static String fundGround(Game g, LandParcel p, double share, String purpose)` | Buys a whole offer the cash share cannot pay while ground is demanded (FB11, see the banner): at most {@code share} of local money out of the cash, the rest borrowed first on the funding page's BUILD_BOND_YEARS bond w... |
| 5172 | 3 | `static double groundAheadUtilisation(Game g)` | The most of its dry ground a look leaves built on (0.7.58, J1d): the ground in use grown BuildAdvice.HORIZON months by the businesses' growthFactor(), with BuildAdvice.SLACK past it - the build advice's own sizing (0.... |
| 5200 | 8 | `static double roomToGrow(Game g)` | ROOM TO GROW, PRICED FROM THE LINE (0.7.67, batch M3b): the output a look's room-to-grow move is weighed at - none while no more of the dry ground is built on than groundAheadUtilisation(), rising to the whole month's... |
| 5222 | 53 | `static void keepGroundAhead(Game g)` | GROUND KEPT AHEAD (see advise()): buys the best value for room while more of the dry ground is built on than groundAheadUtilisation(), the offers together costing no more than GROUND_AHEAD_CASH_SHARE of the cash at th... |

### THE GROUND, WATCHED ACROSS A SKIP (LP-G1, 2026-11-23) (lines 5276-7084)

| line | len | member | says |
|---:|---:|---|---|
| 5329 | 4 | `static boolean groundLookDue(Game g)` | Whether the city's ground is due a look: never looked at, last looked at in a month after this one, or BuildAdvice.HORIZON months or more ago. |
| 5335 | 4 | `static int monthsSinceGroundLook(Game g)` | The months since the city's ground was last looked at, 0 when it never was (or was in a later month). |
| 5344 | 11 | `static void skipWatchingGround(Game g, int months, Runnable month)` | The skip, its ground watched (see the banner): `months` months run one at a time through `month` (the caller's own month: runPlayer(), earthCity()'s, the ensemble's), a ground look before any month it falls due. |
| 5359 | 5 | `static int[] groundTraceWindow(String s)` |  |
| 5365 | 3 | `static boolean groundTraced(Game g)` |  |
| 5370 | 9 | `static void traceGroundMonth(Game g)` | The trace's month (run()): the households nowhere, the homes standing and on site, the ground against the line, the months since a look, and the landlords' order. |
| 5392 | 28 | `static void linkIslands(Game g)` | THE ISLAND LINK (AL1, 2026-11-09): the test player links an island as the AutoBuilder does, by the same rule - BuildAdvice.linkFor() - when its own measure of the ground running low says so (keepGroundAhead()). |
| 5426 | 3 | `static boolean desalinationHasCoast(Game g)` | Whether the city has a coast for a desalination plant: it owns sea and the model would stand a plant on it (ET5). |
| 5445 | 37 | `static void addWater(java.util.List<Move> moves, Game g, double lost)` | WATER, AND WHERE IT COMES FROM (0.7.59, batch J2; spec-land 3, J2's playtest rule). |
| 5567 | 11 | `static int[] layoutStarts(int target)` |  |
| 5580 | 8 | **type** `static final class LayoutSnap` | One district in one month: its boxes {type << 40 \| x << 20 \| y} sorted and each one's size (dims: w - 1 << 5 \| h - 1, MF1), its count of boxes by type, what was carried in to it by type (null for none) and as the {mon... |
| 5645 | 12 | `static void layoutOldForget()` | The old works' state forgotten, so a harness can keep and judge a city of its own: what layoutKeepOldWorks() keeps and layoutFinish() counts, and the finding it may have flagged. |
| 5659 | 15 | `static int[] layoutLiveMonths(CityMap.District d, int t)` | District d's own live instances of type t, by the month each came in (ascending): its log read as CL3 reads it, each departure taking the newest. |
| 5676 | 15 | `static int[] layoutSentMonths(int[] pairs, int t)` | The months the instances of type t a carry's {month, code} pairs bring came in that have not left again (a pair ~k takes the k-th pair's back), ascending. |
| 5697 | 14 | `static int layoutSentAmongOldest(int[] live, int[] sent, int low)` | Of the `low` oldest of a district's own live instances of a type (live: the months they came in, ascending), how many its plan had sent on (sent: their months, ascending). |
| 5713 | 5 | `static boolean layoutCarries(int[] carryIn)` | Whether a carry in, counted by type, holds anything. |
| 5720 | 6 | `static int layoutWindowOf(int month)` | Which window a month falls in (its index in LAYOUT_STARTS), -1 for none. |
| 5728 | 3 | `static long layoutKey(CityMap.District d)` | A district's place in a map, the same in every month: its column and row from the founding site's. |
| 5733 | 30 | `static void layoutMonth(Game g)` | What the playtest's month asks of the watch, after the month ran: nothing outside a window, else the month planned, compared with the month before, and the first and last months' counts. |
| 5775 | 20 | `static Map<Long, LayoutSnap> layoutSnapshot(CityMap m)` | Every district planned through the map's own chain, each one's boxes decoded (CL3Probe's way: tile k, x = b & 31, y = (b >> 5) & 31, type = b >>> BOX_TYPE_SHIFT), the packed ones left out. |
| 5797 | 8 | `private static void layoutReadCurrent(CityMap m, java.util.Set<CityMap.District> unread, int nt, Map<Long, LayoutSnap> out)` | Reads every district not yet read whose plan is current, while the map still has it drawn. |
| 5807 | 33 | `private static void layoutRead(CityMap m, CityMap.District d, int nt, Map<Long, LayoutSnap> out)` | One district's snapshot, by layoutKey(): its plan as drawnOf() gives it (planned here if it is not current). |
| 5850 | 6 | `static boolean layoutSameCarry(int[] a, int[] b)` | Whether two carries in leave a district the same history (none is an empty list): the same {month, code} pairs in the same order, or the one the other with pairs appended - CL3's promise is that an arrival appended mo... |
| 5858 | 4 | `static String layoutName(Game g, int type)` | A building type's words for a finding: its name by id, else its id. |
| 5871 | 69 | `static void layoutCompare(Game g, CityMap m, int month, Map<Long, LayoutSnap> before, Map<Long, LayoutSnap> now)` | Two months' snapshots compared district by district (the districts in both): the moves, as the section above counts them. |
| 5942 | 5 | `static int[] layoutSentOn(CityMap m, CityMap.District d, int month, int nt)` | The buildings district d sent on to the next in the month, by type: its carry out's arrival pairs of that month (a departure's code is ~pair). |
| 5953 | 21 | `static boolean[] layoutRunMarks(CityMap m, CityMap.District d, int low, int high)` | The plots the runs laid in the months low to high put a run on or, for a highway, beside it (the plots a building moves off, MF1: DistrictPlan's BUILDINGS MOVE OFF A RUN), a flag a plot of district d's frame; null for... |
| 5976 | 11 | `static boolean[] layoutMineMarks(CityMap m, CityMap.District d, int low, int high)` | The plots of district d's frame a mine or a well born in the months low to high stands on (the source journal's records, DM2), a flag a plot; null for none. |
| 5993 | 26 | `private static void layoutBackOnField(Game g, CityMap m, CityMap.District d, int month, LayoutSnap a, LayoutSnap b, int[] off, ...` | DM5's law on a district a mine's ground moved boxes in: of each kind moved (offMine), the boxes new in it that stand on a resource's field are no more than the month's arrivals of the kind (the district's log's and th... |
| 6021 | 5 | `static boolean layoutBoxHit(boolean[] marks, long key, int dims)` | Whether the box {key, dims} of a LayoutSnap has a plot among the marks (layoutRunMarks()). |
| 6036 | 3 | `static double[] layoutRingOf(CityMap m, double[] plans)` | The mean distance from the founding site of the boxes of each use (CL3Probe's measure: a box's middle from the founding site, in the district's frame, in km), every box the map draws: each district's plan's and its ba... |
| 6041 | 17 | **type** `static final class RingKm` | Every drawn box's km from the founding site, a growing list a band (0 the homes' band, 1 industry, 2 the outer kinds): the spread the ring's means are of (NRG1). |
| 6047 | 4 | `void add(int band, double v)` _(in LongPlaytest.RingKm)_ |  |
| 6052 | 5 | `double[] sorted(int band)` _(in LongPlaytest.RingKm)_ |  |
| 6060 | 45 | `static double[] layoutRingOf(CityMap m, double[] plans, RingKm spread)` | layoutRingOf, each drawn box's km also into `spread` when given. |
| 6107 | 3 | `static int layoutBand(BuildingVisual.Type t)` | A use's band: 2 the outer kinds, 1 industry (not outer), 0 the homes band (the rest). |
| 6127 | 3 | `static double layoutRingEdge(double[] homesSorted)` | The homes' edge, km: the LAYOUT_RING_HOMES_EDGE percentile of the homes' band's boxes, sorted. |
| 6132 | 3 | `static double layoutRingBeyond(double[] homesSorted, double[] industrySorted)` | The share of industry's boxes standing beyond the homes' edge, farther from the founding site than it; both sorted km. |
| 6137 | 3 | `static double layoutRingMiddle(double[] homesSorted)` | The homes' middle, km: the LAYOUT_RING_HOMES_MIDDLE percentile of the homes' band's boxes, sorted. |
| 6142 | 3 | `static double layoutRingInside(double[] homesSorted, double[] industrySorted)` | The share of industry's boxes standing nearer the founding site than the homes' middle; both sorted km. |
| 6147 | 3 | `static boolean layoutRingFlags(double beyondShare)` | THE RING'S LAW, ITS OUTER ARM (NRG1): industry is a ring outside the city when more than LAYOUT_RING_INDUSTRY_SHARE of it stands beyond the homes' edge. |
| 6152 | 3 | `static boolean layoutRimFlags(double insideShare)` | THE RING'S LAW, ITS INNER ARM (NRG1, REV-NRG1): industry is a rim around the homes when less than LAYOUT_RING_INDUSTRY_FLOOR of it stands nearer than their middle. |
| 6158 | 4 | `static String layoutRingPhrase(CityMap m, int month)` |  |
| 6163 | 8 | `static String layoutBandsOf(CityMap m, int month, Map<Long, LayoutSnap> now)` |  |
| 6177 | 46 | `static void layoutKeepOldWorks(CityMap m, int month, Map<Long, LayoutSnap> now)` | The oldest works: every district's industry boxes and its count of boxes by type, kept at the first window's first month that has industry on the map (the playtest's city has none at m1001, a village of 176 boxes: kep... |
| 6225 | 7 | `static void layoutTrackLow(CityMap m)` | Every month since the oldest works were kept: each district's lowest model count of every type so far. |
| 6234 | 102 | `static void layoutFinish(Game g, CityMap m, int month, Map<Long, LayoutSnap> now)` | The last window's last month: the ring, and the oldest works found again where they stood. |
| 6338 | 64 | `static List<String> layoutLines(long runSeconds)` | The report's lines for the watch: the windows, the moves a month, the ring, the oldest works; the run's seconds beside the windows'. |
| 6404 | 3 | `static double ringQuantile(double[] sorted, double q)` | The value at quantile q of a sorted array (the nearest rank). |
| 6408 | 4 | `static String ringQuantiles(double[] sorted)` |  |
| 6414 | 6 | `static double ringBelow(double[] sorted, double x)` | The share of a sorted array strictly below x. |
| 6422 | 6 | `static double ringBeyond(double[] sorted, double x)` | The share of a sorted array strictly above x. |
| 6430 | 11 | `static double ringFarther(double[] a, double[] b)` | The share of pairs (a, b), a from `a` and b from `b`, both sorted, with a farther than b, a tie counted half. |
| 6453 | 148 | `static void addRoadThrottle(java.util.List<Move> moves, Game g, double lost)` | The road constraint, and every way there is of easing it. |
| 6612 | 18 | `static java.util.List<BuildAdvice.Suggestion> roadsByNeed(Game g, BuildAdvice.Measure roadM, double free, java.util.Set<String>...` | The roads by need (0.7.103, batch P4): the build advice's card for the road (BuildAdvice.suggestFor(), no NEEDS YOU row, the cash and the free ground as they stand, its own slack) among the road kinds named and the ci... |
| 6639 | 17 | `static java.util.List<BuildAdvice.Suggestion> powerByNeed(Game g, BuildAdvice.Measure powerM, double free)` | The power by need (PW1, 2026-11-11): the build advice's card for power (BuildAdvice.suggestFor(), no NEEDS YOU row, the cash and the free ground as they stand, its own slack) among the generators, every other building... |
| 6662 | 15 | `static boolean pave(Game g, long n)` | Paves n gravel roads (0.7.70, N1): out of the cash, or, short of it, with the long bond build() borrows on, sized to what the cash is short of, when the city can service it (canService()). |
| 6690 | 4 | `static void addThrottle(java.util.List<Move> moves, Game g, String name, String label, double lost)` | Adds one building as a way of relieving a constraint worth `lost` a month. |
| 6699 | 22 | `static void addThrottle(java.util.List<Move> moves, Game g, String name, String label, double lost, double gap)` | how many of the building to order |
| 6733 | 16 | `static int linesThatPay(Game g, BuildingsTemplate t, int most)` | The most of these transit lines, up to most, that pay their way this month (0.7.49, D3): the output the road gives back with them standing (the month's GDP times the throughput they add, on the network as it would be ... |
| 6751 | 9 | `static double runningCost(Game g, BuildingsTemplate t)` | What one of these costs the city a month to run, fully staffed at today's wages. |
| 6762 | 4 | `static boolean wouldPay(Game g, String name, String sector)` | Whether one of these would clear its own running costs, on the private sector's screen. |
| 6767 | 4 | `static long qty(Game g, String name)` |  |
| 6773 | 3 | `static long qtyOf(Game g, int id)` | ...of a building by its permanent id (0.7.71: the childcare ids, renamed). |
| 6778 | 4 | `static String nameOf(Game g, int id)` | A building's name by its permanent id, null with none (0.7.120, batch I3; spec-materials 4): the player finds the Iron Mine and the Electric Arc Furnace by their ids, so a rename - the Steel Foundry's at I3 - cannot l... |
| 6784 | 7 | `static long homeBuildings(Game g)` | The city's home buildings standing, every RESIDENTIAL type (0.7.71: what childcare is counted against). |
| 6793 | 3 | `static boolean villageBuild(Game g, String name, int quantity)` | The founding village's builds: build(), and on an Insane founding the funding page's bond for a stage the treasury is short of (0.7.14). |
| 6801 | 3 | `static boolean build(Game g, String name, long quantity)` | Orders a building the way the screens do: check land, buy some if short, borrow if the treasury cannot cover it, then place the order. |
| 6806 | 91 | `static boolean build(Game g, String name, long quantity, boolean buyGround)` | ...without the linked ground bought first (`buyGround` false): an island link's terminal stands on the island's own room, and no ground of the linked pool is wanted for it (AL1). |
| 6939 | 1 | `static double fxRate(Game g)` | Local per USD, for turning a local-money need into a dollar ask. |
| 6942 | 1 | `static double founding(Game g, double inFoundingMoney)` | A figure in founding money in today's unit (REV-CUR1 4 and 11): the playtest's own floors and the audits' cents, the same real size after the moneys reform themselves. |
| 6947 | 1 | `static double usdFor(Game g, double local)` | A local sum in US dollars at today's rate, the rate floored at the founding's cent in today's unit: the build's loan abroad, its quote, and the cheap money's ask. |
| 6950 | 1 | `static double localFor(Game g, double usd)` | ...and US dollars in local money the same way: the cheap money borrowed at home. |
| 6953 | 1 | `static double borrowingFloor(Game g)` | The least the playtest borrows for a build or the paving, D$5M at the founding's prices, in today's unit. |
| 6956 | 1 | `static double forgivenFloor(Game g)` | The forgiven debt past which the defaults' run notes a default, the same founding sum in today's unit. |
| 6959 | 1 | `static double auditCent(Game g)` | The central bank's audit cent, the founding's in today's unit: the money made and M0's move. |
| 6968 | 4 | `static boolean abroadByTheRatesBefore(Game g)` | The build's rule before QB1: abroad when the world's rate before the sale is under ABROAD_SHARE of the city's own. |
| 6978 | 3 | `static DebtQuote abroadQuote(Game g, double needed)` | The 20-year dollar term bond for a local-money need, as the build would sell it; books nothing. |
| 6987 | 6 | `static boolean borrowsAbroad(Game g, double needed)` | Whether the build's borrowing for this sale goes abroad: the window open and the quote for THIS sale, with the sale in it, under ABROAD_SHARE of the city's own quote for it. |
| 7007 | 8 | `static double yearOfService(Game g)` | What a year of the city's paper asks (ARL1), in local money: every piece's own coupon, a year of it as next month pays it (Debt.getMonthlyCoupon()), and its principal level over the term it was sold for, which is an a... |
| 7017 | 3 | `static double yearOfServiceOn(Game g, double extra)` | ...and what `extra` of new borrowing adds to it: the funding page's BUILD_BOND_YEARS bond at the rate quoted for that term with the loan in it, and its principal level over the term. |
| 7022 | 6 | `static boolean interestRuleLends(Game g, double extra, double monthlyRevenue)` | The rule before ARL1: the interest alone, on the whole debt with the loan in it, at the rate quoted for the loan, within DEBT_SERVICE_LIMIT of the month's revenue. |
| 7033 | 23 | `static boolean canService(Game g, double extra)` |  |
| 7067 | 3 | `static void refusal(String why)` |  |
| 7071 | 8 | `static BuildingsTemplate template(Game g, String name)` |  |
| 7081 | 3 | `static String byId(int id)` | A building named by its permanent id in a fixture's list of orders, "#11", which template() reads (0.7.120, batch I3): the lists name the arc furnaces and the Iron Mine so, a name being a label the chains rename. |

### RUNNING MONTHS (lines 7085-7512)

| line | len | member | says |
|---:|---:|---|---|
| 7156 | 5 | `static void countTheGlut(Game g)` |  |
| 7172 | 10 | `static void monthCost(Game g)` | SSP1: the month's cost, the benchmark the gate records: the model thread's CPU over months BENCH_FROM to BENCH_TO of this city, a month, and what the city holds at the end, its size beside its cost. |
| 7206 | 9 | `static void yardstick(boolean timed)` | SSP1, YS1: the yardstick, a fixed piece of work timed on the model's thread by the same clock before every month of the window, a third of it each in memory read at random past the core's own caches, in powers and log... |
| 7217 | 43 | **type** `static final class Yard` | The yardstick's ground, made at its first untimed taking, and its three kinds of work, each a third of its time on the gate box. |
| 7218 | 1 | **type** `interface Shape` _(in LongPlaytest.Yard)_ |  |
| 7218 | 1 | `double area(double s)` _(in LongPlaytest.Yard.Shape)_ |  |
| 7219 | 1 | **type** `record Square(double x) implements Shape` _(in LongPlaytest.Yard)_ |  |
| 7219 | 1 | `public double area(double s)` _(in LongPlaytest.Yard.Square)_ |  |
| 7220 | 1 | **type** `record Circle(double r) implements Shape` _(in LongPlaytest.Yard)_ |  |
| 7220 | 1 | `public double area(double s)` _(in LongPlaytest.Yard.Circle)_ |  |
| 7221 | 1 | **type** `record Wedge(double a, double b) implements Shape` _(in LongPlaytest.Yard)_ |  |
| 7221 | 1 | `public double area(double s)` _(in LongPlaytest.Yard.Wedge)_ |  |
| 7227 | 9 | `static { ... }` _(in LongPlaytest.Yard)_ |  |
| 7237 | 4 | `static int draw(int bits)` _(in LongPlaytest.Yard)_ |  |
| 7242 | 5 | `static double reads()` _(in LongPlaytest.Yard)_ |  |
| 7248 | 5 | `static double powers()` _(in LongPlaytest.Yard)_ |  |
| 7254 | 5 | `static double calls()` _(in LongPlaytest.Yard)_ |  |
| 7261 | 24 | `static void countTheHolders(Game g)` |  |
| 7297 | 8 | `static void countTheCurve(Game g)` |  |
| 7306 | 10 | `static void countTheCentralBank(Game g)` |  |
| 7317 | 13 | `static void countTheCitysPaper(Game g)` |  |
| 7331 | 3 | `static void run(Game g, int months)` |  |
| 7340 | 3 | `static void runPlayer(Game g, int months)` | The automated player's months, with its January wealth decision (GV1). |
| 7350 | 162 | `private static void run(Game g, int months, boolean playGovernmentPolicy)` |  |

### SAVE / RELOAD, MID-RUN (lines 7513-7521)

### THE MONEYS' OWN REFORM ON ITS REAL DATE, AGAINST ITS TWIN (REV-CUR1 2) (lines 7522-7992)

| line | len | member | says |
|---:|---:|---|---|
| 7560 | 7 | `static double twinGap(double[] on, double[] off)` | A twin month's gap: 1 if the people differ, else the largest relative gap of the price index and of every money figure, the reformed copy's read at the factor between the two units. |
| 7569 | 8 | `static List<Integer> twinsPartedWhileHeld(double[][] on, double[][] off, int saved, int date)` | The months, from the one after the save, in which the twins part past TWIN_HELD_TO while they are held to it (before TWIN_RESIDUE_AT). |
| 7584 | 64 | `static void scheduledReformTwins(Game g)` |  |
| 7650 | 11 | `static String twinParts(double[] on, double[] off, double f)` | The twin row's figures a month parts by, each named with its two readings (the reformed copy's in the plain one's unit). |
| 7666 | 22 | `static double[][] twinMonths(GameFiles files, boolean on)` | One twin, loaded from the twins' folder with the switch as given and played TWIN_MONTHS months, its figures each month; null if it will not load. |
| 7689 | 297 | `static void roundTrip(Game g, GameFiles files, int slot)` |  |
| 7987 | 5 | `static void same(int month, String what, double actual, double expected)` |  |

### (untitled) (lines 7993-8000)

### what the accounts added back (0.7.136, batch FX1) (lines 8001-8025)

| line | len | member | says |
|---:|---:|---|---|
| 8013 | 12 | `static void countAddedBack(Game g)` | The month's write-offs the accounts added back, counted term by term, and each term's first few printed - nothing printed for a harness that borrows run() with no report to print to. |

### the city's fund and the bank's rescue (0.7.14) (lines 8026-8126)

| line | len | member | says |
|---:|---:|---|---|
| 8040 | 10 | `static void acceptTheOffer(Game g)` | ACCEPTS THE BANK'S OFFER, the way the page lets a player: a treasury short of it takes the funding page's first offer - the build screen's twenty-year bond, sized to the gap - and then pays. |
| 8057 | 6 | **type** `static final class Stake` | THE CITY'S STAKE IN ITS BANK AFTER EACH RESCUE: at the resolution, then five, ten and twenty-five years on, and the first months it is under half and under a tenth - until the next resolution takes it back to everything. |
| 8076 | 50 | `static void watchTheStake(Game g)` |  |

### the fund's cost basis (0.7.39) (lines 8127-8174)

| line | len | member | says |
|---:|---:|---|---|
| 8142 | 7 | `static double[] ledgerSnap(Game g)` |  |
| 8150 | 21 | `static void watchTheLedger(Game g)` |  |
| 8173 | 1 | `static String pct(double v)` | A stake, in words: "84.4%", or "-" before it was read. |

### an Insane founding (0.7.14) (lines 8175-10245)

| line | len | member | says |
|---:|---:|---|---|
| 8189 | 10 | `static void borrowForTheVillage(Game g)` | THE PLAYER OF AN INSANE CITY BORROWS FIRST: the build screen's twenty-year bond, sized to the village's invoice at a new city's prices (Founding.whatItBuys()), before it places a house - the treasury holds nothing and... |
| 8207 | 13 | `static boolean buildOnTheFundingPage(Game g, String name, int quantity)` | ...AND BUILDS THE REST OF IT THE SAME WAY: a stage the treasury is short of is borrowed for on the funding page's bond, sized to the gap (Game.buildFundingGap()), and placed - the page a player is shown, where the adv... |
| 8227 | 1773 | `public static void main(String[] args) throws Exception` |  |
| 10007 | 4 | `static String landmassesLine(LandManager ground)` | The report's line for the city's ground by landmass (ET5), printed after ITS GROUND AT THE END: "  ITS LANDMASSES AT THE END: Home 177.7 km2, Island 2 3.1 km2 (not linked); terminals off home 0" (LandmassView.reportLi... |
| 10018 | 20 | `static void keepCity(Game g, Path root, Path keep)` | The run's last city saved as slot 10 and copied into keep/data/saves (FR7, 2026-10-18), for FR7's headless renders of a played city's map (FR7's render tool, beside its notes in docs/queue/FR7/). |
| 10051 | 5 | `static String shortTag(String key)` | A sector's name in three or four characters, for the checkpoint line. |
| 10058 | 11 | `static String tagAt(String key, int extra)` | shortTag()'s rule with the first word `extra` letters longer: the initials of a name of several words, the first three letters (and `extra` more) of one. |
| 10078 | 4 | `static String cut(String key, int letters)` | A company's name cut to `letters` characters for a trace line (0.7.136, batch FX1): the whole of a shorter one - "Oil", which the bank trace's substring(0, 4) threw on - and, where two of Equity.COMPANIES (the sectors... |
| 10088 | 19 | `static Map<String, String> distinctCuts(String[] keys, java.util.function.BiFunction<String, Integer, String> cut)` | Each key's cut, `cut.apply(key, extra)`, its `extra` raised a step at a time for every key whose cut another shares, until no two are alike - or the cuts stop growing, after a key's whole length (0.7.136). |
| 10119 | 17 | `static String creditEra(Game g)` | The business economy at a checkpoint, on one line: per sector its cash, write-downs and months of ban left, then hunger and the shelf. |
| 10145 | 33 | `static String bankEra(Game g)` | The bank as a business at a checkpoint, on one line (0.7.7): its price build-up at the dial - funds-transfer price, running costs, expected loss and capital charge, adding to prime - then what it paid savers and what ... |
| 10180 | 7 | `static double depositBeta()` | The run's deposit rate regressed on the dial: the share of a move in the policy rate savers saw, over every month. |
| 10188 | 57 | `static String era(Game g, String label)` |  |

### THE DOOR FOR ui.UiProbe (UP1, 2026-10-23) (lines 10246-11917)

| line | len | member | says |
|---:|---:|---|---|
| 10274 | 3 | `public static Game probeCity(GameFiles files, String earthSpot)` | For ui.UiProbe: the city main() founds - Danzik on the flag's preset, or the real Earth round {@code earthSpot} when it is not null - with the first builds and six months played, on {@code files}. |
| 10283 | 3 | `public static Game probeTodayCity(GameFiles files, String earthSpot)` | ...today's city, whatever -Dplaytest.founded says (R1g): for the harnesses whose subject is today's city, every discovery known at the founding and its equipment fitted, or a moment written on today's played path (Kep... |
| 10287 | 34 | `private static Game probeFounded(GameFiles files, Founding city)` |  |
| 10327 | 27 | `public static void probePlay(Game g, int toMonth)` | For ui.UiProbe: the playtest's loop (long skips, the advisor's looks and moves) played on {@code g} until it reaches {@code toMonth}; each month is timed for probeMonthMs(). |
| 10356 | 8 | `public static double probeMonthMs(int from, int to)` | For ui.UiProbe: the mean model month, in milliseconds, over the months from (inclusive) to (exclusive) that probePlay() has timed; NaN when none. |
| 10365 | 8 | `private static void probeRun(Game g, int months)` |  |
| 10374 | 7 | `static String money(double v)` |  |
| 10391 | 9 | `static void cleanUp(Path root)` | Deletes a scratch tree, as far as it can, and never throws. |
| 10416 | 1501 | **type** `static final class MoneyFixtures` | Money is conserved: every dollar that leaves a pool arrives in another, or crosses the city's boundary in a way the audit can name. |
| 10420 | 4 | `static void assertTrue(String label, boolean ok)` _(in LongPlaytest.MoneyFixtures)_ |  |
| 10425 | 5 | `static void quietly(Runnable work)` _(in LongPlaytest.MoneyFixtures)_ |  |
| 10431 | 6 | `static BuildingsTemplate t(Game g, String name)` _(in LongPlaytest.MoneyFixtures)_ |  |
| 10448 | 13 | **type** `static final class HouseholdsRun` _(in LongPlaytest.MoneyFixtures)_ | The households' identity (HL1) over one play(): the months struck, the worst, the ones that did not close, and how often each own line fired. |
| 10480 | 51 | `static void routedMonth(Game g, HouseholdsRun run)` _(in LongPlaytest.MoneyFixtures)_ | HL2 (REV-HL2, P2): the month's bills nobody paid as each seller took its share back (Game.routeUnpaid()), against the whole the settlement found (HouseholdBalance.getUnpaidSales()). |
| 10533 | 3 | `static boolean householdsClose(MoneyAudit.Households h)` _(in LongPlaytest.MoneyFixtures)_ | The households' identity closes by the test the pools' does (LongPlaytest.audit()): a cent, or a part in ten million of what moved. |
| 10538 | 3 | `static boolean closes(double residual, MoneyAudit.Households h)` _(in LongPlaytest.MoneyFixtures)_ | The same test for a residual that is not the households' own: `residual` read against what the month moved, a cent or a part in ten million. |
| 10549 | 34 | **type** `static final class OldMetalTransit` _(in LongPlaytest.MoneyFixtures)_ | HL1's old-metal fixtures, press by press: what a yard's pending ledger holds of the households' old metal at the press's end (MoneyAudit.oldMetalInTransit(): in their savings, not yet out of the pools) and how the hou... |
| 10559 | 4 | `OldMetalTransit(Game city)` _(in LongPlaytest.MoneyFixtures.OldMetalTransit)_ | Read once the yard is built and before the first press: the amount in transit then is the first press's opening figure. |
| 10565 | 12 | `void pressed()` _(in LongPlaytest.MoneyFixtures.OldMetalTransit)_ | Read at the end of every press. |
| 10579 | 3 | `double residualWithoutCarrier()` _(in LongPlaytest.MoneyFixtures.OldMetalTransit)_ | The residual of the press the amount moved most in, had the carrier not been counted. |
| 10585 | 35 | `static MoneyAudit.Result play(String label, Game g, int months, boolean verbose)` _(in LongPlaytest.MoneyFixtures)_ | Runs `months` and returns the worst relative residual seen, printing the worst month. |
| 10622 | 27 | `static Game upkeepCity(GameFiles files, boolean office)` _(in LongPlaytest.MoneyFixtures)_ | HL1's fixture: a played city with care, schools, police, a bus network and three bank branches (the bank's charter is exempt from its operating cost) put up for the last month and held, and Contact Centres if `office`. |
| 10656 | 26 | `static Game foundingCity(GameFiles files)` _(in LongPlaytest.MoneyFixtures)_ | HL1's bond fixture: section 1's founding city rebuilt (the build list the first play() of this file starts from) and played 120 months, the town whose sectors have issued bonds the households hold, and whose household... |
| 10684 | 4 | `static double upkeepBills(Game c)` _(in LongPlaytest.MoneyFixtures)_ | The five upkeeps the treasury paid and the bank's operating cost, each off the getter the audit reads (Game.buyUpkeep()). |
| 10689 | 924 | `static void run(String[] args)` _(in LongPlaytest.MoneyFixtures)_ |  |
| 11623 | 90 | **type** `static final class CausedMonth` _(in LongPlaytest.MoneyFixtures)_ | HL2 (item 6): a caused month, read press by press. |
| 11628 | 7 | **type** `record Watch(String name, String line, double over)` _(in LongPlaytest.MoneyFixtures.CausedMonth)_ | A line waited for: `line` in the pools' audit over `over`, noted under `name` (a line watched twice, over two marks, has two names). |
| 11630 | 1 | `static Watch fires(String line)` _(in LongPlaytest.MoneyFixtures.CausedMonth.Watch)_ | The line struck at all: over a cent. |
| 11633 | 1 | `static Watch nextPress(String name, String line)` _(in LongPlaytest.MoneyFixtures.CausedMonth.Watch)_ | The line read in the very next press, whatever it stands at (a mark under any figure): the month after a lever is put back, held to both identities. |
| 11637 | 1 | **type** `record Fired(int press, double figure, MoneyAudit.Households households, MoneyAudit.Result pools)` _(in LongPlaytest.MoneyFixtures.CausedMonth)_ | The press a watch was first over its mark in: which press of the section, its figure, and the two audits that month. |
| 11645 | 3 | `CausedMonth(Game city)` _(in LongPlaytest.MoneyFixtures.CausedMonth)_ |  |
| 11650 | 3 | `static boolean poolsClose(MoneyAudit.Result r)` _(in LongPlaytest.MoneyFixtures.CausedMonth)_ | The pools' identity closes by the test LongPlaytest.audit() judges a month by: a cent, or a part in ten million of what moved; a month never struck does not close. |
| 11655 | 4 | `double figureOf(String name)` _(in LongPlaytest.MoneyFixtures.CausedMonth)_ | What a watch's line stood at the press it fired in, or NaN where it has not (so a mark set over it is never passed). |
| 11664 | 3 | `boolean press(Watch...watches)` _(in LongPlaytest.MoneyFixtures.CausedMonth)_ | Presses one month at a time, at most BOUND presses, until every one of `watches` has fired; each press is read, the ones before the lines fired and the ones after. |
| 11669 | 23 | `boolean press(Runnable lever, Watch...watches)` _(in LongPlaytest.MoneyFixtures.CausedMonth)_ | ...with `lever` pulled again before every press after the first (a hand order that stands for its month, offered until it is taken). |
| 11694 | 18 | `void finish(String what)` _(in LongPlaytest.MoneyFixtures.CausedMonth)_ | The mechanism's one line in the log, as section 16 prints its own, and its assertions: each line fired within the bound and its month closed, and every month pressed closed both identities. |
| 11725 | 150 | `static void causedMonths()` _(in LongPlaytest.MoneyFixtures)_ | HL2 (item 6), the lines no measured city exercised, all eight mechanisms: the schools' fees and payroll, the research payroll, the student grants and loans, the food assistance, the fuel duty, the city's buyback of it... |
| 11877 | 5 | `static void sellTermPaper(Game city)` _(in LongPlaytest.MoneyFixtures)_ | The treasury sells a twenty-year bond the households bid for: HoldersCheck's size, a fifth of what they could pay (the bid itself is the model's rule). |
| 11884 | 7 | `static Debt heldByHouseholds(DebtManager ledger)` _(in LongPlaytest.MoneyFixtures)_ | The piece of the city's term paper the households hold most of, or null where they hold none. |
| 11899 | 17 | `static void ownLinesEach()` _(in LongPlaytest.MoneyFixtures)_ | REV-HL2 (P2): LongPlaytest.ownIsNought() held the own lines' signed sum, so an income handed to a row with nobody to settle (- UnsettledIncome) and the same rent charged to nobody (+ UnsettledRent) cancel in it, as HL... |

