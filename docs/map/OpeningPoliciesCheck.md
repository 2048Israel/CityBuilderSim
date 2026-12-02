# OpeningPoliciesCheck.java - 550 lines · 33 methods · 4 constants · harnesses

`ham/citybuildersim/OpeningPoliciesCheck.java` - generated 2026-12-01 by CodeMap; line numbers are as of that run.

> The opening policies hold: a founding offers its promises before the first month, a promise set there is the policy
> screen's and stands from the first month, and a skip is the founding as it was (ui/OpeningPolicies).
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
>   2. ITS CONTROLS ARE THE POLICY SCREEN'S: each dial card reads, word for word, as the same card on its PROMISES page
>      of the same city; every sector has its card; no dial and no sector stands set, and no card has an Apply.
> 
>   3. SET AND START: five dials stepped and a sector protected are staged and on nothing yet; Start puts them on the
>      city, in force in the first month and on the policy screen; and the city is, save for save to two months on, the
>      one whose player set the same on the PROMISES pages by the cards' own buttons.
> 
>   4. SKIP, by its button, by Esc, and by Start with nothing set, after dials were moved and taken back out: the city
>      is, save for save to two months on, the one newGame() founds, with no promise and nothing in its decision log.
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
>   7. IT FITS AND HOLDS STILL at 1,536 x 864 and 1,920 x 1,080: the panel inside the window, the dials' pages whole and
>      Subsidies scrolling in its place, an unchanged redraw moving and making nothing, the kept draw as one made new,
>      and the panel and its buttons where they were whatever is staged.

**Uses:** [OpeningBench](OpeningBench.md) (36), [Game](Game.md) (28), [Founding](Founding.md) (14), [TaxPolicy](TaxPolicy.md) (7), [Unemployment](Unemployment.md) (7), [SaveFileCheck](SaveFileCheck.md) (6), [SteadyBench](SteadyBench.md) (6), [Sectors](Sectors.md) (2), [Sector](Sector.md) (2), [EconomyManager](EconomyManager.md) (2), [Money](Money.md) (2), [GameFiles](GameFiles.md) (2), [GamePrefs](GamePrefs.md) (2), [PolicyPreview](PolicyPreview.md) (1), [TempDirs](TempDirs.md) (1)

## Sections

| line | section |
|---:|---|
| 111 | · 1 |
| 144 | · 2 |
| 173 | · 3 |
| 252 | · 4 |
| 290 | · 5 |
| 317 | · 8 |
| 402 | · 6 |
| 424 | · 7 |
| 469 | · the fixtures |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 59 | `OpeningPoliciesCheck.out` | `System.out` |  |
| 66 | `OpeningPoliciesCheck.DIALS` | `List.of(new Dial("WHAT WORKERS PAY IN", "Pensions",.0025, 2, "Set contributio...` |  |
| 74 | `OpeningPoliciesCheck.PROTECTED` | `Sectors.RETAIL` | The sector protected. |
| 77 | `OpeningPoliciesCheck.CLOCK_MS` | `6000` | How long the clock is left running under the popup (ms): a month at its ordinary speed and more. |

## Fields (state)

| line | field | says |
|---:|---|---|
| 58 | `static int fails` |  |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 56 | 495 | **type** `public final class OpeningPoliciesCheck` | The opening policies hold: a founding offers its promises before the first month, a promise set there is the policy screen's and stands from the first month, and a skip is the founding as it was (ui/OpeningPolicies). |
| 62 | 3 | **type** `record Dial(String card, String page, double step, int presses, String set, java.util.function.ToDoubleFunc...` | The five dials: their card, their PROMISES page, their step, how many times this presses +, how the card's own button starts. |
| 63 | 1 | `double want()` _(in OpeningPoliciesCheck.Dial)_ |  |
| 79 | 1 | `private OpeningPoliciesCheck()` |  |
| 81 | 18 | `public static void main(String[] args) throws Exception` |  |
| 100 | 10 | `static void run() throws Exception` |  |

### 1 (lines 111-143)

| line | len | member | says |
|---:|---:|---|---|
| 113 | 30 | `static void comesUp() throws Exception` |  |

### 2 (lines 144-172)

| line | len | member | says |
|---:|---:|---|---|
| 146 | 26 | `static void controls() throws Exception` |  |

### 3 (lines 173-251)

| line | len | member | says |
|---:|---:|---|---|
| 175 | 62 | `static void setAndStart() throws Exception` |  |
| 239 | 3 | `static String reads(Dial d)` | A dial's value as its card reads it. |
| 243 | 8 | `static void setOnThePopup(OpeningBench b, Game g) throws Exception` |  |

### 4 (lines 252-289)

| line | len | member | says |
|---:|---:|---|---|
| 254 | 35 | `static void skip() throws Exception` |  |

### 5 (lines 290-316)

| line | len | member | says |
|---:|---:|---|---|
| 292 | 24 | `static void lastCity() throws Exception` |  |

### 8 (lines 317-401)

| line | len | member | says |
|---:|---:|---|---|
| 320 | 1 | `static boolean says(List<String> card, String starts)` | Whether a card's words hold one that starts with this. |
| 323 | 28 | `static void standsOn(String where, OpeningBench b, Game g, String card) throws Exception` | The words of a founded city's card that stand on a figure no month may have struck, on the popup or on the Policy tab. |
| 352 | 49 | `static void beforeTheFirstMonth() throws Exception` |  |

### 6 (lines 402-423)

| line | len | member | says |
|---:|---:|---|---|
| 404 | 19 | `static void saved() throws Exception` |  |

### 7 (lines 424-468)

| line | len | member | says |
|---:|---:|---|---|
| 426 | 42 | `static void stillAndFits() throws Exception` |  |

### the fixtures (lines 469-550)

| line | len | member | says |
|---:|---:|---|---|
| 471 | 1 | `static Game game(String label)` |  |
| 473 | 6 | `static OpeningBench bench(Game g, double w, double h) throws Exception` |  |
| 480 | 3 | `static void found(OpeningBench b, Founding f) throws Exception` |  |
| 484 | 1 | `static TaxPolicy policy(Game g)` |  |
| 486 | 1 | `static Sector sector(Game g, String key)` |  |
| 488 | 4 | `static boolean nothingPromised(Game g)` |  |
| 493 | 3 | `static boolean onlyProtected(Game g)` |  |
| 497 | 7 | `static List<String> quietWords(OpeningBench b, String card)` |  |
| 505 | 3 | `static boolean inside(double[] box, int[] size)` |  |
| 509 | 3 | `static boolean in(double[] box, double[] of)` |  |
| 513 | 4 | `static boolean same(double[] a, double[] b)` |  |
| 518 | 4 | `static String firstOff(List<String> a, List<String> b)` |  |
| 524 | 5 | `static void sameCity(String label, Game one, Game two) throws Exception` | Two cities' saves, every key of the save but when it was written. |
| 530 | 9 | `static<T> T quietly(Callable<T> c) throws Exception` |  |
| 540 | 3 | `static void close(String label, double actual, double expected)` |  |
| 544 | 1 | `static void check(String label, boolean ok)` |  |
| 546 | 4 | `static void check(String label, boolean ok, String detail)` |  |

