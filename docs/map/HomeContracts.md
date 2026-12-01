# HomeContracts.java - 154 lines · 14 methods · 0 constants · model

`ham/citybuildersim/HomeContracts.java` - generated 2026-11-30 by CodeMap; line numbers are as of that run.

> The city's home-loan contracts (HO1): one for the loans of a month, a kind (insured or not), a posted rate and an amortization, and what a
> dollar first lent on it owes and pays now. A cell's position holds, for each, the dollars first lent it still carries
> (Household.HomePosition); what it owes and pays on them is those dollars times the contract's, so a loan joining a pool changes no
> other's payment, rate or last month.
> 
> WHY: a kind's loans were one balance, one average rate and one payment sum, then five-year vintages of them (REV-HO1 1). Either pools
> loans of two rates and two remaining lives, and the months an average balance takes at an average rate to be repaid by a summed payment
> are no contract's: a renewal moved what each owed (a balance 0.6% off after a term, a loan repaid thirteen months early). The loans of
> one month, rate and amortization ARE one obligation; nothing else is merged (the brief's item 12). Each is a level payment over the
> months it has left, meets the day's rate every TERM_MONTHS (its payment struck again over what is left), and is repaid by its last
> payment: whole, and not before.
> 
> A month not paid does not change a contract (it is owed beside it: HomePosition.latePrincipal), so one row says where every cell's loans
> of it stand: there are at most AMORTIZATION_MONTHS of them to a kind, however many homes or cells there are.

**Uses:** [HomeLoan](HomeLoan.md) (4)

**Used by (5):** [DataSave](DataSave.md), [HomeMarket](HomeMarket.md), [HomeMarketCheck](HomeMarketCheck.md), [Household](Household.md), [HouseholdBalance](HouseholdBalance.md)

## Fields (state)

| line | field | says |
|---:|---|---|
| 27 | `public int id, month, amortization` | Its place among its kind's, rising with the month it was made in; that month; and the amortization it was struck over. |
| 29 | `public int left, term` | The payments left to make, and those until the term ends and it meets the day's rate. |
| 30 | `public boolean insured` |  |
| 32 | `public double posted, rate` | The rate it was made at, and its rate in this term. |
| 34 | `public double owes, pays` | What a dollar first lent still owes, and the level payment a month on it. |
| 52 | `private final List<Contract>[] live` | Each kind's contracts still owing, in order of their ids: uninsured, insured; and the id the first of them has. |
| 53 | `private final int[] first` |  |

## Methods, in file order

| line | len | member | says |
|---:|---:|---|---|
| 23 | 132 | **type** `public final class HomeContracts` | The city's home-loan contracts (HO1): one for the loans of a month, a kind (insured or not), a posted rate and an amortization, and what a dollar first lent on it owes and pays now. |
| 25 | 24 | **type** `public static final class Contract` | One contract, what a dollar first lent on it stands at (Gson-friendly: public fields). |
| 37 | 1 | `double interest()` _(in HomeContracts.Contract)_ | The interest in the month's payment on a dollar first lent. |
| 39 | 1 | `double principal()` _(in HomeContracts.Contract)_ | ...and the principal in it: the rest, and all that is owed in the last. |
| 40 | 6 | `Contract copy()` _(in HomeContracts.Contract)_ |  |
| 47 | 1 | `private void lastIsWhole()` _(in HomeContracts.Contract)_ | The last payment is what is owed and its month's interest. |
| 55 | 1 | `private static int kind(boolean insured)` |  |
| 58 | 1 | `public int next(boolean insured)` | The id a new contract of the kind would take: every live one's is below it. |
| 61 | 1 | `public int first(boolean insured)` | The first id of the kind that may still owe: what a position holds below it is repaid. |
| 64 | 5 | `public Contract get(boolean insured, int id)` | The contract of the kind with an id, null once repaid (or for no contract). |
| 71 | 1 | `public List<Contract> of(boolean insured)` | The contracts of the kind still owing, oldest first. |
| 77 | 17 | `public int open(int month, boolean insured, double posted, int amortization)` | The contract of the loans made in a month at a posted rate over an amortization, made if it is the first of them: a month's closings of a kind are one. |
| 99 | 20 | `public void advance(ToDoubleFunction<Boolean> rateToday)` | A month's payments are made on every contract: each owes its principal less, the last of them nothing, and one whose term has ended meets the day's rate (by kind; none keeps its own), its payment struck again over the... |
| 121 | 5 | `void free(boolean insured, int lowest)` | Frees the kind's contracts below an id that nobody owes on (all of them, when nobody carries a loan of the kind): the lowest a position carries. |
| 128 | 5 | `public List<Contract> forSave()` | Every contract still owing, for the save: the uninsured then the insured, each oldest first. |
| 138 | 16 | `public void restore(List<Contract> saved)` | Loads the contracts a save held, replacing these; null or none clears them. |

