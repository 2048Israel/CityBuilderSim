# SW1 — water left short "because the works cannot be staffed": notes

Built by Claude (SW1, headless, started by the orchestrator) on batch/SW1, cut
from origin/main 6a6fedd37 (0.9.229), merged with 126953b8a (0.9.230, UX6) and
d6b54d4e5 (0.9.231, KT2) and 29afb5583 (0.9.232, HBS1). The brief is QUEUE.md's SW1 row (OA1 notes 1).

## 1. What was found: the cause is not the brief's

The brief reads the line "no building the city could staff would move it now"
as the staffing test refusing every water card. It refused none. Traced month by
month with a driver that reads the pass's outcome, the sites, the plant's
staffing, the advice's unit and count, and the builders' points
(target/sw1 on this PC, not committed):

| run | months of the line | outcome | what stood on site | the plant's posts filled | the advice's unit |
|---|---|---|---|---|---|
| 0.9.205 ZERO_HOT seed 6 (d169af247) | m381-402, 22 (the brief's) | AHEAD 22 of 22 | 1 Water Treatment Plant | 0.88-0.99 | 52,500-59,400 of 60,000 |
| 0.9.199 ZERO_HOT seed 15 | 63 | AHEAD 63 of 63 | 1 Water Treatment Plant | the same range | over 0 |
| 0.9.199 ZERO_HOT seed 9 | m228-264 and m377-401 | AHEAD, all | 1 Water Treatment Plant | the same range | over 0 |
| 0.9.229 (6a6fedd37) ZERO_HOT seed 6 | m336-346, 11 | AHEAD 11 of 11 | 1 Water Treatment Plant | the same range | over 0 |
| 0.9.229 ZERO_HOT seeds 9 and 15 | none | - | - | - | - |

`AutoBuilder.step()` found no card, weighed the works on site, set the outcome
AHEAD (they will cover it) - and, the measure still under its margin today,
gave AHEAD the words of NOTHING. One line, three things it could mean, all said
as the staff's. It is every measure's: on 0.9.229 ZERO_HOT seeds 6 and 15 and the
first 1,080 months of AUTO2 seed 3 wrote 1,725 of these lines, for fourteen
measures (Water 178, Through traffic 173, General care 168, Middle school 157,
High school 154, Elementary 138, Childcare 135, Streets 127, Police 88, Power 86
and four more), and not one was for want of staff: about 1,700 were AHEAD with the
works on site, 24 were Power's or its grid's NOTHING with a card that moves it
and no order due. One pass (m152) said Power grid's line twice (section 4, 7).

What really keeps the water short, measured and not mended here (section 3, the
queued rows):

- **The builders.** A works' 44,000 points took 12 to 52 months. 0.9.205 seed 6:
  ordered m379-380, 1,450-2,540 of the city's 8,500-9,290 points a month went to
  it (17-27%), 4,845 points still owed at m402, the run's end. 0.9.199 seed 15:
  103-236 of 595-1,124 a month (345 months quoted at m233) while the city's own
  gravel and paved roads took most of the rest. 0.9.229 seed 6: 1,173-1,600 of
  about 5,000, three Lime Kilns taking about 3,300.
- **The first works' threshold.** A first Water Treatment Plant (60,000 units) is
  warranted at 30% of it, 18,000 units (HW1, FIRST_WORK_SHARE, Jerus's), and the
  founding wells give 8,000, so a town reaches 44% served before it may order,
  and the builders' months come after. 0.9.229 seeds 9 and 15 are short like
  this 89 and 74 months with no line at all: `warranted` is false, so the
  builder is at its target.

## 2. Reality first

- Real waterworks are staffed first and partly. EPA's guidelines (64 FR 5916,
  5 February 1999, Appendix A II.C.2;
  <https://www.govinfo.gov/content/pkg/FR-1999-02-05/html/99-2692.htm>) ask that a
  system be under the responsible charge of a certified operator, that the
  personnel who make process-control decisions be certified, and that a
  designated certified operator be available each shift, "available" meaning on
  site or able to be contacted as needed. They do not ask that every post be
  filled. GAO-18-102 (<https://www.gao.gov/products/gao-18-102>): small utilities
  had difficulty hiring certified operators, and the 11 studied could generally
  meet their current needs. So a plant short of some of its trades runs, at what
  its staff can run: the model's own rule (production x the posts' fill), and the
  test's. Nothing here refuses a plant a trade of which has nobody.
- A works that takes two years to open is real: municipal plants take 24 to 48
  months from groundbreaking to commissioning
  (<https://www.truelook.com/blog/water-treatment-plant-construction>, a vendor's
  figure); El Paso's Pure Water Center 2.5 years
  (<https://www.constructionequipmentguide.com/construction-starts-on-unique-295m-el-paso-water-plant/67641>).
  What no real utility does is order it when its service is already at 44%.

## 3. What changed (★ the calls)

`AutoBuilder` only, and one predicate in `BuildAdvice` (`waitsFor()`, the filter
`firstCompletion()` already had, named so the line and the date read one rule). PL1's diff
was read first: it touches BuildAdvice's power draw lines, and nothing here.

- ★ **The line says why nothing is ordered** (the banner WHY NOTHING IS ORDERED).
  AHEAD with works on site: "Water: 39% served; nothing more is ordered while 1
  Water Treatment Plant on site is to cover it, opening in about 29 months."
  (`onSiteWords()`; the months are `BuildAdvice.firstCompletion()`'s, the
  builders' own quote, as HW1's promise is made; no site output: said as that.)
- `nothingWords()` now reads, in this order: a card that moves the measure and
  no order due yet; the fresh water all treated and no sea (main's words) or no
  works that can stand on the sea's shore; posts nobody is there to fill, with the
  works named ("no building the city could staff would move it now: nobody is
  there to fill a post of a Water Treatment Plant."); and otherwise "no building
  the city could order would move it now." The fresh water's line was already
  main's, at another test (no headroom at all; here no more than a works' own
  draw, 20 units, so one more adds nothing).
- ★ **Said once**: the grid's step that a plant's order takes first (PW9-G's
  `wiresCarry()`) no longer adds its line beside the grid's own step's in the same
  pass. PowerWiresCheck's 3 (a) town has six such months in 16.
- ★ **The staffing test is left as it is**: it reads the plant's own posts at the
  city's fill, which is what the plant gets (section 4, 3: what the advice says
  it will deliver is what the model delivers, to the unit). One limit of it, not
  mended: a trade with no post in the city reads fill 1 (`getJobFillRate`), so
  the first building of a trade nobody in the city holds reads staffed. Water's
  four trades all have posts from the first coal plant, so it was never the cause
  here; moving it moves every measure's counts, the trace and the ensemble.
- ★ **The queue and the threshold are not changed here.** The builders' order is
  T1-B's (the dead first, Jerus's pick); water's works first on the city's own
  crews is the same kind of call, FC3 (in flight) is in BuildingManager, and
  strict-first would starve the roads and wires: queued as SW2 with the
  measurements. HW1's threshold is Jerus's: queued as SW3 with a recommendation
  (read the first works' warrant at its opening date, the demand grown to it).
- ★ **The inbox keeps its one notice** ("autobuild", a line a measure): UX3 is
  rewriting Inbox and Alerts, which read `held()` unchanged.

## 4. The checks

`WaterStaffCheck` (new, 55 assertions, 30 s; registered in AllChecks) on
WorksFinanceCheck's town, its Water Treatment Plant taken out, two Pulp Mills on
its founding wells: 6,270 of 26,051 units, 24% served, demand past the 18,000.

1. The finding, played: 28 months from the first order until the plant opens,
   25 of them short (20-23% served) with the plant on site and nothing more
   ordered. The line names the plant and its months in each, one line, one live
   notice, no other measure's line says the staff, nothing said twice.
2. The figure against the builders' own (28 months), the pass ordering nothing.
3. Short of labour: the two lower trades 62% and 59% filled, the college and the
   university posts 0%. Unit 27,506 of 60,000 = posts' fill; the pass orders it;
   what the advice says it will deliver (34,971) is the model's with it standing.
4. Without labour: nothing ordered with 64,709 in the treasury, the line the
   staff's, once, and one notice over two months.
5. Half the works' cost and the debt limit at 0: nothing ordered or borrowed, the
   money's line.
6. Fresh water spent, with and without sea, with and without labour.
7. The grid's line once (PowerWiresCheck's heldTown: 6 months).
8. A highway and a street on site together (REV-SW1): the street opens in 0.3 months
   and the three Elevated Highways in 509; the line counts and dates the highways.

Red on main (M1, main's words on today's tree, 10 red: section 1 reads
"could staff" in 25 of 25 months at 20-23% served, plus 14 of Elementary, 14 of
Middle school, 7 of Childcare and 4 of General care). Mutations, each red:
M2 AHEAD given nothingWords (3), M3 the figure a month late (1), M4 no staff
branch (3), M5 fresh water never spent (3), M6 the wires' line too (1), M7 the
test refuses a plant any trade of which has nobody (4: section 5's card too), M8 the test reads no
labour (4), M9 a card that moves it is not read (1), M10 the spent fresh works
still read (1), M11 main's words for NOTHING only (4). M12 the line names every road on
site (2b5f38866's rule, 2), M13 the date unfiltered too (2); M2 is 4 since section 8.
M7 and M8 mutate
BuildAdvice's unit: the test the brief names, shown to be load-bearing.

The trace is not moved, only words:

  seed 6, 402 months: csv byte-identical to main's (6a6fedd37), 386,797 bytes
  seed 9, 402 months: csv byte-identical, 386,308 bytes
  seed 15, 402 months: csv byte-identical, 387,396 bytes

(the driver's traces, the same driver on both classes: seed 6's 56 lines differ in
the held line alone, the 11 months above; seeds 9 and 15 not at all. Seed 15's
first main trace was an older driver's; run again, it is the one compared.)

The other harnesses, one at a time on this PC:

  `./batch-check.sh NAME`, each exit 0 on the tree merged with 0.9.231 (WaterStaffCheck
  and AutoBuildCheck again on 0.9.232, and with EssentialWorksCheck and --fast on
  REV-SW1's mend; seed 6's csv again byte-identical there): WaterStaffCheck,
  AutoBuildCheck, AskProceedsCheck, EssentialWorksCheck, WaterCheck,
  WorksFinanceCheck, PowerWiresCheck, AuctionCheck, InboxCheck, SaveFileCheck.
  None of them was changed: no label of theirs read the old words.

`tools/pick.sh` picks ALL 275 (AllChecks' registry line), so a dry run on the
box is owed. "review not needed" by its own reading (no money, saves or
threading in the diff); the brief has a stranger's review at the mends.

## 5. REV-SW1 (the stranger's review at 2b5f38866)

One P1, mended, no second look: through traffic's site map holds every
infrastructure works on site (`BuildAdvice.onSite()`, `roadKind`), so its line
named and counted ordinary roads beside highways while `firstCompletion()` skips
them; a Paved Road opening before the Elevated Highway was named as if it were what
"the first opening" dated. Caused in section 8 on EssentialWorksCheck's town: at
2b5f38866 the line reads "while 1 Paved Road, 8 Gravel Road, 3 Elevated Highway on
site are to cover it, the first opening in about 509 months"; now "while 3 Elevated
Highway on site are to cover it, the first opening in about 509 months". The report
uses `AutoBuilder.awaited()` (what `BuildAdvice.waitsFor()` waits for); the planning
map is untouched. With only streets on site, the line says no order is due. The
streets' own line still names every road on site: a highway takes through traffic
off them and the planner counts it. The ship file's title now says what the batch
does.

## 6. The ensemble

Not owed: nothing the model reads changes (the lines are strings in the
builder's state, `held`, read by the inbox and the Build page). Shown by the csvs
above, main's against the mended classes' for ZERO_HOT seeds 6, 9 and 15, byte
for byte. What seeds 6, 9 and 15 do: on 0.9.229 seed 6 has its line m336-346 and
now says the plant on site and its months in all 11; 9 and 15 have none (short
89 and 74 months under the threshold, no line: SW3).

## 7. What is left

- SW2 (queued): the water works first on the city's own crews while water is
  short, T1-B's shape, with the share the builders would give it: 0.9.205 seed 6
  2,786 points a month against 1,569; 0.9.199 seed 15 491 against 124 (m233);
  0.9.229 seed 6 1,795 against 1,473 to 2,943 against 1,448.
- SW3 (queued): the first works' threshold read at its opening date.
- The month order's test of the town: a plant short of a trade nobody in the
  city holds and no post for (section 3), left as a latent limit.

## For the manual

The inbox's "Automatic building is held back": a measure short of its margin for
which nothing is ordered says the works on site and the months to the first
opening, or why nothing is (fresh water spent, nobody to fill the posts, or no
order due). No edition is this batch's.
