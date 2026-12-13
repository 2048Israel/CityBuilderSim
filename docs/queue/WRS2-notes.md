# WRS2 — a seller's rows under the market meet

The brief is WRS2 in QUEUE.md and WRS1's notes §3(5). The month should cost
in proportion to the city.

## The rows before the change

The first probe followed the working tree before changing the model. It used
KeptCheck's Danzik fixture: a scratch city from LongPlaytest.probeTodayCity(),
minimum wage pinned at the going rate, played by probePlay() to its nominal
month 600, then onward without KeptCheck's screen actions. The observer read
individual rows each month from 1,722 to 1,734. It did not stop the advisor or
reset its sequence between checkpoints.

At 1,722, one uninsured estate seller (SINGLE_ADULT:UNSKILLED, recipe 156,
dwelling H55) had 52 rows under a quote at grid step 802. At 1,734 the quote
was at step 854 and the same seller had 59 rows. For example:

| Month | Market step | Fresh row | Previous month's fresh row | Next older row |
|---|---:|---:|---:|---:|
| 1,728 | 822 | 818 | 815 → 814 | 811 → 810 |
| 1,729 | 825 | 821 | 818 → 817 | 814 → 813 |
| 1,730 | 830 | 824 | 821 → 820 | 817 → 816 |
| 1,734 | 854 | 844 | 832 → 831 (at age 3) | |

The 0.0243575736637 homes that made the fresh row at 1,728 were still in
their own row at 1,730 with the same quantity. Rows aged 145, 150 and 152
also stepped one point at 1,734 (642 → 641, 639 → 638, 635 → 634), with
their quantities unchanged. The city bought 3.33e-9 homes that month. The
three-point quote rises plus the old rows' one-point markdown sent fresh
offers outside the two-step intake band. A slow enough month still let
offers meet at intake, as at 1,733, when 0.0483604151159 homes shared a row.
The raw row trace is target/wrs2/trace-base.out.

## The rule

- ★ Keep individual asks through one quote cycle. After the month's sales,
  regular markdown and WRS1 market cut, unsold rows below the market and
  above the tick can share the cheapest existing ask in their 12-point
  band. The band's width uses the 12-month quote lag. The most recent
  intake's offered months determine eligibility, including when it joins
  at the exact ask of an older row. No meeting raises an ask. A home's
  meetings can give up at most nine steps in total, an 8.65% extra cut.
  The tick takes homes that reach it on their existing markdown.
- ★ Group by seller kind, cell, class and insurance. Owners who would go
  short at the meeting price keep their scheduled asks. The usual rekey
  carries every claim, balance, home and homes-weighted age to the merged
  row. The additional drop in asked value goes to the same markdown flow.
  Exits still follow their individual schedules. Sales earlier in the month
  see their original lots and prices. Later sales charge the individual lot
  price exactly, including the price of a merged lot.
- ★ Save the newest homes' offered months and the largest extra markdown
  already spent by any homes in a row. A meeting takes the shorter listing
  history and the larger used allowance. Earlier saves load their prices
  and claims as stored with a fresh waiting period and unused allowance.
  The new fields default to zero. Save format stays 68.
- ★ RES5Check 19 now reads and checks intake against the actual intake flows.
  Inferring it from closing quantities mistook a meeting of older offers
  for missing intake and made its WRS1 cut counter fall to zero. The same
  120-month path now passes its exact exit schedule, leaver schedule after
  independently predicted repricings, grid, and no-rise checks. The falling
  year still causes 12 cuts in 12 months. The revised rules cause seasoned
  meetings in 17 months. The oracle keeps a separate WRS1 schedule throughout
  and witnesses exactly nine steps of extra discount. Section 18 still holds fresh offers' schedules beside an
  older, cheaper row and beside an ancient row at the tick.

## Paired sweep before the review mends

This pair measured the original band rule at 57ea7c0bc, before the two
pricing safeguards below. Its figures are retained as prototype evidence.
The laptop ran main first and the batch immediately after. The box was
serving gates. Both ran on c80f5dc72 (FRZ2) outside the home market, with the
main market overlaid for the first JVM, and the WRS2 algorithm in the second
(f213e1722). The same observer recorded the requested months during the
continuous replay above. This gives aligned months on the two trees. The
advisory stops and later play diverge from WRS1's historical path. CPU is
for the simulation thread, the average over the interval ending at the
listed month. Wall includes contention and GC. Other builders' load was
higher during main's run.

