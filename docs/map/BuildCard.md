# BuildCard.java - 2,323 lines · 139 methods · 17 constants · model

`ham/citybuildersim/BuildCard.java` - generated 2026-12-19 by CodeMap; line numbers are as of that run.

> One build card's figures, for every one of the buildings in buildings.json
> (0.7.25; 143 of them since FR3, the Bulk Berth): what
> it gives the city and in what unit, its price per unit of that, the scarce
> resource it takes, the group it is compared within and where in that group
> it stands, what one costs to run, the verdict on an order of it - and, for
> the buildings investors put up, what they last decided and the first gate
> this one fails for them now.
> 
> WHY. Jerus, after seeing 0.7.24: "also the build card for every building,
> i think the card itself needs a redesign dont you think?" The city's five
> categories had a card that answered "which of these, and what does it give
> me"; the market's nine kept the 0.7.21 card, a name, two prices and a
> stepper. One card for all 73 now (the project's design note for 0.7.25,
> from the design study card-spec-0725): a hero that says what the building
> gives the city, a money bar, a bar for the category's scarce resource, the
> investors' line, what it needs, and the order. The figures moved out of
> the screen into this class so a harness (BuildCardCheck) can hold them
> without the toolkit; the screen keeps the words that carry money (it
> formats money the way every screen does) and the layout.
> 
> Since 0.7.142 (batch I13) a materials building's card says where it
> stands, how its sector weighs it, its own power, the old metal it buys,
> who here buys what it makes and a crew's E (THE MATERIALS' CARDS), and
> the nine industries' pages end on the same chain (chainLines()).
> 
> Pure: it reads the city and changes nothing. Every figure is a model read,
> or a ratio of two, and each is named where it is made below.

**Uses:** [Game](Game.md) (93), [BuildingsTemplate](BuildingsTemplate.md) (84), [BuildAdvice](BuildAdvice.md) (68), [Sector](Sector.md) (51), [Good](Good.md) (41), [NewUnit](NewUnit.md) (32), [Sectors](Sectors.md) (21), [Forestry](Forestry.md) (12), [HousingMarket](HousingMarket.md) (11), [Refining](Refining.md) (10), [JobType](JobType.md) (9), [Resource](Resource.md) (9), [StrategicReserve](StrategicReserve.md) (8), [CareType](CareType.md) (7), [Ports](Ports.md) (7), [BuildingType](BuildingType.md) (7), [BusinessInvestment](BusinessInvestment.md) (7), [BuildingsStacks](BuildingsStacks.md) (6), [Formats](Formats.md) (5), [BuildingManager](BuildingManager.md) (5), [Oil](Oil.md) (5), [LandManager](LandManager.md) (5), [ProcessingSector](ProcessingSector.md) (5), [SpreadPlanner](SpreadPlanner.md) (5), [Retail](Retail.md) (4), [FleetEconomics](FleetEconomics.md) (3), [CityNeeds](CityNeeds.md) (3), [ExtractionSector](ExtractionSector.md) (3), [ConstructionControl](ConstructionControl.md) (2), [WorksValue](WorksValue.md) (2)... and 19 more

**Used by (78):** [AdviceValueOracle](AdviceValueOracle.md), [BooksBench](BooksBench.md), [BooksPanelCheck](BooksPanelCheck.md), [BottomConsole](BottomConsole.md), [BridgeCheck](BridgeCheck.md), [BuildAdvice](BuildAdvice.md), [BuildCardCheck](BuildCardCheck.md), [BuildCatalogue](BuildCatalogue.md), [BuildMenuCheck](BuildMenuCheck.md), [BuildPanel](BuildPanel.md), [BuildScreen](BuildScreen.md), [BuildTiles](BuildTiles.md), [BuildingDataCheck](BuildingDataCheck.md), [BuildingLook](BuildingLook.md), [BuildingStackCheck](BuildingStackCheck.md), [CementConcrete](CementConcrete.md), [ChainView](ChainView.md), [ChainViewCheck](ChainViewCheck.md), [ChildcareCheck](ChildcareCheck.md), [CoalMining](CoalMining.md), [ConsoleBench](ConsoleBench.md), [ConstructionControlCheck](ConstructionControlCheck.md), [CopperMining](CopperMining.md), [CopperRefining](CopperRefining.md), [CurrencyCheck](CurrencyCheck.md), [EssentialWorksCheck](EssentialWorksCheck.md), [FleetOrderSweepCheck](FleetOrderSweepCheck.md), [Forestry](Forestry.md), [GoldMining](GoldMining.md), [HeavyIndustry](HeavyIndustry.md), [HeldQuotesCheck](HeldQuotesCheck.md), [HistoricalRecipeCheck](HistoricalRecipeCheck.md), [HomePowerCheck](HomePowerCheck.md), [HousingCheck](HousingCheck.md), [HydroCheck](HydroCheck.md), [InfrastructureScreen](InfrastructureScreen.md), [KeptBench](KeptBench.md), [KeptCheck](KeptCheck.md), [LandmassCheck](LandmassCheck.md), [LongPlaytest](LongPlaytest.md), [MapBench](MapBench.md), [MapBuildings](MapBuildings.md), [MapCards](MapCards.md), [MapHooksCheck](MapHooksCheck.md), [Mining](Mining.md), [MoneyWordsCheck](MoneyWordsCheck.md), [NewUnitCheck](NewUnitCheck.md), [OilCheck](OilCheck.md), [OpeningOrderCheck](OpeningOrderCheck.md), [OrderSettlementCases](OrderSettlementCases.md), [PanelPagesCheck](PanelPagesCheck.md), [PortCheck](PortCheck.md), [PowerPlantsCheck](PowerPlantsCheck.md), [Quarrying](Quarrying.md), [ReadPathCheck](ReadPathCheck.md), [ReformDials](ReformDials.md), [RoadCheck](RoadCheck.md), [RunWorksCheck](RunWorksCheck.md), [SectorFlow](SectorFlow.md), [SectorFlowCheck](SectorFlowCheck.md), [SectorPanel](SectorPanel.md), [SectorPicture](SectorPicture.md), [SectorPictureCheck](SectorPictureCheck.md), [SectorScreen](SectorScreen.md), [SectorStatementCheck](SectorStatementCheck.md), [SectorView](SectorView.md), [SectorsView](SectorsView.md), [SectorsViewCheck](SectorsViewCheck.md), [StaffingDrawCheck](StaffingDrawCheck.md), [StepsCheck](StepsCheck.md), [SubstationCheck](SubstationCheck.md), [TownGridCheck](TownGridCheck.md), [WaterCheck](WaterCheck.md), [WellCheck](WellCheck.md), [WoodProducts](WoodProducts.md), [WorksFinanceCheck](WorksFinanceCheck.md), [ZoningScreen](ZoningScreen.md), [ZoningViewCheck](ZoningViewCheck.md)

