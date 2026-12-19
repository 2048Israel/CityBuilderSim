# MapWaitCheck.java - 2,479 lines · 82 methods · 3 constants · harnesses

`ham/citybuildersim/MapWaitCheck.java` - generated 2026-12-19 by CodeMap; line numbers are as of that run.

> Proves that the map and pointer never wait for the Earth's file (MWT1, MWT2): a tile of the Earth's data in memory is handed over, and another
> is read, while a third is in its read; the planet's picture is made when the view is about to need it, on a share of the cores; nothing
> the screen or the month can want is held at the least priority; and the window's own thread reads nothing of the planet to draw or answer input.
> 
> WHY THIS EXISTS. Jerus, 2026-11-30: the map froze for a minute at a time on a city of 700,000. The screen's thread was in
> EarthData.blob()'s one lock - 110 s of 616 - behind nineteen threads of least priority reading the whole planet for a picture nobody had
> asked for (docs/queue/MWT1-notes.md).
> 
> THE TIMING. Every verdict is an order of events - this call came back while that thread was still in its read - and none a time: a
> read is held (Gate) for as long as the check needs, however slow the machine. LIMIT_S is only how long a hang is waited for.
> 
> WHAT THIS HAS TO PROVE:
>   1. A tile that is kept is handed over, and another tile is read, while a thread is in a read; a thread that wants the tile being
>      read waits for that reader, reads nothing itself, and has the same bytes.
>   2. Every read's bytes are the file's, the LRU keeps its bound and its counts, and a tile is inflated once however many ask at once.
>   3. A read that fails or is interrupted gives its tile up: the next that asks reads it, nobody is left waiting, and an interrupt
>      shuts no handle of the file.
>   4. Nothing of the Earth's that another thread may wait for is held at the least priority.
>   5. The picture is made at the least priority, on a share of the cores once a city's map is open - one begun before gives its threads
>      back - leaves no thread, and the month's ground is read past it.
>   6. The deposits come back from the worker the same list, late, once, and never in another city.
>   7. In the window: opening a city on Earth starts no picture until the zoom asks for it; the screen's thread reads nothing of the
>      planet to draw the map, and draws while the worker and the picture are held; what comes late is drawn untouched.
>   8. Complete pointer, offer and island answers match the old reads, including nonempty field sites, rings and type counts;
>      their private world and geology reads hold no shared build monitor and keep the caller's priority outside cache locks.
>   9. Input and cached redraws read no Earth file on FX; late answers belong only to the current point, city, month and card.
>  10. A loaded replay keeps each island geometry through quick steps, a home-only month and a return to an earlier month.
>  11. The land office's rows take the worker's type counts on every redraw a player reaches: a real click in the panel's form and in the wide form, and a real purchase;
>      the screen's thread reads nothing of the file there, the rows say they read until the answer comes, and the office draws itself again with it.

**Uses:** [LandmassCheck](LandmassCheck.md) (113), [World](World.md) (89), [EarthData](EarthData.md) (65), [MapWaitBench](MapWaitBench.md) (62), [LandMap](LandMap.md) (54), [GlobePicture](GlobePicture.md) (47), [LandParcel](LandParcel.md) (36), [CityLand](CityLand.md) (32), [EarthTerrain](EarthTerrain.md) (25), [DepositMarks](DepositMarks.md) (22), [Deposit](Deposit.md) (17), [LandMarket](LandMarket.md) (17), [Resource](Resource.md) (15), [LandReads](LandReads.md) (15), [MapFrame](MapFrame.md) (14), [MapTiles](MapTiles.md) (10), [Geology](Geology.md) (7), [LandQuickPicks](LandQuickPicks.md) (6), [GapFunding](GapFunding.md) (5), [EarthMemory](EarthMemory.md) (4), [GlobeFrame](GlobeFrame.md) (4), [LandGrid](LandGrid.md) (3), [Formats](Formats.md) (3), [EarthCheck](EarthCheck.md) (2), [Recording](Recording.md) (2), [Money](Money.md) (2), [LandManager](LandManager.md) (1), [Auction](Auction.md) (1), [Game](Game.md) (1), [Debt](Debt.md) (1)

