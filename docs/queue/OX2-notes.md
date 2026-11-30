# OX2 — the arrivals' children come with their adults — notes

Built by a Claude session (Opus 5.5, headless, started by the orchestrator) on `batch/OX2`, cut from origin/main
d5a283570 (0.9.224). Brief: QUEUE.md's OX2 row (the ★ way of OX1's call) and [OX1 notes](OX1-notes.md), "The m60
line is not OX1's own". Files: `FamilyModel.java` (the mend) and `DeathRecordCheck.java` (sections 5, 6 and 7, and
the helpers they share); since REV-OX2's third look also `FundLedger.java` (`writtenDown`, one guard) and
`FundLedgerCheck.java` (section 3b). Nothing saved, no format change, nothing in Game, the bank, the price index or
`ui/`. `KeptCheck` and `ui/KeptBench` are main's own text again. Commits: 115a40a40 (the arrivals and the kept order),
7b50e3dc9 (the cap and the harness), f5a106413 (the maps); origin/main 023c5f865 (0.9.225, RES4) merged at 2b3e31802,
d25256ea6 (0.9.226, ASH2) at 198b91682, 4bda8ecc3 (0.9.227, BPM1) at af82c8d39, ddbe3a946 (0.9.228, MKR1) at 8a34bb7ad,
ca3527fc8 (0.9.229, UX2) at 4578b63e1; **REV-OX2's mend at 79a98c09d** (the cap taken out, 5b restated, section 7 added;
its records 7b32badea and c3c04a606); **the second look's mends at a1110c72e** (section 7 on the families' laws; and
KeptCheck's reuse read by scopes and roles, taken out again by the third look); **the third look's mend at 57a498c9f**
(`FundLedger.writtenDown`). The figures of "First, measured" and the first pick are from d5a283570's base; the shipped
model's are under "After REV-OX2's mend". No main batch merged here touched a file of OX2's before the third look.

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
   5b's fixture, and 79a98c09d took it out (call 4). `keepFormed` counts the adults those households needed, had
   left to them and kept (`getLastAloneAdultsNeeded/Left/Kept`), reset each rebuild and on both restore paths.
5. **DeathRecordCheck section 5**: a 2%-a-month arrivals wave for six months against a still twin. Each month, the
   arrivals are the families' people at the share, and every arriving child is placed. At most one orphan over the
   twin, during the wave and in the year after; every person somewhere. **5b**, restated by REV-OX2: a layoff month
   (a fifth out of work) with arrivals, against the same layoff without them. Every child who came is placed with
   the adults who came; the households of adults alone keep every adult the families left them, up to what they
   need; no adult is left over in either month; every band is still somewhere. **The +1.14 is pinned, not
   explained**: "more orphans with the arrivals, fewer than the children who came" holds an unexplained residual
   where it was found. Both of its sides are fixture pins: no demographic law, and no proof of a cause. **Section 6**:
   a layoff with owner families at their cap, at most one orphan over its twin in any month. Both fixtures are shown
   to cause their condition.
