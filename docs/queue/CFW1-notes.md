# CFW1 — Care fee waiver

## Reproduction

Main 15c8d0293 (0.9.359), HealthCheck on the box. MED2 §7 excluded
OFF_EI and UNHOUSED from the rich city's full-payment claim in sections
14 and 15. The exclusion alone no longer gives a reliable test. At months
67 and 68 the town had 0.039838 and 0.012148 OFF_EI households with
16.1757 and 16.1295 to spend against baskets of 0.009750 and 0.009757.
Both paid in full. Nobody had lost their home.

I took section 15's month 67 save twice, left a third of claims on EI,
exhausted a third and put the last third out of housing. Draining only
the unemployed left the two groups with 0.01823 and 0.01921 as stocks
followed people into those cells. So both twins use section 13's drain
before month 68, including the closed card lender. The premium is zero,
fees at the founding scale. Both run the unmodified month.

| Month 68 | Households | Spendable | Basket | Bill skipped | Paid |
|---|---:|---:|---:|---:|---:|
| On EI | 1.693130 | 0.0002018372 | 0.0097572081 | 0.0005500017 | 0% |
| EI run out | 1.705278 | 0.0002151663 | 0.0097572081 | 0.0005500017 | 0% |
| Lost their home | 10.641217 | 0.0001169831 | 0.0097572081 | 0.0008061728 | 0% |

Both priced out 573.446590 places and collected 1.906618915 of
2.527565241. Both claims for full access in the second twin failed.
Household.affordCare adds the bill already charged back to spending
power, sets food aside first and caps access at what the balance buys.
The two eligible groups had nothing left. The on-EI group gives the
same shortfall outside the test of eligibility.

★ Offer an on/off waiver for exactly the two groups in MED2. Leave it
off at founding and on older saves. A mayor who set the fees to finance
care keeps that budget until choosing to cover them. Even in the same
status a household may have savings, as the first run shows. The waiver
covers the whole treatment fee for those groups regardless of savings.

## The bill

★ The city already pays payroll and upkeep in full. The waiver reduces
what it recovers from patients. There is no second expense or transfer
to a household. The check values every place treated at its fee and
requires that amount to equal patient receipts plus the city's share.
When somebody previously went without treatment, the city uses capacity
it already paid for. Patient receipts need not fall.

* At settlement an eligible household with cover faces a zero fee in
  affordCare. At the clinics Game counts eligible heads using the same
  needs, dependants and census as access. Healthcare multiplies their
  share by the places offered by kind. Their places count as served.
  Only other patients pay. Staffing, mortality rules, premiums and
  funeral fees retain their existing rules.
* ★ The statement settles last month's service, even if the switch has
  since changed. HouseholdAccounts separates the treatment part from
  the funeral levy. In the mixed out-of-work row only the households
  still on EI can owe the treatment part of a covered bill. The same
  split goes to housing budgets, cash settlement and load-time planning.
  If that part goes unpaid it belongs entirely to the city. The other
  charges still follow people and their existing seller shares.
* ★ One setting at the tail of TaxPolicy's array travels through
  DataSave.taxPolicyState and Game's existing write and restore calls.
  Older arrays read off even over a moved policy. DataSave.healthcare
  also carries the month's eligible places by kind and the scale used
  for a waiver, so the bill survives a switch, a new price and a load.
  The old 19-value bill reads as entirely patient-paid with no recorded
  waiver estimate until a new month runs. Predecessor lengths still
  load. Format and floor stay at 69.
* ★ Policy > Transfers > Health shows the cost at current fees even
  before choosing On. The info button explains eligibility. The setting
  has its own Apply. The monthly figure comes through PolicyPreview
  from the service's eligible places. Fee, premium, break-even and
  combined budget previews allow for the waiver at full service, as
  the other fee comparisons do. No change to shared UI helpers.

## Checks

* **HealthCheck** passed. The final twins keep the insured wage and set
  the benefit rate to a third in both towns, giving the same small
  positive benefit as the initial reproduction. At the normal rate the
  insured could pay, so they would not detect a waiver extended to
  everybody out of work. Sections 14 and 15 retain the previous laws
  with the waiver off, including their tolerances.

  | Month 68 | Off | On |
  |---|---:|---:|
  | Priced out | 573.44658995 | 554.00718414 |
  | EI exhausted and lost-home access | 0% | 100% |
  | Insured control access | 0% | 0% |
  | Patient treatment receipts | 1.9066189148 | 1.9066189148 |
  | City-paid fees | 0 | 0.0101090868 |
  | Audit residual | −6.1391e−12 | −6.3665e−12 |

  The quote equalled the city's payment. Free treatment gave a zero
  estimate. Twice the fee doubled the waiver, including in the staged
  budget. A hundredfold currency reform scaled the bill with it.
  In the separate solvent twin the saved city share was 0.0226. A new
  fee left 5.6435 of prior receipts intact by kind. This check uses the
  loaded service at the city's price level. A bare service at founding
  prices had valued 1.9066 of the poor twin's receipts at 1.7632.

  After repeal in month 69 the statement charged 6.1120 including
  funerals, with zero new waiver. Hires initially emptied the eligible
  cells by billing. The check splits the claims again and requires all
  three groups present. Each group's charge and their total match to
  1e−12. The check takes household sizes at opening because housing
  updates dependants after settlement. Using closing sizes missed all
  three charges even though the row and audit balanced.
