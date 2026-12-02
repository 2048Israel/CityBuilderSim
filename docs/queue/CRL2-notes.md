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
  A research helper verified the platform footer's CC BY 4.0, Annex 1's explicit FRA coverage and the
  global API totals: 4.05893081 billion hectares, 31.130239% forest cover, 556.5259 billion m3 of stock.
  The publisher's dashboard confirms units. These round to the code's unchanged 31% and 13,700 m3/km2;
  exact API URLs and the exception check are in licences.md section 7.
- ★ The public README and the Credits entries carry the ECB and Bank of Canada free-at-source
  notices. The simulated rates and risk coefficients are explicitly the game's calculations.
- The source audit found more household evidence than CRL1's list: the 1918 Year Book, the 1915
  Department of Labour budget, Bakeries 1964, 1941/1951 censuses and US household-fuel sources.
  These are credited too. The Earth attribution was checked and needs no addition for these uses.

## Checks

- Starting main: `./batch-check.sh --fast`, exit 0; compile OK, generated maps unchanged, Stale 0 firm.
  Kept local log: `target/CRL2-fast.txt`. No city was played for this credit finding (month 0).
- JVM starts use main's Earth and world paths; no player save folder or slot was opened or written.
- Main `62a04e49b`, with the new CreditsCheck only: 86 explicit failing assertions (historical 31,
  currency/notices 14, modern 38, removed preset/save guard 3), compile OK (123s), Stale 0 firm;
  batch exit 4. Logs copied to `target/main-red-suite.txt` and `target/main-red-run.txt`.
  The fixture is the actual shipped Credits text and main's actual enum/vector/save guards, month 0;
  no city or financial premise is changed to manufacture the missing-credit finding.
- Mutation fixture: remove the 1901 wage entry (7 red), the ECB free-of-charge notice (1), and the CIHI
  entry (8); retain main's old preset/vector/save guards (3). All four new sections red exactly there:
  19 explicit failures, no others, batch exit 4. Log kept in the detached `crl2-audit` worktree at
  `target/checks/suite.txt` and `target/CRL2-mutations.txt`. Source audit and log reports are in this
  worktree's `target/audit-report.txt` and `target/fao-proof.txt`.
- Final model `d48bf810f`: `./batch-check.sh --fast` exit 0 (compile OK, Stale 0 firm), and
  `./batch-check.sh CreditsCheck` exit 0. The actual jar resources now carry every guarded data entry.
  Logs: `target/CRL2-final-fast.txt`, `target/CRL2-CreditsCheck.txt` and its `-suite.txt` copy.
- `sh tools/pick.sh origin/main HEAD`: ALL, 292 harnesses (Bank.java, 57 readers). Review line:
  `needed - money: Bank.java; saves: +SAVE_FORMAT, +OLDEST_LOADABLE_FORMAT`. Bank's change is a source
  comment; the reserve policy removal and save ordinal guard still receive the requested stranger's review.
  No `--pick` run is started for ALL; its full-suite run belongs to the orchestrator-authorized dry run.

## Implementation and trace

`ForeignAccounts` loses only the prohibited vector, preset and switch arm. The eight-money order and
all cash arithmetic are held. `TradeScreen` builds its chips from `Mix.values()`, so it drops the choice
without a UI edit. `GameVersion` raises both format guards; VERSION is left to the publisher.
The four reserve fixtures use explicitly synthetic chosen shares (.4/.3/.1/.1/.05/.025/.015/.01, no gold).
The builder reviewed the slice: all dollar, share, missing-rate, edge, sale, cross, interest and audit
assertions retain their tolerances; the vault check adds a share sum and missing-rate dollar total.
Kept now visits all three remaining choices. No conversion or conservation check is weakened.

The default trace does not select a reserve mix: LongPlaytest has no mix setter or WORLD_MIX reference,
and ALL_USD's initialization, reset, ordinal zero and arithmetic are unchanged. The source comparison
therefore leaves the default playtest bit-identical; no ensemble is due for this removed optional preset.
Named vault checks still verify the default against the old single-dollar expressions to the bit.

## Work process

The source comparison, the four-harness slice and baseline-log reading were delegated, each reporting
in fifteen lines. A MemWatch start was delayed; its queued stop initially reported no session, and the
audit later ran and ended cleanly (02:19). Its independent source inventory agreed with the foreground
helper. No helper's JVM or job was left running. The builder keeps licensing decisions, diff review,
records and commits. Checks and lookups wait above the 80% local start threshold used by this batch.

## For the manual

The Credits page names the historical basket, arrivals, 1901 wages, mortality and hospital anchors,
the modern calibration sources, and the ECB/Bank of Canada free-at-source notices. The same purchaser
notice is in the public README; sales listings should retain it before payment. The world's-mix
reserve preset is removed for lack of commercial data permission; all-US$, match-trade and chosen
shares remain. Format 67 and older saves are refused. The manual itself is outside this batch.
