# Village1900Check.java - 1,081 lines · 31 methods · 14 constants · harnesses

`ham/citybuildersim/Village1900Check.java` - generated 2026-12-19 by CodeMap; line numbers are as of that run.

> Why the 1900 city stalls (R1g's finding), and what R1g's two switches change: the playtest's village founded the 1900 way, played the
> playtest's way for five years beside its twin founded today's way. Not part of the game.
> 
> WHAT THIS HAS TO PROVE (R1g, 2026-11-19; docs/queue/R1g-notes.md, the cause and the fix). R1d's 1900 playtest stalled: 472 people at month
> 60 and 159 at month 900, against today's city's 1,674 and 23,180. It stalls on two things together, each of which the controls in the notes
> show is not enough alone, and neither is the dated money. Sections 1-4 are the village as R1g found it, both switches off:
> 
>   1. THE TWO CITIES: one founding, the playtest's (LongPlaytest.founding()), one of them founded the 1900 way, both founded and played the
>      way LongPlaytest.main() does it (its switches, the village by hand, the advisor at the run's stops, the automatic works)
>   2. THE RENT: 1901's wages pay for today's homes, so the 1900 village's homes ask a household alone well over TARGET_RENT_BURDEN of
>      its households' take-home in rent (HousingMarket.aloneBurden(); RES3: on the typed market doubled-up households pay little or
>      nothing, so the paid burden is not what a mover reads), and today's twin's ask under DEAR_RENT times the target, the line the
>      village is over (0.331 at month 60 on 0.9.174, 0.232 on 0.9.159), without the founding schools (EDU2) and for the paid burden with
>      them; with them its students are housed and earn nothing, and its homes ask a household alone more, under the village's. So the village doubles up as 1900's households did, two
>      households to a door on paid half shares, a larger share of them than today's twin's, and a mover there weighs a half share's
>      ask (HousingMarket.askedBurden(), the orchestrator's call of 2026-11-25), under a household alone's. The affordability pull still
>      cuts its draw below today's twin's, and the rent is what binds: the pull strikes more off the city the village's jobs and homes
>      would support than the room it leaves the village to grow, and that room (the target over its people, less one) is under today's
>      twin's
>   3. THE SKILLS: the 1900 village's diploma posts outnumber its diploma workers while today's twin's are covered, when a funded public-works order
>      calls the standing builders' crews back in isolated month-60 copies; the unchanged played samples are kept for every
>      other finding. Early builders do some of the same work without the diploma. On the 1900 copy, fitting high-speed tools
>      to a working Fabrication Shop raises its diploma demand. That first export plant meets the historical shortage at the gate month:
>      today's twin's diploma workers cover the plant's diploma posts and the 1900 village's do not, and the village cannot pass the
>      staffing gate, Sector.MIN_STAFFABLE_TO_ORDER
>   4. THE DRAW: the 1900 village draws a smaller share of today's twin's arrivals over the last two of the five years than its
>      affordability pull is of the twin's, so the rent holds it (section 2), and no exporter stands there, its manufacturing held
>      at the staffing gate; and the 1900 village's
>      treasury pays for real road work (on a bond where its cash falls short), services any debt and holds more cash a head,
>      net of what it owes, than today's growing twin,
>      so the dated money (no central bank until 1935) is not what holds it
> 
> ...and the fix, at its switches (on unless -Dr1g.home=off, -Dr1g.apprentices=off or -Dr1g.walk=off; each section fails with its own off):
> 
>   5. THE 1900 HOME (Recipes.HOMES_1900): each of the 1900 village's homes is built at the scale it stands at (Recipes.datedScale();
>      homeScale() with the walk off) of today's twin's (the cash cost as the catalogue states it, the materials and the points; the land not
>      moved), its households are asked under the stalled village's rent, at most DEAR_RENT times the target, and it draws more of
>      the arrivals over the five years than the stalled village does (with the home off the two are one village)
>   6. THE APPRENTICES (PopulationManager.APPRENTICES_1900): the five years' apprentices are the teens who came of age times the year's
>      trade share (ArrivalMix.tradeShareAt()), less those the high school gave the diploma (EDU3), and the village holds more diploma-holders than it would
>      without them: that month's, every one
>   7. TODAY'S CITY DOES NOT MOVE: today's twin played with both switches on is today's twin played with both off, to the bit
>   8. THE WALK (Recipes.HOME_WALK; Jerus, 2026-11-20: the home's "cost moves with WAGES"): each month of the 1900 home's village takes the
>      households' pay once (Recipes.homeScaleOfPay() as the month before ended), the window holding the last Recipes.PAY_MONTHS, and its
>      House stands at their mean, which the village's pay has moved off homeScale(); the months are saved, so the village loaded into a
>      fresh Game from its scratch folder stands where it stood, and a month on, where the unsaved one does, to the bit
>   9. THE LAST HORSE: a farm's crop feeds its horses, then fitting every tractor takes the horse share to zero and the reused output
>      row clears its captive feed (the 1900 played city's reload fault, mended in Sector).
>  10. SCHOOL DIPLOMAS COVER THE QUOTA BEFORE DEGREE OUTFLOW: on the actual Game month, gross school completions cover the apprentice
>      quota while college/university completions take net diploma movement below it; apprentices add nobody and the skilled heads
>      equal an identically founded control's month with apprentices off.
> 
> Every fixture CAUSES its condition: the cities are founded on scratch folders by the playtest's own founding and played by the
> playtest's own advisor and automatic works; section 3 buys ground if needed and orders one Paved Road in scratch copies without advancing the month,
> so real paid work calls for existing standing posts. A paid shop and its refit then exercise the equipment law in the 1900 copy.
> Section 4 reads the separate, unmodified playtest's automatic road order and closed treasury ledger. Section 9 sets fitted
> counts and section 10 seeds a funded school town and finishing
> students through the existing fixtures' model restores. Figures are asserted against the
> model's own constants and methods (RealEstate.TARGET_RENT_BURDEN, Sector.MIN_STAFFABLE_TO_ORDER, Recipes.homeScale(),
> ArrivalMix.tradeShareAt()) and the twins' figures, with the margins below stated once.

**Uses:** [Game](Game.md) (47), [LongPlaytest](LongPlaytest.md) (39), [JobType](JobType.md) (17), [Recipes](Recipes.md) (15), [PopulationManager](PopulationManager.md) (13), [WageBand](WageBand.md) (12), [BuildingsTemplate](BuildingsTemplate.md) (12), [EducationCheck](EducationCheck.md) (12), [AutoBuilder](AutoBuilder.md) (10), [AgeBand](AgeBand.md) (6), [EducationType](EducationType.md) (6), [Sector](Sector.md) (5), [BuildingsStacks](BuildingsStacks.md) (5), [GameFiles](GameFiles.md) (4), [Good](Good.md) (4), [HousingMarket](HousingMarket.md) (3), [ArrivalMix](ArrivalMix.md) (3), [FoundingSchools](FoundingSchools.md) (2), [RealEstate](RealEstate.md) (2), [AdultStage](AdultStage.md) (2), [TimeSkipReport](TimeSkipReport.md) (2), [TreasuryFund](TreasuryFund.md) (2), [Migration](Migration.md) (1), [HousingChoice](HousingChoice.md) (1), [Fitout](Fitout.md) (1), [FleetOrderSweepCheck](FleetOrderSweepCheck.md) (1), [RecipeChange](RecipeChange.md) (1), [BuildAdvice](BuildAdvice.md) (1), [Founding](Founding.md) (1), [PriceLevel](PriceLevel.md) (1)... and 2 more

## Sections

| line | section |
|---:|---|
| 164 | · 2 |
| 234 | · 3 |
| 451 | · 4 |
| 666 | · 5 |
| 710 | · 6 |
| 754 | · 7 |
| 773 | · 8 |
| 831 | · the fixture |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 74 | `Village1900Check.QUIET` | `new PrintStream(OutputStream.nullOutputStream())` |  |
| 84 | `Village1900Check.MONTHS` | `60` | The months the two cities are played: five years, the stall's start (R1d: 472 people at month 60, nobody arriving from month 55). |
| 87 | `Village1900Check.GATE_MONTH` | `30` | The month the exporters' first plant is weighed: the end of the playtest's first skip, its first look after the founding's months by hand. |
| 90 | `Village1900Check.QUIET_MONTHS` | `5` | The last months the arrivals are printed over, five, besides the two years the draw is read over (GROWTH_MONTHS): where a round of homes and posts falls, no longer a stop (EDU3: the 1900 village drew 50.5 in months 56... |
| 93 | `Village1900Check.GROWTH_MONTHS` | `24` | The last months the draw (section 4, since EDU3) and the 1900 home's village growing (section 5) are read over: two years, longer than one round of homes and posts (it stands at its target for five or six months betwe... |
| 96 | `Village1900Check.DEAR_RENT` | `1.5` | How many times TARGET_RENT_BURDEN the 1900 village's households are asked at the least, a household alone: one and a half (R1g measured 2.0 at month 60). |
| 99 | `Village1900Check.CENT` | `0.00001` | One cent in the ledger's thousands of currency units. |
| 102 | `Village1900Check.EXPORTER` | `"Manufacturing"` | The exporters' sector, the advisor's first word on the 1900 village's stall (R1g's probe: "could staff 0% of a Wire & Cable Works now"). |
| 105 | `Village1900Check.FIRST_PLANT` | `"Fabrication Shop"` | The exporters' first plant. |
| 108 | `Village1900Check.HOUSE` | `"House"` | The house the homes are weighed by: the village's own, 60 of them laid by hand at the founding. |
| 111 | `Village1900Check.HOME` | `Recipes.HOMES_1900, APPRENTICES = PopulationManager.APPRENTICES_1900` | The switches as this run was started: each fix section's city plays at its own, so -Dr1g.home=off or -Dr1g.apprentices=off takes it out. |
| 567 | `Village1900Check.SHORTFALL_SLOT` | `10` | The scratch slot the 1900 village is kept in before its works passes, for the shortfall: a check's, never 1-9. |
| 570 | `Village1900Check.SHORTFALL_PLAY` | `"village1900-1900"` | The play whose village is kept for the shortfall: the 1900 village of section 1, no other. |
| 573 | `Village1900Check.SHORTFALL_CASH` | `0.1` | The share of its cash the shortfall leaves the village before the works pass that paid its first road from cash: too little for the road. |

## Fields (state)

| line | field | says |
|---:|---|---|
| 72 | `static int fails` |  |
| 73 | `static PrintStream out` |  |
| 115 | `final boolean the1900Way` |  |
| 116 | `double gateShare` |  |
| 117 | `double arrivalsLate, arrivalsGrowing, arrivalsAll` |  |
| 119 | `double apprentices, apprenticesExpected` | The apprentices of every month, and the coming-of-age teens times the year's trade share less the schools' diploma-holders. |
| 121 | `final java.util.List<Double> took` | Each month played, the pay the walk took at its top (NaN with none), its window's length, and homeScaleOfPay() as the month ended. |
| 122 | `final java.util.List<Integer> windowed` |  |
| 123 | `RoadFunding roads` |  |
| 124 | `Game g` |  |
| 455 | `double cashBefore, debtBefore, groundBefore` |  |
| 456 | `long[] sitesBefore` |  |
| 457 | `double proceeds, face, proceedsThisMonth, capitalThisMonth, groundThisMonth, cityMaterialsThisMonth` |  |
| 458 | `int closingMonth` |  |
| 460 | `boolean keeping` | Whether the village is still kept before each works pass (until its first road on a bond, or its first paid from cash that bought ground), and the month of that cash road (-1: a bond came first, or neither). |
| 461 | `int keptMonth` |  |
| 463 | `final List<RoadOpened> roads` |  |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 70 | 1012 | **type** `public class Village1900Check` | Why the 1900 city stalls (R1g's finding), and what R1g's two switches change: the playtest's village founded the 1900 way, played the playtest's way for five years beside its twin founded today's way. |
| 76 | 1 | `static void check(String label, boolean ok)` |  |
| 78 | 4 | `static void check(String label, boolean ok, String detail)` |  |
| 114 | 13 | **type** `static final class Seen` | What one city shows at the gate month and at the end. |
| 125 | 1 | `Seen(boolean the1900Way)` _(in Village1900Check.Seen)_ |  |
| 128 | 35 | `public static void main(String[] args)` |  |

### 2 (lines 164-233)

| line | len | member | says |
|---:|---:|---|---|
| 166 | 60 | `static void rent(Seen y1900, Seen today, Seen schoolless)` |  |
| 228 | 5 | `static double[] halfShares(HousingMarket market)` | The households in paid half shares and all the households the market's leases hold. |

### 3 (lines 234-450)

| line | len | member | says |
|---:|---:|---|---|
| 236 | 33 | `static void skills(Seen y1900, Seen today)` |  |
| 271 | 20 | `static void workingDepots(Game g)` | Compare a real called-back depot with the catalogue crew for the same number of modern depots. |
| 293 | 65 | `static void workshop(Game g)` | Make the same shop work on the same date before and after a paid high-speed tool fitting. |
| 360 | 77 | `static Game[] aggregateDemand(Game...played)` | One native public-works order calls for the standing crews, without changing either played sample or its calendar. |
| 439 | 11 | `static double[] skillState(Game g)` | Stocks and kept school/apprentice flows observed before and after the fixture's order and native jobs phase. |

### 4 (lines 451-665)

| line | len | member | says |
|---:|---:|---|---|
| 454 | 107 | **type** `static final class RoadFunding` | Reconcile the automatic works pass and its closing budget in the unmodified played town. |
| 462 | 1 | **type** `record RoadOpened(BuildingsTemplate template, long atLeast)` _(in Village1900Check.RoadFunding)_ |  |
| 465 | 72 | `void observe(Game g, boolean after)` _(in Village1900Check.RoadFunding)_ |  |
| 538 | 4 | `void observeSiteSettlement(Game g, double cashBeforeSettlement)` _(in Village1900Check.RoadFunding)_ |  |
| 543 | 11 | `void closed(Game g)` _(in Village1900Check.RoadFunding)_ |  |
| 555 | 5 | `boolean allOpened(Game g)` _(in Village1900Check.RoadFunding)_ |  |
| 562 | 3 | `static boolean cents(double a, double b)` |  |
| 580 | 36 | `static void shortfall(Seen y1900)` | THE BOND PATH, CAUSED (GDV2, REV-GDV2 6): when the played village paid every road from cash, the city as it stood before the works pass of its first that bought ground, kept by the observer, loaded with a tenth of its... |
| 617 | 48 | `static void stall(Seen y1900, Seen today)` |  |

### 5 (lines 666-709)

| line | len | member | says |
|---:|---:|---|---|
| 668 | 41 | `static void home(Seen home, Seen stalled, Seen today)` |  |

### 6 (lines 710-753)

| line | len | member | says |
|---:|---:|---|---|
| 712 | 41 | `static void apprentices(Seen taught, Seen stalled)` |  |

### 7 (lines 754-772)

| line | len | member | says |
|---:|---:|---|---|
| 756 | 15 | `static void todayUnmoved(Seen on, Seen off)` |  |

### 8 (lines 773-830)

| line | len | member | says |
|---:|---:|---|---|
| 775 | 43 | `static void walk(Seen home)` |  |
| 820 | 11 | `static void quietly(Runnable step)` | Runs a step with the console quiet, the model's chatter left out of the report. |

### the fixture (lines 831-1081)

| line | len | member | says |
|---:|---:|---|---|
| 841 | 3 | `static Seen play(String label, boolean the1900Way, boolean home, boolean apprentices)` | A city founded on the playtest's founding, the 1900 way or today's, founded and played as LongPlaytest.main() founds and plays it: the same switches, the automatic works on before the village is laid, the founding's m... |
| 846 | 85 | `static Seen play(String label, boolean the1900Way, boolean home, boolean apprentices, FoundingSchools schools)` | ...and with the founding schools given, or its founding's own where none is (EDU2). |
| 933 | 21 | `static void months(Seen seen, int n)` | Up to n of the player's months (LongPlaytest.runPlayer()), never past MONTHS: the gate weighed at the end of GATE_MONTH, the last arrivals summed. |
| 956 | 11 | `static void weigh(Seen seen)` | The staffing gate on the exporters' first plant, and the diploma posts it wants. |
| 969 | 6 | `static double[] postsByBand(Game g)` | The city's posts by wage band, as the playtest's labour trace adds them. |
| 977 | 25 | `static void lastHorse(Game g)` | R1g: the last horse leaves no feed behind on a reused output row (the played city's reload fault). |
| 1004 | 67 | `static void schoolPlusDegrees()` | REV-R1gc2-1: gross school leavers cover the quota even when degrees make the diploma band's net flow smaller. |
| 1073 | 8 | `static long standing(Game g, String sector)` | How many buildings of a sector stand. |

