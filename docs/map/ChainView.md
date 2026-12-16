# ChainView.java - 487 lines · 43 methods · 3 constants · model

`ham/citybuildersim/ChainView.java` - generated 2026-12-16 by CodeMap; line numbers are as of that run.

> The Sectors chain as a pure model (UX21): every sector in its place in the chain from the ground to the shops, what it
> bought and what it sold in the city and abroad, and the goods the town buys abroad that a sector here would make - read
> from each sector's SectorFlow, changing nothing, keeping nothing and working out no figure the model already has.
> 
> WHY. The economy page says what the businesses make in the city and the list says how each runs, but neither says where
> the money leaves the town: how much of what the businesses buy is bought abroad, which goods those are, and whether a
> sector here makes them and what stops it, was nowhere in one place (study ux19 b, mockups 6 and 18). What is a stage,
> what is a break and which sector is its maker are decisions about the model's figures, so they live here where a
> harness (ChainViewCheck) holds them and the screen only draws them. UX26 adds the whole picture from the month's
> trade record and named work, with the structures of the individual Views. It imports nothing of the ui package.

**Uses:** [Sankey](Sankey.md) (31), [Good](Good.md) (18), [Sector](Sector.md) (15), [SectorFlow](SectorFlow.md) (14), [SectorView](SectorView.md) (14), [Formats](Formats.md) (10), [Trade](Trade.md) (9), [Game](Game.md) (8), [BuildAdvice](BuildAdvice.md) (7), [Recipe](Recipe.md) (7), [BuildCard](BuildCard.md) (6), [SectorsView](SectorsView.md) (6), [Sectors](Sectors.md) (6), [Haulage](Haulage.md) (3), [FreightView](FreightView.md) (3), [PortDivision](PortDivision.md) (3), [BuildingsTemplate](BuildingsTemplate.md) (2), [IndustryView](IndustryView.md) (2), [ExtractionSector](ExtractionSector.md) (1), [Oil](Oil.md) (1), [ProcessingSector](ProcessingSector.md) (1), [Refining](Refining.md) (1), [GoodsMarket](GoodsMarket.md) (1)

**Used by (11):** [BooksPanelCheck](BooksPanelCheck.md), [ChainPane](ChainPane.md), [ChainPaneCheck](ChainPaneCheck.md), [ChainViewCheck](ChainViewCheck.md), [KeptBench](KeptBench.md), [MapBench](MapBench.md), [MapLenses](MapLenses.md), [ReformFlowTwin](ReformFlowTwin.md), [SectorPanel](SectorPanel.md), [SectorPictureCheck](SectorPictureCheck.md), [SectorScreen](SectorScreen.md)

## Sections

| line | section |
|---:|---|
| 235 | THE WHOLE PICTURE (UX26) |

## Enum constants

