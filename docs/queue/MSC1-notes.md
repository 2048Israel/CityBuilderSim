# MSC1 — writing and reading the compressed map

## What failed on main

On 2026-12-13 we ran MapCheck alone with hard timings on the reserved
gate box. This was 4e5031e36, the AP14 release. Both native map copies
failed the 500 ms check. The 500,000 byte cap and both round trips passed.

| Population | Districts | Log records | Write ms | Read ms |
|---|---:|---:|---:|---:|
| 5 billion | 14,901 | 740,145 | 385 | 547 |
| 10 billion | 29,601 | 1,470,616 | 589 | 921 |

These are elapsed times for the compressed bytes in memory. The read
includes looking up the stamp in the compressed sidecar. In both cases
the map read back the same and wrote the same bytes again. Both failures
had the same label. The 10-billion write failure short-circuited the call
to record the 921 ms read, so the TSV held only three observations. The
console recorded all four. See target/msc1/hard-main.
