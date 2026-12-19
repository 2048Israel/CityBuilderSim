# LandCheck.java - 4,917 lines · 76 methods · 5 constants · harnesses

`ham/citybuildersim/LandCheck.java` - generated 2026-12-19 by CodeMap; line numbers are as of that run.

> Verifies the land ledger: what the city owns, what it can allocate, what it
> charges, and that the three numbers never drift apart.
> 
> The one thing worth being paranoid about here is that allocated land can only
> ever go up by exactly what was built. A leak in either direction is invisible
> for a hundred months and then the city is either mysteriously full or
> mysteriously infinite.
> 
> Sections 1-11 are the ledger and the market. The land office has its own
> at the end: land priced in dollars and the two ways to pay for it (0.7.6,
> sections 12-13); and, since 0.7.13, the office in square kilometres (14),
> the funding page a city short of the price is offered, converting and
> from the vault, with the window abroad open and shut (15), and the next N
> plots bought at once ending exactly as N bought one by one (16); and,
> since 0.7.26, the three figures the redrawn office takes from the model:
> the going rate, which it used to work out itself, the GROUND row's
> verdict and the receipt in the screens' money (17); and, since 0.7.55,
> the ground priced by how crowded the city is rather than how big, at the
> world's price level and not the city's (18); and, since 0.7.57, the land
> on the world (spec-land.md, batch J1b): offers priced from batch I's ground
> and holding the world's fields (5 to 5f) - forty, ten a side, each the next
> band of its lane, until 0.7.66; since 0.7.67 (batch M3, spec-grid.md) six
> places a side, each a rectangle of whole blocks against the city or none
> while its side has no room, listed once there is, the city's level setting
> the blocks and the books its plots counted - the world's totals kept to the tonne, the ground worked
> out in the order it was bought, ground set by hand, forest's regrowth and
> the best offer for each need (19), a saved city's land field for field
> (20), and an older save's land converted - the three research cities' (21);
> and the playtest's player keeping its ground ahead, as the build advice
> keeps slack (22, batch J1d; since 0.7.67, batch M3b, its room to grow
> weighed from the same line). From 0.7.58 to 0.7.63 (batch J1c) a field was
> shared site by site among the ground its sites lie under; since 0.7.64
> (batch L) a field goes whole again to the one piece of ground holding its
> centre, an offer priced by its fields' tonnes, a new city's iron a
> significant investment the funding page sizes a bond to (5e, 19); and the
> playtest's player buys its iron a whole field at a time, the cheapest
> standing, with cash or that bond - since 0.7.67 (batch M3b) only once the
> mines it would carry pay it back (23); and, since 0.7.68 (batch M4), the
> units the player reads land in - square metres under a hundredth of a
> square kilometre, square kilometres from it, ground prices a square
> metre (24); and, since 0.7.107 (batch Z1), the ledger with zones and the
> forest law - a sector's allocation on its zone's ground first, the three
> numbers still closing, forest dry ground a building can take until a law
> keeps it (25; ZoningCheck plays the rest); and, since 0.7.110 (batch I1),
> the ground by type - sites and tonnes by type adding up to the whole, E
> by type the walk's reading of E until a works digs by type, a typed dig
> moving its own type's E and nothing else, W by type to the tonne, the
> state through a save, and where a works fits (fits()), pure (26); and,
> since 0.7.138 (batch I9), where Forestry's cut and the clearing meet - the
> clearing taking the crews' cut-over ground first, the salvage the standing
> wood alone and taken once, cleared ground never grown back by the planted
> stands, W exact (27); and, since ET1, the books by relief - a holding's,
> an offer's and the centre's dry ground split flat, foothill, steep and very
> steep, and its shallow sea, counted in the same pass as the five areas and
> adding up to them plot for plot, all flat on a generated world, on Perth's
> window of the Earth's fixture and, where the file is named, on Medellin and
> Halifax (28); and, since BL1, the player's ground drafted into the office - a draft priced as
> an offer of that rectangle is, bought through the offers' own door with the same books, the
> offers its ground bit leaving the shelf and the rest standing as they were, never in the
> listing, the going rate or a save, re-priced with the month and dropped once the city owns
> ... (15 more lines in the source)

