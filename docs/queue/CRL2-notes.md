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
- `VaultMoneysCheck`: exit 0, including the old exact-dollar expressions and the synthetic mixed holdings.
- The first `SaveFileCheck` run found two stale boundary-fixture premises: its helper required
  `floor - 1 == 66` before trying any archived pair, and its exact-below-floor header always read
  format 66. With floor 68, both fail. The actual refusal-without-rewrite assertion passed.
  A helper traced the identical code and archive on main; no loader defect or absent-file exception.
  The initial red is kept in `target/savefloor-red-suite.txt` and `target/savefloor-red-run.txt`.

### The genuine format-67 boundary ★

★ Preserve all format-62–66 bytes, hash/schema assertions and fresh/running refusal guards; their
law is that format 66 is below the loadable floor. Add the genuine format-67 boundary rather than
relabel a new save. `ReserveFormat67Fixture` ran alone against main `62a04e49b`'s unmodified model,
pins version 0.9.249, format/floor 67 and old CHOSEN ordinal 3, and verifies seven model class origins.
It uses scratch slot 10, month 31 (probe city month 19 plus 12), synthetic chosen shares and a native
purchase. The raw save/history bytes are unchanged, packaged with deterministic gzip and pinned
hashes in `fixtures/crl2-format67/`; its README and PROVENANCE give commands, source/class hashes,
origins and the successful producer's actual PID 40996 (77.983% committed; exit 0).

SaveFileCheck adds the format-67 schema/hash/common-refusal case; the exact floor-minus-one header
reads that pair. ReadPathCheck adds its repeated-read counterpart. The builder reviewed the slice:
every previous archive and refusal invariant remains; no save, conservation or tolerance is weakened.
The producer's initial argument/shim attempts produced none of the installed bytes; its final direct
JDK compile and run exited 0. No producer process remains.

On `98623bd29`, the repeated `--fast` and mended `SaveFileCheck` both exit 0, Stale 0 firm. The latter
now executes the genuine format-62–67 refusals and the exact format-67 boundary. The subsequent
ReadPath launch was stopped by the owned validation PID tree, before its verdict, to merge DM5's new
main `222cb4ea1` at this whole step; it will be run fresh on that base. No other session was stopped.

Merged DM5 as `9b8a71556`. GameVersion keeps main's VERSION 0.9.250 and CRL2's format/floor 68;
the four conflicts were generated indexes only, regenerated by the following green `--fast` pass
(compile OK, Stale 0 firm). The publisher's record files have no CRL2 diff against origin/main.

The six completed core named runs all exit 0, one passed/zero failed, no NEW or known reds, Stale 0 firm:

| check | result and material evidence |
|---|---|
| CreditsCheck | refreshed after the final OECD source-link correction, exit 0; every guarded data notice passes |
| VaultMoneysCheck | 6s; synthetic allocation, full-file city and gold sections ran; exact default-dollar guards pass |
| SaveFileCheck | 315s on merged main; genuine 67 refusal and exact floor-minus-one guards pass |
| ReadPathCheck | 123s on merged main; genuine 67 refusal and repeated-read preservation pass |
| InterestAbroadCheck | 25s; all 24 monthly calculations agree, worst money-audit residual 3.23e-14 |
| PackagingCheck | 6s; all assertions pass; this is harness verification, not a full EXE build |

No skipped sections were identified. The SaveFileCheck no-world warning is its explicitly passing
negative fixture. Logs and per-run suite copies are `target/CRL2-<Check>.txt` and `-suite.txt`.

KeptCheck completed in 2,581.2s (suite 2,583s), with one assertion red: the issuer's search fixture
expected growth over `SHOW_MORE_MONTHS`, but Retail stayed at 1,152 hits across m2535–2537. All other
reported UI assertions passed. Trade sections 72–74 completed 397 assertions, including CHOSEN,
MATCH_TRADE, ALL_USD and restoring the mix. No skips, timeout or exception stack was found; JavaFX's
unnamed-module startup warning is not a failed assertion.

### The inherited search fixture ★

The helper traced `searchShowMoreBounded` and its caller on main `222cb4ea1`: the search method,
FundView, FundLedger, TreasuryFund and LongPlaytest are unchanged. The shared played city's sequence
is money → fund → fundLists → searchShowMoreBounded, before screensKP6 → kp6Trade. All reserve-mix
setters occur in the later Trade section. `searchPagesLong` causes enough pages, not growth during
this later three-month window. Both Show-more increments, the 120-row bounds, retained nodes and
fresh-page comparisons pass.