6. **DeathRecordCheck section 7, the later starts** (REV-OX2's second look): section 3's pair closed at each of
   thirteen months from 44 to 84. One town is played to each start, saved to scratch slot 7 (the harness's own temp
   folders) and loaded twice, so each pair is one city to the month. Both towns, every month of the 24 after: each
   child who arrived is placed with the adults who came; the households of adults alone keep every adult the families
   left them, up to what they need; every person is somewhere, band by band. The two-year means are printed and not
   asserted. Fixtures: every closing put adults out of work, children arrived at every start, and the households of
   adults alone were short in some months of the starts together.
7. **A closed lot keeps the month it closed in** (REV-OX2's third look, `FundLedger.writtenDown`): the guard its sibling
   `sharesGone` has. A default leaves every holder a share of a face and never nothing, so a lot at dust was written
   down again at each later default of its issuer; it closed again in that month and wrote a row of no money. The
   fund's page moved "written off Jul 2101" to Aug, then Sep, and drew the row anew under another key. Nothing in the
   model reads the month or the rows (`FundView`, the pages and `LongPlaytest`'s row count do). **No money moves**: a
   closed bond lot's ACB is 0, so all it skipped were zeros. **FundLedgerCheck section 3b** holds it: a lot written
   to dust keeps its closing month, every money figure of the lot and the ledger's totals to the bit, and no new row,
   over three later defaults; bought again, it is written down as any other. On main's ledger it is red on the two
   claims (the month, 4 for 1; 3 more rows), and the money claims hold on main's too.

## What each check showed

### After REV-OX2's mend (the model of 79a98c09d; the checks of a1110c72e, on 0.9.226): the shipped model

BPM1 (0.9.227, 4bda8ecc3) was merged after these were read, at af82c8d39. DeathRecordCheck reads the same on it to
the digit (and MKR1, 0.9.228: its log is identical line for line).

- **DeathRecordCheck**, all green (exit 0, 97 s): **the m60 line 0.604** (on this same town main's model reads 2.013,
  `OX2ProbeMost` 60, and the cap 0.654; main's 1.179 was 0.9.224's town); section 3 peaked at **1.41 against the
  twin's 1.59**, 0.03 before the closing; section 4 0.000 during, 0.000 in the year after; section 5 0.430 during the
  wave, 0.591 after; **5b**: 37.78 children arrived, 37.78 placed with their adults; the households of adults alone
  kept 1,694.34 adults of the 1,694.34 the families left them (2,047.61 needed); adults left over 0; orphans **2.82
  against 1.68** the same layoff without arrivals (the pin); section 6 −1.133. The people's gap 0 (1e-6) in every
  month of 5, 5b and 6. "The dead are counted."
- **Section 7**: 624 town-months; children arrived in 455; the households of adults alone were short of adults in 137,
  and kept every adult they could (at most 1.14e-13 let go); no child unplaced; the people's gap at most 9.1e-13. Two
  limits. **At start 84 no month was short of adults** (2 to 3 at starts 80 and 76), so the adults-alone law is not
  exercised there; my fixture asked it of every start, was red at 84, and now reads the starts together. And the
  first and second laws read `FamilyModel`'s own counters; only the people's gap is independent of them. The means,
  closed / twin, printed only: m44 0.71 / 0.73, m48 0.83 / 0.85, m50 0.81 / 0.90, m54 0.79 / 0.83, m56 0.94 / 0.83,
  m60 0.98 / 0.99, m62 0.91 / 0.99, m66 0.75 / 0.90 (**0.144 apart, the most**), m68 0.82 / 0.80, m72 0.91 / 0.89, m76
  0.91 / 0.83, m80 1.08 / 0.99, m84 1.10 / 1.15.
- **The cap shown red** (its lines put back uncommitted, then restored, `cmp` equal): exit 1, **3 FAILED**. 5b twice
  (14.24 adults let go; the pin gone), and section 7's adults-alone law, at **every one of the thirteen starts** (0.92
  to 3.38 adults let go). Its means stood 0.281 apart at most.
- **The other two laws shown red**, each on a mutated `FamilyModel` compiled beside `target/classes` (nothing of the
  tree touched), on 0.9.227. The arrivals' children left to the pool: 6 FAILED, section 7's most unplaced 21.8 to
  26.8 at every start, red in 5 (three times) and 5b too, and the m60 line. A hundredth of an adult lost each time a
  stage's arrivals are placed: 3 FAILED, the people's gap 0.02 in 5, 5b and 7.
- **KeptCheck's Portfolio line, and the two readings before the mend** (all on OX2's path; control, main's `FamilyModel`
  on the 0.9.226 classes: green, 9,118 of 9,272). It read 9,934 of 11,239 by the draws' size (red). REV-OX2's second
  look called that the check's defect, rows replaced by others, and a1110c72e read the share by the scopes and roles
  that persist (9,934 of 9,934). The scopes it printed showed otherwise: **15 of the 24 closed rows that came were the
  same lot under another key**, `closed:B:3885|written off Jul 2101`, then `Aug`, then `Sep` (14 of them), or `repaid
  Oct` (1); 9 were other lots. That reading hid the re-keys from its denominator, so the third look took it out and
  mended the cause (Built 7). **With the guard alone, main's original reading is green: 10,714 of 11,007 (0.973)**, so
  `KeptCheck` and `KeptBench` are put back to main's text and the scopes are dropped. On the shipped code
  and 0.9.228's classes: KeptCheck exit 0, 4,515 lines, all OK (2,068 s), with HT1-H's paper fixture too (met on this
  path); and again on 0.9.229's merge (UX2's frame), exit 0, 4,515 lines, the Portfolio 10,714 of 11,007 (4,183 s beside
  the other builders).
