# SCH1: the founding school seats

Jerus, 2026-12-12, desk chat, about 09:15: "Increase the starting elementary,
middle, high school base numbers aka what the city can support before you
build the firsr school". Then: "Why so few fuking high school seats shouldnt
they be equal?" His first brief had it as "say 50 seats at each step".

## What

The founding school seats (`Education.foundingPlaces`) are equal at all three
levels, plain seat counts, one dial for each start. The sentence above each
dial cites his words.

| start | elementary | middle | high | today |
|---|---|---|---|---|
| 1900 | 200 | 200 | 200 | 44 / 33 / 8 |
| modern | 300 | 300 | 300 | 61 / 46 / 73 |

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

## Order

It moves the city, so it is a simulation batch: the whole suite, its 80, and
one round of fixtures. Jerus, 2026-12-12, desk chat, asked "both together, or
just the seats?": "Just seats". SCH1 goes alone, at its place in the queue.
ERA1 (works asking for the era's schooling) stays parked and is not folded in.
