# MaterialsCheck.java - 2,411 lines · 49 methods · 32 constants · harnesses

`ham/citybuildersim/MaterialsCheck.java` - generated 2026-12-18 by CodeMap; line numbers are as of that run.

> The materials chains, checked: the shared machinery every chain stands on
> (0.7.112, batch I2; docs/studies/spec-materials.md 2.1, 2.5-2.8 and 4), and
> iron's sections as its batches came (I3 to I5) - coal, stone and copper
> have harnesses of their own (CoalMiningCheck, QuarryingCheck,
> CementConcreteCheck, CopperMiningCheck, CopperRefiningCheck).
> 
> WHY. Five chains - iron redone, coal, stone, copper and wood - share one
> planner, two sector bases, a captive good, a works' own power and the
> consumables it buys abroad, and none of them built a works until batch I3
> brought the first rows. So the machinery is held here on fixtures that cause
> each condition, before any chain leans on it (the playtest, which had none
> of it, stayed the same to the byte at I2); and from I3 each chain's rows are
> held to the study's arithmetic, at parity, before they move a city.
> 
> WHAT THIS HAS TO PROVE (the spec's 4, MaterialsCheck's I2 bullets):
> 
>   1. THE CITY'S VALUE OF A WORKS' OUTPUT AND FEED, SPLIT AT THE MONTH'S
>      TRADE (SpreadPlanner.outValue(), inValue()): made here, the net import
>      price for as much as the city imported and the net export price past
>      it; used here, the net export price for as much as it exported and the
>      net import price past it; the first unit's worth cityValue()'s, to the
>      bit; a price the world does not quote, the local price; the game's
>      values the market's own tally.
> 
>   2. THE WHOLE-COST GATE REFUSES A CASH-RICH SECTOR'S CASE A (decision A):
>      a works whose case A - feed imported, output exported - earns
>      something, but half the hurdle on its whole cost, in a sector holding
>      that cost in its till: the rule to 0.7.111 (ON_ITS_BORROWING) passes
>      it, the rule in force (ON_ITS_WHOLE_COST, the default) refuses it at
>      the money; and the four cases are the study's arithmetic, the works'
>      consumables and power in them.
> 
>   3. CAPTIVE USE BOOKS NO SALE: a ProcessingSector's good it both makes and
>      uses goes to its own need first, min(made, needed); the market sees
>      the net - bid() and what is made for the market - and the ledger
>      books sales of the rest and no purchase of it, a flow good and a
>      stockable one; three sectors in the game have captive goods, Iron &
>      Steel (its scrap, coke and pig iron, since 0.7.123 - none until then),
>      Copper Refining (its anode and cathode, since 0.7.133) and Wood
>      Products (its residues and pulp, since 0.7.140).
> 
>   4. A WORKS' OWN POWER IS BILLED NET AND THE CITY PAYS THE SURPLUS: in a
>      town whose bakeries are handed power of their own, each building buys
>      its draw past what it makes and sells the grid what it makes past its
>      draw; the sector's bill is its net draw at the ratio and the tariff,
>      its statement's powerSold the surplus at the tariff, in its revenue;
>      the grid's consumption is the net draws, its generation the plants'
>      and the works' surplus; the utility pays the statements' figure out of
>      its income; the audit closes; powerSold crosses a save.
> 
>   5. CONSUMABLES GO TO TRADE: a works' consumables, world money a month at
>      nameplate, are bought at the operating rate and the exchange factor as
>      a service from the world - an import named "Consumables" on the input
>      line - and the audit sees them leave in TRADE.
> 
>   6. A PROCESSING SECTOR'S PLAN: a candidate earns what it would make less
>      what it would use, at outValue() and inValue(), less its running and
>      standing costs and its consumables and power, to the bit; the last
>      one standing earns the mirror; the investors' test reads that
>      estimate.
> ... (88 more lines in the source)

