# MWT2 — the pointer never waits for the Earth's file

Started from main `62a04e49b` (0.9.249), on `batch/MWT2`. Requirement: QUEUE's MWT2 row and MWT1's notes, star 6 and review finding 3. The manual is outside this batch.

## Findings and reproduction

Reproduced before production edits on main `62a04e49b`, using MapWaitCheck's Earth fixture and held-read tap. Rotterdam, seed `LandmassCheck.SEED + 11`, 40 houses, two month toggles: month 3, cash 64,438.04; pointer plot (376827, 376827). A fresh EarthData was installed and World/CityLand memories forgotten before each read. The tap held the first FX file read for 300 ms, then released it independently; seven assertions that input reads no Earth file were red.

| Main path | FX file wait (ms) | Entire call (ms) |
|---|---:|---:|
| `LandMap.pick`, terrain | 321 | 346 |
| `plotGroundWords`, relief | 325 | 339 |
| `fieldsAt`, cold world build | 308 | 1,487 |
| `earthWords`, place/geology | 309 | 509 |
| `offerFields`, card rings | 325 | 1,359 |
| LandScreen's offer-card `typesOn` | 314 | 1,551 |
| `unlinked`, island hatch | 311 | 354 |

These are controlled waits demonstrating the causal path, not measurements of the laptop's normal disk. The helper's original logs are `../mwt2-trace/target/probe-run.log` and `target/checks/MapWaitCheck.log` there. The build ghost's `MapView.under()` returned “the map is being drawn” in 1 ms, with zero FX reads under the same gate; its ground-reading path is left alone.

`-Dmwt2.probe=true` retains the deliberately negative probe: it calls the legacy pure readers on FX and is expected red even on this branch. The normal harness exercises the repaired event paths and keeps all original MWT1 sections.

The first `./batch-check.sh --fast` passed: compile, generated maps, zero firm stale findings, zero changed tree entries. The implementation's first compile caught a local-variable name clash, corrected. Finished verification is recorded below.

## What changed

`LandReads` reads a pointer's terrain, relief/depth, place/geology, fields and landmass together; it also reads offer rings/type counts and the hatch geometry. Its Earth World and EarthTerrain are made on the worker and belong to that reader. LandMap and CityLand retain their existing arithmetic, with supplied-ground/supplied-world overloads so the screen never has to fall through to a cold shared world. Ownership and the current linked set are composed on the screen from its live records after the complete ground answer arrives.

`ui/MapRead` owns one current request ticket. Copied inputs go to the existing normal-priority `city-map` worker, superseded queued jobs are skipped, and a queued FX callback publishes only the current ticket. An error ends that request without a frame-by-frame retry. Leaving the map or starting a ghost forgets pointer tickets without interrupting a disk read. MapView wakes itself when answers arrive; the offer card's pending state makes its existing synchronization fill the card once. No shared Pieces or Frame method was changed.

No model arithmetic, random draws, stored figures or save format changed; no ensemble is owed. The CityLand overload delegates to exactly the existing count, and Geology's construction and tables are unchanged. Its cache now publishes a complete instance after reading outside the monitor.

## Builder review of the helper's checks

The review sharpened four fixtures: hold the pointer inside the world's first build rather than its earlier terrain read, so substituting the shared world really blocks the month's monitor; retain complete UI answers while making the underlying file cold again, so a cached redraw cannot hide a restored FX read; use an actual free field and a measured parcel with nonempty fields, rings and type counts; and record maps in four scratch replay months, including changed island ground and a home-only month, then drive real replay quick steps. The loader is checked through `lacksNothing()` as well as its island-read helper. No old assertion or timing budget was weakened.

## Calls

- ★ Complete results only: the worker's answers must be accepted for the current point, city, land and listing, and a late answer must wake the view without another pointer event. Leaving the map invalidates the hover.
- ★ A private world reader: a worker using the model world's synchronized first build could still hold up a month. The pointer's reads will use their own world, copied city land, and no monitor held by that world is shared with the month's world. Shared file tiles retain MWT1's one-reader rule.
- ★ Geology is built outside its global cache monitor, then published under that monitor. Duplicate pure construction is allowed; the first complete instance wins. The earlier code held that monitor over the cold geology file read, including for an unrelated world. No geology arithmetic changes.
- ★ Generated worlds keep synchronous input reads; they read no Earth file. Earth hover words are hidden until complete; an offer card says “Reading the ground…” and exposes no incomplete figures or buy action. The hatch is omitted until its current geometry is complete.
- ★ A replay's loaded move pins complete island geometry along with its pictures. The geometry key is the game, world, owned-ground stamp and unlinked ids, independent of the month and replacement land object; loading waits for the current geometry. Pinning keeps every visited geometry only until the move ends, so playback asks for no new read even when the move visits different months or a month with no unlinked island. The helper found the need for this in the first implementation, as ReplayCheck found MWT1's deposit-load gap.
- ★ Keep the ghost's existing painted-tile path if the main probe confirms it does not stall. Its current `under()` already returns “the map is being drawn” while ground or plans are missing.
- Main comparison and mechanism diagnosis were delegated. A MemWatch helper launch did not start promptly; it was cancelled by mail and replaced with one foreground helper. Helpers own no decisions, records or commits.

## For the manual

Pointer words appear when the ground has been read; moving elsewhere or leaving the map cannot bring back an old place's words. An offer card says “Reading the ground…” until its fields are ready, then fills itself without another click. The island hatch appears when its ground is ready. The build ghost continues to say “the map is being drawn” for ground that is not yet available. No manual files are changed here.