| line | constant | says |
|---:|---|---|
| 37 | `ChainView.Stage.GROUND` |  |
| 37 | `ChainView.Stage.WORKS` |  |
| 37 | `ChainView.Stage.MAKERS` |  |
| 37 | `ChainView.Stage.SHOPS` |  |
| 38 | `ChainView.Stage.ABROAD` |  |
| 38 | `ChainView.Stage.BUYERS` |  |
| 248 | `ChainView.Kind.HOME` |  |
| 248 | `ChainView.Kind.IMPORT` |  |
| 248 | `ChainView.Kind.EXPORT` |  |
| 248 | `ChainView.Kind.NAMED` |  |
| 248 | `ChainView.Kind.FREIGHT` |  |
| 248 | `ChainView.Kind.UNRECORDED` |  |
| 248 | `ChainView.Kind.ADDED` |  |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 32 | `ChainView.SERVICE_CATEGORIES` | `Set.of(BuildAdvice.SHOPS, BuildAdvice.LUXURY, BuildAdvice.RESTAURANTS, BuildA...` | The Build categories whose sectors the chain draws as shops and services, by the names BuildCard.categoryOf() answers (Freight's is BuildAdvice.RAIL). |
| 112 | `ChainView.ALL_ABROAD` | `.995` | The share of a good bought abroad from which the chain says "all abroad" and not "100% abroad": the least that rounds to 100% as a whole percent. |
| 239 | `ChainView.BOUGHT` | `"bought-abroad", SOLD = "sold-abroad", BUILDING = "building-work", GRID = "gr...` |  |

## Fields (state)

| line | field | says |
|---:|---|---|
| 40 | `private final String label` |  |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 27 | 461 | **type** `public final class ChainView` | The Sectors chain as a pure model (UX21): every sector in its place in the chain from the ground to the shops, what it bought and what it sold in the city and abroad, and the goods the town buys abroad that a sector h... |
| 29 | 1 | `private ChainView()` |  |
| 36 | 13 | **type** `public enum Stage` | The chain's four stages, in the order it runs, each with the words a screen heads its line in. |
| 42 | 1 | `Stage(String label)` _(in ChainView.Stage)_ |  |
| 44 | 1 | `public String label()` _(in ChainView.Stage)_ |  |
| 47 | 1 | `public int column()` _(in ChainView.Stage)_ | The picture's column; the four business stages retain their original ordinals. |
| 51 | 1 | `public static List<Stage> businessStages()` | By stage's four business stages; the picture's two ends are not businesses. |
| 60 | 7 | `public static Stage stage(Game game, Sector s)` | The stage a sector stands in, the one rule: what lifts its good from the ground (an ExtractionSector, or a sector whose Build category is Farms) is GROUND, then a ProcessingSector is WORKS, then a sector whose Build c... |
| 69 | 6 | **type** `public record Side(double city, double abroad)` | Money in the city and money abroad, in thousands like every sum of the model's. |
| 70 | 1 | `public double total()` _(in ChainView.Side)_ |  |
| 72 | 1 | `public double abroadShare()` _(in ChainView.Side)_ | What share of the whole went abroad; NaN with a total of 0. |
| 73 | 1 | `Side plus(Side o)` _(in ChainView.Side)_ |  |
| 85 | 1 | **type** `public record Link(Sector sector, Stage stage, Side bought, Side sold, boolean standing)` | One sector's place in the chain. |
| 99 | 11 | **type** `public record Break(Good good, String name, double abroad, double total, Sector maker, BuildCard.GateKind g...` | A good the town buys abroad that a sector here makes: where the chain breaks. |
| 105 | 1 | `public double abroadShare()` _(in ChainView.Break)_ | What share of what the businesses paid for the good went abroad, 0 to 1; NaN with a total of 0. |
| 108 | 1 | `public boolean allAbroad()` _(in ChainView.Break)_ | Whether the share rounds to 100% as a whole percent, the one case the screen says "all abroad" in: abroadShare() at ALL_ABROAD or over. |
| 122 | 18 | **type** `public record Chain(List<Link> links, Side bought, Side sold, List<Break> breaks, int month, List<Node> nod...` | The chain. |
| 124 | 3 | `public Chain(List<Link> links, Side bought, Side sold, List<Break> breaks)` _(in ChainView.Chain)_ |  |
| 127 | 3 | `public Chain(List<Link> links, Side bought, Side sold, List<Break> breaks, double moneyUnit)` _(in ChainView.Chain)_ |  |
| 130 | 3 | `public Chain(int month, List<Node> nodes, List<Edge> edges, Figures figures, boolean recorded, List<Recipe> recipes)` _(in ChainView.Chain)_ |  |
| 133 | 3 | `public Chain(int month, List<Node> nodes, List<Edge> edges, Figures figures, boolean recorded, List<Recipe> recipes, double mon...` _(in ChainView.Chain)_ |  |
| 136 | 3 | `public Chain(int month, List<Node> nodes, List<Edge> edges, Figures figures, boolean recorded)` _(in ChainView.Chain)_ |  |
| 142 | 23 | `public static Chain of(Game game)` | The chain as the sectors' flows stand now. |
| 167 | 15 | `private static List<Break> breaks(Game game, Map<Good, Side> paid)` | The goods paid for abroad that a sector here makes, with their makers' gates and words, the most abroad first (a tie in the order the goods were first paid for, in the market order). |
| 188 | 12 | `private static Map<Good, Sector> makers(Game game)` | Each good a sector's own market buildings put out (the catalogue's templates, as SectorsView.bestBuilding() reads them), and the sector that makes it. |
| 202 | 5 | `public static List<Link> inStage(Chain c, Stage st)` | The chain's links in a stage, in the order they come. |
| 209 | 5 | `public static List<Sector> bare(Chain c, Stage st)` | The stage's sectors with nothing standing: the screen draws them as icons on the stage's line. |
| 220 | 5 | `public static List<String> bareReasons(Game game, Chain c, Stage st)` | Why the stage's bare sectors (bare()) stand bare: the reason of each, read as SectorsView.reasonOf(SectorsView.bestOfMonth()) says it for the list's folds, the most shared first and each once (reasons shared by as man... |
| 227 | 7 | `static List<String> mostShared(List<String> reasons)` | Each reason once (a null one skipped), the one said most often first and a tie in the order its first came. |

### THE WHOLE PICTURE (UX26) (lines 235-487)

| line | len | member | says |
|---:|---:|---|---|
| 242 | 1 | **type** `public record Block(String building, long standing, double run, boolean binds)` |  |
| 243 | 5 | **type** `public record Node(String key, String label, Stage stage, String tone, Sankey.Icon icon, List<Block> works,...` |  |
| 245 | 2 | `public Node(String key, String label, Stage stage, String tone, Sankey.Icon icon, List<Block> works, SectorView.Tank tank, Stri...` _(in ChainView.Node)_ |  |
| 248 | 1 | **type** `public enum Kind` |  |
| 249 | 6 | **type** `public record Edge(String from, String to, Good good, String name, double units, double value, Kind kind)` |  |
| 251 | 3 | `public String words()` _(in ChainView.Edge)_ | Each edge's own measure, even when a highlighted recipe changes from tonnes to cars. |
| 255 | 1 | **type** `public record Export(Good good, String name, double value, double share)` |  |
| 256 | 6 | **type** `public record Figures(double imported, double bought, double exported, Export topExport, double balance, St...` |  |
| 258 | 1 | `public double importShare()` _(in ChainView.Figures)_ |  |
| 259 | 1 | `public String importedNote()` _(in ChainView.Figures)_ |  |
| 260 | 1 | `public String exportedNote()` _(in ChainView.Figures)_ |  |
| 262 | 1 | **type** `public record Recipe(Set<Good> inputs, Set<Good> outputs)` |  |
| 264 | 1 | `private static String sectorKey(String key)` |  |
| 265 | 1 | `public static boolean sectorNode(String key)` |  |
| 267 | 3 | `private static Node end(String key, String label, Stage stage, Sankey.Icon icon)` |  |
| 272 | 63 | `public static Chain picture(Game game)` | The month's record, never an estimate from the month's ending stock or a reconciliation of its books. |
| 336 | 7 | `private static String party(String key, boolean seller)` |  |
| 344 | 4 | `private static void emit(List<Edge> edges, String from, String to, Good good, String name, double units, double value, Kind kind)` |  |
| 350 | 26 | `private static void refundEnds(List<Node> nodes, List<Edge> edges)` | A final buyer's returned work is a source, just as abroad and the city reserve have two roles. |
| 378 | 40 | `private static void named(Game game, String key, SectorFlow.Flow flow, Map<String, SectorFlow.Flow> flows, List<Edge> edges)` | Named work uses the same pairing as UX25: a named shipper's bill, otherwise the stated final buyer. |
| 419 | 17 | `private static Figures figures(Game game, List<Edge> edges)` |  |
| 437 | 4 | `public static Sankey.Link link(Edge e)` |  |
| 443 | 11 | `public static Sankey sankey(Chain c)` | One node per place and one link per edge, including real returns to an earlier stage. |
| 456 | 13 | `public static List<Edge> path(Chain c, Good good)` | Recipes are traversed upstream and downstream separately, so an upstream feed cannot light an unrelated branch. |
| 470 | 3 | `public static List<Edge> through(Chain c, String key)` |  |
| 474 | 3 | `public static List<Edge> abroad(Chain c)` |  |
| 479 | 8 | `public static String foot(Sankey.Layout layout, Chain c)` | The drawer's actual zoomed layout owns the hairline count, sum and scale. |

