# MoneyBench.java - 478 lines · 53 methods · 5 constants · interface

`ham/citybuildersim/ui/MoneyBench.java` - generated 2026-12-01 by CodeMap; line numbers are as of that run.

> The Bank, the central bank and Trade in the game's own window, for MoneyPagesCheck: each page opened by its screen's own door, in
> the panel or wide, what does not fit on it, and each dial's slider, steps and chips worked as a hand works them.
> 
> <p>WHY. A control can say a value the model does not hold - a reading rounded past its step, a chip left lit, a staged set half
> dropped - and a page in 560 px fails by being cut: neither throws, and KeptBench, which compares a page with itself, sees neither.

**Uses:** [FollowBench](FollowBench.md) (14), [CentralDials](CentralDials.md) (13), [CentralBankScreen](CentralBankScreen.md) (6), [BankScreen](BankScreen.md) (6), [PolicyScreen](PolicyScreen.md) (5), [Palette](Palette.md) (4), [FrameBench](FrameBench.md) (3), [PartnersView](PartnersView.md) (3), [Alerts](Alerts.md) (3), [Game](Game.md) (2), [PagePictures](PagePictures.md) (2), [Danger](Danger.md) (1), [TradeScreen](TradeScreen.md) (1), [Pieces](Pieces.md) (1), [Money](Money.md) (1)

**Used by (1):** [MoneyPagesCheck](MoneyPagesCheck.md)

## Sections

| line | section |
|---:|---|
| 140 | · what is on the page |
| 264 | · a dial |
| 404 | · the nodes |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 34 | `MoneyBench.OVER_WIDE` | `2, OVER_TALL = 4` | Words may lie over others by this much before it is a fault (px): a line's own leading, which holds no ink. |
| 37 | `MoneyBench.EDGE` | `1` | A node may stand this far past the page's side (px): a layout's rounding. |
| 40 | `MoneyBench.RATE` | `CentralDials.RATE, TARGET = CentralDials.TARGET, STRICT = CentralDials.STRICT...` | The dials' cards, by the key a door names. |
| 44 | `MoneyBench.BAD` | `Palette.BAD, WARN = Palette.WARN, GOOD = Palette.GOOD, NONE = Danger.NONE` | The colours of danger, and of none. |
| 47 | `MoneyBench.DIALS` | `"central/" + CentralBankScreen.DIALS, HOLDS = "central/" + CentralBankScreen....` | The pages of the dials, of nothing held and of nothing earned. |

## Fields (state)

| line | field | says |
|---:|---|---|
| 50 | `public final FrameBench frame` |  |
| 51 | `private final Game g` |  |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 31 | 448 | **type** `public final class MoneyBench` | The Bank, the central bank and Trade in the game's own window, for MoneyPagesCheck: each page opened by its screen's own door, in the panel or wide, what does not fit on it, and each dial's slider, steps and chips wor... |
| 53 | 4 | `public MoneyBench(Game g) throws Exception` |  |
| 59 | 10 | `public List<String> pages()` | Every page of the two tabs: the choice, the commercial bank's (its two with a Statement, both ways), the central bank's, Trade's, and the first partner's. |
| 71 | 19 | `public void open(String page) throws Exception` | A page opened by its screen's own door, in the form the window opens it in. |
| 92 | 4 | `private int partner()` | The nation the month's table ranks first (its number), or the first there is. |
| 98 | 1 | `public void wide() throws Exception` | The page on show laid wide, and back in the panel. |
| 99 | 1 | `public void panel() throws Exception` |  |
| 100 | 1 | `public boolean inPanel() throws Exception` |  |
| 103 | 1 | `public void openDial(String key) throws Exception` | A door to a dial, as another page's is. |
| 106 | 1 | `public void openCentral(String page) throws Exception` | A door to one of the central bank's pages by a name, old or new. |
| 109 | 10 | `public void door(String which) throws Exception` | Any other door, pressed. |
| 121 | 7 | `public String bankAt() throws Exception` | Where the Bank tab stands: its side and page, "central/The dials". |
| 130 | 9 | `public boolean dialInView(String key) throws Exception` | Whether the top of a dial's card stands in the window of its page's scroller: where a door that names it lands. |

### what is on the page (lines 140-263)

