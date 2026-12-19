# HealthCheck.java - 2,251 lines · 14 methods · 7 constants · harnesses

`ham/citybuildersim/HealthCheck.java` - generated 2026-12-19 by CodeMap; line numbers are as of that run.

> Sickness: what it moves, and - much more importantly - what it does not.
> 
> The specification was one sentence: "it modifies the fillrate, but doesnt
> reduce workforce." Almost every assertion here is a way of saying the second
> half of that, because the second half is what a plausible implementation gets
> wrong. Cutting the workforce would have been a smaller change and would have
> looked identical on the output line - and would have quietly cut the wage
> bill, the wage tax, the households' income and the rent they can afford, none
> of which anybody asked for.
> 
> NUMBERS ARE COMPARED AGAINST THE MODEL'S OWN CONSTANTS, not against literals.
> That rule has been earned five separate times in this codebase: an assertion
> pinned to .06 or to 2.25 tests that nobody edited the harness, not that the
> mechanic works.
> 
> WHAT THIS HAS TO PROVE, section by section: (1) the buildings know what
> they treat and the founding endowment is the pyramid's; (2) coverage sets
> the baseline sick rate; (3) outbreaks happen and end; (4) the same month
> rolls the same way; (5) output falls and the workforce does not; (6) an
> unstaffed hospital treats nobody; (7) what care does to mortality and
> births; (8) burial, cremation and the backlog; (9) senior care draws people
> in; (10) somebody pays for all of it, and the households paid what the city
> collected; (11) a skip reports the epidemic it lived through. And since the
> clinic had a price (2026-09-19): (12) the fee scale scales the three care
> fees and not the funerals, nobody pays at 0, and the break-even scale is
> struck from the city's own figures; (13) a household that cannot pay goes
> without care rather than without food, the rule in both directions, and a
> poor city at a high fee is a sicker city that buries a larger share of its
> people, and of its old, than at the founding fee;
> (14) a city that can pay is served exactly as it was, at zero tolerance;
> (15) the premium raises rate times the wage bill into the treasury, shows on
> the households' statement, and fees 0 with a premium serves the same people
> as fees 1x without one. The city covers the two no-income cells only with
> the waiver on. (16) The dials and the outstanding bill survive a save and a reform.

**Uses:** [Healthcare](Healthcare.md) (106), [CareType](CareType.md) (104), [Health](Health.md) (47), [AgeBand](AgeBand.md) (41), [TaxPolicy](TaxPolicy.md) (34), [Game](Game.md) (27), [Household](Household.md) (26), [PopulationCohorts](PopulationCohorts.md) (16), [Migration](Migration.md) (11), [PriceLevel](PriceLevel.md) (11), [BuildingManager](BuildingManager.md) (9), [BuildingsTemplate](BuildingsTemplate.md) (8), [Good](Good.md) (6), [UnemployedHousehold](UnemployedHousehold.md) (6), [PolicyPreview](PolicyPreview.md) (6), [CellSpread](CellSpread.md) (6), [JobType](JobType.md) (5), [HouseholdBalance](HouseholdBalance.md) (5), [HouseholdAccounts](HouseholdAccounts.md) (5), [PayTier](PayTier.md) (4), [TimeSkipReport](TimeSkipReport.md) (4), [EconomyManager](EconomyManager.md) (3), [Retail](Retail.md) (3), [GameFiles](GameFiles.md) (2), [Founding](Founding.md) (2), [FamilyModel](FamilyModel.md) (2), [NationalAccounts](NationalAccounts.md) (2), [MoneyAudit](MoneyAudit.md) (2), [Unemployment](Unemployment.md) (2), [TempDirs](TempDirs.md) (1)... and 7 more

## Sections

