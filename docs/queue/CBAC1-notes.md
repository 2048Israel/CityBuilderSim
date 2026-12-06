# CBAC1 notes (with ASH2-N): the central bank's paper at amortised cost; the rule's own neutral rate

Builder: Claude (Opus), headless, batch/CBAC1 cut from origin/main 2323f9252 (0.9.256). Briefs: `docs/queue/BPM1-notes.md` (call 4,
section 2) and `docs/queue/ASH2-N.md`. ★ marks a design call.

Finishing builder: Codex (GPT-6.1-Sol), bus CBAC1cx, taking over 9351a2d7e on 2026-12-05.

## Final scaled-response round: split requested (12-05, 22:05)

The starter's21:50 go (bus20261205-214914-344-orchestrator-f044) allows exactly one further design: scale the response margin,
and strengthen only the floor driver if the mended learner does not reach zero. If this round fails, mail **CBAC1 split?**,
with the figures and whether ASH2-N comes apart cleanly by commits. No third design follows.

★ Use **NEUTRAL_RESPONSE_SHARE=.5**, half of the real lean requested by the rule's own annual-inflation term, with **no
absolute floor**. The requested lean is ruleRate(yearInflation)-neutralRate()-(yearInflation-target): the nominal response
less the same observed inflation gap, so requested and actual margins are both real. At Standard it is(phi-1)*gap. This
keeps the rule's actual strictness and leaves room for smoothing/the grid; the half share is an estimate fixed before the
run, not fitted to its result. Retain the previous twelve-month response episode, the existing price reporting band for
material improvement, immediate labour corroboration, both-in-band HOLD, disagreement HOLD and raw-stop freeze.

**The final round fails.** The unchanged bare economy's last-decade core is **2.222487809459%**, neutral **4.291314715931%**
against target2% / true4.4%: both original0.1-point tolerances fail. The scaled margin itself is no longer the m549 veto:
actual real margin **0.235272656240 points** exceeds the half-requested **0.055853156957 points**. Instead, annual inflation
has improved **0.053486318942 points** from the episode's start, over the existing0.05-point reporting band. The mature
counter resets12->1. There are117 price moves, m71-548, then the estimate holds through1199; the last decade never matures
an episode (maximum count5). The observed grid and episode resets still interrupt convergence. No threshold or duration
search was made.

The **original18-month floor driver already causes zero**, firstm655: **32 actual-floor months versus32** in the
counterfactual. Both have66 raw-stop months, lastm681. The premise, exact stop freeze and recovery pass; the unchanged
strictly-fewer-months law fails. Tail core2.207867%, neutral4.312744%. Because zero is reached and convergence fails, the
conditional stronger-driver authorization is not used. Root initially proposed24 months, then clarified that any extension
must stop at the first caused driver,19,20,...; neither proposal was run. No floor driver or law changed.

The shared12-month price shock still passes all eight new assertions with **zero peak/terminal error**, both directions.
The control33 retains±0.1 points and fails only the two shared-shock terminal bounds. The exact reviewer6.25%/6%/3% HOLD,
all25 estimate-alone checks, the independent core-only counterexample and the original ceiling experiment pass. Of70
no-save assertions, the candidate has9 reds: **3 original economic failures**,2 superseded immediate-price expectations
and4 changed historical stock findings. Those categories remain explicit; none of the originals was restated to pass.
All **19,200/19,200** original monthly core/dial/estimate/stop rows match the actual compiled fixture to the bit.

Sequential javac37476/32404 and java24588 all exit0 and end; immediately-pre-JVM OS/counter maximum50.91/50.84%, normal
admission, MA2 on the box. No Game/save/probe/ensemble, process termination or tracked helper edit. Report
20261205-220457-354-CBAC1-fixture-fee1; retained [scaled patch, report, analysis, hashes and driver](CBAC1-shock-trials/README.md).
Production DebtManager and DataSave remain exactly33b0d90db's: no experimental state or save key is adopted. The previous
corrected --fast0 still covers the unchanged source; this revision adds diagnostic records only.

**Split feasibility:** ASH2-N does **not** come apart as clean commit reversions. Cost anchors are19a399e80 (model),
23edd1ca0 (cost check),d4f0697f3 (UI), but **6ca15e9c3 mixes cost-check repairs and ASH2-N**. Reverting it whole would remove
money/save proofs. A surgical split is possible: retain amortised-cost accounting, serialization and its checks; restore
main's neutral in the policy files and the shared DebtManager/Game/CentralBankCheck/AllChecks/UI hunks. The concrete
[file/commit grouping](CBAC1-shock-trials/history-separation.txt) is retained. No split or reversion is performed before
the starter's go. ★ Recommend the proposed split: finish CBAC1's already-reviewed paper and carry ASH2-N's full trials
to its own row. Mail the requested question and wait, without a third model design.

## Shared price shock: second delta review (12-05, blocked after two trials)

REV-CBAC1d's second look at 33b0d90db identifies a shared price disturbance: core and headline at3% for twelve months,
with target2% and a zero labour gap, add0.1 points to the neutral. Returning both prices to target leaves that error forever.
The independent-headline counterexample did not cover this case. The new section8 supplies the same temporary annual
shock to both price measures, fixes unemployment at6% and the true neutral at its opening value, and then removes the shock.
It also exercises the opposite direction. The residual bound after120 quiet months is the existing half-tenth-point
reporting band, not a fitted tolerance. The original economic/floor inputs and their assertions remain untouched.

