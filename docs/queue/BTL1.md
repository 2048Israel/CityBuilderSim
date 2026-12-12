# BTL1: one build-time law

A combined batch, folded at the queue's merge (QM1, 2026-12-09; Jerus, 12-09: "yes small into one batch. see what that
does"). One batch for one session; each member's row stands below as QUEUE.md had it, and its own brief stays the detail.
It ships as BTL1: `ship.sh` deletes the BTL1 row, and every known-reds row of a member names BTL1 now, so it retires
with this batch. A follow-up in this area that passes the filter (`docs/contract.md`, section 1) is added to this brief
as a member, not queued as a row of its own. The links in the rows below are QUEUE.md's, from the repository's root.

- **What it is:** moves the model: an ensemble on the final tree, and serial box time; PW2-F adds a saved field.
- **Order of work:** PW2-F's per-building progress (the saved field) first, then SW5 and SW6 on it, then SW7 and FC2-C (the foreign crews); one ensemble at the end.
- **Known reds now BTL1's:** 2 rows: SW6's PowerPlanCheck; WRS1's HomePowerCheck 11 (i), "played to the month it opens, a House more stands" (the card quotes the crews at every post, the order's month has them less the repairs), red on WRS1's path after HL2 dropped its own row (below).
- **Members:** PW2-F, FC2-C, SW5, SW6, SW7.

## The members

### PW2-F

Its brief: [PW2 notes ★3](docs/queue/PW2-notes.md)

> The build-time floor per building, not per site (REV-PW2, 2026-11-23): PW2 caps a site's monthly work at its points over its months, so a second plant added to a site as the first finishes stands in about half its months (a coal plant in about 30 of 60); each building's own months need per-building progress in BuildingsStacks, a saved field and a reshaping of the sites FC2 also works in (PW2-notes.md ★3)

### FC2-C

Its brief: docs/queue/FC2-notes.md section 6

> Own FC2's consequence under PW2's build-time caps: his month is his book over the threshold's months, but a capped site takes no more than its build time allows (BuildingManager.siteCap()), so where the sites holding his book are capped the month's points past their caps land on the other sites, those quoted at home among them, and his book falls by what he built there (ForeignCrewsCheck 7's Coal Power Plant took 1,449.7 of a month of 4,125; the Houses' site took 2,447 and the Middle School, quoted at home, 229). Not a money error: the builders alone pay the world, the points he built at his book's price, and the swap sits in their margin, the home price their payers paid for work he built and his price for the capped sites' work they build later. Decide whether his month is what the sites holding his book can take

### SW5

Its brief: [brief](docs/queue/SW5.md)

> Combine the crews and site clock: two Coal plants quote 90 months but open in 105 at 4/3 of one plant's cap; a queued plant also owes its floor after the school ahead

### SW6

Its brief: [brief](docs/queue/SW6.md)

> Remove the inherited remaining-site cap artefact: two Wind Farms take 53 months and five take 81 against the individual 36-month lead; six Diesel finish at 73 against a prior mill quote of 40, with that delivery obligation retained red and the tail bounded

### SW7

Its brief: [brief](docs/queue/SW7.md)

> Give home and foreign crews the same multi-unit build-time law: two Coal plants quote 90 months at home and 60 abroad, selling 30 months from a pace no crew should beat

### Filed by HL2 (2026-12-10): the quote's crews against the first month's

> The card's opening month (`siteUnitMonths()` at `getBuildingOutputAtEveryPost()`) counts the repairs against the crews at every post filled; the order's first month has today's crews less the repairs (`getBuildingOutput()`, `workTheFittings()`), a small order hires nobody back, and the sites ordered after it share those points by weight (points to the 0.7). Where the repairs take nearly the whole month the quote and the opening part: HomePowerCheck 11 (i)'s 1930 village on HL2 (730 points, 729.8 of repairs, against 752 for sites at every post) ordered a House at m361 on a one-month quote and opened it at m363; ordered at m369 with 52 points to spare, it shared m370's 55 with a Boutique ordered that month and opened at m371 (`docs/queue/HL2-notes.md`). The quote should read the crews the order will have and the queue it will share them with. HomePowerCheck 11 (i)'s premise is a known red naming BTL1 since HL2.
