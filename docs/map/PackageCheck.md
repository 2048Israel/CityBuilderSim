# PackageCheck.java - 126 lines · 8 methods · 0 constants · harnesses

`ham/citybuildersim/PackageCheck.java` - generated 2026-12-08 by CodeMap; line numbers are as of that run.

> Banks selling loans: a package's price, its buyers' appetite and the money it moves (LP1).
> WHY: until LP1 a loan stayed on the bank's book from its advance to its last payment; a package sells a month's
> loans to a buyer for a price (spec-credit-housing.md 2.5), and the price, the appetite and every dollar that
> moves with a sale must be the study's and must close.
> What this has to prove:
> 1. part 1's prices to the cent (packages.py, out/packages.txt);
> 2. a pass-through's cash sums to its loans';
> 3. insured losses land on the treasury;
> 4. laxity raises defaults by LAX_PD x lambda;
> 5. buyers stop past half over their reference;
> 6. the money: a sale, the servicing, the buyers' cash and the losses each on one line, the audit closed, the
>    bank's book and capital the same across a sale but for what it books;
> 7. saves.

**Uses:** [LoanPackage](LoanPackage.md) (65)

## Fields (state)

| line | field | says |
|---:|---|---|
| 19 | `static int fails` |  |

## Methods, in file order

| line | len | member | says |
|---:|---:|---|---|
| 18 | 109 | **type** `public final class PackageCheck` | Banks selling loans: a package's price, its buyers' appetite and the money it moves (LP1). |
| 20 | 3 | `static void check(String label, boolean pass)` |  |
| 23 | 3 | `static void close(String label, double got, double want, double tolerance)` |  |
| 26 | 3 | `static boolean refused(Runnable call)` |  |
| 31 | 3 | `static LoanPackage.Flows mortgages(double cpr, double cdr, double recovery)` | A five-year mortgage package at part 1's terms: coupon 4.55%, 25-year amortization, 60-month term. |
| 35 | 4 | `static LoanPackage.Flows cards(double cdr)` | A card pool at part 1b's terms: 21%, a 6-month amortization, 24 months. |
| 41 | 52 | `static void prices()` | The study's prices (out/packages.txt, typed): rows by buyer yield, columns CDR 0, 0.3, 1, 3%. |
| 95 | 23 | `static void appetite()` | The buyers' rule: all of an offer while defaults are within PAY_LESS of the reference, none from STAY_AWAY. |
| 119 | 7 | `public static void main(String[] args)` |  |

