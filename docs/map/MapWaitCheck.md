# MapWaitCheck.java - 1,750 lines · 61 methods · 3 constants · harnesses

`ham/citybuildersim/MapWaitCheck.java` - generated 2026-12-02 by CodeMap; line numbers are as of that run.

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

**Uses:** [LandmassCheck](LandmassCheck.md) (100), [World](World.md) (86), [EarthData](EarthData.md) (65), [GlobePicture](GlobePicture.md) (47), [LandMap](LandMap.md) (39), [MapWaitBench](MapWaitBench.md) (28), [EarthTerrain](EarthTerrain.md) (25), [DepositMarks](DepositMarks.md) (22), [Deposit](Deposit.md) (16), [MapFrame](MapFrame.md) (15), [LandReads](LandReads.md) (15), [Resource](Resource.md) (12), [MapTiles](MapTiles.md) (10), [LandParcel](LandParcel.md) (10), [CityLand](CityLand.md) (9), [Geology](Geology.md) (7), [EarthMemory](EarthMemory.md) (4), [GlobeFrame](GlobeFrame.md) (4), [LandMarket](LandMarket.md) (4), [EarthCheck](EarthCheck.md) (2), [Recording](Recording.md) (2)

## Sections

| line | section |
|---:|---|
| 101 | · the apparatus |
| 278 | 1. A READ HOLDS NO OTHER'S |
| 338 | 2. THE BYTES, THE BOUND AND THE COUNTS |
| 454 | 3. A READ THAT FAILS, A READ THAT IS INTERRUPTED |
| 566 | 4. NOTHING HELD AT THE LEAST PRIORITY |
| 738 | 5. THE PICTURE |
| 874 | 6. THE DEPOSITS |
| 1004 | 7. THE WINDOW |
| 1265 | · 8. The pointer, the card and the island hatch (MWT2) |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 61 | `MapWaitCheck.out` | `System.out` |  |
| 65 | `MapWaitCheck.LIMIT_S` | `120` | How long a call that should come back is waited for before it is a hang, seconds. |
| 1008 | `MapWaitCheck.FX` | `"JavaFX Application Thread"` |  |

## Fields (state)

| line | field | says |
|---:|---|---|
| 62 | `static int fails` |  |
| 108 | `private final List<Read> reads` |  |
| 109 | `private final Set<Thread> stuck` |  |
| 110 | `private volatile BiPredicate<Long, Thread> hold` |  |
| 112 | `private final Set<Long> seen` | Every place in the file that has been read, kept over clear(). |
| 114 | `volatile Callable<Throwable> fail` | What a read throws, asked after it is let go; null for a read that goes through. |
| 116 | `volatile String traced` | Whose reads are noted with where they came from: a thread's name. |
| 197 | `private final Callable<T> what` |  |
| 198 | `volatile T got` |  |
| 199 | `volatile Throwable threw` |  |
| 200 | `volatile boolean interruptedAfter` |  |
| 201 | `volatile int priorityAfter` |  |
| 722 | `private final transient List<Integer> at` |  |
| 881 | `final Deque<Job> jobs` |  |
| 882 | `int asked` |  |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 59 | 1692 | **type** `public final class MapWaitCheck` | Proves that the map and pointer never wait for the Earth's file (MWT1, MWT2): a tile of the Earth's data in memory is handed over, and another is read, while a third is in its read; the planet's picture is made when t... |
| 67 | 4 | `static void check(String label, boolean ok)` |  |
| 72 | 10 | `public static void main(String[] args)` |  |
| 83 | 17 | `private static void sections() throws Exception` |  |

### the apparatus (lines 101-277)

