# NRD1 - the nightly's two new reds on 0.9.279

The nightly of 2026-12-05 03:29 ran on 0.9.279 (1612482c0), the first night since 0.9.273 (e6f327d91). It was RED. In between came six merges: MED2 (0.9.274), EDU3 (0.9.275), LE1 (0.9.276), UXE1 (0.9.277), UX20 (0.9.278) and UX22 (0.9.279). The verdict names UX22 only because it was last. Nothing has proved which merge caused it.

## The two reds

1. **PrizeCheck**, nightly-only (AllChecks.NIGHTLY), 35 s: `Exception in thread "main" java.lang.IllegalArgumentException: Invalid housing quantity`. The guard is `HousingInventory.java:97` or `HousingChoice.java:86`: a NaN, infinite or negative quantity reached the housing books. That is game code throwing, so a player's city could stop the same way. It comes first.
2. **LongPlaytest, the 4,000-month nightly tier**: CL3's layout watch says "a building on the map moved", once. At its worst, in month 2002, district (-4,3), m2001 to m2002, 952 of its 15,055 boxes moved: 66 Convenience Store, 15 Large Childcare Centre, 46 Walk-in Clinic, 9 Home Care Service (their drawn and counted numbers unchanged). In the same month the commercial bank's leverage ratio was at its lowest of the run, 0.42% (m2002). The run also printed "the spill's moves in 1 of the 48 month pair(s): m2001 to m2002". DM5 (0.9.174) was this watch's last red: one Fabrication Works at m3991, a box outside the spill's districts.

The log is `$HOME/.cbs-nightly.log` on the laptop. The box's run is `/home/jerus/.cbs-timing/gatebox/2026-12-05-1612482c0-vBehJGqk`, and the nightly's own logs are beside it.

## What must hold

- Reproduce each red on 0.9.279. Then find the merge that brought it by bisecting the six merges. PrizeCheck takes 35 s, so the laptop is enough. For the playtest, use the box (`tools/check-box.sh --reserve NRD1 MIN`, then `--release`), and stop it at month 2010 if a shorter run shows the move.
- Mend the cause in the batch that brought it, not in the check. If the move is real behaviour, a district rebuilt after a bank's fall, check reality first. If real cities do it, restate the watch's law with the reason and say so in the notes. Never widen it silently.
- Give each red a fixture that causes it in a short harness, so a gate catches the next one, not only a night. Show it red by mutation.
- A stranger reviews at mends if the cause is money, saves or threading, or if the watch is restated.
- An 80 is owed only if the fix moves the playtest's trace. Versioned.
