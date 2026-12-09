# LongPlaytest.java - 11,174 lines · 245 methods · 174 constants · harnesses

`ham/citybuildersim/LongPlaytest.java` - generated 2026-12-09 by CodeMap; line numbers are as of that run.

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

**Uses:** [Game](Game.md) (200), [MoneyAudit](MoneyAudit.md) (120), [BuildAdvice](BuildAdvice.md) (62), [CityMap](CityMap.md) (54), [Good](Good.md) (51), [Sector](Sector.md) (46), [Sectors](Sectors.md) (41), [BusinessDebtManager](BusinessDebtManager.md) (39), [Equity](Equity.md) (39), [BuildingsTemplate](BuildingsTemplate.md) (38), [Ports](Ports.md) (30), [Exchange](Exchange.md) (30), [Founding](Founding.md) (25), [CareType](CareType.md) (23), [GameFiles](GameFiles.md) (23), [Bank](Bank.md) (22), [LandManager](LandManager.md) (20), [PriceLevel](PriceLevel.md) (18), [TreasuryFund](TreasuryFund.md) (15), [AgeBand](AgeBand.md) (14), [WageBand](WageBand.md) (14), [LandParcel](LandParcel.md) (14), [SpreadPlanner](SpreadPlanner.md) (14), [BuildingManager](BuildingManager.md) (13), [Crime](Crime.md) (13), [DebtManager](DebtManager.md) (13), [DistrictPlan](DistrictPlan.md) (12), [TaxPolicy](TaxPolicy.md) (12), [OldMetal](OldMetal.md) (12), [CityNeeds](CityNeeds.md) (11)... and 98 more

**Used by (118):** [AlertsCheck](AlertsCheck.md), [AuctionCheck](AuctionCheck.md), [AutoBuildCheck](AutoBuildCheck.md), [BankRulesCheck](BankRulesCheck.md), [BondCheck](BondCheck.md), [BondPremiumCheck](BondPremiumCheck.md), [BooksPanelCheck](BooksPanelCheck.md), [BuildAdviceCheck](BuildAdviceCheck.md), [BuildingStackCheck](BuildingStackCheck.md), [BusinessServicesCheck](BusinessServicesCheck.md), [CapitalGainsCheck](CapitalGainsCheck.md), [CarCheck](CarCheck.md), [CardCheck](CardCheck.md), [CausesOfDeathCheck](CausesOfDeathCheck.md), [CentralBankCheck](CentralBankCheck.md), [CentralBankStatementCheck](CentralBankStatementCheck.md), [ChainPictureCheck](ChainPictureCheck.md), [ChainViewCheck](ChainViewCheck.md), [ChildcareCheck](ChildcareCheck.md), [ClockCheck](ClockCheck.md), [ConsoleBench](ConsoleBench.md), [ConstructionPageCheck](ConstructionPageCheck.md), [CopperRefiningCheck](CopperRefiningCheck.md), [CreditCheck](CreditCheck.md), [CreditCrunchCheck](CreditCrunchCheck.md), [DenominationCheck](DenominationCheck.md), [DeterminismCheck](DeterminismCheck.md), [DrawnEdgeCheck](DrawnEdgeCheck.md), [ER1Check](ER1Check.md), [EarthFoundingCheck](EarthFoundingCheck.md), [EducationCheck](EducationCheck.md), [ExchangeRateCheck](ExchangeRateCheck.md), [FarmlandReserveCheck](FarmlandReserveCheck.md), [FinancesPanelCheck](FinancesPanelCheck.md), [FollowBench](FollowBench.md), [FoodProcessingCheck](FoodProcessingCheck.md), [ForeignDebtCheck](ForeignDebtCheck.md), [FoundingSchoolsCheck](FoundingSchoolsCheck.md), [FrameCheck](FrameCheck.md), [GdpCheck](GdpCheck.md), [GovernmentPlayerCheck](GovernmentPlayerCheck.md), [GovernmentViewCheck](GovernmentViewCheck.md), [GroceryCheck](GroceryCheck.md), [GroundSkipCheck](GroundSkipCheck.md), [HarbourRenders](HarbourRenders.md), [HeldQuotesCheck](HeldQuotesCheck.md), [HomePowerCheck](HomePowerCheck.md), [HomeRailCheck](HomeRailCheck.md), [HouseholdFlowCheck](HouseholdFlowCheck.md), [HouseholdStageCheck](HouseholdStageCheck.md), [HousingChoiceCheck](HousingChoiceCheck.md), [HousingDoorCheck](HousingDoorCheck.md), [HousingMarketCheck](HousingMarketCheck.md), [IndustryRingCheck](IndustryRingCheck.md), [IndustryViewCheck](IndustryViewCheck.md), [InvestCheck](InvestCheck.md), [IslandLinkCheck](IslandLinkCheck.md), [IssueCapCheck](IssueCapCheck.md), [KeptCheck](KeptCheck.md), [KeptPaperFixture](KeptPaperFixture.md), [LandCheck](LandCheck.md), [LandClassRenders](LandClassRenders.md), [LandmassCheck](LandmassCheck.md), [LuxuryRetailCheck](LuxuryRetailCheck.md), [MapCheck](MapCheck.md), [MapHooksCheck](MapHooksCheck.md), [MonetaryCheck](MonetaryCheck.md), [MoneyPagesCheck](MoneyPagesCheck.md), [MoneyWordsCheck](MoneyWordsCheck.md), [MortgageCheck](MortgageCheck.md), [NeedsBarCheck](NeedsBarCheck.md), [OilCheck](OilCheck.md), [OilViewCheck](OilViewCheck.md), [OrderDoorCheck](OrderDoorCheck.md), [OrderSearchCheck](OrderSearchCheck.md), [OwnerCheck](OwnerCheck.md), [PagePictures](PagePictures.md), [PanelPagesCheck](PanelPagesCheck.md), [ParkingCheck](ParkingCheck.md), [PartnersCheck](PartnersCheck.md), [PlanCheck](PlanCheck.md), [PolicyPagesCheck](PolicyPagesCheck.md), [PolicyPreviewCheck](PolicyPreviewCheck.md), [PortCheck](PortCheck.md), [PriceLevelCheck](PriceLevelCheck.md), [PromisesFlowCheck](PromisesFlowCheck.md), [PublicLicenceCheck](PublicLicenceCheck.md), [RankingsCheck](RankingsCheck.md), [RefineryViewCheck](RefineryViewCheck.md), [ReloadCheck](ReloadCheck.md), [ReplayCheck](ReplayCheck.md), [ReplayMoveProbe](ReplayMoveProbe.md), [ResearchCheck](ResearchCheck.md), [RestaurantsCheck](RestaurantsCheck.md), [RoadCheck](RoadCheck.md), [RunRenders](RunRenders.md), [SankeyCheck](SankeyCheck.md), [SankeyPaneSections](SankeyPaneSections.md), [SaveFileCheck](SaveFileCheck.md), [SaveSlotCheck](SaveSlotCheck.md), [ScaleCheck](ScaleCheck.md), [SectorFlowCheck](SectorFlowCheck.md), [SectorPictureCheck](SectorPictureCheck.md), [SectorStatementCheck](SectorStatementCheck.md), [SectorsViewCheck](SectorsViewCheck.md), [ShadowBasket](ShadowBasket.md), [ShortSellingCheck](ShortSellingCheck.md), [SicknessCheck](SicknessCheck.md), [SlopeCheck](SlopeCheck.md), [SlopeRenders](SlopeRenders.md), [SubstationCheck](SubstationCheck.md), [UiProbe](UiProbe.md), [UiSteadyCheck](UiSteadyCheck.md), [Village1900Check](Village1900Check.md), [WellCheck](WellCheck.md), [WorldMarketCheck](WorldMarketCheck.md), [ZoningCheck](ZoningCheck.md), [ZoningViewCheck](ZoningViewCheck.md)

## Sections

