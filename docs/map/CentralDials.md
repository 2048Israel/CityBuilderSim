# CentralDials.java - 374 lines · 22 methods · 5 constants · interface

`ham/citybuildersim/ui/CentralDials.java` - generated 2026-12-01 by CodeMap; line numbers are as of that run.

> The dials of the central bank, all of them on its page and each drawn one way (UX12): the policy rate, the inflation
> target, how strictly it is held, the share of the term paper it aims at, how far it advances the treasury, how the
> currency is set, and the rules it sets for its holdings and for the commercial bank. A dial is a slider with its step
> ({@link Ladder}), a choice of a few is chips, and no dial is both.
> 
> <p>WHY. UX1's audit 4, worst problem 4: the policy rate and the currency were set on Policy, the four lesser dials
> here, and each of those was drawn three ways at once - a row of preset chips, a slider and its buttons - while the
> key fact, that the rule wanted less than the dial's least and the city sat in deflation, was a grey paragraph. The
> fact is figures now, over the dial they are about.
> 
> <p>WHAT EACH ONE SAYS IS WHAT THE MODEL HOLDS. A control's ends and step are the model's own (DebtManager's,
> CentralBank's, the rules' Dial), it hands the model's own setter a whole step, and its reading is struck from the
> getter at every draw. Where a rule or a law refuses a setting the control is not there to be moved: the policy rate
> under a peg or gold, the auction share while the law forbids direct purchases, gold in a month it has no price.
> 
> <p>The policy rate and the currency are staged, as they are on Policy - the same staged set, so a change proposed on
> one page is the change the other shows - and the rest apply at once. Policy's pages keep the previews behind each
> (UX13 lays those out).

**Uses:** [Kept](Kept.md) (33), [Palette](Palette.md) (21), [PolicyScreen](PolicyScreen.md) (18), [DebtManager](DebtManager.md) (17), [PanelPieces](PanelPieces.md) (13), [ForeignAccounts](ForeignAccounts.md) (11), [HoldingsRules](HoldingsRules.md) (10), [Icons](Icons.md) (9), [Ladder](Ladder.md) (9), [Levers](Levers.md) (8), [Danger](Danger.md) (6), [Money](Money.md) (6), [CentralBank](CentralBank.md) (4), [BankRules](BankRules.md) (4), [PriceIndex](PriceIndex.md) (3), [UserInterface](UserInterface.md) (2), [BankScreen](BankScreen.md) (2), [CentralBankScreen](CentralBankScreen.md) (1), [Expectations](Expectations.md) (1), [PolicyPreview](PolicyPreview.md) (1), [Game](Game.md) (1), [CentralBankStatements](CentralBankStatements.md) (1), [HoldingsRulesPane](HoldingsRulesPane.md) (1)

**Used by (3):** [BankScreen](BankScreen.md), [CentralBankScreen](CentralBankScreen.md), [MoneyBench](MoneyBench.md)

## Sections

| line | section |
|---:|---|
| 104 | THE POLICY RATE |
| 163 | THE TARGET, AND HOW STRICTLY IT IS HELD |
| 210 | ITS HOLDINGS, AND THE TREASURY'S ADVANCES |
| 250 | THE CURRENCY |
| 285 | THE RULES IT SETS |
| 341 | · the pieces |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 54 | `CentralDials.LADDER` | `PanelPieces.CARD_WIDE` | The widths of a card's ladder, effects and figures: the panel's card, which the wide page's two columns hold too. |
| 57 | `CentralDials.RATE_STEP` | `.0005` | The policy rate's step: five basis points, Policy's. |
| 60 | `CentralDials.RATE` | `"dial:rate", TARGET = "dial:target", STRICT = "dial:strict", HOLDINGS = "dial...` | Where a door lands: the card of one dial. |
| 64 | `CentralDials.YOU` | `"You set it", RULE = "The rule sets it"` | Who can hold the policy rate: the player, or the rule. |
| 168 | `CentralDials.TARGET_INFO` | `"The rate of rise the city holds prices to.The rule aims the policy rate at i...` | The target's (i). |

## Fields (state)

