# GCL1: the display harnesses' spurious GCLocker out-of-memory in the suite

The requirement is GCL1's row in `QUEUE.md` and its brief, `docs/queue/GCL1.md`. Built on da4d65d29; a
process batch, untagged (the game does not change). One session, no slices.

## 1. What was found

**The three lost runs** (each read in its kept log):

| run | harness | thread | at | allocating |
|---|---|---|---|---|
| AP12, 12-02 (d1f41270e) | MoneyPagesCheck | `city-map` | | 524,290 words: a 1024 x 1024 `int[]`, 4 MB |
| UX22, 12-04 (laptop `Temp/cbs-kept-UX22/cbs-gate-UX22-ApkglL85`) | MapHooksCheck | `JavaFX Application Thread` | 172.3 s | 1,036,802 words: a 1920 x 1080 `int[]`, 8 MB |
| UX21, 12-05 (box `~/cbs/runs/cbs-gate-UX21-FVueDLW5`) | MapHooksCheck | `QuantumRenderer-0` | 175.3 s | the same 8 MB |

Both MapHooksCheck deaths came at the same place, after "...and so once the view has the site in it", each
`[warning][gc,alloc] <thread>: Retried waiting for GCLocker too often allocating N words` and then
`Terminating due to java.lang.OutOfMemoryError: Java heap space` (AllChecks' `-XX:+ExitOnOutOfMemoryError`, KTO1).

**The cause, in JDK 21's source** (openjdk/jdk21u, `src/hotspot/share/gc/g1/g1CollectedHeap.cpp`): in
`attempt_allocation_humongous`, and the same in `attempt_allocation_slow`, an allocation that finds no room asks for a
collection; while any thread is inside a JNI critical region (`GCLocker::needs_gc()`), it cannot, so it
`GCLocker::stall_until_clear()`s and counts. Past `GCLockerRetryAllocationCount` waits it logs that warning and returns
null: an OutOfMemoryError with no leak behind it. The flag is in `gc/shared/gc_globals.hpp`:
`product(uintx, GCLockerRetryAllocationCount, 2, DIAGNOSTIC, ...)`, so the third wait is the last and a diagnostic flag
needs `-XX:+UnlockDiagnosticVMOptions` before it. On the box's Temurin 21.0.13, `-XX:+PrintFlagsFinal` shows
`uintx GCLockerRetryAllocationCount = 100 {diagnostic} {command line}` with the unlock; without it the JVM refuses to start
("is diagnostic and must be enabled via -XX:+UnlockDiagnosticVMOptions", and "The unlock option must precede").
The laptop's Oracle 21.0.4 has the same default, 2.

**Who holds the region:** JavaFX's software pipeline, which is what Monocle draws with (`-Dprism.order=sw`). In jfx21u's
`native-prism-sw/JJavaSurface.c`, `surface_acquire` takes the frame's `int[]` through `GetPrimitiveArrayCritical` (line
148) for every Pisces draw, so the renderer is in and out of critical regions all the time it paints. The JDK's own zip
code does the same (`Inflater.c`, `CRC32.c`).

**The JDK's documentation:** JEP 423 (Region Pinning for G1, JDK 22): G1 "disabl[es] GC during every critical region",
with "unnecessary out-of-memory conditions due to thread starvation"; from JDK 22 G1 pins the regions instead and has no
such wait. So the cause is the brief's, confirmed, with one correction: the give-up comes after three waits, not two.

## 2. The measurement

### The probe

`GcLockerProbe` (scratch, not in the tree; its source is in the appendix and on the box at
`~/cbs/scratch/GCL1/GcLockerProbe.java`): JavaFX on Monocle, software renderer, a 1920 x 1080 scene of 600 rotated
gradient shapes redrawn every pulse; two worker threads allocating the 8 MB buffer in a loop; two threads inflating in a
loop (zip's critical regions); an 800 MB live set replaced piece by piece. Each JVM has the suite's `-Xmx2048m -Xms64m`
and G1; three run at once, as the suite's pool does (`AllChecks.PARALLEL`). 60 s each, on the laptop (12 builders beside
it), counting G1's own lines (`-Xlog:gc+alloc=trace`).

