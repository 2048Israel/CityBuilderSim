<!-- readiness: provisional -->
<!-- Keep the SPD1 row at merge. Mark AP4 shipped, leaving AP14, MSC1, HA1-CLOCK and MKT1. -->
## changelog
### {next} — AP4, faster island links on the map — 2026-12-13, ready, see docs/queue/AP4-notes.md
When an island gains or loses a link, the map checks which owned plots change status and
remeasures the affected districts. On an archived city of 17.3 million, three changes of
the linked islands took 34 district measurements instead of 463. Updating the map's
island picture took 500, 73 and 258 ms, down from 4,515, 5,462 and 3,636 ms.
District totals, sites, routes and the saved map matched. The eight default playtest
files were byte-identical. No change to the game rules or save format.

## cost
LandmassCheck uses its existing island, terminal and purchase fixtures. It reads a twin
from each map's own sidecar to compare against the full pass. There are no additional
played months or new harnesses.

## pending

## queued

## known-reds
