<!-- gate-run: /home/jerus/cbs/runs/cbs-gate-UX21-CC0V9GxU -->
<!-- readiness: provisional -->
## changelog
### {next} — UX21, Sectors, Infrastructure, the Land office and Zoning redone — 2026-12-04, ready, see docs/queue/UX21-notes.md
To UX19B's picks. Sectors opens on three tabs: The economy (UX20's page), The list
(every sector from `SectorsView`, sorted by what it kept, lost or runs, each with its icon, its month's move and the gate that
holds its plant, the bare sectors folded by why) and The chain, new (what is bought and sold abroad, the chains by stage, where
each breaks). A sector has three pages. The month: what holds the plant as six tiles, the binding one lit with its door, and
its buildings. The books, its switch Picture | Statement: the Picture, its money as a Sankey whose every band opens the Statement at its row, with the sheet
card and the cash bridge; and the Statement, profit or loss, financial position, cash flows and changes in equity on one
page. Investors: the word with Construction's door, the shareholders' four figures, the share as a ladder. The old Income,
Balance sheet and Cash & debt pages go; a door by their names lands on their statement. Infrastructure has four modes (Roads,
Transit, Freight with the carrier moved in, Ports); the Land office two tabs, Buy ground as one page (buying from the map
kept) and Zoning. No two sectors share a look-alike icon. Interface only: the playtest's trace is byte-identical to main's.
## queued
| UXM1 | The map's half of UX21 (MapView and the console were not its files): the Sectors list's row under the pointer and a sector's The month light its plants on the map; a traffic lens on the console, Roads' toggle opening it (no lens draws traffic today); The chain's breaks as call-outs at the town's edge (mockup 6); each with a check | docs/queue/UX21-notes.md, "Not built" |
## known-reds
PrizeCheck | Exception in thread "main" java.lang.IllegalArgumentException: Invalid housing quantity | NRD1 | 2026-12-05 | game code throws in Game.clearTypedHousing -> HousingChoice.quantity, on main since one of the six merges after 0.9.273; NRD1 bisects
