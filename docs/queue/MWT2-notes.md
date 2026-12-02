# MWT2 — the pointer never waits for the Earth's file

Started from main `62a04e49b` (0.9.249), on `batch/MWT2`. Requirement: QUEUE's MWT2 row and MWT1's notes, star 6 and review finding 3. The manual is outside this batch.

## Findings and reproduction

The production paths remain unchanged while the main reproduction runs. The fixture is MapWaitCheck's Earth file, with its held-read tap; the measurements and fixture months are recorded below when the probe finishes.

The first `./batch-check.sh --fast` passed: compile, generated maps, zero firm stale findings, zero changed tree entries. The helper's baseline probe and the finished checks are still due.

## Calls

- ★ Complete results only: the worker's answers must be accepted for the current point, city, land and listing, and a late answer must wake the view without another pointer event. Leaving the map invalidates the hover.
- ★ A private world reader: a worker using the model world's synchronized first build could still hold up a month. The pointer's reads will use their own world, copied city land, and no monitor held by that world is shared with the month's world. Shared file tiles retain MWT1's one-reader rule.
- ★ Keep the ghost's existing painted-tile path if the main probe confirms it does not stall. Its current `under()` already returns “the map is being drawn” while ground or plans are missing.
- Main comparison and mechanism diagnosis were delegated. A MemWatch helper launch did not start promptly; it was cancelled by mail and replaced with one foreground helper. Helpers own no decisions, records or commits.

## For the manual

Pending the finished implementation: what a player sees while ground is being read, and how it appears when ready. No manual files are changed here.
