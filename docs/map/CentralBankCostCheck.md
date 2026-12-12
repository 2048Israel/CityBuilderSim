# CentralBankCostCheck.java - 727 lines · 31 methods · 6 constants · harnesses

`ham/citybuildersim/CentralBankCostCheck.java` - generated 2026-12-12 by CodeMap; line numbers are as of that run.

> The central bank's paper at amortised cost (CBAC1): what it pays over face for the city's paper is its cost, carried and amortised
> into its profit by the interest method over the paper's life, and not a loss the month it buys; a discount the same, accreted.
> 
> WHY: until CBAC1 the central bank carried its paper at face, and booked what it paid over face as a loss on paper the month it
> bought (CentralBank.buyPaper(): paperGains -= price - face). On main, HoldersCheck's reopening town with the rates four points down
> and the dial at 30% bought $47.560865k of face for $48.918353k at m64, and that month's profit took the whole premium, -$1.357488k,
> of a struck loss of -$3.400547k, carried against its equity (docs/queue/CBAC1-notes.md). A real central bank carries its bonds at
> amortised cost: the Federal Reserve's "unamortized premiums" and "unamortized discounts" on securities held outright, amortised on
> an effective-interest basis over the life (IFRS 9's effective interest rate; ASC 310-20-35-18), so the premium is a yield
> adjustment, not a loss. BPM1 made the commercial bank's paper so; this is its brief's call 4, the central bank's.
> 
> WHAT THIS HAS TO PROVE
> 
>  1. The purchase: the central bank buys the city's paper over its face from the bank, and the month books nothing for it: no gain
>     or loss on paper, its own discount on the lines and on its book both fall by the premium, it carries what it paid, and the
>     month's profit is the sum of its lines with the month's step on the premium in it (on main: the premium whole, as a loss).
>  2. The interest method: each month's step on its own discount is what it carries the line at times the yield that prices its slice
>     of the line at that, less its coupon, struck apart from the model; the yield is level in every month it does not trade; the
>     step is not straight-line's; and the profit books the lines' steps.
>  3. Maturity: a two-year line bought at a premium and held to its end: the steps over its life sum to what it paid over face, it
>     carries the line at its face to the cent in the month it is paid, and that month books no gain or loss.
>  4. A sale, its dial taken down: the gain is the price less what it carried the face at, the lines' own discount on that face,
>     not the price less face.
>  5. A discount and a call: bought under face, the discount accretes into its profit; called at 100, what it had not yet earned of
>     it is earned whole, its gain against what it carried.
>  6. Every purchase path books nothing: the bank's (CentralBank.buyPaper()), the households', the world's, at issue and at auction,
>     each on a bank of its own, and on the lines (Debt.sell(), reopenForCentralBank(), addOnForCentralBank()); then the paths a
>     played city reaches with its dial past what the bank holds, each month with no sale and no call booking no gain.
>  7. Money: every month this harness plays closes the money audit, and the remittance follows the profit struck: what it struck is
>     what it remits, recovers or carries as a loss, and what it owed going into a month it paid.
>  8. Through a save: its own discount crosses to the bit, its book's and every line's, and the reloaded month is the live one's;
>     an old save (no slot for it, no key on the lines) loads carrying its paper at face, its saved figure, and buys at its cost
>     from then on.
>  9. The held pair: its own discount as its book carries it (CentralBank.getPaperDiscount()) against the lines' sum
>     (DebtManager.centralBankUnearnedDiscount()), after each writer and in every month played.
> 10. Its statements (CentralBankStatements): the income lines add to the profit struck and the sheet balances, each NOT ACCOUNTED
>     FOR under a cent, with a premium carried on the sheet's premium line and the mark struck against what it carries.
> 
> Every section causes its condition on a fixture of its own, in GameFiles.scratch (never a player's slots). `CentralBankCostCheck 4`
> runs the fixture section 4 is in (sections 1, 4, 6, 8, 9 and 10 share the premium town; 2 and 3 the two-year line).

**Uses:** [CentralBank](CentralBank.md) (33), [Game](Game.md) (21), [Debt](Debt.md) (20), [HoldersCheck](HoldersCheck.md) (17), [CentralBankStatements](CentralBankStatements.md) (14), [DebtManager](DebtManager.md) (7), [LongTermBond](LongTermBond.md) (7), [HoldingsRules](HoldingsRules.md) (6), [BondPremiumCheck](BondPremiumCheck.md) (4), [BuildingManager](BuildingManager.md) (3), [MoneyAudit](MoneyAudit.md) (2), [SectorStatements](SectorStatements.md) (2), [ShortSellingCheck](ShortSellingCheck.md) (1), [Sectors](Sectors.md) (1), [GameFiles](GameFiles.md) (1), [Founding](Founding.md) (1)

**Used by (1):** [CentralBankPaceCheck](CentralBankPaceCheck.md)

## Sections

| line | section |
|---:|---|
| 109 | · the months played, held |
| 220 | 6. EVERY PURCHASE PATH, ON A BANK OF ITS OWN AND ON THE LINES |
| 273 | 1, 4, 6, 8, 9, 10. THE PREMIUM TOWN |
| 339 | · 10. its statements |
| 361 | · 8. through a save, and an old save |
| 496 | · 4. a sale |
| 526 | · 6 (continued). the paths a played city reaches |
| 554 | 2, 3. THE INTEREST METHOD, TO MATURITY |
| 665 | 5. A DISCOUNT, AND A CALL |
| 715 | 7, 9. EVERY MONTH |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 101 | `CentralBankCostCheck.CB` | `Debt.Holder.CENTRAL_BANK` |  |
| 104 | `CentralBankCostCheck.DIAL` | `.3` | The share of the city's term paper the central bank's dial is set to, to buy: the share CallCheck's section 5 and the probe used. |
| 107 | `CentralBankCostCheck.YIELD_LEVEL` | `BondPremiumCheck.YIELD_LEVEL` | How level the interest method's yield must stay in a month the central bank does not trade the line: BondPremiumCheck's. |
| 384 | `CentralBankCostCheck.LINES_AT` | `13 + CentralBank.REVENUE_MONTHS + 14` | Where the central bank's line count stands in its saved array: thirteen slots, the year of revenue and fourteen more (CentralBank.toSaveArray()). |
| 387 | `CentralBankCostCheck.CBAC1_LINES` | `1, CBAC1_SHEETS = 1` | The line CBAC1 added to CentralBank.Line, the enum's last (PAPER_ACCRETED), and the sheet, the last of CentralBank.Sheet (PAPER_PREMIUM). |
| 529 | `CentralBankCostCheck.PATH_MONTHS` | `24` | How many months section 6's played city plays with its dial past what the bank holds. |

## Fields (state)

| line | field | says |
|---:|---|---|
| 56 | `static int fails` |  |
| 57 | `static PrintStream out` |  |
| 58 | `static PrintStream quiet` |  |
| 112 | `static int monthsPlayed, auditBroken, pairBroken, remitBroken` | The months this harness played, and how many broke the audit, the held pair or the remittance (sections 7 and 9). |
| 113 | `static double worstPair` |  |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 54 | 674 | **type** `public class CentralBankCostCheck` | The central bank's paper at amortised cost (CBAC1): what it pays over face for the city's paper is its cost, carried and amortised into its profit by the interest method over the paper's life, and not a loss the month... |
| 60 | 4 | `static void assertTrue(String label, boolean ok)` |  |
| 65 | 4 | `static void report(String label, boolean ok, String detail)` |  |
| 71 | 4 | `static boolean fixture(String label, boolean ok)` | A fixture's assertion that says whether it held, so a section stops on a fixture that failed (counted) instead of reading past it. |
| 76 | 9 | `static void close(String label, double actual, double expected, double tol)` |  |
| 86 | 3 | `static void closeRel(String label, double actual, double expected, double rel)` |  |
| 90 | 4 | `static void quietly(Runnable r)` |  |
| 95 | 5 | `static boolean wanted(String[] args, int...sections)` |  |

### the months played, held (lines 109-219)

| line | len | member | says |
|---:|---:|---|---|
| 115 | 5 | `static void play(Game g)` |  |
| 121 | 24 | `static void held(Game g, double dueIn)` |  |
| 147 | 3 | `static double pairGap(Game g)` | Its own discount as its book carries it, less the lines' sum. |
| 152 | 4 | `static double pairTolerance(Game g)` | The rounding of a sum over every line: BK1's tolerance, on its book. |
| 157 | 7 | `static void pair(String when, Game g)` |  |
| 166 | 12 | **type** `record Position(double face, double own, double carrying, double yield, double share)` | The central bank's position on one line: its face, its own discount, what it carries the line at, and the yield that carries it. |
| 167 | 7 | `static Position of(Debt line)` _(in CentralBankCostCheck.Position)_ |  |
| 176 | 1 | `double step(Debt line)` _(in CentralBankCostCheck.Position)_ | The interest method's month, struck apart from Debt.holderStep() (the treasury's own solver): what it carries at its yield, less its coupon. |
| 180 | 5 | `static Map<Debt, Double> owns(DebtManager dm)` | Every line the central bank holds, its own discount on it: read at the month's probe, before the step, and after the month. |
| 187 | 5 | `static double stepsTaken(Map<Debt, Double> atProbe)` | The month's step on every line, read off them: the own at the probe less the own after the month (a line gone has nothing left). |
| 193 | 26 | `public static void main(String[] args) throws Exception` |  |

### 6. EVERY PURCHASE PATH, ON A BANK OF ITS OWN AND ON THE LINES (lines 220-272)

| line | len | member | says |
|---:|---:|---|---|
| 225 | 1 | **type** `interface Purchase` | One of the central bank's purchases: what it pays for this much face. |
| 225 | 1 | `double buy(CentralBank cb, double price, double face)` _(in CentralBankCostCheck.Purchase)_ |  |
| 227 | 45 | `static void thePathsAlone()` |  |

### 1, 4, 6, 8, 9, 10. THE PREMIUM TOWN (lines 273-338)

| line | len | member | says |
|---:|---:|---|---|
| 277 | 10 | `static void thePremiumTown() throws Exception` |  |
| 288 | 50 | `static boolean thePurchase(Game city)` |  |

### 10. its statements (lines 339-360)

| line | len | member | says |
|---:|---:|---|---|
| 341 | 19 | `static void theStatements(Game city)` |  |

### 8. through a save, and an old save (lines 361-495)

| line | len | member | says |
|---:|---:|---|---|
| 363 | 12 | `static Game reload(Game city, int slot)` |  |
| 376 | 6 | `static double[] lineOwns(Game g)` |  |
| 395 | 25 | `static int beforeCbac1(com.google.gson.JsonObject json)` | A save as main 0.9.256 wrote it, before CBAC1, made from one of this build's (CentralBankPaceCheck borrows it): the central bank's array without its last slot (its book's own discount), its line blocks a line short (P... |
| 421 | 74 | `static void throughASave(Game city) throws Exception` |  |

### 4. a sale (lines 496-525)

| line | len | member | says |
|---:|---:|---|---|
| 498 | 27 | `static void theSale(Game city)` |  |

### 6 (continued). the paths a played city reaches (lines 526-553)

| line | len | member | says |
|---:|---:|---|---|
| 531 | 22 | `static void thePlayedPaths(Game city)` |  |

### 2, 3. THE INTEREST METHOD, TO MATURITY (lines 554-664)

| line | len | member | says |
|---:|---:|---|---|
| 558 | 106 | `static void toMaturity() throws Exception` |  |

### 5. A DISCOUNT, AND A CALL (lines 665-714)

| line | len | member | says |
|---:|---:|---|---|
| 669 | 45 | `static void theDiscountAndTheCall() throws Exception` |  |

### 7, 9. EVERY MONTH (lines 715-727)

| line | len | member | says |
|---:|---:|---|---|
| 719 | 8 | `static void everyMonth()` |  |

