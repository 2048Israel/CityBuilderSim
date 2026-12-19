# SectorsView.java - 433 lines · 25 methods · 11 constants · model

`ham/citybuildersim/SectorsView.java` - generated 2026-12-19 by CodeMap; line numbers are as of that run.

> The Sectors list as a pure model (UX21): a row for each sector with what a
> screen draws of it, the three orders it is sorted in, the one gate that
> holds most of the plants, the one word the investors share, and the
> sectors with nothing standing folded by why - read from the model's public
> getters, changing nothing, keeping nothing and working out no figure the
> model already has.
> 
> WHY. The list was fifteen cards of one shape, each saying its gate and its
> investors' word again: "roads 43%" seven times, "the bank is short of
> capital" four, and fifteen cards of $0 for the businesses with nothing
> standing (study ux19 b, mockups 1 and 2). What the list says once, and
> when, is a decision about the model's figures, so it lives here where a
> harness (SectorsViewCheck) holds it, and the screen only draws it. It
> imports nothing of the ui package: its tones are the names of Palette's
> fields, as Sankey's are, and a screen turns them into colours.

**Uses:** [BuildCard](BuildCard.md) (42), [Sector](Sector.md) (24), [Game](Game.md) (12), [SectorFlow](SectorFlow.md) (7), [BuildingsTemplate](BuildingsTemplate.md) (4), [SectorBooks](SectorBooks.md) (3), [Formats](Formats.md) (2), [Sectors](Sectors.md) (2), [Denomination](Denomination.md) (1), [BuildAdvice](BuildAdvice.md) (1)

**Used by (13):** [BooksBench](BooksBench.md), [BooksPanelCheck](BooksPanelCheck.md), [ChainView](ChainView.md), [ChainViewCheck](ChainViewCheck.md), [InfrastructureScreen](InfrastructureScreen.md), [KeptBench](KeptBench.md), [MapBench](MapBench.md), [MapCards](MapCards.md), [MapHooksCheck](MapHooksCheck.md), [PanelPagesCheck](PanelPagesCheck.md), [SectorPanel](SectorPanel.md), [SectorScreen](SectorScreen.md), [SectorsViewCheck](SectorsViewCheck.md)

## Sections

| line | section |
|---:|---|
| 56 | · the figures the strip says (moved from SectorScreen, UX21) |
| 149 | · a row for each sector |
| 218 | · the three orders |
| 241 | · what the list says once |
| 320 | · nothing standing, folded by why |

## Enum constants

