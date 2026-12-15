# HHS2 · People > Household money

14–15 December 2026 · Codex · [Jerus's request and the approved sketch](HHS2.md)

The family really got the voucher. EI was correct. Its food help was missing from
both ways of reading its month. The table, flow, statement and cover now count
what the till paid for that family, once. The screen also has a Net worth view
and a shorter first tab. The changes affect the display only.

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
on `3a636e25b`. The last column of balances includes the additional
receipts found in review, on `77bbb0aa0`. Amounts are dollars per household. The flow and statement
gave the same left over in each build. The food band was absent on main and
equals the paid column here.

| Month | Household | Shopping estimate | Paid | Left on main | With voucher | With all receipts | Draw recorded | Baskets delivered / needed |
| --- | --- | ---: | ---: | ---: | ---: | ---: | ---: | ---: |
| 38 | Large family, unskilled, established | 42.6053 | 23.7310 | +20.6912 | +44.4222 | +45.3610 | 7.298 | 5.995 / 6 |
| 39 | Same | 46.2564 | 23.7621 | +16.5170 | +40.2791 | +41.1875 | 7.285 | 5.994 / 6 |
| 49 | Same | 47.8160 | 24.1068 | +17.8883 | +41.9950 | +43.4831 | 8.096 | 5.996 / 6 |
| 49 | Single parent, skilled, young | 15.9387 | 8.0356 | −2.5456 | +5.4900 | +8.6047 | 18.969 | 1.999 / 2 |

That last cell had 373.525 months of cover on main. It now says “never short”
at these prices and that income. The number of working kinds short at month
49 went from 3 of 43 to 0 of 43. The hungry share stayed at 0.6%.

The screenshot's $32 against a $22 deficit is a separate case. I did not
have to open the player's save. `HouseholdCheck.voucherBooks` causes exactly
that crossing. A sale supplies half of a $64 basket, pays $32 of the voucher
and leaves $10. The other stage gets no help and stays $22 short. EI is zero.
The same check exercises a former skilled worker's pension and cover.

## What is measured

- In `HouseholdAccounts.incomePartsFor`, the benefit in a family's flow is EI.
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
  `cellStatement` uses the pension slot's costs with the former tier's own
  voucher. The working stage has its own help and cover. An unstaged
  working shape uses the household-weighted mean.
- ★ A tier's flow, Every number and Left over use the same sale as its
  households. `tierStatement` weights the paid amounts by household counts.
  The row still has its own aggregate costs. Keep the prior settlement
  in `getRowFoodAssistance`, `getRowSaving` and the city's accounts.
- The only new link is from the display accounts to the balance in
  `Game.buildWorld` when it replaces the accounts. The paid amount and
  baskets already round-trip in the cell array. No stored fields, format,
  floor, conversions, saves or load rules changed.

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
  ratios, notes and savings entries. A fee's half-cent test now uses dollars
  instead of thousands. ★ `SankeyPane.withCents` is an opt-in for this page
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
  No new simulation reader, settlement, policy preview or saved field.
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
   the model's cost rows independently of `getRowLeftOver`.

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

## Pictures

Local PNGs only under
`C:/Users/Jerus/Documents/NetBeansProjects/CityBuilderSim/.claude/worktrees/cl-HHS2/target/HHS2-pictures/`.
The same scratch GroceryCheck city, month 49, 1 January 1904, population
840, 1536 × 958. The large family moves from $18 to $43 with $24 help
and $1 of investment income. Net worth is $1,375. The young single
parent's −$3 becomes +$9.

| Main 622b6b4ee | HHS2 77bbb0aa0 |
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

## For the manual

In People > Household money, switch between Left over, Net worth and Months
of cover. Select a household to open its books. The month shows income,
costs, the estimated balance and financial net worth. Food help is the
voucher paid at the latest sale. EI is separate. Income includes the
interest and investment income paid into savings. For families and the
retired, shopping uses the previous city average per person. Outside the
families, the comparison uses a full basket. Select a tier to see the whole
tier's figures. Open Every number for the full
statement, baskets delivered, savings transactions, holdings and debts.
The Net worth column average weights each working household equally.
