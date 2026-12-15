# HouseholdFlow.java - 188 lines · 10 methods · 6 constants · model

`ham/citybuildersim/HouseholdFlow.java` - generated 2026-12-14 by CodeMap; line numbers are as of that run.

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

**Uses:** [Sankey](Sankey.md) (47), [HouseholdAccounts](HouseholdAccounts.md) (6), [PayTier](PayTier.md) (3), [FamilyModel](FamilyModel.md) (2), [FamilyStructure](FamilyStructure.md) (2), [AdultStage](AdultStage.md) (1), [Statement](Statement.md) (1)

**Used by (8):** [GroceryCheck](GroceryCheck.md), [HomePowerCheck](HomePowerCheck.md), [HouseholdCheck](HouseholdCheck.md), [KeptCheck](KeptCheck.md), [OutsideCheck](OutsideCheck.md), [PanelPagesCheck](PanelPagesCheck.md), [PeopleScreen](PeopleScreen.md), [SankeyCheck](SankeyCheck.md)

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 28 | `HouseholdFlow.WAGES` | `"wages", PENSION = "pension", BENEFITS = "benefits", TAX = "tax", TAKE_HOME =...` | The nodes' keys. |
| 33 | `HouseholdFlow.FEE_PARTS` | `List.of(FUEL, FARES, CARE, BANK, INTEREST, HOME_FUEL, PARKING, POWER)` | The fee parts' keys, in the order the flow stacks them and the statement prints them. |
| 35 | `HouseholdFlow.TAX_DOOR` | `"Taxes", HOMES_DOOR = "Homes"` | The doors the flow's nodes carry: the tax to the city's budget, the rent to the homes (the screen says where each goes). |
| 41 | `HouseholdFlow.SHORT_WORDS` | `"Cost more than came in"` | The short band's words: short enough to stand whole in the first column's label room at the panel's width (PanelPagesCheck 12). |
| 47 | `HouseholdFlow.COST_WORDS` | `"What the month cost"` | The take-home node's words when the month cost more than came in: it then carries the short band as well as the take-home, so its figure is the month's cost, and "Take-home" over it said a take-home the household did ... |
| 49 | `HouseholdFlow.HEADS` | `List.of("COMES IN", "", "GOES OUT", "THE FEES")` | The heads over its four columns. |

## Methods, in file order

| line | len | member | says |
|---:|---:|---|---|
| 24 | 165 | **type** `public final class HouseholdFlow` | A household's month as a Sankey (UX20, docs/queue/UX20.md 8, study UX19A mockup 13): the wages, the EI of an adult out of work at its table (HF1) and a pension where the household has one, into the tax and the take-ho... |
| 25 | 1 | `private HouseholdFlow()` |  |
| 52 | 3 | `public static Sankey of(HouseholdAccounts hh, FamilyModel families, FamilyStructure shape, PayTier tier)` | One household of a shape at a tier (the two stages together). |
| 57 | 27 | `public static Sankey of(HouseholdAccounts hh, FamilyModel families, FamilyStructure shape, PayTier tier, AdultStage stage)` | The chosen stage's paid voucher is a source of its own. |
| 90 | 26 | `public static Sankey ofTier(HouseholdAccounts hh, int row)` | A tier's month, every household of it, from the accounts' rows (getRowWages() and the rest): the wages, the pensions and the benefits in; the tax and the levies on pay; the rent, the basket, the food vouchers' part of... |
| 121 | 24 | `public static Sankey month(Sankey detail)` | The month (HHS2), from the same bands as the full breakdown. |
| 146 | 5 | `private static void food(Sankey.Builder b, double amount)` |  |
| 153 | 3 | `private static void named(Sankey.Builder b)` | The take-home renamed for what it carries where the closing band came in short (COST_WORDS): its figure is then the month's cost. |
| 158 | 8 | `private static void spend(Sankey.Builder b, double rent, double shop, double fees)` | The take-home's three uses. |
| 168 | 13 | `private static void parts(Sankey.Builder b, double fuel, double fares, double care, double bank, double interest, double homeFu...` | The fees' eight parts, in FEE_PARTS' order. |
| 183 | 5 | `public static double left(Sankey s)` | The left over as the flow draws it: the closing band's figure, below nothing where the month was short; statementFor()'s left() within a cent. |

