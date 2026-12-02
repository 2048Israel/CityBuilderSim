# MapWaitCheck.java - 1,187 lines · 45 methods · 3 constants · harnesses

`ham/citybuildersim/MapWaitCheck.java` - generated 2026-12-02 by CodeMap; line numbers are as of that run.

> Proves that the map never waits for the Earth's picture (MWT1): a tile of the Earth's data that is in memory is handed over, and another
> is read, while a third is in its read; the planet's picture is made when the view is about to need it, on a share of the cores; nothing
> the screen or the month can want is held at the least priority; and the window's own thread reads nothing of the planet to draw its map.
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

**Uses:** [World](World.md) (56), [EarthData](EarthData.md) (48), [GlobePicture](GlobePicture.md) (47), [LandmassCheck](LandmassCheck.md) (40), [DepositMarks](DepositMarks.md) (22), [EarthTerrain](EarthTerrain.md) (15), [MapFrame](MapFrame.md) (14), [MapTiles](MapTiles.md) (10), [MapWaitBench](MapWaitBench.md) (9), [Resource](Resource.md) (6), [Deposit](Deposit.md) (6), [EarthMemory](EarthMemory.md) (4), [GlobeFrame](GlobeFrame.md) (4), [Geology](Geology.md) (3), [EarthCheck](EarthCheck.md) (2), [LandMap](LandMap.md) (2), [CityLand](CityLand.md) (1)

## Sections

| line | section |
|---:|---|
| 92 | · the apparatus |
| 269 | 1. A READ HOLDS NO OTHER'S |
| 329 | 2. THE BYTES, THE BOUND AND THE COUNTS |
| 445 | 3. A READ THAT FAILS, A READ THAT IS INTERRUPTED |
| 557 | 4. NOTHING HELD AT THE LEAST PRIORITY |
| 729 | 5. THE PICTURE |
| 865 | 6. THE DEPOSITS |
| 995 | 7. THE WINDOW |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 57 | `MapWaitCheck.out` | `System.out` |  |
| 61 | `MapWaitCheck.LIMIT_S` | `120` | How long a call that should come back is waited for before it is a hang, seconds. |
| 999 | `MapWaitCheck.FX` | `"JavaFX Application Thread"` |  |

## Fields (state)

| line | field | says |
|---:|---|---|
| 58 | `static int fails` |  |
| 99 | `private final List<Read> reads` |  |
| 100 | `private final Set<Thread> stuck` |  |
| 101 | `private volatile BiPredicate<Long, Thread> hold` |  |
| 103 | `private final Set<Long> seen` | Every place in the file that has been read, kept over clear(). |
| 105 | `volatile Callable<Throwable> fail` | What a read throws, asked after it is let go; null for a read that goes through. |
| 107 | `volatile String traced` | Whose reads are noted with where they came from: a thread's name. |
| 188 | `private final Callable<T> what` |  |
| 189 | `volatile T got` |  |
| 190 | `volatile Throwable threw` |  |
| 191 | `volatile boolean interruptedAfter` |  |
| 192 | `volatile int priorityAfter` |  |
| 713 | `private final transient List<Integer> at` |  |
| 872 | `final Deque<Job> jobs` |  |
| 873 | `int asked` |  |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 55 | 1133 | **type** `public final class MapWaitCheck` | Proves that the map never waits for the Earth's picture (MWT1): a tile of the Earth's data that is in memory is handed over, and another is read, while a third is in its read; the planet's picture is made when the vie... |
| 63 | 4 | `static void check(String label, boolean ok)` |  |
| 68 | 10 | `public static void main(String[] args)` |  |
| 79 | 12 | `private static void sections() throws Exception` |  |

### the apparatus (lines 92-268)

| line | len | member | says |
|---:|---:|---|---|
| 95 | 90 | **type** `static final class Gate implements EarthData.Tap` | A tap on the file's reads: each noted with its thread, and those `hold` names stuck until it is let go, or failed. |
| 97 | 1 | **type** `record Read(long pos, String thread, long id, int priority, String stack)` _(in MapWaitCheck.Gate)_ |  |
| 109 | 40 | `public void reading(long pos, int len) throws IOException` _(in MapWaitCheck.Gate)_ |  |
| 150 | 4 | `synchronized void hold(BiPredicate<Long, Thread> which)` _(in MapWaitCheck.Gate)_ |  |
| 155 | 1 | `void letGo()` _(in MapWaitCheck.Gate)_ |  |
| 158 | 9 | `synchronized boolean stuck(int n) throws InterruptedException` _(in MapWaitCheck.Gate)_ | Waits until `n` threads are stuck: false after LIMIT_S. |
| 168 | 1 | `synchronized int stuckNow()` _(in MapWaitCheck.Gate)_ |  |
| 170 | 1 | `synchronized List<Thread> stuckThreads()` _(in MapWaitCheck.Gate)_ |  |
| 172 | 3 | `List<Read> reads()` _(in MapWaitCheck.Gate)_ |  |
| 176 | 1 | `long readsAt(long pos)` _(in MapWaitCheck.Gate)_ |  |
| 178 | 1 | `void clear()` _(in MapWaitCheck.Gate)_ |  |
| 181 | 3 | `Set<Long> seen()` _(in MapWaitCheck.Gate)_ | The places read so far. |
| 187 | 38 | **type** `static final class Run<T> extends Thread` | A call on a thread of its own. |
| 194 | 6 | `Run(String name, int priority, Callable<T> what)` _(in MapWaitCheck.Run)_ |  |
| 201 | 9 | `public void run()` _(in MapWaitCheck.Run)_ |  |
| 211 | 1 | `static<T> Run<T> start(String name, Callable<T> what)` _(in MapWaitCheck.Run)_ |  |
| 213 | 5 | `static<T> Run<T> start(String name, int priority, Callable<T> what)` _(in MapWaitCheck.Run)_ |  |
| 220 | 4 | `boolean ends() throws InterruptedException` _(in MapWaitCheck.Run)_ | Whether it came to its end, waited for LIMIT_S. |
| 227 | 10 | `static boolean endsWhileStuck(Thread t, Gate gate, Thread held) throws InterruptedException` | Whether `t` comes to its end with `held` still stuck in its read: false the moment it is seen waiting for a lock `held` has. |
| 239 | 8 | `static boolean until(BooleanSupplier what) throws InterruptedException` | Waits for something another thread will do: false after LIMIT_S. |
| 249 | 4 | `static boolean waits(Thread t, Gate gate) throws InterruptedException` | Whether `t` waits for another thread: seen so, or stuck, or ended, before LIMIT_S - the first it comes to. |
| 255 | 5 | `static List<Integer> blobs(EarthData d, String layer)` | The tiles of a layer that hold a blob. |
| 261 | 1 | `static long at(EarthData d, String layer, int i)` |  |
| 263 | 5 | `static List<Thread> named(String name)` |  |

