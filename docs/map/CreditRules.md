# CreditRules.java - 125 lines · 20 methods · 0 constants · model

`ham/citybuildersim/CreditRules.java` - generated 2026-12-14 by CodeMap; line numbers are as of that run.

> The city's saved rules for lending to households (HO4): the card's rate cap
> and its minimum payment, and the home loan's stress test, GDS and TDS,
> minimum down payment and amortization. Each starts at the constant the
> mechanic was built on (Bank.CARD_RATE_CAP, Bank.CARD_MINIMUM,
> HomeLoan.STRESS_ADD, HomeLoan.GDS, HomeLoan.TDS, HomeLoan.MIN_DOWN,
> HomeLoan.AMORTIZATION_MONTHS), so a city that never moves one plays as it
> did before they were levers, to the bit.
> 
> WHY (HO4, spec-credit-housing section 7): HC1 and HO1 built the card and the
> home loan on Canada's rules as constants, and the player could change none
> of them. BankRules' shape (CBK3): a dial appended, never reordered, saved by
> its place; a save from before a dial reads the dial's default. The bank
> applies them (Bank.credit()), the households' month reads the card's two
> (HouseholdBalance stamps them on each cell before it settles, as it does
> the student loan's rate), and the home market reads the five of the loan
> (HomeLoan.Terms, HomeMarket's closings and contracts). A loan already made
> keeps the amortization it was made over (HomeContracts).

**Uses:** [HomeLoan](HomeLoan.md) (9), [DecisionLog](DecisionLog.md) (3), [Bank](Bank.md) (2)

**Used by (14):** [Bank](Bank.md), [CardCheck](CardCheck.md), [CreditRulesPane](CreditRulesPane.md), [HomeLoan](HomeLoan.md), [HomeMarket](HomeMarket.md), [HomeMarketCheck](HomeMarketCheck.md), [HouseholdBalance](HouseholdBalance.md), [PackageCheck](PackageCheck.md), [PolicyPagesCheck](PolicyPagesCheck.md), [PolicyPreview](PolicyPreview.md), [PolicyPreviewCheck](PolicyPreviewCheck.md), [PolicySaveInventory](PolicySaveInventory.md), [PolicyScreen](PolicyScreen.md), [SaveFileCheck](SaveFileCheck.md)

## Sections

| line | section |
|---:|---|
| 95 | · the rules by name, as their mechanics read them |

## Enum constants

| line | constant | says |
|---:|---|---|
| 26 | `CreditRules.Dial.CARD_RATE_CAP` |  |
| 28 | `CreditRules.Dial.CARD_MINIMUM` |  |
| 30 | `CreditRules.Dial.STRESS_ADD` |  |
| 32 | `CreditRules.Dial.GDS` |  |
| 34 | `CreditRules.Dial.TDS` |  |
| 36 | `CreditRules.Dial.MIN_DOWN` |  |
| 38 | `CreditRules.Dial.AMORTIZATION` |  |
| 40 | `CreditRules.Dial.RETENTION` |  |

## Fields (state)

| line | field | says |
|---:|---|---|
| 43 | `public final String label, explanation` |  |
| 44 | `public final double initial, min, max, step` |  |
| 51 | `private final double[] values` |  |
| 52 | `private transient DecisionLog decisions` |  |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 22 | 104 | **type** `public final class CreditRules` | The city's saved rules for lending to households (HO4): the card's rate cap and its minimum payment, and the home loan's stress test, GDS and TDS, minimum down payment and amortization. |
| 25 | 25 | **type** `public enum Dial` | Saved order: append new rules, never reorder existing ones. |
| 45 | 4 | `Dial(String label, double initial, double min, double max, double step, String explanation)` _(in CreditRules.Dial)_ |  |
| 55 | 1 | `public CreditRules()` | Every rule at its default: the constant its mechanic was built on. |
| 58 | 5 | `public CreditRules copy()` | The same rules, for a preview to move one of: the copy writes nothing to the decision log. |
| 64 | 1 | `public void recordTo(DecisionLog log)` |  |
| 65 | 1 | `public double get(Dial dial)` |  |
| 66 | 6 | `public void set(Dial dial, double value)` |  |
| 74 | 8 | `public static String reading(Dial dial, double value)` | A rule's value in words: the amortization in years, the stress test in points, the rest as percentages. |
| 83 | 3 | `private static double bounded(Dial dial, double value)` |  |
| 86 | 1 | `public void reset()` |  |
| 87 | 1 | `public double[] toSave()` |  |
| 89 | 5 | `public void restore(double[] saved)` | The saved rules; a save from before a rule (or before HO4: null) reads its default. |

### the rules by name, as their mechanics read them (lines 95-125)

| line | len | member | says |
|---:|---:|---|---|
| 98 | 1 | `public double cardRateCap()` | The card's rate cap, a year (Bank.CARD_RATE_CAP by default). |
| 100 | 1 | `public double cardMinimum()` | The card's minimum payment as a share of the balance (Bank.CARD_MINIMUM by default). |
| 102 | 1 | `public double stressAdd()` | The points the stress test adds to the contract rate (HomeLoan.STRESS_ADD by default). |
| 104 | 1 | `public double gds()` | The GDS share of gross income (HomeLoan.GDS by default). |
| 106 | 1 | `public double tds()` | The TDS share of gross income (HomeLoan.TDS by default). |
| 108 | 1 | `public double minDown()` | The minimum down payment as a share of the price (HomeLoan.MIN_DOWN by default). |
| 110 | 1 | `public int amortizationMonths()` | The months a new home loan is amortized over (HomeLoan.AMORTIZATION_MONTHS by default). |
| 112 | 1 | `public double retention()` | The share of each loan sold that the bank must keep (0.05 by default, the US Regulation RR). |
| 119 | 6 | `public int firstTier()` | The first HomeLoan.DOWN_TIERS step a buyer may put down: the first at or over the minimum (within HomeLoan.TOLERANCE). |

