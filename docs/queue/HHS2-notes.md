# HHS2 · People > Household money

14–15 December 2026 · Codex · [Jerus's request and the approved sketch](HHS2.md)

The family really got the voucher. EI was correct. Its food help was missing from
both ways of reading its month. The table, flow, statement and cover now count
what the till paid for that family, once. The screen also has a Net worth view
and a shorter first tab. The books now read the amounts settled for each
household. The save keeps the breakdown. The month itself is unchanged.

## First, the sale on main

I used the aided city from `GroceryCheck.inACity` on HHS1, main `622b6b4ee`
(0.9.337), before editing. Scratch founding, the same held sectors, 50% food
assistance, one month at a time for 12 months after settling. For each working
cell with at least half a household and positive help I read the ledger, the
staged statement, the flow and the savings over the shortfall. The independent
sum used the income components less tax, rent, fees and shopping, plus the
cell's **paid** amount. The old flow had no stage argument. The new one takes
the same stage as the statement.

**Months 38–49, 162 aided observations.** All 162 failed on main. None failed
on `3a636e25b` against that first test. Two reviews showed why the first
sum was insufficient. The intermediate columns isolate the voucher and
then the other receipts (`77bbb0aa0`). The final column of balances uses
the settlement itself (`ce8f1e914`). Figures are dollars per household.
The flow and statement agreed within each build. The food band was
absent on main and now equals the paid column.

| Month | Household | Shopping estimate | Paid | Left on main | With voucher | All receipts, estimated bills | Settled bills and pay | Draw recorded | Baskets delivered / needed |
| --- | --- | ---: | ---: | ---: | ---: | ---: | ---: | ---: | ---: |
| 38 | Large family, unskilled, established | 42.6053 | 23.7310 | +20.6912 | +44.4222 | +45.3610 | +37.9403 | 7.298 | 5.995 / 6 |
| 39 | Same | 46.2564 | 23.7621 | +16.5170 | +40.2791 | +41.1875 | +31.7719 | 7.285 | 5.994 / 6 |
| 49 | Same | 47.8160 | 24.1068 | +17.8883 | +41.9950 | +43.4831 | +34.5091 | 8.096 | 5.996 / 6 |
| 49 | Single parent, skilled, young | 15.9387 | 8.0356 | −2.5456 | +5.4900 | +8.6047 | −2.6644 | 18.969 | 1.999 / 2 |

The young parent had 373.525 months of cover on main. Adding income
alone gave “never short”. With that parent's actual bills the answer is
356.868 months. The hungry share stayed at 0.6%.

The screenshot's $32 against a $22 deficit is a separate case. I did not
have to open the player's save. `HouseholdCheck.voucherBooks` causes exactly
that crossing. A sale supplies half of a $64 basket, pays $32 of the voucher
and leaves $10. The other stage gets no help and stays $22 short. EI is zero.
The same check exercises a former skilled worker's pension and cover.

## What is measured

- A working family’s benefit in `HouseholdAccounts.receipts` is EI.
  `HouseholdBalance.allocateGroceries` pays the lesser of the voucher and
  what the baskets delivered cost. `Household.assistance()` is that payment
  per household. The ledger already credits savings. No money is paid again.
- The game settles the previous sale before Retail distributes this month's
  baskets. The statement charges a household its head count times the city's
  shopping per person. The tier totals split that sale by each tier’s share
  of planned spending. The plan and the cash drawn also cover bills and emergencies.
  A positive estimate and a real draw can coexist. In month 38 the settled
  unskilled row had $0 of aid, the new sale $537.013. In month 39 the two
  amounts were $537.013 and $534.387.
- ★ Keep the existing estimate of shopping and identify its basis on both
  tabs. Use the latest recorded help alongside the latest baskets. “Left
  over” estimates a month with that help. “Drawn from savings” and “Put into
  savings” remain separate records on Every number. No difference between
  them is presented as the statement's balance. Rounded dollar amounts can
  differ by a dollar from a sum of the displayed parts.
- ★ Keep cash income, tax, take-home and the bases of the existing ratios
  separate from the voucher. `Statement.comesIn()` includes help before tax,
  `goesOut()` includes tax, and `left()` adds help once after take-home.
  `HouseholdFlow.of` draws “Food help” separately from EI. For the retired,
  `cellStatement` uses the former tier’s own pension ledger and voucher.
  The working stage has its own help and cover. An unstaged working
  shape uses the household-weighted mean.
- ★ A tier's flow, Every number and Left over use the same sale as its
  households. `tierStatement` weights the paid amounts by household counts.
  The tier takes its pay and bills from those same ledgers and its own
  allocated shopping total. The prior settlement stays in
  `getRowFoodAssistance`, `getRowSaving` and the city's accounts.
- `Game.buildWorld` connects the accounts to the household ledgers.
  The paid amount and baskets already round-trip in the cell array.
  The third build also saves the breakdown, as described below.

## Readers and paired traces

The production readers of these estimates are in People. They include the
working-kind count and verdict, working and retired rows, the retired entries
in the list, tier footer, household and tier flows, the dock and Wide books.
They reach the figures through `HouseholdAccounts`, `HouseholdFlow`,
`HouseholdBalance.monthsOfCover` and `HouseholdBooks` (including the retired
shortfall). Other statement calls test occupancy. The remaining readers
are checks and their benches. The family's plan, saving, borrowing and
moving use the ledger. `Game.burialShare` reads the unchanged row saving.
`PolicyPreview` prices the policy from the underlying costs, disposable
income and voucher rules. No monthly decision or preview reads this left
over or cover.

Two paired scratch runs on `622b6b4ee` and `3a636e25b` gave byte-identical
traces. The intervening merges brought in TOUR2 and the plain-words rule.

- The voucher year's month, treasury cash, cell and balance arrays and
  statement state were identical in `target/main.dat` and `target/final.dat`.
  SHA-256 `506242951066e98287804ec71019cae00e8fac31df46a2b531a76f90d0ddf8e6`.
  The red and green readings are in `target/proof-main` and `target/proof-final`.
- The default playtest probe city through month 19 followed by single months
  through 91, reading the household books between months, produced eight
  identical CSV pairs (`target/HHS2-old-*.csv` and `target/HHS2-new-*.csv`).
  There are 90 monthly rows, months 2–91. The bank and bonds files cover
  the opening play, the borrowing file has its header. SHA-256 in filename
  order `d0df33917c05154a2ba08cb4b2e933618b3f9e3df8d9084e2e2b57cbc885236a`.
  This is a short comparison. The full playtest belongs to the gate.
  No trace movement or reason for an 80-city ensemble.

## The two views of a household

- ★ Keep the matrix first in the 560 px panel so a player can see the
  selected row and the three choices together. The head figures follow it.
  Equal-height rows use plain names and keep their full tooltips. Wide keeps
  its header. Left over is the default, with Net worth and Months of cover.
- Net worth is `HouseholdBooks.worthOf` on the selected ledger, including
  shares, bonds, city paper and money abroad at the balance sheet's prices,
  less card and student debt. It is the same financial figure as “Worth, all
  debts off”. ★ “Every household” in that view is `HouseholdBooks.meanWorth`
  for the working column, weighted by household count, including negative
  values. Empty tiers stay blank and the retired have their own rows. One
  colour scale spans the tiers. A year's average wages gives half intensity.
- ★ The month shows four totals and the two-step flow. Gross income enters
  the middle. Taxes and the combined fees go out. A deficit is still hatched
  and the label gives the month's cost without guessing who financed it.
  The three cards show Food, What they have and Cards. A sale just below a
  full basket says so even when two decimals would hide it. The same layout serves the retired
  and households outside the families. Every number keeps the actual ledger
  below the estimate. A tier still opens its own totals.
- Every number keeps HHS1's statement, eight fee parts, holdings, debts,
  ratios, notes and savings entries. Even small charges are shown.
  ★ `SankeyPane.withCents` is an opt-in for this page
  so small bands need never read $0. The other screens retain their format.
  No shared changes to Pieces or Frame.

## Checks before review

- The first panel run found two issues. Moving the table above the head made
  the bench read the retired band instead of the pension figure. It now reads
  the head from GOING SHORT. Leaving Every number could discard its column
  nodes. Parking that scope keeps the same blocks on the next visit.
  Laptop Sankey tag ownership showed the synthetic pixel mismatch recorded
  on main in PW8 and SCT1. The gate box passed SankeyCheck.
- The first SaveFileCheck exposed 25 differences before the first press.
  Wiring the display when typed statements were rebuilt left a fresh city's
  reference null until then. Wiring at account creation fixes founding and
  loading together. All 2,371 SaveFileCheck assertions passed. No exclusion,
  tolerance or conservation check changed.
- Final `./batch-check.sh --fast` exited 0. Maps regenerated with UTC to match
  main's date. Stale found 0 firm and 262 soft findings. The 12 named checks
  on the box took 826 s, exit 3, 10 passes and only the two registered
  failures below. Local records are `target/finalfast.log`,
  `target/finalset.log` and `target/finalset-suite.txt`.
- HouseholdCheck, GroceryCheck, OutsideCheck, MoneyPagesCheck, PanelPagesCheck,
  SankeyCheck, NewGameCheck, SaveFileCheck, ReadPathCheck and DeterminismCheck
  passed. GroceryCheck's audits all closed. The 162 assisted observations had
  maximum error 2.08e−17 in game units. The two-stage check has 45.454545
  months of cover without help and unlimited cover with it. The working tier
  worth test gives −$1,000 with the wealthy retired cell excluded.
- PanelPagesCheck passed 1,721 assertions. At 1536 × 958 the dock is 744 px
  wide with 692 px available vertically. The month used 562 px. Every number
  used 668 px ordinarily and 678 with the five changing entries. The artificial
  fullest statement uses the existing scroll at 754 px. No missing or clipped
  lines. The tests also cover Wide, 1536 × 864, 1280 × 560, the minimum dock
  width, navigation, tab changes and redraws.
- KeptCheck's only failure matches CKP1, General care, 27/28 retained versus
  25/26 on main, the same replacement row after the top. The bench groups
  outbreak news and operating rows under one key. All 146 household cover
  tooltips were retained. HomePowerCheck matches BTL1 on main exactly at
  month 362, 704 homes before and after, 0.0508911747 kW. Repairs use
  construction capacity the quote assumes available. Both are already in
  `docs/notes/known-reds.txt` on `5e9310975`.
- The pick is ALL because Game has 275 readers. No local ALL run. The
  requested independent money review precedes desk-chat's picture check
  and the orchestrator's dry-run slot. No dry run yet.

## REV-HHS2 · second review build, 15 December

The review was of `a48c7e6df`. The changes are `c459141e9` for the accounts
and `77bbb0aa0` for the screen and checks. No merge during review.

### 1 · What the household received

I reproduced the missing payment with the same 50% city in January 1904,
month 49. For `UNEMPLOYED:OFF_EI`, the ledger had no EI, $4.8027 of fixed
bills, an $8.0356 basket and $4.0178 of help. Three readings of that cell
explain why the final figure differs from the review's calculation.

| Receipts counted | Shortfall | Months of cover | Scratch reading |
| --- | ---: | ---: | --- |
| Before the mend | $12.8383 | 38.938 | `target/outside-red` |
| Paid voucher alone | $8.8205 | 56.675 | `target/outside-aid` |
| Voucher and $4.23185 of investment income | $4.5886 | 108.942 | `target/outside-final2` |

★ Count income credited straight to savings too. The underlying cells
already keep it. See `Household.investmentIncome`, `depositIncome` and the
same net credits in `DebtStatistics`. In that last row, dividends of $0.13831
are part of the $4.23185. Counting them again would overstate receipts.
Deposit interest was zero. The students' shortfall fell from $73.6893 to
$69.6715 with the voucher alone. For the large family above, investments
add $1.48808 at month 49, and for the young parent they add $3.11471.

- `HouseholdAccounts.receipts` is one list for all kinds and tiers. It
  includes wages, pensions, EI or student grants, other cash, board received,
  investment income, deposit interest and the paid voucher. Both flows,
  both tabs, the table, verdict and savings cover read that statement.
  Asset sales, returned principal, borrowing and savings draws finance
  spending. The ledger shows them separately from income.
- ★ Keep the payslip and the ledger's money to spend as their own figures.
  Supplementary receipts enter Comes in and Left over once. Board is the
  settled payment. A boarder's rent line includes the actual lease and board.
  Outside the families, disposable already contains board received and
  bills already include board paid. Split it out of receipts once and
  leave the bills intact. Outside comparisons use a full basket. The plan
  and its shares below the statement remain the ledger's.
- ★ Show the same two tabs for every household. The outside tiles in
  Months of cover now show months, using the same shortfall as the books.
  That second build had no new simulation reader, settlement, policy preview or saved field.
- `HouseholdCheck.everyLedger` walked 141/141 cells, including empty
  kinds given receipts, checking income less costs, two flows and cover.
  The isolated after-EI budget with only the voucher and exactly $500
  saved gives $8.8205 short and 56.686 months. The panel's student fixture
  kept its original five-month check. Giving $50 of help against its $300
  shortfall leaves $250 short and six months. Both tabs show the help.

### 2–6 · What the player sees and what holds it

2. Net worth hover text names savings, investments and both debts, including
   on retired cells and outside tiles. PanelPagesCheck reads the tooltips.
3. The shopping tooltip distinguishes a tier's total by share of planned
   spending, a family's per-person estimate and a full basket. SankeyCheck
   holds the first two to their different explanations.
4. Every number on a retired household now shows each applicable fee from
   the pension slot, alongside the original ledger. The fee band and the
   itemisation read the same eight parts. The check compares the lines and
   figures in Wide and in the dock to the model's parts.
5. The first panel run found students were now 20 px taller than the common
   family, because the card showed their student loan. ★ Measure all five
   kinds at both window heights so the laptop check always includes the
   tallest. At 1536 × 958, check each tab after switching, with no scrolling,
   clipping or overflow, including the retired ledger.
6. `HouseholdCheck.voucherBooks` makes the settled amount zero and pays
   $32 to each of 50 households at the sale. It checks the tier flow, the
   row's balance and the per-household footer against that $1,600, using
   the model's costs independently of `getRowLeftOver`.

### Verification at the second mends

- `target/delta2fast.log` records exit 0, Stale 0 firm, 262 soft.
  `target/delta2set-suite.txt` records the 13 named checks on the laptop
  in 5,069 s. SaveFileCheck, ReadPathCheck, HouseholdCheck, GroceryCheck,
  NewGameCheck, OutsideCheck, MoneyPagesCheck, DeterminismCheck,
  PanelPagesCheck and DebtStatisticsCheck passed. GroceryCheck found
  162 aided working observations, 45 outside and 98 retired. Worst error
  was 4.16e−17 in game units. All audits closed.
- The one new red in that invocation was SankeyCheck's isolated icon
  transition on the laptop display, as recorded on main in PW8 and SCT1.
  The same pane, matching signatures and four attached graphics differed
  in pixels. All household cases passed. That same build passed on
  rerun with the gate's Monocle and software rendering options, exit 0
  (`target/delta2sankey-suite.txt`). The accounts run on the box also
  passed it (`target/accounts2-suite.txt`).
- The other failures match existing entries in `docs/notes/known-reds.txt`.
  HomePowerCheck repeats BTL1 at month 362. KeptCheck repeats CKP1 General
  care and the native display's UIW1 picture comparisons in Household
  money and Chain, each matching in one of three months. All 150 cover
  tooltips retained their nodes. No exemptions or thresholds changed.
- PanelPagesCheck recorded 1,742 OK lines. Both tabs of the retired and
  student cases fit without scrolling. Ordinary books used 565 and 672 px
  of 693, 682 with the five changing entries. The deliberately fullest
  ledger scrolls at 759 px. Panel width 560 px, dock 744 px.
- Repeated both comparisons. `target/delta2.dat` is byte-identical to
  `target/main.dat`, and `target/proof-delta2` has 162 passes. All eight
  CSV pairs through month 91 were byte-identical with the hashes above.
  The pick remains ALL. The whole suite waits for the orchestrator's go.

## REV-HHS2 · third review build, 15 December

Delta 2 was of `310187732`. I reproduced all five findings and made the
changes in `252c55902` and `ce8f1e914`. Main stayed at `5e9310975` during review.

### 1–2 · Read the month that was settled

The first two builds were still projecting a household from a pay tier.
In the month 49 city, 52 of 56 occupied ledgers differed from the actual
settlement. The worst gap was $45.828265. The young parent’s rent was
$58.67295, against a projected $47.19184. Their $70.15633 disposable
income less $68.03239 fixed costs left $2.12394 before shopping. Add
$8.03560 of help and $3.11471 of investments and subtract $15.93868
of shopping. That leaves a **$2.66443 shortfall**, covered for **357 months**.
The retired College couple went from $61.68251 short to $70.39420 short.
The after-EI figure stayed at $4.58863 short, or 109 months. In the
separate $100 wage case a 5% health premium left $95, previously shown
as $100. See `target/settled-red` and `target/settled-final3`, now 0 of 56
wrong and the same $95 as the row.

- ★ Use the cell's disposable income and the fixed bills already deducted
  from it. The balance is the cash left after fixed bills, plus the paid
  voucher, net investment income and deposit interest, less the stated
  shopping estimate. Board is already in the settled figures. The income
  lines separate it once. Wage tax, contributions, EI and health premiums
  take the same share of the tier's deductions as the settled payslip.
- ★ A tier adds the settled households, including their leases, loan
  charges, ownership and power. Its sale still follows the tier's planned
  spending share. The footer divides by the number of households in that
  settlement. The row projection remains available without a ledger.
  `HouseholdBalance.splitIncome` keeps the original order of operations.
  It records the share and EI as it goes. The working census can change
  before the screen opens.
- ★ In the third build I saved the detail in a `householdAllocations` map
  keyed by ledger. It holds the pay share, EI, rent including board, shared
  charges, account fee, parking, power, ownership and loan charges.
  Currency changes scale the money and leave the share alone. An older
  save already has net income and total bills. Show these with a note
  until the next settlement supplies the split. The old arrays, format
  and load floor are unchanged. No conversion or new decision in the month.
- ★ Keep the charge on the statement when unpaid student principal returns
  to the debt. The ledger shows only principal actually repaid.
  `keepOwed` can change that repayment after `afterFixed` is struck.
  Theft moves savings before the census. The information tips for the
  table and holdings give the city total and the part taken from households.
  The crime register cannot attribute that transfer to a later household.

### 3 · Check against settlement

- `HouseholdCheck.everyLedger` calls `settle` on all 141 cells and checks
  the statement, both flows and cover against `afterFixed` plus actual
  credits and aid less shopping. The working rows charge 2% EI and 5%
  health on $100 per earner. All 141 passed. `GroceryCheck` repeated the
  comparison on actual sales, including the fixed bill breakdown. Its
  worst error was 8.33e−17 in game units. `target/proof-delta3` passed
  all 162 aided working observations.
- The first model run caught an unoccupied pensioner used as a comparison
  and the parking check changing a quote after settlement. Both retired
  cells now have the same actual rent and income. `SaveFileCheck` still
  measures the callback's effect on the projected statement. It also
  verifies the live parking charge on reload, unchanged settled fees after
  a new quote and unchanged balance after removing the optional key.
  The first arrears test missed the card principal already paid on its
  second settlement. The test now includes it and still checks the entire
  fees band.
- `SankeyCheck` and `HomePowerCheck` compare totals to the settled cells.
  The row saving identity, power billing, audit and conservation checks
  remain. `OutsideCheck` initially compared the paid wages and EI with a
  bid based on the next census. It now checks the actual pay shares and
  EI at settlement, keeps the exact income sum and checks that all 48
  shapes and tiers together account for the full 15.6934 of EI in game
  units. Both money audits still close.

### 4–5 · Small payments

★ Only zero belongs under “Nothing this month”. Compare in dollars and
use the game's price precision below $0.50. The large family’s $0.25446
loan repayment reads $0.254. The after-EI household's $0.13831 dividend
reads $0.138. The dividend is already in investment income. The dock
check also forces interest of $0.002 and repayment of the last principal.

### Verification at the third mends

- `./batch-check.sh --fast` passed with 0 firm and 265 soft findings.
  The final named run on the box took 964 s, exit 3. SaveFileCheck,
  ReadPathCheck, HouseholdCheck, GroceryCheck, NewGameCheck, OutsideCheck,
  MoneyPagesCheck, SankeyCheck, DeterminismCheck, PanelPagesCheck and
  DebtStatisticsCheck passed. The two registered failures were CKP1
  (KeptCheck, General care retained 27/28 rows) and BTL1 (HomePowerCheck,
  month 362, Houses 704 to 704). See `target/d3fastfinal.log`,
  `target/d3final.log` and `target/d3final-suite.txt`.
- At 1536 × 958 the dock was 744 px wide with 692 px available vertically.
  Ordinary tabs used 562 and 655 px. The well-off statement used 650,
  or 665 with five changing entries. The deliberately fullest statement
  used 741 and scrolled above the console. Both retired tabs fit.
- `target/delta3.dat` matches `target/main.dat` byte for byte. These
  compare the existing financial fields, excluding the new optional
  breakdown. All eight playtest CSV pairs through month 91 matched
  again, with both hashes above. The pick is ALL and requests a saves
  review. No ensemble or dry run has started.

## REV-HHS2 · fourth review build

### What changed when the player reopened the city on 2408220b7

I reproduced the losses before editing. I took the books just before saving
and immediately after loading into a fresh game. Scratch only, with no month
between the reads. The probe is in `target/probe/Reopen.java` and its first
figures in `target/reopen-red4`.

- In BasketYearCheck's 1900 village at m8, $397.66695 of home fuel vanished.
  For an unskilled single adult, home fuel went from $0.37542 to zero and
  care and school from $0.73747 to $1.11290. The city's saving changed
  from $6,485.79780 to $6,883.46475. 97 ledgers and six tier statements
  changed. The city had charged $1,143.21 on $22,864.28 of pay at 5%.
  Changing the contribution dial to 2.1% while paused changed the caption
  on that same payment.
- In the pictures' m49 city, 105 ledgers changed and 80 credit limits moved.
  OFF_EI still had $4.23185 investment income, but lost a $0.13831 dividend,
  $4.07963 foreign interest, $0.01390 bond income, $0.24663 of bonds sold,
  $10.41502 sent abroad and $0.23297 brought home. The $12.96454 savings
  draw and $0.07493 repayment disappeared too.

### The closing record

- ★ Keep a single optional `householdJournal` beside the existing settled
  totals. It replaces the third build's unshipped `householdAllocations`.
  Each ledger entry includes that allocation, its trades, borrowing, payments,
  savings movements and credit room at close. The tier charges keep the
  split used to allocate home fuel, motor fuel, fares, care and school.
  The city keeps the settled contribution and premium rates, pension per
  senior, voucher, power, home fuel, saving, dividends, estates and number
  sharing a home for cost. The city chart and statement now both show the
  home fuel, power and vouchers counted in saving.
- ★ Capture the record when saving, after trading. Read the loaded record
  through the same statement accessors until the next settlement.
  Reopening never repopulates the transaction counters used by the next
  month. A currency change scales amounts, leaving counts and rates alone.
  The existing financial arrays, format and oldest readable version stand.
- ★ For a save without the record, say “This save has only the totals for
  this month.” Keep the household's net income, total bills, shopping,
  balance, cover and holdings. Leave missing transactions and rates out.
  Saving again before the next settlement keeps detail unavailable.
  The compact flow describes net income where net cash was supplied and
  pay before tax where a wage entered the books. The contribution rate
  is the fraction of wages actually paid into pensions.

### Verification at the fourth mends

- `SaveFileCheck.householdJournalCrossesASave` now settles both cities.
  The 1900 fixture asserts fuel bought, the tier fuel sum and the 5%
  pension rate after the dial moves. The other forces m49 OFF_EI's
  draw, dividend, interest and repayment. It compares 897 entries in
  each city's screen model to the bit on load, covering 141 cells, all
  tiers, both flows including their notes, the footer, positions, plan,
  activity and city entries. The test then removes the journal key only,
  verifies the settled totals and net-income caption, and re-saves.
  All 895 older entries match. The next settlements in both versions
  agree on all 897 entries. `HouseholdCheck` also tests a surplus without
  a payslip split. `ReadPathCheck` walks the journal, city, all cells
  and tiers and their flows.
- The first named run (`target/d4set.log`) reported 25 HBS1 differences
  at founding. Each was the loaded journal cache, empty in a live game
  that reads directly from its ledgers. ★ Name only `households.reopened`
  in that field walk and require equality of the entire non-null live
  journal and loaded journal at every hand check. All 48 passed.
  The save byte comparisons, continued play and field checks remain.
  The full-city check also compares the allocations on the restored
  ledgers individually.
- `target/d4fast2.log` passed, Stale 0 firm and 265 soft. FWR1's ensemble
  took the box and the 14 named checks finished serially on the laptop
  in 6,267 s, exit 3 (`target/d4last.log`, `target/d4last-suite.txt`).
  SaveFileCheck, ReadPathCheck, HouseholdCheck, GroceryCheck, NewGameCheck,
  OutsideCheck, MoneyPagesCheck, SankeyCheck, DeterminismCheck,
  PanelPagesCheck, DebtStatisticsCheck and BasketYearCheck passed.
  Only the existing CKP1 (KeptCheck, General care 27/28) and BTL1
  (HomePowerCheck, month 362, Houses 704 to 704) failed. The household
  dock kept 257/257 nodes and its 115 px scroll. At 1536 × 958, the
  ordinary tabs used 562 and 655 of 692 px in the 744 px dock. The
  fullest 741 px statement scrolled. Both retired tabs fit.
- The m38–49 sale probe passed 162/162. `target/delta4.dat` matches
  `target/main.dat` byte for byte for month, cash, existing cell and
  household arrays and statement state, excluding the new detail.
  SHA-256 `506242951066e98287804ec71019cae00e8fac31df46a2b531a76f90d0ddf8e6`.
  All eight playtest CSV pairs through m91 match again, 494 lines,
  SHA-256 `d0df33917c05154a2ba08cb4b2e933618b3f9e3df8d9084e2e2b57cbc885236a`
  together. The comparison is with the main used for this review.
  No ensemble or dry run. The pick is ALL 324, saves review needed.
- I recaptured all 18 after views on `726f5216a` and repeated them after
  saving and loading m49. No pixels changed in the two sampled regions
  (x 82–631, y 64–929 and x 660–1379, y 158–549) in any of the pairs.
  `target/d4visual/pixels.txt` has the counts. The extra diagnostic
  captures in `target/d4visual/reopened/` and `target/d4visual/legacy/`
  have the same filenames as the after set below. In the older large
  family statement the missing-detail note sits below the receipts,
  and $35 left over and $1,375 net worth stand.

### After SHIP on 4dcfa4275

The reviewer found the header still described the previous shopping
and rent assumptions. ★ In `cd35325b5` the Without enough help names
estimated shopping and includes food help. The longer help explains
the rent charged to each family or retiree, shopping at the previous
sale's city average per person and a full basket outside the families.
Only the help text changed in the game. PanelPagesCheck reads the
tooltip and the longer help in both the panel and Wide, including the
average from the model. All four new assertions and the full harness
passed on the box. See `target/help-panel.log`, `target/helpcheck.log`
and `target/helpfast.log` (0 firm, 265 soft). I refreshed the 18 after
pictures at m49 and verified all 24 images are 1536 × 958.

## Pictures

Local PNGs only under
`C:/Users/Jerus/Documents/NetBeansProjects/CityBuilderSim/.claude/worktrees/cl-HHS2/target/HHS2-pictures/`.
The same scratch GroceryCheck city, month 49, 1 January 1904, population
840, 1536 × 958. The large family moves from $18 to $35 with $24 help
and $1 of investment income. Net worth is $1,375. The young single
parent's balance rounds to −$3 in both builds. The new books show
357 months of cover.

| Main 622b6b4ee | HHS2 cd35325b5 |
| --- | --- |
| `main/032-people-household-family.png` | `after/032-people-household-family.png` |
| `main/032-people-household-parent.png` | `after/032-people-household-parent.png` |
| `main/032-people-household-statement.png` | `after/032-people-household-statement.png` |
| | `after/032-people-household-worth.png` |
| | `after/032-people-household-cover.png` |
| | `after/032-people-household-off-ei.png` |
| | `after/032-people-household-off-ei-statement.png` |
| | `after/032-people-household-retired.png` |
| | `after/032-people-household-retired-statement.png` |
| `main/122-people-household-wide-family.png` | `after/122-people-household-wide-family.png` |
| `main/122-people-household-wide-parent.png` | `after/122-people-household-wide-parent.png` |
| `main/122-people-household-wide-statement.png` | `after/122-people-household-wide-statement.png` |
| | `after/122-people-household-wide-worth.png` |
| | `after/122-people-household-wide-cover.png` |
| | `after/122-people-household-wide-off-ei.png` |
| | `after/122-people-household-wide-off-ei-statement.png` |
| | `after/122-people-household-wide-retired.png` |
| | `after/122-people-household-wide-retired-statement.png` |

## Picture approval and gate handoff

Desk-chat approved the pictures on 15 December after REV-HHS2's SHIP on
`4dcfa4275` and the header correction in `cd35325b5`. Three nonblocking
observations remain for the desk. ★ Keep the approved display in this
batch. Changing precision would affect the small credits the review
asked to keep visible.

- The large family's three independently rounded figures read $176 in,
  $142 out and +$35 left. Subtracting the first two displayed values
  gives $34. The unrounded balance is $34.5091.
- Small dollar amounts such as $0.123 and $0.00768 can be hard to read
  beside whole dollars. Desk-chat suggested cents or “under $1”.
- Desk-chat suggested “months its savings cover the shortfall” for the
  Months of cover legend.

I merged `da2501283` in `353dc3d02` and regenerated the conflicting maps.
The merged Java files kept both sides' changes. The fast check passed.
SaveFileCheck, ReadPathCheck, HouseholdCheck, GroceryCheck and PanelPagesCheck
passed on the laptop (`target/HHS2-ready-check.log`).
WRD1-A1 shipped during the checks. I merged `9d1f2ccd8` in `6900fa864`
and regenerated the maps again. It measures wrapping in the household
dock. The fast check passed with zero firm and 264 soft findings. The
box passed PanelPagesCheck and MoneyPagesCheck (`target/HHS2-ready-pages.log`).
Both header checks passed in both forms. At 1536 × 958 the ordinary tabs
still used 562 and 655 of 692 px.

`sh tools/pick.sh origin/main HEAD` picked ALL 324 for the gate and named
DataSave for review (`target/HHS2-ready-pick2.txt`). On the orchestrator's
instruction after SHIP, the ready branch goes to the orchestrator for
the dry run. No builder dry run or ensemble.

## The first dry run and the second handoff

The orchestrator's dry run of `928ec65c91b4da37fbc74ef3c71ee2a9fcef111e`
on `9d1f2ccd874aa3abade2ac0a143d7cba095b9ca8` stopped on nine lines.
The run is `/home/jerus/cbs/runs/cbs-gate-HHS2-lz0nttLg/ship.log`.
Local copy under `C:/Users/Jerus/AppData/Local/Temp/cbs-gate-HHS2-lz0nttLg/`,
including `checks/SaveSlotCheck.log` and `checks/MoneyWordsCheck.log`.
I restored and pushed the provisional marker in `1c802d122`. Both
failures were HHS2's. The failed run is not for reuse.

### Corrections in fda154765

- SaveSlotCheck failed one assertion. The saved field
  `householdJournal.cells` was a `Collections$UnmodifiableMap` view.
  The snapshot walk correctly refused to treat an opaque wrapper as proof
  that its backing data were safe. ★ Keep an owned LinkedHashMap in
  ledger order. Only callers of the accessor get the read-only view.
  A scratch check of the 141 keys (`target/probe/MapOrder.java`) found
  that `Map.copyOf` reordered keys even on a second copy from a linked
  map in the same process. Repeated saves before the first press also
  get independent journal maps. SaveSlotCheck is unchanged. SaveFileCheck
  now walks two fresh copies after loading at m8 and m49 and requires
  zero opaque classes and zero shared mutable entries.
- Five MoneyWordsCheck assertions searched The month for “Put by”.
  Opening the city's statement fold leaves the household on The month,
  whose asset card calls that balance “Savings”. The balance itself
  still comes directly from the selected ledger. ★ Keep the original
  “Put by” check on Every number and check “Savings” on The month too.
  The same five ledgers and the same formatted model amounts passed on
  both tabs. The young and established Elite single adults showed $333k
  and $20.0M, the former College and Elite elders $1.0M and $50.0k, and
  the owners $5.43M. No screen or settlement changed in this correction.

### Checks before handing back the dry run

- On the first merge, the fast check and SaveSlotCheck, MoneyWordsCheck
  and SaveFileCheck passed (`target/mendfast.log`, `target/mendfirst.log`).
  The wider laptop run (`target/mendreaders.log`) hit one new timeout in
  PolicyPagesCheck during Wages, with a UI worker outstanding after 30 s.
  See `target/mendreaders-PolicyPagesCheck.log`. The next run on merged
  main passed the check without changing any timeout or fixture.
- Merged TXS2 at `edaf3c716` in `6dcafbbed`. The Taxes page and its
  checks match main. Only generated maps conflicted. I regenerated
  them on the gate's UTC date. Fast passed (`target/txs2fast.log`,
  Stale zero firm and 264 soft).