## Sections

| line | section |
|---:|---|
| 104 | · the apparatus |
| 281 | 1. A READ HOLDS NO OTHER'S |
| 341 | 2. THE BYTES, THE BOUND AND THE COUNTS |
| 457 | 3. A READ THAT FAILS, A READ THAT IS INTERRUPTED |
| 569 | 4. NOTHING HELD AT THE LEAST PRIORITY |
| 741 | 5. THE PICTURE |
| 877 | 6. THE DEPOSITS |
| 1007 | 7. THE WINDOW |
| 1251 | · 8. The pointer, the card and the island hatch (MWT2) |
| 1722 | · 11. The land office's rows through a real click, both forms of the office and a real purchase (MWT2c2) |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 63 | `MapWaitCheck.out` | `System.out` |  |
| 67 | `MapWaitCheck.LIMIT_S` | `120` | How long a call that should come back is waited for before it is a hang, seconds. |
| 1011 | `MapWaitCheck.FX` | `"JavaFX Application Thread"` |  |

## Fields (state)

| line | field | says |
|---:|---|---|
| 64 | `static int fails` |  |
| 111 | `private final List<Read> reads` |  |
| 112 | `private final Set<Thread> stuck` |  |
| 113 | `private volatile BiPredicate<Long, Thread> hold` |  |
| 115 | `private final Set<Long> seen` | Every place in the file that has been read, kept over clear(). |
| 117 | `volatile Callable<Throwable> fail` | What a read throws, asked after it is let go; null for a read that goes through. |
| 119 | `volatile String traced` | Whose reads are noted with where they came from: a thread's name. |
| 200 | `private final Callable<T> what` |  |
| 201 | `volatile T got` |  |
| 202 | `volatile Throwable threw` |  |
| 203 | `volatile boolean interruptedAfter` |  |
| 204 | `volatile int priorityAfter` |  |
| 725 | `private final transient List<Integer> at` |  |
| 884 | `final Deque<Job> jobs` |  |
| 885 | `int asked` |  |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 61 | 2419 | **type** `public final class MapWaitCheck` | Proves that the map and pointer never wait for the Earth's file (MWT1, MWT2): a tile of the Earth's data in memory is handed over, and another is read, while a third is in its read; the planet's picture is made when t... |
| 69 | 4 | `static void check(String label, boolean ok)` |  |
| 74 | 10 | `public static void main(String[] args)` |  |
| 85 | 18 | `private static void sections() throws Exception` |  |

### the apparatus (lines 104-280)

| line | len | member | says |
|---:|---:|---|---|
| 107 | 90 | **type** `static final class Gate implements EarthData.Tap` | A tap on the file's reads: each noted with its thread, and those `hold` names stuck until it is let go, or failed. |
| 109 | 1 | **type** `record Read(long pos, String thread, long id, int priority, String stack)` _(in MapWaitCheck.Gate)_ |  |
| 121 | 40 | `public void reading(long pos, int len) throws IOException` _(in MapWaitCheck.Gate)_ |  |
| 162 | 4 | `synchronized void hold(BiPredicate<Long, Thread> which)` _(in MapWaitCheck.Gate)_ |  |
| 167 | 1 | `void letGo()` _(in MapWaitCheck.Gate)_ |  |
| 170 | 9 | `synchronized boolean stuck(int n) throws InterruptedException` _(in MapWaitCheck.Gate)_ | Waits until `n` threads are stuck: false after LIMIT_S. |
| 180 | 1 | `synchronized int stuckNow()` _(in MapWaitCheck.Gate)_ |  |
| 182 | 1 | `synchronized List<Thread> stuckThreads()` _(in MapWaitCheck.Gate)_ |  |
| 184 | 3 | `List<Read> reads()` _(in MapWaitCheck.Gate)_ |  |
| 188 | 1 | `long readsAt(long pos)` _(in MapWaitCheck.Gate)_ |  |
| 190 | 1 | `void clear()` _(in MapWaitCheck.Gate)_ |  |
| 193 | 3 | `Set<Long> seen()` _(in MapWaitCheck.Gate)_ | The places read so far. |
| 199 | 38 | **type** `static final class Run<T> extends Thread` | A call on a thread of its own. |
| 206 | 6 | `Run(String name, int priority, Callable<T> what)` _(in MapWaitCheck.Run)_ |  |
| 213 | 9 | `public void run()` _(in MapWaitCheck.Run)_ |  |
| 223 | 1 | `static<T> Run<T> start(String name, Callable<T> what)` _(in MapWaitCheck.Run)_ |  |
| 225 | 5 | `static<T> Run<T> start(String name, int priority, Callable<T> what)` _(in MapWaitCheck.Run)_ |  |
| 232 | 4 | `boolean ends() throws InterruptedException` _(in MapWaitCheck.Run)_ | Whether it came to its end, waited for LIMIT_S. |
| 239 | 10 | `static boolean endsWhileStuck(Thread t, Gate gate, Thread held) throws InterruptedException` | Whether `t` comes to its end with `held` still stuck in its read: false the moment it is seen waiting for a lock `held` has. |
| 251 | 8 | `static boolean until(BooleanSupplier what) throws InterruptedException` | Waits for something another thread will do: false after LIMIT_S. |
| 261 | 4 | `static boolean waits(Thread t, Gate gate) throws InterruptedException` | Whether `t` waits for another thread: seen so, or stuck, or ended, before LIMIT_S - the first it comes to. |
| 267 | 5 | `static List<Integer> blobs(EarthData d, String layer)` | The tiles of a layer that hold a blob. |
| 273 | 1 | `static long at(EarthData d, String layer, int i)` |  |
| 275 | 5 | `static List<Thread> named(String name)` |  |

