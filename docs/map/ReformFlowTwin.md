# ReformFlowTwin.java - 207 lines · 17 methods · 2 constants · model

`ham/citybuildersim/ReformFlowTwin.java` - generated 2026-12-15 by CodeMap; line numbers are as of that run.

> The needs and the money diagrams use the same amounts after repeated reforms.

**Uses:** [CityNeeds](CityNeeds.md) (20), [Sankey](Sankey.md) (19), [SectorStatements](SectorStatements.md) (11), [Game](Game.md) (10), [SectorView](SectorView.md) (8), [Good](Good.md) (6), [SectorPicture](SectorPicture.md) (6), [Denomination](Denomination.md) (5), [Sector](Sector.md) (5), [GovernmentFlow](GovernmentFlow.md) (5), [ChainView](ChainView.md) (2), [NationalAccounts](NationalAccounts.md) (2), [DenominationCheck](DenominationCheck.md) (1), [GameFiles](GameFiles.md) (1), [EconomyManager](EconomyManager.md) (1), [SectorBooks](SectorBooks.md) (1), [SectorFlow](SectorFlow.md) (1)

**Used by (1):** [ReformTwin](ReformTwin.md)

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 15 | `ReformFlowTwin.CENT` | `Sankey.Unit.MONEY.tolerance` |  |
| 16 | `ReformFlowTwin.BAND` | `1e-9` |  |

## Methods, in file order

| line | len | member | says |
|---:|---:|---|---|
| 11 | 197 | **type** `final class ReformFlowTwin` | The needs and the money diagrams use the same amounts after repeated reforms. |
| 13 | 1 | `private ReformFlowTwin()` |  |
| 18 | 18 | `static void check()` |  |
| 37 | 16 | `private static Game city(String name)` |  |
| 54 | 6 | `private static Sector.Split split(double home, double abroad)` |  |
| 61 | 12 | `private static void needs(String label, Game plain, Game reformed, double unit)` |  |
| 74 | 3 | `private static CityNeeds.Need need(List<CityNeeds.Need> needs, CityNeeds.Kind kind)` |  |
| 78 | 6 | `private static void warning(String label, CityNeeds.Need plain, CityNeeds.Need reformed, int level, double unit)` |  |
| 85 | 39 | `private static void sector(String label, Game plain, Game reformed, double unit)` |  |
| 125 | 6 | `private static Sankey sectorStatement(Game game)` |  |
| 132 | 12 | `private static void statements(String label, double unit)` |  |
| 145 | 8 | `private static SectorStatements.Table residuals(double notice, double unit)` |  |
| 154 | 23 | `private static void sankeys(String label, Denomination plain, Denomination reformed)` |  |
| 178 | 5 | `private static Sankey.Builder example(Denomination denomination, double gapInCents)` |  |
| 184 | 3 | `private static Sankey.Node node(String key, int column)` |  |
| 188 | 4 | `private static Sankey close(Sankey.Builder b)` |  |
| 193 | 6 | `private static Sankey government(Denomination denomination)` |  |
| 200 | 7 | `private static void money(String label, double plain, double reformed, double unit)` |  |