| line | len | member | says |
|---:|---:|---|---|
| 104 | 90 | **type** `static final class Gate implements EarthData.Tap` | A tap on the file's reads: each noted with its thread, and those `hold` names stuck until it is let go, or failed. |
| 106 | 1 | **type** `record Read(long pos, String thread, long id, int priority, String stack)` _(in MapWaitCheck.Gate)_ |  |
| 118 | 40 | `public void reading(long pos, int len) throws IOException` _(in MapWaitCheck.Gate)_ |  |
| 159 | 4 | `synchronized void hold(BiPredicate<Long, Thread> which)` _(in MapWaitCheck.Gate)_ |  |
| 164 | 1 | `void letGo()` _(in MapWaitCheck.Gate)_ |  |
| 167 | 9 | `synchronized boolean stuck(int n) throws InterruptedException` _(in MapWaitCheck.Gate)_ | Waits until `n` threads are stuck: false after LIMIT_S. |
| 177 | 1 | `synchronized int stuckNow()` _(in MapWaitCheck.Gate)_ |  |
| 179 | 1 | `synchronized List<Thread> stuckThreads()` _(in MapWaitCheck.Gate)_ |  |
| 181 | 3 | `List<Read> reads()` _(in MapWaitCheck.Gate)_ |  |
| 185 | 1 | `long readsAt(long pos)` _(in MapWaitCheck.Gate)_ |  |
| 187 | 1 | `void clear()` _(in MapWaitCheck.Gate)_ |  |
| 190 | 3 | `Set<Long> seen()` _(in MapWaitCheck.Gate)_ | The places read so far. |
| 196 | 38 | **type** `static final class Run<T> extends Thread` | A call on a thread of its own. |
| 203 | 6 | `Run(String name, int priority, Callable<T> what)` _(in MapWaitCheck.Run)_ |  |
| 210 | 9 | `public void run()` _(in MapWaitCheck.Run)_ |  |
| 220 | 1 | `static<T> Run<T> start(String name, Callable<T> what)` _(in MapWaitCheck.Run)_ |  |
| 222 | 5 | `static<T> Run<T> start(String name, int priority, Callable<T> what)` _(in MapWaitCheck.Run)_ |  |
| 229 | 4 | `boolean ends() throws InterruptedException` _(in MapWaitCheck.Run)_ | Whether it came to its end, waited for LIMIT_S. |
| 236 | 10 | `static boolean endsWhileStuck(Thread t, Gate gate, Thread held) throws InterruptedException` | Whether `t` comes to its end with `held` still stuck in its read: false the moment it is seen waiting for a lock `held` has. |
| 248 | 8 | `static boolean until(BooleanSupplier what) throws InterruptedException` | Waits for something another thread will do: false after LIMIT_S. |
| 258 | 4 | `static boolean waits(Thread t, Gate gate) throws InterruptedException` | Whether `t` waits for another thread: seen so, or stuck, or ended, before LIMIT_S - the first it comes to. |
| 264 | 5 | `static List<Integer> blobs(EarthData d, String layer)` | The tiles of a layer that hold a blob. |
| 270 | 1 | `static long at(EarthData d, String layer, int i)` |  |
| 272 | 5 | `static List<Thread> named(String name)` |  |

### 1. A READ HOLDS NO OTHER'S (lines 278-337)

| line | len | member | says |
|---:|---:|---|---|
| 282 | 55 | `static void reads(byte[] fixture) throws Exception` |  |

### 2. THE BYTES, THE BOUND AND THE COUNTS (lines 338-453)

| line | len | member | says |
|---:|---:|---|---|
| 342 | 111 | `static void bytesAndCounts(byte[] fixture) throws Exception` |  |

### 3. A READ THAT FAILS, A READ THAT IS INTERRUPTED (lines 454-565)

| line | len | member | says |
|---:|---:|---|---|
| 458 | 3 | **type** `static final class Broken extends Error` |  |
| 459 | 1 | `Broken()` _(in MapWaitCheck.Broken)_ |  |
| 462 | 103 | `static void failures(byte[] fixture) throws Exception` |  |

### 4. NOTHING HELD AT THE LEAST PRIORITY (lines 566-737)

| line | len | member | says |
|---:|---:|---|---|
| 571 | 15 | **type** `record Slow(int n, CountDownLatch in, CountDownLatch go)` | A key that stands still as it is kept, until told. |
| 572 | 1 | `public int hashCode()` _(in MapWaitCheck.Slow)_ |  |
| 574 | 11 | `public boolean equals(Object o)` _(in MapWaitCheck.Slow)_ |  |
| 588 | 8 | **type** `record Probe(int n, List<Integer> seen)` | A key that says what priority it is asked at. |
| 589 | 4 | `public int hashCode()` _(in MapWaitCheck.Probe)_ |  |
| 594 | 1 | `public boolean equals(Object o)` _(in MapWaitCheck.Probe)_ |  |
| 598 | 9 | `static int waitsAt(Object lock, Callable<Object> what) throws Exception` | The priority a thread of least priority waits at for a lock somebody holds, which is the one it would hold it at; -1 where it never came to it. |
| 608 | 5 | `private static java.lang.reflect.Field field(Class<?> of, String name) throws Exception` |  |
| 614 | 105 | `static void priorities(byte[] fixture) throws Exception` |  |
| 721 | 10 | **type** `static final class Puts<V> extends java.util.concurrent.ConcurrentHashMap<Long, V>` | A memory that says what priority it is kept in at. |
| 724 | 1 | `Puts(List<Integer> at)` _(in MapWaitCheck.Puts)_ |  |
| 726 | 4 | `public V put(Long key, V thing)` _(in MapWaitCheck.Puts)_ |  |
| 733 | 4 | `private static boolean building(Thread t)` | Whether a thread is in a world's cells pass, which is made under the world's lock. |