* **One-site mutations** at HouseholdBalance's covered decision, each
  restored before the next. Replacing careWaiver with false left both
  eligible groups at zero access with the switch on. Replacing it with
  true served both with the switch off. Each run failed six assertions
  (exit 4). The unmutated check passed on the box and laptop.
* **SaveFileCheck** passed, including the policy inventory, the bill
  quote, both settlements and LoadConservation. The extra dial first
  advanced the shared fixture by a month. The subsequent currency reform
  quote then differed on the bank fill alone, 0.0689936635301649 loaded
  versus 0.06899366353016488 live. An extra month with the waiver off
  produced the identical discrepancy. The waiver replay now uses the
  existing reloaded fee city so every original fixture keeps its month.
  No comparison changed. A later laptop run timed out at 7,200 seconds
  during bank checks with the box unreachable. The retry passed in
  5,571 seconds, including all 23 waiver lines. The box run had passed
  before the final change to retain the completed scale.
* **PolicyPagesCheck** passed 1,552 assertions, including the estimate,
  selecting before Apply and applying both settings in a young and a
  large city. **PolicyOpenCheck, PolicyPreviewCheck, ReadPathCheck,
  HouseholdCheck** and **--fast** passed. Stale had zero firm findings.
  Maps regenerated, date-only churn outside the touched maps omitted.
* **LongPlaytest** passed on the laptop on main 6ed91a2b4 and CFW1
  fe9021ab3. The separate MoneyCheck name is retired (exit 2), folded
  into LongPlaytest.MoneyFixtures, which passed. Every month audited,
  every reload matched, month 2405 population 2,897,129. With
  `-Dplaytest.trace=target/CFW1-main` and `-Dplaytest.trace=target/CFW1-final`,
  cmp matched each raw CSV, 9,873,066 bytes per set. In bank, bonds,
  borrow, build, house, labour, month, pop order both concatenations hash
  to SHA-256 `ff78d50163600ef5125ec62cce11d99c73cebdb22dc4c7646a8a89ee002a6252`.
  Through main 4184dde10 only documents changed on main. The later
  48f1efc60 billing fix uses the saved fee scale only for a waived
  service. Off still multiplies the nonnegative served count by the
  current fee. Later review edits affect wording, the display of
  the estimate and tests only.
  No default trace change or ensemble. The box outage put further
  laptop playtests on hold.

## REV-CFW1 round 1

The review of 4fa045cd4 found one uncovered money path and three
points on the Policy page. The settlement code stood unchanged.

* **P2, unpaid fees.** HealthCheck §16 gives the solvent town lamps in
  month 68 so the next bill includes a Retail sale. After loading,
  before month 69, the check drains the households and closes the card
  lender. Deposits and shares alone still left the insured able to pay.
  Removing city paper and bonds too and setting EI to a third of its
  rate leaves part of their bill unpaid. As in §13 the only increase
  in card borrowing is unpaid interest. Its fraction of interest due
  independently measures the fraction of treatment unpaid after owner
  arrears. This avoids assuming that the insured have no mortgage.

  The insured missed 0.000465816319452 of 0.000608512824936. The
  check subtracts Retail's losses on fuel from unpaid fees across
  all rows, excluding the insured's treatment from Retail's share.
  The city's loss matched 0.0501547833013 within 1e−12. The money
  audit balanced to the cent.

  Each one-site change below ran alone and was restored. All four
  now fail HealthCheck with exit 4.

  | Change | What failed |
  |---|---|
  | Use Game's ordinary split for the mixed row | The city lost 0.0501781362483. One failure even though the audit balanced. |
  | Bill all served places in Healthcare.feesFrom | Patient receipts rose to 1.9167280016. Both unchanged patient charges and exact city coverage failed. |
  | Count all paying heads in HouseholdAccounts' mixed row | The first run stayed green. The insured were charged 0.00507643047206. The statement total came from the clinics and the per-cell checks used the inflated row as their reference. A new sum across rows caught 5.6480 billed against 5.6435 in receipts. The audit alone still passed. |
  | Omit assignTreatment at settlement | All three per-cell charges failed. |

* **P3, wording.** ★ Use **Care fees** beside **Care fee waiver**.
  That keeps the existing waiver name and distinguishes the charges
  from funeral fees. The fee card, funding key, policy dates, decision
  log and waiver explanation use the same term.
* **P3, staging Off.** ★ Show **Current monthly cost** until Apply.
  The full-service quote comes from PolicyPreview and can exceed the
  actual saving if some patients would otherwise go without care.
  PolicyPagesCheck checks the amount and the live setting before Apply
  in both cities.
* **P3, savings.** The info button says “whatever their savings”.
  Eligibility depends on unemployment and EI status alone.

