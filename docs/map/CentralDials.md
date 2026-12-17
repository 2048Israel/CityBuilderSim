# CentralDials.java - 728 lines · 37 methods · 11 constants · interface

`ham/citybuildersim/ui/CentralDials.java` - generated 2026-12-17 by CodeMap; line numbers are as of that run.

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
> 
> <p>UX22 (mockup 13) made the page the one home of every dial: a verdict on the gap between the dial and its rule with every rate in the city
> on one line, the market's path beside the dial (Finances' card, docked in the panel), and the currency's reform (Policy's, a row with its
> confirm and a preview struck by Game.afterReform()), with jump chips to each.

**Uses:** [Kept](Kept.md) (64), [Palette](Palette.md) (45), [DebtManager](DebtManager.md) (43), [PolicyScreen](PolicyScreen.md) (27), [Icons](Icons.md) (19), [PanelPieces](PanelPieces.md) (14), [ForeignAccounts](ForeignAccounts.md) (14), [Danger](Danger.md) (11), [Pieces](Pieces.md) (10), [Ladder](Ladder.md) (10), [HoldingsRules](HoldingsRules.md) (10), [Levers](Levers.md) (8), [Game](Game.md) (7), [Denomination](Denomination.md) (6), [Money](Money.md) (6), [PriceIndex](PriceIndex.md) (4), [FinancesScreen](FinancesScreen.md) (4), [CentralBank](CentralBank.md) (4), [BankRules](BankRules.md) (4), [BankScreen](BankScreen.md) (3), [CentralBankScreen](CentralBankScreen.md) (3), [UserInterface](UserInterface.md) (2), [Formats](Formats.md) (2), [YieldCurve](YieldCurve.md) (1), [GameLog](GameLog.md) (1), [Expectations](Expectations.md) (1), [PolicyPreview](PolicyPreview.md) (1), [CentralBankStatements](CentralBankStatements.md) (1), [HoldingsRulesPane](HoldingsRulesPane.md) (1)

**Used by (9):** [BankScreen](BankScreen.md), [CentralBankScreen](CentralBankScreen.md), [FinancesScreen](FinancesScreen.md), [GovernmentScreen](GovernmentScreen.md), [MoneyBench](MoneyBench.md), [PolicyScreen](PolicyScreen.md), [SectorScreen](SectorScreen.md), [SummaryScreen](SummaryScreen.md), [TradeScreen](TradeScreen.md)

## Sections

| line | section |
|---:|---|
| 143 | THE VERDICT, THE MARKET'S PATH AND THE REFORM (UX22, mockup 13) |
| 387 | THE POLICY RATE |
| 513 | THE TARGET, AND HOW STRICTLY IT IS HELD |
| 561 | ITS HOLDINGS, AND THE TREASURY'S ADVANCES |
| 601 | THE CURRENCY |
| 637 | THE RULES IT SETS |
| 695 | · the pieces |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 67 | `CentralDials.LADDER` | `PanelPieces.CARD_WIDE` | The widths of a card's ladder, effects and figures: the panel's card, which the wide page's two columns hold too. |
| 70 | `CentralDials.RATE_STEP` | `.0005` | The policy rate's step: five basis points, Policy's. |
| 73 | `CentralDials.RATE` | `"dial:rate", TARGET = "dial:target", STRICT = "dial:strict", HOLDINGS = "dial...` | Where a door lands: the card of one dial. |
| 77 | `CentralDials.VERDICT` | `"dial:verdict", EXPECT = "dial:expect", REFORM = "dial:reform"` | ...and (UX22) the verdict on the rate line, the market's path beside the dial (wide: a card of the page's column) and the reform's row. |
| 80 | `CentralDials.DOCK` | `"central-dials"` | The key the market's path is docked under beside the panel (PageDock): the dials' own. |
| 83 | `CentralDials.JUMPS` | `{ "The rate", "The rule", "The currency", "Holdings", "Advances", "Reform" }` | The jump chips' words, the card each lands on and its icon, in the page's order (mockup 13). |
| 84 | `CentralDials.JUMP_KEYS` | `{ RATE, TARGET, CURRENCY, HOLDINGS, ADVANCES, REFORM }` |  |
| 85 | `CentralDials.JUMP_ICONS` | `{ Icons.PERCENT, Icons.SCALES, Icons.EXCHANGE, Icons.VAULT, Icons.CEILING, Ic...` |  |
| 91 | `CentralDials.YOU` | `"You set it", RULE = "The rule sets it"` | Who can hold the policy rate: the player, or the rule. |
| 94 | `CentralDials.YOURS` | `"In your hand", RULES = "In the rule's hand"` | ...where the currency ties the rate and neither sets it: whose hand it is in (handWords() says whose the spread is). |
| 518 | `CentralDials.TARGET_INFO` | `"The rate of rise the city holds prices to.The rule aims the policy rate at i...` | The target's (i). |

