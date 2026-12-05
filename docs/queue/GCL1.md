# GCL1 - the display harnesses' spurious GCLocker out-of-memory in the suite

A display harness sometimes dies in the gate's suite with `Retried waiting for GCLocker too often allocating N words`, followed by `OutOfMemoryError: Java heap space`. Run alone on the same commit, it is green. It has happened three times:

- 2026-12-02: AP12's dry run, MoneyPagesCheck (`city-map: ... allocating 524290 words`). Alone it was OK, and AP12 shipped 0.9.254.
- 2026-12-04: UX22's second dry run, MapHooksCheck. Alone on the box: 213 OK.
- 2026-12-05: UX21's second dry run at 32b2fc950, MapHooksCheck (`QuantumRenderer-0: Retried waiting for GCLocker too often`). Nothing the map draws had changed since its first dry run, which passed. Alone on the box: all OK in 226 s.

Each one costs a whole dry run, about 50 minutes of the box, because passing a red at the gate is Jerus's call only.

## The cause, as understood

On JDK 21, G1 gives up on a large (humongous) allocation after a few retries while another thread holds a JNI critical region, even when the heap has room. Here the other thread is Monocle's software renderer, and the allocation a map buffer. It depends on the box's load, not on the batch. JDK 22's region pinning (JEP 423) removes the GCLocker from G1.

## What must hold

- Check the cause against the JDK's own documentation and source first, and confirm it on the box: provoke it under load (the suite's parallel display harnesses), and record the rate before and after.
- Mend it in the runner, not in the harnesses. Candidates:
  - the JVM options AllChecks or the gate gives display harnesses (a retry count, if JDK 21 still has `GCLockerRetryAllocationCount`; or a heap or region size that keeps the map buffer out of humongous allocation);
  - fewer display harnesses at once;
  - the JDK the box runs.
  Pick by measurement. Name the options in `docs/gatebox.md`.
- No harness is weakened, and no check's law changes. A real OOM must still be red: show it by mutation, with a fixture that leaks.
- A process batch, untagged unless the game changes. The reviewer is not owed unless threading or the gate's verdict logic moves.
