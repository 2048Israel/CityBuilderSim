# CBAC1 paper laws: isolated mutation proof

Source55e70ef381e58d7d59df34af552888b88b7571be; main0.9.285 with the
paper accounting and the neutral restored to main. No fixture, tolerance
or save law was changed. The full unmodified CentralBankCostCheck control
exits0 with92 printed OK statuses and its exact success marker.

| mutant | wrong law restored | exit | actual assertion failures |
|---|---|---:|---:|
| A1 | book the purchase premium immediately as a loss, no carried discount |1|24|
| A2 | amortise the central bank's discount in a straight line |1|5|
| A3 | realize sales/calls against face instead of carrying amount |1|4|
| A4 | discard the book's saved paperDiscount while restoring its array |1|3|

The patches use zero context (git apply --unidiff-zero in a scratch copy)
and target CentralBank or Debt, compiled ahead
of frozen normal classes. A1/A2/A4 each match once; A3 changes one sale
and one call site. The source manifest records exact matches and hashes.
The native control carries a0.500070k premium on37.466314k face, so these
fixtures cause the accounting conditions.

All nine JVMs (control, four compilers and four mutant runs) use explicit
JDK21, sequentially, below80% on both committed-memory measures at each
start. Highest observed OS/counter readings are51.331/51.402%.
All exited; no real city or save folder was opened.

The borrowed native save fixtures use scratch-local slots3/4 inside
GameFiles.scratch, passed through every save/load. Full scratch paths,
PID/admission/exit records, driver arguments, source/class hashes and logs
remain at ../cl-CBAC1-paper/target/paper-mutations/. No live source/class
was replaced. To reproduce, compile one patched class into an isolated
directory and prepend it to the normal classpath, then run the unmodified
CentralBankCostCheck with the required main Earth2/World1 paths and the
batch's JVM resource guards. The expected failure is the assertion total,
not a compile failure, timeout or JVM error.
