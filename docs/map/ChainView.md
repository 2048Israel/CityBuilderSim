# ChainView.java - 207 lines · 16 methods · 2 constants · model

`ham/citybuildersim/ChainView.java` - generated 2026-12-06 by CodeMap; line numbers are as of that run.

> The Sectors chain as a pure model (UX21): every sector in its place in the chain from the ground to the shops, what it
> bought and what it sold in the city and abroad, and the goods the town buys abroad that a sector here would make - read
> from each sector's SectorFlow, changing nothing, keeping nothing and working out no figure the model already has.
> 
> WHY. The economy page says what the businesses make in the city and the list says how each runs, but neither says where
> the money leaves the town: how much of what the businesses buy is bought abroad, which goods those are, and whether a
> sector here makes them and what stops it, was nowhere in one place (study ux19 b, mockups 6 and 18). What is a stage,
> what is a break and which sector is its maker are decisions about the model's figures, so they live here where a
> harness (ChainViewCheck) holds them and the screen only draws them. It imports nothing of the ui package. The picture
> and the Sankey are a later batch's (UX26).

**Uses:** [Sector](Sector.md) (13), [Good](Good.md) (8), [BuildAdvice](BuildAdvice.md) (7), [BuildCard](BuildCard.md) (6), [SectorsView](SectorsView.md) (6), [Game](Game.md) (5), [SectorFlow](SectorFlow.md) (4), [ExtractionSector](ExtractionSector.md) (1), [Oil](Oil.md) (1), [ProcessingSector](ProcessingSector.md) (1), [Refining](Refining.md) (1), [BuildingsTemplate](BuildingsTemplate.md) (1)

**Used by (6):** [BooksPanelCheck](BooksPanelCheck.md), [ChainViewCheck](ChainViewCheck.md), [MapBench](MapBench.md), [MapLenses](MapLenses.md), [SectorPanel](SectorPanel.md), [SectorScreen](SectorScreen.md)

## Enum constants

| line | constant | says |
|---:|---|---|
| 34 | `ChainView.Stage.GROUND` |  |
| 34 | `ChainView.Stage.WORKS` |  |
| 34 | `ChainView.Stage.MAKERS` |  |
| 34 | `ChainView.Stage.SHOPS` |  |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 29 | `ChainView.SERVICE_CATEGORIES` | `Set.of(BuildAdvice.SHOPS, BuildAdvice.LUXURY, BuildAdvice.RESTAURANTS, BuildA...` | The Build categories whose sectors the chain draws as shops and services, by the names BuildCard.categoryOf() answers (Freight's is BuildAdvice.RAIL). |
| 102 | `ChainView.ALL_ABROAD` | `.995` | The share of a good bought abroad from which the chain says "all abroad" and not "100% abroad": the least that rounds to 100% as a whole percent. |

## Fields (state)

| line | field | says |
|---:|---|---|
| 36 | `private final String label` |  |

## Methods, in file order

| line | len | member | says |
|---:|---:|---|---|
| 24 | 184 | **type** `public final class ChainView` | The Sectors chain as a pure model (UX21): every sector in its place in the chain from the ground to the shops, what it bought and what it sold in the city and abroad, and the goods the town buys abroad that a sector h... |
| 26 | 1 | `private ChainView()` |  |
| 33 | 9 | **type** `public enum Stage` | The chain's four stages, in the order it runs, each with the words a screen heads its line in. |
| 38 | 1 | `Stage(String label)` _(in ChainView.Stage)_ |  |
| 40 | 1 | `public String label()` _(in ChainView.Stage)_ |  |
| 50 | 7 | `public static Stage stage(Game game, Sector s)` | The stage a sector stands in, the one rule: what lifts its good from the ground (an ExtractionSector, or a sector whose Build category is Farms) is GROUND, then a ProcessingSector is WORKS, then a sector whose Build c... |
| 59 | 6 | **type** `public record Side(double city, double abroad)` | Money in the city and money abroad, in thousands like every sum of the model's. |
| 60 | 1 | `public double total()` _(in ChainView.Side)_ |  |
| 62 | 1 | `public double abroadShare()` _(in ChainView.Side)_ | What share of the whole went abroad; NaN with a total of 0. |
| 63 | 1 | `Side plus(Side o)` _(in ChainView.Side)_ |  |
| 75 | 1 | **type** `public record Link(Sector sector, Stage stage, Side bought, Side sold, boolean standing)` | One sector's place in the chain. |
| 89 | 11 | **type** `public record Break(Good good, String name, double abroad, double total, Sector maker, BuildCard.GateKind g...` | A good the town buys abroad that a sector here makes: where the chain breaks. |
| 95 | 1 | `public double abroadShare()` _(in ChainView.Break)_ | What share of what the businesses paid for the good went abroad, 0 to 1; NaN with a total of 0. |
| 98 | 1 | `public boolean allAbroad()` _(in ChainView.Break)_ | Whether the share rounds to 100% as a whole percent, the one case the screen says "all abroad" in: abroadShare() at ALL_ABROAD or over. |
| 112 | 1 | **type** `public record Chain(List<Link> links, Side bought, Side sold, List<Break> breaks)` | The chain. |
| 115 | 23 | `public static Chain of(Game game)` | The chain as the sectors' flows stand now. |
| 140 | 15 | `private static List<Break> breaks(Game game, Map<Good, Side> paid)` | The goods paid for abroad that a sector here makes, with their makers' gates and words, the most abroad first (a tie in the order the goods were first paid for, in the market order). |
| 161 | 12 | `private static Map<Good, Sector> makers(Game game)` | Each good a sector's own market buildings put out (the catalogue's templates, as SectorsView.bestBuilding() reads them), and the sector that makes it. |
| 175 | 5 | `public static List<Link> inStage(Chain c, Stage st)` | The chain's links in a stage, in the order they come. |
| 182 | 5 | `public static List<Sector> bare(Chain c, Stage st)` | The stage's sectors with nothing standing: the screen draws them as icons on the stage's line. |
| 193 | 5 | `public static List<String> bareReasons(Game game, Chain c, Stage st)` | Why the stage's bare sectors (bare()) stand bare: the reason of each, read as SectorsView.reasonOf(SectorsView.bestOfMonth()) says it for the list's folds, the most shared first and each once (reasons shared by as man... |
| 200 | 7 | `static List<String> mostShared(List<String> reasons)` | Each reason once (a null one skipped), the one said most often first and a tie in the order its first came. |

