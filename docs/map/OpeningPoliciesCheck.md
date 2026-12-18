# OpeningPoliciesCheck.java - 1,477 lines · 56 methods · 7 constants · harnesses

`ham/citybuildersim/OpeningPoliciesCheck.java` - generated 2026-12-18 by CodeMap; line numbers are as of that run.

> The founding page's second step, "Starting policies": three questions - pensions, EI, food assistance, each None, Lean or Generous - a figure
> for what comes off every wage, and a Fine-tune of five dials, asked before the city is founded and put on it as it is (ui/OpeningPolicies,
> ui/FoundingScreen).
> 
> WHY (GLB1-B, 2026-12-17). This was the opening policies' popup (FO2, 2026-11-30): a screen of its own after "Found the city", where four rows
> by whom held five dials and a chip a sector over a city that had already been founded. Jerus (GLB1, point 3) made founding two steps on one
> panel beside the main screen's globe, and his three questions (2026-12-14) took the dials' place: step 2 comes before the city, and the city
> is founded when Start's dive lands, with what was answered. A founding that nobody has pressed Start on has founded nothing, and the answers
> must reach the city to the bit: the dials a question sets are Jerus's table, the figure it shows is the city's payslip, and a city started on
> None is the city that was founded before there was a step 2.
> 
> WHAT THIS HAS TO PROVE, in the real window from its main screen (ui.OpeningBench: New city pressed, the Earth known, Random pressed, Next
> lit and pressed, as a player does it):
> 
>   1. STEP 2 COMES AFTER STEP 1, by Next's button and by Enter, and nothing is founded until Start: the game's city is what it was before New
>      city; the Enter that went on starts nothing while it is held; Back keeps the spot, the name, the money and what step 2 answered; Esc on
>      step 2 is Back; Esc with Fine-tune open closes Fine-tune only; Esc and Back on step 1 are the main screen. More options offers no
>      equipment choice (SCH1), and Enter on step 2 starts a 1900 city.
> 
>   2. ITS CONTROLS: the three questions by name with None, Lean and Generous each and None chosen at the start; no sector chip, no Apply and
>      none of the popup's buttons; Fine-tune's five dials each on its Lever's ends and step as the slider itself has them and its reading (OpeningPolicies.DIALS), the words the
>      PROMISES page's own card says, and no ends line drawn under a dial (GLB1-B, Jerus 2026-12-17: "small text below buttons is basically banned").
> 
>   3. EACH CHOICE SETS ITS DIALS, against Jerus's table typed here (2026-12-14: "Just go with lean is they pay pension 4% and they get 60% and
>      generous is they pay 1% and get 95%. And ei is lean 1.6% get 75% and generous is pay 0% and get 90% and food lean is 25% generous is
>      75%."): None 0 everywhere. A city started with Lean on all three, and with Generous on all three, has those five values from its first
>      month and on the Policy tab, "Off every wage" as step 2 showed it is its payslip share, and it is, save for save to two months on, the
>      city whose player set the same five on the PROMISES pages. A Fine-tune dial moved off a question's values unlights its question; moved
>      back, it lights again. The city is founded through the page on the fixed generated 1900 founding (Danzik on seed 4127), as main's checks founded
>      it, so the first month pays its seniors the pension promised and the first payroll takes the contribution and the premium (none for Generous), and a Fine-tune rate no
>      question has reaches the city as it stands (REV-GLB1-B round 1, 17, 19). The EI choices' tooltips say what the game applies: the insured maximum and the months (15).
> 
>   4. ALL NONE: THE FOUNDING AS IT WAS. Start at once, Start after choices were moved and put back to None, and Enter on None: each city is,
>      save for save to two months on, the one newGame() founds with the 1900 Founding the harness built (with and without gold), made on the page by the
>      same choices, so an option the page drops is a city that differs (REV-GLB1-B round 1, 18); no promise and nothing decided.
> 
>   5. NOTHING OF THE LAST CITY: founded from a city with promises in force and a dial staged and never applied, step 2 opens on None, and
>      Start on it untouched promises nothing.
> 
>   6. A CITY STARTED WITH PROMISES SAVES BEFORE THE FIRST PRESS and plays on from the save to the bit (SaveFileCheck's two cities side by
>      side, HBS1), as it does from the promises set any other way.
> 
>   7. IT FITS AND HOLDS STILL at 1,280 x 720 and 1,920 x 1,080: step 1, step 1 with More options (and the own amounts, and the money named by hand: a field's words count), step 2 and step 2 with Fine-tune, each with
>      no word cut, past its panel or over other words, no scroll room, every panel and button inside the window; an unchanged redraw puts
>      every node and word where it was and takes nothing off the title layer, the globe stays.
> 
>   8. BEFORE THE FIRST MONTH (EIF1) nobody lives here and no wage is paid, and the Policy tab's cards say so: EI's insured maximum is the
>      one today's unskilled wage makes it, never "$0 a month"; a card whose figures come off the wages says there is no payroll, the pension
>      that there is no senior, EI that there is no claimant, and the cover is of no pension paid; from the first month struck each reads the
>      month's own, as it did.
> 
>   9. ONE PREVIEW OF EVERYTHING STAGED (UX23, Checks to settle 1): with dials staged together, "Off every wage" is the payslip share of the
>      founding policy with every staged dial on it together (OpeningPolicies.previewPolicy()), never one dial's move alone: with both payslip
>      dials staged it is what neither shows alone, and the founded city's payslip loses exactly that.
> 
>  10. THE CITY FOUNDED IS THE ONE SHOWN AT START (REV-GLB1-B round 1, findings 1, 2, 3, 5, 6, 7, 8 and 9), with the answers a worker owes the
>      page and the dive's landing held where they would land, and landed late (OpeningBench.holdAnswers): step 2 locks the place, no click on
>      the globe changes it, and Back unlocks it; a pending Earth lookup is neither world, Next and Enter wait on it; text in the search shows
>      its hits or "No place found." with Next off, and a pick (Random, the globe) empties it; Random empties the spot until its answer, so a
>      redraw before it lands leaves it its place; the dive locks the whole panel and a spot picked in it moves nothing and cancels nothing; a
> ... (13 more lines in the source)

**Uses:** [OpeningBench](OpeningBench.md) (141), [Game](Game.md) (33), [Founding](Founding.md) (26), [TaxPolicy](TaxPolicy.md) (9), [Unemployment](Unemployment.md) (9), [SaveFileCheck](SaveFileCheck.md) (7), [SteadyBench](SteadyBench.md) (6), [EarthData](EarthData.md) (4), [FoundingMoney](FoundingMoney.md) (4), [EconomyManager](EconomyManager.md) (3), [Money](Money.md) (2), [GameFiles](GameFiles.md) (2), [EarthSite](EarthSite.md) (2), [ForeignAccounts](ForeignAccounts.md) (2), [Currency](Currency.md) (2), [GamePrefs](GamePrefs.md) (2), [Sector](Sector.md) (1), [PolicyPreview](PolicyPreview.md) (1), [TempDirs](TempDirs.md) (1), [World](World.md) (1)

## Sections

| line | section |
|---:|---|
| 193 | · 1 |
| 279 | · 2 |
| 358 | · 3 |
| 456 | · 4 |
| 505 | · 5 |
| 531 | · 8 |
| 611 | · 6 |
| 655 | · 7 |
| 716 | · 9 |
| 787 | · 10 |
| 912 | · 11 |
| 1200 | · 12 |
| 1368 | · the fixtures |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 98 | `OpeningPoliciesCheck.out` | `System.out` |  |
| 101 | `OpeningPoliciesCheck.BACK` | `"‹ Back", NEXT = "Next", START = "Start the city", FINE = "Fine-tune", HIDE =...` | The page's own words: step 1's and step 2's panels, the foot's buttons and the links that open a second panel. |
| 104 | `OpeningPoliciesCheck.NONE` | `"None", LEAN = "Lean", GENEROUS = "Generous"` | What a question's buttons say, in their order. |
| 115 | `OpeningPoliciesCheck.QUESTIONS` | `List.of(new Question("Pensions", List.of("contrib", "pension"), new double[] ...` | Jerus's table, 2026-12-14: "Just go with lean is they pay pension 4% and they get 60% and generous is they pay 1% and get 95%. |
| 128 | `OpeningPoliciesCheck.DIALS` | `List.of(new Dial("contrib", "Pensions", "Set contributions", TaxPolicy : : ge...` |  |
| 152 | `OpeningPoliciesCheck.WAIT_MS` | `120_000` | The longest a spot is given to be picked and measured, and a window to look for the Earth (ms). |
| 155 | `OpeningPoliciesCheck.CLOCK_MS` | `6000` | How long the clock is left running under the page (ms): a month at its ordinary speed and more. |

## Fields (state)

| line | field | says |
|---:|---|---|
| 97 | `static int fails` |  |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 95 | 1383 | **type** `public final class OpeningPoliciesCheck` | The founding page's second step, "Starting policies": three questions - pensions, EI, food assistance, each None, Lean or Generous - a figure for what comes off every wage, and a Fine-tune of five dials, asked before ... |
| 107 | 3 | **type** `record Question(String name, List<String> keys, double[] none, double[] lean, double[] generous)` | One of Jerus's questions: its name, the dials it sets (by key) and, for each choice, the value of each dial in the order of the keys. |
| 108 | 1 | `double[] values(String choice)` _(in OpeningPoliciesCheck.Question)_ |  |
| 121 | 6 | **type** `record Dial(String key, String page, String set, java.util.function.ToDoubleFunction<TaxPolicy> now)` | The five dials: their PROMISES page, the words of the card's own button that sets them there, and where the city keeps them. |
| 123 | 1 | `String card()` _(in OpeningPoliciesCheck.Dial)_ | The card's title on the PROMISES page: the dial's name, as the cards set their titles. |
| 125 | 1 | `String reads(double v)` _(in OpeningPoliciesCheck.Dial)_ | A value as the dial's page reads it. |
| 136 | 7 | `static double want(String key, String choice)` | What a dial is to be under a choice on its question (None, Lean or Generous), by Jerus's table. |
| 145 | 5 | `static Map<String, Double> all(String choice)` | All five dials as one choice on every question leaves them, by key. |
| 157 | 1 | `private OpeningPoliciesCheck()` |  |
| 159 | 18 | `public static void main(String[] args) throws Exception` |  |
| 178 | 14 | `static void run() throws Exception` |  |

### 1 (lines 193-278)

| line | len | member | says |
|---:|---:|---|---|
| 195 | 72 | `static void stepsAndKeys() throws Exception` |  |
| 269 | 4 | `static String signature(Game g)` | The game's founding as words: its city, its place on the Earth and its world's seed (getFounding() makes a new object each call). |
| 275 | 3 | `static boolean unfounded(Game g, String cityBefore, String foundingBefore)` | Whether the game still has the city and the founding it had before New city was pressed: nothing is founded. |

### 2 (lines 279-357)

| line | len | member | says |
|---:|---:|---|---|
| 281 | 76 | `static void controls() throws Exception` |  |

### 3 (lines 358-455)

| line | len | member | says |
|---:|---:|---|---|
| 360 | 32 | `static void choices() throws Exception` |  |
| 398 | 57 | `static void started(String choice) throws Exception` | A city started with one choice on every question: its dials, its payslip, the Policy tab, and the city a player gives the same promises on the PROMISES pages. |

### 4 (lines 456-504)

| line | len | member | says |
|---:|---:|---|---|
| 458 | 46 | `static void none() throws Exception` |  |

### 5 (lines 505-530)

| line | len | member | says |
|---:|---:|---|---|
| 507 | 23 | `static void lastCity() throws Exception` |  |

### 8 (lines 531-610)

| line | len | member | says |
|---:|---:|---|---|
| 534 | 1 | `static boolean says(List<String> card, String starts)` | Whether a card's words hold one that starts with this. |
| 537 | 28 | `static void standsOn(String where, OpeningBench b, Game g, String card) throws Exception` | The words of a founded city's card that stand on a figure no month may have struck, on the Policy tab. |
| 566 | 44 | `static void beforeTheFirstMonth() throws Exception` |  |

### 6 (lines 611-654)

| line | len | member | says |
|---:|---:|---|---|
| 613 | 31 | `static void saved() throws Exception` |  |
| 646 | 8 | `static void savedQuote() throws Exception` | CUR2. |

### 7 (lines 655-715)

| line | len | member | says |
|---:|---:|---|---|
| 657 | 28 | `static void fitsAndHoldsStill() throws Exception` |  |
| 690 | 25 | `static void fits(String how, OpeningBench b, double[] window, String focused) throws Exception` | One state of the page held to the window: whole, inside it, with no room to scroll. |

### 9 (lines 716-786)

| line | len | member | says |
|---:|---:|---|---|
| 718 | 68 | `static void onePreview() throws Exception` |  |

### 10 (lines 787-911)

| line | len | member | says |
|---:|---:|---|---|
| 790 | 3 | `static EarthData.Place seedsPlace(String seed)` | The place a seed picks on the Earth, as Random does it: where the spot must be once Random's answer lands. |
| 794 | 3 | `static boolean at(double[] spot, EarthData.Place p)` |  |
| 798 | 113 | `static void theCityShown() throws Exception` |  |

### 11 (lines 912-1199)

| line | len | member | says |
|---:|---:|---|---|
| 915 | 67 | `static void openingMoney(OpeningBench b, Game g) throws Exception` | CUR2 on section 10's window. |
| 984 | 73 | `static void earlyMoney(OpeningBench b) throws Exception` | A rate or table choice before the first place must stick to its first name. |
| 1058 | 7 | `static void unnamedCity(OpeningBench b) throws Exception` |  |
| 1066 | 11 | `static void editEarlyMoney(OpeningBench b, boolean table) throws Exception` |  |
| 1078 | 5 | `static void search(OpeningBench b, String place) throws Exception` |  |
| 1085 | 7 | `static void caseOf(String name, Callable<Void> c) throws Exception` | One case of the section: a fixture or a press that cannot be made stops that case only, as a FAIL line, and the next case goes on. |
| 1093 | 106 | `static void keysAndTheThumb() throws Exception` |  |

### 12 (lines 1200-1367)

| line | len | member | says |
|---:|---:|---|---|
| 1203 | 3 | `static boolean sameGround(double[] a, double[] b)` | Whether two places (latitude, longitude in degrees) are the same to a metre. |
| 1208 | 1 | `static boolean sameScale(double a, double b)` | Whether two scales (km a pixel) are one, to a millionth. |
| 1211 | 4 | `static boolean drawnOn(OpeningBench b, long seed, double[] spot) throws Exception` | Whether the globe's picture on show was drawn on the Earth world of a seed round a spot: the world the page names for a view centred on its spot. |
| 1217 | 4 | `static void moreOpen(OpeningBench b) throws Exception` | More options open, where the world's seed is. |
| 1223 | 6 | `static void toTheGlobe(OpeningBench b) throws Exception` | The founding page just opened, no spot picked: the globe as the page leaves it, wide. |
| 1230 | 137 | `static void theGlobe() throws Exception` |  |

### the fixtures (lines 1368-1477)

| line | len | member | says |
|---:|---:|---|---|
| 1370 | 1 | `static Game game(String label)` |  |
| 1372 | 6 | `static OpeningBench bench(Game g, double w, double h) throws Exception` |  |
| 1380 | 5 | `static void fixture(String label, boolean ok, String detail)` | A fixture that must hold for the case to mean anything: its failure is a FAIL line, and stops the section. |
| 1387 | 9 | `static void toStepOne(OpeningBench b) throws Exception` | Step 1 as a player reaches it: the main screen, New city, the Earth known, Random, and Next lit. |
| 1398 | 5 | `static void toStepTwo(OpeningBench b) throws Exception` | Step 2 as a player reaches it: step 1, then Next. |
| 1408 | 18 | `static void toStepTwo(OpeningBench b, Founding f) throws Exception` | Step 2 as a player reaches it on a generated world: Generated, the city's name, the world's seed and the path's, the gold box, then Next. |
| 1428 | 4 | `static void start(OpeningBench b) throws Exception` | Start pressed, and the dive into the spot waited out: the city is founded and open on its map. |
| 1434 | 3 | `static void found(OpeningBench b, Founding f) throws Exception` | A city founded as a harness or a picture founds one, no page: the city opens on its map with nothing promised. |
| 1438 | 1 | `static TaxPolicy policy(Game g)` |  |
| 1440 | 4 | `static boolean nothingPromised(Game g)` |  |
| 1445 | 4 | `static String firstOff(List<String> a, List<String> b)` |  |
| 1451 | 5 | `static void sameCity(String label, Game one, Game two) throws Exception` | Independent foundings' saves, apart from their identities and each write's metadata. |
| 1457 | 9 | `static<T> T quietly(Callable<T> c) throws Exception` |  |
| 1467 | 3 | `static void close(String label, double actual, double expected)` |  |
| 1471 | 1 | `static void check(String label, boolean ok)` |  |
| 1473 | 4 | `static void check(String label, boolean ok, String detail)` |  |

