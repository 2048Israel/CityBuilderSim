# LargeExposureCheck.java - 751 lines · 25 methods · 26 constants · harnesses

`ham/citybuildersim/LargeExposureCheck.java` - generated 2026-12-11 by CodeMap; line numbers are as of that run.

> The bank's large-exposure limit (LE1): its borrowers, its connected groups and the gate before every door.
> WHY: the bank's books name an industry, not a firm, and twice an industry read as one borrower broke the
> city (Bank, NO LARGE-EXPOSURE LIMIT). LargeExposures splits what each industry owes among its firms by the
> Census's concentration and holds the limit against the largest of them and their groups. What this has to prove:
> 
>   1. The premise: each industry's sizes are a split of one, its four largest fall in order, its other firms
>      are none larger than a fifth; every industry of the city is in the table; every link ties ranks 1-4 of
>      industries in it, no firm in two; two industries that read one Census table are the same four firms,
>      linked rank by rank (REV-LE1); a fresh ledger holds the size shares.
>   2. Off by default, as main was: the dial reads Off, and with the limit at 0 nothing is cut or moved; a bank
>      with no branches lends nothing, and the limit does not apply to it (REV-LE1).
>   3. Repeated tickets to one borrower add up: the largest firm of an industry never owes more than the limit,
>      reaches it to the cent, and past it a ticket is cut but not refused (the other firms take their parts).
>   4. Linked firms are one counterparty: the two largest firms of a linked pair never owe together more than
>      the limit, and two firms nothing links are not added.
>   5. Every instrument counts, the sovereign does not: Game.bankExposureOf() is the uninsured loans and the
>      bonds at cost; an insured mortgage and the city's paper are not in it.
>   6. The gate refuses before anybody spends: the project, the shortfall loan and the interim loan are cut or
>      refused, with the reason kept, and pass with the dial back at 0. One firm at its limit leaves the industry
>      its other firms' room: a project or interim loan within it is lent, none of it to that firm; past it the
>      project is refused for the limit and counted once, however often asked (REV-LE1).
>   7. Saved: the dial and every borrower's share come back; a save without the key reads the size shares.
>   8. The money identity: a city played with the limit binding keeps its money, and the limit refuses.
>   9. The bond desk (REV-LE1): one issuer's bonds bid in one month take together no more than its industry's
>      room, and a resting bid filled after other lending took the room buys only what is left.
> and, for the notes (no assertion), the largest borrower and group a city played 120 months with the dial off reached.

**Uses:** [LargeExposures](LargeExposures.md) (120), [Sectors](Sectors.md) (26), [BankRules](BankRules.md) (25), [Game](Game.md) (17), [Bank](Bank.md) (10), [BankRulesCheck](BankRulesCheck.md) (10), [BusinessDebtManager](BusinessDebtManager.md) (9), [BondMarket](BondMarket.md) (8), [CorporateBond](CorporateBond.md) (7), [GameFiles](GameFiles.md) (6), [MoneyAudit](MoneyAudit.md) (3), [BankCheck](BankCheck.md) (2), [OrderBook](OrderBook.md) (2), [Mortgage](Mortgage.md) (1), [BondCheck](BondCheck.md) (1)

## Sections

| line | section |
|---:|---|
| 127 | · 1 |
| 196 | · 2 |
| 238 | · 3 |
| 275 | · 4 |
| 337 | · the played towns |
| 373 | · 5 |
| 420 | · 6 |
| 544 | · 7 |
| 603 | · 8 |
| 642 | · 9 |
| 702 | · the figure |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 44 | `LargeExposureCheck.out` | `System.out` |  |
| 53 | `LargeExposureCheck.TOL` | `.005` | Dollar figures agree to the cent when they differ by no more than this. |
| 55 | `LargeExposureCheck.EPS` | `1e-12` | Shares and fractions agree when they differ by no more than this. |
| 57 | `LargeExposureCheck.T1` | `1_000_000` | The bank's Tier 1 capital in a bare ledger, in dollars. |
| 59 | `LargeExposureCheck.TICKET_SHARE` | `.05` | A ticket, as a share of Tier 1 capital, in the bare ledgers' loops. |
| 61 | `LargeExposureCheck.SMALL_TICKET_SHARE` | `.01` | A smaller ticket, for the copper chain's fine steps. |
| 63 | `LargeExposureCheck.MINING_FIRST` | `.8` | The share of the limit the mining firm owes before the refiner is lent. |
| 65 | `LargeExposureCheck.FAR_UNDER` | `.5` | What counts as a firm far under the limit: no more than this share of it. |
| 67 | `LargeExposureCheck.MAX_TICKETS` | `2_000` | The most tickets any loop lends before it calls the ledger stuck. |
| 69 | `LargeExposureCheck.PAST_THE_LIMIT` | `8` | The tickets lent after the largest firm is at its limit. |
| 71 | `LargeExposureCheck.TOWN_MONTHS` | `12` | The months a town is played before its books are read. |
| 73 | `LargeExposureCheck.JUST_UNDER` | `.99` | The limit is set at this share of what the chosen industry's largest firm owes, so that firm stands over it. |
| 75 | `LargeExposureCheck.ASKED_SHARE` | `.25` | The shortfall loan asked in the gate's fixture, as a share of what the sector may borrow. |
| 77 | `LargeExposureCheck.PROJECT_SHARES` | `{.25,.125,.0625,.03125,.015625 }` | The project's size tried in the gate's fixture, as shares of what the bank would lend of one, the first that passes. |
| 79 | `LargeExposureCheck.HALF_ROOM` | `.5` | A project within the room, in the gate's fixture: this share of the room the industry's other firms leave. |
| 81 | `LargeExposureCheck.LOWER_DIAL` | `.5` | What the gate's fixture multiplies the dial by, step by step, until the industry has less room than the project. |
| 83 | `LargeExposureCheck.MAX_LOWERINGS` | `60` | The most steps the gate's fixture lowers the dial before it calls the industry's room stuck. |
| 85 | `LargeExposureCheck.ASKED_AGAIN` | `3` | How many more times the gate's fixture asks the project door, as an order's halves, canBorrow() and its plan ask it. |
| 87 | `LargeExposureCheck.DESK_CAPITAL` | `1_000_000, DESK_BOOK = 100_000` | The bond desk's bank: its capital and its loan book, a bank over its target that buys bonds. |
| 89 | `LargeExposureCheck.DESK_DIAL` | `.002` | The bond desk's limit, as a share of Tier 1 capital: small, so one bond is many times the industry's room. |
| 91 | `LargeExposureCheck.DESK_FACE` | `1_000_000` | The face of each of the issuer's two bonds. |
| 93 | `LargeExposureCheck.ROOM_TAKEN` | `.75` | The share of the industry's room other lending takes between the bank's bid and its fill. |
| 95 | `LargeExposureCheck.BINDING_MONTHS` | `12` | The months a city is played with the limit binding. |
| 97 | `LargeExposureCheck.MAIN_MONTHS` | `120` | The months a city is played with the dial off, for the figure for the notes. |
| 99 | `LargeExposureCheck.WRITTEN_FACE` | `250_000` | The face of the loan the fixture writes in a played town to see it enter the book. |
| 101 | `LargeExposureCheck.MORTGAGE_SHORTFALL` | `100_000` | The face of the insured mortgage the fixture writes. |