## Sections

| line | section |
|---:|---|
| 41 | WHAT KIND OF CARD |
| 157 | THE CITY'S WORDS (0.7.24, moved here from the screen in 0.7.25) |
| 253 | THE MARKET'S GROUPS |
| 410 | VALUE ADDED |
| 538 | ONE CARD |
| 870 | A BERTH'S PAYBACK AND THE DEPOT'S LINE (FR4, 2026-10-20; the study's |
| 907 | A GROUP OF CARDS, SCALED AND TAGGED |
| 1255 | THE INVESTORS' LINE (market cards) |
| 1572 | EVERY GATE (0.7.75, the sector statements' R4) |
| 1703 | THE MATERIALS' CARDS (0.7.142, batch I13; docs/studies/spec-materials.md |
| 2120 | THE WORD'S KIND (0.7.30) |
| 2212 | ONE SECTOR'S INVESTORS (0.7.30) |
| 2286 | THE VERDICT ON AN ORDER |

## Enum constants

| line | constant | says |
|---:|---|---|
| 68 | `BuildCard.Kind.CITY` |  |
| 68 | `BuildCard.Kind.HOMES` |  |
| 68 | `BuildCard.Kind.CUSTOMERS` |  |
| 68 | `BuildCard.Kind.MEALS` |  |
| 68 | `BuildCard.Kind.BRANCH` |  |
| 68 | `BuildCard.Kind.RAIL` |  |
| 68 | `BuildCard.Kind.POINTS` |  |
| 68 | `BuildCard.Kind.MAKER` |  |
| 68 | `BuildCard.Kind.OFFICE` |  |
| 68 | `BuildCard.Kind.PUMP` |  |
| 68 | `BuildCard.Kind.TANKS` |  |
| 68 | `BuildCard.Kind.BERTHS` |  |
| 68 | `BuildCard.Kind.SLOTS` |  |
| 68 | `BuildCard.Kind.PIPE` |  |
| 68 | `BuildCard.Kind.DEPOT` |  |
| 68 | `BuildCard.Kind.BRIDGE` |  |
| 76 | `BuildCard.Bar2.LAND` |  |
| 76 | `BuildCard.Bar2.UNFILLED` |  |
| 76 | `BuildCard.Bar2.UNSTAFFABLE` |  |
| 76 | `BuildCard.Bar2.NONE` |  |
| 933 | `BuildCard.NoteKind.DOORS` |  |
| 933 | `BuildCard.NoteKind.SHOPS` |  |
| 933 | `BuildCard.NoteKind.MADE` |  |
| 933 | `BuildCard.NoteKind.RAIL` |  |
| 933 | `BuildCard.NoteKind.LUXURY` |  |
| 933 | `BuildCard.NoteKind.MEALS` |  |
| 933 | `BuildCard.NoteKind.PUMP` |  |
| 933 | `BuildCard.NoteKind.NONE` |  |
| 1301 | `BuildCard.GateKind.DEPOSIT` |  |
| 1301 | `BuildCard.GateKind.LICENCE` |  |
| 1301 | `BuildCard.GateKind.STAFFING` |  |
| 1301 | `BuildCard.GateKind.LAND` |  |
| 1301 | `BuildCard.GateKind.LOSS` |  |
| 1301 | `BuildCard.GateKind.INTEREST` |  |
| 1301 | `BuildCard.GateKind.LENDER` |  |
| 1592 | `BuildCard.Mark.PASS` |  |
| 1592 | `BuildCard.Mark.FAIL` |  |
| 1592 | `BuildCard.Mark.NONE` |  |
| 2152 | `BuildCard.WordKind.BUILDING` |  |
| 2152 | `BuildCard.WordKind.SELLING` |  |
| 2152 | `BuildCard.WordKind.LAND` |  |
| 2152 | `BuildCard.WordKind.STAFF` |  |
| 2152 | `BuildCard.WordKind.LICENCE` |  |
| 2152 | `BuildCard.WordKind.ORE` |  |
| 2152 | `BuildCard.WordKind.SUPPLY` |  |
| 2152 | `BuildCard.WordKind.CREDIT` |  |
| 2152 | `BuildCard.WordKind.MONEY` |  |
| 2152 | `BuildCard.WordKind.ENOUGH` |  |
| 2152 | `BuildCard.WordKind.NONE` |  |
| 2152 | `BuildCard.WordKind.OTHER` |  |
| 2295 | `BuildCard.VerdictKind.NO_DEPOSIT` |  |
| 2295 | `BuildCard.VerdictKind.NO_LICENCE` |  |
| 2295 | `BuildCard.VerdictKind.NO_LAND` |  |
| 2295 | `BuildCard.VerdictKind.BILL` |  |
| 2295 | `BuildCard.VerdictKind.MONTHS` |  |
| 2295 | `BuildCard.VerdictKind.NO_COAST` |  |
| 2295 | `BuildCard.VerdictKind.NO_RIVER` |  |
| 2295 | `BuildCard.VerdictKind.NO_BRIDGE` |  |
| 2295 | `BuildCard.VerdictKind.NO_WATER` |  |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 176 | `BuildCard.KILOWATTS` | `" kW"` | The words after a power plant's figure (0.7.28): kilowatts, the model's unit and a rate - "units a month" until then, which was neither. |
| 279 | `BuildCard.GROUP_ORDER` | `{ "Homes", "Groceries", "Filling stations", "The bank's branches", "Food mill...` | The market groups, in the order a page lays them out. |
| 543 | `BuildCard.ROAD_PER` | `"trip over " + BuildAdvice.LIFE_MONTHS / 12 + " years, with its land"` | What a road card's first bar is per (0.7.70): a trip it takes off the road, over its life, its ground in it - BuildAdvice.lifetime() over BuildAdvice.unit(); the bar's (i) says the rest. |
| 1061 | `BuildCard.Supply.LEAST` | `.5` | Less than this many units short is none of it, as a home's door is (HomesNote). |
| 1064 | `BuildCard.Supply.PART` | `.0005` | ...and less than this part of what was used, a twentieth of a percent: too little to build for. |
| 1125 | `BuildCard.STAFFED` | `.995` | The share of its posts filled that counts as all of them, where a card says a building can be staffed. |
| 1319 | `BuildCard.DRY_OIL` | `"dry oil"` | A DEPOSIT gate's word for a land Oil Well (0.7.103): its count is of dry sites (Game.sitesFor()). |
| 1322 | `BuildCard.NO_FEED` | `"no feed: no crude unit stands to run its stream"` | What a conversion unit's card says in place of a loss with no crude unit standing to feed it (0.7.103). |
| 1847 | `BuildCard.NOTHING_TO_WASH` | `"no raw coal goes unwashed"` | What a washing plant's feed gate says while its sector's coking mines make no raw coal its plants do not wash (CoalMining.unwashed()). |
| 2155 | `BuildCard.LAND_WORDS` | `{ "no land", "short of homes" }` | The phrases each kind is read by, in lower case; a word starting "Could not build" is LAND as well, and one starting "Declined" is MONEY unless CREDIT took it. |
| 2157 | `BuildCard.STAFF_WORDS` | `{ "could staff" }` | ...STAFF's. |
| 2159 | `BuildCard.LICENCE_WORDS` | `{ "licence", "licences" }` | ...LICENCE's: whole words, so the plural as well. |
| 2161 | `BuildCard.ORE_WORDS` | `{ "deposit", "ore", "forest", "field", "fields", "worked out" }` | ...ORE's: the ground has none - and since 0.7.138 Forestry's, the forest it may cut (none, or too little for E); since 0.7.142 a field of its type and a resource worked out, named as itself ("no coking coal left in th... |
| 2163 | `BuildCard.SUPPLY_WORDS` | `{ "fabricates", "will not sell" }` | ...SUPPLY's. |
| 2165 | `BuildCard.CREDIT_WORDS` | `{ "borrowing ban", "bank", "default point", "down payment", "lender", "mortga...` | ...CREDIT's. |
| 2167 | `BuildCard.MONEY_WORDS` | `{ "below cost", "no margin", "worth sinking", "worth building", "cost more th...` | ...MONEY's. |
| 2171 | `BuildCard.ENOUGH_WORDS` | `{ "ahead of", "already", "covers all", "months of work queued", "months of wo...` | ...ENOUGH's. |

## Fields (state)

| line | field | says |
|---:|---|---|
| 1488 | `static long weighings` | How many times a building has been weighed (KT2): a harness's count, so that a page which shows no building's estimate can be shown to ask for none. |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 37 | 2287 | **type** `public final class BuildCard` | One build card's figures, for every one of the buildings in buildings.json (0.7.25; 143 of them since FR3, the Bulk Berth): what it gives the city and in what unit, its price per unit of that, the scarce resource it t... |
| 39 | 1 | `private BuildCard()` |  |

### WHAT KIND OF CARD (lines 41-156)

| line | len | member | says |
|---:|---:|---|---|
| 68 | 1 | **type** `public enum Kind` | CITY: the picked ring's measure. |
| 76 | 1 | **type** `public enum Bar2` | What bar 2 measures: LAND per unit (the market's scarce resource), UNFILLED posts per 10,000 served (the city's, Jerus's pick in 0.7.24), UNSTAFFABLE posts of 100 (offices, whose three cards differ only in who they em... |
| 114 | 42 | **type** `public record Figures(BuildingsTemplate template, Kind kind, String group, String verb, double figure, Stri...` | One card's figures. |
| 124 | 1 | `public long[] crew()` _(in BuildCard.Figures)_ |  |
| 126 | 1 | `public long posts(JobType job)` _(in BuildCard.Figures)_ |  |
| 128 | 4 | `public boolean releasesStaff()` _(in BuildCard.Figures)_ |  |
| 134 | 3 | `public double fullPayroll(Game game)` _(in BuildCard.Figures)_ | The change in monthly wages at full staffing, before the running-cost figure allows for vacancies. |
| 138 | 5 | `public long totalPosts()` _(in BuildCard.Figures)_ |  |
| 145 | 1 | `public double drawWhenOpen()` _(in BuildCard.Figures)_ | PW8: the kW its building draws as its draw is billed, at newUnit()'s, a home's at the year's draw (NewUnit.drawIn()); below the nameplate (newUnit().getElectricityConsumption()) only in a city founded the 1900 way bef... |
| 148 | 1 | `public boolean addsNothing()` _(in BuildCard.Figures)_ | No positive unit to price against: a maker whose inputs cost more than it makes, or a city building nobody could staff. |
| 151 | 1 | `public boolean inMonths()` _(in BuildCard.Figures)_ | Measured in months of what it adds or exports, not a price per unit. |
| 154 | 1 | `public boolean market()` _(in BuildCard.Figures)_ | Built by investors as well as by the city - not the city's own Strategic Reserve (0.7.85) or sea terminals (0.7.86), which only the city builds. |

### THE CITY'S WORDS (0.7.24, moved here from the screen in 0.7.25) (lines 157-252)

| line | len | member | says |
|---:|---:|---|---|
| 179 | 18 | `public static String[] doesWords(BuildAdvice.Measure m, BuildingsTemplate t)` | The words before the figure and after it, for a city building on a measure. |
| 199 | 14 | `public static String perWords(BuildAdvice.Measure m)` | ...the one of it a cost is per: "cost per patient", "cheapest per child". |
| 215 | 14 | `public static String perPlural(BuildAdvice.Measure m)` | ...and many of it, for the staff bar's "per 10,000 patients". |
| 235 | 3 | `public static double served(Game game, BuildAdvice.Measure m, BuildingsTemplate t)` | What one serves at today's staffing, in the measure's own unit (BuildAdvice.unit()); for road capacity the road's own capacity, since BuildAdvice.unit() is the advice's trips relieved. |
| 240 | 4 | `public static double served(Game game, BuildAdvice.Measure m, NewUnit u)` | ...of one new building already resolved (QN1). |
| 246 | 6 | `public static BuildAdvice.Measure cityMeasure(BuildingsTemplate t)` | The first ring of its category a city building serves - its group on a page that has none picked. |

### THE MARKET'S GROUPS (lines 253-409)

| line | len | member | says |
|---:|---:|---|---|
| 295 | 52 | `public static String group(BuildingsTemplate t)` | The heading a building is compared under: a market building's group by its owning sector, or, for a city building, the first ring of its category it serves. |
| 354 | 6 | `public static String groupOf(Game game, Sector sector)` | The group a sector's own buildings are compared under on Build (0.7.30): its first own building's - "Food mills" for the sector called Industry, which bakes. |
| 362 | 3 | `public static boolean citys(BuildingsTemplate t)` | A building only the city builds and nobody's investors weigh: a city category's, and the city's Strategic Reserve (0.7.85) and sea terminals (0.7.86) on a market page. |
| 367 | 8 | `public static String categoryOf(Game game, Sector sector)` | ...and the Build category that group is on: "Industry"; null with none. |
| 377 | 4 | `public static int groupRank(String group)` | Where a market group sits in Build's order (GROUP_ORDER); after them all for one not in it. |
| 387 | 22 | `public static Kind kindOf(BuildingsTemplate t)` | What a building is measured in (see Kind). |

### VALUE ADDED (lines 410-537)

| line | len | member | says |
|---:|---:|---|---|
| 431 | 5 | `public static double priceOf(Game game, Good g)` | The price a good is valued at for value added, or NaN for one with no market price. |
| 446 | 3 | `public static double valueAdded(Game game, BuildingsTemplate t)` | What one makes less what it uses a month, at today's prices - what it makes being a crude unit's slate since 0.7.76 (sectors.Refining.madeBy()), its template naming only the crude. |
| 451 | 5 | `public static double valueAdded(Game game, NewUnit u)` | ...of one new building already resolved (QN1): what its own recipe makes and uses. |
| 458 | 16 | `static double valueAdded(Game game, BusinessInvestment.OpeningOrder opening)` | The value added by the same physical lot as the offered crew and invoice. |
| 475 | 25 | `private static double valueOfUnit(Game game, NewUnit u)` |  |
| 502 | 3 | `public static String feedWords(BuildingsTemplate t)` | A conversion unit's feed in words, after its figure (0.7.80): " litres of heavy naphtha a month". |
| 512 | 7 | `public static String goodWords(Good g)` | A good after its count: " t of steel", " kg of bread", " units of building materials", " seat-months of support work" - and for a good counted in itself, " cars", " vans and trucks", " wagon sets of rolling stock". |
| 521 | 5 | `static String makerVerb(BuildingsTemplate t)` | The verb a maker's hero opens on: a farm grows, a mine lifts, the rest make. |
| 528 | 3 | `static Good firstGood(BuildingsTemplate t)` | The good a maker's or an office's hero names: the first it makes. |
| 533 | 4 | `static Good firstGood(NewUnit u)` | ...of one new building already resolved (QN1): the first its own recipe makes. |

### ONE CARD (lines 538-869)

| line | len | member | says |
|---:|---:|---|---|
| 555 | 2 | **type** `public record Paving(long paveable, long paving, Game.BuildQuote one, double unit, double frees, double per...` | PAVING, ON THE GRAVEL ROAD'S CARD (0.7.70; ConstructionControl, F): the gravel roads the city could pave and those being paved, the quote for one (Game.quotePave()), the trips one paving takes off the road (BuildAdvic... |
| 558 | 14 | `public static Paving paving(Game game, BuildingsTemplate t)` |  |
| 574 | 3 | `public static double runningCost(Game game, BuildingsTemplate t)` | What one costs to keep a month: upkeep and filled posts at today's wages, as the utility and government books pay them. |
| 579 | 4 | `public static double runningCost(Game game, NewUnit u)` | ...of one resolved new order, or one share of the standing crew. |
| 585 | 11 | `static double standingRunningCost(Game game, BuildingsTemplate t)` | Upkeep and payroll of the supplied building figures, for a standing share or recipe pricing. |
| 598 | 4 | `static double payroll(Game game, long[] crew)` | Payroll of a whole-stack crew change, at current wages and fill. |
| 603 | 3 | `private static double payroll(long[] crew, double[] wages, double[] fill)` |  |
| 608 | 6 | `public static WorksValue.Value worksValue(Game game, BuildingsTemplate t, BuildAdvice.Measure m)` | The same full-horizon sum the advice uses, exposed to every city work's card (HW1). |
| 616 | 4 | `public static Sector ownerOf(Game game, BuildingsTemplate t)` | The sector whose money and staffing test a market building is judged by: its owner, or retail for the bank's branch (planBank() asks retail). |
| 625 | 4 | `public static Figures of(Game game, BuildingsTemplate t, BuildAdvice.Measure m)` | One card's figures. |
| 631 | 1 | `public static Figures standing(Game game, BuildingsTemplate t)` | ...of one that stands (UX5, the map's card): what an installed building of the template does, at its own recipe and posts. |
| 633 | 236 | `private static Figures of(Game game, BuildingsTemplate t, BuildAdvice.Measure m, NewUnit nu, boolean stands)` |  |

### A BERTH'S PAYBACK AND THE DEPOT'S LINE (FR4, 2026-10-20; the study's (lines 870-906)

| line | len | member | says |
|---:|---:|---|---|
| 886 | 3 | `public static BuildAdvice.BerthPayback payback(Game game, BuildingsTemplate t)` | A sea terminal's payback for its card: BuildAdvice.berthPayback(), the advice's own read; null for any building but a terminal. |
| 897 | 1 | **type** `public record Depot(double trucks, double room, double onStreet, boolean wouldBuild, double waitsFor)` | The Truck Depot's investors' line (FR4): Freight's trucks, the room its depots keep (Haulage.depotRoom()), the trucks past it on the street (Haulage.onStreet()), whether Freight would order this depot now (Haulage.dep... |
| 900 | 6 | `public static Depot depot(Game game, BuildingsTemplate t)` | The Truck Depot's line figures (FR4), or null for any other building. |

### A GROUP OF CARDS, SCALED AND TAGGED (lines 907-1254)

| line | len | member | says |
|---:|---:|---|---|
| 933 | 1 | **type** `public enum NoteKind` | A note under a group's heading, by kind: DOORS {studios' households without a door, families'} (RealEstate.doorShortfall(); a negative is doors to spare); SHOPS {the shops' coverage a month, the people}; MADE {the cit... |
| 935 | 1 | **type** `public record Note(NoteKind kind, double a, double b, Good good)` |  |
| 938 | 38 | **type** `public record Group(String title, List<Figures> cards, Note note)` | One group: its heading, its cards in catalogue order, and its note. |
| 941 | 1 | `public boolean track()` _(in BuildCard.Group)_ | More than one card, so the bars have something to compare and draw a track. |
| 943 | 1 | `public double most1()` _(in BuildCard.Group)_ |  |
| 944 | 1 | `public double least1()` _(in BuildCard.Group)_ |  |
| 945 | 1 | `public double most2()` _(in BuildCard.Group)_ |  |
| 946 | 1 | `public double least2()` _(in BuildCard.Group)_ |  |
| 948 | 9 | `private double extreme(boolean first, boolean most)` _(in BuildCard.Group)_ |  |
| 959 | 1 | `public double share1(Figures f)` _(in BuildCard.Group)_ | How much of the track a card's first bar fills: its figure over the group's largest; full for an infinite one, none for one with none. |
| 960 | 1 | `public double share2(Figures f)` _(in BuildCard.Group)_ |  |
| 962 | 5 | `private static double share(double v, double most)` _(in BuildCard.Group)_ |  |
| 969 | 1 | `public boolean best1(Figures f)` _(in BuildCard.Group)_ | The tag on bar 1: the strict best of two or more. |
| 970 | 1 | `public boolean best2(Figures f)` _(in BuildCard.Group)_ |  |
| 972 | 3 | `private boolean best(double v, double least, double most)` _(in BuildCard.Group)_ |  |
| 985 | 20 | `public static List<Group> groups(Game game, String category, BuildAdvice.Measure m)` | A page's groups. |
| 1007 | 5 | `private static Group measureGroup(Game game, List<BuildingsTemplate> all, BuildAdvice.Measure on)` | A city category's buildings that serve a measure, as its group. |
| 1014 | 21 | `private static List<Group> noRing(Game game, List<BuildingsTemplate> all)` | ...and Infrastructure's that serve none: the ports and the reserve (FR4), the city's alone, measured in berths and in tank room, and its long bridges (ET6). |
| 1037 | 6 | `public static Map<BuildAdvice.Measure, Group> cityGroups(Game game, BuildAdvice.Category c)` | A city category's groups at once (UX7), one a measure, in the order of its rings: what its page lays out, each kind figured once. |
| 1045 | 3 | `public static List<Group> ringless(Game game, BuildAdvice.Category c)` | ...and its groups in no ring: Infrastructure's Ports, Reserve and Bridges; none on the others. |
| 1055 | 17 | **type** `public record Supply(double used, double made, Good good)` | What the city used this month of what a group makes, and what is made of it here (UX7): the group's supply line and its bar. |
| 1058 | 1 | `public double share()` _(in BuildCard.Supply)_ | The share of what was used that is made here, 0 to 1; 1 with nothing used. |
| 1067 | 1 | `public boolean isShort()` _(in BuildCard.Supply)_ | Whether the city used more than is made here, by half a unit and by a twentieth of a percent of what it used. |
| 1070 | 1 | `public double lack()` _(in BuildCard.Supply)_ | The share of what was used that is not made here; 0 where it is not short. |
| 1074 | 16 | `public static Supply supply(Game game, Group group)` | A group's supply (Supply); null where it has none. |
| 1100 | 17 | `public static boolean needed(Game game, Figures f, Group group, int level, Supply supply, List<CityNeeds.Need> all)` | Whether the city is short of what a kind makes (UX7's "Needed now"): a city building by its ring's verdict (near its line or past it); a maker by its own good's supply; a home by the doors its households lack, a branc... |
| 1119 | 4 | `public static boolean staffed(Figures f)` | Whether the city can staff one, with the arrivals the owner's own gate counts: a kind with no posts, a city building whose posts all fill at today's rates, and a market one whose staffing is whole. |
| 1131 | 1 | `public static boolean loses(BuildingsTemplate t, Investors inv)` | Whether its owner would lose on it: the investors' estimate nothing or less, the LOSS gate's own test, whatever gate it fails before that - of a kind its owner weighs by that estimate. |
| 1138 | 3 | `public static boolean buysByEstimate(BuildingsTemplate t, Investors inv)` | Whether the investors' estimate is what its owner buys a kind by (REV-UX7A): not a research lab, whose income is a find's prize (Game.considerLabs()), nor a tank farm, whose is the crude it takes off a full port (Refi... |
| 1149 | 12 | `public static int bestThatPays(Group group, boolean[] losing)` | The most per dollar of those that pay (UX7; ★ on Build): the least of the group's first bar among the kinds whose owner would not lose on them, where the group has another to compare with - the one that pays, or stric... |
| 1163 | 6 | `public static Supply supplyOf(Game game, Figures f)` | A maker's own good, as its group's supply reads the group's (UX7): what the city used of it and what its owner's plants make; null for a kind that makes no traded good of its own. |
| 1171 | 3 | **type** `public record OnSite(long citys, long markets)` | What is on site of a kind by who ordered it (UX7): the city's and the market's. |
| 1172 | 1 | `public long all()` _(in BuildCard.OnSite)_ |  |
| 1179 | 16 | `public static OnSite onSite(Game game, BuildingsTemplate t)` | What is on site of a kind, told apart by who pays: the units of the city's contracts on it against everyone's, the rest the market's. |
| 1197 | 36 | `static Note note(Game game, List<Figures> cards)` | The note under a market group's heading (see NoteKind). |
| 1242 | 7 | `public static Note noteOf(Game game, Sector sector)` | The note of the group a sector's own buildings are compared under on Build (0.7.30): the Sectors screen's flow reads a seller-priced good's capacity off it - the shops' coverage, the counters', the kitchens' seats, th... |
| 1251 | 3 | `static double counted(Game game, Sector sector, double flow)` | A month's flow the save does not carry, or NaN while no month has run since the load (Game.hasMonthRun(); until 0.7.102, while the sector had no word for the month - the word is saved since). |

### THE INVESTORS' LINE (market cards) (lines 1255-1571)

| line | len | member | says |
|---:|---:|---|---|
| 1291 | 5 | `public static String slot(BuildingsTemplate t)` | Where Game files a building's word: the branch under "Bank" (Game.consider()'s label), every other under its sector. |
| 1301 | 1 | **type** `public enum GateKind` | The first gate a building fails for investors now: INTEREST is consider()'s brake on its whole cost (0.7.122), and the last, LENDER, a landlord's home's in its place - the mortgage lender's test (I13-L). |
| 1304 | 3 | `public static String depositWord(Resource r)` | The resource a deposit refusal names (0.7.62): "iron" for an Iron Mine (and for none), "oil" for an Oil Well. |
| 1325 | 3 | `public static String siteCountWord(BuildingsTemplate t)` | The word a building's site count carries (0.7.103): " dry" for a land Oil Well, whose count is the dry sites alone; "" for any other. |
| 1330 | 3 | `static String depositWordFor(BuildingsTemplate t, Resource r)` | A DEPOSIT gate's word: depositWord(), or DRY_OIL for a land Oil Well (0.7.103). |
| 1335 | 5 | `public static boolean unfed(Game game, BuildingsTemplate t)` | Whether a building is a refinery's conversion unit with no crude unit standing to feed it (0.7.103): its estimate is a loss only for want of a stream. |
| 1348 | 8 | `static Gate landGate(LandManager ground, BuildingsTemplate t, double free)` | The LAND gate (0.7.109, batch Z2): the ground one needs against the ground its sector may build on (LandManager.freeFor(): free for anyone, and its zone's), and in `why` what the other sectors' zones hold (BusinessInv... |
| 1358 | 3 | `static Gate lossGate(Game game, BuildingsTemplate t, double estimate)` | The LOSS gate: what it would lose, worded NO_FEED for a conversion unit nothing feeds (0.7.103). |
| 1363 | 3 | `static boolean asksInterest(Game game, BuildingsTemplate t, Sector owner)` | Whether investors ask a building the INTEREST gate (0.7.122): every order but a landlord's home, which the mortgage lender's test decides (lenderGate()). |
| 1379 | 3 | `static Gate interestGate(Game game, BuildingsTemplate t, Sector owner, double estimate)` | The INTEREST gate (0.7.122, batch C1): consider()'s test of an order of one, asked through the model's door - Game.interestTest(), whose answer is carriesItsWholeCost()'s - with its figures {what one would earn a mont... |
| 1383 | 8 | `private static Gate interestGate(Game game, BusinessInvestment.OpeningOrder order, Sector owner, double estimate)` |  |
| 1400 | 6 | `static Gate lenderGate(Game game, BuildingsTemplate t, Sector owner, double estimate, HousingMarket.Forecast homes)` | The LENDER gate (I13-L): a landlord's home is not asked the INTEREST gate, the mortgage lender's test decides it (Game.considerOnMortgage(), THE LANDLORDS' MORTGAGES), and the card asks that, through the model's own d... |
| 1408 | 4 | `static String banWords(Game game, Sector owner)` | What an INTEREST gate says under a borrowing ban, in consider()'s words: "borrowing ban, 7 more months - it would need credit". |
| 1429 | 11 | **type** `public record Gate(GateKind kind, double a, double b, JobType licence, String why, Game.InterestTest test, ...` | One gate: DEPOSIT {deposits the city owns, mines committed} with the resource's word in `why` (depositWord(); DRY_OIL for a land Oil Well since 0.7.103); LICENCE {licences one needs, spare licences} with the licence; ... |
| 1433 | 3 | `public Gate(GateKind kind, double a, double b, JobType licence, String why, Game.InterestTest test)` _(in BuildCard.Gate)_ | INTEREST: the model's test. |
| 1438 | 1 | `public Gate(GateKind kind, double a, double b, JobType licence, String why)` _(in BuildCard.Gate)_ | Every gate but INTEREST and LENDER: no test of its own. |
| 1456 | 14 | **type** `public record Investors(String building, String slot, Sector owner, boolean theirs, boolean yoursToo, long ...` | The investors' line's figures. |
| 1460 | 1 | `public boolean showOwn()` _(in BuildCard.Investors)_ | "this one:" is said when there is a gate, no investor is already building it, and the word does not already name it. |
| 1468 | 1 | `public boolean showPlanned()` _(in BuildCard.Investors)_ | ...and for a materials building the planner's gate is said in its place (0.7.142): the first its sector asks, in SpreadPlanner's words, on the same terms - when it fails one, no investor is building it and the word do... |
| 1472 | 1 | **type** `private record Site(long onSite, boolean theirs, boolean yoursToo)` | A building's site as its investors' line says it (KT2): what is on it for anyone's order, whether investors have an order with value left on it, and the city as well. |
| 1474 | 12 | `private static Site site(Game game, BuildingsTemplate t)` |  |
| 1500 | 3 | `public static HousingMarket.Forecast homes(Game game, Sector sector)` | The housing forecast a sector's homes are weighed on in one draw (RealEstate.forecast()), built at this call; null for a sector that lets none. |
| 1505 | 7 | `public static HousingMarket.Forecast homes(Game game, List<Group> groups)` | ...for the cards a page is about to draw: null when no landlord's home is among them. |
| 1514 | 5 | `private static double estimate(Game game, NewUnit nu, Sector owner, HousingMarket.Forecast homes)` | What investors reckon one would make its owner a month: a landlord's home's on the forecast in hand, when there is one. |
| 1520 | 3 | `public static Investors investors(Game game, BuildingsTemplate t)` |  |
| 1525 | 13 | `public static Investors investors(Game game, BuildingsTemplate t, HousingMarket.Forecast inHand)` | ...on the housing forecast in hand (homes()), which a landlord's home is weighed on and no other building reads: one of its own with none given. |
| 1540 | 3 | `static Gate gate(Game game, BuildingsTemplate t, Sector owner, double estimate)` | The first gate investors would stop this building at now, in buildStack()'s order and then the planners': null when it passes them all. |
| 1545 | 26 | `static Gate gate(Game game, NewUnit nu, Sector owner, double estimate, HousingMarket.Forecast homes)` | ...for one new building already resolved (QN1): its own licensed posts and staffing; on the housing forecast its estimate was read on (KT3). |

### EVERY GATE (0.7.75, the sector statements' R4) (lines 1572-1702)

| line | len | member | says |
|---:|---:|---|---|
| 1592 | 1 | **type** `public enum Mark` | A gate's answer for one building: it passes, it fails, or it is not a gate this building has. |
| 1595 | 1 | **type** `public record GateMark(GateKind kind, Mark mark, Gate failure)` | One gate's answer: its kind (LOSS is "it pays", INTEREST "it carries its interest on its whole cost"), the mark, and gate()'s figures when it fails. |
| 1610 | 22 | **type** `public record Appraisal(BuildingsTemplate template, Sector owner, List<GateMark> gates, double estimate, do...` | One building at every gate (R4). |
| 1614 | 4 | `public Gate first()` _(in BuildCard.Appraisal)_ | The first gate it fails - gate()'s answer - or null when it passes them all. |
| 1620 | 5 | `public List<GateMark> failures()` _(in BuildCard.Appraisal)_ | Every gate it fails, in order. |
| 1627 | 4 | `public Mark at(GateKind kind)` _(in BuildCard.Appraisal)_ | Its mark at one gate. |
| 1634 | 3 | `public static Appraisal appraise(Game game, BuildingsTemplate t)` | Every gate investors would ask this building at now, and what one would earn, cost and be paid for with. |
| 1639 | 52 | `static Appraisal appraise(Game game, BuildingsTemplate t, HousingMarket.Forecast inHand)` | ...on the housing forecast in hand (homes()), or on one of its own with none given. |
| 1693 | 9 | `public static List<Appraisal> appraiseAll(Game game, Sector sector)` | Every market building one sector owns, appraised at every gate, in the catalogue's order: the investor report's (R4). |

### THE MATERIALS' CARDS (0.7.142, batch I13; docs/studies/spec-materials.md (lines 1703-2119)

| line | len | member | says |
|---:|---:|---|---|
| 1742 | 5 | `public static boolean materials(Game game, BuildingsTemplate t)` | Whether a building is one of the nine materials industries' (0.7.142): its owner a ProcessingSector or an ExtractionSector. |
| 1763 | 6 | **type** `public record Stands(Resource resource, Deposit.FieldType type, int sites, long owned, long committed, doub...` | Where a building on a typed resource's sites stands (0.7.142): its resource and the type of field it needs (null for ANY - a quarry), the sites one takes, the city's sites of its type and those spoken for (Game.sitesF... |
| 1767 | 1 | `public boolean anyType()` _(in BuildCard.Stands)_ | Whether it stands on its resource's fields of either type (a Quarry, a Large Quarry). |
| 1771 | 17 | `public static Stands stands(Game game, BuildingsTemplate t)` | ...for a building on a typed resource's sites (iron, coal, copper, stone); null for any other. |
| 1794 | 1 | **type** `public record Hydro(long free, long slots, int sites, double widthM, double headM)` | Where a Hydro Station stands (HY1): the slots free of the stations the city's linked hydro sites hold in all (Game.hydroSlotsFree(), hydroSlots()), how many sites that is, and the best linked site's river width and he... |
| 1802 | 1 | **type** `public record Bridge(BridgeSurvey.Result survey, String farName, Game.BridgeSpan span, double landings)` | Where a long bridge would go (ET6): the crossing the model surveyed toward the landmass the card picked (Game.bridgeSurvey()), the far landmass's name as the card says it, one bridge's span (Game.bridgeSpan(): its dol... |
| 1805 | 8 | `public static Bridge bridge(Game game, BuildingsTemplate t)` | ...for a bridge; null for any other building and for a game with no city. |
| 1815 | 7 | `public static Hydro hydro(Game game, BuildingsTemplate t)` | ...for a hydro station; null for any other building. |
| 1836 | 9 | **type** `public record Weighed(double earns, double cost, double vans, double fleet, double hurdle, ham.citybuilders...` | A materials building weighed by the rule its sector orders by (0.7.142): what one more would earn a month at the city's values, its freight in it (FR2: its vans' wear and diesel and its bulk's city legs at Haulage's q... |
| 1840 | 1 | `public double score()` _(in BuildCard.Weighed)_ | What it earns a month on its whole cost; 0 with no cost (SpreadPlanner.Candidate.score()). |
| 1843 | 1 | `public boolean passes()` _(in BuildCard.Weighed)_ | Whether it passes every gate its sector asks. |
| 1860 | 3 | `public static Weighed weighed(Game game, BuildingsTemplate t)` | ...a works by its sector's own appraisal (ProcessingSector.appraise(): the candidate the plan weighs, to the bit); a mine, a crew or a washing plant as its sector's plan weighs one - ExtractionSector .estimatedMonthly... |
| 1865 | 32 | `public static Weighed weighed(Game game, NewUnit nu)` | ...for one new building already resolved (QN1): the earnings, vans and crew's cut of its own recipe. |
| 1906 | 1 | **type** `public record Power(double gen, double draw, double bought, double sold, double soldValue)` | A works' own power (0.7.142): the kW it makes (BuildingsTemplate .getGen()), its draw, what it buys past what it makes and what it sells the grid past its draw (powerBought(), powerSold()), and what that sells for a m... |
| 1908 | 3 | `public static Power power(Game game, BuildingsTemplate t)` |  |
| 1913 | 6 | `public static Power power(Game game, NewUnit nu)` | ...for one new building already resolved (QN1): the power of its own recipe. |
| 1932 | 1 | **type** `public record OldMetalBought(Good metal, double intake, double price, double arisen, double standingTake, d...` | The city's old metal a yard buys (0.7.142; OldMetal, the spec's 2.9): the metal (STEEL for a Scrap Yard, COPPER for a Scrap Copper Refinery), what one takes a month at nameplate (BuildingsTemplate .oldMetal()), what i... |
| 1934 | 20 | `public static OldMetalBought oldMetal(Game game, BuildingsTemplate t)` |  |
| 1956 | 1 | **type** `public record Buyer(Sector sector, double takes)` | One sector here that buys a good (0.7.142): what its standing buildings take of it a month at nameplate (Sector.getInputAtCapacity()) - none while none stands. |
| 1967 | 12 | `public static List<Buyer> buyers(Game game, Good g)` | Every sector here whose catalogue holds a building that uses `g`, in Sectors' order, with what its standing buildings take a month at nameplate (0.7.142): who could buy the good in this city. |
| 1990 | 5 | **type** `public record Outlet(Good good, double made, boolean captive, double ownTakes, List<Buyer> others)` | What one of a materials building makes of a good, and where it goes (0.7.142): its tonnes a month at nameplate (Stands.makes() for a building on sites, its row's for any other), whether its owner's own works take it f... |
| 1993 | 1 | `public boolean ships()` _(in BuildCard.Outlet)_ | Whether nothing here buys it: no other sector, and its owner does not take it first. |
| 1997 | 16 | `public static List<Outlet> outlets(Game game, BuildingsTemplate t)` | ...each good one makes, in its makes' order; empty for a building that is not a materials one. |
| 2027 | 28 | `public static List<Sector.Line> chainLines(Game game, Sector sector)` | A materials sector's chain as its Sectors page's lines (0.7.142; each of the nine industries' ownLines() ends on them): its works' own power, when any standing makes some - what they make (BuildingsTemplate .getGen())... |
| 2066 | 2 | **type** `public record CrewRule(double cuttable, double committed, double cut, double months, double monthsWith, boo...` | E, the crew rule (0.7.142; sectors.Forestry, E AND THE PLAN; spec-zoning 3 and board 3): the forest Forestry may cut (LandManager .cuttableForest()), every crew's cut a month standing and on site (Forestry.crewsCut(tr... |
| 2069 | 3 | `public static CrewRule crewRule(Game game, BuildingsTemplate t)` |  |
| 2074 | 16 | `public static CrewRule crewRule(Game game, NewUnit t)` | ...for one new crew already resolved (QN1): the cut of its own recipe. |
| 2092 | 4 | `public static CrewRule crewRule(Game game)` | ...the rule as the forest law's page says it: for the smallest crew in the catalogue (the one E refuses last); null with none. |
| 2098 | 8 | `public static BuildingsTemplate smallestCrew(Game game)` | The crew in the catalogue that cuts least a month (Forestry.cutOf()), the first on a tie; null with none. |
| 2108 | 6 | `static String eWords(CrewRule rule, BuildingsTemplate t)` | E's refusal in Forestry's plan's words (Forestry.eWords(), which BuildCardCheck 12 holds this to): the forest it may cut, and the months it would last with one more. |
| 2116 | 3 | `static String a(String name)` | "a Logging Camp", "an Iron Mine": ProcessingSector.a()'s article. |

### THE WORD'S KIND (0.7.30) (lines 2120-2211)

| line | len | member | says |
|---:|---:|---|---|
| 2152 | 1 | **type** `public enum WordKind` | What a sector's word is about. |
| 2176 | 1 | `public static WordKind wordKind(String word)` | The kind of a word on its text alone. |
| 2183 | 15 | `public static WordKind wordKind(String word, boolean building, boolean landBlocked)` | ...with what the text cannot say: whether investors have an order on site of one of the sector's buildings (`building`), and whether the month put it on Game.getLandBlockedSectors() (`landBlocked`). |
| 2200 | 11 | `static boolean says(String text, String[] phrases)` | Whether any of the phrases is in the text as whole words: no letter or digit either side of it. |

### ONE SECTOR'S INVESTORS (0.7.30) (lines 2212-2285)

| line | len | member | says |
|---:|---:|---|---|
| 2241 | 8 | **type** `public record SectorInvestors(Sector owner, String word, WordKind kind, boolean theirs, boolean yoursToo, l...` | One sector's investors, nothing weighed: what it filed, and what is on its sites. |
| 2245 | 3 | `public Investors line()` _(in BuildCard.SectorInvestors)_ | The sector's line as a build card's line is worded: its own name, its word, no gate of its own. |
| 2251 | 3 | `private static boolean investedBy(Game game, Sector sector, BuildingsTemplate t)` | Whether a building is one the sector's investors put up: a market building it owns, Retail's bank branch among them (ownerOf()). |
| 2256 | 8 | `public static List<Investors> sectorBuildings(Game game, Sector sector)` | Each market building a sector's investors put up, weighed, with its own line (investors()), in the catalogue's order: its Investors page's list. |
| 2265 | 20 | `public static SectorInvestors sectorInvestors(Game game, Sector sector)` |  |

### THE VERDICT ON AN ORDER (lines 2286-2323)

| line | len | member | says |
|---:|---:|---|---|
| 2295 | 1 | **type** `public enum VerdictKind` |  |
| 2298 | 3 | **type** `public record Verdict(VerdictKind kind, Game.BuildQuote quote, double figure, Resource site)` | The verdict, the quote it is on, and how short: sq ft of land, cash, or the months to wait - and, refused for a deposit, whose sites it needs (0.7.62; null otherwise). |
| 2299 | 1 | `public Verdict(VerdictKind kind, Game.BuildQuote quote, double figure)` _(in BuildCard.Verdict)_ |  |
| 2302 | 3 | `public static Verdict verdict(Game game, BuildingsTemplate t, long n)` |  |
| 2306 | 17 | `public static Verdict verdict(Game game, BuildingsTemplate t, Game.BuildRun order)` |  |

