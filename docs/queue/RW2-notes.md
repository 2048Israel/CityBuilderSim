# RW2 - research dates and work, play unchanged

18 December 2026 · [Brief](RW2.md) · [Study](../studies/RW1.md) · [RW1's runs](RW1-notes.md)

Jerus's own row (2026-12-18, about 18:35, desk chat): "Ya rw2, then rw3 after
luanch or before maybe but for now after". RW1's first proposed row: the
research model knows a discovery's three dates apart, play unchanged. RW3,
which switches the rule on, is parked for after the launch.

## The account against the source

RW1 reproduced it on main at `6ed91a2b4`, and main since (to `ec6a128c6`)
changed no research source. One month did three jobs: `Entry.worldMonth()`
was the world's date, the month every city had the code from abroad
(`Research.month`'s arrival loop, `ResearchCatalog.knownFrom` through
`Research.knownFrom`), and, less `lagMonths(field)`, when work could start
(`Research.isOpen`, `ResearchPreview`'s `openFrom[]`). The purse's deadline
(`beforeTheWorld`, in `Research.chaseOf`, `ResearchPreview.chaseOf` and
`ResearchView.labThreshold`) read it too, and the view's `monthHere` and
`sourceOf` compared a find with it, so a find after the world's date would
read "from abroad" on the world's date (RW1: a saved PE14 finish at 300
showed as abroad at 210). The cause is as the brief says; built to it.

## What was built

- **Research, THE DATES.** A `DateRule(earlyMonths, waitMonths)`:
  `HISTORY` (each field's lag, no wait) is every city's; `RW1` (120, 240,
  the dials `RW1_EARLY_MONTHS`, `RW1_WAIT_MONTHS`) is kept for RW3 and the
  harnesses, reached only through the package-private `Research(DateRule)`.
  Pure: `openFrom(rule, e)`, `ownArrival(rule, e)` (no wait for a code dated
  at the founding or before, `FOUNDING_MONTH`), `finishesBefore(...)`,
  `arrivalsOf(rule, catalogue)`, parents first to a fixed point;
  `arrivingIn`, the month's announcements. The city's:
  `inventionMonth`, `openFrom`, `arrivalMonth`, `adoptionMonth`,
  `waitMonths`, `arrivalFrom`, `beforeArrival`. `knownFrom`, `isOpen`, the
  month's arrivals and the chase read them.
- **ResearchCatalog** reports a loop of needs on load (`reportLoops`).
- **ResearchPreview** reads the city's arrival and opening and the arrival
  deadline.
- **ResearchView**: the timeline and origins on the city's adoption and
  arrival; `labThreshold` on the arrival deadline; `Discovery.adopted()`,
  its and `Origin`'s arrival, `yearsGained`, `aheadWords`; `Dates`
  (invention, research from, arrival, adoption, the wait), `researchFrom`,
  `inventionWords`, `arrivalWords`, `datesInfo`; the preview cache keyed by
  the rule.
- **The Research timeline, City History's flags, Build and Sector** say a
  find's years through `aheadWords`; the timeline's line ends at the
  arrival (the same as today's on today's rule).
- **Policy > Research**: each project row ends in a label and its figure,
  "From abroad  Jun 1917", and an (i) with the three dates.

## Calls

- ★ **The rule is a value a city holds, not a switch in the month.** Every
  reader asks the city's `Research`; `HISTORY` gives today's months by the
  same arithmetic (`W - lag`, `W`), so the default trace cannot move, and
  RW3 changes one constructor call. The RW1 values are dials beside it so
  the harnesses can cause W-120, A-1 and A today.
- ★ **Nothing is saved.** The rule is not saved (every loaded city is on
  `HISTORY`, as every city is); every date is derived from it, the catalogue
  and the saved finds. No format raise (main at 69).
- ★ **Parents first in the arrival.** A code never arrives before a code it
  needs (RW1: "release parents first"; "an invalid future row must not confer
  knowledge out of order"). Worked to a fixed point, so codes on a loop of
  needs arrive together at the latest date among them, and a raise reaches a
  whole chain (REV-RW2 6). A month announces its arrivals parents first
  among its own codes, those not linked within the month in the file's
  order whatever their links to other months' (`arrivingIn`, REV-RW2 5). On
  the packaged catalogue every link already has the parent no later than
  the child, so neither binds under either rule: all 104 arrival months
  announce in the file's order and no code moves off its own date (a
  driver, both rules). They bind only on a misdated row or a loop, which
  the harness causes in a parsed catalogue.
- ★ **The research preview a player sees is the project rows.** UX23 took
  the dial cards' preview rows off the page (`ResearchScreen`'s GONE note),
  so the place a player chooses work is the RESEARCH PROJECTS list. Each row
  gains a label and its figure (`From abroad` and the arrival month, the
  timeline's own words for it) and an (i) with "Invented abroad", "Research
  from" and "From abroad" a line each (RW1's "What the player sees", first
  row). No text under a control. `ResearchPreview` (the dial forecast, not
  drawn since UX23) reads the same dates so it moves with the rule.
- ★ **Research from is the first month the city could start** (RW1: "later
  of month 1 and W - 120"), in the view only (`ResearchView.researchFrom`):
  the latest of the founding, the science and the month each code it needs
  is known here, so PE17 reads June 1917 while PE14 waits abroad, not its
  science's June 1911 (REV-RW2 1). The model keeps `W - early` unclamped,
  today's arithmetic.
- ★ **The invention keeps the catalogue's precision** (RW1: "Keep the
  catalogue's printed precision and projection wording on the world date"):
  "Invented abroad: 1917" for the 66 rows whose month history does not
  name, the month for the rest, a projected row's mark after either
  (`inventionWords`, REV-RW2 2). The arrival is a simulation month and
  names one ("A simulation deadline can name a month").
- ★ **A find here never reads below nothing** (RW1: "Never say a city was
  -7.5 years ahead", REV-RW2 7). Found before the world: "4.6 years before
  the world", as today. Found in or after the world's month (an adoption,
  RW1's dates only): "12.5 years before the arrival from abroad". One
  function (`ResearchView.aheadWords`) for the Research timeline's tooltip,
  City History's flags, Build's card and Sector's piece rows; the
  timeline's line ends at the arrival, clipped to the month ("end the line
  at A"), and its "+12.5y" is the years before the arrival, which is what
  `TIMELINE_INFO` already said. Today the arrival is the world's month, so
  every word and line is as it was.
- **No static cache.** Each `Research` works out its 113 arrivals when it
  is made; no shared map, so no threading in the diff. First they were
  worked out on first use, and SaveFileCheck's HBS1 section (every field of
  a live and a loaded game alike) went red twice in the pick: the live
  city's were set, the loaded one's still null. Made in the constructor,
  they are a value of the rule and the catalogue in both.

## Checks

Each new section sets RW1's rule beside today's (`HISTORY`) as the control,
and takes its months from the dials and the catalogue (PE14: world 210, RW1
opening 90, today's 126, RW1 arrival 450; PE17 needs it).

- **ResearchCheck 14** (19 assertions, 6 from the review): today's rule gives history's months
  for all 113 entries; RW1's moves them (a parsed January 1900 row never
  waits); parents first on the packaged file (37 links, 31 entries, none
  binds) and on a parsed misdated row; a parsed loop of needs reported once;
  `DateRule` refuses its out-of-range values; `arrivalFrom`/`knownFrom` move
  codes and never a year, a blank or an unknown code.
- **DiscoveryCheck 21** (22): PE14 opens at W-120 (W-121 shut) under RW1, at
  the field's lag under today's; the city's and the labs' piles survive W-1,
  W and A-1 and go at A, listed once (today's: at W); a tie at A goes to the
  arrival, a find at A-1 is the city's with one purse; PE17 opens on PE14's
  find or arrival; whole runs on both rules, every code found or arrived
  once, purses only on finds, none found at or after its arrival (adoptions:
  0 today, 14 under RW1); a save at W-1, W, W+90, A-1 and A continues
  identically.
- **PrizeCheck 21** (14): the deadline is the arrival (today's equals the
  world's); the chase, `labThreshold`, `labsWanted` and `labTarget` read it;
  the labs' pile at W and A; a find in [W, A) pays one purse to labs and
  schools; a tie at A pays nothing.
- **ResearchPreviewCheck 10** (12, 2 from the review): `path()` matches `Research.month()`
  under RW1 inside [W, A), at the founding and before PE14's W, 30 cities
  each, labs and prizes on; the plan keeps exactly the unknown codes open
  within ten years; PE14 past W and before A is in RW1's plan, not today's.
- **ResearchViewCheck 21** (21, 6 from the review): the timeline and origin on the city's dates
  (RW1's late find HERE and `adopted()`, today's ABROAD on W, as RW1
  measured); `Dates` for all 113 entries under both rules; the (i)'s words.
- **PolicyPagesCheck 8**: each project row in reach shows `From abroad` and
  its date (the world's, on today's rule) and its (i) carries the three
  dates (24 field cards). `PolicyBench.ProblemView` gains `tips`: the bench
  clicks each (i) and reads its popover, since an (i) keeps its text in its
  click and has no tooltip.

**Red first, one site at a time.** 28 one-line mutations of the batch's
code, each copied, changed by perl, compiled apart onto a snapshot of the
classes and run alone, the tree and `target/` untouched
(`cbs/scratch/rw2-mut`); the controls green first (277, 292, 307, 104, 234).
Every one went red in the harness meant for it: the wait ignored (M01:
ResearchCheck 3, DiscoveryCheck 3), the opening on today's lag (M02, also
the preview), parents first dropped (M03), the loop report gone (M04), the
month's arrivals on the world's date (M05: 6), the chase or `beforeArrival`
on the world's date (M06: 6, M25: 8), the preview's arrival, opening,
window or deadline (M07, M08, M08b, M09), `labThreshold` (M12),
`arrivalFrom` not moving codes or moving years (M13, M16), an arrival a
month late (M17: 17, old sections too), the founding exemption (M18),
`knownFrom` (M19), `isOpen` (M20), the rule's refusals (M22), the view's
source, month, research-from clamp, wait words, found-here, years words,
short date and `adopted()` (M10, M11, M14, M15, M23, M26, M27, M28), and
the row's arrival taken off the screen (M21: PolicyPagesCheck). M02 first
passed DiscoveryCheck, whose opening months came from the function it
checks; they come from the dials now and M02 goes red there too. Not
mutable alone: the instance's parents-first lookup (the packaged file has
no misdated row, so it equals the own date by construction; the parsed
catalogue proves the rule).

**Seconds.** The four model sections timed alone on the laptop: 2.8 s cold,
0.9 s warm; the view section and the rows' clicks add little. Nothing was
replaced (the suite's 60 minutes: about 3 s added).

**The pick**, 54 of 330 harnesses for the 30 files, ran on the laptop
(the box away overnight, the orchestrator's laptop slot at 01:21). Green
but for these, each named:

- **SaveFileCheck** HBS1, twice: the arrivals worked out on first use (see
  Calls). Made in the constructor, the section ran again alone: 0 fails.
- **SaveSlotCheck**, the laptop's: SAVE1's "a target that cannot be
  resolved still completes the player's Save" throws `NoSuchFileException`
  on `slot-10.json`. Without the right to make a symbolic link,
  `nativeTargetAlias` makes a junction there with `mklink /J`; once its
  target moves, `ReplayCheck.hashes` walks the folder and Java on Windows
  follows the dangling junction. Main (`ec6a128c6`) on the laptop the same
  (07:26); every green run of it since SAVE1 is the box's.
- **KeptCheck**, the laptop's: three pictures "the same picture at 3
  months, to SHADE_LEVELS" (Government Overview, Household money, Sectors'
  chain) and the paper fixture "the city cannot pay for the best plot"
  (none). WRD1-C's laptop run (12-18 21:59) has the same four lines; the
  box's runs of main show the fixture OK (memory: laptop-played-city).
- **PowerPlanCheck**: known (`docs/notes/gate.txt`).

With the box back (12-19 08:44, `0b1693d7d`), the three ran there:
SaveFileCheck and SaveSlotCheck whole, all passed; KeptCheck without the
laptop's four, its one red the known "Services in the panel, Health,
General care ... made new [Row: (after the top)]" (exit 3, known only;
GDV2's box run of main the same line).

After the review's mends, the pick again on the box (`8768b9b8e`, 12-19
10:20-10:48): 55 of 330 for 32 files, one red line, PolicyPagesCheck
"Who pays > Property with 25 staged, laid wide, its tray given 800 px:
...Apply and Discard inside the window" (a button under the window's foot
by 25). The tray's layout, nothing of RW2's in it; the box's CPU was at
94-99% with 49 starts held, and section 10 took 10.6 s against 5.7 s in
CFW1's box run the same minute (green). Run again alone on the box, same
tree (10:52-10:56): all OK, 1568 assertions.

**Play unchanged.** The default LongPlaytest, traced (`-Dplaytest.trace`),
ran through `batch-check.sh --here LongPlaytest` on the laptop, both
halves: the base (`ec6a128c6`, 12-18 22:39-23:54) and the branch
(`ae7c22f52`, 12-19 07:00-07:36), each exit 0. All eight files are the same
byte for byte (sha256): month, house, pop, bank, bonds, build and labour
2,405 lines each, borrow 30. After the review's mends the branch half
again (`8768b9b8e`, 10:18-10:52, exit 0): the same eight files byte for
byte; and after round 2's mend (`b4f8f1cc3`, 11:28-12:05, exit 0), the
same eight again. The trace did not move, so no ensemble is owed.

## The stranger's review, round 1

REV-RW2 (Codex gpt-6.3-astra) on `8bb956104`, seven findings, all mended
in `0f3892d6f` and `8768b9b8e`, each red first by a one-site mutation that
puts the reviewed code back at that site (`cbs/scratch/rw2-rev`, the same
way as before; the controls green first: ResearchCheck 281,
ResearchPreviewCheck 106, ResearchViewCheck 240, DiscoveryCheck 292,
PrizeCheck 307):

1. **Research from ignored needs.** `researchFrom` takes each need's known
   month. Red: R1, ResearchViewCheck's dates under both rules and "PE17 ...
   needs PE14" (June 1917 today, not June 1911).
2. **An invented month for 66 rows.** `inventionWords`. Red: R2 and R2b,
   "inventionWords(): PE14 ... 1917" and both datesInfo() lines.
3. **The preview cache ignored the rule.** The key leads with
   `research.rule()`. Red: R3, ResearchPreviewCheck 10 part 4, HISTORY read
   first and RW1 read first (month 270, the same inputs; the two answers
   differ).
4. **The W boundary untested.** Finds forced at W-1 and W under RW1, played
   through `month()`: invented then adopted, no wait, one purse, no arrival
   at A. Red: R4a (`adoptedHere` > for >=), R4b (`adopted()`), R4c
   (`inventedHere` <= for <), each "...and a find at 210".
5. **Ties announced in file order.** `arrivingIn` over `parentsFirst`. Red:
   R5 (the file's order), R5b (needs not pulled ahead), "four codes ... A,
   B, X, Y".
6. **A loop let a code arrive before what it needs.** The fixed point. Red
   first on `8bb956104` itself (a driver: MB 606 before MA 726); in the
   harness, R6 (one pass, no repeat) on "a chain listed child first".
7. **"-7.5 years before the world".** `aheadWords` and `yearsGained`. Red:
   R7a ("an adoption under RW1 ... 12.5 years before the arrival from
   abroad"), R7b (the line's years from the world).

Not mutable alone: `month()` calling `arrivingIn` (on the packaged file no
two linked codes share a month), and the screens' one call each to
`aheadWords` and the line's end (no harness reads `ResearchScreen` or
`SectorScreen`'s words; under today's rule they are unchanged).

## The stranger's review, round 2

SHIP on `6ce6d25bd`: 1-4, 6 and 7 mended; 5 partial (P2, no packaged tie
affected). The ordering ran over the whole catalogue before the month's
filter, so a need of a later month's code reordered an unrelated tie: file
order B (1961, needs A), X (1960), A (1960) announced 1960 as A, X. Mended
in `b4f8f1cc3`, one site: `arrivingIn` orders the month's own codes alone
(a path of needs between two codes of one month never leaves it, an
arrival never being before a need's), walking through a found code without
announcing it; `parentsFirst` went. Red first on the unmended tree (the
reviewer's case, "the 1960 tie is announced X, A": `[A, X]` under both
rules), then by mutation: R5e (needs not pulled) on "four codes ... A, B,
X, Y" and the found-code check, R5f (found codes dropped before the walk)
on "D needs F needs G ... F found: G, then D". The five research
harnesses green after it (ResearchCheck 283, ResearchPreviewCheck 106,
ResearchViewCheck 240, DiscoveryCheck 292, PrizeCheck 307); on the
packaged catalogue all 104 arrival months still announce in the file's
order under both rules (the driver).

Main merged after the SHIP (`66238a3c1`, merge `8b84ad79c`): one conflict,
SectorScreen's origin line, which main reworded ("Local discovery May 1973
· 1.5 years ahead of global adoption", "Imported · ...", "Since
founding"). Main's words kept, their years from `yearsGained()` (the
arrival less the find), not `yearsAhead()`: the same today, and under RW1
"ahead of global adoption" is the arrival, never below nothing (finding 7).
KeptCheck's line for that row reads `yearsGained()` the same way. Stale on
the merged tree: 0 firm.

## Slices

The model, the view and the screen are mine; the checks went to three
Gemini helper slices (`helper-slice.sh --helper gemini`, briefs in
`cbs/scratch/RW2-slice-*.md`), each reviewed as a stranger's and run here.

- **1, ResearchCheck and DiscoveryCheck** (1,000 s): clean, kept whole. The
  mutations later found DiscoveryCheck's opening months read from the
  function under test; I took them from the dials.
- **2, PrizeCheck and ResearchPreviewCheck** (2,671 s): clean, kept whole;
  it added the founding month as a case, since founding + 120 is past the
  catalogue's first world date (PE2, month 6).
- **3, ResearchViewCheck and PolicyPagesCheck** (1,120 s): clean, kept
  whole; it found `tractor` is equipment, not a template (so a specimen
  template dated PE14), and that the (i) has no tooltip (so the bench
  clicks it).

## For the manual

Nothing changes in play. The Research page's project rows now say when each
discovery arrives from abroad if the city does not find it first, with the
world's date (the year alone where history gives no month) and the first
month research on it could start (once what it needs is known) in the (i).
When RW3 switches the rule on, those dates part: invention, the start of
research ten years before it, and the arrival twenty years after it.
