<!-- readiness: provisional -->
<!-- Keep the SPD1 row at merge. Mark MSC1 shipped, leaving HA1-CLOCK and MKT1. -->
<!-- scope     simulation - CityMap.java, MapSiteHistory.java: the whole suite at the gate -->
## changelog
### {next} — MSC1, faster saves and loads for large maps — 2026-12-13, ready, see docs/queue/MSC1-notes.md
The game reuses the mine locations it finds while saving or loading a map
and copies building counts a district at a time. On the quiet gate box the
5-billion map took 216 ms to write and 318 ms to read, down from 385 and
547 ms. At 10 billion the same work took 345 and 402 ms, down from 589
and 921 ms. All four passed the 500 ms limit. The compressed files matched
byte for byte. The save format and the city's figures are unchanged.

## cost
MapCheck uses the same native cities and the same clocks. It now reports
each direction at both sizes. The two existing small fixtures also check
a mine across a district border and separate wall histories on the same
local plot. The four timed operations together fell from 2.44 to 1.28
seconds. The harness count, months played and limits are unchanged.

## pending

## queued

## known-reds
