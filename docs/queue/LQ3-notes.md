# LQ3 — The fortune's other spending, a study

Builder: Codex (GPT-6.1-Sol), `batch/LQ3`. Initial measured main:
`415946a50`, 0.9.303, 2026-12-08. Completed study; no model change.

Read the contract, CLAUDE, LQ1's measurement/brief and LQ2's corrections.
The source comparison was delegated to `LQ3-source`, read-only, no JVMs.
It reports the wealth/meal/luxury formulas and national accounts unchanged
since 0.9.266, with material surrounding housing, family, industry and
health changes. The old 39–46% consumption and 1.9 times food-services
figures therefore require a new measurement, not reuse as current facts.

Initial `./batch-check.sh --fast` passes 0: compile 79 seconds,
maps unchanged, Stale 0 firm / 257 soft. Log:
`target/LQ3-fast-initial.txt`. All JVM starts are on the laptop, serial,
with the data paths set, memory read immediately before launch and owned
PIDs recorded in `target/LQ3-processes.txt`. Observations add no transfer,
change no assertion and keep the original player's audited months. The
private harness copy confines its scratch round trips to slot 10.

★ Measure the positive-cell spending base separately from wider net
worth. `totalNetWorth()` is savings less revolving debt, despite its name;
LQ2's old probe was also a partial spending base, not aggregate net worth.
The new observation hook records the wealth term in `Household.plan`
before that month's settlement and records the household weights then.

★ Prototype replacement as explicit counterparty books outside the game,
with switches for local services, meals, travel and no replacement. Do
not describe a fixed-path accounting experiment as a played equilibrium
or its preserved first-round household debit as a long-run wealth bound.
The eventual implementation must prove both on its own played cities.

## For the manual

This batch changes no game behavior or screen. The study describes
what later drain/share batches would change; the manual is not LQ3's.

## Measurement refinement

The first observation-only seed-0 pilot was stopped at m1274, by its
owned PID 10880 only, to add transaction-time paid attribution, the
native meal-quote counterfactual and booked public-service components.
Its retained file is `target/LQ3-seed0.csv`; it is not described as a
completed check. The then-current seed-0 measurement is PID 27596, after
guarded javac PID 18740; starts were 33.52% and 33.47% committed.
At m1230 all 1229 overlapping months and every original output column
are byte-identical to the earlier observation-only pilot. The quote
restores savings and mealWant exactly in finally; it changes no game
state or native law. Each final row also retains both native money
audit residuals and relative errors for the report to check against
the model's CENT and the unchanged 1e-7 relative law.

★ The literature's MPC is a response to a change in wealth, not a fixed
share of the consumption level caused by wealth. The .4 split is a
scenario, not an empirical allocation estimate. The study separately
shows the existing additional .5 meal term; it never cuts the combined
1.5 term by forgetting that channel.

★ A gross public-service reclassification is reported only as a
sensitivity. BEA excludes direct government-owned-facility provision;
moving every public health/school/transit bill to C would not make a
valid BEA PCE measure. The private prototype names both C and G changes
at unchanged GDP, and never adds household fees to gross cost twice.

## Accounting review and final measurement launch

The bounded helper review accepts the counterparty/GDP equations and
the separation of debit matching from long-run wealth. It asks for
three clarifications, all made: the meals result is limited to the
observed .5→1.1 quote/price/state; the generous nominal-seat turnover
bound may admit an old unserved queue and is not all caused by the dial;
and its GDP arm also assumes no extra imported food or pantry depletion.
The prototype now processes zero/negative-GDP monthly observations too,
asserts finite/complete input coverage and limits no drain verdict to
selected profitable months. Native GDP accounting is checked separately.

The 3GB complete-instrumentation pilot, PID 27596, is stopped by that
owned PID only at m2010. Around 6.8m people, its progress had slowed to
roughly three months a minute, with about 3.55GB working set; heap
pressure is an inference, not a measured GC diagnosis. Its intact data
is `target/fortune-spending/seed0-pilot3g.csv`. All 1273 overlapping months
and 44,555 original fields agree exactly with the earlier pilot.

★ Allow an 8GB heap for the final serial laptop measurements, retaining
the under-80% start guard and all economic inputs. Javac PID 26684 starts
at 37.58% committed. One launch (PID 21312) exits 1 before game execution:
the GCLocker retry option requires UnlockDiagnosticVMOptions first.
The helper diagnoses that startup log; the options are corrected to the
repository convention, with no model or check change. Final seed 0
starts as PID 11056 at 37.88%, followed serially by seed 1 and Rotterdam
in the same foreground-owned controller. The first 200 overlapping
months and all columns match the 3GB pilot exactly.

