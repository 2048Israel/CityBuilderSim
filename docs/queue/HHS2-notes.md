# HHS2 · People > Household money

14 December 2026 · Codex · [Jerus's request and the approved sketch](HHS2.md)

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
on `3a636e25b`. Amounts below are dollars per household. The flow and statement
gave the same left over in each build. The food band was absent on main and
equals the paid column here.

| Month | Household | Shopping estimate | Paid | Left on main | Left here | Draw recorded | Baskets delivered / needed |
| --- | --- | ---: | ---: | ---: | ---: | ---: | ---: |
| 38 | Large family, unskilled, established | 42.6053 | 23.7310 | +20.6912 | +44.4222 | 7.298 | 5.995 / 6 |
| 39 | Same | 46.2564 | 23.7621 | +16.5170 | +40.2791 | 7.285 | 5.994 / 6 |
| 49 | Same | 47.8160 | 24.1068 | +17.8883 | +41.9950 | 8.096 | 5.996 / 6 |
| 49 | Single parent, skilled, young | 15.9387 | 8.0356 | −2.5456 | +5.4900 | 18.969 | 1.999 / 2 |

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
  shopping per person. The actual settlement splits the previous sale by the
  baskets bought. The plan and the cash drawn also cover bills and emergencies.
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
  households. `rowFoodHelp` sums the paid amounts by the household counts.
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
  full basket says so even when two decimals would hide it. The same layout
  serves retired households. Outside ledgers without a statement keep their
  actual records. A tier still opens its own totals.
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

## Pictures

Local PNGs only under
`C:/Users/Jerus/Documents/NetBeansProjects/CityBuilderSim/.claude/worktrees/cl-HHS2/target/HHS2-pictures/`.
The same scratch GroceryCheck city, month 49, 1 January 1904, population
840, 1536 × 958. The large family moves from $18 to $42 with $24 help and
has net worth $1,375. The young single parent's −$3 becomes +$5.

| Main 622b6b4ee | HHS2 3a636e25b |
| --- | --- |
| `main/032-people-household-family.png` | `after/032-people-household-family.png` |
| `main/032-people-household-parent.png` | `after/032-people-household-parent.png` |
| `main/032-people-household-statement.png` | `after/032-people-household-statement.png` |
| | `after/032-people-household-worth.png` |
| | `after/032-people-household-cover.png` |
| `main/122-people-household-wide-family.png` | `after/122-people-household-wide-family.png` |
| `main/122-people-household-wide-parent.png` | `after/122-people-household-wide-parent.png` |
| `main/122-people-household-wide-statement.png` | `after/122-people-household-wide-statement.png` |
| | `after/122-people-household-wide-worth.png` |
| | `after/122-people-household-wide-cover.png` |

## For the manual

In People > Household money, switch between Left over, Net worth and Months
of cover. Select a household to open its books. The month shows income,
costs, the estimated balance and financial net worth. Food help is the
voucher paid at the latest sale. EI is separate. Shopping is estimated at
the previous city average per person. Open Every number for the full
statement, baskets delivered, savings transactions, holdings and debts.
The Net worth column average weights each working household equally.