**Uses:** [LandManager](LandManager.md) (250), [CityLand](CityLand.md) (235), [LandParcel](LandParcel.md) (182), [Game](Game.md) (115), [World](World.md) (112), [Resource](Resource.md) (109), [LandMarket](LandMarket.md) (68), [LandMap](LandMap.md) (50), [LongPlaytest](LongPlaytest.md) (45), [Deposit](Deposit.md) (26), [LandGrid](LandGrid.md) (21), [LandQuickPicks](LandQuickPicks.md) (21), [Sectors](Sectors.md) (17), [PriceLevel](PriceLevel.md) (16), [GameFiles](GameFiles.md) (16), [LandDrawing](LandDrawing.md) (14), [OreView](OreView.md) (13), [MiningCheck](MiningCheck.md) (12), [Formats](Formats.md) (10), [CityNeeds](CityNeeds.md) (10), [Mining](Mining.md) (9), [EarthData](EarthData.md) (9), [BuildingsTemplate](BuildingsTemplate.md) (8), [Founding](Founding.md) (8), [MoneyAudit](MoneyAudit.md) (8), [ForeignAccounts](ForeignAccounts.md) (7), [Research](Research.md) (7), [GridOffers](GridOffers.md) (6), [EarthCheck](EarthCheck.md) (6), [GapFunding](GapFunding.md) (6)... and 24 more

**Used by (11):** [CoalMiningCheck](CoalMiningCheck.md), [CopperMiningCheck](CopperMiningCheck.md), [EarthTerrainCheck](EarthTerrainCheck.md), [FundingPageCheck](FundingPageCheck.md), [LandmassCheck](LandmassCheck.md), [LicenceFeesCheck](LicenceFeesCheck.md), [MapCheck](MapCheck.md), [MaterialsCheck](MaterialsCheck.md), [QuarryingCheck](QuarryingCheck.md), [SaveFileCheck](SaveFileCheck.md), [SulphideLeachCheck](SulphideLeachCheck.md)

## Sections

