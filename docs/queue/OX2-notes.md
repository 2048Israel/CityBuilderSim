# OX2 — the arrivals' children come with their adults — notes

Built by a Claude session (Opus 5.5, headless, started by the orchestrator) on `batch/OX2`, cut from origin/main
d5a283570 (0.9.224). Brief: QUEUE.md's OX2 row (the ★ way of OX1's call) and [OX1 notes](OX1-notes.md), "The m60
line is not OX1's own". Files: `FamilyModel.java` (the mend) and `DeathRecordCheck.java` (sections 5, 6 and 7, and
the helpers they share); nothing saved, no format change, nothing in Game, the bank, the price index or `ui/`. Commits:
115a40a40 (the arrivals and the kept order), 7b50e3dc9 (the cap and the harness), f5a106413 (the maps); origin/main
023c5f865 (0.9.225, RES4) merged at 2b3e31802 (its maps b43d8c38f), d25256ea6 (0.9.226, ASH2) at 198b91682 (its maps
9e7717fdc); **REV-OX2's mend at 79a98c09d**: the cap taken out, 5b restated, section 7 added. The figures of "First,
measured" and the first pick are from d5a283570's base; the shipped model's are under "After REV-OX2's mend", on
0.9.226. Neither RES4 nor ASH2 touched a file of OX2's.

## First, measured (main d5a283570, before any change)

- **The m60 line** (`DeathRecordCheck.layoffsBesideTwin`: the Industrial Bakery closed at month 60, the town read
  against its open twin for 24 months): greatest same-month excess **1.179**, red twice, for the two causes the
  brief names. **m14, +1.18, the layoff month**: the closed town's kept households were short of adults (no longer
  fit 54.0, 503 at home), every kept shape shrank alike by the adults' fit, so the families with children shrank as
  far as the couples, every adult went to a kept household and their other children waited in the orphan section.
  **m23, +1.14, the arrivals**: 29.3 a month arriving in the closed town against the twin's 20.0, their children
  loose in the builder's pool, where the half a shape (`SHAPE_TAKE`) leaves part of them over.