| line | len | member | says |
|---:|---:|---|---|
| 143 | 7 | `public List<String> words() throws Exception` | Every word on the page, in order. |
| 152 | 7 | `public List<String> tonesOf(String words) throws Exception` | The colours a page writes these words in, each time it says them. |
| 161 | 13 | `public String figureTone(String label) throws Exception` | The colour of the figure under a label at the top of the page: the words after the first that say the label (a door's, with its chevron); "" with none. |
| 176 | 5 | `private static String tone(Labeled l)` | What a label's style says its colour is: the palette's hex, or "" for the theme's. |
| 183 | 41 | `public List<String> faults() throws Exception` | What is wrong with the page in the width it has: what stands past its side, words cut short, words over words. |
| 226 | 21 | `public List<String> faultsNarrowed() throws Exception` | The same with the page's first long words held to a letter's width: what the fault finder must see (the words put back after). |
| 249 | 14 | `public int[] monthKeeps() throws Exception` | How many nodes of the page are the ones it had: {of, kept} across a month played and drawn. |

### a dial (lines 264-403)

| line | len | member | says |
|---:|---:|---|---|
| 267 | 1 | **type** `public record Dial(double min, double max, double step, double thumb, String reads, String ends, boolean sh...` | One dial as it stands: its slider's ends, step and thumb, what its reading and its ends line say, and whether a hand can move it. |
| 270 | 13 | `public Dial dial(String card, String under) throws Exception` | The dial on a card (and, of a card of many, the one under these words), or null with no slider there. |
| 285 | 7 | `public int sliders(String card) throws Exception` | How many sliders a card has. |
| 294 | 10 | `public void step(String card, String under, boolean up) throws Exception` | One step pressed, up or down. |
| 306 | 10 | `public String drag(String card, String under, double to) throws Exception` | The thumb dragged to a value and let go: what the reading says as it passes. |
| 318 | 7 | `public List<String> chips(String card, String under) throws Exception` | The chips of a card (or of its part under these words): each one's words, "*" before the one lit and "x" before one shut. |
| 327 | 11 | `public void chip(String card, String under, String words) throws Exception` | A chip pressed. |
| 340 | 1 | `public boolean press(String card, String starts) throws Exception` | A button of a card pressed (its Apply, its "Leave it as it is"): the first whose words start so; false with none there. |
| 343 | 1 | `public boolean press(String starts) throws Exception` | The first of the page's own words that start so, pressed. |
| 345 | 15 | `private boolean pressIn(java.util.function.Supplier<Node> where, String starts) throws Exception` |  |
| 362 | 7 | `public List<String> cardWords(String card) throws Exception` | Every word of a card. |
| 371 | 3 | `public Double staged(String key) throws Exception` | What is staged on Policy under a key, or null with nothing. |
| 376 | 6 | `public void stage(String key, double v) throws Exception` | A value staged on Policy under a key, as its page would. |
| 384 | 6 | `public void dropStaged() throws Exception` | Everything staged dropped. |
| 392 | 1 | `public static String pct2(double v)` | The formatters and the steps the screens write with. |
| 393 | 1 | `public static String share(double v)` |  |
| 394 | 1 | `public static String months(double v)` |  |
| 395 | 1 | `public static double rateStep()` |  |
| 396 | 1 | `public static double targetStep()` |  |
| 397 | 1 | `public static double holdingsStep()` |  |
| 398 | 1 | `public static double advancesStep()` |  |
| 399 | 1 | `public static String regimeKey()` |  |
| 400 | 1 | `public static String anchorKey()` |  |
| 401 | 1 | `public static String you()` |  |
| 402 | 1 | `public static String rule()` |  |

### the nodes (lines 404-478)

| line | len | member | says |
|---:|---:|---|---|
| 406 | 5 | `private Slider slider(String card, String under)` |  |
| 413 | 12 | `private Node part(String card, String under)` | A card, or of a card of many the part headed by these words: the nearest node over the heading that holds a control. |
| 426 | 5 | `private List<Label> chipsOf(String card, String under)` |  |
| 433 | 3 | `private static boolean isChip(Label l)` | A step chip: a pressable label inside a flow of them. |
| 438 | 1 | `private static boolean lit(Label l)` | The chip in force: the one underlined in the accent (Pieces.stepChip()). |
| 440 | 17 | `private void act(Runnable r) throws Exception` |  |
| 459 | 6 | `private static void every(Node n, java.util.function.Consumer<Node> see)` | Every node shown under one, itself first. |
| 467 | 7 | `private static boolean clipped(Node n)` | Whether something under the page's scroller clips a node (a chart's window). |
| 475 | 1 | `private static String flat(String s)` |  |
| 477 | 1 | `private static String name(Node n)` |  |

