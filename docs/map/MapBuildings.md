# MapBuildings.java - 280 lines · 27 methods · 0 constants · model

`ham/citybuildersim/MapBuildings.java` - generated 2026-12-12 by CodeMap; line numbers are as of that run.

> What the map says of a building and which buildings a page lights on it (UX5): the card's figures and the lit sets, read
> off the model's getters and holding nothing of their own.
> 
> WHY. UX1's study (docs/queue/UX1-notes.md, mockups 2, 5 and 9) puts the city's map under every screen and asks it two
> things: a click on a building opens a small card - its kind, whose it is, what it does, its staff and its cost - and a page
> lights the buildings it is about. Until UX5 the map answered a pointer with a kind's name and a page knew nothing of it.
> 
> A BUILDING'S OWNER IS ITS KIND'S. The model counts buildings by type and keeps none apart from its fellows, so it has no
> owner, age or staff of one building: a kind is the city's (BuildCard.citys()), a sector's (Sectors.ownerOf()) or the bank's
> branch, and the card's figures are one building of the kind's share of the kind's. What one was, "built 1906", has no model
> behind it and is not said.
> 
> WHAT IS ON SITE HAS NO PLACE. The map places a building the month it opens (CityMap.reconcile()), so a lit set outlines what
> stands and says how many are on site.
> 
> Reads the city; changes nothing. Nothing in the model reads it.

**Uses:** [BuildingsTemplate](BuildingsTemplate.md) (13), [Game](Game.md) (12), [CityNeeds](CityNeeds.md) (8), [BuildAdvice](BuildAdvice.md) (6), [BuildCard](BuildCard.md) (4), [Sector](Sector.md) (3), [BuildingManager](BuildingManager.md) (3), [BuildingsStacks](BuildingsStacks.md) (2), [JobType](JobType.md) (2), [Substations](Substations.md) (2), [Sectors](Sectors.md) (2), [BuildingVisual](BuildingVisual.md) (1)

**Used by (14):** [BankScreen](BankScreen.md), [BottomConsole](BottomConsole.md), [BuildCardCheck](BuildCardCheck.md), [MapBench](MapBench.md), [MapCards](MapCards.md), [MapHooksCheck](MapHooksCheck.md), [MapLit](MapLit.md), [MapView](MapView.md), [MoneyBench](MoneyBench.md), [MoneyPagesCheck](MoneyPagesCheck.md), [PanelBench](PanelBench.md), [PanelPagesCheck](PanelPagesCheck.md), [PeopleScreen](PeopleScreen.md), [SectorScreen](SectorScreen.md)

## Sections

| line | section |
|---:|---|
| 30 | WHOSE |
| 48 | THE CARD |
| 141 | THE LIT SETS |

## Enum constants

| line | constant | says |
|---:|---|---|
| 35 | `MapBuildings.Owner.CITY` |  |
| 35 | `MapBuildings.Owner.SECTOR` |  |
| 35 | `MapBuildings.Owner.BANK` |  |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 26 | 255 | **type** `public final class MapBuildings` | What the map says of a building and which buildings a page lights on it (UX5): the card's figures and the lit sets, read off the model's getters and holding nothing of their own. |
| 28 | 1 | `private MapBuildings()` |  |

### WHOSE (lines 30-47)

| line | len | member | says |
|---:|---:|---|---|
| 35 | 1 | **type** `public enum Owner` | Who owns a kind: the city, a sector of the market, or the bank (its branches). |
| 38 | 4 | `public static Owner ownerOf(Game game, BuildingsTemplate t)` | Whose a kind is. |
| 44 | 3 | `public static boolean onMap(BuildingsTemplate t)` | Whether it is drawn on the map as a building of its own: not a street, a track or a pipe, which the map draws as lines. |

### THE CARD (lines 48-140)

