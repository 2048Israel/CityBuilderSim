# TXS2 — Policy > Taxes

Jerus approved desk-chat’s second drawing on 14 December. This is the display
part of [TXS2](TXS2.md). The All three fix shipped with WGB1 in 0.9.340.

## What I found on main

I used `PolicyPagesCheck.found(MONTHS)` in a scratch city on `da2501283`.
It asks for month 14, then plays until the price index has a rate or the
fixture reaches month 60. Both sets of pictures are 1 November 1903, month
47, with 1,176 people. I used the same city, window sizes, panel and Profit
button on both runs. No player save was opened.

* The four city sliders check failed on main. The panel had **0 of 4**.
  Its one slider controlled farmland. Opening Profit added one city slider
  in the dock. You had to open another row to set an individual rate. The
  breadcrumb and title repeated Taxes, the tabs took two lines, and the
  refund button had two arrows. On TXS2 the same check counts **4 of 4**.
  Opening Profit draws six sliders in the dock, Everyone and five sectors.
  The bank follows Retail.
* At 960 × 540 the game's main pane needed 1384.8 × 578.4 logical pixels on
  this display. Centring it put the panel's left edge at −136 and the bottom
  at 559.2. The row checks alone passed because the rows fit their parent.
  The new check measures the sheet and the dock against the scene too.
* Last month's four taxes were $44.4k, 18.3% of annual GDP at that pace. The
  monthly budget balance was +$81.1k and payroll deductions were 15.00%.
  Profit brought in $12.6k, Sales $14.3k net, Wage $11.6k and Property
  $5,851. Four sectors received $3,165 in refunds, led by Restaurants
  (−$1,797) and Real Estate (−$1,072). Twenty sectors paid no profit tax.
  Those are the city's figures, independent of the examples in the drawing.
* I also repeated the original presses. Starting at 15.00% on all three,
  raising Sales to 15.75% and pressing + on All three gave Profit 15.25%,
  Sales 16.00% and Wage 15.25%, with three separate tray entries **on both
  builds**. WGB1 already fixed the fault. Its checks for both directions,
  keeping the gaps and stopping all three at either end still apply.

## Where things went

| On the old page | On this page |
| --- | --- |
| The title, five area buttons and the tax help | The breadcrumb gives the title. The five text tabs share one row with the information button. It explains the city rates, net revenue, shares and annual assessment. |
| THE TAKE, THE BUDGET and OFF A PAYSLIP | Four taxes last month with their share of GDP, monthly budget balance after spending, and payroll deductions. The information button reconciles the four with Revenue. Payroll deductions still list pension, EI and health premiums when set, or say there are none. |
| Each tax's revenue and percentage of the total | Beside its name, including negative shares and net sales tax. Property says the rate is annual. Its estimate gives the current monthly rate to four decimal places. |
| The sales refund warning | The Sales row gives the total and number of sectors in amber. Select the name for the largest refunds and the remaining count. By sector shows paid, refunded and net. Open Refunds for every signed amount, credit, tax due and comparison bar. The note explains why credits may exceed tax due. |
| Sectors paying no profit tax | Inside Profit below the list, including whether all reported no profit. The paid nothing line opens the individual zero payments and their controls. |
| The three rates together | All three comes first. Its two buttons step the rates. Selecting its name opens One rate for all three with the three readings, common slider, effect on each tax and effect on the budget. It says when the common slider starts at Profit. |
| The four city rates and Who pays | Each row has the Policy dial and an explicit By sector or By pay band button. The selected row stays highlighted. The dock has four tabs, Everyone, payments, refunds, net, counts, and the payers with their amounts, rates and bars. The bank shows the linked rate and explains the month's delay. |
| Tax bases, rates and estimates | Select a name or amount for the taxable profit, taxable sales, payroll or assessment, step and range, rate difference, information buttons, monthly effects, budget, deltas and bars. These follow the thumb. Profit and Retail retain the bank estimate. The notes cover losses, credits, payroll, property steps and exemptions, land prices, limits, behaviour and the approximation when sales rates change in different proportions. |
| Fuel duty, port dues, capital gains and farmland | One line opens the rates, litres and fuel receipts, cargo tonnes and port receipts or no cargo, and the taxable share of gains and default indication. Each of the three links still opens its full page. Farmland shows current relief, the dial, land value or no cultivation, assessed value, Agriculture's monthly tax, tax forgone, budget and the caveat about future farming. |
| Staged changes | The previous rate appears struck through above the new one. The tray names the taxes as on the rows. Individual changes, earlier entries, removal, budget comparison, Apply and Discard use the existing tray. |

