# UnemployedHousehold.java - 93 lines · 15 methods · 0 constants · model

`ham/citybuildersim/UnemployedHousehold.java` - generated 2026-12-18 by CodeMap; line numbers are as of that run.

> Adults who are out of work, as one ledger per situation.
> 
> Jerus, 2026-09-11: "we are to add a new household structure called
> unemployed, these are different, these will just sum up by age the
> unemployed... and they will have their own cashflow and stuff."
> 
> Until this class every adult was put in a family at the tier mix of the
> filled jobs, so the out of work shared a tier's wages - an unskilled single
> adult took home $1,262 in a month of 40% unemployment. The families are now
> built from the adults who work (FamilyModel.rebuild), and whoever is left
> is here: one adult per household, no tier, in one of three situations.
> 
>   ON_EI     lost a job, or came for one and did not get it, in the last
>             twelve months; draws Employment Insurance (see Unemployment)
>   OFF_EI    past the twelfth month, or never insured; lives on savings and
>             the credit line, and is evicted when neither covers the rent
>   UNHOUSED  evicted: no rent, no income, going without, sick faster
> 
> THE MONEY FOLLOWS THEM. A worker who loses a job carries their savings and
> debt from the family cells into this row; a hire carries them back; a
> claimant whose twelfth month ends moves theirs from ON_EI to OFF_EI. Weighed
> by grown-ups, like every other move - see HouseholdBalance.followThePeople().
> 
> WHERE THEY LIVE is FamilyModel's: a studio of their own, five to a home
> with their own kind when priced out or short of doors, and no door when
> both valves fail. The rent share that decides is handed in by Game.

**Uses:** [Household](Household.md) (2), [PayTier](PayTier.md) (2)

**Used by (17):** [DeathRecordCheck](DeathRecordCheck.md), [FamilyModel](FamilyModel.md), [Game](Game.md), [HealthCheck](HealthCheck.md), [HomeMarketCheck](HomeMarketCheck.md), [HouseholdAccounts](HouseholdAccounts.md), [HouseholdBalance](HouseholdBalance.md), [HouseholdCheck](HouseholdCheck.md), [HouseholdFlowCheck](HouseholdFlowCheck.md), [HousingChoiceCheck](HousingChoiceCheck.md), [HousingMarket](HousingMarket.md), [HousingMarketCheck](HousingMarketCheck.md), [LongPlaytest](LongPlaytest.md), [Offending](Offending.md), [OutsideCheck](OutsideCheck.md), [PeopleScreen](PeopleScreen.md), [SaveFileCheck](SaveFileCheck.md)

## Enum constants

| line | constant | says |
|---:|---|---|
| 35 | `UnemployedHousehold.Status.ON_EI` |  |
| 36 | `UnemployedHousehold.Status.OFF_EI` |  |
| 37 | `UnemployedHousehold.Status.UNHOUSED` |  |

## Fields (state)

| line | field | says |
|---:|---|---|
| 39 | `private final String label` |  |
| 44 | `private final Status status` |  |

## Methods, in file order

| line | len | member | says |
|---:|---:|---|---|
| 31 | 63 | **type** `public class UnemployedHousehold extends Household` | Adults who are out of work, as one ledger per situation. |
| 34 | 9 | **type** `public enum Status` | Where one of them stands. |
| 40 | 1 | `Status(String label)` _(in UnemployedHousehold.Status)_ |  |
| 41 | 1 | `public String label()` _(in UnemployedHousehold.Status)_ |  |
| 46 | 4 | `public UnemployedHousehold(Status status)` |  |
| 51 | 1 | `public Status status()` |  |
| 54 | 3 | `static boolean eligibleForCareWaiver(Household c)` | The two out-of-work cells with no income. |
| 58 | 1 | `public PayTier tier()` |  |
| 59 | 1 | `public int row()` |  |
| 60 | 1 | `public boolean isRetired()` |  |
| 61 | 1 | `public int grownUps()` |  |
| 62 | 1 | `public int size()` |  |
| 65 | 1 | `public double earningWeight()` | The EI bill is split among those still drawing it. |
| 68 | 1 | `public boolean canBeEvicted()` | Only once EI has ended - Jerus: "EI ends, savings gone". |
| 82 | 1 | `public int stockGroup()` | THE OUT OF WORK CARRY THE UNSKILLED TIER'S MONEY, NOT THE CITY'S. |
| 85 | 5 | `public String label()` | "Out of work, on EI": the status with its first letter lowered, unless that letter opens an acronym (0.7.27; it was all lower case, "on ei" and "ei run out", before). |
| 92 | 1 | `public String key()` | "UNEMPLOYED:ON_EI". |

