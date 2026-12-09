<!-- readiness: provisional -->
## changelog
### {next} — LP1, Banks selling loans — 2026-12-08, ready, see docs/queue/LP1-notes.md
The bank sells packages of its new loans: half of each month's insured mortgages at par or better, and half of its
uninsured mortgages and card balances less what Policy's new "Retention on loans sold" makes it keep (5%), below par
only when its capital rule binds. The city's fund (by a rule) and investors abroad buy, at part 1
of the study's prices to the cent. The bank keeps servicing for a fee, passes on what the borrowers pay, and
the buyers of uninsured loans and cards bear their share of losses (the treasury still pays insured ones). Laxity
widens approvals, and each loan defaults at the laxity it was made at; buyers stop when defaults run half over
what they are used to. A new card,
LOANS THE BANK SOLD, sits on Lending; the fund's Portfolio holds LOANS FROM THE BANK; the bank's statement shows the
sales' gains, the servicing and the interest passed on. Saved whole, no format bump. New PackageCheck; MoneyPagesCheck 18.
Measured: 44% of insured and about 30% of uninsured loans and cards sold over 30 years, against 64% in US agency pools.
## queued
| LP4 | The player's hand on loan packages (REV-LP1 P2-9; UI-first; needs LP1 on main; the orchestrator, 12-09: near the top, behind the rows in flight): the fund's package order by kind (insured, uninsured, cards), saved beside today's one order; the fund's room (LoanPackage.FUND_SHARE of its value less what it holds) as a getter; a FundScreen section for it drawn through Kept, reading getters; and its check. Game.fundBuyPackages stays the seam it calls. LP1 sized it at about 250 lines (model ~50, screen ~120, check ~80) and left it out to keep a money-and-saves batch's review small | [LP1 notes](docs/queue/LP1-notes.md), [spec-credit-housing §2.8](docs/studies/spec-credit-housing.md) |
| LP2 | Households buy the bank's packages through BondMarket (the study's call C5: "households later"); LP1 built the fund and abroad | [spec-credit-housing §2.5, §5 C5](docs/studies/spec-credit-housing.md#5-the-calls), [LP1 notes](docs/queue/LP1-notes.md) |
| LP3 | A price fall's laxity term: loans made at laxity λ default (1 + 4λ) times harder when home prices fall (the study's ★est.). LP1 has no price-fall term in defaults, so its selling bank loses 3.8% more than a keeping one in a fall, where the study's table has 52% (PackageCheck 7). Measure against section 2.5's table | [spec-credit-housing §2.5](docs/studies/spec-credit-housing.md), [LP1 notes, "Measured first"](docs/queue/LP1-notes.md) |
| FRP1 | A sector with crews and revenue but no building of its own gets no picture: `SectorView.View.drawn()` wants a building standing, so a Freight that crews the city's berths and bills the shippers millions (LP1's big city: 36.08M, 98 workers, no building in 2,411 months) is undrawn while the shippers' pictures show it billing. Count crews or revenue in `drawn()`, or say why not on the page; SectorPictureCheck then pairs in the drawn view again | [LP1 notes, "The mends' pick's reds"](docs/queue/LP1-notes.md) |
## known-reds
LongPlaytest | a building on the map moved                        1 time(s), months 2394-2394 | BMV1 | 2026-12-09 | THE MOVES' unexplained move, BMV1's class on main (as PFR1's row at m602): at m2394, on the laptop, 3 Terraces in district (-1,0) moved (drawn 1429->1429, counted 999->999) outside the spill's districts, where the carry in did not change, with no run laid and no mine born (MF1 0, DM5 0). LP1 changes no map, plan or watch code; its economy (the delta's interest and loss routing) moves the playtest's path. docs/queue/LP1-notes.md, "The delta's reds"
