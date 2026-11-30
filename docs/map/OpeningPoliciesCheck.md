# OpeningPoliciesCheck.java - 458 lines · 30 methods · 4 constants · harnesses

`ham/citybuildersim/OpeningPoliciesCheck.java` - generated 2026-11-30 by CodeMap; line numbers are as of that run.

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
>   7. IT FITS AND HOLDS STILL at 1,536 x 864 and 1,920 x 1,080: the panel inside the window, the dials' pages whole and
>      Subsidies scrolling in its place, an unchanged redraw moving and making nothing, the kept draw as one made new,
>      and the panel and its buttons where they were whatever is staged.

**Uses:** [OpeningBench](OpeningBench.md) (31), [Game](Game.md) (25), [Founding](Founding.md) (13), [TaxPolicy](TaxPolicy.md) (7), [SaveFileCheck](SaveFileCheck.md) (6), [SteadyBench](SteadyBench.md) (6), [Sectors](Sectors.md) (2), [Sector](Sector.md) (2), [GameFiles](GameFiles.md) (2), [GamePrefs](GamePrefs.md) (2), [TempDirs](TempDirs.md) (1)

## Sections

| line | section |
|---:|---|
| 104 | · 1 |
| 137 | · 2 |
| 166 | · 3 |
| 245 | · 4 |
| 283 | · 5 |
| 310 | · 6 |
| 332 | · 7 |
| 377 | · the fixtures |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 53 | `OpeningPoliciesCheck.out` | `System.out` |  |
| 60 | `OpeningPoliciesCheck.DIALS` | `List.of(new Dial("WHAT WORKERS PAY IN", "Pensions",.0025, 2, "Set contributio...` |  |
| 68 | `OpeningPoliciesCheck.PROTECTED` | `Sectors.RETAIL` | The sector protected. |
| 71 | `OpeningPoliciesCheck.CLOCK_MS` | `6000` | How long the clock is left running under the popup (ms): a month at its ordinary speed and more. |

## Fields (state)

| line | field | says |
|---:|---|---|
| 52 | `static int fails` |  |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 50 | 409 | **type** `public final class OpeningPoliciesCheck` | The opening policies hold: a founding offers its promises before the first month, a promise set there is the policy screen's and stands from the first month, and a skip is the founding as it was (ui/OpeningPolicies). |
| 56 | 3 | **type** `record Dial(String card, String page, double step, int presses, String set, java.util.function.ToDoubleFunc...` | The five dials: their card, their PROMISES page, their step, how many times this presses +, how the card's own button starts. |
| 57 | 1 | `double want()` _(in OpeningPoliciesCheck.Dial)_ |  |
| 73 | 1 | `private OpeningPoliciesCheck()` |  |
| 75 | 18 | `public static void main(String[] args) throws Exception` |  |
| 94 | 9 | `static void run() throws Exception` |  |

### 1 (lines 104-136)

| line | len | member | says |
|---:|---:|---|---|
| 106 | 30 | `static void comesUp() throws Exception` |  |

### 2 (lines 137-165)

| line | len | member | says |
|---:|---:|---|---|
| 139 | 26 | `static void controls() throws Exception` |  |

### 3 (lines 166-244)

| line | len | member | says |
|---:|---:|---|---|
| 168 | 62 | `static void setAndStart() throws Exception` |  |
| 232 | 3 | `static String reads(Dial d)` | A dial's value as its card reads it. |
| 236 | 8 | `static void setOnThePopup(OpeningBench b, Game g) throws Exception` |  |

### 4 (lines 245-282)

| line | len | member | says |
|---:|---:|---|---|
| 247 | 35 | `static void skip() throws Exception` |  |

### 5 (lines 283-309)

| line | len | member | says |
|---:|---:|---|---|
| 285 | 24 | `static void lastCity() throws Exception` |  |

### 6 (lines 310-331)

| line | len | member | says |
|---:|---:|---|---|
| 312 | 19 | `static void saved() throws Exception` |  |

### 7 (lines 332-376)

| line | len | member | says |
|---:|---:|---|---|
| 334 | 42 | `static void stillAndFits() throws Exception` |  |

### the fixtures (lines 377-458)

| line | len | member | says |
|---:|---:|---|---|
| 379 | 1 | `static Game game(String label)` |  |
| 381 | 6 | `static OpeningBench bench(Game g, double w, double h) throws Exception` |  |
| 388 | 3 | `static void found(OpeningBench b, Founding f) throws Exception` |  |
| 392 | 1 | `static TaxPolicy policy(Game g)` |  |
| 394 | 1 | `static Sector sector(Game g, String key)` |  |
| 396 | 4 | `static boolean nothingPromised(Game g)` |  |
| 401 | 3 | `static boolean onlyProtected(Game g)` |  |
| 405 | 7 | `static List<String> quietWords(OpeningBench b, String card)` |  |
| 413 | 3 | `static boolean inside(double[] box, int[] size)` |  |
| 417 | 3 | `static boolean in(double[] box, double[] of)` |  |
| 421 | 4 | `static boolean same(double[] a, double[] b)` |  |
| 426 | 4 | `static String firstOff(List<String> a, List<String> b)` |  |
| 432 | 5 | `static void sameCity(String label, Game one, Game two) throws Exception` | Two cities' saves, every key of the save but when it was written. |
| 438 | 9 | `static<T> T quietly(Callable<T> c) throws Exception` |  |
| 448 | 3 | `static void close(String label, double actual, double expected)` |  |
| 452 | 1 | `static void check(String label, boolean ok)` |  |
| 454 | 4 | `static void check(String label, boolean ok, String detail)` |  |