| Month | People main / WRS2 | Rows main / WRS2 | Sellers main / WRS2 | CPU ms main / WRS2 | Wall ms main / WRS2 |
|---|---:|---:|---:|---:|---:|
| 129 | 1,722 / 1,722 | 135 / 135 | 135 / 135 | 147 / 139 | 397 / 252 |
| 229 | 2,542 / 2,542 | 167 / 167 | 167 / 167 | 104 / 118 | 318 / 202 |
| 429 | 5,691 / 5,691 | 187 / 187 | 186 / 186 | 104 / 101 | 277 / 132 |
| 629 | 9,762 / 9,762 | 230 / 230 | 226 / 226 | 107 / 105 | 309 / 192 |
| 729 | 12,406 / 12,406 | 184 / 184 | 181 / 181 | 114 / 102 | 287 / 161 |
| 929 | 10,403 / 10,403 | 815 / 815 | 746 / 746 | 148 / 148 | 349 / 229 |
| 1,129 | 6,132 / 6,130 | 705 / 707 | 637 / 639 | 163 / 158 | 408 / 243 |
| 1,229 | 6,206 / 6,431 | 472 / 870 | 404 / 586 | 207 / 184 | 546 / 265 |
| 1,234 | 6,193 / 6,408 | 472 / 875 | 404 / 591 | 238 / 169 | 438 / 210 |
| 1,734 | 7,710 / 7,192 | 8,135 / 7,587 | 941 / 872 | 204 / 208 | 487 / 288 |
| 2,233 | 6,388 / 6,793 | 20,941 / 15,192 | 932 / 1,207 | 205 / 178 | 539 / 221 |
| 2,234 | 6,385 / 6,790 | 20,866 / 15,227 | 932 / 1,207 | 250 / 219 | 420 / 266 |
| 2,734 | 6,542 / 7,028 | 32,901 / 16,383 | 1,035 / 1,285 | 213 / 148 | 571 / 196 |
| 3,233 | 5,855 / 5,954 | 57,742 / 31,912 | 999 / 1,185 | 258 / 207 | 681 / 280 |
| 3,731 | 5,792 / 6,413 | 93,234 / 38,517 | 897 / 1,054 | 385 / 256 | 1,000 / 357 |
| 4,234 | 5,878 / 6,167 | 116,840 / 49,208 | 844 / 1,007 | 517 / 287 | 1,682 / 367 |
| 4,731 | 5,802 / 6,051 | 144,049 / 59,514 | 920 / 1,162 | 820 / 490 | 2,660 / 701 |
| 5,231 | 5,980 / 6,126 | 157,112 / 70,623 | 1,021 / 1,147 | 993 / 725 | 2,691 / 1,047 |
| 5,731 | 6,062 / 6,443 | 178,835 / 96,087 | 911 / 1,517 | 1,368 / 1,253 | 4,430 / 1,833 |
| 6,231 | 6,074 / 6,517 | 186,993 / 99,570 | 895 / 1,403 | 1,670 / 1,641 | 4,384 / 2,580 |
| 6,731 | 6,061 / 6,538 | 191,666 / 102,203 | 884 / 1,352 | 1,804 / 1,760 | 4,086 / 2,885 |
| 7,231 | 6,068 / 6,563 | 201,611 / 105,367 | 848 / 1,265 | 1,904 / 1,783 | 3,343 / 2,212 |
| 7,382 | 6,038 / 6,532 | 200,201 / 106,390 | 783 / 1,278 | 1,842 / 1,939 | 2,819 / 2,792 |

Across months 1,735–7,382, the mean fell from 946 to 824 ms CPU (13%).
At month 7,382 the book held 47% fewer rows, with 78% fewer estate rows
(148,299 → 32,639). The last CPU window was 5.2% higher while WRS2's city
had 8.2% more people and 63% more sellers. The city still accumulated rows
and its late month still grew costly. A seller can have several price bands,
new offers, or protected debts. The sweep gives the measured fall for this
city. The gate measures the standard LongPlaytest yardstick separately.

The instrumented sources, JVM PIDs, and paired logs remain in target/wrs2/.
Neither run used a player save.

## Paired sweep of the reviewed pricing rule

