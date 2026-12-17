# OpeningPoliciesCheck.java - 763 lines · 38 methods · 6 constants · harnesses

`ham/citybuildersim/OpeningPoliciesCheck.java` - generated 2026-12-17 by CodeMap; line numbers are as of that run.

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
>      step 2 is Back; Esc with Fine-tune open closes Fine-tune only; Esc and Back on step 1 are the main screen.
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
>      back, it lights again.
> 
>   4. ALL NONE: THE FOUNDING AS IT WAS. Start at once, Start after choices were moved and put back to None, and Enter on None: each city is,
>      save for save to two months on, the one newGame() founds with the same Founding, no promise and nothing decided.
> 
>   5. NOTHING OF THE LAST CITY: founded from a city with promises in force and a dial staged and never applied, step 2 opens on None, and
>      Start on it untouched promises nothing.
> 
>   6. A CITY STARTED WITH PROMISES SAVES BEFORE THE FIRST PRESS and plays on from the save to the bit (SaveFileCheck's two cities side by
>      side, HBS1), as it does from the promises set any other way.
> 
>   7. IT FITS AND HOLDS STILL at 1,280 x 720 and 1,920 x 1,080: step 1, step 1 with More options, step 2 and step 2 with Fine-tune, each with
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

**Uses:** [OpeningBench](OpeningBench.md) (93), [Game](Game.md) (27), [Founding](Founding.md) (10), [TaxPolicy](TaxPolicy.md) (9), [Unemployment](Unemployment.md) (7), [SaveFileCheck](SaveFileCheck.md) (6), [EconomyManager](EconomyManager.md) (2), [Money](Money.md) (2), [GameFiles](GameFiles.md) (2), [GamePrefs](GamePrefs.md) (2), [Sector](Sector.md) (1), [PolicyPreview](PolicyPreview.md) (1), [TempDirs](TempDirs.md) (1)

## Sections

| line | section |
|---:|---|
| 163 | · 1 |
| 246 | · 2 |
| 316 | · 3 |
| 405 | · 4 |
| 445 | · 5 |
| 471 | · 8 |
| 551 | · 6 |
| 584 | · 7 |
| 625 | · 9 |
| 677 | · the fixtures |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 74 | `OpeningPoliciesCheck.out` | `System.out` |  |
| 77 | `OpeningPoliciesCheck.BACK` | `"‹ Back", NEXT = "Next", START = "Start the city", FINE = "Fine-tune", HIDE =...` | The page's own words: step 1's and step 2's panels, the foot's buttons and the links that open a second panel. |
| 80 | `OpeningPoliciesCheck.NONE` | `"None", LEAN = "Lean", GENEROUS = "Generous"` | What a question's buttons say, in their order. |
| 91 | `OpeningPoliciesCheck.QUESTIONS` | `List.of(new Question("Pensions", List.of("contrib", "pension"), new double[] ...` | Jerus's table, 2026-12-14: "Just go with lean is they pay pension 4% and they get 60% and generous is they pay 1% and get 95%. |
| 104 | `OpeningPoliciesCheck.DIALS` | `List.of(new Dial("contrib", "Pensions", "Set contributions", TaxPolicy : : ge...` |  |
| 128 | `OpeningPoliciesCheck.WAIT_MS` | `120_000` | The longest a spot is given to be picked and measured, and a window to look for the Earth (ms). |

## Fields (state)

| line | field | says |
|---:|---|---|
| 73 | `static int fails` |  |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 71 | 693 | **type** `public final class OpeningPoliciesCheck` | The founding page's second step, "Starting policies": three questions - pensions, EI, food assistance, each None, Lean or Generous - a figure for what comes off every wage, and a Fine-tune of five dials, asked before ... |
| 83 | 3 | **type** `record Question(String name, List<String> keys, double[] none, double[] lean, double[] generous)` | One of Jerus's questions: its name, the dials it sets (by key) and, for each choice, the value of each dial in the order of the keys. |
| 84 | 1 | `double[] values(String choice)` _(in OpeningPoliciesCheck.Question)_ |  |
| 97 | 6 | **type** `record Dial(String key, String page, String set, java.util.function.ToDoubleFunction<TaxPolicy> now)` | The five dials: their PROMISES page, the words of the card's own button that sets them there, and where the city keeps them. |
| 99 | 1 | `String card()` _(in OpeningPoliciesCheck.Dial)_ | The card's title on the PROMISES page: the dial's name, as the cards set their titles. |
| 101 | 1 | `String reads(double v)` _(in OpeningPoliciesCheck.Dial)_ | A value as the dial's page reads it. |
| 112 | 7 | `static double want(String key, String choice)` | What a dial is to be under a choice on its question (None, Lean or Generous), by Jerus's table. |
| 121 | 5 | `static Map<String, Double> all(String choice)` | All five dials as one choice on every question leaves them, by key. |
| 130 | 1 | `private OpeningPoliciesCheck()` |  |
| 132 | 18 | `public static void main(String[] args) throws Exception` |  |
| 151 | 11 | `static void run() throws Exception` |  |

