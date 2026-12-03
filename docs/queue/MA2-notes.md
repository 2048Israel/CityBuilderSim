# MA2 - a manufactured good's world band held to its chain (notes)

Brief: `QUEUE.md` row MA2, `docs/studies/manufacturing-margin.md` 7.3 (MA1's
star 4). Builder: one Opus session, 2026-12-02. The ensemble's baseline is
`docs/ensemble/0.9.267.md` (SW3's, the orchestrator's 12-03 mail; before it
0.9.255, not 0.9.247). A stranger's review, REV-MA2, was ordered 12-03 on
the ten MonetaryCheck rows, the restated fixtures and star call 5; the 80 runs
on the box after its SHIP, on the orchestrator's go, in the heavy slot's turn.

## The question: why the prototype lets fabricated steel go

**Not the world's solve tipping: the city's berth.** `hold.py` holds each
good at `Base.referenceBand`, the reference legs (Halifax, no berth). The
played city stands elsewhere: `LongPlaytest`'s founding (ground seed 4127) is
the USA stand-in. A berth gives the city sea legs to its six nearest entry
nodes. Fabricated steel is one-sided (its import literal is NaN), so `off`
reads its export floor alone, and the floor rises about 35% with sea legs.
Its inputs are two-sided, read by the middle of their two sides (floor up,
ceiling down), and barely move. The January is a pure function of (path,
seed, year, start): the city's tonnes never enter it. So the study's tip
months differ per run on one world (m1344-m2148) because each city built its
first sea terminal at a different month, and every tipped run reads the same
band because every one of them then has a berth.

The probe (`docs/queue/MA2/MA2Probe.java.txt`; every January 1900-2100):
fabricated steel's band with nothing traded over its chain's, each read at
the site's own legs.

| tree | path | Halifax | the stand-in | with a berth |
|---|---|---|---|---|
| main | default | 0.207-1.724 | 0.517-1.859 | 0.918-2.193 |
| main | Historical | 0.549-1.988 | 0.654-1.984 | 1.246-2.414 |
| `hold.py`'s patch | default | 1.000 | 0.977-1.355 | 1.469-1.706 |
| `hold.py`'s patch | Historical | 1.000 | 0.979-1.111 | 1.426-1.696 |
| MA2 | both | 1.000 | 1.000 | 1.000 |

The prototype with a berth reads fabricated steel over steel at 1.42-1.74 of
the literals' (default), the study's tipped 1.64-1.75. At 2026, default:
main 1.146 / 1.340 / 1.777 of the literal against a chain of 1.07; MA2 1.073 /
1.064 / 1.073, each its chain's.

## What changed (`WorldMarket`)

- `HELD`: the six goods (FABRICATED_STEEL, MACHINERY, CARS, VANS,
  ROLLING_STOCK, TRUCKS).
- `Base.bandAt` and `Base.anchorTo` take the `Legs` to read at; the roots
  keep `reference`, bit for bit (`referenceBand` and `anchor` call them with
  it).
- `Base.siteRead`, `chainRead`, `hold`: a good's band at some legs over its
  literals'; its chain's there (each input's site read by its share, plus the
  own part times the manufactures level over its literal); and the move, by
  `anchorTo`, that brings the first to the second.
- `WorldMarket.hold()`, called by `refill()`: a copy of the January's prices
  (`phat`), each held good moved in the chain's order (machinery reads
  fabricated steel already held, the vehicles machinery), and the mill
  prices the city meets (`met`) set from the copy. The city's fills and
  curves are built at `met`. The nations' buyer prices come from a second fill
  at the January's prices, so every nation reads what it read on main.
- For the check: `holdChain(boolean)`, `siteRead(gi)`, `chainRead(gi)`,
  `heldMove(gi)`.

## The calls taken (★, each with the recommendation the rules let me take)

1. **★ The hold is the city's view, not the January.** The brief puts it in
   `solveYear`'s made branch. Built there first (commit dcd3b8f73), it moved
   every nation's price of the six by the city's own berth, and two laws on
   main went red: "a made good is its inputs' landed cost by their shares plus
   its own part" (the held price is the move times that), and "a berth never
   makes a nation's buyer price dearer" (vans in Australia 1.516 with a
   berth, 1.489 without). A port in one city does not raise Australia's van
   prices, so that was a defect, not a check to restate. Held in `refill`, on
   the city's view alone, the January is main's to the bit and both laws
   stand unchanged.
