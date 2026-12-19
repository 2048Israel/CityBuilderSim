# OpeningPolicies.java - 428 lines · 33 methods · 8 constants · interface

`ham/citybuildersim/ui/OpeningPolicies.java` - generated 2026-12-19 by CodeMap; line numbers are as of that run.

> Step 2 of founding a city, "Starting policies": the model and the two panels of the page where the player answers three questions - pensions,
> EI and food assistance, each None, Lean or Generous - sees what comes off every wage, and may fine-tune the five dials under them. The founding
> page (FoundingScreen) puts policies() and fineTune() beside the globe and founds the city when the player presses Start on this step: the
> promises staged here (promises()) go to UserInterface.foundCity(), which puts them on the city as it opens.
> 
> WHY (GLB1-B). This was the opening policies' popup (FO2, 2026-11-30): a screen of its own, shown after "Found the city", where four rows by whom
> - seniors, the out of work, the hungry, sectors - held five dials and a chip a sector, and "Start the city" put what was staged on the city that
> already stood. A city was founded before its player had said what it promises, and the page was a wall of dials to a first city. Jerus (GLB1,
> point 3) made founding two steps on one panel beside the globe: the place, name and money; then these promises, and the city is founded only
> when Start is pressed on the second. Back between the steps keeps what was answered here (the choices live on this object until the next city
> is left, UserInterface.leaveTheLastCity()). The three questions are his (2026-12-14): QUESTIONS holds his table, and a dial moved by hand under
> Fine-tune leaves no question lit. Sector subsidies are not asked here any more: they stay on the Policy tab.
> 
> NOTHING REACHES A CITY UNTIL IT IS FOUNDED. This page stages in a map of its own, not PolicyScreen's: before Start no city of this founding
> exists to stage on. The figure it shows is read of a policy built as a city is founded (openingPolicy()) with the staged values put on it
> through PolicyScreen.onCopy(), the setters' own door, so what the page says comes off every wage is what the founded city's payslip loses.

**Uses:** [Palette](Palette.md) (28), [TaxPolicy](TaxPolicy.md) (18), [PolicyScreen](PolicyScreen.md) (8), [Ladder](Ladder.md) (7), [Money](Money.md) (5), [Levers](Levers.md) (3), [Unemployment](Unemployment.md) (2), [UserInterface](UserInterface.md) (1)

**Used by (6):** [FirstHourBench](FirstHourBench.md), [FoundingScreen](FoundingScreen.md), [OpeningBench](OpeningBench.md), [PagePictures](PagePictures.md), [SteadyBench](SteadyBench.md), [UserInterface](UserInterface.md)

## Sections

| line | section |
|---:|---|
| 56 | · the dials, as PolicyScreen's Levers have them |
| 86 | · the three questions |
| 128 | · what is staged |
| 213 | · the words |
| 260 | · the panels |

## Enum constants

| line | constant | says |
|---:|---|---|
| 90 | `OpeningPolicies.Choice.NONE` |  |
| 90 | `OpeningPolicies.Choice.LEAN` |  |
| 90 | `OpeningPolicies.Choice.GENEROUS` |  |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 45 | `OpeningPolicies.PANEL_INNER` | `360` | The width of the founding panel's content, in pixels: the lead, a question's three buttons, the wage box and a dial's Ladder are this wide. |
| 48 | `OpeningPolicies.ROW` | `"opening.row"` | The property a question's row of buttons carries its question's name under, for a harness to find it by. |
| 51 | `OpeningPolicies.DIAL_KEY` | `"opening.dial"` | The property a dial carries its key under, for a harness to find it by. |
| 68 | `OpeningPolicies.DIALS` | `List.of(new Dial("contrib", "What workers pay in", "Pension contribution", "o...` | The dials, in the order of their rows. |
| 102 | `OpeningPolicies.PENSIONS` | `"Pensions"` | The name of the question about pensions: Policy's Pensions page. |
| 105 | `OpeningPolicies.EI` | `"EI"` | The name of the question about EI: Policy's EI page. |
| 108 | `OpeningPolicies.FOOD` | `"Food assistance"` | The name of the question about food help: Policy's Food assistance page. |
| 115 | `OpeningPolicies.QUESTIONS` | `List.of(new Question(PENSIONS, List.of("contrib", "pension"), table(new doubl...` | The three questions and what each answer sets, Jerus's table (2026-12-14): "Just go with lean is they pay pension 4% and they get 60% and generous is they pay 1% and get 95%. |

