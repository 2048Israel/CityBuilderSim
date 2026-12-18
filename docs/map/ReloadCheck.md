# ReloadCheck.java - 1,264 lines · 60 methods · 25 constants · harnesses

`ham/citybuildersim/ReloadCheck.java` - generated 2026-12-18 by CodeMap; line numbers are as of that run.

> Plays a city, saves it, loads the save into a second game, runs both a month
> and compares what each would save: a reloaded city has to play its next
> month as the city that kept running. Not part of the game.
> 
> WHY THIS EXISTS. 0.7.46 (A1) cut the series that differ a month after a
> reload from 62 of 226 to 12 of 229, and the residual was left (todo-archive,
> star 2). Nothing compared a reloaded city with its running twin past the
> moment of the load: LongPlaytest's roundTrip() compares at the load only,
> and SaveFileCheck 14 plays fixture cities on, not a played city's whole
> save. FW6 measured it with a scratch tool - the probe city saved at a month,
> loaded into a second Game, both run a month, both saved, the two saves'
> JSON compared leaf by leaf. Every history series matched for 24 months; the
> save did not: each sector book's stockRevalued and stockCounted (the month
> after a load counts no revaluation), Construction's drawnImported and
> drawnLocal, and the lastInvestment notes (the first investment pass after a
> load weighs a different candidate, because the markets' month tally is not
> saved). This is that tool as a check, so the next change that lets a city
> play differently after a load is a red line and not a month nobody compared.
> 
> WHAT IT PROVES, on the probe city (Danzik on the flag's preset, played by
> LongPlaytest.probePlay) saved at about months 30, 120, 360 and 1200, each time
> loaded into a second Game, with both run a month and then another:
> 
>   1. EVERY HISTORY SERIES of the reloaded city is the running city's, a
>      month on and two months on.
>   2. ...AND EVERY FIGURE IN ITS SAVE, to the cent, a month on and two on
>      (the map sidecar's stamp among them since CC1-M).
>   3. THE CAUSES, ONE BY ONE, so a red section 2 says why: (a) every
>      sector's stock revaluation is counted in the reload's first month and
>      equals the live city's; (b) Construction's materials drawn at home and
>      imported; (c) every market's month tally right after the load, and the
>      investment notes a month on; (d) each sector book's shares right after
>      the load; (e) the price index's rent and food weights right after the
>      load; (f) a time skip reports what the running city's skip reports;
>      (g) the sudden stop's words and the hot money's peaks; (h) Quarrying's
>      carry; (i) each market's draws since the month closed, and the seller
>      rows they put back a month on; (j) a seller-priced market's trades of a
>      month are off its list the month after; (k) Real Estate's count of the
>      places it owns and its closed homes' share, right after the load and a
>      month on, after a month whose count moved the share (RN2).
>   4. THE REAL EARTH: sections 1 and 2 at one checkpoint (about month 120)
>      on LongPlaytest.probeCity(files, "rotterdam"), where earth-2.bin is
>      named; a line saying it did not run, never a FAIL, where it is not.
>   5. THE AUTOSAVE (FB3, REV-FB3-1): the live city played on to the month its
>      own autosave falls due in, written by the game at that month's end, and
>      loaded from the autosave slot: right after the load every market's draws
>      are the live city's, and a month on every history figure and every
>      figure in the save is. A save carries the draws since FW6-C, and the
>      autosave was taken before the month closed them, so a load put the
>      month's draws back and the next month filled them again.
> 
> Every fixture is asserted: the history holds more than a hundred series and
> the save more than ten thousand numbers (so the comparison is not empty),
> and each cause is shown at work in the live city before its parity is.
> 
> WHY FOUR CHECKPOINTS AND NOT THREE: a cause shows only in the states that
> exercise it. The investment notes, for one, came out the same after a reload
> at months 35 and 365 of this city and different at 123 and 1205 (Heavy
> Industry weighing an Electric Arc Furnace on the live city's tally and a
> Blast Furnace on an empty one), so a harness with the first two alone would
> ... (27 more lines in the source)

**Uses:** [Game](Game.md) (32), [GameFiles](GameFiles.md) (18), [Good](Good.md) (17), [Trade](Trade.md) (17), [LongPlaytest](LongPlaytest.md) (13), [SectorBooks](SectorBooks.md) (11), [Health](Health.md) (10), [GoodsMarket](GoodsMarket.md) (9), [SavedHistory](SavedHistory.md) (9), [Sector](Sector.md) (6), [EarthData](EarthData.md) (6), [SaveFileCheck](SaveFileCheck.md) (5), [RealEstate](RealEstate.md) (4), [BuildingsTemplate](BuildingsTemplate.md) (3), [Landmasses](Landmasses.md) (3), [LandParcel](LandParcel.md) (2), [DataSave](DataSave.md) (2), [SectorStatements](SectorStatements.md) (2), [TimeSkipReport](TimeSkipReport.md) (2), [PriceIndex](PriceIndex.md) (2), [EarthSite](EarthSite.md) (2), [Founding](Founding.md) (1), [LandManager](LandManager.md) (1), [LandMarket](LandMarket.md) (1), [HistorySave](HistorySave.md) (1), [SavedTimeline](SavedTimeline.md) (1), [CapitalFlows](CapitalFlows.md) (1), [Construction](Construction.md) (1), [SaveWriter](SaveWriter.md) (1), [SaveHeader](SaveHeader.md) (1)

**Used by (2):** [BridgeCheck](BridgeCheck.md), [LandmassCheck](LandmassCheck.md)

## Sections

| line | section |
|---:|---|
| 199 | · the findings |
| 275 | · the numbers |
| 286 | · the two files |
| 344 | · the caused point |
| 505 | · one checkpoint |
| 895 | · the report |
| 1101 | · the autosave (FB3, REV-FB3-1) |
| 1187 | · the Earth |
| 1209 | · the run |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 121 | `ReloadCheck.CHECKPOINTS` | `{ 30, 120, 360, 1200 }` | The months the live city is saved at; LongPlaytest.probePlay overshoots by a few, so a point reads g.getMonth(). |
| 124 | `ReloadCheck.EARTH_CHECKPOINT` | `120` | The month the Earth city is saved at (section 4). |
| 127 | `ReloadCheck.EARTH_SPOT` | `"rotterdam"` | Where section 4's city is founded: the real Earth round Rotterdam, as LongPlaytest --earth rotterdam plays it. |
| 130 | `ReloadCheck.CAUSED_STOP` | `"the reload check's own sudden stop"` | The words of the sudden stop the harness starts on the live city before its caused point (FB3, FW6-C): no checkpoint of the probe city is in a stop, and the words ride in a String no array carries. |
| 133 | `ReloadCheck.HAND_ORDER_SHARE` | `.5` | The share of what the makers of one good hold that the harness's hand order between the presses takes (FB3, FW6-C): part of it, so the order is all filled at home and none imported. |
| 136 | `ReloadCheck.CARRY_SAW` | `"cities that carried limestone into aggregate"` | What the carry's fixture counts (FB3, FW6-C). |
| 139 | `ReloadCheck.CAUSED_CARRY` | `100` | The tonnes of limestone the harness places as a carry on the caused point (FB3, FW6-C; every time since FS17, not only when no checkpoint's city had one). |
| 142 | `ReloadCheck.CAUSED_TALLY` | `{ 120, 80, 300, 700, 650, 40 }` | The month's tally the harness puts on one market of the caused point (FS17): the goods imported, exported, filled at home, offered, bid for and drawn since the strike, each above zero and none the same. |
| 145 | `ReloadCheck.CAUSED_PRICE_MOVE` | `1.25` | How far the harness moves the price of the good its hand order draws, between the month's close and the next (FS17): so the makers' stock of it is revalued by a figure that is not zero. |
| 148 | `ReloadCheck.CAUSED_ORDER` | `5` | The Houses worked before the caused point (FS17, R1g): their materials are reported at the next month's strike. |
| 151 | `ReloadCheck.CAUSED_CLOSED` | `.05` | The share of Real Estate's count of the places it owns that the harness takes off by hand on the caused point (RN2): a share of its debt then a closed home's, and the month on's count, the portfolio's, moves the count... |
| 154 | `ReloadCheck.CLOSED_DILUTION` | `1e17` | How many times the harness puts Real Estate's count up before it closes every home (RES3-G): above 2^54, so a share of at most one is left under half the last bit below 1 and closing the places then makes it exactly 1. |
| 157 | `ReloadCheck.CAUSED_CITY` | `"Danzik, caused"` | The name of the caused point's city, which the by-hand fixtures look it up by (FS17). |
| 160 | `ReloadCheck.CLOSED_CITY` | `"Danzik, every home closed"` | The name of the last point, reloaded after the autosave with Real Estate counting no place while it owns some (REV-FB16). |
| 163 | `ReloadCheck.NEVER_FILLED` | `Set.of(Good.BUILDING_WORK)` | The seller-priced goods no sector sells through its market (FB3, FW6-C): building work is the crews' own points, so its list is empty at every checkpoint and no fixture can ask that it sold. |
| 166 | `ReloadCheck.SKIP_MONTHS` | `2` | A time skip of section 3f: two months, so it is a skip (the game autosaves before one), and two are run on each city. |
| 169 | `ReloadCheck.CAUSED_OUTBREAK` | `(Health.OUTBREAK_MIN_PEAK + Health.OUTBREAK_MAX_PEAK) / 2` | The outbreak the harness puts in force on both twins of the caused point before their skips (FS17): the middle of the model's peaks, which Health's decay leaves over its floor through both skips, so every skipped mont... |
| 172 | `ReloadCheck.CAUSED_SHARES` | `{ 1200, 480, 13.5, 15.25, 1,.75, 3.25 }` | The shares the harness puts on one sector's book of the caused point for this month (FS17): each slot of SectorBooks.SHARES_SLOTS a figure of its own (shares, outstanding, price, fair value, traded, dividend, dividend... |
| 175 | `ReloadCheck.CAUSED_SHARES_BEFORE` | `{ 1100, 450, 12.5, 14.25, 0,.5, 3 }` | ...and for last month, every slot different from this month's, and not traded (FS17). |
| 178 | `ReloadCheck.CAUSED_TRADE_UNITS` | `1, CAUSED_TRADE_PRICE = 1` | The units and the price of the trade the harness places by hand on each seller-priced market's list after the first month on (FS17), so the second month has a trade of the first to clear. |
| 181 | `ReloadCheck.CENT` | `0.005` | Two numbers are the same when they differ by no more than a cent... |
| 184 | `ReloadCheck.RELATIVE` | `1e-9` | ...and by no more than a billionth of the larger (or of 1, for the tiny). |
| 192 | `ReloadCheck.EXEMPT` | `Set.of("slotName", "savedAt", "savePairToken")` | The write metadata that may differ between saves: the slot's name, write time and unique pair token. |
| 195 | `ReloadCheck.SHOWN` | `12` | How many differing paths a failing line lists, each with both values; the rest is counted. |
| 197 | `ReloadCheck.QUIET` | `new PrintStream(OutputStream.nullOutputStream())` |  |

## Fields (state)

| line | field | says |
|---:|---|---|
| 118 | `static int fails` |  |
| 207 | `int differing` |  |
| 208 | `final List<String> first` |  |
| 209 | `final Map<String, Integer> kinds` |  |
| 232 | `int numbers, series` |  |
| 237 | `int compared` |  |
| 238 | `final Map<String, Integer> saw` |  |
| 255 | `final String city` |  |
| 256 | `final int month` |  |
| 258 | `String problem` | Why the checkpoint could not be compared (a save or a load that failed), or null. |
| 259 | `Compared history1, history2, save1, save2` |  |
| 260 | `final Cause revalued` |  |
| 263 | `int skips, skipsWithOutbreak, skipsSick` |  |
| 265 | `double countAtLoad` | Real Estate's count of the places it owns in the live city right after the load (RN2), which a month on is read against. |
| 267 | `HandOrder order` | The hand order the harness made on the live city before this point (FB3, FW6-C), or null: a point with one is the caused point. |
| 1106 | `String problem` | Why it could not be compared (a load that failed), or null. |
| 1108 | `int month, savedMonth` | The month the live city stood at once its autosave was written, and the slot's header: its name and month. |
| 1109 | `String name` |  |
| 1111 | `boolean fired` | Whether the month's end wrote it: the counter started again. |
| 1113 | `int drawsClosed` | The draws the autosaved month closed at its end (Markets.drawsClosedLastMonth()): what its autosave would have carried before FB3 closed them first. |
| 1115 | `final Cause draws` | Every market's draws since the month closed, right after the load (as cause 3i compares them). |
| 1116 | `Compared history, save` |  |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 116 | 1149 | **type** `public class ReloadCheck` | Plays a city, saves it, loads the save into a second game, runs both a month and compares what each would save: a reloaded city has to play its next month as the city that kept running. |

### the findings (lines 199-274)

| line | len | member | says |
|---:|---:|---|---|
| 206 | 23 | **type** `static class Findings` | What a comparison found: how many things differ, in how many kinds of place, and the first SHOWN of them, each with both values. |
| 211 | 6 | `void differ(String what, String live, String reloaded)` _(in ReloadCheck.Findings)_ |  |
| 219 | 9 | `String kindsLine()` _(in ReloadCheck.Findings)_ | The kinds, the first few with how many of each: what a failing line says before the list. |
| 231 | 3 | **type** `static final class Compared extends Findings` | Two saves' files compared leaf by leaf: how many numbers and how many series (arrays of numbers) were compared. |
| 236 | 16 | **type** `static final class Cause extends Findings` | One cause (section 3): what was compared, and what the live city showed the cause at work in (the fixture). |
| 240 | 1 | `void saw(String what, int n)` _(in ReloadCheck.Cause)_ |  |
| 242 | 4 | `void compare(String what, double live, double reloaded)` _(in ReloadCheck.Cause)_ |  |
| 247 | 4 | `void compare(String what, String live, String reloaded)` _(in ReloadCheck.Cause)_ |  |
| 254 | 17 | **type** `static final class Point` | What one checkpoint found: the city saved at {@code month}, reloaded, and both played on. |
| 269 | 1 | `Point(String city, int month)` _(in ReloadCheck.Point)_ |  |
| 273 | 1 | **type** `record HandOrder(Good good, List<Trade> rows)` | A hand order made between the presses (FB3, FW6-C): the good and the draws it logged, one a seller, with the units taken from its stock. |

### the numbers (lines 275-285)

| line | len | member | says |
|---:|---:|---|---|
| 277 | 6 | `static boolean same(double a, double b)` |  |
| 284 | 1 | `static String num(double v)` |  |

### the two files (lines 286-343)

| line | len | member | says |
|---:|---:|---|---|
| 288 | 7 | `static JsonElement read(Path file)` |  |
| 297 | 6 | `static boolean isNumeric(JsonElement e)` | A number, or the strings Gson writes for the ones JSON has no word for. |
| 304 | 1 | `static double valueOf(JsonElement e)` |  |
| 306 | 5 | `static String show(JsonElement e)` |  |
| 313 | 7 | `static Compared compare(Path live, Path reloaded)` | The live city's file against the reloaded city's, key by key and leaf by leaf; null (a file not there) is itself a difference. |
| 321 | 22 | `static void walk(String path, JsonElement a, JsonElement b, Compared c)` |  |

### the caused point (lines 344-504)

| line | len | member | says |
|---:|---:|---|---|
| 354 | 52 | `static HandOrder causeTheConditions(Game g, boolean placeACarry)` | FB3 (FW6-C): three restores that no checkpoint's save causes the case of, caused on the live city as it stands (between the presses, a month just closed): a sudden stop begun (the words are a String no array carries);... |
| 408 | 13 | `private static void causeShares(SectorBooks books, String sector)` | FS17, SCW1: set all seven share figures against closed books with the gross dividends for both months. |
| 424 | 15 | `private static void causeBookedDividend(SectorBooks books, String period, String sector, Gson json, double paid)` | Change the fixture's one closed statement without reloading any other books ahead of the save check. |
| 441 | 20 | `private static void causeBuildingDraw(Game g)` | Work the order before the checkpoint: the next strike reports the materials drawn in this month, not the one it starts. |
| 470 | 12 | `private static void causeGround(Game g)` | RES3-G2 (2026-11-26): THE CAUSED ORDER'S GROUND. |
| 489 | 15 | `private static String refusedBecause(Game g, long quantity, Map<String, Integer> before)` | RES3-G: what the caused order met, in the exception's words, so that a refusal names its cause (the gate box refused it at month 1202, in a city the PC's run of the same commit does not reach, and the exception said o... |

### one checkpoint (lines 505-894)

| line | len | member | says |
|---:|---:|---|---|
| 513 | 1 | `static Point reload(GameFiles files, Game g, String city)` | The city {@code g} saved where it stands and loaded into a second game, observed right after the load (the markets' tally, the shares, the price index's weights), then both run a month (the sector books, Construction,... |
| 516 | 35 | `static Point reload(GameFiles files, Game g, String city, HandOrder order)` | ...with the hand order the harness made on the live city before it, if any (FB3, FW6-C), so a month on can read the seller rows it put back. |
| 553 | 26 | `private static Compared[] saveAndCompare(GameFiles files, Game g, Game back, String when)` | Both cities saved (the live one to slot 2, the reloaded to slot 3) and their files compared: {the history's, the save's}. |
| 581 | 1 | **type** `private record DisplacedHistory(byte[] bytes, SavedHistory.Reference reference)` | Pins keep the actual pre-write current/backup bytes available for proof after their paths are replaced. |
| 583 | 13 | `private static List<DisplacedHistory> captureDisplacedHistory(Path history) throws IOException` |  |
| 598 | 30 | `private static String conservedArchives(GameFiles files, Game back, Map<Path, String> before, List<DisplacedHistory> displaced,...` | Foreign sibling histories require exact originals; only proved actual prefixes discharge that obligation. |
| 629 | 4 | `private static String historyBytesHash(byte[] bytes)` |  |
| 635 | 11 | `private static Compared compareProvedFigures(Path live, Path reloaded)` | Only saveAndCompare separates metadata: it independently proves the exact child, origin duty, pair and reopened figures. |
| 655 | 60 | `private static void observeTheLoad(Point p, Game g, Game back)` | Right after the load, before any month: (c) every market's tally of the month just closed - the goods imported, exported, filled at home, offered and bid for, and the units drawn since (FB3, FW6-C); the trades list ha... |
| 717 | 12 | `private static void compareDraws(Cause c, String good, List<Trade> live, List<Trade> re)` | (i) One market's draws since the month closed, the live city's against the reloaded city's: how many, and each one's seller, buyer, units and price. |
| 731 | 3 | `private static SectorBooks.Shares shareRecord(double[] a)` | FS17: a record of the books' shares as SectorBooks.sharesToSave() lays it out in its slots. |
| 735 | 14 | `private static void compareShares(Cause c, String what, SectorBooks.Shares live, SectorBooks.Shares re)` |  |
| 755 | 43 | `private static void observeAMonthOn(Point p, Game g, Game back)` | A month on: (a) each sector book's stock revaluation and whether it was counted, (b) Construction's materials drawn at home and imported in the month last struck, (k) Real Estate's count and share (RN2), and (c) the i... |
| 799 | 4 | `private static double soldAtHome(Sector s, Good good)` |  |
| 808 | 11 | `private static Map<Good, Set<Trade>> sellerPricedTrades(Point p, Game g)` | (j) Every seller-priced market's trades as the live city has them a month on (FB3, FW6-C), kept by object: Trade is a record, so a set that asked equals() would call this month's sale the last one's. |
| 825 | 11 | `private static void placeATradeByHand(Point p, Game g, Game back, Map<Good, Set<Trade>> firstMonth)` | FS17: on the caused point, after the first month on's saves are compared and before the second month, a trade placed by hand on every seller-priced market's list, on both twins (GoodsMarket.record, the model's own fil... |
| 838 | 1 | `static String handTradeSaw(Good good)` | FS17: what a seller-priced market's fixture counts of the trade the harness placed on its list. |
| 841 | 8 | `private static void tradesOfTheFirstMonthGone(Point p, Game g, Map<Good, Set<Trade>> firstMonth)` | ...and a month later none of those trades is on its market's list: a seller-priced good's month begins as a traded good's does (Markets.startSellerPricedMonth()). |
| 856 | 23 | `private static void skips(Point p, Game g, Game back)` | (f) Two skips run on each city from the same month, and the second report's health figures compared. |
| 880 | 1 | `private static int outbreakMonths(TimeSkipReport report)` |  |
| 887 | 7 | `private static void startOutbreak(Game game)` | FS17: an outbreak put in force by Health's own restore, in the order getState() lays it out: the severity (CAUSED_OUTBREAK), the month it began (this one) and a sick rate with the outbreak on top of what the city had ... |

### the report (lines 895-1100)

| line | len | member | says |
|---:|---:|---|---|
| 898 | 5 | `static void check(String label, boolean ok, String detail, List<String> more)` | One labelled assertion, printed either way; a failing one lists, under its line, what differs. |
| 904 | 1 | `static void check(String label, boolean ok, String detail)` |  |
| 907 | 6 | `static void nothingDiffers(String label, Findings f, String what)` | An assertion that nothing differs: the first difference on its line, the others (to SHOWN) under it, the rest counted. |
| 914 | 5 | `static String seen(Map<String, Integer> saw)` |  |
| 920 | 5 | `static Map<String, Integer> sawTogether(List<Point> points, Function<Point, Cause> cause)` |  |
| 926 | 3 | `static boolean allAbove0(Map<String, Integer> saw)` |  |
| 930 | 1 | `static String when(Point p, int monthsOn)` |  |
| 933 | 16 | `static void history(List<Point> points)` | Sections 1 and 4's history lines: the fixture line first, then each checkpoint a month on and two months on. |
| 951 | 12 | `static void whole(List<Point> points)` | Sections 2 and 4's whole-save lines. |
| 964 | 74 | `static void section3(List<Point> points)` |  |
| 1047 | 4 | `static void closeEveryHome(RealEstate landlord)` | RES3-G: EVERY HOME CLOSED, THE SHARE WHOLE TO THE LAST BIT. |
| 1053 | 1 | `static Point causedPoint(List<Point> points)` | The caused point (FS17): the city after its last checkpoint, with the causes set by hand, or null. |
| 1056 | 4 | `static Point pointOf(List<Point> points, String city)` | The point of the city named, compared without a problem, or null (REV-FB16: the caused point's and the last one's). |
| 1065 | 10 | `static void onCausedPoint(Point caused, String id, Function<Point, Cause> which, String...keys)` | FS17: the fixture of a cause the harness sets by hand: the caused point's OWN city showed each of the named figures above zero, whatever the checkpoints showed (a figure the checkpoints alone could supply would be fou... |
| 1077 | 12 | `static void causedCause(List<Point> points, Function<Point, Cause> which, String id, String when, String label)` | A cause whose fixture the caused point supplies (FB3, FW6-C): the line says what the checkpoints alone showed. |
| 1091 | 9 | `static void cause(List<Point> points, Function<Point, Cause> which, String id, String when, String label)` | One cause: the fixture line (the live city showed it at work, in every way named), then its parity at each checkpoint. |

### the autosave (FB3, REV-FB3-1) (lines 1101-1186)

| line | len | member | says |
|---:|---:|---|---|
| 1104 | 14 | **type** `static final class Autosaved` | What section 5 found: the city the month-end autosave holds, loaded from that slot, against the city that wrote it. |
| 1125 | 41 | `static Autosaved autosaveAndReload(GameFiles files, Game g)` | The live city played on, a month at a time, to the month its autosave falls due in, under a save clock past the floor at every look (SaveSlotCheck's), so the game writes the autosave where it writes it: at that month'... |
| 1168 | 18 | `static void section5(Autosaved a)` | Section 5's lines: the two fixtures (the game wrote the autosave at its month's end, in a month that drew), then the draws, the history and the save. |

### the Earth (lines 1187-1208)

| line | len | member | says |
|---:|---:|---|---|
| 1190 | 18 | `static boolean earthHere()` | Whether section 4 can run: earth-2.bin named (-Dcbs.earth, or at data/earth-2.bin) and the game reading it; says so in one line where not. |

### the run (lines 1209-1264)

| line | len | member | says |
|---:|---:|---|---|
| 1211 | 53 | `public static void main(String[] args)` |  |