| line | len | member | says |
|---:|---:|---|---|
| 64 | 12 | **type** `public record Card(BuildingsTemplate template, Owner owner, Sector sector, BuildCard.Figures does, int post...` | A building's card. |
| 68 | 1 | `public boolean citys()` _(in MapBuildings.Card)_ | The city's, and not the market's. |
| 71 | 1 | `public double staffed()` _(in MapBuildings.Card)_ | The share of its posts that are filled; NaN with none. |
| 74 | 1 | `public double empty()` _(in MapBuildings.Card)_ | The posts of one that are empty this month: the card's "23 posts empty". |
| 78 | 7 | `public static Card card(Game game, BuildingsTemplate t)` | The card of a kind that stands. |
| 90 | 6 | `public static double filled(Game game, BuildingsTemplate t)` | The posts of one building of a kind that are filled this month: those it offers (offered()) at the city's fill rate for each job type - what Sector.getWorkers() sums over a sector's buildings. |
| 98 | 6 | `public static double cost(Game game, BuildingsTemplate t)` | What one building of a kind costs to run this month: its upkeep, and its filled posts at today's wages (BuildCard.runningCost() for a kind whose employer offers every post). |
| 111 | 29 | `static double[] offered(Game game, BuildingsTemplate t)` | The posts one building of a kind offers this month, by job type: its own, at the share of them its employer offers (the builders' crews laid off, Freight's trucks; the grid units' by the wires' load). |

### THE LIT SETS (lines 141-280)

| line | len | member | says |
|---:|---:|---|---|
| 146 | 4 | **type** `public record Kind(BuildingsTemplate template, Owner owner, long standing, long onSite)` | One kind of a lit set: its template, whose it is, how many stand and how many are on site. |
| 148 | 1 | `public boolean citys()` _(in MapBuildings.Kind)_ | The city's, and not the market's. |
| 158 | 44 | **type** `public record Lit(String key, String title, List<Kind> kinds, String tone)` | A set of buildings a page asks the map to light: what it is of, and its kinds, the most standing first - every kind the map draws, the ones with none standing too, so that a count that moves from nothing lights withou... |
| 161 | 1 | `public Lit(String key, String title, List<Kind> kinds)` _(in MapBuildings.Lit)_ | A set in its owners' colours, as every set was before UX22. |
| 164 | 1 | `public Lit toned(String tone)` _(in MapBuildings.Lit)_ | The same kinds in a tone of the page's. |
| 167 | 7 | `public boolean[] types()` _(in MapBuildings.Lit)_ | The types lit, by id. |
| 176 | 1 | `public long standing()` _(in MapBuildings.Lit)_ | How many buildings stand in it. |
| 179 | 1 | `public long onSite()` _(in MapBuildings.Lit)_ | ...and how many are on site, which have no place on the map yet. |
| 182 | 4 | `public boolean has(int type)` _(in MapBuildings.Lit)_ | Whether a type is lit. |
| 188 | 1 | `public List<Kind> present()` _(in MapBuildings.Lit)_ | The kinds with any standing or on site: the legend's rows. |
| 191 | 4 | `public double share(Kind k)` _(in MapBuildings.Lit)_ | A kind's share of what stands in the set, 0 to 1 (0 where none stands): the lit card's bar, which add to 1 over the set's kinds. |
| 197 | 4 | `public Lit only(int type)` _(in MapBuildings.Lit)_ | The set of one of its kinds alone (UX23: a kind's box on the lit card); this set where the type is not in it. |
| 208 | 9 | `public static CityNeeds.Ring served(Game game, BuildingsTemplate t, CityNeeds.Words words)` | The sidebar's circle for the need a building of the city's own answers (UX23: the card's "Schools, the need 100%"): the row BuildAdvice.rowOf() finds for the measure BuildCard.cityMeasure() gives the kind, on the ring... |
| 219 | 12 | `public static Lit of(Game game, String key, String title, Predicate<BuildingsTemplate> takes)` | A set of the kinds a test takes, of those the map draws; null where it takes none. |
| 233 | 7 | `public static Lit inTone(Game game, String key, String title, String tone, java.util.Set<String> sectors)` | The works of some sectors (as works() has each), lit in a tone of the page's (UX22: the map by credit stage lights the borrowers in stage 2 amber); null where none has a kind the map draws. |
| 242 | 4 | `public static Lit works(Game game, Sector sector)` | A sector's works: the kinds it owns, and the city's it works (Freight's sea terminals). |
| 248 | 3 | `public static Lit kind(Game game, BuildingsTemplate t)` | One kind, the city's or the market's: what Build's selected kind lights (UX5). |
| 253 | 6 | `public static Lit serving(Game game, String key, String title, List<BuildAdvice.Measure> measures)` | The kinds that serve any of some measures: a system's page, or a need's. |
| 268 | 12 | `public static Lit need(Game game, CityNeeds.Need need)` | What a need lights: the kinds that would answer it - the city's own for a measure of the city's job, the builders', the homes' and the grocers' works for theirs - or null for one no building answers (the treasury's, t... |

