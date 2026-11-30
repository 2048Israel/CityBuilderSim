<!-- readiness: provisional -->
## changelog
### KTO1 — a harness out of memory ends at once — 2026-11-30, ready, see docs/queue/KTO1-notes.md
On the nightly of 2026-11-30 KeptTimingCheck's FX thread outlived its OutOfMemoryError and hung the JVM to AllChecks' 1,740 s
limit, then three of the six runs of a timing pair did it again with the box held whole. Each harness JVM now has
`-XX:+ExitOnOutOfMemoryError`, and `AllChecks` reads the JVM's one line as a red of its own: without that a known red printed
before it covered the exit, and an out-of-memory read as known red only. KnownRedsCheck section 9 shows a child whose thread
would outlive its error end by itself within seconds, a NEW red naming the error. `tools/nightly-timing.sh` stops a pair at
its first incomplete side (a harness that did not end by itself, or no figure of the line), says which side of which round,
counts it incomplete, never OK or SLOWER, and goes on to the next miss; a harness of the night's own run that did not end
counts too and leaves the baseline. Not versioned.
