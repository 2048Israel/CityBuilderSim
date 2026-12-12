# IndustryView.java - 906 lines · 64 methods · 7 constants · model

`ham/citybuildersim/IndustryView.java` - generated 2026-12-12 by CodeMap; line numbers are as of that run.

> Each materials industry's month as a picture (0.7.141, batch I11;
> docs/studies/spec-materials.md 2.13): where what it worked came from - its
> fields by type, filled to what remains, or the forest; its own works, the
> other industries, the city's old metal, the world - each kind of its
> buildings with its run, what the last one standing earns and the gate one
> more would fail, the products it made and who took them, the power its
> works made, drew and sold, and Forestry's forest: where it settles and the
> line its planting starts at. The figures, their words and their colours,
> for each of the ten industries.
> 
> WHY. The materials chains (batches I1 to I10) gave the city nine
> industries - Iron Mining, Iron & Steel, Coal Mining, Quarrying, Cement &
> Concrete, Copper Mining, Copper Refining, Forestry and Wood Products - and
> their Operations pages draw them as every business is drawn (SectorFlow):
> goods in, a ring of the rate, goods out. None of what the chains are made
> of shows there: not the fields by type and what is left in them, not the
> coke an oven hands its own furnace, not the old steel a yard buys, not why
> a works stands idle or why no second one is built, not the power a pulp
> mill sells, not where the forest settles. The refinery has had a picture
> since 0.7.95 (RefineryView, O11); this is the same for the ten, its
> figures held by a harness (IndustryViewCheck) rather than worked out in
> the screen. Since 0.7.143 (batch I12) IndustryPicture lays them out and
> ui/SectorScreen's OPERATIONS paints that, a roof per industry.
> 
> WHICH MONTH. The month the production rows were made on (Sector.Output,
> Sector.Input): what each good made, kept for its own works (captive), sold
> at home and shipped, and what each feed was bought at home and abroad -
> who sold it and who bought it off the market's own fills of the month
> (GoodsMarket.getTrades()). The rows and the fills are not saved, so after
> a load nothing of the month is counted until one runs (counted(),
> Game.hasMonthRun() - SectorFlow's rule). The ground, the forest, the old
> metal's last month, the plan's appraisals and the power are read as they
> stand.
> 
> Every figure is a model getter's or a sum of them: a unit's appraisal is
> its sector's own (ProcessingSector.appraise(), ExtractionSector.appraise()
> - the plan's gates, in SpreadPlanner's words), the last one's earnings the
> idle book's (ProcessingSector.lastEarns()), the forest's settling point
> Forestry.settlesAt()'s.
> 
> Pure: it reads the city and changes nothing; the rows are read without
> making any (Sector.outputRow(), inputRow()).

**Uses:** [Good](Good.md) (34), [Sectors](Sectors.md) (33), [Resource](Resource.md) (11), [Sector](Sector.md) (10), [Forestry](Forestry.md) (10), [RefineryView](RefineryView.md) (9), [SpreadPlanner](SpreadPlanner.md) (8), [Deposit](Deposit.md) (7), [OldMetal](OldMetal.md) (7), [Game](Game.md) (7), [Trade](Trade.md) (5), [CoalMining](CoalMining.md) (4), [BuildingsTemplate](BuildingsTemplate.md) (3), [LandManager](LandManager.md) (3), [ExtractionSector](ExtractionSector.md) (3), [BuildingManager](BuildingManager.md) (2), [Markets](Markets.md) (2), [ProcessingSector](ProcessingSector.md) (2), [CopperRefining](CopperRefining.md) (2), [HeavyIndustry](HeavyIndustry.md) (2), [Formats](Formats.md) (2), [BusinessInvestment](BusinessInvestment.md) (1), [Quarrying](Quarrying.md) (1), [GoodsMarket](GoodsMarket.md) (1)

**Used by (12):** [ChainPane](ChainPane.md), [ChainView](ChainView.md), [HousingPicture](HousingPicture.md), [IndustryPicture](IndustryPicture.md), [IndustryViewCheck](IndustryViewCheck.md), [KeptCheck](KeptCheck.md), [OilCheck](OilCheck.md), [SectorPicture](SectorPicture.md), [SectorPictureCheck](SectorPictureCheck.md), [SectorScreen](SectorScreen.md), [SectorView](SectorView.md), [SubstationCheck](SubstationCheck.md)