## Fields (state)

| line | field | says |
|---:|---|---|
| 93 | `final String label` | The words on its button. |
| 131 | `private final Map<String, Double> staged` | What the player has set, by the dials' keys: only a value that is not the founding value is held, so a city on None all down stages nothing. |
| 137 | `private final Map<Question, Button[]> lights` | Step 2's nodes a held thumb writes in place (REV-GLB1-B round 2, 4): each question's three buttons, and the figure under "Off every wage". |
| 138 | `private Label wageFigure` |  |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 42 | 387 | **type** `final class OpeningPolicies` | Step 2 of founding a city, "Starting policies": the model and the two panels of the page where the player answers three questions - pensions, EI and food assistance, each None, Lean or Generous - sees what comes off e... |
| 54 | 1 | `OpeningPolicies(UserInterface ui)` | The window it belongs to: kept for UserInterface's field, which builds it so; this step draws through the Runnable the founding page hands it. |

### the dials, as PolicyScreen's Levers have them (lines 56-85)

| line | len | member | says |
|---:|---:|---|---|
| 59 | 7 | **type** `record Dial(String key, String name, String chip, String of, ToDoubleFunction<TaxPolicy> now, Ladder.Grid g...` | One of the five dials: its staged key, its name on the page and on its chip, what it is of, the city's value, its top, its step and how it reads. |
| 62 | 3 | `PolicyScreen.Lever lever(TaxPolicy policy)` _(in OpeningPolicies.Dial)_ | The dial as PolicyScreen's Lever has it, at the city's own value: its ends, its step and its reading are the one source of every word about it. |
| 81 | 4 | `static Dial dial(String key)` | A dial by its key. |

### the three questions (lines 86-127)

