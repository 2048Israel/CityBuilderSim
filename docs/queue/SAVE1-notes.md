# SAVE1 — save conversion

The loader currently refuses below the prelaunch floor and deserializes before any conversion. The ordinary `.bak` is replaced on every save: it is not an enduring conversion original. SAVE1 prepares raw save/history JSON before rebuilding a city and preserves every original component separately.

★ Before launch the existing format/floor rule stays. `LAUNCH_SAVE_FORMAT = 0` means the launch has not happened; the launch release pins it to the last default demo format recorded by the publisher. The floor and this pin cannot change afterward. WD1 format 69 is prelaunch, so format 68 is not owed if 69 is the last demo; merge WD1 before final review.

The simulation is untouched. No ensemble is owed unless native fixture loads expose a changed model figure. The default release keeps one immutable young/grown pair per released format; another build of the same format reuses that pair.

## Checks and review

Baseline `./batch-check.sh --fast`: green (compile 173s, maps generated, zero firm Stale findings). The origin batch/SAVE1 ref was an orchestrator-created placeholder at main, not a previously shipped batch; batch-id initially reports its ancestor guard until the first branch commit is pushed.

Core implementation and native fixture checks are in progress. Final measurements, the source reproduction and review outcome follow here.

## For the manual

After launch a city carries forward through newer public builds. A conversion logs its source, destination and steps. Its original save, history and map are retained separately from the rolling save backup. Prelaunch demos still follow the launch note: only the last free demo format is promised to carry into the paid game.
