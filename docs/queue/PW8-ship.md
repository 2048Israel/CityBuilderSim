<!-- readiness: provisional -->
## changelog
### {next} — PW8, Homes pay for their power — 2026-12-08, ready, see docs/queue/PW8-notes.md
The households pay their homes' electricity to the utility (spec-electricity Q4, Jerus: "yes, its own batch"): each
cell's draw, the homes it leases and holds by the dwellings' cost weights, is struck at the month's end on the share of
the homes the grid lights, at the residential tariff, and paid at the next settlement as "Power for the home", the
eighth fee part (`HomePower`, `HouseholdBalance`); the utility books it (`MoneyAudit` `+ utilities HomePower`), and it is
household consumption in the month's GDP. The tariff (`RateCase`) is heard once a year on a twelve-month test year at
the cost of service, a revenue requirement over the kWh delivered (Bonbright; FPC v. Hope, 1944): the plants' payroll,
what the plants that ran spent on their kWh, and the standing plants' capital at replacement cost, a level annuity at
the planner's real rate over its life, with their repairs, let in only up to the year's peak hour and NERC's 15%
reserve (used and useful; an overbuilt city's owner bears the rest), and the wires; never a short half-block's VOLL
(`UtilitiesHandler.getTariffPricePerKwh()`, `USEFUL_RESERVE`). Real Estate pays the vacant doors' and the lamp-lit homes'
power; the rent's carry, the owners' costs, a condo's fee and the parking's common cost drop it, and the lender counts
it at the tariff as the heat of a house and a condo. A new home clears its tenant's whole cost: the build hurdle is the
carry and the power times the margin, cleared by the rent and the tenants' bill, the gross rent HUD's Fair Market Rents and
the LIHTC cap count (the young city had overbuilt on the power-free carry, a third of its homes empty; `HousingCheck` 8).
In a city founded the 1900 way a home draws the year's power: its building's draw times the year's US residential customer
over today's (EIA's 10,791 kWh a year, 2022), 0.024 of it in 1912, 0.051 in 1930, 0.36 in 1960 and 0.84 in 1980, the series
(Historical Statistics' S 70, EEI's in the Statistical Abstracts) run on until it reaches today's, so the share is 1 from
December 2000 and no home steps at any month; a home proposed, pending or being built enters the grid's, the wires' and the
works' forecasts and its build card at the draw of the month it will stand (`RealEstate.drawScaleAt`, `NewUnit.drawIn`,
`HomePowerCheck` 11). Saved, no format bump. `HomePowerCheck`; fifteen harnesses restated
or extended (the notes, 4, 7, 8, 10 and 11). The reality check: 1.31-2.29% of the households' spending in 1999-2024 (the median 1.65%) against the
CEX's 2.3%, LongPlaytest asserting the median modern year at 1-4% (the floor lowered for the draw, a quarter to two fifths of a real
home's, until HDY1) and no year past 8.71%, the highest national share Eurostat records (HICP weights, Bulgaria 2004),
the guard against the shortage price passed through, 25-33%; PWP1 (the
playtest's short grid) and HDY1 queued.
Bundled: YTR1, the young city's broke-treasury trap (the orchestrator's call of 2026-12-09, PW8 notes 15). The test player
(`GovernmentPlayer`) read the government's wealth with the vault's foreign reserves and the fund at its marks, and gave the taxes
away while the treasury's own cash was nil; with the profit and sales taxes at nothing, the playtest's ground rule refused
every ground bond, the land ran out and the young city held at 5,000-8,000 people. It now reads the treasury's own position
(`positionYears()`: its cash, the fund at book, less the debt, the vault left out) and gives nothing back while its cash is
under a month of its spending (`CASH_MONTHS`, Canada's Department of Finance's month of net cash flows); `GovernmentPlayerCheck`
causes the three readings that misled it. LongPlaytest's city now grows on: 9,797 people at m604 with $24.9M in the
treasury, 22,549 at m754 and 3.78 million at the end (main's 1.39 million). In 16 seeds, the share of the months m400-m840
with the treasury under 100 falls from 0.12 to 0.01 on main and is 0.02 on PW8. The bank's rescue warrants, the fund's mark
that spiked, are queued as WRT1.
## queued
| HDY1 | The homes' draw at today's customer and the electrified share (PW8 folded the early draw in: a 1900 city's home draws its building's draw times the year's US customer over today's, EIA's 10,791 kWh a year, to December 2000, notes §11 and §12): from then a home draws its building's own, a House 720 kWh a month. Before the fold the 1900 playtest's homes were served 311-373 kWh a household a month before 1950, 7 to 16 times a US home's (22 in 1912, 46 in 1930), and 165-308 after, a fifth of today's 860. LongPlaytest's band floor is 1% for the draw alone (`HOMES_POWER_SHARE_LOW`: 212-273 kWh a home a month in 1999-2024 against a real home's 899, EIA 2022; on the merge before the last mends, another path, 321-365, and 9 years past 4%, which the median band passes, PW8 notes §8): when the draw is real the band returns to every year at 2-4%. At a real draw PW8's tariff (the offer of the dearest plant that ran) would put the share at 7.38-14.29% (the playtest prints it beside each year), so weigh the price level against income too, with PWP1 | [PW8 notes §3, §6, §7, §8](docs/queue/PW8-notes.md) |
| PWP1 | The short grid in a played city (PW8's reality check): main's 1900 playtest's wires carry the founding 10 MW, no Substation built, against an 11.4-11.8 MW draw, so 4 of its 6 half-blocks are short from 1964 at 175-202¢ a kWh and the struck book serves .87-.91 of the load; the Diesel Station (19 MW, its offer 41.56¢ a kWh in 1964 and 16.10¢ in 1979) is never run (on PW8's merge with 0.9.304 it is the dearest plant that ran in every month of 1999-2024); the works, offering at nothing, are paid VOLL for what they sell, and the free founding grid serves 75% of the kWh; the struck price is 111-416¢ a kWh from 1969, about 100 times a home's real one, and every sector pays it. Trace why the grid stays short and the Diesel Station idle. The homes' tariff measured on PW8's 1999-2024 at the dearest standing offer, 3.15-7.38% of the households' spending, and two other rules scaled from it: at the kWh-weighted offer of the plants that ran 0.97-2.22%, at the kept cost 0.91-1.90%; the wires 14-35% of the rule | [PW8 notes §3, §6, §7, §8](docs/queue/PW8-notes.md) |
| AUL1 | AuctionCheck 7's lineup city loses the bank's room before the two-year edge: the room is read once, at m61 (22,255 of face, so HF1's `handRoom` hands nothing), the bank's equity falls from 934.8 to 492.9 by m63 and its room to 0, and the two-year sale past the edge at m64 is short, 84.1 of the 253.6 asked at a stop of 4.35%, and books nothing (the quote's face 0). Red on main 5cd5e72ee (0.9.305) word for word; AuctionCheck is nightly, so no pick had run it. Hand the room again before each of the section's played sales, or trace what took half the bank's equity in two months (HF1 met the same class at m57-60) | [PW8 notes §11](docs/queue/PW8-notes.md) |
| WRT1 | The bank's rescue warrants mark the fund at 1e9-1e11 (PW8's trace, seed 10, m270-m414: `Game.fundWarrantsValue()` 2.4e9-2.2e11 against shares worth 1-10k). `Bank.issuePreferred()` puts a rescue's warrants on `WARRANT_SHARE` x par / last month's price shares, so a rescue bought with the bank's share near its floor (4.69e-11 at m390) carries a count out of all proportion to the bank's shares (the register's city holding is 3.2e6), and `warrantValue()` marks it undiluted at the next quote (0.002-0.005). The fund's worth (`Game.fundValue()`) and GovernmentView's wealth read it; the test player no longer does (YTR1, in PW8). Cap the count at the shares outstanding, or value the warrants diluted | [PW8 notes §15](docs/queue/PW8-notes.md) |
## known-reds
CreditCrunchCheck | fixture: the hand order has actual replacement demand from removed homes | CCF1 | 2026-12-09 | PW8's path with YTR1 folded in, not its money: section 4's seed-13 town ends the crunch short of homes (m270: 595 households, 444 homes, 161 doubled up), and the doors it retires fall short of the order's 378 (6 Low-Rise Apartments of 63). The lender passes 4 of the 6 on the twin, so main's two CCF1 lines pass. Main with the fold alone ends at 625, 463 and 212 and passes whole. The box and the laptop read alike. docs/queue/PW8-notes.md 16
KeptCheck | Government in the panel, Spending, every fold and line open: ...its scroller and content are the same and the scroll is where it was put after every month | GSS1 | 2026-12-08 | GSS1's class: the Spending page, scrolled to the middle, moves when a month turns (month 7117 on PW8's today city, 42.0 to 93.0 px); PW8 draws nothing on that page, its one screen edit being PeopleScreen's
AuctionCheck | ...so a two-year sale opens a NEW line | AUL1 | 2026-12-09 | main's (5cd5e72ee, 0.9.305), word for word on the laptop and on PW8's pick on the box: section 7's lineup city's bank, with room for 22,255 of the city's paper at m61, has none at m63 (its equity 934.8 to 492.9), so the two-year sale past the edge at m64 draws 84.1 of the 253.6 asked and books nothing; PW8 notes §11
AuctionCheck | ...a piece more, the old line not touched, and the new one is the benchmark now | AUL1 | 2026-12-09 | the same sale as the row above: it books nothing, so no piece is added and no new two-year line stands
