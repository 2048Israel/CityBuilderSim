# LuxuryRetail.java - 600 lines · 25 methods · 6 constants · sectors

`ham/citybuildersim/sectors/LuxuryRetail.java` - generated 2026-12-19 by CodeMap; line numbers are as of that run.

> The luxury shops. THE FOURTEENTH SECTOR (2026-09-17, Jerus's call).
> 
> Jerus: "lets add restuarants as well as luxury stores, these two will absorb
> some spending as well." And, on how they should price: "supply v demand,
> thats the most important thing."
> 
> =========================================================================
> WHY THIS EXISTS, WHICH IS A MEASUREMENT AND NOT A THEME
> =========================================================================
> 
> Until today a household in this game could buy exactly four things: food, a
> home, a car, and the city's fees. Food is capped by APPETITE - Consumption
> scales every basket by the lesser of what a household can afford and what it
> can eat - and a home is one home. So a city whose ordinary unskilled couple
> earns two hundred and sixty times what subsistence costs had nowhere to put
> the other ninety-four per cent of its money.
> 
> It saved it. Household net worth reached FIVE THOUSAND MONTHS of the city's
> entire output and was still climbing at the end of every run. Three separate
> attempts to fix that inside the consumption function - paying the foreign
> coupon home, letting investment income into the plan, a wealth term in the
> plan itself - moved it and did not stop it, because a drain cannot empty a
> sealed pipe. The pipe is sealed here.
> 
> =========================================================================
> THE SCARCE THING IS THE SHOP, NOT THE WATCH
> =========================================================================
> 
> The world has no shortage of watches: LUXURIES is importable at a world
> price and the city can have as many as it will pay for. What a city can be
> short of is somewhere to buy one - a counter, a Tuesday, somebody to serve
> you - and that is a thing a PLAYER BUILDS.
> 
> So the margin is what gets struck, on the same rule GoodsMarket.strike()
> uses and the second-hand car market before it: a floor, a ceiling, and a
> position between them off demand against supply. Which closes the loop
> Jerus asked for:
> 
>     crowded shops -> the margin widens -> luxury retail is worth building
>       -> the investor builds boutiques -> coverage rises -> the margin falls
> 
> A city that will not build shops cannot spend its money, and will see
> exactly why on the sector's own screen. That is the mechanic; the absorption
> is what it is for.
> 
> =========================================================================
> AND IT IS AN IMPORT, DELIBERATELY
> =========================================================================
> 
> The money LEAVES rather than circulating. A rich city finally runs a
> current-account deficit instead of the three-century surplus that four
> addenda of `why-there-is-no-inflation.md` could not shift - and the hoard
> falls rather than going round again. If a domestic maker ever appears, that
> is import substitution, and it is something a player should have to earn.

**Uses:** [Good](Good.md) (12), [BusinessInvestment](BusinessInvestment.md) (12), [BuildingsTemplate](BuildingsTemplate.md) (3), [Markets](Markets.md) (2), [Trade](Trade.md) (2), [Game](Game.md) (2), [SectorStatements](SectorStatements.md) (2), [Formats](Formats.md) (2), [Sector](Sector.md) (1), [GoodsMarket](GoodsMarket.md) (1), [BuildingType](BuildingType.md) (1), [Retail](Retail.md) (1), [NewUnit](NewUnit.md) (1)

**Used by (6):** [EconomyManager](EconomyManager.md), [Game](Game.md), [LuxuryCounter](LuxuryCounter.md), [LuxuryRetailCheck](LuxuryRetailCheck.md), [SectorScreen](SectorScreen.md), [Sectors](Sectors.md)

## Sections

| line | section |
|---:|---|
| 75 | THE MARGIN, AND WHY IT IS A MULTIPLE RATHER THAN AN AMOUNT |
| 119 | WHAT A POST SELLS (LX1, 2026-11-17) |
| 158 | WHAT A PIECE COSTS THE SHOP - AND THE SWING THAT READING THE WRONG |
| 226 | THE SALE |
| 409 | PLANNING - the queue at a door that is not there |
| 527 | THE SCREEN |
| 569 | SAVE, RESET (0.7.43) |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 93 | `LuxuryRetail.MARGIN_FLOOR` | `1.25` | What a shop charges over what the piece cost it when nobody would buy at its price: the mark-up at a position of nothing, and the lowest the margin can strike (0.7.19: the position is the buyers AT THE PRICE CHARGED -... |
| 108 | `LuxuryRetail.MARGIN_CEILING` | `2.5` | The upper price multiple, settling near 1.89 times landed cost at the planner's TARGET_HEADROOM, against Census ARTS 2022 specialty stores' 1.92 (48% gross margin; LQ2, docs/studies/luxury-budget.md section 4). |
| 117 | `LuxuryRetail.MARGIN_SPEED` | `1.0 / 6` | The share of the way, in logs, a shop's charged margin moves toward the fixed point its buyers strike in a month: a sixth (0.7.43; spec-inflation.md 2.7). |
| 147 | `LuxuryRetail.LABOUR_SHARE` | `.417` | BEA's compensation of employees over value added for other retail (4A0), the mean of 2023-2025 (LS1's bea-compensation-share.csv): what a luxury shop's payroll is of its margin less power, water and upkeep, the share ... |
| 150 | `LuxuryRetail.LABOUR_SHARE_FACTOR` | `2` | ...and how far either way of it a shop's payroll over its value added may read and still be on BEA's mark: a factor of two, what a piece's landed cost over the mean wage alone moves through one run (1.6 to 3.4 mean mo... |
| 297 | `LuxuryRetail.MARGIN_STEPS` | `60` | Bisection steps for the margin's fixed point: the floor-to-ceiling span / 2^60 is far below a cent's grain on any landed cost. |

## Fields (state)

| line | field | says |
|---:|---|---|
| 153 | `private double sellPrice` | What one shop's counter is worth a month, before anybody has told it anything. |
| 156 | `private double chargedMargin` | The margin the shops charge, carried month to month (0.7.43); NaN until the first strike, and on a save from before, which opens at the target. |
| 206 | `private double rMargin` | The month's reading, for the screen and the harness. |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 73 | 528 | **type** `public class LuxuryRetail extends Sector` | The luxury shops. |

### THE MARGIN, AND WHY IT IS A MULTIPLE RATHER THAN AN AMOUNT (lines 75-118)

### WHAT A POST SELLS (LX1, 2026-11-17) (lines 119-157)

### WHAT A PIECE COSTS THE SHOP - AND THE SWING THAT READING THE WRONG (lines 158-225)

| line | len | member | says |
|---:|---:|---|---|
| 199 | 5 | `public static double landedCost(GoodsMarket wholesale)` | What one piece costs the shop to bring in: the local price when the city has luxuries on offer, the import price when it has none. |
| 208 | 17 | `public LuxuryRetail()` |  |

### THE SALE (lines 226-408)

| line | len | member | says |
|---:|---:|---|---|
| 231 | 4 | `public long coverage()` | People the shops can serve a month, off their buildings. |
| 243 | 4 | `public long coverageOnSite()` | ...and the people the shops on site will serve once they open (BA1, 2026-11-02): plan() counted the counters standing only while a sector could have one order on site; with no cap on orders it would order the same que... |
| 249 | 1 | `public double getMargin()` | The margin charged this month: a sixth of the way from last month's to the fixed point, in logs (0.7.43). |
| 251 | 1 | `public double getTargetMargin()` | The fixed point the buyers struck this month (strikeMargin()), which the charged margin chases. |
| 252 | 1 | `public double getWanted()` |  |
| 253 | 1 | `public double getServed()` |  |
| 254 | 1 | `public double getCoverage()` |  |
| 255 | 1 | `public double getLanded()` |  |
| 256 | 1 | `public double getSellPrice()` |  |
| 306 | 42 | `public double strikeMargin(Markets markets, java.util.function.DoubleUnaryOperator buyersAt)` | Strikes the margin against the buyers at the price it charges and returns what a piece will cost this month. |
| 350 | 5 | `private static double excess(java.util.function.DoubleUnaryOperator buyersAt, double landed, long cover, double margin)` | The rule's gap at a margin: the margin less what the buyers at its price would strike. |
| 366 | 18 | `public double serve(Markets markets, double pieces)` | ...and sells what the counter and the shelf can actually get through. |
| 386 | 1 | `public double onShelf()` | What the shops hold, in pieces. |
| 404 | 4 | `protected double recentUse(Good g)` | What to restock against, the month-one fallback included. |

### PLANNING - the queue at a door that is not there (lines 409-526)

| line | len | member | says |
|---:|---:|---|---|
| 437 | 58 | `public BusinessInvestment.Decision plan(BusinessInvestment plans, Game game)` | Builds against the customers who came AT ITS PRICE, not against a sales record (0.7.19: the buyers at the margin it struck - see strikeMargin() - where it read the queue at the floor price until then). |
| 514 | 12 | `protected double openingProfit(NewUnit u, BusinessInvestment plans, BusinessInvestment.OpeningOrder order)` | What one more counter would earn a month. |

### THE SCREEN (lines 527-568)

| line | len | member | says |
|---:|---:|---|---|
| 533 | 1 | `public ham.citybuildersim.SectorStatements.Format statementFormat()` | Its formal statements' format (0.7.74, spec-sector-statements 4.6): a merchant, whose middle line is its gross margin. |
| 536 | 1 | `public boolean hasPlantBlock()` |  |
| 539 | 30 | `public List<Line> ownLines(Game game)` |  |

### SAVE, RESET (0.7.43) (lines 569-600)

| line | len | member | says |
|---:|---:|---|---|
| 575 | 4 | `protected void saveExtras(java.util.Map<String, Double> extras)` | The charged margin, which next month's strike moves from; not written while it is NaN (a fresh sector), since a save carries no NaN. |
| 582 | 6 | `protected void restoreExtras(java.util.Map<String, Double> extras)` | A save from before 0.7.43 has none, and the first strike opens at its fixed point. |
| 590 | 4 | `protected void resetExtras()` |  |
| 596 | 4 | `protected void redenominateExtras(double scale)` |  |

