# SectorFlow.java - 373 lines · 22 methods · 6 constants · model

`ham/citybuildersim/SectorFlow.java` - generated 2026-12-05 by CodeMap; line numbers are as of that run.

> One business's month as a flow (0.7.30): what went in, what its plant made
> of it and what held the plant back, and what came out - each good's units
> off the month's production rows, its money off the statement, the plant's
> six throttles and the rate they multiply to.
> 
> WHY. The Sectors screen's Operations page was the factory's block of
> label-and-figure lines (Sector.plantLines()) - "Could make", "Made",
> "Idled", "Sold at home", "Exported", "Wanted", "From the city", "Imported
> instead" a good at a time - and a note that said output was cut by the
> thinnest of five ratios when it is the product of six. Jerus: "the others
> are still full of text and the design could be more intuitive and fun".
> Redrawn as inputs → the plant → outputs (the project's
> spec-sectors-0730.md, D1), and this is that picture's figures, held by a
> harness (SectorFlowCheck) rather than worked out in the screen: the money
> a row carries adds up to the income statement's lines to the cent, and the
> cascade's last step is getOperatingRate() itself.
> 
> TWO MONTHS, AND WHICH IS WHICH. The units are the production rows
> (Sector.Output, Sector.Input): the month the plants just ran, the figures
> the operations page has always shown. The money is the statement the books
> closed on (Sector.statement(), SectorBooks), the Income page's. In a city
> that is not changing fast the two agree; a row's money is not its units
> times a price. The rows are not saved, so after a load the units are NOT
> COUNTED (NaN) until a month runs - the rule BuildCard.counted() uses for
> the same flows - and the money, which is saved, is shown.
> 
> Pure: it reads the sector and the city and changes nothing; the
> production rows are read without creating any (Sector.outputRow()).

**Uses:** [Sankey](Sankey.md) (33), [Good](Good.md) (10), [Sector](Sector.md) (8), [Formats](Formats.md) (6), [BuildCard](BuildCard.md) (4), [GoodsMarket](GoodsMarket.md) (2), [Game](Game.md) (1), [Statement](Statement.md) (1), [Markets](Markets.md) (1), [Construction](Construction.md) (1), [RealEstate](RealEstate.md) (1)

**Used by (18):** [BooksBench](BooksBench.md), [BooksPanelCheck](BooksPanelCheck.md), [ChainView](ChainView.md), [ChainViewCheck](ChainViewCheck.md), [IndustryViewCheck](IndustryViewCheck.md), [InfrastructureScreen](InfrastructureScreen.md), [KeptCheck](KeptCheck.md), [MapCards](MapCards.md), [MapHooksCheck](MapHooksCheck.md), [PanelPagesCheck](PanelPagesCheck.md), [ReadPathCheck](ReadPathCheck.md), [SankeyCheck](SankeyCheck.md), [SankeyPaneSections](SankeyPaneSections.md), [SectorFlowCheck](SectorFlowCheck.md), [SectorScreen](SectorScreen.md), [SectorStatements](SectorStatements.md), [SectorsView](SectorsView.md), [SectorsViewCheck](SectorsViewCheck.md)

## Sections