UX7-notes, lines 203–205, already records this identical 1,152→1,152 laptop premise failure before
0.9.248, with the box green at 1,061→1,063. This is not caused by CRL2. No exact signature was in
main's known-red files. ★ Keep the assertion and every UI law; name it in this ship file against
the queued HT1-H uncaused-fixture repair class (QUEUE's harness-fixture umbrella). The by-harness
index's historical FS4/FS5 owners have no current queue row; neither shipped identifier is used as
the queued fix. No new queue row or other batch's fix is built here.

The first wrapper verdict is exit 4; the retained log, judged with the validated combined record
(`CBS_REJUDGE=1`, `CBS_KNOWN_REDS=target/CRL2-known-reds.txt`), is **known red only, exit 3**.
The pre-boot run, suite and judgment are preserved under `target/preboot-kept/` as
`CRL2-KeptCheck.txt`, `CRL2-KeptCheck-suite.txt` and `CRL2-KeptCheck-judge.txt`.
No rerun was used to hunt its assertion and no check was loosened.

The final OECD credit points directly to the MIN2AVE Data Explorer flow, rather than the generic
median-wage indicator landing page. Its stated mean measure, 2025 evidence and numerical inputs
are unchanged; CreditsCheck was refreshed after that text-only correction and exits 0.

## Provisional handoff

Final named results are six exit-0 runs and Kept's documented exit-3 class, with `--fast` green and
Stale 0 firm. The pick is ALL (292 harnesses), so the full-suite dry run awaits the stranger's review
and the orchestrator's go; no dry-run directory or full EXE build is claimed. No ensemble is due:
the default trace cannot reach the removed preset. The provisional ship file remains marked until
that process completes. Its changelog is versioned; it adds no queued rows or manual work.

### After the boot

The orchestrator asked to inherit main `e7c11341a` (0.9.251, UX17/EIF1/EDL1) after the restart.
Windows reports boot at 05:01:04. Merge `286b0b4a4` keeps main's VERSION and CRL2's format/floor 68;
only five generated indexes conflicted. The rebuilt fast pass is green, Stale 0 firm. The six core
named checks passed again: Credits 3s, VaultMoneys 7s, SaveFile 236s, ReadPath 89s, InterestAbroad 19s,
Packaging 4s. Each reports one passed, zero failed, no NEW or known reds and no skipped sections.
The no-world-file SaveFile warning remains its passing negative fixture. They ran on the laptop:
Credits was too short to transfer, and SFP1's reservation routed the others locally, with 36–44%
committed at admission. The box had been free at the initial status check.

Kept completed at 06:00, in 2,331.4s (suite 2,332s): **exit 3, exactly one known red, zero NEW**.
The same issuer-growth premise stayed at 1,152 over m2535–2537. Trade sections 72–74 completed all
397 assertions in 177s, including every surviving reserve choice and restoring the mix. KRT1 found
zero persistent layout differences; KBP1 found zero repeated content blocks. No skips, timeout or
exception stack was identified; only the JavaFX unnamed-module startup warning remains. Stale is
0 firm/223 soft. The current run and suite replaced their preboot paths; the preserved preboot copies
remain under `target/preboot-kept/`. This run's ordinary wrapper recognized the ship record directly;
no retained-log rejudgment or rerun was needed. The owned validation wrapper ended with exit 0.

Fetched main again and merged `76d154f91` as `642b32a7f`: only KBQ1's queue row and brief were added,
with no source or generated-index change. The validated known-red record exits 0. The refreshed pick
is **ALL, 292 harnesses**, because Bank.java has 57 readers (46 changed files against that main).
Its review line remains `needed - money: Bank.java; saves: +SAVE_FORMAT, +OLDEST_LOADABLE_FORMAT`.
The provisional marker stays in place. No helper or owned job remains running; the ALL dry run is
the only remaining check and awaits the scheduled box go.

### Stranger's review

The stranger's read-only review returned **SHIP, no blocking findings**, relayed by the orchestrator
at 05:39 on 2026-12-02 (mail `20261202-053956-360-orchestrator-2c66`). It confirmed the bounded
licence rulings, source-specific mutation coverage, removal of the prohibited IMF data, unchanged
default trace, genuine format-67 provenance and unchanged conservation/refusal laws. No ensemble
is owed. The review ran no JVMs or checks.

The orchestrator upheld the no-conversion format-68 floor and requested a plain player-facing save
notice. The ship paragraph now says saves from 0.9.251 and older do not open in this build: 0.9.251
opens its format-67 cities; an earlier city's writing build still opens that city. The ALL dry run
is queued after SFP1, UX12 and AP12, about 09:00; it awaits the orchestrator's explicit go. Main will
be merged again first if it has moved. No dry run is claimed yet.

## Implementation and trace

### The reserved dry run

The orchestrator's 12:53 mail `20261202-125341-094-orchestrator-1296` gives the ALL dry-run go and
reserves the box for CRL2 from 12:55 for 90 minutes. Main is now `b7c721154`, version 0.9.255,
including UX12, SFP1, AP12, HT1-H and WM2. Main's format/floor is still 67/67; the merged tree keeps
68/68. The player-facing ship notice and manual handoff now name 0.9.255 as the last format-67 build.

The one source conflict was UX12's extraction of `KeptCheck.tradeVault`. Keep the extraction and put
CRL2's CHOSEN, MATCH_TRADE and ALL_USD choices into it, so both panel and wide Trade tests visit them.
The remaining conflicts were generated indexes, taken provisionally from CRL2 for the fast pass to
regenerate. The helper confirmed no newly introduced production WORLD_MIX/COFER references.

HT1-H replaced the old played-town Search growth premise with an independent early town and a native
Retail issue during its fixed three-month watch, with inventory and contract assertions. The old
1,152-to-1,152 premise is gone; remove CRL2's obsolete ship row naming the now-shipped HT1-H. Main has
no remaining issuer-search known-red row. Its notes assign an unfinished growth finding to the queued
HT1-H2 if one arises. All original-city UI laws remain upstream. The prior results above remain the
record of the pre-merge checks; the ALL dry run will exercise this merged fixture.

Merge `ac9f6bef1` contains the combined model and regenerated indexes. Its fast pass exits 0:
compile 109s, maps regenerated, Stale 0 firm/223 soft. The helper's diff review confirms the only
Kept delta against main replaces WORLD_MIX with MATCH_TRADE and adds ALL_USD in the shared helper;
CHOSEN, every other inherited choice, restoration, assertions and tolerances remain. Both panel
and wide callers use it. The final pick is **ALL, 293 harnesses**, Bank.java 58 readers, with review
line `needed - money: Bank.java; saves: +SAVE_FORMAT, +OLDEST_LOADABLE_FORMAT`. The ship record
validates with no batch-specific known-red row before the run. The dry run used the pushed final
tree and main `77376cddf2e1119b4304d3909876d6a39dc66041`; the latter adds only eleven lines to
UX21's brief after `b7c721154`, with no code change. After starting, only these notes and the ship
file change.

### Dry-run results and the routed PAPER prerequisite

Both attempts used candidate `46d547565e32b660ceed2f67973b57b83cae1a11` and main
`77376cddf2e1119b4304d3909876d6a39dc66041`.

Attempt 1 is retained remotely at `/home/jerus/cbs/runs/cbs-gate-CRL2-yMI7ke7J`. It was cancelled
by signal at 13:28:34; the gate exited 130 at 13:28:38, with origin refs unmoved. The local launcher
recorded an SSH connection reset, then network-unreachable and a failed log extraction, exit 1.
These logs establish neither what initiated the signal nor the network failure; there was no
recorded 7,200-second expiry or exit 124. Its partial launcher log is preserved at
`target/pre-retry-dry/CRL2-dry.txt`; no complete local copy or suite verdict is claimed.

The orchestrator's fresh go, mail `20261202-133338-229-orchestrator-4ba4`, reserves ninety minutes
from 13:35 and explicitly orders a retry. The retry used the same `timeout 7200` shell launcher,
with a PTY and direct polling of its owning execution session every 45 seconds; the first attempt
had instead been observed mostly through separate bounded wait commands. This records the process
change, not a proved cause of the first cancellation. No source changed and no assertion was rerun
to hunt a better result.

The complete second run is retained at
`C:/Users/Jerus/AppData/Local/Temp/cbs-gate-CRL2-yKmFRHsc` (remote counterpart
`/home/jerus/cbs/runs/cbs-gate-CRL2-yKmFRHsc`). It contains `checks.complete`, the logs, commit
records and `exit=1`. The gate and launcher exited 1 at 14:27:36; the suite exited 4 after 3,098s:
**285 run, 273 passed, 12 failed**. Eleven failed harnesses are known-only: HousingDoor, OrderDoor,
Road, Monetary, Holders, Denomination, RailDraw, Plan, CopperRefining, LongPlaytest and GroundSkip.
All twenty Monocle display harnesses started. The run recorded 91 CPU admission holds, three soft
timing assertions and six observed-path assertions.

Kept exits 4 in 475.2s, with four failed assertions (the classifier's six unnamed lines also include
the harness exit and its `4 FAILED` summary). The first three are the Profit page, last-twelve-month
waterfall and this-month-again waterfall redraw comparisons. Each differs at content line 61 and
thirteen later lines on a `SizedRegion` axis, colour `#24354a`: the retained node has
`translateX=-0.0`, while the fresh node omits that property. Bounds are the same `0,0 1x16`; the
difference persists while the model and clock are held still. No pixel difference is established.
This is the current queued KPZ1 signed-zero class in the unchanged `WalkRows.rows()/row()` path
(`zero=-low*scale`). ★ Name each assertion against KPZ1, retaining every style/draw assertion.

The fourth assertion is `fixture: the books hold one piece of every kind of paper PAPER names,
sold through the model (0 of 6)`. At the late panel setup, month 6298, every default-cap and Fill-it
attempt genuinely returns empty. For example, callable Term20 Fill-it could sell
`5.608366536540635e15`, below its native minimum `1.3152612087936552e16`, with `bankRoomFace=0`;
the unchanged `Game.isTinySale()` rejects it. The panel-entry fixture still sold six of six at
month 6140. Main's HT1-H evidence records six of six at month 6296. CRL2's additional surviving-mode
choice adds one month in each wide/panel Trade walk, hence two shared-city months before these
assertions. A changed trajectory plausibly exposes both premises; exact unchanged-main
counterfactual causation has not been established.

The model's refusal is not hidden or forced into a sale. No conservation, proceeds, settlement,
holder, six-kind or UI assertion is relaxed. The defensible fixture successor must preserve and
assert late-city refusal, unchanged cash/debt and absent sales, then provide a separate explicitly
native-funded six-paper setup whose quoted capacity is proved before selling. `borrowCity()` is
unsuitable because it overrides bidders and pins state. Native funding and production-mutation
proof are needed before claiming such a fixture repaired.

At investigation time HT1-H2 owned five Holders/OrderDoor keys, excluding this PAPER prerequisite,
which HT1-H had mended previously. Historical FS4/FS5 identifiers are shipped. Mail
`20261202-143306-886-CRL2-a0e4` reported the red verdict and requested an honest current owner;
no unrelated owner was borrowed and no new moved-city sweep was invented.

The orchestrator's mail `20261202-143448-518-orchestrator-5d41` explicitly assigns PAPER to HT1-H2
and confirms KPZ1 for the other three assertions. HT1-H2's brief and queue row are widened on main
at `858c63512`; `b76501363` and that commit change records only, no source. The orchestrator directs
the four exact ship records, the kept-run first-line comment and the final marker-only commit,
then gates with this kept run. No post-run source merge is needed. KPZ1 is already in flight and
will retire its signed-zero records at its own ship.

The validated four-row record rejudges the **verified copy** of the complete suite to **exit 3,
known reds only: twelve harnesses, zero NEW**. The original gate exit 1 and raw assertion failures above remain unchanged in
the retained evidence; no new full-suite or harness execution is claimed. An initial copy command
used a nonexistent `clone/target/checks` path; PowerShell continued and judged the old local file.
That judgment is invalid and discarded. The corrected command stops on copy error and copies the
actual retained `checks/suite.txt` into this worktree's `target/checks/suite.txt` before judgment.
The valid judgment is `target/CRL2-dry-judge.txt`. Nothing inside the retained run was modified.
The worktree copy and local/remote retained suites have the same SHA-256:
`b8a9c809ba754dbe26f911b196f677fefc9a25527ca9e18af4ca48a1bf7a6a24`.

The six core harnesses also pass in this complete merged run:

| harness | exit | seconds |
|---|---:|---:|
| CreditsCheck | 0 | 0.4 |
| VaultMoneysCheck | 0 | 2.1 |
| SaveFileCheck | 0 | 66.3 |
| ReadPathCheck | 0 | 28.2 |
| InterestAbroadCheck | 0 | 6.0 |
| PackagingCheck | 0 | 0.3 |

The ALL pick's 293 available harnesses become 285 actual runs by the unchanged gate selection:
fifteen nightly-tier harnesses are normally excluded unless directly picked; seven were directly
picked. The eight omitted are Education, OrderSearch, MainLine, Auction, Gateway, TruckRoute,
Prize and IslandLink. This is the configured selection, not a CRL2 flag or softened check.

Conditional coverage and warnings are retained, not hidden: the six observed-path assertions
include five PriceLevel continuation skips; Credits skips Windows DLL inspection on Linux;
Packaging skips its packaging-JDK inspection because `/home/jerus/Tools/jdk-21-temurin` is absent.
This does not claim a full EXE build. Two BorrowScreen and one MapWait Monocle framebuffer
`BufferOverflowException` entries were logged despite their exit-0 outcomes. Replay logs CSS
conversion warnings; PublicLicence logs a scratch autosave-write warning after its passing save
assertions. All twenty display harnesses started; no harness timeout verdict was recorded.

Only these notes and the ship record changed after the run. The source is still the reviewed
candidate, and no check, fixture, tolerance or conservation/save law was changed to pass these
four findings. The orchestrator has authorized the final marker removal and kept-run gate.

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
The only production call to `setReserveMix` is the player's TradeScreen chooser; no monthly autopilot
or other model caller selects a non-default mix.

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
shares remain. Saves from 0.9.255 and older do not open in this build: 0.9.255 still opens its
format-67 cities, and an earlier city's writing build still opens it. The manual itself is outside
this batch.
