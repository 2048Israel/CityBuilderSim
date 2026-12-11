# BusinessServices.java - 445 lines · 19 methods · 3 constants · sectors

`ham/citybuildersim/sectors/BusinessServices.java` - generated 2026-12-11 by CodeMap; line numbers are as of that run.

> Somebody else's work, done here, paid for from outside.
> 
> WHY (2026-09-12). Jerus, on why the city plateaus: every job-creating sector
> in the game is either a DOMESTIC SERVICE whose demand is the population
> itself - retail, real estate, construction, healthcare, education, and they
> scale WITH people so they cannot lead them - or the ONE TRADABLE CHAIN of
> ore to steel, which geology gates. Once the domestic sectors are saturated
> and the ore is out, nobody in the city can pay for what another worker would
> produce. That is the wall, and it sits at eight hundred to fourteen hundred
> people past their twelve months of EI in every seed.
> 
> There are exactly three ways out: sell something to foreigners, replace an
> import, or have the government employ people. Inventing occupations is none
> of them - a sector only breaks the stalemate if its output can LEAVE THE
> CITY. This is the first one that does it with labour instead of a deposit.
> 
> THREE RUNGS, one per rung of the education ladder, so that building a
> university finally has a payoff other than staffing a hospital:
> 
>   Contact Centre                support work       mostly unskilled
>   Shared Services Centre        back-office work   diploma and college
>   Engineering Services Office   engineering work   licensed engineers, GATED
> 
> THE MECHANISM IS ALREADY BUILT, which is the best thing about it. An
> export-only BAND good clears at its FLOOR - there is no local demand to lift
> it off the bottom - so revenue per seat is fixed by the world and the wage
> bill is the entire constraint. Which makes the sector self-limiting with no
> new rule: it hires, the labour market walks that band's wage up on
> clamp(tightness^0.5, .70, 4.0), unit cost rises, the expansion test
> (profit >= interest * 1.25) fails, and twenty-four months of losses sheds
> plant. BusinessInvestment.runningCostOf() already prices a prospective
> building's payroll at TODAY's wages, so the brake needs no wiring at all.
> 
> And because the world's price arrives THROUGH THE EXCHANGE RATE, a weak
> currency wins the city contracts and a strong one kills the sector. That is
> offshoring, and it is the model working rather than a special case. Rising
> wages also draw migrants, who add supply, which relieves tightness - so the
> equilibrium is a BIGGER CITY, which is the entire point of the batch.
> 
> NO CEILING ON THE WORLD'S APPETITE, per Jerus. The research says the raw wage
> gap that drives relocation is ten to one but the realised saving is only
> 45-55%, because telecom, management and attrition eat the rest - so work
> actually moves at about a 2x loaded-cost ratio, not a wage ratio. The game
> does not need that separately: the world price already embeds what a client
> will pay, so local loaded cost crossing it IS the threshold, expressed as a
> price. What would falsify the design is a seed where this sector employs a
> third of the workforce and the wage never moves.
> 
> Calibrated on Nova Scotia's own call-centre decade, which is also the best
> evidence the shape is right: 3,700 jobs across 13 centres in 1999, 15,693
> across 53 by 2007 - about 296 seats a centre and 3.5% of provincial
> employment - landed with roughly $8,800 a job of payroll rebates, paying
> $8.50-10.50 an hour where one steelworker went from $16 to $8.75, and then
> shedding two thousand jobs to the Philippines and India inside a decade.
> Boom and bleed, documented. See claude/business-services.md.
> 
> AND THE CITY'S OWN UPKEEP IS BOUGHT OF IT (HL1, 2026-11-11): the treasury's
> care, school, research, safety and transit upkeep and the bank's operating
> cost are work billed to this sector, which imports the share of it a sector
> of its kind imports (sellUpkeep() for the services', sellBankUpkeep() for
> ... (1 more lines in the source)

**Uses:** [Good](Good.md) (18), [BusinessInvestment](BusinessInvestment.md) (7), [Game](Game.md) (6), [JobType](JobType.md) (6), [BuildingsTemplate](BuildingsTemplate.md) (4), [Formats](Formats.md) (2), [SectorStatements](SectorStatements.md) (2), [Sector](Sector.md) (1), [BuildingType](BuildingType.md) (1)

**Used by (11):** [AshbourneMendsCheck](AshbourneMendsCheck.md), [BusinessServicesCheck](BusinessServicesCheck.md), [CardCheck](CardCheck.md), [DistressBleedCheck](DistressBleedCheck.md), [EconomyManager](EconomyManager.md), [Game](Game.md), [GdpCheck](GdpCheck.md), [LongPlaytest](LongPlaytest.md), [PrizeCheck](PrizeCheck.md), [SectorPictureCheck](SectorPictureCheck.md), [Sectors](Sectors.md)

## Sections

| line | section |
|---:|---|
| 125 | · plan |
| 291 | THE CITY'S UPKEEP (HL1, 2026-11-11) |
| 400 | · the screen |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 336 | `BusinessServices.UPKEEP_IMPORTED` | `0.75` | The share of the upkeep it sells the city's services and the bank that it buys abroad when its seats can serve all the rest, the kept share being one less this and no more than what its seats can serve (HL1, HL1-R; me... |
| 339 | `BusinessServices.UPKEEP_SUPPLIES` | `"Upkeep supplies"` | The upkeep's name on its input line. |
| 345 | `BusinessServices.BANK_UPKEEP_SUPPLIES` | `"Bank upkeep supplies"` | The bank's part of the upkeep on an input line of its own, because the national accounts keep it out of their imports: the bank's output is in no term of GDP (HL1, 2026-11-11, the review's finding). |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 77 | 369 | **type** `public final class BusinessServices extends Sector` | Somebody else's work, done here, paid for from outside. |
| 79 | 11 | `public BusinessServices()` |  |
| 92 | 5 | `public double getSeats()` | Seats of every kind, staffed or not - the sector in one number. |
| 105 | 3 | `public double priceOfSeat(Good g)` | What a seat-month of each kind fetches in the city's own money. |
| 116 | 8 | `public double payrollShare()` | Payroll as a share of revenue, at the wages the city is paying now. |

### plan (lines 125-290)

| line | len | member | says |
|---:|---:|---|---|
| 151 | 65 | `public BusinessInvestment.Decision plan(BusinessInvestment plans, Game game)` | Overridden for the same reason Mining and Heavy Industry override it: the generic planner forecasts from LOCAL demand, and BusinessInvestment says so in its own header - "the world is not demand". |
| 223 | 1 | `public double[] retirementDemandAndCapacity(Game game)` | A price taker with no stock: it shrinks on distress, not on a demand reading. |
| 232 | 1 | `public boolean bleedsWhileLent()` | "Twenty-four months of losses sheds plant", as the header says, and it did not (AQ1): the shortfall desk lent the losses and nothing closed until it refused, then everything closed in a year. |
| 239 | 5 | `private double licencesLacking(BuildingsTemplate t, Game game)` | How many licences short of opening one of this template the city is (ASH3, finding 15): its own licensed posts at the share Game.licencesNeededFor() holds the first of a kind to, and what the practices on site will as... |
| 251 | 14 | `public double licencesShort(Game game, JobType licence)` | The licences of this kind the sector waits on (ASH3, finding 15): what the practice nearest to opening is short of, or nothing when one could open or none asks for the kind. |
| 271 | 4 | `private double licencesOnSite(JobType licence, Game game)` | The licences of one kind this sector's practices on site will ask for when they open (BA1, 2026-11-02): each one's licensed posts at the share Game.licencesNeededFor() holds the first of a kind to. |
| 280 | 10 | `private static String licenceLabel(JobType job)` | A licence, in words, without reaching into the UI for it - a sector must not depend on the screen that draws it. |

### THE CITY'S UPKEEP (HL1, 2026-11-11) (lines 291-399)

| line | len | member | says |
|---:|---:|---|---|
| 348 | 3 | `public void sellUpkeep(double bill)` | Upkeep the city's five services have paid (care, schools, research, safety, transit), billed to this sector this month: other revenue now, the imported share its input. |
| 353 | 3 | `public void sellBankUpkeep(double bill)` | What the bank paid to run this month, billed to this sector: other revenue now, the imported share its input on BANK_UPKEEP_SUPPLIES. |
| 358 | 8 | `public void sellHouseholdEmergencies(double bill, double salesTaxRate)` | Emergency repairs and replacement services brokered abroad for households (HC1). |
| 372 | 5 | `public double upkeepCapacity()` | What a month of its seats could bill at capacity, in the city's own money: every kind's seats at what the world pays for a seat-month (priceOfSeat(), the price the screen shows). |
| 382 | 5 | `public double upkeepKept()` | What of the upkeep billed since the last strike it has kept, read off the pending ledger it was booked on: the whole sold less the imported lines (HL1-R). |
| 393 | 6 | `private void sellUpkeepOn(String line, double bill)` | The one body of both: the whole bill is other revenue, and of it the share the seats cannot serve (or the dial's, if more) is booked as an imported service on the line called {@code line}. |

### the screen (lines 400-445)

| line | len | member | says |
|---:|---:|---|---|
| 403 | 38 | `public List<Line> ownLines(Game game)` |  |
| 444 | 1 | `public ham.citybuildersim.SectorStatements.Format statementFormat()` | Its formal statements' format (0.7.74, spec-sector-statements 4.6): a service, read by its revenue a worker. |