The final wrapper writes model-constants.json from actual model fields:
MoneyAudit.CENT=.0002588346384297842 at this founding price level,
WEALTH_SPENT_A_MONTH=.0033, the existing meal wealth share .5,
surplus shares .5/.25 and the one-third meal appetite limit. The report
uses that native CENT and unchanged 1e-7 relative tolerance, rather than
assuming one nominal cent has the same units in every founding.

## The calibration call

The second bounded helper review recommends deferring unconditional .4
activation, preserving the existing meal term and adding a sector-scale
acceptance law. Those changes are made. The .4 fixed-books calculation
releases .6 of paid wealth-attributed counter bills; it is not a forecast
of sales after changing a capacity-constrained desired share. Its inverse
is only a year-specific diagnostic at native GDP. Years without a paid
wealth term are explicitly undefined, not divided by a tiny invented
denominator. LQ6 owes PCB1's product boundary, externally justified scale
tolerances/windows and candidate-GDP comparisons as well as its original
money/save/wealth obligations. Its destination envelope and the separate
.5 meal term are stated as executable conservation equations. The helper
ran no JVM and changed no file; the builder reviewed and made each edit.

## Runtime diagnosis, correcting the heap inference

The 8GB run slows in the same m2001–2013 span. The helper traces
LongPlaytest.layoutMonth/layoutWindowStarts: with the recorded
playtest.months=4000, snapshots compare every district's layout through
thirteen months at each quarter and the end. The exact watches here are
m1001–1013, m2001–2013, m3001–3013 and m3988–4000. A save/roundTrip does
not advance a side city or replace the primary reference. At 11:50 the
CSV is m2009; by 11:51:37 it is m2041, and by 11:55:13 m2412. That recovery
supports the finite layout-watch explanation, not indefinite native-path
degradation. The earlier 3GB heap-pressure inference was unconfirmed;
restarting was unnecessary to clear this work. The final run stays
unchanged and retains every watch. The helper starts no JVM, changes no
source and ends its bounded diagnosis. Later 2400-month runs retain their
own target-dependent watch windows too.

The final 8GB run and the intact 3GB pilot agree on all 2009 overlapping
months and 100,450 fields. The comparison is exact text, not a relaxed
numeric tolerance. The earlier observation-only pilot separately agrees
on the original fields before the pure meal quote was added.

## Procurement source check

The final helper checks the imported-good boundary and all native output
declarations. LuxuryRetail.getLanded is the GoodsMarket import quote:
foreign goods and world-facing freight converted at the exchange rate.
Domestic rail, port handling/dues and import VAT are separately billed.
No native sector, default recipe or reserve offers wholesale LUXURIES;
the counter's LUXURY_TRADE is a distinct service, and Manufacturing's
MA3 books do not change its steel/machinery/wire outputs. The source
therefore supports the frozen inventory-neutral procurement arm. The
report retains its quote-ratio range and the number of clipped ratios.
The D−foreign-cost residue is renamed and described before domestic
costs/payroll/taxes; it is not net profit or a measured same-month customs
flow. Domestic logistics, their induced imports/taxes and later prices
remain fixed/unmodelled. No numerical domestic haircut is invented.

★ Show the output-reallocation option as well as net-new domestic/imported
consumption. At fixed GDP, moving the target gap from NX (or I/G) to C
changes its composition, not its size. The report's NX residual is labelled
an unfunded accounting sensitivity; household financing, usable output
and forgone foreign receipts/capacity/public services are PCB1's costs to
measure. The large fully domestic addition holds other final demand
fixed; it must not be misread as an unconditional need to double GDP.

★ Add a same-external-payment control, not only a matched household debit.
The opt-in neutral arm sends D×q abroad and D×(1−q) to zero-new-import
local services; its household and world cash changes, C change and GDP
change are all zero. The report prices that travel against BEA's gross
resident travel and retains the 75/25 arm's world cash change. Matching
the household's first debit alone can retain more money in the city;
that is not a household wealth proof. Real service-input imports could
reduce the travel required, but cannot be assumed before LQ4 costs them.
Its executable laws separately require zero retained household cash,
zero world cash change and unchanged C/GDP amounts. All four hold on
the first 3988 complete seed-0 monthly observations; the final report
will apply them to every retained city/month as well as the generic books.

## Matching the earlier study's method

The helper verifies identical annual conventions: sum twelve monthly
flows, average stocks, divide by that year's GDP, then median the yearly
ratios. LQ1's main seed-0 headline uses m240–3996 (314 years), however;
its prototypes and LQ3's common three-city window use m240–2400 (181).
The report therefore adds the full earlier seed-0 window as a fifth
comparison, alongside m2400–3996 (134 years). No window difference is
silently attributed to a shipped batch. The year ending2400 overlaps.
Both probes compare live counter/meal bills with published GDP after
the retail statement strike; it is the same booking seam, not a claim
of transaction-perfect C-component alignment. The new plan-time wealth
observation, paid pro-rata convention and corrected partial-lockout gate
also differ from the old closing-stock/wanted-gated readings; they are
not used to claim that the model's consumption formulas changed.

