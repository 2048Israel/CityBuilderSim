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

What a strict rule can do at the most is the city's own share of the month: the
26-72% of it the private orders take stays theirs by the brief.

## 2. What was built

`BuildingManager`, banner "THE WATER WORKS FIRST WHILE WATER IS SHORT": while
water is short, as last month settled it, the city's own water works on site
are served first out of the city's share of the crews, after the death care and
any depots served first. Only the buildings that would cover what is short, at
what one more adds today (`BuildAdvice.unit()`), and only those points; what a
works owes past them shares the rest by the crews' rule; every other owner's
slot is the rule's to the bit. The plan (`Plan.waterFirst`, `line()`), the city's
order, the advance (`planned`), the one wait (`handOn`, `handWait`, `firstWait`,
`joined`, `siteUnitMonthsAfter`, `siteStamp`) all read it. `Game` hands the
reading to the building manager (`setWater()`), as it does the dead. The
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
   advance, so this month's shortage is next month's rule. The first works'
   quote and the second's agree with the plan that follows.
7. ★ The hook's null (a bare manager in a harness) reads no shortage, so every
   harness that has no Game plays what it played.
8. The brief's "the card or the inbox says when it acts, as death care's does":
   death care's says it on the construction page's line and nowhere else; so does
   this. No inbox notice is added.
9. The unregistered, throwaway probe `Sw2ProbeCheck` ran the traces on the gate
   box from a detached worktree (removed); the laptop was at 85-88% committed. No
   file of it is in the branch. The box ran main and the strict rule; the half
   ran on the laptop (a dry run took the box).

## 5. The checks

`WaterFirstCheck` (10 sections) on WaterStaffCheck's short town: served 24% of
26,079 units, one plant of 44,000 points on site beside two universities, twelve
schools, six roads and 600 landlords' houses. The plant opens in month 9 with the
rule and month 31 without (main's: red on main by 22 months; the works' wait at
the start is 23.1 months against 113.7, short all the while); every other owner's
site the same to the bit; money audited every month (worst residual 5.6e-13).
Mutations, each red: rule off 30, order ignored 6, short read as 1 unit 9,
every plant first 3, adds ignored 3, cancelling ignored 2, no plan in the advance
5, the depot's path without it 1, half a share 26, the wait not read 3, the
additional order's wait not read 1.

Named harnesses on this branch at 94862c287's code (0.9.235's model; the
laptop, one harness at a time, the box being taken by a dry run): WaterFirst,
DeathCareFirst, BuildersFirst, ConstructionControl, ConstructionTrap,
ForeignCrews, FoundingYard, GapOrder, WaterStaff, Water, EssentialWorks,
WorksFinance, AutoBuild, AskProceeds, BuildAdvice, BuildCard, BuildingData,
SaveFile, Stale, Kept, LongPlaytest: exit 3 (one known red, KeptCheck's Profit
page policyRow, known-reds.txt's HT1-H; one path assertion of AutoBuildCheck
OBSERVED, not counted). LongPlaytest's run had water short in 24 months, a
works of the city's on site in 13 of them and the rule on in 14 (m352 to m951),
142,182 points over the crews' share. After the merge of 0.9.236, WaterFirstCheck
is green again (month 9 against 31).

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

(to be written)