## Fields (state)

| line | field | says |
|---:|---|---|
| 88 | `String lit` | The jump chip last landed on, lit, kept through a redraw. |
| 96 | `private final UserInterface ui` |  |
| 97 | `private final BankScreen bank` |  |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 64 | 665 | **type** `final class CentralDials` | The dials of the central bank, all of them on its page and each drawn one way (UX12): the policy rate, the inflation target, how strictly it is held, the share of the term paper it aims at, how far it advances the tre... |
| 99 | 4 | `CentralDials(UserInterface ui, BankScreen bank)` |  |
| 109 | 17 | `void page(VBox p, boolean narrow)` | The page (UX22, mockup 13): the jump chips, the verdict on the rate line, then the dials - the rate, the market's path beside it (docked in the panel, a card of the wide page's column), the target and how strictly, th... |
| 127 | 4 | `private<N extends Node> N target(String key, N node)` |  |
| 133 | 9 | `private static Region columns(boolean narrow, List<Node> cards)` | Cards down the panel, or down two columns of the wide page, each as tall as it is. |

### THE VERDICT, THE MARKET'S PATH AND THE REFORM (UX22, mockup 13) (lines 143-386)

| line | len | member | says |
|---:|---:|---|---|
| 156 | 7 | `Node jumpRow()` | The chips that jump to a dial's card, the one last landed on lit. |
| 165 | 1 | **type** `record Verdict(String head, String tone, String tag, String says)` | What the verdict says, worked out without drawing it (pure: the probe reads it): its headline, the tone of it, who holds the dial, and its sentence. |
| 171 | 22 | `Verdict verdict()` | The gap between the dial and its rule: who holds the dial, how far it is from where the rule says (amber while the player holds it off the rule), what prices are doing and what the rule wants. |
| 195 | 1 | **type** `record Mark(double at, String name, String colour, boolean dashed, String tip)` | One rate on a scale: where, its name and colour, dashed or solid, and its tooltip. |
| 202 | 12 | `static Node scaled(List<Pieces.ScaleRow> rows, double scale, List<Mark> marks, double nameWidth, double figureWidth)` | Rows on one scale with rates marked across them (Pieces.scaleRows()), each rate named in a key under the scale, in the order they stand on it. |
| 219 | 12 | `private Node rateLine(double rate, double want, boolean moved)` | THE RATE LINE: the dial as a bar, every other rate in the city a rule across it, named in the key under it (PolicyScreen.rateMarks(), the same marks as Policy's own line), on 0 to a quarter past the highest, never und... |
| 233 | 18 | `private VBox verdictCard()` | THE VERDICT: who holds the dial and how far it is from its rule, over every rate in the city on one line (PolicyScreen.rateLine()). |
| 256 | 27 | `VBox expectDock(boolean docked)` | WHAT THE MARKET EXPECTS OF THE DIAL (Finances' expectCard(), moved here): the dial today and where it expects it in a year, in five and at last, as four bars; the rule's own rate; and what that says. |
| 285 | 11 | `private static VBox pathBar(String name, double value, double top, boolean today)` | One of the path's four bars: the rate over a column as tall as it is against the tallest, and when it is. |
| 302 | 75 | `VBox reformCard()` | CURRENCY REFORM (Policy's, moved here): a new unit worth a round number of the old, as a row with its confirm. |
| 379 | 1 | `static String factorWords(double factor)` | A factor's chip: "1,000 to 1". |
| 382 | 4 | `private static int pickedAt(double[] all, double factor)` | Where a factor staged stands among those offered, or -1 for none. |

### THE POLICY RATE (lines 387-512)

| line | len | member | says |
|---:|---:|---|---|
| 395 | 8 | `double wanted(DebtManager market, boolean known)` | What the rule in force wants of the rate: the inflation rule's, or in a band whose rule aims at the currency or at both, that one's (DebtManager.currencyRate(), mixRate()). |
| 405 | 4 | `private DebtManager.Aim bandAim(DebtManager market)` | What the rule aims at where that is not prices alone: the currency or both, in a band, in the rule's hand; null elsewhere. |
| 414 | 25 | `List<PanelPieces.Figure> rateFigures()` | What the rule in force wants, where the dial stops, who holds what and the inflation it answers: the key fact, in figures. |
| 441 | 4 | `String holder(DebtManager market)` | Who holds the rate, over the rate: "You hold", "The rule holds", "The peg holds", "Gold holds". |
| 451 | 8 | `static String handWords(DebtManager market, boolean gold)` | A rate with no slider: whose hand it is in, and whose the spread over the money it is tied to is - as the model strikes it (DebtManager.tiedRate() under a peg, where an aim at prices or gold leaves the player's spread... |
| 461 | 8 | `private static String aimed(DebtManager.Aim aim)` | What the rule aims at, inside a sentence. |
| 471 | 4 | `private static boolean spreadIsTheRules(DebtManager market, boolean gold)` | Whether the rule sets the spread of a tied rate: an aim at the currency or both, or at gold while the city is on it. |
| 481 | 31 | `VBox rateCard()` | The rate: what the rule wants in figures, who holds it, the slider. |

### THE TARGET, AND HOW STRICTLY IT IS HELD (lines 513-560)

| line | len | member | says |
|---:|---:|---|---|
| 523 | 22 | `VBox targetCard()` | The target: a slider by half points, and what the rule would set at each. |
| 547 | 13 | `VBox strictCard()` | How strictly: five steps, chips - a choice of five is not a slider. |

### ITS HOLDINGS, AND THE TREASURY'S ADVANCES (lines 561-600)

| line | len | member | says |
|---:|---:|---|---|
| 566 | 17 | `VBox holdingsCard()` | The share of the term paper it aims at: a slider by tenths. |
| 585 | 15 | `VBox advancesCard()` | How far it advances the treasury: a slider by months. |

### THE CURRENCY (lines 601-636)

| line | len | member | says |
|---:|---:|---|---|
| 606 | 25 | `VBox currencyCard()` | How the currency is set: the five ways as chips, what the one picked does, and its Apply. |
| 633 | 3 | `static boolean open(ForeignAccounts fx, ForeignAccounts.Regime now, ForeignAccounts.Regime r)` | Whether a way can be entered this month: gold only while it has a price, or is in force (the model's setRegime refuses it otherwise). |

### THE RULES IT SETS (lines 637-694)

| line | len | member | says |
|---:|---:|---|---|
| 642 | 26 | `VBox holdingsRules(boolean narrow)` | The rules for its holdings (CBK2): its pace, how it shrinks, its auction share - closed while the law is - and the law. |
| 670 | 1 | `static boolean isSwitch(HoldingsRules.Dial d)` | Whether a dial has two settings only, and is chips: how it shrinks, and the law. |
| 673 | 14 | `VBox bankRules(boolean narrow)` | The rules it sets the commercial bank (CBK3), each a slider. |
| 689 | 5 | `private static VBox rule(String name, String info, Node control, String refused)` | One rule: its name with what it does behind the (i), its control, and what refuses it (null: nothing). |

### the pieces (lines 695-728)

| line | len | member | says |
|---:|---:|---|---|
| 698 | 1 | `private void again()` | What a set does once it is the model's: the page drawn again, its scroll where it is. |
| 701 | 3 | `private static FlowPane choice(String[] names, int now, java.util.function.IntConsumer pick, String info)` | A choice of a few: chips, the one in force lit, with its (i) after them (null: none). |
| 706 | 14 | `private static FlowPane choiceOf(String[] names, int now, java.util.function.IntConsumer pick, String info, java.util.function....` | ...some of them shut this month: dimmed, and a press on one does nothing. |
| 722 | 1 | `static String exactShare(double share)` | A share in as few places as say it, one at most: "20%", "12.5%". |
| 725 | 3 | `static String exactMonths(double months)` | Months in as few places as say them, one at most: "6 months", "7.5 months". |