### 1. A READ HOLDS NO OTHER'S (lines 269-328)

| line | len | member | says |
|---:|---:|---|---|
| 273 | 55 | `static void reads(byte[] fixture) throws Exception` |  |

### 2. THE BYTES, THE BOUND AND THE COUNTS (lines 329-444)

| line | len | member | says |
|---:|---:|---|---|
| 333 | 111 | `static void bytesAndCounts(byte[] fixture) throws Exception` |  |

### 3. A READ THAT FAILS, A READ THAT IS INTERRUPTED (lines 445-556)

| line | len | member | says |
|---:|---:|---|---|
| 449 | 3 | **type** `static final class Broken extends Error` |  |
| 450 | 1 | `Broken()` _(in MapWaitCheck.Broken)_ |  |
| 453 | 103 | `static void failures(byte[] fixture) throws Exception` |  |

### 4. NOTHING HELD AT THE LEAST PRIORITY (lines 557-728)

| line | len | member | says |
|---:|---:|---|---|
| 562 | 15 | **type** `record Slow(int n, CountDownLatch in, CountDownLatch go)` | A key that stands still as it is kept, until told. |
| 563 | 1 | `public int hashCode()` _(in MapWaitCheck.Slow)_ |  |
| 565 | 11 | `public boolean equals(Object o)` _(in MapWaitCheck.Slow)_ |  |
| 579 | 8 | **type** `record Probe(int n, List<Integer> seen)` | A key that says what priority it is asked at. |
| 580 | 4 | `public int hashCode()` _(in MapWaitCheck.Probe)_ |  |
| 585 | 1 | `public boolean equals(Object o)` _(in MapWaitCheck.Probe)_ |  |
| 589 | 9 | `static int waitsAt(Object lock, Callable<Object> what) throws Exception` | The priority a thread of least priority waits at for a lock somebody holds, which is the one it would hold it at; -1 where it never came to it. |
| 599 | 5 | `private static java.lang.reflect.Field field(Class<?> of, String name) throws Exception` |  |
| 605 | 105 | `static void priorities(byte[] fixture) throws Exception` |  |
| 712 | 10 | **type** `static final class Puts<V> extends java.util.concurrent.ConcurrentHashMap<Long, V>` | A memory that says what priority it is kept in at. |
| 715 | 1 | `Puts(List<Integer> at)` _(in MapWaitCheck.Puts)_ |  |
| 717 | 4 | `public V put(Long key, V thing)` _(in MapWaitCheck.Puts)_ |  |
| 724 | 4 | `private static boolean building(Thread t)` | Whether a thread is in a world's cells pass, which is made under the world's lock. |

### 5. THE PICTURE (lines 729-864)

| line | len | member | says |
|---:|---:|---|---|
| 733 | 131 | `static void picture(byte[] fixture) throws Exception` |  |

### 6. THE DEPOSITS (lines 865-994)

| line | len | member | says |
|---:|---:|---|---|
| 870 | 19 | **type** `static final class Later implements DepositMarks.Away` | An Away whose reads run when the check says. |
| 871 | 1 | **type** `record Job(Runnable world, Runnable back)` _(in MapWaitCheck.Later)_ |  |
| 875 | 4 | `public void read(Runnable world, Runnable back)` _(in MapWaitCheck.Later)_ |  |
| 881 | 7 | `boolean one() throws Exception` _(in MapWaitCheck.Later)_ | The oldest read run on another thread, and handed back on this one. |
| 890 | 104 | `static void deposits(byte[] fixture) throws Exception` |  |

### 7. THE WINDOW (lines 995-1187)

| line | len | member | says |
|---:|---:|---|---|
| 1001 | 8 | `static long fxReads(Gate gate)` |  |
| 1011 | 11 | `static void month(MapWaitBench b) throws Exception` | A month of the window's city, its report not printed. |
| 1023 | 164 | `static void window(byte[] fixture) throws Exception` |  |