Reality checked again: [HLW2017, equations4-5 and their discussion](https://bpb-us-e1.wpmucdn.com/sites.harvard.edu/dist/1/541/files/2023/11/Holston_Laubach_Williams_2017.pdf)
separate temporary disturbances to prices/output from persistent shifts in the rate/output relationship. The
[Bank of Canada's2025 assessment](https://www.bankofcanada.ca/2025/06/staff-analytical-note-2025-16/)
infers neutral rates from potential growth and saving/investment, with substantial uncertainty. Two annual price measures
are not independent identification of r*. These sources support separating transitory shocks; they do not calibrate this game.

★ Weigh the review's two directions. A response-duration gate would add lagged-rate, inflation and episode state, and a
long-enough supply disturbance can still persist while policy leans against it. Test the smaller second direction first:
pull the estimate toward NEUTRAL_RATE only when core, annual headline and labour are all inside their bands, at an interior
rule rate. Use1/120, already the learning/trend time scale, rather than search for a fitted coefficient. Material evidence
and every disagreement keep the current law, including exact HOLD. This permits temporary contamination but removes its
permanence; genuine shifts must keep earning their place. It is a bounded heuristic, not an HLW estimator. A helper checks
this one candidate against the unchanged convergence/floor experiments before the production design is adopted.

**First candidate rejected, no production change retained.** The helper's isolated1/120 quiet-decay trial passes the shared
shock (old residual±0.100000 points; candidate±0.036634 after120 quiet months), but fails original convergence: tail core
**2.266891%**, outside the unchanged0.1-point tolerance. The floor's raw stop still binds39 months and recovery holds,
but its actual dial reaches zero **0 months versus13** for the counterfactual; the original premise fails. The added-stock
path also changes, so its four red finding assertions are reported rather than rewritten. Unchanged control131/146 floor
months and all earlier economic checks pass; the new shock is red on33b0d90db. No tolerance, original input or assertion
was changed. Report bus20261205-211704-626-CBAC1-fixture-6db5; complete isolated sources,16 traces, hashes and JVM PID logs
in the helper worktree's target/quiet-decay-candidate/. All its JVMs ended, memory below80%.

★ Test one alternative from the review's response direction: inflation-only evidence needs the **previous actual dial**
less annual inflation to have leaned past the estimated real neutral by more than **one quarter-point dial step** for
**twelve consecutive rule months**, without annual inflation moving toward target by more than its existing reporting
band from the episode's first reading. These are observable policy resolution and a full annual price window, not fitted
outcomes. Labour corroboration remains immediate; neither opposing signal may be bypassed. The helper tests this isolated
candidate before any production adoption. No threshold search follows a red: if it too fails the unchanged convergence/floor
law, report the incompatibility to the starter and wait as instructed.

The new shock fixture permits either design: it requires the imposed shared disturbance and policy response, then bounds
the terminal error. It does not require a valid gate to make an error first, or to shrink an error of zero. Both original
economic experiments remain byte-for-byte unchanged.

**Second candidate rejected; the instructed stop condition applies.** The response trial's original tail core is
**2.652669%** and estimate**4.145253%**, so both unchanged0.1-point convergence tolerances fail. The original floor records
**0/0** actual-zero months: its premise and strictly-fewer-months proof fail, although raw-stop freeze and recovery pass.
At **m264**, the previous actual real-rate margin is**0.2482415 points**, under the0.25-point qualification; the mature
counter resets and the estimate freezes for936 months. The unrounded Standard steady relation is margin=(phi-1)*miss:
requiring more than0.25 points excludes misses at or under0.5 points. Grid rounding further breaks the twelve-month runs.
This explains the tested design's failure without claiming all possible identification schemes impossible.

The generalized new shock's eight assertions pass on this candidate with **zero peak/terminal error** in either direction,
and fail on the retained33 gate in exactly its **two terminal bounds**, each residual0.1 points. All original estimate-alone
checks, the independent no-evidence counterexample and the exact disagreement HOLD pass. The separate stock finding has
four red assertions under this candidate; none is weakened. Sixteen complete traces match the actual fixture core/dial/
estimate/stop bits in **19,200/19,200** rows. Response javac31724/10496 and java27948 all exit0 and end, both committed
memory readings below80% before each start. Report bus20261205-213047-614-CBAC1-fixture-404d, with decimal clarification
20261205-213102-576-CBAC1-fixture-fef2.

[The retained reports, patches, drivers, hashes and analysis](CBAC1-shock-trials/README.md) make both failed alternatives
reviewable. Production DebtManager is still exactly33b0d90db's; no decay, response episode or saved state is adopted.
★ Preserve every original law and report these two failed designs in the requested five lines; await the starter's
instruction before a further design. No RateRuleCheck, SaveFileCheck, mutation suite or seed0 probe is represented as
validation of a mend. The previous20:00 green results remain evidence only for33, whose new shock exposure is now red.

Merged main d76c762e4 /0.9.285 at1f71a975e; only generated-map conflicts, taking main pending regeneration on the merged
source. MA2 owns the box. Short local checks use the starter's17:20 override, both memory measures below80% before each JVM.
The previous20:00 evidence below describes33b0d90db; it is not validation of this pending mend.

**Final compile/index check:** corrected local **--fast exit0**, compile77s, maps regenerated, **0 firm /244 soft** stale
findings. Parent27476 exits0; OS/counter50.26/50.47%, subsequent guarded Maven/Java starts about50.4%, each below80%.
The first parent9640 exited1 before compilation because JAVA_HOME was absent; setting the existing JDK21 path fixed that
launcher failure. Logs target/cbac1/shock-fast*.txt; delegated verdict20261205-214538-697-CBAC1-fixture-6cb6.
Kept seven semantic map changes plus dials/harnesses/month-order, and restored786 map files that differed only in generated
date. Source is unchanged after this green compile. The provisional marker remains, explicitly naming the open P1.
Final pick is **ALL308**, with the existing money/save review line; no --pick suite was run.
All trial JVMs and the owned fast run have ended; no probe, full suite,80 or dry run was started in this revision.

## Final mends evidence (12-05, 20:00)

**Model final at b8aad84a0**, merged main **102e9d5de / 0.9.284**. The original experiments and the reviewer/HOLD law pass,
with the endogenous stock trap preserved separately. NeutralRateCheck **75 assertions**, RateRuleCheck **190 assertions**,
and full SaveFileCheck all exit0; all six isolated mutants go red (3/4/3/6/2/5 failures), control green. Final **`--fast` exit0**:
compile4s, maps regenerated, **0 firm stale findings** (240 soft). Parent31692 started at OS/counter54.50/54.58% and ended.
No check, tolerance or conservation/save law was weakened. The reviewer-case mutant wrongly raises .03 to .030083333333,
while the unmutated exact 6.25%/6%/3% fixture holds .03. Missing-trend load mutation fails saved and next-month equality.

**Requested AUTO2 seed0 probe complete**, one actual city run: `target/cbac1/enstest/cbac1-final53af-local2/`, snapshot commit
**b8aad84a06060efe3cba8dd067da09d8e553affa**, main's earth-2/world-1 data, 2,400 months in **1,191.1s**, exit0. The retained
[analysis and JSON](CBAC1-probe/README.md) verify **2,399** consecutive export rows (m2-2400), all audits present and passing,
**zero findings**, and the full m240-2400 window (**2,161** observations). The scorer's counted hard **M1 passes**. Its F1 entry
is informational against this run's own baseline, **not** an asserted comparative F1 pass; the other four policies and the
80-run ensemble have not run. Full A1's twelve-seed count is not met by a one-seed diagnostic.

| requested measure, m240-2400 | result |
|---|---:|
| median neutral, nominal / real | **5.939726% / 3.939726%** |
| neutral ceiling6% | **871 / 2,161 months (40.31%)** |
| ceiling labour tight / in-band / slack | **687 / 52 / 132** (band **0.2 points**) |
| neutral floor2% | **0 months** |
| longest ceiling spell | **94 months**, m420-513 |
| recorded estimate changes up / down / hold | **165 / 221 / 1,775** (386 moves) |
| A1 endpoint CPI CAGR | **2.635426%** |
| arithmetic headline year-over-year mean | **2.713901%** |
| headline mean outside the policy's zero-rate months | **2.762865%**, n2,136 |
| policy at zero | **25 months** |
| headline greater than target+1 point | **915 / 2,161 months** |
| longest headline-over-10% spell | **14 months**, m398-411 |

| era | mean real neutral | ceiling months | mean headline yoy | labour tight / in-band / slack |
|---|---:|---:|---:|---:|
| 240-719 | 3.013932% | 262/480 | 3.063233% | 430 / 16 / 34 |
| 720-1199 | 3.965687% | 287/480 | 2.151539% | 331 / 29 / 120 |
| 1200-1679 | 3.934418% | 276/480 | 3.316333% | 325 / 40 / 115 |
| 1680-2159 | 3.524646% | 46/480 | 3.291582% | 51 / 20 / 409 |
| 2160-2400 | 2.992117% | 0/241 | .787761% | 17 / 40 / 184 |

**Reading against the law:** this seed's CAGR lies in the 1%-3% band, and its mean headline outside the zero-rate spells is
within one point of target. Those two diagnostic readings meet the brief here; one seed proves no ensemble result. Published
main0.9.284 has A1 median **2.66% [1.96%-3.04%]** and mean-yoy median **2.75% [2.03%-3.12%]**. This seed is close to those
medians; it establishes no batch improvement. The estimate remains high and its ceiling binds often. Recorded moves compare each exported estimate to the preceding full-data row (including m239 for m240); holds include binding bounds. They are not reconstructed gate eligibility. Occupancy is not a
count of learning: disagreement now HOLDs, so a ceiling can be retained while labour is slack. The third and fourth eras
still have headline inflation over3%; the fifth is under1%. A bounded filtered proxy is not an identified equilibrium rate,
and a high realized policy rate or tight labour alone cannot establish r*. The HLW1990 real3.5% US /3.2% Canada and BoC2025
nominal2.25%-3.25% comparisons below remain historical context with different dates/objects, not a fitted target for this city.
★ Keep the committed calibration for the delta review, report the binding bound and eras, and do not fit one seed. The
separate stock experiment remains a policy-tools finding, not a reason to remove a conservation/save check or bend the original.

**Dispatch record:** the first remote probe queued behind UX25's dry run before starting a city. Own client29072 ended; its
waiting remote serve/controller/tail/sed remained, so their exact PIDs **2143772/2145224/2145225/2145226** were captured and
verified against command, start time and checkout before ending only those PIDs. Box status then confirmed that ensemble gone.
The first local wrapper38464 inherited `CBS_GATE_HOST=` into the status query and therefore waited before **any JVM**; it was
stopped by its captured PID tree. The corrected local guard queries box status with that variable unset, while actual execution
uses the starter's **17:20 laptop override** because UX25 holds the box. Fresh local2 parent **7048**, OS/counter53.83/53.78%;
java-version/javac/game start checks all about54%, game POSIX443966 = **Windows18780**. Every JVM start read both committed
measures and stayed below80%. All actual game data come only from the completed local2 run; no failed dispatch is counted.
Kept PID/admission/parent logs are under `target/cbac1/`; full snapshot and raw CSV remain at the run path above.

The read-only validation/probe reports are bus `20261205-192959-541-CBAC1-fixture-d66b` and
`20261205-195824-090-CBAC1-fixture-d493`, with move-count addendum `20261205-200140-809-CBAC1-fixture-2ffc`. Parent7048 and its JVM have ended; the analysis helper has ended. Final pick metadata
is **ALL, 307 harnesses**, requiring review for money (CentralBank, CentralBankStatements, Debt, DebtManager,
ui/CentralBankScreen) and saves (DataSave). No full `--pick` suite, 80 or dry run was run. The provisional ship marker remains
for the stranger's delta look; SHIP and the orchestrator's subsequent ensemble/dry-run order still govern readiness.

## Final scope decision: original experiments, separate stock finding (12-05, 19:15)

The starter's go at 19:04 (bus `20261205-190411-779-orchestrator-a3e9`) resolves the scope: the labour stock was my addition,
so removing it from the original bare/floor experiments weakens nothing. Restore those exact inputs and keep their assertions,
horizons and tolerances. Keep the matched-stock path as a separate section, asserting the finding rather than applying the
original no-stock recovery law to it. The stock path's zero-bound trap is a policy-tools question outside this batch.

DebtManager, DataSave, Game and RateRuleCheck are back to the **53afbb719 gate**: labour or existing annual inflation can
corroborate, neither may oppose; disagreement HOLD, including the reviewer's exact case. The twelve-month override, its signed
counter, save key and replay state are removed. There is no new save field beyond the already-tested neutral and labour trend.
The original one-price experiment never reads labour; its annual price supplies the evidence. Section 7 separately runs the
fixed endogenous stock against both 180e6e1dc's decision law and the current gate: **547 / 546** floor months. The historical
replay changes only the estimate after the same month's dial, using the exact archived old band/relaxation. Its trace already
matches the compiled vintage; the harness pins both counts and the persistent trap, and verifies even learning at stops
leaves the current stock core/dial path identical. This preserves the finding instead of hiding it.

All eight original assertions and the disagreement/reviewer checks remain. The new stock section asserts the zero-bound trap,
not recovery: once core is below the unstable zero-dial threshold, no change to the neutral can make the nominal rate negative.
The prior overrides and failed trials below are historical, superseded by this explicit scope decision. Rerun NeutralRateCheck,
RateRuleCheck and full SaveFileCheck, branch mutations, seed-0 probe and fast checks before sending mends for delta review.

**Final named checks green:** NeutralRateCheck **75 assertions, exit0** (11.1 seconds locally), original floor **131 versus
146**; the separate old/current stock traps **547 / 546**. RateRuleCheck **exit0** (box trip21 seconds) and full SaveFileCheck
**exit0** (box trip79 seconds), including native saved trend, next-month equality and missing-key/warm-load defaults. Parent
runner36932 exited0; launch OS/counter52.84/52.82%. Logs `target/cbac1/restored/NAME.txt`, `NAME-suite.txt`, and copied native
logs under `target/checks`. Each named call runs one harness. Main was fetched again and remains102e9d5de/0.9.284.

**Final isolated mutation proof:** unchanged control **exit0 / 0 failures**; removing the annual inflation leg **3 failures**;
inverting it **4**; allowing disagreement learning **3**, including the exact reviewer case; bypassing positive evidence **6**,
including the no-evidence counterexample; returning no saved trend on load **2** in the full native fixture; omitting the
stock reading **5** in the separate trap section. All mutants exit1. Counts come from anchored final summaries, not a word grep.
Sources/classes stayed isolated ahead of stable `target/classes`, under `target/cbac1/final-mutations/`. Every JVM passed
normal admission or the documented box-busy override and both memory readings below80%, with PIDs retained in that directory.
Parent35132 exited0 after all expected reds; no mutation remains running. Final fast and requested seed-0 probe follow.

## Sustained-deviation threshold: observed m84 reset; second variant remains red (12-05, 18:56)

The delegated 5a1b23ebb trace matches every row of both compiled candidate runs to the bit, including the actual private
counter projection versus the stored next count. The 2-point exception **does** repair the first m72 veto: after 53 strong
annual readings (m31-83), it overrides opposing labour m72-83. At **m84**, however, the run resets 12 to 0 solely because the
annual miss is **1.996997 points**, only **0.003003 points** below the cutoff. The labour gap is still **-0.779284 points**.
That is also the first estimate divergence from the recovering ORIGINAL-input current-gate control: candidate holds while
that control learns UP. Further vetoes m84-126 (annual deviations 1.997 to .021 points) and m181-193 (-.154 to -.005 points)
are all before the shock. At the shock, both legs already allow DOWN; its large-negative counter matures only at m621,
after the raw stop begins m614. Releasing that stop would break an original assertion, and it is unchanged.

★ Use a **strictly greater than 1 percentage point** annual miss for the same full **12 consecutive rule months**. This keeps
a material long-lived deviation (including the observed near-two-point miss) observable after the first correction; the
reviewer's exact one-point miss is at the neutral edge and still never overrides, even after two years. The choice addresses
the measured loss of evidence at m84, not a changed fixture or a fitted tolerance. The known sustained 1.733-point bias that
prompted the two-signal decision also lies above this cutoff. Both values remain explicit design estimates, not an empirical
neutral estimator. No further parameters change. The saved-state fixture now uses **-7**, so the signed counter's negative
side must survive serialization too. Its independent native-learning premise is unchanged.

This variant was fixed before its rerun. **NeutralRateCheck: 85 assertions / exactly 2 failures**, the same original floor
recovery/duration lines. Last stop **m1199**, core tail **-173,699,126.6305%**, neutral **4.3343%**, floor **545 versus 545**.
All new reviewer/override/reset/duration/purity and negative-counter save/old-save assertions pass. The unchanged eight
original requirements have not all passed. Runner **28264** exits **4** and ends before RateRuleCheck/full SaveFileCheck;
launch OS/counter **53.35/53.20%**, compile **78 seconds**, local admission **53%**, harness **12.0 seconds**, maps regenerated,
**0 firm stale findings** (240 soft). No mutation, probe, ensemble or dry run was started. The full failed check and the
[bit-exact two-point trace](CBAC1-floor-trace/two-point-override/README.md) are kept with the comparative evidence.

The causal boundary is now specific: the added unemployment stock makes even the old manager's common experiment fail;
the current manager on original inputs recovers without forbidden learning. The old/current common first divergence m72
and the original/common old divergence m78 are documented above and in the trace. The authorized one-year exception reaches
the first veto but neither tested material threshold restores recovery. A further change would require a decision about
those added inputs or a broader evidence/episode law; no arbitrary calibration search or fixture change follows this result.
The starter's gate-only instruction remains binding. Report these facts in five lines and wait; the provisional marker stays. Delegate report `20261205-184713-566-CBAC1-fixture-fd4d`;
normal admission, javac PID38624 OS/counter67.07/64.33%, java PID29744 65.17/65.99%, both exit0 and ended, with no model edits.

## The comparative trace and persistent-inflation exception (12-05, 18:34, validation pending)

The starter's 18:08 instruction asks for the old path and first divergence, rather than stopping at the spiral's equation.
The delegated comparison corrects the earlier scope inference. The same current labour stock with **old** DebtManager also
fails (547 floor months versus current 546). Original 180e6e1dc never read labour or evolved that stock: it recovers with
83 versus 97 floor months. With the **current** actual manager on those original inputs, it still recovers, **131 versus 146**;
selectively holding old updates the current gate forbids matches that current path in every one of 1,200 rows. Thus forbidden
learning is **not necessary** for original recovery. Main 102e9d5de has no NeutralRateCheck, so no main experiment was invented.

On the common labour inputs, first gate/estimate divergence is **m72**: annual/core 4.504918%, labour gap **-0.222147 points**;
old's 0.5-point band learns UP (4.133941% to 4.154816%), current's 0.2-point band holds. First dial divergence is m83, core m84.
The lagged stock vetoes a large annual miss; both later permit DOWN at shock onset. The isolated original-input control first
parts at m120, a tiny **0.007734-point** price miss with zero labour gap: holding it changes phase but still recovers. Original
current reaches zero with core **-2.387957%**, above the unstable -2.4% threshold; the common stock run lands below it.

★ Implement the starter's authorized exception for lagging labour: an annual headline miss **strictly greater than 2 percentage
points** in one direction for **12 consecutive rule months** overrides opposing labour. The reviewer's 3% versus 2% case remains
below that large threshold, even indefinitely. Both dials are estimates, chosen before this variant's results, not HLW parameters.
The override still requires the annual signal to agree with the core miss and preserves the original raw-stop freeze, slope,
learning gain, bounds, shadow/grid, fixture stock, horizons and all eight assertions. A weak month or reversal breaks the spell;
a mix/non-rule month or changed target clears it. Pure revision reads predict the next count without advancing it.

This is learning-gate state only. One bounded signed counter is saved; an old save missing it opens at zero (the pre-override
rule), including warm loads. PriceIndex retains 13 index points for one annual rate, not a year of annual readings, so that
series cannot prove twelve consecutive annual misses. The existing native learning assertion remains; a separately labelled
controlled nonzero counter solely proves serialization. RateRuleCheck snapshots/replays this extra evidence state.
New section 7 causes both directions, the 11/12 boundary, purity, the reviewer after two years, exact large-band edge, broken
spells/reversals/modes/target and the existing freeze. No original assertion is restated. The first variant is now tested: **NeutralRateCheck 85 assertions, exactly 2 failures**,
again the two original floor lines (last stop m1199, core tail **-193,387,441.9784%**, neutral **4.2649%**, floor **546 versus 546**).
All new persistence/duration/edge/reset/reviewer and native save/old-save assertions pass. The named runner **21016** exits **4**
and stops before RateRuleCheck, full SaveFileCheck, mutations or probe. Compile **72 seconds**, maps regenerated, **0 firm stale**
(240 soft); admission placed the 12.8-second check locally at **61%** committed after the launch's OS/counter **59.54/59.33%**.
The 2-point exception has not restored recovery; the delegate is tracing its decisions before any further gate change. The delegate's comparison/isolation reports are `20261205-182200-464-CBAC1-fixture-14cd` and
`20261205-183058-773-CBAC1-fixture-0e9d`; their full evidence is kept in [the comparative trace](CBAC1-floor-trace/comparison/README.md).

## The floor trace: the boundary is outside the evidence gate (12-05, 18:04)

The starter's 17:34 instruction (bus `20261205-173415-475-orchestrator-e446`) resumed work to diagnose the floor, explicitly
keeping the two failed assertions and all eight original requirements. A gate-only mend was authorized; a cause outside that
gate must be reported in five lines and work must wait. No production code or fixture has changed since 53afbb719.

The delegate's [complete monthly trace](CBAC1-floor-trace/README.md) records both existing 1,200-month experiments from m0
through m1199, with labour readings/trend/gap/sign, annual inflation/core/sign, the actual evidence verdict, raw rate advice,
stop flag, shadow/dial and estimate before/after. Its isolated driver compares every row's core/dial/estimate/stop to the
actual compiled fixture: **zero bit mismatches in either run**, and matching tail means/floor counts. Source and both CSVs
are committed with the evidence, so the observation can be reproduced on the exact model.

| month(s) | evidence and response |
|---|---|
| 600 | shock starts after the rule's reading; core 1.97835%, dial 4.5% |
| 601-675 | labour and annual inflation corroborate **DOWN** continuously |
| 613 | last OWN update: core -0.64729%, raw rule 0.30236%, dial 2.75%; neutral 4.27329% to 4.25123% |
| 614 | raw rule -0.04354% triggers the existing stop guard; dial still 2.5%, labour gap -2.60361 points, gate still DOWN |
| 618 | true neutral returns to 2.4% real; core -1.74376%, dial 2%, real-rate gap -1.34376 points |
| 648 | core -2.40612% passes below the fixture's -2.4% unstable zero-dial threshold; dial still 0.25% |
| 654 | first actual zero dial, core -2.47408%; the spiral is already established |
| 676-706 | later evidence veto, entirely within the permanent raw-stop spell |
| 708 | counterfactual floor learner reaches its 2% nominal lower bound; its core/dial/stop path is still identical to OWN |

**Cause:** `revisedNeutral` checks the raw rule's interior **before** the evidence gate. Every m614-1199 therefore freezes
OWN's 4.25123% estimate despite corroborating downward evidence at onset. The smoothed shadow takes another 40 months to put
the actual dial at zero. There, the unchanged fixture has `core_next = core + .04 * (.024 + core)`; below `-.024`, core falls
farther. Even the existing counterfactual that learns at stops cannot alter this path: both banks have exactly the same core,
dial and raw-stop flag in all 1,200 months and 546 actual floor months. An inflation override of disagreeing labour does not
address the decisive months: those already pass the evidence gate. The stop/shadow/dial/floor dynamics lie beyond the authorized
evidence-gate mend. The original freeze/recovery/duration assertions and their fixture remain intact.

The delegate's report is bus `20261205-180332-021-CBAC1-fixture-5a2d`; it finished without a model edit or a Game/save start.
Normal local admission passed (the box was free of gates), with successful javac PID **28208** at OS/counter **56.07/56.38%**,
then java PID **25956** at **55.97/55.91%**. An initial javac PID 26288 rejected `-J` in its argument file and exited before
compilation; the corrected launcher supplies it directly. All owned JVMs and the helper have ended. Only these diagnostic JVMs
ran; no additional named check, mutation, seed probe, ensemble or dry run ran. The provisional marker remains pending the
starter's decision, with this cause reported in five lines as directed.

## REV-CBAC1d: the two-signal mend (12-05, supersedes the first agreement-only attempt)

The orchestrator's premise decision at 16:45 (bus `20261205-164421-145-orchestrator-8095`) rejects splitting away the eight
convergence/native-learning assertions. They remain unchanged. Labour-only learning missed an enduring level error: the toy
settled 0.875 points below its true neutral while inflation stayed 1.733 points above target, with no labour corroboration.

★ Either labour **or the existing year-over-year headline** can now corroborate the direction of the core miss, and neither may
oppose it. The opposite signal vetoes learning; disagreement and two neutral signals **hold**, without a pull toward the prior.
This is the starter's decision. Core still sets the same month's dial; learning still follows it and only changes the next
month's neutral. Game passes the existing annual headline separately, and RateRuleCheck replays that same pre-month snapshot.
No new state/save field is needed. The existing native moved-neutral save assertion and all old-save/money checks stay.

★ `LABOUR_GAP_BAND` is now **0.2 percentage points** (estimated): the reviewer's explicit -0.25-point gap must count as an
opposing signal. `NEUTRAL_INFLATION_BAND` is **0.05 percentage points** of year-over-year headline minus target (estimated,
half a tenth-point reporting step). Both thresholds were chosen and recorded before running this model; exact edges are neutral.
The headline's annual window is the requested persistence, not an extra monthly accumulator or new saved history. These are
transparent game estimates, not HLW/BoC calibrations. Tight labour alone does not identify equilibrium r*.

The independent unemployment extension (.05 response and 1/24 return, original core curve/horizons/tolerances) remains fixed.
Its annual price is its single core variable; the native town uses the separate headline series. The counterfactual floor
learner bypasses only the stop, retaining **the same combined evidence gate**, so its original comparison remains meaningful.
Section 5 separately causes labour-only, annual-inflation-only, opposing signals in both directions, both in-band, exact edges,
and the reviewer's exact 6.25%/6%/3% case. Section 6 keeps the independent counterexample: annual inflation on target and fixed
zero labour gap teach nothing through 600 months of either upward or downward core miss. No old economic assertion is removed.

Reality, checked with the read-only helper and primary sources: the [Fed's monetary-policy principles](https://www.federalreserve.gov/monetarypolicy/principles-for-the-conduct-of-monetary-policy.htm)
call for a real policy response to persistent inflation deviations; that is a **policy-rate** principle, not automatic reclassification
as neutral. [Brainard (2018), Estimating the Neutral Rate](https://www.federalreserve.gov/newsevents/speech/brainard20180912a.htm)
describes inference from observed rates, inflation, unemployment and GDP, with uncertainty and different short/long-run objects.
[FRBSF Economic Letter 2025-10](https://www.frbsf.org/research-and-insights/publications/economic-letter/2025/04/underlying-trends-in-us-neutral-interest-rate/)
explains how an extended real-rate gap can contribute to missing the inflation goal. The reverse implication is not generally valid:
supply shocks, expectations and policy lags can also move inflation. Twelve-month overlap establishes a measurement horizon,
not proof of a persistent cause. The game's stationary, interior, shock-free toy permits the inference algebraically; a played city
need not satisfy those assumptions. No cited source prescribes this exact OR/veto algorithm, either band or the learning gain.

The reviewer's historical comparison is corrected: [HLW (2017), Table 3, p. S66](https://bpb-us-e1.wpmucdn.com/sites.harvard.edu/dist/1/541/files/2023/11/Holston_Laubach_Williams_2017.pdf#page=8)
reports 1990 **real** r* at 3.5% US / 3.2% Canada. The [BoC's 2025 assessment, Tables 1-2](https://www.bankofcanada.ca/2025/06/staff-analytical-note-2025-16/)
is 2.25-3.25% **nominal**, built from several structural/market models. Neutral is latent and defined after cyclical shocks dissipate,
with inflation on target and output at potential. Neither tight labour alone nor one high realized real rate establishes equilibrium r*.
The helper's source report is bus `20261205-165817-221-CBAC1-fixture-42b9`; no JVM, edits or saves were used for that review.

**Validation stops on the original floor assertions, per the starter's explicit instruction.** The final `--fast` on this
model exits **0**: compile 80 seconds, maps regenerated, 0 firm stale findings (240 soft). The original named runner was
waiting for admission, not executing tests: UX25's dry run occupied the box and its live local `gate.sh` timeout argv also
blocked local fallback. The helper confirmed a live admission predicate, not a stale lock. That queued runner was stopped by
its captured parent PID **32452**, including only its own children.

The orchestrator's explicit **17:20 dispatch override** (bus `20261205-171957-095-orchestrator-71b4`) authorizes these three
short checks, mutations and seed-0 probe directly on the laptop while `--status` confirms a gate/dry run on the box; timing,
pictures and the 80 stay on the box. Guard every JVM below **80%**, reading both Win32_OperatingSystem virtual memory and
Get-Counter's committed percentage; return to normal admission when the box is free. Fresh fast launch PID **2716**, committed
43.91% / Win32 virtual 43.87%; NeutralRateCheck PID **37056**, 47.11% / 47.14%, one JVM at a time, 64 MB initial / 2048 MB maximum,
fatal real OOM, diagnostic unlock/GCLocker retry 100, soft timing. The owned runner PID **27028** and these children have ended.

NeutralRateCheck exits **1**, **69 assertions / exactly 2 failures**, and stops the sequential runner. The original floor assertions are red: recovery has not
occurred at **m1199**, the last decade's core is **-30,528,059.7412%**, estimate **4.2512%**; the rule spends **546 months** at
the floor in both the guarded and counterfactual floor-learning runs, so the required strict reduction fails. The fixture's
stop count is **586 months**. Those exact original assertions, horizons and tolerances remain unchanged; no calibration or
fixture adjustment follows the result. The read-only collation (bus `20261205-173039-132-CBAC1-fixture-56e7`) confirms
these are the only failures; the copied direct log is byte-identical to the original.

The other original convergence assertions pass: the OWN last-decade core is **1.982456%**, neutral **4.401366% nominal /
2.401366% real** versus the true **4.4% / 2.4%**, dial **4.3833%**. FIXED remains at the old 1% real neutral and core **4.750118%**
versus its 4.8% closed form. At true 5% real, the estimate reaches its exact **6% nominal ceiling** and core **4.082825%**.
The native save premise now succeeds by **m62**, neutral **3.009721%**. The trend **0.00117175289613** crosses exactly; next-month
neutral/trend/dial/shadow bits and every missing-key/warm-load/default assertion pass. All **4** additional played-month money
audits pass. The combined-evidence run counts **223** corroborating months, **86** labour contradictions, **891** unconfirmed,
and **223** estimate moves. These successes do not waive the two original floor findings.

Logs: `target/checks/NeutralRateCheck.txt`, copied to `target/cbac1/two-signal/NeutralRateCheck-direct.txt`; PID/verdict records
in `target/cbac1/two-signal/direct-pids.txt` and `direct-verdicts.txt`; final fast log `target/cbac1/final-fast.txt`.
**RateRuleCheck, SaveFileCheck, mutations and the seed-0 probe have not run on this two-signal mend.** The 80 and ALL dry run
also remain unrun. The starter's instruction is to mail the failed figures and stop here; the provisional marker stays.
Merged main for this attempt is **0.9.284 / 102e9d5de**.


## REV-CBAC1d P1: agreement, not the absence of contradiction (12-05)

The review at 180e6e1dc correctly rejected the in-band exception: with 3% inflation, a 6% unemployment trend and 6.25%
unemployment, the -0.25-point gap still raised the 3% estimate to 3.00833%. Section 5 even asserted that exception. The older
reading below is historical and superseded by this mend; the 73 in-band ceiling observations were material.

`DebtManager.labourCorroborates(miss, gap)` now requires matching signs **past** `LABOUR_GAP_BAND`, whose one sentence states
that threshold (the same estimated half point; neither edge qualifies). `revisedNeutral` retains prior relaxation for a material
contradiction, learns only on corroboration, and otherwise holds. ★ A zero/in-band gap supplies no new evidence: hold rather
than erasing a learned estimate merely because slack has closed. This changes only neutral learning; no save, money,
conservation, timing, dial-setting or amortised-cost mechanism changes, so the starter explicitly exempts the long reruns.

Section 5 now causes the reviewer's exact no-corroboration case and asserts no rise, plus holding above the prior, a zero gap,
the symmetric in-band case, and exact threshold edges. Its old learn-inside-band assertion is replaced by that law. Bare
fixtures require an evidence review too: a helper is checking their missing labour inputs before any restatement.

The reviewer's reality correction also supersedes any implication below that 3.5% real itself proves an implausible estimate:
HLW Table 3 reports 1990 real r* of **3.5% for the US and 3.2% for Canada**; the Bank of Canada's 2025 assessment is
**2.25-3.25% nominal**. Different dates/definitions matter. Tight labour alone does not identify an equilibrium rate.

The first full rerun preserves **eight red assertions** (log `target/cbac1/agreement/NeutralRateCheck.txt`, exit 4). The bare
manager fixtures now supply explicit corroboration; controls have the otherwise-required evidence, and their old assertions
pass. The toy economy has a candidate independent unemployment stock driven by its real-rate gap (response .05/month,
return 1/24 toward NATURAL, fixed before seeing outcomes), with the original core curve, horizons, bounds and tolerances
unchanged. It settles at core **3.73324%**, estimate **3.52480%** versus **2% / 4.4%**, fails the ceiling convergence claims and
does not reach the floor in the old fall experiment. The native save town's moved-estimate premise also fails at m121,
estimate still **3%**. Those failures are retained, not accepted or hidden. The agreement-only section itself passes.

The helper identified the incompatibility: the accelerationist curve links the *change* in inflation to the real-rate gap;
steady off-target inflation can coexist with a zero labour gap, which supplies no corroboration. No fixture parameters or
tolerances were tuned. A premise decision is with the orchestrator (bus `20261205-164144-983-CBAC1-738d`): recommendation is to
separate a conditional, explicitly corroborated control experiment from that independent-labour counterexample, and separate
distinctive-state save coverage from a claimed native learning event. No economic, save or conservation assertion is removed
without settling that decision. The source's candidate unemployment extension is not yet accepted validation.

The first amended probe, `cbac1-agree1` on dec3b3bff/0.9.283, was stopped by its captured PID 33232 when the starter reported
HF1's main 0.9.284; no final result is claimed. Merge that main, then restart the requested seed on its final model. The
mutation and final reruns are pending; the provisional marker remains.

## Resumed by Codex (CBAC1cx, 12-05, before REV-CBAC1d)

The labour-gated tree's first NeutralRateCheck and CurrencyCheck passed on the gate box. The new save fixture also covers a
save with `policyNeutral` still present but `policyUnemploymentTrend` absent: the neutral survives to the bit, the missing trend
clears even a previously played trend, and the first labour reading opens a zero gap. SaveFileCheck borrows this native fixture;
its wrapper initializes and restores the harness streams independently of NeutralRateCheck.main.

Red by mutation, isolated copies compiled ahead of a stable classes snapshot under `target/cbac1/mut-gate/` (every local JVM
started below 85% committed, PIDs recorded there): `labourContradicts` always false fails **5** assertions, including both
contradicting misses and release from the ceiling; the gate inverted fails **23**, including agreement in both directions and
learning inside the band; `NEUTRAL_RELAX = 0` fails **1**, the explicit first-month departure from the ceiling (its closed-form
assertion still reads the mutated constant); dropping the restored trend (`setUnemploymentTrend` always NaN) fails **7**, including
the saved trend and the following month's bitwise equality. All four runs exited 1. Counts are the harness's final FAILED count,
not a case-insensitive grep, which also matches labels saying "the proof can fail". The original unmutated section 5 passed.

RateRuleCheck found a new snapshot-replay mismatch at m67: dial and shadow agree, the town's neutral .0306093066 against the bare
manager's .0307640802. The helper traced it to omitted evidence: Game reads the pre-month unemployment against its trend before
ruleMonth, but the bare replay had a zero gap. The replay now captures that same pre-month trend and unemployment, reads them
before ruleMonth, and additionally requires the resulting trend and gap to match to the bit. The original dial, shadow, neutral,
path and conservation assertions remain. Omitting the labour snapshot is the red fixture above. SaveFileCheck's first borrowed
fixture exposed uninitialized harness streams and was corrected; the full rerun passes (280 seconds locally).

The final short checks (one named harness per batch-check call) are complete: **NeutralRateCheck, CurrencyCheck, RateRuleCheck,
SaveFileCheck, PolicyPreviewCheck, HomeMarketCheck, CentralBankCostCheck, BondPremiumCheck, HoldersCheck,
CentralBankStatementCheck and CentralBankPaceCheck exit 0**. **ScaleCheck exits 3**, only the already registered HL2 line,
`...savings: the copy is K times the city's within 0.0160 in all 6 months`, worst 0.0222; no new red. Its keys/own-discount checks
remain unchanged. Logs are under `target/cbac1/finish/NAME.txt` and `NAME-suite.txt`. Calls used the box when admitted and the
laptop under the memory guard otherwise; the checks paused while HF1's dry run occupied the machines. All mutation jobs and the
read-only helper have finished.

**Long-check dispatch exception, orchestrator's explicit instruction at 15:15 12-05** (bus message
`20261205-151519-144-orchestrator-78bf`): UX25's final checks and HF1's dry run/gate now own the box for about two hours;
"run CentralBankCheck and LongPlaytest on the laptop now, both at once", directly with the batch classpath and long timeouts.
The owned guarded runner (PID 33124) was stopped by its PID tree, including its box client, without touching another session.
Final direct starts at 15:21: CentralBankCheck **29124**, memory **52.41%**; LongPlaytest **32532**, **53.62%**. Both use main's data,
AllChecks' 64 MB initial / 2048 MB maximum heap, fatal real OOM, diagnostic unlock and GCLocker retry 100, soft timing, and a
two-hour timeout per owned process. Logs: `target/checks/CBAC1-CentralBankCheck.txt` and `CBAC1-LongPlaytest.txt` (stderr beside
each); PID and exit records: `target/cbac1/long-pids.txt`, `long-verdicts.txt`. An initial launch lacked the diagnostic unlock and
never entered the harnesses; the next launch was stopped within a minute to match the heap limit too. Neither is counted as
validation. This is the starter's dispatch override, not a general process change.

**CentralBankCheck complete:** direct exit **0**, **3,014 seconds** (50.2 minutes), final `All checks passed.` The accounting,
remittance, held-pair, rule/strictness and save assertions all pass. The direct runner and both JVMs have ended; no helper remains.

**LongPlaytest complete:** direct exit **1**, **1,852 seconds**, ending m2405 with **2,404 audited months**. The read-only helper
found exactly one failure: `industry stands farther out than the homes, once, m2400`, the **already registered CL7** label in
main's `docs/notes/known-reds.txt` (industry 44.20 km / 9,860 boxes; homes 41.90 km / 184,123 boxes; outer kinds 55.10 km /
8,537 boxes). It is the inherited early-home-cell/later-works map class, not a new red; BMV1 did not fire. The raw exit remains
recorded as 1; the known-red classification is stated separately because these were direct JVMs, per the dispatch instruction.
No money, pooled/household conservation, M0, issuance, remittance/profit or holder-book findings in any audited month. The
central bank's face pair and `paperDiscount`/`centralBankUnearnedDiscount` pair are clean every month. All **81** HA1 money
fixtures pass, including amortisation, domestic transfers, transit save/reload and carrier/orphan detection. Six map reloads
are identical; zero unexplained moves among 4,933,017 boxes / 48 month pairs; both trade windows clean. No check or tolerance
changed to accept CL7. The helper's report is bus `20261205-155817-713-CBAC1-long-284e`; its session ended, without edits or JVMs.

The full named-check verdict is therefore green apart from main's existing **HL2 (ScaleCheck)** and **CL7 (LongPlaytest)**
classes, with no new reds. Neither needs a new queued row or a changed check. `origin/main` was fetched again at 16:12 and is
still `86e6984b5` (0.9.283), already contained in this branch. Final **`--fast` exit 0**, after the long JVMs ended: compile 3 seconds,
maps regenerated, **0 firm stale findings** (240 soft); started at **44.22%** committed, PID 30308. The final pick is **ALL, 307
harnesses**; review needed for money (`CentralBank`, `CentralBankStatements`, `Debt`, `DebtManager`, `ui/CentralBankScreen`) and
saves (`DataSave`, with Game's save/load paths). No full `--pick` suite was run: ALL awaits the authorized dry run. The ship file
passes `tools/known-reds.sh`. The provisional marker stays for REV-CBAC1's delta review; the 80 and any ALL dry run have not run in this turn and follow
the starter's review/dispatch order. The ensemble must use the newest baseline and the main it will ship onto.

### Reading the gated probe against the real law (the delta review's evidence)

The read-only helper independently counted the saved AUTO2 seed 0 CSV (the 9351a2d7e model; subsequent changes are harnesses,
records and model comments, with the same executable mechanism): m240-2400, 2,161 observations, median neutral **5.535%
nominal / 3.535% real**, ceiling **195 (9.02%)**, floor **0**, longest ceiling spell **39 months**. Of the ceiling months, **122**
have tight labour, **73** are inside the band, **none** have slack labour. The headline's A1 is **2.66%**, its mean outside the
zero-rate floor **2.76%**, with **no** zero-rate months. This is one seed's evidence, not the 80's verdict.

| months | mean neutral, real | ceiling months | mean headline yoy | reading |
|---|---:|---:|---:|---|
| 240-719 | 3.21% | 82/480 | 4.34% | tight gap in 386 months; demand pressure or a structural founding decline in unemployment |
| 720-1199 | 3.61% | 29/480 | 2.56% | tight gap in 290 months; still not a stationary-equilibrium estimate |
| 1200-1679 | 3.59% | 51/480 | 1.48% | 44 ceiling months inside the band; headline alone cannot identify the core miss |
| 1680-2159 | 2.59% | 0/480 | 3.64% | slack gap in 353 months; the estimate unwinds, counterevidence to a stuck ceiling |
| 2160-2400 | 3.74% | 33/241 | 0.83% | 25 ceiling months inside the band; the CSV lacks core, so causation remains unproved |

★ Keep the present calibration for the delta review. A different city's equilibrium can exceed advanced-economy r*, and a high
observed real policy rate is not an independent equilibrium estimate. The gate removes contradictory evidence at the ceiling;
the explicit no-windup fixture proves immediate release, and era four shows release in feedback. The higher median and the
third/fifth eras remain limitations, not grounds to pick a stronger pull from an offline replay without policy/economy feedback.
No additional model tuning is justified by this one seed. The existing 19-month spell above 10% inflation is recorded, not hidden.

The literature's scope is narrower than the paused handoff's attribution; the code comments are corrected accordingly:
[HLW 2017, eqs. 4-9](https://www.frbsf.org/wp-content/uploads/sites/4/wp2016-11.pdf) identifies low-frequency r* jointly through
an IS/output-gap equation and a Phillips curve with transitory shocks; its trend-growth and other r* components are random walks.
It does **not** prescribe the game's inflation-miss/labour-sign rule. The unemployment EMA is a trend proxy, not an identified
NAIRU, and structural unemployment can mimic demand pressure. The band still learns: this rejects contradictory evidence,
rather than requiring positive evidence of agreement in every month.
[Curdia, Ferrero, Ng and Tambalotti 2015, eqs. 4-5](https://www.frbsf.org/wp-content/uploads/sites/4/CFNT_2015_USTrackRe_WP.pdf)
provides an alternative stationary efficient-rate model with persistent productivity/taste shocks; it supports stationarity as
a modelling choice, **not** the game's 1% real prior, monthly 1/120 speed or contradiction-only shrinkage.
[Barsky, Justiniano and Melosi 2014](https://www.aeaweb.org/articles?id=10.1257/aer.104.5.37) studies a volatile flexible-price/wage
natural rate excluding markup shocks, a different object from HLW's slow intercept. These are motivations, not a claim that this
simple guard reproduces either estimator. The calibration, the band and the prior are explicitly design estimates.

## Paused (14:05 12-05, the budget stop; Codex carries it from here)

**The orchestrator's instruction (13:27 12-05), the task:** gate ASH2-N's learning before the 80; don't ship it bounded. An
estimate on its own ceiling 890 of 2,161 months, never below 5.6% after m240 (even at 1.71% yoy), is windup, not learning; HLW's
r* reads about 0-2.5% real. Mend it as HLW does: the estimate learns only when the core miss and the labour (or output) gap
agree; a cost-push miss with slack learns nothing; the estimate may relax toward its prior when they disagree, if the literature
backs it (say which). Rerun the one-seed probe (AUTO2 seed 0, 2,400 months) and report the median estimate, the months at the
ceiling and at the floor, and the per-era readings, with a fixture red by mutation for each rule: a cost push learns nothing,
agreement learns, no windup holds the ceiling. Merge origin/main on the way (done: 0.9.283, `88bd57244`). A mechanism change
owes REV-CBAC1's delta look: mail "mends at" with the probe's figures. The 80 runs once, on the mended tree, against the newest
baseline (`docs/ensemble/0.9.282.md` at 11:39 12-05; ask the orchestrator).

**What is built (this commit; compiles, `--fast` exit 0; NOT yet run: NeutralRateCheck, the mutations, any other harness).**
`DebtManager`, a paragraph "THE LABOUR GATE" in the banner "the rule's own neutral", three dials and a reading:
`readLabour(u)` (Game, every month just before the dial block, `populationManager.getUnemploymentRate()`): the gap is the trend
as it stood less u (above nothing when tight), then the trend closes `NAIRU_SMOOTHING` (1/120) of its distance (a one-sided
time-varying NAIRU, Staiger, Stock and Watson 1997); the first reading is the trend. `revisedNeutral()`: at a stop it holds as
before; when `labourContradicts(miss, gap)` (over target with the gap under -`LABOUR_GAP_BAND` (.005), or under target with it
over +.005) it learns nothing and relaxes `NEUTRAL_RELAX` (1/120) of its distance to `NEUTRAL_RATE`; otherwise (agreement, or a
gap inside the band) it learns `NEUTRAL_LEARNING` x miss as before. ★ Why a gap inside the band learns: at a steady state with
the neutral wrong the economy sits at its natural rate with inflation steadily off target (NeutralRateCheck's bare economy,
sections 2-3, reads no labour, gap 0), the case the estimate was built for; a strict "only on agreement" never learns there.
★ The relaxation's literature: a stationary natural rate reverts to its steady state (Barsky, Justiniano and Melosi 2014, AER
P&P; Curdia, Ferrero, Ng and Tambalotti 2015, JME); HLW 2017's r* is a random walk and would hold still, and offline (below)
holding still left the played city on its ceiling. The trend is saved (`DataSave.policyUnemploymentTrend`, Game's save and
load beside `policyNeutral`; null reads NaN: the first month's unemployment is the trend). NeutralRateCheck: section 4 gains
the trend's save assertions; a new section 5, "the labour gate" (header item 5): the reading, a cost push learns nothing (at
the prior to the bit; above it relaxes, does not rise), a tight-market shortfall relaxes too, agreement learns both ways, a gap
inside the band learns, and no windup holds the ceiling (off it on the first cost-push month, then the closed form
(1 - NEUTRAL_RELAX)^120; one agreeing month under target moves it at once).

**The probe on this tree (laptop, local, `target/cbac1/enstest/cbac1-gate1`, AUTO2 seed 0, 2,400 months, the neutral, the gap
and the trend as `-Densemble.extra` columns):** median 5.54% nominal (3.54% real; ungated 5.98%); at the ceiling 195 of 2,161
months from m240 (ungated 890); at the floor 0; A1 2.66% (ungated 2.68%); yoy off the floor 2.76%; no months at 0%; the dial
averages 7.26% (ungated 7.72%). Per 480-month era from m240, the neutral's mean, months at the ceiling, yoy, the dial: 5.21%,
82/480, 4.34%, 8.49% | 5.61%, 29/480, 2.56%, 5.85% | 5.59%, 51/480, 1.48%, 6.81% | 4.59%, 0/480, 3.64%, 8.16% | 5.74%,
33/241, 0.83%, 6.70%. Read: the gate takes the windup off the ceiling (890 to 195), but the estimate still sits about 3.5% real,
over HLW's 0-2.5%; the young city's boom (tight labour, high inflation, a 5% real rate) is agreement, so it learns up there.
Offline on the ungated run's CSV (`target/cbac1/gatesim2.py`, no feedback, the headline for the core): relaxation 0 left 790
months on the ceiling, 1/240 300, 1/120 185, 1/60 137 (medians 5.85%, 5.49%, 4.90%, 4.15%).

**Next (whoever resumes):** 1. run NeutralRateCheck (`./batch-check.sh NeutralRateCheck`), fix what is red; 2. the mutations,
one at a time on a copy of DebtManager compiled into `target/cbac1/mut` ahead of target/classes: `labourContradicts` always
false (the cost-push assertions go red), the gate inverted (agreement goes red), `NEUTRAL_RELAX` 0 (no-windup goes red); write
which went red into section 4 of these notes; 3. decide with the orchestrator whether 3.5% real is the city's or the gate's
(a stronger relaxation, or the gap's band, moves it; the offline table above); 4. the harnesses the change reads: NeutralRateCheck,
CurrencyCheck, RateRuleCheck, SaveFileCheck, PolicyPreview's checks, HomeMarket's, CentralBankCheck (box, ~17 min), then the
pick; 5. mail "CBAC1 mends at <commit>" with the probe's figures (REV-CBAC1's delta look); 6. the 80 on the go
(`JAVA_OPTS=-Densemble.extra=neutral=getDebtManager.getNeutralEstimate;ugap=getDebtManager.getLabourGap`, the newest baseline,
counted by `target/cbac1/neutral80.py`), then "dry run?".

## Where it stands (17:50 12-03, the 80 next)

REV-CBAC1 (Claude, a stranger, on `38abddab3`): SHIP, two P2s and two P3s, none blocking. Mended in `d4f0697f3`, strings and one
ratio row, no redraw (UX22 redraws the page): P2-1, the three labels on the central bank's page that still said "against face"
(the gains ratio, the mark's ratio, the month's bought-and-sold card) now say against what it carries, its amortised cost; P3-1,
the ladder's last column is "gain on its cost", so a row reads as market less carried, not market less face (a carried column is
UX22's to draw); P3-2, the income ratios gain "Its premium amortised, of what it earned", the one line of "Earned" without a row.
P2-2 is the 80's: each AUTO2 seed's neutral estimate, a column through `-Densemble.extra` (the ensemble keeps no saves), its
median and its months at either bound (2% and 6% nominal), beside A1 and the floor share. Merged with 0.9.269 (UX16; SW3 with
SW4; UX23-C; conflicts only in the generated docs, main's taken and regenerated, and AllChecks' registry line, both sides kept).
On the merged tree the harnesses on the files both sides changed (CentralBank, Game, the central bank's page, PolicyScreen: CentralBankCostCheck,
GapFundingCheck, FundingPageCheck, MoneyPagesCheck, FloatLinkCheck, NewGameCheck, CurrencyRegimeCheck, SaveFileCheck,
HoldersCheck, NeutralRateCheck, BondPremiumCheck; box) are green but MoneyPagesCheck, red only on main's registered line
(the central bank's Money, 160 of 258); the gate runs the rest.
Since: merged 0.9.270 (HCT1) and 0.9.272 (PFR1 with PWF1, UX27), generated docs only, `--fast` exit 0 (`5ee157fb7`); 0.9.273
(KFS1, interface and checks) not yet. **Stopped at 03:15 12-04 for the laptop's 05:00 restart, nothing running:** waiting for
"CBAC1 80 go" (sixth of the box's 80s); at the go, merge origin/main first, then the 80 with
`JAVA_OPTS=-Densemble.extra=neutral=getDebtManager.getNeutralEstimate` and `BASELINE=docs/ensemble/0.9.274.md` (MED2's, the newest, the orchestrator 12:08 12-04), counted by
`target/cbac1/neutral80.py` (not committed: the median and months at either bound, the floor share and spell, yoy off the floor).
Next: the 80 on the go against `docs/ensemble/0.9.274.md`, then "dry run?". QUEUE.md: ship.sh retires CBAC1's row; ASH2-N's row
is the orchestrator's.

## 1. The cause, on main (0.9.256, 2323f9252)

Main's central bank carried its paper at face and booked what it paid over face as a loss on paper the month it bought
(`CentralBank.buyPaper()`: `paperGains -= price - face`). A probe on a copy of main (`target/cbac1/probe/CbacProbe.java`, not
committed): HoldersCheck's reopening town (`reopeningFixture(label, false, PREMIUM_RISE)`), the rates taken back down four points,
then the dial at 30%. **At m64 it bought $47.560865k of face for $48.918353k, a premium of $1.357488k. That month's gains on paper
were -$1.357488k, the whole premium**, beside coupons of $0.153582k and reserves' interest of $2.196641k: a struck loss of
-$3.400547k, all of it carried, its equity $509.681811k to $506.281264k. Its lines' own discount, $0.215801k, was booked nowhere
(main's line carried the bank's discount passed across, not the central bank's cost). The same probe on this tree: gains $0, the
month's step -$0.003885k, the struck loss -$2.046944k, equity $507.634867k, the lines' own -$1.353603k (-1.357488 + 0.003885).
CentralBankCostCheck's own town (the builders' rule off, as HoldersCheck's main has it) bought $7.570913k for $7.646206k at m64;
main would have struck -$1.904883k that month, this tree -$1.829802k.

## 2. The real law

The Federal Reserve carries its securities held outright at amortised cost: face, plus "unamortized premiums" and less
"unamortized discounts", amortised on an effective-interest basis over the life (the H.4.1 release, table 1's lines; the Fed's
annual financial statements, note on SOMA securities). IFRS 9's effective interest rate and ASC 310-20-35-18 are the same method:
a premium or discount is a yield adjustment from the date of purchase, not a gain or loss; a premium on a callable bond is amortised
to the first call (ASC 310-20-35-33), the case BPM1 already wrote for the commercial bank. A sale or a call books its gain against
the carrying amount.

## 3. What changed

- `Debt`: the central bank's own discount is `centralBankCostDiscount` (★ renamed from `centralBankDiscount`: an old save's key is
  not read, so an old save's paper is carried at face, the figure it carried it at, with no conversion code and no format bump),
  signed in `setDiscount`, `reopenForCentralBank`, `addOnForCentralBank` and `sell()`; `bankStep()` generalised to
  `holderStep(own, face)`; `centralBankAccrete()` steps it by the interest method (the straight-line line on it dropped from
  `accrete()`).
- `DebtManager`: `accretedForCentralBank`, struck beside the bank's in `processAllDebts()`; `centralBankUnearnedDiscount()`;
  `centralBankMarkGain()` against what it carries; `centralBankCarriedLadder()` for the ladder.
- `CentralBank`: ★ `paperDiscount`, signed, its book's own discount held beside the lines' (the held pair, as the bank's
  unearned discount is), saved as the array's last slot; `buyPaper` books nothing; `sellPaper(price, face, own)` and
  `paperBoughtBack(price, face, own)` against carrying (two-argument forms pro rata to the book); `takeAccretion(step)` into
  ★ a line of its own, `Line.PAPER_ACCRETED`, in `monthProfit()`; ★ `Sheet.PAPER` stays at face with `Sheet.PAPER_PREMIUM` beside it
  (the H.4.1's shape: face, then the unamortized premiums and discounts); `totalAssets()` at carrying; `redenominate()`.
- `Game`: the open-market operation and the households', businesses' and world's purchases through `Debt.sell()` at cost, the
  sale passing the central bank's own; `callLine` passes its own; `centralBank.takeAccretion(...)` after `bank.takeDiscount(...)`.
- `CentralBankStatements`: the step's income line, the premium's sheet line, the mark and ★ the ladder's gain against what it
  carries (the ladder gains a `carried` column in its record; the screen's columns are unchanged). `ui/CentralBankScreen`: words and
  the figure the ratio and the book card read (`getPaperCarried()`), and the ladder card's sentence, which said "the central bank
  carries its paper at face". No redraw.
- `LongPlaytest`: the held pair joins its monthly audit beside the face pair.

## 4. The checks

**CentralBankCostCheck** (new), ten sections, every one on a fixture of its own in scratch: the purchase books nothing (red on
main: the probe's figures); the interest method struck apart (the treasury's own solver, `Debt.effectiveRateOf`) agrees to 1.7e-15,
the yield level to 2.7e-15 over 21 months, the first step -0.006351 against straight-line's -0.006516; a two-year line carried to its
face exactly, the steps summing to the premium; a sale against carrying (gain $0.336162k where against face it would be $0.603769k:
the premium it still carried counted again); a discount accreting and a call booking the unearned $0.485748k; every purchase path
alone and the played city's (the bank's, the households', the world's); a save to the bit and an old save at face; the statements
under a cent; 58 months each holding the audit, the remittance and the held pair (worst gap 7.1e-15).

Restated to the real law (they asserted the mark against face by name):
- CentralBankCheck 11: "...and the central bank its own against face" is now nothing booked and its own discount the face less the
  price less the step; 12's profit sum carries the step.
- HoldersCheck 4: "...its gain against face in the month's profit" the same.
- CentralBankStatementCheck 5: each rung's gain against what it carries, and the mark against `getPaperCarried()`.
- HoldersCheck and ScaleCheck's lists of Debt's save keys: the renamed key.
- CentralBankPaceCheck 3: a sale's PAPER_GAINS line is the price less what it carried the face at (the face less the own discount
  that went with it, read per piece at the probe); against face it would be $12.328414k where it is $4.710009k, the premium it
  still carried counted again. 7: a save from before CBK2 is from before CBAC1 too, so both sides of its comparison are cut to
  main 0.9.256's width first (`CentralBankCostCheck.beforeCbac1()`: the last slot, PAPER_ACCRETED from both line blocks,
  PAPER_PREMIUM from every month's sheet, main's key on the lines) and only CBK2's parts differ; CBK2's lines are the last of the
  enum before CBAC1's. CentralBankCostCheck's own old save is cut the same way, faithfully.
- CentralBankStatementCheck 6: an array cut where CBK1's slots begin has no slot for the own discount, so it carries its paper at
  face: its assets are the bank's with that discount put back.

Red by mutation (each mutated class compiled apart and put ahead of `target/classes`, `target/cbac1/mut/`): main's booking
(`paperGains -= price - face` in `buyPaper()`) fails CentralBankCostCheck's 25 lines; straight-line for the central bank's step
fails 6 (the step struck apart, the yield level, not straight-line's).

**ASH2-N's checks.** NeutralRateCheck (new): the estimate alone (at NEUTRAL_RATE the fixed rule to the bit over 6,025 cases; the
moves, the band, the stops, the bounds; the month's dial `ruledDial()`'s; the path's cache keyed); the bare economy (its neutral
2.4% real: on the estimate the last decade's core 1.9997%, the estimate 4.3758%; on the fixed neutral 4.7501%, the closed form
4.80%; past the ceiling stopped there); the floor (83 months at the floor against 97 for a bank that learned there); the save.
Red by mutation: the fixed neutral (`reviseNeutral()` a no-op) fails 13 lines; no freeze at the stops fails 5.
Restated to the real law: RateRuleCheck 1 and 3's bare rules prove the smoothing against a rule that holds still, so their
neutral is put back at NEUTRAL_RATE after each rule's month (`heldNeutral()`: 12 lines read the moving estimate's rule against the
fixed one's closed form); 4's town snapshot carries the town's estimate, and the bare manager's month gives the town's estimate
to the bit too.
CentralBankCheck 21 (how strict): its very loose tally read the rule's aim before the month and Standard's rate (`holdingRate()`)
after it, and the month now revises the neutral, so the two parted by that revision: 95 of 325 months under the target to the bit
(laptop, 0.9.260). The law is the same rule at one reading and one neutral, so `LooseMonths.take()` takes Standard's rate read
before the month beside the aim; under the target very loose's answered miss is Standard's by construction (`answeredMiss()`).
CurrencyCheck (the restored-rule fixture, a year of 45%): "the autopilot sets the rule's rate" read the rule after the month, by
when the month had moved the neutral 0.43/120: the rule 0.03 + 1.5 x 0.43 = 67.50% set, 67.75% read after (box, 0.9.266). Restated
as the same law read when the autopilot read it, before the month; its second line, `ruledDial()` before the month, was green.

## 5. ASH2-N: the rule's own neutral (★)

**The finding, restated on 0.9.255.** The brief's figures are main 0.9.224's replays (before ASH2's smoothing and core): 4.28%
outside the floor's months at a 2.10% real rate, the rule's neutral 1% real. Main 0.9.255's baseline (`docs/ensemble/0.9.255.md`)
still has AUTO2's A1 at 2.68% [2.11% to 4.53%], the dial averaging 5.43% and at 0% in 0.95% of months: the floor's spells are now
rare, so the bias shows in A1 itself.

**The reality.** Taylor's 1993 rule took a 2% real rate; no central bank holds its neutral fixed. The FOMC revises its longer-run
rate at every Summary of Economic Projections (its median 4.25% in January 2012, 2.5% by 2019: 1.75 points in seven years), and
the New York Fed re-estimates Holston, Laubach and Williams' r* each quarter. A rule on a neutral under the economy's runs inflation
over target for good, and a bank that saw it would raise its estimate.

**What was built (`DebtManager`, the banner "the rule's own neutral").** ★ The evidence is the rule's own miss: the estimate is held
as the neutral nominal at the default target (`neutralEstimate`, opening at `NEUTRAL_RATE`, so the opening is the fixed rule to the
bit), and each month `ruleMonth()` sets the dial and then moves it `NEUTRAL_LEARNING` (1/120) of the miss the rule answered
(`answeredMiss()`: the core less its aim past the band, Standard's whole gap under a loose bank's aim). It is the integral term a
lasting miss asks for: at a steady state the miss is nothing, which is the rule settling on its aim whatever the economy's neutral.
A fixed neutral's steady miss is its error over (phi - 1), so the estimate closes on the true neutral with a time constant of
(phi - 1)/`NEUTRAL_LEARNING`, sixty months; at main's 2.3-point miss it moves 0.23 points a year, about the FOMC's pace above.
★ After the dial, so `ruledDial()` stays the month's own to the bit and the month's evidence moves next month's rule.
★ It holds still where the miss is not the neutral's: the rule's advice at or past a stop of the dial (the floor, the cap), a
mix's month (the currency's term in the dial: `extra != 0`), and every month the rule does not hold the dial (`ruleMonth()` is
not called). ★ Bounded, real, between `NEUTRAL_REAL_FLOOR` (0) and `NEUTRAL_REAL_CEILING` (4%, twice Taylor's 2% and twice the
replays' 2.1%: a bound, not a figure from the world). The static three-argument `ruleRate()` stays the fixed rule (CentralBankCheck's
oldRule() cases read it); a four-argument form takes the neutral; the instance forms, `advisedPolicyRate()`, `neutralRate()` and
a new `ruleRateAt()` (the Policy tab's preview, `PolicyPreview.ruleAt()`) read the estimate. ★ One neutral: the lean's yardstick
(`holdingPath()`), the home market's rate move (`HomeMarket`) and the Policy tab's words read it; `Bank.CARD_SPREAD` keeps the
constant (a calibration of the card rate at the old neutral, not the rule). The market's two path caches key on it. Saved
(`DataSave.policyNeutral`); a save from before opens it at `NEUTRAL_RATE`, also into a game already playing.

**What it costs, said plainly.** On target the rule has less room over the floor than a rule running inflation two points over:
in NeutralRateCheck's bare economy a fall in its neutral that the fixed rule (settled at 4.8%) rides out sends the on-target rule
to the floor, and the estimate falls a little on the way down (the misses under target before the floor). That is the target's
cost, not the estimate's; the freeze keeps the spell shorter than a bank that learned at the floor. The played economy's floor
share is the ensemble's to show (AUTO2's "share of months at 0%" and A3).

## For the manual

- The central bank carries the city's paper at amortised cost, as the Federal Reserve does: what it pays over face is not a loss the
  month it buys, but a premium earned off over the paper's life by the interest method; a discount is earned the same way. Its
  balance sheet shows the paper at face and the premium not yet amortised beside it; its income statement has a line for the month's
  amortisation; a sale or a call books its gain against what it carried the paper at.
- (ASH2-N) The rate rule's neutral rate is the city's own estimate, bounded and revised slowly as core inflation misses the
  target while the rule holds the dial. Labour or year-over-year inflation must corroborate the direction past its band;
  neither may oppose it. Disagreement or two neutral signals hold the estimate, as do the dial's stops. This two-signal guard
  is a game heuristic, not a full statistical estimate of the natural rate. The estimate and unemployment trend are saved.
