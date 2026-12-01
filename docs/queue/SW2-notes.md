# SW2 — the water works first on the city's own crews while water is short: notes

Built by Claude (SW2, headless, started by the orchestrator) on batch/SW2, cut
from origin/main 0.9.235 (GB7 merged, 2006d58fe). The brief is QUEUE.md's SW2
row (SW1 notes 1 and 7). Drivers, traces and mutations are in target/sw2 on
this PC, not committed.

## 1. The brief's account against the source

Right: no rule put the city's water works ahead of its other sites, and the
crews' rule (BuildingManager, EVERY BUILDING GETS THE CREW IT CAN USE) gave a
works its crew's share of the city's month. The seeds named are paths of older
models (0.9.205, 0.9.199, 0.9.229), so the wait was measured on today's main
(0.9.235, 2006d58fe, ZERO_HOT, 402 months, seeds 0-15; classes and the world's
data as the ensemble reads them). Of sixteen seeds four are short with a works
of the city's on site, and one more thing is true of them than the brief says:
the crews' rule already gives the works most of the city's own month. The
private builders' orders hold the rest of the crews.

| seed | months short with a works on site | served | the works a month, of the city's points | of all the builders did | who had the rest of the city's | private, a month |
|---|---|---|---|---|---|---|
| 3 | 8 (m306-313) | 40-41% | 1,106-1,296 of 2,612-3,271 (41%) | 29% | power works 942, roads 767 | cement 1,013, retail 145 |
| 5 | 15 (m286-300) | 39-44% | 2,267-3,409 of 2,891-4,046 (81%) | 72% | power works 690 | retail 317 |
| 6 | 25 (m335-359) | 37-91% | 1,360-2,036 of 2,005-3,811 (60%) | 14% | power works 1,043, police 92 | heavy industry 4,146, cement 3,723, others 970 |
| 7 | 11 (m300-310) | 33-35% | 2,915-6,234 of 3,812-9,643 (73%) | 37% | power works 1,359 | heavy industry 4,326 |

No player's order in any of them. The other twelve seeds' short months (54 to
223) have no works on site at all: the auto-builder had none ordered, which is
SW3's threshold, and this batch changes nothing there (their runs are the same
to the byte, section 3). SW1's recorded waits agree in kind: 0.9.205 seed 6
1,450-2,540 of 8,500-9,290 a month; 0.9.199 seed 15 103-236 of 595-1,124; 0.9.229
seed 6 1,173-1,600 of about 5,000.

On main's 0.9.238 (FC3, 0.9.237, moved every path), the same sixteen seeds:
three are short with a works of the city's on site, and one of section 1's four
(5) is among them.

| seed | months short with a works on site | served | the works' share of the city's points | of all the builders' | opened |
|---|---|---|---|---|---|
| 4 | 26 (m372-397) | 36-43% | 41% | 24% | m398 |
| 5 | 6 (m298-303) | 42-43% | 48% | 35% | m315 |
| 13 | 13 (m353-365) | 37-38% | 76% | 62% | m366 |

What a strict rule can do at the most is the city's own share of the month: the
26-72% of it the private orders take stays theirs by the brief.

## 2. What was built

