# SectorView.java - 919 lines · 44 methods · 5 constants · model

`ham/citybuildersim/SectorView.java` - generated 2026-12-19 by CodeMap; line numbers are as of that run.

> One sector's month as a picture's figures, for every sector the refinery and the ten industries do not take (UX25):
> what it bought and from whom, each kind of its works with its run and the gate one more would fail, what it made
> and who took it, what it holds, the power it made and sold, and the bands that close each works and each good so that
> every picture foots. In goods for the seven that make things (tonnes, as IndustryView draws a works), in money for the
> seven whose goods are a meal and a haircut and a kilo of fish that share no unit (thousands, as the books keep them).
> 
> WHY. Until UX25 these fourteen sectors drew SectorScreen.flowCard: columns of rows with chevrons, and then (UX24) a
> money Sankey, with no works in it, no seller and no buyer, no store and no gate. Jerus, 2 December, of Iron & Steel's
> Operations: "You know i also meant this right?", then "Yes full every sector and a total as well". This is the
> steelworks' level of detail for each of them, and the figures of it: SectorPicture lays them out and The month paints
> that. The total, The chain's Picture, is UX26's and is built on these Views.
> 
> WHICH MONTH, as IndustryView says it: the production rows and the market's fills are the month just played, and they
> are not saved. After a load the goods form draws nothing and says a month must run; the money form draws the books'
> money, which is saved, with no split by seller and says so in one line (View.notice()).
> 
> THE CLOSING BANDS. Each works takes goods in and makes goods out, and what a recipe gains or loses is a band of its own
> (RECIPE: the water in a Bottling Plant's 60 t made from 8 t). Each good is closed with its store: a draw from it
> where the recipe at the run took more than the month bought (a STORE part of the feed), "Into the store" where less,
> a sale out of last month's store or a good made into it (STORE); the lorries' diesel and the vans bought for the fleet,
> which no recipe uses (FLEET); and the recipe at the run against what the books made (IDLE, 0 on every city probed, kept
> so that a gap shows). In the money form the one band is the added value, revenue less inputs (ADDED), split in the
> income statement's own rows (View.added()). foot() adds it all up again and is empty for every picture drawn.
> 
> THE BOOKS AND THE RECORD DISAGREE and this does not mend it: booksGap() is the books' sales less the trade record's,
> by good (Food Processing's sales are $477.0M in the record against $438.8M of revenue; SalesFoot is the bridge).
> 
> Pure: it reads the city and changes nothing; the rows are read without making any (Sector.inputRow(), outputRow()).

**Uses:** [Good](Good.md) (58), [Sector](Sector.md) (14), [SectorFlow](SectorFlow.md) (12), [Sectors](Sectors.md) (10), [IndustryView](IndustryView.md) (10), [SectorStatements](SectorStatements.md) (10), [Game](Game.md) (6), [BuildingsTemplate](BuildingsTemplate.md) (4), [Trade](Trade.md) (4), [RefineryView](RefineryView.md) (4), [BuildCard](BuildCard.md) (3), [Markets](Markets.md) (3), [Haulage](Haulage.md) (3), [FreightView](FreightView.md) (3), [PortDivision](PortDivision.md) (3), [SectorBooks](SectorBooks.md) (2), [Consumption](Consumption.md) (2), [Sankey](Sankey.md) (1), [BuildingManager](BuildingManager.md) (1), [HousingMarket](HousingMarket.md) (1), [GoodsMarket](GoodsMarket.md) (1), [Freight](Freight.md) (1), [BuildingsStacks](BuildingsStacks.md) (1)

**Used by (10):** [BooksBench](BooksBench.md), [ChainPane](ChainPane.md), [ChainPaneCheck](ChainPaneCheck.md), [ChainView](ChainView.md), [KeptCheck](KeptCheck.md), [MapBench](MapBench.md), [ReformFlowTwin](ReformFlowTwin.md), [SectorPicture](SectorPicture.md), [SectorPictureCheck](SectorPictureCheck.md), [SectorScreen](SectorScreen.md)

## Sections

| line | section |
|---:|---|
| 52 | WHO IS DRAWN HOW |
| 90 | THE RECORDS |
| 444 | THE MONTH |
| 464 | · · the works |
| 495 | · · what the recipes use and make, at the run, by good |
| 507 | · · the feeds |
| 526 | · · the products |
| 549 | · · the works' own bands |
| 576 | · · the tank, the power, the added value's rows, the record |
| 608 | · a feed |
| 666 | · a product |
| 756 | · the shares, the parts' money, the added value |
| 855 | THE WORDS |
| 878 | THE CHAIN'S STRUCTURE (UX26; additive to UX25's individual views) |

## Enum constants

| line | constant | says |
|---:|---|---|
| 75 | `SectorView.Form.GOODS` | Every good in tonnes, through Good.tonnesPerUnit(). |
| 77 | `SectorView.Form.MONEY` | Every figure in thousands of the city's money, as the books keep them. |
| 187 | `SectorView.Band.Kind.RECIPE` | What a recipe gains or loses on the way, tonnes: the water in a Bottling Plant's 60 t made from 8 t. |
| 189 | `SectorView.Band.Kind.STORE` | A good out of last month's store ("From the store"), or into it ("Into the store"). |
| 191 | `SectorView.Band.Kind.ADDED` | The money form's value added: revenue less inputs. |
| 193 | `SectorView.Band.Kind.FLEET` | The vans, trucks and lorries' diesel a goods maker bought for its fleet, which no recipe uses. |
| 195 | `SectorView.Band.Kind.IDLE` | The recipe at the run against what the books made: 0 on every city probed, kept so a gap shows. |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 57 | `SectorView.GOODS_MAKERS` | `List.of(Sectors.INDUSTRY, Sectors.MATERIALS, Sectors.MANUFACTURING, Sectors.A...` | The seven sectors drawn in goods, in Sectors.KEYS' order; every other sector this view covers is drawn in money, so a sector added later is drawn by money until it is named here. |
| 61 | `SectorView.UNIT` | `1` | The least that counts as a difference in goods: a unit of the good. |
| 64 | `SectorView.CENT` | `Sankey.Unit.MONEY.tolerance` | ...and in money: a cent, in the thousands the books keep. |
| 67 | `SectorView.REST` | `1e-6` | A share of a figure below which a remainder is a rounding of the sums and not a part (IndustryViewCheck's near()). |
| 70 | `SectorView.BINDS` | `1e-9` | The gate of the six that binds counts only when its ratio is under one by more than this. |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 48 | 872 | **type** `public final class SectorView` | One sector's month as a picture's figures, for every sector the refinery and the ten industries do not take (UX25): what it bought and from whom, each kind of its works with its run and the gate one more would fail, w... |
| 50 | 1 | `private SectorView()` |  |

### WHO IS DRAWN HOW (lines 52-89)

| line | len | member | says |
|---:|---:|---|---|
| 73 | 6 | **type** `public enum Form` | How a sector is drawn. |
| 81 | 3 | `public static boolean covers(Sector s)` | Whether this view draws a sector: every sector the refinery (RefineryView) and the ten industries (IndustryView.covers) do not. |
| 86 | 3 | `public static Form formOf(Sector s)` | How a sector is drawn: in goods for GOODS_MAKERS, in money for the rest. |

### THE RECORDS (lines 90-443)

| line | len | member | says |
|---:|---:|---|---|
| 106 | 13 | **type** `public record Feed(Good good, String name, double needed, List<Part> parts, double money, double moneyAbroad)` | A good or a service a sector took in, split by where it came from. |
| 108 | 5 | `public double units()` _(in SectorView.Feed)_ | Everything its parts hold, units: a service's is its money. |
| 115 | 3 | `public double moneyOf(Part p)` _(in SectorView.Feed)_ | A part's money: the home parts share the money bought at home by their units, the world's takes what was landed, its own works' and its store's none. |
| 135 | 7 | **type** `public record Works(BuildingsTemplate template, long standing, long onSite, double run, Map<Good, Double> u...` | One kind of a sector's works. |
| 138 | 1 | `public String name()` _(in SectorView.Works)_ | Its kind's name: the building's, or the sector's for the block with no template. |
| 140 | 1 | `public boolean built()` _(in SectorView.Works)_ | Whether a building of the kind stands or is on site: what the picture draws as a block. |
| 157 | 14 | **type** `public record Product(Good good, String name, double made, double fromStore, double intoStore, List<Part> t...` | A good or a service a sector made or sold, and who took it. |
| 160 | 5 | `public double units()` _(in SectorView.Product)_ | Everything its takers took, units: a service's is its money. |
| 167 | 3 | `public double moneyOf(Part p)` _(in SectorView.Product)_ | A taker's money, as Feed.moneyOf() shares it. |
| 182 | 16 | **type** `public record Band(String label, double amount, Band.Kind kind, boolean in, Good good, Works works)` | A closing band: what makes a works or a good foot. |
| 185 | 12 | **type** `public enum Kind` _(in SectorView.Band)_ | What a closing band is. |
| 206 | 1 | **type** `public record Held(Good good, double units, double money)` | A good the sector holds at the month's end. |
| 209 | 8 | **type** `public record Tank(List<Held> held)` | What the sector holds at the month's end, drawn under its roof. |
| 211 | 5 | `public double money()` _(in SectorView.Tank)_ | Its money, thousands. |
| 225 | 1 | **type** `public record Added(String id, String label, double amount)` | One row of the income statement the added value splits into (SectorStatements.income()). |
| 248 | 195 | **type** `public record View(Sector sector, Form form, String unit, boolean counted, double rate, long standing, long...` | A sector's month. |
| 252 | 1 | `public double cent()` _(in SectorView.View)_ |  |
| 255 | 5 | `public boolean drawn()` _(in SectorView.View)_ | Whether there is a picture: a building standing (or the one block of a sector with no template), and in goods the month counted. |
| 262 | 4 | `public String notice()` _(in SectorView.View)_ | The one line after a load in the money form: who sold and who bought shows once a month has run; else null. |
| 268 | 3 | `public double drawn(Good g, double units)` _(in SectorView.View)_ | A good in the picture's measure: tonnes in goods, through Good.tonnesPerUnit() (0 where it has none); 0 in money. |
| 273 | 3 | `public double feedDrawn(Feed f, Part p)` _(in SectorView.View)_ | A feed's part in the picture's measure: tonnes in goods (0 for a service), the part's money in money. |
| 278 | 3 | `public double takerDrawn(Product pr, Part p)` _(in SectorView.View)_ | A taker's part in the picture's measure. |
| 283 | 5 | `public double share(Works w)` _(in SectorView.View)_ | A kind's share of the sector's money: each good's money shared among the kinds that make it by their makes at the run, by standing where nothing it makes was sold; the shares sum to 1. |
| 290 | 6 | `public double worksIn(Works w)` _(in SectorView.View)_ | What goes into a kind: goods, the tonnes of its recipe at the run; money, its share of the inputs. |
| 298 | 6 | `public double worksOut(Works w)` _(in SectorView.View)_ | What comes out of a kind: goods, the tonnes its recipe makes at the run; money, its share of the revenue. |
| 306 | 5 | `public List<Band> bandsOf(Works w)` _(in SectorView.View)_ | The closing bands of a kind. |
| 313 | 5 | `public List<Band> bandsOf(Good g)` _(in SectorView.View)_ | ...and of a good. |
| 320 | 5 | `public double inputsMoney()` _(in SectorView.View)_ | The money in, goods and services: the Flow's inputsMoney(), thousands. |
| 327 | 5 | `public double revenueMoney()` _(in SectorView.View)_ | The money out, goods and work: the Flow's revenueMoney(), thousands. |
| 334 | 3 | `public double addedMoney()` _(in SectorView.View)_ | What the sector added: revenue less inputs, thousands. |
| 339 | 4 | `public Feed feed(Good g)` _(in SectorView.View)_ | A feed, or null for a good it neither used nor bought. |
| 345 | 4 | `public Product product(Good g)` _(in SectorView.View)_ | A product, or null for a good it made and sold none of. |
| 354 | 14 | `public Map<Good, Double> booksGap()` _(in SectorView.View)_ | The books' sales less the trade record's, by good, thousands: where they disagree by more than a cent. |
| 373 | 69 | `public List<String> foot()` _(in SectorView.View)_ | Every works and every good whose ins and outs differ by more than the tolerance (a cent for money, a unit for units), each in words; empty for every picture drawn. |

### THE MONTH (lines 444-607)

| line | len | member | says |
|---:|---:|---|---|
| 449 | 147 | `public static View of(Game game, Sector sector)` | The month of `sector` in `game` (pure); null for a sector this view does not cover. |
| 598 | 9 | `public static List<View> all(Game game)` | Every covered sector, in Sectors.KEYS' order (pure). |

### a feed (lines 608-665)

| line | len | member | says |
|---:|---:|---|---|
| 611 | 6 | `private static Feed serviceFeed(SectorFlow.In in)` | A service taken in: one part, whose units are its money; Freight's own bill (Haulage, Rail freight, Port handling) comes from Freight. |
| 624 | 41 | `private static Feed goodFeed(Sector sector, Markets markets, Good g, SectorFlow.In in, boolean counted, boolean goods, double r...` | A good taken in. |

### a product (lines 666-755)

| line | len | member | says |
|---:|---:|---|---|
| 673 | 27 | `private static Product workProduct(Game game, Sector sector, SectorFlow.Out o, double cent)` | Work billed, sold abroad or power sold: one row with no good, each its own taker. |
| 702 | 6 | `private static String billedAs(String revenueName)` | The input line a bill of Freight's is raised under on a shipper's rows (Haulage.BILLED_AS, FreightView.RAIL_BILLED_AS, PortDivision.BILLED_AS), by the name Freight.nameOtherRevenue() gives it; null for any other row. |
| 715 | 40 | `private static Product goodProduct(Sector sector, Markets markets, Good g, SectorFlow.Out o, boolean counted, boolean goods, do...` | A good made or sold. |

### the shares, the parts' money, the added value (lines 756-854)

| line | len | member | says |
|---:|---:|---|---|
| 759 | 12 | `private static double partMoney(List<Part> parts, Part p, double money, double abroad)` | A part's money: the home parts share what was bought or sold at home by their units (the only one, all of it), the world's part takes what crossed the border, the rest none. |
| 778 | 23 | `private static double[] shares(List<Works> works, List<Product> products)` | Each kind's share of the sector's money: each good's money shared among the kinds that make it by their makes at the run, so a kind gets what it made of what sold; by standing where nothing it makes was sold; they sum... |
| 808 | 24 | `private static List<Added> addedRows(Game game, Sector sector)` | The added value's rows, as the income statement has them (SectorStatements.income(), the rows by id): the sales tax, every line strictly between the inputs and the profit, each negated so that a cost is positive, and ... |
| 834 | 10 | `private static Set<Good> basketGoods(Game game)` | The goods the household basket buys: consumption.json's items, each by Good.byName() as CityBasket.perHead() reads them. |
| 846 | 3 | `private static double tonnes(Good g, double units)` | A good in tonnes, through Good.tonnesPerUnit() (a band's measure in goods). |
| 851 | 3 | `private static double n(double v)` | A figure, or nothing where it is not counted. |

### THE WORDS (lines 855-877)

| line | len | member | says |
|---:|---:|---|---|
| 860 | 11 | `public static String unitOf(Good g, double units)` | A good's own unit as a short word for a figure's label: "t", "kg", "L", "m³", "oz", and the others' nouns, plural but for one: "cars", "meals", "wagon set". |
| 873 | 4 | `public static String unitsWords(Good g, double units)` | A good's quantity in its own unit, whole, with the unit: "148 cars", "2,406 t". |

### THE CHAIN'S STRUCTURE (UX26; additive to UX25's individual views) (lines 878-919)

| line | len | member | says |
|---:|---:|---|---|
| 883 | 1 | **type** `public record Structure(List<Works> works, Tank tank)` | The works and ending tank a combined picture reads, also before a month has run. |
| 890 | 29 | `public static Structure structure(Game game, Sector sector)` | Every sector's structure, through its own View. |