## Decisions

* ★ Keep the individual rate visible. Select a name or amount for the
  estimate, use the labelled button for the breakdown. This keeps the
  navigation Jerus asked for in TXS1 and prevents a dial press from opening
  another page. Hairlines separate rows. No second header, tax icons or
  nested cards.
* ★ Use `Ladder.inline` with the same step, slider, reading, drag and release
  code as the other Policy controls. Only the layout changes. Its range
  moves to the details. The tick is zero on the individual difference scale
  and follows the staged city rate. Reset stages zero through the usual
  lever. With no difference there is nothing to reset. The bank has no
  independent lever. I kept the tax and payer keys and the existing calls
  to propose, stage, unstage and apply. The staged entries survive folding
  the list, switching tax, closing the dock and going Wide.
* ★ Use one line in the 560 panel. In the 392 dock the name, amount and
  comparison bar go above the dial so the whole name and Reset have room.
  Refund and zero rows stay grouped until opened. Their controls and the
  farmland lever remain registered while folded.
* ★ On the original base I added `Frame.fitWindowWhileShown` to size the
  panel, dock, surrounding controls and pointer coordinates together.
  WRD1-A1 has since supplied a common fit for every city page. I removed
  the local fit on merging it. See After review. The final branch leaves
  Frame, Pieces and the game's stage minimum unchanged.

## Checks before review

* On `da2501283`, the scratch control and pictures above were taken before
  the redraw. The first review used source `335d30de9`, with generated maps at
  `eede23649`. The scratch control is in `target/mainPics.txt`, with
  readings in `target/before.txt` and `target/after.txt`.
* `./batch-check.sh --fast` passed. Maps regenerated. Stale reported zero
  firm findings and 262 soft. The separate `PolicyCheck PolicyOpenCheck`
  run passed both on the box in 6 seconds.
* `./batch-check.sh --pick` on the box returned 3, known red only. The
  pick named 35 of 324. The runner matched 38 with its name filters and
  took 1,349 seconds. No new reds. Standard soft timing applied, including
  the time-only KeptTimingCheck skip and MapCheck's timing exclusions.
  Logs are in `target/final-pick.txt` and `target/pick-suite.txt`.
* PolicyPagesCheck passed 1,459 assertions in 346.4 seconds, including 234
  on Taxes, 184 on docking and 51 on the tray. PolicyPreviewCheck passed
  279 in 28.3 seconds. I replaced the old icon, card and refund banner
  expectations with checks of the drawn controls, their readings and
  placement. The same towns, rates, ceilings and accounting identities
  apply. The dock pass now reuses the last Sales drawing for the edge
  and breadcrumb checks and covers 960 × 540, 1536 × 864 and 1920 × 1080.
  The first run exposed a tick losing its unmanaged state on reuse and a
  selection mark surviving a change of row. The tick now goes through
  Kept.give and every row writes its selection on each draw.
* KeptCheck's tax redraws, held dials and pixel comparisons passed. A
  payer's dial now exists from the start. The insertion test opens the
  first payer's estimate ahead of the held dial across the same month.
  Opening All three inserts a new slider ahead of the held Property dial
  without an extra month. Schools still inserts a dial across a month.
  The sole failure was Services > Health > General care, 25 of 26 parts
  retained, Row after the top. All three diagnostic lines match WGB1's
  `docs/notes/gate.txt` lines 33–35. Main already names CKP1 in
  `docs/notes/known-reds.txt` line 68. The benchmark uses the same key for
  outbreak news and running costs. No new exception or queue row.