`BuildingManager`, banner "THE WATER WORKS FIRST WHILE WATER IS SHORT": while
water is short, as last month settled it, the city's own water works on site
are served first out of the city's share of the crews, after the death care and
any depots served first. Only the buildings that would cover what is short, at
what one more would treat (`BuildAdvice.treats()`, the advice's unit before the
fresh water's limit), the fresh works no more between them than the fresh water
left, and only those points; what a works owes past them shares the rest by the
crews' rule; every other owner's slot is the rule's to the bit. The plan (`Plan.waterFirst`, `line()`), the city's
order, the advance (`planned`), the one wait (`handOn`, `handWait`, `firstWait`,
`joined`, `siteUnitMonthsAfter`, `siteStamp`) all read it, a quote in the order
the sites stand in once the order is placed (`citySiteKeysWith()`). What it reads
is `WaterSettled`, struck by `Game` once the month's services settle and saved
(`DataSave.waterSettled`; no format change), handed over by `setWater()`. The
construction page's line is in the warning colour while the rule is on and its
(i) has a paragraph. `LongPlaytest` counts and prints "water works first".

## 3. Measured: strict or a share

With the hook set to read no shortage, the same classes play main's month to the
byte on 6 of 6 seeds compared (csv and trace; the gate box and this laptop agree
too). With the rule, the twelve seeds with no works on site while short are the
same to the byte. The four others:

| seed | main | strict (shipped) | half of the city's month, the rest by the rule |
|---|---|---|---|
| 3 | short 8, works opened m333 | short 8 (mills closed), opened m329 | short 8, opened m332 |
| 5 | 15, m301 | 12, m298 | 15, m301 |
| 6 | 25, m360 | 10, m345 | 15, m350 |
| 7 | 11, m311 | 9, m309 | 10, m310 |

Strict starves the city's own other sites and nothing else, while it is on:

- power: no worse in any seed (served 0.88 and 0.88 in seed 5 for its 13 months;
  0.77 and 0.76 in seed 6, where it was short before the rule; not short in 3 and 7).
  After it, seed 5's served is 0.89 against 0.96 for 24 months with 20% more GDP.
- streets: 0.81 against 0.91 in seed 3 for its nine months (1.00 both after).
- police: 0.11 against 0.52 in seed 6 for its eleven months (a station's points
  held back), then 1.00 and 0.93.
- schools, care: 0.5 points of a high school in seed 6 after it; no other moved.

A share of a half is nearly main's, because the rule gives the works over half
already (81% in seed 5): it has only the 20% to 60% left to move. The whole of the
city's share is chosen: it is the only one that shortens the wait in all four, by
3 of 15, 15 of 25 and 2 of 11 months (seed 3's was ended by its mills, not its
works: they opened 4 months sooner than main's).

Again on 0.9.238, with the review's mends (the box; main's own classes, the rule
off, strict, half; 402 months, sixteen seeds): the rule off plays real main's
0.9.238 to the byte, csv and trace, on 16 of 16; with the rule 13 of 16 are the
same to the byte. 0.9.237's and 0.9.238's strict runs are the same.

| seed | main | strict (shipped) | half of the city's month |
|---|---|---|---|
| 4 | short 26, works opened m398 | 13, m385 | 16, m388 |
| 5 | 6, m315 | 6, m315 | 6, m316 |
| 13 | 13, m366 | 10, m363 | 13, m366 |

Seed 5's six months ended with its demand (18,339 units asked in m303, 6,746 in
m304), not its works, which opened in m315 either way. What strict starved there:

- seed 4: its police station was held back longest (opened m401 for main's m385,
  m397 at half), served over the thirty months
  from the rule's first (m372-401) 0.12 strict, 0.25 at half, 0.61 on main, and
  general care 0.92, 0.95 and 0.995; against water at 0.75, 0.69 and 0.47, and GDP
  a month of 5,087, 5,060 and 4,147. Power unchanged.
- seed 5: streets 0.80 against 0.92 for its seven months.
- seed 13: power 0.97 against 0.99 for the 24 months after.

The call stands: half is nearly as hard on the station and gives seed 13 nothing.
It is a months-long priority with a cost, and a player's order ends it.

## 4. Calls and their reasons (★ a design choice)

1. ★ Strict: section 3.
2. ★ After the death care and the depots, not before: the death-care rule's
   arithmetic stays to the bit (`applyDeathCareFirst()` is `applyCityFirst()`
   with no works), and a depot raises every site's month, the works' included.
