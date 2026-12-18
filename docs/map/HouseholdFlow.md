# HouseholdFlow.java - 173 lines · 10 methods · 6 constants · model

`ham/citybuildersim/HouseholdFlow.java` - generated 2026-12-18 by CodeMap; line numbers are as of that run.

> A household's month as a Sankey (UX20, docs/queue/UX20.md 8, study UX19A mockup 13): the wages, the EI of an adult out
> of work at its table (HF1) and a pension
> where the household has one, into the tax and the take-home; the take-home into the rent, the shopping basket,
> the fuel, fares and fees, and the month's left over, a closing band; the fees into their eight parts
> (HouseholdAccounts.feePartsFor()), so no band is a remainder. And a tier's month, every household of it, from the
> accounts' rows.
> 
> <p>WHY. Household money's opened cell was a statement only, and its printed lines did not foot: statementFor()
> charged the homes' fuel and the parking bays inside the fees and the page printed neither (UX19A's CHECK, $142.4k
> against $139k). The flow is the statement's picture: every band a figure of statementFor() or feePartsFor(), the
> left over worked out by Sankey.Builder.close() and nowhere else, and the fees node foots only when its parts come
> to the fees (SankeyCheck, HouseholdCheck).
> 
> <p>Tones by kind, never a verdict (ui.Palette's areas): the pay the money blue, the tax the money blue's dark step,
> the rent the building pink, the basket the people teal, the fees the business violet.
> 
> <p>Pure: reads the accounts handed in and changes nothing. All figures in the game's thousands.

**Uses:** [Sankey](Sankey.md) (35), [HouseholdAccounts](HouseholdAccounts.md) (12), [FamilyStructure](FamilyStructure.md) (4), [PayTier](PayTier.md) (4), [Statement](Statement.md) (3), [FamilyModel](FamilyModel.md) (2), [AdultStage](AdultStage.md) (1)

**Used by (11):** [GroceryCheck](GroceryCheck.md), [HomePowerCheck](HomePowerCheck.md), [HouseholdAccounts](HouseholdAccounts.md), [HouseholdCheck](HouseholdCheck.md), [KeptCheck](KeptCheck.md), [OutsideCheck](OutsideCheck.md), [PanelPagesCheck](PanelPagesCheck.md), [PeopleScreen](PeopleScreen.md), [ReadPathCheck](ReadPathCheck.md), [SankeyCheck](SankeyCheck.md), [SaveFileCheck](SaveFileCheck.md)

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 28 | `HouseholdFlow.WAGES` | `"wages", PENSION = "pension", BENEFITS = "benefits", TAX = "tax", TAKE_HOME =...` | The nodes' keys. |
| 35 | `HouseholdFlow.FEE_PARTS` | `List.of(FUEL, FARES, CARE, BANK, INTEREST, HOME_FUEL, PARKING, POWER)` | The fee parts' keys, in the order the flow stacks them and the statement prints them. |
| 37 | `HouseholdFlow.TAX_DOOR` | `"Taxes", HOMES_DOOR = "Homes"` | The doors the flow's nodes carry: the tax to the city's budget, the rent to the homes (the screen says where each goes). |
| 42 | `HouseholdFlow.SHORT_WORDS` | `"Cost more than came in"` | Shopping is an estimate. |
| 48 | `HouseholdFlow.COST_WORDS` | `"What the month cost"` | The take-home node's words when the month cost more than came in: it then carries the short band as well as the take-home, so its figure is the month's cost, and "Take-home" over it said a take-home the household did ... |
| 50 | `HouseholdFlow.HEADS` | `List.of("COMES IN", "", "GOES OUT", "THE FEES")` | The heads over its four columns. |

## Methods, in file order

| line | len | member | says |
|---:|---:|---|---|
| 24 | 150 | **type** `public final class HouseholdFlow` | A household's month as a Sankey (UX20, docs/queue/UX20.md 8, study UX19A mockup 13): the wages, the EI of an adult out of work at its table (HF1) and a pension where the household has one, into the tax and the take-ho... |
| 25 | 1 | `private HouseholdFlow()` |  |
| 53 | 3 | `public static Sankey of(HouseholdAccounts hh, FamilyModel families, FamilyStructure shape, PayTier tier)` | One household of a shape at a tier (the two stages together). |
| 58 | 5 | `public static Sankey of(HouseholdAccounts hh, FamilyModel families, FamilyStructure shape, PayTier tier, AdultStage stage)` | The chosen stage's paid voucher is a source of its own. |
| 65 | 3 | `public static Sankey ofTier(HouseholdAccounts hh, int row)` | The whole tier, including its own share of the sale and the board paid between households. |
| 69 | 3 | `public static Sankey ofTier(HouseholdAccounts hh, int row, double moneyUnit)` |  |
| 74 | 3 | `public static Sankey of(HouseholdAccounts.Statement s, FamilyStructure shape, PayTier tier)` | The complete flow, including for a ledger that budgets against a full basket. |
| 78 | 40 | `public static Sankey of(HouseholdAccounts.Statement s, FamilyStructure shape, PayTier tier, double moneyUnit)` |  |
| 123 | 29 | `public static Sankey month(Sankey detail)` | The month (HHS2), from the same bands as the full breakdown. |
| 153 | 13 | `private static void parts(Sankey.Builder b, double fuel, double fares, double care, double bank, double interest, double homeFu...` |  |
| 168 | 5 | `public static double left(Sankey s)` | The left over as the flow draws it: the closing band's figure, below nothing where the month was short; statementFor()'s left() within a cent. |