| line | section |
|---:|---|
| 64 | · 1. the buildings know what they treat |
| 188 | · 2. coverage sets the baseline |
| 216 | · 3. outbreaks actually happen |
| 300 | · 4. the same month rolls the same way |
| 340 | · 5. THE POINT: output falls, nobody does |
| 556 | · 6. an unstaffed hospital treats nobody |
| 596 | · 7. what care does to mortality |
| 711 | · 8. death care |
| 782 | · 9. senior care draws people in |
| 817 | · 10. and somebody pays for all of it |
| 961 | · 11. a skip cannot hide an epidemic |
| 998 | · 12. the fee has a dial, and the funerals do not |
| 1113 | · 13. who can afford the clinic |
| 1587 | · 14. the unchanged case, at zero tolerance |
| 1680 | · 15. the premium |
| 1880 | · 16. both dials survive a save, and a reform |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 2032 | `HealthCheck.BETWEEN_THE_BILLS` | `Math.sqrt(TaxPolicy.MAX_HEALTH_FEE_SCALE / TaxPolicy.DEFAULT_HEALTH_FEE_SCALE)` | Where a poor household's money is left, in bills: the geometric middle of the span from the founding fee's bill to the dial's top (HX1, RN1-F). |
| 2039 | `HealthCheck.MATERIAL_TURNED_AWAY` | `.05` | HX1: how much more of the care offered the dear twin must turn away than the founding fee's, a fraction: five points. |
| 2042 | `HealthCheck.FEE_PRICED_OUT` | `1e-4` | The most share of the heads a standard fee may leave unpaid in section 15b's town beyond the out of work with no income, whose every other cell of half a household pays whole (the .026 that cannot read 1.4e-5). |
| 2045 | `HealthCheck.HEADS_DRIFT` | `.01` | The most a month's deaths, births and migration after the clinics' reading move a care's heads, as a share: what the clinics were handed is the no-income's share at the heads now within it (MED2: .32% for childcare, .... |
| 2117 | `HealthCheck.CHARGED` | `new java.util.IdentityHashMap<>()` | What each cell was charged for care in the month just run (the bill its last plan struck), by cell: betweenTheBills() reads the month's money before that bill. |
| 2119 | `HealthCheck.LIFTED` | `new java.util.IdentityHashMap<>()` |  |
| 2183 | `HealthCheck.BEDS_AHEAD` | `1.2` | HX1: how many places the clinics keep ahead of the people: a fifth over. |

## Fields (state)

| line | field | says |
|---:|---|---|
| 44 | `static int fails` |  |
| 2120 | `static double biggestLiftError` |  |

## Methods, in file order

| line | len | member | says |
|---:|---:|---|---|
| 42 | 2210 | **type** `public class HealthCheck` | Sickness: what it moves, and - much more importantly - what it does not. |
| 46 | 6 | `static void check(String label, double actual, double expected, double tol)` |  |
| 53 | 4 | `static void assertTrue(String label, boolean ok)` |  |
| 58 | 1965 | `public static void main(String[] args) throws Exception` |  |
| 2048 | 7 | `static void drainForCare(HouseholdBalance hb)` | Drain all cells because savings follow workers into unemployment. |
| 2057 | 27 | `static void checkUnpaidCare(Game g, double duty)` | Recover the city's shortfall from the fees left after Retail takes back its share. |
| 2086 | 9 | `static void splitClaims(Unemployment u)` | Keep the pool fixed and divide its claimants equally among the three statuses. |
| 2097 | 3 | `static boolean withNoIncome(Household c)` | An out-of-work household with no income (MED2): its EI run out, living on what is left of its savings and credit, or evicted (UnemployedHousehold.Status OFF_EI, UNHOUSED). |
| 2105 | 10 | `static double noIncomeShare(Game g, CareType care)` | Of a kind of care's places in a city, the share the out of work with no income did not pay for (MED2): their heads times the part of their bill they skipped, over every head, by Game.careAffordability()'s own weights ... |
| 2118 | 1 | **type** `record CareLift(double bill, double walletSeed, double spreadSeed, double extraCash)` |  |
| 2123 | 12 | `static double bufferForCashAfterGap(double gap, double left)` | The buffer mean that leaves `left` after `gap`, keeping the native lognormal spread. |
| 2147 | 34 | `static double betweenTheBills(Game town)` | HX1, RN1-F: the households the drain left short of a basket are given the savings that leave them, after the month's rent, fixed bills and the shopping they planned, a basket and BETWEEN_THE_BILLS of the founding fee'... |
| 2192 | 11 | `static int keepBedsAhead(Game town, int standing, int[] plan, int month, boolean first)` | HX1, CU2's path: the Walk-in Clinics standing, more added the month the people outgrow BEDS_AHEAD of their places, so that every twin has a place for every person whatever path the city takes (a fixed twelve clinics h... |
| 2205 | 9 | `static void stock(Game g)` | A city with enough in it that the sectors have something to lose. |
| 2232 | 11 | `static void trucksKeepUp(Game town)` | THE TRUCKS KEPT AHEAD OF THE PLANT, SO THE FEE IS THE ONLY DIFFERENCE BETWEEN THE TWINS (FR2, 2026-10-18). |
| 2244 | 7 | `static void cleanUp(Path root)` |  |