After review, the laptop replayed the same fixture back to back on 97870b40e
and cf319079b through month 2,734. Both used the same advisor and model
classes outside HomeMarket, with main's HomeMarket classes overlaid in the
first JVM. Each time is the mean over the interval ending at the checkpoint.

| Month | People main / WRS2 | Rows main / WRS2 | Sellers main / WRS2 | CPU ms main / WRS2 | Wall ms main / WRS2 |
|---|---:|---:|---:|---:|---:|
| 129 | 1,722 / 1,722 | 135 / 135 | 135 / 135 | 139 / 137 | 173 / 165 |
| 229 | 2,542 / 2,542 | 167 / 167 | 167 / 167 | 107 / 110 | 119 / 123 |
| 429 | 5,691 / 5,691 | 187 / 187 | 186 / 186 | 103 / 102 | 114 / 116 |
| 629 | 9,762 / 9,762 | 230 / 230 | 226 / 226 | 107 / 111 | 143 / 124 |
| 729 | 12,406 / 12,406 | 184 / 184 | 181 / 181 | 103 / 105 | 117 / 112 |
| 929 | 10,403 / 10,403 | 815 / 815 | 746 / 746 | 146 / 145 | 179 / 164 |
| 1,129 | 6,132 / 6,130 | 705 / 707 | 637 / 639 | 164 / 159 | 186 / 194 |
| 1,229 | 6,206 / 6,208 | 472 / 472 | 404 / 404 | 193 / 196 | 231 / 225 |
| 1,234 | 6,193 / 6,195 | 472 / 472 | 404 / 404 | 197 / 203 | 207 / 220 |
| 1,734 | 7,710 / 6,876 | 8,135 / 14,948 | 941 / 878 | 193 / 215 | 226 / 248 |
| 2,233 | 6,388 / 6,423 | 20,941 / 19,060 | 932 / 789 | 190 / 196 | 220 / 249 |
| 2,234 | 6,385 / 6,420 | 20,866 / 19,113 | 932 / 787 | 203 / 94 | 202 / 215 |
| 2,734 | 6,542 / 5,859 | 32,901 / 12,239 | 1,035 / 726 | 199 / 151 | 232 / 195 |

Across months 1,735–2,734, mean simulation CPU fell from 195 to 174 ms
(11%). The interval ending at 2,734 used 24% less CPU with 10% fewer people
and 63% fewer rows. Earlier in that replay the changed city held more rows
and ran slower. The logs are target/wrs2/paired-sct-main.out and
target/wrs2/paired-sct-wrs2.out. Later checkpoints have prototype figures only.

## Checks

- HomeRowsCheck's new fixture was red against the original market, on the
  meeting and the resulting sale of its combined quantity. Green afterward
  (133 checks). With both rows aged into the band, the older price is kept
  to the bit, the two total one home, age is homes-weighted, claims survive
  reload, and the buyer's outlay equals what the sellers and creditors book.
  A fully fundable trader row whose debt exceeds its proposed meeting price
  keeps its own ask to the bit.
- RES5Check 143 checks green. The existing saves, floor, currency, exits,
  claims and no-rise laws still pass. The amended 120-month fixture
  witnesses both forms of repricing and checks them against every intake.
- Pick on c80f5dc72 returned 3, only HomePowerCheck's existing BTL1 premise
  (the advised House does not finish in the quoted month). All other picked
  harnesses passed. Fast returned 0, with zero firm Stale findings.
  The same pick on aeb8ee2a7 (PTW1) again returned 3 for that line alone.
  Fast again returned 0 with zero firm Stale findings.

## REV-WRS2

