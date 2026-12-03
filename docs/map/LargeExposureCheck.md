# LargeExposureCheck.java - 580 lines · 23 methods · 18 constants · harnesses

`ham/citybuildersim/LargeExposureCheck.java` - generated 2026-12-03 by CodeMap; line numbers are as of that run.

> The bank's large-exposure limit (LE1): its borrowers, its connected groups and the gate before every door.
> WHY: the bank's books name an industry, not a firm, and twice an industry read as one borrower broke the
> city (Bank, NO LARGE-EXPOSURE LIMIT). LargeExposures splits what each industry owes among its firms by the
> Census's concentration and holds the limit against the largest of them and their groups. What this has to prove:
> 
>   1. The premise: each industry's sizes are a split of one, its four largest fall in order, its other firms
>      are none larger than a fifth; every industry of the city is in the table; every link ties ranks 1-4 of
>      industries in it; a fresh ledger holds the size shares.
>   2. Off by default, as main was: the dial reads Off, and with the limit at 0 nothing is cut or moved.
>   3. Repeated tickets to one borrower add up: the largest firm of an industry never owes more than the limit,
>      reaches it to the cent, and past it a ticket is cut but not refused (the other firms take their parts).
>   4. Linked firms are one counterparty: the two largest firms of a linked pair never owe together more than
>      the limit, and two firms nothing links are not added.
>   5. Every instrument counts, the sovereign does not: Game.bankExposureOf() is the uninsured loans and the
>      bonds at cost; an insured mortgage and the city's paper are not in it.
>   6. The gate refuses before anybody spends: the project, the shortfall loan and the interim loan are cut or
>      refused, with the reason kept, and pass with the dial back at 0.
>   7. Saved: the dial and every borrower's share come back; a save without the key reads the size shares.
>   8. The money identity: a city played with the limit binding keeps its money, and the limit refuses.
> and, for the notes (no assertion), the largest borrower and group a city played 120 months with the dial off reached.

**Uses:** [LargeExposures](LargeExposures.md) (93), [BankRules](BankRules.md) (22), [Sectors](Sectors.md) (20), [Game](Game.md) (17), [BankRulesCheck](BankRulesCheck.md) (10), [Bank](Bank.md) (8), [BusinessDebtManager](BusinessDebtManager.md) (8), [GameFiles](GameFiles.md) (6), [MoneyAudit](MoneyAudit.md) (3), [Mortgage](Mortgage.md) (1)

## Sections

| line | section |
|---:|---|
| 105 | · 1 |
| 151 | · 2 |
| 180 | · 3 |
| 217 | · 4 |
| 279 | · the played towns |
| 315 | · 5 |
| 362 | · 6 |
| 434 | · 7 |
| 493 | · 8 |
| 532 | · the figure |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 38 | `LargeExposureCheck.out` | `System.out` |  |
| 47 | `LargeExposureCheck.TOL` | `.005` | Dollar figures agree to the cent when they differ by no more than this. |
| 49 | `LargeExposureCheck.EPS` | `1e-12` | Shares and fractions agree when they differ by no more than this. |
| 51 | `LargeExposureCheck.T1` | `1_000_000` | The bank's Tier 1 capital in a bare ledger, in dollars. |
| 53 | `LargeExposureCheck.TICKET_SHARE` | `.05` | A ticket, as a share of Tier 1 capital, in the bare ledgers' loops. |
| 55 | `LargeExposureCheck.SMALL_TICKET_SHARE` | `.01` | A smaller ticket, for the copper chain's fine steps. |
| 57 | `LargeExposureCheck.MINING_FIRST` | `.8` | The share of the limit the mining firm owes before the refiner is lent. |
| 59 | `LargeExposureCheck.FAR_UNDER` | `.5` | What counts as a firm far under the limit: no more than this share of it. |
| 61 | `LargeExposureCheck.MAX_TICKETS` | `2_000` | The most tickets any loop lends before it calls the ledger stuck. |
| 63 | `LargeExposureCheck.PAST_THE_LIMIT` | `8` | The tickets lent after the largest firm is at its limit. |
| 65 | `LargeExposureCheck.TOWN_MONTHS` | `12` | The months a town is played before its books are read. |
| 67 | `LargeExposureCheck.JUST_UNDER` | `.99` | The limit is set at this share of what the chosen industry's largest firm owes, so that firm stands over it. |
| 69 | `LargeExposureCheck.ASKED_SHARE` | `.25` | The shortfall loan asked in the gate's fixture, as a share of what the sector may borrow. |
| 71 | `LargeExposureCheck.PROJECT_SHARES` | `{.25,.125,.0625,.03125,.015625 }` | The project's size tried in the gate's fixture, as shares of what the bank would lend of one, the first that passes. |
| 73 | `LargeExposureCheck.BINDING_MONTHS` | `12` | The months a city is played with the limit binding. |
| 75 | `LargeExposureCheck.MAIN_MONTHS` | `120` | The months a city is played with the dial off, for the figure for the notes. |
| 77 | `LargeExposureCheck.WRITTEN_FACE` | `250_000` | The face of the loan the fixture writes in a played town to see it enter the book. |
| 79 | `LargeExposureCheck.MORTGAGE_SHORTFALL` | `100_000` | The face of the insured mortgage the fixture writes. |

