# MSC1 — The compressed map sidecar's clock on the gate box

Found while finishing UX23. Profile and repair serialization cost; no model,
save-content, native workload or timing-budget reduction is authorized here.

Quiet hard controls on main d76c762e4 and branch 831d1d18e each ran alone by
process-cwd audit. MapCheck's 5B write/read took 361/577 ms on main and 367/534
ms on the branch; 10B took 565/913 and 582/920 ms. The unchanged
`MapCheck.SIDECAR_MS` budget is 500 ms. These are compressed in-memory byte
array operations, not filesystem latency. The 5B/10B inputs contain 14,901 /
29,601 districts and 11.21 / 22.26 MB raw. See
[the quiet controls](UX23/timing-controls.txt).

`MapCheck`, `CityMap`, the save classes and writer are byte-identical between
those commits. Trace allocation/compression/readback before choosing a mend;
keep the native cities and round-trip assertions. Give the two workloads
distinct assertion labels: today's printed failure label is identical, and
the `&&` timing assertion short-circuits the failing 10B read out of the TSV.
Do not conceal either cost or raise the budget to pass it.

Expected files: `CityMap.java`'s sidecar methods and `MapCheck.java`; supporting
serialization code only as the profile proves necessary. No save-format
change unless the old-saves rule requires one. Run MapCheck and hard timing
on the quiet box, then retire the two MSC1 known-red rows. FS6 has shipped;
this id owns the new follow-up.

End only process trees you started, by their own process ids (capture the PID when you start it), never by image name, a name filter or pkill -f. Other sessions and a tray program called MemWatch run on this PC and must survive.