* I also staged Construction at 17.50% with its estimate, the Sales
  estimate and the tray open. The scene bounds check passed at both
  requested sizes plus 1170 × 700 and 1536 × 540. In that extra probe
  the generic overlap scan counted text outside the scroll viewport as
  overlapping the tray. The screenshot shows it clipped at the viewport,
  with the tray clear. MoneyBench.over compares full bounds. I left
  that check intact. Returning to the hub released the fit and reopening
  Taxes with the other taxes expanded fit again.
* The default simulation trace is unchanged by construction. No file
  the month runs changed. At first review the runtime diff was confined
  to ui/PolicyScreen, ui/Ladder and ui/Frame. There is no rule, persistence, data or format
  change. LongPlaytest passed in 376.8 seconds with every month audited
  and every reload matched. The pick does not produce paired trace hashes.
  I did not run an 80-city ensemble. The pick is smaller than ALL and no
  publisher code changed, so there is no dry run or kept gate directory.

## Review delta 1

REV-TXS2 reviewed `64946bee1`. I committed the new checks at `81941d5cd`,
the fixes at `234deb012` and the maps at `e28537658`. I used the same
month 47 city and changed the displayed proposals or the scratch sales
ledger without advancing the city.

* ★ **Staged rates (2).** Opening All three leaves the proposals alone.
  The readings, estimates and budget use the full staged policy at rest.
  Only moving the common slider previews one rate. The check compares
  each amount with PolicyPreview and checks the tray and Apply. At
  15.25%, 16.00% and 15.25% the estimates are $9,621, $15.3k and $11.8k.
  The reviewed page showed $14.6k for Sales. Dragging back through 15.00%
  now gives $9,463, $14.3k and $11.6k, including while held across a redraw.
* ★ **Changing groups (1).** The retained list remembers the last visible
  group and slider for each payer. If the payer changes groups with an
  estimate open or the thumb held, open the destination before drawing
  the rows. This keeps the same dial attached and still lets the player
  close the group. In one ledger change Retail moved into Refunds with
  its estimate open and another sector moved into paid nothing with the
  thumb held one step up. The original thumb staged 0.25 points on release.
* ★ **Bills and estimates (3, 4).** The bank shows last month's bill.
  Open it for next month's estimate at the current and proposed rates
  ($1,851 to $1,882 after one Profit step). The bank follows Retail in
  arrears. Wage receipts come from the accounts. The pay bands have
  payroll and rates, so their amounts and counts are labelled estimates
  at the rates shown. At 0% staged and again after Apply, last month's
  $11.6k stays visible beside zero bands with estimated tax. The count of
  sectors paying profit tax excludes the bank.
* ★ **What the rates and totals cover (5–7).** Each city rate is a base.
  Sector and band adjustments still apply within the limits. The sales
  note explains that the estimate scales net tax at a positive current
  rate. At a current 0% it uses taxable sales alone, even when the rate
  stays at zero. A booked supplier credit can still give a refund. The
  $44.4k covers four taxes. The page note gives the balance of the taxes
  and the total on Revenue from BudgetLines, including pension, EI,
  health premiums, fuel duty, port dues, capital gains and dividend tax.
* **Visible refunds (8).** PolicyBench reads the credit and tax due on
  the expanded rows. The private refund flag is gone. PolicyPagesCheck
  compares those amounts and the signed net with the ledger's getCredit,
  getPayable and getNet. Retail had a $5.0M credit, first with $0 due,
  then with $750k due and a net refund of $4.25M.

Before the fixes the scratch run failed 16 of 40 checks on the reviewed
page. Removing the credit and amount due while leaving the flag in place
failed 18. A separate mutation across all four classes forced a common
rate, closed an incoming group, misstated the subtotal and base and swapped
the two visible amounts. It failed 14. See `target/delta-red.txt`,
`target/delta-mut-red.txt` and `target/delta-classes-red.txt`. The fixed
page passed all 41 in `target/delta-fix2.txt`. Reintroducing faults across
the four classes, including dropping held controls and using live rates
for staged bands, failed 10 of 41 in `target/d1-negative.txt`. All
mutations stayed in scratch copies.

