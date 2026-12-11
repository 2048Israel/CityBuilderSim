# ManufacturingCheck.java - 903 lines · 13 methods · 17 constants · harnesses

`ham/citybuildersim/ManufacturingCheck.java` - generated 2026-12-11 by CodeMap; line numbers are as of that run.

> The ninth sector: what the city makes out of its own steel, and ships.
> 
> WHAT THIS HAS TO PROVE, and why none of it is "the city got bigger". The
> crime batch established that the long-run population of a city moves ten
> percent on perturbations of one part in a million, so no ensemble this
> harness could afford is evidence about a sector. Sixteen seeds of 333 years
> say the effect is real and enormous - 6/16 cities past forty thousand
> becoming 16/16, median 16,834 becoming 89,700 - and that measurement lives
> in claude/manufacturing.md where a number that will drift belongs. What is
> CHECKABLE is whether the thing works:
> 
>   1. the two goods are export-only, flow not stock, and clear at the floor
>   2. STEEL has a ceiling now, and it binds only when somebody here bids
>   3. the templates are the arithmetic the design claims, at every steel price,
>      and since MA3 their industry's books: its other purchases (BEA), its
>      plant at its assets a sale and its margin (the 2022 Economic Census),
>      the Machine Works at a machine shop's crew
>   4. the traps: no gated post without a licence, and the staffing floor bites
>   5. the two brakes are different - fabrication dies on the steel price,
>      the machine works on the wage bill, and each is CAUSED here
>   6. it books like everybody else, the audit holds, and it reloads - and
>      since 0.7.83 (batch O6) it buys the oil on its line, lubricants at
>      the spec's rate a tonne made
>   7. after a bleed sale, its own plant must cover running costs for the
>      recovery dial before a profitable new works is ordered (MR1)
> 
> Every fixture causes its condition. The steel test moves the steel price
> rather than waiting for a mill; the wage test moves the floor rather than
> hoping a run drifts.

**Uses:** [Good](Good.md) (81), [Game](Game.md) (15), [BusinessInvestment](BusinessInvestment.md) (14), [BuildingsTemplate](BuildingsTemplate.md) (11), [Sector](Sector.md) (11), [Manufacturing](Manufacturing.md) (11), [Sectors](Sectors.md) (10), [PriceLevel](PriceLevel.md) (9), [JobType](JobType.md) (7), [BuildingManager](BuildingManager.md) (6), [GoodsMarket](GoodsMarket.md) (5), [GameFiles](GameFiles.md) (4), [Statement](Statement.md) (3), [HeavyIndustry](HeavyIndustry.md) (2), [PopulationManager](PopulationManager.md) (2), [TempDirs](TempDirs.md) (1), [BuildingType](BuildingType.md) (1), [RecipeChange](RecipeChange.md) (1), [Founding](Founding.md) (1), [SectorBooks](SectorBooks.md) (1), [Equity](Equity.md) (1), [SectorState](SectorState.md) (1), [OldMetal](OldMetal.md) (1), [PayTier](PayTier.md) (1)

**Used by (1):** [CarCheck](CarCheck.md)

## Sections

