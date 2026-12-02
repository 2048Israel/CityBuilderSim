# CRL2 — the data credits left open

Built on `batch/CRL2` from `62a04e49b` (0.9.249). The requirement is QUEUE.md's CRL2 row and
CRL1-notes section 4. Decisions taken by the builder are marked ★.

## Findings and decisions

- The missing credits and the conflicting Historical Statistics ruling are present on the starting main.
  Statistics Canada's Open Licence FAQ, read 2026-12-02, expressly covers every reference year. That
  does not license separately identified third-party material: the individual tables' source notes are
  being checked. The licence study records the publisher's own words and URLs.
- The IMF's current statistical-data terms still require permission for potential commercial reuse.
  The standalone-data notice does not cancel that condition. No permission has been assumed.
- ★ The existing source data and the rules of money and saves are held while the licence audit is
  completed; a credit alone cannot cure a source whose terms do not allow the use.

## Checks

- Starting main: `./batch-check.sh --fast`, exit 0; compile OK, generated maps unchanged, Stale 0 firm.
  Kept local log: `target/CRL2-fast.txt`. No city was played for this credit finding (month 0).
- JVM starts use main's Earth and world paths; no player save folder or slot was opened or written.

## Work process

The source/credit comparison was delegated to a read-only helper in its own detached worktree.
MemWatch's sub-session start remained undelivered in its mailbox, so a stop was sent for that queued
helper and a foreground source-audit helper was used instead. The builder keeps the licensing
decisions, diff review, records and commits.

## For the manual

The Credits page shows the attribution files in full. Final additions and any changed choice of
reserve mix will be listed here once checked; the manual itself is outside this batch.
