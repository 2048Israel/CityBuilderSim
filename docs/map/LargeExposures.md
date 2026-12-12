# LargeExposures.java - 395 lines · 28 methods · 9 constants · model

`ham/citybuildersim/LargeExposures.java` - generated 2026-12-12 by CodeMap; line numbers are as of that run.

> The commercial bank's borrowers and connected groups, and the large-exposure
> limit held against them (LE1): who in an industry owes the bank what, and
> how much more of a new loan or bond each of them may take.
> 
> WHY. Basel's limit is for one counterparty or a group tied by control (BCBS,
> LEX20.1: "must not be higher than 25% of the bank's Tier 1 capital at all
> times"; LEX10.9 and LEX10.12: a group "must be treated as a single
> counterparty", control met where one "owns more than 50% of the voting
> rights"). The bank's books name an industry, not a firm, and twice an
> industry read as one borrower broke the city (Bank, NO LARGE-EXPOSURE LIMIT:
> 99% of business credit sent abroad, the bank failing 101 times), because an
> industry is many firms - the premise BusinessDebtManager's partial defaults
> are built on. CBK3 found no firm-size measure in the model, and none may be
> read from tickets or building counts (a construction order holds many
> buildings, and one firm may hold many plants). So the measure is the real
> economy's.
> 
> THE PREMISE FOR WHAT AN INDUSTRY OWES. Each industry's debt to the bank is
> owed by its firms as their sizes are measured: its four largest by the
> Census's share of the four largest (CR4, the 2017 Economic Census,
> EC1700SIZECONCEN, public domain), split among the four by Zipf's law (Axtell,
> "Zipf distribution of U.S. firm sizes", Science 293, 2001: the k-th firm
> 1/k of the first), and the rest of the industry's firms, none larger than a
> fifth firm on the same law. A firm's credit demand is its size's share of
> its industry's; what it owes is its own history (held()), which starts at
> that share - the existing aggregate debt is allocated by size - and moves
> only when the limit refuses one firm its part and the others take theirs.
> Renewal, refinancing and a partial default (pro rata in the model) leave
> every firm's share of its industry's book where it was.
> 
> CONNECTED GROUPS. Where the largest firms of two linked industries are one
> company by control, their exposures are added (LINKS, each with its source).
> 
> WHAT COUNTS. The bank's loans, interim loans and uninsured mortgages to an
> industry, and the bonds of it the bank holds at cost (Game.bankExposureOf()).
> Insured mortgages are the treasury's guarantee, an exposure substituted to
> the guarantor (LEX30.14), and the city's paper and the central bank are
> exempt (LEX30.31); none of them is in an industry's exposure. There are no
> undrawn commitments in the model (a project borrows its whole cost when it
> is ordered), so nothing off the balance sheet is converted (LEX30.6).
> 
> THE LIMIT is BankRules.Dial.LARGE_EXPOSURE, a share of Tier 1 capital: the
> bank's equity with the city's preferred, its only additional Tier 1
> (LEX20.2, CAP10.2). Off by default - the rule the model had (Bank, NO
> LARGE-EXPOSURE LIMIT, AND THAT IS DECIDED) - with Basel's 25% its reference.

**Uses:** [Sectors](Sectors.md) (35)

**Used by (4):** [Bank](Bank.md), [BondMarket](BondMarket.md), [BusinessDebtManager](BusinessDebtManager.md), [LargeExposureCheck](LargeExposureCheck.md)

## Sections

| line | section |
|---:|---|
| 154 | · the ledger |
| 370 | · the save |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 60 | `LargeExposures.BASEL_LIMIT` | `.25` | Basel's large-exposure limit, the dial's reference (LEX20.1): 25% of Tier 1 capital in one counterparty or connected group. |
| 63 | `LargeExposures.LARGE_SHARE` | `.10` | An exposure is a large one at 10% of Tier 1 capital or more (LEX10.8). |
| 66 | `LargeExposures.TOP_FOUR` | `{ 12 / 25.0, 6 / 25.0, 4 / 25.0, 3 / 25.0 }` | The four largest firms' parts of their industry's CR4, by Zipf's law within them: 1, 1/2, 1/3 and 1/4 over their sum, 25/12. |
| 69 | `LargeExposures.FIFTH` | `12 / 125.0` | The rest's largest firm, the fifth on the same law: (1/5) / (25/12) of the CR4, never more than the rest. |
| 72 | `LargeExposures.BORROWERS` | `5` | How many borrowers an industry has in the ledger: its four largest firms, then the rest of its firms. |
| 75 | `LargeExposures.REST` | `4` | The slot the ledger keeps an industry's other firms in, after the four largest. |
| 93 | `LargeExposures.CENSUS` | `"Census 2017 EC1700SIZECONCEN, NAICS "` |  |
| 96 | `LargeExposures.INDUSTRIES` | `industries(new Industry(Sectors.RETAIL,.150, CENSUS + "44-45"), new Industry(...` | Every industry the bank lends to, by its Census CR4 (agriculture and logging, outside the Economic Census, by their own measures). |
| 129 | `LargeExposures.LINKS` | `List.of(new Link("Cleveland-Cliffs", Sectors.MINING, 1, Sectors.HEAVY_INDUSTR...` | The connected groups: the largest firms of linked industries that one company controls. |

## Fields (state)