### 1. A READ HOLDS NO OTHER'S (lines 281-340)

| line | len | member | says |
|---:|---:|---|---|
| 285 | 55 | `static void reads(byte[] fixture) throws Exception` |  |

### 2. THE BYTES, THE BOUND AND THE COUNTS (lines 341-456)

| line | len | member | says |
|---:|---:|---|---|
| 345 | 111 | `static void bytesAndCounts(byte[] fixture) throws Exception` |  |

### 3. A READ THAT FAILS, A READ THAT IS INTERRUPTED (lines 457-568)

| line | len | member | says |
|---:|---:|---|---|
| 461 | 3 | **type** `static final class Broken extends Error` |  |
| 462 | 1 | `Broken()` _(in MapWaitCheck.Broken)_ |  |
| 465 | 103 | `static void failures(byte[] fixture) throws Exception` |  |

### 4. NOTHING HELD AT THE LEAST PRIORITY (lines 569-740)

| line | len | member | says |
|---:|---:|---|---|
| 574 | 15 | **type** `record Slow(int n, CountDownLatch in, CountDownLatch go)` | A key that stands still as it is kept, until told. |
| 575 | 1 | `public int hashCode()` _(in MapWaitCheck.Slow)_ |  |
| 577 | 11 | `public boolean equals(Object o)` _(in MapWaitCheck.Slow)_ |  |
| 591 | 8 | **type** `record Probe(int n, List<Integer> seen)` | A key that says what priority it is asked at. |
| 592 | 4 | `public int hashCode()` _(in MapWaitCheck.Probe)_ |  |
| 597 | 1 | `public boolean equals(Object o)` _(in MapWaitCheck.Probe)_ |  |
| 601 | 9 | `static int waitsAt(Object lock, Callable<Object> what) throws Exception` | The priority a thread of least priority waits at for a lock somebody holds, which is the one it would hold it at; -1 where it never came to it. |
| 611 | 5 | `private static java.lang.reflect.Field field(Class<?> of, String name) throws Exception` |  |
| 617 | 105 | `static void priorities(byte[] fixture) throws Exception` |  |
| 724 | 10 | **type** `static final class Puts<V> extends java.util.concurrent.ConcurrentHashMap<Long, V>` | A memory that says what priority it is kept in at. |
| 727 | 1 | `Puts(List<Integer> at)` _(in MapWaitCheck.Puts)_ |  |
| 729 | 4 | `public V put(Long key, V thing)` _(in MapWaitCheck.Puts)_ |  |
| 736 | 4 | `private static boolean building(Thread t)` | Whether a thread is in a world's cells pass, which is made under the world's lock. |