## Fields (state)

| line | field | says |
|---:|---|---|
| 43 | `static int fails, checks` |  |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 42 | 710 | **type** `public final class LargeExposureCheck` | The bank's large-exposure limit (LE1): its borrowers, its connected groups and the gate before every door. |
| 46 | 5 | `static void check(String label, boolean ok)` |  |
| 103 | 1 | `static LargeExposures.Borrower first(String sector)` |  |
| 106 | 5 | `static LargeExposures bare(Map<String, Double> book, double limit)` | A ledger with no game: Tier 1 capital T1, the limit the given share of it, and the exposures from a map the fixture keeps. |
| 113 | 6 | `static double lend(LargeExposures le, Map<String, Double> book, String sector, double ticket)` | One ticket as a door lends it: ask the gate, tell the ledger before the book moves, then the book moves. |
| 121 | 5 | `static boolean adds(LargeExposures le, Map<String, Double> book, String sector)` | The borrowers' debts add up to what the book says the industry owes. |

### 1 (lines 127-195)

| line | len | member | says |
|---:|---:|---|---|
| 129 | 66 | `static void premise()` |  |

### 2 (lines 196-237)

| line | len | member | says |
|---:|---:|---|---|
| 198 | 39 | `static void offByDefault()` |  |

### 3 (lines 238-274)

| line | len | member | says |
|---:|---:|---|---|
| 240 | 34 | `static void repeatedTickets()` |  |

### 4 (lines 275-336)

| line | len | member | says |
|---:|---:|---|---|
| 277 | 59 | `static void linkedFirms()` |  |

### the played towns (lines 337-372)

| line | len | member | says |
|---:|---:|---|---|
| 339 | 1 | `static BusinessDebtManager credit(Game g)` |  |
| 342 | 7 | `static List<String> bySmallestFirm(Game g)` | The industries the bank is owed anything by, the one whose largest firm owes the least first. |
| 351 | 4 | `static double justUnder(Game g, String sector)` | The dial's setting under what that industry's largest firm owes, as a share of Tier 1 capital: that firm stands over the limit. |
| 357 | 9 | `static double fundable(Game g, String sector)` | The largest project of this industry the bank would lend whole at dial 0 and the order's own tests pass, or 0. |
| 367 | 5 | `static double totalRefused(Game g)` |  |

### 5 (lines 373-419)

| line | len | member | says |
|---:|---:|---|---|
| 375 | 44 | `static void everyInstrument(Game g)` |  |

### 6 (lines 420-543)

| line | len | member | says |
|---:|---:|---|---|
| 423 | 1 | **type** `record Gate(String sector, double dial, double project, double asked, boolean ok)` | What section 6 chose and found, for section 7. |
| 425 | 118 | `static Gate theGate(Game g)` |  |

### 7 (lines 544-602)

| line | len | member | says |
|---:|---:|---|---|
| 546 | 8 | `static double farthest(LargeExposures a, LargeExposures b)` |  |
| 555 | 8 | `static double offTheSizes(LargeExposures a)` |  |
| 564 | 38 | `static void saved(Game g, Gate gate) throws Exception` |  |

### 8 (lines 603-641)

| line | len | member | says |
|---:|---:|---|---|
| 606 | 6 | `static boolean moneyHolds(Game g)` | The money audits a playtest holds a month to: the pools' and the households', each to a cent or a part in ten million. |
| 613 | 28 | `static void moneyIdentity()` |  |

### 9 (lines 642-701)

| line | len | member | says |
|---:|---:|---|---|
| 645 | 5 | `static double bankBid(BondMarket bm, CorporateBond b, double costBefore)` | What the bank bid this month for one bond, in money: its resting bids at their prices and what it bought. |
| 651 | 50 | `static void bondDesk()` |  |

### the figure (lines 702-751)

| line | len | member | says |
|---:|---:|---|---|
| 704 | 27 | `static void mainFigure()` |  |
| 732 | 19 | `public static void main(String[] args) throws Exception` |  |