| line | constant | says |
|---:|---|---|
| 221 | `SectorsView.Order.FAMILY` |  |
| 221 | `SectorsView.Order.KEPT` |  |
| 221 | `SectorsView.Order.RUNS` |  |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 33 | `SectorsView.GATE_SAID` | `.995` | A plant's lowest throttle is a gate worth saying only when it is under this share, the figure the list's words and its RUNNING AT have always used. |
| 36 | `SectorsView.HELD_LEAST` | `2` | The fewest plants that one gate must hold for the list to say it once on top: one plant held is its own card's word. |
| 39 | `SectorsView.CAUSE_LEAST` | `2` | The fewest sectors that one investors' word kind must hold for the list to say it once as a cause: one refusal is its own card's word. |
| 42 | `SectorsView.TONE_MUTED` | `"TEXT_MUTED", TONE_GOOD = "GOOD", TONE_BAD = "BAD"` | The tone of a move on last month, by the name of the ui.Palette field it is coloured from (as Sankey's tones are): no move, a gain, a loss. |
| 45 | `SectorsView.GATE_HEADS` | `{ "ore", "licence", "staff", "land", "pays", "interest", "lender" }` | The gates' heads, in BuildCard.GateKind's order: the sixth, since 0.7.122, the interest on its whole cost, and the seventh (I13-L) the mortgage lender's test - a column only where a building of the sector is a landlor... |
| 48 | `SectorsView.NOTHING_STOPS` | `"nothing stops it", NO_BUILDING = "no building of its own"` | A fold's reason for a sector whose best building passes every gate, and for one with no building of its own. |
| 51 | `SectorsView.LOSING` | `"losing", REFUSED = "refused"` | A row's news: the sector lost money this month, or its investors were refused. |
| 54 | `SectorsView.FOUNDING_CHANGE_FLOOR` | `.0005` | Half a founding dollar, in thousands, below which a loss or change is folded into the summary. |
| 223 | `SectorsView.KEYS` | `Arrays.asList(Sectors.KEYS)` |  |
| 226 | `SectorsView.MARKET` | `Comparator.<Row> comparingInt(r -> BuildCard.groupRank(r.group())).thenCompar...` | Build's market order on rows: the group's rank, then the registry's. |
| 272 | `SectorsView.NOT_CAUSES` | `java.util.EnumSet.of(BuildCard.WordKind.ENOUGH, BuildCard.WordKind.NONE, Buil...` | The kinds that are no cause to say once: there is enough, no word yet, none of the kinds, a building going up, a sale. |

## Fields (state)

| line | field | says |
|---:|---|---|
| 378 | `final Sectors sectors` |  |
| 379 | `final int month` |  |
| 380 | `final Map<Sector, Held> by` |  |
| 392 | `private static MonthsBest monthsBest` |  |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 28 | 406 | **type** `public final class SectorsView` | The Sectors list as a pure model (UX21): a row for each sector with what a screen draws of it, the three orders it is sorted in, the one gate that holds most of the plants, the one word the investors share, and the se... |
| 30 | 1 | `private SectorsView()` |  |

### the figures the strip says (moved from SectorScreen, UX21) (lines 56-148)

| line | len | member | says |
|---:|---:|---|---|
| 59 | 1 | `private static String m(double thousands)` | Money as the list says it, in thousands of the model's unit: the one shape of a sum (Formats.dollars()), SectorScreen.m()'s. |
| 62 | 1 | `private static double toDollars(double thousands)` | The model counts in thousands. |
| 65 | 1 | `private static String pct(double share)` | A share as a whole percent, BuildScreen.pct()'s. |
| 74 | 3 | **type** `public record Figures(double kept, double before, boolean compared, String moved, String moveTone, String k...` | The list's four figures as words, off the books and the sectors' plants - a pure read, for the strip and the probes: what they kept and their move, the sectors losing and the words naming them, the workers and posts, ... |
| 78 | 70 | `public static Figures figures(SectorBooks books, List<Sector> order, Denomination denomination)` |  |

### a row for each sector (lines 149-217)

| line | len | member | says |
|---:|---:|---|---|
| 167 | 18 | **type** `public record Row(Sector sector, String family, String group, double runsAt, double let, int gate, double g...` | One sector on the list: its Build family and group, what its plant runs at and the gate that holds it (a throttle's index in SectorFlow.THROTTLES, -1 where none is under GATE_SAID or nothing stands), its workers and w... |
| 171 | 1 | `public double move()` _(in SectorsView.Row)_ | What it kept against last month's, in thousands; 0 before a month to compare. |
| 174 | 4 | `public String moved()` _(in SectorsView.Row)_ | The move as the row says it: "+$1.8k", "−$630", "no change"; nothing before a month to compare. |
| 180 | 4 | `public String moveTone()` _(in SectorsView.Row)_ | ...its tone, by Palette field name: no move is no news ("+$0" read green, 0.7.21). |
| 187 | 7 | `public static List<Sector> marketOrder(Game game)` | The sectors in Build's market order: by the group their own buildings are under (BuildCard.groupRank()), then as Sectors lists them. |
| 196 | 21 | `public static List<Row> rows(Game game)` | Every sector of the game as a row, in market order. |

### the three orders (lines 218-240)

| line | len | member | says |
|---:|---:|---|---|
| 221 | 1 | **type** `public enum Order` | The orders the list is sorted in: by family (Build's market order), the biggest kept first, the lowest run first. |
| 230 | 10 | `public static List<Row> sorted(List<Row> rows, Order order)` | The rows in an order, a copy: FAMILY the market order; KEPT the biggest kept first; RUNS the lowest runsAt first, nothing standing last; ties in the market order. |

### what the list says once (lines 241-319)

| line | len | member | says |
|---:|---:|---|---|
| 244 | 1 | **type** `public record Gate(int throttle, String name, double ratio, List<Sector> sectors)` | The gate that holds the most plants: the throttle (an index of SectorFlow.THROTTLES), its name, the lowest ratio among its rows, and the sectors it holds, in the rows' order. |
| 247 | 20 | `public static Gate heldMost(List<Row> rows)` | Of the rows with a plant standing and a gate, the throttle that is the gate of most of them; null unless it holds strictly more rows than any other and at least HELD_LEAST. |
| 269 | 1 | **type** `public record Cause(BuildCard.WordKind kind, String word, List<Sector> sectors)` | The investors' word kind most sectors share, its word, and the sectors it is said of, in the order given. |
| 276 | 18 | `public static Cause sharedCause(List<BuildCard.SectorInvestors> words)` | The word kind (not one of NOT_CAUSES) said of the most sectors, at least CAUSE_LEAST, the earlier kind of BuildCard.WordKind on a tie; null else. |
| 296 | 5 | `public static Cause sharedCause(Game game, List<Row> rows)` | ...on the rows' sectors' own words this month (BuildCard.sectorInvestors()). |
| 303 | 16 | `public static String kindWord(BuildCard.WordKind k)` | A word kind's word, before the sector's (SectorScreen's card and its Investors page say it). |

### nothing standing, folded by why (lines 320-433)

| line | len | member | says |
|---:|---:|---|---|
| 323 | 1 | **type** `public record Fold(String reason, BuildCard.GateKind kind, List<Sector> sectors)` | The sectors with nothing standing for one reason: the first gate their best building meets (null kind where none does, or none is theirs), its head in the investors' words. |
| 326 | 16 | `public static List<Fold> folds(Game game, List<Row> rows)` | The sectors with nothing standing and nothing on site, folded by the gate their best building (the highest investors' estimate among their own market buildings) meets first, the largest fold first and each one's secto... |
| 344 | 3 | `static BuildCard.GateKind gateOf(BuildCard.Investors best)` | The first gate a best building meets; null where it meets none or there is no building (ChainView's breaks say it too). |
| 349 | 4 | `static String reasonOf(BuildCard.Investors best)` | The word a best building's gate is said in: its head in the investors' words, NOTHING_STOPS where it meets none, NO_BUILDING with no building. |
| 359 | 7 | **type** `private record Held(BuildingsTemplate template, BuildCard.Investors best, double ground, boolean deposit)` | A sector's best building as it was weighed, with the free ground and the deposit its gates read then. |
| 362 | 3 | `boolean stands(Game game)` _(in SectorsView.Held)_ | Whether the ground and the deposit its building's gates read are still what they were when it was weighed. |
| 368 | 3 | `private static boolean depositFor(Game game, BuildingsTemplate t)` | Whether the building's deposit gate would pass today: false for a building with no deposit to dig (its gate is Mark.NONE). |
| 377 | 14 | **type** `private static final class MonthsBest` | The best buildings weighed for one city in one month (KT2: a redraw of the list weighs none). |
| 382 | 4 | `MonthsBest(Game game)` _(in SectorsView.MonthsBest)_ |  |
| 387 | 3 | `boolean isFor(Game game)` _(in SectorsView.MonthsBest)_ |  |
| 401 | 11 | `static synchronized BuildCard.Investors bestOfMonth(Game game, Sector sector)` | The sector's best building (bestBuilding()) as the month first weighed it. |
| 414 | 4 | `static BuildCard.Investors bestBuilding(Game game, Sector sector)` | The sector's own market building the investors' estimate favours most, with its line; null with none. |
| 420 | 1 | **type** `private record Best(BuildingsTemplate template, BuildCard.Investors investors)` | A best building's template and its investors' line. |
| 423 | 10 | `private static Best best(Game game, Sector sector)` | ...the first of the highest estimate in the catalogue's order, a number over NaN, each building weighed once; null with none. |

