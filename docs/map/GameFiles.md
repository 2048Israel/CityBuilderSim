# GameFiles.java - 1,636 lines · 132 methods · 18 constants · model

`ham/citybuildersim/GameFiles.java` - generated 2026-12-17 by CodeMap; line numbers are as of that run.

> Where the game keeps its files, and how it writes them.
> 
> WHY THIS EXISTS AT ALL
> 
> The save path used to be a literal - Path.of(userHome, "YourGame", "save.json")
> - written out FOUR separate times: in DataSave, in HistorySave, in
> Game.loadGame() and in Game.loadHistory(). Four copies of one fact is three
> chances to change it in three places and forget the fourth, and the failure
> mode is the nastiest kind: the game saves happily to one folder and loads an
> older file from another, so a player loses hours and nothing anywhere reports
> an error.
> 
> WHY NOT user.home/YourGame
> 
> "YourGame" is a tutorial placeholder, and dropping a folder straight into
> someone's home directory is the kind of thing people notice and resent. More
> practically, Steam Cloud syncs from a fixed set of known roots - %APPDATA%
> among them - and a bare folder in the home root is not one of them, so saves
> kept there could never be synced.
> 
> So: %APPDATA%\CityBuilderSim on Windows, and the equivalent convention on the
> other two platforms, because getting this right once is cheaper than
> discovering it after players have saves worth keeping.
> 
> THE OLD FOLDER IS NOT DELETED
> 
> migrateLegacy() COPIES the old files across and leaves the originals exactly
> where they were. A migration that moves files is a migration that can destroy
> a save if it half-runs, and the disk cost of leaving a few kilobytes behind is
> nothing against the cost of being wrong.
> 
> WRITING
> 
> write() never writes over a good save. It writes a .tmp beside the target,
> copies the existing save to .bak, and only then swaps the .tmp into place -
> atomically where the filesystem supports it. If the disk is full or the
> process dies mid-write, the worst case is a stray .tmp file and a save that is
> one autosave old, instead of a truncated file that loads as a corrupt city.

**Uses:** [SavePaths](SavePaths.md) (58), [OptionalReads](OptionalReads.md) (27), [SavedHistory](SavedHistory.md) (25), [Recording](Recording.md) (9), [SavedBackups](SavedBackups.md) (6), [SaveHeader](SaveHeader.md) (6), [SavedTimeline](SavedTimeline.md) (6), [SavedGenerations](SavedGenerations.md) (6), [DataSave](DataSave.md) (4), [SaveConversions](SaveConversions.md) (3), [Game](Game.md) (2), [HistorySave](HistorySave.md) (2), [PendingHistories](PendingHistories.md) (2), [TempDirs](TempDirs.md) (1)

