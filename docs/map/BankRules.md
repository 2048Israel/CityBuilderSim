# BankRules.java - 77 lines · 10 methods · 4 constants · model

`ham/citybuildersim/BankRules.java` - generated 2026-12-17 by CodeMap; line numbers are as of that run.

> The city's saved banking rules, shared by lenders and both policy pages.
> WHY (CBK3): the bank's prudential constants were invisible to the player;
> exposing a rule must not quietly change its default or create a second model.

**Uses:** [Bank](Bank.md) (3), [DecisionLog](DecisionLog.md) (3), [CentralBank](CentralBank.md) (1), [Mortgage](Mortgage.md) (1), [BusinessDebtManager](BusinessDebtManager.md) (1)

**Used by (21):** [Bank](Bank.md), [BankCheck](BankCheck.md), [BankRulesCheck](BankRulesCheck.md), [BankRulesPane](BankRulesPane.md), [BusinessDebtManager](BusinessDebtManager.md), [CentralDials](CentralDials.md), [CreditCrunchCheck](CreditCrunchCheck.md), [Game](Game.md), [GoldStandardCheck](GoldStandardCheck.md), [KeptCheck](KeptCheck.md), [KeptPaperFixture](KeptPaperFixture.md), [LargeExposureCheck](LargeExposureCheck.md), [LongPlaytest](LongPlaytest.md), [MoneyPagesCheck](MoneyPagesCheck.md), [Mortgage](Mortgage.md), [MortgageCheck](MortgageCheck.md), [PolicyPagesCheck](PolicyPagesCheck.md), [PolicySaveInventory](PolicySaveInventory.md), [PolicyScreen](PolicyScreen.md), [SaveFileCheck](SaveFileCheck.md), [WholesaleFundingCheck](WholesaleFundingCheck.md)

## Enum constants

| line | constant | says |
|---:|---|---|
| 20 | `BankRules.Dial.WINDOW_SPREAD` |  |
| 22 | `BankRules.Dial.WINDOW_LIMIT` |  |
| 24 | `BankRules.Dial.CAPITAL_MINIMUM` |  |
| 26 | `BankRules.Dial.COUNTERCYCLICAL` |  |
| 28 | `BankRules.Dial.LEVERAGE_MINIMUM` |  |
| 30 | `BankRules.Dial.RESERVE_REQUIREMENT` |  |
| 32 | `BankRules.Dial.MORTGAGE_LTC` |  |
| 34 | `BankRules.Dial.MORTGAGE_DTI` |  |
| 36 | `BankRules.Dial.BUSINESS_LTA` |  |
| 38 | `BankRules.Dial.LARGE_EXPOSURE` |  |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 10 | `BankRules.COUNTERCYCLICAL_DEFAULT` | `0` | No discretionary countercyclical buffer in the existing rule. |
| 12 | `BankRules.RESERVE_DEFAULT` | `0` | No reserve requirement, matching the Fed since March 2020. |
| 14 | `BankRules.MORTGAGE_DTI_DEFAULT` | `0` | No additional debt-to-annual-income limit in the existing mortgage product. |
| 16 | `BankRules.LARGE_EXPOSURE_DEFAULT` | `0` | No large-exposure limit in the existing rule (Bank, NO LARGE-EXPOSURE LIMIT, AND THAT IS DECIDED); Basel's 25% is its reference (LE1). |

## Fields (state)

| line | field | says |
|---:|---|---|
| 41 | `public final String label, explanation` |  |
| 42 | `public final double initial, min, max, step` |  |
| 49 | `private final double[] values` |  |
| 50 | `private transient DecisionLog decisions` |  |

## Methods, in file order

| line | len | member | says |
|---:|---:|---|---|
| 8 | 70 | **type** `public final class BankRules` | The city's saved banking rules, shared by lenders and both policy pages. |
| 19 | 29 | **type** `public enum Dial` | Saved order: append new rules, never reorder existing ones. |
| 43 | 4 | `Dial(String label, double initial, double min, double max, double step, String explanation)` _(in BankRules.Dial)_ |  |
| 51 | 1 | `public BankRules()` |  |
| 52 | 1 | `public void recordTo(DecisionLog log)` |  |
| 53 | 1 | `public double get(Dial dial)` |  |
| 54 | 6 | `public void set(Dial dial, double value)` |  |
| 60 | 5 | `public static String reading(Dial dial, double value)` |  |
| 66 | 3 | `private static double bounded(Dial dial, double value)` |  |
| 69 | 1 | `public void reset()` |  |
| 70 | 1 | `public double[] toSave()` |  |
| 71 | 5 | `public void restore(double[] saved)` |  |