| line | field | says |
|---:|---|---|
| 157 | `private final Map<String, double[]> held` | Each industry's book by borrower: the four largest firms' and the rest's shares of what the industry owes the bank. |
| 158 | `private final DoubleSupplier tierOne, limit` |  |
| 159 | `private final BooleanSupplier lends` |  |
| 160 | `private ToDoubleFunction<String> exposure` |  |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 57 | 339 | **type** `public final class LargeExposures` | The commercial bank's borrowers and connected groups, and the large-exposure limit held against them (LE1): who in an industry owes the bank what, and how much more of a new loan or bond each of them may take. |
| 78 | 1 | **type** `public record Industry(String sector, double cr4, String source)` | An industry's measured concentration: the share of its sales its four largest firms make, and where that is from. |
| 81 | 1 | **type** `public record Link(String group, String sectorA, int rankA, String sectorB, int rankB, String source)` | Two firms one company controls: an industry and its firm's rank (1 the largest), twice, and the source. |
| 84 | 5 | **type** `public record Borrower(String sector, int rank)` | One borrower: an industry and a rank, 1 to 4 for its four largest firms, 0 for the rest of its firms. |
| 85 | 3 | `public String name()` _(in LargeExposures.Borrower)_ |  |
| 91 | 1 | **type** `public record Holding(String name, double owed, double ofTierOne)` | A borrower or its group, what it owes the bank and that as a share of Tier 1 capital (largest()). |
| 143 | 4 | `private static Link food(int rank)` | Food manufacturing's #k: one company's mills (Industry) and plants (Food Processing), both NAICS 311. |
| 148 | 5 | `private static Map<String, Industry> industries(Industry...all)` |  |

### the ledger (lines 154-369)

| line | len | member | says |
|---:|---:|---|---|
| 163 | 3 | `public LargeExposures(DoubleSupplier tierOne, DoubleSupplier limit)` | The bank's Tier 1 capital and its limit's share of it, read when asked; the exposures are wired by Game (setExposure()). |
| 171 | 5 | `public LargeExposures(DoubleSupplier tierOne, DoubleSupplier limit, BooleanSupplier lends)` | ...and whether the bank lends at all (REV-LE1): with no branches, business credit comes from outside lenders and the capital rule exempts it (Bank.lendingGrowthLimit() is infinite), so the limit does too. |
| 178 | 1 | `public void setExposure(ToDoubleFunction<String> exposure)` | What the bank is owed by an industry's firms across loans and the bonds it holds (Game.bankExposureOf()). |
| 181 | 1 | `public boolean wired()` | Whether the ledger can read the bank's book: a bank no game has wired lends without the limit. |
| 184 | 8 | `public static double[] demandShares(String sector)` | Each borrower's share of its industry's credit demand: its size (the premise above). |
| 194 | 4 | `public static double restLargest(String sector)` | The rest's largest firm's share of its industry's demand: Zipf's fifth, at most the rest itself; nothing for an industry without a measured four. |
| 200 | 4 | `public double[] held(String sector)` | Each borrower's share of what its industry owes the bank now. |
| 206 | 1 | `public double limitShare()` | The limit as a share of Tier 1 capital; nothing when the dial is off. |
| 209 | 1 | `public double limitAmount()` | The limit in money: its share of Tier 1 capital, nothing for a bank with none. |
| 212 | 1 | `public double tierOne()` | Tier 1 capital as the limit reads it. |
| 215 | 3 | `public double exposure(String sector)` | What the bank is owed by an industry's firms, across its instruments. |
| 220 | 3 | `public double owed(Borrower b)` | What one borrower owes the bank: its share of its industry's book. |
| 225 | 6 | `public static Link groupOf(Borrower b)` | The group a borrower belongs to, or null for a firm no other industry's firm is tied to. |
| 233 | 5 | `public double groupOwed(Borrower b)` | What a borrower's connected group owes the bank: its own debt and its partner's (LEX10.9). |
| 245 | 11 | `double[] headroom(String sector)` | What more each borrower of this industry may take before it or its group reaches the limit: for the four largest, the limit less what their groups owe; for the rest, as much as keeps its largest firm under the limit. |
| 258 | 3 | `public boolean applies(String sector)` | Whether the limit is on, the bank lends (it has branches), and this is an industry with borrowers in the ledger. |
| 270 | 7 | `public double grant(String sector, double asked)` | THE GATE: how much of a new loan or bond of this industry the bank may take - each borrower its demand's part of it, the four largest no more than their headroom, the rest no more than keeps its largest firm under the... |
| 287 | 7 | `public double room(String sector)` | The most a door may lend this industry whole: what its borrowers with headroom can take together, each up to its headroom, as book()'s water-filling splits it. |
| 304 | 10 | `public void book(String sector, double amount)` | BOOKS what the bank has just lent this industry or bought of its bonds: the amount split as grant() split it (each borrower its demand's part up to its headroom), so each borrower's share of the industry's book moves ... |
| 316 | 30 | `private double[] split(String sector, double amount, double[] d)` | The water-filling split: the T at which each borrower takes min(demand x T, headroom), the parts summing to the amount. |
| 347 | 3 | `private static double breakpoint(double[] h, double[] d, int i)` |  |
| 352 | 17 | `public List<Holding> largest(int n)` | The largest borrowers and groups the bank is exposed to, most first, each with its share of Tier 1 capital: a later screen's figure. |

### the save (lines 370-395)

| line | len | member | says |
|---:|---:|---|---|
| 373 | 5 | `public Map<String, double[]> toSave()` | Each industry's borrowers' shares, for DataSave: what a month's end cannot give back once the limit has moved them. |
| 380 | 12 | `public void restore(Map<String, double[]> saved)` | Back from a save; a missing or malformed industry starts at its size shares, the premise. |
| 394 | 1 | `public void reset()` | A new city: every industry back at its size shares. |

