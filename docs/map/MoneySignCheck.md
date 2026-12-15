# MoneySignCheck.java - 410 lines · 10 methods · 5 constants · harnesses

`ham/citybuildersim/MoneySignCheck.java` - generated 2026-12-15 by CodeMap; line numbers are as of that run.

> The money's sign is the city's to choose and place (FM1).
> 
> WHY THIS EXISTS. Jerus, 2026-11-02: his Rotterdam typed "fRotterdam Guilder"
> for the sign, because the only sign a city had was the "$" with the money's
> first letter in front of it. The sign is its own field now, before the figure
> or after it ("2.6M kr"), and Currency.write() is the one writer of it. Two
> promises, and a harness for each:
> 
>   - THE DEFAULT SIGN STAYS IN THE SAME PLACE. Section 1 checks the screen
>     formatters' precision and placement for the default "$" before.
>     LongPlaytest compares the historical trace against main's.
>   - A SIGN AFTER IS WRITTEN EVERYWHERE THE "$" WAS, and nowhere else: section
>     4 puts a krona after the figure and reads every form back.
> 
> What it proves, a section each, every one a fixture that causes the condition:
> 
>   1. "$" before writes the golden table for totals, prices and movements.
>   2. write() places the sign: before and after, with a space where a letter
>      touches the figure, and a minus never moved.
>   3. The qualified sign the save keeps: the initial and the sign where the sign
>      is one the vault's moneys also use ("$", "¥", "€", "C$"), the sign alone
>      where it is the city's own ("kr", "zł", "R$"). A page writes one sign
>      (UX8): it is the foreign money that is marked, by its code where its mark
>      is the city's sign (ForeignAccounts.markOf()).
>   4. Every form with "kr" after: no "$", each ends in " kr", the foreign money
>      is written the same whatever the city's sign is.
>   5. signProblem() and typed().
>   6. The save keeps the sign and its place, and a load sets what the static
>      formatters write.
>   7. The founding row offers only the signs the interface's font draws
>      (ui/SignFont; the run says which candidates it dropped), a city founded
>      with a typed "kr"-after money writes it, and Currency.using() puts back
>      the money it found, also when its drawing throws.

**Uses:** [Currency](Currency.md) (116), [Money](Money.md) (83), [Game](Game.md) (15), [ForeignAccounts](ForeignAccounts.md) (14), [SignFont](SignFont.md) (9), [Founding](Founding.md) (5), [Formats](Formats.md) (4), [GameFiles](GameFiles.md) (4), [DataSave](DataSave.md) (2)

## Sections

| line | section |
|---:|---|
| 185 | · · 1 |
| 210 | · · 2 |
| 229 | · · 3 |
| 245 | · · 4 |
| 313 | · · 5 |
| 343 | · · 6 |
| 368 | · · 7 |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 58 | `MoneySignCheck.V` | `{ 0, - 0.0004, 0.4, - 5, 12.3456, 999.6, 2.6e3, - 2.6e6, 1e12, 1.3e15, 1e-7, ...` | Model thousands: zero, a fractional loss, whole dollars, k to T and past it, and prices under a dollar. |
| 62 | `MoneySignCheck.D` | `{ 0, - 0.4, 0.4, 9999, 10000, 99999.5, 999499, 999500, - 999600, 1e9 - 1, 999...` | Dollars, for tightMoney(): either side of each place it changes unit. |
| 96 | `MoneySignCheck.GOLDEN` | `{ { "money", "$0", "−$0.40", "$400", "−$5,000", "$12.3k", "$1.0M", "$2.6M", "...` | "$" before, at V (at D for tight): the form's name and one string per input. |
| 123 | `MoneySignCheck.REAL_OUT` | `System.out` |  |
| 124 | `MoneySignCheck.QUIET` | `new PrintStream(OutputStream.nullOutputStream())` |  |

## Fields (state)

| line | field | says |
|---:|---|---|
| 47 | `private static int fails, checks` |  |

## Methods, in file order

| line | len | member | says |
|---:|---:|---|---|
| 45 | 366 | **type** `public class MoneySignCheck` | The money's sign is the city's to choose and place (FM1). |
| 49 | 1 | `static void check(String label, boolean ok)` |  |
| 51 | 5 | `static void check(String label, boolean ok, String detail)` |  |
| 66 | 5 | `static String oldMarked(String prefix, String amount)` | The old ui.Money.marked(), as it was written before FM1: the reference the "$" before must still equal. |
| 73 | 21 | `static String apply(String form, double x)` | One form of the golden table at one input. |
| 127 | 4 | `static<T> T quietly(java.util.function.Supplier<T> work)` | Runs a piece of the city with the game's own narration off. |
| 133 | 1 | `static Currency krona()` | A krona after the figure, the fixture of sections 4 and 6. |
| 136 | 13 | `static List<String> forms(double x)` | The forms of one input that write the city's money, for the signs to be read off. |
| 151 | 20 | `static void oneSign(Currency yen, Currency eur)` | 3, since UX8: the one sign a page writes, and the foreign money's mark where the city's sign is that mark. |
| 172 | 11 | `public static void main(String[] args) throws Exception` |  |
| 184 | 226 | `static void sections()` |  |

