<!-- readiness: provisional -->
<!-- Keep the SPD1 row at merge. Mark HA1-CLOCK shipped, leaving MKT1. -->
<!-- scope     simulation - Game.java, Nations.java, WorldMarket.java: the whole suite at the gate -->
## changelog
### {next} — HA1-CLOCK, a shorter pause on the autosave month — 2026-12-14, ready, see docs/queue/HA1-CLOCK-notes.md
The world market prepares next year's prices over the preceding months.
Prices still change in January. A new site or berth gets a fresh local
calculation. With a 6,000-month history on the quiet gate box the median
autosaving month fell from 34.7 ms to 20.9 and 20.7 ms in two runs,
under the same 25 ms limit. The other months took 20.5 ms, up from
19.4 ms. All eight playtest traces matched byte for byte. The save
format and autosave interval are unchanged.

## cost
WorldMarketCheck adds exhaustive price comparisons and exercises both
adoption and rejection of prepared work. Shorter searches and removing
the second sorted market for held goods pay for these cases across the
existing years. The box's recorded time for the harness went from 44.0
to 29.5 seconds under different loads. No new harness, content allowance
or timing margin. SaveSlotCheck kept every step and write.

## pending

## queued

## known-reds
SaveSlotCheck | holds the clock at most CLOCK_MS (25 ms) | HA1-CLOCK | 2026-12-14 | Retire FS3's timing exemption. Two hard quiet runs passed at 20.9132 and 20.7295 ms, with all seven saves in each.