| line | section |
|---:|---|
| 89 | · THE BOOKS IN LINE (MA3, 2026-12-07; docs/studies/manufacturing-margin.md 7.4, its prototype proto.py) |
| 143 | WHOSE COST IS IT - Sector.costShareOf(), guarded here because this is |
| 185 | · 1. two goods the city makes |
| 244 | · 2. and steel has a ceiling now |
| 266 | · 3. the templates are the design's arithmetic |
| 475 | · 4. the traps |
| 514 | · 5. the two brakes, each caused |
| 641 | · 6. the books, the audit, and a reload |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 73 | `ManufacturingCheck.SHOP` | `"Fabrication Shop"` |  |
| 74 | `ManufacturingCheck.WORKS` | `"Fabrication Works"` |  |
| 75 | `ManufacturingCheck.MACH` | `"Machine Works"` |  |
| 84 | `ManufacturingCheck.STEEL_WAS` | `1.284 * PriceLevel.FACTOR, FABRICATED_WAS = 2.21 * PriceLevel.FACTOR, MACHINE...` | The prices the three plants were costed on, written down (2026-09-13 to 0.7.119): steel landed at the US band, and the two goods made of it. |
| 87 | `ManufacturingCheck.STEEL_FALL` | `STEEL_WAS -.650 * PriceLevel.FACTOR` | Steel's fall a tonne at the import price on 0.7.120, the figure Q6b moved each good by: 1.284 to .650. |
| 95 | `ManufacturingCheck.FABRICATED_ASSETS_A_SALE` | `.4072` | Fabricated metal's (NAICS 332) gross depreciable assets at the year's end, at what they cost, over a year's shipments (the census's ASTEND over RCPTOT): a shop's or a works' build cost is this many years of its sales ... |
| 98 | `ManufacturingCheck.MACHINERY_ASSETS_A_SALE` | `.3278` | ...machinery's (333): the Machine Works'. |
| 101 | `ManufacturingCheck.FABRICATED_CASH_MARGIN` | `.204` | Fabricated metal's cash margin, 2022: shipments less materials, payroll, benefits, other operating expenses and rent, over shipments (the study's 5). |
| 104 | `ManufacturingCheck.MACHINERY_CASH_MARGIN` | `.170` | ...machinery's (333). |
| 107 | `ManufacturingCheck.MARGIN_SPREAD` | `.05` | How far a works' margin may stand from its industry's and still be its industry's: the census's own six-digit industries stand 15.6-22.8% around fabricated metal's 20.4% and 11.9-17.0% around machinery's 17.0% (the st... |
| 110 | `ManufacturingCheck.FABRICATED_BOUGHT` | `.5330` | What fabricated metal buys outside over its output net of what it buys from itself, the mean of BEA's 2017, 2022 and 2023 use tables (proto.py's BEA). |
| 113 | `ManufacturingCheck.FABRICATED_ELSEWHERE` | `.0727` | ...and of that, what the game books on a line of its own (power, water, freight, repairs, rent, finance), which no works' consumables count. |
| 116 | `ManufacturingCheck.MACHINERY_BOUGHT` | `.5510` | Machinery's (333) bought outside, as FABRICATED_BOUGHT. |
| 119 | `ManufacturingCheck.MACHINERY_ELSEWHERE` | `.0497` | ...and booked on a line of the game's own, as FABRICATED_ELSEWHERE. |
| 122 | `ManufacturingCheck.MACHINE_SHOP_SALES_A_WORKER` | `197.4` | A machine shop's shipments a worker a year, thousands of 2025 US$: the census's 332710, the Machine Works' crew since MA3 (★2). |
| 125 | `ManufacturingCheck.MACH_UNDONE_WAS` | `{ 840, 315, 11.623036649214654 }` | The Machine Works' recipe changes' undone posts on 0.9.298, before its crew was cut (PE2, PE22 and B7: DIPLOMA, DIPLOMA, NO_DIPLOMA). |
| 128 | `ManufacturingCheck.MACH_POSTS_WAS` | `173` | ...and its 173 posts then, which they were cut with. |

## Fields (state)

| line | field | says |
|---:|---|---|
| 43 | `static int fails` |  |
| 44 | `static PrintStream out` |  |
| 45 | `static PrintStream quiet` |  |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 41 | 863 | **type** `public class ManufacturingCheck` | The ninth sector: what the city makes out of its own steel, and ships. |
| 47 | 4 | `static void assertTrue(String label, boolean ok)` |  |
| 52 | 4 | `static void report(String label, boolean ok, String detail)` |  |
| 57 | 9 | `static void check(String label, double actual, double expected, double tol)` |  |
| 67 | 5 | `static void quietly(Runnable r)` |  |

### THE BOOKS IN LINE (MA3, 2026-12-07; docs/studies/manufacturing-margin.md 7.4, its prototype proto.py) (lines 89-142)

| line | len | member | says |
|---:|---:|---|---|
| 131 | 4 | `static double midBand(Good g)` | A good's mid-band literal, a unit: its two sides' mean, or its one side (fabricated steel is export-only), as WorldChain reads it. |
| 137 | 5 | `static double goodsAtMid(BuildingsTemplate t)` | What a building's recipe buys a month at the literals' mid-band. |

### WHOSE COST IS IT - Sector.costShareOf(), guarded here because this is (lines 143-903)

| line | len | member | says |
|---:|---:|---|---|
| 156 | 23 | `static void costSharesAddUp(Game g)` |  |
| 180 | 579 | `public static void main(String[] args) throws Exception` |  |
| 761 | 112 | `static void expansionAfterBleed() throws Exception` | The fixture causes a lent bleed; new works remain profitable and staffable throughout the recovery. |
| 875 | 4 | `static boolean sameOrder(BusinessInvestment.Decision actual, BusinessInvestment.Decision expected)` | Compare the real planner's whole positive order, not a copied profitability formula. |
| 881 | 10 | `static void runningMonth(Manufacturing maker, BusinessInvestment plans, double running, double scrap)` | Close a controlled trading result through the same banking and history doors as the real month. |
| 892 | 5 | `static double jobsOf(BuildingsTemplate t)` |  |
| 898 | 5 | `static double payrollOf(BuildingsTemplate t)` |  |

