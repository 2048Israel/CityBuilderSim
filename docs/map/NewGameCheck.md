# NewGameCheck.java - 1,948 lines · 38 methods · 10 constants · harnesses

`ham/citybuildersim/NewGameCheck.java` - generated 2026-12-16 by CodeMap; line numbers are as of that run.

> Does "Start New Game" actually start a new game?
> 
> Plays a city hard, calls newGame(), and compares the result field by field
> against a Game that has never been played at all. Anything that differs is the
> previous city's fingerprints on a fresh one.
> 
> WHY THIS IS A LIST OF FIELDS AND NOT A LIST OF ASSERTIONS
> 
> The bug this exists for was not that someone reset the wrong thing. It was
> that resetGame() cleared the fields somebody had remembered to add to it, and
> the list had fallen twenty-three fields behind - a new city inherited $81,777k
> of construction cash, $15,402k of business debt, 1,868 units of the previous
> city's food, and 122 months of someone else's graph history.
> 
> A test that checks the same handful of things the reset already handled would
> have passed throughout. So this sweeps everything it can reach and fails on
> ANY difference, including fields that do not exist yet.
> 
> AND WHAT A CITY IS FOUNDED WITH (0.7.10), sections 6-11: since Start New
> Game founds a city from a record - its name, its money, a treasury, a vault
> and a world (Founding) - the same question is asked of every door into a
> city, and of the endowment's job against the catalogue's own costs. The
> list is in the section's banner, FOUNDING A CITY.
> 
> AND WHAT A PLAYER'S CITY FOUNDS WITH (0.7.13), section 12: the dial on the
> autopilot and the treasury rolling what falls due - by both of the
> founding screen's doors - while a city built bare keeps the hand on the
> dial and rolls nothing, and a save keeps whatever it saved.
> 
> AND THE GROUND IT STANDS ON (0.7.56), section 13: the world's seed is part
> of the founding record - the defaults' and every preset's the default
> world, a chosen one carried into the city and its World, kept by a save,
> derived the same way every time for a save from before it, and left behind
> by Start New Game; the founding screen's dice and typed seed.
> 
> AND THE REAL EARTH (0.7.121), section 14: a founding's world may be the
> Earth round a spot - its kind, latitude, longitude and data on the record,
> carried into the city's World and land, kept by a save; a spot the founding
> card refuses is a problem the game will not found; Start New Game after an
> Earth city founds on the default generated world.
> 
> AND A NEW CITY AFTER A REFORMED ONE (0.8.10, batch FX4), section 15: New
> Game in the window of a city whose currency was reformed founds at unit 1,
> and over two years reads the parity and the rate a city never reformed
> reads.
> 
> AND THE NAME ON THE FOUND-A-CITY PAGE (FN1, 2026-10-30), section 16: the
> name field opens blank, a place searched fills it unless the player has
> typed a name, and a blank name is the model's refusal.
> 
> AND EVERY FIELD OF THE GAME (NGR1, 2026-11-30), sections 17-19: section 3
> reads what its snapshot names, and 104 fields it does not name stood in the
> next city. A founding after each kind of life - a press, five years, a load,
> a failed bank, a month that threw, a reform, another standard, another money
> and world - has every field of a fresh game's, its objects' too, and is it
> for two months to the bit (17); a field new to the game is put back unless it
> says it outlives the city, with its reason (18); and the window keeps of a
> city what is named as the window's own (19).
> 
> FS17 (the flaky-suite sweep): section 2's used city is made used by hand
> ... (6 more lines in the source)

**Uses:** [Game](Game.md) (180), [Founding](Founding.md) (162), [Currency](Currency.md) (42), [WorldEconomy](WorldEconomy.md) (27), [SaveFileCheck](SaveFileCheck.md) (17), [World](World.md) (13), [FoundingName](FoundingName.md) (10), [GameFiles](GameFiles.md) (9), [Nations](Nations.md) (8), [Rollover](Rollover.md) (7), [MoneyAudit](MoneyAudit.md) (6), [EarthData](EarthData.md) (6), [SavedHistory](SavedHistory.md) (6), [ForeignAccounts](ForeignAccounts.md) (5), [DebtQuote](DebtQuote.md) (5), [SavedTimeline](SavedTimeline.md) (5), [Auction](Auction.md) (4), [EarthCheck](EarthCheck.md) (4), [Denomination](Denomination.md) (4), [BuildingsTemplate](BuildingsTemplate.md) (3), [Sector](Sector.md) (3), [LongTermBond](LongTermBond.md) (3), [EarthSite](EarthSite.md) (3), [DataSave](DataSave.md) (3), [UserInterface](UserInterface.md) (3), [Good](Good.md) (2), [HistorySave](HistorySave.md) (2), [ClockPace](ClockPace.md) (2), [EconomyManager](EconomyManager.md) (1), [PopulationManager](PopulationManager.md) (1)... and 17 more

**Used by (7):** [FirstHourCheck](FirstHourCheck.md), [HistoricalLicenceCheck](HistoricalLicenceCheck.md), [LicenceFeesCheck](LicenceFeesCheck.md), [MapHooksCheck](MapHooksCheck.md), [PublicLicenceCheck](PublicLicenceCheck.md), [ReadPathCheck](ReadPathCheck.md), [SaveFileCheck](SaveFileCheck.md)

