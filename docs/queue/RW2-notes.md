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
  `arrivalsOf(rule, catalogue)`, parents first. The city's:
  `inventionMonth`, `openFrom`, `arrivalMonth`, `adoptionMonth`,
  `waitMonths`, `arrivalFrom`, `beforeArrival`. `knownFrom`, `isOpen`, the
  month's arrivals and the chase read them.
- **ResearchCatalog** reports a loop of needs on load (`reportLoops`).
- **ResearchPreview** reads the city's arrival and opening and the arrival
  deadline.
- **ResearchView**: the timeline and origins on the city's adoption and
  arrival; `labThreshold` on the arrival deadline; `Discovery.adopted()`;
  `Dates` (invention, research from, arrival, adoption, the wait),
  `arrivalWords`, `datesInfo`.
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
  knowledge out of order"). On the packaged catalogue every link already has
  the parent no later than the child, so it never binds under either rule;
  it binds only on a misdated row, which the harness causes in a parsed
  catalogue.
- ★ **The research preview a player sees is the project rows.** UX23 took
  the dial cards' preview rows off the page (`ResearchScreen`'s GONE note),
  so the place a player chooses work is the RESEARCH PROJECTS list. Each row
  gains a label and its figure (`From abroad` and the arrival month, the
  timeline's own words for it) and an (i) with "Invented abroad", "Research
  from" and "From abroad" a line each (RW1's "What the player sees", first
  row). No text under a control. `ResearchPreview` (the dial forecast, not
  drawn since UX23) reads the same dates so it moves with the rule.
- ★ **Research from is printed no earlier than the founding** (RW1: "later
  of month 1 and W - 120"), in the view only: the model keeps `W - early`
  unclamped, today's arithmetic.
- ★ **`yearsAhead()` is left as it was.** An adopted find would read below
  nothing; none happens on today's dates, and the words for it are RW3's
  screens. `Discovery.adopted()` is there for them.
- **No static cache.** Each `Research` works out its 113 arrivals on first
  use; no shared map, so no threading in the diff.

## Checks

(to come)

## For the manual

Nothing changes in play. The Research page's project rows now say when each
discovery arrives from abroad if the city does not find it first, with the
world's date and the month research on it could start in the (i). When RW3
switches the rule on, those dates part: invention, the start of research ten
years before it, and the arrival twenty years after it.