### 1 (lines 163-245)

| line | len | member | says |
|---:|---:|---|---|
| 165 | 69 | `static void stepsAndKeys() throws Exception` |  |
| 236 | 4 | `static String signature(Game g)` | The game's founding as words: its city, its place on the Earth and its world's seed (getFounding() makes a new object each call). |
| 242 | 3 | `static boolean unfounded(Game g, String cityBefore, String foundingBefore)` | Whether the game still has the city and the founding it had before New city was pressed: nothing is founded. |

### 2 (lines 246-315)

| line | len | member | says |
|---:|---:|---|---|
| 248 | 67 | `static void controls() throws Exception` |  |

### 3 (lines 316-404)

| line | len | member | says |
|---:|---:|---|---|
| 318 | 32 | `static void choices() throws Exception` |  |
| 352 | 52 | `static void started(String choice) throws Exception` | A city started with one choice on every question: its dials, its payslip, the Policy tab, and the city a player gives the same promises on the PROMISES pages. |

### 4 (lines 405-444)

| line | len | member | says |
|---:|---:|---|---|
| 407 | 37 | `static void none() throws Exception` |  |

### 5 (lines 445-470)

| line | len | member | says |
|---:|---:|---|---|
| 447 | 23 | `static void lastCity() throws Exception` |  |

### 8 (lines 471-550)

| line | len | member | says |
|---:|---:|---|---|
| 474 | 1 | `static boolean says(List<String> card, String starts)` | Whether a card's words hold one that starts with this. |
| 477 | 28 | `static void standsOn(String where, OpeningBench b, Game g, String card) throws Exception` | The words of a founded city's card that stand on a figure no month may have struck, on the Policy tab. |
| 506 | 44 | `static void beforeTheFirstMonth() throws Exception` |  |

### 6 (lines 551-583)

| line | len | member | says |
|---:|---:|---|---|
| 553 | 30 | `static void saved() throws Exception` |  |

### 7 (lines 584-624)

| line | len | member | says |
|---:|---:|---|---|
| 586 | 22 | `static void fitsAndHoldsStill() throws Exception` |  |
| 610 | 14 | `static void fits(String how, OpeningBench b, double[] window) throws Exception` | One state of the page held to the window: whole, inside it, with no room to scroll, and still under a redraw with nothing changed. |

### 9 (lines 625-676)

| line | len | member | says |
|---:|---:|---|---|
| 627 | 49 | `static void onePreview() throws Exception` |  |

### the fixtures (lines 677-763)

| line | len | member | says |
|---:|---:|---|---|
| 679 | 1 | `static Game game(String label)` |  |
| 681 | 6 | `static OpeningBench bench(Game g, double w, double h) throws Exception` |  |
| 689 | 5 | `static void fixture(String label, boolean ok, String detail)` | A fixture that must hold for the case to mean anything: its failure is a FAIL line, and stops the section. |
| 696 | 9 | `static void toStepOne(OpeningBench b) throws Exception` | Step 1 as a player reaches it: the main screen, New city, the Earth known, Random, and Next lit. |
| 707 | 5 | `static void toStepTwo(OpeningBench b) throws Exception` | Step 2 as a player reaches it: step 1, then Next. |
| 714 | 4 | `static void start(OpeningBench b) throws Exception` | Start pressed, and the dive into the spot waited out: the city is founded and open on its map. |
| 720 | 3 | `static void found(OpeningBench b, Founding f) throws Exception` | A city founded as a harness or a picture founds one, no page: the city opens on its map with nothing promised. |
| 724 | 1 | `static TaxPolicy policy(Game g)` |  |
| 726 | 4 | `static boolean nothingPromised(Game g)` |  |
| 731 | 4 | `static String firstOff(List<String> a, List<String> b)` |  |
| 737 | 5 | `static void sameCity(String label, Game one, Game two) throws Exception` | Independent foundings' saves, apart from their identities and each write's metadata. |
| 743 | 9 | `static<T> T quietly(Callable<T> c) throws Exception` |  |
| 753 | 3 | `static void close(String label, double actual, double expected)` |  |
| 757 | 1 | `static void check(String label, boolean ok)` |  |
| 759 | 4 | `static void check(String label, boolean ok, String detail)` |  |

