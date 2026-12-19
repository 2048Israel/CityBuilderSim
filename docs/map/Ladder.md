# Ladder.java - 577 lines · 47 methods · 6 constants · interface

`ham/citybuildersim/ui/Ladder.java` - generated 2026-12-19 by CodeMap; line numbers are as of that run.

> One dial, drawn the one way: a "−" worth one step, a slider that snaps to
> the step, a "+" worth one step, the reading, and a line under them saying
> where the ends are, what one step is and what the city is charging.
> 
> WHY THIS IS A CLASS (0.7.6). Jerus: "all the dials in the policy in the
> promises section, make them a slider with steps, and a + − on the ends,
> basically i think it's better if you create an object or class of slider,
> and then whenever you need it you just call that class and plug in the
> specific sensitivity, max, min and steps type and all no? or is that
> already in place?" Half of it was. PolicyScreen.taxLadder was this shape
> for the tax pages; stageSlider was the same slider without the buttons,
> for the wage floor, the policy rate, the promises and the fare; and the
> inflation target, the central bank's holdings and its ceiling were chips,
> one of them with an ad-hoc pair of buttons of its own. Three shapes of one
> control, each with its own idea of how wide the reading was and whether
> the ends were said. This replaced all three: every dial on the policy tab,
> and the fare on Services, uses the same Ladder with a grid in its own units.
> 
> THE SENSITIVITY IS THE STEP, AND NOTHING ELSE. The buttons move one step,
> the slider snaps to it, and the ends line says what it is. There is no
> second knob - a drag coarser than a click would be two dials in one.
> 
> STAGED, OR AT ONCE - exactly one of the two. A staged ladder hands the
> value to its stage callback, which puts it in the policy tab's staged set
> (or takes it out, back at the city's value) and redraws; the foot bar, or
> the page's own apply bar, is what makes it real, as it always was. An
> apply-at-once ladder hands the value to the model straight away - the
> monetary page's target, holdings and ceiling, which move no price this
> month and apply at once by design (PolicyScreen's ruleCard(), holdingsCard()
> and ceilingCard(); THE TARGET, AS A DIAL until 0.7.36).
> Either way the ladder knows neither the staged set nor the model: it hands
> a snapped value inside the ends to the callback it was given, and the
> callback redraws the screen.
> 
> THE READING TRACKS THE THUMB, THE CALLBACK WAITS FOR THE RELEASE.
> Restaging on every pixel of a drag would redraw the whole screen under the
> pointer, which is both slow and how you lose the thing you were dragging.
> Since 0.7.36 a caller can follow the thumb too (onTrack()): the Policy
> tab's dial cards redraw their own "before -> after" rows on it, and the
> page waits for the release as before.
> 
> AND THREE THINGS THE POLICY TAB ASKED FOR (0.7.36): named marks on the
> track (marks() - the three income rates once they have parted, the rule's
> rate, the clinic's break-even); words the reading says before the dial is
> moved (idle() - "three rates", where a figure would be one of three and
> read as the whole: the Policy spec's B1); and the onTrack() above.
> 
> KEPT, THE FIRST CONTROL (KP2). On a kept page (Infrastructure's fare) the
> slider is handed back month after month, and a month can land while the
> player has the thumb in hand. So the thumb and the range are set only
> where they differ and never while Kept.held() says the player holds it,
> the listener is added once and reads the ladder of the latest build from
> the slider's properties, and shown() tells a dial card what value to
> draw its effects at: the held thumb's, not the staged one.

**Uses:** [Kept](Kept.md) (36), [Palette](Palette.md) (29), [Denomination](Denomination.md) (1), [Pieces](Pieces.md) (1)

**Used by (27):** [Bank](Bank.md), [BankCheck](BankCheck.md), [BankRulesPane](BankRulesPane.md), [BankScreen](BankScreen.md), [BorrowScreen](BorrowScreen.md), [BuildScreen](BuildScreen.md), [CentralDials](CentralDials.md), [CreditRulesPane](CreditRulesPane.md), [DebtManager](DebtManager.md), [FinancesPanelCheck](FinancesPanelCheck.md), [FinancesScreen](FinancesScreen.md), [ForeignDebtCheck](ForeignDebtCheck.md), [FundScreen](FundScreen.md), [InfrastructureScreen](InfrastructureScreen.md), [KeptBench](KeptBench.md), [Levers](Levers.md), [MoneyBench](MoneyBench.md), [MoneyPagesCheck](MoneyPagesCheck.md), [MortgageCheck](MortgageCheck.md), [OpeningBench](OpeningBench.md), [OpeningPolicies](OpeningPolicies.md), [PolicyBench](PolicyBench.md), [PolicyScreen](PolicyScreen.md), [ResearchScreen](ResearchScreen.md), [SectorScreen](SectorScreen.md), [StepsCheck](StepsCheck.md), [ZoningScreen](ZoningScreen.md)

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 74 | `Ladder.READING` | `118` | How wide the reading is held, so the slider does not shift as the figure's width does. |
| 77 | `Ladder.BUTTON` | `28` | How wide and tall each step button is: square, and room for the glyph. |
| 80 | `Ladder.GAP` | `10` | The gap between the buttons, the slider and the reading. |
| 83 | `Ladder.MARKS_ROOM` | `new javafx.geometry.Insets(0, 0, 0, BUTTON + GAP)` | The room left of the marks under a slider, as wide as the step button and the gap: one object (KP2b), since a padding made again at each draw is a change at each. |
| 212 | `Ladder.LADDER` | `"kept.ladder", READING_LABEL = "kept.reading"` | The keys a slider keeps the latest build's ladder and reading label under, for the listener added once to read. |
| 418 | `Ladder.Marks.INSET` | `8` | Half the slider's thumb: the track's travel starts and ends this far in. |

## Fields (state)

| line | field | says |
|---:|---|---|
| 85 | `private final double min, max, step` |  |
| 86 | `private final DoubleFunction<String> reads` |  |
| 87 | `private DoubleFunction<String> stepReads` |  |
| 88 | `private double current` |  |
| 90 | `private double placed` | Where the thumb is asked to sit (showing()), NaN: at the city's value. |
| 92 | `private double drawn` | The value the dial showed at the last build(): see shown(). |
| 93 | `private DoubleConsumer stage, apply` |  |
| 94 | `private boolean offAtCurrent` |  |
| 95 | `private String itIs` |  |
| 96 | `private boolean endsLine` |  |
| 97 | `private boolean greyed` |  |
| 98 | `private boolean compact` |  |
| 99 | `private double wide` |  |
| 100 | `private double[] markAt` |  |
| 101 | `private String[] markNames` |  |
| 102 | `private DoubleConsumer track` |  |
| 103 | `private String idle` |  |
| 104 | `private String resting` |  |
| 105 | `private Slider control` |  |
| 108 | `private final int drawnIn` | The money it was drawn in (Kept.epoch()): a move is handed on in it only. |
| 121 | `private final double min, max, step` |  |
| 419 | `private double min, max, tolerance` |  |
| 420 | `private double[] at` |  |
| 421 | `private final java.util.List<javafx.scene.layout.Region> ticks` |  |
| 422 | `private final java.util.List<Label> names` |  |
| 423 | `private boolean told` |  |

## Methods, in file order

| line | len | member | says |
|---:|---:|---|---|
| 71 | 507 | **type** `public final class Ladder` | One dial, drawn the one way: a "−" worth one step, a slider that snaps to the step, a "+" worth one step, the reading, and a line under them saying where the ends are, what one step is and what the city is charging. |
| 110 | 8 | `private Ladder(Grid grid, DoubleFunction<String> reads)` |  |
| 120 | 16 | **type** `public static final class Grid` | A control's bounds and step in the units its callbacks take. |
| 123 | 5 | `private Grid(double min, double max, double step)` _(in Ladder.Grid)_ |  |
| 129 | 1 | `public double min()` _(in Ladder.Grid)_ |  |
| 130 | 1 | `public double max()` _(in Ladder.Grid)_ |  |
| 131 | 1 | `public double step()` _(in Ladder.Grid)_ |  |
| 134 | 1 | `public Ladder readBy(DoubleFunction<String> reads)` _(in Ladder.Grid)_ | Reads the thumb, bounds and step using one formatter by default. |
| 138 | 3 | `public static Grid dimensionless(double min, double max, double step)` | A grid for counts, physical quantities, ratios or other values outside the local currency. |
| 143 | 3 | `public static Grid money(double min, double max, double step, Denomination denomination)` | A grid in founding money, converted to the city's current unit. |
| 148 | 1 | `public Ladder current(double value)` | What the city is charging now: the reading is in accent when the thumb is off it. |
| 151 | 1 | `public Ladder showing(double value)` | Where the thumb sits when that is not the current value - a staged one. |
| 154 | 1 | `public Ladder stages(DoubleConsumer to)` | Staged: every move hands the value to this, which stages it (or unstages it) and redraws. |
| 157 | 1 | `public Ladder appliesAtOnce(DoubleConsumer to)` | At once: a move off the current value hands it to this, which sets it and redraws. |
| 160 | 1 | `public Ladder stepReads(DoubleFunction<String> words)` | How one step reads on the ends line, when the reading's own formatter would say it wrongly. |
| 168 | 1 | `public Ladder offAtCurrent(boolean yes)` | Marks the dial as moved even at its current value - "Every tax at once" once the three income bases have parted, "Every school at once" once the nine prices have: its current is one of several, and setting them all to... |
| 171 | 1 | `public Ladder itIs(String words)` | What "it is" says on the ends line once the dial has moved; the current value by default. |
| 174 | 1 | `public Ladder endsLine(boolean yes)` | Whether build() draws the ends line under the slider at all; off for the founding page's Fine-tune, which has only the dial's name, the slider and its reading (GLB1-B, Jerus: "small text below buttons is basically ban... |
| 177 | 1 | `public Ladder greyed(boolean yes)` | Drawn but not moveable, and dimmed: a dial with nothing under it, such as a kind of school the city has not built. |
| 180 | 1 | `Ladder compact()` | On money pages the reading carries the range, step, live value and timing in its tooltip. |
| 181 | 1 | `boolean isCompact()` |  |
| 184 | 1 | `public Ladder wide(double width)` | The whole ladder's width; the slider takes what the buttons and the reading leave. |
| 187 | 5 | `public Ladder marks(double[] at, String[] names)` | Named marks on the track, in the dial's units (0.7.36): drawn under the slider where each value sits, a mark outside the ends left out. |
| 194 | 1 | `public Ladder onTrack(DoubleConsumer to)` | Hands every value the thumb passes through to this while it is dragged or stepped (0.7.36), snapped and inside the ends - before the release that stages it. |
| 197 | 1 | `public Ladder idle(String words)` | What the reading says, in grey, while the thumb sits on the current value and nothing is staged (0.7.36): "three rates" for a dial whose current is one of several. |
| 200 | 1 | `Ladder resting(String words)` | The thumb represents just one of several different rates until the player moves it. |
| 203 | 1 | `Slider control()` | The actual slider after build, for pages that follow a held thumb through a redraw. |
| 206 | 4 | `void alsoTrack(DoubleConsumer next)` | Follow a built dial alongside its own estimate, including a thumb held through a redraw. |
| 215 | 3 | `public VBox build()` | The dial: the row of −, slider, + and reading over the ends line. |
| 221 | 3 | `VBox inline(String previous, double reference, VBox details)` | A dial in a table (TXS2). |
| 225 | 141 | `private VBox build(boolean inline, String previous, double reference, VBox details)` |  |
| 372 | 3 | `public double shown()` | The value the dial shows once build() has run: the thumb's own snapped value when it was held at the draw (a month landed under the player's hand and the thumb was left where it was), else the value the build set - th... |
| 377 | 1 | **type** `private record Said(String text, String style)` | What a reading shows: its words and its style. |
| 380 | 4 | `private Said said(double v, boolean away)` | What the reading says for a thumb at v: the figure, in accent off the city's value, or the idle words in grey. |
| 386 | 5 | `private void read(Label reading, double v, boolean away)` | The reading told what it says for a thumb at v (the listener's, between draws; a draw sets the same two once, in build()). |
| 397 | 8 | `private static void settle(Slider bar, double min, double max, double at)` | A slider's range and value made these, only where they differ, in an order that never clamps the value through a passing range: the range widened to hold both the old and the new first, then the value, then the range ... |
| 416 | 107 | **type** `static final class Marks extends javafx.scene.layout.Pane` | The marks under the slider (0.7.36): a short tick where each value sits on the track - the thumb's travel, inset by half the thumb at either end - and its name under it, a name that would touch the one before dropped ... |
| 425 | 1 | `Marks()` _(in Ladder.Marks)_ |  |
| 428 | 4 | `double markedAt(String name)` _(in Ladder.Marks)_ | Where the mark of this name stands, as a value of the dial; NaN with none of that name (what a check reads, UX12). |
| 434 | 39 | `void set(double min, double max, double tolerance, double[] at, String[] names, double width)` _(in Ladder.Marks)_ | What the marks show now: the dial's ends, where each mark sits and what it is called, and the width. |
| 474 | 4 | `private double x(double v, double w)` _(in Ladder.Marks)_ |  |
| 480 | 15 | `private double[][] placed(double w)` _(in Ladder.Marks)_ | Where each name sits, {left, line}, at a width; a name that would touch the last on its line goes one line down. |
| 496 | 5 | `private int lines(double w)` _(in Ladder.Marks)_ |  |
| 502 | 4 | `protected double computePrefHeight(double width)` _(in Ladder.Marks)_ |  |
| 507 | 1 | `protected double computeMinHeight(double width)` _(in Ladder.Marks)_ |  |
| 509 | 13 | `protected void layoutChildren()` _(in Ladder.Marks)_ |  |
| 525 | 3 | `private String tone(boolean off)` | The reading's colour: accent off the city's value, dimmed when greyed. |
| 530 | 3 | `private double bounded(double value)` | A value inside the ends. |
| 539 | 1 | `private void hand(double value)` | A move, snapped and held inside the ends, handed to the one callback: every move to a staged dial (back at the city's value it unstages), a move off the current value to an at-once one. |
| 543 | 7 | `private void hand(double value, int in)` | ...the move taken in the money's `in`: a drag or a step drawn before a reform, or pressed before one, and let go after it holds the old money: let go, and the inbox says so (REV-CUR1 delta 3, A; delta 5). |
| 560 | 17 | `static Button stepButton(String glyph, boolean live, Runnable go)` | One notch, in the units the dial is read in. |