| line | section |
|---:|---|
| 166 | · · what went in |
| 193 | · · what came out |
| 264 | · the flow as a Sankey (UX24) |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 100 | `SectorFlow.THROTTLES` | `{ "staffed", "power", "water", "roads", "well", "freight" }` | The six throttles in getOperatingRate()'s order, as the screen names them (the sixth, "freight", was "vans" until FR2). |
| 103 | `SectorFlow.POWER_SOLD` | `"Power sold to the grid"` | The name of the row a works's power sold to the grid is drawn on (Sector.Statement.powerSold), by which the screen knows that row (FPA1's N1). |
| 106 | `SectorFlow.POWER_SOLD_WORDS` | `"made by its own plant past its draw, sold to the grid at the tariff"` | What that row says under its money, as "billed: work, not a good" says what a work row is: the power, and who pays for it. |
| 267 | `SectorFlow.PLANT` | `"plant"` | The plant's key in the flow's Sankey. |
| 270 | `SectorFlow.SANKEY_HEADS` | `List.of("WHAT GOES IN", "THE PLANT", "WHAT COMES OUT")` | The heads over the Sankey's three columns. |
| 273 | `SectorFlow.MARGIN` | `"Sales past its inputs", SHORTFALL = "Inputs past its sales"` | The closing band's names: what the sales came to past the inputs (in, on the left), or the inputs past the sales (out, on the right). |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 39 | 335 | **type** `public final class SectorFlow` | One business's month as a flow (0.7.30): what went in, what its plant made of it and what held the plant back, and what came out - each good's units off the month's production rows, its money off the statement, the pl... |
| 57 | 9 | **type** `public record In(Good good, String name, double wanted, double fromCity, double imported, double onHand, do...` | One good or service that went in. |
| 59 | 1 | `public boolean service()` _(in SectorFlow.In)_ |  |
| 61 | 1 | `public double units()` _(in SectorFlow.In)_ | Units bought, home and abroad. |
| 62 | 1 | `public double money()` _(in SectorFlow.In)_ |  |
| 64 | 1 | `public double cityShare()` _(in SectorFlow.In)_ | The city's share of the units bought; NaN with none bought or not counted. |
| 86 | 12 | **type** `public record Out(Good good, String name, double capacity, double made, double idled, double soldHome, doub...` | One good that came out, or a part of its revenue that is not a good. |
| 89 | 1 | `public boolean work()` _(in SectorFlow.Out)_ |  |
| 90 | 1 | `public double money()` _(in SectorFlow.Out)_ |  |
| 92 | 1 | `public double intoStock()` _(in SectorFlow.Out)_ | Made and not sold or shipped this month: into the warehouse (0 when the month sold more than it made). |
| 94 | 1 | `public double fromStock()` _(in SectorFlow.Out)_ | Sold or shipped beyond what was made: out of the warehouse (0 when it made more than it sold). |
| 96 | 1 | `public boolean underwater()` _(in SectorFlow.Out)_ | Whether a unit costs more to make than the city pays for it. |
| 120 | 11 | **type** `public record Plant(long standing, long onSite, long posts, double workers, double[] ratios, double[] casca...` | The plant. |
| 122 | 1 | `public boolean none()` _(in SectorFlow.Plant)_ |  |
| 124 | 6 | `public int lowest()` _(in SectorFlow.Plant)_ | The throttle that cuts most: the lowest ratio, the first of equals; -1 with nothing standing. |
| 141 | 15 | **type** `public record Flow(Sector sector, List<In> inputs, List<Out> outputs, Plant plant, boolean counted, BuildCa...` | The flow. |
| 144 | 5 | `public double inputsMoney()` _(in SectorFlow.Flow)_ | The money in, goods and services: the statement's inputs line. |
| 150 | 5 | `public double revenueMoney()` _(in SectorFlow.Flow)_ | The money out, goods and work: the statement's revenue line. |
| 157 | 1 | `private SectorFlow()` |  |
| 159 | 82 | `public static Flow of(Game game, Sector sector)` |  |
| 243 | 20 | `public static Plant plant(Sector sector)` | The plant alone (the Sectors list's cards and every page's RUNNING AT). |

### the flow as a Sankey (UX24) (lines 264-373)

| line | len | member | says |
|---:|---:|---|---|
| 283 | 30 | `public static Sankey sankey(Flow f)` | The flow in money as a Sankey (UX24, docs/queue/UX24.md 4): each input by good or service, its moneyHome a band and its moneyAbroad an ABROAD band, into THE PLANT; each output by good or work out of it the same way; a... |
| 315 | 11 | `private static void signed(Sankey.Builder b, Sankey.Node node, Sankey.Node back, double money, Sankey.Kind kind, boolean input)` | One figure of a row put where its sign sends it: an input's into the plant from its node (or out to its "back" node when negative), an output's the other way. |
| 328 | 9 | `static String inNote(In i, boolean counted)` | An input's units, as its node says them under the pointer. |
| 339 | 10 | `static String outNote(Out o, boolean counted)` | An output's units, as its node says them under the pointer. |
| 351 | 6 | `static String plantNote(Plant p)` | The plant's rate and the throttle that cuts most, as its node says them under the pointer. |
| 364 | 9 | `static double capacityNote(BuildCard.Note note, Good g)` | What a good the seller prices can serve, off the Build group's note: the shops' coverage for groceries, the counters' for a counter's trade, the kitchens' seats for meals; NaN for any other (homes are counted in doors... |