After restoring the mutations, HealthCheck passed all 332 assertions.
PolicyPagesCheck passed 1,554 with no renderer faults. PolicyOpenCheck
passed 75. The final --fast regenerated the maps with zero firm Stale
findings. These runs were on the laptop, one at a time.

## REV-CFW1 round 2

Passed at 04893ebd7. Changed “patient fees” to “care fees” in the
Treasury share explanation. HealthCheck §16 now compares treatment
per paying head for the insured with the unskilled working row. It
uses opening counts and last month's payment shares, excluding those
already counted at a family's table. Restoring the old numerator and
denominator together in HouseholdAccounts made only the new assertion
fail, 0.0138 against 0.0017. The rows still totalled 5.6435 and the
audit balanced. Restored, both paid 0.0017 per head. HealthCheck,
PolicyPagesCheck and --fast passed.

## First ALL dry run and mends

The box stopped on 39 new lines for b0c1bd2f9 on main 382f13793
(0.9.360). The kept log is
`/home/jerus/cbs/runs/cbs-gate-CFW1-zm3bVz6z/ship.log`, copied to
`C:/Users/Jerus/AppData/Local/Temp/cbs-gate-CFW1-zm3bVz6z`.
I restored the provisional marker and merged that main at 0674bc436.

* **DenominationCheck.** Reproduced all three new field failures
  before the fix. Changing the unit by a factor of 0.01 had left
  treatment billed to the insured at 113.5625 and their unpaid part
  at 113.625. HouseholdBalance now converts both amounts, to 1.135625
  and 1.13625 in this trial. The number of payers is a count.
  ReformFields now requires it to stay fixed, including the −1 value
  when the waiver does not apply. Of 9,771 values checked, only the
  original 16 known failures remain. No tolerance changed.
* **ScaleCheck.** The copier refused 23 slots where it expected 19.
  The added fixture also failed there before the mend. The length
  guard now requires the four additional slots. Multiplying the
  population preserves the waiver's fee multiplier or its off value
  at slot 19, and multiplies all three eligible counts at 20–22.
  With the fee at 2.25 times the founding rate, each service has
  eight patients, two covered. In the fourfold copy the waived fees
  and all three kinds' receipts quadrupled. Multiplying the rate or
  leaving the eligible counts fixed, one change at a time, each
  failed exactly those four assertions (exit 4).
* **BuildingStackCheck and ParkingCheck.** Both called that same
  copier. The slot mismatch was ours. After the fix ScaleCheck,
  BuildingStackCheck and HealthCheck passed on the box. ParkingCheck
  passed all 462 assertions on main 382f13793 and the mended branch,
  including §21's fourfold copy, five pools and 106 lease cohorts.
* **ReplayCheck.** The box ran this with ParkingCheck on a detached
  382f13793 and on the branch. Both passed the worker assertion and
  all 383 checks. The dry run missed only the failed-job assertion
  in §5d. ReplayMoveProbe submits a deliberately broken node, waits
  for the worker and tests both the FX failure record and the request
  count after repainting. The test did not time out. The log does
  not distinguish a superseded request from a change at cleanup.
  Neither this synthetic job nor MapView's adoption path reads the
  policy. CFW1 changes neither. The same intermittent worker failure
  predates CFW1 (MA2-notes, lines 2897–2914).

  The same 26 JavaFX Modena warnings appeared on **both green
  controls** and the stopped run. Sixteen concerned Paint and ten
  Color. AllChecks extracts the exceptions only when the harness
  fails. The ship file names the failed assertion and each of the
  nine distinct CSS rules against FS3, ReplayCheck's assigned sweep
  in the by-harness study, now parked in parked-2026-12-11.md.
  Rejudging a copy of the original log left only the eleven lines
  from the four harnesses above. No replay code or check changed.

## Helpers

* Orientation found the trace files, compared the raw bytes and confirmed the final check results.
* Ledger traced both sides of the lagged bill, including the mixed row and unpaid sellers.
* Premise diagnosed the empty and funded cells and the opening versus closing household sizes.
* Save located the inventory and traced the extra-month reform quote with its off control.
* Gemini 1218-183059-2203062 added the doubled fee and currency tests in HealthCheck. Reviewed and accepted unchanged, green.
* Unpaid traced the split between the city and Retail, the sources of credit and the mutation results.
* Gemini 1219-031244-2304482 made the Policy wording, quote and staging check edits for review. Reviewed and accepted, green.
* Perhead traced the billing census and confirmed the two-site mutation.
* Denom checked the reform and copier failures and the two scale mutations. Replay compared the box runs and traced the worker test.

## For the manual

In **Policy > Transfers > Health**, select **On** under **Care fee
waiver** and apply it. The city covers care fees for unemployed
households without EI, including those who have lost their home,
whatever their savings. The monthly estimate uses current fees and
available care. Select **Off** to see the current cost before applying
the change. Clinics still need staff and space. Funeral fees stay the
same. Turning the waiver off leaves the previous month's bill unchanged.