## Booked consumption and the completed first case

The bounded source helper certifies the no-reform condition, rather than
inferring it from silence in the suppressed narration. Denomination's
threshold only makes a player action eligible. The original fresh-game
LongPlaytest player, SimulationEngine and GovernmentPlayer never call
Game.reformCurrency or its test bypass; roundTrip retains the original
primary game and does not advance it. On this pinned main/player all
primary observations therefore retain the original currency unit.
The live household counter bill enters the following month's household-
sales statement. The report can reconstruct that booked C component from
the preceding observed bill. It must not subtract SectorBooks.revenue(),
which can include scrap receipts. Every full annual block has its needed
preceding observation. The archive runner and report are pinned to
415946a50; a later main/player needs renewed source proofs or direct
statement observation, not an unexamined pin edit.

Seed 0, PID 11056, completes naturally at m4000, exit 0: 3,999 observed
months and 332 full years. The single-case report validates all native
money/GDP laws and observation receipts. Its three windows reproduce the
design-target miss: C/GDP 34.622223%, 37.523907% and 35.909732%; the
finding's expected exit is 1. On the common window, other booked C is
25.689% of GDP against 59.822% required with an unchanged booked
counter and fixed GDP. The report retains the exact figures rather than
subtracting separately computed medians.

All seven opt-in prototypes pass their counterparty/GDP laws on those
3,999 months. The require-drain comparison returns the expected 1 for
cut-only (3,761 months from m240 onward retain cash) and meals (2,430); the
baseline/local/travel/mixed/neutral controls return 0. The neutral arm
also passes its distinct unchanged-household/world/C/GDP assertions.
Receipts: target/LQ3-seed0-report, target/LQ3-seed0-prototypes.txt. These
early receipts are not presented as the final three-city result.
Seed 1 starts next as owned PID 10516 at 37.4088409443872% committed;
the controller waits for its exit before starting Rotterdam.

The next bounded helper review confirms the reconstruction and all side-
book signs. It identifies a timing definition to make explicit: current
paid shocks/quotes are recognized simultaneously in these one-period
sensitivities, while native counter C books the previous payment. Both
the note and generated table caption now say that scenario annual ratios
are illustrative, not booking-aligned replacements or a native replay.
The other-booked-C reconstruction remains phase-exact and separate.
The paid .4/inverse and total-meal columns are live-paid scale diagnostics.
The report also refuses a nonpositive scenario annual GDP denominator
rather than publishing an invalid ratio. The helper runs no JVM, changes
no files and ends; the builder makes and reviews the edits.

The generated report now shows total meals at the generous bound, not
only extra receipts and retained cash. Its annual scenario denominator
guard passes on the complete seed-0 case. It also retains the annual
observation counts and maximum native monthly audit diagnostics in
summary.json. The same-window historical comparison is explicit:
LQ1 seed 0 counter/meals/C = 18.4/7.8/42.8% GDP; current m240–3996 =
8.145/4.143/35.910%. No one intervening batch is assigned that change
without a causal experiment.

The report also exposes the cut-only cumulative cash control at m2400
for every city and at m3996 for seed 0. It divides the sum of released
monthly cash since m2 by native endpoint-year GDP, not by a candidate's
GDP and not by a median year. Seed 0 gives 1.824 and 1.111 years of that
native output respectively. This fixed-path extra cash is not a played
wealth trajectory; a falling stock/flow ratio does not reverse its
positive accumulated cash.

Seed 1, PID 10516, completes naturally at m2400, exit 0: 2,399 observed
months and 199 full years. The two-case report validates its native
money/GDP laws, paid attribution and meal quotes too. Common-window
C/counter/meals = 34.670/7.273/3.640% GDP; other booked C is 26.952%
against 60.370% required at fixed GDP and an unchanged booked counter.
Its generous meal bound reaches 7.223% GDP, 1.722 times the real
food-services mark. Rotterdam then starts serially as owned PID 20960
at 37.8942740470856% committed. No JVM overlaps another study run.

The report gives the question's other-consumption target both with the
existing counter and after a matched .4 paid reclassification at fixed
native C/Y. The latter uses previous-month paid wealth attribution for
both component changes, preserving the statement phase and annual gap.
It is labelled a component sensitivity, not an activated spending-share
forecast or a service/travel production result. This avoids deriving a
new target by arithmetic on separately displayed medians.

## Final measurement and finding

