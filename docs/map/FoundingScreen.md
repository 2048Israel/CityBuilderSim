# FoundingScreen.java - 1,803 lines · 109 methods · 16 constants · interface

`ham/citybuildersim/ui/FoundingScreen.java` - generated 2026-12-18 by CodeMap; line numbers are as of that run.

> Found a city: two steps in a panel at the left of the menu's globe - where, its name and its money; then its starting policies - and the
> dive into the spot that founds it.
> 
> WHY THIS IS TWO STEPS ON THE GLOBE (GLB1-B, 2026-12-17). It was one page over the dimmed backdrop (0.7.10, the mockups' Found.dc.html), and
> then the opening policies' popup (FO2) after the city was founded: a 1,200 px panel of two columns with a 560 x 270 globe of its own,
> which scrolled 160 px at 1280 x 720 with Found below the window's edge, and a second globe - the main menu's - behind it that the page threw
> away to draw its own. Jerus (GLB1, point 3): founding is the main screen's globe with a panel beside it. Step 1 is Where, Name, Starting
> money and More options; step 2 is the starting policies (OpeningPolicies, whose promises go on the city as it is founded); a click on the
> globe picks the spot (MenuGlobe's founding mode), and Start dives into it and founds. Nothing is founded until Start, and nothing here
> scrolls: the rest of what the old page held - the money's name and sign, the amounts of a custom start, gold, the world, its equipment and
> its path - is More options, a second panel beside the first, of two columns where one would not fit a 720 px window.
> 
> EVERY FIGURE IS THE MODEL'S. The currency's name, code and symbols are Currency.fromCityName() and Currency.typed(); the presets and the
> bounds on a custom founding are Founding's; and whether the city can be founded, and if not why, is Founding.problem(). The page holds the
> player's half-made choices between redraws and nothing else. It says how hard a start is and never what the money buys (0.7.20; Jerus:
> "even the screen shouldnt say what the money could buy").
> 
> A REDRAW KEEPS THE GLOBE. MenuGlobe stops a flight, lets go of its keys and reads its saves again each time it leaves the scene and
> returns, so a choice, a step or a panel's opening rebuilds the two panels only (UserInterface.clearMenu()'s keepPage); the page's first
> draw, on entering, is the one that empties the title layer, and the globe it puts there is the one the main screen handed over, so the
> camera does not jump. TYPING DOES NOT REDRAW EITHER: a keystroke refreshes the lines that depend on it - the currency, the cards' figures,
> the custom bounds, whether Next is lit and why not - so the field typed in keeps its focus and its caret.
> 
> THE EARTH (0.7.121, batch E4; Jerus's answers of 2026-10-10: Earth for new cities, the generated world kept as the other choice). The
> spot picked is measured on a worker (EarthSite.measure(): the site the snap found, the ground within 5 km, the nearest water, the
> geology and iron); a refusal (the sea, ice) keeps Next dark, a warning (a desert, no water near) does not. The seed decides the city's
> detail below the data; Random rolls it and picks a place that passes the site test. A generated world has no spot, and the globe is
> only to look at.
> 
> AND THE QUICK START (TOUR1, 2026-12-11; Jerus: "Yes, send it"). On the real Earth, in a player's launch (UserInterface.launched()), the
> page opens with Random already pressed, on a good first spot, and the city named for its place (FoundingName's rule, so a name the
> player typed first stays). The tutorial's route (TOUR2) is one step: Start the city founds from step 1 with no promises, and the tour
> starts on it.
> 
> THE CITY FOUNDED IS THE ONE SHOWN AT START (REV-GLB1-B round 1, 2026-12-17). Step 2 and the dive lock the place: no click on the globe picks,
> and Back gives it back; the dive locks the whole panel too. A pending Earth lookup is neither the Earth nor a generated world, so Next
> waits on it. Text in the search shows its hits or "No place found." with Next off, and any pick empties it. Random empties the spot until its
> answer. Every answer a worker owes the page (the lookup, Random, the quick start, a card) and the dive's landing is for one visit - raised by
> show() and by leaving - and is dropped unless that visit, the screen and the globe are still the page's. No city is founded while an exit's
> question or save is up (UserInterface.exitAsked()): the landing that finds one founds nothing and gives the page back.

**Uses:** [Palette](Palette.md) (111), [Founding](Founding.md) (70), [EarthSite](EarthSite.md) (34), [Currency](Currency.md) (30), [Nations](Nations.md) (19), [EarthData](EarthData.md) (17), [MenuGlobe](MenuGlobe.md) (12), [World](World.md) (11), [OpeningPolicies](OpeningPolicies.md) (11), [CurrencyTable](CurrencyTable.md) (7), [ForeignAccounts](ForeignAccounts.md) (4), [EarthProj](EarthProj.md) (3), [UserInterface](UserInterface.md) (2), [FoundingName](FoundingName.md) (2), [SignFont](SignFont.md) (2), [Resource](Resource.md) (2), [PolicyScreen](PolicyScreen.md) (2), [MapView](MapView.md) (1), [Kept](Kept.md) (1), [FoundingMoney](FoundingMoney.md) (1), [Icons](Icons.md) (1), [Geology](Geology.md) (1), [CityCalendar](CityCalendar.md) (1), [WorldData](WorldData.md) (1), [WorldEconomy](WorldEconomy.md) (1)

**Used by (6):** [FirstHourBench](FirstHourBench.md), [OpeningBench](OpeningBench.md), [PagePictures](PagePictures.md), [SlopeRenders](SlopeRenders.md), [SteadyBench](SteadyBench.md), [UserInterface](UserInterface.md)

## Sections

| line | section |
|---:|---|
| 86 | · the choices, between redraws |
| 133 | · the page's state (GLB1-B) |
| 153 | · what a keystroke refreshes |
| 216 | · the page's measures |
| 243 | SHOWING THE PAGE |
| 498 | STEP 1: WHERE, NAME, STARTING MONEY |
| 604 | STEP 2: THE STARTING POLICIES |
| 624 | THE KEYS |
| 728 | THE GLOBE'S MARKS |
| 748 | THE SPOT: THE SEARCH, RANDOM, A CLICK, AND ITS CARD |
| 1051 | MORE OPTIONS: THE REST OF WHAT THE PAGE HELD, IN A SECOND PANEL |
| 1629 | THE WORLD BEYOND THE CITY: HISTORICAL OR RANDOM (WN1; spec-nations 7, board 4) |
| 1659 | WHAT A KEYSTROKE CHANGES |
| 1685 | THE CHOICES, AS THE MODEL READS THEM |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 79 | `FoundingScreen.SCREEN` | `"showFoundingScreen"` | This screen's name for clearMenu(), the key filter and isGameMenu(). |
| 190 | `FoundingScreen.CARDS` | `MapView.Worker.named("founding-card", Thread.NORM_PRIORITY, false)` | The worker the card is measured on, one at a time. |
| 219 | `FoundingScreen.PANEL_PAD` | `20` | A panel's width: its content (OpeningPolicies.PANEL_INNER, 360) and the padding either side. |
| 220 | `FoundingScreen.PANEL_W` | `OpeningPolicies.PANEL_INNER + 2 * PANEL_PAD` |  |
| 223 | `FoundingScreen.MARGIN_LEFT` | `40, MARGIN_TOP = 24` | The panels' distance from the window's left and top edges. |
| 226 | `FoundingScreen.PANELS_GAP` | `12, COLUMN_GAP = 20` | Between the first panel and the second, and between the second's two columns. |
| 229 | `FoundingScreen.FIT_HEIGHT` | `720 - 2 * MARGIN_TOP` | The tallest the second panel may be in one column: the least window, 720 px high, less the margin above and below; past it More options is two columns. |
| 232 | `FoundingScreen.HITS_SHOWN` | `4` | The most hits the search shows in place of the spot's lines. |
| 235 | `FoundingScreen.SEED_FIELD` | `200` | The World's field: room for a seed of nineteen digits and a sign in the figures' face at 14 px (0.7.56). |
| 238 | `FoundingScreen.AMOUNT_FIELD` | `160` | The own amounts' fields (millions): room for the Standard figures as they open, written whole (eighteen digits at 14 px, 126 px) and the field's padding (REV-GLB1-B round 1, 14). |
| 241 | `FoundingScreen.PATH_SEED_FIELD` | `120` | The path's seed field (WN1): room for a rolled seed's nine digits in the figures' face at 14 px, so the row of chips, field and dice fits a panel's 360 px. |
| 761 | `FoundingScreen.LINE_TIP` | `"founding.lineTip"` | The key under which a line holds the words of its tooltip, for sameLines() to read. |
| 834 | `FoundingScreen.NO_SPOT_WORDS` | `"Click land on the globe, search, or press Random."` | The card's line before a spot is picked; how the page is used. |
| 837 | `FoundingScreen.NO_PLACE_WORDS` | `"No place found.", SEEKING_WORDS = "Choosing a place…"` | The search's line when nothing is named like its text, and the spot's while Random has its place out. |
| 924 | `FoundingScreen.QUICK_TRIES` | `8` | How many places the quick start draws at most for a good first spot (goodStart): past them it takes the last a city may be founded on. |
| 1697 | `FoundingScreen.SIGN_EXAMPLE` | `"2.6M"` | The figure the place chips show the sign beside. |

## Fields (state)

| line | field | says |
|---:|---|---|
| 82 | `private final UserInterface ui` | The window this screen draws into: its game, its root, its clearMenu(). |
| 89 | `private String cityName` | The name as the field reads, mirrored from `name`, which knows whether a place or the player wrote it (FN1). |
| 90 | `private final FoundingName name` |  |
| 91 | `private boolean ownCurrency` |  |
| 92 | `private boolean tableOpen, fillingCurrency` |  |
| 93 | `private String spotCountry, pinnedCity, rateText` |  |
| 94 | `private CurrencyTable.Entry model` |  |
| 95 | `private TextField rateField, moneyField, codeField, signField` |  |
| 96 | `private Label rateCode` |  |
| 97 | `private String typedName, typedCode` |  |
| 99 | `private String typedSign` | The typed money's sign and its place (FM1): "$" before the figure until the player types another or moves it. |
| 100 | `private boolean signAfter` |  |
| 101 | `private Founding.Preset preset` |  |
| 103 | `private String customCash` | A custom founding, as typed: millions of the city's money, and millions of US dollars. |
| 105 | `private String worldSeed` | The world's seed, as typed or rolled. |
| 107 | `private Nations.Path path` | The path of the world beyond the city (WN1): Historical or Random. |
| 109 | `private boolean historicalEquipment` | The equipment chosen (R1d): the "1900" chip or "All fitted". |
| 111 | `private boolean startOnGold` | The "start on gold" box beside the money (FB14; GD3-F, spec-gold-money 4.3): off until ticked, kept in the founding (Founding.withGold()). |
| 113 | `private String pathSeed` | The path's seed, as typed or rolled: not the ground's (WN1). |
| 116 | `private boolean earth` | The real Earth or the generated world (0.7.121): Earth when its data is here. |
| 118 | `private EarthSite.Data earthData` | What the game found when it looked for the Earth's data; null while it is looking. |
| 120 | `private double spotLat` | The spot picked, degrees; NaN until one is. |
| 122 | `private String spotPlace` | The place it was picked by, from the search or Random; null for a click. |
| 124 | `private EarthSite.Card card` | The card for the spot, and the key it was measured for; null while it is measured. |
| 125 | `private World.Key cardKey` |  |
| 127 | `private String searchText` | The search as typed. |
| 130 | `private int picked` | How many places the search has picked: after one, its Enter is Next's (FirstHourCheck 9). |
| 136 | `private MenuGlobe globe` | The globe the page is drawn on: the main screen's, handed over by show(). |
| 138 | `private HBox host` | Where the panels are: the one child of the title layer besides the globe, kept across redraws. |
| 140 | `private int step` | The step on show: 1, Where and the money; 2, the starting policies. |
| 142 | `private boolean moreOpen, fineOpen` | The second panel of step 1 (More options) and of step 2 (Fine-tune) is open. |
| 144 | `private boolean tutorial` | The tutorial's route (TOUR2): one step, whose button founds. |
| 146 | `private boolean diving` | Start was pressed and the globe is diving: nothing on the page founds, or goes back, until it lands. |
| 151 | `private long visit` | The visit: raised by show() and by leaving the page, so work for a card that was left (a lookup, Random, the quick start, a measure, the landing) is dropped when it lands unless its visit, the screen and the globe are... |
| 155 | `private Label currencyLine, whyNot` |  |
| 157 | `private Label whereSeed` | The Where line of a generated world, which names its seed: written again as the seed is typed or rolled. |
| 159 | `private Tooltip boundsTip, goldTip` | The custom amounts' bounds and the gold box's words, tooltips written in the money being chosen (GLB1-B: no small line under a control). |
| 160 | `private Button primary, backButton, beforeChip, afterChip` |  |
| 162 | `private final java.util.Map<Founding.Preset, Label> cardFigures` | The preset cards' figures and tips, written in the money being chosen: refresh() rewrites them on a keystroke, which redraws nothing. |
| 163 | `private final java.util.Map<Founding.Preset, Tooltip> cardTips` |  |
| 164 | `private TextField nameField, searchField, seedField, pathSeedField` |  |
| 165 | `private VBox spotBox` |  |
| 167 | `private boolean seedWrite` | The seed's field is being written by the page, not typed in. |
| 169 | `private PauseTransition seedWait` | The seed typed on the Earth measures the spot again once the player stops typing. |
| 172 | `private volatile java.util.function.Consumer<Runnable> held` | Where OpeningBench holds a worker's answer and the dive's landing to land them late; null in play, where an answer is Platform.runLater and the landing runs as it ends. |
| 196 | `private volatile long cardAsked` | Which measurement is the latest: a card that comes back for an older one is dropped. |
| 198 | `private World.Key measuringKey` | The key being measured and which ask it is, so a redraw does not ask for it twice. |
| 199 | `private long measuringAsked` |  |
| 201 | `private long seeking` | The ask Random has out, until its answer or a later ask: the spot is empty meanwhile, and says so (REV-GLB1-B round 1, 8). |
| 337 | `private final MenuGlobe.Site site` | What the globe asks of the page: a click on land picks the spot, and the view centred on the spot is the spot's own world. |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 76 | 1728 | **type** `public final class FoundingScreen` | Found a city: two steps in a panel at the left of the menu's globe - where, its name and its money; then its starting policies - and the dive into the spot that founds it. |
| 84 | 1 | `FoundingScreen(UserInterface ui)` |  |

### the choices, between redraws (lines 86-132)

| line | len | member | says |
|---:|---:|---|---|
| 131 | 1 | `int picked()` |  |

### the page's state (GLB1-B) (lines 133-152)

### what a keystroke refreshes (lines 153-215)

| line | len | member | says |
|---:|---:|---|---|
| 173 | 1 | `void holding(java.util.function.Consumer<Runnable> to)` |  |
| 176 | 5 | `private void later(Runnable answer)` | A worker's answer on the FX thread. |
| 183 | 5 | `private void landing(Runnable landed)` | The dive's landing, run as the dive ends. |
| 204 | 3 | `private boolean wanted(long mine, MenuGlobe on)` | Whether work begun in this visit, on this globe, is still wanted: the page is on, and no later visit or leaving has come since. |
| 209 | 6 | `void leaving()` | The page left (UserInterface.clearMenu): what it still owes its card is dropped, and a dive that was under way is over. |

### the page's measures (lines 216-242)

### SHOWING THE PAGE (lines 243-497)

| line | len | member | says |
|---:|---:|---|---|
| 248 | 1 | `void show()` | From a bench: a fresh page on a globe of its own, no saves on it. |
| 251 | 23 | `void show(MenuGlobe on)` | From the main menu, on its globe: a fresh page on the defaults, whatever was typed last time. |
| 279 | 13 | `void showPicture(MenuGlobe on, long seed, OpeningPolicies.Choice answer, boolean fine)` | From PagePictures (REV-GLB1-B round 1, 13): step 2 as a picture draws it, on the generated world of this seed and path, no Earth looked for, with every question answered so, and Fine-tune open or shut. |
| 294 | 41 | `private long fresh(MenuGlobe on)` | A new visit on this globe: the page on its defaults, whatever was typed last time, and its answer to the Earth still to come. |
| 353 | 12 | `private void enter()` | The page's first draw, on a screen change: the title layer is emptied and holds the globe and the panels' host. |
| 367 | 4 | `private boolean onTheLayer()` | Whether the page's host and the globe stand on the title layer of this screen, as enter() left them. |
| 376 | 8 | `void rebuild()` | The page built again from nothing, as the page's own changes ask for it (a step, a second panel, a choice that changes what is drawn): every control new, over the title layer's own children, so the globe never leaves ... |
| 390 | 8 | `void draw()` | Every draw the window asks of the page (UserInterface.redraw): the page as it stands, its figures and lines written again in the nodes on show. |
| 400 | 7 | `private void written()` | What a page's nodes are told once they are built, or when nothing about the page itself has changed: the lock, the figures, the spot's lines and its measure. |
| 409 | 16 | `private void panels()` | The step's panel and, beside it, the second one if it is open. |
| 427 | 11 | `private static VBox panelOf(double width, Node...parts)` | A panel of a width: the main menu's ground and edge, its parts one under the next. |
| 440 | 14 | `private static HBox head(String title, String of)` | A panel's head: its title and, muted at its right, which step it is. |
| 456 | 5 | `private static Label caption(String text)` | A section's caption over its controls, as the main menu's pages set them. |
| 463 | 17 | `private HBox foot(Runnable back, String forward, Runnable go)` | The foot: Back at the left, the step's button at the right, lit only when the page can go on. |
| 482 | 5 | `private static String fieldStyle(int size)` | A field's style: the main menu's raised ground, its edge, the size of its words. |
| 489 | 8 | `private static Label line(String words, String colour)` | A line of the panel's words: wrapped in its width, at a size, in a colour. |

### STEP 1: WHERE, NAME, STARTING MONEY (lines 498-603)

| line | len | member | says |
|---:|---:|---|---|
| 502 | 17 | `private VBox stepOne()` |  |
| 521 | 31 | `private VBox whereBlock()` | Where: the search and Random over the spot's lines on the Earth; on a generated world one line naming the world by its seed. |
| 554 | 4 | `private String generatedWords()` | The Where line of a generated world: it is named by its seed, as the field holds it. |
| 560 | 10 | `private VBox nameBlock()` | Name: the field, as it has always been. |
| 572 | 18 | `private VBox startingMoney()` | Starting money: the four presets as a grid of two by two, the one chosen in the accent. |
| 592 | 11 | `private void next()` | Next: step 2, if the page can go on. |

### STEP 2: THE STARTING POLICIES (lines 604-623)

| line | len | member | says |
|---:|---:|---|---|
| 608 | 10 | `private VBox stepTwo()` |  |
| 619 | 4 | `private void toggleFineTune()` |  |

### THE KEYS (lines 624-727)

| line | len | member | says |
|---:|---:|---|---|
| 634 | 20 | `boolean foundIfReady()` | Enter, and what UserInterface's key filter asks of the page: Next on step 1 when it is lit (Start the city on the tutorial's), Start on step 2. |
| 659 | 1 | `boolean ignoresP()` | P on the founding page: the main screen's on step 1, as it is everywhere, and nothing on step 2 or in the dive - a stray key discards no starting policy and aborts no dive (REV-GLB1-B round 1, 11; UserInterface's key ... |
| 665 | 20 | `boolean back()` | Esc, before the main screen's: an open second panel closes, else step 2 goes back to step 1. |
| 690 | 31 | `private boolean start()` | Start: both foot buttons off, the globe dives into the spot - at once on a generated world - and landing founds the city with the promises of step 2 (the tutorial's, none). |
| 723 | 4 | `private void unlock()` | A dive that ended without a city: the panel and the globe are the player's again. |

### THE GLOBE'S MARKS (lines 728-747)

| line | len | member | says |
|---:|---:|---|---|
| 733 | 14 | `private void syncGlobe()` | The globe told what the page holds: a click picks only on the Earth, and the spot and its site's ring are marked once there is a spot. |

### THE SPOT: THE SEARCH, RANDOM, A CLICK, AND ITS CARD (lines 748-1050)

| line | len | member | says |
|---:|---:|---|---|
| 753 | 6 | `private void fillSpot()` | The spot's lines, written in the box: those the box already shows are left on show, so a redraw with nothing changed makes no node (REV-GLB1-B round 1, 16). |
| 764 | 10 | `private static boolean sameLines(List<Node> shown, List<Node> now)` | Whether the lines made are the lines on show: each of a class, words, style and tooltip with its own. |
| 776 | 56 | `private List<Node> spotLines()` | The spot's lines while the search is empty: what is picked and measured, or where the card is not here yet. |
| 839 | 4 | `private List<EarthData.Place> hits()` |  |
| 845 | 8 | `private void pickPlace(EarthData.Place p)` | A place picked from the search: the spot, the view on it, the search cleared, the card measured, and (FN1) the city named for it unless the player has named it. |
| 855 | 4 | `private void clearSearch()` | The search emptied, in its field too: any pick (a hit, Random, the globe) does it, so the spot's lines are what shows (REV-GLB1-B round 1, 3). |
| 861 | 6 | `private void namedFor(String place)` | The city named for a place picked (FN1; TOUR1's Random too): the field shows the place's name unless the player has named the city themselves. |
| 869 | 11 | `private void seedIs(String seed)` | The world's seed set by the page, and shown in its field if More options has one open. |
| 882 | 8 | `private void emptySpot()` | No spot: nothing picked, measured or asked of the ground. |
| 892 | 30 | `private void randomSpot()` | Random: a new seed, and the place it picks, which names the city as a search's pick does (the quick start's one click, TOUR1). |
| 931 | 3 | `static boolean goodStart(EarthSite.Card c)` | Whether a spot's card makes a good first city: a city may be founded there, not on ice or in a desert, with a river or lake within the card's reach for its first water plant (EarthSite.NO_FRESH_WORDS, NO_WATER_WORDS: ... |
| 942 | 50 | `void quickStart()` | The quick start's spot (TOUR1): Random spot's draw - a new seed and the place it picks, the city named for it - made again until the place's card is goodStart(), at most QUICK_TRIES times, the cards measured on the wo... |
| 997 | 10 | `void pick(double lat, double lon, boolean closer)` | A spot picked - by a click, the search or Random: the search emptied, the view centred on it (and closer, `closer`), its card measured. |
| 1009 | 41 | `private void measure()` | The card for the spot as chosen now, measured on the worker; the lines show the measuring until it comes back. |

### MORE OPTIONS: THE REST OF WHAT THE PAGE HELD, IN A SECOND PANEL (lines 1051-1628)

| line | len | member | says |
|---:|---:|---|---|
| 1055 | 6 | `private static Hyperlink link(String words, Runnable go)` |  |
| 1062 | 27 | `private VBox currencyRow()` |  |
| 1090 | 5 | `private void showTable()` |  |
| 1096 | 7 | `private void chooseCurrency(CurrencyTable.Entry entry)` |  |
| 1104 | 3 | `private void followPlace()` |  |
| 1109 | 3 | `private void pin()` | The first edit keeps all four fields together, including a quote the player never retyped. |
| 1113 | 9 | `private void editMoney()` |  |
| 1123 | 7 | `private double rate()` |  |
| 1131 | 4 | `private double validRate()` |  |
| 1136 | 23 | `private void writeCurrency()` |  |
| 1160 | 3 | `private static void showText(TextField field, String text)` |  |
| 1169 | 15 | `private void addMoreOptions()` | The second panel beside step 1: the money's name, the custom amounts, gold, the world, its equipment and its path, in one column of the panel's width - or, when that is taller than a 720 px window holds (FIT_HEIGHT; a... |
| 1186 | 70 | `private VBox moneyBlock()` | The money's name - the city's by default, or typed with its code and sign (FM1) - opened in place by its link. |
| 1258 | 6 | `private static Tooltip wrapped(String words)` | A tooltip for words longer than a line: wrapped at the width the card's tooltip is (GLB1-B: what a small line under a control said is one of these). |
| 1267 | 31 | `private VBox amountsBlock()` | Your own amounts (Custom): its link, and under it, once chosen, the two fields in millions, the bounds the model sets them their tooltip. |
| 1300 | 9 | `private VBox goldBlock()` | The "start on gold" box beside the money (FB14), its words the founding's own figure (Founding.goldUsd()) in the box's tooltip. |
| 1311 | 36 | `private VBox worldBlock()` | The world: the two chips, Earth \| Generated, and the seed and its dice; where the Earth's data is not here, why is the Earth chip's tooltip. |
| 1349 | 15 | `private HBox kindChips()` | The two joined chips, Earth \| Generated: Earth greyed while its data is being looked for or is not here. |
| 1366 | 12 | `private VBox equipmentBlock()` | The 1900 founding and the all-fitted one, the page's default (R1d call 2), kept in the founding record; their words are the (i) by the caption. |
| 1380 | 5 | `private static HBox captionWithInfo(String text, String whole)` | A section's caption with its (i) after it: the words a small line under the section's controls said. |
| 1387 | 23 | `private VBox pathBlock()` | The two path chips and its seed, and by the caption an (i) with the words for the path chosen. |
| 1417 | 40 | `private VBox presetCard(Founding.Preset p)` | One of the four starts, as a card: its name and its money, and nothing under them (GLB1-B, Jerus 2026-12-17: "small text below buttons is basically banned"). |
| 1459 | 8 | `private static Button signChip(String sign, TextField into)` | One of the signs the font draws, as a small button that types itself into the sign's field. |
| 1468 | 10 | `private static Button kindChip(String words, boolean on, boolean first, boolean usable)` |  |
| 1478 | 9 | `private Button diceButton(String tip, Runnable roll)` |  |
| 1488 | 3 | `public static String seedWords(long seed)` | The card's last line: what the seed decides on Earth. |
| 1493 | 10 | `public static String geologyWords(EarthSite.Card c)` | The card's geology line: the province and its class, and the multiplier of each resource in fields. |
| 1505 | 4 | `public static String siteWords(EarthSite.Card c)` | The card's first line: where the site is, from the nearest place, and how far the snap moved it. |
| 1511 | 4 | `public static String groundWords(EarthSite.Card c)` | The card's ground line; ice's share after the sea's where there is any (0.7.127). |
| 1517 | 4 | `public static String waterWords(EarthSite.Card c)` | The card's water line. |
| 1523 | 5 | `public static String ironWords(EarthSite.Card c)` | The card's iron line. |
| 1529 | 11 | `static String kindWords(Geology.Kind k)` | A geologic class in the card's words, as the map's hover writes it. |
| 1542 | 5 | `static String share(double s)` | A share as the card writes it: a whole per cent, and "under 1%" for a little. |
| 1549 | 3 | `static String distance(double km)` | A distance as the card writes it: a tenth of a km under ten, whole km from there. |
| 1553 | 11 | `private String insaneWords()` | Insane's card's tip: the advances, and the land bond on the plots this world's centre holds (Founding.landBondUsd(), 0.7.106) - the default world's while the seed will not parse; on Earth (0.7.121) the spot's, once it... |
| 1566 | 4 | `private Currency chosenMoney()` | The money the page is choosing now: the typed one, the city's derived one, or the "$" before while a typed pair does not pass yet. |
| 1572 | 4 | `private String cardWords(Founding.Preset p)` | A card's figures, the treasury and the vault, written in the money being chosen. |
| 1577 | 3 | `private String localCash(Currency c, double cash)` |  |
| 1582 | 10 | `private String tipWords(Founding.Preset p)` | A card's tip: the same figures in full, and the words that stood under them on the card (Insane's are in its own tip, insaneWords()). |
| 1598 | 17 | `private String goldWords()` | The "start on gold" box's line (FB14): what the founding puts into gold, in the money being chosen - Founding.goldUsd() at the opening rate, the law's 40% of the treasury and never more than the vault, which is all of... |
| 1617 | 7 | `private String boundsWords()` | The Custom fields' bounds, in the money being chosen. |
| 1626 | 3 | `private static String compact(String amount)` | A whole amount without its ".0": "D$100.0M" is "D$100M", and "2.0B kr" "2B kr", on a card, where the room is a card's. |

### THE WORLD BEYOND THE CITY: HISTORICAL OR RANDOM (WN1; spec-nations 7, board 4) (lines 1629-1658)

| line | len | member | says |
|---:|---:|---|---|
| 1639 | 19 | `private static String[] pathWords(Nations.Path p)` | The path's two texts: the (i)'s whole words, which carry what the line under the row said (GLB1-B), and the chip's tooltip, the whole words' first sentence. |

### WHAT A KEYSTROKE CHANGES (lines 1659-1684)

| line | len | member | says |
|---:|---:|---|---|
| 1662 | 22 | `private void refresh()` |  |

### THE CHOICES, AS THE MODEL READS THEM (lines 1685-1803)

| line | len | member | says |
|---:|---:|---|---|
| 1690 | 5 | `private Currency currency()` | The money as chosen, or null when a typed name, code or sign does not pass. |
| 1700 | 5 | `private Currency signedAs(boolean after)` | A money that is only the typed sign, in the given place, for the place chips' captions: the "$" where the sign does not pass yet. |
| 1706 | 4 | `private double cash()` | The treasury in thousands, or NaN when a custom figure will not parse. |
| 1712 | 4 | `private double reserveUsd()` | The vault in thousands of US dollars, or NaN. |
| 1718 | 3 | `private Long seed()` | The world's seed as typed, or null when it is not a whole number. |
| 1723 | 3 | `private Long pathSeed()` | The path's seed as typed (WN1), or null when it is not a whole number. |
| 1732 | 4 | `private String problem()` | Why Next (or Start the city) is not lit, or null: the model's reason, or the screen's when a field will not parse - and on Earth (0.7.121) no spot yet, the card still being measured, or its refusal. |
| 1738 | 21 | `private String otherProblem()` | What stops the founding that is not the spot: the money's words, the amounts, the seeds, the name - the line above the foot. |
| 1761 | 8 | `private String spotProblem()` | What stops the founding about the spot, on the Earth: none picked, its card not measured, or its refusal. |
| 1771 | 10 | `private Founding generatedChoices()` | The founding as chosen on its seed's generated world: the city's own choices, which problem() asks first. |
| 1783 | 4 | `Founding choices()` | The founding as chosen: on Earth (0.7.121) round the spot picked. |
| 1789 | 1 | `boolean readyToFound()` | Whether Next would go on now: nothing typed wrong, the site measured (FirstHourCheck 9's founding search). |
| 1791 | 8 | `private static double millions(String typed)` |  |
| 1800 | 3 | `private static String millionsText(double thousands)` |  |