| `GCLockerRetryAllocationCount` | gave up (three JVMs) | 8 MB buffers made | waits |
|---|---|---|---|
| 2 (JDK 21's) | **24** (11, 8, 5) | 28,155 | 5,193 |
| 5 | 1 | 27,604 | 5,009 |
| 10 | 0 | 28,190 | 5,138 |
| 20 | 0 | 27,746 | 5,427 |
| **100** | **0** | 27,046 | 4,953 |
| 2, with `-XX:G1HeapRegionSize=32m` | 0 | 23,217 (-18%) | 7,490 (+44%) |
| 2, one JVM alone for 180 s | 48 | 49,527 | 8,907 |

- **The flag does what it says and nothing else:** the same work, the same waits, the same full collections (216 against
  211), no give-up.
- **Fewer at once does not help:** one JVM alone gave up 0.97 times per 1,000 buffers, three at once 0.85. The waits are
  inside one JVM, between its own threads; a quieter machine only lengthens them.
- **The heap has to be full of uncollected garbage first.** With no live set (two or four workers) a probe waited 400 to
  600 times a minute and never gave up. Every give-up came with the heap at 2,003-2,014 MB of 2,048 and an "Evacuation
  Failure", while its live data was about 1 GB: the collections the critical regions put off are what fills it. That is
  why the harnesses die late in a run (172 and 175 s into MapHooksCheck), and why a run alone, or a repeat, passes.

### The real harnesses

MapHooksCheck, MoneyPagesCheck and PanelPagesCheck, three at once under AllChecks' soft pool on the laptop, on Monocle
with the box's display options, G1's trace on:

| | MapHooksCheck | MoneyPagesCheck | PanelPagesCheck | gave up | verdict |
|---|---|---|---|---|---|
| before (da4d65d29) | 20 critical-region collections, 9 waits (two in a row on one thread) | 94 and 21 | 19 and 0 | 0 | all OK, 1,039 s |
| after (accbef8dc, the same base) | 23 and 8 (two in a row once) | 98 and 19 | 11 and 1 | 0 | all OK, 1,062 s |

So the harnesses themselves take the path: the renderer, the FX thread, `city-map` and `globe-picture` all waited on a
critical region, and MapHooksCheck came within one wait of the give-up. On the laptop none gave up; the box's three
failures are its rate: 3 of the 93 kept runs there since 12-01 that ran the display harnesses (counted by MapHooksCheck's log), about one in 30.

### On the box

The same probe on the box's Temurin 21.0.13, in a gap between HF1's dry run and its next job (11:10-11:13 there, under
`check-box.sh --reserve GCL1 6`, released after), three at once, 60 s each (`~/cbs/scratch/GCL1/box-probe.sh`, its logs
in `out/`):

| `GCLockerRetryAllocationCount` | gave up (three JVMs) | 8 MB buffers made | waits |
|---|---|---|---|
| 2 (JDK 21's) | **51** (15, 18, 18) | 55,796 | 10,683 |
| **100** | **0** | 54,867 | 10,762 |

The box is twice the laptop's speed and gives up at about the same rate per buffer (0.91 per 1,000 against 0.85), and
with the flag not once: the cause and the mend are the same there. Three minutes of the box were all it took; the real
suite's own rate after the mend is for the gates to show (one in 30 runs before).

## 3. What changed

- **`AllChecks.command`**: every harness JVM gets `-XX:+UnlockDiagnosticVMOptions
  -XX:GCLockerRetryAllocationCount=100` while the JDK is older than 22 (`Runtime.version().feature() < 22`; the child runs
  the runner's own `java.home`). The dial is `AllChecks.GCLOCKER_RETRIES`.
- **`KnownRedsCheck` section 9** (a harness out of memory ends at once, KTO1's): two new assertions.
  - The command carries the option, the unlock before it, for a display harness and a plain one.
  - **The real leak, still red:** `MemoryFixture critical` leaks as before (1 MB arrays, humongous in its 64 MB heap) while
    four threads inflate in a loop, so a JNI critical region is held nearly all the while. Started as AllChecks starts a
    harness, it must end with the JVM's own out-of-memory exit within `MEMORY_SECONDS`. Its G1 waits are printed, not
    asserted (they vary with scheduling).
- **`docs/gatebox.md`**: the options and why, under "The machine".

## 4. The calls

- ★ **The retry count, not the region size, the pool or the JDK.** The region size (32 MB keeps the 8 MB buffer out of the
  humongous path) also ended the give-ups in the probe, but cost 18% of the work and 44% more waits, changes G1's sizing for
  every harness (64 regions in 2 GB), and leaves the small-allocation path its count of 2; a 16 MB buffer is humongous
  again. Fewer at once measured no better (above) and slows the suite. JDK 22 or 25 on the box removes the cause, but the
  suite would then test a JDK the game does not ship on (the pom's release 21); when the project moves, the `< 22` guard
  drops the flag by itself, and nothing else in the tree names it.
- ★ **100, not 10.** 10 was enough in the probe; 100 is the margin for a busier box. The cost falls only on a real leak,
  which then waits out its critical regions up to 100 times before its error: at most 0.40 s in the fixture, JVM start
  included, against `MEMORY_SECONDS` 30 and `HARNESS_SECONDS` 1,740. Even with no bound (the count at `Integer.MAX_VALUE`, a
  mutation) the leak ended red, after 500 waits: a collection lands between critical regions in the end.
- ★ **Every harness, not only `DISPLAY`.** The waits are the JVM's, not JavaFX's (the zip code holds critical regions too),
  BuildMenuCheck and others start JavaFX without being on that list, and the flag changes nothing where no critical region
  is held.
- **Four threads in the fixture, not two.** With two, 6 of 30 runs never waited on a region (the premise absent); with four,
  29 of 30 waited (1 to 102 times; 4 of them to the limit, out of memory by that road), and all 30 ended out of memory
  with exit 3; in 15 more, timed, the slowest took 0.40 s with its JVM's start.
- **Not the game's own JVM.** The game sets no `prism.order`, so on Windows JavaFX draws through Direct3D and falls back
  to Pisces only without it; nothing shows a player meeting this, and it is not the runner's to change.

## 5. The checks

The harnesses on the laptop (the box ran UX21's, then HF1's dry run); the pick is ALL (AllChecks changed), so the dry
run judges the rest. Review: `pick.sh` says not needed (no money, saves or threading), and neither the threading nor the
gate's verdict logic moves.

- `./batch-check.sh --fast`: green on accbef8dc and after merging main (UX21, 0.9.280) on b5742ec5b.
- `./batch-check.sh ObservationCheck DeterminismCheck PriceLevelCheck KnownRedsCheck` (the harnesses that start children
  through `AllChecks.command`, and the changed one): OK, 4 harnesses. TimingCheck by hand (its name would pull
  KeptTimingCheck in): 119 OK.
- MapHooksCheck, MoneyPagesCheck and PanelPagesCheck on Monocle, three at once, before and after: all OK (section 2).
- KnownRedsCheck 9 by mutation, each in a scratch build of the changed classes:
  - the option taken out of `AllChecks.command`: the new command line red, alone (1 FAILED);
  - the fixture's leak bounded (it drops what it holds past 16 MB): the new leak line red, with section 9's four
    lines that share the fixture (5 FAILED);
  - the count at `Integer.MAX_VALUE`: all green, the leak out of memory after 500 waits (section 4).
- On the box: the flag and its unlock on its own JDK (section 1), the probe before and after (section 2).
- The dry run on the box (`/home/jerus/cbs/runs/cbs-gate-GCL1-fLzIzCas`, main e6b876934): exit 0 in 2,697 s, known red
  only (the 11 harnesses UX21's gate had, PrizeCheck green this time), and no `Retried waiting for GCLocker` in any
  harness's log.

## 6. Line count (one in, one out)

`git diff --numstat origin/main`, without the generated docs, the notes and the ship file, counted as KTO1 did:

- **What a session reads:** `docs/gatebox.md` +5 -0, the options and their reason, which the brief asks for there; the
  contract, the orchestrator's page and `CLAUDE.md` are untouched.
- **The code that decides:** `AllChecks` +5 -0 (the option, its guard and WHY, the dial and its sentence).
- **Its check:** `KnownRedsCheck` +31 -1 (the fixture's four inflating threads, the constant, three imports, two
  assertions and the printed waits).
- In all +41 -1. Nothing in the process became idle with this: no rule or step was about these reds (the orchestrator's way
  with them, "run it alone on the box and mail both", lived in a memory note, which goes with this batch). So the
  rule is not met by removal; the reading part is 5 lines.

## For the manual

Nothing: the game does not change.

## Appendix: the probe

<details><summary>GcLockerProbe.java and run.sh (javac against target/classpath.txt; on the box ~/cbs/scratch/GCL1)</summary>

Arguments: seconds, allocating workers, inflating threads, live set in MB; the table's runs are `run.sh TAG 60 2 2 3 [options]` with `LIVE=800`.

```java
import javafx.animation.AnimationTimer;
import javafx.application.Platform;
import javafx.scene.Group;
import javafx.scene.Scene;
import javafx.scene.paint.Color;
import javafx.scene.paint.CycleMethod;
import javafx.scene.paint.LinearGradient;
import javafx.scene.paint.Stop;
import javafx.scene.shape.Circle;
import javafx.scene.shape.Rectangle;
import javafx.scene.shape.Shape;
import javafx.scene.text.Font;
import javafx.scene.text.Text;
import javafx.stage.Stage;
import java.util.ArrayList;
import java.util.List;
import java.util.Random;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.atomic.AtomicLong;

/** GCL1's probe: a 1920 x 1080 scene redrawn every pulse in software (the renderer inside Pisces' JNI critical regions),
 *  while the FX thread allocates the display harnesses' 8 MB int buffer (1920 x 1080, 1036802 words) and snapshots the scene. */
public class GcLockerProbe {
    public static void main(String[] a) throws Exception {
        int seconds = Integer.parseInt(a[0]);
        CountDownLatch up = new CountDownLatch(1);
        Platform.startup(up::countDown);
        up.await();
        AtomicLong bufs = new AtomicLong(), snaps = new AtomicLong(), ooms = new AtomicLong();
        Platform.runLater(() -> {
            Group g = new Group();
            Random r = new Random(1);
            List<Shape> shapes = new ArrayList<>();
            for (int i = 0; i < 600; i++) {
                double x = r.nextDouble() * 1920, y = r.nextDouble() * 1080;
                Shape s = switch (i % 3) {
                    case 0 -> new Circle(x, y, 20 + r.nextDouble() * 80);
                    case 1 -> { Text t = new Text(x, y, "Civic Ledger " + i); t.setFont(Font.font(14 + r.nextInt(30))); yield t; }
                    default -> new Rectangle(x, y, 30 + r.nextDouble() * 300, 30 + r.nextDouble() * 150);
                };
                s.setFill(new LinearGradient(0, 0, 1, 1, true, CycleMethod.NO_CYCLE,
                        new Stop(0, Color.hsb(r.nextDouble() * 360, 0.7, 0.9, 0.6)), new Stop(1, Color.hsb(r.nextDouble() * 360, 0.5, 0.6, 0.8))));
                s.setStroke(Color.BLACK);
                s.setRotate(r.nextDouble() * 360);
                shapes.add(s);
            }
            g.getChildren().addAll(shapes);
            Scene scene = new Scene(g, 1920, 1080);
            Stage st = new Stage();
            st.setScene(scene);
            st.show();
            new AnimationTimer() {
                long n;
                Object keep;
                @Override public void handle(long now) {
                    n++;
                    for (Shape s : shapes) s.setRotate(s.getRotate() + 0.7);
                    try {
                        int[] buf = new int[1920 * 1080];
                        buf[(int) (n % buf.length)] = 1;
                        keep = buf;
                        bufs.incrementAndGet();
                        if (n % 3 == 0) { keep = scene.snapshot(null); snaps.incrementAndGet(); }
                    } catch (OutOfMemoryError e) {
                        ooms.incrementAndGet();
                    }
                    List<double[]> junk = new ArrayList<>();
                    for (int i = 0; i < 30000; i++) junk.add(new double[4]);
                }
            }.start();
        });
        int workers = a.length > 1 ? Integer.parseInt(a[1]) : 0;   // threads that allocate the 8 MB buffer in a loop, as a harness's model and screens do
        for (int w = 0; w < workers; w++) {
            Thread t = new Thread(() -> {
                Object[] ring = new Object[12];
                for (long k = 0; ; k++) {
                    try {
                        ring[(int) (k % ring.length)] = new int[1920 * 1080];
                        bufs.incrementAndGet();
                    } catch (OutOfMemoryError e) {
                        ooms.incrementAndGet();
                    }
                    List<double[]> junk = new ArrayList<>();
                    for (int i = 0; i < 20000; i++) junk.add(new double[4]);
                }
            }, "worker-" + w);
            t.setDaemon(true);
            t.start();
        }
        int critical = a.length > 2 ? Integer.parseInt(a[2]) : 0;   // threads inside JNI critical regions most of the time, as zip reads and Pisces are
        byte[] plain = new byte[4 << 20];
        new Random(2).nextBytes(plain);
        for (int i = 0; i < plain.length; i += 3) plain[i] = 0;
        java.util.zip.Deflater d = new java.util.zip.Deflater(1);
        d.setInput(plain); d.finish();
        byte[] packed = new byte[plain.length + 1024];
        int packedLength = d.deflate(packed);
        for (int c = 0; c < critical; c++) {
            Thread t = new Thread(() -> {
                byte[] out = new byte[4 << 20];
                while (true) {
                    java.util.zip.Inflater inf = new java.util.zip.Inflater();
                    inf.setInput(packed, 0, packedLength);
                    try { inf.inflate(out); } catch (java.util.zip.DataFormatException e) { throw new IllegalStateException(e); }
                    inf.end();
                }
            }, "critical-" + c);
            t.setDaemon(true);
            t.start();
        }
        int liveMb = a.length > 3 ? Integer.parseInt(a[3]) : 0;   // a live set, replaced piece by piece, so the heap is full and holed as a played city's is
        if (liveMb > 0) {
            Thread t = new Thread(() -> {
                Random r = new Random(3);
                Object[] live = new Object[liveMb * 16];
                for (int i = 0; i < live.length; i++) live[i] = new byte[(32 << 10) + r.nextInt(64 << 10)];
                while (true) {
                    try { live[r.nextInt(live.length)] = new byte[(16 << 10) + r.nextInt(96 << 10)]; } catch (OutOfMemoryError e) { ooms.incrementAndGet(); }
                    if (r.nextInt(64) == 0) Thread.onSpinWait();
                }
            }, "live");
            t.setDaemon(true);
            t.start();
        }
        Thread.sleep(seconds * 1000L);
        System.out.println("probe: " + bufs + " buffers, " + snaps + " snapshots, " + ooms + " OOM caught (FX thread and workers) in " + seconds + " s");
        System.exit(0);
    }
}
```

```sh
#!/bin/sh
# run.sh TAG SECONDS WORKERS CRITICAL COPIES [JVM options...]: COPIES probes at once, each with the suite's heap options and Monocle's software renderer
P=C:/Users/Jerus/AppData/Local/Temp/gcl1-probe; TAG=$1 S=$2 W=$3 C=$4 N=$5; shift 5
CP="$P/classes;$(cat /c/Users/Jerus/Documents/NetBeansProjects/CityBuilderSim/.claude/worktrees/cl-GCL1/target/classpath.txt)"
unset JDK_JAVA_OPTIONS; PIDS=
for i in $(seq 1 $N); do
  java -Xmx2048m -Xms64m "$@" -Dglass.platform=Monocle -Dmonocle.platform=Headless -Dprism.order=sw -Dheadless.geometry=1920x1080-32 \
    "-Xlog:gc+alloc=trace,gc=info:file=$P/out/$TAG-$i-gc.log" -cp "$CP" GcLockerProbe $S $W $C ${LIVE:-0} > $P/out/$TAG-$i.out 2>&1 &
  PIDS="$PIDS $!"
done
echo "pids$PIDS"; wait
for i in $(seq 1 $N); do
  printf '%s-%s: %s | stalls %s, GCLocker GCs %s, gave up %s\n' $TAG $i "$(grep -o 'probe: .*' $P/out/$TAG-$i.out)" \
    "$(grep -c 'Stall until clear' $P/out/$TAG-$i-gc.log)" "$(grep -c 'GCLocker Initiated GC' $P/out/$TAG-$i-gc.log)" "$(grep -c 'Retried waiting' $P/out/$TAG-$i-gc.log)"
done
```

</details>