All three serial measurements complete naturally, exit 0. Rotterdam's
PID 20960 reaches m2400; the controller ends with no owned JVM running.
The final report retains 8,797 monthly observations and 730 complete
annual observations (332/199/199), with 181 common-window annual ratios
per city, 134 old-city ratios and the earlier 314-year full window.
The native monthly money laws, GDP identity, finite/contiguous coverage,
paid receipt attribution, actual-price meal quote and all seven arms'
counterparty/GDP laws pass. Worst native relative errors are
1.48624e-13 (pool) and 2.67059e-13 (household), using the original CENT
and 1e-7 law unchanged. Procurement quote ratios span .405054–.8,
.422188–.8 and .447381–.8; no observation needs the ratio cap.

The fixture is the pinned original player: seed 0 to m4000 and seed 1/
Rotterdam to m2400, founded=today, with the exact data/class/source hashes
in docs/studies/fortune-spending/out/provenance.json. Annual data and the
complete summary/tables are versioned there. Monthly CSVs and native logs
remain target/fortune-spending; final receipts are target/LQ3-report-final.txt,
target/LQ3-finding-final.txt and target/LQ3-prototypes-final.txt.

The finding is deliberately red (expected exit 1): common C/GDP is
34.622223%, 34.669925% and 28.582741%, with gaps 32.977777, 32.930075 and
39.017259 percentage points to 67.6%. Its other premise is refuted on
every window: counter/GDP is below BEA's 9.528441%, and common meals
are .958257/.867930/.695373 times food services, not the old 1.9.
It prints those comparisons explicitly. This is a design finding,
not a new failed game law or a known-reds waiver.

The require-drain controls return the expected exit 1 for cut-only
(8,083 months from m240 onward retain cash) and meals (5,484). Baseline,
local, travel, mixed and neutral return 0. Each checks all 8,797 monthly
counterparty/GDP books, including months without positive GDP; report
ratios require positive annual GDP. Neutral also preserves household
cash, world cash, C and GDP separately. The component .4 reclassification
is phase-aligned; producer/travel scenarios retain their explicit
simultaneous current-quote convention. None is a native changed-city
playthrough or a proof that its later wealth path is bounded.

The five ★ recommendations and quantified alternatives are in section 6
of the study. PCB1, LQ4, LQ5 and LQ6 are proposed in that order, with
parts, size and caused acceptance checks. No queued implementation is
built, no call waits on Jerus, and PW8's future household power bill is
explicitly named as a reason for the implementation to rebaseline.

## Final repository checks

`./batch-check.sh --fast` exits 0, owned root PID 29208, started at
37.9853765568662% committed. `./batch-check.sh --pick` follows only after
that process exits and also exits 0, root PID 17784, started at
43.3919284826591%. Both use the required C:/ earth/world data paths.
Logs: target/LQ3-fast-final.txt and .stderr; target/LQ3-pick-check-final.txt
and .stderr. The committed-range pick is NONE of 316; its review line is
"not needed - no money, saves or threading in the diff". There is no
production source/resource change, so no default game trace change,
ensemble, 80, stranger's review or ALL dry run is owed. These observations
do not claim a complete LongPlaytest harness verdict.

The ship sections pass tools/known-reds.sh, with no known-reds row. Each
proposed ID passes tools/batch-id.sh and is absent from main's queue.
The publication preview places PCB1, LQ4, LQ5 and LQ6 in that order at
the end of the queued rows before ### UI. UTF-8/LF and git diff --check
pass; the diff contains only this study, its index/write-up and batch
records. QUEUE, VERSION, changelog, gate records and model files are not
edited. Origin/main remains the measured 415946a50 on the final fetch.
The provisional marker is retained for the orchestrator's handoff.

The final bounded numeric/source helper finds no material error in the
tables, component formulas, quoted costs or five recommendations. It
confirms that the generated body matches tables.md, the phase-aligned
and live-payment diagnostics remain distinct, and the domestic-gap
formula is correct. Its compact-log review reports fast compile OK
(4 seconds), pick compile OK (3 seconds), NONE of 316 over 23 working-tree
files, maps regenerated without a diff, and Stale 0 firm / 257 soft.
Both stderr files are empty. The helper starts no JVM, changes no file
and ends its final turn. All measurement/check controllers and helpers
have exited before the provisional handoff.

The orchestrator's GO READY (2026-12-08, mail
20261208-141733-611-orchestrator-db9a) confirms that no review, 80 or dry
run is owed. The fresh fetch still has main at 415946a50, already an
ancestor of this branch, so no merge is needed. LQ3-K stays pending for
Jerus to review and move; PCB1, LQ4, LQ5 and LQ6 remain the queued rows
as written. The readiness marker is dropped last in its own commit.
