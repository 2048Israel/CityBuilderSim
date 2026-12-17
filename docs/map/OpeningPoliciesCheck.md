# OpeningPoliciesCheck.java - 711 lines · 42 methods · 5 constants · harnesses

`ham/citybuildersim/OpeningPoliciesCheck.java` - generated 2026-12-17 by CodeMap; line numbers are as of that run.

> The opening policies hold: a founding offers its promises before the first month on one page by whom, every figure on it
> the one preview of everything staged, a promise set there is the policy screen's and stands from the first month, and
> starting as it stands is the founding as it was (ui/OpeningPolicies).
> 
> WHY (FO2, 2026-11-30). Jerus, 2026-11-24: "just when they click found city a popup appears that of you want to put up
> some policies before game start ... the pmayer can just click and set or just skip and done". The popup stands between
> two screens no harness opened, over a city that has been founded and not yet opened, and the dials it draws belong to
> another screen: a staged value left by the last city, or one applied twice, would be a promise nobody made.
> 
> WHAT THIS HAS TO PROVE, in the real window from its main menu (ui.OpeningBench):
> 
>   1. IT COMES UP ON THE FOUNDING, from Found's button and from Enter, over a city at its founding month: the clock
>      holds under it, P opens no menu over it, and the Enter that founded the city starts nothing while it is held.
> 
>   2. ITS CONTROLS ARE THE POLICY SCREEN'S: the page is four rows by whom (seniors, the out of work, the hungry, sectors)
>      and no tabs; each dial is one control on its Lever's ends, step and reading with today's value ticked, and those
>      words are the ones its card on the PROMISES page says; every sector has its chip; no dial and no sector stands
>      set, and nothing on the page has an Apply.
> 
>   3. SET AND START: five dials stepped and a sector protected are staged and on nothing yet, each a change in the
>      accent and a chip that takes it out; "Start the city" puts them on the city, in force in the first month and on
>      the policy screen; and the city is, save for save to two months on, the one whose player set the same on the
>      PROMISES pages by the cards' own buttons.
> 
>   4. "START AS IT STANDS", by its button, by Esc, and "Start the city" with nothing set, after dials were moved and taken
>      back out: the city is, save for save to two months on, the one newGame() founds, with no promise and nothing in
>      its decision log.
> 
>   5. NOTHING OF THE LAST CITY: founded from a city with promises in force, a sector protected and a dial staged and
>      never applied, the popup shows the new city's founding, and Start on it untouched promises nothing.
> 
>   6. A CITY STARTED WITH PROMISES SAVES BEFORE THE FIRST PRESS and plays on from the save to the bit (SaveFileCheck's
>      two cities side by side, HBS1), as it does from the promises set any other way.
> 
>   8. BEFORE THE FIRST MONTH (EIF1) nobody lives here and no wage is paid, and its cards say so: EI's insured maximum is
>      the one today's unskilled wage makes it, never "$0 a month"; a card whose figures come off the wages says there is no
>      payroll, the pension that there is no senior, EI that there is no claimant, and the cover is of no pension paid. The
>      same words on the Policy tab; from the first month struck each reads the month's own, as it did.
> 
>   7. IT FITS AND HOLDS STILL at 1,536 x 864 and 1,920 x 1,080: the panel inside the window, the page whole with nothing
>      cut, past its side or over other words, an unchanged redraw moving and making nothing, the kept draw as one made
>      new, and the panel and its buttons where they were whatever is staged.
> 
>   9. ONE PREVIEW OF EVERYTHING STAGED (UX23, Checks to settle 1): on a city with a payroll and seniors, with both pension
>      dials staged the head's three figures and every figure of every row are PolicyPreview's reading of the policy with
>      every staged dial together, against the policy as it stands; never a dial's own move alone. On the four tabs that
>      this page replaced, one card said the treasury pays $0 and the other $176 where together it is $104, and the cover
>      "no pension paid" where it is 41%.

**Uses:** [OpeningBench](OpeningBench.md) (84), [Game](Game.md) (33), [PolicyPreview](PolicyPreview.md) (23), [Founding](Founding.md) (15), [TaxPolicy](TaxPolicy.md) (14), [Unemployment](Unemployment.md) (10), [Money](Money.md) (6), [SaveFileCheck](SaveFileCheck.md) (6), [SteadyBench](SteadyBench.md) (6), [EconomyManager](EconomyManager.md) (5), [Sector](Sector.md) (3), [Sectors](Sectors.md) (2), [GameFiles](GameFiles.md) (2), [GamePrefs](GamePrefs.md) (2), [TempDirs](TempDirs.md) (1)

## Sections

| line | section |
|---:|---|
| 128 | · 1 |
| 166 | · 2 |
| 204 | · 3 |
| 282 | · 4 |
| 320 | · 5 |
| 348 | · 8 |
| 454 | · 6 |
| 476 | · 7 |
| 520 | · 9 |
| 638 | · the fixtures |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 70 | `OpeningPoliciesCheck.out` | `System.out` |  |
| 79 | `OpeningPoliciesCheck.DIALS` | `List.of(new Dial("contrib", "WHAT WORKERS PAY IN", "Pensions",.0025, 2, "Set ...` |  |
| 87 | `OpeningPoliciesCheck.ROWS` | `List.of("Seniors", "The out of work", "The hungry", "Sectors")` | The rows of the page by whom, in the order drawn. |
| 90 | `OpeningPoliciesCheck.PROTECTED` | `Sectors.RETAIL` | The sector protected. |
| 93 | `OpeningPoliciesCheck.CLOCK_MS` | `6000` | How long the clock is left running under the popup (ms): a month at its ordinary speed and more. |