3. ★ Never with the player's order set, where the death care heads the player's
   order: the brief's "must not override an explicit player order". There is no
   pause in `ConstructionControl`; a site being cancelled does not go first.
   An arrow on the page moves the works from the top the rule put it, which sets
   the order and ends the rule (it is not in `cityOrderFirst()`, the part the
   arrows keep within). Reset brings the rule back.
4. ★ Only the works that cover the shortage, so three plants on site do not
   swallow a large month; the threshold is the shortage, not a margin, so a town
   short by 1% builds a works first and one short by nothing does not.
5. ★ A works that would add nothing is left alone: no staff, no fresh water
   left, no coast. No staffing rule of its own beyond the advice's unit.
6. ★ Read from last month's settlement: the services settle after the sites
   advance, so this month's shortage is next month's rule; since the review a
   saved record of it (`WaterSettled`), not the utilities' totals, which a load
   strikes again. The first works' quote and the second's agree with the plan
   that follows.
7. ★ The hook's null (a bare manager in a harness) reads no shortage, so every
   harness that has no Game plays what it played.
8. The brief's "the card or the inbox says when it acts, as death care's does":
   death care's says it on the construction page's line and nowhere else; so does
   this. No inbox notice is added.
9. The unregistered, throwaway probe `Sw2ProbeCheck` ran the traces on the gate
   box from a detached worktree (removed); the laptop was at 85-88% committed. No
   file of it is in the branch. The box ran main and the strict rule; the half
   ran on the laptop (a dry run took the box). The second measure's two worktrees
   (this branch, and main at 0.9.238 for its own classes) ran on the box, and are
   removed.

## 5. The checks

`WaterFirstCheck` (10 sections) on WaterStaffCheck's short town: served 24% of
26,079 units, one plant of 44,000 points on site beside two universities, twelve
schools, six roads and 600 landlords' houses. The plant opens in month 9 with the
rule and month 31 without (main's: red on main by 22 months; the works' wait at
the start is 23.1 months against 113.7, short all the while); every other owner's
site the same to the bit; money audited every month (worst residual 5.6e-13).

The counterfactual's bound: the twin's works has its crew's share of the month,
753 points in the first of the 44,000 it owes, and that share only grows as the
sites beside it finish, nothing being ordered in the town but by the fixture. So
it opens within 44,000 / 753, 59 months, and one more for the month it opens in;
it opens in 31, because the houses and the schools were done by then.

Mutations, each red (assertions): rule off 49, order ignored 6, every plant first
17, the room ignored 11, cancelling ignored 2, no plan in the advance 5, the wait
after an order not read 1, the depot's path without it 1, the hand's path 14; and
the review's: the reading live 5, not saved 8, saved and not restored 7, not
struck at the month 12, an older save not struck 1, the fresh water not spent 4,
the sea's spending it 1, a works' share of it not held to it 7, no limit 15, the
quoted site at the order's end 11.

Named harnesses on this branch (0.9.238 merged, a522e6f03's code; the box and
the laptop, whichever was free): WaterFirst, DeathCareFirst, BuildersFirst,
ConstructionControl, WaterStaff, AutoBuild, Water, EssentialWorks, WorksFinance,
SaveFile, ForeignCrews, ConstructionTrap, GapOrder, FoundingYard, BuildAdvice,
BuildCard, BuildingData, Stale, AskProceeds: exit 0. Again on c74a9e516 (the second
look's mends; the laptop, one harness at a time), those and PowerPlan, PowerWires,
PowerPlants, NewUnit, KeptCheck and LongPlaytest whole, 25: exit 3, KeptCheck's two
reds main's (HT1-H: the played city's nonrepeating blocks, and the Profit page's
policyRow), one path assertion of AutoBuildCheck observed. LongPlaytest passes:
water short at the end of 209 months, a works of the city's on site in 20 of them,
served first in 22 (m537 to m998), 181,182 points over their crews' share.

With ARL1 and main 0.9.239 (PL1, GB8) merged (a35da2760), 18 of them and ER1Check:
exit 0, one path assertion of AutoBuildCheck observed.

