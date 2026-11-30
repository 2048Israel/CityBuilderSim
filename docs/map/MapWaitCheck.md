# MapWaitCheck.java - 905 lines · 36 methods · 3 constants · harnesses

`ham/citybuildersim/MapWaitCheck.java` - generated 2026-11-30 by CodeMap; line numbers are as of that run.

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
>   3. A read that fails or is interrupted gives its tile up: the next that asks reads it, nobody is left waiting, and an interrupt does
>      not shut the file.
>   4. Nothing of the Earth's that another thread may wait for is held at the least priority.
>   5. The picture is made on a share of the cores once a city's map is open, leaves no thread, and the month's ground is read past it.
>   6. The deposits come back from the worker the same list, late, once, and never in another city.
>   7. In the window: opening a city on Earth starts no picture until the zoom asks for it; the screen's thread reads nothing of the
>      planet to draw the map, and draws while the worker and the picture are held; what comes late is drawn untouched.

**Uses:** [EarthData](EarthData.md) (41), [World](World.md) (37), [LandmassCheck](LandmassCheck.md) (33), [GlobePicture](GlobePicture.md) (29), [DepositMarks](DepositMarks.md) (19), [MapFrame](MapFrame.md) (8), [MapWaitBench](MapWaitBench.md) (8), [Resource](Resource.md) (6), [MapTiles](MapTiles.md) (6), [Deposit](Deposit.md) (6), [EarthTerrain](EarthTerrain.md) (5), [EarthMemory](EarthMemory.md) (4), [GlobeFrame](GlobeFrame.md) (4), [EarthCheck](EarthCheck.md) (2), [LandMap](LandMap.md) (2), [CityLand](CityLand.md) (1)

## Sections

| line | section |
|---:|---|
| 81 | · the apparatus |
| 250 | 1. A READ HOLDS NO OTHER'S |
| 310 | 2. THE BYTES, THE BOUND AND THE COUNTS |
| 426 | 3. A READ THAT FAILS, A READ THAT IS INTERRUPTED |
| 528 | 4. NOTHING HELD AT THE LEAST PRIORITY |
| 600 | 5. THE PICTURE |
| 684 | 6. THE DEPOSITS |
| 797 | 7. THE WINDOW |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 54 | `MapWaitCheck.out` | `System.out` |  |
| 58 | `MapWaitCheck.LIMIT_S` | `120` | How long a call that should come back is waited for before it is a hang, seconds. |
| 801 | `MapWaitCheck.FX` | `"JavaFX Application Thread"` |  |

## Fields (state)

| line | field | says |
|---:|---|---|
| 55 | `static int fails` |  |
| 88 | `private final List<Read> reads` |  |
| 89 | `private final Set<Thread> stuck` |  |
| 90 | `private volatile BiPredicate<Long, Thread> hold` |  |
| 92 | `volatile Callable<Throwable> fail` | What a read throws, asked after it is let go; null for a read that goes through. |
| 94 | `volatile String traced` | Whose reads are noted with where they came from: a thread's name. |
| 169 | `private final Callable<T> what` |  |
| 170 | `volatile T got` |  |
| 171 | `volatile Throwable threw` |  |
| 172 | `volatile boolean interruptedAfter` |  |
| 173 | `volatile int priorityAfter` |  |
| 691 | `final Deque<Job> jobs` |  |
| 692 | `int asked` |  |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 52 | 854 | **type** `public final class MapWaitCheck` | Proves that the map never waits for the Earth's picture (MWT1): a tile of the Earth's data that is in memory is handed over, and another is read, while a third is in its read; the planet's picture is made when the vie... |
| 60 | 4 | `static void check(String label, boolean ok)` |  |
| 65 | 15 | `public static void main(String[] args) throws Exception` |  |

### the apparatus (lines 81-249)