### 5. THE PICTURE (lines 738-873)

| line | len | member | says |
|---:|---:|---|---|
| 742 | 131 | `static void picture(byte[] fixture) throws Exception` |  |

### 6. THE DEPOSITS (lines 874-1003)

| line | len | member | says |
|---:|---:|---|---|
| 879 | 19 | **type** `static final class Later implements DepositMarks.Away` | An Away whose reads run when the check says. |
| 880 | 1 | **type** `record Job(Runnable world, Runnable back)` _(in MapWaitCheck.Later)_ |  |
| 884 | 4 | `public void read(Runnable world, Runnable back)` _(in MapWaitCheck.Later)_ |  |
| 890 | 7 | `boolean one() throws Exception` _(in MapWaitCheck.Later)_ | The oldest read run on another thread, and handed back on this one. |
| 899 | 104 | `static void deposits(byte[] fixture) throws Exception` |  |

### 7. THE WINDOW (lines 1004-1264)

| line | len | member | says |
|---:|---:|---|---|
| 1010 | 8 | `static long fxReads(Gate gate)` |  |
| 1020 | 11 | `static void month(MapWaitBench b) throws Exception` | A month of the window's city, its report not printed. |
| 1032 | 164 | `static void window(byte[] fixture) throws Exception` |  |
| 1198 | 46 | `static void pointerProbe(byte[] fixture) throws Exception` | Negative before-code probe: deliberately calls the legacy readers on FX, and is red even here with mwt2.probe=true. |
| 1245 | 19 | `static void probeRead(byte[] fixture, String name, Callable<Object> what) throws Exception` |  |

### 8. The pointer, the card and the island hatch (MWT2) (lines 1265-1750)

| line | len | member | says |
|---:|---:|---|---|
| 1267 | 49 | `static void pointerReads(byte[] fixture) throws Exception` |  |
| 1317 | 14 | `static void privateReader(byte[] fixture, CityLand land) throws Exception` |  |
| 1332 | 14 | `static void separateGeology(byte[] fixture) throws Exception` |  |
| 1347 | 9 | `static Gate coldInputs(byte[] fixture, MapWaitBench b) throws Exception` |  |
| 1358 | 4 | `static boolean inputReturns(Run<?> input, Gate gate) throws Exception` | A deliberately reintroduced FX read ends the observation immediately, instead of waiting out ANSWERS_S. |
| 1363 | 10 | `static boolean fxBehindRead(Gate gate)` |  |
| 1374 | 158 | `static void pointerWindow(byte[] fixture) throws Exception` |  |
| 1533 | 58 | `static void islandReplay(byte[] fixture) throws Exception` |  |
| 1593 | 8 | `static Gate coldRetained(byte[] fixture) throws IOException` | The disk is cold again, but complete UI answers remain in hand: a redraw must use those answers alone. |
| 1603 | 35 | `static void nonemptyAnswers(LandReads reads, CityLand land, LandMarket market) throws Exception` | An actual free field and its measured parcel make empty field/ring/type mutations observable. |
| 1640 | 16 | `static void listedCardWindow(byte[] fixture) throws Exception` | The funding fixture has its own scratch city, so its default cannot affect another map law. |
| 1658 | 12 | `static LandParcel listedField(LandmassCheck.City c, Deposit f)` | Real owned ground north of a field causes GridOffers' normal frontier listing to include that field. |
| 1672 | 63 | `static void listedCard(byte[] fixture, LandmassCheck.City c, MapWaitBench b, Deposit field) throws Exception` | A positive single offer also takes the office's row path, and Enter uses exactly the card's complete answer. |
| 1736 | 13 | `static Deposit freeField(CityLand land)` |  |