## 5b. The review (REV-SW2 at 8f1826fa7): four findings, all stood

1. P1, the hook read the utilities' recomputed totals: mended. The reading is
   `WaterSettled`: what was short, the share served, the fresh water left and
   what one more works of each kind would treat, struck in
   `finalUpdateEconomy()` once the services settle, in `DataSave` (nothing saved
   carried it: the history's water ratio is rounded to four places and clamped at
   one, and `PowerState.pendingWater` has the served and not the asked), restored
   before the rebuild; a save without it is struck off the rebuilt services. Not
   only the shortage: what one more adds read the live fresh headroom, which a
   purchase and a load move too. WaterFirstCheck 9: a town caused to be held to
   its fresh water and short, a plant of its own on site adding nothing; lakes
   bought past what its plants would treat; the purchase moves nothing; saved and
   loaded, its services read 18,768 short and 13,641 left against the month's
   33,144 and none, and the settled water, the works first and the month's plan
   are the same to the bit; so after the services are struck again by hand, a
   quote, and a second save and load; its next month settles the lakes and the
   plant goes first in both. SaveFileCheck holds the field's own round trip.
2. P1, a quote's order: mended. `citySiteKeysWith()` is the order once placed: a
   building standing at its stack's place, one the city has none of after every
   stack, a demolition last, and one whose stack is another owner's (or partly
   abroad) not the city's at all. `handWait()` and `firstWait()` read it, so the
   quotes, `siteUnitMonthsAfter()` and the plan are one; the death care's and
   the player's order's too, whose quotes were wrong the same way. WaterFirstCheck
   3 (`oneOrder()`): a fresh plant and a desalination plant, each quoted
   beside the other on site, standing before it and new after it, with a depot
   first and without, and a cemetery beside a crematorium: the quote, the other's
   wait and the University's are what they are once placed.
3. P1, the fresh limit spent again and again: mended. `worksToCover()` holds the
   fresh works of whatever kinds to the fresh water left between them. The
   finding's figures are a check, from a town caused to have 9,908 left of 19,816
   short, with a month (148,000 points of the city's) which builds one fresh
   plant and the desalination plant: the second fresh plant, which would add
   nothing once the first is built, is not served before the sea's; the arithmetic with two fresh kinds (the data has one) in section 1.
4. P2, the counterfactual: it must open, half as long again after the rule's or
   later, within the bound above, short all the while.

## 5c. The second look (REV-SW2-C at 8ac5e32e4)

1. P1, a power plant's quote lost its build time (PW2) while the rule was on:
   mended. `cityOrderWait()`'s hand and first-group waits are floored by
   `floorWait()`, as `siteMonths()` floors them once placed, and so for the
   player's order, the dead and the depots, which were main's hole; the hand's and
   the first group's branches of `siteUnitMonths()` and `siteUnitMonthsAfter()` by
   `unitFloor()`, its units' own points over the site's pace, the preparation left
   to the crews (so on a site with preparation owed it is under the rule's branch's
   `waitWith() x points / owed`, which counts it). WaterFirstCheck 3 (`theFloor()`):
   a Wind Farm (36 months; the town's year does not know the Diesel Station of 1910)
   beside the works, in a player's order, behind the dead and behind a depot, in a
   month in which the crews would stand it in 6 to 11 months: quoted 36.0, placed
   36.0, its one building 36.0, the first of two 18 at the least. Not moved:
   `siteUnitMonthsAfter()`'s rule branch, which has no floor on main either and is
   read in every month of every city (the trace would move where water is not
   short): SW4, queued by this ship file, with `restartWait()`/`siteMonthsWith()` and
   `handWait()`'s capped sites.
2. P3: an order's preparation is served first with its buildings (`waterFirst(...)`,
   and less of a restarted shell's), so a works on a foothill is quoted as placed;
   WaterFirstCheck 3 (`prepared()`), the first and beside one that covers the shortage.
   Its SHIP's P3 (a negative extra is the whole order's: the equipment left off, R1e),
   mended in the merge: the buildings covered take their own share of it, a
   restarted shell's points built stay the site's; three ordered or restarted, one
   covering the shortage, are in `prepared()`.
3. P3: a settled water that is not whole (short, a works' id without its figure, a
   figure that is none) is struck off the services; `treats` is finite.
   WaterFirstCheck 9 and SaveFileCheck.
4. P3: a works added to a site being cancelled, quoted and placed (`cancelled()`).
   It found one more of its kind: a works quoted which would not go first (none of
   the fresh water left, or its site being cancelled) was timed by the hand's
   arithmetic, which has no capped site in it, and placed by the rule's, which has;
   `joined()` asks whether the works would go first in the order it would stand in.

The floors are main's in months the rule is off (a depot first, the dead, a
player's order), so the sixteen seeds were played again on c74a9e516's code (the
box, 402 months): rule off is still real main's 0.9.238 to the byte, csv and trace,
16 of 16, and the rule on is section 3's to the byte, 16 of 16.

Mutations, each red (assertions): no floor in the hand's quote 6, the first group's
2, a unit's by the hand 9, by the first group 3, after an order by the hand 9, by
the first group 3, the pace without the second one ordered 4; the preparation left
out of a quote 2, of a wait after an order 10; a cut save not struck 1; the works
that would not go first timed by the hand 1; and the merge's: the equipment left off
taken whole 2, a shell's points shared out as an order's 1, neither read 8.

A note on main, not this batch's: a purchase of land between a month and a save
moves the water the loaded town's sectors are served in its first month (the
rebuild strikes the services on the land owned then); in the test's town its next
month settles 0.4% less short than the town not loaded. The rule no longer reads
it.