### 5. THE PICTURE (lines 741-876)

| line | len | member | says |
|---:|---:|---|---|
| 745 | 131 | `static void picture(byte[] fixture) throws Exception` |  |

### 6. THE DEPOSITS (lines 877-1006)

| line | len | member | says |
|---:|---:|---|---|
| 882 | 19 | **type** `static final class Later implements DepositMarks.Away` | An Away whose reads run when the check says. |
| 883 | 1 | **type** `record Job(Runnable world, Runnable back)` _(in MapWaitCheck.Later)_ |  |
| 887 | 4 | `public void read(Runnable world, Runnable back)` _(in MapWaitCheck.Later)_ |  |
| 893 | 7 | `boolean one() throws Exception` _(in MapWaitCheck.Later)_ | The oldest read run on another thread, and handed back on this one. |
| 902 | 104 | `static void deposits(byte[] fixture) throws Exception` |  |

### 7. THE WINDOW (lines 1007-1250)

| line | len | member | says |
|---:|---:|---|---|
| 1013 | 8 | `static long fxReads(Gate gate)` |  |
| 1023 | 11 | `static void month(MapWaitBench b) throws Exception` | A month of the window's city, its report not printed. |
| 1035 | 164 | `static void window(byte[] fixture) throws Exception` |  |
| 1201 | 29 | `static void pointerProbe(byte[] fixture) throws Exception` | Negative before-code probe: deliberately calls the legacy readers on FX, and is red even here with mwt2.probe=true. |
| 1231 | 19 | `static void probeRead(byte[] fixture, String name, Callable<Object> what) throws Exception` |  |

### 8. The pointer, the card and the island hatch (MWT2) (lines 1251-1721)

| line | len | member | says |
|---:|---:|---|---|
| 1253 | 49 | `static void pointerReads(byte[] fixture) throws Exception` |  |
| 1303 | 14 | `static void privateReader(byte[] fixture, CityLand land) throws Exception` |  |
| 1318 | 14 | `static void separateGeology(byte[] fixture) throws Exception` |  |
| 1333 | 9 | `static Gate coldInputs(byte[] fixture, MapWaitBench b) throws Exception` |  |
| 1344 | 4 | `static boolean inputReturns(Run<?> input, Gate gate) throws Exception` | A deliberately reintroduced FX read ends the observation immediately, instead of waiting out ANSWERS_S. |
| 1349 | 10 | `static boolean fxBehindRead(Gate gate)` |  |
| 1360 | 158 | `static void pointerWindow(byte[] fixture) throws Exception` |  |
| 1519 | 58 | `static void islandReplay(byte[] fixture) throws Exception` |  |
| 1579 | 8 | `static Gate coldRetained(byte[] fixture) throws IOException` | The disk is cold again, but complete UI answers remain in hand: a redraw must use those answers alone. |
| 1589 | 35 | `static void nonemptyAnswers(LandReads reads, CityLand land, LandMarket market) throws Exception` | An actual free field and its measured parcel make empty field/ring/type mutations observable. |
| 1626 | 16 | `static void listedCardWindow(byte[] fixture) throws Exception` | The funding fixture has its own scratch city, so its default cannot affect another map law. |
| 1644 | 12 | `static LandParcel listedField(LandmassCheck.City c, Deposit f)` | Real owned ground north of a field causes GridOffers' normal frontier listing to include that field. |
| 1658 | 63 | `static void listedCard(byte[] fixture, LandmassCheck.City c, MapWaitBench b, Deposit field) throws Exception` | A positive single offer also takes the office's row path, and Enter uses exactly the card's complete answer. |

### 11. The land office's rows through a real click, both forms of the office and a real purchase (MWT2c2) (lines 1722-2479)

