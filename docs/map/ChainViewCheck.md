# ChainViewCheck.java - 445 lines · 18 methods · 5 constants · harnesses

`ham/citybuildersim/ChainViewCheck.java` - generated 2026-12-11 by CodeMap; line numbers are as of that run.

> The Sectors chain's model, checked (UX21): ChainView puts each sector in one stage by the one rule, each link's money is
> the sums of its SectorFlow's rows, the chain's totals are the links' sums, the breaks are exactly the goods bought abroad
> that a sector here makes, and the abroad share is a share.
> 
> WHY. The chain says where the money leaves the town, and the stage a sector is drawn in and the goods called breaks are
> decisions about the model's figures, so they are held here from the model's own getters and not from ChainView's code:
> the sums are worked again from SectorFlow.of(), and the makers from the catalogue's templates, on the playtest's young
> town and on the city of millions (SankeyCheck's second city).

**Uses:** [ChainView](ChainView.md) (67), [Sector](Sector.md) (12), [Good](Good.md) (12), [Game](Game.md) (8), [BuildCard](BuildCard.md) (8), [SectorFlow](SectorFlow.md) (8), [SectorsView](SectorsView.md) (7), [Sectors](Sectors.md) (5), [LongPlaytest](LongPlaytest.md) (3), [BuildAdvice](BuildAdvice.md) (3), [GameFiles](GameFiles.md) (2), [SectorsViewCheck](SectorsViewCheck.md) (2), [BuildingManager](BuildingManager.md) (1), [BuildingsStacks](BuildingsStacks.md) (1), [MoneyPagesCheck](MoneyPagesCheck.md) (1), [ExtractionSector](ExtractionSector.md) (1), [Oil](Oil.md) (1), [ProcessingSector](ProcessingSector.md) (1), [Refining](Refining.md) (1), [BuildingsTemplate](BuildingsTemplate.md) (1)

## Sections

| line | section |
|---:|---|
| 114 | 1. EVERY SECTOR IN ONE STAGE, BY THE RULE |
| 199 | 2. EACH LINK'S SIDES ARE ITS FLOW'S ROWS' SUMS |
| 231 | 3. THE CHAIN'S TOTALS |
| 257 | 4. THE BREAKS, BOTH WAYS |
| 338 | 5. THE ABROAD SHARE |
| 378 | 6. A BREAK'S ABROAD SHARE, AND WHERE IT IS ALL ABROAD |
| 410 | 7. WHY A STAGE'S BARE SECTORS ARE BARE |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 30 | `ChainViewCheck.out` | `System.out` |  |
| 31 | `ChainViewCheck.QUIET` | `new PrintStream(OutputStream.nullOutputStream())` |  |
| 34 | `ChainViewCheck.MONTHS` | `3` | The playtest's young town, as LongPlaytest.probeTodayCity founds it, is played this many months more before it is read. |
| 37 | `ChainViewCheck.NEAR` | `1e-9` | Two figures that are one sum worked in two ways differ by a billionth at most, in relative terms. |
| 102 | `ChainViewCheck.HEADED` | `new HashSet<>()` | The headings already printed: a section runs once for each city and says its heading once. |

## Fields (state)

| line | field | says |
|---:|---|---|
| 29 | `static int fails` |  |
| 99 | `static int twoReasons` | How many stages, over the cities read so far, have bare sectors of two reasons or more: the fixture the reasons are held on. |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 27 | 419 | **type** `public class ChainViewCheck` | The Sectors chain's model, checked (UX21): ChainView puts each sector in one stage by the one rule, each link's money is the sums of its SectorFlow's rows, the chain's totals are the links' sums, the breaks are exactl... |
| 39 | 5 | `static void check(String label, boolean ok, Object seen)` |  |
| 46 | 1 | **type** `record City(String name, Game game, ChainView.Chain chain)` | One city and its chain, as ChainView reads it. |
| 49 | 3 | `static boolean near(double a, double b)` | Whether two figures are one sum worked in two ways: equal, or within NEAR of the larger. |
| 53 | 32 | `public static void main(String[] args) throws Exception` |  |
| 87 | 10 | `static void sections(City city)` | Every section on the city as it stands now: the chain is a snapshot of the game, so a city is read before it is played on. |
| 104 | 3 | `static void head(String heading)` |  |
| 108 | 5 | `static List<String> keys(List<ChainView.Link> links)` |  |

### 1. EVERY SECTOR IN ONE STAGE, BY THE RULE (lines 114-198)

| line | len | member | says |
|---:|---:|---|---|
| 118 | 74 | `static void stages(List<City> cities)` |  |
| 193 | 5 | `static List<String> marketKeys(Game g)` |  |

### 2. EACH LINK'S SIDES ARE ITS FLOW'S ROWS' SUMS (lines 199-230)

| line | len | member | says |
|---:|---:|---|---|
| 203 | 27 | `static void flows(List<City> cities)` |  |

### 3. THE CHAIN'S TOTALS (lines 231-256)

| line | len | member | says |
|---:|---:|---|---|
| 235 | 19 | `static void totals(List<City> cities)` |  |
| 255 | 1 | `static String pct(double share)` |  |

### 4. THE BREAKS, BOTH WAYS (lines 257-337)

| line | len | member | says |
|---:|---:|---|---|
| 262 | 11 | `static Map<Good, Sector> makers(Game g)` | Each good a sector's own market buildings put out, and the first sector of Sectors.KEYS that makes it, worked here from the catalogue's templates a good at a time. |
| 274 | 57 | `static void breaks(List<City> cities)` |  |
| 332 | 5 | `static String diff(Set<Good> a, Set<Good> b)` |  |

### 5. THE ABROAD SHARE (lines 338-377)

| line | len | member | says |
|---:|---:|---|---|
| 342 | 35 | `static void shares(List<City> cities)` |  |

### 6. A BREAK'S ABROAD SHARE, AND WHERE IT IS ALL ABROAD (lines 378-409)

| line | len | member | says |
|---:|---:|---|---|
| 382 | 3 | `static ChainView.Break broke(double abroad, double total)` |  |
| 386 | 23 | `static void allAbroad(List<City> cities)` |  |

### 7. WHY A STAGE'S BARE SECTORS ARE BARE (lines 410-445)

| line | len | member | says |
|---:|---:|---|---|
| 414 | 31 | `static void reasons(List<City> cities)` |  |