## 5d. The ensemble (80 runs, c5b1f84ab, with ARL1 and PB1)

On the gate box, 16 seeds by 5 policies, 80 of 80 complete, none short or missing;
scored against docs/ensemble/0.9.239.md (the orchestrator's: MWT1, 0.9.240, moves no trace).
The table is docs/ensemble/SW2.md. Hard criteria 10/10: no month of any run failed
the money audit (M1) and no run has a LongPlaytest finding (F1), under any policy; the
runs equal their AUTO2 twin before the switch 64/64. It passes.

| criterion (info but M1, F1) | 0.9.239 | SW2 with ARL1 | verdict |
|---|---|---|---|
| M1 the money audit, F1 a finding (all five) | 0, 0/16 | 0, 0/16 | pass (hard) |
| A1 AUTO2 inflation m240-end | 2.89% | 3.04% (6 of 16 in the band) | PASS to FAIL |
| A2 AUTO2 longest spell over 10% | 20 m | 24 m | FAIL both |
| S1 ZERO_SLACK excess | 2.65% | 2.89% (16/16 within) | pass |
| H2 ZERO_HOT after the autopilot is back | -1.48% | -1.13% (14/16 below) | pass |
| K1, K2 SHOCK | 17.80%, 2.68% | 17.62%, 3.44% | K2 PASS to FAIL |
| R1, R2, R3 HIGH | -2.63%, 0.46, -2.05% | -3.02%, 0.67, -2.47% | R2 FAIL to PASS |
| T1 AUTO2 to 40,000 people | 16/16, m614 | 16/16, m614 | pass |
| T2 final population: AUTO2 | 7,565,202 | 6,918,400 | pass |
| ... ZERO_SLACK | 5,747,831 | 4,894,742 | pass |
| ... ZERO_HOT | 16,621 | 11,468 (6,180 to 20,512) | PASS to FAIL |
| ... SHOCK | 198,361 | 170,922 | pass |
| ... HIGH | 75,056 | 61,681 | pass |

**All four changed verdicts are info. The final populations are lower under all five
policies; in the two an arm was run for (ZERO_HOT, AUTO2) the cause is ARL1's, measured.
ZERO_SLACK, SHOCK and HIGH are the same direction and were not armed.** The arm: c5b1f84ab's source with
`-Dplaytest.servicing=interest`, which is main's borrowing rule (ARL1's own switch; PB1
is bounds only), on the same box, 16 ZERO_HOT and 16 AUTO2 seeds. Each seed's population
at the end, main 0.9.239 (PL1's runs, 58cf13ef4, kept on the box), SW2 with ARL1 (the 80)
and the arm:

| seed | ZERO_HOT main | both | interest | AUTO2 main | both | interest |
|---|---|---|---|---|---|---|
| 0 | 9,125 | 6,180 | 9,125 | 6,227,065 | 3,086,452 | 7,271,015 |
| 1 | 12,221 | 7,029 | 12,221 | 6,242,286 | 8,855,102 | 13,011,351 |
| 2 | 16,486 | 9,602 | 16,486 | 10,119,793 | 7,913,184 | 9,573,605 |
| 3 | 10,492 | 10,443 | 10,946 | 7,497,005 | 7,866,099 | 6,820,493 |
| 4 | 8,155 | 9,164 | 8,155 | 9,247,651 | 5,898,206 | 8,088,899 |
| 5 | 18,886 | 12,494 | 18,484 | 8,537,002 | 10,604,784 | 7,016,022 |
| 6 | 18,561 | 19,897 | 18,561 | 11,700,427 | 5,728,081 | 7,451,279 |
| 7 | 19,226 | 19,226 | 19,226 | 7,162,270 | 6,824,954 | 7,846,197 |
| 8 | 11,325 | 8,332 | 11,325 | 8,586,324 | 6,824,559 | 8,744,814 |
| 9 | 21,372 | 14,449 | 21,372 | 6,041,669 | 8,602,516 | 7,740,255 |
| 10 | 12,626 | 8,102 | 12,626 | 6,434,582 | 7,011,847 | 7,603,655 |
| 11 | 17,215 | 19,746 | 17,215 | 7,284,775 | 5,894,362 | 8,615,696 |
| 12 | 14,195 | 17,583 | 14,195 | 6,463,370 | 5,761,525 | 7,087,769 |
| 13 | 18,157 | 18,126 | 17,363 | 8,021,500 | 4,802,977 | 7,321,997 |
| 14 | 18,186 | 9,884 | 18,186 | 12,959,318 | 9,300,310 | 10,027,306 |
| 15 | 16,756 | 20,512 | 16,756 | 7,633,400 | 11,646,871 | 11,778,712 |
| median | 16,621 | 11,468 | 16,621 | 7,565,202 | 6,918,400 | 7,793,226 |

| the change | ZERO_HOT median | paired ratio | AUTO2 median | paired ratio |
|---|---|---|---|---|
| SW2 (and PB1) alone, main to the arm | +0.0% | 1.000 (13 of 16 equal, 2 lower, 1 higher) | +3.0% | 1.057 (7 lower, 9 higher) |
| ARL1 alone, the arm to both | -31.0% | 0.845 (1 equal, 9 lower, 6 higher) | -11.2% | 0.820 (13 lower, 3 higher) |
| both, main to the 80 | -31.0% | 0.866 (10 lower, 5 higher) | -8.5% | 0.850 (10 lower, 6 higher) |

SW2 alone leaves ZERO_HOT's median where main has it, and moves the three seeds it moves
at 0.9.238 too (3, 5 and 13; at 0.9.238 they were 4, 5 and 13). Every AUTO2 seed differs from main under either arm, and for SW2 alone 7 are lower and
9 higher: no direction in it. ARL1's
notes foretold it (section 4): "It slows the 1900 city", 480,000 people at m1200 become
108,000, 15% fewer at m2400, because the test player's servicing test refuses a village
the principal of its bonds; but they say one pair is a reading and not an effect. The
ensemble's AUTO2 and ZERO_HOT say the same direction over 16 seeds each.

A1 (AUTO2's inflation from m240, 2.89% to 3.04% against a band of 1% to 3%, 6 of 16 in
it) is **not ARL1's**: the arm without ARL1 fails it too (2.99%, 8 of 16 in it), and the
arm also fails A3 on one seed's spell of 12 months against "< 12" (the 80 does not). K2
and R2 are not attributed to either. None is a stop (info), and none was chased.

## 5e. The ensemble again, on the merge (80 runs, dd9d91f43, main 0.9.242)

Main d30eb32ed (0.9.242: MKR2, OX2, AP10, NGR1, LPM1, FO2, BMD1, UX5, MWT1) merged;
the 80 are the baseline that ships, docs/ensemble/SW2.md, scored against
docs/ensemble/0.9.242.md (MKR2's, ab921334d, renamed at its ship). 80 of 80, hard criteria
10/10: M1 0, F1 0/16, under all five policies. Two info verdicts moved against it: AUTO2 A3
FAIL to PASS and HIGH T2 PASS to FAIL; A1 (AUTO2) fails in both.

| criterion | 0.9.242 | SW2 with ARL1 | verdict |
|---|---|---|---|
| M1, F1 (all five) | 0, 0/16 | 0, 0/16 | pass (hard) |
| A1 AUTO2 inflation m240-end | 2.88% | 2.92% (11 of 16 in the band) | FAIL both |
| A2 AUTO2 longest spell over 10% | 21 m | 22 m | FAIL both |
| A3 AUTO2 deflation spell | 13 m at most | 11 m at most | FAIL to PASS |
| S1 ZERO_SLACK excess | 2.79% | 2.61% (16/16 within) | pass |
| K1, K2 SHOCK | 17.88%, 2.56% | 19.40%, 2.61% | pass |
| R1, R2, R3 HIGH | -2.91%, 0.46, -3.06% | -2.74%, 0.31, -2.66% | R2 FAIL both |
| T1 AUTO2 to 40,000 people | 16/16, m590 | 16/16, m624 (latest 1,150) | pass |
| T2 final population: AUTO2 | 7,278,895 | 7,619,944 (1,213,035 to 13,243,531) | pass |
| ... ZERO_SLACK | 5,081,386 | 5,065,058 (263,001 at least) | pass |
| ... ZERO_HOT | 14,697 | 12,973 | pass |
| ... SHOCK | 184,656 | 156,188 | pass |
| ... HIGH | 82,142 | 55,488 | PASS to FAIL |

**Its lower tail is ARL1's, measured by the same arm on dd9d91f43**: 16 seeds each of
AUTO2, ZERO_HOT and HIGH with `-Dplaytest.servicing=interest`, the rest the same source.

| the change | AUTO2 median | ZERO_HOT median | HIGH median |
|---|---|---|---|
| SW2 (and PB1) alone, main 0.9.242 to the arm | +1.5%, 9 lower, 6 higher, 1 equal | +0.0%, 15 of 16 equal (seed 6, 0.91) | -4.0%, 6 lower, 8 higher, 2 equal |
| ARL1 alone, the arm to the 80 | +3.2%, 8 lower, 8 higher | -11.7%, 9 lower, 6 higher | -29.6%, 11 lower, 4 higher |
| the final populations of the seeds that lag: 1 / 3 / 7, main | 7.19m / 6.97m / 7.19m | 20,107 / 9,773 / 24,040 | 60,355 / 38,913 / 80,285 |
| ... the arm (SW2 alone) | 8.05m / 8.29m / 6.41m | 20,107 / 9,773 / 24,040 | 60,052 / 37,624 / 80,935 |
| ... both | 4.44m / 1.21m / 3.63m | 21,122 / 6,525 / 15,205 | 11,011 / 9,153 / 13,620 |

HIGH's T2 fail is ARL1's: SW2 alone has 78,838, which the threshold (61,607) passes.
Seeds 1, 3 and 7 lag under AUTO2 (0.55, 0.15 and 0.57 of the arm's) and HIGH (0.18, 0.24
and 0.17, with 2 and 4 at 0.37 and 0.21), and SW2 alone leaves these three where main has
them. Seed 3's AUTO2 run is equal to main's at m60 and parts by m120 (debt 2,052 on main,
147 here); it reaches 40,000 people at m1137 against m699, and in the months read (m60 to
m1600) every one is fully served with water in both, so the rule had nothing to act on:
that is what ARL1's notes describe (a bond refused at m119), read here from the debt and
not from the refusals. The arm's
medians are not all lower: AUTO2's is +3.2% for ARL1 alone, where the pre-merge arm (5d)
had -11.2%, so **AUTO2's median effect is not a direction, and the tail (three seeds) and
ZERO_HOT and HIGH's medians are**. ZERO_SLACK and SHOCK were not armed (seeds
1, 3 and 7 are among their low ones too).

## 6. For SW3 (next in the queue, not this batch's)

HW1's threshold decides whether a works is ordered at all. Read at the works'
opening it would order earlier, so more short months will have a works on site
and the rule acts in more runs: the twelve seeds of section 1 are the ones it
would move. SW3's measurement should read this rule with its own.

## 7. For the manual

- Construction, the crews' rule: while the city has less water than it asks for
  and no order is set, the city's water works that would cover it take the city's
  share of the crews first, after any death care and depots served first. Other
  owners' sites keep their crews. An order set by the player is the player's.
- The construction page's line while it is on: "Water works first while water is
  short: N% of the water asked is served, so the water works that would cover it
  take the city's crews before its other sites."

## 8. The dry run

At 491e7e611 on d30eb32ed (0.9.242), ALL, on the box, 2003 s:
/home/jerus/cbs/runs/cbs-gate-SW2-TReb3Lcj, exit 1. 277 harnesses, 262 pass; the 15 red
are main's known reds but one new set, PriceLevelCheck's three lines, "h.fundValue /
h.fundPutIn / h.fundTakenOut is N at the factor and R at today's prices" (section 8, the
played city). No rerun: the child alone was run at both price levels, on this branch's
classes and on main d30eb32ed's built in scratch, on the laptop.