| line | section |
|---:|---|
| 119 | · 1. what the city starts with |
| 195 | · 2. allocating |
| 217 | · 3. filling up |
| 229 | · 4. releasing |
| 238 | · 5. the listing |
| 327 | · 5b. buying one |
| 395 | · 5c. a more crowded city pays more |
| 423 | · 5d. supply and demand inside the city |
| 499 | · 5e. iron in the ground |
| 575 | · 5f. the level rule |
| 673 | · 6. not affording it |
| 691 | · 7. selling |
| 715 | · 8. the player's price |
| 735 | · 9. reset |
| 750 | · 10. every building fits on a starting city |
| 824 | · 11. the price is a density policy |
| 882 | 10b. A COAL PLANT BUYS ITS GROUND (PW2, 2026-11-23) |
| 969 | LM1: THE FOUNDING'S WATER IS ONE PATCH (2026-11-11, Jerus's city 7.8 km |
| 1195 | 18. CROWDED, NOT BIG, AND THE DOLLAR'S OWN INFLATION (0.7.55) |
| 1318 | 12. LAND IS PRICED IN DOLLARS (0.7.6) |
| 1378 | 13. THE TWO WAYS TO PAY (0.7.6) |
| 1581 | 14. THE OFFICE IN SQUARE KILOMETRES (0.7.13) |
| 1611 | 24. THE UNITS THE PLAYER READS (0.7.68, batch M4) |
| 1674 | 15. SHORT OF THE PRICE: THE FUNDING PAGE (0.7.13) |
| 1803 | 16. THE NEXT N PLOTS, AT ONCE (0.7.13) |
| 1936 | 17. THE OFFICE'S OWN FIGURES, IN THE MODEL (0.7.26) |
| 2034 | · the grid's own tests (0.7.67) |
| 2082 | 19. THE LAND ON THE WORLD (0.7.57) |
| 2447 | 20. A CITY SAVED AND LOADED IS THE SAME LAND (0.7.57) |
| 2511 | 21. AN OLDER SAVE'S LAND IS CONVERTED (0.7.57) |
| 2641 | 22. THE TEST PLAYER KEEPS ITS GROUND AHEAD (0.7.58, batch J1d) |
| 2724 | 23. THE TEST PLAYER BUYS ITS IRON A WHOLE FIELD AT A TIME (0.7.64, batch L) |
| 2885 | 25. THE LEDGER WITH ZONES AND THE FOREST LAW (0.7.107, batch Z1) |
| 2931 | 26. THE GROUND BY TYPE (0.7.110, batch I1; docs/studies/spec-materials.md 2.4) |
| 3163 | 27. WHERE THE CUT AND THE CLEARING MEET (0.7.138, batch I9; |
| 3208 | 28. THE BOOKS BY RELIEF (ET1, spec-earth2-terrain 3.3) |
| 3407 | 29. THE PLAYER'S GROUND: A DRAFT BOUGHT AS AN OFFER IS (BL1) |
| 3773 | 30. THE ORE CARD, EVERY ORE (I13-L) |
| 3882 | 31. THE CENTRE'S STAMP (AP2) |
| 3923 | 32. WATER IN RECEIPTS AND BEST N STOPS AT DRY GROUND (LND1-A) |
| 4375 | 33. QUICK PICKS ON THE MAIN MAP AND NO HOUSES (LND1-B) |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 895 | `LandCheck.BLOCKS_AFTER_POWER_AND_WATER` | `9` | The blocks of the starting land's thirty that power and water leave, to the nearest block: nine (PW2: the Oil-Fired Plant's 30 acres and the water works' 800,000 sq ft). |
| 2093 | `LandCheck.IRON_IN_THE_GROUND` | `.0004 * PriceLevel.FACTOR` | Iron ore in the ground, a tonne in thousands: US$0.40, the land office's charge since 0.7.57, kept when ore fell to its world price (Jerus's D, 2026-10-08; 0.7.120). |
| 2537 | `LandCheck.RESEARCH` | `{ new Research("city600 m612", 906013741141069877L, 32_635_000, 10, 36200450....` | The three research saves' land (the autosaves at months 612, 2412 and 1851), and a city whose mines outnumber its sites. |
| 2639 | `LandCheck.DEAL` | `7` | Read by nothing since 0.7.67: the width of the bands section 19 tiled the plane with until then, 7 plots, which no offer was - the pieces are the holdings and the offers standing now. |
| 3885 | `LandCheck.DRY_KM2` | `1.0, MORE_KM2 = 4 * DRY_KM2` | The dry ground a section 31 city is founded on, in km2, and what a restatement draws it again to: four times as much, so more blocks. |

## Fields (state)

| line | field | says |
|---:|---|---|
| 84 | `static int fails` |  |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 82 | 4836 | **type** `public class LandCheck` | Verifies the land ledger: what the city owns, what it can allocate, what it charges, and that the three numbers never drift apart. |
| 86 | 7 | `static void check(String label, double actual, double expected)` |  |
| 94 | 4 | `static void assertTrue(String label, boolean ok)` |  |
| 99 | 4 | `static void report(String label, boolean ok, String detail)` |  |
| 105 | 5 | `static void near(String label, double actual, double expected, double relative)` | ...and to a part in `relative` of the expected figure (0.7.55): prices a ten-thousandth of a unit, where check()'s 1e-6 is no test. |
| 111 | 5 | `static void quietly(Runnable work)` |  |
| 117 | 764 | `public static void main(String[] args) throws Exception` |  |