- **The one case left, not mended**: at its maturity a lot written to dust is stamped once more and reads "repaid"
  (`matured` books the dust; 1 of the 24). Its words come from the dust of its proceeds (`FundScreen` 543), so it would
  take the page or a dust rule in `matured`. No one asked for either, and the share does not need it.
- **The pick on the final code** (`sh tools/pick.sh origin/main HEAD`): 32 of 273, not ALL (`FundLedger` in the diff:
  review needed - money), so no dry run. Each alone, on 0.9.228 with the guard: exit 0 DeathRecordCheck,
  FundLedgerCheck, CapitalGainsCheck, ReadPathCheck, SaveFileCheck, ShortSellingCheck, ArrivalMixCheck, AshbourneCheck,
  CreditCrunchCheck, CrimeCheck, DebtExchangeCheck, EducationCheck, HealthCheck, HouseholdCheck, HouseholdMemoryCheck,
  HouseholdStageCheck, HousingCheck, HousingChoiceCheck, HousingMarketCheck, LabourCheck, MoneyWordsCheck, OutsideCheck,
  OwnerCheck, ParkingCheck, PopulationCheck, StaffingDrawCheck, TimingCheck; exit 3 (known reds only) FundCheck,
  HousingDoorCheck, InvestCheck; KeptCheck direct, exit 0 (above); LongPlaytest direct, exit 1 (2,859 s) on
  "a building on the map moved" alone (5 times, m1808-2396), the DM5 known row of `docs/notes/known-reds.txt`;
  its fixtures "All checks passed".
  - The wider picks before the third look (37 of 271 on 0.9.226, and 0.9.227 but for the long ones): green but for
    UiSteadyCheck's "015-build-freight: a month keeps the page's scroller at its pixel" (79.7 px before, 80.3 after),
    which main's `FamilyModel` fails on the same classes to the same pixel (F3's kind, UX7's known row, on another page;
    measured on the laptop at 125% scale, and no line of `docs/notes/gate.txt`), and BankCheck, which the batch-check name also
    matches as CentralBankCheck (timed out at 1,740 s; not picked), and which is green run direct (50 s).