2. **★ Held from the month a berth stands.** `setBerth` marks the fills stale;
   the next read holds at the new legs. No January is re-solved.
3. **★ Nothing saved; the root-find starts at 0 each time.** The hold is a
   pure function of the January's prices and the city's legs, so a reload
   repeats it to the bit. No save field and no format bump.
4. **★ The terms of trade are untouched.** `lnTermsOfTrade` reads the
   January's prices; the six's moves are the city's view of its own sales,
   not the world's.

## Reality

The Leontief price dual (CU2's rule 3.1): a made good's price is its inputs'
by their shares plus its own value added. The BLS producer price indexes
(FRED): fabricated structural metal (PCU332312332312, Dec 2003 = 100) rose
from 162.4 in January 2020 to 276.5 at its peak in June 2022 (+70.2%), while
steel mill products (WPU1017, 1982 = 100) rose from 187.3 to 449.7 at their
peak in December 2021 (+140.1%). The made good followed its input, damped by
its own part (a log-rise ratio of 0.61), and it never stood a third over what
its steel cost, as main's fabricated steel at a berth does.

Where the design departs from reality (REV-MA2's P2): a real port raises a
heavy exporter's netback, since its goods reach the buyers on the sea legs for
less, and a city that builds one earns that. MA2's held band erases the berth
gain, by the brief's design (each held good's band at the city's site is its
chain's): in 2026 on the default path fabricated steel reads 1.064 of its
literal at the stand-in without a berth and 1.073 with one, the chain's own
in both, where main's berth took it from 1.340 to 1.777. The inputs' bands
still carry their own berth gain into the chain (steel's floor rises with the
sea legs), so a berth moves a held good only as far as it moves what the good
is made of.

## The checks

`WorldMarketCheck` section 16 (the full file only), every January 1900-2100
on the default and Historical paths and every 5th on Random seed 5; at the
playtest's stand-in, with and without a berth, and at Halifax every 5th:

- each held good's band with nothing traded is its chain's, within
  `ANCHOR_CHECK_TOL` (1e-9): 6,054 of 6,054, the worst 9.99e-11;
- the band the city meets (`band(g, 0, 0)`) is the one the hold reads, to
  1e-12;
- a city whose berth stands in 2027 (hold seed 0's first sea terminal, m1524),
  exporting fabricated steel at hold seed 0's scale from then (`HOLD_EXPORT`,
  6,294 units a month, its year to m1800), is held on its sea legs from that
  month: 444 of 444;
- the nations' January (every good's `phat` and `lambda`) and their mill and
  buyer prices are main's to the bit against `holdChain(false)`, every year
  at the berth site: 26,580 of 26,580; every good not held has main's band
  there to the bit: 23,922 of 23,922; the held goods' band differs from main's
  (443 years);
- the cause is there to read: unheld, fabricated steel at the berth site
  stands off its chain by more than 0.10 (the worst 1.413, Historical 2011).

Red on main: the section's calls do not exist there, and its behaviour is
mutation 2's. The mutations, each one line of `WorldMarket`, each its own
class folder, the worktree untouched:

1. The hold read at the reference legs (`base.reference` in `hold()`), as
   the prototype did: the chain tally 738 of 6,054 (Halifax's rows alone; the
   first, fabricated steel at the stand-in in 1900, 1.2513 against its
   chain's 1.2617), the berth city 0 of 444 (1.810 against 1.179 in 2027).
2. The hold off (`holds` false), main's behaviour: the chain tally 0 of
   6,054, the berth city 0 of 444, and no held good's band differs from main's.
3. The nations' buyer prices from the city's view (`nationsBuyer =
   buyerPrice`), as the January design did: the nations' tally 23,922 of
   26,580, and main's berth law red twice (vans in Australia 1.516 with a
   berth, 1.489 without), the defect of call 1.

Each also read the January's timing (`SOLVE_WARM_MS`, 60 ms) red at a median
of 70-94 ms: three JVMs at once on the shared laptop. `solveYear` is main's
code, and the line is green in the single run.

The old laws (sections 1-15) pass unchanged. `ManufacturingCheck` and
`CarCheck` price at the literals and stand.

Runtimes, laptop: section 16 took 112 s as first written, 61.6 s after
the trim (the twins only at the berth site, Halifax every 5th year); the
whole `WorldMarketCheck` 200 s, with section 12 at 30-37 s on a laptop
shared with a dozen builders (main on the gate box: 18.9 s in all).

The pick (`sh tools/pick.sh origin/main HEAD`): 14 harnesses as first built,
49 once SaveFileCheck's fixtures moved (its borrowers come in) and 50 after
ParkingCheck's and the merge of 0.9.263; the review line "not needed". On the
laptop, against main's tree on the same laptop as the control (a detached
worktree, `--here`), six came back red:

- **SaveFileCheck, four fixture premises (mended).** Each rested on main's
  play. "the tiers really were shopping" read row 0 alone, which the squeeze
  strips by construction (the biggest retired cell's former tier, UNSKILLED):
  main passed on a residual 0.0086, MA2 reads 0. Restated: at least three
  rows shop (rows 1-9 and 11 do in both arms), and the law at the load reads
  every row to the bit as before. "the college town is short of power":
  at the held prices the town grows to 3.1-3.4 thousand, not main's 4.8-6.9,
  and twelve furnaces never outran its grid in 125 months; twenty-four do from
  m27 in both arms. "FRW1 fixture: ... subtraction dust": the dust month is the
  village's play (on MA2's path total less studio is family to the bit at
  m21, 972.3582426204823; dust at m22-24). HCT1 and HF1 met it on their paths,
  and HF1 plays on a month at a time until one carries, so this one is a
  known-reds row naming HF1, not a third edit of the same lines.
  "LE1 fixture: the bank holds three maturities of the city's paper, and the desk
  bought onto that book in the month saved" (LE1's, in with 0.9.266): the desk
  buys what the households sell of the city's paper, and on MA2's path they
  sold it 0.55 at m49 (main 6.6), so the proportional and paper-by-paper
  weights never part by the fixture's 1e-3 in 240 months (4.4e-4 at most,
  m194; `target/ma2le1`). Restated: three bonds of 1,200, not 400
  (`CITY_WEIGHT_BORROW`): caused at m50 on main (7.4 bought, 0.150 apart) and
  m102 on MA2 (34.4, 0.198), and the section passes on both trees.