| line | field | says |
|---:|---|---|
| 66 | `private final UserInterface ui` |  |
| 67 | `private final BankScreen bank` |  |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 51 | 324 | **type** `final class CentralDials` | The dials of the central bank, all of them on its page and each drawn one way (UX12): the policy rate, the inflation target, how strictly it is held, the share of the term paper it aims at, how far it advances the tre... |
| 69 | 4 | `CentralDials(UserInterface ui, BankScreen bank)` |  |
| 75 | 12 | `void page(VBox p, boolean narrow)` | The page: the six dials, then the two sets of rules. |
| 88 | 4 | `private<N extends Node> N target(String key, N node)` |  |
| 94 | 9 | `private static Region columns(boolean narrow, List<Node> cards)` | Cards down the panel, or down two columns of the wide page, each as tall as it is. |

### THE POLICY RATE (lines 104-162)

| line | len | member | says |
|---:|---:|---|---|
| 109 | 18 | `List<PanelPieces.Figure> rateFigures()` | What the rule wants, where the dial stops, who holds what and the inflation it answers: the key fact, in figures. |
| 129 | 4 | `private String holder(DebtManager market)` | Who holds the rate, over the rate: "You hold", "The rule holds", "The peg holds", "Gold holds". |
| 135 | 27 | `VBox rateCard()` | The rate: what the rule wants in figures, who holds it, the slider. |

### THE TARGET, AND HOW STRICTLY IT IS HELD (lines 163-209)

| line | len | member | says |
|---:|---:|---|---|
| 173 | 21 | `VBox targetCard()` | The target: a slider by half points, and what the rule would set at each. |
| 196 | 13 | `VBox strictCard()` | How strictly: five steps, chips - a choice of five is not a slider. |

### ITS HOLDINGS, AND THE TREASURY'S ADVANCES (lines 210-249)

| line | len | member | says |
|---:|---:|---|---|
| 215 | 17 | `VBox holdingsCard()` | The share of the term paper it aims at: a slider by tenths. |
| 234 | 15 | `VBox advancesCard()` | How far it advances the treasury: a slider by months. |

### THE CURRENCY (lines 250-284)

| line | len | member | says |
|---:|---:|---|---|
| 255 | 24 | `VBox currencyCard()` | How the currency is set: the five ways as chips, what the one picked does, and its Apply. |
| 281 | 3 | `static boolean open(ForeignAccounts fx, ForeignAccounts.Regime now, ForeignAccounts.Regime r)` | Whether a way can be entered this month: gold only while it has a price, or is in force (the model's setRegime refuses it otherwise). |

### THE RULES IT SETS (lines 285-340)

| line | len | member | says |
|---:|---:|---|---|
| 290 | 25 | `VBox holdingsRules(boolean narrow)` | The rules for its holdings (CBK2): its pace, how it shrinks, its auction share - closed while the law is - and the law. |
| 317 | 1 | `static boolean isSwitch(HoldingsRules.Dial d)` | Whether a dial has two settings only, and is chips: how it shrinks, and the law. |
| 320 | 13 | `VBox bankRules(boolean narrow)` | The rules it sets the commercial bank (CBK3), each a slider. |
| 335 | 5 | `private static VBox rule(String name, String info, Node control, String refused)` | One rule: its name with what it does behind the (i), its control, and what refuses it (null: nothing). |

### the pieces (lines 341-374)

| line | len | member | says |
|---:|---:|---|---|
| 344 | 1 | `private void again()` | What a set does once it is the model's: the page drawn again, its scroll where it is. |
| 347 | 3 | `private static FlowPane choice(String[] names, int now, java.util.function.IntConsumer pick, String info)` | A choice of a few: chips, the one in force lit, with its (i) after them (null: none). |
| 352 | 14 | `private static FlowPane choiceOf(String[] names, int now, java.util.function.IntConsumer pick, String info, java.util.function....` | ...some of them shut this month: dimmed, and a press on one does nothing. |
| 368 | 1 | `static String exactShare(double share)` | A share in as few places as say it, one at most: "20%", "12.5%". |
| 371 | 3 | `static String exactMonths(double months)` | Months in as few places as say them, one at most: "6 months", "7.5 months". |