**Used by (299):** [AgricultureCheck](AgricultureCheck.md), [AlertsCheck](AlertsCheck.md), [ArrivalMixCheck](ArrivalMixCheck.md), [AshbourneCheck](AshbourneCheck.md), [AuctionCheck](AuctionCheck.md), [AutoBuildCheck](AutoBuildCheck.md), [BankCheck](BankCheck.md), [BankFailureCheck](BankFailureCheck.md), [BankRulesCheck](BankRulesCheck.md), [BankStanceCheck](BankStanceCheck.md), [BasketYearCheck](BasketYearCheck.md), [BondCheck](BondCheck.md), [BondPremiumCheck](BondPremiumCheck.md), [BooksPanelCheck](BooksPanelCheck.md), [BorrowCheck](BorrowCheck.md), [BorrowScreenCheck](BorrowScreenCheck.md), [BridgeCheck](BridgeCheck.md), [BuildAdviceCheck](BuildAdviceCheck.md), [BuildCardCheck](BuildCardCheck.md), [BuildMenuCheck](BuildMenuCheck.md), [BuildingStackCheck](BuildingStackCheck.md), [BusinessServicesCheck](BusinessServicesCheck.md), [BuybackCheck](BuybackCheck.md), [CalendarCheck](CalendarCheck.md), [CallCheck](CallCheck.md), [CapitalFlowCheck](CapitalFlowCheck.md), [CapitalGainsCheck](CapitalGainsCheck.md), [CarCheck](CarCheck.md), [CardCheck](CardCheck.md), [CarryTradeCheck](CarryTradeCheck.md), [CausesOfDeathCheck](CausesOfDeathCheck.md), [CentralBankCheck](CentralBankCheck.md), [CentralBankCostCheck](CentralBankCostCheck.md), [CentralBankPaceCheck](CentralBankPaceCheck.md), [CentralBankStatementCheck](CentralBankStatementCheck.md), [ChainViewCheck](ChainViewCheck.md), [ChartCheck](ChartCheck.md), [ChildcareCheck](ChildcareCheck.md), [CityBuilderSim](CityBuilderSim.md), [ClockCheck](ClockCheck.md), [CoalMiningCheck](CoalMiningCheck.md), [ConsoleBench](ConsoleBench.md), [ConstructionControlCheck](ConstructionControlCheck.md), [ConstructionPageCheck](ConstructionPageCheck.md), [ConstructionTrapCheck](ConstructionTrapCheck.md), [CopperBufferCheck](CopperBufferCheck.md), [CopperMiningCheck](CopperMiningCheck.md), [CopperRefiningCheck](CopperRefiningCheck.md), [CpiCoverageFinding](CpiCoverageFinding.md), [CpiReferenceFinding](CpiReferenceFinding.md), [CreditCheck](CreditCheck.md), [CreditCrunchCheck](CreditCrunchCheck.md), [CrimeCheck](CrimeCheck.md), [CurrencyCheck](CurrencyCheck.md), [CurrencyRegimeCheck](CurrencyRegimeCheck.md), [CurveCheck](CurveCheck.md), [DataSave](DataSave.md), [DeathCareFirstCheck](DeathCareFirstCheck.md), [DeathRecordCheck](DeathRecordCheck.md), [DebtExchangeCheck](DebtExchangeCheck.md), [DemoCapCheck](DemoCapCheck.md), [DenominationCheck](DenominationCheck.md), [DeterminismCheck](DeterminismCheck.md), [DiscoveryCheck](DiscoveryCheck.md), [DistressBleedCheck](DistressBleedCheck.md), [DrawnEdgeCheck](DrawnEdgeCheck.md), [ER1Check](ER1Check.md), [EarthFoundingCheck](EarthFoundingCheck.md), [EducationCheck](EducationCheck.md), [EquipmentCheck](EquipmentCheck.md), [EquityCheck](EquityCheck.md), [EssentialWorksCheck](EssentialWorksCheck.md), [ExchangeCheck](ExchangeCheck.md), [ExchangeRateCheck](ExchangeRateCheck.md), [ExpectationsCheck](ExpectationsCheck.md), [FarmlandReserveCheck](FarmlandReserveCheck.md), [FinancesPanelCheck](FinancesPanelCheck.md), [FirstHourCheck](FirstHourCheck.md), [FitoutCheck](FitoutCheck.md), [FittingCheck](FittingCheck.md), [FloatLinkCheck](FloatLinkCheck.md), [FollowBench](FollowBench.md), [FoodIndustryCheck](FoodIndustryCheck.md), [FoodProcessingCheck](FoodProcessingCheck.md), [ForeignCheck](ForeignCheck.md), [ForeignChoiceCheck](ForeignChoiceCheck.md), [ForeignCrewsCheck](ForeignCrewsCheck.md), [ForeignDebtCheck](ForeignDebtCheck.md), [ForestryCheck](ForestryCheck.md), [Forms1900Check](Forms1900Check.md), [FoundingSchoolsCheck](FoundingSchoolsCheck.md), [FoundingYardCheck](FoundingYardCheck.md), [FrameCheck](FrameCheck.md), [FreightViewCheck](FreightViewCheck.md), [FundCheck](FundCheck.md), [FundLedgerCheck](FundLedgerCheck.md), [FundingPageCheck](FundingPageCheck.md), [Game](Game.md), [GameLog](GameLog.md), [GamePrefs](GamePrefs.md), [GapOrderCheck](GapOrderCheck.md), [GdpCheck](GdpCheck.md), [GoldMiningCheck](GoldMiningCheck.md), [GoldStandardCheck](GoldStandardCheck.md), [GovernmentPlayerCheck](GovernmentPlayerCheck.md), [GovernmentViewCheck](GovernmentViewCheck.md), [GroceryCheck](GroceryCheck.md), [GroundInputCheck](GroundInputCheck.md), [GroundSkipCheck](GroundSkipCheck.md), [HarbourRenders](HarbourRenders.md), [HaulageCheck](HaulageCheck.md), [HealthCheck](HealthCheck.md), [HeldQuotesCheck](HeldQuotesCheck.md), [HistoryCheck](HistoryCheck.md), [HistoryInstallFailure](HistoryInstallFailure.md), [HistorySave](HistorySave.md), [HistoryScreen](HistoryScreen.md), [HoldersCheck](HoldersCheck.md), [HomeMarketCheck](HomeMarketCheck.md), [HomePowerCheck](HomePowerCheck.md), [HomeRailCheck](HomeRailCheck.md), [HouseholdCheck](HouseholdCheck.md), [HouseholdFlowCheck](HouseholdFlowCheck.md), [HouseholdMemoryCheck](HouseholdMemoryCheck.md), [HouseholdStageCheck](HouseholdStageCheck.md), [HousingCheck](HousingCheck.md), [HousingChoiceCheck](HousingChoiceCheck.md), [HousingDoorCheck](HousingDoorCheck.md), [HousingInventoryCheck](HousingInventoryCheck.md), [HousingMarketCheck](HousingMarketCheck.md), [HousingViewCheck](HousingViewCheck.md), [HungerCheck](HungerCheck.md), [HydroCheck](HydroCheck.md), [HydrogenSteelCheck](HydrogenSteelCheck.md), [Inbox](Inbox.md), [InboxCheck](InboxCheck.md), [IndustryViewCheck](IndustryViewCheck.md), [InfrastructureCheck](InfrastructureCheck.md), [InterestAbroadCheck](InterestAbroadCheck.md), [InvestCheck](InvestCheck.md), [IslandLinkCheck](IslandLinkCheck.md), [IssueCapCheck](IssueCapCheck.md), [KeptBench](KeptBench.md), [KeptCheck](KeptCheck.md), [KeptPaperFixture](KeptPaperFixture.md), [KeptTimingCheck](KeptTimingCheck.md), [LabourCheck](LabourCheck.md), [LandCheck](LandCheck.md), [LandClassCheck](LandClassCheck.md), [LandClassRenders](LandClassRenders.md), [LandNationsCheck](LandNationsCheck.md), [LandlordPortCheck](LandlordPortCheck.md), [LandmassCheck](LandmassCheck.md), [LargeExposureCheck](LargeExposureCheck.md), [LaunchNoteCheck](LaunchNoteCheck.md), [LongPlaytest](LongPlaytest.md), [LuxuryRetailCheck](LuxuryRetailCheck.md), [ManufacturingCheck](ManufacturingCheck.md), [MapCheck](MapCheck.md), [MapHooksCheck](MapHooksCheck.md), [MarketClearCheck](MarketClearCheck.md), [MaterialsCheck](MaterialsCheck.md), [MiningCheck](MiningCheck.md), [ModernEngineeringCheck](ModernEngineeringCheck.md), [ModernRowsCheck](ModernRowsCheck.md), [MonetaryCheck](MonetaryCheck.md), [MoneyDatesCheck](MoneyDatesCheck.md), [MoneyPagesCheck](MoneyPagesCheck.md), [MoneyReformCheck](MoneyReformCheck.md), [MoneySignCheck](MoneySignCheck.md), [MoneyWordsCheck](MoneyWordsCheck.md), [MortgageCheck](MortgageCheck.md), [NeedsBarCheck](NeedsBarCheck.md), [NewGameCheck](NewGameCheck.md), [NewUnitCheck](NewUnitCheck.md), [NightPictures](NightPictures.md), [Notice](Notice.md), [OilCheck](OilCheck.md), [OilViewCheck](OilViewCheck.md), [OpeningPolicies](OpeningPolicies.md), [OpeningPoliciesCheck](OpeningPoliciesCheck.md), [OptionalReads](OptionalReads.md), [OrderDoorCheck](OrderDoorCheck.md), [OrderSearchCheck](OrderSearchCheck.md), [OutsideCheck](OutsideCheck.md), [OwnerCheck](OwnerCheck.md), [PackageCheck](PackageCheck.md), [PagePictures](PagePictures.md), [PanelPagesCheck](PanelPagesCheck.md), [ParkingCheck](ParkingCheck.md), [PartnersCheck](PartnersCheck.md), [PassThroughCheck](PassThroughCheck.md), [PendingHistories](PendingHistories.md), [PlanCheck](PlanCheck.md), [PlaytestFixCheck](PlaytestFixCheck.md), [PolicyCheck](PolicyCheck.md), [PolicyOpenCheck](PolicyOpenCheck.md), [PolicyPagesCheck](PolicyPagesCheck.md), [PolicyPreviewCheck](PolicyPreviewCheck.md), [PopulationCheck](PopulationCheck.md), [PortCheck](PortCheck.md), [PowerDrawCheck](PowerDrawCheck.md), [PowerFloorCheck](PowerFloorCheck.md), [PowerPlantsCheck](PowerPlantsCheck.md), [PowerPriceCheck](PowerPriceCheck.md), [PowerWiresCheck](PowerWiresCheck.md), [PriceLevelCheck](PriceLevelCheck.md), [PrizeCheck](PrizeCheck.md), [PromisesFlowCheck](PromisesFlowCheck.md), [PublicLicenceCheck](PublicLicenceCheck.md), [QuarryingCheck](QuarryingCheck.md), [RES5Check](RES5Check.md), [RailCheck](RailCheck.md), [RailDepotCheck](RailDepotCheck.md), [RankingsCheck](RankingsCheck.md), [RankingsScreen](RankingsScreen.md), [RateRuleCheck](RateRuleCheck.md), [ReadPathCheck](ReadPathCheck.md), [RealDollarCheck](RealDollarCheck.md), [RecipeCheck](RecipeCheck.md), [Recording](Recording.md), [RefineryCheck](RefineryCheck.md), [RefineryViewCheck](RefineryViewCheck.md), [ReformDials](ReformDials.md), [ReformFields](ReformFields.md), [ReformFlowTwin](ReformFlowTwin.md), [ReformPanelTwin](ReformPanelTwin.md), [ReformPayments](ReformPayments.md), [ReformTwin](ReformTwin.md), [ReloadCheck](ReloadCheck.md), [ReplayCheck](ReplayCheck.md), [ReplayCity](ReplayCity.md), [ReplayMoveProbe](ReplayMoveProbe.md), [ResearchCheck](ResearchCheck.md), [ResearchViewCheck](ResearchViewCheck.md), [RestaurantsCheck](RestaurantsCheck.md), [RestructureCheck](RestructureCheck.md), [RoadCheck](RoadCheck.md), [RobustnessCheck](RobustnessCheck.md), [RunRenders](RunRenders.md), [RunWorksCheck](RunWorksCheck.md), [SankeyCheck](SankeyCheck.md), [SankeyPaneSections](SankeyPaneSections.md), [SaveCompatibilityCheck](SaveCompatibilityCheck.md), [SaveConversions](SaveConversions.md), [SaveDump](SaveDump.md), [SaveFileCheck](SaveFileCheck.md), [SaveSafetyCheck](SaveSafetyCheck.md), [SaveSlotCheck](SaveSlotCheck.md), [SaveWriter](SaveWriter.md), [SavedBackups](SavedBackups.md), [SavedCities](SavedCities.md), [SavedGenerations](SavedGenerations.md), [SavedHistory](SavedHistory.md), [SavedTimeline](SavedTimeline.md), [ScaleCheck](ScaleCheck.md), [SectorFlowCheck](SectorFlowCheck.md), [SectorPictureCheck](SectorPictureCheck.md), [SectorStatementCheck](SectorStatementCheck.md), [SectorsViewCheck](SectorsViewCheck.md), [ShadowBasket](ShadowBasket.md), [ShortSellingCheck](ShortSellingCheck.md), [SicknessCheck](SicknessCheck.md), [SkipReportCheck](SkipReportCheck.md), [SlopeCheck](SlopeCheck.md), [SlopeRenders](SlopeRenders.md), [SoundCheck](SoundCheck.md), [StaffingDrawCheck](StaffingDrawCheck.md), [StaffingTieCheck](StaffingTieCheck.md), [StepsCheck](StepsCheck.md), [SubstationCheck](SubstationCheck.md), [SulphideLeachCheck](SulphideLeachCheck.md), [SupplierCreditCheck](SupplierCreditCheck.md), [TownGridCheck](TownGridCheck.md), [TradeBandCheck](TradeBandCheck.md), [TradeCostCheck](TradeCostCheck.md), [TreasuryCheck](TreasuryCheck.md), [TruckRouteCheck](TruckRouteCheck.md), [UiProbe](UiProbe.md), [UiSteadyCheck](UiSteadyCheck.md), [UndemandedFeedCheck](UndemandedFeedCheck.md), [UserInterface](UserInterface.md), [VanCheck](VanCheck.md), [Village1900Check](Village1900Check.md), [WageLadderCheck](WageLadderCheck.md), [WantedPostsCheck](WantedPostsCheck.md), [WaterCheck](WaterCheck.md), [WaterFirstCheck](WaterFirstCheck.md), [WaterPowerCheck](WaterPowerCheck.md), [WaterStaffCheck](WaterStaffCheck.md), [WellCheck](WellCheck.md), [WholesaleFundingCheck](WholesaleFundingCheck.md), [WoodProductsCheck](WoodProductsCheck.md), [WorksFinanceCheck](WorksFinanceCheck.md), [WorldMoneysCheck](WorldMoneysCheck.md), [YearBookCheck](YearBookCheck.md), [YoungBankCheck](YoungBankCheck.md), [ZoningCheck](ZoningCheck.md), [ZoningViewCheck](ZoningViewCheck.md)