- **The pick of 79a98c09d**, for the two model files alone: 26 of 271, all exit 0 or 3 (HousingDoorCheck and
  InvestCheck, known reds only); LongPlaytest run directly, exit 0 in 2,055 s, "Every month passed the audit and
  every reload matched" (most orphans 202,079). `FamilyModel` changed since only in its comments and by losing three
  counters nobody else read.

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
  its partner, roommate and subfamily figures are for households of several origins). **What they establish is
  co-residence**: the out of work do move in with others, and movers do join households. The ACS's movers are movers
  generally, not only those who arrive in a city. Neither says anything of households let go to make others: that a
  household which still has its people is kept (call 4) is this model's inference, not a finding of either, and
  neither validates 5b's 1.14.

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
   the builder could form others, which nothing in Reality does. The 1.14 ships as **an unexplained residual of the
   model**, pinned by 5b where it was found. **What `OX2Probe8` measured around it** (not committed), which is not its
   cause, corrects these notes' first reading ("the families short of a baby let go of adults, and the couples took them"): in that month both models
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
7. ★ **Section 7 asserts the families' laws, not the means** (REV-OX2's second look). Its first form held the two-year
   means within 0.15 of the twin's, and that bound was fitted: it was first one-sided and **green** on the cap (−0.087
   at most), then made two-sided, with 0.15 set after the shipped model read 0.111 and the cap 0.266. Besides, a layoff
   does not imply equal counterfactual means. On all thirteen starts the shipped model reads 0.144, a hair under that
   bound. The laws asserted now hold in each month by what they say, not by a reading, and the cap is red on them at
   every start. m60's and section 3's one-orphan limits stand as they were.
8. ★ **The Portfolio's red mended at its cause, in `FundLedger`** (REV-OX2's third look; the orchestrator's call), with
   `KeptCheck` left as main has it: see Built 7 and the KeptCheck paragraph above.

## Beyond the harness: the m60 pair from other start months

`OX2ProbeMost` (not committed) is the same pair closed at other months, on 0.9.224's town, measured before the
review. Its figure is the greatest same-month excess over 24 months; the mean orphans, the closed town / its twin,
are given where they part. Section 7 now plays all thirteen of these starts on today's town, for the families' laws.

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
  Jerus's ("they're the orphans"), not this batch's. Not queued by me.

## Where it meets the other batches

- **HF1** (the families keep their out-of-work adults, not built): the layoff month OX2 mends is the one where
  the at-home adults leave the families. The children-first keep acts only in months short of adults, so where
  HF1 keeps the out of work in their households, those months shrink and it matters less. Neither depends on the
  other.
- **PH1**: not met by any fixture here.
- **RES4** (0.9.225), **ASH2** (0.9.226), **BPM1** (0.9.227) and **MKR1** (0.9.228): merged; none of their files touched. ASH2's rate rule moves the
  played towns, so the m60 line and section 3 read differently on 0.9.226 (above).

## The nightly's KeptTimingCheck (0.9.229): not OX2's, and OX2 is not its mend

The orchestrator's question (2026-11-30 03:17): the nightly lost the harness to an OutOfMemoryError (2 GB) on "the
fund's Activity", 3,974 nodes against GB5's 1,084; is it the closed lots' rows? All on the gate box, nice 19, behind
gates and nights, beside ensembles (so no timing figure here is a verdict).

- **`writtenDown`'s guard does not touch it.** Main ca3527fc8 with the guard alone: the same 56 lots at month 2,100,
  the same 3,974 nodes, out of heap at the same line. Guard on and off, the played city's rows are identical; no row is
  of dust. My own suggestion (a row for each closed lot at each later default swells the page) is refuted on this city:
  the rows on the page are of lots the fund **holds**.
- **OX2's head (d8a344e40), 2 GB:** Activity 718 nodes (Portfolio 629, Search 816, Rules & cash 275), 15 lots, no
  write-down in the last 12 months. It finishes, no OOM: 32 OK, 3 red, all clock lines (below). It is not a mend: the families move the played
  city, and this one holds few bonds of sectors in default. Another batch's city may bring the rows back.