**Uses:** [Good](Good.md) (227), [SpreadPlanner](SpreadPlanner.md) (193), [Game](Game.md) (63), [BuildingsTemplate](BuildingsTemplate.md) (56), [OldMetal](OldMetal.md) (45), [Sectors](Sectors.md) (43), [HeavyIndustry](HeavyIndustry.md) (38), [Sector](Sector.md) (35), [BuildingManager](BuildingManager.md) (34), [ProcessingSector](ProcessingSector.md) (31), [BusinessInvestment](BusinessInvestment.md) (25), [Mining](Mining.md) (22), [GameFiles](GameFiles.md) (21), [Resource](Resource.md) (20), [CopperRefining](CopperRefining.md) (18), [Deposit](Deposit.md) (12), [Trade](Trade.md) (11), [GameVersion](GameVersion.md) (11), [MoneyAudit](MoneyAudit.md) (8), [BuildingType](BuildingType.md) (8), [Markets](Markets.md) (8), [GoodsMarket](GoodsMarket.md) (8), [UtilitiesHandler](UtilitiesHandler.md) (8), [PriceLevel](PriceLevel.md) (8), [JobType](JobType.md) (8), [CopperRefiningCheck](CopperRefiningCheck.md) (8), [PriceLevelCheck](PriceLevelCheck.md) (7), [LandManager](LandManager.md) (5), [Statement](Statement.md) (4), [PayTier](PayTier.md) (4)... and 17 more

**Used by (39):** [AgricultureCheck](AgricultureCheck.md), [BuildCardCheck](BuildCardCheck.md), [CementConcreteCheck](CementConcreteCheck.md), [CoalMiningCheck](CoalMiningCheck.md), [CopperMiningCheck](CopperMiningCheck.md), [CopperRefiningCheck](CopperRefiningCheck.md), [CurrencyCheck](CurrencyCheck.md), [DiscoveryCheck](DiscoveryCheck.md), [EquipmentCheck](EquipmentCheck.md), [FittingCheck](FittingCheck.md), [ForestryCheck](ForestryCheck.md), [Forms1900Check](Forms1900Check.md), [GoldMiningCheck](GoldMiningCheck.md), [GroundInputCheck](GroundInputCheck.md), [HistoricalLicenceCheck](HistoricalLicenceCheck.md), [HydrogenSteelCheck](HydrogenSteelCheck.md), [IndustryViewCheck](IndustryViewCheck.md), [InvestCheck](InvestCheck.md), [KeptCheck](KeptCheck.md), [LicenceFeesCheck](LicenceFeesCheck.md), [MedicineCheck](MedicineCheck.md), [ModernEngineeringCheck](ModernEngineeringCheck.md), [NewUnitCheck](NewUnitCheck.md), [OpeningOrderCheck](OpeningOrderCheck.md), [OrderSettlementCases](OrderSettlementCases.md), [PolicyOpenCheck](PolicyOpenCheck.md), [PolicyPagesCheck](PolicyPagesCheck.md), [PostwarRecipeCheck](PostwarRecipeCheck.md), [PowerDrawCheck](PowerDrawCheck.md), [PrizeCheck](PrizeCheck.md), [QuarryingCheck](QuarryingCheck.md), [ResearchCheck](ResearchCheck.md), [ResearchViewCheck](ResearchViewCheck.md), [SectorFlowCheck](SectorFlowCheck.md), [SectorPictureCheck](SectorPictureCheck.md), [StaffingDrawCheck](StaffingDrawCheck.md), [SulphideLeachCheck](SulphideLeachCheck.md), [WoodProductsCheck](WoodProductsCheck.md), [ZoningCheck](ZoningCheck.md)

## Sections

| line | section |
|---:|---|
| 282 | 1. outValue and inValue |
| 333 | 2. the whole-cost gate and the four cases |
| 398 | 3. captive use |
| 467 | 4. the works' own power |
| 562 | 5. consumables |
| 600 | 6. a processing sector's plan |
| 656 | 7. idle, then shed |
| 718 | 8. Mining on the extraction base |
| 756 | 9. the iron rows against the study |
| 835 | 10. a save from before the split |
| 892 | 11. the integrated route's rows against the study |
| 997 | 12. old steel, and the 70% rule |
| 1187 | 13. captive coke and pig iron |
| 1246 | 14. the works' own power sold |
| 1293 | 15. Iron Mining's rows against the study |
| 1391 | 16. a mine fits its field |
| 1472 | 17. the dig and the retirement by type |
| 1594 | 18. a kind's year (CY1) |
| 1830 | the copper town the next sections play |
| 1895 | 19. a one-month spike orders no works (CY1) |
| 2015 | 20. a three-month cycle whose year does not pay builds nothing at its peaks (CY1) |
| 2079 | 21. a feed-short works orders no mill (CY1) |
| 2158 | 22. an idle works is shed over its year (CY1) |
| 2324 | 23. the planner weighs a works' own power as it is paid |