- The fund is zero in every month through m27 in both cities. The harness compares the
  twins through m27 and no further: seven same-level pairs of its nudged cities part at
  m28, and in MKR2's kept 0.9.242 run seven part there too (read off its log).
- The factor's city starts a fund at m85 (35 months of it); today's never does. Main's
  two cities have none in 120 months. So the kind of the series, read over the whole 120
  months, is N in one and R in the other: the premise of row `h.capitalTaxWrittenOff`
  (HT1-H, RES3-notes 960, `Child.prefix`). Not a threshold or invariant.
- Whose: SW2 moves this played city from m42, the first month its path differs from main
  (homes 247 against 243; what in the rule did it was not traced). The two cities of one branch part
  first at m42 too on main, in the price index by 1e-6 (0.988178 against 0.988179), and
  main's drift stays small in 120 months where mine does not. So the parting is rounding
  and older than SW2; the fund is what my path made of it. On the twins' first live
  differing series (the price index and the rent, m42) the two branches read alike; I did
  not prove the rule has no tie of its own.
- The rows: three `## known-reds` lines on HT1-H, dated 2026-12-01, in the ship file. The
  kept run judged again with them (`batch-check.sh --judge`, its copy in target/sw2/judge):
  known red only, 15 harnesses, exit 3.
- The orchestrator took the three by name (06:09, contract 5.3), with no rerun and no mend at
  `Child.prefix`; the gate reuses the kept run.
