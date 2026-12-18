# NewGameCheck.java - 2,066 lines · 41 methods · 10 constants · harnesses

`ham/citybuildersim/NewGameCheck.java` - generated 2026-12-18 by CodeMap; line numbers are as of that run.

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

**Uses:** [Game](Game.md) (194), [Founding](Founding.md) (168), [Currency](Currency.md) (48), [WorldEconomy](WorldEconomy.md) (27), [SaveFileCheck](SaveFileCheck.md) (17), [Nations](Nations.md) (14), [World](World.md) (13), [GameFiles](GameFiles.md) (10), [FoundingName](FoundingName.md) (10), [TaxPolicy](TaxPolicy.md) (9), [Denomination](Denomination.md) (8), [Rollover](Rollover.md) (7), [ForeignAccounts](ForeignAccounts.md) (6), [MoneyAudit](MoneyAudit.md) (6), [EarthData](EarthData.md) (6), [SavedHistory](SavedHistory.md) (6), [DebtQuote](DebtQuote.md) (5), [SavedTimeline](SavedTimeline.md) (5), [Auction](Auction.md) (4), [EarthCheck](EarthCheck.md) (4), [BuildingsTemplate](BuildingsTemplate.md) (3), [Sector](Sector.md) (3), [WorldData](WorldData.md) (3), [FoundingMoney](FoundingMoney.md) (3), [LongTermBond](LongTermBond.md) (3), [EarthSite](EarthSite.md) (3), [DataSave](DataSave.md) (3), [UserInterface](UserInterface.md) (3), [Good](Good.md) (2), [HistorySave](HistorySave.md) (2)... and 21 more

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
| 517 | · 16. THE NAME ON THE FOUND-A-CITY PAGE (FN1) |
| 520 | · 17-19. A FOUNDING FINDS NO OTHER CITY (NGR1) |
| 531 | 6-11. FOUNDING A CITY (0.7.10) |
| 567 | · · 6 |
| 710 | · · 7 |
| 763 | · · 8 |
| 834 | · · 9 |
| 851 | · · 10 |
| 882 | · · 11 |
| 1095 | 12. THE DIAL AND THE ROLLOVER A PLAYER FOUNDS WITH (0.7.13) |
| 1185 | 13. THE GROUND IT STANDS ON (0.7.56, batch J1a) |
| 1285 | 14. THE REAL EARTH (0.7.121, batch E4; the project's spec-earth.md 2 |
| 1385 | 15. A NEW CITY AFTER A REFORMED ONE (FX4, 2026-10-19) |
| 1518 | 16. THE NAME ON THE FOUND-A-CITY PAGE (FN1, 2026-10-30). Jerus: "remove |
| 1596 | 17. A FOUNDING FINDS NO OTHER CITY (NGR1, 2026-11-30) |
| 1839 | 18. A FIELD THAT DOES NOT SAY IT OUTLIVES THE CITY IS PUT BACK (NGR1) |
| 1904 | 19. WHAT THE WINDOW KEEPS OF A CITY (NGR1) |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 284 | `NewGameCheck.USED_HOUSES` | `120` | The Houses the used city is founded with (0.7.113; 200 until then): fewer than its people need, so its landlords build and borrow. |
| 1371 | `NewGameCheck.REAL_OUT` | `System.out` |  |
| 1372 | `NewGameCheck.QUIET` | `new java.io.PrintStream(java.io.OutputStream.nullOutputStream())` |  |
| 1398 | `NewGameCheck.AFTER_REFORM_MONTHS` | `24` |  |
| 1400 | `NewGameCheck.AFTER_REFORM_BAND` | `0.05` | How far apart, as a ratio, the two cities' parity and rate may sit: the runaway put them a hundredfold apart. |
| 1613 | `NewGameCheck.USED_SLOT` | `10` |  |
| 1615 | `NewGameCheck.FIVE_YEARS` | `60, A_YEAR_ON = 13` | How long section 17's longest life is, months; and the short ones, which is past a year's close. |
| 1888 | `NewGameCheck.POISON` | `77` |  |
| 1916 | `NewGameCheck.WINDOWS` | `new LinkedHashMap<>()` | The window's own, each by who holds it and its name; the first word says which kind. |
| 1967 | `NewGameCheck.SHOWN` | `new LinkedHashMap<>()` | The same of the parts only a window shown has - its frame, the alerts' row, the needs, the map, its card and lit set (UX2-UX5, MWT1) - which MapHooksCheck 10 reads in one. |

## Fields (state)

| line | field | says |
|---:|---|---|
| 78 | `static int fails` |  |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 76 | 1991 | **type** `public class NewGameCheck` | Does "Start New Game" actually start a new game? |
| 80 | 4 | `static void assertTrue(String label, boolean ok)` |  |
| 85 | 6 | `static BuildingsTemplate template(Game game, String name)` |  |
| 93 | 189 | `static Map<String, Double> snapshot(Game g)` | Everything a previous city could possibly leave behind. |
| 286 | 244 | `public static void main(String[] args) throws Exception` |  |

### 6-11. FOUNDING A CITY (0.7.10) (lines 531-1094)

| line | len | member | says |
|---:|---:|---|---|
| 565 | 363 | `static void founding(GameFiles files) throws Exception` |  |
| 933 | 138 | `static void endowmentBuysAndBorrows(GameFiles files, Founding.Buys buys, Nations.Path path) throws Exception` | Section 11's village and (c), the water plant's bond, on one path of the founding (EP2: Random and Historical, both at Nations.DEFAULT_SEED). |
| 1073 | 4 | `static double cost(Founding.Buys buys, String name)` | A first work's invoice, by name. |
| 1079 | 8 | `static boolean isDefault(Game g)` | Everything a founding on the defaults is, and nothing a previous city was. |
| 1089 | 5 | `static boolean audited(Game g)` | The month's money audit closed, and nothing moved after it struck - LongPlaytest's two tests. |

### 12. THE DIAL AND THE ROLLOVER A PLAYER FOUNDS WITH (0.7.13) (lines 1095-1184)

| line | len | member | says |
|---:|---:|---|---|
| 1118 | 66 | `static void theDialAndTheRollover(GameFiles files) throws Exception` |  |

### 13. THE GROUND IT STANDS ON (0.7.56, batch J1a) (lines 1185-1284)

| line | len | member | says |
|---:|---:|---|---|
| 1202 | 82 | `static void theWorldsSeed(GameFiles files) throws Exception` |  |

### 14. THE REAL EARTH (0.7.121, batch E4; the project's spec-earth.md 2 (lines 1285-1384)

| line | len | member | says |
|---:|---:|---|---|
| 1304 | 59 | `static void theRealEarth(GameFiles files) throws Exception` |  |
| 1364 | 6 | `static void close(String label, double actual, double expected, double tol)` |  |
| 1375 | 4 | `static<T> T quietly(java.util.function.Supplier<T> work)` | Runs a piece of the city with the game's own narration off. |
| 1380 | 4 | `static void quietly(Runnable work)` |  |

### 15. A NEW CITY AFTER A REFORMED ONE (FX4, 2026-10-19) (lines 1385-1517)

| line | len | member | says |
|---:|---:|---|---|
| 1402 | 20 | `static void aNewCityAfterAReform(GameFiles files)` |  |
| 1424 | 67 | `static void foundingRates(GameFiles files)` | CUR2. |
| 1492 | 9 | `static Map<String, Double> openingFigures(Game g)` |  |
| 1503 | 14 | `static boolean openingMoney(String key)` | The founding record itself is in base dollars. |

### 16. THE NAME ON THE FOUND-A-CITY PAGE (FN1, 2026-10-30). Jerus: "remove (lines 1518-1595)

| line | len | member | says |
|---:|---:|---|---|
| 1526 | 69 | `static void theNameOnThePage() throws Exception` |  |

### 17. A FOUNDING FINDS NO OTHER CITY (NGR1, 2026-11-30) (lines 1596-1838)

| line | len | member | says |
|---:|---:|---|---|
| 1618 | 6 | `static java.util.Set<String> kept()` | The fields a founding leaves standing, whole: each says why at its declaration. |
| 1626 | 8 | `static void town(Game g)` | A town of three hundred homes: its shops sell, its plants burn, its bank lends. |
| 1635 | 62 | `static void aFoundingFindsNoOtherCity(Path root) throws Exception` |  |
| 1699 | 15 | `static void after(Path root, String said, Founding lived, Founding next, java.util.function.Consumer<Game> life, java.util.func...` | One life lived in a game, and the founding after it beside the same founding in a game of its own. |
| 1716 | 28 | `static void standsAsFresh(String said, Game fresh, Game used) throws Exception` | Every field of the two games but the kept, then two months of each. |
| 1746 | 11 | `static com.google.gson.JsonElement saveOf(Game g) throws Exception` | Independent foundings' saves, apart from their distinct founded-city identities. |
| 1759 | 9 | **type** `record FoundingIdentity(String cityId, String timelineId, String pairToken, DataSave city, HistorySave hist...` | Captured without asking writeSession(), whose getter would create the session being checked. |
| 1761 | 6 | `boolean replaces(FoundingIdentity previous)` _(in NewGameCheck.FoundingIdentity)_ |  |
| 1769 | 14 | `static FoundingIdentity foundingIdentity(Game g)` |  |
| 1784 | 5 | `static boolean uuid(String value)` |  |
| 1790 | 4 | `static String writtenToken(Game g, int slot) throws java.io.IOException` |  |
| 1796 | 17 | `static boolean nativeFoundingPair(Game g, int slot, FoundingIdentity identity, String previousToken, com.google.gson.JsonObject...` | The existing real write must prove the identity metadata omitted by the figure comparison. |
| 1814 | 4 | `static void none(String label, java.util.List<String> off)` |  |
| 1819 | 9 | `static Object read(Object o, String field)` |  |
| 1829 | 9 | `static void put(Object o, String field, Object value)` |  |

### 18. A FIELD THAT DOES NOT SAY IT OUTLIVES THE CITY IS PUT BACK (NGR1) (lines 1839-1903)

| line | len | member | says |
|---:|---:|---|---|
| 1848 | 39 | `static void everyFieldIsPutBack(Path root) throws Exception` |  |
| 1891 | 12 | `static Object poison(Class<?> type, Object was)` | A value no city has, for a number, a flag, a word or a choice; null for an object. |

### 19. WHAT THE WINDOW KEEPS OF A CITY (NGR1) (lines 1904-2066)

| line | len | member | says |
|---:|---:|---|---|
| 1917 | 1 | `static void windows(String kind, String...names)` |  |
| 1918 | 47 | `static { ... }` |  |
| 1968 | 1 | `static void shown(String kind, String...names)` |  |
| 1969 | 18 | `static { ... }` |  |
| 1988 | 62 | `static void theWindowKeepsItsOwn(Path root) throws Exception` |  |
| 2052 | 6 | `static boolean aScreens(Object o)` | A part of the window that holds something of its own: a tab, a page of one, its chips, the clock's pace. |
| 2059 | 7 | `static void cleanUp(Path root)` |  |