## Constants

| line | constant | value | says |
|---:|---|---|---|
| 174 | `MaterialsCheck.out` | `System.out` | Where the harness prints: the console, kept while a fixture town's prose is sent to `quiet`. |
| 176 | `MaterialsCheck.quiet` | `new PrintStream(OutputStream.nullOutputStream())` | A stream that drops what is written to it: the game's prose while a fixture town is founded and played. |
| 759 | `MaterialsCheck.IRON_ROWS` | `{ Mining.IRON_MINE, HeavyIndustry.ARC_FURNACE, HeavyIndustry.MINI_MILL }` | The iron rows of batch I3 (0.7.120), by their permanent ids: the Iron Mine, the Electric Arc Furnace, the Steel Mini-Mill. |
| 762 | `MaterialsCheck.STUDY_CASES` | `{ { 2.7, 2.7, 4.1, 4.1 }, { - 0.5, - 0.1, 0.7, 0.2 }, { - 0.5, 0.1, 1.0, 0.4 } }` | The study's four cases for them, A to D, in % of the cost a month at parity (materials-chains-research.md 2.5). |
| 765 | `MaterialsCheck.STUDY_YEARS` | `{ 2.2, 4.4, 3.5 }` | ...their cost over a year of what each would sell abroad, its last column. |
| 768 | `MaterialsCheck.STUDY_RUNS` | `PriceLevelCheck.atFounding(469, 187, 708)` | ...and their running cost a month, D$ thousands, the study's 2.4 "Runs" (the mine's with its diesel in it). |
| 771 | `MaterialsCheck.STUDY_DIESEL` | `.0006 * PriceLevel.FACTOR` | The study's price of a litre of diesel in its runs, D$ thousands: the oil mockups' D$0.60 (its 1.5). |
| 774 | `MaterialsCheck.STUDY_ROUNDING` | `.05` | The study's rounding: its cases to a tenth of a point, its years to a tenth. |
| 895 | `MaterialsCheck.ROUTE_ROWS` | `{ HeavyIndustry.SCRAP_YARD, HeavyIndustry.PELLETISING_PLANT, HeavyIndustry.CO...` | The integrated route's rows of batch I4 (0.7.123), by their permanent ids, in the study's 2.4 order. |
| 899 | `MaterialsCheck.ROUTE_CASES` | `{ { 1.5, 1.5, 4.7, 4.7 }, { 0.1, 1.8, 3.7, 2.0 }, { - 0.2, 0.7, 2.2, 1.3 }, {...` | The study's four cases for them, A to D, in % of the cost a month at parity (materials-chains-research.md 2.5). |
| 903 | `MaterialsCheck.ROUTE_YEARS` | `{ 1.0, 1.2, 1.7, 0.8, 1.1, 1.1, 1.7 }` | ...their cost over a year of what each would sell abroad, its last column. |
| 906 | `MaterialsCheck.ROUTE_RUNS` | `PriceLevelCheck.atFounding(255, 1000, 1250, 868, 11700, 25600, 5100)` | ...their running cost a month, D$ thousands, the study's 2.4 "Runs" (only the power each buys from the grid in it, the study's 1.6). |
| 909 | `MaterialsCheck.ROUTE_COSTS` | `PriceLevelCheck.atFounding(35_000, 270_000, 264_000, 54_000, 1_350_000, 1_800...` | ...their all-in cost, D$ thousands (the study's 2.4). |
| 912 | `MaterialsCheck.ROUTE_POSTS` | `{ 40, 150, 200, 150, 1200, 1800, 400 }` | ...their posts (the study's 2.4). |
| 915 | `MaterialsCheck.ROUTE_KW` | `{ 550, 5750, 2200, 2050, 51400, 51600, 77000 }` | ...their draw, kW (the study's 2.4 and 1.6). |
| 918 | `MaterialsCheck.ROUTE_GEN` | `{ 0, 0, 8000, 0, 60000, 25000, 0 }` | ...and what they make, kW: the Coke Ovens', the Blast Furnace's and the Oxygen Steel Shop's power from their gas (the study's 2.4 and 1.6). |
| 921 | `MaterialsCheck.ROUTE_HECTARES` | `{ 1.9, 15, 9, 3.7, 60, 84, 46 }` | ...and their ground, hectares (the study's 2.4). |
| 1296 | `MaterialsCheck.MINE_ROWS` | `{ Mining.LARGE_OPEN_PIT, Mining.MAGNETITE_MINE, Mining.LARGE_MAGNETITE }` | Iron Mining's rows of batch I5 (0.7.124), by their permanent ids, in the study's 2.4 order: the Large Open-Pit Mine, the Magnetite Mine & Concentrator, the Large Magnetite Complex. |
| 1299 | `MaterialsCheck.MINE_CASES` | `{ { 3.7, 3.7, 5.2, 5.2 }, { 1.2, 1.2, 2.2, 2.2 }, { 2.2, 2.2, 3.3, 3.3 } }` | The study's four cases for them, A to D, in % of the cost a month at parity (materials-chains-research.md 2.5). |
| 1302 | `MaterialsCheck.MINE_YEARS` | `{ 2.0, 2.9, 2.7 }` | ...their cost over a year of what each would sell abroad, its last column. |
| 1305 | `MaterialsCheck.MINE_RUNS` | `PriceLevelCheck.atFounding(5_420, 951, 9_580)` | ...their running cost a month, D$ thousands, the study's 2.4 "Runs". |
| 1308 | `MaterialsCheck.MINE_COSTS` | `PriceLevelCheck.atFounding(1_000_000, 60_000, 1_100_000)` | ...their all-in cost, D$ thousands (the study's 2.4). |
| 1311 | `MaterialsCheck.MINE_POSTS` | `{ 400, 120, 500 }` | ...their posts (the study's 2.4). |
| 1314 | `MaterialsCheck.MINE_KW` | `{ 3_000, 3_000, 52_000 }, MINE_WATER = { 300, 400, 7_900 }` | ...their draw, kW, and water, units a month (the study's 2.4). |
| 1317 | `MaterialsCheck.MINE_MAKES` | `{ 500_000, 20_000, 400_000 }, MINE_ROCK = { 500_000, 60_000, 1_200_000 }` | ...what each makes a month, t of ore or concentrate, and the t of rock it digs for it (the study's 2.4: 60,000 t for the small magnetite works' 20,000, 1.2 Mt for the large one's 400,000; the hematite pit ships its or... |
| 1320 | `MaterialsCheck.MINE_TYPES` | `{ Deposit.FieldType.HEMATITE, Deposit.FieldType.MAGNETITE, Deposit.FieldType....` | ...the type of field each stands on, and the sites it takes (the study's 1.3, 2.4: twenty sites for a large mine, one for a small). |
| 1322 | `MaterialsCheck.MINE_SITES` | `{ 20, 1, 20 }` | ...and the sites each takes. |
| 1597 | `MaterialsCheck.FC2_CYCLE` | `{ 54, - 83, - 33 }` | What FC2's seed 1 appraised one more Rod Mill at, a month at a time (D$k): +54k, -83k and -33k, over and over, against a hurdle of 45k. |
| 1850 | `MaterialsCheck.CYCLE_PEAK` | `1.5` | What a paying month of section 20's cycle sells rod at, of its literals (rodPays() sells at 2). |
| 1877 | `MaterialsCheck.BANK_CAPITAL` | `3_000` | What roomyBank() adds to the bank's capital, thousands: two Rod Mills' whole price. |
| 2167 | `MaterialsCheck.TROUGH_SCALE` | `.5` | Rod's prices in the trough of the cycle of section 22: half the literal, so the last Rod Mill loses money on every tonne of its feed. |
| 2170 | `MaterialsCheck.PEAK_SCALE` | `1.3` | ...and in its peak: 1.3 times the literal, which pays the last Rod Mill a little. |

## Fields (state)

| line | field | says |
|---:|---|---|
| 172 | `static int fails` |  |
| 470 | `static double powerTownWorksPrice` | The works' price the last month of powerTown() was struck at: the book of the month before, read before that month ran (PW1; a statement is struck at the top of its month, at the book the month before struck). |
| 473 | `static double powerTownSurplus` | ...and what Industry's works had to sell in it, kW: the month before's, at the activity it settled (PL1). |

## Methods, in file order, under their sections

| line | len | member | says |
|---:|---:|---|---|
| 170 | 2242 | **type** `public class MaterialsCheck` | The materials chains, checked: the shared machinery every chain stands on (0.7.112, batch I2; docs/studies/spec-materials.md 2.1, 2.5-2.8 and 4), and iron's sections as its batches came (I3 to I5) - coal, stone and co... |
| 178 | 4 | `static void assertTrue(String label, boolean ok)` |  |
| 183 | 4 | `static void report(String label, boolean ok, String detail)` |  |
| 188 | 5 | `static void quietly(Runnable r)` |  |
| 195 | 3 | `static boolean near(double a, double b)` | Two money figures agree to MoneyAudit's tolerance at their size. |
| 204 | 17 | **type** `static final class Works extends ProcessingSector` | A processing sector of the fixture's own (no ProcessingSector stands in the game until batch I3 moves Heavy Industry onto it): Heavy Industry's key, so it reads that sector's buildings, and the goods it is told. |
| 205 | 5 | `Works(Good[] made, Good[] used)` _(in MaterialsCheck.Works)_ |  |
| 212 | 5 | `Map<String, Double> extras()` _(in MaterialsCheck.Works)_ | Its extras as a save writes them. |
| 219 | 1 | `void load(Map<String, Double> m)` _(in MaterialsCheck.Works)_ | ...and read back. |
| 223 | 7 | `static Works works(BuildingManager b, Markets m, Game g, Good[] made, Good[] used)` | A fixture's works, wired as Sectors wires a sector: to buildings and markets, and to a game when there is one. |
| 232 | 3 | `static Game town(String label)` | A town to stand works in: founded, the Wealthy preset's cash and ground, and the houses, shops, power and water to run them. |
| 237 | 15 | `static Game town(GameFiles files)` | ...in a save folder of the caller's, for a section that saves the town and loads its twin. |
| 253 | 28 | `public static void main(String[] args) throws Exception` |  |

### 1. outValue and inValue (lines 282-332)

| line | len | member | says |
|---:|---:|---|---|
| 284 | 48 | `static void values()` |  |

### 2. the whole-cost gate and the four cases (lines 333-397)

| line | len | member | says |
|---:|---:|---|---|
| 335 | 62 | `static void wholeCost()` |  |

### 3. captive use (lines 398-466)

| line | len | member | says |
|---:|---:|---|---|
| 400 | 66 | `static void captive()` |  |

### 4. the works' own power (lines 467-561)

| line | len | member | says |
|---:|---:|---|---|
| 476 | 20 | `static Game powerTown(GameFiles files, int months)` | The power town: section 4's and 5's, bakeries handed power of their own and consumables, run `months`. |
| 497 | 64 | `static void power() throws Exception` |  |

### 5. consumables (lines 562-599)

| line | len | member | says |
|---:|---:|---|---|
| 564 | 35 | `static void consumables()` |  |

### 6. a processing sector's plan (lines 600-655)

| line | len | member | says |
|---:|---:|---|---|
| 602 | 53 | `static void plan()` |  |

### 7. idle, then shed (lines 656-717)

| line | len | member | says |
|---:|---:|---|---|
| 658 | 59 | `static void idleThenShed()` |  |

### 8. Mining on the extraction base (lines 718-755)

| line | len | member | says |
|---:|---:|---|---|
| 720 | 35 | `static void mining()` |  |

### 9. the iron rows against the study (lines 756-834)

| line | len | member | says |
|---:|---:|---|---|
| 776 | 58 | `static void ironRows()` |  |

### 10. a save from before the split (lines 835-891)

| line | len | member | says |
|---:|---:|---|---|
| 837 | 54 | `static void olderSave() throws Exception` |  |

### 11. the integrated route's rows against the study (lines 892-996)

| line | len | member | says |
|---:|---:|---|---|
| 923 | 73 | `static void routeRows()` |  |

### 12. old steel, and the 70% rule (lines 997-1186)

| line | len | member | says |
|---:|---:|---|---|
| 999 | 187 | `static void oldSteel() throws Exception` |  |

### 13. captive coke and pig iron (lines 1187-1245)

| line | len | member | says |
|---:|---:|---|---|
| 1189 | 56 | `static void captiveRoute()` |  |

### 14. the works' own power sold (lines 1246-1292)

| line | len | member | says |
|---:|---:|---|---|
| 1248 | 44 | `static void routePower()` |  |

### 15. Iron Mining's rows against the study (lines 1293-1390)

| line | len | member | says |
|---:|---:|---|---|
| 1324 | 66 | `static void mineRows()` |  |

### 16. a mine fits its field (lines 1391-1471)

| line | len | member | says |
|---:|---:|---|---|
| 1393 | 56 | `static void mineFits()` |  |
| 1458 | 6 | `static void handWorkers(Game g)` | A fixture city made ready to plan before its next month is played: workers handed to it as InvestCheck hands a shop's - twenty thousand, with diplomas, college and university among them - and the investors told the gr... |
| 1466 | 5 | `static Game.BuildResult quietlyBuild(Game g, BuildingsTemplate t)` | buildStack() quietly, as the Build tab places one. |

### 17. the dig and the retirement by type (lines 1472-1593)

| line | len | member | says |
|---:|---:|---|---|
| 1474 | 119 | `static void mineTypes()` |  |

### 18. a kind's year (CY1) (lines 1594-1829)

| line | len | member | says |
|---:|---:|---|---|
| 1599 | 230 | `static void trailingYear()` |  |

### the copper town the next sections play (lines 1830-1894)

| line | len | member | says |
|---:|---:|---|---|
| 1833 | 3 | `static Game rodTown(String label, int mills)` | A copper town on the literals with one Electrolytic Refinery standing (the cathode a Rod Mill runs on) and `mills` Rod Mills, the hands hired, two months settled. |
| 1838 | 6 | `static void rodMonth(Game g, boolean pays)` | One real month with rod's world prices paying a mill or not (CopperRefiningCheck.rodPays(), rodUnpaid()), the hands hired first so the staffing gate refuses no one. |
| 1853 | 6 | `static void cycleMonth(Game g, boolean peak)` | One real month of section 20's cycle. |
| 1861 | 4 | `static void monthAlone(Game g, boolean pays)` | ...with the planner's year emptied first, so that month's plan weighs the month alone: the town on main's rule (to CY1). |
| 1867 | 5 | `static long rodMills(Game g)` | Rod Mills standing and under construction. |
| 1874 | 1 | `static void roomyBank(Game g)` | The bank's capital raised past what a works' loans ask of it. |
| 1880 | 3 | `static boolean barred(Game g)` | Whether Copper Refining is barred from borrowing (a default's ban, BusinessDebtManager.restructure()). |
| 1885 | 3 | `static double refiningDebt(Game g)` | What Copper Refining owes, loans and bonds. |
| 1890 | 4 | `static SpreadPlanner.Candidate candidate(List<SpreadPlanner.Candidate> all, BuildingsTemplate t)` | The candidate for one template in an appraisal; null for none. |

### 19. a one-month spike orders no works (CY1) (lines 1895-2014)

| line | len | member | says |
|---:|---:|---|---|
| 1897 | 111 | `static void spikeMonth()` |  |
| 2010 | 4 | `private static String expectedEarnings(double thousands)` | The expected precision of a monthly earnings total in the planner's words. |

### 20. a three-month cycle whose year does not pay builds nothing at its peaks (CY1) (lines 2015-2078)

| line | len | member | says |
|---:|---:|---|---|
| 2017 | 61 | `static void threeMonthCycle()` |  |

### 21. a feed-short works orders no mill (CY1) (lines 2079-2157)

| line | len | member | says |
|---:|---:|---|---|
| 2081 | 76 | `static void feedShortWorks()` |  |

### 22. an idle works is shed over its year (CY1) (lines 2158-2323)

| line | len | member | says |
|---:|---:|---|---|
| 2161 | 4 | `static void rodAt(Game g, double scale)` | Rod's world prices, import and export, at `scale` times the literal: a month that pays the last Rod Mill something or loses it more. |
| 2172 | 82 | `static void idleOverYear()` |  |
| 2261 | 62 | `static void idleLagsItsYear(int idleMonths)` | REV-CY1: the month a kind's last works PAID while its year's mean still lagged below nothing. |

### 23. the planner weighs a works' own power as it is paid (lines 2324-2411)

| line | len | member | says |
|---:|---:|---|---|
| 2326 | 85 | `static void ownPowerPlanned()` |  |

