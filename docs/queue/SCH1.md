# SCH1: the 1900 start's schooling and jobs

Jerus, 2026-12-12, desk chat, about 09:15: "Increase the starting elementary,
middle, high school base numbers aka what the city can support before you
build the firsr school". Then: "Why so few fuking high school seats shouldnt
they be equal?" His first brief had it as "say 50 seats at each step".

## Part 0: the founding school seats

The founding school seats (`Education.foundingPlaces`) are equal at all three
levels, plain seat counts, one dial. The sentence above each
dial cites his words.

| start | elementary | middle | high | today |
|---|---|---|---|---|
| 1900 | 200 | 200 | 200 | 44 / 33 / 8 |
| all fitted | unchanged | unchanged | unchanged | 61 / 46 / 73 |

- They are no longer sized from `Healthcare.FOUNDING_CITY`'s 1,200 people by
  the year's share per level. Care and the constabulary stay at 1,200.
- How many teens go to high school in a year stays `SchoolAttendance`'s. The
  seats are there and fill as the year's share rises.
- College, university and faculty are unchanged.
- The build advice and the Education screen still name the first school when
  these seats run out.

## Measured (desk chat, laptop, 0.9.320, AUTO2 seeds 0-15, 480 months, 1900 start)

Median people at month 240 / 325 / 480:

| seats | m240 | m325 | m480 | under 95% of peak at m325 |
|---|---|---|---|---|
| as is (44/33/8) | 4,544 | 4,120 | 6,993 | 13 of 16 |
| 180/140/100 | 4,252 | 3,794 | 6,773 | 14 of 16 |
| 400/300/250 | 4,173 | 3,941 | 6,898 | 12 of 16 |

It does what he asked. It neither helps nor clearly hurts the minute 20-30
shrink, so it is not that fix and is not to be sold as one.

The "all fitted" founding keeps its present seats, so harness cities do not
move for it. The 300-each dial of the first brief is dropped with that start
(Part 2).

## Part 1: jobs ask for a diploma as the equipment arrives

Jerus, 2026-12-12, about 10:05, desk chat, told that nobody under 18 works and
that new towns have about 17% out of work: "Then add a farm, and a few other
buildings that dont require diploma, or have it such that as equipment gets
introduced those that require no diploma now requires diploma that makes sense
right? You get what im saying?" The second way is taken. It replaces ERA1 (why
a 1900 town's works fill later), closed by this and out of the parked list.

- The seam is there: `buildings.json`'s `recipeChanges` "without" jobs. Without
  the piece, a building's old way has fewer DIPLOMA posts and more NO_DIPLOMA
  ones; fitting it brings today's mix. Today's jobs, with everything fitted,
  stay exactly as they are.
- 19 old-way entries do the opposite now, adding DIPLOMA posts in 1900:
  Fabrication Shop +496 and +186 on its 62, Machine Works +571 and +214 on its
  71, Fabrication Works +976 and +366, Oxygen Steel Shop +9,450. Those were
  hands trained at the machine: move most of them to NO_DIPLOMA.
- A building with no equipment (shops, apartments, depots) needs the builder's
  answer: the piece of its day if there is one, else the year (NCES Digest 2019
  table 104.10, adults 25+ with high school: 1910 13.5%, 1940 24.5, 1960 41.1,
  1970 55.2, 1980 68.6, 2000 84.1).
- Jobs that need a college or university band are not part of this.
- No new farm: Mixed, Grain and Livestock Farm stand from 1900, and a Grain Farm
  without its machines already hires about 22, nearly all NO_DIPLOMA. If one of
  them is hard to find or never offered in a new town, the notes say so.
- `apprentice()` (the year's trade share at 18) stays.
- Check what happens as the posts turn to DIPLOMA later (1940-1980), so the
  stall is not just moved to a later decade.

Measured (desk chat, laptop, 0.9.320, AUTO2 seeds 0-15, 480 months, 1900
start, 200/200/200 seats in all four). A flat share all the way to 1940, in
every building, not his gradual one:

| jobs | m240 | m325 | m480 | under 95% of peak at m325 | out of work m240 |
|---|---|---|---|---|---|
| as now | 4,236 | 4,028 | 6,992 | 11 of 16 | 17% |
| DIPLOMA posts x.6, base jobs only | 5,918 | 6,752 | 12,272 | 4 of 16 | 7% |
| DIPLOMA posts x.33, base jobs only | 7,124 | 7,155 | 11,121 | 2 of 16 | 3% |
| DIPLOMA posts x.33, base and the old-way entries | 9,394 | 9,298 | 17,766 | 1 of 16 | 1% |

Runs with a bank failure by m480 hardly move (15, 13, 11, 12 of 16): not this
batch's.

## Part 2: the "All fitted" start goes

Jerus, same message: "Also remove the fitted start".

- The founding screen loses its "YOUR CITY'S EQUIPMENT" block; every city
  starts the 1900 way.
- The engine's own door stays for the harnesses, and an old save founded that
  way still loads.
- Sweep the words that name it: ResearchScreen, SectorScreen. The manual
  follows at its next edition; it is not this batch's.

## Order

It moves the city, so it is a simulation batch: the whole suite, one 80, and
one round of fixtures for all three parts. Jerus, 2026-12-12, asked "both
together, or just the seats?": "Just seats", and ERA1 stayed parked; his
10:05 message then closed ERA1 by Part 1. No new queue row. It starts once
CAP1 (0.9.321) and FRZ2 are through the box, first in line.
