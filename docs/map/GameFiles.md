# GameFiles.java - 1,115 lines · 84 methods · 15 constants · model

`ham/citybuildersim/GameFiles.java` - generated 2026-12-14 by CodeMap; line numbers are as of that run.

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

**Uses:** [SavedHistory](SavedHistory.md) (13), [Recording](Recording.md) (6), [SaveConversions](SaveConversions.md) (4), [DataSave](DataSave.md) (3), [SaveHeader](SaveHeader.md) (2), [Game](Game.md) (2), [TempDirs](TempDirs.md) (1), [GameLog](GameLog.md) (1)

**Used by (282):** [AgricultureCheck](AgricultureCheck.md), [AlertsCheck](AlertsCheck.md), [ArrivalMixCheck](ArrivalMixCheck.md), [AshbourneCheck](AshbourneCheck.md), [AuctionCheck](AuctionCheck.md), [AutoBuildCheck](AutoBuildCheck.md), [BankCheck](BankCheck.md), [BankFailureCheck](BankFailureCheck.md), [BankRulesCheck](BankRulesCheck.md), [BankStanceCheck](BankStanceCheck.md), [BasketYearCheck](BasketYearCheck.md), [BondCheck](BondCheck.md), [BondPremiumCheck](BondPremiumCheck.md), [BooksPanelCheck](BooksPanelCheck.md), [BorrowScreenCheck](BorrowScreenCheck.md), [BridgeCheck](BridgeCheck.md), [BuildAdviceCheck](BuildAdviceCheck.md), [BuildCardCheck](BuildCardCheck.md), [BuildMenuCheck](BuildMenuCheck.md), [BuildingStackCheck](BuildingStackCheck.md), [BusinessServicesCheck](BusinessServicesCheck.md), [BuybackCheck](BuybackCheck.md), [CalendarCheck](CalendarCheck.md), [CallCheck](CallCheck.md), [CapitalFlowCheck](CapitalFlowCheck.md), [CapitalGainsCheck](CapitalGainsCheck.md), [CarCheck](CarCheck.md), [CardCheck](CardCheck.md), [CarryTradeCheck](CarryTradeCheck.md), [CausesOfDeathCheck](CausesOfDeathCheck.md), [CentralBankCheck](CentralBankCheck.md), [CentralBankCostCheck](CentralBankCostCheck.md), [CentralBankPaceCheck](CentralBankPaceCheck.md), [CentralBankStatementCheck](CentralBankStatementCheck.md), [ChainViewCheck](ChainViewCheck.md), [ChartCheck](ChartCheck.md), [ChildcareCheck](ChildcareCheck.md), [CityBuilderSim](CityBuilderSim.md), [ClockCheck](ClockCheck.md), [CoalMiningCheck](CoalMiningCheck.md), [ConsoleBench](ConsoleBench.md), [ConstructionControlCheck](ConstructionControlCheck.md), [ConstructionPageCheck](ConstructionPageCheck.md), [ConstructionTrapCheck](ConstructionTrapCheck.md), [CopperBufferCheck](CopperBufferCheck.md), [CopperMiningCheck](CopperMiningCheck.md), [CopperRefiningCheck](CopperRefiningCheck.md), [CpiCoverageFinding](CpiCoverageFinding.md), [CpiReferenceFinding](CpiReferenceFinding.md), [CreditCheck](CreditCheck.md), [CreditCrunchCheck](CreditCrunchCheck.md), [CrimeCheck](CrimeCheck.md), [CurrencyCheck](CurrencyCheck.md), [CurrencyRegimeCheck](CurrencyRegimeCheck.md), [CurveCheck](CurveCheck.md), [DataSave](DataSave.md), [DeathCareFirstCheck](DeathCareFirstCheck.md), [DeathRecordCheck](DeathRecordCheck.md), [DebtExchangeCheck](DebtExchangeCheck.md), [DemoCapCheck](DemoCapCheck.md), [DenominationCheck](DenominationCheck.md), [DeterminismCheck](DeterminismCheck.md), [DiscoveryCheck](DiscoveryCheck.md), [DistressBleedCheck](DistressBleedCheck.md), [DrawnEdgeCheck](DrawnEdgeCheck.md), [ER1Check](ER1Check.md), [EarthFoundingCheck](EarthFoundingCheck.md), [EducationCheck](EducationCheck.md), [EquipmentCheck](EquipmentCheck.md), [EquityCheck](EquityCheck.md), [EssentialWorksCheck](EssentialWorksCheck.md), [ExchangeCheck](ExchangeCheck.md), [ExchangeRateCheck](ExchangeRateCheck.md), [ExpectationsCheck](ExpectationsCheck.md), [FarmlandReserveCheck](FarmlandReserveCheck.md), [FinancesPanelCheck](FinancesPanelCheck.md), [FirstHourCheck](FirstHourCheck.md), [FitoutCheck](FitoutCheck.md), [FittingCheck](FittingCheck.md), [FloatLinkCheck](FloatLinkCheck.md), [FollowBench](FollowBench.md), [FoodIndustryCheck](FoodIndustryCheck.md), [FoodProcessingCheck](FoodProcessingCheck.md), [ForeignCheck](ForeignCheck.md), [ForeignChoiceCheck](ForeignChoiceCheck.md), [ForeignCrewsCheck](ForeignCrewsCheck.md), [ForeignDebtCheck](ForeignDebtCheck.md), [ForestryCheck](ForestryCheck.md), [Forms1900Check](Forms1900Check.md), [FoundingSchoolsCheck](FoundingSchoolsCheck.md), [FoundingYardCheck](FoundingYardCheck.md), [FrameCheck](FrameCheck.md), [FreightViewCheck](FreightViewCheck.md), [FundCheck](FundCheck.md), [FundLedgerCheck](FundLedgerCheck.md), [FundingPageCheck](FundingPageCheck.md), [Game](Game.md), [GameLog](GameLog.md), [GamePrefs](GamePrefs.md), [GapOrderCheck](GapOrderCheck.md), [GdpCheck](GdpCheck.md), [GoldMiningCheck](GoldMiningCheck.md), [GoldStandardCheck](GoldStandardCheck.md), [GovernmentPlayerCheck](GovernmentPlayerCheck.md), [GovernmentViewCheck](GovernmentViewCheck.md), [GroceryCheck](GroceryCheck.md), [GroundInputCheck](GroundInputCheck.md), [GroundSkipCheck](GroundSkipCheck.md), [HarbourRenders](HarbourRenders.md), [HaulageCheck](HaulageCheck.md), [HealthCheck](HealthCheck.md), [HeldQuotesCheck](HeldQuotesCheck.md), [HistoryCheck](HistoryCheck.md), [HistorySave](HistorySave.md), [HistoryScreen](HistoryScreen.md), [HoldersCheck](HoldersCheck.md), [HomeMarketCheck](HomeMarketCheck.md), [HomePowerCheck](HomePowerCheck.md), [HomeRailCheck](HomeRailCheck.md), [HouseholdCheck](HouseholdCheck.md), [HouseholdFlowCheck](HouseholdFlowCheck.md), [HouseholdMemoryCheck](HouseholdMemoryCheck.md), [HouseholdStageCheck](HouseholdStageCheck.md), [HousingCheck](HousingCheck.md), [HousingChoiceCheck](HousingChoiceCheck.md), [HousingDoorCheck](HousingDoorCheck.md), [HousingInventoryCheck](HousingInventoryCheck.md), [HousingMarketCheck](HousingMarketCheck.md), [HousingViewCheck](HousingViewCheck.md), [HungerCheck](HungerCheck.md), [HydroCheck](HydroCheck.md), [HydrogenSteelCheck](HydrogenSteelCheck.md), [Inbox](Inbox.md), [InboxCheck](InboxCheck.md), [IndustryViewCheck](IndustryViewCheck.md), [InfrastructureCheck](InfrastructureCheck.md), [InterestAbroadCheck](InterestAbroadCheck.md), [InvestCheck](InvestCheck.md), [IslandLinkCheck](IslandLinkCheck.md), [IssueCapCheck](IssueCapCheck.md), [KeptBench](KeptBench.md), [KeptCheck](KeptCheck.md), [KeptPaperFixture](KeptPaperFixture.md), [KeptTimingCheck](KeptTimingCheck.md), [LabourCheck](LabourCheck.md), [LandCheck](LandCheck.md), [LandClassCheck](LandClassCheck.md), [LandClassRenders](LandClassRenders.md), [LandNationsCheck](LandNationsCheck.md), [LandlordPortCheck](LandlordPortCheck.md), [LandmassCheck](LandmassCheck.md), [LargeExposureCheck](LargeExposureCheck.md), [LaunchNoteCheck](LaunchNoteCheck.md), [LongPlaytest](LongPlaytest.md), [LuxuryRetailCheck](LuxuryRetailCheck.md), [ManufacturingCheck](ManufacturingCheck.md), [MapCheck](MapCheck.md), [MapHooksCheck](MapHooksCheck.md), [MarketClearCheck](MarketClearCheck.md), [MaterialsCheck](MaterialsCheck.md), [MiningCheck](MiningCheck.md), [ModernEngineeringCheck](ModernEngineeringCheck.md), [ModernRowsCheck](ModernRowsCheck.md), [MonetaryCheck](MonetaryCheck.md), [MoneyDatesCheck](MoneyDatesCheck.md), [MoneyPagesCheck](MoneyPagesCheck.md), [MoneySignCheck](MoneySignCheck.md), [MoneyWordsCheck](MoneyWordsCheck.md), [MortgageCheck](MortgageCheck.md), [NeedsBarCheck](NeedsBarCheck.md), [NewGameCheck](NewGameCheck.md), [NewUnitCheck](NewUnitCheck.md), [OilCheck](OilCheck.md), [OilViewCheck](OilViewCheck.md), [OpeningPolicies](OpeningPolicies.md), [OpeningPoliciesCheck](OpeningPoliciesCheck.md), [OrderDoorCheck](OrderDoorCheck.md), [OrderSearchCheck](OrderSearchCheck.md), [OutsideCheck](OutsideCheck.md), [OwnerCheck](OwnerCheck.md), [PackageCheck](PackageCheck.md), [PagePictures](PagePictures.md), [PanelPagesCheck](PanelPagesCheck.md), [ParkingCheck](ParkingCheck.md), [PartnersCheck](PartnersCheck.md), [PassThroughCheck](PassThroughCheck.md), [PlanCheck](PlanCheck.md), [PlaytestFixCheck](PlaytestFixCheck.md), [PolicyCheck](PolicyCheck.md), [PolicyOpenCheck](PolicyOpenCheck.md), [PolicyPagesCheck](PolicyPagesCheck.md), [PolicyPreviewCheck](PolicyPreviewCheck.md), [PopulationCheck](PopulationCheck.md), [PortCheck](PortCheck.md), [PowerDrawCheck](PowerDrawCheck.md), [PowerFloorCheck](PowerFloorCheck.md), [PowerPlantsCheck](PowerPlantsCheck.md), [PowerPriceCheck](PowerPriceCheck.md), [PowerWiresCheck](PowerWiresCheck.md), [PriceLevelCheck](PriceLevelCheck.md), [PrizeCheck](PrizeCheck.md), [PromisesFlowCheck](PromisesFlowCheck.md), [PublicLicenceCheck](PublicLicenceCheck.md), [QuarryingCheck](QuarryingCheck.md), [RES5Check](RES5Check.md), [RailCheck](RailCheck.md), [RailDepotCheck](RailDepotCheck.md), [RankingsCheck](RankingsCheck.md), [RankingsScreen](RankingsScreen.md), [RateRuleCheck](RateRuleCheck.md), [ReadPathCheck](ReadPathCheck.md), [RealDollarCheck](RealDollarCheck.md), [RecipeCheck](RecipeCheck.md), [Recording](Recording.md), [RefineryCheck](RefineryCheck.md), [RefineryViewCheck](RefineryViewCheck.md), [ReloadCheck](ReloadCheck.md), [ReplayCheck](ReplayCheck.md), [ReplayCity](ReplayCity.md), [ReplayMoveProbe](ReplayMoveProbe.md), [ResearchCheck](ResearchCheck.md), [ResearchViewCheck](ResearchViewCheck.md), [RestaurantsCheck](RestaurantsCheck.md), [RestructureCheck](RestructureCheck.md), [RoadCheck](RoadCheck.md), [RobustnessCheck](RobustnessCheck.md), [RunRenders](RunRenders.md), [RunWorksCheck](RunWorksCheck.md), [SankeyCheck](SankeyCheck.md), [SankeyPaneSections](SankeyPaneSections.md), [SaveCompatibilityCheck](SaveCompatibilityCheck.md), [SaveConversions](SaveConversions.md), [SaveDump](SaveDump.md), [SaveFileCheck](SaveFileCheck.md), [SaveSlotCheck](SaveSlotCheck.md), [SaveWriter](SaveWriter.md), [SavedCities](SavedCities.md), [SavedHistory](SavedHistory.md), [ScaleCheck](ScaleCheck.md), [SectorFlowCheck](SectorFlowCheck.md), [SectorPictureCheck](SectorPictureCheck.md), [SectorStatementCheck](SectorStatementCheck.md), [SectorsViewCheck](SectorsViewCheck.md), [ShadowBasket](ShadowBasket.md), [ShortSellingCheck](ShortSellingCheck.md), [SicknessCheck](SicknessCheck.md), [SkipReportCheck](SkipReportCheck.md), [SlopeCheck](SlopeCheck.md), [SlopeRenders](SlopeRenders.md), [SoundCheck](SoundCheck.md), [StaffingDrawCheck](StaffingDrawCheck.md), [StaffingTieCheck](StaffingTieCheck.md), [StepsCheck](StepsCheck.md), [SubstationCheck](SubstationCheck.md), [SulphideLeachCheck](SulphideLeachCheck.md), [SupplierCreditCheck](SupplierCreditCheck.md), [TownGridCheck](TownGridCheck.md), [TradeBandCheck](TradeBandCheck.md), [TradeCostCheck](TradeCostCheck.md), [TreasuryCheck](TreasuryCheck.md), [TruckRouteCheck](TruckRouteCheck.md), [UiProbe](UiProbe.md), [UiSteadyCheck](UiSteadyCheck.md), [UndemandedFeedCheck](UndemandedFeedCheck.md), [UserInterface](UserInterface.md), [VanCheck](VanCheck.md), [Village1900Check](Village1900Check.md), [WageLadderCheck](WageLadderCheck.md), [WantedPostsCheck](WantedPostsCheck.md), [WaterCheck](WaterCheck.md), [WaterFirstCheck](WaterFirstCheck.md), [WaterPowerCheck](WaterPowerCheck.md), [WaterStaffCheck](WaterStaffCheck.md), [WellCheck](WellCheck.md), [WholesaleFundingCheck](WholesaleFundingCheck.md), [WoodProductsCheck](WoodProductsCheck.md), [WorksFinanceCheck](WorksFinanceCheck.md), [WorldMoneysCheck](WorldMoneysCheck.md), [YearBookCheck](YearBookCheck.md), [YoungBankCheck](YoungBankCheck.md), [ZoningCheck](ZoningCheck.md), [ZoningViewCheck](ZoningViewCheck.md)