| line | len | member | says |
|---:|---:|---|---|
| 1725 | 1 | **type** `record Typed(LandParcel offer, Resource kind, String reading, String complete, String words)` | One typed deposit of an offer's row: what its tooltip says while its types are read, and with the model's own counts (null where none are asked). |
| 1728 | 8 | `static List<LandParcel> sideOffers(LandMarket market, int side)` | The offers of one side in the office's order, as it draws them. |
| 1741 | 13 | `static List<Typed> typedOf(List<LandParcel> offers, CityLand land)` | The typed deposits of these offers' rows. |
| 1756 | 7 | `static boolean rowsSay(List<String> tooltips, List<Typed> want, boolean complete)` | Whether the row tooltip of each of these typed deposits' offers says its deposit: while its types are read, or complete. |
| 1765 | 6 | `static boolean anyRowSays(List<String> tooltips, List<Typed> want)` | Whether any of these typed deposits' complete words is on its offer's row. |
| 1773 | 6 | `static boolean rowsSayWords(List<String> tooltips, List<Typed> want)` | Whether each row's line for the resource ends in exactly the type words of the model's own count, formatted by LandScreen.typeWords(). |
| 1781 | 6 | `static long[] clickAt(CityLand land, LandParcel p)` | The plot a real click takes an offer by: the middle of its first free cell, or null where it has none. |
| 1789 | 1 | `static boolean room(double[] at)` | Whether a point of MapWaitBench.screenOf() is on the canvas, clear of the panel and the edges. |
| 1792 | 16 | `static LandParcel clickable(MapWaitBench b, CityLand land, LandMarket market, LandParcel prefer, boolean typed) throws Exception` | An offer a real click can take on the map as it stands, with a typed deposit somewhere on its side where `typed`: the preferred one, else the first listed. |
| 1810 | 21 | `static void officeBounds(MapWaitBench b, CityLand land, LandMarket market) throws Exception` | Real offers panned to both sides of the panel: a screen coordinate cannot remove the panel from the wrong edge. |
| 1833 | 11 | `static void showOffer(MapWaitBench b, CityLand land, LandMarket market, boolean typed) throws Exception` | Cause section 11's real-click premise through the map's own camera, clear of the panel and sidebar. |
| 1845 | 39 | `static void officeRows(byte[] fixture) throws Exception` |  |
| 1886 | 11 | `static long[] frontierPlot(MapWaitBench b, CityLand land, LandMarket market) throws Exception` | An unowned plot inside a pickable frontier block bordering the city, or null. |
| 1899 | 14 | `private static List<Long> findFrontierBlocks(CityLand land, int level)` | Pickable blocks directly touching the city's owned bounding perimeter at `level`. |
| 1915 | 269 | `static void firstOfficeOpen(byte[] fixture, LandmassCheck.City c, MapWaitBench b, Gate[] held) throws Exception` | LND1-B: opening the Land office cold computes Earth quick picks on dedicated QUICK_PICKS worker, never auto-retries on failure, retries on reopen (even when failed after close), and handles globe PICTURE tier (REV-LND... |
| 2186 | 54 | `static void clickAndReadPick(byte[] fixture, LandmassCheck.City c, MapWaitBench b, LandParcel target, long[] at, Gate[] held) t...` | LND1-B: picking an offer with a typed deposit (and real map clicking beside the panel) waits off-FX for offerRead, shows READING_TYPES & disabled Buy, then updates with exact counts. |
| 2242 | 9 | `static long fxReadsSince(Gate gate, int mark)` | The screen's thread's reads from the `mark`th of the gate's on: what is read after the purchase is done. |
| 2253 | 35 | `static void officePurchase(byte[] fixture, LandmassCheck.City c, MapWaitBench b, LandParcel buying, Gate[] held) throws Exception` | LND1-B: a real purchase through Your pick's Buy button completes on FX with zero Earth reads, and post-purchase quick picks warm off-FX on QUOTES. |
| 2290 | 129 | `static void generatedOffice() throws Exception` | A generated world reads no file: opening the office answers quick picks at once, and clicking on the map answers immediately with Buy enabled. |
| 2420 | 29 | `private static boolean formEditedLShape(MapWaitBench b, CityLand land, LandMarket market) throws Exception` |  |
| 2450 | 5 | `private static double totalDebtPrincipal(Game g)` |  |
| 2456 | 8 | `private static long[] unownedPlotIn(CityLand land, long[] r)` |  |
| 2465 | 13 | `static Deposit freeField(CityLand land)` |  |