- **MonetaryCheck, ten lines (known reds, ★ call 5).** A helper's probe
  through the harness's own `heldRun` reproduced both logs to the bit and
  held the goods one by one: the window's inflation is 12.46% unheld, 7.62%
  with the six held and 7.60% with fabricated steel alone (machinery alone
  and cars alone are main's to the bit). The town differs by m25 (165 people
  against 154, 11 compact houses against 7); no Fabrication Shop stands in
  either arm, and the route from fabricated steel's floor to a 1900 village
  is not traced. With the rent-led boom at the low rate gone, the rate has
  less to cut: the declared towns' expected inflation moves a median 0.12
  points from 3% to 40% (main's least 0.87), twelve of the sixteen within
  0.1 of zero, so the per-town signs (a), (b) and (c) are coin flips; the
  pooled headline disinflation at the shelf's floor is 0.894 against the
  one point (main 2.17); in the original town rents grow 9.4% at 3% and 10.3%
  at 40% (main 15.8% and 13.4%), the headline at the grocery floors -0.86
  against main's +1.81, and the ask-rent line's margin (main's +0.005%) turns.
  On 0.9.266 HT1-H2 restated the original town's headline: "the original
  highest rate lowers observed headline inflation over the original window,
  or its own grocery shortage carries the rise" and "the original smaller
  headline response is carried by measured physical shortages ..." read the
  same town at -0.80 points (grocery floors -0.82) with no shortage month:
  two more lines of the basket line's cause, under RTS1 with it.
- **ParkingCheck, section 13's fixture (mended).** "the households' cars pass
  the pool's lettable bays" read the fourth month (m23): 317 cars funded
  against 128 bays on main, 122 on MA2. The bay's ask is the same in both
  (0.0006-0.0007); the car is 3% dearer at the held price (its floor 1.148
  against 1.111) and the households' median budget 9% lower (0.274 against
  0.300), and a cell's slack sits near the ask once its rent clears, so the
  funded cars swing month to month in both trees (main: 230, 49, 250, 317,
  then 122 at m24, 125-137 to m32, 320-334 from m33; MA2 one month earlier
  to 122, 128-129 at m30-32, 314-328 from m33; `target/ma2park`). Main
  passed on the month. Restated: the fixture plays on from the fourth month
  until the cars pass the bays by a car (at most MOST_MONTHS); main stops at
  m23 as before, to the bit, and MA2 at m32 (129.1 against 128).
- **CopperRefiningCheck, "the playtest's seed 1 finishes in 28 minutes" (a
  known-reds row naming FS8).** Section 11's seed-1 audit, 2,026 s in all on
  the laptop, the child guard's twin of main's own row "timed out after
  1740 s" (FS8 moves the full played audit to nightly). The hold is not the
  cause: one refill costs 7-12 ms without it and 10-17 ms with it (a probe
  toggling `holdChain` 200 times in 1900, 1950, 2000 and 2050,
  `target/ma2time`), and the market refills once a January (setBerth returns
  when nothing changes), about 1 s in 2,400 months.
- **HomeMarketCheck (HO4's, in the pick with 0.9.263): section 26 mended,
  section 29 a known-reds row naming a new HMD1.** Main's tree is green
  (1,585 checks). Section 26 starved "the cell whose households own the
  most homes": on MA2's path the unemployed off-EI cell, by a hair (0.2107
  homes against COUPLE_TEEN:SKILLED's 0.2056; on main the working cell at
  0.2644). A cell with no wages starved of its savings cannot pay its rent,
  and Unemployment evicts the pool at m47 (94.6 to 0; 70.95 newly unhoused,
  23.65 left broke, their positions with them), so the cell the people law
  reads is empty; unstarved, the same cell keeps 82.9 at m57. Restated as
  the buyer is picked: the biggest owners among the working cells
  (`biggestWorkingOwners`), which on main is the same cell, so main's section
  is unchanged; on MA2 it starves COUPLE_TEEN:SKILLED and passes. Section 29's
  three "ledger.titles has 17 rows against 16" are main's closing dust: lots
  12 and 16 (one title, 160/L, 132 tiny asks each) sell out on MA2's path;
  the aggregate close sums the 264 quantities and transfers once, 3.8e-22
  homes short (OUTBOUND keeps the row), the one-by-one close clips each sale
  to what is left and ends at 0, and `HousingInventory.nothing()` prunes only
  exact zeros while the twins' comparison counts rows strictly. Main's 160/L
  keeps 1.83e-7 and main already carries such rows (158/D90 at 3.1e-23).
  Not WorldMarket's and not a figure a player sees; HMD1, queued by the ship
  file, snaps a summed transfer within DUST of its holding to the holding
  (or prunes at a ulp-scale tolerance).

★ 5. **MonetaryCheck's ten pass by name, under RTS1 and a new MTR1.**
Reality agrees with the direction (cheaper inputs, more building, rents that
grow less, so a hike has less boom to cut; Dias and Duarte find rents rise
after tightening). It does not agree with the size: a 37-point hike moves
expectations by far more than 0.12 points (Volcker's 1979-82). That weakness
is main's, carried on main by a boom that fabricated steel's floor at up to
twice its chain fed: main's latent fault, which MA2's own code (in
`WorldMarket` alone) uncovers and does not touch. The one point is Jerus's
(the harness's header, law 6), so it is not moved. The original town's four
lines are RTS1's (its row names the basket line, found by HCT1 at +0.57pp,
and the rents' sign); the pooled line and the declared towns' signs go to
MTR1, queued by this ship file. Recommended: the orchestrator may overrule
and hold MA2 behind MTR1 instead.

## What a player sees

A city's own sales of fabricated steel, machinery and the four vehicles
meet the held band: at the stand-in with a berth in 2026 (default path),
fabricated steel stands at its chain's 1.073 of the literal, not main's 1.777. The curve's sellers'
mill prices for the six are the city's view; every nation's mill and buyer
price on the trade screens is as before.

## For the manual

The world prices what a city makes from what goes into it. Fabricated steel,
machinery, cars, vans, rolling stock and trucks sell at the cost of their
inputs where the city stands, by the shares their works use, plus their own
part. A city that builds a port pays less to ship, but its fabricated steel
no longer fetches a third more than its steel is worth. Nothing changes in
what other nations pay.