`--fast` passed with zero firm and 262 soft Stale findings.
PolicyPagesCheck, PolicyPreviewCheck, PolicyCheck and PolicyOpenCheck
passed together in 261 seconds. The box pick returned 3 in 1,060 seconds,
35 names matching 38 checks, 37 passed and only the same CKP1 failure on
Health > General care. No new reds. Four MapCheck timings were soft.
PolicyPagesCheck passed 276 Taxes assertions across both cities in its
310.4 second run. PolicyPreviewCheck passed in 17.9 seconds. KeptCheck
passed the Taxes redraw, hover, drag and reuse checks. See
`target/delta-policy-suite.txt` and `target/delta-pick-suite.txt`.
The fixes are still display only. No new city, simulated month or harness.

## Review delta 2

The eight cases above passed review on `fb242776b`. One more case of
different rates on the same page remained. Before release, only a band's
dial and open estimate followed the thumb. Its amount, bar and the number
of bands with tax still described the last proposal.

* ★ Keep the rows under the pointer while dragging. `Ladder.alsoTrack`
  lets the Wage list follow the same snapped value as the estimate. On a
  clock redraw it reads the held value again once all rows are present.
  `BandEstimates` uses wageTaxUnder with that offset on the staged policy
  for the amounts, both counts and the bars. This includes folded bands.
  Release still stages the change and regroups the rows. Apply still sets
  the rate. Last month's receipts stay on the books.
* The new PolicyPagesCheck case presses the actual Diploma slider and
  holds it across the existing growth month. I first tried No diploma.
  Its payroll fell to zero in month 48, so that case could not detect a
  stale positive amount after the redraw. Diploma has taxable pay on
  both sides and the check requires it. The test reads the row, count,
  dial and expanded estimate before release, after the clock turns,
  after another step, on release and after Apply. It also moves the
  thumb back with the estimate closed and restores the original rate.
* In the month 47 scratch city the reviewed page showed $3,710 and four
  bands with tax while Diploma read 0.00% and the estimate was $0. In
  month 48 it showed $14.7k and three bands. The correct counts were
  three and two. Seven of 25 checks failed in `target/d2-prior.txt`.
  Using the applied amounts even after staging failed nine in
  `target/d2-unapplied.txt`. Removing just the held value on redraw
  failed the month 48 amount and count in `target/d2-redraw.txt`.
  One step up was $246 at 0.25%. The final scratch run passed 27 of 27
  in `target/d2-final.txt`.
* In the full fixture, months 56 and 57, the same counts passed. One
  step up was $300 and restoring 15.25% showed $18.3k. The first run
  left the zero group open after the estimate moved there. The next
  visit closed it when trying to inspect all four bands
  (`target/d2-fold-red.log`). The new case now checks the open list
  and closes it before leaving. The existing four-band check stands.

The fix is `c3b7c2163`, the completed checks `c4e2a73b3` and the maps
`3220746f3`. The final fast check passed with zero firm and 262 soft
Stale findings. PolicyPagesCheck, PolicyPreviewCheck, PolicyCheck and
PolicyOpenCheck passed on the box in 266 seconds.

CUR1's ensemble interrupted the first pick. The script restarted it on
the laptop. SankeyCheck failed its exact pixel comparison on the synthetic
refund tag in section 5. The same pane, graphic ownership and signatures
passed. The fixture draws its own Scene without Policy or its window fit.
[KAN1](KAN1-notes.md) records the same failure on pristine main
`f643b8b1`. The underlying Windows raster difference is unresolved. The
strict check stands with no new exception. KeptCheck also matched the
existing CKP1 and UIW1 entries. See `target/d2-laptop`.

