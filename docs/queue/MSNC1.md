# The map's streets join wherever the city's ground permits

After LQ2. The orchestrator assigns this main-class finding to a new
queued fix in mail 20261203-045843-435. LQ2 does not build it.

LQ2's first ALL dry run, source 8544e904d on main 621594042, finds the
played MapCheck city at month 121 with **1,198 road plots in three pieces**,
largest **1,135**. One other piece is reachable through the city's own
allowed ground; the assertion permits zero. The exact gap, covering
building and journal transition were not captured in that run.

Reproduce the unchanged played fixture on main after LQ2. Trace the
actual isolated plots, permitted connecting route, covering building
boxes and road journals. Use the raster the check already makes:
CityMap.plan/keepWays can mutate journals, so extra monthly painting
would change the fixture. LQ2 changes Luxury coverage and stock only,
not its footprint dimensions or land requirement; do not infer a
particular building cut from economic timing or unfinished-road totals.

If a building cuts the streets, repair the main placer: placement must
preserve the network. If the data are wrong, repair the data. If the
observed state is a legitimate transition, state and cause its actual
law rather than hiding the disconnected plots. Keep road totals by
surface, ground ownership, bridge-width limits, building counts and
footprints. Add a caused MapCheck section, show it red by mutation, and
preserve every conservation and save law. Investigation is still open;
the named red is not a claim that a specific cut has been diagnosed.