## Sections

| line | section |
|---:|---|
| 291 | · 1. what a city that never existed looks like |
| 308 | · 2. live in one, hard |
| 409 | · 3. start a new one |
| 430 | · 4. and it is actually playable |
| 456 | · 5. a new game after a LOAD, too |
| 501 | · 6-11. FOUNDING A CITY (0.7.10) |
| 504 | · 12. THE DIAL AND THE ROLLOVER A PLAYER FOUNDS WITH (0.7.13) |
| 507 | · 13. THE GROUND IT STANDS ON (0.7.56) |
| 510 | · 14. THE REAL EARTH (0.7.121) |
| 513 | · 15. A NEW CITY AFTER A REFORMED ONE (FX4) |
| 516 | · 16. THE NAME ON THE FOUND-A-CITY PAGE (FN1) |
| 519 | · 17-19. A FOUNDING FINDS NO OTHER CITY (NGR1) |
| 530 | 6-11. FOUNDING A CITY (0.7.10) |
| 566 | · · 6 |
| 709 | · · 7 |
| 762 | · · 8 |
| 817 | · · 9 |
| 834 | · · 10 |
| 865 | · · 11 |
| 1078 | 12. THE DIAL AND THE ROLLOVER A PLAYER FOUNDS WITH (0.7.13) |
| 1168 | 13. THE GROUND IT STANDS ON (0.7.56, batch J1a) |
| 1268 | 14. THE REAL EARTH (0.7.121, batch E4; the project's spec-earth.md 2 |
| 1368 | 15. A NEW CITY AFTER A REFORMED ONE (FX4, 2026-10-19) |
| 1406 | 16. THE NAME ON THE FOUND-A-CITY PAGE (FN1, 2026-10-30). Jerus: "remove |
| 1484 | 17. A FOUNDING FINDS NO OTHER CITY (NGR1, 2026-11-30) |
| 1727 | 18. A FIELD THAT DOES NOT SAY IT OUTLIVES THE CITY IS PUT BACK (NGR1) |
| 1792 | 19. WHAT THE WINDOW KEEPS OF A CITY (NGR1) |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 284 | `NewGameCheck.USED_HOUSES` | `120` | The Houses the used city is founded with (0.7.113; 200 until then): fewer than its people need, so its landlords build and borrow. |
| 1354 | `NewGameCheck.REAL_OUT` | `System.out` |  |
| 1355 | `NewGameCheck.QUIET` | `new java.io.PrintStream(java.io.OutputStream.nullOutputStream())` |  |
| 1381 | `NewGameCheck.AFTER_REFORM_MONTHS` | `24` |  |
| 1383 | `NewGameCheck.AFTER_REFORM_BAND` | `0.05` | How far apart, as a ratio, the two cities' parity and rate may sit: the runaway put them a hundredfold apart. |
| 1501 | `NewGameCheck.USED_SLOT` | `10` |  |
| 1503 | `NewGameCheck.FIVE_YEARS` | `60, A_YEAR_ON = 13` | How long section 17's longest life is, months; and the short ones, which is past a year's close. |
| 1776 | `NewGameCheck.POISON` | `77` |  |
| 1804 | `NewGameCheck.WINDOWS` | `new LinkedHashMap<>()` | The window's own, each by who holds it and its name; the first word says which kind. |
| 1849 | `NewGameCheck.SHOWN` | `new LinkedHashMap<>()` | The same of the parts only a window shown has - its frame, the alerts' row, the needs, the map, its card and lit set (UX2-UX5, MWT1) - which MapHooksCheck 10 reads in one. |

## Fields (state)

| line | field | says |
|---:|---|---|
| 78 | `static int fails` |  |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 76 | 1873 | **type** `public class NewGameCheck` | Does "Start New Game" actually start a new game? |
| 80 | 4 | `static void assertTrue(String label, boolean ok)` |  |
| 85 | 6 | `static BuildingsTemplate template(Game game, String name)` |  |
| 93 | 189 | `static Map<String, Double> snapshot(Game g)` | Everything a previous city could possibly leave behind. |
| 286 | 243 | `public static void main(String[] args) throws Exception` |  |

### 6-11. FOUNDING A CITY (0.7.10) (lines 530-1077)

| line | len | member | says |
|---:|---:|---|---|
| 564 | 347 | `static void founding(GameFiles files) throws Exception` |  |
| 916 | 138 | `static void endowmentBuysAndBorrows(GameFiles files, Founding.Buys buys, Nations.Path path) throws Exception` | Section 11's village and (c), the water plant's bond, on one path of the founding (EP2: Random and Historical, both at Nations.DEFAULT_SEED). |
| 1056 | 4 | `static double cost(Founding.Buys buys, String name)` | A first work's invoice, by name. |
| 1062 | 8 | `static boolean isDefault(Game g)` | Everything a founding on the defaults is, and nothing a previous city was. |
| 1072 | 5 | `static boolean audited(Game g)` | The month's money audit closed, and nothing moved after it struck - LongPlaytest's two tests. |

### 12. THE DIAL AND THE ROLLOVER A PLAYER FOUNDS WITH (0.7.13) (lines 1078-1167)

| line | len | member | says |
|---:|---:|---|---|
| 1101 | 66 | `static void theDialAndTheRollover(GameFiles files) throws Exception` |  |

### 13. THE GROUND IT STANDS ON (0.7.56, batch J1a) (lines 1168-1267)

| line | len | member | says |
|---:|---:|---|---|
| 1185 | 82 | `static void theWorldsSeed(GameFiles files) throws Exception` |  |

### 14. THE REAL EARTH (0.7.121, batch E4; the project's spec-earth.md 2 (lines 1268-1367)

| line | len | member | says |
|---:|---:|---|---|
| 1287 | 59 | `static void theRealEarth(GameFiles files) throws Exception` |  |
| 1347 | 6 | `static void close(String label, double actual, double expected, double tol)` |  |
| 1358 | 4 | `static<T> T quietly(java.util.function.Supplier<T> work)` | Runs a piece of the city with the game's own narration off. |
| 1363 | 4 | `static void quietly(Runnable work)` |  |

### 15. A NEW CITY AFTER A REFORMED ONE (FX4, 2026-10-19) (lines 1368-1405)

| line | len | member | says |
|---:|---:|---|---|
| 1385 | 20 | `static void aNewCityAfterAReform(GameFiles files)` |  |

### 16. THE NAME ON THE FOUND-A-CITY PAGE (FN1, 2026-10-30). Jerus: "remove (lines 1406-1483)

| line | len | member | says |
|---:|---:|---|---|
| 1414 | 69 | `static void theNameOnThePage() throws Exception` |  |

### 17. A FOUNDING FINDS NO OTHER CITY (NGR1, 2026-11-30) (lines 1484-1726)

| line | len | member | says |
|---:|---:|---|---|
| 1506 | 6 | `static java.util.Set<String> kept()` | The fields a founding leaves standing, whole: each says why at its declaration. |
| 1514 | 8 | `static void town(Game g)` | A town of three hundred homes: its shops sell, its plants burn, its bank lends. |
| 1523 | 62 | `static void aFoundingFindsNoOtherCity(Path root) throws Exception` |  |
| 1587 | 15 | `static void after(Path root, String said, Founding lived, Founding next, java.util.function.Consumer<Game> life, java.util.func...` | One life lived in a game, and the founding after it beside the same founding in a game of its own. |
| 1604 | 28 | `static void standsAsFresh(String said, Game fresh, Game used) throws Exception` | Every field of the two games but the kept, then two months of each. |
| 1634 | 11 | `static com.google.gson.JsonElement saveOf(Game g) throws Exception` | Independent foundings' saves, apart from their distinct founded-city identities. |
| 1647 | 9 | **type** `record FoundingIdentity(String cityId, String timelineId, String pairToken, DataSave city, HistorySave hist...` | Captured without asking writeSession(), whose getter would create the session being checked. |
| 1649 | 6 | `boolean replaces(FoundingIdentity previous)` _(in NewGameCheck.FoundingIdentity)_ |  |
| 1657 | 14 | `static FoundingIdentity foundingIdentity(Game g)` |  |
| 1672 | 5 | `static boolean uuid(String value)` |  |
| 1678 | 4 | `static String writtenToken(Game g, int slot) throws java.io.IOException` |  |
| 1684 | 17 | `static boolean nativeFoundingPair(Game g, int slot, FoundingIdentity identity, String previousToken, com.google.gson.JsonObject...` | The existing real write must prove the identity metadata omitted by the figure comparison. |
| 1702 | 4 | `static void none(String label, java.util.List<String> off)` |  |
| 1707 | 9 | `static Object read(Object o, String field)` |  |
| 1717 | 9 | `static void put(Object o, String field, Object value)` |  |

### 18. A FIELD THAT DOES NOT SAY IT OUTLIVES THE CITY IS PUT BACK (NGR1) (lines 1727-1791)

| line | len | member | says |
|---:|---:|---|---|
| 1736 | 39 | `static void everyFieldIsPutBack(Path root) throws Exception` |  |
| 1779 | 12 | `static Object poison(Class<?> type, Object was)` | A value no city has, for a number, a flag, a word or a choice; null for an object. |

### 19. WHAT THE WINDOW KEEPS OF A CITY (NGR1) (lines 1792-1948)

| line | len | member | says |
|---:|---:|---|---|
| 1805 | 1 | `static void windows(String kind, String...names)` |  |
| 1806 | 41 | `static { ... }` |  |
| 1850 | 1 | `static void shown(String kind, String...names)` |  |
| 1851 | 18 | `static { ... }` |  |
| 1870 | 62 | `static void theWindowKeepsItsOwn(Path root) throws Exception` |  |
| 1934 | 6 | `static boolean aScreens(Object o)` | A part of the window that holds something of its own: a tab, a page of one, its chips, the clock's pace. |
| 1941 | 7 | `static void cleanUp(Path root)` |  |

