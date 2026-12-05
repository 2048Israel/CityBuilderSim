<!-- gate-run: /home/jerus/cbs/runs/cbs-gate-GCL1-fLzIzCas -->
<!-- readiness: provisional -->
## changelog
### GCL1 — the display harnesses' spurious GCLocker out-of-memory — 2026-12-05, ready, see docs/queue/GCL1-notes.md
Three dry runs (AP12, UX22, UX21) were lost to `Retried waiting for GCLocker too often` and an OutOfMemoryError in
MoneyPagesCheck or MapHooksCheck, each green alone. JDK 21's G1 gives an allocation up after three waits on another
thread's JNI critical region (`GCLockerRetryAllocationCount`, 2, a diagnostic flag); on Monocle the software renderer holds
one for every Pisces draw, and the collections it puts off fill the heap late in a run. AllChecks now starts every harness
JVM on JDK 21 with `-XX:+UnlockDiagnosticVMOptions -XX:GCLockerRetryAllocationCount=100` (`AllChecks.GCLOCKER_RETRIES`;
JDK 22's region pinning, JEP 423, needs none, and the guard drops it). A probe at the suite's three at once gave up 24
times in three JVM-minutes at 2 (51 on the box), once at 5, never at 10 or 100, for the same work; fewer at once did not
help, and 32 MB regions cost 18% of it. KnownRedsCheck 9: a real leak beside four threads in critical regions still ends
red within 30 s. `docs/gatebox.md` names the options. Untagged: the game does not change.