- P1, cumulative discount. Two successive meetings could move the same half
  home nine extra grid points each under a held quote. Section 12 reproduces
  both meetings on 57ea7c0bc, reloading after the first. The new rule keeps
  the first meeting and rejects the second. Merlo and Ortalo-Magné's English
  listings averaged 5.3% and 4.4% for their first and second cuts, or 9.47%
  compounded. Nine 1% steps are 8.65%, the largest whole number of steps
  within that figure. The model uses it as a cumulative limit on extra
  meetings. [Bargaining over Residential Real Estate, Table 4](https://www.econ.upenn.edu/sites/default/files/filevault/working-papers/04-020.pdf#page=13)
- P1, fresh intake. Section 13 joined a fresh half home to an older half
  home of the same ask, producing a row already averaging twelve months.
  57ea7c0bc cut its price to the older offer's on the first listing. The new
  rule kept the price on the ordinary schedule through month 11 and met the
  lower ask in month 12. The fixture reloads the book both after intake and
  after its first listing.
- P2, claims. Section 11 checks each basis, principal, rate weight, interest,
  fee, tax, owner cost and bank arrears against both opening rows plus the
  month's accrual. A mutant shifted 1.63451613547 from the common fee to the
  owner cost at the meeting. Both creditor checks failed while the buyer's
  outlay still reconciled. The original production claim transfer was correct.
- On 97870b40e (SCT1), HomeRowsCheck passed 153 checks and RES5Check passed
  144. The ten-harness pick returned 3 for HomePowerCheck's existing BTL1
  alone. Fast returned 0 with zero firm Stale findings.
- The first 80 had already finished on 57ea7c0bc when the hold arrived. It
  passed all ten hard criteria with 80 of 80 on the box against 0.9.324.
  Its result in target/ensemble/WRS2 is for the superseded pricing rule.
  The review mends require a fresh ensemble and gate.
- P1, intake after listing. Section 14 lists two TRADE asks from one seller
  and takes in another half home at the higher ask, in the order used by
  the closing. Both asks take the ordinary markdown that month. On
  0fdf65528, after reload, the first eleven actual listings were enough
  to meet the lower ask. The listing now credits the newest homes only
  if they were in it. The asks stay separate through eleven listings,
  and after another reload they meet on the twelfth with all the homes.
  HomeRowsCheck passed 159 checks and RES5Check passed 144. The ten-harness
  pick on 97870b40e again returned 3 for BTL1 alone. Fast returned 0 with
  zero firm Stale findings.
- REV-WRS2 gave the late trade mend at cf319079b a SHIP verdict.

## The 80

The final model at cf319079b finished all 80 runs on the gate box against
0.9.324. M1 passed with zero failed or unread money audits, and F1 passed
with zero LongPlaytest findings, across all five policies. The full score
passed 23 of 25 criteria, including all ten hard criteria. No criterion
changed verdict. All 16 AUTO2 cities reached 40,000 people at a median
month 758, matching the baseline median.

| Policy | Baseline median final population | WRS2 median final population |
|---|---:|---:|
| AUTO2 | 6,397,245 | 6,475,821 |
| ZERO_SLACK | 3,554,898 | 3,607,626 |
| ZERO_HOT | 4,784 | 4,784 |
| SHOCK | 59,608 | 59,608 |
| HIGH | 27,553 | 28,136 |

The baseline is [docs/ensemble/WRS2.md](../ensemble/WRS2.md). The full run
and score are in target/ensemble/WRS2-r3, with the box log in
target/WRS2-r3-80.txt. The same class snapshot resumed after SCW1's dry run.

## The first whole-suite dry run

The box ran c0d7af849 with main 97870b40e in
`/home/jerus/cbs/runs/cbs-gate-WRS2-FNrBjn85`. The suite finished 309
harnesses. HomeMarketCheck, HomeRowsCheck and RES5Check passed. In
SectorPictureCheck 9, the m29 steel town's kept redraw matched a freshly
built page exactly. Its earlier snapshot differed by 33 pixels. The two
red judges disagreed because a concurrent `memory:` line split the known
SectorStatementCheck failure header from its CKP2 assertion. The saved
log parser lost the association and counted that exit as new. No gate
rules or known reds were changed.

Two local replays ran Section 9 in the full harness order with Monocle
and software rendering. Main passed. WRS2 reproduced all 33 differing
pixels at m29, even between two paints with no redraw. A SHA-256 of the
ordered chain records, including its 94 ribbons' inputs, matched for
the steel town on both trees. The earlier m2427 city drew 143 ribbons
on main and 132 on WRS2. Holding one scene across snapshots gave the
same 33-pixel failure, and five paints of the unchanged scene never
yielded two adjacent identical snapshots. Moving steel first made steel
pass and shifted the discrepancy to three pixels in the young town.

★ Use the same two-paint capture on the initial pane, the kept redraw
and the fresh build. The old fixture already painted the initial pane
and the fresh build twice, but painted the redraw once. Every pair is
still compared pixel for pixel. The full named SectorPictureCheck on the
laptop passed with zero differing pixels in all three cities, again after
merging SCW1 (f643b8b17). Fast also passed after the merge, with zero firm
Stale findings. The probes and harness logs are in target/wrs2/ under
paint-* and dry-paint-*.

The dry's LongPlaytest recorded 145.6 ms CPU per month and 17.67 yardsticks
over months 2,000–2,400 with three suites sharing the box. With SCT1's
load adjustment that is 10.0% above its main baseline. The dry stopped
before the gate judged the cost.

## The second dry run and the cost diagnosis

The box ran ee79511c3 against f60888074 (0.9.326) in
`/home/jerus/cbs/runs/cbs-gate-WRS2-xcuLyYsf`. The suite finished in 1,873 s
with only known reds. Cost stopped the dry at 16.47 yardsticks (104.4 ms CPU
per month) against main's 13.72 (83.2 ms), or 13.92 at the dry's load. The
matched rise was 2.55 yardsticks, 18.4%.

Two pairs of named LongPlaytest checks then ran back to back on the box.
Both used the default seed and timed 400 single-month calls from 2,000
through 2,399. The first pair recorded JFR execution samples. The second
timed the major market phases directly with the simulation thread's CPU
clock. Both pairs compared main f60888074 with the reviewed market from
ee79511c3 on the same main sources. All four LongPlaytests passed.

| Measure | Main | WRS2 |
|---|---:|---:|
| JFR pair, CPU ms per month | 81.2 | 91.7 |
| JFR pair, yardsticks at WRS2's load | 14.44 | 16.59 |
| Phase pair, CPU ms per month | 74.2 | 99.0 |
| Phase pair, yardsticks at WRS2's load | 14.32 | 16.05 |
| Phase pair, HomeMarket CPU ms per month | 13.51 | 23.34 |
| Phase pair, buyer search CPU ms per month | 8.85 | 15.79 |
| Phase pair, rationing and closing CPU ms per month | 2.33 | 4.06 |
| Phase pair, all markdown CPU ms per month | 0.052 | 0.073 |
| Phase pair, new second meeting pass CPU ms per month | | 0.0015 |
| Mean market rows | 688.4 | 765.1 |
| Peak market rows | 3,381 | 6,074 |
| Mean population | 3,147,527 | 2,637,656 |
| End population | 5,337,853 | 3,701,222 |
| End market rows | 513 | 677 |
| Mean listings per month | 74.1 | 93.4 |
| Mean purchase asks after splitting across listings | 28,746.8 | 43,452.9 |
| Mean closed purchase rows | 16,211.3 | 19,760.2 |
| Homes sold over the 400 months | 71,030.5 | 87,918.2 |

The rise in the isolated runs was 1.73–2.15 matched yardsticks.
HomeMarket accounted for 1.17–1.18 of it in both pairs. The buyer search
accounted for 0.85 in the phase pair. The remaining rise is outside
HomeMarket. The JFR stacks include more work tracing and joining streets
in DistrictPlan, especially rankArrivals, pieces and wallJoinable, in a
city with fewer residential and industrial boxes at month 2,400.

The changed city completed 23.8% more home sales by volume. At main's
matched buyer search and closing cost per home sold, those extra sales
account for about 0.51 yardsticks. Even assigning main's entire market
cost in proportion to the additional sales gives 0.62 yardsticks.

★ A scratch trial reused mortgage-region boundaries, capped the offer
scan in price order and reduced repeated work in pro-rata allocation and
rationing. The month's market used 18.54 ms versus 19.80 ms in the earlier
JFR run, with the same city trace. The whole month measured 16.75 versus
16.59 yardsticks. The trial is dropped. The paired gains in KeptCheck
still stand. The standard cost remains over the margin.

The isolated box runs were `check-check.c2DKj8` and `check-check.x39kKJ`
for the JFR pair, `check-check.cleHeY` and `check-check.gmYBkX` for the
phase pair, and `check-check.RlM6L4` for the scratch trial. Copies are
under `target/wrs2/`. The latter trial used main's RES5Check fixture,
which still asserts the pre-WRS2 rule. The reviewed RES5Check passed in
the full suite.

## Buyer search follow-up

The changed city opened 25.8 affordability checks per shopper instead
of main's 22.9, with 93.4 listings a month instead of 74.1. More cells
shopped too, taking the window from 355,966 shoppers to 438,247. Across
the window, the pre-optimization WRS2 search made 11,299,688 affordability
checks and kept 2,907,692 offers. Main made 8,155,114 checks and kept
2,009,932. The larger kept sets and higher number of purchase asks
remain part of the changed city's market.

★ Index vacant offers by door and by price once. Each shopper checks
suitability once per door and reads its prices until four pass or the
smallest down payment exceeds its savings cutoff. The cutoff uses the
upper edge of the existing percentile test. Every price in that edge
still uses the existing closed form. A buyer that fails income at one
price still checks the next. The four-price cap includes shadows in
their original order. Tenants keep the original own-offer rule, and the
global score, price, occupancy and listing-order comparator still
decides the final choices. On WRS2 the index cuts affordability checks
to 10,508,995 (24.0 per shopper) and keeps the same 2,907,692 offers.

★ Reuse the shared boundary of adjacent mortgage regions when both
regions use the same probability tail. Screen an offer's affordable
tiers before allocating its full set of income cuts. Reuse mortgage
terms at equal prices and premiums at the month's amortization. Store a
request's tier shares together and allocate its tenant shares only when
it has a tenant-only offer. Keep split purchases by listing and tier in
their existing first-sale order. Ration the release of mortgages in
listing order before applying each listing's scale in one pass. No
floating-point sum was reordered.

The default traced LongPlaytest on `612fac60a` matched `0865a61dc` in
all eight trace CSVs by MD5. A scratch probe also hashed the ordered
purchase sequence, including the cell, trade, tier, listing index and
raw double quantity, at every month's search. Both runs gave
`253b24b8d646750105641a11b7b245ad`. HomeMarketCheck (1,723 checks),
HomeRowsCheck (159), RES5Check (144), PackageCheck and LongPlaytest
passed on the box. The trace runs were `check-check.Toh7oz` and
`check-check.EyqsXe`, copied under `target/wrs2/r4-exact-*`.

★ Verify the wall-plan lead in the timed call before keeping it.
`ec412120e` shared the ranked-building scan across pieces of one join,
and `c53999500` removed it from the batch. The counter measured zero
wall routes and zero rank builds inside the timed months on both trees.
The JFR stacks put those samples under LongPlaytest's layout snapshots
and ring report outside `simulateMonths(1)`. The plan replay repeats
work there, but the cache cannot pay down the month-cost gate.

The last uninstrumented pair on the box used default LongPlaytest and
the same data and seed. The run logs are `check-check.hVRLcD` on main
and `check-check.lrD1jj` on WRS2, copied under
`target/wrs2/r4-final-*`. Both passed. Main f60888074 used 78.3 ms per
month and 13.69 yardsticks. WRS2 612fac60a used 82.0 ms and 15.26
yardsticks. Sticks of 5.72 and 5.37 ms scale main to 13.42, so the rise
is 1.84 yardsticks at matched load. The sales content estimate remains
0.51 yardsticks. The pair is 0.66 yardsticks over content plus the 5%
margin. Another timed stack lead is `HouseholdBalance.cellByKey`
under HashMap's tree bins in the first pair.

## Household lookup follow-up

The first profiling pair has 56 WRS2 and two main timed samples with
`HashMap.TreeNode.find` below `HouseholdBalance.cellByKey`. Of those,
43 WRS2 and one main sample came from `BondMarket.cellOf` through
`OrderBook.submit` and the bond desk's capacity or settlement. The
other WRS2 samples came from HomeMarket's netting and trade passes
(seven), Exchange (three), and one each from `homeCell`,
`housingCensusCells` and `tradeHomes`. The bond desk was active in
46 WRS2 samples and 39 main samples when counting every stack with
both `cellOf` and `cellByKey`.

★ Test the bond lookup on both sides of the cost pair. AP9's
`10b2c541b` keeps the household's full participant name and uses
`bondCellIndex` for that lookup. The scratch merge `c1c7e97a0`
combines WRS2 `0e41257a8` and AP9 `59997b648`. The comparison
base is `59997b648`, which contains `f60888074`.

The 141 cell keys use settlement shape and income tier, with a
suffix for young cells, a separate retired tier form, and nine fixed
keys. All 141 have distinct Java string hashes. The original
HashMap insertion order puts at most four keys in any bucket,
including while it grows. Rebuilding the map in the fixture on the
laptop gave zero tree entries for both the bare keys and the full
bond names. A separate scratch probe read the actual `cellIndex`
in WRS2's unmodified simulation, after the clock at month 2,001
and every 20 months through 2,400. The same 141-entry map had zero
tree entries at all 21 observations. The laptop replay had a
different endpoint from the box profile. The sampled frames identify
the callers on the box, while the replay and key histogram leave
the appearance of the tree-bin frames unresolved. Logs for the
two probes are `target/wrs2/ap9-key-histogram.log` and
`target/wrs2/ap9-live-index.log`.

Both uninstrumented LongPlaytest runs used the default seed and the same
box reservation for months 2,000 through 2,400. Main with AP9
(`59997b648`, `check-WRS2.Q3Jo2C`) passed at 68.4 ms per month,
12.73 yardsticks and a 5.38 ms yardstick. WRS2 with the same AP9
(`c1c7e97a0`, `check-WRS2.vsOevQ`) passed at 78.0 ms per month,
14.54 yardsticks and a 5.36 ms yardstick. Main scales to 12.72
yardsticks at the WRS2 load. The rise of 1.82 exceeds the previous
sales content estimate of 0.51 and the 5% margin of 0.64 combined
by 0.67 yardsticks. AP9 leaves the cost stop in place. Both AP9
trees were scratch checkouts and the reservation was released at
the end of the pair. Local logs are in `target/wrs2/ap9-box-main`
and `target/wrs2/ap9-box-wrs2`.

## Rows and people in the yardstick city

The default gate replay finishes at month 2,405 with 513 → 677
for-sale cohorts (+32.0%) and 5,337,853 → 3,701,222 people (−30.7%).
The mean across the 400 timed calls is 688.4 → 765.1 rows (+11.1%)
and 3,147,527 → 2,637,656 people (−16.2%). The cohort peak goes from
3,381 to 6,074.

★ Observe each market stage in a scratch pair of LongPlaytest runs
on `f60888074` and `6e7159570`, using the default seed and extending
the same play to month 3,200. Both passed on the box as
`check-check.PXZvHK` and `check-check.lWOSc0`. The observed window
ends at month 2,400, reproduces the earlier window's mean row and
population counts, and matches the saved WRS2 population trace
through month 2,401. The longer run takes a different final skip,
so its month 2,405 is a continuation of the extended replay.
The probes and outputs are under `target/wrs2/findings.py` and
`target/wrs2/findings-{main,wrs2}/`.

| Mean over the 400 calls ending at months 2,001–2,400 | Main | WRS2 |
|---|---:|---:|
| Cohorts at the market's opening | 690.9 | 765.0 |
| Cohorts after intake and listing | 1,921.5 | 2,683.8 |
| Cohorts after sales and before markdown | 689.2 | 769.6 |
| Distinct cohort keys after ordinary markdown and the WRS1 cap | 688.4 | 766.8 |
| Final cohort rows | 688.4 | 765.1 |
| Seller groups (kind, cell, dwelling class and insured) | 558.4 | 645.7 |
| Default rows at close | 241.0 | 294.0 |
| Trade rows at close | 171.4 | 193.7 |
| Estate rows at close | 260.1 | 259.4 |
| Outbound rows at close | 16.0 | 18.0 |

The additional default and trade rows account for 75.4 of the
76.7 extra rows per month. The book starts with more rows, adds
more at intake, and closes more in the sale. The listing wait
applies to the extra markdown only. Ordinary sales, markdown,
and equal-price meetings still run. The extra meeting removes
676 row occurrences on nine calls, an average of 1.69 per
timed month. Rows per seller group, calculated from the two
means, fall from 1.23 to 1.18, while seller groups grow by 15.6%.
In the original phase pair the city sold 71,031 → 87,918 homes
in the window. Real Estate accounted for 24,293 of the additional
sales, while estate and outbound sales fell by 2,585 and 5,341.

WRS2 is below main on 155 of the 400 calls. The longest such
stretch is months 2,132–2,184. It is below main on only 24
of the last 200 calls. The extended replay shows no lasting
crossover through month 3,200.

| Month | Main rows | WRS2 rows |
|---|---:|---:|
| 2,000 | 1,532 | 654 |
| 2,200 | 313 | 508 |
| 2,400 | 527 | 722 |
| 2,700 | 1,207 | 1,765 |
| 3,000 | 1,183 | 4,937 |
| 3,200 | 1,680 | 2,966 |

The small Danzik city from KeptCheck follows another path. The
reviewed replay first shows a fall below main between checkpoints
1,734 (8,135 → 14,948 rows) and 2,233 (20,941 → 19,060).
At 1,734 both cities had about 645–649 homes for sale. The
extra rows were concentrated in the combined outbound, spare and
trade group (2,267 → 10,182). Above-quote rows were 163 → 4,782
there, then 8,785 → 4,770 at 2,233. The swing in above-quote
rows explains 8,634 of the 8,694-row swing between checkpoints.
By 2,734, WRS2 held 12,239 rows to main's 32,901. The sparse
checkpoints leave the exact crossing month in this replay open.

### Population and the ensemble

In the default seed's 400-month window, arrivals fall from
5.679 million to 3.933 million and departures fall from
4.959 million to 3.869 million. Net arrivals drop from 719,451
to 64,420, and births less deaths fall from 2.408 million to
2.050 million. Mean jobs go from 1.372 million to 1.153 million,
and mean comfortable housing capacity from 3.93 million to
3.36 million. Migration reads both in its target, which falls
from a mean of 3.59 million to 2.99 million. Its rent
affordability multiplier is 1.000 on both paths throughout
the window. In the original gate-length logs, net arrivals
from founding fall by 1.131 million, about 69% of the
1.637 million population gap at month 2,405. Existing
resident home purchases are recorded by seller kind. The
logs have no sale-to-newcomer measure.

The unpaired ensemble comparison uses the 16 runs per policy
from WRS2 `cf319079b` and the official 0.9.324 PTW1 archive
(`a12e02f09`). The WRS2 folder is `target/ensemble/WRS2-r3/`.
The baseline CSVs are under
`/home/jerus/cbs/tools/a12e02f09a04819e796cf5b52c6f7fda277b6f60/target/ensemble/PTW1/`.
The policy runs have different lengths, so the full window
has 16 observations on each build.

| AUTO2 month or per-run window average | Baseline median | WRS2 median | Change |
|---|---:|---:|---:|
| 2,000 | 3,328,678 | 3,494,268 | +5.0% |
| 2,100 | 3,697,995 | 4,012,186 | +8.5% |
| 2,200 | 4,353,473 | 4,397,546 | +1.0% |
| 2,300 | 4,937,256 | 5,431,476 | +10.0% |
| 2,400 (end) | 6,397,245 | 6,475,821 | +1.2% |
| Mean over 2,000–2,400 per run | 4,448,170 | 4,687,719 | +5.4% |

The interquartile range of the AUTO2 window means is
3.972–5.100 million on the baseline and 4.032–6.263 million
on WRS2. Their full ranges are 3.215–7.267 million and
3.186–7.267 million. At month 2,400 the full ranges are
4.634–10.141 million and 4.982–10.141 million. WRS2's
population medians are higher at all five checkpoints.

| Other policy | Final month | Baseline median | WRS2 median |
|---|---:|---:|---:|
| ZERO_SLACK | 2,040 | 3,554,898 | 3,607,626 |
| ZERO_HOT | 402 | 4,784 | 4,784 |
| SHOCK | 840 | 59,608 | 59,608 |
| HIGH | 720 | 27,553 | 28,136 |

ZERO_SLACK has a median per-run mean of 3,425,652 → 3,528,826
over its observed part of the window (2,000–2,040). The
ensemble CSVs record population, peak population and rent.
Cohort rows, home sales and migration are unobserved, so the
80 cannot date a row crossover or attribute population changes
to a particular housing flow.

**The batch misses its purpose in the gate window.** The
local meetings shrink some sellers' books. The resulting
city carries 11.1% more rows on average while serving 16.2%
fewer people. Its extended replay still carries more rows
after month 2,700. The saving observed in KeptCheck belongs
to that different city.

## For the manual

Estates, departing households, lenders and households selling an extra or
previous home can combine old unsold offers below the market. Once all the
homes in an offer have been listed for a year, it can take the lowest price
within its seller's discount band. A home put up at a closing is first listed
the following month. Meetings have a cumulative discount limit. A household's
debt can keep its price separate.
