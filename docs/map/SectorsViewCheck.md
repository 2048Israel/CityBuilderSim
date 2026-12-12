# SectorsViewCheck.java - 620 lines · 20 methods · 6 constants · harnesses

`ham/citybuildersim/SectorsViewCheck.java` - generated 2026-12-12 by CodeMap; line numbers are as of that run.

> The Sectors list's model, checked (UX21): SectorsView's rows are the getters' figures, its three orders are permutations
> in their orders, the gate it says once is the one the most standing rows name, the cause it says once the word kind the
> most sectors share, each sector with nothing standing is in one fold by the gate its best building meets, the shares of
> what was kept sum to one, the strip's four figures are the rows' sums, and the folds' best buildings, held for the
> month, are weighed afresh a month on and when a rezone or a buy moves the ground their gates read.
> 
> WHY. SectorsView decides what the list says once and when - a gate held by two plants or by twenty, a cause shared by
> two sectors or by four - and the screen only draws it, so the thresholds are held here from both sides, on rows made by
> hand, and what it reads off a city is held to the model's own getters, on the playtest's young town and on the city of
> millions (SankeyCheck's second city).

**Uses:** [SectorsView](SectorsView.md) (124), [BuildCard](BuildCard.md) (40), [Sector](Sector.md) (25), [Game](Game.md) (9), [SectorFlow](SectorFlow.md) (8), [LongPlaytest](LongPlaytest.md) (4), [BuildingsTemplate](BuildingsTemplate.md) (4), [Sectors](Sectors.md) (3), [LandManager](LandManager.md) (3), [GameFiles](GameFiles.md) (2), [FamilyStructure](FamilyStructure.md) (2), [PayTier](PayTier.md) (2), [MoneyAudit](MoneyAudit.md) (2), [SectorBooks](SectorBooks.md) (2), [LandParcel](LandParcel.md) (2), [BuildingManager](BuildingManager.md) (1), [BuildingsStacks](BuildingsStacks.md) (1), [MoneyPagesCheck](MoneyPagesCheck.md) (1), [Ports](Ports.md) (1), [Zoning](Zoning.md) (1)

**Used by (1):** [ChainViewCheck](ChainViewCheck.md)

## Sections

| line | section |
|---:|---|
| 135 | 1. EVERY SECTOR ONE ROW, ITS FIGURES THE GETTERS' |
| 192 | 2. THE THREE ORDERS |
| 236 | 3. THE GATE HELD MOST |
| 298 | 4. THE SHARED CAUSE |
| 367 | 5. NOTHING STANDING, FOLDED BY WHY |
| 422 | 8. THE FOLDS' WEIGHING, HELD FOR THE MONTH (KeptCheck: a draw of the list weighs no building) |
| 457 | 9. A REZONE OR A BUY WITHIN THE MONTH (REV-UX21) |
| 549 | 6. THE SHARES |
| 574 | 7. THE STRIP'S FOUR FIGURES |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 32 | `SectorsViewCheck.out` | `System.out` |  |
| 33 | `SectorsViewCheck.QUIET` | `new PrintStream(OutputStream.nullOutputStream())` |  |
| 36 | `SectorsViewCheck.MONTHS` | `3` | The playtest's young town, as LongPlaytest.probeTodayCity founds it, is played this many months more before it is read. |
| 39 | `SectorsViewCheck.NEAR` | `1e-9` | Two figures that are one sum worked in two ways differ by a billionth at most. |
| 123 | `SectorsViewCheck.HEADED` | `new HashSet<>()` | The headings already printed: a section runs once for each city and says its heading once. |
| 307 | `SectorsViewCheck.NO_CAUSE` | `Set.of(BuildCard.WordKind.ENOUGH, BuildCard.WordKind.NONE, BuildCard.WordKind...` | The kinds that are no cause to say once, as the list's alarm is defined: there is enough, no word yet, none of the kinds, a building going up, a sale. |

## Fields (state)

| line | field | says |
|---:|---|---|
| 31 | `static int fails` |  |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 29 | 592 | **type** `public class SectorsViewCheck` | The Sectors list's model, checked (UX21): SectorsView's rows are the getters' figures, its three orders are permutations in their orders, the gate it says once is the one the most standing rows name, the cause it says... |
| 41 | 5 | `static void check(String label, boolean ok, Object seen)` |  |
| 48 | 1 | **type** `record City(String name, Game game, List<SectorsView.Row> rows)` | One city and its rows, as SectorsView reads them. |
| 50 | 1 | `static boolean same(double a, double b)` |  |
| 53 | 3 | `static boolean readsWhole(String words)` | Whether words hold no character a UTF-8 text read through Latin-1 leaves: a C1 control (U+0080 to U+009F), an Â or an â (its lead bytes). |
| 57 | 52 | `public static void main(String[] args) throws Exception` |  |
| 111 | 10 | `static void sections(City city)` | Every section on the city as it stands now: the rows are a snapshot of the game, so a city is read before it is played on. |
| 125 | 3 | `static void head(String heading)` |  |
| 129 | 5 | `static List<String> keys(List<SectorsView.Row> rows)` |  |

### 1. EVERY SECTOR ONE ROW, ITS FIGURES THE GETTERS' (lines 135-191)

| line | len | member | says |
|---:|---:|---|---|
| 139 | 52 | `static void every(List<City> cities)` |  |

### 2. THE THREE ORDERS (lines 192-235)

| line | len | member | says |
|---:|---:|---|---|
| 196 | 39 | `static void orders(List<City> cities)` |  |

### 3. THE GATE HELD MOST (lines 236-297)

| line | len | member | says |
|---:|---:|---|---|
| 241 | 3 | `static SectorsView.Row row(Sector s, long standing, int gate, double ratio)` | A row made by hand: a sector, what stands, the gate it names and its ratio; nothing else is read by heldMost(). |
| 245 | 52 | `static void gateHeldMost(List<City> cities)` |  |

### 4. THE SHARED CAUSE (lines 298-366)

| line | len | member | says |
|---:|---:|---|---|
| 302 | 3 | `static BuildCard.SectorInvestors said(Sector s, BuildCard.WordKind kind, String word)` |  |
| 310 | 56 | `static void sharedCause(List<City> cities)` |  |

### 5. NOTHING STANDING, FOLDED BY WHY (lines 367-421)

| line | len | member | says |
|---:|---:|---|---|
| 372 | 9 | `static BuildCard.Investors best(Game g, Sector s)` | The sector's own market building the investors' estimate favours most (the first of equals), or null with none: the fold's best building, worked here from the catalogue. |
| 382 | 39 | `static void folds(List<City> cities)` |  |

### 8. THE FOLDS' WEIGHING, HELD FOR THE MONTH (KeptCheck: a draw of the list weighs no building) (lines 422-456)

| line | len | member | says |
|---:|---:|---|---|
| 427 | 29 | `static void held(Game g, PrintStream real)` | The month's best buildings are held: a second reading in the month is the first's, and a month on drops them for the bare reading. |

### 9. A REZONE OR A BUY WITHIN THE MONTH (REV-UX21) (lines 457-548)

| line | len | member | says |
|---:|---:|---|---|
| 471 | 51 | `static void moves(Game g, PrintStream real)` | The held building is weighed afresh when the ground its gates read moves within the month: a rezone that takes its ground makes it meet the land gate, and a buy that gives the ground back lifts that gate, both in the ... |
| 524 | 24 | `static void buy(Game g, Sector x, BuildingsTemplate t, double need, int month, String land, PrintStream real)` | Buys the largest plots on offer, in the month, until the building has the ground it needs, then holds the held reading to the bare one. |

### 6. THE SHARES (lines 549-573)

| line | len | member | says |
|---:|---:|---|---|
| 553 | 20 | `static void shares(List<City> cities)` |  |

### 7. THE STRIP'S FOUR FIGURES (lines 574-620)

| line | len | member | says |
|---:|---:|---|---|
| 578 | 42 | `static void figures(List<City> cities)` |  |