| line | len | member | says |
|---:|---:|---|---|
| 89 | 8 | **type** `enum Choice` | How much a question promises: nothing, a lean promise or a generous one. |
| 95 | 1 | `Choice(String label)` _(in OpeningPolicies.Choice)_ |  |
| 99 | 1 | **type** `record Question(String name, List<String> keys, Map<Choice, double[]> values)` | One question: its name (the Policy tab's own page name), the dials it sets and, for each choice, the value of each of those dials in the order of its keys. |
| 120 | 7 | `private static Map<Choice, double[]> table(double[] none, double[] lean, double[] generous)` |  |

### what is staged (lines 128-212)

| line | len | member | says |
|---:|---:|---|---|
| 141 | 1 | `void reset()` | Nothing staged: the next city starts on its own answers (UserInterface.leaveTheLastCity()). |
| 144 | 1 | `Map<String, Double> promises()` | The promises to put on the city as it is founded: every dial that is not at its founding value, a copy that a later change here does not reach. |
| 147 | 4 | `double value(String key)` | A dial's value as the founded city would have it: the staged one, or the founding value. |
| 153 | 3 | `void set(String key, double v)` | A dial set by hand (Fine-tune's): staged, or taken out of the staged when it is the founding value again. |
| 158 | 12 | `Choice chosen(Question q)` | What a question's dials say now: the choice whose values they all are, or null when they are none of them (fine-tuned). |
| 172 | 4 | `void choose(Question q, Choice c)` | A question answered: each of its dials set to the choice's value. |
| 178 | 8 | `List<String> changes()` | What is staged, as words a harness reads: "Pension contribution 0.00% → 4.00%", the dials in their order. |
| 191 | 5 | `static TaxPolicy openingPolicy()` | The policy a city is founded with, built as Founding.foundingBuildersRate() builds it: a new TaxPolicy, opened as at a founding. |
| 198 | 1 | `private static double founding(String key)` | A dial's founding value. |
| 201 | 5 | `TaxPolicy previewPolicy()` | The founding policy with every staged value put on it through PolicyScreen.onCopy(): what the city would be on Start. |
| 208 | 1 | `double offEveryWage()` | What comes off every wage with everything staged: the wage tax and the premiums (TaxPolicy.payslipShare()). |
| 211 | 1 | `double wageTax()` | The wage tax rate alone, as the city would have it. |

### the words (lines 213-259)

| line | len | member | says |
|---:|---:|---|---|
| 216 | 12 | `static String line(Question q, ToDoubleFunction<String> value)` | What a question says of the values given its dials (a choice's, for its button's tooltip), read through the dials' own readings and their `of` words; a question whose dials are all at nothing says so. |
| 234 | 4 | `static String eiLimits()` | What the game applies to a claim besides the share (Unemployment): up to the insured maximum, for up to EI_MONTHS months. |
| 240 | 3 | `private static boolean on(String key, ToDoubleFunction<String> value)` | Whether a dial is above nothing. |
| 245 | 4 | `private static String says(String key, ToDoubleFunction<String> value)` | What a dial reads and what it is of: "4.00% of every wage". |
| 251 | 3 | `private static String pays(String key, ToDoubleFunction<String> value)` | What workers pay, of a premium or contribution dial: "Workers pay 4.00% of every wage." or "Workers pay nothing.". |
| 256 | 3 | `private static String lead()` | The line under the title: where these can be changed later (GLB1-B, Jerus 2026-12-17: "small text below buttons is basically banned" - the city's name question went). |

### the panels (lines 260-428)

| line | len | member | says |
|---:|---:|---|---|
| 266 | 17 | `Node policies(Runnable changed, Runnable fineTune, boolean fineOpen)` | Step 2's panel: the lead, the three questions each with its three buttons (what a choice sets is its button's tooltip), what comes off every wage, and the link that opens or closes Fine-tune. |
| 288 | 19 | `private Node question(Question q, Runnable changed)` | One question: its caption and its three joined buttons (the chosen one in the accent; none when the dials were fine-tuned). |
| 309 | 10 | `private static Button choiceButton(String words, boolean on, int at, int of)` | One of a question's joined buttons, as the founding page's chips are: the chosen one filled in the accent, the ends rounded. |
| 321 | 8 | `private static String choiceStyle(boolean on, int at, int of)` | A question's button's look, lit (filled in the accent) or not, its ends rounded by where it stands among `of`. |
| 335 | 15 | `private void shown()` | What is staged written into step 2 as it stands, no node made (REV-GLB1-B round 2, 4): each question's light, the answer the dials now match or none, and the figure under "Off every wage". |
| 352 | 14 | `private Node wage()` | What comes off every wage: the figure and the wage tax within it; who pays the rest is the box's tooltip (GLB1-B, Jerus: "small text below buttons is basically banned"). |
| 371 | 32 | `Node fineTune(Runnable changed)` | Fine-tune: the five dials in their order, each its name and what it is of over PolicyScreen's own Ladder (as PolicyScreen.ownLadder() makes one: the founding value ticked, the staged one shown, a move staged), PANEL_I... |
| 405 | 6 | `private static Tooltip tip(String words)` | A tooltip that wraps: the EI sentence is longer than a line. |
| 413 | 5 | `private static Label caption(String text)` | A section's caption over its controls, as the founding page sets them. |
| 420 | 8 | `private static Label words(String text, int size, String tone)` | Words that wrap inside the panel's width, at a size, in a colour. |