### 10b. A COAL PLANT BUYS ITS GROUND (PW2, 2026-11-23) (lines 882-968)

| line | len | member | says |
|---:|---:|---|---|
| 897 | 71 | `static void coalBuysItsGround()` |  |

### LM1: THE FOUNDING'S WATER IS ONE PATCH (2026-11-11, Jerus's city 7.8 km (lines 969-1194)

| line | len | member | says |
|---:|---:|---|---|
| 987 | 3 | `static java.util.function.LongBinaryOperator painted(java.util.Map<Long, Long> map)` | A painted map of fresh plots a block (by CityLand.blockKey()), as CityLand.freshPatch() reads one. |
| 992 | 16 | `static boolean onePiece(java.util.Collection<Long> blocks)` | Whether the blocks (CityLand.blockKey()s) are one piece, each edge to edge with another. |
| 1010 | 5 | `static long freshOn(java.util.Collection<Long> blocks, java.util.Map<Long, Long> map)` | The fresh plots the blocks (CityLand.blockKey()s) hold on a map. |
| 1017 | 5 | `static boolean inSquareOfFirst(java.util.List<Long> blocks, long patch)` | Whether every block lies within `patch` blocks of the first, L-infinity: the square the patch grew in. |
| 1027 | 18 | `static long bestSquareHolds(java.util.Map<Long, Long> map, long patch)` | What the best patch on a map holds, worked out apart from the model: from each fresh block as a seed, the fresh blocks edge to edge with it inside its square of `patch` blocks, which is all a patch takes when no targe... |
| 1046 | 148 | `static void theFoundingsWaterIsOnePatch(CityLand opening, int r0)` |  |

### 18. CROWDED, NOT BIG, AND THE DOLLAR'S OWN INFLATION (0.7.55) (lines 1195-1317)

| line | len | member | says |
|---:|---:|---|---|
| 1211 | 80 | `static void crowdedNotBig()` |  |
| 1298 | 19 | `static LandManager timesOver(LandManager town, long k)` | A land office holding a city's land k times over, by its records (0.7.67): the town's blocks, holdings and offers, each holding's five areas and its forest's timber times k, and the figure times k - a copy K times ove... |

### 12. LAND IS PRICED IN DOLLARS (0.7.6) (lines 1318-1377)

| line | len | member | says |
|---:|---:|---|---|
| 1328 | 49 | `static void inDollars()` |  |

### 13. THE TWO WAYS TO PAY (0.7.6) (lines 1378-1580)

| line | len | member | says |
|---:|---:|---|---|
| 1389 | 6 | `static Game dollarCity(String label)` |  |
| 1396 | 5 | `static double[] moved(double[] before, double[] after)` |  |
| 1402 | 178 | `static void bothWays() throws Exception` |  |

### 14. THE OFFICE IN SQUARE KILOMETRES (0.7.13) (lines 1581-1610)

| line | len | member | says |
|---:|---:|---|---|
| 1589 | 21 | `static void inSquareKilometres()` |  |

### 24. THE UNITS THE PLAYER READS (0.7.68, batch M4) (lines 1611-1673)

| line | len | member | says |
|---:|---:|---|---|
| 1622 | 43 | `static void inThePlayersUnits()` |  |
| 1667 | 6 | `static boolean readsAs(String words, double squareMetres)` | Whether words like "7,430 m2" or "0.0301 km2" read `squareMetres` to half a percent, never as nothing. |

### 15. SHORT OF THE PRICE: THE FUNDING PAGE (0.7.13) (lines 1674-1802)

| line | len | member | says |
|---:|---:|---|---|
| 1689 | 113 | `static void whenShort() throws Exception` |  |

### 16. THE NEXT N PLOTS, AT ONCE (0.7.13) (lines 1803-1935)

| line | len | member | says |
|---:|---:|---|---|
| 1818 | 117 | `static void severalAtOnce() throws Exception` |  |