- **Which rows, and since when** (`OX2Run`: the harness's own city to the page that failed, month 2,229, each main from
  0.9.223 on; the last 12 months of the record). No merge between them touched `FundLedger`, `FundView`, `FundScreen`,
  `BondMarket`, `TreasuryFund` or the harness: only the city's path differs.

  | main | lots held | rows WRITTEN_DOWN, last 12 months | Activity's nodes | a fresh page held |
  |---|---|---|---|---|
  | 0.9.223 (7b41beaba) | 49 | 51 (2 months, Freight) | 1,289 | 9.3 MB |
  | 0.9.224 (d5a283570) | 12 | 0 | 569 | 3.9 MB |
  | 0.9.225 (023c5f865, RES4) | 12 | 0 | 569 | 3.9 MB |
  | 0.9.226 (d25256ea6, ASH2) | 77 | 0 (658 in the whole record) | 629 | 4.0 MB |
  | 0.9.227 (4bda8ecc3, BPM1) | 55 | 192 (16 lots a month, Retail) | 2,529 | 19.3 MB |
  | 0.9.228 (ddbe3a946, MKR1) | 122 | 321 (31 to 70 a month; Retail 197, Freight 124) | 3,974 | 30.8 MB |
  | 0.9.229 (ca3527fc8, UX2) | 122 | 321, the same rows | 3,974 | 30.8 MB |

  **0.9.228 (MKR1) is the first with the nightly's 3,974 nodes**, and 0.9.227 (BPM1) the first past 1,289; neither
  changed the ledger. `BusinessDebtManager` writes every bond of a sector down by the month's share of its firms that
  defaulted, so each lot held of a sector in trouble gets a row each month it has defaults (12 a year a lot), and each
  row is about 10 nodes. `FundScreen.acts` makes one line of a month's rule trades, and of nothing else.
- **Why the heap.** Not the page, which is 33 MB once drawn. `KeptTimingCheck.pageCost` makes 30 fresh pages (25 to
  warm, 5 timed) in **one** call of the toolkit's thread. Each posts a `Platform.runLater` (`UserInterface`'s
  `restoreScroll`, by the lambda's shape) that holds the fund's scroller, and so its page and, through
  `FinancesScreen.frameOver`'s binding, its frame, until that call returns. 12 fresh pages in one call: 709 to 1,079 MB
  live, all 12 still held (the chain walked from the toolkit's run queue); the call over, 709 MB; 12 in 12 calls, 709
  MB. Thirty are 0.92 GB over 0.71; the months played in the call and the rest of the 2 GB were not measured apart.
  `KeptBench.release()` (KP5) drains the dirty nodes and cannot see that queue. In the game a draw is a call of its own.
- **The harness to its end, beside main's** (nice 19, no gate; the kept month in ms; main at 4 GB so that it passes
  section 68, OX2 at 2 GB and part of it beside an ensemble; its Sectors line is KT2's, mended on 0.9.231):

  | line | budget | OX2 d8a344e40 | main 0.9.229 | main 0.9.234 |
  |---|---|---|---|---|
  | the Sectors list | 18 | 51.6 red | 71.2 red | 3.3 |
  | the fund's Activity | 92 | 8.5 | 210.9 red | 190.5 red |
  | Household money | 8 | 16.0 red | 26.2 red | 26.9 red |
  | Household money, a cell open | 8 | 15.9 red | 39.9 red | 39.6 red |

  So **main's Household money is red too, where the nightly never came** (it died at 68). It is main's and not the
  families': OX2 reads lower on another city. Not looked into; KT4. The timing harness's
  verdict is the nightly's (`tools/nightly.sh`), not these readings.
- **Not `FundLedger`'s, so not mended here**: FAR1 (the rows, the harness's call) and KT4 are built in batch FAR1, so the
  ship file queues neither (the orchestrator, 12:36). The probes are not committed.

## The trace and the ensemble

REV-OX2's item look on 7321d20bd: SHIP (2026-11-30 03:39).

Not yet run: it follows the review, by the brief's order, on the gate box (`tools/ensemble`), against `docs/ensemble/0.9.228.md`, the newest baseline.

## For the manual

- A family that moves to the city arrives together: the children who come are placed in a household with the
  adults they came with, the month they arrive.
- When a month is short of adults (a layoff), the households with children are kept before the households of
  adults alone. The orphan section is what the builder leaves over: about one orphan in a town of three thousand.