- The named run took the union of the four requested classes' indexed
  readers, direct mentions, getter and screen bench readers, prepared-save
  readers and the 58 selected by `tools/pick.sh` for the correction
  against `928ec65c9`. The list is `target/HHS2-final-readers.txt`.
  The box ran all 93 plus BridgeMapCheck, CentralBankCheck and YoungBankCheck.
  Of 96 harnesses, 89 passed and seven matched registered reds only
  (exit 3). SaveSlotCheck reported zero opaque and zero shared mutable
  objects. Both new post-load tests passed. MoneyWordsCheck passed
  all ten savings checks and LongPlaytest passed.
- Existing reds were DenominationCheck (HCT2), HomePowerCheck (BTL1),
  KeptCheck and OrderDoorCheck (CKP1), OilCheck (FS8),
  SectorStatementCheck (CKP2) and Village1900Check (FS11). No new
  exclusions. See `target/txs2readers.log`, `target/txs2readers-suite.txt`
  and `target/txs2readers-times.tsv`. The full branch pick on
  `edaf3c716` remains ALL 324 for the orchestrator's next dry run.

## For the manual

In People > Household money, switch between Left over, Net worth and Months
of cover. Select a household to open its books. The month shows income,
costs, the estimated balance and financial net worth. Food help is the
voucher paid at the latest sale. EI is separate. Income includes the
interest and investment income paid into savings. For families and the
retired, shopping uses the previous city average per person. Outside the
families, the comparison uses a full basket. Select a tier to see the whole
tier's figures. Open Every number for the full statement, including
payroll premiums, bills, baskets delivered, savings transactions,
holdings and debts. The books keep the rate charged that month even if
you change the pension contribution rate while paused. Older saves show
net pay and total bills with a note about missing detail until the first
new settlement.
The Net worth column average weights each working household equally.