The same pick on the box returned 3 in 846 seconds. All 38 ran, including
20 display harnesses. SankeyCheck passed the exact comparison.
PolicyPagesCheck passed all 1,528 assertions, 303 on Taxes. One MapCheck
timing was soft. Only the known CKP1 General care failure remained.
See `target/d2-final-policy-suite.txt` and `target/d2-repick-suite.txt`.
No change to the simulation or save path. No extra city or month.

## After review

REV-TXS2 said SHIP on `94722d1f9`. Desk-chat approved the final pictures
at both sizes. I left Promises for WRD1-A as requested. The merge of
`9d1f2ccd8` (WRD1-A1) at `60baf1bf7` needed only the generated maps
reconciled. The fast check passed with zero firm and 261 soft findings.

In month 47 main counted the bank as a sixth sector. Five sectors paid
$7,611.98 and the bank paid $5,005.98, matching the $12,617.96 booked
total shown as $12.6k on both pages (`target/merged-profit.txt`).

★ Use WRD1-A1's `UserInterface.CityPane` alone. Its new window fit and
the Taxes fit ran together in the first merged pick on the laptop. The
960 × 540 picture showed the city at (280, 210), 540 × 405, with the
panel ending at y=615. Both cities failed the closed panel check and the
four dock checks. I deleted the TXS2 Frame method and its one call at
`cebda0874`. The picture now shows the city at (0, 0), 960 × 540.
The 1536 × 864 page still uses the 560 panel and 392 dock. All ten checks
stand unchanged. See `target/merged.txt` and `target/final-fit.txt`.
The extra staged picture again shows the last instruction below the
visible part of the scroll area, clear of the tray despite the full-bounds
report.

The initial laptop pick also hit the same Sankey comparison and known
KeptCheck cases as delta 2 (`target/merged-laptop`). With the extra fit
removed, the box pick returned 3 in 824 seconds. Of 38 harnesses, 37
passed, including SankeyCheck. Only CKP1 remained. One MapCheck timing
was soft. No new reds. After regenerating maps at `97c7953ed` I repeated
`--fast` and ran `--here PolicyPagesCheck` on the laptop. All 1,528
assertions passed on both machines, including the 303 Taxes assertions
and all ten scene checks at 960. See `target/integrated-box` and
`target/integrated-native-suite.txt`. The orchestrator runs the dry.

## Pictures

The local folder is `C:\Users\Jerus\Documents\NetBeansProjects\CityBuilderSim\.claude\worktrees\cl-TXS2\target\TXS2-pictures`.
Compare the `before-` and `final-` PNGs with each of these endings.
The `after-` pairs show the reviewed version before merging WRD1-A1.

* `1536x864-closed.png` and `1536x864-profit.png`
* `960x540-closed.png` and `960x540-profit.png`
* `960x540-staged.png` shows the three rates after the steps.
  `detail.png` shows the Construction example and Reset.

The first rendering went to desk-chat before the stage fit correction.
I sent desk-chat the reviewed pairs and then the final merged pictures.
The scene checks passed. `after-common.png` shows the three different staged rates
and `after-wage-zero.png` shows the zero rate after Apply.
`after-wage-held.png` shows Diploma at 0% before release, with its
estimated bill down from $3,710 to $0 and three bands with tax. The extra
common slider and Construction pictures show the tray clear of the
scroll viewport despite the same full-bounds overlap report described
above. Neither the pictures nor the source drawing is part of the branch.

## For the manual

Go to Policy > Taxes. Use −, the slider or + to change a city rate.
All three moves profit, sales and wage tax by one step and keeps their
differences. It stops when any of them reaches the limit in that direction.
Select All three to give them a single rate.

Choose By sector or By pay band for individual rates. Everyone sets the city
rate. The tick on each slider marks that rate. Reset makes the individual
rate follow it again. Select a name or figure for the estimate and its
assumptions. Open Refunds or paid nothing to see those payers. Review the
changes and the monthly budget in the tray, then apply or discard them.
Last month's receipts stay visible when you change rates. Pay band
estimates and the number of bands with tax change as you drag. Select
The bank for next month's estimate.