| line | len | member | says |
|---:|---:|---|---|
| 84 | 82 | **type** `static final class Gate implements EarthData.Tap` | A tap on the file's reads: each noted with its thread, and those `hold` names stuck until it is let go, or failed. |
| 86 | 1 | **type** `record Read(long pos, String thread, long id, int priority, String stack)` _(in MapWaitCheck.Gate)_ |  |
| 96 | 39 | `public void reading(long pos, int len) throws IOException` _(in MapWaitCheck.Gate)_ |  |
| 136 | 4 | `synchronized void hold(BiPredicate<Long, Thread> which)` _(in MapWaitCheck.Gate)_ |  |
| 141 | 1 | `void letGo()` _(in MapWaitCheck.Gate)_ |  |
| 144 | 9 | `synchronized boolean stuck(int n) throws InterruptedException` _(in MapWaitCheck.Gate)_ | Waits until `n` threads are stuck: false after LIMIT_S. |
| 154 | 1 | `synchronized int stuckNow()` _(in MapWaitCheck.Gate)_ |  |
| 156 | 1 | `synchronized List<Thread> stuckThreads()` _(in MapWaitCheck.Gate)_ |  |
| 158 | 3 | `List<Read> reads()` _(in MapWaitCheck.Gate)_ |  |
| 162 | 1 | `long readsAt(long pos)` _(in MapWaitCheck.Gate)_ |  |
| 164 | 1 | `void clear()` _(in MapWaitCheck.Gate)_ |  |
| 168 | 38 | **type** `static final class Run<T> extends Thread` | A call on a thread of its own. |
| 175 | 6 | `Run(String name, int priority, Callable<T> what)` _(in MapWaitCheck.Run)_ |  |
| 182 | 9 | `public void run()` _(in MapWaitCheck.Run)_ |  |
| 192 | 1 | `static<T> Run<T> start(String name, Callable<T> what)` _(in MapWaitCheck.Run)_ |  |
| 194 | 5 | `static<T> Run<T> start(String name, int priority, Callable<T> what)` _(in MapWaitCheck.Run)_ |  |
| 201 | 4 | `boolean ends() throws InterruptedException` _(in MapWaitCheck.Run)_ | Whether it came to its end, waited for LIMIT_S. |
| 208 | 10 | `static boolean endsWhileStuck(Thread t, Gate gate, Thread held) throws InterruptedException` | Whether `t` comes to its end with `held` still stuck in its read: false the moment it is seen waiting for a lock `held` has. |
| 220 | 8 | `static boolean until(BooleanSupplier what) throws InterruptedException` | Waits for something another thread will do: false after LIMIT_S. |
| 230 | 4 | `static boolean waits(Thread t, Gate gate) throws InterruptedException` | Whether `t` waits for another thread: seen so, or stuck, or ended, before LIMIT_S - the first it comes to. |
| 236 | 5 | `static List<Integer> blobs(EarthData d, String layer)` | The tiles of a layer that hold a blob. |
| 242 | 1 | `static long at(EarthData d, String layer, int i)` |  |
| 244 | 5 | `static List<Thread> named(String name)` |  |

### 1. A READ HOLDS NO OTHER'S (lines 250-309)

| line | len | member | says |
|---:|---:|---|---|
| 254 | 55 | `static void reads(byte[] fixture) throws Exception` |  |

### 2. THE BYTES, THE BOUND AND THE COUNTS (lines 310-425)

| line | len | member | says |
|---:|---:|---|---|
| 314 | 111 | `static void bytesAndCounts(byte[] fixture) throws Exception` |  |

### 3. A READ THAT FAILS, A READ THAT IS INTERRUPTED (lines 426-527)

| line | len | member | says |
|---:|---:|---|---|
| 430 | 3 | **type** `static final class Broken extends Error` |  |
| 431 | 1 | `Broken()` _(in MapWaitCheck.Broken)_ |  |
| 434 | 93 | `static void failures(byte[] fixture) throws Exception` |  |

### 4. NOTHING HELD AT THE LEAST PRIORITY (lines 528-599)

| line | len | member | says |
|---:|---:|---|---|
| 533 | 8 | **type** `record Probe(int n, List<Integer> seen)` | A key that says what priority it is looked up at: a map asks it under the map's lock. |
| 534 | 4 | `public int hashCode()` _(in MapWaitCheck.Probe)_ |  |
| 539 | 1 | `public boolean equals(Object o)` _(in MapWaitCheck.Probe)_ |  |
| 542 | 51 | `static void priorities(byte[] fixture) throws Exception` |  |
| 595 | 4 | `private static boolean building(Thread t)` | Whether a thread is in a world's cells pass, which is made under the world's lock. |

### 5. THE PICTURE (lines 600-683)

| line | len | member | says |
|---:|---:|---|---|
| 604 | 79 | `static void picture(byte[] fixture) throws Exception` |  |

### 6. THE DEPOSITS (lines 684-796)

| line | len | member | says |
|---:|---:|---|---|
| 689 | 19 | **type** `static final class Later implements DepositMarks.Away` | An Away whose reads run when the check says. |
| 690 | 1 | **type** `record Job(Runnable world, Runnable back)` _(in MapWaitCheck.Later)_ |  |
| 694 | 4 | `public void read(Runnable world, Runnable back)` _(in MapWaitCheck.Later)_ |  |
| 700 | 7 | `boolean one() throws Exception` _(in MapWaitCheck.Later)_ | The oldest read run on another thread, and handed back on this one. |
| 709 | 87 | `static void deposits(byte[] fixture) throws Exception` |  |

### 7. THE WINDOW (lines 797-905)

| line | len | member | says |
|---:|---:|---|---|
| 803 | 8 | `static long fxReads(Gate gate)` |  |
| 812 | 93 | `static void window(byte[] fixture) throws Exception` |  |