### 17. THE OFFICE'S OWN FIGURES, IN THE MODEL (0.7.26) (lines 1936-2033)

| line | len | member | says |
|---:|---:|---|---|
| 1951 | 70 | `static void theOfficesFigures()` |  |
| 2023 | 10 | `static java.util.List<LandParcel> handMade(double[] perSqFt, double[] sizes, int n)` | A listing of `n` offers by hand: dry ground of each size at its dollars a square foot, ids from 1, each in its own place on no ground of the grid, no ore. |

### the grid's own tests (0.7.67) (lines 2034-2081)

| line | len | member | says |
|---:|---:|---|---|
| 2037 | 3 | `static boolean touchesOwned(LandGrid g, LandParcel p)` | Whether an offer's rectangle holds or borders ground the city owns (GridCheck.touches()). |
| 2042 | 17 | `static double[] recountOn(CityLand land, Resource kind, java.util.function.BiPredicate<Long, Long> on)` | Every field of a resource whose centre plot passes `on`, within the nine cells round a city's site and its owned box's: its sites and amount, whole - read off the world's cells. |
| 2061 | 3 | `static double[] offerFields(CityLand land, LandParcel offer, Resource kind)` | An offer's fields of one resource, recounted from the world: every field whose centre plot is one of its rectangle's free plots, whole (spec-land star 12 on the grid). |
| 2066 | 15 | `static double[] freePlotsCounted(CityLand land, LandParcel p)` | An offer's five areas counted again, plot by plot from the world's tiles: the plots of its rectangle the city does not own (0.7.67, the books to the plot). |

### 19. THE LAND ON THE WORLD (0.7.57) (lines 2082-2446)

| line | len | member | says |
|---:|---:|---|---|
| 2095 | 351 | `static void onTheWorld()` |  |

### 20. A CITY SAVED AND LOADED IS THE SAME LAND (0.7.57) (lines 2447-2510)

| line | len | member | says |
|---:|---:|---|---|
| 2457 | 53 | `static void savedAndLoaded() throws Exception` |  |

### 21. AN OLDER SAVE'S LAND IS CONVERTED (0.7.57) (lines 2511-2640)

| line | len | member | says |
|---:|---:|---|---|
| 2534 | 1 | **type** `record Research(String name, long seed, double landOwned, int ironSites, double ironTonnes, int mines)` | One research city's land as its save carries it: its name, its world's seed, its square feet, iron sites and tonnes, and its Iron Mines. |
| 2544 | 35 | `static void converted() throws Exception` |  |
| 2581 | 18 | `static Deposit nearestUnowned(CityLand land, Resource kind)` | The iron field nearest a city's site, in the nine cells round it, whose centre the city does not own; null when none. |
| 2601 | 19 | `static Deposit nearestOnDryGround(CityLand land, Resource kind)` | The field of a resource nearest a city's site, in the nine cells round it, whose centre plot is dry ground and not the city's (0.7.99): where foundedOn() puts a fixture's city. |
| 2630 | 7 | `static LandManager foundedOn(long x, long y)` | A land office whose city is founded on the default world at plot (x, y) rather than its founding site (0.7.99, batch W1): a centre of whole blocks round it holding a new city's dry ground (CityLand.found()), nothing t... |

### 22. THE TEST PLAYER KEEPS ITS GROUND AHEAD (0.7.58, batch J1d) (lines 2641-2723)

| line | len | member | says |
|---:|---:|---|---|
| 2655 | 68 | `static void groundKeptAhead()` |  |

### 23. THE TEST PLAYER BUYS ITS IRON A WHOLE FIELD AT A TIME (0.7.64, batch L) (lines 2724-2884)