## Fields (state)

| line | field | says |
|---:|---|---|
| 69 | `static int fails` |  |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 67 | 645 | **type** `public final class OpeningPoliciesCheck` | The opening policies hold: a founding offers its promises before the first month on one page by whom, every figure on it the one preview of everything staged, a promise set there is the policy screen's and stands from... |
| 73 | 5 | **type** `record Dial(String key, String card, String page, double step, int presses, String set, java.util.function....` | The five dials: their card, their PROMISES page, their step, how many times this presses +, how the card's own button starts. |
| 74 | 1 | `double want()` _(in OpeningPoliciesCheck.Dial)_ |  |
| 76 | 1 | `String reads(double v)` _(in OpeningPoliciesCheck.Dial)_ | A value as this dial's card reads it: to two places for the two rates a quarter point and a twentieth move, to none for the rest. |
| 95 | 1 | `private OpeningPoliciesCheck()` |  |
| 97 | 18 | `public static void main(String[] args) throws Exception` |  |
| 116 | 11 | `static void run() throws Exception` |  |

### 1 (lines 128-165)

| line | len | member | says |
|---:|---:|---|---|
| 130 | 35 | `static void comesUp() throws Exception` |  |

### 2 (lines 166-203)

| line | len | member | says |
|---:|---:|---|---|
| 168 | 35 | `static void controls() throws Exception` |  |

### 3 (lines 204-281)

| line | len | member | says |
|---:|---:|---|---|
| 206 | 65 | `static void setAndStart() throws Exception` |  |
| 273 | 3 | `static String reads(Dial d)` | A dial's value as its card reads it. |
| 277 | 4 | `static void setOnThePopup(OpeningBench b, Game g) throws Exception` |  |

### 4 (lines 282-319)

| line | len | member | says |
|---:|---:|---|---|
| 284 | 35 | `static void skip() throws Exception` |  |

### 5 (lines 320-347)

| line | len | member | says |
|---:|---:|---|---|
| 322 | 25 | `static void lastCity() throws Exception` |  |

### 8 (lines 348-453)

| line | len | member | says |
|---:|---:|---|---|
| 351 | 1 | `static boolean says(List<String> card, String starts)` | Whether a card's words hold one that starts with this. |
| 354 | 28 | `static void standsOn(String where, OpeningBench b, Game g, String card) throws Exception` | The words of a founded city's card that stand on a figure no month may have struck, on the popup or on the Policy tab. |
| 384 | 1 | `static boolean mentions(List<String> row, String text)` | Whether a row's words hold one that has this in it. |
| 387 | 19 | `static void standsOnPage(String where, OpeningBench b, Game g) throws Exception` | The words of a founded city's opening page that stand on a figure no month may have struck: what each row stands against, and the insured maximum, as the Policy tab's cards say them. |
| 407 | 46 | `static void beforeTheFirstMonth() throws Exception` |  |

### 6 (lines 454-475)

| line | len | member | says |
|---:|---:|---|---|
| 456 | 19 | `static void saved() throws Exception` |  |

### 7 (lines 476-519)

| line | len | member | says |
|---:|---:|---|---|
| 478 | 41 | `static void stillAndFits() throws Exception` |  |

### 9 (lines 520-637)

| line | len | member | says |
|---:|---:|---|---|
| 523 | 5 | `static String said(List<String> words, String label)` | What a page's figure says, by its label: "$176" when it stands, "$0 \u2192 $104" once it has moved. |
| 530 | 1 | `static String shows(String now, String staged)` | What a figure is to say: the one figure, or as it stands and then as staged. |
| 533 | 12 | `static OpeningBench withBothPensionDialsStaged(Game g) throws Exception` | A city with a payroll and seniors, the popup opened over it, the pension at its top and the contribution at two fifths of what that costs. |
| 547 | 6 | `static void stageBoth(OpeningBench b, Game g) throws Exception` | The pension at its top and the contribution at the step nearest two fifths of what that pension costs, staged. |
| 555 | 5 | `static double pensionAtTop(Game g)` | What the pension would cost at its top replacement. |
| 561 | 3 | `static double[] dialsOf(TaxPolicy p)` |  |
| 565 | 72 | `static void onePreview() throws Exception` |  |

### the fixtures (lines 638-711)

| line | len | member | says |
|---:|---:|---|---|
| 640 | 1 | `static Game game(String label)` |  |
| 642 | 6 | `static OpeningBench bench(Game g, double w, double h) throws Exception` |  |
| 649 | 3 | `static void found(OpeningBench b, Founding f) throws Exception` |  |
| 653 | 1 | `static TaxPolicy policy(Game g)` |  |
| 655 | 1 | `static Sector sector(Game g, String key)` |  |
| 657 | 4 | `static boolean nothingPromised(Game g)` |  |
| 662 | 3 | `static boolean onlyProtected(Game g)` |  |
| 666 | 3 | `static boolean inside(double[] box, int[] size)` |  |
| 670 | 3 | `static boolean in(double[] box, double[] of)` |  |
| 674 | 4 | `static boolean same(double[] a, double[] b)` |  |
| 679 | 4 | `static String firstOff(List<String> a, List<String> b)` |  |
| 685 | 5 | `static void sameCity(String label, Game one, Game two) throws Exception` | Independent foundings' saves, apart from their identities and each write's metadata. |
| 691 | 9 | `static<T> T quietly(Callable<T> c) throws Exception` |  |
| 701 | 3 | `static void close(String label, double actual, double expected)` |  |
| 705 | 1 | `static void check(String label, boolean ok)` |  |
| 707 | 4 | `static void check(String label, boolean ok, String detail)` |  |