## Fields (state)

| line | field | says |
|---:|---|---|
| 37 | `static int fails, checks` |  |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 36 | 545 | **type** `public final class LargeExposureCheck` | The bank's large-exposure limit (LE1): its borrowers, its connected groups and the gate before every door. |
| 40 | 5 | `static void check(String label, boolean ok)` |  |
| 81 | 1 | `static LargeExposures.Borrower first(String sector)` |  |
| 84 | 5 | `static LargeExposures bare(Map<String, Double> book, double limit)` | A ledger with no game: Tier 1 capital T1, the limit the given share of it, and the exposures from a map the fixture keeps. |
| 91 | 6 | `static double lend(LargeExposures le, Map<String, Double> book, String sector, double ticket)` | One ticket as a door lends it: ask the gate, tell the ledger before the book moves, then the book moves. |
| 99 | 5 | `static boolean adds(LargeExposures le, Map<String, Double> book, String sector)` | The borrowers' debts add up to what the book says the industry owes. |

### 1 (lines 105-150)

| line | len | member | says |
|---:|---:|---|---|
| 107 | 43 | `static void premise()` |  |

### 2 (lines 151-179)

| line | len | member | says |
|---:|---:|---|---|
| 153 | 26 | `static void offByDefault()` |  |

### 3 (lines 180-216)

| line | len | member | says |
|---:|---:|---|---|
| 182 | 34 | `static void repeatedTickets()` |  |

### 4 (lines 217-278)

| line | len | member | says |
|---:|---:|---|---|
| 219 | 59 | `static void linkedFirms()` |  |

### the played towns (lines 279-314)

| line | len | member | says |
|---:|---:|---|---|
| 281 | 1 | `static BusinessDebtManager credit(Game g)` |  |
| 284 | 7 | `static List<String> bySmallestFirm(Game g)` | The industries the bank is owed anything by, the one whose largest firm owes the least first. |
| 293 | 4 | `static double justUnder(Game g, String sector)` | The dial's setting under what that industry's largest firm owes, as a share of Tier 1 capital: that firm stands over the limit. |
| 299 | 9 | `static double fundable(Game g, String sector)` | The largest project of this industry the bank would lend whole at dial 0 and the order's own tests pass, or 0. |
| 309 | 5 | `static double totalRefused(Game g)` |  |

### 5 (lines 315-361)

| line | len | member | says |
|---:|---:|---|---|
| 317 | 44 | `static void everyInstrument(Game g)` |  |

### 6 (lines 362-433)

| line | len | member | says |
|---:|---:|---|---|
| 365 | 1 | **type** `record Gate(String sector, double dial, double project, double asked, boolean ok)` | What section 6 chose and found, for section 7. |
| 367 | 66 | `static Gate theGate(Game g)` |  |

### 7 (lines 434-492)

| line | len | member | says |
|---:|---:|---|---|
| 436 | 8 | `static double farthest(LargeExposures a, LargeExposures b)` |  |
| 445 | 8 | `static double offTheSizes(LargeExposures a)` |  |
| 454 | 38 | `static void saved(Game g, Gate gate) throws Exception` |  |

### 8 (lines 493-531)

| line | len | member | says |
|---:|---:|---|---|
| 496 | 6 | `static boolean moneyHolds(Game g)` | The money audits a playtest holds a month to: the pools' and the households', each to a cent or a part in ten million. |
| 503 | 28 | `static void moneyIdentity()` |  |

### the figure (lines 532-580)

| line | len | member | says |
|---:|---:|---|---|
| 534 | 27 | `static void mainFigure()` |  |
| 562 | 18 | `public static void main(String[] args) throws Exception` |  |