| line | len | member | says |
|---:|---:|---|---|
| 2754 | 92 | `static void ironAWholeFieldAtATime()` |  |
| 2853 | 3 | `static void ironPays(Game g)` | WN3: iron ore at the goods' literal band (Good.worldImportPrice(), worldExportPrice()), set on its market by hand as CopperRefiningCheck sets copper's. |
| 2858 | 11 | `static Game ironListed(String label)` | A new city at 1.6 to the dollar grown, by hand, toward the iron field nearest its site (nearestUnowned(); its founding field until 0.7.98) - the offer nearest it each time - until an offer holds iron. |
| 2871 | 13 | `static double[] recount(CityLand land, Resource kind, double out, java.util.function.BiPredicate<Double, Double> in)` | Every field of a resource centred within `out` plots of a city's site (L-infinity) whose centre, seen from the site, passes `in`: its sites and its amount, whole - read off the world's cells, with none of CityLand's s... |

### 25. THE LEDGER WITH ZONES AND THE FOREST LAW (0.7.107, batch Z1) (lines 2885-2930)

| line | len | member | says |
|---:|---:|---|---|
| 2896 | 34 | `static void zonesOnTheLedger()` |  |

### 26. THE GROUND BY TYPE (0.7.110, batch I1; docs/studies/spec-materials.md 2.4) (lines 2931-3162)

| line | len | member | says |
|---:|---:|---|---|
| 2953 | 196 | `static void byType()` |  |
| 3151 | 10 | `static boolean wByType(LandManager land)` | Unowned + the remaining by type + E by type is the world's total, every resource, to the tonne. |

### 27. WHERE THE CUT AND THE CLEARING MEET (0.7.138, batch I9; (lines 3163-3207)

| line | len | member | says |
|---:|---:|---|---|
| 3175 | 31 | `static void cutAndCleared()` |  |

### 28. THE BOOKS BY RELIEF (ET1, spec-earth2-terrain 3.3) (lines 3208-3406)