## Sections

| line | section |
|---:|---|
| 69 | · slots |
| 195 | · locations |
| 397 | · migration |
| 460 | · reading |
| 1201 | · writing |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 64 | `GameFiles.APP_NAME` | `"CityBuilderSim"` |  |
| 66 | `GameFiles.SAVE_FILE` | `"save.json"` |  |
| 67 | `GameFiles.HISTORY_FILE` | `"history.json"` |  |
| 81 | `GameFiles.SLOT_COUNT` | `10` |  |
| 82 | `GameFiles.AUTOSAVE_SLOT` | `0` |  |
| 83 | `GameFiles.SAVES_FOLDER` | `"saves"` |  |
| 86 | `GameFiles.RECORDINGS_FOLDER` | `"recordings"` | The folder, beside saves/, that holds one folder per recorded city (TR1): a recording's file can never be a slot's. |
| 89 | `GameFiles.LEGACY_FOLDER` | `"YourGame"` | The folder the game used before this class existed. |
| 108 | `GameFiles.RECORDING_TRIMS_KEPT` | `32` | At most this many explicitly rewound recording namespaces retain in-memory tail-trim permission. |
| 121 | `GameFiles.WRITE_LOCKS` | `new ConcurrentHashMap<>()` | Acquire this before opening a lock channel: closing another channel can release a process's OS lock. |
| 124 | `GameFiles.RECORDING_HISTORY_LOCK` | `new ReentrantLock()` | Graph checkpoints alone share this bounded mutex; monthly recording files add no locks or cached entries. |
| 127 | `GameFiles.WRITE_LOCK_WAIT_MILLIS` | `1_000` | Maximum shared wait for contended JVM and OS locks, in milliseconds; free locks are always tried. |
| 266 | `GameFiles.PICTURE_PUBLICATION` | `new ReentrantLock()` | Only publishers take this lock. |
| 530 | `GameFiles.AUTOSAVE_UNREADABLE` | `"The autosave could not be read just now, so the game cannot tell whether it ...` | What the window is told when slot 0 holds a file this game could not read just now (REV-SVS1 #3). |
| 559 | `GameFiles.WRITE_STAMPS` | `java.util.Set.of("savePairToken", "savedAt", "gameVersion", "slotName", "time...` | The top-level keys every write stamps afresh into a city file or its history (SaveWriter.Job, Game.fillSave, SavedTimeline): the write's token, when and by which build, the slot's name, the timeline stamps. |
| 1501 | `GameFiles.SWAP_RETRIES` | `10` | Times a swap is tried again when Windows refuses it because another handle has the file open: a reader, an antivirus scan, the indexer (LB3's gate review). |
| 1504 | `GameFiles.SWAP_RETRY_MS` | `50` | The wait before each of those tries, in milliseconds: the ten cover half a second, long enough for a reader or a scan to let go, short enough that a write that cannot land says so. |
| 1507 | `GameFiles.WAITED` | `new java.util.concurrent.atomic.AtomicInteger()` | Swaps refused at first that landed on a later try, since the program started; each is in the log too (SaveSlotCheck 7d counts them). |

## Fields (state)

| line | field | says |
|---:|---|---|
| 91 | `private final Path directory` |  |
| 92 | `private final Path legacyDirectory` |  |
| 93 | `private final java.util.concurrent.ConcurrentMap<Path, LoadProtection> loadProtections` |  |
| 94 | `private final ThreadLocal<SavedBackups.Plan> nativeBackups` |  |
| 95 | `private final ThreadLocal<SavedHistory.Coverage> nativeCoverage` |  |
| 106 | `private final java.util.concurrent.ConcurrentMap<SavedHistory.Reference, String> interpretedHistoryHashes` | One parsed interpretation per accepted converted source; ordinary repeated autosaves only verify its forced native file. |
| 109 | `private final java.util.LinkedHashMap<Path, TrimAuthority> recordingTrims` |  |
| 138 | `final List<Path> targets` |  |
| 139 | `final List<ConversionOriginal> originals` |  |
| 140 | `final List<Path> missing` |  |
| 141 | `final List<Path> unavailable` |  |
| 142 | `boolean kept` |  |
| 158 | `final String hash` |  |
| 159 | `final Path file` |  |
| 160 | `Path original` |  |
| 161 | `String originalHash` |  |
| 1211 | `public final boolean ok` |  |
| 1212 | `public final Path file` |  |
| 1213 | `public final String error` |  |
| 1219 | `public final String historyError` | Why the history beside this save could not be written (UP6, LB3-S), or null when it was or none was written. |
| 1222 | `public final boolean unchanged` | This attempt was refused before its write action began; it changed no save files. |
| 1228 | `public final boolean tryAgainHelps` | Whether the same save asked again could land (SVS1 REV #8): false when nothing a retry does can change it - autosaves are off since a month failed - so the window leaves "Try again" out. |
| 1229 | `final List<OptionalReads.Issue> optionalIssues` |  |
| 1521 | `static volatile java.util.function.IntConsumer onSwapRefused` | A test seam in the swap's retry (SS2): called on the swap's own thread after each refused try that will be tried again, with the number of tries made so far, before the wait. |
| 1527 | `static volatile java.util.function.Predicate<Path> swapHeldForChecks` | A test seam (SVS1 REV 6): every try of a swap over a file it names is refused as Windows refuses a move over a file a sync program or a scan holds open, on any system, so the retries run out and the write fails as it ... |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 62 | 1575 | **type** `public final class GameFiles` | Where the game keeps its files, and how it writes them. |

### slots (lines 69-194)

| line | len | member | says |
|---:|---:|---|---|
| 97 | 1 | `SavedHistory.Coverage coverage()` |  |
| 98 | 6 | `Result withCoverage(SavedHistory.Coverage proof, java.util.function.Supplier<Result> action)` |  |
| 115 | 1 | **type** `private record TrimSource(Path source, Path original, String hash)` |  |
| 116 | 1 | **type** `private record CapturedHistory(TrimSource source, SavedHistory.Metadata metadata)` |  |
| 117 | 2 | **type** `private record TrimAuthority(String cityId, String timelineId, String token, int cutoff, int firstWriteMont...` |  |
| 130 | 6 | **type** `record ConversionOriginal(Path file, int format, String hash)` | An accepted conversion binds each existing source to its exact format and digest. |
| 131 | 4 | `{ ... }` _(in GameFiles.ConversionOriginal)_ |  |
| 137 | 17 | **type** `private static final class ConversionProtection` |  |
| 143 | 3 | `ConversionProtection(List<Path> targets, List<ConversionOriginal> originals)` _(in GameFiles.ConversionProtection)_ |  |
| 146 | 7 | `ConversionProtection(List<Path> targets, List<ConversionOriginal> originals, List<Path> unavailable)` _(in GameFiles.ConversionProtection)_ |  |
| 155 | 1 | **type** `private record LoadProtection(ConversionProtection conversion, HistoryProtection history)` |  |
| 157 | 7 | **type** `private static final class HistoryProtection` |  |
| 162 | 1 | `HistoryProtection(String hash, Path file)` _(in GameFiles.HistoryProtection)_ |  |
| 165 | 3 | `public GameFiles()` |  |
| 170 | 4 | `GameFiles(Path directory, Path legacyDirectory)` | For tests, which must never touch the real user's save folder. |
| 186 | 8 | `public static GameFiles scratch(String label)` | A throwaway folder for a harness city. |

### locations (lines 195-396)

| line | len | member | says |
|---:|---:|---|---|
| 197 | 1 | `public Path getDirectory()` |  |
| 200 | 1 | `public Path legacyFlatSave()` | The pre-slot single save. |
| 201 | 1 | `public Path legacyFlatHistory()` |  |
| 203 | 1 | `public Path savesDirectory()` |  |
| 206 | 1 | `public Path recordingsDirectory()` | Where the recordings are (TR1): one folder a recorded city, named by its id (Recording). |
| 209 | 1 | `public Path requestedSaveFile(int slot)` | Requested label only: no filesystem access, write authority or queue identity. |
| 211 | 1 | `public Path saveFile(int slot)` |  |
| 214 | 1 | `public Path nightFile(int slot)` | A disposable preview beside the save. |
| 220 | 16 | `private static boolean samePair(Path file, String token) throws IOException` | A Windows reader of the city by its live name can prevent the writer replacing it. |
| 237 | 10 | `private static boolean readPair(Path file, String token) throws IOException` |  |
| 250 | 4 | `public boolean currentPicture(int slot, String token)` | A pin can have been drawn before this slot was deleted or replaced. |
| 257 | 6 | `public void publishPicture(int slot, String token, byte[] picture)` | A disposable picture never takes the slot's timed JVM or OS write lock. |
| 268 | 22 | `private void installPicture(int slot, String token, byte[] picture) throws IOException` |  |
| 292 | 4 | `void retirePicture(int slot)` | Called after releasing the save locks and before releasing the new picture. |
| 297 | 1 | `public Path historyFile(int slot)` |  |
| 305 | 1 | `public Path mapFile(int slot)` | The slot's city map, beside its save (0.7.60, batch J3): slot-NN-map.bin, the districts' counts deflated (CityMap's sidecar). |
| 317 | 1 | `public Path yearBookFile()` | THE YEAR BOOK AND THE DECADE BOOK |
| 318 | 1 | `public Path decadeBookFile()` |  |
| 326 | 1 | `public Path yearBookCsv()` | ...AND THEIR TABLES AS CSV (0.7.16), beside them under the same stem: each book's main table, and its WITHIN table of the [~] columns' worst and best months. |
| 327 | 1 | `public Path yearBookWithinCsv()` |  |
| 328 | 1 | `public Path decadeBookCsv()` |  |
| 329 | 1 | `public Path decadeBookWithinCsv()` |  |
| 335 | 3 | `private static String stem(int slot)` | Zero-padded, so the folder sorts the way a person reads it and slot 10 does not land between 1 and 2. |
| 339 | 3 | `public static boolean isValidSlot(int slot)` |  |
| 344 | 3 | `public static String slotLabel(int slot)` | "Autosave", "Slot 1"... |
| 348 | 7 | `public static Path defaultDirectory()` |  |
| 356 | 3 | `public static Path defaultLegacyDirectory()` |  |
| 368 | 24 | `static Path resolveDirectory(String osName, String appData, String xdgDataHome, String userHome)` | The convention for each platform, as a pure function of its inputs. |
| 393 | 3 | `private static boolean notBlank(String s)` |  |

### migration (lines 397-459)

| line | len | member | says |
|---:|---:|---|---|
| 408 | 4 | `public List<String> migrateLegacy()` | Brings saves over from the old folder. |
| 413 | 30 | `private List<String> migrateLegacyInputs() throws IOException` |  |
| 444 | 15 | `private void copyIfAbsent(Path from, Path to, String description, List<String> copied)` |  |

### reading (lines 460-1200)

| line | len | member | says |
|---:|---:|---|---|
| 470 | 6 | `public SaveHeader readHeader(int slot)` | Reads just enough of a slot to label it, or null if the slot is empty. |
| 479 | 3 | `public boolean slotIsEmpty(int slot)` | No file at all. |
| 497 | 3 | `public boolean slotIsUnreadable(int slot)` | True when a slot holds a file the game cannot make sense of. |
| 502 | 4 | `public boolean slotIsLoadable(int slot)` | Loadable: something is there, and it can be read. |
| 524 | 4 | **type** `public record AutosaveToKeep(SaveHeader onlyCopy, String unreadable, String generation)` | What the window is told before another city's autosaves take slot 0: the autosave's city when the autosave is its only copy, or why slot 0 could not be read (REV-SVS1 #3: a file held by a sync program for a moment rea... |
| 526 | 1 | `public boolean nothingToKeep()` _(in GameFiles.AutosaveToKeep)_ | Nothing to ask: no file, one from a newer build's format (SAVE1 keeps its bytes), or a city a numbered slot holds whole. |
| 537 | 9 | `public AutosaveToKeep autosaveOnlyCopy()` | The autosave's city when the autosave is its only copy: slot 0 holds a city this build can open, and no numbered slot holds it whole (keepsWhole). |
| 564 | 7 | `boolean keepsWhole(int slot, SaveHeader autosave)` | Whether numbered slot {@code slot} holds the autosave's city whole: the same city, loadable here, its city and history the autosave's apart from WRITE_STAMPS. |
| 573 | 16 | `static boolean sameApartFromStamps(Path a, Path b) throws IOException` | Two JSON objects the same key for key, in the same order, apart from the top-level WRITE_STAMPS; two absent files are the same. |
| 591 | 8 | `private static String nextUnstamped(com.google.gson.stream.JsonReader r) throws IOException` | The next top-level key that is not a write's stamp (its value skipped), or null at the object's end. |
| 601 | 19 | `private static boolean sameValue(com.google.gson.stream.JsonReader a, com.google.gson.stream.JsonReader b) throws IOException` | One value of each reader, token for token: numbers as written, so a figure that differs in its last digit differs. |
| 622 | 4 | `public int firstEmptySlot()` | The first numbered slot with nothing in it, or -1 when all of them hold something. |
| 628 | 3 | `static Path conversionOriginal(Path file, int format, byte[] bytes)` | An immutable original, identified by its source format and bytes, survives every later rolling .bak. |
| 632 | 7 | `static String byteHash(byte[] bytes)` |  |
| 640 | 3 | `static Path conversionOriginal(Path file, int format, String hash)` |  |
| 645 | 18 | `private Path retainedConversionOriginal(Path history, String hash) throws IOException` | A restart can rediscover exact converted bytes only in this history's own immutable namespace. |
| 665 | 11 | `static String fileHash(Path path) throws IOException` | A streaming digest keeps old cities out of byte arrays even when preserving their originals. |
| 678 | 6 | `void preserveConversionOriginal(Path file, int format, String hash) throws IOException` | Preserve precisely the input already parsed, refusing a changed or unreadable source. |
| 685 | 18 | `private void preserveFileOriginal(Path file, Path original, String hash) throws IOException` |  |
| 705 | 3 | `void acceptLoadProtection(int slot, List<ConversionOriginal> originals, boolean unreadableHistory, String historyHash)` | Replace a slot's protection only after full validation and read-only source verification. |
| 709 | 12 | `void acceptLoadProtection(int slot, List<ConversionOriginal> originals, boolean unreadableHistory, String historyHash, List<Pat...` |  |
| 723 | 15 | `void acceptNativeLoadProtection(int slot, List<ConversionOriginal> originals, boolean unreadableHistory, String historyHash, Li...` | Native optional sidecar locations may be unavailable; the city still opens with a strict future overwrite obligation. |
| 739 | 1 | `private Path requiredCityTarget(int slot)` |  |
| 742 | 4 | `private OptionalReads.Outcome<List<Path>> nativeProtectionLocations(int slot, boolean conversion)` |  |
| 748 | 4 | `void clearUnreadableHistory(int slot)` | A verified safe history reload supersedes its old digest, retaining any conversion obligation. |
| 754 | 9 | `void protectUnreadableHistory(int slot, String hash)` | Register a successful graph-recovery load without requiring its source folder to be writable. |
| 764 | 14 | `private List<CapturedHistory> captureHistories(Path history, boolean gzip) throws IOException` |  |
| 779 | 3 | `private CapturedHistory captureCurrentHistory(Path history, boolean gzip) throws IOException` |  |
| 784 | 3 | `private CapturedHistory captureBackup(Path history, Path source, boolean gzip)` |  |
| 788 | 10 | `private CapturedHistory captureHistory(Path history, Path source, boolean gzip) throws IOException` |  |
| 799 | 12 | `private static TrimAuthority trimAuthority(DataSave city, int cutoff, int firstWriteMonth, List<CapturedHistory> captured)` |  |
| 812 | 4 | `private void preserveTrimSources(List<TrimSource> originals) throws IOException` |  |
| 817 | 4 | `private static void verifyTrimInputs(List<TrimSource> originals) throws IOException` |  |
| 822 | 8 | `private void preserveTrimAuthority(TrimAuthority trim) throws IOException` |  |
| 832 | 28 | `Result withRecordingRewind(Path folder, int month, DataSave city, java.util.function.Supplier<Result> action, Runnable onTimeli...` | Explicit rewind keeps both complete graph generations durably before any future month is removed. |
| 861 | 17 | `private boolean permitsFutureTrim(Path target, Path priorFile, SavedHistory.Metadata next, SavedHistory.Metadata prior) throws ...` |  |
| 880 | 25 | `private synchronized void preserveBeforeWrite(Path file) throws IOException` | Every writer discovers old on-disk targets and completes source obligations before touching a target or invoking its body. |
| 907 | 3 | `Result writeCity(int slot, DataSave city, java.util.function.Consumer<String> stage, Body body)` | The first city replacement carries its native accepted prefix and preserves both displaced branches. |
| 911 | 22 | `Result writeCity(int slot, DataSave city, java.util.function.Consumer<String> stage, Body body, SavedGenerations.Publication pu...` |  |
| 934 | 3 | `private void preserveOrigin(int slot, SavedTimeline.Origin origin) throws IOException` |  |
| 938 | 4 | `private void preserveNeededOrigin(int slot, SavedTimeline.Origin origin) throws IOException` |  |
| 944 | 19 | `void preserveOrigin(Path history, SavedTimeline.Origin origin) throws IOException` | Native branch proof is installed in each slot or recording namespace before its city lands. |
| 965 | 4 | `void preflightHistory(int slot, HistorySave history) throws IOException` | Refuse a destructive same-branch axis replacement before its city can land. |
| 970 | 3 | `void protectPendingHistory(int slot, SavedHistory.Metadata next) throws IOException` |  |
| 974 | 5 | `void preserveBackupHistory(int slot, Path source, String hash) throws IOException` |  |
| 980 | 8 | `boolean trustedLegacyBackup(int slot, SavedHistory.Metadata city, SavedHistory.Metadata history)` |  |
| 989 | 6 | `Result withNativeBackups(int slot, HistorySave incoming, java.util.function.Supplier<Result> action)` |  |
| 996 | 11 | `Result installNativeHistory(int slot, SavedGenerations.StagedHistory staged)` |  |
| 1009 | 31 | `private void preserveInterpretedHistory(int slot, SavedHistory.Reference source) throws IOException` | A full converted alternative needs a current-schema immutable interpretation before its raw source can be displaced. |
| 1041 | 11 | `private void preserveDisplacedHistory(Path history, boolean gzip, String cityId, String timelineId, String token) throws IOExce...` |  |
| 1054 | 21 | `private void discoverHistoryProtection(Path target) throws IOException` | Rediscover quarantined native history after a restart or a write through another GameFiles instance. |
| 1077 | 27 | `private void discoverConversionProtection(Path target) throws IOException` | A fresh GameFiles must protect an old destination even if this city was loaded or saved elsewhere. |
| 1106 | 15 | `private static int rawSourceFormat(Path city) throws IOException` | Read only the raw source format, stopping as soon as it is found; a malformed slot may still be explicitly replaced. |
| 1122 | 17 | `private void preserveConversionOriginals(ConversionProtection protection) throws IOException` |  |
| 1141 | 10 | `private void verifyConversionInputs(ConversionProtection protection) throws IOException` | An accepted bundle must still be exact before even its first native origin is materialized. |
| 1153 | 20 | `private void preserveUnreadableHistory(HistoryProtection protection) throws IOException` | Graph recovery must keep its damaged input before any city or history overwrite. |
| 1175 | 25 | `void preserveConversionOriginal(Path file, int format, byte[] bytes) throws IOException` | Complete a permanent backup before a converted city can reach any of the writer entry points. |

### writing (lines 1201-1636)

| line | len | member | says |
|---:|---:|---|---|
| 1209 | 104 | **type** `public static final class Result` | What a write attempt did. |
| 1231 | 3 | `private Result(boolean ok, Path file, String error, String historyError)` _(in GameFiles.Result)_ |  |
| 1235 | 3 | `private Result(boolean ok, Path file, String error, String historyError, boolean unchanged)` _(in GameFiles.Result)_ |  |
| 1239 | 3 | `private Result(boolean ok, Path file, String error, String historyError, boolean unchanged, List<OptionalReads.Issue> issues)` _(in GameFiles.Result)_ |  |
| 1243 | 10 | `private Result(boolean ok, Path file, String error, String historyError, boolean unchanged, List<OptionalReads.Issue> issues, b...` _(in GameFiles.Result)_ |  |
| 1254 | 3 | `Result withOptionalIssues(List<OptionalReads.Issue> issues)` _(in GameFiles.Result)_ |  |
| 1258 | 1 | `static Result succeeded(Path file)` _(in GameFiles.Result)_ |  |
| 1261 | 3 | `static Result failed(Path file, String reason)` _(in GameFiles.Result)_ | For a failure that is not an exception - see DataSave.saveGame(). |
| 1265 | 1 | `static Result refused(Path file, String reason)` _(in GameFiles.Result)_ |  |
| 1268 | 1 | `static Result refusedForGood(Path file, String reason)` _(in GameFiles.Result)_ | A refusal no retry can change (SVS1 REV #8): nothing was written, and asking again writes nothing either. |
| 1270 | 6 | `static Result failed(Path file, Throwable cause)` _(in GameFiles.Result)_ |  |
| 1278 | 6 | `Result withHistory(Result history)` _(in GameFiles.Result)_ | This save's result with its history's beside it (UP6); an attempted history can change the bundle. |
| 1286 | 3 | `public boolean whole()` _(in GameFiles.Result)_ | The save landed, and so did its history (or none was written). |
| 1291 | 5 | `public String message()` _(in GameFiles.Result)_ | One line, fit to show a player; a refusal no retry can change is its reason alone, which says what to do. |
| 1298 | 5 | `public String outcome()` _(in GameFiles.Result)_ | The player's headline on the Save page (UP6): the screen reads it, never builds it. |
| 1308 | 4 | `public String exitHeadline()` _(in GameFiles.Result)_ | The headline of the card an exit or a switch shows when its save is not whole (SVS1 REV #18), in the same terms as message(): a city that was saved without its history is never headed "could not be saved" over a messa... |
| 1315 | 15 | `private Path writeLockFile(Path file)` | A numbered slot's three files and direct history backup writes share its one persistent lock. |
| 1332 | 3 | **type** `private interface LockedAction<T>` |  |
| 1333 | 1 | `T run() throws IOException` _(in GameFiles.LockedAction)_ |  |
| 1337 | 42 | `private<T> T underWriteLock(Path file, LockedAction<T> action) throws IOException` | The JVM mutex precedes the channel and keeps nested writes on the outer OS lock. |
| 1381 | 3 | `Result withWriteLock(Path file, java.util.function.Supplier<Result> action)` | A whole save job holds this boundary through its city, map and history writes. |
| 1385 | 19 | `private Result writeLocked(Path file, java.util.function.Supplier<Result> action)` |  |
| 1406 | 3 | **type** `private interface TemporaryBody` |  |
| 1407 | 1 | `void writeTo(Path tmp) throws IOException` _(in GameFiles.TemporaryBody)_ |  |
| 1411 | 7 | `private Result writeTemporary(Path file, TemporaryBody body)` | Discovery, preservation, the temporary body and the final backup/swap all share the same lock. |
| 1419 | 13 | `private Result withRecordingHistoryLock(Path file, java.util.function.Supplier<Result> action)` |  |
| 1433 | 3 | `private Result writeTemporaryLocked(Path file, TemporaryBody body)` |  |
| 1437 | 15 | `private Result writeTemporaryLocked(Path file, TemporaryBody body, SavedGenerations.Publication publication, String cityHash)` |  |
| 1453 | 3 | `public Result write(Path file, String contents)` |  |
| 1458 | 3 | `public Result write(Path file, byte[] contents)` | The same, for bytes (0.7.60: the city map's sidecar): the .tmp, the .bak, then the swap. |
| 1462 | 3 | `Result write(Path file, byte[] contents, SavedGenerations.Publication publication, String cityHash)` |  |
| 1467 | 3 | `public Result copy(Path file, Path source)` | Copies an optional binary sidecar through the same temporary file and backup boundary, without a byte-array snapshot. |
| 1473 | 3 | **type** `public interface Body` | What a streamed write puts in the file, written to {@code out} (which the caller closes). |
| 1474 | 1 | `void writeTo(java.io.Writer out) throws IOException` _(in GameFiles.Body)_ |  |
| 1486 | 3 | `public Result write(Path file, Body body)` | The same, streamed (UP1, 2026-10-22): the body writes straight into the .tmp through a buffered UTF-8 writer instead of being built whole as a String first - a 13 MB history was a String of 13 MB on the FX thread, and... |
| 1490 | 9 | `private Result write(Path file, Body body, SavedGenerations.Publication publication)` |  |
| 1510 | 3 | `static int swapsThatWaited()` | How many swaps had to wait for a file another handle held open, and landed. |
| 1541 | 73 | `private Result swapIn(Path file, Path tmp, SavedGenerations.Publication publication, String cityHash) throws IOException` | The tail both writes share: the existing file copied to .bak, then the finished .tmp moved over it. |
| 1616 | 12 | `static void moveOver(Path tmp, Path file) throws IOException` | The finished .tmp moved over the file, atomically where the filesystem can. |
| 1629 | 7 | `private static void deleteQuietly(Path path)` |  |