| line | section |
|---:|---|
| 56 | FINDINGS |
| 75 | · `worst` MEANT `first`, AND THE PRINTOUT SAID SO (2026-09-09). |
| 117 | THE AUDIT |
| 188 | · A mechanic that is not counted over a real run is a mechanic nobody |
| 419 | RETIREMENT'S POSTS OVER A YEAR (RT3) |
| 1324 | · THE CONSERVATION LAWS, ON EVERY MONTH OF THE RUN (GT1, 2026-11-02) |
| 1391 | THE HOUSEHOLDS' OWN LINES, OVER THE RUN (HL1, 2026-11-11) |
| 1693 | THE PARTNERS' MONTH AND THE ACCOUNTS', AND THE INVESTORS' COUNT OF MATERIALS, ON EVERY MONTH OF THE RUN (TPF1 and MTI... |
| 1826 | THE WINDOW'S SETTLES, WATCHED (WM1, 2026-11-29) |
| 2195 | · · AND NOTHING MOVED AFTER THE AUDIT STRUCK. |
| 2894 | THE ADVISOR |
| 2912 | WHO IS PLAYING (2026-09-17) |
| 2977 | THE CITY'S ESSENTIAL WORKS (AW1, 2026-11-12) |
| 3081 | THE RATE, HELD (2026-09-21) - the measurement 7.0 turns green |
| 3120 | THE FOUNDING, AS A CHOICE (0.7.10) |
| 3165 | THE WORLD BEYOND THE CITY (WN1; spec-nations 7.3) |
| 3185 | ON THE REAL EARTH (0.7.121, batch E4; the project's spec-earth.md 8) |
| 3274 | THE TRACE, BESIDE THE REPORT (0.7.10) |
| 3693 | THE CITY'S FUND AND THE BANK'S RESCUE, STATED (0.7.14) |
| 3734 | WAGES AGAINST THE INDEX (2026-09-21) |
| 3758 | THE CITY'S OWN PAPER, FOR THE ENSEMBLE (2026-09-21) |
| 3777 | THE HOLDINGS DIAL, HELD (0.7.1) |
| 3794 | THE CEILING, SET (0.7.2) |
| 3809 | THE TARGET, SET (0.7.4) |
| 4193 | · THE TWO THINGS THAT ARE NOT PURCHASES, done first and for free. |
| 4248 | · AND EVERYTHING THAT IS A PURCHASE. |
| 4632 | · AND THE BEST OF THEM WINS. |
| 4866 | THE PORTS (0.7.86, batch O9; docs/studies/spec-oil.md 5's O9 row) |
| 5265 | THE GROUND, WATCHED ACROSS A SKIP (LP-G1, 2026-11-23) |
| 7024 | RUNNING MONTHS |
| 7347 | SAVE / RELOAD, MID-RUN |
| 7659 | (untitled) |
| 7667 | · what the accounts added back (0.7.136, batch FX1) |
| 7692 | · the city's fund and the bank's rescue (0.7.14) |
| 7793 | · the fund's cost basis (0.7.39) |
| 7841 | · an Insane founding (0.7.14) |
| 7957 | · · founding: a few months at a time, by hand |
| 8054 | · · then the real rhythm |
| 8191 | · · the report |
| 8312 | · · BUSINESS SERVICES - and the point of printing it is the MECHANISM, |
| 9909 | THE DOOR FOR ui.UiProbe (UP1, 2026-10-23) |
| 10276 | · 1. a city that prospers |
| 10321 | · AND A BUS, WHICH IS THE WHOLE REASON THIS LINE EXISTS (2026-09-16). |
| 10386 | · AND LAND PAID FOR OUT OF THE VAULT (0.7.6). |
| 10415 | · 2. a city under stress |
| 10478 | · AND NOTHING MOVES AFTER THE AUDIT HAS STRUCK. |
| 10527 | · 4. AND A WORKS THAT MAKES ITS OWN POWER AND BUYS ITS CONSUMABLES |
| 10582 | · OLD STEEL (0.7.123, batch I4; OldMetal): a Scrap Yard buys the |
| 10658 | · OLD COPPER (0.7.133, batch I8; OldMetal.copper(), the spec's 2.9): |
| 10721 | · THE CITY'S PAPER ON ITS BOOKS (CD3, spec-city-debt.md section 5; |
| 10836 | · 12. the services' upkeep is bought of Business Services |
| 10930 | · 13. the households' books close |
| 10963 | · 14. a cent that vanishes from a household is seen |
| 10990 | · 15. a bond's face that no cell holds is named |
| 11109 | · 16. what comes off the payslips is in transit a press |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 51 | `LongPlaytest.TARGET_MONTHS` | `Integer.getInteger("playtest.months", 2400)` | The run's length: 2,400 months at the gate, 4,000 nightly (GT1, 2026-11-02: what 2026-11-01 found showed between months 1,100 and 1,800), or -Dplaytest.months=N for a look at one mechanic (a trace of its own, not the ... |
| 54 | `LongPlaytest.INDUSTRIAL_TUITION_GRANT` | `0.5` | The industrial city's students' grant, a share of the course's tuition: half, under TaxPolicy's TUITION_SHARE ceiling. |
| 64 | `LongPlaytest.findings` | `new LinkedHashMap<>()` |  |
| 170 | `LongPlaytest.illnessDeathsByBand` | `new double [ AgeBand.values().length ]` | The long sick (2026-09-11): who died of staying sick, by band, and the most ever ill past two months. |
| 172 | `LongPlaytest.deathsByBandRun` | `new double [ AgeBand.values().length ]` | Everyone who died, by band, and the orphans and the unhoused among them (2026-09-11). |
| 237 | `LongPlaytest.portBilledMonths` | `new int [ Ports.Cargo.values().length ]` | THE PORTS DIVISION OVER THE RUN (FR3, docs/queue/FR3.md 6 item 10): by kind of cargo, the months the division billed handling, the tonnes it handled and the last quote it struck; the handling billed and the port dues ... |
| 238 | `LongPlaytest.portTonnesRun` | `new double [ Ports.Cargo.values().length ]` |  |
| 239 | `LongPlaytest.portLastQuote` | `new double [ Ports.Cargo.values().length ]` |  |
| 263 | `LongPlaytest.BY_YEAR` | `{ "Gravel Road", "Paved Road", "Elevated Highway", "Rail Depot", "Rail Termin...` | THE ROADS AND THE RAILS BY YEAR (FR7, 2026-10-18; its brief's 5: "count in a real run how many highways, paved and gravel roads a long playtest builds, and in which years; the same for the rail rungs"): for each of th... |
| 266 | `LongPlaytest.byYearFirst` | `new int [ BY_YEAR.length ]` | ...the first month each stood, 0 for never. |
| 268 | `LongPlaytest.byYearAt` | `new long [ BY_YEAR.length ] [ 3 ]` | ...and how many stood at months 1,000, 2,000 and 3,000. |
| 273 | `LongPlaytest.FAR_FROM_PARITY` | `2.0` | How far from parity, as a multiple of it, a weak currency has to be to count as far from it. |
| 289 | `LongPlaytest.dialPath` | `new java.util.ArrayList<>()` | Every month's policy rate, for the dial's min, median and max over the run. |
| 291 | `LongPlaytest.inflationPath` | `new java.util.ArrayList<>()` | Every month's inflation reading, once the index has a year to read, for its median. |
| 300 | `LongPlaytest.spendPath` | `new java.util.ArrayList<>()` | Every month's spend factor (0.7.3): the share of their spending above subsistence the households planned at, on the month's real deposit rate - HouseholdBalance.getSpendFactor() after the month. |
| 318 | `LongPlaytest.bankNii` | `new double [ 12 ], bankFees = new double [ 12 ], bankOther = new double [ 12 ...` | THE BANK AS A BUSINESS (0.7.7): a trailing year of its statement, for the checkpoint line that prints its price build-up beside its margin, its cost ratio, its fee share and its return on equity - and the run's deposi... |
| 335 | `LongPlaytest.bankYears` | `new java.util.ArrayList<>()` | THE BANK'S CAPITAL, YEAR BY YEAR (0.7.8): its capital ratio and its own target averaged over each year, its return on the equity it opened the year with, its provisions over the loans it made (the businesses' and the ... |
| 358 | `LongPlaytest.watchSpell` | `new java.util.HashMap<>()` |  |
| 371 | `LongPlaytest.refusedOnPrice` | `new java.util.TreeMap<>()` |  |
| 381 | `LongPlaytest.houseReasons` | `new java.util.TreeMap<>()` |  |
| 416 | `LongPlaytest.salvageSpareBySector` | `new java.util.TreeMap<>()` | ...the spare-capacity rule's by the seller (RT1: how often a farm or a food plant retires in a real run, which until RT1 no city at the founding's level did). |
| 499 | `LongPlaytest.openedByStance` | `new java.util.TreeMap<>()` |  |
| 654 | `LongPlaytest.deskOverEquity` | `new java.util.ArrayList<>()` |  |
| 666 | `LongPlaytest.sharePriceOverFair` | `new java.util.ArrayList<>()` | 0.7.12 ROUND 2: the shares on the book, the dividends, and the default point - month by month, for the report's round-2 lines. |
| 670 | `LongPlaytest.refusedAtLineBySector` | `new java.util.LinkedHashMap<>()` |  |
| 705 | `LongPlaytest.deskBookAtFair` | `new java.util.ArrayList<>(), deskLargestPosition = new java.util.ArrayList<>()` |  |
| 785 | `LongPlaytest.companyTillsRun` | `new java.util.ArrayList<>()` | ---- 0.7.12 round 4: the companies' cash, the desk's excess, and can't pay means default ---- |
| 796 | `LongPlaytest.interimSeen` | `new java.util.IdentityHashMap<>()` |  |
| 797 | `LongPlaytest.interimLost` | `java.util.Collections.newSetFromMap(new java.util.IdentityHashMap<>())` |  |
| 798 | `LongPlaytest.cannotPayBySector` | `new java.util.TreeMap<>()` |  |
| 799 | `LongPlaytest.cannotPayForgivenBySector` | `new java.util.TreeMap<>()` |  |
| 800 | `LongPlaytest.cannotPayByReason` | `new java.util.EnumMap<>(BusinessDebtManager.ShortReason.class)` |  |
| 801 | `LongPlaytest.cannotPayForgivenByReason` | `new java.util.EnumMap<>(BusinessDebtManager.ShortReason.class)` |  |
| 802 | `LongPlaytest.cannotPaySpell` | `new java.util.HashMap<>()` |  |
| 805 | `LongPlaytest.cannotPaySpellBanned` | `new java.util.HashMap<>()` |  |
| 808 | `LongPlaytest.limitedBySector` | `new java.util.TreeMap<>()` | ---- round 6: buy only what it can pay for ---- |
| 809 | `LongPlaytest.forgoneBySector` | `new java.util.TreeMap<>()` | stock, inputs, fleet |
| 810 | `LongPlaytest.shelfShortBySector` | `new java.util.TreeMap<>()` | stock, inputs, fleet |
| 811 | `LongPlaytest.limitedLastMonth` | `new java.util.HashSet<>()` | all, after a cut |
| 814 | `LongPlaytest.defaultsOnStockBySector` | `new java.util.TreeMap<>()` |  |
| 815 | `LongPlaytest.defaultsAfterCutBySector` | `new java.util.TreeMap<>()` |  |
| 816 | `LongPlaytest.luxuryLeverage` | `new java.util.ArrayList<>()` |  |
| 817 | `LongPlaytest.RETAILERS` | `java.util.Set.of("Retail", "Restaurants", "Luxury Retail")` |  |
| 880 | `LongPlaytest.wageSpell` | `new java.util.HashMap<>()` | ---- round 7: a sector paying out more in wages than it takes in, on interim loans; a new sector's first year ---- |
| 881 | `LongPlaytest.wageSpells` | `new java.util.TreeMap<>()` | spells of a year or more, longest, its start |
| 882 | `LongPlaytest.firstPlant` | `new java.util.TreeMap<>()` | spells of a year or more, longest, its start |
| 883 | `LongPlaytest.bannedFirstYear` | `new java.util.TreeMap<>()` |  |
| 885 | `LongPlaytest.firstBillDefault` | `new java.util.TreeMap<>()` | ---- round 8: a cash-flow default on a new sector's first bill: {the month, 1 if it was lent in the interim} ---- |
| 889 | `LongPlaytest.lastProject` | `new java.util.HashMap<>()` | ...a ceiling default in the month after the sector bought plant with a loan; and a shell: a sector holding no plant, nothing built and nothing on site, that owes something - its defaults, what they left unpaid and wha... |
| 891 | `LongPlaytest.shellDefaults` | `new java.util.TreeMap<>()` |  |
| 892 | `LongPlaytest.shellSpell` | `new java.util.HashMap<>()` |  |
| 1044 | `LongPlaytest.MARKET_MONTHS` | `{ 600, 1200, 2400 }` | The months the MARKET line prints: EM1's before-and-after (its brief), and the run's last. |
| 1047 | `LongPlaytest.marketCum` | `new java.util.HashMap<>()` |  |
| 1093 | `LongPlaytest.BUBBLE_RATIO` | `10` | A share's last trade this many times its best bid, or its quote this many times its fair value, is a bubble month. |
| 1283 | `LongPlaytest.OLD_DIAL_STOP` | `.25` | The dial's stop before 0.7.2, for counting the months the uncapped dial spends past it. |
| 1357 | `LongPlaytest.HOMES_POWER_SHARE_LOW` | `0.01` | The floor of the band the median modern year's homes' power must land in, as a share of the households' spending (PW8, the orchestrator's call (C), 2026-12-08, 13:56 and 17:30: the median year, the typical home, is wh... |
| 1365 | `LongPlaytest.HOMES_POWER_SHARE_HIGH` | `0.04` | The ceiling of that band, the real one: the CEX puts electricity at 2.3% of a consumer unit's spending (BLS, Consumer Expenditures in 2023: $1,754 of $77,280). |
| 1373 | `LongPlaytest.HOMES_POWER_SHARE_CEILING` | `0.08714` | The hard ceiling no single modern year may pass: the highest national average electricity share of households' consumption Eurostat records, Bulgaria's 87.14 per mille in 2004 (HICP item weights, prc_hicp_inw, CP0451 ... |
| 1375 | `LongPlaytest.HOMES_POWER_FROM` | `1999, HOMES_POWER_TO = 2024` | The modern years the band is asserted in, the first and the last (the span the orchestrator named, 1999-2024). |
| 1377 | `LongPlaytest.REAL_HOME_KWH_MONTH` | `899` | A real home's draw, kWh a month: a US residential customer's 10,791 kWh in 2022, 899 a month (EIA). |
| 1383 | `LongPlaytest.homesPowerByYear` | `new java.util.TreeMap<>()` | PW8: by calendar year, the households' homes' power, their spending, the months played of the year, and what the share is made of (homesPowerShare()): the kWh billed, the households (a month's count, summed), the mont... |
| 1385 | `LongPlaytest.homesPricedAt` | `new java.util.TreeMap<>()` | PW8: by calendar year, the months each plant was the dearest that ran, the plant a home's kWh was priced at (homesPowerShare()). |
| 1421 | `LongPlaytest.OWN_BOUND_UNFIRED` | `1e-7` | The part in ten million the identity itself allows (audit()'s 1e-7 of what moved), the bound of a line that fired in neither run it was set from. |
| 1423 | `LongPlaytest.OWN_BOUND_UNFUNDED` | `9e-3` | Unfunded: a mean monthly share of 6.18e-3 of what moved in the gate's run of the 1900 city (2,400 months on 0.9.239's code on the gate box, 5.24e-3 on the laptop, 4.49e-3 on 0.9.235's; 4.07e-3 in the nightly's 4,000 o... |
| 1425 | `LongPlaytest.OWN_BOUND_UNSETTLED_INCOME` | `OWN_BOUND_UNFIRED` | UnsettledIncome: fired in neither run (RES3), so held to OWN_BOUND_UNFIRED: a mean monthly share of 3.6e-17 of what moved in the gate's run of the 1900 city (2,400 months; 3.4e-17 in the nightly's 4,000). |
| 1427 | `LongPlaytest.OWN_BOUND_UNSETTLED_RENT` | `OWN_BOUND_UNFIRED` | UnsettledRent: fired in neither run (RES3), so held to OWN_BOUND_UNFIRED: nought of what moved in the gate's run of the 1900 city (2,400 months) and in the nightly's 4,000. |
| 1429 | `LongPlaytest.OWN_BOUND_UNSETTLED_FEES` | `OWN_BOUND_UNFIRED` | UnsettledFees: fired in neither run (RES3), so held to OWN_BOUND_UNFIRED: a mean monthly share of 4.9e-18 of what moved in the gate's run of the 1900 city (2,400 months; 5.2e-18 in the nightly's 4,000). |
| 1431 | `LongPlaytest.OWN_BOUND_UNSETTLED_SHOPPING` | `7e-5` | UnsettledShopping: a mean monthly share of 2.18e-5 of what moved in the gate's run of the 1900 city (2,400 months on 0.9.239's code on the laptop, 2.08e-5 on the gate box, 1.75e-5 on 0.9.235's; 1.08e-5 in the nightly'... |
| 1433 | `LongPlaytest.OWN_BOUND_CENSUS_STRANDED` | `OWN_BOUND_UNFIRED` | CensusStranded: fired in neither run, so held to OWN_BOUND_UNFIRED: nought of what moved in the gate's run of the 1900 city (2,400 months) and in the nightly's 4,000. |
| 1435 | `LongPlaytest.OWN_BOUND_CENSUS_CREATED` | `7e-8` | CensusCreated: fired in neither run (nought of what moved in the gate's run of the 1900 city, 2,400 months, and in the nightly's 4,000); its bound was already below OWN_BOUND_UNFIRED and is kept. |
| 1437 | `LongPlaytest.OWN_BOUND_BOND_FACE_ORPHANED` | `OWN_BOUND_UNFIRED` | BondFaceOrphaned: fired in neither run (no month over a cent in the gate's 2,400 months of the 1900 city or the nightly's 4,000; the mean monthly share 4.0e-17 and 4.3e-17), so held to OWN_BOUND_UNFIRED. |
| 1439 | `LongPlaytest.OWN_BOUND_PUBLIC_WAGES_RESTRUCK` | `4e-4` | PublicWagesRestruck: a mean monthly share of 1.22e-4 of what moved in the gate's run of the 1900 city (2,400 months on 0.9.235's code, 8.01e-5 on 0.9.239's; 7.63e-5 in the nightly's 4,000), three times the larger roun... |
| 1441 | `LongPlaytest.OWN_BOUNDS` | `{ OWN_BOUND_UNFUNDED, OWN_BOUND_UNSETTLED_INCOME, OWN_BOUND_UNSETTLED_RENT, O...` | The nine bounds on the mean monthly share, in the order of MoneyAudit.OWN_LINES. |
| 1451 | `LongPlaytest.ownNet` | `new double [ MoneyAudit.OWN_LINES.length ], ownAbs = new double [ MoneyAudit....` | Per own line, in MoneyAudit.OWN_LINES' order: the net sum as it enters own, the sum of absolute amounts, the sum over the months of the month's absolute amount over what moved that month (ownShare; over the months str... |
| 1453 | `LongPlaytest.ownFired` | `new int [ MoneyAudit.OWN_LINES.length ], ownLargestMonth = new int [ MoneyAud...` |  |
| 1517 | `LongPlaytest.HOMES_POWER_MEDIAN_OUTSIDE` | `"the median modern year's homes' power is outside its band of the households'...` | The finding when the median modern year's homes' power is outside HOMES_POWER_SHARE_LOW to HOMES_POWER_SHARE_HIGH. |
| 1519 | `LongPlaytest.HOMES_POWER_OVER_CEILING` | `"a modern year's homes' power is over the highest national share of the house...` | The finding for each modern year whose homes' power is over HOMES_POWER_SHARE_CEILING. |
| 1598 | `LongPlaytest.FOOD_BROKEN` | `"food was not conserved"` |  |
| 1599 | `LongPlaytest.POWER_BROKEN` | `"the utility's electricity revenue is not what the sectors and the households...` |  |
| 1600 | `LongPlaytest.WATER_BROKEN` | `"the water utility's revenue is not what the sectors were charged"` |  |
| 1707 | `LongPlaytest.YOUNG_TOWN_MONTHS` | `240` | The young town's months (TPF1): months 1 to this one. |
| 1709 | `LongPlaytest.BIG_CITY_MONTHS` | `400` | The big city's months (TPF1): this many, ending at the run's last (TARGET_MONTHS). |
| 1711 | `LongPlaytest.MATERIALS_SLACK` | `1e-9` | The units a month's float sums may part by in MTI1's comparison, a month at a time: a whole unit's ten-thousand-millionth. |
| 1821 | `LongPlaytest.WINDOW_LENT_PAST` | `"the window lent beyond eligible collateral after haircuts", WINDOW_CALL_MISS...` | The findings the window's settles can raise: the cap's (CBK3's own), and WM1's three on the margin call. |
| 2942 | `LongPlaytest.ATTENTIVE` | `"attentive".equalsIgnoreCase(System.getProperty("playtest.player", "occasiona...` | True when this run is played by somebody paying attention. |
| 2949 | `LongPlaytest.SCHOOLS` | `Boolean.getBoolean("playtest.schools")` | -Dplaytest.schools=true: the city builds schools, which the advisor never does. |
| 2952 | `LongPlaytest.CHILDCARE` | `Boolean.getBoolean("playtest.childcare")` | -Dplaytest.childcare=true (0.7.71, batch N2): the city builds childcare by the build advice's own card, which the advisor never does. |
| 2982 | `LongPlaytest.WORKS_LOW` | `.20` | A service under a fifth served is counted each month, including the founding. |
| 2984 | `LongPlaytest.worksLow` | `new LinkedHashMap<>()` |  |
| 2985 | `LongPlaytest.worksMin` | `new LinkedHashMap<>()` |  |
| 2986 | `LongPlaytest.worksReasons` | `new LinkedHashMap<>()` |  |
| 2987 | `LongPlaytest.worksPowerOrders` | `new LinkedHashMap<>()` |  |
| 2989 | `LongPlaytest.worksPowerByDecade` | `new java.util.TreeMap<>()` | ...and by the decade of the calendar they were ordered in (PW3: spec-electricity 6's third measure, against 2.9's table). |
| 2990 | `LongPlaytest.worksLowLater` | `new LinkedHashMap<>()` |  |
| 2992 | `LongPlaytest.WORKS_NEAR` | `.90` | Jerus's HW1 bar: near full service, with the length and cause of every dip visible. |
| 2993 | `LongPlaytest.worksUnder90` | `new LinkedHashMap<>(), worksSpell = new LinkedHashMap<>(), worksLongest = new...` |  |
| 2995 | `LongPlaytest.worksSpellLead` | `new LinkedHashMap<>(), worksLongestLead = new LinkedHashMap<>()` |  |
| 2996 | `LongPlaytest.worksSpellReasons` | `new LinkedHashMap<>(), worksLongestReasons = new LinkedHashMap<>()` |  |
| 3105 | `LongPlaytest.OWNERS` | `System.getProperty("playtest.owners") = = null ? null : "on".equals(System.ge...` | The owner line under -Dplaytest.owners=on\|off (BO1-S), or null for the city's own dial (OwnerHousehold.IN_CITIES); set, the report prints OwnerCheck's probe row at its months (OWNERS m...), so the line is measured on ... |
| 3109 | `LongPlaytest.POLICY_RATE` | `System.getProperty("playtest.policyRate") = = null ? null : Double.valueOf(Sy...` | The rate the dial is held at under -Dplaytest.policyRate, or null when the advisor sets it. |
| 3113 | `LongPlaytest.HELD_AFTER` | `24` | The month the held runs start after: the currency's settling months until XR1, kept at 24 so the held runs and the ensemble start where they always did. |
| 3140 | `LongPlaytest.FOUNDING` | `Founding.Preset.valueOf(System.getProperty("playtest.founding", "standard").t...` | The founding preset under -Dplaytest.founding, standard when unset. |
| 3150 | `LongPlaytest.FOUNDED_1900` | `"1900".equals(System.getProperty("playtest.founded", "1900").trim())` | Whether the run founds its city the 1900 way (R1d): the default since R1g, today's city under -Dplaytest.founded=today. |
| 3178 | `LongPlaytest.PATH` | `System.getProperty("playtest.world") = = null ? Nations.DEFAULT_PATH : Nation...` | The path under -Dplaytest.world, Nations.DEFAULT_PATH when unset. |
| 3182 | `LongPlaytest.PATH_SEED` | `Long.parseLong(System.getProperty("playtest.pathSeed", String.valueOf(Nations...` | The path's seed under -Dplaytest.pathSeed, Nations.DEFAULT_SEED when unset. |
| 3333 | `LongPlaytest.TRACE` | `System.getProperty("playtest.trace")` | The trace's prefix under -Dplaytest.trace, or null. |
| 3336 | `LongPlaytest.paperSeen` | `java.util.Collections.newSetFromMap(new java.util.IdentityHashMap<>())` | The paper already written to the borrow file, by identity. |
| 3682 | `LongPlaytest.AUTOPILOT` | `Boolean.getBoolean("playtest.autopilot")` | -Dplaytest.autopilot=true (0.7.0): the rule holds the dial from founding, through the game's own autopilot (DebtManager), and the advisor keeps its hands off it. |
| 3690 | `LongPlaytest.ROLLOVER` | `Rollover.Mode.valueOf(System.getProperty("playtest.rollover", "SAME_STRUCTURE...` | -Dplaytest.rollover=MANUAL\|SAME_STRUCTURE\|TWELVE_MONTH_BILL (0.7.13): the treasury's rollover for the run (Rollover). |
| 3717 | `LongPlaytest.RESCUE_AUTO` | `! "BUTTON".equalsIgnoreCase(System.getProperty("playtest.rescue", "AUTO").tri...` | The rescue setting under -Dplaytest.rescue, AUTO when unset. |
| 3720 | `LongPlaytest.PREFERRED_ACCEPT` | `! "DECLINE".equalsIgnoreCase(System.getProperty("playtest.preferred", "ACCEPT...` | The answer to the bank's offer under -Dplaytest.preferred, ACCEPT when unset. |
| 3723 | `LongPlaytest.SHORTS` | `! "off".equalsIgnoreCase(System.getProperty("playtest.shorts", "on").trim())` | Whether the world sells short under -Dplaytest.shorts, on when unset; "off" is the counterfactual (EM2): the market without them, to see what they change. |
| 3726 | `LongPlaytest.FUND_DIAL` | `fundDial(System.getProperty("playtest.fund", "0"))` | The fund's dial under -Dplaytest.fund, 0 when unset. |
| 3756 | `LongPlaytest.WAGES` | `Boolean.getBoolean("playtest.wages")` | -Dplaytest.wages=true: the wage index, the price index and the lag-implied level at each checkpoint. |
| 3775 | `LongPlaytest.BORROW_AT_HOME` | `Boolean.getBoolean("playtest.borrowAtHome")` | -Dplaytest.borrowAtHome=true: the advisor's borrowing goes to the city's own term bonds, never abroad. |
| 3791 | `LongPlaytest.QE_SHARE` | `System.getProperty("playtest.qeShare") = = null ? null : Double.valueOf(Syste...` | The holdings dial under -Dplaytest.qeShare, or null when nobody sets it. |
| 3806 | `LongPlaytest.ADVANCES_MONTHS` | `System.getProperty("playtest.advancesMonths") = = null ? null : Double.valueO...` | The advances ceiling under -Dplaytest.advancesMonths, in months of revenue, or null for the default. |
| 3831 | `LongPlaytest.MONEY_GATE` | `System.getProperty("playtest.moneyGate", "").trim()` | THE MONEY GATE, FOR THE COUNTERFACTUAL (0.7.82, batch O5; turned round at 0.7.112): since 0.7.112 the refiners' spread planner tests every order on its whole cost, whoever pays (SpreadPlanner.ON_ITS_WHOLE_COST, Jerus'... |
| 3834 | `LongPlaytest.REFINERY_TRACE` | `Boolean.getBoolean("playtest.refinery")` | -Dplaytest.refinery=true (0.7.82): the refiners' planner yearly - its outlook and its best candidates under both money gates (refineryLine()). |
| 3837 | `LongPlaytest.INFLATION_TARGET` | `System.getProperty("playtest.inflationTarget") = = null ? null : Double.value...` | The inflation target under -Dplaytest.inflationTarget, a fraction a year, or null for the default. |
| 3865 | `LongPlaytest.FLOAT_FROM_MONTH` | `60` | THE D$ OVER THE RUN (XR1, 2026-10-21): how the float behaved in this city, counted a month at a time (countTheFloat()) and printed as one line beside the currency's (docs/studies/spec-exchange-rates.md, 1.1: "volatili... |
| 4060 | `LongPlaytest.CHILDCARE_SEEN` | `{ 1_000, 2_000, 3_000, 4_000 }` | CHILDCARE ON THE MAP (0.7.139, batch CC1). |
| 4063 | `LongPlaytest.childcareSeen` | `new java.util.ArrayList<>()` | ...what it said at each, in order. |
| 4085 | `LongPlaytest.BUDGET_EVERY` | `Integer.getInteger("playtest.budget", 0)` | -Dplaytest.budget=N (0.7.139, batch CC1): every N months the treasury's month, line by line - what came in and what went out, care by kind and childcare's own running (its centres' posts and upkeep) beside it. |
| 4110 | `LongPlaytest.childcareBuilt` | `new java.util.TreeMap<>()` | ...the buildings, by name. |
| 4113 | `LongPlaytest.schoolsOrdered` | `new java.util.HashMap<>()` | What the flag has ordered of each school, so one under construction is not ordered twice. |
| 4770 | `LongPlaytest.OIL_FUEL_IMPORTS_SHARE` | `.01` | The share of a month's GDP the fuel bought abroad has to pass before the test player buys oil (0.7.62): spec-land 3's K entry, 1%. |
| 4800 | `LongPlaytest.refinedRun` | `new java.util.EnumMap<>(Good.class)` | ...and the refinery's products over the run (0.7.76, batch O1): made, by product, and what of them its tanks could not hold (spec-oil 6's joint-products risk). |
| 4905 | `LongPlaytest.terminalsOrdered` | `new java.util.TreeMap<>()` | Terminals the test player ordered, by name; the looks that found a berth's worth with no coast; the first terminal's month. |
| 4914 | `LongPlaytest.PORTS_TRACE` | `Boolean.getBoolean("playtest.ports")` | -Dplaytest.ports=true (0.7.86): the ports yearly - each kind's tonnes across the boundary, its berths, its share at sea and the month's calls (portsLine()). |
| 5003 | `LongPlaytest.refinersOpened` | `new java.util.TreeMap<>(), refinersSold = new java.util.TreeMap<>()` | THE SPREAD PLANNER'S BUILDINGS OVER THE RUN (0.7.82, batch O5): each of the refiners' buildings opened and sold back, and the crude units and the conversion units standing at most. |
| 5009 | `LongPlaytest.refinersLast` | `new java.util.HashMap<>()` | Each refiner's count last month, by template id (R1d): the refiners' known templates grow as a 1900 city researches them, so a count kept by the list's index ran past the first month's list (month 157 of the default p... |
| 5069 | `LongPlaytest.GROWTH_DISCOUNT` | `.15` | How much of a gain arrives later rather than now. |
| 5076 | `LongPlaytest.GROUND_AHEAD_CASH_SHARE` | `.10` | The share of the treasury's cash one look spends keeping ground ahead (0.7.58, J1d): a tenth, the share the war chest tops the reserves up from and the every-13th-stop purchase is held under. |
| 5118 | `LongPlaytest.GROUND_FUNDING` | `! "off".equalsIgnoreCase(System.getProperty("playtest.groundFunding", "on").t...` | -Dplaytest.groundFunding=off plays the player as it was until FB11, no ground funded (the run is then the old one to the byte), for a trace to set beside; on when unset. |
| 5152 | `LongPlaytest.FUNDED_SLACK` | `1e-6` | What a bond may fall short of the gap it was asked for and still fund the offer (FB11): a millionth of the price, the bond auction's rounding, not a part of the cash share. |
| 5308 | `LongPlaytest.GROUND_WATCH` | `! "off".equalsIgnoreCase(System.getProperty("playtest.groundWatch", "on").tri...` | -Dplaytest.groundWatch=off plays the skip as it was until LP-G1, no look inside it, for a trace to set beside (the run is then the old one to the byte); on when unset. |
| 5311 | `LongPlaytest.groundLooked` | `java.util.Collections.synchronizedMap(new java.util.WeakHashMap<>())` | The month each city's ground was last looked at (keepGroundAhead()), by the city: weakly held, so a harness's cities are let go. |
| 5346 | `LongPlaytest.GROUND_TRACE` | `groundTraceWindow(System.getProperty("playtest.groundTrace"))` | -Dplaytest.groundTrace=FROM-TO (LP-G1): the months whose ground looks and landlords are traced, to the error stream; unset, none and the run as it was. |
| 5485 | `LongPlaytest.mapSidecarMonths` | `new ArrayList<>()` | Actual played-city months whose saved sidecars were accepted directly, including every source journal (DM2). |
| 5552 | `LongPlaytest.LAYOUT_WINDOW` | `13` | How many months a window of the layout's watch is. |
| 5554 | `LongPlaytest.LAYOUT_STARTS` | `layoutStarts(TARGET_MONTHS)` | The months each window follows: TARGET_MONTHS / 4, / 2, 3 / 4 and TARGET_MONTHS - LAYOUT_WINDOW, those that fit in the run and clear the window before. |
| 5589 | `LongPlaytest.layoutSpillByMonth` | `new java.util.TreeMap<>()` | The spill's moves by the month they were found in (the month pair ending there): how many pairs had any, and when. |
| 5593 | `LongPlaytest.layoutOldBoxes` | `new java.util.HashMap<>()` | ...each district's industry boxes, by its key... |
| 5595 | `LongPlaytest.layoutOldDims` | `new java.util.HashMap<>()` | ...and each of those boxes' size (LayoutSnap.dims), in the same order. |
| 5597 | `LongPlaytest.layoutOldCounts` | `new java.util.HashMap<>()` | ...and each district's count of boxes by type. |
| 5599 | `LongPlaytest.layoutOldModel` | `new java.util.HashMap<>()` | ...and each district's model count of every type (District.count()) then and the lowest it has been in any month since: a finding's detail (an old works that left in a dip of its type's count did not move), not the test. |
| 5614 | `LongPlaytest.layoutOldSpill` | `new java.util.HashSet<>()` | The districts a spill reached when the oldest works were kept (a carry in), and the old works in a district a spill reached then or at the end, counted apart: a district joining the map's order ahead of them hands the... |
| 5627 | `LongPlaytest.layoutOldLive` | `new java.util.HashMap<>(), layoutOldSent = new java.util.HashMap<>()` | THE WORKS SENT ON (RN1-H-M, 2026-11-20). |
| 6093 | `LongPlaytest.layoutBandsAt` | `new ArrayList<>()` | How many boxes each window's first month holds in the homes' band, in industry and in the outer kinds, one phrase a window: what the oldest works are read against. |
| 6095 | `LongPlaytest.LAYOUT_RING_EVERY` | `500` | How many months apart the report reads the ring through the run, not only at its end (NRG1). |
| 6097 | `LongPlaytest.LAYOUT_RING_HOMES_EDGE` | `0.9` | The homes' band's outer edge for the ring: the distance from the founding site that nine boxes of the band in ten stand within (NRG1). |
| 6099 | `LongPlaytest.LAYOUT_RING_INDUSTRY_SHARE` | `1.0 / 3` | Industry is a ring outside the city when more than this share of its boxes stands beyond the homes' edge: a third, above every real metro's share found, Osaka's at most 23.6% (NRG1). |
| 6101 | `LongPlaytest.LAYOUT_RING_HOMES_MIDDLE` | `0.5` | The homes' band's middle for the rim: the distance from the founding site that half the band's boxes stand within (NRG1). |
| 6103 | `LongPlaytest.LAYOUT_RING_INDUSTRY_FLOOR` | `0.25` | Industry is a rim around the homes when less than this share of its boxes stands nearer the founding site than the homes' middle: a quarter, under Osaka's least, 33.4% at its bands' edges (NRG1). |
| 6135 | `LongPlaytest.layoutRingsAt` | `new ArrayList<>()` | The ring every LAYOUT_RING_EVERY months, one phrase each (every box drawn, then the plans' alone): the margin by month (NRG1). |
| 6895 | `LongPlaytest.DEBT_SERVICE_LIMIT` | `.25` | Whether the advisor can afford the PAYMENTS, not whether it likes the size. |
| 6901 | `LongPlaytest.ABROAD_SHARE` | `.8` | CC1-S: the share of the city's own quote for a sale that the dollar quote for it must come under for the build to borrow abroad. |
| 6904 | `LongPlaytest.QUOTED_BORROWING` | `Boolean.parseBoolean(System.getProperty("playtest.quotedBorrowing", "true"))` | The build compares quotes for the sale by default (QB1); -Dplaytest.quotedBorrowing=false keeps the old rates-before-sale counterfactual. |
| 6934 | `LongPlaytest.SERVICE_YEAR` | `12` | The test's year, in months (ARL1). |
| 6937 | `LongPlaytest.SERVICE_PRINCIPAL` | `! "interest".equalsIgnoreCase(System.getProperty("playtest.servicing", "princ...` | The player's test counts principal and the book's own coupons by default (ARL1); -Dplaytest.servicing=interest keeps the rule before it (interestRuleLends()), for the paired traces. |
| 7004 | `LongPlaytest.refusals` | `new LinkedHashMap<>()` | Why the advisor could not do the thing it wanted to. |
| 7670 | `LongPlaytest.ADDED_BACK_TERMS` | `{ "food", "materials", "luxuries", "held goods" }` | The inventory terms in NationalAccounts.getWrittenOffAddedBack()'s order. |
| 7672 | `LongPlaytest.addedBackMonths` | `new int [ ADDED_BACK_TERMS.length ], addedBackFirst = { - 1, - 1, - 1, - 1 },...` | Months each term added a write-off back, the first, and the largest with its month. |
| 7674 | `LongPlaytest.addedBackWorst` | `new double [ ADDED_BACK_TERMS.length ]` |  |
| 7676 | `LongPlaytest.EVENTS_PRINTED` | `12` | The events printed as they happen, each term's first few: enough to say where a trace moved. |
| 7729 | `LongPlaytest.stakes` | `new ArrayList<>()` |  |
| 7737 | `LongPlaytest.mostHeld` | `new double [ Equity.COMPANIES.length ]` |  |
| 7888 | `LongPlaytest.COPPER_WORKS` | `{ "Copper Smelter", "Electrolytic Refinery", "Scrap Copper Refinery", "Rod Mi...` | The copper works the summary counts at the end (CU2), by their names in buildings.json; CopperRefiningCheck's played count reads the line. |
| 9772 | `LongPlaytest.DISTINCT_ROUNDS` | `64` | The most letters distinctCuts() adds to a name: past the longest key there is nothing left to add. |
| 9921 | `LongPlaytest.PROBE_QUIET` | `new PrintStream(new OutputStream() { @ Override public void write(int b) { } ...` |  |
| 9927 | `LongPlaytest.PROBE_MONTH_NANOS` | `new long [ 20_000 ]` | Per-month wall time of the probe's run(g, 1), nanoseconds, by month index. |
| 10046 | `LongPlaytest.CLEAN_UP_WALKS` | `3` | The most times cleanUp() walks a scratch tree to have it gone: a file renamed or deleted under one walk is found, or not, by the next (RN1-H-M). |
| 10106 | `LongPlaytest.MoneyFixtures.OWN_LINES` | `MoneyAudit.OWN_LINES` | The households' own lines (HL1), by the label MoneyAudit.households() notes them under. |

## Fields (state)

| line | field | says |
|---:|---|---|
| 48 | `static PrintStream out` | Where the report goes. |
| 67 | `int count` |  |
| 68 | `int firstMonth` |  |
| 69 | `int lastMonth` |  |
| 70 | `String worst` |  |
| 71 | `double worstSize` |  |
| 72 | `int worstMonth` |  |
| 125 | `static double worstCrowding` | How far past the buildings' comfortable capacity the city was pulled. |
| 126 | `static int worstCrowdingMonth` |  |
| 145 | `static double worstUnemployment` | Unemployment, watched rather than asserted. |
| 146 | `static double lastUnemployment` |  |
| 148 | `static double totalEvicted` | The people outside the families, over the run (2026-09-11). |
| 156 | `static double usedOffered` | The second-hand car market over the run (2026-09-17). |
| 157 | `static int worstUnhousedMonth` |  |
| 159 | `static int monthsAnyTierDeclining` |  |
| 160 | `static int monthsPeopleLeft` |  |
| 165 | `static int outbreaks` | Sickness. |
| 166 | `static int monthsInOutbreak` |  |
| 167 | `static boolean wasInOutbreak` |  |
| 168 | `static double worstSickRate` |  |
| 173 | `static double orphanDeathsRun` |  |
| 174 | `static double allDeaths` |  |
| 175 | `static int worstLongSickMonth` |  |
| 182 | `static double personMonths` | The price at the clinic door (2026-09-19): person-months lived, so the deaths can be read per thousand a year; the people the fee turned away, summed for the mean; and the fees the households skipped, summed over the ... |
| 184 | `static double studentInterestSum` | The price of a place (2026-09-21): the interest the graduates paid and the grants paid, summed over the run. |
| 186 | `static double crimeVsSum` | Crime (2026-09-11): the rate against Canada's summed for the mean, the worst, and what it did over the run. |
| 195 | `static double peakSeats` |  |
| 196 | `static int peakSeatsMonth` |  |
| 197 | `static int monthsWithSeats` |  |
| 198 | `static int lastSeatMonth` |  |
| 199 | `static double serviceExportsRun` |  |
| 200 | `static double caughtRun` |  |
| 207 | `static double peakRate` | The currency over the run (2026-09-21): its dearest dollar and when, and how many months it spent far from parity. |
| 208 | `static int peakRateMonth` |  |
| 224 | `static int haulShortMonths` | FREIGHT'S TRUCKS OVER THE RUN (FR2): the months Haulage's trucks carried less than the city's legs and how short at worst, the fleet and the depots' room at their most, and what the run billed for how many tonnes. |
| 225 | `static double haulWorstShare` |  |
| 226 | `static String haulWorstSector` |  |
| 240 | `static double portHandlingRun` |  |
| 241 | `static int portBestUncoveredMonth` |  |
| 253 | `static int homeRailMonths` | THE CITY'S OWN BULK ON THE RAILWAY OVER THE RUN (FR6, docs/queue/FR6.md 5 item 3): the months the railway carried a share of what the city's works bought at home (the home share above zero) and the first of them, the ... |
| 254 | `static double homeRailedRun` |  |
| 270 | `static int needsLooks` | ...and NEEDS YOU read once a year: the looks, those listing the streets, the highways, and both (FR7 2.1). |
| 287 | `static int monthsAtGuard` | THE CURRENCY'S GUARD AND THE DIAL'S PATH, over the run (0.7.2). |
| 302 | `static double spendLow` | ...its lowest and highest, and the first month each was struck in. |
| 303 | `static int spendLowMonth` |  |
| 305 | `static int depositCappedMonths` | Months the bank's interest margin could not pay the deposit rate it chose, and paid what the margin had (Bank.isDepositPayoutHeld(), 0.7.7), and the first and last of them. |
| 321 | `static int bankMonths` |  |
| 322 | `static double shareSum` |  |
| 323 | `static int shareMonths` |  |
| 336 | `static double yrRatio, yrTarget, yrNet, yrProv, yrBook, yrDiv, yrBuyback, yrIssued, yrOpenEquity, yrOpenPop` |  |
| 337 | `static int yrMonths, yrFailuresOpen, yrFrozen, yrBranchMonths` |  |
| 338 | `static int rationedMonths, keepGoingMonths, payingMonths, returningMonths, rebuildingMonths` |  |
| 339 | `static double runDividends, runBuybacks, runIssued, runProvisions` |  |
| 341 | `static double runLoanMonths, runWrittenOff` | Every month's loans (the businesses' and the families') summed, and every write-off: the run's provisions over its average book, through the cycle rather than over the growth years alone. |
| 354 | `static int backstops, sliceMonths, newsMonths, pastWatchMonths, pastTriggerMonths, longestWatchSpell, longe...` | HOW THE DEFAULTS ARRIVE (0.7.8, a sector defaults a slice at a time): the backstop's whole-sector write-downs; the months any slice was written off, and the months one was news (BusinessDebtManager .defaultsAreNews())... |
| 356 | `static String longestWatchSector` |  |
| 357 | `static double sliceWrittenOff, worstWriteOffShare, worstWriteOff, lentPastWatch, runAllowanceUsed` |  |
| 359 | `static Notice lastDefaultNotice` |  |
| 369 | `static int loansPastWatch, loansPastOne, loansPastT, projectsPastOne` | ROUND 2 (0.7.8): the price off the curve and the plant sold as materials. |
| 370 | `static double lentPastOne, lentPastT, rateSumPastOne, rateMaxPastOne, rateSumPastT, rateMaxPastT` |  |
| 379 | `static int mortgagesWritten` | THE LANDLORDS' MORTGAGES (0.7.11): what they wrote, what the insurance took and paid, and every month's reason the landlords built or did not, counted by its words (houseReason()) - the batch's ensembles were read off... |
| 380 | `static double mortgagesLent, premiumsRun, claimsRun` |  |
| 414 | `static long salvageBuildingsDistress, salvageBuildingsSpare` |  |
| 417 | `static double salvageUnits, salvageUnitsBought, salvagePaid, salvagePaidDistress, salvageUsed` |  |
| 422 | `static RetirementWatch retirementWatch` |  |
| 425 | `final long[] opening` |  |
| 426 | `int months` |  |
| 427 | `long total` |  |
| 428 | `boolean overFifth` |  |
| 442 | `final Map<String, RetirementYear> years` |  |
| 443 | `final Map<String, Long> opening` |  |
| 444 | `final Map<String, Integer> episodes` |  |
| 445 | `int windows, overFifth` |  |
| 446 | `double worst` |  |
| 447 | `String worstSector` |  |
| 448 | `int worstMonth` |  |
| 498 | `static int leverageMonths, levBankMonths, branchesOpened, lastBranches` | THE LEVERAGE RATIO AND THE BRANCHES (0.7.11, round 2): how often the leverage requirement was the one that bound, the ratio at its lowest, and the branches opened - by where the bank's capital stood the month each one... |
| 498 | `static long branchesClosedSeen` |  |
| 500 | `static double lowestLeverage` |  |
| 501 | `static int lowestLeverageMonth` |  |
| 502 | `static int mortgagesRefusedForCapital` |  |
| 558 | `static double bondRunLoansDefaulted, bondRunLoansLost, bondRunBondsDefaulted, bondRunBondsLost` | THE BONDS (0.7.12): what defaulted in each class and what it lost - the recoveries the sources are read against - the months a sector owed bonds, and the peak share of the businesses' debt in bonds. |
| 559 | `static double bondPeakShare` |  |
| 560 | `static int bondPeakShareMonth, bondMonthsWithBonds` |  |
| 653 | `static int deskOverEquityMaxMonth` | ROUND 4 (0.7.8): the desk's inventory at the close against the bank's equity, month by month while a bank stands out of resolution - one in it holds its old inventory against the few dollars it has earned back, which ... |
| 655 | `static double deskOverEquityMax` |  |
| 667 | `static int shareListedMonths, shareTradedMonths, deskInventoryMonths, refusedAtLineMonths, projectsRefusedA...` |  |
| 668 | `static double deskPnlRun, deskInventorySum, ordinaryDividendsRun` |  |
| 669 | `static double refusedAtLineRun, notRenewedAtLineRun` |  |
| 781 | `static int landWaitMonths, landWaitNotices` | The months a sector waited on ground, and the "nowhere to build" notices raised (PT1-M2). |
| 782 | `static Notice lastLandWaitNotice` |  |
| 786 | `static double companyDepositInterestRun, companiesSoldShortRun, buybackRestingRun` |  |
| 787 | `static int overdraftMonths, overdraftNoLenderMonths, overdraftProjectMonths` |  |
| 788 | `static double overdraftSum, overdraftNoLenderSum, overdraftMax, overdraftProjectSum` |  |
| 789 | `static int cannotPayMonths, cannotPayBankUnderLine` |  |
| 790 | `static double cannotPayForgivenRun, cannotPayDebtDefaultedRun, cannotPayForgivenBanned` |  |
| 792 | `static int ruleOnMonths, projectRefusedForCapital, mortgageRefusedForCapital, lineRationedMonths` | ---- round 5: the lines that stay open, the growth doors the capital rule still shuts, and interim financing ---- |
| 793 | `static double lineLentRationedRun, lineLentPastOldRuleRun` |  |
| 794 | `static int interimWritten, interimRepaid, interimDefaultedAgain, interimRefusedPast, interimRefusedShut, ba...` |  |
| 795 | `static double interimWrittenSum, interimRepaidSum, interimWrittenOffSum, backstopInBanSum` |  |
| 803 | `static int longestCannotPaySpell, longestCannotPayStart, longestCannotPayBanned` |  |
| 804 | `static String longestCannotPaySector` |  |
| 812 | `static int defaultsAfterCut, defaultsOnStock, defaultsOnBondCost` |  |
| 813 | `static double defaultsAfterCutSum, defaultsOnStockSum, defaultsOnBondCostSum` |  |
| 890 | `static int afterProjectCeiling` |  |
| 893 | `static double shellUnpaid, shellInterim` |  |
| 894 | `static int shellMonths, shellLongest, shellLongestFrom` |  |
| 895 | `static String shellLongestWho` |  |
| 1046 | `static double buybackFilledRun, buybackLeftRun` | Over the run, month by month: the companies' buybacks filled (their statements), the bids left resting at the month's end, the book's turnover. |
| 1095 | `static int[] lastMonths, lastSpell, lastLongest, quoteMonths, quoteSpell, quoteLongest` | Per company, the company-months a last trade stood over BUBBLE_RATIO times the best bid, and the quote over BUBBLE_RATIO times fair value: the months, the spell running now and the longest. |
| 1292 | `static int worstCrimeMonth` |  |
| 1293 | `static double lastSickRate` |  |
| 1299 | `static int monthsUnburied` | DEATH CARE FIRST WHILE THE DEAD WAIT (0.7.129; BuildingManager): the months a month ended with anybody unburied, and the months the advance served the city's death care first - the first and the last of them. |
| 1306 | `static int monthsBuildersFirst` | THE BUILDERS' OWN DEPOTS FIRST (0.7.130; BuildingManager): the months the advance served a depot on site off the top of the month - the first and the last of them, those with the death care beside it, and the points t... |
| 1313 | `static int monthsWaterShort` | THE WATER WORKS FIRST WHILE WATER IS SHORT (SW2; BuildingManager): the months water was short, those with a works of the city's on site, the months the advance served works first - the first and the last of them - and... |
| 1314 | `static double waterFirstPoints` |  |
| 1315 | `static double buildersFirstPoints` |  |
| 1316 | `static double workLostToIllness` |  |
| 1317 | `static int monthsObserved` |  |
| 1318 | `static double totalDepartures` |  |
| 1319 | `static double totalArrivals` |  |
| 1322 | `static double lastM0` | M0 at the last audit, so the next can say what it moved by. |
| 1343 | `static double breadOpening` | The bread in the industry's shed before the month about to be audited ran; NaN when none is waiting. |
| 1345 | `static int foodMonths` | Months the food law was checked, the bread made and sold over them, and the range the closing stock covered. |
| 1346 | `static double breadMadeRun` |  |
| 1347 | `static double breadLow` |  |
| 1349 | `static int unbilledMonths` | Months the utility had draw nobody is invoiced for - the premise of the electricity law. |
| 1388 | `static int seaMonths` | PW1-W (REV-PW1-W 1): months the sea delivered water, the months it delivered under SEA_MARGIN_SHARE of its output (its power spread over the water served), the months it was under a tenth of the water served, and its ... |
| 1389 | `static double seaShareLow` |  |
| 1455 | `static double ownMoved` | What moved between the pools and the households over the run (the sum of Households.moved()), and the months struck. |
| 1456 | `static int ownMonths` |  |
| 1458 | `static MoneyAudit.Households ownLast` | The audit last summed, so a month audit() reads twice is summed once. |
| 1715 | `final PartnersCheck.Bridge bridge` |  |
| 1717 | `final SectorStatementCheck.SalesBridge sales` | ...and SalesFoot's (CCB1): each sector's goods in the trade record against its books on show, the law across months asked of every sector and side. |
| 1719 | `int materialMonths, bookMonths` | Months the materials were read in, and of them those the builders' book held the forecast down in. |
| 1721 | `double take, bought, lastBought` | Over the months read: the market's newest take, the units bought abroad (PartnerTrade's imports), and the last month's. |
| 1722 | `private int lastMonth` |  |
| 1736 | `static TradeWindow youngTown` |  |
| 1810 | `static int landLedgerMonths, landLedgerDiffMonths, landLedgerWorstMonth` | AW2: actual played months whose land ledger differs from the catalogue footprint, counted without changing play. |
| 1811 | `static double landLedgerWorstSqFt` |  |
| 1814 | `static int bankFundingMonths, bankFundingCompletedMonths, deskStableBoundMonths` | CBK3: count actual posted bids limited by stable cash, once per audited month. |
| 1817 | `static int windowRepricedMonths, windowCalls, windowCallsOwed` | WM1: completed months that closed with the window over its collateral as repriced since the settle, and what the settles called, took and left owed. |
| 1818 | `static double windowCalled, windowCallsPaid, windowCallsLeft` |  |
| 1864 | `final Game city` |  |
| 1866 | `final List<Settle> settles` | The settles since the last audit, in order. |
| 1868 | `final List<Advance> advances` | ...and the advances outside one: the model's own lender makes none. |
| 1870 | `private double struck, struckCap` | The tranche the last settle or advance left, and the cap it was struck under. |
| 1871 | `private boolean settling` |  |
| 1872 | `private double opened, cap, openedFlow, since, lastHeld, lastFlow` |  |
| 1873 | `private int lastMonth` |  |
| 2966 | `static boolean AUTOBUILD` | -Dplaytest.autobuild=true (0.7.73, batch N4): the player turns automatic building on at the founding (AutoBuilder, at its defaults) and leaves it the city's works - the advisor's power, water, road and transit, health... |
| 2983 | `static int worksMonths, worksOffMonths, worksDebtIdleMonths, worksLowMonths` |  |
| 3079 | `static boolean educationSet` | Whether any education dial or the schools flag was set, so the summary says what they did. |
| 3199 | `static String EARTH` | The spot under --earth or -Dplaytest.earth: a place's name or "lat,lon"; null for the default world. |
| 3222 | `static String earthPlace` | The place --earth named, for the report; null for a spot given as figures. |
| 3334 | `static java.io.PrintWriter traceMonths, traceBorrow, traceHouse, tracePop, traceBank, traceBonds, traceBuil...` |  |
| 3847 | `static int monthsDefended, peakDefenceMonth` | THE DEFENCE OVER THE RUN (0.7.2): the dollars the central bank sold defending the currency, in total and in its biggest month, and how many months it sold anything. |
| 3848 | `static double defendedUsdRun, peakDefenceUsd` |  |
| 3866 | `static int floatMonths, floatRun, floatRunLongest, floatSign, floatFarFromParity, floatDealt, floatMarketOver2` |  |
| 3867 | `static double floatSum, floatSum2, floatBiggest` |  |
| 3869 | `static double floatDealtBefore` | What the treasury had dealt since the last reprice when the month began: run() reads it before the month runs. |
| 3925 | `static int monthsLandBought` | THE LAND OFFICE OVER THE RUN (0.7.6): months the city bought land abroad and what it cost in local money at the day's rates - against the dollars ForeignAccounts counts, which is what the same land would have cost at ... |
| 3926 | `static double landLocalRun` |  |
| 3928 | `static int vaultLowMonth, halfGoneMonth, emptyMonth` | The vault's life: its lowest reading and when, and the first month the founders' dollars were half gone and all but gone - the question the defence's dials are asked. |
| 3929 | `static double vaultLow` |  |
| 3932 | `static double lagImplied` | The lag-implied wage index, walked month by month beside the game's own; NaN until the first month. |
| 4048 | `static int autoBuildGroundBought` | Offers bought for automatic building's ground (the autobuild flag). |
| 4108 | `static int childcareOrders` | What the childcare flag has ordered: orders, and buildings by name. |
| 4753 | `static int ironFieldsBought, ironFieldsOnBond, firstIronNeedMonth, firstIronMonth, ironCouldNotPay, ironNon...` | Over the run (0.7.64): iron offers bought, how many on the funding page's bond, the first look that needed iron, the first purchase's month and words, and the looks that needed iron and could not pay for the cheapest ... |
| 4754 | `static String firstIron` |  |
| 4757 | `static int ironDoesNotPay` | Over the run (0.7.67, M3b): the looks that needed iron whose cheapest field would not pay itself back (fieldEarnings() under fieldPayment()). |
| 4773 | `static int oilBought` | Offers with oil the test player bought over the run (0.7.62). |
| 4792 | `static double fuelBillRun, fuelAbroadRun` | Over the run (0.7.62): the drivers' and the railway's fuel, what of it was bought abroad, the first well and refinery, and the most refineries standing. |
| 4793 | `static int firstWellMonth, firstRefineryMonth` |  |
| 4793 | `static long mostRefineries` |  |
| 4796 | `static double crudeLiftedRun` | ...and the wells' decline over the run (0.7.84, batch O7; spec-oil 2.6): the crude they lifted and the most standing. |
| 4797 | `static long mostWells` |  |
| 4801 | `static double refinedWrittenOff` |  |
| 4812 | `static double vanDieselRun, vanDieselLitresRun, payrollRun, pumpBillRun, pumpWholesaleRun, pumpLitresRun, q...` | THE PHASE-1 BUYERS OVER THE RUN (0.7.83, batch O6; spec-oil 2.5 and 6's measure-first 4 and 5): the vans' diesel against the businesses' payrolls; the drivers' petrol at the pump against what it cost at wholesale, and... |
| 4813 | `static double lubricantsBoughtRun, lubricantsImportedRun, crudeRefinedLitresRun` |  |
| 4814 | `static int mostStations, firstStationMonth` |  |
| 4906 | `static int portsNoCoast, firstTerminalMonth` |  |
| 4909 | `static long callsRun` | The boats over the run: calls, the most in a month and when; the tonnes by sea and across the boundary; months crude was held back for room. |
| 4910 | `static int mostCalls, mostCallsMonth, lastCalls, heldBackMonths` |  |
| 4911 | `static double seaTonnesRun, boundaryTonnesRun` |  |
| 5010 | `static long mostCrudeUnits, mostConversionUnits` |  |
| 5010 | `static int firstRefinerMonth` |  |
| 5079 | `static int groundAheadBought, groundAheadShort` | Over the run: offers bought to keep ground ahead, their dry square feet and US dollars (thousands), and the looks the cash share stopped short. |
| 5080 | `static double groundAheadSqFt, groundAheadUsd` |  |
| 5083 | `static int groundAheadFunded, roomMovesFunded` | Over the run (FB11): the offers of those bought on the funding page's bond (fundGround()), and the local money the bonds raised. |
| 5084 | `static double groundAheadBorrowed` |  |
| 5087 | `static int groundBondsUnspent` | ...and the bonds fundGround() sold that bought no ground (an auction short of the gap, or the office refusing the offer), with what they raised: the money stays in the treasury, as buyWhole() leaves it (REV-FB11). |
| 5088 | `static double groundBondsUnspentRaised` |  |
| 5199 | `static int roomMovesBought` | Over the run (0.7.67, M3b): offers the room-to-grow move bought. |
| 5315 | `static int groundLooksInSkips, longestGroundGap` | Over the run (LP-G1): the ground looks made inside a skip, and the most months a skip let the ground go without one. |
| 5370 | `static int islandBridges, islandPorts, islandLinksHeld` | Over the run (AL1): the bridges and the sea terminals the test player ordered to link an island, and the links it could not order (none can be made, or an order was refused). |
| 5473 | `static int freshBought, coastsBought, waterLandOffered` | Over the run: offers bought for their lakes and river past the fresh water limit, offers bought for a coast, and the moves that offered either (0.7.59). |
| 5483 | `static int mapMonths, mapMismatches, mapReloads, mapReloadsSame` | THE CITY MAP, WATCHED (0.7.60, batch J3): the run asks for its city's map at the founding, so every month keeps it up (Game.reconcileMap()) and every save writes its sidecar - nothing in the model reads it, so the tra... |
| 5550 | `static boolean layoutOn` | ===== THE LAYOUT, WATCHED (batch CL3, 2026-10-21) ===== |
| 5570 | `long[] boxes` |  |
| 5571 | `int[] dims` |  |
| 5572 | `int[] byType` |  |
| 5573 | `int[] carryIn` |  |
| 5574 | `int[] carryLog` |  |
| 5575 | `int[] counted` |  |
| 5579 | `static Map<Long, LayoutSnap> layoutPrev` | The month before's snapshot of every district, by layoutKey(), and its month (the window's first month has none). |
| 5580 | `static int layoutPrevMonth` |  |
| 5582 | `static int layoutMonths, layoutPairs` | Over the run: months planned, month pairs compared, boxes compared, boxes that moved outside the spill's districts and inside them, and the nanoseconds the windows took. |
| 5583 | `static long layoutBoxes, layoutMoved, layoutMovedInSpill, layoutNanos` |  |
| 5585 | `static long layoutMovedOffRun` | ...and the boxes that left a district in a month pair because a run laid in that month lies across them or beside them (MF1): moved off it, counted apart and not flagged. |
| 5587 | `static long layoutMovedOffMine, layoutBackOnField` | ...and those a mine's or a well's ground born in that month crosses (DM5): moved off it, counted apart and not flagged; those of them found built on a resource's field again are, and their count. |
| 5591 | `static int layoutOldMonth` | The first window's first month: its month, each district's industry boxes (sorted keys) and its count of boxes by type. |
| 5601 | `static double[] layoutRing` | The ring at the last window's last month and its month: {homes km, homes boxes, industry km, industry boxes, outer km, outer boxes}, every box the map draws (its plans' and, since CL7, its packing at the city's edge);... |
| 5603 | `static double[] layoutRingPlans` | The same of the plans' boxes alone, the packing at the city's edge left out: the watch's count until CL7, for the report. |
| 5605 | `static double[][] layoutSpread` | Every drawn box's km at the ring's month, sorted: {the homes' band, industry} (NRG1); null until then. |
| 5607 | `static long layoutPackedDrawn` | The boxes the map's packing drew at the ring's month (CityMap.packedCounts(), less those with no ground): what the ring's packed boxes are held against in the report. |
| 5608 | `static int layoutRingMonth` |  |
| 5610 | `static long layoutOldN, layoutOldStand, layoutOldHeldN, layoutOldHeldStand` | The old works at the last window's last month: how many there were, how many stand where they stood, and the same for the types whose count held. |
| 5612 | `static long layoutOldMovedOff` | ...and how many of them are not where they stood because a run laid after the oldest works were kept lies across them or beside them: moved off it (MF1), counted apart and not flagged. |
| 5615 | `static long layoutOldSpillN, layoutOldSpillStand` |  |
| 5629 | `static long layoutOldSentOn` | ...and how many of the old works the counts kept were instances sent on, over the districts the watch judged (not those a spill reached): the term at work, counted. |
| 5631 | `static boolean layoutCountsSentOn` | Whether the watch counts the works sent on (true in play): a harness sets it false to judge a city by the law as it stood before RN1-H-M. |
| 6031 | `final double[][] km` |  |
| 6032 | `final int[] n` |  |
| 6638 | `static int pavings` | Over the run (0.7.70): the pavings ordered and the gravel roads in them. |
| 6638 | `static long roadsPaved` |  |
| 6913 | `static int bondsAtHome, bondsAbroad` | CC1-S: the build's bonds over the run, taken at home and abroad, and the dearest rate (marketRate) it took abroad. |
| 6914 | `static double dearestAbroad` |  |
| 6969 | `static int servicingAsked, servicingRefused, servicingRefusedInterestLent` | ARL1: what the player's test was asked, what it refused, those of them the interest rule would have lent, and the first of these in words; printed at the end. |
| 6970 | `static String servicingFirstRefused` |  |
| 7034 | `static int refusedSkips` |  |
| 7049 | `static int monthsOwing, monthsOwingAtHome, worstStrainMonth, peakCityDebtMonth` | THE CITY'S PAPER AND THE BANK THAT HOLDS IT, over the run (2026-09-21). |
| 7050 | `static int strainMonths, monthsWithoutCapacity` |  |
| 7051 | `static double strainSum, worstStrain, peakCityDebt, paperSettledRun` |  |
| 7059 | `static int monthsAtCeiling, monthsOnAdvances, peakAdvancesMonth, peakArrearsMonth, firstAdvanceMonth` | THE CENTRAL BANK OVER THE RUN (0.7.0): the most the treasury owed it, how long the ceiling bound, and the most the arrears rule left unpaid. |
| 7060 | `static double peakAdvances, peakArrears` |  |
| 7069 | `static int monthsHouseholdsBought, monthsDeskBought, monthsCentralBankTraded` | WHO HELD THE CITY'S PAPER OVER THE RUN (0.7.1): what the households paid at the settles and in how many months, what the bank's desk bought back from them and in how many, and what the central bank bought and sold - c... |
| 7076 | `static int monthsStudioLiftWaived, monthsFamilyLiftWaived` | THE LANDLORDS' GLUT (RN1, 2026-11-09): the months a leg of the rent was under GLUT_PRESSURE while a carry lift was waiting, so its rent was left at its own cost times its scarcity. |
| 7077 | `static double householdsBoughtRun, deskBoughtRun, couponsToHouseholdsRun` |  |
| 7079 | `static int monthsFirmsBought` | ...and the businesses' (CD2, slice 4). |
| 7080 | `static double couponsToFirmsRun` |  |
| 7082 | `static int monthsWorldBought, monthsWorldSold` | ...and the world's (CD2, slice 5): the months it bought, the months its paper went home through the desk, and what it was paid. |
| 7083 | `static double couponsToWorldRun, principalToWorldRun, peakWorldPaper` |  |
| 7092 | `static int peakCompressionMonth` | The most the central bank's holdings took off the long end, and when: the twenty-year paper a borrowing seed sells matures inside the run, so by month 4,002 the central bank usually holds none of it and the endpoint's... |
| 7093 | `static double peakCompression, longRateAtPeak, heldShareAtPeak` |  |
| 7134 | `static int monthsCurveInverted, monthsCurveSteep` | THE CURVE, COUNTED (CD1, 2026-10-20). |
| 7135 | `static double widestExpectedMove` |  |
| 7185 | `private static boolean pw5DistrictReported` | Harness-only first-district census, enabled with -Dcbs.pw5.firstDistrict=true. |
| 7188 | `static java.util.function.BiConsumer<Game, Boolean> passiveObserver` | Optional harness-only passive reader; default null, no model seam. |
| 7661 | `static double lifetimeWriteOffs` |  |
| 7663 | `static double lowestPaidIn` | The bank's paid-in capital at its lowest, the month, and the most its two parts were ever off its equity (0.7.13, round 2). |
| 7664 | `static int lowestPaidInMonth` |  |
| 7665 | `static double lifetimeHouseholdWriteOffs` |  |
| 7695 | `static int buttonPresses` | Presses of the Bank tab's button that resolved the bank (-Dplaytest.rescue=BUTTON). |
| 7697 | `static int offersFunded` | Offers accepted after borrowing for them on the funding page's bond, and what that bond raised. |
| 7698 | `static double offerFundingRaised` |  |
| 7724 | `int month` |  |
| 7725 | `double at` |  |
| 7726 | `int under50` |  |
| 7727 | `double lowest` |  |
| 7730 | `static int resolutionsSeen` |  |
| 7732 | `static double fundPeak, fundCashShareSum` | The fund's value, its cash and the most of any company its market book held, over the run. |
| 7733 | `static int fundMonths` |  |
| 7735 | `static double warrantSharesSeen, warrantValueTaken` | The warrants' shares taken at expiry, at the price the month they were taken (share counts move with the exchange's splits, so the count alone does not add up across a run). |
| 7736 | `static int warrantExercises` |  |
| 7739 | `static int overCapCompanyMonths, companyMonthsWithShares, idleTransferMonths` | The fund against its cap (RB1): company-months its market book held over OWNERSHIP_LIMIT, of company-months with shares; the months it paid anything of its transfer from idle cash, and that money. |
| 7740 | `static double idleTransferPaid` |  |
| 7804 | `static double[] ledgerBefore` | THE FUND'S LEDGER, MONTH BY MONTH (FundLedger; the project's spec-fund-0739.md, 3.7, rule 3 - count a mechanic in a real run): the identity FundLedgerCheck holds on a fixture - realized + the change in unrealized = th... |
| 7805 | `static double ledgerWorst` |  |
| 7806 | `static int ledgerRuleRows, ledgerHandRows, ledgerMatured, ledgerWrittenDown, ledgerRescues` |  |
| 7844 | `static DebtQuote dayZeroBond, dayZeroNote` | What an Insane city was quoted on day 0 for its village, and what it borrowed in its first year. |
| 7845 | `static double villageInvoice, firstYearBorrowed` |  |
| 7846 | `static int insaneBorrowings` |  |
| 7891 | `static java.util.function.Consumer<Game> primaryCreated, monthObserved` | Optional primary-state observers (QR1): founding baseline, then audited months; null in the normal harness. |
| 9929 | `private static int probeStop` |  |
| 10081 | `static int fails` |  |
| 10102 | `static double worstDrift` | The worst post-audit drift any month of the last play() saw. |
| 10103 | `static String worstDriftPool` |  |
| 10110 | `int months` |  |
| 10112 | `double seized` | What the bankrupt's savings repaid the bank with over the run (HouseholdBalance.getSeizedAtBankruptcy()). |
| 10113 | `MoneyAudit.Households worst` |  |
| 10114 | `final java.util.Map<String, Integer> fired` |  |
| 10116 | `static HouseholdsRun lastRun` |  |
| 10136 | `private final Game city` |  |
| 10137 | `private double previous` |  |
| 10138 | `int months` |  |
| 10139 | `double worstResidual` |  |
| 10141 | `double movedMostBy` | The press the amount in transit moved most in: by how much (signed) and the audit struck that month. |
| 10142 | `MoneyAudit.Households movedMostIn` |  |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 45 | 11130 | **type** `public class LongPlaytest` | A city played for 2,400 months at the gate and 4,000 once a night on main (tools/nightly.sh), the way a person plays. |

### FINDINGS (lines 56-74)

| line | len | member | says |
|---:|---:|---|---|
| 66 | 8 | **type** `static final class Finding` |  |

### `worst` MEANT `first`, AND THE PRINTOUT SAID SO (2026-09-09). (lines 75-116)

| line | len | member | says |
|---:|---:|---|---|
| 97 | 3 | `static void flag(int month, String what, String detail)` |  |
| 101 | 15 | `static void flag(int month, String what, String detail, double size)` |  |

### THE AUDIT (lines 117-187)

### A mechanic that is not counted over a real run is a mechanic nobody (lines 188-418)

| line | len | member | says |
|---:|---:|---|---|
| 384 | 21 | `static String houseReason(String line)` | The landlords' month in a word, off the advisor's line: what built it, or what stopped it. |
| 406 | 8 | `static void countMortgages(Game g)` |  |

### RETIREMENT'S POSTS OVER A YEAR (RT3) (lines 419-1323)

| line | len | member | says |
|---:|---:|---|---|
| 424 | 16 | **type** `static final class RetirementYear` |  |
| 430 | 9 | `double month(long posts, long shed)` _(in LongPlaytest.RetirementYear)_ |  |
| 441 | 49 | **type** `static final class RetirementWatch` |  |
| 450 | 7 | `void before(Game g)` _(in LongPlaytest.RetirementWatch)_ |  |
| 458 | 26 | `void after(Game g)` _(in LongPlaytest.RetirementWatch)_ |  |
| 485 | 4 | `void report(PrintStream out)` _(in LongPlaytest.RetirementWatch)_ |  |
| 504 | 47 | `static void countLeverage(Game g)` |  |
| 562 | 53 | `static void countBonds(Game g)` |  |
| 616 | 27 | `static void countPriceAndPlant(Game g)` |  |
| 672 | 1 | `static double pct(double part, double whole)` |  |
| 674 | 30 | `static void countShares(Game g)` |  |
| 707 | 10 | `static void countCapitalLimits(Game g)` |  |
| 719 | 5 | `static double maxOf(java.util.List<Double> v)` | The largest of a list, 0 when it is empty. |
| 726 | 6 | `static double quantile(java.util.List<Double> v, double p)` | The p-th quantile of a list, 0 when it is empty. |
| 733 | 46 | `static void countDefaults(Game g)` |  |
| 819 | 59 | `static void countRound6(Game g)` |  |
| 897 | 42 | `static void countRound7(Game g)` |  |
| 940 | 101 | `static void countRound4(Game g)` |  |
| 1049 | 41 | `static void countMarket(Game g)` |  |
| 1097 | 27 | `static void countBubbles(Game g, int month)` |  |
| 1126 | 9 | `static String mostOf(int[] months, int[] longest)` | The company-months in all (the bank's own apart), and the company with the most of them and its longest spell. |
| 1137 | 4 | `static String spread(java.util.List<Double> v)` | Lowest, median and highest of a sorted list, or "none". |
| 1143 | 5 | `static double forgivenTotal(EconomyManager em)` | Every overdraft forgiven over the run: the backstop's, the one path left that forgives (round 4's cash-flow test forgave too; since round 5 it lends the rest as interim financing). |
| 1150 | 6 | `static double shareOver(java.util.List<Double> v, double line)` | The share of a list's entries over a line, percent. |
| 1157 | 113 | `static void bankYear(Game g)` |  |
| 1272 | 9 | `static String yearSpread(int col, double scale)` | The median, least and most of one column over the growth years, as "m% (lo-hi%)". |
| 1286 | 6 | `static double median(java.util.List<Double> path)` | The median of a path, or zero for an empty one. |

### THE CONSERVATION LAWS, ON EVERY MONTH OF THE RUN (GT1, 2026-11-02) (lines 1324-1390)

### THE HOUSEHOLDS' OWN LINES, OVER THE RUN (HL1, 2026-11-11) (lines 1391-1692)

| line | len | member | says |
|---:|---:|---|---|
| 1465 | 22 | `static void noteOwnLines(int month, MoneyAudit.Households hh)` | Sums the month's nine own lines into the run's, and checks the nine are all of own: their signed figures add to hh.own to a cent or a part in a thousand million of what moved, else a tenth line was added to households... |
| 1492 | 23 | `static void ownLinesOverTheRun(PrintStream out, int endMonth)` | The run's table of the households' own lines, one row each, and the finding for every line past its bound. |
| 1522 | 6 | `static double homesPowerMedian(java.util.Collection<Double> shares)` | The median of the shares given (the mean of the middle two when they are even in number); NaN when none. |
| 1534 | 13 | `static List<HomesPowerFinding> homesPowerFindings(java.util.SortedMap<Integer, Double> modernShares)` | What the band finds in the whole modern years' shares, each year's share by its year (PW8, the orchestrator's call of 17:30): the median year outside HOMES_POWER_SHARE_LOW to HOMES_POWER_SHARE_HIGH, one finding, and e... |
| 1549 | 1 | **type** `record HomesPowerFinding(String what, String detail, double share)` | One finding of the homes' power band: its label, its detail, and the share it is about (the median's, or the year's). |
| 1556 | 41 | `static void homesPowerShare(PrintStream out, int endMonth)` | The homes' power as a share of the households' spending, year by year (PW8, the orchestrator's call (C), restated at 17:30): the whole modern years' (HOMES_POWER_FROM to HOMES_POWER_TO) findings by homesPowerFindings(... |
| 1602 | 90 | `static void conservation(Game g, int month)` |  |

### THE PARTNERS' MONTH AND THE ACCOUNTS', AND THE INVESTORS' COUNT OF MATERIALS, ON EVERY MONTH OF THE RUN (TPF1 and MTI... (lines 1693-1825)

| line | len | member | says |
|---:|---:|---|---|
| 1714 | 21 | **type** `static final class TradeWindow` | One window of the run: TradeFoot's bridge kept over it, and the materials' take against what was bought abroad. |
| 1724 | 10 | `void see(int month, TradeFoot foot, double unit, double newestTake, double imports, boolean book)` _(in LongPlaytest.TradeWindow)_ |  |
| 1739 | 19 | `static void partnersMonth(Game g, int month)` | The month's reads for TPF1 and MTI1, into the window or windows the month is in: see THE PARTNERS' MONTH AND THE ACCOUNTS'. |
| 1760 | 5 | `static void tradeFootOverTheRun(PrintStream out, int endMonth)` | The run's two windows, printed and judged (TPF1, MTI1 and CCB1): called once, at the end, before the findings are printed and counted. |
| 1766 | 42 | `private static void tradeWindow(PrintStream out, int endMonth, String title, String word, TradeWindow w, boolean servicesExpected)` |  |

### THE WINDOW'S SETTLES, WATCHED (WM1, 2026-11-29) (lines 1826-2893)

| line | len | member | says |
|---:|---:|---|---|
| 1842 | 120 | **type** `static class WindowWatch implements CentralBank.WindowProbe` |  |
| 1849 | 11 | **type** `record Settle(int month, double opened, double cap, double closed, double deferred, double reservesLeft, do...` _(in LongPlaytest.WindowWatch)_ | One settle: the month, what stood as it opened, the cap it was struck under, what it left lent and of that what it left owed past its call, the reserves left; and the principal that moved with no advance and no repaym... |
| 1852 | 1 | `double shortfall()` _(in LongPlaytest.WindowWatch.Settle)_ | The margin call: what stood past the collateral. |
| 1854 | 1 | `double paid()` _(in LongPlaytest.WindowWatch.Settle)_ | What the settle took back. |
| 1856 | 1 | `double window()` _(in LongPlaytest.WindowWatch.Settle)_ | The funded tranche it left: what is deferred is owed past it. |
| 1858 | 1 | `double cent()` _(in LongPlaytest.WindowWatch.Settle)_ | A cent, or the rounding of a window past ten billion of today's units (MoneyAudit.tolerance()). |
| 1862 | 1 | **type** `record Advance(int month, double lent, double held, double cap)` _(in LongPlaytest.WindowWatch)_ | One advance outside a settle, read as it was posted: the month, what it lent, the principal it left and the cap it was lent under. |
| 1875 | 4 | `WindowWatch(Game city)` _(in LongPlaytest.WindowWatch)_ |  |
| 1881 | 1 | `private double flow()` _(in LongPlaytest.WindowWatch)_ | The month's principal lent less repaid, the central bank's own two lines: cleared at the top of a month. |
| 1884 | 3 | `double drift()` _(in LongPlaytest.WindowWatch)_ | What the principal has moved by since it was last read with no line to show for it: the same month's lines have gone on counting, a new month's began at nothing. |
| 1889 | 5 | `void reread()` _(in LongPlaytest.WindowWatch)_ | Reads the principal and its lines as they stand. |
| 1896 | 5 | `void forget()` _(in LongPlaytest.WindowWatch)_ | What was read has been judged, or is left unjudged: the next audit's begins here. |
| 1902 | 16 | `public void settle(boolean closed)` _(in LongPlaytest.WindowWatch)_ |  |
| 1920 | 6 | `public void advanced(double x)` _(in LongPlaytest.WindowWatch)_ | A settle's own advance is judged with its settle, on the cap that read as it opened. |
| 1927 | 4 | `private void strike(double under)` _(in LongPlaytest.WindowWatch)_ |  |
| 1933 | 1 | `boolean struckPast()` _(in LongPlaytest.WindowWatch)_ | Whether the last settle or advance was itself past its cap, which its own judgement has said. |
| 1939 | 4 | `double answersTo(double window, double repriced)` _(in LongPlaytest.WindowWatch)_ | The cap the window answers to: the one it was last struck under while it stands as that left it, and the collateral as it stands too once it has grown with no advance to show for it, by a cent whatever its size (REV-W... |
| 1945 | 1 | `static double cap(Bank bank)` _(in LongPlaytest.WindowWatch)_ | The most the window may lend this bank as it stands: its collateral after haircuts, times its own rule. |
| 1948 | 5 | `static WindowWatch on(Game g)` _(in LongPlaytest.WindowWatch)_ | Watches this city's window from here on. |
| 1955 | 1 | `Settle last()` _(in LongPlaytest.WindowWatch)_ | The last settle read and not yet audited, or null. |
| 1958 | 3 | `static WindowWatch of(Game g)` _(in LongPlaytest.WindowWatch)_ | The watch on this city's window, or null where nobody attached one. |
| 1967 | 26 | `static void auditWindowSettle(WindowWatch.Settle s)` | One settle of the window as it was struck (WM1): lent inside its own cap, its margin call met or owed to the cent, the principal moved by money made or retired alone. |
| 1995 | 7 | `static void auditWindowAdvance(WindowWatch.Advance a)` | One advance outside a settle, judged on the cap it was lent under (REV-WM1): the settle that takes it back is no cover for it. |
| 2013 | 45 | `static void auditBankFunding(Game g)` | The completed month's funding, before the player's next actions. |
| 2059 | 819 | `static void audit(Game g)` |  |
| 2879 | 6 | `static void finiteArray(int month, String what, double[] values)` |  |
| 2886 | 7 | `static void finite(int month, String what, double value)` |  |

### THE ADVISOR (lines 2894-2911)

| line | len | member | says |
|---:|---:|---|---|
| 2910 | 1 | **type** `record Move(String label, double lost, java.util.function.BooleanSupplier act)` | ONE THING THE CITY COULD DO, AND WHAT IT IS WORTH. |

### WHO IS PLAYING (2026-09-17) (lines 2912-2976)

| line | len | member | says |
|---:|---:|---|---|
| 2946 | 1 | `static int longestSkip()` | Months the player will let pass before looking, at most. |
| 2969 | 7 | `static void startAutomaticWorks(Game g)` | The standalone test city's works, selected once at founding by both normal entry points (AW1). |

### THE CITY'S ESSENTIAL WORKS (AW1, 2026-11-12) (lines 2977-3080)

| line | len | member | says |
|---:|---:|---|---|
| 3000 | 17 | `static Map<String, Double> worksShares(Game g)` | Staffed supply over today's demand, capped at full service, with no demand fully served. |
| 3019 | 58 | `static void countWorks(Game g, boolean on, boolean over, int ordersBefore)` | Counts what the month's pass could do, then reads the service the completed month delivered. |

### THE RATE, HELD (2026-09-21) - the measurement 7.0 turns green (lines 3081-3119)

| line | len | member | says |
|---:|---:|---|---|
| 3116 | 3 | `static boolean holdsPolicyRate(Game g)` | True once the dial is the flag's rather than the advisor's: the flag is set and the held months have begun. |

### THE FOUNDING, AS A CHOICE (0.7.10) (lines 3120-3164)

| line | len | member | says |
|---:|---:|---|---|
| 3144 | 4 | `static Founding founding()` | The city the run founds: Danzik, on the flag's preset, in the default world, on the flag's path (see THE WORLD BEYOND THE CITY). |
| 3160 | 4 | `static Founding played(String earthSpot)` | The city the playtest itself plays - main(), probeCity() and the ensemble: founding(), or earthFounding() round {@code earthSpot} when it is not null, founded the 1900 way under FOUNDED_1900 (research known as of 1900... |

### THE WORLD BEYOND THE CITY (WN1; spec-nations 7.3) (lines 3165-3184)

### ON THE REAL EARTH (0.7.121, batch E4; the project's spec-earth.md 8) (lines 3185-3273)

| line | len | member | says |
|---:|---:|---|---|
| 3202 | 18 | `static Founding earthFounding(String spot)` | The founding on the real Earth round a spot (see the banner); throws, saying why, when the data or the spot is not to be had. |
| 3231 | 42 | `public static Game earthCity(String spot, int months, GameFiles files, PrintStream silent)` | A city founded on the real Earth round a spot and played `months` months as the playtest plays it (ET2: the run SlopeCheck 9 counts, for tools.SlopeRenders, which draws the map of the city this returns): the village's... |

### THE TRACE, BESIDE THE REPORT (0.7.10) (lines 3274-3692)

| line | len | member | says |
|---:|---:|---|---|
| 3343 | 15 | `static void notePaper(Game g, String purpose)` | Writes every piece of paper not yet written, with what it paid for - called the moment the advisor borrows, so the purpose is its own, and at the end of every month for whatever the game issued by itself. |
| 3359 | 57 | `static void traceOpen()` |  |
| 3417 | 57 | `static void traceMonth(Game g)` |  |
| 3484 | 43 | `static void traceLabour(Game g)` | The labour market's month, one row of <prefix>-labour.csv (0.7.18). |
| 3535 | 54 | `static void traceBuild(Game g)` | The builders, the doors and the wage bill, one row of <prefix>-build.csv (0.7.17). |
| 3591 | 7 | `static double cityOrderTax(Game g)` | The builders' tax in the city's orders still on site - paid with the order, not yet billed (revised 0.7.19). |
| 3600 | 5 | `static double sectorsCash(Game g)` | Every sector's till, summed (HD1): the cash half of the businesses' hoard. |
| 3607 | 5 | `static double sectorsPreTax(Game g)` | Every sector's month before profit tax, summed - what Luxury's share of the city's profit is read against (0.7.19). |
| 3619 | 17 | `static void tracePop(Game g)` | The people's month, one row of <prefix>-pop.csv (0.7.11, round 2): who lives here by age, what migration aimed at and did and why, and the two housing markets - the trace that asks why a city with the same jobs holds ... |
| 3638 | 24 | `static void traceHouse(Game g)` | The landlords' month, one row of <prefix>-house.csv (0.7.11). |
| 3663 | 11 | `static synchronized void traceClose()` |  |

### THE CITY'S FUND AND THE BANK'S RESCUE, STATED (0.7.14) (lines 3693-3733)

| line | len | member | says |
|---:|---:|---|---|
| 3728 | 5 | `static double fundDial(String s)` |  |

### WAGES AGAINST THE INDEX (2026-09-21) (lines 3734-3757)

### THE CITY'S OWN PAPER, FOR THE ENSEMBLE (2026-09-21) (lines 3758-3776)

### THE HOLDINGS DIAL, HELD (0.7.1) (lines 3777-3793)

### THE CEILING, SET (0.7.2) (lines 3794-3808)

### THE TARGET, SET (0.7.4) (lines 3809-4865)

| line | len | member | says |
|---:|---:|---|---|
| 3872 | 4 | `static void resetTheFloat()` | Clears THE D$ OVER THE RUN: a run's counts start from nothing (main() at its start; a harness before it plays a city of its own). |
| 3878 | 19 | `static void countTheFloat(Game g)` | The D$'s month, for THE D$ OVER THE RUN: called once a month from audit(), after the defence is counted. |
| 3899 | 5 | `static double floatVolatility()` | The D$'s volatility a year over the run from FLOAT_FROM_MONTH: the standard deviation of the monthly log move times the root of twelve; 0 before it has months. |
| 3912 | 5 | `public static void seedMarket(Game g, int seed)` | Seeds the D$'s market from the ensemble seed (XR1): Game founds every city's market from its world seed (Game.marketSeedFor()), which is the same for the ensemble's sixteen cities, so each takes a market of its own - ... |
| 3935 | 5 | `static void walkLag(Game g, double indexHanded)` | One month of the lag, on the index that month was handed. |
| 3942 | 9 | `static String wageEra(Game g)` | The three figures on one line, for a checkpoint or the end. |
| 3970 | 9 | `static void ensureSchools(Game g)` | Under the schools flag: the basic ladder, then a college, then a university, each when the city is big enough to carry it, and more of each as it grows - asked at every stop, so the schools arrive with the people rath... |
| 4002 | 3 | `static void childcareWhenNeeded(Game g)` | Under the childcare flag (0.7.71, batch N2): when NEEDS YOU lists childcare, the build advice's own card for it - the size that fits the need (since 0.7.101 its order over its life for the places it will fill, BuildAd... |
| 4007 | 12 | `static BuildAdvice.Suggestion orderChildcare(Game g)` | The rule itself, flag or none (ChildcareCheck plays it): the advice's childcare card when NEEDS YOU lists childcare, placed; that suggestion, or null when nothing was ordered. |
| 4031 | 15 | `static void groundForAutoBuild(Game g)` | Under the autobuild flag (0.7.73, N4): the ground automatic building said it was held back for, bought as the inbox's notice asks ("Buy land at the land office") - each such order's ground less what is free, by the bu... |
| 4065 | 12 | `static void noteChildcare(Game g, int month)` |  |
| 4087 | 19 | `static void budgetLine(Game g, int month)` |  |
| 4115 | 4 | `static void ensure(Game g, String name, int want)` |  |
| 4121 | 1 | `static int movesPerLook()` | ...and how many things it will fix when it does look. |
| 4181 | 462 | `static String advise(Game g)` | WHAT THE CITY DOES NEXT, AND WHY THIS IS NOT A LIST OF RULES ANY MORE. |
| 4701 | 31 | `static void ironWhenNeeded(Game g)` | IRON, A WHOLE FIELD AT A TIME (0.7.64, batch L). |
| 4740 | 11 | `static String buyWhole(Game g, LandParcel p, String purpose)` | Buys an offer as the land office does (0.7.64): out of the cash when it covers it - "cash" - or, converting and short, the funding page's BUILD_BOND_YEARS bond for the gap when canService() carries it, then the offer ... |
| 4760 | 3 | `static double[] fieldEarnings(Game g, int sites)` | What a field of `sites` iron sites would earn the city's mines a month (0.7.67, M3b): {mines, their monthly profit} - the build advice's since 0.7.101 (BuildAdvice.fieldEarnings(), moved there whole so Build's no-depo... |
| 4765 | 3 | `static double fieldPayment(Game g, LandParcel field)` | The month's payment that repays a field's price here over Game.BUILD_BOND_YEARS (0.7.67, M3b) - the build advice's since 0.7.101 (BuildAdvice.fieldPayment()). |
| 4784 | 6 | `static double fuelBoughtAbroad(Game g)` | The fuel the world sold the city last month (0.7.62): its drivers' (Game.getHouseholdFuelImports()) and its railway's (Freight.getFuelImported()) - their petrol and its diesel since 0.7.76 - and since 0.7.83 (batch O6... |
| 4816 | 49 | `static void countFuel(Game g)` |  |

### THE PORTS (0.7.86, batch O9; docs/studies/spec-oil.md 5's O9 row) (lines 4866-5264)

| line | len | member | says |
|---:|---:|---|---|
| 4916 | 22 | `static void portsWhenNeeded(Game g)` |  |
| 4940 | 5 | `static long terminalsStanding(Game g)` | The sea terminals standing, all kinds. |
| 4959 | 3 | `static BuildingsTemplate terminalFor(Game g, Ports.Cargo k, double uncovered, double carriable, double dial)` | The catalogue's terminal to order for a kind of cargo, or null (FR3, docs/queue/FR3.md 5.1; SL1, the size by the kind's whole trade): null with no need - no terminal of the kind that pays back (Ports.berthPaysBack()) ... |
| 4964 | 14 | `static void countPorts(Game g)` | The month's boats and sea tonnes, counted (the calls without their quays: the map places them, since 0.7.97 on its sea routes). |
| 4980 | 12 | `static String portsLine(Game g, int calls)` | The ports this month, a line: by kind, tonnes in and out across the boundary, the berths standing, the share in force and the sea tonnes; the calls. |
| 5012 | 14 | `static void countRefiners(Game g)` |  |
| 5028 | 31 | `static String refineryLine(Game g)` | The refiners' planner this month, a line: what is short and spare, and the best-earning candidate (and the Oil Refinery's package) with the hurdle each money gate asks of it. |
| 5121 | 3 | `static boolean groundDemanded(Game g)` | Whether a sector waits on ground (FB11): last month's plans or landlords' orders refused for want of it, as Game.getLandBlockedSectors() keeps them. |
| 5134 | 16 | `static String fundGround(Game g, LandParcel p, double share, String purpose)` | Buys a whole offer the cash share cannot pay while ground is demanded (FB11, see the banner): at most {@code share} of local money out of the cash, the rest borrowed first on the funding page's BUILD_BOND_YEARS bond w... |
| 5161 | 3 | `static double groundAheadUtilisation(Game g)` | The most of its dry ground a look leaves built on (0.7.58, J1d): the ground in use grown BuildAdvice.HORIZON months by the businesses' growthFactor(), with BuildAdvice.SLACK past it - the build advice's own sizing (0.... |
| 5189 | 8 | `static double roomToGrow(Game g)` | ROOM TO GROW, PRICED FROM THE LINE (0.7.67, batch M3b): the output a look's room-to-grow move is weighed at - none while no more of the dry ground is built on than groundAheadUtilisation(), rising to the whole month's... |
| 5211 | 53 | `static void keepGroundAhead(Game g)` | GROUND KEPT AHEAD (see advise()): buys the best value for room while more of the dry ground is built on than groundAheadUtilisation(), the offers together costing no more than GROUND_AHEAD_CASH_SHARE of the cash at th... |

### THE GROUND, WATCHED ACROSS A SKIP (LP-G1, 2026-11-23) (lines 5265-7023)

| line | len | member | says |
|---:|---:|---|---|
| 5318 | 4 | `static boolean groundLookDue(Game g)` | Whether the city's ground is due a look: never looked at, last looked at in a month after this one, or BuildAdvice.HORIZON months or more ago. |
| 5324 | 4 | `static int monthsSinceGroundLook(Game g)` | The months since the city's ground was last looked at, 0 when it never was (or was in a later month). |
| 5333 | 11 | `static void skipWatchingGround(Game g, int months, Runnable month)` | The skip, its ground watched (see the banner): `months` months run one at a time through `month` (the caller's own month: runPlayer(), earthCity()'s, the ensemble's), a ground look before any month it falls due. |
| 5348 | 5 | `static int[] groundTraceWindow(String s)` |  |
| 5354 | 3 | `static boolean groundTraced(Game g)` |  |
| 5359 | 9 | `static void traceGroundMonth(Game g)` | The trace's month (run()): the households nowhere, the homes standing and on site, the ground against the line, the months since a look, and the landlords' order. |
| 5381 | 28 | `static void linkIslands(Game g)` | THE ISLAND LINK (AL1, 2026-11-09): the test player links an island as the AutoBuilder does, by the same rule - BuildAdvice.linkFor() - when its own measure of the ground running low says so (keepGroundAhead()). |
| 5415 | 3 | `static boolean desalinationHasCoast(Game g)` | Whether the city has a coast for a desalination plant: it owns sea and the model would stand a plant on it (ET5). |
| 5434 | 37 | `static void addWater(java.util.List<Move> moves, Game g, double lost)` | WATER, AND WHERE IT COMES FROM (0.7.59, batch J2; spec-land 3, J2's playtest rule). |
| 5556 | 11 | `static int[] layoutStarts(int target)` |  |
| 5569 | 8 | **type** `static final class LayoutSnap` | One district in one month: its boxes {type << 40 \| x << 20 \| y} sorted and each one's size (dims: w - 1 << 5 \| h - 1, MF1), its count of boxes by type, what was carried in to it by type (null for none) and as the {mon... |
| 5634 | 12 | `static void layoutOldForget()` | The old works' state forgotten, so a harness can keep and judge a city of its own: what layoutKeepOldWorks() keeps and layoutFinish() counts, and the finding it may have flagged. |
| 5648 | 15 | `static int[] layoutLiveMonths(CityMap.District d, int t)` | District d's own live instances of type t, by the month each came in (ascending): its log read as CL3 reads it, each departure taking the newest. |
| 5665 | 15 | `static int[] layoutSentMonths(int[] pairs, int t)` | The months the instances of type t a carry's {month, code} pairs bring came in that have not left again (a pair ~k takes the k-th pair's back), ascending. |
| 5686 | 14 | `static int layoutSentAmongOldest(int[] live, int[] sent, int low)` | Of the `low` oldest of a district's own live instances of a type (live: the months they came in, ascending), how many its plan had sent on (sent: their months, ascending). |
| 5702 | 5 | `static boolean layoutCarries(int[] carryIn)` | Whether a carry in, counted by type, holds anything. |
| 5709 | 6 | `static int layoutWindowOf(int month)` | Which window a month falls in (its index in LAYOUT_STARTS), -1 for none. |
| 5717 | 3 | `static long layoutKey(CityMap.District d)` | A district's place in a map, the same in every month: its column and row from the founding site's. |
| 5722 | 30 | `static void layoutMonth(Game g)` | What the playtest's month asks of the watch, after the month ran: nothing outside a window, else the month planned, compared with the month before, and the first and last months' counts. |
| 5764 | 20 | `static Map<Long, LayoutSnap> layoutSnapshot(CityMap m)` | Every district planned through the map's own chain, each one's boxes decoded (CL3Probe's way: tile k, x = b & 31, y = (b >> 5) & 31, type = b >>> BOX_TYPE_SHIFT), the packed ones left out. |
| 5786 | 8 | `private static void layoutReadCurrent(CityMap m, java.util.Set<CityMap.District> unread, int nt, Map<Long, LayoutSnap> out)` | Reads every district not yet read whose plan is current, while the map still has it drawn. |
| 5796 | 33 | `private static void layoutRead(CityMap m, CityMap.District d, int nt, Map<Long, LayoutSnap> out)` | One district's snapshot, by layoutKey(): its plan as drawnOf() gives it (planned here if it is not current). |
| 5839 | 6 | `static boolean layoutSameCarry(int[] a, int[] b)` | Whether two carries in leave a district the same history (none is an empty list): the same {month, code} pairs in the same order, or the one the other with pairs appended - CL3's promise is that an arrival appended mo... |
| 5847 | 4 | `static String layoutName(Game g, int type)` | A building type's words for a finding: its name by id, else its id. |
| 5860 | 69 | `static void layoutCompare(Game g, CityMap m, int month, Map<Long, LayoutSnap> before, Map<Long, LayoutSnap> now)` | Two months' snapshots compared district by district (the districts in both): the moves, as the section above counts them. |
| 5931 | 5 | `static int[] layoutSentOn(CityMap m, CityMap.District d, int month, int nt)` | The buildings district d sent on to the next in the month, by type: its carry out's arrival pairs of that month (a departure's code is ~pair). |
| 5942 | 21 | `static boolean[] layoutRunMarks(CityMap m, CityMap.District d, int low, int high)` | The plots the runs laid in the months low to high put a run on or, for a highway, beside it (the plots a building moves off, MF1: DistrictPlan's BUILDINGS MOVE OFF A RUN), a flag a plot of district d's frame; null for... |
| 5965 | 11 | `static boolean[] layoutMineMarks(CityMap m, CityMap.District d, int low, int high)` | The plots of district d's frame a mine or a well born in the months low to high stands on (the source journal's records, DM2), a flag a plot; null for none. |
| 5982 | 26 | `private static void layoutBackOnField(Game g, CityMap m, CityMap.District d, int month, LayoutSnap a, LayoutSnap b, int[] off, ...` | DM5's law on a district a mine's ground moved boxes in: of each kind moved (offMine), the boxes new in it that stand on a resource's field are no more than the month's arrivals of the kind (the district's log's and th... |
| 6010 | 5 | `static boolean layoutBoxHit(boolean[] marks, long key, int dims)` | Whether the box {key, dims} of a LayoutSnap has a plot among the marks (layoutRunMarks()). |
| 6025 | 3 | `static double[] layoutRingOf(CityMap m, double[] plans)` | The mean distance from the founding site of the boxes of each use (CL3Probe's measure: a box's middle from the founding site, in the district's frame, in km), every box the map draws: each district's plan's and its ba... |
| 6030 | 15 | **type** `static final class RingKm` | Every drawn box's km from the founding site, a growing list a band (0 the homes' band, 1 industry, 2 the outer kinds): the spread the ring's means are of (NRG1). |
| 6034 | 4 | `void add(int band, double v)` _(in LongPlaytest.RingKm)_ |  |
| 6039 | 5 | `double[] sorted(int band)` _(in LongPlaytest.RingKm)_ |  |
| 6047 | 39 | `static double[] layoutRingOf(CityMap m, double[] plans, RingKm spread)` | layoutRingOf, each drawn box's km also into `spread` when given. |
| 6088 | 3 | `static int layoutBand(BuildingVisual.Type t)` | A use's band: 2 the outer kinds, 1 industry (not outer), 0 the homes band (the rest). |
| 6106 | 3 | `static double layoutRingEdge(double[] homesSorted)` | The homes' edge, km: the LAYOUT_RING_HOMES_EDGE percentile of the homes' band's boxes, sorted. |
| 6111 | 3 | `static double layoutRingBeyond(double[] homesSorted, double[] industrySorted)` | The share of industry's boxes standing beyond the homes' edge, farther from the founding site than it; both sorted km. |
| 6116 | 3 | `static double layoutRingMiddle(double[] homesSorted)` | The homes' middle, km: the LAYOUT_RING_HOMES_MIDDLE percentile of the homes' band's boxes, sorted. |
| 6121 | 3 | `static double layoutRingInside(double[] homesSorted, double[] industrySorted)` | The share of industry's boxes standing nearer the founding site than the homes' middle; both sorted km. |
| 6126 | 3 | `static boolean layoutRingFlags(double beyondShare)` | THE RING'S LAW, ITS OUTER ARM (NRG1): industry is a ring outside the city when more than LAYOUT_RING_INDUSTRY_SHARE of it stands beyond the homes' edge. |
| 6131 | 3 | `static boolean layoutRimFlags(double insideShare)` | THE RING'S LAW, ITS INNER ARM (NRG1, REV-NRG1): industry is a rim around the homes when less than LAYOUT_RING_INDUSTRY_FLOOR of it stands nearer than their middle. |
| 6137 | 4 | `static String layoutRingPhrase(CityMap m, int month)` |  |
| 6142 | 8 | `static String layoutBandsOf(CityMap m, int month, Map<Long, LayoutSnap> now)` |  |
| 6156 | 46 | `static void layoutKeepOldWorks(CityMap m, int month, Map<Long, LayoutSnap> now)` | The oldest works: every district's industry boxes and its count of boxes by type, kept at the first window's first month that has industry on the map (the playtest's city has none at m1001, a village of 176 boxes: kep... |
| 6204 | 7 | `static void layoutTrackLow(CityMap m)` | Every month since the oldest works were kept: each district's lowest model count of every type so far. |
| 6213 | 82 | `static void layoutFinish(Game g, CityMap m, int month, Map<Long, LayoutSnap> now)` | The last window's last month: the ring, and the oldest works found again where they stood. |
| 6297 | 64 | `static List<String> layoutLines(long runSeconds)` | The report's lines for the watch: the windows, the moves a month, the ring, the oldest works; the run's seconds beside the windows'. |
| 6363 | 3 | `static double ringQuantile(double[] sorted, double q)` | The value at quantile q of a sorted array (the nearest rank). |
| 6367 | 4 | `static String ringQuantiles(double[] sorted)` |  |
| 6373 | 6 | `static double ringBelow(double[] sorted, double x)` | The share of a sorted array strictly below x. |
| 6381 | 6 | `static double ringBeyond(double[] sorted, double x)` | The share of a sorted array strictly above x. |
| 6389 | 11 | `static double ringFarther(double[] a, double[] b)` | The share of pairs (a, b), a from `a` and b from `b`, both sorted, with a farther than b, a tie counted half. |
| 6412 | 148 | `static void addRoadThrottle(java.util.List<Move> moves, Game g, double lost)` | The road constraint, and every way there is of easing it. |
| 6571 | 18 | `static java.util.List<BuildAdvice.Suggestion> roadsByNeed(Game g, BuildAdvice.Measure roadM, double free, java.util.Set<String>...` | The roads by need (0.7.103, batch P4): the build advice's card for the road (BuildAdvice.suggestFor(), no NEEDS YOU row, the cash and the free ground as they stand, its own slack) among the road kinds named and the ci... |
| 6598 | 17 | `static java.util.List<BuildAdvice.Suggestion> powerByNeed(Game g, BuildAdvice.Measure powerM, double free)` | The power by need (PW1, 2026-11-11): the build advice's card for power (BuildAdvice.suggestFor(), no NEEDS YOU row, the cash and the free ground as they stand, its own slack) among the generators, every other building... |
| 6621 | 15 | `static boolean pave(Game g, long n)` | Paves n gravel roads (0.7.70, N1): out of the cash, or, short of it, with the long bond build() borrows on, sized to what the cash is short of, when the city can service it (canService()). |
| 6649 | 4 | `static void addThrottle(java.util.List<Move> moves, Game g, String name, String label, double lost)` | Adds one building as a way of relieving a constraint worth `lost` a month. |
| 6658 | 22 | `static void addThrottle(java.util.List<Move> moves, Game g, String name, String label, double lost, double gap)` | how many of the building to order |
| 6692 | 16 | `static int linesThatPay(Game g, BuildingsTemplate t, int most)` | The most of these transit lines, up to most, that pay their way this month (0.7.49, D3): the output the road gives back with them standing (the month's GDP times the throughput they add, on the network as it would be ... |
| 6710 | 9 | `static double runningCost(Game g, BuildingsTemplate t)` | What one of these costs the city a month to run, fully staffed at today's wages. |
| 6721 | 4 | `static boolean wouldPay(Game g, String name, String sector)` | Whether one of these would clear its own running costs, on the private sector's screen. |
| 6726 | 4 | `static long qty(Game g, String name)` |  |
| 6732 | 3 | `static long qtyOf(Game g, int id)` | ...of a building by its permanent id (0.7.71: the childcare ids, renamed). |
| 6737 | 4 | `static String nameOf(Game g, int id)` | A building's name by its permanent id, null with none (0.7.120, batch I3; spec-materials 4): the player finds the Iron Mine and the Electric Arc Furnace by their ids, so a rename - the Steel Foundry's at I3 - cannot l... |
| 6743 | 7 | `static long homeBuildings(Game g)` | The city's home buildings standing, every RESIDENTIAL type (0.7.71: what childcare is counted against). |
| 6752 | 3 | `static boolean villageBuild(Game g, String name, int quantity)` | The founding village's builds: build(), and on an Insane founding the funding page's bond for a stage the treasury is short of (0.7.14). |
| 6760 | 3 | `static boolean build(Game g, String name, long quantity)` | Orders a building the way the screens do: check land, buy some if short, borrow if the treasury cannot cover it, then place the order. |
| 6765 | 91 | `static boolean build(Game g, String name, long quantity, boolean buyGround)` | ...without the linked ground bought first (`buyGround` false): an island link's terminal stands on the island's own room, and no ground of the linked pool is wanted for it (AL1). |
| 6898 | 1 | `static double fxRate(Game g)` | Local per USD, for turning a local-money need into a dollar ask. |
| 6907 | 4 | `static boolean abroadByTheRatesBefore(Game g)` | The build's rule before QB1: abroad when the world's rate before the sale is under ABROAD_SHARE of the city's own. |
| 6917 | 3 | `static DebtQuote abroadQuote(Game g, double needed)` | The 20-year dollar term bond for a local-money need, as the build would sell it; books nothing. |
| 6926 | 6 | `static boolean borrowsAbroad(Game g, double needed)` | Whether the build's borrowing for this sale goes abroad: the window open and the quote for THIS sale, with the sale in it, under ABROAD_SHARE of the city's own quote for it. |
| 6946 | 8 | `static double yearOfService(Game g)` | What a year of the city's paper asks (ARL1), in local money: every piece's own coupon, a year of it as next month pays it (Debt.getMonthlyCoupon()), and its principal level over the term it was sold for, which is an a... |
| 6956 | 3 | `static double yearOfServiceOn(Game g, double extra)` | ...and what `extra` of new borrowing adds to it: the funding page's BUILD_BOND_YEARS bond at the rate quoted for that term with the loan in it, and its principal level over the term. |
| 6961 | 6 | `static boolean interestRuleLends(Game g, double extra, double monthlyRevenue)` | The rule before ARL1: the interest alone, on the whole debt with the loan in it, at the rate quoted for the loan, within DEBT_SERVICE_LIMIT of the month's revenue. |
| 6972 | 23 | `static boolean canService(Game g, double extra)` |  |
| 7006 | 3 | `static void refusal(String why)` |  |
| 7010 | 8 | `static BuildingsTemplate template(Game g, String name)` |  |
| 7020 | 3 | `static String byId(int id)` | A building named by its permanent id in a fixture's list of orders, "#11", which template() reads (0.7.120, batch I3): the lists name the arc furnaces and the Iron Mine so, a name being a label the chains rename. |

### RUNNING MONTHS (lines 7024-7346)

| line | len | member | says |
|---:|---:|---|---|
| 7095 | 5 | `static void countTheGlut(Game g)` |  |
| 7101 | 24 | `static void countTheHolders(Game g)` |  |
| 7137 | 8 | `static void countTheCurve(Game g)` |  |
| 7146 | 10 | `static void countTheCentralBank(Game g)` |  |
| 7157 | 13 | `static void countTheCitysPaper(Game g)` |  |
| 7171 | 3 | `static void run(Game g, int months)` |  |
| 7180 | 3 | `static void runPlayer(Game g, int months)` | The automated player's months, with its January wealth decision (GV1). |
| 7190 | 156 | `private static void run(Game g, int months, boolean playGovernmentPolicy)` |  |

### SAVE / RELOAD, MID-RUN (lines 7347-7658)

| line | len | member | says |
|---:|---:|---|---|
| 7356 | 296 | `static void roundTrip(Game g, GameFiles files, int slot)` |  |
| 7653 | 5 | `static void same(int month, String what, double actual, double expected)` |  |

### (untitled) (lines 7659-7666)

### what the accounts added back (0.7.136, batch FX1) (lines 7667-7691)

| line | len | member | says |
|---:|---:|---|---|
| 7679 | 12 | `static void countAddedBack(Game g)` | The month's write-offs the accounts added back, counted term by term, and each term's first few printed - nothing printed for a harness that borrows run() with no report to print to. |

### the city's fund and the bank's rescue (0.7.14) (lines 7692-7792)

| line | len | member | says |
|---:|---:|---|---|
| 7706 | 10 | `static void acceptTheOffer(Game g)` | ACCEPTS THE BANK'S OFFER, the way the page lets a player: a treasury short of it takes the funding page's first offer - the build screen's twenty-year bond, sized to the gap - and then pays. |
| 7723 | 6 | **type** `static final class Stake` | THE CITY'S STAKE IN ITS BANK AFTER EACH RESCUE: at the resolution, then five, ten and twenty-five years on, and the first months it is under half and under a tenth - until the next resolution takes it back to everything. |
| 7742 | 50 | `static void watchTheStake(Game g)` |  |

### the fund's cost basis (0.7.39) (lines 7793-7840)

| line | len | member | says |
|---:|---:|---|---|
| 7808 | 7 | `static double[] ledgerSnap(Game g)` |  |
| 7816 | 21 | `static void watchTheLedger(Game g)` |  |
| 7839 | 1 | `static String pct(double v)` | A stake, in words: "84.4%", or "-" before it was read. |

### an Insane founding (0.7.14) (lines 7841-9908)

| line | len | member | says |
|---:|---:|---|---|
| 7855 | 10 | `static void borrowForTheVillage(Game g)` | THE PLAYER OF AN INSANE CITY BORROWS FIRST: the build screen's twenty-year bond, sized to the village's invoice at a new city's prices (Founding.whatItBuys()), before it places a house - the treasury holds nothing and... |
| 7873 | 13 | `static boolean buildOnTheFundingPage(Game g, String name, int quantity)` | ...AND BUILDS THE REST OF IT THE SAME WAY: a stage the treasury is short of is borrowed for on the funding page's bond, sized to the gap (Game.buildFundingGap()), and placed - the page a player is shown, where the adv... |
| 7893 | 1770 | `public static void main(String[] args) throws Exception` |  |
| 9670 | 4 | `static String landmassesLine(LandManager ground)` | The report's line for the city's ground by landmass (ET5), printed after ITS GROUND AT THE END: "  ITS LANDMASSES AT THE END: Home 177.7 km2, Island 2 3.1 km2 (not linked); terminals off home 0" (LandmassView.reportLi... |
| 9681 | 20 | `static void keepCity(Game g, Path root, Path keep)` | The run's last city saved as slot 10 and copied into keep/data/saves (FR7, 2026-10-18), for FR7's headless renders of a played city's map (FR7's render tool, beside its notes in docs/queue/FR7/). |
| 9714 | 5 | `static String shortTag(String key)` | A sector's name in three or four characters, for the checkpoint line. |
| 9721 | 11 | `static String tagAt(String key, int extra)` | shortTag()'s rule with the first word `extra` letters longer: the initials of a name of several words, the first three letters (and `extra` more) of one. |
| 9741 | 4 | `static String cut(String key, int letters)` | A company's name cut to `letters` characters for a trace line (0.7.136, batch FX1): the whole of a shorter one - "Oil", which the bank trace's substring(0, 4) threw on - and, where two of Equity.COMPANIES (the sectors... |
| 9751 | 19 | `static Map<String, String> distinctCuts(String[] keys, java.util.function.BiFunction<String, Integer, String> cut)` | Each key's cut, `cut.apply(key, extra)`, its `extra` raised a step at a time for every key whose cut another shares, until no two are alike - or the cuts stop growing, after a key's whole length (0.7.136). |
| 9782 | 17 | `static String creditEra(Game g)` | The business economy at a checkpoint, on one line: per sector its cash, write-downs and months of ban left, then hunger and the shelf. |
| 9808 | 33 | `static String bankEra(Game g)` | The bank as a business at a checkpoint, on one line (0.7.7): its price build-up at the dial - funds-transfer price, running costs, expected loss and capital charge, adding to prime - then what it paid savers and what ... |
| 9843 | 7 | `static double depositBeta()` | The run's deposit rate regressed on the dial: the share of a move in the policy rate savers saw, over every month. |
| 9851 | 57 | `static String era(Game g, String label)` |  |

### THE DOOR FOR ui.UiProbe (UP1, 2026-10-23) (lines 9909-11174)

| line | len | member | says |
|---:|---:|---|---|
| 9937 | 3 | `public static Game probeCity(GameFiles files, String earthSpot)` | For ui.UiProbe: the city main() founds - Danzik on the flag's preset, or the real Earth round {@code earthSpot} when it is not null - with the first builds and six months played, on {@code files}. |
| 9946 | 3 | `public static Game probeTodayCity(GameFiles files, String earthSpot)` | ...today's city, whatever -Dplaytest.founded says (R1g): for the harnesses whose subject is today's city, every discovery known at the founding and its equipment fitted, or a moment written on today's played path (Kep... |
| 9950 | 34 | `private static Game probeFounded(GameFiles files, Founding city)` |  |
| 9990 | 27 | `public static void probePlay(Game g, int toMonth)` | For ui.UiProbe: the playtest's loop (long skips, the advisor's looks and moves) played on {@code g} until it reaches {@code toMonth}; each month is timed for probeMonthMs(). |
| 10019 | 8 | `public static double probeMonthMs(int from, int to)` | For ui.UiProbe: the mean model month, in milliseconds, over the months from (inclusive) to (exclusive) that probePlay() has timed; NaN when none. |
| 10028 | 8 | `private static void probeRun(Game g, int months)` |  |
| 10037 | 7 | `static String money(double v)` |  |
| 10054 | 9 | `static void cleanUp(Path root)` | Deletes a scratch tree, as far as it can, and never throws. |
| 10079 | 1095 | **type** `static final class MoneyFixtures` | Money is conserved: every dollar that leaves a pool arrives in another, or crosses the city's boundary in a way the audit can name. |
| 10083 | 4 | `static void assertTrue(String label, boolean ok)` _(in LongPlaytest.MoneyFixtures)_ |  |
| 10088 | 5 | `static void quietly(Runnable work)` _(in LongPlaytest.MoneyFixtures)_ |  |
| 10094 | 6 | `static BuildingsTemplate t(Game g, String name)` _(in LongPlaytest.MoneyFixtures)_ |  |
| 10109 | 7 | **type** `static final class HouseholdsRun` _(in LongPlaytest.MoneyFixtures)_ | The households' identity (HL1) over one play(): the months struck, the worst, the ones that did not close, and how often each own line fired. |
| 10119 | 3 | `static boolean householdsClose(MoneyAudit.Households h)` _(in LongPlaytest.MoneyFixtures)_ | The households' identity closes by the test the pools' does (LongPlaytest.audit()): a cent, or a part in ten million of what moved. |
| 10124 | 3 | `static boolean closes(double residual, MoneyAudit.Households h)` _(in LongPlaytest.MoneyFixtures)_ | The same test for a residual that is not the households' own: `residual` read against what the month moved, a cent or a part in ten million. |
| 10135 | 34 | **type** `static final class OldMetalTransit` _(in LongPlaytest.MoneyFixtures)_ | HL1's old-metal fixtures, press by press: what a yard's pending ledger holds of the households' old metal at the press's end (MoneyAudit.oldMetalInTransit(): in their savings, not yet out of the pools) and how the hou... |
| 10145 | 4 | `OldMetalTransit(Game city)` _(in LongPlaytest.MoneyFixtures.OldMetalTransit)_ | Read once the yard is built and before the first press: the amount in transit then is the first press's opening figure. |
| 10151 | 12 | `void pressed()` _(in LongPlaytest.MoneyFixtures.OldMetalTransit)_ | Read at the end of every press. |
| 10165 | 3 | `double residualWithoutCarrier()` _(in LongPlaytest.MoneyFixtures.OldMetalTransit)_ | The residual of the press the amount moved most in, had the carrier not been counted. |
| 10171 | 32 | `static MoneyAudit.Result play(String label, Game g, int months, boolean verbose)` _(in LongPlaytest.MoneyFixtures)_ | Runs `months` and returns the worst relative residual seen, printing the worst month. |
| 10205 | 27 | `static Game upkeepCity(GameFiles files, boolean office)` _(in LongPlaytest.MoneyFixtures)_ | HL1's fixture: a played city with care, schools, police, a bus network and three bank branches (the bank's charter is exempt from its operating cost) put up for the last month and held, and Contact Centres if `office`. |
| 10239 | 26 | `static Game foundingCity(GameFiles files)` _(in LongPlaytest.MoneyFixtures)_ | HL1's bond fixture: section 1's founding city rebuilt (the build list the first play() of this file starts from) and played 120 months, the town whose sectors have issued bonds the households hold, and whose household... |
| 10267 | 4 | `static double upkeepBills(Game c)` _(in LongPlaytest.MoneyFixtures)_ | The five upkeeps the treasury paid and the bank's operating cost, each off the getter the audit reads (Game.buyUpkeep()). |
| 10272 | 901 | `static void run(String[] args)` _(in LongPlaytest.MoneyFixtures)_ |  |