| line | len | member | says |
|---:|---:|---|---|
| 3232 | 17 | `static long[] reliefCounted(CityLand land, long x0, long y0, long x1, long y1, java.util.function.BiPredicate<Long, Long> counted)` | Plots by relief counted by another road: {flat, foothill, steep, very steep, shallow sea, dry, sea} over the plots of [x0, x1) x [y0, y1) that `counted` takes - World.terrainAt() and reliefAt() a plot at a time. |
| 3251 | 8 | `static boolean booked(double[] relief, double dryKm2, double seaKm2, long[] counted)` | Whether a record's relief figures (flat to shallow, km2) are the plots counted again, to the bit, add up to its dry area, and its shallow sea lies in its sea. |
| 3261 | 3 | `static int hilly(double[] relief)` | 1 where a relief record holds foothill or steeper ground. |
| 3270 | 32 | `static int[] reliefBooks(String name, CityLand land, java.util.List<LandParcel> offers)` | One city's books by relief held to the plots: the centre's, each purchase's (over the plots the grid gives that holding), the total's, and each of `offers` (over the plots of its rectangle no holding owns). |
| 3308 | 33 | `static void handBuy(CityLand land, int hills, int shallow)` | Holdings bought by hand on the Earth: windows of 16 x 16 plots round the founding site that hold the most foothill or steeper ground (`hills`) or the most shallow sea (`shallow`), the best that leave the ground they t... |
| 3342 | 44 | `static void byRelief() throws Exception` |  |
| 3392 | 14 | `static void earthRelief(String name, World.Key key, boolean coast, boolean steep)` | An Earth city's books by relief held to the plots: a land office's centre and its twenty-four offers as it lists them, then a city founded the same way with holdings bought by hand where the ground has hills (and shal... |

### 29. THE PLAYER'S GROUND: A DRAFT BOUGHT AS AN OFFER IS (BL1) (lines 3407-3772)

| line | len | member | says |
|---:|---:|---|---|
| 3427 | 3 | `static long[] rectOf(LandParcel p)` | An offer's rectangle as plots {x0, y0, x1, y1}. |
| 3432 | 3 | `static long plotsOf(LandParcel p)` | An offer's rectangle in plots. |
| 3437 | 7 | `static boolean sameGround(LandParcel a, LandParcel b)` | Whether two parcels hold the same ground to the plot's figures: the five areas, the sites and amounts of every resource. |
| 3446 | 11 | `static java.util.Set<Integer> bittenBy(CityLand land, java.util.List<LandParcel> listing, long[] r)` | The standing offers whose free ground the rectangle meets, counted plot by plot: what a draft of it must take off the shelf. |
| 3458 | 314 | `static void playersGround() throws Exception` |  |

### 30. THE ORE CARD, EVERY ORE (I13-L) (lines 3773-3881)

| line | len | member | says |
|---:|---:|---|---|
| 3776 | 6 | `static Object landScreen(Game g) throws ReflectiveOperationException` | The land office's screen on the interface bound to the city (no window), by reflection, as ZoningViewCheck reaches Policy's: its `ore()` and `otherOres()` words. |
| 3784 | 5 | `static Object component(Object record, String name) throws ReflectiveOperationException` | A package-private record's component, by name: the card's words are the ui package's own. |
| 3791 | 7 | `static java.util.Map<String, Object> otherOres(Object screen) throws ReflectiveOperationException` | The screen's other-ore lines, by name: {name -> record}. |
| 3799 | 5 | `static Object ironLine(Object screen) throws ReflectiveOperationException` |  |
| 3805 | 69 | `static void theOreCard() throws Exception` |  |
| 3876 | 5 | `static boolean listingsAlike(java.util.List<LandParcel> a, java.util.List<LandParcel> b)` | Whether two shelves hold the same offers, field for field, in the same order. |

### 31. THE CENTRE'S STAMP (AP2) (lines 3882-3922)

| line | len | member | says |
|---:|---:|---|---|
| 3887 | 35 | `static void theCentresStamp()` |  |

### 32. WATER IN RECEIPTS AND BEST N STOPS AT DRY GROUND (LND1-A) (lines 3923-4374)

| line | len | member | says |
|---:|---:|---|---|
| 3926 | 11 | `static String captureOut(Runnable work)` | Captures System.out while `work` runs, for checking GameLog.note() lines beside getLastLandReceipt(). |
| 3939 | 36 | `static Game coastalShelfCity(String label)` | A coastal city on the default world pushed outward to the sea until its shelf holds dry-only, mixed and at least three water-only offers. |
| 3976 | 8 | `static Object screenNext(Object screen, int askCount) throws ReflectiveOperationException` |  |
| 3985 | 9 | `static String screenBestEmptyLine(Object screen)` |  |
| 3996 | 3 | `static boolean saysZeroArea(String s)` | True when `s` writes a standalone "0 m²" (never matching "900 m²" or "1,800 m²"). |
| 4000 | 374 | `static void waterReceiptsAndBestDry() throws Exception` |  |

### 33. QUICK PICKS ON THE MAIN MAP AND NO HOUSES (LND1-B) (lines 4375-4917)

| line | len | member | says |
|---:|---:|---|---|
| 4377 | 454 | `static void quickPicksAndNoHouses() throws Exception` |  |
| 4833 | 26 | `private static java.util.List<Integer> pickLShapeDrafts(Game g)` | Picks 3 connected blocks forming an L-shape (2 separate draft rectangles) on the city's frontier. |
| 4861 | 28 | `private static java.util.List<Integer> pickOfferPlusDraft(Game g)` | Picks a standing offer plus one adjacent draft block (1 positive id + 1 negative draft id). |
| 4890 | 14 | `private static java.util.List<Long> findFrontierForTest(CityLand land, int level)` |  |
| 4905 | 5 | `private static double totalDebtPrincipal(Game g)` |  |
| 4911 | 5 | `static<T> T quietly(java.util.function.Supplier<T> work, boolean quiet)` |  |