## Sections

| line | section |
|---:|---|
| 69 | · slots |
| 183 | · locations |
| 297 | · migration |
| 355 | · reading |
| 785 | · writing |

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
| 96 | `GameFiles.RECORDING_TRIMS_KEPT` | `32` | At most this many explicitly rewound recording namespaces retain in-memory tail-trim permission. |
| 109 | `GameFiles.WRITE_LOCKS` | `new ConcurrentHashMap<>()` | Acquire this before opening a lock channel: closing another channel can release a process's OS lock. |
| 112 | `GameFiles.RECORDING_HISTORY_LOCK` | `new ReentrantLock()` | Graph checkpoints alone share this bounded mutex; monthly recording files add no locks or cached entries. |
| 115 | `GameFiles.WRITE_LOCK_WAIT_MILLIS` | `1_000` | Maximum shared wait for contended JVM and OS locks, in milliseconds; free locks are always tried. |
| 1019 | `GameFiles.SWAP_RETRIES` | `10` | Times a swap is tried again when Windows refuses it because another handle has the file open: a reader, an antivirus scan, the indexer (LB3's gate review). |
| 1022 | `GameFiles.SWAP_RETRY_MS` | `50` | The wait before each of those tries, in milliseconds: the ten cover half a second, long enough for a reader or a scan to let go, short enough that a write that cannot land says so. |
| 1025 | `GameFiles.WAITED` | `new java.util.concurrent.atomic.AtomicInteger()` | Swaps refused at first that landed on a later try, since the program started; each is in the log too (SaveSlotCheck 7d counts them). |

## Fields (state)

| line | field | says |
|---:|---|---|
| 91 | `private final Path directory` |  |
| 92 | `private final Path legacyDirectory` |  |
| 93 | `private final java.util.concurrent.ConcurrentMap<Path, LoadProtection> loadProtections` |  |
| 94 | `private final ConcurrentMap<Path, TrimAuthority> slotTrims` |  |
| 97 | `private final java.util.LinkedHashMap<Path, TrimAuthority> recordingTrims` |  |
| 126 | `final List<Path> targets` |  |
| 127 | `final List<ConversionOriginal> originals` |  |
| 128 | `final List<Path> missing` |  |
| 129 | `final List<Path> unavailable` |  |
| 130 | `boolean kept` |  |
| 146 | `final String hash` |  |
| 147 | `final Path file` |  |
| 148 | `Path original` |  |
| 149 | `String originalHash` |  |
| 795 | `public final boolean ok` |  |
| 796 | `public final Path file` |  |
| 797 | `public final String error` |  |
| 803 | `public final String historyError` | Why the history beside this save could not be written (UP6, LB3-S), or null when it was or none was written. |
| 806 | `public final boolean unchanged` | This attempt was refused before its write action began; it changed no save files. |
| 1039 | `static volatile java.util.function.IntConsumer onSwapRefused` | A test seam in the swap's retry (SS2): called on the swap's own thread after each refused try that will be tried again, with the number of tries made so far, before the wait. |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 62 | 1054 | **type** `public final class GameFiles` | Where the game keeps its files, and how it writes them. |

### slots (lines 69-182)

| line | len | member | says |
|---:|---:|---|---|
| 103 | 1 | **type** `private record TrimSource(Path source, Path original, String hash)` |  |
| 104 | 1 | **type** `private record CapturedHistory(TrimSource source, SavedHistory.Metadata metadata)` |  |
| 105 | 2 | **type** `private record TrimAuthority(String cityId, String token, int cutoff, int firstWriteMonth, List<TrimSource>...` |  |
| 118 | 6 | **type** `record ConversionOriginal(Path file, int format, String hash)` | An accepted conversion binds each existing source to its exact format and digest. |
| 119 | 4 | `{ ... }` _(in GameFiles.ConversionOriginal)_ |  |
| 125 | 17 | **type** `private static final class ConversionProtection` |  |
| 131 | 3 | `ConversionProtection(List<Path> targets, List<ConversionOriginal> originals)` _(in GameFiles.ConversionProtection)_ |  |
| 134 | 7 | `ConversionProtection(List<Path> targets, List<ConversionOriginal> originals, List<Path> unavailable)` _(in GameFiles.ConversionProtection)_ |  |
| 143 | 1 | **type** `private record LoadProtection(ConversionProtection conversion, HistoryProtection history)` |  |
| 145 | 7 | **type** `private static final class HistoryProtection` |  |
| 150 | 1 | `HistoryProtection(String hash, Path file)` _(in GameFiles.HistoryProtection)_ |  |
| 153 | 3 | `public GameFiles()` |  |
| 158 | 4 | `GameFiles(Path directory, Path legacyDirectory)` | For tests, which must never touch the real user's save folder. |
| 174 | 8 | `public static GameFiles scratch(String label)` | A throwaway folder for a harness city. |

### locations (lines 183-296)

| line | len | member | says |
|---:|---:|---|---|
| 185 | 1 | `public Path getDirectory()` |  |
| 188 | 1 | `public Path legacyFlatSave()` | The pre-slot single save. |
| 189 | 1 | `public Path legacyFlatHistory()` |  |
| 191 | 1 | `public Path savesDirectory()` |  |
| 194 | 1 | `public Path recordingsDirectory()` | Where the recordings are (TR1): one folder a recorded city, named by its id (Recording). |
| 196 | 1 | `public Path saveFile(int slot)` |  |
| 197 | 1 | `public Path historyFile(int slot)` |  |
| 205 | 1 | `public Path mapFile(int slot)` | The slot's city map, beside its save (0.7.60, batch J3): slot-NN-map.bin, the districts' counts deflated (CityMap's sidecar). |
| 217 | 1 | `public Path yearBookFile()` | THE YEAR BOOK AND THE DECADE BOOK |
| 218 | 1 | `public Path decadeBookFile()` |  |
| 226 | 1 | `public Path yearBookCsv()` | ...AND THEIR TABLES AS CSV (0.7.16), beside them under the same stem: each book's main table, and its WITHIN table of the [~] columns' worst and best months. |
| 227 | 1 | `public Path yearBookWithinCsv()` |  |
| 228 | 1 | `public Path decadeBookCsv()` |  |
| 229 | 1 | `public Path decadeBookWithinCsv()` |  |
| 235 | 3 | `private static String stem(int slot)` | Zero-padded, so the folder sorts the way a person reads it and slot 10 does not land between 1 and 2. |
| 239 | 3 | `public static boolean isValidSlot(int slot)` |  |
| 244 | 3 | `public static String slotLabel(int slot)` | "Autosave", "Slot 1"... |
| 248 | 7 | `public static Path defaultDirectory()` |  |
| 256 | 3 | `public static Path defaultLegacyDirectory()` |  |
| 268 | 24 | `static Path resolveDirectory(String osName, String appData, String xdgDataHome, String userHome)` | The convention for each platform, as a pure function of its inputs. |
| 293 | 3 | `private static boolean notBlank(String s)` |  |

### migration (lines 297-354)

| line | len | member | says |
|---:|---:|---|---|
| 307 | 30 | `public List<String> migrateLegacy()` | Brings saves over from the old folder. |
| 338 | 16 | `private void copyIfAbsent(Path from, Path to, String description, List<String> copied)` |  |

### reading (lines 355-784)

| line | len | member | says |
|---:|---:|---|---|
| 364 | 17 | `public SaveHeader readHeader(int slot)` | Reads just enough of a slot to label it, or null if the slot is empty. |
| 383 | 3 | `public boolean slotIsEmpty(int slot)` | No file at all. |
| 401 | 3 | `public boolean slotIsUnreadable(int slot)` | True when a slot holds a file the game cannot make sense of. |
| 406 | 4 | `public boolean slotIsLoadable(int slot)` | Loadable: something is there, and it can be read. |
| 412 | 3 | `static Path conversionOriginal(Path file, int format, byte[] bytes)` | An immutable original, identified by its source format and bytes, survives every later rolling .bak. |
| 416 | 7 | `private static String byteHash(byte[] bytes)` |  |
| 424 | 3 | `static Path conversionOriginal(Path file, int format, String hash)` |  |
| 429 | 11 | `static String fileHash(Path path) throws IOException` | A streaming digest keeps old cities out of byte arrays even when preserving their originals. |
| 442 | 6 | `void preserveConversionOriginal(Path file, int format, String hash) throws IOException` | Preserve precisely the input already parsed, refusing a changed or unreadable source. |
| 449 | 18 | `private void preserveFileOriginal(Path file, Path original, String hash) throws IOException` |  |
| 469 | 3 | `void acceptLoadProtection(int slot, List<ConversionOriginal> originals, boolean unreadableHistory, String historyHash)` | Replace a slot's protection only after full validation and read-only source verification. |
| 473 | 12 | `void acceptLoadProtection(int slot, List<ConversionOriginal> originals, boolean unreadableHistory, String historyHash, List<Pat...` |  |
| 487 | 4 | `void clearUnreadableHistory(int slot)` | A verified safe history reload supersedes its old digest, retaining any conversion obligation. |
| 493 | 9 | `void protectUnreadableHistory(int slot, String hash)` | Register a successful graph-recovery load without requiring its source folder to be writable. |
| 504 | 12 | `void acceptHistoryTrim(int slot, DataSave city)` | Only a fully accepted load grants this; rediscovery or an arbitrary short writer never does. |
| 517 | 15 | `private List<CapturedHistory> captureHistories(Path history, boolean gzip) throws IOException` |  |
| 533 | 11 | `private static TrimAuthority trimAuthority(DataSave city, int cutoff, int firstWriteMonth, List<CapturedHistory> captured)` |  |
| 545 | 4 | `private void preserveTrimSources(List<TrimSource> originals) throws IOException` |  |
| 550 | 4 | `private static void verifyTrimInputs(List<TrimSource> originals) throws IOException` |  |
| 555 | 8 | `private void preserveTrimAuthority(TrimAuthority trim) throws IOException` |  |
| 565 | 26 | `Result withRecordingRewind(Path folder, int month, DataSave city, java.util.function.Supplier<Result> action, Runnable onTimeli...` | Explicit rewind keeps both complete graph generations durably before any future month is removed. |
| 592 | 25 | `private boolean permitsFutureTrim(Path target, Path priorFile, SavedHistory.Metadata next, SavedHistory.Metadata prior) throws ...` |  |
| 619 | 27 | `private synchronized void preserveBeforeWrite(Path file) throws IOException` | Every writer discovers old on-disk targets and completes source obligations before touching a target or invoking its body. |
| 648 | 19 | `private void discoverHistoryProtection(Path target) throws IOException` | Rediscover quarantined native history after a restart or a write through another GameFiles instance. |
| 669 | 27 | `private void discoverConversionProtection(Path target) throws IOException` | A fresh GameFiles must protect an old destination even if this city was loaded or saved elsewhere. |
| 698 | 15 | `private static int rawSourceFormat(Path city) throws IOException` | Read only the raw source format, stopping as soon as it is found; a malformed slot may still be explicitly replaced. |
| 714 | 24 | `private void preserveConversionOriginals(ConversionProtection protection) throws IOException` |  |
| 740 | 17 | `private void preserveUnreadableHistory(HistoryProtection protection) throws IOException` | Graph recovery must keep its damaged input before any city or history overwrite. |
| 759 | 25 | `void preserveConversionOriginal(Path file, int format, byte[] bytes) throws IOException` | Complete a permanent backup before a converted city can reach any of the writer entry points. |

### writing (lines 785-1115)

| line | len | member | says |
|---:|---:|---|---|
| 793 | 66 | **type** `public static final class Result` | What a write attempt did. |
| 808 | 3 | `private Result(boolean ok, Path file, String error, String historyError)` _(in GameFiles.Result)_ |  |
| 812 | 7 | `private Result(boolean ok, Path file, String error, String historyError, boolean unchanged)` _(in GameFiles.Result)_ |  |
| 820 | 1 | `static Result succeeded(Path file)` _(in GameFiles.Result)_ |  |
| 823 | 3 | `static Result failed(Path file, String reason)` _(in GameFiles.Result)_ | For a failure that is not an exception - see DataSave.saveGame(). |
| 827 | 6 | `static Result failed(Path file, Throwable cause)` _(in GameFiles.Result)_ |  |
| 835 | 4 | `Result withHistory(Result history)` _(in GameFiles.Result)_ | This save's result with its history's beside it (UP6); an attempted history can change the bundle. |
| 841 | 3 | `public boolean whole()` _(in GameFiles.Result)_ | The save landed, and so did its history (or none was written). |
| 846 | 5 | `public String message()` _(in GameFiles.Result)_ | One line, fit to show a player. |
| 853 | 5 | `public String outcome()` _(in GameFiles.Result)_ | The player's headline on the Save page (UP6): the screen reads it, never builds it. |
| 861 | 13 | `private Path writeLockFile(Path file)` | A numbered slot's three files and direct history backup writes share its one persistent lock. |
| 876 | 3 | **type** `private interface LockedAction<T>` |  |
| 877 | 1 | `T run() throws IOException` _(in GameFiles.LockedAction)_ |  |
| 881 | 41 | `private<T> T underWriteLock(Path file, LockedAction<T> action) throws IOException` | The JVM mutex precedes the channel and keeps nested writes on the outer OS lock. |
| 924 | 12 | `Result withWriteLock(Path file, java.util.function.Supplier<Result> action)` | A whole save job holds this boundary through its city, map and history writes. |
| 938 | 3 | **type** `private interface TemporaryBody` |  |
| 939 | 1 | `void writeTo(Path tmp) throws IOException` _(in GameFiles.TemporaryBody)_ |  |
| 943 | 7 | `private Result writeTemporary(Path file, TemporaryBody body)` | Discovery, preservation, the temporary body and the final backup/swap all share the same lock. |
| 951 | 13 | `private Result withRecordingHistoryLock(Path file, java.util.function.Supplier<Result> action)` |  |
| 965 | 14 | `private Result writeTemporaryLocked(Path file, TemporaryBody body)` |  |
| 980 | 3 | `public Result write(Path file, String contents)` |  |
| 985 | 3 | `public Result write(Path file, byte[] contents)` | The same, for bytes (0.7.60: the city map's sidecar): the .tmp, the .bak, then the swap. |
| 990 | 3 | `public Result copy(Path file, Path source)` | Copies an optional binary sidecar through the same temporary file and backup boundary, without a byte-array snapshot. |
| 996 | 3 | **type** `public interface Body` | What a streamed write puts in the file, written to {@code out} (which the caller closes). |
| 997 | 1 | `void writeTo(java.io.Writer out) throws IOException` _(in GameFiles.Body)_ |  |
| 1009 | 8 | `public Result write(Path file, Body body)` | The same, streamed (UP1, 2026-10-22): the body writes straight into the .tmp through a buffered UTF-8 writer instead of being built whole as a String first - a 13 MB history was a String of 13 MB on the FX thread, and... |
| 1028 | 3 | `static int swapsThatWaited()` | How many swaps had to wait for a file another handle held open, and landed. |
| 1053 | 40 | `private Result swapIn(Path file, Path tmp) throws IOException` | The tail both writes share: the existing file copied to .bak, then the finished .tmp moved over it. |
| 1095 | 12 | `private static void moveOver(Path tmp, Path file) throws IOException` | The finished .tmp moved over the file, atomically where the filesystem can. |
| 1108 | 7 | `private static void deleteQuietly(Path path)` |  |

