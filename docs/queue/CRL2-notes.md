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
- ★ Remove `COFER_SHARES` and the world's-mix preset, rather than invent a reserve vector from a
  different measure or treat another publisher's copy of IMF figures as an open source. All-US$,
  match-trade, chosen shares, money ordering, valuation and cash arithmetic are unchanged.
- ★ Raise `SAVE_FORMAT` and `OLDEST_LOADABLE_FORMAT` together from 67 to 68: the reserve mix is
  saved by ordinal. Removing ordinal 2 would silently turn old WORLD_MIX into CHOSEN and old CHOSEN
  into the fallback ALL_USD. Refusal is required by the contract, not conversion.
- ★ Keep the two derived OSFI mortality anchors and single CIHI stay-length fact under the licence
  study's standing numerical-facts rule (and section 6's precedent). Their restrictive report/software
  reproduction terms are stated as restrictive, not guessed into an open licence. No table, image,
  report text or dataset from either publisher is shipped. The IMF's eight-share copied table differs.
- ★ Use the FAO corporate database copy, under its published database terms, for the unchanged
  forest-area and growing-stock anchors. Do not claim that the separately licensed NC report is open.
- ★ The public README and the Credits entries carry the ECB and Bank of Canada free-at-source
  notices. The simulated rates and risk coefficients are explicitly the game's calculations.
- The source audit found more household evidence than CRL1's list: the 1918 Year Book, the 1915
  Department of Labour budget, Bakeries 1964, 1941/1951 censuses and US household-fuel sources.
  These are credited too. The Earth attribution was checked and needs no addition for these uses.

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
