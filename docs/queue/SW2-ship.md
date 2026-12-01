<!-- readiness: provisional -->
## changelog
### {next} — SW2, the water works first on the city's own crews while water is short (with ARL1, PB1) — 2026-12-01, ready, see docs/queue/SW2-notes.md
While the city makes less water than it asks for and the player has set no order, the city's own water works that would cover
it take its share of the crews before its other sites, after any death care and the builders' depots served first; only the
buildings the shortage needs, only works that would add something, never another owner's site, never past an order of the
player's. On 0.9.238 a town short with a works on site waited 26, 6 and 13 months in three of sixteen ZERO_HOT seeds (the other
thirteen play the same to the byte) and waits 13, 6 and 10 with the rule; half of the city's share gave 16, 6 and 13 and was not
taken. What the whole holds back is the city's own: one seed's police station opened in m401 for main's m385 (m397 at half). The
shortage read is the last settled month's, saved (`DataSave.waterSettled`; an older or cut save starts at what its services
say), so a purchase, a load or a preview moves nothing; a quote stands in the order its site will once placed, its preparation
first, and a power plant's no sooner than its build time, by whichever hand times it. The construction page's line says when it
acts. WaterFirstCheck: the plant opens in month 9, against 31 without. No save format change.
With it, ARL1, the test player's servicing test counts principal, and the 1900 city's unsettled fees (PB1): The test player borrows by Ontario's Annual Repayment Limit: a year of the book's own coupons and level principal, and the
new bond's, within 25% of a year's tax (it tested the interest alone, at the next bond's rate). `-Dplaytest.servicing=interest`
keeps the old rule, equal to it in all eight traces over 605 months. The first bond refused that the interest alone lends:
m119 on the 1900 city, m64 on today's Rotterdam. The 1900 city grows later (108,000 people at m1200 against 480,000, 4.5M against
5.3M at m2400) and interest stays 45% of tax on Rotterdam at m801-1200, for most of that debt is the automatic builder's. It is
the test player's rule only. PB1: the unsettled fees were RES3's to mend (0.9.216) and are nought; `LongPlaytest`'s nine own-line
bounds are set again from the 1900 city's own runs, none widened. All eight LongPlaytest md5s move by design. docs/queue/ARL1-notes.md.
The ensemble of 80 on 0.9.242 passes its hard criteria 10 of 10 and its info T2 under HIGH falls 32% (a fail): an arm with the old
borrowing rule puts that on ARL1 (SW2 alone -4%, above the line), and three seeds' later growth on it too; ZERO_HOT's population
is 12% lower by it, AUTO2's median is not (docs/queue/SW2-notes.md 5e).
## queued
| ARL2 | The automatic builder borrows within both limits: its 240% of a year's GDP (`AutoBuilder.DEFAULT_DEBT_LIMIT`, the dial) and a year's principal and interest within 25% of the city's own revenue (Ontario's Annual Repayment Limit, as ARL1's test reads it); the player's own borrowing unchanged (the orchestrator's call, 2026-11-30). On today's Rotterdam the automatic builder's 222 bonds ($887bn over 1,400 months) leave interest at 45% of tax at m801-1200 with the test player's own loans held to a quarter (ARL1) | [ARL1 notes 4](docs/queue/ARL1-notes.md#4-what-it-does-the-first-bond-refused-that-main-sold-and-the-end) |
| SW4 | `BuildingManager.siteUnitMonthsAfter()`'s rule branch is unfloored on main: it times a site's next building after another order with no build time (PW2's floor), where `siteUnitMonths()` floors it, so a power plant on site reads as opening sooner after an order than before; it is read in every month of every city (AutoBuilder's slip, WorksValue's schedule). `restartWait()`/`siteMonthsWith()` have no floor either, and `handWait()` has no capped site in it where `ruleWait()` has, so a water works' wait reads a little short while a plant on site is at its cap (the quote and `siteMonths()` agree, only the advance differs). Floor and count them, measure what moves (REV-SW2-C; the hand's and the first group's branches are SW2's) | [SW2 notes 5c](docs/queue/SW2-notes.md#5c-the-second-look-rev-sw2-c-at-8ac5e32e4) |