## Sections

| line | section |
|---:|---|
| 67 | THE FIGURES |
| 421 | · · the sources: the ground, the forest, the old metal |
| 446 | · · the units |
| 473 | · · the feeds |
| 488 | · · the products |
| 531 | · the forest |
| 547 | · the old metal |
| 576 | · a unit's share of its run |
| 603 | · who sold a feed, who bought a product |
| 638 | THE COLOURS (on the card's raised ground, RefineryView.GROUND) |
| 726 | THE WORDS |

## Enum constants

| line | constant | says |
|---:|---|---|
| 86 | `IndustryView.Roof.PIT` |  |
| 86 | `IndustryView.Roof.CAMP` |  |
| 86 | `IndustryView.Roof.FURNACE` |  |
| 86 | `IndustryView.Roof.KILN` |  |
| 86 | `IndustryView.Roof.MILL` |  |
| 86 | `IndustryView.Roof.SHOP` |  |
| 86 | `IndustryView.Roof.KITCHEN` |  |
| 86 | `IndustryView.Roof.OFFICE` |  |
| 86 | `IndustryView.Roof.SITE` |  |
| 86 | `IndustryView.Roof.DEPOT` |  |
| 114 | `IndustryView.Origin.FIELDS` | Its own ground: a field's ore, coal, stone or copper, the forest's wood. |
| 116 | `IndustryView.Origin.CAPTIVE` | Its own works: a good it makes and uses, to its own need first (Sector, CAPTIVE USE). |
| 118 | `IndustryView.Origin.HOME` | Bought, or sold, in the city: another industry, the households, the city. |
| 120 | `IndustryView.Origin.OLD_METAL` | The city's old steel or old copper (OldMetal), which is not a good. |
| 122 | `IndustryView.Origin.CARRIED` | Carried into another of its goods: the limestone no buyer took, into Quarrying's aggregate (Quarrying, THE CARRY). |
| 124 | `IndustryView.Origin.WORLD` | Landed from the world, or shipped to it. |
| 126 | `IndustryView.Origin.STORE` | Taken out of its own store this month: a feed the month's recipe used past what it bought (SectorView, UX25). |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 72 | `IndustryView.INDUSTRIES` | `List.of(Sectors.HEAVY_INDUSTRY, Sectors.MINING, Sectors.COAL_MINING, Sectors....` | The ten industries the view draws, in Sectors.KEYS' order: the nine materials industries, and Gold Mining on the end (UX25). |
| 643 | `IndustryView.POWER` | `"#ffd866"` | Power, a ribbon to or from the grid. |
| 645 | `IndustryView.CAPTIVE` | `RefineryView.UNIT_EDGE` | A part from or to the industry's own works. |
| 647 | `IndustryView.HOME` | `"#6fa8dc"` | A part bought or sold in the city. |
| 649 | `IndustryView.OLD_METAL` | `"#9a8f7e"` | The city's old metal. |
| 651 | `IndustryView.WORLD` | `RefineryView.HOT` | A part from or to the world: imported, drawn hatched (the spec's 2.13), or shipped. |
| 653 | `IndustryView.STORE` | `RefineryView.FRAME` | A part taken out of the sector's own store: the warehouse's frame (RefineryView.FRAME, the tank's and the warehouse block's), not hatched. |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 63 | 844 | **type** `public final class IndustryView` | Each materials industry's month as a picture (0.7.141, batch I11; docs/studies/spec-materials.md 2.13): where what it worked came from - its fields by type, filled to what remains, or the forest; its own works, the ot... |
| 65 | 1 | `private IndustryView()` |  |

### THE FIGURES (lines 67-530)

| line | len | member | says |
|---:|---:|---|---|
| 77 | 3 | `public static boolean covers(Sector s)` | Whether a sector is one of the ten. |
| 86 | 1 | **type** `public enum Roof` | The roof a sector's works are drawn under (the spec's 2.13: furnace, mill, kiln, pit) - and ★ the crews' camp, Forestry's: a forest has no pit. |
| 94 | 16 | `public static Roof roofOf(Sector s)` | A sector's roof, every sector of Sectors.KEYS (UX25): the mines, Oil and Gold Mining dig a pit's; Forestry and Agriculture have the crews' camp; the smelters have a furnace; the kilns a kiln; the mills, the plants and... |
| 112 | 16 | **type** `public enum Origin` | Where a part of what an industry works came from, or where a part of what it made went. |
| 141 | 9 | **type** `public record Vessel(Resource resource, Deposit.FieldType type, long sites, long worked, long onAny, double...` | A field type's ground, drawn as a vessel filled to what remains. |
| 144 | 1 | `public double filled()` _(in IndustryView.Vessel)_ | The share of the vessel still in the ground; 0 with none owned. |
| 146 | 1 | `public double taken()` _(in IndustryView.Vessel)_ | What has been taken out of it. |
| 148 | 1 | `public long taking()` _(in IndustryView.Vessel)_ | The sites its works take, on its type and on ANY. |
| 174 | 9 | **type** `public record Forest(double owned, double standing, double protectedWood, double cuttable, double cleared, ...` | Forestry's forest (the spec's 2.11; Q13). |
| 179 | 1 | `public double lastsMonths()` _(in IndustryView.Forest)_ | Months the forest the crews may cut lasts every crew's cut, on site too; infinite with no crew. |
| 181 | 1 | `public boolean pastPlantingLine()` _(in IndustryView.Forest)_ | Whether the month's cut is past the planting line. |
| 191 | 1 | **type** `public record Part(Origin origin, String party, double units)` | A part of a feed by where it came from, or of a product by where it went. |
| 206 | 2 | **type** `public record Metal(Good metal, double arose, Map<OldMetal.Source, Double> bySource, double bought, double ...` | The city's old metal an industry buys (OldMetal; the spec's 2.9): the steel Iron & Steel's yards take, the copper Copper Refining's scrap refineries take, the pool's last month. |
| 221 | 16 | **type** `public record Feed(Good good, double needed, double captive, double oldMetal, double home, double imported,...` | A good an industry's works use, by where it came from. |
| 224 | 1 | `public double received()` _(in IndustryView.Feed)_ | Everything its works received of it: their own, the old metal, bought at home and landed. |
| 226 | 1 | `public double tonnes()` _(in IndustryView.Feed)_ | ...as tonnes. |
| 228 | 8 | `public List<Part> parts()` _(in IndustryView.Feed)_ | Its parts in drawing order: its own works, the old metal, each seller in the city, the world. |
| 254 | 16 | **type** `public record Product(Good good, double made, double captive, double home, double exported, double carriedI...` | A good an industry makes, and where it went. |
| 257 | 1 | `public double intoStock()` _(in IndustryView.Product)_ | Into the warehouse this month (below nothing: out of it): made and carried in, less every way it left. |
| 259 | 1 | `public double tonnes()` _(in IndustryView.Product)_ | Made, as tonnes. |
| 261 | 8 | `public List<Part> parts()` _(in IndustryView.Product)_ | Its parts in drawing order: to its own works, each buyer in the city, carried into another of its goods, the world. |
| 288 | 30 | **type** `public record Unit(BuildingsTemplate template, long standing, long onSite, double rate, double feedShare, b...` | One kind of an industry's buildings. |
| 291 | 1 | `public double run()` _(in IndustryView.Unit)_ | The share of nameplate it ran at this month: its sector's rate times its feed's share. |
| 293 | 1 | `public double makes(Good g)` _(in IndustryView.Unit)_ | Units of a good its buildings standing make at its run. |
| 295 | 1 | `public double uses(Good g)` _(in IndustryView.Unit)_ | ...and use. |
| 297 | 6 | `public double tonnesIn()` _(in IndustryView.Unit)_ | Tonnes of goods and old metal into its buildings standing at its run. |
| 304 | 5 | `public double tonnesOut()` _(in IndustryView.Unit)_ | ...and tonnes of goods out. |
| 310 | 1 | `public double loss()` _(in IndustryView.Unit)_ | What a works' recipe loses on the way, tonnes: in less out - the slag, the gas, the water, the bark burned; NaN for a building on a site of the ground (a mine) or with no feed (a crew, a stand, a wash plant). |
| 312 | 1 | `public boolean weighed()` _(in IndustryView.Unit)_ | Whether the plan weighs one more of it. |
| 314 | 1 | `public double earnsOnCost()` _(in IndustryView.Unit)_ | What one more would earn a month on its cost (the plan's score); NaN for one it does not weigh. |
| 316 | 1 | `public SpreadPlanner.Gate gate()` _(in IndustryView.Unit)_ | The first gate one more fails; null when it passes them all, or is not weighed. |
| 329 | 4 | **type** `public record Power(double made, double drawn, double bought, double sold, double soldValue)` | The power an industry's works make, draw and trade with the grid, kW at the activity the month settled (Sector, THE POWER ITS WORKS MAKE THEMSELVES; PL1). |
| 331 | 1 | `public boolean makes()` _(in IndustryView.Power)_ | Whether its works make any power. |
| 341 | 1 | **type** `public record Lorries(double vans, double needed, double diesel)` | The lorries an industry keeps for its tonnes (Sector, THE FLEET). |
| 364 | 46 | **type** `public record View(Sector sector, Roof roof, boolean counted, double rate, long standing, long onSite, List...` | An industry's month. |
| 368 | 1 | `public boolean drawn()` _(in IndustryView.View)_ | Whether there is a month to draw: a building standing, and the month counted. |
| 370 | 4 | `public Feed feed(Good g)` _(in IndustryView.View)_ | A feed, or null for a good its works neither use nor bought. |
| 375 | 4 | `public Product product(Good g)` _(in IndustryView.View)_ | A product, or null for a good it has no plant for, made none of and holds none of. |
| 380 | 4 | `public Unit unit(int id)` _(in IndustryView.View)_ | A kind of building by its permanent id, or null. |
| 385 | 5 | `public List<Unit> built()` _(in IndustryView.View)_ | The kinds with a building standing or on site: what the picture draws as works. |
| 391 | 6 | `public Unit best()` _(in IndustryView.View)_ | Of the kinds the plan weighs, the one it would order: passing every gate and earning most on its cost (SpreadPlanner.best()); null for none. |
| 398 | 5 | `public double tonnesIn()` _(in IndustryView.View)_ | Tonnes its works received, every feed. |
| 404 | 5 | `public double tonnesMade()` _(in IndustryView.View)_ | Tonnes it made, every product. |
| 412 | 107 | `public static View of(Game game, Sector sector)` | The month of `sector` in `game` (pure); null for a sector that is not one of the ten. |
| 521 | 9 | `public static List<View> all(Game game)` | All ten, in INDUSTRIES' order (pure). |

### the forest (lines 531-546)

| line | len | member | says |
|---:|---:|---|---|
| 534 | 12 | `static Forest forest(Game game, Forestry fo)` | Forestry's forest, every figure its own or the land's read (pure). |

### the old metal (lines 547-575)

| line | len | member | says |
|---:|---:|---|---|
| 550 | 25 | `static Metal metal(Game game, Sector sector)` | The old metal Iron & Steel's yards or Copper Refining's scrap refineries buy, its pool's last month; null for any other industry. |

### a unit's share of its run (lines 576-602)

| line | len | member | says |
|---:|---:|---|---|
| 585 | 17 | `static double feedShare(Game game, Sector sector, BuildingsTemplate t, double rate, boolean workedOut, CoalMining.Flow wash, bo...` | The share of its sector's rate a kind ran at for its feed or its ground (pure): a Scrap Yard's, the old steel the yards bought over what they would take at the rate; a crew's, the forest's cut over the crews' ask; a w... |

### who sold a feed, who bought a product (lines 603-637)

| line | len | member | says |
|---:|---:|---|---|
| 612 | 17 | `static List<Part> parties(Markets markets, Good g, String key, boolean sold)` | The month's fills of `g` in the city with `key` on one side, by the party on the other, in Sectors.KEYS' order and then the households and the city (pure): `sold` its sales to buyers here, else its purchases from sell... |
| 631 | 6 | `private static int rank(String party)` | A party's place: a sector by Sectors.KEYS, then the households, the city, anyone else. |

### THE COLOURS (on the card's raised ground, RefineryView.GROUND) (lines 638-725)

| line | len | member | says |
|---:|---:|---|---|
| 656 | 33 | `public static String colour(Good g)` | A good's colour: each chain's in its own family - iron's rust and greys, coal's blacks, stone's sands, copper's coppers and the acid's yellow, wood's browns and the paper's white; the oil products the refinery's. |
| 691 | 11 | `public static String colour(Origin o)` | A part's colour by where it came from or went. |
| 704 | 3 | `public static boolean hatched(Origin o)` | Whether a part is drawn hatched: what came from the world (the spec's 2.13, "imports hatched"). |
| 709 | 16 | `public static String colour(Resource r, Deposit.FieldType type)` | A field type's colour, its vessel's fill: the ore's own (hematite red, magnetite black), the coals', the stones', the coppers'; the forest's green. |

### THE WORDS (lines 726-906)

| line | len | member | says |
|---:|---:|---|---|
| 731 | 4 | `public static String figure(Good g, double units)` | A good's quantity in its own unit, short, for a band or a cell: "1,234 t", "830k m³", "2.00M L". |
| 737 | 4 | `public static String unitsWords(Good g, double units)` | ...and whole: "8,306 t", "1,640 m³", "60,000 L". |
| 743 | 5 | `public static String unitOf(Good g)` | A good's unit, short: "t", "m³", "L", gold's "oz". |
| 750 | 4 | `public static String groundWords(Resource r, double amount)` | A resource's quantity in the ground, short: "12.3M t", "830k m³". |
| 756 | 3 | `public static String pct(double share)` | A share, whole: "87%". |
| 761 | 3 | `public static String kw(double kw)` | kW, whole: "13,500 kW". |
| 766 | 3 | `public static String money(double thousands)` | A month's money as the screens write it (Formats.sum()). |
| 771 | 5 | `public static String typeWords(Resource r, Deposit.FieldType type)` | A type in words: "Hematite", "Hard rock"; the forest "Forest". |
| 778 | 6 | `public static String vesselWords(Vessel v)` | A vessel's line: "Hematite · 3 of 5 sites worked · 12.3M t of 20.0M t left"; the forest's "Forest · 1.23M m³ of 2.34M m³ standing". |
| 786 | 11 | `public static String partWords(Part p, Game game, boolean product)` | A part's words: who it came from or went to - "its own works", "Coal Mining", "the households", "the city's old steel", "imported", "shipped". |
| 799 | 6 | `public static String partyWords(String party, Game game)` | A party in the city by name: a sector's label, "the households", "the city". |
| 807 | 3 | `public static String metalName(Metal m)` | The old metal's name: "old steel", "old copper". |
| 812 | 4 | `public static String metalWords(Metal m)` | The old metal's line: "old steel: 12,353 t arose · 10,500 t bought at $210.00 · 1,853 t to landfill". |
| 818 | 6 | `static String names(String name, long n)` | A building's name, plural for more than one: "Coke Ovens", "Quarries", "Sawmills". |
| 826 | 16 | `public static String unitWords(Unit u)` | A kind's line: "2 Coke Ovens · runs 87% · 1 on site"; a mine worked out says so; a stand its growth: "3 Woodlots · grow 500 m³ a month"; with none standing "1 Harvesting Operation on site", "no Sawmill". |
| 844 | 7 | `public static String lastWords(Unit u)` | What the last one standing earns, as the idle book counts it: "the last one earns $12.3k a month", "...loses $4.1k a month · idle 3 months"; "" for a mine or none standing. |
| 853 | 9 | `public static String gateWords(Unit u)` | One more, in the plan's words: "one more earns $1.23M a month on $123M at the city's prices, 1.00% a month" (ProcessingSector.plan()'s, the sums as a page writes them), or the first gate it fails, its refusal: "one mo... |
| 864 | 9 | `public static String gateName(SpreadPlanner.Gate g)` | A gate's name, as SpreadPlanner orders them: "its feed" (a mine's ground, a crew's forest), "the ground", "the staff", "the money". |
| 875 | 7 | `public static String powerWords(Power p)` | The works' power: "makes 8,000 kW, draws 2,200 kW · sells 5,800 kW to the grid"; with none made "draws 750 kW from the grid". |
| 884 | 13 | `public static List<String> forestWords(Forest f)` | The forest's lines, top to bottom: what stands and may be cut, the cut against the regrowth and the planting line, and where it settles with the law and without. |
| 899 | 7 | `public static String headline(View v)` | The industry's line: "Iron & Steel · 5 works at 87%", "Forestry · nothing standing"; a city just loaded "...· a month must run". |

