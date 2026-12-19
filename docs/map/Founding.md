# Founding.java - 718 lines · 68 methods · 18 constants · model

`ham/citybuildersim/Founding.java` - generated 2026-12-19 by CodeMap; line numbers are as of that run.

> How a city was founded: its name, its money's name, and the treasury and the vault the founders left it.
> 
> WHY THIS EXISTS (0.7.10). Every city used to be founded the same way - the
> Danzik dollar, D$2.5B in the treasury and US$1B in the vault - so none of it
> was a fact about a city: it was five static finals in Currency and two
> constants in Game, and a screen that wanted "the founders' dollars" read the
> constant. Jerus asked for a screen at the start of the game "where you choose
> the name of the city and the currency ... and perhaps the settings to choose
> the starting cash and usd cash and offworld inflation rate ... (with option
> to just start at default)". Once the choice exists the constant is only the
> DEFAULT, and a screen reading it would describe a city it is not looking at.
> 
> SO THE CHOICE IS A RECORD ON THE CITY. Set once, by the one founding path
> (Game's constructor, newGame(), and newGame() after a load - all through
> buildWorld()), saved with the city (DataSave: cityName, the five currency
> fields, foundingCash, foundingReserveUsd), and never changed afterwards. The
> world's inflation is chosen here too but not kept here: WorldEconomy already
> saves the mean a city grew up in, and a second copy would be a second place
> to disagree - so the record a loaded city carries reads it back from there.
> 
> AN OLD SAVE HAS NONE OF IT and loads as legacy(): the city Danzik, the
> Danzik dollar (Currency.DANZIK), D$2.5B and US$1B - how every city has been
> founded since 0.6.10 (2026-09-21), when the endowment was split between the
> treasury and the vault. Saves from before 0.6.10 were founded otherwise (the
> whole endowment in cash, no vault); nothing reads that far back - the
> founders' note shows only for Game.FOUNDERS_NOTE_MONTHS, and a city that
> old is past them.
> 
> WHAT IS NOT HERE: anything that is a figure about the city's life. The
> record says what the city started with; the treasury and the vault say what
> it has.
> 
> AND THE WORLD IT STANDS ON (0.7.56, batch J1a): the seed of the World the
> city is founded on - its coast, its lakes and river, the fields of ore and
> oil under it - saved as worldSeed. Founding.defaults() and every preset take
> DEFAULT_WORLD_SEED, so the harnesses and the playtest found on one world;
> the founding screen rolls a new one when it opens (rollWorldSeed()). A save
> from before 0.7.56 has none, and reads one made from what it does carry
> (derivedWorldSeed()), the same every time it is loaded until a save keeps
> it. The city's land stands on it since 0.7.57 (CityLand; the project's
> spec-land.md).
> 
> ...OR THE REAL EARTH (0.7.121, batch E4; the project's spec-earth.md 2 and
> 6): a founding's world is its key (World.Key, since 0.7.115) - generated
> from its seed, or the real Earth round a spot, its latitude and longitude,
> drawn from the data the key names (EarthData.EARTH_2 for the game's), the
> seed deciding the detail below the data and the fields. The founding
> screen offers Earth when the data is here (EarthSite.gameData()); saved as
> DataSave's worldKind, earthLat, earthLon and earthData (SAVE_FORMAT 38). A
> spot the founding card refuses - no ground a building may stand on within
> 5 km (the sea, an island too small, or slopes too steep: ET2), or ice - is a
> problem() like a bad name.
> 
> AND THE PATH OF THE WORLD BEYOND THE CITY (WN1; spec-nations 7): Historical
> or Random, and the seed that draws it, picked here once and saved as
> worldPath and pathSeed (DataSave). The path's seed is not the ground's
> worldSeed: the ground is the city's land, the path the nations' years.
> Every constructor and factory founds on Nations.DEFAULT_PATH and
> Nations.DEFAULT_SEED, so the harnesses and the playtest meet one world, and
> a save without them reads the same. Nothing in the economy reads them yet
> ... (1 more lines in the source)

**Uses:** [World](World.md) (10), [Currency](Currency.md) (10), [BuildingsTemplate](BuildingsTemplate.md) (9), [PriceLevel](PriceLevel.md) (7), [Nations](Nations.md) (6), [Formats](Formats.md) (5), [ForeignAccounts](ForeignAccounts.md) (4), [CityLand](CityLand.md) (3), [LandManager](LandManager.md) (3), [WorldEconomy](WorldEconomy.md) (3), [LandMarket](LandMarket.md) (2), [Game](Game.md) (2), [TaxPolicy](TaxPolicy.md) (2), [EarthData](EarthData.md) (1), [EarthSite](EarthSite.md) (1), [Good](Good.md) (1), [BuildingManager](BuildingManager.md) (1)

**Used by (200):** [AlertsCheck](AlertsCheck.md), [ArrivalMixCheck](ArrivalMixCheck.md), [AshbourneCheck](AshbourneCheck.md), [AshbourneMendsCheck](AshbourneMendsCheck.md), [AskProceedsCheck](AskProceedsCheck.md), [AuctionCheck](AuctionCheck.md), [AutoBuildCheck](AutoBuildCheck.md), [BankCheck](BankCheck.md), [BankFailureCheck](BankFailureCheck.md), [BankRulesCheck](BankRulesCheck.md), [BankStanceCheck](BankStanceCheck.md), [BasketYearCheck](BasketYearCheck.md), [BondCheck](BondCheck.md), [BondPremiumCheck](BondPremiumCheck.md), [BorrowCheck](BorrowCheck.md), [BorrowScreenCheck](BorrowScreenCheck.md), [BridgeCheck](BridgeCheck.md), [BridgeMapCheck](BridgeMapCheck.md), [BuildAdviceCheck](BuildAdviceCheck.md), [BuildCardCheck](BuildCardCheck.md), [BuildMenuCheck](BuildMenuCheck.md), [BuybackCheck](BuybackCheck.md), [CallCheck](CallCheck.md), [CapitalFlowCheck](CapitalFlowCheck.md), [CarCheck](CarCheck.md), [CarryTradeCheck](CarryTradeCheck.md), [CausesOfDeathCheck](CausesOfDeathCheck.md), [CentralBankCheck](CentralBankCheck.md), [CentralBankCostCheck](CentralBankCostCheck.md), [ChartCheck](ChartCheck.md), [ChildcareCheck](ChildcareCheck.md), [CoalMiningCheck](CoalMiningCheck.md), [ConstructionControlCheck](ConstructionControlCheck.md), [ConstructionTrapCheck](ConstructionTrapCheck.md), [CopperMiningCheck](CopperMiningCheck.md), [CpiCoverageFinding](CpiCoverageFinding.md), [CpiReferenceFinding](CpiReferenceFinding.md), [CreditCheck](CreditCheck.md), [CreditCrunchCheck](CreditCrunchCheck.md), [CrimeCheck](CrimeCheck.md), [CurrencyCheck](CurrencyCheck.md), [CurrencyRegimeCheck](CurrencyRegimeCheck.md), [DataSave](DataSave.md), [DeathCareFirstCheck](DeathCareFirstCheck.md), [DemoCapCheck](DemoCapCheck.md), [DenominationCheck](DenominationCheck.md), [DeskCheck](DeskCheck.md), [DeterminismCheck](DeterminismCheck.md), [DiscoveryCheck](DiscoveryCheck.md), [DriverlessTruckCheck](DriverlessTruckCheck.md), [EarthDepositsCheck](EarthDepositsCheck.md), [EarthFoundingCheck](EarthFoundingCheck.md), [EarthTerrainCheck](EarthTerrainCheck.md), [ExchangeRateCheck](ExchangeRateCheck.md), [FarmlandReserveCheck](FarmlandReserveCheck.md), [FieldOperatorsCheck](FieldOperatorsCheck.md), [FirstHourBench](FirstHourBench.md), [FirstHourCheck](FirstHourCheck.md), [FitoutCheck](FitoutCheck.md), [FittingCheck](FittingCheck.md), [FloatLinkCheck](FloatLinkCheck.md), [ForeignCheck](ForeignCheck.md), [ForeignChoiceCheck](ForeignChoiceCheck.md), [ForeignDebtCheck](ForeignDebtCheck.md), [ForestryCheck](ForestryCheck.md), [Forms1900Check](Forms1900Check.md), [FoundingMoney](FoundingMoney.md), [FoundingName](FoundingName.md), [FoundingSchools](FoundingSchools.md), [FoundingSchoolsCheck](FoundingSchoolsCheck.md), [FoundingScreen](FoundingScreen.md), [FoundingYardCheck](FoundingYardCheck.md), [FreightViewCheck](FreightViewCheck.md), [FundCheck](FundCheck.md), [Game](Game.md), [GapOrderCheck](GapOrderCheck.md), [GatewayCheck](GatewayCheck.md), [GdpCheck](GdpCheck.md), [GdpOverYearCheck](GdpOverYearCheck.md), [GoldMiningCheck](GoldMiningCheck.md), [GoldStandardCheck](GoldStandardCheck.md), [GridCheck](GridCheck.md), [GroceryCheck](GroceryCheck.md), [GroundInputCheck](GroundInputCheck.md), [HaulageCheck](HaulageCheck.md), [HealthCheck](HealthCheck.md), [HistoricalLicenceCheck](HistoricalLicenceCheck.md), [HistoricalRecipeCheck](HistoricalRecipeCheck.md), [HoldersCheck](HoldersCheck.md), [HouseholdCheck](HouseholdCheck.md), [HousingCheck](HousingCheck.md), [HousingChoiceCheck](HousingChoiceCheck.md), [HousingDoorCheck](HousingDoorCheck.md), [HousingMarketCheck](HousingMarketCheck.md), [HungerCheck](HungerCheck.md), [HydroCheck](HydroCheck.md), [HydrogenSteelCheck](HydrogenSteelCheck.md), [InfrastructureCheck](InfrastructureCheck.md), [InterestAbroadCheck](InterestAbroadCheck.md), [InterventionCheck](InterventionCheck.md), [InvestCheck](InvestCheck.md), [IslandLinkCheck](IslandLinkCheck.md), [IslandNetCheck](IslandNetCheck.md), [IslandRailCheck](IslandRailCheck.md), [JunctionCheck](JunctionCheck.md), [KeptCheck](KeptCheck.md), [LandCheck](LandCheck.md), [LandManager](LandManager.md), [LandNationsCheck](LandNationsCheck.md), [LandlordPortCheck](LandlordPortCheck.md), [LandmassCheck](LandmassCheck.md), [LaunchNoteBench](LaunchNoteBench.md), [LaunchNoteCheck](LaunchNoteCheck.md), [LicenceFeesCheck](LicenceFeesCheck.md), [LongPlaytest](LongPlaytest.md), [ManufacturingCheck](ManufacturingCheck.md), [MapCheck](MapCheck.md), [MapHooksCheck](MapHooksCheck.md), [MarketClearCheck](MarketClearCheck.md), [MaterialsCheck](MaterialsCheck.md), [MedicineCheck](MedicineCheck.md), [MiningCheck](MiningCheck.md), [MonetaryCheck](MonetaryCheck.md), [MoneyDatesCheck](MoneyDatesCheck.md), [MoneyReformCheck](MoneyReformCheck.md), [MoneySignCheck](MoneySignCheck.md), [MoneyWordsCheck](MoneyWordsCheck.md), [MortgageCheck](MortgageCheck.md), [NewGameCheck](NewGameCheck.md), [NewUnitCheck](NewUnitCheck.md), [OilCheck](OilCheck.md), [OilViewCheck](OilViewCheck.md), [OpeningBench](OpeningBench.md), [OpeningOrderCheck](OpeningOrderCheck.md), [OpeningPoliciesCheck](OpeningPoliciesCheck.md), [OrderDoorCheck](OrderDoorCheck.md), [OrderSettlementCases](OrderSettlementCases.md), [OutsideCheck](OutsideCheck.md), [PagePictures](PagePictures.md), [PartnerCallsCheck](PartnerCallsCheck.md), [PartnersCheck](PartnersCheck.md), [PassThroughCheck](PassThroughCheck.md), [PlanCheck](PlanCheck.md), [PolicyOpenCheck](PolicyOpenCheck.md), [PolicyPagesCheck](PolicyPagesCheck.md), [PolicyPreviewCheck](PolicyPreviewCheck.md), [PortCheck](PortCheck.md), [PostwarRecipeCheck](PostwarRecipeCheck.md), [PowerDrawCheck](PowerDrawCheck.md), [PowerPlantsCheck](PowerPlantsCheck.md), [PowerPriceCheck](PowerPriceCheck.md), [PriceLevelCheck](PriceLevelCheck.md), [QuarryingCheck](QuarryingCheck.md), [RailCheck](RailCheck.md), [RailDrawCheck](RailDrawCheck.md), [ReadPathCheck](ReadPathCheck.md), [RealDollarCheck](RealDollarCheck.md), [RecipeCheck](RecipeCheck.md), [RefineryCheck](RefineryCheck.md), [RefineryViewCheck](RefineryViewCheck.md), [ReformDials](ReformDials.md), [ReformPayments](ReformPayments.md), [ReloadCheck](ReloadCheck.md), [ResearchCheck](ResearchCheck.md), [ResearchViewCheck](ResearchViewCheck.md), [RoadCheck](RoadCheck.md), [SaveCompatibilityCheck](SaveCompatibilityCheck.md), [SaveFileCheck](SaveFileCheck.md), [SaveHeader](SaveHeader.md), [SaveSafetyCheck](SaveSafetyCheck.md), [SectorFlowCheck](SectorFlowCheck.md), [SectorPictureCheck](SectorPictureCheck.md), [SectorStatementCheck](SectorStatementCheck.md), [SicknessCheck](SicknessCheck.md), [SkipReportCheck](SkipReportCheck.md), [SlopeCheck](SlopeCheck.md), [SlopeRenders](SlopeRenders.md), [StaffingDrawCheck](StaffingDrawCheck.md), [StepsCheck](StepsCheck.md), [SulphideLeachCheck](SulphideLeachCheck.md), [SupplierCreditCheck](SupplierCreditCheck.md), [TradeBandCheck](TradeBandCheck.md), [TreasuryCheck](TreasuryCheck.md), [TruckRouteCheck](TruckRouteCheck.md), [UiSteadyCheck](UiSteadyCheck.md), [UserInterface](UserInterface.md), [VanCheck](VanCheck.md), [Village1900Check](Village1900Check.md), [WageLadder](WageLadder.md), [WageLadderCheck](WageLadderCheck.md), [WaterFirstCheck](WaterFirstCheck.md), [WaterStaffCheck](WaterStaffCheck.md), [WellCheck](WellCheck.md), [WholesaleFundingCheck](WholesaleFundingCheck.md), [WorksFinanceCheck](WorksFinanceCheck.md), [WorldCheck](WorldCheck.md), [WorldMoneysCheck](WorldMoneysCheck.md), [YoungBankCheck](YoungBankCheck.md), [ZoningCheck](ZoningCheck.md), [ZoningViewCheck](ZoningViewCheck.md)

## Sections

| line | section |
|---:|---|
| 74 | THE PRESETS (0.7.10) |
| 176 | THE BOUNDS ON A CUSTOM FOUNDING |
| 226 | · the name |
| 234 | · the world |
| 271 | · the record |
| 501 | · is it a city |
| 559 | WHAT IT BUYS (0.7.10) |

## Enum constants

| line | constant | says |
|---:|---|---|
| 146 | `Founding.Preset.INSANE` | Nothing in the treasury or the vault, and the founding ground owed abroad (0.7.14): the one preset under MIN_CASH, on purpose. |
| 147 | `Founding.Preset.LEAN` |  |
| 148 | `Founding.Preset.STANDARD` |  |
| 149 | `Founding.Preset.WEALTHY` |  |
| 150 | `Founding.Preset.CUSTOM` |  |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 109 | `Founding.INSANE_LAND_COUPON` | `.03` | Insane's coupon on the land it owes for, a year: 3%, Jerus's number. |
| 112 | `Founding.INSANE_LAND_YEARS` | `20` | Insane's land bond's term, in years: twenty, Jerus's "20y" - one of the six bond maturities (LongTermBond.MATURITIES). |
| 132 | `Founding.LEAN_CASH` | `25_000 * PriceLevel.FACTOR` | Lean's treasury, in thousands: D$25M - two-thirds of the founding village at a new city's invoices (three-quarters until the builders' sales tax went into them, 0.7.19), so the city borrows from its first months, for ... |
| 135 | `Founding.LEAN_RESERVE_USD` | `10_000 * PriceLevel.FACTOR` | Lean's vault, in thousands of US dollars: US$10M - a few months to two years of a young city's imports. |
| 138 | `Founding.WEALTHY_CASH` | `2_500_000 * PriceLevel.FACTOR` | Wealthy's treasury, in thousands: D$2.5B - the start every city had from 0.6.10 to 0.7.9, which the playtest never drew below D$2.46B in thirty years. |
| 141 | `Founding.WEALTHY_RESERVE_USD` | `1_000_000 * PriceLevel.FACTOR` | Wealthy's vault, in thousands of US dollars: US$1B - the old start's, which the playtest's defence took sixty-odd years to spend half of (month 739, the median of eight seeds). |
| 215 | `Founding.MIN_CASH` | `6_000 * PriceLevel.FACTOR` | The least a city may be founded with in its treasury, in thousands: D$6M, ten houses and a shop at a new city's invoices - D$5.37M since the builders' sales tax went into them (0.7.19; it was D$5M, over D$4.56M). |
| 218 | `Founding.MAX_CASH` | `10_000_000 * PriceLevel.FACTOR` | The most, in thousands: D$10B, four times the Wealthy start. |
| 221 | `Founding.MIN_RESERVE_USD` | `0` | The least in the vault, in thousands of US dollars: none, as every city had before 0.6.10. |
| 224 | `Founding.MAX_RESERVE_USD` | `4_000_000 * PriceLevel.FACTOR` | The most, in thousands of US dollars: US$4B, four times the Wealthy start. |
| 229 | `Founding.DEFAULT_CITY_NAME` | `"Danzik"` | The city a founding is named when nobody names it - Jerus's first city, and every save's before 0.7.10. |
| 232 | `Founding.MAX_CITY_NAME_LENGTH` | `24` | The longest city name: room for the window's title and the slot list's line, not a policy. |
| 237 | `Founding.DEFAULT_WORLD_SEED` | `4127` | The world a founding stands on when nobody rolls another: 4127, the map mockup's default seed (city-map.html), so every harness and the playtest found on the same ground. |
| 240 | `Founding.ROLLED_SEED_MAX` | `999_999_999` | The largest seed the founding screen's dice rolls: 999,999,999, nine digits a player can read back and type. |
| 308 | `Founding.MIN_RATE` | `.0001` | The range of custom quotes, leaving room either side of the historical rates and for later reforms. |
| 309 | `Founding.MAX_RATE` | `1_000_000` |  |
| 592 | `Founding.VILLAGE` | `{ { "House", "60" }, { "Convenience Store", "5" }, { "Mixed Farm", "2" }, { "...` | The founding village: the playtest's hand-built settlement, name and count. |
| 596 | `Founding.FIRST_WORKS` | `{ "Oil-Fired Plant", "Water Treatment Plant", "Elementary School", "Police St...` | The first big works, in the order a young city tends to need them. |

## Fields (state)

| line | field | says |
|---:|---|---|
| 152 | `private final String label` |  |
| 153 | `private final double cash, reserveUsd` |  |
| 273 | `private final String cityName` |  |
| 274 | `private final Currency currency` |  |
| 275 | `private final double cash` |  |
| 276 | `private final double reserveUsd` |  |
| 277 | `private final double meanInflation` |  |
| 278 | `private final long worldSeed` |  |
| 280 | `private final World.Key worldKey` | The world it stands on (0.7.115, batch E2): Key.generated(worldSeed), or the real Earth round a spot (onEarth(), since 0.7.121 the founding screen's, and kept by a save). |
| 282 | `private final Nations.Path path` | The path of the world beyond the city (WN1; spec-nations 7): Historical or Random, picked once at founding. |
| 284 | `private final long pathSeed` | The seed that draws the path (WN1; spec-nations 7.3) - not worldSeed, which is the ground's. |
| 295 | `private final boolean unfitted` | The city founded the 1900 way, its buildings' equipment unfitted (R1b; Game.unfitTheFounding()): false in every constructor and preset, on only by withUnfitted(). |
| 303 | `private final boolean onGold` | The founding screen's "start on gold" box beside the money (FB14; GD3-F, spec-gold-money 4.3): the city founds on Gold (ForeignAccounts.Regime.GOLD, Game.foundOnGold()) with goldUsd() of the founders' vault in gold. |
| 305 | `private final double rate` | Local units per US dollar, applied once after the founding purchases. |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 72 | 647 | **type** `public final class Founding` | How a city was founded: its name, its money's name, and the treasury and the vault the founders left it. |

### THE PRESETS (0.7.10) (lines 74-175)

| line | len | member | says |
|---:|---:|---|---|
| 115 | 5 | `public static double landBondUsd(CityLand land)` | What an Insane city owes for its founding ground, in thousands of US dollars: the plots its centre holds, as the land office charges ground (LandMarket.groundKm2()), at the land market's opening dollar price a square ... |
| 122 | 3 | `public static double landBondUsd(long worldSeed)` | ...for a city founded on the world of this seed (LandManager.foundingLand()): what the founding screen quotes, and what Game.foundTheLandBond() books. |
| 127 | 3 | `public static double landBondUsd(World.Key worldKey)` | ...on the world a key names (0.7.115): Game.foundTheLandBond()'s, its founding's key. |
| 144 | 31 | **type** `public enum Preset` | The five choices of money, hardest first; CUSTOM carries no figures of its own. |
| 155 | 5 | `Preset(String label, double cash, double reserveUsd)` _(in Founding.Preset)_ |  |
| 161 | 1 | `public String label()` _(in Founding.Preset)_ |  |
| 163 | 1 | `public double cash()` _(in Founding.Preset)_ | The treasury, in thousands; NaN for CUSTOM. |
| 165 | 1 | `public double reserveUsd()` _(in Founding.Preset)_ | The vault, in thousands of US dollars; NaN for CUSTOM. |
| 168 | 6 | `public static Preset of(double cash, double reserveUsd)` _(in Founding.Preset)_ | The preset these two figures are, or CUSTOM. |

### THE BOUNDS ON A CUSTOM FOUNDING (lines 176-225)

### the name (lines 226-233)

### the world (lines 234-270)

| line | len | member | says |
|---:|---:|---|---|
| 243 | 3 | `public static long rollWorldSeed()` | A seed for the founding screen's dice, 1 to ROLLED_SEED_MAX. |
| 248 | 9 | `public static Long parseWorldSeed(String typed)` | A typed seed as a whole number - digits, a leading minus, commas ignored - or null when it is not one. |
| 265 | 5 | `public static long derivedWorldSeed(String cityName, double foundingCash, double landOwnedSqFt, int month)` | The seed a save from before 0.7.56 is read with (spec-land 2.9): SplitMix64 of its city's name's hash, the bits of the treasury it was founded with, the bits of the ground it owns and the month, XORed - what the save ... |

### the record (lines 271-500)

| line | len | member | says |
|---:|---:|---|---|
| 321 | 5 | `public Founding(String cityName, Currency currency, double cash, double reserveUsd, double meanInflation, long worldSeed)` | A founding exactly as given. |
| 328 | 15 | `private Founding(String cityName, Currency currency, double cash, double reserveUsd, double meanInflation, World.Key worldKey, ...` | A founding as given on the world a key names (0.7.115): its seed the key's. |
| 345 | 3 | `public Founding(String cityName, Currency currency, double cash, double reserveUsd, double meanInflation)` | ...on the default world, DEFAULT_WORLD_SEED. |
| 350 | 3 | `public static Founding defaults()` | The defaults: Danzik, its money named after it, the Standard preset, the default world - what "Found with defaults" founded until 0.7.21. |
| 355 | 5 | `public static Founding named(String cityName, Preset preset, double meanInflation)` | A city with its money named after it, on one of the four presets with figures. |
| 362 | 3 | `public static Founding custom(String cityName, double cash, double reserveUsd, double meanInflation)` | A city with its money named after it, on figures of the player's own. |
| 367 | 3 | `public Founding withCurrency(Currency typed)` | The same founding with money the player named by hand - Currency.typed(), which is null when the typed pair does not pass, and problem() then says so. |
| 372 | 3 | `public Founding withWorldSeed(long seed)` | The same founding on another world: the founding screen's World field and its dice (0.7.56). |
| 377 | 3 | `public Founding withWorldKey(World.Key key)` | The same founding on the world a key names (0.7.115): an Earth world (onEarth()) or a harness's; a generated key is withWorldSeed(). |
| 382 | 3 | `public Founding onEarth(double lat, double lon)` | The same founding on the real Earth round a spot (0.7.121, batch E4): its seed this founding's, its data the game's, EarthData.EARTH_2 - the founding screen's Earth. |
| 387 | 3 | `public Founding withMeanInflation(double meanInflation)` | The same founding with the world's mean inflation it is handed (Game.getFounding()), on the same world. |
| 392 | 4 | `public Founding withPath(Nations.Path path, long seed)` | The same founding on another path of the world beyond the city, drawn from this seed (WN1; spec-nations 7): the founding screen's Historical or Random and its dice. |
| 398 | 3 | `public Founding withUnfitted(boolean on)` | The same founding founded the 1900 way, its buildings' equipment unfitted, or not (R1b; isUnfitted()): every other choice kept. |
| 403 | 3 | `public Founding withGold(boolean on)` | The same founding with the founding screen's "start on gold" box ticked, or not (FB14; isOnGold()): every other choice kept. |
| 407 | 3 | `public Founding withRate(double rate)` |  |
| 411 | 1 | `public double getRate()` |  |
| 413 | 4 | `public static String rateProblem(double rate)` |  |
| 419 | 3 | `public static Founding legacy(double meanInflation)` | What a save from before 0.7.10 was founded with. |
| 423 | 1 | `private static String clean(String name)` |  |
| 425 | 1 | `public String getCityName()` |  |
| 426 | 1 | `public Currency getCurrency()` |  |
| 428 | 1 | `public double getCash()` | The treasury it was founded with, in thousands. |
| 430 | 1 | `public double getReserveUsd()` | The vault it was founded with, in thousands of US dollars - bought on day one at the opening rate. |
| 432 | 1 | `public double getMeanInflation()` | The world's average inflation it was founded into. |
| 434 | 1 | `public Preset getPreset()` | Which of the five this is. |
| 436 | 1 | `public long getWorldSeed()` | The seed of the world it stands on (0.7.56): World.of(getWorldSeed()) is its ground. |
| 438 | 1 | `public World.Key getWorldKey()` | The world it stands on (0.7.115): World.of(getWorldKey()) is its ground - the generated world of getWorldSeed() but on Earth. |
| 440 | 1 | `public Nations.Path getPath()` | The path of the world beyond the city (WN1; spec-nations 7): Historical or Random. |
| 442 | 1 | `public long getPathSeed()` | The seed that draws the path (WN1; spec-nations 7.3) - not getWorldSeed(), the ground's. |
| 454 | 1 | `public double goldUsd(double rate)` | THE FOUNDERS' GOLD (FB14; GD3-F, ★): how much of the vault the "start on gold" box puts into gold, in thousands of US dollars, at this rate (D$ per US$) - none without the box. |
| 457 | 5 | `public static double goldUsd(double cash, double reserveUsd, double rate)` | ...for these figures, box or not: what the founding screen quotes beside the box. |
| 464 | 1 | `public double dollarsUsd(double rate)` | What of the vault stays in US dollars at this rate (FB14; REV-FB14): the vault less goldUsd(rate) - all of it without the box. |
| 467 | 3 | `public static double dollarsUsd(double cash, double reserveUsd, double rate)` | ...for these figures, the box ticked: the vault less goldUsd(cash, reserveUsd, rate), nothing in every preset. |
| 475 | 4 | `public static double goldShareOfTreasury(double cash, double reserveUsd, double rate)` | ...and what that gold is worth against the treasury, at this rate (FB14; REV-FB14): COVER_RATIO when the vault is deep enough (Lean's, Wealthy's, a deeper custom vault's), less when the whole vault falls short of it (... |
| 481 | 3 | `public static boolean goldCoversTheLaw(double cash, double reserveUsd, double rate)` | ...whether the gold is the law's whole share of the treasury, not all a shallower vault has (a rounding short of it counts). |
| 486 | 1 | `public boolean isOnGold()` | Whether the city founds on Gold, the founding screen's "start on gold" box (FB14; withGold()): false unless it says so. |
| 489 | 1 | `public boolean isUnfitted()` | Whether the city is founded the 1900 way, its buildings' equipment unfitted (R1b; Game.unfitTheFounding()): false unless withUnfitted() said so (the founding screen's "1900" chip and the playtest's flag since R1d). |
| 491 | 1 | `public World.Kind getWorldKind()` | Which world it stands on (0.7.121): GENERATED, or EARTH. |
| 493 | 1 | `public boolean isOnEarth()` | Whether it stands on the real Earth (0.7.121). |
| 495 | 1 | `public double getEarthLat()` | On Earth, the spot's latitude in degrees - the projection's centre, which the site is snapped from; NaN on a generated world (0.7.121). |
| 497 | 1 | `public double getEarthLon()` | ...and its longitude. |
| 499 | 1 | `public String getEarthData()` | On Earth, the data it is drawn from, by identity ("earth-2:<hash>"); null on a generated world (0.7.121). |

### is it a city (lines 501-558)

| line | len | member | says |
|---:|---:|---|---|
| 504 | 8 | `public static String cityNameProblem(String name)` | Why a city name will not do, in the player's words, or null when it will. |
| 514 | 6 | `public static String cashProblem(double cash)` | Why a treasury will not do, or null. |
| 522 | 6 | `public static String reserveProblem(double reserveUsd)` | Why a vault will not do, or null. |
| 537 | 21 | `public String problem()` | Why this founding cannot found a city, or null when it can: the first of the city's name, its money (a typed pair that did not pass leaves no currency - the screen says which half), the two amounts and the world - and... |

### WHAT IT BUYS (0.7.10) (lines 559-718)

| line | len | member | says |
|---:|---:|---|---|
| 600 | 1 | **type** `public record Work(String name, double cost, boolean fitsInCash, double bondNeeded)` | One of the first works: what it is invoiced at on a new city, and whether the treasury pays it in cash after the village or needs a bond for the rest. |
| 606 | 17 | **type** `public record Buys(double village, double leftAfterVillage, List<Work> works, double reserveUsd, String vau...` | What a founding buys: the village, what is left, each first work taken on its own after the village, and the vault in words. |
| 610 | 5 | `public List<Work> inCash()` _(in Founding.Buys)_ | The works the treasury pays for in cash after the village, each on its own. |
| 617 | 5 | `public List<Work> onABond()` _(in Founding.Buys)_ | The ones it needs a bond for. |
| 625 | 3 | `public static double foundingMaterialPrice()` | What one unit of building material costs a new city abroad: the world's price at the opening rate, the world's level at one. |
| 634 | 5 | `public static double foundingBuildersRate()` | The builders' sales tax on a new city: what a fresh policy charges them in the city's first month (0.7.19; Game, THE BUILDERS' PRICE), opened as a city's is at its founding (TaxPolicy.openAtFounding(), OP1: the sales ... |
| 647 | 3 | `public static double orderCost(BuildingsTemplate t, int quantity, double yard)` | An order's invoice on a new city with `yard` units of material in the yard: its cash cost - no wage has been paid yet, so its labour is at the founding ladder - and whatever material the yard does not hold at founding... |
| 652 | 5 | `public static double orderCost(BuildingsTemplate t, int quantity, double yard, double multiple)` | ...with its work at the builders' multiple (FC1; BuildingManager.orderPriceMultiplier()): the cash cost times it, the material not. |
| 659 | 3 | `public static Buys whatItBuys(List<BuildingsTemplate> catalogue, double cash, double reserveUsd)` | What these two figures buy, over this catalogue. |
| 669 | 3 | **type** `public interface OrderMultiple` | The builders' price multiple of an order (FC1; BA1): with `pointsAhead` ordered before it on the queue, for `n` buildings of `pointsEach` points, each on the queue the ones before it leave (BuildingManager.orderPriceM... |
| 670 | 1 | `double of(double pointsAhead, double pointsEach, long n)` _(in Founding.OrderMultiple)_ |  |
| 679 | 22 | `public static Buys whatItBuys(List<BuildingsTemplate> catalogue, double cash, double reserveUsd, OrderMultiple multiple)` | ...on a founded city's builders (FC1): `multiple` is their price's multiple with that many points ordered ahead of an order on its queue (BuildingManager.orderPriceMultiplier(double, double, long)), so the village is ... |
| 703 | 10 | `public static String vaultSays(double reserveUsd)` | The vault, in words: what it is for. |
| 714 | 4 | `private static BuildingsTemplate find(List<BuildingsTemplate> catalogue, String name)` |  |