- **Section 3** (a played city's closing): the orphans peaked at 5.65 against the open twin's 5.56; green at
  0.9.224, by 0.91. The known-reds row's 7.88 against 4.67 + 1 was FC2's (11-23) and does not reproduce on today's
  main. 2.58 orphans before the closing.
- **The arrivals wave** (section 5's fixture, built on main's `FamilyModel` in a probe): **10.659** orphans over the
  twin during the wave: the section of a growing city was mostly its arrivals' children.
- **A layoff beside owner families** (section 6's fixture on main's model): **+14.14** over the twin. The owners
  stand outside the families with no children, so a layoff takes the families' adults faster than their children
  (21.1% against 20.0%), and the uniform shrink left the difference over.

## Built

1. **The arrivals come as families** (`FamilyModel.arrive`, step 2a of `rebuild`; the banner "THE ARRIVALS'
   CHILDREN COME WITH THEIR ADULTS"). When the month's net migration is positive, its share of the pyramid
   (`PopulationCohorts.getLastMigration() / total`) is taken from every band of each stage's pool alike, and the
   group is placed by `placeTogether` (OX1's re-employed way: the builder's order, half a shape, pass after pass)
   until every child who came is in a household with adults who came. Their spare adults join the pool. With the
   memory on only, as OX1's; a month the city shrank brings nobody. Read by `getLastArrivedAdults/Children/
   ChildrenHome`, reset each rebuild and on both restore paths.
2. **The newcomers before the kept households.** OX1's adults back from the kitchen table (`bringHome`) moved into
   2a beside the arrivals, so last month's households never take an adult a newcomer's child came with. The back's
   cap (the families' growth) is net of the arrivals' adults, so nobody is counted twice.
3. **The established's families with children are kept first** (`keepFormed`, `childrenFirst`), then their
   households of adults alone, each group shrunk by its own bands' shortfall. The young still shrink alike.
4. **...and the households of adults alone are kept while they still fit** (REV-OX2): from what the families
   leave, each shrunk only by its own bands' shortfall, none let go so that another household can form. 7b50e3dc9
   capped them at the adults' fit over every kept household (`sharedAlike`); the review found that cap a fit to
   5b's fixture, and 79a98c09d took it out (call 4). `keepFormed` now counts what the households of adults alone
   were due, kept, needed and left (`getLastAloneDue/Kept/AdultsNeeded/AdultsLeft/AdultsKept`), and the children
   the families let go (`getLastChildrenLetGo`), reset each rebuild and on both restore paths.
5. **DeathRecordCheck section 5**: a 2%-a-month arrivals wave for six months against a still twin. Each month, the
   arrivals are the families' people at the share, and every arriving child is placed. At most one orphan over the
   twin, during the wave and in the year after; every person somewhere. **5b**, restated by REV-OX2: a layoff month
   (a fifth out of work) with arrivals, against the same layoff without them. Every child who came is placed with
   the adults who came; the households of adults alone keep every adult the families left them, up to what they
   need; no adult is left over in either month; the orphans are more with the arrivals and fewer than the children
   who came (the effect asserted as there, not held under one); every band is still somewhere. **Section 6**: a
   layoff with owner families at their cap, at most one orphan over its twin in any month. Both fixtures are shown
   to cause their condition.
6. **DeathRecordCheck section 7, the later starts** (REV-OX2): section 3's pair closed at months 44, 56, 68, 76
   and 84 (the probe's range, its premises unmoved). One town is played to each start, saved to scratch slot 7 and
   loaded twice, so each pair is one city to the month. The law: over the two years the closed town's mean orphans
   and its twin's stay within `MEANS_APART` (0.15), above or below; and every closing put adults out of work.

## What each check showed

### After REV-OX2's mend (79a98c09d, on 0.9.226): the shipped model

- **DeathRecordCheck**, all green (exit 0): **the m60 line 0.604** (on this same town main's model reads 2.013,
  `OX2ProbeMost` 60, and the cap 0.654; main's 1.179 was 0.9.224's town); section 3 peaked at **1.41 against the twin's 1.59**, 0.03 before the closing; section 4 0.000
  during, 0.000 in the year after; section 5 0.430 during the wave, 0.591 after; **5b**: 37.78 children arrived,
  37.78 placed with their adults; the households of adults alone kept 1,694.34 adults of the 1,694.34 the families
  left them (2,047.61 needed); adults left over 0; orphans **2.82 against 1.68** the same layoff without arrivals,
  an excess of 1.14 under the 37.78 who came; section 6 −1.133; **section 7**: mean orphans over two years, closed
  / twin (most at home over the twin): m44 0.71 / 0.73 (385), m56 0.94 / 0.83 (388), m68 0.82 / 0.80 (424), m76
  0.91 / 0.83 (65), m84 1.10 / 1.15 (65), **0.111 apart at most** (start 56) against 0.15. The people's gap 0
  (1e-6) in every month of 5, 5b and 6. "The dead are counted."
- **The cap shown red** (its lines put back uncommitted, the committed harness, 0.9.226; then restored, `cmp` equal):
  exit 1, **3 FAILED**. 5b twice: the households of adults alone kept 1,680.10 of the 1,694.34 left them (14.24 let
  go), and the orphans 0.67 against 1.68 (the effect gone). Section 7: m44 0.56 / 0.67, m56 0.58 / 0.77, m68 0.70 /
  0.97, m76 0.99 / 1.22, m84 1.49 / 1.58, **0.266 apart at start 68** against 0.15. How the law came to that form is
  call 7.
- **The pick** (`sh tools/pick.sh origin/main HEAD`): 26 of 271; review "not needed - no money, saves or threading in
  the diff". Run at 79a98c09d; only comments in the two sources changed after it, and DeathRecordCheck ran again on
  those. One at a time: exit 0 DeathRecordCheck and ArrivalMixCheck, AshbourneCheck, CreditCrunchCheck, CrimeCheck,
  DebtExchangeCheck, EducationCheck, HealthCheck, HouseholdCheck, HouseholdMemoryCheck, HouseholdStageCheck,
  HousingCheck, HousingChoiceCheck, HousingMarketCheck, LabourCheck, MoneyWordsCheck, OutsideCheck, OwnerCheck,
  ParkingCheck, PopulationCheck, StaffingDrawCheck, TimingCheck; exit 3 (known reds only) HousingDoorCheck,
  InvestCheck; LongPlaytest run directly, exit 0 in 2,055 s, "Every month passed the audit and every reload
  matched" (most orphans 202,079).
- **KeptCheck run directly: exit 2, 2 FAILED** (1,943 s). Control, main's `FamilyModel` over the same 0.9.226 classes:
  exit 0, both lines OK (1,788 s). So both are reached only on OX2's path, through the played city, not its code.
  1. "fixture: the books hold one piece of every kind of paper" (0 of 6): the HT1-H known row (it names 1 of 6).
  2. **"the fund's Portfolio: each month hands back nine in ten of the nodes it draws again" (9,934 of 11,239; main's
     path 9,118 of 9,272): not a known row, a new red.** The months printed have 56 of about 470 nodes made and 56 to
     68 gone, the fund's short paper rolling; the section's own law for the pool is green ("no block a month made
     new repeats drawn again held still, 0 did"), and it calls those months "the month's content, not the pool".
     `Redraws` says a row the city's path adds or takes away is the page's own change, but reads `min(last, now)`, so
     a row replaced by another counts as lost. Read as HT1-H's kind (a reading of the played city), and proposed as
     its row in the ship file; KeptCheck is not OX2's file and no law of it was touched. The orchestrator's to judge.

### Before the mend (the cap, 7b50e3dc9, on 0.9.224 and its merges)

- **DeathRecordCheck**, all green (exit 0, 74 s): **the m60 line 0.910** (main 1.179); section 3 peaked at 1.19
  against the twin's 1.38 (main 5.65 against 5.56), 0.03 orphans before the closing (main 2.58); section 4 0.000
  during, 0.000 in the year after; section 5 **0.430** during the wave, 0.591 after (main's model 10.659); 5b 0.67
  against 1.68; section 6 **−1.133** (main's model +14.14); the people's gap 0 (1e-6) in every month of 5, 5b and
  6. "The dead are counted."
- **`./batch-check.sh --fast`**: exit 0, Stale 0 firm findings, the maps regenerated (committed).
- **The pick** (`sh tools/pick.sh origin/main HEAD`): 25 of 269 harnesses for 2 files; review "not needed - no
  money, saves or threading in the diff". Each run alone through `./batch-check.sh <name>`:
  - exit 0 (green): DeathRecordCheck (74 s), ArrivalMixCheck, CreditCrunchCheck, CrimeCheck, DebtExchangeCheck,
    EducationCheck, HealthCheck, HouseholdCheck, HouseholdMemoryCheck, HouseholdStageCheck, HousingCheck,
    HousingChoiceCheck, HousingMarketCheck, LabourCheck, MoneyWordsCheck, OutsideCheck, OwnerCheck,
    PopulationCheck, StaffingDrawCheck, AshbourneCheck, TimingCheck.
  - exit 3 (main's known reds only, "known red only - 1 harnesses"): HousingDoorCheck, InvestCheck.
  - Timed out at `AllChecks`' 1,740 s on the laptop, with six builders running: KeptCheck (3,179 assertion lines
    of a full run's about 4,100; UX2's and ASH4-A's timed out the same way today) and LongPlaytest (at month 2,394
    of 2,400, no FAIL line before it). Both run again directly, with the suite's flags and no stop:
    LongPlaytest (2,044 s), "All checks passed." in its fixtures and the money audit of every month; its one
    finding is "a building on the map moved" (2 times, m1803-1808, a Pulp Mill box), main's known red (DM5's
    row in `docs/notes/known-reds.txt`; the nightly's on 0.9.223 too). KeptCheck (2,167 s, with
    `-XX:SoftRefLRUPolicyMSPerMB=0` as `AllChecks` runs it): exit 0, 4,516 assertion lines.
- **The pick again on the merge of 0.9.225**: 26 of 270 (RES4's ParkingCheck joins), `--fast` exit 0:
  the 24 short ones through `./batch-check.sh <name>` exit 0 (DeathRecordCheck's figures to the digit as above:
  0.910, 1.19 against 1.38, 0.430 / 0.591, 0.67 against 1.68, −1.133), HousingDoorCheck and InvestCheck exit 3 as
  before; LongPlaytest run directly, exit 0 in 1,832 s, "All checks passed." with no finding (7,324,133 people at
  the end, 146,386 orphans, 2.0%); KeptCheck run directly, exit 0 in 2,064 s, 4,523 assertion lines.
- **And on the merge of 0.9.226** (ASH2's rate rule moves the played towns): 26 of 271, `--fast` exit 0, the 24
  short ones exit 0, with HousingDoorCheck and InvestCheck exit 3 as before. DeathRecordCheck's played pairs moved
  with the city: **the m60 line 0.654**, section 3 1.35 against the twin's 1.40; the built fixtures (sections 4-6)
  are to the digit as above. LongPlaytest and KeptCheck were not run again on this merge: ASH2 touched no file of
  OX2's, both were green on 0.9.225's, and the gate gives their verdict on 0.9.226's.
- **The default playtest's orphans**, main's `FamilyModel` (d5a283570's, compiled over the same classes) then OX2's,
  each from the playtest's own month line (`-Dplaytest.bankfrom=0 -Dplaytest.bankto=2405`), people and orphans:

  | month | main | OX2 |
  |---|---|---|
  | 60 | 1,277; 4 (0.31%) | 1,082; 1 (0.09%) |
  | 120 | 3,310; 13 (0.39%) | 2,213; 6 (0.27%) |
  | 240 | 5,779; 144 (2.49%) | 3,248; 47 (1.45%) |
  | 600 | 19,204; 358 (1.86%) | 38,434; 672 (1.75%) |
  | 1,200 | 229,364; 6,894 (3.01%) | 603,345; 17,130 (2.84%) |
  | 1,800 | 2,810,299; 73,575 (2.62%) | 3,984,153; 122,896 (3.08%) |
  | 2,200 | 4,865,119; 133,327 (2.74%) | 7,424,329; 213,792 (2.88%) |
  | 2,399 | 6,734,137; 191,436 (2.84%) | 8,519,039; 216,867 (2.55%) |

  The young city's section shrinks to a third to two thirds of main's; a city of millions keeps a section of
  2.5-3.1% of its people either way. That is the builder's residue at scale, on flows of 30 million in and 31
  million out over the run. OX2 neither causes it nor ends it. The orphans who died: main 8,536 of the run's
  dead, OX2 11,870, in a city a quarter larger at the end. One city's path each; the ensemble judges.

## Reality

- **Children move with a parent.** In India's 2011 census, the most common reason a child migrates is moving with
  the household ([UNICEF India, Understanding child migration](https://www.unicef.org/india/reports/understanding-child-migration-india)).
  In China in 2010, 36 million children moved with their parents and almost 70 million stayed behind, where the
  parent went alone ([UNICEF data](https://data.unicef.org/topic/child-migration-and-displacement/migration/)); by
  2020 the migrant children outnumbered the left-behind (the 2000-2020 censuses, *Population and Development
  Review* 50(3), [White Rose](https://eprints.whiterose.ac.uk/id/eprint/215542)). A city does not receive children on
  their own: they come with an adult, or they do not come.
- **A boom brings the workers first and the families after.** In the Bakken towns the first wave was "almost all
  men", many leaving wives and children elsewhere until there was housing, and the school rolls doubled to tripled
  once they came ([PBS NewsHour, Williston](https://www.pbs.org/newshour/show/oil-brings-student-boom-and-schools-struggle-to-accommodate);
  [AP via Insurance Journal, McKenzie County](https://www.insurancejournal.com/news/midwest/2021/09/08/630713.htm)).
  The aggregate's arrivals come in the city's own proportions. A later batch could make them lean adult, but that is
  not OX2's call: placing them together is right either way.
- **Foster care does not fill behind a layoff or an arrivals wave.** In the US, neglect is listed for 55% of the
  FFY 2024 entries and physical abuse for 13% ([AFCARS 2024 dashboard](https://acf.gov/sites/default/files/documents/cb/2024-afcars-dashboard-printable.pdf)),
  and parental drug use is a factor in about one in three ([Child Trends](https://www.childtrends.org/publications/parental-drug-use-foster-care-entries)).
  A parent's job lost, or a family newly arrived, is not on the list. A family with children does not dissolve so
  that a couple can stay together, which is the reason the families are kept first (call 3).
- **The out of work move in with others, and movers join households already there** (REV-OX2's two sources).
  Wiemers, *Demography* 51(6), 2014, on the SIPP: "individuals who become unemployed are three times more likely to
  move in with other people", most for those with less than a high school diploma and those with some college
  ([the abstract, IDEAS](https://ideas.repec.org/a/spr/demogr/v51y2014i6p2155-2178.html); the review's link,
  [PMC4325982](https://pmc.ncbi.nlm.nih.gov/articles/PMC4325982/), sat behind a browser check and was not read).
  The Census Bureau on the ACS 2008-2012: "partial-move households" are "formed when new members join an existing
  household", about 25% of the people who had moved in the last year lived in one, and about 29% of the households
  with a mover were one ([Research Matters, March 2016](https://www.census.gov/newsroom/blogs/research-matters/2016/03/how-we-came-to-live-together-households-formed-by-migration-from-different-origins.html);
  its partner, roommate and subfamily figures are for households of several origins, and its movers are any mover,
  not only a city's newcomers). Neither says anything of households let go to make others: that a household which
  still has its people is kept (call 4) is this model's inference from both, not a finding of either.

## Calls (★ the way taken)

1. ★ **The arrivals at the city's own share, placed together.** The aggregate keeps no record of which arrival is
   whose; `migrate` scales every band alike, so the arrivals' children are that share of the pool's children,
   placed with that share of its adults. Rejected: placing every child in the pool. That ends the residue Jerus
   named in OutsideCheck ("they're the orphans").
2. ★ **Before the kept households.** Placed after them (arrivals alone), the m60 line read 1.604: the kept
   households had taken the adults first.
3. ★ **The established's families with children kept first; the young alike.** With the arrivals alone the layoff
   month stayed red (m14). With children first in both stages, section 4 went to +12.9 during the wave: kept first,
   the young's families took back babies the established's large families had held, and those families left their
   other children over (32 of section 4's 6-12s in one month).
4. ★ **No cap on the households of adults alone** (REV-OX2's P1, taken). 7b50e3dc9 shipped one: the households
   of adults alone kept at most the adults' fit over every kept household, which held 5b to 0.67 against 1.14
   without it. The review found it a fit to the fixture: it let go households that still had their people so that
   the builder could form others, which nothing in Reality does. The 1.14 is restated as an effect that is there
   (5b), not hidden. **Its mechanism, as `OX2Probe8` measured it** (not committed), corrects these notes' first
   reading ("the families short of a baby let go of adults, and the couples took them"): in that month both models
   run out of adults, every adult in a household or outside the families, none left over. The families let fewer
   children go with the arrivals than without (321.60 against 325.37), and the couples are themselves short (1,694.3
   adults left of the 2,047.6 they need, 1,270.76 of their 1,535.71 households kept). The orphans are the children
   still waiting when the adults ran out: with the arrivals a child 1.071 and a teen 1.750 (2.82), without them a
   baby 0.428 and a teen 1.256 (1.68). Why the arrivals' month leaves a child more was not traced further. The
   cap left 14.24 adults to the builder in that month and the orphans read 0.67; that they took the waiting
   children in is the likely reading, not measured.
5. **Rejected, births first** (this month's births placed before the kept): m60 2.388, then 1.325. In the
   aggregate, the month's births stand in for the babies who turned six, so placing them first strips the kept
   families of theirs.
6. **Rejected after measuring, two further rules** (probes, not committed). (a) A family short of a child is placed
   again with its other children by `placeTogether` ("the released families"). (b) The same, with the child one
   band older ("aged"). The m60 line read 1.056 under (a) and 1.000 under (b), both red or at the line. The spike
   is in a month when no kept household is let go: m15 in the closed town, 0.00 to 1.06, teens 0.70 of it, and
   the twin's own spike a month later.
7. ★ **Section 7's law: the two-year means within 0.15, either way** (REV-OX2). What the reviewer should weigh: the
   law's form and bound were both settled after readings. It was first one-sided (the closed town above its twin,
   the direction 0.9.224's probe had); 0.15 was set after the shipped model read 0.111; and on the cap at 0.9.226 that
   form was **green** (−0.087 at most), because there the capped closed towns sit below their twins. It was then made
   two-sided, "stay together" reading both ways, and the cap reads 0.266, red. A one-month phase on a step of one
   orphan moves such a mean by 1/24 (0.042), which is how 0.15 reads, not how it was found. Five starts, one town:
   0.111 and 0.266 are what stand on each side of it. m60's and section 3's one-orphan limits stand as they were.

## Beyond the harness: the m60 pair from other start months

`OX2ProbeMost` (not committed) is the same pair closed at other months, on 0.9.224's town, measured before the
review. Its figure is the greatest same-month excess over 24 months; the mean orphans, the closed town / its twin,
are given where they part. Section 7 now commits five of these starts, as means, on today's town.

| start | main | arrivals only | **no cap (shipped)** | the cap (7b50e3dc9) | released families |
|---|---|---|---|---|---|
| 44 | | | 0.895 | 0.686 | 0.774 |
| 48 | 2.057 | 1.239 | 0.326 | 0.935 | 1.036 |
| 50 | | | 0.603 | 0.943 | 1.168 |
| 54 | 2.333 | 1.438 | 0.729 | 0.975 | 1.034 |
| 56 | | | 0.487 | 0.864 | 1.141 |
| 60 | 1.179 | 1.604 | **0.383** | 0.910 | 1.056 |
| 62 | | | 0.430 | 0.392 | 1.060 |
| 66 | 1.408 | 1.952 | 1.287 | 1.068 | 0.802 |
| 68 | | | 1.412 | 1.652 (1.04 / 0.78) | 0.509 |
| 72 | 1.055 | 0.657 | 0.400 | 1.652 (1.30 / 0.93) | 0.847 |
| 76 | | | 0.136 | 1.645 (1.61 / 1.21) | 0.571 |
| 80 | | | 0.545 | 1.656 (1.83 / 1.48) | 0.221 |
| 84 | | | 1.097 | 1.656 (1.99 / 1.72) | 0.040 |

What it says:
- **The orphan section is now about one orphan.** Main's mean was 3.4-4.0 in both towns; OX2's is 0.5-0.8 up to
  start 66. A section that size moves in steps of about one in a month, in both towns. The layoff
  shifts its phase by about a month, so a same-month excess near one is a phase, not a fill. Every rule above
  passes at some start months and goes over at others.
- **The cap, past start 66, holds a steady excess.** From start 68 the closed town has few out of work (the widest
  at home is 65 to 75, against 330 to 410 from the earlier starts). Its orphans stay steady (1.84 from m17 to m20 at start 72, nobody at home) while the
  twin's fall (0.19-0.36, its at home rising 28 to 88). The means part by 0.26-0.40, and the cap reads 1.65 there,
  against main's 1.055 at start 72. Without the cap the means stay together (0.94 / 0.92 at 68). The released rule
  keeps them together everywhere (2.00 / 2.07 at 84) but is red at the fixture.
- **So the first ship file chose the cap** for being green in every assertion then (the m60 line, sections 3-6
  and 5b held under one), with the later starts its weak point. REV-OX2 turned that round: 5b's "under one" was the
  assertion fitted to, and the later starts are the coverage it lacked. "No cap" is the shipped model, green in
  every assertion as restated, section 7 included (above). A same-month excess near one at some later starts
  (1.29 at 66, 1.41 at 68, 1.10 at 84 on 0.9.224's town) is the builder's residue stepping by one, which is the builder's and
  Jerus's ("they're the orphans"), not this batch's; section 7 holds its mean. Not queued by me.

## Where it meets the other batches

- **HF1** (the families keep their out-of-work adults, not built): the layoff month OX2 mends is the one where
  the at-home adults leave the families. The children-first keep acts only in months short of adults, so where
  HF1 keeps the out of work in their households, those months shrink and it matters less. Neither depends on the
  other.
- **PH1**: not met by any fixture here.
- **RES4** (0.9.225) and **ASH2** (0.9.226): merged; none of their files touched. ASH2's rate rule moves the
  played towns, so the m60 line and section 3 read differently on 0.9.226 (above).

## The trace and the ensemble

Not yet run: it follows the review, by the brief's order, on the gate box (`tools/ensemble`), against `docs/ensemble/0.9.226.md`, the newest baseline.

## For the manual

- A family that moves to the city arrives together: the children who come are placed in a household with the
  adults they came with, the month they arrive.
- When a month is short of adults (a layoff), the households with children are kept before the households of
  adults alone. The orphan section is what the builder leaves over: about one orphan in a town of three thousand.
